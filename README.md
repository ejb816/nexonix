# Draco

Draco is a self-describing, domain-driven framework for building data transformation
services that preserve semantic meaning within and across domains. Every concept — from a
primitive measurement to a business rule — is a first-class **type** that carries a
description of its own structure.

## Core Idea

Most systems separate a type's definition from its runtime representation. A class has
fields, but reasoning about them programmatically needs reflection or an external schema.
Draco closes that gap: every type carries a `TypeDefinition` describing its own structure
— its members, its parents, how to construct it, how it serializes. This is not bolted on
afterwards; it is the foundation.

So a `Meters` value does not merely hold a number. It knows it is a `Distance`, which is a
`Cardinal`, which is a `Unit` in the `Base` domain. A rule engine can match against these
types. A dictionary can enumerate a domain's members by name. A **target** can project the
whole thing into a programming language. All of it works because the type system is closed
over itself: `TypeDefinition` is described by a `TypeDefinition`.

---

## A note on vocabulary

**The architecture sections below are written in draco's own terms, not in any target
language's.** Draco is intended to project into several languages — Scala today, Haskell
and Lean intended — so a description that leans on one target's vocabulary describes an
accident of the current projection rather than the framework.

Where a host term is unavoidable today it is marked **[scala]** and listed in
*Language-specific residues* near the end, which records what would have to change for the
term to become neutral. That list is meant to shrink. When it can be emptied, this note
goes away.

The reference points for neutral vocabulary:

| draco says | rather than |
|---|---|
| type, definition | class, trait, record |
| **derivation** | extends / inherits / implements |
| **element** (fixed, mutable, dynamic) | field, method, property |
| **globals** | static members, companion members |
| **factory** | constructor, `apply`, `new` |
| **modules** | a sealed or closed family |
| **aspect** | mixin, annotation, marker interface |
| **projection** / **target** | code generation / backend |
| `[T]` `{T}` `{K,V}` `(A, B)` `A -> B` | sequence, set, map, tuple, function type |

The last row is not cosmetic. A map is stated `{K, V}` in both the normative JSON and the
DRAKE surface, and the Scala spelling `Map[K, V]` is produced by the Scala target alone —
nothing upstream of projection names it. That is the finished shape the rest of the
vocabulary is moving toward.

---

## Architecture

### The type system

Everything is a `DracoType` — a type whose single obligation is to carry its own
`typeDefinition`:

```text
DracoType                        -- universal root; carries typeDefinition
  |
  +-- Primal(T)                  -- carries a single value of type T
  +-- Holon(T)                   -- a *perspective* onto composite structure
  |
  +-- Type(T)                    -- the canonical runtime representative of a type
  |
  +-- Aspects                    -- carrier of the five aspect blocks
  |     +-- TypeDefinition       -- Aspects + typeName; the full schema of a type
  |
  +-- DomainType                 -- a named domain with a type dictionary
  |     +-- Domain(T)
  +-- RuleType                   -- a rule: pattern + action
  |     +-- Rule(T)
  +-- ActorType                  -- an actor: message and lifecycle handlers
  |     +-- Actor(T)
  |
  +-- TypeTransform(S, T)        -- a type-to-type transform      (derives Holon((S, T)))
  +-- DomainTransform(S, T)      -- a domain-to-domain transform  (derives Holon((S, T)))
```

`Primal` and `Holon` sit on different axes. `Primal(T)` is about *value* — it carries one
value, primitive or composite. `Holon(T)` is about *perspective* — it marks a point of view
onto composite structure. A type may be a value carrier, a perspective, both, or neither.

The whole `draco` package is itself a domain — the meta-domain whose members are the type
system.

### TypeDefinition and aspects

A `TypeDefinition` is a `typeName` plus **five aspect blocks**, each grouping one concern:

```text
TypeDefinition  (derives Aspects)
  +-- typeName     : TypeName
  +-- dracoAspect  : DracoAspect    -- structure shared by every type
  +-- domainAspect : DomainAspect   -- domain membership
  +-- ruleAspect   : Presence(RuleAspect)     -- rule pattern and action
  +-- actorAspect  : Presence(ActorAspect)    -- actor handlers
  +-- codecAspect  : CodecAspect    -- serialization discriminator and payload-field names
```

**`DracoAspect`** — the structure every type shares:

| Field | Purpose |
|---|---|
| `derivation` | the type's parents |
| `extensible` | optional primary parent taking the head position |
| `modules` | submodules; declares a closed family |
| `elements` | the type's own members |
| `factory` | how an instance is constructed |
| `globalElements` | members belonging to the type itself rather than an instance |
| `superDomain` | parent domain, for domain inheritance |
| `source` / `target` | transform endpoints |

**`DomainAspect`** — `typeName` (a self-loop if this type *is* a domain, a pointer to the
containing domain otherwise) and `elementTypeNames` (member names, non-empty only for a
domain).

**`RuleAspect`** — `pattern` (which carries the rule's variables and conditions) and
`action`.

**`ActorAspect`** — `messageType`, and the `start` / `message` / `signal` actions.

**`CodecAspect`** — `discriminator`, the field name a closed family encodes its variant
under, and `payload`, the field-name list selecting direct Dracon payload representation.
Drake expresses the latter as `codec payload [field, otherField]`; the discriminator
Drake clause remains unsupported.

**Role is presence, not name.** A type is a domain, a rule, or an actor because the
corresponding aspect is populated — never because of a name suffix, a filename, or a
marker parent. Role aspects default to Absent; the other aspects default to empty, so a simple type needs only a `typeName`, a
`derivation`, and a `domainAspect.typeName`.

### TypeName

`TypeName` is `name` + `namePackage` + `typeParameters`, with derived `namePath` and
`resourcePath`. It compares **structurally** — two names with the same content are the same
name.

Type parameters are part of that identity, and they carry a real distinction. A parameter
position holds either a **variable** or a **concrete type**. A type is **abstract** if any
position contains a variable at any depth — `Holon((S, T))` is abstract because `S` and `T`
are variables, not because the parameter is compound. A constraint on a variable (`T` bound
by some parent type) restricts what may be substituted and never makes the position
concrete. Only a fully concrete name can be the derivation for an atomic term: `Meters`
derives `Distance(Double)`, and that is what makes `Meters` a term rather than a schema.

So `Dictionary(K, V)` and `Dictionary(TypeName, TypeDefinition)` are different names — one
abstract, one concrete.

### TypeElement

A type's members are described by `TypeElement`, a closed family of twelve kinds:

```text
TypeElement                      -- name, valueType, parameters, body, value, now
  +-- BodyElement
        +-- Fixed                -- an immutable member
        +-- Mutable              -- a mutable member
        +-- Dynamic              -- a member computed from parameters
        +-- Local                -- a binding local to a body
        +-- Parameter            -- a factory or dynamic-member parameter
        +-- Monadic              -- a statement evaluated for effect
        +-- Condition            -- a predicate over parameters
        +-- Action               -- an ordered body, with variables in scope
        +-- Pattern              -- variables plus the conditions over them
        +-- Variable             -- a name bound to a type in a rule
        +-- Factory              -- construction: result type, parameters, body
        +-- Case                 -- one branch of a dispatch on sibling subtypes
```

Every element carries a `value`, and **the value's own structure classifies it**:

- a **string** is host-opaque source text, carried through to the target verbatim
- an **object** `{op: [operands]}` is a normative **expression tree** — `.` for paths, `()`
  for application, `->` for the arrow, `\` for abstraction, `if`, `(,)` for tuples, `=` for
  a named argument, `++` for concatenation, `[]` and `{}` for a sequence or set literal

A **value type** is a node on the same terms: a string is the type's authored text, an object is
a **type-form tree** — Atomic (a name), Objective `(A, B)`, Parametric `F(A, B)`, the collection
brackets `[T]`, `{T}` and `{K, V}` carried as the bracket itself with no host head, their mutable
versions `[T]+`, `{T}+` and `{K, V}+`, Morphic `A -> B` grouping to the right as Haskell does — and so is each of a type name's parameters (`S <: DomainType` is a bound leaf with
the parameter first). Every value type the surface spells is a tree today. Every element also
carries `now`, the strictness override (see *Evaluation* below).

The tree form is the direction of travel: a tree is projectable into any target, a string
is only meaningful to the one it was written for. Calls, tuples, concatenations, collection literals
every type, infix operators, lambdas and parenthesized sub-expressions are trees, and a
conditional is a call on a Presence, and a resource scope is `bracket`. No expression FORM is host-opaque
any more: the tail is the leaves, and a lambda's typed binder.

### Definitions, surfaces, and targets

Three representations, one Source:

| | role |
|---|---|
| **DRAKE** (`X.drake`) | **the Source** — draco's definition language; a whitespace-insignificant, keyword-bounded notation, authored first |
| **JSON** (`X.json`) | the **normative form** the drake parses to — a bootstrap carrier, the only form loaded at runtime, rewritten from the drake by the parser after every parser change |
| **target source** (`X.scala`) | a **projection** into a programming language |

DRAKE is draco's own definition language. Its full specification is
`src/main/resources/draco/drake.dlt`, which is current and authoritative. In outline: a
type declares itself and its derivation, then keyword sections (`elements`, `factory`,
`globals`, `modules`), then `domain`, then optionally `rule` and `actor`. References are
written bare when they resolve in the referring type's own package and qualified
otherwise; a parent outside every draco domain is not a reference but a type expression, carried
in the derivation as the type form it is (`Dictionary` derives `{K, V}`). An empty package marks
nothing foreign: it is the nameless domain, draco's default package. Value types are `[T]` sequence,
`{T}` set, `{K, V}` map, `[T]+`, `{T}+` and `{K, V}+` their mutable versions, `F(A, B)` application,
`(A, B)` tuple, `A -> B` arrow.

Emission (`Drake.emit`) and parsing (`Drake.parse`) are mutual inverses, gated in both
directions across the corpus. A call is written `f(a, b)`, positional arguments first, then
`name:value`, an omitted parameter taking its declared default. The parser builds expression trees for
calls, tuples, collection literals, the infix operator layer (read by Haskell's Prelude fixities), the lambda
`\p -> body` and every type form; a conditional is the `ifThenElse` call on a `Presence`, not a keyword. Only a
run with a several-token operand that is none of these — a host `if`, a `new`, a block — stays whole as
host-opaque text. Parsing is the authoring path: a definition's JSON is `DrakeCLI parse` of its surface, and the
parser suite asserts that over the whole corpus.

**Evaluation is lazy by default.** Every binding a body evaluates and every parameter is
call-by-need — evaluated at most once, on first use, and never if unused, as in Haskell — and a
target whose default is eager renders the deferred forms. `now` before a member keeps it strict,
which a target needs where it must meet a host signature. The draco runtime lives in
`draco.drake`: `Presence(T)` with `Present` and `Absent` is draco's own option, and its
eliminator `fold` is polymorphism rather than a conditional — declared on the family, defined by
each member. `ifThenElse` is the second: `Present` takes the then-branch, `Absent` the else-branch,
both by need, so the branch not taken is never evaluated and a recursion through it terminates; a
Boolean reaches it as a presence of nothing through `guard`. Six declared symbols — `join`,
`presence`, `progression`, `cons`, `add`, `guard` — are the places a definition meets a host
boundary; each target spells each of them once.

### Loading

`TypeLoader` resolves a `TypeName` to a definition through a `DefinitionPath`, which lives in
`draco.generator.carrier` — the generator's source side, where host realization is the content:

```text
TypeLoader.loadType -> draco.generator.carrier.DefinitionPath.default.source(resourcePath) -> readDefinition
```

A `DefinitionPath` holds its **roots** explicitly and resolves **unique-or-error**: a name
found at more than one root is an ambiguity to report, not something to settle by search
order. Order carries no meaning, because order is exactly what cannot survive projection —
different hosts shadow by different rules, so depending on it would guarantee that the same
path meant different things in different targets.

The default path derives its roots from the host environment, but that is one realization,
not the definition. A path can be constructed from given roots with no host mechanism
involved, which is what makes the concept meaningful in a target that has none. A name that
resolves nowhere yields a name-only stub, which is a legitimate state — a member may be
declared before it is authored. The loader path speaks `Presence`, not the host's option, converting
once at its host boundary. The empty package is the **nameless domain** — draco's default package,
whose identity is the empty path; it has no name and no companion, nothing permanent may refer to it,
and `.drake` (the one line `domain`) and `.json` at the resource root anchor it for the parser and
emitter.

**Two-stage loading from explicit declarations** (2026-10-21) is the scoped counterpart, in the
mods tier: `DomainBuilder.identities(declarations, path)` composes the identity-only ontology of a
declared set of domains from their anchors alone — each domain definition read as authored and
composed with no members, so the dictionary holds a name-only placeholder per listed member — and
`DomainBuilder.load(declarations, bindings, path)` resolves every body through a `NameResolution`
over that ontology and an explicit binding vocabulary, then composes the populated ontology. The
anchors need no scope because they are qualified by construction; the identity-only ontology is,
as a scope, identical to the populated one. Nothing is discovered: which domains exist is the
caller's declaration, and a declaration nothing defines is refused. The framework's own eighteen
domains are themselves a declaration, `DomainBuilder.canonical` (2026-12-02): a project holding
draco as a binary dependency declares them beside its own,
`DomainBuilder.load(DomainBuilder.canonical ++ own, bindings)`. The packaged jar (`sbt package`)
carries `draco.*` only since the same day: the example domains are compiled and tested but not
shipped, so the `domains` package is the consumer's own; nor does it carry `logback.xml` (2026-12-03),
the consumer configuring its own logging; the older `org.nexonix` classes, which nothing under `draco` used, were deleted from the tree on 2026-12-07.
The libraries a consuming build declares are listed, measured, in `GETTING_STARTED_TARGET_SCALA.md` §5. The companions above keep
loading unscoped, and the bootstrap files are unchanged.

### Domains

A domain is a named collection of types. Every domain has a `TypeDefinition` whose
`domainAspect` self-loops and whose `elementTypeNames` lists its members, a `TypeDictionary`
mapping each member name to its definition, and a `Domain` instance tying them together.

Domains are **peers**, not a hierarchy — all at one level in the `DomainOntology`, the
**domain ontology**: an operational ontology built from domains and their intra- and
inter-relationships (Dev, 2026-10-09). It was called `DomainDictionary` until then — an
expedient name for putting it on course to a formal ontology — and *dictionary* now names
only a domain's own `TypeDictionary`. Since 2026-12-22 the ontology refers to its domains
through an explicit `DomainDictionary` (`Dictionary(TypeName, DomainType)`, the domains keyed by identity
and kept in order as `domains`), held as `domainDictionary` beside `derivations` exactly as a `DomainType`
holds its `typeDictionary`; it no longer derives the map itself, as it had since the rename. It holds membership, answers `defines(typeName)` by
name and package, and since the same day carries its first explicit relationship, **derivation**:
one `Derivation` edge (child, parent, `declared`) per named parent of every composed definition,
projected at composition rather than re-authored, so the edges cannot drift from the aspects they
come from. Over them `dependencies(domain)` names the other domains a domain's edges reach — Base
depends on Draco through Cardinal deriving Primal — and `including(domain)` composes one more
domain. `declared` is the edge's provenance: inferred derivation, a type carrying every element of
another (classification, in description-logic terms), is a later rule and will set it false.
`including(domain)` composes by identity: a domain of the same name and package is replaced, which is
what makes an update an update. `Uniqueness` (2026-10-12) is the integrity rule over that: a name owned
by more than one composed domain is a Problem, over name and package with parameters free.
Membership is recorded on both sides: the domain lists the member, the member names the
domain. A domain may name a **super-domain** whose members it shares — the generator
transforms share `draco.generator` this way — and a domain carrying both a `source` and a
`target` is a **transform domain**, a domain of transform types.

### The endogenous domains

Draco's own packages are its primary reference. Rather than teaching through invented
examples, the canonical material is what ships:

| Domain | Demonstrates |
|---|---|
| `draco` | self-description — the meta-domain whose members *are* the type system |
| `draco.base` | value types and measurement families |
| `draco.primes` | the rule engine and stateful working memory |
| `draco.format` (+ `dracon`, `xml`) | payload formats and path extraction over them |
| `draco.drake` | the definition surface as a domain — **a Source** — and the runtime: `Presence(T)`, `Present`, `Absent`, with `fold` as dispatch |
| `draco.generator` (+ `carrier`) | the super-domain of every generator transform; `carrier` is the input seam — where definitions are found and read |
| `draco.genscala`, `draco.gendrake` | the transforms `Draco → ScalaTarget` and `Draco → DrakeTarget`, each `from Generator(<target>)` |
| `draco.scalatarget`, `draco.draketarget` | the Targets — the Scala language, and the emission side of the definition language (`Surface`, `DracoAspectText`, `DomainAspectText`, and the retained `DomainLine` helper) |
| `draco.rete` | rule-evaluation capability, held as its own vocabulary |

**Source and Target are roles**, held as two empty marker types in the root domain that a
domain derives: `Drake from draco Source`, `ScalaTarget from draco Target`. A Source is
where definitions come from — Drake parses to the normative form, and any carrier (JSON
today; XML or another later) is legitimate exactly as far as its round-trip with Drake
holds. A Target is what definitions project into. Source code generation is a cross-domain
transform like any other: `draco.Generator(T)` is the transform from `Draco` to a target `T`,
and each generator sub-domain derives it for one target — `GenScala from Generator(ScalaTarget)`,
`GenDrake from Generator(DrakeTarget)` — as a peer package under `draco` whose `source` is
`TypeDefinition`, whose `target` is that target's domain, and whose `super` is
`draco.generator.Generator` — the super-domain holds what every target shares: `Emission`, the
target-neutral product (the rendered text of a definition), and `EmissionReceived`, its receiver.
A transform domain is a domain of TRANSFORM TYPES: each member derives a type on the target side
and takes parameters typed `TypeDefinition`; the domain carries no function of its own. Today
`GenDrake` holds `DomainAspectOf`, which maps a definition to the complete `DomainAspectText`
section: domain reference, super-domain, source, target and ordered member names. It preserves
type arguments in all references and reads the super-domain from `DracoAspect`, without moving
that field into `DomainAspect`. Type-parameter spelling is an explicit function supplied by
the Drake renderer; the transform does not call the full emitter. `Drake.emit` now uses this
definition-backed section, so it also runs through the existing `Emit` rule and `Emitter` actor.
`DracoAspectOf` similarly maps the fundamental type section to `DracoAspectText`: header,
derivation, modules, extensibility, elements, factory and globals. Reference qualification,
root elision and factory-result elision live in the definition; parameter/type-form/slot
spelling and element-body rendering remain explicit callbacks to Drake. This is a Drake
output migration, not a migration of Scala source generation. Rule and actor sections
remain hand-written. Codec payload lists now parse and emit; other codec-aspect clauses
remain unsupported.
`DomainLineOf` and `DomainLine` are retained as
compatibility helpers, not the complete domain-aspect API. `GenScala` holds two members since 2026-11-29 — `TypeSpellingOf`, the Scala spelling of a type form, and `ValueSpellingOf`, the Scala spelling of a value tree with the minimal parentheses, both deriving `scalatarget.Spelling` — and nothing else yet;
the two tables that expression renderer reads are definitions of the target since the same day
(`scalatarget.Precedence`, the fourteen infix operators with Scala's level for each, and `scalatarget.Symbols`, the
declared names with their Scala spellings — seven since 2026-12-10, `empty` the newest),
and the six-way dispatch in `DracoGenerator` is its transform types, unwritten. `DrakeTarget` exists beside `Drake` so that what
is learned targeting other languages can be turned on the definition language itself.

**Base** — measurement types:

```text
Unit
  +-- Cardinal(T)   (Unit, Primal(T))            -- quantities with magnitude
  |     +-- Distance(T)  +-- Meters
  |     +-- Rotation(T)  +-- Radians
  +-- Ordinal       (Unit, Primal(Enumeration))  -- ordered categories
  +-- Nominal       (Unit, Primal(draco.drake.Text)) -- unordered labels

Coordinate(T)  (Holon(T))                        -- spatial position
```

`Cardinal(T)` is deliberately unconstrained: numeric requirements apply at the point of
use, not on the type. `Coordinate` derives `Holon` rather than `Primal` — a coordinate is a
*perspective* onto composite spatial structure, and it is structurally self-describing.
There are no named cartesian, polar, or spherical types; dimensionality and system live in
the type parameter.

### Rules

A rule is a type whose `ruleAspect` is Present. It is named for its concept — no suffix
on the file, the definition, or the projection. Its `pattern` carries the **variables** it
binds and the **conditions** over them; its `action` is the body that runs when the rule
fires.

A condition's parameters are **derived, not declared** — they are the pattern variables the
condition's expression mentions, computed at projection time from the expression tree. The
definition does not restate what it already implies.

```json
{
  "typeName": { "name": "PrimesFromNaturalSequence", "namePackage": ["draco", "primes"] },
  "ruleAspect": {
    "pattern": {
      "kind": "Pattern",
      "variables": [
        { "kind": "Variable", "name": "accumulator", "valueType": "Accumulator" },
        { "kind": "Variable", "name": "i1", "valueType": "Integer" },
        { "kind": "Variable", "name": "i2", "valueType": "Integer" },
        { "kind": "Variable", "name": "i3", "valueType": "Integer" }
      ],
      "conditions": [
        { "kind": "Condition", "value": "i1 * i2 == i3" }
      ]
    },
    "action": {
      "kind": "Action",
      "body": [
        { "kind": "Monadic", "value": { "()": ["ctx.delete", "i3"] } }
      ]
    }
  },
  "domainAspect": { "typeName": { "name": "Primes", "namePackage": ["draco", "primes"] } }
}
```

The action's call is an expression **tree**; the condition is the one kind of value still carried
as text, because the parser does not yet tree infix operators — the same rule reads, in drake,
`con i1 * i2 == i3` and `mon ctx.delete(i3)`.

### Actors

An actor is a type whose `actorAspect` is populated, named for its concept like any other.
The aspect carries a `messageType` and three actions: `start` (once, at construction),
`message` (per message received), and `signal` (lifecycle events).

An actor lives as an aspect on its type rather than as a separate artifact, so a type and
its behaviour travel together. Draco has an endogenous actor: the `Draco` domain carries an
actor aspect and validates its own dictionary by firing its own rules over its own members.

An `Assembly` wires a group of actors as pure data — members, bindings, and an entry point,
all by `TypeName` — validated and spawned generically rather than by hand-written wiring.

### Projection

A **target** turns definitions into source. `DracoGenerator` reads a `TypeDefinition` and
dispatches on what the definition *contains*:

1. two or more role aspects → **composed** — every present aspect contributes its block
2. rule aspect → rule projection
3. actor aspect → actor projection
4. domain → domain projection
5. globals but no type body → an object-only projection
6. otherwise → a plain type

Before dispatch, two normalizations run at the entry: a definition with no draco-domain
parent has the root appended — so an absent derivation means *derives the root*, and a
foreign parent alone still does — and neutral type expressions are rewritten into the
target's spelling. A
multi-definition overload emits a family into one file, ordered by dependency.

**The corpus is projection-canonical.** Every checked-in source file under the framework
tree is identical to what the target emits from that type's definition, verified by test
with an empty exclusion list. No hand-customization remains. Three gates hold the three
representations together:

| gate | pins |
|---|---|
| `DracoGenTest` | projection ≡ checked-in source, for every definition |
| `DrakeGenTest` | emitted surface ≡ checked-in `.drake` |
| `DrakeParseTest` | surface and definition round-trip in both directions |

---

## Language-specific residues

Everything below is a place where a target's vocabulary or mechanism has leaked into
something that ought to be neutral. Each should be replaced by a neutral description when
that becomes feasible; this list exists so the leaks are visible rather than assumed.

| Residue | Where | What neutral would look like |
|---|---|---|
| **[scala]** Strictness forced by the host | evaluation is lazy by default in the definition, but a method that meets a host signature or is passed as a function value must be marked `now` | a projection that can defer everything, so `now` is only ever the author's choice |
| **[scala]** Host-opaque value strings | a lambda's typed binder `(x: T)` and the host names at the leaves of a value are still target source text; leaves carrying the host's own SYNTAX are bounded since 2026-11-10 — 21 of 1997, in eleven named seam definitions, asserted by `HostTextTest` | trees for the forms drake has no surface for yet — a conditional is `ifThenElse` on a Presence, a block is still to be designed (GitHub #61) |
| **[scala]** Codec realization | `CodecAspect` is neutral (discriminator and payload-field names), but codec derivation is expressed in one host library's encoder/decoder pair | a serialization capability domain, projected per target |
| **[scala]** Rule-evaluation binding | conditions are compiled by the host rule engine at runtime, requiring fully qualified names, and working memory boxes primitives | `draco.rete` as a capability domain expressing evaluation *discipline*, not one engine's configuration |
| **[scala]** Actor behaviour binding | an actor's parameters are neutral (`(M -> Unit)`) and the assembly holds the host's references, but the minted actor's template is a host actor library's behaviour | an actor capability domain — the host library integrated through drake definitions with implementations in the Scala target |
| **[scala]** The leaves | `String`, `Int`, `Json`, `URI` and the pekko types are the host's names wherever a value type names them; the evrete types are the `draco.rete` wrap types in every definition since 2026-11-09, their Scala realization the Evrete class | draco-owned names for the primitives and wrap types for the libraries, spelled per target |
| **[scala]** Structural-identity members | `TypeName`'s identity comparison is authored as host-named members | a declared property — "this type's identity is structural" — that each target projects its own way |
| **[scala]** Host codecs for parameterized families | a parameterized closed family (`Presence(T)`) has no serialization, because the host codec cannot be named without its parameter | the codec aspect defining the default codec in drake, per type, projected per target |

Every host *head* has now made the move the map constructor made first: the collection brackets
and their mutable versions, `Presence` for the option, a consumer for an actor's reference, functions
for a rule's hooks, `[T]` for the lazy sequence, a type form for a foreign parent — each with its host
spelling produced in exactly one function of the target and the host named nowhere in the definition.
The rows above are what is left.

The first leaf migration is `draco.drake.Text`: immutable Unicode text with exact equality,
no implicit normalization, concatenation and separator-first `join`. Nominal now names it as
its underlying value type; Surface, DomainLine, DomainLineOf and Emission also use it for their text
inputs and results. Scala realizes Text-typed values as `String`, without a wrapper;
the definition and its generated companion describe the owned type. Only the fully qualified
identity is mapped, including inside type forms, so unrelated types named Text are unaffected.
Other String slots and non-Scala realizations remain future work. Character indexing and
encoding policies are deliberately outside this increment.

---

## Semantic preservation in data transformation

Self-describing types, domain-scoped dictionaries, and rule-based transformation together
support one architectural goal: transformations that preserve meaning.

1. **Types carry their own meaning.** A `Meters` value carries its lineage through
   `Distance`, `Cardinal`, and `Unit`. A transformation consuming or producing it can
   check semantic compatibility, not just shape.
2. **Domains define vocabularies.** Each `TypeDictionary` is a closed vocabulary, so a
   transform between domains maps named types explicitly and unmapped types stay visible.
3. **Rules preserve invariants.** A rule enforces constraints that type checking cannot —
   the prime sieve's `i1 * i2 == i3` is a constraint on values, not types.
4. **Transforms are first-class.** `TypeTransform(S, T)` relates types; `DomainTransform(S, T)`
   relates domains. Both derive `Holon((S, T))`, viewing the pair as composite structure. A
   domain transform is itself a domain, so transformations compose and are governed by the
   same type system as the data they move.

## Working features

- **Self-description** — `TypeDefinition` describes `TypeDefinition`; the framework's own
  source is reproduced from its own definitions.
- **Three-way round trip** — definition, surface, and projection all pinned by tests.
- **Self-validation** — the `Draco` domain validates its own dictionary through its own
  rule engine, driven by a definition-backed actor.
- **Rules and actors from definitions** — including the media example chain, where a
  message crosses domains and its meaning is preserved at the sink.
- **Assemblies** — actor groups wired as data, validated and spawned generically.
- **Structural identity** — `TypeName` compares by content; definition resolution is
  unique-or-error across explicit roots.
- **Drake as the Source** — calls, tuples, concatenations and every type form parse to trees,
  and the JSON corpus is what the drake parses to.
- **A runtime of draco's own** — `Presence` with `fold` and `ifThenElse` as dispatch, `guard`
  bridging a Boolean, and lazy evaluation by default with `now` to override, realized in the Scala
  target as deferred bindings and by-name parameters.
- **A target-neutral carrier** — no host collection, option, reference, function-interface or
  sequence name stands in a definition; a foreign parent is a type form; the empty package is the
  nameless domain.

## Work in progress

The early-access `draco.service.Service` domain lives under `src/mods` as the neutral
home for future service capability and configuration definitions. Its initial trio
loads and composes into the domain ontology. It holds TextOutput, used by a staged ZeroMQ
actor bridge with rule-owned parsing and ontology dispatch, and `ServiceConfiguration`,
which contains an `Assembly`. The first authoring slice landed on 2026-10-09 in
`draco.dreams.editor`: a `Latent` (one domain in candidate form — its definition plus its
members' definitions) goes to the `Editor` actor, which validates it with core's own rules
against the ontology that would result and answers with an `Actual` (the same definitions
plus the problems found, accepted iff none). Since 2026-10-12 the Editor holds the accepted
ontology — draco's own innate ontology, self-referentially — judging every Latent against the whole
ontology that would result and swapping its state only when every rule is quiet, so a sibling accepted
earlier resolves, a collision is refused, and an update replaces in place without orphaning a dependent.
The grown ontology reaches the caller through a second consumer on the Editor's factory, after the
Actual, on every acceptance and never on a rejection — the ontology has no codec, so it cannot ride a
message or the Actual, and a caller keeping its last delivery holds the current state (2026-10-12,
the initialization client's first design point). The editing interface is Dev's CRUD reading, the same
day: User defines the requests, Editor the responses. `Latent` moved to `draco.dreams.user` as the
Create/Update request (the ontology decides which, by identity; Read and Delete come later), and User's
abstract `Response` (`problems`, `accepted`) is what Editor's `Actual` derives and what a user consumes,
so Editor depends on User and never the reverse — the ontology states that edge through derivation.
The endogenous initialization client is draco acting as its own first User: `draco.dreams.Initialization`,
the Dreams domain's one member (beside the command vocabulary of 2026-12-19 until that scaffolding retired on 2026-12-25), takes the canonical definitions as one flat list (since 2026-12-28; a `Create` per domain carried them before) and reads the grouping from
the definitions themselves — a definition that self-declares is a domain, its members the supplied definitions whose domain pointer
names it — orders the domains from those
definitions (a domain follows every supplied domain its named parents reach; Draco alone forms the first
wave), mints the Editor over an empty ontology with its own consumers, sends the domains — since 2026-12-25 as
`Latent`s, for each domain its skeleton (the name and its members' names) and then one `Latent` per definition
whose one section is the definition's whole drake surface, 182 messages over the eighteen domains, every held
definition the parsed form and unrooted — and keeps the
last ontology delivered — draco's innate ontology, which defines the client itself. Its first run found
that the corpus's one parameterized domain, `Format(F)`, self-declares bare, so `SelfDeclaration` now
compares name and package with parameters free, the same principle as Uniqueness. The requests are a
family since 2026-10-13: User's abstract `Request` is the Editor's message type, Latent derives it, and
the Editor's message body dispatches by `case`. Read is the second branch: it names one domain and is
answered, through the same Response consumer, with the domain's definition and members as the accepted
ontology holds them, or a refused Actual naming it when the ontology owns none; a Read never changes the
state. Delete is the third branch (2026-10-14): it names one domain, the ontology that would result comes
through `excluding`, and the same five rules judge it, so a domain nothing depends on is removed, one
another derives from is refused naming the dependent, and an unowned one is refused; the judgment is one
global on the Editor shared with Latent. Since 2026-10-14 the family reads as four verbs: Latent is the
abstract candidate shape, Create and Update derive it, and each refuses the other's case — a Create of an
owned identity and an Update of an unowned one — so a user says which they meant. Since 2026-10-15 the
Editor's judgment is rules of its own: `Accepted` carries the accepted ontology as a fact, four rules
join each verb with it on whether the ontology holds the identity, and every request knows what it
proposes and reports on, so the actor is a membrane — insert, fire, read the Actual back. Codec
eligibility became transitive to carry the ontology as a fact. Generate now names a held domain and a
transform domain, answered through the same Response consumer with Generated carrying Emissions and
Problems. The Editor factory accepts explicit executable transform bindings; their definition snapshots
must match the held transform and its super-domains. The fifth Editor rule refuses unavailable or stale
bindings, then generation runs only after validation, in a fresh session. GenDrake is the first binding;
GenScala awaits migration. Generation changes no ontology, writes nothing and activates nothing.
Activation is deferred while Dracon is developed. `draco.format.dracon.Dracon` now replaces
`draco.format.json.JSON` as the combined JSON-value wrapper and format domain. Its Encoder(T) exposes
`T -> Dracon`, and Decoder(T) exposes `Dracon -> Presence(T)`; operations receive these capabilities
explicitly. ScalaTarget's CirceCodecs adapts supplied Circe instances to the neutral functions. Generic
Format.Value selects a wrapped value through Presence; Dracon.Value decodes a selection with the
supplied decoder. Missing paths skip decoding; incompatible input returns Absent. The raw Circe value
and cursor code remain in the wrapper seam. Core definition-tree fields now hold Dracon, with explicit
payload bindings preserving their existing JSON representation. TypeName and derivation inspection
use neutral operations; the handwritten parser/generator retains a Scala boundary bridge to Circe.
Owning definitions now declare `codec payload [field, otherField]`, replacing the generator's
core-name binding table. Broader codec operators remain a later step; no six-form value family was introduced. `.json` remains the
carrier extension, with `.dcon` deferred. Dev reported the full gate on 2026-10-16: **804 tests / 56 suites**,
zero failed or aborted, with all report-only figures matching the updated baselines, committed as db7e7a8.
Dev's full gate for the subsequent core-tree migration passed **809 / 56**, reported 2026-10-17,
with zero failures or aborts and all report-only figures unchanged. The old/new codec comparison
also preserved all 182 definition wire values; that increment is committed as d169b0e.
Ontology-scoped operations now accept an explicit NameResolution built from a DomainOntology
and a binding vocabulary. For example, with Dracon held in the ontology:

```scala
val scope = new NameResolution(ontology, Map("String" -> TypeName("String")))
val definition = Drake.parse(source, scope)
val compactJson = scope.compactJson(definition)
val restored = scope.read(compactJson)
val drake = Drake.emit(definition, scope)
val scalaSource = DracoGenerator.generate(definition, scope)
```

Drake/JSON can use Dracon; internal identity remains qualified, and Scala imports the type
where safe. Self and formal parameters bind before ontology lookup; missing/ambiguous names
fail, and primitives/host names require explicit bindings. Dreams uses its held ontology and
each TransformBinding's nameBindings. Qualified bootstrap files and unscoped APIs remain;
they have not been bulk-migrated to an implicit global scope. Haskell imports remain a future
target realization. The full direct compiled probe passed 835 tests, zero failures or aborts,
with all report-only figures unchanged. Dev's October 20 sbt gate confirmed 835 / 58,
zero failures or aborts, and all headlines unchanged, including zero pending mods actors.

The loader side followed on 2026-10-21 (Dev's full gate: 839 tests / 59 suites, every headline unchanged): `DomainBuilder.identities` and
`DomainBuilder.load` load an explicitly declared set of domains in two stages, identities from
anchors and bodies through the ontology scope (see *Loading*). A probe over the 18 canonical
domains measured a 42-name host vocabulary, one unreadable authored-ahead field (ActorAspect's,
which `NameResolution` now preserves as host-opaque text) and two captures that change meaning
under the ontology-first rule — the host `Unit` as `draco.base.Unit`, and a bare `Drake.emit` as
the Drake domain — which were the next design point before any bootstrap file is shortened. The unit capture is
closed (2026-10-21): the unit type is the empty Objective `()`, read by drake as `{"(,)": []}` and
spelled `Unit` by the Scala target, so no host leaf names it and Base's marker captures nothing;
the corpus is re-authored and CLI's engine reference qualified. The host vocabulary followed the
same day: `draco.scalatarget.HostBindings` declares, as a definition beside CirceCodecs, the
`[(Text, TypeName)]` pairs that bind every host name the canonical corpus still spells to the
identity the Scala target realizes, supplied explicitly to `DomainBuilder.load` and to Generate;
Local is listed as a Draco member. The first sweep followed: the seventeen main definitions that
spelled the Dracon path carry compact bodies — `[Dracon]`, `Presence(TypeName)` — with their nominal
anchors still qualified, and scoped generation canonicalizes a definition before generating it, so
every definition-backed Scala file now carries selective imports and the corpus gates supply the
canonical scope explicitly. A swept definition also carries its **resolution record**, a `uses`
section listing the identities its bodies name short, written by the compact form and validated
against the ontology, so a reader with no ontology resolves the file from itself, as a Haskell or
Scala module does from its imports. The whole canonical corpus is swept: every main definition, and the staged dreams and service definitions, carry compact
bodies with their records, host leaves as authored, and unscoped and scoped generation agree on
every file, so the ontology is needed only to author and validate. A definition's header
formals are TypeParameter records in its DracoAspect since 2026-10-21, its own name bare; a
TypeName's parameters are the actual arguments of a reference.

Method formal parameters now have their own TypeParameter records: a name plus optional
upper/lower bounds represented as Dracon type forms. Dynamic.typeParameters defaults empty;
the method name contains no target syntax. For example, Drake's updated(V1 >: V) has JSON
name "updated" and typeParameters [{"name":"V1","lowerBound":"V"}]. Its Scala spelling stays
updated[V1 >: V]. TypeName's existing actual/header argument representation is unchanged.
The ten existing generic method declarations have migrated. The direct full compiled probe
passed 825 tests with zero failures or aborts. Dev's full sbt gate confirmed **825 / 57** on 2026-10-19, zero failures or aborts.
One new corpus type moves scope to 109+10, surface measurement to 119 (still one loss),
aspect sections to 109 and GenDrake to 107/107; all other report figures are unchanged.

The payload-declaration increment passed a direct 815-test probe with local TCP access. Dev's
full sbt gate on 2026-10-19 confirmed **815 / 56**, zero failures or aborts, with all report-only
figures unchanged, including zero pending mods actors. Its metadata adds only the
three owning definitions' payload lists to those wire documents.
ServiceConfiguration contains Assembly; consuming projects own persistence. Generation is explicit; activation remains ahead. See the
[Service plan](src/mods/resources/draco/service/README.md) and
[ZeroMQ integration proposal](src/mods/ZEROMQ_CODEC_CONTRACT.md).

The backlog is [GitHub Issues](https://github.com/ejb816/nexonix/issues). Larger
directions:

- **Expression grammar** — infix operators, lambdas and parenthesized sub-expressions parse to
  trees since 2026-09-21, each renderer writes the minimal pair by its target's fixity, and the
  last conditionals became `guard(c).ifThenElse(t, e)`, and the two block bodies became a
  dyn-with-body (TypeLoader.isStub) and `bracket` (2026-09-22). No expression form remains; the
  typed binder and the leaves do.
- **The leaves** — the host's names for the primitives and the actor-library types, the last host
  residue in the corpus, each needing a draco-owned or wrap form; the rule-engine types are the
  `draco.rete` wrap types in every definition since 2026-11-09.
- **Target-side aspect types** — all six sections of the drake surface (type, `uses`, domain, rule, actor, codec) have
  definition-backed layout and mapping in the live Drake emitter since 2026-11-10, and so has their assembly
  (`draketarget.DefinitionText`, `gendrake.DefinitionOf`); the emitter keeps the codec guards and the renderers the
  transforms call back into; the first of those renderers, the type form, is the definition `gendrake.TypeFormOf` since
  2026-11-11, and the operator fixity table the expression renderer and the parser read is the definition
  `draketarget.Fixity` since 2026-11-12; the expression renderer is the definition `gendrake.ExpressionOf` since the
  same day, and so are the element keyword table, `draketarget.Keyword`, and the element renderer,
  `gendrake.ElementOf` (it reads a method's formals from the element, `typeParameters` being declared on TypeElement
  since 2026-11-14, and `gendrake.FormalOf` spells each formal for it and for the type header); since 2026-11-14 the section transforms spell their own types through
  `TypeFormOf` and `gendrake.SlotOf`, the value-type slot rule, and their own elements through `gendrake.ElementOf`, the
  emitter refusing a malformed definition once, ahead of rendering, and passing them nothing but the definition; and the failure form
  is data — `gendrake.RefusalOf` returns the codec refusals as `draco.Problem`s, and through `gendrake.ElementRefusalOf` an element kind with no
  keyword, invalid method formals (`draco.FormalsRefusalOf`, the one check the parser and the Scala generator read too,
  since 2026-11-15), a value outside the tree language (`gendrake.ValueRefusalOf`) and a block carrying a value outside
  its body, over its own walk of the rendered elements, and the emitter raises the first; no refusal is hand-written. The remaining
  aspects, and the Scala target transforms remain to be developed.
- **`GenScala` as rules** — the generator transform domains exist as structure and `GenDrake`
  runs through an emitter whose Draco and domain section mappings are definition-backed; the remaining
  aspect transforms and Scala target transforms are still unwritten. Additional targets
  beyond Scala follow the same shape.
- **Dreams** — empty Dreams, Editor and User domain trios now establish the next
  layer around core. Definition-authoring behavior remains future work; see the
  [Dreams skeleton](src/mods/resources/draco/dreams/README.md).
- **The drake REPL** — `draco.drakerepl.DrakeREPL`, a domain anchor staged under `src/mods` since 2026-12-31, derives
  `draco.REPL(L)` applied to the drake language. Its first member is `Draft` (2027-01-01), the drake text the acting user has had
  read so far, kept as typed; the definition, the canonical drake and the JSON are to be derived from that text, not carried. It is to be a read-eval-print loop that operates as a domain with rules: a line
  of drake read against a draft, the loop's own rules judging the draft, the draft printed back as canonical drake or JSON.
  The drake parser is still hand-written; making it definitions is the resumed part of GitHub #11. See the
  [drake REPL anchor](src/mods/resources/draco/drakerepl/README.md).
- **Orion** — cross-domain system-of-systems interaction patterns.

---

## Building and running

The sections from here on describe *this repository's current realization* and are
necessarily Scala-specific.

This is a Scala 2.13 project using sbt.

```bash
sbt compile
sbt test
sbt assembly      # builds the JAR behind bin/draco-gen and bin/draco-sc

sbt "testOnly draco.DracoGenTest"
sbt "testOnly draco.DrakeParseTest"
sbt "testOnly draco.primes.PrimesRulesTest -- -z \"PrimesFromNaturalSequence\""
```

Command-line tools run against the assembled JAR — rebuild after changing source:

```bash
bin/draco-gen verify draco/base/Meters.json     # regenerate and diff against checked-in source
bin/draco-gen discover draco/base/Base.json     # rebuild a domain's member list
bin/draco-sc who-extends DracoType              # runtime query against the JAR
```

DRAKE has a CLI (`emit | parse | check`) reachable through the assembled JAR; it has no
`bin/` wrapper yet.

The current release is `v0.1.0-beta.1` (2026-12-13), the first beta, an experimental pre-release (the release before it is
`v2.0.0-alpha.6`; the new number sorts below it). The build version on `dev`, the development branch since 2026-12-13, is `0.1.0-beta.2-SNAPSHOT`:
a build after that release, not a release. `main` receives only fast-forward merges from `dev`, at a release, so from the
next release on a clone of `main` builds the released jar (today `main` stands three documentation commits past the tag,
at the same snapshot). Releases are published on tag push, and the workflow refuses a tag that does not equal the
build version, so the suffix comes off in the commit that is tagged.

## Getting started

Setup and the projection loop are target-specific, so there is one guide per target:

| Guide | Status |
|---|---|
| [`GETTING_STARTED_TARGET_SCALA.md`](GETTING_STARTED_TARGET_SCALA.md) | realized — the only working projection |
| [`GETTING_STARTED_TARGET_HASKELL.md`](GETTING_STARTED_TARGET_HASKELL.md) | stub — structure and open questions |
| [`GETTING_STARTED_TARGET_TYPESCRIPT.md`](GETTING_STARTED_TARGET_TYPESCRIPT.md) | stub — structure and open questions |

All three share one structure, because the loop itself is the same in each:

```text
  author X.drake  ->  parse to X.json  ->  project into a target  ->  register  ->  verify
```

Only four things differ by target: the toolchain, the projection command, how you run the
result, and the command set. Everything else — the definition format, the surface
language, what registration means, what the gates check — is target-independent.

A definition is the same text whichever target projects it. This one, a measurement type
for the `Base` domain, is `src/main/resources/draco/base/Meters.drake`, and beside it the JSON
the parser writes:

```text
type Meters from Distance(Double)
  factory
    parameters
      par value Double
domain draco base Base
```

```json
{
  "typeName": { "name": "Meters", "namePackage": ["draco", "base"] },
  "dracoAspect": {
    "derivation": [
      { "name": "Distance", "namePackage": ["draco", "base"], "typeParameters": ["Double"] }
    ],
    "factory": {
      "kind": "Factory",
      "valueType": "Meters",
      "parameters": [ { "kind": "Parameter", "name": "value", "valueType": "Double" } ]
    }
  },
  "domainAspect": { "typeName": { "name": "Base", "namePackage": ["draco", "base"] } }
}
```

It names `Base` as its containing domain, derives from a concrete `Distance(Double)` — so
`Meters` is an atomic term — and gives a factory. Nothing in it is Scala's; what differs
per target is only what comes out the other side. The per-target guide carries the
commands.

## Dependencies

| Library | Purpose |
|---|---|
| [Evrete](https://www.evrete.org/) | rule evaluation |
| [Apache Pekko](https://pekko.apache.org/) | actor runtime |
| [Circe](https://circe.github.io/circe/) | JSON serialization |
| [Logback](https://logback.qos.ch/) | logging |
| [ScalaTest](https://www.scalatest.org/) | testing |

## Project structure

```
src/
  main/
    resources/
      draco/                    -- .drake sources and the normative JSON they parse to
        drake.dlt               -- the DRAKE specification
        base/ primes/           -- Base and Primes domains
        format/ rete/           -- format and rule-evaluation domains
        drake/                  -- the Source domain and the runtime (Presence)
        generator/ generator/carrier/ genscala/ gendrake/ scalatarget/ draketarget/
    scala/
      draco/                    -- projection-canonical framework source, same packages
        dreams/                 -- legacy Service and orion/ scaffolds; domain anchors are staged
  test/
    resources/scenario/         -- the forest scenario: a full trio corpus in the test tree
    resources/ scala/           -- gates, rule tests, example-domain tests
  mods/                         -- engine tier and example domains
    scala/draco/                -- DracoGenerator, Drake, CLIs, DomainBuilder, Assembly
    scala/draco/dreams/         -- generated Dreams, editor.Editor and user.User anchors
    resources/draco/dreams/     -- canonical Drake/JSON domain trios
    scala/domains/              -- World media example chain
    scala/scripts/              -- bin/draco-sc scripts
    resources/domains/          -- example-domain definitions
bin/
  draco-gen                     -- projection CLI
  draco-sc                      -- runtime-query script runner
```

`src/mods` compiles into the same package tree as `src/main`. It holds the hand-written
engine — the projection and surface implementations that the framework does not yet
describe as definitions. Whether that tier is permanent or transitional is an open
question.

## Development Continuity

Claude Code and Codex share [DRACO.md](DRACO.md) as their operating rules and use
[DEVELOPMENT_HANDOFF.md](DEVELOPMENT_HANDOFF.md) for the current checkpoint, verification
evidence and documentation gaps. Both may maintain the project documentation and
[development journal](draco-dev-journal/draco-dev-chapter-00-intro.md); no Cowork intermediary
is required. The journal preserves sourced history, while the handoff tracks current work.
The same handoff protocol applies in either direction, independently of the selected model.

The shared [documentation skill](.draco/skills/update-draco-docs/SKILL.md) and its
link checker are version-controlled alongside these documents. Either agent can
read the skill directly from the checkout; automatic discovery is not required.
Other `.draco` contents, including local settings and worktrees, remain ignored.

The dreams service is being re-laid on Dev's layout of December 15, 2026 (journal chapters 165–166): `draco.dreams.Dreams`
holds the COMMAND vocabulary and will hold the answers; `editor.Editor` is the actor over commands and `user.User` will be the
actor over answers, with `user.UserCLI` between the acting user (a person or an AI model) and the User actor. The first
increment is authored and nothing is wired to it: `Command`, the abstract head, and `Create`, `Read`, `Delete` (each naming a
type) and `Update` (a type's name and its drake `sections`, each one keyword-headed section of a surface); the second, also
unwired, is the answers: `Answer`, the abstract head naming the type the command named, `Accepted` carrying the definition
as held and `Denied` carrying the Problems, so every outcome is one of two kinds; the third is the command rules: `Held`,
the held ontology as a Dreams fact, and `CreateTaken`, `ReadUnknown`, `UpdateUnknown`, `DeleteUnknown`, each denying a
command against what is held (`defines`: a domain or a member, by name and package), and `UpdateMalformed`, denying an update
whose sections the parser refuses (one Problem per section, through `Drake.refusals(held, sections)`, the parser's refusal as
data), generated rule companions nothing fires yet; and each command's `proposal(held)` is the ontology it asks for — a `create` writes the type in its initial form, `type X`
and its domain line (draco.Source's shape, complete from the first command), onto the domain its package names, the first name in
a package being the domain itself; an `update` applies drake sections to the held definition through the parser's
`Drake.update(held, sections)`, each section replacing its slot; a `delete` takes the name off its domain's `types` list and
dictionary; a `read` proposes what is held. The old request
family in `draco.dreams.user` still drives the Editor and retires when the Editor is rewired; while both exist their four
shared simple names are not unique across the ontology, so the five definitions that named the old four bare spell them in
full (`draco.dreams.user.Create`), the convention for a non-unique name, and the six editor bodies that named the held-ontology
fact `Accepted` bare spell it `draco.dreams.editor.Accepted`. Settled conceptually and not yet built: `create`
establishes a type name in its initial form, `update` merges sections by replacing the held definition's slot, every outcome is Accepted or
Denied with Problems, Problem rules are owned by the target ontology (draco's five until a bridge rule), `delete` hides the
archive's files by a leading dot, and the User actor owns persistence. Since December 20 the vocabulary is the OLD user and editor
family again (Dev: "I prefer Request over Command"): `draco.dreams.user.Request` is the head, `Latent` is kept as a domain's name
skeleton or one type's sections, `Response`/`editor.Actual` the one answer with two outcomes, the Generate path preserved, and the
Dreams-package types of December 19 are scaffolding to retire; the first step of the Editor's rewiring (December 24) moved the
nine application globals (`owner`, `initial`, `listing`, `delisting`, `definitionOf`, `refusals`, `creating`, `updating`,
`deleting`) from `Command` onto `Request`, where the scaffolding verbs and `UpdateMalformed` now read them; the second
(December 24) re-shaped `Latent` to Dev's meaning — `name`, `members`, `sections`, a factory — reading the held ontology by the five
accepted cases in its `proposal` (skeleton; re-declared skeleton with dereference; sections; read; initial form), the user `Create`
and `Update` deriving `Request` directly, so a `Latent` already flows through the Editor as it stands; the third (December 24)
made the parser's refusal data on the Latent (`refusals`, a refused section leaving the proposal unchanged) and gave the Editor
its one command rule for the reading, `editor.LatentMalformed`, which denies such a Latent with one Problem per reason; the
fourth (December 25) retired the Dreams-package scaffolding of December 19 — `Command` and its verbs, `Answer`, `Accepted`, `Denied`,
`Held`, the five rules — nothing in the live path reading it, `Dreams` listing `Initialization` alone and the spellings the scaffolding
had forced reverting to the compact form; the fifth (December 25) made Initialization send `Latent`s — a skeleton per domain, then one
whole-surface `Latent` per definition through `draco.Drake.emit`, the Editor untouched — so the live path runs on the `Latent` reading;
the sixth (December 28) took the user `Create` out of the client, which now takes the definitions flat and reads the domains from them,
so that only the Editor's four Held/Unheld rules and `User`'s member list still named the explicit verbs; the seventh (December 28)
retired them — `Create`, `Read`, `Update` and `Delete` in `user` and `CreateHeld`, `ReadUnheld`, `UpdateUnheld` and `DeleteUnheld` in
`editor` are deleted, the Editor registers eight rules (the six core rules, `GenerateRequested`, `LatentMalformed`) and lists six members,
`User` lists `Generate`, `Latent`, `Request` and `Response`. So the paragraphs above on Read, Delete, the four verbs and the four intent
rules describe what stood until then: a request is a `Latent` or a `Generate`; a held name sent alone reads, a name not held sent alone
comes into being, a declaration sent again is no Problem, a member leaves when its domain's skeleton no longer lists it, and no request
removes a domain. Step (5) began the same day with THE BRIDGE (Dev's design of December 18–19): `draco.dreams.user.Bridge` is an abstract
mark; the Editor's factory takes a target ontology's own Problem rules as definition-and-executable pairs (`problemRules`, none by
default) and builds a second knowledge from them beside draco's; a target is judged by draco's rules until its accepted ontology holds a
definition deriving the mark, and from the next message on by the supplied rules INSTEAD — replace, not add. A held bridge with no pairs
supplied does not switch, and a target must hold the `User` domain to declare one. OWNERSHIP followed the same day: the Editor's rule
`ProblemRuleUnowned` denies a message whose resulting ontology holds a bridge while a supplied pair's definition is not held in it as a
rule, by name and package — so a target declares its rules first and its bridge last, and a supplied rule cannot be dereferenced after
the bridge. The last piece of step (5), the User actor owning persistence, began on December 29 with `draco.dreams.user.Changes`: built
from two ontologies, it gives the definitions to write (those the later one holds that the earlier does not, or holds with a different
drake surface) and the members to dereference (those the earlier one holds that the later no longer defines). It is the judgment the
User actor will act on, as data — the Editor's answer reports on one type and misses a domain's changed `types` list and anything that
left — and it names no file; no actor uses it yet. On December 29–31 the thread turned: the acting user's interface is to be a drake
read-eval-print loop that operates as a domain with rules, GitHub #11 was resumed for the hand-written drake parser, and the loop's
domain anchor `draco.drakerepl.DrakeREPL` is staged under `src/mods` (see *Work in progress*), with `Draft`, the text of a
definition in progress, its first member since January 1, 2027.

Journal coverage reaches chapter 182 (December 28, 2026): chapters 181–182 are written from the same session's original record — the bridge (738cbd3) and the ownership of the supplied Problem rules (bd12a87), the first two increments of step (5) of the Editor's rewiring — with a hashed extract and audit. Before that: journal coverage reached chapter 180 (December 28, 2026): chapters 179–180 are written from the original record of the session that received the December 23 handoff — Initialization over flat definitions (962cd34) and the retirement of the explicit verbs and the four Held/Unheld rules (795c597), which closes step (4) of the Editor's rewiring — with a hashed extract and audit. Before that: journal coverage reached chapter 178 (December 28, 2026): chapters 173–178 are written from three original session records — the close of the previous session, a continuation record that holds the handoff exchange of December 23 (1d4b133), and the session that received it — through the Editor's rewiring on the `Latent` reading in five gated increments: the application globals on `user.Request` (beca13b), `Latent` a concrete request reading the held ontology by the five accepted cases (cf1fb73), the parser's refusal as data on a `Latent` with `editor.LatentMalformed` (04b0c1e), the Dreams-package scaffolding of December 19 retired (ceab043), and Initialization sending `Latent`s (ce83a34), with the example actor tests' fixed waits bounded after one failed gate (83696c4); every chapter from the original records with a hashed extract and audit. Before that: journal coverage reached chapter 172 (December 23, 2026): chapters 170–172 continue the receiving session through the vocabulary reversal of December 20 (the old user and editor families stand, the Generate path preserved, `Latent` kept as a name skeleton or one type's sections), the idempotent-`Latent` direction and the restoration of `DomainDictionary` as the type the ontology holds (f3448b6), the `Latent` reading for members accepted, and Dev's devolution principle withdrawn for dereference with an explicit domain dereference deferred indefinitely — nothing under the reading built, every chapter from the original record with a hashed extract and audit. Before that: journal coverage reached chapter 169 (December 20, 2026): chapters 167–169 continue the receiving session through the five gated increments that build the Dreams side of the dreams layout — the command vocabulary (67a7e15), the answers (6f3f88b), the held fact and four command rules (6f555e9), the application of a command to the held ontology by its own `proposal`, a `create` writing the type in its initial form on Dev's Source-and-Target point (5d1938c), and the fifth rule over the parser's refusal as data (5cd0500) — nothing reading them yet, every chapter from the original record with a hashed extract and audit. Before that: journal coverage reached chapter 166 (December 19, 2026): chapters 164–166 continue the receiving session through the first
commit on `dev` (dab1d30) and the conceptual refinement of the dreams layout on Dev's words — commands and answers in
`draco.dreams.Dreams`, `create` a type name and `update` drake sections, Accepted or Denied with Problems, Problem rules owned
by the target ontology with draco's five until a bridge rule, `delete` hiding the archive files by a dot, the User actor owning
persistence — with the Dreams command vocabulary recommended as the first increment and deferred for the journal; nothing
authored. Before that: journal coverage reached chapter 163 (December 13, 2026): chapter 162 closes session 4589052c with the journal commit
8a580b8, the first dreams point (recommended, not accepted) and the handoff (ccbe7ac); chapter 163 opens the receiving
session, which verifies the findings, restates the point and takes Dev's decision for a `dev` branch, `main` receiving
fast-forward merges only. Before that: journal coverage reached chapter 161 (December 13, 2026): chapter 161 continues the same session through the release of
v0.1.0-beta.1 (8684d3e, tagged and published) and the next snapshot version on `main` (b20a359). Before that: journal coverage reached chapter 160 (December 13, 2026): chapters 159–160 continue the same session through Dev's
correction that an AI model uses the same dreams service a person would, the decision "beta first", the drake-first target
guides (5060e5b) and the release notes for 0.1.0-beta.1 (c3e8e6a). Before that: journal coverage reached chapter 158 (December 10, 2026): chapters 157–158 continue the same session through the consumer
rehearsal of ontology validation (b33a47a), `draco.ProblemsOf` with the declared name `empty` (9b020ff) and the four remaining
`ArrayBuffer()` values (e8ef07f). Before that: journal coverage reached chapter 156 (December 9, 2026): chapter 156 continues the same session through the build version
(`0.1.0-beta.1-SNAPSHOT`) and the `Draco-Commit` line in the packaged jar's manifest, with its own extract and audit. Chapters 153–155 continue the same session through two trims of the
build's own dependency list, the deletion of the older `org.nexonix` sources (baseline 1361 tests / 98 suites), the release workflow's
check of the thin jar, Dev's decision that the thin jar is built by `sbt package` in a clone and not supplied by a release, and a
fresh-clone rehearsal, with their own extract and audit. Chapters 149–152 cover the close of that session (the gate for
`DomainBuilder.canonical`, the handoff, e11cd12) and the new session that received it (the packaged jar reduced to `draco/`
alone, the consuming build's dependency list measured), from two session records with one extract and audit. Chapters 147–148 continue the same session through the pause of
GitHub #11 at Dev's direction, DRACO as a thin binary dependency for work done in a separate environment, a consumer
rehearsal outside the repository and `DomainBuilder.canonical`, with their own extract and audit. Chapter 146 continues the same session through the symbol
table's commit and the Scala expression renderer as the definition `genscala.ValueSpellingOf`, with its own extract and audit.
Chapters 143–145 continue the same session through the
formals check's commit and the first four increments on the Scala side — the brace rewrite removed, the type-form
renderer, the precedence table and the symbol table as definitions — with their own extract and audit.
Chapters 140–142 continue it through the
element refusals as data and the formals check as a core definition, with their own extract and audit.
Chapters 137–139 continue it through a
method's formals on TypeElement, the refusals ahead of rendering and the failure form as data, with their own
extract and audit. Chapters 134–136 continue it through the
reference renderers' removal and the formal spelling and slot rule as definitions, with their own extract and audit.
Chapters 130–133 continue that session through the
renderer thread — the dead type converter, the type-form, expression and element renderers and the fixity and
keyword tables as definitions — with their own extract and audit. Chapters 128–129 cover the session that wrote
chapters 113–127 and then built the definition-backed assembly and the single type-form renderer of the
drake emitter, with their own extract and audit. Chapters 113–127 cover the work from
the named-construction repairs of October 26 through the six definition-backed sections of the
drake surface on November 10, including the Codex tracker reconciliation of November 4–5 and its
verification. Four retrieval audits under `draco-dev-journal/sources/` (three Claude Code records
and the Codex rollouts) state their boundaries and exclusions. The latest code checkpoint is
c70d6b8, verified by Dev at 1183 tests / 82 suites; DRACO.md section 1 and DEVELOPMENT_HANDOFF.md
carry the current baseline. Before these, chapters 105–112 cover role presence, executable empty
roles, example membership
and loading, four conversion-rule repairs, Cartesian and Observable, Provider and Consumer,
and the handoff correction. The
[earlier retrieval audit](draco-dev-journal/sources/codex-2026-10-22-to-26-audit.md) preserves
42 completed Codex exchanges plus the open journal-recovery acceptance, and recovers the prior
Claude handoff close. Historical Status sections remain intact. An earlier code checkpoint
was the example body sweep with the assembly validator's identity comparison on October 31 (record git-record-2026-10-31-1436), verified by Dev at 983 tests / 77 suites and committed as ded1b5b; before it the example map closed as a gate on October 31 (record git-record-2026-10-31-1105), verified by Dev at 982 tests / 77 suites and committed as 7be1497, the coordinate surfaces and companions, 23333f3, verified at 974 tests / 77 suites, and the Intent json factories, 3a3cbfc, verified at 967 tests / 76 suites, both on October 31, then the sibling report factories, 8540341, verified at 956 tests / 75 suites, and the LocationReport json factory, e138f04, 947 tests / 74 suites, both on October 30.
That repair closed the recommendation the handoff had preserved as unaccepted.
[The resumption prompt](DEVELOPMENT_RESUME_PROMPT.md) and [handoff](DEVELOPMENT_HANDOFF.md) are
shared by Codex and Claude Code. The following
paragraphs retain the earlier development chronology. The bridge's historical full run passed
685 tests / 49 suites; the Dreams skeleton full run passed 701 tests / 50 suites, both
run by Dev with unchanged report-only baselines. The first authoring slice landed on
2026-10-09 (`Latent` → `Editor` actor → `Actual`, the `DomainOntology` rename, ontology-relative
derivation validation and `ServiceConfiguration`), committed as 462cde6 after Dev's full run passed
713 tests / 51 suites with unchanged report-only baselines. The derivation relationship followed
as d181e64 (built 2026-10-09, Dev's full run 723 tests / 52 suites on 2026-10-10), and the Editor became
the holder of the accepted ontology as efa9085 (2026-10-12, Dev's full run 733 tests / 53 suites).
Two more increments were built and probe-verified the same afternoon, and Dev's full run passed
735 tests / 53 suites with every report-only figure unchanged: the Editor's grown ontology reaching
the caller through a consumer on its factory, and the CRUD reading — Latent moved to User as the
request, User's abstract Response derived by Editor's Actual, the dependency running one way. A
third followed in the same commit, and Dev's full run on 2026-10-13 passed 741 tests / 54 suites with
every report-only figure unchanged: the initialization client, draco as its own first User, whose
endogenous run accepts all eighteen canonical domains once SelfDeclaration compares name and package
with parameters free. The Request family followed on 2026-10-13, committed as 5057a5c after Dev's full
run passed 744 tests / 54 suites with every report-only figure unchanged: Request abstract in User,
Latent deriving it, the Editor dispatching by case, two engine gaps closed on the way. Read followed
the same evening, committed as 799e9ae after Dev's full run passed 747 tests / 54 suites with every
report-only figure unchanged: one domain by name, answered with an Actual from the accepted ontology.
Delete followed on 2026-10-14, committed as f4336a4 (751 / 54 expected; the run's output was not
pasted): `excluding` in core, the third branch, and the judgment shared as one global on the Editor.
Then, in one commit (78bff9d) after Dev's full run passed 768 tests / 54 suites with every report-only
figure unchanged: Create and Update as verbs over the abstract Latent shape, and the Editor's judgment
moved into four Editor-domain rules over an Accepted fact, the actor thinned to a membrane and codec
eligibility made transitive.

<!-- draco-docs-synced-through: chapter 182 -->

Role slots now carry `Presence(RuleAspect)` and `Presence(ActorAspect)`. The containing
record omits an Absent field and writes a Present aspect directly as its existing JSON
object, including an empty object. The decoder preserves field presence; role selection,
Drake emission, completeness and stub checks use presence independently of content.
This field encoding does not introduce a standalone codec for Presence. BodyElement and
ActorAspect now have canonical plain-type surfaces; their former role exhibits are
covered by RolePresenceTest, with no frozen fixtures or corpus exclusions.

The six example domains now explicitly include all 48 existing JSON definitions: sixteen
previously omitted members were added to their already-declared owners on October 23.
Five domain surfaces were added, with reciprocal membership and trio checks. All four audited OriginateReport conversions (Aerial, Marine, Terrestrial and Ethereal) now live in their definitions; exact
projection checks and runtime cases pin their generated Scala, defaults and callback
behavior, including integer truncation toward zero for positive and negative inputs. The example generation comparison is
48 matches / 0 differences since October 31 and is now a gate, ExampleDomainsGenTest asserting zero differences, errors and missing companions over all 48 example definitions: the four ConsumeReport trios took their surfaces with their JSON re-canonicalized and the last nine hand-written companions (three ConsumeReports, five domain objects, aerial Input) became the generator's output. The map had read 39 / 9 after the Position and Location companions of October 31 took the generator's inferred codecs, 37 / 11 after the Output repair of October 29, 36 / 12 after Consumer. The example bodies were swept on October 31, verified by Dev at 983 tests / 77 suites: the twelve definitions the compact form changes (four Creators, four OriginateReports, aerial Input, terrestrial Output, world Consumer and Provider) carry their `uses` records, re-emitted surfaces and regenerated Scala with selective imports; the other 36 spell only own-package and host names. The assembly validator compares a consumer's message type with the actor's by identity through the definition's record, where it compared text; the shortened spellings would have failed both assembly suites otherwise.
See EXAMPLE_DOMAIN_AUDIT.md for the pre-change evidence and remaining gaps.

Example loading now supplies an explicit caller scope: the canonical dependencies and six
example domains, ScalaTarget HostBindings (including io.circe.HCursor), and the caller-owned
AerialSink binding. ExampleLoadingTest verifies all 48 definitions through two-stage loading,
independently of declaration order, and rejects either missing external binding. The sink
is an observation boundary, not a member of the ontology or the shared target vocabulary.
Loading coverage does not establish that the examples generate faithfully; ExampleDomainsGenTest does, as a gate.


World Cartesian now carries its tuple overload in Drake/JSON as a global method with a
strict tuple parameter. Its regenerated Scala preserves the lazy scalar factory, zero
defaults and Null, and includes inferred x/y/z codecs. Focused checks pin exact projections,
evaluation behavior, codec round-trip and missing-coordinate defaults. Observable, geodesy
and actor behavior are unchanged by this repair.


Observable now carries fromGeodetic/toGeodetic in its definition, preserving strict helper
parameters and lazy frame factories. Its generated codecs carry both nested Cartesian frames.
The example caller explicitly binds Geodesy, whose existing mathematics remains unchanged;
it is a helper binding, not an ontology member or shared Scala target vocabulary.


World Provider now declares its actor role and existing target(msg) forwarding action in
Drake/JSON. Generated Scala retains lazy callback capture and inert signal handling;
focused actor harness checks cover delivery identity, continued behavior and callback timing.


World Consumer now carries its existing Position-to-Location branch in Drake/JSON, using
the Observable helpers and the same rounding to integer metres. Other messages remain
ignored; lazy provider capture and inert signal behavior are covered by actor checks.


The October 26 development checkpoint is in [DEVELOPMENT_HANDOFF.md](DEVELOPMENT_HANDOFF.md),
with a copyable opening prompt in [DEVELOPMENT_RESUME_PROMPT.md](DEVELOPMENT_RESUME_PROMPT.md)
for either Codex or Claude Code. Latest Dev-verified increment: the example body sweep and the assembly validator's identity comparison on October 31 (record git-record-2026-10-31-1436), 983 tests / 77 suites, committed as ded1b5b. Before it: the example map closed as a gate on October 31 (record git-record-2026-10-31-1105), 982 tests / 77 suites, committed as 7be1497. Before it: the Position and Location surfaces and companions, 974 tests / 77 suites, committed as 23333f3, the Intent json factories, 967 tests / 76 suites, committed as 3a3cbfc, both on October 31, and the sibling report factories of October 30 (8540341), 956 tests / 75 suites.
The named-construction qualification repair preserved there was accepted and built the same day.
Journal chapters 105–112 cover the subsequent session, sourced from original Codex messages
that survive both observed compactions, with the prior Claude closing exchange also recovered.
The [source audit](draco-dev-journal/sources/codex-2026-10-22-to-26-audit.md) states the frozen
boundary and exclusions; chapter 112 preserves the journal omission and its correction.


Issue tracking was reconciled on November 4, 2026: 32 open issues reviewed, eight closed with
Dev's approval, 24 retained with current status/evidence. The reconciliation was verified read-only
on November 8: every closure stands, two comments were corrected by follow-up (#50, #46), nothing was
reopened. The shared development workflow in [DRACO.md](DRACO.md) checks issue ownership before each
increment and cites it in the commit's record; the issue itself is updated when a thread closes or
when Dev asks. See [DEVELOPMENT_HANDOFF.md](DEVELOPMENT_HANDOFF.md) for the current checkpoint;
neither tracker step advances the journal's chapter-112 coverage.
