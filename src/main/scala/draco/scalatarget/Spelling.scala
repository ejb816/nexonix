package draco.scalatarget

import draco._
import io.circe.{Decoder, Encoder, Json}
import io.circe.syntax.EncoderOps

trait Spelling extends Primal[String]

object Spelling extends App with DracoType {
  override lazy val typeDefinition: TypeDefinition = TypeLoader.loadType(TypeName ("Spelling", _namePackage = Seq ("draco", "scalatarget")))
  lazy val dracoType: Type[Spelling] = Type[Spelling] (typeDefinition)
  lazy val domainType: Domain[ScalaTarget] = Domain[ScalaTarget] (typeDefinition)

  implicit lazy val encoder: Encoder[Spelling] = Encoder.instance { x =>
    val fields = Seq(
      Some("value" -> x.value.asJson)
    ).flatten
    Json.obj(fields: _*)
  }
  implicit lazy val decoder: Decoder[Spelling] = Decoder.instance { cursor =>
    for {
      _value <- cursor.downField("value").as[Option[String]].map(_.getOrElse(""))
    } yield Spelling (_value)
  }

  def apply (
    _value: => String
  ) : Spelling = new Spelling {
    override lazy val value: String = _value
    override lazy val typeDefinition: TypeDefinition = Spelling.typeDefinition
  }

  lazy val Null: Spelling = apply(
    _value = ""
  )


}
