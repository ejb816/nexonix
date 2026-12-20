package draco.dreams

import draco._
import io.circe.syntax._
import org.scalatest.funsuite.AnyFunSuite

import java.nio.charset.StandardCharsets.UTF_8
import java.nio.file.{Files, Paths}

/** The Dreams COMMAND RULES (Dev's split of 2026-12-18, accepted 2026-12-19): the rules that know nothing of any
  * particular domain and judge a command against what is HELD alone. `Held` is the held ontology as a Dreams fact,
  * and the four rules insert a Problem naming the command's type: `CreateTaken` when a create names a type the
  * ontology already holds, `ReadUnknown`, `UpdateUnknown` and `DeleteUnknown` when the other three name one it
  * does not. They are generated rule companions, so the Editor can register them when it is rewired to Dreams;
  * nothing fires them yet. The target ontology's own Problem rules are the other set, outside Dreams. */
class CommandRulesTest extends AnyFunSuite {
  private def read(path: String): String = new String(Files.readAllBytes(Paths.get(path)), UTF_8)
  private def definitionAt(stem: String): TypeDefinition = io.circe.parser.parse(read(s"src/mods/resources/$stem.json"))
    .flatMap(_.as[TypeDefinition]).fold(error => fail(error.toString), identity)

  private val pkg = Seq("draco", "dreams")
  private val trios = Seq(
    ("Held", () => Held.typeDefinition),
    ("CreateTaken", () => CreateTaken.typeDefinition),
    ("ReadUnknown", () => ReadUnknown.typeDefinition),
    ("UpdateUnknown", () => UpdateUnknown.typeDefinition),
    ("DeleteUnknown", () => DeleteUnknown.typeDefinition),
    ("UpdateMalformed", () => UpdateMalformed.typeDefinition)
  )

  trios.foreach { case (name, companion) =>
    val stem = s"${pkg.mkString("/")}/$name"

    test(s"$name Drake and JSON are canonical mutual projections") {
      val definition = definitionAt(stem)
      val source = read(s"src/mods/resources/$stem.drake")
      val parsed = Drake.parse(source)
      assert(parsed.asJson == definition.asJson)
      assert(Drake.emit(definition) == source)
      assert(Drake.emit(parsed) == source)
    }

    test(s"$name Scala is generated from its staged definition") {
      val definition = definitionAt(stem)
      assert(DracoGenerator.generate(definition, CanonicalScope.scope) == read(s"src/mods/scala/$stem.scala"))
      assert(!Files.exists(Paths.get(s"src/main/scala/$stem.scala")), "duplicate main-tier scaffold")
      assert(companion().typeName == definition.typeName)
    }
  }

  test("Held is the held ontology as a Dreams fact; the five command rules are rule members of Dreams, fifteen in all") {
    assert(Held.typeDefinition.dracoAspect.elements.map(_.name) == Seq("ontology"))
    assert(Held.typeDefinition.ruleAspect.fold(true, _ => false), "a fact, not a rule")
    Seq(CreateTaken, ReadUnknown, UpdateUnknown, DeleteUnknown, UpdateMalformed).foreach { r =>
      assert(r.typeDefinition.ruleAspect.fold(false, _ => true), s"${r.typeDefinition.typeName.name} is a rule")
      assert(r.typeDefinition.ruleAspect.fold(Seq.empty[String], _.pattern.variables.map(_.name)) == Seq(r.typeDefinition.typeName.name.head.toLower.toString, "h"))
    }
    assert(Dreams.elementTypeNames.size == 15 && Seq("Held", "CreateTaken", "ReadUnknown", "UpdateUnknown", "DeleteUnknown", "UpdateMalformed").forall(Dreams.elementTypeNames.contains))
    val loaded = DomainBuilder.define("Dreams", pkg)
    assert(loaded.typeDictionary.size == 15)
    assert(loaded.typeDictionary.elementTypes.forall(m => !TypeDefinition.isStub(m)))
    assert(DomainBuilder.validate(loaded).isEmpty)
  }

  test("the command rules fire over a command and the Held fact in a bare session: a taken name denies a create, an unknown name the others") {
    val knowledge = Rule.knowledgeService.newKnowledge("DreamsCommandRulesProbe")
    Seq(CreateTaken.ruleType, ReadUnknown.ruleType, UpdateUnknown.ruleType, DeleteUnknown.ruleType, CollectProblems.ruleType).foreach(_.pattern(knowledge))
    val held = DomainBuilder.ontology(DomainBuilder.define("Draco", Seq("draco")), DomainBuilder.define("Base", Seq("draco", "base")))
    def judged(command: Command): Seq[Problem] = {
      val problems = scala.collection.mutable.ArrayBuffer.empty[Problem]
      val session = knowledge.newStatefulSession(org.evrete.api.ActivationMode.CONTINUOUS)
      session.set("problems", problems)
      session.insert(Seq(command): _*)
      session.insert(Seq(Held(held)): _*)
      session.fire()
      session.close()
      problems.toSeq
    }
    val typeName = TypeName("TypeName", Seq("draco"))          // a member the ontology holds
    val base = TypeName("Base", Seq("draco", "base"))         // a domain it holds
    val fresh = TypeName("Celsius", Seq("acme", "weather"))   // a name it does not
    val taken = judged(Create(typeName))
    assert(taken.map(_.subject) == Seq(typeName) && taken.map(_.message) == Seq("type draco.TypeName is already in the held ontology"), "CreateTaken")
    assert(judged(Create(base)).map(_.message) == Seq("type draco.base.Base is already in the held ontology"), "a domain's own name is held too")
    assert(judged(Create(fresh)).isEmpty, "a fresh name is free to create")
    assert(judged(Read(fresh)).map(_.message) == Seq("type acme.weather.Celsius is not in the held ontology"), "ReadUnknown")
    assert(judged(Update(fresh, Seq("elements [ fix degrees Double ]"))).map(_.message) == Seq("type acme.weather.Celsius is not in the held ontology"), "UpdateUnknown")
    assert(judged(Delete(fresh)).map(_.message) == Seq("type acme.weather.Celsius is not in the held ontology"), "DeleteUnknown")
    Seq(Read(typeName), Update(typeName, Seq.empty), Delete(typeName)).foreach(c => assert(judged(c).isEmpty, "a held name passes the command rules; what else may be said is the target's rules' judgment"))
    assert(judged(Create(TypeName("TypeName", Seq("acme")))).isEmpty, "held is by name AND package")
  }

  test("UpdateMalformed: a section the parser refuses against the held definition denies the update, one Problem per reason; a good one is silent") {
    val knowledge = Rule.knowledgeService.newKnowledge("DreamsUpdateMalformedProbe")
    Seq(UpdateMalformed.ruleType, UpdateUnknown.ruleType, CollectProblems.ruleType).foreach(_.pattern(knowledge))
    val held = DomainBuilder.ontology(DomainBuilder.define("Draco", Seq("draco")))
    def judged(command: Command): Seq[Problem] = {
      val problems = scala.collection.mutable.ArrayBuffer.empty[Problem]
      val session = knowledge.newStatefulSession(org.evrete.api.ActivationMode.CONTINUOUS)
      session.set("problems", problems)
      session.insert(Seq(command): _*)
      session.insert(Seq(Held(held)): _*)
      session.fire()
      session.close()
      problems.toSeq
    }
    val source = TypeName("Source", Seq("draco"))
    assert(judged(Update(source, Seq("elements\n  fix degrees Double"))).isEmpty, "a section that parses is the target's rules' business")
    val bad = judged(Update(source, Seq("nonsense here")))
    assert(bad.map(_.subject) == Seq(source) && bad.map(_.message) == Seq("Drake.parse: unexpected section 'nonsense' in Source"))
    assert(judged(Update(source, Seq("type Target"))).map(_.message) == Seq("Drake.update: a section names Target, the held definition is Source"))
    assert(judged(Update(source, Seq("   "))).map(_.message) == Seq("Drake.update: an empty section for Source"))
    val two = judged(Update(source, Seq("nonsense here", "elements\n  fix degrees Double", "type Target")))
    assert(two.size == 2, "one Problem per refused section; the good one between them applies")
    assert(judged(Update(TypeName("Nowhere", Seq("no", "such")), Seq("nonsense here"))).map(_.message) == Seq("type no.such.Nowhere is not in the held ontology"),
      "an unknown name is UpdateUnknown's alone; its sections are not read")
  }
}
