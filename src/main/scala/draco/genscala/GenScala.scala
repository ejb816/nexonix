package draco.genscala

import draco._
import draco.generator._
import draco.scalatarget._

trait GenScala extends draco.Generator[draco.scalatarget.ScalaTarget]

object GenScala extends App with DracoType {
  override lazy val typeDefinition: TypeDefinition = TypeLoader.loadType(TypeName ("GenScala", _namePackage = Seq ("draco", "genscala")))
  lazy val dracoType: Type[GenScala] = Type[GenScala] (typeDefinition)

  lazy val elementTypeNames: Seq[String] = Seq ("TypeSpellingOf", "ValueSpellingOf")

  lazy val domainType: Domain[GenScala] = Domain[GenScala] (typeDefinition)
}
