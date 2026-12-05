# Repository survey

Researched 2026-12-05, pre-code. Metadata verified with the GitHub API; the code
and model notes come from reading the repositories. Nothing was cloned or copied.
Stars are a signal, not the verdict: licence, tests, activity and fit decided.

## Verdict

No full app is the base. Start from one template, add one runtime dependency, and
read the rest.

## Base

| Repo | Licence | ★ | Pushed | Why |
|---|---|---|---|---|
| [cortinico/kotlin-android-template](https://github.com/cortinico/kotlin-android-template) | MIT | 1,917 | 2026-12-03 | AGP 8.13.2, Kotlin 2.5.0, compileSdk 36, detekt/ktlint, JVM tests, pre-merge CI |

Take: fork at a pinned commit, trim to one `app` module, set minSdk 26, retain the
MIT notice. It has no F-Droid metadata, no signing setup and no merged-manifest
gate.

Alternatives considered:

- **Android Studio Empty Compose Activity** — less to remove, but no CI, lint or
  test setup.
- **[android/nowinandroid](https://github.com/android/nowinandroid)** (Apache-2.0,
  ★22,165) — a showcase, not a base: Hilt, Room, Firebase and network are
  load-bearing.
- **[FossifyOrg/Commons](https://github.com/FossifyOrg/Commons)** (GPL-3.0, ★161)
  — drags Room, Glide, Joda and Gson and has no tests. Borrow hygiene, not code.
- **`offa/android-foss-template`** — does not exist (404).

## Runtime dependency

[Kotlin/kotlinx.serialization](https://github.com/Kotlin/kotlinx.serialization) —
Apache-2.0, ★5,953, v1.13.0. JSON codec only.

Avoided: Room (machinery for "all events"), Okio (at minSdk 26 it wraps
`Files.move(ATOMIC_MOVE)` and does not fsync), `kotlinx-datetime` (`java.time` is
API 26), Jimfs (cannot model power loss), `jsonl-serialization` (0.1.0 alpha, no
tests).

## Plant

No repo to build on. Write a small pure-Kotlin generator; every candidate produces
emergent branches, and Stumpery needs declared ones.

| Repo | Licence | ★ | Use |
|---|---|---|---|
| [igr/gart](https://github.com/igr/gart) | BSD-2-Clause | 221 | Node/parent structure and seeded-RNG discipline; branch count is emergent |
| [phrag/SobrieTree](https://github.com/phrag/SobrieTree) | GPL-3.0-or-later | 0 | Deterministic single-stem View painter; silhouette reference |
| [V9vek/Fractal-Trees](https://github.com/V9vek/Fractal-Trees) | none | 39 | Avoid: no licence, all rights reserved |

`SobrieTree` is the 0-star case worth taking seriously: 150 readable lines, a
deterministic painter, and a matching licence. Stars did not decide.

## Domain references

| Repo | Licence | ★ | Take | Avoid |
|---|---|---|---|---|
| [iSoron/uhabits](https://github.com/iSoron/uhabits) | GPL-3.0 | 10,482 | Input vs derived entries; `UNKNOWN ≠ NO` | Score/streak headline, check-in |
| [FriesI23/mhabit](https://github.com/FriesI23/mhabit) | Apache-2.0 | 1,734 | Negative-habit semantics; skip is not failure | Score decay, targets, sync |
| [brandonp2412/Quitter](https://github.com/brandonp2412/Quitter) | MIT | 203 | Closed runs keep their length; calm empty state | In-place reset, milestones |
| [Jinjinov/OpenHabitTracker](https://github.com/Jinjinov/OpenHabitTracker) | GPL-3.0 | 314 | Pure clock-free date logic; accessibility | C# stack, scope, bus factor |
| [seaglade/Sobriety](https://github.com/seaglade/Sobriety) | GPL-3.0 | 107 | Slip closes an attempt, history kept | Timestamps, no tests, dead project |
| [codewithdipesh/Habitized](https://github.com/codewithdipesh/Habitized) | GPL-3.0 | 83 | Compose calendar layout (unverified) | Stored derived streaks |
| [HabitRPG/habitica-android](https://github.com/HabitRPG/habitica-android) | GPL-3.0, assets CC-BY-NC-SA | 1,845 | Nothing | Gamified pressure; NC assets unusable |

## Hygiene references

- [Kunzisoft/KeePassDX](https://github.com/Kunzisoft/KeePassDX) — GPL-3.0-or-later
  in its headers, ★7,825. Proof that an offline app can ship with no `INTERNET`;
  Views + Room, no CI.
- [beemdevelopment/Aegis](https://github.com/beemdevelopment/Aegis) — GPL-3.0,
  ★13,706. `AtomicFile` usage and a version guard that refuses newer files.
- [FossifyOrg/Gallery](https://github.com/FossifyOrg/Gallery) — GPL-3.0-only,
  ★4,000. fastlane/F-Droid metadata shape and a reproducible-build workflow, not
  code.
- [android/gradle-recipes](https://github.com/android/gradle-recipes) — the
  merged-manifest task shape. GitHub shows no licence metadata; use the API idea
  and write the task, do not copy code.

## Visual tooling

| Tool | Licence | ★ | Use |
|---|---|---|---|
| [cashapp/paparazzi](https://github.com/cashapp/paparazzi) | Apache-2.0 | 2,647 | JVM snapshots of real Compose screens; chosen for v1 |
| [takahirom/roborazzi](https://github.com/takahirom/roborazzi) | Apache-2.0 | 1,097 | JVM snapshots through Robolectric, with interaction; fallback |
| [excalidraw/excalidraw](https://github.com/excalidraw/excalidraw) | MIT | 136,923 | Flow sketches, only if needed |
| [penpot/penpot](https://github.com/penpot/penpot) | MPL-2.0 | 63,167 | Open-source hi-fi design, SVG |
| [wandb/openui](https://github.com/wandb/openui) | Apache-2.0 | 22,818 | Prompt-to-web UI, exploration only |
| [abi/screenshot-to-code](https://github.com/abi/screenshot-to-code) | MIT | 81,577 | Screenshot-to-HTML, exploration only |

No tool here fixes a weak asset. The plant is a separate art problem: a fixed
stage pack or a commissioned modular kit. A wireframe tells you where things sit;
Paparazzi tells you what Compose actually renders.

## Rejected as a base

- Full habit apps: one counter per behaviour, stored streaks, daily check-ins,
  notifications, and far more surface than five screens.
- Now in Android: Hilt, Room, Firebase, analytics, network.
- StreetComplete: network-first, KMP, huge.
- SimpleMobileTools: archived, superseded by Fossify.
- Habitica: gamification, Realm, non-commercial assets.

## Licence notes

- Code may be combined from MIT, Apache-2.0, BSD-2/3 and GPL-3.0-or-later into
  this GPL-3.0-or-later app. Retain every notice and record the source and commit.
- GPL-3.0-**only** repositories are reading material unless the project
  deliberately relicenses.
- Non-commercial assets are unusable.
- The template's MIT notice must survive the fork, even though the app is GPL.
