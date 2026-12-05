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

**First slice implemented.** The Gradle scaffold, the event log, replay, the
rank model, the vessel geometry, Home and the four Home goldens are in place.
The app can set up a vessel and record a slip, show the fall and undo it for
sixty seconds. The chronicle, About/export/delete UI, the device pass and the
release path are not built.

| | |
|---|---|
| Working name | Stumpery (not final) |
| Package id | `io.github.hammer1900.stumpery` (provisional) |
| Licence | GPL-3.0-or-later |
| minSdk / target / compile | 26 / 36 / 36 |
| Version | `0.1.0`, versionCode 1, unreleased; first tag planned `v0.1.0` |
| Base | `cortinico/kotlin-android-template` @ `8270dd1bef0c7a546bd1700d6cb5fca5cadd72d2` |
| Tests | 77 JVM tests, 4 Paparazzi goldens; 7 buildSrc gate tests |

## What exists

- Gradle 8.14.7, AGP 8.13.2, Kotlin 2.5.0, Compose BOM 2025.12.01, JDK 17
  target. One `app` module. The template's version catalog, detekt/ktlint, JVM
  tests and CI are kept; the library modules, publishing and sample code are
  gone. The MIT notice is in [`THIRD_PARTY_NOTICES.md`](../THIRD_PARTY_NOTICES.md).
- One runtime third-party dependency: `kotlinx-serialization-json` 1.13.0.
  Paparazzi 2.0.0-alpha05.1 is test-only and matched to AGP 8.13.2.
- `record/`: `Event`/`EventData`, `Mode`, the `Rank` ladder table, `EventCodec`,
  `EventLogFile`, `Replay`, `RecordRepository`, `UndoWindow`.
- `vessel/`: pure `VesselGeometry`, the tank/average/glow fractions and the
  accessible summary. `ui/`: theme, crest, vessel canvas, Home, Setup, the slip
  and fall dialogs, read-only/corrupt notices, the app shell.
- The write protocol is a temp file in the same directory, `FileChannel.force`,
  then `Files.move(ATOMIC_MOVE, REPLACE_EXISTING)`. A truncated tail is
  discarded; a malformed middle line fails with its line number; a newer schema
  is read-only; unknown kinds are preserved verbatim.
- `allowBackup="false"` with both `backup_rules.xml` and
  `data_extraction_rules.xml`; no `INTERNET`; the merged-manifest gate runs on
  `check` and on each variant's `assemble`.
- Four goldens under `app/src/test/snapshots/images`: 360/light/font 1,
  320/dark/font 2, split one-empty, all-empty.

## The rule

`rank = highest rung whose threshold is ≤ floor(mean(tanks))`

Ladder: prisoner 0, peasant 3, freeman 7, soldier 12, squire 20, knight 30,
banneret 45, champion 60. A slip empties one tank. All empty is prisoner. The
floor clamps; the lost days are recorded, not stored as a penalty.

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
- **The title is a motivational frame**, not a method or treatment.
- **No built-in preset.** The user names the tanks; the private case is not
  shipped.
- **The public repository is generic.** The motivating case stays private.
- **v1 is the first schema.** A v0 or future file fails closed; a migration hook
  exists for a later v2.
- **The merged manifest carries AndroidX's signature-level
  `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`.** It is not a runtime permission
  and is not a network path. The gate forbids `INTERNET`; it does not pretend
  the manifest has zero permissions.

## Not started

- **Chronicle.** The model derives it; the screen is not built.
- **About / settings.** Export (a file, not a backup; no import in v1),
  delete-everything with a typed confirmation and a working read-only path,
  crisis resources, privacy, licence, version.
- **Device pass.** Paparazzi is LayoutLib; no phone has rendered this yet.
- **Release signing.** `~/.android/stumpery.jks` does not exist. Do not create
  without asking.
- **Git remote.** The local repository is the only copy for now.
- **Orion / F-Droid metadata and screenshots.**
- **Import, encryption, app lock.**

## Next

1. Build the chronicle screen from `ReplayResult.slips`; keep it a record, not a
   scoreboard.
2. Build About: export the log file, delete everything (typed confirmation;
   must work on a read-only future file), crisis link, privacy, licence,
   version.
3. Run one device screenshot pass against the four Home states.
4. Freeze the name and package id, create the signing key, then prepare the
   `0.1.0` release, Orion submission and F-Droid metadata.

## Open decisions

- Final rank names, the tone review and the top of the ladder.
- The exact fall and floor copy; the uneven-tank wording.
- The crisis-resource link and its locale.
- Whether the top rungs are retuned so one empty stays one rank there too.

## Not planned

- The plant, a branch rig, illustration packs, Rive, Lottie, 3D.
- A built-in habit preset; the private case is never shipped.
- Accounts, cloud sync, analytics, ads, notifications, widgets.
- Daily check-in, advice, coaching, or a medical claim.
- Google Play.
