ThisBuild / organization := "org.nexonix"
ThisBuild / version := "0.1.0-beta.2-SNAPSHOT"
ThisBuild / scalaVersion := "2.13.16"
publishMavenStyle := true

enablePlugins(JavaAppPackaging)

// Use Apache Ivy; necessary to store
//   dependencies in lib directory.
//ThisBuild / useCoursier := true
lazy val dependencies =
  new {
    val circeVersion = "0.14.1"
    val evreteVersion = "4.0.3"
    val pekkoActorVersion = "1.2.0-M1"
    val scalaTestVersion = "3.2.15"
    val scalaVersion = "2.13.16"
    val jeromqVersion = "0.6.0"
    val jeromq = "org.zeromq" % "jeromq" % jeromqVersion
    val pekkoActorTyped = "org.apache.pekko" %% "pekko-actor-typed" % pekkoActorVersion
    val pekkoActorTestkitTyped = "org.apache.pekko" %% "pekko-actor-testkit-typed" % pekkoActorVersion % Test
    val slf4jImpl = "ch.qos.logback" % "logback-classic" % "1.5.11"
    val circeCore = "io.circe" %% "circe-core" % circeVersion
    val circeParser = "io.circe" %% "circe-parser" % circeVersion
    val circeOptics =  "io.circe" %% "circe-optics" % circeVersion % Test
    val evreteCore = "org.evrete" % "evrete-core" % evreteVersion
    val scalaTest = "org.scalatest" %% "scalatest" % scalaTestVersion % Test
    val scalaReflect = "org.scala-lang" % "scala-reflect" % scalaVersion
    val scalaCompiler = "org.scala-lang" % "scala-compiler" % scalaVersion
  }

// The commit a jar was packaged from, for its manifest (2026-12-09). The binary dependency is
// built by `sbt package` in a clone, and every commit under one version builds a jar of the
// same name, so the jar says which commit it is: the full hash of HEAD, with "-dirty" appended
// when a tracked file differs from it, and "unknown" when git cannot answer (no git on the
// path, or a source tree that is not a clone). No timestamp: two builds of one commit agree.
def packagedCommit(base: File): String = {
  def git(arguments: String*): Option[String] =
    scala.util.Try(
      scala.sys.process.Process("git" +: arguments, base).!!(scala.sys.process.ProcessLogger(_ => ())).trim
    ).toOption
  git("rev-parse", "HEAD").filter(_.nonEmpty) match {
    case Some(hash) =>
      if (git("status", "--porcelain", "--untracked-files=no").exists(_.nonEmpty)) hash + "-dirty" else hash
    case None => "unknown"
  }
}

lazy val root = (project in file("."))
  .settings(
    name := "draco",

    /**
     * sbt-native-packager config - creates package for deploying
     */
     Compile / mainClass := Some("draco.CLI"),
     Compile / discoveredMainClasses := Seq(),

     fork := true,
     javaOptions += "-Dslf4j.provider=ch.qos.logback.classic.spi.LogbackServiceProvider",

     // Silence the "X has a valid main method ... but will not have an entry point on the JVM"
     // warning. Draco type companion objects extend App for IDE/sbt run convenience; the JVM
     // static-forwarder conflict with the same-named companion trait is benign in our workflow.
     scalacOptions += "-Wconf:msg=will not have an entry point on the JVM:s",

     // Print full deprecation messages (no "re-run with -deprecation" indirection).
     scalacOptions += "-deprecation",

     // Staging tier: src/mods/scala/draco holds library stand-ins for draco
     // features still under development (e.g. DomainBuilder). They are compiled
     // *into root* — so they ship in the draco jar for early-access users to call,
     // are conflict-checked against src/main/scala/draco as same-package/same-project
     // (a duplicate FQN is a hard compile error), and are testable from src/test with
     // no cross-project cycle. The `mods` subproject below stays scoped to scripts.
     Compile / unmanagedSourceDirectories += baseDirectory.value / "src" / "mods" / "scala" / "draco",

     // Example tier: the `src/mods` example domains (e.g. domains.air) and their
     // execution context are authored as draco-as-a-dependency code and JSON, but
     // are root-compiled so the test suite can build and exercise them directly.
     //   - scala/domains : generated example Scala (domains.* — no FQN clash with draco.*)
     //   - resources     : the example + format-subdomain JSON, on root's classpath so
     //                     TypeLoader.loadType resolves draco.format.dracon.Dracon, domains.aerial.*, etc.
     Compile / unmanagedSourceDirectories += baseDirectory.value / "src" / "mods" / "scala" / "domains",
     Compile / unmanagedResourceDirectories += baseDirectory.value / "src" / "mods" / "resources",

     // Dot files stay off the classpath on every platform (2026-12-17). sbt's default filter
     // is HiddenFileFilter, which on Windows asks for the hidden attribute rather than a leading
     // dot, so src/main/resources/.json and .drake (the nameless domain's anchor) were copied
     // there and loadType(TypeName.Null) found a file instead of the identity definition.
     Compile / unmanagedResources / excludeFilter := HiddenFileFilter || ".*",
     Test / unmanagedResources / excludeFilter := HiddenFileFilter || ".*",

     // The packaged (thin) jar carries draco.* only. The example tier above is compiled
     // and tested here but is not shipped: a consumer has no use for it, and it would
     // occupy the top-level package `domains`, where a consumer definition of the same
     // name is refused as defined at two roots. Packaging only — compilation, tests and
     // the assembled jar are unaffected (2026-12-02). The logging configuration stays out
     // too: a library jar carrying logback.xml competes with the consumer's own, decided
     // by classpath order (2026-12-03). The older org.nexonix classes, filtered here from
     // 2026-12-03, were deleted from the tree on 2026-12-07.
     Compile / packageBin / mappings ~= { _.filterNot { case (_, path) =>
       val entry = path.replace('\\', '/')
       entry == "domains" || entry.startsWith("domains/") || entry == "logback.xml"
     } },

     // The packaged jar's manifest names the commit it was built from (packagedCommit, above).
     Compile / packageBin / packageOptions +=
       Package.ManifestAttributes("Draco-Commit" -> packagedCommit(baseDirectory.value)),

    libraryDependencies ++= Seq(
      dependencies.pekkoActorTyped,
      dependencies.pekkoActorTestkitTyped,
      dependencies.slf4jImpl,
      dependencies.circeCore,
      dependencies.circeParser,
      dependencies.circeOptics,
      dependencies.evreteCore,
      dependencies.scalaTest,
      dependencies.scalaReflect,
      dependencies.scalaCompiler,
      dependencies.jeromq
    ),

    assembly / mainClass := Some("draco.CLI"),
    assembly / assemblyJarName := s"draco-${version.value}.jar",
    assembly / assemblyMergeStrategy := {
      case PathList("META-INF", "services", _*) => MergeStrategy.concat
      case PathList("META-INF", _*)             => MergeStrategy.discard
      case "reference.conf"                     => MergeStrategy.concat
      case _                                    => MergeStrategy.first
    }
  )

// The "mods" tier — content that uses draco-as-a-dependency, modeled on what
// an external author would write on top of the published jar. Depends on the
// root project's compiled output (so it sees draco's API) but intentionally
// introduces NO new third-party dependencies of its own. See src/mods/README.md.
lazy val mods = (project in file("src/mods"))
  .dependsOn(root)
  .settings(
    name := "draco-mods",
    // Scoped to scripts only — library stand-ins under scala/draco are compiled by
    // `root` (see its unmanagedSourceDirectories), not here, to avoid a duplicate
    // draco.* FQN across the two projects and to keep this subproject's sole job the
    // scala-cli scripts.
    Compile / scalaSource      := baseDirectory.value / "scala" / "scripts",
    Compile / resourceDirectory := baseDirectory.value / "resources",
    // Silence main-method-without-entry-point warnings same as root.
    scalacOptions += "-Wconf:msg=will not have an entry point on the JVM:s",
    // Print full deprecation messages (matches root's setting).
    scalacOptions += "-deprecation",
    // No scala-tool config needed: sbt manages the Scala instance (compiler /
    // library / compiler-bridge) automatically. (This build formerly set
    // `managedScalaInstance := false` and hand-supplied scala-tool deps; sbt 1.12's
    // Zinc could not drive that manual bridge setup, so it was dropped 2026-06-01.)
    publish / skip := true
  )

// sbt manages the Scala instance automatically (managedScalaInstance defaults to
// true), which resolves the matching compiler bridge for 2.13.16 on its own.
//
// Removed 2026-06-01: the former `ThisBuild / managedScalaInstance := false` plus the
// hand-supplied `scala-tool` configuration (scala-library / scala-compiler /
// scala2-sbt-bridge). sbt 1.12's Zinc could not instantiate the manually-provided
// compiler bridge — it tried to load `scala.tools.xsbt.CompilerBridge` via the
// CompilerInterface2 ServiceLoader (no-arg ctor) and failed with
// `ServiceConfigurationError`. Letting sbt manage the instance fixes it.
// Removed 2026-12-03: scala-swing, jline and evrete-dsl-java, which no source under main, mods or
// test imports (the REPL comment that stood here was stale). scala-compiler still brings its own
// jline transitively.
// Removed 2026-12-07: circe-generic, whose one importer was an empty object among the older
// org.nexonix sources deleted the same day.
