# unhook — state

Last verified 2026-12-07. This is the public resumption point; private details
stay out of this repository.

## What it is

A quiet Android record of the habits you are stepping away from. Each habit is
one vessel with a required name, 2–10 tanks in split mode or one in together
mode; the rank is the average of the tanks; a slip empties one tank and the rank
falls; the chronicle keeps every title lost. Several vessels share one local log.
No daily check-in, no network, no account.

The plant model is historical (ADR 0001/0002). The one-vessel/three-tank model is
ADR 0005; multiple vessels, 2–10 tanks and schema v2 are ADR 0006. The native
chrome is ADR 0007; the glass material is ADR 0008; the chosen shelf layout is
ADR 0009; visual proof is the phone (ADR 0010); the graphite/daylight, dark-only
identity and the drawn-down mark are ADR 0011; per-vessel delete, the
last-vessel delete-everything and the existing-progress start date are ADR 0012;
the seal's within-rank light is ADR 0013; the 90-day cell glass and ladder are
ADR 0014.

## Status

**v2 implemented.** The scaffold, event log, codec, replay, rank, vessel
geometry, Home, Setup, the slip/fall flow and the Chronicle exist. The v1 log
migrates. The previews remain; visual proof is the phone. The identity is fixed
as **unhook**: dark-only, graphite/daylight, the 90-day cell glass, the
full-width shelf layout, the 56dp clock-arm seal and the drawn-down three-tank
launcher. The green palette,
the paper-page refinement and the ink/lamplight palette were rejected.
Per-vessel delete and the existing-progress start date are built: the
last-vessel delete empties the record after a typed confirmation. About/export,
time-of-day and habit rename are not built.

| | |
|---|---|
| Display name | unhook |
| Package id | `io.github.hammer1900.unhook` |
| Repository | `hammer1900/unhook` |
| Licence | GPL-3.0-or-later |
| minSdk / target / compile | 26 / 36 / 36 |
| Version | `0.1.0`, versionCode 1, tagged `v0.1.0`; GitHub release live |
| Schema | v2; v1 migrates on read; future v3 is read-only |
| Base | `cortinico/kotlin-android-template` @ `8270dd1…` |
| Tests | 111 JVM tests; 7 buildSrc gate tests |

## What exists

- Gradle 8.14.7, AGP 8.13.2, Kotlin 2.5.0, Compose BOM 2025.12.01. JDK 17;
  Kotlin/JVM target 17. One `app` module; the template's catalog, detekt/ktlint,
  JVM tests and CI are kept. The MIT notice is in `THIRD_PARTY_NOTICES.md`.
  Lora and Raleway are bundled (SIL OFL 1.1, `res/font` and `assets/licenses`).
- One runtime third-party dependency: `kotlinx-serialization-json` 1.13.0. The
  test-only JUnit dependency remains.
- `record/`: `Event`/`EventData` (v2 setup with a habit name), the `Rank` ladder,
  `EventCodec` (v1 migration, mixed versions, unknown kinds verbatim), the
  atomic `EventLogFile`, `Replay.deriveAll` (grouped by vessel), the
  `RecordRepository` (setup appends; every operation takes a `vesselId`), and
  `UndoWindow`.
- `vessel/`: pure `VesselGeometry`, display names with duplicate ordinals and the
  accessible summary.
- `ui/`: near-black page, bundled Lora/Raleway, 90-day cell glass with a terminal
  nub and day counts above, component names below, the clock-arm seal, Home
  (name/rank on the page, one full-width graphite shelf, filled action),
  names-only switcher, Setup (line fields, mode group, 2–10, neutral 4+ line,
  together confirmation, the How it works dialog), Record/Fall/AlreadyDark
  dialogs, the
  Chronicle date rail, notices, previews. The seal is a graphite plate with a
  plain ring, seven radial clock arms and an interior light at the mean's
  position inside the rank. The launcher is the separate drawn-down three-tank
  mark. The tank glass is the absolute record; the seal is the rank position.
  The app is dark-only and does not read the system light theme.
- Edge-to-edge: `enableEdgeToEdge`, dark status/navigation bars, the shelf below
  them, navigation-bar and IME padding. The merged-manifest gate still runs on
  `check` and `assemble`.
- Five Home states plus the backdated and delete surfaces are the manual phone
  matrix, all in the dark identity: 360×800 knight, 320×640 200% banneret, split
  one-empty squire, all-empty prisoner, 90-day champion, the 60-day banneret, the
  Setup How it works dialog, the per-vessel delete dialog and the last-vessel
  typed confirmation. The five older states were checked on the phone; the new
  states are owed. There is no screenshot framework and no stored screenshots. The three-digit count and the 320dp/10-tank six-digit count are
  unverified until that pass. The states show the near-black page, the full-width
  graphite shelf, the tank cell with its terminal nub, the day counts above the
  90-day glass, the names below, the 56dp clock-arm seal and the filled action.
- Interim device check 2026-12-05 on the TECNO KJ6 (Android 13, 360×820, dark,
  gesture nav) covered the previous visual build: the v1 demo log migrated to
  the habit name `Vessel`; Home, Setup with the 4+ line, the Record dialog and
  the Chronicle were checked. The 2026-12-06 comparison installed the Senior,
  Haiku and Palette builds on the TECNO (360×820, dark, API 33) with the same
  generated eight-vessel record. The layout was chosen then; the identity moved
  to graphite/daylight on 2026-12-07. The phone is not live. The 90-day cell,
  the 10-tank/320dp layout, the seal's 1/45 banneret step, the fall and undo,
  TalkBack and the 320dp/200% pass are owed.

## The rule

`rank = highest rung whose threshold is ≤ floor(mean(tanks))`

Ladder: prisoner 0, peasant 3, freeman 7, soldier 12, squire 20, knight 30,
banneret 45, champion 90. A slip empties one tank. All empty is prisoner. The
floor clamps; lost days are recorded, not stored as a penalty.

The one-empty-at-a-gate one-rank promise is stated for **three equal tanks**.
With 2 or 4+ tanks the fall is whatever the average says. Two equal tanks at
knight (30/0) average 15: soldier, two ranks. Four or ten equal tanks at knight
with one empty average 22.5 or 27: squire, one rank. The fall shows the actual
means.

## Decisions worth knowing

- **Many vessels, one log.** One setup per vessel; a second setup for the same
  vessel fails; a new vessel appends. Existing vessels are immutable in mode,
  count, ids, start date and habit name. Setup never overwrites the log.
- **The habit name is the stable headline; the rank is the title you can lose.**
  The switcher lists names only; it is not a dashboard.
- **Split is 2–10, default 3, hard maximum 10.** Four or more states the
  arithmetic, not advice. Together is one tank and keeps the cliff confirmation.
- **The rank is the average of all tanks.** The three-tank promise is labelled;
  the uneven examples are three-tank examples.
- **The floor clamps.** No debt, scar, cooldown or hidden counter.
- **v2 is the current schema.** Known v1 events are rewritten as v2 on save;
  unknown v1 lines stay byte-for-byte at v1; a v3 line freezes the whole file
  read-only. `seq` is global; replay groups by vessel and sorts by date/seq/id.
- **The Chronicle is derived** per vessel, newest first. A late slip recomputes
  it; an undone slip disappears.
- **The 4+ line is arithmetic.** “Each one is a smaller part of the rank.” No
  nudge, no block; it is neutral ink, not an error.
- **The glass is an absolute 90-day scale**, not the fullest tank. A 30-day tank
  is a third, 60 is two thirds, 90 is full; the day count continues above 90.
  There is no average line or tag; the mean appears once in the rank line.
- **The crest is the seal seen from above.** A graphite plate with a plain
  rank-coloured ring; the interior light is the mean's position inside the
  current rank; seven **radial clock arms** at 3/7/12/20/30/45/90 light to the
  current rank; gold at banneret and above; the rank word stays for
  accessibility. The arms are the user's favourite detail; keep their geometry.
  No assets, no icon dependency.
- **The app is dark-only.** The graphite/daylight palette is the only theme; it
  ignores the system light theme. The launcher is the drawn-down three-tank mark,
  not the in-app seal.
- **The merged manifest carries AndroidX's signature-level
  `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`.** Not a runtime permission, not a
  network path. The gate forbids `INTERNET`.
- **The public repository is generic.** Fixtures, screenshots and commits use
  neutral names; the motivating case stays private.
- **The public page follows the app's words.** Topics are `android, android-app,
  apk, foss, open-source, kotlin, jetpack-compose, offline, privacy, sideload,
  day-counter, habits`; not `habit-tracker` (promises targets/check-ins),
  `digital-detox` (narrows the habit, and "detox" is an efficacy word),
  `self-control`, nor health/recovery topics. About: “A quiet Android record of
  the habits you are stepping away from. Offline; no ads, no analytics, no
  accounts. Kotlin + Jetpack Compose. GPL-3.0-or-later.” The README's Privacy
  line carries the same three negatives so About cannot outrun it.
- **Every public claim is checkable.** SHA-256
  `9705a6f9…2fb88b` (the v0.1.0 asset) is the primary APK check; `apksigner` is
  optional because it needs the SDK. "Signed" means the author key, not a store
  review. No "never leaves the device", "100% private" or efficacy wording.
- **No demo GIF.** It stages the slip, and undo is a mechanic, not a proof. The
  six screenshots carry the page. CONTRIBUTING and an issue template wait until
  there are contributors.

## Built

- **The public page.** 2026-12-10: README rebuilt with three badges, a Download
  line, a screenshot table, a worked Install section (SHA-256 plus optional
  `apksigner`), a Questions section and one privacy line the other surfaces
  inherit ("no ads, no analytics, no accounts"). `docs/index.html` is the
  landing page (legacy Pages from `main:/docs`), `docs/images/og.png` the
  1280×640 preview. Asset paths stay relative because the site lives under
  `/unhook/`. The page is a Hallmark Workbench build on the app's own graphite
  tokens; it says nothing the app cannot back.
- **Per-vessel delete.** The habit and all its tanks/rank/Chronicle are deleted
  as one object from the switcher, with a confirmation that names the habit. The
  last vessel is delete-everything and needs the habit name typed. A read-only
  file cannot lose one vessel (ADR 0012).
- **Existing progress.** Setup takes a past `Started on` date through the native
  date picker; the tanks and rank derive from it. The start is immutable; the
  Chronicle shows it. Prior slips are recorded with their own dates.
- **The 90-day cell.** The tank is a squared-shoulder cell with a terminal nub;
  the glass fills to 90 and the ladder tops at champion 90. The day count
  continues above 90; Setup's How it works explains the model and the cap. The
  seven etched ticks stay; the
  launcher and crest are unchanged (ADR 0014).

## Not started
- **Time of day.** Slips and starts need an hour and a rough minute, not seconds.
  Day counts run from elapsed time since the slip/start time, not calendar
  midnight — e.g. Monday 15:00 to Tuesday 15:00 is 1 day; 23:50 to 00:10 is
  still 0. The rank stays daily; the future tank motion uses elapsed time. This
  needs a schema v3.
- **About / settings:** export (a file, not a backup; no import), delete
  everything with a typed confirmation and a read-only path, crisis resources,
  privacy, licence, version.
- **Habit rename.** The v2 habit name is permanent today; Setup says so. Rename
  of the habit and of tank names at any time is now on the Next list (item 5);
  until it lands, `GLOSSARY.md`, ADR 0006 and the Setup copy still say permanent.
- **Setup/Chronicle device shots, the 320dp/200% pass, and the ADR 0004 release
  pass.** The TECNO is API 33; an API 35/36 edge-to-edge check is still owed.
- **Release signing.** `~/.android/unhook.jks` and
  `~/.android/unhook-signing.properties` exist (chmod 600). Back them up; never
  commit or export them. The release package id is `io.github.hammer1900.unhook`.
- **GitHub source repo is public.** The Orion JSON (`docs/orion-submission.json`),
  the 512 icon and the F-Droid metadata (title, descriptions, icon, changelog)
  are prepared; six store screenshots are captured with the status bar cropped.
  The Orion submission is approved: #4266, generated by the Orion Store app on
  2026-12-08, closed the same day with the `approved` label and live in the
  catalogue. The earlier manual #4226 is closed as superseded.
- **Import, encryption, app lock.**

## Next

1. Plan the time-of-day schema v3 and the continuous tank fill/motion. General
   rule: days counted from elapsed time since the slip/start time, not calendar
   midnight (Monday 15:00 to Tuesday 15:00 is 1 day; 23:50 to 00:10 is still 0).
2. Build About: export, delete-everything, crisis link, privacy, licence, version.
3. In-app user feedback channel (chatsweep has one; port the pattern).
4. Record-a-slip dialog container polish; vessel emptiness with 3 or fewer tanks.
5. **Rename the habit and any tank at any time.** Not only at setup: the vessel's
   name and each tank's name become editable from Home/the switcher. Tanks already
   have `tankRenamed` and `RecordRepository.rename`; the habit adds one
   append-only `habitRenamed` kind on the v2 envelope (no schema bump; older
   builds keep an unknown line verbatim and show the old name). Rename stays
   cosmetic: no rank, date, day count or Chronicle entry changes; the current
   name is shown on Home, the switcher and the Chronicle head. Setup's "the name
   is permanent" copy goes when this lands. Needs the two-grill pass first
   (event shape, whether the setup line stays as the fallback, read-only file).
6. Chronicle placement: out of the menu, onto the habit/Home screen with the tanks. The menu entry confuses.
7. Average relapse interval, derived from the chronicle per vessel. Needs a definition first: what counts, over what window, and where it shows.
8. Mandatory slip reason: every slip needs a non-empty reason before it registers. Garbage allowed, empty not.
9. The `0.1.0` release is live and Orion #4266 is approved. Finish the phone
   pass and apply to F-Droid.

## Open decisions

- Final rank names, the tone review and the top of the ladder.
- The exact fall/floor and 4+ copy.
- Habit rename; the exact carry-over/import copy.
- Whether the top rungs are retuned; the 45–90 banneret rung is long.
- An overflow reserve above 90: designed, **parked** 2026-12-07, not built.
- The crisis link and locale.
- Whether the existing-progress entry should accept a date only or a date and
  rough time (the time schema is planned).

## Not planned

- The plant, a branch rig, illustration packs, Rive, Lottie, 3D.
- A built-in habit preset; the private case is never shipped.
- Accounts, cloud sync, analytics, ads, notifications, widgets.
- Achievement badges, daily check-ins, advice, coaching, medical claims.
- Google Play.
