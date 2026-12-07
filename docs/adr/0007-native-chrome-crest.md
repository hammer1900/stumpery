# Native chrome and the rank crest

Status: accepted 2026-12-05. Amends the Home visual, golden and preview clauses
of ADR 0004 and the Home/crest clauses of ADR 0005. **Amended by ADR 0008** for
the paper page, the glass, the seal and the bundled type; **amended again
by ADR 0009** for the chosen Haiku shelf; **amended by ADR 0010** for phone-only
visual proof; **amended by ADR 0013** for the seal’s within-rank light and
**ADR 0014** for the 90-day cell. The edge-to-edge and native-dialog decisions still apply.

## Context

The first slice rendered Home as a paper column with a floating dark card, a
duplicate table and A/B/C captions. On the phone it read as a web page. The user
wants the component names in the vessel, a habit-name headline, and a rank mark
that is not a shield with a word under it. The app also targets SDK 36, so
Android 15+ already enforces edge-to-edge; the first slice never handled insets.

## Decision

### Edge-to-edge

- `enableEdgeToEdge` in `MainActivity`, `SystemBarStyle.auto` with the paper and
  night scrims. The status bar sits on paper/night and keeps the theme’s icon
  appearance; the dark hero starts below it. No per-screen icon hacks.
- `Scaffold` content is inset from the top bar and the pinned bottom bar;
  `navigationBarsPadding` on the bar; `imePadding` on Setup. No content sits
  behind a bar.

### Home

- Habit name is the headline; the rank is the crest and the word beside it.
  The top row is the wordmark, the History action and the vessel switcher
  (names only, plus New vessel).
- The crest is a signet: a ring, an arc for the fill within the rank, and
  `rank.ordinal` interior pips (0 for prisoner with a crack, 7 for champion).
  The rank word stays for accessibility and for the quiet tone. No assets, no
  icon dependency.
- The vessel is the body. One to three tanks draw in one row; four to ten draw
  in two rows of at most five, with adaptive widths and a minimum of 8 dp gaps.
  Day counts above, component names below (two lines, ellipsis at 200%).
- The average line is drawn per row at the same fill fraction; the label appears
  once. The vessel is one accessibility node with the full habit name, every
  tank name and day count, the rank and the average.
- The bottom action is pinned: a filled “Record a slip” button above the
  navigation bar. The content is inset by the bar.
- The old tank table and the held-day footnote are removed from Home. The
  held-day sentence moves to Setup, where it is stated once.

### Setup and the flow

- Setup is a native form: radio rows for Split/Together, a required habit name,
  a tank count stepper (2–10), optional component names and the one factual 4+
  line. The together cliff confirmation remains. A Cancel returns to Home when a
  vessel exists; on first launch Setup is the only screen.
- Record a slip, the fall and the already-dark confirmation stay native
  `AlertDialog`s. The fall adds the habit name, the current vessel, the lost days
  crossed out, the together sentence and the undo. No full-screen dialog and no
  back-arrow dependency.
- The fall’s undo is reopened on load when the latest slip’s persisted `ts` is
  still inside the window.

### Chronicle

- A screen with the vessel’s habit name, a Back text action and a newest-first
  list of derived slips. No new icon dependency, no new runtime dependency.

### Verification

- Five Home goldens at real phone heights: 360×800 light knight, 320×640 dark
  font 2 banneret, split one-empty squire, all-empty prisoner, champion. The tall
  320×1000 canvas is retired.
- Previews for the built screen states (Home light/dark, 2/3/10 tanks, Setup,
  the record/fall dialogs, the Chronicle, the crest at three ranks).
- The device pass is interim: the TECNO at 360×820, dark, API 33, plus a
  320 dp / 200% pass. The ADR 0004 release pass and an API 35 edge-to-edge check
  are still owed.

## Consequences

- The goldens now include the chrome because Home owns the Scaffold.
- Paparazzi cannot see window insets, dialogs or system bars; the device pass is
  the only proof of those.
- The crest’s pips are a second encoding of the rank; the word stays, so colour
  is not the only signal.
- The 10-tank case is deliberately compressed; the 4+ line is the warning.

## Alternatives rejected

- **Full-screen record flow.** It loses the platform dialog’s back, insets,
  focus and scrim, needs an icon we do not have, and cannot be snapshotted.
- **Shield with a word.** It is the complaint.
- **Icons from a new library.** A new dependency needs asking; draw the two
  small marks in Compose.
- **Four goldens at 320×1000.** It hid the height problem; the phone is 640–820
  dp tall.
