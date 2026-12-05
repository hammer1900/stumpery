# Stumpery — state

Last verified 2026-12-05. This is the public resumption point; private details
stay out of this repository.

## What it is

A quiet Android record of a habit you are stepping away from. One plant with one
to five user-named branches; a slip cuts a branch into a herbarium; a cut branch
regrows after seven held days; a plant with no living branch dies. No daily
check-in, no network, no account.

## Status

**Pre-code.** Documentation is complete as of 2026-12-05; implementation starts
2026-12-06. There is no Gradle build, no Kotlin, no manifest and no APK.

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
- `GLOSSARY.md` — the vocabulary the code and tests must use.
- `docs/brief.md` — reconciled v1 scope, screens, acceptance.
- `docs/repos.md` — the 2026-12-05 repository survey and what to take.
- `docs/testing.md` — the v1 JVM test plan.
- `docs/adr/0001-record-model.md` — one plant, branches, events, death, growth.
- `docs/adr/0002-plant-rendering.md` — staged plant from pure geometry.
- `docs/adr/0003-storage-and-privacy.md` — JSONL, no backup, no network.
- `docs/adr/0004-base-and-dependencies.md` — template, one dependency, gate.

## Base and dependencies

- Fork `cortinico/kotlin-android-template` (MIT) at a pinned commit and trim it to
  one `app` module. Keep the version catalog, detekt/ktlint, JVM tests and CI.
  Retain the MIT notice.
- Runtime dependency: `kotlinx-serialization-json` only. No Room, Okio,
  `kotlinx-datetime`, Hilt, Ktor or Firebase.
- Test-only: JUnit and Paparazzi (Apache-2.0) for visual snapshots. Neither
  ships.
- Written here: `EventLogFile`, `EventCodec`, `Replay`, `PlantGeometry`, the
  Canvas layer and the merged-manifest gate.
- Full survey and licence notes: `docs/repos.md`; decision: ADR 0004.

## Decisions worth knowing

- The plant is **staged**, not proportional. Exactness lives in the branch list
  and the herbarium.
- **Death is terminal** after the undo window, and planting is explicit. No
  auto-replant.
- **No daily check-in.** Silence is neutral; the app never infers a slip.
- **Follow-up notes never cut.** They are annotations in the user's words.
- **One-branch plants die on the first slip.** Onboarding must say so.
- **The public repository is generic.** The motivating case stays private; do
  not put it in docs, fixtures, tests or commits.
- **No full app base.** One MIT template, one runtime dependency; the core is
  ours. A full habit app carries the opposite model and too much to delete.
- **Name check:** Stumpery has no Android app on Play or F-Droid as of
  2026-12-05. The final name and package are decided before the first release.

## Not started

- Git remote (the local repository is the only copy for now).
- Gradle scaffold and dependencies.
- Signing key (`~/.android/stumpery.jks`); do not create without asking.
- Orion submission; F-Droid metadata; screenshots.
- Any device check.

## Next

Implementation starts 2026-12-06.

1. Fork or copy the template at a pinned commit; record the commit; keep the MIT
   notice; trim to one `app` module.
2. Set minSdk 26, the provisional application id, `allowBackup="false"`, both
   exclusion rule files, no `INTERNET`, and the merged-manifest gate.
3. Add the serialization plugin and `kotlinx-serialization-json`.
4. Build the record model first: event log, replay, death, feed, stages. Follow
   `docs/testing.md`; the pure model is the gate for everything else.
5. Render one real `Home` with a fake `PlantView`, add the preview matrix and
   Paparazzi goldens. This is the first honest look at the app.
6. Then `PlantGeometry` and the five-stage drawing (SplitMix64).
7. Then the Compose screens in the order of the brief.
8. Export last, before the first release. Freeze the name and package id before
   the first install.

## Open decisions

- Long-term correction of a mis-dated slip.
- Removing a branch without deleting the plant.
- Deleting one archived plant.
- Stage thresholds and the seven-day shoot.
- Import, encrypted export, app lock.
- Crisis-resource link and locale.

## Not planned

- Accounts, cloud sync, analytics, ads, notifications, widgets.
- Google Play.
- Advising, coaching, or claiming a method.
