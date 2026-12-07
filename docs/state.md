# unhook — state

Last verified 2026-12-06. This is the public resumption point; private details
stay out of this repository.

## What it is

A quiet Android record of the habits you are stepping away from. Each habit is
one vessel with a required name, 2–10 tanks in split mode or one in together
mode; the rank is the average of the tanks; a slip empties one tank and the rank
falls; the chronicle keeps every title lost. Several vessels share one local log.
No daily check-in, no network, no account.

The plant model is historical (ADR 0001/0002). The one-vessel/three-tank model is
ADR 0005; multiple vessels, 2–10 tanks and schema v2 are ADR 0006. The native
chrome is ADR 0007; the paper page, the 60-day glass and the seal are ADR 0008;
the chosen Haiku shelf is ADR 0009; visual proof is the phone (ADR 0010).

## Status

**v2 implemented.** The scaffold, event log, codec, replay, rank, vessel
geometry, Home, Setup, the slip/fall flow and the Chronicle exist. The v1 log
migrates. The previews remain; visual proof is the phone. On 2026-12-06 the
**Haiku shelf** was chosen after a phone comparison: the full-width dark shelf,
day counts above the glass, names below, the 56dp seal, the filled on-shelf
action and the green paper/glass palette. The paper-page refinement and the
ink/lamplight palette were rejected. About/export/delete, per-vessel delete,
habit rename and the release path are not built.

| | |
|---|---|
| Display name | unhook |
| Package id | `io.github.hammer1900.stumpery` (kept) |
| Licence | GPL-3.0-or-later |
| minSdk / target / compile | 26 / 36 / 36 |
| Version | `0.1.0`, versionCode 1, unreleased; first tag planned `v0.1.0` |
| Schema | v2; v1 migrates on read; future v3 is read-only |
| Base | `cortinico/kotlin-android-template` @ `8270dd1…` |
| Tests | 91 JVM tests; 7 buildSrc gate tests |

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
- `ui/`: paper page, bundled Lora/Raleway, 60-day glass vessel with day counts
  above and component names below, the seal crest, Home (name/rank on paper, one
  full-width dark shelf, filled action), names-only switcher, Setup (line fields,
  mode group, 2–10, neutral 4+ line, together confirmation),
  Record/Fall/AlreadyDark dialogs, the Chronicle date rail, notices, previews.
  The seal is a dark plate with a plain rank-coloured ring, seven rungs and an
  interior light at the mean against 60 days. The rank fill remains derived;
  there is no separate fill meter.
- Edge-to-edge: `enableEdgeToEdge`, paper/night status bar, the shelf below it,
  navigation-bar and IME padding. The merged-manifest gate still runs on
  `check` and `assemble`.
- Five Home states are the manual phone matrix: 360×800 light knight, 320×640
  dark 200% banneret, split one-empty squire, all-empty prisoner and champion.
  They are checked on the phone; there is no screenshot framework and no stored
  screenshots. The states show the paper page, the full-width shelf, the day counts
  above the 60-day glass, the names below, the 56dp seal and the filled action.
- Interim device check 2026-12-05 on the TECNO KJ6 (Android 13, 360×820, dark,
  gesture nav) covered the previous visual build: the v1 demo log migrated to
  the habit name `Vessel`; Home, Setup with the 4+ line, the Record dialog and
  the Chronicle were checked. The 2026-12-06 comparison installed the Senior,
  Haiku and Palette builds on the TECNO (360×820, dark, API 33) with the same
  generated eight-vessel record; the Haiku shelf was chosen and is now the main
  `unhook` app. The fall and undo, 2/10 tanks, TalkBack and the 320dp/200%
  pass are still owed for the chosen build. A phone is available again.

## The rule

`rank = highest rung whose threshold is ≤ floor(mean(tanks))`

Ladder: prisoner 0, peasant 3, freeman 7, soldier 12, squire 20, knight 30,
banneret 45, champion 60. A slip empties one tank. All empty is prisoner. The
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
- **The glass is measured against 60 days**, not the fullest tank. A 30-day tank
  is half a glass; the old max-normalised chart is gone. There is no average
  line or tag; the mean appears once in the rank line.
- **The crest is the seal seen from above.** A dark plate with a plain
  rank-coloured ring; the interior light is mean / 60; seven rungs light to the
  current rank; gold at banneret and above; the rank word stays for
  accessibility. No assets, no icon dependency.
- **The merged manifest carries AndroidX's signature-level
  `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`.** Not a runtime permission, not a
  network path. The gate forbids `INTERNET`.
- **The public repository is generic.** Fixtures, screenshots and commits use
  neutral names; the motivating case stays private.

## Not started

- **About / settings:** export (a file, not a backup; no import), delete
  everything with a typed confirmation and a read-only path, per-vessel delete,
  crisis resources, privacy, licence, version.
- **Habit rename.** The v2 habit name is permanent; Setup says so. Per-vessel
  delete and rename come later.
- **Setup/Chronicle device shots, the 320dp/200% pass, and the ADR 0004 release
  pass.** The TECNO is API 33; an API 35/36 edge-to-edge check is still owed.
- **Release signing.** `~/.android/unhook.jks` and
  `~/.android/unhook-signing.properties` exist (chmod 600). Back them up; never
  commit or export them.
- **GitHub source repo is public; Orion/F-Droid metadata and store screenshots
  are not started.**
- **Import, encryption, app lock.**

## Next

1. Finish the device pass: Setup at 360/320, the 4+ line, the Chronicle, the
   fall/undo, the switcher, 2 and 10 tanks; then one full-size screenshot set.
2. Build About: export, delete-everything, per-vessel delete, crisis link,
   privacy, licence, version.
3. Decide on habit rename; add it as a cosmetic event if wanted.
4. Freeze the display name and package id, release `0.1.0`, Orion and F-Droid.
   The signing key now exists.

## Open decisions

- Final rank names, the tone review and the top of the ladder.
- The exact fall/floor and 4+ copy.
- Habit rename and per-vessel delete.
- Whether the top rungs are retuned.
- The crisis link and locale.

## Not planned

- The plant, a branch rig, illustration packs, Rive, Lottie, 3D.
- A built-in habit preset; the private case is never shipped.
- Accounts, cloud sync, analytics, ads, notifications, widgets.
- Achievement badges, daily check-ins, advice, coaching, medical claims.
- Google Play.
