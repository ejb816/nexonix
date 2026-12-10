package draco.scalatarget

import draco._

trait Symbols extends DracoType

object Symbols extends App with DracoType {
  override lazy val typeDefinition: TypeDefinition = TypeLoader.loadType(TypeName ("Symbols", _namePackage = Seq ("draco", "scalatarget")))
  lazy val dracoType: Type[Symbols] = Type[Symbols] (typeDefinition)
  lazy val domainType: Domain[ScalaTarget] = Domain[ScalaTarget] (typeDefinition)

  lazy val spaced: String => Boolean = text => text.exists(c => c.isWhitespace)
  lazy val operand: String => String = text => (if (spaced(text)) draco.drake.Present[Unit](()) else draco.drake.Absent[Unit]()).ifThenElse("(" ++ text ++ ")", text)
  lazy val spellings: Seq[(String, Seq[String] => String)] = Seq(("join", args => operand(args(1)) ++ ".mkString(" ++ args(0) ++ ")"), ("presence", args => "(" ++ args(0) ++ " match { case Some(v) => draco.drake.Present(v); case None => draco.drake.Absent() })"), ("progression", args => "LazyList.from(" ++ args(0) ++ ", " ++ args(1) ++ ")"), ("cons", args => "LazyList.cons(" ++ args(0) ++ ", LazyList.from(" ++ args(1) ++ "))"), ("add", args => args(0) ++ " += " ++ args(1)), ("guard", args => "(if (" ++ args(0) ++ ") draco.drake.Present[Unit](()) else draco.drake.Absent[Unit]())"), ("empty", args => "scala.collection.mutable.ArrayBuffer()"))
  lazy val table: Map[String, Seq[String] => String] = spellings.toMap
}
