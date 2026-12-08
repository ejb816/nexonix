# Chapter 155 - The Release Workflow, Dev's Correction, and a Fresh-Clone Rehearsal

**Session date:** December 7, 2026
**Topic:** The release workflow is made to build, check and attach the thin jar (f9bd050); Dev corrects the assumption behind the attachment — the thin jar is created in a clone in the service developer's environment, not supplied by a release — and the attachment is withdrawn (971faa7); the build is then rehearsed by Dev in a fresh GitHub clone and its steps written into the guide (9fb859f). Dev accepts a journal update.

**Provenance:** Original Claude Code session `4589052c-8807-4bd1-b4e9-7cce48fb784c`, extract records 25–41; see the [bounded extract](sources/claude-2026-12-03-to-07-session-continued.jsonl) and [retrieval audit](sources/claude-2026-12-03-to-07-session-continued-audit.md). Assertive prompts and completed replies are verbatim apart from surrounding whitespace, the paste wrapper tags, repository-local link destinations and, where a reply carries its own second-level headings, one level of heading depth. Responsive command results are summarized as delegated-action notes; originals remain in the extract. Tools, reasoning, intermediate progress and compaction summaries are excluded. Session dates use America/New_York; timestamps are UTC; a source line is cited with the first eight characters of its session. Historical command blocks are dialogue, not instructions to execute now. The closing Status is a sourced maintenance summary, not dialogue.

---

*(Context, not dialogue — before this message the app's next-step box asked “Have the release workflow attach the thin jar beside the assembled one?” with the buttons “Accepted, build it”, “Correct it first”, a tool call at source line 1805, outside the reply text and not an extract record. The message below is the first button.)*

**[Dev]** *2026-12-07T15:06:14.058Z; source 4589052c line 1815; extract record 25*

Accepted, build it

---

**[Claude]** *2026-12-07T15:07:24.177Z; source 4589052c line 1860; extract record 26*

The release workflow now builds the thin jar, checks what is in it, and attaches it beside the assembled jar. Nothing is committed, and no release, tag or version change is involved.

**What changed**
- **`.github/workflows/release.yml`:**
  - an `sbt package` step after the assembly;
  - a check that fails the release if the thin jar is missing, has nothing under `draco/`, or has anything outside `draco/` and `META-INF/`;
  - both jars attached to the release.
- **`GETTING_STARTED_TARGET_SCALA.md` §5:** says a release carries two jars and that the thin one is the dependency.
- **Record and shared documents:** [git-record-2026-12-07-1006](../draco-git-record/git-record-2026-12-07-1006), the CHANGELOG, DRACO.md and the handoff, which also fold in `30544b3`.

**What I checked**
- The workflow file parses, with its ten steps in order.
- I ran the new check's script locally under the shell options a workflow step uses:
  - it passes on the thin jar from your `sbt package` (836 under `draco/`, 0 outside);
  - it fails on a copy with one stray `domains/` entry added, naming the entry;
  - it fails when the jar is absent.

**What is not proven:** the workflow itself cannot be run here, so it is first exercised when you push a release tag. There is no sbt gate for this one, since nothing sbt compiles or tests changed; the baseline stays 1361 / 98.

**One thing I noticed and left alone:** with the version set to `0.1.0-beta.1`, the assembled jar would be named `draco-0.1.0-beta.1.jar` and the thin one `draco_2.13-0.1.0-beta.1.jar`. So the name you gave the release is the assembled jar's file name, not the dependency's. That belongs to the still-open point on the version and jar name.

Commit:

```bash
cd /Users/edwardburke/IdeaProjects/nexonix && paths=(.github/workflows/release.yml GETTING_STARTED_TARGET_SCALA.md CHANGELOG.md DEVELOPMENT_HANDOFF.md DRACO.md draco-git-record/git-record-2026-12-07-1006) && git add -- "${paths[@]}" && git commit -F draco-git-record/git-record-2026-12-07-1006 -- "${paths[@]}" && git status --short && git log --oneline -1
```

Expected: six files changed, an empty `git status --short`, and the new commit's one-line log.

Push:

```bash
cd /Users/edwardburke/IdeaProjects/nexonix && git push origin main
```

Expected: `30544b3..<new hash>  main -> main`. Pushing a commit to `main` does not trigger the workflow; only a `v*` tag does.

Paste both outputs and I will bring the next related point.

---

*(Delegated action — Dev committed f9bd050, “The release workflow builds, checks and attaches the thin jar” (6 files changed, 126 insertions(+), 7 deletions(-); `git-record-2026-12-07-1006` created). Pushed to origin/main: 30544b3..f9bd050. The next-step box before the paste (source line 1855) asked “Did the commit and push go through?”. Source: 2026-12-07T15:12:49.035Z; source 4589052c line 1865; extract record 27. The full pasted text is retained in the extract.)*

---

**[Claude]** *2026-12-07T15:13:12.972Z; source 4589052c line 1892; extract record 28*

`f9bd050` is committed and pushed (`30544b3..f9bd050`), and the tree is clean. Its hash will be folded into the shared documents with the next record.

**Next point: keep both jar file names as sbt gives them, and record `draco-0.1.0-beta.1` as the release's name rather than a file's name.**

This is the naming question I flagged last time. You said the release "will be named draco-0.1.0-beta.1". With the version set to `0.1.0-beta.1`, the two attached files would be:

| File | What it is |
|---|---|
| `draco_2.13-0.1.0-beta.1.jar` | the thin jar, the binary dependency |
| `draco-0.1.0-beta.1.jar` | the assembled jar, for the command-line tools |

What I recommend recording:

- **The release is `draco-0.1.0-beta.1`:** version `0.1.0-beta.1` in `build.sbt`, tag `v0.1.0-beta.1`, set only when you say the release is ready.
- **The thin jar keeps `_2.13` in its name.** That suffix is the Scala convention for stating which Scala version the jar was built for, and the service's build must use the same one. Dropping it would hide the one compatibility fact a consumer most needs.
- **The assembled jar keeps its name.** I checked what renaming it would touch: `build.sbt`, the release workflow, both `bin/` tools, the mods README, the Scala guide in five places and two CLI doc comments. That is a lot of churn for a file the service never takes.

The alternative is to give the thin jar the bare name `draco-0.1.0-beta.1.jar` and rename the assembled one (say `draco-cli-…`). That makes the file match the name you gave, at the cost of the churn above and the lost Scala-version marker.

If you accept, this is a documentation-only increment: the decision goes into DRACO.md, the handoff and the Scala guide, with nothing renamed and no version change. If by "named" you meant the dependency file itself, say so and I will bring the rename instead.

---

*(Context, not dialogue — before this message the app's next-step box asked “Keep both jar file names and record draco-0.1.0-beta.1 as the release's name?” with the buttons “Accepted, record it”, “Correct it first”, a tool call at source line 1887, outside the reply text and not an extract record. Dev used neither button; the message below is typed. “draoo” is as typed.)*

**[Dev]** *2026-12-07T15:33:59.343Z; source 4589052c line 1897; extract record 29*

The thin jar is intended to be created in a draoo clone in the service developers user environment, not be supplied as part of the release on GitHub.

---

**[Claude]** *2026-12-07T15:34:19.055Z; source 4589052c line 1914; extract record 30*

That corrects an assumption of mine: I treated the GitHub release as the way the thin jar reaches the service, and `f9bd050` attaches it there. With the jar built by `sbt package` in the developer's own clone, that attachment is wrong and the guide sentence I added about "two jars in a release" is wrong with it. I have withdrawn the naming recommendation too: if the release never carries the thin jar, its file name there is not a question.

**Recommendation: stop attaching the thin jar to the release, but keep the workflow's build-and-check of it.**

What I would build:

- **`.github/workflows/release.yml`:** the release's attached files go back to the assembled jar alone. The `sbt package` step and the contents check stay, as verification only.
- **`GETTING_STARTED_TARGET_SCALA.md` §5:** replace the "two jars" sentence with how the dependency is actually obtained — `sbt package` in a clone of this repository — and say the release does not supply it.
- **Record and shared documents:** your statement quoted as the decision, and `f9bd050`'s attachment marked as corrected.

Why keep the check: it makes a tagged release fail if `sbt package` from that tag would produce a thin jar with anything outside `draco/` and `META-INF/`. A developer who builds from a release tag then gets the jar you have been verifying by hand. It costs a few seconds per release and publishes nothing.

The alternative is to revert the workflow to exactly what it was before `f9bd050`, removing the build and check as well. That is simpler, and reasonable if you would rather the release workflow say nothing about the thin jar.

As before, this needs no sbt gate, and the workflow only runs on a pushed tag.

---

*(Context, not dialogue — before this message the app's next-step box asked “Stop attaching the thin jar to the release and keep its contents check?” with the buttons “Accepted, build it”, “Remove the check too”, a tool call at source line 1903, outside the reply text and not an extract record. The message below is the first button.)*

**[Dev]** *2026-12-07T15:35:38.358Z; source 4589052c line 1919; extract record 31*

Accepted, build it

---

**[Claude]** *2026-12-07T15:36:30.773Z; source 4589052c line 1952; extract record 32*

The correction is built: the release workflow attaches the assembled jar alone again, and still builds and checks the thin jar. Nothing is committed, and no release, tag or version change is involved.

**What changed**
- **`.github/workflows/release.yml`:** the attached files are back to `target/scala-2.13/draco-*.jar`, which matches only the assembled jar. The `sbt package` step and the contents check stay as verification, and their comments now say the thin jar is not a release artifact.
- **`GETTING_STARTED_TARGET_SCALA.md` §5:** the "two jars in a release" sentence is replaced. It now says the dependency is obtained by running `sbt package` in a read-only clone of this repository, and that a release does not supply it.
- **Record and shared documents:** [git-record-2026-12-07-1036](../draco-git-record/git-record-2026-12-07-1036), the CHANGELOG, DRACO.md and the handoff. They quote your statement as the decision, mark `f9bd050`'s attachment as my assumption rather than your word, and fold in its hash.

**What I checked:** the workflow file parses, with ten steps and the single attachment pattern. The check's script is unchanged from the one I ran locally last time. As before, the workflow itself is first exercised when a release tag is pushed, and there is no sbt gate for this change; the baseline stays 1361 / 98.

I also noted in the handoff that nothing about the dependency should go through release artifacts or published metadata from here on.

Commit:

```bash
cd /Users/edwardburke/IdeaProjects/nexonix && paths=(.github/workflows/release.yml GETTING_STARTED_TARGET_SCALA.md CHANGELOG.md DEVELOPMENT_HANDOFF.md DRACO.md draco-git-record/git-record-2026-12-07-1036) && git add -- "${paths[@]}" && git commit -F draco-git-record/git-record-2026-12-07-1036 -- "${paths[@]}" && git status --short && git log --oneline -1
```

Expected: six files changed, an empty `git status --short`, and the new commit's one-line log.

Push:

```bash
cd /Users/edwardburke/IdeaProjects/nexonix && git push origin main
```

Expected: `f9bd050..<new hash>  main -> main`.

Paste both outputs and I will bring the next related point.

---

*(Delegated action — Dev committed 971faa7, “Corrected: the thin jar is built in a clone, not attached to a release” (6 files changed, 100 insertions(+), 15 deletions(-); `git-record-2026-12-07-1036` created). Pushed to origin/main: f9bd050..971faa7. The next-step box before the paste (source line 1939) asked “Did the commit and push go through?”. Source: 2026-12-07T15:37:30.454Z; source 4589052c line 1957; extract record 33. The full pasted text is retained in the extract.)*

---

**[Claude]** *2026-12-07T15:38:08.999Z; source 4589052c line 2005; extract record 34*

`971faa7` is committed and pushed (`f9bd050..971faa7`), and the tree is clean. Its hash will be folded into the shared documents with the next record.

**Next point: rehearse `sbt package` in a fresh clone, then write the service developer's steps into the Scala guide.**

Your correction makes this the thing that matters: the dependency is whatever `sbt package` produces in a clean clone. Every package run so far has been in your working tree, which holds compiled output and ignored files that a clone does not.

What I measured, without sbt:

- I cloned the repository at `971faa7` into scratch and compared its build inputs with your working tree: `build.sbt`, `project/`, `src/main`, the mods sources and resources, and `src/test`.
- **The clone lacks nothing the build reads.** The only differences are seven empty directories in your tree, sbt's own `project/project` and `project/target`, and Windows line endings in two test files (`ChatRoom.scala`, `HelloWorld.scala`) in your working copy.
- The ignored `src/generated` directory holds 31 old generator outputs; the build does not compile them.

So a fresh clone should build the same jar, but that rests on a file comparison until sbt runs there.

What I would do if you accept:

1. Hand you one block that clones the repository into a temporary directory, runs `sbt package` there, and lists the jar. Expected: 836 under `draco/`, 0 outside `draco/` and `META-INF/`. It leaves your working tree alone.
2. On a clean result, add a short "building the dependency" passage to the guide's §5: clone, check out the commit or tag, JDK 17, `sbt package`, where the jar lands, and that `sbt test` is optional for a consumer.
3. Write the record and shared documents as usual.

One thing the rehearsal cannot show: a first build needs network access for sbt to download the plugins and libraries. Your machine has them cached, so a clean run here does not prove the build works on a machine with no cache or restricted network. I would state that in the guide as a prerequisite rather than a tested fact.

---

*(Context, not dialogue — before this message the app's next-step box asked “Rehearse sbt package in a fresh clone and write the steps into the guide?” with the buttons “Accepted, build it”, “Correct it first”, a tool call at source line 2000, outside the reply text and not an extract record. The message below is the first button. The reply to it hands over the rehearsal block and ends its turn with no tool call; the guide passage was written after Dev's result.)*

**[Dev]** *2026-12-07T15:45:42.254Z; source 4589052c line 2010; extract record 35*

Accepted, build it

---

**[Claude]** *2026-12-07T15:45:52.466Z; source 4589052c line 2015; extract record 36*

Here is the rehearsal block. It clones from GitHub into a temporary directory, builds there, and compares the result with the jar from your working tree. Your working tree is not touched.

```bash
cd /Users/edwardburke/IdeaProjects/nexonix && rm -rf /tmp/draco-clone-rehearsal && git clone -q https://github.com/ejb816/nexonix.git /tmp/draco-clone-rehearsal && cd /tmp/draco-clone-rehearsal && git log --oneline -1 && sbt package 2>&1 | tail -3 && jar tf target/scala-2.13/draco_2.13-2.0.0-alpha.6.jar | grep -c "^draco/" && jar tf target/scala-2.13/draco_2.13-2.0.0-alpha.6.jar | grep -vc "^draco/\|^META-INF/" ; diff <(jar tf /tmp/draco-clone-rehearsal/target/scala-2.13/draco_2.13-2.0.0-alpha.6.jar | sort) <(jar tf /Users/edwardburke/IdeaProjects/nexonix/target/scala-2.13/draco_2.13-2.0.0-alpha.6.jar | sort) | wc -l
```

Expected, in order:

- `971faa7 Corrected: the thin jar is built in a clone, not attached to a release`
- sbt's last three lines, ending in `[success]`
- `836`
- `0`
- `0` — the number of entries that differ between the clone's jar and your working tree's jar

Two things to know before running it:

- It compiles everything from scratch in the clone, so it takes a few minutes rather than the one second `sbt package` takes in your tree.
- The first line removes `/tmp/draco-clone-rehearsal` if it exists from an earlier run; nothing else is deleted.

Paste the output. On a clean result I will write the "building the dependency" passage into the guide's §5, with the record and shared documents, and hand over the commit and push blocks.

---

*(Delegated action — Dev ran the rehearsal block: `git clone` from GitHub into `/tmp/draco-clone-rehearsal`; `git log --oneline -1` there: 971faa7 (HEAD -> main, origin/main, origin/HEAD); `sbt package`: “one warning found”, “done compiling”, success in 9 s (“completed Dec 7, 2026, 10:50:27 AM”); 836 entries under `draco/`; 0 outside `draco/` and `META-INF/`; 0 lines differing between the sorted entry lists of the clone's jar and the working tree's. The reply before it carried no next-step call. Source: 2026-12-07T15:50:53.398Z; source 4589052c line 2025; extract record 37. The full pasted text is retained in the extract.)*

---

**[Claude]** *2026-12-07T15:51:44.254Z; source 4589052c line 2059; extract record 38*

The rehearsal was clean: a fresh GitHub clone at `971faa7` built the thin jar with 836 entries under `draco/`, none outside `draco/` and `META-INF/`, and an entry list identical to the jar from your working tree. The steps are now written into the guide; nothing is committed.

**What changed**
- **`GETTING_STARTED_TARGET_SCALA.md` §5:** a new "Building it" passage covering:
  - the clone-and-package line;
  - checking out the commit or tag before building;
  - where the jar lands;
  - that `sbt test` is optional for a consumer.
- **Record and shared documents:** [git-record-2026-12-07-1050](../draco-git-record/git-record-2026-12-07-1050), the CHANGELOG, DRACO.md and the handoff, which also fold in `971faa7`.

This is documentation only, so there is no sbt gate; the baseline stays 1361 / 98.

**Limits, stated in the guide and the record**
- Your machine already had sbt's plugins and libraries downloaded. A first build on a machine without them needs network access, and that was not tested.
- The two jars were compared by entry names, not by bytes.
- The clone's compile reported "one warning found"; I have not looked at which.

**One fact the guide now states:** the jar's file name carries the version from `build.sbt`. Until that version changes, jars built from different commits all have the same name, `draco_2.13-2.0.0-alpha.6.jar`.

Commit:

```bash
cd /Users/edwardburke/IdeaProjects/nexonix && paths=(GETTING_STARTED_TARGET_SCALA.md CHANGELOG.md DEVELOPMENT_HANDOFF.md DRACO.md draco-git-record/git-record-2026-12-07-1050) && git add -- "${paths[@]}" && git commit -F draco-git-record/git-record-2026-12-07-1050 -- "${paths[@]}" && git status --short && git log --oneline -1
```

Expected: five files changed, an empty `git status --short`, and the new commit's one-line log.

Push:

```bash
cd /Users/edwardburke/IdeaProjects/nexonix && git push origin main
```

Expected: `971faa7..<new hash>  main -> main`.

Paste both outputs and I will bring the next related point.

---

*(Delegated action — Dev committed 9fb859f, “The dependency's build is rehearsed in a fresh clone and its steps are in the Scala guide” (5 files changed, 99 insertions(+), 3 deletions(-); `git-record-2026-12-07-1050` created), running the block from the rehearsal directory, which the block's leading `cd` left. Pushed to origin/main: 971faa7..9fb859f. The next-step box before the paste (source line 2051) asked “Did the commit and push go through?”. Source: 2026-12-07T16:00:44.339Z; source 4589052c line 2069; extract record 39. The full pasted text is retained in the extract.)*

---

**[Claude]** *2026-12-07T16:00:50.581Z; source 4589052c line 2074; extract record 40*

`9fb859f` is committed and pushed (`971faa7..9fb859f`), and the tree is clean. Its hash will be folded into the shared documents with the next record.

**Next point: bring the journal current before anything further is built.**

- **The gap:** the journal ends at chapter 152. Six commits since then are unjournaled: `a12e098`, `89110f5`, `30544b3`, `f9bd050`, `971faa7` and `9fb859f`.
- **Why now:** this session has been compacted again since chapter 152 was written, and the stretch includes your correction about where the thin jar is built. That exchange is best taken from the original session record while it is fresh, not from my summaries.
- **What I would do:** write the new chapters from the original record of this session, with a bounded extract and audit under `draco-dev-journal/sources/`, as for chapters 149–152. I would then advance the sync markers after reading each chapter's Status against DRACO.md and README, and hand you one documentation-only commit. No sbt gate is needed.
- **CUI:** I will check that nothing in the range describes the message domains, as before.

The alternative is to go on to the version in `build.sbt`, which now matters in a concrete way: it is the only thing that distinguishes one locally built jar from another by name. I would bring that next, after the journal.

---

*(Context, not dialogue — this message follows a reply that recommended bringing the journal current and ended its turn with no next-step call; whether it was typed or offered by the app is not recorded. It is the open turn of this extract: its reply, the journal update that wrote these chapters, lies outside the frozen prefix.)*

**[Dev]** *2026-12-07T16:01:41.637Z; source 4589052c line 2079; extract record 41*

Accepted, build it

---

## Status

THREE COMMITS AND ONE CORRECTION BY DEV. (1) THE RELEASE WORKFLOW ATTACHES THE THIN JAR, accepted with “Accepted, build it”: `.github/workflows/release.yml` had run `sbt test` and `sbt assembly` on a `v*` tag and attached the assembled jar alone; it gained an `sbt package` step, a check failing the release unless the thin jar holds `draco/` and `META-INF/` only, and both jars attached. The check's script was run locally (pass on Dev's jar, fail on a tampered copy and on a missing jar); the workflow itself cannot be run locally. Committed and pushed as f9bd050 (record `git-record-2026-12-07-1006`). (2) DEV'S CORRECTION. The next recommendation, a naming decision for the two release files, drew: “The thin jar is intended to be created in a draoo clone in the service developers user environment, not be supplied as part of the release on GitHub.” The attachment had rested on the model's assumption that a release delivers the dependency, which Dev had not said; the naming recommendation was withdrawn. Accepted with “Accepted, build it”: stop attaching, keep the build-and-check as verification. The workflow attaches the assembled jar alone again; the Scala guide says the dependency is obtained by `sbt package` in a read-only clone. Committed and pushed as 971faa7 (record `git-record-2026-12-07-1036`). (3) THE FRESH-CLONE REHEARSAL, accepted with “Accepted, build it”: a scratch clone compared with the working tree lacks no build input; Dev then cloned from GitHub at 971faa7 and ran `sbt package` there — success, 836 entries under `draco/`, 0 outside `draco/` and `META-INF/`, the entry list identical to the working tree's jar. The guide's §5 gained “Building it”. Limits stated: not tested without sbt's download cache; entry names compared, not bytes; one compile warning not inspected. Committed and pushed as 9fb859f (record `git-record-2026-12-07-1050`). No sbt gate was asked for in this chapter; the baseline stays 1361 tests / 98 suites. THE CHAPTER CLOSES ON AN OPEN TURN: Dev's “Accepted, build it” to bringing the journal current, whose reply wrote chapters 153–155. Open, none accepted: the version in `build.sbt`, which names the locally built jar; `logback-classic`'s scope; the release itself. #11 paused; PON suspended; activation and .dcon deferred; nothing here describes the service's message domains.
