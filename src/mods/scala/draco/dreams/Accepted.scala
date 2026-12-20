package draco.dreams

import draco._
import io.circe.{Decoder, Encoder, Json}
import io.circe.syntax.EncoderOps

trait Accepted extends Answer {
  val definition: draco.TypeDefinition
}

object Accepted extends App with DracoType {
  override lazy val typeDefinition: TypeDefinition = TypeLoader.loadType(TypeName ("Accepted", _namePackage = Seq ("draco", "dreams")))
  lazy val dracoType: Type[Accepted] = Type[Accepted] (typeDefinition)
  lazy val domainType: Domain[Dreams] = Domain[Dreams] (typeDefinition)

  implicit lazy val encoder: Encoder[Accepted] = Encoder.instance { x =>
    val fields = Seq(
      Some("name" -> x.name.asJson),
      Some("definition" -> x.definition.asJson)
    ).flatten
    Json.obj(fields: _*)
  }
  implicit lazy val decoder: Decoder[Accepted] = Decoder.instance { cursor =>
    for {
      _name <- cursor.downField("name").as[draco.TypeName]
      _definition <- cursor.downField("definition").as[draco.TypeDefinition]
    } yield Accepted (_name, _definition)
  }

  def apply (
    _name: => draco.TypeName,
    _definition: => draco.TypeDefinition
  ) : Accepted = new Accepted {
    override lazy val name: draco.TypeName = _name
    override lazy val definition: draco.TypeDefinition = _definition
    override lazy val typeDefinition: TypeDefinition = Accepted.typeDefinition
  }

  lazy val Null: Accepted = apply(
    _name = null.asInstanceOf[draco.TypeName],
    _definition = null.asInstanceOf[draco.TypeDefinition]
  )


}
