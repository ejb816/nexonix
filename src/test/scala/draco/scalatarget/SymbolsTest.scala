package draco.scalatarget

import draco._
import io.circe.Json
import org.scalatest.funsuite.AnyFunSuite

/** The Scala target's SYMBOL table is a definition (Dev, 2026-11-29; GitHub #11):
 *  `scalatarget.Symbols` carries the declared names a value may apply (drake.dlt SYMBOLS) —
 *  join, presence, progression, cons, add, guard, and since 2026-12-10 empty — each with the function from its rendered
 *  arguments to Scala text, as the globals `spellings` and `table`. The engine's expression
 *  renderer looks an application's head up in it before the ordinary `f(a, b)` spelling; before
 *  this the table was a private value of the hand-written engine, which a definition in main
 *  could not read. `bracket` is not a row: it is spelled from the argument trees.
 */
class SymbolsTest extends AnyFunSuite {

  private def leaf(s: String): Json = Json.fromString(s)
  private def node(op: String, members: Json*): Json = Json.obj(op -> Json.arr(members: _*))
  private def call(head: String, arguments: Json*): Json = node("()", (leaf(head) +: arguments): _*)
  private def scala(tree: Json): String = DracoGenerator.expression(tree)
  private def spell(name: String, arguments: String*): String = Symbols.table(name)(arguments)

  test("the table is the seven declared names, each once, empty last") {
    assert(Symbols.spellings.map(_._1) == Seq("join", "presence", "progression", "cons", "add", "guard", "empty"))
    assert(Symbols.table.keySet == Symbols.spellings.map(_._1).toSet && Symbols.table.size == 7)
    assert(!Symbols.table.contains("bracket"), "bracket is spelled from the argument trees, not the rendered arguments")
    assert(ScalaTarget.elementTypeNames.contains("Symbols"))
  }

  test("each name spells its rendered arguments as the hand-written table did") {
    assert(spell("join", "\", \"", "xs") == "xs.mkString(\", \")")
    assert(spell("join", "\".\"", "namePackage ++ Seq(name)") == "(namePackage ++ Seq(name)).mkString(\".\")", "a compound operand takes a pair")
    assert(spell("presence", "found") == "(found match { case Some(v) => draco.drake.Present(v); case None => draco.drake.Absent() })")
    assert(spell("progression", "2", "1") == "LazyList.from(2, 1)")
    assert(spell("cons", "x", "xs") == "LazyList.cons(x, LazyList.from(xs))")
    assert(spell("add", "problems", "p") == "problems += p")
    assert(spell("empty") == "scala.collection.mutable.ArrayBuffer()")
    assert(spell("guard", "a == b") == "(if (a == b) draco.drake.Present[Unit](()) else draco.drake.Absent[Unit]())")
    assert(Symbols.operand("xs") == "xs" && Symbols.operand("a b") == "(a b)" && Symbols.spaced("a\tb") && !Symbols.spaced(""))
  }

  test("the live generator spells an application whose head is a symbol through the table") {
    assert(scala(call("join", leaf("\", \""), leaf("xs"))) == "xs.mkString(\", \")")
    assert(scala(call("join", leaf("\".\""), node("++", leaf("namePackage"), node("[]", leaf("name"))))) == "(namePackage ++ Seq(name)).mkString(\".\")")
    assert(scala(call("guard", node("==", leaf("a"), leaf("b")))) == "(if (a == b) draco.drake.Present[Unit](()) else draco.drake.Absent[Unit]())")
    assert(scala(node(".", call("guard", leaf("c")), call("ifThenElse", leaf("t"), leaf("e")))) ==
      "(if (c) draco.drake.Present[Unit](()) else draco.drake.Absent[Unit]()).ifThenElse(t, e)")
    assert(scala(call("add", leaf("xs"), leaf("x"))) == "xs += x")
    assert(scala(call("empty")) == "scala.collection.mutable.ArrayBuffer()")
    assert(scala(call("progression", leaf("2"), leaf("1"))) == "LazyList.from(2, 1)")
    assert(scala(call("cons", leaf("x"), leaf("xs"))) == "LazyList.cons(x, LazyList.from(xs))")
    assert(scala(call("presence", leaf("found"))).startsWith("(found match { case Some(v)"))
  }

  test("a head outside the table is an ordinary application, and bracket keeps its block") {
    assert(scala(call("f", leaf("a"), leaf("b"))) == "f(a, b)")
    assert(scala(call("joined", leaf("a"))) == "joined(a)")
    val bracket = scala(call("bracket", leaf("open"), node("\\", leaf("s"), leaf("s.close()")), node("\\", leaf("s"), leaf("s.read()"))))
    assert(bracket == "{ val s = open; try s.read() finally s.close() }")
  }
}
