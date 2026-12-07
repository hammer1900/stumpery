# The seal shows the mean's place inside its rank

Status: accepted 2026-12-07. Amends the seal clauses of ADR 0008 and 0009 and
the seal sentence of ADR 0011. The tank glass stays an absolute 90-day scale
(ADR 0014).

## Context

ADR 0008 made the seal's interior light `mean / 60`: the vessel's absolute mean,
the same scale as the glasses. ADR 0008 also rejected a within-rank meter,
because it would duplicate a fill the tanks already drew.

The record now has two facts that the absolute glass does not show: how far the
mean is inside the current rank, and when a promotion resets that position. The
user asked for that pacing. Putting it in the tanks failed twice:

- **Per-tank rank fill.** At 7/7/0 the two full tanks cap and wait; the rank is
  the mean, so they cannot promote alone. At the promotion they carry their
  surplus into the new band and do not empty.
- **A shared fill in every tank.** It repeats one number up to ten times; a
  slipped tank either holds light at zero days or jumps when it reaches the
  band.

Both models also put a rank on a tank, which the vessel model does not support.
The rank belongs to the vessel.

## Decision

- The tank glasses stay absolute: `min(days / 90, 1)` with the existing
  meniscus, the seven ticks at 3/7/12/20/30/45/90, and the day numbers.
- The seal's interior is the mean's position inside the current rank:
  `Ladder.fill(mean, rank) = (mean − threshold(rank)) / (next − threshold)`,
  clamped to 0..1; champion is 1. It uses the fractional mean, not
  `floor(mean)`.
- The seven arms use `Ladder.topDays`, so they keep the ladder's full arc while
  the glass has its own scale. The arms light cumulatively to the rank; the
  interior carries the position.
- The seal resets **near** the bottom of a new rank; it is not exactly empty
  when the mean is fractional. A fall that changes the rank can raise it. The
  rank word, the arms, the emptied tank and the lost days carry the loss.
- The seal snaps to its new value; no animation.
- The seal is the only within-rank meter. The tanks are absolute, so this does
  not add a second rendering of the same quantity: it replaces the old
  `mean / 60` light with information no glass carries.

## Consequences

- At 30/30/30 the vessel is a knight, the tanks are one third full and the seal
  is empty. At 45/45/45 the tanks are one half full and the seal is empty.
- A slip that drops 40/40/10 (knight, 0%) to 40/40/0 (squire, two thirds) fills
  the seal while a tank goes dark and an arm goes out.
- A slip that keeps the rank never raises the seal: 45/45/10 (one fifth) to
  45/45/0 (empty) at knight.
- Banneret is the longest rung (45 → 90); its seal advances one forty-fifth per
  day, about 0.7dp at 56dp. Check it on the phone.
- Tests cover the fractional boundary, the 7/7/0 sequence, the rank-held slip,
  the brighten-on-fall and `Ladder.topDays`.
- The seal's KDoc no longer says `mean / 60`; the docs, glossary and AGENTS are
  amended.

## Alternatives rejected

- **Per-tank rank fill.** Surplus that never drains; 7/7/0 waits forever.
- **A shared rank fill in every tank.** One number repeated; the average line
  ADR 0008 rejected; a slipped tank jumps.
- **`floor(mean)`.** Exactly empty at a promotion, but hides up to a full day
  of progress; at 6.9 it says three quarters when the mean is 97.5%.
- **Keep `mean / 60`.** No rank pacing; the early rungs barely move the light.
- **A stored high-water mark.** The app derives every value; no hidden state.
