package draco.dreams.editor

import draco.dreams._
import draco._
import org.evrete.api.{Knowledge, RhsContext}

trait DeleteUnheld extends DracoType

object DeleteUnheld extends App with DracoType {
  override lazy val typeDefinition: TypeDefinition = TypeLoader.loadType(TypeName ("DeleteUnheld", _namePackage = Seq ("draco", "dreams", "editor")))
  lazy val dracoType: Type[DeleteUnheld] = Type[DeleteUnheld] (typeDefinition)
  lazy val domainType: Domain[Editor] = Domain[Editor] (typeDefinition)
  def w0(d: draco.dreams.user.Delete, a: draco.dreams.editor.Accepted): Boolean = !a.ontology.holds(d.domain)
  private lazy val action: RhsContext => Unit = (ctx: RhsContext) => {
      val d: draco.dreams.user.Delete = ctx.get[draco.dreams.user.Delete]("$d")
      val a: draco.dreams.editor.Accepted = ctx.get[draco.dreams.editor.Accepted]("$a")
      ctx.insert(draco.Problem(d.domain, s"domain ${d.domain.name} is not in the accepted ontology"))
  }

  private lazy val pattern: Knowledge => Unit = (knowledge: Knowledge) => {
    knowledge
    .builder()
    .newRule ("draco.dreams.editor.DeleteUnheld")
    .forEach (
      "$d", classOf[draco.dreams.user.Delete],
      "$a", classOf[draco.dreams.editor.Accepted]
    )
    .where("draco.dreams.editor.DeleteUnheld.w0($d, $a)")
    .execute (action(_))
    .build()
  }

  lazy val ruleType: RuleType = Rule[DeleteUnheld] (
    _pattern = pattern,
    _action = action
  )
}
