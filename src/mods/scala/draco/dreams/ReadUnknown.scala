package draco.dreams

import draco._
import org.evrete.api.{Knowledge, RhsContext}

trait ReadUnknown extends DracoType

object ReadUnknown extends App with DracoType {
  override lazy val typeDefinition: TypeDefinition = TypeLoader.loadType(TypeName ("ReadUnknown", _namePackage = Seq ("draco", "dreams")))
  lazy val dracoType: Type[ReadUnknown] = Type[ReadUnknown] (typeDefinition)
  lazy val domainType: Domain[Dreams] = Domain[Dreams] (typeDefinition)
  def w0(r: draco.dreams.Read, h: Held): Boolean = !h.ontology.defines(r.name)
  private lazy val action: RhsContext => Unit = (ctx: RhsContext) => {
      val r: draco.dreams.Read = ctx.get[draco.dreams.Read]("$r")
      val h: Held = ctx.get[Held]("$h")
      ctx.insert(draco.Problem(r.name, s"type ${r.name.namePath} is not in the held ontology"))
  }

  private lazy val pattern: Knowledge => Unit = (knowledge: Knowledge) => {
    knowledge
    .builder()
    .newRule ("draco.dreams.ReadUnknown")
    .forEach (
      "$r", classOf[draco.dreams.Read],
      "$h", classOf[Held]
    )
    .where("draco.dreams.ReadUnknown.w0($r, $h)")
    .execute (action(_))
    .build()
  }

  lazy val ruleType: RuleType = Rule[ReadUnknown] (
    _pattern = pattern,
    _action = action
  )
}
