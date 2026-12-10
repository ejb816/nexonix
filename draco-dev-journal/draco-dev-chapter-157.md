# Chapter 157 - Ontology Validation Rehearsed from a Consumer

**Session date:** December 9–10, 2026
**Topic:** The journal update for chapter 156 is delivered and committed (341f5e1). Dev accepts a rehearsal of ontology-level validation from a stand-in consumer against the clone-built thin jar: clean is quiet and five planted faults are each refused by name; the steps go into the Scala guide (b33a47a). A hand-written `DomainBuilder.problems` is recommended.

**Provenance:** Original Claude Code session `4589052c-8807-4bd1-b4e9-7cce48fb784c`, extract records 1–8; see the [bounded extract](sources/claude-2026-12-09-to-10-session-continued.jsonl) and [retrieval audit](sources/claude-2026-12-09-to-10-session-continued-audit.md). Assertive prompts and completed replies are verbatim apart from surrounding whitespace, the paste wrapper tags, repository-local link destinations and, where a reply carries its own second-level headings, one level of heading depth. Responsive command results are summarized as delegated-action notes; originals remain in the extract. Tools, reasoning, intermediate progress and compaction summaries are excluded. Session dates use America/New_York; timestamps are UTC; a source line is cited with the first eight characters of its session. Historical command blocks are dialogue, not instructions to execute now. The closing Status is a sourced maintenance summary, not dialogue.

---

*(Context, not dialogue — this message is the open turn that closes chapter 156, record 17 of the [previous extract](sources/claude-2026-12-07-to-09-session-continued.jsonl), repeated here as record 1 so that the exchange it opens is complete; its uuid and text hash equal the ones recorded there. It is the first button of the next-step box at source line 2533, “Bring the journal current (chapter 156) next?”.)*

**[Dev]** *2026-12-09T16:46:29.383Z; source 4589052c line 2542; extract record 1*

Accepted, build it

---

**[Claude]** *2026-12-09T16:49:11.505Z; source 4589052c line 2658; extract record 2*

The journal is current through chapter 156, written from this session's original record. Nothing is committed.

**What was written**
- **[Chapter 156](draco-dev-chapter-156.md):** the journal commit for chapters 153–155 (`7b3c63f`), the build version (`05a3717`), and the commit in the manifest (`31b773a`) with its clean-tree confirmation.
- **Extract and audit:** under `draco-dev-journal/sources/`, named `claude-2026-12-07-to-09-session-continued`.
- **Also updated:** the journal introduction, the sync markers in DRACO.md and README (now chapter 156), the handoff, the CHANGELOG and [git-record-2026-12-09-1147](../draco-git-record/git-record-2026-12-09-1147). These fold in `31b773a` and the clean-tree result, which the previous record had left as "still to show".

**How it was checked**
- **Counts:** 17 records — 9 from your side (5 button or typed messages, 4 pasted results) and 8 final replies. That makes 8 completed exchanges, with your acceptance of this update as the open turn.
- **Match to source:** every record was re-read from its source line and matched on uuid, timestamp and text hash.
- **Compaction:** one falls in the range, directly after your "Committed and pushed" of December 8. The original messages survive on both sides, and no summary is quoted.
- **Gate pastes:** both of today's were compared line by line with your gate paste for `30544b3`, and they are identical.
- **CUI:** nothing in the range describes the message domains.
- **Links:** all chapter and audit links resolve, and the symlink check passes.

**Two things the original record shows**
- You answered the December 7 journal commit with the button and no paste. The hash `7b3c63f` therefore enters the record through my reply, which read it from `git log`.
- The compaction summary said the closing message for that update had not been written, but the original record holds it. The audit notes this as an example of why summaries are never quoted.

This is documentation only, so there is no sbt gate; the baseline stays 1361 / 98.

Commit:

```bash
cd /Users/edwardburke/IdeaProjects/nexonix && paths=(draco-dev-journal/draco-dev-chapter-156.md draco-dev-journal/draco-dev-chapter-00-intro.md draco-dev-journal/sources/claude-2026-12-07-to-09-session-continued.jsonl draco-dev-journal/sources/claude-2026-12-07-to-09-session-continued-audit.md DRACO.md README.md DEVELOPMENT_HANDOFF.md CHANGELOG.md draco-git-record/git-record-2026-12-09-1147) && git add -- "${paths[@]}" && git commit -F draco-git-record/git-record-2026-12-09-1147 -- "${paths[@]}" && git status --short && git log --oneline -1
```

Expected: 9 files changed (four created), an empty `git status --short`, and the new commit's one-line log.

Push:

```bash
cd /Users/edwardburke/IdeaProjects/nexonix && git push origin main
```

Expected: `31b773a..<new hash>  main -> main`.

After this commit I have nothing further to recommend building for the dependency. The two open items are yours to call: the release itself, and whether `logback-classic` stays in the build's list.

---

*(Delegated action — Dev committed 341f5e1, “Journal chapter 156: the build version and the commit in the manifest” (9 files changed, 507 insertions(+), 9 deletions(-); the chapter, its extract and audit and `git-record-2026-12-09-1147` created). Pushed to origin/main: 31b773a..341f5e1. The next-step box before the paste (source line 2654) asked “Did the commit and push go through?” with the buttons “Committed and pushed” and “Correct the chapter”; Dev pasted the results. A compaction boundary falls directly after this paste (source line 2704); the reply below was written after it. Source: 2026-12-09T18:47:19.015Z; source 4589052c line 2674; extract record 3. The full pasted text is retained in the extract.)*

---

**[Claude]** *2026-12-09T18:48:27.542Z; source 4589052c line 2736; extract record 4*

The journal commit is in: `341f5e1` is pushed (`31b773a..341f5e1`). I built nothing this turn.

**Next point, one recommendation:** rehearse ontology-level validation from a stand-in consumer against the clone-built thin jar.

- **Why:** the December 2 rehearsal took the stand-in domains through parse, generate, compile, `DomainBuilder.define` / `validate` and a run. It did not compose a `DomainOntology` from consumer domains plus `DomainBuilder.canonical` and fire the core rules over it (Completeness, SelfDeclaration, DerivationResolvable, Uniqueness, FactDisjointness, CollectProblems). That is the step a service's own ontology work reaches first, and so far only this repository's tests and the dreams Editor have exercised it.
- **What I would do:** reuse the existing non-sensitive stand-in (inbound domain, outbound domain, transform domain between them), outside the repository. I would run it against `draco_2.13-0.1.0-beta.1-SNAPSHOT.jar` with only the libraries listed in the Scala guide. I would check that a clean ontology comes back quiet, and that three planted faults — a dangling parent, a duplicate identity, two rule fact types related by derivation — are each refused by name.
- **What changes here:** nothing unless the rehearsal finds a gap. A gap would come back to you as its own point before any fix. If it runs clean, the result is a short paragraph in the guide's §5, documentation only.
- **Limits:** I would run it on compiled classes and the jar from your last `sbt package`, not through sbt. Nothing about the real message domains is needed or asked for.

The two other open items remain yours to call: the release itself, and whether `logback-classic` stays in the build's list. The fold of `341f5e1` into DRACO.md and the handoff goes with the next record.

---

*(Context, not dialogue — before this message the app's next-step box asked “Rehearse ontology validation from a stand-in consumer against the jar?” with the buttons “Accepted, build it”, “Correct it”, a tool call at source line 2694, outside the reply text and not an extract record. The message below is the first button. It was sent on the evening of December 9 in America/New_York (December 10 in UTC).)*

**[Dev]** *2026-12-10T00:16:48.075Z; source 4589052c line 2748; extract record 5*

Accepted, build it

---

**[Claude]** *2026-12-10T00:20:27.640Z; source 4589052c line 2922; extract record 6*

The rehearsal found no gap: a stand-in consumer's ontology loads beside Draco's from the thin jar and the six core rules judge it correctly. Nothing in the framework changed; the result is documentation only.

**What ran.** Three stand-in domains with no sensitive content (`relay.inbound.Inbound`, `relay.outbound.Outbound`, and the transform domain `relay.transform.Relay` with two rules; 8 definitions), authored outside the repository and parsed with the jar's own `DrakeCLI`. The classpath was the jar from your clean-tree package run (`Draco-Commit` 31b773a) plus the guide's library table and nothing else. A short driver called `DomainBuilder.load(DomainBuilder.canonical ++ own, HostBindings.vocabulary)` and fired Completeness, SelfDeclaration, DerivationResolvable, Uniqueness, FactDisjointness and CollectProblems in one session.

**Clean stand-in:** 21 domains, 169 definitions, 171 derivations, 0 problems.

**Planted faults**, each in its own copy and each refused by name. This is five rather than the three I proposed, and the first behaved differently than I expected:

| fault | refused by | message |
|---|---|---|
| a parent nothing defines | the loader, before any rule | `Unknown type 'relay.outbound.Envelope' in the supplied ontology and bindings` |
| a listed member with no definition | Completeness | `member Receipt is declared but unauthored` |
| a second domain listing a member another owns | Uniqueness | `name relay.outbound.Report is owned by more than one domain` (twice) |
| two rules declaring a type and its parent as facts | FactDisjointness | names `Relay` and `relay.inbound.Amended derives relay.inbound.Reading` |
| a domain removed with `excluding` that another's member derives from | DerivationResolvable | `member Report derives from a type the ontology does not define` |

**Observed, not acted on:**
- Through `load`, a dangling parent never reaches DerivationResolvable, because strict resolution refuses it first. The rule only judges an ontology composed or changed afterwards.
- Uniqueness reports the same message once per owning domain.
- The jar has no single operation for this judgment. Only the dreams Editor fires the six rules, so a consumer writes the session itself (about fifteen lines).
- An outbound type that derives from an inbound type is refused in the transform between them, because its rules declare both as facts.

**Limits.** The stand-in is plain record types and two rules, with no actor, no parameterized type and no codec payload. I did not generate or run Scala this time. The December 2 rehearsal files had been cleared from the scratchpad, so I authored this stand-in anew; it is temporary too. The fifteen-line snippet in the guide is transcribed from the driver, not compiled in that exact form.

**Written:** a new "Validating a consumer ontology" part in `GETTING_STARTED_TARGET_SCALA.md` §5 (the steps, the five refusals, two consequences), plus the CHANGELOG entry, the DRACO.md paragraph, the handoff checkpoint and the record `draco-git-record/git-record-2026-12-09-1919`. These also fold `341f5e1`. No sbt gate is needed.

```bash
cd /Users/edwardburke/IdeaProjects/nexonix && git add draco-git-record/git-record-2026-12-09-1919 && git commit -F draco-git-record/git-record-2026-12-09-1919 -- GETTING_STARTED_TARGET_SCALA.md CHANGELOG.md DRACO.md DEVELOPMENT_HANDOFF.md draco-git-record/git-record-2026-12-09-1919
```

```bash
cd /Users/edwardburke/IdeaProjects/nexonix && git push origin main
```

Please paste the commit and push output. After that I will bring the next related point: whether the six-rule judgment should be one operation the jar offers.

---

*(Delegated action — Dev committed b33a47a, “Ontology validation is rehearsed from a stand-in consumer against the thin jar, and its steps are in the Scala guide” (5 files changed, 160 insertions(+), 2 deletions(-); `git-record-2026-12-09-1919` created). Pushed to origin/main: 341f5e1..b33a47a. The next-step box before the paste (source line 2906) asked “Commit and push the rehearsal's documentation?” with the buttons “Committed and pushed” and “Correct it”; Dev pasted the results. Source: 2026-12-10T17:05:02.226Z; source 4589052c line 2937; extract record 7. The full pasted text is retained in the extract.)*

---

**[Claude]** *2026-12-10T17:05:21.547Z; source 4589052c line 2963; extract record 8*

`b33a47a` is in and pushed (`341f5e1..b33a47a`). I will fold its hash into DRACO.md and the handoff with the next record.

**Next point, one recommendation:** give the jar one operation for the judgment the rehearsal had to write by hand — `DomainBuilder.problems(ontology: DomainOntology): Seq[Problem]`.

- **Why:** the rehearsal showed that a consumer holding the thin jar can load its ontology in one call but must then assemble the validation session itself. That means registering six rules, setting the collection buffer, inserting domains, definitions and the ontology, firing and closing. Only the dreams Editor does this today, inside its actor. `DomainBuilder.validate` is not a substitute: it judges one domain with three procedural checks and reads the classpath.
- **What it would be:** a hand-written method in `src/mods/scala/draco/DomainBuilder.scala` beside `load`, as `canonical` was. It registers Completeness, SelfDeclaration, DerivationResolvable, Uniqueness, FactDisjointness and CollectProblems in a knowledge of its own, fires them in a fresh session over the whole ontology, closes the session and returns the problems. An empty result is acceptance. A consumer then writes `DomainBuilder.problems(DomainBuilder.load(DomainBuilder.canonical ++ own, bindings))`.
- **What it would not touch:** the Editor, the six rules, `validate`, and every definition and generated file.
- **Test:** one new suite of about four cases: the canonical ontology is quiet, and a dangling parent, a doubly owned member and related fact types are each reported. The baseline would move to 1361 plus those cases and one suite.
- **Left as it is:** Uniqueness reporting the same message once per owning domain. The operation would return what the rules say; collapsing duplicates is a separate question about the rule.
- **Owning issue:** none fits, and I am not proposing one. This is not #11 work.
- **Gate:** this changes compiled code, so it needs my direct run of every suite and then your full `sbt test` and `sbt package`. The guide's fifteen-line snippet would shrink to the one call.

---

## Status

ONE JOURNAL COMMIT AND ONE DOCUMENTATION INCREMENT. (1) THE JOURNAL UPDATE for chapter 156 was delivered on December 9 and committed and pushed by Dev as 341f5e1 (record `git-record-2026-12-09-1147`). (2) THE VALIDATION REHEARSAL, accepted with “Accepted, build it” on the evening of December 9: the one item the consumer rehearsal of December 2 had left unrehearsed. A stand-in with no sensitive content (`relay.inbound.Inbound`, `relay.outbound.Outbound`, the transform domain `relay.transform.Relay`; 8 definitions, two rules), authored outside the repository, was parsed with the jar's own `DrakeCLI`, loaded with `DomainBuilder.load(DomainBuilder.canonical ++ own, HostBindings.vocabulary)` and judged by the six core rules in one hand-written session, against the thin jar at `Draco-Commit` 31b773a and the guide's library table alone. Clean: 21 domains, 169 definitions, 171 derivations, 0 problems. Five planted faults, each refused by name: a parent nothing defines (the loader, before any rule), an unauthored member (Completeness), a doubly owned member (Uniqueness, once per owner), related fact types (FactDisjointness), a member orphaned by `excluding` (DerivationResolvable). No gap found; nothing in the framework changed. Observed, not acted on: `load` refuses a dangling parent before DerivationResolvable can; the jar offers no single operation for the judgment; an outbound type deriving from an inbound type is refused in the transform between them. The Scala guide §5 gained “Validating a consumer ontology”. Documentation only, no sbt gate; committed and pushed by Dev on December 10 as b33a47a (record `git-record-2026-12-09-1919`). The baseline stays 1361 tests / 98 suites. THE CHAPTER CLOSES ON A RECOMMENDATION NOT ACCEPTED AS MADE: a hand-written `DomainBuilder.problems(ontology)`; chapter 158 opens with Dev's answer, which changes it. #11 paused; PON suspended; activation and .dcon deferred; nothing here describes the service's message domains.
