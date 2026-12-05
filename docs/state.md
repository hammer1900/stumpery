# Stumpery — state

Last verified 2026-12-05. This is the public resumption point; private details
stay out of this repository.

## What it is

A quiet Android record of a habit you are stepping away from. One vessel with one
or three tanks of clean days; the rank is the average of the tanks; a slip
empties one tank and the rank falls; the chronicle keeps every title lost. No
daily check-in, no network, no account.

The plant model is historical (ADR 0001/0002). The vessel and rank model is
ADR 0005.

## Status

**Pre-code.** The pivot to the vessel/rank model is approved. Documents are being
rewritten; the two grills are next. There is no Gradle build, no Kotlin, no
manifest and no APK.

| | |
|---|---|
| Working name | Stumpery (not final) |
| Package id | `io.github.hammer1900.stumpery` (provisional) |
| Licence | GPL-3.0-or-later |
| minSdk / target | 26 / 36 |
| Version | none yet; first release planned as `0.1.0`, tag `v0.1.0` |
| Tests | none |

## Documents

- `README.md` — what it is and what it will not do.
- `GLOSSARY.md` — vessel, tank, rank, fill, glow, slip, floor, chronicle.
- `docs/brief.md` — reconciled v1 scope, screens, acceptance.
- `docs/repos.md` — the repository survey and what to take.
- `docs/testing.md` — the v1 JVM and visual test plan.
- `docs/adr/0001-record-model.md` — historical plant model, superseded.
- `docs/adr/0002-plant-rendering.md` — historical plant rendering, superseded.
- `docs/adr/0003-storage-and-privacy.md` — JSONL, no backup, no network.
- `docs/adr/0004-base-and-dependencies.md` — template, dependencies, Paparazzi.
- `docs/adr/0005-title-vessel.md` — the vessel, the average and the fall.

## The rule

`rank = highest rung whose threshold is ≤ floor(mean(tanks))`

Ladder: prisoner 0, peasant 3, freeman 7, soldier 12, squire 20, knight 30,
banneret 45, champion 60. A slip empties one tank. All empty is prisoner. The
floor clamps; the lost days are recorded, not stored as a penalty.

## Base and dependencies

- Fork `cortinico/kotlin-android-template` (MIT) at a pinned commit and trim it to
  one `app` module. Keep the version catalog, detekt/ktlint, JVM tests and CI.
  Retain the MIT notice.
- Runtime dependency: `kotlinx-serialization-json` only. No Room, Okio,
  `kotlinx-datetime`, Hilt, Ktor or Firebase.
- Test-only: JUnit and Paparazzi (Apache-2.0) for Home snapshots, four goldens.
- Written here: `EventLogFile`, `EventCodec`, `Replay`, `VesselGeometry`, the
  Canvas layer and the merged-manifest gate.

## Decisions worth knowing

- **Rank is the average of the tanks.** It is derived from the log, never stored.
- **One empty at a gate costs one rank only in split mode, with equal tanks, from
  peasant through knight.** Uneven tanks can fall further; the fall screen shows
  the actual means.
- **Two empty at knight costs three ranks** (10 days, freeman). Accepted.
- **The floor clamps.** No debt, scar, cooldown or hidden counter.
- **Split is the default; together is a cliff** and needs an explicit
  confirmation. The fall screen says so.
- **No daily check-in.** Silence is neutral; the app never infers a slip.
- **The chronicle is derived**, not a stored ledger. A late slip recomputes it;
  an undone slip disappears.
- **The title is a motivational frame**, not a method or treatment. The fall
  screen names the lost title, the days and the date, without advice or cheer.
- **No built-in preset.** The user names the tanks; the private case is not
  shipped.
- **The public repository is generic.** The motivating case stays private; do not
  put it in docs, fixtures, tests or commits.
- **Name check:** Stumpery has no Android app on Play or F-Droid as of
  2026-12-05. The final name and package are decided before the first release.

## Not started

- Git remote (the local repository is the only copy for now).
- Gradle scaffold and dependencies.
- Signing key (`~/.android/stumpery.jks`); do not create without asking.
- Orion submission; F-Droid metadata; screenshots.
- Any device check.

## Next

1. Docs are reconciled and the two grills are done. Add the event kind table and
   setup validation to the plan (ADR 0005) before code.
2. Fork or copy the template at a pinned commit; keep the MIT notice; trim to one
   `app` module.
3. Set minSdk 26, the provisional application id, `allowBackup="false"`, both
   exclusion rule files, no `INTERNET`, and the merged-manifest gate.
4. Add the serialization plugin and `kotlinx-serialization-json`.
5. Build the rank model first: event log, replay, tanks, average, ladder, floor.
   Follow `docs/testing.md`.
6. Then `VesselGeometry` and the Home render with Paparazzi goldens (Home only,
   four).
7. Then the Compose screens in the order of the brief.
8. Export last, before the first release. Freeze the name and package id before
   the first install.

## Open decisions

- Final rank names, the tone review and the top of the ladder.
- The exact fall and floor copy; the uneven-tank wording.
- Export, delete everything, crisis resources.
- Import, encryption, app lock.
- Whether the top rungs are retuned so one empty stays one rank there too.

## Not planned

- The plant, a branch rig, illustration packs, Rive, Lottie, 3D.
- A built-in habit preset; the private case is never shipped.
- Accounts, cloud sync, analytics, ads, notifications, widgets.
- Daily check-in, advice, coaching, or a medical claim.
- Google Play.
