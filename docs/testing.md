# Test plan — v1

Pre-code. Every test below runs on the JVM; v1 has no device-only behaviour.
Use JUnit 4.13.2 (the AGP default; EPL-1.0, test-only) or JUnit 5, and real
`@TempDir` directories. `kotest-property` (Apache-2.0) is optional and test-only.
No Jimfs: it cannot model a real power loss.

## Record model

1. Replay order: insertion order, reverse order and a seeded shuffle produce
   identical state.
2. Late entry: a slip dated day 3 but recorded after day 10 equals the same log
   written in order.
3. Death is absorbing: a branch-add, slip or follow-up dated after death does not
   revive the plant; the death date is the latest cut.
4. Day convention: created 2026-01-01, cut 2026-01-02 = 1 day; same-day cut = 0.
5. DST and travel: a New York spring-forward span and a Tokyo log read in Los
   Angeles give identical `LocalDate`s and days held. Fixed `Clock`/`ZoneId`.
6. Bounds: a slip before the branch existed, or a future date, is rejected.
7. Idempotence: the same event id twice, and a double-confirmed slip, produce one
   cut.
8. Follow-ups: notes never cut; N notes do not change the plant.
9. Rename: a specimen label does not change after a later branch rename.
10. Growth: monotone in days, bounded for a ten-year log, no NaN or negative
    values; six days after a cut is not alive, seven is.
11. One-branch death: the first slip kills the plant; a golden fixture.
12. Undo at 59, 60 and 61 seconds with an injected clock; an undo revives a plant
    the slip killed.

## Storage

1. Encode → parse → encode is byte-identical.
2. Truncated tail: cut a five-event fixture at every byte offset; no throw, the
   complete prefix survives.
3. Malformed middle line: fails closed with a line number.
4. Unknown kind: ignored by replay, preserved byte-for-byte on rewrite.
5. Future `v`: every append throws and the file bytes are unchanged.
6. Old `v`: migrated on read and written as the current version.
7. Unicode, newlines, CRLF and a BOM: still one event per line.
8. Injected write or move failure: the old file is intact and the temp is removed.
9. Empty file and absent file.
10. Missing final newline.
11. A v1 golden fixture loads and re-derives after the schema changes.

## Plant geometry

1. Same `PlantView` → identical floats, across runs and replays.
2. Bounds at 320 dp with one to five branches at 200% font.
3. No NaN, no negative lengths, every branch inside the box.
4. Every state: live, recovering (1–6 days), shoot (7), cut stump, dead plant.
5. Stage mapping is monotone in feed; changing a stage threshold changes one
   table, not the geometry code.
6. The text list is present and complete regardless of the drawing.

## Manifest gate

Five XML fixtures: clean; `INTERNET` in `uses-permission`; `INTERNET` in
`uses-permission-sdk-23`; missing `allowBackup`; `allowBackup="true"`.

Prove the wiring separately: `./gradlew :app:checkMergedManifestDebug` fails the
bad fixtures and passes the clean one, and `:app:assembleDebug` includes the task.
Do not use `preBuild`; it creates a cycle with `processManifest`.

## Visual snapshots (Paparazzi)

Paparazzi (Apache-2.0, test-only) renders Compose on the JVM through LayoutLib. It
is the first place a real screen is seen, not the HTML mockup.

- Snapshot the real `Home` and `Herbarium` composables with the real theme.
- Matrix: 320×640 and 360×800; light and dark; font scale 1.0 and 2.0.
- Plant states: one live branch; three live with one cut; recovering at 1, 6 and
  7 days; a dead plant.
- Record with `./gradlew recordPaparazziDebug`; verify in CI with
  `verifyPaparazziDebug`.
- Review the goldens by eye. A diff is a question, not a failure.
- Limits: single frame, no interaction, LayoutLib rather than the device
  renderer. Keep one device screenshot pass at the end.
- If Paparazzi lags the AGP/Compose versions, move to Roborazzi. Do not downgrade
  the app to satisfy the test tool.

## Not covered by JVM

- `Canvas` paint output, colour and visual quality: a manual check on the test
  phone once the APK exists.
- Storage Access Framework export: an instrumentation check later; the file
  format is already covered by the codec tests.
