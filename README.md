# unhook

> Display name: **unhook**. Package id: `io.github.hammer1900.unhook`;
> repository: `unhook`. v2 is implemented: several vessels, a habit name, 2–10 tanks, the slip/fall flow,
> the migration and the Chronicle. The first release is `0.1.0` on GitHub.

A quiet Android record of the habits you are stepping away from, where each
habit is a vessel of light and a title you can lose.

## How it works

- **Several vessels, one per habit.** Each has a required habit name, its own
  tanks, rank and chronicle. A names-only switcher moves between them.
- **Split is the default: 2–10 tanks.** Three is the default and ten the hard
  maximum. Four or more states plainly that each tank is a smaller part of the
  average. Together is one tank and a cliff by construction; it needs an explicit
  confirmation.
- **The rank is the average of the tanks.** The ladder is prisoner, peasant,
  freeman, soldier, squire, knight, banneret, champion. The rank is derived from
  the tanks, never stored. It is a motivational frame, not a method or treatment.
- **A slip empties one tank.** The average falls and the rank falls with it. With
  three equal tanks, one empty at a gate costs one rank from peasant to knight.
  With two or four or more, or uneven tanks, the fall is whatever the average
  says; the fall screen shows the actual means.
- **All tanks empty is prisoner.** The bottom.
- **The floor clamps.** At peasant, a second empty tank has nowhere lower to go.
  Nothing is stored as debt or a scar; the days that were lost are written down
  and crossed out.
- **Light and the seal.** The glass is a 90-day scale; the day count continues
  above it. The crest is the vessel seen from above: seven radial clock arms light
  to the current rank, and the interior light is the mean's position inside that
  rank. Gold at banneret and above; champion is full; each arm starts dark. The
  tanks are the absolute record; the seal is the rank position, not a second
  meter of the glass. The app is dark-only; the palette is graphite/daylight and
  the launcher is the drawn-down three-tank mark.
- **The chronicle** is derived per vessel from the log: every slip and every
  rank lost, with the days and the date. A late slip recomputes it; an undone
  slip disappears. Newest first. It is the record, not a scoreboard.
- **No daily check-in.** A day with no slip is a held day. The app never asks you
  to confirm a good day.

## What it will not do

- No plant, illustration pack, branch rig, Rive, Lottie or 3D.
- No built-in habit preset; the user names the components.
- No daily check-in, notifications, reminders, achievement badges, advice or
  programme. The crest is a rank state, not a collectible.
- No accounts, network permission, analytics, ads or cloud backup.
- No streak number presented as the truth.
- No debt, scar, cooldown or hidden penalty at the floor.

## Privacy

The record is one local event log in the app's private storage. The app itself
has no `INTERNET` permission and asks for no runtime permissions, so it cannot
send anything anywhere. You can delete a vessel from its switcher, and Setup
takes the date you started. The repository has export methods, but the About,
export and crisis UI is not built yet. There is no import, so an
export will not be a restore path. The log is not encrypted; the device lock and
the app sandbox are the boundary.

## Names

- Display name: **unhook**.
- Package id: `io.github.hammer1900.unhook`.
- Repository: `unhook`.

The display name is fixed; the package id is permanent with the first install.

## Building

JDK 17 (or a newer JDK targeting 17) and Android SDK platform 36.

```sh
./gradlew testDebugUnitTest     # the JVM tests
./gradlew assembleDebug         # APK, with the merged-manifest gate
./gradlew check                 # tests, detekt, lint, the gate
```

There is no screenshot framework; the five Home states are checked on a phone.
The record, rank and storage decisions are in [`docs/adr/`](docs/adr/); the
current model is in [`docs/brief-v2.md`](docs/brief-v2.md); the state is in
[`docs/state.md`](docs/state.md).
The release key is at `~/.android/unhook.jks`; without `~/.android/unhook-signing.properties`
the release variant is unsigned, which is what F-Droid wants.

## Licence

GPL-3.0-or-later. See [`LICENSE`](LICENSE).
