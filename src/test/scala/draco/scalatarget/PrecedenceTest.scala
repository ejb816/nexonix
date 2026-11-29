package draco.scalatarget

import draco._
import io.circe.Json
import org.scalatest.funsuite.AnyFunSuite

/** The Scala target's operator precedence table is a definition (Dev, 2026-11-29; GitHub #11):
 *  `scalatarget.Precedence` carries the fourteen infix operators of the tree language with the
 *  level Scala gives each — by the operator's first character, every one grouping left — as the
 *  globals `levels` and `table`. The engine's expression renderer decides its minimal
 *  parentheses by it; before this the table was a private value of the hand-written engine,
 *  which a definition in main could not read. It is the ScalaTarget's counterpart of
 *  `draketarget.Fixity` and deliberately not the same table: the same tree is parenthesized
 *  per target.
 */
class PrecedenceTest extends AnyFunSuite {

  private val specified: Seq[(String, Int)] = Seq(
    ("*", 9), ("/", 9), ("%", 9),
    ("+", 8), ("-", 8), ("++", 8),
    ("<", 6), ("<=", 6), (">", 6), (">=", 6),
    ("==", 5), ("!=", 5),
    ("&&", 4),
    ("||", 3))

  private def leaf(s: String): Json = Json.fromString(s)
  private def node(op: String, members: Json*): Json = Json.obj(op -> Json.arr(members: _*))
  private def scala(tree: Json): String = DracoGenerator.expression(tree)

  test("the table is the fourteen rows Scala's own rule gives, each operator once") {
    assert(Precedence.levels == specified)
    assert(Precedence.levels.map(_._1).distinct.size == 14)
    assert(Precedence.table == specified.toMap)
    assert(ScalaTarget.elementTypeNames.contains("Precedence"))
  }

  test("it is the Scala target's table, not drake's: the operators agree but for the arrow, the ranks do not") {
    val drake = draco.draketarget.Fixity.table
    assert(drake.keySet - "->" == Precedence.table.keySet, "the arrow is a clause in Scala, never an infix operand")
    // drake ranks `++` below `+`; Scala ranks them together
    assert(drake("++").precedence < drake("+").precedence && Precedence.table("++") == Precedence.table("+"))
    // drake's comparisons are one level; Scala ranks the orderings above the equalities
    assert(drake("<").precedence == drake("==").precedence && Precedence.table("<") > Precedence.table("=="))
  }

  test("the live generator writes the minimal pair by this table") {
    val (a, b, c) = (leaf("a"), leaf("b"), leaf("c"))
    assert(scala(node("*", node("+", a, b), c)) == "(a + b) * c", "a looser operand takes a pair")
    assert(scala(node("+", a, node("*", b, c))) == "a + b * c", "a tighter operand takes none")
    assert(scala(node("-", node("-", a, b), c)) == "a - b - c", "every operator groups left: the first operand of one level takes none")
    assert(scala(node("-", a, node("-", b, c))) == "a - (b - c)", "a later operand of the same level takes a pair")
    assert(scala(node("++", a, node("+", b, c))) == "a ++ (b + c)", "`++` and `+` are one level in Scala")
    assert(scala(node("&&", node("||", a, b), c)) == "(a || b) && c")
    assert(scala(node("==", node("<", a, b), c)) == "a < b == c", "an ordering is tighter than an equality in Scala")
    assert(scala(node("+", a, node("\\", leaf("x"), leaf("x")))) == "a + (x => x)", "a lambda is never an infix operand")
    assert(scala(node("()", leaf("f"), node("+", a, b))) == "f(a + b)", "an argument takes none")
    assert(scala(node(".", node("+", a, b), leaf("size"))) == "(a + b).size", "a receiver that is an infix run takes a pair")
  }

  test("an operator outside the table is refused by the renderer, as before") {
    val refused = intercept[RuntimeException](scala(node("<:", leaf("a"), leaf("b"))))
    assert(refused.getMessage.contains("unknown operator '<:'"))
  }
}
