package draco.drakerepl

import draco._

trait DrakeREPL extends REPL[draco.drake.Drake]

object DrakeREPL extends App with DracoType {
  override lazy val typeDefinition: TypeDefinition = TypeLoader.loadType(TypeName ("DrakeREPL", _namePackage = Seq ("draco", "drakerepl")))
  lazy val dracoType: Type[DrakeREPL] = Type[DrakeREPL] (typeDefinition)

  lazy val elementTypeNames: Seq[String] = Seq ("Draft")

  lazy val domainType: Domain[DrakeREPL] = Domain[DrakeREPL] (typeDefinition)
}
