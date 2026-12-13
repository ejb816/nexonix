## v0.1.0-beta.1 — Draco as a dependency, authored in drake

The first beta, and an experimental one. Since alpha.6 the definition language became the
authoring path, names became scoped by an explicit ontology, the whole drake surface came
to be written and refused by definitions rather than by hand, and the framework was shaped
into something another project can build against: a thin jar holding Draco's own classes
and definitions and nothing else.

Covers dev-journal chapters 74–158 and about two hundred commits since alpha.6.

**About the version number.** `0.1.0-beta.1` sorts *below* `2.0.0-alpha.6`. The alpha
releases were numbered `2.0.0`; this release starts a new line at `0.1.0`, as an experimental
beta pre-release. Take the newest release by date, not by version order.

### Highlights

**Drake is the authoring path**

A definition is written as `X.drake`, and its JSON is the parser's reading of it — never
the reverse. The parser builds full trees for calls, tuples and collection literals, the
infix operators by fixity, lambdas, and every type form (`[T]`, `{T}`, `{K, V}`, their
mutable versions, `A -> B`, tuples, `()`). Evaluation is lazy by default with `now` as the
override; absence is `Presence(T)` rather than the host's option. Every definition in the
corpus is exactly the parser's reading of its own surface, asserted: zero losses across
211 definitions. The alpha.6 limitation "`Drake.parse` is not yet an authoring path" is
closed.

**The drake surface is written by definitions**

Emitting a definition's surface is no longer hand-written code. Its six sections, their
assembly, and the renderers beneath them — type forms, expressions with minimal
parentheses, elements, formals, value-type slots — are definition-backed transforms in
`draco.gendrake`, reading tables that are themselves definitions (`draketarget.Fixity`,
`draketarget.Keyword`). So are the refusals: a definition that cannot take a surface is
reported as `Problem` data. The Scala side has begun the same move: type spelling, the
operator precedence and symbol tables, and the expression renderer are definitions in
`draco.genscala` and `draco.scalatarget`. The rest of the Scala generator is still
hand-written and works as it is.

**Names are scoped by an ontology, and a definition records what it uses**

Short names resolve against an explicit `DomainOntology` and an explicit host vocabulary
(`scalatarget.HostBindings`), never by discovery. Domains load in two stages
(`DomainBuilder.load`): identities first, then bodies. Every definition is in a compact
form and carries a `uses` record of the identities its body names short, so a reader
without the ontology resolves the file from itself. A header's formal parameters live in
the type aspect; a name's parameters are the actual arguments of a reference.

**The domain ontology, and one call that judges it**

Domains are peers in a `DomainOntology` that projects derivation edges between their
members and answers what depends on what. Six core rules judge a whole ontology —
`Completeness`, `SelfDeclaration`, `DerivationResolvable`, `Uniqueness`,
`FactDisjointness` and the `CollectProblems` sink — and since this release that judgment
is one call, itself a generated definition:

```text
val ontology = DomainBuilder.load(DomainBuilder.canonical ++ own, HostBindings.vocabulary)
val problems = ProblemsOf.problems(ontology)     // empty is acceptance
```

**Draco as a binary dependency**

`sbt package` in a clone yields `draco_2.13-0.1.0-beta.1.jar`: entries under `draco/` and
`META-INF/` only — no example domains, no logging configuration, no third-party classes.
Its manifest names the commit it was built from (`Draco-Commit`). The consuming build
declares the third-party libraries itself; the measured list, the steps and the rules a
consumer meets are in `GETTING_STARTED_TARGET_SCALA.md` §5. The jar attached to this
release, `draco-0.1.0-beta.1.jar`, is the *assembled* jar for the command-line tools; it
is not the dependency.

### Also in this release

- `draco.format.dracon.Dracon` as the neutral value wrapper, with explicit `Encoder` and
  `Decoder` capabilities and declared codec payload fields
- Rule and actor roles as `Presence`-typed aspects; every generated rule trait rooted
- `case` as a body element; structured method formals with bounds
- Core definitions `Derivation`, `ProblemsOf`, `FormalsRefusalOf`;
  `TypeDefinition.isStub` as the one definition of a stub
- `draco.rete` wrap types named by every definition that touches the rule engine
- Staged, not complete: `draco.dreams` (User requests, the Editor actor and its rules,
  the initialization client) and `draco.service`, with a ZeroMQ text bridge
- The example domains fully definition-backed, every one a trio, and gated
- Seven former measurements turned into assertions; host syntax in definition values
  bounded to eleven named seam definitions
- Unused libraries and older sources removed from the build

The suite stands at 1371 tests in 99 suites.

### Known limitations

- **Experimental.** The metamodel can still change between betas.
- **Scala is the only realized target.** Haskell and TypeScript remain structure and open
  questions.
- **Dreams is not complete.** The design for authoring is a service that takes one
  increment at a time — a definition into a domain, a domain into the ontology — judges it
  against a held ontology, and has the domain rules answer, for a person and for an AI
  model alike. In this beta that service is staged definitions, nothing runs it, and its
  rules answer with refusals only. What works today is files and command-line tools.
- **The Scala generator is mostly hand-written.** Moving it onto definitions is paused.
- **No activation.** Starting an assembly of accepted actor definitions is deferred.
- **The surface CLI has no shell wrapper.** `DrakeCLI` is reached through the assembled
  jar.
- **JDK 17 is required.**
