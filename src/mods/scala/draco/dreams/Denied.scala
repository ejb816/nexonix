package draco.dreams

import draco._
import io.circe.{Decoder, Encoder, Json}
import io.circe.syntax.EncoderOps

trait Denied extends Answer {
  val problems: Seq[draco.Problem]
}

object Denied extends App with DracoType {
  override lazy val typeDefinition: TypeDefinition = TypeLoader.loadType(TypeName ("Denied", _namePackage = Seq ("draco", "dreams")))
  lazy val dracoType: Type[Denied] = Type[Denied] (typeDefinition)
  lazy val domainType: Domain[Dreams] = Domain[Dreams] (typeDefinition)

  implicit lazy val encoder: Encoder[Denied] = Encoder.instance { x =>
    val fields = Seq(
      Some("name" -> x.name.asJson),
      Some("problems" -> x.problems.asJson)
    ).flatten
    Json.obj(fields: _*)
  }
  implicit lazy val decoder: Decoder[Denied] = Decoder.instance { cursor =>
    for {
      _name <- cursor.downField("name").as[draco.TypeName]
      _problems <- cursor.downField("problems").as[Option[Seq[draco.Problem]]].map(_.getOrElse(Seq.empty))
    } yield Denied (_name, _problems)
  }

  def apply (
    _name: => draco.TypeName,
    _problems: => Seq[draco.Problem]
  ) : Denied = new Denied {
    override lazy val name: draco.TypeName = _name
    override lazy val problems: Seq[draco.Problem] = _problems
    override lazy val typeDefinition: TypeDefinition = Denied.typeDefinition
  }

  lazy val Null: Denied = apply(
    _name = null.asInstanceOf[draco.TypeName],
    _problems = Seq.empty
  )


}
