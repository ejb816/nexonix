# Chapter 148 - #11 Paused; DRACO as a Binary Dependency

**Session date:** December 1 and December 2, 2026
**Topic:** Dev pauses GitHub #11 for higher short-term priorities and turns to a domain ontology for a message data transformation service, whose message domains are CUI and are authored in a separate environment against DRACO as a binary dependency. A consumer rehearsal with a stand-in domain outside the repository, Dev's two decisions on the dependency, and the first fix it finds: DRACO's own domain declarations as `DomainBuilder.canonical`.

**Provenance:** Original Claude Code session `92b66875-d6a1-4bde-bc3d-a3186065293e`, extract records 9–19; see the [bounded extract](sources/claude-2026-11-30-to-12-02-session-2-continued.jsonl) and [retrieval audit](sources/claude-2026-11-30-to-12-02-session-2-continued-audit.md). Assertive prompts and completed replies are verbatim apart from surrounding whitespace, the paste wrapper tags, repository-local link destinations and, where a reply carries its own second-level headings, one level of heading depth. Responsive command results are summarized as delegated-action notes; originals remain in the extract. Tools, reasoning, intermediate progress and compaction summaries are excluded. Session dates use America/New_York; timestamps are UTC. Historical command blocks are dialogue, not instructions to execute now. The closing Status is a sourced maintenance summary, not dialogue.

---

*(Context, not dialogue — the reply that closes chapter 147, record 8, ended a turn with no next-step question.)*

**[Dev]** *2026-12-01T19:34:16.915Z; source line 7954; extract record 9*

I don't think I can afford the time to complete the remaining increments in #11, as I now need focus on higher short term priorities that don't require programming language portability, or even a functioning domain rules editor. Can we cleanly pause the #11 work, and use the existing version of DRACO framework to create a domain ontology for a message data transformation service?

---

**[Claude]** *2026-12-01T19:35:34.199Z; source line 8002; extract record 10*

Yes to both. The #11 work stops cleanly where it is, and the framework as it stands can carry a domain ontology for a message transformation service.

### The pause

`cb2e9d7` is a complete stopping point: committed, pushed, your gate green at 1362 tests, the journal current through chapter 146. Nothing under #11 is half-built. The parts of the Scala generator that are still hand-written work exactly as before.

I recorded the pause in the shared documents so either agent picks it up correctly:

- **DRACO.md, the handoff and the resume prompt** now say #11 is open and paused until you resume it, as PON is suspended, and that no increment is to be brought under it.
- **The `FormalSpellingOf` recommendation** is preserved as unaccepted.
- **`cb2e9d7`** is folded into the documents in the same change.
- **One leftover**: an orphaned doc comment in `DracoGenerator.scala` from the last increment. It is a comment only, and I left it so this commit touches no code and needs no gate.
- **The tracker** is untouched. If you want a comment on #11 recording the pause, say so and I will post it.

This is documentation only, so no gate is needed before the commit:

```bash
cd /Users/edwardburke/IdeaProjects/nexonix && paths=(CHANGELOG.md DEVELOPMENT_HANDOFF.md DEVELOPMENT_RESUME_PROMPT.md DRACO.md draco-git-record/git-record-2026-12-01-1434) && git add -- "${paths[@]}" && git commit -F draco-git-record/git-record-2026-12-01-1434 -- "${paths[@]}" && git status --short && git log --oneline -1
```

```bash
cd /Users/edwardburke/IdeaProjects/nexonix && git push origin main
```

### The new work

What the current framework already gives a transformation service:

- **Transform domains.** A domain carrying both a source and a target is a transform domain; `gendrake` and `genscala` are the working examples, and the forest scenario (ash to birch) is one over messages.
- **Message domains with rules and actors.** The World media chain turns an incoming JSON message into typed facts, runs rules over them and emits typed output.
- **Authoring and checking.** Definitions are written in drake and generated to Scala by the existing generator. The two-stage loader composes them into a `DomainOntology`, and the core rules check completeness, self-declaration, derivation, uniqueness and fact disjointness.

None of that needs a second target or the dreams Editor.

Before I recommend a shape, I need to know what is being transformed: the source and target message sets, and the format each arrives in. If any of that material is sensitive, describe its structure with placeholder names and values and I will work from that.

---

*(Context, not dialogue — before this message the app's next-step box asked “What are the source and target messages the service transforms between?” with the buttons “I'll describe them”, “Start from an example”, a tool call at source line 7997, outside the reply text and not an extract record. Dev did not use a button; the message below is typed and declines the question. It is a standing constraint: nothing about those messages is asked for, described or recorded in this repository.)*

**[Dev]** *2026-12-01T19:56:20.322Z; source line 8013; extract record 11*

I can't describe what you're requesting in this context. The DRACO framework has to exist as a read-only clone in the development environment. That environment will create a binary dependency for the target service development, and any updates or fixes to DRACO will occur in this environment. The target service development environment requires message domains be CUI (Controlled Unclassified Information) so the definitions cannot be developed in the open source environment. That's why DRACO is designated as a binary dependency and not part of the source code of the target service.

---

**[Claude]** *2026-12-01T19:57:28.916Z; source line 8075; extract record 12*

Understood, and I withdraw the question. I will not ask you to describe, paste or summarize those messages here, and nothing about them goes into this repository's records. I've written that rule into the handoff, the resume prompt, DRACO.md and my own notes, so the next session in either agent starts with it.

That changes what this environment's job is. The ontology is built elsewhere; here we supply DRACO as the binary dependency and take its fixes.

### What I measured about the dependency today

- **The last release is `v2.0.0-alpha.6`, from August 17.** HEAD is several hundred commits past it, so the published jar is not "the existing version".
- **The release path exists.** Pushing a `v*` tag runs the tests, builds a fat jar with `sbt assembly` and attaches it to a GitHub release. It needs the version in `build.sbt` and a release-notes file to match the tag.
- **The jar carries what an author needs.** The engine in `src/mods/scala/draco` (the parser and emitter, the generator, `DomainBuilder`, the CLIs) is compiled into it.
- **The jar also carries the example domains** (`domains.aerial`, `domains.world` and the rest) and their definitions.
- **Definitions resolve from jars.** `DefinitionPath.hostRoots` turns each classpath entry into a root, and a jar entry becomes a `jar:` root, so a consumer's own definitions on its classpath sit beside DRACO's.
- **Nothing tests that from the outside.** Every suite runs inside this repository, with its sources and resources on the classpath. No test authors a domain in a separate directory with only the jar available.

### Recommendation: rehearse the consumer before releasing

Before cutting a new release, build one throwaway, non-sensitive message domain outside the repository tree, using only a freshly assembled jar, and take it through what the other environment will do:

1. Author two small message types and a transform domain between them in drake.
2. Parse them to JSON and generate their Scala with the jar's CLIs.
3. Compile the result against the jar alone.
4. Load it with `DomainBuilder.load` and run the core validation rules.
5. Run one message through the transform.

Whatever breaks is a fix made here, and the release that follows is one the other environment can rely on. It also yields a small worked example you can carry across as a template, with no sensitive content in it.

**What I expect it may surface**, none of it verified yet:

- **Name collisions.** A name must resolve at exactly one root, so the shipped example domains occupy the `domains.*` packages.
- **The fat jar as a library.** It bundles Pekko, Circe, Evrete, the Scala compiler and Swing with a first-wins merge, which can clash with a service's own dependencies. A thin artifact with declared dependencies may be the better form, but I would decide that from the rehearsal.
- **Generation outside the tree.** The generator's shadowing check asks the classpath, and the unscoped loader reads host roots, so paths and ordering may behave differently away from `src/`.

**What I need from you for it:** one `sbt assembly` run, since I do not run sbt. The current jar under `target/` is alpha.5 and stale.

**Not included:** the release itself (version bump, notes, tag), and any choice about how the other environment stores or fetches the artifact.

The pause commit from my last message is still uncommitted and now includes this constraint; the same two blocks apply unchanged.

---

*(Context, not dialogue — before this answer the app's next-step box asked “Rehearse a consumer outside the repo against a fresh jar before any release?” with the buttons “Accepted, build it”, “Correct it first”. The question is a tool call at source line 8070, outside the reply text, and is not an extract record.)*

**[Dev]** *2026-12-01T20:00:22.140Z; source line 8080; extract record 13*

Accepted, build it

---

**[Claude]** *2026-12-01T20:03:08.329Z; source line 8201; extract record 14*

The rehearsal's main path works: a message domain authored outside the repository went from drake to a running transform using only a jar of the current classes. Two things failed, both in the two-stage loader, and the real assembled jar still has to be checked by you.

### What I built

A stand-in with no sensitive content, in a directory outside the repo: an inbound message domain, an outbound one, a transform domain between them, and two rules (14 definitions). It converts a temperature reading into a report. I made the jar from the classes your last gate compiled, without sbt, and kept the third-party dependencies as separate jars.

### What worked

| Step | Result |
|---|---|
| Parse drake to JSON with the jar's `DrakeCLI` | 14 of 14, drift 0 |
| Generate Scala with the jar's `GeneratorCLI` | 14 of 14 |
| Compile against the jar alone | 38 classes, no errors |
| Load the definitions from the consumer's own directory | all four domains resolved, none a stub |
| `DomainBuilder.define` and `validate` | clean for all four domains |
| One JSON message in, rules fired, JSON out | `{"celsius":21.5}` in, `{"fahrenheit":70.7}` out, same station |

Generation outside the source tree, which I had flagged as a risk, gave no trouble.

### What failed

Both failures are in `DomainBuilder.load`, the two-stage loader. The path above does not use it, so neither blocks authoring and running.

- **A consumer has to declare DRACO's own domains, and cannot find the list.** Loading the stand-in alone fails on `draco.DracoType`. The list of DRACO's 18 domains exists only in test code, which is not in the jar.
- **The same name on both sides of a transform is refused.** With DRACO declared, the load fails as ambiguous on `Degrees`, which exists in both the inbound and the outbound domain. A bare name resolves by unique lookup with no preference for its own package. For a transformation service this is the normal case, not an edge.

The staged loader is also what scoped generation, the `uses` records and the Editor rest on, so the second finding matters if the other environment uses any of those.

### Not yet checked

- **The assembled fat jar.** I used a thin jar plus separate dependency jars, so the bundling and merge behaviour is untested.
- A consumer package that collides with the shipped `domains.*` examples.
- An actor in the consumer, and the ontology rules over a composed `DomainOntology`.

### Your part

This assembles the jar and runs the same rehearsal against it alone. The assembly step runs the test suite first, so it takes as long as a gate.

```bash
cd /Users/edwardburke/IdeaProjects/nexonix && sbt assembly 2>&1 | tail -5 && ls -la target/scala-2.13/draco-*.jar
```

```bash
cd /Users/edwardburke/IdeaProjects/nexonix && sh /private/tmp/claude-501/-Users-edwardburke-IdeaProjects-nexonix/92b66875-d6a1-4bde-bc3d-a3186065293e/scratchpad/consumer/run.sh /Users/edwardburke/IdeaProjects/nexonix/target/scala-2.13/draco-2.0.0-alpha.6.jar
```

Expected from the second block: the same lines as my run, ending `RESULT 1 report(s) crossed`, with the two `STAGED` lines still reporting the failures above. Please paste both outputs.

Two things to know:

- **The jar will be named `draco-2.0.0-alpha.6.jar`** because `build.sbt` still says alpha.6, though its content is today's HEAD. It is a local file only; nothing is released.
- **The rehearsal lives in the session's temporary folder**, at `/private/tmp/claude-501/-Users-edwardburke-IdeaProjects-nexonix/92b66875-d6a1-4bde-bc3d-a3186065293e/scratchpad/consumer`. If you want it kept as the template to carry across, tell me where it should live.

The pause commit is still uncommitted; the handoff in it now includes these findings, and the same two commit and push blocks apply.

---

*(Context, not dialogue — before this message the app's next-step box asked “Run the assembly and the rehearsal script and paste the output?” with the buttons “Ran it, pasting”, “Correct it first”, a tool call at source line 8193, outside the reply text and not an extract record. Dev did not use a button; the message below is typed and corrects the form of the artifact, so the request to run `sbt assembly` was withdrawn.)*

**[Dev]** *2026-12-01T20:10:20.954Z; source line 8206; extract record 15*

My mistake in not mentioning that the external dependencies of DRACO itself are expected to be referenced directly by the service in it's own build, not supplied by files included in the DRACO build. Also, when ready to do a release, it will be named draco-0.1.0-beta.1, as an experimental beta pre-release release.

---

**[Claude]** *2026-12-01T20:13:01.670Z; source line 8284; extract record 16*

That settles the form, and it matches what I had already tested: my rehearsal used a thin jar of DRACO's own classes with the third-party jars kept separate. So the `sbt assembly` request is withdrawn; please don't run it. Both decisions (the service declares DRACO's dependencies itself, and the release name `draco-0.1.0-beta.1` when you say it is ready) are recorded in the handoff.

Since no sbt was needed, I finished the rehearsal's unchecked items myself.

### Second pass

| Check | Result |
|---|---|
| A generated actor: JSON message in, transformed message handed to a consumer | works |
| Composed `DomainOntology` over the four stand-in domains | composes |
| A consumer definition whose name the jar already holds (`domains.aerial.Position`) | refused loudly, "defined at 2 roots" |
| Two-stage load, shared names spelled in full, DRACO's 18 domains declared | works, 22 domains |

**The ambiguity finding is not a defect.** With the same-named types spelled in full (`relay.inbound.Degrees`), which is the convention the corpus already follows for a non-unique name, the two-stage loader accepts the stand-in. It is a rule the other environment needs to know, not something to fix here.

**The one real gap:** the two-stage loader needs DRACO's own 18 domains declared, and that list exists only in test code (`CanonicalScope`), which is not in the jar. A consumer cannot discover it; I had to copy it by hand.

**One observation, not a problem:** the ontology states that the transform domain depends on the outbound side but not the inbound side. A transform member derives its target type and only takes its source type as a parameter, and the ontology projects derivation alone.

### Dependencies the service's build would declare

Measured on this path at run time:

- **Needed:** scala-library, Circe core, generic and parser, Evrete core and dsl-java, Pekko actor-typed, and a logging backend (Logback today).
- **Needed once `DomainBuilder` is touched:** scala-compiler and scala-reflect, because it reaches the generator.
- **Not needed:** scala-swing, JLine, circe-optics.
- **Not determined:** JeroMQ, which the ZeroMQ bridge uses and this rehearsal did not exercise.

The Pekko testkit was used only by my own driver. `build.sbt` currently declares all of these as ordinary dependencies, so the release will need an accurate list; I would treat that as part of release preparation.

### Recommendation: put the list of DRACO's own domains in the jar

Make the 18-domain list available from the framework itself, and have the tests read it from there.

- **Where:** a value on `DomainBuilder` in the engine tier, beside `identities` and `load`, which are its only users. That is hand-written Scala in `src/mods`, with no definition or generated file changed.
- **Tests:** `CanonicalScope`, used by 12 test files, reads that value. No new suite, and I expect no headline to move.
- **Owning issue:** none fits. This is not #11 work. I am surfacing the gap, not proposing a new issue.
- **Gate:** it changes compiled code, so it needs your full gate before commit.

Not included: any change to name resolution, the dependency list in `build.sbt`, the version or the release.

The rehearsal is still in the session's temporary folder, and the pause commit is still uncommitted; its handoff now carries all of the above.

---

*(Context, not dialogue — before this answer the app's next-step box asked “Put the list of DRACO's own domains in the jar as the next fix?” with the buttons “Accepted, build it”, “Correct it first”. The question is a tool call at source line 8269, outside the reply text, and is not an extract record.)*

**[Dev]** *2026-12-02T14:32:55.883Z; source line 8289; extract record 17*

Accepted, build it

---

**[Claude]** *2026-12-02T14:37:06.445Z; source line 8563; extract record 18*

The list of DRACO's own 18 domains is now in the framework as `DomainBuilder.canonical`, and it is ready for your gate.

### What changed

- **[DomainBuilder.scala](../src/mods/scala/draco/DomainBuilder.scala):** `lazy val canonical: Seq[TypeName]`, the eighteen domains in the order the tests listed them. It is a fixed declaration; nothing is scanned, and the example domains are not in it.
- **[CanonicalScope.scala](../src/test/scala/draco/CanonicalScope.scala) and [DomainLoadingTest.scala](../src/test/scala/draco/DomainLoadingTest.scala):** both read it. The second file held its own copy of the list, which I had not mentioned in the recommendation.
- No definition, JSON, generated Scala or behaviour changed, and no test was added.

A consumer now writes `DomainBuilder.load(DomainBuilder.canonical ++ own, bindings)`.

### Evidence

- **Direct run:** 1362 tests, 100 suites including discovery, zero failed, canceled, ignored, pending or aborted, green on its first run. Every headline line is identical to the direct run of cb2e9d7.
- **Rehearsal:** rerun on a thin jar carrying the change, with the driver reading the list from the jar. The two-stage load gives 22 domains and 178 derivations; everything else is as before.

### One thing that differs from what you were handed

The pause commit from December 1 was still uncommitted, and this increment edits the same shared documents. I have made them **one commit**: its message is the new record, [git-record-2026-12-02-0934](../draco-git-record/git-record-2026-12-02-0934), which says so and includes the December 1 record as written. Please don't run the earlier pause blocks.

The new record also carries your two decisions on the dependency (thin jar, `draco-0.1.0-beta.1`), which the December 1 record predates. README gained one sentence in its two-stage loading paragraph.

### Gate

```bash
cd /Users/edwardburke/IdeaProjects/nexonix && sbt test 2>&1 | tee /tmp/sbt-test.log | grep -E "GEN MAP|surface losses|parse scope|host text|type leaves|PON CORPUS|CANONICAL|scenario in|forest runs|GenDrake runs|DomainAspect over|DracoAspect over|RuleAspect over|ActorAspect over|Uses over|CodecAspect over|Definition over|TypeForm over|Expression over|Element over|Formal over|Slot over|Refusal over|CO-DECLARATION|error|Failed|FAILED|^\[info\] Tests:"
```

Expected: 1362 tests, zero failed, every headline unchanged. Please paste the grep output. The commit and push blocks follow once it is green.

The journal is uncovered since your "Journal first" of November 30, and this session has compacted since, so I can write it before the commit if you want. The rehearsal is still in the session's temporary folder, and the tracker is untouched.

---

*(Context, not dialogue — before this message the app's next-step box asked “Did your full sbt gate pass with 1362 tests?” with the buttons “Gate passed”, “Journal first”, a tool call at source line 8555, outside the reply text and not an extract record. The message below is the open turn at the extract's boundary: it asked for this journal update, and its reply is outside the frozen prefix. The `DomainBuilder.canonical` increment had passed its direct run; Dev's gate had not run and nothing was committed.)*

**[Dev]** *2026-12-02T14:47:35.242Z; source line 8568; extract record 19*

Journal first

---

## Status

DEV PAUSED GITHUB #11 on December 1: the issue stays open and paused until Dev resumes it, no increment is to be recommended under it, and `genscala.FormalSpellingOf` stays preserved unaccepted. The stopping point is cb2e9d7, pushed, gate 1362 tests, baseline 1362 tests / 99 suites: the drake surface rendered and refused entirely by definitions; on the Scala side the type spelling, the two tables and the expression renderer as definitions, the rest of `DracoGenerator` and the drake parser hand-written and working. The work Dev turned to is a domain ontology for a message data transformation service on the framework as it stands. The reply's first question, what the source and target messages are, was DECLINED by Dev and withdrawn: the message domains are CUI, authored in a separate environment where DRACO is a read-only clone and a binary dependency, and nothing about them is asked for, described or recorded here; this repository supplies the dependency and takes its updates and fixes. Dev accepted (“Accepted, build it”) a CONSUMER REHEARSAL: a stand-in transform domain with no sensitive content, authored outside the repository in the session's temporary folder and taken through parse, generate, compile, load, validate and run against a jar of the compiled classes with the dependency jars separate. It worked end to end. Dev then corrected the form of the artifact — DRACO's external dependencies are declared by the service's own build, so a thin jar, and the request to run `sbt assembly` was withdrawn — and named the release, when Dev says it is ready, draco-0.1.0-beta.1; no release is prepared or accepted. A second pass added a generated actor, the composed ontology and a name the jar already holds (refused at two roots), and measured the run-time dependencies. Two findings in `DomainBuilder.load`: the same simple name on both sides of a transform must be spelled in full, the existing convention; and the list of DRACO's own eighteen domains existed only in test code. Dev accepted the fix for the second on December 2 (“Accepted, build it”). A compaction boundary falls directly after that message; the reply was written after it. Built and UNCOMMITTED at the chapter's close: `DomainBuilder.canonical` in `src/mods/scala/draco/DomainBuilder.scala`, read by `CanonicalScope` and `DomainLoadingTest`; no definition, generated file or behavior changed, no test added; no issue owns it and none was filed. Its direct run passed 1362 tests with every headline line identical to the direct run of cb2e9d7, and the rehearsal rerun read the list from the jar. DEV'S GATE HAD NOT RUN. The pause documentation of December 1 (record `git-record-2026-12-01-1434`) was handed over and not committed; it goes in one commit with this increment, whose record `git-record-2026-12-02-0934` is the message. Dev answered the gate question with “Journal first”, the open turn at the extract's boundary; its reply is not journaled here. The tracker is untouched; a comment on #11 recording the pause waits for Dev's word. Suite counts are the direct runs' less their discovery wrapper. The rehearsal is outside the repository and Dev has not said whether to keep it. EgoActor and scripts/inspect-type.scala observed only; activation and .dcon deferred; PON suspended; #11 paused.
