package draco.dreams

import draco.scalatarget.DefinitionTrees._

import draco._
import io.circe.syntax._
import org.apache.pekko.actor.typed.ActorSystem
import org.scalatest.funsuite.AnyFunSuite

import java.nio.charset.StandardCharsets.UTF_8
import java.nio.file.{Files, Paths}
import scala.concurrent.Await
import scala.concurrent.duration._

/** The endogenous initialization client (2026-10-12): draco acting as its own first User.
  * `Initialization` takes the canonical DEFINITIONS as one flat list (since 2026-12-28;
  * a `Create` per domain carried them before) — supplied, not loaded: the consuming
  * project owns persistence, and these tests supply them from the resource tree through
  * DomainBuilder. It reads the grouping from the definitions themselves — a definition
  * that self-declares is a domain, its members the supplied definitions whose domain
  * pointer names it — and ORDERS the domains from the definitions too (Dev:
  * "the computed dependency order from an empty ontology"): a domain follows every
  * supplied domain its named parents reach, wave by wave, the supplied order kept within
  * a wave; a parent no supplied domain owns is not a constraint (the Editor will say so),
  * and a cycle cannot hang the computation. It mints the Editor over an EMPTY ontology
  * with its own two consumers and, since 2026-12-25, sends the ordered domains as
  * `Latent`s (Dev's reading of 2026-12-22): for each domain first the SKELETON — the
  * domain's name and its members' names, every name coming into being in its initial
  * form — and then one `Latent` per definition, the domain's own included, whose one
  * section is the definition's whole drake surface (`draco.Drake.emit`), so the Editor
  * reads draco's own definitions exactly as an acting user would write them. It notes
  * every Response and keeps the last ontology delivered — so after the run it holds
  * draco's innate ontology, including the definition of itself. Nothing is hand-listed:
  * adding a domain to the corpus never means editing the client. */
class InitializationTest extends AnyFunSuite {
  private def read(path: String): String = new String(Files.readAllBytes(Paths.get(path)), UTF_8)
  private val stem = "draco/dreams/Initialization"
  private def definition: TypeDefinition = io.circe.parser.parse(read(s"src/mods/resources/$stem.json"))
    .flatMap(_.as[TypeDefinition]).fold(error => fail(error.toString), identity)

  test("Initialization Drake and JSON are canonical mutual projections") {
    val source = read(s"src/mods/resources/$stem.drake")
    val parsed = Drake.parse(source)
    assert(parsed.asJson == definition.asJson)
    assert(Drake.emit(definition) == source)
    assert(Drake.emit(parsed) == source)
  }

  test("Initialization Scala is generated from its staged definition; it is the Dreams domain's first member") {
    assert(DracoGenerator.generate(definition, CanonicalScope.scope) == read(s"src/mods/scala/$stem.scala"))
    assert(!Files.exists(Paths.get(s"src/main/scala/$stem.scala")), "duplicate main-tier scaffold")
    assert(Initialization.typeDefinition.typeName == definition.typeName)
    assert(Initialization.typeDefinition.domainAspect.typeName == Dreams.typeDefinition.typeName)
    assert(Dreams.elementTypeNames.contains("Initialization"))
  }

  // --- the canonical domains, supplied in an order the computation must undo ---

  private val canonical: Seq[(String, Seq[String])] = Seq(
    ("Editor", Seq("draco", "dreams", "editor")),
    ("User", Seq("draco", "dreams", "user")),
    ("Dreams", Seq("draco", "dreams")),
    ("Service", Seq("draco", "service")),
    ("GenDrake", Seq("draco", "gendrake")),
    ("GenScala", Seq("draco", "genscala")),
    ("ScalaTarget", Seq("draco", "scalatarget")),
    ("DrakeTarget", Seq("draco", "draketarget")),
    ("Carrier", Seq("draco", "generator", "carrier")),
    ("Generator", Seq("draco", "generator")),
    ("Drake", Seq("draco", "drake")),
    ("Rete", Seq("draco", "rete")),
    ("XML", Seq("draco", "format", "xml")),
    ("Dracon", Seq("draco", "format", "dracon")),
    ("Format", Seq("draco", "format")),
    ("Primes", Seq("draco", "primes")),
    ("Base", Seq("draco", "base")),
    ("Draco", Seq("draco"))
  )
  private def definitionsOf(domains: Seq[(String, Seq[String])]): Seq[TypeDefinition] = domains.flatMap { case (name, pkg) =>
    val domain = DomainBuilder.define(name, pkg)
    domain.typeDefinition +: domain.typeDictionary.elementTypes
  }
  private def supplied: Seq[TypeDefinition] = definitionsOf(canonical)
  private def name(domain: TypeDefinition): String = domain.typeName.name

  test("the domains are read from the definitions: a self-declaring definition is a domain, its members the definitions that point at it") {
    val client = Initialization(supplied)
    assert(client.definitions.size == supplied.size && client.domains.map(name) == canonical.map(_._1), "one domain per self-declaring definition, in the order supplied")
    canonical.foreach { case (domainName, pkg) =>
      val domain = DomainBuilder.define(domainName, pkg)
      val own = client.domains.find(_.typeName == domain.typeDefinition.typeName).getOrElse(fail(s"$domainName is not read as a domain"))
      assert(client.members(own).map(_.typeName) == domain.typeDictionary.elementTypes.map(_.typeName), s"$domainName: the members the domain's dictionary holds, in order")
      assert(!client.members(own).contains(own), "a domain is not its own member")
    }
    assert(client.domains.map(d => client.members(d).size + 1).sum == client.definitions.size, "every supplied definition is a domain or one domain's member")
    // a definition whose domain is not among the supplied belongs to no group and is not sent
    val base = definitionsOf(canonical.filter(_._1 == "Base"))
    val orphan = TypeDefinition(TypeName("Orphan", Seq("nowhere")), _domainAspect = DomainAspect(TypeName("Nowhere", Seq("nowhere"))))
    val partial = Initialization(base :+ orphan)
    assert(partial.domains.map(name) == Seq("Base") && !partial.members(partial.domains.head).contains(orphan))
    assert(!partial.messages.exists(_.name == orphan.typeName) && partial.messages.size == base.size + 1, "Base's skeleton and one surface per Base definition, the orphan unsent")
  }

  test("the order is computed from the definitions: every domain follows the domains its parents reach, Draco first") {
    val client = Initialization(supplied)
    val ordered = client.ordered
    val names = ordered.map(name)
    assert(names.toSet == canonical.map(_._1).toSet && names.size == canonical.size, "nothing lost, nothing duplicated")
    assert(names.head == "Draco", s"every loaded definition is rooted at DracoType, so Draco alone forms the first wave; got $names")
    assert(names.indexOf("Base") > names.indexOf("Draco"), "Cardinal derives Primal")
    assert(names.indexOf("Editor") > names.indexOf("User"), "Actual derives Response")
    ordered.zipWithIndex.foreach { case (domain, position) =>
      client.parents(domain).filter(p => client.domains.exists(d => client.owns(d, p))).foreach { parent =>
        val owner = ordered.indexWhere(d => client.owns(d, parent))
        assert(owner < position, s"${name(domain)} at $position derives ${parent.namePath}, owned by ${name(ordered(owner))} at $owner")
      }
    }
  }

  test("a parent no supplied domain owns is not a constraint, and a cycle cannot hang: the remainder keeps its supplied order") {
    def domainOf(domain: TypeName, member: String, parent: TypeName): Seq[TypeDefinition] = Seq(
      TypeDefinition(domain, _domainAspect = DomainAspect(domain, Seq(member))),
      TypeDefinition(TypeName(member, domain.namePackage),
        _dracoAspect = DracoAspect(_derivation = Seq(TypeName.encoder(parent))),
        _domainAspect = DomainAspect(domain)))
    val a = TypeName("A", Seq("example", "a"))
    val b = TypeName("B", Seq("example", "b"))
    val c = TypeName("C", Seq("example", "c"))
    val cycleA = domainOf(a, "X", TypeName("Y", b.namePackage))
    val cycleB = domainOf(b, "Y", TypeName("X", a.namePackage))
    val dangling = domainOf(c, "Z", TypeName("Nowhere", Seq("nowhere")))
    val client = Initialization(cycleA ++ cycleB ++ dangling)
    assert(client.ordered.map(name) == Seq("C", "A", "B"),
      "C is ready at once (its parent is nobody's); A and B never are, and follow in the order supplied")
    assert(client.parents(dangling.head).map(_.name) == Seq("Nowhere"), "the dangling parent is reported, not hidden; the Editor refuses it")
  }

  test("the messages: for each domain in order, its skeleton and then one whole-surface Latent per definition") {
    val client = Initialization(supplied)
    val messages = client.messages
    assert(messages.size == client.domains.map(d => client.members(d).size + 2).sum, "a skeleton, the domain's own surface and one surface per member")
    assert(messages.size == client.ordered.flatMap(l => client.latents(l)).size)
    val first = messages.head
    assert(first.name.name == "Draco" && first.sections.isEmpty, "Draco's skeleton first")
    assert(first.members.map(_.name).toSet == client.members(client.ordered.head).map(_.typeName.name).toSet)
    var position = 0
    client.ordered.foreach { domain =>
      val skeleton = messages(position)
      assert(skeleton.name == domain.typeName && skeleton.sections.isEmpty, s"${name(domain)}: the skeleton leads")
      assert(skeleton.members == client.members(domain).map(_.typeName), "the skeleton declares the members by name")
      val definitions = client.members(domain).prepended(domain)
      definitions.zipWithIndex.foreach { case (td, i) =>
        val specific = messages(position + 1 + i)
        assert(specific.name == td.typeName && specific.members.isEmpty, s"${td.typeName.namePath}: one Latent of specifics")
        assert(specific.sections == Seq(Drake.emit(td)), "its one section is the definition's whole drake surface")
      }
      position += definitions.size + 1
    }
    assert(position == messages.size)
    assert(messages.exists(_.name == Initialization.typeDefinition.typeName), "the client declares itself")
  }

  test("the endogenous run: from an empty ontology, every canonical domain is accepted and the client holds draco's innate ontology") {
    val client = Initialization(supplied)
    assert(client.initial.domainDictionary.domains.isEmpty && client.ontology.domainDictionary.domains.isEmpty && client.responses.isEmpty && !client.complete)
    val system = ActorSystem(client.editorType.asInstanceOf[Actor[draco.dreams.user.Request]], "initialization")
    try {
      client.run(system ! _)
      val deadline = System.nanoTime() + 300.seconds.toNanos
      while (!client.complete && System.nanoTime() < deadline) Thread.sleep(50)
    } finally {
      system.terminate()
      Await.result(system.whenTerminated, 10.seconds)
    }
    assert(client.complete, s"${client.responses.size} of ${client.messages.size} responses arrived")
    assert(client.accepted, s"refused: ${client.responses.filterNot(_.accepted).flatMap(_.problems.map(p => s"${p.subject.namePath}: ${p.message}"))}")
    val ontology = client.ontology
    assert(ontology.domainDictionary.domains.size == canonical.size)
    assert(client.definitions.forall(td => ontology.defines(td.typeName)))
    assert(ontology.defines(Initialization.typeDefinition.typeName), "the ontology the client built defines the client: the endogenous user")
    val base = ontology.domainDictionary.domains.find(_.typeDefinition.typeName.name == "Base").get
    assert(ontology.dependencies(base).map(_.typeDefinition.typeName.name).toSet == Set("Draco"))
    assert(ontology.derivations.nonEmpty)
    assert(client.initial.domainDictionary.domains.isEmpty, "the empty starting ontology is untouched; the state moved through the consumer")
  }

  test("Initialization round-trips its supplied definitions through JSON; what it derives and its state are not carried") {
    val client = Initialization(definitionsOf(canonical.take(2)))
    val json = client.asJson
    assert(json.hcursor.downField("definitions").succeeded, "the supplied definitions are the one thing carried")
    assert(json.hcursor.downField("ontology").failed && json.hcursor.downField("responses").failed && json.hcursor.downField("messages").failed && json.hcursor.downField("domains").failed)
    val decoded = json.as[Initialization].fold(error => fail(error.toString), identity)
    assert(decoded.definitions.map(_.typeName) == client.definitions.map(_.typeName))
    assert(decoded.domains.map(name) == Seq("Editor", "User"))
    assert(decoded.ontology.domainDictionary.domains.isEmpty && decoded.responses.isEmpty)
  }
}
