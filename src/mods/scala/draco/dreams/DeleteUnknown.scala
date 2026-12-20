package draco.dreams

import draco._
import org.evrete.api.{Knowledge, RhsContext}

trait DeleteUnknown extends DracoType

object DeleteUnknown extends App with DracoType {
  override lazy val typeDefinition: TypeDefinition = TypeLoader.loadType(TypeName ("DeleteUnknown", _namePackage = Seq ("draco", "dreams")))
  lazy val dracoType: Type[DeleteUnknown] = Type[DeleteUnknown] (typeDefinition)
  lazy val domainType: Domain[Dreams] = Domain[Dreams] (typeDefinition)
  def w0(d: draco.dreams.Delete, h: Held): Boolean = !h.ontology.defines(d.name)
  private lazy val action: RhsContext => Unit = (ctx: RhsContext) => {
      val d: draco.dreams.Delete = ctx.get[draco.dreams.Delete]("$d")
      val h: Held = ctx.get[Held]("$h")
      ctx.insert(draco.Problem(d.name, s"type ${d.name.namePath} is not in the held ontology"))
  }

  private lazy val pattern: Knowledge => Unit = (knowledge: Knowledge) => {
    knowledge
    .builder()
    .newRule ("draco.dreams.DeleteUnknown")
    .forEach (
      "$d", classOf[draco.dreams.Delete],
      "$h", classOf[Held]
    )
    .where("draco.dreams.DeleteUnknown.w0($d, $h)")
    .execute (action(_))
    .build()
  }

  lazy val ruleType: RuleType = Rule[DeleteUnknown] (
    _pattern = pattern,
    _action = action
  )
}
