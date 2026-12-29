# Dreams Name Skeleton

Established October 7, 2026, before the next authoring increment. Three empty,
definition-backed domains name the layer surrounding the Draco core:

| Domain | Intended direction; no members implemented yet |
|---|---|
| draco.dreams.Dreams | Construction and evolution of Draco-defined systems. Since 2026-10-12: `Initialization`, the endogenous client (below). |
| draco.dreams.editor.Editor | Definition-authoring operations and editing workflows. Since 2026-10-09: Actual and the Editor actor; since 2026-10-15: `Accepted` and four intent RULES — `CreateHeld`, `UpdateUnheld`, `ReadUnheld`, `DeleteUnheld` (below), RETIRED on 2026-12-28; since 2026-12-24 `LatentMalformed`. Six members today: `Accepted`, `Actual`, `Generated`, `GenerateRequested`, `LatentMalformed`, `TransformBinding`. |
| draco.dreams.user.User | User-facing participation and interaction. Since 2026-10-12: the editing REQUEST vocabulary — the abstract `Request` family (2026-10-13): `Create` and `Update` over the abstract `Latent` shape, `Read` and `Delete` — the four verbs RETIRED on 2026-12-28 — and the abstract `Response` (below). Four members today: `Generate`, `Latent`, `Request`, `Response`. |

Each domain has a canonical Drake/JSON/generated Scala trio under
src/mods/{resources,scala}/draco/dreams. The build's existing staging paths already
compile and load them; no new dependency or build project is needed.

The domains are ontology peers. Package nesting adds neither a super-domain edge
nor membership in Dreams or Draco. Compose them explicitly with Draco and Service
when building a DomainOntology. Dreams has empty membership; User holds the two request
types and, like Dreams, no rule, actor or codec aspects; Editor is described below. This increment adds no editing behavior, user model, authentication,
persistence, activation or changes to the ZeroMQ bridge.

The former handwritten src/main/scala/draco/dreams/Dreams.scala scaffold is replaced
by the generated Dreams in src/mods, preserving its fully qualified name without a
duplicate declaration. The old draco.dreams.Service trait and draco.dreams.orion
scaffolds remain in src/main. They have no corresponding domain trios or registration;
draco.dreams.Service is not an alias, parent or replacement for draco.service.Service.
No behavior or dependency on those legacy scaffolds is introduced here.

The next authoring design can use Editor for application operations while retaining
reusable capabilities in draco.service.Service and validation/dictionary primitives
in core. Detailed message, actor and configuration shapes still need implementation;
the [agreed Service plan](../service/README.md) remains the planning reference.

## The first authoring slice (2026-10-09)

Editor is a domain of one member (two until 2026-10-12, when Latent moved to User) and
an actor. A **Latent** is one domain in candidate form: its definition plus its
members' definitions. An **Actual** is the same definitions with the problems found,
accepted iff there are none; its populated DomainType is derived (`domain`), not
carried, so the Actual stays JSON-codable; since 2026-10-12 it derives User's
`Response`. The **Editor actor** takes an initial DomainOntology, a consumer of
Response and (since 2026-10-12) a consumer of DomainOntology; per Latent
it composes the candidate through core's `Domain(definition, members)` factory, builds
the ontology that would result, and fires core's own rules — Completeness,
SelfDeclaration, DerivationResolvable, CollectProblems — over the candidate's populated
members in a fresh stateful session. It never consults the classpath and never mutates
the ontology it was given. Since 2026-10-12 it HOLDS the accepted ontology: each Latent
is judged against `accepted.including(candidate)` — including replaces a domain of the
same name and package, so a resubmission is an update — with every composed domain and
definition in working memory and the five core rules firing (Uniqueness refuses a name
owned by more than one domain); the state is swapped only when every rule is quiet.
The grown ontology reaches the caller through the factory's `ontology` consumer, after
the Actual, on every acceptance and never on a rejection: the ontology has no codec, so
it cannot ride a message or the Actual, and a caller keeping its last delivery holds the
current state (the initialization client's first design point, settled 2026-10-12).
The editing interface is Dev's CRUD reading (2026-10-12): **User defines the requests,
Editor the responses.** Latent is the Create/Update request — the ontology decides which,
by identity — and Read and Delete are later request types. Since 2026-10-13 the requests
are a FAMILY: `Request`, abstract (no elements, no factory), is the Editor's message type;
Latent derives it; the Editor's message body dispatches by `case latent draco.dreams.user.Latent [ … ]`,
the corpus's first cross-package case dispatch, with the generator's own catch-all for a
Request that has no branch yet. `Read` is the second branch (2026-10-13): it names one
domain by TypeName (name and package, parameters free, as definitions are keyed) and is
answered through the same Response consumer — an Actual of the domain's definition and
members as the accepted ontology holds them, or an Actual with a stub definition, no
members and one Problem naming the domain when the ontology owns none. A Read never
touches the state and never delivers an ontology; the ontology has no codec, so a user
reads it one domain at a time. `Delete` is the third branch (2026-10-14): it names one
domain, the ontology that would result comes through core's `excluding` (the inverse of
`including`), and the same five rules judge the whole of it — a domain nothing depends on
is removed and the shrunk ontology delivered, a domain another derives from is refused
naming the dependent, an unowned domain is refused with one Problem; the Actual carries
the domain as the ontology held it. Draco itself cannot be deleted while anything derives
from its root. The judgment is one global on the Editor, `judge(rules, provisional)`,
shared by the Latent and Delete branches — the first `globals` section on an
actor-minting type.

Since 2026-10-14 the family reads as four verbs. Dev asked why User had Read and Delete
but not Create and Update; the only reason was history (Latent was named for its content
before the CRUD view), and it hid a real difference: a Create of an existing name was a
silent update, an Update of a misspelled name a silent creation. `Latent` is now the
abstract candidate SHAPE — `definition` and `members`, no factory — and `Create` and
`Update` derive it, each with a factory. The Editor's Latent branch became two: a Create
is refused when the accepted ontology already owns the identity, an Update when it does
not, and both are otherwise judged through `including` by the shared `judge`. A second
global, `holder(ontology, typeName)`, is the Presence lookup all four branches share. The
initialization client sends Creates; Latent has no codec, so the client's `domains` are
typed by `Create`.

## Editor-domain rules, the actor thinned (2026-10-15)

Dev observed that the dreams domains carried no rule aspects — only an actor firing core's
five rules — while the Editor had grown judgment of its own in actor code. Now the editing
knowledge is RULES. Core's `DomainOntology` gains `holds(typeName)` and `holding(typeName)`,
a domain by identity as a Boolean and as a Presence. User's `Request` declares three
bodiless dyns every verb implements: `proposal(accepted)`, the ontology the request asks
for (Create/Update: `including` the candidate; Delete: `excluding`; Read: the accepted
ontology itself), and `subject(accepted)` / `contents(accepted)`, what the Actual reports
on. Editor gains `Accepted` — the accepted ontology as a fact, distinct from the raw
provisional `DomainOntology` the core rules join, so exactly one DomainOntology fact is in
working memory — and four rules, `CreateHeld`, `UpdateUnheld`, `ReadUnheld` and
`DeleteUnheld`, each joining its verb with the Accepted fact on `holds(identity)` and
inserting the Problem. The Editor actor is the membrane: nine patterns build its
knowledge; per message it binds the proposal, subject, contents and whether anything
changes (strictly, before the swap), inserts the request, the Accepted fact and the
proposed ontology with its domains and definitions, fires, swaps the state only when
quiet, and delivers the Actual and — on an accepted change — the ontology. No case
branches, no globals: which rule matches is the dispatch. Carrying the ontology as a fact
needed the generator's codec eligibility to become transitive (DRACO.md §6). `Response` in User is the
abstract reply, `problems` and `accepted`, elements without a factory; Editor's Actual
derives it (`from draco dreams user Response`, the corpus's first cross-package `from`),
so a user consumes `User.Response` and never names `Editor.Actual`, and the dependency
between the two domains runs one way — Editor depends on User, stated by the derivation
edge the ontology already projects. A cycle would have been an ontology edge a Haskell
module pair cannot express. The endogenous initialization client is draco acting as its
own first User.
Latent and Actual operate on domains; the ontology is built from domains and their
relationships, and the Editor's state is draco's own innate ontology, so acceptance
never generates or activates anything. Two core changes carry this: `DerivationResolvable` resolves every named
parent against the `DomainOntology` fact in working memory, and `SelfDeclaration`
compares the whole TypeName.

DreamsTest covers the two empty anchors because the main-corpus gates do not scan
staged draco definitions: five tests per domain plus one combined composition test
with Editor, Draco and Service. EditorTest covers the Editor trio and the actor's
behaviour: acceptance with a populated domain, the three problem kinds, ordering
and non-mutation, and the JSON round trip. The direct compiled-class probe passed 555 tests / 7
suites with unchanged parse scope, surface loss and GenDrake counts. Dev's October 7
full sbt run passed 701 tests / 50 suites with zero failures/aborts, unchanged
report-only baselines and zero pending mods actors in the file-only Drake report.

## The endogenous initialization client (2026-10-12)

`draco.dreams.Initialization` is Dreams' first member: draco acting as its own first
User. It lives in Dreams because it must name both User (its requests) and Editor (the
actor it drives), which neither of those may do without re-creating the cycle the
abstract Response removed. It takes the canonical DEFINITIONS as one flat list (since
2026-12-28; the old candidate `Latent`, then a `Create` per domain, carried them before) —
supplied, never loaded: the consuming project owns persistence; `InitializationTest`
supplies them from the resource tree through DomainBuilder. It reads the grouping from the
definitions themselves (`domains`: the definitions that self-declare; `members(domain)`:
the supplied definitions whose domain pointer names it; a definition whose domain is not
supplied is not sent) and ORDERS the domains from the definitions (Dev: "the
computed dependency order from an empty ontology"): `owns`, `parents` (named parents
outside the Latent), `ready` (every parent some supplied domain owns is already placed)
and `order`, a recursive dyn placing a wave at a time, the supplied order kept within a
wave, a parent nobody supplied treated as no constraint (the Editor refuses it), the
remainder appended unchanged when no wave forms so a cycle cannot hang it. Every loaded
definition is rooted at DracoType, so Draco alone is the first wave. `editorType` mints
the Editor over `DomainOntology()` with the client's own consumers, `note` and `keep`;
`run(editor)` sends `messages` — since 2026-12-25 `Latent`s in Dev's meaning, per ordered
domain its skeleton and then one whole-surface `Latent` per definition; `mut ontology` holds the last delivery, and
`complete`/`accepted` read the state. Nothing is hand-listed: a new corpus domain never
means editing the client. Its first run refused Format, XML, JSON and Value: `Format(F)`
self-declares bare, as its members point at it, so `SelfDeclaration` now compares name and
package with parameters free (the Uniqueness principle). The run then accepts all 18
canonical domains, and the ontology it builds defines the client itself.

## Explicit generation (2026-10-15)

Dev accepted Generate → Generated, then factory-supplied executable transform bindings.
User gains Generate (`domain`, `transform`: TypeNames); Editor gains Generated (those names,
Emissions, inherited Problems), TransformBinding and the fifth rule GenerateRequested.
Editor now has nine members and ten validation patterns. Its fourth factory argument,
`transforms`, defaults to empty; existing initialization deliberately supplies no bindings.

A binding holds the transform domain, its super-domain snapshots and explicit pairs of each
rule's concrete definition and executable RuleType. The caller supplies that association:
RuleType itself reports the generic Rule definition, and no reflection or runtime compilation
is used. The binding must match all held domain/member definitions and contain every rule
from its domain chain. Missing/duplicate bindings, unheld names, a non-transform and changed
snapshots yield Problems. Supplied executable code remains trusted caller input.

For GenDrake, supply the GenDrake and generator.Generator domain snapshots, and pairs
`(Emit.typeDefinition, Emit.ruleType)` and `(EmissionReceived.typeDefinition,
EmissionReceived.ruleType)`. Both snapshots must be held in the Editor's ontology; its
other dependencies, including DrakeTarget, must also be present for core validation.
GenScala is not yet migrated and has no supplied binding.

GenerateRequested queues a response function. After core and Editor validation finish and
the validation session closes, the actor invokes it with the collected Problems. A quiet
result runs the supplied rules in a fresh default-mode session over the requested domain's
own definition and members, collecting one Emission per definition. Failed execution or an
emission-count mismatch returns a refused Generated without partial output; finally closes
the session. Repeated requests start fresh. Generate/Generated codecs round-trip; the
transitive codec check normalizes neutral Text to its target spelling when inspecting
Emission. No files are written, no ontology is changed or delivered, and nothing is activated.
Acceptance alone never executes a binding. GenerationTest covers this operation alongside
the staged trio gates in DreamsTest and EditorTest. Dev's full gate passed 782 / 55, every report-only headline unchanged.

## Explicit resolution scope (2026-10-20)

Generate uses the Editor's held DomainOntology to resolve short type names before executing
the transform. TransformBinding.nameBindings supplies explicit primitive/host aliases as
[(Text, TypeName)]; the empty default grants none. Unknown/ambiguous names and duplicate
bindings return Generated Problems with no emissions. GenDrake uses that operation scope
to emit short names wherever they retain the same identity. Local self/formal names bind
first; there is no classpath name-discovery fallback. Existing standalone GenDrake sessions
without a scope retain their qualified bootstrap emission. See README for scoped Drake,
JSON and Scala API examples. Direct full probe: 835 passed, every headline unchanged.
Dev's October 20 full gate confirmed 835 / 58, zero failures or aborts, every headline
unchanged and zero pending mods actors.

## The Latent reading; the explicit verbs retired (2026-12-24 to 2026-12-28)

The sections above are dated and describe each increment as it was built. What stands
since 2026-12-28:

A request is a `Latent` or a `Generate`, each deriving `Request`. A `Latent` (Dev's meaning,
accepted for members on 2026-12-22) is a declaration of state the Editor reads against the
ontology it holds: `name` with `members` is a domain's name SKELETON; `name` with `sections`
is one type's specifics, each section a keyword-headed fragment of the drake surface that
replaces its slot of the held definition (a whole surface is one section); `name` alone
names what is held or what comes into being.

- A name not held with members: the skeleton, every name in its initial form (its name and
  domain line), the domain found by the name's package.
- A held name with members: the skeleton re-declared; a listed member not yet held comes
  into being, a held member no longer listed is DEREFERENCED.
- A held name with sections: its slots replaced from the held form.
- A held name alone: a read; nothing changes and no ontology is delivered.
- A name not held alone: it comes into being in its initial form.

The verbs `Create`, `Read`, `Update` and `Delete` and the intent rules `CreateHeld`,
`ReadUnheld`, `UpdateUnheld` and `DeleteUnheld` are deleted: there is no verb left for the
held state to contradict, so a declaration sent again is no Problem. The Editor registers
eight rules: core's Completeness, SelfDeclaration, DerivationResolvable, Uniqueness,
FactDisjointness and CollectProblems, which judge every proposal as before; `GenerateRequested`;
and `LatentMalformed`, which denies a Latent carrying a section the parser refuses, one
Problem per reason, the held state unchanged.

What follows from the reading, each pinned by EditorTest:

- A name lives in the one domain its package names, so no Latent makes two domains own it.
  Uniqueness stays registered and is exercised by UniquenessRulesTest and ProblemsOfTest.
- A dereference is judged like any change: one that would orphan a dependent is denied
  naming the dependent.
- No request removes a domain (Dev, 2026-12-23).
- Observed, not changed: a section sent again is parsed into an equal definition and the
  Editor, comparing the domains it holds by instance, delivers the equal ontology again;
  a skeleton sent again proposes the held ontology itself and delivers nothing.

`Initialization` is the first acting user: it sends, per ordered domain, the skeleton and
then one whole-surface `Latent` per definition (above).

## The bridge: a target's own Problem rules (2026-12-28)

Dev's design of December 18–19, the first increment of step (5). Problem rules are owned by
the target ontology; draco's rules are draco's own and are in effect over a target only
until the target hands over.

- `draco.dreams.user.Bridge` is an abstract mark: a name and a domain line. A target declares
  its bridge as a rule definition `from draco dreams user Bridge`, authored like any other
  definition, through a `Latent`. The target must hold the `User` domain for that parent to
  resolve; DerivationResolvable refuses the bridge otherwise.
- The Editor's factory takes a fifth argument, `problemRules [(TypeDefinition, RuleType)]`,
  none by default: the target's Problem rules as definition-and-executable pairs supplied by
  the caller that mints the Editor, the form `TransformBinding` carries for Generate.
  Supplying a pair is what makes a rule a Problem rule.
- The Editor builds two knowledges once, in its `start` block: draco's (the six core rules,
  `GenerateRequested`, `LatentMalformed`) and `own` (the supplied pairs, `CollectProblems`,
  `GenerateRequested`, `LatentMalformed`). Each message is judged by one of them:
  `own` when pairs were supplied and `Accepted(accepted).bridged` — the accepted ontology
  holds a derivation edge whose parent is the mark — and draco's otherwise.
- The switch REPLACES: after the bridge draco's rules do not fire over the target. A target
  that still wants one supplies it among its pairs.
- The message that introduces the bridge is judged by draco's rules; the switch applies from
  the next message.
- A held bridge with no pairs supplied does not switch.

Every existing caller is unchanged: no corpus definition derives the mark, and
`Initialization` supplies no pairs.

### Ownership of the supplied pairs (2026-12-28)

`draco.dreams.editor.ProblemRuleUnowned` is the Editor's third rule, registered in both
knowledges. It joins the one `DomainOntology` of a session — the ontology the message would
produce — and reads the supplied pairs from the session. When pairs were supplied and that
ontology holds a bridge, it inserts one Problem for each pair whose definition the ontology
does not hold as a rule, naming the definition.

- Owned means: the ontology defines the pair's definition by name and package, and the held
  definition carries a rule section. Content is not compared.
- The bridge is denied until every supplied rule is held as a rule: rules first, bridge last.
- After the bridge, a skeleton that no longer lists a supplied rule is denied.
- Before a bridge nothing is checked; the pairs are dormant.
- A rule the ontology holds with no supplied pair is not a Problem: supplying a pair is what
  makes a rule a Problem rule.
- An Editor minted over an ontology already bridged, with a pair that ontology does not hold,
  denies its messages and names the pair. That is the caller's error; mint with pairs the
  ontology holds.

## Changes: what two ontologies ask of an archive (2026-12-29)

The User actor is to own the persistence of a target ontology's definitions (Dev,
2026-12-19). `draco.dreams.user.Changes` is the first piece of that: the judgment the actor
will act on, as data. It names no file and no actor uses it yet.

`Changes(before, after)` takes two ontologies and gives:

- `written [TypeDefinition]`: every definition of `after` — each domain's own definition,
  then its members, in the order composed — that `before` does not hold, or holds with a
  different drake surface.
- `dereferenced [TypeName]`: every member of `before` that `after` no longer defines.

Why two ontologies and not the Editor's answer. The `Actual` reports on the one type a
`Latent` named. A member coming into being changes two definitions, its own and its
domain's (the `types` list gains the name), and the answer carries the first alone. A
re-declared skeleton that drops a member names nothing that left. The ontology the Editor
delivers after an accepted change holds both, so the difference between two successive
deliveries is what an archive needs.

- A read delivers no ontology, so there is nothing to compare.
- A section sent again delivers an equal ontology; compared by surface, nothing is written.
- A domain is never dereferenced: `dereferenced` reads members only.
- A name a domain lists that nothing declared is held as a name-only placeholder, and is
  reported like any other definition.

Not built: the User actor's message side (it will take the Editor's ontology delivery as
well as its answers), the archive capability the consuming project supplies, and UserCLI.
