package draco.dreams

import draco.dreams.user.Request

import draco._
import org.evrete.api.{Knowledge, RhsContext}

trait UpdateMalformed extends DracoType

object UpdateMalformed extends App with DracoType {
  override lazy val typeDefinition: TypeDefinition = TypeLoader.loadType(TypeName ("UpdateMalformed", _namePackage = Seq ("draco", "dreams")))
  lazy val dracoType: Type[UpdateMalformed] = Type[UpdateMalformed] (typeDefinition)
  lazy val domainType: Domain[Dreams] = Domain[Dreams] (typeDefinition)
  def w0(u: draco.dreams.Update, h: Held): Boolean = h.ontology.defines(u.name) && !Request.refusals(h.ontology, u.name, u.sections).isEmpty
  private lazy val action: RhsContext => Unit = (ctx: RhsContext) => {
      val u: draco.dreams.Update = ctx.get[draco.dreams.Update]("$u")
      val h: Held = ctx.get[Held]("$h")
      lazy val reasons: Seq[String] = Request.refusals(h.ontology, u.name, u.sections)
      reasons.foreach(reason => ctx.insert(draco.Problem(u.name, reason)))
  }

  private lazy val pattern: Knowledge => Unit = (knowledge: Knowledge) => {
    knowledge
    .builder()
    .newRule ("draco.dreams.UpdateMalformed")
    .forEach (
      "$u", classOf[draco.dreams.Update],
      "$h", classOf[Held]
    )
    .where("draco.dreams.UpdateMalformed.w0($u, $h)")
    .execute (action(_))
    .build()
  }

  lazy val ruleType: RuleType = Rule[UpdateMalformed] (
    _pattern = pattern,
    _action = action
  )
}
