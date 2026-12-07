# The vessel, the average and the fall

Status: accepted 2026-12-05. Supersedes ADR 0001 (record model) and ADR 0002
(plant rendering). ADR 0003 (storage) and ADR 0004 (base) still apply. Reconciled
after the domain and build grills. **Amended by ADR 0006** for multiple vessels,
2–10 tanks, one setup per vessel and the three-tank scope of the one-rank
promise; **amended by ADR 0007** for the Home, crest and visual clauses;
**amended by ADR 0010** for phone-only visual proof.

## Context

The plant model asked for a modular botanical rig: one organism, one to five
branches, per-branch cut and recovery states, five stages, and a silhouette that
was both honest and legible. It was beautiful and it was too much art and
engineering for a five-screen app.

The real insight is different. A plain day counter feels like nothing; a title
feels like identity. At thirty days the title is quiet because the user is
living. At the fall it is the only thing that speaks. The app is therefore built
around a **title that can be lost**.

That is a motivational frame. It is not a neutral record, not a prescribed
method, not advice and not a treatment. This ADR says so rather than hiding it.

## The vessel

- One vessel, one habit, up to three components. Multiple vessels are deferred.
- **Split** (default): three tanks, one per component.
- **Together**: one tank. A cliff by construction; it requires an explicit
  confirmation at setup.
- A tank holds the clean days since its anchor: the setup date or its last slip.
- No rank, streak, fill or glow is stored. All of it is derived from the event
  log on read.

## Dates and days

- The chosen `LocalDate` is the fact. It is never recomputed from an instant.
- `days(anchor, date) = max(0, ChronoUnit.DAYS.between(anchor, date))`.
  The anchor day is 0; the next day is 1. A slip on the anchor day held 0.
- The anchor is the setup date for a fresh tank, or the last slip date for that
  tank. A slip resets that tank's anchor to the slip date; the next day is 1.
- A backdated slip is evaluated **at its own date**. The tank's days at that date
  use the previous anchor; the rank before and after are computed there. “Now” is
  only the current vessel on Home.
- A backward clock change clamps at 0; it cannot make days negative. The app does
  not store a last-seen value, so a manual clock change can lower the displayed
  rank. That is accepted.
- A future date is rejected at entry. Replay itself clamps, so a corrupt log
  cannot produce negative days.

## The rank

Ladder (provisional):

| Rank | Name | Days |
|---|---|---|
| R0 | prisoner | 0 |
| R1 | peasant | 3 |
| R2 | freeman | 7 |
| R3 | soldier | 12 |
| R4 | squire | 20 |
| R5 | knight | 30 |
| R6 | banneret | 45 |
| R7 | champion | 60 |

- `rank = highest rung whose threshold is <= floor(mean(tanks))`.
- With integer thresholds, the floor does not change the rank (if `mean >= T`
  then `floor(mean) >= T`); it is kept for display and for one obvious formula.
- **One empty at a gate costs one rank only in split mode, with equal tanks, from
  peasant through knight.** The ladder is spaced so each threshold is at most
  two-thirds of the next. 30→20 squire, 20→13 soldier, 12→8 freeman, 7→4 peasant,
  3→2 prisoner.
- **Uneven tanks can fall further or less.** 45/10/10 is 21.67, squire; slipping
  the 45 leaves 6.67, peasant: three ranks. 30/30/1 is 20.33, squire; slipping a
  30 leaves 10.33, freeman: two ranks. 45/45/10 is knight at 33.3; slipping a 45
  leaves 18.3, soldier (two ranks); slipping the 10 leaves 30, knight (no change).
  The fall screen shows the actual before/after mean.
- **Two empty at knight** is 10, freeman: three ranks. Accepted.
- **All empty** is 0, prisoner.
- **The top is irregular.** 45 with one empty is 30, knight (one rank). 60 with
  one empty is 40, knight (two ranks). The guarantee is stated only through
  knight; the top rungs may be retuned later.
- **The floor clamps.** At peasant, 1 and 0 are both prisoner. No debt, scar,
  cooldown or hidden counter is stored.

## The fall

- A slip empties one tank; the others keep their days. The average falls and the
  rank is recomputed at the slip date.
- **The fall screen is a state of Record a slip.** It shows the lost title, the
  days that tank held at the slip date, the tank and the date, and the vessel
  now. It also owns the sixty-second undo.
- **A slip on an already-dark tank** changes no rank. It is logged, shows a quiet
  “already dark” confirmation and no fall screen.
- **Same-day slips** replay in `(date, seq)` order. Each is a chronicle entry;
  the final state is the same as if they were applied together.
- **The chronicle is derived**, not a stored ledger. Each entry is computed at
  its slip date. A late slip recomputes the entries; an undone slip disappears
  because it is treated as never having happened. The event log is the truth.

## Events

The envelope is ADR 0003's: `{v, id, kind, vesselId, localDate, seq, ts, data}`.

| Kind | Data | Rules |
|---|---|---|
| `setup` | `mode` (`TOGETHER`/`SPLIT`), `tanks[{id,name}]` | Exactly once; the envelope `localDate` is the start date; split has ids 0,1,2; together has id 0; names optional, default `Tank 1..n`; duplicates allowed and shown with an ordinal; mode immutable |
| `slip` | `tankId` | The envelope `localDate` is the slip date; the tank must exist and belong to the vessel; not future, not before setup; a slip on an already-dark tank is logged but changes nothing |
| `slipUndone` | `slipId` | References a `slip`; idempotent; replay ignores the slip; no time check in replay |
| `tankRenamed` | `tankId`, `name` | Cosmetic; ids immutable; the current name is shown; never changes rank |

- No rank, title, streak, fill or glow field is ever encoded.
- A second `setup`, a mode change, an unknown tank, zero/two/four tanks,
  duplicate tank ids or a slip before setup fail closed.
- `delete everything` rewrites the file empty. Per-vessel delete removes one
  vessel's events, and the last vessel delete is delete-everything with a typed
  confirmation (ADR 0012). Neither is an event. Delete-everything must work even
  when the log is read-only from a future `v`; the next launch is Setup with a
  new `vesselId`.

## Fill and glow

- `fill = (mean - threshold(rank)) / (threshold(next) - threshold(rank))`,
  clamped to 0..1. Champion has no next rung: its fill is 1.
- Empty is matte and rotten; nearly full glows. The glow is the fill, not the
  title.
- Promotion resets the new rung to 0. Each rung starts dark; that is the price of
  a fresh rung, not a bug.
- A slip drains the affected tank; the title crossfades once to the new rank.
  Downward changes settle quietly. No red, no shake, no reward-sounding audio.

## Together and split

- **Split** is the default and the only mode that can slide.
- **Together** is one tank, one slip, prisoner: a cliff. Setup says so in one
  sentence and requires an explicit confirmation. The fall screen says “the
  vessel is dark. It held all of it.”
- Changing mode is not supported. It requires deleting everything and starting a
  new vessel; Setup says so.

## Undo

- A slip records a wall-clock `ts`. The UI offers undo for 60 seconds from it.
- Replay accepts `slipUndone` idempotently and does not read the clock. This
  makes the undo survive process death and keeps replay pure. A backward clock
  change can reopen the window; that is accepted and documented.
- After the window, the slip stands. There is no long-term editing of history.

## Read-only and failure

- If any line has a `v` above the build's, load read-only: Home shows a banner,
  recording is disabled, export and delete still work. Never replay a partial
  vessel.
- A malformed middle line fails closed with a line number; a truncated tail is
  discarded. Unknown kinds at the current `v` are preserved and ignored; a
  state-changing kind bumps `v`.

## Tone

- The app states facts. It does not moralise, advise, cheer, or say “start
  again”.
- The bottom title is “prisoner”, deliberately. The floor copy is neutral: the
  tank was already dark, or nothing is left to lose. It is a mirror, not an
  insult.
- A crisis-resources link is in About. It opens the browser; the app itself has
  no network.
- The ladder names are provisional; their tone and audience are reviewed before
  release.

## Alternatives rejected

- **The plant rig.** Too much art and engineering; the state space was the
  product instead of the app.
- **Weakest tank sets the rank.** One empty is a total cliff, and the
  peasant-with-two-empty case cannot exist.
- **One rank per empty tank (the ladder walk).** Exact counts, but the rank
  becomes a separate walk from the light; a slip near the top can preserve
  progress and return in one day; the title can sit higher than every tank.
- **Debt, scar or cooldown at the floor.** Invisible state and a visible
  accusation.
- **Two-stage fall.** Duplicates the cushion the average already provides and
  needs hidden bookkeeping.
- **The original squire at 21.** One empty at knight would be two ranks. The
  spacing is part of the rule.

## Consequences

- The rank can fall several ranks with uneven tanks or at the top. The fall
  screen shows the actual means; the promise is “at the gate”.
- Together is a cliff and needs a confirmation.
- The ladder spacing is a constraint on every future threshold.
- The chronicle is a derived view; a late slip rewrites the past. The event log is
  the only immutable record.
- The title is a motivational frame; the app does not claim it is neutral or
  therapeutic.
- There is no art pipeline. The vessel is Compose geometry, and Paparazzi covers
  Home.

## Open

- Final rank names and the top rungs.
- The exact fall and floor copy.
- Whether the top rungs are retuned so one empty stays one rank there too.
- Import, encryption, app lock.
- The crisis-resource link and locale.
