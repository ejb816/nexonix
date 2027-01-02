# DRACO.md

Shared operating rules for Claude Code and Codex in this repository. `CLAUDE.md` and
`AGENTS.md` are symlinks to this file. Read `DEVELOPMENT_HANDOFF.md` when resuming work
or transferring development between agents; the bidirectional protocol is in section 7.

**The architecture baseline was audited on 2026-08-15; later verified updates are dated below.** The previous
version of this file described an architecture that had not existed for months — the
`*Instance` triad, `typeInstance` vals, `TypeElement extends Primal[String]`, Generator
owning type loading. It steered sessions wrong for as long as it stood. If you find a
statement here contradicted by the code, **the code is right and this file is a bug** —
fix it in the same commit as the work that exposed it.

---

## 1. Operating rules

These are the rules that do not change with the architecture. Read them first.

**Do not run sbt, git commit, or git push.** Dev compiles, commits, and pushes from the
IDE. Hand over a command block instead. `git status`, `git log`, `git show` and other
read-only git are fine.

**Development is on the `dev` branch; `main` receives only fast-forward merges from it (Dev, 2026-12-13).**
Snapshots, gates and commits happen on `dev`. The release commit (the one that takes `-SNAPSHOT` off `build.sbt`) lands
on `dev` after its gate; `dev` is fast-forwarded into `main` (`git merge --ff-only dev`), `main` is tagged, and the tag
starts the release workflow, which is tag-driven and branch-agnostic; the next snapshot bump goes on `dev`, never on
`main`. So `main` never takes a commit of its own and, from the next release on, always equals the last release (today it
stands at ccbe7ac, three documentation commits past `v0.1.0-beta.1`, reading `0.1.0-beta.2-SNAPSHOT`; nothing was reset).
Every handed-over push block is `git push origin dev` until a release. Dev created the branch on 2026-12-13
(`git switch -c dev main`, `git push -u origin dev`).

**A new GitHub issue requires Dev's explicit approval, every time.** When work is scoped
out, a decision is deferred, or a bug is noticed in passing, *surface it in conversation*
— batched and prioritised — and file only if Dev says so. Commenting on an existing issue
does not need approval. The backlog grows faster than it drains, and an unprompted issue
buries the few that matter.

**Issue tracking is part of each development increment (proposed by Codex on 2026-11-04 and approved in a
one-line batch; re-decided by Dev in this form on 2026-11-08).**
Before recommending an increment, inspect the owning GitHub issue and its current remaining scope,
compare it with the tree and recent verified work, and state the issue link in the recommendation.
If no existing issue fits, surface the gap to Dev; creating an issue still needs explicit approval.
Cite the owning issue in the git-record and change summary. A comment on the owning issue is written
when a thread closes or when Dev asks for one, NOT after every verified commit: the record and the
CHANGELOG already carry each commit, and a comment per commit is the model-authored tracker prose the
rule above guards against. Close or relabel only within Dev's authorization. Reassess the next
priority against the reconciled backlog rather than inheriting an old label. Keep suspended/deferred
work explicit. Historical model-authored proposals are evidence to re-examine, not new specifications
or implementation approval.

**Definitions move as a trio.** A type is three artifacts that must agree:
`src/main/resources/<pkg>/X.drake` (the Source — drake is the definition language),
`src/main/resources/<pkg>/X.json` (the normative form the drake parses to, a bootstrap carrier
and the only form loaded at runtime; re-canonicalized from the drake with `DrakeCLI parse` after
every parser step), `src/main/scala/<pkg>/X.scala` (generated). Change one, change all three, or a
gate fails. There is no partial edit.

**Every val in ANY object that extends `App` must be `lazy val` — the generated companions
AND the hand-written engine.** Scala 2 `App` uses `DelayedInit`, so eager `val` initializers are
deferred to `main()` and read as null across objects. This includes `typeDefinition`, the
kind-vals, `Null`, encoders/decoders, and any private val a lazy val references. `DracoGenerator`
itself extends `App`: a private lookup table added there as an eager `val` on 2026-09-11 failed
eleven tests on its first run. The one axiom exempt from it is `DracoType.typeDefinition`, which
does not extend `App`.

**Read the report-only numbers, not just pass/fail.** Several tests measure rather than
assert (PON discrepancies; drake surface losses, the example-domain generate map, the scenario round-trip and the parse-scope
hold-back did, until asserted). The PON pair stays a measurement by Dev's decision of 2026-11-03: PON development is SUSPENDED until Dev
explicitly resumes it for integration into the native `draco.primes.Primes` domain (it sits in `domains.pon.Pon` today);
do not assert, re-baseline or otherwise touch its tests or corpus. Two
real defects in one August session were caught only by reading a headline that moved —
new corpus data quietly adding to a known tail. See GitHub #62 for the enforced non-PON gates and the suspended remainder. A green
suite does not mean nothing regressed.

**The baselines, originating at `87a2bb9` (2026-08-31).** The current baseline is **1397 tests / 104 suites**, the direct run of 2027-01-01 for the drake REPL's first fact (record `git-record-2027-01-01-1627`; Dev's gate 1397 green on 2027-01-01, 104 suites, every headline identical to the direct run): `draco.drakerepl.Draft`, the drake text the acting user has had read so far, as typed, one definition per draft, its reading derived and never carried, listed by `DrakeREPL`; nine tests added (DraftTest's six, the 104th suite, and the three corpus gates of the one new mods definition); parse scope 139 + 71, surface losses 0 across 210 types, Uses 100, Definition 210 from 561 sections, Element 1338 (1627 lines), Expression 832, Slot 1316, TypeForm 2535, type leaves 1929, host text 21 of 4067, every other headline identical to the direct run of d216968's tree; its direct run 1397 / 105 including discovery, green on its first full run. Before it: **1388 tests / 103 suites**, the direct run of 2026-12-31 for the drake REPL's domain anchor (record `git-record-2026-12-31-1428`; Dev's gate 1388 green on 2026-12-31, 103 suites, every headline identical to the direct run; committed by Dev as d216968 on 2027-01-01, pushed, 093404f..d216968, 11 files): `draco.drakerepl.DrakeREPL`, an empty self-declaring domain staged in mods that derives `draco.REPL(L)` applied to `draco.drake.Drake`, not listed by Draco and not a canonical domain; GitHub #11 resumed by Dev on 2026-12-30 for the drake parser; nine tests added (DrakeREPLTest's six, the 103rd suite, and the three corpus gates of the one new mods definition); parse scope 139 + 70, surface losses 0 across 209 types, Definition 209 from 558 sections, TypeForm 2532, type leaves 1926, every other headline identical to the direct run of 093404f's tree; its direct run 1388 / 104 including discovery, green on its first full run. Before it: **1379 tests / 102 suites**, the direct run of 2026-12-29 for `draco.dreams.user.Changes` (record `git-record-2026-12-29-1019`; Dev's gate 1379 green on 2026-12-29, 102 suites, every headline identical to the direct run; committed by Dev as 093404f, pushed, a5df9cd..093404f, 15 files): what the difference between two ontologies asks of an archive, as data — `written`, the definitions the later one holds that the earlier does not or holds with a different drake surface, and `dereferenced`, the members the earlier one holds that the later no longer defines; no actor, no file; eleven tests added (ChangesTest's six, the 102nd suite, DreamsTest's two, the three corpus gates of the one new mods definition); parse scope 139 + 69, surface losses 0 across 208 types, Uses 99, Definition 208 from 556 sections, Element 1336 (1625 lines), Expression 831, Slot 1313, TypeForm 2529, type leaves 1923, host text 21 of 4066, every other headline identical to the direct run of bd12a87's tree; its direct run 1379 / 103 including discovery, green on its first full run. Before it: **1368 tests / 101 suites**, the direct run of 2026-12-28 for the ownership of the supplied Problem rules (record `git-record-2026-12-28-1751`; Dev's gate 1368 green on 2026-12-28, every headline identical to the direct run; committed by Dev as bd12a87, pushed, 738cbd3..bd12a87, 15 files): `draco.dreams.editor.ProblemRuleUnowned`, the Editor's third rule, in both knowledges, denying a message whose resulting ontology holds a bridge while a supplied pair's definition is not held in it as a rule; seven tests added (the three corpus gates of the one new mods definition, EditorTest's four); parse scope 139 + 68, surface losses 0 across 207 types, 22 rule sections, Uses 98, Definition 207 from 553 sections, Element 1319 (1602 lines), Expression 825, Slot 1295, TypeForm 2505, type leaves 1905, host text 21 of 4031, every other headline identical to the direct run of 738cbd3's tree; its direct run 1368 / 102 including discovery, green on its first full run. Before it: **1361 tests / 101 suites**, the direct run of 2026-12-28 for the bridge (record `git-record-2026-12-28-1228`; Dev's gate 1361 green on 2026-12-28, every headline identical to the direct run; committed by Dev as 738cbd3, pushed, a32b8db..738cbd3, 21 files): `draco.dreams.user.Bridge`, the abstract mark; `Accepted.bridged`; the Editor's fifth factory parameter `problemRules` and its second knowledge, a message judged by the supplied Problem rules instead of draco's once the accepted ontology holds a definition deriving the mark; seven tests added (the three corpus gates of the one new mods definition, DreamsTest's two, EditorTest's two); parse scope 139 + 67, surface losses 0 across 206 types, Definition 206 from 549 sections, Element 1310 (1593 lines), Expression 817, Slot 1290, TypeForm 2493, type leaves 1898, host text 21 of 3991, every other headline identical to the direct run of 795c597's tree; its direct run 1361 / 102 including discovery, green on its first full run. Before it: **1354 tests / 101 suites**, the direct run of 2026-12-28 for the retirement of the explicit user verbs and the four Held/Unheld rules (record `git-record-2026-12-28-1101`; Dev's gate 1354 green on 2026-12-28, every headline identical to the direct run; committed by Dev as 795c597, pushed, 962cd34..795c597, 43 files): the eight trios `Create`, `Read`, `Update`, `Delete`, `CreateHeld`, `ReadUnheld`, `UpdateUnheld` and `DeleteUnheld` deleted, the Editor registering eight rules and listing six members, `User` listing four; EditorTest, GenerationTest and DreamsTest restated over `Latent`, three corpus lower bounds restated; forty tests fewer, all corpus and trio gates of the eight definitions; parse scope 139 + 66, surface losses 0 across 205 types, 21 rule sections, Uses 97, Definition 205 from 547 sections, Element 1300 (1583 lines), Expression 807, Slot 1284, TypeForm 2484, type leaves 1891, host text 21 of 3966, every other headline identical to the direct run of 962cd34's tree; its direct run 1354 / 102 including discovery, green on its second run (the first failed the three lower bounds). Before it: **1394 tests / 101 suites**, the direct run of 2026-12-28 for Initialization taking the canonical definitions flat (record `git-record-2026-12-28-1021`; Dev's gate 1394 green on 2026-12-28, every headline identical to the direct run; committed by Dev as 962cd34, pushed, aa1c22a..962cd34, 11 files): `definitions [TypeDefinition]` in place of a user `Create` per domain, the domains and their members read from the definitions' own domain pointers, the same 182 messages sent, the verbs and the Editor untouched; one test added (InitializationTest); Element 1368 (1687 lines), Expression 833, Slot 1344, TypeForm 2572, type leaves 1967, host text 21 of 4037, every other headline identical to the direct run of ce83a34's tree; its direct run 1394 / 102 including discovery, green on its first full run. Before it: **1393 tests / 101 suites**, the direct run of 2026-12-25 for Initialization sending `Latent`s (record `git-record-2026-12-25-2117`; Dev's first gate on 2026-12-27 passed 1392 and failed one example actor test outside the increment on its fixed wait, bounded since in record `git-record-2026-12-27-1109`, no test added; Dev's gate over both 1393 green on 2026-12-28, every headline identical to the direct run; committed by Dev as ce83a34, the bounded wait ahead of it as 83696c4, pushed): for each canonical domain in the computed order the skeleton, then one whole-surface `Latent` per definition through `draco.Drake.emit`, 182 messages over the eighteen domains, the Editor untouched; one test added (InitializationTest); Element 1363 (1679 lines), Expression 831, Slot 1339, TypeForm 2563, type leaves 1962, host text 21 of 4019, every other headline identical to the direct run of ceab043; its direct run 1393 / 102 including discovery, green on its first full run. Before it: **1392 tests / 101 suites**, the direct run of 2026-12-25 for the retirement of the Dreams-package scaffolding of December 19 (record `git-record-2026-12-25-1609`, committed as ceab043, pushed; Dev's gate 1392 green on 2026-12-25, every headline identical to the direct run): the fourteen trios `Command`, `Create`, `Read`, `Update`, `Delete`, `Answer`, `Accepted`, `Denied`, `Held`, `CreateTaken`, `ReadUnknown`, `UpdateUnknown`, `DeleteUnknown` and `UpdateMalformed` deleted, `Dreams` listing `Initialization` alone, the forced spellings reverted to the compact form in nine trios; CommandTest (14), AnswerTest (10) and CommandRulesTest (15) deleted, ProposalTest (4) restated as `user.RequestTest`, two pins restated; parse scope 139 + 74, surface losses 0 across 213 types, 25 rule sections, Uses 105, Definition 213 from 575 sections, Element 1352 (1659 lines), Expression 827, Slot 1328, TypeForm 2546, type leaves 1951, host text 21 of 3997, every other headline identical to the direct run of 04b0c1e; its direct run 1392 / 102 including discovery, green on its first full run. Before it: **1473 tests / 104 suites**, the direct run of 2026-12-24 for the parser's refusal as data on a `Latent` and the Editor's rule `LatentMalformed` (record `git-record-2026-12-24-2052`, committed as 04b0c1e, pushed; Dev's gate 1473 green on 2026-12-25, every headline identical to the direct run): `Latent` gains `present` and `refusals`, a refused section leaving its proposal unchanged, and `draco.dreams.editor.LatentMalformed` denies such a Latent with one Problem per reason, the Editor registering it as its twelfth rule and tenth member; five tests added (LatentMalformed's two EditorTest gates and the three corpus gates of the one new mods definition), three pins restated; parse scope 139 + 88, surface losses 0 across 227 types, 30 rule sections, Uses 119, Definition 227 from 622 sections, Element 1406 (1727 lines), Expression 842, Slot 1379, TypeForm 2620, type leaves 2020, host text 21 of 4049, every other headline identical to the direct run of cf1fb73; its direct run 1473 / 105 including discovery, green on its second run (the first failed DreamsTest's pin of the Editor's member count, restated). Before it: **1468 tests / 104 suites**, the direct run of 2026-12-24 for `Latent` re-shaped to Dev's meaning (record `git-record-2026-12-24-1840`, committed as cf1fb73, pushed; Dev's gate 1468 green on 2026-12-24, every headline identical to the direct run): `draco.dreams.user.Latent` carries `name`, `members` and `sections` with a factory and reads the held ontology by the five accepted cases, the user `Create` and `Update` derive `Request` directly, Initialization's three dyns typed by the user `Create`; six tests added (LatentTest, the 104th suite), three pins restated; Element 1395 (1710 lines), Expression 837, Slot 1371, TypeForm 2609, type leaves 2012, host text 21 of 4022, every other headline identical to the direct run of beca13b; its direct run 1468 / 105 including discovery, green on its first full run. Before it: **1462 tests / 103 suites**, the direct run of 2026-12-24 for the nine application globals moved from the scaffolding `draco.dreams.Command` onto `draco.dreams.user.Request` (record `git-record-2026-12-24-0948`, committed as beca13b, pushed; Dev's gate 1462 green on 2026-12-24, every headline identical to the direct run): no test added, every headline identical to the direct run of f3448b6, six trios re-parsed and regenerated, `DrakeCLI check` drift 0; its direct run 1462 / 104 including discovery, green on its first run. Before it, the same **1462 tests / 103 suites**, the direct run of 2026-12-22 for `DomainDictionary` restored as the
ontology's explicit dictionary of domains (record `git-record-2026-12-22-1108`, committed as f3448b6, pushed; Dev's gate 1462 green, every headline identical to the direct run): `draco.DomainDictionary from Dictionary(TypeName, DomainType)`, `DomainOntology` a plain type holding
`domainDictionary` beside `derivations`, every reader moved; six tests added (DomainOntologyTest's one and the five per-type gates of the one new main corpus type); parse scope 139 + 87, surface losses 0
across 226 types, 139 aspect sections, GenDrake 137 of 137, Definition 226 from 618 sections, Element 1367, Expression 825, Slot 1342, TypeForm 2570, type leaves 1983, Uses 118, every other headline
unchanged; its direct run 1462 / 104 including discovery, green on its second run (the first was a harness error, the jars ahead of the class directory). Before it: **1456 tests / 103 suites**, verified by Dev on 2026-12-20 for the fifth command rule (record
`git-record-2026-12-19-2212`, committed as 5cd0500, pushed; Dev's gate 1456 green, every headline identical to the direct run): `draco.dreams.UpdateMalformed`, denying an update whose sections the parser refuses, over `Drake.refusals(held, sections)`, the parser's refusal
as data, and `definitionOf` and `refusals` on `Command`; six tests added (one in CommandRulesTest and the trio's two, the DrakeGenTest and DrakeParseTest gates of the one new mods
definition); no new suite; parse scope 138 + 87, surface losses 0 across 225 types, 29 rule sections, Uses 118, Element 1362 (1659 lines), Expression 822, Slot 1336, TypeForm 2561, type
leaves 1977, host text 21 of 3945, Definition 225 from 616 sections, every other headline unchanged; its direct run 1456 / 104 including discovery, green on its first run. Before it:
**1450 tests / 103 suites**, verified by Dev on 2026-12-19 for the application of a command (record `git-record-2026-12-19-2134`, committed as 5d1938c, pushed; Dev's gate 1450 green,
every headline identical to the direct run): `proposal(held)` on the five Dreams commands, the application globals on `Command` and the parser's from-held entry point
`Drake.update(held, sections)`, nothing wired to the Editor; four tests added (ProposalTest, the 103rd suite); no corpus type added, parse scope 138 + 86, surface losses 0 across 224
types, Element 1348 elements (1639 lines), Expression 817 values, Slot 1324, TypeForm 2541, type leaves 1963, host text 21 of 3901, Uses 117, Definition 224 from 612 sections, every
other headline unchanged; its direct run 1450 / 104 including discovery, green on its first run. Before it: **1446 tests / 102 suites**, verified by Dev on 2026-12-19 for the Dreams command
rules (record `git-record-2026-12-19-2018`, committed as 6f555e9, pushed; Dev's gate 1446 green, every headline identical to the direct run): `draco.dreams.Held`, the held ontology as a Dreams fact, and the four command rules `CreateTaken`, `ReadUnknown`, `UpdateUnknown`,
`DeleteUnknown`, nothing firing them; 27 tests added (CommandRulesTest's 12, the 102nd suite, and the DrakeGenTest and DrakeParseTest gates of the five new mods definitions);
parse scope 138 + 86, surface losses 0 across 224 types, 138 aspect sections, GenDrake 136 of 136, 28 rule sections, Uses 116 records, no new grep line; its direct run 1446 / 103
including discovery, green on its first run. Before it: **1419 tests / 101 suites**, verified by Dev on 2026-12-19 for the Dreams answer vocabulary (record
`git-record-2026-12-19-1930`, committed as 6f3f88b, pushed; Dev's gate 1419 green, every headline identical to the direct run): `draco.dreams.Answer` and the two answers `Accepted` and `Denied` in `draco.dreams.Dreams`, nothing wired, the six editor bodies that named
the held-ontology fact `Accepted` bare re-spelled in full; 19 tests added (AnswerTest's 10, the 101st suite, and the DrakeGenTest and DrakeParseTest gates of the three new mods
definitions); parse scope 138 + 81, surface losses 0 across 219 types, 138 aspect sections, GenDrake 136 of 136, Uses 111 records, no new grep line; its direct run 1419 / 102 including
discovery, green on its first run. Before it: **1400 tests / 100 suites**, verified by Dev on 2026-12-19 for the Dreams command vocabulary (record
`git-record-2026-12-19-1838`, committed as 67a7e15, pushed; Dev's gate 1400 green, every headline identical to the direct run): `draco.dreams.Command` and the four commands `Create`, `Read`, `Update`, `Delete` in `draco.dreams.Dreams`, nothing wired, the five definitions that
spelled the old user family's four names bare re-spelled in full; 29 tests added (CommandTest's 14, the 100th suite, and the DrakeGenTest and DrakeParseTest gates of the five new mods
definitions); parse scope 138 + 78, surface losses 0 across 216 types, 138 aspect sections, GenDrake 136 of 136, Uses 108 records, no new grep line; its direct run 1400 / 101 including
discovery, green on its second run (the first failed one DreamsTest pin on the generate map, restated). Before it: **1371 tests / 99 suites**, verified by Dev on 2026-12-10 (record
`git-record-2026-12-10-1515`): `draco.ProblemsOf`, the judgment of a whole ontology as a definition, and `empty`, the seventh declared name of `scalatarget.Symbols`; ten tests added
(ProblemsOfTest's five, the 99th suite, and the five per-type gates of the one new corpus type); parse scope 138 + 73, surface losses 0 across 211 types, 138 aspect sections, GenDrake 136 of 136,
no new grep line; its direct run 1371 / 100 including discovery, green on its first run. First full Dev gate green. Before it: **1361 tests / 98 suites**, verified by Dev on 2026-12-07 (record
`git-record-2026-12-07-0857`): the empty `TestRete` was deleted with the older `org.nexonix` sources it named, one test and one suite fewer, every headline unchanged.
Before it, Dev's full gate on 2026-12-02 for `DomainBuilder.canonical`
(record `git-record-2026-12-02-0934`; no test added, every headline unchanged), passed the same 1362 tests. The last verified full-suite baseline is
**1362 tests / 99 suites**, verified by Dev on 2026-11-30 for the Scala target's expression renderer as a definition (record
`git-record-2026-11-29-2029`, committed as cb2e9d7, pushed, journal chapter 146 in the same commit): `genscala.ValueSpellingOf` spells a value tree for Scala with the minimal parentheses, reading `scalatarget.Precedence` and `scalatarget.Symbols`, and the engine's
`expression` is its refusal and one call, every generated file unchanged; eleven tests added (ValueSpellingOfTest's six, the 99th suite, and the five per-type
gates of the one new corpus type); parse scope 137 + 73, surface losses 0 across 210 types, 137 aspect sections, GenDrake 135 of 135, the
`Scala Expression over` line read by the gate grep's `Expression over`; its direct run 1362 / 100 including discovery, green on its second run (the
first failed three ScenarioGenTest tests on a harness error, test resources off the loader roots). First full Dev gate green. Before it:
**1351 tests / 98 suites**, verified by Dev on 2026-11-29 for the Scala target's symbol table as a definition (record
`git-record-2026-11-29-1050`, committed as 370ad89, pushed, journal chapters 143–145 in the same commit): `scalatarget.Symbols` carries the six declared names with the function from rendered arguments to Scala text for each and the engine's
expression renderer reads it, every generated file unchanged; nine tests added (SymbolsTest's four, the 98th suite, and the five per-type
gates of the one new corpus type); parse scope 136 + 73, surface losses 0 across 209 types, 136 aspect sections, GenDrake 134 of 134, no new
grep line; its direct run 1351 / 99 including discovery, green on its first run. First full Dev gate green. Before it:
**1342 tests / 97 suites**, verified by Dev on 2026-11-29 for the Scala target's precedence table as a definition (record
`git-record-2026-11-29-1033`, committed as 4aa4a87, pushed): `scalatarget.Precedence` carries the fourteen infix operators with Scala's level for each and the engine's
expression renderer reads it, every generated file unchanged; nine tests added (PrecedenceTest's four, the 97th suite, and the five per-type
gates of the one new corpus type); parse scope 135 + 73, surface losses 0 across 208 types, 135 aspect sections, GenDrake 133 of 133, no new
grep line; its direct run 1342 / 98 including discovery, green on its first run. First full Dev gate green. Before it:
**1333 tests / 96 suites**, verified by Dev on 2026-11-29 for the definition-backed Scala type-form renderer (record
`git-record-2026-11-29-0943`, committed as 0865957, pushed): `genscala.TypeSpellingOf` spells a type form for Scala, deriving the new `scalatarget.Spelling`, and the engine's
`scalaType` delegates to it, every generated file unchanged; fifteen tests added (TypeSpellingOfTest's five, the 96th suite, and the five per-type
gates of each of the two new corpus types); parse scope 134 + 73, surface losses 0 across 207 types, 134 aspect sections, GenDrake 132 of 132, the
`Scala TypeForm over` line read by the gate grep's `TypeForm over`; its direct run 1333 / 97 including discovery, green on its second run (the
first failed twelve tests on the transform's first name, ambiguous with `gendrake.TypeFormOf`; renamed). First full Dev gate green. Before it:
**1318 tests / 95 suites**, verified by Dev on 2026-11-29 for the removal of the Scala generator's string-era brace rewrite (record
`git-record-2026-11-29-0910`, committed as 2412cce, pushed): `DracoGenerator.scalaTypeExpression` spells a type leaf as authored but for `draco.drake.Text`, no definition or
generated file changed; one test added (TypeLeafTest), no suite or corpus type, every headline unchanged; its direct run 1318 / 96 including
discovery, green on its first run. First full Dev gate green. Before it:
**1317 tests / 95 suites**, verified by Dev on 2026-11-15 for the formals check as a core definition (record
`git-record-2026-11-15-0916`, committed as 8d06c4e, pushed): `draco.FormalsRefusalOf` returns the reasons a method's formals are invalid, read by `gendrake.ElementRefusalOf`,
the parser and the Scala generator, the hand-written `MethodTypeParameters` deleted, every surface byte-identical; twelve tests added
(FormalsRefusalOfTest's seven, the 95th suite, and the five per-type gates of the one new corpus type); parse scope 132 + 73, surface losses 0
across 205 types, 132 aspect sections, GenDrake 130 of 130, no new grep line; its direct run 1317 / 96 including discovery, green on its second
run (the first failed eight tests of the increment's own making). First full Dev gate green. Before it:
**1305 tests / 94 suites**, verified by Dev on 2026-11-14 for the value-tree refusal as a definition (record
`git-record-2026-11-14-2202`, committed as 980de86, pushed): `gendrake.ValueRefusalOf` returns the reasons a value is outside the tree language, `gendrake.ElementRefusalOf`
reports each as a Problem and `Drake.expression` raises the first, every surface byte-identical; twelve tests added (ValueRefusalOfTest's six,
the 94th suite, the five per-type gates of the one new corpus type, one in ElementRefusalOfTest); parse scope 131 + 73, surface losses 0
across 204 types, 131 aspect sections, GenDrake 129 of 129, no new grep line; its direct run 1305 / 95 including discovery, green on its first
run. First full Dev gate green. Before it:
**1293 tests / 93 suites**, verified by Dev on 2026-11-14 for Dracon's `keys` and `compact` (record
`git-record-2026-11-14-2149`, committed as 101ea48, pushed): a record's field names in written order and a value's compact text, the two inspections the value-tree refusal
needs, no consumer changed; one test added, no suite or corpus type; Element 1149 elements in 1396 lines, Expression 690 values, Slot 1133
slots with 81 arrows, TypeForm 2199 forms, type leaves 1708, host text 21 of 2941, every other headline unchanged; its direct run 1293 / 94
including discovery, green on its first run. First full Dev gate green. Before it:
**1292 tests / 93 suites**, verified by Dev on 2026-11-14 for the block-value refusal as data (record
`git-record-2026-11-14-2137`, committed as 6e475be, pushed): `gendrake.ElementRefusalOf` returns a block carrying a value outside its body as a `draco.Problem`, the emitter's
two block checks removed, every surface byte-identical; one test added, no suite or corpus type; Element 1147 elements in 1394 lines, Expression
688 values, Slot 1131 slots with 81 arrows, TypeForm 2196 forms, type leaves 1706, host text 21 of 2937, every other headline unchanged; its
direct run 1292 / 94 including discovery, green on its first run. First full Dev gate green. Before it:
**1291 tests / 93 suites**, verified by Dev on 2026-11-14 for the first element refusal as data (record
`git-record-2026-11-14-2126`, committed as 05aa585, pushed): `gendrake.ElementRefusalOf` returns an element kind with no keyword as a `draco.Problem` and `gendrake.RefusalOf`
walks the rendered elements, every surface byte-identical; eleven tests added (ElementRefusalOfTest's six, the 93rd suite, and the five per-type
gates of the one new corpus type); parse scope 130 + 73, surface losses 0 across 203 types, 130 aspect sections, GenDrake 128 of 128, no new
grep line; its direct run 1291 / 94 including discovery, green on its first run. First full Dev gate green. Before it:
**1280 tests / 92 suites**, verified by Dev on 2026-11-14 for drake's failure form as data (record
`git-record-2026-11-14-1258`, committed as ed37e5d, pushed): `gendrake.RefusalOf` returns the three codec refusals as `draco.Problem`s and `Drake.emit` raises the first,
every surface byte-identical; eleven tests added (RefusalOfTest's six, the 92nd suite, and the five per-type gates of the one new corpus
type); parse scope 129 + 73, surface losses 0 across 202 types, 129 aspect sections, GenDrake 127 of 127, the `Refusal over` line in the gate
grep; its direct run 1280 / 93 including discovery, green on its first run. First full Dev gate green. Before it:
**1269 tests / 91 suites**, verified by Dev on 2026-11-14 for the element refusals made once ahead of rendering (record
`git-record-2026-11-14-0904`, committed as 0b53e39, pushed): the section transforms render their own elements through ElementOf and receive the definition alone, no test
or corpus type added; Element 1112 elements in 1359 lines, Expression 660 values, Slot 1094 slots with 76 arrows, TypeForm 2131 forms, type
leaves 1663, host text 21 of 2818, every other headline unchanged; its direct run 1269 / 92 including discovery, green on its first run.
First full Dev gate green. Before it, the same **1269 tests / 91 suites**,
verified by Dev on 2026-11-14 for a method's formals declared on TypeElement (record
`git-record-2026-11-14-0850`, committed as ddaec87, pushed): ElementOf reads `element.typeParameters` and takes no dependency of its own, no test or corpus type added;
Element 1117 elements in 1364 lines, Slot 1099 slots with 81 arrows, TypeForm 2161 forms, type leaves 1678, host text 21 of 2807, every other
headline unchanged; its direct run 1269 / 92 including discovery, green on its first run. First full Dev gate green. Before it, the same
**1269 tests / 91 suites**, verified by Dev on 2026-11-14 for the section transforms spelling their own types (record
`git-record-2026-11-14-0007`, committed as 180a7ab, pushed): `gendrake.SlotOf` is the value-type slot rule, DracoAspectOf, DomainAspectOf, ActorAspectOf and DefinitionOf
call `TypeFormOf` and `SlotOf` and receive no type spelling, every surface byte-identical; ten tests added (SlotOfTest's five, the 91st suite,
and the five per-type gates of the one new corpus type); parse scope 128 + 73, surface losses 0 across 201 types, 128 aspect sections,
GenDrake 126 of 126, the `Slot over` line in the gate grep; its direct run 1269 / 92 including discovery, green on its second run (the first
failed the new suite's probe on its own authored surface). First full Dev gate green. Before it:
**1259 tests / 90 suites**, verified by Dev on 2026-11-13 for the definition-backed formal spelling (record
`git-record-2026-11-13-1834`, committed as 9d1e6cf, pushed): `gendrake.FormalOf` spells one formal type parameter, the type header and the element renderer read it,
and `ElementOf` receives a method's formals as data, every surface byte-identical; ten tests added (FormalOfTest's five, the 90th suite, and
the five per-type gates of the one new corpus type); parse scope 127 + 73, surface losses 0 across 200 types, 127 aspect sections, GenDrake
125 of 125, the `Formal over` line in the gate grep; its direct run 1259 / 91 including discovery, green on its first run. First full Dev
gate green. Before it, the same **1249 tests / 89 suites** as the entry below, verified by Dev on 2026-11-13 for the removal of the two
hand-written reference renderers (record `git-record-2026-11-13-1816`, committed as a216865, pushed): no test, suite or headline moved.
Before it:
**1249 tests / 89 suites**, verified by Dev (reported 2026-11-13) for the definition-backed element renderer (record
`git-record-2026-11-12-2138`, committed as a80be95, pushed): `gendrake.ElementOf` spells an element at a level as its member lines and `Drake.scala`'s `elementLines`
delegates to it after refusing a malformed element, every surface byte-identical; ten tests added (ElementOfTest's five, the 89th suite, and
the five per-type gates of the one new corpus type); parse scope 126 + 73, surface losses 0 across 199 types, 126 aspect sections, GenDrake
124 of 124, the `Element over` line in the gate grep; its direct run 1249 / 90 including discovery, green on its first run. First full Dev
gate green. Before it:
**1239 tests / 88 suites**, verified by Dev on 2026-11-12 for the removal of the element renderer's two string-era respellings (record
`git-record-2026-11-12-2123`, committed as d06bed5, pushed): the emitter writes a value and a name as authored, the parser's inverse of the name respelling goes with them,
and one added HostTextTest case asserts no definition needs either; no suite or corpus type added, every headline unchanged; its direct run
1239 / 89 including discovery, green on its first run. First full Dev gate green. Before it:
**1238 tests / 88 suites**, verified by Dev on 2026-11-12 for drake's element keyword table as a definition (record
`git-record-2026-11-12-2103`, committed as 042bef1, pushed): `draketarget.Keyword` carries the nine member kinds with their keywords and the strictness word, the emitter
looks a keyword up by the name of the kind definition an element carries and the parser's member keywords are the table's values, every
surface byte-identical; nine tests added (KeywordTest's four, the 88th suite, and the five per-type gates of the one new corpus type);
parse scope 125 + 73, surface losses 0 across 198 types, 125 aspect sections, GenDrake 123 of 123, no new grep line; its direct run
1238 / 89 including discovery, green on its first run. First full Dev gate green. Before it:
**1229 tests / 87 suites**, verified by Dev on 2026-11-12 for the definition-backed expression renderer (record
`git-record-2026-11-12-1906`, committed as cafb359, pushed): `gendrake.ExpressionOf` spells a value tree with the minimal parentheses and `Drake.expression` delegates to it
after refusing a value outside the tree language, every surface byte-identical; ten tests added (ExpressionOfTest's five, the 87th suite, and the
five per-type gates of the one new corpus type); parse scope 124 + 73, surface losses 0 across 197 types, 124 aspect sections, GenDrake 122 of 122,
the `Expression over` line in the gate grep; its direct run 1229 / 88 including discovery, green on its second run (the first failed the new
corpus test on its own guessed lower bound). First full Dev gate green. Before it:
**1219 tests / 86 suites**, verified by Dev on 2026-11-12 for drake's operator fixity table as a definition (record
`git-record-2026-11-12-1410`, committed as f80584d, pushed): `draketarget.Fixity` carries the fifteen operators and the three flat-variadic ones, and the parser and the
emitter in Drake.scala read it, every surface byte-identical; nine tests added (FixityTest's four, the 86th suite, and the five per-type
gates of the one new corpus type); parse scope 123 + 73, surface losses 0 across 196 types, 123 aspect sections, GenDrake 121 of 121, no
new grep line; its direct run 1219 / 87 including discovery, green on its second run (the first failed three ScenarioGenTest tests on a
harness error, test resources off the loader roots). First full Dev gate green. Before it:
**1210 tests / 85 suites**, verified by Dev on 2026-11-12 for the definition-backed type-form renderer (record
`git-record-2026-11-11-1753`, committed as 270ca7d, pushed): `gendrake.TypeFormOf` renders a type form in drake's spelling and the emitter's `drakeType` delegates to it,
every surface byte-identical; ten tests added (TypeFormOfTest's five, the 85th suite, and the five per-type gates of the one new corpus
type); parse scope 122 + 73, surface losses 0 across 195 types, 122 aspect sections, GenDrake 120 of 120, the `TypeForm over` line in the
gate grep; its direct run 1210 / 86 including discovery, green on its first run. First full Dev gate green. Before it:
**1200 tests / 84 suites**, verified by Dev on 2026-11-10 for the single type-form renderer of the drake emitter (record
`git-record-2026-11-10-1714`, committed as e8dbd11, pushed): the emitter's string-era type respelling removed, sentient Path authored `Primal([Waypoint])`, `TypeLeafTest`
(two tests, the 84th suite) asserting every type leaf in main and mods is a name, its `type leaves` line in the gate grep; one existing
DracoAspectTest assertion re-stated in tree form; every other headline unchanged; its direct run 1200 / 85 including discovery, green on
its second run (the first failed that one assertion). First full Dev gate green. Before it:
**1198 tests / 83 suites**, verified by Dev on 2026-11-10 for the definition-backed assembly of the drake surface (record
`git-record-2026-11-10-1527`, committed as 427442e, pushed): `draketarget.DefinitionText` and `gendrake.DefinitionOf` own the order and joining of the six
sections, `Drake.emit` is its three guards and one call, every surface byte-identical; fifteen tests added (DefinitionTextTest's
five, the 83rd suite, and five per-type gates for each of the two new corpus types); parse scope 121 + 73, surface losses 0 across
194 types, 121 aspect sections, GenDrake 119 of 119, the `Definition over` line in the gate grep; its direct run 1198 / 84
including discovery, green on its first run. First full Dev gate green. Before it:
**1183 tests / 82 suites**, verified by Dev on 2026-11-10 for the definition-backed record and codec sections (record
`git-record-2026-11-10-1221`, committed as c70d6b8, pushed): `UsesText` / `UsesOf` and `CodecAspectText` / `CodecAspectOf` render the
last two sections `Drake.emit` wrote itself, so all six sections of the drake surface are definition-backed and every surface is
byte-identical; twenty-five tests added (UsesAndCodecTest's five, the 82nd suite, and five per-type gates for each of the four new
corpus types); parse scope 119 + 73, surface losses 0 across 192 types, 119 aspect sections, GenDrake 117 of 117, the `Uses over` and
`CodecAspect over` lines in the gate grep; its direct run 1183 / 83 including discovery, green on its first run. First full Dev gate
green. Before it:
**1158 tests / 81 suites**, verified by Dev on 2026-11-10 for the definition-backed actor section (record `git-record-2026-11-10-1120`,
committed as 8b127aa, pushed): `draketarget.ActorAspectText` and `gendrake.ActorAspectOf` render the drake surface's actor section
with `Drake.emit` delegating, every surface byte-identical; fifteen tests added (ActorAspectTest's five, the 81st suite, and five
per-type gates for each of the two new corpus types); parse scope 115 + 73, surface losses 0 across 188 types, 115 aspect sections,
GenDrake 113 of 113, the `ActorAspect over` line in the gate grep; its direct run 1158 / 82 including discovery, green on its second
run (the first failed two tests on a referrer generated before its new referent was compiled, §6). First full Dev gate green. Before it:
**1143 tests / 80 suites**, verified by Dev on 2026-11-10 for the definition-backed rule section (record `git-record-2026-11-10-1107`,
committed as 1c96d63, pushed): `draketarget.RuleAspectText` and `gendrake.RuleAspectOf` render the drake surface's rule section with
`Drake.emit` delegating, every surface byte-identical; fifteen tests added (RuleAspectTest's five, the 80th suite, and five per-type
gates for each of the two new corpus types); parse scope 113 + 73, surface losses 0 across 186 types, 113 aspect sections, GenDrake
111 of 111, the `RuleAspect over` line in the gate grep; its direct run 1143 / 81 including discovery, green on its first run. First
full Dev gate green. Before it:
**1128 tests / 79 suites**, verified by Dev on 2026-11-10 for the host-text bound (record `git-record-2026-11-10-1050`, committed as
e2ca0be): `HostTextTest`, the one added test and suite, asserts that host syntax in definition values sits only in eleven named seam
definitions (21 leaves of 1997), three leaves outside them re-authored in drake; its `host text` line joins the gate grep below; no
engine change, every other headline unchanged; its direct run 1128 / 80 including discovery, green on its first run. First full Dev
gate green. Before it:
**1127 tests / 78 suites**, verified by Dev on 2026-11-09 for the rete wrap-type spelling (record `git-record-2026-11-09-1415`,
committed as 2804904): fourteen definitions name `draco.rete.StatefulSession` and `draco.rete.Knowledge` in place of the Evrete
paths, one engine row (the StatefulSession import) and HostBindings re-keyed, no test added or removed, every headline unchanged; its
direct run 1127 / 79 including discovery, green on its first run. First full Dev gate green. Before it, the same day, the same
**1127 tests / 78 suites**, verified by Dev for the FactDisjointness rule (record `git-record-2026-11-09-1231`,
committed as 995fade): a core rule refusing a domain whose rules declare fact types related by derivation (GitHub #63 constraint 4),
one corpus type added (parse scope 111 + 73, surface losses 0 across 184 types, 111 aspect sections, GenDrake 109 of 109), eight
tests added (five per-type gates and FactDisjointnessRulesTest's three, the 78th suite), zero failed/canceled/ignored/pending tests,
no engine change; its direct run 1127 / 79 including discovery, green on its second run (the first failed eleven tests of the
increment's own making, corrected). First full Dev gate green. Before it: **1119 tests / 77 suites**, verified by Dev on 2026-11-09 for the one stub predicate (record `git-record-2026-11-09-1139`, committed
as 929c850): `TypeDefinition.isStub` is the one definition of "stub", TypeLoader, Completeness, DomainBuilder, eleven tests and six
scripts referencing it; TypeDefinitionTest +1, zero failed/canceled/ignored/pending tests, every headline unchanged; three trios
re-authored and regenerated, no engine change; its direct run 1119 / 78 including discovery, green on its first run. First full Dev
gate green. Before it: **1118 tests / 77 suites**, verified by Dev on 2026-11-09 for the rooted rule trait (record
`git-record-2026-11-09-1005`, committed as d026cd3): the rule-only branch of DracoGenerator renders its trait through
traitDeclaration, 26 generated rule files one line each, no test added or removed, every headline unchanged; its direct run 1118 / 78
including discovery, green on its second run (the first put the test classes on the JVM classpath, a harness error). First full Dev
gate green. Before it:
**1118 tests / 77 suites**, verified by Dev on 2026-11-04 for the asserted parse-scope hold-back (record `git-record-2026-11-04-1414`,
committed as 48f466d): DrakeParseTest's "types held back from Drake.parse" test asserts instead of reporting, over both corpora, no test added or
removed, zero failed/canceled/ignored/pending tests, every headline unchanged, the parse-scope row off the table below, which then holds the suspended PON pair and the
categorical rete finding alone; no engine, definition or Scala change; its direct run 1118 / 78 including discovery, green on its first run, every
headline unchanged, every suite's count identical. First full Dev gate green. Before it:
**1118 tests / 77 suites**, verified by Dev on 2026-11-03 for the mods missing-surface gate (record `git-record-2026-11-03-1700`,
committed as 1cfc38f): DrakeGenTest's mods walk gains a per-type test for every mods definition, failing by path when its
`.drake` is missing, and its report-only, file-only pending count retires — one test fewer, zero failed/canceled/ignored/pending tests,
every headline unchanged, the file-only row off the table below and no per-suite log to read; no engine, definition or Scala change;
its direct run 1118 / 78 including discovery, green on its first run, every headline unchanged, DrakeGenTest 184 to 183 the only per-suite change. First full Dev gate green. Before it:
**1119 tests / 77 suites**, verified by Dev on 2026-11-03 for the asserted scenario round-trip (record `git-record-2026-11-03-0942`,
committed as f4b57ae): ScenarioDrakeTest's round-trip asserts instead of reporting, no test added, zero failed/canceled/ignored/pending tests,
every headline unchanged, the scenario row off the table below, pending mods definitions 0; no engine, definition or Scala change; its
direct run 1119 / 78 including discovery, green on its first run. First full Dev gate green. Before it:
**1119 tests / 77 suites**, verified by Dev on 2026-11-02 for the asserted surface-loss count (record `git-record-2026-11-02-1451`,
committed as b321df6): the loss test asserts instead of reporting, no test added, zero failed/canceled/ignored/pending tests, every headline
unchanged, the surface-loss row off the table below, pending mods definitions 0; no engine, definition or Scala change; its direct
run 1119 / 78 including discovery, green on its first run. First full Dev gate green. Before it:
**1119 tests / 77 suites**, verified by Dev on 2026-11-02 for the removed Output hold-out (record `git-record-2026-11-02-1433`,
committed as 6a15754): one newly active DrakeParseTest check (terrestrial Output under `parse(emit(td))`),
no new suite, every headline unchanged, pending mods definitions 0; no engine, definition or Scala change; direct run 1119 / 78
including discovery, green on its first run. First full Dev gate green. Before it:
**1118 tests / 77 suites**, verified by Dev on 2026-11-02 for the widened parse scope (record `git-record-2026-11-02-1202`,
committed as a4ff2c4): 50 newly active DrakeParseTest checks (the 25 staged dreams and service definitions
and Yaml under both round-trip gates), no new suite, parse scope 110 + 73, surface losses 0 across 183 types, every other headline
unchanged, pending mods definitions 0. No engine, definition or Scala change; direct run 1118 / 78 including discovery, green on its
first run. First full Dev gate green. Before it:
**1068 tests / 77 suites**, verified by Dev on 2026-11-02 for the mods surface gate (record `git-record-2026-11-02-0907`,
committed as 8746ecd): 61 newly active DrakeGenTest checks (60 mods surfaces widened into the gate and Yaml's new one), no new suite,
zero failed/canceled/ignored/pending tests, every headline unchanged but the relabeled file-only row, pending mods definitions 0. No
engine, JSON or Scala change; direct run 1068 / 78 including discovery, green on its first run. First full Dev gate green. Before it:
**1007 tests / 77 suites**, verified by Dev on 2026-11-01 for the compact fixpoint assertion (record `git-record-2026-11-01-1228`,
committed as a31e49b): one added ResolutionRecordTest case, no new suite, zero failed/canceled/ignored/pending tests, every headline
unchanged, including pending mods actors 0. No engine, definition or committed Scala change; direct run 1007 / 78 including
discovery, green on its first run. First full Dev gate green. Before it:
**1006 tests / 77 suites**, verified by Dev on 2026-11-01 for the anchor-parameter rule (record `git-record-2026-11-01-0831`,
committed as ed57aa9): one added ResolutionRecordTest case, no new suite, zero failed/canceled/ignored/pending tests, every
headline unchanged, including pending mods actors 0. One conjunct in the resolver, no definition or committed Scala
change; direct run 1006 / 78 including discovery, green on its first run. First full Dev gate green. Before it:
**1005 tests / 77 suites**, verified by Dev on 2026-10-31 for the sentient surfaces (record `git-record-2026-10-31-1938`,
committed as 5f0e023): 22 newly active DrakeParseTest checks, no new suite, zero failed/canceled/ignored/pending tests. Parse
scope 110 + 48, surface losses 0 across 158 types, the example gate 48 match / 0 differ; every other headline unchanged,
including pending mods actors 0. Eleven sentient trios take their drake surfaces, five JSON re-canonicalized, Percept and
Waypoint spelling `domains.sentient.Distance` in full after one accepted correction, eleven companions the generator's
output; no engine change. The direct run before the correction had passed 1004 of 1005, the one failure the ambiguity
the tree exposed; after it 1005 / 78 including discovery. First full Dev gate green. Before it:
**983 tests / 77 suites**, verified by Dev on 2026-10-31 for the example body sweep (record `git-record-2026-10-31-1436`,
committed as ded1b5b): one added test in WorldAssemblyTest, no new suite, zero failed/canceled/ignored/pending tests. Parse scope 110 + 37, surface losses 0 across 147 types, the
example gate 48 match / 0 differ; every headline unchanged, including pending mods actors 0. Twelve example trios
take the compact form with their `uses` records, surfaces re-emitted and Scala regenerated; `AssemblyValidator`
compares message types by identity, the one engine change. First full Dev gate green. Before it:
**982 tests / 77 suites**, verified by Dev on 2026-10-31 for the example map closed as a gate (record
`git-record-2026-10-31-1105`, committed as 7be1497): no new suite, eight newly active parser checks, zero
failed/canceled/ignored/pending tests. Parse scope 110 + 37, surface losses 0 across 147 types; example map 48 match /
0 differ, now ASSERTED and off the table below; every other headline unchanged, including pending mods actors 0. Four
example trios gain their drake surface with their JSON re-canonicalized, nine companions become the generator's
output, no engine change. First full Dev gate green. Before it:
**974 tests / 77 suites**, verified by Dev on 2026-10-31 for the coordinate surfaces and companions (record
`git-record-2026-10-31-0842`, committed as 23333f3): three new focused tests in one added suite and four newly active parser checks, zero
failed/canceled/ignored/pending tests. Parse scope 110 + 33, surface losses 0 across 143 types; example map 39 match /
9 differ and every other headline unchanged, including pending mods actors 0. Two example trios gain their drake
surface and the generator's companion, no JSON or engine change. First full Dev gate green. Before it:
**967 tests / 76 suites**, verified by Dev on 2026-10-31 for the Intent json factories (record
`git-record-2026-10-30-2014`, committed as 3a3cbfc): three new focused tests in one added suite and eight newly active parser checks, zero failed/canceled/ignored/pending
tests. Parse scope 110 + 31, surface losses 0 across 141 types; example map 37 match / 11 differ and every
other headline unchanged, including pending mods actors 0. Four example trios gain their drake surface and
factory, eight test sites re-author one construction, no engine change. First full Dev gate green. Before it:
**956 tests / 75 suites**, verified by Dev on 2026-10-30 for the sibling report factories (record
`git-record-2026-10-30-1113`, committed as 8540341): three new focused tests in one added suite and six newly active parser checks, zero failed/canceled/ignored/pending
tests. Parse scope 110 + 27, surface losses 0 across 137 types; example map 37 match / 11 differ and every
other headline unchanged, including pending mods actors 0. Three example trios gain their drake surface and
factory, three re-author one line, no engine change. First full Dev gate green. Before it:
**947 tests / 74 suites**, verified by Dev on 2026-10-30 for the LocationReport json factory (record
`git-record-2026-10-30-1038`, committed as e138f04): three new focused tests in one added suite and two newly active parser
checks, zero failed/canceled/ignored/pending tests. Parse scope 110 + 24, surface
losses 0 across 134 types; example map 37 match / 11 differ and every other headline unchanged, including
pending mods actors 0. One example trio gains its drake surface and factory, two re-author one line, no
engine change. First full Dev gate green. Before it:
**942 tests / 73 suites**, verified by Dev on 2026-10-29 for the terrestrial Output repair (record
`git-record-2026-10-29-1640`, committed as c5b8089): four new focused tests in one added suite, zero
failed/canceled/ignored/pending tests. Example map is 37 match / 11 differ; every other report-only
headline unchanged, including pending mods actors 0. One example trio changed, no engine change.
First full Dev gate green. Before it:
**938 tests / 72 suites**, verified by Dev on 2026-10-29 for the head-keyed construction lookup
(record `git-record-2026-10-29-0755`, committed as 112f277): one added test, zero failed/canceled/ignored/pending tests,
every report-only headline unchanged, including pending mods actors 0. No definition or committed
Scala changed. First full Dev gate green. Before it:
**937 tests / 72 suites**, verified by Dev on 2026-10-26 for the dyn result as a named construction
(record `git-record-2026-10-26-1534`, committed as 9779e39): one added test, zero failed/canceled/ignored/pending tests,
every report-only headline unchanged, including pending mods actors 0. Observable's JSON moved one
leaf; no committed Scala regenerated. First full Dev gate green. Before it:
**936 tests / 72 suites**, verified by Dev on 2026-10-26 for the named-construction head
(record `git-record-2026-10-26-1449`, committed as e241378): three new focused tests in one added suite, zero
failed/canceled/ignored/pending tests, every report-only headline unchanged, including pending mods
actors 0. No committed Scala regenerated. First full Dev gate green. Before it:
**933 tests / 71 suites**, verified by Dev on 2026-10-25 for the Consumer repair
(record `git-record-2026-10-25-1557`): five new focused tests, two newly active parser
checks and one actor emission check, zero failed/canceled/ignored/pending tests and zero
aborted suites. Example map is 36 match / 12 differ, surface losses zero across 133 types,
parse scope 110 + 23; every other headline unchanged, including pending mods actors 0.
First full Dev gate green. Before it:
**925 tests / 70 suites**, verified by Dev on 2026-10-25 for the Provider repair
(record `git-record-2026-10-25-1543`): four new focused tests, two newly active parser
checks and one actor emission check, zero failed/canceled/ignored/pending tests and zero
aborted suites. Example map is 35 match / 13 differ, surface losses zero across 132 types,
parse scope 110 + 22; every other headline unchanged, including pending mods actors 0.
First full Dev gate green. Before it:
**918 tests / 69 suites**, verified by Dev on 2026-10-25 for the Observable repair
(record `git-record-2026-10-25-1517`): eight new focused tests and two newly active parser
checks, zero failed/canceled/ignored/pending tests and zero aborted suites. Example map
is 34 match / 14 differ, surface losses zero across 131 types, parse scope 110 + 21;
every other headline unchanged, including pending mods actors 0. First Dev gate green;
the earlier direct-run loading failures and binding correction are recorded below. Before it:
**908 tests / 68 suites**, verified by Dev on 2026-10-25 for the Cartesian repair
(record `git-record-2026-10-25-1505`): six new focused tests and two newly active parser
checks, zero failed/canceled/ignored/pending tests and zero aborted suites. Example map
is 33 match / 15 differ, surface losses zero across 130 types, parse scope 110 + 20;
every other headline unchanged, including pending mods actors 0. First full gate green. Before it:
**900 tests / 67 suites**, verified by Dev on 2026-10-25 for the Ethereal OriginateReport
repair (record `git-record-2026-10-25-1455`): five new focused tests and two newly active
parser checks, zero failed/canceled/ignored/pending tests and zero aborted suites. Example
map is 32 match / 16 differ, surface losses zero across 129 types, parse scope 110 + 19;
every other headline unchanged, including pending mods actors 0. First full gate green. Before it:
**893 tests / 66 suites**, verified by Dev on 2026-10-24 for the Terrestrial OriginateReport
repair (record `git-record-2026-10-24-1008`): five new focused tests and two newly active
parser checks, zero failed/canceled/ignored/pending tests and zero aborted suites. Example
map is 31 match / 17 differ, surface losses zero across 128 types, parse scope 110 + 18;
every other headline unchanged, including pending mods actors 0. First full gate green. Before it:
**886 tests / 65 suites**, verified by Dev on 2026-10-23 for the Marine OriginateReport
repair (record `git-record-2026-10-23-1613`): four new focused tests and two newly active
parser checks, zero failed/canceled/ignored/pending tests and zero aborted suites. Example
map is 30 match / 18 differ, surface losses zero across 127 types, parse scope 110 + 17;
every other headline unchanged, including pending mods actors 0. First full gate green. Before it:
**880 tests / 64 suites**, verified by Dev on 2026-10-23 for the Aerial OriginateReport
repair (record `git-record-2026-10-23-1216`): three new focused tests and two newly active
parser checks, zero failed/canceled/ignored/pending tests and zero aborted suites. Example
map is 29 match / 19 differ, surface losses zero across 126 types, parse scope 110 + 16;
every other headline unchanged, including pending mods actors 0. First full gate green. Before it:
**875 tests / 63 suites**, verified by Dev on 2026-10-23 for explicit example resolution
bindings (record `git-record-2026-10-23-1106`): two tests in one added suite, zero failed,
canceled, ignored or pending tests, zero aborted suites. Every report-only headline matches,
including zero pending mods actors. Dev's first full gate was green. Before it:
**873 tests / 62 suites**, verified by Dev on 2026-10-23 for reciprocal example membership
(record `git-record-2026-10-23-1048`): two new consistency tests and ten newly active parser
tests, zero failed/canceled/ignored/pending tests, zero aborted suites. Surface losses remain
zero across 125 types; parse scope is 110 draco + 15 mods. Every other report-only headline
matches, including zero pending mods actors. Dev's first full gate was green. Before it:
**861 tests / 61 suites**, verified by Dev on 2026-10-22 for executable empty-role coverage
(record `git-record-2026-10-22-0739`): four added tests, no production or corpus changes,
zero failed/canceled/ignored/pending tests, zero aborted suites, every report-only headline
unchanged, including zero pending mods actors. Dev's first full gate was green. Before it:
**857 tests / 61 suites**, verified by Dev on 2026-10-22 for role presence (record
`git-record-2026-10-22-0800`): four new tests and four restored corpus tests, zero failed,
canceled, ignored or pending tests, zero aborted suites. Surface losses are zero across
120 types; DracoAspect has zero frozen baselines. Every other report-only headline matches,
including zero pending mods actors. Dev's first full gate was green. Before it:
**849 tests / 60 suites**, verified by Dev on 2026-10-22 for the formal/actual split (record
`git-record-2026-10-21-2300`): no test or corpus type added, zero failed, canceled, ignored or pending tests,
zero aborted suites, every report-only headline unchanged, including zero pending mods actors, green on its
first run. Before it, the same **849 / 60**, verified by Dev on 2026-10-21 for the corpus sweep (record
`git-record-2026-10-21-2230`): no test or corpus type added, zero failed, canceled, ignored or pending tests,
zero aborted suites, every report-only headline unchanged, including zero pending mods actors; Dev's first run
of that gate failed one bootstrap-spelling pin in DomainLineTest, moved before the second. Before it, the same
**849 tests / 60 suites**, verified by Dev on 2026-10-21 for the resolution record (record
`git-record-2026-10-21-2130`): four added tests in the added `ResolutionRecordTest`, zero failed, canceled,
ignored or pending tests, zero aborted suites, every report-only headline unchanged, including zero pending
mods actors, green on its first run. Before it:
**845 tests / 59 suites**, verified by Dev on 2026-10-21 for the bootstrap shortening of the Dracon referrers
through canonical scoped generation (record `git-record-2026-10-21-2000`): no test or corpus type added,
zero failed, canceled, ignored or pending tests, zero aborted suites, every report-only headline unchanged,
including zero pending mods actors; Dev's first run of that gate failed three primes rules overwritten by an
unscoped test, its second failed to compile on a helper reference, both fixed before the third. Before it,
the same **845 / 59**, verified by Dev on 2026-10-21 for the Scala target's host vocabulary as a
definition (record `git-record-2026-10-21-1915`): five per-type tests for the one added corpus type,
zero failed, canceled, ignored or pending tests, zero aborted suites, the parse-scope, surface-loss,
aspect-section and GenDrake headlines each moved by one (table updated in that commit), every other
headline unchanged, including zero pending mods actors; Dev's first run of that gate failed one pinned
member list in DraconTest, corrected before the second. Before it:
**840 tests / 59 suites**, verified by Dev on 2026-10-21 for the unit type as the empty Objective
(record `git-record-2026-10-21-1830`): one added test, zero failed, canceled, ignored or pending tests,
zero aborted suites, every report-only headline unchanged, including zero pending mods actors; Dev's
first run of that gate failed the two assembly suites, fixed before the second. Before it:
**839 tests / 59 suites**, verified by Dev on 2026-10-21 for two-stage loading from explicit domain
declarations (record `git-record-2026-10-21-1700`): four added tests and one added suite
(`DomainLoadingTest`), zero failed, canceled, ignored or pending tests, zero aborted suites, every
report-only headline unchanged, including zero pending mods actors in the file-only log. Before it:
**835 tests / 58 suites**, verified by Dev on 2026-10-20 for ontology-scoped names
(record `git-record-2026-10-20-1503`), committed and pushed by Dev as b17ddb8 on October 21:
ten added tests, zero failed, canceled,
ignored or pending tests, zero aborted suites, every report-only headline unchanged,
including zero pending mods actors. Before it:
**825 tests / 57 suites**, verified by Dev on 2026-10-19 for structured method formals
(record `git-record-2026-10-19-1254`), committed and pushed as a13ad38: ten added tests, zero failures or aborts,
all headlines matching the updated table, including zero pending mods actors. Before it:
**815 tests / 56 suites**, verified by Dev on 2026-10-19 for the payload-declaration
increment committed and pushed as f97c913 (record `git-record-2026-10-18-1731`): six new tests, zero
failed, canceled, ignored or pending tests, zero aborted suites, every report-only
headline unchanged, including zero pending mods actors in the file-only log. Before it:
**809 tests / 56 suites**, verified by Dev's full run reported on 2026-10-17 for the
core-tree migration committed and pushed by Dev as d169b0e (record `git-record-2026-10-17-1457`):
five new DraconTest cases, zero failed or aborted, every report-only headline unchanged,
including zero pending mods actors in Dev's pasted file-only log. Before it:
**804 tests / 56 suites**, verified by Dev's full run reported on 2026-10-16 for the
Dracon increment committed and pushed by Dev as db7e7a8 (record `git-record-2026-10-15-1703`):
zero failed or aborted, all report-only headlines matching the updated table, including
zero pending mods actors. Three net-new corpus types add fifteen tests; DraconTest adds seven. Before it:
**782 tests / 55 suites**, verified by Dev's full run on 2026-10-15 on the Generate increment
committed and pushed by Dev as 9185f1a (record `git-record-2026-10-15-1250`): eight new staged
trio tests and six GenerationTest tests, every report-only headline unchanged, including
zero pending mods actors in the file-only log checked by Codex. Before it:
**768 tests / 54 suites**, verified by Dev's run on 2026-10-15 at commit 78bff9d (the Create/Update and
Editor-rules increments, §3 *Create and Update* and *Editor-domain rules*, one commit, record
`git-record-2026-10-14-1217`; EditorTest +12, DreamsTest +4, DomainOntologyTest +1), with every report-only
figure unchanged — no main-corpus TYPE was added, and the transitive codec eligibility it carries is
byte-identical over the main corpus. Before it: **751 / 54** at f4336a4 (the Delete increment, §3 *Delete*,
record `git-record-2026-10-14-1136`; DomainOntologyTest +1, EditorTest +1, DreamsTest +2), committed by Dev on
2026-10-14 after the gate — its grep output was not pasted, but 768 = 751 + 17 as predicted, so the figure is
corroborated, not read. Before it:
**747 / 54** at 799e9ae (the Read increment, §3 *Read*, record `git-record-2026-10-13-2158`; EditorTest +1,
DreamsTest +2), Dev's run on 2026-10-14, every report-only figure unchanged. Before it: **744 / 54** at 5057a5c (the Request-family
increment, §3 *The Request family*, record `git-record-2026-10-13-1311`; DrakeParseTest +1, DreamsTest +2;
its two engine fixes byte-identical over the main corpus), Dev's run on 2026-10-13. Before it: **741 / 54** at 6869e47 (the delivery, CRUD and
initialization increments, §3 *Delivery*, *User defines the requests*, *Initialization*, one commit, record
`git-record-2026-10-12-1413`; EditorTest +1, DreamsTest +1, `InitializationTest` 6 new, the 54th suite),
Dev's run earlier on 2026-10-13. Before it: **735 / 53**, Dev's run
on 2026-10-12 on the same tree before the third increment; before that **733 / 53** at efa9085 (the composition increment, §3 *Composition: the Editor holds
draco's innate ontology*, Dev's run earlier the same day), with the parse-scope and
surface-loss rows below moved by the one corpus type it added and every other figure unchanged. Before it:
723 / 52 at d181e64 (derivation, 2026-10-10), 713 / 51 at 462cde6 (the first authoring slice, 2026-10-09),
701 / 50 at f54da3f (2026-10-07). The day
before: 713 / 51 at 462cde6 (the first authoring slice); before it 701 / 50 at f54da3f on 2026-10-07. Progression: 575 at `6f5a8bb`, then five per-type tests each for `gendrake.Emit`,
`generator.EmissionReceived` (`SurfaceReceived` until 2026-09-10) and `gendrake.Emitter`, plus the two gates of `GenDrakeTest`,
the first suite that fires a generator transform as rules — which also moves the two type
COUNTS below — 93 draco types in scope, 103 measured — and none of the loss figures; then one
structural test in `DrakeParseTest` for the `++` operator (2026-09-10); then `draketarget.DomainLine`
(five per-type tests) and its own two-test suite `DomainLineTest` (2026-09-11), which moves the
type counts to 94 in scope, 104 measured; then `gendrake.DomainLineOf`, the first member of the
transform domain (2026-09-11), to 95 and 105; then one more `DrakeParseTest` test for the
call syntax's at-most-once rule (2026-09-16); then one structural `DrakeParseTest` test for the
four type forms (2026-09-17); then one for the header's type parameters (2026-09-17); then the
`draco.drake` Presence family — three types, their per-type tests and a `DracoGenTest` group test
(2026-09-17), which moves the type counts to 98 in scope, 108 measured and GenDrake to 96 of 96; then
`fold` on the family and its own two-test suite `PresenceTest` (2026-09-17); then one `DrakeParseTest`
test for `now` (2026-09-17); then a `PresenceTest` test that a Present never evaluates `fold`'s default
(2026-09-18); then one that a factory argument is evaluated on first read and never if unused
(2026-09-18); then one that `ifThenElse` never evaluates the branch not taken (2026-09-20); then one `DrakeParseTest` test for the operator layer and the lambda
(2026-09-21); then one for the parenthesized sub-expression and the minimal pair (2026-09-21); then one for `bracket`
(2026-09-22) — **627 tests / 44 suites**. The Text increment adds five corpus tests and
four tests in `draco.drake.TextTest`: **636 tests / 45 suites passed** in Dev's full
sbt run; all report-only figures matched the then-current baselines. A direct compiled-class probe also passed 506 tests / 5 suites (TextTest, DracoGenTest,
DrakeGenTest, DrakeParseTest, GenDrakeTest); it measured 99 draco types in scope, 109 measured,
one surface loss, and GenDrake 97 of 97. These
are the headlines those tests print. They go to the console
logger, not to the per-suite files, so they have to be caught off stdout (a file-only `DrakeGenTest` row, the mods
pending-surface count, sat below until 2026-11-03, when a missing surface became a per-type failure):

```bash
sbt test 2>&1 | tee /tmp/sbt-test.log | grep -E "GEN MAP|surface losses|parse scope|host text|type leaves|PON CORPUS|CANONICAL|scenario in|forest runs|GenDrake runs|DomainAspect over|DracoAspect over|RuleAspect over|ActorAspect over|Uses over|CodecAspect over|Definition over|TypeForm over|Expression over|Element over|Formal over|Slot over|Refusal over|CO-DECLARATION|error|Failed|FAILED|^\[info\] Tests:"
```

| test | headline | baseline |
|---|---|---|
| `PonCorpusTest` | PON corpus | 80 numbers, 550 expressions, 42 discrepancies |
| `PonCorpusTest` | canonical check | 80 numbers, 7 differ from generated canonical |
| `SubtypeFactVisibilityTest` | rete subtype visibility | CO-DECLARATION DROPS THE FACT (categorical, not a count) |

A number here disagreeing with a run means one of two things, and both are worth stopping
for: the run regressed, or this table went stale. **The commit that legitimately moves a
number updates this table in the same commit** — the same discipline the CHANGELOG entry
and the git-record already follow, and for the same reason: a figure nobody is obliged to
maintain is one nobody can trust. The alpha.6 notes still quote 16 surface-loss fields;
that was true when written and became 15 at `324556c`, which is exactly the drift this
table exists to make visible.

**Verified domain-aspect increment (2026-09-22):** two new definition-backed types,
`draketarget.DomainAspectText` and `gendrake.DomainAspectOf`, add ten corpus tests;
the new six-test `DomainAspectTest` brings the full count to **652 tests / 46 suites passed**.
GenDrake emitted 99/99 definitions. The new section test reproduced all 101 complete
domain sections, including the parameterized domain omitted by the retained DomainLine
compatibility test, with zero exclusions. All report-only figures matched the then-current table.

**Verified Draco-aspect increment (2026-09-28):** two new types add ten corpus tests
and DracoAspectTest adds seven focused tests. Dev's full run passed **669 tests / 47
suites**, with no failures or aborted suites and all report-only baselines matching.
An isolated compiled-class probe had passed **538
tests / 7 suites** (DracoAspectTest, DomainAspectTest, DracoGenTest, DrakeGenTest,
DrakeParseTest, GenDrakeTest, SourceContractTest). GenDrake emitted 101/101 definitions;
both aspect probes covered 103 sections with none skipped. The Draco probe uses frozen
pre-migration sections for ActorAspect and BodyElement, whose authored sources remain
ahead of JSON. Both Drake and Scala projections were byte-identical before/after over
all 103 current JSON definitions. The full run also confirmed the table above and zero
mods actors pending Drake authoring in the file-only report.

Seven of these have since become ASSERTIONS and are deliberately not listed: the scenario
now projects, wires and runs under `ScenarioGenTest`, which fails rather than reports. So
does `GenDrakeTest`'s `GenDrake runs` line — in the capture grep for visibility, not here.
And since 2026-10-31 the example-domain gen map, which this table carried from 37 / 11 down to
39 / 9: `ExampleDomainsGenTest` now asserts 48 match / 0 differ / 0 error / 0 missing over the
example domains, and its `GEN MAP` line stays in the capture grep for the same reason.
And since 2026-11-02 the drake surface losses, which this table carried from 16 fields down to 0: `DrakeParseTest`
now asserts zero over the whole corpus (183 types) — a definition whose JSON is not the parser's reading of its own
surface fails the suite, listed by field — and its `surface losses` line stays in the capture grep too.
And since 2026-11-03 the scenario round-trip, which this table carried at 23 clean from its first reading: `ScenarioDrakeTest`
now fails naming each scenario surface the parser rejects or the emitter does not reproduce, and its `scenario in` line stays
in the capture grep too.
And since 2026-11-03 the mods pending-surface count, file-only since 2026-07-17 and zero since Yaml took its surface: every mods
definition's `DrakeGenTest` test fails by path when its `.drake` is missing, as the main walk's always did, and the report-only
line is retired — nothing in the per-suite log need be read.
And since 2026-11-04 the parse-scope hold-back, which this table carried at 0 from its origin: `DrakeParseTest`'s "types held back"
test now fails naming each definition its filters drop from the round-trip gates — a codec discriminator, a missing surface — over
the main and the mods corpus alike (the mods half was never counted before), and its `parse scope` line stays in the capture grep.
Moving a measurement into an assertion is the goal; the table should shrink over time. The two PON rows are outside
that goal until Dev resumes PON work (the suspension of 2026-11-03, §1 above and the dated paragraph at the end of this file).

**Where things are recorded** — distinct artifacts and jobs, do not conflate them:

| artifact | holds | who writes it |
|---|---|---|
| auto-memory (`MEMORY.md` + notes) | tool-local retrieval aids for conventions and feedback; shared decisions must also be in project documents | the active agent, as work happens |
| GitHub Issues | work to do; decisions deferred | only with Dev's approval |
| `draco-git-record/` | audit trail — one file per commit, containing the commit message | this session, before the commit |
| `CHANGELOG.md` | the *fact* of each change, for a reader outside the tree | this session, **in the same commit as the record** |
| `draco-dev-journal/` | sourced historical narrative, preserving dialogue and corrections | Claude Code or Codex; Cowork may also contribute when Dev assigns it |
| `DEVELOPMENT_HANDOFF.md` | current checkpoint, evidence, open decisions and documentation coverage for the next agent | the outgoing agent; the incoming agent verifies it against the tree |

**Journal authorization (Dev, 2026-09-23).** Claude Code and Codex both have explicit
permission to maintain the journal, DRACO.md, README.md and project-embedded continuity
records during development and handoffs. This supersedes the Cowork-only restriction;
no separate Cowork handoff is required. Preserve the journal's source and format rules,
and distinguish verified facts, Dev's decisions and model proposals. This permission
does not authorize sbt, commits, pushes, new GitHub issues or unrelated changes.

**The CHANGELOG entry is written with the git-record, not at release time.** Both go in
the commit they describe. The record carries the reasoning; the CHANGELOG carries one or
two sentences of observable fact under `[Unreleased]`. Attaching it to a step that already
happens is the point — this file fell two and a half months behind when it depended on
remembering.

**Git-record filenames use `git-record-YYYY-MM-DD-HHMM` in local project time.**
Use the record heading to describe its purpose. Dev restored this convention on
2026-10-05; committed descriptive-suffix records remain historical exceptions.

**Commit messages go through a file, never a heredoc.** A long `git commit -F - <<'EOF'`
breaks on paste and the remainder runs as shell commands. Write the message to a file and
use `git commit -F <file>`. When a commit is meant to be path-scoped, put the pathspec on
the *commit* (`git commit -F msg -- <paths>`) — the IDE auto-adds new files, so a scoped
`git add` does not scope the commit. A NEW file must be staged before a path-scoped commit: a pathspec matches only files git
already knows, so a block that Dev may run from a terminal, where the IDE has staged nothing, begins with `git add` of the new
files (2026-12-24, after one refused block). **A staged rename cannot be path-scoped:** its source path
matches nothing once the index drops it (`git add -A -- old` is fatal), and a pathspec naming only
the destination commits the add without the delete. The same holds for a never-committed file
whose deletion is staged. When the tree holds a `git mv`, verify `git status --short` shows only
the intended set and commit WITHOUT a pathspec (2026-10-13, after two failed blocks).

**Model-authored prose is not Dev's intent.** Issues, memory notes, and review documents
in this repo are largely model-authored and Dev-tolerated. Cite them as prior reasoning to
re-examine, never as Dev's authority or specification.

---

## 2. The gates, and what a failure means

Three suites pin the corpus. Knowing which one failed tells you what is actually wrong.

| gate | pins | a failure means |
|---|---|---|
| `DracoGenTest` | `DracoGenerator.generate(X.json)` ≡ hand-written `X.scala`, whitespace-normalized, for every definition | the JSON, the Generator, or the Scala moved without the others |
| `DrakeGenTest` | `Drake.emit(X.json)` ≡ hand-written `X.drake` | the emitter or the surface moved |
| `DrakeParseTest` | `emit(parse(source))` ≡ source, and `parse(emit(td))` ≡ td | the parser and emitter disagree, or a value form is not carried |

`DracoGenTest` compares **text and never compiles**. It is nonetheless a compile check in
effect, transitively: generated output is pinned to the hand-written files, and sbt
compiles those. Do not "fix" this by adding compilation — the guarantee holds. Since
2026-10-31 `ExampleDomainsGenTest` is the same gate over the 48 example definitions under
`src/mods/resources/domains` — 48 match / 0 differ, asserted — and sbt compiles those files
too; it was a report-only map, 9 differences at its last reading, until the four ConsumeReport
trios took their surfaces and the last nine example companions became the generator's output.

`comparisonOnlyExcluded` is `Map.empty`: no hand-written customisation remains under
`src/main/scala/draco/`. Keep it that way. If generated output is wrong, fix the JSON or
`DracoGenerator`, not the Scala.

---

## 3. Orientation — what is actually true

Compact by intent. Architecture detail belongs in `README.md` once that file is corrected
(§5); this section exists so a session is not misled in the meantime.

**Type system.** `DracoType` is a one-member trait (`val typeDefinition`).
`TypeDefinition extends Aspects { val typeName }`, and `Aspects` is **five** slots:

- `dracoAspect` — typeParameters (the header's formals, `[TypeParameter]`, 2026-10-21), superDomain, modules,
  extensible, derivation, elements, factory, globalElements
  (`derivation` is `[draco.format.dracon.Dracon]` since 2026-10-17, previously `[Json]`: a TypeName object for a draco parent, a type-form node
  for a FOREIGN one — Dictionary's `{"{}": ["K", "V"]}`; read names through `DracoAspect.parents`)
- `domainAspect` — typeName (self-loop for a domain, container pointer otherwise), elementTypeNames,
  source, target (both present = a **transform domain**; role is presence, as everywhere else)
- `ruleAspect` — Presence(RuleAspect), carrying pattern and action when Present
- `actorAspect` — Presence(ActorAspect), carrying messageType, start, message and signal when Present
- `codecAspect` — discriminator, payload (field names selecting direct Dracon payloads; 2026-10-18)

**Role is presence, not name.** A type is a rule because it carries a `ruleAspect`, an
actor because it carries an `actorAspect`. Generated objects take the bare authored name —
no `Rule` or `Actor` suffix, and no `.rule`/`.actor` filename suffix. Every generated trait,
a rule's included since 2026-11-09 (GitHub #50), is spelled by `traitDeclaration` and so derives
the rooted parent: `trait Completeness extends DracoType` beside `object Completeness extends App with DracoType`.

**`TypeElement`** is a sealed family of **twelve** kinds — Fixed, Mutable, Dynamic, Local,
Parameter, Monadic, Condition, Action, Pattern, Variable, Factory, Case — all extending
`Primal[draco.format.dracon.Dracon]` since 2026-10-17. Its payload is still a JSON node: either a host-opaque source string or a
single-key `{op: [operands]}` expression tree. **`valueType` holds Dracon on the same terms since 2026-10-17**
(the JSON-node representation dates to 2026-09-16) — a string is the type's authored text (all of the corpus today), an object
is a type-form tree (the parser trees the four forms since 2026-09-17); every consumer reads it through
`TypeForm.text` (`e.valueType.text`), and the engine spells it for the target once, in
`targetTypes`. Every element also carries `now: Boolean` (default false, elided), the strictness
override of drake.dlt EVALUATION, and since 2026-11-14 `typeParameters: [TypeParameter]` (default empty, elided), a method's
formals — declared on the family as `parameters` and `body` are, supplied by Dynamic's factory alone, so the carrier is unchanged. JSON uses a `"kind"` discriminator;
`Codec.sub` narrows the parent codec.

**`TypeName`** is `name` + `namePackage` + `typeParameters`, with derived `namePath` and
`resourcePath`. It compares **structurally** (GitHub #37). Its type parameters are the ACTUAL ARGUMENTS of a
REFERENCE (Dev, 2026-10-21): each is Dracon holding a JSON node on the value-type terms (wrapped since
2026-10-17; tree syntax since 2026-09-17) — a string is the authored text, a tree a type form, and the parser
builds the tree for every reference argument (`(S, T)` an Objective) — read as text through `TypeForm.text`
and spelled for Scala at each render site, because identity is not rewritten in place. A reference is
abstract iff any position contains a variable at any depth, and only a fully concrete name can be the
derivation for an atomic term; so `Dictionary(K, V)` ≠ `Dictionary(TypeName, TypeDefinition)`. A DEFINITION's
own name carries NO parameters: its header's FORMALS — `type Coordinate(T <: Product)` — are `TypeParameter`
records (name, optional upper and lower bounds as type forms, the record a method's formals use) held in
`DracoAspect.typeParameters`, and the definition is keyed bare, as Uniqueness, self-declaration and the
ontology always keyed it.

**Companion convention.** Every generated companion is:

```text
object X extends App with DracoType {
  override lazy val typeDefinition: TypeDefinition = TypeLoader.loadType(TypeName("X", _namePackage = Seq(...)))
  lazy val dracoType: Type[X] = Type[X](typeDefinition)
  lazy val domainType: Domain[Container] = Domain[Container](typeDefinition)
  // plus derived codec, apply, Null; ruleType / actorType where the aspect is present
}
```

The kind-val is named for the kind — `dracoType`, `domainType`, `ruleType`, `actorType`.
There is no `typeInstance` and no `*Instance` trait.

**Loading.** `TypeLoader` owns it, not `DracoGenerator`:

```text
TypeLoader.loadType → tryLoad → draco.generator.carrier.DefinitionPath.default.source(resourcePath) → readDefinition
```

The loader path speaks `Presence`, not the host's option, since 2026-09-18: `source`, `readDefinition`,
`loadFromResource` and `tryLoad` declare `draco.drake.Presence(T)`, convert once at the host boundary with
the `presence` symbol, and chain with `fold`; `Dictionary.get` keeps `Option` because it overrides `Map.get`.
`rooted` appends the universal root to any definition carrying no NAMED parent — an absent
derivation is the common case, a solely foreign one (`Dictionary`, whose parent is a type form) the
other — so no definition in the corpus spells `DracoType`. An EMPTY package is not "foreign": it is
the nameless domain, draco's default package, whose whole identity is the empty path (Dev, 2026-09-20).
It has no companion, no dictionary entry and no name; `src/main/resources/.drake` (the one line `domain`)
and `.json` are its anchor for the parser and emitter, and nothing permanent may refer to it.

`DefinitionPath` — in `draco.generator.carrier`, the generator's source side, where host
realization is the content rather than a leak — holds `roots: Seq[URI]` explicitly and
resolves unique-or-error: more than one root carrying a name is a hard error, because order
cannot survive projection to another target language. `hostRoots` derives the default from `java.class.path`; it is one
realization, not the definition, and a path can be constructed without a classloader. A
missing definition yields a typeName-only stub, which is legitimate; `TypeDefinition.isStub` is the one definition of
"stub" (all four role and structure aspects empty; 2026-11-09, GitHub #47), which TypeLoader's by-name `isStub`, the
Completeness rule, `DomainBuilder` and the inspection scripts reference.

**`DracoGenerator` dispatch** (`src/mods/scala/draco/DracoGenerator.scala`, the hand-written
engine — renamed from `Generator` on 2026-09-08 so the definition-backed `draco.Generator(T)`
can own the name) normalizes at the entry
with `TypeLoader.rooted` (absent derivation means derives-`DracoType`) and `targetTypes`
(every value type takes the target's spelling here, through `targetType` — a type-form tree by `scalaType`, a
name leaf as authored but for the one `draco.drake.Text` row; the string-era `{K,V}` rewrite was removed on 2026-11-29 — the *only* place a Scala type spelling
is produced; a TypeName's parameters are spelled at each render site instead, because identity
is not rewritten in place). It then dispatches six ways: two-or-more role aspects → composed;
rule; actor; domain; object-only; plain type.

**Evaluation is lazy by default, `now` overrides** (drake.dlt EVALUATION, 2026-09-17): a `fix` or `loc`
inside a method, action or factory body renders `lazy val` (step 1); a method parameter is by-name,
`_x: => T`, bound once by a `lazy val x = _x` prelude (step 2, 2026-09-18); a factory parameter is by-name
too, and the factory body is its prelude — a bodiless factory binds `override lazy val x = _x`, a bodied
one reads `_x` inside its lazy members (step 3, 2026-09-18); the actor-minting `factory ActorType`
follows the same convention, `def actorType(_consumer: => M => Unit)` with `lazy val consumer =
_consumer` as the minted actor's first member (step 4, 2026-09-18; the parameter was the host's `ActorRef[M]`
until the consumer form landed the same day — see drake.dlt VALUE-TYPES). `now` before a member keeps it strict and is a reserved word; it is
required where the target binds the signature — a host method met (TypeName's `equals`, Dictionary's
`Map` operations, CLI's `main`) or a method used as a function value (TypeLoader's two).

**DRAKE** is draco's own definition surface — `X.drake` beside every `X.json`.
`Drake.emit` and `Drake.parse` are mutual inverses in `src/mods/scala/draco/Drake.scala`;
`DrakeCLI` offers `emit | parse | check`. Whitespace is insignificant. Three bracket rules:
name lists always bracketed, keyword blocks never, openers bracket themselves. References
are bare in the referring type's own package, qualified elsewhere, and written as a type
expression when the referent is outside every draco domain (`Dictionary` derives `{K, V}`).
Value types are
`[T]` Seq, `{T}` Set, `{K,V}` Map, their mutable versions `[T]+`, `{T}+`, `{K,V}+` (2026-09-20; `mut {T}` retired),
`F(A,B)`, `A -> B`, tuples, and `()` the unit type — the empty Objective (2026-10-21). The full spec is
`src/main/resources/draco/drake.dlt`, which is current and authoritative.

**Caveat, and it matters if you author drake:** `Drake.parse` trees every VALUE TYPE as one of
the four type forms (2026-09-17; no host-text type form remains since `[T]+` landed on 2026-09-20), and
builds expression trees for calls — `f(a, b)`, positional then `name:value`, one glued token split
at depth-0 parentheses, commas and dots (2026-09-16; the `parameters`/`par` call form, its `[ ]`
argument brackets and `.member` chain lines are RETIRED) — tuples, collection literals `[x, y]` /
`{a, b}` (2026-09-20), the INFIX OPERATOR LAYER — `* / %`, `+ -`, `++`, the six comparisons, `&&`,
`||` and `->`, read flat and reassociated by Haskell's Prelude fixities with the arrow loosest of all
(2026-09-21; `++` alone since 2026-09-10) — and a LAMBDA `\p1 p2 -> body`, the `\` node, whose body
takes everything right of its arrow (2026-09-21). A run trees only when every operand is ONE token
or the lambda; a run with a several-token operand — a host `if`, a `new`, a block — stays whole as a
host-opaque string in *drake* form, which `DracoGenerator.expression` would pass verbatim into
Scala, so the parser never hands the engine a tree with the wrong scope. A parenthesized group
holding an expression the parser reads DISSOLVES into its tree, and each renderer writes back the
minimal pair by its own target's fixity (2026-09-21) — so an authored redundant pair does not survive
re-canonicalization. `=>` is never a drake token: it is the Scala target's spelling of the lambda node. Host text that still
carries the target's own syntax in a value — a `=>` or placeholder lambda, `try`, `new`, a host `if`, a block — is bounded
since 2026-11-10: `HostTextTest` asserts it sits only in eleven named SEAM definitions (the Dracon wrapper, CirceCodecs,
DefinitionPath, Rule's knowledge service, the circe decode in CLI and TypeLoader, the four OriginateReports' runtime lookup,
TransformBinding), 21 leaves of 1997, at recorded counts; a new one elsewhere fails by file and leaf. The JSON corpus is re-canonicalized from the drake after each parser step (`DrakeCLI parse
X.drake > X.json` with the compiled parser; 2026-09-16 for calls, 2026-09-17 for type forms, 2026-09-21 for operators and lambdas). BodyElement and ActorAspect were re-canonicalized
on 2026-10-22, removing the last two exceptions; format/json/Value came off the list on
2026-09-21 when its conditionals became `guard(c).ifThenElse(t, e)`. Parse IS the authoring path: a surface is
authored in drake and its JSON is `DrakeCLI parse` of it, as every trio of the October sessions was; GitHub #61 was
closed on 2026-11-04, and this sentence said "a measurement tool, not yet an authoring path" until the verification of
2026-11-08 found it the stale side.

**Tiers.** `src/main/scala` is definition-backed. `src/mods/scala` compiles into the same
package tree and holds the hand-written engine: `DracoGenerator`, `GeneratorCLI`, `Drake`,
`DrakeCLI`, `Expression`, `DomainBuilder`, `Assembly*`, `SourceContract`. mods → main is
allowed; main → mods is not. Whether mods is now *the* engine tier rather than a
speculative layer is an open question for Dev.

**Domain-aspect generation (2026-09-22).** `draketarget.DomainAspectText` owns complete
domain-section layout; `gendrake.DomainAspectOf` maps from TypeDefinition, reading the
super-domain from DracoAspect and the other fields from DomainAspect. `Drake.emit`
uses this generated transform, which reaches the running Emit/EmissionReceived flow.
The transform receives type-parameter spelling as an explicit callback, supplied by
the existing Drake type-form renderer; it never calls back into the full emitter.
`DomainLine` and `DomainLineOf` remain compatibility helpers, not full aspect renderers.

**Draco-aspect generation (2026-09-28).** `draketarget.DracoAspectText` owns the type
section's layout; `gendrake.DracoAspectOf` maps the header, derivation, modules,
extensibility, elements, factory and globals. It preserves own-package reference
elision, reconstructable-root elision and implicit versus explicit factory results.
`Drake.emit` delegates to it through `dracoAspectText`. Four explicit callbacks retain
parameter/type-form/value-type-slot spelling and element-body rendering in Drake;
the generated main types do not depend on mods classes. Super-domain output remains
in the domain section and owned by DracoAspect. This is Drake output only: the
Scala generator and GenScala have not been migrated. Rule/actor rendering and codec
rejection retained their existing behavior then; the rule section crossed on 2026-11-10 (next paragraph).

**Rule-aspect generation (2026-11-10).** `draketarget.RuleAspectText` owns the rule section's layout
(the `rule` head, `pattern` with `variables` and `conditions`, `action`; each block elided when empty,
a present-empty rule the one line, an absent one nothing) and `gendrake.RuleAspectOf` maps a
TypeDefinition onto it, taking element rendering as the explicit `(TypeElement, Int) -> [Text]`
dependency DracoAspectOf receives. `Drake.emit` delegates through `ruleAspectText`. The ACTOR section
crossed the same day: `draketarget.ActorAspectText` (the `actor` head, the `messageType` line, the
`start` / `message` / `signal` blocks) and `gendrake.ActorAspectOf` (the message type spelled as the
type section spells a reference — own package bare, else package words — with type-parameter spelling
and element rendering as explicit dependencies), through `actorAspectText`. The RECORD and the CODEC
section followed, also that day: `draketarget.UsesText` / `gendrake.UsesOf` (the bracketed list, each
identity as package words then the name) and `draketarget.CodecAspectText` / `gendrake.CodecAspectOf`
(the payload list), through `usesText` and `codecAspectText`. ALL SIX sections of the surface are
definition-backed. The ASSEMBLY crossed last, the same day: `draketarget.DefinitionText` owns the
order of the six sections and their joining (the empty ones dropped, one line break between the rest,
one at the end) and `gendrake.DefinitionOf` composes the six section transforms from a definition and
the four rendering dependencies DracoAspectOf receives, through `definitionText`. `Drake.emit` is its
three guards (a duplicate or malformed payload field, a discriminator — refused before anything
renders) and that one call; what stays hand-written on the drake side is the guards and the
renderers the transforms call back into (GitHub #11). Drake output only, as above (the Scala side began on 2026-11-29: `genscala.TypeSpellingOf`, deriving `scalatarget.Spelling`, spells a type form for Scala and the engine's `scalaType` delegates to it; the Scala operator precedence table is `scalatarget.Precedence` and its symbol table `scalatarget.Symbols` since the same day, and the Scala expression renderer is `genscala.ValueSpellingOf`, the engine's `expression` its refusal and one call). The first RENDERER crossed on
2026-11-11: `gendrake.TypeFormOf` maps a type form (a name leaf or one of the nine tree nodes) onto drake's spelling,
recursively, deriving `draketarget.Surface`; the emitter's `drakeType` delegates to it, and `TypeForm.neutral` stays
as the text of a tree for every other reader. The operator fixity table the parser and the expression renderer read is
the definition `draketarget.Fixity` since 2026-11-12, and the EXPRESSION renderer crossed the same day:
`gendrake.ExpressionOf` spells a value tree with the minimal parentheses, and `Drake.expression` delegates to it after
refusing a value outside the tree language.
The ELEMENT renderer crossed last, the same day: `gendrake.ElementOf` spells an element at a level as its member lines
(leaf line, dyn block, case-branch), reading a method's FORMALS from the element itself since 2026-11-14 (`element.typeParameters`, declared on TypeElement; an explicit
dependency of the emitter's for the day before) and spelling each through `gendrake.FormalOf`, the one definition of a formal's text since 2026-11-13
(`V1 >: V`, `T <: Product`), which the header in DracoAspectOf reads too; `elementLines` refuses a malformed element and delegates. Since 2026-11-14 the
section transforms spell their own TYPES: a type form through `TypeFormOf`, a value-type slot through `gendrake.SlotOf` (the form,
parenthesized when an arrow is at the top), so DracoAspectOf, DomainAspectOf, ActorAspectOf and DefinitionOf receive no type spelling
and since the same day they render their own ELEMENTS through `ElementOf`, the emitter refusing a malformed definition once, ahead of rendering
(`refuseDefinition`): DracoAspectOf, RuleAspectOf, ActorAspectOf and DefinitionOf receive the definition alone, and every callback the paragraphs
above describe is gone. The FAILURE FORM is data since the same day: `gendrake.RefusalOf` returns the `draco.Problem`s that refuse a
definition a surface — the three codec refusals first — and `Drake.emit` raises the first; the first ELEMENT refusal followed, also that day: `gendrake.ElementRefusalOf` returns a kind
with no keyword as a Problem, recursively, over the walk of the rendered elements `RefusalOf` now makes (`codecProblems`, `elementProblems`, `problems`),
a value outside the tree language as one Problem per reason of `gendrake.ValueRefusalOf` (which `Drake.expression` raises from too, reading
`Dracon.keys` and `Dracon.compact`), and a block carrying a value outside its body; and since 2026-11-15 invalid method formals, each reason of the core
definition `draco.FormalsRefusalOf`, which the parser and the Scala generator read too and raise from — no refusal is hand-written. No renderer of the drake surface is hand-written: the two
hand-written renderers kept as test references (`handExpression`, `handElementLines`) were removed on 2026-11-13, and
ExpressionOfTest and ElementOfTest compare the definitions with the authored surfaces instead.
The keyword of each element kind is read from the definition
`draketarget.Keyword` since 2026-11-12 (an element carries its kind's definition, so the kind is that definition's name),
and the parser's member keywords are that table's values. Its two string-era respellings — a host empty collection onto
`[]` / `{}`, an element name `f[T]` onto `f(T)`, with the parser's inverse of the latter — were removed the same day:
a value and a name are carried as authored, and HostTextTest asserts no definition needs either.

**Domains.** `draco` (root), `draco.base`, `draco.primes`, `draco.format` (+ `dracon`,
`xml`), `draco.rete`, `draco.drake` (the runtime: `Presence(T)` / `Present` / `Absent` with `fold` and `ifThenElse` as dispatch, 2026-09-17 and 2026-09-20; a Boolean reaches `ifThenElse` through the `guard` symbol), `draco.draketarget`, `draco.generator` (+ `carrier`),
`draco.genscala`, `draco.gendrake`, `draco.scalatarget`. Domains are
peers in the `DomainOntology`, not hierarchical. **The cross-domain structure is the DOMAIN
ONTOLOGY since 2026-10-09** (Dev: an operational ontology built from domains and their intra- and
inter-relationships; `DomainDictionary` was the expedient name); "dictionary" now means only a
domain's own `TypeDictionary`. Say ontology for the whole, dictionary for a domain's members. Example domains live in
`src/mods/scala/domains/` (the World / media chain).

**Service staging (2026-09-30).** `draco.service.Service` is a self-declaring peer
domain under `src/mods/{resources,scala}/draco/service`. Its initial trio was generated with
no members. It is the intended neutral home for service capabilities and
configuration, ahead of target-language ZeroMQ wrappers, not a running service.
Do not add it to Draco's member list: use explicit DomainOntology composition.
The main-corpus gates do not scan staged draco definitions; ServiceTest provides
five explicit projection, loading, validation and dictionary/generation checks.
The focused ServiceTest + DomainBuilderTest probe passed 15 tests / 2 suites;
Dev's full suite passed 674 tests / 48 suites on September 30. Existing corpus report
counts stay unchanged because this definition is outside those scans.

**Drake REPL staging (2026-12-31).** `draco.drakerepl.DrakeREPL` is a self-declaring domain under
`src/mods/{resources,scala}/draco/drakerepl`, deriving the existing `draco.REPL(L)` applied to `draco.drake.Drake` (the direction
`GenDrake` derives `Generator(DrakeTarget)`). It is to be a drake read-eval-print loop that operates as a domain with rules (Dev,
2026-12-31): READ a line of drake against a draft, EVAL by the loop's own rules over the draft with no held ontology touched, PRINT
the draft as canonical drake or JSON; SUBMIT is a command outside the loop that hands the text to the User actor, which makes the
`Latent`. It is a draco domain, not a dreams one; `UserCLI` is a type in `draco.dreams.user` that uses it, not a domain. Do not add
it to Draco's member list or to `DomainBuilder.canonical`: compose it explicitly, as Service is. Its first member and first fact is `Draft` (2027-01-01): `fix text Text`, the drake the acting
user has had read so far, AS TYPED and not canonical, one definition per draft; the definition, the canonical drake and the JSON are
DERIVED from the text and never carried (none is built yet); a line is read by rereading the whole text with the line appended. A
scope that reads a member must DECLARE the domain — the canonical scope alone refuses `Draft`'s domain pointer as an unknown type —
so tests take `draco.drakerepl.DrakeREPLScope` (test tree), as ResolutionRecordTest's fixpoint does for `draco/drakerepl`. No rules
or actor yet; what a line is, what fires, and where the drake readers live are open. `DrakeREPLTest` and `DraftTest` supply six
explicit gates each; see `src/mods/resources/draco/drakerepl/README.md`.

**Service plan (Dev decisions, recorded 2026-10-05; not implemented).**
ServiceConfiguration contains Assembly. The primordial service supports external
creation/modification of domain/type definitions and domain-ontology composition;
the first increment is authoring, validation and composition. Generation and activation
are later explicit operations. An endogenous initialization client uses existing
actors/messages and canonical JSON definitions, independently of the ZeroMQ track.
The consuming project owns persistence. Parsing remains rule-owned and dispatch
uses the active dictionary. See src/mods/resources/draco/service/README.md for the
shared plan and src/mods/ZEROMQ_CODEC_CONTRACT.md for the next integration proposal.
The empty Service anchor is committed in 604aff2; proposed envelope/socket/codec
choices are not settled. Journal coverage reaches chapter 104; the first authoring slice landed
2026-10-09 (below).

**ZeroMQ bridge staging (2026-10-05).** Service now contains TextOutput, the neutral
Text -> Boolean send capability (queue acceptance only). Root pins JeroMQ 0.6.0.
The handwritten mods bridge uses existing Draco actors/rules, bounded queues and
one socket-owning thread. JSON parsing, exact ontology resolution and output wrapping
remain rule actions. The executable loopback PAIR/single-frame fixture forwards the
payload to a JSON-input actor and returns typed-output JSON to the same peer; those
protocol choices are provisional. No authoring, initialization client, new codec syntax
or persistence is implemented. Direct compiled-class probe: 548 tests / 7 suites,
existing measured baselines unchanged. Dev's full run passed 685 tests / 49 suites
on October 5, with zero failures/aborts and unchanged report-only baselines, including
zero pending mods actors in the file-only Drake report. See the contract for limitations.

**Dreams name skeleton (2026-10-07).** draco.dreams.Dreams,
draco.dreams.editor.Editor and draco.dreams.user.User are empty, self-declaring
peer domains with trios under src/mods/{resources,scala}/draco/dreams. The old main
Dreams trait is replaced by generated staging source under the same fully qualified
name. Package nesting implies neither domain membership nor super-domain inheritance.
The legacy draco.dreams.Service and Orion scaffolds remain separate, unregistered
Scala traits; they are not new domain definitions. DreamsTest supplies 16 explicit
gates. The direct probe passed 555 tests / 7 suites; Dev's October 7 full run passed
701 tests / 50 suites with zero failures/aborts and unchanged report-only baselines.
See the Dreams README for scope.

**Domain ontology and the first authoring slice (2026-10-09; 462cde6, Dev's full run 713 / 51).**
`DomainDictionary` is renamed `DomainOntology` — the DOMAIN ONTOLOGY, Dev's operational ontology built
from domains and their intra- and inter-relationships; today it still holds only the map and gains
`defines(typeName)`, true when any domain key or any member matches by name and package (parameters
ignored: a definition is keyed bare). `TypeDictionary` and `Domain` factories take an optional
`members [TypeDefinition]` and populate from it, name-matched within the domain's package, placeholders
for the rest — the core capability `DomainBuilder.define` used to supply from resources (it now loads and
delegates; `DomainBuilder.dictionary` is `ontology`). `DerivationResolvable` joins `var o DomainOntology`
and flags any NAMED parent `o.defines` does not know — no package filter (a foreign parent is a type form,
never a name) and no classpath lookup, so the validation sessions insert the ontology as a fact.
`SelfDeclaration` compares the whole TypeName. `draco.service.ServiceConfiguration` contains an
`Assembly`. `draco.dreams.editor` gains `Latent` (one domain in candidate form: `definition` +
`members`), `Actual` (the same + `problems`; `accepted` iff none; `domain` is a DYN deriving the
populated DomainType, because a `DomainType` factory parameter would emit an uncompilable codec) and
the `Editor` actor (`actorType(ontology, actual: Actual -> Unit)` then; `actorType(initial, actual, ontology)` since the
delivery increment below; message `Latent`): per message it
composes the candidate through `Domain(definition, members)`, the ontology that WOULD result, and fires
the four core rules in a fresh stateful session over the candidate's populated members. It never
consults the classpath and never mutates the ontology given. Latent and Actual operate on DOMAINS;
composing accepted Actuals and their relationships into the ontology is the NEXT increment, as are the
endogenous initialization client, a membership-reciprocity rule (a supplied member the domain does not
name is silently dropped today), duplicate-identity rejection, generation and activation. EditorTest
(13) and two ServiceTest tests are new; DreamsTest keeps the two empty anchors.

**Derivation, the ontology's first explicit relationship (2026-10-09, second increment; d181e64, Dev's full run 723 / 52).**
Dev accepted derivation as the first relationship the ontology carries, with PROVENANCE on the edge and
declared edges first. `draco.Derivation` is `child` + `parent` (TypeNames) + `declared` (default true).
`DomainOntology` PROJECTS `derivations` at composition — one edge per named parent of every composed
domain's own definition and members, read through `DracoAspect.parents`, never re-authored — and answers
`owns(domain, typeName)`, `defines(typeName)` (now `keys.exists(owns)`), `dependencies(domain)` (the other
domains a domain's edges reach: Base → Draco through Cardinal → Primal is the first inter-domain
relationship the ontology can state) and `including(domain)` (a new ontology with one more domain; the
one it is called on is untouched — this is how an accepted Actual's domain will join). `DerivationResolvable`
now reads the EDGES: a Problem when an edge whose child is the member names a parent the ontology does not
define. Consequence: a member fact the ontology does not compose has no edges and is not judged — the
Editor's provisional ontology includes the candidate, and the validation tests compose their danglers in
through `including`. INFERRED derivation (OWL-style classification: B carries every element of A by name
and value type ⇒ B derives A; Dev asked, the idea is not naive) is a LATER rule and will set `declared`
false. The Editor is untouched. One corpus type added, so the parse-scope, surface-loss, aspect-section and
GenDrake headlines each move by one: 104 draco + 10 mods in scope, 1 loss across 114 types, 104 sections
in both aspect probes, GenDrake 102 of 102 (table updated in this commit). `DomainOntologyTest` (5) is new.

**Composition: the Editor holds draco's innate ontology (2026-10-12; efa9085, Dev's full run 733 / 53).** Dev: the ontology
being built is draco's INNATE, ENDOGENOUS ontology — the framework's own domains plus the dreams
definitions as they can be accepted — "highly self-referential, and we need to be careful how it is
maintained"; the Editor may hold it "as long as that acceptance doesn't compromise the integrity of the
framework itself". Two guarantees carry that. (1) Acceptance never alters the running framework: the
ontology is data, generation and activation stay explicit later operations. (2) Acceptance never redefines:
`draco.Uniqueness`, a core rule joining `var m TypeDefinition` with `var o DomainOntology`, is a Problem for
every definition whose name is owned by more than one composed domain — over NAME + PACKAGE, PARAMETERS
FREE (Dev, same day: parameters compose references, not definitions; `Dictionary(K, V)` and
`Dictionary(TypeName, TypeDefinition)` both resolve to the one `draco.Dictionary`; a dreams user gets a
distinct definition by package arrangement, and only a second definition of the same atomic name in the
same package is refused). UPDATE-BY-IDENTITY: `including(domain)` now REPLACES a composed domain of the same
name and package instead of adding beside it, so a resubmitted domain is an update and Uniqueness judges
the replacement like any creation. The Editor is STATEFUL: `mut accepted` starts as the ontology it was
minted with; per Latent it builds `accepted.including(candidate)`, inserts EVERY composed domain and EVERY
definition of that provisional ontology plus the ontology itself, fires the five core rules (Completeness,
SelfDeclaration, DerivationResolvable, Uniqueness, CollectProblems) in a fresh session, and swaps the state
through `guard(problems.isEmpty).ifThenElse(accept(provisional), accept(accepted))` — only when every rule is
quiet. Validating the WHOLE resulting ontology is what stops an update from orphaning a dependent: dropping
a member another domain derives from is refused, naming the dependent. The Actual stays the report on one
domain; delivering the grown ontology to a caller came the same afternoon (next paragraph). The Draco actor's
own knowledge gains Uniqueness as a member rule. `UniquenessRulesTest` (2) is new; EditorTest pins the three
agreed cases — a sibling accepted earlier now resolves, a collision is refused, an update replaces in place
and cannot orphan. One corpus type added: 105 draco + 10 mods in scope, 1 loss across 115 types, 105 aspect
sections, GenDrake 103 of 103 (table updated in this commit).

**Delivery: the grown ontology reaches the caller through a consumer (2026-10-12, third increment; Dev's full run
735 / 53 together with the fourth, record 1413).** The initialization client's first design point, settled before
building. The Editor's state was readable by nobody outside it, and the ontology has NO CODEC (a domain holds a
`TypeDictionary` of definitions), so it cannot ride a message or the JSON-codable Actual. Dev accepted "the ontology
consumer on the Editor's factory": `actorType(initial: DomainOntology, actual: Response -> Unit, ontology: DomainOntology -> Unit)`
(the consumer was `Actual -> Unit` for an hour, until the fourth increment typed it by User's Response) — the starting
state is now `initial`, and per Latent, AFTER the Actual, `guard(problems.isEmpty).ifThenElse(ontology(accepted), ())`
delivers the new state on acceptance only. A rejection delivers nothing, so a caller keeping its last delivery
holds the current state. This is the consumer-of-M form of 2026-09-18, the one way draco actors reach anyone,
and it holds in any target. Rejected: the ontology on the Actual (the report on one domain); a query message
with a reply (the ontology would have to be a message). `()` is the first unit literal in the corpus: the parser
carries it as a leaf and both renderers write it back as itself. No corpus type added, so no headline moves (the
dreams domains are mods-staged, outside the scans).

**User defines the requests, Editor the responses (2026-10-12, fourth increment; same run, 735 / 53).** Dev asked
what the "client" is to their "User" and restated the original view: Editor and User support CRUD, User defining
the request types and Editor the response types. Accepted reading: the initialization client IS a User — draco as
its own first, endogenous user, not a new domain and not a Service type; Create and Update are the `Latent` (the
ontology decides which, by identity); Read and Delete are LATER request types; the `Actual` is the response. So
`Latent` MOVED to `draco.dreams.user`. Then the mutual dependency: Editor consumes User's request, a user consumes
Editor's Actual — a cycle the ontology can hold but a Haskell module pair cannot. Accepted: User declares
`Response`, the abstract reply (`problems`, `accepted`; elements, no factory — the Aspects precedent), and
`Actual` DERIVES it: `type Actual from draco dreams user Response`, the corpus's first cross-package `from`. A
qualified reference in a `from` header or a `messageType` line is SPACE-separated package words, like the domain
line; the dotted form parses as one package word. The Editor's consumer is `(draco.dreams.user.Response -> Unit)`,
so a user never names `Editor.Actual`; the dependency runs Editor → User only, and the ontology states it through
derivation, the relationship it already projects (`dependencies(Editor)` = {User, Draco}; `dependencies(User)` =
{Draco}). The generator carried the inherited `problems` into Actual's codec and factory and imported the parent's
package unprompted. User holds Latent + Response; Editor holds Actual alone. EditorTest 16 (net +1 over the two
increments), DreamsTest 12 (+1): 735 / 53, verified by Dev's full run with every headline unchanged.

**Initialization: draco builds its innate ontology as its own first User (2026-10-12, fifth increment; same
commit, Dev's full run 741 / 54 on 2026-10-13).** Dev accepted "the computed dependency order from an empty
ontology". `draco.dreams.Initialization` is the Dreams domain's FIRST member — Dreams is the constructing layer,
and the client must name both User (requests) and Editor (the actor), which neither may do without re-creating
the cycle the fourth increment removed. It takes the canonical domains as Latents (SUPPLIED, never loaded: the
consuming project owns persistence; the test supplies them through DomainBuilder) and ORDERS them from the
definitions — `owns`, `parents` (named parents outside the Latent), `ready` (every parent some supplied domain
owns is placed), `order` (a recursive dyn: a wave at a time, supplied order kept within a wave, a parent nobody
supplied is no constraint, the remainder appended unchanged when no wave forms, so a cycle cannot hang it).
Every loaded definition is rooted at DracoType, so Draco alone is the first wave. `editorType` mints the Editor
over `DomainOntology()` with the client's own consumers `note` and `keep`; `run(editor)` sends the ordered
Latents; `mut ontology` holds the last delivery — the first `mut` element in a plain type (trait `var`, factory
body `override var`). Nothing is hand-listed. THE RUN FOUND A DEFECT: Format, then XML, JSON and Value, were
refused — `Format(F)` is the corpus's one parameterized domain and self-declares bare (`domain draco format
Format`, as its members point at it), and the 2026-10-09 SelfDeclaration compared the WHOLE TypeName. Dev's
2026-10-12 principle decides it (parameters compose references, not definitions; a self-declaration points at
the definition, keyed bare): `SelfDeclaration` and `DomainBuilder.validate` now compare `namePath`. This
alignment was the model's application of Dev's principle; Dev CONFIRMED it on 2026-10-13. The
endogenous run then accepts all 18 canonical domains, and the ontology it builds defines the client itself.
`InitializationTest` (6) is new, the 54th suite; EditorTest's SelfDeclaration case now refuses a
self-declaration naming ANOTHER definition and accepts the bare parameterized one.

**The Request family (2026-10-13, Read's first design point; 5057a5c, Dev's full run 744 / 54).** The Editor is
one actor with one message type, so a second request needs a shared shape. Dev accepted "the Request family in
User": `draco.dreams.user.Request`, abstract (no elements, no factory, as ActorType); `Latent` derives it; User
holds Latent, Request, Response. The Editor's `messageType` is `draco dreams user Request` and its message body
is one branch, `case latent draco.dreams.user.Latent [ … ]` — the corpus's first cross-package case dispatch —
rendering `case latent: Latent =>` plus the generator's own `case _ => ()` catch-all (a Request with no branch
is a no-op). Read and Delete join as further branches without touching the message type again; in Haskell,
Request is the sum type and the Editor a function over it. Two engine gaps closed on the way: the case-head
parser took every lower-case-initial token as the binder, so a DOTTED type lost its binder and became the
branch's name (the type slot is a value type: a token whose last segment is upper-case is the type now); and
`externalImports` scanned only an action's top-level statements, so a `[T]+` inside the branch lost its
`mutable` import (the scan looks one level down). DrakeParseTest +1, DreamsTest +2; the gates are byte-identical
over the main corpus.

**Read: one domain by name, answered with an Actual (2026-10-13, Read's second design point; 799e9ae, Dev's full
run 747 / 54).** Dev accepted "Read naming one domain answered with an Actual". Two facts bounded it: a
domain is named as definitions are keyed (name + package, parameters free), and the ontology has no codec, so a
user reads it one domain at a time. `draco.dreams.user.Read` derives Request and carries `fix domain TypeName`;
User holds Latent, Read, Request, Response. The Editor's second branch, `case read draco.dreams.user.Read [ … ]`,
binds `owner` as `presence(accepted.keys.find(namePath ==))` and answers through the SAME Response consumer:
`owner.fold(Actual(stub definition naming the domain, [], [one Problem]), \d -> Actual(d.typeDefinition,
d.typeDictionary.elementTypes))` — the domain as the ontology holds it when owned, a refused Actual naming it
when not. A Read never touches the state and never delivers an ontology; two consecutive cases are one
dispatch. Nothing new on the Editor's factory or in User's response vocabulary. Rejected: a new response type
for reads; reading a member by name; one answer carrying the whole ontology. EditorTest 17 (+1), DreamsTest 16
(+2).

**Delete through `excluding`, the judgment shared (2026-10-14; f4336a4, committed by Dev after the gate — the
run's output was not pasted, 751 / 54 inferred).** Dev
accepted "Delete through excluding". Core gains `DomainOntology.excluding(typeName)`, the inverse of `including`
(by name and package, parameters free; the original untouched; an unknown name removes nothing).
`draco.dreams.user.Delete` derives Request with `fix domain TypeName`; User holds Delete, Latent, Read, Request,
Response — the CRUD vocabulary complete. The Editor's third branch builds `accepted.excluding(delete.domain)`,
judges it by the same five rules, swaps the state only when quiet, answers with the domain as the ontology held
it (a stub naming it when not owned) and delivers the shrunk ontology on acceptance. Three outcomes without a
new rule: removed when nothing depends on it; refused naming the DEPENDENT when something derives from it
(DerivationResolvable over the whole result); refused with one Problem when not owned. Draco itself cannot be
deleted while anything derives from its root. THE JUDGMENT IS ONE GLOBAL: `dyn judge [Problem]` in the
Editor's `globals` (parameters `rules`, `provisional`; the session lines; `fix value problems.toSeq`) — the
first `globals` on an actor-minting type, rendered as a companion `def` visible inside the minted actor — called
by the Latent and Delete branches. The emitter orders `factory` before `globals`. DomainOntologyTest +1,
EditorTest +1, DreamsTest +2; DracoGenTest confirms the regenerated core type byte-identical.

**Create and Update, the verbs over the Latent shape (2026-10-14; 78bff9d, Dev's full run 768 / 54 together with the
next paragraph).** Dev
asked why User had Read and Delete but not Create and Update. Only history: Latent was named for its content
before the CRUD view, and Create/Update had been mapped onto it with the ontology deciding by identity — so a
Create of an existing name was a silent update and an Update of a misspelled name a silent creation. Dev
accepted "Create and Update deriving Latent". `Latent` is now the candidate SHAPE: elements `definition` and
`members`, NO factory, abstract as Response is, deriving Request; `Create` and `Update` derive it, each with a
factory. The Editor's Latent branch became two: Create is refused when `holder(accepted, identity)` is present
("already in the accepted ontology"), Update when it is absent ("not in the accepted ontology"), and both are
otherwise judged through `including` by the shared `judge`. `holder(ontology, typeName)` is the Editor's second
global, the Presence lookup all four branches share. Latent has no codec now, so the client's `domains`,
`order`, `ordered` and `run` are typed by `Create` (it builds from an empty ontology); `owns`, `parents` and
`ready` keep the shape. User holds Create, Delete, Latent, Read, Request, Response, Update — in Haskell four
constructors over one shared shape. EditorTest +1 (the intents test), DreamsTest +4.

**Editor-domain rules, the actor thinned (2026-10-15; same run, 768 / 54 at 78bff9d).** Dev observed that the dreams domains
carried no rule aspects, only an actor firing core's five rules — and the Editor had meanwhile grown judgment of
its own in actor code (the intent lookups folded inside four case branches, the whole-ontology judgment as a
global). Dev accepted "Editor-domain rules with the actor thinned". Core: `DomainOntology.holds(typeName)` and
`holding(typeName)` — a domain by identity, as a Boolean and as a Presence. User: `Request` declares three
bodiless dyns every verb implements — `proposal(accepted)` (the ontology the request asks for: `including` the
candidate, `excluding` the named domain, or the accepted ontology itself for a Read), `subject(accepted)` and
`contents(accepted)` (what the Actual reports on) — so a request knows what it asks for. Editor: `Accepted`
(the accepted ontology as a FACT, distinct from the raw provisional `DomainOntology` the core rules join — ONE
DomainOntology fact in working memory, never two, or every `var o DomainOntology` rule fires twice) and four
RULES, `CreateHeld`, `UpdateUnheld`, `ReadUnheld`, `DeleteUnheld`, each `var x <verb>` joined with `var a
Accepted` on `a.ontology.holds(identity)`, inserting the Problem. The actor is the MEMBRANE: nine patterns
build the knowledge; per message it binds `provisional`, `subject`, `contents` and `changing` STRICTLY (`now
fix`, before the swap), inserts the request, the Accepted fact, the provisional with its domains and
definitions, fires, swaps only when quiet, delivers the Actual and the ontology only on an accepted change.
No case, no globals: which rule matches is the dispatch. ENGINE: codec eligibility is TRANSITIVE —
`namesCodecless` loads a parameter's draco type and asks `hasCodec` with its loaded parent chain as family
context (§6 entry closed); DracoGenTest byte-identical. EditorTest +11 (trios ×5, the rules in a bare
session), DomainOntologyTest +1. Next, in Dev's accepted order: generation and activation as explicit
operations.

**The `Latent` reading stands; the explicit verbs are retired (2026-12-28).** The five paragraphs above — the Request family, Read,
Delete, Create and Update, and the Editor-domain rules — are dated and describe what was built then. What stands: a request is a
`draco.dreams.user.Latent` or a `Generate`, each deriving `Request` (which keeps `proposal`, `subject`, `contents` and the nine
application globals). A `Latent` is a declaration of state the Editor reads against what it holds — `name` with `members` a domain's
name skeleton, `name` with `sections` one type's specifics as drake text, `name` alone a read when held and an initial form when
not; a held member a re-declared skeleton no longer lists is dereferenced; every reading is idempotent in its effect. The Editor's
membrane is as the last of those paragraphs describes it, over NINE rules: core's six, `GenerateRequested`, `LatentMalformed`
(2026-12-24), which denies a Latent carrying a section the parser refuses, and `ProblemRuleUnowned` (below). THE BRIDGE (2026-12-28, Dev's design of December 18–19): the
factory's fifth argument, `problemRules [(TypeDefinition, RuleType)]`, is a target ontology's own Problem rules as supplied pairs, built
into a second knowledge (`own`: the pairs, `CollectProblems`, `GenerateRequested`, `LatentMalformed`); a message is judged by `own`
INSTEAD of draco's knowledge once pairs were supplied and the accepted ontology holds a definition deriving the abstract mark
`draco.dreams.user.Bridge` (`Accepted.bridged`, read from the derivation edges). OWNERSHIP (the same day): `editor.ProblemRuleUnowned`,
registered in both knowledges, joins the session's one `DomainOntology` (the provisional) and, when pairs were supplied and it holds a
bridge, inserts a Problem for each pair whose definition it does not hold as a rule, by name and package — rules first, the bridge
last, no dereference of a supplied rule after it. `Create`, `Read`, `Update`, `Delete`, `CreateHeld`,
`ReadUnheld`, `UpdateUnheld` and `DeleteUnheld` are deleted; Editor lists seven members (`ProblemRuleUnowned` since 2026-12-28), User six (`Bridge` since the bridge, `Changes` since 2026-12-29: what two ontologies ask of an archive, the User actor's persistence judgment as data, no actor yet). No request removes a domain (Dev,
2026-12-23). `Initialization` takes the canonical definitions flat and sends, per ordered domain, the skeleton and then one
whole-surface `Latent` per definition.

**Explicit generation (2026-10-15, Codex; Dev verified 782 / 55).** Dev accepted Generate → Generated,
then factory-supplied executable transform bindings. `user.Generate` derives Request and carries `domain`
and `transform` TypeNames; its proposal is the accepted ontology unchanged. `editor.Generated` derives
User's Response and carries those names, Emissions and inherited Problems. Editor's optional fourth
factory argument is `[TransformBinding]` (empty by default, so initialization still supplies none).
A binding supplies a transform domain, its super-domain snapshots and `(TypeDefinition, RuleType)` pairs:
RuleType's own definition identifies the generic Rule, so the concrete definition is explicitly supplied
by the caller as its association with the executable. This is a trusted executable binding, not proof
that arbitrary code implements a definition. `matches` checks source TypeDefinition, a named target,
held domain/member snapshots, super-domain coverage and the complete rule-definition set, including
inherited rules. GenerateRequested is the fifth Editor rule; it refuses missing names, absent/ambiguous
bindings or mismatched snapshots with Problems and queues a response function. The actor invokes that
function after the validation session has closed and Problems are collected; no case dispatch is added.
Only a quiet result runs the binding's rules in a fresh default-mode session with a received buffer,
exactly the GenDrakeTest chain; one Emission per domain/member definition is required. Exceptions and
count mismatches become a refused Generated with no partial emissions; the transform session closes in
finally. GenDrake is the first supplied binding; GenScala still awaits migration. Acceptance never runs
it; generation writes nothing, activates nothing, changes no ontology and delivers none. The transitive
codec check now normalizes referenced definitions and parent types before judging them, so a codable
Emission carrying neutral Text remains codable inside Generated. No main-corpus definition changed. Probes: 72 tests / four dreams suites and 537 tests / six
engine/corpus suites passed, measured headlines unchanged; Dev's full gate then passed 782 / 55 (768 + 14), zero failed or aborted suites, with every
report-only headline unchanged. The file-only pending-actor count is 0, read directly by Codex
after Dev's shell lacked rg. §1 records the verified baseline; Dev committed and pushed the increment as 9185f1a.

**Dracon wrapper and explicit codec capabilities (2026-10-15, Codex; Dev verified 804 / 56, reported 2026-10-16).** Dev accepted
Dracon's ownership of neutral value/codec vocabulary, target-domain implementation bindings, replacement
of `draco.format.json.JSON` by `draco.format.dracon.Dracon` as the combined wrapper/format domain,
explicit capabilities and their signatures: Encoder(T) supplies T -> Dracon; Decoder(T) supplies
Dracon -> Presence(T). The six-form family proposal was not accepted. Dracon and Value trios move to
format/dracon; Encoder and Decoder are two new function-valued capabilities there; ScalaTarget gains
CirceCodecs to bind explicit Circe instances to them. Dracon's raw Json field and cursor selection
stay inside the wrapper seam; its select returns Presence(Dracon), with invalid indices/missing paths
Absent and JSON null Present. **Implementation choice:** generic Format.Value(F) selects Presence(F),
removing its host Decoder bound without importing a child-domain capability into Format; Dracon.Value
adds decode(T)(source, decoder). A missing path never evaluates the decoder. Example message/actor
trios and initialization now name Dracon. JSON wire syntax and .json carrier paths remain; .dcon is
deferred. The core-tree migration below supersedes the remaining raw Json field types;
the payload declaration below is implemented; broader codec-field vocabulary and target lexeme tables remain later design points.
The complete direct probe ran 804 tests: 797 passed, seven ZeroMQ socket-bind failures in the sandbox;
the nine-test loopback suite then passed with local TCP access, including all seven failures. Dev subsequently reported a passing full sbt
gate on 2026-10-16: **804 / 56**, zero failed or aborted (three net-new corpus types ×5 + seven DraconTest tests); direct Runner counts 57
with its discovery wrapper. Parse scope moves to 108 + 10, one loss across 118, aspect sections 108,
GenDrake 106/106; all other report-only headlines unchanged. The table above carries the new measured
counts, all confirmed by Dev's full run, including zero pending mods actors in the file-only log.

**Core trees and payload bindings (2026-10-17, Codex; Dev verified 809 / 56).** Dev accepted
migrating TypeElement.value/valueType, TypeName.typeParameters and DracoAspect.derivation to
Dracon while preserving definition JSON, then explicitly accepted payload codec bindings.
The TypeElement factories and both aspect renderers move with their consumers. Dracon provides
neutral string/array/record construction, null/object/field inspection and nullable text/list
inspection; structural equality preserves TypeName identity. TypeName.read/write carry its
shape without Circe names; DracoAspect parent inspection and TypeLoader rooting use them.
CirceCodecs supplies explicit payload capabilities and host bindings. The handwritten generator
initially bound the scoped core fields through a bootstrap table; the next increment below replaces that table with declarations.
Ordinary Dracon codecs still encode the wrapper object. The host parser/generator and fixtures
opt into scalatarget.DefinitionTrees conversions at their boundary; no implicit payload codec
is installed. The legacy hand-written Generated.scala bootstrap (no definition trio) also uses
neutral constructors. Generated definition-backed Scala remains pinned by the corpus gates.
Direct full probe: 802 of 809 passed, seven sandbox socket-bind failures; the unchanged nine-test
loopback suite then passed with local TCP access. Five new DraconTest cases, no new corpus types:
Dev's full gate then passed **809 / 56**, zero failed or aborted. Old/new codecs reserialize all 182 current main/mods definition
inputs identically. Every report-only headline stays unchanged; DrakeCLI retains only the known
ActorAspect/BodyElement authored-ahead drift. Dev's pasted full-run headlines confirm every
figure, including zero pending mods actors; **809 / 56** is the new verified baseline. Record: `git-record-2026-10-17-1457`.

**Declared payload fields (2026-10-18, Codex; Dev verified 815 / 56 on 2026-10-19).** Dev accepted ownership
in the codec aspect and the syntax `codec payload [field, otherField]`, mapped to
`codecAspect.payload: [Text]`. The default is empty; a nonempty list makes CodecAspect
nonempty. TypeName declares typeParameters, DracoAspect declares derivation, and TypeElement
declares valueType/value. Their Scala projections remain byte-identical; only CodecAspect's
generated Scala changes. The generator reads the lists and inherited owner bindings instead
of a core-name allowlist. Target execution still binds through ScalaTarget/CirceCodecs.
A listed scalar Dracon encodes its payload; a listed sequence encodes each payload; unlisted
fields keep their encoding. Duplicate/malformed lists fail at parse; unknown/incompatible
fields fail at generation. Shared sealed-family fields retain their owner's representation.
Payload-only aspects remain in every corpus gate; discriminator/encoder/decoder Drake syntax
is still unsupported. Existing inferred codec eligibility is not replaced by selector semantics.
Final direct full probe with TCP access: **815 passed, zero failed or aborted** (57 suites
including the Runner's discovery wrapper); Dev's full sbt gate on 2026-10-19 confirmed
**815 / 56**, zero failed, canceled, ignored or pending tests and zero aborted suites; six new tests and
no new corpus types. All report-only figures unchanged. Of 182 reserialized definition inputs,
only the three owners gain payload metadata; existing wire fields are unchanged. Main DrakeCLI
check retains only the known authored-ahead drift. The verified full baseline is now 815 / 56. Record: `git-record-2026-10-18-1731`.

**Method formal parameters (2026-10-19, Codex; Dev verified 825 / 57).** Dev accepted separating
method names from formal declarations, then TypeParameter(name: Text, upperBound: Dracon,
lowerBound: Dracon), bounds absent as Dracon.Null. Dynamic adds typeParameters [TypeParameter],
default empty. Bounds carry existing type-form trees, not host parameter text. Drake retains
updated(V1 >: V), while JSON carries name "updated" and a formal record. Scala alone assembles
its bracketed signature. All ten name-embedded method declarations migrated; their Drake
surfaces and Scala signatures stay unchanged. TypeName's header/actual arguments remain
[Dracon]; this does not implement the older flat-atomic proposal for that field.
Parser/projection reject duplicate/invalid formals, malformed bounds and legacy generic
Dynamic names. Context bounds are not introduced; codecs remain explicit capabilities.
A new corpus type adds five corpus tests; MethodTypeParameterTest adds five focused tests.
Direct full probe: 825 passed, zero failed or aborted (58 suites including discovery);
Dev confirmed the full sbt gate **825 / 57** on 2026-10-19, zero failures or aborts. Parse scope 109+10; one loss across 119; aspect sections
109, GenDrake 107/107, zero pending mods actors, every other report headline unchanged.
The table reflects this verified corpus growth; the full baseline is now 825 / 57. DrakeCLI retains only the two known authored-ahead surfaces.
Record: `git-record-2026-10-19-1254`.

**Ontology-scoped names (2026-10-20, Codex; Dev gate verified).** Dev accepted an explicit
DomainOntology per operation, local self/type/method formal bindings before unique ontology
lookup, and an explicit primitive/host binding vocabulary alongside it. The hand-written
NameResolution engine resolves structural type forms and nominal references, reads scoped
JSON and produces compact JSON. Scoped Drake.parse/emit and DracoGenerator.generate overloads
use it; Scala adds selective imports when shortening does not collide with imports or locals.
Dreams Generate receives the current held ontology, with TransformBinding.nameBindings as
explicit alias/TypeName pairs (empty default, duplicates rejected). Definitions resolve before
rule registration/execution; resolution failures use Generated's Problems, with no emissions.
GenDrake emits through the scope supplied by the session; legacy standalone sessions preserve
their prior behavior. No implicit global ontology, resource discovery or host-name acceptance.
Host-opaque expression spans remain opaque; structured symbolic leaves resolve with local
binders respected. Qualified bootstrap files/loader and unscoped APIs are retained; selecting
and supplying bootstrap loader scope is a subsequent design point before bulk shortening those
files. No Haskell target implementation. Nine focused tests and one Dreams integration test
are added (Dev gate 835 / 58); no corpus type or count change. Final full direct
ScalaTest probe passed 835 tests, zero failures/cancellations/aborts (59 suites including
Runner discovery), with every report-only figure unchanged and file-only pending mods
actors 0. Dev's full sbt gate on October 20 confirmed 835 / 58, zero failed/canceled/ignored/
pending tests and zero aborted suites, with every headline unchanged.
Dev committed and pushed b17ddb8 on October 21.
Record: `git-record-2026-10-20-1503`.

**Two-stage loading from explicit domain declarations (2026-10-21, Claude Code; Dev verified 839 / 59).** Dev accepted
the loader as restated from Codex's October 21 proposal: "a DomainBuilder operation over explicit domain
declarations and bindings, identity stage from placeholders, body stage through NameResolution, bootstrap
files untouched in this increment." `DomainBuilder.identities(declarations, path)` is STAGE ONE: the
declared domains' own definitions are read as authored and composed as `Domain(definition)` with no
members, so core's `TypeDictionary` places a name-only placeholder for every listed member; a declaration
nothing defines, or one that does not self-declare as a domain, is refused outright. The anchors need no
scope because they are qualified by construction — a listed member's identity is the domain's package plus
its bare name. `DomainBuilder.load(declarations, bindings, path)` is STAGE TWO: a `NameResolution` over
that identity-only ontology and the explicit vocabulary resolves every body, the domain definition's and
each member's, and the populated ontology is composed from the resolved definitions, strictly (a factory
argument is by-name, so an unknown name must fail in `load`, not on the first read of a dictionary — §6).
`path` is an explicit `DefinitionPath`, default the host roots; nothing is discovered, and the generated
companions keep loading unscoped through `TypeLoader`, which main's tier never changes. MEASURED before
building, with a read-only probe over the 18 canonical domains (132 definitions, no stubs): the
identity-only ontology is, as a resolution scope, identical to the populated one over every definition
(NameResolution reads identities only); the corpus needs a 42-name host vocabulary to resolve, converging
in five rounds; one field no resolution can read — ActorAspect's authored-ahead `ActorAspect => Boolean`,
the surface-loss headline's one type form — so `NameResolution.form` now PRESERVES a string leaf that is
not a name as host-opaque type text, as it already preserved host-opaque expression spans (the one engine
adjustment the corpus forced); and resolution rewrites 93 of 132 definitions, 316 leaves by same-package
qualification (today's JSON carries value types as authored: bare in the own package chain, qualified
elsewhere) and 60 bare cross-package names given their unique identity — among them TWO CAPTURES that
change meaning, the host unit type `Unit` (drake.dlt's leaf in every consumer arrow) resolving to
`draco.base.Unit` in Editor and Initialization, and CLI's bare `Drake.emit` resolving to the Drake
domain's definition instead of the hand-written engine. Those two captures and the bootstrap vocabulary
are the NEXT design point, before any bootstrap file is shortened; `Local` being the one TypeElement kind
absent from Draco's `types` list was observed in passing, not filed. `DomainLoadingTest` (3) is new, the
59th suite — stage one against the populated ontology, stage two order-independent and equal to the
resolution of the unscoped load, and a fixture root whose body says `Dracon` loading qualified while an
undeclared domain stays unknown; `NameResolutionTest` +1. No corpus type changed, so no headline moves.

**The unit type is the empty Objective (2026-10-21, Claude Code; Dev verified 840 / 59).** The loader's measurement
became the next design point: under the accepted ontology-first rule, every consumer arrow `(M -> Unit)` in
a scope declaring Base resolved to the Base marker `draco.base.Unit` (Cardinal, Nominal and Ordinal derive
it). Dev accepted "the unit type as the empty Objective, written (), rendering Unit in Scala, with the
corpus re-authored and Base's Unit kept." `Drake.parse` reads `()` alone in a type slot as `{"(,)": []}` —
the empty product, Haskell's unit type, and already drake's unit VALUE — and the ScalaTarget spells the
empty Objective `Unit`, so every generated Scala file is byte-identical; `Unit` is no host leaf and no
vocabulary binding. Thirty sites in twelve drake sources were re-authored and re-canonicalized, seven
JSON-only example definitions carry the tree by hand; the one `Unit` left is inside a host-opaque
expression on the rete seam of the OriginateReports, which resolution never reads. CLI's bare `Drake.emit`
is qualified `draco.Drake.emit`, the engine as Emit spells it, and CLI.scala regenerated on that one line.
DrakeParseTest +1 (the form), DomainLoadingTest pins the Editor's resolved arrow as `Response -> ()`. The
first full gate failed the two ASSEMBLY suites: `AssemblyValidator` recognised a consumer parameter by the
string `Unit` as its arrow's result — the third consumer of the type vocabulary beside the two renderers
(§6, again) — and now recognises the empty Objective.
The remaining bootstrap-vocabulary point before shortening any file: the 41 host names the corpus still
spells as leaves.

**The Scala target's host vocabulary is a definition (2026-10-21, Claude Code; Dev verified 845 / 59).** Dev accepted
"the bootstrap host vocabulary as a definition-backed member of draco.scalatarget carrying [(Text, TypeName)]
binding pairs, supplied explicitly to load and Generate, with Local listed as a Draco member."
`draco.scalatarget.HostBindings` sits beside CirceCodecs: four global lists — `primitives`, `collections`,
`seams` (circe, java, scala.io, scala.util, evrete, pekko) and `engine` (DracoGenerator, draco.Drake,
NameResolution, the hand-written realizations definitions reference) — concatenated as `bindings`, with
`vocabulary` their map, in the form `TransformBinding.nameBindings` already carries. Each pair is the name as
the corpus authors it and the identity the ScalaTarget realizes it as; a name a draco type shadows (Encoder,
Decoder, Knowledge, Source, Drake) is keyed QUALIFIED, since the ontology wins the bare form, and a qualified
reference resolves by identity whatever the key. It is supplied explicitly — `DomainBuilder.load` takes it as
its bindings, Generate through `nameBindings` — never defaulted, never discovered, so a Haskell target supplies
its own table for the same authored names and no definition file carries a target spelling. `Local`, the one
TypeElement kind absent from Draco's `types` list, is listed, so `draco.Local` resolves through the ontology;
DomainLoadingTest reads the vocabulary from the definition and pins that neither Unit nor Local is a binding.
One corpus type added: parse scope 110 + 10, one loss across 120 types, 110 aspect sections, GenDrake 108 of
108 (table updated in this commit). Shortening the bootstrap files is still a later step.

**Bootstrap bodies shortened, anchors qualified, through canonical scoped generation (2026-10-21, Claude
Code; Dev verified 845 / 59).** Dev accepted "shortening the bootstrap files' bodies against the canonical identity
ontology and HostBindings, with nominal anchors kept qualified, the Scala regenerated through the scoped
generator with selective imports, DracoGenTest made scoped, starting with the definitions that spell the
Dracon path." The SEVENTEEN main definitions that spelled `draco.format.dracon.Dracon` (the TypeElement
family's eleven kinds, TypeName, TypeParameter, DracoAspect, DomainAspectOf, DracoAspectOf, CirceCodecs) carry
the COMPACT form in their bodies — `fix typeParameters [Dracon]`, `Presence(TypeName)`, `Absent()` — with
every nominal anchor (own name, domain pointer, derivation record) still qualified, so the companions, the
engine's parent chains and the ontology's edges read them unscoped as before; `NameResolution.compact` now
keeps anchors in full under every policy. SCOPED GENERATION CANONICALIZES (the point this increment settled):
the engine reads a definition under its own conventions and keys several decisions on bare spellings (codec
elision, the payload check, the actor-minting factory), so resolving a definition in full before generating
broke them; `generate(td, scope)` instead spells the COMPACT form re-qualified only where the engine cannot
read a bare name (`DracoGenerator.readable`: a host primitive; a host-table name the host realizes — not a
draco type sharing the simple name, Decoder/Encoder, and never in the file's own package, where the standard
circe import outranks a member; an own-package name no sibling package or host class shadows, `draco.Generated`
being the hand-written case), generates it, and shortens exactly those identities back by selective import
where Scala's scoping allows. Output no longer depends on how an author spelled a resolvable name. Every
definition loaded during a scoped generation is spelled the same way through a thread-local scope in effect.
CONSEQUENCE: every definition-backed Scala file regenerated through the scoped generator — 35 changed, 25
main and the ten staged dreams/service files, gaining imports such as `import draco.format.dracon.Dracon` —
and every suite that generates corpus Scala (DracoGenTest, GenerateAndCompileTest,
GeneratorDefinitionToSourceTest, TypeDefinitionTest, DreamsTest, InitializationTest, EditorTest, ServiceTest)
supplies the scope explicitly through the `CanonicalScope` test helper, because the UNSCOPED engine misreads a
swept body's referrers (their first run failed twelve per-type gates); PrimesRulesTest, which WRITES its
generation into src/main, joined them after Dev's first full gate (842 / 845) showed it overwriting three
regenerated rules. Integer, System and Enumeration are bound BARE in HostBindings, the Scala target reading them
so, which keeps `import java.lang.Integer` out of the regenerated rules. No test added, no corpus type changed.
The remaining bodies of the corpus follow in a later sweep; the companions still load unscoped.

**The resolution record: `uses` (2026-10-21, Claude Code; Dev verified 849 / 60).** Dev accepted "the resolution
record: a definition carries a `uses` list of the identities its bodies name short, written by compact and
validated against the ontology, so an unscoped reader resolves the file from itself; the rest of the sweep
follows it." The gap showed itself first: the unscoped GeneratorCLI, generating TypeDefinition, loaded the
swept TypeName and misjudged its payload. `TypeDefinition` gains `uses [TypeName]` (default empty, elided)
beside `typeName`; `TypeLoader.rooted` and the generator's target-type rebuild carry it (the first did not,
and the record never reached the engine until it did — §6's rule about rebuilds, again). On the surface
`uses [ … ]` is a section of its own between the type section and the domain line, each entry in the anchor
spelling (`draco format dracon Dracon`), written by the compact form, never by hand; `uses` is reserved.
`NameResolution.compactJson` writes it — every ontology identity a body names short, other than the own
package, sorted — every scoped read VALIDATES it (an entry the ontology does not define is an error), and a
resolved definition carries none (every name in full; compact recomputes it). `NameResolution.recorded(td)`
is the scope a definition carries in itself: a placeholder domain per package of the record, no bindings,
LENIENT (a leaf the record does not name passes as written). The engine's UNSCOPED generation spells a recorded
definition through that scope exactly as a scoped generation would, and its loader does the same for a
recorded definition loaded with no scope in effect: for the seventeen swept definitions unscoped and scoped
generation are identical and equal the pinned Scala, and their referrers generate unscoped again; the
ontology is needed only to author and validate the record. An unswept file spelled in full still gains its
imports only under a scope — the rest of the sweep removes that asymmetry. `ResolutionRecordTest` (4) is
the 60th suite. No corpus type changed, so no headline moves.

**The corpus swept (2026-10-21, Claude Code; Dev verified 849 / 60).** Dev accepted "sweeping the rest of the canonical
corpus in one pass: every remaining main definition and the staged dreams and service definitions compacted with
their records, Scala byte-identical and gate-pinned, the example domains left out." 132 definitions are compact
— every main definition but the authored-ahead BodyElement and ActorAspect, and the 24 staged dreams and service
definitions — 58 carrying a record; the example domains stay out. The sweep taught the compact form three rules:
a HOST LEAF KEEPS THE AUTHOR'S SPELLING (the compact form never writes or shortens a binding's identity — eleven
definition-backed Scala files regenerate: the host imports gained at 0b8fc03 revert, and Decoder, Encoder and
Generated are spelled in full where a host name shadows them); an identity is shortened only when its
simple name is UNIQUE ACROSS THE ONTOLOGY AND THE VOCABULARY (Decoder and Encoder in the Dracon domain stay in
full; the draco.rete wrap types stay bare, their bare name being their realization); an ANCHOR'S TYPE PARAMETERS
follow the anchor's convention, own-package bare, else in full (`Primal(draco.drake.Text)`). Two corrections the
sweep forced: the engine's loader reads a record only DURING A GENERATION, so DomainBuilder and the companions
agree about every definition (TransformBinding.matches had refused the held GenDrake); the hand-written
`draco.Generated` bootstrap joins HostBindings' engine bindings, since it shadows `draco.dreams.editor.Generated`
through `import draco._`, and KnowledgeService's binding names org.evrete. Unscoped and scoped generation now
agree over the WHOLE main corpus (ResolutionRecordTest pins it), so the ontology is needed only to author and
validate; the test suites' explicit scope is a convenience. No test or corpus type added.

**Formals in the aspect, actuals in the name (2026-10-21, Claude Code; Dev verified 849 / 60 on 2026-10-22).** Dev accepted "header
formals as TypeParameter records in DracoAspect.typeParameters, with TypeName.typeParameters carrying actual
arguments only and a definition's own name keyed bare", closing the formal/actual question #51 held since
Codex raised it. `DracoAspect.typeParameters [TypeParameter]` is the aspect's first slot; the parser reads a
header's parameters as formals (through the method-formal reader) into it and leaves the definition's TypeName
bare; the implicit factory result applies the name to the formals' names. `DracoAspectOf` spells the header
from the aspect, so the drake surface is unchanged. The engine reads formals from the aspect wherever it renders
the definition's own name (`formalScala`, `formalsBracket`, `wildcardName`); references spell from their
TypeName as before. TypeLoader's rooting and the generator's rebuilds carry the slot — one blind regeneration
lost every formal before the regenerated loader was compiled first, §6's rule again. The 23 parameterized trios
are migrated by re-parsing their drake; every generated Scala file is byte-identical but for the three defining
trios. Identity does not move. No test or corpus type added.

**Handoff checkpoint (2026-10-22).** Chapters 100–104 preserve the Claude Code session of October 21–22 with a
bounded original-message extract: 27 complete exchanges plus the open close request, seven commits from b95419c
to 7b1bfea, each at a Dev-verified gate. Chapters 95–99 preserve the Codex session before it (35 exchanges plus the
handoff request). See DEVELOPMENT_HANDOFF.md and DEVELOPMENT_RESUME_PROMPT.md for either agent. #51's open
questions are CLOSED by that session (two-stage loading, the unit type, the host vocabulary, the swept corpus with
records, formals in the aspect). The next design point is OPEN and unaccepted: Presence-typed role slots so a
present-empty rule or actor survives the carrier, with the two authored-ahead surfaces (BodyElement, ActorAspect)
re-canonicalized as plain types and their exhibit moved into a round-trip test. Activation and .dcon migration
remain deferred; the example domains remained unswept until 2026-10-31 (below).

**#51 continuation (historical).** After the method-formals increment of 2026-10-19 this paragraph told the
next session to return to #51's remaining formal/actual representation and neutral vocabulary questions with
one design point for Dev, and not to adopt the old flat TypeParameter migration. The October 21–22 session did
so and closed them — two-stage loading, the unit type, HostBindings, the resolution record, the swept corpus,
formals in the aspect (the handoff checkpoint of 2026-10-22 above) — and the issue was closed on the tracker on
2026-11-04 with its priority-next label removed, a closure verified on 2026-11-08. Type-form trees, structured
formals and the formal/actual split supersede the old proposal; no session returns to it. Activation and .dcon
remain deferred.

**Deferred activation (Dev, 2026-10-15).** Dev asked to preserve Codex's unaccepted recommendation:
start an explicitly supplied Assembly of held actor definitions, using factory-supplied executable
constructor bindings matched to those definitions. Activation remains deferred while Dracon is developed;
do not treat the recommendation as authorization. See the current handoff.

**Retired — do not reintroduce, and treat any doc mentioning these as stale:**
the `parameters`/`par` CALL form (`f parameters par a`), `par = name` named arguments, `.member
parameters` chain lines and `[ ]` argument brackets (a call is `f(a, b)` since 2026-09-16), the
dyn `=` result marker, the Haskell-form `if … then … else` surface as a plan (`ifThenElse` is a
dyn on `Presence`, not a keyword), `eager` (the strictness word is `now`),
the explicit dreams verbs `draco.dreams.user.Create` / `Read` / `Update` / `Delete` and the Editor's intent rules `CreateHeld` /
`ReadUnheld` / `UpdateUnheld` / `DeleteUnheld` (retired 2026-12-28: a request is a `Latent` or a `Generate`), the Dreams-package
`Command` / `Answer` / `Held` scaffolding of 2026-12-19 (retired 2026-12-25),
the `Actor(T)` derivation on an actor (a ROLE's parameter has no business being an edge in the
data inheritance tree — actor-ness is aspect presence, and the message type lives in
`actorAspect.messageType`), `TypeInstance`, `DomainInstance`, `RuleInstance`, `ActorInstance`, `typeInstance`,
`Extensible`, `DomainDefinition`/`RuleDefinition`/`ActorDefinition`, `TypeDefinition.load`,
`loadRuleType`/`loadActorType`, the `.rule`/`.actor` filename suffixes, YAML and the
`from-yaml`/`to-yaml` CLI subcommands, the 2026-10-09 absorption of `DomainDictionary` into `DomainOntology` (since 2026-12-22 `DomainDictionary` is again a type, the ontology's explicit dictionary of domains keyed by identity, and the ontology no longer derives `Dictionary`; the word dictionary names a domain's `TypeDictionary` and the ontology's `DomainDictionary`), the `draco.language` domain, the reference-frame
`*centric` domains, `Alpha`/`Bravo`/`Charlie`/`Delta`, `PrimeOrdinal`, named
`Cartesian`/`Polar`/`Spherical` coordinates.

---

## 4. Build and test

```bash
sbt test                                            # full suite — the gate before any push
sbt "testOnly draco.DrakeParseTest"                 # one class
sbt "testOnly draco.DracoGenTest -- -z \"TypeName\""  # one test
```

Recommend the **full suite** before a push, not a scoped run — scoped-green is not
suite-green. Report the gate scope with every count.

`bin/draco-gen` (generate/compile/inspect/discover/verify) and `bin/draco-sc` are built by
`sbt assembly` and can be stale relative to the tree.

**Regenerating without sbt.** The compiled classes of the last `sbt test` run the CLIs directly
and byte-exactly: `java -cp "$(cat target/streams/runtime/dependencyClasspath/_global/streams/export)"
draco.DrakeCLI parse X.drake` (or `draco.GeneratorCLI generate X.json`, `generate-multi …`). Two
rules: overlay the CURRENT resources on a copy of `target/scala-2.13/classes` first — main AND
`src/test/resources` — because an actor's projection walks its domain chain through the loader,
and a stale or missing definition yields a stub, an actor with rules missing; and rebuild that
overlay after every run that recompiles the engine, or a regeneration silently changes nothing.
An engine change cannot be regenerated by the compiled engine: those commits take two runs (the
first fails the gate, the regeneration follows, the second is green).

---

## 5. Documentation status

Current documentation was reconciled through journal chapter 182 on 2026-12-28.
Dates below distinguish that reconciliation from earlier rewrites; always check
claims against the code rather than treating a historical audit as permanent validation:

- **`README.md`** — **rewritten and verified 2026-08-15, synced through journal chapter 182 on
  2026-12-28.** The canonical architecture doc, written in draco's own vocabulary rather than any
  target's, with a *Language-specific residues* table recording every place a host term still leaks.
- **`GETTING_STARTED_TARGET_*.md`** — **rewritten 2026-08-17**, one guide per target:
  `SCALA` (realized), `HASKELL` and `TYPESCRIPT` (stubs holding structure and open
  questions). One shared skeleton; only the toolchain, projection command, running, and
  command set are target-specific.
- **`AGENTS.md` / `CLAUDE.md`** — tracked symlinks to DRACO.md, verified 2026-09-23.
  Both agents read the same operating rules; edit DRACO.md, never the symlinks.
- **`DEVELOPMENT_HANDOFF.md`** — shared current-state handoff and documentation coverage;
  refresh it at a handoff or completed development increment, and verify it on resumption.
  Last prepared 2026-11-12 after the definition-backed type-form renderer (record `git-record-2026-11-11-1753`, committed by Dev as 270ca7d after his gate of 1210 green, pushed): `gendrake.TypeFormOf`, the emitter's `drakeType` delegating, #11 open.
  After it, the same day: drake's fixity table as the definition `draketarget.Fixity` (record `git-record-2026-11-12-1410`, committed by Dev as f80584d after his gate of 1219 green, pushed).
  After it, the same day: the expression renderer as the definition `gendrake.ExpressionOf` (record `git-record-2026-11-12-1906`, committed by Dev as cafb359 after the gate of 1229 green, pushed).
  After it, the same day: the element keyword table as the definition `draketarget.Keyword` (record `git-record-2026-11-12-2103`, committed by Dev as 042bef1 after the gate of 1238 green, pushed).
  After it, the same day: the element renderer's two string-era respellings removed (record `git-record-2026-11-12-2123`, committed by Dev as d06bed5 after the gate of 1239 green, pushed).
  After it: the element renderer as the definition `gendrake.ElementOf` (record `git-record-2026-11-12-2138`, committed by Dev as a80be95 on 2026-11-13 after the gate of 1249 green, pushed, journal chapters 130–133 in the same commit).
  After it: the two hand-written reference renderers removed (record `git-record-2026-11-13-1816`, committed by Dev as a216865 on 2026-11-13 after the gate of 1249 green, pushed).
  After it: the formal spelling as the definition `gendrake.FormalOf` (record `git-record-2026-11-13-1834`, committed by Dev as 9d1e6cf on 2026-11-13 after the gate of 1259 green, pushed).
  After it: the section transforms spelling their own types, `gendrake.SlotOf` (record `git-record-2026-11-14-0007`, committed by Dev as 180a7ab on 2026-11-14 after the gate of 1269 green, pushed).
  After it, documentation only: journal chapters 134–136 (record `git-record-2026-11-14-0845`, committed by Dev as 73f77c8, pushed).
  After it: a method's formals on TypeElement, ElementOf reading them itself (record `git-record-2026-11-14-0850`, committed by Dev as ddaec87 on 2026-11-14 after the gate of 1269 green, pushed).
  After it: the element refusals ahead of rendering, no rendering dependency left (record `git-record-2026-11-14-0904`, committed by Dev as 0b53e39 on 2026-11-14 after the gate of 1269 green, pushed).
  After it: drake's failure form as data, `gendrake.RefusalOf` carrying the three codec refusals (record `git-record-2026-11-14-1258`; committed by Dev as ed37e5d on 2026-11-14 after the gate of 1280 green, pushed, journal chapters 137–139 in the same commit).
  After it: the first element refusal as data, `gendrake.ElementRefusalOf` and the walk in `RefusalOf` (record `git-record-2026-11-14-2126`; committed by Dev as 05aa585 on 2026-11-14 after the gate of 1291 green, pushed).
  After it: the block-value refusal as data, in `gendrake.ElementRefusalOf` (record `git-record-2026-11-14-2137`; committed by Dev as 6e475be on 2026-11-14 after the gate of 1292 green, pushed).
  After it: Dracon's `keys` and `compact`, the inspections the value-tree refusal needs (record `git-record-2026-11-14-2149`; committed by Dev as 101ea48 on 2026-11-14 after the gate of 1293 green, pushed).
  After it: the value-tree refusal as the definition `gendrake.ValueRefusalOf` (record `git-record-2026-11-14-2202`; committed by Dev as 980de86 on 2026-11-14 after the gate of 1305 green, pushed).
  After it: the formals check as the core definition `draco.FormalsRefusalOf` (record `git-record-2026-11-15-0916`; committed by Dev as 8d06c4e on 2026-11-15 after the gate of 1317 green, pushed, journal chapters 140–142 in the same commit).
  After it: the Scala generator's string-era brace rewrite removed (record `git-record-2026-11-29-0910`; committed by Dev as 2412cce on 2026-11-29 after the gate of 1318 green, pushed).
  After it: the Scala type-form renderer as the definition `genscala.TypeSpellingOf` (record `git-record-2026-11-29-0943`; committed by Dev as 0865957 on 2026-11-29 after the gate of 1333 green, pushed).
  After it: the Scala precedence table as the definition `scalatarget.Precedence` (record `git-record-2026-11-29-1033`; committed by Dev as 4aa4a87 on 2026-11-29 after the gate of 1342 green, pushed).
  After it: the Scala symbol table as the definition `scalatarget.Symbols` (record `git-record-2026-11-29-1050`; committed by Dev as 370ad89 on 2026-11-29 after the gate of 1351 green, pushed, journal chapters 143–145 in the same commit).
  After it: the Scala expression renderer as the definition `genscala.ValueSpellingOf` (record `git-record-2026-11-29-2029`; direct run 1362 green, committed by Dev as cb2e9d7 on 2026-11-30 after the gate of 1362 green, pushed, journal chapter 146 in the same commit).
  After it, documentation only: GitHub #11 PAUSED at Dev's direction on 2026-12-01 (record `git-record-2026-12-01-1434`).
  After it: DRACO's own domain declarations as `DomainBuilder.canonical` (record `git-record-2026-12-02-0934`, one commit with the pause documentation and journal chapters 147–148; direct run 1362 green; Dev's gate 1362 green on 2026-12-02, every headline unchanged; a HANDOFF TO A NEW CLAUDE CODE SESSION prepared at Dev's direction the same day; committed by Dev as e11cd12, pushed).
  After it: the packaged jar carrying `draco.*` only, the example domains left out of `packageBin` (record `git-record-2026-12-02-1406`; `build.sbt` alone; direct run 1362 green; Dev's gate 1362 green and `sbt package` listing clean on 2026-12-03; committed by Dev as 087aefd, pushed).
  After it: `logback.xml` left out of the packaged jar too (record `git-record-2026-12-03-1007`; `build.sbt` alone; direct run 1362 green; Dev's gate 1362 green and `sbt package` listing clean on 2026-12-03; committed by Dev as dfc57e1, pushed).
  After it: the older `org.nexonix` classes left out of the packaged jar too (record `git-record-2026-12-03-1035`; `build.sbt` alone; direct run 1362 green; Dev's gate 1362 green and `sbt package` listing clean on 2026-12-03; committed by Dev as 5502424, pushed).
  After it: the two dead `NullSourceContent` resource files removed (record `git-record-2026-12-03-1052`; direct run 1362 green; Dev's gate 1362 green and `sbt package` listing clean on 2026-12-03; committed by Dev as fae896f, pushed).
  After it, documentation only: the dependency list a consuming build declares, measured, in the Scala guide (record `git-record-2026-12-03-1445`; no sbt gate asked for; committed by Dev as b5d42a2, pushed).
  After it, documentation only: journal chapters 149–152 (record `git-record-2026-12-03-1520`; committed by Dev as a106059, pushed).
  After it: three unused libraries removed from `libraryDependencies` (record `git-record-2026-12-03-1854`; `build.sbt` alone; direct run 1362 green; Dev's gate 1362 green and `sbt package` listing clean on 2026-12-05; committed by Dev as a12e098, pushed).
  After it: the test kit and circe-optics moved to test scope (record `git-record-2026-12-05-0032`; `build.sbt` alone; direct run 1362 green; Dev's gate 1362 green and `sbt package` listing clean on 2026-12-06; committed by Dev as 89110f5, pushed).
  After it: the nine older `org.nexonix` sources and the empty `TestRete` deleted, `circe-generic` out of the build (record `git-record-2026-12-07-0857`; direct run 1361 green; Dev's gate 1361 green and `sbt package` listing clean on 2026-12-07; committed by Dev as 30544b3, pushed).
  After it: the release workflow builds, checks and attaches the thin jar (record `git-record-2026-12-07-1006`; the workflow, the Scala guide; no sbt gate asked for; committed by Dev as f9bd050, pushed; its ATTACHMENT corrected by the next).
  After it, Dev's correction: the thin jar is built in a clone, not released; the workflow attaches the assembled jar alone and keeps the check (record `git-record-2026-12-07-1036`; no sbt gate asked for; committed by Dev as 971faa7, pushed).
  After it, documentation only: the dependency's build rehearsed by Dev in a fresh GitHub clone (jar identical by entry list) and its steps in the Scala guide (record `git-record-2026-12-07-1050`; committed by Dev as 9fb859f, pushed).
  After it, documentation only: journal chapters 153–155 (record `git-record-2026-12-07-1103`; committed by Dev as 7b3c63f on 2026-12-08, pushed).
  After it: the build version set to `0.1.0-beta.1-SNAPSHOT` (record `git-record-2026-12-08-1303`; `build.sbt`, README, the Scala guide; direct run 1361 green; Dev's gate 1361 green and `sbt package` naming the jar as stated on 2026-12-09; committed by Dev as 05a3717, pushed).
  After it: the packaged jar's manifest names its commit, `Draco-Commit` (record `git-record-2026-12-09-1037`; `build.sbt`, the Scala guide; direct run 1361 green; Dev's gate 1361 green and the manifest line present on 2026-12-09; committed by Dev as 31b773a, pushed; a package run on the clean tree then showed the line equal to HEAD).
  After it, documentation only: journal chapter 156 (record `git-record-2026-12-09-1147`; committed by Dev as 341f5e1, pushed).
  After it, documentation only: ontology validation rehearsed from a stand-in consumer against the clone-built jar, its steps and refusals in the Scala guide (record `git-record-2026-12-09-1919`; no sbt gate asked for; committed by Dev as b33a47a, pushed).
  After it: the judgment of a whole ontology as the definition `draco.ProblemsOf`, and `empty` the seventh declared name of `scalatarget.Symbols` (record `git-record-2026-12-10-1515`; direct run 1371 green; Dev's gate 1371 green and `sbt package` listing clean on 2026-12-10; committed by Dev as 9b020ff, pushed).
  After it: the four remaining `ArrayBuffer()` values in definitions authored `empty()` (record `git-record-2026-12-10-1554`; three dreams trios, Scala byte-identical; direct run 1371 green; Dev's gate 1371 green on 2026-12-10; committed by Dev as e8ef07f, pushed).
  After it, documentation only: journal chapters 157–158 (record `git-record-2026-12-10-1617`; committed by Dev as ee6c7f7, pushed).
  After it, documentation only: the three target guides author in drake, and the Scala guide states what the beta offers ahead of dreams; Dev's decision "beta first" (record `git-record-2026-12-10-1858`; no sbt gate asked for; committed by Dev as 5060e5b, pushed).
  After it, documentation only: the release notes for 0.1.0-beta.1, ahead of the version change and the tag (record `git-record-2026-12-13-1624`; committed by Dev as c3e8e6a, pushed).
  After it, documentation only: journal chapters 159–160 (record `git-record-2026-12-13-1629`; committed by Dev as 2e9cd3a, pushed).
  After it: release 0.1.0-beta.1 prepared — the build version, the dated changelog block, the notes' coverage line (record `git-record-2026-12-13-1643`; `build.sbt`, CHANGELOG, README, the Scala guide, the notes; direct run 1371 green; Dev's gate 1371 green and `sbt package` naming the jar `draco_2.13-0.1.0-beta.1.jar` on 2026-12-13; committed by Dev as 8684d3e, pushed, tagged `v0.1.0-beta.1`; the release workflow succeeded and the release was published the same day).
  After it: the build version on `main` set to `0.1.0-beta.2-SNAPSHOT` (record `git-record-2026-12-13-1658`; `build.sbt`, README, the Scala guide; direct run 1371 green; Dev's gate 1371 green and `sbt package` naming `draco_2.13-0.1.0-beta.2-SNAPSHOT.jar` on 2026-12-13; committed by Dev as b20a359, pushed).
  After it, documentation only: journal chapter 161 (record `git-record-2026-12-13-2126`; committed by Dev as 8a580b8, pushed).
  After it, documentation only: a HANDOFF TO A NEW CLAUDE CODE SESSION at Dev's direction, the beta released and one dreams point open (record `git-record-2026-12-13-2136`; committed by Dev as ccbe7ac, pushed, the last commit on `main`).
  After it, documentation only, the first commit on `dev`: the `dev` branch at Dev's direction, `main` receiving fast-forward merges only, and journal chapters 162–163 (record `git-record-2026-12-13-2205`; committed by Dev as dab1d30 on 2026-12-15, pushed, the first commit on `dev`).
  After it, documentation only: the dreams layout refined conceptually on Dev's words, nothing authored, and journal chapters 164–166 (record `git-record-2026-12-19-1803`; committed by Dev as 8d2ab5d on 2026-12-19, pushed).
  After it: the Dreams command vocabulary — `Command`, `Create`, `Read`, `Update`, `Delete` in `draco.dreams.Dreams`, nothing wired — and the old user family's four names spelled in full where bodies named them bare (record `git-record-2026-12-19-1838`; direct run 1400 green; Dev's gate 1400 green on 2026-12-19, every headline identical; committed by Dev as 67a7e15, pushed).
  After it: the Dreams answer vocabulary — `Answer`, `Accepted`, `Denied` in `draco.dreams.Dreams`, nothing wired — and the editor's held-ontology fact spelled in full at its six bare sites (record `git-record-2026-12-19-1930`; direct run 1419 green; Dev's gate 1419 green on 2026-12-19, every headline identical; committed by Dev as 6f3f88b, pushed).
  After it: the Dreams command rules — `Held`, the held ontology as a Dreams fact, and `CreateTaken`, `ReadUnknown`, `UpdateUnknown`, `DeleteUnknown`, nothing firing them (record `git-record-2026-12-19-2018`; direct run 1446 green; Dev's gate 1446 green on 2026-12-19, every headline identical; committed by Dev as 6f555e9, pushed).
  After it: a command applied to the held ontology — `proposal(held)` on the five Dreams commands, the application globals on `Command`, the parser's `Drake.update(held, sections)` (record `git-record-2026-12-19-2134`; direct run 1450 green; Dev's gate 1450 green on 2026-12-19, every headline identical; committed by Dev as 5d1938c, pushed).
  After it: the fifth command rule, `UpdateMalformed`, over `Drake.refusals(held, sections)`, the parser's refusal as data (record `git-record-2026-12-19-2212`; direct run 1456 green; Dev's gate 1456 green on 2026-12-20, every headline identical; committed by Dev as 5cd0500, pushed).
  After it, documentation only: journal chapters 167–169, the five dreams increments from the session's original record, and the fold of 5cd0500's gate (record `git-record-2026-12-20-0740`; committed by Dev as 6b9a630 on 2026-12-20, pushed).
  After it: `DomainDictionary` restored as the ontology's explicit dictionary of domains, `DomainOntology` holding it beside `derivations` (record `git-record-2026-12-22-1108`; direct run 1462 green; Dev's gate 1462 green on 2026-12-22, every headline identical to the direct run; committed by Dev as f3448b6, pushed).
  After it, documentation only: journal chapters 170–172, the vocabulary reversal, the dictionary and dereference from the session's original record, with Dev's decisions of 2026-12-22 and 2026-12-23 folded into this file and the handoff (record `git-record-2026-12-23-1140`; committed by Dev as 268664e on 2026-12-23, pushed, f3448b6..268664e, 11 files).
  After it, documentation only: a HANDOFF TO A NEW CLAUDE CODE SESSION at Dev's direction, at the start of the Editor's rewiring, its first point recommended and not accepted (record `git-record-2026-12-23-2111`; committed by Dev as 1d4b133 on 2026-12-23, pushed).
  After it, the first increment of the Editor's rewiring: the nine application globals moved from `draco.dreams.Command` onto `draco.dreams.user.Request`, the five scaffolding sites reading them there (record `git-record-2026-12-24-0948`; direct run 1462 green; Dev's gate 1462 green on 2026-12-24, every headline identical to the direct run; committed by Dev as beca13b, pushed).
  After it, the second: `Latent` re-shaped to Dev's meaning, reading the held ontology by the five accepted cases, the user `Create` and `Update` deriving `Request` directly, `LatentTest` the 104th suite (record `git-record-2026-12-24-1840`; direct run 1468 green; Dev's gate 1468 green on 2026-12-24, every headline identical to the direct run; committed by Dev as cf1fb73, pushed).
  After it, the third: the parser's refusal as data on a `Latent` (`present`, `refusals`), and `draco.dreams.editor.LatentMalformed`, the Editor's one command rule for the `Latent` reading, registered as its twelfth (record `git-record-2026-12-24-2052`; direct run 1473 green; Dev's gate 1473 green on 2026-12-25, every headline identical to the direct run; committed by Dev as 04b0c1e, pushed).
  After it, the fourth, the first half of step (4): the Dreams-package scaffolding of December 19 retired, fourteen trios and three suites, the forced spellings reverted, ProposalTest restated as `user.RequestTest` (record `git-record-2026-12-25-1609`; direct run 1392 green; Dev's gate 1392 green on 2026-12-25, every headline identical to the direct run; committed by Dev as ceab043, pushed).
  After it, the fifth, the second half of step (4): Initialization sends `Latent`s, a skeleton per canonical domain and then one whole-surface `Latent` per definition, the Editor untouched (record `git-record-2026-12-25-2117`; direct run 1393 green; Dev's first gate on 2026-12-27 1392 green and 1 failed, an example test outside the increment; Dev's gate 1393 green on 2026-12-28, every headline identical to the direct run; committed by Dev as ce83a34, pushed, ceab043..ce83a34).
  With it, committed ahead of it: the six example actor tests wait on what they assert instead of a fixed sleep, `domains.BoundedWait` in the test tree (record `git-record-2026-12-27-1109`; direct run 1393 green; Dev's gate 1393 green on 2026-12-28, the same run; committed by Dev as 83696c4).
  After it, documentation only: journal chapters 173–178, the handoff of December 23 and the five rewiring increments from three original session records (record `git-record-2026-12-28-1010`; committed by Dev as aa1c22a on 2026-12-28, pushed, ce83a34..aa1c22a, 15 files).
  After it, the sixth: Initialization takes the canonical definitions as one flat list and reads the domains from them, the user `Create` out of the client (record `git-record-2026-12-28-1021`; direct run 1394 green; Dev's gate 1394 green on 2026-12-28, every headline identical to the direct run; committed by Dev as 962cd34, pushed, aa1c22a..962cd34, 11 files).
  After it, the seventh, closing step (4): the explicit user verbs and the four Held/Unheld rules retired, a request a `Latent` or a `Generate` (record `git-record-2026-12-28-1101`; direct run 1354 green; Dev's gate 1354 green on 2026-12-28, every headline identical to the direct run; committed by Dev as 795c597, pushed, 962cd34..795c597, 43 files).
  After it, documentation only: journal chapters 179–180, Initialization over flat definitions and the verbs' retirement from the session's original record (record `git-record-2026-12-28-1210`; committed by Dev as a32b8db on 2026-12-28, pushed, 795c597..a32b8db, 11 files).
  After it, the first increment of step (5): the bridge, `user.Bridge` and the Editor's supplied Problem rules judging instead of draco's once the mark is held (record `git-record-2026-12-28-1228`; direct run 1361 green; Dev's gate 1361 green on 2026-12-28, every headline identical to the direct run; committed by Dev as 738cbd3, pushed, a32b8db..738cbd3, 21 files).
  After it, the second: ownership of the supplied pairs, `editor.ProblemRuleUnowned` judging the provisional ontology (record `git-record-2026-12-28-1751`; direct run 1368 green; Dev's gate 1368 green on 2026-12-28, every headline identical to the direct run; committed by Dev as bd12a87, pushed, 738cbd3..bd12a87, 15 files).
  After it, documentation only: journal chapters 181–182, the bridge and the ownership of the supplied pairs from the session's original record, with two derived message counts corrected (record `git-record-2026-12-28-1826`; committed by Dev as a5df9cd on 2026-12-28, pushed, bd12a87..a5df9cd, 11 files).
  After it, the first increment of the User actor's persistence: `draco.dreams.user.Changes`, the definitions to write and the members to dereference from two ontologies, no actor and no file (record `git-record-2026-12-29-1019`; direct run 1379 green; Dev's gate 1379 green on 2026-12-29, every headline identical to the direct run; committed by Dev as 093404f, pushed, a5df9cd..093404f, 15 files).
  After it: GitHub #11 RESUMED by Dev for the drake parser, and the drake REPL's domain anchor `draco.drakerepl.DrakeREPL`, empty and staged in mods (record `git-record-2026-12-31-1428`; direct run 1388 green; Dev's gate 1388 green on 2026-12-31, every headline identical to the direct run; committed by Dev as d216968 on 2027-01-01, pushed, 093404f..d216968, 11 files).
  After it: the drake REPL's first fact, `draco.drakerepl.Draft`, the drake text as typed, listed by `DrakeREPL` (record `git-record-2027-01-01-1627`; direct run 1397 green; Dev's gate 1397 green on 2027-01-01, every headline identical to the direct run).
  Before it, 2026-11-10 after the single type-form renderer (record `git-record-2026-11-10-1714`, committed by Dev as e8dbd11 after his gate of 1200 green, pushed): the emitter's string-era type
  respelling removed, sentient Path authored `Primal([Waypoint])`, `TypeLeafTest` asserting every type leaf is a name, #11 open.
  Before it, the same day, after the definition-backed assembly of the drake surface (record `git-record-2026-11-10-1527`):
  `DefinitionText` and `DefinitionOf`, `Drake.emit` its guards and one call, #11 open. Before it, the same day, after the JOURNAL UPDATE (record `git-record-2026-11-10-1343`): chapters 113–127 written from the four
  original session records, coverage current through 043f578; the assembly recommendation is still preserved unaccepted. Before it,
  the same day, as a HANDOFF TO A NEW SESSION at Dev's direction (record `git-record-2026-11-10-1237`): the journal,
  39 commits behind at chapter 112, was the receiving session's first task.
  Before it, the same day, after the definition-backed record and codec sections (record `git-record-2026-11-10-1221`, committed by Dev as c70d6b8 after his gate of 1183 green, pushed): all six
  sections of the drake surface are rendered by definitions, #11 open. Before it, the same day, after the definition-backed actor
  section (record `git-record-2026-11-10-1120`, committed by Dev as 8b127aa after his gate of 1158 green, pushed):
  `ActorAspectText` and `ActorAspectOf` render the drake surface's actor section, #11 open, `uses` and codec next. Before it, the
  same day, after the definition-backed rule section (record `git-record-2026-11-10-1107`, committed by Dev as 1c96d63 after his gate of 1143 green, pushed):
  `RuleAspectText` and `RuleAspectOf` render the drake surface's rule section, #11 open, the actor section next. Before it, the same
  day, after the host-text bound (record `git-record-2026-11-10-1050`, committed by Dev as e2ca0be after his gate of 1128 green, pushed with its fold 2f75d5a the same day — the first push since 40d02df on November 6): three host-text
  leaves re-authored in drake and the remaining 21 asserted as a named seam list by `HostTextTest`. Before it, on 2026-11-09,
  after the rete wrap-type spelling (record `git-record-2026-11-09-1415`, committed by Dev as 2804904 after his gate of 1127 green): every Evrete type a
  definition names is a `draco.rete` wrap type; #49 stays open for configuration and capabilities. Before it, the same day, after
  the #63 constraint-4 increment (record `git-record-2026-11-09-1231`, committed by Dev as 995fade after his gate of 1127 green): the
  FactDisjointness rule guards the co-declaration hazard at definition time; #63 stays open for its grammar points. Before it,
  the same day, after the #47 increment (record `git-record-2026-11-09-1139`, committed by Dev as 929c850 after his gate of 1119 green): the stub predicate is
  `TypeDefinition.isStub`, one definition; #47 closed on the tracker the same day at Dev's instruction, 22 issues open; #50 closed the same
  morning (d026cd3); journal coverage reaches chapter 112.
- **`CHANGELOG.md`** — **current.** Release blocks through alpha.6 (2026-08-17); `[Unreleased]`
  carries one entry per commit since, written with each commit's record, and was consolidated
  into one section each (Added / Changed / Fixed / Build) with a lead paragraph on 2026-09-09.
- **`drake.dlt`** — current and authoritative for the surface.
- **`HOLARCHY.md` / `ORION.md`** — aspirational; vocabulary largely absent from code.

**Related documentation.** `README.md` (architecture, for a reader outside the tree),
`CHANGELOG.md` (the fact of each change), `draco-dev-journal/` (the session transcripts; the
`## Status` section of each chapter is its historical closing state), `DEVELOPMENT_HANDOFF.md`
(current resumption checkpoint), `src/main/resources/draco/drake.dlt`
(the surface specification).

**Local setup.** `CLAUDE.md` and `AGENTS.md` are tracked symlinks to this file;
`.claude` is an untracked local symlink to `.draco`. Inspect before any repair. With Dev's
approval, create only missing links using `ln -s DRACO.md CLAUDE.md`,
`ln -s DRACO.md AGENTS.md` or `ln -s .draco .claude` as appropriate; do not force-replace
an existing file, directory or different link. Never write through a symlink: many tools
replace it with a regular file. Tool-specific material (Claude Code
auto-memory, `.claude`/`.draco` settings) lives outside this file.

---

## 6. Gotchas worth carrying

- **Expression vocabulary has more than two consumers.** Alongside Drake and DracoGenerator,
  the SourceContract prototype and its tests carry operator cases. Retiring the `if` node
  passed scoped probes but failed two SourceContractTest cases in the first full run
  (chapter 81). Search every consumer and retain the full-suite gate. The TYPE vocabulary has a
  third consumer too: `AssemblyValidator` read a consumer's message type as text, caught by the
  unit type on 2026-10-21 and by the compact spellings of the example sweep on 2026-10-31, when it
  began comparing by identity through the definition's record.
- **A re-canonicalization that trees a string leaf gives the resolver names it never read.** A host-opaque string
  (`"(Gaze, Distance)"`, the pre-tree tuple) passes `NameResolution.form` unread; the tree it becomes is resolved leaf
  by leaf, by UNIQUE lookup with no own-package precedence. The sentient surfaces (2026-10-31) passed emit, parse,
  `DrakeCLI check` and the generator and failed the two-stage LOADER on `Distance` against `draco.base.Distance`. A probe
  of a surface change runs `DomainBuilder.load` over the scope too, not the CLIs alone.
- **Evrete** compiles conditions as Java at runtime: fully qualified class names required.
  Working memory is boxed — rule variables use `classOf[Integer]`, not `classOf[Int]`.
  A single-fact insert needs `Seq(fact): _*`. Tuple facts need a `forEach` declaration.
- **Two rules in one knowledge must not declare fact types related by inheritance.** Evrete
  resolves a fact's type by walking its supertypes; when more than one declared type fits, it
  resolves NEITHER and **skips the insert** — the fact never reaches working memory, both rules
  stay quiet, and the only trace is a `java.util.logging` warning ("due to ambiguity" / "insert
  operation skipped"). Nothing throws. A single rule declared anywhere up the chain works fine —
  `SubtypeFactVisibilityTest` measures both halves. The corpus is safe only by shape: each medium's
  session declares SIBLINGS (`PositionReport` + `FlightIntent`), and draco's validation session a
  disjoint taxonomy (`Problem` / `TypeDefinition` / `DomainType`). GitHub #63. Since 2026-11-09 the
  shape is a rule: `draco.FactDisjointness` refuses, in the Editor's validation session, a domain whose
  rules declare fact types related by derivation, naming the pair. The runtime finding itself stays
  measured by `SubtypeFactVisibilityTest` (the table's categorical row).
- **Actors** are thin membranes: `session.insert(msg); session.fire(); Behaviors.same`.
  `Rule.knowledgeService` is a singleton; Knowledge is per domain, Session per actor.
- **circe 0.14.1 has no `java.net.URI` codec** — the codec gate excludes parameters whose
  type has no derivable instance, sourced from `externalTypeImports`.
- **Values must be single-line.** No value in the corpus contains a newline, and drake's
  surface is line-based; a multi-line value breaks the round-trip.
- **macOS filesystem is case-insensitive** — same-package names differing only in case
  collide, and resources clobber silently.
- Use ` ```text ` not ` ```scala ` for pseudo-Scala; IntelliJ injects a parser into the latter.
- **`now` is required where the target binds a signature.** A `dyn` that meets a host method
  (`TypeName.equals`, `Dictionary`'s `Map` operations, `CLI.main`) or that is used as a function
  value (`TypeLoader.readDefinition`, `rooted`) cannot take by-name parameters in Scala; mark
  the parameter `now par …`. Find these by what a type DERIVES (a foreign parent, an explicit
  `main`) and by method-as-argument uses, not by method names.
- **Evrete's `execute` takes Java's `Consumer`; a Scala function value is refused there, a lambda literal
  converts.** A rule's `pattern` and `action` are functions (`(Knowledge -> Unit)`, `(RhsContext -> Unit)`,
  2026-09-20), applied as `pattern(knowledge)`; the engine's rule template writes `execute (action(_))` at
  the one call Evrete owns. Never hand a function value to a Java functional-interface parameter.
- **A factory argument is by-name, so a hand-written caller sequences its own effects.** Since lazy
  step 3 (2026-09-18) `X(expr)` evaluates `expr` on first read of the instance, not at the call. An
  argument that consumes state — a token cursor, an iterator, a `var` mutated afterwards — must be bound
  to a `val` before the call. `Drake.parse` had six such sites and failed 133 tests on the first run.
- **When a slot's type changes, grep its named-argument construction as well as its reads.** Changing
  `DracoAspect.derivation` from `[TypeName]` to `[Json]` (2026-09-21), every `.derivation` reader was
  found and moved; every `_derivation = Seq(TypeName(...))` construction was not — `Generated.scala`
  (hand-written, no definition) and twenty-one test sites stopped the first run at compile.
- **`loc` inside an actor action is not a binding.** `actorActionBody` renders `fix` as `lazy val` and
  `mut` as `var`; a `loc` falls through to the bare-expression case and its name is simply lost —
  the generated `receive` then references an undefined name. Use `fix` in `start`/`message`/`signal`
  (the first Editor draft, 2026-10-09, rendered four dangling expressions this way).
- **Codec eligibility is transitive since 2026-10-15** (it was not: `hasCodec` refused only function-like
  and host-external parameter types, so a factory parameter typed by a codec-less DRACO type —
  `DomainType`, `DomainOntology` — emitted a codec that could not compile, and `Actual` derived its
  populated `domain` as a `dyn` to dodge it, 2026-10-09). `namesCodecless` now loads the parameter's
  draco type and asks `hasCodec` of it with its loaded parent chain as family context; both are normalized
  through `targetTypes` before the check (otherwise Emission's neutral Text is wrongly judged codec-less). The Editor's
  `Accepted(ontology)` fact was the first type to need it. The `dyn` on Actual stays, for a different
  reason: the domain is derived from the definitions, not carried.
- **A lambda inside a splat argument is host text.** `insert(xs.flatMap(\d -> …): _*)` is one glued
  token to the parser (the dot rule), and `\d ->` reaches the target verbatim; bind the collection
  first (`fix definitions … flatMap(\d -> …)`, then `insert(definitions.toSeq: _*)`), 2026-10-15.
- **sbt does not copy hidden resources.** `src/main/resources/.json` and `.drake`, the nameless
  domain's anchor, never reach `target/classes` (HiddenFileFilter), so `loadType(TypeName.Null)` is a
  stub under sbt and `MinimalTypeTest` relies on that. A compiled-class probe that overlays resources
  with `cp -R src/main/resources/.` copies them and fails that one test; delete the dotfiles from the
  overlay.
- **`x: _*` with a BARE name is a named argument to the parser.** `f(definitions: _*)` reads as
  `definitions:_*` — the `name:value` call form — and renders `f(definitions = _*)`; an expression with a
  dot (`definitions.toSeq: _*`, `msg.members: _*`) is a glued token and passes through. The drift shows in
  `DrakeCLI check` as a surface loss on that line (2026-10-12).
- **A re-canonicalization sweep de-trees what the parser cannot tree.** `DrakeCLI parse` writes
  back what it reads; an infix condition authored as a tree (`{"==": [{"*": ["i1","i2"]}, "i3"]}`)
  came back as the string `"i1 * i2 == i3"` until the parser treed infix operators (2026-09-21).
  Three conditions (`PrimesFromNaturalSequence`, `RemoveCompositeNumbers`, `SelfDeclaration`)
  lost their trees this way on 2026-09-16; the generated Scala is identical, so no gate saw it.
  The operator layer restored all three on 2026-09-21. What the parser still cannot tree — a host
  `if`, a block — a sweep still de-trees: read the diff of every sweep.
- **A qualified reference in a `from` header or a `messageType` line is SPACE-separated package words**
  (`type Actual from draco dreams user Response`, `messageType draco dreams user Latent`), like the domain
  line — not dotted. The dotted form parses silently as one package word and a mangled name; `DrakeCLI
  parse` shows it at once (2026-10-12). Value types and expressions stay dotted (`draco.dreams.user.Latent`),
  and so does a `case` head's branch type, which is a value-type slot: `case latent draco.dreams.user.Latent [`
  (the parser read the dotted token as the binder's name until 2026-10-13).
- **A referrer of a NEW definition is regenerated after that definition is COMPILED.** The engine's `shadowedByHost`
  asks the classpath (`Class.forName`) whether a package the generated file imports already holds a simple name, and
  spells the reference in full when it does. So a file naming a type that was added in the same increment generates the
  bare spelling while the new type's class does not exist yet and the canonical full one once it does — Editor's
  `draco.FactDisjointness` line on 2026-11-09 and ActorAspectOf's `draco.draketarget.ActorAspectText` on 2026-11-10 both
  failed the first direct run this way. Order: generate the new definition, COMPILE it into the overlay, then generate
  its referrers; sbt's gate always sees every class, so only a pre-gate regeneration is exposed.
- **A Text-typed slot quotes two value shapes as literals.** In a `loc`/`fix` typed `Text`, a construction followed by a
  member (`TypeFormOf(x).value`) and a `*` tree (`step * level`) are generated as quoted strings. Bind the expression as
  a function and apply it (`loc typed (Dracon -> Text) \form -> TypeFormOf(form).value`), as ElementOf does (2026-11-12).
  The `*` case is a generator defect, observed and not fixed.
- **`message` is a section keyword, so it cannot be a lambda binder.** `\accepted message -> …` fails with "a lambda has no arrow":
  the parser stops the binder list at the actor section's word. Name it `reason` (RefusalOf, 2026-11-14).
- **`now` is a reserved word everywhere, including as a binding name.** A body binding called `now` is
  read as the strictness marker; name the thing `wave`, `current`, anything else (2026-10-12).
- **A new definition's simple name must be unique across the ontology, or every bare reference to it fails.** A body
  leaf resolves by unique lookup with no own-package precedence, so `genscala.TypeFormOf` beside `gendrake.TypeFormOf`
  failed twelve tests on the first direct run (2026-11-29) and was renamed `TypeSpellingOf`. Grep the corpus for the
  simple name before proposing one; the CLIs do not see it, the two-stage loader and the scoped gates do.
- **A self-declaration is keyed by name and package, parameters free.** `Format(F)` self-declares as
  `domain draco format Format`, as its members point at it; a rule comparing the whole structural TypeName
  refuses the corpus's own parameterized domain and everything deriving from it (the endogenous run found
  it, 2026-10-12). The same principle as Uniqueness: parameters compose references, not definitions.
- **A changed factory signature needs every caller recompiled in a direct run.** Adding a defaulted parameter to a generated factory
  changes the method's binary signature, so compiled callers in the overlay — main, mods and tests — fail with a missing method until
  they are recompiled (the Editor's fifth argument, 2026-12-28: `Initialization` and three suites). sbt recompiles them itself.
- **An actor test waits on what it asserts, never a fixed time.** A fixed sleep before reading a sink is a race: the gate of
  2026-12-27 missed 300 ms once, in the first suite of a cold test process. `domains.BoundedWait.until` (test tree) polls to a
  deadline; where the effect is invisible until the actor stops (the aerial `Consumer` writes its sink on its stop signal),
  `BoundedWait.counting` counts what the actor has processed. A load started for a measurement is stopped by process id and
  confirmed stopped.

## 7. Claude Code / Codex handoffs

**Shared documentation skill.** When Dev requests journal/documentation maintenance,
read [.draco/skills/update-draco-docs/SKILL.md](.draco/skills/update-draco-docs/SKILL.md).
Both agents use this single version-controlled procedure and its link checker, even
when their tool does not automatically discover that directory. Do not create a
second agent-specific copy or require a .claude link to read it. DRACO.md takes
precedence in a conflict. Only the skill file and checker are allowlisted under
.draco; local settings, worktrees and other material remain ignored.

This protocol works in both directions and is independent of the selected model.
Changing the agent or model does not change project permissions or accepted decisions.
The repository is the shared continuity record; private chat histories and tool-local
memory are optional evidence, not prerequisites or hidden sources of authority.
Since 2026-09-27 Dev alternates development sessions between Claude Code and Codex as a
standing practice; the cadence is set by experience, so every session begins by receiving
a handoff and every completed increment ends by preparing one.

### Receiving a handoff

1. Read these rules and `DEVELOPMENT_HANDOFF.md`, then inspect the actual branch, HEAD,
   working-tree changes and relevant files. Do not reset, overwrite or assume ownership
   of another agent's uncommitted work. A clean tree and matching commit are observations,
   not permanent properties of a handoff.
2. Read the latest journal Status and only the chapters, git records or transcripts
   needed for the current task. Earlier sessions already covered by the journal need
   not be re-imported. If evidence is unavailable, record the gap rather than invent it.
3. Distinguish implemented, generated, compiled, tested, committed and pushed states.
   Record who ran tests, their code checkpoint, scope and report-only numbers. A result
   from before a relevant edit does not verify that edit; local remote-tracking state
   is not fresh proof of a remote push.
4. Summarize the recovered checkpoint and any discrepancies. Continue only the work
   Dev has authorized; proposed next steps and deferred decisions are not approvals.

### Preparing a handoff

1. Update `DEVELOPMENT_HANDOFF.md` with the agent/date, branch and observed HEAD, changes
   still in the tree, completed work, verification evidence, blockers, decisions and the
   next authorized action. Identify a destination if Dev has chosen one; otherwise leave
   the checkpoint available to either agent. Writing it does not launch another session.
2. Keep DRACO.md, README.md, CHANGELOG.md and the git record aligned with changes actually
   made. Shared decisions and durable lessons belong in these project files, not only in
   auto-memory. Do not overwrite another tool's private memory as a substitute for handoff.
3. Track journal coverage separately from code/documentation currency. Reconcile the last
   chapter's closing commit with git history, including changes from either agent. Name
   uncovered ranges and available sources. Do not silently skip older uncovered work to
   reach a newer Codex or Claude Code increment.
4. When writing journal chapters, follow the Introduction's Journal Conventions: source
   Dev's words verbatim and model replies near-verbatim, label Claude and Codex distinctly,
   preserve corrections, and summarize delegated command results with their provenance.
   Git records and diffs support factual summaries, not reconstructed dialogue. Missing
   transcripts must be disclosed; voice noise and duplicate delivery are not new decisions.
5. Update the chapter index when adding chapters. Advance `draco-docs-synced-through`
   markers only after reviewing the corresponding chapters against DRACO.md and README.md.
   Keep coverage gaps explicit; never advance a marker merely because code is newer.
6. Give Dev a concise handoff summary, the remaining verification or decisions, and any
   requested commands to run. Do not commit, push, run sbt, create an issue or contact
   another agent merely because a handoff is ready.

### Transcript integrity at handoff

Compaction summaries are working context, never quotation evidence. Before journal
updates, recover original message records and preserve a bounded project-local extract
with source identity, sequence, timestamps, text hashes and explicit exclusions. Report
user/reply counts and paired exchanges separately; do not count event mirrors twice.
Distinguish missing originals, editorial omissions and the currently unanswered turn.
Report observed compactions without attributing gaps to them absent evidence. Verify
older quotations when extending an already-journaled task, but preserve historical Status.
Prefer a new development task at a verified increment boundary after the handoff is
current, not solely because compaction occurred. No task is created automatically.

<!-- draco-docs-synced-through: chapter 182 -->

**Role presence increment (2026-10-22, Codex; Dev verified 857 / 61).** Dev accepted Presence-typed
rule/actor slots and their field-level encoding. Absent omits the key; Present writes its
aspect object even when empty. The generator supports this encoding for Presence of the
two role-aspect types, checking codec eligibility on their contained aspect; it does not
supply a general Presence codec. Parser, emitter, role dispatch, completeness, loader stub
checks, dreams binding validation and inspection scripts use the distinction. BodyElement
and ActorAspect are canonical plain types; the frozen fixtures and exclusions are removed.
Four RolePresenceTest cases cover absent/rule/actor/both through JSON, Drake and generation;
four restored corpus tests bring the expected gate to 857 tests / 61 suites. The surface-loss
baseline above changes to zero; Dev’s full gate verified 857 / 61 on its first run.

The final direct compiled-class probe passed all 857 tests, 62 suites including Runner
discovery, no failures or aborts. Main/mods and test resources were on loader roots. All
other report-only headlines matched, including zero pending mods actors. Dev subsequently
verified 857 tests / 61 suites with the same headlines and no failures or aborts.

**Executable empty-role coverage (2026-10-22, Codex; Dev verified 861 / 61).** Four additional
RolePresenceTest cases compile and load the absent/rule/actor/both projections after carrier
round-trip. Declared rules register and permit session firing; declared actors process a
String and an Int through BehaviorTestKit, staying alive without effects. Both roles work
in the composed projection. No production behavior or corpus change. The tests do not
measure invocation count of an empty rule action. All 861 tests passed directly, 62 suites
including discovery, every report-only headline unchanged. Dev’s first full gate verified
861 tests / 61 suites, zero failures or aborts and matching headlines.
Record: `git-record-2026-10-22-0739`. Latest Dev-verified baseline is 861 / 61; commit pending.

**Example membership (2026-10-23, Codex; Dev verified 873 / 62).** Dev accepted reciprocal
membership for sixteen existing example definitions after the audit at 375c513. Five domain
trios now list their already-owned members; their missing Drake surfaces were emitted and
parsed back. Existing hand-written example companions retain their conventions, changing
only elementTypeNames. No body sweep or projection repair: the example map stays 28 match /
20 differ. Two new consistency tests plus ten newly active parser checks bring the direct
run to 873 tests, 63 suites including discovery, all passed. Surface-loss coverage grows to
125 (zero losses) and parse scope to 110 + 15; all other headlines match, pending mods actors 0.
Dev’s first full gate passed 873 / 62 with all expected headlines matching; commit pending.
Record: git-record-2026-10-23-1048. Audit: EXAMPLE_DOMAIN_AUDIT.md.

**Example resolution bindings (2026-10-23, Codex; Dev verified 875 / 63).** Dev accepted
io.circe.HCursor in ScalaTarget HostBindings and AerialSink supplied explicitly by the
example caller. HostBindings' trio adds the qualified cursor binding; ExampleScope is a
test caller helper supplying canonical dependencies, six example declarations and the
qualified sink binding. ExampleLoadingTest gates all 48 definitions against direct resolution,
reversed declaration order, no stubs, and failure when either external binding is withheld.
No body sweep or projection repairs. Two added tests and one suite yield 875 / 63; all
report-only headlines remain unchanged in the full direct run: 875 passed, 64 suites
including discovery, zero failures or aborts, pending mods actors 0. Dev’s first full sbt
gate verified 875 / 63, zero failures or aborts and matching headlines.
Record: git-record-2026-10-23-1106.


**Aerial OriginateReport (2026-10-23, accepted; Dev verified 880 / 64).** Its Drake/JSON now
owns the existing report conversion and its Scala is regenerated. Exact projection and
normal/default runtime checks pass. Full direct verification: 880 tests / 65 suites
including discovery, zero failures or aborts, with current main/mods/test resources.
Dev’s first full sbt gate passed 880 / 64. That increment measured a 29/19 example
map, zero losses across 126 types, 110 + 16 parse scope; other headlines unchanged.
No failed/canceled/ignored/pending tests or aborted suites; all expected headlines matched.
Dev committed and pushed the Aerial repair as 3608fab.


**Marine OriginateReport (2026-10-23, accepted; Dev verified 886 / 65).** Its Drake/JSON owns
its existing conversion and Scala is regenerated. Exact projections and runtime checks
cover normal input, integer truncation and missing fields. Full direct verification passed
886 tests / 66 suites including discovery, zero failures or aborts, with main/mods/test
resources on loader roots. Dev’s first full sbt gate passed 886 / 65. That increment measured
30/18 examples, zero losses across 127 types and parse scope 110 + 17; other headlines
unchanged. That gate passed 886 / 65, with zero failed/canceled/ignored/pending tests
and zero aborted suites. Dev committed and pushed the Marine repair as bd6b7b3.


**Terrestrial OriginateReport (2026-10-24, accepted; Dev verified 893 / 66).** Its existing
conversion now lives in Drake/JSON and its Scala is regenerated. Exact projections and
runtime checks cover normal input, positive and negative truncation, and missing fields.
Full direct verification passed 893 tests / 67 suites including discovery, with zero
failures or aborts and current main/mods/test resources on loader roots. Dev’s first full sbt gate passed
893 / 66, zero failed/canceled/ignored/pending tests and zero aborted suites. That increment measured 31/17 examples, zero losses across 128 types,
parse scope 110 + 18; other headlines unchanged. Latest Dev-verified baseline is
893 / 66 at that checkpoint. Dev committed and pushed the Terrestrial repair as 97bf690.


**Ethereal OriginateReport (2026-10-25, accepted; Dev verified 900 / 67).** Its existing
conversion now lives in Drake/JSON and its Scala is regenerated, closing the fourth audited
conversion-helper gap. Exact projections and runtime checks cover normal input, positive
and negative truncation, and missing fields. Full direct verification passed 900 tests /
68 suites including discovery, zero failures or aborts, with current main/mods/test resources
on loader roots. Dev’s first full sbt gate passed 900 / 67, zero failed/canceled/ignored/pending tests
and zero aborted suites. That increment measured 32/16 examples,
zero losses across 129 types, parse scope 110 + 19; other headlines unchanged. Latest
Dev-verified baseline is 900 / 67 at that checkpoint. Dev committed and pushed e819663.


**World Cartesian (2026-10-25, accepted; Dev verified 908 / 68).** The tuple overload now lives
in the definition as a global apply method with a strict tuple parameter. Generated Scala
preserves lazy scalar arguments, defaults and Null and includes the accepted inferred
coordinate codecs. Six focused tests cover exact projections, evaluation behavior and codecs.
All discovered suites passed directly: 908 tests / 69 suites including discovery, zero failures
or aborts, current main/mods/test resources on loader roots. Dev’s first full sbt gate passed 908 / 68, zero failed/canceled/ignored/pending tests
and zero aborted suites. Current
headlines: 33/15 example map, zero losses across 130 types, parse scope 110 + 20; all others
unchanged. That checkpoint passed 908 / 68. Dev committed and pushed the Cartesian repair as 804c8a4.


**World Observable (2026-10-25, accepted; Dev verified 918 / 69).** Both geodetic helpers
now live in Drake/JSON with strict parameters. Generated Scala preserves lazy frames and
defaults and includes nested Cartesian codecs. ExampleScope explicitly binds the existing
Geodesy helper; the first direct run exposed this dependency in two loading failures.
After the binding correction, all discovered suites passed: 918 tests / 70 suites including
discovery, zero failures or aborts, current main/mods/test resources on loader roots.
Dev’s first full sbt gate passed 918 / 69, zero failed/canceled/ignored/pending tests
and zero aborted suites. Current headlines: 34/14 example map, zero losses across 131 types,
parse scope 110 + 21; other headlines unchanged. That checkpoint passed 918 / 69. Dev committed and pushed the Observable repair as 81154e3.


**World Provider (2026-10-25, accepted; Dev verified 925 / 70).** Its explicit World actor role
and existing forwarding action now live in Drake/JSON. Regenerated Scala preserves lazy
target capture, unchanged delivery and inert signals. Four focused tests and the existing
World assembly checks pass. Full direct run: 925 tests / 71 suites including discovery,
zero failures or aborts, current main/mods/test resources on loader roots. Dev’s first full sbt gate passed
925 / 70, zero failed/canceled/ignored/pending tests and zero aborted suites. Current headlines: 35/13 example map, zero losses across 132 types, parse scope
110 + 22; all others unchanged. That checkpoint passed 925 / 70. Dev committed and pushed Provider as 3648806.


**World Consumer (2026-10-25, accepted; Dev verified 933 / 71).** Its World actor role and
Position-to-Location case now live in Drake/JSON. Regenerated Scala preserves strict local
bindings, Observable conversion, rounding, ignored other messages, lazy callback capture
and inert signals. Five focused tests and existing World assembly/transform checks pass.
The Location call is positional; the named-construction qualification loss observed then was
repaired on 2026-10-26 (below). Full direct run: 933 tests / 72 suites including
discovery, zero failures or aborts, current main/mods/test resources on loader roots.
Dev’s first full sbt gate passed 933 / 71, zero failed/canceled/ignored/pending tests
and zero aborted suites. Current headlines: 36/12 example map, zero losses across 133 types,
parse scope 110 + 23; other headlines unchanged. Dev committed and pushed this increment as a8b5447 after the 933 / 71 gate.


**October 26 handoff.** All accepted work through a8b5447 is verified and committed by Dev.
DEVELOPMENT_HANDOFF.md contains the current checkpoint, commit ledger and direct-run procedure.
The named-construction qualification repair it preserved as unaccepted was accepted and built
the same day (next paragraph). Documentation currency
is through this handoff; chapters 105–112 now cover the session from original records, including
the prior Claude closing exchange and the correction of the initially omitted journal work.
The source audit verifies recoverability across both observed compactions; its frozen boundary
is Dev’s acceptance of this repair, excluding the repair’s final reply. Private agent memory
is not a prerequisite.


**Named construction spells its head (2026-10-26, Claude Code; Dev verified 936 / 72).** Dev accepted
"spell the named-construction head as authored/resolved, same as the positional path, with one
cross-package compile-and-run test checking scoped and unscoped generation", after the reading was
verified by a direct probe: `DracoGenerator.constructionInitializer` spelled the SLOT TYPE's last
segment, so a Consumer variant constructing `domains.terrestrial.Location(latitude:…)` in
domains.world generated bare `Location(_latitude = …)` and scalac refused it; the positional path
renders the head verbatim, which is why the accepted Consumer compiles. The head is now
`expression(operands.head)` — as the author or the scope in effect spelled it; unscoped a
cross-package construction keeps its qualification, scoped the engine shortens it to the bare name
and adds the selective import. The factory check and the `_name` mapping are unchanged. MEASURED
before building: only three definitions carry a named argument, all examples — Input authors its
own package's Position bare, Output is not intercepted (LocationReport has no factory), Observable's
construction sits in a dyn body — and old and new engine generate byte-identical Scala for all
three and for Consumer, so no committed file regenerates. Two adjacent observations surfaced, NOT
recommended or accepted: the method keys its factory lookup on the slot type rather than the head,
and a dyn-body result never maps named parameters to the factory's `_` convention (Observable
authors `_geocentric` by hand, a Scala spelling in a drake source). `NamedConstructionTest` (3) is
the 72nd suite: the probe constructs Location inside a global dyn, the generated file imports only
`draco._` and `domains._`, both generations are compiled with the runtime compiler and run. Full
direct run 936 / 73 including discovery, every headline unchanged; Dev's first full gate 936, zero
failed/canceled/ignored/pending, pending mods actors 0. Committed and pushed by Dev as e241378.


**A dyn's result is intercepted as a named construction (2026-10-26, Claude Code; Dev verified 937 / 72).**
Dev accepted "route a dyn's result (body `fix value` and leaf) through constructionInitializer with
the existing expression fallback, re-author Observable's `_geocentric:` as `geocentric:` with its JSON
re-canonicalized and Scala byte-identical, and add one NamedConstructionTest case." A dyn's RESULT had
rendered through the plain expression, so a named argument reached Scala without the factory's `_`
prefix and Observable's `fromGeodetic` authored `_geocentric:` by hand. MEASURED first: 86 `fix value`
results, one a named construction, four Text-typed PATHS (`rendered.value` and the like) that the full
initializer's String-slot rule would have quoted — so the route is `dynResult`, the construction
interception with `expression` as fallback, at all five result sites, never `defaultInitializer`.
ONE ENABLING CHANGE, flagged with the gate: the interception looked up only a DOTTED slot type, and
Observable's result is `fix value Observable`, so the generator now keeps `definitionInEffect`, a lazy
thread-local set while a definition is spelled (`generateSpelled` → `spelledSource`), and a bare slot
type resolves against that definition's package, as `namesCodecless` resolves a bare parameter type;
unscoped and scoped generation agree, canonical spelling having qualified such names already. Only
Observable.json moved (one leaf); Observable, Input, Output and Consumer regenerate byte-identical.
NamedConstructionTest +1 (body and leaf result, compiled and run), its own-package case authoring the
slot type bare. Preserved then, built next: the interception keyed its factory lookup on the slot type, not
the applied head. Direct run 937 / 73 including discovery; Dev's first full gate 937, every headline
unchanged, pending mods actors 0. Committed and pushed by Dev as 9779e39.


**The head decides the construction (2026-10-27, Claude Code; Dev verified 938 / 72 on 2026-10-29).** Dev
accepted "key constructionInitializer's factory lookup on the applied head (dotted as spelled, bare against
the definition in effect) instead of the slot type, and add one NamedConstructionTest case with a parent-typed
slot, compiled and run." The interception had loaded the SLOT type to ask whether a named application was a
factory call; a probe `dyn make domains.terrestrial.Terrestrial domains.terrestrial.Location(latitude:…)`
rendered `Location(latitude = 1.5, …)` unmapped, Terrestrial being a domain with no factory. The lookup now
asks about the HEAD leaf — dotted as spelled, bare against the definition in effect, a non-name head no
construction — and `constructionInitializer`, `dynResult` take the value alone; the slot type plays no part,
as it never did on the positional path. Corpus impact nil by construction: at the three named sites and in
Consumer the head names what the slot named, all four byte-identical. NamedConstructionTest +1 (the
parent-typed slot, compiled and run, the result a Location). This closes the three observations of October 26;
nothing from the named-construction thread remains preserved. Direct run 938 / 73 including discovery on
2026-10-27; Dev's first full gate 938 on 2026-10-29, every headline unchanged, pending mods actors 0.
Committed and pushed by Dev as 112f277.


**Terrestrial Output carries its Location branch (2026-10-29, Claude Code; Dev verified 942 / 73).** Dev accepted
"re-author Output's message as a case branch binding location to domains.terrestrial.Location, with the
three strict bindings and consumer(report), the report constructed in the OriginateReport form,
Output.scala regenerated from the definition, and one OutputProjectionTest covering exact trio agreement,
one report per Location, ignored other messages and lazy consumer capture." Output was the one example
difference the audit found to be more than spelling: its message body read `location` with no binder (the
hand-written `case location: Location =>` never reached the definition) and constructed the report as a
named application of factory-less LocationReport, which the engine passes through unmapped and Scala has no
apply to meet. The body is now `case location Location [ … ]` — bare, Location being in Output's own
package — with `now fix payload`, `now fix report LocationReport new LocationReport { … }` (host text, the
form OriginateReport carries since 97bf690; two bindings, the accepted "three" counted the consumer line)
and `mon consumer(report)`. JSON re-canonicalized, Scala the generator's output: the dispatch with the
generator's `case _ => ()`, and the Terrestrial actor convention the hand-written file lacked
(`elementTypeNames`, a `knowledge` registering the domain's two rules, as Creator has). No engine change;
LocationReport kept no factory then, a `json` factory on it being adjacent and unrecommended (accepted and built the
next day, below). OutputProjectionTest
(4) is the 73rd suite; the first direct run failed its lazy-capture case through the TEST's own strict
helper parameter, corrected before the second. Direct run 942 / 74 including discovery; Dev's first full gate
942, every headline matching. Example map 37 match / 11 differ (table updated in this commit); every other
headline unchanged, pending mods actors 0. Committed and pushed by Dev as c5b8089.


**LocationReport constructs through a json factory (2026-10-30, Claude Code; Dev verified 947 / 74).**
Dev accepted "Build the LocationReport json factory with both terrestrial sites re-authored" — the
recommendation being LocationReport's first drake surface carrying `factory parameters par json Json`, its
JSON re-canonicalized, its hand-written companion replaced by the generator's output, the two terrestrial
sites (OriginateReport's action, Output's Location branch) re-authored `fix report LocationReport
LocationReport(payload)` and regenerated, one LocationReportTest, the three sibling reports to follow. Five
definition sites built a report as the host-opaque `new X { override lazy val typeDefinition …; override
lazy val json = payload }` because the four report types (LocationReport, PositionReport, FixReport,
EphemerisReport) were JSON-only, no surface, no elements, no factory. A Dracon carries `json` and Dracon's
own factory is `par json Json`; the derived report's factory is the same constructor. PROBED first with the
compiled CLIs: the BARE `Json` spelling (HostBindings' key, Dracon.drake's own) generates `apply(_json: =>
Json)`, the Dracon-shaped codec and `Null = apply(Json.Null)` with `import io.circe.{Decoder, Encoder,
Json}`; the qualified spelling generates a `null.asInstanceOf[io.circe.Json]` Null and was not used. Both
sites regenerate with exactly one line changed (`lazy val report = LocationReport(payload)` in the rule,
`val report = LocationReport(payload)` in the strict branch); the companion's trait, kind-vals and loader
line are unchanged; tests' hand constructions stay valid. No engine change. LocationReportTest (3) is the
74th suite — the trio, the by-name argument evaluated once on first read and never when unused, the codec
round-trip; the existing OriginateReportTest and OutputProjectionTest pin the regenerated sites unchanged.
The new surface enters the parse scope (110 + 24) and the surface-loss coverage (134), activating two
DrakeParseTest checks; the example map stays 37 / 11, the three files being the generator's output (table
updated in this commit). The first direct run stopped at test compilation on an accessor in the new test
(`TypeForm.text(valueType.json)`), corrected before the second; Dev's first full gate 947, every headline
matching, pending mods actors 0; committed and pushed by Dev as e138f04. Adjacent then, built next: the three
sibling reports by the same pattern; the four *Intent types share the shape but no definition constructs them.


**The sibling reports take the json factory (2026-10-30, Claude Code; Dev verified 956 / 75).**
Dev accepted "Build the three sibling report factories in one increment": aerial PositionReport, marine
FixReport and ethereal EphemerisReport each gain the surface `type X from <Medium> draco format dracon Dracon`
with `factory parameters par json Json`, JSON re-canonicalized, companion replaced by the generator's output
(27 lines added, none removed: `apply`, the Dracon-shaped codec, `Null`), and each medium's OriginateReport
re-authored `fix report X X(payload)` and regenerated on that one line — all probed with the compiled CLIs
before the recommendation and built as probed, `DrakeCLI check` clean over the three media. No engine change.
`ReportFactoryTest` (3) is the 75th suite, one suite because the three definitions are one pattern, each case
iterating over the three: the trio, the by-name argument, the codec round-trip; the four OriginateReportTests
pin the regenerated rules unchanged. Every report in the example chain now constructs through its definition,
closing the thread Output's unbound `location` opened on October 29. The three surfaces enter the parse scope
(110 + 27) and the surface-loss coverage (137), activating six DrakeParseTest checks; the example map stays
37 / 11 (table updated in this commit). Direct run 956 / 76 including discovery, green on its first run; Dev's first full gate 956 / 75, every
headline matching, pending mods actors 0. Committed and pushed by Dev as 8540341. The four *Intent types remained an
observation until the next increment.


**The four Intent types take the json factory (2026-10-30, Claude Code; Dev verified 967 / 76 on 2026-10-31).**
Dev accepted "Accepted, build it" on the recommendation that aerial FlightIntent, marine VoyageIntent, ethereal
LaunchIntent and terrestrial MarchIntent — each medium's entry message, the fact its OriginateReport joins, and the
one remaining shape of the kind the report thread repaired: medium + Dracon, no elements, no factory, no surface,
constructed only by tests as host text — take the json factory the reports took: the surface `type X from <Medium>
draco format dracon Dracon` with `factory parameters par json Json`, JSON re-canonicalized (the factory record and
nothing else), companion replaced by the generator's output (25 lines and two imports added, none removed: `apply`,
the Dracon-shaped codec, `Null`), the eight test sites — the four OriginateReportTests, the marine, ethereal and
terrestrial chain tests and AerialAssemblyTest — re-authored `X(payload)`, probed on FlightIntent with the compiled
CLIs before the recommendation and built as probed, `DrakeCLI check` clean over the four media. No engine change
and no definition site: no definition constructs an intent, Creator's messageType being Dracon. The four strict
`override val json` sites change nothing observable, each payload being an already-built value the by-name binding
captures. `IntentFactoryTest` (3) is the 76th suite, one suite because the four definitions are one pattern, each
case iterating over the four: the trio, the by-name argument, the codec round-trip. Every message in the example
chain — four intents, four reports, the World's Location sink — now constructs through its definition; nothing
from the report thread remains preserved. The four surfaces enter the parse scope (110 + 31) and the surface-loss
coverage (141), activating eight DrakeParseTest checks; the example map stays 37 / 11 (table updated in this
commit). Direct run 967 / 77 including discovery, green on its first run; Dev's first full gate 967 / 76 on 2026-10-31,
every headline matching, pending mods actors 0. Committed and pushed by Dev as 3a3cbfc.


**Position and Location take their surfaces and the generator's companions (2026-10-31, Claude Code; Dev verified
974 / 77).** Dev accepted "Accepted, build it" on the recommendation that aerial Position and
terrestrial Location — the two coordinate types of the example chain, and of the eleven example differences the
two whose companions lacked something the DEFINITION carries rather than companion spelling — take their drake
surfaces as the emitter renders them (`type Position from Aerial`, three `fix` elements, a factory with three
defaulted `par` lines) and have their hand-written companions replaced by the generator's output, which differs
only by the codec inferred from the elements: 21 lines, `encoder` writing the three fields by name, `decoder`
reading each through `Option` with the factory default for a missing field, and the imports — Cartesian's
accepted inferred codecs of 2026-10-25 being the precedent. Probed with the compiled CLIs before the
recommendation: parsing each emitted surface reproduces the committed JSON byte for byte, so no JSON moves;
trait, loader line, kind-vals, `apply` and `Null` are unchanged, so Input, world Consumer and five tests
construct as before. Built as probed, `DrakeCLI check` clean over both media; no engine change.
`CoordinateProjectionTest` (3) is the 77th suite, each case iterating over the two: the trio (with the element
names and the three defaults), the lazy once-evaluated arguments with Null and an omitted argument at zero, the
codec (three fields by name, an empty object to the defaults, a lone third field, an invalid latitude refused).
The two surfaces enter the parse scope (110 + 33) and the surface-loss coverage (143), activating four
DrakeParseTest checks; the example map moves to 39 / 9 (table updated in this commit). Remaining example
differences, all companion spelling: the three ConsumeReport companions, the five domain objects, aerial Input.
Direct run 974 / 78 including discovery, green on its first run; Dev's first full gate 974 / 77, every headline
matching, pending mods actors 0. Committed and pushed by Dev as 23333f3.


**The example map closes and becomes a gate (2026-10-31, Claude Code; Dev verified 982 / 77).** Dev accepted
"Accepted, build it" on the recommendation that the nine remaining example differences — all companion spelling:
the three ConsumeReport companions (ethereal, marine, terrestrial: `with DracoType` and `override`), the five domain
objects (Aerial, Ethereal, Marine, Terrestrial, World: the same two words, `import domains._` and the wildcard world
import) and aerial Input (`elementTypeNames`, the unused private `knowledge` Creator carries, lazy bindings in
`receive`) — be closed in one increment: the four ConsumeReports, which had no drake surface, take the surface
`DrakeCLI emit` renders (`type ConsumeReport`, the domain line, `rule` with one `var report <Report>` and a `mon`
action), their JSON RE-CANONICALIZED by parsing it back — the host-opaque action string becomes a call tree, aerial's
`ctx.getRuntime().get("consumed")` a nested one, and the aspect keys take the canonical order — with the Scala
generated from either JSON identical; the nine companions are replaced by the generator's output; and
`ExampleDomainsGenTest`, a report-only discovery map since 2026-06-23, is tightened into the gate its own comment
named — zero differ, zero error, zero missing, asserted — so the example-map row leaves the §1 table, the third
measurement to become an assertion. Probed with the compiled CLIs before the recommendation (all nine generated
companions compile against the current classes, the ConsumeReport round-trip as described) and built as probed:
`DrakeCLI check` clean over the five media. No engine change, no new suite. Aerial ConsumeReport's companion
already matched and regenerates byte-identical from the re-canonicalized JSON; Input's `knowledge` registers the
domain's two rules and is never evaluated, and its two bindings become `lazy val`, drake.dlt EVALUATION's default.
The four surfaces enter the parse scope (110 + 37) and the surface-loss coverage (147), activating eight
DrakeParseTest checks (table updated in this commit). After this every example definition under
`src/mods/resources/domains` is a trio or a JSON-only type whose companion is the generator's output, and the
example inventory the October sessions worked through is empty; deferred activation and the .dcon migration
remain, neither accepted. THE FIRST DIRECT RUN FAILED ONE TEST, ExampleLoadingTest's all-48 resolution: the treed actions name
`domains.<medium>.<Medium>Sink.record`, and resolution knew only AerialSink, bound by the example caller on 2026-10-23
when Consumer's action was a tree; `ExampleScope` now binds the four sinks by qualified name, the same decision, and
the loading test checks each is a binding, not a member. Second direct run 982 / 78 including discovery, green, every headline as stated; Dev's first full gate 982 / 77 on
2026-10-31, every headline matching, pending mods actors 0. Committed and pushed by Dev as 7be1497.


**The example bodies are swept and the validator compares by identity (2026-10-31, Claude Code; Dev verified 983 / 77).** Dev accepted "Accepted, build it" on the recommendation that the twelve example definitions the
compact form changes — the four Creators, the four OriginateReports, aerial Input, terrestrial Output, world Consumer and
Provider, the one part of the corpus the October 21 sweep left out — be swept as that corpus was: JSON compacted with
`uses` records, drake surfaces re-emitted, Scala regenerated and pinned by the example gate, the other 36 untouched;
together with `AssemblyValidator` comparing a consumer's message type with the actor's by IDENTITY through the
definition's record instead of by text, and one assembly test over a compact definition. MEASURED before recommending,
with a probe compacting all 48 through the example caller scope: `draco.format.dracon.Dracon` shortens to `Dracon` in
the Creators' and Output's consumer parameter and the OriginateReports' binding (the host text inside
`ctx.getRuntime().get[…]` keeps its spelling); `domains.world.World` to `World` in Input's `worldConsumer` (recorded)
and in Consumer's and Provider's parameter and `Actor(World)` header (own package, unrecorded); Position and Location
in Consumer's case branch and Input's binding; the factory's `ActorType`, recorded as the dreams records carry it;
anchors — Output's `messageType domains world World`, every derivation — stay in full. Built as probed: the surfaces
are `Drake.emit` of the compact form with a `uses` section, the JSON `DrakeCLI parse` of each new surface (equal to
the probe's compact JSON, so the round trip holds), the Scala `GeneratorCLI generate` over the current resources —
two to eight lines per file, the selective imports gained and the qualified spellings shortened, unscoped and scoped
generation byte-identical for all 48 — and `DrakeCLI check` clean over the five media. THE VALIDATOR compared
`m.text` with `messageType.namePath` as strings, the third consumer of the type vocabulary (§6); over the swept tree
the old one fails both assembly suites with five errors of the shape "expects a consumer of World but receives
domains.world.World". Now `identity(td, text)` resolves through `NameResolution.recorded(td)`, completes a bare result
with the definition's own package (the compact form's convention for a bare name) and both sides compare by
`namePath`, parameters free, as definitions are keyed; nothing is loaded or discovered. The actor's message type is an
anchor the carrier holds in full (the surface elides Provider's own-package `messageType World`), so the completion is
exercised today only on the consumer side — the new WorldAssemblyTest case's first focused run failed on the test's
own assertion that it reads bare, corrected before the direct run. WorldAssemblyTest +1 pins the three compact
spellings with their records, the actors' identities, the clean service and a crossed binding reported in full. No
headline moves: twelve surfaces re-emitted, none added. After this every definition in the corpus is in the compact
form but the five sentient JSON-only types (Direction, Ego, Lean, Percept, Waypoint) whose tuple value type is the
pre-tree string `"(Double, Double)"` and which alone fail `parse(emit(td)) == td` — an observation, not recommended;
deferred activation and .dcon remain, neither accepted. Direct run 983 / 78 including discovery, green on its first
run, every headline as stated; Dev's first full gate 983 / 77 on 2026-10-31, every headline matching, pending mods
actors 0. Committed and pushed by Dev as ded1b5b.


**The sentient domain takes its drake surfaces (2026-10-31, Claude Code; Dev verified 1005 / 77 after one accepted correction).** Dev accepted
"Accepted, build it" on the recommendation that the eleven sentient definitions — Sentient, Course, Direction, Distance,
Effect, Ego, Gaze, Lean, Path, Percept, Waypoint, the one example domain with no drake surface, JSON-only since 2026-06 —
take the surfaces `DrakeCLI emit` renders, that the five whose derivation argument is a tuple (Direction, Ego, Lean,
Percept, Waypoint) be re-canonicalized by parsing the surface back, and that the eleven companions be replaced by the
generator's output. The five alone in the corpus failed `parse(emit(td)) == td`, for one reason: the tuple argument to the
parent — `Primal((Gaze, Distance))` — sat in the derivation's type parameter as the pre-tree STRING `"(Gaze, Distance)"`,
the form before type-form trees of 2026-09-17; every other pre-tree value type was re-canonicalized by a sweep that
parsed its surface, and the sentient domain had none to parse. MEASURED on a scratch copy with the compiled CLIs before
recommending: eleven surfaces of one or two lines (`type Waypoint from Sentient draco Primal((Gaze, Distance))` and the
domain line; Sentient's lists its ten members); parsing back reproduces six JSON byte for byte and moves exactly one
leaf in each of the five, to the Objective `{"(,)": ["Gaze", "Distance"]}`; the Scala from either JSON is
whitespace-identical to the committed companions (a leading blank line, one more in Distance and Sentient, a trailing
space on Sentient's trait line — the example gate normalizes whitespace, which is why it never saw them); `DrakeCLI
check` clean; the compact form changes none of the eleven. Built as probed, the surfaces copied in unchanged, the JSON
parsed from them, the Scala generated over the current resources; `DrakeCLI check` over the domain: surface drift 0, json
drift 0. No engine change, no new test: the round trip is what the 22 newly active DrakeParseTest checks assert. The
eleven surfaces enter the parse scope (110 + 48) and the surface-loss coverage (158 types) (table updated in this
commit); the example gate stays 48 / 0. Every definition under `src/mods/resources/domains` is now a trio. THE DIRECT RUN FOUND
what the probe missed: 1004 of 1005 passed, ExampleLoadingTest's all-48 resolution failing on `Ambiguous type 'Distance':
domains.sentient.Distance, draco.base.Distance` — the string leaf was host-opaque text the resolver never read; the tree
makes `Distance` a name, and a bare name resolves by unique lookup with no own-package precedence (2026-10-20). The probe
had run every CLI but not the two-stage loader, the one consumer that resolves type-form leaves (§6). Measured after: the
whole ontology holds exactly two ambiguous bare anchor parameters, these; spelled `domains.sentient.Distance` in full,
the sweep's convention for a non-unique simple name (Decoder and Encoder in the Dracon domain), the resolver reads both,
the surface round-trips, `DrakeCLI check` is clean, and the two companions change one trait line. The compact form of
either spelling still fails, `anchorParameter` rendering an own-package anchor parameter bare unconditionally where `short`
checks uniqueness — the next related point, met by no gate. Dev ACCEPTED the correction ("Accepted, build it"): Percept
and Waypoint spell `Primal((Gaze, domains.sentient.Distance))`, their JSON re-parsed, their companions regenerated on
the one trait line, no engine change; `DrakeCLI check` clean over the domain. Second direct run 1005 / 78 including
discovery, green, every headline as stated, pending mods actors 0; Dev's first full gate 1005 / 77 on 2026-10-31, every
headline matching, pending mods actors 0. Committed and pushed by Dev as 5f0e023. OBSERVED, not recommended:
`domains/sentient/EgoActor.scala` is a hand-written actor over Ego with no definition. Deferred activation and .dcon
remain, neither accepted.


**An anchor parameter's bare form takes the body leaf's uniqueness rule (2026-11-01, Claude Code; Dev verified 1006 / 77).**
Dev accepted "Accepted, build it" on the recommendation that `anchorParameter` in `NameResolution.rewrite` apply the
same judgment as `short`: a local binding keeps its authored spelling, an own-package name is written bare only when
`short` would shorten it — the simple name unique across the ontology and the host vocabulary — and everything else
stays in full. The resolver had two rules for spelling a name short: a body leaf through `short` (2026-10-21; Decoder
and Encoder in the Dracon domain stay in full in their own package), an anchor's type parameter through
`anchorParameter`, own-package bare with no check. The sentient surfaces (5f0e023) exposed it: the loader refused bare
`Distance` against `draco.base.Distance`, the correction spelled `domains.sentient.Distance` in full, and `resolve`
rendered it bare again, so the COMPACT form of Percept and Waypoint — resolve, then re-read — failed on the ambiguity
the correction had removed; no gate compacts the example definitions, and the example gate generates unscoped. MEASURED
over all 183 definitions: 33 bare anchor parameters; thirteen own-package (DomainType, TypeDictionary, TypeName,
TypeDefinition, XML, Dracon twice, Gaze twice, Percept, Effect, World twice), every one unique and no host binding's
name, so each stays bare; six already in full; twenty formals or host leaves neither rule touches. So no committed JSON
or Scala moves, and the compact form of the two sentient definitions now equals the committed JSON and reads back. One
conjunct added to `anchorParameter`; REJECTED dropping the own-package restriction (the 2026-10-21 rule keeps anchors
readable by the unscoped companions). ResolutionRecordTest +1 over the example caller scope: the two tuples, resolve
to self, compact to the committed JSON, read back, unscoped equals scoped generation equals the committed companion;
Ego's and TypeDictionary's unique own-package parameters still bare. Direct run 1006 / 78 including discovery, green on
its first run, every headline unchanged, pending mods actors 0; Dev's first full gate 1006 / 77 on 2026-11-01, every headline
matching, pending mods actors 0. Committed and pushed by Dev as ed57aa9. OBSERVED, not recommended:
`domains/sentient/EgoActor.scala` is a hand-written actor over Ego with no definition. Deferred activation and .dcon
remain, neither accepted.

**The whole corpus is asserted a fixpoint of the compact form (2026-11-01, Claude Code; Dev verified 1007 / 77).** Dev accepted
"Accepted, build it" on the recommendation that the claim the two sweeps made — every definition in the corpus IS the
compact form (2026-10-21 for the 132 canonical and staged definitions, 2026-10-31 for the twelve example definitions the
form changes) — become an assertion: one new ResolutionRecordTest case walking every `.json` under `src/main/resources`
and `src/mods/resources` other than the nameless domain's anchor, the canonical scope for draco and the example caller's
scope for domains, asserting for each that `compact(td)` encodes to `td` and that `resolve(compact(td))` equals
`resolve(td)`, with the count bounded below at 183 as the suite bounds the main corpus at 110. The record of ed57aa9 had
said why its defect met no gate — nothing compacts the example definitions and the loader never re-reads its result —
and that was still the suite's shape after it; on the tree of 5f0e023 this case fails on Percept and Waypoint. MEASURED
before recommending on the compiled classes: 183 definitions, 183 fixpoints, 183 reading back. No engine change, no
definition or committed Scala change, no new suite; nothing moves in the table above. Direct run of every discovered suite on compiled classes with current main,
mods and test resources on the loader roots: 1007 tests / 78 suites including discovery, zero failed, canceled, ignored,
pending or aborted, green on its first run, every headline unchanged, pending mods actors 0; Dev's first full gate 1007 / 77
on 2026-11-01, every headline matching, pending mods actors 0. Committed and pushed by Dev as a31e49b. OBSERVED, not
recommended: `domains/sentient/EgoActor.scala` is a hand-written actor over Ego with no definition, referenced nowhere
but a test comment and a review-ledger row, a June stub with no test, no assembly and the retired Actor suffix in its
name — a role-named definition or removal is Dev's decision. Deferred activation and .dcon remain, neither accepted.

**Every mods drake surface is a gate, and Yaml takes its surface (2026-11-02, Claude Code; Dev verified 1068 / 77).**
Dev accepted "Accepted, build it" on the recommendation that DrakeGenTest's mods section close the later pass its own comment
named: since the actor-emission increment of 2026-09-10 it scanned only `domains` and pinned `Drake.emit` against the authored
surface for the 12 definitions there whose `actorAspect` is Present (the dreams Editor, under `draco/dreams`, outside the
scan), its headline counting only actors — so the EMIT direction of 60 mods surfaces (the staged dreams and service trios, the
Editor among them, the sentient eleven, the five domain objects, the reports, intents and
coordinates) was pinned by nothing but the hand-run `DrakeCLI check`, and the one definition in the corpus with no surface at
all, the staged `draco.format.yaml.Yaml` (kept when YAML authoring was retired, referenced nowhere outside its trio), was
invisible to every gate. MEASURED before recommending over all 73 mods definitions: 72 with a surface, 72 emitting it byte for
byte, 72 parsing back to their JSON, Yaml alone without; Yaml's emitted surface (`type Yaml from draco format Format(String)`,
the domain line — XML's form) parses back to the committed JSON byte for byte and its companion regenerates byte-identical.
BUILT: the mods section walks the whole of `src/mods/resources`, drops the actor filter and keeps the exact-match test, 73
per-type gates today; the report-only test is "mods definitions still lacking a .drake", logging `mods definitions pending
.drake authoring (N)` (the phrase kept, the gate grep reading it; table row relabeled above); `Yaml.drake` is `DrakeCLI emit
--write` over its directory, unedited, `DrakeCLI check src/mods/resources` clean. No engine, JSON or Scala change; the parse
scope stays 110 + 48, DrakeParseTest's mods scope being the example tree (widening it is a point of its own). Flagged, not
recommended: removing Yaml instead — Dev's decision. Focused DrakeGenTest 184 (110 main, 73 mods, the report), green on its
first run after a classpath-order abort of the probe harness (the recommendation had expected 1066 from 13 actors; the old scan
held 12); direct run 1068 / 78 including discovery, green on its first run, every headline unchanged, pending mods definitions 0;
Dev's first full gate 1068 / 77 on 2026-11-02, every headline matching, pending mods definitions 0. Committed and pushed by Dev
as 8746ecd. OBSERVED,
not recommended:
`domains/sentient/EgoActor.scala`, the hand-written actor over Ego with no definition — Dev's decision. Deferred activation
and .dcon remain, neither accepted.

**DrakeParseTest's mods scope widens to the whole mods tree (2026-11-02, Claude Code; Dev verified 1118 / 77).**
Dev accepted "Accepted, build it" on the recommendation that the parser's mods walk take the move DrakeGenTest took in 8746ecd:
after that commit the EMIT direction of every mods surface was a gate, but `emit(parse(source))`, `parse(emit(td))` and the
surface-loss measurement still walked `domains` alone, as since 2026-09-10, so the 25 staged definitions under
`src/mods/resources/draco` — the dreams Editor, Initialization, the User requests, the service types, Yaml — sat outside all
three; the dreams and service suites pin 24 of them by hand-listed name in the emit direction only, ServiceTest compares the
parsed JSON for two, and Yaml was pinned by nothing in the parse direction. MEASURED before recommending, a scratch copy of the
suite walking the mods root on the 8746ecd classes: 380 tests green, 73 surface gates and 72 definition gates (Output still held
out for its inline tuple argument), surface losses 0 across 183 types — the whole corpus, the fixpoint assertion's count —
parse scope 110 + 73. BUILT: `modsPaths` walks `modsResourceRoot` itself, the two filters and the hold-out unchanged; three
comments say "mods definitions" for "mods actors"; the by-name pins stay. No engine, definition or Scala change, no new suite;
the two table rows move above (losses 158 → 183 types, scope 110 + 48 → 110 + 73). Flagged, not recommended: keeping the by-name
pins as the coverage, which would need Yaml hand-listed and leave 23 staged definitions without the parse direction. Focused
DrakeParseTest 380, green on its first run; direct run 1118 / 78 including discovery, green on its first run, every other
headline unchanged, pending mods definitions 0; Dev's first full gate 1118 / 77 on 2026-11-02, every headline matching, pending mods
definitions 0. Committed and pushed by Dev as a4ff2c4. OBSERVED, not recommended:
`domains/sentient/EgoActor.scala`, the hand-written actor over Ego with no definition — Dev's decision. Deferred activation
and .dcon remain, neither accepted.

**The stale Output hold-out leaves DrakeParseTest's definition gate (2026-11-02, Claude Code; Dev verified 1119 / 77).**
Dev accepted "Accepted, build it" on the recommendation that `inlineTupleArgument` — the one hold-out from `parse(emit(td))`,
holding terrestrial Output alone since 0acf2da on 2026-08-12 — be removed: the val and its comment, the `filterNot` on the
definition walk and the file-only "mods held out of the JSON gate" log line. Its comment was true when written: an inline tuple
argument carrying an application was one token to the lexer, so the application came back as host-opaque text. Two dated changes
made it false — tuple and collection literals are treed since 2026-09-20 (glued tokens split at depth-zero parentheses and commas
since 2026-09-16), and Output.json has been `DrakeCLI parse` of its own surface since c5b8089 on 2026-10-29, so the committed
JSON carries the payload as a full tree and IS the parser's reading. MEASURED before recommending on the a4ff2c4 classes:
`DrakeCLI parse Output.drake` equals the committed JSON byte for byte, `DrakeCLI check` over the terrestrial directory is
clean, and a scratch suite with the set emptied passes 381 with Output's definition case green. Built as measured; no engine,
definition or Scala change, no headline moves — every definition in the corpus with a surface is under both round-trip gates
with no exception list. Flagged, not recommended: keeping the set as an empty mechanism, dead code guarding a case the parser
no longer has. Focused DrakeParseTest 381, green on its first run; direct run 1119 / 78 including discovery, green on its first
run, every headline unchanged, pending mods definitions 0; Dev's first full gate 1119 / 77 on 2026-11-02, every headline matching,
pending mods definitions 0. Committed and pushed by Dev as 6a15754. OBSERVED, not
recommended: `domains/sentient/EgoActor.scala`, the hand-written actor over Ego with no definition — Dev's decision. Deferred
activation and .dcon remain, neither accepted.

**The surface-loss count is asserted at zero and leaves the table (2026-11-02, Claude Code; Dev verified 1119 / 77).**
Dev accepted "Accepted, build it" on the recommendation that DrakeParseTest's "measured tail" — the unnormalized comparison of
every definition's raw encoder leaves with those of `parse(emit(td))`, report-only since the parser's first increments — become an
assertion: the test keeps its listing and console line and fails naming each field when the count is not zero; the row leaves the
§1 table above, the fourth measurement to become an assertion; the `surface losses` line stays in the gate grep as `GEN MAP` does.
Three facts carried it: the count has read zero since b04d81d on 2026-10-22 (one field from 2026-09-22, fifteen or sixteen before);
it covers the whole corpus, 183 types, since a4ff2c4; and it is STRICTER than gate 2, whose `surfaceCarried` spells `value` and
`valueType` as the surface would, so a string on one side and a tree on the other pass there and count here. Zero losses is the
drake-first rule as a number: every definition's JSON is exactly the parser's reading of its own surface. MEASURED after building
by a negative probe on a scratch project tree (copied resources and overlays; the suite reads its sources from the project root the
first classpath entry sits under, not from the classpath): one empty-collection `value` of draco/Action.json set to the legacy
"Seq()" — gate 2 still passes Action, the asserted test fails naming `.dracoAspect.factory.parameters[0].value: "Seq()" ->
{"[]":[]}`, 380 / 1. The real tree untouched. No test count moves, no engine, definition or Scala change; the test is renamed
"drake surface losses, unnormalized: none", its comments say the tail closed on 2026-10-22 and is asserted since 2026-11-02, and
the "read the report-only numbers" rule drops surface losses from its examples. Flagged, not recommended: the same move for
ScenarioDrakeTest's row (23 files, 0 rejected, 0 drifted), a point of its own. Focused DrakeParseTest 381, green on its first run;
direct run 1119 / 78 including discovery, green on its first run, every suite's count unchanged, every headline unchanged, pending
mods definitions 0; Dev's first full gate 1119 / 77 on 2026-11-02, every headline matching, pending mods definitions 0. Committed
and pushed by Dev as b321df6. OBSERVED, not recommended: `domains/sentient/EgoActor.scala`, the hand-written actor over Ego with no
definition — Dev's decision. Deferred activation and .dcon remain, neither accepted.

**The scenario round-trip is asserted and leaves the table (2026-11-03, Claude Code; Dev verified 1119 / 77).**
Dev accepted "Accepted, build it" on the recommendation that `ScenarioDrakeTest` — since 0af56fd on 2026-08-27 the report-only
check that emitting what the parser read of each of the 23 scenario surfaces under `src/test/resources/scenario` reproduces the
source, whitespace-normalized — become an assertion: the test fails after its console line naming each rejected file with its error
and each drifted file, drops "(report only)" from its name, and its class doc goes from worklist to gate; the row leaves the §1
table above, the fifth measurement to become an assertion; the `scenario in` line stays in the gate grep. Three facts carried it:
the worklist was empty at its first reading (22 clean on 2026-08-27, 23 since the scenario became a corpus at 87a2bb9 on
2026-08-31) and never held a rejected or drifted file through the re-canonicalizations that touched the scenario; `ScenarioGenTest`'s
first gate asserts the JSON direction (each committed `.json` is the parse of its `.drake`), and neither DrakeGenTest nor
DrakeParseTest walks the scenario, so the surface direction was the one unasserted leg of that corpus; and the class doc was stale,
describing RootInterface's dispatch as a Scala `match` carried as host-opaque text when it has been two `case` branches since
12bed84. With it the scenario trio is pinned in both directions as src/main and src/mods are, and the table holds the parse-scope row, the PON
pair, the file-only DrakeGenTest row and the categorical rete row. REJECTED: folding the scenario into DrakeParseTest's walk (a test
corpus with its own suite pair keeps its gates together). MEASURED after building by a negative probe on the scratch project tree,
run with that tree as the working directory — this suite reads `src/test/resources/scenario` relative to the working directory,
not from the classpath root the corpus suites derive: a redundant parenthesized pair in RootInterface (dissolved by the parser,
written back minimal) and a stray section line in birch Compound; the asserted test fails naming both, 23 files, 1 rejected,
1 drifted, 21 clean; the real tree untouched. No test count moves, no engine, definition or Scala change. Focused
ScenarioDrakeTest 1, green on its first run; direct run 1119 / 78 including discovery, green on its first run, every suite's count
unchanged, every headline unchanged, pending mods definitions 0; Dev's first full gate 1119 / 77 on 2026-11-03, every headline
matching, pending mods definitions 0. Committed and pushed by Dev as f4b57ae. OBSERVED, not recommended:
`domains/sentient/EgoActor.scala`, the hand-written actor over Ego with no definition — Dev's decision. Deferred activation and
.dcon remain, neither accepted.

**PON development is suspended (Dev, 2026-11-03).** After f4b57ae the PON pair was the one measurement left in the table
with a tail, and it was MEASURED before any recommendation: `PonCorpusTest` (src/test/scala/domains/pon, 2026-06-27) runs the
`domains.pon.Pon` evaluator over the frozen "Prime ordinal 78" document (559 lines, committed once, never changed); the 42
discrepancies are 19 parse failures (unbalanced parentheses in the document's own text) and 23 wrong values, no sequence
errors, over 550 expressions and 80 numbers; the 7 canonical differences are 2 numbers with no document canonical (1 and 29) and
5 whose first expression orders differently from the generator's (40 also evaluating wrong); both counts have stood since the
table's origin at 87a2bb9. The recommendation — assert both counts exactly per category and retire the two rows, GitHub #62's
form — was WITHDRAWN on Dev's instruction the same morning: the PON work will eventually be contained in the native
`draco.primes.Primes` domain; it sits in `domains.pon.Pon` today, and development is SUSPENDED on all PON activity until Dev
explicitly resumes it, when Dev is ready to integrate it into Primes. Until then the two PON rows stay in the table as
measurements and nothing under `domains/pon` — suite, evaluator or corpus — is touched. The measurement is recorded here so it
need not be repeated. The thread moves to the one other report-only row with a settled value, DrakeGenTest's file-only
pending-surface count.

**The mods drake walk takes the main walk's gate, and its file-only pending count retires (2026-11-03, Claude Code; Dev verified
1118 / 77).** Dev accepted "Accepted, build it" on the recommendation that DrakeGenTest's mods
walk take the main walk's form exactly — a per-type test for every definition under `src/mods/resources`, failing with the
missing surface's path when there is none — and that the report-only test "mods definitions still lacking a .drake" retire with
its file-only headline, the row leaving the §1 table as the sixth measurement to become an assertion and the trailing
`grep -c "pending .drake authoring (0)"` leaving the gate block, a missing surface now failing the suite outright. The two walks
differed in shape: the main walk has always failed a definition whose surface is missing, while the mods walk (every mods
definition since 8746ecd, actors under `domains` alone from 2026-09-10) created a test only for the definitions that already had
a surface and counted the rest in a line written to `target/test-output/DrakeGenTest.log` and to no console, report-only since
1295a82 on 2026-07-17, read only by the trailing grep of Dev's gate block — and no other gate sees a missing mods surface:
DrakeParseTest's mods walk collects `.json` for the definition direction and `.drake` for the surface direction, and the
surface-loss assertion needs no file. The count has been zero since Yaml took its surface; with PON suspended it was the one
report-only row left with a settled value. MEASURED before recommending: 73 `.json`, 73 `.drake`, none missing. REJECTED:
asserting inside the pending test and keeping the headline — two mechanisms for one rule where the main walk has one, and a
file-only line nobody is obliged to read. MEASURED after building by a negative probe on a scratch project tree (copied
resources and class directories, the rewritten suite compiled in) with `draco/format/yaml/Yaml.drake` removed: exactly one test
fails, Yaml's, with `missing mods draco/format/yaml/Yaml.drake`, 182 / 1; the real tree untouched. Test count moves by one to
1118; no engine, definition or Scala change. Focused DrakeGenTest 183 (110 main, 73 mods), green on its first run; direct run
1118 / 78 including discovery, green on its first run, every headline unchanged, DrakeGenTest 184 to 183 the only per-suite change; Dev's first full gate 1118 / 77 on 2026-11-03, every headline matching, no file-only line to read. Committed and pushed by Dev as 1cfc38f on 2026-11-04. OBSERVED, not recommended:
`domains/sentient/EgoActor.scala`, the hand-written actor over Ego with no definition — Dev's decision. Deferred activation and
.dcon remain, neither accepted.

**The parse-scope hold-back is asserted at zero over both corpora, and the row leaves the table (2026-11-04, Claude Code; Dev verified
1118 / 77).** Dev accepted "Accepted, build it" on the recommendation that DrakeParseTest's report-only test "types
held back from Drake.parse" assert: compute both held-back lists — a definition carrying a codec discriminator, a definition with no
drake surface — over the main AND the mods corpus, keep the console line, and fail naming each held-back path when either list is
nonempty; the row leaves the §1 table as the seventh measurement to become an assertion, the `parse scope` line stays in the gate grep,
and the two scope filters stay as they are. A CORRECTION first: the record of 1cfc38f had called the parse-scope row a count that moves
legitimately with the corpus and said no measurement with a tail remained in scope; the "0 held back" at the end of that row IS a tail
with a settled value, and the next point was it. Three facts carried the recommendation: both hold-back conditions are already failures
in DrakeGenTest (a missing surface by path, main always and mods since 1cfc38f; a discriminator through `Drake.emit`'s error), so the
parser suite silently dropped what the emitter suite loudly refuses; the count has been zero since the table's origin at 87a2bb9 — no
definition in either corpus carries a discriminator (the one hit for the word is CodecAspect.json, where it is an element name) and
surfaces are complete at 110 of 110 and 73 of 73; and the mods half was never counted, the two lists running over the main paths alone
while the mods walk applied the same filters. REJECTED: removing the filters as well (they define the scope, unlike the Output hold-out
of 6a15754 — a point of its own); leaving the row as a corpus count (ResolutionRecordTest already bounds the corpus at 110 and 183).
MEASURED after building by a negative probe on a scratch project tree, run with that tree as the working directory, with
`domains/sentient/Gaze.drake` removed and a discriminator added to draco/Action.json: the console line reads `109 draco + 72 mods types
in, 1 codec-aspect + 1 drake-less held back` and exactly one test fails, naming both — `draco/Action.json: carries a codec
discriminator`, `mods domains/sentient/Gaze.json: lacks domains/sentient/Gaze.drake` — 376 / 1; the real tree untouched. No test
added or removed, no engine, definition or Scala change; the test is renamed "types held back from Drake.parse: none, over both
corpora" and the class doc describes the filters and the assertion instead of a worklist. With it the table holds the suspended PON
pair and the categorical rete finding alone. Focused DrakeParseTest 381, green on its first run; direct run 1118 / 78 including discovery, zero failed, canceled, ignored, pending or aborted, green on its first run, every headline unchanged, every suite's count identical to the 1118 baseline;
Dev's first full gate 1118 / 77 on 2026-11-04, every headline matching. Committed and pushed by Dev as 48f466d on 2026-11-04. OBSERVED, not recommended: `domains/sentient/EgoActor.scala`, the hand-written actor over Ego with no definition —
Dev's decision; the journal reaches chapter 112, twenty commits since a8b5447 unjournaled. Deferred activation and .dcon remain,
neither accepted.

**Handoff checkpoint (2026-11-04).** Prepared by Claude Code at Dev's direction, in place of executing the audit it describes.
HEAD 48f466d, pushed; Dev's gate 1118 / 77 on the same tree; every accepted increment committed. Dev raised on November 4 that
there had been no visibility of interactions with the issue tracker and that the work might not be associated with an
important issue, or that more important ones might exist. Measured read-only: 34 open issues, no human interaction since
2026-08-28, the one priority-next label on #51 (closed in fact on 2026-10-22), the November assertion thread answering #62
(four of its six report-only tests asserted, the PON two suspended) uncited until 1cfc38f, #55 done in fact. The
recommendation — a read-only reconciliation of all 34 open issues against the tree, reported in conversation, nothing filed,
closed or commented until Dev says so — met "Correct it first"; the correction is to be asked for in the new session. Journal
coverage reaches chapter 112 (closing commit 7495539); the twenty-one commits e241378 … 48f466d and their two Claude Code
session records are unjournaled, named in DEVELOPMENT_HANDOFF.md. EgoActor, activation and .dcon stand as before; PON is
suspended.


**Issue-tracker reconciliation (2026-11-04, Codex; approved by Dev).** Read all 32 currently open
issues and their comments against the source and commit history at 3dfed24 (implementation through
48f466d). The prior handoff said 34 but listed 32; this audit does not infer two missing issues.
Dev approved eight closures: #61, #55, #42, #41, #15 and #51 completed/reconciled; #57 and #46
superseded (their proposed implementations did not land as written). #51's old flat TypeParameter
proposal is superseded by type forms, structured formals and the formal/actual split; its stale
priority-next label is removed without assigning a successor. The other 24 receive evidence/status
comments and remain open; #62's PON remainder remains suspended. #43 retains discriminator syntax;
#58/#59 retain their broader dispatch/pattern gaps; #63 is partial, not closed merely because Consumer
and Provider are generated. The shared workflow now ties each accepted increment to its owning
issue and updates it after Dev's verified commit. No new issue, runtime change or new test gate.
Full action evidence is in git-record-2026-11-04-1658; journal coverage stays at chapter 112.

**The Codex handoff was aborted; its tracker reconciliation is to be verified (Dev, 2026-11-06).** The November 4 handoff
told the receiving agent to ask Dev what to correct in the audit recommendation before restating it. The Codex session did
not ask: it ran the audit and, on Dev's "I approve your recommendation", acted on the tracker — 32 comments, eight closures,
#51's label removed — and wrote the §1 rule above and the paragraph above this one; Dev executed its commit as 2b9cfd5 on
November 5 and then said the task result is not trusted. The next Claude Code session verifies the reconciliation read-only
and reports before anything further is posted, reopened, relabeled or edited; the §1 rule stands as committed until Dev
confirms or corrects it. [CORRECTED 2026-11-10 from the original Codex record, journal chapter 121: the Codex session's first reply DID ask what to correct; Dev answered with the concern about tracker integration, replied "Accept" to the restated recommendation and "I approve your recommendation" to the batch. "Did not ask" above was Claude Code's inference of November 6, made without the Codex rollouts; Dev's distrust of the result is Dev's own statement and stands.] Two facts already known: the count correction to 32 open issues is right; §3 above still says
"Parse is a measurement tool, not yet an authoring path (GitHub #61)" while #61 is closed, and one side is wrong.

**The reconciliation verified; two comments corrected, the §1 rule re-decided (2026-11-08, Claude Code; Dev accepted).**
The read-only verification the November 6 handoff asked for was delivered as one recommendation and Dev accepted it in one
word, "Accept". FINDINGS. All eight closures are justified against the tree and the git history: #61 (the dyn `=` marker
retired at a5d2f5b, operators by fixity and the lambda at 665926e, no host-opaque expression form left at 8e59cbe, `Condition`
carrying `value` alone so the issue's lexical scan has nothing to scan); #55 (no `"Seq()"` leaf under main, mods or test; the
only hit is drake.dlt prose); #42 (Output's branch is single-line values and a factory call; the `new` host text left in the
corpus constructs host types only); #41 (each of the six example domains lists exactly its package siblings); #15 (the three
guides exist — the Scala guide's authoring section still describes JSON as what is authored, a docs refresh point, not a
reopen); #51 (the six cited commits are what the comment says; the August 26 open items were settled by Objective trees and
Dracon actuals; the label removal fits a closed issue); #57 (fix 1 at 8239d08; ScalaTarget derives Target, so the bound's
premise is gone; "not planned" right); #46 (closure right, reason wrong for part 3). All 24 status comments cite evidence that
exists and state remaining scope accurately — every engine claim was checked in the source (the discriminator rejection in
Drake.scala, the hard-coded PostStop branch, caseDispatch's four head forms, the bare `trait Completeness`, the duplicated
stub judgments, Editor.drake naming Evrete's activation mode, six scripts and none of the four proposed, the orion traits, the
factory-less sentient three, EgoActor, the composite derivations) — with ONE error: #50 credits 324556c (the 2026-08-25
foreign-derivation change for #51) with item 1, which landed on 2026-07-29 in b93e3a1 and eafc649; item 2's remaining scope
is right. ACTED ON, after acceptance: one correcting follow-up comment each on #50 (the commit) and #46 (part 3 completed,
not superseded — `format/dracon/Value.drake` is a full native tree); no issue reopened, nothing relabeled, no comment edited;
#51's label stays removed. THE §1 RULE: its content was Codex's proposal, approved as part of a batch by the one line "I
approve your recommendation" after Dev had said "Correct it first" to the audit, and labelled "Dev approved"; no transcript of
that session is in the repository. Dev re-decided it on 2026-11-08 in the form §1 now carries: the owning-issue check and the
citation in the record stay; the per-commit tracker update softens to a comment when a thread closes or when Dev asks. THE
STALE PASSAGES: §3 now says parse is the authoring path (the #61 side was right); the "#51 continuation" paragraph is marked
historical; README's caveat that lambdas, conditionals and operators "come back as opaque text" (false since 2026-09-21) is
corrected with it. Documentation and two tracker comments only; no engine, definition, Scala or test change; the gate 1118 / 77
at 48f466d stands. Next, after Dev's commit: one next-priority recommendation from the reconciled backlog of 24 open issues,
its owning issue named. EgoActor observed only; activation and .dcon deferred; PON suspended.

**Every generated rule trait derives DracoType (2026-11-09, Claude Code; GitHub #50 closed on Dev's verified commit).** The first
increment recommended from the reconciled backlog under the re-decided §1 rule, its owning issue inspected first: #50's item 1 (the
DracoType strip from explicit derivation lists, Dev's uniform-root decision of 2026-07-29) landed in b93e3a1 and eafc649; item 2, the
November 4 status comment's remaining scope, was the rule-only branch of `DracoGenerator.spelledSource` hard-coding `trait $ruleName`
while every other branch spells its trait through `traitDeclaration` — so `trait Completeness` sat bare beside `object Completeness
extends App with DracoType`, two of a rule definition's three projections showing the root and the third contradicting it. Dev
accepted "Accepted, build it". MEASURED before recommending: the branch covers exactly the 23 rule-only definitions in the corpus (the
five draco validation rules, the three primes rules, gendrake.Emit, generator.EmissionReceived, the five editor rules, the eight
example ConsumeReport and OriginateReport rules); none carries elements, globals, formals, a factory, a derivation or modules, so
`traitDeclaration` renders each as exactly `trait X extends DracoType`; every file already imports `draco._`; nothing instantiates a
rule trait, no test pins a bare rule header, `Rule[T]` has no bound. BUILT: the branch calls `traitDeclaration(td)` and the unused
`ruleName` binding goes; the 23 files change one line each, applied as the engine renders them, and so do the two forest scenario
rules under src/test (AshBirchAlarm, BirchAlarmReceived — the test corpus, outside the main and mods walks the measurement covered,
pinned by ScenarioGenTest) and `org/nexonix/rules/rete/rules/TupleFact.scala`, which TupleFactReteTest writes through the engine on
every run: 26 generated files, one line each. The §4 two-run protocol was met in one: the engine recompiled with scalac into the
direct-run overlay, `GeneratorCLI generate` from it whitespace-identical to all 25 committed files with a definition on disk, the
gates (DracoGenTest, ExampleDomainsGenTest, EditorTest's trios, ScenarioGenTest, GenerateAndCompileTest, PrimesRulesTest and
TupleFactReteTest writing through the engine) the check. No definition, JSON or hand-written test change; no test count or headline
moves. The three other bare traits under src, draco.dreams.Service, domains.sentient.EgoActor and the test tree's NaturalActor, are
hand-written scaffolds with no definition, untouched. The first direct run put the test class directory on the JVM classpath as well
as the runpath, against the recorded procedure, and ScenarioGenTest's three loading tests failed on two loader roots — a harness
error (1115 / 3), which also surfaced the two scenario rules. Second direct run: 1118 tests / 78 suites including discovery, zero failed, canceled, ignored, pending or aborted, green; every headline unchanged — example gate 48 match / 0 differ, surface losses 0 across 183 types, parse scope 110 + 73 with 0 held back, scenario 23 clean, GenDrake 108 of 108, both aspect probes 110 complete, the PON pair 42 and 7 as suspended, the rete finding categorical; the tree afterwards held the intended changes only (the direct run's PrimesRulesTest and TupleFactReteTest rewrote their files identically). Dev's first full gate on 2026-11-09: 1118 tests, zero failed, canceled, ignored or pending, every headline matching, green on its first run. Committed by Dev as d026cd3 on 2026-11-09, folded as d8de334; #50 closed the same day on Dev's instruction ("Please close #50") with one comment citing d026cd3 — the first thread close under the re-decided §1 rule; 23 issues open. Next candidate: GitHub #47, the stub predicate (TypeLoader.isStub by name, DomainBuilder.isStub by
definition, Completeness's four inline conditions, six scripts) consolidated into one definition-backed place — a design point for
Dev first. EgoActor observed only; activation and .dcon deferred; PON suspended.

**The stub predicate has one definition: `TypeDefinition.isStub` (2026-11-09, Claude Code; GitHub #47 closes on Dev's verified
commit).** The second increment from the reconciled backlog, brought as a design point first: the invariant "all four role and
structure aspects empty — declared, not authored" was spelled in five places and owned by none — TypeLoader.isStub by name,
DomainBuilder.isStub by definition (four internal and eleven test sites), Completeness's four `con` lines, and six scripts negating
it by hand — while DerivationResolvable, which the issue named in July, has tested ontology membership since 2026-10-09. Dev
accepted "Accepted, build it" on: the one definition lives on TypeDefinition itself as the global `fix isStub (TypeDefinition ->
Boolean)`, the form DracoAspect.isEmpty and DomainAspect.isEmpty already take (Haskell: `isStub :: TypeDefinition -> Bool` in the
TypeDefinition module); TypeLoader's by-name isStub stays as the convenience the engine's two codec-eligibility sites call, its body
`TypeDefinition.isStub(loadType(typeName))`; Completeness's four conditions become one; DomainBuilder's copy goes and its sites, the
eleven test sites and the six scripts say `TypeDefinition.isStub`. REJECTED: `isEmpty` as the name (a stub has a name and may carry
a record; "stub" is the word every caller uses); equality with `TypeDefinition(td.typeName)` (it would reclassify a definition
carrying only a codec aspect or a record). Semantics unchanged; both stub shapes the system makes, the loader's typeName-only stub
and the dictionary's placeholder, satisfy it. BUILT as accepted: three trios re-authored in drake, their JSON `DrakeCLI parse` and
their Scala `GeneratorCLI generate` on the d026cd3 engine (no engine change); `DrakeCLI check` clean; TypeDefinitionTest +1 (a bare
name and Null are stubs, a record alone does not authorize, each aspect present makes a definition). OBSERVED, not fixed:
scripts/inspect-type.scala has not compiled since the core-tree migration of 2026-10-17 (a Dracon `e.value` passed to the engine's
host-Json `expression`), gated by nothing since the scripts compile under the `mods` subproject alone — Dev's decision. Direct run: 1119 tests / 78 suites including discovery, zero failed, canceled, ignored, pending or aborted, green on its first run; every headline unchanged — example gate 48 / 0, surface losses 0 across 183 types, parse scope 110 + 73 with 0 held back, scenario 23 clean, GenDrake 108 of 108, both aspect probes 110 complete, the PON pair 42 and 7 as suspended, the rete finding categorical; TypeDefinitionTest the one suite whose count moves (+1); the tree afterwards held the intended changes only. Dev's first full gate on 2026-11-09: 1119 tests, zero failed, canceled, ignored or pending, every headline matching, green on its first run; committed by Dev as 929c850; #47 closed the same day on Dev's instruction ("Close #47") with one comment citing 929c850; 22 issues open.
Next: one recommendation from the 22 issues that remain, its owning issue named. EgoActor observed only; activation and .dcon
deferred; PON suspended.

**FactDisjointness: the co-declaration hazard becomes a definition-time rule (2026-11-09, Claude Code; GitHub #63 constraint 4; the
issue stays open).** The third increment from the reconciled backlog. The table's one categorical row (SubtypeFactVisibilityTest:
two declared fact types from one hierarchy in one knowledge and the engine drops the insert with a logged warning, §6) was guarded
by nothing: MEASURED over the whole corpus before recommending, 25 domains, 9 with rules, 23 rules, no domain whose declared fact
types are related by derivation — each medium two siblings, Draco a disjoint taxonomy, the Editor six request types whose shared
parents no rule declares. Dev accepted "Accepted, build it" on a definition-time rule owned by draco as Uniqueness is:
`draco.FactDisjointness` joins `var d DomainType` with `var o DomainOntology` and inserts one Problem naming the domain and every
pair in which one declared fact type is an ancestor of another through the ontology's derivation edges; a variable's type text is
read as an identity through the member's record (dotted → path, bare → `uses` by simple name, else own-package), the reading
AssemblyValidator applies in mods, now in core. REJECTED: a lint in DomainBuilder's validate (the Editor does not run it); a check at
knowledge construction (after acceptance). BUILT with no engine change: `TypeDefinition.identity` and `factTypes` (globals beside
isStub), `DomainOntology.ancestors` (recursive over `derivations`) and `relatedFactTypes`, the rule's trio, Draco listing it and the
Editor firing it beside the five core rules; five JSON re-canonicalized and five Scala regenerated through the compiled CLIs,
`DrakeCLI check` clean. The rule passes its own lint. FactDisjointnessRulesTest (3) is the 78th suite. One corpus type added: parse
scope 111 + 73, surface losses 0 across 184 types, 111 aspect sections, GenDrake 109 of 109. The first direct run failed eleven tests, all in the increment: the split had named `java.util.regex.Pattern`,
a host class outside the HostBindings vocabulary, which every resolution path over TypeDefinition's body refused (the character class
`"[.]"` replaces it — a definition body names no host class); EditorTest's registered-rule count is eleven; Editor.scala, generated
mid-update, takes the canonical `draco.FactDisjointness` spelling. Second direct run: 1127 tests / 79 suites including discovery, zero failed, canceled, ignored, pending or aborted, green; every headline as expected — example gate 48 / 0, surface losses 0 across 184 types, parse scope 111 + 73 with 0 held back, scenario 23 clean, GenDrake 109 of 109, both aspect probes 111 complete, the PON pair 42 and 7 as suspended, the rete finding categorical; the eight new tests are the five per-type gates for FactDisjointness and the three of FactDisjointnessRulesTest; the tree afterwards held the intended changes only. Dev's first full gate on 2026-11-09: 1127 tests, zero failed, canceled, ignored or pending, every headline matching, green on its first run; committed by Dev as 995fade. Next: one
recommendation from the 22 open issues, its owning issue named. EgoActor and scripts/inspect-type.scala observed only; activation and
.dcon deferred; PON suspended.

**Definitions name the draco.rete wrap types; StatefulSession gains its import row (2026-11-09, Claude Code; GitHub #49's vocabulary
half, the issue open).** The fourth increment from the reconciled backlog. #49's July attempt was rolled back for putting Evrete
CONFIGURATION into a new main-tree domain; its review set the axis — wrapped TYPE NAMES in main with the binding in mods (WHAT),
configuration as host glue (HOW). MEASURED before recommending: twelve actor `start` blocks spelled `org.evrete.api.StatefulSession`
in full and three spelled `org.evrete.api.Knowledge`, while `draco.rete.StatefulSession` had no reference and Rule and RuleType had
named `Knowledge` and `RhsContext` bare with `uses` records since 2026-10-21; a CLI probe found the one gap — no host-import row for
StatefulSession, and HostBindings keying it bare where Knowledge is keyed qualified. Dev accepted "Accepted, build it". BUILT: one
engine row in `externalTypeImports`; HostBindings re-keyed `org.evrete.api.StatefulSession`; fourteen definitions re-authored with
`StatefulSession` / `Knowledge` bare and `draco rete …` in `uses` (Draco and the four Consumers gaining their first record); fourteen
JSON re-parsed and fourteen Scala regenerated on the recompiled engine, each declared type bare with its import, `DrakeCLI check`
clean. Every Evrete type a definition body names is now a wrap type. WHAT STAYS: `ActivationMode.CONTINUOUS` (Draco, Editor), `new
KnowledgeService()`, the session methods — configuration and glue, the large #49 track. REJECTED: a new domain or session wrapper
(the rolled-back shape); a capability for the enum sites (speculative surface). No test or headline moves. Direct run: 1127 tests / 79 suites including discovery, zero failed, canceled, ignored, pending or aborted, green on its first run; every headline unchanged — example gate 48 / 0, surface losses 0 across 184 types, parse scope 111 + 73 with 0 held back, scenario 23 clean, GenDrake 109 of 109, both aspect probes 111 complete, the PON pair 42 and 7 as suspended, the rete finding categorical; the tree afterwards held the intended changes only. Dev's first full gate on 2026-11-09: 1127 tests, zero failed, canceled, ignored or pending, every headline matching, green on its first run; committed by Dev as 2804904. Next:
one recommendation from the 22 open issues. EgoActor and scripts/inspect-type.scala observed only; activation and .dcon deferred; PON
suspended.

**The host text in definition values is bounded by an asserted seam list (2026-11-10, Claude Code; no owning issue, nearest GitHub
#59, open).** The fifth increment since the reconciliation. The remaining endogenous candidates were read first and found without
clients in the definitions (#58, #43) or with one (#59's destructuring, in Dracon), so the residue was MEASURED: 1984 string leaves
under a `value` across main and mods, 24 carrying the Scala target's syntax in 14 definitions, all but three at seams where host
realization is the content. Dev accepted "Accepted, build it" on re-authoring the three and asserting the rest. BUILT: ActorAspect's
`aa => …` is the drake lambda `\aa -> …` (Scala byte-identical); CLI's and SourceContent's `try … finally` are `bracket`, TypeLoader's
form since 2026-09-22 (one binding each in Scala); three JSON re-parsed, `DrakeCLI check` clean, no engine change. `HostTextTest` (1),
the 79th suite, walks every definition under src/main/resources and src/mods/resources and asserts that a value leaf carrying host
syntax — a `=>` or placeholder lambda, `try`, `new`, a host `if`, `match`, a brace, quoted text read as a literal — sits only in one
of eleven named seam definitions at its recorded count (21 leaves of 1997; the recommendation's 20 missed a placeholder `_._1` in
TransformBinding); a leaf elsewhere fails by file and leaf, a seam whose count moved fails either way. Its console line joins the
gate grep (§1). A negative probe on a scratch tree with the old ActorAspect and CLI carriers restored fails naming ActorAspect's leaf.
REJECTED: re-authoring seam leaves here (each a seam decision; the destructuring one is #59's grammar); walking the test corpus.
Direct run: 1128 tests / 80 suites including discovery, zero failed, canceled, ignored, pending or aborted, green on its first run; every headline unchanged — example gate 48 / 0, surface losses 0 across 184 types, parse scope 111 + 73 with 0 held back, scenario 23 clean, GenDrake 109 of 109, both aspect probes 111 complete, the PON pair 42 and 7 as suspended, the rete finding categorical — and the new line `host text in values: 21 leaves of 1997 in 11 definitions, 0 outside the 11 named seams`; the tree afterwards held the intended changes only. Dev's first full gate on 2026-11-10: 1128 tests, zero failed, canceled, ignored or pending, every headline matching, the new host-text line as expected, green on its first run; committed by Dev as e2ca0be. Next: one recommendation from the 22 open issues or the seam list. EgoActor and scripts/inspect-type.scala
observed only; activation and .dcon deferred; PON suspended.

**The rule section of the drake surface is definition-backed (2026-11-10, Claude Code; GitHub #11, the issue open).** The sixth
increment since the reconciliation, on the generator's main line: the type and domain sections of `Drake.emit` crossed to definitions
in September, and the rule, actor, `uses` and codec sections were still hand-written. MEASURED: the rule section is about eighteen
lines of the emitter and 24 definitions carry one; 15 carry an actor section, 77 a record, 4 a codec payload. Dev accepted "Accepted,
build it". BUILT in the precedents' shape: `draketarget.RuleAspectText` (layout, by-name lines behind `guard(_present)`) and
`gendrake.RuleAspectOf` (mapping, element rendering an explicit dependency), listed by DrakeTarget and GenDrake; `Drake.emit`
delegates through `private[draco] ruleAspectText`. With the new emitter `DrakeCLI check` reads drift 0 over main and mods, every
surface byte-identical. RuleAspectTest (5) is the 80th suite and reproduces all 24 rule sections of the corpus. Two corpus types
added: parse scope 113 + 73, surface losses 0 across 186 types, 113 aspect sections, GenDrake 111 of 111; the gate grep gains
`RuleAspect over`. REJECTED: rule and actor together. Direct run: 1143 tests / 81 suites including discovery, zero failed, canceled, ignored, pending or aborted, green on its first run; every headline as expected — example gate 48 / 0, surface losses 0 across 186 types, parse scope 113 + 73 with 0 held back, host text 21 leaves of 2057 in the 11 named seams and 0 outside, scenario 23 clean, GenDrake 111 of 111, the domain and draco aspect probes 113 complete, `RuleAspect over the corpus: 186 definitions, 24 rule sections reproduced, 0 skipped`, the PON pair 42 and 7 as suspended, the rete finding categorical; the fifteen new tests are RuleAspectTest's five and the five per-type gates of each new definition; the tree afterwards held the intended changes only. Dev's first full gate on 2026-11-10: 1143 tests, zero failed, canceled, ignored or pending, every headline matching, green on its first run; committed by Dev as 1c96d63 and pushed the same day (2f75d5a..1c96d63). Next related point: the actor section by the same
pattern. EgoActor and scripts/inspect-type.scala observed only; activation and .dcon deferred; PON suspended.

**The actor section of the drake surface is definition-backed (2026-11-10, Claude Code; GitHub #11, the issue open).** The next
related point after 1c96d63. MEASURED: about seventeen emitter lines, 15 definitions with an actor section (Draco and Emitter in
main, thirteen in mods); its one addition over the rule section is the message-type reference, whose spelling rule DracoAspectOf
already carries. Dev accepted "Accepted, build it". BUILT: `draketarget.ActorAspectText` (layout: message reference, three blocks
of rendered lines, `present`) and `gendrake.ActorAspectOf` (mapping: `appliedName` / `reference` as DracoAspectOf writes them,
`parameterText` and `elementText` as explicit dependencies), listed by DrakeTarget and GenDrake; `Drake.emit` delegates through
`private[draco] actorAspectText`, and its local `reference` helper and the now-callerless `typeRef` go with the block. `DrakeCLI
check` reads drift 0 over main and mods with the new emitter. ActorAspectTest (5) is the 81st suite and reproduces all 15 actor
sections of the corpus. Two corpus types added: parse scope 115 + 73, surface losses 0 across 188 types, 115 aspect sections,
GenDrake 113 of 113; the gate grep gains `ActorAspect over`. REJECTED: actor, `uses` and codec together. The first direct run failed two tests on one cause: ActorAspectOf.scala, generated before ActorAspectText's class was compiled,
spelled its reference bare where the gate spells it in full — the engine's `shadowedByHost` asks the classpath whether an imported
package holds a name, so a referrer of a NEW definition generates differently before and after that definition is compiled (the
true cause, too, of the Editor line recorded on 2026-11-09 as "generated mid-update"); regenerated after compilation, the file is
canonical (§6). Second direct run: 1158 tests / 82 suites including discovery, zero failed, canceled, ignored, pending or aborted, green; every headline as expected — example gate 48 / 0, surface losses 0 across 188 types, parse scope 115 + 73 with 0 held back, host text 21 leaves of 2149 in the 11 named seams and 0 outside, scenario 23 clean, GenDrake 113 of 113, the domain and draco aspect probes 115 complete, `RuleAspect over the corpus: 188 definitions, 24 rule sections`, `ActorAspect over the corpus: 188 definitions, 15 actor sections reproduced, 0 skipped`, the PON pair 42 and 7 as suspended, the rete finding categorical; the fifteen new tests are ActorAspectTest's five and the five per-type gates of each new definition; the tree afterwards held the intended changes only. Dev's first full gate on 2026-11-10: 1158 tests, zero failed, canceled, ignored or pending, every headline matching, green on its first run; committed by Dev as 8b127aa and pushed the same day (1c96d63..8b127aa). Next
related point: the `uses` record and the codec payload together, the emitter's last two sections. EgoActor and
scripts/inspect-type.scala observed only; activation and .dcon deferred; PON suspended.

**The record and the codec section of the drake surface are definition-backed; no section layout is left in the emitter
(2026-11-10, Claude Code; GitHub #11, the issue open).** The next related point after 8b127aa and the last of this thread.
MEASURED: `uses` was three emitter lines over 81 definitions, the codec payload four lines over four definitions, with two validity
checks and the discriminator refusal. Dev accepted "Accepted, build it", the record's pair named for its keyword. BUILT:
`draketarget.UsesText` / `gendrake.UsesOf` and `draketarget.CodecAspectText` / `gendrake.CodecAspectOf`, listed by DrakeTarget and
GenDrake; `Drake.emit` delegates through `usesText` and `codecAspectText` and KEEPS its guards. The generation order of the §6
gotcha was followed — layout types generated and compiled first, then their referrers — and all six files were stable on
regeneration. `DrakeCLI check` reads drift 0 over main and mods. UsesAndCodecTest (5) is the 82nd suite and reproduces all 85
records and 4 codec sections. Four corpus types added: parse scope 119 + 73, surface losses 0 across 192 types, 119 aspect sections,
GenDrake 117 of 117; the gate grep gains `Uses over` and `CodecAspect over`. REJECTED: the guards inside the transforms (drake has
no failure form yet); `ResolutionRecordText` as the name. Direct run: 1183 tests / 83 suites including discovery, zero failed, canceled, ignored, pending or aborted, green on its first run; every headline as expected — example gate 48 / 0, surface losses 0 across 192 types, parse scope 119 + 73 with 0 held back, host text 21 leaves of 2186 in the 11 named seams and 0 outside, scenario 23 clean, GenDrake 117 of 117, the domain and draco aspect probes 119 complete, rule 24 and actor 15 sections over 192 definitions, `Uses over the corpus: 192 definitions, 85 records reproduced, 0 skipped`, `CodecAspect over the corpus: 192 definitions, 4 codec sections reproduced, 0 skipped`, the PON pair 42 and 7 as suspended, the rete finding categorical; the twenty-five new tests are UsesAndCodecTest's five and the five per-type gates of each of the four new definitions; the tree afterwards held the intended changes only. Dev's first full gate on 2026-11-10: 1183 tests, zero failed, canceled, ignored or pending, every headline matching, green on its first run; committed by Dev as c70d6b8 and pushed the same day (8b127aa..c70d6b8). Next on this thread, each a design question: the
order of the sections as a definition, the element renderer, the guards' failure form. EgoActor and scripts/inspect-type.scala
observed only; activation and .dcon deferred; PON suspended.

**Handoff checkpoint (2026-11-10).** Prepared by Claude Code at Dev's direction when the session's context reached 75%: "I am not
confident that the draco-dev-journal can update and create chapters in the current session. It doesn't seem the draco-dev-journal
has been updated or added to for few sessions." HEAD c70d6b8, pushed, Dev's gate 1183 / 82 on it; every accepted increment
committed. The session (November 8–10) verified the tracker reconciliation and landed nine increments: #50 and #47 closed, #63's
constraint 4, #49's vocabulary half, the host-text bound, and all six sections of the drake surface as definition-backed transforms
under #11; 22 issues open. THE JOURNAL: coverage ends at chapter 112 (closing commit 7495539, October 26); the 39 commits
e241378 … c70d6b8 and the four sessions behind them are unjournaled, their original records on this machine and named in
DEVELOPMENT_HANDOFF.md; the journal is the receiving session's FIRST task, its scope to be confirmed with Dev before writing.
PRESERVED, NOT ACCEPTED: the assembly of the drake surface as a definition (`draketarget.DefinitionText`, `gendrake.DefinitionOf`,
`Drake.emit` reduced to its guards and one call), recommended after c70d6b8 and unanswered; behind it the renderers, a failure form
for the guards, and whether generation should consult compiled classes — each a design question. Two practices changed this
session: every handed-over commit block ends with a push block, and a referrer of a new definition is generated after that
definition is compiled (§6). EgoActor, scripts/inspect-type.scala and the Scala guide's authoring section stand as observed;
activation and .dcon are deferred; PON is suspended.

**The journal is current through chapter 127 (2026-11-10, Claude Code; Dev confirmed the scope with "Accept").** The receiving
session's first task. Chapters 113–127 cover the 39 commits e241378 … c70d6b8 and the handoff commit 043f578, strictly in order,
from ORIGINAL message records: three Claude Code session records (chapters 113–120 and 122–127) and the Codex rollouts of
November 4–5 (chapter 121), with four bounded extracts and audits under `draco-dev-journal/sources/`. 231 records, 113 completed
exchanges; all 212 Claude records re-read from their source lines and matched on timestamp, uuid and text hash; 23 distinct compaction
boundaries, originals on both sides of each, no summary quoted. ONE CORRECTION the originals forced: the Codex session's first
reply asked Dev what to correct in the audit, where the November 6 paragraph above, the handoff and the resume prompt said it had
not asked (an inference written without the Codex rollouts); the sequence is in chapter 121 and its audit, and whether it met the
handoff's instruction is Dev's judgment. Two facts the pastes establish for future records: Dev's pasted gate output carries the
`Tests:` line and the headlines but never a `Suites:` line, so a suite count attributed to Dev's gate is the direct run's count
less its discovery wrapper; and several of Dev's short answers are button replies to a next-step question that is a tool call,
not reply text, which the chapters give in context notes. The `draco-docs-synced-through` markers advance to chapter 127: every
chapter's Status and closing recommendation was read against this file and README, and the dated paragraphs above already carry
each increment. Documentation only: no engine, definition, Scala or test change, no sbt, no tracker action; the gate 1183 / 82 at
c70d6b8 stands. Preserved and NOT accepted, as before: the assembly of the drake surface as a definition. EgoActor,
scripts/inspect-type.scala and the Scala guide's authoring section stand as observed; activation and .dcon are deferred; PON is
suspended.

**The assembly of the drake surface is definition-backed; the emitter is its guards and one call (2026-11-10, Claude Code;
GitHub #11, the issue open).** The recommendation preserved unaccepted at the handoff, brought again after the journal was
current. MEASURED: with all six sections crossed, `Drake.emit` still called the six transforms in order, dropped the empty
results and joined the rest — mapping and layout. Dev accepted "Accepted, build it". BUILT: `draketarget.DefinitionText` (six
section texts in the order type, `uses`, domain, rule, actor, codec; the non-empty joined by a line break, one at the end) and
`gendrake.DefinitionOf` (a definition and the four rendering dependencies DracoAspectOf receives, composing the six section
transforms), listed by DrakeTarget and GenDrake; `Drake.emit` keeps its three guards and calls `private[draco]
definitionText`. The §6 generation order was followed and all four generated files were stable. `DrakeCLI check` reads drift 0
over main and mods. DefinitionTextTest (5) is the 83rd suite and reproduces all 194 surfaces whole. Two corpus types added:
parse scope 121 + 73, surface losses 0 across 194 types, 121 aspect sections, GenDrake 119 of 119; the gate grep gains
`Definition over`. REJECTED: the guards inside the transform (drake has no failure form); the renderer track in this
increment. Direct run: 1198 tests / 84 suites including discovery, zero failed, canceled, ignored, pending or aborted, green
on its first run; every headline as expected — example gate 48 / 0, host text 21 leaves of 2237 in the 11 named seams and 0
outside, scenario 23 clean, rule 24 and actor 15 sections, 87 records and 4 codec sections over 194 definitions, `Definition
over the corpus: 194 surfaces reproduced whole from 518 sections, 0 skipped`, the PON pair 42 and 7 as suspended, the rete
finding categorical; the tree afterwards held the intended changes only. Dev's first full gate on 2026-11-10: 1198 tests, zero failed, canceled, ignored or pending, every headline matching, green on its first run; committed by Dev as 427442e and pushed the same day (d815338..427442e). Next on this thread, each a design
question and none accepted: the element, expression and type-form renderers; a failure form for the guards; whether
generation should consult compiled classes (§6). The journal is current through chapter 127; this session is its one
uncovered stretch. EgoActor and scripts/inspect-type.scala observed only; activation and .dcon deferred; PON suspended.

**The drake emitter has one type-form renderer; a type leaf is a name (2026-11-10, Claude Code; GitHub #11, the issue open).**
The next related point after 427442e. MEASURED over the 194 gated definitions: about 1,700 type leaves, exactly one in the Scala
target's notation — sentient Path's `Primal(Seq[Waypoint])`, on the surface and in the JSON, unseen because HostTextTest reads
`value` leaves only — and for it a second, string-era renderer in the emitter (`typeExpression`: `Seq[T]` to `[T]`, `=>` to
`->`), the identity everywhere else. Dev accepted "Accepted, build it". BUILT: Path is `type Path from Sentient draco
Primal([Waypoint])`, its JSON re-parsed to the tree, its companion byte-identical; `typeExpression` is removed and `drakeType`
is `TypeForm.neutral`; `DrakeCLI check` reads drift 0 over main and mods. `TypeLeafTest` (2) is the 84th suite: every string
leaf in a type slot is a dotted name, failing by file and leaf otherwise; its `type leaves` line joins the gate grep (§1). ONE
EXISTING ASSERTION CHANGED: DracoAspectTest pinned the removed behavior — a factory result given as the string "Example[T]"
respelled and elided — and failed the first direct run; it now gives the result as the tree the parser writes. OBSERVED, left:
the parser's `parseTypeExpression` has no caller but itself (removed 2026-11-11); two test resources (Natural, TupleFact) carry host-spelled types
and have no surface. REJECTED: the renderer as a definition in this increment. Second direct run: 1200 tests / 85 suites
including discovery, zero failed, canceled, ignored, pending or aborted; every headline unchanged, and `type leaves: 1585 in 194
definitions, 0 carrying host type syntax`; the tree afterwards held the intended changes only. Dev's first full gate on 2026-11-10: 1200 tests, zero failed, canceled, ignored or pending, every headline matching, the new `type leaves` line as expected, green on its first run; committed by Dev as e8dbd11 and pushed the same day (427442e..e8dbd11), the journal chapters in the same commit. THE JOURNAL was brought current through chapter 129 before that commit, at Dev's request ("Update the draco-dev-journal before the commit. I noticed that the session was compacted already."): chapters 128–129 cover this session from its original record — 19 records, 9 completed exchanges, the request itself the open turn, two compaction boundaries with originals on both sides — with one extract and audit under `draco-dev-journal/sources/`; the markers advance to chapter 129. Next on this thread,
none accepted: the type-form renderer as a definition; the element and expression renderers; a failure form for the guards.
EgoActor and scripts/inspect-type.scala observed only; activation and .dcon deferred; PON suspended.

**The parser's dead string-era type converter is removed (2026-11-11, Claude Code; GitHub #11, the issue open).** The next related
point after e8dbd11, whose record had observed it as left. MEASURED: `parseTypeExpression` in Drake.scala converted drake type
text back to Scala notation and was called only by itself, every type slot being read through `typeForm` since 2026-09-17;
`scalaArrow` had no other use. Dev accepted "Accepted, build it". BUILT: both removed; five stale comments corrected in
Drake.scala and TypeForm.scala (the recommendation said four), two of which still described the retired `mut {T}` as live host
text and two a string leaf as host text where TypeLeafTest asserts it a name. No definition, JSON, generated Scala or test
change. The record (`git-record-2026-11-11-1205`) also carries the fold of e8dbd11 into this file, the handoff and the resume
prompt. Direct run on freshly compiled classes: 1200 tests / 85 suites including discovery, zero failed, canceled, ignored,
pending or aborted, green on its first run, every headline unchanged; the tree afterwards held the intended changes only. Dev's first full gate on 2026-11-11: 1200 tests, zero failed, canceled, ignored or pending, every headline matching, green on its first run; the
baseline stays 1200 / 84. Committed by Dev as decc752 and pushed the same day (e8dbd11..decc752). Next on this thread, none accepted: the type-form renderer as a definition; the
element and expression renderers; a failure form for the guards. The journal is current through chapter 129; uncovered is what
follows Dev's journal request of November 10. EgoActor and scripts/inspect-type.scala observed only; activation and .dcon
deferred; PON suspended.

**The type-form renderer of the drake surface is definition-backed (2026-11-11, Claude Code; GitHub #11, the issue open).**
The next related point after decc752. MEASURED: `TypeForm.neutral` is twelve lines over nine node kinds, recursive, the
emitter its only caller outside TypeForm, and the leaf of the remaining hand-written renderers. Dev accepted "Accepted, build
it". BUILT: `gendrake.TypeFormOf` (factory `par form Dracon`, deriving `draketarget.Surface`; the dispatch
`guard(form.has(key)).ifThenElse(…)` over the node keys, the recursion `TypeFormOf(member).value`, existing vocabulary only),
listed by GenDrake; `Drake.emit`'s `drakeType` delegates to it; `DrakeCLI check` reads drift 0 over main and mods. The
nine-way dispatch, not probed before the recommendation, generated and compiled on its first attempt. ONE DIFFERENCE on
malformed input only: a node that is none of the nine yields the empty text where `TypeForm.neutral` raises, drake having no
failure form. TypeFormOfTest (5) is the 85th suite and reproduces all 2062 type forms of the corpus (460 trees, 1602 leaves).
One corpus type added: parse scope 122 + 73, surface losses 0 across 195 types, 122 aspect sections, GenDrake 120 of 120; the
gate grep gains `TypeForm over`. REJECTED: a paired layout type; removing `TypeForm.neutral`. Direct run: 1210 tests / 86
suites including discovery, zero failed, canceled, ignored, pending or aborted, green on its first run; the tree afterwards
held the intended changes only. Dev's first full gate on 2026-11-12: 1210 tests, zero failed, canceled, ignored or pending, every headline matching, the new `TypeForm over` line as expected, green on its first run; the baseline is 1210 / 85. Committed by Dev as 270ca7d and pushed the same day (decc752..270ca7d). Next on this thread, none
accepted: the element and expression renderers; a failure form for the guards. The journal is current through chapter 129.
EgoActor and scripts/inspect-type.scala observed only; activation and .dcon deferred; PON suspended.

**Drake's operator fixity table is a definition (2026-11-12, Claude Code; GitHub #11, the issue open).** The next related
point after 270ca7d. MEASURED: the expression renderer, the next leaf of the hand-written renderers, decides parentheses
from the fixity table, which was a private value of the engine in mods shared by the parser and the emitter; a definition
in main cannot read mods, so the table had to cross first. Dev accepted "Accepted, build it". BUILT:
`draketarget.Fixity` — a record of `precedence` and `associativity` (Text: left, right, none) with the globals
`operators` (the fifteen rows as pairs), `table` (their map) and `flattened` (`++`, `&&`, `||`) — listed by DrakeTarget;
`Drake.scala` reads `Fixity.table` and `Fixity.flattened` in place of its private case class and maps, parser and emitter
logic untouched; `DrakeCLI check` reads drift 0 over main and mods. FixityTest (4) is the 86th suite: the rows as
drake.dlt states them, the parser reading every row, the emitter's minimal pairs, the record's codec. One corpus type
added: parse scope 123 + 73, surface losses 0 across 196 types, 123 aspect sections, GenDrake 121 of 121; no new grep
line. LEFT OUT: the expression renderer itself; the Scala target's precedence table in DracoGenerator. Direct run: 1219
tests / 87 suites including discovery, zero failed, canceled, ignored, pending or aborted, after a first run that failed
three ScenarioGenTest tests through the harness (test resources off the loader roots); the tree afterwards held the
intended changes only. Dev's first full gate on 2026-11-12: 1219 tests, zero failed, canceled, ignored or pending, every headline matching the direct run, green on its first run; the baseline is 1219 / 86. Committed by Dev as f80584d and pushed the same day (270ca7d..f80584d). Next on this thread, none accepted: the expression renderer as a definition;
the element renderer; a failure form for the guards. The journal is current through chapter 129. EgoActor and
scripts/inspect-type.scala observed only; activation and .dcon deferred; PON suspended.

**The expression renderer of the drake surface is definition-backed (2026-11-12, Claude Code; GitHub #11, the issue open).**
The next related point after f80584d. MEASURED: `render` and `parenthesized`, about 50 lines over eight structural nodes
and the fifteen infix operators; Dracon reads no node's own key, so the operator is found by trying the known keys. Dev
accepted "Accepted, build it". BUILT: `gendrake.ExpressionOf` (factory `node`, `parent`, `index`, `count`; deriving
`draketarget.Surface`; the recursion renders each operand under its operator at its position, and `paired` is the
hand-written parenthesization rule over `Fixity.table`), listed by GenDrake; `Drake.expression` refuses a value outside
the tree language (`refuseUnrenderable`, the renderer's two errors, before anything renders) and delegates; the
hand-written renderer stays as `handExpression`, the suite's reference; `DrakeCLI check` reads drift 0 over main and mods.
ONE SHAPE CHANGE the probe forced: a quoted backslash inside a list literal made the parser carry the list as host text,
so the lambda's key is bound on its own line. ExpressionOfTest (5) is the 87th suite and reproduces all 629 values of the
corpus (452 trees, 177 leaves). One corpus type added: parse scope 124 + 73, surface losses 0 across 197 types, 124 aspect
sections, GenDrake 122 of 122; the gate grep gains `Expression over`. LEFT OUT: the element renderer; removing the
hand-written renderer. Direct run: 1229 tests / 88 suites including discovery, zero failed, canceled, ignored, pending or
aborted, on its second run (the first failed the new corpus test on its own guessed lower bound; nothing differed); the
tree afterwards held the intended changes only. Dev's first full gate on 2026-11-12: 1229 tests, zero failed, canceled, ignored or pending, every headline matching the direct run, the new `Expression over` line as expected, green on its first run; the baseline is 1229 / 87. Committed by Dev as cafb359 and pushed the same day (f80584d..cafb359). Next on this thread, none accepted: the element
renderer; removing the hand-written expression renderer; a failure form for the guards. The journal is current through
chapter 129. EgoActor and scripts/inspect-type.scala observed only; activation and .dcon deferred; PON suspended.

**Drake's element keyword table is a definition (2026-11-12, Claude Code; GitHub #11, the issue open).** The next related
point after cafb359. MEASURED: the element renderer, the last hand-written renderer of the emitter (about 80 lines),
decides first by the element's kind, which the emitter took by a match on the host class; a definition in main cannot
make that match, but every element instance carries its kind's own definition, so the kind is readable as
`element.typeDefinition.typeName.name` with no core change. Dev accepted "Accepted, build it". BUILT:
`draketarget.Keyword` — the globals `kinds` (the nine member kinds with their keywords: Fixed fix, Mutable mut, Dynamic
dyn, Parameter par, Local loc, Monadic mon, Variable var, Condition con, Case case), `table` (their map) and `strict`
(`now`) — listed by DrakeTarget; `Drake.scala`'s `bareKeyword` reads `Keyword.table` by the kind name and refuses a kind
with no row as before, `keyword` writes `Keyword.strict`, and the parser's `memberKeywords` is the table's values, its
other keyword sets and dispatch literals untouched; `DrakeCLI check` reads drift 0 over main and mods. KeywordTest (4) is
the 88th suite: the rows, an element's kind as the name of the definition it carries (parsed or decoded), one probe
surface with all nine member lines emitted byte for byte, every kind in the corpus a row or one of the three section
kinds (Action, Factory, Pattern). One corpus type added: parse scope 125 + 73, surface losses 0 across 198 types, 125
aspect sections, GenDrake 123 of 123; no new grep line. LEFT OUT: the element renderer itself. Direct run: 1238 tests / 89
suites including discovery, zero failed, canceled, ignored, pending or aborted, green on its first run; the tree
afterwards held the intended changes only. Dev's first full gate on 2026-11-12: 1238 tests, zero failed, canceled, ignored or pending, every headline matching the direct run, green on its first run; the baseline is 1238 / 88. Committed by Dev as 042bef1 and pushed the same day (cafb359..042bef1). Next on this thread, none accepted: the element renderer;
removing the hand-written expression renderer; a failure form for the guards. The journal is current through chapter
129. EgoActor and scripts/inspect-type.scala observed only; activation and .dcon deferred; PON suspended.

**The element renderer's two string-era respellings are removed (2026-11-12, Claude Code; GitHub #11, the issue open).**
The next related point after 042bef1, in the order e8dbd11 took for type forms. MEASURED over main and mods (1003 leaf
lines, 89 blocks): the emitter's `defaultValue` collapsed a value rendered `Seq.empty`, `Seq()`, `Set.empty` or `Set()`
onto `[]` or `{}`, and no value in main, mods or the test resources renders to any of the four; its `elementName`
respelled a name `f[T]` as `f(T)`, and no element name carries a bracket. Dev accepted "Accepted, build it". BUILT: both
removed from the emitter, with the normalizer calls in DrakeParseTest and `DrakeCLI check`; ONE ADDITION found while
building — the parser's `parseElementName`, the live inverse of `elementName` at three sites, is removed too, so a name
is read as it is written; drake.dlt's `[] | {}` convention says so. HostTextTest +1: over every element of main and mods,
no value renders to a host empty collection and no name carries a bracket or parenthesis. No definition, JSON or
generated Scala change; `DrakeCLI check` reads drift 0 over main and mods. Direct run: 1239 tests / 89 suites including
discovery, zero failed, canceled, ignored, pending or aborted, green on its first run, every headline unchanged; the tree
afterwards held the intended changes only. Dev's first full gate on 2026-11-12: 1239 tests, zero failed, canceled, ignored or pending, every headline unchanged, green on its first run; the baseline is 1239 / 88. Committed by Dev as d06bed5 and pushed the same day (042bef1..d06bed5). Next on this thread, none accepted: the element renderer
as a definition; removing the hand-written expression renderer; a failure form for the guards. The journal is current
through chapter 129. EgoActor and scripts/inspect-type.scala observed only; activation and .dcon deferred; PON suspended.

**The element renderer of the drake surface is definition-backed (2026-11-12, Claude Code; GitHub #11, the issue open).**
The next related point after d06bed5 and the last renderer. MEASURED: about 60 lines (leaf line, dyn block, case block,
section), 1003 leaf lines and 89 blocks; keyword, value and type already definitions; a method's formals unreachable from
a definition holding a TypeElement. Dev accepted "Accepted, build it". BUILT: `gendrake.ElementOf` (one element `lines
[Text]`; factory `element`, `level`, `nameText`; the recursion renders parameters, bodies and case statements), listed by
GenDrake; `Drake.scala`'s `elementLines` refuses a malformed element (`refuseElement`: a kind with no keyword, invalid
formals, a value outside the tree language, a block carrying a value outside its body) and delegates, the name spelled by
`elementNameText`; the hand-written renderer stays as `handElementLines`, the suite's reference; `DrakeCLI check` reads
drift 0 over main and mods. TWO SHAPE CHANGES the probe forced, both the engine's Text-slot rule quoting a value as a
literal: a construction followed by a member (`TypeFormOf(x).value`) and a `*` tree, each now bound as a function and
applied; the `*` case is an engine defect OBSERVED, not fixed (§6). ElementOfTest (5) is the 89th suite and reproduces all
1119 elements of the corpus (1366 lines). One corpus type added: parse scope 126 + 73, surface losses 0 across 199 types,
126 aspect sections, GenDrake 124 of 124; the gate grep gains `Element over`. LEFT OUT: formals readable from a
definition; removing the hand-written renderers. Direct run: 1249 tests / 90 suites including discovery, zero failed,
canceled, ignored, pending or aborted, green on its first run; the tree afterwards held the intended changes only. Dev's first full gate, reported 2026-11-13: 1249 tests, zero failed, canceled, ignored or pending, every headline matching the direct run, the new `Element over` line as expected, green on its first run; the baseline is 1249 / 89. Committed by Dev as a80be95 and pushed on 2026-11-13 (d06bed5..a80be95, 21 files), the journal chapters in the same commit. Next on this thread, none accepted: removing the hand-written renderers; method formals readable from a
definition; a failure form for the guards. THE JOURNAL was brought current through chapter 133 before the commit, after Dev
asked on November 13 ("What about updating and creating chapters in draco-dev-jpurnal, before this commit/push?"): chapters
130–133 cover the session from the open turn of chapter 129 through this increment's verified gate, from its original
record — 55 records, 27 completed exchanges, the question itself the open turn, five compaction boundaries with originals on
both sides of each — with one extract and audit under `draco-dev-journal/sources/`; the markers advance to chapter 133.
EgoActor and scripts/inspect-type.scala observed only; activation and .dcon deferred; PON suspended.

**The two hand-written reference renderers are removed (2026-11-13, Claude Code; GitHub #11, the issue open).** The next
related point after a80be95. MEASURED: `handExpression` and `handElementLines`, with their five helpers about 110 lines of
Drake.scala, had no caller in the engine; three test sites compared each definition with them. Dev accepted "Accepted,
build it". BUILT: the seven functions removed, and `valueLine` and `keyword` with them, dead once the renderers went (141
lines); ExpressionOfTest's corpus case asserts every value's spelling closes a line of its definition's authored `.drake`,
ElementOfTest's that every member's lines stand as one exact block in it; the headlines stay. Block containment, not
probed before the recommendation, held on the first run. No definition, JSON or generated Scala change; `TypeForm.neutral`
stays for its other readers; the parser's `splitTypeArguments` and `splitTopArrow` beside the removed code are live.
`DrakeCLI check` reads drift 0 over main and mods. Direct run: 1249 tests / 90 suites including discovery, zero failed,
canceled, ignored, pending or aborted, green on its first run, every headline unchanged; the tree afterwards held the
intended changes only. Dev's first full gate on 2026-11-13: 1249 tests, zero failed, canceled, ignored or pending, every headline unchanged, green on its first run; the baseline stays 1249 / 89. Committed by Dev as a216865 and pushed the same day (a80be95..a216865). Next on this thread, none accepted: method formals
readable from a definition; a failure form for the guards. The journal is current through chapter 133. EgoActor and
scripts/inspect-type.scala observed only; activation and .dcon deferred; PON suspended.

**The spelling of a formal type parameter is definition-backed (2026-11-13, Claude Code; GitHub #11, the issue open).** The
next related point after a216865. MEASURED: a formal was spelled twice — a local function in DracoAspectOf for a header,
`methodName` by hand in the emitter for a method, which is why ElementOf received a spelled name. Dev accepted "Accepted,
build it". BUILT: `gendrake.FormalOf` (factory `par formal TypeParameter`, deriving `draketarget.Surface`: the name, the
lower bound, the upper bound, each bound through `TypeFormOf`), listed by GenDrake; DracoAspectOf's header reads it;
ElementOf's dependency is `formals (TypeElement -> [TypeParameter])`, data, and it writes `name(formals)` itself;
`methodName` and `elementNameText` leave Drake.scala for `elementFormals`, validation staying in `refuseElement`; the §6
generation order followed, all four generated files stable; `DrakeCLI check` reads drift 0 over main and mods.
FormalOfTest (5) is the 90th suite and reproduces all 36 formals of the corpus (33 lists, 7 bounded). One corpus type
added: parse scope 127 + 73, surface losses 0 across 200 types, 127 aspect sections, GenDrake 125 of 125; the gate grep
gains `Formal over`. NOT BUILT: `typeParameters` on TypeElement, the core-shape change that would remove the dependency.
Direct run: 1259 tests / 91 suites including discovery, zero failed, canceled, ignored, pending or aborted, green on its
first run; the tree afterwards held the intended changes only. Dev's first full gate on 2026-11-13: 1259 tests, zero failed, canceled, ignored or pending, every headline matching the direct run, the new `Formal over` line as expected, green on its first run; the baseline is 1259 / 90. Committed by Dev as 9d1e6cf and pushed the same day (a216865..9d1e6cf). Next on this thread, none accepted: formals on TypeElement; a failure form for the guards. The journal is
current through chapter 133. EgoActor and scripts/inspect-type.scala observed only; activation and .dcon deferred; PON
suspended.

**The section transforms spell their own types; the slot rule is a definition (2026-11-14, Claude Code; GitHub #11, the issue
open).** The next related point after 9d1e6cf. MEASURED: of the four rendering dependencies DefinitionOf handed down, three
spelled types, and each was by then a definition or a rule ElementOf already wrote — the slot rule existing twice. Dev accepted
"Accepted, build it". BUILT: `gendrake.SlotOf` (factory `par form Dracon`, deriving `draketarget.Surface`: the type form,
parenthesized when an arrow is at the top), listed by GenDrake; ElementOf and DracoAspectOf read it; DracoAspectOf,
DomainAspectOf, ActorAspectOf and DefinitionOf lose `parameterText`, `formText` and `slotText` and call `TypeFormOf` and
`SlotOf`; `typeExpressionSlot`, `drakeType` and `typeParameterSurface` leave Drake.scala, `typeSurface` staying as a delegate
for DrakeParseTest; the §6 generation order followed, all seven generated files stable; `DrakeCLI check` reads drift 0 over
main and mods. SlotOfTest (5) is the 91st suite and reproduces all 1101 value-type slots of the corpus (83 arrows). One corpus
type added: parse scope 128 + 73, surface losses 0 across 201 types, 128 aspect sections, GenDrake 126 of 126; the gate grep
gains `Slot over`; the element, value and type-form counts fall by the removed parameters and bindings. WHAT STAYS a
dependency: element rendering. Direct run: 1269 tests / 92 suites including discovery, zero failed, canceled, ignored, pending
or aborted, on its second run (the first failed the new suite's probe on its own authored surface; nothing in the corpus
differed); the tree afterwards held the intended changes only. Dev's first full gate on 2026-11-14: 1269 tests, zero failed, canceled, ignored or pending, every headline matching the direct run, the new `Slot over` line as expected, green on its first run; the baseline is 1269 / 91. Committed by Dev as 180a7ab and pushed the same day (9d1e6cf..180a7ab). Next on this thread, none accepted: formals
on TypeElement; a failure form for the guards. The journal is current through chapter 133. EgoActor and
scripts/inspect-type.scala observed only; activation and .dcon deferred; PON suspended.

**The journal is current through chapter 136 (2026-11-14, Claude Code; Dev answered "Journal first").** After 180a7ab the next point
under GitHub #11 was recommended — `typeParameters` declared on TypeElement, so that ElementOf reads a method's formals itself and
`elementFormals` leaves the emitter — and Dev chose the journal before answering it; the recommendation is NOT accepted. Chapters
134–136 cover the session from the open turn of chapter 133 through 180a7ab, from its original record: 23 records, 11 completed
exchanges, "Journal first" itself the open turn, three compaction boundaries with originals on both sides of each, every record
re-read from its source line and matched on uuid, timestamp and text hash; one extract and audit under
`draco-dev-journal/sources/` (`claude-2026-11-13-to-14-session-2-continued`). The markers advance to chapter 136: each chapter's
Status was read against this file and README, whose dated paragraphs already carry a216865, 9d1e6cf and 180a7ab. Documentation
only (record `git-record-2026-11-14-0845`, which also folds 180a7ab): no engine, definition, Scala or test change, no sbt, no
tracker action; the gate 1269 / 91 at 180a7ab stands. EgoActor and scripts/inspect-type.scala observed only; activation and .dcon
deferred; PON suspended.

**A method's formals are declared on TypeElement; ElementOf has no dependency of its own (2026-11-14, Claude Code; GitHub #11, the
issue open).** The point recommended after 180a7ab and accepted after the journal commit (73f77c8, pushed: 180a7ab..73f77c8).
MEASURED: `typeParameters` was declared on Dynamic alone, so ElementOf, holding a TypeElement, took the formals as a dependency the
emitter supplied by a match on the host class (`elementFormals`); TypeElement already declares six defaulted shared fields, two of
them (`parameters`, `body`) used by some kinds only. Dev accepted "Accepted, build it". BUILT: TypeElement declares
`fix typeParameters [TypeParameter] []`; Dynamic drops its own element declaration and keeps the factory parameter and binding;
ElementOf is `ElementOf(element, level)` and reads `element.typeParameters`; `elementFormals` leaves Drake.scala. The regenerated
family file changes in four places, as expected and unprobed before the recommendation: the trait's defaulted line, the encoder
writing the field in the shared list (non-empty only) where it had a Dynamic branch, and Dynamic's trait losing its abstract
member. THE CARRIER DOES NOT MOVE: only Dynamic's factory supplies the field and an empty list is elided, so no other JSON or
surface changes; `DrakeCLI check` reads drift 0 over main and mods and all three trios are stable on regeneration. Two tests
restated (ElementOfTest: the formals read from the element; FormalOfTest: the same through `_.typeParameters`); no test added,
no corpus type added. WHAT STAYS a dependency: `elementText` to the section transforms, the element refusals being the
emitter's. Direct run: 1269 tests / 92 suites including discovery, zero failed, canceled, ignored, pending or aborted, green on
its first run; headlines that move, by the two elements net removed: Element 1117 elements (1364 lines), Slot 1099 slots (81
arrows), TypeForm 2161 forms (483 trees, 1678 leaves), type leaves 1678, host text 21 of 2807; every other headline unchanged;
the tree afterwards held the intended changes only. Dev's first full gate on 2026-11-14: 1269 tests, zero failed, canceled, ignored or pending, every headline matching the direct run, green on its first run; the baseline stays 1269 / 91. Committed by Dev as ddaec87 and pushed the same day (73f77c8..ddaec87). Next on this thread, none accepted: the element refusals
ahead of rendering, so that the section transforms call ElementOf themselves; a failure form for the guards. The journal is
current through chapter 136. EgoActor and scripts/inspect-type.scala observed only; activation and .dcon deferred; PON suspended.

**The emitter refuses once, ahead of rendering; no rendering dependency is left (2026-11-14, Claude Code; GitHub #11, the issue
open).** The next related point after ddaec87. MEASURED: DracoAspectOf, RuleAspectOf, ActorAspectOf and DefinitionOf each took
`elementText ((TypeElement, Int) -> [Text])`, and the emitter's `elementLines` behind it was two steps, `refuseElement` then
`ElementOf(element, level).lines` — the transforms could not call ElementOf themselves only because the refusal was interleaved
with the rendering. Dev accepted "Accepted, build it". BUILT: `Drake.scala`'s `refuseDefinition(td)` walks every element the
surface renders — the type section's elements, a PRESENT factory's parameters and body, the globals, a present rule's variables,
conditions and action, a present actor's three blocks — through the existing `refuseElement`, and the four section entry points
call it before delegating (`emit` reaches it through `definitionText`, after its three codec guards); `elementLines` is removed.
The three section transforms bind `elementText` themselves, `\element level -> ElementOf(element, level).lines`, and
DefinitionOf is `DefinitionOf(definition)`, its record losing `draco TypeElement`. Four trios regenerated, stable; `DrakeCLI
check` reads drift 0 over main and mods. An element the surface does not render — an absent factory's, an absent role's — is
not judged, as before; the one difference is WHEN a malformed element is refused: before any section renders, where it was
refused on reaching its own section. Two tests restated (DracoAspectTest: an absent factory's body is not rendered; SlotOfTest:
the transform built from the definition alone); no test or corpus type added. `Drake.emit` is its three guards, the refusal
walk and one call. Direct run: 1269 tests / 92 suites including discovery, zero failed, canceled, ignored, pending or aborted,
green on its first run; headlines that move, by the five elements net removed: Element 1112 elements (1359 lines), Expression
660 values (486 trees, 174 leaves), Slot 1094 slots (76 arrows), TypeForm 2131 forms (468 trees, 1663 leaves), type leaves
1663, host text 21 of 2818; every other headline unchanged; the tree afterwards held the intended changes only. Dev's first full gate on 2026-11-14: 1269 tests, zero failed, canceled, ignored or pending, every headline matching the direct run, green on its first run; the baseline stays 1269 / 91. Committed by Dev as 0b53e39 and pushed the same day (ddaec87..0b53e39). Next on this thread, none accepted: a failure form for the guards and refusals, the last hand-written part of the
emit side. The journal is current through chapter 136. EgoActor and scripts/inspect-type.scala observed only; activation and
.dcon deferred; PON suspended.

**Drake's failure form is data; the codec refusals are a definition's (2026-11-14, Claude Code; GitHub #11, the issue open).** The
next related point after 0b53e39. MEASURED: what was still hand-written on the emit side was refusal alone — three codec guards in
`Drake.emit` and the element refusals — kept there because a definition cannot raise; `draco.Problem` already carries a subject and
a message. Dev accepted "Accepted, build it" on a failure form that is data, starting with the three guards. BUILT:
`gendrake.RefusalOf` (factory `par definition TypeDefinition`, one element `problems [Problem]`: a discriminator, a duplicate
payload field, a payload field that is not a name, in the emitter's order and with its messages), listed by GenDrake; `Drake.emit`
raises the first problem's message and its three guards are gone; `DrakeCLI check` reads drift 0 over main and mods, both generated
files stable. ONE DIFFERENCE: the two payload refusals lose the host prefix "requirement failed: " and every refusal is raised as an
IllegalArgumentException; no existing test changed. The pattern match on a text, unprobed at the recommendation, generated as
written; a lambda binder named `message` did not parse (§6). RefusalOfTest (6) is the 92nd suite. One corpus type added: parse
scope 129 + 73, surface losses 0 across 202 types, 129 aspect sections, GenDrake 127 of 127; the gate grep gains `Refusal over`.
NOT BUILT: the element refusals as Problems. Direct run: 1280 tests / 93 suites including discovery, zero failed, canceled,
ignored, pending or aborted, green on its first run; the tree afterwards held the intended changes only. Dev's first full gate on 2026-11-14: 1280 tests, zero failed, canceled, ignored or pending, every headline matching the direct run, the new `Refusal over` line as expected, green on its first run; the baseline is 1280 / 92. Next
on this thread, none accepted: the element refusals as Problems. THE JOURNAL was brought current through chapter 139 before the
commit, Dev answering the commit question with "Journal first": chapters 137–139 cover the session from the open turn of chapter
136 through this increment's verified gate, from its original record — 21 records, 10 completed exchanges, the answer itself the
open turn, two compaction boundaries with originals on both sides of each, every record matched on uuid, timestamp and text hash —
with one extract and audit under `draco-dev-journal/sources/` (`claude-2026-11-14-session-2-continued`); the markers advance to
chapter 139, each chapter's Status read against this file and README. Committed by Dev as ed37e5d and pushed the same day
(0b53e39..ed37e5d, 20 files), the journal chapters in the same commit. EgoActor and
scripts/inspect-type.scala observed only; activation and .dcon deferred; PON suspended.

**The first element refusal is data; RefusalOf walks the rendered elements (2026-11-14, Claude Code; GitHub #11, the issue
open).** The next related point after ed37e5d. MEASURED: four element refusals stayed in the emitter's `refuseElement` — a kind
with no keyword, invalid method formals, a value outside the tree language, a block carrying a value outside its body — sharing
one walk, `refuseDefinition`. Dev accepted "Accepted, build it" on the walk and the smallest refusal. BUILT:
`gendrake.ElementRefusalOf` (factory `element`, `subject`; `problems [Problem]`: a kind with no row in `Keyword.table`, with the
emitter's message, then the element's parameters and body, recursively), listed by GenDrake; `gendrake.RefusalOf` gains
`codecProblems`, `elementProblems` (the walk over the type section's elements, a present factory's, the globals, a present
rule's and a present actor's, in the emitter's order) and `problems`, the two joined, codec first; `refuseDefinition` raises the
first element problem before the three refusals it still judges by hand, and `bareKeyword` leaves Drake.scala. The §6
generation order followed, all three trios stable; `DrakeCLI check` reads drift 0 over main and mods. ONE DIFFERENCE: the
keyword refusal is judged over the whole definition before the other three, and raised as an IllegalArgumentException; no
existing test changed. The recursion through the definition's own factory, unprobed at the recommendation, generated as
written. ElementRefusalOfTest (6) is the 93rd suite. One corpus type added: parse scope 130 + 73, surface losses 0 across 203
types, 130 aspect sections, GenDrake 128 of 128; no new grep line. NOT BUILT: the other three element refusals as Problems.
Direct run: 1291 tests / 94 suites including discovery, zero failed, canceled, ignored, pending or aborted, green on its first
run; the tree afterwards held the intended changes only. Dev's first full gate on 2026-11-14: 1291 tests, zero failed, canceled, ignored or pending, every headline matching the direct run, green on its first run; the baseline is 1291 / 93. Committed by Dev as 05aa585 and pushed the same day (ed37e5d..05aa585). Next on this thread, none accepted: the other
three element refusals. The journal is current through chapter 139. EgoActor and scripts/inspect-type.scala observed only;
activation and .dcon deferred; PON suspended.

**The block-value refusal is data (2026-11-14, Claude Code; GitHub #11, the issue open).** The next related point after 05aa585.
MEASURED: of the three element refusals left in `refuseElement`, a block carrying a value outside its body needs only what
ElementOf already reads — the kind, whether the element opens a block, the value's spelling through ExpressionOf. Dev accepted
"Accepted, build it". BUILT: `gendrake.ElementRefusalOf` reports the keyword problem, then the block-value problem (a Dynamic
with parameters or a body, or a Case, whose own value spells to a non-empty text; the emitter's two messages unchanged), then
the recursion; `refuseElement` keeps the formals check and the value-tree check, and `opensBlock` leaves Drake.scala. The trio
is stable; `DrakeCLI check` reads drift 0 over main and mods. ONE DIFFERENCE: the refusal is judged over the whole definition
before the two that remain, and raised as an IllegalArgumentException. The em dash and backticks in a quoted text, unprobed at
the recommendation, are carried as written. ElementRefusalOfTest +1, its emitter test restated; no corpus type added, no new
grep line. Direct run: 1292 tests / 94 suites including discovery, zero failed, canceled, ignored, pending or aborted, green on
its first run; headlines that move, by the definition's six added lines: Element 1147 elements (1394 lines), Expression 688
values (506 trees, 182 leaves), Slot 1131 slots (81 arrows), TypeForm 2196 forms (490 trees, 1706 leaves), type leaves 1706,
host text 21 of 2937; every other headline unchanged; the tree afterwards held the intended changes only. Dev's first full gate on 2026-11-14: 1292 tests, zero failed, canceled, ignored or pending, every headline matching the direct run, green on its first run; the baseline is 1292 / 93. Committed by Dev as 6e475be and pushed the same day (05aa585..6e475be).
Next on this thread, none accepted: the last two element refusals (formals; a value outside the tree language). The journal is
current through chapter 139. EgoActor and scripts/inspect-type.scala observed only; activation and .dcon deferred; PON suspended.

**Dracon reads a record's keys and a value's compact text (2026-11-14, Claude Code; GitHub #11, the issue open).** The next
related point after 6e475be. MEASURED: of the two element refusals still hand-written, a value outside the tree language names
the unknown operator and prints the value in its messages, and Dracon offered no way to read a record's own keys or a value's
text — a definition can find a KNOWN operator by trying the known keys, as ExpressionOf does, and cannot name an unknown one;
the other, invalid method formals, is shared by the emitter, the parser and the Scala generator, a larger question, deferred.
Dev accepted "Accepted, build it" on the two inspections as an increment of their own. BUILT: `Dracon` gains `dyn keys [Text]`
(a record's field names in written order, empty for anything else) and `dyn compact Text` (the value's compact text); the trio
re-authored, parsed and regenerated, two `def`s on the trait; no consumer changed. NOT AS EXPECTED: the seam count in
HostTextTest does not move — neither body is host syntax — so Dracon stays at 5 leaves. DraconTest +1; no corpus type, no new
grep line. `DrakeCLI check` reads drift 0 over main and mods. Direct run: 1293 tests / 94 suites including discovery, zero
failed, canceled, ignored, pending or aborted, green on its first run; headlines that move, by the two added lines: Element
1149 elements (1396 lines), Expression 690 values (507 trees, 183 leaves), Slot 1133 slots (81 arrows), TypeForm 2199 forms
(491 trees, 1708 leaves), type leaves 1708, host text 21 of 2941; every other headline unchanged; the tree afterwards held the
intended changes only. Dev's first full gate on 2026-11-14: 1293 tests, zero failed, canceled, ignored or pending, every headline matching the direct run, green on its first run; the baseline is 1293 / 93. Committed by Dev as 101ea48 and pushed the same day (6e475be..101ea48). Next on this thread, none accepted: the value-tree refusal as Problems; the formals
check deferred. The journal is current through chapter 139. EgoActor and scripts/inspect-type.scala observed only; activation
and .dcon deferred; PON suspended.

**The value-tree refusal is a definition; one hand-written refusal is left on the emit side (2026-11-14, Claude Code; GitHub
#11, the issue open).** The next related point after 101ea48. MEASURED: `refuseUnrenderable` had two callers, `refuseElement`
with a definition to name and the public `Drake.expression` with none. Dev accepted "Accepted, build it" on one trio returning
reasons as texts, wrapped into Problems where a subject exists. BUILT: `gendrake.ValueRefusalOf` (factory `par node Dracon`,
`reasons [Text]`: an operator that is neither structural nor a row of `Fixity.table`, a value that is neither a text leaf nor a
single-key node, at any depth, the emitter's two messages unchanged), listed by GenDrake; `gendrake.ElementRefusalOf` reports
the keyword problem, one Problem per reason of the value, the block-value problem, then the recursion; `Drake.expression`
raises the first reason; `refuseUnrenderable` leaves Drake.scala and `refuseElement` keeps the formals check alone. The §6
generation order followed, the trios stable; `DrakeCLI check` reads drift 0 over main and mods. DIFFERENCES: the refusal is
judged over the whole definition before the formals check and raised as an IllegalArgumentException; a block whose misplaced
value is also unrenderable is refused for the VALUE first (the hand-written order — the recommendation had said the block
first), the block check spelling only a value inside the tree language; every reason is reported, the first unchanged.
ValueRefusalOfTest (6) is the 94th suite; ElementRefusalOfTest +1. One corpus type added: parse scope 131 + 73, surface losses
0 across 204 types, 131 aspect sections, GenDrake 129 of 129; no new grep line. NOT BUILT: the formals check
(`MethodTypeParameters.validate`), shared by the emitter, the parser and the Scala generator — a design question of its own.
Direct run: 1305 tests / 95 suites including discovery, zero failed, canceled, ignored, pending or aborted, green on its first
run; the tree afterwards held the intended changes only. Dev's first full gate on 2026-11-14: 1305 tests, zero failed, canceled, ignored or pending, every headline matching the direct run, green on its first run; the baseline is 1305 / 94. Committed by Dev as 980de86 and pushed the same day (101ea48..980de86). Next on this thread, none accepted: where the
shared formals check lives. The journal is current through chapter 139. EgoActor and scripts/inspect-type.scala observed only;
activation and .dcon deferred; PON suspended.

**The formals check is a core definition; no refusal of the drake surface is hand-written (2026-11-15, Claude Code; GitHub #11,
the issue open).** The next related point after 980de86. MEASURED: `MethodTypeParameters.validate`, 30 lines in mods, was the one
refusal left on the emit side and had three callers — the emitter, the parser, the Scala generator; what it checks is a property
of the definition, not of a target. Dev accepted "Accepted, build it" on a definition in core beside TypeParameter. BUILT:
`draco.FormalsRefusalOf` (factory `par element TypeElement`, `reasons [Text]`: a method's name carrying its formals, a duplicate
formal, a formal that is not a name, a bound that is not a well-formed type form, a bound leaf carrying a bound marker; the
globals `wellFormed` and `leaves` recurse over a bound), listed by Draco; `gendrake.ElementRefusalOf` reports each reason as a
Problem after the keyword problem and ahead of the value's; `refuseElement` and the hand walk of `refuseDefinition` leave
Drake.scala, the parser's `checkedDynamic` and the generator's `methodName` raise the first reason, and
`MethodTypeParameters.scala` is deleted. The §6 generation order followed, the trios stable; `DrakeCLI check` reads drift 0 over
main and mods. DIFFERENCES: the messages lose "requirement failed: "; every reason is reported; a bound marker is reported per
LEAF, where the hand-written check printed the whole bound's text (the recommendation had said today's messages; identical for a
one-leaf bound). FormalsRefusalOfTest (7) is the 95th suite; two existing tests restated. One corpus type added: parse scope
132 + 73, surface losses 0 across 205 types, 132 aspect sections, GenDrake 130 of 130; no new grep line. Direct run: 1317 tests /
96 suites including discovery, zero failed, canceled, ignored, pending or aborted, on its second run (the first failed 8, all the
increment's own: an authored redundant pair of parentheses the parser dissolves, and the new corpus test's guessed lower bounds);
the tree afterwards held the intended changes only. Dev's first full gate on 2026-11-15: 1317 tests, zero failed, canceled, ignored or pending, every headline matching the direct run, green on its first run; the baseline is 1317 / 95. Committed by Dev as 8d06c4e and pushed the same day (980de86..8d06c4e, 27 files), the journal chapters in the same commit. Next on this thread, none accepted. THE JOURNAL was brought current
through chapter 142 before the gate, Dev answering the gate question with "Journal first": chapters 140–142 cover the session from
the open turn of chapter 139 through this increment's direct run, from its original record — 31 records, 15 completed exchanges,
the answer itself the open turn, one compaction boundary with originals on both sides, every record matched on uuid, timestamp and
text hash — with one extract and audit under `draco-dev-journal/sources/` (`claude-2026-11-14-to-15-session-2-continued`); the
markers advance to chapter 142, each chapter's Status read against this file and README. EgoActor and scripts/inspect-type.scala observed only; activation and .dcon deferred; PON suspended.

**The Scala generator's string-era brace rewrite is removed (2026-11-29, Claude Code; GitHub #11, the issue open).** The next
related point after 8d06c4e, and the first on the Scala side: with the drake emit side finished, what stays hand-written under
#11 is the drake parser and DracoGenerator (`draco.genscala` has no members). MEASURED: `scalaTypeExpression` rewrote a type
written as text — `{T}` to `Set[T]`, `{K, V}` to `Map[K, V]`, `mut {T}` to `mutable.Set[T]` — about 40 lines and a private
`splitTypeArguments`, from before type-form trees; of 1925 type leaves across main, mods and the test resources none carries a
brace, and a tree reaches `scalaType`, which names `Set` and `Map` itself. Dev accepted "Accepted, build it". BUILT: both
removed; `scalaTypeExpression` is the one row the target owns (`draco.drake.Text` to `String`) and the identity; three stale
comments beside it corrected. TypeLeafTest +1: no type leaf in the test resources carries a brace, and the Scala target's leaf
and tree spellings. No definition, JSON or generated Scala change; no suite, corpus type or grep line added. NOT BUILT:
`genscala.TypeFormOf`, the renderer as a definition, whose own design question is what a Scala-side transform derives. Direct
run: 1318 tests / 96 suites including discovery, zero failed, canceled, ignored, pending or aborted, green on its first run,
every headline unchanged; the tree afterwards held the intended changes only. Dev's first full gate on 2026-11-29: 1318 tests, zero failed, canceled, ignored or pending, every headline unchanged, green on its first run; the baseline is 1318 / 95. Committed by Dev as 2412cce and pushed the same day (8d06c4e..2412cce). Next on this thread, none
accepted. The journal is current through chapter 142. EgoActor and scripts/inspect-type.scala observed only; activation and
.dcon deferred; PON suspended.

**The Scala target's type-form renderer is a definition (2026-11-29, Claude Code; GitHub #11, the issue open).** The next
related point after 2412cce. MEASURED: `scalaType`, 22 lines over the nine node kinds with three callers inside the engine;
`draco.scalatarget` held nothing a Scala-side transform could derive. Dev accepted "Accepted, build it". BUILT:
`scalatarget.Spelling` (`Primal(Text)`, factory `par value Text`, listed by ScalaTarget) and `genscala.TypeSpellingOf`
(factory `par form Dracon`, deriving Spelling; the nine nodes as the engine spelled them and a leaf as authored but for
`draco.drake.Text`), the first member of GenScala; `scalaType` is one call to it and `scalaTypeExpression` is removed. The §6
generation order followed, the generated files stable; `DrakeCLI check` reads drift 0. THE NAME: recommended and first built
as `genscala.TypeFormOf`; the first direct run failed 12 of 1333 on one cause, the simple name now ambiguous with
`gendrake.TypeFormOf` under unique lookup (§6); Dev accepted the rename ("Accepted, rename it"), nothing committed touched.
ONE DIFFERENCE: a node that is none of the nine yields the empty text where the hand-written match raised.
`genscala.TypeSpellingOfTest` (5) is the 96th suite and compares all 2350 type forms of the corpus with a reference kept in
the test. Two corpus types added: parse scope 134 + 73, surface losses 0 across 207 types, 134 aspect sections, GenDrake 132
of 132; the new `Scala TypeForm over` line is read by the gate grep's existing `TypeForm over`. Second direct run: 1333 tests /
97 suites including discovery, zero failed, canceled, ignored, pending or aborted; the tree afterwards held the intended
changes only. Dev's first full gate on 2026-11-29: 1333 tests, zero failed, canceled, ignored or pending, every headline matching the direct run, the new `Scala TypeForm over` line as expected, green on its first run; the baseline is 1333 / 96. Committed by Dev as 0865957 and pushed the same day (2412cce..0865957, 21 files). Next on this thread, none accepted. The journal is current through chapter 142. EgoActor and
scripts/inspect-type.scala observed only; activation and .dcon deferred; PON suspended.

**The Scala target's operator precedence table is a definition (2026-11-29, Claude Code; GitHub #11, the issue open).** The
next related point after 0865957, in the order the drake side took (Fixity before ExpressionOf). MEASURED: the Scala expression
renderer is `render`, `scalaParenthesized`, `bracketBlock` and two private tables; `scalaPrecedence` has 14 rows over six
levels, every operator grouping left, with four reads, all in DracoGenerator. Dev accepted "Accepted, build it". BUILT:
`scalatarget.Precedence` — the globals `levels` (the fourteen operators with Scala's level for each) and `table`, their map; no
record type, a level being the whole content — listed by ScalaTarget; the engine's `scalaPrecedence` reads `Precedence.table`,
renderer logic untouched. The simple name was checked unique before it was proposed (§6). The §6 generation order followed,
the generated files stable; `DrakeCLI check` reads drift 0. `scalatarget.PrecedenceTest` (4) is the 97th suite. One corpus
type added: parse scope 135 + 73, surface losses 0 across 208 types, 135 aspect sections, GenDrake 133 of 133; no new grep
line. NOT BUILT: the symbol table `scalaSymbols`, `bracketBlock`, the renderer. Direct run: 1342 tests / 98 suites including
discovery, zero failed, canceled, ignored, pending or aborted, green on its first run; the tree afterwards held the intended
changes only. Dev's first full gate on 2026-11-29: 1342 tests, zero failed, canceled, ignored or pending, every headline matching the direct run, green on its first run; the baseline is 1342 / 97. Committed by Dev as 4aa4a87 and pushed the same day (0865957..4aa4a87, 14 files). Next on this thread, none accepted. The journal is current through chapter 142. EgoActor
and scripts/inspect-type.scala observed only; activation and .dcon deferred; PON suspended.

**The Scala target's symbol table is a definition (2026-11-29, Claude Code; GitHub #11, the issue open).** The next related
point after 4aa4a87. MEASURED: `scalaSymbols`, six declared names each with a function from the rendered arguments to Scala
text, read once in `render`; `guard` applied 130 times in the corpus, `join` 34, `presence` 11, `add` 5, `progression` and
`cons` once; `bracket` not a row. PROBED before recommending: a lambda inside a pair inside a list literal parses to a full
tree. Dev accepted "Accepted, build it". BUILT: `scalatarget.Symbols` — the globals `spellings` (six pairs of a name and a
`[Text] -> Text` lambda), `table`, and the helpers `spaced` and `operand` for `join` — listed by ScalaTarget; the engine's
`scalaSymbols` reads `Symbols.table`, `render` untouched. The §6 generation order followed, the generated files stable;
`DrakeCLI check` reads drift 0 after ONE CORRECTION: the first authored surface parenthesized the function type inside the
pair and the map, a redundant pair the parser dissolves (§6: a type slot dissolves one too); the surface is the emitter's.
`scalatarget.SymbolsTest` (4) is the 98th suite. One corpus type added: parse scope 136 + 73, surface losses 0 across 209
types, 136 aspect sections, GenDrake 134 of 134; no new grep line. NOT BUILT: `bracketBlock`, the renderer. Direct run: 1351
tests / 99 suites including discovery, zero failed, canceled, ignored, pending or aborted, green on its first run; the tree
afterwards held the intended changes only. Dev's first full gate on 2026-11-29: 1351 tests, zero failed, canceled, ignored or pending, every headline matching the direct run, green on its first run; the baseline is 1351 / 98. Committed by Dev as 370ad89 and pushed the same day (4aa4a87..370ad89, 21 files), the journal chapters in the same commit. Next on this thread, none accepted. THE JOURNAL was brought current
through chapter 145 before the commit, Dev answering the commit question with "Journal first": chapters 143–145 cover the session from
the open turn of chapter 142 through this increment's verified gate, from its original record — 31 records, 15 completed exchanges,
the answer itself the open turn, two compaction boundaries with originals on both sides of each, every record matched on uuid, timestamp
and text hash — with one extract and audit under `draco-dev-journal/sources/` (`claude-2026-11-15-to-29-session-2-continued`); the
markers advance to chapter 145, each chapter's Status read against this file and README. EgoActor and scripts/inspect-type.scala observed only; activation and .dcon deferred; PON suspended.

**The Scala target's expression renderer is a definition (2026-11-29, Claude Code; GitHub #11, the issue open).** The next
related point after 370ad89. MEASURED: with both tables crossed, the engine still held `render`, `scalaParenthesized`,
`bracketBlock` and two refusals raised from inside the rendering, about 55 lines behind 26 call sites; 781 values in the
corpus, 3 carrying a `bracket`. Dev accepted "Accepted, build it". BUILT: `genscala.ValueSpellingOf` (factory `node`,
`parent`, `index`, `count`, deriving `scalatarget.Spelling`; the operator read as the node's one key, the pair rule over
`Precedence.table`, an applied head looked up in `Symbols.table`, `bracket` spelled from the argument trees), the second
member of GenScala; the engine's `expression` raises the first reason of `gendrake.ValueRefusalOf` and is one call, and
`render`, `scalaParenthesized`, `bracketBlock` and the two private table values leave DracoGenerator.scala. The simple name
was checked unique (§6). The §6 generation order followed, the generated files stable; `DrakeCLI check` reads drift 0.
DIFFERENCES: a value outside the tree language is refused before anything renders, with the drake side's message (the
prefix `Drake.expression:` where the engine wrote `DracoGenerator.expression:`), flagged at the recommendation; the
definition called directly yields the empty text for such a node. The two unprobed points — the block's braces as quoted
literals, the Text-slot quoting rule — forced no shape change. `genscala.ValueSpellingOfTest` (6) is the 99th suite and
compares every value of the corpus with a reference kept in the test. One corpus type added: parse scope 137 + 73, surface
losses 0 across 210 types, 137 aspect sections, GenDrake 135 of 135; the new `Scala Expression over` line is read by the
gate grep's existing `Expression over`. Direct run: 1362 tests / 100 suites including discovery, zero failed, canceled,
ignored, pending or aborted, on its second run (the first failed three ScenarioGenTest tests through the harness, test
resources off the loader roots); the tree afterwards held the intended changes only. Dev's first full gate on 2026-11-30: 1362 tests, zero failed, canceled, ignored or pending, every headline matching the direct run, the new `Scala Expression over` line as expected, green on its first run; the baseline is 1362 / 99. Committed by Dev as cb2e9d7 and pushed the same day (370ad89..cb2e9d7, 19 files), the journal chapter in the same commit. Next on this
thread, none accepted. THE JOURNAL was brought current through chapter 146 before the commit, Dev answering the commit
question with "Journal first": chapter 146 covers the session from the open turn of chapter 145 through this increment's
verified gate, from its original record — 9 records, 4 completed exchanges, the answer itself the open turn, two compaction
boundaries with originals on both sides of each, every record matched on uuid, timestamp and text hash — with one extract
and audit under `draco-dev-journal/sources/` (`claude-2026-11-29-to-30-session-2-continued`); the markers advance to chapter
146, its Status read against this file and README. EgoActor and scripts/inspect-type.scala observed only;
activation and .dcon deferred; PON suspended.

**GitHub #11 is paused; the next work is a domain ontology for a message data transformation service (Dev, 2026-12-01).**
After cb2e9d7 the next point under #11 was recommended — the Scala spelling of a formal type parameter as the definition
`genscala.FormalSpellingOf` — and Dev asked for an estimate of what remains (the model's answer: roughly 40 to 50 increments
for the Scala generator, the drake parser not counted) and for what follows it. Dev then decided, in these words: "I don't
think I can afford the time to complete the remaining increments in #11, as I now need focus on higher short term priorities
that don't require programming language portability, or even a functioning domain rules editor. Can we cleanly pause the #11
work, and use the existing version of DRACO framework to create a domain ontology for a message data transformation service?"
THE PAUSE. #11 stays open and is PAUSED until Dev resumes it, as PON is suspended: no further increment is recommended under
it, and the `FormalSpellingOf` recommendation is preserved UNACCEPTED. The tree at cb2e9d7 is a complete stopping point —
committed, pushed, Dev's gate 1362 green, the baseline 1362 tests / 99 suites, the journal current through chapter 146.
WHERE IT STOPS: the drake surface is rendered and refused entirely by definitions; on the Scala side the type spelling
(`genscala.TypeSpellingOf`), the two tables (`scalatarget.Precedence`, `scalatarget.Symbols`) and the expression renderer
(`genscala.ValueSpellingOf`) are definitions, and everything else in `DracoGenerator` — formals and names, initializers,
bodies, codecs, sections, imports, dispatch — is hand-written and WORKS AS IT IS; the drake parser is hand-written. Nothing is
half-built. ONE LEFTOVER, observed and not fixed: the doc comment of the removed `scalaSymbols` sits orphaned above
`targetType` in DracoGenerator.scala, a comment only. THE NEW WORK IS NOT DONE HERE (Dev, the same day): "The DRACO framework has to exist as a read-only clone in the development environment. That environment will create a binary dependency for the target service development, and any updates or fixes to DRACO will occur in this environment. The target service development environment requires message domains be CUI (Controlled Unclassified Information) so the definitions cannot be developed in the open source environment." So the message domains are authored in a separate, CUI
environment against DRACO as a BINARY DEPENDENCY built from this repository; nothing about those messages is to be asked
for, described or recorded here, and this repository's part is the dependency and any fix to it. What that dependency must
be (its form, its version, a consumer rehearsal) is the open design point; nothing is accepted. It uses the framework as it stands — definitions authored in drake, the
existing generator, transform domains (source and target present in the domain aspect), the two-stage loader and the core
validation rules — and requires neither a second target nor the dreams Editor. Documentation only (record
`git-record-2026-12-01-1434`): no engine, definition, Scala or test change, no sbt, no tracker action. The journal is current through
chapter 146; uncovered is what follows Dev's "Journal first" of November 30. EgoActor and scripts/inspect-type.scala observed
only; activation and .dcon deferred; PON suspended.

**DRACO's own domain declarations ship with the framework: `DomainBuilder.canonical` (2026-12-02, Claude Code; no owning issue,
surfaced in conversation, none filed).** The first fix to the binary dependency. Dev settled its form on December 1: "the external
dependencies of DRACO itself are expected to be referenced directly by the service in it's own build, not supplied by files
included in the DRACO build" — a THIN jar, the consuming build declaring the third-party dependencies — and "when ready to do a
release, it will be named draco-0.1.0-beta.1, as an experimental beta pre-release release"; no release is prepared or accepted.
Dev accepted a CONSUMER REHEARSAL the same day: a stand-in transform domain with no sensitive content (an inbound and an outbound
message domain, a transform domain between them, two rules, one actor; 15 definitions), authored OUTSIDE the repository and taken
through `DrakeCLI parse` and `check`, `GeneratorCLI generate`, compilation, `TypeLoader`, `DomainBuilder.define` / `validate`
and a run, against a jar of the compiled classes with the dependency jars separate. It worked end to end: one JSON message
decoded, transformed by the rules and encoded, in a bare session and through the generated actor; a consumer definition whose name
the jar already holds refused at two roots. TWO FINDINGS, both in `DomainBuilder.load`. (1) The same simple name on both sides of
a transform (`Degrees` in the inbound and the outbound domain) is ambiguous bare and must be spelled in full — the existing
convention for a non-unique name (§6), not a defect. (2) THE GAP: a consumer's bodies name the framework's types, so the caller
must declare DRACO's own eighteen domains beside its own, and that list existed only in test code (`CanonicalScope`, and a second
copy in `DomainLoadingTest`), which is not in the jar. Dev accepted "Accepted, build it" on December 2. BUILT:
`DomainBuilder.canonical: Seq[TypeName]`, the eighteen in the order the tests listed them, beside `identities` and `load` — a
declaration, nothing scanned, the example domains under `domains` not listed — and the two test copies read it; a consumer writes
`DomainBuilder.load(DomainBuilder.canonical ++ own, bindings)`. No definition, JSON, generated Scala or behavior change; no test
added. MEASURED on the rehearsal's path, for the consuming build's dependency list: scala-library, circe core, generic and parser,
evrete core and dsl-java, pekko actor-typed and a logging backend at run time; scala-compiler and scala-reflect as soon as
`DomainBuilder` is touched (it reaches the generator); scala-swing, jline and circe-optics not needed; JeroMQ not determined.
NOT CHANGED: name resolution; `build.sbt`, the version, the dependency list, the release — later points, none accepted. Direct
run on a fresh overlay of the classes of Dev's gate at cb2e9d7 with the three files recompiled: 1362 tests / 100 suites including
discovery, zero failed, canceled, ignored, pending or aborted, green on its first run, every headline line identical to the direct
run of cb2e9d7; the rehearsal rerun on a thin jar carrying the change, reading the list from the jar: 22 domains, 178 derivations.
Dev's first full gate on 2026-12-02: 1362 tests, zero failed, canceled, ignored or pending, every headline identical to the gate of cb2e9d7, green on its first run; the baseline stays 1362 / 99. Dev then directed a handoff to a new Claude Code work session; DEVELOPMENT_HANDOFF.md and DEVELOPMENT_RESUME_PROMPT.md carry it. This commit also carries the pause documentation of December 1, the two editing
the same shared documents. THE JOURNAL was brought current through chapter 148 before the gate, Dev answering the gate question with "Journal first":
chapters 147–148 cover the session from the open turn of chapter 146 through this increment's direct run, from its original
record — 19 records, 9 completed exchanges, the answer itself the open turn, one compaction boundary with originals on both sides,
every record matched on uuid, timestamp and text hash, nothing in the range describing the CUI messages — with one extract and
audit under `draco-dev-journal/sources/` (`claude-2026-11-30-to-12-02-session-2-continued`); the markers advance to chapter 148,
each chapter's Status read against this file and README. EgoActor and scripts/inspect-type.scala observed only; activation and
.dcon deferred; PON suspended; #11 paused.

**The packaged jar carries draco.\* only (2026-12-02, Claude Code, the session that received the handoff above; no owning issue,
surfaced in conversation, none filed).** The handed-over commit was found committed and pushed as e11cd12. The first point on the
release's contents: `build.sbt` compiles the example tier into root, so the thin jar carried it — 247 entries under `domains/`, the
suspended `domains.pon` among them — in the top-level package where a consumer definition of the same name is refused as defined at
two roots. MEASURED before recommending: nothing under `src/main`, `src/mods/scala/draco` or `src/mods/resources/draco` refers to an
example type. Dev accepted "Accepted, build it". BUILT: one setting on root, `Compile / packageBin / mappings ~= …`, dropping
`domains` and everything under it from the packaged jar; compilation, tests and the assembled jar unaffected; no source, definition
or test change. EVIDENCE: a jar built by hand from the classes of Dev's gate at e11cd12 with `domains` left out (836 `draco`
entries, none under `domains/`); the consumer rehearsal rerun against it, every line as on December 2 but the one intended — the
consumer's own `domains.aerial.Position` now loads as its one root; direct run on the class directories of the morning's run, the
sources unchanged: 1362 tests / 100 suites including discovery, green, every headline as at e11cd12. The sbt setting itself was not run by the agent. Dev's full gate on 2026-12-03: 1362 tests, zero failed, canceled, ignored or pending, every headline identical to the direct run, green on its first run; Dev's `sbt package` the same day: 0 entries under `domains/`, 836 under `draco/` in `draco_2.13-2.0.0-alpha.6.jar`, as the hand-built jar; the baseline stays 1362 / 99. Record `git-record-2026-12-02-1406`. NOT CHANGED, none accepted: the version and jar name, the consuming
build's dependency list, the release and its workflow. OBSERVED, not acted on: `logback.xml` ships in the jar. The journal is
current through chapter 148; uncovered is what follows Dev's "Journal first" of December 2. EgoActor and
scripts/inspect-type.scala observed only; activation and .dcon deferred; PON suspended; #11 paused.

**The packaged jar carries no logging configuration (2026-12-03, Claude Code; no owning issue, surfaced in conversation, none
filed).** The next related point after 087aefd (committed and pushed by Dev on 2026-12-03, e11cd12..087aefd), whose record had
observed it. `src/main/resources/logback.xml` shipped at the root of the thin jar, where it competes with the consuming service's
own: logback warns that the resource occurs more than once and takes whichever comes first on the classpath. Dev accepted
"Accepted, build it". BUILT: the `packageBin` filter in `build.sbt` drops `logback.xml` as well; runs from class directories and
the assembled jar keep it, the tests use `logback-test.xml`; no source, definition or test change. EVIDENCE: a hand-built jar
without it (836 `draco` entries); the consumer rehearsal against it, every line as before; a logging probe in three arrangements —
the consumer's own `logback.xml` is the one found and used with no warning, and for contrast a jar still carrying the file ahead of
the consumer's draws logback's "occurs multiple times" warning and wins; direct run 1362 tests / 100 suites including discovery,
green, every headline identical to the December 2 run. ONE CONSEQUENCE, flagged: a consumer supplying NO logging configuration now
gets logback's default, DEBUG and above on the console, where the shipped file gave INFO. The sbt setting itself was not run by the
agent. Dev's full gate on 2026-12-03: 1362 tests, zero failed, canceled, ignored or pending, every headline identical to the direct run, green on its first run; Dev's `sbt package` the same day: 0 `logback.xml`, 0 under `domains/`, 836 under `draco/`; the baseline stays 1362 / 99.
Record `git-record-2026-12-03-1007`. NOT CHANGED, none accepted: the version and jar name, the consuming build's dependency list,
the release and its workflow. OBSERVED, not acted on: the jar's 39 entries under `org/` are older `org.nexonix` classes. The
journal is current through chapter 148; uncovered is what follows Dev's "Journal first" of December 2, this session included.
EgoActor and scripts/inspect-type.scala observed only; activation and .dcon deferred; PON suspended; #11 paused.

**The packaged jar's classes are draco.\* alone (2026-12-03, Claude Code; no owning issue, surfaced in conversation, none
filed).** The next related point after dfc57e1 (the logging configuration left out; committed and pushed by Dev on 2026-12-03,
087aefd..dfc57e1), whose record had observed it. MEASURED: the jar's 39 entries under `org/` come from nine source files under
`src/main/scala/org/nexonix` (354 lines: a hand-written rete engine and its example, an early `format.Value`, an `archon` package
object, three `*Main` stubs), and nothing under `src/main/scala/draco`, `src/mods`, the definitions or the tests uses them — the
tests under `src/test/scala/org/nexonix` share the package name only. Dev accepted "Accepted, build it". BUILT: the `packageBin`
filter in `build.sbt` drops `org` and everything under it as well; the sources stay, and compilation, tests and the assembled jar
are unaffected; no source, definition or test change. EVIDENCE: a hand-built jar without them (836 `draco` entries, `META-INF`,
`NullSourceContent`); the consumer rehearsal against it, every line as before; direct run 1362 tests / 100 suites including
discovery, green on its first run, every headline identical to the previous direct run. The sbt setting itself was not run by the
agent. Dev's full gate on 2026-12-03: 1362 tests, zero failed, canceled, ignored or pending, every headline identical to the direct run, green on its first run; Dev's `sbt package` the same day: 0 under `org/`, 0 `logback.xml`, 0 under `domains/`, 836 under `draco/`; the baseline stays 1362 / 99.
Record `git-record-2026-12-03-1035`. NOT CHANGED, none accepted: the nine source files (deleting them is Dev's decision); the
version and jar name; the consuming build's dependency list; the release and its workflow. OBSERVED, not acted on: the jar's one
other entry is the zero-byte `src/main/resources/NullSourceContent`, named by no source or definition; whether anything reads it
was not determined. The journal is current through chapter 148; uncovered is what follows Dev's "Journal first" of December 2,
this session included. EgoActor and scripts/inspect-type.scala observed only; activation and .dcon deferred; PON suspended; #11
paused.

**The two dead NullSourceContent resource files are removed (2026-12-03, Claude Code; no owning issue, surfaced in conversation,
none filed).** The next related point after 5502424 (the older org.nexonix classes left out; committed and pushed by Dev on
2026-12-03, dfc57e1..5502424), whose record had observed the entry. MEASURED: `src/main/resources/NullSourceContent` and
`src/test/resources/NullSourceContent` are zero-byte files from 60381a5 (September 2025), when a hand-written `SourceContent.scala`
read the file as a classpath resource; that code is gone, `SourceContent` being generated from its definition, and no source,
definition, script or build file names the file. Dev accepted "Accepted, build it" on deleting both rather than filtering the
entry. BUILT: the two files deleted; no source, definition, test or build change. Unlike the three packaging increments before it
this changes the tree, so the class directories and the assembled jar lose the entry too. EVIDENCE: a hand-built jar holding
`draco` (836) and `META-INF` alone; the consumer rehearsal against it, output identical by `diff`; direct run with both files
removed from the loader roots, 1362 tests / 100 suites including discovery, green on its first run, every headline identical to
the previous direct run. Dev's full gate on 2026-12-03: 1362 tests, zero failed, canceled, ignored or pending, every headline identical to the direct run, green on its first run; Dev's `sbt package` the same day: no `NullSourceContent`, 836 under `draco/`, 0 outside `draco/` and `META-INF/`; the baseline stays 1362 / 99. Record `git-record-2026-12-03-1052`. NOT CHANGED, none accepted: the nine `org.nexonix` source files; the
version and jar name; the consuming build's dependency list; the release and its workflow. The journal is current through chapter
148; uncovered is what follows Dev's "Journal first" of December 2, this session included. EgoActor and
scripts/inspect-type.scala observed only; activation and .dcon deferred; PON suspended; #11 paused.

**The consuming build's dependency list is written down, measured (2026-12-03, Claude Code; no owning issue, surfaced in
conversation, none filed).** The next related point after fae896f (the two dead NullSourceContent files removed; committed and
pushed by Dev on 2026-12-03, 5502424..fae896f), with the jar holding `draco/` and `META-INF` alone. Dev accepted "Accepted, build
it". MEASURED: `jdeps` over the jar of Dev's `sbt package` finds its classes referencing scala-library, scala-reflect,
scala-compiler, circe-core, circe-parser, evrete-core, pekko-actor-typed and jeromq, no other library, JeroMQ by the one class
`draco.service.zeromq.PairTextTransport`; the consumer rehearsal rerun on the first seven and their own transitive dependencies
(plus Pekko's test kit, which the rehearsal's driver uses) gives output identical to the full list, and fails at generation
without scala-compiler or scala-reflect. A CORRECTION to the December 2 paragraph above: circe-generic, evrete-dsl-java and a
logging backend are NOT needed on the rehearsal's path — that list was the classpath supplied, not a minimum. BUILT:
`GETTING_STARTED_TARGET_SCALA.md` §5 gains "Draco as a binary dependency" (the jar's contents, the list with versions, logging as
the consumer's, three consumer rules); README points to it. Documentation only: no build, source, definition or test change, no
sbt gate asked for; the baseline stays 1362 / 99 at fae896f. Record `git-record-2026-12-03-1445`. NOT CHANGED, none accepted:
trimming `libraryDependencies` in `build.sbt`; the nine `org.nexonix` source files; the version and jar name; the release and its
workflow. OBSERVED: `target/streams/runtime/dependencyClasspath/_global/streams/export` is stale (July, no JeroMQ); read the test
classpath export for a direct run's jars, as the procedure already does. The journal is current through chapter 148; uncovered is
what follows Dev's "Journal first" of December 2, this session included. EgoActor and scripts/inspect-type.scala observed only;
activation and .dcon deferred; PON suspended; #11 paused.

**The journal is current through chapter 152 (2026-12-03, Claude Code; Dev answered "Accepted, build it").** After b5d42a2 (the
dependency list; committed and pushed by Dev on 2026-12-03, fae896f..b5d42a2) the session, compacted once, recommended the journal
before anything further was built. Chapters 149–152 cover the range from the open turn of chapter 148 through Dev's acceptance of
this update, from TWO original session records — the close of session `92b66875-…` (the gate for `DomainBuilder.canonical`, the
handoff, e11cd12) and the whole of session `4589052c-…` to that point (087aefd, dfc57e1, 5502424, fae896f, b5d42a2): 39 records, 20
Dev messages and 19 final replies, 19 completed exchanges, the acceptance itself the open turn, two compaction boundaries with
originals on both sides of each, every record matched on uuid, timestamp and text hash; one extract and audit under
`draco-dev-journal/sources/` (`claude-2026-12-02-to-03-two-sessions`). Nothing in the range describes the CUI message domains. The
markers advance to chapter 152: each chapter's Status was read against this file and README, whose dated paragraphs already carry
every increment. ONE THING the originals show: Dev's first paste after the dependency-list increment repeated the previous commit's
output, and the reply caught it from `git log` before b5d42a2 was made. Documentation only (record `git-record-2026-12-03-1520`):
no build, source or test change, no sbt, no tracker action; the baseline stays 1362 / 99. Uncovered is what follows that
acceptance. Open, none accepted: trimming `libraryDependencies` in `build.sbt`; the nine `org.nexonix` source files; the version
and jar name; the release and its workflow. EgoActor and scripts/inspect-type.scala observed only; activation and .dcon deferred;
PON suspended; #11 paused.

**The build lists three libraries fewer: scala-swing, jline and evrete-dsl-java (2026-12-03, Claude Code; no owning issue, surfaced
in conversation, none filed).** The next related point after a106059 (journal chapters 149–152; committed and pushed by Dev on
2026-12-03, b5d42a2..a106059), and the first trim of the build's own list that the dependency-list record named. It matters to a
consumer only if its build takes DRACO through published metadata (a POM or ivy file) rather than as a bare jar file: every library
the build lists is then pulled into the consumer's build. MEASURED before recommending: no source under `src/main/scala`,
`src/mods/scala` (the scala-cli scripts included) or `src/test/scala` imports any of the three; the `jdeps` reading of b5d42a2
shows the packaged jar referencing none; the comment in `build.sbt` that jline was used by the REPL was stale (`draco.REPL` is a
generated companion). Dev accepted "Accepted, build it". BUILT: `build.sbt` loses the three declarations, their two version values
and their three rows in `libraryDependencies`, and the stale comment is replaced; `GETTING_STARTED_TARGET_SCALA.md` §5 says so. No
source, definition or test change. ONE FACT found while building: the jline the build declared (3.22.0) was never the one on the
classpath — `scala-compiler` brings jline 3.27.1 transitively, and still will; scala-swing and evrete-dsl-java leave the classpath.
EVIDENCE: direct run of every discovered suite with scala-swing, evrete-dsl-java and BOTH jline jars taken off the classpath (a
stronger removal than the build makes): 1362 tests / 100 suites including discovery, zero failed, canceled, ignored, pending or
aborted, green on its first run, every headline as at fae896f. The sbt build itself was not run by the agent; Dev's gate is the
full `sbt test`, then `sbt package`. The assembled jar loses scala-swing and evrete-dsl-java too. Dev's full gate on 2026-12-05: 1362 tests, zero failed, canceled, ignored or pending, every headline identical to the direct run, green on its first run, so sbt resolves the trimmed list and nothing relied on a transitive dependency of the two; Dev's `sbt package` the same day: 836 entries under `draco/`, 0 outside `draco/` and `META-INF/`; the baseline stays 1362 / 99. Record
`git-record-2026-12-03-1854`. NOT CHANGED, none accepted: the test kit and circe-optics to test scope; circe-generic (used by one
`org.nexonix` file) and the nine `org.nexonix` source files; the version and jar name; the release and its workflow. The journal is
current through chapter 152; uncovered is what follows Dev's acceptance of that update. EgoActor and scripts/inspect-type.scala
observed only; activation and .dcon deferred; PON suspended; #11 paused.

**The test kit and circe-optics are test-scope dependencies (2026-12-05, Claude Code; no owning issue, surfaced in conversation,
none filed).** The next related point after a12e098 (three unused libraries removed; committed and pushed by Dev on 2026-12-05,
a106059..a12e098). MEASURED before recommending: `pekko-actor-testkit-typed` is imported by four test files and `circe-optics`
(with monocle, which it brings) by one, and by no source under `src/main/scala` or `src/mods/scala`, the scala-cli scripts
included; the `jdeps` reading of b5d42a2 shows the packaged jar referencing neither. Dev accepted "Accepted, build it". BUILT: two
`% Test` markers in `build.sbt`'s `dependencies` block, as `scalaTest` carries; `GETTING_STARTED_TARGET_SCALA.md` §5 says so. No
source, definition or test change. The two leave what the build publishes as its dependencies and the assembled jar; the packaged
jar's classes are unchanged. EVIDENCE: direct run of every discovered suite on the compiled classes with the current test
classpath: 1362 tests / 100 suites including discovery, zero failed, canceled, ignored, pending or aborted, green on its first run,
every headline as at a12e098. It does NOT exercise the scope change — a direct run has one classpath — so that main and mods
compile without the two is shown by the import counts and proved only by Dev's gate: the full `sbt test`, then `sbt package`. Dev's full gate on 2026-12-06: 1362 tests, zero failed, canceled, ignored or pending, every headline identical to the direct run, green on its first run, so main and mods compile with the two in test scope; Dev's `sbt package` the same day: 836 entries under `draco/`, 0 outside `draco/` and `META-INF/`; the baseline stays 1362 / 99.
Record `git-record-2026-12-05-0032`. NOT CHANGED, none accepted: `logback-classic` (no source imports it; the tests and the
assembled CLI use it at run time); `circe-generic` and the nine `org.nexonix` source files; the version and jar name; the release
and its workflow. The journal is current through chapter 152; uncovered is what follows Dev's acceptance of that update. EgoActor
and scripts/inspect-type.scala observed only; activation and .dcon deferred; PON suspended; #11 paused.

**The older org.nexonix sources are deleted, and circe-generic leaves the build (2026-12-07, Claude Code; no owning issue, surfaced
in conversation, none filed).** The next related point after 89110f5 (the test kit and circe-optics to test scope; committed and
pushed by Dev on 2026-12-06, a12e098..89110f5). MEASURED before recommending: nine files, 354 lines, under
`src/main/scala/org/nexonix` (a hand-written rete engine and its example, an early `format.Value`, two empty package objects, four
empty `*Main` and test stubs), referred to by nothing under `src/main/scala/draco`, `src/mods` or the definitions and filtered out
of the packaged jar since 5502424; `circe-generic` imported by exactly one file in the tree, the empty `JsonMain` among them. A
CORRECTION to the paragraph of 5502424 above, which said the tests under `src/test/scala/org/nexonix` share the package name
only: one, `TestRete`, names the old engine's `Fact` type in a helper, its test body entirely commented out, asserting nothing;
the other eight use `draco.*` alone. Dev accepted "Accepted, build it". BUILT: the nine sources and `TestRete.scala` deleted;
`build.sbt` loses `circe-generic` (declaration and row) and the `org` clause of the `packageBin` filter, which has nothing left to
drop; the Scala guide §5 and README say so. No definition or generated Scala change. THE BASELINE MOVES by the one empty test and
its suite: 1361 tests / 98 suites. EVIDENCE: direct run of every discovered suite with the 31 old class files, `TestRete`'s class
and the `circe-generic` jar taken off the classpath: 1361 tests / 99 suites including discovery, zero failed, canceled, ignored,
pending or aborted, green on its first run, every headline as at 89110f5; the tree afterwards held the intended changes only. It
removes classes rather than recompiling, so that the remaining sources COMPILE without the ten files and the library is proved
only by Dev's gate: the full `sbt test`, then `sbt package`; whether another library needs `shapeless`, which `circe-generic`
brought, was not determined and is resolved by sbt there. The packaged jar is expected unchanged (836 under `draco/`); the
assembled jar loses the old classes and `circe-generic`. Dev's full gate on 2026-12-07: 1361 tests, zero failed, canceled, ignored or pending, every headline identical to the direct run, green on its first run, so everything compiles without the ten files and the library; Dev's `sbt package` the same day: 836 entries under `draco/`, 0 outside `draco/` and `META-INF/`; the baseline is 1361 / 98 (§1). Record `git-record-2026-12-07-0857`. NOT CHANGED, none accepted:
`logback-classic`'s scope; the version and jar name; the release and its workflow. The journal is current through chapter 152;
uncovered is what follows Dev's acceptance of that update. EgoActor and scripts/inspect-type.scala observed only; activation and
.dcon deferred; PON suspended; #11 paused.

**The release workflow attaches the thin jar (2026-12-07, Claude Code; no owning issue, surfaced in conversation, none filed).** The
next related point after 30544b3 (the older org.nexonix sources deleted, circe-generic out of the build; committed and pushed by
Dev on 2026-12-07, 89110f5..30544b3). MEASURED: `.github/workflows/release.yml` ran `sbt test` and `sbt assembly` on a `v*` tag and
attached `target/scala-2.13/draco-*.jar` — the assembled jar alone, every third-party library inside; the thin jar Dev chose as the
binary dependency on December 1 (`draco_2.13-<version>.jar`) was neither built nor matched by the pattern. Dev accepted "Accepted,
build it". BUILT: three changes to the workflow — an `sbt package` step after the assembly; a step that fails the release when the
thin jar is missing, holds nothing under `draco/`, or holds any entry outside `draco/` and `META-INF/` (the listing Dev has run by
hand since 087aefd); both jars attached. `GETTING_STARTED_TARGET_SCALA.md` §5 says which of the two a consuming build takes. No
build, source, definition or test change; NO RELEASE IS CUT — the workflow runs only when a tag is pushed, and the version and the
release remain Dev's to call. EVIDENCE, and its limit: the file parses as YAML with the ten steps in order; the new check's script,
run locally under the workflow's shell options against the thin jar of Dev's `sbt package`, passes (836 under `draco/`, 0 outside),
fails on a copy with one stray `domains/` entry added, and fails when the jar is absent. The workflow itself cannot be run here: it
is first proved at a release. No sbt gate asked for; the baseline stays 1361 / 98 at 30544b3. Record `git-record-2026-12-07-1006`.
OBSERVED, not acted on: under a version `0.1.0-beta.1` the two attached files would be `draco-0.1.0-beta.1.jar` (assembled) and
`draco_2.13-0.1.0-beta.1.jar` (thin), so the name Dev gave the release is the assembled jar's file name — part of the open point on
the version and jar name. NOT CHANGED, none accepted: `logback-classic`'s scope; the version and jar name; the release itself. The
journal is current through chapter 152; uncovered is what follows Dev's acceptance of that update. EgoActor and
scripts/inspect-type.scala observed only; activation and .dcon deferred; PON suspended; #11 paused.

**The thin jar is built in a clone, not released; the workflow's attachment is withdrawn (2026-12-07, Claude Code; Dev's
correction; no owning issue, none filed).** After f9bd050 (the release workflow building, checking and attaching the thin jar;
committed and pushed by Dev on 2026-12-07, 30544b3..f9bd050) the session recommended a naming decision for the two release files,
and Dev answered: "The thin jar is intended to be created in a draoo clone in the service developers user environment, not be
supplied as part of the release on GitHub." (verbatim; "draoo" is draco). So f9bd050's attachment rested on the model's
assumption that the release delivers the dependency, which Dev had not said; the naming recommendation was withdrawn with it.
Dev accepted "Accepted, build it" on the correction recommended: stop attaching, keep the build-and-check. BUILT:
`.github/workflows/release.yml` attaches `target/scala-2.13/draco-*.jar` alone again, the assembled jar; the `sbt package` step and
the contents check stay as verification, so a clone at a release tag yields a clean thin jar; `GETTING_STARTED_TARGET_SCALA.md` §5
says the dependency is obtained by `sbt package` in a read-only clone and that a release does not supply it. No build, source,
definition or test change; no release cut. EVIDENCE, and its limit: the file parses as YAML, ten steps in order, `files` the one
pattern, which does not match the thin jar's name; the check's script is unchanged from the one run locally for f9bd050. The
workflow itself is first proved at a release. No sbt gate asked for; the baseline stays 1361 / 98. Record
`git-record-2026-12-07-1036`. WHAT THIS SETTLES for later points: nothing about the dependency goes through published artifacts or
metadata — what matters is that `sbt package` in a clean clone at a given commit yields the right jar, which the jar's name then
stamps with `build.sbt`'s version. NOT CHANGED, none accepted: `logback-classic`'s scope; the version in `build.sbt`; the release
itself. The journal is current through chapter 152; uncovered is what follows Dev's acceptance of that update. EgoActor and
scripts/inspect-type.scala observed only; activation and .dcon deferred; PON suspended; #11 paused.

**The dependency's build is rehearsed in a fresh clone and its steps written down (2026-12-07, Claude Code; no owning issue, none
filed).** The next related point after 971faa7 (Dev's correction: the thin jar is built in a clone, not released; committed and
pushed by Dev on 2026-12-07, f9bd050..971faa7). With the dependency defined as what `sbt package` yields in a clean clone, every
package run so far had been in Dev's working tree. MEASURED before recommending, without sbt: a scratch clone at 971faa7 compared
with the working tree over `build.sbt`, `project/`, `src/main`, the mods sources and resources and `src/test` lacks nothing the
build reads — the differences are seven empty directories, sbt's own `project/project` and `project/target`, and CRLF line endings
in the working copies of two test files (`org/nexonix/actors/ChatRoom.scala`, `HelloWorld.scala`); the ignored `src/generated` (31
old generator outputs) is not compiled. Dev accepted "Accepted, build it". THE REHEARSAL, run by Dev: `git clone` from GitHub into
a temporary directory, HEAD 971faa7, `sbt package` there: success, 836 entries under `draco/`, 0 outside `draco/` and `META-INF/`,
and the sorted entry list identical to the working tree's jar (0 differing lines). BUILT: `GETTING_STARTED_TARGET_SCALA.md` §5 gains
"Building it" — the clone-and-package line, checking out the commit or tag first, where the jar lands, that the jar's name carries
`build.sbt`'s version so two commits under one version share a name, that `sbt test` is optional for a consumer. Documentation
only; no sbt gate asked for; the baseline stays 1361 / 98. LIMITS, stated in the guide: Dev's machine held sbt's downloaded plugins
and libraries, so a first build without them, which needs network access, was not tested; the comparison is of entry NAMES, not
bytes. OBSERVED, not inspected: the clone's compile reported "one warning found". Record `git-record-2026-12-07-1050`. NOT CHANGED,
none accepted: `logback-classic`'s scope; the version in `build.sbt`; the release itself. The journal is current through chapter
152; uncovered is what follows Dev's acceptance of that update. EgoActor and scripts/inspect-type.scala observed only; activation
and .dcon deferred; PON suspended; #11 paused.

**The journal is current through chapter 155 (2026-12-07, Claude Code; Dev answered "Accepted, build it").** After 9fb859f (the
dependency's build rehearsed in a fresh clone; committed and pushed by Dev on 2026-12-07, 971faa7..9fb859f) the session, compacted
twice since chapter 152, recommended the journal before anything further was built. Chapters 153–155 cover the range from the open
turn of chapter 152 through Dev's acceptance of this update, from the original record of session `4589052c-…`: 41 records, 21
Dev-side (10 assertive, 11 responsive) and 20 final replies, 20 completed exchanges, the acceptance itself the open turn, two
compaction boundaries with originals on both sides of each, every record matched on uuid, timestamp and text hash; one extract and
audit under `draco-dev-journal/sources/` (`claude-2026-12-03-to-07-session-continued`). Seven commits are covered: a106059, a12e098,
89110f5, 30544b3, f9bd050, 971faa7, 9fb859f. Nothing in the range describes the CUI message domains. The markers advance to chapter
155: each chapter's Status was read against this file and README, whose dated paragraphs already carry every increment. TWO THINGS
the originals show: one user-role record is not a message Dev wrote — the app's delivery of the commit block for 30544b3, run by an
unintended click on Run, which Dev explained in the next message; and Dev's correction of December 7 is typed, not a button, and
reads "draoo" for draco. Documentation only (record `git-record-2026-12-07-1103`): no build, source, test or workflow change, no
sbt, no tracker action; the baseline stays 1361 / 98. Uncovered is what follows that acceptance. Open, none accepted: the version in
`build.sbt`, which names the locally built jar; `logback-classic`'s scope; the release itself. EgoActor and
scripts/inspect-type.scala observed only; activation and .dcon deferred; PON suspended; #11 paused.

**The build version is 0.1.0-beta.1-SNAPSHOT (2026-12-08, Claude Code; no owning issue, surfaced in conversation, none filed).**
The next related point after 7b3c63f (journal chapters 153–155; committed and pushed by Dev on 2026-12-08, 9fb859f..7b3c63f).
MEASURED: `build.sbt` still read `2.0.0-alpha.6`, the release of August 17, so a clone at HEAD built a thin jar with the name a
clone at the August tag would build; since Dev's decision of December 7 the dependency is what `sbt package` yields in a clone, and
the version is the one label that jar carries. No source reads the build version; the build reads it once, for the assembled jar's
name. Dev accepted "Accepted, build it" on `0.1.0-beta.1-SNAPSHOT` — a build on the way to the release Dev named on December 1, not
that release — with the flag that the number sorts below `2.0.0-alpha.6`. REJECTED: plain `0.1.0-beta.1` now, every commit before
the tag then building a jar with the release's exact name. BUILT: line 2 of `build.sbt`; README's version sentence; the Scala guide
§5 (the jar name a clone of `main` yields, and recording the commit beside the jar). The thin jar is
`draco_2.13-0.1.0-beta.1-SNAPSHOT.jar`, the assembled one `draco-0.1.0-beta.1-SNAPSHOT.jar`. No source, definition, test or
workflow change; NO RELEASE IS CUT. ONE CONSEQUENCE: the release workflow refuses a tag that does not equal this line, so the
suffix comes off in the commit that is tagged. EVIDENCE, and its limit: direct run of every discovered suite on the compiled
classes, 1361 tests / 99 suites including discovery, zero failed, canceled, ignored, pending or aborted, green on its first run,
every headline as at 30544b3; a direct run does not read `build.sbt`, so that sbt accepts the version and names the jar as stated
is proved only by Dev's gate: the full `sbt test`, then `sbt package`. Dev's full gate on 2026-12-09: 1361 tests, zero failed, canceled, ignored or pending, every headline identical to the direct run, green on its first run; Dev's `sbt package` the same day: `target/scala-2.13/draco_2.13-0.1.0-beta.1-SNAPSHOT.jar`, 836 entries under `draco/`, 0 outside `draco/` and `META-INF/`. The baseline stays 1361 / 98. Record
`git-record-2026-12-08-1303`. NOT CHANGED, none accepted: `logback-classic`'s scope; the release itself. The journal is current
through chapter 155; uncovered is what follows Dev's acceptance of that update. EgoActor and scripts/inspect-type.scala observed
only; activation and .dcon deferred; PON suspended; #11 paused.

**The packaged jar's manifest names the commit it was built from (2026-12-09, Claude Code; no owning issue, surfaced in conversation,
none filed).** The next related point after 05a3717 (the build version; committed and pushed by Dev on 2026-12-09, 7b3c63f..05a3717).
MEASURED: every commit until the release builds a thin jar of one name, and the manifest of the jar Dev packaged on December 9
carried title, version, vendor and main class and nothing identifying the commit. Dev accepted "Accepted, build it". BUILT:
`build.sbt` gains a top-level `packagedCommit(base)` (the full hash of HEAD by `git rev-parse`, `-dirty` appended when a tracked
file differs, `unknown` when git cannot answer) and one setting on root, `Compile / packageBin / packageOptions +=
Package.ManifestAttributes("Draco-Commit" -> …)`; the Scala guide §5 says how to read it (`unzip -p <jar> META-INF/MANIFEST.MF`).
No timestamp, on purpose: two builds of one commit agree. No source, definition, test or workflow change; no release cut.
EVIDENCE, and its limit: the helper compiled with the project's scalac and run outside sbt gives the hash with `-dirty` in the
project directory and `unknown` outside a clone; direct run 1361 tests / 99 suites including discovery, green on its first run,
every headline line identical to the run of December 8. The agent did not run sbt: that the setting loads, that the line reaches
the manifest and that sbt repackages when only the commit changes are proved by Dev's gate, the full `sbt test`, then `sbt package`
and the manifest. Dev's full gate on 2026-12-09: 1361 tests, zero failed, canceled, ignored or pending, every headline identical to the direct run, green on its first run; Dev's `sbt package` the same day: the manifest carries `Draco-Commit: 05a371701631f66cceb1b2de210b68d6cda404bb-dirty` (the tree held this uncommitted change), 836 entries under `draco/`, 0 outside `draco/` and `META-INF/`. Still to show after the commit: a package run on the clean tree replacing the line with the new hash. NOT DETERMINED: whether the assembled jar's manifest takes the line too. The baseline stays 1361 / 98. Record
`git-record-2026-12-09-1037`. NOT CHANGED, none accepted: `logback-classic`'s scope; the release itself. The journal is current
through chapter 155; uncovered is what follows Dev's acceptance of that update. EgoActor and scripts/inspect-type.scala observed
only; activation and .dcon deferred; PON suspended; #11 paused.

**The journal is current through chapter 156 (2026-12-09, Claude Code; Dev answered "Accepted, build it").** After 31b773a (the
commit in the manifest; committed and pushed by Dev on 2026-12-09, 05a3717..31b773a) Dev ran `sbt package` on the clean tree: the
manifest read `Draco-Commit: 31b773a6c8c41cd8a5e3decd3e709a14a8a73715`, equal to HEAD with no `-dirty` — so sbt repackages when
only the commit changes, the one point the record of 31b773a left to show. The session, compacted once since chapter 155, then
recommended the journal. Chapter 156 covers the range from the open turn of chapter 155 through Dev's acceptance of this update,
from the original record of session `4589052c-…`: 17 records, 9 Dev-side (5 assertive, 4 responsive) and 8 final replies, 8
completed exchanges, the acceptance itself the open turn, one compaction boundary with originals on both sides, every record
matched on uuid, timestamp and text hash; one extract and audit under `draco-dev-journal/sources/`
(`claude-2026-12-07-to-09-session-continued`). Three commits are covered: 7b3c63f, 05a3717, 31b773a. Nothing in the range
describes the CUI message domains. The markers advance to chapter 156: the chapter's Status was read against this file and README,
whose dated paragraphs already carry both increments. ONE THING the originals show: the compaction summary said the closing
message for the previous journal update was unwritten, while the original record holds it — why a summary is never quoted.
Documentation only (record `git-record-2026-12-09-1147`): no build, source, test or workflow change, no sbt, no tracker action;
the baseline stays 1361 / 98. Uncovered is what follows that acceptance. THE DEPENDENCY THREAD has nothing further recommended:
the jar carries `draco/` only, its libraries are listed, it is built in a clone, its name carries the pre-release version and its
manifest names its commit. Open, none accepted, both Dev's to call: the release itself; `logback-classic`'s scope. EgoActor and
scripts/inspect-type.scala observed only; activation and .dcon deferred; PON suspended; #11 paused.

**Ontology validation is rehearsed from a consumer against the thin jar (2026-12-09, Claude Code; no owning issue, surfaced in
conversation, none filed).** The next related point after 341f5e1 (journal chapter 156; committed and pushed by Dev on 2026-12-09,
31b773a..341f5e1), and the one item the consumer rehearsal of December 2 had named as not yet rehearsed: the core rules over a
`DomainOntology` composed from a consumer's domains. Dev accepted "Accepted, build it". THE REHEARSAL, outside the repository and
with no sensitive content: a stand-in of three domains (`relay.inbound.Inbound` with two types, `relay.outbound.Outbound` with one,
the transform domain `relay.transform.Relay` with source, target and two rules; 8 definitions), authored in drake and parsed with
the jar's own `DrakeCLI` (`check` clean), against the thin jar of Dev's package run on the clean tree (`Draco-Commit` 31b773a) and
the libraries of the Scala guide's table with their own transitive dependencies, no others; a 40-line driver compiled against the
jar calls `DomainBuilder.load(DomainBuilder.canonical ++ own, HostBindings.vocabulary)`, registers Completeness, SelfDeclaration,
DerivationResolvable, Uniqueness, FactDisjointness and CollectProblems in one knowledge and inserts the domains, every definition
and the ontology, as the Editor does. RESULTS: clean — 21 domains, 169 definitions, 171 derivations, 0 problems, each consumer
domain depending on Draco. Five planted faults, each in a copy of the stand-in, each refused by name: a parent nothing defines, by
the LOADER (`Unknown type 'relay.outbound.Envelope' in the supplied ontology and bindings`), before any rule; a listed member with
no definition, by Completeness; a second domain listing a member another owns, by Uniqueness; two rules of one domain declaring a
type and its parent as facts, by FactDisjointness, naming the pair; a member whose cross-domain parent's domain is removed with
`excluding`, by DerivationResolvable. NO GAP FOUND; nothing in the framework changed. THREE OBSERVATIONS, none acted on: through
`load` a dangling parent never reaches DerivationResolvable, strict resolution refusing it first — the rule judges an ontology
composed or changed afterwards; Uniqueness reports a duplicated identity once per owning domain, the definition being a fact in
each owner's dictionary, so the same message appears twice; and the jar offers no single operation for this judgment — only the
dreams Editor fires the six rules, so a consumer writes the session itself (about fifteen lines). A FOURTH, a consequence for a
transform: an outbound type deriving from an inbound type is refused in the transform between them, whose rules declare both as
facts. BUILT: `GETTING_STARTED_TARGET_SCALA.md` §5 gains "Validating a consumer ontology" (the steps, the five refusals, the two
consequences). Documentation only (record `git-record-2026-12-09-1919`): no build, source, definition or test change, no sbt gate
asked for; the baseline stays 1361 / 98. LIMITS: the stand-in is small and its types are plain records and two rules — no actor,
no parameterized type, no codec payload; the driver is temporary, in the session scratchpad, and its essential lines are what the
guide carries. NOT CHANGED, none accepted: a validation operation in `DomainBuilder`; the release itself; `logback-classic`'s
scope. The journal is current through chapter 156; uncovered is what follows Dev's acceptance of that update. EgoActor and
scripts/inspect-type.scala observed only; activation and .dcon deferred; PON suspended; #11 paused.

**The judgment of a whole ontology is a definition: `draco.ProblemsOf`; a definition outside the Scala domains spells no
`scala.` name (2026-12-10, Claude Code; no owning issue, surfaced in conversation, none filed).** The next related point after
b33a47a (the validation rehearsal; committed and pushed by Dev on 2026-12-10, 341f5e1..b33a47a), whose record had observed that
the jar offers no single operation for the six-rule judgment. THE RECOMMENDATION CHANGED TWICE on Dev's words. First recommended:
a hand-written `DomainBuilder.problems(ontology)` in mods. Dev asked: "Is there something we can do within the type definition
scope that would allow us to generate the Scala code you propose rather than write it directly?" — and the hand-written form was
withdrawn for a definition, the Editor's `dyn judge` global of 2026-10-14 (f4336a4) being the precedent. Dev then said: "I would
suggest that any referenced type name that contains the term "scala", should be a definition in the GenScala (or is it ScalaGen?)
domain." Read back as: no definition outside the Scala domains spells a `scala.…` name; the Scala spelling belongs to a Scala
domain's definition — recommended in `scalatarget.Symbols` (target vocabulary) rather than `genscala` (transforms), and Dev
accepted "Accepted, build it". BUILT, nothing written by hand but the surfaces and the tests: `scalatarget.Symbols` gains a
seventh row, `empty` — a new, empty `+` collection, Scala `scala.collection.mutable.ArrayBuffer()` — declared in drake.dlt
SYMBOLS; `draco.ProblemsOf`, one new trio listed by Draco, carries the one global `dyn problems [Problem]` with `par ontology
DomainOntology`: a knowledge of its own, the six registrations (`Completeness.ruleType.pattern(rules)` … `CollectProblems`), the
definitions of every domain, `fix found [Problem]+ empty()`, a CONTINUOUS session with `problems` set, the domains, definitions
and ontology inserted, fired, closed, `found.toSeq` returned. JSON is `DrakeCLI parse` of each surface and Scala `GeneratorCLI
generate` of each JSON, the §6 order followed (Symbols compiled before ProblemsOf was generated), all three trios stable;
`DrakeCLI check` reads drift 0 over main and mods. THE THREE POINTS flagged unprobed all held on the first generation: a bodied
global `dyn` on a plain type keeps its effect lines in order; rule registration works inside a method body; HostTextTest passes
(21 leaves in the 11 named seams, 0 outside). No engine change. WHAT THE RULE DOES NOT YET COVER, measured and left: ten `scala.…`
spellings in seven other definitions (ArrayBuffer 4 in Editor and Initialization; `scala.io.Source` 4 in CLI, SourceContent,
TypeLoader; `scala.util.Try` in DefinitionPath; `NonFatal` in TransformBinding), and `org.evrete.api.ActivationMode.CONTINUOUS`,
which ProblemsOf names as Draco and Editor do — Dev's rule says "scala". NOT CHANGED: the Editor, which still carries its own
session; the six rules; `DomainBuilder.validate`; Uniqueness's once-per-owner repeat. `ProblemsOfTest` (5) is the 99th suite: the
trio and its scala-free surface; DRACO's eighteen domains loaded in two stages judged quiet, twice; an unauthored member and a
dangling parent; a doubly owned member and related fact types; a domain that does not self-declare, the ontology unchanged.
SymbolsTest restated for seven rows. One corpus type added: parse scope 138 + 73, surface losses 0 across 211 types, 138 aspect
sections, GenDrake 136 of 136; no new grep line. Direct run: 1371 tests / 100 suites including discovery, zero failed, canceled,
ignored, pending or aborted, green on its first run; the ten new tests are ProblemsOfTest's five and the five per-type gates;
the tree afterwards held the intended changes only. THE CONSUMER REHEARSAL rerun against a jar of the changed classes, its
driver now two lines (`ProblemsOf.problems(DomainBuilder.load(...))`): clean 0 problems, and the loader, Completeness,
Uniqueness (twice) and FactDisjointness refusals exactly as on December 9. Dev's first full gate on 2026-12-10: 1371 tests, zero failed, canceled, ignored or pending, every headline identical to the
direct run, green on its first run; Dev's `sbt package` the same day: 840 entries under `draco/` (836 and the definition's four),
0 outside `draco/` and `META-INF/` — the agent had predicted 842, a miscount; the baseline is 1371 / 99 (§1). Record `git-record-2026-12-10-1515`. OPEN, none accepted: re-authoring the four existing `ArrayBuffer()` sites onto
`empty()`; the other six `scala.` spellings, each a seam decision; the Editor calling ProblemsOf; and the larger question Dev
raised, how dreams should serve AI-assisted users now that drake is the authoring path — not discussed yet. The journal is
current through chapter 156. EgoActor and scripts/inspect-type.scala observed only; activation and .dcon deferred; PON
suspended; #11 paused.

**The mutable-collection constructor is spelled in `scalatarget.Symbols` alone (2026-12-10, Claude Code; no owning issue, none
filed).** The next related point after 9b020ff (`draco.ProblemsOf` and the symbol `empty`; committed and pushed by Dev on
2026-12-10, b33a47a..9b020ff), applying Dev's rule of that day — no definition outside the Scala domains spells a `scala.…`
name — to the one spelling the new symbol already covers. Dev accepted "Accepted, build it". MEASURED: four values, all in the
staged dreams definitions: `Initialization` (`responses`), `editor/Editor` (`problems`, `responses`) and
`editor/TransformBinding` (`received`) — a CORRECTION to the paragraph above, which placed all four in Editor and
Initialization. BUILT: each is `empty()`; three surfaces edited, their JSON `DrakeCLI parse` of them (one leaf each,
`"scala.collection.mutable.ArrayBuffer"` to `"empty"`), and the Scala `GeneratorCLI generate` produces is byte-identical to
the three committed files, so no Scala file changes. `DrakeCLI check` reads drift 0 over mods. No engine, test or corpus-type
change. Direct run: 1371 tests / 100 suites including discovery, zero failed, canceled, ignored, pending or aborted, green on
its first run, every headline line identical to the direct run of 9b020ff; the tree afterwards held the six intended files
only. Dev's first full gate on 2026-12-10: 1371 tests, zero failed, canceled, ignored or pending, every headline identical to
the direct run, green on its first run; the baseline stays 1371 / 99. Record `git-record-2026-12-10-1554`. WHAT REMAINS of
the rule, none accepted, each a seam decision: `scala.io.Source` four times (CLI, SourceContent, TypeLoader),
`scala.util.Try` (DefinitionPath), `scala.util.control.NonFatal` (TransformBinding); and no test asserts the rule yet. Also
open: `ActivationMode.CONTINUOUS`; the Editor calling ProblemsOf; Dev's question on how dreams should serve AI-assisted users.
The journal is current through chapter 156. EgoActor and scripts/inspect-type.scala observed only; activation and .dcon
deferred; PON suspended; #11 paused.

**The journal is current through chapter 158 (2026-12-10, Claude Code; Dev answered "Accepted, build it").** After e8ef07f (the
four `ArrayBuffer()` values authored `empty()`; committed and pushed by Dev on 2026-12-10, 9b020ff..e8ef07f) the session,
compacted twice since chapter 156, recommended the journal before anything further was built. Chapters 157–158 cover the range
from the open turn of chapter 156 through Dev's acceptance of this update, from the original record of session `4589052c-…`: 25
records, 13 Dev-side (7 assertive, 6 responsive) and 12 final replies, 12 completed exchanges, the acceptance itself the open
turn, two compaction boundaries with originals on both sides of each, every record matched on uuid, timestamp and text hash; one
extract and audit under `draco-dev-journal/sources/` (`claude-2026-12-09-to-10-session-continued`). Four commits are covered: 341f5e1, b33a47a, 9b020ff, e8ef07f.
Nothing in the range describes the CUI message domains; the rehearsal's stand-in domains were invented for it. The markers
advance to chapter 158: each chapter's Status was read against this file and README, whose dated paragraphs already carry every
increment. WHAT THE ORIGINALS HOLD that no summary does: Dev's two TYPED messages of December 10 — the question whether the
proposed Scala could be generated within the type-definition scope, with the remark that dreams predates drake and AI-assisted
development, and the rule for names containing "scala" — each sent in place of a button; and, again, a summary saying a closing
message was unwritten while the record holds it. Documentation only (record `git-record-2026-12-10-1617`): no build, source, definition
or test change, no sbt, no tracker action; the baseline stays 1371 / 99. Uncovered is what follows that acceptance. Open, none
accepted: the six other `scala.` spellings; a test asserting the rule; `ActivationMode.CONTINUOUS`; the Editor calling
ProblemsOf; Dev's question on how dreams should serve AI-assisted users; the release; `logback-classic`'s scope. EgoActor and
scripts/inspect-type.scala observed only; activation and .dcon deferred; PON suspended; #11 paused.

**Beta first; the guides author in drake (2026-12-10, Claude Code; no owning issue, surfaced in conversation, none filed).**
The next point after ee6c7f7 (journal chapters 157–158; committed and pushed by Dev on 2026-12-10, e8ef07f..ee6c7f7): Dev's
question of that day, how dreams should be used by AI-assisted users. The model's reading — the file-and-CLI route as an
AI-assisted user's primary path, the Editor a second client — was CORRECTED by Dev: "The drake language is linguistic support
for human users to incrementally add definitions to domains and domains to ontologies. As each increment is added there is the
opportunity for the domain rules to fire  to yield guidance for what the next increment should be: creation, read, update or
deletion. This can work the same for an AI model representing the user or assisting along side the user." Invited to give a
reason why a model should not use the same service a human would, beyond dreams being incomplete, the model had none. So drake
and dreams are NOT two paths: drake is how an increment is written, the dreams service is where it is judged against a held
ontology and where the rules answer, and a person and a model are the same kind of user. OBSERVED: the rules answer with
refusals (Problems) only today. Dev then asked whether to complete dreams first or supply the beta first; recommended the beta,
and Dev decided: "Accepted, beta first". COMPLETING DREAMS (guidance beyond Problems) FOLLOWS THE BETA; nothing under it is
recommended until then. MEASURED before the release: it needs a notes file (`release-notes-v0.1.0-beta.1.md`), the
`[Unreleased]` changelog block made the release's, and `-SNAPSHOT` off `build.sbt` in the tagged commit — none done or accepted;
and the Scala guide still told a new user to author JSON by hand. Dev accepted "Accepted, build it" on correcting that first.
BUILT, documentation only: section 0 of the three target guides is drake-first; the Scala guide's section 4 walkthrough is
rewritten as REHEARSED on a scratch copy with the compiled classes (`Celsius.drake` parsed gives exactly the JSON the guide
used to have written by hand; registration in `Base.drake`; `verify` 10 names in sync; `DrakeCLI check` drift 0), its command
table corrected, and section 5 states the interim — the file-and-CLI route with `ProblemsOf` is what the beta offers for a
person and a model alike and is not the design; the dreams service is, and is not complete. TWO ERRORS the rehearsal found in
the old walkthrough: the tools take file paths, and `verify` checks a DOMAIN's member list, exiting 2 on a type's JSON. LIMITS:
run from class directories, not through `bin/draco-gen` and the assembled jar; the walkthrough's `sbt test` not run. No source,
definition, test or build change, no sbt gate asked for; the baseline stays 1371 / 99. Record `git-record-2026-12-10-1858`.
Open, none accepted: the release steps; the six other `scala.` spellings and a test of the rule;
`ActivationMode.CONTINUOUS`; the Editor calling ProblemsOf; `logback-classic`'s scope. The journal is current through chapter
158. EgoActor and scripts/inspect-type.scala observed only; activation and .dcon deferred; PON suspended; #11 paused.

**The release notes for 0.1.0-beta.1 are written (2026-12-13, Claude Code; no owning issue, none filed).** The next point after
5060e5b (the guides authoring in drake; committed and pushed by Dev on 2026-12-10, ee6c7f7..5060e5b), the first release step
under "beta first". MEASURED: 198 commits since v2.0.0-alpha.6, an `[Unreleased]` block of about 1,200 lines, no notes file
(the workflow refuses a tag without one), `build.sbt` at `0.1.0-beta.1-SNAPSHOT`. Dev accepted "Accepted, build it" on writing
the notes as their own commit, so they can be read and corrected on the tree before anything is tagged. BUILT:
`draco-git-record/release-notes-v0.1.0-beta.1.md`, 104 lines in the alpha.6 form — five highlights (drake as the authoring
path; the surface written and refused by definitions; scoped names, two-stage loading and `uses`; the ontology and
`ProblemsOf`; the thin-jar dependency), further changes, known limitations (experimental, one target, dreams not complete, the
Scala generator mostly hand-written, no activation). It says why the number sorts below 2.0.0-alpha.6 only in Dev's own terms
(an experimental beta pre-release); a reason the first draft invented was removed. Nothing in it concerns the consuming
service. Documentation only, no sbt gate; the baseline stays 1371 / 99; NO RELEASE IS CUT. Record
`git-record-2026-12-13-1624`. THE SECOND STEP, not accepted: `-SNAPSHOT` off `build.sbt`, `[Unreleased]` made the dated
release block, the notes' coverage line finalized, the journal brought current, Dev's gate, the tag and its push. The journal
is current through chapter 158. EgoActor and scripts/inspect-type.scala observed only; activation and .dcon deferred; PON
suspended; #11 paused; completing dreams follows the beta.

**The journal is current through chapter 160 (2026-12-13, Claude Code; Dev answered "Accepted, build it").** After c3e8e6a (the
release notes; committed and pushed by Dev on 2026-12-13, 5060e5b..c3e8e6a) the journal was recommended ahead of the release
commit, so that the tagged commit changes only what the release needs. Chapters 159–160 cover the range from the open turn of
chapter 158 through Dev's acceptance of this update, from the original record of session `4589052c-…`: 19 records, 10 Dev-side
(7 assertive, 3 responsive) and 9 final replies, 9 completed exchanges, the acceptance itself the open turn, two compaction
boundaries with originals on both sides of each, every record matched on uuid, timestamp and text hash; one extract and audit
under `draco-dev-journal/sources/` (`claude-2026-12-10-to-13-session-continued`). Three commits are covered: ee6c7f7, 5060e5b,
c3e8e6a. Nothing in the range describes the CUI message domains. The markers advance to chapter 160: each chapter's Status was
read against this file and README, whose dated paragraphs already carry both increments. WHAT THE ORIGINALS HOLD that no
summary does: Dev's three TYPED messages of December 10 — the correction that drake is linguistic support for incremental
authoring and that a model can use the same service a person would, the question of dreams or the beta first, and "Accepted,
beta first" — the first two sent in place of a button. Documentation only (record `git-record-2026-12-13-1629`): no build,
source, definition or test change, no sbt, no tracker action; the baseline stays 1371 / 99. Uncovered is what follows that
acceptance. THE SECOND RELEASE STEP, not accepted: `-SNAPSHOT` off `build.sbt`, `[Unreleased]` made the dated release block,
the two sentences naming the version, the notes' coverage line finalized (chapters 74–160), Dev's gate, the tag and its push.
EgoActor and scripts/inspect-type.scala observed only; activation and .dcon deferred; PON suspended; #11 paused; completing
dreams follows the beta.

**Release 0.1.0-beta.1 is prepared; the tag is Dev's (2026-12-13, Claude Code; no owning issue, none filed).** The next point
after 2e9cd3a (journal chapters 159–160; committed and pushed by Dev on 2026-12-13, c3e8e6a..2e9cd3a). Dev accepted "Accepted,
build it" on one commit that makes the tree the release. BUILT: `build.sbt` reads `0.1.0-beta.1`; the changelog block that was
`[Unreleased]` is `[0.1.0-beta.1] - 2026-12-13` under a new empty `[Unreleased]`; README and the Scala guide name the release
version, the guide saying to check out the tag to build the release's dependency; the notes' coverage line reads chapters
74–160 and 201 commits since alpha.6. No source, definition, test or workflow change. EVIDENCE, and its limit: direct run 1371
tests / 100 suites including discovery, green on its first run, the 31 headline lines identical to the run of e8ef07f; a
direct run does not read `build.sbt`, so the version and the jar's name (`draco_2.13-0.1.0-beta.1.jar`) are shown only by
Dev's gate, the full `sbt test`, then `sbt package`. THE RELEASE IS CUT BY THE TAG, which is Dev's alone: pushing
`v0.1.0-beta.1` on this commit starts the workflow, the first real run of its thin-jar check; if it fails, nothing is
published. FLAGGED: after the tag `main` stays at `0.1.0-beta.1` until a commit moves it to the next snapshot — the next
point. Dev's full gate on 2026-12-13: 1371 tests, zero failed, canceled, ignored or pending, every headline identical to the direct
run, green on its first run; Dev's `sbt package` the same day: `draco_2.13-0.1.0-beta.1.jar`, 840 entries under `draco/`, 0
outside `draco/` and `META-INF/`. Record `git-record-2026-12-13-1643`. The baseline stays 1371 / 99. The journal is current through chapter 160. EgoActor
and scripts/inspect-type.scala observed only; activation and .dcon deferred; PON suspended; #11 paused; completing dreams
follows the beta.

**v0.1.0-beta.1 is released; `main` moves to 0.1.0-beta.2-SNAPSHOT (2026-12-13, Claude Code; no owning issue, none filed).** Dev
committed the release commit as 8684d3e and pushed it (2e9cd3a..8684d3e), then tagged it `v0.1.0-beta.1` and pushed the tag. The
release workflow (run 49168882883) succeeded on every step, its thin-jar check on its first real run, and the release was
published at 2026-12-13T21:56:32Z: a pre-release with the assembled `draco-0.1.0-beta.1.jar` as its one attachment (read with
`gh`; the rendered page was not opened). THE NEXT POINT, accepted with "Accepted, build it": `main` still read `0.1.0-beta.1`, so
a later clone of `main` would package a jar with the release's name. BUILT: `build.sbt` reads `0.1.0-beta.2-SNAPSHOT` — the
number the agent's assumption that the next release is a second beta; README names the release and the snapshot; the Scala guide
§5 says the tag builds the release's dependency and `main` builds `draco_2.13-0.1.0-beta.2-SNAPSHOT.jar`. No source, definition,
test or workflow change. Direct run 1371 tests / 100 suites including discovery, green, headlines identical; that sbt accepts the
version is shown only by Dev's gate. Record `git-record-2026-12-13-1658`. The baseline stays 1371 / 99. WITH THE BETA SUPPLIED,
completing dreams — guidance beyond Problems, Dev's order of December 10 — is the next subject; nothing under it is accepted.
The journal is current through chapter 160; uncovered are 2e9cd3a, the release and this commit. EgoActor and
scripts/inspect-type.scala observed only; activation and .dcon deferred; PON suspended; #11 paused.

**The journal is current through chapter 161 (2026-12-13, Claude Code; Dev answered "Accepted, build it").** After b20a359 (the
build version on `main`; committed and pushed by Dev on 2026-12-13, 8684d3e..b20a359, after the gate: 1371 tests green, every
headline identical to the direct run, `draco_2.13-0.1.0-beta.2-SNAPSHOT.jar` with 840 entries under `draco/` and none outside
`draco/` and `META-INF/` — a result that commit's own record does not carry, having gone in before it was added) the journal
was recommended before the subject changes to dreams. Chapter 161 covers the range from the open turn of chapter 160 through
Dev's acceptance of this update, from the original record of session `4589052c-…`: 18 records, 9 Dev-side (5 assertive, 4
responsive) and 9 final replies, 8 completed exchanges, one reply answering an automated event (the background watch on the
release workflow) and the acceptance as the open turn; no compaction boundary in the range; every record matched on uuid,
timestamp and text hash; one extract and audit under `draco-dev-journal/sources/` (`claude-2026-12-13-session-continued`).
Three commits and the release are covered: 2e9cd3a, 8684d3e with its tag and workflow run, b20a359. Nothing in the range
describes the CUI message domains. The markers advance to chapter 161: the chapter's Status was read against this file and
README, whose dated paragraphs already carry the release. Documentation only (record `git-record-2026-12-13-2126`): no build, source,
definition or test change, no sbt, no tracker action; the baseline stays 1371 / 99. Uncovered is what follows that acceptance.
NEXT SUBJECT, nothing accepted: completing dreams, guidance beyond Problems. EgoActor and scripts/inspect-type.scala observed
only; activation and .dcon deferred; PON suspended; #11 paused.

**Handoff checkpoint (2026-12-13).** Prepared by Claude Code at Dev's direction: "Let's save the dreams point for a new
session.  Do anything that needs to be done for the hand-off, and respond with the initial prompt for the new session." HEAD
8a580b8, pushed (journal chapter 161). v0.1.0-beta.1 is released (tag on 8684d3e); `main` is at `0.1.0-beta.2-SNAPSHOT`;
the baseline is 1371 tests / 99 suites; 22 issues open, the tracker untouched. NEXT SUBJECT: completing dreams. ONE POINT IS
OPEN, recommended and NOT accepted, read from the definitions with nothing run: every rule the Editor fires answers with a
Problem and any Problem refuses the whole request, so an unfinished domain (Completeness) is refused and nothing of it is
held, and Create and Update carry a whole domain; recommended as a principle before any building, a REFUSAL for an increment
that contradicts what is held and GUIDANCE for one that is consistent but unfinished, held, with the next step and its verb;
unsure how Dev would class a parent nothing defines yet. The receiving session verifies the findings and restates the point.
DEVELOPMENT_HANDOFF.md carries the checkpoint and DEVELOPMENT_RESUME_PROMPT.md the prompt. Journal coverage reaches chapter
161; uncovered is what follows source line 4688 of session `4589052c-…`, two completed exchanges and the handoff exchange.
Documentation only (record `git-record-2026-12-13-2136`; committed and pushed by Dev as ccbe7ac, the last commit on `main`). EgoActor and scripts/inspect-type.scala observed only; activation and .dcon
deferred; PON suspended; #11 paused.

**The handoff received; development moves to the `dev` branch (2026-12-13, Claude Code; no owning issue, none filed).** The
new session found ccbe7ac committed and pushed, the tree clean, and VERIFIED the findings behind the open dreams point against
the definitions with nothing run: every rule the Editor fires inserts a Problem (the five intent rules, the five judging core
rules, CollectProblems gathering them); the Editor swaps its held ontology only when the collected list is empty, so any
Problem refuses the whole request; a listed member not supplied becomes a name-only placeholder in `TypeDictionary` and
Completeness reports the stub (EditorTest pins it, "a Completeness problem — not accepted"); Create and Update build
`accepted.including(Domain(definition, members))`, no request adds one definition to a held domain, and a supplied member the
domain does not list is dropped silently. The two-answer principle was RESTATED for accept-or-correct — a REFUSAL for an
increment that contradicts what is held, GUIDANCE for one that is consistent but unfinished, held, with the next step and its
verb; the agent's lean on a parent nothing defines yet is guidance — and is STILL OPEN: Dev raised the branch first, typed:
"Before we do anymore development work, I want you to create a branch off main called dev. When we want to make the next
release, we can do the snapshots on the dev branch first, and then merge into main when we know we want to make a new release.
If there are problems you anticipate from doing that, please suggest a better alternative." Recommended with no better
alternative: the branch with the one rule §1 now carries, `main` receiving nothing but fast-forward merges from `dev`;
anticipated and priced: version conflicts on `build.sbt` if `main` ever took its own commits (avoided by the rule), the two
documentation sentences that said a clone of `main` builds the snapshot (reworded in this commit), the push blocks (`dev`
until a release), Dev's user-level session hook naming `main` for worktrees (harmless, Dev's to edit); unchanged: the
tag-driven workflow, the `Draco-Commit` line, the consumer's clone at the tag, GitHub's default branch. Dev: "Accept", and
ran the two blocks; this is the first commit on `dev`. ONE CORRECTION to the recommendation's wording: `main` equals the
last release from the NEXT release on, not today (ccbe7ac is three documentation commits past the tag). THE JOURNAL is
current through chapter 163 in the same commit: chapters 162–163 from two original session records (the closed session
`4589052c-…` from the open turn of chapter 161 through the handoff, and the receiving session `a235244f-…` through "Accept"),
11 records, 6 Dev-side (5 assertive, 1 responsive) and 5 final replies, 5 completed exchanges, the acceptance the open turn,
no compaction boundary, every record matched on uuid, timestamp and text hash; one extract and audit under
`draco-dev-journal/sources/` (`claude-2026-12-13-two-sessions-handoff-and-dev-branch`); the markers advance to chapter 163.
Documentation only (record `git-record-2026-12-13-2205`): no build, source, definition or test change, no sbt, no tracker
action; the baseline stays 1371 / 99. NEXT: the dreams point, for Dev's accept-or-correct. EgoActor and
scripts/inspect-type.scala observed only; activation and .dcon deferred; PON suspended; #11 paused.

**The dreams layout is refined conceptually, on Dev's words, and nothing is authored; the journal is current through chapter 166
(2026-12-15 to 2026-12-19, Claude Code; GitHub #12, the owning issue, untouched).** After dab1d30 (the first commit on `dev`,
run by Dev on 2026-12-15) the two-answer principle of chapter 163 was ACCEPTED (“Yes, that distinction”) and its first concrete
point, `draco.Guidance` as a CORE type beside `draco.Problem`, was recommended and WITHDRAWN on Dev's correction, typed: “the
draco.Problem type cannot, and should not reference type definitions in dreams. The dreams type definitions should be the ones that
support the execution of the CRUD commands by executing the rules in draco.dreams.Dreams domain. The draco.Problem tyoe is to
prevent the Draco domain from being changed in ways that prevent it from generating framework source code from the framework type
definitions.” So `draco.Problem` and the five core rules guard the framework's generability and never name a dreams type; the
answer forms and the judging rules for CRUD are dreams'. DEV'S LAYOUT, typed with “Let's discuss and refine this conceptually
before creating any new type definitions for dreams”: `draco.dreams.Dreams` holding Create, Read, Update, Delete;
`draco.dreams.editor.Editor`, an actor processing commands sent from the User domain; `draco.dreams.user.User`, an actor
processing command results sent from the Editor domain, with `draco.dreams.user.UserCLI` the interface between a human or AI
model and the User actor. SETTLED, each on Dev's word, one point per reply: (1) the ANSWERS live in Dreams beside the commands, so
Editor and User depend on Dreams alone. (2) THE OUTCOME MODEL, Dev's, replacing a recommended three-kind answer: `create`
establishes just the type name as present in the target ontology (its domain dictionaries keyed by `draco.TypeName`), a name
already present yielding a Problem that references it for a subsequent read, update, delete or no action; `update` supplies
“syntactically well-formed drake aspect fragments, either new or replacement of existing fragments”, DENIED (“preferred over
Refused”) when Problems arise, else ACCEPTED with a reference to the updated definition; “Problem creation rules are owned by the
target domain ontology” — the Editor fires the target's rules, and draco's five are the draco ontology's own, so a created
placeholder name is a Problem only where the target's rules say so. (3) TWO RULE SETS per command: Dreams' COMMAND rules (name
present for `create`, absent for the rest, a fragment that does not parse; today's CreateHeld, UpdateUnheld, ReadUnheld and
DeleteUnheld, to move into Dreams) and the TARGET's PROBLEM rules over the provisional ontology after the command is applied; one
Denied if either speaks. (4) THE BINDING: the target's Problem rules reach the Editor as definition-and-executable pairs supplied
by the minting caller, the `TransformBinding` form of Generate reused; a pair the ontology does not own is a Problem at minting;
supplying a pair is what makes a rule a Problem rule. (5) THE BOOTSTRAP, Dev's: “the draco rules are in effect when introducing
new Problem rules into the target ontology until a bridge rule is introduced that can switch the target ontology to using it's
own rules” — the bridge a rule deriving one abstract Dreams type, the Editor's mark `holds` over derivation edges, “switch” as
REPLACE (“Let's try it”). (6) THE FRAGMENT: one keyword-headed section of the drake surface, the header included, parsed by the
parser's existing section reader and MERGED by replacing the held definition's slot (an unmentioned slot kept, `elements []`
clearing one); the one parser change is parsing from the held definition; a fragment that does not parse is a command-rule
Problem; element-level fragments deferred. (7) `read`: Accepted with the held definition, Denied with a Problem naming an absent
one, nothing fires; a domain's name reads the domain's own definition. (8) `delete`, Dev's form: “removing the type definition
key/value from it domain's type dictionary by updating the list of types in domain type definition, plus adding a "." at the
beginning of the filename of the drake and json type definition where ever those files are stored in the archive of the target
ontology” — one command, dependents still judged by the target's rules, the pair hidden and kept (sbt and the loader never see a
dotfile). (9) THE WORDS: the “User actor”, part of dreams, and the “acting user”, “either a human or AI model agent interacting
with the User actor”; the USER ACTOR is “responsible for the persistence of all the type definition data for the target
ontology”, intercepting an Accepted delete to add the dot; “The acting user has no need to know about how delete is handled by
the framework.” The Editor holds and judges and writes nothing. LEFT for discussion while building: UserCLI; the User actor's
message side beyond persistence; `Generate`'s fate. THE FIRST INCREMENT, recommended and NOT accepted: the Dreams command
vocabulary — an abstract `Command` head (checked free across the corpus) and `Create` (`name TypeName`), `Read`, `Update`
(`name`, `sections [Text]`), `Delete` in `draco.dreams.Dreams`, nothing wired, the User request family left in place until the
Editor is rewired. Dev DEFERRED it until the journal carries the discussion: chapters 164–166 from the session's original record
(31 records, 16 Dev-side, 15 final replies, 15 completed exchanges, the request the open turn; two compaction boundaries with
originals on both sides; every record matched on uuid, timestamp and text hash; one extract and audit under
`draco-dev-journal/sources/`, `claude-2026-12-13-to-19-dreams-discussion`); the markers advance to chapter 166. Documentation
only (record `git-record-2026-12-19-1803`): no build, source, definition or test change, no sbt, no tracker action; the baseline stays
1371 / 99. NEXT: the Dreams command vocabulary, for Dev's accept-or-correct. The §3 paragraphs on the Request family, Read, Delete
and the Editor's rules describe the code as it stands; what is settled here is not yet built. EgoActor and
scripts/inspect-type.scala observed only; activation and .dcon deferred; PON suspended; #11 paused.

**The Dreams command vocabulary is authored; the old family's four names are spelled in full where bodies name them (2026-12-19,
Claude Code; GitHub #12, the owning issue, untouched).** The first increment of the dreams layout, recommended in chapter 166 and
accepted after the journal commit 8d2ab5d: five definitions in `draco.dreams.Dreams`, authored in drake with the new shapes and
NOTHING WIRED to them — `Command`, the abstract head (no elements, no factory, rooted implicitly); `Create`, `Read` and `Delete`,
each `fix name TypeName` with a factory of one parameter; `Update`, `name` and `sections [Text]`, each section a fragment as drake
text. Dreams lists the six, Initialization among them. JSON is `DrakeCLI parse` of each surface, Scala `GeneratorCLI generate` on
the compiled classes in the §6 order (Command compiled before the four), every file stable on regeneration, `DrakeCLI check` drift 0
over main and mods. THE MEASUREMENT THE RECOMMENDATION MISSED: with `draco.dreams.Create` in the ontology, every BARE `Create`,
`Read`, `Update` and `Delete` in the OLD family's bodies — twelve sites in Initialization, `var c Create` and its three siblings in
CreateHeld, ReadUnheld, UpdateUnheld and DeleteUnheld — was ambiguous under the resolver's unique lookup (§6: no own-package
precedence), and the first probe of the overlay failed eleven tests across six suites on `Ambiguous type 'Create':
draco.dreams.Create, draco.dreams.user.Create`. The recommendation had said the new bodies spell nothing bare the old ones define,
and had overlooked the old bodies. CORRECTION, measured in the overlay and then accepted by Dev ("Accepted, re-spell the five in
full"): the five definitions spell `draco.dreams.user.Create` (and the three others) IN FULL, the convention for a non-unique simple
name since the sentient surfaces of 2026-10-31, and their `uses` entries for the four names go, the record listing only what a body
names short; five JSON re-parsed, five Scala regenerated — each loses one import and spells the type in full, which the generator
does with or without the re-spelling once two `Create` classes are on the classpath (`shadowedByHost`). Meaning does not move: the
Editor still runs on the user family. THE TWO FAMILIES DIFFER beyond their names (Dev asked): the old Create and Update carry a WHOLE
DOMAIN through `Latent` (`definition`, `members`), the old Read and Delete a DOMAIN's name, and the old head `Request` declares
`proposal`, `subject` and `contents`, so a request knows what it asks for; the new four carry a TYPE's name (and Update its
sections), hold no definition, and the new head declares nothing — a command is data, applying and judging it the Editor's and the
rules' business. The old family is NOT permanent: it retires when the Editor is rewired to Dreams, `Latent` and `Request` with it,
`Response` and `Actual` giving way to the Dreams answers, `Generate` the open question; the full spellings are scaffolding that goes
with it. `CommandTest` (14) is the 100th suite: the five trios (drake/JSON canonical, Scala generated under the canonical scope), the
abstract head and the four derivations, Dreams' six members loaded without a stub, the by-name argument evaluated once on first
read, the codecs (an Update with no `sections` decodes to none). DreamsTest's two member-list pins and its generate-map pin, and
InitializationTest's pin, are restated for six members; the generate-map pin's first restatement compared the USER companions'
names (DreamsTest imports `draco.dreams.user.Create`) and failed the first direct run, 1399 / 1, before naming the members by
package. Five corpus types added, all mods: parse scope 138 + 78, surface losses 0 across 216 types, Uses 108 records, Definition 216
surfaces from 583 sections, Element 1280 elements (1536 lines), Expression 798 values (596 trees, 202 leaves), Slot 1261 slots (108
arrows), TypeForm 2465 forms (573 trees, 1892 leaves), type leaves 1892, host text 21 of 3754; the main-corpus headlines unchanged
(138 aspect sections, GenDrake 136 of 136, 48 / 0, scenario 23 clean, PON 42 and 7 as suspended, the rete finding categorical); no
new grep line. No engine change. Second direct run: 1400 tests / 101 suites including discovery, zero failed, canceled, ignored,
pending or aborted; the tree afterwards held the intended changes only. Dev's gate pending: the full `sbt test`. Record
`git-record-2026-12-19-1838`. NEXT on this thread, none accepted: the Dreams ANSWERS (Accepted, Denied with Problems) beside the commands;
then the Editor rewired to Dreams, the old family retiring. EgoActor and scripts/inspect-type.scala observed only; activation and
.dcon deferred; PON suspended; #11 paused.

**The Dreams answer vocabulary is authored; the editor's `Accepted` fact is spelled in full where bodies name it (2026-12-19, Claude
Code; GitHub #12, the owning issue, untouched).** The second increment of the dreams layout, recommended after Dev's gate on
67a7e15 (1400 green, every headline identical to the direct run) and accepted "Accepted, build it": three definitions in
`draco.dreams.Dreams`, authored in drake, NOTHING WIRED to them — `Answer`, the abstract head, one element `fix name TypeName` (the
type the command named) and no factory, as `Response` is shaped; `Accepted from Answer` with `fix definition TypeDefinition`, the
definition as now held after a create or update, as held for a read, as it was for a delete; `Denied from Answer` with `fix
problems [Problem]`, what the command rules or the target ontology's rules said — core's `Problem` read from mods, the allowed
direction. The generator carries the inherited `name` into each factory and codec, as Actual carries Response's `problems` since
2026-10-12. Dreams lists nine members. JSON `DrakeCLI parse`, Scala `GeneratorCLI generate` in the §6 order (Answer compiled before
its two referrers), every file stable, `DrakeCLI check` drift 0. THE COLLISION, measured before recommending this time: `Answer`
and `Denied` were free across the corpus; `Accepted` is the Editor's held-ontology fact `draco.dreams.editor.Accepted`, named bare
at six sites — `var a Accepted` in CreateHeld, ReadUnheld, UpdateUnheld, DeleteUnheld and GenerateRequested, and the construction
`Accepted(accepted)` in Editor's start block — so the six spell `draco.dreams.editor.Accepted` in full, the same scaffolding as the
command increment's, their `uses` unchanged (the fact is in their own package) and their Scala regenerated with the type in full;
the fact keeps its name and retires or is renamed when the Editor is rewired. REJECTED for now: renaming the fact (`Held`), a
change to the old family's meaning while it still runs the Editor. `AnswerTest` (10) is the 101st suite: the three trios, the
head's one element and no factory with the two derivations and the carried `name`, Dreams' nine members loaded without a stub and
validating clean, an answer naming its command's type with by-name arguments evaluated once, a receiver reading `name` from the head
over both kinds, the codecs (a Denied with no `problems` decodes to none). DreamsTest's three pins restated for nine members;
CommandTest's Dreams pin restated to contain the five rather than equal a list. Three corpus types added, all mods: parse scope
138 + 81, surface losses 0 across 219 types, Uses 111 records, Definition 219 surfaces from 592 sections, Element 1287 elements
(1543 lines), Slot 1270 slots (108 arrows), TypeForm 2482 forms (575 trees, 1907 leaves), type leaves 1907; Expression 798 and host
text 21 of 3754 unchanged (no bodies); the main-corpus headlines unchanged (138 aspect sections, GenDrake 136 of 136, 48 / 0,
scenario 23 clean, PON 42 and 7 as suspended, the rete finding categorical); no new grep line. No engine change. Direct run of every
discovered suite on compiled classes with current main, mods and test resources on the loader roots: 1419 tests / 102 suites
including discovery, zero failed, canceled, ignored, pending or aborted, green on its first run; the tree afterwards held the
intended changes only. Dev's gate pending: the full `sbt test`. Record `git-record-2026-12-19-1930`. WITH THIS the Dreams vocabulary is
complete in both directions and nothing reads it yet. NEXT on this thread, none accepted: the Editor rewired to Dreams — its message
type a Dreams `Command`, its answers Dreams `Answer`s through a consumer, the command rules moved up into Dreams, the target's
Problem rules as caller-supplied pairs with draco's five until a bridge — and the old user family retiring with it. EgoActor and
scripts/inspect-type.scala observed only; activation and .dcon deferred; PON suspended; #11 paused.

**The Dreams command rules are authored over a held-ontology fact; nothing fires them (2026-12-19, Claude Code; GitHub #12, the
owning issue, untouched).** The first step of rewiring the Editor to Dreams, which is too large for one increment and goes in this
order: the command rules as definitions, then how a command is applied, then the Editor itself, then the old family's retirement.
Recommended after Dev's gate on 6f3f88b (1419 green) and accepted "Accepted, build it". BUILT, five definitions in
`draco.dreams.Dreams`: `Held`, one element `fix ontology DomainOntology` with a factory — the Dreams form of the Editor's
`editor.Accepted` fact, under a name free across the corpus, so nothing is re-spelled; and four rule members, each `var x
draco.dreams.<Command>` with `var h Held`, inserting a `Problem` naming the command's type — `CreateTaken` when
`h.ontology.defines(c.name)` ("type draco.TypeName is already in the held ontology", the reference an acting user reads, updates
or deletes next), `ReadUnknown`, `UpdateUnknown` and `DeleteUnknown` when `!h.ontology.defines(…)` ("is not in the held
ontology"). ONE CORRECTION while building: the recommendation said `holds`, which is a DOMAIN by identity; a command names any type,
domain or member, so the rules read `defines` (a domain key or a member, by name and package, parameters free). The command type is
spelled `draco.dreams.Create` in full inside Dreams' own bodies, the simple name not being unique while the user family stands.
Dreams lists fourteen members. JSON `DrakeCLI parse`, Scala `GeneratorCLI generate` in the §6 order (Held compiled before the
rules), every file stable, `DrakeCLI check` drift 0; the generated rule companions register through `ruleType.pattern` like every
other, so the Editor can take them when it is rewired; NOTHING FIRES THEM YET. `CommandRulesTest` (12) is the 102nd suite: the five
trios, Held a fact and the four rules rule members with their variables, Dreams' fourteen loaded without a stub and validating clean,
and the rules fired in a bare session with CollectProblems over a `Held` of Draco and Base: a create of a held member or a held
domain's own name denied with the subject and message, a fresh name free; a read, update or delete of a fresh name denied, of a held
name silent; held is by name AND package. DreamsTest's three pins and AnswerTest's Dreams pin restated. Five corpus types added,
all mods: parse scope 138 + 86, surface losses 0 across 224 types, 28 rule sections, Uses 116 records, Definition 224 surfaces from
611 sections, Element 1305 (1561 lines), Expression 806 values (604 trees, 202 leaves), Slot 1281, TypeForm 2493 (575 trees, 1918
leaves), type leaves 1918, host text 21 of 3778; the main-corpus headlines unchanged; no new grep line. No engine change. Direct
run of every discovered suite on compiled classes with current main, mods and test resources on the loader roots: 1446 tests / 103
suites including discovery, zero failed, canceled, ignored, pending or aborted, green on its first run; the tree afterwards held the
intended changes only. Dev's gate pending. Record `git-record-2026-12-19-2018`. NEXT on this thread, none accepted: how a command is APPLIED
to the held ontology — a create placing a name-only definition in the domain its package names, an update parsing its sections
from the held definition (the one parser change), a delete dropping the name from the domain's `types` list and dictionary — and
with it the fifth command rule, a section that does not parse. EgoActor and scripts/inspect-type.scala observed only; activation
and .dcon deferred; PON suspended; #11 paused.

**A command is applied to the held ontology by its own `proposal`; the parser applies sections to a held definition (2026-12-19,
Claude Code; GitHub #12, the owning issue, untouched).** The second step of the rewiring order, recommended after Dev's gate on
6f555e9 (1446 green) and accepted "Accepted, build it" after two of Dev's points settled its shape. FIRST, a recommendation
WITHDRAWN: the record of 6f555e9 had proposed that the target's rules fire after update and delete only and that Completeness
leave the bootstrap set, on the reasoning that a `create` leaves a stub. Dev, typed: "Look at draco.Source and draco.Target. Those
are actual type definitions that can be specified by just a type name. Given that any type definition can be updated by adding
aspect sections and elements, that type definition in its initial form, is complete and can incrementally remain complete with
consistently ordered updates." `type Source` with `domain draco Draco` is complete, two lines, and `TypeDefinition.isStub` agrees
(a definition with its domain line is not a stub); so a `create` writes the type in its INITIAL FORM, name and domain line, and
every definition stays complete under consistently ordered updates, which the Problem rules enforce (a member listed before it is
created is Completeness's report; a parent nothing defines, DerivationResolvable's). Nothing about the rule set changes, and the
target's rules fire after every command that changes what is held. SECOND, Dev asked whether `create` should update the type's
domain as `delete` updates it: yes — a `create` is the inverse of the settled `delete`, one command that puts the name on its
domain's `types` list and brings the definition into being; and with the domain found by the created name's PACKAGE, the first
create in a package has no domain to join and IS the domain, self-declaring (`create acme.weather.Weather`, then
`create acme.weather.Celsius` a member of it) — domain before members, the consistent order, with no rule to enforce it; a
mistyped package makes an empty domain, held, complete and harmless, which a `delete` removes. BUILT. THE PARSER: `Drake.update(held,
sections)` in Drake.scala (mods), the one entry point that starts from a definition instead of from nothing — `parseDefinition`
takes an optional held definition, every slot starting as the held one's, the header read only when the section IS the header
fragment (`type X from Parent`, replacing the derivation and formals, the name required to be the held one's), the section loop
unchanged, an empty section refused. A block section carries no brackets on the surface, so the bare keyword `elements` clears the
slot (the record of 8d2ab5d had said `elements []`). THE COMMANDS: `Command` declares `dyn proposal DomainOntology` with `par held
DomainOntology`, bodiless, the Request family's form (2026-10-15), and each command implements it — `Read` proposes `held`;
`Create`, `Update` and `Delete` call the GLOBALS on `Command`: `owner(held, name)` (the held domain whose package is the name's, a
Presence), `initial(name, domain)` (`TypeDefinition(name, domainAspect: DomainAspect(domain))`, Source's shape), `listing` and
`delisting` (a domain definition with the member on or off its `types`), `creating` (a new self-declaring domain when no owner,
else the owner re-included with the name listed and the initial definition among its members), `updating` (a held domain's own
definition or the owner's named member replaced by `draco.Drake.update(td, sections)`, an unknown name proposing `held`), and
`deleting` (`excluding` a domain's own name, else the owner re-included with the member delisted and dropped). The engine binding
`draco.Drake` is HostBindings' already. Five JSON `DrakeCLI parse`, Command's surface the emitter's (`domainAspect:DomainAspect`
unspaced), five Scala `GeneratorCLI generate` in the §6 order, every file stable, `DrakeCLI check` drift 0 over main and mods;
HostTextTest unchanged at 21 leaves (the engine call is not host syntax). NOTHING IS WIRED: the Editor still applies
`msg.proposal(accepted)` of the user family. `ProposalTest` (4) is the 103rd suite: `Drake.update` (a named slot replaced, an
unnamed one kept, the header a section, a bare keyword clearing, sections in order, the result round-tripping, a wrong name and an
empty section refused); `create` (the first name in a package a self-declaring domain whose surface is two lines, the next a member
listed by it in Source's shape, `ProblemsOf` quiet over domain-then-member); `update` (sections on a member, the domain untouched; a
domain's `types` listing Kelvin before it exists — Completeness names Kelvin — then quiet once created; an unknown name proposes
what is held); `delete` (a member off the list and the dictionary, a domain excluded, an unknown name a no-op), `read` the held
ontology itself, and every command proposing through the one head. CommandTest's head pin restated for the declared `proposal`. No
corpus type added: Element 1348 elements (1639 lines), Expression 817 values (614 trees, 203 leaves), Slot 1324, TypeForm 2541
(578 trees, 1963 leaves), type leaves 1963, host text 21 of 3901, Uses 117, Definition 224 surfaces from 612 sections; every other
headline unchanged. Direct run of every discovered suite on compiled classes with current main, mods and test resources on the
loader roots, the engine recompiled into the overlay: 1450 tests / 104 suites including discovery, zero failed, canceled, ignored,
pending or aborted, green on its first run (two test corrections before it: bracketed section texts, and a round trip compared by
JSON); the tree afterwards held the intended changes only. Dev's gate pending. Record `git-record-2026-12-19-2134`. NEXT on this thread, none
accepted: the fifth command rule, a section that does not parse, and then the Editor itself — message type `Command`, answers as
`Answer`s through a consumer, the command rules registered over `Held`, the proposal judged by the target's rules as caller-supplied
pairs with draco's five until a bridge — and the old user family retiring. EgoActor and scripts/inspect-type.scala observed only;
activation and .dcon deferred; PON suspended; #11 paused.

**The fifth command rule: a section the parser refuses denies the update; the parser's refusal is data (2026-12-19, Claude Code;
GitHub #12, the owning issue, untouched).** Recommended after Dev's gate on 5d1938c (1450 green) and accepted "Accepted, build
it". The four command rules judge a command by its name; an `update` carries text too, and a section that does not parse is the
command's fault, not the ontology's, so it is Denied before the target's rules see anything. BUILT. THE ENGINE: `Drake.refusals(held,
sections)` beside `Drake.update` in Drake.scala — the message the parser would raise for each section that does not apply against
the held definition, in order, empty when every section applies; a section that applies becomes the held definition for the next,
one that does not is skipped; the host's "requirement failed: " prefix dropped, as the refusals of 2026-11-14 dropped it. The
parser's own failure form, kept where catching its own failure is the engine's business, so that the rule is a rule and not an
exception handler. ON `Command`, two globals: `definitionOf(held, name)`, the held definition of a domain's own name or of the
member its package's domain lists, a `Presence(TypeDefinition)` through `presence`; and `refusals(held, name, sections)`,
`definitionOf(…).fold([], \td -> draco.Drake.refusals(td, sections))`. THE RULE `UpdateMalformed`: `var u draco.dreams.Update`,
`var h Held`, `con h.ontology.defines(u.name) && !Command.refusals(h.ontology, u.name, u.sections).isEmpty`, action `loc reasons
[Text]` then `reasons.foreach(\reason -> ctx.insert(Problem(u.name, reason)))` — one Problem per refused section, each naming the
update's type; an update of a name the ontology does not define is `UpdateUnknown`'s alone, its sections never read, so the two
never both speak. Dreams lists fifteen members. JSON `DrakeCLI parse`, Scala `GeneratorCLI generate` in the §6 order, every file
stable, `DrakeCLI check` drift 0; HostTextTest unchanged at 21 leaves. NOTHING FIRES IT: the Editor is not rewired. CommandRulesTest
+1 (a section that parses is silent; "nonsense here" denied with the parser's message; a section naming another type denied; an
empty section denied; three sections, two refused, two Problems and the good one applied between them; an unknown name
UpdateUnknown's alone) and its trio; ProposalTest asserts `Drake.refusals` empty for good sections and the two messages for bad
ones; the member-list pins restated for fifteen. The first focused run showed the prefix "requirement failed: " on a `require`
message; stripped in the engine before the direct run. One corpus type added, mods: parse scope 138 + 87, surface losses 0 across
225 types, 29 rule sections, Uses 118, Definition 225 surfaces from 616 sections, Element 1362 (1659 lines), Expression 822 values
(619 trees, 203 leaves), Slot 1336, TypeForm 2561 (584 trees, 1977 leaves), type leaves 1977, host text 21 of 3945; every other
headline unchanged; no new grep line. Direct run of every discovered suite on compiled classes with current main, mods and test
resources on the loader roots, the engine recompiled into the overlay: 1456 tests / 104 suites including discovery, zero failed,
canceled, ignored, pending or aborted, green on its first run; the tree afterwards held the intended changes only. Dev's gate
pending. Record `git-record-2026-12-19-2212`. WITH THIS the Dreams side of the rewiring is complete: commands, answers, the held fact, the
five command rules and the application; nothing reads them. NEXT on this thread, none accepted: the Editor itself — message type
`Command`, answers as `Answer`s through a consumer, the command rules registered over `Held`, the proposal judged by the target's
Problem rules as caller-supplied pairs with draco's five until a bridge — and the old user family retiring with it. EgoActor and
scripts/inspect-type.scala observed only; activation and .dcon deferred; PON suspended; #11 paused.

**The journal is current through chapter 169 (2026-12-20, Claude Code; Dev answered "Journal first").** After 5cd0500 (the fifth command
rule; Dev's gate 1456 green on 2026-12-20, every headline identical to the direct run, committed and pushed by Dev, 5d1938c..5cd0500) the
journal was recommended before the Editor's rewiring, as Dev had it brought before the command vocabulary, and Dev chose it. Chapters
167–169 cover the range from the open turn of chapter 166 (Dev's request that the discussion reach the journal, repeated as record 1)
through Dev's "Journal first", from the original record of session `a235244f-…`: 33 records, 17 Dev-side (11 assertive, 6 responsive)
and 16 final replies, 16 completed exchanges, the answer itself the open turn; six background task notifications in the range are
user-role records that are no message of Dev's, excluded with the progress texts before them (the reply that recommended this update
had counted them among 21 Dev-side records; the audit corrects the count); one compaction boundary, inside chapter 169's range, with
originals on both sides and no summary quoted; every record matched on uuid, timestamp and text hash, every quoted text checked
verbatim against its chapter by script; one extract and audit under `draco-dev-journal/sources/`
(`claude-2026-12-19-to-20-dreams-increments`). Six commits are covered: 8d2ab5d, 67a7e15, 6f3f88b, 6f555e9, 5d1938c, 5cd0500. Nothing
in the range describes the CUI message domains. The markers advance to chapter 169: each chapter's Status was read against this file
and README, whose dated paragraphs already carry every increment, and the §1 and §5 entries for 5cd0500 take Dev's gate in this
commit. WHAT THE ORIGINALS HOLD that no summary does: Dev's four TYPED messages of December 19–20 — the question on the two command
families, "Accepted, re-spell the five in full", the Source-and-Target point that settled what a `create` writes, and the question
whether a `create` should update the type's domain as a `delete` does — and that three of Dev's five "Accepted, build it" answers were
typed in reply to a question in the preceding text, no next-step box having been shown. Documentation only (record
`git-record-2026-12-20-0740`): no build, source, definition or test change, no sbt, no tracker action; the baseline stays 1456 / 103.
Uncovered is what follows that answer. NEXT, none accepted: the Editor rewired to Dreams — message type `Command`, answers as
`Answer`s through a consumer, the five command rules registered over `Held`, each command's `proposal` judged by the target's Problem
rules as caller-supplied pairs with draco's five until a bridge — and the old user family retiring with it. EgoActor and
scripts/inspect-type.scala observed only; activation and .dcon deferred; PON suspended; #11 paused.

**The vocabulary reverts to the old user and editor families, `Latent` kept with a new meaning, and an idempotent `Latent` is opened
(2026-12-20 to 2026-12-22, Claude Code; GitHub #12, the owning issue, untouched).** After 6b9a630 (journal chapters 167–169; committed
and pushed by Dev on 2026-12-20, 5cd0500..6b9a630) the Editor's rewiring was brought as its first design point — message type
`Command`, answers through a consumer, two judgments per message — and Dev's reply changed the thread, typed: "The way the "rewiring" is
described, and retiring the old user types (Latent, Request, Response, Actual) seems like we are losing definitions and capabilities
that should be preserved, in particular, how the Generator interacts with the Editor." Read back: the Generate path (`Generate`,
`GenerateRequested`, `Generated`, `TransformBinding`) is NOT replaced by anything on the Dreams side and must not retire. Dev then,
typed: "I prefer Request over Command, it was oversight error on my part to introduce Command. I did not mean to just change the
vocabulary that was already working for the old editor. I unintentionally changed the terms to describe the exchange pattern that
already existed in the editor originally, if it is true that Latent, Request, Response and Actual could preserve the CRUD semantics."
THE REVERSAL, accepted in substance: `draco.dreams.user.Request` is the head (it already declares `proposal`, `subject`, `contents`;
the application globals belong on it), the verbs stay in `user`, `Response` and `editor.Actual` are the ONE answer type with Dev's two
OUTCOMES as `accepted` iff no Problems (Accepted and Denied are outcomes, not types), the rules stay in `editor`, and the Dreams-package
types of December 19 (`Command` and its four, `Answer`, `Accepted`, `Denied`, `Held`, the five rules) are SCAFFOLDING TO RETIRE; Dreams
holds Initialization again. `LATENT` IS KEPT, on Dev's words: "A Latent message can declare the entire name skeleton of a domain without
adding any aspect specifics to the types it contains or to the domain itself. It can also declare the aspect specifics of a single
type whether it is a domain contained type or the domain itself." — read back as `name TypeName`, `members [TypeName]` (default empty,
the skeleton), `sections [Text]` (default empty, one type's specifics), never both in one message; Dev: "Yes, that is the Latent I
mean". THE DIRECTION OPENED, Dev typed: "Exposing an explicit reference to CRUD operations inside the User can be avoided if we can keep
references to the CRUD operation types between Editor and the target ontology. That way we could make sure that Latent messages could
be idempotent with respect to the effect on the target ontology. Latent could be interpreted as any of the four CRUD operations by
the Editor, because of the Editor's direct access to the current state of the target ontology. Let's explore this direction before
accepting this increment." Explored, NOT accepted: a `Latent` as a declaration of state the Editor reads against what is held — a name
not held comes into being in its initial form (with its members' when a skeleton is declared); a held name with nothing else is a
read; sections replace their slots; a member omitted from a re-declared skeleton is deleted (Dev's December 19 delete, reached with
no verb); every case idempotent; the four Held/Unheld rules dissolve, `UpdateMalformed` stays; a DOMAIN's removal is the open corner,
nothing in the ontology listing the domains. DEV THEN ASKED FOR THE DICTIONARY FIRST (next paragraph). No build under any of this.
The journal is current through chapter 169. EgoActor and scripts/inspect-type.scala observed only; activation and .dcon deferred; PON
suspended; #11 paused.

**`DomainDictionary` is a type again, the ontology's explicit dictionary of domains keyed by identity; `DomainOntology` holds it beside
its derivations (2026-12-22, Claude Code; no owning issue, raised by Dev in conversation, none filed).** Dev, typed: "At the point where
we replaced DomainDIctionary with DomainOntology we should have ensured that DomainDIctionary remained as a type definition referenced
by the DomainOntology type. We should discuss the explicit nature of that reference and fix that first." MEASURED: on 2026-10-09
(462cde6) `DomainDictionary from Dictionary(DomainType, TypeDictionary)` was absorbed, not renamed — `DomainOntology` kept the
derivation and the `domains` factory and grew its ten operations on top — so the ontology WAS the map and every reader reached into
the map's vocabulary: `kvMap.keys` in its own body, `.keys` in ProblemsOf, Uniqueness, the Editor and `Command`'s globals, and
thirteen Scala files in mods and the tests. The parallel the tree had: `DomainType` HOLDS its `TypeDictionary` as `typeDictionary`.
Dev accepted "Accepted, build it" on: `draco.DomainDictionary from Dictionary(TypeName, DomainType)` — the domains keyed by IDENTITY
(name and package, as `TypeDictionary` keys members; the key moved from October's `DomainType` on purpose), `fix domains [DomainType]`
in the order composed, factory `par domains [DomainType] []`, listed by Draco; and `DomainOntology` a PLAIN TYPE, `fix
domainDictionary DomainDictionary` beside `fix derivations [Derivation]`, every dyn over `domainDictionary.domains` with its meaning
unchanged (the namePath comparisons, parameters free, kept), the factory kept. BUILT as accepted; the readers moved — ProblemsOf,
Uniqueness, the Editor (`definitions`, the insert, and `changing`, which compared two ontologies as maps and compares their domains
now) and `Command` in definitions; `NameResolution` and `BridgeRules` in the engine; twelve test suites at 54 sites, patched at the
compiler's own error positions; DomainOntologyTest +1. Seven JSON `DrakeCLI parse`, seven Scala `GeneratorCLI generate` in the §6
order, `DrakeCLI check` drift 0 over main and mods; the whole main, mods and test trees compile against the overlay. THE TWO-RUN SHAPE
(§4) bit: the compiled engine's `NameResolution` read `ontology.kvMap.keys` and is reached by every generation of a recorded
definition, so the first regeneration wrote three Scala files empty; restored, the engine fixed and recompiled first, the readers
regenerated after. One corpus type added, main: parse scope 139 + 87, surface losses 0 across 226 types, 139 aspect sections, GenDrake
137 of 137, Definition 226 from 618 sections, Element 1367 (1664 lines), Expression 825 (621 trees, 204 leaves), Slot 1342, TypeForm
2570 (587 trees, 1983 leaves), type leaves 1983, Uses 118, host text 21 of 3945; every other headline unchanged; no new grep line.
Direct run of every discovered suite on compiled classes with current main, mods and test resources on the loader roots, the class
directory first on the classpath: 1462 tests / 104 suites including discovery, zero failed, canceled, ignored, pending or aborted,
green on its second run (the first put the jars ahead of the class directory and aborted three corpus suites on the project root, a
harness error, nothing of the tree's). Dev's first full gate on 2026-12-22: 1462 tests, zero failed, canceled, ignored or pending, every headline
identical to the direct run, green on its first run; the baseline is 1462 / 103 (§1). Committed by Dev as f3448b6 and pushed the same day
(6b9a630..f3448b6, 40 files). Record `git-record-2026-12-22-1108`. NEXT, none accepted: the idempotent
`Latent` direction, then the reversion built on it and the Dreams-package scaffolding retired. The journal is current through chapter
169. EgoActor and scripts/inspect-type.scala observed only; activation and .dcon deferred; PON suspended; #11 paused.

**The `Latent` reading for members is accepted; devolution is withdrawn for dereference, and a domain is never dereferenced
(2026-12-22 to 2026-12-23, Claude Code; GitHub #12, the owning issue, untouched; nothing built).** After f3448b6 (Dev's gate 1462 green,
every headline identical to the direct run, committed and pushed by Dev on 2026-12-22) the idempotent `Latent` of the previous paragraph
was brought for accept-or-correct and Dev ACCEPTED it for members (“Accept”): a `Latent` is a declaration of state the Editor reads
against what it holds — `name` not held with `members` given is a SKELETON, every name in its initial form, the domain found by the
name's package; `name` held with `members` is the skeleton RE-DECLARED, a listed member not yet held coming into being, a held member no
longer listed leaving; `name` held with `sections` has its slots replaced by the parser from the held form, a section that does not
parse `UpdateMalformed`'s Problem, the ONE command rule that survives; `name` held alone is a READ; `name` not held alone comes into
being in its initial form. Every case is idempotent; `CreateHeld`, `ReadUnheld`, `UpdateUnheld` and `DeleteUnheld` dissolve, there
being no verb left to contradict the held state; after every reading that changes what is held the target's Problem rules judge the
result; a re-declared name is NOT a Problem, which changes the December 15–19 outcome model knowingly. A DOMAIN'S REMOVAL was measured
unreachable by declaring presence — no domain in the corpus lists another among its `types`, `superDomain` is declared by GenDrake and
GenScala alone, the dictionary is the ontology's own with no name a message could declare against — and the recommendation to keep
`Delete` in User as the one explicit request, for a domain alone, met Dev's PRINCIPLE, typed: “Domains emerge of necessity from types.
For example, the Generator domain emerged from draco.Generator as a type, which became DracoGenerator when the Generator domain was
created. So, we could consider that a domain should not ever be deleted. It should be devolved, by the natural attrition of its
contained types, until there are no more. Then the domain can be demoted to a type in the domain that precedes it in the "package"
name space: foo.bar.Baz becomes a simple type in domain foo.Bar and can be removed by applying Latent to foo.Bar if there are no
dependencies on foo.Baz” — read back as emergence and devolution in one rule, demotion declared through the preceding domain's
skeleton, a top-level package's empty domain flagged as a residue. Dev WITHDREW demotion the next morning, typed: “I withdraw demotion
as an action in the target ontology. The dereferencing action should cover everything needed for Latent/Actual transactions between
the external acting user and the User actor. Dereference is the action taken when a Latent message of a domain does not contain all of
the types that are in the Actual domain before latent arrives to the Editor actor. A domain itself will not be automatically
dereferenced because a domain always references itself, even if it contains no types. Whether there is an explicit dereference action
for domains is a decision that can be deferred indefinitely.” So DEREFERENCE is the word for a member absent from a domain's `Latent`
and present in the Actual domain, each then judged by the target's rules; a domain is NEVER dereferenced automatically; an explicit
dereference for domains is DEFERRED INDEFINITELY and no form of domain removal is to be raised; the transaction is `Latent` in, `Actual`
out, between the external acting user and the User actor. Under the accepted points the User family becomes `Request`, `Latent`,
`Response` and `Generate` (`Actual` the response in `editor`), the explicit verbs `Create`, `Read`, `Update` and `Delete` retiring as
the Editor is rewired, the Dreams-package types of December 19 with them. The §3 paragraphs on the Request family, Read, Delete and the
Editor's rules still describe the code as it stands. THE JOURNAL is current through chapter 172 in the same commit: chapters 170–172
from the session's original record (27 records, 14 Dev-side, 13 final replies, 13 completed exchanges, the second “Journal first” the
open turn, one compaction boundary with originals on both sides, every record matched on uuid, timestamp and text hash, every quoted
text checked verbatim by script; one extract and audit under `draco-dev-journal/sources/`,
`claude-2026-12-20-to-23-reversal-and-dictionary`); the markers advance to chapter 172. Documentation only (record
`git-record-2026-12-23-1140`): no build, source, definition or test change, no sbt, no tracker action; the baseline stays 1462 / 103.
NEXT, none accepted: the Editor rewired on the `Latent` reading — message type `Request`, `Latent` interpreted against the held
ontology, `Actual` answered through the consumer, `UpdateMalformed` the one command rule, the proposal judged by the target's Problem
rules as caller-supplied pairs with draco's five until a bridge, the User actor owning persistence — in small gated increments,
Initialization the first acting user, the Dreams-package scaffolding retiring. EgoActor and scripts/inspect-type.scala observed only;
activation and .dcon deferred; PON suspended; #11 paused.

**Handoff checkpoint (2026-12-23).** Prepared by Claude Code at Dev's direction, after 268664e (journal chapters 170–172; committed
and pushed by Dev on 2026-12-23, f3448b6..268664e). Dev asked when to hand off to a new work session and whether this session's
context could continue without disadvantage; the answer: correctness is safe either way, every increment being measured against the
tree and gated by Dev, but the session (opened 2026-12-13, compacted five times) works from summaries of summaries, the thread ahead
is new and coherent, and a handoff costs least at an increment boundary with the journal current — which this is. Dev: "Hand off now,
I accept your recommendation." HEAD 268664e, pushed; the baseline 1462 tests / 103 suites; 22 issues open, the tracker untouched.
THE THREAD AHEAD is the Editor rewired on the accepted `Latent` reading, in gated increments, in the order the handoff's current
checkpoint gives: the application globals' home; `Latent` re-shaped and reading the held ontology by the five cases, `Create` and
`Update` re-parented; `UpdateMalformed` over `Latent` in `editor`; the explicit verbs and the Dreams-package scaffolding retired,
Initialization sending `Latent`s; the target's Problem rules as caller-supplied pairs and the User actor owning persistence. ITS FIRST
POINT IS RECOMMENDED AND NOT ACCEPTED: the nine application globals (`owner`, `initial`, `listing`, `delisting`, `definitionOf`,
`refusals`, `creating`, `updating`, `deleting`), measured on `draco.dreams.Command` with five readers, all scaffolding, move onto
`draco.dreams.user.Request` verbatim, `Command` keeping its bodiless `proposal`, the five sites spelling the head in full, nothing else
moved; rejected: leaving them until `Command` retires (two moves), placing them on `Latent` (`Generate` and the User actor need them).
DEVELOPMENT_HANDOFF.md carries the checkpoint and DEVELOPMENT_RESUME_PROMPT.md the prompt. Journal coverage reaches chapter 172;
uncovered is what follows source line 4505 of session `a235244f-…`: the commit of 268664e, the recommendation, the question on
handing off and this exchange. Documentation only (record `git-record-2026-12-23-2111`): no build, source, definition or test change, no sbt,
no tracker action. EgoActor and scripts/inspect-type.scala observed only; activation and .dcon deferred; PON suspended; #11 paused.

**The application globals move from the scaffolding `Command` onto `draco.dreams.user.Request` (2026-12-24, Claude Code; GitHub #12,
the owning issue, untouched).** The receiving session found the handoff committed and pushed (1d4b133, Dev, 2026-12-23), verified the
first point's measurement against the tree — the nine globals `owner`, `initial`, `listing`, `delisting`, `definitionOf`, `refusals`,
`creating`, `updating`, `deleting` in `Command`'s `globals` section, read at five sites in four scaffolding definitions (the Dreams
`Create`, `Update` and `Delete` proposals, `UpdateMalformed`'s condition and `loc reasons`), no test calling them by name, `Request`
unique as a simple name, a plain type's globals rendered as companion `def`s that a derived companion does not repeat — and restated it;
Dev accepted "Accept, build it". BUILT: the sixty-six lines of the `globals` section move VERBATIM into `Request.drake`, Request's record
becoming the eight entries the bodies need (the record Command carried); `Command` keeps its bodiless `proposal` with `draco
DomainOntology` alone; the five sites read `Request.creating(held, name)`, `Request.updating(…)`, `Request.deleting(…)` and
`Request.refusals(…)` twice, the four readers' records gaining `draco dreams user Request`. Six JSON `DrakeCLI parse`, six Scala
`GeneratorCLI generate` in the §6 order (Request compiled into the overlay before its readers), every file stable, `DrakeCLI check`
drift 0 over main and mods; Request's Scala gains the nine companion methods and the `Presence` import Command's loses, each reader
`import draco.dreams.user.Request`. No engine, test or corpus-type change. ONE CORRECTION to the accepted wording, forced by a gate and
changing no meaning: the recommendation said the sites spell `draco.dreams.user.Request.creating(…)` in full; the compact form writes a
simple name unique across the ontology and the vocabulary BARE with its identity in `uses` (Editor's `FactDisjointness`), and
ResolutionRecordTest asserts every definition is its compact form, so the sites read `Request.…` recorded — the full spellings of
December 19 are for `Create` and `Accepted`, which are not unique while two families stand. Direct run of every discovered suite on
compiled classes with current main, mods and test resources on the loader roots, the class directory first on the classpath: 1462
tests / 104 suites including discovery, zero failed, canceled, ignored, pending or aborted, green on its first run, every headline
identical to the direct run of f3448b6 (the globals moved rather than changed); the tree afterwards held the eighteen intended files
only. Dev's first full gate on 2026-12-24: 1462 tests, zero failed, canceled, ignored or pending, every headline identical to the direct run, green on its first run; the baseline stays 1462 / 103. Committed by Dev as beca13b and pushed the same day (1d4b133..beca13b, 24 files). Record `git-record-2026-12-24-0948`. NEXT on this thread, none accepted: step (2) of the rewiring order,
`Latent` re-shaped to Dev's meaning (`name`, `members [TypeName] []`, `sections [Text] []`, a factory), deriving `Request` and
implementing `proposal`, `subject` and `contents` against the held ontology by the five accepted cases, the user `Create` and `Update`
re-parented to `Request`. The journal is current through chapter 172; uncovered is what follows source line 4505 of session
`a235244f-…` and this session. EgoActor and scripts/inspect-type.scala observed only; activation and .dcon deferred; PON suspended;
#11 paused.

**`Latent` is a concrete request in Dev's meaning, reading the held ontology by the five accepted cases; `Create` and `Update`
derive `Request` directly (2026-12-24, Claude Code; GitHub #12, the owning issue, untouched).** Step (2) of the rewiring order,
brought after beca13b (committed and pushed by Dev, 1d4b133..beca13b). MEASURED: `Latent` was the old candidate shape (`definition`,
`members [TypeDefinition]`, abstract, no factory), `Create` and `Update` derived it, Initialization typed three dyns by it while
calling them with the user `Create`, and four suites pinned the shape. Dev accepted "Accept, build it", the two readings outside the
five cases included: a name not held WITH sections comes into being with those specifics; a skeleton's member is placed in the
domain whose package it carries. BUILT: `draco.dreams.user.Latent` carries `fix name TypeName`, `fix members [TypeName]`, `fix sections
[Text]` and a factory defaulting the two lists, derives `Request` and implements its three dyns through the globals on `Request` —
`proposal`: `present` is the accepted ontology when it defines the name, else `Request.creating`; with sections `Request.updating`,
else with members `declaring` (the skeleton: `arriving` names placed by `Request.creating`, `leaving` held members no longer listed
DEREFERENCED by `Request.deleting`, two recursive dyns in Initialization's `order` idiom), else `present`; `subject` the named
definition as the proposal holds it, `contents` the named domain's members. A held name alone proposes the accepted ontology itself,
so the Editor's `changing` is false and nothing is delivered; every case is idempotent. `Create` and `Update` are `from Request`,
bodies unchanged; Initialization's three dyns take `draco.dreams.user.Create` and its record drops `Latent`. Four trios re-parsed and
regenerated in the §6 order, stable, `DrakeCLI check` drift 0; no engine change; nothing else wired — a `Latent` flows through the
Editor as it stands because its message type is `Request`, judged by draco's five rules alone. TWO FACTS the build showed: the
application is LAZY end to end, so a section the parser refuses raises on the first read of the member it would have changed, not
from `proposal` (step (3) makes it `UpdateMalformed`'s Problem); and Evrete logs a skipped insert for a Latent the Editor inserts,
no rule of its knowledge declaring the type, harmless until one does. `LatentTest` (6) is the 104th suite: the trio, the shape, the
skeleton over Draco and Base, the re-declared skeleton with a dereference ProblemsOf judges, sections and the three one-name cases,
and the Editor as it stands (a skeleton accepted and delivered, the repeat accepted delivering nothing, a dereference that would
orphan a derived member denied naming it, two ontologies delivered in all); DreamsTest, EditorTest and InitializationTest restated.
Three test corrections before the run, none of the tree's (the factory's `_sections` name; two equalities on generated instances
compared by JSON shape; the parser's RuntimeException). Direct run of every discovered suite on compiled classes with current main,
mods and test resources on the loader roots, the class directory first on the classpath: 1468 tests / 105 suites including
discovery, zero failed, canceled, ignored, pending or aborted, green on its first full run; the six counts Latent's lines add to
move (Element 1395, Expression 837, Slot 1371, TypeForm 2609, type leaves 2012, host text 21 of 4022), every other headline
identical to the direct run of beca13b; the tree afterwards held the intended changes only. Dev's first full gate on 2026-12-24: 1468 tests, zero failed, canceled, ignored or pending, every headline identical to the direct run, green on its first run; the baseline is 1468 / 104. Committed by Dev as cf1fb73 and pushed the same day (beca13b..cf1fb73, 22 files). Record
`git-record-2026-12-24-1840`. NEXT on this thread, none accepted: step (3), `UpdateMalformed` over `Latent` in `editor`, registered
by the Editor. The journal is current through chapter 172; uncovered is what follows source line 4505 of session `a235244f-…` and
this session. EgoActor and scripts/inspect-type.scala observed only; activation and .dcon deferred; PON suspended; #11 paused.

**The parser's refusal is data on a `Latent`; `LatentMalformed` is the Editor's one command rule for the `Latent` reading (2026-12-24,
Claude Code; GitHub #12, the owning issue, untouched).** Step (3) of the rewiring order, after cf1fb73 (committed and pushed by Dev,
beca13b..cf1fb73). MEASURED: the Editor registered eleven rules, its own five each joining a verb with `draco.dreams.editor.Accepted`;
its knowledge declared the five verbs, `Accepted`, `TypeDefinition`, `DomainType`, `DomainOntology` and `Problem` as fact types and
not `Latent`, hence Evrete's skipped insert; `Latent` a sibling of the verbs under `Request` since cf1fb73, so declaring it makes no
inheritance pair; the Dreams-package `UpdateMalformed` standing, so that name would collide in `editor`; `LatentMalformed` free. The
lazy path mattered: the Editor binds `subject` strictly before firing, so a malformed Latent raised inside the actor before any rule
saw it. Dev accepted "Accept, build it". BUILT: `Latent` gains `present(accepted)` (the accepted ontology when it defines the name,
else `Request.creating`) and `refusals(accepted)` (`Request.refusals` against that form, one text per refused section); `proposal`
applies sections only when the refusals are empty and otherwise proposes the accepted ontology itself, so nothing is read lazily and
the Editor's `changing` is false; `declaring`'s parameter is `base`. `draco.dreams.editor.LatentMalformed` joins `var l Latent`
(bare, recorded) with `var a draco.dreams.editor.Accepted` on `!l.refusals(a.ontology).isEmpty` and inserts one Problem per reason
naming the Latent's type; the Editor registers it beside its five, twelve patterns, and lists it as its tenth member; nothing else in
the actor changes; the Dreams-package `UpdateMalformed` stays as scaffolding until step (4). Three trios regenerated in the §6 order
(LatentMalformed compiled before the Editor), stable, `DrakeCLI check` drift 0; no engine change. The generated rule declares `Latent`
as a fact type, so the skipped-insert warning for a Latent is gone. REJECTED: retiring the Dreams `UpdateMalformed` now to keep its
name; reordering the Editor's bindings. TESTS: LatentTest's lazy-raise case becomes refusals as data (the proposal the accepted
ontology by reference, a name not yet held judged against its initial form), its Editor case gains a malformed Latent denied with the
parser's message and the state unchanged; EditorTest gains the trio's two gates and pins ten members, twelve rules and the new rule's
variables; DreamsTest's pin of the Editor's member count moves to ten, the one failure of the first full run (1472 of 1473), nothing
of the tree's. One corpus type added, mods: parse scope 139 + 88, surface losses 0 across 227 types, 30 rule sections, Uses 119,
Definition 227 from 622 sections, Element 1406 (1727 lines), Expression 842 (638 trees, 204 leaves), Slot 1379, TypeForm 2620 (600
trees, 2020 leaves), type leaves 2020, host text 21 of 4049; every other headline identical to the direct run of cf1fb73. Second
direct run of every discovered suite on compiled classes with current main, mods and test resources on the loader roots, the class
directory first on the classpath: 1473 tests / 105 suites including discovery, zero failed, canceled, ignored, pending or aborted;
the tree afterwards held the intended changes only. Dev's first full gate on 2026-12-25: 1473 tests, zero failed, canceled, ignored or pending, every headline identical to the direct run, green on its first run; the baseline is 1473 / 104. Committed by Dev as 04b0c1e and pushed the same day (cf1fb73..04b0c1e, 18 files). Record `git-record-2026-12-24-2052`. NEXT on this thread,
none accepted: step (4), the explicit verbs and the four Held/Unheld rules retired, Initialization sending `Latent`s, the
Dreams-package scaffolding of December 19 retired with the full spellings it forced. The journal is current through chapter 172;
uncovered is what follows source line 4505 of session `a235244f-…` and this session. EgoActor and scripts/inspect-type.scala observed
only; activation and .dcon deferred; PON suspended; #11 paused.

**The Dreams-package scaffolding of December 19 is retired; the spellings it forced revert to the compact form (2026-12-25, Claude
Code; GitHub #12, the owning issue, untouched).** The first half of step (4) of the rewiring order, after 04b0c1e (committed and
pushed by Dev, cf1fb73..04b0c1e). MEASURED: step (4) as the handoff named it held two independent pieces — the fourteen Dreams-package
trios (`Command` and its four verbs, `Answer`, `Accepted`, `Denied`, `Held`, the five rules `CreateTaken`, `ReadUnknown`,
`UpdateUnknown`, `DeleteUnknown`, `UpdateMalformed`), read by nothing in the live path, listed by Dreams, named in two Drake.scala
comments, pinned by CommandTest (14), AnswerTest (10), CommandRulesTest (15) and ProposalTest (4), every capability of theirs moved
already (the globals onto `user.Request`, the held fact the editor's `Accepted`, the malformed-section rule `LatentMalformed`); and
the live path, Initialization sending `user.Create` with whole definitions and the Editor's four Held/Unheld rules, whose retirement
needs a `Latent`-sending Initialization and so a design question first (a `Latent` carries names and drake text, not definitions).
Recommended as two increments, the pure removal first; Dev accepted "Accept, build it". BUILT: the fourteen trios deleted (42 files),
`Dreams` listing `Initialization` alone, the two comments naming `Request.updating` and `LatentMalformed`; THE FORCED SPELLINGS REVERT,
ResolutionRecordTest requiring it in the same increment (the compact form writes a unique simple name bare): `Create` bare and
recorded at twelve sites in Initialization and in the four Held/Unheld rules (each verb), `Accepted` bare and unrecorded at seven
sites in the Editor, GenerateRequested, LatentMalformed and the four rules; nine JSON re-parsed and nine Scala regenerated on the
compiled engine with the retired classes removed from the overlay first (§6: `shadowedByHost` spells a name bare only once no other
class of that simple name is on the classpath), every file stable, `DrakeCLI check` drift 0 over main and mods; no engine change
beyond the comments. TESTS: the three suites deleted, their refusal cases LatentMalformed's since 04b0c1e; ProposalTest restated as
`draco.dreams.user.RequestTest` over the globals themselves (`Request.creating`, `updating`, `deleting`, `definitionOf`, `Drake.update`
and `Drake.refusals`, a `Latent` of a held name alone proposing what is held by reference); DreamsTest's three pins of Dreams' members
move to Initialization alone; EditorTest's pin of LatentMalformed's variables reads `Accepted` bare, the one failure of the focused
run (92 of 93), restated before the full run. The recommendation had counted CommandRulesTest at 13; it held 15, so the run is two
below the predicted 1394. Fourteen corpus types fewer, all mods: parse scope 139 + 74, surface losses 0 across 213 types, 25 rule
sections, Uses 105, Definition 213 from 575 sections, Element 1352 (1659 lines), Expression 827 (624 trees, 203 leaves), Slot 1328,
TypeForm 2546 (595 trees, 1951 leaves), type leaves 1951, host text 21 of 3997; every other headline identical to the direct run of
04b0c1e. Direct run of every discovered suite on compiled classes with current main, mods and test resources on the loader roots, the
class directory first on the classpath: 1392 tests / 102 suites including discovery, zero failed, canceled, ignored, pending or
aborted, green on its first full run; the per-suite diff against 04b0c1e's run is exactly the retirement (the three suites, the
rename, DrakeGenTest 227 to 213, DrakeParseTest 469 to 441), every other count identical; the tree afterwards held the intended
changes only, the deletions and the rename staged, so the commit takes no pathspec (§1). Dev's first full gate on 2026-12-25: 1392
tests, zero failed, canceled, ignored or pending, every headline identical to the direct run, green on its first run; the baseline is
1392 / 101 (§1). Committed by Dev as ceab043 and pushed the same day (04b0c1e..ceab043, 82 files). Record `git-record-2026-12-25-1609`. NEXT on this thread, none accepted: the second half of step (4), its question put to Dev first — how the
eighteen canonical domains' specifics reach the Editor as `Latent` sections from Initialization — before the explicit verbs and the
Held/Unheld rules retire; then (5) the target's Problem rules as caller-supplied pairs, the User actor owning persistence. The
journal is current through chapter 172; uncovered is what follows source line 4505 of session `a235244f-…` and this session. EgoActor
and scripts/inspect-type.scala observed only; activation and .dcon deferred; PON suspended; #11 paused.

**Initialization sends `Latent`s: for each canonical domain its skeleton, then one whole-surface `Latent` per definition (2026-12-25,
Claude Code; GitHub #12, the owning issue, untouched).** The second half of step (4) of the rewiring order, after ceab043 (committed
and pushed by Dev, 04b0c1e..ceab043). The live path still ran on the explicit verbs — Initialization sending `user.Create` with whole
definitions, the Editor's four Held/Unheld rules judging them — and a `Latent` carries names and drake text, so the question put to Dev
first was how the eighteen canonical domains' specifics reach the Editor as sections. MEASURED: the client's ORDER needs definitions
(`owns`, `parents`, `ready` read members and named parents); a WHOLE SURFACE IS ONE SECTION — `Drake.update` reads every keyword-headed
section of the text it is given, and probed on compiled classes for six definitions `Drake.update(initial, [Drake.emit(td)])`, with
`initial` the name and its domain line, has no refusals and equals `Drake.parse(Drake.emit(td))` exactly, the loader's rooting the only
difference from the loaded form; and the SKELETON MUST COME FIRST, a domain's surface listing its members in `types` and a listed name
not yet held being a placeholder Completeness denies, where a skeleton's name is in its initial form, complete. Dev accepted "Accept,
build it" on: Initialization keeps taking the canonical domains as definitions, supplied and never loaded, orders them as today, and
for each domain in that order sends the skeleton (the domain's name with its members' names) and then one `Latent` per definition,
the domain's own included, whose one section is the definition's whole drake surface through the engine's `draco.Drake.emit`;
`Create`, `Read`, `Update`, `Delete` and the Held/Unheld rules stay until the live path runs on `Latent` alone. REJECTED:
Initialization taking drake text (the parser inside the client, persistence on the client where step (5) gives it to the User actor);
a `Latent` carrying definitions. BUILT, one trio: `fix messages [Latent]`, bound once in the factory as `ordered.flatMap(\l ->
latents(l))`; `skeleton`, `specifics` (`Latent(td.typeName, [], [draco.Drake.emit(td)])` for the domain's own definition and each
member) and `latents`; `run` takes `(Latent -> ())` and sends `messages`; `complete` counts them; `domains` and the ordering still
typed by the user `Create`, the carrier of a definition with its members until the verbs retire. JSON `DrakeCLI parse` (every value a
full tree, the lambda inside the list literal included), Scala `GeneratorCLI generate`, stable, `DrakeCLI check` drift 0; no engine
change; HostTextTest's seams unchanged (`draco.Drake.emit` is a host binding, not host syntax). 182 messages over the eighteen
domains (18 skeletons, 164 surfaces: 18 domain definitions and 146 members), every one accepted by the Editor as it stands, the
ontology defining the client as before. THE ROOTING: a definition held from a `Latent` is the PARSED form, not rooted — the initial
form a skeleton creates is unrooted already, and rooting is the loader's convention for a file; so the held `derivations` carry no root
edges and a domain depends on Draco through a named parent only (Base through Cardinal → Primal, the pin unchanged), while `ordered`
is unchanged because the client orders the supplied, loaded definitions. InitializationTest +1 (the messages: count, Draco's skeleton
first, per domain the skeleton then the surfaces each equal to `Drake.emit(td)`, the client declaring itself), the run's completion
counting `messages`, the JSON round-trip asserting `messages` is not carried; the seven tests take about five seconds. No corpus type
or suite added. Direct run of every discovered suite on compiled classes with current main, mods and test resources on the loader
roots, the class directory first on the classpath: 1393 tests / 102 suites including discovery, zero failed, canceled, ignored,
pending or aborted, green on its first full run; the per-suite diff against ceab043's run is InitializationTest 6 to 7 alone; the
headlines that move, by the eleven added lines: Element 1363 (1679 lines), Expression 831 (628 trees, 203 leaves), Slot 1339, TypeForm
2563 (601 trees, 1962 leaves), type leaves 1962, host text 21 of 4019; every other headline identical to the direct run of ceab043; the
tree afterwards held the intended changes only. Dev's first gate on 2026-12-27: 1392 passed and 1 failed, `domains.terrestrial.TerrestrialChainTest`, an
example actor test the increment does not touch, on its fixed 300 ms wait, every headline identical to the direct run; the rerun
followed the bounded wait of the next paragraph. Dev's gate on 2026-12-28, one run over both changes: 1393 tests, zero failed, canceled, ignored or pending, every headline identical to the direct run, green on its first run, TerrestrialChainTest again the first suite of the forked process and passing; the baseline is 1393 / 101 (§1). Record `git-record-2026-12-25-2117`. NEXT on this thread, none
accepted: the explicit verbs and the four Held/Unheld rules retired, Initialization's carrier no longer the user `Create`; then (5) the
target's Problem rules as caller-supplied pairs, the User actor owning persistence. The journal is current through chapter 172;
uncovered is what follows source line 4505 of session `a235244f-…` and this session. EgoActor and scripts/inspect-type.scala observed
only; activation and .dcon deferred; PON suspended; #11 paused.

**The six example actor tests wait on what they assert; a fixed sleep failed the gate once (2026-12-27, Claude Code; no owning issue,
surfaced in conversation, none filed).** Dev's gate for the Initialization increment passed 1392 tests and failed one,
`domains.terrestrial.TerrestrialChainTest` — `recorded.exists(_.contains("NX5500")) was false` — every headline identical to the direct
run. The test sends one intent into an actor system, sleeps a fixed 300 ms and reads the sink; the increment changes nothing under
`domains`; the suite was the first to run in the freshly forked test process. MEASURED with a probe that polls: the report reaches the
sink 82 to 88 ms after the send on an idle machine and 126 to 170 ms on a saturated one, the suite green five times of five alone and in
the full direct run; a miss past 300 ms was NOT reproduced, so the race is the mechanism shown. Dev accepted "Accept, build it" on a
bounded wait in the six tests of that shape, as its own commit. BUILT, test support only: `src/test/scala/domains/BoundedWait.scala` —
`until(done, seconds = 10)` polls every 5 ms to a deadline, the test's own assertions failing as before when it passes; the Terrestrial,
Marine and Ethereal chain tests and WorldAssemblyTest wait on the sink they assert. ONE DEVIATION from the accepted wording, found while
building and reported: the two aerial tests cannot poll their sink, the aerial `Consumer` writing it only on its stop signal, so
`BoundedWait.counting` wraps the Consumer's behavior in an interceptor counting each message after it is handled, and AerialActorTest
and AerialAssemblyTest wait on that count; the generated Consumer and the assembly are unchanged. LEFT ALONE: `draco.DracoActorTest`
(a fixed 1000 ms, the same kind of race with a larger margin, observed) and `draco.NaturalActorTest` (100 ms, asserting nothing). The
six suites: three idle runs and four runs under 48 busy processes green. Direct run of every discovered suite on compiled classes
with current main, mods and test resources on the loader roots, the class directory first on the classpath: 1393 tests / 102 suites
including discovery, zero failed, canceled, ignored, pending or aborted, green on its first run, every headline identical to the
direct run of the Initialization increment; no test added, the baseline stays 1393 / 101. Dev's gate on 2026-12-28, one run over both changes: 1393 tests, zero failed, canceled, ignored or pending, every headline identical to the direct run, green on its first run, TerrestrialChainTest again the first suite of the forked process and passing. This commit carries the helper, the six tests and its record, the shared documents riding in
the Initialization commit that follows it. A SLIP while measuring: 24 load processes were not stopped by a malformed stop command and
ran about five minutes before being stopped by process id. Record `git-record-2026-12-27-1109`. NEXT, none accepted: the explicit
verbs and the four Held/Unheld rules retired, Initialization's carrier no longer the user `Create`. The journal is current through
chapter 172; uncovered is what follows source line 4505 of session `a235244f-…` and this session. EgoActor and
scripts/inspect-type.scala observed only; activation and .dcon deferred; PON suspended; #11 paused.

**The journal is current through chapter 178 (2026-12-28, Claude Code; Dev answered "Journal first").** After Dev's gate of December 28
(1393 green over both changes) the two commits were handed over and landed, committed and pushed by Dev: 83696c4 (the bounded wait of
the six example actor tests, 8 files) and ce83a34 (Initialization sending `Latent`s with the shared documents, 10 files),
ceab043..ce83a34. The journal, seven commits behind, was recommended before the next rewiring point and Dev chose it. Chapters 173–178
cover the range from the open turn of chapter 172 through Dev's "Journal first" of December 28, from THREE original session records:
the close of session `a235244f-…` (268664e committed, the rewiring's order and first point, Dev's question on when to hand off);
`64e67897-…`, a continuation record of it that holds the handoff exchange (1d4b133); and session `e921d899-…`, the one that received
the handoff (beca13b, cf1fb73, 04b0c1e, ceab043, and the Initialization and bounded-wait increments through their green gate). 49
records, 25 Dev-side (12 assertive, 13 responsive) and 24 final replies: 23 completed exchanges, one interrupted turn, one reply to an
automated event and the answer itself as the open turn; five compaction boundaries in the range, each on the receipt of a paste, with
originals on both sides and no summary quoted; every record matched on uuid, timestamp and text hash, every quoted text checked
verbatim against its chapter by script; one extract and audit under `draco-dev-journal/sources/`
(`claude-2026-12-23-to-28-three-sessions-rewiring`). Nothing in the range describes the CUI message domains. The markers advance to
chapter 178: each chapter's Status was read against this file and README, whose dated paragraphs already carry every increment. WHAT
THE ORIGINALS HOLD that no summary did: Dev's hand-off question of December 23 was sent TWICE — "When should we hand-off to a new
work-session? Can the context in this work-session support continuing without disadvantage over over a new one?", interrupted after
seventeen seconds with no reply, and sent again ten seconds later without the doubled word, the second sending opening a
continuation record that carries the earlier session's context from its last compaction; the handoff exchange is in that second file,
not the first. Dev pasted the handoff commit's output into the handed-off session the next morning, after the new session's first
reply had found the commit in place. Five of Dev's six acceptances in the rewiring thread are buttons and one ("Accept, build it" for
`LatentMalformed`) is typed, no box having been shown. One figure in a reply is wrong as written (a "before" TypeForm count of 2546
for 2620, chapter 177) and is reproduced with a note. ONE DURABLE LESSON carried to §1: a new file must be staged before a
path-scoped commit run from a terminal (the refused block of December 24, chapter 174). Documentation only (record
`git-record-2026-12-28-1010`): no build, source, definition or test change, no sbt, no tracker action; the baseline stays 1393 / 101.
Uncovered is what follows source line 3648 of session `e921d899-…`: Dev's paste of the two commits and this update. NEXT, none
accepted: the explicit verbs `Create`, `Read`, `Update` and `Delete` and the four Held/Unheld rules retired, Initialization's carrier
of a definition with its members no longer the user `Create`; then the target's Problem rules as caller-supplied pairs and the User
actor owning persistence. EgoActor and scripts/inspect-type.scala observed only; activation and .dcon deferred; PON suspended; #11
paused.

**Initialization takes the canonical definitions flat and reads the domains from them; the user `Create` leaves the client
(2026-12-28, Claude Code; GitHub #12, the owning issue, open and untouched).** The next point of the rewiring after aa1c22a (journal
chapters 173–178; committed and pushed by Dev on 2026-12-28, ce83a34..aa1c22a, 15 files). What is left of step (4) is the retirement
of the explicit verbs and the four Held/Unheld rules. MEASURED: in the definitions the verbs are read by three things only —
`Initialization`, typing its supplied domains and its ordering by the user `Create`; the Editor, registering and listing the four
rules; `User`, listing the four verbs — and in the tests by EditorTest (53 sites), GenerationTest (4), InitializationTest (2) and
DreamsTest's pins; for Initialization `Create` was only a carrier, nothing having been sent as one since ce83a34; and the definitions
already say what the carrier said — over the eighteen canonical domains, of the 164 definitions exactly 18 self-declare and they are
the 18 domains, every one of the 146 members points at its own domain, and grouping the flat list by that pointer reproduces each
domain's members in the supplied order, 18 of 18. So the point was two pieces and the first was recommended alone; Dev accepted
"Accept, build it". BUILT, one trio: the factory takes `par definitions [TypeDefinition] []`, supplied and never loaded; `fix domains
[TypeDefinition]`, bound once, is the supplied definitions that self-declare, in the order supplied; `dyn members(domain)` is the
supplied definitions whose domain pointer names it, other than its own definition; `owns`, `parents`, `ready`, `order`, `ordered`,
`skeleton`, `specifics` and `latents` are typed by the domain's own definition, their logic unchanged; the record drops `draco dreams
user Create` and gains `draco TypeDefinition`. WHAT IT SENDS DOES NOT CHANGE: the same 182 `Latent`s in the same order, every one
accepted by the Editor as it stands. JSON `DrakeCLI parse`, Scala `GeneratorCLI generate`, stable, `DrakeCLI check` drift 0 over main
and mods; no engine change; the client's codec carries `definitions` alone. ONE BEHAVIOUR, flagged and built as stated: a supplied
definition whose domain is not among the supplied belongs to no group and is not sent. NOT CHANGED: the four verbs, the four
Held/Unheld rules, the Editor, `User` — after this only the Editor's rules and `User`'s member list name the verbs in the
definitions. REJECTED: `[DomainType]` as the carrier (no codec, so the client would lose its own codec and JSON round-trip); a new
carrier type in Dreams (a definition repeating what the definitions state); this together with the retirement. InitializationTest
restated and +1 (the grouping: one domain per self-declaring definition, each domain's members equal to its dictionary's in order,
an orphan left unsent); the eight tests take under five seconds, as the seven did. Direct run of every discovered suite on compiled
classes with current main, mods and test resources on the loader roots, the class directory first on the classpath: 1394 tests / 102
suites including discovery, zero failed, canceled, ignored, pending or aborted, green on its first full run; the per-suite diff
against the run of ce83a34's tree is InitializationTest 7 to 8 alone; the headlines that move, by the client's eight added lines:
Element 1368 (1687 lines), Expression 833 (630 trees, 203 leaves), Slot 1344, TypeForm 2572 (605 trees, 1967 leaves), type leaves 1967, host text 21 of 4037; every other headline identical; the tree afterwards held the intended changes only. Dev's first full gate on 2026-12-28: 1394 tests, zero failed, canceled, ignored or pending, every headline identical to the direct run, green on its first run; the baseline is 1394 / 101 (§1). Committed by Dev as 962cd34 and pushed the same day (aa1c22a..962cd34, 11 files). Record
`git-record-2026-12-28-1021`. NEXT on this thread, none accepted: the retirement itself — the four verbs and four rules deleted, the
Editor registering eight rules, `User` listing `Generate`, `Latent`, `Request` and `Response`, EditorTest and GenerationTest restated
over `Latent`; then (5) the target's Problem rules as caller-supplied pairs, the User actor owning persistence. The journal is
current through chapter 178; uncovered is what follows source line 3648 of session `e921d899-…`. EgoActor and
scripts/inspect-type.scala observed only; activation and .dcon deferred; PON suspended; #11 paused.

**The explicit user verbs and the four Held/Unheld rules are retired; a request is a `Latent` or a `Generate` (2026-12-28, Claude
Code; GitHub #12, the owning issue, open and untouched).** The last piece of step (4) of the rewiring, after 962cd34 (Initialization
taking the canonical definitions flat; committed and pushed by Dev on 2026-12-28, aa1c22a..962cd34, 11 files). MEASURED: outside
their own eight trios the verbs and the four rules were named by `User.drake`, `Editor.drake` and three suites, no hand-written
engine file among them; and PROBED through the Editor on compiled classes with `Latent`s alone, each of EditorTest's verb cases is
reached — Completeness by a domain's `types` section listing a name nothing declared, DerivationResolvable by a `type … from` section
naming an undefined parent, SelfDeclaration by a domain's `domain` section naming another definition, a cross-domain parent resolving
once held, a re-declared skeleton that would orphan a dependent denied naming it, a held name alone reading. Dev accepted "Accept,
build it" with three consequences stated: a name not held, sent alone, comes into being where `ReadUnheld` answered a Problem (the
fifth case accepted on 2026-12-22); Uniqueness is not reachable through a `Latent`, a name living in the one domain its package
names (the rule stays registered, pinned by UniquenessRulesTest and ProblemsOfTest); no request removes a domain once `Delete` is
gone (Dev's decision of 2026-12-23). BUILT: eight trios deleted, 24 files — `draco.dreams.user.Create`, `Read`, `Update`, `Delete`
and `draco.dreams.editor.CreateHeld`, `ReadUnheld`, `UpdateUnheld`, `DeleteUnheld`; the Editor lists six members (`Accepted`,
`Actual`, `Generated`, `GenerateRequested`, `LatentMalformed`, `TransformBinding`) and registers eight rules (core's six,
`GenerateRequested`, `LatentMalformed`), nothing else in the actor changed; `User` lists `Generate`, `Latent`, `Request`, `Response`.
JSON `DrakeCLI parse`, Scala `GeneratorCLI generate` with the retired classes off the overlay first, stable, `DrakeCLI check` drift 0
over main and mods; no engine change; no other definition's compact form moved. NOT CHANGED: `Request` and its nine globals, `Latent`,
the Generate path, `Response`, `Actual`, `Accepted`, `LatentMalformed`, Initialization, `DomainOntology.excluding`. TESTS: EditorTest
restated over `Latent`, the same sixteen named tests, with `deriving` and `listing` building requests from drake text; GenerationTest's
four verb sites send `Latent`s, every assertion unchanged; DreamsTest's lists and pins; and three corpus LOWER BOUNDS restated, the
failures of the first full run (1351 of 1354), nothing of the tree's — RuleAspectTest's rule sections 24 to 21, TypeSpellingOfTest's
definitions 207 to 205, ValueSpellingOfTest's 210 to 205. OBSERVED, none acted on: a SECTION sent again is parsed into an equal
definition and the Editor, whose `changing` compares the domains it holds by instance, delivers the equal ontology again, as the
retired `Update` always did (a skeleton sent again proposes the held ontology itself and delivers nothing); a skeleton cannot
dereference a domain's LAST member, a `Latent` with no members being a name alone; a `domain` section sent for a held MEMBER
re-points its domain line and no rule objects (the reciprocity gap of 2026-10-09). Direct run of every discovered suite on compiled
classes with current main, mods and test resources on the loader roots, the class directory first on the classpath: 1354 tests / 102
suites including discovery, zero failed, canceled, ignored, pending or aborted, green on its second run; the per-suite diff against
the run of 962cd34's tree is exactly the retirement (DrakeGenTest 213 to 205, DrakeParseTest 441 to 425, DreamsTest 24 to 16,
EditorTest 38 to 30); the recommendation had estimated about 1352. Headlines, eight mods definitions fewer: parse scope 139 + 66, surface losses 0 across 205 types, 21 rule sections, Uses 97, Definition 205 from 547 sections, Element 1300 (1583 lines), Expression 807 (609 trees, 198 leaves), Slot 1284, TypeForm 2484 (593 trees, 1891 leaves), type leaves 1891, host text 21 of 3966; the main-corpus
headlines unchanged; the tree afterwards held the intended changes only. Dev's first full gate on 2026-12-28: 1354 tests, zero failed, canceled, ignored or pending, every headline identical to the direct run, green on its first run; the baseline is 1354 / 101 (§1). Committed by Dev as 795c597 and pushed the same day (962cd34..795c597, 43 files). Record `git-record-2026-12-28-1101`. WITH THIS step (4) is
complete: the live path, the Editor's rules and the User vocabulary run on the `Latent` reading alone, and the §3 paragraphs on Read,
Delete, Create and Update and the Editor's intent rules are history (noted there). NEXT on this thread, none accepted: step (5), the
target's Problem rules as caller-supplied pairs with draco's until a bridge, and the User actor owning persistence. The journal is
current through chapter 178; uncovered is what follows source line 3648 of session `e921d899-…`. EgoActor and
scripts/inspect-type.scala observed only; activation and .dcon deferred; PON suspended; #11 paused.

**The journal is current through chapter 180 (2026-12-28, Claude Code; Dev answered "Journal first").** After 795c597 (the explicit
user verbs and the four Held/Unheld rules retired; Dev's gate 1354 green, every headline identical to the direct run; committed and
pushed by Dev on 2026-12-28, 962cd34..795c597, 43 files) step (4) of the rewiring was complete, and the journal, three commits
behind, was recommended before step (5); Dev chose it. Chapters 179–180 cover the range from the open turn of chapter 178 through
Dev's "Journal first" of midday December 28, from the original record of session `e921d899-…`: 17 records, 9 Dev-side (4 assertive, 5
responsive) and 8 final replies, 8 completed exchanges, the answer itself the open turn; three background task notifications and a
local `/compact` command are user-role records that are no message of Dev's, excluded with five progress texts; two compaction
boundaries in the range, one automatic and one Dev's own `/compact` between the gate of 962cd34 and its commit, with originals on both
sides of each and no summary quoted; every record matched on uuid, timestamp and text hash, every quoted text checked verbatim
against its chapter by script; one extract and audit under `draco-dev-journal/sources/`
(`claude-2026-12-28-flat-definitions-and-verbs-retired`). Three commits are covered: aa1c22a, 962cd34, 795c597. Nothing in the range
describes the CUI message domains. The markers advance to chapter 180: each chapter's Status was read against this file and README,
whose dated paragraphs already carry both increments. WHAT THE ORIGINALS SHOW: all four of Dev's messages in the range are button
replies, nothing typed; two replies carry a figure the same or the next reply corrects (a commit's file count, 16 for 15; an
estimate of about 1352 tests for 1354), reproduced as written; and two of the exchanges did not run as one turn, each ending on a
progress text while a direct run was in the background and resumed by the app's notice of its exit. Documentation only (record
`git-record-2026-12-28-1210`): no build, source, definition or test change, no sbt, no tracker action; the baseline stays 1354 / 101.
Uncovered is what follows source line 5351 of session `e921d899-…`: this update. NEXT, none accepted and nothing measured: step (5),
the target's Problem rules as caller-supplied pairs with draco's own until a bridge, and the User actor owning persistence. Observed
and unrecommended: a section sent again re-delivers an equal ontology; a skeleton cannot dereference a domain's last member; a
`domain` section on a held member re-points its domain line with no rule objecting. EgoActor and scripts/inspect-type.scala observed
only; activation and .dcon deferred; PON suspended; #11 paused.

**The bridge: a target is judged by draco's rules until its ontology holds a definition deriving `Bridge`, then by the Problem rules
its caller supplied (2026-12-28, Claude Code; GitHub #12, the owning issue, open and untouched).** The first increment of step (5),
after a32b8db (journal chapters 179–180; committed and pushed by Dev on 2026-12-28, 795c597..a32b8db, 11 files). The design is
Dev's of 2026-12-18 and 2026-12-19 (the dated paragraph of December 15–19 above, points 3 to 5): Problem rules owned by the target,
supplied as pairs by the minting caller, draco's rules in effect until a bridge rule, the bridge a derivation mark, switch as
REPLACE. MEASURED: the Editor builds ONE knowledge in `start` and a session per message (the reply of December 18 had said a
knowledge per command), and a knowledge per judgment costs about 160 ms against about 27 ms a message, so the two rule sets are two
knowledges built once; no rule definition in the corpus derives a type, and probed through the Editor with `Latent`s one that does
is accepted, the held ontology projects the edge, and DerivationResolvable refuses it when the parent's domain is not held; `Bridge`
was free as a simple name; `TransformBinding` already carries the pair form. Dev accepted "Accept, build it" with three readings:
the message that introduces the bridge is judged by draco's rules; a held bridge with no pairs supplied does not switch; the
ownership check is the next point. BUILT: `draco.dreams.user.Bridge`, one new trio, the abstract mark, listed by `User` (five
members), placed there because a target must hold the mark's domain and `User` has no parents outside itself;
`editor.Accepted` gains `dyn bridged`, the held ontology having a derivation edge whose parent is the mark; the Editor's factory
takes `par problemRules [(TypeDefinition, RuleType)] []`, its `start` builds a second knowledge `own` (the pairs by one `foreach`,
then `CollectProblems`, `GenerateRequested`, `LatentMalformed`), and its message body opens the session on `regime`,
`guard(bridged).ifThenElse(own, rules)` with `bridged` strict, `problemRules.nonEmpty && held.bridged`. JSON `DrakeCLI parse`,
Scala `GeneratorCLI generate` in the §6 order, stable, `DrakeCLI check` drift 0 over main and mods; no engine change. UNCHANGED
for every existing caller: no corpus definition derives the mark and the pairs default to none; Initialization's client sends 175
`Latent`s, the mark being one more definition of `User` [CORRECTED 2026-12-28 with the journal update: this read 183, a figure derived from the 182 of 962cd34 and never counted; the retirement of 795c597 had taken eight definitions out, so the client sent 174 after it and 175 here, counted on compiled classes]. NOT BUILT, flagged: the pairs are not matched against the rule definitions
the ontology holds. TESTS: EditorTest +2 (the bridge over a target of Draco and User with one hand-built supplied rule — Completeness
before, the supplied rule instead after; and no switch without pairs, no bridge without `User` held), DreamsTest +2 (the trio). A
HARNESS SLIP: the first focused run aborted on compiled callers stale against the factory's new signature (§6). Direct run of every
discovered suite on compiled classes with current main, mods and test resources on the loader roots, the class directory first on
the classpath: 1361 tests / 102 suites including discovery, zero failed, canceled, ignored, pending or aborted, green on its first
full run, the figure estimated; per-suite diff DrakeGenTest 205 to 206, DrakeParseTest 425 to 427, DreamsTest 16 to 18, EditorTest
30 to 32; parse scope 139 + 67, surface losses 0 across 206 types, Definition 206 from 549 sections, Element 1310 (1593 lines), Expression 817 (619 trees, 198 leaves), Slot 1290, TypeForm 2493 (595 trees, 1898 leaves), type leaves 1898, host text 21 of 3991; every other headline identical; the tree afterwards held the intended changes only. Dev's first full gate on 2026-12-28: 1361 tests, zero failed, canceled, ignored or pending, 101 suites, every headline identical to the direct run, green on its first run; the baseline is 1361 / 101 (§1). Record
`git-record-2026-12-28-1228`. OBSERVED, not pursued: unscoped generation of the probe's rule wrote its cross-package parent bare with no import. NEXT on
this thread, none accepted: the ownership check of the supplied pairs, then the User actor owning persistence. The journal is
current through chapter 180; uncovered is what follows source line 5351 of session `e921d899-…`. EgoActor and
scripts/inspect-type.scala observed only; activation and .dcon deferred; PON suspended; #11 paused.

**Ownership of the supplied Problem rules: the bridge is denied until every supplied rule is held as a rule (2026-12-28, Claude
Code; GitHub #12, the owning issue, open and untouched).** The second increment of step (5), after 738cbd3 (the bridge; Dev's gate
1361 green, 101 suites, every headline identical to the direct run; committed and pushed by Dev on 2026-12-28, a32b8db..738cbd3, 21
files). The bridge had left the supplied pairs unmatched against the ontology, and December 18's "a Problem at minting" cannot hold
for an ontology that starts empty; the point was WHEN the check is judged. MEASURED: Generate's binding is matched by content; an
Editor rule's condition reads facts only, so supplied data is read in its action from the session; the one `DomainOntology` fact of
a session is the provisional ontology; `Request.definitionOf` gives a held definition by name; `ProblemRuleUnowned` was free as a
simple name; not probed before the recommendation. Dev accepted "Accept, build it" with three readings: owned is by name and package
with the held definition carrying a rule section, not by content; before a bridge nothing is checked; no reverse check. BUILT:
`draco.dreams.editor.ProblemRuleUnowned`, one new trio, `var o DomainOntology`, its action reading `problemRules` from the session
and, when pairs were supplied and `Accepted(o).bridged`, inserting one Problem per pair whose definition the ontology does not hold
as a rule ("supplied Problem rule is not a rule the ontology holds"); the Editor lists it (seven members), registers it in both
knowledges (nine and four registrations) and puts the pairs on the session. JSON `DrakeCLI parse`, Scala `GeneratorCLI generate` in
the §6 order, stable, `DrakeCLI check` drift 0; no engine change; the rule generated and compiled as first authored. Judging the
PROVISIONAL ontology gives both effects from one rule: the bridge's own message is denied naming each supplied pair not yet a rule
(rules first, the bridge last), and after the bridge a skeleton that drops a supplied rule is denied. A CONSEQUENCE, stated at the
recommendation: an Editor minted over an already bridged ontology with a pair it does not hold denies its messages naming the pair.
UNCHANGED for existing callers; Initialization's client sends 176 `Latent`s [CORRECTED 2026-12-28: this read 184, derived and not counted; counted on compiled classes it is 176, eighteen skeletons and 158 definitions]. TESTS: EditorTest +4 (the trio's two gates, ownership
through the Editor, the rule in a bare session), the bridge test restated to declare its supplied rule before the bridge, pins for
seven members and thirteen registrations; one failure in the first focused run was the test's own (a substring pin matching the
rule's name). Direct run of every discovered suite on compiled classes with current main, mods and test resources on the loader
roots, the class directory first on the classpath: 1368 tests / 102 suites including discovery, zero failed, canceled, ignored,
pending or aborted, green on its first full run, the figure estimated; per-suite diff DrakeGenTest 206 to 207, DrakeParseTest 427 to
429, EditorTest 32 to 36; parse scope 139 + 68, surface losses 0 across 207 types, 22 rule sections, Uses 98, Definition 207 from 553 sections, Element 1319 (1602 lines), Expression 825 (627 trees, 198 leaves), Slot 1295, TypeForm 2505 (600 trees, 1905 leaves), type leaves 1905, host text 21 of 4031; every other headline identical; the tree afterwards held the intended changes only. Dev's first full gate on 2026-12-28: 1368 tests, zero failed, canceled, ignored or pending, 101 suites, every headline identical to the direct run, green on its first run; the baseline is 1368 / 101 (§1). Record `git-record-2026-12-28-1751`. NEXT on this thread, none accepted: the User actor owning persistence. Open and unrecommended: matching a
supplied pair by content as well. The journal is current through chapter 180; uncovered is what follows source line 5351 of session
`e921d899-…`. EgoActor and scripts/inspect-type.scala observed only; activation and .dcon deferred; PON suspended; #11 paused.

**The journal is current through chapter 182 (2026-12-28, Claude Code; Dev answered "Journal first").** After bd12a87 (ownership of
the supplied Problem rules; Dev's gate 1368 green, 101 suites, every headline identical to the direct run; committed and pushed by
Dev on 2026-12-28, 738cbd3..bd12a87, 15 files) two of step (5)'s three pieces were in place, and the journal, two increments behind,
was recommended before the User actor and persistence; Dev chose it. Chapters 181–182 cover the range from the open turn of chapter
180 through Dev's "Journal first" of the evening of December 28, from the original record of session `e921d899-…`: 17 records, 9
Dev-side (4 assertive, 5 responsive) and 8 final replies, 8 completed exchanges, the answer itself the open turn; four progress
texts, two background task notifications and one compaction summary excluded; one compaction boundary in the range, inside the
bridge's build, with originals on both sides and no summary quoted; every record matched on uuid, timestamp and text hash, every
quoted text checked verbatim against its chapter by script; one extract and audit under `draco-dev-journal/sources/`
(`claude-2026-12-28-bridge-and-ownership`). Three commits are covered: a32b8db, 738cbd3, bd12a87. Nothing in the range describes
the CUI message domains. The markers advance to chapter 182: each chapter's Status was read against this file and README, whose
dated paragraphs already carry both increments. A CORgit-record-2026-12-28-1826TION the update found: the replies and records of 738cbd3 and bd12a87 gave
the number of `Latent`s Initialization's client sends as 183 and 184, derived from the 182 of 962cd34 and never counted; counted on
compiled classes it is 176 (eighteen domains, 158 definitions), so 174 after the retirement of 795c597 and 175 after the bridge;
the two paragraphs above and the handoff are corrected in place, the committed records left as they are. THE LESSON: a figure that
is derived is counted before it is written, or written as derived. WHAT THE ORIGINALS SHOW: all four of Dev's messages are button
replies; all five pastes answer a next-step question with the output itself. Documentation only (record `git-record-2026-12-28-1826`): no build, source,
definition or test change, no sbt, no tracker action; the baseline stays 1368 / 101. Uncovered is what follows source line 6391 of
session `e921d899-…`: this update. NEXT, none accepted and nothing measured: the User actor owning persistence, the last piece of
step (5). Open and unrecommended: matching a supplied pair by content. EgoActor and scripts/inspect-type.scala observed only;
activation and .dcon deferred; PON suspended; #11 paused.

**`Changes`: what the difference between two ontologies asks of an archive, as data (2026-12-29, Claude Code; GitHub #12, the owning
issue, open and untouched).** The first increment of the last piece of step (5), the User actor owning persistence, after a5df9cd
(journal chapters 181–182; committed and pushed by Dev on 2026-12-28, bd12a87..a5df9cd, 11 files). The first question was what the
User actor persists FROM. MEASURED: `User` is a domain with no actor section; `Response` carries `problems` alone and the definitions
sit on `editor.Actual`, which `User` may not name; and PROBED through the Editor with six `Latent`s, the answer alone does not say
what to persist — the Actual of a member coming into being carries that member while its domain's definition changed too (the
`types` list gained the name), the Actual of a skeleton that drops a member names nothing that left, a read delivers no ontology, a
section sent again re-delivers and differs in nothing — while the difference between two successive delivered ontologies holds all of
it; `draco.ContentSink` (core) already writes content at a root and a path and nothing dot-prefixes a file; `Changes` was free as a
simple name. Dev accepted "Accept, build it" on one definition and no actor or file. BUILT: `draco.dreams.user.Changes`, one new trio
listed by `User` (six members), a factory of `before` and `after`, two `DomainOntology` values, binding `written [TypeDefinition]` —
every definition of `after`, each domain's own and then its members in the order composed, for which the global `changed(before, td)`
holds: `before` does not hold it by `Request.definitionOf`, or holds a definition that is not it and whose surface through
`draco.Drake.emit` differs — and `dereferenced [TypeName]`, every MEMBER of `before` that `after` no longer `defines`; the second
global, `definitions(ontology)`, is the list `written` filters. JSON `DrakeCLI parse`, every value a full tree; Scala `GeneratorCLI
generate` in the §6 order (Changes compiled before `User` was regenerated), both stable, `DrakeCLI check` drift 0 over main and mods;
no engine change; no codec, an ontology having none; generated and compiled as first authored. TWO READINGS made while building,
neither in the accepted wording, both reported: `dereferenced` reads MEMBERS ONLY, so that a domain is never dereferenced by
construction and not by the circumstance that no request removes one (Dev, 2026-12-23: a domain always references itself); and a
name a domain lists that nothing declared, held as a name-only placeholder, is a definition like any other — written when it
appears (its surface is `type Ghost`), dereferenced when the list drops it. NOT BUILT, each its own point: the User actor's message
side (it will take the Editor's ontology delivery as well as its answers, and the acting user's `Latent`), the archive capability
the consuming project supplies, UserCLI. UNCHANGED for every caller: nothing reads `Changes`; Initialization's client sends 177
`Latent`s, counted on compiled classes (eighteen skeletons, 159 definitions), the new definition being one more of `User`. TESTS:
`ChangesTest` (6) is the 102nd suite — the trio; the shape and the by-name arguments; the six `Latent`s of the measurement read one
against the other; whole ontologies (everything from nothing, nothing from itself, a domain never dereferenced); `changed` by
surface and the placeholder; and through the Editor, five answers that each report one type against four deliveries whose
differences, applied in order to an empty archive, reproduce what the Editor holds of the domain. DreamsTest +2 (the trio) and its
pins for six members. ONE FAILURE in the first focused run, the test's own: it asserted no parent on the LOADED definition, which
the loader roots; restated on the authored one. Direct run of every discovered suite on compiled classes with current main, mods and
test resources on the loader roots, the class directory first on the classpath: 1379 tests / 103 suites including discovery, zero
failed, canceled, ignored, pending or aborted, green on its first full run (the recommendation had estimated about 1377; DreamsTest's
two trio gates were not in the estimate); per-suite diff ChangesTest 0 to 6, DrakeGenTest 207 to 208, DrakeParseTest 429 to 431,
DreamsTest 18 to 20; parse scope 139 + 69, surface losses 0 across 208 types, 22 rule sections, Uses 99, Definition 208 from 556
sections, Element 1336 (1625 lines), Expression 831 (631 trees, 200 leaves), Slot 1313, TypeForm 2529 (606 trees, 1923 leaves), type
leaves 1923, host text 21 of 4066; every other headline identical; the tree afterwards held the intended changes only. Dev's first full gate on 2026-12-29: 1379 tests, zero failed, canceled, ignored or pending, 102 suites, every headline identical to the direct run, green on its first run; the baseline is 1379 / 102 (§1). Committed by Dev as 093404f and pushed the same day (a5df9cd..093404f, 15 files). Record `git-record-2026-12-29-1019`. NEXT on this thread, none accepted: the User actor's message side. The journal is
current through chapter 182; uncovered is what follows source line 6391 of session `e921d899-…`. EgoActor and
scripts/inspect-type.scala observed only; activation and .dcon deferred; PON suspended; #11 paused.

**The acting user's interface is a drake read-eval-print loop that operates as a domain with rules; GitHub #11 is resumed for the
parser; the loop's domain anchor is staged (2026-12-29 to 2026-12-31, Claude Code; GitHub #11, the owning issue, open, the tracker
untouched).** After 093404f the User actor's message side was measured, probed on a scratch copy and recommended (`User` the actor
with `messageType User`, `Request` and `Response` deriving it, a new `Delivery` carrying a delivered ontology); Dev did not accept
it and opened a discussion, typed: "I am expecting that the interface between the User actor and the acting user to be UserCLI. The
acting user writes drake syntax and the UserCLI incrementally parses it with its rules. The UserCLI responds to the acting user text
input with canonically formatted drake which can be switched with its canonically formatted json with a UserCLI command. Once the
acting user is satisfied with the input text, the UserCLI command to submit the text to the User actor which will convert the text
to a Latent request to send to the Editor actor." SO drake TEXT reaches the User actor and the User actor makes the `Latent`; it
never receives a `Request`, and the recommendation's request branch and `Request from User` are WITHDRAWN (its response and delivery
branches stand as probed, not built). Dev asked "Is the drake parser itself generated from type definitions?" — it is not: about 850
hand-written lines of `Drake.scala` in five layers (tokens, values, type forms and references, members and blocks, the definition
and its sections), reading only `draketarget.Fixity`, `draketarget.Keyword` and `draco.FormalsRefusalOf` — and then RESUMED #11:
"Let's resume #11, and propose UserCLI as a domain with contained type definitions that, in aggregate, implement the parser for the
input of the drake "command" lines of text from the acting user of the UserCLI." The pause of 2026-12-01 no longer blocks PARSER work;
the reading stated to Dev and not corrected is that the Scala generator's remainder (`genscala.FormalSpellingOf`, preserved
unaccepted) is still not brought. UserCLI as a domain was proposed and WITHDRAWN by Dev the next day: "I think I'm wrong about
UserCLI as a domain. I think what I'm trying to specify is a drake read-eval-print-loop that operates as domain with rules." SETTLED,
each on Dev's word: read is a line parsed against the draft; EVAL is the loop's own rules judging the draft, inside the loop,
touching no held ontology; print is canonical drake, or canonical JSON on a command; SUBMIT is a separate command outside the loop
("Yes, that reading"); the identity is `draco.drakerepl.DrakeREPL` deriving `draco.REPL(L)` applied to `draco.drake.Drake`, a draco
domain and not a dreams one, `UserCLI` staying a type in `draco.dreams.user` that uses it ("Accept that identity"); and the first
increment, the empty anchor staged in mods ("Accept, build it"). MEASURED: `draco.REPL(L)` is a bare type listed by Draco since
the alpha (journal chapter 17, a "language-parameterized evaluator"); `draco.drake.Drake` derives `draco.Source`; one package holds
one domain; and on the compiled parser `emit(parse(text))` is the canonical drake, a sloppy one-line text canonicalizes, with TWO
WEAK SPOTS for interactive use, observed and not fixed — an unfinished member line swallows the section after it (`fix degrees`
then `domain acme weather Weather` reads the domain line as the member's type and value, silently) and one refusal is a raw index
error (`elements fix`: "2 is out of bounds (min 0, max 1)"). BUILT: the trio `draco.drakerepl.DrakeREPL` under `src/mods` — the
two-line surface, its JSON `DrakeCLI parse`, its Scala `GeneratorCLI generate` (`trait DrakeREPL extends REPL[draco.drake.Drake]`),
stable, scoped and unscoped generation identical, `DrakeCLI check` drift 0 over mods and main; no members, rules or actor; Draco's
list and `DomainBuilder.canonical` untouched; no engine change; a README beside it. REJECTED for now: main, as the nineteenth
canonical domain. `DrakeREPLTest` (6) is the 103rd suite. Direct run of every discovered suite on compiled classes with current main,
mods and test resources on the loader roots, the class directory first on the classpath: 1388 tests / 104 suites including
discovery, zero failed, canceled, ignored, pending or aborted, green on its first full run; per-suite diff DrakeREPLTest 0 to 6,
DrakeGenTest 208 to 209, DrakeParseTest 431 to 433; parse scope 139 + 70, surface losses 0 across 209 types, Definition 209 from 558
sections, TypeForm 2532 (606 trees, 1926 leaves), type leaves 1926; every other headline identical; the tree afterwards held the
intended changes only. Dev's first full gate on 2026-12-31: 1388 tests, zero failed, canceled, ignored or pending, 103 suites, every headline identical to the direct run (26 lines compared), green on its first run; the baseline is 1388 / 103 (§1). Committed by Dev as d216968 on 2027-01-01 and pushed (093404f..d216968, 11 files). Record `git-record-2026-12-31-1428`. NEXT on this thread, none accepted: the loop's
facts and rules; where the drake readers live; whether a character-level lexer can be authored without host text (not probed). The
User actor's message side (GitHub #12) waits on it. The journal is current through chapter 182; uncovered is what follows source
line 6391 of session `e921d899-…`. EgoActor and scripts/inspect-type.scala observed only; activation and .dcon deferred; PON
suspended; #11 RESUMED for the parser.

**The draft is text: `draco.drakerepl.Draft`, the drake REPL's first member and first fact (2027-01-01, Claude Code; GitHub #11, the
owning issue, open, the tracker untouched).** After d216968 (the anchor; committed and pushed by Dev on 2027-01-01, 093404f..d216968,
11 files) the first of the loop's three open questions was brought alone: what the draft is. MEASURED on the compiled parser before
recommending, a scratch probe: every authored surface of main and mods fed one line at a time, 209 surfaces and 3265 line-prefixes
— 2108 read (1764 written back exactly, 344 with a last block keyword that has nothing under it yet read as empty and not written
back), NONE misread, 1157 refused, 1153 of them with a bracket still open and 4 on the bare word `codec`; `Draft` free as a simple
name. Dev accepted "Accept, build it" on: the draft is TEXT, the drake the acting user has had read so far, AS TYPED and not
canonical, one definition per draft; its reading (the definition, the canonical drake, the JSON) derived and never carried; a line
read by rereading the whole text with the line appended; submit handing over the text. REJECTED: a draft holding a definition with
each line applied through `Drake.update` (two paths, the header through `parse`; nowhere to keep an open bracket's lines); a draft
whose text becomes its canonical form after each line (a bare `elements` would be lost and the member line after it refused, the
344 above). BUILT: the trio `draco.drakerepl.Draft` under `src/mods` (`fix text Text`, factory `par text Text ""`, record `draco
drake Text`) and `DrakeREPL` listing it; JSON `DrakeCLI parse`, Scala `GeneratorCLI generate` in the §6 order, both stable,
`DrakeCLI check` drift 0 over mods and main; nothing derived yet; Draco's list, `DomainBuilder.canonical` and the engine untouched.
ONE FINDING, test-side: `Draft` is the first member of a staged domain that is not canonical, so the canonical scope alone refuses
its domain pointer ("Unknown type 'draco.drakerepl.DrakeREPL'"); `draco.drakerepl.DrakeREPLScope` (test tree) declares the canonical
domains and the anchor, and ResolutionRecordTest's fixpoint takes it for `draco/drakerepl`. TESTS: `DraftTest` (6), the 104th suite —
the trio, the shape, the value (empty, as typed to the byte, by-name, JSON), the reason for "as typed", and the measurement as an
assertion (no prefix misread, every refused prefix unfinished: 210 surfaces, 3278 prefixes, 1771 exact, 346 shortened, 1161 refused,
counted on this tree); DrakeREPLTest restated for one member. Direct run of every discovered suite on compiled classes with current
main, mods and test resources on the loader roots, the class directory first on the classpath: 1397 tests / 105 suites including
discovery, zero failed, canceled, ignored, pending or aborted, green on its first full run; per-suite diff DraftTest 0 to 6,
DrakeGenTest 209 to 210, DrakeParseTest 433 to 435; parse scope 139 + 71, surface losses 0 across 210 types, Uses 100, Definition 210
from 561 sections, Element 1338 (1627 lines), Expression 832 (631 trees, 201 leaves), Slot 1316, TypeForm 2535 (606 trees, 1929
leaves), type leaves 1929, host text 21 of 4067; every other headline identical; the tree afterwards held the intended changes only.
Dev's first full gate on 2027-01-01: 1397 tests, zero failed, canceled, ignored or pending, 104 suites, every headline identical to the direct run (26 lines compared), green on its first run; the baseline is 1397 / 104 (§1). Record `git-record-2027-01-01-1627`. NEXT on this thread, none accepted: what a line is; what fires; where the drake readers
live. The journal is current through chapter 182; uncovered is what follows source line 6391 of session `e921d899-…`. EgoActor and
scripts/inspect-type.scala observed only; activation and .dcon deferred; PON suspended; #11 RESUMED for the parser.
