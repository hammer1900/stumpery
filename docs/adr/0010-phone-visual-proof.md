# Phone-only visual proof

Status: accepted 2026-12-06. Retires Paparazzi and the five stored goldens from
ADR 0004, 0007, 0008 and 0009. The visual design, the rank model and the storage
rules do not change.

## Context

Paparazzi's LayoutLib output did not match the phone closely enough; every
visual decision still needed a live device check, and the tool required a JDK 21
runtime while the app and CI target JDK 17. The user dropped it.

## Decision

- Remove the Paparazzi plugin, its test dependency, `HomeScreenshotTest` and the
  five stored snapshots.
- `./gradlew check assembleDebug` is the gate. CI runs on JDK 17 with no visual
  step.
- The five Home states are a manual phone matrix: 360×800 light knight, 320×640
  dark 200% banneret, split one-empty squire, all-empty prisoner, champion.
- IDE `@Preview` remains for layout exploration; it is not a gate.
- Visual regressions are caught by the device pass. There is no image-diff
  regression and no stored screenshot truth.

## Consequences

- The suite is 106 JVM tests plus the 7 `buildSrc` gate tests.
- CI no longer needs JDK 21 or a Paparazzi task.
- The phone pass must cover window insets, system bars, dialogs, 320dp/200%,
  TalkBack and the API 35/36 edge-to-edge check.
- The five states remain the review matrix; their names do not change.
