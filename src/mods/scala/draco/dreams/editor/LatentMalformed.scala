package draco.dreams.editor

import draco.dreams.user.Latent

import draco.dreams._
import draco._
import org.evrete.api.{Knowledge, RhsContext}

trait LatentMalformed extends DracoType

object LatentMalformed extends App with DracoType {
  override lazy val typeDefinition: TypeDefinition = TypeLoader.loadType(TypeName ("LatentMalformed", _namePackage = Seq ("draco", "dreams", "editor")))
  lazy val dracoType: Type[LatentMalformed] = Type[LatentMalformed] (typeDefinition)
  lazy val domainType: Domain[Editor] = Domain[Editor] (typeDefinition)
  def w0(l: Latent, a: draco.dreams.editor.Accepted): Boolean = !l.refusals(a.ontology).isEmpty
  private lazy val action: RhsContext => Unit = (ctx: RhsContext) => {
      val l: Latent = ctx.get[Latent]("$l")
      val a: draco.dreams.editor.Accepted = ctx.get[draco.dreams.editor.Accepted]("$a")
      lazy val reasons: Seq[String] = l.refusals(a.ontology)
      reasons.foreach(reason => ctx.insert(draco.Problem(l.name, reason)))
  }

  private lazy val pattern: Knowledge => Unit = (knowledge: Knowledge) => {
    knowledge
    .builder()
    .newRule ("draco.dreams.editor.LatentMalformed")
    .forEach (
      "$l", classOf[Latent],
      "$a", classOf[draco.dreams.editor.Accepted]
    )
    .where("draco.dreams.editor.LatentMalformed.w0($l, $a)")
    .execute (action(_))
    .build()
  }

  lazy val ruleType: RuleType = Rule[LatentMalformed] (
    _pattern = pattern,
    _action = action
  )
}
