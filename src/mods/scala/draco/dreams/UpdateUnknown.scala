package draco.dreams

import draco._
import org.evrete.api.{Knowledge, RhsContext}

trait UpdateUnknown extends DracoType

object UpdateUnknown extends App with DracoType {
  override lazy val typeDefinition: TypeDefinition = TypeLoader.loadType(TypeName ("UpdateUnknown", _namePackage = Seq ("draco", "dreams")))
  lazy val dracoType: Type[UpdateUnknown] = Type[UpdateUnknown] (typeDefinition)
  lazy val domainType: Domain[Dreams] = Domain[Dreams] (typeDefinition)
  def w0(u: draco.dreams.Update, h: Held): Boolean = !h.ontology.defines(u.name)
  private lazy val action: RhsContext => Unit = (ctx: RhsContext) => {
      val u: draco.dreams.Update = ctx.get[draco.dreams.Update]("$u")
      val h: Held = ctx.get[Held]("$h")
      ctx.insert(draco.Problem(u.name, s"type ${u.name.namePath} is not in the held ontology"))
  }

  private lazy val pattern: Knowledge => Unit = (knowledge: Knowledge) => {
    knowledge
    .builder()
    .newRule ("draco.dreams.UpdateUnknown")
    .forEach (
      "$u", classOf[draco.dreams.Update],
      "$h", classOf[Held]
    )
    .where("draco.dreams.UpdateUnknown.w0($u, $h)")
    .execute (action(_))
    .build()
  }

  lazy val ruleType: RuleType = Rule[UpdateUnknown] (
    _pattern = pattern,
    _action = action
  )
}
