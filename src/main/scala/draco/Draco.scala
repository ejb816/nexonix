package draco

import org.evrete.api.StatefulSession
import scala.collection.mutable
import org.apache.pekko.actor.typed.{Behavior, Signal, TypedActorContext}
import org.apache.pekko.actor.typed.scaladsl.Behaviors
import org.evrete.api.Knowledge

trait Draco extends DracoType

object Draco extends App with DracoType {
  override lazy val typeDefinition: TypeDefinition = TypeLoader.loadType(TypeName ("Draco", _namePackage = Seq ("draco")))
  lazy val dracoType: Type[Draco] = Type[Draco] (typeDefinition)

  lazy val elementTypeNames: Seq[String] = Seq ("Action", "Actor", "ActorAspect", "ActorType", "Aspects", "Assembly", "Binding", "BodyElement", "CLI", "Case", "CodecAspect", "CollectProblems", "Completeness", "Condition", "ContentSink", "Derivation", "DerivationResolvable", "Dictionary", "Domain", "DomainAspect", "DomainDictionary", "DomainOntology", "DomainTransform", "DomainType", "DracoAspect", "DracoType", "Dynamic", "FactDisjointness", "Factory", "Fixed", "FormalsRefusalOf", "Generator", "Holon", "Local", "Main", "Monadic", "Mutable", "Parameter", "Pattern", "Primal", "Problem", "ProblemsOf", "REPL", "Rule", "RuleAspect", "RuleType", "SelfDeclaration", "Source", "SourceContent", "Target", "Test", "Type", "TypeDefinition", "TypeDictionary", "TypeElement", "TypeLoader", "TypeParameter", "TypeName", "TypeTransform", "Uniqueness", "Variable")

  lazy val domainType: Domain[Draco] = Domain[Draco] (typeDefinition)

  private lazy val knowledge: Knowledge = {
    val k = Rule.knowledgeService.newKnowledge("Draco")
    CollectProblems.ruleType.pattern(k)
    Completeness.ruleType.pattern(k)
    DerivationResolvable.ruleType.pattern(k)
    FactDisjointness.ruleType.pattern(k)
    SelfDeclaration.ruleType.pattern(k)
    Uniqueness.ruleType.pattern(k)
    k
  }

  def actorType(_problems: => mutable.Buffer[Problem]): ActorType = new Actor[DracoType] {
    override lazy val typeDefinition: TypeDefinition = Draco.typeDefinition
    lazy val problems: mutable.Buffer[Problem] = _problems

    lazy val session: StatefulSession = knowledge.newStatefulSession(org.evrete.api.ActivationMode.CONTINUOUS)
    session.set("problems", problems)

    override def receive(ctx: TypedActorContext[DracoType], msg: DracoType): Behavior[DracoType] = {
      session.insert(Seq(msg): _*)
      session.fire()
      Behaviors.same[DracoType]
    }

    override def receiveSignal(ctx: TypedActorContext[DracoType], signal: Signal): Behavior[DracoType] = {
      signal match {
        case org.apache.pekko.actor.typed.PostStop =>
          session.close()
          Behaviors.same[DracoType]
        case _ => Behaviors.same[DracoType]
      }
    }
  }
}
