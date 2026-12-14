# Chapter 161 - The First Beta Is Released

**Session date:** December 13, 2026
**Topic:** The journal update for chapters 159–160 is delivered and committed (2e9cd3a). Dev accepts the release commit: the build version, the dated changelog block and the notes' coverage line (8684d3e), gated, committed, pushed and tagged `v0.1.0-beta.1` by Dev. The release workflow succeeds on every step and the release is published. `main` moves to `0.1.0-beta.2-SNAPSHOT` (b20a359). Dev accepts a journal update ahead of dreams.

**Provenance:** Original Claude Code session `4589052c-8807-4bd1-b4e9-7cce48fb784c`, extract records 1–18; see the [bounded extract](sources/claude-2026-12-13-session-continued.jsonl) and [retrieval audit](sources/claude-2026-12-13-session-continued-audit.md). Assertive prompts and completed replies are verbatim apart from surrounding whitespace, the paste wrapper tags, repository-local link destinations and, where a reply carries its own second-level headings, one level of heading depth. Responsive command results are summarized as delegated-action notes; originals remain in the extract. Tools, reasoning, intermediate progress and compaction summaries are excluded. Session dates use America/New_York; timestamps are UTC; a source line is cited with the first eight characters of its session. Historical command blocks are dialogue, not instructions to execute now. The closing Status is a sourced maintenance summary, not dialogue.

---

*(Context, not dialogue — this message is the open turn that closes chapter 160, record 19 of the [previous extract](sources/claude-2026-12-10-to-13-session-continued.jsonl), repeated here as record 1 so that the exchange it opens is complete; its uuid and text hash equal the ones recorded there. It is the first button of the next-step box at source line 4201, “Bring the journal current as its own commit before the version change and tag?”.)*

**[Dev]** *2026-12-13T21:27:52.525Z; source 4589052c line 4222; extract record 1*

Accepted, build it

---

**[Claude]** *2026-12-13T21:30:27.214Z; source 4589052c line 4372; extract record 2*

The journal is current through chapter 160, written from the session's original record. Nothing is committed yet.

**What was written**

- **[Chapter 159](draco-dev-chapter-159.md)** (records 1–12, December 10): the journal commit `ee6c7f7`, your correction on dreams and AI-assisted users, your question of dreams or the beta first, "Accepted, beta first", and the drake-first guides.
- **[Chapter 160](draco-dev-chapter-160.md)** (records 13–19, December 13): the guide commit `5060e5b`, the release step measured, the release notes `c3e8e6a`, and your acceptance of this update as the open turn.
- **Extract and [audit](sources/claude-2026-12-10-to-13-session-continued-audit.md):** 19 records (10 yours, 9 final replies), 9 completed exchanges and one open turn. All 19 were re-read from their source lines and matched on uuid, timestamp and text hash.
- **Your three typed messages** of December 10 are reproduced exactly as typed, doubled spaces included.
- **Compaction:** two boundaries in the range, with originals on both sides of each; no summary is quoted.
- **CUI:** nothing in the range describes the message domains. The extract names the subject three times, each a statement that nothing is described; I searched and read it after writing.
- **Also updated:** the introduction's count, checkpoint and index, the sync markers in `DRACO.md` and `README.md` (chapter 160), the changelog, the handoff and the record, which fold `c3e8e6a`. The link check passes.

No sbt gate is needed: documentation only, baseline still 1371 / 99.

**Commit**

```bash
cd /Users/edwardburke/IdeaProjects/nexonix && paths=(draco-dev-journal/draco-dev-chapter-159.md draco-dev-journal/draco-dev-chapter-160.md draco-dev-journal/draco-dev-chapter-00-intro.md draco-dev-journal/sources/claude-2026-12-10-to-13-session-continued.jsonl draco-dev-journal/sources/claude-2026-12-10-to-13-session-continued-audit.md DRACO.md README.md DEVELOPMENT_HANDOFF.md CHANGELOG.md draco-git-record/git-record-2026-12-13-1629) && git add -- "${paths[@]}" && git commit -F draco-git-record/git-record-2026-12-13-1629 -- "${paths[@]}" && git status --short && git log --oneline -1
```

**Push**

```bash
cd /Users/edwardburke/IdeaProjects/nexonix && git push origin main
```

Please paste the output of both. After that, the next point is the release commit itself: the version line, the changelog block, the two version sentences and the notes' coverage line.

---

*(Delegated action — Dev committed 2e9cd3a, “Journal chapters 159–160: one service for a person and a model, beta first, and the release notes” (10 files changed, 547 insertions(+), 9 deletions(-); the two chapters, their extract and audit and `git-record-2026-12-13-1629` created). Pushed to origin/main: c3e8e6a..2e9cd3a. The next-step box before the paste (source line 4368) asked “Run the commit and push blocks for the journal update?” with the buttons “Will run them” and “Correct a chapter”; Dev pasted the results. Source: 2026-12-13T21:34:21.173Z; source 4589052c line 4384; extract record 3. The full pasted text is retained in the extract.)*

---

**[Claude]** *2026-12-13T21:34:34.282Z; source 4589052c line 4393; extract record 4*

`2e9cd3a` is in and pushed (`c3e8e6a..2e9cd3a`). The journal is current through chapter 160. I will fold the hash into the documents with the next record.

**Next point: the release commit.**

**Recommendation: one commit that makes the tree the release, with the tag left to you.** It would change exactly this:

- **`build.sbt` line 2:** `0.1.0-beta.1-SNAPSHOT` becomes `0.1.0-beta.1`.
- **`CHANGELOG.md`:** `[Unreleased]` becomes `[0.1.0-beta.1] - <date>`, and a new empty `[Unreleased]` opens above it.
- **The version sentences** in `README.md` and the Scala guide, which name the snapshot jar.
- **The release notes' coverage line:** chapters 74–160 and the commit count, which will be 201 with this commit.
- **The usual record, `DRACO.md` paragraph and handoff.**

Nothing else: no source, definition, test or workflow change.

**Verification before you tag**

- I run every discovered suite directly first, as usual. That run does not read `build.sbt`.
- Your gate is the full `sbt test`, then `sbt package`. The jar should be `draco_2.13-0.1.0-beta.1.jar`, with entries under `draco/` and `META-INF/` only.
- Then the commit and push, then a tag block I hand over for `v0.1.0-beta.1`. Pushing the tag is what cuts the release, so that step is yours alone.

**Three things to know before accepting**

- **The date:** the changelog block is dated the day of the commit. If you tag on a later day, the block and the release date differ by that much. I would use today, December 13, unless you say otherwise.
- **After the tag, `main` stays at `0.1.0-beta.1`** until a further commit moves it to the next snapshot. A clone of `main` after the release would build a jar with the release's name from later commits. I would bring that as the point straight after the release.
- **First real run of the workflow:** its thin-jar check and the notes-file check have only been exercised locally. If the workflow fails at the tag, no release is published, and the fix is a new commit and a moved or new tag, which is your call.

Should I prepare the release commit for 0.1.0-beta.1 in the working tree, dated December 13, for you to gate, commit and tag?

---

*(Context, not dialogue — before this message the app's next-step box asked “Prepare the release commit for 0.1.0-beta.1, leaving the tag to you?” with the buttons “Accepted, build it”, “Correct it”, a tool call at source line 4389, outside the reply text and not an extract record. The message below is the first button.)*

**[Dev]** *2026-12-13T21:43:01.384Z; source 4589052c line 4398; extract record 5*

Accepted, build it

---

**[Claude]** *2026-12-13T21:46:17.829Z; source 4589052c line 4471; extract record 6*

The release commit for `0.1.0-beta.1` is prepared in the working tree. Nothing is committed or tagged, and sbt has not yet read the new version.

**What changed**

- **`build.sbt`:** the version is `0.1.0-beta.1`.
- **`CHANGELOG.md`:** the old `[Unreleased]` block is now `[0.1.0-beta.1] - 2026-12-13`, under a new empty `[Unreleased]`.
- **`README.md` and the Scala guide:** the sentences that named the snapshot now name the release; the guide says to check out the tag to build the release's dependency.
- **Release notes:** the coverage line reads chapters 74–160 and 201 commits since alpha.6.
- **Record, `DRACO.md`, handoff:** written, folding `2e9cd3a`.

**Verification so far:** I ran every discovered suite directly: 1371 tests, 100 suites including discovery, none failed, and the 31 headline lines are identical to the December 10 run. That run does not read `build.sbt`, so the version and the jar name are only proved by your gate.

**1. Gate**

```bash
cd /Users/edwardburke/IdeaProjects/nexonix && sbt test 2>&1 | tee /tmp/sbt-test.log | grep -E "GEN MAP|surface losses|parse scope|host text|type leaves|PON CORPUS|CANONICAL|scenario in|forest runs|GenDrake runs|DomainAspect over|DracoAspect over|RuleAspect over|ActorAspect over|Uses over|CodecAspect over|Definition over|TypeForm over|Expression over|Element over|Formal over|Slot over|Refusal over|CO-DECLARATION|error|Failed|FAILED|^\[info\] Tests:"
```

Expected: `Tests: succeeded 1371, failed 0`.

**2. Package and check the jar**

```bash
cd /Users/edwardburke/IdeaProjects/nexonix && sbt package 2>&1 | tail -3 && J=target/scala-2.13/draco_2.13-0.1.0-beta.1.jar && ls -l $J && unzip -l $J | awk 'NR>3 {print $4}' | grep -c '^draco/' && unzip -l $J | awk 'NR>3 && $4!="" {print $4}' | grep -v '^draco/' | grep -vc '^META-INF/' ; unzip -p $J META-INF/MANIFEST.MF | grep Draco-Commit
```

Expected: the jar exists under that name, 840 entries under `draco/`, 0 outside `draco/` and `META-INF/`, and a `Draco-Commit` line ending in `-dirty` (the tree is uncommitted).

Please paste the output of both. If they match, I hand over the commit and push blocks, then the tag block.

**Two things to keep in mind**

- **The tag cuts the release, and it is yours.** Pushing `v0.1.0-beta.1` starts the workflow, which is the first real run of its thin-jar check. If it fails, nothing is published.
- **After the tag, `main` stays at `0.1.0-beta.1`** until a commit moves it to the next snapshot. I will bring that as the next point.

---

*(Delegated action — Dev ran the full sbt gate on December 13 with `build.sbt` at `0.1.0-beta.1`: 1371 tests succeeded, 0 failed, 0 canceled, 0 ignored, 0 pending. Headlines in the paste: parse scope 138 draco + 73 mods, 0 held back; surface losses 0 fields across 211 types; GenDrake 136 of 136; example gate 48 match, 0 differ; host text 21 leaves of 3754 in 11 definitions, 0 outside the named seams; scenario 23 clean; the PON pair 42 and 7; the rete finding categorical. Then `sbt package`: `target/scala-2.13/draco_2.13-0.1.0-beta.1.jar` (1,658,554 bytes), 840 entries under `draco/`, 0 outside `draco/` and `META-INF/`, manifest `Draco-Commit: 2e9cd3a19cbfc5a9bfc41c991a2d3b61e6fccde6-dirty`. The next-step box before the paste (source line 4467) asked “Run the gate and package blocks and paste the output?” with the buttons “Will run them” and “Correct it first”. Source: 2026-12-13T21:50:14.717Z; source 4589052c line 4476; extract record 7. The full pasted text is retained in the extract.)*

---

**[Claude]** *2026-12-13T21:50:46.329Z; source 4589052c line 4525; extract record 8*

Your gate matches the direct run, and the jar is as expected. I recorded the result in the record, `DRACO.md` and the handoff.

**What your output shows**

- **Gate:** 1371 tests succeeded, none failed, canceled, ignored or pending. Every headline is identical to the direct run.
- **Jar:** `draco_2.13-0.1.0-beta.1.jar`, 840 entries under `draco/`, 0 outside `draco/` and `META-INF/`.
- **Manifest:** `Draco-Commit: 2e9cd3a…-dirty`, as expected with the change uncommitted.

**1. Commit**

```bash
cd /Users/edwardburke/IdeaProjects/nexonix && git add draco-git-record/git-record-2026-12-13-1643 && git commit -F draco-git-record/git-record-2026-12-13-1643 -- build.sbt CHANGELOG.md README.md GETTING_STARTED_TARGET_SCALA.md DRACO.md DEVELOPMENT_HANDOFF.md draco-git-record/release-notes-v0.1.0-beta.1.md draco-git-record/git-record-2026-12-13-1643 && git status --short && git log --oneline -1
```

**2. Push**

```bash
cd /Users/edwardburke/IdeaProjects/nexonix && git push origin main
```

**3. Tag — this cuts the release, so run it only when you mean to**

The block refuses to tag unless the tree is clean and `main` equals what was pushed.

```bash
cd /Users/edwardburke/IdeaProjects/nexonix && git fetch origin && test -z "$(git status --porcelain)" && test "$(git rev-parse HEAD)" = "$(git rev-parse origin/main)" && git tag v0.1.0-beta.1 && git push origin v0.1.0-beta.1
```

**After the tag**

- The workflow runs on GitHub: tag against `build.sbt`, the notes file, `sbt test`, `sbt assembly`, `sbt package`, the thin-jar check, then the release with `draco-0.1.0-beta.1.jar` attached, marked a pre-release.
- This is the first real run of the thin-jar check. If the workflow fails, nothing is published; paste the failing step and I will read it.
- To see the result:

```bash
cd /Users/edwardburke/IdeaProjects/nexonix && gh run list --workflow release.yml --limit 1 && gh release view v0.1.0-beta.1
```

Please paste the output of whichever blocks you run. If you commit and push but hold the tag, that is fine; the tree is a complete release commit either way.

---

*(Delegated action — Dev committed 8684d3e, “Release 0.1.0-beta.1: the build version, the dated changelog block and the notes' coverage” (8 files changed, 105 insertions(+), 9 deletions(-); `git-record-2026-12-13-1643` created). Pushed to origin/main: 2e9cd3a..8684d3e. Dev then ran the tag block: `v0.1.0-beta.1` created and pushed as a new tag. The same paste carries `gh run list` — the Release workflow, run 49168882883, in progress 24 seconds after the push — and `gh release view`, answering “release not found”. The next-step box before the paste (source line 4496) asked “Commit and push, then tag v0.1.0-beta.1 when you are ready?” with the buttons “Will run them” and “Commit only, no tag”. Source: 2026-12-13T21:54:22.395Z; source 4589052c line 4530; extract record 9. The full pasted text is retained in the extract.)*

---

**[Claude]** *2026-12-13T21:54:34.958Z; source 4589052c line 4563; extract record 10*

`8684d3e` is committed and pushed (`2e9cd3a..8684d3e`), and the tag `v0.1.0-beta.1` is on GitHub. The release itself is not published yet: the workflow is still running.

**Where the workflow stands** (run 49168882883, read just now)

- Passed: checkout, "Tag must match the build version", "Release notes must exist", JDK 17 and sbt setup.
- Running: the test suite.
- Still to come: the assembled jar, the thin jar, the thin-jar contents check (its first real run), then the release.

"release not found" in your paste is expected at this stage; the release is created by the last step.

I am watching the run in the background and will report its result and the published release when it finishes. Nothing further is being changed in the tree meanwhile.

---

*(Context, not dialogue — the reply above made no next-step call, so the box of source line 4496 was the last one shown, and neither of its buttons reads as this message does.)*

**[Dev]** *2026-12-13T21:55:55.004Z; source 4589052c line 4568; extract record 11*

Report the workflow result when it finishes

---

**[Claude]** *2026-12-13T21:56:00.872Z; source 4589052c line 4580; extract record 12*

The workflow is still running, so there is no result to report yet. I just read it: the first six steps passed and it is in the test suite, with the two jar builds, the thin-jar check and the release creation still pending.

The background watch is still attached to the run. When it finishes I will report the conclusion, each step's result, and the published release (pre-release flag and attached jar), or the failing step if it fails.

---

*(Context, not dialogue — not a reply to a message from Dev: after the reply above, the background command watching the workflow run finished, and the app delivered a task notification (source line 4585, a user-role record that is not Dev's and is excluded from the extract). The reply below answers that event and fulfils record 11.)*

**[Claude]** *2026-12-13T21:57:20.640Z; source 4589052c line 4604; extract record 13*

The workflow succeeded and release `v0.1.0-beta.1` is published.

**Workflow run 49168882883: success on every step**

- Tag matches the build version: passed.
- Release notes exist: passed.
- Tests: passed.
- Assembled jar and thin jar: built.
- "Thin JAR must carry draco only": passed, on its first real run.
- GitHub release: created.

**The release**

- **Page:** [ejb816/nexonix v0.1.0-beta.1](https://github.com/ejb816/nexonix/releases/tag/v0.1.0-beta.1)
- **Published:** 2026-12-13T21:56:32Z, marked a pre-release, not a draft.
- **Attached:** `draco-0.1.0-beta.1.jar` (about 45.7 MB), the assembled jar alone. The thin jar is not attached, as you decided on December 7.

I have not opened the release page to read the rendered body, so whether the notes display as intended is unchecked.

**Next point: the version on `main`.**

`main` still reads `0.1.0-beta.1`, so a clone of `main` at any later commit would build a jar with the release's name. Its manifest would still name its true commit, but the file name would mislead.

**Recommendation:** one small commit setting `build.sbt` to `0.1.0-beta.2-SNAPSHOT`, with the README and Scala guide sentences saying that the tag builds the release and `main` builds the snapshot. The same commit would fold `8684d3e`, the tag and the workflow result into `DRACO.md`, the handoff and the changelog. It needs your gate and a package run, as the December 8 version change did.

The number is my assumption: it presumes the next release is a second beta. If you expect something else next, say which and I will use that.

---

*(Context, not dialogue — before this message the app's next-step box asked “Move main to 0.1.0-beta.2-SNAPSHOT as the next commit?” with the buttons “Accepted, build it”, “Correct it”, a tool call at source line 4600, outside the reply text and not an extract record. The message below is the first button.)*

**[Dev]** *2026-12-13T21:58:10.569Z; source 4589052c line 4609; extract record 14*

Accepted, build it

---

**[Claude]** *2026-12-13T22:01:11.649Z; source 4589052c line 4662; extract record 15*

The next snapshot version is set in the working tree. Nothing is committed, and sbt has not read the new version yet.

**What changed**

- **`build.sbt`:** the version is `0.1.0-beta.2-SNAPSHOT`.
- **`README.md`:** names `v0.1.0-beta.1` as the current release and the snapshot as what `main` builds.
- **Scala guide §5:** the tag builds the release's dependency; a clone of `main` yields `draco_2.13-0.1.0-beta.2-SNAPSHOT.jar`.
- **Record, changelog, `DRACO.md`, handoff:** written. They also record the release itself: `8684d3e`, the tag, the workflow run succeeding on every step, and the published pre-release.

**Verification so far:** I ran every discovered suite directly: 1371 tests, 100 suites including discovery, none failed, headlines identical to the run before the release. That run does not read `build.sbt`, so the version and jar name are only proved by your gate.

**1. Gate**

```bash
cd /Users/edwardburke/IdeaProjects/nexonix && sbt test 2>&1 | tee /tmp/sbt-test.log | grep -E "GEN MAP|surface losses|parse scope|host text|type leaves|PON CORPUS|CANONICAL|scenario in|forest runs|GenDrake runs|DomainAspect over|DracoAspect over|RuleAspect over|ActorAspect over|Uses over|CodecAspect over|Definition over|TypeForm over|Expression over|Element over|Formal over|Slot over|Refusal over|CO-DECLARATION|error|Failed|FAILED|^\[info\] Tests:"
```

Expected: `Tests: succeeded 1371, failed 0`.

**2. Package and check the jar**

```bash
cd /Users/edwardburke/IdeaProjects/nexonix && sbt package 2>&1 | tail -3 && J=target/scala-2.13/draco_2.13-0.1.0-beta.2-SNAPSHOT.jar && ls -l $J && unzip -l $J | awk 'NR>3 {print $4}' | grep -c '^draco/' && unzip -l $J | awk 'NR>3 && $4!="" {print $4}' | grep -v '^draco/' | grep -vc '^META-INF/' ; unzip -p $J META-INF/MANIFEST.MF | grep Draco-Commit
```

Expected: the jar exists under that name, 840 entries under `draco/`, 0 outside `draco/` and `META-INF/`, and `Draco-Commit: 8684d3e…-dirty`.

**3. Commit**

```bash
cd /Users/edwardburke/IdeaProjects/nexonix && git add draco-git-record/git-record-2026-12-13-1658 && git commit -F draco-git-record/git-record-2026-12-13-1658 -- build.sbt CHANGELOG.md README.md GETTING_STARTED_TARGET_SCALA.md DRACO.md DEVELOPMENT_HANDOFF.md draco-git-record/git-record-2026-12-13-1658 && git status --short && git log --oneline -1
```

**4. Push**

```bash
cd /Users/edwardburke/IdeaProjects/nexonix && git push origin main
```

Run the commit and push only if the first two match. Please paste the output.

**Still open from the release:** I read the release through `gh` only. Whether the notes render as intended on the release page is unchecked; a glance at the page would settle it.

**After this commit:** with the beta supplied, completing dreams is the next subject by your order of December 10. I will bring it as one design point, and the journal is three commits behind (the journal commit, the release, this one), which I will offer alongside.

---

*(Delegated action — Dev ran the full sbt gate with `build.sbt` at `0.1.0-beta.2-SNAPSHOT`, on the evening of December 13 in America/New_York (December 14 in UTC): 1371 tests succeeded, 0 failed, 0 canceled, 0 ignored, 0 pending; the lines from the first headline through the `Tests:` line are identical to those of record 7. Then `sbt package`: `target/scala-2.13/draco_2.13-0.1.0-beta.2-SNAPSHOT.jar` (1,658,566 bytes), 840 entries under `draco/`, 0 outside `draco/` and `META-INF/`, manifest `Draco-Commit: 8684d3e186230912876f02af22b68c71daab34b1-dirty`. In the same paste Dev committed b20a359, “After the release: the build version on main is 0.1.0-beta.2-SNAPSHOT” (7 files changed, 79 insertions(+), 7 deletions(-); `git-record-2026-12-13-1658` created), and pushed to origin/main: 8684d3e..b20a359. The next-step box before the paste (source line 4657) asked “Run the gate and package blocks and paste the output?” with the buttons “Will run them” and “Correct it first”. Source: 2026-12-14T02:24:10.008Z; source 4589052c line 4667; extract record 16. The full pasted text is retained in the extract.)*

---

**[Claude]** *2026-12-14T02:24:22.111Z; source 4589052c line 4683; extract record 17*

`b20a359` is in and pushed (`8684d3e..b20a359`), and your output matches on every point.

**What your output shows**

- **Gate:** 1371 tests succeeded, none failed, canceled, ignored or pending; every headline identical to the direct run.
- **Jar:** `draco_2.13-0.1.0-beta.2-SNAPSHOT.jar`, 840 entries under `draco/`, 0 outside `draco/` and `META-INF/`.
- **Manifest:** `Draco-Commit: 8684d3e…-dirty`, as expected before the commit.

One gap on my side: the commit went in before I added your gate result to its record, so the record states only the direct run. I will carry the gate result in the next record, where the hash is folded anyway.

**Where things stand**

- `v0.1.0-beta.1` is released, and a clone at the tag builds the release's thin jar.
- `main` is at `0.1.0-beta.2-SNAPSHOT`.
- The baseline is 1371 tests / 99 suites.

**Next point: the journal, then dreams.**

- **The gap:** the journal is current through chapter 160 and is three commits behind: the journal commit `2e9cd3a`, the release `8684d3e` with its tag and workflow run, and `b20a359`.
- **Recommendation:** write one chapter now covering that stretch, so the release is in the journal from its original record before the subject changes. It is documentation only and needs no gate.
- **After it:** completing dreams, by your order of December 10. I would open it with a measurement of what the Editor's rules can say today besides Problems, and bring one design point from that; nothing under it is accepted yet.

Should I write the journal chapter covering the release (commits 2e9cd3a, 8684d3e and b20a359) now, as a documentation commit, before bringing the first dreams point?

---

*(Context, not dialogue — before this message the app's next-step box asked “Bring the journal current through the release before starting on dreams?” with the buttons “Accepted, build it”, “Dreams first”, a tool call at source line 4679, outside the reply text and not an extract record. The message below is the first button. It is the open turn of this extract: its reply, the journal update that wrote this chapter, lies outside the frozen prefix.)*

**[Dev]** *2026-12-14T02:25:13.930Z; source 4589052c line 4688; extract record 18*

Accepted, build it

---

## Status

ONE JOURNAL COMMIT, THE RELEASE, AND ONE COMMIT AFTER IT. (1) THE JOURNAL UPDATE for chapters 159–160 was delivered and committed and pushed by Dev as 2e9cd3a (record `git-record-2026-12-13-1629`). (2) THE RELEASE COMMIT, accepted with “Accepted, build it”: `build.sbt` reads `0.1.0-beta.1`; the changelog block that was `[Unreleased]` is `[0.1.0-beta.1] - 2026-12-13` under a new empty `[Unreleased]`; README and the Scala guide name the release version; the notes' coverage line reads chapters 74–160 and 201 commits since alpha.6. No source, definition, test or workflow change. Direct run 1371 tests / 100 suites including discovery, green on its first run, the 31 headline lines identical to the run of December 10. Dev's gate: 1371 tests green, every headline identical; `sbt package`: `draco_2.13-0.1.0-beta.1.jar`, 840 entries under `draco/`, none outside `draco/` and `META-INF/`. Committed and pushed by Dev as 8684d3e (record `git-record-2026-12-13-1643`). (3) THE TAG, Dev's alone: `v0.1.0-beta.1` on 8684d3e, pushed by Dev. The release workflow (run 49168882883) succeeded on every step — the tag against `build.sbt`, the notes file, the tests, the assembled jar, the thin jar, “Thin JAR must carry draco only” on its first real run, the release. Release v0.1.0-beta.1 was published at 2026-12-13T21:56:32Z: a pre-release, not a draft, with the assembled `draco-0.1.0-beta.1.jar` (45,728,506 bytes) as its one attachment; the thin jar is not attached, by Dev's decision of December 7. Read with `gh`; the rendered release page was not opened. Dev asked for the result while the run was in its tests; the first reply said it was still running, and the result was reported when the background watch finished. (4) AFTER THE RELEASE, accepted with “Accepted, build it”: `main` moves to `0.1.0-beta.2-SNAPSHOT`, so a later clone of `main` does not package a jar with the release's name; the number is the agent's assumption of a second beta, stated at the recommendation. Direct run 1371 green; Dev's gate 1371 green, `draco_2.13-0.1.0-beta.2-SNAPSHOT.jar` with 840 entries; committed and pushed by Dev as b20a359 (record `git-record-2026-12-13-1658`, which went in before the gate result was added to it; the next record carries it). The baseline stays 1371 tests / 99 suites. THE CHAPTER CLOSES ON AN OPEN TURN: Dev's “Accepted, build it” to bringing the journal current before dreams, whose reply wrote this chapter. With the beta supplied, completing dreams — guidance beyond Problems, Dev's order of December 10 — is the next subject; nothing under it is accepted. Open besides, none accepted: the six other `scala.` spellings and a test of the rule; `ActivationMode.CONTINUOUS`; the Editor calling ProblemsOf; `logback-classic`'s scope. #11 paused; PON suspended; activation and .dcon deferred; nothing here describes the service's message domains.
