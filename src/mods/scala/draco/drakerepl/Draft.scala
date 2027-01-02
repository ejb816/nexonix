package draco.drakerepl

import draco._
import io.circe.{Decoder, Encoder, Json}
import io.circe.syntax.EncoderOps

trait Draft extends DracoType {
  val text: String
}

object Draft extends App with DracoType {
  override lazy val typeDefinition: TypeDefinition = TypeLoader.loadType(TypeName ("Draft", _namePackage = Seq ("draco", "drakerepl")))
  lazy val dracoType: Type[Draft] = Type[Draft] (typeDefinition)
  lazy val domainType: Domain[DrakeREPL] = Domain[DrakeREPL] (typeDefinition)

  implicit lazy val encoder: Encoder[Draft] = Encoder.instance { x =>
    val fields = Seq(
      if (x.text.nonEmpty) Some("text" -> x.text.asJson) else None
    ).flatten
    Json.obj(fields: _*)
  }
  implicit lazy val decoder: Decoder[Draft] = Decoder.instance { cursor =>
    for {
      _text <- cursor.downField("text").as[Option[String]].map(_.getOrElse(""))
    } yield Draft (_text)
  }

  def apply (
    _text: => String = ""
  ) : Draft = new Draft {
    override lazy val text: String = _text
    override lazy val typeDefinition: TypeDefinition = Draft.typeDefinition
  }

  lazy val Null: Draft = apply()


}
