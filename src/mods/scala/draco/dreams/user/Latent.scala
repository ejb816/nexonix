package draco.dreams.user

import draco.dreams._
import draco._
import io.circe.{Decoder, Encoder, Json}
import io.circe.syntax.EncoderOps

trait Latent extends Request {
  val name: draco.TypeName
  val members: Seq[draco.TypeName]
  val sections: Seq[String]
  def proposal(_accepted: => draco.DomainOntology): draco.DomainOntology = {
    lazy val accepted: draco.DomainOntology = _accepted
    (if (!sections.isEmpty) draco.drake.Present[Unit](()) else draco.drake.Absent[Unit]()).ifThenElse((if (refusals(accepted).isEmpty) draco.drake.Present[Unit](()) else draco.drake.Absent[Unit]()).ifThenElse(Request.updating(present(accepted), name, sections), accepted), (if (!members.isEmpty) draco.drake.Present[Unit](()) else draco.drake.Absent[Unit]()).ifThenElse(declaring(present(accepted)), present(accepted)))
  }
  def subject(_accepted: => draco.DomainOntology): draco.TypeDefinition = {
    lazy val accepted: draco.DomainOntology = _accepted
    Request.definitionOf(proposal(accepted), name).fold(draco.TypeDefinition(name), td => td)
  }
  def contents(_accepted: => draco.DomainOntology): Seq[draco.TypeDefinition] = {
    lazy val accepted: draco.DomainOntology = _accepted
    proposal(accepted).holding(name).fold(Seq.empty, d => d.typeDictionary.elementTypes)
  }
  def present(_accepted: => draco.DomainOntology): draco.DomainOntology = {
    lazy val accepted: draco.DomainOntology = _accepted
    (if (accepted.defines(name)) draco.drake.Present[Unit](()) else draco.drake.Absent[Unit]()).ifThenElse(accepted, Request.creating(accepted, name))
  }
  def refusals(_accepted: => draco.DomainOntology): Seq[String] = {
    lazy val accepted: draco.DomainOntology = _accepted
    Request.refusals(present(accepted), name, sections)
  }
  def declaring(_base: => draco.DomainOntology): draco.DomainOntology = {
    lazy val base: draco.DomainOntology = _base
    lazy val listed: Seq[draco.TypeName] = base.holding(name).fold(Seq.empty, d => d.typeDictionary.elementTypes.map(td => td.typeName))
    lazy val leaving: Seq[draco.TypeName] = listed.filter(held => !members.exists(m => m.namePath == held.namePath))
    lazy val arriving: Seq[draco.TypeName] = members.filter(m => !base.defines(m))
    dereferencing(placing(base, arriving), leaving)
  }
  def placing(_held: => draco.DomainOntology, _names: => Seq[draco.TypeName]): draco.DomainOntology = {
    lazy val held: draco.DomainOntology = _held
    lazy val names: Seq[draco.TypeName] = _names
    (if (names.isEmpty) draco.drake.Present[Unit](()) else draco.drake.Absent[Unit]()).ifThenElse(held, placing(Request.creating(held, names.head), names.tail))
  }
  def dereferencing(_held: => draco.DomainOntology, _names: => Seq[draco.TypeName]): draco.DomainOntology = {
    lazy val held: draco.DomainOntology = _held
    lazy val names: Seq[draco.TypeName] = _names
    (if (names.isEmpty) draco.drake.Present[Unit](()) else draco.drake.Absent[Unit]()).ifThenElse(held, dereferencing(Request.deleting(held, names.head), names.tail))
  }
}

object Latent extends App with DracoType {
  override lazy val typeDefinition: TypeDefinition = TypeLoader.loadType(TypeName ("Latent", _namePackage = Seq ("draco", "dreams", "user")))
  lazy val dracoType: Type[Latent] = Type[Latent] (typeDefinition)
  lazy val domainType: Domain[User] = Domain[User] (typeDefinition)

  implicit lazy val encoder: Encoder[Latent] = Encoder.instance { x =>
    val fields = Seq(
      Some("name" -> x.name.asJson),
      if (x.members.nonEmpty) Some("members" -> x.members.asJson) else None,
      if (x.sections.nonEmpty) Some("sections" -> x.sections.asJson) else None
    ).flatten
    Json.obj(fields: _*)
  }
  implicit lazy val decoder: Decoder[Latent] = Decoder.instance { cursor =>
    for {
      _name <- cursor.downField("name").as[draco.TypeName]
      _members <- cursor.downField("members").as[Option[Seq[draco.TypeName]]].map(_.getOrElse(Seq.empty))
      _sections <- cursor.downField("sections").as[Option[Seq[String]]].map(_.getOrElse(Seq.empty))
    } yield Latent (_name, _members, _sections)
  }

  def apply (
    _name: => draco.TypeName,
    _members: => Seq[draco.TypeName] = Seq.empty,
    _sections: => Seq[String] = Seq.empty
  ) : Latent = new Latent {
    override lazy val name: draco.TypeName = _name
    override lazy val members: Seq[draco.TypeName] = _members
    override lazy val sections: Seq[String] = _sections
    override lazy val typeDefinition: TypeDefinition = Latent.typeDefinition
  }

  lazy val Null: Latent = apply(
    _name = null.asInstanceOf[draco.TypeName],
    _members = Seq.empty,
    _sections = Seq.empty
  )


}
