package draco.dreams

import draco.dreams.user.Request

import draco._
import io.circe.{Decoder, Encoder, Json}
import io.circe.syntax.EncoderOps

trait Create extends Command {
  val name: draco.TypeName
  def proposal(_held: => draco.DomainOntology): draco.DomainOntology = {
    lazy val held: draco.DomainOntology = _held
    Request.creating(held, name)
  }
}

object Create extends App with DracoType {
  override lazy val typeDefinition: TypeDefinition = TypeLoader.loadType(TypeName ("Create", _namePackage = Seq ("draco", "dreams")))
  lazy val dracoType: Type[Create] = Type[Create] (typeDefinition)
  lazy val domainType: Domain[Dreams] = Domain[Dreams] (typeDefinition)

  implicit lazy val encoder: Encoder[Create] = Encoder.instance { x =>
    val fields = Seq(
      Some("name" -> x.name.asJson)
    ).flatten
    Json.obj(fields: _*)
  }
  implicit lazy val decoder: Decoder[Create] = Decoder.instance { cursor =>
    for {
      _name <- cursor.downField("name").as[draco.TypeName]
    } yield Create (_name)
  }

  def apply (
    _name: => draco.TypeName
  ) : Create = new Create {
    override lazy val name: draco.TypeName = _name
    override lazy val typeDefinition: TypeDefinition = Create.typeDefinition
  }

  lazy val Null: Create = apply(
    _name = null.asInstanceOf[draco.TypeName]
  )


}
