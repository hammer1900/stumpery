# Delete one vessel and start from a real date

Status: accepted 2026-12-07. Amends the deletion clause of ADR 0003, the
`setup`/`delete everything` rules of ADR 0005, the About clause of ADR 0006 and
the rust clause of ADRs 0008, 0009 and 0011. The glass/seal clause is amended by
ADR 0013 (within-rank seal) and ADR 0014 (90-day glass).

## Context

ADR 0006 deferred per-vessel delete to About and ADR 0003 called "delete
everything" the single operation that does not append an event. About is not
built, the public 0.1.0 APK is out, and the two operations a record needs most
are missing: removing one habit without touching the others, and starting from
the date the user actually began rather than today. The model already supports
the second — `setup` carries the start date, `Replay` anchors the tanks there,
and the glass already caps at 90 — so only Setup had to expose it.

A tombstone was considered and rejected: a state-changing event bumps the
schema to v3, and it would leave the deleted habit's name and history in the
file and in any export. That is the wrong shape for a sensitive record.

## Decision

### Per-vessel delete

- `deleteVessel(vesselId)` loads through `readForWrite()`, requires a `setup`
  for that id, removes every event of that vessel, and saves the survivors
  through the existing temp-file, `force(true)`, atomic-move path. Unknown raw
  lines of surviving vessels stay byte for byte. A read-only or corrupt file
  refuses before any bytes move.
- This is a real delete, not a tombstone. It rewrites the file, so the log is no
  longer strictly append-only. The exception is deliberate and limited to two
  operations: delete-everything and delete-one-vessel.
- Deleting the last vessel **is** delete-everything. It uses a typed
  confirmation of the habit name, writes an empty file, and the next load is
  Setup. This avoids leaving orphan lines that `Replay` would call corrupt.
- `seq` after a delete is `max(surviving seq) + 1`. It is not globally
  monotonic once the newest vessel is removed; replay only needs uniqueness and
  ordering within a vessel.
- The action lives at the bottom of the switcher, below New vessel, separated by
  a rule. It captures the `vesselId` and the display label at click time, names
  the habit in the dialog body, applies rust to the destructive action, and
  leaves the other vessels untouched.
- After a successful delete the overlay closes, the selection clears, the screen
  returns to Home and the load reloads; the most recent remaining vessel is
  selected. A last-vessel delete lands on Setup.
- A future-schema file cannot lose one vessel. The read-only screen shows no
  vessels; only the global delete-everything, when built, will work there.

### Existing progress

- Setup has a `Started on` row. It defaults to today, opens the native
  `DatePickerDialog`, allows any past date and forbids future dates. There is no
  lower bound and no clamp: an old date is the user's record.
- The start date is immutable once saved, like the mode, count, ids and habit
  name. A wrong date is corrected by deleting the vessel and creating it again.
- The day count, tank days and rank derive from the start date. A backdated slip
  is still recorded with its own date; prior slips are not inferred.
- The glass is a 90-day scale and caps there; the seal's light is the mean's
  position in the rank (ADR 0013). Above 90 the rank line carries the real mean,
  so one empty tank may not move the rank. The fall copy says "The rank held."
  in that case.
- The Chronicle header and its empty state show the start date, so an empty
  record no longer claims it begins with the first slip.

## Consequences

- Rust now marks any irreversible destructive action, not only the together
  confirmation.
- A per-vessel delete on a v1/mixed file is a v2 write: known v1 lines upgrade
  and a v1 build reads the result as read-only. This is the existing save
  behavior.
- The test suite covers delete on two vessels, the last vessel, read-only,
  corrupt, an unknown id, unknown survivor lines, a truncated tail, the seq
  after a delete and a backdated survivor; and a 300-day start, a slip after it
  and the 90-day cap.
- The five-state Home matrix gains the backdated champion and the two delete
  dialogs. The phone pass remains the proof; it is still owed.

## Alternatives rejected

- **Refuse to delete the last vessel.** It leaves a user unable to remove the
  only habit without uninstalling.
- **A tombstone event.** Schema v3, and the habit name stays in the file.
- **Waiting for About.** About is later; the record's fundamentals are now.
- **Entering a day count instead of a date.** A number is a claim; a date
  anchors the tanks and the Chronicle.
- **Clamping the start to 90.** It would falsify the recorded start; the glass
  is a scale, not a limit.
