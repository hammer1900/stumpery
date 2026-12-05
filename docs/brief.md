# Stumpery — v1 brief

Status: pivot approved 2026-12-05. The plant model is superseded. Pre-code.
Working name; package id provisional.

## One line

A quiet Android record of a habit you are stepping away from, where the record is
a vessel of light and a title you can lose.

## The model

- **One vessel.** *Together*: one tank. *Split*: three tanks, one per component.
  Each tank holds the clean days since that component's last slip.
- **The rank is the average of the tanks.** Read against the ladder:

  `0 prisoner · 3 peasant · 7 freeman · 12 soldier · 20 squire · 30 knight ·
  45 banneret · 60 champion`

  Names and thresholds are provisional; the spacing is the constraint.
- **A slip empties one tank** (that tank goes to zero). The average falls, and the
  rank is recomputed. **All tanks empty = 0 = prisoner.**
- **One empty tank at a rank gate costs one rank.** The ladder is spaced so each
  threshold is at most two-thirds of the next. At knight (30), one empty is 20,
  squire. At squire (20), one empty is 13.3, soldier. At soldier (12), 8, freeman.
  At freeman (7), 4.7, peasant. At peasant (3), 2, prisoner.
- **Two empty tanks at knight average 10, which is freeman: three ranks, not
  two.** This is accepted. It is a steep slide, not the bottom.
- **The floor clamps.** At peasant, two empty tanks average 1 and three average
  0; both are prisoner. Nothing is stored as debt, scar, cooldown or hidden
  counter. The days that were lost are written down and shown crossed out.
- **Fill and glow.** The fill within the current rank is
  `(average - threshold(rank)) / (threshold(next) - threshold(rank))`. Empty is
  matte and rotten; nearly full glows. The glow is the fill, not the title.
- **Combined mode is a cliff by contract.** One tank, one slip, prisoner.
  Split mode is the only mode that can slide.
- **No daily check-in.** The user records slips; a day with no slip is a held
  day. The rank is derived from the event log, never stored as a mutable streak.

## Screens

1. **Setup** — together or split; name the tanks if wanted; show the contract
   plainly (together is a cliff, split slides). Nothing is uploaded.
2. **Home / Vessel** — the vessel, the tanks, the rank, the fill/glow, and
   "record a slip". No daily check-in and no streak number.
3. **Record a slip** — choose a tank, choose a date (today by default, no future,
   retroactive allowed), confirm. A sixty-second undo. Then the **fall screen**:
   the lost title, the days it held, the tank, the date. No advice or cheer.
4. **Chronicle** — the slips and rank changes, with the lost titles and the days
   they held. The honest record, not a scoreboard.
5. **About / settings** — export (SAF), delete everything (typed confirmation),
   crisis resources (opens the browser), privacy, licence, version.

## Non-goals for v1

- No plant, no illustration pack, no branch rig, no Rive/Lottie/3D.
- No daily check-in, notifications, reminders, badges, advice, programme or
  medical claim.
- No accounts, sync, analytics, ads, network permission, cloud backup.
- No app lock, import, multiple vessels, or per-tank deletion.
- No F-Droid listing yet; metadata may exist, application waits for history.
- No Google Play.

## Tech

Kotlin, Jetpack Compose, JDK 17, compile/target SDK 36, minSdk 26. Package
`io.github.hammer1900.stumpery` (provisional). GPL-3.0-or-later.

- Base: `cortinico/kotlin-android-template` (MIT), trimmed to one module; retain
  the notice (ADR 0004).
- Runtime dependency: `kotlinx-serialization-json` only.
- Storage: one local JSONL event log, whole-file atomic rewrite, replay-derived
  state (ADR 0003). Event kinds and the rank rules are in ADR 0005.
- Backup: `allowBackup="false"` plus both exclusion rule files.
- Network: none. A build check fails on `INTERNET` in the merged manifest.
- Vessel: pure `VesselGeometry` plus a Compose Canvas, static in v1; Paparazzi
  goldens (ADR 0004).
- Dates: the chosen `LocalDate` is stored; never derived from an instant.
- Tests: [`testing.md`](testing.md).

## Acceptance

- `rank = floor(mean(tank days))`, mapped to the ladder; the rank is derived,
  never stored.
- One empty at a rank gate costs exactly one rank, at every rung from peasant to
  knight.
- All tanks empty is prisoner; the peasant floor clamps with no debt or scar.
- Combined mode is a cliff; split mode slides. Both are stated at setup.
- A late slip replays identically to the same log written in order; a sixty-second
  undo restores the prior rank and fill.
- The chronicle keeps the lost title, the days it held and the date.
- The vessel renders at 320 and 360 dp, light and dark, font scale 1 and 2, with
  the tank list readable and no content behind a fixed bar.
- The merged manifest has no `INTERNET`; `allowBackup` is false.
- No private-case wording in the repository, tests, fixtures or commit messages.

## Open, deferred

- The final rank names and the top of the ladder.
- The exact copy for the combined-mode contract and the fall screen.
- Export and delete-everything details.
- Whether the app offers a private habit preset or stays generic.
- Import, encryption, app lock.
- Crisis-resource link and locale.
