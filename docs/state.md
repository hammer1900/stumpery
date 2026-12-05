# Stumpery — state

Last verified 2026-12-05. This is the public resumption point; private details
stay out of this repository.

## What it is

A quiet Android record of a habit you are stepping away from. One plant with one
to five user-named branches; a slip cuts a branch into a herbarium; a cut branch
regrows after seven held days; a plant with no living branch dies. No daily
check-in, no network, no account.

## Status

**Pre-code.** Documents and decisions only. There is no Gradle build, no Kotlin,
no manifest and no APK.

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
- `docs/adr/0001-record-model.md` — one plant, branches, events, death, growth.
- `docs/adr/0002-plant-rendering.md` — staged plant from pure geometry.
- `docs/adr/0003-storage-and-privacy.md` — JSONL, no backup, no network.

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
- **Name check:** Stumpery has no Android app on Play or F-Droid as of
  2026-12-05. The final name and package are decided before the first release.

## Not started

- Git remote (the local repository is the only copy for now).
- Gradle scaffold and dependencies.
- Signing key (`~/.android/stumpery.jks`); do not create without asking.
- Orion submission; F-Droid metadata; screenshots.
- Any device check.

## Next

1. Confirm or replace the working name; then freeze the package id.
2. Scaffold the Gradle project with stable pins (not ChatSweep's
   `9.0-milestone-1`), no `INTERNET`, `allowBackup="false"` and both rule files.
3. Build the record model first: event log, replay, death, feed, stages, with the
   JVM tests listed in the grill report (replay order, late entry, death
   absorbing, day convention, DST/travel, bounds, idempotence, rename, growth,
   persistence repair, migration, manifest gate).
4. Then `PlantGeometry` and the five-stage drawing.
5. Then the Compose screens in the order of the brief.
6. Export last, before the first release.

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
