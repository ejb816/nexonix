package draco.dreams.user

import draco._
import io.circe.syntax._
import org.scalatest.funsuite.AnyFunSuite

/** The APPLICATION globals on `Request` (moved from the scaffolding `Command` on 2026-12-24, beca13b), which every request's
  * `proposal(held)` reads: `creating` writes a type in its INITIAL FORM — `type X` and its domain line, Source's shape,
  * complete from the first declaration — onto the domain its package names, putting the name on that domain's `types`
  * list; the first name in a package IS the domain, self-declaring. `updating` applies drake SECTIONS to the held
  * definition through `Drake.update`, each section replacing its slot. `deleting` takes the name off the domain's `types`
  * list and dictionary, or excludes a domain. The Problem rules then judge the proposal: consistently ordered updates keep
  * every definition complete, and an inconsistent order is what they report. `Latent` reads the held ontology through
  * these (LatentTest); this suite pins the globals themselves. Restated on 2026-12-25 from ProposalTest, which exercised
  * them through the Dreams-package commands retired that day. */
class RequestTest extends AnyFunSuite {
  private val held: DomainOntology =
    DomainBuilder.ontology(DomainBuilder.define("Draco", Seq("draco")), DomainBuilder.define("Base", Seq("draco", "base")))
  private val weather  = TypeName("Weather", Seq("acme", "weather"))
  private val celsius  = TypeName("Celsius", Seq("acme", "weather"))
  private val kelvin   = TypeName("Kelvin", Seq("acme", "weather"))
  private def domainOf(ontology: DomainOntology, name: TypeName): DomainType =
    ontology.domainDictionary.domains.find(_.typeDefinition.typeName.namePath == name.namePath).getOrElse(fail(s"no domain ${name.namePath}"))
  private def memberOf(ontology: DomainOntology, name: TypeName): TypeDefinition =
    domainOf(ontology, TypeName(name.namePackage.last.capitalize, name.namePackage)).typeDictionary.elementTypes
      .find(_.typeName.name == name.name).getOrElse(fail(s"no member ${name.namePath}"))

  test("Drake.update applies sections to a held definition: a slot named is replaced, one not named is kept, the header is a section too") {
    val source = Drake.parse("type Source\ndomain draco Draco\n")
    val withElements = Drake.update(source, Seq("elements\n  fix degrees Double\n  fix scale Text"))
    assert(withElements.dracoAspect.elements.map(_.name) == Seq("degrees", "scale"))
    assert(withElements.domainAspect.typeName == source.domainAspect.typeName, "the domain line is kept")
    val replaced = Drake.update(withElements, Seq("elements\n  fix kelvin Double"))
    assert(replaced.dracoAspect.elements.map(_.name) == Seq("kelvin"), "a second elements section replaces the first")
    val cleared = Drake.update(replaced, Seq("elements"))
    assert(cleared.dracoAspect.elements.isEmpty, "a bare keyword, an empty section, clears the slot")
    val derived = Drake.update(withElements, Seq("type Source from draco Primal(Double)"))
    assert(DracoAspect.parents(derived.dracoAspect).map(_.name) == Seq("Primal") && derived.dracoAspect.elements.size == 2,
      "the header fragment replaces the derivation and keeps the elements")
    val several = Drake.update(source, Seq("elements\n  fix degrees Double", "factory\n  parameters\n    par degrees Double"))
    assert(several.dracoAspect.factory.parameters.map(_.name) == Seq("degrees"), "sections apply in order")
    assert(Drake.parse(Drake.emit(several)).asJson == several.asJson, "the result is a definition like any other: it round-trips")
    assert(intercept[IllegalArgumentException](Drake.update(source, Seq("type Target"))).getMessage.contains("the held definition is Source"))
    assert(intercept[IllegalArgumentException](Drake.update(source, Seq("   "))).getMessage.contains("an empty section"))
    assert(Drake.refusals(source, Seq("elements\n  fix degrees Double", "factory\n  parameters\n    par degrees Double")).isEmpty, "refusals: the parser's failure form as data, empty when every section applies")
    assert(Drake.refusals(source, Seq("nonsense here", "type Target", "elements\n  fix degrees Double")) == Seq("Drake.parse: unexpected section 'nonsense' in Source", "Drake.update: a section names Target, the held definition is Source"))
  }

  test("creating: the first name in a package is a self-declaring domain in its initial form; the next is a member listed by it") {
    val withDomain = Request.creating(held, weather)
    val domain = domainOf(withDomain, weather)
    assert(domain.typeDefinition.domainAspect.typeName == weather, "self-declaring")
    assert(domain.typeDefinition.domainAspect.elementTypeNames.isEmpty && domain.typeDictionary.size == 0)
    assert(!TypeDefinition.isStub(domain.typeDefinition), "the initial form is complete, as draco.Source is")
    assert(Drake.emit(domain.typeDefinition) == "type Weather\ndomain acme weather Weather\n")
    assert(held.domainDictionary.domains.size == 2 && withDomain.domainDictionary.domains.size == 3, "the held ontology is untouched; the proposal has one more domain")

    val withMember = Request.creating(withDomain, celsius)
    assert(domainOf(withMember, weather).typeDefinition.domainAspect.elementTypeNames == Seq("Celsius"), "the domain's types list gains the name")
    val member = memberOf(withMember, celsius)
    assert(member.typeName == celsius && member.domainAspect.typeName == weather && !TypeDefinition.isStub(member))
    assert(Drake.emit(member) == "type Celsius\ndomain acme weather Weather\n", "Source's shape")
    assert(ProblemsOf.problems(withMember).isEmpty, "domain first, then its member: every definition complete, the five core rules quiet")
    assert(Request.creating(withMember, celsius) != withMember, "a second creating of a held name re-includes the domain; a held name alone is a read in the Latent reading, which never calls this")
  }

  test("updating: sections applied to a held member or a held domain, the rest of the ontology untouched") {
    val base = Request.creating(Request.creating(held, weather), celsius)
    val updated = Request.updating(base, celsius, Seq("elements\n  fix degrees Double", "factory\n  parameters\n    par degrees Double"))
    val member = memberOf(updated, celsius)
    assert(member.dracoAspect.elements.map(_.name) == Seq("degrees") && member.dracoAspect.factory.parameters.map(_.name) == Seq("degrees"))
    assert(member.domainAspect.typeName == weather, "the domain line is kept")
    assert(domainOf(updated, weather).typeDefinition == domainOf(base, weather).typeDefinition, "the domain's own definition is untouched")
    assert(ProblemsOf.problems(updated).isEmpty)

    val listed = Request.updating(updated, weather, Seq("domain acme weather Weather\n  types [ Celsius Kelvin ]"))
    assert(domainOf(listed, weather).typeDefinition.domainAspect.elementTypeNames == Seq("Celsius", "Kelvin"))
    assert(ProblemsOf.problems(listed).map(_.subject.name) == Seq("Kelvin"), "listed before created: Completeness names the order")
    val consistent = Request.creating(listed, kelvin)
    assert(ProblemsOf.problems(consistent).isEmpty, "created: complete again")
    assert(Request.updating(base, TypeName("Nowhere", Seq("no", "such")), Seq("elements")) == base, "an unknown name proposes what is held")
  }

  test("deleting: a member leaves its domain's types list and dictionary; a domain's own name excludes the domain; a held name alone proposes what is held") {
    val base = Request.creating(Request.creating(Request.creating(held, weather), celsius), kelvin)
    val without = Request.deleting(base, celsius)
    assert(domainOf(without, weather).typeDefinition.domainAspect.elementTypeNames == Seq("Kelvin"))
    assert(domainOf(without, weather).typeDictionary.elementTypes.map(_.typeName.name) == Seq("Kelvin"))
    assert(ProblemsOf.problems(without).isEmpty)
    val gone = Request.deleting(base, weather)
    assert(gone.domainDictionary.domains.size == 2 && !gone.holds(weather) && gone.domainDictionary.domains.map(_.typeDefinition.typeName).toSet == held.domainDictionary.domains.map(_.typeDefinition.typeName).toSet)
    assert(Request.deleting(base, TypeName("Nowhere", Seq("no", "such"))) == base)
    assert(Latent(celsius).proposal(base) eq base, "a Latent of a held name alone is a read: it proposes what is held")
    assert(Request.definitionOf(base, celsius).fold(false, _.typeName == celsius) && Request.definitionOf(base, weather).fold(false, _.typeName == weather),
      "definitionOf: a member through its package's domain, a domain by its own name")
    assert(Request.definitionOf(base, TypeName("Nowhere", Seq("no", "such"))).fold(true, _ => false), "an unknown name is absent")
  }
}
