package draco.dreams

import draco.dreams.user.Request

import draco._
import io.circe.{Decoder, Encoder, Json}
import io.circe.syntax.EncoderOps

trait Update extends Command {
  val name: draco.TypeName
  val sections: Seq[String]
  def proposal(_held: => draco.DomainOntology): draco.DomainOntology = {
    lazy val held: draco.DomainOntology = _held
    Request.updating(held, name, sections)
  }
}

object Update extends App with DracoType {
  override lazy val typeDefinition: TypeDefinition = TypeLoader.loadType(TypeName ("Update", _namePackage = Seq ("draco", "dreams")))
  lazy val dracoType: Type[Update] = Type[Update] (typeDefinition)
  lazy val domainType: Domain[Dreams] = Domain[Dreams] (typeDefinition)

  implicit lazy val encoder: Encoder[Update] = Encoder.instance { x =>
    val fields = Seq(
      Some("name" -> x.name.asJson),
      Some("sections" -> x.sections.asJson)
    ).flatten
    Json.obj(fields: _*)
  }
  implicit lazy val decoder: Decoder[Update] = Decoder.instance { cursor =>
    for {
      _name <- cursor.downField("name").as[draco.TypeName]
      _sections <- cursor.downField("sections").as[Option[Seq[String]]].map(_.getOrElse(Seq.empty))
    } yield Update (_name, _sections)
  }

  def apply (
    _name: => draco.TypeName,
    _sections: => Seq[String]
  ) : Update = new Update {
    override lazy val name: draco.TypeName = _name
    override lazy val sections: Seq[String] = _sections
    override lazy val typeDefinition: TypeDefinition = Update.typeDefinition
  }

  lazy val Null: Update = apply(
    _name = null.asInstanceOf[draco.TypeName],
    _sections = Seq.empty
  )


}
