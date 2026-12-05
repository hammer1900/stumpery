# Test plan — v1

Every test below runs on the JVM; v1 has no device-only behaviour. Use JUnit
4.13.2 (the AGP default; EPL-1.0, test-only) or JUnit 5, and real `@TempDir`
directories. `kotest-property` (Apache-2.0) is optional and test-only. No Jimfs:
it cannot model a real power loss.

## Status

Implemented in the first slice: the rank and record tests 1–24 (the fall-screen
assertions are model-level: `alreadyDark` and the before/after means), storage
1–5 and 7–11, all vessel geometry checks, the five manifest fixtures and the
four Home goldens. Deferred: storage 6 (there is no schema older than v1 yet),
the Storage Access Framework export sheet, the delete UI, and the one device
pass.

## Rank and record

1. Replay order: insertion order, reverse order and a seeded shuffle produce
   identical tanks, rank and fill.
2. Late entry: a slip dated day 3 but recorded after day 10 equals the same log
   written in order.
3. Rank formula: the highest threshold at or below `mean(tanks)`; 13.3 is soldier
   (12), not squire. The floor does not change the rank for integer thresholds.
4. One empty at a gate, split and equal tanks: knight 30 → 20 squire; squire 20 →
   13 soldier; soldier 12 → 8 freeman; freeman 7 → 4 peasant; peasant 3 → 2
   prisoner.
5. Uneven tanks: 45/10/10 is squire (21.67); slipping the 45 is peasant (6.67),
   three ranks. 30/30/1 is squire (20.33); slipping a 30 is freeman (10.33), two
   ranks. 45/45/10 is knight (33.3); slipping a 45 is soldier (18.3), two ranks;
   slipping the 10 is knight (30), zero.
6. Two empty at knight: 10 → freeman, three ranks. Pinned.
7. All tanks empty: 0 → prisoner.
8. Peasant floor: two empty average 1 → prisoner; three average 0 → prisoner.
   The rank clamps. No debt, scar, cooldown or hidden counter appears in replay.
9. A slip on an already-dark tank changes no rank and no fill; it is logged, shows
   “already dark”, and opens no fall screen.
10. Together: one tank, one slip → prisoner. Split: one empty leaves the other
    tanks' days intact.
11. Day convention: anchor day 0; the next day 1; a slip on the anchor day 0.
12. Backdated slip: a slip dated day 3 but entered on day 10 is evaluated at day
    3. The rank before and after, the days lost and the chronicle entry all use
    day 3. “Now” only appears on Home.
13. Absence: thirty clean days raise the rank on open. A backward clock clamps
    days at 0 and can lower the displayed rank; no last-seen state is stored.
14. A future date is rejected at entry; replay clamps a corrupt future date.
15. DST and travel: a New York spring-forward span and a Tokyo log read in Los
    Angeles give identical `LocalDate`s and days. Fixed `Clock`/`ZoneId`.
16. Bounds: a date before setup, an unknown tank, a slip in the wrong mode, a
    second setup, zero/two/four tanks, duplicate tank ids and a mode change are
    rejected.
17. Idempotence: the same event id twice, and a double-confirmed slip, produce one
    empty tank.
18. Undo at 59, 60 and 61 seconds with an injected clock; the rank and fill are
    restored exactly. The window survives process death through the persisted
    slip `ts`; an undone slip disappears from the chronicle.
19. Chronicle: derived at each slip date; a late slip recomputes it; same-day
    slips are ordered by `(date, seq)` and each entry is shown; the final state is
    the same.
20. Champion: 60 with one empty is 40, knight (two ranks); 45 with one empty is
    30, knight (one). Champion fill is 1. Promotion resets the new rung to 0.
21. Read-only: a future `v` loads read-only, recording is disabled, export and
    delete still work; delete from a read-only file leaves the next launch in
    Setup with a new vessel.
22. Rename: ids are immutable, names are cosmetic and current-only, duplicates
    are allowed with an ordinal, and a rename never changes the rank.
23. No rank, title, streak, fill or glow field is ever encoded.
24. The ladder is one table. Changing a threshold changes that table and nothing
    in the rank formula or vessel code.

## Storage

1. Encode → parse → encode is byte-identical.
2. Truncated tail: cut a five-event fixture at every byte offset; no throw, the
   complete prefix survives.
3. Malformed middle line: fails closed with a line number.
4. Unknown kind: ignored by replay, preserved byte-for-byte on rewrite.
5. Future `v`: every append throws and the file bytes are unchanged.
6. An older schema would go through the migration hook; v1 is the first schema,
   so no older file exists yet. A v0 line fails closed with its line number. Add
   the migration test when v2 lands.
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
4. Rank fill: 0 at the gate, 1 at the next, clamped outside; champion is 1.
5. An empty tank is drawn dark; a full tank is lit. State is not carried by colour
   alone; the text list has the tank name, days and rank.
6. The accessible text list is present and complete for one and three tanks.
7. Together and split layouts both render the mean line and the rank.

## Manifest gate

Five XML fixtures: clean; `INTERNET` in `uses-permission`; `INTERNET` in
`uses-permission-sdk-23`; missing `allowBackup`; `allowBackup="true"`.

The gate also checks that `backup_rules.xml` and `data_extraction_rules.xml` are
present and exclude the root and `file` domains.

Prove the wiring separately: `./gradlew :app:checkMergedManifestDebug` fails the
bad fixtures and passes the clean one, and `:app:assembleDebug` includes the task.
Do not use `preBuild`; it creates a cycle with `processManifest`.

## Visual snapshots (Paparazzi)

Paparazzi (Apache-2.0, test-only) renders Compose on the JVM through LayoutLib.
It is the first place a real screen is seen, not the HTML mockup.

- Snapshot the real `Home` composable with the real theme. **Home only in v1.**
- Four goldens: 360/light/font 1; 320/dark/font 2; split with one tank empty;
  all tanks empty.
- Record with `./gradlew recordPaparazziDebug`; verify in CI with
  `verifyPaparazziDebug`.
- Review the goldens by eye. A diff is a question, not a failure.
- Limits: single frame, no interaction, LayoutLib rather than the device
  renderer. Keep one device screenshot pass at the end.
- If Paparazzi lags the AGP/Compose versions, move to Roborazzi or one device
  screenshot. Do not downgrade the app to satisfy the test tool. Paparazzi is not
  a v1 feature worth a week.

## Not covered by JVM

- `Canvas` paint output, colour and visual quality: a manual check on the test
  phone once the APK exists.
- Storage Access Framework export: an instrumentation check later; the file
  format is already covered by the codec tests.
