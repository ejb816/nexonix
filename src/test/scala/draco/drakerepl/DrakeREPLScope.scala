package draco.drakerepl

import draco._

/** The scope a caller of the drake REPL supplies (2027-01-01): the canonical domains and the staged
  * anchor, declared explicitly. `draco.drakerepl.DrakeREPL` is not a canonical domain, so the canonical
  * scope alone does not know it, and a member's domain pointer is unknown there — the first staged
  * domain with a member of which that is true. Nothing defaults to this scope; a test names it. */
object DrakeREPLScope {
  val anchor: TypeName = TypeName("DrakeREPL", Seq("draco", "drakerepl"))
  val domains: Seq[TypeName] = DomainBuilder.canonical :+ anchor

  lazy val scope: NameResolution =
    new NameResolution(DomainBuilder.identities(domains), draco.scalatarget.HostBindings.vocabulary)
}
