# The vessel, the average and the fall

Status: accepted 2026-12-05. Supersedes ADR 0001 (record model) and ADR 0002
(plant rendering). ADR 0003 (storage) and ADR 0004 (base) still apply.

## Context

The plant model asked for a modular botanical rig: one organism, one to five
branches, per-branch cut and recovery states, five stages, and a silhouette that
was both honest and legible. It was beautiful and it was too much art and
engineering for a five-screen app.

The user's real insight is different. A plain day counter feels like nothing; a
title feels like identity. At thirty days the title is quiet because the user is
living. At the fall it is the only thing that speaks. The app is therefore built
around a **title that can be lost**, not a plant that grows.

## Decision

### The vessel

- One vessel. **Together**: one tank. **Split**: three tanks, one per component
  the user names. A tank holds the clean days since that component's last slip.
- The vessel has no other state. There is no branch graph, no art asset, no
  per-branch rig, no animation in v1.

### The rank

- The rank is the **average of the tanks**, floored, read against the ladder:

  | Rank | Name | Days |
  |---|---|---|
  | R0 | prisoner | 0 |
  | R1 | peasant | 3 |
  | R2 | freeman | 7 |
  | R3 | soldier | 12 |
  | R4 | squire | 20 |
  | R5 | knight | 30 |
  | R6 | banneret | 45 |
  | R7 | champion | 60 |

  Names and the top thresholds are provisional. The spacing matters: each rung
  from peasant to knight is at most two-thirds of the next, so one empty tank at
  a gate costs exactly one rank.

- The rank is **derived from the event log on read**. It is never stored as a
  mutable streak. A late slip rewrites the past correctly.

### The fall

- A slip empties one tank. That tank goes to zero; the other tanks keep their
  days. The average falls; the rank is recomputed.
- **All tanks empty is 0, prisoner.**
- **One empty at a gate** costs one rank: knight 30 → 20 squire; squire 20 →
  13.3 soldier; soldier 12 → 8 freeman; freeman 7 → 4.7 peasant; peasant 3 → 2
  prisoner.
- **Two empty at knight** average 10, which is freeman: three ranks, not two.
  This is accepted. It is a steep slide, not the bottom.
- **The floor clamps.** At peasant, two empties average 1 and three average 0;
  both are prisoner. Nothing is stored as debt, scar, cooldown or hidden
  counter. The lost days are recorded and shown crossed out.
- **A slip on an already-empty tank** changes nothing in the rank; it is logged,
  and the screen says the tank was already dark. It is not double-charged.
- **Three empties on different days** step the rank down three times. Three on
  the same day recompute once to the same final state. The chronicle keeps the
  path.

### Fill and glow

- The fill within the current rank is
  `(average - threshold(rank)) / (threshold(next) - threshold(rank))`, clamped
  to 0..1.
- Empty is matte, ashen, rotten. Nearly full glows. The glow is the fill, not the
  title: a prisoner close to peasant already glows, and a knight at the floor of
  the rank does not.
- A slip drains the affected tank; the title crossfades once to the new rank.
  Downward changes settle quietly. No red, no shake, no reward-sounding audio.

### Modes

- **Together** is one tank. A slip empties it, so the rank is prisoner. This is a
  cliff by construction and is stated at setup. There is no second column to
  slide down.
- **Split** is three tanks. A slip empties one, and the average gives the slide.
  This is the only mode where the fall is gradual.

### The chronicle

- Every slip records the tank, the date, the days that tank held, and the rank
  before and after. The chronicle is the honest record; it is not a scoreboard.
- The fall screen names the lost title, the days, the tank and the date, and
  shows the vessel as it is now. It does not advise, cheer, or say "start again".
- A sixty-second undo appends a `slipUndone` event; replay ignores the slip and
  restores the rank and fill exactly.

### No daily check-in

- The user records slips only. A day with no slip is a held day. There is no
  daily confirmation, no notification and no streak number.

## Alternatives rejected

- **The plant rig.** Too much art and engineering; the state space was the
  product instead of the app.
- **Weakest tank sets the rank.** One empty tank is a total cliff, and the
  peasant-with-two-empty case cannot exist.
- **One rank per empty tank (the ladder walk).** It gives exact counts, but the
  rank becomes a separate walk from the light. A slip near the top of a rank can
  preserve progress and return in one clean day, and the title can sit higher
  than every tank. The title and the vessel stop agreeing.
- **Debt, scar or cooldown at the floor.** Invisible state and a visible
  accusation. The lost days are already the record; a second penalty is shame
  with a mechanism.
- **Two-stage fall (drain the fill, then drop a rank).** It duplicates the
  cushion the average already provides and needs hidden bookkeeping.
- **The original ladder with squire at 21.** One empty at knight averages 20,
  which would be two ranks. The spacing is part of the rule, not a detail.

## Consequences

- The rank can fall several ranks when two tanks empty at knight. That is the
  accepted price of keeping title and light as one thing.
- Combined mode is a cliff. The setup screen must say so in one sentence.
- The ladder spacing is a constraint on every future threshold. Changing a rung
  can break "one empty, one rank" at that gate.
- The top rungs (banneret, champion) are less regular; the one-empty guarantee is
  stated for peasant through knight.
- There is no art pipeline. The vessel is Compose geometry: tanks, fill, crest,
  glow. Paparazzi can snapshot it.
- The chronicle is the memory. The title is derived; the lost days are the truth.

## Open

- Final rank names and the top of the ladder.
- The exact wording of the combined-mode contract and the fall screen.
- Whether the app offers a private habit preset or stays generic.
- Export and delete-everything details.
