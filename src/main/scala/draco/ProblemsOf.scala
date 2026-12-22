package draco

import org.evrete.api.Knowledge
import org.evrete.api.StatefulSession
import scala.collection.mutable

trait ProblemsOf extends DracoType

object ProblemsOf extends App with DracoType {
  override lazy val typeDefinition: TypeDefinition = TypeLoader.loadType(TypeName ("ProblemsOf", _namePackage = Seq ("draco")))
  lazy val dracoType: Type[ProblemsOf] = Type[ProblemsOf] (typeDefinition)
  lazy val domainType: Domain[Draco] = Domain[Draco] (typeDefinition)

  def problems(_ontology: => DomainOntology): Seq[Problem] = {
    lazy val ontology: DomainOntology = _ontology
    lazy val rules: Knowledge = Rule.knowledgeService.newKnowledge("ProblemsOf")
    Completeness.ruleType.pattern(rules)
    SelfDeclaration.ruleType.pattern(rules)
    DerivationResolvable.ruleType.pattern(rules)
    Uniqueness.ruleType.pattern(rules)
    FactDisjointness.ruleType.pattern(rules)
    CollectProblems.ruleType.pattern(rules)
    lazy val definitions: Seq[TypeDefinition] = ontology.domainDictionary.domains.flatMap(domain => domain.typeDictionary.elementTypes.prepended(domain.typeDefinition))
    lazy val found: mutable.Buffer[Problem] = scala.collection.mutable.ArrayBuffer()
    lazy val session: StatefulSession = rules.newStatefulSession(org.evrete.api.ActivationMode.CONTINUOUS)
    session.set("problems", found)
    session.insert(ontology.domainDictionary.domains: _*)
    session.insert(definitions.toSeq: _*)
    session.insert(Seq(ontology): _*)
    session.fire()
    session.close()
    found.toSeq
  }
}
