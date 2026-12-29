# Draco Dev Journal — Introduction

This journal documents the collaborative development of Draco, a self-describing domain-driven rule engine, across 182 chapters of development sessions between March 22 and December 28, 2026. An earlier session predating the journal (where initial companion object consistency work began) is referenced in Chapter 2 but was not captured. The sessions record Dev (the framework's creator) working with Claude and, in the latest chapters, Codex, capturing not just the code changes but the reasoning, missteps, and discoveries along the way. Chapters disclose where missing dialogue requires a factual summary instead.

## Journal Conventions

**October 26 integrity checkpoint:** The [retrieval audit](sources/codex-2026-10-22-to-26-audit.md)
preserves 42 completed Codex exchanges plus the open journal-recovery acceptance, covering
chapters 105–112. Original records survive both observed compactions. A separate three-record
Claude extract closes the prior handoff boundary. The journal includes the initial premature
handoff claim, Dev’s challenge and Codex’s correction; this repair’s final reply lies outside
the frozen prefix. Bounded recoverability does not establish completeness beyond that prefix.

**December 13 integrity checkpoint, the handoff and the dev branch:** Chapters 162–163 come from two Claude Code
sessions: chapter 162 closes `4589052c-8807-4bd1-b4e9-7cce48fb784c` from the open turn of chapter 161 through the
handoff (8a580b8, ccbe7ac), the session's last record; chapter 163 opens `a235244f-e210-44ed-85b7-14020818fc66`, the
session that received it, through Dev's decision for a `dev` branch. 11 records, 6 Dev-side (5 assertive, 1 responsive)
and 5 final replies, 5 completed exchanges and one open turn; no compaction boundary in either range; every record matched
on uuid, timestamp and text hash. See the [extract](sources/claude-2026-12-13-two-sessions-handoff-and-dev-branch.jsonl)
and [audit](sources/claude-2026-12-13-two-sessions-handoff-and-dev-branch-audit.md). Bounded recoverability does not
establish completeness beyond those prefixes.

**December 19 integrity checkpoint, the dreams layout discussion:** Chapters 164–166 continue session
`a235244f-e210-44ed-85b7-14020818fc66` from the open turn of chapter 163 (Dev's “Accept” of the `dev` branch, repeated as
record 1) through Dev's request that the discussion reach the journal before anything is built. 31 records, 16 Dev-side
(15 assertive, 1 responsive) and 15 final replies, 15 completed exchanges and one open turn; two compaction boundaries fall
in chapter 164's range with originals on both sides of each and no summary quoted; every record matched on uuid, timestamp
and text hash, and every quoted text checked verbatim against its chapter. Dev's typed messages are reproduced as typed,
spelling and spacing included. See the [extract](sources/claude-2026-12-13-to-19-dreams-discussion.jsonl) and
[audit](sources/claude-2026-12-13-to-19-dreams-discussion-audit.md). Bounded recoverability does not establish
completeness beyond that prefix.

**December 20 integrity checkpoint, the five dreams increments:** Chapters 167–169 continue session
`a235244f-e210-44ed-85b7-14020818fc66` from the open turn of chapter 166 (Dev's request that the discussion reach the journal,
repeated as record 1) through Dev's “Journal first” of December 20. 33 records, 17 Dev-side (11 assertive, 6 responsive) and 16
final replies, 16 completed exchanges and one open turn; six background task notifications in the range are user-role records
that are no message of Dev's and are excluded with the progress texts before them; one compaction boundary falls in chapter
169's range with originals on both sides and no summary quoted; every record matched on uuid, timestamp and text hash, and every
quoted text checked verbatim against its chapter. See the [extract](sources/claude-2026-12-19-to-20-dreams-increments.jsonl)
and [audit](sources/claude-2026-12-19-to-20-dreams-increments-audit.md). Bounded recoverability does not establish completeness
beyond that prefix.

**December 23 integrity checkpoint, the vocabulary reversal, the dictionary and dereference:** Chapters 170–172 continue session
`a235244f-e210-44ed-85b7-14020818fc66` from the open turn of chapter 169 (Dev's “Journal first” of December 20, repeated as record 1)
through Dev's “Journal first” of December 23. 27 records, 14 Dev-side (12 assertive, 2 responsive) and 13 final replies, 13 completed
exchanges and one open turn; two background task notifications in the range are user-role records that are no message of Dev's and
are excluded with the progress texts before them; one compaction boundary falls in chapter 171's range with originals on both sides
and no summary quoted; every record matched on uuid, timestamp and text hash, and every quoted text checked verbatim against its
chapter. Six of Dev's messages are typed corrections or principles — the preservation of the Generate path, the preference for
`Request` over `Command`, the `Latent` kept, the idempotent direction, the dictionary repair, devolution and its withdrawal for
dereference — reproduced as typed. See the [extract](sources/claude-2026-12-20-to-23-reversal-and-dictionary.jsonl) and
[audit](sources/claude-2026-12-20-to-23-reversal-and-dictionary-audit.md). Bounded recoverability does not establish completeness
beyond that prefix.

**December 28 integrity checkpoint, the bridge and the ownership of the supplied Problem rules:** Chapters 181–182 are written
from the original record of session `e921d899-2623-430e-a702-5e41ae5b0953`, from the open turn of chapter 180 (Dev's “Journal
first” of midday December 28, repeated as record 1) through Dev's “Journal first” of the evening of the same day. 17 records: 9
Dev-side (4 assertive, 5 responsive) and 8 final replies, 8 completed exchanges and the answer itself as the open turn. One
compaction boundary falls in the range, inside the bridge's build, with original records on both sides and no summary quoted.
Every record is matched on uuid, timestamp and text hash, and every quoted text is checked verbatim against its chapter by
script; see the [extract](sources/claude-2026-12-28-bridge-and-ownership.jsonl) and its
[audit](sources/claude-2026-12-28-bridge-and-ownership-audit.md). Three commits are covered: a32b8db, 738cbd3 and bd12a87. All
four of Dev's messages are button replies. Two replies carry a figure that was derived and never counted (the number of messages
Initialization's client sends, 183 and 184 where the counts are 175 and 176); both are reproduced as written with a note.
Nothing in the range describes the target service's message domains.

**December 28 integrity checkpoint, Initialization over flat definitions and the explicit verbs retired:** Chapters 179–180 are
written from the original record of session `e921d899-2623-430e-a702-5e41ae5b0953`, from the open turn of chapter 178 (Dev's
“Journal first” of the morning of December 28, repeated as record 1) through Dev's “Journal first” of midday the same day. 17
records, 9 Dev-side (4 assertive, 5 responsive) and 8 final replies: 8 completed exchanges and one open turn. Three background task
notifications and a local `/compact` command are user-role records that are no message of Dev's and are excluded with five progress
texts; two compaction boundaries fall in the range, one automatic and one Dev's own, with originals on both sides of each and no
summary quoted. All four of Dev's messages are button replies, their questions quoted in context notes. Every record was matched to
its source line on uuid, timestamp and text hash, and every quoted text checked verbatim against its chapter by script. See the
[bounded extract](sources/claude-2026-12-28-flat-definitions-and-verbs-retired.jsonl) and its
[audit](sources/claude-2026-12-28-flat-definitions-and-verbs-retired-audit.md). Nothing in the range describes the CUI message domains.

**December 28 integrity checkpoint, the handoff of December 23 and the Editor's rewiring:** Chapters 173–178 are written from THREE
original session records: the close of `a235244f-e210-44ed-85b7-14020818fc66` from the open turn of chapter 172 (Dev's “Journal first”
of December 23, repeated as record 1); `64e67897-301b-4e8c-a25f-18e37b38c490`, a continuation record of it that holds the handoff
exchange; and `e921d899-2623-430e-a702-5e41ae5b0953`, the session that received the handoff, through Dev's “Journal first” of
December 28. 49 records, 25 Dev-side (12 assertive, 13 responsive) and 24 final replies: 23 completed exchanges, one interrupted turn
(Dev's hand-off question, sent again ten seconds later without its doubled word), one reply to an automated event (a permission
grant) and one open turn. Four background task notifications, the permission grant, a local `/model` command and the carried copies
in the continuation record are user-role records that are no message of Dev's and are excluded with 51 progress texts; five
compaction boundaries fall in the range, each on the receipt of a paste, with originals on both sides and no summary quoted; every
record matched on uuid, timestamp and text hash, and every quoted text checked verbatim against its chapter. Seven of Dev's
assertive messages are button replies quoted with their questions; the pasted handoff prompt equals the reply that gave it character
for character. One figure in a reply is wrong as written and is reproduced with a note. See the
[extract](sources/claude-2026-12-23-to-28-three-sessions-rewiring.jsonl) and
[audit](sources/claude-2026-12-23-to-28-three-sessions-rewiring-audit.md). Bounded recoverability does not establish completeness
beyond those prefixes.

**December 13 integrity checkpoint, the release:** Chapter 161 continues the Claude Code session
`4589052c-8807-4bd1-b4e9-7cce48fb784c` from the open turn of chapter 160 through three commits (2e9cd3a, 8684d3e,
b20a359) and the release of v0.1.0-beta.1, from its original record: 18 records, 9 Dev-side (5 assertive, 4 responsive)
and 9 final replies, 8 completed exchanges, one reply answering an automated event and one open turn; no compaction
boundary in the range; every record matched on uuid, timestamp and text hash. See the
[extract](sources/claude-2026-12-13-session-continued.jsonl) and [audit](sources/claude-2026-12-13-session-continued-audit.md).
Bounded recoverability does not establish completeness beyond that prefix.

**December 13 integrity checkpoint:** Chapters 159–160 continue the Claude Code session
`4589052c-8807-4bd1-b4e9-7cce48fb784c` from the open turn of chapter 158 through three commits (ee6c7f7, 5060e5b,
c3e8e6a), from its original record: 19 records, 10 Dev-side (7 assertive, 3 responsive) and 9 final replies, 9
completed exchanges and one open turn; two compaction boundaries, originals on both sides of each; every record matched
on uuid, timestamp and text hash. Three of Dev's messages are typed: the correction on dreams and AI-assisted users, the
question of dreams or the beta first, and the decision. See the
[extract](sources/claude-2026-12-10-to-13-session-continued.jsonl) and [audit](sources/claude-2026-12-10-to-13-session-continued-audit.md).
Bounded recoverability does not establish completeness beyond that prefix.

**December 10 integrity checkpoint:** Chapters 157–158 continue the Claude Code session
`4589052c-8807-4bd1-b4e9-7cce48fb784c` from the open turn of chapter 156 through four commits (341f5e1, b33a47a,
9b020ff, e8ef07f), from its original record: 25 records, 13 Dev-side (7 assertive, 6 responsive) and 12 final replies, 12
completed exchanges and one open turn; two compaction boundaries, originals on both sides of each; every record matched
on uuid, timestamp and text hash. Two of Dev's messages are typed and change the recommendation. See the
[extract](sources/claude-2026-12-09-to-10-session-continued.jsonl) and [audit](sources/claude-2026-12-09-to-10-session-continued-audit.md).
Bounded recoverability does not establish completeness beyond that prefix.

**December 9 integrity checkpoint:** Chapter 156 continues the Claude Code session
`4589052c-8807-4bd1-b4e9-7cce48fb784c` from the open turn of chapter 155 through three commits (7b3c63f, 05a3717,
31b773a), from its original record: 17 records, 9 Dev-side (5 assertive, 4 responsive) and 8 final replies, 8 completed
exchanges, Dev's acceptance of this update the open turn; one compaction boundary with originals on both sides; every
record matched on uuid, timestamp and text hash. Extract and audit:
[claude-2026-12-07-to-09-session-continued](sources/claude-2026-12-07-to-09-session-continued-audit.md).

**December 7 integrity checkpoint:** Chapters 153–155 continue the Claude Code session
`4589052c-8807-4bd1-b4e9-7cce48fb784c` from the open turn of chapter 152 through seven commits (a106059,
a12e098, 89110f5, 30544b3, f9bd050, 971faa7, 9fb859f), from its original record: 41 records, 21 Dev-side
(10 assertive, 11 responsive) and 20 final replies, 20 completed exchanges, Dev's acceptance of the journal
update the open turn. Two compaction boundaries, originals on both sides of each; every record matched on
uuid, timestamp and text hash. One responsive record is not a message Dev wrote: the app's delivery of a
commit block Dev ran by an unintended click. Nothing in the range describes the service's message domains.
See the [extract](sources/claude-2026-12-03-to-07-session-continued.jsonl) and
[audit](sources/claude-2026-12-03-to-07-session-continued-audit.md).

**December 3 integrity checkpoint:** Chapters 149–152 run from the open turn of chapter 148 across TWO
session records — the close of the session chapters 128–148 cover (the gate for `DomainBuilder.canonical`,
the handoff Dev directed, commit e11cd12) and the new Claude Code session that received it (the packaged
jar reduced to `draco/` alone in four increments, the consuming build's dependency list measured) — from
their own records ([retrieval audit](sources/claude-2026-12-02-to-03-two-sessions-audit.md)): 39 records,
20 Dev messages and 19 final replies, 19 completed exchanges and one open turn, Dev's acceptance of this
journal update. Two compaction boundaries, one in each session, with originals on both sides of each;
every record was matched on uuid, timestamp and text hash against both frozen prefixes. Nothing in the
range describes the CUI message domains. Bounded recoverability does not establish completeness beyond
those prefixes.

**December 2 integrity checkpoint:** Chapters 147–148 continue the same session from the open turn of
chapter 146 — the expression renderer committed with chapter 146, the remainder of GitHub #11
estimated, the issue paused by Dev, and DRACO as a binary dependency for work done elsewhere, through
the direct run of `DomainBuilder.canonical` — from its own record
([retrieval audit](sources/claude-2026-11-30-to-12-02-session-2-continued-audit.md)): 19 records, 10 Dev
messages and 9 final replies, 9 completed exchanges and one open turn — Dev's sixth "Journal
first", asked before the gate. One compaction boundary is observed, directly after a Dev message;
original messages survive on both sides and no summary supplies a quotation. Nothing in the range
describes the target service's messages, which are CUI and are not recorded in this repository. The
session was still open when the extract was frozen, so the reply to the open turn is not journaled.

**November 30 integrity checkpoint:** Chapter 146 continues the same session from the open turn of
chapter 145 — the symbol table committed with chapters 143–145, then the Scala expression renderer
as the definition `genscala.ValueSpellingOf` through Dev's gate — from its own record
([retrieval audit](sources/claude-2026-11-29-to-30-session-2-continued-audit.md)): 9 records, 5 Dev
messages and 4 final replies, 4 completed exchanges and one open turn — Dev's fifth "Journal
first", asked after the gate and before the commit. Two compaction boundaries are observed, each
directly after a Dev message; original messages survive on both sides and no summary supplies a
quotation. The session was still open when the extract was frozen, so the reply to the open turn
is not journaled.

**November 29 integrity checkpoint:** Chapters 143–145 continue the same session from the open turn
of chapter 142 — the formals check committed with chapters 140–142, then, after a rest of two weeks,
four increments under GitHub #11 on the Scala side (the string-era brace rewrite removed, the
type-form renderer as `genscala.TypeSpellingOf` after a first name that was not unique, the
precedence table and the symbol table as definitions) — from its own record
([retrieval audit](sources/claude-2026-11-15-to-29-session-2-continued-audit.md)): 31 records, 16 Dev
messages and 15 final replies, 15 completed exchanges and one open turn — Dev's fourth "Journal
first", asked after the gate of the fourth increment and before its commit. Two compaction
boundaries are observed, each directly after a Dev message; original messages survive on both sides
and no summary supplies a quotation. The session was still open when the extract was frozen, so the
reply to the open turn is not journaled.

**November 15 integrity checkpoint:** Chapters 140–142 continue the same session from the open turn
of chapter 139 through five more increments under GitHub #11 — the element refusals as data (a kind
with no keyword, a block carrying a value outside its body, a value outside the tree language, with
Dracon's `keys` and `compact` between them) and the check on a method's formals as a core
definition — from its own record
([retrieval audit](sources/claude-2026-11-14-to-15-session-2-continued-audit.md)): 31 records, 16 Dev
messages and 15 final replies, 15 completed exchanges and one open turn — Dev's third "Journal
first", asked before the gate of the fifth increment was run. One compaction boundary is observed,
directly after a Dev message; original messages survive on both sides and no summary supplies a
quotation. The session was still open when the extract was frozen, so the reply to the open turn
is not journaled.

**November 14 integrity checkpoint, second update:** Chapters 137–139 continue the same session from
the open turn of chapter 136 through three more increments under GitHub #11 — a method's formals
declared on TypeElement, the element refusals made once ahead of rendering, and drake's failure form
as data — from its own record
([retrieval audit](sources/claude-2026-11-14-session-2-continued-audit.md)): 21 records, 11 Dev
messages and 10 final replies, 10 completed exchanges and one open turn — Dev's second "Journal
first", asked before the third increment's commit. Two compaction boundaries are observed, each
directly after a Dev message; original messages survive on both sides of each and no summary
supplies a quotation. The session was still open when the extract was frozen, so the reply to the
open turn is not journaled.

**November 14 integrity checkpoint:** Chapters 134–136 continue the same session from the open turn
of chapter 133 through three more increments under GitHub #11 — the reference renderers removed, the
formal spelling and the value-type slot rule as definitions — from its own record
([retrieval audit](sources/claude-2026-11-13-to-14-session-2-continued-audit.md)): 23 records, 12 Dev
messages and 11 final replies, 11 completed exchanges and one open turn — Dev's "Journal first",
answering a recommendation that is therefore not accepted. Three compaction boundaries are observed,
each directly after a Dev message; original messages survive on both sides of each and no summary
supplies a quotation. The session was still open when the extract was frozen, so the reply to the
open turn is not journaled.

**November 13 integrity checkpoint:** Chapters 130–133 continue the same session from the open turn
of chapter 129 through the renderer thread under GitHub #11, from its own record
([retrieval audit](sources/claude-2026-11-10-to-13-session-2-continued-audit.md)): 55 records, 28 Dev
messages (three of them local-command records) and 27 final replies, 27 completed exchanges and one
open turn — Dev's question about this update, asked before the commit of the element renderer. Five
compaction boundaries are observed, each directly after a Dev message; original messages survive on
both sides of each and no summary supplies a quotation. The session was still open when the extract
was frozen, so the reply to the open turn is not journaled.

**November 10 integrity checkpoint, second update:** Chapters 128–129 cover the session that wrote
chapters 113–127 and then resumed development, from its own record
([retrieval audit](sources/claude-2026-11-10-session-2-audit.md)): 19 records, 10 Dev messages and
9 final replies, 9 completed exchanges and one open turn — Dev's request for this update, made before
the commit of the increment in progress, after Dev noticed the session had been compacted. Two
compaction boundaries are observed, each directly after a Dev message; original messages survive on
both sides of each and no summary supplies a quotation. The session was still open when the extract
was frozen, so the reply to the open turn is not journaled.

**November 10 integrity checkpoint:** Chapters 113–127 were written in one pass on November 10
from four sources: three Claude Code session records
([October 26 – November 3](sources/claude-2026-10-26-to-11-03-audit.md),
[November 3–6](sources/claude-2026-11-03-to-06-audit.md),
[November 7–10](sources/claude-2026-11-07-to-10-audit.md)) and the
[Codex rollouts of November 4–5](sources/codex-2026-11-04-to-05-audit.md). Together they hold
231 records: 116 Dev messages, one pasted attachment, one interrupt marker and 113 final replies,
with 113 completed exchanges. Twenty-three distinct compaction boundaries are observed across the three
Claude records (one is carried into the next record) and original messages survive on both sides of each; no compaction summary
supplies a quotation. Chapter 121 preserves a correction: the Codex session's first reply asked
Dev what to correct, where the November 6 handoff said it had not asked. Where one of Dev's short
answers was a button reply, the chapter gives the question it answered in a context note.

**September 30 integrity checkpoint:** The [retrieval audit](sources/codex-2026-09-23-to-30-audit.md)
preserves source times and order for 26 complete written exchanges plus the open audit
request: five exchanges check chapter 83 and 21 feed chapters 84-87. Original message
records survive both observed compactions. This establishes recoverability for this
bounded sequence, not completeness of the entire task. Compaction summaries cannot
support quotations; missing originals require an explicit gap or labeled narrative.

The canonical chapter format is a near-verbatim transcript:

- **Assertive Dev prompts** — prompts in which Dev directs, questions, decides, or corrects — are transcribed verbatim, labeled **[Dev]**.
- **Model responses** to those prompts are transcribed near-verbatim, labeled **[Claude]** or **[Codex]** according to the source agent (earlier chapters use **Dev:** / **Draco:**; the content contract is the same). Record the model variant only when known from the source; do not infer it.
- **Responsive prompts** — Dev pasting back the results of commands or actions the model asked Dev to execute (`sbt test` output, tool runs) — are *not* transcribed as prompts. They are summarized and folded into the model's preceding response as an italic parenthetical, e.g. *(Delegated action — Dev ran `sbt test`: all 195 pass.)*
- Each chapter opens with a header block (**Session date**, **Topic**) and closes with a **Status** section (corpus counts, test counts, queued follow-ups).
- Exchanges are separated by `---` rules; code, tool output, and file content appear in fenced code blocks.

Chapter 15 documents the original transcription methodology (session data as source of truth, self-propagating format). Journal maintenance was subsequently assigned outside development sessions to protect that format. On September 23, 2026, Dev explicitly authorized both Claude Code and Codex to maintain the journal and shared project documentation during development and bidirectional handoffs; Cowork is no longer required as an intermediary. The source and format requirements remain unchanged. The shared protocol lives in DRACO.md, section 7, and DEVELOPMENT_HANDOFF.md records the current checkpoint and uncovered history.

Use available session evidence for dialogue, preserving which agent spoke. Project files, git records and diffs may support an explicitly labeled factual summary where transcripts are missing, but must not be turned into invented quotations. Mark gaps rather than silently bridging them. New chapters retain Session date, Topic and closing Status; update this introduction's index and coverage when adding them. A documentation-sync marker advances only after those chapters have actually been reviewed against DRACO.md and README.md.

A note on provenance: chapters 1–21 are original in-session transcripts; chapters 37–58 were rebuilt to the canonical format from recorded session data in July 2026; chapters 59–60 were rewritten in-session the same way. Chapters 22–36 remain in their original summary form — their session data had already been purged by Claude Code's retention window before the rebuild, and the journal does not fabricate dialogue it cannot source.

## Development Trajectory

### Where It Started

When the first session began, Draco already had a working type hierarchy, a RETE-based rule engine (via Evrete), Pekko actors, and Circe JSON serialization. But the framework was fragile in ways that weren't yet visible. Companion objects used plain `val` for fields that crossed object boundaries, a timebomb hidden by Scala 2's `DelayedInit` trait. The Generator could produce basic Scala source from type definitions but had never been tested against its own output. Three separate definition types — `DomainDefinition`, `RuleDefinition`, `ActorDefinition` — each carried their own structure, creating asymmetry in what was meant to be a symmetric system.

### The Arc in Six Movements

**Foundations (Chapters 1–18, March 22–31).** The structural root (`Extensible`/`Specifically`), actors as thin membranes over rules, the `lazy val` discipline against `DelayedInit`, codec generation, and the culminating unification of all three definition types into a single `TypeDefinition`. JSON files became the single source of truth, with generated Scala loading definitions from the classpath. The first alpha shipped (Chapter 17).

**Self-closure and the reference frames (Chapters 19–23, April 9–29).** `Holon[T]` and `Transform[S,T]` were born alongside the RuntimeCompiler — generate→compile→load→verify in a single test run. The `draco-gen` CLI gave the agent sub-second iteration. Four nested reference-frame domains (Egocentric through Galactocentric under Cosmocentric) exercised transform domains, and the Holon-vs-Primal axis distinction (perspective vs value) reclassified the whole vocabulary.

**The TypeDefinition consolidation (Chapters 24–31, May 4–13).** Aspect blocks (`DracoAspect`/`DomainAspect`/`RuleAspect`/`ActorAspect`) replaced filename-suffix aspects; all 114+ JSONs migrated. The four `*Instance` marker traits were deleted, then `Extensible` itself — DracoType became the sole root, with every instance carrying its own `typeDefinition`. An alphabetical canonicalization sweep made the entire `draco` package byte-equivalent to Generator output, and `Transform` split into `TypeTransform`/`DomainTransform`.

**Process and the endogenous pivot (Chapters 32–39, May 13–29).** The backlog moved from memory-file state to GitHub Issues; roadmap issues formalized the Haskell port, Generator[L], Maven Central, and Orion. The strategic redirect: deprioritize the pedagogically opaque reference frames in favor of draco-endogenous usability. `src/mods/` arrived as the third source tier — the permanent home for "draco-on-top-of-draco" (and eventually Dreams/Orion). JSON was formalized as the normative definition surface, and `comparisonOnlyExcluded` reached empty: no hand-customized type declarations remained.

**The World example domains (Chapters 40–50, June 1–24).** `DomainBuilder` and the two-track build model opened the movement; the missing TransformBuilder fixture became a whole example world of message domains (Aerial/Terrestrial/Marine/Ethereal under `World`). The Evrete Environment emerged as the rule↔ActorRef seam keeping generated rules Pekko-agnostic. Draco's founding thesis crystallized — *a transform is correct iff it preserves meaning* — and became a passing assertion when an Aerial `Position` crossed to a Terrestrial `Location` through the `Observable` world-fact with WGS84 geodesy. The reference frames were deleted wholesale; actor emission folded into the Generator via the `setupAction`/`messageAction`/`signalAction` model; `Assembly` made actor topology pure data.

**DRAKE and self-hosting (Chapters 51–77, June 25 onward).** Draco's native definition language was named — DRAKE, "domain rules actor knowledge engine" — with JSON remaining canonical and `.drake` the human-authoring surface. The metamodel was authored in DRAKE, aspect-head grammar settled, YAML retired entirely, `CodecAspect` became the fifth aspect, and every codec under `src/main` now derives from JSON — no hand-authored codec strings remain. The corpus buildout (60 `.drake` files against 63 JSONs) surfaced a genuinely missing metamodel piece (`Local`/`loc`) and the deepest methodological lesson of the journal: round-trip tests preserve mis-modeling; validating a model requires a second, more opinionated projection that rejects what the lax one tolerates.

### The Breakthroughs

Selected moments that shifted the framework's trajectory:

**Extensible and Specifically** (Chapter 1). A non-parameterized structural root with Generator-substituted type parameters, and its dual for deferred specialization — generalization and specialization expressed structurally, without the language fighting back.

**Actors as thin membranes** (Chapter 1). Rules handle all logic within a domain; actors are merely the membrane between domains — `session.insert(msg); session.fire(); Behaviors.same`. The rule engine and actor system became one integrated design.

**The DelayedInit reckoning** (Chapters 2, 6). A single NPE uncovered a systemic minefield: every `val` in an `extends App` companion must be `lazy val`. The four-layer bug hunt in Chapter 6 showed how self-referential systems hide bugs behind other bugs.

**TypeDefinition unification** (Chapter 14). Dissolving the three definition types into one exposed circular initialization in factory defaults and produced a general rule: factory defaults for types that participate in self-description must be deferred.

**JSON as single source of truth** (Chapters 10–11, formalized 37–38). Classpath JSON became canonical; by Chapter 38 this was a fix-direction principle — when JSON and Scala disagree, fix the JSON and regenerate.

**Holon vs Primal** (Chapter 23). Perspective and value are orthogonal axes — a reclassification that became a permanent design rule.

**Aspect blocks and the Haskell test** (Chapter 24). Four keyed aspects in one TypeDefinition, admitted by a durable criterion: a field belongs in the language-neutral model only if it would survive a Haskell projection. Chapter 55 sharpened it — a field earns canon-membership only if non-derivable *and* consumed by a cross-language backend.

**DracoType as sole root** (Chapters 28, 30). The `*Instance` triad deleted, then Extensible itself — every draco instance carries its own `typeDefinition`, and the whole package became generator-canonical.

**The Environment seam** (Chapter 42). Rules reach ActorRefs by role-name through the Evrete Environment — generated rules stay completely Pekko-agnostic while still emitting sends.

**"Preserves meaning" as a passing assertion** (Chapters 44, 46). The founding thesis — a transform is correct iff it preserves meaning — made checkable: lat/lon recovered to <1e-6 through the canonical frame.

**The latent/actual split** (Chapter 54). Everything DRAKE authors is latent (definition-plane) by construction; Evrete firing and Pekko delivery are actual (execution-plane). The ontology became a working decision rule.

**All codecs derive** (Chapter 57). No hand-authored codec strings anywhere in `src/main` — the Chapter 55 thesis ("a custom codec is a derivation gap") proved by construction.

**Specification vs recognizer** (Chapter 60). Stating what should be there is a specification; catching what isn't requires a recognizer run over the whole population. Round-trips preserve mis-modeling; only an opinionated second projection (DRAKE, Haskell) rejects it.

**Lazy by default, `now` to override** (Chapter 78). Dev's question — "What if lazy evaluation was the drake default?" — settled as Haskell's call-by-need: every binding and parameter evaluated at most once and never if unused, `now` the strictness annotation on the element. The Scala target renders it as `lazy val` and by-name parameters bound once by a prelude, and the first two steps landing showed where the target binds the signature instead: a host method met (`equals`, `Map`'s operations, `main`) or a method used as a function value must be `now`. It came out of `ifThenElse` as dispatch on `Presence` — a conditional that needs no conditional, and terminates a recursion only because its branches are lazy.

**Every host head a drake form** (Chapters 79–80). Dev's reading of one slot in Dictionary — the parser had carried `{K, V1}` as a `Map` application the surface never wrote — became a sweep of every host name standing where drake had a form or could be given one: the collection brackets carried as themselves, `Presence` for the host's option, a consumer of M for an actor's reference, functions for a rule's hooks, `[T]` for the lazy sequence, a trailing `+` for the mutable collections, and a type form for a foreign parent, each with its host spelling produced in exactly one function of the Scala target and the host named nowhere in the definition. The empty package came out of it with a meaning of its own: not "foreign" but the nameless domain, draco's default package, whose identity is the empty path.

### Where It's Heading

- **Definition-backed generation** — the earlier Generator[L] direction now has `draco.Generator(T)`, the peer GenDrake and GenScala transform domains, and the handwritten engine renamed DracoGenerator. GenDrake runs through rules; its complete domain section is definition-backed as of chapter 82, while the other aspect sections remain handwritten. A second target remains a validation direction, not a completed implementation or a newly authorized next task.

- **DRAKE** — the definition Source, with JSON its normative runtime/bootstrap carrier. The parser and emitter round-trip the measured corpus; chapter 81 adds infix/lambda trees and minimal parentheses, retires conditional nodes in favor of ifThenElse and introduces bracket as a symbol. No corpus expression-form loss remains; ActorAspect's known type-form discrepancy remains. This does not claim general codec-aspect round-trip coverage or completion of the authoring path.

- **Dreams** — the user development layer (Domain Rules Editor Actor Message Service), second layer of the three-layer charter stated in Chapter 40: draco → Dreams → Orion. `src/mods` hosts its early stand-ins (`DomainBuilder`, and eventually TransformBuilder — whose `validate` is exactly "does meaning survive the change of representation"). Chapters 165–166 (December 15–19) settle its layout conceptually, on Dev's words and with nothing authored: `draco.dreams.Dreams` holds the commands and the answers; `create` establishes a type name and `update` supplies drake sections; every outcome is Accepted or Denied with Problems; Problem rules are owned by the target ontology, draco's five applying until a bridge rule; `delete` hides the archive files by a leading dot; the User actor, distinct from the acting user, owns persistence. Chapters 167–169 (December 19–20) build the Dreams side of it in five gated increments — the command vocabulary, the answers, the held fact and four command rules, the application of a command to the held ontology by its own `proposal` (a `create` writing the type in its initial form, complete, on Dev's Source-and-Target point), and the fifth rule over the parser's refusal as data — with nothing reading them yet. Chapters 170–172 (December 20–23) reverse the vocabulary on Dev's corrections: the old user and editor families stand (`Request` the head, `Response` and `Actual` the one answer with Accepted and Denied as outcomes, the Generate path preserved), `Latent` is kept as a name skeleton or one type's sections and read idempotently by the Editor against the held ontology, a member absent from a domain's `Latent` is dereferenced, a domain is never dereferenced automatically and an explicit form is deferred indefinitely; the Dreams-package types of December 19 become scaffolding to retire, and `DomainDictionary` returns as the type the ontology holds (f3448b6); the Editor's rewiring on the `Latent` reading follows. Chapters 173–178 (December 23–28) hand the work to a new session and build that rewiring in five gated increments: the application globals moved from the scaffolding `Command` onto `user.Request` (beca13b); `Latent` a concrete request reading the held ontology by the five accepted cases, `Create` and `Update` deriving `Request` directly (cf1fb73); the parser's refusal as data on a `Latent` and `editor.LatentMalformed`, the Editor's one command rule for the reading (04b0c1e); the Dreams-package scaffolding of December 19 retired, fourteen trios, with the spellings it forced (ceab043); and Initialization sending `Latent`s, a skeleton per canonical domain and then one whole-surface `Latent` per definition, 182 messages the Editor accepts as it stands (ce83a34). A gate that failed once on a fixed wait in an example actor test is answered by a bounded wait in the six tests of that shape (83696c4). Chapters 179–180 (December 28) close step (4): Initialization takes the canonical definitions as one flat list and reads the domains from them, the user `Create` out of the client (962cd34); then the explicit verbs `Create`, `Read`, `Update` and `Delete` and the four Held/Unheld rules are deleted, a request being a `Latent` or a `Generate`, the Editor registering eight rules and `User` listing four members (795c597). Chapters 181–182 (December 28) open step (5) with Dev's design of December 18–19: the bridge — an abstract mark `draco.dreams.user.Bridge`, the Editor's factory taking a target's own Problem rules as definition-and-executable pairs, and a message judged by them instead of draco's rules once the accepted ontology holds a definition deriving the mark (738cbd3) — and the ownership of those pairs, `draco.dreams.editor.ProblemRuleUnowned` denying a bridge until every supplied rule is held as a rule and a dereference of one afterwards (bd12a87). The User actor owning persistence follows.

- **Orion** — the outer system-of-systems runtime (roadmap issue #23), owner of actor multiplicity, wiring automation, and the deferred `MessageDomain` concept.

- **Primes / PON** — combinatorial induction over Prime Ordinal Notation as "draco in draco," the proving ground for DRAKE and the disciplined Monadic register.

The recurring theme across the journal is that self-description creates complexity: a type system closed over itself means every change to a foundational type can create circular dependencies, initialization-order bugs, and shadowing issues. The `lazy val` discipline, deferred factory defaults, classpath loading, the Haskell test, and finally DRAKE-as-recognizer are all engineering responses to the same mathematical property. The framework is learning to describe itself without tripping over its own reflection.

**Status at Chapter 99:** Dev has committed and pushed b17ddb8 after a verified **835 tests / 58 suites**. Explicit Generate, Dracon capabilities and core trees, owner-declared payload codecs, structured method formals, and ontology-scoped resolution have landed. Bootstrap files remain qualified. The two-stage bootstrap-loader proposal is unaccepted; type-level formal/actual separation, activation and .dcon migration remain unaccepted or deferred. The [retrieval audit](sources/codex-2026-10-15-to-21-audit.md) preserves 35 complete exchanges plus the open handoff request, checks originals on both sides of three compactions, and separately recovers the prior Claude closing reply. This documentation pass is prepared for either Codex or Claude Code; its final reply lies outside the frozen transcript boundary.

**Status at Chapter 94:** the editing interface is Dev's CRUD reading — User defines the requests, Editor the responses — as a `Request` family of four verbs over the abstract `Latent` shape (Create, Update, Read, Delete), each refusing the other's case, answered through the abstract `Response` that `Actual` derives so the dependency runs Editor → User only; the grown ontology reaches a caller through a consumer on the Editor's factory; `draco.dreams.Initialization` is draco acting as its own first User, ordering the canonical domains from their own definitions from an empty ontology, and its first run aligned `SelfDeclaration` to name and package; the Editor's judgment is four Editor-domain rules over an `Accepted` fact, every request knowing what it proposes, the actor a membrane, and codec eligibility transitive. Dev verified 768 tests / 54 suites at `78bff9d` with every headline unchanged. Open in discussion: generation's first design point (`Generate` naming a held domain and a transform domain, answered with Emissions); queued after it, activation; later, inferred derivation.

**Status at Chapter 93:** the cross-domain structure is the domain ontology (`DomainOntology`), built from domains and their relationships, with derivation its first explicit relationship and `Uniqueness` its integrity rule; `Latent` and `Actual` operate on domains and the `Editor` actor holds draco's own innate ontology, validating every candidate against the whole ontology that would result; Dev verified 733 tests / 53 suites at `efa9085`, with 105 draco + 10 mods in parse scope, one surface loss across 115 types and GenDrake 103 of 103. Queued: the endogenous initialization client, then generation and activation; later, inferred derivation.

**Status at Chapter 83:** shared Claude Code/Codex journal and documentation maintenance is explicitly authorized, with a bidirectional protocol in DRACO.md and a tracked DEVELOPMENT_HANDOFF.md checkpoint. Chapters 81-83 reconcile the range after chapter 80, disclosing transcript limits. This documentation increment is uncommitted at its close; no new runtime test is claimed and no next feature is authorized.

**Status at Chapter 82:** Text serves Nominal and the generator's text types; DomainAspectText/DomainAspectOf render the complete domain section on the live Drake path, with superDomain still owned by DracoAspect. Dev verified 652 tests / 46 suites, then committed and pushed `7de07ba`. Scope 101 draco + 10 mods, 111 measured, one surface loss, GenDrake 99/99, complete domain sections 101 with one parameterized, none skipped. Other aspects and type-parameter spelling retain handwritten support.

**Status at Chapter 81:** infix/lambda trees, minimal parentheses, ifThenElse in place of conditional nodes and bracket as a declared symbol. The source records 626 passing tests after a two-failure SourceContract correction; its bracket tail hands off an expected 627/44 without a pasted full-run reply. Git establishes `8e59cbe`; the later successor's full gate is recorded in chapter 82. Historical counts below remain unchanged.

**Status at Chapter 80:** every host head in the corpus has a drake form — the collection brackets carried as themselves with mutable versions `[T]+` / `{T}+` / `{K, V}+`, `Presence` on the loader path, an actor's peer as `(M -> Unit)`, a rule's hooks as functions, `[T]` the lazy sequence, a foreign parent a type form in `derivation: [Json]` — and the empty package is the nameless domain, draco's default package, anchored by `src/main/resources/.drake` and `.json`; `ifThenElse` is the second dyn on `Presence`, a Boolean reaching it through `guard`; six declared symbols (`join`, `presence`, `progression`, `cons`, `add`, `guard`) are where a definition meets a host boundary; 624 tests / 44 suites at `5fd801d`, 98 types in scope / 108 measured, GenDrake 96 of 96, losses 5, GEN MAP 28/20. Remaining host residue: the leaves (`String`, `Int`, `Json`, `URI`, the evrete and pekko types) and DefinitionPath's two lambda-internal conditionals (#61). Queued: the parser for lambdas and infix (three de-treed rule conditions wait on it), the symbol names Dev may rename, the abstract-types-and-codecs question, `DomainAspect`.

**Status at Chapter 79:** lazy by default is complete in four steps (body bindings, method parameters, factory parameters, the actor-minting factory), `now` marking the 8 places the host binds a signature; the carrier began shedding host heads — collection sugar as node keys `[]`/`{}`, Option as `Presence` through the `presence` symbol and `fold`; an actor's reference decided as a consumer of M; 623 tests / 44 suites at `20778f3`, the ActorRef form built and awaiting its run. Queued: Consumer, LazyList, the Java lists, the leaves, the parked `ifThenElse` bridge.

**Status at Chapter 78:** the call syntax `f(a, b)` landed and the `parameters`/`par` call form retired; the JSON corpus is re-canonicalized from the drake after every parser step; `valueType` and `typeParameters` are JSON nodes and the parser trees the four type forms everywhere the surface spells them (the Morphic arrow right-associative, Haskell's, after Dev's correction); `Presence(T)`/`Present`/`Absent` are `draco.drake`'s first members with `fold` as dispatch — the first parameterized sealed family, codec-less by rule; evaluation is lazy by default with `now` to override, body bindings and method parameters done, factory parameters next; 622 tests / 44 suites at `c60a9ed`, 98 types in scope / 108 measured, GenDrake 96 of 96, losses 5. Queued: lazy step 3, `ifThenElse` as the second dyn on Presence, the abstract-types-and-codecs question Dev raised, `DomainAspect`.

**Status at Chapter 77:** the realignment increment landed (`Emission` up, the transform-domain correction, `++` as the first treed operator, `DomainLine`/`DomainLineOf` — GenDrake now 93 of 93); the DelayedInit rule bit its own engine (an eager `val` in `DracoGenerator extends App`, eleven tests down, now in DRACO.md); `Presence(T)` arrived as drake's Option; the definition-language principle was restated ("even if it looks like `if`…"); the four fundamental type forms — Atomic, Objective, Morphic — were settled with typeParameters heading toward trees; and the result convention closed the session at 605/43 across six commits. Chapter 76's session had closed with the CHANGELOG consolidation (all 18 commits already carried entries — the trigger rule holding).

**Status at Chapter 73:** #44 closed — drake round-trips, 16 owned loss fields; the DefinitionPath track landed (#37 closed); type parameters became identity-bearing; #62 filed under the new Dev-approval rule; the documentation overhaul rewrote DRACO.md, README, GETTING_STARTED_TARGET_*, and CHANGELOG; and **v2.0.0-alpha.6 shipped** through a repaired release workflow that now refuses to publish a version-mismatched jar. Beta is gated on five deferred metamodel decisions, #51 first among them. Suite at 525/525.

---

## Chapters

### [Chapter 1 — Extensible, Specifically, Actors as Membranes, Pipeline Validation](draco-dev-chapter-01.md)

The most architecturally significant early session. Created `Extensible` (non-parameterized structural root) and `Specifically[T]` (deferred specialization). Defined actors as thin membranes with all logic in rules. Validated the full Alpha-to-DataModel-to-Bravo pipeline end-to-end. Introduced Orion and the five ION patterns.

### [Chapter 2 — lazy val Normalization, DelayedInit Discovery, Generator Pre-Requisites](draco-dev-chapter-02.md)

The session that uncovered the `DelayedInit` timebomb. A `NullPointerException` in a rule companion led to a sweep of all 28+ companion objects, changing `val` to `lazy val` for every cross-object field. Established the foundational rule and identified Generator pre-requisites. Introduced language-neutral naming (`typeGlobal`, `globalElements`).

### [Chapter 3 — Generator Renames, Factory Semantics, Transform Domain Cleanup](draco-dev-chapter-03.md)

Implemented the three Generator pre-requisites from Chapter 2. Established `Factory.Null` semantics, cleaned up the transform domains (Alpha, DataModel, Bravo, Charlie, Delta), and designed the multi-type generation approach with topological sorting via `moduleOrder`.

### [Chapter 4 — Multi-Type File Generation, JSON Embedding Plan](draco-dev-chapter-04.md)

Implemented multi-type generation for sealed hierarchies like `TypeElement`. Discovered a subtlety: `sealed` is driven by the `modules` field, not by annotation. Proposed replacing composed factory-call literals with embedded JSON strings, and discovered a pre-existing `RuleDefinition` decoder bug.

### [Chapter 5 — JSON Embedding, Confidence Assessment, Generator Roadmap](draco-dev-chapter-05.md)

Replaced five literal-composition methods with two JSON-embedding helpers. A candid confidence assessment recommended against replacing hand-written framework types with Generator output, identifying the gaps that needed closing first. Established the natural sequence: consistency, imports, codecs, rules auto-generation.

### [Chapter 6 — Generator Consistency, Four-Layer Bug Hunt, Rule Imports](draco-dev-chapter-06.md)

The deepest early debugging session. Four layers of bugs peeled back one by one — `implicit lazy val` for codecs, `private lazy val` for rule fields, the `RuleDefinition` decoder reading the wrong JSON field, and missing imports in generated rule source. Corrected the `lazy val` rule and wrote the first `README.md`.

### [Chapter 7 — Codec Generation Planning](draco-dev-chapter-07.md)

A design-only session. Specified the three codec patterns in full detail, formalized elision rules (driven by factory parameter defaults), and noted the tension between elision and factory defaults.

### [Chapter 8 — Codec Generation Implementation, DomainDefinition Design](draco-dev-chapter-08.md)

Implemented all three codec generation patterns: simple field-based, discriminated union with `kind` dispatch, and `Codec.sub` wiring. Discovered that pattern detection order matters for intermediate sealed traits. Designed `DomainDefinition` with morphism semantics — source equals sink means endomorphism (Update), source differs from sink means Transform.

### [Chapter 9 — DomainDefinition, Domain\[T,U\] Experiment, TypeName Redesigns](draco-dev-chapter-09.md)

Created `DomainDefinition` across 18+ files, replacing the lightweight `DomainName`. A `Domain[T,U]` experiment failed against Scala's mixin requirements. Fixed `Actor.apply`, added `ActorDefinition` codecs, and redesigned `TypeName` with role-specific paths.

### [Chapter 10 — Logging, NaturalActor Fix, Triadic Symmetry, Aspect Naming](draco-dev-chapter-10.md)

Suppressed SLF4J/Pekko logging noise. Diagnosed and fixed the `NaturalActor` — `Actor.apply` was creating a no-op behavior, ignoring the custom `receive`. Made the triadic symmetry decision and introduced aspect-based naming conventions. Established JSON as the single source of truth.

### [Chapter 11 — TypeDefinition.load, typeParameters, JSON Definition Files](draco-dev-chapter-11.md)

The session where JSON-first generation came alive. `TypeDefinition.load` replaced inline embedding with classpath loading. Solved bootstrap recursion with `override lazy val`. Added `typeParameters` to `TypeName`. Created 10+ JSON definition files and the first successful generate-from-JSON tests.

### [Chapter 12 — Session Persistence, Journal Self-Propagation](draco-dev-chapter-12.md)

A brief session exploring session data persistence. Notable for the temporal self-reference: instructions from a later session bootstrapped this session's journal transcription, establishing the self-propagating pattern used for subsequent chapters.

### [Chapter 13 — Complete JSON Definitions, Generated Test Infrastructure](draco-dev-chapter-13.md)

Completed all remaining JSON definition files across the full type hierarchy. Built the test infrastructure for generated output (`src/generated/scala/draco/*.scala.generated` with diff comments). Reached 28 passing Generate tests. Documented the Generator evolution plan toward `Generator[L]`.

### [Chapter 14 — TypeDefinition Unification](draco-dev-chapter-14.md)

The culminating session of the foundations arc. Dissolved `DomainDefinition`, `RuleDefinition`, and `ActorDefinition` into a single unified `TypeDefinition`. Discovered and solved circular initialization in factory defaults. Collapsed the Generator from five overloads to two with detection-based dispatch. Established the DRACO.md symlink convention and the dev journal structure.

### [Chapter 15 — Journal Creation Methodology](draco-dev-chapter-15.md)

A meta-chapter documenting how the dev journal itself was built: using `/resume` to re-enter past sessions, a fixed self-propagating transcription prompt, and cross-reference correction. Describes the three properties that make the process work — session data as source of truth, self-propagating format, and the model as its own witness.

### [Chapter 16 — Update All Domains to New Conventions](draco-dev-chapter-16.md)

Flat packages (removed `rules/`, `actor/`, `unit/` subdirectories), aspect naming (`.rule.json`, `.actor.json`), empty JSON files populated, 9 Base element JSONs created, all 8 domain Scala sources standardized. Established domain discovery convention — JSON for domains contains only type identity; Generator discovers contents by scanning.

### [Chapter 17 — Alpha Release: CLI, REPL\[L\], sbt-assembly, GitHub Release](draco-dev-chapter-17.md)

Fixed override lazy val bug in 8 domain anonymous classes. Created CLI (object-only entry point) and REPL[L] (language-parameterized evaluator). Introduced `isObjectOnly` and `hasExplicitMain` in Generator. Published v2.0.0-alpha.1 to GitHub with fat JAR.

### [Chapter 18 — Generator Owns Type Loading, Rule/Actor Auto-Suffix](draco-dev-chapter-18.md)

Identified Int vs Integer bug in RemoveCompositeNumbers. Eliminated inline JSON duplication — rules load from classpath via Generator.loadRuleType. Moved all type loading from TypeDefinition.load to Generator. Established auto-suffix convention: Generator appends "Rule"/"Actor" from aspect naming. Began prime gap rules design.

### [Chapter 19 — Reference Frames, Holon, RuntimeCompiler](draco-dev-chapter-19.md)

The session that laid the transform-domain foundation. Four example domains renamed to nested reference frames (Egocentric/Geocentric/Heliocentric/Galactocentric) under a new Cosmocentric super-domain. `Holon[T <: Product]` was born, `Transform[S,T]` became the first two-parameter type, and the RuntimeCompiler enabled generate→compile→load→verify in a single test run — the first concrete step toward self-closure.

### [Chapter 20 — Increment A, the draco-gen CLI](draco-dev-chapter-20.md)

Reference Frames Increment A landed five domain skeletons. The pivotal move was `draco-gen`, a Bash-invokable CLI around the Generator, giving sub-second iteration instead of 60-second sbt cycles. Fixed cross-package derivation imports and established that generator output is canonical — hand-written Scala must match it byte-for-byte.

### [Chapter 21 — Increment B, Aspect Suffixes, loadType](draco-dev-chapter-21.md)

Per-frame leaf and assembly vocabularies (14 JSON+Scala pairs); inline `TypeDefinition` literals eliminated in favor of `Generator.loadType`. Introduced the aspect-suffix convention (`.rule`/`.actor` in `TypeName.name`) and decided `elementTypeNames` lives permanently in JSON. A nested-aspect-scope detour was deliberately rolled back.

### [Chapter 22 — Generator Simplification, Domain Tuples, Increment C](draco-dev-chapter-22.md)

Collapsed verbose domain-instance literals to `Domain[X](typeDefinition)` and fixed a `.rule`-suffix leak. The key insight: a domain transform is a "domain tuple" already encoded by `source`/`target` on TypeDefinition — `isDomain` became structural, unblocking Increment C's 12 transform-domain skeletons with no schema change.

### [Chapter 23 — Egocentric Endogenous Semantics, Holon vs Primal](draco-dev-chapter-23.md)

A deep redesign of Egocentric around endogenous units (turn-fractions, IPD-multiples — no external calibration). The load-bearing result: Holon = perspective, Primal = value — orthogonal axes that reclassified the entire vocabulary. Ten Egocentric elements landed, and a candid meta-discussion diagnosed option-flooding as the main conversation cost.

### [Chapter 24 — Aspect Blocks, the Haskell Test](draco-dev-chapter-24.md)

Opened the TypeDefinition consolidation arc. Sharpened Primal-vs-Holon, codified the `Extensible with` convention, and added the `extensible` field after applying the "Haskell test" (would this field survive a Haskell projection?). Stage 2a introduced aspect blocks — DracoAspect/DomainAspect/RuleAspect/ActorAspect as keyed sub-blocks of one TypeDefinition.

### [Chapter 25 — Bulk Aspect Migration, the Lean Direction, YAML](draco-dev-chapter-25.md)

Stage 2c migrated all 114 JSONs to aspect-block form; Aspects became an unsealed parent (future user-defined aspects). The strategic leap: the Lean-equivalent semantic-convergence direction, with RETE demoted to an execution optimization. Created `draco.language` with YAML as language-v1, validated by a 117/117 round-trip test.

### [Chapter 26 — Aspects-as-Parent, chainHits, SessionStart Hook](draco-dev-chapter-26.md)

Stage 2d partial landing: five aspect TypeDefinitions authored, `TypeDefinition extends Aspects`, and conditional emission via the `chainHits` derivation-walker. Installed a SessionStart hook to mechanically redirect the agent out of stray worktrees — a structural fix for a recurring cross-session failure.

### [Chapter 27 — Instance Traits Deleted, Naming Convention](draco-dev-chapter-27.md)

Stage 2d completed. Converged on `<root>Type` / `<root>Aspect` naming, then deleted the four `*Instance` marker traits entirely — the kind-instance contract became structural. The change cascaded through ~200 files via six migration scripts. Validated the convention-pivot-before-migration discipline.

### [Chapter 28 — Bootstrap Rescue, DracoType as Root](draco-dev-chapter-28.md)

A deep bootstrap-soundness rescue after TypeDefinition.scala was declared "hard to overstate how broken this is." Built `YamlToJsonBootstrap`, purged 17 back-compat defs, and made the entire `draco.*` package generatable from JSON — driving the shift to DracoType-as-root: every instance carries its own `typeDefinition`. Closed 156/156 green.

### [Chapter 29 — DomainAspect.typeName, Leaf Discrimination](draco-dev-chapter-29.md)

Stage 2e reframed: a `typeName: TypeName` field on `DomainAspect` makes every type self-declare its containing domain — a self-loop for domains, a container-pointer for leaves. The domain/leaf discriminator became locally computable. Migrated across schema, Scala, Generator, and 123 resource files.

### [Chapter 30 — Canonicalization Sweep I, Extensible Eliminated](draco-dev-chapter-30.md)

Began the alphabetical canonicalization sweep via `DracoGenTest`, making each hand-written `.scala` byte-equivalent to Generator output. Fixed an `ActorActor` suffix-doubling bug and polished emission style. Mid-sweep, Extensible was eliminated entirely — DracoType became the sole root.

### [Chapter 31 — Canonicalization Sweep II, Transform Split](draco-dev-chapter-31.md)

Second half of the sweep. `Transform` split into `TypeTransform`/`DomainTransform`; RuntimeCompiler and Specifically deleted (folded into Generator); Primal and Holon promoted to `extends DracoType`. Established encoder/decoder elision symmetry ("what the encoder elides, the decoder must tolerate") and brought the full corpus green.

### [Chapter 32 — GitHub Issues Migration](draco-dev-chapter-32.md)

A purely administrative session: nine custom labels, 19 backlog issues in deterministic priority order, and the `Imminent Tasks` sections excised from MEMORY.md in favor of a live GitHub backlog. Codified the lesson that separating planning from mechanical execution avoids mid-execution re-decisions.

### [Chapter 33 — Roadmap Issues, .actor Consolidation](draco-dev-chapter-33.md)

First real exercise of the Issues workflow: roadmap issues seeded for the Haskell port (#20), Generator[L] (#21), Maven Central (#22), and Orion (#23). Two stale pickups taught "verify the premise against current code before implementing." Consolidated `.actor` sibling types into the parent's `actorAspect`, completing residual Stage 2d debt.

### [Chapter 34 — The Endogenous Redirect](draco-dev-chapter-34.md)

A strategic redirect: reference-frame example domains deprioritized in favor of draco-endogenous improvements for external users. Purged vestigial metadata from 7 base types and surfaced the derivation-less-trait emission rule. All 246 tests green.

### [Chapter 35 — isLeaf, Dispatcher Refactor](draco-dev-chapter-35.md)

Closed #24 with the explicit `isLeaf` predicate and a flat 5-way `generate()` dispatcher with an exhaustivity guard — after learning that removing `else` from an if-chain quietly degrades the return type. Eight IntelliJ warning fixes followed, one cascading through three layers.

### [Chapter 36 — scala-cli Toolkit, the src/mods Tier](draco-dev-chapter-36.md)

Built the scala-cli script toolkit for runtime queries against the draco jar. Six reframings converged on the biggest structural move of the month: `src/mods/` as a third source tier — the home for "draco-on-top-of-draco" content and future Generator[L] per-language emission.

### [Chapter 37 — mods Layer Policy, JSON-Normative](draco-dev-chapter-37.md)

Two architectural decisions: speculative outer layers (`draco.dreams`, `draco.dreams.orion`) live permanently in mods with a one-way reference rule; and the YAML-vs-JSON policy inverted — JSON is the normative source form, YAML a human-authoring stand-in. Built `from-yaml`/`to-yaml` with git-aware safety and surfaced a latent TypeElement codec asymmetry.

### [Chapter 38 — Codec Symmetry Closed, comparisonOnlyExcluded Empty](draco-dev-chapter-38.md)

Closed the codec-asymmetry umbrellas — `comparisonOnlyExcluded` reached `Map.empty`: the last hand-customized type declarations eliminated. Shipped six tools (discover/verify, who-extends, diff-type, and more); who-extends immediately surfaced ~9 types whose derivation didn't reach DracoType. JSON-normative was promoted to a working fix-rule.

### [Chapter 39 — README Alignment, the Ontology Principle](draco-dev-chapter-39.md)

A full README alignment pass after six weeks of drift. The worked example shifted from the reference frames to draco's own four endogenous domains, on the principle that a teaching example must itself be a coherent ontology. Every retired term audited out; a verified Getting Started walkthrough added.

### [Chapter 40 — DomainBuilder, Two-Track Build, sbt Upgrade](draco-dev-chapter-40.md)

The first mods usability stand-in, `draco.DomainBuilder` (define/dictionary/validate/generate), whose rigorous `validate` immediately caught a real defect. Established the two-track build model and the invariant "a declared Draco domain member is JSON-backed." Stated the three-layer charter: draco → Dreams → Orion.

### [Chapter 41 — The World Fixture, First Generated Actor](draco-dev-chapter-41.md)

"Continue TransformBuilder" pivoted into a whole example world of message domains (Aerial/Terrain/Marine/Ethereal). Forced `draco.format.Format[T]` and the Generator's first actor-from-`actorAspect` emission — a green end-to-end Aerial Consumer actor and rule generated entirely from JSON. Named the recapitulation principle: the examples replay draco's own ontogeny.

### [Chapter 42 — The Environment Seam](draco-dev-chapter-42.md)

Closed the rule-RHS-to-ActorRef blocker: the Evrete Environment is the seam (`session.set("role", ref)` ↔ `ctx.getRuntime().get(role)`), keeping generated rules completely Pekko-agnostic. Built the full `Creator → Provider → Consumer` chain driven by a single `FlightIntent`.

### [Chapter 43 — Generator\[L\] as North Star, Four Media Complete](draco-dev-chapter-43.md)

The keystone statement: "When Generator becomes a programming-language-parameterized super-domain, actors and rules will do the work." Generation reframed as `Format[Json] => Format[Draco] => Format[L]`, with the Haskell self-port as validating criterion. Completed the four-media fixture with deliberately non-trivial cross-medium vocabulary; all Phase-1 pipelines green.

### [Chapter 44 — SourceSink/Transformer, the Founding Thesis](draco-dev-chapter-44.md)

A conceptual dialogue (via the trimurti and Castaneda's Eagle) resolved the linear triad into a `SourceSink` ↔ `Transformer` duality — and crystallized draco's founding thesis: a transform is correct iff it preserves meaning. `World` is the shared semantic invariant.

### [Chapter 45 — World as the Transformer](draco-dev-chapter-45.md)

Phase 2 opened with the realization that the Transformer is not a per-medium actor but the `World` domain itself. Settled the two-layer stack with the uniform format as the seam: SourceSink absorbs format diversity, World absorbs semantic work. The four media became World subdomains.

### [Chapter 46 — Observable, Meaning Preserved](draco-dev-chapter-46.md)

World's first transform. Settled the canonical coordinate frame (dual Geocentric/Heliocentric Cartesian) and the world-fact's name: `Observable`. An Aerial `Position` crossed to a Terrestrial `Location` through WGS84 geodesy — "preserves meaning" became a passing assertion (lat/lon recovered to <1e-6).

### [Chapter 47 — Sentient, Reference Frames Retired](draco-dev-chapter-47.md)

Egocentric became `Sentient`, a World subdomain in mods — then the Dev directed deleting all the `*centric` reference-frame domains wholesale. The first full-suite run caught a latent parameterized-self-domain bug, establishing the standing rule: scoped-green ≠ suite-green; full `sbt test` is the push gate. Suite 183/183.

### [Chapter 48 — Slice B End-to-End, Logging Migration](draco-dev-chapter-48.md)

The first cross-medium transform ran end-to-end through a live actor graph (Aerial adapter → World.Consumer → World.Provider → Terrestrial adapter). Then a dev-ergonomics pivot: test output migrated from `println` to a SiftingAppender file-only logger. Established "make the definitions as soon as possible" — defined is a separate, cheaper milestone than generated.

### [Chapter 49 — Discovery Scaffold, Two-Action Actor Model](draco-dev-chapter-49.md)

`ExampleDomainsGenTest` charted exactly which example types generate (26 match / 22 differ / 0 error), sorting the gaps into capability, cosmetic, and alignment buckets. A design dialogue settled the two-action actor model — `signalAction` as run-once setup, `messageAction` per-message — letting the Evrete session persist across messages. First half landed as a byte-identical no-op.

### [Chapter 50 — Actor Lifecycle Defined, Appendix A](draco-dev-chapter-50.md)

The actor lifecycle settled on two orthogonal dimensions: statefulness (an author choice, encoded structurally) and multiplicity (Orion-only, kept out via always-`def` emission). The Creator actor-fold closed end-to-end. Discovered the example-domain comments were unsourced prose — preserved verbatim in Appendix A before stripping (preserve-then-strip became a standing principle).

### [Chapter 51 — Assembly, Primes/PON, DRAKE Named](draco-dev-chapter-51.md)

`draco.Assembly` made actor topology pure data — validatable without Pekko, spawned by one generic spawner; the hand-written guardians retired. The Primes domain's true goal surfaced (combinatorial induction over Prime Ordinal Notation). And DRAKE — draco's native definition language, "domain rules actor knowledge engine" — was named, its bracket taxonomy settled. Suite reached 200/200.

### [Chapter 52 — Metamodel in DRAKE, Host Plumbing Expelled](draco-dev-chapter-52.md)

TypeDefinition and the five aspects authored in DRAKE. Three notation questions settled, producing the principle: DRAKE's value surface carries only unquoted, language-neutral expressions — anything that can't be written that way is host plumbing and belongs to the Generator.

### [Chapter 53 — Continuation Rules, Pattern Consolidation](draco-dev-chapter-53.md)

DRAKE gained newline-continuation rules. The first rule-drake exposed that RuleAspect carried its LHS in two places; consolidating into `pattern` walked into a pre-existing discriminated-encoder bug (subtype-only fields silently dropped), fixed with a round-trip guard. Suite 200/200.

### [Chapter 54 — Aspect-Head Grammar, Latent/Actual](draco-dev-chapter-54.md)

DRAKE's aspect-heads got their grammar (canonical order `type→domain→rule→actor`). A philosophical excursion landed the latent/actual ontology — draco's own definition-plane/execution-plane split — which drove two cleanups: `Actor[T]`'s vestigial factory removed, the `*Definition` alias triad retired.

### [Chapter 55 — CodecAspect, the Canon Criterion](draco-dev-chapter-55.md)

A fifth aspect entered the canon: `CodecAspect`, carrying one field — `discriminator: String` — lifting the last hardcoded codec magic string out of the Generator. Sharpened the membership criterion: non-derivable AND consumed by a cross-language backend. Suite 203/203.

### [Chapter 56 — YAML Retired](draco-dev-chapter-56.md)

YAML removed as a definition language — never really used, only tested. `draco.language.YAML`, its host sub-domain, the CLI conversions, the dependency, and 6 orphaned files all deleted. JSON is now the only definition surface, with DRAKE the authoring format in waiting. Suite 195/195.

### [Chapter 57 — All Codecs Derive](draco-dev-chapter-57.md)

Milestone: one new `elisionCheck` case made TypeDefinition's codec derive; the two embedded circe blobs were deleted; the inherited-elements "wart" erased via transitive derivation-walking. No hand-authored codec strings remain anywhere under `src/main`.

### [Chapter 58 — Presence and Inference](draco-dev-chapter-58.md)

A pure design session producing the presence + inference model: an aspect must be explicit iff its JSON can't be reconstructed from information already present. The entire model — declared-codec migration, Encoder/Decoder subelements — was explicitly deferred to the typed Generator[L]; the procedural Generator is frozen.

### [Chapter 59 — DRAKE Corpus Buildout](draco-dev-chapter-59.md)

Authored 33 of 39 missing `.drake` files — everything expressible in settled syntax (corpus 56/62). First corpus uses of multi-derivation `from` and type-application. Six files remained as a syntax-gap tail.

### [Chapter 60 — Local/loc, Specification vs Recognizer](draco-dev-chapter-60.md)

The `dyn`-in-body gap led through the bracket-optional grammar rule to a genuinely missing metamodel piece: the `Local`/`loc` body-element kind, discovered when a local `val` was found smuggled as host code in a `Monadic`. Implemented end-to-end, verified 195/195. Closed with the journal's deepest methodological post-mortem: round-trip tests preserve mis-modeling — validating a model requires an opinionated second projection, a recognizer rather than a specification.

### [Chapter 61 — Corpus Complete: Loose Ends, CLI(L), the scala Package Saga](draco-dev-chapter-61.md)

Journal duty formally handed to Cowork. Parser readiness settled emitter-first, then the loose ends closed: result-as-`Dynamic.value`, Primes and Value decomposed out of host code, CLI reconceived as CLI(L) with commands as data. The `draco.scala` package-shadowing saga killed the escape rule in favor of capability naming (`draco.scalasource.ScalaSource`). The `.drake` corpus reached completeness — 64 of 64 — at 197/197, committed and pushed with its audit record.

### [Chapter 62 — Value Expressions as Structured Trees](draco-dev-chapter-62.md)

Value-expression syntax settled: operator-ness is a property of the symbol, not the grammar. Dev's Action.json prototype (S-expression trees in JSON) exposed a misspelled `RHSContext` the opaque string had never caught — vindicating the recognizer lesson of Chapter 60. `TypeElement.value` went `String → Json`, expression trees spread incrementally through the corpus (Seq.empty, Primes' infix conditions, Value's five-level Haskell-form trees), and the governing principle emerged: form is drake's, atoms may be the target's. Five green runs, 197/197.

### [Chapter 63 — The JSON → drake Emitter, the Case-Insensitivity Collision](draco-dev-chapter-63.md)

"Are we ready to write drake from json?" — yes: `Generator.drake` landed with `DrakeGenTest`, the `[]`/`{}` default conventions settled, and the Phase-2a sweep promoted 42 files into a 58-test drift guard. `draco.format.Value[F]` arrived with JSON/XML sub-domains — and macOS case-insensitivity bit (`draco/format/json` vs `Json`), forcing a naming-collision audit. Ends 264/264, with a postscript on IntelliJ-GUI git noise.

### [Chapter 64 — Rule and Actor Emission, Issues Revived](draco-dev-chapter-64.md)

The emitter grew rule-aspect and actor-aspect coverage (first 3 mods `.drake` files ever), Phase-2b's field rename closed its DIVERGENCES row, and Dev's model corrections landed: the domain aspect is mandatory, and an actor's rule set is all of its domain's rules — reverting a "bare `types`" hack. The two-month GitHub-issues lapse was reversed: #39–#45 filed, the convention codified in DRACO.md. Suite 267 → 271, all green; closed with commit `1295a82` and its git-record.

### [Chapter 65 — The Sweep, the Drake Application Surface](draco-dev-chapter-65.md)

The #39 pickup: terrestrial/marine/ethereal actors swept to the domain-derived rule model (277/277), then #45's accessor drift and #40's `.rule` suffix removal. Dev hand-authored Input.drake and Output.drake as the syntax oracle, driving the drake application surface — no `new` operator (factories referenced by name), `_`-prepend, chain-unfolding across lines, inline single-arg calls — built in gated stages to 278/278, with a hidden TupleFact regression caught and fixed. Stage 2c part 1 landed; the session closed with a journal-only commit.

### [Chapter 66 — Generator as Domain, the CO in DRACO](draco-dev-chapter-66.md)

The parser discussion inverted into a bigger pivot: keep drake emitter-only and convert the Generator from a tool into a domain — `draco.generator.Generator[L]` with `Drake`, `TypeLoader`, and `multiGenerate`. The `<language>Source → <language>Target` rename landed (with Dev's mid-course correction preserving `draco.Source`), and the "CO in DRACO" dialogue — converting procedural to declarative while preserving semantics — produced the first Draco self-validation types (`Problem`, `Completeness`) and the Draco-domain-as-actor question. #40 finished at the class-name level. Suite 278 → 299, closed with the 162-file commit (`git-record-2026-07-23-0017`) and a prepared kickoff prompt for the next session.

### [Chapter 67 — The Rules Fire: Completeness Proof, CONTINUOUS](draco-dev-chapter-67.md)

The prepared kickoff prompt opened the firing proof, which cost three Evrete lessons before going green. The fact taxonomy and condition-tree normalization followed (native→tree, host-glue→string), then Dev's any-subset aspect decree exposed single-winner dispatch, and the identity dialogue landed "namedness is file-ability" (the TypeName.Null.drake add-then-remove arc). The battery's silent-pass mystery traced to Evrete's DEFAULT-mode early-return — found in bytecode, fixed with CONTINUOUS. 306 → 316, all green; closed with the canonized session-transition ritual — commit `7a6dae6`, issues #48/#49 filed, the WIP dotfiles deliberately held back.

### [Chapter 68 — The Composer Lands, Drake Goes Uniformly Implicit](draco-dev-chapter-68.md)

The kickoff opened on Dev's five-aspect intent statement — any TypeDefinition may carry all five aspects fully expressed — and the aspect composer landed in gated increments: byte-identical first, then Draco as the first composed domain ⊕ actor, then the runtime half, where the generated Draco actor validates its own foundation (321/321, #48 closed). The json/drake asymmetry dialogue ended in Dev's call to make drake uniformly implicit about DracoType, done via decode-time elaboration in TypeLoader — closing #38 by inversion. Closed with the memory-check transition ritual and the kickoff that opens chapter 69.

### [Chapter 69 — The Abandoned draco.rete Session](draco-dev-chapter-69.md)

The misstep chapter, preserved per the journal's charter. The #49 pickup built `draco.rete` to 324/324, but the "quarantine" framing — the model's word, laundered from its own issue prose into design authority — widened between messages until Dev's two pushbacks ("You'll have to explain the quarantine"; "It was the model's word, not mine") exposed the drift. Dev deleted the session immediately after the final exchange; chapter 70 recovers from the deletion.

### [Chapter 70 — Recovery, Wrap Types, the Operator/Name Boundary](draco-dev-chapter-70.md)

The recovery session: rollback verified, over-claiming records retracted, the WHAT/HOW inversion named, and the "hygiene" terminology exchange Dev asked to have recorded. Then a week of design: the Draco-actor messageType dialogue (with the `Acpetion` typo discovery), type expressions, the twice-test-corrected Action outlier, #51's dependency domains, and the wrap-types arc — atomic terms, the Dictionary exemplar, two-layer stratification, Base as upper ontology, `{K,V}` as the neutral Map form, `typeParameters` upgraded to `[TypeParameter]`. 224/224; closed with the three increments pushed, the parser declared unblocked, and #44 set as sole `priority-next`.

### [Chapter 71 — The Drake Parser, Increment 1](draco-dev-chapter-71.md)

The parser arrives: recursive descent inverting the emitter, pre-verified by a Python mirror (45/45 → 72 plain types in round-trip). The 123-failure first run traced to a DelayedInit self-violation — the framework's own founding rule, rediscovered by its parser. #52 (bracket placement) closed; the Drake/Expression/DrakeCLI split landed; the self-hosting measurement found one blocker across 43 `match` sites. Ends 478/478, commit `70d94a8`, #53 as `priority-next`.

### [Chapter 72 — Parser Increment 2, the Restraint Lessons](draco-dev-chapter-72.md)

Rule and actor aspects joined the parser through three session-supplied corrections: Dev overturned the invented `con [ parameters … ]` form (guard names bind from the pattern's variables), the widened gate caught two silent losses, and `Condition.parameters` proved a two-compiler-enforced invariant — removed. The backlog-restraint and preserve-before-strip feedback became durable memories; a `git checkout --` incident cost two runs. 495/495, `01b3aad`, #53 closed, the defaults strip behind it. Then #54 itself: the measurement first (84% of package-losing references reconstructable), Dev's four-word decree "Bare means own package.", and the loss report landing exactly on prediction — 78 → 14 fields, #54/#56 closed, the backlog count corrected to 33. Closed at `746de5b` with the three-commit summary and the kickoff for chapter 73.

### [Chapter 73 — The #44 Close, DefinitionPath, the Documentation Overhaul, alpha.6](draco-dev-chapter-73.md)

The round-trip endgame and the week that followed. After an August 9 false start, the in-tree #60 was found and gated, the mods corpus entered measurement (495 → 514), and #44 closed — drake round-trips, 16 owned loss fields. The paste-broken heredoc commit produced the `-F`-from-a-file rule; the DefinitionPath arc made the classpath a language-neutral runtime property (#37 closed); the type-parameter dialogue made parameters identity-bearing; #62 was filed under the new explicit-approval rule; and the dracoreview-driven overhaul rewrote DRACO.md, README, GETTING_STARTED_TARGET_*, and CHANGELOG. The August 25 tail shipped **v2.0.0-alpha.6** through a repaired release workflow (integrity checks validated live on the first CI run in 2.5 months), answered the beta question with the breaking-change test, and closed on the model catching its own first CHANGELOG-rule failure. 525/525. Closed cleanly at `9f9bebd` with #51 (`priority-next`, the derivation edge) as the next session's pickup and two carried lessons: defects were found by reading numbers, not by gates; discipline fails, triggers hold.

### [Chapter 74 — #51 Closed, the Subtype Visibility Verdict, the Forest Scenario](draco-dev-chapter-74.md)

The derivation edge closed with no shape change, then the session widened: nominal-over-structural and flat TypeParameter decided, the Haskell subtyping dialogue split `<:` into obligation/constraint/substitutability, and Dev's aspect-substitutability correction drove the 12-actor migration. The Evrete probe delivered #63's verdict — co-declared fact types related by inheritance silently drop the insert — written up in the issue and here, per Dev's directive. The nine-exchange Forest scenario design (containment, not inheritance; leaf-conversion transforms; mixin-tag payloads) parsed clean, and the session closed by coordinating live with this very journal update — verified clean at `0af56fd`, 527 tests, journal and code in one commit exactly as planned.

### [Chapter 75 — Transform-ness as Aspect, the Forest Runs](draco-dev-chapter-75.md)

A premature-ritual rollback opened the session honestly, then the metamodel moved: `source`/`target` to `domainAspect` with drake keywords. Dev's scenario-first redirect of the beta priorities put the forest to work — Gates 4/5 executing with two self-found bugs — until his sharpest catch of the arc: no source was being generated because the drake wasn't being parsed into JSON at all. The trio corpus landed (`87a2bb9`, 531 green), DRACO.md gained its baselines table with a same-commit maintenance rule, and a full-result-paste protocol was agreed. The session ended without a closing ritual; its work was already committed.

### [Chapter 76 — The Generator Domain: Case, Carrier, GenDrake](draco-dev-chapter-76.md)

Nine days building the generator domain proper. The match-case dialogue produced the `Case` body-element kind; the Source/Carrier/Target dialogue grounded the naming — Drake is the Source, JSON a bootstrap Carrier, `DefinitionPath` the seam — and Dev's drake-only assumption set the rule that nothing may be authored in a carrier that Drake cannot parse back. The forest was judged insufficient as the generator's example, `Generator` became `DracoGenerator` (freeing the name for the definition-backed domain), and GenDrake's target side landed with the first generator transform firing as rules. Ten commits, 531 → 592 tests; the transforms dialogue left three realignments queued, and the session closed with the CHANGELOG consolidation — every commit had already carried its entry.

### [Chapter 77 — Realignment, DomainLine, the Four Type Forms](draco-dev-chapter-77.md)

The realignment pickup ran through Dev's transform-domain correction, `++` as the first treed operator, and `DomainLine`/`DomainLineOf` — where the framework's oldest rule bit its own engine: an eager `val` symbol table in `DracoGenerator extends App` failed eleven tests, the DelayedInit discipline of Chapter 2 rediscovered in September. Then the design half: `Presence(T)` as drake's Option, the definition-language principle ("even if it looks like `if`, it is not control flow"), Dev's lazy-evaluation meta-feedback, and the four fundamental type forms — Atomic, Objective, Morphic — with chirality and bounds-vs-variance corrections owned in the open. Six commits, 592 → 605/43, GenDrake 93 of 93; closed on the result convention with the call syntax queued next.

### [Chapter 78 — The Call Syntax, Type-Form Trees, Presence, and Laziness by Default](draco-dev-chapter-78.md)

The build session chapter 77 queued, run one accepted increment at a time and eleven commits long: `f(a, b)` landed and the `parameters`/`par` call form retired; the JSON corpus began re-canonicalizing from the drake after every parser step; `valueType` and `typeParameters` became JSON nodes and the parser treed the four type forms, the Morphic arrow corrected to Haskell's right grouping ("I showed the wrong example"); `Presence`, `Present` and `Absent` arrived as `draco.drake`'s first members — the first parameterized sealed family, codec-less by a rule made on the spot — with `fold` as dispatch. Then the discussion Dev asked to run one point at a time produced the session's largest idea: laziness as the language default, call-by-need with `now` to override, and its first two steps landed as two-run commits that taught the engine where a host signature must stay strict. 605 → 622/44, GenDrake 96 of 96, losses 15 → 5.

### [Chapter 79 — Lazy Steps 3 and 4, the Neutral Carrier, Option and ActorRef](draco-dev-chapter-79.md)

The session that closed drake.dlt EVALUATION and opened the target-neutral carrier, five commits at 623/44: a factory parameter by-name with the factory body as its prelude (`b404d7e`, after a first run in which `Drake.parse` failed 133 tests by passing cursor-consuming arguments to by-name factories — the caller sequences its effects), a bodied factory reading a parameter once by authoring the prelude (`578c92e`), the actor-minting factory joining the convention (`374f168`); then Dev's redirection of the `ifThenElse` bridge into "package" as a JVM term and the empty path as a scratch module, the reading of Dictionary's `{K, V1}` slot that showed the parser carrying `Seq`/`Map` heads the surface never wrote, the collection sugar carried as the bracket itself (`0b0e63a`), Option becoming `Presence` on the loader path through one boundary symbol and `fold` (`20778f3`), and an actor's reference read as a consumer of its message type, `(M -> Unit)`, with the assembly keeping identity — built at the close, "ActorRef" declared provisional until Pekko is integrated through drake.

### [Chapter 80 — Consumer, LazyList, Mutable Collections, ifThenElse and the Nameless Domain](draco-dev-chapter-80.md)

The continuation, seven commits from 623/44 to 624/44: the ActorRef form confirmed (`2fcf58e`); a rule's `pattern` and `action` as functions with Java's `Consumer` named only at Evrete's `execute` (`d2b9cf6`, after Dev's reason for it and a compiler probe of both forms); `[T]` as the lazy sequence with `progression` and `cons` (`8e04ee7`); the collectors discussion — "a sequenced values container for post hoc sorting", `mut` as the element kind, mutability that must be in the type to cross a call, and Dev's `[T]+` / `{T}+` / `{K, V}+` with `()+` reserved for mutable trees — landing as the last host-text type form retired (`c7c3f19`, whose first run "failed, intentionally" on one import placement); `ifThenElse` as dispatch on `Presence` with `guard` as the presence of nothing (`2897ee8`); TypeName's paths as joins (`14e969a`); and the derivation slot carrying a type form for a foreign parent, the empty package meaning the nameless domain — no name, no companion, anchored by `.drake` and `.json` at the resource root (`5fd801d`, three runs: a slot type changed and its named-argument constructions had not been grepped).

### [Chapter 81 - Expression Trees, Conditionals and Bracket](draco-dev-chapter-81.md)

Recovered Claude Code dialogue: Dev rejects opaque lambda bodies and puts the arrow in the precedence table; parenthesized expressions become trees, conditional nodes retire, and bracket names resource scope without a new syntactic form. The missed SourceContract operator set and first failed full run remain in the record. The bracket full-run reply is absent from the source, not invented.

### [Chapter 82 - Text and Definition-Backed Domain-Aspect Generation](draco-dev-chapter-82.md)

Codex's Text checkpoint and focused migrations lead into Dev's five-aspect clarification and complete domain-section generation on the live rule path. Selected dialogue is distinguished from record-backed summaries. Dev's full run passes 652 tests / 46 suites and the combined work is pushed as `7de07ba`.

### [Chapter 83 - Shared Journal and Development Continuity](draco-dev-chapter-83.md)

Dev explicitly authorizes both agents to maintain the journal and project documentation. Tracked symlinks preserve one operating-rules source; the shared handoff separates implementation, verification, commits and documentary coverage. Private memory is not silently imported and the local documentation skill becomes non-mutating by default.

### [Chapter 84 - Sharing the Documentation Skill](draco-dev-chapter-84.md)

Dev questions the local-only skill and authorizes portable cross-agent procedures.
The September 23 journal update is pushed as aa7ece9, then the skill and checker are
shared in 79b363f. Other private settings remain ignored; duplicate commit commands
from the other agent are explicitly not run.

### [Chapter 85 - Definition-Backed Draco-Aspect Generation](draco-dev-chapter-85.md)

Dev establishes Drake-only scope before authorizing implementation. DracoAspectOf
and DracoAspectText take over type-section layout while Scala projection stays unchanged.
The focused probe passes 538/7; Dev's full run passes 669/47 with unchanged baselines.

### [Chapter 86 - Rule-Owned Messaging and the Service Domain](draco-dev-chapter-86.md)

Before rule-aspect migration, Dev specifies rule-owned JSON parsing and domain dispatch,
corrects the input message type to host JSON, and establishes Service as a neutral home.
The Draco-aspect work is pushed as fc2537f; transport remains a contract draft. The
first Service increment adds an empty domain trio and five dedicated gates, not ZeroMQ.

### [Chapter 87 - Full-Suite Verification and Transcript Continuity](draco-dev-chapter-87.md)

Dev's Service run passes 674/48. Session-transition advice leads to the distinction
between compacted working context and preserved transcript evidence. Dev requests a
counted, timestamped audit before journal closeout; original records are recovered and
preserved, with explicit limits on claims of completeness.

### [Chapter 88 - Service Checkpoint and Task Handoff](draco-dev-chapter-88.md)

The prior audit’s final reply is recovered, the new task closes the Service checkpoint,
and Dev commits and pushes 604aff2. Initial Service member proposals remain proposals.

### [Chapter 89 - Primordial Authoring and Parallel Initialization](draco-dev-chapter-89.md)

Dev establishes definition authoring, validation and dictionary composition, separates
generation/activation, and assigns persistence to the consuming project. Endogenous
initialization can proceed independently of ZeroMQ. Timestamped git records are restored;
the next actor-bridge increment is authorized.

### [Chapter 90 - ZeroMQ Bridge Verification and Commit](draco-dev-chapter-90.md)

The bridge implementation closes chapter 89's open request; Dev verifies 685/49
and commits/pushes 45cad3e. The provisional transport remains distinct from authoring.

### [Chapter 91 - Authoring Plan and Dreams Name Skeleton](draco-dev-chapter-91.md)

The local authoring recommendation precedes Dev's Dreams skeleton request. Three empty
domains are implemented, verified at 701/50 and committed/pushed as f54da3f.

### [Chapter 92 - Domain Ownership and Claude Handoff](draco-dev-chapter-92.md)

Codex proposes ownership criteria and collaboration at architectural boundaries.
Dev requests preservation before a Claude handoff. The [retrieval audit](sources/codex-2026-10-05-to-07-audit.md)
preserves nine complete exchanges plus the open handoff request across chapters 90–92;
proposed type placement has not become an accepted protocol.

### [Chapter 93 - The Domain Ontology and the Editor's First Three Increments](draco-dev-chapter-93.md)

Claude receives the Codex handoff and proposes the authoring inventory; Dev renames the cross-domain
structure the domain ontology and the authoring types Latent and Actual, which operate on domains.
Three increments land and are verified by Dev at 713/51, 723/52 and 733/53: the first authoring
slice, derivation as the ontology's first explicit relationship with provenance on the edge, and the
Editor holding draco's innate ontology under Uniqueness and update-by-identity. The
[retrieval audit](sources/claude-2026-10-07-to-12-audit.md) preserves sixteen complete exchanges
plus the open wrap-up request.

### [Chapter 94 - The CRUD Family, the Initialization Client and Editor-Domain Rules](draco-dev-chapter-94.md)

Claude opens the initialization client with its first design point and Dev accepts the ontology
consumer on the Editor's factory; Dev restates the CRUD view of User and Editor, and the client is
recognised as draco acting as its own first User. Five commits land in Dev's accepted order, one
point at a time: the consumer, the CRUD reading with the abstract Response, and the endogenous
initialization client whose first run aligned SelfDeclaration (6869e47, 741/54); the Request family
(5057a5c, 744/54); Read (799e9ae, 747/54); Delete through excluding (f4336a4, 751/54 — the one run
not pasted); and Create and Update as verbs over the Latent shape together with the Editor's
judgment moved into Editor-domain rules, the actor thinned and codec eligibility made transitive
(78bff9d, 768/54). Generation's first design point is raised at the close. The
[retrieval audit](sources/claude-2026-10-12-to-15-audit.md) preserves nineteen complete exchanges
plus the open wrap-up request.

### [Chapter 95 - Explicit Generation and Executable Transform Bindings](draco-dev-chapter-95.md)

The Generate contract becomes executable through factory-supplied bindings, with stale or missing bindings refused. Dev verifies 782/55 and pushes 9185f1a; activation is proposed, then deferred.

### [Chapter 96 - Dracon as Wrapper and Format Domain](draco-dev-chapter-96.md)

Dev replaces the JSON format domain with Dracon and accepts explicit Encoder/Decoder capabilities, correcting the proposed separate six-form family. Dev verifies 804/56 and pushes db7e7a8; .dcon remains deferred.

### [Chapter 97 - Core Dracon Trees and Owner-Declared Payload Codecs](draco-dev-chapter-97.md)

Core definition trees migrate without payload-format changes, then codec aspects replace the generator’s field allowlist. Dev verifies 809/56 and 815/56, pushing d169b0e and f97c913.

### [Chapter 98 - Returning to #51 and Structured Method Formals](draco-dev-chapter-98.md)

Dev challenges the lack of follow-through. The priority-label reading is corrected; ten generic methods gain structured TypeParameter declarations. Dev verifies 825/57 and pushes a13ad38. Type-level formal/actual separation remains proposed.

### [Chapter 99 - Ontology-Scoped Names and the Next Handoff](draco-dev-chapter-99.md)

Dev prioritizes short names and accepts explicit ontology scope, local binding precedence and primitive/host vocabulary. Scoped parsing and generation land at b17ddb8, verified 835/58. Two-stage bootstrap loading is proposed but not accepted before the handoff request.

### [Chapter 100 - Receiving the Codex Handoff and Two-Stage Loading](draco-dev-chapter-100.md)

Claude receives the Codex handoff, measures the two-stage loading proposal with a read-only probe and restates it; Dev accepts, and DomainBuilder.identities and DomainBuilder.load land at b95419c, verified 839/59. The probe's two captures — the host Unit and CLI's bare Drake.emit — become the next design point.

### [Chapter 101 - The Unit Type and the Host Vocabulary](draco-dev-chapter-101.md)

The unit type becomes the empty Objective `()` and the corpus is re-authored (7d5de4f, 840/59); Dev remarks that development is beyond what could proceed without agents; the Scala target's host vocabulary becomes the definition-backed HostBindings with Local listed in Draco (44a5005, 845/59).

### [Chapter 102 - Shortening the Dracon Referrers and the Resolution Record](draco-dev-chapter-102.md)

Seventeen bodies go compact with anchors qualified, which forces scoped generation to canonicalize instead of resolve (0b8fc03, three gate runs); a definition then carries its `uses` record so an unscoped reader resolves the file from itself (773b6d9, 849/60).

### [Chapter 103 - Sweeping the Canonical Corpus](draco-dev-chapter-103.md)

Every remaining main, dreams and service definition is compacted with its record in one pass; the compact form learns to keep host leaves as authored, shorten only unambiguous names and spell anchor parameters by the anchor convention. Committed as d279709, verified 849/60.

### [Chapter 104 - Formals in the Aspect, and the Close](draco-dev-chapter-104.md)

Header formals become TypeParameter records in DracoAspect and a definition's name is bare (7b1bfea, 849/60), closing #51's open questions. The presence design point — Presence-typed role slots for present-empty rules and actors — is put to Dev, who closes the session with it open.

### [Chapter 105 - Receiving the Handoff and Preserving Empty Roles](draco-dev-chapter-105.md)

Claude’s recovered closing exchange leads into Codex’s receipt. Dev accepts Presence-typed role slots and field-level encoding separately; b04d81d passes 857/61. The empty-role exhibit moves into tests.

### [Chapter 106 - Executing the Four Role Combinations](draco-dev-chapter-106.md)

Dev requests the four-combination table and accepts executable coverage. All projections compile and run through role harnesses; 375c513 passes 861/61. An example-domain audit is proposed.

### [Chapter 107 - Auditing Example Membership and Loading](draco-dev-chapter-107.md)

The accepted audit exposes omitted membership and unresolved external references. Sixteen memberships become reciprocal at 1d69df1 (873/62); explicit HCursor and AerialSink bindings enable all 48 definitions to load at ae0264e (875/63).

### [Chapter 108 - Aerial and Marine Conversion Definitions](draco-dev-chapter-108.md)

Dev accepts one rule at a time. Aerial’s conversion lands at 3608fab (880/64), Marine’s at bd6b7b3 (886/65), preserving defaults, integer arithmetic and callbacks.

### [Chapter 109 - Terrestrial and Ethereal Conversion Definitions](draco-dev-chapter-109.md)

Terrestrial’s conversion lands at 97bf690 (893/66), Ethereal’s at e819663 (900/67). The fourth audited conversion-helper gap closes; Cartesian is proposed next.

### [Chapter 110 - Cartesian and Observable Projection Repairs](draco-dev-chapter-110.md)

Cartesian’s tuple factory and codecs land at 804c8a4 (908/68). Observable’s helpers and nested codecs land at 81154e3 (918/69), after direct-run loading failures expose the required Geodesy caller binding.

### [Chapter 111 - Provider, Consumer and the Constructor Proposal](draco-dev-chapter-111.md)

Provider forwarding lands at 3648806 (925/70), Consumer conversion at a8b5447 (933/71). Named-construction qualification loss becomes the next unaccepted recommendation.

### [Chapter 112 - The Handoff and the Missing Journal](draco-dev-chapter-112.md)

Dev requests a full handoff, notices the unchanged journal, and challenges the deferral. Codex acknowledges the omission; Dev accepts original-message recovery in this session. The original messages are recoverable across both logged compactions.

### [Chapter 113 - The Named-Construction Head, the Dyn Result and the Head-Keyed Lookup](draco-dev-chapter-113.md)

Claude Code receives the Codex handoff. Three generator repairs land: the named-construction head at e241378 (936), the dyn result at 9779e39 (937), the head-keyed lookup at 112f277 (938). Dev corrects a command block that omitted the change of directory.

### [Chapter 114 - Output's Location Branch and the Report Factories](draco-dev-chapter-114.md)

Terrestrial Output's Location branch lands at c5b8089 (942); LocationReport's json factory at e138f04 (947); the three sibling reports at 8540341 (956).

### [Chapter 115 - The Intent Factories, the Coordinate Surfaces and the Example Map as a Gate](draco-dev-chapter-115.md)

The Intent factories land at 3a3cbfc (967), the coordinate surfaces at 23333f3 (974), and the example map closes as an asserted gate at 7be1497 (982).

### [Chapter 116 - The Example Body Sweep and the Sentient Surfaces](draco-dev-chapter-116.md)

The example body sweep and identity comparison land at ded1b5b (983). The sentient surfaces' direct run finds an ambiguity the probe missed; Dev accepts the correction and 5f0e023 lands (1005).

### [Chapter 117 - The Anchor-Parameter Rule and the Compact Fixpoint](draco-dev-chapter-117.md)

The anchor-parameter rule lands at ed57aa9 (1006) and the corpus-wide compact fixpoint assertion at a31e49b (1007).

### [Chapter 118 - Four Gates Over the Mods Corpus](draco-dev-chapter-118.md)

Four increments in a day: the mods surface gate at 8746ecd (1068), the widened parse scope at a4ff2c4 (1118), the Output hold-out removed at 6a15754 (1119), the surface-loss count asserted at b321df6 (1119).

### [Chapter 119 - The Scenario Assertion and the PON Measurement](draco-dev-chapter-119.md)

The scenario round-trip is asserted at f4b57ae (1119). The PON pair is measured and an assertion recommended; Dev's instruction suspending PON arrives and is interrupted at a compaction boundary.

### [Chapter 120 - PON Suspended, Two More Assertions, and the Tracker Concern](draco-dev-chapter-120.md)

Dev suspends PON. The mods missing-surface gate lands at 1cfc38f and the asserted hold-back at 48f466d (1118). Dev raises the missing issue-tracker visibility, answers "Correct it first", then directs a handoff (b79cfc1, 3dfed24).

### [Chapter 121 - The Codex Session: the Tracker Reconciliation and the Model Error](draco-dev-chapter-121.md)

Codex asks what to correct, reconciles the tracker on Dev's acceptance and approval (2b9cfd5), and stops answering on a model error. A second Codex conversation diagnoses it.

### [Chapter 122 - The Aborted Codex Handoff](draco-dev-chapter-122.md)

Dev reports the error and the untrusted result. Claude Code rewrites the resume prompt for a read-only verification (6682c41, 40d02df).

### [Chapter 123 - Verifying the Reconciliation](draco-dev-chapter-123.md)

A new session verifies the reconciliation; Dev accepts; two tracker comments are corrected and the §1 rule is re-decided (7d4ae0a).

### [Chapter 124 - Rooted Rule Traits and the One Stub Predicate](draco-dev-chapter-124.md)

Rule traits derive DracoType at d026cd3 (1118) and #50 closes; `TypeDefinition.isStub` lands at 929c850 (1119) and #47 closes.

### [Chapter 125 - FactDisjointness and the Rete Wrap Types](draco-dev-chapter-125.md)

FactDisjointness lands at 995fade (1127) after a first direct run with eleven failures; the rete wrap types are named at 2804904 (1127).

### [Chapter 126 - The Host-Text Bound, the Missing Pushes and the Rule Section](draco-dev-chapter-126.md)

The host-text bound lands at e2ca0be (1128). Dev asks when the commits are pushed; eleven go up. The rule section becomes definition-backed at 1c96d63 (1143).

### [Chapter 127 - The Actor, Record and Codec Sections, and the Handoff](draco-dev-chapter-127.md)

The actor section lands at 8b127aa (1158), the record and codec sections at c70d6b8 (1183): all six drake sections are definition-backed. Dev calls the handoff (043f578).

### [Chapter 128 - Receiving the Handoff and Bringing the Journal Current](draco-dev-chapter-128.md)

A new session receives the handoff, confirms the scope and writes chapters 113–127 from the original records, correcting the claim that the Codex session had not asked; committed as d815338.

### [Chapter 129 - The Assembly and the Single Type-Form Renderer](draco-dev-chapter-129.md)

The assembly of the drake surface becomes a definition at 427442e (1198). The emitter's string-era type respelling is removed and a type leaf is asserted a name (1200, verified, uncommitted at the chapter's close). Dev asks for the journal before the commit.

### [Chapter 130 - The Journal Before the Commit and the Dead Converter](draco-dev-chapter-130.md)

Chapters 128–129 are written before the commit and land with the single type-form renderer as e8dbd11. The parser's dead string-era type converter is removed at decc752 (1200).

### [Chapter 131 - The Type-Form Renderer and the Fixity Table as Definitions](draco-dev-chapter-131.md)

The type-form renderer becomes `gendrake.TypeFormOf` at 270ca7d (1210); the operator fixity table becomes `draketarget.Fixity` at f80584d (1219).

### [Chapter 132 - The Expression Renderer and the Keyword Table](draco-dev-chapter-132.md)

The expression renderer becomes `gendrake.ExpressionOf` at cafb359 (1229); the element keyword table becomes `draketarget.Keyword` at 042bef1 (1238), its commit block run three times.

### [Chapter 133 - The Respellings Removed and the Element Renderer](draco-dev-chapter-133.md)

The element renderer's two string-era respellings go at d06bed5 (1239). The element renderer becomes `gendrake.ElementOf` (1249, verified, uncommitted at the chapter's close). Dev asks about the journal before the commit.

### [Chapter 134 - The Journal Before the Commit, Again, and the Reference Renderers Removed](draco-dev-chapter-134.md)

Chapters 130–133 are written before the element renderer's commit, which lands with them at a80be95. The two hand-written reference renderers go at a216865 (1249).

### [Chapter 135 - The Formal Spelling as a Definition](draco-dev-chapter-135.md)

The spelling of a formal type parameter becomes `gendrake.FormalOf` at 9d1e6cf (1259), read by the header and the element renderer.

### [Chapter 136 - The Section Transforms Spell Their Own Types](draco-dev-chapter-136.md)

The value-type slot rule becomes `gendrake.SlotOf` and the section transforms lose their three type-spelling dependencies at 180a7ab (1269). Formals on TypeElement are recommended; Dev answers "Journal first".

### [Chapter 137 - The Journal First, Then a Method's Formals on TypeElement](draco-dev-chapter-137.md)

Chapters 134–136 are committed at 73f77c8. `typeParameters` is declared on TypeElement and ElementOf reads a method's formals itself at ddaec87 (1269).

### [Chapter 138 - The Emitter Refuses Once, Ahead of Rendering](draco-dev-chapter-138.md)

The emitter refuses a malformed definition before any section renders, and the section transforms render their own elements, at 0b53e39 (1269).

### [Chapter 139 - Drake's Failure Form Is Data](draco-dev-chapter-139.md)

`gendrake.RefusalOf` returns the three codec refusals as Problems and the emitter raises the first (1280, verified, uncommitted at the chapter's close). Dev answers "Journal first".

### [Chapter 140 - The First Element Refusal Is Data](draco-dev-chapter-140.md)

Chapters 137–139 ride in ed37e5d with the failure form. `gendrake.ElementRefusalOf` returns a kind with no keyword as a Problem over the walk `RefusalOf` makes, at 05aa585 (1291).

### [Chapter 141 - The Block-Value Refusal, and What Dracon Must Read](draco-dev-chapter-141.md)

The block-value refusal is data at 6e475be (1292); Dracon gains `keys` and `compact` at 101ea48 (1293).

### [Chapter 142 - The Value-Tree Refusal, and the Formals Check in Core](draco-dev-chapter-142.md)

`gendrake.ValueRefusalOf` at 980de86 (1305). The formals check becomes `draco.FormalsRefusalOf` (direct run 1317, Dev's gate not yet run at the chapter's close). Dev answers "Journal first".

### [Chapter 143 - The Formals Check Committed, and the Scala Generator's Brace Rewrite Removed](draco-dev-chapter-143.md)

Chapters 140–142 ride in 8d06c4e with the formals check (1317). Two weeks later the Scala generator's string-era brace rewrite is removed at 2412cce (1318), the first increment on the Scala side.

### [Chapter 144 - The Scala Type-Form Renderer, and a Name That Was Not Unique](draco-dev-chapter-144.md)

Built as `genscala.TypeFormOf`, the renderer fails twelve tests on a name ambiguous with `gendrake.TypeFormOf`; renamed `genscala.TypeSpellingOf`, deriving the new `scalatarget.Spelling`, at 0865957 (1333).

### [Chapter 145 - The Scala Target's Two Tables: Precedence and Symbols](draco-dev-chapter-145.md)

`scalatarget.Precedence` at 4aa4a87 (1342). `scalatarget.Symbols` passes Dev's gate of 1351 (uncommitted at the chapter's close). Dev answers "Journal first".

### [Chapter 146 - The Scala Expression Renderer as a Definition](draco-dev-chapter-146.md)

Chapters 143–145 ride in 370ad89 with the symbol table (1351). `genscala.ValueSpellingOf` passes Dev's gate of 1362 (uncommitted at the chapter's close). Dev answers "Journal first".

### [Chapter 147 - The Remainder of #11, Estimated](draco-dev-chapter-147.md)

Chapter 146 rides in cb2e9d7 with the expression renderer (1362). `genscala.FormalSpellingOf` is recommended and not answered. Dev asks how many increments #11 still holds (the model's estimate: 40 to 50) and what follows them.

### [Chapter 148 - #11 Paused; DRACO as a Binary Dependency](draco-dev-chapter-148.md)

Dev pauses #11. The next work, a message data transformation ontology, is CUI and done elsewhere against DRACO as a thin binary dependency (release name `draco-0.1.0-beta.1`, none prepared). A consumer rehearsal outside the repository; its one gap fixed as `DomainBuilder.canonical` (direct run 1362, gate not run at the chapter's close). Dev answers "Journal first".

### [Chapter 149 - The Canonical Declarations Verified; Handoff to a New Session](draco-dev-chapter-149.md)

Chapters 147–148 written before the gate. Dev's gate passes for `DomainBuilder.canonical` (1362) and Dev directs a handoff to a new Claude Code session. The fix, the pause documentation and the two chapters ride in e11cd12.

### [Chapter 150 - A New Session; the Packaged Jar Carries draco.* Only](draco-dev-chapter-150.md)

The new session receives the handoff from Dev's pasted prompt and finds e11cd12 pushed. The example domains are left out of the packaged jar: one `build.sbt` setting, Dev's gate of 1362 and `sbt package`, 087aefd.

### [Chapter 151 - No Logging Configuration, No org.nexonix Classes](draco-dev-chapter-151.md)

Two more entries in the packaging filter: `logback.xml` (dfc57e1; a consumer with no logging configuration now gets logback's default) and the older `org.nexonix` classes (5502424), each at Dev's gate of 1362.

### [Chapter 152 - The Jar Holds draco Alone; the Dependency List, Measured](draco-dev-chapter-152.md)

Two dead `NullSourceContent` files deleted (fae896f, 1362): the jar holds `draco/` and `META-INF` alone. The consuming build's dependency list measured and written into the Scala guide, correcting the December 2 list (b5d42a2). Dev accepts a journal update.

### [Chapter 153 - The Journal Committed; the Build's Own List Trimmed](draco-dev-chapter-153.md)

Chapters 149–152 committed (a106059). Two trims of `build.sbt`: scala-swing, jline and evrete-dsl-java removed (a12e098), the test kit and circe-optics to test scope (89110f5), each at Dev's gate of 1362 with the package listing clean.

### [Chapter 154 - The Older org.nexonix Sources Deleted](draco-dev-chapter-154.md)

Nine old source files and the empty `TestRete` deleted, `circe-generic` out of the build (30544b3); the baseline moves to 1361 tests / 98 suites. The commit block was run from the app by an unintended click.

### [Chapter 155 - The Release Workflow, Dev's Correction, and a Fresh-Clone Rehearsal](draco-dev-chapter-155.md)

The release workflow attaches the thin jar (f9bd050); Dev corrects it — the thin jar is created in a clone in the service developer's environment, not supplied by a release — and the attachment is withdrawn (971faa7). Dev rehearses `sbt package` in a fresh GitHub clone and the steps go into the guide (9fb859f). Dev accepts a journal update.

### [Chapter 156 - The Build Version and the Commit in the Manifest](draco-dev-chapter-156.md)

The journal commit for chapters 153–155 (7b3c63f); the build version becomes `0.1.0-beta.1-SNAPSHOT`, naming the jar a clone builds (05a3717); `sbt package` writes `Draco-Commit` into the jar's manifest (31b773a), confirmed on the clean tree. Dev accepts a journal update.

### [Chapter 157 - Ontology Validation Rehearsed from a Consumer](draco-dev-chapter-157.md)

The journal commit for chapter 156 (341f5e1); a stand-in consumer's ontology is loaded beside Draco's from the thin jar and judged by the six core rules — quiet when clean, five planted faults each refused by name — and the steps go into the Scala guide (b33a47a). A hand-written validation operation is recommended.

### [Chapter 158 - The Judgment as a Definition, and No Scala Name Outside the Scala Domains](draco-dev-chapter-158.md)

Dev asks whether the Scala can be generated from a type definition, then gives a rule for names containing “scala”; `draco.ProblemsOf` and the declared name `empty` are built with generated Scala (9b020ff; 1371 tests / 99 suites) and the four remaining `ArrayBuffer()` values are authored `empty()` (e8ef07f). Dev accepts a journal update.

### [Chapter 159 - One Service for a Person and a Model, and Beta First](draco-dev-chapter-159.md)

The journal commit for chapters 157–158 (ee6c7f7); Dev corrects the reading of how an AI-assisted user authors — a model uses the same dreams service a person would, drake being how an increment is written — and decides “Accepted, beta first”; the three target guides are made drake-first, the Scala walkthrough as rehearsed.

### [Chapter 160 - The Release Notes for the First Beta](draco-dev-chapter-160.md)

The guide commit (5060e5b); the first release step is measured and the release notes for 0.1.0-beta.1 are written as their own commit (c3e8e6a), ahead of the version change and the tag. Dev accepts a journal update.

### [Chapter 161 - The First Beta Is Released](draco-dev-chapter-161.md)

The journal commit for chapters 159–160 (2e9cd3a); the release commit (8684d3e), gated, tagged `v0.1.0-beta.1` and pushed by Dev; the release workflow succeeds on every step and the release is published; `main` moves to `0.1.0-beta.2-SNAPSHOT` (b20a359). Dev accepts a journal update ahead of dreams.

### [Chapter 162 - The Dreams Point Is Saved for a New Session](draco-dev-chapter-162.md)

The journal commit for chapter 161 (8a580b8); the first dreams point — every Editor rule answers with a Problem and any Problem refuses the whole request — with a two-answer principle, refusal against guidance, recommended and not accepted; Dev saves the point for a new session and asks for the handoff, written with the initial prompt (ccbe7ac). The session ends.

### [Chapter 163 - The Handoff Is Received, and Development Moves to a dev Branch](draco-dev-chapter-163.md)

A new session receives the handoff, verifies the Editor findings against the definitions and restates the two-answer point for accept-or-correct; Dev asks first for a `dev` branch off `main`, snapshots there and a merge at a release; recommended with one rule, `main` receiving only fast-forward merges from `dev`, and accepted. The dreams point stays open.

### [Chapter 164 - The First Commit on dev; the Two-Answer Principle Accepted, and Its Core Carrier Withdrawn](draco-dev-chapter-164.md)

Dev's “Accept” is answered with the documentation commit for chapters 162–163, one correction stated first (`main` equals the last release from the next release on); Dev runs the blocks (dab1d30, the first commit on `dev`). The two-answer principle, refusal against guidance, is accepted; `draco.Guidance` as a core carrier beside `draco.Problem` is recommended and Dev backs off it, stating what `draco.Problem` is for and that dreams supports the CRUD commands by its own rules. Withdrawn, with one question about where those rules live.

### [Chapter 165 - The Dreams Layout: One Vocabulary, Two Outcomes, and Whose Rules Judge](draco-dev-chapter-165.md)

Dev lays out the dreams domains — Create, Read, Update, Delete in `draco.dreams.Dreams`, an Editor actor, a User actor, a UserCLI — and asks for conceptual refinement before any type is created. The answers join the commands in Dreams; Dev replaces a recommended three-kind answer with his own model (`create` a type name, `update` drake aspect fragments, Accepted or Denied with Problems, Problem rules owned by the target ontology); command rules in Dreams and Problem rules in the target; the target's rules as caller-supplied pairs; Dev's bridge rule, draco's rules applying until it switches the target to its own.

### [Chapter 166 - Fragment, Read, Delete, and the User Actor Keeps the Archive](draco-dev-chapter-166.md)

The bridge confirmed as a derivation mark with switch as replace. An update fragment is one keyword-headed section, merged by replacing its slot; `read` answers with the held definition; Dev's `delete` drops the name from the domain's `types` list and dictionary in one command and hides the archive's `.drake` and `.json` by a leading dot. Dev distinguishes the User actor from the acting user and makes the User actor own persistence. The Dreams command vocabulary is recommended as the first increment; Dev defers it until the journal carries the discussion.

### [Chapter 167 - The Journal Committed; the Dreams Command Vocabulary, and the Old Family Spelled in Full](draco-dev-chapter-167.md)

Dev's request to journal first is answered with chapters 164–166 and Dev runs the blocks (8d2ab5d). The Dreams command vocabulary is accepted and built, and the measurement the recommendation missed shows itself: the old family's bare `Create`, `Read`, `Update` and `Delete` are ambiguous once Dreams defines the same names, eleven tests on one message. Dev asks how the two sets differ and whether both are permanent; the answer is what each carries and what each knows, the old family scaffolding. Dev accepts the five spelled in full; gate 1400 green, 67a7e15.

### [Chapter 168 - The Dreams Answers; the Held Fact and Four Command Rules](draco-dev-chapter-168.md)

`Answer`, `Accepted` and `Denied` join the commands, the editor's `Accepted` fact spelled in full at six sites (gate 1419, 6f3f88b). The Editor's rewiring is given an order — command rules, application, the Editor, retirement — and its first point built: `Held`, the held ontology as a Dreams fact, and `CreateTaken`, `ReadUnknown`, `UpdateUnknown`, `DeleteUnknown` over `defines`, the correction from `holds` found while building (gate 1446, 6f555e9). The application is opened with one decision for Dev: what a created placeholder meets under draco's five rules.

### [Chapter 169 - A Created Type Is Complete in Its Initial Form; the Application, the Fifth Rule, and the Journal Again](draco-dev-chapter-169.md)

Dev answers with Source and Target: a type named alone is complete and stays complete under consistently ordered updates, so the recommendation to drop Completeness from the bootstrap is withdrawn and a `create` writes the initial form; Dev asks that a `create` update the domain as a `delete` does, and the first name in a package is the domain. The application lands as `proposal(held)` on the commands and `Drake.update` in the parser (gate 1450, 5d1938c); the fifth command rule, `UpdateMalformed` over `Drake.refusals`, completes the Dreams side (gate 1456, 5cd0500). The journal is recommended before the Editor; Dev: “Journal first”.

### [Chapter 170 - The Journal Committed; the Editor's Shape, and the Vocabulary Reverts to the User Family with Latent Kept](draco-dev-chapter-170.md)

Chapters 167–169 are committed (6b9a630). The Editor's rewiring over the Dreams vocabulary is brought as one design point and Dev corrects it twice: retiring the old user types would lose how the Generator interacts with the Editor, so the Generate path is preserved; and “I prefer Request over Command, it was oversight error on my part to introduce Command” — the vocabulary reverts to the old user and editor families, the Dreams-package types of December 19 becoming scaffolding to retire. `Latent` is kept against the recommendation to retire it: a domain's whole name skeleton, or the specifics of one type, never both; Dev confirms the read-back. The first increment of the reversion is recommended and left for Dev's answer.

### [Chapter 171 - An Idempotent Latent Is Opened; DomainDictionary Is a Type Again](draco-dev-chapter-171.md)

Dev opens a direction before accepting: no explicit CRUD reference in User, a `Latent` idempotent in its effect, interpreted by the Editor against the held ontology. Explored — not held comes into being, held alone is a read, sections replace slots, a member omitted from a re-declared skeleton is deleted, the Held/Unheld rules dissolve, a domain's removal the one corner — and not accepted, because Dev asks for a repair first: `DomainDictionary` should have stayed a type the ontology refers to when it was absorbed on October 9. Measured, accepted and built: `DomainDictionary from Dictionary(TypeName, DomainType)`, the ontology a plain type holding it beside `derivations`, every reader moved, the compiled engine fixed first after it wrote three files empty (gate 1462, f3448b6). The reading for members is then brought for accept-or-correct.

### [Chapter 172 - The Latent Reading for Members; Devolution, Withdrawn for Dereference; the Journal Again](draco-dev-chapter-172.md)

Dev accepts the `Latent` reading for members. For a domain's removal the recommendation to keep `Delete` for a domain alone meets Dev's principle that a domain is never deleted but devolves by the attrition of its types and is then demoted to a type in the preceding domain of the package namespace; read back as a declared demotion with one consequence flagged, and withdrawn the next morning for dereference: the action when a domain's `Latent` lacks types the Actual domain holds, never automatic for a domain, an explicit form for domains deferred indefinitely. The vocabulary of change is complete, nothing under it is built, and the journal is recommended before the Editor; Dev: “Journal first”.

### [Chapter 173 - The Journal Committed; the Rewiring's Order and Its First Point; the Handoff to a New Session](draco-dev-chapter-173.md)

Chapters 170–172 are committed (268664e). The reply gives the Editor's rewiring as five gated steps and recommends the first, the nine application globals moving from the scaffolding `Command` onto `user.Request`. Dev leaves it unanswered and asks when to hand off to a new work session and whether this session's context can continue without disadvantage — sent once, interrupted, and sent again in a continuation record. The answer: correctness is safe either way, judgment from compacted summaries is the disadvantage, and a verified boundary at the start of a thread is the moment; Dev: “Hand off now, I accept your recommendation.” The handoff is prepared with the new session's prompt and committed (1d4b133).

### [Chapter 174 - The Handoff Is Received; the Application Globals Move onto Request](draco-dev-chapter-174.md)

A new session receives the handoff, verifies the first point's measurement against the tree and restates it; Dev accepts with the first button. The nine globals move verbatim into `Request.drake`, with one correction forced by a gate: the five sites read `Request.…` bare and recorded, the compact form's spelling of a unique name, not in full. Direct run and Dev's gate 1462; the first commit block is refused by git, an untracked record under a pathspec, and the corrected one lands as beca13b. Step (2) is measured and put as one point: `Latent` re-shaped to Dev's meaning.

### [Chapter 175 - Latent Re-shaped to Dev's Meaning, Reading the Held Ontology by the Five Cases](draco-dev-chapter-175.md)

Dev accepts. `Latent` becomes a concrete request — `name`, `members`, `sections`, a factory — whose `proposal` reads the held ontology by the five accepted cases through the globals on `Request`; `Create` and `Update` derive `Request` directly. The build shows two facts: the application is lazy, so a refused section raises on the first read of the member it would have changed, and Evrete skips the insert of a fact type no rule declares. `LatentTest` is the 104th suite; gate 1468, cf1fb73. Step (3) is measured and put: the parser's refusal as data on a `Latent`, and `LatentMalformed` in the editor.

### [Chapter 176 - The Parser's Refusal as Data on a Latent; LatentMalformed, the Editor's One Command Rule](draco-dev-chapter-176.md)

Dev accepts, typed. `Latent` gains `present` and `refusals`, its `proposal` applying sections only when nothing is refused, and `editor.LatentMalformed` denies a malformed `Latent` with one Problem per reason, the Editor's twelfth rule and tenth member. The first full run fails one pin of the Editor's member count; the second passes 1473. A permission grant delivered by the app is answered: the edit had already gone through. Gate 1473, 04b0c1e. Step (4) is measured as two independent pieces and the first is recommended: the Dreams-package scaffolding of December 19 retired, with the spellings it forced.

### [Chapter 177 - The December 19 Scaffolding Is Retired; How the Canonical Domains' Specifics Reach the Editor](draco-dev-chapter-177.md)

Dev accepts. Fourteen trios are deleted, Dreams lists Initialization alone, the forced spellings revert to the compact form in nine trios, three suites go and ProposalTest becomes `user.RequestTest`; the run is 1392, two below the prediction, CommandRulesTest having held fifteen tests. Gate 1392; the commit takes no pathspec, deletions and a rename being staged, and lands as ceab043 with 82 files. The second half's question is put first: a `Latent` carries names and drake text while Initialization sends whole definitions. Measured — the order needs definitions, a whole surface is one section, the skeleton must come first — and recommended: Initialization keeps its definitions and sends a skeleton, then one whole-surface `Latent` per definition.

### [Chapter 178 - Initialization Sends Latents; a Gate Fails on a Fixed Wait; the Bounded Wait; the Journal Again](draco-dev-chapter-178.md)

Dev accepts. Initialization sends 182 `Latent`s over the eighteen canonical domains, every one accepted by the Editor as it stands; a definition held from a `Latent` is the parsed form, unrooted. The direct run passes 1393; Dev's gate two days later fails one example actor test the increment does not touch, on a fixed 300 ms wait. Read as a race from measurement, with a slip owned (load processes left running five minutes), and answered on Dev's acceptance by a bounded wait in the six tests of that shape, the two aerial tests counting processed messages because their sink is written only on stop. Gate 1393 on December 28; two commits are handed over (83696c4, ce83a34). The journal is recommended before the next rewiring point; Dev: “Journal first”.

### [Chapter 179 - The Journal Committed; Initialization Takes the Definitions Flat; the Verbs' Retirement Measured](draco-dev-chapter-179.md)

The journal update for chapters 173–178 is reported, with its own file count corrected in the same message, and lands as aa1c22a. The next point is measured as two pieces: for Initialization the user `Create` is only a carrier, and the definitions already say what it says — exactly 18 of the 164 canonical definitions self-declare, and grouping by the domain pointer reproduces every domain's members in order. Dev accepts the first piece. Initialization takes `definitions [TypeDefinition]` and reads the domains from them, sending the same 182 `Latent`s; InitializationTest gains one test, so the gate is 1394, one more than the reply had said. Dev compacts the session by hand and commits 962cd34. The retirement is then measured and probed — every one of EditorTest's verb cases is reached through the Editor with `Latent`s alone — and recommended in one increment with three consequences stated: a name not held comes into being, Uniqueness is not reachable through a `Latent`, and no request removes a domain.

### [Chapter 180 - The Explicit Verbs and the Four Held/Unheld Rules Are Retired; Step (4) of the Rewiring Is Complete](draco-dev-chapter-180.md)

Dev accepts. Eight trios are deleted — `Create`, `Read`, `Update`, `Delete` and `CreateHeld`, `ReadUnheld`, `UpdateUnheld`, `DeleteUnheld` — the Editor lists six members and registers eight rules, `User` lists four, and three suites are restated over `Latent`. The first full run fails three lower-bound pins on corpus size, restated; the figure is 1354 where about 1352 was estimated. Two observations are reported and not acted on: a section sent again re-delivers an equal ontology, and a skeleton cannot dereference a domain's last member. Gate 1354; 43 files land as 795c597. A request is now a `Latent` or a `Generate`, and step (4) is complete. The journal is recommended before step (5); Dev: “Journal first”.

### [Chapter 181 - The Journal Committed; the Bridge: a Target Is Judged by Draco's Rules until It Holds a Bridge, Then by Its Own](draco-dev-chapter-181.md)

The journal update for chapters 179–180 lands as a32b8db. Step (5) opens with the bridge Dev settled on December 18–19, read against what is built: the Editor builds one knowledge at start, not one per command as the December reply had said, so the two rule sets are two knowledges built once; a rule definition deriving another type is accepted through `Latent`s and refused when the parent's domain is not held. Dev accepts three readings with it: the bridge's own message is judged by draco's rules, a held bridge with no pairs does not switch, and the ownership check comes next. Built: the abstract mark `draco.dreams.user.Bridge`, `Accepted.bridged`, the Editor's fifth factory parameter `problemRules` and a second knowledge that judges instead of draco's once the mark is held. The session is compacted inside the build. Gate 1361; 21 files land as 738cbd3. One figure in the reply, the number of messages Initialization sends, was derived and is wrong.

### [Chapter 182 - Ownership of the Supplied Problem Rules: Rules First, the Bridge Last](draco-dev-chapter-182.md)

The point the bridge left flagged is brought as a question of when it is judged, December's “a Problem at minting” being unable to hold for an ontology that starts empty: one Editor rule over the ontology a message would produce. Reasoned from the definitions and unprobed, as the reply says. Dev accepts. `draco.dreams.editor.ProblemRuleUnowned`, in both of the Editor's knowledges, denies the bridge while a supplied rule is not yet held as a rule and denies a skeleton that drops one afterwards; it generates and compiles as first authored. The bridge test is restated to declare its rule first. Gate 1368; 15 files land as bd12a87. Two of step (5)'s three pieces are in place, and the journal is recommended before the User actor and persistence; Dev: “Journal first”.
