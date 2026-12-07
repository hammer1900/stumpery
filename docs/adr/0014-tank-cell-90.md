# The tank is a 90-day cell

Status: accepted 2026-12-07. Amends the glass scale of ADR 0008, the tank shape
of ADR 0009, the "only its colours change" sentence of ADR 0011 and the 60-day
cap of ADR 0012. The seal's within-rank light is ADR 0013.

## Context

The glass was a 60-day scale with seven ticks at 3/7/12/20/30/45/60 and a
two-thirds/top-half vocabulary. The user asked for **90 days per tank**, so the
glass and the ladder share one top. The tank also read as a plain rounded tube;
the user wanted it to read as a cell.

A full battery metaphor was rejected: the app's words are vessel, tank, days,
fall and lost days; its ranks are titles, not badges; it records a set of tanks,
not one streak. A shape treatment keeps the language.

## Decision

### The scale

- The glass is a **90-day scale**: `fill = min(days / 90, 1)`.
- The ladder tops at **champion 90**. The rungs are 0, 3, 7, 12, 20, 30, 45,
  90; the gaps are 3, 4, 5, 8, 10, 15, 45 days.
- The seven ticks are at 3/7/12/20/30/45/90. The 90 tick is the rim.
- The day count continues above 90; the glass caps. The rank line carries the
  real mean. Above 90 the vessel is champion.
- The seal's arms use `Ladder.topDays` (90), not the glass constant; the arc
  stays full.
- Setup's How it works explains the model and that a tank fills to 90 while the
  day count continues.

### The cell

- One outline per tank: squared shoulders with radius
  `min(6dp, 0.2 × width)`, a centered terminal nub 40% of the body width and 3dp
  tall with a 1dp top radius, and a 1dp rim. No metal cap.
- No internal bars. Three bars read as a charge level: as in the reference they
  are all covered by 30 days, as equal thirds they add a 20-day unit that means
  nothing, and as rank segments they collide with the ticks. The ticks are the
  only internal lines.
- The nub is outside the glass and never fills. The fill and meniscus are
  unchanged; an empty tank is the same cell unlit. No glow, no animation.
- The launcher and crest are unchanged. The launcher's three tanks have no nubs;
  that small mismatch is accepted.
- Copy stays `vessel`, `tank`, `days`, `fall`, `lost days`. Do not add `charge`,
  `drain` or `dead`.

### The overflow reserve is parked

An above-90 reserve that a slip spends before the tank was designed but is
**not built** (parked 2026-12-07). Today a slip empties the tank regardless of
how far above 90 it was; the days above 90 are only the counter above the
glass. If the reserve returns, it needs its own decision, replay rule and tests.
It is not a hidden counter and not a debt; it is a future idea.

## Consequences

- A 60-day tank is **two thirds** of the glass and a **banneret**; a 90-day tank
  is full and a **champion**. A 300-day tank is full; the rank line says 300.
- The last rung is 45 days. Banneret's seal advances one forty-fifth per day.
- The old “60 days is full” and “90 is capped” examples become “90 is full” and
  “120 is capped”.
- The 10-tank/320dp layout keeps two rows of five; the nub costs 3dp of height.
- Tests: 90 is full, 60 is two thirds, 120 and 300 are capped; champion at 90;
  `Ladder.topDays`; the cell is Canvas-only, so the phone is the visual proof.
- The docs, glossary, AGENTS, state, brief, testing and README are amended.

## Alternatives rejected

- **Keep the 60-day glass.** The ladder and the glass had a 60 top; the user
  asked for 90.
- **A 90-day glass with a 60-day champion.** A champion tank would sit at two
  thirds of its own glass; the two tops should agree.
- **Three bars.** They read as charge and collide with the ticks.
- **A full battery rebrand.** `cell`, `charge`, `dead` would make a quiet record
  a gadget, and the ranks are titles, not battery levels.
- **Rewire's 47-step, 1000-day ladder.** It fits one streak; a vessel of tanks
  loses a tank on a slip, so the long single-streak ladder does not fit. The 90
  cap and the other tanks are the shape.
- **The overflow reserve now.** Parked, not rejected; it changes the core slip
  rule and needs its own decision.
