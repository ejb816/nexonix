package draco.dreams

import draco._
import io.circe.syntax._
import org.scalatest.funsuite.AnyFunSuite

import java.nio.charset.StandardCharsets.UTF_8
import java.nio.file.{Files, Paths}

/** The Dreams ANSWER vocabulary (Dev's outcome model of 2026-12-18, accepted 2026-12-19): every command is
  * answered with one of two kinds. `Answer` is the abstract head, naming the type the command named;
  * `Accepted` derives it and carries the definition as held (as now held after a create or update, as
  * held for a read, as it was for a delete); `Denied` derives it and carries the Problems the command
  * rules or the target ontology's rules raised. Nothing is wired to them yet: no rule inserts an answer
  * and the Editor still answers through the `draco.dreams.user` Response family. `Accepted` shares its
  * simple name with the Editor's held-ontology fact `draco.dreams.editor.Accepted`, so every editor body
  * that names the fact spells it in full while both exist. */
class AnswerTest extends AnyFunSuite {
  private def read(path: String): String = new String(Files.readAllBytes(Paths.get(path)), UTF_8)
  private def definitionAt(stem: String): TypeDefinition = io.circe.parser.parse(read(s"src/mods/resources/$stem.json"))
    .flatMap(_.as[TypeDefinition]).fold(error => fail(error.toString), identity)

  private val pkg = Seq("draco", "dreams")
  private val trios = Seq(
    ("Answer", () => Answer.typeDefinition),
    ("Accepted", () => Accepted.typeDefinition),
    ("Denied", () => Denied.typeDefinition)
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

  test("Answer is the abstract head naming the type: one element, no factory; Accepted and Denied derive it") {
    val head = definitionAt("draco/dreams/Answer")
    assert(head.dracoAspect.elements.map(_.name) == Seq("name") && head.dracoAspect.factory.valueType.isNull)
    assert(DracoAspect.parents(head.dracoAspect).isEmpty, "no authored parent: the head is rooted implicitly")
    Seq(Accepted, Denied).foreach(a => assert(DracoAspect.parents(a.typeDefinition.dracoAspect) == Seq(head.typeName)))
    assert(Accepted.typeDefinition.dracoAspect.elements.map(_.name) == Seq("definition"))
    assert(Denied.typeDefinition.dracoAspect.elements.map(_.name) == Seq("problems"))
    // The inherited `name` is carried into each factory, as Actual carries Response's problems (2026-10-12).
    assert(Accepted.typeDefinition.dracoAspect.factory.parameters.map(_.name) == Seq("name", "definition"))
    assert(Denied.typeDefinition.dracoAspect.factory.parameters.map(_.name) == Seq("name", "problems"))
  }

  test("Dreams lists the commands and the answers beside Initialization, nine members loaded without a stub") {
    assert(Dreams.elementTypeNames == Seq("Accepted", "Answer", "Command", "Create", "Delete", "Denied", "Initialization", "Read", "Update"))
    val loaded = DomainBuilder.define("Dreams", pkg)
    assert(loaded.typeDictionary.size == 9)
    assert(loaded.typeDictionary.elementTypes.forall(m => !TypeDefinition.isStub(m)))
    assert(DomainBuilder.validate(loaded).isEmpty)
  }

  test("an answer names the type its command named and carries the held definition or the problems; arguments are by-name") {
    val target = TypeName("Celsius", Seq("acme", "weather"))
    val held = TypeDefinition(target)
    var evaluations = 0
    val accepted = Accepted(target, { evaluations += 1; held })
    assert(evaluations == 0)
    assert(accepted.name == target && accepted.definition.typeName == target && accepted.definition.typeName == target)
    assert(evaluations == 1)
    val denied = Denied(target, Seq(Problem(target, "type acme.weather.Celsius is already in the accepted ontology")))
    assert(denied.name == target && denied.problems.map(_.subject) == Seq(target))
    assert(Accepted.Null.name == null && Denied.Null.problems.isEmpty)
    // Both kinds are Answers, so a receiver dispatches on the kind and reads the name from the head.
    val answers: Seq[Answer] = Seq(accepted, denied)
    assert(answers.map(_.name) == Seq(target, target))
  }

  test("the two answers round-trip through their codecs; a Denied with no problems decodes to none") {
    val target = TypeName("Celsius", Seq("acme", "weather"))
    def roundTrip[T: io.circe.Encoder: io.circe.Decoder](value: T): T =
      value.asJson.as[T].fold(error => fail(error.toString), identity)
    val accepted = roundTrip(Accepted(target, TypeDefinition(target)))
    assert(accepted.name == target && accepted.definition.typeName == target)
    val denied = roundTrip(Denied(target, Seq(Problem(target, "not in the accepted ontology"))))
    assert(denied.name == target && denied.problems.map(_.message) == Seq("not in the accepted ontology"))
    val bare = io.circe.parser.parse(s"""{"name": ${target.asJson.noSpaces}}""").flatMap(_.as[Denied])
      .fold(error => fail(error.toString), identity)
    assert(bare.name == target && bare.problems.isEmpty)
  }
}
