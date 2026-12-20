package draco.dreams

import draco._

trait Answer extends DracoType {
  val name: draco.TypeName
}

object Answer extends App with DracoType {
  override lazy val typeDefinition: TypeDefinition = TypeLoader.loadType(TypeName ("Answer", _namePackage = Seq ("draco", "dreams")))
  lazy val dracoType: Type[Answer] = Type[Answer] (typeDefinition)
  lazy val domainType: Domain[Dreams] = Domain[Dreams] (typeDefinition)
}
