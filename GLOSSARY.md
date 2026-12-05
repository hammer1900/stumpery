# Glossary

Terms are fixed here and used with these meanings in code, tests, ADRs and UI
copy.

- **Active plant** — the one plant that can receive events. There is at most one.
- **Plant** — one organism, identified by a `plantId`. A plant is planted once,
  grows, and either lives or dies; it is never reset. A new plant after a death
  is a new generation with a new id.
- **Generation** — the number or id that distinguishes one plant from the next.
- **Branch** — one behaviour the user names, for example "Example one" or "late-night
  scrolling". A plant has one to five branches. A branch belongs to exactly one
  plant.
- **Branch order** — the user's own ordering of branches. It is the user's claim
  about what feeds what. The app never asserts or changes it.
- **Slip definition** — an optional sentence the user writes per branch: what
  counts as a slip for them. It is shown when recording, and is not applied by
  the app.
- **Slip** — one recorded event that a branch was not held on a calendar day.
  A slip cuts the branch.
- **Held** — a branch with no slip on that day. "Days held" is the length of the
  current run: the number of calendar days from the run's start to the cut date,
  or to today if it is still held. A branch created on 1 January has 0 days held
  on 1 January and 1 on 2 January. A slip on the creation day records 0.
- **Cut** — the state of a branch after a slip. The branch is severed; the stump
  stays visible; the severed part becomes a specimen.
- **Shoot** — the regrowth from a cut branch. It appears after seven consecutive
  held days. Until then the branch is not alive.
- **Stump** — the visible remains of a cut branch before its shoot returns.
- **Alive** — a branch that has never been cut, or whose latest slip is at least
  seven days old. A cut branch is not alive until its shoot returns.
- **Specimen** — a cut branch or a dead plant preserved in the herbarium. Its
  label is snapshotted at creation and does not follow later renames.
- **Herbarium** — the archive of specimens. It is the history. Nothing is removed
  from it except by deleting a plant and its history.
- **Plant death** — the moment no branch is alive. The death date is the date of
  the last cut. Death is terminal after the sixty-second undo window: no later
  event may revive the plant.
- **Planting** — the explicit act that starts a plant. It never happens
  automatically after a death.
- **Stage** — the plant's visual maturity: seed, sprout, sapling, young tree,
  mature. A stage is a state, not a measurement.
- **Feed** — accumulated live branch-days since planting, counted in elapsed
  days like days held. A branch created on 1 January has fed 0 units on
  1 January and 1 on 2 January. One living branch for one elapsed day adds one
  unit. Feed never decreases, so a stage never regresses.
- **Stage threshold** — the feed needed to reach a stage. Initial values: 7, 30,
  90 and 180 units. Tunable, and not shown as a number to the user.
- **Follow-up note** — the user's optional note that other branches also slipped
  at the same time. It is an annotation in the user's words. It never cuts a
  branch by itself.
- **Undo window** — sixty seconds after recording a slip during which it can be
  undone. After that the slip stands.
- **Day** — the user's local calendar date, stored as an ISO `LocalDate`. It is
  never derived from an instant at render time.
- **Event log** — the append-only JSONL file that is the source of truth. All
  plant state is derived by replaying it.
- **Undo** — the sixty-second window after a slip during which it can be undone.
  The undo is appended as a `slipUndone` event; the original line stays, but
  replay ignores the slip. After the window the slip stands.
