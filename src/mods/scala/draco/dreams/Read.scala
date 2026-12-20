package draco.dreams

import draco._
import io.circe.{Decoder, Encoder, Json}
import io.circe.syntax.EncoderOps

trait Read extends Command {
  val name: draco.TypeName
  def proposal(_held: => draco.DomainOntology): draco.DomainOntology = {
    lazy val held: draco.DomainOntology = _held
    held
  }
}

object Read extends App with DracoType {
  override lazy val typeDefinition: TypeDefinition = TypeLoader.loadType(TypeName ("Read", _namePackage = Seq ("draco", "dreams")))
  lazy val dracoType: Type[Read] = Type[Read] (typeDefinition)
  lazy val domainType: Domain[Dreams] = Domain[Dreams] (typeDefinition)

  implicit lazy val encoder: Encoder[Read] = Encoder.instance { x =>
    val fields = Seq(
      Some("name" -> x.name.asJson)
    ).flatten
    Json.obj(fields: _*)
  }
  implicit lazy val decoder: Decoder[Read] = Decoder.instance { cursor =>
    for {
      _name <- cursor.downField("name").as[draco.TypeName]
    } yield Read (_name)
  }

  def apply (
    _name: => draco.TypeName
  ) : Read = new Read {
    override lazy val name: draco.TypeName = _name
    override lazy val typeDefinition: TypeDefinition = Read.typeDefinition
  }

  lazy val Null: Read = apply(
    _name = null.asInstanceOf[draco.TypeName]
  )


}
