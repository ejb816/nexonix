package draco.dreams

import draco._
import io.circe.syntax._
import org.scalatest.funsuite.AnyFunSuite

/** How a command is APPLIED to the held ontology (Dev, 2026-12-19): each command's `proposal(held)` is the ontology
  * the command asks for. A `create` writes the type in its INITIAL FORM — `type X` and its domain line, Source's
  * shape, complete from the first command — onto the domain its package names, putting the name on that domain's
  * `types` list (the inverse of delete); the first create in a package IS the domain, self-declaring. An `update`
  * applies drake SECTIONS to the held definition through `Drake.update`, each section replacing its slot. A
  * `delete` takes the name off the domain's `types` list and dictionary, or excludes a domain. A `read` proposes
  * what is held. The Problem rules then judge the proposal: consistently ordered updates keep every definition
  * complete, and an inconsistent order is what they report. Nothing wires this to the Editor yet. */
class ProposalTest extends AnyFunSuite {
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

  test("create: the first name in a package is a self-declaring domain in its initial form; the next is a member listed by it") {
    val withDomain = Create(weather).proposal(held)
    val domain = domainOf(withDomain, weather)
    assert(domain.typeDefinition.domainAspect.typeName == weather, "self-declaring")
    assert(domain.typeDefinition.domainAspect.elementTypeNames.isEmpty && domain.typeDictionary.size == 0)
    assert(!TypeDefinition.isStub(domain.typeDefinition), "the initial form is complete, as draco.Source is")
    assert(Drake.emit(domain.typeDefinition) == "type Weather\ndomain acme weather Weather\n")
    assert(held.domainDictionary.domains.size == 2 && withDomain.domainDictionary.domains.size == 3, "the held ontology is untouched; the proposal has one more domain")

    val withMember = Create(celsius).proposal(withDomain)
    assert(domainOf(withMember, weather).typeDefinition.domainAspect.elementTypeNames == Seq("Celsius"), "the domain's types list gains the name")
    val member = memberOf(withMember, celsius)
    assert(member.typeName == celsius && member.domainAspect.typeName == weather && !TypeDefinition.isStub(member))
    assert(Drake.emit(member) == "type Celsius\ndomain acme weather Weather\n", "Source's shape")
    assert(ProblemsOf.problems(withMember).isEmpty, "domain first, then its member: every definition complete, the five core rules quiet")
    assert(Create(celsius).proposal(withMember) != withMember, "a second create of the same name is the command rules' business, not the proposal's")
  }

  test("update: sections applied to a held member or a held domain, the rest of the ontology untouched") {
    val base = Create(celsius).proposal(Create(weather).proposal(held))
    val updated = Update(celsius, Seq("elements\n  fix degrees Double", "factory\n  parameters\n    par degrees Double")).proposal(base)
    val member = memberOf(updated, celsius)
    assert(member.dracoAspect.elements.map(_.name) == Seq("degrees") && member.dracoAspect.factory.parameters.map(_.name) == Seq("degrees"))
    assert(member.domainAspect.typeName == weather, "the domain line is kept")
    assert(domainOf(updated, weather).typeDefinition == domainOf(base, weather).typeDefinition, "the domain's own definition is untouched")
    assert(ProblemsOf.problems(updated).isEmpty)

    val listed = Update(weather, Seq("domain acme weather Weather\n  types [ Celsius Kelvin ]")).proposal(updated)
    assert(domainOf(listed, weather).typeDefinition.domainAspect.elementTypeNames == Seq("Celsius", "Kelvin"))
    assert(ProblemsOf.problems(listed).map(_.subject.name) == Seq("Kelvin"), "listed before created: Completeness names the order")
    val consistent = Create(kelvin).proposal(listed)
    assert(ProblemsOf.problems(consistent).isEmpty, "created: complete again")
    assert(Update(TypeName("Nowhere", Seq("no", "such")), Seq("elements")).proposal(base) == base, "an unknown name proposes what is held; UpdateUnknown is the judgment")
  }

  test("delete: a member leaves its domain's types list and dictionary; a domain's own name excludes the domain; read proposes what is held") {
    val base = Create(kelvin).proposal(Create(celsius).proposal(Create(weather).proposal(held)))
    val without = Delete(celsius).proposal(base)
    assert(domainOf(without, weather).typeDefinition.domainAspect.elementTypeNames == Seq("Kelvin"))
    assert(domainOf(without, weather).typeDictionary.elementTypes.map(_.typeName.name) == Seq("Kelvin"))
    assert(ProblemsOf.problems(without).isEmpty)
    val gone = Delete(weather).proposal(base)
    assert(gone.domainDictionary.domains.size == 2 && !gone.holds(weather) && gone.domainDictionary.domains.map(_.typeDefinition.typeName).toSet == held.domainDictionary.domains.map(_.typeDefinition.typeName).toSet)
    assert(Delete(TypeName("Nowhere", Seq("no", "such"))).proposal(base) == base)
    assert(Read(celsius).proposal(base) eq base, "a read changes nothing")
    val proposals: Seq[Command] = Seq(Create(kelvin), Read(kelvin), Update(kelvin, Seq.empty), Delete(kelvin))
    assert(proposals.map(_.proposal(base).domainDictionary.domains.size) == Seq(3, 3, 3, 3), "every command proposes through the one head")
  }
}
