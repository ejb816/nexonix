package draco.dreams.user

import draco.dreams._
import draco._

trait Changes extends DracoType {
  val before: draco.DomainOntology
  val after: draco.DomainOntology
  val written: Seq[draco.TypeDefinition]
  val dereferenced: Seq[draco.TypeName]
}

object Changes extends App with DracoType {
  override lazy val typeDefinition: TypeDefinition = TypeLoader.loadType(TypeName ("Changes", _namePackage = Seq ("draco", "dreams", "user")))
  lazy val dracoType: Type[Changes] = Type[Changes] (typeDefinition)
  lazy val domainType: Domain[User] = Domain[User] (typeDefinition)

  def apply (
    _before: => draco.DomainOntology,
    _after: => draco.DomainOntology
  ) : Changes = new Changes {
    override lazy val before: draco.DomainOntology = _before
    override lazy val after: draco.DomainOntology = _after
    override lazy val written: Seq[draco.TypeDefinition] = definitions(after).filter(td => changed(before, td))
    override lazy val dereferenced: Seq[draco.TypeName] = before.domainDictionary.domains.flatMap(d => d.typeDictionary.elementTypes).map(td => td.typeName).filter(name => !after.defines(name))
    override lazy val typeDefinition: TypeDefinition = Changes.typeDefinition
  }

  lazy val Null: Changes = apply(
    _before = null.asInstanceOf[draco.DomainOntology],
    _after = null.asInstanceOf[draco.DomainOntology]
  )

  def definitions(_ontology: => draco.DomainOntology): Seq[draco.TypeDefinition] = {
    lazy val ontology: draco.DomainOntology = _ontology
    ontology.domainDictionary.domains.flatMap(d => d.typeDictionary.elementTypes.prepended(d.typeDefinition))
  }
  def changed(_held: => draco.DomainOntology, _definition: => draco.TypeDefinition): Boolean = {
    lazy val held: draco.DomainOntology = _held
    lazy val definition: draco.TypeDefinition = _definition
    Request.definitionOf(held, definition.typeName).fold(true, earlier => earlier != definition && draco.Drake.emit(earlier) != draco.Drake.emit(definition))
  }
}
