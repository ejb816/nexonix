# Chapter 154 - The Older org.nexonix Sources Deleted

**Session date:** December 7, 2026
**Topic:** The nine older `org.nexonix` source files and the one empty test that named a type of theirs are deleted, and `circe-generic` leaves the build; the baseline moves to 1361 tests / 98 suites. Verified by Dev's gate and `sbt package`, committed as 30544b3 — the commit block run from the app by an unintended click.

**Provenance:** Original Claude Code session `4589052c-8807-4bd1-b4e9-7cce48fb784c`, extract records 17–24; see the [bounded extract](sources/claude-2026-12-03-to-07-session-continued.jsonl) and [retrieval audit](sources/claude-2026-12-03-to-07-session-continued-audit.md). Assertive prompts and completed replies are verbatim apart from surrounding whitespace, the paste wrapper tags, repository-local link destinations and, where a reply carries its own second-level headings, one level of heading depth. Responsive command results are summarized as delegated-action notes; originals remain in the extract. Tools, reasoning, intermediate progress and compaction summaries are excluded. Session dates use America/New_York; timestamps are UTC; a source line is cited with the first eight characters of its session. Historical command blocks are dialogue, not instructions to execute now. The closing Status is a sourced maintenance summary, not dialogue.

---

*(Context, not dialogue — before this message the app's next-step box asked “Remove the nine org.nexonix sources, TestRete and circe-generic?” with the buttons “Accepted, build it”, “Correct it first”, a tool call at source line 1622, outside the reply text and not an extract record. The message below is the first button.)*

**[Dev]** *2026-12-07T13:54:49.778Z; source 4589052c line 1637; extract record 17*

Accepted, build it

---

**[Claude]** *2026-12-07T13:58:26.045Z; source 4589052c line 1722; extract record 18*

The nine older `org.nexonix` sources and the empty `TestRete` are deleted, and `circe-generic` is out of `build.sbt`. Nothing is committed and sbt has not been run.

**What changed**
- **Deleted:** the nine files under `src/main/scala/org/nexonix`, and `src/test/scala/org/nexonix/rules/rete/TestRete.scala`.
- **`build.sbt`:** the `circe-generic` declaration and its row are gone, and so is the `org` clause of the `packageBin` filter, which had nothing left to drop.
- **Guide and README:** the sentences on what the build lists and what the jar leaves out.
- **Record and shared documents:** [git-record-2026-12-07-0857](../draco-git-record/git-record-2026-12-07-0857), the CHANGELOG, DRACO.md and the handoff, which also fold in `89110f5`. The record carries the correction about `TestRete`.

**Evidence so far:** I took the old class files, `TestRete`'s class and the `circe-generic` jar off the classpath and ran every discovered suite. It passed 1361 tests / 99 suites including discovery, with every headline as at `89110f5`.

**What that run does not show:**
- It removes classes rather than recompiling, so only `sbt test` proves the remaining sources compile without the ten files and the library.
- I did not determine whether another library needs `shapeless`, which `circe-generic` brought in; sbt resolves that at the gate.

**Baseline:** this moves it from 1362 / 99 to 1361 / 98, by the one empty test and its suite. I will update the baseline sentence in DRACO.md §1 once your gate confirms it.

Gate:

```bash
cd /Users/edwardburke/IdeaProjects/nexonix && sbt test 2>&1 | tee /tmp/sbt-test.log | grep -E "GEN MAP|surface losses|parse scope|host text|type leaves|PON CORPUS|CANONICAL|scenario in|forest runs|GenDrake runs|DomainAspect over|DracoAspect over|RuleAspect over|ActorAspect over|Uses over|CodecAspect over|Definition over|TypeForm over|Expression over|Element over|Formal over|Slot over|Refusal over|CO-DECLARATION|error|Failed|FAILED|^\[info\] Tests:"
```

Expected: `Tests: succeeded 1361, failed 0`, every headline unchanged.

Package and listing:

```bash
cd /Users/edwardburke/IdeaProjects/nexonix && sbt package 2>&1 | tail -3 && jar tf target/scala-2.13/draco_2.13-2.0.0-alpha.6.jar | grep -c "^draco/" && jar tf target/scala-2.13/draco_2.13-2.0.0-alpha.6.jar | grep -vc "^draco/\|^META-INF/"
```

Expected: `836`, then `0`.

Paste both outputs and I will add the gate result to the record and hand over the commit and push blocks.

---

*(Delegated action — Dev ran the full sbt gate on December 7: 1361 tests succeeded, 0 failed, 0 canceled, 0 ignored, 0 pending — one test fewer, the deleted `TestRete`; its 27 headline lines are otherwise, apart from the shell prompt, line for line those of the gate paste reproduced in chapter 149. Dev then ran `sbt package` (“completed Dec 7, 2026, 9:40:18 AM”) and the two listing counts: 836 entries under `draco/`, 0 outside `draco/` and `META-INF/`. The next-step box before it (source line 1718) asked “Did the gate and the package listing come out as expected?”. Source: 2026-12-07T14:40:36.521Z; source 4589052c line 1727; extract record 19. The full pasted text is retained in the extract.)*

---

**[Claude]** *2026-12-07T14:41:07.462Z; source 4589052c line 1760; extract record 20*

The gate is green and it settles what the direct run could not: everything compiles without the ten files and `circe-generic`, and sbt resolves the dependency list without it. It ran 1361 tests with zero failed, canceled, ignored or pending, and every headline matches the direct run. The package listing is 836 under `draco/` and 0 outside `draco/` and `META-INF/`.

I added the gate result to [git-record-2026-12-07-0857](../draco-git-record/git-record-2026-12-07-0857), DRACO.md and the handoff. DRACO.md §1 now states the baseline as 1361 tests / 98 suites.

Commit:

```bash
cd /Users/edwardburke/IdeaProjects/nexonix && docs=(build.sbt GETTING_STARTED_TARGET_SCALA.md README.md CHANGELOG.md DEVELOPMENT_HANDOFF.md DRACO.md draco-git-record/git-record-2026-12-07-0857) && gone=(src/main/scala/org src/test/scala/org/nexonix/rules/rete/TestRete.scala) && git add -- "${docs[@]}" && git commit -F draco-git-record/git-record-2026-12-07-0857 -- "${docs[@]}" "${gone[@]}" && git status --short && git log --oneline -1
```

Expected: 17 files changed (seven written, ten deleted), an empty `git status --short`, and the new commit's one-line log. The ten deletions are named only on the commit, not on `git add`, so the block works whether or not the IDE has already staged them.

Push:

```bash
cd /Users/edwardburke/IdeaProjects/nexonix && git push origin main
```

Expected: `89110f5..<new hash>  main -> main`.

Paste both outputs and I will bring the next related point.

---

*(Delegated action — this record is not a typed message: Dev clicked the app's Run button on the commit block in the reply above, and the app ran it and delivered the command with its output as a user-role record (`<bash-input>` and `<bash-stdout>`). The commit was made: 30544b3, “The older org.nexonix sources are deleted and circe-generic leaves the build” (17 files changed, 119 insertions(+), 386 deletions(-); `git-record-2026-12-07-0857` created; ten files deleted, the nine under `src/main/scala/org/nexonix` and `src/test/scala/org/nexonix/rules/rete/TestRete.scala`). The push had not been run. Dev explains the click in the next message. Source: 2026-12-07T14:41:25.863Z; source 4589052c line 1765; extract record 21. The full pasted text is retained in the extract.)*

---

**[Claude]** *2026-12-07T14:41:27.732Z; source 4589052c line 1771; extract record 22*

`30544b3` is committed: 17 files, the ten deletions among them, and the tree is clean.

The push is still to run:

```bash
cd /Users/edwardburke/IdeaProjects/nexonix && git push origin main
```

Expected: `89110f5..30544b3  main -> main`. Once it is through I will bring the next related point.

---

*(Context, not dialogue — Dev typed the first paragraph and pasted the two outputs under it; they are set here in text blocks, where the original carries them in paste wrappers. The first paste is the commit output already delivered in the record above; the second is the push, 89110f5..30544b3.)*

**[Dev]** *2026-12-07T14:50:14.925Z; source 4589052c line 1776; extract record 23*

I unintentionally clicked the "Run" instead of "Copy" button for the commit command, so I copied the output you provided in your response into this prompt. Then I copied the push command and executed it in my zsh window, and copy/pasted that output after the commit output.

```text
[main 30544b3] The older org.nexonix sources are deleted and circe-generic leaves the build
 17 files changed, 119 insertions(+), 386 deletions(-)
 create mode 100644 draco-git-record/git-record-2026-12-07-0857
 delete mode 100644 src/main/scala/org/nexonix/actors/ActorMain.scala
 delete mode 100644 src/main/scala/org/nexonix/archon/package.scala
 delete mode 100644 src/main/scala/org/nexonix/format/Value.scala
 delete mode 100644 src/main/scala/org/nexonix/format/json/JsonMain.scala
 delete mode 100644 src/main/scala/org/nexonix/format/json/TypeDefinitionTests.scala
 delete mode 100644 src/main/scala/org/nexonix/rules/rete/RETEExample.scala
 delete mode 100644 src/main/scala/org/nexonix/rules/rete/Rete.scala
 delete mode 100644 src/main/scala/org/nexonix/rules/rete/ReteMain.scala
 delete mode 100644 src/main/scala/org/nexonix/rules/rete/package.scala
 delete mode 100644 src/test/scala/org/nexonix/rules/rete/TestRete.scala
30544b3 (HEAD -> main) The older org.nexonix sources are deleted and circe-generic leaves the build
```

```text
edwardburke@Mac nexonix % cd /Users/edwardburke/IdeaProjects/nexonix && git push origin main
Enumerating objects: 36, done.
Counting objects: 100% (36/36), done.
Delta compression using up to 16 threads
Compressing objects: 100% (16/16), done.
Writing objects: 100% (19/19), 7.87 KiB | 2.62 MiB/s, done.
Total 19 (delta 10), reused 0 (delta 0), pack-reused 0 (from 0)
remote: Resolving deltas: 100% (10/10), completed with 10 local objects.
To https://github.com/ejb816/nexonix.git
   89110f5..30544b3  main -> main
edwardburke@Mac nexonix %
```

---

**[Claude]** *2026-12-07T14:50:48.194Z; source 4589052c line 1810; extract record 24*

`30544b3` is committed and pushed (`89110f5..30544b3`), and the tree is clean. Running the commit block from the app instead of your shell made no difference to the result. Its hash will be folded into the shared documents with the next record.

**Next point: have the release workflow attach the thin jar, beside the assembled one.**

What I measured in `.github/workflows/release.yml`:

- **What it builds:** on a `v*` tag it runs `sbt test`, then `sbt assembly`, and attaches `target/scala-2.13/draco-*.jar` to the GitHub release.
- **What that pattern matches:** only the assembled jar, `draco-<version>.jar`, which bundles every third-party library. The thin jar is named `draco_2.13-<version>.jar` and is neither built nor matched.
- **The consequence:** a release cut today would publish the one artifact you decided the service should not take, and not the one it should.

What I would build:

- Add an `sbt package` step after the assembly step.
- Attach both jars: the thin one as the binary dependency, the assembled one for the command-line tools (`bin/draco-gen` runs from it).
- Add a step that fails the release if the thin jar holds anything outside `draco/` and `META-INF/`, the same check you have been running by hand.
- Say in the Scala guide §5 which of the two release files a consuming build takes.

What this does not do: it does not change the version, tag anything or cut a release. The workflow only runs when a tag is pushed, so nothing happens until you say the release is ready.

One limit to state now: I cannot run the workflow here, so it would be checked by reading it, and first proved at the release itself. No `sbt test` gate is needed for a workflow-only change.

I put this ahead of `logback-classic`'s scope, the last library on the trimming list. That one matters only if the service resolves DRACO through published metadata, whereas this one decides whether the release carries the right file at all.

---

## Status

THE OLDER `org.nexonix` SOURCES ARE DELETED, accepted by Dev with “Accepted, build it”, no owning issue. Nine files, 354 lines, under `src/main/scala/org/nexonix` (a hand-written rete engine and its example, an early `format.Value`, two empty package objects, four empty stubs), referred to by nothing under `draco`, `src/mods` or the definitions and filtered out of the packaged jar since 5502424; `circe-generic` had exactly one importer, the empty `JsonMain` among them. A CORRECTION made in the recommendation and the record: chapter 151 and the record of 5502424 had said the tests under `src/test/scala/org/nexonix` share the package name only, and one, `TestRete`, names the old engine's `Fact` type, its test body commented out, asserting nothing. BUILT: the nine sources and `TestRete.scala` deleted; `build.sbt` loses `circe-generic` and the `org` clause of the `packageBin` filter; the Scala guide and README updated. Direct run with the 31 old class files, `TestRete`'s class and the `circe-generic` jar off the classpath: 1361 tests / 99 suites including discovery, every headline unchanged. Dev's gate on December 7: 1361 tests, every headline unchanged; `sbt package`: 836 and 0. THE BASELINE IS 1361 tests / 98 suites, stated in DRACO.md §1. THE COMMIT WAS RUN FROM THE APP: Dev clicked Run instead of Copy on the commit block, which made 30544b3 (17 files, ten deleted) and delivered its output as a record; Dev then explained it and pasted the push (89110f5..30544b3). Record `git-record-2026-12-07-0857`. The chapter closes on the next recommendation, unanswered: have the release workflow attach the thin jar beside the assembled one. Open, none accepted: `logback-classic`'s scope; the version and jar name; the release itself. #11 paused; PON suspended; activation and .dcon deferred.
