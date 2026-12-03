# Chapter 151 - No Logging Configuration, No org.nexonix Classes

**Session date:** December 3, 2026
**Topic:** Two more packaging increments on the binary dependency, each one entry in the `packageBin` filter: `logback.xml` left out (dfc57e1) and the older `org.nexonix` classes left out (5502424), each verified by Dev's gate and `sbt package`.

**Provenance:** Original Claude Code session `4589052c-8807-4bd1-b4e9-7cce48fb784c`, extract records 15–26; see the [bounded extract](sources/claude-2026-12-02-to-03-two-sessions.jsonl) and [retrieval audit](sources/claude-2026-12-02-to-03-two-sessions-audit.md). Assertive prompts and completed replies are verbatim apart from surrounding whitespace, the paste wrapper tags, repository-local link destinations and, where a reply carries its own second-level headings, one level of heading depth. Responsive command results are summarized as delegated-action notes; originals remain in the extract. Tools, reasoning, intermediate progress and compaction summaries are excluded. Session dates use America/New_York; timestamps are UTC; a source line is cited with the first eight characters of its session. Historical command blocks are dialogue, not instructions to execute now. The closing Status is a sourced maintenance summary, not dialogue.

---

*(Context, not dialogue — before this message the app's next-step box asked “Should logback.xml be left out of the packaged jar as well?” with the buttons “Accepted, build it”, “Correct it first”, a tool call at source line 336, outside the reply text and not an extract record. The message below is the first button. A compaction boundary falls inside the turn this message opened (source line 424): the build, its evidence and the next-step call (source line 405) precede it, and the closing reply was written after it.)*

**[Dev]** *2026-12-03T15:04:17.656Z; source 4589052c line 351; extract record 15*

Accepted, build it

---

**[Claude]** *2026-12-03T15:08:59.252Z; source 4589052c line 459; extract record 16*

`logback.xml` is now filtered out of the packaged jar in `build.sbt`, and the record, CHANGELOG, DRACO.md, README and handoff are written. Nothing is committed, and the sbt setting itself is unrun — your gate and `sbt package` are the check.

Evidence from my side:

- **Hand-built jar** without `domains` and `logback.xml`: 836 entries under `draco/`, no `logback.xml`.
- **Consumer rehearsal** against that jar: every line as against the jar of `087aefd`.
- **Logging probe:**
  - With the consumer's own `logback.xml`, it is the one found and used, with no warning.
  - For contrast, a jar that still carries the file, placed ahead of the consumer's, draws logback's "occurs multiple times" warning and DRACO's configuration wins.
- **Direct run:** 1362 tests / 100 suites including discovery, zero failed, canceled, ignored, pending or aborted, every headline identical to the December 2 run.

One consequence to know before you accept the gate: a consumer that supplies no logging configuration now gets logback's default, DEBUG and above on the console, where the shipped file gave INFO with Pekko at WARN.

Gate (expect 1362 tests, every headline unchanged; paste the grep output):

```bash
cd /Users/edwardburke/IdeaProjects/nexonix && sbt test 2>&1 | tee /tmp/sbt-test.log | grep -E "GEN MAP|surface losses|parse scope|host text|type leaves|PON CORPUS|CANONICAL|scenario in|forest runs|GenDrake runs|DomainAspect over|DracoAspect over|RuleAspect over|ActorAspect over|Uses over|CodecAspect over|Definition over|TypeForm over|Expression over|Element over|Formal over|Slot over|Refusal over|CO-DECLARATION|error|Failed|FAILED|^\[info\] Tests:"
```

Package check (expect 0, 0, 836):

```bash
cd /Users/edwardburke/IdeaProjects/nexonix && sbt package && unzip -l target/scala-2.13/draco_2.13-2.0.0-alpha.6.jar | grep -c " logback.xml$"; unzip -l target/scala-2.13/draco_2.13-2.0.0-alpha.6.jar | grep -c " domains/"; unzip -l target/scala-2.13/draco_2.13-2.0.0-alpha.6.jar | grep -c " draco/"
```

Once you paste both results I will fold them into the record and hand over the commit and push blocks. The record is [git-record-2026-12-03-1007](../draco-git-record/git-record-2026-12-03-1007).

---

*(Delegated action — Dev ran the full sbt gate: 1362 tests succeeded, 0 failed, 0 canceled, 0 ignored, 0 pending; its 27 headline lines are, apart from the shell prompt, line for line those of the gate paste reproduced in chapter 149 (extract record 3). `sbt package` (“completed Dec 3, 2026, 10:10:53 AM”) and three listing counts: 0 `logback.xml`, 0 under `domains/`, 836 under `draco/`. The next-step box before it (source line 405) asked “Did your gate pass and the jar listing show no logback.xml?”. Source: 2026-12-03T15:11:25.498Z; source 4589052c line 469; extract record 17. The full pasted text is retained in the extract.)*

---

**[Claude]** *2026-12-03T15:11:41.041Z; source 4589052c line 488; extract record 18*

The gate is green and the jar is clean: 1362 tests with every headline identical to my direct run, and the listing shows no `logback.xml`, nothing under `domains/` and 836 entries under `draco/`. I folded both results into the record, DRACO.md and the handoff; the baseline stays 1362 / 99.

Commit (six paths, the record as the message):

```bash
cd /Users/edwardburke/IdeaProjects/nexonix && git add draco-git-record/git-record-2026-12-03-1007 && git commit -F draco-git-record/git-record-2026-12-03-1007 -- build.sbt CHANGELOG.md DRACO.md README.md DEVELOPMENT_HANDOFF.md draco-git-record/git-record-2026-12-03-1007
```

Push:

```bash
cd /Users/edwardburke/IdeaProjects/nexonix && git push origin main
```

Paste the commit and push output and I will bring the next related point on the jar's contents.

---

*(Delegated action — Dev committed dfc57e1, “The packaged jar carries no logging configuration: logback.xml is left out of packageBin” (6 files changed, 103 insertions(+), 5 deletions(-); `git-record-2026-12-03-1007` created). Pushed to origin/main: 087aefd..dfc57e1. The paste opens with a fresh terminal's login line, the commands run from the home directory, as the standing rule about `cd` anticipates. The next-step box before it (source line 475) asked “Did the commit and push go through?”. Source: 2026-12-03T15:13:26.617Z; source 4589052c line 493; extract record 19. The full pasted text is retained in the extract.)*

---

**[Claude]** *2026-12-03T15:13:49.128Z; source 4589052c line 522; extract record 20*

`dfc57e1` is committed and pushed (`087aefd..dfc57e1`), and the tree is clean.

**Next related point: leave the older `org.nexonix` classes out of the packaged jar too.**

**What I measured:**
- The jar's 39 entries under `org/` come from nine source files under `src/main/scala/org/nexonix` (354 lines): a hand-written rete engine and its example, an early `format.Value`, an `archon` package object, and three `*Main` stubs.
- Nothing refers to them: no file under `src/main/scala/draco`, `src/mods` or the definitions names them, and no test uses them. The tests under `src/test/scala/org/nexonix` share the package name only; the one mention is a commented-out line in `TestRete.scala`.
- With them gone the jar would hold `draco/` (836 entries), `META-INF` and one zero-byte entry, `NullSourceContent`.

**Why it matters for the dependency:** a service would get a second, unrelated rete engine and a second `Value` type on its classpath under DRACO's own organization name.

**The change:** one more entry in the `packageBin` filter in `build.sbt`, dropping `org` and everything under it. Packaging only, as the two before it; the sources stay, and compilation, tests and the assembled jar are unaffected.

**Not recommended here:** deleting the nine source files. That removes history from the tree rather than from the jar, and is your decision on its own.

**Evidence I would bring:** a hand-built jar without `org/`, the consumer rehearsal rerun against it, and the direct run of every suite. Your check would again be the full gate plus `sbt package` and a listing.

**Observed, not part of this:** I did not trace where the zero-byte `NullSourceContent` entry at the jar's root comes from. The handoff still says "commit and push handed over" for the logback increment; I will fold `dfc57e1` into it with the next record.

---

*(Context, not dialogue — before this message the app's next-step box asked “Leave the older org.nexonix classes out of the packaged jar?” with the buttons “Accepted, build it”, “Correct it first”, a tool call at source line 517, outside the reply text and not an extract record. The message below is the first button.)*

**[Dev]** *2026-12-03T15:32:38.165Z; source 4589052c line 527; extract record 21*

Accepted, build it

---

**[Claude]** *2026-12-03T15:36:07.909Z; source 4589052c line 606; extract record 22*

The older `org.nexonix` classes are now filtered out of the packaged jar in `build.sbt`, and the record, CHANGELOG, DRACO.md, README and handoff are written. Nothing is committed, and the sbt setting itself is unrun — your gate and `sbt package` are the check.

Evidence from my side:

- **Hand-built jar** without `domains`, `logback.xml` and `org`: 836 entries under `draco/`, plus `META-INF` and `NullSourceContent`.
- **Consumer rehearsal** against that jar: every line as against the jar of `dfc57e1`.
- **Direct run:** 1362 tests / 100 suites including discovery, zero failed, canceled, ignored, pending or aborted, every headline identical to the previous direct run.

Gate (expect 1362 tests, every headline unchanged; paste the grep output):

```bash
cd /Users/edwardburke/IdeaProjects/nexonix && sbt test 2>&1 | tee /tmp/sbt-test.log | grep -E "GEN MAP|surface losses|parse scope|host text|type leaves|PON CORPUS|CANONICAL|scenario in|forest runs|GenDrake runs|DomainAspect over|DracoAspect over|RuleAspect over|ActorAspect over|Uses over|CodecAspect over|Definition over|TypeForm over|Expression over|Element over|Formal over|Slot over|Refusal over|CO-DECLARATION|error|Failed|FAILED|^\[info\] Tests:"
```

Package check (expect 0, 0, 0, 836, in the order `org/`, `logback.xml`, `domains/`, `draco/`):

```bash
cd /Users/edwardburke/IdeaProjects/nexonix && sbt package && unzip -l target/scala-2.13/draco_2.13-2.0.0-alpha.6.jar | grep -c " org/"; unzip -l target/scala-2.13/draco_2.13-2.0.0-alpha.6.jar | grep -c " logback.xml$"; unzip -l target/scala-2.13/draco_2.13-2.0.0-alpha.6.jar | grep -c " domains/"; unzip -l target/scala-2.13/draco_2.13-2.0.0-alpha.6.jar | grep -c " draco/"
```

Once you paste both results I will fold them into the record and hand over the commit and push blocks. The record is [git-record-2026-12-03-1035](../draco-git-record/git-record-2026-12-03-1035).

Observed, not acted on: the one remaining entry outside `draco/` and `META-INF` is the zero-byte `src/main/resources/NullSourceContent`. No source or definition names it in a text search; I did not determine whether anything reads it.

---

*(Delegated action — Dev ran the full sbt gate: 1362 tests succeeded, 0 failed, 0 canceled, 0 ignored, 0 pending; its 27 headline lines are, apart from the shell prompt, line for line those of the gate paste reproduced in chapter 149 (extract record 3). `sbt package` (“completed Dec 3, 2026, 10:45:48 AM”) and four listing counts: 0 under `org/`, 0 `logback.xml`, 0 under `domains/`, 836 under `draco/`. The next-step box before it (source line 602) asked “Did your gate pass and the jar listing show no org/ entries?”. Source: 2026-12-03T15:46:05.337Z; source 4589052c line 611; extract record 23. The full pasted text is retained in the extract.)*

---

**[Claude]** *2026-12-03T15:46:19.518Z; source 4589052c line 631; extract record 24*

The gate is green and the jar is clean: 1362 tests with every headline identical to my direct run, and the listing shows nothing under `org/`, no `logback.xml`, nothing under `domains/` and 836 entries under `draco/`. I folded both results into the record, DRACO.md and the handoff; the baseline stays 1362 / 99.

Commit (six paths, the record as the message):

```bash
cd /Users/edwardburke/IdeaProjects/nexonix && git add draco-git-record/git-record-2026-12-03-1035 && git commit -F draco-git-record/git-record-2026-12-03-1035 -- build.sbt CHANGELOG.md DRACO.md README.md DEVELOPMENT_HANDOFF.md draco-git-record/git-record-2026-12-03-1035
```

Push:

```bash
cd /Users/edwardburke/IdeaProjects/nexonix && git push origin main
```

Paste the commit and push output and I will bring the next related point.

---

*(Delegated action — Dev committed 5502424, “The packaged jar carries draco.* alone: the older org.nexonix classes are left out of packageBin” (6 files changed, 101 insertions(+), 5 deletions(-); `git-record-2026-12-03-1035` created). Pushed to origin/main: dfc57e1..5502424. The next-step box before it (source line 621) asked “Did the commit and push go through?”. Source: 2026-12-03T15:47:48.345Z; source 4589052c line 636; extract record 25. The full pasted text is retained in the extract.)*

---

**[Claude]** *2026-12-03T15:48:10.530Z; source 4589052c line 680; extract record 26*

`5502424` is committed and pushed (`dfc57e1..5502424`), and the tree is clean.

**Next related point: delete the two dead `NullSourceContent` resource files.**

**What I measured:**
- `src/main/resources/NullSourceContent` and `src/test/resources/NullSourceContent` are zero-byte files added in commit `60381a5` (September 2025).
- At that commit `SourceContent.scala` read the file as a classpath resource, as the fallback when a resource path was missing.
- That code is gone. `SourceContent` is now generated from its definition, its `Null` is built from a null root and an empty path, and no source, definition, script or build file names the file.
- It is the last entry in the packaged jar outside `draco/` and `META-INF`.

**The change:** remove both files from the tree. This is a deletion rather than a packaging filter, because there is nothing to keep: the files are empty and have no reader. No source, definition or test changes.

**The one difference from the last three increments:** this touches the tree, not only `build.sbt`, so the assembled jar and the test classpath lose the entry too.

**Evidence I would bring:** a hand-built jar without the entry, the consumer rehearsal rerun against it, and the direct run of every suite with both files removed from the loader roots. Your check would again be the full gate plus `sbt package` and a listing, this time showing only `draco/` and `META-INF`.

**Not part of this, none accepted:** the nine `org.nexonix` source files; the version and jar name; the consuming build's dependency list; the release. The handoff still says "commit and push handed over" for the `org.nexonix` increment; I will fold `5502424` into it with the next record.

---

## Status

TWO INCREMENTS, each accepted by Dev with “Accepted, build it”, each one more entry in the `packageBin` filter of 087aefd, packaging only, with no source, definition or test change and no owning issue. (1) `logback.xml` LEFT OUT: a library jar carrying a logging configuration competes with the consumer's own, decided by classpath order. A compaction boundary falls inside the turn that built it; the reply was written after it. Evidence: a hand-built jar; the rehearsal unchanged; a logging probe in three arrangements — the consumer's own configuration found and used with no warning, a jar still carrying the file ahead of it drawing logback's “occurs multiple times” warning and winning, and no configuration at all giving logback's default; direct run 1362 tests / 100 suites including discovery. ONE CONSEQUENCE flagged with the gate: a consumer supplying no logging configuration now gets DEBUG and above on the console where the shipped file gave INFO. Dev's gate 1362, `sbt package` 0 `logback.xml`, 0 under `domains/`, 836 under `draco/`; committed and pushed as dfc57e1 (087aefd..dfc57e1), record `git-record-2026-12-03-1007`. (2) THE OLDER `org.nexonix` CLASSES LEFT OUT: 39 jar entries from nine source files under `src/main/scala/org/nexonix` (a hand-written rete engine and its example, an early `format.Value`, an `archon` package object, three `*Main` stubs) that nothing under `draco`, `src/mods`, the definitions or the tests uses. The sources stay in the tree; deleting them was named as Dev's own decision and not recommended. Evidence: a hand-built jar, the rehearsal unchanged, direct run 1362 / 100. Dev's gate 1362, `sbt package` 0 under `org/`, 0 `logback.xml`, 0 under `domains/`, 836 under `draco/`; committed and pushed as 5502424 (dfc57e1..5502424), record `git-record-2026-12-03-1035`. The baseline stays 1362 tests / 99 suites. The reply that closes the chapter brings the next point, the two zero-byte `NullSourceContent` resource files, unanswered at the chapter's close. Not changed, none accepted: the nine `org.nexonix` sources; the version and jar name; the consuming build's dependency list; the release and its workflow. The service's message domains are CUI and nothing about them appears here. EgoActor and scripts/inspect-type.scala observed only; activation and .dcon deferred; PON suspended; #11 paused.
