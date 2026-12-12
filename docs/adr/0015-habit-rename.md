# The habit name can be renamed

Status: accepted 2026-12-12. Amends the immutability of the habit name in ADR
0006 and the "permanent in v2" line in `GLOSSARY.md`. Ships in 0.2.0.

## Context

ADR 0006 made the setup immutable in mode, tank count, tank ids, start date and
habit name, and Setup said so: "The habit name stays with this vessel." A typo in
a habit name was therefore permanent, and the only repair was to start a new
vessel and lose the days. Tank names were already cosmetic through
`tankRenamed`; the habit name was the one label with no way back, and it is the
label the switcher, Home and the Chronicle all show.

The user asked for rename at any time. The two-grill pass in December 2026 asked
whether the setup line should stay as the fallback, whether an older installed
build survives the new line, and what the Chronicle does to past entries.

## Decision

### The event

- One new **`habitRenamed`** event on the v2 envelope: the usual fields plus
  `data: { name }`. The schema version does **not** change.
- An older build keeps an unknown kind as its raw line and ignores it, which is
  already tested (`unknown kinds are preserved verbatim`). A 0.1.0 install
  therefore shows the old name and never fails to load.
- The latest valid rename wins, ordered by `(localDate, seq, id)`; the setup name
  is the fallback when a vessel has none. A rename before setup fails, like a
  slip; a name that is blank after trim fails.
- In together mode the single tank takes the current habit name, so one rename
  moves both.

### The screen

- One **Rename** screen, opened from the vessel switcher for the selected
  vessel: the habit name and, in split mode, each tank name. One Save.
- Save appends `habitRenamed` only when the habit name changed, and one
  `tankRenamed` per changed tank. Unchanged names append nothing. A blank tank
  name falls back to `Tank n`, so the log never carries a blank name (a blank
  would fail the codec on the next load).
- A read-only file never reaches the screen: recording is disabled there.

### What does not change

- Rank, mean, fill, start date, day counts and the Chronicle entries are
  untouched. Rename is a label change, not a reset.
- The Chronicle shows the **current** name, as it already does for tanks. Past
  entries are relabelled rather than frozen at the name they were recorded
  under. This is **display only**: the log keeps the setup name and every rename
  event, so an export still contains the original names. Name-at-time would need
  a stored name per slip and was rejected.
- In together mode the single tank takes the current habit name, so one rename
  moves the tank label too. A v1 together setup already had its habit name copied
  from the tank name at migration, so nothing changes until a rename happens.
- The switcher still lists names only; duplicate current names keep the stable
  ordinal computed from `(setupDate, vesselId)`.

## Consequences

- Setup no longer says the name is permanent, and How it works says a rename
  changes past entries as well.
- A rename can create or remove a duplicate, which shifts another vessel's
  displayed ordinal. The stored record is unaffected; this is accepted.
- The event is additive. There is no migration, and a file written by 0.2.0
  reads on 0.1.0 with the old name.
- Tests: codec round-trip and blank rejection, replay latest-wins and fallback,
  before-setup failure, together-mode propagation, repository no-op and
  read-only refusal, and a survivor keeping its rename after a delete.

## Alternatives rejected

- **Bump the schema for a rename.** It would make every installed 0.1.0 build
  read-only for a cosmetic change. The unknown-kind path already exists.
- **Name-at-time in the Chronicle.** It needs a name stored on every slip, which
  is a schema change for a label, and the app already relabels tank names.
- **Start a new vessel instead.** It loses the days, which is the one thing the
  record is for.
- **Keep the name immutable.** A typo should not cost a vessel.
