# unhook

**The quiet record of the days you stay away.**

One vessel for each thing you are stepping away from. Each tank is one app, drink or source. A slip empties one tank and leaves the others; the rank is the average.

<p align="center">
  <img src="docs/images/01-vessel.png" width="230" alt="A Social media detox vessel at knight, with four tanks: Instagram 32 days, TikTok 30, X 28 and YouTube 30.">
  <img src="docs/images/03-ninety-days.png" width="230" alt="A Sobriety vessel at champion: five tanks at 90 days, the crest ringed in gold.">
</p>

## The vessel

One vessel holds one thing you are staying away from, and that thing has parts. Social media detox is Instagram, TikTok, X and YouTube. Sobriety is beer, wine, spirits, bars and parties. Split gives the vessel 2 to 10 tanks, one per part.

Each tank keeps its own count above the glass. The rank under the name is the average of those counts, not the best tank. Several vessels share one log; the switcher at the top moves between them, and a vessel can be deleted from it. Deleting the last vessel asks for its habit name.

## The slip

<p align="center">
  <img src="docs/images/02-slip.png" width="320" alt="The fall screen after a slip on Chocolate: knight to soldier, 40 days lost, 16.7 days average, undo open for 58 seconds.">
</p>

A slip empties one tank. The other tanks keep their days, so one bad evening does not erase the whole record. The rank falls to what the new average says.

The fall screen shows the tank, the days it took and the rank before and after. Undo stays open for a minute. A slip on an already empty tank is written down and moves no rank.

## The record

<p align="center">
  <img src="docs/images/04-chronicle.png" width="320" alt="The Sugar chronicle: Chocolate lost 40 days and fell from knight to soldier, Soda held the rank at soldier, Candy fell from freeman to peasant.">
</p>

Each vessel keeps its own chronicle, newest first: the date, the tank, the days lost, and the rank before and after. A slip recorded with a past date is written at that date and the chronicle is recomputed. An undo removes the entry. Nothing is stored as a streak; the chronicle is read from the log each time.

## The start

<p align="center">
  <img src="docs/images/05-setup-top.png" width="330" align="top" alt="Setup, top: split or together, the habit name, and the start date.">
  <img src="docs/images/06-setup-bottom.png" width="330" align="top" alt="Setup, bottom: the tank count, the component names, and the Begin action.">
</p>

Setup runs once per vessel. Name the habit, name the parts, choose split or together, and set the date you began. A past date is allowed, so you can start from the day you actually stopped and record the slips that came before. How it works explains the model from the same screen.

Split is the default. Together is a single tank and a cliff: a slip empties the vessel and the rank is prisoner. Setup says so and asks you to confirm.

## The model

The rank is the highest rung whose threshold is at or below the average of the tank days.

| Rank | Average held days |
| --- | ---: |
| prisoner | 0 |
| peasant | 3 |
| freeman | 7 |
| soldier | 12 |
| squire | 20 |
| knight | 30 |
| banneret | 45 |
| champion | 90 |

All tanks empty is prisoner. The floor clamps; nothing is carried as debt, scar or cooldown. The glass beside a tank is a 90-day scale, and the day count continues above it. The crest is the vessel seen from above: its seven arms mark the rank, and its interior light shows where the average sits inside that rank.

| Mode | Split | Together |
| --- | --- | --- |
| Tanks | 2 to 10 | 1 |
| A slip | empties one tank, the rest keep their days | empties the vessel, the rank is prisoner |
| Chosen | by default | confirmed at setup |

## What it will not do

- No targets, reminders, streaks, badges, advice or programme.
- No built-in preset; you name the habit and its parts.
- No accounts, network permission, analytics, ads or cloud backup.
- No streak number presented as the truth.
- No debt, scar, cooldown or hidden penalty at the floor.
- No plant, illustration pack, branch rig, Rive, Lottie or 3D.

## Privacy

The record is one local event log in the app's private storage. The app has no `INTERNET` permission and asks for no runtime permissions, so it cannot send the record anywhere. The log is not encrypted; the device lock and the app sandbox are the boundary. There is no import.

## Building

JDK 17 (or a newer JDK targeting 17) and Android SDK platform 36.

```sh
./gradlew testDebugUnitTest     # the JVM tests
./gradlew assembleDebug         # APK, with the merged-manifest gate
./gradlew check                 # tests, detekt, lint, the gate
```

The record, rank and storage decisions are in [`docs/adr/`](docs/adr/); the model is in [`docs/brief-v2.md`](docs/brief-v2.md); the current state is in [`docs/state.md`](docs/state.md). The release key is at `~/.android/unhook.jks`; without `~/.android/unhook-signing.properties` the release variant is unsigned, which is what F-Droid wants.

## Also

[ChatSweep](https://github.com/hammer1900/chatsweep) — a WhatsApp media cleaner
for Android that shows where the storage went.

## Status

Version 0.1.0 is on GitHub. The package id is `io.github.hammer1900.unhook`. The licence is GPL-3.0-or-later; see [`LICENSE`](LICENSE).

The app is a record, not medical advice. It does not treat, cure or prescribe.
