package draco.dreams.editor

import draco.dreams.user.Request

import draco.dreams._
import draco._
import org.evrete.api.{Knowledge, RhsContext}

trait ProblemRuleUnowned extends DracoType

object ProblemRuleUnowned extends App with DracoType {
  override lazy val typeDefinition: TypeDefinition = TypeLoader.loadType(TypeName ("ProblemRuleUnowned", _namePackage = Seq ("draco", "dreams", "editor")))
  lazy val dracoType: Type[ProblemRuleUnowned] = Type[ProblemRuleUnowned] (typeDefinition)
  lazy val domainType: Domain[Editor] = Domain[Editor] (typeDefinition)

  private lazy val action: RhsContext => Unit = (ctx: RhsContext) => {
      val o: draco.DomainOntology = ctx.get[draco.DomainOntology]("$o")
      val supplied: Seq[(draco.TypeDefinition, draco.RuleType)] = ctx.getRuntime().get("problemRules")
      lazy val owned: draco.TypeName => Boolean = name => Request.definitionOf(o, name).fold(false, td => td.ruleAspect.fold(false, aspect => true))
      lazy val names: Seq[draco.TypeName] = supplied.map(r => r._1.typeName)
      lazy val unowned: Seq[draco.TypeName] = (if (supplied.nonEmpty && Accepted(o).bridged) draco.drake.Present[Unit](()) else draco.drake.Absent[Unit]()).ifThenElse(names.filterNot(name => owned(name)), Seq.empty)
      unowned.foreach(name => ctx.insert(draco.Problem(name, "supplied Problem rule is not a rule the ontology holds")))
  }

  private lazy val pattern: Knowledge => Unit = (knowledge: Knowledge) => {
    knowledge
    .builder()
    .newRule ("draco.dreams.editor.ProblemRuleUnowned")
    .forEach (
      "$o", classOf[draco.DomainOntology]
    )

    .execute (action(_))
    .build()
  }

  lazy val ruleType: RuleType = Rule[ProblemRuleUnowned] (
    _pattern = pattern,
    _action = action
  )
}
