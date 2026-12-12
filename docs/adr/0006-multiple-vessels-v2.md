# Multiple vessels, variable tanks and schema v2

Status: accepted 2026-12-05. Supersedes the one-vessel, three-tank,
setup-once-globally and mode-change clauses of ADR 0005. ADR 0003 still governs
storage; this ADR amends its version rule and its single-vessel wording.

## Context

The v1 model was one vessel, one habit, three tanks in split mode and one in
together mode. Setup was once for the whole log, the mode was immutable, and a
second setup failed closed. The user wants several habits in one app, a
collective habit name for a split vessel, and 2–10 tanks with a warning above
three. That is a different surface: a record of habits, each vessel still one
identity, not a dashboard of one habit.

## Decision

### Vessels

- One local JSONL file holds every vessel. Every event already carries
  `vesselId`; replay groups by it.
- Exactly one `setup` per vessel. Multiple `setup` events are allowed when their
  `vesselId`s differ. A second `setup` for the same vessel fails closed.
- A new habit is a new vessel. Existing vessels are immutable in **mode, tank
  count, tank ids, start date and habit name**. Tank names remain cosmetic via
  `tankRenamed`. There is no habit rename in v2; Setup says the name is
  permanent.
- The habit name is required. In split it is the collective name and the tank
  names are its components; tank names stay optional with the `Tank n` fallback.
  In together the one tank uses the habit name; there is no second name field.
- The vessel switcher lists **names only** — no ranks, days or titles. It is
  navigation, not a comparison surface. It is a menu, not a sixth screen.

> **Superseded in part, 2026-12-12.** [ADR 0015](0015-habit-rename.md) makes the
> habit name renameable at any time through an append-only `habitRenamed` event;
> the setup name stays as the fallback. The paragraph above is the v2 decision and
> is kept as written, not rewritten.

### Tanks and the rank

- Split allows 2–10 tanks; the default is 3 and 10 is the hard maximum. Four or
  more shows one factual line: each tank is a smaller part of the average. It is
  arithmetic, not advice, and it does not block.
- Together stays one tank and keeps the explicit cliff confirmation.
- The rank remains `highest rung ≤ floor(mean(tanks))`. The documented “one empty
  at a gate costs one rank” is a **three-equal-tank** property; with two or four
  or more tanks the fall is whatever the average says. Every example in the docs
  is labelled with its tank count. The fall screen shows the actual before and
  after means.
- All tanks empty is prisoner. The floor clamps. No debt, scar, cooldown or
  hidden counter.

### Schema v2

- `SCHEMA_VERSION = 2`.
- `setup` data becomes `{mode, name, tanks:[{id,name}]}`. `name` is required in
  v2 and non-blank. Split has tank ids `0..n-1` with 2 ≤ n ≤ 10; together has
  one tank.
- A v2 `setup` without a name is malformed and fails closed.
- v1 is read in memory. A known v1 event is normalised to v2 on decode and
  written as v2 on the next save. A v1 split vessel gets the fallback habit name
  `Vessel`; a v1 together vessel uses its single tank name, or `Vessel` if that
  is blank. Unknown v1 kinds stay byte-for-byte at v1, so a file may be mixed.
- A line with `v > 2` makes the **whole file** read-only: no vessel is shown in
  part, every append is refused, export and delete-everything still work.
- `seq` is global and monotonic across the file. Replay sorts by
  `(localDate, seq, id)` and then groups by `vesselId`.
- Event ids are global. Duplicate ids are ignored after the first.
- The first v2 write makes a v1 build read-only. That is the one-way upgrade.

### Operations

- `setup` reads the whole log, assigns `max(seq) + 1`, validates the combined
  replay, then saves `events + setup`. It never saves a lone setup over the
  file.
- `slip`, `undo` and `rename` take a `vesselId` and operate on that vessel only.
- `load` returns every vessel. The app selects one; the default is the vessel
  with the highest `lastEventSeq`. The selection is `rememberSaveable`; it
  survives recreation and resets only to the most recent when the selected id
  has disappeared.
- Delete-everything is global and still works on a read-only future file. A
  future file cannot lose one vessel.
- Per-vessel delete is built in the switcher, below New vessel; deleting the last
  vessel is delete-everything with a typed confirmation (ADR 0012).

### Chronicle

- Derived per vessel from its slips: date, tank, days lost, rank before and
  after. A late slip recomputes it; an undone slip disappears. The habit name
  appears once in the screen header. Newest first on screen.
- The Chronicle is screen 4 of the brief, not a new destination.

## Consequences

- The repository must append setups; the old `save(listOf(event))` would destroy
  every other vessel.
- Tests must cover multiple vessels, per-vessel anchors and chronicles, the v1
  migration, mixed versions, 2/4/10 tanks, and the 2-tank falls.
- The app is a record of habits. Each vessel is still one identity; the switcher
  names only keep it from becoming a scoreboard.
- A v1 log on the device is the migration fixture.

## Alternatives rejected

- **One vessel at a time.** It does not give the user the second habit without
  deleting the first.
- **Delete-and-recreate for a mode change.** It destroys history; a new vessel
  is cheaper and keeps the old one.
- **Hard cap at three.** The user asked for 2–3 with a warning, not a refusal.
- **Per-vessel files.** One file is already small; grouping by `vesselId` keeps
  the atomic write and the export simple.
- **Per-vessel read-only.** ADR 0003’s whole-file rule is the safe boundary.
- **One rank per empty tank.** It was rejected in ADR 0005 and would put the
  title above the tanks again.

## Open

- Habit rename (later).
- The export screen and its copy for multiple vessels.
- The exact 4+ warning copy.
- The 10-tank vessel layout is in ADR 0008.
