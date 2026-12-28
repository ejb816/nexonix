package draco.dreams.editor

import draco.scalatarget.DefinitionTrees._

import draco._
import draco.dreams.editor.{Generated => GenerationResponse}
import draco.dreams.user.{Bridge, Generate, Latent, Request, Response}
import io.circe.Json
import io.circe.syntax._
import org.apache.pekko.actor.typed.ActorSystem
import org.scalatest.funsuite.AnyFunSuite

import java.nio.charset.StandardCharsets.UTF_8
import java.nio.file.{Files, Paths}
import java.util.concurrent.CopyOnWriteArrayList
import scala.concurrent.Await
import scala.concurrent.duration._
import scala.jdk.CollectionConverters._

/** The authoring increment's first slice (2026-10-09): a `Latent` — one domain in
  * candidate form, its definition plus its members' definitions — goes to the
  * `Editor` actor and comes back as an `Actual`, the same definitions with the
  * problems found, accepted iff there are none. The Editor validates against the
  * ontology that WOULD result — the accepted ontology it was given plus the
  * candidate — using core's own rules (Completeness, SelfDeclaration,
  * DerivationResolvable, CollectProblems) in a fresh session per message; it
  * never consults the classpath and never mutates the ontology it was given.
  *
  * Since 2026-10-12 the Editor HOLDS the accepted ontology (Dev: the innate, endogenous
  * ontology of draco itself, so acceptance must not compromise the framework). Each
  * Latent is judged against the ontology that would result — every accepted domain
  * plus the candidate, `including` replacing a domain of the same name and package —
  * with the whole of it in working memory, so an update cannot orphan a dependent;
  * the state is swapped only when every rule is quiet, and `Uniqueness` refuses a
  * name owned by more than one domain. Acceptance generates and activates nothing.
  * The grown ontology reaches the caller through the factory's second consumer,
  * `ontology`, invoked after the Actual on every acceptance and never on a rejection
  * (Dev, 2026-10-12, the initialization client's first design point): the ontology
  * has no codec, so it cannot ride a message or the Actual, and a caller keeping the
  * last delivery holds the current state.
  *
  * The CRUD reading (Dev, 2026-10-12): User defines the requests, Editor the responses.
  * `Latent` is User's Create/Update request (the ontology decides which, by identity);
  * `Response` in User is the abstract reply — `problems`, `accepted` — that Editor's
  * `Actual` derives, so a user consumes `User.Response`, never `Editor.Actual`, and
  * the dependency runs one way: Editor depends on User, never the reverse. The Editor's
  * consumer is typed `Response -> Unit` for that reason; these tests narrow to Actual
  * because they inspect the definitions, which only the Editor's side knows.
  *
  * Since 2026-12-28 the requests these tests send are `Latent`s alone (Dev's reading, accepted for members on
  * 2026-12-22): a domain's name skeleton, or one type's specifics as drake sections, read by the Editor against
  * what it holds. The explicit verbs `Create`, `Read`, `Update` and `Delete` and the four Held/Unheld intent rules
  * are retired; `LatentMalformed` is the Editor's one rule over a Latent, `GenerateRequested` its one over a
  * Generate, and the core rules judge every proposal as before. A declaration is idempotent, so a name declared
  * again is no Problem; a name not held, sent alone, comes into being; a member leaves when its domain's skeleton
  * no longer lists it; no request removes a domain (Dev, 2026-12-23).
  *
  * THE BRIDGE (Dev, 2026-12-18/19; built 2026-12-28): a target ontology is judged by draco's rules until it holds a
  * definition deriving `draco.dreams.user.Bridge`; from the next message on, the Problem rules its caller supplied to the
  * Editor's factory as definition-and-executable pairs judge INSTEAD. A held bridge with no pairs supplied does not switch.
  * OWNERSHIP (2026-12-28): `ProblemRuleUnowned` denies a message whose resulting ontology holds a bridge while a supplied
  * pair's definition is not held in it as a rule, by name and package — so rules first, the bridge last, and a supplied
  * rule cannot be dereferenced after the bridge. Before a bridge the pairs are not checked.
  *
  * Staged definitions are outside the main-corpus discovery gates, so the trio
  * checks live here. */
class EditorTest extends AnyFunSuite {
  private def read(path: String): String = new String(Files.readAllBytes(Paths.get(path)), UTF_8)
  private val trios = Seq(
    ("Accepted", () => Accepted.typeDefinition),
    ("Actual", () => Actual.typeDefinition),
    ("Generated", () => GenerationResponse.typeDefinition),
    ("GenerateRequested", () => GenerateRequested.typeDefinition),
    ("LatentMalformed", () => LatentMalformed.typeDefinition),
    ("ProblemRuleUnowned", () => ProblemRuleUnowned.typeDefinition),
    ("TransformBinding", () => TransformBinding.typeDefinition),
    ("Editor", () => Editor.typeDefinition)
  )

  trios.foreach { case (name, companion) =>
    val stem = s"draco/dreams/editor/$name"
    def definition: TypeDefinition = io.circe.parser.parse(read(s"src/mods/resources/$stem.json"))
      .flatMap(_.as[TypeDefinition]).fold(error => fail(error.toString), identity)

    test(s"$name Drake and JSON are canonical mutual projections") {
      val source = read(s"src/mods/resources/$stem.drake")
      val parsed = Drake.parse(source)
      assert(parsed.asJson == definition.asJson)
      assert(Drake.emit(definition) == source)
      assert(Drake.emit(parsed) == source)
    }

    test(s"$name Scala is generated from its staged definition") {
      assert(DracoGenerator.generate(definition, CanonicalScope.scope) == read(s"src/mods/scala/$stem.scala"))
      assert(!Files.exists(Paths.get(s"src/main/scala/$stem.scala")), "duplicate main-tier scaffold")
      assert(companion().typeName == definition.typeName)
      assert(companion().domainAspect.typeName == Editor.typeDefinition.typeName)
    }
  }

  test("Editor is a domain of seven members — the held fact, the two responses, the binding and its three rules — and a thin actor over User's Request family") {
    val td = Editor.typeDefinition
    assert(td.domainAspect.typeName == td.typeName)
    assert(Editor.elementTypeNames == Seq("Accepted", "Actual", "Generated", "GenerateRequested", "LatentMalformed", "ProblemRuleUnowned", "TransformBinding"))
    assert(Editor.domainType.typeDictionary.size == 7)
    assert(td.actorAspect.fold(false, _ => true))
    assert(td.actorAspect.fold(ActorAspect.Null, identity).messageType == TypeName("Request", Seq("draco", "dreams", "user")))
    // Since 2026-10-15 the actor is the membrane and the knowledge is RULES: no case branches,
    // no globals; the message body inserts the request, the Accepted fact and the proposed
    // ontology with its definitions, fires, and reads the Actual back out of the problems.
    assert(!td.actorAspect.fold(ActorAspect.Null, identity).message.body.exists(_.isInstanceOf[Case]), "no dispatch in the actor: which rule matches is the dispatch")
    assert(td.dracoAspect.globalElements.isEmpty, "no judgment in the actor: the rules judge")
    val registered = td.actorAspect.fold(ActorAspect.Null, identity).start.body.map(e => TypeForm.text(e.valueType) + " " + e.value.noSpaces).filter(_.contains("ruleType.pattern"))
    // Since 2026-12-28 the start block builds TWO knowledges: draco's rules with the Editor's two, and `own`, the caller's
    // supplied Problem rules (registered by one foreach, not counted here) with CollectProblems and the Editor's three.
    assert(registered.size == 13, s"nine registrations build draco's knowledge and four the target's own; got ${registered.size}")
    assert(registered.count(_.contains("\"own\"")) == 4 && td.dracoAspect.factory.parameters.map(_.name) == Seq("initial", "actual", "ontology", "transforms", "problemRules"))
    assert(registered.exists(_.contains("Uniqueness")), "Uniqueness stays registered, though no Latent can make two domains own one name")
    Seq(GenerateRequested, LatentMalformed, ProblemRuleUnowned).foreach(r => assert(r.typeDefinition.ruleAspect.fold(false, _ => true)))
    // Since 2026-12-28 ProblemRuleUnowned reads the provisional ontology, the one DomainOntology fact of a session, in both knowledges.
    assert(ProblemRuleUnowned.typeDefinition.ruleAspect.fold(Seq.empty[String], _.pattern.variables.map(e => TypeForm.text(e.valueType))) == Seq("DomainOntology"))
    assert(registered.count(_.contains("ProblemRuleUnowned")) == 2)
    // Since 2026-12-24 LatentMalformed joins a Latent with the held fact: a section the parser refuses is a Problem per reason.
    assert(LatentMalformed.typeDefinition.ruleAspect.fold(Seq.empty[String], _.pattern.variables.map(e => TypeForm.text(e.valueType))) == Seq("Latent", "Accepted"))
    assert(Accepted.typeDefinition.ruleAspect.fold(true, _ => false) && Accepted.typeDefinition.dracoAspect.elements.map(_.name) == Seq("ontology", "bridged"))
    val request = TypeName("Request", Seq("draco", "dreams", "user"))
    // Since 2026-12-28 the Request family is Latent and Generate; the explicit verbs are retired.
    Seq(Latent, Generate).foreach(m => assert(DracoAspect.parents(m.typeDefinition.dracoAspect) == Seq(request)))
    assert(Latent.typeDefinition.dracoAspect.factory.parameters.map(_.name) == Seq("name", "members", "sections"))
    val shape: Request = Latent(fresh)
    assert(shape.isInstanceOf[Request] && Generate(fresh, fresh).isInstanceOf[Request])
    // A request knows what it proposes and what it reports on (User dyns, 2026-10-15).
    val held = reference
    val draco = TypeName("Draco", Seq("draco"))
    assert(Latent(draco).proposal(held) eq held, "a held name alone proposes the ontology as it is — the same one, so the actor sees nothing changing")
    assert(Latent(draco).subject(held).typeName == draco && Latent(draco).contents(held).size == Draco.elementTypeNames.size)
    assert(Latent(fresh).proposal(held).defines(fresh) && !held.defines(fresh), "a name not held, sent alone, is proposed in its initial form; what is held is untouched")
    assert(Latent(fresh).subject(held).typeName == fresh && Latent(fresh).contents(held).isEmpty)
    assert(td.ruleAspect.fold(true, _ => false))
    val loaded = DomainBuilder.define("Editor", Seq("draco", "dreams", "editor"))
    assert(DomainBuilder.validate(loaded).isEmpty)
    assert(loaded.typeDictionary.elementTypes.forall(m => !TypeDefinition.isStub(m)))
  }

  test("Actual derives User's Response, so Editor depends on User and User never on Editor") {
    val response = TypeName("Response", Seq("draco", "dreams", "user"))
    assert(DracoAspect.parents(Actual.typeDefinition.dracoAspect) == Seq(response))
    assert(Actual(definition(Seq.empty)).isInstanceOf[Response])
    val editor = DomainBuilder.define("Editor", Seq("draco", "dreams", "editor"))
    val user = DomainBuilder.define("User", Seq("draco", "dreams", "user"))
    val ontology = DomainBuilder.ontology(editor, user, DomainBuilder.define("Draco", Seq("draco")))
    assert(ontology.derivations.exists(e => e.child.namePath == Actual.typeDefinition.typeName.namePath && e.parent.namePath == response.namePath))
    assert(ontology.dependencies(editor).map(_.typeDefinition.typeName).contains(user.typeDefinition.typeName),
      "the ontology states the edge with the relationship it already carries: derivation")
    assert(!ontology.dependencies(user).map(_.typeDefinition.typeName).contains(editor.typeDefinition.typeName),
      "no cycle: a Haskell module pair could not import each other")
  }

  // --- the candidate domain ---

  private val pkg = Seq("example", "fresh")
  private val fresh = TypeName("Fresh", pkg)
  private def definition(members: Seq[String], self: TypeName = fresh, identity: TypeName = fresh): TypeDefinition =
    TypeDefinition(identity, _domainAspect = DomainAspect(self, members))
  private def member(name: String, parents: TypeName*): TypeDefinition =
    TypeDefinition(TypeName(name, pkg),
      _dracoAspect = DracoAspect(_derivation = parents.map(TypeName.encoder(_))),
      _domainAspect = DomainAspect(fresh))
  private val primal = TypeName("Primal", Seq("draco"))
  private def reference: DomainOntology = DomainBuilder.ontology(DomainBuilder.define("Draco", Seq("draco")))
  private val other = TypeName("Other", Seq("example", "other"))
  private val root = TypeName("Root", pkg)
  private val leaf = TypeName("Leaf", pkg)
  private val twig = TypeName("Twig", other.namePackage)
  private val draco = TypeName("Draco", Seq("draco"))
  private def words(name: TypeName): String = (name.namePackage :+ name.name).mkString(" ")
  /** One type's specifics: the header section giving `child` the one named parent. */
  private def deriving(child: TypeName, parent: TypeName): Latent = Latent(child, _sections = Seq(s"type ${child.name} from ${words(parent)}"))
  /** One domain's specifics: its domain section listing `members`, bare, in its own package. */
  private def listing(domain: TypeName, members: String*): Latent =
    Latent(domain, _sections = Seq(s"domain ${words(domain)}\n  types [\n${members.map("    " + _ + "\n").mkString}  ]"))

  /** What one Editor delivered to its two consumers: the Actuals in order, one per
    * Latent; the ontologies in order, one per ACCEPTANCE (2026-10-12: the grown
    * ontology reaches the caller through the factory's second consumer, never
    * through the Actual); and the interleaving as it happened. */
  private case class Delivered(actuals: Seq[Actual], ontologies: Seq[DomainOntology], order: Seq[String])

  /** Mint one Editor over `initial`, send every Latent, and collect everything it
    * delivers. Every Latent yields an Actual, so the Actual count is the signal
    * that the Editor is done. */
  private def deliveries(initial: DomainOntology, latents: Seq[Request], name: String, problemRules: Seq[(TypeDefinition, RuleType)] = Seq.empty): Delivered = {
    val responses = new CopyOnWriteArrayList[Response]()
    val ontologies = new CopyOnWriteArrayList[DomainOntology]()
    val order = new CopyOnWriteArrayList[String]()
    val system = ActorSystem(Editor.actorType(initial,
      r => { responses.add(r); order.add("actual"); () },
      o => { ontologies.add(o); order.add("ontology"); () }, Seq.empty, problemRules).asInstanceOf[Actor[Request]], name)
    try {
      latents.foreach(system ! _)
      val deadline = System.nanoTime() + 10.seconds.toNanos
      while (responses.size < latents.size && System.nanoTime() < deadline) Thread.sleep(20)
    } finally {
      system.terminate()
      Await.result(system.whenTerminated, 5.seconds)
    }
    val actuals = responses.asScala.toSeq.map {
      case a: Actual => a
      case other => fail(s"the Editor delivered a Response that is not an Actual: $other")
    }
    Delivered(actuals, ontologies.asScala.toSeq, order.asScala.toSeq)
  }

  private def edit(initial: DomainOntology, latents: Seq[Request], name: String): Seq[Actual] =
    deliveries(initial, latents, name).actuals

  private def subjects(actual: Actual): Set[String] = actual.problems.map(_.subject.name).toSet

  test("a skeleton and its members' specifics are accepted, and the Actual of a read is the domain populated with the held members") {
    val actuals = edit(reference, Seq(Latent(fresh, Seq(root, leaf)), deriving(root, primal), deriving(leaf, root), Latent(fresh)), "editorAccepts")
    assert(actuals.forall(_.accepted), s"expected acceptance; got ${actuals.map(_.problems.map(_.message))}")
    assert(actuals.head.definition.typeName == fresh && actuals.head.members.map(_.typeName.name) == Seq("Root", "Leaf"), "the skeleton's Actual: the domain and every member in its initial form")
    assert(actuals(1).definition.typeName == root && actuals(1).members.isEmpty, "a member's Actual reports the member; a member has no contents")
    val actual = actuals.last
    assert(actual.definition.typeName == fresh)
    val domain = actual.domain
    assert(domain.typeDefinition.typeName == fresh)
    assert(domain.typeDictionary.size == 2)
    assert(domain.typeDictionary.elementTypes.forall(m => !TypeDefinition.isStub(m)), "members are held definitions, not placeholders")
    assert(DracoAspect.parents(domain.typeDictionary(TypeName("Leaf", pkg)).dracoAspect).map(_.name) == Seq("Root"))
  }

  test("a member a domain lists but nothing declared is a placeholder in the proposal, and a Completeness problem — not accepted") {
    val Seq(declared, listed, reading) = edit(reference, Seq(Latent(fresh, Seq(root)), listing(fresh, "Root", "Ghost"), Latent(fresh)), "editorIncomplete")
    assert(declared.accepted)
    assert(!listed.accepted)
    assert(subjects(listed) == Set("Ghost"), s"got ${listed.problems.map(_.message)}")
    assert(listed.members.map(_.typeName.name) == Seq("Root", "Ghost"), "the Actual echoes the members that were examined")
    assert(reading.accepted && reading.members.map(_.typeName.name) == Seq("Root"), "the denied listing left the held domain as it was")
  }

  test("a member deriving from a type the ontology does not define is a DerivationResolvable problem") {
    val Seq(declared, dangling) = edit(reference, Seq(Latent(fresh, Seq(leaf)), deriving(leaf, TypeName("Nonexistent", Seq("draco")))), "editorDangling")
    assert(declared.accepted)
    assert(!dangling.accepted)
    assert(subjects(dangling) == Set("Leaf"), s"got ${dangling.problems.map(_.message)}")
  }

  test("a domain whose self-declaration names another definition is a SelfDeclaration problem; a header's type parameter is not") {
    val elsewhere = Latent(fresh, _sections = Seq("domain example fresh Elsewhere"))
    val parameterized = Latent(fresh, _sections = Seq("type Fresh(T)"))
    val Seq(declared, misdeclared, bare) = edit(reference, Seq(Latent(fresh), elsewhere, parameterized), "editorMisdeclared")
    assert(declared.accepted)
    assert(!misdeclared.accepted)
    assert(subjects(misdeclared) == Set("Fresh"), s"got ${misdeclared.problems.map(_.message)}")
    // Parameters compose references, not definitions (Dev, 2026-10-12): a self-declaration
    // points at the definition, keyed bare — Format(F) self-declares as Format.
    assert(bare.accepted, s"got ${bare.problems.map(_.message)}")
    assert(bare.definition.dracoAspect.typeParameters.map(_.name) == Seq("T") && bare.definition.domainAspect.typeName == fresh)
  }

  test("an accepted domain joins the Editor's ontology: a later Latent resolves against it; the given ontology is untouched") {
    val ontology = reference
    val before = ontology.domainDictionary.domains.size
    val actuals = edit(ontology, Seq(Latent(other, Seq(twig)), deriving(twig, root), Latent(fresh, Seq(root)), deriving(twig, root)), "editorComposes")
    assert(actuals.map(_.accepted) == Seq(true, false, true, true),
      s"Twig's parent resolves only once Fresh holds Root; got ${actuals.map(_.problems.map(_.message))}")
    assert(subjects(actuals(1)) == Set("Twig"))
    assert(ontology.domainDictionary.domains.size == before && !ontology.defines(root), "the ontology the Editor was given is never mutated")
  }

  test("a name lives in the one domain its package names: no Latent makes two domains own it, and the same simple name elsewhere is a distinct definition") {
    val shadow = TypeName("Shadow", Seq("draco"))
    val elsewhere = TypeName("Shadow", Seq("example", "shadow"))
    val delivered = deliveries(reference, Seq(
      Latent(shadow, Seq(primal)),                                   // draco's package already has its domain: no second one comes into being
      Latent(fresh),
      listing(fresh, "Primal"),                                      // a bare name in Fresh's list is example.fresh.Primal, which nothing declared
      Latent(elsewhere, Seq(TypeName("Primal", elsewhere.namePackage)))), "editorUniqueness")
    assert(delivered.actuals.map(_.accepted) == Seq(true, true, false, true), s"got ${delivered.actuals.map(_.problems.map(_.message))}")
    assert(subjects(delivered.actuals(2)) == Set("Primal") && delivered.actuals(2).problems.forall(_.message.contains("unauthored")),
      "Completeness speaks, not Uniqueness: the listed name is another identity")
    val last = delivered.ontologies.last
    def owners(name: TypeName): Seq[String] = last.domainDictionary.domains.filter(_.typeDictionary.elementTypes.exists(_.typeName.namePath == name.namePath)).map(_.typeDefinition.typeName.name)
    assert(owners(primal) == Seq("Draco") && owners(TypeName("Primal", elsewhere.namePackage)) == Seq("Shadow"))
    assert(last.domainDictionary.domains.size == reference.domainDictionary.domains.size + 2 && !last.domainDictionary.domains.exists(_.typeDefinition.typeName.namePath == shadow.namePath),
      "Fresh and example.shadow.Shadow joined; draco.Shadow is no domain")
  }

  test("a re-declared skeleton changes the domain in place, and a dereference cannot orphan a dependent") {
    val steps = Seq(
      Latent(fresh, Seq(root)), deriving(root, primal),
      Latent(fresh, Seq(root, leaf)), deriving(leaf, root),
      Latent(other, Seq(twig)), deriving(twig, leaf),
      Latent(fresh, Seq(root)),                                      // Leaf no longer listed: Twig would dangle
      Latent(fresh, Seq(root, leaf, TypeName("Branch", pkg))))
    val delivered = deliveries(reference, steps, "editorUpdates")
    val actuals = delivered.actuals
    assert(actuals.map(_.accepted) == Seq(true, true, true, true, true, true, false, true),
      s"got ${actuals.map(_.problems.map(p => s"${p.subject.name}: ${p.message}"))}")
    assert(subjects(actuals(6)) == Set("Twig"), "the refused dereference names the dependent it would orphan, not itself")
    assert(actuals(7).domain.typeDictionary.size == 3)
    assert(delivered.ontologies.last.domainDictionary.domains.count(_.typeDefinition.typeName == fresh) == 1, "re-declared in place: no second Fresh")
    assert(DracoAspect.parents(actuals(7).domain.typeDictionary(leaf).dracoAspect) == Seq(root), "a member that stays listed keeps its specifics")
  }

  test("the grown ontology reaches the caller through the Editor's ontology consumer: once per accepted change, after the Actual, never on a rejection or a repeat") {
    val delivered = deliveries(reference, Seq(Latent(other, Seq(twig)), deriving(twig, root), Latent(fresh, Seq(root)), deriving(twig, root), Latent(fresh, Seq(root))), "editorDelivers")
    assert(delivered.actuals.map(_.accepted) == Seq(true, false, true, true, true))
    assert(delivered.ontologies.size == 3, "one ontology per accepted change; the rejection and the repeated skeleton deliver none")
    assert(delivered.order == Seq("actual", "ontology", "actual", "actual", "ontology", "actual", "ontology", "actual"),
      "the Actual is delivered first, then the ontology, and only when the state changed")
    assert(delivered.ontologies.head.defines(twig) && !delivered.ontologies.head.defines(root), "the first delivery is the state after Other alone")
    assert(delivered.ontologies.last.defines(root) && delivered.ontologies.last.defines(twig),
      "the last delivery is the whole accepted state: the caller keeping its last ontology holds the current one")
    assert(delivered.ontologies.last.domainDictionary.domains.size == reference.domainDictionary.domains.size + 2)
  }

  test("a delivered ontology is the composed state, not a copy of the initial one: a re-declared skeleton's delivery carries the change") {
    val delivered = deliveries(reference, Seq(Latent(fresh, Seq(root)), Latent(fresh, Seq(root, leaf))), "editorDeliversUpdate")
    assert(delivered.actuals.forall(_.accepted))
    val Seq(before, after) = delivered.ontologies
    assert(!before.defines(leaf) && after.defines(leaf))
    assert(before.domainDictionary.domains.size == after.domainDictionary.domains.size, "a re-declaration replaces in place; the delivered ontology has no second Fresh")
    assert(after.domainDictionary.domains.find(_.typeDefinition.typeName == fresh).map(_.typeDictionary.size).contains(2))
    assert(!reference.defines(root), "the initial ontology is never mutated or delivered")
  }

  test("a held name alone reads: an Actual of the definition and members as held, no ontology delivered; a name not held alone comes into being") {
    val nowhere = TypeName("Nowhere", Seq("example", "nowhere"))
    val delivered = deliveries(reference, Seq(Latent(fresh, Seq(root, leaf)), Latent(fresh), Latent(draco), Latent(root), Latent(nowhere), Latent(nowhere)), "editorReads")
    val Seq(created, domain, core, member, born, again) = delivered.actuals
    assert(delivered.actuals.forall(_.accepted), s"got ${delivered.actuals.map(_.problems.map(_.message))}")
    assert(created.members.map(_.typeName.name) == Seq("Root", "Leaf"))
    assert(domain.definition.typeName == fresh && domain.members.map(_.typeName.name) == Seq("Root", "Leaf"), "the read answers with the domain as the ontology holds it")
    assert(core.definition.typeName == draco && core.members.size == Draco.elementTypeNames.size,
      "a domain of the initial ontology reads too: draco's own definition and every member")
    assert(member.definition.typeName == root && member.members.isEmpty, "a member reads as its own definition")
    assert(born.definition.typeName == nowhere && born.members.isEmpty && again.definition.typeName == nowhere,
      "a name not held is no Problem (ReadUnheld is retired): it comes into being in its initial form, and reads thereafter")
    assert(delivered.ontologies.size == 2 && delivered.order == Seq("actual", "ontology", "actual", "actual", "actual", "actual", "ontology", "actual"),
      "a read never changes the state: only the skeleton and the new name delivered an ontology")
    assert(delivered.ontologies.last.defines(nowhere))
  }

  test("a member leaves when its domain's skeleton no longer lists it: dereferenced when nothing depends on it, refused naming the dependent when something does; no request removes a domain") {
    val steps = Seq(
      Latent(fresh, Seq(root, leaf)),                                // accepted
      Latent(other, Seq(twig)), deriving(twig, root),                // accepted; Twig derives Root
      Latent(fresh, Seq(leaf)),                                      // Root would leave: refused naming Twig
      Latent(fresh, Seq(root)))                                      // Leaf leaves: nothing depends on it
    val delivered = deliveries(reference, steps, "editorDereferences")
    val actuals = delivered.actuals
    assert(actuals.map(_.accepted) == Seq(true, true, true, false, true),
      s"got ${actuals.map(a => a.problems.map(p => s"${p.subject.name}: ${p.message}"))}")
    assert(subjects(actuals(3)) == Set("Twig"), "a refused dereference names the dependent it would orphan")
    assert(actuals(4).definition.typeName == fresh && actuals(4).members.map(_.typeName.name) == Seq("Root"), "the Actual of an accepted dereference carries the domain as now held")
    assert(delivered.ontologies.size == 4, "the four accepted changes delivered an ontology; the refusal did not")
    val last = delivered.ontologies.last
    assert(!last.defines(leaf) && last.defines(root) && last.defines(twig))
    assert(last.domainDictionary.domains.size == reference.domainDictionary.domains.size + 2, "both domains stay held")
    assert(reference.defines(primal) && !reference.defines(root), "the initial ontology was never mutated")
  }

  test("a declaration is idempotent in its effect: a skeleton or a section sent again is accepted, is no Problem, and holds the same state") {
    val steps = Seq(Latent(fresh, Seq(root)), Latent(fresh, Seq(root)), deriving(root, primal), deriving(root, primal), Latent(fresh))
    val delivered = deliveries(reference, steps, "editorIdempotent")
    assert(delivered.actuals.forall(_.accepted), s"got ${delivered.actuals.map(_.problems.map(_.message))}")
    assert(DracoAspect.parents(delivered.actuals(3).definition.dracoAspect) == Seq(primal) && delivered.actuals.last.members.map(_.typeName.name) == Seq("Root"))
    // A repeated skeleton proposes the held ontology itself, so nothing is delivered. A repeated section is parsed
    // again into an equal definition, and the Editor, comparing the domains it holds by instance, delivers the
    // equal ontology once more (observed 2026-12-28, as the retired Update always delivered).
    assert(delivered.order == Seq("actual", "ontology", "actual", "actual", "ontology", "actual", "ontology", "actual"))
    def shape(ontology: DomainOntology) = ontology.domainDictionary.domains.map(d => (d.typeDefinition.asJson, d.typeDictionary.elementTypes.map(_.asJson)))
    assert(shape(delivered.ontologies(1)) == shape(delivered.ontologies(2)), "the state after the repeated section is the state before it")
  }

  // --- the bridge ---

  private val rulesDomain = TypeName("Rules", Seq("acme", "rules"))
  private val switch = TypeName("Switch", rulesDomain.namePackage)
  private val forbidsName = TypeName("Forbids", rulesDomain.namePackage)
  private val forbidden = TypeName("Forbidden", rulesDomain.namePackage)
  private val allowed = TypeName("Allowed", rulesDomain.namePackage)
  /** A target's own Problem rule as its caller supplies it: a definition paired with an executable; `forbids` refuses one
    * name. Hand-built, as GenerationTest builds a transform's rule. The pair is matched with the ontology by the
    * definition's name and package and by the held definition carrying a rule section, not by content. */
  private def supplied(name: TypeName, refuses: String): (TypeDefinition, RuleType) = (
    TypeDefinition(name, _domainAspect = DomainAspect(rulesDomain)),
    Rule[AnyRef](knowledge => {
      knowledge.builder().newRule(name.namePath).forEach("$m", classOf[TypeDefinition])
        .execute((ctx: org.evrete.api.RhsContext) => {
          val m = ctx.get[TypeDefinition]("$m")
          if (m.typeName.name == refuses) ctx.insert(Problem(m.typeName, s"$refuses is not allowed in this ontology"))
        }).build()
      ()
    }, _ => ()))
  private def forbids: (TypeDefinition, RuleType) = supplied(forbidsName, "Forbidden")
  private val ruleSection = "rule\n  pattern\n    variables\n      var m draco.TypeDefinition\n  action\n    mon ctx.getRuntime()"
  private val bridge = Latent(switch, _sections = Seq("type Switch from draco dreams user Bridge", ruleSection))
  private val bridgeSteps = Seq(
    Latent(rulesDomain, Seq(switch, forbidsName, forbidden)),        // 0: draco's rules; the target's own rule is not in effect
    listing(rulesDomain, "Switch", "Forbids", "Forbidden", "Ghost"), // 1: Completeness, draco's rule, names Ghost
    Latent(rulesDomain, Seq(switch, forbidsName)),                   // 2: Forbidden dereferenced
    bridge,                                                          // 3: Forbids is held, but not yet as a rule
    Latent(forbidsName, _sections = Seq(ruleSection)),               // 4: the supplied rule's definition becomes a rule
    bridge,                                                          // 5: the bridge itself is judged by draco's rules
    listing(rulesDomain, "Switch", "Forbids", "Ghost"),              // 6: after the bridge
    Latent(forbidden),                                               // 7: after the bridge
    Latent(allowed),                                                 // 8
    Latent(rulesDomain, Seq(switch, allowed)))                       // 9: would dereference the supplied rule
  private def target: DomainOntology = DomainBuilder.ontology(DomainBuilder.define("Draco", Seq("draco")), DomainBuilder.define("User", Seq("draco", "dreams", "user")))
  private def said(actual: Actual): Seq[(String, String)] = actual.problems.map(p => (p.subject.name, p.message))
  private val unownedMessage = "supplied Problem rule is not a rule the ontology holds"

  test("the bridge: draco's rules judge a target until its ontology holds a definition deriving Bridge; then the supplied Problem rules judge instead") {
    val delivered = deliveries(target, bridgeSteps, "editorBridged", Seq(forbids))
    val actuals = delivered.actuals
    assert(actuals.map(_.accepted) == Seq(true, false, true, false, true, true, true, false, true, false), s"got ${actuals.map(said)}")
    assert(subjects(actuals(1)) == Set("Ghost"), "before the bridge Completeness speaks, and the target's own rule does not: Forbidden was accepted in step 0")
    assert(DracoAspect.parents(actuals(5).definition.dracoAspect) == Seq(Bridge.typeDefinition.typeName) && actuals(5).definition.ruleAspect.fold(false, _ => true),
      "the bridge is a rule definition deriving the mark, accepted under draco's rules")
    assert(actuals(6).members.map(_.typeName.name) == Seq("Switch", "Forbids", "Ghost"), "switch is REPLACE: after the bridge Completeness no longer fires, and the listing it refused is accepted")
    assert(said(actuals(7)) == Seq(("Forbidden", "Forbidden is not allowed in this ontology")), "after the bridge the supplied rule judges, collected by the Editor's own CollectProblems")
    assert(!Accepted(target).bridged && Accepted(delivered.ontologies.last).bridged, "the mark is read from the derivation edges the held ontology projects")
    assert(!delivered.ontologies.last.defines(forbidden) && delivered.ontologies.last.defines(allowed))
  }

  test("ownership: the bridge is denied until every supplied Problem rule is held as a rule, and a supplied rule cannot be dereferenced after it") {
    val delivered = deliveries(target, bridgeSteps, "editorBridgeOwned", Seq(forbids))
    val actuals = delivered.actuals
    assert(actuals(0).accepted && actuals(2).accepted, "before a bridge the supplied pairs are not checked: Forbids is held in its initial form, no rule")
    assert(said(actuals(3)) == Seq(("Forbids", unownedMessage)), "rules first, the bridge last: Forbids is a name the ontology holds, not yet a rule")
    assert(actuals(4).definition.ruleAspect.fold(false, _ => true) && actuals(5).accepted, "once the definition carries a rule section the same bridge is accepted")
    assert(said(actuals(9)) == Seq(("Forbids", unownedMessage)) && delivered.ontologies.last.defines(forbidsName),
      "after the bridge a skeleton that no longer lists the supplied rule is denied, and the rule stays held")
    // A pair the ontology does not define at all: the bridge is denied naming it, whatever else is held.
    val stranger = supplied(TypeName("Stranger", rulesDomain.namePackage), "Nothing")
    val both = deliveries(target, bridgeSteps.take(6), "editorBridgeStranger", Seq(forbids, stranger)).actuals
    assert(said(both(3)).toSet == Set(("Forbids", unownedMessage), ("Stranger", unownedMessage)) && said(both(5)) == Seq(("Stranger", unownedMessage)), s"got ${both.map(said)}")
    // An Editor minted over an ontology already bridged, with a pair that ontology does not hold: a caller's error, named on each answer.
    val minted = deliveries(delivered.ontologies.last, Seq(Latent(TypeName("Later", rulesDomain.namePackage))), "editorBridgeMinted", Seq(forbids, stranger)).actuals
    assert(said(minted.head) == Seq(("Stranger", unownedMessage)))
  }

  test("a held bridge with no Problem rules supplied does not switch; a target that does not hold the mark's domain cannot declare a bridge") {
    val unsupplied = deliveries(target, bridgeSteps, "editorBridgeUnsupplied").actuals
    assert(unsupplied.map(_.accepted) == Seq(true, false, true, true, true, true, false, true, true, true), s"got ${unsupplied.map(said)}")
    assert(subjects(unsupplied(6)) == Set("Ghost"), "draco's rules still judge: no executable was handed over to switch to, and nothing is checked for ownership")
    val Seq(declared, refused) = edit(reference, Seq(Latent(rulesDomain, Seq(switch)), bridge), "editorBridgeUnresolved")
    assert(declared.accepted && !refused.accepted && subjects(refused) == Set("Switch"),
      s"DerivationResolvable: the ontology does not define draco.dreams.user.Bridge; got ${refused.problems.map(_.message)}")
  }

  test("ProblemRuleUnowned is an Editor-domain rule: it fires over the one ontology of a bare session and the supplied pairs, no actor needed") {
    val knowledge = Rule.knowledgeService.newKnowledge("ProblemRuleUnownedTest")
    Seq(ProblemRuleUnowned.ruleType, CollectProblems.ruleType).foreach(_.pattern(knowledge))
    def fire(ontology: DomainOntology, pairs: Seq[(TypeDefinition, RuleType)]): Seq[Problem] = {
      val problems = scala.collection.mutable.ArrayBuffer[Problem]()
      val session = knowledge.newStatefulSession(org.evrete.api.ActivationMode.CONTINUOUS)
      try { session.set("problems", problems); session.set("problemRules", pairs); session.insert(Seq(ontology): _*); session.fire() } finally session.close()
      problems.toSeq
    }
    val bridged = deliveries(target, bridgeSteps.take(6), "editorBridgeForRule", Seq(forbids)).ontologies.last
    assert(fire(target, Seq(forbids)).isEmpty, "no bridge held: the pairs are dormant")
    assert(fire(bridged, Seq.empty).isEmpty && fire(bridged, Seq(forbids)).isEmpty, "a bridge held: no pairs, or every pair a rule the ontology holds")
    assert(fire(bridged, Seq(forbids, supplied(TypeName("Stranger", rulesDomain.namePackage), "Nothing"))).map(p => (p.subject.namePath, p.message)) == Seq(("acme.rules.Stranger", unownedMessage)))
  }

  test("LatentMalformed is an Editor-domain rule: it fires over a Latent and the Accepted fact in a bare session, no actor needed") {
    val knowledge = Rule.knowledgeService.newKnowledge("EditorRulesProbe")
    Seq(LatentMalformed.ruleType, CollectProblems.ruleType).foreach(_.pattern(knowledge))
    def judged(request: Request): Seq[String] = {
      val problems = scala.collection.mutable.ArrayBuffer.empty[Problem]
      val session = knowledge.newStatefulSession(org.evrete.api.ActivationMode.CONTINUOUS)
      session.set("problems", problems)
      session.insert(Seq(request): _*)
      session.insert(Seq(Accepted(reference)): _*)
      session.fire()
      session.close()
      problems.map(_.message).toSeq
    }
    assert(judged(Latent(primal, _sections = Seq("nonsense here"))) == Seq("Drake.parse: unexpected section 'nonsense' in Primal"), "a held name: the parser's refusal against the held form")
    assert(judged(Latent(fresh, _sections = Seq("type Target"))) == Seq("Drake.update: a section names Target, the held definition is Fresh"), "a name not held: against its initial form")
    assert(judged(Latent(fresh, _sections = Seq("nonsense here", "type Fresh", "more nonsense"))).size == 2, "one Problem per refused section")
    assert(judged(Latent(fresh, _sections = Seq("type Fresh"))).isEmpty && judged(Latent(fresh)).isEmpty && judged(Latent(fresh, Seq(root))).isEmpty && judged(Latent(draco)).isEmpty,
      "silent on sections that parse, on a skeleton and on a name alone, held or not")
  }

  test("Latent and Actual round-trip through JSON; Actual's domain is derived, not carried") {
    val skeleton = Latent(fresh, Seq(root)).asJson.as[Latent].fold(error => fail(error.toString), identity)
    assert(skeleton.name == fresh && skeleton.members == Seq(root) && skeleton.sections.isEmpty)
    val specifics = deriving(root, primal).asJson.as[Latent].fold(error => fail(error.toString), identity)
    assert(specifics.name == root && specifics.members.isEmpty && specifics.sections == Seq("type Root from draco Primal"))
    val problem = Problem(TypeName("Root", pkg), "example")
    val actual = Actual(definition(Seq("Root")), Seq(member("Root", primal)), Seq(problem))
    assert(!actual.accepted)
    assert(Actual(definition(Seq("Root")), Seq(member("Root", primal))).accepted)
    val json = actual.asJson
    assert(json.hcursor.downField("domain").failed, "the populated domain is a dyn on the Actual, not a JSON field")
    val decoded = json.as[Actual].fold(error => fail(error.toString), identity)
    assert(decoded.problems.map(_.message) == Seq("example"))
    assert(decoded.domain.typeDictionary.size == 1)
  }
}
