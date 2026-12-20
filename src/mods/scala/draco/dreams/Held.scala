package draco.dreams

import draco._

trait Held extends DracoType {
  val ontology: draco.DomainOntology
}

object Held extends App with DracoType {
  override lazy val typeDefinition: TypeDefinition = TypeLoader.loadType(TypeName ("Held", _namePackage = Seq ("draco", "dreams")))
  lazy val dracoType: Type[Held] = Type[Held] (typeDefinition)
  lazy val domainType: Domain[Dreams] = Domain[Dreams] (typeDefinition)

  def apply (
    _ontology: => draco.DomainOntology
  ) : Held = new Held {
    override lazy val ontology: draco.DomainOntology = _ontology
    override lazy val typeDefinition: TypeDefinition = Held.typeDefinition
  }

  lazy val Null: Held = apply(
    _ontology = null.asInstanceOf[draco.DomainOntology]
  )


}
