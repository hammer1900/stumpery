# unhook 0.2.0 — the record

Revised 2026-12-12 after the second grill round; shipped as 0.2.1 (v0.2.0's
tag was cut and its draft withdrawn before publication). About, export, delete and
feedback moved to `brief-0.4.0.md`; the times are 0.3.0. The schema-v2 model is
`brief-v2.md` and does not change here.

## What this release is

Four changes, no event-format version change, no destructive action, no network.

1. **Rename.** The habit and any tank, at any time.
2. **The Chronicle on Home.** A row on the shelf; the switcher loses "History".
3. **Average days held.** One derived line at the foot of the Chronicle.
4. **Slip dialog and short vessels.** One tank hides the chooser; two or three
   stop stretching.

Not here: export, delete-everything, crisis, feedback (0.3.0); time of day and
schema v3 (0.4.0); mandatory reason; rank retune; smooth motion; import.

## 1. Rename

One append-only `habitRenamed` event on the v2 envelope: the usual envelope
fields plus `data: { name }`. No version bump, because unknown kinds are designed
to survive: `EventCodecTest` already asserts "unknown kinds are preserved
verbatim", so a 0.1.0 build keeps the line, ignores it, and shows the setup name.

Replay, in order:

- exactly one setup for the vessel, as today;
- a `habitRenamed` dated before its setup fails, like a slip;
- a name that is blank after trim fails;
- the latest valid rename by `(localDate, seq, id)` wins, and the setup name is
  the fallback when there is none.

Tank rename reuses `tankRenamed` and `RecordRepository.rename`; only the UI is new.

**One Rename screen**, opened from the switcher for the selected vessel: a habit
name field and a field per tank, one Save. Save appends `habitRenamed` only if the
habit name changed, and one `tankRenamed` per changed tank. A read-only file hides
the row. Blank is refused with the app's existing error dialog.

The Chronicle shows the **current** name, as it already does for tanks. Duplicate
labels keep the switcher's ordinal, computed from the stable `(setupDate,
vesselId)` order; a rename can still create or remove a duplicate and shift
another vessel's displayed label, which is accepted.

**Copy.** Setup's "The habit name stays with this vessel." goes. The dialog is
titled "Rename", with Save and Cancel.

**Files.** `record/Event.kt`, `record/EventCodec.kt`, `record/Replay.kt`,
`record/RecordRepository.kt`, new `ui/RenameScreen.kt`, `ui/UnhookApp.kt`,
`ui/HomeScreen.kt` (switcher row), `ui/SetupScreen.kt` (copy).

**Docs.** New ADR 0015; amend ADR 0006's immutability sentence and GLOSSARY's
"permanent in v2"; amend the enumerated Home description in `state.md` and
`AGENTS.md` because a row is added.

## 2. The Chronicle on Home

The switcher's "History" row is removed. Home gains one row on the shelf, opposite
the action, labelled **"Chronicle"** — the app's own word, so one screen stops
having two names. The screen itself is unchanged and keeps the back gesture.

The row is always present, including for a vessel with no slips, where the
Chronicle shows its empty state. It is not hidden for read-only files: reading the
record is exactly what a read-only file still allows.

**Files.** `ui/HomeScreen.kt`, `ui/UnhookApp.kt`, `ui/ChronicleScreen.kt` (empty
copy).

## 3. Average days held

A pure helper beside `Replay`, not inside it: it takes the derived `slips` and
returns `Double?`, null when the vessel has no slips. The label says "held"
because the number is the tank's run, not the gap between slips; three tanks
slipping on days 9, 10 and 11 each held 9, while their gaps are 1.

`sum(daysLost) / slips.size`, all time. An already-dark slip contributes 0.
Undone slips are already absent from the derived list. Shown at the foot of the
Chronicle as `Average days held: 5`.

Formatting, one rule set:

- no slips → the line is absent;
- 0 exactly → `0 days`;
- above 0 and below 1 → `under a day`;
- otherwise the nearest whole day, half up (1.5 → 2, 4.7 → 5, 0.99 → 1).

**Files.** New `record/AverageDaysHeld.kt`, `ui/ChronicleScreen.kt`.

## 4. Slip dialog and short vessels

Together mode has one tank: the dialog shows the date and that tank's name, with
no chooser and no nested scroll. Two or three tanks size their rows to content
instead of stretching. Nothing about what a slip does changes.

**Files.** `ui/RecordSlipDialog.kt`, `ui/Vessel.kt` if the empty space lives there.

## Tests

- `EventCodecTest`: `habitRenamed` round-trips; an unknown kind stays verbatim
  (exists); a v2 file with `habitRenamed` reads on a build that predates it.
- `ReplayTest`: rename applies; the latest wins; before setup fails; blank fails;
  the Chronicle relabels; a rename with the same date as a slip is ordered by
  `seq`.
- `RecordRepositoryTest`: rename appends and moves no rank, date or day count;
  read-only refuses before bytes move; a rename line survives `deleteVessel` for a
  survivor and disappears with its vessel.
- `AverageDaysHeldTest`: empty → null; one dark slip → 0; 0.49, 0.5, 0.99, 1.5,
  4.7; undone slips excluded through replay.
- Manual: rename on a v1-migrated file; rename then delete another vessel.

## Verification

`./gradlew check assembleDebug`. The phone matrix for this release adds: the
Rename screen, a renamed habit on Home and in the Chronicle, the Chronicle row,
and the average line at 10 tanks and at 320dp/200%. The five older Home states are
re-checked because the shelf gained a row.

## Release

`0.2.0`, versionCode 2, one tag. Notes say a rename changes nothing about rank,
dates or day counts, and that the history shows current names. Orion after the
phone pass; F-Droid waits for the public history.
