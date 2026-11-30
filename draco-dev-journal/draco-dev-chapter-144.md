# Chapter 144 - The Scala Type-Form Renderer, and a Name That Was Not Unique

**Session date:** November 29, 2026
**Topic:** The Scala target's type-form renderer becomes a definition under GitHub #11. Built as `genscala.TypeFormOf`, it fails twelve tests on its first direct run because the simple name is ambiguous with `gendrake.TypeFormOf`; Dev accepts the rename to `genscala.TypeSpellingOf` (0865957). The Scala precedence table is recommended next.

**Provenance:** Original Claude Code session `92b66875-d6a1-4bde-bc3d-a3186065293e`, extract records 13–20; see the [bounded extract](sources/claude-2026-11-15-to-29-session-2-continued.jsonl) and [retrieval audit](sources/claude-2026-11-15-to-29-session-2-continued-audit.md). Assertive prompts and completed replies are verbatim apart from surrounding whitespace, the paste wrapper tags, repository-local link destinations and, where a reply carries its own second-level headings, one level of heading depth. Responsive command results are summarized as delegated-action notes; originals remain in the extract. Tools, reasoning, intermediate progress and compaction summaries are excluded. Session dates use America/New_York; timestamps are UTC. Historical command blocks are dialogue, not instructions to execute now. The closing Status is a sourced maintenance summary, not dialogue.

---

*(Context, not dialogue — before this answer the app's next-step box asked “Build genscala.TypeFormOf deriving a new scalatarget.Spelling?” with the buttons “Accepted, build it”, “Correct it first”. The question is a tool call at source line 6439, outside the reply text, and is not an extract record.)*

**[Dev]** *2026-11-29T14:34:20.242Z; source line 6449; extract record 13*

Accepted, build it

---

**[Claude]** *2026-11-29T14:38:40.411Z; source line 6593; extract record 14*

The direct run failed 12 of 1333 tests, all on one cause I did not measure before recommending: the name I proposed collides. The build is in the tree, uncommitted, and not ready for your gate.

### What failed

`TypeFormOf` now names two definitions, `draco.gendrake.TypeFormOf` and `draco.genscala.TypeFormOf`. Name resolution looks a bare name up across the whole ontology with no own-package precedence, so it refuses every body that says `TypeFormOf` short:

```text
Ambiguous type 'TypeFormOf': draco.gendrake.TypeFormOf, draco.genscala.TypeFormOf
```

- **Seven loading and resolution tests** fail on that message directly (`ResolutionRecordTest`, `DomainLoadingTest`, `ExampleLoadingTest`).
- **Five `DracoGenTest` gates** fail for the gendrake files that call it bare: `ActorAspectOf`, `DomainAspectOf`, `DracoAspectOf`, `FormalOf`, `SlotOf`.

This is the same trap as sentient `Distance` against `draco.base.Distance` on October 31, recorded in DRACO.md §6. I ran the CLIs before the full run but not the two-stage loader.

### What held

- The definition itself is right: all 2350 type forms in the corpus take the spelling the hand-written renderer gave them, 0 differing.
- The other 1321 tests pass, and `DrakeCLI check` reads drift 0.
- The `TypeElement` regeneration difference I flagged was not a real change; its gate passes.

### Decision for you

The Scala transform needs a name that is unique across the ontology, or every reference to both must be spelled in full.

**Recommendation:** rename the new one to `draco.genscala.TypeSpellingOf`. It derives `Spelling`, so the name says what it produces. Nothing committed is touched: the gendrake trios stay as they are, and only the files added in this increment change.

The alternative is to keep `genscala.TypeFormOf` and spell `draco.gendrake.TypeFormOf` in full in the six gendrake surfaces that name it, as `Decoder` and `Encoder` are spelled in the Dracon domain. I'd avoid it: it re-authors six committed trios now, and the same cost returns for each later Scala renderer that mirrors a drake name (`ExpressionOf`, `ElementOf`, `SlotOf`).

That second point is the larger question behind this one. If the Scala side is going to mirror the drake side name for name, the durable fix is own-package precedence in the resolver, which was decided against on October 20. I'm not recommending reopening that here.

---

*(Context, not dialogue — before this answer the app's next-step box asked “Rename the Scala transform to genscala.TypeSpellingOf?” with the buttons “Accepted, rename it”, “Correct it first”. The question is a tool call at source line 6588, outside the reply text, and is not an extract record.)*

**[Dev]** *2026-11-29T14:40:26.152Z; source line 6598; extract record 15*

Accepted, rename it

---

**[Claude]** *2026-11-29T14:44:15.702Z; source line 6682; extract record 16*

After the rename, my second direct run is green: 1333 tests, zero failed, canceled, ignored, pending or aborted. Your full gate has not run and nothing is committed.

### What was built

- **`draco.scalatarget.Spelling`**: the Scala target's text, shaped like `draketarget.Surface`, listed by `ScalaTarget`.
- **`draco.genscala.TypeSpellingOf`**: a type form in Scala's spelling, deriving `Spelling`. It is `GenScala`'s first member.
- **Engine:** `scalaType` in [DracoGenerator.scala](../src/mods/scala/draco/DracoGenerator.scala) is one call to the definition, and `scalaTypeExpression` is gone.
- **Tests:** [TypeSpellingOfTest.scala](../src/test/scala/draco/genscala/TypeSpellingOfTest.scala) adds five cases and is the 96th suite. Its corpus case compares all 2350 type forms against a copy of the hand-written renderer kept in the test, with 0 differing. `DraconTest`'s pinned member list for `ScalaTarget` gains `Spelling`.
- **One behaviour difference:** a node that is no type form yields empty text where the engine raised. No existing test depended on the raise.

I added a §6 gotcha to DRACO.md from the failed first run: a new definition's simple name must be unique across the ontology, and the CLIs do not catch a collision.

### Headlines to expect

These move with the two new corpus types:

| Headline | Was | Now |
|---|---|---|
| Parse scope | 132 + 73 | 134 + 73 |
| Surface losses | 0 across 205 | 0 across 207 |
| Domain and Draco aspect sections | 132 | 134 |
| GenDrake | 130 of 130 | 132 of 132 |
| Uses records | 98 | 100 |
| Definition surfaces | 205 from 551 | 207 from 557 |
| Element | 1203 (1456 lines) | 1216 (1469 lines) |
| Expression | 736 (546 trees, 190 leaves) | 747 (556 trees, 191 leaves) |
| Slot | 1189 (93 arrows) | 1204 (99 arrows) |
| TypeForm | 2316 (538 trees, 1778 leaves) | 2350 (545 trees, 1805 leaves) |
| Type leaves | 1778 | 1805 |
| Host text | 21 of 3190 | 21 of 3351 |
| Refusal | 205 definitions, 0 refused | 207 definitions, 0 refused |

There is one new line, `Scala TypeForm over the corpus: 2350 type forms spelled in 207 definitions (545 trees, 1805 leaves), 0 differing`. The existing `TypeForm over` pattern in the grep already catches it, so the gate block is unchanged. Rule 24, actor 15, codec 4, Formal 36, example gate 48 / 0, scenario 23 and the PON pair stay as they were.

### Gate

```bash
cd /Users/edwardburke/IdeaProjects/nexonix && sbt test 2>&1 | tee /tmp/sbt-test.log | grep -E "GEN MAP|surface losses|parse scope|host text|type leaves|PON CORPUS|CANONICAL|scenario in|forest runs|GenDrake runs|DomainAspect over|DracoAspect over|RuleAspect over|ActorAspect over|Uses over|CodecAspect over|Definition over|TypeForm over|Expression over|Element over|Formal over|Slot over|Refusal over|CO-DECLARATION|error|Failed|FAILED|^\[info\] Tests:"
```

Please paste the `Tests:` line and the headlines. I expect 1333 tests. After a green gate I'll record it in [git-record-2026-11-29-0943](../draco-git-record/git-record-2026-11-29-0943) and the shared documents, then hand over the commit and push blocks.

---

*(Delegated action — Dev ran the full sbt gate: 1333 tests succeeded, 0 failed, 0 canceled, 0 ignored, 0 pending. Reported headlines: DomainAspect over the corpus: 134 complete sections reproduced, 1 parameterized included, 0 skipped; GenDrake runs: 132 of 132 definitions emitted, 0 missing, 0 not in the corpus; Element over the corpus: 1216 elements reproduced in 207 definitions (1469 lines), 0 differing; Expression over the corpus: 747 values reproduced in 207 definitions (556 trees, 191 leaves), 0 differing; Definition over the corpus: 207 surfaces reproduced whole from 557 sections, 0 skipped; EXAMPLE-DOMAIN GEN MAP: 48 match, 0 differ, 0 error, 0 missing (of 48) — asserted zero differ; details in the log; RuleAspect over the corpus: 207 definitions, 24 rule sections reproduced, 0 skipped; ActorAspect over the corpus: 207 definitions, 15 actor sections reproduced, 0 skipped; PON CORPUS: 80 numbers, 550 expressions, 42 discrepancies — details in the log; CANONICAL CHECK: 80 numbers, 7 differ from generated canonical — details in the log; Scala TypeForm over the corpus: 2350 type forms spelled in 207 definitions (545 trees, 1805 leaves), 0 differing; drake surface losses: 0 fields across 207 types; Drake.parse scope: 134 draco + 73 mods types in, 0 codec-aspect + 0 drake-less held back; host text in values: 21 leaves of 3351 in 11 definitions, 0 outside the 11 named seams; DracoAspect over the corpus: 134 complete sections reproduced, 0 frozen authored-ahead baselines, 0 skipped; scenario in today's drake: 23 files, 0 rejected, 0 parsed-but-drifted, 23 clean; type leaves: 1805 in 207 definitions, 0 carrying host type syntax; Slot over the corpus: 1204 value-type slots reproduced in 207 definitions (99 arrows parenthesized), 0 differing; Refusal over the corpus: 207 definitions (4 carrying a payload), 0 refused; Uses over the corpus: 207 definitions, 100 records reproduced, 0 skipped; CodecAspect over the corpus: 207 definitions, 4 codec sections reproduced, 0 skipped; the forest runs: 1 of 2 ash alarms crossed to birch; Formal over the corpus: 36 formals reproduced in 207 definitions (33 lists, 7 bounded), 0 differing; rete subtype visibility: CO-DECLARATION DROPS THE FACT — each level works alone, together they see nothing; TypeForm over the corpus: 2350 type forms reproduced in 207 definitions (545 trees, 1805 leaves), 0 differing; edwardburke@Edwards-MacBook-Pro nexonix %. Source: 2026-11-29T14:49:02.292Z; source line 6687; extract record 17. The full pasted text is retained in the extract.)*

---

**[Claude]** *2026-11-29T14:49:23.817Z; source line 6709; extract record 18*

Your gate is green and matches my direct run on every headline, including the new `Scala TypeForm over` line: 1333 tests, zero failed, canceled, ignored or pending. The baseline is now **1333 tests / 96 suites**.

I recorded the gate in [git-record-2026-11-29-0943](../draco-git-record/git-record-2026-11-29-0943), DRACO.md (baseline entry, §5 line, closing paragraph), the handoff and the resume prompt. Nothing is committed yet.

### Commit

21 paths: the two new trios, the two domain trios, the engine, two test files, the record and five shared documents.

```bash
cd /Users/edwardburke/IdeaProjects/nexonix && paths=(CHANGELOG.md DEVELOPMENT_HANDOFF.md DEVELOPMENT_RESUME_PROMPT.md DRACO.md README.md draco-git-record/git-record-2026-11-29-0943 src/main/resources/draco/genscala/GenScala.drake src/main/resources/draco/genscala/GenScala.json src/main/resources/draco/genscala/TypeSpellingOf.drake src/main/resources/draco/genscala/TypeSpellingOf.json src/main/resources/draco/scalatarget/ScalaTarget.drake src/main/resources/draco/scalatarget/ScalaTarget.json src/main/resources/draco/scalatarget/Spelling.drake src/main/resources/draco/scalatarget/Spelling.json src/main/scala/draco/genscala/GenScala.scala src/main/scala/draco/genscala/TypeSpellingOf.scala src/main/scala/draco/scalatarget/ScalaTarget.scala src/main/scala/draco/scalatarget/Spelling.scala src/mods/scala/draco/DracoGenerator.scala src/test/scala/draco/format/dracon/DraconTest.scala src/test/scala/draco/genscala/TypeSpellingOfTest.scala) && git add -- "${paths[@]}" && git commit -F draco-git-record/git-record-2026-11-29-0943 -- "${paths[@]}" && git status --short && git log --oneline -1
```

`git status --short` should print nothing after the commit.

### Push

```bash
cd /Users/edwardburke/IdeaProjects/nexonix && git push origin main
```

Please paste the commit line and the push range. I'll fold the hash into the shared documents with the next commit, then measure the Scala side's next leaf and bring it as one point under #11.

---

*(Delegated action — Dev committed 0865957, “The Scala target's type-form renderer is a definition: genscala.TypeSpellingOf, deriving scalatarget.Spelling, read by the engine's scalaType (GitHub #11)” (21 files changed, 1228 insertions(+), 49 deletions(-)). `git log --oneline -1`: 0865957 (HEAD -> main) The Scala target's type-form renderer is a definition: genscala.TypeSpellingOf, deriving scalatarget.Spelling, read by the engine's scalaType (GitHub #11). Pushed to origin/main: 2412cce..0865957. Source: 2026-11-29T15:26:01.231Z; source line 6720; extract record 19. The full pasted text is retained in the extract.)*

---

**[Claude]** *2026-11-29T15:26:29.852Z; source line 6764; extract record 20*

`0865957` is committed and pushed (`2412cce..0865957`, 21 files). I'll fold the hash into the shared documents with the next commit.

### Next point: the Scala target's precedence table as a definition

The next leaf on the Scala side is the expression renderer, under [ejb816/nexonix#11](https://github.com/ejb816/nexonix/issues/11). On the drake side the table crossed first (`draketarget.Fixity`, `f80584d`) and the renderer after (`gendrake.ExpressionOf`, `cafb359`), because a definition in main cannot read a private table in mods. The same holds here.

**Measured**

- The Scala expression renderer in `DracoGenerator` is `render` (about 35 lines), `scalaParenthesized` (8), `bracketBlock` (12) and two private tables.
- `scalaPrecedence` has 14 rows over six levels, every operator grouping left: `* / %` at 9, `+ - ++` at 8, the four orderings at 6, `== !=` at 5, `&&` at 4, `||` at 3. It differs from drake's `Fixity` in both ranks and associativity, so it cannot be the same table.
- It has four reads, all inside `DracoGenerator`. No other file reads it.
- `scalaSymbols` is the other table: six declared names (`join`, `presence`, `progression`, `cons`, `add`, `guard`), each a function from rendered arguments to text. It is a different shape and a design question of its own.

**Recommendation:** one new trio and one delegation.

- **`draco.scalatarget.Precedence`**: the global `levels`, the 14 rows as `(Text, Int)` pairs, and `table`, their map. Listed by `ScalaTarget`.
- **Engine:** `scalaPrecedence` becomes `Precedence.table`; renderer logic is untouched.
- **Test:** a small suite pinning the rows and the minimal pairs the live generator writes from them.
- **Unchanged:** no generated file should move.

Things to know before accepting:

- **The name:** I checked this time. No definition named `Precedence` exists under main, mods or the test resources.
- **Shape:** unlike `Fixity`, this needs no record type, since every Scala operator here groups left. A bare level per operator is the whole content.
- **Gate impact:** one corpus type, so parse scope 135 + 73, 208 types, GenDrake 133 of 133, and no new grep line.

Left out: the symbol table, `bracketBlock` and the renderer itself, each a later point.

---

## Status

0865957 (`draco.scalatarget.Spelling`, a `Primal(Text)` listed by ScalaTarget, and `draco.genscala.TypeSpellingOf`, GenScala's first member, deriving it; the engine's `scalaType` one call to the definition, `scalaTypeExpression` removed; TypeSpellingOfTest's five tests, the 96th suite; 21 files) is committed and pushed by Dev after a gate of 1333 tests, every headline matching the second direct run and the new `Scala TypeForm over` line as expected, green on its first run. THE NAME FAILED FIRST: recommended and built as `genscala.TypeFormOf`, the definition was right — all 2350 type forms of the corpus spelled as the hand-written renderer spelled them — and the first direct run failed 12 of 1333 tests on one cause, the simple name ambiguous with `gendrake.TypeFormOf` under the resolver's unique lookup with no own-package precedence; the CLIs had been run before the full run and the two-stage loader had not. Dev accepted the rename (“Accepted, rename it”); nothing committed was touched, and the second direct run passed 1333. DRACO.md §6 gained the rule: a new definition's simple name is checked unique across the ontology before it is proposed. The reply that reported the failure also named, and did not recommend, own-package precedence in the resolver, decided against on October 20. One difference from the hand-written renderer, on malformed input only: a node that is none of the nine yields the empty text where the engine raised. OPEN AT THE CHAPTER'S CLOSE: the recommendation that the Scala precedence table become `draco.scalatarget.Precedence`, its name checked; chapter 145 carries its answer. GitHub #11 stays open. EgoActor and scripts/inspect-type.scala observed only; activation and .dcon deferred; PON suspended.
