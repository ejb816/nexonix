package draco.dreams.user

import draco.drake.Presence

import draco.dreams._
import draco._

trait Request extends DracoType {
  def proposal(_accepted: => draco.DomainOntology): draco.DomainOntology
  def subject(_accepted: => draco.DomainOntology): draco.TypeDefinition
  def contents(_accepted: => draco.DomainOntology): Seq[draco.TypeDefinition]
}

object Request extends App with DracoType {
  override lazy val typeDefinition: TypeDefinition = TypeLoader.loadType(TypeName ("Request", _namePackage = Seq ("draco", "dreams", "user")))
  lazy val dracoType: Type[Request] = Type[Request] (typeDefinition)
  lazy val domainType: Domain[User] = Domain[User] (typeDefinition)

  def owner(_held: => draco.DomainOntology, _name: => draco.TypeName): Presence[draco.DomainType] = {
    lazy val held: draco.DomainOntology = _held
    lazy val name: draco.TypeName = _name
    (held.domainDictionary.domains.find(d => d.typeDefinition.typeName.namePackage == name.namePackage) match { case Some(v) => draco.drake.Present(v); case None => draco.drake.Absent() })
  }
  def initial(_name: => draco.TypeName, _domain: => draco.TypeName): draco.TypeDefinition = {
    lazy val name: draco.TypeName = _name
    lazy val domain: draco.TypeName = _domain
    draco.TypeDefinition(name, _domainAspect = draco.DomainAspect(domain))
  }
  def listing(_definition: => draco.TypeDefinition, _member: => String): draco.TypeDefinition = {
    lazy val definition: draco.TypeDefinition = _definition
    lazy val member: String = _member
    draco.TypeDefinition(definition.typeName, definition.uses, definition.dracoAspect, draco.DomainAspect(definition.domainAspect.typeName, definition.domainAspect.elementTypeNames ++ Seq(member), definition.domainAspect.source, definition.domainAspect.target), definition.ruleAspect, definition.actorAspect, definition.codecAspect)
  }
  def delisting(_definition: => draco.TypeDefinition, _member: => String): draco.TypeDefinition = {
    lazy val definition: draco.TypeDefinition = _definition
    lazy val member: String = _member
    draco.TypeDefinition(definition.typeName, definition.uses, definition.dracoAspect, draco.DomainAspect(definition.domainAspect.typeName, definition.domainAspect.elementTypeNames.filter(listed => listed != member), definition.domainAspect.source, definition.domainAspect.target), definition.ruleAspect, definition.actorAspect, definition.codecAspect)
  }
  def definitionOf(_held: => draco.DomainOntology, _name: => draco.TypeName): Presence[draco.TypeDefinition] = {
    lazy val held: draco.DomainOntology = _held
    lazy val name: draco.TypeName = _name
    (held.domainDictionary.domains.find(d => d.typeDefinition.typeName.namePath == name.namePath).map(d => d.typeDefinition).orElse(held.domainDictionary.domains.find(d => d.typeDefinition.typeName.namePackage == name.namePackage).flatMap(d => d.typeDictionary.elementTypes.find(td => td.typeName.name == name.name))) match { case Some(v) => draco.drake.Present(v); case None => draco.drake.Absent() })
  }
  def refusals(_held: => draco.DomainOntology, _name: => draco.TypeName, _sections: => Seq[String]): Seq[String] = {
    lazy val held: draco.DomainOntology = _held
    lazy val name: draco.TypeName = _name
    lazy val sections: Seq[String] = _sections
    definitionOf(held, name).fold(Seq.empty, td => draco.Drake.refusals(td, sections))
  }
  def creating(_held: => draco.DomainOntology, _name: => draco.TypeName): draco.DomainOntology = {
    lazy val held: draco.DomainOntology = _held
    lazy val name: draco.TypeName = _name
    owner(held, name).fold(held.including(draco.Domain(initial(name, name))), d => held.including(draco.Domain(listing(d.typeDefinition, name.name), d.typeDictionary.elementTypes ++ Seq(initial(name, d.typeDefinition.typeName)))))
  }
  def updating(_held: => draco.DomainOntology, _name: => draco.TypeName, _sections: => Seq[String]): draco.DomainOntology = {
    lazy val held: draco.DomainOntology = _held
    lazy val name: draco.TypeName = _name
    lazy val sections: Seq[String] = _sections
    (if (held.holds(name)) draco.drake.Present[Unit](()) else draco.drake.Absent[Unit]()).ifThenElse(held.holding(name).fold(held, d => held.including(draco.Domain(draco.Drake.update(d.typeDefinition, sections), d.typeDictionary.elementTypes))), owner(held, name).fold(held, d => held.including(draco.Domain(d.typeDefinition, d.typeDictionary.elementTypes.map(td => (if (td.typeName.name == name.name) draco.drake.Present[Unit](()) else draco.drake.Absent[Unit]()).ifThenElse(draco.Drake.update(td, sections), td))))))
  }
  def deleting(_held: => draco.DomainOntology, _name: => draco.TypeName): draco.DomainOntology = {
    lazy val held: draco.DomainOntology = _held
    lazy val name: draco.TypeName = _name
    (if (held.holds(name)) draco.drake.Present[Unit](()) else draco.drake.Absent[Unit]()).ifThenElse(held.excluding(name), owner(held, name).fold(held, d => held.including(draco.Domain(delisting(d.typeDefinition, name.name), d.typeDictionary.elementTypes.filter(td => td.typeName.name != name.name)))))
  }
}
