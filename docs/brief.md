# Stumpery — v1 brief

Status: reconciled after the domain and build grills, 2026-12-05. Pre-code.
Working name; package id provisional. Durable decisions are in ADR 0001–0003.

## One line

A quiet Android record of a habit you are stepping away from: one plant with
branches you name, and a herbarium that keeps what actually happened.

## The model

- One active plant, one to five user-named branches, in the user's declared
  order. Each branch may carry the user's own sentence for what counts as a slip.
- A slip cuts that branch. The cut part becomes a specimen labelled with the
  branch name, the days reached and the date. The rest of the plant is untouched.
- A cut branch regrows a shoot after seven held days. The plant dies on the first
  day no branch is alive. Death is terminal once the undo window passes; the next
  plant is planted explicitly and may be prefilled from the old branch names.
- Growth is feed: accumulated live branch-days, in five stages. More living
  branches, faster growth. No number, no multiplier, no hero streak.
- No daily check-in. A day with no slip is held. Silence is neutral and never
  counts as a slip.
- A slip can be undone for sixty seconds. After that it stands; the herbarium is
  permanent.

## Screens

1. **Onboarding** — one to five branches: name, optional slip definition, order.
   A one-branch plant has no redundancy and dies on its first slip; say so here.
   One line: nothing is uploaded.
2. **Home** — the staged plant; a list of branches with days held and state
   (live, recovering, cut); "planted <date>"; an entry to the herbarium; "record
   a slip". If the plant is dead, show it pressed with "plant a new seed".
3. **Record a slip** — pick a branch, pick a date (today by default; never the
   future, never before the branch existed, never a branch that is still cut),
   optional follow-up notes ("did this one follow?"), confirm, then a sixty-second
   undo. Follow-up notes never cut anything.
4. **Herbarium** — cut branches and dead plants, grouped by plant, with
   snapshotted labels. Nothing here is inferred from the drawing.
5. **About and settings** — export the record (SAF), delete everything (typed
   confirmation), crisis resources (opens the browser), privacy statement,
   licence, version.

## Non-goals for v1

- No notifications, widgets, accounts, sync, analytics, ads, network permission.
- No daily check-in, reminders, badges, streak number, advice, programme or
  medical claim.
- No app lock, import, animation, multiple live plants, per-plant deletion.
- No F-Droid listing; metadata may exist, application waits for public history.
- No Google Play.

## Tech

Kotlin, Jetpack Compose, JDK 17, compile/target SDK 36, minSdk 26. Package
`io.github.hammer1900.stumpery` (provisional). GPL-3.0-or-later.

- Storage: one local JSONL event log, whole-file atomic rewrite, replay-derived
  state (ADR 0003).
- Base: `cortinico/kotlin-android-template` (MIT), trimmed to one module; retain
  the notice (ADR 0004).
- Dependency: `kotlinx-serialization-json` only.
- Backup: `allowBackup="false"` plus both exclusion rule files.
- Network: none. A build check fails on `INTERNET` in the merged manifest.
- Plant: pure `PlantGeometry` plus a Compose Canvas, static in v1 (ADR 0002).
- Dates: the chosen `LocalDate` is stored; never derived from an instant.
- Tests: [`testing.md`](testing.md).

## Acceptance

- A user can start with one branch, stay away for a week, and return to a larger
  plant.
- A slip entered late, dated before later events, replays identically to the same
  log written in order.
- A slip can be undone inside sixty seconds and the plant, death and herbarium
  return exactly to the prior state.
- A one-branch plant dies on its first slip, and onboarding said it would.
- The merged manifest has no `INTERNET`, and `allowBackup` is false.
- Every screen works at 320 dp width, dark mode, 200% font, with no content
  behind a fixed bar, and the branch list is readable with the plant shrunk.
- Export writes a file that is the canonical log.
- No private-case wording in the repository, tests, fixtures or commit messages.

## Open, deferred

- Name and package id, before the first release.
- Long-term correction beyond the undo window.
- Removing a branch without deleting the plant.
- Deleting one archived plant.
- Stage thresholds and the seven-day shoot after use.
- Import and encrypted export.
- App lock.
- Crisis-resource link and its locale behaviour.
