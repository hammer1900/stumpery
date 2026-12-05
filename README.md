# Stumpery

> Working name. The release name and package id are not final. This repository
> is pre-code: decisions and documents only, no application yet.

A quiet Android record of a habit you are stepping away from, where the record is
a vessel of light and a title you can lose.

## How it works

- **One vessel, one or three tanks.** Keep the habit together as a single tank, or
  split it into three components, each with its own tank of clean days.
- **The rank is the average of the tanks.** The ladder is prisoner, peasant,
  freeman, soldier, squire, knight, banneret, champion. The title is derived from
  the tanks, never stored.
- **A slip empties one tank.** The average falls and the title falls with it. One
  empty tank at a rank gate costs one rank; the ladder is spaced for that.
- **All tanks empty is prisoner.** The bottom.
- **The floor clamps.** At peasant, a second empty tank has nowhere lower to go.
  Nothing is stored as debt or a scar; the days that were lost are written down
  and crossed out.
- **Fill and glow.** A rank that is nearly full glows; a rank that is empty is
  matte and rotten. The glow is the fill, not the title. A prisoner close to
  peasant is already glowing.
- **The chronicle** keeps every slip and every title lost, with the days and the
  date. It is the honest record, not a scoreboard.
- **No daily check-in.** A day with no slip is a held day. The app never asks you
  to confirm a good day.

## What it will not do

- No plant, illustration pack, branch rig, Rive, Lottie or 3D.
- No daily check-in, notifications, reminders, badges, advice or programme.
- No accounts, network permission, analytics, ads or cloud backup.
- No streak number presented as the truth.
- No debt, scar, cooldown or hidden penalty at the floor.

## Privacy

The record is one local event log in the app's private storage. The app has no
`INTERNET` permission, so it cannot send anything anywhere. Export is a file you
choose to write. The log is not encrypted; the device lock and the app sandbox
are the boundary.

## Names

- Working name: **Stumpery**.
- Provisional package id: `io.github.hammer1900.stumpery`.

Both are decided before the first release and recorded in
[`docs/state.md`](docs/state.md). The package id becomes permanent with the
first install.

## Building

There is no build yet. The record, rank and storage decisions are in
[`docs/adr/`](docs/adr/). When code starts: Kotlin, Jetpack Compose, JDK 17,
compile/target SDK 36, minSdk 26.

## Licence

GPL-3.0-or-later. See [`LICENSE`](LICENSE).
