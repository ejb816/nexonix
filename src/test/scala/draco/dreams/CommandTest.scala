package draco.dreams

import draco._
import io.circe.syntax._
import org.scalatest.funsuite.AnyFunSuite

import java.nio.charset.StandardCharsets.UTF_8
import java.nio.file.{Files, Paths}

/** The Dreams COMMAND vocabulary (Dev's layout of 2026-12-15, accepted 2026-12-19): `Command` is the
  * abstract head, and `Create`, `Read`, `Update` and `Delete` derive it, each naming the type it
  * concerns. `create` establishes a type name in the target ontology; `update` carries drake
  * sections, each one keyword-headed section of a surface; `read` and `delete` name alone.
  * Nothing is wired to them yet: the Editor still runs on the `draco.dreams.user` request family,
  * which retires when the Editor is rewired to Dreams. The four simple names are therefore NOT
  * unique across the ontology while both families exist, so every body that names one of the old
  * four spells it in full (`draco.dreams.user.Create`), the convention for a non-unique simple
  * name since the sentient surfaces of 2026-10-31. */
class CommandTest extends AnyFunSuite {
  private def read(path: String): String = new String(Files.readAllBytes(Paths.get(path)), UTF_8)
  private def definitionAt(stem: String): TypeDefinition = io.circe.parser.parse(read(s"src/mods/resources/$stem.json"))
    .flatMap(_.as[TypeDefinition]).fold(error => fail(error.toString), identity)

  private val pkg = Seq("draco", "dreams")
  private val trios = Seq(
    ("Command", () => Command.typeDefinition),
    ("Create", () => Create.typeDefinition),
    ("Read", () => Read.typeDefinition),
    ("Update", () => Update.typeDefinition),
    ("Delete", () => Delete.typeDefinition)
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

  test("Command is the abstract head: one bodiless proposal, no factory; the four commands derive it and name a type") {
    val head = Command.typeDefinition
    assert(head.dracoAspect.elements.map(_.name) == Seq("proposal") && head.dracoAspect.factory.valueType.isNull)
    assert(head.dracoAspect.elements.head.body.isEmpty, "the head declares proposal and leaves its body to each command")
    assert(DracoAspect.parents(definitionAt("draco/dreams/Command").dracoAspect).isEmpty, "no authored parent: the head is rooted implicitly")
    Seq(Create, Read, Update, Delete).foreach { c =>
      assert(DracoAspect.parents(c.typeDefinition.dracoAspect) == Seq(head.typeName))
      assert(c.typeDefinition.dracoAspect.elements.map(_.name).head == "name")
      assert(TypeForm.text(c.typeDefinition.dracoAspect.elements.head.valueType.json) == "TypeName")
    }
    assert(Update.typeDefinition.dracoAspect.elements.map(_.name) == Seq("name", "sections", "proposal"))
    assert(TypeForm.text(Update.typeDefinition.dracoAspect.elements(1).valueType.json) == "[Text]")
  }

  test("Dreams lists the head and the four commands beside Initialization") {
    assert(Seq("Command", "Create", "Delete", "Read", "Update").forall(Dreams.elementTypeNames.contains))
    val loaded = DomainBuilder.define("Dreams", pkg)
    assert(loaded.typeDictionary.size == Dreams.elementTypeNames.size)
    assert(loaded.typeDictionary.elementTypes.forall(m => !TypeDefinition.isStub(m)))
  }

  test("a command carries the name it was given; the by-name argument is evaluated once, on first read") {
    val target = TypeName("Celsius", Seq("acme", "weather"))
    var evaluations = 0
    val create = Create({ evaluations += 1; target })
    assert(evaluations == 0)
    assert(create.name == target && create.name == target)
    assert(evaluations == 1)
    assert(Read(target).name == target && Delete(target).name == target)
    val update = Update(target, Seq("elements\n  fix degrees Double", "domain acme weather Weather"))
    assert(update.name == target && update.sections.size == 2)
    assert(Create.Null.name == null && Update.Null.sections.isEmpty)
  }

  test("the four commands round-trip through their codecs; an Update with no sections decodes to none") {
    val target = TypeName("Celsius", Seq("acme", "weather"))
    def roundTrip[T: io.circe.Encoder: io.circe.Decoder](value: T): T =
      value.asJson.as[T].fold(error => fail(error.toString), identity)
    assert(roundTrip(Create(target)).name == target)
    assert(roundTrip(Read(target)).name == target)
    assert(roundTrip(Delete(target)).name == target)
    val update = roundTrip(Update(target, Seq("elements\n  fix degrees Double")))
    assert(update.name == target && update.sections == Seq("elements\n  fix degrees Double"))
    val bare = io.circe.parser.parse(s"""{"name": ${target.asJson.noSpaces}}""").flatMap(_.as[Update])
      .fold(error => fail(error.toString), identity)
    assert(bare.name == target && bare.sections.isEmpty)
  }
}
