# unhook — agent instructions

Cross-app rules (push consent, secrets, public-repo privacy, store process) are
in `../AGENTS.md`. They are not repeated here.

## Identity

- A quiet Android record of the habits you are stepping away from: each habit is
  one vessel with a required habit name, 2–10 tanks in split or one in together,
  a rank that is the average of the tanks, and a fall that empties one tank and
  takes the rank with it. Several vessels share one local log.
- Display name: `unhook`; package id: `io.github.hammer1900.unhook`; repository:
  `unhook`. All three are fixed for the release.
- Repo: <https://github.com/hammer1900/unhook> · GPL-3.0-or-later ·
  minSdk 26, compile/target SDK 36.
- Version `0.1.0` (versionCode 1) and `0.2.1` (versionCode 3), both tagged;
  GitHub releases live. The v0.2.0 tag exists but its draft release was withdrawn
  before publication; 0.2.1 is the shipped build.

## Status

v2 implemented 2026-12-05; identity fixed 2026-12-07: the app is **unhook**, a
dark-only graphite/daylight record with the full-width shelf, day counts above,
a filled action, the 56dp clock-arm seal and the drawn-down three-tank launcher.
The Haiku shelf layout remains; the green palette, the paper-page refinement and
the ink/lamplight palette were rejected. Per-vessel delete and the
existing-progress start date are built, as are the habit/tank rename, the
Chronicle row on the Home shelf and the average days held line (`0.2.1`,
released). About/export UI and time-of-day are not built; the release path is
built. The full device pass is still owed. Detail: [`docs/state.md`](docs/state.md);
model: [`docs/brief-v2.md`](docs/brief-v2.md).

## Grill policy

- Per `../AGENTS.md` (user instruction 2026-12-10): no local grill agents.
  Two web-only grillers — Qwen
  (domain/UX/scope) and DeepSeek (build/Android-mechanics). Prompts are
  dropped in chat, self-contained (they have no repo access: same context
  block, per-agent job card); the user couriers prompts and pastes answers
  back. Run only when the user explicitly asks.
- The local skill's moves live in the prompt template, not in agents: ask the
  whole frontier in one round, recommendations in ❓/➡️ form worded so "yes"
  accepts, facts verified locally against the repo (never taken from the web
  on faith), decisions left to the user. The rounds loop runs here: prompt →
  pasted answers → local reconcile (keep what's solid, push back with
  evidence) → decisions recorded in `docs/state.md` (+ glossary/ADRs as
  touched) → next round. All local work and all building stays here.

## Local workspace

- The checkout is this repository (`unhook`). Run sessions and builds here; do
  not bury the project in a nested folder or a `/tmp` path.
- Working artifacts stay at the repo root: design mocks in `design/mocks/`;
  device tooling, log backups and phone screenshots in `design/local/`. Both
  folders are gitignored; a `/tmp/...` path is not the project.

## Build and verify

- Base: `cortinico/kotlin-android-template` (MIT), pinned at fork time and
  trimmed to one `app` module. Retain the MIT notice. Decision: ADR 0004.
- One runtime dependency: `kotlinx-serialization-json`. Do not add another
  without asking.
- JDK 17 (or a newer JDK targeting 17); Kotlin/JVM target 17. Android SDK
  platform 36: `./gradlew testDebugUnitTest assembleDebug`.
- Full local gate: `./gradlew check assembleDebug`.
- Visual proof is the phone. There is no screenshot framework and no stored
  screenshots; the five Home states are a manual phone matrix. `ui/Previews.kt`
  holds the IDE preview matrix.
- Green means the JVM tests in [`docs/testing.md`](docs/testing.md) and the
  merged-manifest gate pass. The rank model and vessel geometry are
  JVM-testable; nothing needs a device for them.
- The merged-manifest gate runs on `check` and `assemble`.

## Signing

- Keystore: `~/.android/unhook.jks`; secrets:
  `~/.android/unhook-signing.properties` (chmod 600, keys `storeFile`,
  `storePassword`, `keyAlias`, `keyPassword`). Created 2026-12-07; back it up.
- The build reads the properties file only if it exists; without it the release
  variant is unsigned. That is what F-Droid wants.
- Never generate, replace or export a release key without asking.

## Release

1. Bump `versionCode` and `versionName` together in `app/build.gradle.kts`.
2. Tag one tag by name; never `git push --tags`:

   ```sh
   git tag -a vX.Y.Z -m "unhook X.Y.Z"
   git push origin vX.Y.Z
   ```

3. Build the signed release, verify it, then create the release with the APK
   attached. Never attach `app-release-unsigned.apk` or a debug APK:

   ```sh
   ./gradlew assembleRelease
   apksigner verify app/build/outputs/apk/release/app-release.apk
   cp app/build/outputs/apk/release/app-release.apk \
     app/build/outputs/apk/release/unhook-vX.Y.Z-release.apk
   gh release create vX.Y.Z app/build/outputs/apk/release/unhook-vX.Y.Z-release.apk \
     --repo hammer1900/unhook --title "unhook X.Y.Z" --notes-file <notes>
   ```

This is a greenfield app, so tags carry no app prefix. A pushed tag or release
is immutable.

## Store channels

- **GitHub releases:** live, 0.2.1 (0.1.0 kept).
- **Orion:** submitted 2026-12-08 from the Orion Store app as #4266; approved
  and closed the same day (label `approved`) and live in the catalogue. The
  earlier hand-filed #4226 is closed as superseded.
  The JSON, the 512 icon and six screenshots live in
  `docs/orion-submission.json`, `docs/images/` and `fastlane/`; the status bar
  is cropped and `releaseKeyword` is `"apk"`. The phone pass on Android 15/16
  is still owed.
- **F-Droid:** the fastlane title, descriptions, icon, changelog and phone
  screenshots are prepared. Application after the repository has a public
  history; do not promise a date.
- **Google Play:** not planned.

## Code map

- `record/` — `Event`/`EventData`, the `Rank` ladder table, `EventCodec`,
  `EventLogFile`, `Replay`, `RecordRepository`, `AverageDaysHeld`.
- `vessel/` — pure `VesselGeometry`, display names and the accessible summary.
- `ui/` — theme and bundled type, seal crest, 90-day cell glass, Home, Setup,
  Rename, Record/Fall, Chronicle, notices, previews, the app shell.
- `buildSrc/` — the merged-manifest checker and gate task.
- `docs/adr/0006-multiple-vessels-v2.md`, `0007-native-chrome-crest.md`,
  `0009-haiku-shelf.md`, `0010-phone-visual-proof.md`,
  `0011-graphite-daylight.md`, `0012-per-vessel-delete-and-start-date.md`,
  `0013-seal-within-rank.md`, `0014-tank-cell-90.md` and
  `0015-habit-rename.md` — the current model, visual and verification decisions.

## Known traps

- Store the chosen `LocalDate`, never derive the date from an instant. Travel and
  timezone changes must not re-date history. No `systemDefault()` in the core.
- The write protocol is a temp file in the same directory, `FileChannel.force(true)`,
  then `Files.move(..., ATOMIC_MOVE, REPLACE_EXISTING)`. Do not copy chatsweep's
  `DecisionStore` copy fallback; it truncates the target.
- An unknown schema version is read-only for the **whole file**: never replay the
  part you understand and show a partial vessel.
- Rank = the highest rung whose threshold is at or below `floor(mean(tanks))`. It
  is derived from the log, never stored as a streak.
- One empty tank at a gate costs one rank **only in split mode, with three equal
  tanks, from peasant through knight**. Two tanks, four or more, or uneven tanks
  fall by whatever the average says; the fall shows the actual before/after mean.
  Two equal tanks at knight (30/0) is 15, soldier: two ranks.
- Two empty tanks at knight average 10, which is freeman: three ranks, not two.
  This is a three-tank example and is accepted; do not "fix" it without asking.
- All tanks empty is prisoner. The floor clamps; no debt, scar, cooldown or
  hidden counter.
- **Split is the default. Together is a cliff** and needs an explicit
  confirmation at setup. State both plainly.
- A slip on an already-empty tank is logged, moves no rank and opens no fall
  screen.
- The habit name is stored once in setup and changed by an append-only
  `habitRenamed`; the rank is derived; the chronicle is derived at each slip
  date. A late slip recomputes it; a slip is confirmed with Yes/No before it is
  written, and there is no in-app undo. Do not store a rank or a streak.
- Day count: the anchor day is 0; the next day is 1. A slip on the anchor day
  held 0.
- Champion fill is 1. Promotion resets the new rung to 0; each rung starts dark.
- Setup is exactly once **per vessel**; a second setup for the same vessel fails,
  a new `vesselId` appends. Split has 2–10 tanks with ids `0..n-1`; together has
  one. Mode, count, ids and start date are immutable; the habit name is
  renameable (ADR 0015). The setup write must save `events + setup`, never a lone
  setup. No rank, title, streak, fill or
  glow field is ever encoded.
- No built-in habit preset. The user types the habit and component names; the
  private case is never shipped in the public source. Fixtures and screenshots
  use neutral names.
- Export is a file, not a backup: there is no import yet. The repository has
  export/delete methods; per-vessel delete is built in the switcher (ADR 0012);
  the About/export UI is not built yet. When built, the copy must say an export is
  not a restore path.
- A future-schema log is read-only: recording disabled. The repository has
  export/delete methods; the About UI is not built yet. When built, export and
  delete-everything must work from a read-only file. A future file cannot lose
  one vessel.
- The vessel is Compose geometry, not an asset. A tank is a **cell**: squared
  shoulders, a terminal nub outside the glass, no cap, no internal bars; the
  seven absolute ticks stay. The in-app crest is the seal with seven **radial
  clock arms**; keep the geometry, only recolour the plate, ring and arms. The
  launcher is the separate three-tank mark and does not get nubs. No icon
  dependency (`material-icons-core` is not on the classpath), no plant, branch
  rig, Rive or Lottie.
- The tank glass is an absolute 90-day scale, not the fullest tank. There is no
  average line or tag; the mean appears once in the rank line. The day count
  continues above 90; the glass caps. Only the seal's interior is within-rank
  (`Ladder.fill`, fractional): a promotion restarts it near the bottom and a fall
  can raise it. Its seven clock arms use `Ladder.topDays` (90) and light to the
  current rank. Gold only at banneret and above; rust only for an irreversible
  destructive action (the together and delete confirmations).
- The app is **dark-only**. Use `DarkPalette`; never read the system light theme
  or add a light palette. The palette is graphite/daylight: neutral paper is
  gone, the fill is colourless daylight, and chroma appears only for rank/rust.
  The three-tank launcher is `ic_launcher_foreground`; the crest is not the icon.
- Lora/Raleway are bundled (res/font + assets/licenses, SIL OFL 1.1). Do not add
  a runtime font download or a Google Fonts request. No tracked-capital labels
  below 12sp except the 320dp/200% component caption (7sp base = 14sp physical).
- Home is a near-black page with one full-width graphite shelf, day counts above
  the glass, a Chronicle row and a filled 48dp action on the shelf; no gradient
  masthead, wordmark, average line, fill meter or full-width mint CTA.
- `allowBackup` defaults to true. Set it false and ship both
  `backup_rules.xml` and `data_extraction_rules.xml`; one flag is not enough on
  Android 12+.
- "No network" is a claim about the merged manifest, not the source manifest.
  Add a build check that fails on `INTERNET`.
- Do not copy chatsweep's Gradle `9.0-milestone-1`. Pin stable Gradle/AGP/Kotlin.
- Copy code only from MIT, Apache-2.0, BSD or GPL-3.0-or-later, and keep the
  notice. GPL-3.0-only code and NC assets are reading material.
- There is no screenshot framework. The phone is the visual proof; the five Home
  states plus the 90-day champion, the 60-day banneret and both delete dialogs
  are a manual matrix.
- **Any screenshot is cropped to the app window before it is kept.** The status
  bar leaks the carrier, SIM, Wi-Fi, battery and clock; the nav pill is harmless
  but the top strip never stays. On the 1080-wide phone:
  `adb exec-out screencap -p > raw.png && convert raw.png -gravity North -chop 0x140 shot.png`.
  Check it by eye; a remaining strip means crop more. Store screenshots already
  follow this.
- **Never screenshot the real record.** The phone holds real data: replace the
  log with a generated one, capture that, then restore the real file byte for
  byte and compare the checksum. Captures in `design/local/` are generated data
  only.
  Keep one device screenshot pass. The 320dp/10-tank six-digit day count and the
  200% text case were checked on the TECNO (API 33) on 2026-12-12, which found a
  clipped day count and a keyboard-covered Save; both are fixed. That pass does
  not cover Android 15/16 edge-to-edge enforcement or API 26–28 system bars.
- The merged manifest carries AndroidX's signature-level
  `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`. It is not a runtime permission and
  not a network path. The gate forbids `INTERNET`; it does not claim zero
  permissions.
- The launcher icons live in `mipmap-anydpi` because minSdk is 26; a `-v26`
  folder is flagged as obsolete.
- The signing properties are read only if the file exists; a malformed file
  fails the build rather than producing an unsigned release by accident.
- The 4+ tank line is arithmetic (“each one is a smaller part of the rank”), not
  advice; 10 is the hard maximum. Setup appends vessels.
- Per-vessel delete is a whole-file filter through `readForWrite` and the atomic
  save: require the setup, drop the vessel's events, keep survivor unknown lines
  byte-for-byte. A read-only or corrupt file refuses before bytes move. The last
  vessel is delete-everything: empty the file after a typed habit-name
  confirmation. Do not tombstone; do not leave orphan lines.
- `seq` after a delete is `max(survivor seq)+1`; it is not globally monotonic and
  replay does not need it to be.
- Setup's `Started on` date defaults to today, allows any past date and rejects
  the future. The start is immutable; the glass caps at 90 and the rank line
  carries the real mean. A backdated start above 90 can lose a tank without
  losing the rank, and the fall says so.
- Setup's **How it works** dialog explains the vessel, the tanks, the slip, the
  ladder, the 90-day glass and the local record. Keep it factual, with a plain
  example (a habit with parts), no advice, no streak language and no private
  case.
- v1 migrates in memory: known v1 events become v2 on the next save; unknown v1
  lines stay v1 byte-for-byte; mixed files are accepted; a v3 line is read-only.
- The public repository is generic. Do not put the private motivating case in
  docs, fixtures, tests or commit messages. Keep it out of the repository.
- The display name, package id and repository are `unhook`.

## Do not

- No network permission, analytics, ads, notifications, accounts, or new
  permissions without asking. No light theme: the app is dark-only by decision.
- No runtime dependency beyond `kotlinx-serialization-json` without asking.
- No plant, illustration pack, branch rig, Rive, Lottie or 3D pipeline.
- No debt, scar, cooldown or hidden rank penalty at the floor.
- No daily check-in, nudge, achievement badge, streak hero, or advice. Silence is
  neutral. The rank crest is a state indicator, not a collectible.
- No medical or efficacy claims. The app reflects a record and a title; it does
  not treat, cure, or prescribe.
- No real personal data in screenshots, fixtures, or tests.
- No private-case naming in the public repository.
- Do not generate or export a release key without asking.
