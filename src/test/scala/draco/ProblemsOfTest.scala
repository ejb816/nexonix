package draco

import draco.scalatarget.DefinitionTrees._
import draco.scalatarget.HostBindings

import io.circe.Json
import org.scalatest.funsuite.AnyFunSuite

/** The judgment of a whole ontology is a DEFINITION (Dev, 2026-12-10): `draco.ProblemsOf.problems(ontology)`
 *  registers the six core rules — Completeness, SelfDeclaration, DerivationResolvable, Uniqueness,
 *  FactDisjointness, CollectProblems — in a knowledge of its own, fires them in a fresh session over the
 *  ontology's domains, every definition and the ontology itself, and returns the Problems; none is
 *  acceptance. Until then only the dreams Editor's actor made this judgment, so a project holding DRACO as
 *  a binary dependency wrote the session by hand (the consumer rehearsal of 2026-12-09). The Scala is the
 *  generator's output from the trio; its one mutable collection is the declared name `empty`, so the
 *  definition spells no `scala.` name.
 */
class ProblemsOfTest extends AnyFunSuite {

  private val pkg = Seq("example", "judged")
  private def name(n: String, p: Seq[String] = pkg): TypeName = TypeName(n, _namePackage = p)

  private def plain(n: String, domain: TypeName, parent: Option[TypeName] = None): TypeDefinition = TypeDefinition(
    name(n, domain.namePackage),
    _dracoAspect = DracoAspect(
      _derivation = parent.toSeq.map(p => TypeName.write(p)),
      _elements = Seq(Fixed("v", Json.fromString("Int")))),
    _domainAspect = DomainAspect(domain))

  private def rule(n: String, domain: TypeName, factType: String): TypeDefinition = TypeDefinition(
    name(n, domain.namePackage),
    _domainAspect = DomainAspect(domain),
    _ruleAspect = draco.drake.Present(RuleAspect(
      _pattern = Pattern(_variables = Seq(Variable("x", Json.fromString(factType)))))))

  private def domain(domainName: TypeName, listed: Seq[String], members: Seq[TypeDefinition]): DomainType = Domain[Any](
    TypeDefinition(domainName, _domainAspect = DomainAspect(domainName, listed)), members)

  private def messages(ontology: DomainOntology): Seq[String] = ProblemsOf.problems(ontology).map(_.message)

  test("the trio: one global method over an ontology, no element, no factory, no scala name in the surface") {
    val td = ProblemsOf.typeDefinition
    assert(td.dracoAspect.elements.isEmpty && td.dracoAspect.globalElements.map(_.name) == Seq("problems"))
    assert(Draco.elementTypeNames.contains("ProblemsOf"))
    val surface = Drake.emit(td)
    assert(surface.contains("fix found [Problem]+ empty()") && !surface.contains("scala."), surface)
  }

  test("DRACO's own eighteen domains, loaded in two stages, are judged without a Problem, and twice alike") {
    val canonical = DomainBuilder.load(DomainBuilder.canonical, HostBindings.vocabulary)
    assert(canonical.domainDictionary.domains.size == 18)
    val first = messages(canonical)
    assert(first.isEmpty, s"expected no Problems; got:\n  - ${first.mkString("\n  - ")}")
    assert(messages(canonical).isEmpty, "a second judgment builds its own knowledge and session")
  }

  test("a clean domain is accepted; an unauthored member and a parent nothing defines are each reported by name") {
    val judged = name("Judged")
    val clean = domain(judged, Seq("A", "B"), Seq(plain("A", judged), plain("B", judged, Some(name("A")))))
    assert(messages(DomainOntology(Seq(clean))).isEmpty)
    val unauthored = domain(judged, Seq("A", "Missing"), Seq(plain("A", judged)))
    assert(messages(DomainOntology(Seq(unauthored))) == Seq("member Missing is declared but unauthored (no JSON on disk)"))
    val dangling = domain(judged, Seq("A"), Seq(plain("A", judged, Some(name("Nowhere")))))
    assert(messages(DomainOntology(Seq(dangling))) == Seq("member A derives from a type the ontology does not define"))
  }

  test("a member two domains own, and two rules declaring a type and its parent, are each reported") {
    val judged = name("Judged")
    val other = name("Other")
    val a = plain("A", judged)
    val twice = DomainOntology(Seq(domain(judged, Seq("A"), Seq(a)), domain(other, Seq("A"), Seq(a))))
    val owned = messages(twice)
    assert(owned.nonEmpty && owned.forall(_ == "name example.judged.A is owned by more than one domain"), owned)
    val related = domain(judged, Seq("A", "C", "RuleA", "RuleC"),
      Seq(a, plain("C", judged, Some(name("A"))), rule("RuleA", judged, "A"), rule("RuleC", judged, "example.judged.C")))
    val disjoint = ProblemsOf.problems(DomainOntology(Seq(related)))
    assert(disjoint.size == 1 && disjoint.head.subject == judged, disjoint.map(_.message))
    assert(disjoint.head.message.contains("example.judged.C derives example.judged.A"), disjoint.head.message)
  }

  test("a domain that does not self-declare is reported, and the judgment leaves the ontology as it was") {
    val judged = name("Judged")
    val elsewhere = name("Elsewhere")
    val wrong = Domain[Any](TypeDefinition(judged, _domainAspect = DomainAspect(elsewhere, Seq.empty[String])), Seq.empty[TypeDefinition])
    val ontology = DomainOntology(Seq(wrong))
    val before = ontology.domainDictionary.domains.map(_.typeDefinition.typeName.namePath).toSeq
    assert(messages(ontology) == Seq("domain Judged does not self-declare: domainAspect.typeName is Elsewhere"))
    assert(ontology.domainDictionary.domains.map(_.typeDefinition.typeName.namePath).toSeq == before)
  }
}
