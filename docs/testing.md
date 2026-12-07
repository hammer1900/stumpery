# Test plan — v2

Every test below runs on the JVM; v2 has no device-only behaviour. Use JUnit
4.13.2 and real `@TempDir` directories. No Jimfs: it cannot model a power loss.

## Status

Implemented: the record/rank/storage/vessel tests below, the v1→v2 migration,
the five manifest fixtures and the preview set. Deferred: the Storage Access
Framework export sheet, the About delete-everything UI, the 320dp/200% device
pass, the ADR 0004 release pass and an API 35/36 edge-to-edge check. Per-vessel
delete and the backdated start are JVM-tested; their UI is in the phone matrix. Visual proof is the phone; there is no screenshot framework. The app is dark-only.

## Rank and record

1. Replay order: insertion, reverse and a seeded shuffle produce identical
   vessels; event ids are global and `seq` is global.
2. Late entry: a slip dated day 3 but recorded after day 10 equals the same log
   written in order.
3. Rank formula: the highest threshold at or below `floor(mean(tanks))`; 13.3 is
   soldier (12); the floor does not change the rank for integer thresholds.
4. Three-tank gates: knight 30 → 20 squire; squire 20 → 13 soldier; soldier 12
   → 8 freeman; freeman 7 → 4 peasant; peasant 3 → 2 prisoner.
5. Three-tank uneven examples: 45/10/10 → 6.67 peasant (three ranks); 30/30/1 →
   10.33 freeman (two); 45/45/10 slipping a 45 → 18.3 soldier (two), slipping
   the 10 → 30 knight (zero).
6. The quirk is three-tank only: two empty at knight (3 tanks) is 10 freeman,
   three ranks. With 4 tanks it is 22.5 squire; with 10 it is 24 squire. **Two
   equal tanks at knight (30/0) is 15 soldier: two ranks.** Four and ten equal
   tanks with one empty are one rank down at the same gate.
7. All tanks empty with 2, 3 or 10 tanks is 0, prisoner.
8. Peasant floor: 2/1/0 all clamp to prisoner. No debt, scar, cooldown or hidden
   counter appears in replay.
9. A slip on an already-dark tank changes no rank and no fill; it is logged,
   shows “already dark”, and opens no fall screen. Reloading inside the undo
   window does not reopen a fall for it; `ReopenableSlipTest` covers the rule.
10. Together: one tank, one slip → prisoner. Split: one empty leaves the other
    tanks' days intact; 2 and 10 tank cases work.
11. Day convention: anchor day 0; the next day 1; a slip on the anchor day 0.
12. Backdated slip: a slip dated day 3 but entered day 10 is evaluated at day 3;
    the rank before/after, days lost and chronicle entry use day 3.
13. Absence raises the rank on open; a backward clock clamps days at 0. No
    last-seen state is stored.
14. A future date is rejected at entry; replay clamps a corrupt future date.
15. DST/travel: a LocalDate span across a spring-forward is the same number of
    days; fixed `LocalDate`s, no zone in the core.
16. Bounds: a date before setup, an unknown tank, a second setup for the same
    vessel, zero/one/11 tanks, duplicate tank ids and a mode change fail closed.
    A second setup for a **new** `vesselId` is accepted.
17. Idempotence: the same event id twice and a double-confirmed slip leave one
    empty tank.
18. Undo at 59/60/61 seconds; rank and fill are restored exactly; the window
    survives process death through the persisted `ts`; the UI reopens the fall
    for the latest active slip on load. An undone slip disappears.
19. Chronicle per vessel: derived at each slip date; a late slip recomputes it;
    same-day slips order by `(date, seq)`; newest first on screen.
20. Champion: 90 with one empty is 60 banneret; 45 with one empty is 30 knight;
    champion fill is 1; promotion resets the new rung to 0.
21. Read-only: a v3 line loads the whole file read-only; no vessel is shown in
    part; recording fails; export and delete-everything work; a per-vessel delete
    is refused before bytes move; the next launch is Setup.
22. Rename: tank ids immutable, names cosmetic and current-only, duplicates get
    an ordinal; a tank rename never changes the rank. The habit name is fixed at
    setup in v2.
23. No rank, title, streak, fill or glow field is ever encoded; the check parses
    JSON keys, so a habit name containing “title” is not a false positive.
24. The ladder is one table; changing a threshold changes that table and nothing
    in the rank formula or the vessel code.
25. Multiple vessels keep separate anchors, ranks, slips and chronicles; a slip
    on one does not move the other; the switcher names are unique-disambiguated
    with an ordinal.
26. A 2-tank split is valid; a 10-tank split is valid; the 4+ line is UI copy,
    not a model rejection.

## Storage

1. Encode → parse → encode is byte-identical for v2 events.
2. Truncated tail: cut a five-event fixture at every byte offset; no throw, the
   complete prefix survives.
3. Malformed middle line: fails closed with its line number.
4. Unknown kind: ignored by replay, preserved byte-for-byte on rewrite.
5. Future `v`: every append throws and the file bytes are unchanged.
6. v1 migration: a known v1 setup is decoded and written as v2 with the fallback
   habit name (`Vessel` for split; the single tank name for together); a v1 slip
   is known and becomes v2; an unknown v1 line stays verbatim at v1; a mixed
   v1/v2 file reloads.
7. Unicode, newlines, CRLF and a BOM: still one event per line.
8. Injected write or move failure: the old file is intact and the temp removed.
9. Empty and absent files.
10. Missing final newline.
11. The v1 golden fixture loads, migrates, re-derives its vessel, and its unknown
    line survives.

## Vessel geometry

1. Same `VesselView` → identical floats, across runs and replays.
2. One, two, three and ten tanks produce a complete geometry; the UI draws 1–3
   in one row and 4–10 in two rows of at most five.
3. The glass is a 90-day scale: 30 is a third, 60 is two thirds, 90 is full, 120 is capped;
   the old max-normalised scale is gone.
4. 320dp at 200%: the vessel, component names and the quiet action do not clip;
   the caption may ellipsize at 200%, with the full name in the accessible
   summary.
5. Fill and glow: 0, 0.25, 0.5, 0.9 and 1 map monotonically; no NaN, no negative.
6. Rank fill: 0 at the gate, 1 at the next, clamped outside; champion is 1. The
   fill is derived; the seal's light is the mean's position inside the rank,
   fractional, not mean / 60 and not a second meter on the tanks.
7. An empty tank is the same glass with nothing in it; a full tank is lit. State
   is not carried by colour alone: the day counts, component names and rank word
   carry it. Rust is not used on empty tanks.
8. The accessible summary is one node: habit name, every tank name and day count,
   the rank and the average, for 1, 2, 3 and 10 tanks.
9. Together and split layouts both render the glass and the rank. The seal lights
   its seven rungs to the current rank; gold only at banneret and champion.

## Manifest gate

Five XML fixtures: clean; `INTERNET` in `uses-permission`; `INTERNET` in
`uses-permission-sdk-23`; missing `allowBackup`; `allowBackup="true"`. The gate
also checks both backup rule files and the root/file domains. The wiring runs on
`check` and `assembleDebug`/`assembleRelease`; prove it with
`./gradlew :app:checkMergedManifestDebug`.

## Visual proof (phone only)

- Five Home states plus the 90-day champion, the 60-day banneret, the Setup How
  it works dialog and both delete dialogs are the manual phone matrix, all in the
  dark identity: 360×800 knight, 320×640 200% banneret, split one-empty squire,
  all-empty prisoner, champion. They show the
  near-black page, the full-width graphite shelf, the tank cell with its terminal
  nub, the day counts above the 90-day glass, the component names below, the
  56dp clock-arm seal and the filled action. The 90-day champion, the 60-day
  banneret, the banneret 1/45 seal step, the Setup How it works dialog and the
  320dp/10-tank count are unverified. There is no screenshot framework,
  no stored screenshot and no light theme.
- Previews: Home 360/320, 2/3/10 tanks, Setup, the Setup How it works dialog,
  Record, Fall, Chronicle, the seal at prisoner/knight/champion. All previews
  use the dark palette.
  Lora/Raleway are bundled; the previews use the same fonts as the phone.
  Previews are IDE-only; they are not a gate.
- 2026-12-06 comparison pass: Senior, Haiku and Palette builds on the TECNO
  360×820 dark, API 33, with the same generated eight-vessel record. The Haiku
  shelf was chosen and is now the main `unhook` build. The 320dp/200% pass, the
  fall and undo, 2 and 10 tanks, TalkBack, the ADR 0004 release pass and an API
  35/36 edge-to-edge check are still owed.
- The live phone is the only visual proof; check window insets, system bars and
  dialogs there.

## Not covered by JVM

- Canvas paint output, colour and visual quality: the device pass.
- Storage Access Framework export: an instrumentation check later; the file
  format is covered by the codec tests.
- TalkBack order, touch-target sizing, IME behavior and back handling: manual
  device checks.
