# unhook — v1 brief

> **Historical.** This is the v1 brief (one vessel, three tanks). The current
> model is in [`brief-v2.md`](brief-v2.md); ADR 0006 supersedes the one-vessel,
> three-tank and setup-once clauses; ADR 0014 supersedes the 60-day ladder and
> the tank outline. Kept for the record.

Status: pivot approved and reconciled after the domain and build grills,
2026-12-05. Pre-code. Working name; package id provisional.

## One line

A quiet Android record of a habit you are stepping away from, where the record is
a vessel of light and a title you can lose.

## The model

- **One vessel, one habit.** A habit has up to three components. One vessel holds
  them; multiple vessels are deferred. The title is one identity, not a dashboard.
- **Split is the default.** Three tanks, one per component. **Together** is one
  tank and a cliff by construction; it requires an explicit confirmation at
  setup. Split is the only mode that can slide.
- **A tank holds clean days.** The anchor is the setup date or the tank's last
  slip. Days held = calendar days from the anchor to the date, not counting the
  anchor day: the anchor day is 0, the next day is 1. A slip on the anchor day is
  0.
- **The rank is the average of the tanks**, read against the ladder:

  `0 prisoner · 3 peasant · 7 freeman · 12 soldier · 20 squire · 30 knight ·
  45 banneret · 60 champion`

  Names and the top rungs are provisional. The spacing is the constraint.
- **One empty tank at a gate costs one rank — in split mode, with equal tanks,
  from peasant through knight.** At knight (30), one empty is 20, squire. At
  squire (20), 13.3, soldier. At soldier (12), 8, freeman. At freeman (7), 4.7,
  peasant. At peasant (3), 2, prisoner.
- **Uneven tanks can fall further or less.** 45/10/10 is squire (21.67); slipping
  the 45 leaves 6.67, peasant: three ranks. 30/30/1 is squire (20.33); slipping a
  30 leaves 10.33, freeman: two ranks. The fall screen shows the actual
  before/after mean. The promise is “at the gate”, not everywhere.
- **Two empty at knight** average 10, freeman: three ranks. Accepted.
- **All tanks empty is 0, prisoner.**
- **The floor clamps.** At peasant, two empties average 1 and three average 0;
  both are prisoner. Nothing is stored as debt, scar, cooldown or hidden counter.
  The lost days are recorded and shown crossed out.
- **Fill and glow.** Fill within the rank is
  `(average - threshold(rank)) / (threshold(next) - threshold(rank))`, clamped to
  0..1. Empty is matte and rotten; nearly full glows. Champion has no next rung;
  its fill is 1. Promotion resets the new rung to 0: each rung starts dark.
- **The rank is a motivational frame, not a clinical method.** It does not
  prescribe a programme, give advice, or claim treatment. The chronicle is a
  record, not a scoreboard.
- **No daily check-in.** The user records slips; a day with no slip is held. The
  rank is derived from the event log, never stored as a streak.

## The fall

- A slip empties one tank. The other tanks keep their days. The average falls;
  the rank is recomputed.
- **The fall screen is a state of Record a slip**, not a sixth screen. It names
  the lost title, the days the tank held at the slip date, the tank and the date,
  and shows the vessel now. The sixty-second undo lives there.
- **A backdated slip is evaluated at its own date**, not today. The chronicle and
  the fall screen show the historical loss; “now” is the current vessel.
- **A slip on an already-dark tank** changes nothing in the rank. It is logged,
  shows a quiet “already dark” confirmation and no fall screen.
- **The chronicle is derived** from the event log at each slip's date. A late
  slip recomputes it; an undone slip disappears because it is treated as never
  having happened. The event log is the truth.
- **Same-day slips** replay in `(date, seq)` order; each entry is derived and
  shown; the final state is the same.

## Tone

- The app states facts. It does not moralise, advise, cheer or say “start again”.
- The bottom title is “prisoner”, deliberately. The floor copy is neutral: the
  tank was already dark, or nothing is left to lose. It is a mirror, not an
  insult.
- A crisis-resources link is available in About. It opens the browser; the app
  itself has no network.
- The ladder names are provisional and their tone must be reviewed with the final
  audience before release.

## Screens

1. **Setup** — split is the default. Together shows the cliff in one sentence and
   requires an explicit confirmation. Name the tanks if wanted; names are
   optional. Nothing is uploaded.
2. **Home** — the vessel, the tanks, the rank, the fill/glow, and “record a
   slip”. If the log is read-only (a future schema), show a banner and disable
   recording; export and delete still work.
3. **Record a slip** — choose a tank, choose a date (today by default, no future,
   retroactive allowed), confirm, then the fall state or the “already dark”
   confirmation. Undo for sixty seconds.
4. **Chronicle** — the derived slips and rank changes, with the lost titles, the
   days and the dates. The honest record, not a scoreboard.
5. **About / settings** — export (a file, not a backup: there is no import in
   v1), delete everything (typed confirmation; it must work even when the log is
   read-only), crisis resources, privacy, licence, version.

## Non-goals for v1

- No plant, illustration pack, branch rig, Rive, Lottie or 3D.
- No built-in habit preset; the private case is never shipped in the public
  source. The user types the tank names.
- No multiple vessels, daily check-in, notifications, reminders, badges, advice,
  programme or medical claim.
- No accounts, sync, analytics, ads, network permission or cloud backup.
- No app lock, import, per-tank deletion.
- No F-Droid listing yet; no Google Play.

## Tech

Kotlin, Jetpack Compose, JDK 17, compile/target SDK 36, minSdk 26. Package
`io.github.hammer1900.unhook` (provisional). GPL-3.0-or-later.

- Base: `cortinico/kotlin-android-template` (MIT), trimmed to one module; retain
  the notice (ADR 0004).
- Runtime dependency: `kotlinx-serialization-json` only.
- Storage: one local JSONL event log, whole-file atomic rewrite, replay-derived
  state (ADR 0003). The event kinds are in ADR 0005.
- Backup: `allowBackup="false"` plus both exclusion rule files.
- Network: none. A build check fails on `INTERNET` in the merged manifest and on
  the two backup rule files being absent.
- Vessel: pure `VesselGeometry` plus a Compose Canvas, static in v1. Paparazzi
  goldens for **Home only**: 360/light, 320/dark at 200%, split one-empty,
  all-empty.
- Dates: the chosen `LocalDate` is stored; never derived from an instant.
- Tests: [`testing.md`](testing.md).

## Acceptance

- Rank = the highest rung at or below `mean(tanks)`; derived, never stored.
- One empty at a gate costs one rank in split mode, equal tanks, peasant through
  knight.
- Uneven tanks: 45/10/10 slipping the 45 is peasant (three ranks); 30/30/1
  slipping a 30 is freeman (two ranks); the fall screen shows the actual means.
- Two empty at knight is freeman (three ranks); all empty is prisoner.
- The peasant floor clamps at 1 and 0; no debt, scar, cooldown or rank field.
- Champion fill is 1; promotion resets the next rung to 0.
- Together requires confirmation and is a cliff; split is the default and slides.
- A backdated slip is evaluated at its date; a late slip recomputes the chronicle.
- Undo at 59/60/61 seconds; it survives process death via the persisted slip time;
  an undone slip disappears from the chronicle.
- A slip on an already-dark tank logs, changes no rank, and shows no fall screen.
- Setup rejects zero, two or four tanks, duplicate ids, a second setup and a mode
  change. Renaming is cosmetic and never changes the rank.
- A future-schema log is read-only: banner, recording disabled, export and delete
  work.
- The vessel renders at 320 and 360 dp, light and dark, font scale 1 and 2, with
  the tank list readable.
- The merged manifest has no `INTERNET`; `allowBackup` is false and both rule
  files are present.
- Export is a file, not a restore path; the copy says import is not in v1.
- No private-case wording in the repository, tests, fixtures or commit messages.

## Open, deferred

- Final rank names, the top rungs and the tone review.
- The exact fall and floor copy.
- Import, encryption, app lock.
- The crisis-resource link and its locale.
- Whether the top rungs are retuned so one empty stays one rank there too.
