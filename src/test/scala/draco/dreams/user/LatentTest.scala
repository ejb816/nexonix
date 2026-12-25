package draco.dreams.user

import draco._
import draco.dreams.editor.{Actual, Editor}
import io.circe.syntax._
import org.apache.pekko.actor.typed.ActorSystem
import org.scalatest.funsuite.AnyFunSuite

import java.nio.charset.StandardCharsets.UTF_8
import java.nio.file.{Files, Paths}
import java.util.concurrent.CopyOnWriteArrayList
import scala.concurrent.Await
import scala.concurrent.duration._
import scala.jdk.CollectionConverters._

/** `Latent` in Dev's meaning (2026-12-20, accepted for members 2026-12-22): a declaration of state the Editor
  * reads against what it holds. `name` with `members` is a domain's name SKELETON; `name` with `sections` is one
  * type's specifics; `name` alone names what is held or what comes into being. The five cases: a name not held
  * with members is a skeleton, every name in its initial form, the domain found by the name's package; a held
  * name with members is the skeleton RE-DECLARED, a listed member not yet held coming into being and a held
  * member no longer listed DEREFERENCED; a held name with sections has its slots replaced by the parser from the
  * held form; a held name alone is a read; a name not held alone comes into being in its initial form. Every
  * case is idempotent, and after every reading the target's Problem rules judge the result. A name not held WITH
  * sections, outside the five, is read as the type coming into being with those specifics. The Editor as it
  * stands already carries a Latent: message type Request, `proposal`, `subject`, `contents`, the five core rules.
  * A section the parser refuses is DATA since step (3): `refusals(accepted)` names each reason against the held or
  * initial form, a Latent carrying one proposes the accepted ontology unchanged, and the Editor's rule
  * `LatentMalformed` denies it with those reasons as Problems before anything is read. */
class LatentTest extends AnyFunSuite {
  private def read(path: String): String = new String(Files.readAllBytes(Paths.get(path)), UTF_8)
  private def definitionAt(stem: String): TypeDefinition = io.circe.parser.parse(read(s"src/mods/resources/$stem.json"))
    .flatMap(_.as[TypeDefinition]).fold(error => fail(error.toString), identity)

  private val held: DomainOntology =
    DomainBuilder.ontology(DomainBuilder.define("Draco", Seq("draco")), DomainBuilder.define("Base", Seq("draco", "base")))
  private val weather    = TypeName("Weather", Seq("acme", "weather"))
  private val celsius    = TypeName("Celsius", Seq("acme", "weather"))
  private val kelvin     = TypeName("Kelvin", Seq("acme", "weather"))
  private val fahrenheit = TypeName("Fahrenheit", Seq("acme", "weather"))
  private def domainOf(ontology: DomainOntology, name: TypeName): DomainType =
    ontology.domainDictionary.domains.find(_.typeDefinition.typeName.namePath == name.namePath).getOrElse(fail(s"no domain ${name.namePath}"))
  private def memberNames(ontology: DomainOntology, domain: TypeName): Seq[String] =
    domainOf(ontology, domain).typeDictionary.elementTypes.map(_.typeName.name)
  private def memberOf(ontology: DomainOntology, name: TypeName): TypeDefinition =
    domainOf(ontology, weather).typeDictionary.elementTypes.find(_.typeName.name == name.name).getOrElse(fail(s"no member ${name.namePath}"))
  private def shape(ontology: DomainOntology): Seq[(io.circe.Json, Seq[io.circe.Json])] =
    ontology.domainDictionary.domains.map(d => (d.typeDefinition.asJson, d.typeDictionary.elementTypes.map(_.asJson)))
  private val skeleton: DomainOntology = Latent(weather, Seq(celsius, kelvin)).proposal(held)

  test("Latent Drake and JSON are canonical mutual projections, and its Scala is generated from the staged definition") {
    val stem = "draco/dreams/user/Latent"
    val definition = definitionAt(stem)
    val source = read(s"src/mods/resources/$stem.drake")
    val parsed = Drake.parse(source)
    assert(parsed.asJson == definition.asJson)
    assert(Drake.emit(definition) == source && Drake.emit(parsed) == source)
    assert(DracoGenerator.generate(definition, CanonicalScope.scope) == read(s"src/mods/scala/$stem.scala"))
    assert(Latent.typeDefinition.typeName == definition.typeName)
  }

  test("the shape: name, members and sections, a factory defaulting the two lists, deriving Request and implementing its three dyns") {
    val td = Latent.typeDefinition
    assert(DracoAspect.parents(td.dracoAspect) == Seq(Request.typeDefinition.typeName))
    assert(td.dracoAspect.elements.map(_.name) == Seq("name", "members", "sections", "proposal", "subject", "contents", "present", "refusals", "declaring", "placing", "dereferencing"))
    assert(td.dracoAspect.factory.parameters.map(_.name) == Seq("name", "members", "sections"))
    assert(Seq("[TypeName]", "[Text]") == td.dracoAspect.elements.slice(1, 3).map(e => TypeForm.text(e.valueType.json)))
    val bare = Latent(weather)
    assert(bare.isInstanceOf[Request] && bare.members.isEmpty && bare.sections.isEmpty)
    var reads = 0
    val counted = Latent({ reads += 1; weather })
    assert(reads == 0, "a factory argument is by-name: nothing is evaluated at the call")
    assert(counted.name == weather && counted.name == weather && reads == 1, "evaluated once, on first read")
    val decoded = Latent.decoder.decodeJson(Latent(celsius, _sections = Seq("elements")).asJson).fold(e => fail(e.toString), identity)
    assert(decoded.name == celsius && decoded.members.isEmpty && decoded.sections == Seq("elements"), "the codec elides the empty lists and reads them back empty")
  }

  test("a name not held with members is a skeleton: the domain self-declaring and every member in its initial form, judged quiet") {
    val domain = domainOf(skeleton, weather)
    assert(domain.typeDefinition.domainAspect.typeName == weather && domain.typeDefinition.domainAspect.elementTypeNames == Seq("Celsius", "Kelvin"))
    assert(memberNames(skeleton, weather) == Seq("Celsius", "Kelvin"))
    assert(Drake.emit(memberOf(skeleton, celsius)) == "type Celsius\ndomain acme weather Weather\n", "Source's shape")
    assert(held.domainDictionary.domains.size == 2 && skeleton.domainDictionary.domains.size == 3, "the held ontology is untouched")
    assert(ProblemsOf.problems(skeleton).isEmpty, "domain and members in one declaration: every definition complete, the core rules quiet")
    val latent = Latent(weather, Seq(celsius, kelvin))
    assert(latent.subject(held).asJson == domain.typeDefinition.asJson, "the subject is the named definition as the proposal holds it")
    assert(latent.contents(held).map(_.typeName.name) == Seq("Celsius", "Kelvin"), "the contents are the domain's members")
  }

  test("a held name with members is the skeleton re-declared: idempotent when unchanged, a new member arriving, an omitted member dereferenced") {
    assert(Latent(weather, Seq(celsius, kelvin)).proposal(skeleton) == skeleton, "the same declaration again changes nothing")
    val redeclared = Latent(weather, Seq(kelvin, fahrenheit)).proposal(skeleton)
    assert(memberNames(redeclared, weather) == Seq("Kelvin", "Fahrenheit"), "Celsius, no longer listed, is dereferenced; Fahrenheit comes into being")
    assert(domainOf(redeclared, weather).typeDefinition.domainAspect.elementTypeNames == Seq("Kelvin", "Fahrenheit"))
    assert(!redeclared.defines(celsius) && redeclared.defines(fahrenheit))
    assert(ProblemsOf.problems(redeclared).isEmpty)
    assert(Latent(weather, Seq(kelvin, fahrenheit)).proposal(redeclared) == redeclared, "idempotent after the change too")
    val dependent = Latent(kelvin, _sections = Seq("type Kelvin from acme weather Celsius")).proposal(skeleton)
    assert(DracoAspect.parents(memberOf(dependent, kelvin).dracoAspect) == Seq(celsius))
    val orphaning = Latent(weather, Seq(kelvin)).proposal(dependent)
    assert(ProblemsOf.problems(orphaning).map(_.subject.name) == Seq("Kelvin"), "a dereference is judged by the target's rules: Kelvin's parent is gone")
  }

  test("a held name with sections has its slots replaced from the held form; a held name alone is a read; a name not held alone is its initial form") {
    val specified = Latent(celsius, _sections = Seq("elements\n  fix degrees Double", "factory\n  parameters\n    par degrees Double")).proposal(skeleton)
    val member = memberOf(specified, celsius)
    assert(member.dracoAspect.elements.map(_.name) == Seq("degrees") && member.dracoAspect.factory.parameters.map(_.name) == Seq("degrees"))
    assert(member.domainAspect.typeName == weather && domainOf(specified, weather).typeDefinition == domainOf(skeleton, weather).typeDefinition, "the domain line and the domain are untouched")
    assert(ProblemsOf.problems(specified).isEmpty)
    assert(shape(Latent(celsius, _sections = Seq("elements\n  fix degrees Double", "factory\n  parameters\n    par degrees Double")).proposal(specified)) == shape(specified), "idempotent")
    val sameLatent = Latent(celsius, _sections = Seq("elements\n  fix degrees Double"))
    assert(sameLatent.subject(skeleton).dracoAspect.elements.map(_.name) == Seq("degrees") && sameLatent.contents(skeleton).isEmpty, "a member's subject is the member as proposed; a member has no contents")
    val reading = Latent(weather)
    assert((reading.proposal(skeleton) eq skeleton) && reading.subject(skeleton).asJson == domainOf(skeleton, weather).typeDefinition.asJson && reading.contents(skeleton).size == 2, "a held name alone reads")
    val withDomain = Latent(weather).proposal(held)
    assert(Drake.emit(domainOf(withDomain, weather).typeDefinition) == "type Weather\ndomain acme weather Weather\n", "the first name in a package is the domain, self-declaring")
    val withMember = Latent(celsius).proposal(withDomain)
    assert(Drake.emit(memberOf(withMember, celsius)) == "type Celsius\ndomain acme weather Weather\n" && domainOf(withMember, weather).typeDefinition.domainAspect.elementTypeNames == Seq("Celsius"))
    val specifiedAtBirth = Latent(kelvin, _sections = Seq("elements\n  fix degrees Double")).proposal(withMember)
    assert(memberOf(specifiedAtBirth, kelvin).dracoAspect.elements.map(_.name) == Seq("degrees") && memberNames(specifiedAtBirth, weather) == Seq("Celsius", "Kelvin"),
      "a name not held with sections comes into being with those specifics")
    val malformed = Latent(celsius, _sections = Seq("nonsense here", "elements\n  fix degrees Double"))
    assert(malformed.refusals(skeleton) == Seq("Drake.parse: unexpected section 'nonsense' in Celsius"), "the parser's refusal as data, one reason per refused section")
    assert((malformed.proposal(skeleton) eq skeleton) && malformed.subject(skeleton).asJson == memberOf(skeleton, celsius).asJson,
      "a Latent carrying a refused section proposes the accepted ontology unchanged and reports the member as held; nothing is read lazily")
    assert(Latent(kelvin, _sections = Seq("type Target")).refusals(withMember) == Seq("Drake.update: a section names Target, the held definition is Kelvin"),
      "a name not yet held is judged against its initial form")
    assert(Latent(celsius).refusals(skeleton).isEmpty && Latent(weather, Seq(celsius)).refusals(skeleton).isEmpty && sameLatent.refusals(skeleton).isEmpty)
  }

  private case class Delivered(actuals: Seq[Actual], ontologies: Seq[DomainOntology])
  private def deliveries(initial: DomainOntology, requests: Seq[Request], name: String): Delivered = {
    val responses = new CopyOnWriteArrayList[Response]()
    val ontologies = new CopyOnWriteArrayList[DomainOntology]()
    val system = ActorSystem(Editor.actorType(initial, r => { responses.add(r); () }, o => { ontologies.add(o); () }).asInstanceOf[Actor[Request]], name)
    try {
      requests.foreach(system ! _)
      val deadline = System.nanoTime() + 10.seconds.toNanos
      while (responses.size < requests.size && System.nanoTime() < deadline) Thread.sleep(20)
    } finally {
      system.terminate()
      Await.result(system.whenTerminated, 5.seconds)
    }
    Delivered(responses.asScala.toSeq.map { case a: Actual => a; case other => fail(s"not an Actual: $other") }, ontologies.asScala.toSeq)
  }

  test("through the Editor as it stands: a skeleton is accepted and delivered, the same skeleton again delivers nothing, a dereference its rules refuse is denied") {
    val declared = deliveries(held, Seq(
      Latent(weather, Seq(celsius, kelvin)),
      Latent(weather, Seq(celsius, kelvin)),
      Latent(kelvin, _sections = Seq("type Kelvin from acme weather Celsius")),
      Latent(celsius, _sections = Seq("nonsense here")),
      Latent(weather, Seq(kelvin)),
      Latent(weather)), "latentEditor")
    val Seq(first, again, specified, malformed, orphaning, reading) = declared.actuals
    assert(first.accepted && first.definition.typeName == weather && first.members.map(_.typeName.name) == Seq("Celsius", "Kelvin"), s"${first.problems.map(_.message)}")
    assert(again.accepted && again.members.size == 2)
    assert(specified.accepted && DracoAspect.parents(specified.definition.dracoAspect) == Seq(celsius))
    assert(!malformed.accepted && malformed.problems.map(p => (p.subject.name, p.message)) == Seq(("Celsius", "Drake.parse: unexpected section 'nonsense' in Celsius")),
      "LatentMalformed denies a section the parser refuses, before anything is read; the Editor keeps running")
    assert(malformed.definition.typeName == celsius, "the Actual reports the member as held")
    assert(!orphaning.accepted && orphaning.problems.map(_.subject.name) == Seq("Kelvin"), "the dereference of Celsius would orphan Kelvin: DerivationResolvable refuses, the state is unchanged")
    assert(reading.accepted && reading.members.map(_.typeName.name) == Seq("Celsius", "Kelvin"), "a read afterwards shows both members still held")
    assert(declared.ontologies.size == 2, "an ontology is delivered on an accepted CHANGE only: the skeleton and the specification, not the repeat, the two refusals or the read")
    assert(declared.ontologies.last.defines(celsius) && declared.ontologies.last.defines(kelvin))
  }
}
