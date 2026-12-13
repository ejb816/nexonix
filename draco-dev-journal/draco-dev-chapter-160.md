# Chapter 160 - The Release Notes for the First Beta

**Session date:** December 13, 2026
**Topic:** The guide increment is committed (5060e5b). The first release step is measured — 198 commits since alpha.6, no notes file, the version still a snapshot — and Dev accepts writing the release notes for 0.1.0-beta.1 as their own commit (c3e8e6a). Dev accepts a journal update ahead of the version change and the tag.

**Provenance:** Original Claude Code session `4589052c-8807-4bd1-b4e9-7cce48fb784c`, extract records 13–19; see the [bounded extract](sources/claude-2026-12-10-to-13-session-continued.jsonl) and [retrieval audit](sources/claude-2026-12-10-to-13-session-continued-audit.md). Assertive prompts and completed replies are verbatim apart from surrounding whitespace, the paste wrapper tags, repository-local link destinations and, where a reply carries its own second-level headings, one level of heading depth. Responsive command results are summarized as delegated-action notes; originals remain in the extract. Tools, reasoning, intermediate progress and compaction summaries are excluded. Session dates use America/New_York; timestamps are UTC; a source line is cited with the first eight characters of its session. Historical command blocks are dialogue, not instructions to execute now. The closing Status is a sourced maintenance summary, not dialogue.

---

*(Delegated action — Dev committed 5060e5b, “The three target guides author in drake, and the Scala guide says what the beta offers ahead of dreams” (7 files changed, 178 insertions(+), 45 deletions(-); `git-record-2026-12-10-1858` created). Pushed to origin/main: ee6c7f7..5060e5b. The next-step box before the paste (source line 3977) asked “Run the commit and push blocks and paste the output?” with the buttons “Will run them” and “Correct it first”. The reply that handed over the blocks is dated December 10; the paste arrived on December 13. Source: 2026-12-13T21:20:47.151Z; source 4589052c line 4006; extract record 13. The full pasted text is retained in the extract.)*

---

**[Claude]** *2026-12-13T21:21:20.364Z; source 4589052c line 4058; extract record 14*

`5060e5b` is in and pushed (`ee6c7f7..5060e5b`). I will fold the hash into the documents with the next record.

**Next point: the first release step.** I measured what stands between this tree and the tag:

- **Size of the release:** 198 commits since `v2.0.0-alpha.6`, and an `[Unreleased]` changelog block of about 1,200 lines (198 entries under four headings).
- **Notes file:** `draco-git-record/release-notes-v0.1.0-beta.1.md` does not exist, and the workflow refuses a tag without it. The alpha.6 notes are 96 lines: a lead paragraph, the chapter and commit coverage, then highlights by theme.
- **Version:** `build.sbt` reads `0.1.0-beta.1-SNAPSHOT`; the workflow refuses a tag that does not equal that line.

**Recommendation: write the release notes now, as their own documentation commit, and leave the version and the tag for a second step.**

- **Why separately:** the notes are the one part of the release that is authored, not mechanical, and they become the public release body. Committed first, you can read and correct them on the tree before anything is tagged. The workflow only needs the file to exist at the tag.
- **What they would say:** in the alpha.6 form, under about 120 lines, with these themes:
  - what the beta is for: Draco as a thin-jar dependency built in a clone;
  - the drake surface rendered and refused entirely by definitions;
  - ontology-scoped names, two-stage loading and the resolution record;
  - the domain ontology and its six-rule judgment, `ProblemsOf`;
  - what is not in the beta: dreams incomplete, the Scala generator still largely hand-written, a single target.
- **What they would not say:** anything about the service or its message domains.
- **One thing to state plainly in them:** `0.1.0-beta.1` sorts below `2.0.0-alpha.6`, which you accepted on December 8; a reader of the release list should be told why.

**The second step, not part of this recommendation:** one commit that removes `-SNAPSHOT`, turns `[Unreleased]` into the dated `[0.1.0-beta.1]` block and updates the two sentences that name the version; then your gate, the tag and the tag push. The tag push is the first time the workflow's thin-jar check runs for real.

**Scope of this step:** documentation only, one new file plus the usual record, changelog line and handoff. No sbt gate.

**Journal:** it is current through chapter 158, and this session has been compacted since. I would bring it current as part of the second step, before the tagged commit, so the release tree carries its own history.

---

*(Context, not dialogue — before this message the app's next-step box asked “Write the release notes for 0.1.0-beta.1 as their own commit, ahead of the version change and tag?” with the buttons “Accepted, build it”, “Correct it”, a tool call at source line 4047, outside the reply text and not an extract record. The message below is the first button.)*

**[Dev]** *2026-12-13T21:24:26.815Z; source 4589052c line 4063; extract record 15*

Accepted, build it

---

**[Claude]** *2026-12-13T21:25:50.070Z; source 4589052c line 4130; extract record 16*

The release notes for `0.1.0-beta.1` are written: [release-notes-v0.1.0-beta.1.md](../draco-git-record/release-notes-v0.1.0-beta.1.md), 104 lines in the alpha.6 form. Nothing is committed, no release is cut, and `build.sbt` still reads `0.1.0-beta.1-SNAPSHOT`.

**What the notes say**

- **Lead and coverage:** the first beta, experimental; journal chapters 74–158 and about two hundred commits since alpha.6 (198 today).
- **Five highlights:**
  - drake is the authoring path;
  - the drake surface is written and refused by definitions;
  - names are scoped by an ontology, with two-stage loading and the `uses` record;
  - the domain ontology and the one call that judges it, `ProblemsOf.problems`;
  - Draco as a thin-jar dependency built in a clone.
- **Known limitations:** experimental, Scala the only target, dreams not complete, the Scala generator mostly hand-written, no activation, no shell wrapper for `DrakeCLI`, JDK 17 required.
- **Nothing** about the consuming service or its messages.

**Please read two passages before committing**

- **The version paragraph.** My first draft gave a reason for the new version line that you never stated, and I removed it. It now says only that the alphas were numbered `2.0.0`, that this release starts a new line at `0.1.0` as an experimental beta pre-release, and that readers should take the newest release by date. If you want a reason given, it should be in your words.
- **The dreams limitation.** It states your design from December 10 in public: one increment at a time, judged against a held ontology, the rules answering, for a person and an AI model alike. It also says that in this beta the service is staged definitions that nothing runs. Correct the wording if it says more or less than you want published.

**To be finalized at the tag, in the second step:** the chapter range and commit count in the coverage line, and the suite count if it moves.

**Commit**

```bash
cd /Users/edwardburke/IdeaProjects/nexonix && git add draco-git-record/git-record-2026-12-13-1624 draco-git-record/release-notes-v0.1.0-beta.1.md && git commit -F draco-git-record/git-record-2026-12-13-1624 -- CHANGELOG.md DEVELOPMENT_HANDOFF.md DRACO.md draco-git-record/git-record-2026-12-13-1624 draco-git-record/release-notes-v0.1.0-beta.1.md
```

**Push**

```bash
cd /Users/edwardburke/IdeaProjects/nexonix && git push origin main
```

Please paste the output of both. If you correct the notes instead, tell me what to change and I will hand over the block again.

---

*(Delegated action — Dev committed c3e8e6a, “The release notes for 0.1.0-beta.1 are written, ahead of the version change and the tag” (5 files changed, 179 insertions(+), 2 deletions(-); `git-record-2026-12-13-1624` and `release-notes-v0.1.0-beta.1.md` created). Pushed to origin/main: 5060e5b..c3e8e6a. The next-step box before the paste (source line 4122) asked “Read the notes, then run the commit and push blocks?” with the buttons “Will run them” and “Correct the notes”; Dev pasted the results and asked for no change to the notes. A compaction boundary falls directly after this paste (source line 4151); the reply below was written after it. Source: 2026-12-13T21:27:11.867Z; source 4589052c line 4135; extract record 17. The full pasted text is retained in the extract.)*

---

**[Claude]** *2026-12-13T21:27:25.061Z; source 4589052c line 4217; extract record 18*

`c3e8e6a` is in and pushed (`5060e5b..c3e8e6a`). I will fold the hash into the documents with the next record.

**Next point: the journal, before the release commit.**

- **Where it stands:** current through chapter 158. Uncovered is everything since your acceptance of that update on December 10: your correction on dreams and AI-assisted users, "Accepted, beta first", the guide increment (`5060e5b`) and the release notes (`c3e8e6a`). The session has been compacted twice in that stretch.
- **Recommendation:** bring the journal current now, as its own documentation commit, from the session's original record with the usual extract and audit.
- **Why now and separately:** the tagged commit then changes only what the release needs (the version line, the changelog block, two version sentences, the notes' coverage line), so the gate and the tag follow a small, mechanical change. The notes' coverage line can state the final chapter number once the chapters exist.
- **What the chapters must carry verbatim:** your two typed messages of December 10 on drake, dreams and the same service for a person and a model, which no summary holds.
- **Scope:** documentation only, no sbt gate, nothing on the tracker.

After that commit, the release commit is the next point, and the tag after your gate remains yours to cut.

Should I write the journal chapters covering December 10 to 13 now, as a documentation commit ahead of the release commit?

---

*(Context, not dialogue — before this message the app's next-step box asked “Bring the journal current as its own commit before the version change and tag?” with the buttons “Accepted, build it”, “Version commit first”, a tool call at source line 4201, outside the reply text and not an extract record. The message below is the first button. It is the open turn of this extract: its reply, the journal update that wrote this chapter, lies outside the frozen prefix.)*

**[Dev]** *2026-12-13T21:27:52.525Z; source 4589052c line 4222; extract record 19*

Accepted, build it

---

## Status

ONE COMMIT RECEIVED AND ONE DOCUMENTATION INCREMENT. (1) THE GUIDE INCREMENT of chapter 159 was committed and pushed by Dev on December 13 as 5060e5b (record `git-record-2026-12-10-1858`). (2) THE FIRST RELEASE STEP, measured read-only: 198 commits since v2.0.0-alpha.6; an `[Unreleased]` changelog block of about 1,200 lines; no `release-notes-v0.1.0-beta.1.md`, which the release workflow refuses a tag without; `build.sbt` at `0.1.0-beta.1-SNAPSHOT`, which the workflow refuses a tag against. Recommended and accepted with “Accepted, build it”: the notes as their own documentation commit, so they can be read and corrected on the tree before anything is tagged. BUILT: `draco-git-record/release-notes-v0.1.0-beta.1.md`, 104 lines in the form of the alpha.6 notes — five highlights (drake as the authoring path; the drake surface written and refused by definitions; ontology-scoped names, two-stage loading and the `uses` record; the domain ontology and `ProblemsOf`; Draco as a thin-jar dependency built in a clone), further changes, known limitations (experimental, one target, dreams not complete, the Scala generator mostly hand-written, no activation). The reply named two passages for Dev to read: the paragraph on the version number, from which a reason the first draft had invented was removed, and the dreams limitation, which states Dev's design of December 10 in public. Dev committed without asking for a change. Committed and pushed as c3e8e6a (record `git-record-2026-12-13-1624`). Documentation only, no sbt gate; the baseline stays 1371 tests / 99 suites; NO RELEASE IS CUT. THE CHAPTER CLOSES ON AN OPEN TURN: Dev's “Accepted, build it” to bringing the journal current ahead of the release commit, whose reply wrote chapters 159 and 160. The second release step, not accepted: `-SNAPSHOT` off `build.sbt`, `[Unreleased]` made the dated release block, the two sentences naming the version, the notes' coverage line finalized, Dev's gate, the tag and its push — the first real run of the workflow's thin-jar check. Open besides, none accepted: completing dreams, after the beta; the six other `scala.` spellings and a test of the rule; `ActivationMode.CONTINUOUS`; the Editor calling ProblemsOf; `logback-classic`'s scope. #11 paused; PON suspended; activation and .dcon deferred; nothing here describes the service's message domains.
