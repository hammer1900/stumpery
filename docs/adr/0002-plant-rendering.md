# A staged plant drawn from pure geometry

Status: **superseded by ADR 0005 (2026-12-05).** The plant rendering is
historical; the vessel is now the hero.

## Context

The plant has to show one to five branches, their cut stumps, a recovery state,
and years of history on a 320 dp phone at 200% font size. Two obvious approaches
both fail:

- **Proportional growth** is legible for a week and a black blob after two years.
  Logarithmic compression helps the silhouette and destroys the feeling.
- **Raster stage art** needs one drawing per stage per combination of branch
  states, which is 5 × 2⁵ before cut branches, recovery buds and dead plants.

The drawing also must be derived from the log, not hand-authored per user, and it
must be testable without a device.

## Decision

- **Separate the state from the drawing.** `PlantView` is a small derived value:
  stage, whether the plant is dead, and for each branch its name, days held, and
  state (live, recovering with days remaining, cut, or part of a dead plant).
  `PlantGeometry` is a pure Kotlin function that turns `PlantView` into a list of
  segments, leaves and buds. Compose `Canvas` only draws that list.
- **Five stages:** seed, sprout, sapling, young tree, mature. Stage comes from
  feed, defined in ADR 0001. A stage is a state, not a measurement.
- **Branch length is qualitative within a stage.** A live branch is drawn short,
  medium or long from its own days held relative to the stage, never linearly.
  The exact number is shown in the branch list and the herbarium, not inferred
  from the drawing.
- **Cut branches keep their stump.** For the first six held days a small bud is
  drawn; on the seventh the shoot returns and the branch is live again. The
  stump stays as a scar.
- **Dead plants are drawn pressed** in the herbarium, never as a standing corpse
  on the home screen.
- **Determinism.** All jitter is seeded from `plantId` and `branchId` through a
  small SplitMix64 implemented in the module. `kotlin.random.Random(seed)` is not
  used: Kotlin does not promise the algorithm stays fixed across releases. No
  unseeded `Random`, no time-dependent layout, no animation in v1. The same log
  produces identical floats.
- **Static in v1.** A stage change redraws; nothing moves continuously. This is
  also the reduced-motion answer: there is no motion to disable.
- **Layout.** The plant sits in a fixed-aspect box, at least 320 dp wide. The
  branch list scrolls below it. At large font sizes the box may shrink or scroll;
  nothing overlays the list and no content is hidden behind a fixed bar.
- **Accessibility.** The drawing is a summary, never the only carrier. A text
  list of every branch with its name, days held and state is always present. The
  Canvas has a content description naming the stage and the number of live
  branches. State is carried by shape and stump, not colour alone.
- **Tests.** `PlantGeometry` is JVM-tested for purity, determinism, bounds, no
  NaN or negative values, one to five branches at 320 dp, each cut/recovery/dead
  state, and identical output for the same replay.

## Alternatives rejected

- **Proportional lengths.** Honest as a chart, unreadable as a plant after a
  month, and it turns the drawing into a score.
- **Raster stage art.** Combinatorial, hand-maintained, and it cannot show an
  arbitrary branch count without new drawings.
- **Lottie or video.** An asset per state, not derived from the record, and it
  fights the "same log, same plant" rule.
- **3D or clay rendering.** Expensive to produce, harder to keep accessible, and
  it adds no honesty the vector drawing lacks.

## Consequences

- The plant is expressive, not quantitative. A mature plant says "mature", not
  "day 214".
- Exactness lives in the branch list and the herbarium. That is where the user
  reads the record.
- The seven-day bud and the three qualitative lengths are art rules that need
  tuning; changing them is allowed without a new ADR. Changing the stages or the
  feed rule is not.
- A rendering bug can make a live plant look dead. The text list is the check, and
  the geometry tests cover the state mapping.
