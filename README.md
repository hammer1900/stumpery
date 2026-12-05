# Stumpery

> Working name. The release name and package id are not final. This repository
> is pre-code: decisions and documents only, no application yet.

A quiet Android record of a habit you are stepping away from. One plant with
branches you name, and a herbarium that keeps what actually happened.

## How it works

- **One plant at a time.** You name one to five branches, each a behaviour that
  matters to you, in your own order. Each branch can carry your own sentence for
  what counts as a slip.
- **A slip cuts that branch.** The rest of the plant is untouched. The cut
  branch is pressed into the herbarium with the days it reached and the date.
- **A cut branch stays severed until you have held it for seven days.** Then a
  new shoot comes back from the stump.
- **If every branch is cut before any of them has come back, the plant dies.**
  It is pressed whole, and you plant the next seed yourself. A plant with one
  branch has no redundancy: its first slip ends it.
- **The plant grows in stages** (seed, sprout, sapling, young tree, mature), fed
  by the branches that are alive. More living branches, faster growth. No score,
  no multiplier, no hero number.
- **There is no daily check-in.** A day is held until you record a slip. The app
  never asks you to confirm a good day.

## What it will not do

- No account, no network permission, no analytics, no ads, no notifications.
- No advice, no programme, no medical claims.
- No erasing the past. A slip is a specimen, not a reset.
- No single streak number presented as the truth.
- No cloud backup. Android backup is switched off.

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

There is no build yet. The record model, rendering and storage decisions are in
[`docs/adr/`](docs/adr/). When code starts: Kotlin, Jetpack Compose, JDK 17,
compile/target SDK 36, minSdk 26.

## Licence

GPL-3.0-or-later. See [`LICENSE`](LICENSE).
