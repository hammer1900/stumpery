# One plant, user-named branches, an append-only record

Status: **superseded by ADR 0005 (2026-12-05).** The plant model is historical;
the vessel and rank model replaced it before any code was written.

## Context

Habit apps usually reduce a habit to one counter. That is convenient and it
lies: a habit with several distinct behaviours gets one failure event, chosen by
the developer, and everything else is discarded. The user loses the distinctions
they actually live in, and the record stops being a record.

This app records instead. It does not diagnose, advise, or claim to know which
behaviour causes which. The user names the branches and declares their order.
The app draws that structure back.

This repository is public, so the motivating case is not written down here. The
model is generic and the tests use neutral branch names.

## Decision

### The organism

- There is **one active plant** at a time, identified by a `plantId`.
- A plant has **one to five branches**. Each branch has a user-written name, an
  optional slip definition, a position in the user's declared order, and a
  creation date.
- A plant is planted once. It is never reset. A new plant after a death is a new
  generation with a new id.
- Planting after a death is **explicit**. The app never plants a seed on its own.
  The setup may be prefilled from the previous plant's branch names, and the user
  confirms or edits it before the new plant starts.

### Events

The event log is the only truth. All state is derived by replay.

- Events are ordered by `(localDate, seq)`, not by insertion order.
- An event is `{v, id, kind, plantId, localDate, seq, ts, data}`. `localDate` is
  the chosen calendar date as an ISO string. `ts` is the wall-clock time used
  only for the undo window.
- Kinds: `planted`, `branchAdded`, `branchRenamed`, `slipDefinitionChanged`,
  `slip`, `slipUndone`.
- Events that are impossible are rejected at entry, not stored and ignored:
  a date in the future; a date before the branch existed; a slip on a branch that
  is still cut; a second slip on the same branch on the same date; any event for
  a dead plant except the explicit deletion.
- Deleting everything is the one operation that rewrites the file: it erases the
  events after a deliberate confirmation. There is no per-plant erase in v1.

### Holding, cutting, regrowing

- A branch is **held on a day** when it exists and has no slip on that day.
- A **slip** cuts the branch. The slip day is not a held day. The branch's
  current run ends there; the severed part becomes a specimen labelled with the
  branch name, the days reached, and the cut date. The name and definition are
  snapshotted into the specimen so later renames do not relabel the past.
- A cut branch **regrows after seven held days**. Until then it is not alive and
  the stump is visible.
- A branch is **alive on a day** when it has never been cut, or when at least
  seven days have passed since its latest slip. (If it is cut again before the
  shoot returns, the seven days start over.)
- The **plant dies on the first day on which no branch is alive**. The death date
  is the latest cut date in the killing sequence. Death is terminal: no event
  recorded after the undo window may revive that plant.
- Consequence: with **one branch, the first slip kills the plant**. Onboarding
  says so. A one-branch plant has no redundancy; that is the model, not a bug.

### Slips that come in a chain

- Recording a slip may offer, for each other branch, a single optional note: "did
  this one follow?" The answer is stored on the slip event as a follow-up note in
  the user's words.
- A follow-up note is an **annotation**. It never cuts a branch, never feeds,
  never kills. The user records the other slips separately if they want them in
  the record.
- Later the app may quote the user's own notes back ("you noted these followed").
  It never reports a correlation as a finding of its own.

### Growth

- **Feed** is accumulated live branch-days. A branch feeds while it is alive.
  The first run of a branch starts at its creation; after a slip it feeds again
  from the day the shoot returns.
- Feed never decreases, so a stage never regresses. A cut branch can make a plant
  look smaller without taking a stage away.
- **Stages** are `seed`, `sprout`, `sapling`, `young tree`, `mature`. Initial
  thresholds: 7, 30, 90 and 180 feed units. They are tuning values, not promises,
  and are never shown as a number.
- More living branches means more feed per day, so the plant grows faster when all
  branches are held together. This is a mechanic with a shape, not a neutral
  observation. The app does not claim otherwise, and it never tells the user to
  add branches.

### Undo

- A recorded slip can be undone for sixty seconds. The undo appends a
  `slipUndone` event; the original slip stays in the log and replay ignores it.
  An undo can revive a plant that the slip killed, because replay treats the slip
  as never having happened. After the window, death is terminal.

### Honesty

- "Honest" means faithful to what the user records. The app cannot detect a slip
  that is never entered, and it never infers one.
- There is no daily check-in. A day with no slip is held. Silence is neutral, and
  a user who stays away keeps a growing plant.
- No single number is presented as the truth. Days held are per branch, exactness
  lives in the herbarium, and the plant is a state.

## Alternatives rejected

- **One counter per habit.** Cheapest, but it forces the developer to choose the
  failure event and discards the rest of the record.
- **Three separate plants.** Says the behaviours are unrelated, which is as much
  a claim as saying they are one.
- **Permanent wilt instead of death.** No stakes; the herbarium loses its meaning.
- **Automatic replant.** Invents a plant the user did not start, and makes the
  death look like a loop rather than an event.
- **Daily check-in to validate a held day.** Turns the app into a clock and
  punishes absence, which is the opposite of the point.
- **Judging slips by the written definition.** The definition is the user's
  sentence, not a rule the app applies.

## Consequences

- The app is generic in public. The motivating case stays out of the repository.
- A one-branch plant is fragile by design.
- The drawing is not a measurement. Exactness is in the days held and the
  specimens.
- A user who stops reporting keeps a large plant. The app is a mirror for the
  willing, not a supervisor.
- The event log is small and replay is cheap; the model is fully JVM-testable.
- The seven-day shoot and the stage thresholds are starting values; changing them
  must be a deliberate ADR amendment, because they change what a slip costs.

## Open, deferred

- Long-term correction of a mis-dated slip beyond the undo window.
- Removing a branch without deleting the plant.
- Deleting a single archived plant rather than everything.
- Whether a new plant copies the old branch names by default.
- Exact stage thresholds and shoot delay after user testing.
