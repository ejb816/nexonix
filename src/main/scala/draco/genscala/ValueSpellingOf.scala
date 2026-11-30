package draco.genscala

import draco.format.dracon.Dracon

import draco._
import draco.scalatarget._

trait ValueSpellingOf extends Spelling

object ValueSpellingOf extends App with DracoType {
  override lazy val typeDefinition: TypeDefinition = TypeLoader.loadType(TypeName ("ValueSpellingOf", _namePackage = Seq ("draco", "genscala")))
  lazy val dracoType: Type[ValueSpellingOf] = Type[ValueSpellingOf] (typeDefinition)
  lazy val domainType: Domain[GenScala] = Domain[GenScala] (typeDefinition)

  def apply (
    _node: => Dracon,
    _parent: => String = "",
    _index: => Int = 0,
    _count: => Int = 1
  ) : ValueSpellingOf = new ValueSpellingOf {
    lazy val node: Dracon = _node
    lazy val parent: String = _parent
    lazy val index: Int = _index
    lazy val count: Int = _count
    lazy val lambda: String = "\\"
    lazy val op: String = (if (node.keys.size == 1) draco.drake.Present[Unit](()) else draco.drake.Absent[Unit]()).ifThenElse(node.keys.head, "")
    lazy val items: Seq[Dracon] = node.field(op).itemsOrEmpty.fold(Seq(node.field(op)), members => members)
    lazy val args: Seq[String] = items.indices.map(i => ValueSpellingOf(items(i), op, i, items.size).value)
    lazy val infix: String => Boolean = key => draco.scalatarget.Precedence.table.contains(key)
    lazy val level: String => Int = key => draco.scalatarget.Precedence.table(key)
    lazy val clause: Boolean = op == lambda || op == "->"
    lazy val looser: Boolean = level(op) < level(parent) || level(op) == level(parent) && index > 0
    lazy val paired: Boolean = (if (infix(parent)) draco.drake.Present[Unit](()) else draco.drake.Absent[Unit]()).ifThenElse((if (infix(op)) draco.drake.Present[Unit](()) else draco.drake.Absent[Unit]()).ifThenElse(looser, clause), (parent == "." || parent == "()") && index == 0 && (infix(op) || clause))
    lazy val spell: Dracon => String = value => ValueSpellingOf(value).value
    lazy val members: Dracon => Seq[Dracon] = value => value.field(lambda).itemsOrEmpty.fold(Seq.empty, parts => parts)
    lazy val binder: Dracon => String = value => members(value).head.textOrEmpty.fold("", name => name)
    lazy val unary: Dracon => Boolean = value => value.keys == Seq(lambda) && members(value).size == 2 && binder(value) != ""
    lazy val bracketed: Boolean = op == "()" && items.size == 4 && items.head.textOrEmpty.fold(false, head => head == "bracket")
    lazy val resource: String = (if (unary(items(3))) draco.drake.Present[Unit](()) else draco.drake.Absent[Unit]()).ifThenElse(binder(items(3)), "resource")
    lazy val applied: Dracon => String = value => (if (unary(value)) draco.drake.Present[Unit](()) else draco.drake.Absent[Unit]()).ifThenElse((if (binder(value) == resource) draco.drake.Present[Unit](()) else draco.drake.Absent[Unit]()).ifThenElse(spell(members(value).last), "{ val " ++ binder(value) ++ " = " ++ resource ++ "; " ++ spell(members(value).last) ++ " }"), spell(value) ++ "(" ++ resource ++ ")")
    lazy val block: String = "{ val " ++ resource ++ " = " ++ spell(items(1)) ++ "; try " ++ applied(items(3)) ++ " finally " ++ applied(items(2)) ++ " }"
    lazy val call: String = (draco.scalatarget.Symbols.table.get(args.head) match { case Some(v) => draco.drake.Present(v); case None => draco.drake.Absent() }).fold(args.head ++ "(" ++ args.tail.mkString(", ") ++ ")", symbol => symbol(args.tail))
    lazy val binders: String = (if (args.size == 2) draco.drake.Present[Unit](()) else draco.drake.Absent[Unit]()).ifThenElse(args.head, "(" ++ args.init.mkString(", ") ++ ")")
    lazy val text: String = (if (op == ".") draco.drake.Present[Unit](()) else draco.drake.Absent[Unit]()).ifThenElse(args.mkString("."), (if (op == "->") draco.drake.Present[Unit](()) else draco.drake.Absent[Unit]()).ifThenElse(args.mkString(" => "), (if (bracketed) draco.drake.Present[Unit](()) else draco.drake.Absent[Unit]()).ifThenElse(block, (if (op == "()") draco.drake.Present[Unit](()) else draco.drake.Absent[Unit]()).ifThenElse(call, (if (op == lambda) draco.drake.Present[Unit](()) else draco.drake.Absent[Unit]()).ifThenElse(binders ++ " => " ++ args.last, (if (op == "=") draco.drake.Present[Unit](()) else draco.drake.Absent[Unit]()).ifThenElse(args.head ++ " = " ++ args.last, (if (op == "(,)") draco.drake.Present[Unit](()) else draco.drake.Absent[Unit]()).ifThenElse("(" ++ args.mkString(", ") ++ ")", (if (op == "[]") draco.drake.Present[Unit](()) else draco.drake.Absent[Unit]()).ifThenElse((if (args.isEmpty) draco.drake.Present[Unit](()) else draco.drake.Absent[Unit]()).ifThenElse("Seq.empty", "Seq(" ++ args.mkString(", ") ++ ")"), (if (op == "{}") draco.drake.Present[Unit](()) else draco.drake.Absent[Unit]()).ifThenElse((if (args.isEmpty) draco.drake.Present[Unit](()) else draco.drake.Absent[Unit]()).ifThenElse("Set.empty", "Set(" ++ args.mkString(", ") ++ ")"), (if (infix(op)) draco.drake.Present[Unit](()) else draco.drake.Absent[Unit]()).ifThenElse(args.mkString(" " ++ op ++ " "), node.textOrEmpty.fold("", leaf => leaf)))))))))))
    override lazy val value: String = (if (paired) draco.drake.Present[Unit](()) else draco.drake.Absent[Unit]()).ifThenElse("(" ++ text ++ ")", text)
    override lazy val typeDefinition: TypeDefinition = ValueSpellingOf.typeDefinition
  }

  lazy val Null: ValueSpellingOf = apply(
    _node = Dracon.Null,
    _parent = "",
    _index = 0,
    _count = 1
  )


}
