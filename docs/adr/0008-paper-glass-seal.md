# Paper, glass and the seal

Status: accepted 2026-12-05; refined 2026-12-06; **amended by ADR 0009**,
**ADR 0010**, **ADR 0011** (palette), **ADR 0013** (the seal’s interior is
within-rank) and **ADR 0014** (a 90-day glass; the tank is a cell). The
refinement below (day counts under the glass, wax medallion, outlined action)
was rejected after the phone comparison; ADR 0009 selects the Haiku shelf
instead, and ADR 0010 retires Paparazzi and the stored goldens. The rank/fill
model remains; the paper material and the 60-day scale do not. This ADR supersedes the Home visual clauses of ADR 0007 (the gradient
hero, the pip signet, the fill meter, the full-width mint action) and the
fill/glow drawing in ADR 0005.

## Context

The v2 screens were functional but still read as a chart on a website: three
normalised bars with three redundant scales, a dashed average line with a
bordered tag, a pips-in-a-ring crest that read as a battery, a full-width
gradient header with a faint wordmark, and a mint CTA with a 14dp shadow. A
senior design review (the critique is the source for this ADR) found the idea
right but the material absent: paper was a background colour, glass a gradient
rectangle, light a mint fill.

A second senior pass on 2026-12-06 found the remaining chart read: day counts
floated above the glass, the dark medallion still looked like a dial, the white
pill was the loudest thing on the page, and the niche was a flat slab. The
refinement below moves the labels under the glass, turns the seal into a wax
medallion, quiets the action to an outline and gives the niche a back light and
a top shadow.

## Decision

> The 2026-12-06 refinement below (day counts under the glass, wax medallion,
> outlined action) was rejected after the phone comparison; ADR 0009 selects the
> Haiku shelf. The rank model remains; the paper material is replaced by ADR
> 0011 and the glass is 90 days by ADR 0014.

### The material

- A paper page with one dark niche. The habit name and the rank sit on the page
  in ink at a 24dp gutter; the vessel lives in a full-width near-black niche
  (top radius 24, square bottom at the navigation bar) that runs from below the
  rank to the quiet action. The niche is a recess: a faint moss back light, a
  28dp top shadow and a 120dp floor shadow, all drawn in Compose.
- The light in the glass is the only saturated thing on the screen. The dark
  theme is the same page with paper swapped for night.
- No gradient masthead, no wordmark, no fill meter, no third colour band. The
  status bar belongs to the page.

### The glass

- The vessel is measured against the **90-day scale**, not against the fullest
  tank and not against the rank. A 30-day tank is a third of a glass.
- One glass per tank, with the same 20dp shoulder / 4dp base: a dark glass
  field, a 14dp inner shadow at the rim, a vertical fill from glow to sage to
  moss, a 1.6dp meniscus, a specular on the inside left, and seven etched ticks
  at 3/7/12/20/30/45/90 on the inner right edge.
- Under the shelf lip, each glass keeps a specimen label: the component name in
  Raleway at 12sp over its day count in Lora at 16sp. At 200% the name drops to
  a 7sp base and the count to a 9sp base; the full name stays in the accessible
  summary. The day counts are no longer a row floating above the glass.
- The empty tank is the same glass with nothing in it. Rust is not used for
  empty tanks or data; it is reserved for an irreversible destructive action
  (the together confirmation and the delete confirmation).
- No average line, no average tag. The mean appears once, in the rank line:
  `35 days · 3 tanks`.

### The seal

- The crest is the vessel seen from above, not a separate badge. A 44dp wax
  medallion in the rank colour, with seven notches cut into the rim and lit to
  the current rank, and a dark glass eye whose light is the **mean's position in
  the rank** (ADR 0013) with the same meniscus. The medallion is stamped: a 1.5dp offset shadow, an inner
  bevel and no outer plate.
- Gold only at banneret and champion; rot at prisoner with a crack; sage through
  the middle. The rank word stays beside the seal. The pips are retired.
- The rank/fill formulas remain in `record/` and the fill is derived. ADR 0013
  changes the seal's light to the within-rank fill: the tanks are now absolute,
  so the seal is the only within-rank meter, not a second one.

### Type

- Lora (serif) and Raleway (sans) are bundled, SIL OFL 1.1. Six styles: habit
  name 34/40, rank 24/30, section 20/26, body 15/23, day 16/20, label 12/16.
  Nothing below 12sp at font scale 1, except the 320dp/200% component caption
  which drops to an 7sp base (14sp physical) to keep the name on one line.
- No tracked-capital labels except the launcher/wordmark if one returns. Section
  labels are sentence case. All tracking is expressed in sp; the display uses
  −0.3sp.

### Screens

- **Home:** name (the name is the switcher, with a 12dp chevron and a 48dp
  target), rank and fact on paper; the seal; the niche with the specimen labels;
  a quiet 48dp **outlined** pill at the bottom right. The switcher menu lists
  vessels, History and New vessel.
- **Setup:** line fields instead of boxes, a two-row mode group with a selected
  tint, a compact `− 3 +` stepper, inline component fields, and the 4+ line in
  ink-2 (it is arithmetic, not an error). The together and delete confirmations
  keep rust.
  The Begin is the one filled pill.
- **Chronicle:** a date rail with a hairline and dots; the date, the tank (20),
  the lost days with only the number struck, and a one-line rank pill. Back sits
  at the 24dp gutter; the habit name is the title.
- **Record / Fall:** the date is `5 Dec 2026`, not an ISO scrubber; the fall
  title is the rank change, the held number is the only struck text, the new
  rank and the before mean are stated, and the current vessel is a 110dp glass
  with no captions. Undo is the primary action.
- Five Home goldens remain, at real heights. Previews cover the screens and the
  seal at prisoner/knight/champion.

### Rhythm

- 4dp base; 4/8/12/16/24/32/48. Page gutter 24. Radius 24 for the niche, 24 for
  dialogs, 16 for menus, 20/4 for tanks, pill for the actions. Elevation 0 on
  page content, 8 on menus, platform on dialogs; no decorative shadow on the
  action.

## Consequences

- The vessel is honest about absolute days: a 3-day tank is a sliver beside a
  90-day tank, which the old max-normalised glass hid.
- The crest carries two facts at once: the rank (lit rim notches) and the light
  (the mean's position in that rank). The rank word remains the accessible
  signal.
- The 320dp/200% caption has a documented exception to the 12sp floor; the full
  name remains in the accessible summary and the slip chooser.
- The old fill meter is gone; the rank/fill derivation and its tests stay.
- The 10-tank grid is compressed by design; the 4+ line is the warning.

## Alternatives rejected

- **Max-normalised tanks.** The tallest always touches the rim; the chart lies
  about 3-day tanks.
- **The average line/tag.** It was the loudest element and duplicated the rank
  line.
- **Pips in a ring.** It read as a battery.
- **A gradient masthead.** It read as a website.
- **A full-width mint CTA.** It treated a confessional action as growth
  marketing.
- **A second meter for the within-rank fill.** Superseded by ADR 0013: once
  the tanks became absolute, the within-rank fill is not a second meter of the
  glass; the seal is the only one.
