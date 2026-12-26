package draco

import draco.scalatarget.DefinitionTrees._

import io.circe.Json
import draco.TypeForm.{ValueTypeText, DraconValueTypeText}

/** The DRAKE projection: the emitter that renders a TypeDefinition to .drake
  * surface, and the parser that reads it back. They are mutual inverses, and the
  * emitter is the spec — for every corpus type `emit(td)` is the canonical input
  * `parse` must invert, gated by DrakeParseTest's surface round-trip.
  *
  * Sibling of the ScalaTarget projection in `Generator`. What the two share — the
  * shape of the expression tree itself — lives in `Expression`; what they each
  * decide is how to spell it.
  *
  * `draco.drake.Drake` is the definition-backed domain type this serves, and it
  * delegates its `generator` here. Same pairing as `draco.Generator` (this
  * imperative engine) with the generator transform domains (GenScala, GenDrake). */
object Drake {
  // --- Emission (JSON TypeDefinition -> .drake surface) ---
  //
  // Where DracoGenerator.expression renders a value tree to Scala's spelling, the
  // expression() below renders the same tree to its drake surface (Haskell forms —
  // \ lambda, -> arrow). emit() writes the drake.dlt TEMPLATE: bare
  // `factory`, `globals` keyword, keyword blocks unbracketed with brackets on the
  // OPENER (a dyn-with-body delimits its own body), `from` omitted when the
  // derivation is DracoType alone. Covers the plain-type template + the rule and
  // actor aspects; codec payload declarations; other codec syntax is rejected loudly.

  /** Render a TypeElement `value` to its drake surface form. Same tree contract
    * as DracoGenerator.expression: a string is host-opaque source text passed through
    * verbatim; {op: [operands]} applies the operator. Haskell-form spellings:
    * "->" renders " -> ", "\" renders \p1 p2 -> body. A tree in a String-typed slot needs no quoting here —
    * the drake surface carries the expression itself (Action.drake's unquoted
    * arrow), quoting is the ScalaTarget projection's concern.
    *
    * TOTAL over the tree language, which includes the two ARGUMENT-POSITION nodes: a
    * tuple "(,)" and a named argument "=". A call is `f(a, b)` — positional arguments
    * first, then `name:value` (drake.dlt APPLICATION SURFACE) — and it is the ONLY
    * spelling: since 2026-09-16 there is no multi-line `parameters` / `par` form to
    * unfold into, so this flat rendering is what every value position gets. The tree
    * keeps `=` as its named-argument key; the surface spells the colon.
    *
    * Since 2026-11-12 the renderer is the definition `gendrake.ExpressionOf` (GitHub #11), which
    * reads the fixity table `draketarget.Fixity` for its parentheses. The REFUSAL of a value
    * outside the tree language — an operator that is neither structural nor in the table, a
    * value that is neither a text leaf nor a single-key node, at any depth — is a definition's
    * too since 2026-11-14: `gendrake.ValueRefusalOf` returns the reasons as texts (there is no
    * definition to name here) and this entry point raises the first, before anything renders.
    * The hand-written renderer, kept as a test reference from 2026-11-12, was removed on
    * 2026-11-13: ExpressionOfTest compares the definition with the authored surfaces instead. */
  def expression (value: Json) : String = {
    if (value != null)
      draco.gendrake.ValueRefusalOf (draco.format.dracon.Dracon (value)).reasons.headOption.foreach (reason => throw new IllegalArgumentException (reason))
    draco.gendrake.ExpressionOf (draco.format.dracon.Dracon (value)).value
  }


  /** Split a type-expression argument list on top-level commas only
    * (commas nested in [ ], ( ), { } belong to an inner expression). */
  private def splitTypeArguments (s: String) : Seq[String] = {
    val args = Seq.newBuilder[String]
    val current = new StringBuilder
    var depth = 0
    s.foreach {
      case c @ ('[' | '(' | '{') => depth += 1; current.append(c)
      case c @ (']' | ')' | '}') => depth -= 1; current.append(c)
      case ',' if depth == 0     => args += current.result().trim; current.clear()
      case c                     => current.append(c)
    }
    val last = current.result().trim
    if (last.nonEmpty) args += last
    args.result()
  }

  /** drake's function arrow in a type expression: `->`, the same token
    * `Drake.expression` renders for a `->` VALUE node and the one drake.dlt names as
    * the "function/type arrow" in Haskell form. The Scala target's `=>` is never a
    * drake token; it is spelled by the generator alone (the parser's string-era
    * converter back to it was removed on 2026-11-11, its emitter half on 2026-11-10). */
  private val drakeArrow = " -> "

  /** Split a type expression on top-level `arrow` occurrences (arrows nested in
    * [ ], ( ), { } belong to an inner type). One segment = no arrow. */
  private def splitTopArrow (s: String, arrow: String) : Seq[String] = {
    val parts = Seq.newBuilder[String]
    var depth, start, i = 0
    while (i < s.length) {
      s(i) match {
        case '[' | '(' | '{' => depth += 1
        case ']' | ')' | '}' => depth -= 1
        case ' ' if depth == 0 && s.startsWith(arrow, i) =>
          parts += s.substring(start, i); start = i + arrow.length; i += arrow.length - 1
        case _ =>
      }
      i += 1
    }
    parts += s.substring(start)
    parts.result()
  }

  /** The value-type slot as the surface spells it — a top-level function arrow parenthesized
    * so the type reads as one token-group between the name and the value, a leaf as authored.
    * Since 2026-11-14 (GitHub #11) the rule is the definition `gendrake.SlotOf`, which ElementOf
    * and DracoAspectOf read directly; a type form anywhere else is `gendrake.TypeFormOf`, and
    * the section transforms no longer receive a type spelling from this emitter. This delegate
    * stays public as the normalizer DrakeParseTest compares the two eras' carriers by. */
  def typeSurface (valueType: Json) : String =
    if (valueType == null) "" else draco.gendrake.SlotOf(draco.format.dracon.Dracon(valueType)).value

  /* The drake keyword of an element kind is read from the definition `draketarget.Keyword`
    * (2026-11-12, GitHub #11): an element carries its kind's own definition, so the kind is
    * its name — `Fixed`, `Dynamic` — and the table maps it to `fix`, `dyn`. A kind with no row
    * (Action, Factory, Pattern: sections, never member lines) is refused by
    * `gendrake.ElementRefusalOf` since 2026-11-14, as a Problem; the lookup that raised here
    * (`bareKeyword`) is gone. */

  /* HOW AN ELEMENT RENDERS (the rule `gendrake.ElementOf` carries). One element at `level` (2 spaces per level). A leaf renders one line;
    * a dyn-with-body BRACKETS its own body (drake.dlt BRACKETS) — its parameters
    * block and its body, whose element named `value` is the result.
    *
    * The brackets sit on the OPENER, not on the container. Bracketing the container
    * marks where the container ends, but the overlap that actually needs resolving
    * is between an opener's last sub-block and the container's NEXT member — so a
    * container-bracketed corpus can still be ambiguous, and drake's one such case
    * was CLI's `dyn drake` followed by `fix commands`. A construct that delimits
    * itself closes the grammar with no appeal to indentation. */

  // Since 2026-11-14 nothing here renders an element: the section transforms call
  // `gendrake.ElementOf` themselves, and what this emitter keeps is the REFUSAL, made once
  // over the whole definition before anything renders (`refuseDefinition`).

  // A member line's formals are the element's own `typeParameters` (declared on TypeElement
  // since 2026-11-14, empty for every kind but a method), which `gendrake.ElementOf` reads and
  // spells through `gendrake.FormalOf`. Every element refusal is data: `gendrake.ElementRefusalOf`
  // returns a kind with no keyword, invalid method formals (`draco.FormalsRefusalOf`, the check
  // the parser and the Scala generator read too, since 2026-11-15), a value outside the tree
  // language (`gendrake.ValueRefusalOf`) and a block carrying a value outside its body, each as
  // a Problem, over the walk `gendrake.RefusalOf` makes.

  /** Refuse every element the surface would render, before any section renders (2026-11-14,
    * GitHub #11): the type section's elements, a present factory's parameters and body, the
    * globals, a present rule's variables, conditions and action, a present actor's three
    * blocks. Until then the refusal was interleaved with rendering, one element at a time,
    * which is why the section transforms received element rendering as a dependency. An
    * element the surface does not render — an absent factory's, an absent role's — is not
    * judged, as before. */
  private def refuseDefinition (td: TypeDefinition) : Unit =
    // The walk and every element refusal are a definition's (2026-11-14 and 2026-11-15, GitHub
    // #11): gendrake.RefusalOf walks the rendered elements and returns each refusal as a Problem;
    // the first is raised here, and nothing is judged by hand.
    draco.gendrake.RefusalOf(td).elementProblems.headOption.foreach(problem => throw new IllegalArgumentException(problem.message))

  /** The type section is definition-backed; it spells its own types through TypeFormOf and
    * SlotOf and its own elements through ElementOf (2026-11-14), receiving the definition alone. */
  private[draco] def dracoAspectText (td: TypeDefinition) : String = {
    refuseDefinition(td)
    draco.gendrake.DracoAspectOf(td).value
  }

  /** The rule section is definition-backed too (2026-11-10, GitHub #11): the layout is
    * draketarget.RuleAspectText, the mapping gendrake.RuleAspectOf, which renders its elements
    * through ElementOf itself since 2026-11-14. Empty when the definition is no rule. */
  private[draco] def ruleAspectText (td: TypeDefinition) : String = {
    refuseDefinition(td)
    draco.gendrake.RuleAspectOf(td).value
  }

  /** The actor section is definition-backed too (2026-11-10, GitHub #11): the layout is
    * draketarget.ActorAspectText, the mapping gendrake.ActorAspectOf — the message type in
    * the package-relative spelling the type section's references take, then the three
    * blocks, each element through ElementOf; it receives the definition alone (2026-11-14). */
  private[draco] def actorAspectText (td: TypeDefinition) : String = {
    refuseDefinition(td)
    draco.gendrake.ActorAspectOf(td).value
  }

  /** The resolution record and the codec section are definition-backed too (2026-11-10,
    * GitHub #11): draketarget.UsesText / gendrake.UsesOf and draketarget.CodecAspectText /
    * gendrake.CodecAspectOf. With them no section's layout is written in this emitter; what
    * stayed here then was the order of the sections, the codec guards and the element renderer;
    * the order crossed the same day, see definitionText. */
  private[draco] def usesText (td: TypeDefinition) : String = draco.gendrake.UsesOf(td).value
  private[draco] def codecAspectText (td: TypeDefinition) : String = draco.gendrake.CodecAspectOf(td).value

  /** Emit the .drake surface for a TypeDefinition (the drake.dlt TEMPLATE:
    * plain-type sections + domain + rule + actor + codec payload). Codec discriminator
    * syntax remains unsupported and is rejected rather than dropped. */
  def emit(td: TypeDefinition, scope: NameResolution): String = emit(scope.compact(td))

  /** Older rule sessions have no scope; Dreams supplies one explicitly. */
  def emitFromSession(td: TypeDefinition, scope: NameResolution): String =
    if (scope == null) emit(td) else emit(td, scope)

  def emit (td: TypeDefinition) : String = {
    // The failure form is data (2026-11-14, GitHub #11): gendrake.RefusalOf returns the Problems
    // that refuse a definition a surface — its codec aspect's first (a discriminator, a duplicate
    // or malformed payload field), then its rendered elements' (a kind with no keyword, a value
    // outside the tree language, a block's value outside its body, 2026-11-14) — and the emitter raises the first, before anything renders.
    draco.gendrake.RefusalOf(td).problems.headOption.foreach(problem => throw new IllegalArgumentException(problem.message))
    definitionText(td)
  }

  /** The ASSEMBLY of the surface is definition-backed (2026-11-10, GitHub #11):
    * draketarget.DefinitionText owns the order of the six sections — type, `uses`, domain, rule,
    * actor, codec — and their joining (the empty ones dropped, one line break between the rest,
    * one at the end); gendrake.DefinitionOf composes the six section transforms from a
    * definition. Of the four rendering dependencies it first received, the three type spellings
    * left on 2026-11-14 (the transforms read TypeFormOf and SlotOf themselves), and element rendering
    * the same day, once the element refusals were made ahead of rendering: DefinitionOf receives
    * the definition alone. What stays hand-written in this emitter is the element
    * refusals (the codec refusals are gendrake.RefusalOf's since 2026-11-14); every renderer is a definition and no second hand-written copy remains (2026-11-13). */
  private[draco] def definitionText (td: TypeDefinition) : String = {
    refuseDefinition(td)
    draco.gendrake.DefinitionOf(td).value
  }

  // --- Parsing (.drake surface -> JSON TypeDefinition) ---
  //
  // The inverse of emit() above. The emitter is the spec: for every corpus type
  // emit(td) is the canonical input parse must invert, so the gate is the
  // surface round-trip emit(parse(text)) == text (DrakeParseTest), with the
  // JSON round-trip parse(emit(td)) == td asserted over everything the
  // surface actually carries.
  //
  // Covered: the plain-type template (header / modules / extensible / elements /
  // factory / globals / domain), the rule aspect (pattern / variables / conditions /
  // action) and the actor aspect (messageType / start / message / signal), plus
  // value-position calls `f(a, b)` with positional then named arguments, tuples, and
  // `++` runs. Codec payload lists are supported; other codec syntax is rejected loudly
  // rather than silently dropped — the same convention emit() uses for it.

  // Plain vals: unlike the App companions in the model, `Drake` is a bare object, so
  // there is no DelayedInit to defer them past first use.
  // The member keywords are the rows of the definition `draketarget.Keyword` since 2026-11-12
  // (`case` among them, which `reserved` below named on its own before).
  private val memberKeywords: Set[String] = draco.draketarget.Keyword.table.values.toSet

  /** The member keywords that can open a STATEMENT inside a dyn-with-body — the
    * bindings and effects, and a case-branch (drake.dlt CASE-BRANCH), which is
    * admitted in a dyn body and in an actor's `message`, nowhere else. */
  private val statementKeywords: Set[String] = Set ("fix", "mut", "loc", "mon", "case", "now")

  /** Every token that bounds a member — the reserved words a value slot stops at.
    * drake.dlt's whitespace-insignificance rests on this set: a value runs until
    * the next reserved keyword, never until end-of-line. */
  private val reserved: Set[String] =
    memberKeywords ++ Set (
      "type", "from", "domain", "super", "source", "target", "types", "rule", "actor", "codec",
      "modules", "extensible", "elements", "factory", "parameters", "body", "globals",
      // `uses` (2026-10-21) — the RESOLUTION RECORD: the identities the bodies name short.
      "uses",
      "pattern", "action", "variables", "conditions",
      "start", "message", "signal", "messageType",
      // `case` (drake.dlt CASE-BRANCH) — reserved from 3b on, once the last definition
      // carrying the word inside host-opaque text (TypeName.equals) had converted.
      "case",
      // No operator is reserved. `++` was, from 2026-09-10 until the operator layer landed
      // (2026-09-21): reserving it closed the operand before it at the cursor, which is now
      // `value`'s job for every operator alike — a span runs to the next KEYWORD and the
      // operators inside it are read by fixity. `=` is not here either: the dyn result
      // marker retired with a5d2f5b and the named-argument marker with the call syntax.
      // `now` (drake.dlt EVALUATION) — the strictness override, a modifier before the
      // element's own keyword, as `mut` is a keyword before a name.
      "now",
      "[", "]")

  /** One drake token: its source text and its span.
    *
    * A bracketed group GLUES onto the word before it when no space separates them
    * (`Map(K, V)`, `classOf[Main].getResource("/")`), and whitespace INSIDE a group
    * never ends the token, so a type expression, a host-opaque value and — since
    * 2026-09-16 — a whole call `f(a, b)` each read as ONE token however many lines
    * the author spreads the arguments over; a quoted literal is skipped whole, so
    * brackets and spaces inside it never affect nesting. A lone `[` (one followed
    * by whitespace) is a list-block bracket rather than a Seq type — the lexical
    * rule that keeps drake.dlt's `[ ]` blocks apart from its `[T]` value types.
    *
    * The span lets a value slot recover its RAW source text instead of re-joining
    * tokens, so internal spacing survives verbatim. Nothing here records a line or
    * a column: drake is whitespace-insignificant, and the parser reads no layout. */
  private final case class Token (text: String, start: Int, end: Int)

  private def lex (source: String) : Vector[Token] = {
    val tokens = Vector.newBuilder[Token]
    var i = 0
    while (i < source.length) {
      val ch = source (i)
      if (ch.isWhitespace) i += 1
      else {
        val start = i
        val blockBracket =
          ch == ']' || (ch == '[' && (i + 1 >= source.length || source (i + 1).isWhitespace))
        if (blockBracket) i += 1
        else {
          var depth = 0
          var done  = false
          while (!done && i < source.length) {
            source (i) match {
              case '"' =>
                i += 1
                while (i < source.length && source (i) != '"') {
                  if (source (i) == '\\') i += 1
                  i += 1
                }
                i += 1
              case '(' | '[' | '{'                   => depth += 1; i += 1
              case ')' | ']' | '}'                   => depth -= 1; i += 1
              case c if c.isWhitespace && depth <= 0 => done = true
              case _                                 => i += 1
            }
          }
        }
        tokens += Token (source.substring (start, i), start, i)
      }
    }
    tokens.result ()
  }

  private final class Cursor (val source: String, tokens: Vector[Token]) {
    private var index = 0
    def exhausted: Boolean          = index >= tokens.length
    def peek: Option[String]        = tokens.lift (index).map (_.text)
    def at (text: String): Boolean  = peek.contains (text)
    def atReserved: Boolean         = peek.exists (reserved.contains)
    def take (): Token         = { val t = tokens (index); index += 1; t }
    def takeText (): String         = take ().text
    def expect (text: String): Unit =
      if (at (text)) take ()
      else sys.error (s"Drake.parse: expected '$text' but found '${peek.getOrElse ("<end>")}'")
  }

  /** The value slot: every token up to the next reserved keyword, returned as the
    * raw source span so internal spacing survives verbatim. */
  private def span (c: Cursor) : String =
    if (c.exhausted || c.atReserved) ""
    else {
      val first = c.take ()
      var end   = first.end
      while (!c.exhausted && !c.atReserved) end = c.take ().end
      c.source.substring (first.start, end)
    }

  /** Read a LEAF value: the empty-collection
    * surface forms recover their canonical trees, everything else is carried as
    * host-opaque source text.
    *
    * A flat expression cannot be told from the tree that renders to the same
    * surface — `kvMap.iterator` is a String in the JSON while
    * `draco.rete.RhsContext -> Unit` is a `->` tree, and both are just words on the
    * drake surface. That tail is MEASURED by DrakeParseTest rather than guessed at;
    * it closes as the corpus converts to trees (drake.dlt: isString = host-opaque
    * tail, isObject = drake-native). */
  private def leafValue (rendered: String) : Json = rendered match {
    case ""    => Json.Null
    case "[]"  => Json.obj ("[]" -> Json.arr ())   // the empty sequence, neutral (2026-09-18)
    case "{}"  => Json.obj ("{}" -> Json.arr ())   // the empty set
    case other => Json.fromString (other)
  }

  /** The value slot: every token up to the next reserved keyword, read as ONE
    * expression (drake.dlt EXPRESSIONS) — its operators by fixity, a lambda to the end. */
  private def parseValue (c: Cursor) : Json = value (span (c))

  /** True iff the bracket opening `token` closes at its last character — the token is one
    * group and nothing else. Quoted text is skipped whole. */
  private def closesWhole (token: String) : Boolean = {
    var depth = 0; var i = 0; var quoted = false
    while (i < token.length) {
      val ch = token (i)
      if (quoted) { if (ch == '"' && token (i - 1) != '\\') quoted = false }
      else ch match {
        case '"' => quoted = true
        case '(' | '[' | '{' => depth += 1
        case ')' | ']' | '}' => depth -= 1; if (depth == 0 && i != token.length - 1) return false
        case _ =>
      }
      i += 1
    }
    depth == 0
  }

  /** Value text as it stands INSIDE a call's parentheses, a tuple, a collection literal,
    * or a top-level span. The parentheses bound it, so the reserved words that bound a
    * top-level slot are ordinary text here — `LazyList.from(start, step)` applies to a
    * parameter named `start`, not to the actor block. What IS read is the OPERATOR
    * LAYER (drake.dlt EXPRESSIONS, 2026-09-21): a run of operands separated by the
    * declared infix operators, reassociated by fixity, and a lambda `\p1 p2 -> body`
    * whose body runs to the end of the text. */
  private def value (text: String) : Json = expression (lex (text), text)

  /** The fixity of every declared infix operator — Haskell's Prelude table, since drake
    * takes Haskell's semantics: a precedence, and whether a run of one precedence
    * groups left, right, or not at all (a chained non-associative operator is an error
    * at parse, as in Haskell). The arrow sits BELOW every other row, so a lambda body
    * takes everything to its right — the arrow's fixity is what makes a lambda's scope
    * unambiguous (Dev, 2026-09-21). `++`, `&&` and `||` are FLAT VARIADIC in the tree,
    * one node for the whole run; the others stay binary. The table is the definition
    * `draco.draketarget.Fixity` since 2026-11-12 (its `table` and `flattened` globals);
    * the parser and the emitter both read it from there. */
  private type Fixity = draco.draketarget.Fixity
  private lazy val fixity: Map[String, Fixity] = draco.draketarget.Fixity.table
  private lazy val flattened: Set[String] = draco.draketarget.Fixity.flattened

  /** One expression over a token run. The run is split FLAT at every operator token; a
    * lambda — a token opening with `\` in operand position — takes every token after it
    * as its parameters and body, so it is always the LAST operand. The run trees only
    * when every operand is ONE token (or the lambda). An operand of several tokens is a
    * form the parser does not read — a host `if`, a `new`, a block — and treeing around
    * it would hand the generator a tree with the wrong scope, so such a run stays the
    * raw leaf it was, its spacing intact, and the loss report measures it. */
  private def expression (tokens: Vector[Token], source: String) : Json = {
    if (tokens.isEmpty) return Json.Null
    def raw = leafValue (source.substring (tokens.head.start, tokens.last.end))
    val lambdaAt = tokens.indexWhere (_.text.startsWith ("\\"))
    val lambda   =
      if (lambdaAt >= 0 && (lambdaAt == 0 || fixity.contains (tokens (lambdaAt - 1).text)))
        Some (lambdaOf (tokens.drop (lambdaAt), source))
      else None
    val head      = if (lambda.isDefined) tokens.take (lambdaAt) else tokens
    val runs      = Vector.newBuilder[Vector[Token]]
    val operators = Vector.newBuilder[String]
    var run       = Vector.newBuilder[Token]
    head.foreach { t =>
      if (fixity.contains (t.text)) { runs += run.result (); operators += t.text; run = Vector.newBuilder[Token] }
      else run += t
    }
    runs += run.result ()
    val allRuns = runs.result ()
    val ops     = operators.result ()
    val operands: Option[Vector[Json]] = lambda match {
      case Some (l) =>
        // the head ends in an operator (or is empty), so its final run is empty and the
        // lambda stands in that operand's place
        val before = allRuns.init
        if (before.exists (_.size != 1)) None else Some (before.map (r => treed (r.head.text)) :+ l)
      case None =>
        if (ops.isEmpty) return (if (allRuns.head.size == 1) treed (allRuns.head.head.text) else raw)
        if (allRuns.exists (_.size != 1)) None else Some (allRuns.map (r => treed (r.head.text)))
    }
    operands.fold (raw) (os => resolve (os, ops))
  }

  /** A lambda, `\p1 p2 -> body` (drake.dlt EXPRESSIONS, Haskell form): the `\` node,
    * parameters then body. The `\` glues to the first parameter or stands alone; a
    * parameter is one token, so a host-typed binder `(x: T)` is carried as the leaf it
    * is. The body is read as an expression in its own right. */
  private def lambdaOf (tokens: Vector[Token], source: String) : Json = {
    def text  = source.substring (tokens.head.start, tokens.last.end)
    val arrow = tokens.indexWhere (_.text == "->")
    if (arrow < 0) sys.error (s"Drake.parse: a lambda has no arrow in '$text'")
    val params = (tokens.head.text.drop (1) +: tokens.slice (1, arrow).map (_.text)).filter (_.nonEmpty)
    val body   = tokens.drop (arrow + 1)
    if (params.isEmpty || body.isEmpty) sys.error (s"Drake.parse: a lambda needs a parameter and a body in '$text'")
    Json.obj ("\\" -> Json.fromValues (params.map (Json.fromString) :+ expression (body, source)))
  }

  /** Reassociate a flat operator run by fixity — Haskell's resolution, done by
    * precedence climbing over the operands and the operators between them. A run of a
    * flattened operator becomes one node; two operators of one precedence that do not
    * associate with each other (`a == b == c`) are an error, as in Haskell. */
  private def resolve (operands: Vector[Json], operators: Vector[String]) : Json = {
    var next = 0   // the operator about to be read; operands(next) is the operand before it
    def climb (floor: Int) : Json = {
      var left = operands (next)
      var last = Option.empty[Fixity]
      while (next < operators.length && fixity (operators (next)).precedence >= floor) {
        val op = operators (next)
        val f  = fixity (op)
        if (last.exists (l => l.precedence == f.precedence && (l.associativity == "none" || f.associativity == "none" || l.associativity != f.associativity)))
          sys.error (s"Drake.parse: '$op' does not associate with the operator before it; parenthesize")
        next += 1
        val right = climb (if (f.associativity == "right") f.precedence else f.precedence + 1)
        left = infixNode (op, left, right)
        last = Some (f)
      }
      left
    }
    climb (0)
  }

  private def infixNode (op: String, left: Json, right: Json) : Json = {
    val rightRun = if (flattened (op)) Expression.node (right).filter (_._1 == op).map (_._2) else None
    Json.obj (op -> Json.fromValues (left +: rightRun.getOrElse (Vector (right))))
  }

  /** Tree a single value token (drake.dlt APPLICATION SURFACE). A token ending in a
    * `( )` group APPLIES what precedes the group to what it holds: `f(a, b)` is the
    * head `f` applied to `a` and `b`, positional arguments first and then `name:value`
    * ones, each name at most once. The whole call is one token because brackets glue
    * to the word before them and whitespace inside them never ends a token, so a call
    * bounds itself — nothing after it can be claimed by it, and nothing inside it
    * needs a bracket. A group with NOTHING before it is a tuple when it holds a depth-0
    * comma and a leaf otherwise (`(x)` is a parenthesized opaque expression, not a
    * one-tuple). A token with no closing group is a path (a.f(x).g selects on a call)
    * or a leaf. */
  private def treed (token: String) : Json = {
    // A COLLECTION LITERAL (2026-09-20): a token that is one `[ ]` or `{ }` group with nothing
    // before it — `[name]`, `[x, y]`, `{a, b}` — is the sequence / set literal, the `[]` / `{}`
    // value node with its members read as values (the empty ones already parse to it).
    if (token.length >= 2 && "[{".contains (token.head) && closesWhole (token)) {
      val key    = if (token.head == '[') "[]" else "{}"
      val inside = token.substring (1, token.length - 1).trim
      val items  = if (inside.isEmpty) Seq.empty[Json] else splitDepthZero (inside, ',').map (m => value (m.trim))
      return Json.obj (key -> Json.fromValues (items))
    }
    val open = groupStart (token)
    if (open > 0) {
      val head   = token.substring (0, open)
      val inside = token.substring (open + 1, token.length - 1).trim
      val args   = if (inside.isEmpty) Seq.empty[Json] else splitDepthZero (inside, ',').map (a => argument (a.trim))
      val names  = args.flatMap (Expression.namedArgument).map (_._1)
      names.diff (names.distinct).headOption.foreach (n =>
        sys.error (s"Drake.parse: argument '$n' is named more than once in $token"))
      val firstNamed = args.indexWhere (a => Expression.namedArgument (a).isDefined)
      if (firstNamed >= 0 && args.drop (firstNamed).exists (a => Expression.namedArgument (a).isEmpty))
        sys.error (s"Drake.parse: a positional argument follows a named one in $token")
      val function = if (groupStart (head) > 0) treed (head) else path (head).getOrElse (Json.fromString (head))
      Json.obj ("()" -> Json.fromValues (function +: args))
    } else if (open == 0) {
      val inside  = token.substring (1, token.length - 1)
      val members = splitDepthZero (inside, ',')
      if (members.size >= 2) Json.obj ("(,)" -> Json.fromValues (members.map (m => value (m.trim))))
      else {
        // A PARENTHESIZED SUB-EXPRESSION (2026-09-21): the group holds one expression. When
        // the parser reads it as a tree the parentheses DISSOLVE — a tree is already
        // associated, so the pair is not information; each renderer writes back the minimal
        // pair its own target needs (`parenthesized`). A group the parser reads as a leaf
        // keeps its parentheses, because there they may be the host's.
        val inner = value (inside.trim)
        if (inner.isObject) inner else leafValue (token)
      }
    } else path (token).getOrElse (leafValue (token))
  }

  /** One argument of a call: `name:value` names it — `{"=": [name, value]}`, the tree's
    * named-argument node, whose surface marker is now the colon — and anything else is
    * positional. The name is an identifier immediately before the colon (whitespace
    * around the colon is insignificant, as everywhere); a host-opaque ascription in
    * argument position (`x: Int`) would read the same way, and the corpus has none. */
  private def argument (text: String) : Json = text match {
    case namedArgument (name, rest) => Json.obj ("=" -> Json.arr (Json.fromString (name), value (rest.trim)))
    case _                          => value (text)
  }

  private val namedArgument = """(?s)^([A-Za-z_][A-Za-z0-9_]*)\s*:\s*(.+)$""".r

  /** A `.`-path whose elements may themselves be calls: `a.f(x).g` selects `g` on the
    * call `f(x)` on `a`. Split at depth-0 dots, the LAST element that is a call closes
    * the receiver, which is treed on its own, and the elements after it are plain
    * selections. None when no element is a call — a plain path is a leaf and stays
    * the one string it was written as (`0.0` included). This is what a chain is now:
    * the nested `()` / `.` spine that the retired `.member parameters …` lines used to
    * spell one call per line. */
  private def path (text: String) : Option[Json] = {
    val elements = splitDepthZero (text, '.')
    val last     = elements.lastIndexWhere (e => groupStart (e) > 0)
    if (last < 0) None
    else Some (Json.obj ("." -> Json.fromValues (
      treed (elements.take (last + 1).mkString (".")) +: elements.drop (last + 1).map (Json.fromString))))
  }

  /** The index of the `(` that the token's final `)` closes; -1 when the token does
    * not end in a group. Scanned from the end, so `f(a)(b)` applies the call `f(a)`,
    * and 0 when the group is the whole token. String literals are skipped whole. */
  private def groupStart (token: String) : Int =
    if (!token.endsWith (")")) -1
    else {
      var depth = 0
      var i     = token.length - 1
      var found = -1
      while (found < 0 && i >= 0) {
        token (i) match {
          case '"' =>
            i -= 1
            while (i >= 0 && !(token (i) == '"' && (i == 0 || token (i - 1) != '\\'))) i -= 1
          case ')' | ']' | '}' => depth += 1
          case '(' | '[' | '{' => depth -= 1; if (depth == 0 && token (i) == '(') found = i
          case _               =>
        }
        i -= 1
      }
      found
    }

  /** Split `text` at every depth-0 occurrence of `separator`, where depth counts the
    * three bracket pairs and a string literal is skipped whole — the argument commas
    * of a call, the dots of a path. Pieces are returned raw (untrimmed). */
  private def splitDepthZero (text: String, separator: Char) : Seq[String] = {
    val pieces  = Seq.newBuilder[String]
    val current = new StringBuilder
    var depth   = 0
    var i       = 0
    while (i < text.length) {
      text (i) match {
        case '"' =>
          val start = i
          i += 1
          while (i < text.length && text (i) != '"') { if (text (i) == '\\') i += 1; i += 1 }
          current.append (text.substring (start, math.min (i + 1, text.length)))
        case c @ ('(' | '[' | '{') => depth += 1; current.append (c)
        case c @ (')' | ']' | '}') => depth -= 1; current.append (c)
        case c if c == separator && depth == 0 => pieces += current.result (); current.clear ()
        case c => current.append (c)
      }
      i += 1
    }
    (pieces += current.result ()).result ()
  }

  /** Split an applied surface name into its head and its ( ) arguments:
    * "Dictionary(K, V)" -> ("Dictionary", Seq("K", "V")); a bare name has none. */
  private def splitApplied (token: String) : (String, Seq[String]) = {
    val idx = token.indexOf ('(')
    if (idx < 0 || !token.endsWith (")")) (token, Seq.empty)
    else (token.substring (0, idx), splitTypeArguments (token.substring (idx + 1, token.length - 1)))
  }

  /** A method read from a surface is refused when its formals are malformed: the first reason
    * of `draco.FormalsRefusalOf`, the one definition of the check (2026-11-15, GitHub #11). */
  private def checkedDynamic(d: Dynamic): Dynamic = {
    FormalsRefusalOf(d).reasons.headOption.foreach(reason => throw new IllegalArgumentException(reason)); d
  }

  private def parseMethodFormal(text: String): TypeParameter = {
    val upper = splitTopArrow(text, " <: ")
    require(upper.size <= 2, s"Drake.parse: repeated upper bound in '$text'")
    val lower = splitTopArrow(upper.head, " >: ")
    require(lower.size <= 2, s"Drake.parse: repeated lower bound in '$text'")
    val name = lower.head.trim
    require(name.matches("[A-Za-z_][A-Za-z0-9_]*"), s"Drake.parse: invalid formal '$text'")
    def bound(parts: Seq[String]): Json =
      if (parts.size == 1) Json.Null else {
        require(parts(1).trim.nonEmpty, s"Drake.parse: empty bound in '$text'")
        val tree = typeForm(parts(1))
        require(!TypeForm.text(tree).contains("<:") && !TypeForm.text(tree).contains(">:"),
          s"Drake.parse: malformed bound in '$text'")
        tree
      }
    TypeParameter(name, bound(upper), bound(lower))
  }


  /** Consume a value-type slot: one token, read as a type-form tree. */
  private def takeValueType (c: Cursor) : Json = typeForm (c.takeText ())

  /** A drake type expression as a TYPE-FORM TREE (drake.dlt VALUE-TYPES; TypeForm for
    * the encoding). Read outside-in: a top-level arrow is Morphic and groups to the
    * RIGHT (`A -> B -> C` is A -> (B -> C), Haskell's); a top-level bound is its leaf;
    * `[T]` / `{T}` / `{K, V}` are the bracket nodes `[]` / `{}` (neutral, no host head); a parenthesized
    * list is Objective, a parenthesized single member the arrow slot's wrapper;
    * `F(A, B)` applies; `()` alone is the empty Objective, the unit type (2026-10-21);
    * a bare name is Atomic and stays the string it is. No
    * form is carried as host text: the mutable collections are `[T]+` / `{T}+` /
    * `{K, V}+` since 2026-09-20, when `mut {T}` retired. */
  private def typeForm (expr: String) : Json = {
    val s = expr.trim
    val arrow = splitTopArrow (s, drakeArrow)
    if (arrow.size > 1) Json.obj ("->" -> Json.arr (typeForm (arrow.head), typeForm (arrow.tail.mkString (drakeArrow))))
    else boundForm (s).getOrElse {
      // A trailing `+` is the MUTABLE collection (2026-09-20): `[T]+`, `{T}+`, `{K, V}+`, the
      // `+` riding the node key. `mut {T}` (host text) retired with it.
      if (s.startsWith ("[") && s.endsWith ("]+")) Json.obj ("[]+" -> Json.arr (typeForm (s.substring (1, s.length - 2))))
      else if (s.startsWith ("{") && s.endsWith ("}+")) Json.obj ("{}+" -> Json.fromValues (splitTypeArguments (s.substring (1, s.length - 2)).map (typeForm)))
      // The collection sugar is carried NEUTRALLY (2026-09-18): the bracket is the node
      // key — `[T]` is {"[]": [T]}, `{T}` / `{K, V}` are {"{}": [...]} at two arities —
      // and no target's name (Seq, Set, Map) enters the carrier; each target spells it.
      else if (s.startsWith ("[") && s.endsWith ("]")) Json.obj ("[]" -> Json.arr (typeForm (s.substring (1, s.length - 1))))
      else if (s.startsWith ("{") && s.endsWith ("}")) {
        val members = splitTypeArguments (s.substring (1, s.length - 1))
        Json.obj ("{}" -> Json.fromValues (members.map (typeForm)))
      }
      // The UNIT TYPE is the empty Objective `()` (Dev, 2026-10-21): the empty product, Haskell's
      // unit, drake's own spelling in every consumer arrow `(M -> ())`; no host leaf names it.
      else if (s == "()") Json.obj ("(,)" -> Json.arr ())
      else if (s.startsWith ("(") && s.endsWith (")")) {
        val members = splitTypeArguments (s.substring (1, s.length - 1))
        if (members.size == 1) typeForm (members.head)
        else Json.obj ("(,)" -> Json.fromValues (members.map (typeForm)))
      }
      else {
        val idx = s.indexOf ('(')
        if (idx <= 0 || !s.endsWith (")")) Json.fromString (s)
        else application (s.substring (0, idx), splitTypeArguments (s.substring (idx + 1, s.length - 1)))
      }
    }
  }

  private def application (head: String, arguments: Seq[String]) : Json =
    Json.obj ("()" -> Json.fromValues (Json.fromString (head) +: arguments.map (typeForm)))

  /** `p <: b` / `p >: b` at the top level: a bound leaf, parameter first. */
  private def boundForm (s: String) : Option[Json] =
    Seq (" <: ", " >: ").view.map (op => (op, splitTopArrow (s, op))).collectFirst {
      case (op, Seq (p, b)) => Json.obj (op.trim -> Json.arr (typeForm (p), typeForm (b)))
    }

  /** A type reference as the emitter's transforms spell it: name plus ( ) type parameters. The
    * surface carries no package here — a bare reference means the referring type's
    * own package, and `resolved` supplies it once the domain line has been read. */
  private def parseRef (token: String) : TypeName = {
    val (name, typeParameters) = splitApplied (token)
    TypeName (name, _typeParameters = typeParameters.map (typeForm))
  }

  /** True of a token that opens a TYPE EXPRESSION rather than a name — the two
    * bracket operators foreignReference spells. `[` is only ever a Seq here: a lone
    * `[` (one followed by whitespace) lexes as a block bracket and is reserved, so
    * it bounds the clause instead of reaching this. A foreign type with no operator
    * still spells its bare name and takes the name path, which is the one reference
    * this notation cannot tell from a same-package one; the corpus has none. */
  private def opensTypeExpression (token: String) : Boolean =
    token.length > 1 && (token.head == '{' || token.head == '[')

  /** Invert foreignReference: an operator-carried reference names a type OUTSIDE
    * every draco domain, so it comes back with no package — which is what it went
    * out as, and why nothing has to be resolved against the referring type. The
    * arguments are ordinary type expressions and convert as such. */
  private def foreignRef (token: String) : TypeName = {
    val s         = token.trim
    val arguments = splitTypeArguments (s.substring (1, s.length - 1)).map (typeForm)
    if (s.startsWith ("[")) TypeName ("Seq", _typeParameters = arguments)
    else TypeName (if (arguments.size == 1) "Set" else "Map", _typeParameters = arguments)
  }

  /** A package-qualified reference (`domain draco Draco`, `super …`, `extensible …`):
    * space-separated package words, then the reference itself.
    *
    * The reserved set cannot bound this scan — a package word may BE a keyword, and
    * `extensible org apache pekko actor typed ExtensibleBehavior(T)` is the live
    * case (`actor`). Case bounds it instead: package words are lower-case, the
    * reference is upper-case, so the first upper-case word ends the path.
    *
    * A reference that opens a TYPE EXPRESSION has no package words to scan — the
    * operator carries the name, and the referent is foreign. */
  private def takeQualifiedRef (c: Cursor) : TypeName =
    if (c.peek.exists (opensTypeExpression)) foreignRef (c.takeText ())
    else {
      val words = Seq.newBuilder[String]
      while (!c.exhausted && c.peek.exists (_.headOption.exists (_.isLower))) words += c.takeText ()
      val namePackage = words.result ()
      if (c.exhausted) sys.error (s"Drake.parse: qualified reference '${namePackage.mkString (" ")}' has no type name")
      val ref = parseRef (c.takeText ())
      TypeName (ref.name, namePackage, ref.typeParameters)
    }

  /** A bracketed list of REFERENCES — `modules [ … ]`. Each member may carry package
    * words, so it is read with takeQualifiedRef rather than as one token; a bare member
    * comes back with no package and is resolved against the referring type. */
  private def parseRefList (c: Cursor) : Seq[TypeName] = {
    c.expect ("[")
    val refs = Seq.newBuilder[TypeName]
    while (!c.exhausted && !c.at ("]")) refs += takeQualifiedRef (c)
    c.expect ("]")
    refs.result ()
  }

  /** A bracketed name list — `types [ … ]`. Its members are bare names WITHIN the
    * domain being declared, never references elsewhere, so they stay one token each. */
  private def parseNameList (c: Cursor) : Seq[String] = {
    c.expect ("[")
    val names = Seq.newBuilder[String]
    while (!c.exhausted && !c.at ("]")) names += c.takeText ()
    c.expect ("]")
    names.result ()
  }

  /** A dyn-with-body's statement list, inside the dyn's own brackets: statement
    * keywords until the closing `]`, which is not a member keyword, so the list
    * bounds itself — no layout is consulted. */
  private def statements (c: Cursor) : Seq[BodyElement] = {
    val collected = Seq.newBuilder[BodyElement]
    while (c.peek.exists (statementKeywords.contains))
      collected += parseMember (c).asInstanceOf[BodyElement]
    collected.result ()
  }

  /** The members of a bare list-block: it runs while the cursor sits on a keyword
    * this block ADMITS. The admitted set is what bounds it — `parameters` takes only
    * `par`, so a `loc` after it is the enclosing dyn's first statement, not a
    * parameter. A member that opens a sub-block brackets itself, so no bare block
    * ever has to guess where a nested one ended. */
  private def parseBlock (c: Cursor, admits: Set[String]) : Seq[TypeElement] = {
    val members = Seq.newBuilder[TypeElement]
    while (c.peek.exists (admits.contains)) members += parseMember (c)
    members.result ()
  }

  /** A named block-section (`parameters`, `body`, …) when the cursor sits on its
    * head keyword; empty otherwise. */
  private def parseSection (c: Cursor, keyword: String, admits: Set[String]) : Seq[TypeElement] =
    if (!c.at (keyword)) Seq.empty else { c.take (); parseBlock (c, admits) }

  /** The member keywords a declaration block admits (elements / factory body /
    * globals): every BodyElement form, `dyn` included. */
  private val declarationKeywords: Set[String] = Set ("fix", "mut", "dyn", "loc", "now")

  /** What an ACTION body admits (a rule's `action`, an actor's start / message /
    * signal): the declaration forms plus `mon`, since an action is mostly effects. */
  private val actionKeywords: Set[String] = declarationKeywords + "mon"

  /** One member of a list-block. `dyn` may open its own sub-block (parameters and
    * a body); every other keyword is a single leaf. */
  private def parseMember (c: Cursor) : TypeElement = {
    c.takeText () match {
      // `now <member>`: the member as written, marked strict (drake.dlt EVALUATION).
      case "now" => strict (parseMember (c))
      // A factory parameter is by-name (drake.dlt EVALUATION, step 3), so an argument that
      // consumes the cursor must be bound BEFORE the call: passed inline it would run at first
      // read, out of token order. The caller sequences its effects — Haskell's stance too.
      case "mon" => val value = parseValue (c); Monadic (value)
      case "con" => val value = parseValue (c); Condition (value)
      case "var" =>
        val name      = c.takeText ()
        val valueType = takeValueType (c)
        Variable (name, valueType)
      case "dyn" =>
        val (name, formalTexts) = splitApplied(c.takeText())
        val formals = formalTexts.map(parseMethodFormal)
        val valueType = takeValueType (c)
        // A dyn-with-body opens with `[`; a leaf dyn carries its result inline.
        if (!c.at ("[")) { val value = parseValue (c); checkedDynamic(Dynamic (name, valueType, Seq.empty, Seq.empty, value, _typeParameters = formals)) }
        else {
          c.take ()
          val parameters = parseSection (c, "parameters", Set ("par", "now")).map (_.asInstanceOf[Parameter])
          // The `body` section, as in a factory. Its statement named `value` is the
          // result (drake.dlt DYN-WITH-BODY); a block dyn has no value of its own.
          val body       = if (!c.at ("body")) Seq.empty else { c.take (); statements (c) }
          c.expect ("]")
          checkedDynamic(Dynamic (name, valueType, parameters, body, Json.Null, _typeParameters = formals))
        }
      case "case" =>
        // A case-branch (drake.dlt CASE-BRANCH): up to two tokens before its `[` — a
        // lower-case binder, an upper-case branch type, either, both, or neither — told
        // apart by case alone, the rule that already bounds a reference. Then its own
        // statements and `]`; its result, when it has one, is the statement named
        // `value`, exactly as in a dyn-with-body.
        var name      = ""
        var valueType = Json.Null
        while (!c.exhausted && !c.atReserved) {
          val t = c.takeText ()
          // The branch type is a VALUE-TYPE slot, so a reference outside the authoring
          // package is dotted (`draco.dreams.user.Latent`, 2026-10-13): a token whose
          // LAST segment is upper-case is the type; a bare lower-case token the binder.
          val isType = t.split ('.').lastOption.exists (_.headOption.exists (_.isUpper))
          if (isType) valueType = typeForm (t) else name = t
        }
        c.expect ("[")
        val body = statements (c)
        c.expect ("]")
        Case (name, valueType, body, Json.Null)
      case keyword @ ("fix" | "mut" | "loc" | "par") =>
        val name      = c.takeText ()
        val valueType = takeValueType (c)
        val value     = parseValue (c)
        keyword match {
          case "fix" => Fixed (name, valueType, value)
          case "mut" => Mutable (name, valueType, value)
          case "loc" => Local (name, valueType, value)
          case _     => Parameter (name, valueType, value)
        }
      case other => sys.error (s"Drake.parse: unknown member keyword '$other'")
    }
  }

  /** The member rebuilt with `now` set. Only the binding kinds carry the flag: a value
    * a body evaluates (fix, mut, loc), a parameter, a method. */
  private def strict (element: TypeElement) : TypeElement = element match {
    case e: Fixed     => Fixed (e.name, e.valueType, e.value, _now = true)
    case e: Mutable   => Mutable (e.name, e.valueType, e.value, _now = true)
    case e: Local     => Local (e.name, e.valueType, e.value, _now = true)
    case e: Parameter => Parameter (e.name, e.valueType, e.value, _now = true)
    case e: Dynamic   => Dynamic (e.name, e.valueType, e.parameters, e.body, e.value, _now = true, _typeParameters = e.typeParameters)
    case e            => sys.error (s"Drake.parse: `now` applies to a binding, a parameter or a method, not to '${e.getClass.getSimpleName}'")
  }

  /** The factory's valueType is the enclosing type — the drake surface leaves it
    * implicit (drake.dlt CONVENTIONS: `factory` takes no name). */
  private def factoryValueType (name: String, formals: Seq[TypeParameter]) : Json =
    if (formals.isEmpty) Json.fromString (name)
    else Json.obj ("()" -> Json.fromValues (Json.fromString (name) +: formals.map (f => Json.fromString (f.name))))

  /** Parse a .drake source into its TypeDefinition — the inverse of emit().
    * The plain-type template plus rule, actor and codec payload declarations.
    * Other codec syntax remains unsupported and is rejected rather than dropped. */
  def parse(source: String, scope: NameResolution): TypeDefinition =
    scope.resolve(parseDefinition(source, contextual = true))

  def parse(source: String): TypeDefinition = parseDefinition(source, contextual = false)

  /** Apply drake SECTIONS to a held definition (Dev, 2026-12-19): each section is one keyword-headed
    * fragment of a surface, the header `type X from Parent` included, read by the section reader
    * `parse` uses and assigned to the held definition's slot, replacing what was there; a slot no
    * section names is kept, and `elements []` clears one. The one parser entry point that starts
    * from a definition instead of from nothing; `draco.dreams.user.Request.updating` applies it. */
  def update(held: TypeDefinition, sections: Seq[String]): TypeDefinition =
    sections.foldLeft(held)((td, section) => parseDefinition(section, contextual = false, Some(td)))

  /** The parser's refusal of SECTIONS against a held definition, as data (2026-12-19): the message `update`
    * would raise for each section that does not apply, in order, empty when every section applies. The
    * parser's own failure form, kept where catching its own failure is the engine's business, so that
    * `draco.dreams.editor.LatentMalformed` can be a rule and not an exception handler; the host's
    * "requirement failed: " prefix is dropped, as the refusals of 2026-11-14 dropped it. A section that applies
    * becomes the held definition for the next, as in `update`; one that does not is skipped. */
  def refusals(held: TypeDefinition, sections: Seq[String]): Seq[String] = {
    val (_, reasons) = sections.foldLeft((held, Seq.empty[String])) { case ((td, found), section) =>
      try (parseDefinition(section, contextual = false, Some(td)), found)
      catch { case e: RuntimeException => (td, found :+ Option(e.getMessage).getOrElse(e.toString).stripPrefix("requirement failed: ")) }
    }
    reasons
  }

  private def parseDefinition(source: String, contextual: Boolean, held: Option[TypeDefinition] = None): TypeDefinition = {
    val c = new Cursor (source, lex (source))
    require(!c.exhausted, held.fold("Drake.parse: an empty source")(h => s"Drake.update: an empty section for ${h.typeName.name}"))
    // A definition whose first word is `domain` is the NAMELESS domain's anchor (draco's
    // default package, 2026-09-20): no header, no name, the empty path its whole identity.
    val nameless = held.isEmpty && c.at ("domain")
    // A SECTION applied to a held definition (2026-12-19) carries the header only when it IS the
    // header fragment; otherwise the name and formals are the held definition's.
    val hasHeader = held.isEmpty || c.at ("type")
    if (!nameless && hasHeader) c.expect ("type")
    // The header's parameters are the definition's FORMALS (Dev, 2026-10-21): TypeParameter records —
    // a name with optional bounds as type-form trees, as a method's formals are — held by the
    // DracoAspect; the definition's own name carries none, a TypeName's parameters being ACTUALS.
    val (name, typeParameterTexts) =
      if (nameless) ("", Seq.empty[String])
      else if (hasHeader) splitApplied (c.takeText ())
      else (held.get.typeName.name, Seq.empty[String])
    held.foreach (h => require(name == h.typeName.name, s"Drake.update: a section names $name, the held definition is ${h.typeName.name}"))
    val typeParameters = if (hasHeader) typeParameterTexts.map (parseMethodFormal) else held.get.dracoAspect.typeParameters
    require(typeParameters.map(_.name).distinct.size == typeParameters.size, s"Drake.parse: duplicate formal in $name")
    // A parent is a NAME (a draco type, resolved against the domain once it is read) or a
    // TYPE FORM (a foreign parent, outside every draco domain — Dictionary's `{K, V}`), and the
    // carrier holds each as what it is (2026-09-20); order is kept.
    val derivation = Seq.newBuilder[Either[TypeName, Json]]
    if (hasHeader && c.at ("from")) {
      c.take ()
      // Each reference may carry package words. The case rule bounds the SEQUENCE as
      // well as each member: lower-case words are package, the first upper-case token
      // ends the reference, and the next lower-case word starts the following one —
      // so `from draco Dictionary(K, V) draco DracoType` needs no separator.
      while (!c.exhausted && !c.atReserved)
        derivation += (if (c.peek.exists (opensTypeExpression)) Right (typeForm (c.takeText ())) else Left (takeQualifiedRef (c)))
    }

    // Every slot starts as the held definition's when a section is applied, empty otherwise.
    var modules          = held.map (_.dracoAspect.modules).getOrElse (Seq.empty[TypeName])
    var extensible       = held.map (_.dracoAspect.extensible).getOrElse (TypeName.Null)
    var elements         = held.map (_.dracoAspect.elements).getOrElse (Seq.empty[TypeElement])
    var factory          = held.map (_.dracoAspect.factory).getOrElse (Factory.Null)
    var globalElements   = held.map (_.dracoAspect.globalElements).getOrElse (Seq.empty[BodyElement])
    var superDomain      = held.map (_.dracoAspect.superDomain).getOrElse (TypeName.Null)
    var domainName       = held.map (_.domainAspect.typeName).getOrElse (TypeName.Null)
    var elementTypeNames = held.map (_.domainAspect.elementTypeNames).getOrElse (Seq.empty[String])
    var domainSource     = held.map (_.domainAspect.source).getOrElse (TypeName.Null)
    var domainTarget     = held.map (_.domainAspect.target).getOrElse (TypeName.Null)
    // The role aspects. `rule` / `actor` are read as FLAGS rather than as recursive
    // sections: each of their sub-sections carries a reserved head of its own
    // (pattern / variables / conditions / action; messageType / start / message /
    // signal), so the flat loop below bounds them exactly as it bounds domain / super
    // / types. What the head keyword contributes is presence — a rule with a wholly
    // default pattern and action is still a rule.
    var isRule           = held.exists (_.ruleAspect.fold (false, _ => true))
    var isActor          = held.exists (_.actorAspect.fold (false, _ => true))
    var variables        = held.map (_.ruleAspect.fold (Seq.empty[Variable], _.pattern.variables)).getOrElse (Seq.empty[Variable])
    var conditions       = held.map (_.ruleAspect.fold (Seq.empty[Condition], _.pattern.conditions)).getOrElse (Seq.empty[Condition])
    var action           = held.map (_.ruleAspect.fold (Action.Null, _.action)).getOrElse (Action.Null)
    var messageType      = held.map (_.actorAspect.fold (TypeName.Null, _.messageType)).getOrElse (TypeName.Null)
    var start            = held.map (_.actorAspect.fold (Action.Null, _.start)).getOrElse (Action.Null)
    var message          = held.map (_.actorAspect.fold (Action.Null, _.message)).getOrElse (Action.Null)
    var signal           = held.map (_.actorAspect.fold (Action.Null, _.signal)).getOrElse (Action.Null)
    var payload          = held.map (_.codecAspect.payload).getOrElse (Seq.empty[String])
    var hasCodec         = false
    var uses             = held.map (_.uses).getOrElse (Seq.empty[TypeName])

    def actionBody (admits: Set[String] = actionKeywords) : Action = {
      val body = parseBlock (c, admits).map (_.asInstanceOf[BodyElement])   // sequenced: by-name parameter
      Action (Seq.empty, body)
    }

    while (!c.exhausted) {
      c.takeText () match {
        case "modules"     => modules = parseRefList (c)
        case "uses"        =>
          uses = parseRefList (c)
          require(uses.forall(_.namePackage.nonEmpty), s"Drake.parse: a uses entry is written in full in $name")
        case "extensible"  => extensible = takeQualifiedRef (c)
        case "elements"    => elements = parseBlock (c, declarationKeywords)
        case "globals"     => globalElements = parseBlock (c, declarationKeywords).map (_.asInstanceOf[BodyElement])
        case "factory"     =>
          // A named value-type follows `factory` only when it is not the enclosing type.
          val valueType =
            if (c.exhausted || c.atReserved) factoryValueType (name, typeParameters)
            else takeValueType (c)
          // Sequenced before the call: parameters precede the body on the surface, and a
          // by-name argument would read them in whichever order the instance is read.
          val parameters = parseSection (c, "parameters", Set ("par", "now")).map (_.asInstanceOf[Parameter])
          val body       = parseSection (c, "body", declarationKeywords).map (_.asInstanceOf[BodyElement])
          factory = Factory (valueType, parameters, body)
        case "domain"      => domainName = if (c.exhausted || c.atReserved) TypeName.Null else takeQualifiedRef (c)
        case "super"       => superDomain = takeQualifiedRef (c)
        case "source"      => domainSource = takeQualifiedRef (c)
        case "target"      => domainTarget = takeQualifiedRef (c)
        case "types"       => elementTypeNames = parseNameList (c)

        case "rule"        => isRule = true
        case "pattern"     => ()   // its variables / conditions head themselves
        case "variables"   => variables = parseBlock (c, Set ("var")).map (_.asInstanceOf[Variable])
        case "conditions"  => conditions = parseBlock (c, Set ("con")).map (_.asInstanceOf[Condition])
        case "action"      => action = actionBody ()

        case "actor"       => isActor = true
        case "messageType" => messageType = takeQualifiedRef (c)
        case "start"       => start = actionBody ()
        // Of the three actor blocks only `message` admits a case-branch (drake.dlt
        // CASE-BRANCH): dispatch is on what arrived, and start / signal receive nothing.
        case "message"     => message = actionBody (actionKeywords + "case")
        case "signal"      => signal = actionBody ()

        case "codec"       =>
          require(!hasCodec, s"Drake.parse: duplicate codec section in $name")
          hasCodec = true
          c.expect("payload")
          val names = if (c.at("[")) parseNameList(c).mkString(" ") else {
            val token = c.takeText()
            require(token.startsWith("[") && token.endsWith("]") && closesWhole(token),
              s"Drake.parse: expected payload name list in $name")
            token.substring(1, token.length - 1)
          }
          require(!names.trim.startsWith(",") && !names.trim.endsWith(",") && !names.matches("(?s).*[,][\\s]*[,].*"),
            s"Drake.parse: empty payload field in $name")
          payload = names.split("[,\\s]+").filter(_.nonEmpty).toSeq
          require(payload.forall(_.matches("[A-Za-z_][A-Za-z0-9_]*")), s"Drake.parse: invalid payload field in $name")
          require(payload.distinct.size == payload.size, s"Drake.parse: duplicate payload field in $name")
        case other         => sys.error (s"Drake.parse: unexpected section '$other' in $name")
      }
    }

    // drake.dlt: the domain line's package also sets the type's own namePackage —
    // which is also what a BARE `from` / `modules` reference resolves against. The
    // resolution happens here rather than at the reference, because `from` precedes
    // `domain` on the surface and the owning package is not known until the whole
    // source has been read.
    def resolved (tn: TypeName) : TypeName =
      if (contextual || tn.name.isEmpty || tn.namePackage.nonEmpty) tn
      else TypeName (tn.name, domainName.namePackage, tn.typeParameters)

    // The header fragment replaces the derivation whole; without one the held derivation stands.
    val derivationTrees: Seq[Json] =
      if (hasHeader) derivation.result ().map { case Left (tn) => TypeName.encoder (resolved (tn)); case Right (form) => form }
      else held.get.dracoAspect.derivation.map (_.json)

    TypeDefinition (
      _typeName = TypeName (name, domainName.namePackage),
      _uses = uses,
      _dracoAspect = DracoAspect (
        _typeParameters = typeParameters,
        _superDomain    = superDomain,
        _modules        = modules.map (resolved),
        _extensible     = extensible,
        _derivation     = derivationTrees,
        _elements       = elements,
        _factory        = factory,
        _globalElements = globalElements),
      _domainAspect = DomainAspect (domainName, elementTypeNames, resolved (domainSource), resolved (domainTarget)),
      _ruleAspect   = if (!isRule) draco.drake.Absent() else draco.drake.Present(RuleAspect (Pattern (variables, conditions), action)),
      _actorAspect  = if (!isActor) draco.drake.Absent() else draco.drake.Present(ActorAspect (message, resolved (messageType), signal, start)),
      _codecAspect  = CodecAspect(_payload = payload))
  }
}
