# Stumpery — agent instructions

Cross-app rules (push consent, secrets, public-repo privacy, store process) are
in `../AGENTS.md`. They are not repeated here.

## Identity

- A quiet Android record of a habit you are stepping away from: one vessel with
  one or three tanks, a title that is the average of the tanks, and a fall that
  empties one tank and takes the title with it.
- Package id: `io.github.hammer1900.stumpery`. **Provisional.** The display name
  is also provisional; both are fixed before the first release.
- Repo: <https://github.com/hammer1900/stumpery> (not created yet) ·
  GPL-3.0-or-later · minSdk 26, compile/target SDK 36.
- Version `0.1.0` (versionCode 1) in the build, unreleased. First tag will be
  `v0.1.0`.

## Status

First slice implemented 2026-12-05: Gradle scaffold, event log, codec, replay,
rank, vessel geometry, Home and four goldens, Setup and the slip/fall flow.
Chronicle, About/export/delete UI, the device pass and the release path are not
built. Detail and open decisions: [`docs/state.md`](docs/state.md).

## Build and verify

- Base: `cortinico/kotlin-android-template` (MIT), pinned at fork time and
  trimmed to one `app` module. Retain the MIT notice. Decision: ADR 0004.
- One runtime dependency: `kotlinx-serialization-json`. Do not add another
  without asking.
- When scaffolded: JDK 17, Android SDK platform 36,
  `./gradlew testDebugUnitTest assembleDebug`.
- Full local gate: `./gradlew check assembleDebug verifyPaparazziDebug`.
- Visual checks: `./gradlew recordPaparazziDebug` to write goldens,
  `verifyPaparazziDebug` in CI. Paparazzi covers **Home only**, four goldens. It
  is test-only and never ships.
- Green means the JVM tests in [`docs/testing.md`](docs/testing.md) pass and the
  Home goldens match. The rank model and vessel geometry are JVM-testable;
  nothing needs a device for them.
- The merged-manifest gate runs on `check` and `assemble`.

## Signing

- Planned keystore: `~/.android/stumpery.jks`. Secrets:
  `~/.android/stumpery-signing.properties` (chmod 600, keys `storeFile`,
  `storePassword`, `keyAlias`, `keyPassword`).
- The build reads the properties file only if it exists; without it the release
  variant is unsigned. That is what F-Droid wants.
- Not created yet. Never generate, replace or export a release key without
  asking.

## Release

1. Bump `versionCode` and `versionName` together in `app/build.gradle.kts`.
2. Tag one tag by name; never `git push --tags`:

   ```sh
   git tag -a vX.Y.Z -m "Stumpery X.Y.Z"
   git push origin vX.Y.Z
   ```

3. Create the release with the APK attached:

   ```sh
   gh release create vX.Y.Z app/build/outputs/apk/release/stumpery-vX.Y.Z-release.apk \
     --repo hammer1900/stumpery --title "Stumpery X.Y.Z" --notes-file <notes>
   ```

This is a greenfield app, so tags carry no app prefix. A pushed tag or release
is immutable.

## Store channels

- **GitHub releases:** planned.
- **Orion:** planned; `releaseKeyword` is `"apk"`. Process and JSON template:
  `../store-submission.md`.
- **F-Droid:** metadata from day one, application after the repository has a
  public history. Do not promise a date.
- **Google Play:** not planned.

## Code map

- `record/` — `Event`/`EventData`, the `Rank` ladder table, `EventCodec`,
  `EventLogFile`, `Replay`, `RecordRepository`, `UndoWindow`.
- `vessel/` — pure `VesselGeometry` and the accessible summary.
- `ui/` — theme, crest, vessel canvas, Home, Setup, the slip and fall dialogs,
  read-only/corrupt notices, the app shell.
- `buildSrc/` — the merged-manifest checker and gate task.
- `app/src/test/snapshots/images/` — the four Home goldens.

## Known traps

- Store the chosen `LocalDate`, never derive the date from an instant. Travel and
  timezone changes must not re-date history. No `systemDefault()` in the core.
- The write protocol is a temp file in the same directory, `FileChannel.force(true)`,
  then `Files.move(..., ATOMIC_MOVE, REPLACE_EXISTING)`. Do not copy chatsweep's
  `DecisionStore` copy fallback; it truncates the target.
- An unknown schema version is read-only. Never replay the part you understand
  and show a partial vessel.
- Rank = the highest rung whose threshold is at or below `floor(mean(tanks))`. It
  is derived from the log, never stored as a streak.
- One empty tank at a gate costs one rank **only in split mode, with equal tanks,
  from peasant through knight**. Uneven tanks can fall further; the fall screen
  shows the actual before/after mean.
- Two empty tanks at knight average 10, which is freeman: three ranks, not two.
  This is accepted; do not "fix" it without asking.
- All tanks empty is prisoner. The floor clamps; no debt, scar, cooldown or
  hidden counter.
- **Split is the default. Together is a cliff** and needs an explicit
  confirmation at setup. State both plainly.
- A slip on an already-empty tank is logged, moves no rank and opens no fall
  screen.
- The title is derived; the chronicle is derived at each slip date. A late slip
  recomputes it, an undo removes the slip. Do not store a rank or a streak.
- Day count: the anchor day is 0; the next day is 1. A slip on the anchor day
  held 0.
- Champion fill is 1. Promotion resets the new rung to 0; each rung starts dark.
- Setup is exactly once; tank ids are 0..2; mode is immutable; no rank, title,
  streak, fill or glow field is ever encoded.
- No built-in habit preset. The user types the tank names; the private case is
  never shipped in the public source.
- Export is a file, not a backup: v1 has no import. The copy says so.
- A future-schema log is read-only: recording disabled, export and delete still
  work; delete must work from a read-only file.
- The vessel is Compose geometry, not an asset. No plant, branch rig, Rive or
  Lottie.
- `allowBackup` defaults to true. Set it false and ship both
  `backup_rules.xml` and `data_extraction_rules.xml`; one flag is not enough on
  Android 12+.
- "No network" is a claim about the merged manifest, not the source manifest.
  Add a build check that fails on `INTERNET`.
- Do not copy chatsweep's Gradle `9.0-milestone-1`. Pin stable Gradle/AGP/Kotlin.
- Copy code only from MIT, Apache-2.0, BSD or GPL-3.0-or-later, and keep the
  notice. GPL-3.0-only code and NC assets are reading material.
- Paparazzi renders through LayoutLib, not the device. Keep one device screenshot
  pass; a green golden is not proof of what the phone shows.
- Paparazzi is test-only. If it lags the AGP/Compose versions, switch to
  Roborazzi; do not downgrade the app to satisfy the test tool. It is pinned at
  `2.0.0-alpha05.1` to match AGP 8.13.2; upgrade them together.
- The merged manifest carries AndroidX's signature-level
  `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`. It is not a runtime permission and
  not a network path. The gate forbids `INTERNET`; it does not claim zero
  permissions.
- The launcher icons live in `mipmap-anydpi` because minSdk is 26; a `-v26`
  folder is flagged as obsolete.
- The signing properties are read only if the file exists; a malformed file
  fails the build rather than producing an unsigned release by accident.
- The public repository is generic. Do not put the private motivating case in
  docs, fixtures, tests or commit messages. Keep it out of the repository.
- The name and package id are provisional until the first release.

## Do not

- No network permission, analytics, ads, notifications, accounts, or new
  permissions without asking.
- No runtime dependency beyond `kotlinx-serialization-json` without asking.
- No plant, illustration pack, branch rig, Rive, Lottie or 3D pipeline.
- No debt, scar, cooldown or hidden rank penalty at the floor.
- No daily check-in, nudge, badge, streak hero, or advice. Silence is neutral.
- No medical or efficacy claims. The app reflects a record and a title; it does
  not treat, cure, or prescribe.
- No real personal data in screenshots, fixtures, or tests.
- No private-case naming in the public repository.
- Do not generate or export a release key without asking.
