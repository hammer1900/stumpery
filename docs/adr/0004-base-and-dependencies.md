# Base and dependencies

Status: accepted 2026-12-05. **Amended by ADR 0006** (multiple vessels, variable
tanks, schema v2) and **ADR 0007** (native chrome, five Home goldens, previews,
interim device pass). The base/dependency decisions still apply.

## Context

Stumpery needs a Gradle/Compose scaffold, CI, static analysis and a JVM test
setup, but it does not need a full application. The surveyed habit apps are
built around one counter and carry check-ins, scores, notifications, Room and
often network code. Forking one would mean deleting most of its unique mass.
The app is five screens and a pure Kotlin core.

The survey is in [`docs/repos.md`](../repos.md).

## Decision

### Base

- Fork **[cortinico/kotlin-android-template](https://github.com/cortinico/kotlin-android-template)**
  (MIT) at the commit current on 2026-12-05. Record the commit hash when the fork
  is made.
- Trim it to one `app` module: remove the library module, Maven publishing,
  binary-compatibility checks, appcompat/constraintlayout and the sample code.
- Keep the version catalog, detekt/ktlint, JVM test setup and the pre-merge CI
  workflow.
- Set minSdk 26, compile/target SDK 36, the provisional application id and
  `allowBackup="false"`.
- Retain the template's MIT licence notice in a third-party notice file. The app
  remains GPL-3.0-or-later; the MIT code keeps its own terms.

### Dependencies

- **Runtime: `kotlinx-serialization-json` only.** It is Apache-2.0 and the codec
  the JSONL log needs.
- **Test: JUnit 4.13.2 (AGP default) or JUnit 5.** `kotest-property` is optional
  and test-only. The test licences do not ship in the APK.
- **Test: Paparazzi (Apache-2.0, test-only)** for visual snapshots of the real
  Compose screens. It is not a runtime dependency and never ships.
- No Room, Okio, `kotlinx-datetime`, Hilt, Ktor, Firebase, analytics or ads. Each
  was considered and is either unnecessary at minSdk 26 or contradicts the brief.

### Written here

- `EventLogFile` — atomic whole-file write and truncated-tail repair.
- `EventCodec` — envelope plus per-kind payload, version handling.
- `Replay` — pure `(date, seq)` ordering into derived state.
- `VesselGeometry` — pure Kotlin tanks, average, fill and glow.
- The Compose Canvas layer.
- `ManifestGate` — the merged-manifest check.

### Build gate

- Read the merged manifest through AGP's `SingleArtifact.MERGED_MANIFEST`.
- Fail on `INTERNET` in `uses-permission` or `uses-permission-sdk-23`.
- Fail if `application@allowBackup` is absent or not `"false"`.
- Check that `backup_rules.xml` and `data_extraction_rules.xml` are present and
  exclude the root and `file` domains.
- Wire it to `check` and `assemble` per variant, never `preBuild`.
- Unit-test the pure checker with fixtures; prove the wiring with
  `./gradlew :app:checkMergedManifestDebug` and `:app:assembleDebug`.

### Determinism

- The vessel geometry is a pure function of `VesselView`; no RNG in v1. If jitter
  is ever added, use a fixed in-module generator with a recorded algorithm, not
  `kotlin.random.Random(seed)`.

### Visual verification

- Compose `@Preview` for every screen state, at 320 and 360 dp, light and dark,
  font scale 1.0 and 2.0.
- Paparazzi goldens for **Home only in v1**: 360/light/font 1; 320/dark/font 2;
  split one-empty; all-empty. Chronicle goldens are deferred.
- One device screenshot pass before a release. Paparazzi is LayoutLib, not the
  phone.
- The vessel is the visual risk, so the Home screen is rendered before the rank
  model grows beyond a fake `VesselView`.
- Check Paparazzi's AGP/Compose compatibility at fork time. If it lags, use
  Roborazzi or one device screenshot; do not downgrade the app.

## Alternatives rejected

- **A full app as the base (Now in Android, Fossify, Loop).** The unwanted
  architecture and dependencies outweigh what we would keep, and the test/release
  conventions are tuned for a much larger surface.
- **Android Studio Empty Compose Activity alone.** Fewer removals, but no CI,
  lint or test setup; the template is a morning's subtraction.
- **Fossify Commons.** It re-creates the dependency weight ADR 0003 rejects and
  has no tests.
- **Room.** Adds KSP, schema export and Android coupling to a model that is a pure
  function of a small log.
- **Okio.** At minSdk 26 it wraps the `java.nio` call we can write, and does not
  fsync.
- **`kotlinx-datetime`.** `java.time` is available at API 26.
- **`jsonl-serialization`.** Alpha, obsolete API, no tests, no atomic write.

## Consequences

- The codebase starts small and we own the record and the drawing.
- The template's extras must be removed once, deliberately; no architecture is
  inherited by accident.
- A third-party notice file is required from the first commit that contains
  template code. The app's `LICENSE` alone does not satisfy the template's MIT
  terms.
- The launcher icon and the 512 px store icon are separate assets, even though
  there is no illustration pipeline.
- One extra Gradle plugin (serialization) and one runtime library.
- The merged-manifest gate is ours; no surveyed template has it.
- The template and dependency versions are pinned at fork time and recorded, so a
  future rebuild is reproducible.
