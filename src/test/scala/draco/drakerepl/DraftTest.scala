package draco.drakerepl

import draco._
import io.circe.syntax._
import org.scalatest.funsuite.AnyFunSuite

import java.nio.charset.StandardCharsets.UTF_8
import java.nio.file.{Files, Path, Paths}
import scala.jdk.CollectionConverters._

/** `draco.drakerepl.Draft`, the drake read-eval-print loop's first fact (Dev accepted 2027-01-01): the
  * drake text the acting user has had read so far, AS TYPED and not in canonical form, one definition
  * per draft. Its reading — the definition, the canonical drake, the JSON — is derived from the text and
  * never carried; a line is read by rereading the whole text with the line appended. This suite pins the
  * trio, the shape, and the measurement the shape rests on: the parser as it stands reads every authored
  * surface one line at a time, misreading none and refusing only what is unfinished. */
class DraftTest extends AnyFunSuite {
  private val resource = Paths.get("src/mods/resources/draco/drakerepl/Draft")
  private def read(suffix: String): String =
    new String(Files.readAllBytes(Paths.get(resource.toString + suffix)), UTF_8)
  private def definition: TypeDefinition =
    io.circe.parser.parse(read(".json")).flatMap(_.as[TypeDefinition])
      .fold(error => fail(error.toString), td => td)

  private val anchorName = TypeName("DrakeREPL", Seq("draco", "drakerepl"))
  private val draftName = TypeName("Draft", Seq("draco", "drakerepl"))

  /** The scope the loop's caller supplies: the canonical domains and the staged anchor, declared. */
  private def scope: NameResolution = DrakeREPLScope.scope

  private def lines(text: String): Seq[String] =
    text.split("\n").toSeq.map(_.replaceAll("\\s+$", "")).filter(_.nonEmpty)
  private def reading(text: String): Either[String, Seq[String]] =
    try Right(lines(Drake.emit(Drake.parse(text)))) catch { case e: Exception => Left(String.valueOf(e.getMessage)) }

  test("Draft Drake and JSON are canonical mutual projections") {
    val source = read(".drake")
    val parsed = Drake.parse(source)
    assert(parsed.asJson == definition.asJson)
    assert(Drake.emit(definition) == source)
    assert(Drake.emit(parsed) == source)
  }

  test("Draft Scala is generated from its staged definition, under the caller's scope and under none; the canonical scope alone does not know its domain") {
    val committed = new String(Files.readAllBytes(Paths.get("src/mods/scala/draco/drakerepl/Draft.scala")), UTF_8)
    assert(DracoGenerator.generate(definition, scope) == committed)
    assert(DracoGenerator.generate(definition) == committed)
    assert(TypeDefinition.encoder(scope.compact(definition)) == TypeDefinition.encoder(definition), "the definition is its own compact form")
    // The anchor is staged, not canonical: a member's domain pointer is unknown until the caller declares the domain.
    val refused = intercept[IllegalArgumentException](DracoGenerator.generate(definition, CanonicalScope.scope))
    assert(refused.getMessage.contains("Unknown type 'draco.drakerepl.DrakeREPL'"), refused.getMessage)
  }

  test("a draft is text and nothing else: one element, one defaulted parameter, a member of DrakeREPL") {
    val td = Draft.typeDefinition
    assert(td.typeName == draftName)
    assert(td.domainAspect.typeName == anchorName, "a member points at its domain")
    assert(td.dracoAspect.elements.map(e => e.name -> TypeForm.text(e.valueType.json)) == Seq("text" -> "Text"))
    assert(td.dracoAspect.factory.parameters.map(p => p.name -> TypeForm.text(p.valueType.json)) == Seq("text" -> "Text"))
    assert(td.uses.map(_.namePath) == Seq("draco.drake.Text"))
    assert(td.ruleAspect.fold(true, _ => false) && td.actorAspect.fold(true, _ => false))
    // No reading is carried: the definition, the canonical drake and the JSON are derived from the text.
    assert(!td.dracoAspect.elements.exists(e => Seq("definition", "canonical", "json").contains(e.name)))
    // The domain lists it, loads it without a stub, and the pair validates.
    val anchor = DomainBuilder.define("DrakeREPL", Seq("draco", "drakerepl"))
    assert(anchor.typeDictionary.elementTypes.map(_.typeName) == Seq(draftName))
    assert(anchor.typeDictionary.elementTypes.forall(member => !TypeDefinition.isStub(member)))
    assert(DomainBuilder.validate(anchor).isEmpty)
    val ontology = DomainBuilder.load(DomainBuilder.canonical, draco.scalatarget.HostBindings.vocabulary).including(anchor)
    assert(ontology.defines(draftName))
    assert(ontology.dependencies(anchor).map(_.typeDefinition.typeName.namePath) == Seq("draco.Draco"))
    assert(ProblemsOf.problems(ontology).isEmpty)
  }

  test("a draft starts empty, keeps its text as typed, reads its argument once and only when read, and crosses JSON") {
    assert(Draft().text == "")
    assert(Draft.Null.text == "")
    val typed = "type   Celsius\n\n  elements\n      fix degrees Double   \ndomain acme weather Weather"
    assert(Draft(typed).text == typed, "as typed: no line, space or blank line is touched")
    var evaluations = 0
    val lazily = Draft({ evaluations += 1; typed })
    assert(evaluations == 0)
    assert(lazily.text == typed && lazily.text == typed)
    assert(evaluations == 1)
    Draft({ evaluations += 1; typed })
    assert(evaluations == 1, "an unread draft never evaluates its text")
    assert(Draft().asJson.noSpaces == "{}")
    assert(Draft().asJson.as[Draft].map(_.text) == Right(""))
    assert(Draft(typed).asJson.as[Draft].map(_.text) == Right(typed))
  }

  test("the text is kept as typed because the canonical form drops an opened block: the next line reads against the text, not against the print") {
    val opened = "type Celsius\n  elements"
    val member = "    fix degrees Double"
    // The parser reads the bare keyword as an empty block, and the emitter writes no empty block.
    assert(reading(opened) == Right(Seq("type Celsius")))
    // Against the text as typed, the member line joins the block it was typed under.
    assert(reading(opened + "\n" + member) == Right(Seq("type Celsius", "  elements", "    fix degrees Double")))
    // Against the canonical print, the same line has no block to join and is refused.
    assert(reading("type Celsius\n" + member).isLeft)
    // A draft grows by its lines; the reading is of the whole text each time.
    val draft = Draft(Draft(Draft("type Celsius").text + "\n  elements").text + "\n" + member)
    assert(reading(draft.text) == Right(Seq("type Celsius", "  elements", "    fix degrees Double")))
  }

  test("every authored surface reads one line at a time: no prefix is misread, and a refused prefix is an unfinished one") {
    def surfaces(root: String): Seq[Path] =
      Files.walk(Paths.get(root)).iterator().asScala
        .filter(p => p.toString.endsWith(".drake") && p.getFileName.toString != ".drake").toSeq.sortBy(_.toString)
    def open(prefix: Seq[String]): Boolean =
      prefix.mkString("\n").foldLeft(0)((depth, c) => if ("[({".contains(c)) depth + 1 else if ("])}".contains(c)) depth - 1 else depth) != 0
    val files = surfaces("src/main/resources") ++ surfaces("src/mods/resources")
    assert(files.size >= 210, s"${files.size} authored surfaces; 210 on 2027-01-01")
    var prefixes = 0; var exact = 0; var shortened = 0; var refused = 0
    val misread = scala.collection.mutable.ArrayBuffer[String]()
    val wrong = scala.collection.mutable.ArrayBuffer[String]()
    files.foreach { file =>
      val authored = lines(new String(Files.readAllBytes(file), UTF_8))
      (1 to authored.size).foreach { k =>
        val prefix = authored.take(k)
        prefixes += 1
        reading(prefix.mkString("\n") + "\n") match {
          case Right(written) if written == prefix => exact += 1
          // A last block keyword with nothing under it yet is read as empty and not written back.
          case Right(written) if prefix.startsWith(written) => shortened += 1
          case Right(written) => misread += s"$file line $k: '${prefix.last.trim}' written back as '${written.lastOption.getOrElse("").trim}'"
          case Left(_) if open(prefix) || prefix.last.trim == "codec" => refused += 1
          case Left(reason) => wrong += s"$file line $k: '${prefix.last.trim}' refused with nothing open: $reason"
        }
      }
      assert(reading(authored.mkString("\n") + "\n") == Right(authored), s"$file does not read whole")
    }
    assert(misread.isEmpty, misread.mkString("\n"))
    assert(wrong.isEmpty, wrong.mkString("\n"))
    assert(prefixes == exact + shortened + refused)
    assert(prefixes >= 3275 && exact >= 1770 && shortened >= 344 && refused >= 1157,
      s"$prefixes prefixes: $exact exact, $shortened shortened, $refused refused as unfinished")
  }
}
