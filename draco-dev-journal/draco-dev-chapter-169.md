# Chapter 169 - A Created Type Is Complete in Its Initial Form; the Application, the Fifth Rule, and the Journal Again

**Session date:** December 19–20, 2026 (continues ch.168)
**Topic:** Dev answers the open decision with Source and Target: a type definition specified by its name alone is complete, and stays complete under consistently ordered updates. The recommendation to fire the target's rules after update and delete only, with Completeness out of the bootstrap set, is withdrawn: a `create` writes the type in its INITIAL FORM, name and domain line, and the rule set does not change. Dev asks whether a `create` should update the type's domain as a `delete` does; yes, and the first create in a package IS the domain. The application is accepted and built — `proposal(held)` on the five commands, the application globals on `Command`, the parser's `Drake.update(held, sections)` — gated (1450 green) and committed (5d1938c). The fifth command rule, `UpdateMalformed` over `Drake.refusals`, the parser's refusal as data, is accepted, built, gated (1456 green) and committed (5cd0500); the Dreams side of the rewiring is complete and nothing reads it. The journal, five increments behind, is recommended before the Editor, and Dev answers “Journal first”.

**Provenance:** Original Claude Code session `a235244f-e210-44ed-85b7-14020818fc66`, extract records 21–33; see the [bounded extract](sources/claude-2026-12-19-to-20-dreams-increments.jsonl) and [retrieval audit](sources/claude-2026-12-19-to-20-dreams-increments-audit.md). Assertive prompts and completed replies are verbatim apart from surrounding whitespace and the paste wrapper tags. Responsive command results are summarized as delegated-action notes; originals remain in the extract. Tools, reasoning, intermediate progress, background task notifications and compaction summaries are excluded. One compaction boundary falls in this chapter's range (source line 2957, event time 2026-12-20T04:07:46Z, between reply 30 and Dev's paste 31 by event time); original records stand on both sides of it and no summary is quoted. Session dates use America/New_York; timestamps are UTC; a source line is cited with the first eight characters of its session. Historical command blocks are dialogue, not instructions to execute now. The closing Status is a sourced maintenance summary, not dialogue.

---

*(Context — typed; no new next-step box preceded this message, the reply closing chapter 168 having ended in its own question.)*

**[Dev]** *2026-12-20T02:05:28.705Z; source a235244f line 2415; extract record 21*

Look at draco.Source and draco.Target. Those are actual type definitions that can be specified by just a type name. Given that any type definition can be updated by adding aspect sections and elements, that type definition in its initial form, is complete and can incrementally remain complete with consistently ordered updates.

---

**[Claude]** *2026-12-20T02:06:16.519Z; source a235244f line 2437; extract record 22*

Withdrawn, both parts. Source and Target settle it: `type Source` with `domain draco Draco` is a complete definition, two lines, and the stub predicate agrees, since a definition with its domain line is not a stub. What I called a placeholder was the dictionary's name-only entry for a listed member nobody supplied, a different thing from a created type.

**Read back.** A `create` does not leave a name with nothing behind it. It writes the type in its INITIAL FORM: `type X` and its domain line, Source's shape, complete from the first command. Every later `update` adds or replaces a section, and the definition stays complete as long as the updates come in a consistent order, which is exactly what the Problem rules enforce: list a member in a domain's `types` before that member exists and Completeness says so; derive from a parent nothing defines and DerivationResolvable says so; the acting user creates the member, or the parent, and tries again. Completeness stays in the bootstrap set; nothing about the rules changes, and the target's rules fire after every command that changes what is held.

**The application, restated on that footing.**

- **`create X`**, with X's package naming a held domain D: X's definition is `type X` with `domain <D's path>`, D's `types` list gains X, and the result goes through `including(D)`. With no held domain of that package, X is a new domain: `type X` with `domain <X's package> X`, self-declaring, included beside the others, as the Dreams skeleton of October 7 was authored.
- **`update X`**: each section parsed against X's held definition, the slot replaced, the domain re-included. The parser gains the one entry point that starts from a definition instead of from nothing.
- **`delete X`**: X leaves its domain's `types` list and dictionary, the domain is re-included; deleting a domain's own name excludes the domain.
- **`read X`**: nothing changes.

**Where it lives.** On the commands themselves, as the Request family already does: `Command` declares a bodiless `dyn proposal DomainOntology` with `par held DomainOntology`, and each command implements it, `Read` returning `held`. The Editor then applies any command the same way and never dispatches on its kind. The command rules judge the command against `Held` before application and the target's rules judge the proposal after, as settled.

Shall I build the application as stated: `proposal` on the five command definitions, the parser's from-held entry point, and the tests for each command's effect on a held ontology?

---

*(Context — typed; no next-step box preceded this message, the reply above ending in its own question.)*

**[Dev]** *2026-12-20T02:21:29.384Z; source a235244f line 2442; extract record 23*

You mentioned earlier in the session that delete could be interpreted as removal of the type name from the domain type list (domain update command) and the deletion of the type definition. We fixed that by defining delete in terms of the update combined with hiding the definition file. In the curret case of creating a type should we be concerned about updating the type's domain as well as the creation of the type definition?

---

**[Claude]** *2026-12-20T02:21:48.956Z; source a235244f line 2448; extract record 24*

Yes, and for the same reason delete does. The domain's `types` list is the domain's dictionary written as a definition; a member exists in the ontology only by being on that list. So a `create` is the inverse of the `delete` we settled: one command that puts the name on its domain's `types` list and brings the definition into being, as `delete` takes the name off the list and hides the definition. The acting user never issues a separate domain update in either direction, and never could leave the two halves inconsistent, which a free-standing "add X to D's list" would allow.

On the archive side the symmetry holds too: the User actor writes the new `.drake` and `.json` on an Accepted create, as it dot-prefixes them on an Accepted delete, and rewrites them on an Accepted update. Three commands, three effects on the files, all the User actor's.

**One consequence worth saying aloud.** With the domain found by the package of the created name, the first create in a package has no domain to join, so it IS the domain: `create acme.weather.Weather` makes the self-declaring domain, and `create acme.weather.Celsius` after it makes a member of Weather. That is the consistent order your point asked for, domain before members, and it needs no rule to enforce: a name created before its domain simply becomes a domain of its own. The cost is that a mistyped package creates an empty domain rather than a Problem; it is held, complete and harmless, and a `delete` removes it. I would accept that rather than make `create` guess.

So the application stands as restated, with `create` understood as the domain update plus the definition in its initial form. Shall I build it: `proposal` on the five commands, the parser's from-held entry point, and the tests for each command's effect on a held ontology?

---

*(Context — typed; no next-step box preceded this message, the reply above ending in its own question.)*

**[Dev]** *2026-12-20T02:23:07.511Z; source a235244f line 2453; extract record 25*

Accepted, build it

---

**[Claude]** *2026-12-20T02:35:18.353Z; source a235244f line 2745; extract record 26*

The application is built as accepted, and the direct run is green on its first run. This increment touches the engine, the one change to `Drake.scala`, so your gate recompiles it.

**What is in the tree**

- **The parser:** `Drake.update(held, sections)` folds each section into the held definition. `parseDefinition` takes an optional held definition: every slot starts as the held one's, the header is read only when the section is the header fragment, the section loop is unchanged, an empty section is refused. One correction to what I said earlier: a block carries no brackets on the surface, so the bare keyword `elements` clears the slot, not `elements []`.
- **The commands:** `Command` declares `dyn proposal DomainOntology` with `par held`, bodiless, and carries the application globals `owner`, `initial`, `listing`, `delisting`, `creating`, `updating` and `deleting`. `Read` proposes `held`; `Create`, `Update` and `Delete` each call one global. A create writes the initial form, name and domain line, onto the domain its package names, or makes the self-declaring domain when none holds that package. Five JSON re-parsed, five Scala regenerated in the §6 order, every file stable, `DrakeCLI check` drift 0. Nothing is wired: the Editor still applies the user family's proposal.
- **Tests:** `ProposalTest` (4), the 103rd suite: the parser; create, with `ProblemsOf` quiet over domain-then-member; update, with Completeness naming a member listed before it is created and quiet once it is; delete and read. CommandTest's head pin restated for the declared `proposal`.

**Direct run** of every discovered suite on compiled classes with current main, mods and test resources on the loader roots, the engine recompiled into the overlay: 1450 tests / 104 suites including discovery, zero failed, canceled, ignored, pending or aborted. No corpus type added; the bodies move Element to 1348, Expression to 817, Slot to 1324, TypeForm to 2541, type leaves to 1963, host text to 21 of 3901, Uses to 117, Definition to 224 surfaces from 612 sections; every other headline unchanged. The tree holds only the intended changes.

**Documents:** DRACO.md (§1 baseline with your 1446 gate folded in, §5 with 6f555e9 folded in, a dated paragraph carrying your two points verbatim), README, CHANGELOG, the handoff's new current checkpoint, and the record `git-record-2026-12-19-2134`.

**Gate**, the full suite with the §1 grep; please paste the `Tests:` line and the headlines:

```bash
cd /Users/edwardburke/IdeaProjects/nexonix && sbt test 2>&1 | tee /tmp/sbt-test.log | grep -E "GEN MAP|surface losses|parse scope|host text|type leaves|PON CORPUS|CANONICAL|scenario in|forest runs|GenDrake runs|DomainAspect over|DracoAspect over|RuleAspect over|ActorAspect over|Uses over|CodecAspect over|Definition over|TypeForm over|Expression over|Element over|Formal over|Slot over|Refusal over|CO-DECLARATION|error|Failed|FAILED|^\[info\] Tests:"
```

Expected: 1450 tests, zero failed, and the headlines above.

**Commit**, after a green gate:

```bash
cd /Users/edwardburke/IdeaProjects/nexonix && paths=(src/mods/resources/draco/dreams src/mods/scala/draco/dreams src/mods/scala/draco/Drake.scala src/test/scala/draco/dreams/ProposalTest.scala src/test/scala/draco/dreams/CommandTest.scala DRACO.md README.md DEVELOPMENT_HANDOFF.md CHANGELOG.md draco-git-record/git-record-2026-12-19-2134) && git add -- "${paths[@]}" && git commit -F draco-git-record/git-record-2026-12-19-2134 -- "${paths[@]}" && git status --short && git log --oneline -1
```

**Push**

```bash
cd /Users/edwardburke/IdeaProjects/nexonix && git push origin dev
```

After your commit, the next point in the rewiring order is the fifth command rule, a section that does not parse, and then the Editor itself.

*(Delegated action — Dev ran the three blocks from a fresh terminal and pasted their output as record 27 (source line 2750, 2026-12-20T02:53:58.596Z): the gate printed every headline with the figures of the direct run above and `Tests: succeeded 1450, failed 0, canceled 0, ignored 0, pending 0`; the commit block produced `[dev 5d1938c] A command is applied by its own proposal: Command's application globals, proposal on the five commands, Drake.update(held, sections)`, 23 files changed, 1259 insertions, 41 deletions, two files created (the record and ProposalTest); the push block reported `6f555e9..5d1938c  dev -> dev`. Before the paste the next-step box at source line 2735 had asked “Run the gate, then the commit and push blocks?” with the buttons “Will run them”, “Correct it first”; the paste answers it with the output itself.)*

---

**[Claude]** *2026-12-20T02:54:29.329Z; source a235244f line 2771; extract record 28*

Your gate passed: 1450 tests, zero failed, every headline identical to the direct run. The commit landed as 5d1938c on `dev` and is pushed (6f555e9..5d1938c, 23 files). The baseline is 1450 tests / 103 suites, your gate of today.

**The next point: the fifth command rule, a section that does not parse.** The four command rules judge a command by the name alone. An `update` carries text as well, and a section that does not parse is the command's fault, not the ontology's, so it belongs with the command rules and is Denied before the target's rules see anything. Today the only thing that knows a section is malformed is the parser, which raises; a rule cannot run on an exception.

**Recommendation.** One engine entry beside `Drake.update`: `Drake.refusals(held, sections)`, the reasons the parser would raise for those sections against that definition, as a list of texts, empty when every section parses. It is the parser's own refusal in data form, the move the emit side made on November 14, kept in the engine where catching its own failure is the engine's business. On it, one Dreams rule, `UpdateMalformed`: `var u draco.dreams.Update`, `var h Held`, condition that the held ontology defines `u.name` and the refusals of its held definition for `u.sections` are not empty, action inserting one Problem per reason, each naming `u.name`. The held definition is looked up through a global on `Command`, `definitionOf(held, name)`, a Presence, which `updating` could use as well. An update of a name the ontology does not define is `UpdateUnknown`'s business alone, so the two rules never both speak.

**Scope:** `Drake.refusals` in the engine, the `definitionOf` global, one trio in Dreams listing fifteen members, two or three tests in CommandRulesTest (a bad keyword, a section naming another type, an empty section, each one Problem with the parser's message; a good update silent), the member-list pins restated. Parse scope 138 + 87, 29 rule sections.

Shall I build the fifth command rule as stated?

---

*(Context — typed; no next-step box preceded this message, the reply above ending in its own question.)*

**[Dev]** *2026-12-20T03:04:54.045Z; source a235244f line 2776; extract record 29*

Accepted, build it

---

**[Claude]** *2026-12-20T03:12:33.014Z; source a235244f line 2924; extract record 30*

The fifth command rule is built as accepted, and the direct run is green on its first run. With it the Dreams side of the rewiring is complete: commands, answers, the held fact, five command rules and the application, with nothing reading them yet.

**What is in the tree**

- **The engine:** `Drake.refusals(held, sections)` beside `Drake.update`, the message the parser would raise for each section that does not apply, in order, empty when every section applies, the host's "requirement failed" prefix dropped as the November refusals dropped it. The parser's own failure form as data, kept where catching its own failure is the engine's business.
- **On `Command`:** the globals `definitionOf(held, name)`, the held definition of a domain's own name or of the member its package's domain lists, and `refusals(held, name, sections)`.
- **The rule `UpdateMalformed`:** fires when the ontology defines the name and the refusals are not empty, one Problem per refused section naming the update's type. An unknown name stays `UpdateUnknown`'s alone and its sections are never read. Dreams lists fifteen members. Every generated file stable, `DrakeCLI check` drift 0. Nothing fires it.
- **Tests:** CommandRulesTest gains the trio and one test (a parsing section silent; "nonsense here", a wrong type name and an empty section each denied with the parser's message; three sections with two refused giving two Problems and the good one applied); ProposalTest asserts `Drake.refusals`; the member pins restated for fifteen.

**Direct run** of every discovered suite on compiled classes with current main, mods and test resources on the loader roots, the engine recompiled into the overlay: 1456 tests / 104 suites including discovery, zero failed, canceled, ignored, pending or aborted. Parse scope 138 + 87, 225 types, 29 rule sections, Uses 118, Element 1362, Expression 822, Slot 1336, TypeForm 2561, type leaves 1977, host text 21 of 3945; every other headline unchanged. The tree holds only the intended changes.

**Documents:** DRACO.md (§1 baseline with your 1450 gate folded in, §5 with 5d1938c folded in, a dated paragraph), README, CHANGELOG, the handoff's new current checkpoint, and the record `git-record-2026-12-19-2212`.

**Gate**, the full suite with the §1 grep; please paste the `Tests:` line and the headlines:

```bash
cd /Users/edwardburke/IdeaProjects/nexonix && sbt test 2>&1 | tee /tmp/sbt-test.log | grep -E "GEN MAP|surface losses|parse scope|host text|type leaves|PON CORPUS|CANONICAL|scenario in|forest runs|GenDrake runs|DomainAspect over|DracoAspect over|RuleAspect over|ActorAspect over|Uses over|CodecAspect over|Definition over|TypeForm over|Expression over|Element over|Formal over|Slot over|Refusal over|CO-DECLARATION|error|Failed|FAILED|^\[info\] Tests:"
```

Expected: 1456 tests, zero failed, and the headlines above.

**Commit**, after a green gate:

```bash
cd /Users/edwardburke/IdeaProjects/nexonix && paths=(src/mods/resources/draco/dreams src/mods/scala/draco/dreams src/mods/scala/draco/Drake.scala src/test/scala/draco/dreams/CommandRulesTest.scala src/test/scala/draco/dreams/ProposalTest.scala src/test/scala/draco/dreams/DreamsTest.scala DRACO.md README.md DEVELOPMENT_HANDOFF.md CHANGELOG.md draco-git-record/git-record-2026-12-19-2212) && git add -- "${paths[@]}" && git commit -F draco-git-record/git-record-2026-12-19-2212 -- "${paths[@]}" && git status --short && git log --oneline -1
```

**Push**

```bash
cd /Users/edwardburke/IdeaProjects/nexonix && git push origin dev
```

After your commit, two things wait. The journal is current through chapter 166 and the five increments of today are uncovered, so I would bring the journal before the Editor, as you had me do before the vocabulary. Then the Editor itself: its message type a Dreams `Command`, its answers Dreams `Answer`s through a consumer, the five command rules over `Held`, each proposal judged by the target's rules, and the old family retiring with it. That is the largest step left, and I will bring it as one design point.

*(Delegated action — Dev ran the three blocks the next morning, from a fresh terminal, and pasted their output as record 31 (source line 2930, 2026-12-20T12:31:51.990Z): the gate printed every headline with the figures of the direct run above and `Tests: succeeded 1456, failed 0, canceled 0, ignored 0, pending 0`; the commit block produced `[dev 5cd0500] The fifth command rule: UpdateMalformed denies an update whose sections the parser refuses; Drake.refusals, the parser's refusal as data`, 18 files changed, 606 insertions, 16 deletions, four files created (the record and UpdateMalformed's drake, JSON and Scala); the push block reported `5d1938c..5cd0500  dev -> dev`. Before the paste the next-step box at source line 2914 had asked “Run the gate, then the commit and push blocks?” with the buttons “Will run them”, “Correct it first”; the paste answers it with the output itself. The session was compacted between the reply above and this paste (the summary at source line 2957, event time 2026-12-20T04:07:46Z); the reply below was written from the compacted context, and this chapter from the originals.)*

---

**[Claude]** *2026-12-20T12:32:59.522Z; source a235244f line 3082; extract record 32*

Your gate on 5cd0500 is recorded: 1456 tests, zero failed, every headline identical to the direct run, committed and pushed (5d1938c..5cd0500). The dreams side of the rewiring is complete at a verified stopping point.

**Folded into the documents, uncommitted, to ride the next commit:** the §1 baseline paragraph and the §5 entry in DRACO.md now carry 5cd0500 and your gate, and the handoff's current checkpoint header and branch line read 5cd0500 with the gate green on December 20. Nothing else is in the tree.

**The next point: the journal before the Editor.** The journal is current through chapter 166, whose open turn was your request to defer the command vocabulary until the discussion was recorded. Since then five increments have landed, 67a7e15, 6f3f88b, 6f555e9, 5d1938c and 5cd0500, with 8d2ab5d's push paste the first exchange of the range. Measured from this session's original record: 21 Dev-side text records after source line 1046, from the evening of December 19 to this morning, among them your two typed corrections, the Source and Target point that settled what a `create` writes and the question on updating the type's domain, and your question on the two command families. Those are decisions and corrections that a summary cannot be trusted to quote, and the Editor's rewiring is the largest step left, so it will push the gap further and compact this session again. The recommendation is the same one you accepted before the vocabulary: chapters 167 onward written from the original record with a hashed extract and audit under `draco-dev-journal/sources/`, the markers advanced, in their own documentation-only commit carrying the fold above, then the Editor as one design point.

---

*(Context, not dialogue — the message below is the open turn of this extract: the first button of the next-step box at source line 3074, which asked “Journal update next, before the Editor's rewiring?” with the buttons “Journal first”, “Editor first”. Its reply, the journal update that wrote this chapter, lies outside the frozen prefix. The reply above counted 21 Dev-side records after source line 1046; six of those were background task notifications, user-role records that are no message of Dev's, so the audit counts 15 there, 16 with this answer and 17 with record 1 repeated.)*

**[Dev]** *2026-12-20T12:33:13.370Z; source a235244f line 3087; extract record 33*

Journal first

---

## Status

THE DREAMS SIDE OF THE REWIRING IS COMPLETE AND NOTHING READS IT; THE JOURNAL IS BROUGHT CURRENT BEFORE THE EDITOR. DEV'S TWO POINTS, each settled in one reply: (1) “Look at draco.Source and draco.Target. Those are actual type definitions that can be specified by just a type name. Given that any type definition can be updated by adding aspect sections and elements, that type definition in its initial form, is complete and can incrementally remain complete with consistently ordered updates.” — so the recommendation of chapter 168 (the target's rules after `update` and `delete` only, Completeness out of the bootstrap) is WITHDRAWN: a `create` writes the type in its INITIAL FORM, `type X` and its domain line, complete from the first command, as `TypeDefinition.isStub` agrees; every definition stays complete under consistently ordered updates, which the Problem rules enforce (a member listed before it exists is Completeness's report, a parent nothing defines DerivationResolvable's); the rule set is unchanged and the target's rules fire after every command that changes what is held. (2) A `create` updates the type's DOMAIN as a `delete` does — one command putting the name on the domain's `types` list and bringing the definition into being; with the domain found by the created name's package, the first create in a package IS the domain, self-declaring, domain before members with no rule to enforce it, a mistyped package making an empty, held, harmless domain a `delete` removes. THE APPLICATION (5d1938c): `Drake.update(held, sections)` in Drake.scala, `parseDefinition` taking an optional held definition (every slot starting as the held one's, the header read only when the section is the header fragment, an empty section refused; a bare block keyword such as `elements` CLEARS the slot — a block carries no brackets on the surface, correcting chapter 166's `elements []`); `Command` declaring a bodiless `dyn proposal DomainOntology` with `par held`, the Request family's form, implemented on the five commands (`Read` proposing `held`) through the globals `owner`, `initial`, `listing`, `delisting`, `creating`, `updating` and `deleting`. `ProposalTest` (4) is the 103rd suite (`ProblemsOf` quiet over domain-then-member; Completeness naming a member listed before it is created and quiet once it is). No corpus type added: Element 1348, Expression 817, Slot 1324, TypeForm 2541, type leaves 1963, host text 21 of 3901, Uses 117, Definition 224 from 612 sections. Direct run 1450 / 104 including discovery, green on its first run; Dev's gate 1450 green, every headline identical; committed by Dev as 5d1938c and pushed (6f555e9..5d1938c, 23 files). THE FIFTH COMMAND RULE (5cd0500): `Drake.refusals(held, sections)`, the message the parser would raise for each section that does not apply, in order, the host's “requirement failed: ” prefix dropped, the parser's own failure form as data; on `Command` the globals `definitionOf(held, name)` (a Presence) and `refusals(held, name, sections)`; `UpdateMalformed` (`var u draco.dreams.Update`, `var h Held`, condition `defines` and non-empty refusals, one Problem per refused section naming the update's type; an unknown name `UpdateUnknown`'s alone). Dreams lists fifteen members. CommandRulesTest +1 and the trio; ProposalTest asserts `Drake.refusals`. One corpus type added, mods: parse scope 138 + 87, surface losses 0 across 225 types, 29 rule sections, Uses 118, Definition 225 from 616 sections, Element 1362, Expression 822, Slot 1336, TypeForm 2561, type leaves 1977, host text 21 of 3945; every main-corpus headline unchanged. Direct run 1456 / 104 including discovery, green on its first run; Dev's gate 1456 green on December 20, every headline identical; committed by Dev as 5cd0500 and pushed (5d1938c..5cd0500, 18 files). THE BASELINE IS 1456 TESTS / 103 SUITES. WITH THIS the Dreams side of the rewiring is complete — commands, answers, the held fact, five command rules and the application — and nothing reads it. THE OPEN TURN: Dev's “Journal first” — answered by the documentation commit that wrote chapters 167–169, which also carries the fold of 5cd0500's gate into DRACO.md and the handoff. NEXT, none accepted: the Editor rewired to Dreams — message type `Command`, answers as `Answer`s through a consumer, the five command rules registered over `Held`, each command's `proposal` judged by the target's Problem rules as caller-supplied pairs with draco's five until a bridge — and the old user family (`Latent`, `Request`, `Response`, `Actual`, the five editor rules, `editor.Accepted`; `Generate` open) retiring with it; later UserCLI and the User actor's persistence. The owning issue is GitHub #12, the tracker untouched. #11 paused; PON suspended; activation and .dcon deferred; nothing here describes the service's message domains.
