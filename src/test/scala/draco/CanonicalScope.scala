package draco

/** The scope every test that generates corpus Scala supplies explicitly (2026-10-21): the
  * identity-only ontology of the canonical domains — stage one of two-stage loading, composed
  * from anchors alone — and the ScalaTarget's declared host vocabulary. Nothing defaults to it;
  * a test names it, as a caller of the loader or of Generate does. */
object CanonicalScope {
  /** The framework's own declaration, `DomainBuilder.canonical` since 2026-12-02; it was listed here. */
  val domains: Seq[TypeName] = DomainBuilder.canonical

  lazy val scope: NameResolution =
    new NameResolution(DomainBuilder.identities(domains), draco.scalatarget.HostBindings.vocabulary)
}
