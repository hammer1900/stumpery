# Stumpery — agent instructions

Cross-app rules (push consent, secrets, public-repo privacy, store process) are
in `../AGENTS.md`. They are not repeated here.

## Identity

- A quiet Android record of a habit you are stepping away from: one plant with
  user-named branches, slips that cut a branch into a herbarium, and a plant that
  dies when it has no living branches left.
- Package id: `io.github.hammer1900.stumpery`. **Provisional.** The display name
  is also provisional; both are fixed before the first release.
- Repo: <https://github.com/hammer1900/stumpery> (not created yet) ·
  GPL-3.0-or-later · minSdk 26, compile/target SDK 36.
- No version yet. First release will be `0.1.0`, tag `v0.1.0`.

## Status

Pre-code. Documents and decisions only, 2026-12-05. Detail and open decisions:
[`docs/state.md`](docs/state.md).

## Build and verify

- Not scaffolded. When it is: JDK 17, Android SDK platform 36,
  `./gradlew testDebugUnitTest assembleDebug`.
- Green means the JVM tests pass. The pure record model and plant geometry are
  JVM-testable; nothing needs a device for them.
- No device-only surface is planned in v1.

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

Nothing yet. Planned shape:

- `record/` — event log, replay, derived plant state.
- `plant/` — pure geometry and stage rules.
- `ui/` — Compose screens and theme.

## Known traps

- Store the chosen `LocalDate`, never derive the date from an instant. Travel and
  timezone changes must not re-date history. No `systemDefault()` in the core.
- `allowBackup` defaults to true. Set it false and ship both
  `backup_rules.xml` and `data_extraction_rules.xml`; one flag is not enough on
  Android 12+.
- "No network" is a claim about the merged manifest, not the source manifest.
  Add a build check that fails on `INTERNET`.
- Do not copy chatsweep's Gradle `9.0-milestone-1`. Pin stable Gradle/AGP/Kotlin.
- The public repository is generic. Do not put the private motivating case in
  docs, fixtures, tests or commit messages. Keep it out of the repository.
- The plant is staged, not proportional. Exactness lives in the herbarium and
  the per-branch day counts.
- Branch names and slip definitions are snapshotted into specimens. Renaming a
  branch must not relabel the past.
- A cut branch is not alive until its shoot returns after seven held days. The
  plant dies the moment no branch is alive; a one-branch plant therefore dies on
  its first slip. Say so during onboarding.
- The name and package id are provisional until the first release.

## Do not

- No network permission, analytics, ads, notifications, accounts, or new
  permissions without asking.
- No daily check-in, nudge, badge, streak hero, or advice. Silence is neutral.
- No medical or efficacy claims. The app records; it does not treat or cure.
- No real personal data in screenshots, fixtures, or tests.
- No private-case naming in the public repository.
- Do not generate or export a release key without asking.
