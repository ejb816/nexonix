package draco.dreams

import draco._

trait Command extends DracoType {
  def proposal(_held: => draco.DomainOntology): draco.DomainOntology
}

object Command extends App with DracoType {
  override lazy val typeDefinition: TypeDefinition = TypeLoader.loadType(TypeName ("Command", _namePackage = Seq ("draco", "dreams")))
  lazy val dracoType: Type[Command] = Type[Command] (typeDefinition)
  lazy val domainType: Domain[Dreams] = Domain[Dreams] (typeDefinition)
}
