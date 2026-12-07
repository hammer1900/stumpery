# The Haiku shelf chosen

Status: accepted 2026-12-06; **amended by ADR 0010** for phone-only visual
proof, **ADR 0011** for the graphite/daylight palette, the drawn-down launcher,
dark-only and the name, **ADR 0013** for the seal’s within-rank light and
**ADR 0014** for the 90-day cell glass. The **layout** remains: full-width shelf, day
counts above, names below, a filled action, and the seven radial clock arms.
The glass scale is 90 days (ADR 0014); the rank/fill formulas and every model,
storage and privacy rule remain.

## Context

Three visual candidates were installed on the TECNO KJ6 (360×820, dark, API 33)
on 2026-12-06 and compared with the same generated eight-vessel record:

- the senior paper page (`25c198c`);
- the Haiku shelf (the Haiku build from the shadow snapshot);
- the paper-page refinement with an ink/lamplight palette.

The user chose the Haiku shelf, green included. The 2026-12-06 refinement and
the ink/lamplight palette were rejected.

## Decision

### Home

- The paper page keeps the habit name as the switcher, the rank word and the
  fact on paper. Below them is one **full-width dark shelf** with a 28dp top
  radius, running to the navigation bar.
- The day counts sit **above** each glass; the component names sit **below**.
  The one action is a **filled 48dp pill on the shelf**: paper/ink in light,
  night/cream in dark. It is not the outlined action of the rejected refinement.
- The names-only switcher, History and New vessel stay in the name menu.

### Vessel and seal

> ADR 0014 replaces this outline with the cell and the 90-day scale; the shelf
> layout below remains.

- One glass per tank, measured against the 90-day scale. One to
  three tanks draw in one row; four to ten in two rows of at most five.
- The glass keeps 22dp shoulders, a 3dp base, the glow/sage/moss fill, a 1.5dp
  meniscus, a left specular, seven etched ticks on the inner left edge and a 1dp
  rim stroke. A 4dp shelf lip sits under the row.
- The day counts are 18sp above the glass; the component names are 12sp below,
  dropping to a 7sp base at 200%. The full name stays in the accessible summary.
- The crest is **56dp**: a dark plate, a plain ring in the rank colour, seven
  rungs on a 270° arc at 3/7/12/20/30/45/90 lit to the current rank, and an
  interior glass whose light is the **mean's position in that rank** (ADR 0013).
  Gold at banneret and champion;
  rot at prisoner with a crack; sage through the middle. The rank word stays.

### Palette

- Paper light `#F4F1E8`, night `#121813`; shelf `#17201A` / `#080B09`; glass
  `#232E26` / `#151C17`; glow `#BBD6A8` / `#C3DDB0`; sage `#8FA98F` / `#9BB59A`;
  moss `#4F6F52` / `#6F8F6A`; gold `#9C7A22` / `#D6B76A`; rot `#4A514B` /
  `#596159`.
- The light in the glass is the only saturated thing on the page. Rust remains
  reserved for irreversible destructive actions (the together and delete
  confirmations), not for data or empty tanks.

### Verification

- The five Home states are the phone-review matrix: 360×800 light knight,
  320×640 dark 200% banneret, split one-empty squire, all-empty prisoner,
  champion. The states do not change. There is no screenshot framework and no
  stored screenshots (ADR 0010).
- The 48dp touch targets, the merged-manifest gate and the buildSrc fix remain.

## Consequences

- The chosen visual is the green paper/glass shelf. The ink/lamplight palette and
  the paper-page refinement are not adopted.
- The model and storage are untouched; the record, rank and vessel tests remain
  valid.
- The comparison builds (`.senior`, `.haiku`, `.palette`) are development
  artifacts, not release artifacts. The app package remains
  `io.github.hammer1900.unhook`.
- Device checks still owed: window insets and system bars, 320dp/200%, the fall
  and undo, 2/10 tanks, TalkBack and an API 35/36 edge-to-edge check.

## Alternatives rejected

- **The paper-page refinement** — day counts under the glass, a 44dp wax
  medallion and an outlined action. Rejected by the user after the phone
  comparison.
- **The ink/lamplight palette** — cream paper, soot case, indigo wax and amber
  glass. Rejected; the green palette is the chosen one.
