package draco.genscala

import draco._
import draco.format.dracon.Dracon
import draco.scalatarget.{Precedence, Spelling, Symbols}
import io.circe.{Json, parser}
import org.scalatest.funsuite.AnyFunSuite

import java.nio.file.{Files, Paths}
import scala.jdk.CollectionConverters._

/** The Scala target's EXPRESSION RENDERER is a definition (Dev, 2026-11-29; GitHub #11):
 *  `genscala.ValueSpellingOf`, the second member of the GenScala transform domain, maps a value —
 *  a leaf or a single-key `{op: [operands]}` node — onto the Scala spelling, recursively, deriving
 *  `scalatarget.Spelling` and reading the two tables that crossed before it, `scalatarget.Precedence`
 *  and `scalatarget.Symbols`. The engine's `expression` refuses a value outside the tree language by
 *  `gendrake.ValueRefusalOf` and delegates, so every generated file DracoGenTest pins is spelled
 *  through it. The corpus case compares it with a reference kept HERE, the hand-written renderer the
 *  engine carried until this increment.
 */
class ValueSpellingOfTest extends AnyFunSuite with PersistentTestLog {

  private def leaf(name: String): Json = Json.fromString(name)
  private def node(op: String, members: Json*): Json = Json.obj(op -> Json.arr(members: _*))
  private def call(head: String, arguments: Json*): Json = node("()", (leaf(head) +: arguments): _*)
  private def of(value: Json): String = ValueSpellingOf(Dracon(value)).value

  private val (a, b, c) = (leaf("a"), leaf("b"), leaf("c"))

  /** The engine's hand-written renderer as it stood at 370ad89, kept as this suite's reference. */
  private def reference(value: Json): String = render(value, None, 0)

  private def render(value: Json, parent: Option[String], index: Int): String =
    if (value.isNull) ""
    else value.asString.getOrElse {
      value.asObject.map(_.toList) match {
        case Some((op, operands) :: Nil) =>
          val all  = operands.asArray.getOrElse(Vector(operands))
          val args = all.zipWithIndex.map { case (x, i) => render(x, Some(op), i) }
          val text = op match {
            case "."   => args.mkString(".")
            case "->"  => args.mkString(" => ")
            case "()" if all.head == Json.fromString("bracket") && all.size == 4 => bracketBlock(all(1), all(2), all(3))
            case "()"  => Symbols.table.get(args.head) match {
              case Some(spell) => spell(args.tail)
              case None        => s"${args.head}(${args.tail.mkString(", ")})"
            }
            case "\\"  => s"${if (args.size == 2) args.head else args.init.mkString("(", ", ", ")")} => ${args.last}"
            case "="   => s"${args(0)} = ${args(1)}"
            case "(,)" => args.mkString("(", ", ", ")")
            case "[]"  => if (args.isEmpty) "Seq.empty" else s"Seq(${args.mkString(", ")})"
            case "{}"  => if (args.isEmpty) "Set.empty" else s"Set(${args.mkString(", ")})"
            case _ if Precedence.table.contains(op) => args.mkString(s" $op ")
            case _     => fail(s"unknown operator '$op' in ${value.noSpaces}")
          }
          if (parent.exists(p => parenthesized(p, op, index))) s"($text)" else text
        case _ => fail(s"unrenderable value ${value.noSpaces}")
      }
    }

  private def bracketBlock(acquire: Json, release: Json, use: Json): String = {
    def unary(v: Json): Option[(String, Json)] =
      Expression.node(v).collect { case ("\\", Vector(p, body)) if p.asString.exists(_.nonEmpty) => (p.asString.get, body) }
    val resource = unary(use).map(_._1).getOrElse("resource")
    def applied(v: Json): String = unary(v) match {
      case Some((p, body)) if p == resource => reference(body)
      case Some((p, body))                  => s"{ val $p = $resource; ${reference(body)} }"
      case None                             => s"${reference(v)}($resource)"
    }
    s"{ val $resource = ${reference(acquire)}; try ${applied(use)} finally ${applied(release)} }"
  }

  private def parenthesized(parent: String, child: String, index: Int): Boolean = {
    def clause(op: String) = op == "\\" || op == "->"
    (Precedence.table.get(parent), Precedence.table.get(child)) match {
      case (Some(p), Some(k)) => k < p || (k == p && index > 0)
      case (Some(_), None)    => clause(child)
      case (None, _)          => (parent == "." || parent == "()") && index == 0 && (Precedence.table.contains(child) || clause(child))
    }
  }

  test("each node takes the Scala target's spelling, and a leaf is written as authored") {
    assert(of(leaf("ctx.getRuntime()")) == "ctx.getRuntime()" && of(leaf("\"quoted, text\"")) == "\"quoted, text\"")
    assert(of(node(".", a, b, c)) == "a.b.c")
    assert(of(node("->", a, b)) == "a => b")
    assert(of(call("f", a, b)) == "f(a, b)" && of(call("f")) == "f()")
    assert(of(call("f", a, node("=", leaf("name"), b))) == "f(a, name = b)")
    assert(of(node("\\", leaf("x"), node("+", leaf("x"), a))) == "x => x + a")
    assert(of(node("\\", leaf("x"), leaf("y"), node("+", leaf("x"), leaf("y")))) == "(x, y) => x + y")
    assert(of(node("(,)", a, b)) == "(a, b)" && of(node("(,)")) == "()")
    assert(of(node("[]", a, b)) == "Seq(a, b)" && of(node("[]")) == "Seq.empty")
    assert(of(node("{}", a, b)) == "Set(a, b)" && of(node("{}")) == "Set.empty")
    Precedence.levels.foreach { case (op, _) => assert(of(node(op, a, b)) == s"a $op b", op) }
    assert(of(node("++", a, b, c)) == "a ++ b ++ c")
    assert(of(call("guard", node("==", a, b))) == Symbols.table("guard")(Seq("a == b")))
    assert(of(call("join", leaf("\".\""), node("++", a, node("[]", b)))) == "(a ++ Seq(b)).mkString(\".\")")
  }

  test("a pair is written only where Scala's precedence would regroup the text") {
    val sum = node("+", a, b)
    assert(of(node("*", sum, c)) == "(a + b) * c" && of(node("+", node("*", a, b), c)) == "a * b + c")
    assert(of(node("-", node("-", a, b), c)) == "a - b - c" && of(node("-", a, node("-", b, c))) == "a - (b - c)")
    // Scala ranks `++` with `+`, where drake ranks it below: every operator groups left
    assert(of(node("++", node("+", a, b), c)) == "a + b ++ c" && of(node("+", a, node("++", b, c))) == "a + (b ++ c)")
    assert(of(node("||", a, node("&&", b, c))) == "a || b && c" && of(node("&&", a, node("||", b, c))) == "a && (b || c)")
    assert(of(node("==", node("<", a, b), c)) == "a < b == c" && of(node("<", a, node("==", b, c))) == "a < (b == c)")
    // a lambda or an arrow is no infix operand in Scala, wherever it stands
    val lambda = node("\\", leaf("x"), leaf("x"))
    assert(of(node("++", a, lambda)) == "a ++ (x => x)" && of(node("++", lambda, a)) == "(x => x) ++ a")
    assert(of(node("+", a, node("->", b, c))) == "a + (b => c)")
    // a receiver or an applied head that is an operator run or a lambda takes its pair; arguments never do
    assert(of(node(".", sum, leaf("size"))) == "(a + b).size" && of(node("()", lambda, a)) == "(x => x)(a)")
    assert(of(node(".", a, sum)) == "a.a + b", "only the receiver is judged")
    assert(of(call("f", sum, lambda)) == "f(a + b, x => x)")
    assert(of(node("(,)", sum, node("[]", sum))) == "(a + b, Seq(a + b))")
    assert(of(node("\\", leaf("x"), sum)) == "x => a + b")
  }

  test("bracket is the block a Scala author writes, spelled from the argument trees at any depth") {
    def unary(p: String, body: Json) = node("\\", leaf(p), body)
    assert(of(call("bracket", leaf("open"), unary("s", leaf("s.close()")), unary("s", leaf("s.read()")))) ==
      "{ val s = open; try s.read() finally s.close() }")
    assert(of(call("bracket", leaf("open"), unary("r", leaf("r.close()")), unary("s", leaf("s.read()")))) ==
      "{ val s = open; try s.read() finally { val r = s; r.close() } }", "a release naming the resource otherwise binds it")
    assert(of(call("bracket", leaf("open"), leaf("close"), leaf("read"))) ==
      "{ val resource = open; try read(resource) finally close(resource) }", "neither a lambda: both applied to the resource")
    assert(of(call("bracket", call("f", a), leaf("close"), unary("s", node("+", leaf("s"), b)))) ==
      "{ val s = f(a); try s + b finally close(s) }")
    val inner = call("bracket", leaf("open"), unary("s", leaf("s.close()")), unary("s", leaf("s.read()")))
    assert(of(call("f", inner)) == "f({ val s = open; try s.read() finally s.close() })")
    assert(of(call("bracket", a, b)) == "bracket(a, b)", "three arguments make a bracket; anything else is an application")
    assert(!Symbols.table.contains("bracket"))
  }

  test("the value is read once, and only when the text is read; no value and no node of the language is the empty text") {
    var reads = 0
    val rendered = ValueSpellingOf({ reads += 1; Dracon(node("+", a, b)) })
    assert(reads == 0)
    assert(rendered.value == "a + b" && rendered.value == "a + b")
    assert(reads == 1)
    assert(ValueSpellingOf.Null.value == "" && of(Json.Null) == "")
    assert(of(node("<:", a, b)) == "", "a type-form node is not an expression")
    val spelling: Spelling = rendered
    assert(spelling.value == "a + b")
    assert(GenScala.elementTypeNames == Seq("TypeSpellingOf", "ValueSpellingOf"))
  }

  test("the live generator spells a value through the definition, and still refuses what is outside the language") {
    val value = node("()", node(".", call("guard", node("==", a, b)), leaf("ifThenElse")), node("+", a, b), c)
    assert(DracoGenerator.expression(value) == of(value))
    assert(DracoGenerator.expression(value) == "(if (a == b) draco.drake.Present[Unit](()) else draco.drake.Absent[Unit]()).ifThenElse(a + b, c)")
    assert(DracoGenerator.expression(Json.Null) == "" && DracoGenerator.expression(null) == "")
    val unknown = intercept[IllegalArgumentException](DracoGenerator.expression(node("+", a, node("?", b, c))))
    assert(unknown.getMessage.contains("unknown operator '?'"))
    val unrenderable = intercept[IllegalArgumentException](DracoGenerator.expression(Json.fromInt(1)))
    assert(unrenderable.getMessage.contains("unrenderable value 1"))
    assertThrows[IllegalArgumentException](DracoGenerator.expression(Json.obj("+" -> Json.arr(a, b), "-" -> Json.arr(a, b))))
    assertThrows[IllegalArgumentException](DracoGenerator.expression(node("<:", a, b)))
  }

  /** Every `value` a definition carries, at any depth: an element's, a parameter's, a body binding's. */
  private def values(json: Json): Seq[Json] = json.fold[Seq[Json]](
    Seq.empty, _ => Seq.empty, _ => Seq.empty, _ => Seq.empty,
    members => members.flatMap(values),
    fields => fields.toList.flatMap { case (k, v) => if (k == "value") Seq(v) else values(v) }
  )

  test("every value in the main and mods corpus takes the spelling the hand-written renderer gave it") {
    val roots = Seq("src/main/resources", "src/mods/resources")
    val definitions = roots.flatMap { root =>
      Files.walk(Paths.get(root)).iterator().asScala
        .filter(p => p.toString.endsWith(".json") && p.getFileName.toString != ".json") // the nameless domain's anchor
        .map(_.toString).toSeq
    }.sorted
    // 205 since 2026-12-28: the four user verbs and the four Held/Unheld rules retired (213 before).
    assert(definitions.size >= 205, s"the corpus walk found only ${definitions.size} definitions")

    var trees    = 0
    var leaves   = 0
    var brackets = 0
    val differing: Seq[String] = definitions.flatMap { path =>
      val json = parser.parse(Files.readString(Paths.get(path))).fold(error => fail(s"$path: $error"), identity)
      values(json).filterNot(_.isNull).flatMap { value =>
        if (value.isObject) trees += 1 else leaves += 1
        if (value.noSpaces.contains("\"bracket\"")) brackets += 1
        val expected = reference(value)
        val actual   = of(value)
        if (actual == expected && DracoGenerator.expression(value) == expected) None
        else Some(s"$path: ${value.noSpaces}: '$actual' for '$expected'")
      }
    }
    differing.foreach(line => log.info(line))
    assert(trees >= 560 && leaves >= 190 && brackets >= 3, s"the walk found only $trees trees, $leaves leaves and $brackets brackets")
    console.info(s"Scala Expression over the corpus: ${trees + leaves} values spelled in ${definitions.size} definitions ($trees trees, $leaves leaves, $brackets with a bracket), ${differing.size} differing")
    assert(differing.isEmpty, "the definition spells a value differently from the hand-written renderer:\n  " + differing.mkString("\n  "))
  }
}
