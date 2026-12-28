package draco.dreams

import draco.dreams.editor.Editor
import draco.dreams.user.Latent
import draco.dreams.user.Response

import draco._
import io.circe.{Decoder, Encoder, Json}
import io.circe.syntax.EncoderOps
import scala.collection.mutable

trait Initialization extends DracoType {
  val definitions: Seq[draco.TypeDefinition]
  val domains: Seq[draco.TypeDefinition]
  val messages: Seq[Latent]
  val initial: draco.DomainOntology
  val responses: mutable.Buffer[Response]
  var ontology: draco.DomainOntology
  val note: Response => Unit
  val keep: draco.DomainOntology => Unit
  def members(_domain: => draco.TypeDefinition): Seq[draco.TypeDefinition] = {
    lazy val domain: draco.TypeDefinition = _domain
    definitions.filter(td => td.domainAspect.typeName.namePath == domain.typeName.namePath && td.typeName.namePath != domain.typeName.namePath)
  }
  def owns(_domain: => draco.TypeDefinition, _typeName: => draco.TypeName): Boolean = {
    lazy val domain: draco.TypeDefinition = _domain
    lazy val typeName: draco.TypeName = _typeName
    domain.typeName.namePath == typeName.namePath || members(domain).exists(m => m.typeName.namePath == typeName.namePath)
  }
  def parents(_domain: => draco.TypeDefinition): Seq[draco.TypeName] = {
    lazy val domain: draco.TypeDefinition = _domain
    members(domain).prepended(domain).flatMap(td => draco.DracoAspect.parents(td.dracoAspect)).filter(p => !owns(domain, p))
  }
  def ready(_domain: => draco.TypeDefinition, _placed: => Seq[draco.TypeDefinition]): Boolean = {
    lazy val domain: draco.TypeDefinition = _domain
    lazy val placed: Seq[draco.TypeDefinition] = _placed
    parents(domain).filter(p => domains.exists(l => owns(l, p))).forall(p => placed.exists(l => owns(l, p)))
  }
  def order(_placed: => Seq[draco.TypeDefinition], _remaining: => Seq[draco.TypeDefinition]): Seq[draco.TypeDefinition] = {
    lazy val placed: Seq[draco.TypeDefinition] = _placed
    lazy val remaining: Seq[draco.TypeDefinition] = _remaining
    lazy val wave: Seq[draco.TypeDefinition] = remaining.filter(l => ready(l, placed))
    lazy val rest: Seq[draco.TypeDefinition] = remaining.filterNot(l => ready(l, placed))
    (if (wave.isEmpty) draco.drake.Present[Unit](()) else draco.drake.Absent[Unit]()).ifThenElse(placed ++ remaining, order(placed ++ wave, rest))
  }
  def ordered: Seq[draco.TypeDefinition] = order(Seq.empty, domains)
  def skeleton(_domain: => draco.TypeDefinition): Latent = {
    lazy val domain: draco.TypeDefinition = _domain
    Latent(domain.typeName, members(domain).map(m => m.typeName))
  }
  def specifics(_domain: => draco.TypeDefinition): Seq[Latent] = {
    lazy val domain: draco.TypeDefinition = _domain
    members(domain).prepended(domain).map(td => Latent(td.typeName, Seq.empty, Seq(draco.Drake.emit(td))))
  }
  def latents(_domain: => draco.TypeDefinition): Seq[Latent] = {
    lazy val domain: draco.TypeDefinition = _domain
    specifics(domain).prepended(skeleton(domain))
  }
  def editorType: draco.ActorType = Editor.actorType(initial, note, keep)
  def run(_editor: => Latent => Unit): Unit = {
    lazy val editor: Latent => Unit = _editor
    messages.foreach(editor)
  }
  def complete: Boolean = responses.size == messages.size
  def accepted: Boolean = complete && responses.forall(r => r.accepted)
}

object Initialization extends App with DracoType {
  override lazy val typeDefinition: TypeDefinition = TypeLoader.loadType(TypeName ("Initialization", _namePackage = Seq ("draco", "dreams")))
  lazy val dracoType: Type[Initialization] = Type[Initialization] (typeDefinition)
  lazy val domainType: Domain[Dreams] = Domain[Dreams] (typeDefinition)

  implicit lazy val encoder: Encoder[Initialization] = Encoder.instance { x =>
    val fields = Seq(
      if (x.definitions.nonEmpty) Some("definitions" -> x.definitions.asJson) else None
    ).flatten
    Json.obj(fields: _*)
  }
  implicit lazy val decoder: Decoder[Initialization] = Decoder.instance { cursor =>
    for {
      _definitions <- cursor.downField("definitions").as[Option[Seq[draco.TypeDefinition]]].map(_.getOrElse(Seq.empty))
    } yield Initialization (_definitions)
  }

  def apply (
    _definitions: => Seq[draco.TypeDefinition] = Seq.empty
  ) : Initialization = new Initialization {
    override lazy val definitions: Seq[draco.TypeDefinition] = _definitions
    override lazy val domains: Seq[draco.TypeDefinition] = definitions.filter(td => td.domainAspect.typeName.namePath == td.typeName.namePath)
    override lazy val messages: Seq[Latent] = ordered.flatMap(l => latents(l))
    override lazy val initial: draco.DomainOntology = draco.DomainOntology()
    override lazy val responses: mutable.Buffer[Response] = scala.collection.mutable.ArrayBuffer()
    override var ontology: draco.DomainOntology = initial
    override lazy val note: Response => Unit = r => responses += r
    override lazy val keep: draco.DomainOntology => Unit = o => ontology = o
    override lazy val typeDefinition: TypeDefinition = Initialization.typeDefinition
  }

  lazy val Null: Initialization = apply()


}
