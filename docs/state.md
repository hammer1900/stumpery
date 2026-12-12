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
ADR 0014; the habit rename is ADR 0015.

## Status

**v2 implemented.** The scaffold, event log, codec, replay, rank, vessel
geometry, Home, Setup, the slip/fall flow and the Chronicle exist. The v1 log
migrates. The previews remain; visual proof is the phone. The identity is fixed
as **unhook**: dark-only, graphite/daylight, the 90-day cell glass, the
full-width shelf layout, the 56dp clock-arm seal and the drawn-down three-tank
launcher. The green palette,
the paper-page refinement and the ink/lamplight palette were rejected.
Per-vessel delete, the existing-progress start date and the habit/tank rename are
built; the last-vessel delete empties the record after a typed confirmation.
About/export and time-of-day are not built. 0.2.1 is tagged and released.

| | |
|---|---|
| Display name | unhook |
| Package id | `io.github.hammer1900.unhook` |
| Repository | `hammer1900/unhook` |
| Licence | GPL-3.0-or-later |
| minSdk / target / compile | 26 / 36 / 36 |
| Version | `0.2.1`, versionCode 3, tagged `v0.2.1`; GitHub release live |
| Schema | v2; v1 migrates on read; future v3 is read-only |
| Base | `cortinico/kotlin-android-template` @ `8270dd1…` |
| Tests | 135 JVM tests; 7 buildSrc gate tests |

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
  `RecordRepository` (setup appends; every operation takes a `vesselId`) and
  `AverageDaysHeld`.
- `vessel/`: pure `VesselGeometry`, display names with duplicate ordinals and the
  accessible summary.
- `ui/`: near-black page, bundled Lora/Raleway, 90-day cell glass with a terminal
  nub and day counts above, component names below, the clock-arm seal, Home
  (name/rank on the page, one full-width graphite shelf with the Chronicle row
  and the filled action), names-only switcher, Rename, Setup (line fields, mode
  group, 2–10, neutral 4+ line, together confirmation, the How it works dialog),
  Record/Fall/AlreadyDark dialogs, the Chronicle date rail and the average days
  held line, notices, previews. The seal is a graphite plate with a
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
  states are owed. There is no screenshot framework and no stored screenshots.
  The states show the near-black page, the full-width
  graphite shelf, the tank cell with its terminal nub, the day counts above the
  90-day glass, the names below, the 56dp clock-arm seal and the filled action.
- Interim device check 2026-12-05 on the TECNO KJ6 (Android 13, 360×820, dark,
  gesture nav) covered the previous visual build: the v1 demo log migrated to
  the habit name `Vessel`; Home, Setup with the 4+ line, the Record dialog and
  the Chronicle were checked. The 2026-12-06 comparison installed the Senior,
  Haiku and Palette builds on the TECNO (360×820, dark, API 33) with the same
  generated eight-vessel record. The layout was chosen then; the identity moved
  to graphite/daylight on 2026-12-07. The phone is not live. The 90-day cell,
  the 10-tank/320dp layout, the seal's 1/45 banneret step, the fall dialog,
  TalkBack and the 320dp/200% pass were owed at that date.
- **Phone pass 2026-12-12, TECNO KJ6 (Android 13, 360×820, dark, gesture nav),
  USB debugging, generated log only.** Checked on the device: Home with the
  Chronicle row, the switcher without "History", the Rename screen, a habit
  rename on a together vessel (the tank label follows), the average line
  (`Average days held: 65 days` for 30/75/91), the together slip dialog with no
  chooser, and ten tanks with a six-digit count at 360dp and at 320dp/200% text.
  Two defects were found and fixed that day: the day count clipped at six digits
  (it now shrinks to fit its cell, 7sp floor at 200% text), and the keyboard
  covered Save on Rename (`imePadding` on the shell). The real log was backed up,
  replaced by the generated one and restored byte for byte. Still owed: the five
  older Home states re-checked after the shelf change, the Rename screen with the
  keyboard at 200% text, the seal's 1/45 banneret step, the fall dialog, TalkBack,
  and API 35/36 edge-to-edge (the TECNO is 33).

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
- **A time is optional, and only then does it drive the day count.** A slip or a
  start may carry an hour and a rough minute. Elapsed time is used only when both
  ends of the span have one; otherwise whole calendar days, which is v2's rule.
  v1/v2 events are never backfilled with midnight, so no existing day count moves.
- **Average days held is the average run, not the average gap.** Sum the days each
  slip ended and divide by the slip count; an already-dark slip adds 0. Over all
  time. Undone slips do not count. The label says "held" because the number is the
  tank's run, not the gap between slips; the word is not "relapse".
- **The ladder is frozen.** Ranks are derived, so retuning a threshold would
  rewrite every past title and the whole Chronicle. Not retuned in the 0.2.x
  line or 0.3.0; the 45–90 banneret gap stays.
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
  `3500148a…ebc1c1` (the v0.2.1 asset) is the primary APK check; `apksigner` is
  optional because it needs the SDK. "Signed" means the author key, not a store
  review. No "never leaves the device", "100% private" or efficacy wording.
- **No demo GIF.** It stages the slip, and the confirmation is a mechanic, not a
  proof. The six screenshots carry the page. CONTRIBUTING and an issue template wait until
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
- **0.2.1, the record.** Tagged and released 2026-12-12 (v0.2.0's tag was cut
  but its draft release was withdrawn before publication; 0.2.1 is the shipped
  build). Rename of the habit and every tank from one Rename screen
  (`habitRenamed` + `tankRenamed`, no schema bump; ADR 0015); the Chronicle row
  moved from the switcher onto the Home shelf; "Average days held" at the foot of
  the Chronicle (sum of lost days over the slip count, all time); the slip dialog
  drops the tank chooser for one tank and stops stretching at two or three.
  "Record the slip" leads to one question, "Are you sure?", whose body carries the
  tank, the days held, the date and the rank before → after (or "already empty");
  Yes writes, No returns to the picker. The fall and already-dark dialogs are
  receipts with a single "Done". The sixty-second undo and its reopen-on-resume
  are gone. 135 JVM tests.
- **Repairing a mistaken slip.** The app has no undo, so a real record is fixed by
  appending a `slipUndone` line — never by editing or deleting an existing line.
  The payload is `{"slipId":"<the slip's id>"}` on the v2 envelope with the next
  `seq`; `design/local/logtool.py undo VESSEL SLIP_ID` does exactly that, backs up
  first and verifies the write. Replay already honours the line, and the
  repository's `undo()` remains as the programmatic path.
- **The 90-day cell.** The tank is a squared-shoulder cell with a terminal nub;
  the glass fills to 90 and the ladder tops at champion 90. The day count
  continues above 90; Setup's How it works explains the model and the cap. The
  seven etched ticks stay; the
  launcher and crest are unchanged (ADR 0014).

## Not started
- **Time of day.** Decided 2026-12-12; not built. An optional hour and rough
  minute on a slip or a start. Elapsed-time day counts only when both ends have
  a time; otherwise whole calendar days. No midnight backfill. Schema v3, which
  makes older builds read-only for the whole file. The rank stays daily; glass
  motion is parked with the continuous fill.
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

Releases: **0.2.1 is the record** (released); **0.3.0 is the times** (schema
v3); **0.4.0 is the exit** (About: export, delete-everything, crisis, feedback).
One tag and one phone pass each.

1. **Time of day, schema v3 (0.3.0).** A slip or a start may carry an hour and a rough
   minute; the time is optional and a day alone still records. Days count elapsed
   time only when both ends of the span have a time (Monday 15:00 to Tuesday
   15:00 is 1 day; 23:50 to 00:10 is 0); when either end has none, they fall back
   to whole calendar days, as v2 does today. No midnight backfill: v1/v2 events
   keep their date and their day counts do not move. The tank glass stays on
   whole days; the continuous fill is a separate visual job, not part of v3.
2. **About (0.4.0).** Export through the system file picker (raw bytes; not a
   backup, no import), delete-everything with the word `DELETE`, crisis resources
   only once the locale is picked, privacy, licence, version. Reachable from the
   switcher, the read-only notice and the corrupt notice. See
   [`brief-0.4.0.md`](brief-0.4.0.md).
3. **Feedback (0.4.0).** One row in About; an empty `mailto:` draft, no prefill,
   no transport, a copyable address when no mail app exists.
4. **Mandatory slip reason.** Deferred behind the time model. Not a field on the
   v2 slip payload (an older build drops unknown keys on its next save); its own
   append-only line keyed by slip id, or part of v3. Trimmed-empty refused.
5. **Chronicle placement.** The row sits on the shelf next to "Record a slip";
   both at the bottom reads as two actions. Move it to the top of Home, or
   another place that is not the action bar. Design first, then build.
6. **The habit row hit target.** Tapping anywhere on the habit name row opens the
   switcher. Only the name and its chevron should; the rest of the row should do
   nothing.
7. **Languages.** No copy is in `strings.xml` today; every string is inline in
   Compose, so extraction is the first job, with a key-parity test and a plural
   audit. The demand signal is Orion's own community locales (`ar es fil fr hi
   ja pl pt ru tr th zh`), not population tables; the research is
   [`../chatsweep/docs/i18n.md`](../chatsweep/docs/i18n.md) and the messenger
   filter there does not apply to this app. Order: `es` + `pt` first (largest
   LTR reach, three plural forms), then `tr` (one plural category, already in
   Orion) and `hi`; `id` is an experiment, not a bet (not in Orion); `ar` only
   after a real RTL pass. Partial locales are safe because Android falls back per
   string, but the together confirmation and delete-everything must never ship
   unreviewed. The vessel/tank/rank words need a glossary pass per language.
8. **Release and the phone.** 0.2.1 is tagged and released. Still owed through
   0.3.0: the five Home states re-checked at default text, the Rename screen with
   the keyboard at 200%. Before the tag: refresh the six store screenshots (the Home shot
   predates the Chronicle row) and put "names are now renameable" in the notes.
   Then 0.3.0 with the time schema and its device pass, then 0.4.0 with its
   intent and read-only checks. F-Droid waits for the public history.

## Open decisions

- Final rank names and the tone review.
- The exact fall/floor and 4+ copy.
- The exact carry-over/import copy.
- An overflow reserve above 90: designed, **parked** 2026-12-07, not built.
- The crisis link and locale.

Closed 2026-12-12: the habit rename (a new kind, current name), the ladder (frozen;
the 45–90 banneret gap stays), and the start entry (optional time, not date-only).

## Not planned

- The plant, a branch rig, illustration packs, Rive, Lottie, 3D.
- A built-in habit preset; the private case is never shipped.
- Accounts, cloud sync, analytics, ads, notifications, widgets.
- Achievement badges, daily check-ins, advice, coaching, medical claims.
- Google Play.
