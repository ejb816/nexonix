package draco.dreams

import draco._
import org.evrete.api.{Knowledge, RhsContext}

trait CreateTaken extends DracoType

object CreateTaken extends App with DracoType {
  override lazy val typeDefinition: TypeDefinition = TypeLoader.loadType(TypeName ("CreateTaken", _namePackage = Seq ("draco", "dreams")))
  lazy val dracoType: Type[CreateTaken] = Type[CreateTaken] (typeDefinition)
  lazy val domainType: Domain[Dreams] = Domain[Dreams] (typeDefinition)
  def w0(c: draco.dreams.Create, h: Held): Boolean = h.ontology.defines(c.name)
  private lazy val action: RhsContext => Unit = (ctx: RhsContext) => {
      val c: draco.dreams.Create = ctx.get[draco.dreams.Create]("$c")
      val h: Held = ctx.get[Held]("$h")
      ctx.insert(draco.Problem(c.name, s"type ${c.name.namePath} is already in the held ontology"))
  }

  private lazy val pattern: Knowledge => Unit = (knowledge: Knowledge) => {
    knowledge
    .builder()
    .newRule ("draco.dreams.CreateTaken")
    .forEach (
      "$c", classOf[draco.dreams.Create],
      "$h", classOf[Held]
    )
    .where("draco.dreams.CreateTaken.w0($c, $h)")
    .execute (action(_))
    .build()
  }

  lazy val ruleType: RuleType = Rule[CreateTaken] (
    _pattern = pattern,
    _action = action
  )
}
