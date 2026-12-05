# Test plan — v1

Pre-code. Every test below runs on the JVM; v1 has no device-only behaviour. Use
JUnit 4.13.2 (the AGP default; EPL-1.0, test-only) or JUnit 5, and real
`@TempDir` directories. `kotest-property` (Apache-2.0) is optional and test-only.
No Jimfs: it cannot model a real power loss.

## Rank and record

1. Replay order: insertion order, reverse order and a seeded shuffle produce
   identical tanks, rank and fill.
2. Late entry: a slip dated day 3 but recorded after day 10 equals the same log
   written in order.
3. Rank formula: `floor(mean(tanks))`, highest threshold at or below it. 13.3 is
   13, which is soldier (12), not squire.
4. One empty at a gate costs one rank: knight 30 → 20 squire; squire 20 → 13.3
   soldier; soldier 12 → 8 freeman; freeman 7 → 4.7 peasant; peasant 3 → 2
   prisoner.
5. Two empty at knight: 10 → freeman, three ranks. This is accepted and pinned.
6. All tanks empty: 0 → prisoner.
7. Peasant floor: two empty average 1 → prisoner; three average 0 → prisoner.
   The rank clamps. No debt, scar, cooldown or hidden counter appears in replay.
8. A slip on an already-empty tank changes no rank and no fill; it is logged and
   the screen says the tank was already dark.
9. Combined mode: one tank, one slip → prisoner. Split mode: one empty leaves the
   other tanks' days intact.
10. Day convention: a tank started 2026-01-01 and slipped on 2026-01-02 held one
    day; a same-day slip held zero.
11. DST and travel: a New York spring-forward span and a Tokyo log read in Los
    Angeles give identical `LocalDate`s and days. Fixed `Clock`/`ZoneId`.
12. Bounds: a future date, a date before setup, an unknown tank and a slip in the
    wrong mode are rejected.
13. Idempotence: the same event id twice, and a double-confirmed slip, produce one
    empty tank.
14. Undo at 59, 60 and 61 seconds with an injected clock; the rank and fill are
    restored exactly, and the `slipUndone` line survives.
15. Chronicle: every slip records the tank, the date, the days lost and the rank
    before and after. A late slip recomputes the chronicle.
16. The ladder is a table. Changing a threshold changes one table; the rank
    formula and the vessel code do not move.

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

## Vessel geometry

1. Same `VesselView` → identical floats, across runs and replays.
2. One and three tanks at 320 dp, at 200% font; nothing clips and no content
   hides behind a fixed bar.
3. Fill and glow: 0, 0.25, 0.5, 0.9 and 1 map monotonically; no NaN, no negative
   values.
4. Rank fill: 0 at the gate, 1 at the next, clamped outside. A rank at 20 with a
   mean of 20 is empty; at 29.9 it is nearly full.
5. An empty tank is drawn dark; a full tank is lit. State is not carried by colour
   alone; the text list has the tank name, days and rank.
6. The accessible text list is present and complete for one and three tanks.
7. Together and split layouts both render the mean line and the rank.

## Manifest gate

Five XML fixtures: clean; `INTERNET` in `uses-permission`; `INTERNET` in
`uses-permission-sdk-23`; missing `allowBackup`; `allowBackup="true"`.

Prove the wiring separately: `./gradlew :app:checkMergedManifestDebug` fails the
bad fixtures and passes the clean one, and `:app:assembleDebug` includes the task.
Do not use `preBuild`; it creates a cycle with `processManifest`.

## Visual snapshots (Paparazzi)

Paparazzi (Apache-2.0, test-only) renders Compose on the JVM through LayoutLib.
It is the first place a real screen is seen, not the HTML mockup.

- Snapshot the real `Home` and `Chronicle` composables with the real theme.
- Matrix: 320×640 and 360×800; light and dark; font scale 1.0 and 2.0.
- Vessel states: prisoner at 0%; peasant at 2/3; squire with one tank empty;
  knight at 90%; all tanks empty; together and split.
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
