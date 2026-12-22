package draco

trait DomainDictionary extends Dictionary[TypeName, DomainType] {
  val domains: Seq[DomainType]
}

object DomainDictionary extends App with DracoType {
  override lazy val typeDefinition: TypeDefinition = TypeLoader.loadType(TypeName ("DomainDictionary", _namePackage = Seq ("draco")))
  lazy val dracoType: Type[DomainDictionary] = Type[DomainDictionary] (typeDefinition)
  lazy val domainType: Domain[Draco] = Domain[Draco] (typeDefinition)

  def apply (
    _domains: => Seq[DomainType] = Seq.empty
  ) : DomainDictionary = new DomainDictionary {
    override lazy val domains: Seq[DomainType] = _domains
    override lazy val kvMap: Map[TypeName, DomainType] = _domains.map(domain => (domain.typeDefinition.typeName, domain)).toMap
    override lazy val typeDefinition: TypeDefinition = DomainDictionary.typeDefinition
  }

  lazy val Null: DomainDictionary = apply()


}
