# Changelog

All notable changes to the Nexonix/Draco project will be documented in this file.

## How this file is maintained

**A CHANGELOG entry is written at the same moment as the commit's `draco-git-record/`
file, in the same commit.** The record already has to be written before every commit, so
this extends a step that reliably happens rather than adding a discipline that has to be
remembered — which is why this file fell two and a half months behind between alpha.5 and
the block below.

- The **record** holds the reasoning: why, what was measured, what was rejected.
- The **CHANGELOG** holds the fact, in one or two sentences, at the level someone outside
  the tree would care about — a type, field, command, behaviour, or gate that changed.
- A purely internal refactor may warrant one line or none. Anything observable warrants one.
- At release, `[Unreleased]` becomes a version block and a new empty one opens.

## [Unreleased]

- `draco.drakerepl.Draft`: the drake read-eval-print loop's first member and first fact, the drake text the acting user has had
  read so far, as typed (`fix text Text`, empty by default), one definition per draft; no reading is carried. `DrakeREPL` lists
  it. A member of this staged domain needs the domain declared in the scope that reads it; the canonical scope alone does not know
  `draco.drakerepl.DrakeREPL`.
- `draco.drakerepl.DrakeREPL`: the domain anchor of a drake read-eval-print loop, an empty self-declaring domain staged under
  `src/mods` that derives the existing `draco.REPL(L)` applied to the drake language (`type DrakeREPL from draco
  REPL(draco.drake.Drake)`). No members, rules or actor yet; Draco does not list it and it is not a canonical domain. GitHub #11 is
  resumed for the drake parser.
- `draco.dreams.user.Changes`: built from two ontologies, it gives `written`, the definitions the later one holds that the earlier
  does not or holds with a different drake surface, and `dereferenced`, the members the earlier one holds that the later no longer
  defines. It is the judgment the User actor's persistence will act on, as data; it names no file and nothing reads it yet. `User`
  lists six members. One mods definition more; 1379 tests / 102 suites.
- Journal chapters 181–182: the bridge and the ownership of the supplied Problem rules, from the session's original record with a
  hashed extract and audit; the documentation markers advance to chapter 182. Two derived counts of the messages Initialization's
  client sends (183, 184) are corrected to the counted 175 and 176.
- Ownership of the supplied Problem rules: the Editor's new rule `draco.dreams.editor.ProblemRuleUnowned` denies a message whose
  resulting ontology holds a bridge while a supplied pair's definition is not held in it as a rule, by name and package. A target
  declares its rules first and its bridge last, and a supplied rule cannot be dereferenced after the bridge. Existing callers are
  unchanged. One mods definition more; 1368 tests / 101 suites.
- The bridge: `draco.dreams.user.Bridge` is an abstract mark, and the Editor's factory takes a target ontology's own Problem rules as
  definition-and-executable pairs (`problemRules`, none by default). A target is judged by draco's rules until its accepted ontology
  holds a definition deriving the mark; from the next message on the supplied rules judge instead. A held bridge with no pairs
  supplied does not switch, and the pairs are not yet matched against the ontology. Existing callers are unchanged. One mods
  definition more; 1361 tests / 101 suites.
- Journal chapters 179–180: Initialization over flat definitions and the retirement of the explicit dreams verbs, from the session's
  original record with a hashed extract and audit; the documentation markers advance to chapter 180.
- The explicit dreams verbs are retired: `draco.dreams.user.Create`, `Read`, `Update` and `Delete` and the Editor's intent rules
  `CreateHeld`, `ReadUnheld`, `UpdateUnheld` and `DeleteUnheld` are deleted. A request is a `Latent` or a `Generate`; the Editor
  registers eight rules and lists six members, `User` lists `Generate`, `Latent`, `Request` and `Response`. A held name sent alone
  reads; a name not held sent alone comes into being, where it was a Problem; a declaration sent again is no Problem; a member leaves
  when its domain's skeleton no longer lists it; no request removes a domain. Eight mods definitions fewer; 1354 tests / 101 suites.
- `draco.dreams.Initialization` takes the canonical definitions as one flat list, `definitions [TypeDefinition]`, in place of a user
  `Create` per domain, and reads the grouping from the definitions themselves: `domains` are the supplied definitions that
  self-declare, `members(domain)` the supplied definitions whose domain pointer names it; a definition whose domain is not supplied
  is not sent. What it sends is unchanged, the same 182 `Latent`s in the same order, and its codec carries `definitions`. The user
  verbs, the Held/Unheld rules and the Editor are unchanged. InitializationTest +1; 1394 tests / 101 suites.
- Journal chapters 173–178: the handoff of December 23 and the Editor's rewiring on the `Latent` reading in five gated increments
  (beca13b, cf1fb73, 04b0c1e, ceab043, ce83a34, with 83696c4), from three original session records with a hashed extract and audit;
  the documentation markers advance to chapter 178. One operating rule added to DRACO.md: a new file is staged before a path-scoped
  commit. Documentation only.
- The six example actor tests (the Terrestrial, Marine and Ethereal chains, the Aerial and World assemblies, the Aerial actor) wait
  until what they assert has happened, or a ten-second deadline, instead of sleeping a fixed 200 or 300 ms: `domains.BoundedWait` in
  the test tree, the two aerial tests counting what their Consumer has processed since its sink fills only on stop. Test support only;
  1393 tests / 101 suites.
- `draco.dreams.Initialization` sends `Latent`s: for each canonical domain, in the computed order, first the SKELETON (the domain's
  name with its members' names, every name coming into being in its initial form) and then one `Latent` per definition, the domain's
  own included, whose one section is the definition's whole drake surface (`draco.Drake.emit`), so the Editor reads draco's own
  definitions as an acting user would write them — 182 messages over the eighteen domains where it sent 18 `Create`s; `run` takes a
  `Latent` consumer and `complete` counts the messages. A definition the Editor holds from a `Latent` is the parsed form, not rooted.
  The Editor, the explicit user verbs and the Held/Unheld rules are unchanged. InitializationTest +1; 1393 tests / 101 suites.
- The Dreams-package scaffolding of December 19 is retired: `draco.dreams.Command` and its `Create`, `Read`, `Update` and `Delete`,
  `Answer`, `Accepted` and `Denied`, `Held`, and the five rules `CreateTaken`, `ReadUnknown`, `UpdateUnknown`, `DeleteUnknown` and
  `UpdateMalformed` — fourteen definitions nothing in the live path read, every capability of theirs having moved onto `user.Request`,
  the editor's `Accepted` and `editor.LatentMalformed`. `Dreams` lists `Initialization` alone. The spellings the scaffolding forced
  revert to the compact form: `Create` bare and recorded in Initialization and the four Held/Unheld rules, `Accepted` bare in the
  Editor and its rules. ProposalTest is restated as `draco.dreams.user.RequestTest` over the globals themselves; CommandTest,
  AnswerTest and CommandRulesTest go with their vocabulary. 1392 tests / 101 suites.
- A section the parser refuses is data on a `Latent`: `refusals(accepted)` names each reason against the held or initial form of
  the type (`present(accepted)`), and a Latent carrying one proposes the accepted ontology unchanged, so nothing is read lazily.
  `draco.dreams.editor.LatentMalformed`, the one command rule of the `Latent` reading, joins a `Latent` with the Editor's held
  fact and inserts one Problem per reason; the Editor registers it beside its five and lists it as its tenth member, so a
  malformed Latent is denied with the parser's message and the state is unchanged. The Dreams-package `UpdateMalformed` stays
  as scaffolding until the family retires.
- `draco.dreams.user.Latent` is a concrete request in Dev's meaning: `name TypeName`, `members [TypeName]` and `sections [Text]`
  with a factory defaulting the two lists, deriving `Request` and reading the held ontology by the five accepted cases in its
  `proposal` — a name not held with members is a domain's skeleton in initial forms; a held name with members is the skeleton
  re-declared, an unlisted held member dereferenced; a held name with sections has its slots replaced by the parser; a held name
  alone is a read; a name not held alone is its initial form — every case idempotent, `subject` and `contents` the named definition
  and its members as proposed. The user `Create` and `Update` derive `Request` directly and Initialization types its three dyns by the
  user `Create` it calls them with. `LatentTest` (6) is the 104th suite; a Latent already flows through the Editor as it stands.
- The nine application globals that apply a request to a held ontology (`owner`, `initial`, `listing`, `delisting`, `definitionOf`,
  `refusals`, `creating`, `updating`, `deleting`) move verbatim from the scaffolding head `draco.dreams.Command` onto
  `draco.dreams.user.Request`, the head of the vocabulary Dev restored; `Command` keeps its bodiless `proposal` alone, and the five
  scaffolding sites that read them (the Dreams `Create`, `Update` and `Delete` proposals, `UpdateMalformed`'s condition and action)
  read `Request.creating(…)` and the like with `draco dreams user Request` in their record. No engine, test or behavior change; six
  trios re-parsed and regenerated, every surface byte-identical under `DrakeCLI check`.
- Handoff to a new Claude Code session at Dev's direction, at the start of the Editor's rewiring on the accepted `Latent` reading:
  the handoff checkpoint, the resume prompt and DRACO.md carry the thread's recommended order and its first point (the application
  globals moved from `draco.dreams.Command` onto `draco.dreams.user.Request`), recommended and not accepted; 268664e's hash folded into
  DRACO.md and the handoff. Documentation only.
- Journal chapters 170–172 cover the vocabulary reversal of December 20 (the old user and editor families stand, the Generate path
  preserved, `Latent` kept), the idempotent-`Latent` direction and the `DomainDictionary` increment of December 22 (f3448b6), and the
  decisions of December 22–23 (the `Latent` reading for members accepted; devolution withdrawn for dereference; an explicit domain
  dereference deferred indefinitely), from the session's original record with a hashed extract and retrieval audit; the documentation
  markers advance to chapter 172 and DRACO.md records Dev's gate of 1462 green on f3448b6. Documentation only.
- `draco.DomainDictionary` is a type again: `Dictionary(TypeName, DomainType)`, the domains of an ontology keyed by identity with
  `domains` in the order composed. `DomainOntology` no longer derives the map; it holds `domainDictionary` beside `derivations`,
  as a `DomainType` holds its `typeDictionary`, with every operation's meaning unchanged. Every reader that reached into the
  ontology as a map (four definitions, two engine files, twelve test suites) reads the dictionary. 1462 tests / 103 suites.
- Journal chapters 167–169 cover the five dreams increments of December 19–20 (67a7e15, 6f3f88b, 6f555e9, 5d1938c, 5cd0500) and
  the journal commit before them, from the session's original record with a hashed extract and retrieval audit; the documentation
  markers advance to chapter 169 and DRACO.md records Dev's gate of 1456 green on 5cd0500. Documentation only.
- The fifth Dreams command rule, `UpdateMalformed`: an update whose drake sections the parser refuses against the held
  definition is denied with one Problem per refused section. The parser gains `Drake.refusals(held, sections)`, its refusal as
  data, and `Command` the globals `definitionOf` and `refusals`. Nothing fires it yet; 1456 tests / 103 suites.
- A Dreams command is applied by its own `proposal(held)`: `Command` declares it and `Create`, `Read`, `Update`, `Delete`
  implement it through application globals on `Command` — a create writes the type in its initial form (name and domain line) onto
  the domain its package names, the first name in a package being a self-declaring domain; an update applies drake sections; a
  delete takes the name off its domain's `types` list and dictionary. The parser gains `Drake.update(held, sections)`, the one
  entry point that starts from a held definition. Nothing is wired to the Editor yet. `ProposalTest` (4) is new; 1450 tests /
  103 suites.
- The Dreams command rules: `draco.dreams.Held`, the held ontology as a Dreams fact, and `CreateTaken`, `ReadUnknown`,
  `UpdateUnknown`, `DeleteUnknown`, rule members of `draco.dreams.Dreams` that deny a command whose type the held ontology
  already defines (create) or does not define (the other three); nothing fires them yet. `CommandRulesTest` (12) is new;
  1446 tests / 102 suites.
- The Dreams answer vocabulary: `draco.dreams.Answer`, the abstract head naming the type a command named, and `Accepted`
  (the definition as held) and `Denied` (the Problems) deriving it, in the `draco.dreams.Dreams` domain; nothing is wired to
  them yet. The six editor bodies that named the held-ontology fact `Accepted` bare spell it in full. `AnswerTest` (10) is
  new; 1419 tests / 101 suites.
- The Dreams command vocabulary: `draco.dreams.Command`, the abstract head, and `Create`, `Read`, `Update`, `Delete` in the
  `draco.dreams.Dreams` domain, each naming a type and `Update` carrying drake `sections`; nothing is wired to them yet. The
  five definitions that named the old `draco.dreams.user` family's four verbs bare now spell them in full, since the simple names
  are no longer unique; the Editor still runs on the old family. `CommandTest` (14) is new; 1400 tests / 100 suites.
- Journal chapters 164–166 (documentation only): the first commit on `dev` (dab1d30), the two-answer principle accepted and
  its core carrier withdrawn, and the conceptual refinement of the dreams layout on Dev's words — commands and answers in
  `draco.dreams.Dreams`, `create` a type name and `update` drake sections, Accepted or Denied with Problems, Problem rules owned
  by the target ontology with draco's five until a bridge rule, `delete` hiding the archive files by a dot, the User actor owning
  persistence — from the session's original record with one extract and audit. Nothing authored; the Dreams command vocabulary
  is recommended and deferred.
- Development moves to the `dev` branch (Dev, 2026-12-13): `main` receives only fast-forward merges from `dev`, at a
  release, so from the next release on a clone of `main` builds the released jar and a clone of `dev` the snapshot. README,
  the Scala guide and DRACO.md say so; no build or source change.
- Journal chapters 162–163 (documentation only): the first dreams point and the December 13 handoff, then the receiving
  session's verification of the findings and the `dev` branch decision, from two sessions' original records with one
  extract and audit.
- Handoff to a new session (documentation only): `DEVELOPMENT_HANDOFF.md` and `DEVELOPMENT_RESUME_PROMPT.md` carry
  the state after the release and one open, unaccepted point on dreams — refusal against guidance.
- Journal chapter 161 (documentation only): the release of 0.1.0-beta.1 — the release commit, Dev's gate and tag, the
  workflow run and the published pre-release — and the next snapshot version, from the session's original record with
  an extract and audit.
- The build version on `main` is `0.1.0-beta.2-SNAPSHOT` after the release of 0.1.0-beta.1; the tag `v0.1.0-beta.1`
  builds the release's jar, a clone of `main` builds `draco_2.13-0.1.0-beta.2-SNAPSHOT.jar`.

## [0.1.0-beta.1] - 2026-12-13

The first beta, an experimental pre-release. Notes: `draco-git-record/release-notes-v0.1.0-beta.1.md`. The version
number starts a new line and sorts below `2.0.0-alpha.6`.

- Release 0.1.0-beta.1: the build version loses its `-SNAPSHOT` suffix, so a clone at the tag packages
  `draco_2.13-0.1.0-beta.1.jar`; this block is dated; README and the Scala guide name the release version.
- Journal chapters 159–160 (documentation only): Dev's correction that an AI model uses the same dreams service a
  person would, the decision "beta first", the drake-first guides and the release notes, from the session's original
  record with an extract and audit.
- Release notes for 0.1.0-beta.1 written (`draco-git-record/release-notes-v0.1.0-beta.1.md`; documentation only): the
  release body, ahead of the version change and the tag. No release is cut.
- The three target guides author in drake (documentation only): section 0 of each says a definition is written as
  `X.drake` and parsed to `X.json`, never the reverse; the Scala guide's walkthrough is rewritten drake-first with full
  file paths, as rehearsed with the compiled tools, its command table corrected (`verify` checks a domain's member
  list), and it states that the file-and-CLI route is what the beta offers ahead of the dreams service, which is not
  complete.
- Journal chapters 157–158 (documentation only): the consumer rehearsal of ontology validation, Dev's two messages that
  turned a hand-written operation into the definition `draco.ProblemsOf` and placed the Scala spelling in
  `scalatarget.Symbols`, and the `empty()` re-authoring, from the session's original record with an extract and audit.
- The four remaining `scala.collection.mutable.ArrayBuffer()` values in definitions (dreams `Initialization`, `Editor`
  twice, `TransformBinding`) are authored `empty()`, the declared name; the Scala spelling now sits in
  `scalatarget.Symbols` alone. Three surfaces and their JSON change; the generated Scala is byte-identical.
- `draco.ProblemsOf`: the judgment of a whole ontology as a definition. `ProblemsOf.problems(ontology)` fires the six core
  rules (Completeness, SelfDeclaration, DerivationResolvable, Uniqueness, FactDisjointness, CollectProblems) in a session
  of its own over the ontology's domains, every definition and the ontology, and returns the Problems; none is acceptance.
  Its Scala is generated from the trio. `scalatarget.Symbols` gains a seventh declared name, `empty` (a new, empty `+`
  collection; Scala `scala.collection.mutable.ArrayBuffer()`), so the definition spells no `scala.` name. The Scala guide
  §5 replaces its hand-written session with the one call.
- Consumer rehearsal of ontology validation (documentation only): a stand-in consumer's domains loaded beside Draco's
  from the thin jar and judged by the six core rules — quiet when clean, five planted faults each refused by name. The
  Scala guide §5 carries the steps and the refusals. No source, definition, test or build change.
- Journal chapter 156 (documentation only): the build version and the commit in the packaged jar's manifest, from the
  session's original record with an extract and audit; the clean-tree package run showing `Draco-Commit` equal to HEAD.
- The packaged jar's manifest names the commit it was built from: a line `Draco-Commit:` with the full hash, `-dirty`
  when a tracked file differed, `unknown` when git could not answer. `build.sbt` alone; no source or test change.
- The build version is `0.1.0-beta.1-SNAPSHOT` (was `2.0.0-alpha.6`): a jar built in a clone is named
  `draco_2.13-0.1.0-beta.1-SNAPSHOT.jar`, a build on the way to the `0.1.0-beta.1` release and not that release. No
  source, definition or test change; no release cut.
- Journal chapters 153–155 (documentation only): the build's dependency list trimmed, the older `org.nexonix` sources
  deleted, the release workflow's thin-jar check, Dev's decision that the thin jar is built in a clone, and the
  fresh-clone rehearsal, from the session's original record with an extract and audit.
- The Scala guide gives the steps for building the binary dependency in a fresh clone (`sbt package`), rehearsed from a
  GitHub clone: the jar's contents are identical to the working tree's. Documentation only.
- Corrected: the release workflow no longer attaches the thin jar. The binary dependency is built by `sbt package` in a
  clone of this repository, not supplied by a GitHub release; the workflow still builds it and fails a release whose thin
  jar holds anything outside `draco/` and `META-INF/`. A release carries the assembled jar alone, as before.
- The release workflow builds and attaches the thin jar (`draco_2.13-<version>.jar`, the binary dependency) beside the
  assembled jar, and fails a release whose thin jar holds anything outside `draco/` and `META-INF/`. Until now a release
  carried the assembled jar alone. No release is cut by this change.
- The nine older `org.nexonix` source files under `src/main/scala/org` (a hand-written rete engine and its example, an
  early `format.Value`, empty stubs), which nothing under `draco` used, are deleted, with the one empty test that named a
  type of theirs (`TestRete`); `circe-generic`, imported only by one of them, leaves the build. The suite is 1361 tests /
  98 suites. The packaged jar is unchanged; the assembled jar loses the old classes and `circe-generic`.
- `pekko-actor-testkit-typed` and `circe-optics`, which only tests import, are test-scope dependencies of the build: they
  are no longer part of what the build publishes as its dependencies, nor of the assembled jar.
- The build no longer lists `scala-swing`, `jline` and `evrete-dsl-java`, which no source under main, mods or test
  imports. `scala-compiler` still brings its own `jline` transitively; the packaged jar's classes are unchanged.
- Journal chapters 149–152 cover December 2 and 3: the gate and commit of `DomainBuilder.canonical`, the handoff to a new
  session, the packaged jar reduced to `draco/` alone and the consuming build's dependency list, from two sessions'
  original records, with one extract and audit under `draco-dev-journal/sources/`.
- `GETTING_STARTED_TARGET_SCALA.md` gains "Draco as a binary dependency": the libraries a project holding the thin jar
  declares in its own build, measured — scala-library, scala-reflect, scala-compiler, circe-core, circe-parser,
  evrete-core and pekko-actor-typed, with JeroMQ for `draco.service.zeromq` alone.
- Two empty resource files named `NullSourceContent` (main and test), read by nothing since `SourceContent` became
  definition-backed, are removed. The packaged jar now holds `draco/` and `META-INF` alone.
- The packaged jar (`sbt package`) no longer carries the older `org.nexonix` classes (a hand-written rete engine, an early
  `format.Value`, three `*Main` stubs), which nothing under `draco` uses: its classes are `draco.*` alone. The sources stay
  in the tree and the assembled jar is unchanged.
- The packaged jar (`sbt package`) carries no logging configuration: `logback.xml` is left out, so a project holding
  DRACO as a binary dependency configures its own logging without a competing file on the classpath. A project that
  supplies none gets logback's default (DEBUG and above on the console). The assembled jar is unchanged.
- The packaged jar (`sbt package`) carries `draco.*` only: the example domains under `domains` are compiled and tested
  as before but are no longer in the jar, so a project holding DRACO as a binary dependency owns the `domains` package
  outright. The assembled jar is unchanged.
- DRACO's own domain declarations ship with the framework: `DomainBuilder.canonical` lists the eighteen domains a caller
  of `DomainBuilder.identities` or `load` declares beside its own, so a project holding DRACO as a binary dependency can
  run the two-stage loader (`DomainBuilder.load(DomainBuilder.canonical ++ own, bindings)`). The list existed only in
  test code. No definition, generated file or behavior changes; no test added.
- The Scala target's expression renderer is a definition (GitHub #11): `genscala.ValueSpellingOf`, the second member of
  the GenScala transform domain, spells a value tree for Scala with the minimal parentheses, reading
  `scalatarget.Precedence` and `scalatarget.Symbols` and writing the `bracket` block; the engine's `expression` refuses a
  value outside the tree language through `gendrake.ValueRefusalOf` (its message now prefixed `Drake.expression:`) and
  delegates. No generated file changes. `genscala.ValueSpellingOfTest` adds six tests.
- The Scala target's symbol table is a definition (GitHub #11): `scalatarget.Symbols` carries the six declared names
  (`join`, `presence`, `progression`, `cons`, `add`, `guard`), each with the function from its rendered arguments to
  Scala text, and the engine's expression renderer reads it in place of its private table. No generated file changes.
  `scalatarget.SymbolsTest` adds four tests.
- The Scala target's operator precedence table is a definition (GitHub #11): `scalatarget.Precedence` carries the
  fourteen infix operators with the level Scala gives each, and the engine's expression renderer reads it in place of
  its private table. No generated file changes. `scalatarget.PrecedenceTest` adds four tests.
- The Scala target's type-form renderer is a definition (GitHub #11): `genscala.TypeSpellingOf`, the first member of the
  GenScala transform domain, spells a type form for Scala (`Seq[T]`, `Map[K, V]`, `mutable.Buffer[T]`, `F[A, B]`,
  `A => B`, `Unit`, a leaf as authored but for `draco.drake.Text`), deriving the new `scalatarget.Spelling`; the
  engine's `scalaType` delegates to it. A node that is no type form yields the empty text where the engine raised.
  Every generated file is unchanged. `genscala.TypeSpellingOfTest` adds five tests.
- The Scala generator's string-era rewrite of brace type text is removed (GitHub #11): `{T}`, `{K, V}` and `mut {T}`
  written as text were respelled `Set[T]`, `Map[K, V]` and `mutable.Set[T]`; a type is a type-form tree since
  2026-09-17 and no type leaf carries a brace, so a leaf is spelled as authored but for `draco.drake.Text`. No
  definition or generated file changes. `TypeLeafTest` adds one test over the test resources.
- Development under GitHub #11 is paused at Dev's direction (2026-12-01); the issue stays open. The tree at cb2e9d7 is
  the stopping point. Documentation only.
- Journal chapters 147–148 cover November 30 to December 2: the expression renderer's commit, the estimate of what #11
  still holds, its pause, DRACO as a binary dependency and the consumer rehearsal through `DomainBuilder.canonical`'s
  direct run, from the session's original record, with one extract and audit under `draco-dev-journal/sources/`.
- Journal chapter 146 covers November 29–30: the symbol table's commit and the Scala expression renderer as a
  definition through its verified gate, from the session's original record, with one extract and audit under
  `draco-dev-journal/sources/`.
- Journal chapters 143–145 cover November 15 and 29: the formals check's commit and the first four increments on the
  Scala side (the brace rewrite removed, the type-form renderer, the precedence table, the symbol table), from the
  session's original record, with one extract and audit under `draco-dev-journal/sources/`.
- Journal chapters 140–142 cover November 14–15: the element refusals as data, Dracon's `keys` and `compact`, and the
  formals check as a core definition, from the session's original record, with one extract and audit under
  `draco-dev-journal/sources/`.
- The check on a method's formal type parameters is a definition (GitHub #11): `draco.FormalsRefusalOf` returns the
  reasons — a name carrying its formals, a duplicate, a formal that is not a name, a malformed or marked bound — and
  the drake emitter (as `draco.Problem`s through `gendrake.ElementRefusalOf`), the drake parser and the Scala generator
  raise the first. The messages lose the prefix "requirement failed: ". No refusal of the drake surface is hand-written;
  `MethodTypeParameters` is removed. `FormalsRefusalOfTest` adds seven tests.
- The refusal of a value outside drake's tree language is a definition (GitHub #11): `gendrake.ValueRefusalOf` returns
  the reasons — an unknown operator, a value that is neither a leaf nor a single-key node — with the emitter's
  messages; `gendrake.ElementRefusalOf` reports each as a `draco.Problem` and `Drake.expression` raises the first.
  The emitter's one remaining hand-written refusal is a method's formals. `ValueRefusalOfTest` adds six tests.
- `draco.format.dracon.Dracon` reads a record's own field names (`keys`, in written order, empty for anything else)
  and a value's compact text (`compact`). Nothing reads them yet; they are what the drake emitter's value-tree
  refusal needs to cross into a definition (GitHub #11). `DraconTest` adds one test.
- A block carrying a value outside its body is refused as data (GitHub #11): `gendrake.ElementRefusalOf` returns it as
  a `draco.Problem` with the emitter's message, after the keyword problem, and the two block checks leave the
  emitter. `ElementRefusalOfTest` adds one test.
- The first element refusal of the drake emitter is data (GitHub #11): `gendrake.ElementRefusalOf` returns an element
  kind with no keyword as a `draco.Problem`, and `gendrake.RefusalOf` walks the elements a surface renders, joining
  those problems after the codec refusals. The message is unchanged; the refusal is now judged over the whole
  definition before the three still hand-written. `ElementRefusalOfTest` adds six tests.
- Journal chapters 137–139 cover November 14: a method's formals on `TypeElement`, the refusals ahead of rendering and
  drake's failure form as data, from the session's original record, with one extract and audit under
  `draco-dev-journal/sources/`.
- Drake's failure form is data (GitHub #11): `gendrake.RefusalOf` returns the `draco.Problem`s that refuse a definition
  a drake surface — a codec discriminator, a duplicate or malformed payload field — and `Drake.emit` raises the first,
  its three hand-written guards removed. Messages are unchanged apart from the host prefix "requirement failed: " on
  the two payload refusals; `RefusalOfTest` adds six tests.
- The drake emitter refuses a malformed definition once, before any section renders, and the section transforms
  (`DracoAspectOf`, `RuleAspectOf`, `ActorAspectOf`, `DefinitionOf`) render their own elements through
  `gendrake.ElementOf`, receiving the definition alone (GitHub #11). No surface changes; no test added.
- A method's formal type parameters are declared on `TypeElement` (`typeParameters`, default empty, supplied by
  `Dynamic` alone), so `gendrake.ElementOf` reads them from the element and takes no dependency of its own (GitHub #11).
  No definition's JSON or drake surface changes beyond the three trios; no test added.
- Journal chapters 134–136 cover November 13–14: the reference renderers removed, and the formal spelling and the
  value-type slot rule as definitions, from the session's original record, with one extract and audit under
  `draco-dev-journal/sources/`.
- The section transforms of the drake surface spell their own types (GitHub #11): the value-type slot rule is the
  definition `gendrake.SlotOf`, and `DracoAspectOf`, `DomainAspectOf`, `ActorAspectOf` and `DefinitionOf` no longer
  receive a type spelling from the emitter — element rendering is their one remaining dependency. Every surface is
  byte-identical. SlotOfTest (5) is new and reproduces all 1101 value-type slots of the corpus; one corpus type added
  (parse scope 128 + 73, GenDrake 126 of 126); the gate grep gains `Slot over`.
- The spelling of a formal type parameter is a definition: `gendrake.FormalOf` (`V1 >: V`, `T <: Product`), read by the
  type header and by the element renderer, which now receives a method's formals as data (GitHub #11). Every surface is
  byte-identical. FormalOfTest (5) is new and reproduces all 36 formals of the corpus; one corpus type added (parse
  scope 127 + 73, GenDrake 125 of 125); the gate grep gains `Formal over`.
- The two hand-written renderers kept in the drake emitter as test references are removed (GitHub #11): the expression
  and element renderers exist once, as the definitions `gendrake.ExpressionOf` and `gendrake.ElementOf`, and their
  corpus tests compare them with the authored surfaces. No surface, definition or headline changes.
- The drake surface's element renderer is a definition: `gendrake.ElementOf` spells one element at a level as its
  member lines — a leaf line, a `dyn` block, a `case` branch — and the emitter delegates to it after refusing a malformed
  element (GitHub #11). Every surface is byte-identical. ElementOfTest (5) is new and reproduces all 1119 elements of the
  corpus; its `Element over` headline joins the gate grep.
- Journal chapters 130–133 cover November 10–13: the parser's dead type converter, the type-form, expression and element
  renderers and the fixity and keyword tables as definitions, from the session's original record, with one extract and
  audit under `draco-dev-journal/sources/`.
- The drake emitter no longer respells a host empty collection (`Seq.empty`, `Seq()`, `Set.empty`, `Set()`) as `[]` or
  `{}`, nor an element name `f[T]` as `f(T)`, and the parser no longer reads the latter back: a value and a name are
  carried as authored (GitHub #11). No definition needed either respelling, and HostTextTest now asserts none does.
- Drake's element keyword table is a definition: `draketarget.Keyword` carries the nine member kinds with their
  keywords (`fix`, `mut`, `dyn`, `par`, `loc`, `mon`, `var`, `con`, `case`) and the strictness word `now`; the emitter
  looks an element's keyword up by the name of the kind definition the element carries, and the parser's member keywords
  are the table's values (GitHub #11). Every surface is byte-identical. KeywordTest (4) is new.
- The drake surface's expression renderer is a definition: `gendrake.ExpressionOf` spells a value tree in drake's own
  form, with the minimal parentheses by the fixity table, and the emitter delegates to it after refusing a value outside
  the tree language (GitHub #11). Every surface is byte-identical. ExpressionOfTest (5) is new and reproduces all 629
  values of the corpus; one corpus type added (parse scope 124 + 73, GenDrake 122 of 122); the gate grep gains
  `Expression over`.
- Drake's operator fixity table is a definition: `draketarget.Fixity` carries the fifteen infix operators with their
  precedence and grouping and the three flat-variadic ones, and the parser and the emitter both read it (GitHub #11).
  No surface moves. FixityTest (4) is new; one corpus type added (parse scope 123 + 73, GenDrake 121 of 121).
- The drake surface's type-form renderer is a definition: `gendrake.TypeFormOf` maps a type form (a name or one of the
  nine tree nodes) onto drake's own spelling, and the emitter delegates to it (GitHub #11). Every surface is
  byte-identical. TypeFormOfTest (5) is new and reproduces all 2062 type forms of the corpus; one corpus type added
  (parse scope 122 + 73, GenDrake 120 of 120); the gate grep gains `TypeForm over`.
- The drake parser's unreachable string-era type converter (`parseTypeExpression`, drake type text back to Scala
  notation) is removed with its `scalaArrow` constant, and five stale comments in Drake.scala and TypeForm.scala are
  corrected (GitHub #11). No behavior, definition or test change.
- The drake emitter has one type-form renderer: the string-era respelling of Scala-notation type leaves (`Seq[T]`, `=>`)
  is removed, and a type leaf is written as authored (GitHub #11). The one definition that needed it, sentient Path, is
  authored `Primal([Waypoint])`; its Scala is unchanged. TypeLeafTest (2) is new and asserts that every type leaf in the
  corpus is a name (1585 leaves in 194 definitions); the gate grep gains `type leaves`. Every surface is byte-identical.
- The assembly of the drake surface is emitted by definitions: `draketarget.DefinitionText` owns the order of the six
  sections and their joining, `gendrake.DefinitionOf` composes the six section transforms from a definition, and
  `Drake.emit` is its three guards and one call (GitHub #11). Every surface is byte-identical. DefinitionTextTest (5) is
  new and reproduces all 194 surfaces of the corpus whole; two corpus types added (parse scope 121 + 73, GenDrake 119 of
  119); the gate grep gains `Definition over`.
- Journal chapters 128–129 cover the November 10 session that wrote chapters 113–127 and built the assembly and the single
  type-form renderer, from its original record, with one extract and audit under `draco-dev-journal/sources/`.
- The development journal is current: chapters 113–127 cover October 26 – November 10 (the 39 commits e241378 … c70d6b8 and
  the handoff 043f578), written from the original Claude Code and Codex session records with four extracts and audits under
  `draco-dev-journal/sources/`. One historical statement is corrected from the originals: the Codex session of November 4
  did ask what to correct before reconciling the tracker. Documentation only.
- Hand off to a new session at c70d6b8 (gate 1183 / 82, pushed): the journal, which ends at chapter 112 and is 39 commits and
  four sessions behind, is the receiving session's first task, with its sources named in DEVELOPMENT_HANDOFF.md; the
  recommendation to make the drake surface's assembly a definition is preserved unaccepted. Documentation only.
- The `uses` record and the codec section of the drake surface are emitted by definitions: `draketarget.UsesText` /
  `gendrake.UsesOf` and `draketarget.CodecAspectText` / `gendrake.CodecAspectOf`, with `Drake.emit` delegating (GitHub #11).
  All six sections of the surface are now definition-backed and every surface is byte-identical; the emitter keeps the
  section order, the codec guards and the element renderer. UsesAndCodecTest (5) is new and reproduces all 85 records and
  4 codec sections; four corpus types added (parse scope 119 + 73, GenDrake 117 of 117); the gate grep gains `Uses over`
  and `CodecAspect over`.
- The actor section of the drake surface is emitted by definitions: `draketarget.ActorAspectText` owns its layout (the
  message type, then the `start`, `message` and `signal` blocks) and `gendrake.ActorAspectOf` maps a definition onto it,
  with `Drake.emit` delegating (GitHub #11). Every surface is byte-identical. ActorAspectTest (5) is new and reproduces
  all 15 actor sections of the corpus; two corpus types added (parse scope 115 + 73, GenDrake 113 of 113); the gate grep
  gains `ActorAspect over`. Four of the surface's sections are now definition-backed; `uses` and codec remain.
- The rule section of the drake surface is emitted by definitions: `draketarget.RuleAspectText` owns its layout and
  `gendrake.RuleAspectOf` maps a definition onto it, with `Drake.emit` delegating as it does for the type and domain
  sections (GitHub #11). Every surface is byte-identical. RuleAspectTest (5) is new and reproduces all 24 rule sections of
  the corpus; two corpus types added (parse scope 113 + 73, GenDrake 111 of 111); the gate grep gains `RuleAspect over`.
- The host text left in definition values is bounded: `HostTextTest` asserts that a value leaf carrying the Scala target's
  syntax (a `=>` or placeholder lambda, `try`, `new`, a host `if`, a brace block) sits only in one of eleven named seam
  definitions, at a recorded count (21 leaves of 1997), failing by file and leaf otherwise. The three such leaves outside
  the seams are re-authored in drake: ActorAspect's lambda, and CLI's and SourceContent's `try … finally` as `bracket`.
  One test added (1128); the gate grep gains the `host text` line.
- Definitions name the `draco.rete` wrap types for the rules engine's session and knowledge: the twelve actor `start`
  blocks that spelled `org.evrete.api.StatefulSession` and the three that spelled `org.evrete.api.Knowledge` say
  `StatefulSession` and `Knowledge` with the wrap types recorded in `uses`, as Rule has since the record landed; the
  generator's host-import table gains StatefulSession's row and HostBindings keys it qualified. Every Evrete type a
  definition names is now a wrap type (GitHub #49, the type-vocabulary half; configuration stays host glue). Fourteen
  Scala files regenerate with the bare type and its import; no test or headline moves.
- `draco.FactDisjointness`, a core validation rule: a domain whose rules declare two fact types related by derivation is
  refused with a Problem naming the pair, since the rules engine silently drops a fact two declared types could receive
  (GitHub #63, constraint 4). `TypeDefinition.factTypes` reads a rule's declared fact types as identities through its
  resolution record; `DomainOntology.ancestors` and `relatedFactTypes` walk the derivation edges. EditorTest counts eleven registered rules. Draco lists the rule and
  the Editor fires it beside the five core rules. FactDisjointnessRulesTest (3) is new; one corpus type added (parse scope
  111 + 73, GenDrake 109 of 109).
- The stub predicate has one definition: `TypeDefinition.isStub`, a global on the definition type in the form of the
  aspects' `isEmpty`, true when all four role and structure aspects are empty. `TypeLoader.isStub` (by name), the
  Completeness rule (one condition instead of four), `DomainBuilder` (its own `isStub` removed), eleven test sites and the
  six inspection scripts reference it; semantics unchanged. Closes GitHub #47. TypeDefinitionTest +1 (1119).
- Every generated rule trait derives `DracoType`: the rule-only branch of `DracoGenerator.spelledSource` renders its trait
  through `traitDeclaration` like every other branch instead of a hard-coded bare `trait X`, so the trait agrees with the
  rooted companion and the loader; the 23 rule-only Scala files in the corpus, the two forest scenario rules under the test
  tree and the test-written TupleFact.scala change one line each (`trait X extends DracoType`). Closes GitHub #50 item 2,
  the issue's last remaining scope. No definition or JSON change; no test count or headline moves.
- Verify the November 4 tracker reconciliation read-only, accepted by Dev: all eight closures stand, two comments are
  corrected by follow-up (#50 cited the wrong commit for item 1; #46's Value tree is completed, not superseded), nothing is
  reopened or relabeled. Dev re-decides the DRACO.md §1 issue-tracking rule (the owning-issue check and the record citation
  stay; a tracker comment at thread close or on request, not per commit); DRACO.md §3 and README no longer call parsing a
  measurement tool, and the "#51 continuation" paragraph is historical. Documentation and two tracker comments only.
- Refresh the shared handoff after the aborted Codex handoff: the next Claude Code session's first task is a
  read-only verification of the tracker reconciliation committed as 2b9cfd5 (eight closures, 32 comments, the new
  DRACO.md §1 rule), which Dev does not trust; nothing on the tracker changes until Dev decides. Documentation only.
- Reconcile the 32 open GitHub issues against current source/history with Dev-approved evidence comments,
  eight closures and removal of #51's stale priority label; 24 remain open. Add issue ownership and
  post-verification tracker updates to the shared development workflow; refresh the handoff. Documentation/tracker only.

- Prepare the shared handoff (DEVELOPMENT_HANDOFF.md, DEVELOPMENT_RESUME_PROMPT.md) for a new task session in either
  agent at 48f466d, with the issue-tracker reconciliation audit described as the proposed, not yet accepted, next task:
  34 open issues, no human interaction since 2026-08-28, the November assertion thread answering #62. Documentation only.
- Assert DrakeParseTest's held-back count at zero: the report-only test listing the definitions filtered out of the parser's
  round-trip gates (a codec discriminator, no `.drake` surface) now computes both lists over the main and the mods corpus
  and fails naming each held-back path; the row leaves the DRACO.md table as the seventh measurement to become an
  assertion, and the `parse scope` console line stays in the gate grep. No test added or removed (1118); no engine,
  definition or Scala change. With it four of the six report-only tests GitHub #62 lists are assertions; the two PON reports
  remain measurements under Dev's suspension of 2026-11-03.
- Give DrakeGenTest's mods walk the main walk's gate: every definition under `src/mods/resources` now has a per-type
  test that fails by path when its `.drake` surface is missing, as the main corpus's always did; the report-only,
  file-only count "mods definitions pending .drake authoring" (zero since 2026-11-02) is retired, its row leaves the
  DRACO.md table as the sixth measurement to become an assertion, and the gate block no longer greps the per-suite log.
  Test count 1119 to 1118; no engine, definition or Scala change. Also recorded: Dev's suspension of all PON
  development (2026-11-03) until it is resumed for integration into `draco.primes.Primes`.
- Assert the scenario round-trip: ScenarioDrakeTest, which since 2026-08-27 reported whether each of the forest scenario's
  drake surfaces is reproduced by emitting its own parse (23 of 23 clean since 2026-08-31), now fails naming each rejected or
  drifted file; with ScenarioGenTest's JSON gate the scenario trio is pinned in both directions, the row leaves the DRACO.md
  table as the fifth measurement to become an assertion, and its console line stays in the gate grep. The suite's class doc
  is corrected (RootInterface's dispatch is two `case` branches, not host text). No test count moves, no engine, definition or
  Scala change.
- Assert the drake surface-loss count at zero: DrakeParseTest's unnormalized round-trip measurement, zero since
  2026-10-22 and over the whole corpus since the widened mods scope, now fails naming each field when a definition's
  JSON is not what the parser reads back from its own surface, where it only reported; the row leaves the DRACO.md
  table, the fourth measurement to become an assertion, and its console line stays in the gate grep. No test count
  moves, no engine, definition or Scala change.
- Remove the stale Output hold-out from DrakeParseTest's definition gate: terrestrial Output, held out of
  `parse(emit(td))` since 2026-08-12 for an inline tuple argument the lexer then read as one token, has round-tripped
  since tuple literals were treed (2026-09-20) and its JSON became the parser's own reading (2026-10-29); the
  `inlineTupleArgument` set, its filter and its file-only log line go, and every definition in the corpus with a
  surface is under both round-trip gates with no exception list. One newly active check, no headline moves, no
  engine, definition or Scala change.
- Widen DrakeParseTest's mods scope to the whole mods tree: the parser's two round-trip gates and the surface-loss
  measurement walk every definition under `src/mods/resources` with an authored `.drake` (73, where they walked the
  48 under `domains` before), so the staged dreams and service definitions and Yaml are under `emit(parse(source))`,
  `parse(emit(td))` and the loss count. Parse scope moves to 110 + 73 and surface-loss coverage to 183 types, the
  whole corpus; 50 newly active checks, no engine, definition or Scala change.

- Gate every mods drake surface: DrakeGenTest's mods section walks the whole of `src/mods/resources` and pins
  `Drake.emit` against every authored `.drake` there (73 definitions, 61 more than the 12 actors under `domains` it gated before),
  and its file-only headline counts every mods definition lacking a surface, `mods definitions pending .drake
  authoring (0)`. `draco.format.yaml.Yaml`, the one definition in the corpus without a drake surface, takes the two
  lines the emitter renders; its JSON and Scala are unchanged. No engine change.

- Assert that the whole corpus is a fixpoint of the compact form: ResolutionRecordTest walks every definition
  under `src/main/resources` and `src/mods/resources` (183 on 2026-11-01, a lower bound) and asserts, under the
  canonical scope for draco and the example caller's scope for domains, that its compact form is the definition
  itself and reads back to the same resolution — the claim the two sweeps measured, now a gate; it would have
  failed on Percept and Waypoint before the anchor-parameter rule. No engine, definition or committed Scala change.

- Make an anchor parameter's bare form take the body leaf's uniqueness rule: the resolver writes an
  own-package type parameter of a derivation record bare only when its simple name is unique across the
  ontology and the host vocabulary, as it already did for a body leaf. `Percept` and `Waypoint` keep
  `domains.sentient.Distance` in full under `resolve` and `compact`, so their compact form reads back;
  every other anchor parameter in the corpus was already unique, so no definition or committed Scala
  changes. ResolutionRecordTest +1.

- Give the sentient domain its drake surfaces: the eleven sentient definitions (`Sentient`, `Course`,
  `Direction`, `Distance`, `Effect`, `Ego`, `Gaze`, `Lean`, `Path`, `Percept`, `Waypoint`), the one
  example domain that was JSON-only, now carry the `.drake` surface the emitter renders; the five whose
  parent takes a tuple argument (`Direction`, `Ego`, `Lean`, `Percept`, `Waypoint`) are re-canonicalized
  by parsing the surface back, which moves one leaf each — the pre-tree string `"(Gaze, Distance)"` to the
  Objective tree — and the eleven companions are the generator's output. `Percept` and `Waypoint`
  spell their tuple argument `(Gaze, domains.sentient.Distance)` in full, the bare name being ambiguous
  against `draco.base.Distance` once treed (the host-opaque string had hidden the collision); their
  companions change one trait line, the other nine by whitespace alone. Every definition in the example
  tree is now a trio. Parse scope moves to 110 + 48 and surface-loss coverage to 158 types; no engine
  change.

- Sweep the example bodies: the twelve example definitions the compact form changes — the four
  `Creator`s, the four `OriginateReport`s, aerial `Input`, terrestrial `Output`, world `Consumer` and
  `Provider` — now spell the draco names of other packages short with a `uses` record and their own
  package bare, as the canonical corpus has since 2026-10-21; their Drake surfaces are re-emitted, their
  JSON re-canonicalized and their Scala regenerated with selective imports (two to eight lines each),
  the other 36 unchanged. `AssemblyValidator` compares a consumer parameter's message type with the
  actor's by identity — name and package, resolved through each definition's own record — instead of
  by text, which the shortened spellings would have failed; WorldAssemblyTest pins it. No headline
  moves.

- Close the example generate map and make it a gate: the four `ConsumeReport` rules (aerial, ethereal,
  marine, terrestrial) gain the Drake surfaces the emitter renders from their JSON, that JSON
  re-canonicalized from the surface (the action string becomes a call tree; the generated Scala is
  unchanged), and the last nine hand-written example companions — three ConsumeReports, the five
  domain objects Aerial, Ethereal, Marine, Terrestrial and World, and aerial Input — are replaced by
  the generator's output, which differs only in `with DracoType`, `override`, imports and Input's actor
  convention. ExampleDomainsGenTest, report-only since 2026-06-23, now asserts 48 match / 0 differ /
  0 error / 0 missing over every example definition, as DracoGenTest does for the main corpus, and its
  row leaves the DRACO.md headline table. Parse scope moves to 110 draco + 37 mods and surface-loss
  coverage to 147 types. The example caller scope in the tests binds the three sibling sinks as it already
  bound AerialSink, the treed actions now naming them. No engine change.

- Give aerial `Position` and terrestrial `Location`, the two coordinate types of the example chain,
  the Drake surfaces the emitter renders from their JSON, and replace their hand-written companions
  with the generator's output, which adds the codec inferred from their three elements: each field
  written by name, a missing field read as the factory default. JSON, callers and `apply` are
  unchanged. CoordinateProjectionTest pins the two trios, the lazy defaulted factory and the codec.
  The example map moves to 39 match / 9 differ, parse scope to 110 draco + 33 mods and surface-loss
  coverage to 143 types.

- Give the four Intent types — aerial `FlightIntent`, marine `VoyageIntent`, ethereal `LaunchIntent`,
  terrestrial `MarchIntent` — the Drake surface and `json` factory the four reports took, and regenerate
  their Scala, which gains `apply`, `Null` and the Dracon-shaped codec. The eight tests that seeded a
  medium with an anonymous host construction now construct `X(payload)`. IntentFactoryTest pins the four
  trios, the by-name argument and the codec round-trip. Parse scope moves to 110 draco + 31 mods and
  surface-loss coverage to 141 types; the example map stays 37 match / 11 differ. Every message in the
  example chain now constructs through its definition.

- Give aerial `PositionReport`, marine `FixReport` and ethereal `EphemerisReport` the Drake surface
  and `json` factory terrestrial LocationReport took, regenerate their Scala (which gains `apply`,
  `Null` and the Dracon-shaped codec), and construct each in its OriginateReport as `X(payload)`,
  that Scala regenerated on one line each. ReportFactoryTest pins the three trios, the by-name
  argument and the codec round-trip. Parse scope moves to 110 draco + 27 mods and surface-loss
  coverage to 137 types; the example map stays 37 match / 11 differ. Every report in the example
  chain now constructs through its definition.

- Give terrestrial `LocationReport` a Drake surface with a `json` factory and regenerate its
  Scala, which gains `apply`, `Null` and the Dracon-shaped codec; OriginateReport and Output now
  construct it as `LocationReport(payload)` instead of an anonymous host construction, their
  Scala regenerated on that one line each. LocationReportTest pins the trio, the by-name factory
  argument and the codec round-trip. Parse scope moves to 110 draco + 24 mods and surface-loss
  coverage to 134 types; the example map stays 37 match / 11 differ.

- Carry terrestrial Output's Location-to-LocationReport conversion in Drake/JSON as a `case`
  branch and regenerate its Scala, which previously referenced an unbound `location` and an
  apply LocationReport does not have. OutputProjectionTest pins the trio, one report per
  Location with its four payload keys, ignored other messages and lazy consumer capture. The
  example map moves to 37 match / 11 differ.

- Key a named construction's factory lookup on the applied head instead of the slot type, so a
  slot typed by a parent constructing a child maps its arguments to the factory's `_` names.
  NamedConstructionTest gains a parent-typed-slot case compiled and run; no committed Scala or
  definition changes.

- Intercept a dyn's result, body `fix value` and leaf, as a named construction, so its arguments
  take the factory's `_` names, and resolve a bare slot type against the definition being
  generated. World Observable authors `geocentric:` without the Scala underscore; its Scala is
  byte-identical. NamedConstructionTest gains the dyn-result case.

- Spell a named-argument construction's head as the author or the scope in effect spelled it,
  as the positional path already did, instead of the slot type's last segment, which left a
  cross-package construction bare and unresolved in the generated file. Add NamedConstructionTest,
  which generates, compiles and runs a cross-package probe unscoped and scoped; no committed
  Scala changes.

- Prepare the October 26 Codex/Claude Code handoff with the verified implementation ledger,
  current report baselines and direct-test procedure. Preserve the named-construction
  qualification recommendation as unaccepted. Recover original exchanges across compactions,
  add journal chapters 105–112 and the prior Claude closing exchange, and update the introduction,
  source audit and coverage markers, preserving the initial journal omission and correction.

- Carry World Consumer’s Position-to-Location actor branch in Drake/JSON and regenerate
  Scala. Pin conversion and rounding, ignored messages, lazy provider capture and inert signals,
  retaining existing World assembly and transform checks.

- Declare World Provider’s actor role and forwarding action in Drake/JSON and regenerate
  Scala. Pin exact projections, lazy callback capture, message identity and inert signal
  handling while retaining the World assembly checks.

- Carry World Observable’s geodetic helpers in Drake/JSON and regenerate Scala with nested
  Cartesian codecs. Pin projections, evaluation behavior, conversion results and codec defaults
  while preserving the existing Geodesy implementation and binding it explicitly in the example caller.

- Carry World Cartesian’s tuple overload in its Drake/JSON definition and regenerate Scala
  with inferred coordinate codecs. Pin both factories’ evaluation behavior, zero defaults,
  exact projections and codec round-trip/default handling.

- Author Ethereal OriginateReport’s existing conversion in Drake/JSON and regenerate Scala,
  closing the fourth audited conversion-helper gap. Pin exact projections and report delivery
  for normal input, positive and negative integer truncation, and missing fields.

- Author Terrestrial OriginateReport’s existing conversion in Drake/JSON and regenerate Scala.
  Pin exact projections and report delivery for normal input, positive and negative integer
  truncation, and missing fields.

- Author Marine OriginateReport’s existing conversion in Drake/JSON and regenerate its Scala.
  Pin exact projections and report delivery for normal input, integer truncation and missing
  fields; the example map improves to 30 matches / 18 differences.

- Author Aerial OriginateReport’s existing conversion in Drake/JSON and regenerate its Scala.
  Pin exact projections and normal/default report delivery; the example map improves to
  29 matches / 19 differences.

- Declare HCursor in the Scala target vocabulary and supply AerialSink through an explicit
  example caller scope. Add two-stage loading checks for all 48 example definitions,
  declaration-order independence and required external bindings. Dev verified 875 tests /
  63 suites with every report-only headline unchanged.

- Make membership reciprocal for sixteen existing example definitions across Aerial,
  Ethereal, Marine, Terrestrial and World. Add the five domain Drake surfaces and checks
  for membership consistency and agreement across their trios. Dev verified 873 tests /
  62 suites with all expected report-only headlines matching.

- Add executable coverage for all four empty rule/actor combinations: generated Scala
  compiles, empty rules register and permit session firing, and empty actors process
  different payloads without effects or termination, including the composed projection.
  Dev verified 861 tests / 61 suites with every report-only headline unchanged.

- Preserve rule and actor presence through Presence-typed aspect slots and containing-record
  JSON encoding, including empty declared roles. Canonicalize BodyElement and ActorAspect,
  remove their frozen fixtures and exclusions, and close the remaining surface loss. Dev’s
  full gate verified 857 tests / 61 suites, with every expected headline matching.

Documentation checkpoint (2026-10-22): journal chapters 100–104 preserve the Claude Code session from the
Codex handoff through Dev's close request with a bounded transcript audit; the introduction, DRACO.md,
README.md, the handoff and the resumption prompt record the verified 849 / 60 baseline at 7b1bfea and the
open presence proposal for either agent.

Formals and actuals (2026-10-21; Dev verified 849 tests / 60 suites on 2026-10-22, every headline unchanged): a definition's header formals are TypeParameter records in
`DracoAspect.typeParameters`, its own name is bare, and a TypeName's parameters are a reference's actual
arguments; the drake surface and the generated Scala are unchanged, and the 23 parameterized trios are
migrated.

Corpus sweep (2026-10-21; Dev verified 849 tests / 60 suites, every headline unchanged): every main definition but the two authored-ahead ones, and the staged
dreams and service definitions, carry compact bodies with their records; the compact form keeps host leaves as
authored, shortens only names unique across ontology and vocabulary, and spells anchor parameters in the anchor
convention; unscoped and scoped generation agree over the whole corpus.

Resolution record (2026-10-21; Dev verified 849 tests / 60 suites, every headline unchanged): a TypeDefinition carries `uses`, the identities its bodies name
short, as a `uses [ … ]` section of its own; the compact form writes it, every scoped read validates it, and
an unscoped reader — the engine's generation and loading, the GeneratorCLI — resolves a recorded file from
itself. `ResolutionRecordTest` is the 60th suite.

Bootstrap shortening (2026-10-21; Dev verified 845 tests / 59 suites, every headline unchanged): the seventeen main definitions that spelled the Dracon path
now carry compact bodies with qualified anchors; scoped generation canonicalizes a definition (compact, then
qualified only where the engine cannot read a bare name) and shortens by selective import, so every
definition-backed Scala file is regenerated through it and every corpus-generating suite supplies the
canonical scope explicitly. The actor-minting factory accepts `draco.ActorType` by identity.

Host vocabulary (2026-10-21; Dev verified 845 tests / 59 suites): `draco.scalatarget.HostBindings` declares, as a definition, the
`[(Text, TypeName)]` pairs binding every host name the canonical corpus still spells to the identity the Scala
target realizes; it is supplied explicitly to `DomainBuilder.load` and, through TransformBinding, to Generate.
Local is listed as a Draco member. One corpus type added; the parse-scope, surface-loss, aspect-section and
GenDrake headlines each move by one.

Unit type (2026-10-21; Dev verified 840 tests / 59 suites, every headline unchanged): the unit type is the empty Objective `()` — drake reads `()` in a
type slot as `{"(,)": []}`, the ScalaTarget spells it `Unit`, and the thirty `Unit` leaves across the
corpus are re-authored, so the Base domain's `Unit` marker no longer captures consumer arrows under
ontology-scoped resolution. CLI's engine reference is qualified `draco.Drake.emit`.

Two-stage loading (2026-10-21; Dev verified 839 tests / 59 suites, every headline unchanged): `DomainBuilder.identities` composes the identity-only ontology
of an explicitly declared set of domains from their anchors alone, and `DomainBuilder.load` resolves every
body through `NameResolution` over it and an explicit binding vocabulary, from an explicit `DefinitionPath`.
`NameResolution` preserves a string type leaf that is not a name as host-opaque text. Bootstrap files and
the generated companions are untouched; `DomainLoadingTest` is the 59th suite.

Documentation checkpoint (2026-10-21): journal chapters 95–99 preserve the Codex session through
the b17ddb8 checkpoint with a bounded transcript audit; the prior Claude closing reply is also
recovered. Shared documentation, handoff and a reusable resumption prompt now record the verified
835 / 58 baseline and the unaccepted bootstrap-loading proposal for either agent.

Development checkpoint (2026-10-15): Generate is committed as 9185f1a at the verified 782 / 55
baseline. Dev deferred activation; its Assembly-startup recommendation is retained as unaccepted.
The Dracon wrapper/capability increment below passed Dev's full gate, reported 2026-10-16:
804 tests / 56 suites, zero failed or aborted, with all report-only figures matching the updated baselines.

Documentation checkpoint (2026-10-15): journal chapter 94 preserves the Claude session from the
chapter-93 handoff through the Editor-rules increment, with a bounded transcript audit; both sync
markers reach 94 and the handoff names Codex as the destination, with generation's first design
point raised and not yet accepted.

Documentation checkpoint (2026-10-12): journal chapter 93 preserves the Claude session from
the Codex handoff through the composition increment, with a bounded transcript audit; both
sync markers reach 93 and the handoff records efa9085 as the verified baseline.

Documentation checkpoint (2026-10-07): journal chapters 90–92 preserve the bridge and
Dreams verification/commit exchanges and the authoring ownership discussion, with a
bounded transcript audit. Shared continuity now records f54da3f and the Claude handoff.

Since alpha.6 the work has run in one direction: the rule engine draco ships is becoming the engine
draco generates *with*. The forest scenario became a full corpus and executes; drake gained a `case`
body element and the engine wrote its first `match` from a definition; Source and Target became
roles, the definition language was grounded as *the* Source with JSON demoted to a bootstrap
carrier, and the rule "never author in a carrier what Drake cannot parse back" was written down;
source-code generation was restructured as a cross-domain transform — `Generator(T)`, a super-domain,
`GenScala` and `GenDrake` as peer transform domains, `DrakeTarget` beside `Drake` — and `GenDrake`
runs: every definition in `src/main` crosses a transform domain through working memory and comes out
as its own `.drake`, byte for byte. The hand-written engine was renamed `DracoGenerator` to make room
for the definition that will replace it.

### Added

- **Ontology-scoped names.** Scoped Drake, JSON and Scala operations resolve short type names
  against explicit local bindings, a DomainOntology and a supplied primitive/host vocabulary.
  Dreams generation uses its held ontology, reports resolution failures, and emits short names;
  Scala generation supplies selective imports where safe.


- **Structured method formals.** Dynamic now carries TypeParameter records with a name and
  optional Dracon upper/lower bounds, replacing parameter syntax embedded in method names.
  Ten declarations retain their Drake surface and generated Scala signatures.


- **Declared Dracon payload fields.** `codec payload [field, otherField]` now carries
  `codecAspect.payload` in canonical JSON. Generation uses the owning definitions' lists
  instead of a core-type allowlist, while preserving existing payload and wrapper wire formats.

- **Explicit dracon codecs.** Encoder(T) supplies T -> Dracon and Decoder(T) supplies
  Dracon -> Presence(T), with CirceCodecs adapters in ScalaTarget. The new DraconTest covers
  explicit capabilities, target bindings, safe path selection, lazy decoding and JSON wire codecs.

- **Explicit Generate → Generated operation.** User names a held domain and transform;
  Editor executes a matching factory-supplied rule binding in a fresh session and returns
  Emissions or Problems through the existing Response consumer, without persistence or activation.
  Referenced codec checks now apply target normalization, preserving Emission's codec inside Generated.
  Dev's full run passed 782 tests / 55 suites, with every report-only headline unchanged.

- **The Editor's judgment is Editor-domain rules; the actor is a membrane.** `draco.dreams.editor`
  gains `Accepted` (the accepted ontology as a fact) and four rules — `CreateHeld`,
  `UpdateUnheld`, `ReadUnheld`, `DeleteUnheld` — each joining a request with the Accepted
  fact; User's `Request` declares `proposal`, `subject` and `contents` over the accepted
  ontology, which every verb implements; core's `DomainOntology` gains `holds` and
  `holding`. The Editor actor inserts the request, the Accepted fact and the proposed
  ontology with its definitions, fires nine rules, and reads the Actual back: no case
  branches, no globals. EditorTest +11, DomainOntologyTest +1; compiled-class probe, then
  Dev's full run: 768 tests / 54 suites, every report-only figure unchanged; committed as
  78bff9d with the entry below. (2026-10-15)
- **Codec eligibility is transitive** (Changed): a factory parameter typed by a draco type
  that itself has no codec makes the type codec-less, judged with the loaded parent chain
  as family context. The generator and drake gates are byte-identical over the main
  corpus. (2026-10-15)
- **Create and Update, the verbs over the Latent shape.** `Latent` is now the abstract
  candidate shape (definition and members, no factory) deriving Request; `Create` and
  `Update` derive it. The Editor's Latent branch became two: a Create of an identity the
  ontology already owns is refused, an Update of one it does not own is refused, and both
  are otherwise judged as before. A second Editor global, `holder`, is the domain lookup
  all four branches share. The initialization client sends Creates. EditorTest +1,
  DreamsTest +4; one commit with the two entries above, Dev's full run 768 tests / 54
  suites, committed as 78bff9d. (2026-10-14)
- **Delete through `excluding`; the CRUD vocabulary complete.** `DomainOntology.excluding`
  (core) is the inverse of `including`; `draco.dreams.user.Delete` derives Request and
  names one domain; the Editor's third `case` branch judges the ontology that would
  result by the same five rules, so a domain nothing depends on is removed, a domain
  another derives from is refused naming the dependent, and an unowned domain is refused
  with one Problem; the shrunk ontology is delivered on acceptance. The judgment is now
  one global `judge(rules, provisional)` on the Editor, shared by the Latent and Delete
  branches. DomainOntologyTest +1, EditorTest +1, DreamsTest +2; committed by Dev as
  f4336a4 after the gate (751 tests / 54 suites expected; the run's output was not
  pasted). (2026-10-14)
- **Read: one domain by name, answered with an Actual.** `draco.dreams.user.Read` derives
  Request and names one domain by TypeName; the Editor's second `case` branch answers
  through the same Response consumer with the domain's definition and members as the
  accepted ontology holds them, or a refused Actual naming the domain with one Problem
  when the ontology owns none. A Read never changes the state and never delivers an
  ontology. EditorTest +1, DreamsTest +2; compiled-class probe, then Dev's full run: 747
  tests / 54 suites, every report-only figure unchanged; committed as 799e9ae. (2026-10-13)
- **User's requests are a family.** `draco.dreams.user.Request` is the abstract head
  (no elements, no factory); `Latent` derives it; the Editor's message type is `Request`
  and its message body dispatches by `case` — one branch today, Latent, the corpus's first
  cross-package case dispatch; Read and Delete join as further branches. Two engine gaps
  closed: a `case` head's dotted branch type lost its binder (the parser took the token
  as the binder's name), and a `[T]+` binding inside a case body lost its `mutable`
  import. DrakeParseTest +1, DreamsTest +2; the generator and drake gates are
  byte-identical over the main corpus; compiled-class probe, then Dev's full run: 744
  tests / 54 suites, every report-only figure unchanged; committed as 5057a5c. (2026-10-13)
- **The endogenous initialization client: draco as its own first User.**
  `draco.dreams.Initialization`, the Dreams domain's first member, takes the canonical
  domains as Latents, orders them from their definitions (a domain follows every supplied
  domain its named parents reach; a parent nobody supplied is no constraint; a cycle keeps
  the supplied order; Draco alone forms the first wave), mints the Editor over an empty
  ontology with its own consumers, sends the Latents and keeps the last ontology delivered.
  Its endogenous run accepts all 18 canonical domains and the ontology it builds defines
  the client itself. `InitializationTest` (6) is new; Dev's full run on 2026-10-13: 741
  tests / 54 suites, every report-only figure unchanged. (2026-10-12)
- **`SelfDeclaration` compares name and package, parameters free** (Changed, found by that
  run): `Format(F)`, the corpus's one parameterized domain, self-declares bare as its
  members point at it, and the whole-TypeName comparison of 2026-10-09 refused it and
  XML, JSON and Value behind it. A self-declaration points at the definition, which is
  keyed bare — the Uniqueness principle. `DomainBuilder.validate` follows. (2026-10-12)
- **User defines the requests, Editor the responses.** Dev's CRUD reading of the editing
  interface: `Latent` moves to `draco.dreams.user` as the Create/Update request (the
  ontology decides which, by identity; Read and Delete are later request types), and
  User gains `Response`, the abstract reply (`problems`, `accepted`) that Editor's
  `Actual` now derives — the corpus's first cross-package `from`, spelled with package
  words. The Editor's message type is User's Latent and its consumer is typed by User's
  Response, so Editor depends on User and never the reverse; the ontology states the edge
  through derivation. The endogenous initialization client is draco as its own first
  User. EditorTest 16, DreamsTest 12 (+1 each over Dev's baseline); mods-staged, no
  headline moves; compiled-class probe, then Dev's full run: 735 tests / 53 suites, every
  report-only figure unchanged. (2026-10-12)
- **The Editor delivers its grown ontology through a consumer on its factory.** The
  factory is now `actorType(initial, actual: Response -> Unit, ontology: DomainOntology -> Unit)`;
  after the Actual, the new state is delivered on every acceptance and never on a
  rejection, so a caller keeping its last delivery holds the current ontology. The
  ontology has no codec, so it cannot ride a message or the Actual; this settles the
  initialization client's first design point. `()` is the corpus's first unit literal.
  Same run as the entry above. (2026-10-12)
- **The Editor holds draco's innate ontology; `Uniqueness` guards it.** The Editor actor
  is stateful: each Latent is judged against the ontology that would result — every
  accepted domain plus the candidate, with `including(domain)` now replacing a domain
  of the same name and package so a resubmission is an update — with the whole of it in
  working memory, and the state is swapped only when every rule is quiet. New core rule
  `draco.Uniqueness`: a Problem for a name owned by more than one composed domain, over
  name and package with type parameters free. A sibling accepted earlier now resolves,
  a collision is refused, an update replaces in place and cannot orphan a dependent.
  Acceptance generates and activates nothing. One corpus type added: parse scope 105
  draco + 10 mods, one loss across 115 types, GenDrake 103/103. `UniquenessRulesTest`
  (2) is new; compiled-class probe, then Dev's full run: 733 tests / 53 suites; committed
  as efa9085. (2026-10-12)
- **Derivation, the ontology's first explicit relationship.** Add `draco.Derivation`
  (child, parent, `declared` provenance). `DomainOntology` projects its `derivations` from
  the composed domains at composition and answers `owns`, `defines`, `dependencies(domain)`
  (the other domains a domain's edges reach — Base depends on Draco through Cardinal
  deriving Primal) and `including(domain)`. `DerivationResolvable` reads the edges rather
  than each member's aspect, so a member the ontology does not compose is not judged;
  the validation tests compose their danglers in. Inferred derivation is a later rule.
  One corpus type added: parse scope 104 draco + 10 mods, one loss across 114 types,
  GenDrake 102/102. `DomainOntologyTest` (5 tests) is new; compiled-class probe, then
  Dev's full run: 723 tests / 52 suites; committed as d181e64. (2026-10-09)
- **First authoring slice: Latent → Editor → Actual.** `draco.dreams.editor` gains `Latent`
  (one domain in candidate form: its definition plus its members' definitions), `Actual`
  (the same definitions plus the problems found, accepted iff none, with the populated
  domain derived) and the `Editor` actor, which validates each Latent with core's own
  rules against the ontology that would result — never the classpath — and answers through
  a consumer of Actual. `draco.service.ServiceConfiguration` contains an `Assembly`. Core's
  `TypeDictionary` and `Domain` factories accept supplied member definitions, and
  `DomainOntology.defines` answers by name and package. EditorTest (13 tests) and two
  ServiceTest tests are new. Compiled-class probe, then Dev's full run: 713 tests / 51 suites,
  report-only baselines unchanged; committed as 462cde6. (2026-10-09)
- **Dreams name skeleton.** Add empty Dreams, Editor and User domain trios in the
  staging tier, replacing the handwritten Dreams scaffold and adding 16 projection,
  loading and dictionary-composition tests. Direct probe passes 555 tests / 7 suites;
  Dev's full run passes 701 tests / 50 suites with unchanged report-only baselines. (2026-10-07)

- **Bounded ZeroMQ actor bridge.** Stage TextOutput and a JeroMQ 0.6.0 loopback
  transport with rule-owned JSON parsing, exact domain-dictionary dispatch and
  domain-source output wrapping. Add projection and transport/routing/lifecycle tests;
  direct probe passes 548 tests / 7 suites and Dev's full run passes 685 tests /
  49 suites with unchanged report-only baselines. (2026-10-05)
- **Journal chapters 88-89.** Recover 11 original exchanges plus the open bridge
  request with a bounded transcript audit; preserve historical statuses. Restore
  timestamped git-record filenames, retaining committed exceptions. (2026-10-05)

- **Journal and continuity checkpoint.** Add chapters 84-87 and a timestamped,
  source-hashed transcript audit; verify chapter 83's selected dialogue against
  originals. Shared rules require retrieval counts and explicit gaps. Reconcile the
  handoff for the combined Service/contract closeout and record Dev's 674-test /
  48-suite result with unchanged report-only baselines. (2026-09-30)

- **Early-access Service domain.** Establish the target-neutral draco.service.Service
  definition trio in src/mods, with explicit projection and dictionary-integration
  tests. The domain intentionally has no members yet; configuration, wrappers and
  transport dependencies remain subsequent work. (2026-09-30)

- **Definition-backed Draco-aspect generation for Drake output.** DracoAspectText and
  DracoAspectOf render the type section on the live emitter path, preserving header,
  parent, module, factory and body behavior with explicit handwritten rendering callbacks.
  Seven focused tests include corpus and running-rule coverage. Dev's full run passed
  669 tests across 47 suites, with report-only baselines matching. Scala source generation
  is unchanged. (2026-09-28)

- **Definition-backed domain-aspect generation.** `DomainAspectText` and `DomainAspectOf`
  render complete Drake domain sections, including parameterized references, membership,
  super-domain and transform direction. The live Drake emitter uses this transform; the
  super-domain remains owned by DracoAspect. Six focused tests cover the mapping, edge
  cases, full corpus and running rule chain. Existing domain-line helpers remain available.
  The full gate passed: 652 tests across 46 suites, with report-only baselines matching. (2026-09-22)

- **`draco.drake.Text`, the first owned text leaf.** Immutable Unicode text with exact equality,
  no implicit normalization, concatenation and separator-first join; the Scala target realizes
  its qualified identity as `String`, also inside type forms, without wrapping values. Nominal
  is the first migrated definition and its Scala projection is unchanged. Four focused tests
  cover membership, projection, Nominal and executed text operations. (2026-09-22)

- **`ifThenElse` on Presence, as dispatch, and `guard`.** `dyn ifThenElse(R) R` with `thenBranch` and
  `elseBranch` is declared abstract on `Presence` and defined in `Present` as the then-branch and in `Absent`
  as the else-branch; both parameters are by need, so the branch not taken is never evaluated and a
  recursion through it terminates (`PresenceTest`). A Boolean reaches it as a presence of nothing through
  the declared symbol `guard`, which the Scala target spells as an `if` into `Present[Unit]` or
  `Absent[Unit]`. `TypeLoader.rooted` is the first use: `guard(<predicate>).ifThenElse(td, ...)`. (2026-09-20)

- **`fold` on Presence, as dispatch.** `dyn fold(R) R` with `absent R` and `present (T -> R)` is declared
  abstract on `Presence` and defined in `Present` as `present(value)` and in `Absent` as `absent`, all in
  drake with no host code and no conditional: the eliminator of draco's option is the first member
  override of a parent `dyn` in the corpus. Call surface `p.fold(absent, f)`; `PresenceTest` exercises
  both members and dispatch through the parent. (2026-09-17)

- **`Presence(T)`, `Present(T)` and `Absent(T)` — draco's own option, the first members of `draco.drake`.**
  A parameterized sealed family authored drake-first: `Presence` with `modules [Present, Absent]`, `Present`
  carrying a `value`, `Absent` bare. The first parameterized family the generator emits; it carries no host
  codec (a discriminated union over `Presence[T]` cannot name an `Encoder[T]`), and a `Null` whose parameter is
  typed by the type's own variable instantiates at `Any`. `fold` and `ifThenElse` follow as dyns. (2026-09-17)

- **`DomainLineOf`, the first member of the transform domain.** `draco.gendrake.DomainLineOf from
  draketarget.DomainLine` takes a `TypeDefinition` and constructs the target type from the definition's
  own domain pointer — the mapping factory to `DomainLine`'s substitution string, in the shape a
  transform member has (derives a target-side type, takes the source type). Nothing in it is Scala:
  two path selections, one construction, one read of the target's value. `DomainLineTest`'s corpus
  sweep now hands every `src/main` definition to `DomainLineOf` and only compares; the by-hand mapping
  it carried is gone. Authored drake-first, through the parser.

- **`DomainLine`, the first transform type, and `join`, the first declared symbol.**
  `draco.draketarget.DomainLine from Surface` is a substitution string with a mapping factory:
  `"domain " ++ join " " package ++ " " ++ name`, authored as a `++` tree, drake-first, and projected
  to Scala — the first `++` to compile and run in generated code. `join sep xs` (Haskell's
  `intercalate`, separator first) is declared in `drake.dlt` as the first DECLARED NAME: a symbol
  applied on the application surface whose spelling is per target, which `DracoGenerator` renders
  through a one-row symbol table (`xs.mkString(sep)`) that `GenScala`'s transform types will own.
  `DomainLineTest` builds a `DomainLine` from every `src/main` definition's own domain pointer and
  asserts it reproduces the committed `.drake`'s `domain` line byte for byte; the one parameterized
  domain line in the corpus is counted, not compared. The mapping from a definition to the two
  arguments is still done by the test; making it a `GenDrake` transform type is next.

- **`++` is the first operator the drake parser trees.** A `++` run in a value position —
  `"domain " ++ [ packagePart parameters par package ] ++ " " ++ name` — is now one flat
  concatenation node in the normative form, drake's own spelling of a substitution string: literals
  interleaved with names and applications, in Haskell's form, with no host interpolation syntax.
  `Drake.emit` writes it, `Drake.parse` reads it back (an application operand brackets itself, as a
  nested argument does), and the engine renders it as Scala `++` — and, for the first time, does NOT
  quote a tree sitting in a `String`-typed slot, since a concatenation is a computation of the string
  rather than its surface text. Declared in `drake.dlt` (EXPRESSIONS, CONCATENATION). One structural
  test in `DrakeParseTest`; no definition in the corpus uses it yet — `draketarget.DomainLine` is next.

- **`case` is a reserved word, and the first two case-branches are in the corpus.** `TypeName.equals`
  — the last `src/main` definition carrying `case` inside host-opaque text — is now two branches,
  `case tn TypeName [ = … ]` and a default `case [ = false ]`, in a dyn body; the projection is the
  first `match` the engine has ever written from a definition. `scenario/ash/RootInterface`'s message
  dispatch — the site that motivated the construct — is two effect branches on `AlarmSignal` and
  `DroughtCue` followed by the fire, and the target supplies the catch-all. Both drakes are
  `Drake.emit` output; neither definition carries opaque host dispatch any more. `Generator.targetBody`
  gained the `Case` arm it was missing.

- **`Case` — the twelfth `TypeElement` kind, and the engine carries it; nothing authors it yet.**
  `draco.Case from BodyElement` with `name` (the optional binder), `valueType` (the optional branch
  type), `body` and `value`; in `BodyElement.modules`, so the family's discriminated codec grew its
  arms by generation. `Drake.emit` writes a case-branch as its own bracketed opener; `Drake.parse`
  reads one inside a dyn body and an actor's `message` — the only two places the spec admits it —
  telling binder from type by capitalization alone. The Generator projects a run of consecutive
  branches as one `match` on the scrutinee: a dyn's single parameter, or the actor's message. The
  `case` token is NOT yet reserved, so no drake file can carry the construct until the next
  increment, which reserves it and converts `TypeName.equals` as the first use.

- **`draco.generator.carrier` — the generator's source side — and `DefinitionPath` moves into it.**
  A carrier is the format a definition travels in between Drake and the loader; the sub-domain holds
  what is about carriers rather than about definitions: where they are found (`DefinitionPath` now;
  `SourceContent` and `TypeLoader` are the same question, deferred). Contained under `generator`, not
  derived from `Generator(L)` — it is target-independent, and containment is not inheritance.
  `DefinitionPath` leaves root `draco`, where its host vocabulary (`java.class.path`, URLs, streams)
  was a leak against language neutrality of the definition language; on the carrier side it is the
  content. `TypeLoader` names it by its new package.

- **`DefinitionPath.source` no longer carries a Scala `match`, and its JSON is what parsing its drake
  produces.** The one-of-many resolution was `sources(rp) match { case Seq() => … }` as opaque text.
  It is now a `loc` binding the candidates, a `require` guarding the many-roots case, and
  `found.headOption` as the result — every value on the application surface Drake already parses, so
  the JSON was DERIVED by `Drake.parse` rather than hand-authored, and the surface-loss headline does
  not move. This frees the `case` token at one of its two pinned sites; the projection calls `sources`
  once, as before. `case` is now admitted in a dyn-with-body as well as an actor's `message`.

- **Source and Target are roles in the corpus.** `draco.Target` joins `draco.Source` as an empty
  marker type in the root domain; a domain takes a role by deriving one. `Drake from draco Source` —
  it parses to the normative form, and a carrier format is legitimate as far as its round-trip with
  Drake holds. `ScalaTarget from draco Target` — it had derived `Source`, which was the roles crossed.
  README's domain table says so. *(A later entry in this release corrects one claim made here at the
  time: `Generator` is not "universal over Sources" — every generator transform is pairwise, with
  `source draco Draco`.)*

- **`case`, a body element for dispatch on a sibling subtype — specified in `drake.dlt`, not yet built.**
  `case *<name> <Type> [ … ]` inside an actor's `message`: ordered, first-match-wins, optional (an actor
  whose message body is plain statements does not dispatch). It is a new BodyElement kind, deliberately
  NOT a reuse of the rule `Pattern` — a rule pattern has no scrutinee and is unordered, a case has one and
  is ordered. The binder is optional, the default branch is a branch with no type, and capitalization
  alone separates the four forms, reusing the rule that already bounds a reference. A case brackets
  itself. `DIVERGENCES` records that reserving the token first requires converting the two pinned
  definitions that carry `case` inside host-opaque text.

- **The scenario's `.json` is gated against the `.drake` it came from.** `ScenarioGenTest` gained a
  gate ahead of the projection gate: for each of the 23 `.drake` under `src/test/resources/scenario`,
  `Drake.parse` of the surface must equal the `.json` committed beside it. The corpus previously had
  the two tied in *neither* direction — the projection gate walks `.json` only, `ScenarioDrakeTest`
  walks `.drake` only and asks about the surface — so a normative artifact hand-edited away from its
  surface left the whole suite green. `src/main` has the emit direction pinned by `DrakeGenTest`; this
  is the parse direction, which is the one the scenario's JSON was actually made by. Compared as JSON
  values rather than as text, so the printer stays a formatting choice.

- **The forest scenario is a corpus, and it executes.** `src/test/resources/scenario` was 23 `.drake`
  and nothing else; it is now a full trio — `X.drake` beside `X.json`, with the projection committed
  under `src/test/scala/scenario` and every path taken from the type's own `TypeName`. Because the
  projected Scala is a real source tree the build compiles it, so `ScenarioGenTest` asserts what
  `DracoGenTest` asserts (generate from the JSON, compare to the file) and needs no compile gate of
  its own. Two further gates check that an actor accepts every rule its domain chain owns, and that
  every member of a transform domain is one leaf conversion. A fourth fires the rules: an ash alarm at
  0.8 uM crosses the mycorrhizal boundary and arrives at 0.496 uM, while one at 0.3 uM is filtered by
  the condition. `BirchAlarmReceived` joins `Forest` as the receiving end, which Evrete requires before
  an RHS-inserted fact has a working-memory node at all.

- **`source` and `target` on the domain aspect — a transform domain is now de jure in drake.** Two new
  keywords inside the `domain` block, both nominal references to domains; presence of BOTH makes the
  domain a transform domain, exactly as a `ruleAspect` makes a type a rule. Nothing appears in the
  projected type hierarchy, because nothing is inherited: a transform domain holds no value of either
  side, only the conversions between them. The slots moved from `dracoAspect`, where they had sat
  unpopulated and unreachable from any surface. Member conversions need no keyword — deriving a type
  in `target` while taking a parameter typed in `source` already identifies one, which is the same
  shape as `Meters from Distance(Double)`.

- **A rules/facts/inheritance scenario, authored in DRAKE** — `src/test/resources/scenario/` holds 23
  definitions: a `Forest` root super-domain, two tree species as message domains, and the mycorrhizal
  hand-off between them as a transform domain. `ScenarioDrakeTest` reports what parses and what
  round-trips; all 23 do, so message domains and transform domains — neither of which draco defines
  de jure — are constructible de facto out of what drake already has. `dracoAspect.superDomain` gets
  its first use anywhere, and the one thing the scenario cannot say is the actor's typed dispatch,
  which is carried as host-opaque text rather than expressed (GitHub #63).

- **A probe for how the rule engine resolves fact types across an inheritance chain** —
  `SubtypeFactVisibilityTest`, report-only. A rule declared at an ancestor type does see a
  descendant fact; but declare two types from one hierarchy in a single knowledge and the engine
  resolves neither and **skips the insert**, with only a `java.util.logging` warning to show for it.
  Recorded in DRACO.md's gotchas, since nothing throws and no test fails when it happens.

### Changed

- **Core definition trees use Dracon.** TypeElement values/types, TypeName parameters and
  DracoAspect derivations now use the neutral wrapper. Explicit payload codec bindings
  preserve definition JSON while ordinary Dracon values retain their wrapper encoding.
  Dev's full gate passed 809 tests / 56 suites on 2026-10-17, with every report-only figure unchanged.

- **Dracon replaces the JSON format domain.** Dracon and Value move to draco.format.dracon;
  generic Format.Value selects Presence(F), and Dracon.Value decodes with an explicit capability,
  replacing the Circe-bound, null-returning extractor. Example chains and endogenous initialization
  use Dracon; .json remains the carrier extension and .dcon is deferred. The three net-new corpus
  types move parse scope to 108 + 10 and measured types to 118, retaining one surface loss.

- **`DomainDictionary` is `DomainOntology`.** Dev names the cross-domain structure the
  domain ontology — an operational ontology built from domains and their intra- and
  inter-relationships; "dictionary" now means only a domain's own `TypeDictionary`.
  `DomainBuilder.dictionary` is `ontology`; the bridge routes over an ontology. The map
  shape is unchanged; explicit relationships are the next increment. `DerivationResolvable`
  now joins the `DomainOntology` fact and flags any named parent it does not define, with
  no `draco`-package filter and no loader call; `SelfDeclaration` compares the whole
  TypeName, type parameters included. Validation sessions insert the ontology as a fact.
  (2026-10-09)
- **Service plan and ZeroMQ next step.** Record agreed authoring, validation and
  dictionary composition scope, Assembly-containing configuration, independent local
  initialization and project-owned persistence. Refresh the committed checkpoint
  and propose a bounded ZeroMQ/actor integration gate. No runtime changes. (2026-10-05)

- **ZeroMQ/codec design checkpoint.** Document rule-owned JSON parsing, active-dictionary
  routing and domain conversion, with proposed envelope/codec contracts and acceptance
  checks for an early-access slice. No transport dependency or codec behavior changed. (2026-09-29)

- **Handoff checkpoint at `79b363f`.** DEVELOPMENT_HANDOFF.md records the committed
  and pushed shared-skill increment as the current HEAD. (2026-09-27)

- **Portable documentation maintenance skill.** Selectively version the shared
  update-draco-docs procedure and link checker, with direct entrypoints for Claude
  Code and Codex and no machine-specific checkout path. Other .draco settings and
  worktrees remain ignored. (2026-09-27)

- **Journal reconciled through chapter 83.** Recover the Claude Code expression-tree
  and bracket session, record Codex's Text/domain-aspect increment with explicit source
  limits, and synchronize the introduction, architecture docs and shared handoff.
  Historical test results remain separate from this documentation-only update. (2026-09-23)

- **Shared Claude Code / Codex continuity.** Both agents are explicitly authorized to
  maintain the journal and project documentation. DRACO.md defines bidirectional handoffs,
  and DEVELOPMENT_HANDOFF.md records the current checkpoint, verification and journal gaps;
  source-backed journal conventions and existing execution restrictions remain in force. (2026-09-23)

- **Text in generator Emission.** Emission now names `draco.drake.Text` as its
  underlying value and factory input. GenDrakeTest pins those references alongside
  its existing end-to-end emission checks; the Scala representation is unchanged. (2026-09-22)

- **Text in the Drake target building blocks.** Surface, DomainLine and DomainLineOf
  now name `draco.drake.Text` in their text inputs and results. Generated Scala is
  byte-identical before and after; names and domain-line behavior are unchanged.
  DomainLineTest also checks the owned Text references. (2026-09-22)

- **`bracket` is a declared symbol, and no expression form in the corpus is host-opaque.** A resource
  scope is `bracket(acquire, release, use)`, Haskell's Control.Exception.bracket, a call on the surface
  with two lambdas over the resource; the Scala target spells it as the block an author writes, the
  resource bound to `use`'s parameter under `try`, the release under `finally`. TypeLoader's source
  read is that call, and DerivationResolvable's condition calls a new `TypeLoader.isStub`, the local
  binding it held as a block now a dyn-with-body. Every value in both corpora is a tree down to its
  leaves. (2026-09-22)

- **A conditional is `ifThenElse` on a Presence; the `if` node leaves the tree language.** The four
  conditionals the corpus still carried as host text — Value's two in the Haskell form, DefinitionPath's
  two in Scala's — are `guard(c).ifThenElse(t, e)`, the dispatch form decided on 2026-09-17, so every
  value in both files is a tree and Value comes off the exclusion list. Both renderers and drake.dlt drop
  the `if` node, which only Value ever carried, as does the factored-renderer prototype's contract test.
  The surface-loss headline falls from five fields to the one ActorAspect type form. (2026-09-21)

- **A parenthesized sub-expression dissolves into its tree; each renderer writes the minimal pair.**
  A `( )` group holding one expression the parser reads is that expression's tree — the pair is not
  information once the tree is associated — and a group the parser reads as a leaf keeps its
  parentheses. The drake emitter writes back only the pairs drake's own fixity needs; the Scala
  target writes only the pairs Scala's precedence needs, where `++` ranks with `+` and every
  operator groups left, so the same tree is parenthesized per target. `TypeLoader.rooted`'s guard
  lost its redundant pair on both surfaces. (2026-09-21)

- **The drake parser reads infix operators by fixity, and a lambda.** A value's token run is
  split flat at every declared operator — `* / %`, `+ -`, `++`, `== != < <= > >=`, `&&`, `||`,
  `->` — and reassociated by Haskell's Prelude fixities, with the arrow below every other row so
  a lambda `\p1 p2 -> body` takes everything right of its arrow; `++`, `&&` and `||` are flat
  variadic nodes, a chained non-associative operator is an error, and `++` is no longer a
  reserved word. A run with an operand of several tokens — a host `if`, a `new`, a block —
  stays a host-opaque string whole, so no tree ever carries the wrong scope. The corpus's
  lambdas are written in the `\` form (the Scala target spells `=>` from the node), CLI's command
  map is tuples, and eighteen definitions carry the trees the sweeps had de-treed, the three rule
  conditions among them; the generated Scala is unchanged but for CLI's map. (2026-09-21)

- **A foreign parent is a type form; an empty package is the nameless domain.** `DracoAspect.derivation`
  is now `[Json]`: a draco parent is carried as its TypeName, a parent outside every draco domain as a
  type-form node — Dictionary's `{"{}": ["K", "V"]}` in place of a TypeName called `Map` with no
  package. `DracoAspect.parents` and `foreignParents` read the two apart, and no site reads an empty
  package as foreign any more; `rooted` appends the root to a definition with no named parent. The
  empty package is draco's default package, the nameless domain, whose identity is the empty path; it
  has no companion and no name, and `src/main/resources/.drake` (`domain`) and `.json` anchor it for the
  parser and emitter, which now accept a nameless definition. (2026-09-20)

- **TypeName's paths are joins; the empty package is no special case.** `namePath` is
  `join(".", namePackage ++ [name])` and `resourcePath` is `"/" ++ join("/", namePackage ++ [name ++ ".json"])`:
  an empty path contributes no segments, so the two conditionals and their interpolated host strings are
  gone and the values are trees. The parser now reads a non-empty collection literal, `[x, y]` or `{a, b}`,
  as the `[]` / `{}` node with its members, and the Scala target parenthesizes a compound `join` operand.
  Every path the loader resolves is unchanged. (2026-09-20)

- **Mutable collections are `[T]+`, `{T}+` and `{K, V}+`; the Java lists leave the definition.** A trailing
  `+` on a collection bracket names its mutable version wherever a type is written, carried as the node
  key `[]+` / `{}+`; `fix` and `mut` speak only of the name. The Scala target spells a mutable buffer, set
  or map, and an empty `[]` or `{}` in a `+` slot as the mutable empty. One declared symbol, `add(xs, x)`,
  is the operation the `+` grants. The four collectors an actor's caller hands in and a rule appends to
  are `[T]+`, and Accumulator's `mut {T}` host text becomes `{Int}+`, retiring the last host-text type
  form. `()+` is reserved. (2026-09-20)

- **`[T]` is the lazy sequence; `LazyList` leaves the definition.** Unboundedness is a property of the
  value, as in Haskell, so Primes' five `LazyList(Int)` slots are `[Int]`. Two declared symbols carry the
  two ways a definition builds a sequence lazily: `progression(start, step)`, the unbounded arithmetic
  sequence, and `cons(x, xs)`, whose tail is by need; the Scala target spells them with `LazyList`, whose
  values are Seqs, so the sieve terminates and `take` stays lazy. One definition moves. (2026-09-20)

- **A rule's `pattern` and `action` are functions; Java's `Consumer` leaves the definition.** `Rule` and
  `RuleType` declare `(Knowledge -> Unit)` and `(RhsContext -> Unit)`, and a pattern is applied,
  `pattern(knowledge)`, in the actor's knowledge block and the tests. Evrete's `execute` takes
  `java.util.function.Consumer`, which a lambda literal converts to and a function value does not, so the
  rule template writes `execute (action(_))` at that one call; the `Consumer` import drops out of every
  rule projection. Twenty rule projections and twenty call sites move. (2026-09-20)

- **An actor's reference parameter is a consumer of its message type.** The six actor-minting parameters
  typed by the host's `ActorRef(M)` are now `(M -> Unit)`, drake's own arrow, and the two sends in drake
  are applications, `consumer(report)`; the four `OriginateReport` actions read the consumer back from the
  session as a function and apply it, which removes the last Pekko leaves from the corpus. The assembly
  keeps the refs and converts each at its boundary; `AssemblyValidator` reads the message type from the
  arrow. No engine change; twelve example projections and six tests move. (2026-09-18)

- **Option becomes Presence on the loader path.** `DefinitionPath.source` and TypeLoader's `readDefinition`,
  `loadFromResource` and `tryLoad` now declare `draco.drake.Presence(T)` instead of the host's `Option`.
  Each converts once at its host boundary through the new declared symbol `presence`, which the Scala
  target renders as a match into `Present` or `Absent`, and chains with `fold` rather than a host
  combinator; `loadType` reads `tryLoad(typeName).fold(TypeDefinition(typeName), rooted)`. `Dictionary.get`
  keeps `Option`: it overrides the host's `Map.get`. First of the host heads to take a target-neutral
  form. (2026-09-18)

- **The collection sugar is carried neutrally.** `[T]`, `{T}` and `{K, V}` parse to `{"[]": [T]}` and
  `{"{}": [...]}` — the bracket is the node key — instead of Seq, Set and Map applications, and the `[]`
  and `{}` value defaults to `{"[]": []}` / `{"{}": []}` instead of a `Seq.empty` path. No host name
  enters the carrier for a collection; the Scala target alone spells `Seq[T]`, `Set[T]`, `Map[K, V]` and
  `Seq.empty`, in one function each. The drake surface is unchanged; 20 JSON definitions re-encode, and
  the renderer contract gains a `collection` slot. (2026-09-18)

- **Lazy by default, step 4: the actor-minting factory.** `factory ActorType` is a factory, so its
  parameter is now by-name too: `def actorType(_consumer: => ActorRef[M])`, with `lazy val consumer =
  _consumer` as the minted actor's first member, which the action bodies read per message under the bare
  name. Ten projections regenerate, two in main and eight in the example domains; callers pass values and
  do not move. This closes the four steps of drake.dlt EVALUATION. (2026-09-18)

- **A bodied factory reads a parameter once.** Domain, TypeDictionary and DomainLineOf read a factory
  parameter at two sites, which under by-name could evaluate the argument twice. Domain now reads the
  member its first line bound; the other two bind the parameter with `loc x T _x`, the method prelude of
  step 2 authored in drake, and read that. Three drake lines, JSON and Scala regenerated; the engine is
  untouched. (2026-09-18)

- **Lazy by default, step 3: factory parameters.** A factory parameter is now by-name, `_x: => T`, and the
  factory body is its prelude: a bodiless factory binds each parameter once as the instance's
  `override lazy val x = _x`, a bodied one reads `_x` inside the lazy members it authors, so an argument
  is evaluated on first read and never if unused — `Present(x)` constructs without evaluating `x`
  (PresenceTest). `now par` keeps a parameter strict; nothing in the corpus needs it. The actor-minting
  factory (`def actorType(...)`) is a separate convention and stays strict. Every definition with a
  plain factory regenerates: 122 parameters across 44 projections, main, scenario and example domains
  alike. First observed consequence: `Drake.parse` passed cursor-consuming expressions as factory
  arguments, which by-name run at first read rather than in token order; its six sites now bind the
  argument before the call, where an effect is sequenced under call-by-need. (2026-09-18)

- **Lazy by default, step 2: method parameters.** A `dyn` parameter is now by-name, arriving as `_x` and
  bound once to `x` by a `lazy val` prelude the body opens with, so it is evaluated at most once and never
  if unused; abstract methods carry the same signature, so a Present never evaluates `fold`'s default
  branch. `now par other Any` on TypeName's `equals` is the first use of the override, where the host's
  by-value signature must be met. Every method with a parameter regenerates. (2026-09-18)

- **Evaluation is lazy by default; `now` overrides. Step 1: body bindings.** A `fix` or `loc` inside a
  method, action or factory body now renders as a `lazy val`, evaluated at most once on first use, as
  Haskell would. `now` before a member keeps it strict; it rides the element as a Boolean and is a
  reserved word. Nothing in the corpus needs it. Method and factory parameters follow in two further
  steps. (2026-09-17)

- **The four definitions with compound or bounded type parameters re-canonicalize from the drake.**
  DomainTransform, TypeTransform, Holon and base/Coordinate now carry their header bounds and tuple
  derivation arguments as type-form trees, closing the type-form arc for everything with a `.drake`;
  their generated Scala is unchanged. (2026-09-17)

- **The parser trees the header's type parameters and a reference's arguments.** `type
  Transform(S <: DomainType, T) from Holon((S, T))` parses to type forms: the bound as a leaf with the
  parameter first, the tuple argument as an Objective, a bare variable as an Atomic string. The four
  src/main definitions carrying such parameters re-canonicalize from the drake next. (2026-09-17)

- **A type parameter is a JSON node, on the value-type terms.** `TypeName.typeParameters` is now a
  sequence of JSON nodes: a string is the authored text (the whole corpus today, bounds included), a
  tree will be a type form once the parser trees the header. TypeName's structural identity compares
  the nodes; the engine spells each for Scala at its render sites. The three parameterized factory
  types left as strings by the last sweep re-canonicalize. (2026-09-17)

- **The drake parser trees the four type forms.** A value-type slot now parses to a type-form tree —
  Atomic, Objective `(A, B)`, Parametric `F(A, B)` with `[T]` / `{T}` / `{K, V}` as Seq / Set / Map,
  Morphic `A -> B` grouping to the right — and the emitter and the engine render a tree back to the
  drake and Scala spellings. The corpus JSON is re-canonicalized from the drake in the same commit (37
  files across src/main, the mods actors and the scenario), with the three standing exceptions;
  `mut {T}` stays host text until `mut` moves to the element. (2026-09-17)

- **A `valueType` is a JSON node, on the same terms as a `value`.** The TypeElement family, Factory,
  Variable and Case now declare `valueType Json`: a string is the type's authored text (the whole corpus
  today), an object will be a type-form tree once the drake parser trees the four forms. Every consumer
  reads it through `TypeForm.text`; the engine spells it for the target once, at the generate entry.
  No definition and no generated line moved except the family's own. (2026-09-16)

- **The JSON corpus is re-canonicalized from the drake.** Every definition with a `.drake` now carries
  the JSON `Drake.parse` reads from it (40 files rewritten through `DrakeCLI parse`, 62 already
  identical), so the host-opaque strings the carrier held for calls are trees. Three definitions stay
  as they were, for stated reasons: BodyElement and ActorAspect (authored-ahead aspects) and
  format/json/Value (Haskell-form lambdas and conditionals the parser does not yet tree, GitHub #61).
  Two factory defaults move from `Seq()` to `Seq.empty` in the generated Scala, closing the
  empty-collection spelling loss. (2026-09-16)

- **A call is `f(a, b)`, positional then `name:value`; the `parameters`/`par` call form retires.**
  An application on the drake surface is one glued token, written as every reader expects and parsed by
  splitting it at depth-0 parentheses, commas and dots — a chain is the nested spine inside it, a
  head-less group with a comma is a tuple. Gone with it: `<fn> parameters` and its `par` lines,
  `par = <name>`, `.member parameters` chain continuations, and the `[ ]` an application wore as an
  argument or a `++` operand; `=` is no longer reserved. A parameter named twice is a parse error.
  Thirteen corpus files converted, JSON and Scala unchanged; because every parenthesised call now
  trees, the parse test's report-only loss count rises until the JSON corpus is re-canonicalized from
  the drake (next). (2026-09-16)

- **A dyn's result is its body element named `value`, and the `=` marker is retired.** A block dyn now
  reads `dyn name Type [ parameters … body … ]`, the `body` head following `parameters` exactly as a
  factory's does, and its result is the statement `fix value Type expr` inside that body — the same
  convention a factory body already uses to set an instance's `value`, found by name rather than by
  position. Case branches carry their result the same way. The `= expr` result line, a body-syntax
  exception for one kind, is gone from the surface and from the parser: twenty results in seven
  definitions converted, and every generated Scala file is unchanged, since the projection writes the
  same block with the `value` element as its final expression.

- **A transform domain is a domain of transform types, and its source is `TypeDefinition`.**
  `GenDrake` and `GenScala` no longer carry a `generator` function global: a transform domain's
  members are the types that transform, each deriving a type on the target side and taking a
  `TypeDefinition`, and the domain owns no function of its own. Their `source` is `TypeDefinition`,
  the type every member takes, rather than the `Draco` domain; `target` is unchanged. `gendrake.Emit`
  calls `Drake.emit` directly, and the CLI's `generate` and `drake` commands call `DracoGenerator.generate`
  and `Drake.emit` directly instead of through the globals. `GenDrakeTest` is unchanged, 91 of 91.

- **`Emission` is the super-domain's product, and the receiver matches it.**
  `draco.generator.Emission from Primal(String)` — the rendered text of a definition, whatever the
  target — replaces `gendrake.Emission from Surface`. It takes its value as a parameter and calls
  nothing, so the neutral tier names no target type and no target conversion. `generator.SurfaceReceived`
  is now `EmissionReceived` and matches `Emission`; `gendrake.Emit` builds the product from its domain's
  `generator` global — `Emission(GenDrake.generator(definition))`, the first bracketed nested argument
  authored in `src/main`, carried as a tree — and `Emitter`'s received list is typed by it.
  `draketarget.Surface` stays as the target's own type, produced by nothing yet. `GenDrakeTest` is the
  same gate with the names moved. First of the three realignments to the transform refinement of
  2026-09-09; `Emit` moving to the super-domain and `generate` on `Generator(T)` follow.

- **`GenDrake` runs.** The first generator transform fires as rules: `gendrake.Emit` matches a
  `TypeDefinition` in working memory and inserts an `Emission`; `generator.SurfaceReceived` — in the
  super-domain, so every target's product arrives at one place — gives the inserted `Surface` its
  working-memory node and hands it to whoever set "received" on the session; `gendrake.Emitter` is
  the actor, `messageType TypeDefinition`, whose Knowledge is assembled from its domain chain (its own
  `Emit`, its super's `SurfaceReceived`). `GenDrakeTest` inserts every `src/main` definition, fires,
  and asserts the received surfaces ARE the corpus's `.drake` files, whitespace-normalized — the
  rule-driven path against the files the hand-written emitter is pinned to, with the two files
  authored ahead of the emitter left out. `DracoGenerator` and `Drake.emit` are unchanged: the rules
  wrap the conversion, which wraps the engine; what changed is that a definition now crosses a
  transform domain through working memory and comes out the other side as its surface.

- **`DrakeTarget` has a value type, and `GenDrake` has its first leaf conversion.**
  `draco.draketarget.Surface from Primal(String)` — the drake surface of a definition, the thing a
  morphism into `DrakeTarget` produces; and `draco.gendrake.Emission from Surface`, a factory taking a
  `TypeDefinition` whose body is `Drake.emit` of it — the transform's one member, in the shape the
  forest's `Potency` has: derives a type in `target`, takes a parameter typed in `source`. Both
  drake-first. Found on the way: the projection quotes ANY expression tree in a `String`-typed slot
  (`defaultInitializer`), so a computed string cannot yet be authored in tree form; `Emission`'s body
  is the opaque call, which is also what `Drake.parse` produces for it.

- **The generator domains exist as structure.** Source code generation is a cross-domain transform:
  `draco.Generator(T)` is the transform from `Draco` to a target `T`, a definition-backed root type;
  `draco.generator.Generator` — no longer parameterized, no longer carrying a function — is the
  super-domain of every generator transform, with `carrier` still under it; `draco.genscala.GenScala
  from Generator(ScalaTarget)` and `draco.gendrake.GenDrake from Generator(DrakeTarget)` are the two
  transforms, peer packages under `draco` with `source draco Draco`, their `target`, and `super
  draco generator Generator`; `draco.draketarget.DrakeTarget from Target` is the emission side of the
  definition language, beside `draco.drake.Drake from Source`. The engine's two faces moved: `GenScala`
  holds `generator = DracoGenerator.generate`, `GenDrake` holds `generator = Drake.emit`, and
  `ScalaTarget` and `Drake` no longer carry them; `CLI` points at the new homes. Every member list is
  empty — nothing executes through the structure yet. A transform domain's `source` / `target` /
  `super` packages were already imported by the projection, which is what lets `Generator(ScalaTarget)`
  resolve across packages without the surface naming a package inside the parentheses.

- **The hand-written engine is `draco.DracoGenerator`, renamed from `draco.Generator`.** Same object,
  same behaviour, 32 files repointed; `GeneratorCLI` and `bin/draco-gen` keep their names. The rename
  frees `draco.Generator` for the definition-backed `type Generator(T)` — the transform from Draco to a
  target `T` that each generator sub-domain (`draco.genscala.GenScala from Generator(ScalaTarget)`)
  will derive — which would otherwise have collided with the engine in the same package.

- **`super` projects: an actor's Knowledge now draws on its super-domain's rules.** `actorKnowledge`
  read only the actor's own domain, so a transform rule owned by the root spanning two message domains
  reached neither side's actor — which compiled, ran, and matched nothing, with no error to show for
  it. It now walks the `superDomain` chain (cycle-guarded) and spells each rule package-relative. This
  is also what puts the transform rules in ONE knowledge, which is what the engine's fact resolution
  requires.

- **A derivation reference is qualified when a bare one would not reach it** — `Generator.derivationRef`
  formerly qualified a parent only when it shared the declaring type's own simple name. Two wildcard
  imports holding the same simple name make the reference ambiguous instead, which is the ordinary case
  for a transform domain deriving across packages. The pinned corpus is unchanged.

- **A unit type derives a codec** — `codecDeclaration` no longer requires a type to declare elements of
  its own. A type whose factory parameters all delegate to a parent's fields — `Meters` on `Distance`,
  `Micromolar` on `Primal(Double)` — has its parent's structure exactly, so it has its parent's
  projection; the derivation identifies a conversion formula rather than morphing the type. Without
  this, no message type holding a named primitive could derive a codec. `Type`, `Meters`, `Radians` and
  `format/json/Value` gain one.

- **An actor's message type is carried by its aspect, not by an `Actor(T)` derivation** — ten example
  actors moved off the transitional derivation onto `actorAspect.messageType`, leaving `derivation`
  to mean data inheritance and nothing else. A role's parameter was previously an edge in the same
  graph that answers "is this type substitutable for that one", and every rule- and codec-aspect type
  in the corpus already avoided that; actors were the last exception. `messageType` also became an
  ordinary package-carrying reference — bare in the actor's own package, qualified elsewhere
  (`messageType draco format json JSON`) — where the surface previously dropped the package
  entirely, and the Scala target now spells it package-relative rather than always fully qualified.

- **A derivation on a type outside draco is written as a type expression** — `Dictionary`
  now reads `from {K, V}` on its DRAKE surface instead of `from Map(K, V) DracoType`, the
  same notation its own `kvMap` element already used. A reference with no package names a
  type outside every draco domain, and is spelled by its operator rather than by its host
  name; a bare name still means the referring type's own package. This closed the last
  round-trip loss on the surface, so `DrakeParseTest` now verifies reference packages
  outright rather than normalizing them away before comparing.

- **The universal root is appended, not substituted** — `TypeLoader.rooted` gives
  `DracoType` to any definition carrying no draco-domain parent, where it previously did so
  only when the derivation was empty. `Dictionary` was the sole type in either corpus that
  had to spell `DracoType` by hand, to compensate for its map parent lying outside draco's
  graph; it no longer does. With one straggler in the example domains stripped alongside it
  (`domains/world/Cartesian`), no definition in either corpus names the root.

### Fixed

- **`Drake.emit` crashed on a chain based on a niladic call.** `unfoldChain` assumed the receiver
  application's function is a `.`-path, so `ctx.getRuntime().get(…)` walked into `empty.head`. Such an
  application is the chain's base receiver and now writes its own `parameters`, empty list included.

- **A `loc` in a rule action lost its binding.** `Generator.actionBody` had no `Local` case, so the
  initializer emitted as a bare statement and every later reference to the name dangled. `factoryBody`
  and `actorActionBody` already handled it. Neither this nor the emitter crash was reachable while
  values were carried as host-opaque Scala rather than written on drake's application surface.

### Build

- **The release workflow checks itself before it publishes** — a tag push now verifies
  that the tag matches `build.sbt`'s version and that
  `draco-git-record/release-notes-<tag>.md` exists, both before anything expensive runs,
  and fails rather than publishing a release with no artifact attached. The written notes
  become the release body directly, with GitHub's commit list appended, so no manual
  `gh release edit` step is needed. Previously nothing checked that the tag, the version
  stamped into the jar, and the notes agreed — a tag pushed against a stale `build.sbt`
  would have published a jar named for the previous version.

- **CI off deprecated runtimes** — sbt is installed by the official `sbt/setup-sbt` action
  rather than a hand-rolled apt repository add using `apt-key`, which is deprecated and
  removed on current runner images; `checkout`, `setup-java` and `action-gh-release` moved
  to majors that are off the deprecated Node 20 action runtime.

---

## [2.0.0-alpha.6] - 2026-08-17

Since alpha.5 (2026-06-03). **DRAKE** — draco's own definition language — arrived complete
with a specification, an emitter, a parser and round-trip gates; element values became
normative expression trees; type loading moved off the Generator onto `TypeLoader` and an
explicit `DefinitionPath`; the framework began validating its own foundation through its
own rule engine; and YAML was retired as a definition language. Covers dev-journal
chapters 41–73 and 37 git-records.

### Added

- **DRAKE, the definition surface** — a whitespace-insignificant notation carried in an
  `X.drake` file beside every `X.json`, specified in `src/main/resources/draco/drake.dlt`.
  `Drake.emit` and `Drake.parse` are mutual inverses; `draco.DrakeCLI` offers
  `emit | parse | check`. Three local bracket rules (name lists always, keyword blocks
  never, openers bracket themselves), references bare in their own package and qualified
  elsewhere, and one arrow token for both function types and function values. Gated by
  `DrakeGenTest` (emission) and `DrakeParseTest` (both directions, 91 definitions across
  two corpora). Residual round-trip loss is measured rather than assumed: 16 fields, each
  with an owning issue.

- **Expression trees** — `TypeElement.value` changed from a string to a JSON node, so a
  value is either host-opaque source text or a normative `{op: [operands]}` tree (`.`,
  `()`, `->`, `\`, `if`, `(,)`, `=`). Rule conditions and action bodies are trees, which
  is what lets a target other than Scala read them.

- **`CodecAspect`** — a fifth aspect carrying the discriminator a closed family encodes
  its variant under. `TypeDefinition`'s own codec now derives rather than being
  hand-authored.

- **`Local`** — an eleventh `TypeElement` kind, for a binding local to a body.

- **`draco.format` domain** with `json` and `xml` sub-domains. `Value` moved out of the
  core into `format`, parameterized by payload format (`Value[F]`), with the JSON
  realization carrying the circe fold.

- **`TypeLoader` and `DefinitionPath`** — loading left the Generator. `TypeLoader` owns
  the single path from a `TypeName` to a definition; `DefinitionPath` holds its roots
  **explicitly** and resolves **unique-or-error** — a name found at more than one root is
  an error, not a search-order accident. The default derives roots from the host
  environment, but a path can be constructed from given roots with no host mechanism,
  which is what makes the concept meaningful in a target that has none.

- **Foundation self-validation** — `SelfDeclaration`, `DerivationResolvable` and
  `Completeness` rules with a `CollectProblems` sink, fired by the `Draco` domain acting
  as a definition-backed actor over its own dictionary. The framework validates itself
  through the rule engine it ships.

- **Aspect composition** — a type carrying two or more role aspects emits every present
  aspect's block rather than picking a winner. `Draco` itself is domain ⊕ actor.

- **`Assembly` and `Binding`** — an actor group expressed as pure data (members, bindings,
  entry point, all by `TypeName`), with a validator and one generic spawner.

- **Capability domains** — `draco.rete`, `draco.drake`, `draco.generator`,
  `draco.scalatarget`, naming the vocabularies the framework had previously borrowed
  directly from host libraries.

- **Media example domains** — `World` with `Aerial` / `Terrestrial` / `Marine` /
  `Ethereal` / `Sentient`, demonstrating the first meaning-preserving cross-domain
  transform, with a message crossing domains and its meaning checked at the sink.

- **Structural `TypeName` identity** (#37) — two names with the same content are the same
  name. Type parameters are part of that identity, which is what distinguishes an abstract
  name from a concrete one.

- **`Map` as a neutral type expression** — `{K, V}` in both the definition and the
  surface, with the Scala spelling `Map[K, V]` produced by the target alone. The first
  type constructor moved out of the host's vocabulary; the pattern the rest will follow.

### Changed

- **Uniform root meaning** (#38, closed by inversion) — an absent derivation on a loaded
  definition *means* derives-`DracoType`. 27 redundant explicit sole-`[DracoType]`
  derivations were stripped from the corpus with byte-identical output.

- **Role is presence, not name** — rule-ness and actor-ness come from the corresponding
  aspect being populated. The `.rule` / `.actor` filename suffixes and the `Rule` /
  `Actor` class-name suffixes are gone (#40); every definition is a bare `<TypeName>.json`
  and projects to a bare name.

- **`RuleAspect` restructured** — the rule's variables and conditions live inside
  `pattern`; the never-wired `values` field was retired. A condition's parameters are now
  **derived** at emission from the expression it mentions, rather than stored.

- **Actor lifecycle** — the aspect carries `messageType` plus `start` / `message` /
  `signal`; actor-ness rests on the aspect alone rather than on a derivation.

- **`Egocentric` → `Sentient`, reparented to `World`** — the perspective frame was renamed and pulled out of the (now-deleted) reference-frame family to become a `World` subdomain (`trait Sentient extends World`), a media peer of Aerial/Terrestrial/Marine/Ethereal. Relocated from `src/test/.../domains/egocentric/` to `src/mods/.../domains/sentient/`; its six Egocentric↔{Geo,Helio,Galacto} transforms were deleted (it now crosses through the `Observable` world-fact rather than the `DomainTransform` matrix). `WorldHierarchyTest` asserts `Sentient <:< World`. Covers dev-journal chapter 47.

### Removed

- **Reference-frame example domains** — `Cosmocentric` and the `Geocentric` / `Heliocentric` / `Galactocentric` peer frames, their leaves, the surviving transform matrix, and `domains.DomainsGenTest` were deleted: a significant maintenance surface with minimal return. Closed issues #2/#3/#4/#7 (now moot); #5/#19/#25 stay open, retargeted at the surviving `Sentient` types. World's `geocentric`/`heliocentric` are coordinate-frame field names on `Observable`/`Cartesian` and are unaffected.

- **YAML as a definition language** — the `draco.language` domain, the `.yaml` companion
  files, the `circe-yaml` dependency, and the `bin/draco-gen from-yaml` / `to-yaml`
  subcommands. DRAKE replaced it as the authoring surface; JSON remains the sole normative
  form and the only path the runtime loads. `draco.format.yaml.Yaml` survives as a
  *message* format, which is a different concern.

- **The Definition-alias triad** — `DomainDefinition`, `RuleDefinition` and
  `ActorDefinition` dissolved into `TypeDefinition`.

### Documentation

- **`DRACO.md` rewritten and verified against the tree** — it had described an
  architecture that no longer existed (an `*Instance` trait family appearing 26 times in
  the file and zero times in source). It is now agent operating rules plus a compact
  verified orientation, and it states which neighbouring documents are unreliable.

- **`README.md` rewritten in draco's own vocabulary** rather than the Scala target's, with
  a *Language-specific residues* table naming the eight places a host term still leaks and
  what neutral would look like in each.

- **`GETTING_STARTED.md` split per target** — `GETTING_STARTED_TARGET_SCALA.md` (realized)
  beside `_HASKELL` and `_TYPESCRIPT` stubs, sharing one structure. Only the toolchain,
  the projection command, running the result, and the command set are target-specific;
  the authoring loop is not.

---

## [2.0.0-alpha.5] - 2026-06-03

The first `src/mods` usability/scalability stand-in. `DomainBuilder` makes a domain dictionary buildable, validatable, and generatable from JSON alone; its rigorous `validate` over the four endogenous domains drove `Generator`/`GeneratorCLI` out of the JSON-backed type system into a root-compiled `src/mods/scala/draco` staging tier; and the toolchain moved to sbt 1.12.9. Covers dev-journal chapter 40.

### Added

- **`draco.DomainBuilder`** (`src/mods/scala/draco/`) — First `src/mods` usability/scalability stand-in for an under-development core capability: comprehensively build a domain dictionary from JSON, stand up a *populated* concrete instance, validate it, and generate code. Public-API-only (no new deps). Functions: `define` (loads a domain plus every member's full `TypeDefinition` — the non-hollow counterpart to `TypeDictionary.apply`), `dictionary`, `validate` (self-declaration + completeness + derivation resolvability), `generate` (skeleton-tolerant). Tested by `DomainBuilderTest` over Draco/Base/Primes/Language.

- **`src/mods/scala/draco` staging tier** — A second mods compilation track: this directory is compiled *into* `root` (via `Compile / unmanagedSourceDirectories`), so hand-written Scala there ships in the draco jar, is conflict-checked against `src/main/scala/draco` as same-package/same-project, and is testable from `src/test` with no cross-project cycle. The `mods` subproject is scoped to `scala/scripts`. Documented in `src/mods/README.md`.

### Changed

- **`Generator` and `GeneratorCLI` relocated to `src/mods/scala/draco/`** — The hand-written engine and its CLI move out of `src/main/scala/draco/` (still compiled into root via `unmanagedSourceDirectories`, so all ~50 `Generator.loadType` callers are unchanged and `draco.Generator` stays in the jar). `Generator` is removed from `Draco.json` / `Draco.scala` `elementTypeNames` — it is infrastructure, not a JSON-backed domain member. Establishes `src/mods/scala/draco/` as "hand-written Scala in the jar, outside the JSON type system" (stand-ins + permanent engine code), enforcing the invariant that a declared Draco domain member is JSON-backed (what `DomainBuilder.validate` checks).

### Build

- **sbt 1.7.3 → 1.12.9** — `project/build.properties` bumped to the current sbt 1.x. This required **removing** the build's `managedScalaInstance := false` setting and both hand-supplied `scala-tool` configurations (root + `mods`): sbt 1.12's Zinc loads the compiler bridge via the `CompilerInterface2` `ServiceLoader`, which the manual bridge setup couldn't satisfy (`ServiceConfigurationError: ... CompilerBridge Unable to get public no-arg constructor`). Letting sbt auto-manage the Scala instance resolves the matching `2.13.16` bridge correctly. `jline` (a REPL runtime dependency, previously only in the scala-tool config) is now a normal `libraryDependencies` entry.

---

## [2.0.0-alpha.4] - 2026-05-29

The JSON-normative release: JSON is the sole runtime load path, the entire `src/main/scala/draco/` package is byte-equivalent to Generator output, and the user-facing tooling (`bin/draco-gen`, `bin/draco-sc`, `src/mods`) and README are brought current. Covers dev-journal chapters 37–39.

### Added

- **`TypeElement.value` field** — A `Fixed` element (default `""`) so default-bearing elements survive a YAML→JSON round-trip without their defaults being stripped. The trait carries `lazy val value: String = ""`; the encoder emits `value` when non-empty (closes #28, #18).

- **`bin/draco-gen from-yaml` / `to-yaml`** — Convert between a JSON definition and its human-authoring YAML twin, with git-aware safety (a conversion refuses to clobber dirty/untracked work without `--force`).

- **`bin/draco-gen discover` / `verify`** — `verify <domain-json>` checks a domain's `elementTypeNames` against its package siblings on disk (exits non-zero on drift); `discover <domain-json> [--force]` rewrites the list from directory contents, sorted types → rules → actors (closes #9).

- **`bin/draco-sc` + `src/mods/scala/scripts/`** — A scala-cli script runner over the assembled draco jar, plus the first script batch: `list-domain`, `list-domains`, `who-extends`, `diff-type` (joining `inspect-type`, `derivation-chain`). For runtime queries a jar-only user would otherwise need a test for.

- **Getting Started walkthrough (README)** — A minimal define-JSON → generate → register → use → verify loop, seeded for later expansion.

### Changed

- **JSON-normative load path** — `Generator` loading is JSON-only: `tryLoad` does a single JSON lookup, `loadFromResource` lost its YAML branch, and `resourcePath` no longer takes an extension parameter. YAML is a human-authoring stand-in visible only to `from-yaml` / `to-yaml`, never to the loader.

- **`DracoGenTest.comparisonOnlyExcluded` → `Map.empty`** — The last four hand-customized type declarations (`Accumulator`, `Numbers`, `Primes`, `YAML`) were re-expressed in generator-canonical form, so every file under `src/main/scala/draco/` is now byte-equivalent to Generator emission. `Generator` gained targeted `import scala.collection.mutable` emission when any `valueType` contains `mutable.` (closes #29).

- **`DracoType` derivation declared on `CLI` / `REPL` / `Value` / `Unit`** — First PoC batch of the canonicalization umbrella: each gains `dracoAspect.derivation: [DracoType]` in JSON, regenerated to match. `who-extends DracoType` coverage rose 44 → 48 (#38, 4 of 12).

- **`src/mods/` layer policy** — Codified as a permanent third source tier for speculative outer layers (`draco.dreams`, `draco.dreams.orion`); `mods → main` references allowed, `main → mods` forbidden.

- **README.md** — Full rewrite (+319 / −200) aligning it with the post-alpha.3 architecture: DracoType-as-root, the companion-val convention, aspect blocks, the four endogenous domains as the example backbone, the 5-way Generator dispatch, JSON-normative policy, and the current tooling.

- **`build.sbt`** — Version `2.0.0-alpha.3` → `2.0.0-alpha.4`.

### Fixed

- **Codec asymmetry** — Defaults were silently stripped on YAML→JSON round-trip because `TypeElement` omitted `value` from its encoded form (closes #28, #18; root cause shared with #29).

- **`TypeName` reference-equality** — `TypeName` has no structural `equals`/`hashCode`, so `apply`-produced instances compared unequal by reference and `domainAspect.typeName == typeName` was always false. Worked around with `.namePath == .namePath` in five sites (`GeneratorCLI` + mods scripts); structural-equality root fix tracked in #37.

- **`inspect-type` / `derivation-chain` null check** — The `td == TypeDefinition.Null` guard never fired (`loadType` returns a typeName-only placeholder, not `Null` on miss); replaced with aspect-emptiness detection. Also removed a stale `PrimeOrdinal` entry from `Primes.json` surfaced by `verify`.

### Removed

- **`YamlToJsonBootstrap.scala`** — One-shot bootstrap superseded by the `bin/draco-gen from-yaml` CLI.

---

## [2.0.0-alpha.3] - 2026-05-17

The architectural-consolidation release. `DracoType` becomes the universal root, the type system is reorganized into aspect blocks, and the whole `draco.*` package becomes generatable from — and byte-equivalent to — its JSON. Several scaffolding types from the alpha.2 era are eliminated. Covers dev-journal chapters 20–36. Closes #1, #6, #8, #17, #24, #26, #27.

### Added

- **`draco.Holon[T <: Product]`** — Perspective marker onto composite structure; an axis distinct from `Primal[T]` (value). Now `extends DracoType`.

- **Aspect blocks** — `TypeDefinition` reorganized to extend a new `Aspects` parent carrying four sub-aspects: `DracoAspect` (shared structure), `DomainAspect` (membership), `RuleAspect` (rule LHS/RHS), `ActorAspect` (handlers). Each is itself a `DracoType` with its own JSON definition.

- **`DomainAspect.typeName`** — Every type declares its containing domain: a self-loop means the type *is* a domain, a container-pointer means it is a leaf. The universal domain-vs-leaf discriminator, replacing package-scan heuristics.

- **`isLeaf` predicate + flat dispatcher** — `Generator.generate` restructured into an explicit `isRule` / `isDomain` / `isObjectOnly` / `isLeaf` / `isActor` table with an exhaustivity guard (closes #24, #27).

- **`TypeTransform[S, T]` and `DomainTransform[S, T]`** — The overloaded `Transform[S, T]` split into a type-to-type and a domain-to-domain transform; both `extend Holon[(S, T)]`.

- **`draco.language` sub-domain + YAML authoring** — `Language` and `YAML` types; YAML promoted to a human-authoring surface alongside the canonical JSON.

- **`draco.GeneratorCLI` + `bin/draco-gen`** — Bash-invocable Generator CLI in the sbt-assembly fat JAR (`generate` / `compile` / `compile-multi` / `inspect`).

- **`src/mods/` source tier** — A third tier alongside `main` and `test`, with the script toolkit migrated in under an sbt `mods` subproject.

- **Reference-frame example domains (Increments A–C)** — Cosmocentric super-domain plus the Egocentric / Geocentric / Heliocentric / Galactocentric peer frames and the full 4×3 transform matrix, with `domains.DomainsGenTest` (renamed from `ReferenceFramesGenTest`). Retained under `src/test/` but de-prioritized as teaching material.

- **draco-dev-journal extraction tooling** — Scripts under `draco-dev-journal/tools/` that pull user↔assistant pairs from Claude Code session logs, match them against committed chapters, and surface gaps. Outputs are regenerable and gitignored.

- **GitHub Issues backlog** — Project backlog migrated from `MEMORY.md` to GitHub Issues with a label lifecycle (`roadmap` → `next-feature` → `priority-next`) and a tracking-issue pattern.

### Changed

- **`DracoType` as universal root** — Every type in `draco.*` extends `DracoType` and carries its own `typeDefinition`; the whole package is generatable from JSON.

- **Companion val collapse** — The per-companion `typeInstance` val became `dracoType` / `domainType` (plus `ruleType` / `actorType` where relevant). Companions drop `extends … with TypeInstance`.

- **Actors consolidated into `actorAspect`** — An actor is no longer a separate `.actor` sibling type; its behavior lives as the `actorAspect` block on its parent type's `TypeDefinition` (closes #8, #26).

- **`draco.base` canonicalization** — The seven base measurement types stripped of vestigial `name`/`description` metadata, leaving minimal self-describing types (closes #17).

- **Generator-canonical package** — `src/main/scala/draco/*` swept to be byte-equivalent to Generator emission; `DracoGenTest` walks the resource tree and compares per type.

### Fixed

- **`SourceContent` whitespace** — `sourceLines.mkString` → `mkString("\n")`; a latent bug masked while only JSON (whitespace-immaterial) was consumed, surfaced by the first YAML file read.

- **`PrimesRulesTest.indexDifference`** — Returns `List.empty` for lists with fewer than two elements instead of throwing on `tail of empty list`.

- **CI `release.yml`** — Adds an explicit sbt install step before the test/release phase, resolving a runner failure where sbt was unavailable.

### Removed

- **The `*Instance` trait family** — `TypeInstance`, `DomainInstance`, `RuleInstance`, `ActorInstance` dissolved into the companion-val convention.

- **`Extensible`** — Eliminated mid-sweep; all core traits chain to `DracoType` directly.

- **`Specifically[T]`** — Tag-style trait with no live use.

- **`draco.RuntimeCompiler`** — `compile` / `compileMulti` / `loadClass` migrated onto `Generator`; the standalone type and its test deleted.

- **Inline `TypeDefinition`s** — Removed from all remaining hand-written companions; definition data lives exclusively in JSON resources.

- **`draco.dreams.Transform`** — Obsolete runtime-only transform, superseded by the `Transform` split.

- **Hand-written example-domain test scaffolds** — `Alpha` / `Bravo` / `Charlie` / `Delta` / `DataModel` (and their actors/rules) removed; per-package generation walks now cover their round-trip semantics.

---

## [2.0.0-alpha.2] - 2026-03-31

### Changed

- **Generator owns all type loading** — Moved all type loading from `TypeDefinition.load` to Generator (`loadType`, `loadRuleType`, `loadActorType`, `loadAll`). `TypeDefinition.load` removed.

- **Auto-suffix naming convention** — Generator auto-appends "Rule" or "Actor" to generated type names based on file aspect (`.rule.json`, `.actor.json`). JSON `typeName` uses the base concept name only.

- **Rule type renames** — `AddNaturalSequence` → `AddNaturalSequenceRule`, `PrimesFromNaturalSequence` → `PrimesFromNaturalSequenceRule`, `RemoveCompositeNumbers` → `RemoveCompositeNumbersRule`, `AssembleResult` → `AssembleResultRule`.

- **Actor JSON renames** — `BravoActor.actor.json` → `Bravo.actor.json`, `DataModelActor.actor.json` → `DataModel.actor.json` (remove baked-in suffix from filenames).

- **Dev journal resequenced** — Chapters reordered into chronological order; added chapters 17-18.

### Removed

- **Inline JSON in rule Scala files** — Rules now load from `.rule.json` via `Generator.loadRuleType` instead of duplicating JSON inline.

- **TypeDefinition.load** — Replaced by Generator loading methods.

### Fixed

- **Int vs Integer in RemoveCompositeNumbers** — Evrete working memory uses boxed types; changed to `classOf[Integer]` instead of `classOf[Int]`.

---

## [2.0.0-alpha.1] - 2026-03-26

### Added

- **Extensible** — Non-parameterized structural root trait. Generator `typeExtends` convention: empty derivation → `extends Extensible`.

- **Specifically[T]** — Specialization trait extending `Extensible` with a type parameter, for deferred structural commitments.

- **TypeDefinition unification** — Dissolved `DomainDefinition`, `RuleDefinition`, and `ActorDefinition` into `TypeDefinition`. Ten new optional fields added: `elementTypeNames`, `source`, `target` (domain); `variables`, `conditions`, `values`, `pattern`, `action` (rule); `messageAction`, `signalAction` (actor). All default to empty/Null. `DomainType.domainDefinition`, `RuleType.ruleDefinition`, and `ActorType.actorDefinition` are now `TypeDefinition`-typed. The three definition source files and their JSON resource files have been deleted.

- **Generator detection-based dispatch** — `generate(td: TypeDefinition)` inspects content to determine generation mode: `isDomain` (elementTypeNames), `isRule` (variables), `isActor` (derivation). Replaces five overloads with two (`generate(td)` and `generate(tds: Seq[TypeDefinition])`).

- **Generate test pattern** — Output to `src/generated/scala/draco/<TypeName>.scala.generated` with diff comparison. `Generated.scala` alongside Main/Test for source/sink transitions.

- **superDomain field on TypeDefinition** — Supports domain inheritance hierarchy.

### Changed

- **TypeName simplified** — `aspects` field removed. `qualifiedName`, `aspectExtension`, `canonicalOrder` removed. Resource paths simplified to `/${namePackage}/${name}.json`.

- **Deferred factory defaults** — `pattern`, `action`, `messageAction`, `signalAction` defaults in `TypeDefinition.apply` use `null` with `override lazy val` resolution to avoid circular initialization in the self-describing type system.

### Removed

- **DomainDefinition** — Dissolved into `TypeDefinition`. Source file, JSON resource, and all references removed.
- **RuleDefinition** — Dissolved into `TypeDefinition`. Source file, JSON resource, and all references removed.
- **ActorDefinition** — Dissolved into `TypeDefinition`. Source file, JSON resource, and all references removed.
- **Generator overloads** — `generate(td, dd: DomainDefinition)`, `generate(td, ad: ActorDefinition)`, `generate(rd: RuleDefinition)` removed.

---

## [Previous - JSON Definitions, Generated Tests, External Imports]

### Added

- **Complete JSON definition files** — Every manually-written draco framework type now has a corresponding JSON definition file in `src/main/resources/draco/`. New files: DracoType, Primal, Type, TypeInstance, RuleType, RuleInstance, Main, Test. Populated previously empty files: Rule, Value, SourceContent, RuleDefinition, TypeDictionary. Added missing derivation to: ActorInstance, DomainInstance, ActorDefinition, DomainDefinition (→ TypeInstance), TypeElement (→ Primal[String]).

- **GeneratorDefinitionToSourceTest** — 28 generate tests covering all draco framework types: core hierarchy (DracoType, Primal, Type, TypeInstance), domain types, rule types, actor types, infrastructure types, and the TypeElement sealed hierarchy (multi-type generation). Tests generate source, write to `generated.draco` package, and compile-check.

- **Generated output in `generated.draco` package** — Generated Scala files written to `src/test/scala/generated/draco/*.scala` with `package generated.draco`. Coexists with real framework types without shadowing. Replaces old `.generated.scala.txt` approach.

- **External type import detection** — Generator automatically detects external types (URI, URL, BufferedSource, KnowledgeService, Consumer, Knowledge, RhsContext) referenced in elements/factory/globalElements and emits appropriate import statements.

- **Parameterized Null instances** — `nullInstance` now uses `wildcardTypeName` for parameterized types (e.g., `lazy val Null: Actor[_] = apply[Nothing]()`) instead of unparameterized type name.

### Changed

- **TypeName `typeParameters` field** — Primal, Type, and Rule Scala sources updated to use proper `typeParameters = Seq("T")` instead of embedding `[T]` in the name string.

- **`typeDefinitionLoad` fully qualified** — Generator now emits `draco.TypeDefinition.load(...)` instead of `TypeDefinition.load(...)`, enabling generated code to work in any package (including `generated.draco`).

- **`typeExtends` no longer defaults to `extends TypeInstance`** — Empty derivation produces no extends clause (DracoType is the root). Types that previously relied on the implicit default now have explicit derivation in their JSON definitions.

- **`typeImports` signature** — Changed from `(namePackage, hasCodec, instanceType)` to `(td, hasCodec, instanceType)` to enable external import detection from the TypeDefinition.

- **Codec generation guard** — Simple codecs (Pattern 1) only generated when factory parameters are a subset of declared trait elements, preventing invalid field access in encoder/decoder.

- **TypeDictionary derivation** — Fixed stale `namePackage` (`org.nexonix.domains` → `draco`) and updated to use `typeParameters` field instead of embedded `[TypeName,TypeDefinition]`.

### Removed

- **Stale JSON files** — Deleted `RuleActorBehavior.json` and `RuleSet.json` (no corresponding Scala source).
- **Old generated files** — Removed all `*.generated.scala.txt` files, replaced by `generated/draco/*.scala`.

---

## [Previous - DomainDefinition, Rule Generation, Actor System]

### Added

- **DomainDefinition** — Replaced `DomainName` with `DomainDefinition`, a richer domain descriptor with `typeName`, `elementTypeNames`, `superdomain`, `source`, and `sink` fields. Makes domain definitions consistent with `RuleDefinition`. The `source`/`sink` fields formalize Update (endomorphism: source == sink) and Transform (source != sink) domain patterns. JSON backward compatible — existing `DomainName` JSON deserializes via defaulted `Option` fields.

- **DomainInstance generation** — New `generate(td: TypeDefinition, dd: DomainDefinition)` overload in Generator produces DomainInstance companion objects matching the hand-written Primes pattern. Includes `domainInstanceLiteral` and `domainGlobal` helpers.

- **nullValueFor helper** — Generator now produces type-appropriate null-equivalent values ("" for String, Seq.empty for Seq, 0 for Int, false for Boolean, etc.) instead of `null.asInstanceOf[T]` when generating Null instances.

- **Rule import generation** — `ruleImports(namePackage)` auto-generates package hierarchy imports (e.g., `import draco._`, `import draco.primes._`), always includes `import draco._`, plus framework imports for Circe, Evrete, and `java.util.function.Consumer`.

- **README.md** — Comprehensive project documentation covering architecture, type system, domains, rules, actors, code generation, semantic preservation, and current feature status.

### Changed

- **factoryBody** — Now takes `Factory` instead of `Seq[Parameter]`. When `factory.body` is non-empty, uses body elements directly as overrides. When empty, falls back to parameter-derived behavior.

- **nullInstance** — Now takes `Factory` as additional parameter. When a factory exists, generates Null via `apply()` with null-equivalent args. Falls back to null-cast only when no factory is present.

- **Generated rule vals** — `ruleDefinition`, `action`, and `pattern` in generated rule companions are now `private lazy val` instead of `private val` (required for DelayedInit compatibility).

- **Generated rule types** — `Consumer[RhsContext]` and `Consumer[Knowledge]` now use short names (imported) instead of fully qualified types in generated rule source.

- **Generated rule ruleDefinition** — Now uses embedded JSON parsed via `parser.parse(...)` instead of `RuleDefinition.Null` placeholder.

### Fixed

- **RuleDefinition encoder/decoder** — Changed from `implicit val` to `implicit lazy val` to fix DelayedInit null when accessed from tests.

- **Value encoder/decoder** — Same fix: `implicit val` to `implicit lazy val`.

- **RuleDefinition decoder** — Fixed `_pattern` field reading from wrong JSON field (`"action"` instead of `"pattern"`), which caused decode failure returning Left.

- **PrimesRulesTest rule registration** — Tests now call `ruleInstance.pattern.accept(knowledge)` instead of just accessing `ruleInstance.pattern`, which never registered the rules with the knowledge base.

- **Generated rule files** — All three primes rules (PrimesFromNaturalSequence, AddNaturalSequence, RemoveCompositeNumbers) updated with `private lazy val` for ruleDefinition/action/pattern.

## [Previous]

### Added

- **Factory type** - New `Factory` subtype of `BodyElement` combining `parameters` and `body` fields for type construction. Used in `TypeDefinition` instead of separate parameters/body fields.

- **Monadic type** - New `Monadic` subtype of `BodyElement` for side-effecting statements that don't require names. Always has `valueType = "Unit"`. Simplifies rule action bodies by eliminating artificial variable names for effectful operations.

- **globalElements field** - Added `globalElements: Seq[BodyElement]` to `TypeDefinition` for declaring members in companion objects.

- **JSON field elision** - Encoders/decoders for all draco types now elide empty fields from JSON output and handle missing fields gracefully on decode:
  - `TypeElement` - elides empty `name`, `valueType`, `value`, `parameters`, `body`
  - `TypeDefinition` - elides empty `modules`, `derivation`, `elements`, `factory`, `globalElements`, `rules`
  - `RuleDefinition` - elides empty `variables`, `conditions`, `values`, `action`
  - `TypeName` - elides empty `namePackage`, `parent`
  - `Value` - elides empty `name`, `pathElements`
  - `DomainDefinition` - elides empty `elementTypeNames`, `superdomain`, `source`, `sink`

### Changed

- **TypeDefinition field renames**:
  - `moduleElements` → `modules`
  - `derivesFrom` → `derivation`

- **Dynamic type** - Now uses `parameters` and `body` fields instead of `value` for method definitions with parameters.

- **Rule trait** - Split `rule: Knowledge => Unit` into two separate concerns:
  - `pattern: Knowledge => Unit` - for matching/binding
  - `action: RhsContext => Unit` - for execution

- **Generator improvements**:
  - Generates separate `action` and `pattern` vals instead of single `rule`
  - Condition functions declared before they are referenced in `.where()` clauses
  - Uses fully qualified class names in generated code (no import statements)
  - Uses `java.util.function.Consumer[org.evrete.api.RhsContext]` for action type to match Evrete's Java API
  - Condition functions in `.where()` use fully qualified class reference for Evrete's runtime compilation

- **RuleDefinition encoder** - Fixed field name inconsistency: encoder now uses `"typeName"` instead of `"name"` to match decoder.

### Fixed

- **Rule.apply** - Now correctly returns a `Rule` instance instead of `Unit`.

- **Evrete integration** - Condition functions now work with Evrete's runtime Java compilation by using fully qualified class names in `.where()` expressions.

### Removed

- **@static annotation** - Removed from generated condition functions. Scala 2.13 companion object methods provide static forwarders that are accessible from Java.

- **Import statements in generated rules** - All type references in generated rule code now use fully qualified names.

## Notes

This changelog summarizes changes made with Claude Code assistance. The project uses:
- Scala 2.13
- Evrete rules engine
- Apache Pekko actors
- Circe for JSON serialization
