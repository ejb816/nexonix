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

/** `Changes` (2026-12-28, the first increment of the User actor's persistence): what the difference between two
  * ontologies asks of an archive, as data. `written` is every definition of `after` that `before` does not hold
  * or holds with a different drake surface; `dereferenced` is every MEMBER of `before` that `after` no longer
  * defines. No actor and no file: the User actor will act on it, and it is tested here without a file system.
  *
  * Why two ontologies and not the Editor's answer: the Actual reports on the one type a Latent named, so a member
  * coming into being leaves its domain's changed `types` list unreported, and a re-declared skeleton names nothing
  * that left. The ontology the Editor delivers after an accepted change holds both. Dev's definition of dereference
  * (2026-12-23) is a member in the Actual domain before the Latent arrives and not after; a domain always references
  * itself and is never dereferenced, so `dereferenced` reads members only. */
class ChangesTest extends AnyFunSuite {
  private def read(path: String): String = new String(Files.readAllBytes(Paths.get(path)), UTF_8)
  private def definitionAt(stem: String): TypeDefinition = io.circe.parser.parse(read(s"src/mods/resources/$stem.json"))
    .flatMap(_.as[TypeDefinition]).fold(error => fail(error.toString), identity)

  private val held: DomainOntology = DomainBuilder.ontology(DomainBuilder.define("Draco", Seq("draco")))
  private val weather = TypeName("Weather", Seq("acme", "weather"))
  private val celsius = TypeName("Celsius", Seq("acme", "weather"))
  private val kelvin  = TypeName("Kelvin", Seq("acme", "weather"))
  private val degrees = "elements\n  fix value Double"
  private def names(definitions: Seq[TypeDefinition]): Seq[String] = definitions.map(_.typeName.name)
  private def paths(typeNames: Seq[TypeName]): Seq[String] = typeNames.map(_.namePath)

  // The six Latents of the measurement, each read against what the one before it left.
  private val declared   = Latent(weather, Seq(celsius)).proposal(held)
  private val arrived    = Latent(kelvin).proposal(declared)
  private val specified  = Latent(celsius, _sections = Seq(degrees)).proposal(arrived)
  private val reading    = Latent(celsius).proposal(specified)
  private val repeated   = Latent(celsius, _sections = Seq(degrees)).proposal(specified)
  private val redeclared = Latent(weather, Seq(kelvin)).proposal(specified)

  test("Changes Drake and JSON are canonical mutual projections, and its Scala is generated from the staged definition") {
    val stem = "draco/dreams/user/Changes"
    val definition = definitionAt(stem)
    val source = read(s"src/mods/resources/$stem.drake")
    val parsed = Drake.parse(source)
    assert(parsed.asJson == definition.asJson)
    assert(Drake.emit(definition) == source && Drake.emit(parsed) == source)
    assert(DracoGenerator.generate(definition, CanonicalScope.scope) == read(s"src/mods/scala/$stem.scala"))
    assert(Changes.typeDefinition.typeName == definition.typeName)
  }

  test("the shape: two ontologies in, the definitions to write and the names to dereference out; a member of User, lazy, naming no file") {
    val td = Changes.typeDefinition
    assert(td.dracoAspect.elements.map(_.name) == Seq("before", "after", "written", "dereferenced"))
    assert(td.dracoAspect.elements.map(e => TypeForm.text(e.valueType.json)) == Seq("DomainOntology", "DomainOntology", "[TypeDefinition]", "[TypeName]"))
    assert(td.dracoAspect.factory.parameters.map(_.name) == Seq("before", "after"))
    assert(td.dracoAspect.globalElements.map(_.name) == Seq("definitions", "changed"))
    assert(DracoAspect.parents(definitionAt("draco/dreams/user/Changes").dracoAspect).isEmpty && td.ruleAspect.fold(true, _ => false) && td.actorAspect.fold(true, _ => false))
    assert(td.domainAspect.typeName == User.typeDefinition.typeName && User.elementTypeNames.contains("Changes"))
    val surface = read("src/mods/resources/draco/dreams/user/Changes.drake")
    assert(!surface.contains("scala.") && !surface.contains("java."), "the judgment names no host class and no file")
    var reads = 0
    val counted = Changes({ reads += 1; held }, { reads += 1; declared })
    assert(reads == 0, "a factory argument is by-name: nothing is evaluated at the call")
    assert(names(counted.written) == Seq("Weather", "Celsius") && counted.dereferenced.isEmpty && counted.written.size == 2 && reads == 2, "each ontology read once")
  }

  test("what changed, Latent by Latent: the domain's own definition is written when a member arrives, a dropped member is dereferenced, a read and a repeat change nothing") {
    val skeleton = Changes(held, declared)
    assert(names(skeleton.written) == Seq("Weather", "Celsius") && skeleton.dereferenced.isEmpty, "a skeleton: the domain and its member, each in its initial form")
    assert(skeleton.written.map(Drake.emit(_)) == Seq("type Weather\ndomain acme weather Weather\n  types [\n    Celsius\n  ]\n", "type Celsius\ndomain acme weather Weather\n"))

    val member = Changes(declared, arrived)
    assert(names(member.written) == Seq("Weather", "Kelvin") && member.dereferenced.isEmpty,
      "a member coming into being changes TWO definitions: its own and its domain's, whose `types` list gained the name")
    assert(Latent(kelvin).subject(declared).typeName == kelvin && Latent(kelvin).contents(declared).isEmpty, "the answer to that Latent reports the member alone")

    val section = Changes(arrived, specified)
    assert(names(section.written) == Seq("Celsius") && section.dereferenced.isEmpty)
    assert(section.written.head.dracoAspect.elements.map(_.name) == Seq("value"), "written is the definition as now held")

    assert(reading eq specified, "a held name alone proposes what is held")
    val read = Changes(specified, reading)
    assert(read.written.isEmpty && read.dereferenced.isEmpty)

    assert(!(repeated eq specified), "a section sent again is parsed into a new, equal definition")
    val again = Changes(specified, repeated)
    assert(again.written.isEmpty && again.dereferenced.isEmpty, "equal by surface: nothing to write though the ontology is another instance")

    val dropped = Changes(specified, redeclared)
    assert(names(dropped.written) == Seq("Weather") && paths(dropped.dereferenced) == Seq("acme.weather.Celsius"),
      "a re-declared skeleton: the domain's list is written and the member it no longer lists is dereferenced")
    assert(Latent(weather, Seq(kelvin)).contents(specified).map(_.typeName.name) == Seq("Kelvin"), "the answer names what remains, nothing that left")
  }

  test("over whole ontologies: everything from nothing, nothing from itself, and a domain is never dereferenced") {
    val everything = Changes(DomainOntology(), held)
    val all = held.domainDictionary.domains.flatMap(d => d.typeDefinition +: d.typeDictionary.elementTypes)
    assert(everything.written.size == all.size && all.size > 50 && everything.dereferenced.isEmpty)
    assert(everything.written.map(_.typeName.namePath) == all.map(_.typeName.namePath), "in the order composed, each domain's own definition and then its members")
    assert(Changes.definitions(held).map(_.typeName.namePath) == all.map(_.typeName.namePath))
    val nothing = Changes(held, held)
    assert(nothing.written.isEmpty && nothing.dereferenced.isEmpty)
    assert(Changes(DomainOntology(), DomainOntology()).written.isEmpty)

    // No request removes a domain. Compared with an ontology that lacks one, its members are reported and its own name is not.
    val without = Changes(specified, held)
    assert(without.written.isEmpty && paths(without.dereferenced) == Seq("acme.weather.Celsius", "acme.weather.Kelvin"))
    assert(!without.dereferenced.exists(_.namePath == weather.namePath), "a domain always references itself: it is never dereferenced")
    val emptied = Changes(held, DomainOntology())
    assert(emptied.written.isEmpty && emptied.dereferenced.size == held.domainDictionary.domains.map(_.typeDictionary.elementTypes.size).sum)
    assert(!emptied.dereferenced.exists(name => held.holds(name)))
  }

  test("changed is by drake surface: the same definition, an equal one and a different one; a listed name nothing declared is a definition like any other") {
    val member = Request.definitionOf(specified, celsius).fold(fail("Celsius not held"), identity)
    assert(!Changes.changed(specified, member), "the definition itself")
    val equal = Drake.parse(Drake.emit(member))
    assert(!(equal eq member) && !Changes.changed(specified, equal), "an equal definition, another instance")
    assert(Changes.changed(specified, Drake.update(member, Seq("elements\n  fix value Int"))), "a different surface")
    assert(Changes.changed(held, member), "a name the earlier ontology does not hold")

    // A domain's `types` section listing a name nothing declared leaves a name-only placeholder in its dictionary.
    val listing = Latent(weather, _sections = Seq("domain acme weather Weather\n  types [\n    Celsius\n    Kelvin\n    Ghost\n  ]")).proposal(specified)
    val listed = Changes(specified, listing)
    assert(names(listed.written) == Seq("Weather", "Ghost") && listed.dereferenced.isEmpty)
    assert(TypeDefinition.isStub(listed.written.last) && Drake.emit(listed.written.last) == "type Ghost\n", "the placeholder's surface is its name alone")
    val unlisted = Changes(listing, specified)
    assert(names(unlisted.written) == Seq("Weather") && paths(unlisted.dereferenced) == Seq("acme.weather.Ghost"))
  }

  test("through the Editor: the answers alone do not say what to persist, the differences between the ontologies it delivers do") {
    val requests: Seq[Request] = Seq(
      Latent(weather, Seq(celsius)),
      Latent(kelvin),
      Latent(celsius, _sections = Seq(degrees)),
      Latent(celsius),
      Latent(weather, Seq(kelvin)))
    val responses = new CopyOnWriteArrayList[Response]()
    val ontologies = new CopyOnWriteArrayList[DomainOntology]()
    val system = ActorSystem(Editor.actorType(held, r => { responses.add(r); () }, o => { ontologies.add(o); () }).asInstanceOf[Actor[Request]], "changesEditor")
    try {
      requests.foreach(system ! _)
      val deadline = System.nanoTime() + 10.seconds.toNanos
      while ((responses.size < requests.size || ontologies.size < 4) && System.nanoTime() < deadline) Thread.sleep(20)
    } finally {
      system.terminate()
      Await.result(system.whenTerminated, 5.seconds)
    }
    val actuals = responses.asScala.toSeq.map { case a: Actual => a; case other => fail(s"not an Actual: $other") }
    assert(actuals.size == 5 && actuals.forall(_.accepted), s"${actuals.flatMap(_.problems.map(_.message))}")
    assert(actuals.map(a => (a.definition.typeName.name, a.members.map(_.typeName.name))) ==
      Seq(("Weather", Seq("Celsius")), ("Kelvin", Seq()), ("Celsius", Seq()), ("Celsius", Seq()), ("Weather", Seq("Kelvin"))),
      "each answer reports the one type its Latent named: Kelvin's does not carry Weather's changed list, the last names nothing that left")
    val delivered = ontologies.asScala.toSeq
    assert(delivered.size == 4, "an ontology is delivered on an accepted change only: not for the read")
    val changes = (held +: delivered).sliding(2).map { case Seq(before, after) => Changes(before, after) }.toSeq
    assert(changes.map(c => (names(c.written), paths(c.dereferenced))) == Seq(
      (Seq("Weather", "Celsius"), Seq()),
      (Seq("Weather", "Kelvin"), Seq()),
      (Seq("Celsius"), Seq()),
      (Seq("Weather"), Seq("acme.weather.Celsius"))))
    // Applied in order to an archive that starts empty, the changes reproduce what the Editor holds of the domain.
    val archive = changes.foldLeft(Map.empty[String, String]) { (files, c) =>
      (files -- paths(c.dereferenced)) ++ c.written.map(td => td.typeName.namePath -> Drake.emit(td))
    }
    val heldNow = Changes.definitions(delivered.last).filter(_.typeName.namePackage == weather.namePackage).map(td => td.typeName.namePath -> Drake.emit(td)).toMap
    assert(archive == heldNow && archive.keySet == Set("acme.weather.Weather", "acme.weather.Kelvin"))
  }
}
