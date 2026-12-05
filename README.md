# Stumpery

> Working name. The release name and package id are not final. The first slice
> is implemented: setup, Home, the vessel, recording a slip and the fall. There
> is no release yet.

A quiet Android record of a habit you are stepping away from, where the record is
a vessel of light and a title you can lose.

## How it works

- **One vessel, one or three tanks.** Split is the default: three components,
  each with its own tank of clean days. Together is one tank and a cliff by
  construction; it needs an explicit confirmation.
- **The rank is the average of the tanks.** The ladder is prisoner, peasant,
  freeman, soldier, squire, knight, banneret, champion. The title is derived from
  the tanks, never stored. It is a motivational frame, not a method or treatment.
- **A slip empties one tank.** The average falls and the title falls with it. In
  split mode, with equal tanks, one empty at a gate costs one rank from peasant to
  knight. Uneven tanks can fall further; the fall screen shows the actual means.
- **All tanks empty is prisoner.** The bottom.
- **The floor clamps.** At peasant, a second empty tank has nowhere lower to go.
  Nothing is stored as debt or a scar; the days that were lost are written down
  and crossed out.
- **Fill and glow.** A rank that is nearly full glows; a rank that is empty is
  matte and rotten. The glow is the fill, not the title. A prisoner close to
  peasant is already glowing. Champion is always full; a new rung starts dark.
- **The chronicle** is derived from the log: every slip and every title lost, with
  the days and the date. A late slip recomputes it; an undone slip disappears. It
  is the record, not a scoreboard.
- **No daily check-in.** A day with no slip is a held day. The app never asks you
  to confirm a good day.

## What it will not do

- No plant, illustration pack, branch rig, Rive, Lottie or 3D.
- No built-in habit preset; the user names the tanks.
- No daily check-in, notifications, reminders, badges, advice or programme.
- No accounts, network permission, analytics, ads or cloud backup.
- No streak number presented as the truth.
- No debt, scar, cooldown or hidden penalty at the floor.

## Privacy

The record is one local event log in the app's private storage. The app itself
has no `INTERNET` permission and asks for no runtime permissions, so it cannot
send anything anywhere. The crisis link in About opens your browser, which is a
different app. Export is a file you choose to write; there is no import in v1, so
an export is not a restore path. The log is not encrypted; the device lock and
the app sandbox are the boundary.

## Names

- Working name: **Stumpery**.
- Provisional package id: `io.github.hammer1900.stumpery`.

Both are decided before the first release and recorded in
[`docs/state.md`](docs/state.md). The package id becomes permanent with the
first install.

## Building

JDK 17 (or a newer JDK targeting 17) and Android SDK platform 36.

```sh
./gradlew testDebugUnitTest     # the JVM tests
./gradlew assembleDebug         # APK, with the merged-manifest gate
./gradlew recordPaparazziDebug  # rewrite the four Home goldens
./gradlew verifyPaparazziDebug  # verify them
./gradlew check                 # tests, detekt, lint, the gate
```

The four goldens are in `app/src/test/snapshots/images`. Paparazzi is test-only
and never ships. The record, rank and storage decisions are in
[`docs/adr/`](docs/adr/); the current state is in [`docs/state.md`](docs/state.md).
There is no signing key yet: without `~/.android/stumpery-signing.properties`
the release variant is unsigned, which is what F-Droid wants.

## Licence

GPL-3.0-or-later. See [`LICENSE`](LICENSE).
