# Chapter 171 - An Idempotent Latent Is Opened; DomainDictionary Is a Type Again

**Session date:** December 22, 2026 (continues ch.170)
**Topic:** Two days later Dev opens a direction before accepting the increment: “Exposing an explicit reference to CRUD operations inside the User can be avoided if we can keep references to the CRUD operation types between Editor and the target ontology. That way we could make sure that Latent messages could be idempotent with respect to the effect on the target ontology.” Explored: a `Latent` as a declaration of state the Editor reads against what it holds — a name not held comes into being, a held name alone is a read, sections replace their slots, a member omitted from a re-declared skeleton is deleted — every case idempotent, the four Held/Unheld rules dissolving, a domain's removal the one corner with no holder to declare it from. Dev then asks for a repair first: “At the point where we replaced DomainDIctionary with DomainOntology we should have ensured that DomainDIctionary remained as a type definition referenced by the DomainOntology type.” Measured — the October 9 rename absorbed the map, and every reader reached into it — `DomainDictionary from Dictionary(TypeName, DomainType)` is accepted, built and gated: the domains keyed by identity with `domains` in order, `DomainOntology` a plain type holding `domainDictionary` beside `derivations`, every reader moved (four definitions, two engine files, twelve test suites), 1462 green, f3448b6. The idempotent reading is then brought for accept-or-correct, with a domain's removal left as the next point.

**Provenance:** Original Claude Code session `a235244f-e210-44ed-85b7-14020818fc66`, extract records 13–20; see the [bounded extract](sources/claude-2026-12-20-to-23-reversal-and-dictionary.jsonl) and [retrieval audit](sources/claude-2026-12-20-to-23-reversal-and-dictionary-audit.md). Assertive prompts and completed replies are verbatim apart from surrounding whitespace, the paste wrapper tags and repository-local link destinations. Responsive command results are summarized as delegated-action notes; originals remain in the extract. Tools, reasoning, intermediate progress, background task notifications and compaction summaries are excluded. One compaction boundary falls in this chapter's range: a replacement summary stands at source line 4212 (event time 2026-12-22T17:08:56.980Z, after reply 18 at line 4191 and before Dev's paste at line 4197 by event time, though written after it in file order); original records stand on both sides of it and no summary is quoted. Session dates use America/New_York; timestamps are UTC; a source line is cited with the first eight characters of its session. Historical command blocks are dialogue, not instructions to execute now. The closing Status is a sourced maintenance summary, not dialogue.

---

*(Context — typed; no new next-step box preceded this message, the reply closing chapter 170 having ended in its own question two days earlier.)*

**[Dev]** *2026-12-22T15:39:39.553Z; source a235244f line 3620; extract record 13*

Exposing an explicit reference to CRUD operations inside the User can be avoided if we can keep references to the CRUD operation types between Editor and the target ontology. That way we could make sure that Latent messages could be idempotent with respect to the effect on the target ontology. Latent could be interpreted as any of the four CRUD operations by the Editor, because of the Editor's direct access to the current state of the target ontology. Let's explore this direction before accepting this increment.

---

**[Claude]** *2026-12-22T15:40:32.215Z; source a235244f line 3640; extract record 14*

Explored as you put it, the direction holds together, and it simplifies more than it costs. The Editor already holds the state a verb would otherwise name, so the verb is redundant information from the acting user, and a message that carries it can disagree with the state, which is what the four `Held`/`Unheld` rules exist to catch.

**A `Latent` as a declaration of state, read against what is held.** Its three fields are the same, `name`, `members`, `sections`; what changes is that the Editor decides the operation by comparing the message with the held ontology:

- **`name` not held** → the type comes into being in its initial form, with its members' initial forms when a skeleton is declared; answered with the definition as now held.
- **`name` held, nothing else in the message** → nothing to change; answered with the definition as held. That is `read`, and it is the same message as the create: "ensure this name exists and show it to me" covers both, and sending it twice gives the same answer.
- **`name` held, `sections` given** → the sections replace their slots; answered with the result. Sent twice, the second replaces each slot with what it already holds, so the state and the answer are the same: idempotent.
- **A skeleton re-declared with a member omitted** → that member leaves the domain's `types` list and dictionary, and the User actor hides its files. This is exactly the `delete` you defined on December 19, an update of the domain's list plus the dot, now reached with no verb: the skeleton is the authoritative membership of the domain. Re-sent, nothing changes.

**What it buys.** `CreateHeld`, `ReadUnheld`, `UpdateUnheld` and `DeleteUnheld` dissolve: there is no wrong verb to catch, because there is no verb. The Editor's command rules reduce to the message's own faults, a section that does not parse (`UpdateMalformed`, kept) and a member whose package is not the domain's. The target's Problem rules still judge the proposed ontology after the change, so a member deleted by omission while something derives from it is still Denied by DerivationResolvable, with nothing held changed. The User domain then exposes `Request`, `Latent`, `Response`, `Actual`, and `Generate`, which stays a request of its own because generation is not a state of the ontology; `Create`, `Read`, `Update` and `Delete` as types go, and with them the second half of the Dreams-package scaffolding.

**The one corner the direction does not reach by itself.** A member is deleted by omission from its domain's skeleton, but a domain is not a member of anything: nothing in the ontology lists the domains, so no skeleton can omit one. Everything else in the four verbs is covered. My lean is to leave domain removal out of this direction's first cut as a case with no holder to declare it from, and to take it up as its own point once the rest runs, rather than reintroduce a signal for it now.

Does that reading of an idempotent `Latent` match what you have in mind, with a member's deletion by omission from its domain's skeleton and a domain's removal left as the open corner?

---

*(Context — typed; no new next-step box preceded this message, the reply above having ended in its own question. “DomainDIctionary” is as typed, twice.)*

**[Dev]** *2026-12-22T15:50:10.468Z; source a235244f line 3644; extract record 15*

At the point where we replaced DomainDIctionary with DomainOntology we should have ensured that DomainDIctionary remained as a type definition referenced by the DomainOntology type. We should discuss the explicit nature of that reference and fix that first.

---

**[Claude]** *2026-12-22T15:51:04.650Z; source a235244f line 3688; extract record 16*

Read before answering. On October 9 `DomainDictionary` was `Dictionary(DomainType, TypeDictionary)` with the one factory `domains [DomainType]`, and 462cde6 did not rename it so much as absorb it: `DomainOntology` kept that derivation and that factory and then grew `derivations`, `owns`, `defines`, `dependencies`, `including`, `excluding`, `holds`, `holding`, `ancestors` and `relatedFactTypes` on top. So today the ontology IS the map, by derivation, and every reader that wants the domains reaches past the ontology into the map's own vocabulary: `kvMap.keys` in its own body, `ontology.keys` in ProblemsOf, `o.keys` in Uniqueness, `provisional.keys` in the Editor, `held.keys` in the application globals, and thirteen Scala files in mods and the tests. You are right that the dictionary should have stayed a type the ontology refers to, and the reference's shape is the thing to settle.

**The parallel the tree already has.** A domain is `DomainType`, which does not derive its dictionary but holds it: `fix typeDictionary TypeDictionary`, and `TypeDictionary from Dictionary(TypeName, TypeDefinition)` keys the members by identity and keeps them in order as `elementTypes`. The ontology should stand to its domains as a domain stands to its members.

**Recommendation.** Two definitions in Draco, and the ontology becomes a plain type:

- **`DomainDictionary from Dictionary(TypeName, DomainType)`**: the domains of an ontology keyed by identity, name and package, parameters free, exactly as `TypeDictionary` keys members and as every rule already compares them; `fix domains [DomainType]` as the ordered list beside the map, the counterpart of `elementTypes`; factory `par domains [DomainType] []`. This changes the key from October 9's `DomainType` to `TypeName`, on purpose: keying a dictionary by the thing whose own field is the value was the expedient shape, and with identity as the key `holds` and `holding` become lookups where today they scan.
- **`DomainOntology`**, no longer deriving `Dictionary`: `fix domainDictionary DomainDictionary`, the explicit reference, named as `DomainType.typeDictionary` is; `fix derivations [Derivation]`, the first relationship, as today; every `dyn` re-expressed over `domainDictionary.domains` with its meaning unchanged; the factory `par domains [DomainType] []` kept, building the dictionary. An ontology is then a dictionary of domains plus the relationships between them, which is your definition of it in words.

**What moves with it.** The four readers in definitions that say `.keys` on an ontology (ProblemsOf, Uniqueness, the Editor, the application globals) say `.domainDictionary.domains`; the thirteen Scala files do the same; `including`, `excluding`, `holds`, `holding`, `owns`, `defines` keep their signatures, so the rules and the Dreams side are untouched in meaning. Generated Scala changes for the two trios and regenerates for the readers; no engine change. It goes first, before any Latent increment, as you say, since the Editor's reading of state is a reading of this dictionary.

Do you accept `DomainDictionary` keyed by `TypeName` with `domains` in order, referenced by `DomainOntology` as `domainDictionary` beside `derivations`?

---

*(Context — typed; no new next-step box preceded this message, the reply above having ended in its own question.)*

**[Dev]** *2026-12-22T16:03:17.719Z; source a235244f line 3693; extract record 17*

Accepted, build it

---

**[Claude]** *2026-12-22T16:13:37.853Z; source a235244f line 4191; extract record 18*

The dictionary increment is built as accepted, and the direct run is green.

**What is in the tree**

- **`DomainDictionary from Dictionary(TypeName, DomainType)`**, a new main trio listed by Draco: the domains keyed by identity, `domains` in the order composed, factory `par domains [DomainType] []`.
- **`DomainOntology`** is a plain type: `fix domainDictionary DomainDictionary` beside `fix derivations [Derivation]`, every operation re-expressed over the dictionary's domains with its meaning unchanged, the factory kept. It no longer derives the map.
- **The readers moved.** In definitions: ProblemsOf, Uniqueness, the Editor (its `definitions`, the insert, and `changing`, which compared two ontologies as maps and compares their domains now) and `Command`'s two globals. In the engine: `NameResolution` and `BridgeRules`. In the tests: twelve suites at 54 sites, patched at the compiler's own error positions, and one test added to DomainOntologyTest for the dictionary itself. Seven JSON re-parsed, seven Scala regenerated in the §6 order, `DrakeCLI check` drift 0 over main and mods; the whole main, mods and test trees compile against the overlay.
- **One thing to know for the gate:** the compiled engine itself read the ontology as a map, so the first regeneration wrote three Scala files empty; they were restored, the engine fixed and recompiled first, the readers regenerated after. Your gate recompiles the engine.

**Direct run** of every discovered suite on compiled classes with current main, mods and test resources on the loader roots: 1462 tests / 104 suites including discovery, zero failed, canceled, ignored, pending or aborted, on its second run. The first run was my harness error, the jars ahead of the class directory, which aborted three corpus suites on the project root and nothing of the tree's. Headlines: parse scope 139 + 87, surface losses 0 across 226 types, 139 aspect sections, GenDrake 137 of 137, Definition 226 from 618 sections, Element 1367, Expression 825, Slot 1342, TypeForm 2570, type leaves 1983, Uses 118, host text 21 of 3945; every other headline unchanged.

**Documents:** DRACO.md (§1 baseline, §5 with 6b9a630 folded in, the retired-names line corrected, two dated paragraphs carrying your December 20–22 decisions verbatim), README's ontology passage, CHANGELOG, the handoff's new current checkpoint, and the record `git-record-2026-12-22-1108`.

**Gate**, the full suite with the §1 grep; please paste the `Tests:` line and the headlines:

```bash
cd /Users/edwardburke/IdeaProjects/nexonix && sbt test 2>&1 | tee /tmp/sbt-test.log | grep -E "GEN MAP|surface losses|parse scope|host text|type leaves|PON CORPUS|CANONICAL|scenario in|forest runs|GenDrake runs|DomainAspect over|DracoAspect over|RuleAspect over|ActorAspect over|Uses over|CodecAspect over|Definition over|TypeForm over|Expression over|Element over|Formal over|Slot over|Refusal over|CO-DECLARATION|error|Failed|FAILED|^\[info\] Tests:"
```

Expected: 1462 tests, zero failed, and the headlines above.

**Commit**, after a green gate:

```bash
cd /Users/edwardburke/IdeaProjects/nexonix && paths=(src/main/resources/draco src/main/scala/draco src/mods/resources/draco/dreams src/mods/scala/draco src/test/scala/domains/ExampleLoadingTest.scala src/test/scala/draco DRACO.md README.md DEVELOPMENT_HANDOFF.md CHANGELOG.md draco-git-record/git-record-2026-12-22-1108) && git add -- "${paths[@]}" && git commit -F draco-git-record/git-record-2026-12-22-1108 -- "${paths[@]}" && git status --short && git log --oneline -1
```

**Push**

```bash
cd /Users/edwardburke/IdeaProjects/nexonix && git push origin dev
```

After your commit, the thread returns to where you paused it: the idempotent `Latent` read against the held ontology, with a domain's removal the open corner, for your accept-or-correct before anything is built on it.

*(Delegated action — Dev ran the three blocks that evening and pasted their output as record 19 (source line 4197, 2026-12-22T20:37:55.682Z): the gate printed every headline with the figures of the direct run above and `Tests: succeeded 1462, failed 0, canceled 0, ignored 0, pending 0`; the commit block produced `[dev f3448b6] DomainDictionary is a type again: the ontology's explicit dictionary of domains, keyed by identity; DomainOntology holds it beside its derivations`, 40 files changed, 484 insertions, 201 deletions, four files created (the record and DomainDictionary's drake, JSON and Scala); the push block reported `6b9a630..f3448b6  dev -> dev`. Before the paste the next-step box at source line 4178 had asked “Run the gate, then the commit and push blocks?” with the buttons “Will run them”, “Correct it first”; the paste answers it with the output itself. The session was compacted between the reply above and this paste (the summary at source line 4212, event time 2026-12-22T17:08:56.980Z); the reply below was written from the compacted context, and this chapter from the originals.)*

---

**[Claude]** *2026-12-22T20:40:21.146Z; source a235244f line 4372; extract record 20*

The commit f3448b6 stands verified: your gate read 1462 tests, zero failed, every headline identical to the direct run. DRACO.md §1 and §5, the handoff and memory now carry the hash and the gate, two small document edits that go in with the next record.

Back to where you paused the thread. The dictionary is in place, so the idempotent `Latent` can be read against it.

**The point: a `Latent` is a declaration of state, and the Editor reads it against what it holds.** Its shape is the one you confirmed, `name`, `members` (default empty) and `sections` (default empty), never both filled. The Editor's reading, one case per shape:

- **Name not held, members given:** the name comes into being in its initial form, each listed member in its initial form, the domain found by the name's package as you settled for `create`. A skeleton. Declaring it again changes nothing.
- **Name held, members given:** the skeleton is re-declared. A listed member not yet held comes into being; a held member no longer listed is deleted, your December 19 delete reached with no verb, the pair hidden and kept by the User actor.
- **Name held, sections given:** the sections replace their slots in the held definition, the parser applying them from the held form. A section that does not parse is still `UpdateMalformed`'s Problem; it is the one command rule that survives, since it judges the message and not a verb.
- **Name held, nothing else:** a read, answered with the held definition and, for a domain, its members, as `Read` answers today.
- **Name not held, nothing else:** the name comes into being in its initial form, alone. This is your `create` of a bare type name.

Every case is idempotent, and the four Held/Unheld rules dissolve because there is no verb left to contradict the held state. After every reading that changes what is held, the target's Problem rules judge the result, your rule of December 19. One consequence I want in front of you: under this reading a re-declared name is not a Problem, where your December outcome model made a `create` of a present name one. The idempotence you asked for is exactly that change.

**The corner, stated with the two facts I checked:** a member is deleted by omission from its domain's declared skeleton, but a domain has no container to be omitted from. No domain in the corpus lists another domain among its `types`, `superDomain` is declared by GenDrake and GenScala alone, and the dictionary that lists the domains is the ontology's own, with no name a `Latent` could declare against. So a domain's removal is not reachable by declaring presence alone.

**My recommendation:** accept the reading above for everything but a domain's removal, and take that removal as the next point on its own. I see two candidates and will bring one of them with its reasons after your answer, not both now: an explicit request kept for domains only, or a super-domain's skeleton listing its domains, which reaches `superDomain`, a slot the corpus barely uses.

Nothing is built under this. The journal is uncovered since the reversal discussion of December 20 and this increment, and I will bring it before the Editor is touched.

---

## Status

THE DICTIONARY IS A TYPE AGAIN AND THE IDEMPOTENT LATENT IS OPEN. THE DIRECTION, Dev's: “Exposing an explicit reference to CRUD operations inside the User can be avoided if we can keep references to the CRUD operation types between Editor and the target ontology. That way we could make sure that Latent messages could be idempotent with respect to the effect on the target ontology. Latent could be interpreted as any of the four CRUD operations by the Editor, because of the Editor's direct access to the current state of the target ontology. Let's explore this direction before accepting this increment.” Explored and NOT accepted in this chapter: a `Latent` as a declaration of state read against the held ontology (not held → initial form, with the members' when a skeleton is declared; held and bare → read; sections → the slots replaced; a member omitted from a re-declared skeleton → deleted, Dev's December 19 delete with no verb), every case idempotent, `CreateHeld`, `ReadUnheld`, `UpdateUnheld` and `DeleteUnheld` dissolving, `UpdateMalformed` kept, the target's Problem rules still judging the result; the User domain exposing `Request`, `Latent`, `Response`, `Actual` and `Generate`; a DOMAIN's removal the one corner — nothing in the ontology listed the domains. THE REPAIR FIRST, Dev's: “At the point where we replaced DomainDIctionary with DomainOntology we should have ensured that DomainDIctionary remained as a type definition referenced by the DomainOntology type. We should discuss the explicit nature of that reference and fix that first.” MEASURED: 462cde6 (2026-10-09) absorbed `DomainDictionary from Dictionary(DomainType, TypeDictionary)` into `DomainOntology`, which kept the derivation and the `domains` factory and grew its ten operations on top, so the ontology WAS the map and every reader reached into the map's vocabulary (`kvMap.keys` in its own body, `.keys` in ProblemsOf, Uniqueness, the Editor and `Command`'s globals, thirteen Scala files in mods and the tests); the parallel the tree had is `DomainType` HOLDING its `TypeDictionary`. ACCEPTED (“Accepted, build it”) AND BUILT: `draco.DomainDictionary from Dictionary(TypeName, DomainType)` — the domains keyed by IDENTITY (name and package, parameters free; the key moved from October's `DomainType` on purpose), `fix domains [DomainType]` in the order composed, factory `par domains [DomainType] []`, listed by Draco; `DomainOntology` a PLAIN TYPE, `fix domainDictionary DomainDictionary` beside `fix derivations [Derivation]`, every dyn over `domainDictionary.domains` with its meaning unchanged, the factory kept. The readers moved: ProblemsOf, Uniqueness, the Editor (`definitions`, the insert, `changing` comparing the domains) and `Command` in definitions; `NameResolution` and `BridgeRules` in the engine; twelve test suites at 54 sites; DomainOntologyTest +1. Seven JSON `DrakeCLI parse`, seven Scala `GeneratorCLI generate` in the §6 order, `DrakeCLI check` drift 0 over main and mods. THE TWO-RUN SHAPE (§4) BIT: the compiled engine's `NameResolution` read `ontology.kvMap.keys`, so the first regeneration wrote three Scala files empty; restored, the engine fixed and recompiled first, the readers regenerated after. One corpus type added, main: parse scope 139 + 87, surface losses 0 across 226 types, 139 aspect sections, GenDrake 137 of 137, Definition 226 from 618 sections, Element 1367 (1664 lines), Expression 825 (621 trees, 204 leaves), Slot 1342, TypeForm 2570 (587 trees, 1983 leaves), type leaves 1983, Uses 118, host text 21 of 3945; every other headline unchanged. Direct run 1462 / 104 including discovery, green on its second run (the first put the jars ahead of the class directory and aborted three corpus suites on the project root, a harness error); Dev's gate 1462 green, every headline identical; committed by Dev as f3448b6 and pushed (6b9a630..f3448b6, 40 files). THE BASELINE IS 1462 TESTS / 103 SUITES. THE READING FOR MEMBERS is then brought for accept-or-correct (five cases by shape, every one idempotent, the Held/Unheld rules dissolving, a re-declared name no longer a Problem), with a domain's removal measured as unreachable by declaring presence — no domain lists another among its `types`, `superDomain` declared by GenDrake and GenScala alone, the dictionary nameless — and left as the next point. The owning issue is GitHub #12 for the dreams thread; the dictionary repair has none (raised by Dev in conversation); the tracker untouched. #11 paused; PON suspended; activation and .dcon deferred; nothing here describes the service's message domains.
