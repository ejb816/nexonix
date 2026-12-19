# Chapter 166 - Fragment, Read, Delete, and the User Actor Keeps the Archive

**Session date:** December 19, 2026 (continues ch.165)
**Topic:** Dev confirms the bridge as a derivation mark with switch as replace (“Let's try it”); the four undiscussed parts of the layout are listed and Dev takes the fragment first. An update fragment is one keyword-headed section of the drake surface, merged by replacing the held definition's slot (accepted). `read` answers with the held definition or a Problem; for `delete` Dev's own form stands — the name leaves the domain's `types` list and dictionary in one command, and in the archive of the target ontology the `.drake` and `.json` take a leading dot. Dev distinguishes the "User actor", part of dreams, from the "acting user", a human or AI model, and makes the User actor responsible for persisting the target ontology's definitions. The first increment, the Dreams command vocabulary, is recommended; Dev defers it until the journal carries this discussion.

**Provenance:** Original Claude Code session `a235244f-e210-44ed-85b7-14020818fc66`, extract records 21–31; see the [bounded extract](sources/claude-2026-12-13-to-19-dreams-discussion.jsonl) and [retrieval audit](sources/claude-2026-12-13-to-19-dreams-discussion-audit.md). Assertive prompts and completed replies are verbatim apart from surrounding whitespace. No responsive record and no compaction boundary falls in this chapter's range; no next-step box precedes any Dev message in it, every reply ending in a question in its own text. Tools, reasoning, intermediate progress and compaction summaries are excluded. Session dates use America/New_York; timestamps are UTC; a source line is cited with the first eight characters of its session. The closing Status is a sourced maintenance summary, not dialogue.

---

**[Dev]** *2026-12-19T16:31:20.415Z; source a235244f line 909; extract record 21*

The bridge as a derivation mark, and switch as replace, seems to match what I suggested. Let's try it.

---

**[Claude]** *2026-12-19T16:31:49.243Z; source a235244f line 937; extract record 22*

Recorded: the bridge is a derivation mark and the switch replaces.

**Before "try it" becomes a type, where this sits.** You asked to refine the layout conceptually before any dreams definition is created, and four parts of it have not been discussed yet. I list them so you can see the size of what is left, not to open them now:

- what an `update` fragment is, and how it merges into the held definition;
- `read` and `delete`, which I expect to be short;
- User as an actor receiving answers, where today the answer goes to a consumer function;
- UserCLI, the interface between a person or a model and the User actor.

**Why the order matters for building.** The bridge cannot be the first thing authored. It presumes the Editor assembles its knowledge from the target's pairs, which presumes the commands and answers in Dreams, which is a move of eight definitions out of User and a new message type on the Editor. The first increment is that vocabulary, and the fragment is the one undiscussed part that shapes it, since `update` carries the fragment.

**My recommendation:** take the fragment as the next conceptual point, treat `read` and `delete` in the reply after it, and start authoring with the Dreams vocabulary once those three are settled, leaving the User actor and UserCLI to be discussed while the Editor side is built. If you would rather begin authoring now, the Dreams vocabulary is still the first increment, with `update` carrying its fragment as opaque drake text until the fragment is settled.

Shall I bring the fragment next, or begin the Dreams vocabulary now?

---

**[Dev]** *2026-12-19T16:40:17.423Z; source a235244f line 942; extract record 23*

Bring the fragment next

---

**[Claude]** *2026-12-19T16:40:50.836Z; source a235244f line 973; extract record 24*

The parser already answers most of this, so the point is short.

**What the parser does with a surface.** After the header, `Drake.parse` is a flat loop over keyword-headed sections: `modules`, `uses`, `extensible`, `elements`, `globals`, `factory`, `domain`, `super`, `source`, `target`, `types`, the rule's `variables`, `conditions`, `action`, the actor's `messageType`, `start`, `message`, `signal`, and `codec payload`. Each keyword reads its section and assigns one slot of the definition. A keyword met twice assigns the slot twice, and the second value stands; only `codec` refuses a repeat. The sections are independent of one another and of their order.

**The point: an update fragment is one keyword-headed section, and merging is assigning its slot.** A fragment parses with the section's own reader, which exists today, and lands in the held definition's slot, replacing what was there, whether the slot was empty or not. That is your "new or replacement" with no second mechanism: a slot the fragments do not mention is kept, and a slot is cleared by a section with an empty body, `elements []`. The header counts as a fragment too, `type X from Parent`, since derivation and formals are slots like the others. An `update` carries one or more fragments as drake text; the Editor parses them starting from the held definition instead of from nothing, which is the one parser change, and a fragment that does not parse is a Problem from the Dreams command rules, so the update is Denied before the target's rules see it.

**What this grain costs.** The element is finer than the section, and an author changing one of eight elements resends the `elements` block whole. I would accept that for now: it keeps the fragment equal to what the parser already reads, and an element-level fragment can be added later as a section of its own if authoring shows the need.

Does the section as the fragment, merged by replacing its slot, match what you meant by an aspect fragment?

---

**[Dev]** *2026-12-19T16:58:51.826Z; source a235244f line 984; extract record 25*

Yes, the section as the fragment matches

---

**[Claude]** *2026-12-19T16:59:18.710Z; source a235244f line 998; extract record 26*

Recorded. Now `read` and `delete`, together as promised, since each is a name and an outcome.

**`read` names a type and answers with the definition as held.** The name is looked up as the ontology keys it, by name and package, parameters free, its domain found by the package. Present: Accepted, carrying the held definition. Absent: Denied, with a Problem naming it. Nothing changes and no rules of the target fire, since nothing was applied. One shift from today: Read currently names a domain and returns the domain with its members; under your model a domain is a definition like any other, keyed in the ontology, so reading a domain's name returns the domain's own definition, whose `types` list names the members, and each member is a read of its own. One answer, one definition, at every grain.

**`delete` names a type and removes it, judged like an update.** Absent: Denied, with a Problem naming it. Present: the name and its definition leave the domain dictionary, and the target's Problem rules fire over the result, which is what catches a dependent. Under draco's rules that is DerivationResolvable, naming the member whose parent is gone, and Completeness, naming the domain still listing the deleted member in `types`. Any Problem: Denied and nothing changed. Otherwise Accepted, carrying the definition as it was held, so the user has what was removed. Deleting a domain's own definition deletes the domain, and its members with it, under the same judgment.

**One consequence I want to say aloud rather than decide.** The ordering this imposes on an author: to delete a member cleanly under draco's rules, the domain's `types` section is updated first, then the member deleted. That is two commands where a person might expect one. It follows from the grain of the commands and the rules owning the judgment, and I would leave it so.

Do `read` and `delete` as stated match, with that two-step consequence accepted?

---

*(Context, not dialogue — the message below is typed and reproduced as typed, “it domain's” included.)*

**[Dev]** *2026-12-19T22:29:01.208Z; source a235244f line 1003; extract record 27*

I suggest delete primarily involves removing the type definition key/value from it domain's type dictionary by updating the list of types in domain type definition, plus adding a "." at the beginning of the filename of the drake and json type definition where ever those files are stored in the archive of the target ontology.

---

**[Claude]** *2026-12-19T22:29:21.223Z; source a235244f line 1009; extract record 28*

That changes two things I had, both for the better.

**Read back.** `delete` is one command, not two: it removes the name from the domain definition's `types` list and the entry from the domain's dictionary together, so the domain is consistent after it and Completeness has nothing to say. The target's rules still judge the result, so a dependent elsewhere still denies it. And the definition is not destroyed: in the archive of the target ontology its `.drake` and `.json` take a leading `.`, hidden, kept, and recoverable by taking the dot off. That fits a fact already in the framework: sbt never copies a hidden resource and the loader finds a definition by its name, so a dotted file is invisible to every loading path and no special case is needed to keep it out.

**The one point this opens: the archive, and who writes it.** Until now the Editor has held the ontology in memory and written nothing; your decision of October 5 was that the consuming project owns persistence. Your sentence puts a file rename inside `delete`, and the same reasoning gives `create` a new pair of files and `update` a rewrite of them. So the archive is the ontology's files on disk, and some actor writes them on every accepted command.

I would keep it out of the Editor. The Editor judges and holds; the answer it returns is Accepted with the definition as now held, or as it was for a delete. The **User actor** applies an Accepted answer to the archive: writing the surface and its parsed carrier for a create or update, and dot-prefixing the pair for a delete. That keeps October 5 true, since the User actor is the consumer's side of the conversation and knows where its files are, and it keeps the Editor free of paths, so the same Editor serves an ontology that has no archive at all, a test or a transient session. The archive's location is then a parameter of the User actor, not of Dreams.

Does the User actor as the writer of the archive match, with the Editor holding and never writing?

---

**[Dev]** *2026-12-19T22:49:01.852Z; source a235244f line 1019; extract record 29*

Let's make an explicit distinction between "User actor" which is part of dreams and "acting user", which could be either a human or AI model agent interacting with the User actor. It makes sense that the User actor be responsible for the persistence of all the type definition data for the target ontology, as it is in the position to intercept the delete response and add the dot prefix on the filename when Accepted. The acting user has no need to know about how delete is handled by the framework.

---

**[Claude]** *2026-12-19T22:49:35.671Z; source a235244f line 1035; extract record 30*

Agreed, and the two words are now fixed in the session memory: the **User actor** is the dreams actor, the **acting user** is the person or model talking to it through UserCLI. The User actor owns persistence of the target ontology's definitions, the Editor holds and judges and writes nothing, and the acting user sees Accepted or Denied and never the dot.

**Where the conceptual pass stands.** Settled: Dreams holds commands and answers; create is a name, update is sections, read and delete as above; two outcomes with Problems; command rules in Dreams, Problem rules owned by the target, supplied as pairs; draco's five until a bridge; the User actor persists. Left for discussion while building: UserCLI, and the User actor's message side beyond persistence.

**The first increment, for accept-or-correct: the Dreams command vocabulary.** Five definitions in `draco.dreams.Dreams`, authored in drake with the new shapes and nothing wired to them yet:

- an abstract head, which I would name `Command`, free across the corpus and your own word for them;
- `Create` with `name TypeName`;
- `Read` with `name TypeName`;
- `Update` with `name TypeName` and `sections [Text]`, each a fragment as drake text;
- `Delete` with `name TypeName`.

Dreams lists them beside Initialization. The old `Create`, `Update`, `Read`, `Delete`, `Latent` and `Request` in User stay in place for this increment, so the Editor keeps running on them and every existing test holds; they retire when the Editor is rewired to Dreams, two increments on. The names collide across the two packages only by simple name, and the §6 rule makes that a real cost: a bare `Create` in any body would be ambiguous while both exist, so the new bodies spell nothing bare that the old ones also define, and the overlap is short-lived. Scope: five trios, Dreams' list, the five per-type gates each and one focused suite for the record shapes and codecs; parse scope 138 + 78, GenDrake unchanged since Dreams is mods. `Generate` stays in User untouched; whether it becomes a fifth Dreams command is a point for when the Editor is rewired.

Shall I build the Dreams command vocabulary as stated?

---

*(Context, not dialogue — the message below is the open turn of this extract: its reply, the journal update that wrote this chapter, lies outside the frozen prefix.)*

**[Dev]** *2026-12-19T22:55:25.955Z; source a235244f line 1046; extract record 31*

This is a good point to make sure that the discussion in this session gets into draco-dev-journal as close to verbatim as possible (allowing for possible compaction of the context), while also deferring building the Dreams command vocabulary until the journal text is updated.

---

## Status

THE CONCEPTUAL PASS OVER THE DREAMS LAYOUT IS NEARLY COMPLETE; THE FIRST INCREMENT IS RECOMMENDED AND DEFERRED FOR THE JOURNAL. SETTLED IN THIS CHAPTER, each on Dev's word: (1) THE BRIDGE as a rule deriving one abstract Dreams type, the Editor's mark `holds` over the derivation edges the ontology projects, and “switch” as REPLACE — after the bridge only the target's supplied pairs fire, a target keeping a core rule by supplying it (“Let's try it”). (2) THE FRAGMENT: an `update` fragment is ONE KEYWORD-HEADED SECTION of the drake surface, the header `type X from Parent` included, parsed by the parser's existing section reader; the merge REPLACES the held definition's slot, an unmentioned slot kept and `elements []` clearing one; the one parser change is parsing from the held definition instead of from nothing; a fragment that does not parse is a Dreams command-rule Problem, Denied before the target's rules run; element-level fragments deferred (“Yes, the section as the fragment matches”). (3) `read`: a name looked up as the ontology keys it, by name and package, parameters free; Accepted with the held definition, Denied with a Problem naming an absent one; nothing fires; a domain's name reads the domain's own definition, each member a read of its own (recommended, not separately confirmed; Dev's next message corrected `delete` alone). (4) `delete`, Dev's form: “removing the type definition key/value from it domain's type dictionary by updating the list of types in domain type definition, plus adding a "." at the beginning of the filename of the drake and json type definition where ever those files are stored in the archive of the target ontology” — ONE command, the target's rules still judging dependents, the pair hidden and kept (sbt and the loader never see a dotfile). (5) THE WORDS: the “User actor”, part of dreams, and the “acting user”, “either a human or AI model agent interacting with the User actor”; the USER ACTOR is “responsible for the persistence of all the type definition data for the target ontology”, intercepting an Accepted delete to add the dot; “The acting user has no need to know about how delete is handled by the framework.” The Editor holds and judges and writes nothing. LEFT for discussion while building: UserCLI; the User actor's message side beyond persistence; `Generate`'s fate when the Editor is rewired. THE FIRST INCREMENT, recommended and NOT yet accepted: the Dreams command vocabulary — an abstract `Command` head and `Create` (`name TypeName`), `Read` (`name`), `Update` (`name`, `sections [Text]`), `Delete` (`name`) in `draco.dreams.Dreams`, listed beside Initialization, nothing wired, the User request family left in place until the Editor is rewired; `Command` checked free across the corpus. THE OPEN TURN: Dev's request that this discussion reach the journal as close to verbatim as possible, deferring the vocabulary until it does — answered by the documentation commit that wrote chapters 164–166. Documentation only; no sbt; the baseline stays 1371 tests / 99 suites. The owning issue for the dreams thread is GitHub #12, the tracker untouched. #11 paused; PON suspended; activation and .dcon deferred; nothing here describes the service's message domains.
