package draco

import draco.drake.Presence

trait DomainOntology extends DracoType {
  val domainDictionary: DomainDictionary
  val derivations: Seq[Derivation]
  def owns(_domain: => DomainType, _typeName: => TypeName): Boolean = {
    lazy val domain: DomainType = _domain
    lazy val typeName: TypeName = _typeName
    domain.typeDefinition.typeName.namePath == typeName.namePath || domain.typeDictionary.elementTypes.exists(td => td.typeName.namePath == typeName.namePath)
  }
  def defines(_typeName: => TypeName): Boolean = {
    lazy val typeName: TypeName = _typeName
    domainDictionary.domains.exists(domain => owns(domain, typeName))
  }
  def dependencies(_domain: => DomainType): Seq[DomainType] = {
    lazy val domain: DomainType = _domain
    domainDictionary.domains.filter(other => other.typeDefinition.typeName != domain.typeDefinition.typeName && derivations.exists(edge => owns(domain, edge.child) && owns(other, edge.parent)))
  }
  def including(_domain: => DomainType): DomainOntology = {
    lazy val domain: DomainType = _domain
    DomainOntology(domainDictionary.domains.filter(other => other.typeDefinition.typeName.namePath != domain.typeDefinition.typeName.namePath) ++ Seq(domain))
  }
  def excluding(_typeName: => TypeName): DomainOntology = {
    lazy val typeName: TypeName = _typeName
    DomainOntology(domainDictionary.domains.filter(other => other.typeDefinition.typeName.namePath != typeName.namePath))
  }
  def holds(_typeName: => TypeName): Boolean = {
    lazy val typeName: TypeName = _typeName
    domainDictionary.domains.exists(domain => domain.typeDefinition.typeName.namePath == typeName.namePath)
  }
  def holding(_typeName: => TypeName): Presence[DomainType] = {
    lazy val typeName: TypeName = _typeName
    (domainDictionary.domains.find(domain => domain.typeDefinition.typeName.namePath == typeName.namePath) match { case Some(v) => draco.drake.Present(v); case None => draco.drake.Absent() })
  }
  def ancestors(_typeName: => TypeName): Seq[TypeName] = {
    lazy val typeName: TypeName = _typeName
    lazy val parents: Seq[TypeName] = derivations.filter(edge => edge.child.namePath == typeName.namePath).map(edge => edge.parent)
    parents ++ parents.flatMap(parent => ancestors(parent))
  }
  def relatedFactTypes(_domain: => DomainType): Seq[(TypeName, TypeName)] = {
    lazy val domain: DomainType = _domain
    lazy val facts: Seq[TypeName] = domain.typeDictionary.elementTypes.flatMap(member => TypeDefinition.factTypes(member)).distinct
    facts.flatMap(fact => ancestors(fact).filter(ancestor => facts.exists(other => other.namePath == ancestor.namePath)).map(ancestor => (fact, ancestor)))
  }
}

object DomainOntology extends App with DracoType {
  override lazy val typeDefinition: TypeDefinition = TypeLoader.loadType(TypeName ("DomainOntology", _namePackage = Seq ("draco")))
  lazy val dracoType: Type[DomainOntology] = Type[DomainOntology] (typeDefinition)
  lazy val domainType: Domain[Draco] = Domain[Draco] (typeDefinition)

  def apply (
    _domains: => Seq[DomainType] = Seq.empty
  ) : DomainOntology = new DomainOntology {
    override lazy val domainDictionary: DomainDictionary = DomainDictionary(_domains)
    override lazy val derivations: Seq[Derivation] = _domains.flatMap(domain => domain.typeDictionary.elementTypes.prepended(domain.typeDefinition).flatMap(td => DracoAspect.parents(td.dracoAspect).map(parent => Derivation(td.typeName, parent))))
    override lazy val typeDefinition: TypeDefinition = DomainOntology.typeDefinition
  }

  lazy val Null: DomainOntology = apply()


}
