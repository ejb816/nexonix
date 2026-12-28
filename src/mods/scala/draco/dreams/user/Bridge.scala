package draco.dreams.user

import draco.dreams._
import draco._

trait Bridge extends DracoType

object Bridge extends App with DracoType {
  override lazy val typeDefinition: TypeDefinition = TypeLoader.loadType(TypeName ("Bridge", _namePackage = Seq ("draco", "dreams", "user")))
  lazy val dracoType: Type[Bridge] = Type[Bridge] (typeDefinition)
  lazy val domainType: Domain[User] = Domain[User] (typeDefinition)
}
