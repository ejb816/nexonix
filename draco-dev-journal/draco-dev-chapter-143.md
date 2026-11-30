# Chapter 143 - The Formals Check Committed, and the Scala Generator's Brace Rewrite Removed

**Session date:** November 15 and November 29, 2026
**Topic:** Chapters 140–142 are written and ride in 8d06c4e with the formals check after Dev's gate of 1317. Two weeks later the thread under GitHub #11 crosses to the Scala side: the generator's string-era brace rewrite is removed (2412cce), and the Scala type-form renderer is recommended as a definition.

**Provenance:** Original Claude Code session `92b66875-d6a1-4bde-bc3d-a3186065293e`, extract records 1–12; see the [bounded extract](sources/claude-2026-11-15-to-29-session-2-continued.jsonl) and [retrieval audit](sources/claude-2026-11-15-to-29-session-2-continued-audit.md). Assertive prompts and completed replies are verbatim apart from surrounding whitespace, the paste wrapper tags, repository-local link destinations and, where a reply carries its own second-level headings, one level of heading depth. Responsive command results are summarized as delegated-action notes; originals remain in the extract. Tools, reasoning, intermediate progress and compaction summaries are excluded. Session dates use America/New_York; timestamps are UTC. Historical command blocks are dialogue, not instructions to execute now. The closing Status is a sourced maintenance summary, not dialogue.

---

*(Context, not dialogue — this message is the open turn of chapter 142 (record 31 of the previous extract), repeated here as record 1 so that the exchange it opens is complete. Before it the app's next-step box asked “Run the full gate and paste the Tests line and headlines?” with the buttons “Gate is green”, “Journal first”, a tool call at source line 5892, inside the previous extract's prefix.)*

**[Dev]** *2026-11-15T14:19:56.397Z; source line 5899; extract record 1*

Journal first

---

**[Claude]** *2026-11-15T14:22:50.965Z; source line 6013; extract record 2*

The journal is current through chapter 142, and the chapters will ride in the same commit as the formals check. Your gate on that increment has still not run, and nothing is committed.

### What was written

- **[Chapter 140](draco-dev-chapter-140.md)**: chapters 137–139 committed with the failure form (`ed37e5d`), then the first element refusal as data (`05aa585`, 1291).
- **[Chapter 141](draco-dev-chapter-141.md)**: the block-value refusal (`6e475be`, 1292) and Dracon's `keys` and `compact` (`101ea48`, 1293).
- **[Chapter 142](draco-dev-chapter-142.md)**: the value-tree refusal (`980de86`, 1305) and the formals check through my direct run, closing on your "Journal first" as the open turn.
- One [extract](sources/claude-2026-11-14-to-15-session-2-continued.jsonl) and one [audit](sources/claude-2026-11-14-to-15-session-2-continued-audit.md).

### Evidence

- 31 original records: 16 of your messages (7 assertive, 9 pastes) and 15 final replies, making 15 completed exchanges and one open turn.
- All 31 were re-read from their source lines and matched on uuid, timestamp and text hash.
- One compaction boundary falls in the range, directly after your acceptance of the formals check; originals survive on both sides and no summary is quoted.
- Two of my messages are excluded as intermediate and named in the audit. Each ended a turn while the background suite run was pending, and the turn resumed on a task notification, not on a message from you. The final reply restates what they said.
- The repository link checker passes.

### Shared documents

The introduction's count, checkpoint paragraph and index are updated. The `draco-docs-synced-through` markers in DRACO.md and README.md advance to chapter 142. The handoff, the resume prompt, the CHANGELOG and [git-record-2026-11-15-0916](../draco-git-record/git-record-2026-11-15-0916) each say the journal rides in this commit.

### Gate

The block is unchanged from my previous message:

```bash
cd /Users/edwardburke/IdeaProjects/nexonix && sbt test 2>&1 | tee /tmp/sbt-test.log | grep -E "GEN MAP|surface losses|parse scope|host text|type leaves|PON CORPUS|CANONICAL|scenario in|forest runs|GenDrake runs|DomainAspect over|DracoAspect over|RuleAspect over|ActorAspect over|Uses over|CodecAspect over|Definition over|TypeForm over|Expression over|Element over|Formal over|Slot over|Refusal over|CO-DECLARATION|error|Failed|FAILED|^\[info\] Tests:"
```

Please paste the `Tests:` line and the headlines. I expect 1317 tests, with the headlines listed in my previous message. After a green gate I'll record it and hand over the commit and push blocks.

---

*(Delegated action — Dev ran the full sbt gate: 1317 tests succeeded, 0 failed, 0 canceled, 0 ignored, 0 pending. Reported headlines: DomainAspect over the corpus: 132 complete sections reproduced, 1 parameterized included, 0 skipped; GenDrake runs: 130 of 130 definitions emitted, 0 missing, 0 not in the corpus; Element over the corpus: 1203 elements reproduced in 205 definitions (1456 lines), 0 differing; Expression over the corpus: 736 values reproduced in 205 definitions (546 trees, 190 leaves), 0 differing; Definition over the corpus: 205 surfaces reproduced whole from 551 sections, 0 skipped; EXAMPLE-DOMAIN GEN MAP: 48 match, 0 differ, 0 error, 0 missing (of 48) — asserted zero differ; details in the log; RuleAspect over the corpus: 205 definitions, 24 rule sections reproduced, 0 skipped; ActorAspect over the corpus: 205 definitions, 15 actor sections reproduced, 0 skipped; PON CORPUS: 80 numbers, 550 expressions, 42 discrepancies — details in the log; CANONICAL CHECK: 80 numbers, 7 differ from generated canonical — details in the log; drake surface losses: 0 fields across 205 types; Drake.parse scope: 132 draco + 73 mods types in, 0 codec-aspect + 0 drake-less held back; host text in values: 21 leaves of 3190 in 11 definitions, 0 outside the 11 named seams; DracoAspect over the corpus: 132 complete sections reproduced, 0 frozen authored-ahead baselines, 0 skipped; scenario in today's drake: 23 files, 0 rejected, 0 parsed-but-drifted, 23 clean; type leaves: 1778 in 205 definitions, 0 carrying host type syntax; Slot over the corpus: 1189 value-type slots reproduced in 205 definitions (93 arrows parenthesized), 0 differing; Refusal over the corpus: 205 definitions (4 carrying a payload), 0 refused; Uses over the corpus: 205 definitions, 98 records reproduced, 0 skipped; CodecAspect over the corpus: 205 definitions, 4 codec sections reproduced, 0 skipped; the forest runs: 1 of 2 ash alarms crossed to birch; Formal over the corpus: 36 formals reproduced in 205 definitions (33 lists, 7 bounded), 0 differing; rete subtype visibility: CO-DECLARATION DROPS THE FACT — each level works alone, together they see nothing; TypeForm over the corpus: 2316 type forms reproduced in 205 definitions (538 trees, 1778 leaves), 0 differing; edwardburke@Mac nexonix %. Source: 2026-11-15T16:06:41.105Z; source line 6023; extract record 3. The full pasted text is retained in the extract.)*

---

**[Claude]** *2026-11-15T16:07:25.700Z; source line 6111; extract record 4*

Your gate is green and matches my direct run on every headline: 1317 tests, zero failed, canceled, ignored or pending. The baseline is now **1317 tests / 95 suites**.

I recorded the gate in [git-record-2026-11-15-0916](../draco-git-record/git-record-2026-11-15-0916), DRACO.md (baseline entry, §5 line, closing paragraph), the handoff and the resume prompt. Nothing is committed yet.

### Commit

27 paths: the formals check, the deleted `MethodTypeParameters.scala`, journal chapters 140–142 with their extract and audit, and the shared documents.

```bash
cd /Users/edwardburke/IdeaProjects/nexonix && paths=(CHANGELOG.md DEVELOPMENT_HANDOFF.md DEVELOPMENT_RESUME_PROMPT.md DRACO.md README.md draco-dev-journal/draco-dev-chapter-00-intro.md draco-dev-journal/draco-dev-chapter-140.md draco-dev-journal/draco-dev-chapter-141.md draco-dev-journal/draco-dev-chapter-142.md draco-dev-journal/sources/claude-2026-11-14-to-15-session-2-continued-audit.md draco-dev-journal/sources/claude-2026-11-14-to-15-session-2-continued.jsonl draco-git-record/git-record-2026-11-15-0916 src/main/resources/draco/Draco.drake src/main/resources/draco/Draco.json src/main/resources/draco/FormalsRefusalOf.drake src/main/resources/draco/FormalsRefusalOf.json src/main/resources/draco/gendrake/ElementRefusalOf.drake src/main/resources/draco/gendrake/ElementRefusalOf.json src/main/scala/draco/Draco.scala src/main/scala/draco/FormalsRefusalOf.scala src/main/scala/draco/gendrake/ElementRefusalOf.scala src/mods/scala/draco/DracoGenerator.scala src/mods/scala/draco/Drake.scala src/mods/scala/draco/MethodTypeParameters.scala src/test/scala/draco/FormalsRefusalOfTest.scala src/test/scala/draco/MethodTypeParameterTest.scala src/test/scala/draco/gendrake/ElementRefusalOfTest.scala) && git add -- "${paths[@]}" && git commit -F draco-git-record/git-record-2026-11-15-0916 -- "${paths[@]}" && git status --short && git log --oneline -1
```

`git status --short` should print nothing after the commit.

### Push

```bash
cd /Users/edwardburke/IdeaProjects/nexonix && git push origin main
```

Please paste the commit line and the push range. I'll fold the hash into the shared documents with the next commit and bring the next related point under #11.

---

*(Delegated action — Dev committed 8d06c4e, “The formals check is a definition: draco.FormalsRefusalOf returns the reasons, read by the emitter, the parser and the Scala generator (GitHub #11)” (27 files changed, 2332 insertions(+), 104 deletions(-)). `git log --oneline -1`: 8d06c4e (HEAD -> main) The formals check is a definition: draco.FormalsRefusalOf returns the reasons, read by the emitter, the parser and the Scala generator (GitHub #11). Pushed to origin/main: 980de86..8d06c4e. Source: 2026-11-15T16:38:13.587Z; source line 6115; extract record 5. The full pasted text is retained in the extract.)*

---

**[Claude]** *2026-11-15T16:39:20.234Z; source line 6181; extract record 6*

`8d06c4e` is committed and pushed (`980de86..8d06c4e`, 27 files). I'll fold the hash into the shared documents with the next commit.

### Where #11 stands

The drake emit side is finished: `Drake.emit` raises the first Problem of `RefusalOf` and makes one call to `DefinitionOf`. What remains hand-written under #11 is the drake parser and the whole Scala side (`DracoGenerator`, 2554 lines; `draco.genscala` has no members yet).

### Next point: the Scala generator's string-era type rewrite

The Scala side should start where the drake side did, at the type-form renderer. On the drake side, the string-era respelling was removed first (`e8dbd11`), then the renderer became a definition (`270ca7d`). The Scala generator has the same leftover.

- **What it is:** `scalaTypeExpression` rewrites a type written as text: `{T}` to `Set[T]`, `{K, V}` to `Map[K, V]`, `mut {T}` to `mutable.Set[T]`. It is about 40 lines plus a private `splitTypeArguments`. It dates from before type-form trees (2026-09-17).
- **Measured:** 1925 type leaves across main, mods and test resources, and none carries a brace. Trees reach `scalaType`, which spells `Set` and `Map` itself. The rewrite has no input left.
- **What stays live in it:** one row, `draco.drake.Text` to `String`.

**Recommendation:** remove the brace rewrite and `splitTypeArguments` from `DracoGenerator`, leaving `scalaTypeExpression` as the `Text` row and the identity.

- **Unchanged:** no definition, JSON or generated Scala changes. `TypeLeafTest` already asserts main and mods carry no host-spelled leaf.
- **New assertion:** one test that no type leaf in the test resources carries a brace either, since `TypeLeafTest` does not walk them.
- **Not yet checked:** whether any existing test feeds a brace string to the generator directly. My grep found none; the direct run will settle it.

Left out of this increment:

- **`genscala.TypeFormOf`**, the renderer as a definition. It is the point after this one, and it raises a design question of its own: what a Scala-side transform derives, since `draketarget.Surface` has no `scalatarget` counterpart.
- **Three host-spelled leaves in two test resources** (Natural's `Primal[Int]`, TupleFact's `(Int,Int,Int)`). They have no braces and pass through as identity, so they are untouched.

---

*(Context, not dialogue — before this answer the app's next-step box asked “Remove the Scala generator's dead string-era brace rewrite as the next increment?” with the buttons “Accepted, build it”, “Correct it first”. The question is a tool call at source line 6178, outside the reply text, and is not an extract record.)*

**[Dev]** *2026-11-29T13:53:21.976Z; source line 6191; extract record 7*

Accepted, build it

---

**[Claude]** *2026-11-29T13:57:18.798Z; source line 6389; extract record 8*

The brace rewrite is removed and my direct run is green on its first run: 1318 tests, zero failed, canceled, ignored, pending or aborted. Your full gate has not run and nothing is committed.

### What changed

- **Engine:** `scalaTypeExpression` in [DracoGenerator.scala](../src/mods/scala/draco/DracoGenerator.scala) is now one row (`draco.drake.Text` to `String`) and the identity. The brace rewrite and `splitTypeArguments` are gone (15 lines in, 78 out), and three stale comments beside them are corrected.
- **Test:** [TypeLeafTest.scala](../src/test/scala/draco/TypeLeafTest.scala) gains one case. It asserts that no type leaf in the test resources carries a brace, and pins the Scala target's leaf and tree spellings.
- **Unchanged:** no definition, JSON or generated Scala file moved, and no existing test fed a brace string to the generator.

Every headline is unchanged from the 1317 baseline, so the gate should print the same lines you pasted on November 15, with the count one higher.

The session scratchpad was cleared since November 15, so I rebuilt the direct-run overlay from the build outputs. The handoff notes how.

### Gate

```bash
cd /Users/edwardburke/IdeaProjects/nexonix && sbt test 2>&1 | tee /tmp/sbt-test.log | grep -E "GEN MAP|surface losses|parse scope|host text|type leaves|PON CORPUS|CANONICAL|scenario in|forest runs|GenDrake runs|DomainAspect over|DracoAspect over|RuleAspect over|ActorAspect over|Uses over|CodecAspect over|Definition over|TypeForm over|Expression over|Element over|Formal over|Slot over|Refusal over|CO-DECLARATION|error|Failed|FAILED|^\[info\] Tests:"
```

Please paste the `Tests:` line and the headlines. I expect 1318 tests. After a green gate I'll record it in [git-record-2026-11-29-0910](../draco-git-record/git-record-2026-11-29-0910) and the shared documents, then hand over the commit and push blocks.

---

*(Delegated action — Dev ran the full sbt gate: 1318 tests succeeded, 0 failed, 0 canceled, 0 ignored, 0 pending. Reported headlines: DomainAspect over the corpus: 132 complete sections reproduced, 1 parameterized included, 0 skipped; GenDrake runs: 130 of 130 definitions emitted, 0 missing, 0 not in the corpus; Element over the corpus: 1203 elements reproduced in 205 definitions (1456 lines), 0 differing; Expression over the corpus: 736 values reproduced in 205 definitions (546 trees, 190 leaves), 0 differing; Definition over the corpus: 205 surfaces reproduced whole from 551 sections, 0 skipped; EXAMPLE-DOMAIN GEN MAP: 48 match, 0 differ, 0 error, 0 missing (of 48) — asserted zero differ; details in the log; RuleAspect over the corpus: 205 definitions, 24 rule sections reproduced, 0 skipped; ActorAspect over the corpus: 205 definitions, 15 actor sections reproduced, 0 skipped; PON CORPUS: 80 numbers, 550 expressions, 42 discrepancies — details in the log; CANONICAL CHECK: 80 numbers, 7 differ from generated canonical — details in the log; drake surface losses: 0 fields across 205 types; Drake.parse scope: 132 draco + 73 mods types in, 0 codec-aspect + 0 drake-less held back; host text in values: 21 leaves of 3190 in 11 definitions, 0 outside the 11 named seams; DracoAspect over the corpus: 132 complete sections reproduced, 0 frozen authored-ahead baselines, 0 skipped; scenario in today's drake: 23 files, 0 rejected, 0 parsed-but-drifted, 23 clean; type leaves: 1778 in 205 definitions, 0 carrying host type syntax; Slot over the corpus: 1189 value-type slots reproduced in 205 definitions (93 arrows parenthesized), 0 differing; Refusal over the corpus: 205 definitions (4 carrying a payload), 0 refused; Uses over the corpus: 205 definitions, 98 records reproduced, 0 skipped; CodecAspect over the corpus: 205 definitions, 4 codec sections reproduced, 0 skipped; the forest runs: 1 of 2 ash alarms crossed to birch; Formal over the corpus: 36 formals reproduced in 205 definitions (33 lists, 7 bounded), 0 differing; rete subtype visibility: CO-DECLARATION DROPS THE FACT — each level works alone, together they see nothing; TypeForm over the corpus: 2316 type forms reproduced in 205 definitions (538 trees, 1778 leaves), 0 differing; edwardburke@Edwards-MacBook-Pro nexonix %. Source: 2026-11-29T14:00:01.087Z; source line 6394; extract record 9. The full pasted text is retained in the extract.)*

---

**[Claude]** *2026-11-29T14:00:18.097Z; source line 6416; extract record 10*

Your gate is green and matches my direct run on every headline: 1318 tests, zero failed, canceled, ignored or pending. The baseline is now **1318 tests / 95 suites**.

I recorded the gate in [git-record-2026-11-29-0910](../draco-git-record/git-record-2026-11-29-0910), DRACO.md (baseline entry, §5 line, closing paragraph), the handoff and the resume prompt. Nothing is committed yet.

### Commit

Seven paths: the engine, the test, the record and the four shared documents.

```bash
cd /Users/edwardburke/IdeaProjects/nexonix && paths=(CHANGELOG.md DEVELOPMENT_HANDOFF.md DEVELOPMENT_RESUME_PROMPT.md DRACO.md draco-git-record/git-record-2026-11-29-0910 src/mods/scala/draco/DracoGenerator.scala src/test/scala/draco/TypeLeafTest.scala) && git add -- "${paths[@]}" && git commit -F draco-git-record/git-record-2026-11-29-0910 -- "${paths[@]}" && git status --short && git log --oneline -1
```

`git status --short` should print nothing after the commit.

### Push

```bash
cd /Users/edwardburke/IdeaProjects/nexonix && git push origin main
```

Please paste the commit line and the push range. I'll fold the hash into the shared documents with the next commit and bring the next point under #11, which is the Scala type-form renderer as a definition.

---

*(Delegated action — Dev committed 2412cce, “The Scala generator's string-era brace rewrite is removed: a type leaf is spelled as authored, but for the Text row (GitHub #11)” (7 files changed, 147 insertions(+), 91 deletions(-)). `git log --oneline -1`: 2412cce (HEAD -> main) The Scala generator's string-era brace rewrite is removed: a type leaf is spelled as authored, but for the Text row (GitHub #11). Pushed to origin/main: 8d06c4e..2412cce. Source: 2026-11-29T14:01:26.096Z; source line 6421; extract record 11. The full pasted text is retained in the extract.)*

---

**[Claude]** *2026-11-29T14:01:57.512Z; source line 6444; extract record 12*

`2412cce` is committed and pushed (`8d06c4e..2412cce`, 7 files). I'll fold the hash into the shared documents with the next commit.

### Next point: the Scala type-form renderer as a definition

This is the Scala-side counterpart of `gendrake.TypeFormOf` (`270ca7d`), under [ejb816/nexonix#11](https://github.com/ejb816/nexonix/issues/11), and the first member `draco.genscala` would have.

**Measured**

- `scalaType` in `DracoGenerator` is 22 lines over the same nine node kinds, recursive, with the leaf going through the one `Text` row left after `2412cce`.
- It has three callers, all inside the engine: `targetType`, the foreign-derivation branch of `typeExtends`, and through `targetType` the type-parameter spelling.
- `draco.scalatarget` holds only `CirceCodecs` and `HostBindings`. There is nothing for a Scala-side transform to derive. On the drake side every renderer derives `draketarget.Surface`, which is `Primal(Text)` with a `value`.

**The design question** is what the transform derives. Three candidates:

| Candidate | Problem |
|---|---|
| `draketarget.Surface` | Wrong target: `GenScala`'s target is `ScalaTarget`. |
| `generator.Emission` | Already means one whole emitted definition. |
| A new `scalatarget` type | None; it mirrors `Surface`. |

**Recommendation:** two new trios and one delegation.

- **`draco.scalatarget.Spelling`**: `Primal(Text)` with factory `par value Text`, listed by `ScalaTarget`. The name is the word DRACO.md already uses for what the Scala target produces. I avoided `Source` because `draco.Source` exists and the compact form would have to keep the new one qualified everywhere.
- **`draco.genscala.TypeFormOf`**: factory `par form Dracon`, deriving `Spelling`, listed by `GenScala`. It carries the nine nodes as `scalaType` spells them (`Seq`/`Set`/`Map`, the three `mutable` containers, `F[A, B]`, `Unit` for the empty tuple, `=>` with a parenthesized arrow on the left, the two bounds) and the `Text` row on a leaf.
- **Engine:** `scalaType` delegates to it; `scalaTypeExpression` goes.

Things to know before accepting:

- **One behaviour difference, on malformed input only:** a node that is none of the nine yields empty text where `scalaType` raises. The drake renderer made the same trade.
- **Not probed:** whether the dispatch generates and compiles as written. The drake one did on its first attempt.
- **Gate impact:** two corpus types, so parse scope 134 + 73, 207 types, GenDrake 132 of 132, plus one new suite with its own `over the corpus` headline in the gate grep.

Left out: the expression renderer and everything above it on the Scala side.

---

## Status

Chapters 140–142, their extract and audit were written on November 15 before the gate of the formals check and ride in its commit. 8d06c4e (`draco.FormalsRefusalOf`, read by `gendrake.ElementRefusalOf`, the parser and the Scala generator; `MethodTypeParameters.scala` deleted; 27 files) is committed and pushed by Dev after a gate of 1317 tests, every headline matching the direct run, green on its first run. One compaction boundary falls directly after Dev's paste of that gate; the reply recording it was written after the boundary. The session then rested for two weeks: no record lies between the recommendation of November 15 and its acceptance on November 29. 2412cce (the Scala generator's string-era brace rewrite and its private `splitTypeArguments` removed, `scalaTypeExpression` left as the `draco.drake.Text` row and the identity; one test added to TypeLeafTest; 7 files) is committed and pushed by Dev after a gate of 1318 tests, every headline unchanged, green on its first run; its direct run passed 1318 tests on its first run. It is the first increment under GitHub #11 on the Scala side, the drake emit side being finished. OPEN AT THE CHAPTER'S CLOSE: the recommendation that the Scala type-form renderer become a definition — `draco.scalatarget.Spelling` and `draco.genscala.TypeFormOf` — with the name not checked for uniqueness and the dispatch not probed; chapter 144 carries its answer. Suite counts are the direct runs' less their discovery wrapper; Dev's pastes carry the `Tests:` line and the headlines only. GitHub #11 stays open. EgoActor and scripts/inspect-type.scala observed only; activation and .dcon deferred; PON suspended.
