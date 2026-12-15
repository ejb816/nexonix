# Getting Started — Target: Scala

**Status: realized.** Scala is the only target with a working projection today. The whole
corpus is projection-canonical against it and three gates hold it that way.

One of a family — see also `GETTING_STARTED_TARGET_HASKELL.md` and
`GETTING_STARTED_TARGET_TYPESCRIPT.md`. All three follow the same structure, because the
part that matters is the same in each: **only sections 1, 4, 5 and 6 are genuinely
target-specific.**

> **The one thing that matters most: use Java 17.** Draco's Scala target is pinned to
> JDK 17. A newer JDK (21, 23, 25, …) fails with errors like `bad constant pool index`.

---

## 0. What is the same for every target

Authoring is target-independent. You write a **definition** in drake; a **target** projects it. The JSON is never
written by hand: it is the parser's reading of the drake source.

```text
  author X.drake         the source — the definition, written in drake
     |
     +-- parse --------> X.json   the normative form, the only one loaded at runtime
     |
     +-- project ------> X.<target>   source in a programming language
     |
  register X in its domain's types list (the domain's own .drake, parsed again)
     |
  verify                 the gates hold definition, surface and projection together
```

Nothing in that loop is Scala's. What each target supplies is a **toolchain** (§1), a
**projection command** (§4), a way to **run** the result (§5), and its own
**command set** (§6). The rest of this file is those four things for Scala.

The definition format itself is described in `README.md`; the surface language is
specified in `src/main/resources/draco/drake.dlt`.

---

## 1. Toolchain

You need four things: **Git**, **JDK 17**, **sbt**, **scala-cli**. The Scala trio is
easiest in one shot with [Coursier](https://get-coursier.io) (`cs`); Git installs
separately.

### macOS

Using [Homebrew](https://brew.sh):

```bash
brew install git
brew install coursier/formulas/coursier
cs setup --jvm temurin:17 --yes          # sbt, scala-cli, scala + a Java 17
```

Open a **new** terminal, then pin Java 17 (zsh):

```bash
echo 'export JAVA_HOME="$(/usr/libexec/java_home -v 17)"' >> ~/.zshrc
source ~/.zshrc
```

### Linux / Unix

```bash
sudo apt-get update && sudo apt-get install -y git      # or your distro's manager

curl -fL "https://github.com/coursier/launchers/raw/master/cs-x86_64-pc-linux.gz" | gzip -d > cs
chmod +x cs
./cs setup --jvm temurin:17 --yes
```

Coursier adds itself and Java 17 to your shell profile — open a **new** terminal. For
ARM and other architectures see
[get-coursier.io](https://get-coursier.io/docs/cli-installation).

### Windows

**A — winget (PowerShell):**

```powershell
winget install --id Git.Git -e
winget install --id EclipseAdoptium.Temurin.17.JDK -e
winget install --id VirtusLab.ScalaCLI -e
winget install --id sbt.sbt -e            # if unavailable, use path B
```

**B — Coursier:** download `cs-x86_64-pc-win32.zip` from the
[releases](https://github.com/coursier/launchers/releases), unzip, then:

```powershell
.\cs.exe setup --jvm temurin:17 --yes
```

> The `bin/` tools are Bash scripts — run them from **Git Bash** or **WSL**. `sbt` and
> `scala-cli` work fine in PowerShell.

### Verify

Fresh terminal. Java must report **17**:

```bash
git --version
java -version        # -> openjdk version "17.x.x"   <- must be 17
sbt --version        # -> sbt ... 1.12.9
scala-cli version
```

---

## 2. Clone

```bash
git clone https://github.com/ejb816/nexonix.git
cd nexonix
```

---

## 3. Build and test

The first `sbt` command downloads sbt, Scala 2.13, and dependencies — a few minutes
**once**, then cached.

```bash
sbt compile
sbt test                                                # the whole suite
sbt "testOnly draco.DracoGenTest"                       # projection gate
sbt "testOnly draco.DrakeGenTest draco.DrakeParseTest"  # surface gates
sbt "testOnly draco.primes.PrimesRulesTest -- -z PrimesFromNaturalSequence"
```

Or the interactive shell, to avoid repeated JVM startup:

```bash
sbt
> test
> ~compile          # recompile on every file change
> exit
```

A green suite means all three representations agree: definitions, surfaces, and projected
Scala.

---

## 4. Project a definition into Scala

Build the JAR once, and again after any source change:

```bash
sbt assembly        # -> target/scala-2.13/draco-<version>.jar
```

Then the smallest end-to-end loop — a new measurement type in the `Base` domain. Every step
but the final `sbt test` was run on 2026-12-10 on a scratch copy of the tree, with the compiled classes rather
than the assembled jar.

**Write the definition**, in drake, at `src/main/resources/draco/base/Celsius.drake`:

```text
type Celsius from Cardinal(Double)
  factory
    parameters
      par value Double
domain draco base Base
```

**Parse it** to the normative JSON (`DrakeCLI` has no `bin/` wrapper yet). The JSON is the
parser's output and is never edited by hand:

```bash
java -cp target/scala-2.13/draco-*.jar draco.DrakeCLI parse src/main/resources/draco/base/Celsius.drake > src/main/resources/draco/base/Celsius.json
```

**Project it:**

```bash
bin/draco-gen generate src/main/resources/draco/base/Celsius.json > src/main/scala/draco/base/Celsius.scala
```

**Register it** in its domain: add the line `Celsius` to the `types [ … ]` list of
`src/main/resources/draco/base/Base.drake`, after `Cardinal`, then parse and project `Base`
the same way (`Base.drake` to `Base.json`, `Base.json` to `Base.scala`; one line of
`Base.scala` changes, its list of member names).

**Verify:**

```bash
bin/draco-gen verify src/main/resources/draco/base/Base.json                       # the domain lists exactly its package siblings
java -cp target/scala-2.13/draco-*.jar draco.DrakeCLI check src/main/resources     # every surface and its JSON agree: drift 0
sbt test                                                                           # all three gates
```

Both tools take file paths relative to where they are run, and `verify` checks a DOMAIN's
definition, not a single type's.

### What the Scala projection looks like

A type becomes a `trait` plus a companion `object`. The companion carries the type's own
`typeDefinition` (loaded at runtime from the definition), a `dracoType`, a `domainType`,
a factory `apply`, and a `Null`.

Two Scala-specific consequences worth knowing, both listed as residues in `README.md`:

- **Every companion member is `lazy val`.** Scala 2's application-object initialization
  defers eager values, which reads as null across objects. The projection enforces this.
- **Codecs are derived**, using the host JSON library's encoder/decoder pair, for types
  whose factory parameters are all encodable.

---

## 5. Run and use

```bash
sbt "runMain draco.CLI"                            # via sbt
java -cp target/scala-2.13/draco-*.jar draco.CLI   # or from the jar
```

In Scala, a projected type is used directly:

```scala
val c = Celsius(21.5)
c.value                 // 21.5
Celsius.typeDefinition  // the definition, loaded at runtime
Celsius.dracoType       // Type[Celsius]
```

Definitions are resolved through a `DefinitionPath` whose default roots come from the
JVM classpath. A name found at more than one root is a hard error, not a silent choice.

### Draco as a binary dependency

`sbt package` builds a **thin** jar, `target/scala-2.13/draco_2.13-<version>.jar`: Draco's own
classes and definitions under `draco/` and nothing else — no example domains, no logging
configuration, no third-party classes. It is obtained by building it: a service developer
clones this repository, read-only, and runs `sbt package` there. A GitHub release does not
supply it — the jar a release carries, `draco-<version>.jar`, is the assembled jar for the
command-line tools, with every third-party library inside, and is not a dependency. (The
release workflow builds the thin jar only to check its contents, so a clone at a release tag
yields a clean one.) A project that holds the thin jar as a dependency declares the
third-party libraries in its own build.

**Building it.** In a fresh clone, with JDK 17 and sbt (§1):

```bash
git clone https://github.com/ejb816/nexonix.git && cd nexonix && sbt package
```

Check out the commit or tag you mean to build before `sbt package`; the default branch is
`main`. Since 2026-12-13 development is on the `dev` branch and `main` receives nothing but fast-forward
merges from it, at a release, so from the next release on a clone of `main` builds the released jar. The jar is `target/scala-2.13/draco_2.13-<version>.jar`, the version being the one in
`build.sbt` at that commit, so two commits under one version produce jars of the same name.
At the release tag `v0.1.0-beta.1` that version is `0.1.0-beta.1` and the jar is `draco_2.13-0.1.0-beta.1.jar`;
check out the tag to build the release's dependency. After the release `dev` reads `0.1.0-beta.2-SNAPSHOT`, and so does
`main` until the next release (it stands three documentation commits past the tag), so a clone of either yields
`draco_2.13-0.1.0-beta.2-SNAPSHOT.jar`: a build after the release, not a release. The name alone
does not identify the commit, so since 2026-12-09 the jar's manifest does: `unzip -p <jar> META-INF/MANIFEST.MF`
shows a line `Draco-Commit:` with the full hash of the commit packaged, `-dirty` appended when a tracked file
differed from it, or `unknown` when git could not answer.
Running `sbt test` first is optional for a consumer; the suite is Draco's own gate. Rehearsed
on 2026-12-07 from a fresh GitHub clone at `971faa7`: the jar's entry list was identical to
the one built in the working tree (836 entries under `draco/`, none outside `draco/` and
`META-INF/`). That machine already held sbt's downloaded plugins and libraries; a first build
on a machine without them needs network access to fetch them, which the rehearsal did not test. The list below was measured on 2026-12-03, by reading
what the jar's classes reference and by running a stand-in consumer project (definitions
parsed, checked, generated, compiled, loaded, validated and run, in a bare session and through
a generated actor) on exactly these libraries and their own transitive dependencies:

| needed | library | version built against |
|---|---|---|
| always | `"org.scala-lang" % "scala-library"` | 2.13.16 |
| always | `"org.scala-lang" % "scala-reflect"` | 2.13.16 |
| always | `"org.scala-lang" % "scala-compiler"` | 2.13.16 |
| always | `"io.circe" %% "circe-core"` | 0.14.1 |
| always | `"io.circe" %% "circe-parser"` | 0.14.1 |
| always | `"org.evrete" % "evrete-core"` | 4.0.3 |
| always | `"org.apache.pekko" %% "pekko-actor-typed"` | 1.2.0-M1 |
| only for `draco.service.zeromq` | `"org.zeromq" % "jeromq"` | 0.6.0 |

Draco's own build also lists `logback-classic`, and for its tests alone
`circe-optics` and `pekko-actor-testkit-typed` (`evrete-dsl-java`, `scala-swing` and `jline`, which nothing used, left the
build on 2026-12-03, and `circe-generic` on 2026-12-07 with the one older source file that imported it). No class in the jar
references any of them and the stand-in consumer ran without them; `pekko-actor-testkit-typed`
is worth declaring in the consumer's test scope if its tests drive actors as Draco's do.

**Logging is the consumer's.** The jar ships no logging configuration and no backend, and no
Draco class references a logging API; Pekko logs through SLF4J. With a backend and no
configuration of its own, a consumer gets that backend's default (logback: DEBUG and above on
the console).

Three rules a consumer meets:

- **Declare Draco's domains beside your own.** A consumer's definitions name the framework's
  types, so the two-stage loader needs them:
  `DomainBuilder.load(DomainBuilder.canonical ++ own, bindings)`.
- **Spell a non-unique simple name in full.** A bare name resolves by unique lookup across the
  whole ontology; the same simple name on both sides of a transform, or one Draco already
  holds, is ambiguous bare.
- **One root per definition.** A consumer definition whose name and package the jar already
  holds is refused as defined at two roots. The jar occupies `draco` alone.

**What this beta offers, and what it does not yet.** The route this guide describes is files
and command-line tools: definitions authored in drake, parsed, loaded, judged by
`ProblemsOf.problems` and projected. It is what works today, for a person and for an AI model
assisting or representing one alike, and it is NOT Draco's design for authoring. The design is
the dreams service (`draco.dreams`): a user adds one increment at a time — a definition to a
domain, a domain to the ontology — as a create, read, update or delete request; the service
holds the accepted ontology, judges each increment against it, and the domain rules answer.
Dreams is not complete in this beta: its definitions are staged, nothing runs it as a service,
and its rules answer with refusals (`Problem`s) only, not with guidance toward the next
increment. Until it is, the caller holds its own ontology between runs and judges it itself.

**Validating a consumer ontology.** The loaded ontology is judged by Draco's six core rules, fired in
one session over its domains, every definition and the ontology itself. Since 2026-12-10 that judgment is
one call, the definition `draco.ProblemsOf`:

```text
val ontology = DomainBuilder.load(DomainBuilder.canonical ++ own, HostBindings.vocabulary)
val problems = ProblemsOf.problems(ontology)     // Seq[Problem]; empty is acceptance
```

Each `Problem` carries a `subject` (the TypeName it is about) and a `message`. Every call builds a knowledge
and a session of its own and closes the session; the ontology is not changed. (`DomainBuilder.validate` is
the older check of ONE domain against the classpath, not this judgment.)

Rehearsed on 2026-12-09 with a stand-in of three domains (an inbound and an outbound message domain and a
transform domain between them, two rules) against the jar built at `31b773a` and the libraries of the
table above, no others, the session then written by hand: 21 domains, 169 definitions, no problems; rerun
on 2026-12-10 through `ProblemsOf.problems` with the same results. Five planted faults, each refused by name:

| fault | refused by | what it says |
|---|---|---|
| a member deriving from a type nothing defines | the loader, before any rule | `Unknown type '<path>' in the supplied ontology and bindings` |
| a listed member with no definition | `Completeness` | `member <Name> is declared but unauthored` |
| a second domain listing a member another domain owns | `Uniqueness` | `name <path> is owned by more than one domain` (once per owner) |
| two rules of one domain whose fact types are related by derivation | `FactDisjointness` | names the domain and the pair |
| a domain removed (`ontology.excluding`) that another's member derives from | `DerivationResolvable` | `member <Name> derives from a type the ontology does not define` |

Two things worth knowing from it. Through `DomainBuilder.load` a dangling parent never reaches
`DerivationResolvable`: resolution is strict and refuses it first; the rule judges an ontology composed
or changed afterwards (`including`, `excluding`). And a target message type that derives from a source
message type is refused in the transform between them, its rules declaring both as facts — keep the two
sides' message types unrelated by derivation.

---

## 6. Command reference

**`bin/draco-gen`** — projection CLI (wraps `draco.GeneratorCLI` in the assembled jar):

| Command | Does |
|---|---|
| `generate <path>` | project one definition to stdout |
| `generate-multi <paths…>` | project a family into one file |
| `compile <path>` / `compile-multi <paths…>` | project and compile, reporting errors |
| `inspect <path>` | show the loaded definition |
| `discover <path>` | rebuild a domain's member list from its directory |
| `verify <path>` | check that a DOMAIN definition lists exactly its package siblings |

**`draco.DrakeCLI`** — surface CLI, no wrapper yet:

| Command | Does |
|---|---|
| `emit <root> [--write]` | re-render every `.drake` under a root from its JSON (drift report; writes only with `--write`) |
| `parse <path>` | parse one drake source to its definition JSON, on stdout — the authoring step |
| `check <root>` | round-trip every surface under a root |

**`bin/draco-sc`** — runs a script from `src/mods/scala/scripts/` via scala-cli against
the local jar: `derivation-chain`, `diff-type`, `inspect-type`, `list-domain`,
`list-domains`, `who-extends`.

```bash
bin/draco-sc list-domains
bin/draco-sc who-extends DracoType
```

> Both `bin/` tools need the assembled jar. `no draco-*.jar found` means run
> `sbt assembly`. On Windows, use Git Bash or WSL.

---

## Troubleshooting

- **`bad constant pool index` / odd classfile errors** — wrong Java. `java -version` must
  say **17**. macOS: `export JAVA_HOME="$(/usr/libexec/java_home -v 17)"`; elsewhere point
  `JAVA_HOME` at Temurin 17. Homebrew's `sbt` otherwise pulls the newest JDK.
- **First run is slow** — downloading the compiler and dependencies into `~/.sbt` and
  `~/.cache/coursier`. Later runs are fast.
- **`no draco-*.jar found`** — run `sbt assembly`.
- **`permission denied` from `bin/…`** — `bash bin/draco-gen …`, or `chmod +x bin/*`.
- **sbt can't find a JDK** — set `JAVA_HOME`, ensure `java` is on `PATH`, open a fresh
  terminal.
- **A gate fails after you edit one file** — a definition is three artifacts. Change
  `X.drake`, then parse it to `X.json` and project `X.scala` again. That is what the gate is telling you.

---

## Optional: an IDE

The CLI is enough for everything above. If you prefer an editor, **IntelliJ IDEA** with
the **Scala plugin** imports the sbt build directly — open the project folder and let it
import. Set the project SDK to **Java 17**.
