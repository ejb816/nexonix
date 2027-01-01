# The drake REPL — domain anchor

`draco.drakerepl.DrakeREPL` is an empty, self-declaring domain staged under `src/mods`, authored on
2026-12-31. It derives the existing `draco.REPL(L)` applied to the drake language:

```text
type DrakeREPL from draco REPL(draco.drake.Drake)
domain draco drakerepl DrakeREPL
```

It has no members, no rules and no actor yet. Draco does not list it and it is not one of the
canonical domains (`DomainBuilder.canonical`); compose it explicitly, as `Service` is composed.

## What it is for (Dev, 2026-12-29 to 2026-12-31)

Dev's words, in order:

- "I am expecting that the interface between the User actor and the acting user to be UserCLI. The
  acting user writes drake syntax and the UserCLI incrementally parses it with its rules. The UserCLI
  responds to the acting user text input with canonically formatted drake which can be switched with
  its canonically formatted json with a UserCLI command. Once the acting user is satisfied with the
  input text, the UserCLI command to submit the text to the User actor which will convert the text to
  a Latent request to send to the Editor actor."
- "I think I'm wrong about UserCLI as a domain. I think what I'm trying to specify is a drake
  read-eval-print-loop that operates as domain with rules."

Settled, each on Dev's word:

| Phase | What happens |
|---|---|
| Read | one line of drake text is parsed against the draft so far |
| Eval | the REPL's own rules fire over the draft; no held ontology is touched |
| Print | the draft comes back as canonical drake, or as canonical JSON on a command |
| Loop | the next line |

- **Submit is outside the loop.** It is a command that hands the text to the User actor, which makes
  the `Latent`; only then do the Editor's rules judge it against what is held.
- **The REPL is a draco domain, not a dreams one.** It is about the language. `UserCLI` stays a type in
  `draco.dreams.user`, the interface between the acting user and the User actor, and uses the REPL.
- **The identity** is the one above, in the direction `GenDrake` derives
  `Generator(draco.draketarget.DrakeTarget)`.

## Not settled

- Its facts and rules: the draft, a line, what fires.
- Where the drake READERS live. The parser is hand-written today (`src/mods/scala/draco/Drake.scala`,
  about 850 lines in five layers: tokens, values, type forms, members, the definition and its
  sections); Dev resumed GitHub #11 on 2026-12-30 so that it becomes definitions.
- Whether the domain moves to `src/main` and joins the canonical domains once it has taken shape.

Two weak spots of the hand-written parser that an interactive loop will meet, observed on 2026-12-29
and not fixed: an unfinished member line swallows the section after it (`fix degrees` followed by
`domain acme weather Weather` reads the domain line as the member's type and value, with no refusal),
and one refusal is a raw index error (`elements fix` gives "2 is out of bounds (min 0, max 1)").
