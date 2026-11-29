package draco.scalatarget

import draco._

trait Precedence extends DracoType

object Precedence extends App with DracoType {
  override lazy val typeDefinition: TypeDefinition = TypeLoader.loadType(TypeName ("Precedence", _namePackage = Seq ("draco", "scalatarget")))
  lazy val dracoType: Type[Precedence] = Type[Precedence] (typeDefinition)
  lazy val domainType: Domain[ScalaTarget] = Domain[ScalaTarget] (typeDefinition)

  lazy val levels: Seq[(String, Int)] = Seq(("*", 9), ("/", 9), ("%", 9), ("+", 8), ("-", 8), ("++", 8), ("<", 6), ("<=", 6), (">", 6), (">=", 6), ("==", 5), ("!=", 5), ("&&", 4), ("||", 3))
  lazy val table: Map[String, Int] = levels.toMap
}
