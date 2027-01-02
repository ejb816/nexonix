package draco.drakerepl

import draco._
import io.circe.syntax._
import org.scalatest.funsuite.AnyFunSuite

import java.nio.charset.StandardCharsets.UTF_8
import java.nio.file.{Files, Paths}

/** The drake read-eval-print loop's domain anchor (Dev, 2026-12-31): a self-declaring domain staged in
  * mods, deriving the existing `draco.REPL(L)` applied to the drake language. It was empty until
  * 2027-01-01, when `Draft`, the loop's first fact, became its first member (DraftTest). The main-corpus
  * gates do not discover draco definitions in src/mods; the mods walks of DrakeGenTest and DrakeParseTest
  * pin its surface, and this suite pins the rest. */
class DrakeREPLTest extends AnyFunSuite {
  private val resource = Paths.get("src/mods/resources/draco/drakerepl/DrakeREPL")
  private def read(suffix: String): String =
    new String(Files.readAllBytes(Paths.get(resource.toString + suffix)), UTF_8)
  private def definition: TypeDefinition =
    io.circe.parser.parse(read(".json")).flatMap(_.as[TypeDefinition])
      .fold(error => fail(error.toString), td => td)

  private val anchorName = TypeName("DrakeREPL", Seq("draco", "drakerepl"))

  test("DrakeREPL Drake and JSON are canonical mutual projections") {
    val source = read(".drake")
    val parsed = Drake.parse(source)
    assert(parsed.asJson == definition.asJson)
    assert(Drake.emit(definition) == source)
    assert(Drake.emit(parsed) == source)
    assert(source == "type DrakeREPL from draco REPL(draco.drake.Drake)\ndomain draco drakerepl DrakeREPL\n  types [\n    Draft\n  ]\n")
  }

  test("DrakeREPL Scala is generated from its staged definition, scoped and unscoped alike") {
    val scalaPath = Paths.get("src/mods/scala/draco/drakerepl/DrakeREPL.scala")
    val committed = new String(Files.readAllBytes(scalaPath), UTF_8)
    assert(DracoGenerator.generate(definition, CanonicalScope.scope) == committed)
    assert(DracoGenerator.generate(definition) == committed)
    assert(committed.contains("trait DrakeREPL extends REPL[draco.drake.Drake]"))
  }

  test("the compiled companion loads the self-declaring domain: REPL applied to the drake language, one member, no role") {
    val td = DrakeREPL.typeDefinition
    assert(td.typeName == anchorName)
    assert(td.domainAspect.typeName == anchorName)
    assert(DrakeREPL.domainType.typeDefinition.typeName == anchorName)
    assert(DrakeREPL.elementTypeNames == Seq("Draft"))
    assert(DrakeREPL.domainType.typeDictionary.size == 1)
    assert(!TypeDefinition.isStub(td))
    assert(td.actorAspect.fold(true, _ => false))
    assert(td.ruleAspect.fold(true, _ => false))
    assert(CodecAspect.isEmpty(td.codecAspect))
    // The one named parent is the type Draco already lists; the language is its actual argument, not an edge.
    val parents = DracoAspect.parents(definition.dracoAspect)
    assert(parents.map(_.namePath) == Seq("draco.REPL"))
    assert(parents.head.typeParameters.map(p => TypeForm.text(p.json)) == Seq("draco.drake.Drake"))
    assert(TypeLoader.loadType(TypeName("Drake", Seq("draco", "drake"))).domainAspect.typeName.namePath == "draco.drake.Drake")
    assert(TypeLoader.loadType(TypeName("REPL", Seq("draco"))).dracoAspect.typeParameters.map(_.name) == Seq("L"))
  }

  test("the anchor is staged: Draco does not list it and it is not a canonical domain") {
    assert(!Draco.elementTypeNames.contains("DrakeREPL"))
    assert(Draco.elementTypeNames.contains("REPL"))
    assert(!DomainBuilder.canonical.contains(anchorName))
    assert(DomainBuilder.canonical.size == 18)
  }

  test("composed with the canonical domains the anchor validates, depends on Draco alone, and the whole ontology is judged quiet") {
    val anchor = DomainBuilder.define("DrakeREPL", Seq("draco", "drakerepl"))
    assert(DomainBuilder.validate(anchor).isEmpty)
    val canonical = DomainBuilder.load(DomainBuilder.canonical, draco.scalatarget.HostBindings.vocabulary)
    assert(!canonical.defines(anchorName))
    val ontology = canonical.including(anchor)
    assert(ontology.defines(anchorName))
    assert(ontology.holds(anchorName))
    assert(ontology.domainDictionary.domains.size == 19)
    assert(canonical.domainDictionary.domains.size == 18, "the ontology it was composed from is untouched")
    assert(ontology.dependencies(anchor).map(_.typeDefinition.typeName.namePath) == Seq("draco.Draco"))
    assert(ProblemsOf.problems(ontology).isEmpty)
    // Without Draco its one parent is unresolved, and the judgment says so by name.
    val alone = ProblemsOf.problems(DomainBuilder.ontology(anchor))
    assert(alone.exists(p => p.subject.namePath == "draco.drakerepl.DrakeREPL"), alone.map(_.message).mkString("; "))
  }

  test("DomainBuilder generates the real DrakeREPL domain without a stub fallback") {
    val generated = DomainBuilder.generate("DrakeREPL", Seq("draco", "drakerepl"))
    assert(generated.keySet == Set(anchorName, TypeName("Draft", Seq("draco", "drakerepl"))))
    assert(generated(anchorName) == DracoGenerator.generate(definition, CanonicalScope.scope))
    assert(!generated(anchorName).contains("stub skeleton"))
  }
}
