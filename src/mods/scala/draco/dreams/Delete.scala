package draco.dreams

import draco.dreams.user.Request

import draco._
import io.circe.{Decoder, Encoder, Json}
import io.circe.syntax.EncoderOps

trait Delete extends Command {
  val name: draco.TypeName
  def proposal(_held: => draco.DomainOntology): draco.DomainOntology = {
    lazy val held: draco.DomainOntology = _held
    Request.deleting(held, name)
  }
}

object Delete extends App with DracoType {
  override lazy val typeDefinition: TypeDefinition = TypeLoader.loadType(TypeName ("Delete", _namePackage = Seq ("draco", "dreams")))
  lazy val dracoType: Type[Delete] = Type[Delete] (typeDefinition)
  lazy val domainType: Domain[Dreams] = Domain[Dreams] (typeDefinition)

  implicit lazy val encoder: Encoder[Delete] = Encoder.instance { x =>
    val fields = Seq(
      Some("name" -> x.name.asJson)
    ).flatten
    Json.obj(fields: _*)
  }
  implicit lazy val decoder: Decoder[Delete] = Decoder.instance { cursor =>
    for {
      _name <- cursor.downField("name").as[draco.TypeName]
    } yield Delete (_name)
  }

  def apply (
    _name: => draco.TypeName
  ) : Delete = new Delete {
    override lazy val name: draco.TypeName = _name
    override lazy val typeDefinition: TypeDefinition = Delete.typeDefinition
  }

  lazy val Null: Delete = apply(
    _name = null.asInstanceOf[draco.TypeName]
  )


}
