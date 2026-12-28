package draco.genscala

import draco._
import draco.format.dracon.Dracon
import draco.scalatarget.Spelling
import io.circe.{Json, parser}
import org.scalatest.funsuite.AnyFunSuite

import java.nio.file.{Files, Paths}
import scala.jdk.CollectionConverters._

/** The Scala target's TYPE-FORM RENDERER is a definition (Dev, 2026-11-29; GitHub #11):
 *  `genscala.TypeSpellingOf`, the first member of the GenScala transform domain, maps a type form —
 *  a name leaf or one of the nine tree nodes — onto the Scala spelling, recursively, deriving
 *  `scalatarget.Spelling`, the target's text as `draketarget.Surface` is drake's. The engine's
 *  `scalaType` delegates to it, so every generated file DracoGenTest pins is spelled through it.
 *  The corpus case compares it with a reference kept HERE, the hand-written match the engine
 *  carried until this increment.
 */
class TypeSpellingOfTest extends AnyFunSuite with PersistentTestLog {

  private def leaf(name: String): Json = Json.fromString(name)
  private def node(key: String, operands: Json*): Json = Json.obj(key -> Json.arr(operands: _*))
  private def of(form: Json): String = TypeSpellingOf(Dracon(form)).value

  private val forms = Set("->", "(,)", "[]", "{}", "[]+", "{}+", "()", "<:", ">:")
  private val typeSlots = Set("valueType", "typeParameters", "upperBound", "lowerBound", "derivation")

  /** The engine's hand-written renderer as it stood at 2412cce, kept as this suite's reference. */
  private def reference(form: Json): String = TypeForm.node(form) match {
    case None                          => val text = TypeForm.text(form); if (text == "draco.drake.Text") "String" else text
    case Some(("->", Vector(s, t)))    =>
      val left = reference(s)
      s"${if (TypeForm.node(s).exists(_._1 == "->")) s"($left)" else left} => ${reference(t)}"
    case Some(("(,)", Vector()))       => "Unit"
    case Some(("(,)", members))        => members.map(reference).mkString("(", ", ", ")")
    case Some(("[]", Vector(a)))       => s"Seq[${reference(a)}]"
    case Some(("{}", Vector(a)))       => s"Set[${reference(a)}]"
    case Some(("{}", Vector(k, v)))    => s"Map[${reference(k)}, ${reference(v)}]"
    case Some(("[]+", Vector(a)))      => s"mutable.Buffer[${reference(a)}]"
    case Some(("{}+", Vector(a)))      => s"mutable.Set[${reference(a)}]"
    case Some(("{}+", Vector(k, v)))   => s"mutable.Map[${reference(k)}, ${reference(v)}]"
    case Some(("()", f +: arguments))  => s"${TypeForm.text(f)}[${arguments.map(reference).mkString(", ")}]"
    case Some((op @ ("<:" | ">:"), Vector(p, b))) => s"${reference(p)} $op ${reference(b)}"
    case Some((op, _))                 => fail(s"not a type form: '$op' in ${form.noSpaces}")
  }

  test("each of the nine nodes takes the Scala target's spelling; a leaf is written as authored, but for Text") {
    assert(of(leaf("Waypoint")) == "Waypoint" && of(leaf("draco.format.dracon.Dracon")) == "draco.format.dracon.Dracon")
    assert(of(leaf("draco.drake.Text")) == "String" && of(leaf("Text")) == "Text" && of(leaf("example.Text")) == "example.Text")
    assert(of(node("[]", leaf("T"))) == "Seq[T]" && of(node("[]+", leaf("T"))) == "mutable.Buffer[T]")
    assert(of(node("{}", leaf("T"))) == "Set[T]" && of(node("{}", leaf("K"), leaf("V"))) == "Map[K, V]")
    assert(of(node("{}+", leaf("T"))) == "mutable.Set[T]" && of(node("{}+", leaf("K"), leaf("V"))) == "mutable.Map[K, V]")
    assert(of(node("(,)", leaf("A"), leaf("B"))) == "(A, B)" && of(node("(,)")) == "Unit")
    assert(of(node("()", leaf("Primal"), leaf("T"))) == "Primal[T]" && of(node("()", leaf("F"), leaf("A"), leaf("B"))) == "F[A, B]")
    assert(of(node("<:", leaf("T"), leaf("Product"))) == "T <: Product" && of(node(">:", leaf("V1"), leaf("V"))) == "V1 >: V")
    assert(of(node("()", leaf("Primal"), leaf("draco.drake.Text"))) == "Primal[String]")
    assert(of(node("[]", node("{}", leaf("draco.drake.Text"), node("[]+", leaf("Int"))))) == "Seq[Map[String, mutable.Buffer[Int]]]")
  }

  test("an arrow groups to the right: only an arrow in its source takes parentheses") {
    val ab = node("->", leaf("A"), leaf("B"))
    assert(of(ab) == "A => B")
    assert(of(node("->", leaf("A"), node("->", leaf("B"), leaf("C")))) == "A => B => C")
    assert(of(node("->", ab, leaf("C"))) == "(A => B) => C")
    assert(of(node("->", node("(,)", leaf("TypeElement"), leaf("Int")), node("[]", leaf("draco.drake.Text")))) == "(TypeElement, Int) => Seq[String]")
    assert(of(node("->", leaf("M"), node("(,)"))) == "M => Unit")
  }

  test("the form is read once, and only when the text is read; no form and no node of the nine is the empty text") {
    var reads = 0
    val rendered = TypeSpellingOf({ reads += 1; Dracon(node("[]", leaf("T"))) })
    assert(reads == 0)
    assert(rendered.value == "Seq[T]" && rendered.value == "Seq[T]")
    assert(reads == 1)
    assert(TypeSpellingOf.Null.value == "" && of(Json.Null) == "")
    assert(of(node("+", leaf("a"), leaf("b"))) == "", "an expression node is not a type form")
    val spelling: Spelling = rendered
    assert(spelling.value == "Seq[T]" && Spelling("x").value == "x" && Spelling.Null.value == "")
  }

  test("the live generator spells a type through the definition") {
    assert(DracoGenerator.targetType(node("{}", leaf("K"), leaf("V"))) == leaf("Map[K, V]"))
    assert(DracoGenerator.targetType(leaf("draco.drake.Text")) == leaf("String"))
    assert(DracoGenerator.targetType(leaf("Waypoint")) == leaf("Waypoint"))
    assert(DracoGenerator.targetType(Json.Null) == Json.Null && DracoGenerator.targetType(leaf("")) == Json.Null)
    // a foreign parent is a type form, spelled in the trait's derivation
    val td = TypeDefinition(TypeName("Carrier", Seq("example")),
      _dracoAspect = DracoAspect(_derivation = Seq(Dracon(node("{}", leaf("K"), leaf("V"))))))
    assert(DracoGenerator.generate(td).contains("trait Carrier extends Map[K, V]"))
    // GenScala lists its first member, and ScalaTarget the text it derives
    assert(GenScala.elementTypeNames.head == "TypeSpellingOf")
    assert(draco.scalatarget.ScalaTarget.elementTypeNames.contains("Spelling"))
  }

  /** Every type form under a type slot, trees at every depth and string leaves alike. A `value`
   *  under a type slot is an expression, not a type, and ends the slot — as TypeLeafTest reads it. */
  private def typeForms(json: Json, inType: Boolean): Seq[Json] = json.fold[Seq[Json]](
    Seq.empty,
    _ => Seq.empty,
    _ => Seq.empty,
    _ => if (inType) Seq(json) else Seq.empty,
    members => members.flatMap(typeForms(_, inType)),
    fields => {
      val own = if (inType && fields.size == 1 && forms.contains(fields.keys.head)) Seq(json) else Seq.empty
      own ++ fields.toList.flatMap { case (k, v) => typeForms(v, (inType && k != "value") || typeSlots.contains(k)) }
    }
  )

  test("every type form in the main and mods corpus takes the spelling the hand-written renderer gave it") {
    val roots = Seq("src/main/resources", "src/mods/resources")
    val definitions = roots.flatMap { root =>
      Files.walk(Paths.get(root)).iterator().asScala
        .filter(p => p.toString.endsWith(".json") && p.getFileName.toString != ".json") // the nameless domain's anchor
        .map(_.toString).toSeq
    }.sorted
    // 205 since 2026-12-28: the four user verbs and the four Held/Unheld rules retired (213 before).
    assert(definitions.size >= 205, s"the corpus walk found only ${definitions.size} definitions")

    var trees  = 0
    var leaves = 0
    val differing: Seq[String] = definitions.flatMap { path =>
      val json = parser.parse(Files.readString(Paths.get(path))).fold(error => fail(s"$path: $error"), identity)
      typeForms(json, inType = false).flatMap { form =>
        if (TypeForm.isTree(form)) trees += 1 else leaves += 1
        val expected = reference(form)
        val actual   = of(form)
        if (actual == expected) None else Some(s"$path: ${form.noSpaces}: '$actual' for '$expected'")
      }
    }
    differing.foreach(line => log.info(line))
    assert(trees >= 500 && leaves >= 1700, s"the walk found only $trees trees and $leaves leaves")
    console.info(s"Scala TypeForm over the corpus: ${trees + leaves} type forms spelled in ${definitions.size} definitions ($trees trees, $leaves leaves), ${differing.size} differing")
    assert(differing.isEmpty, "the definition spells a type form differently from the hand-written renderer:\n  " + differing.mkString("\n  "))
  }
}
