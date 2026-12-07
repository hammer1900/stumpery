# Graphite, daylight and the drawn-down mark

Status: accepted 2026-12-07. Supersedes the palette, launcher, light-mode and
name clauses of ADR 0009. The Haiku shelf layout — full-width shelf, day counts
above the glass, names below, a filled on-shelf action — remains. The in-app
seal keeps its seven radial clock arms; ADR 0013 changes the interior light and
ADR 0014 the tank outline.

## Context

The green palette was rejected after the phone comparison. A second pass tried
cream/soot/indigo/amber; it did not land either. The final direction is
**graphite and daylight**: a near-black page, a graphite shelf, a colourless
fill, and chroma only where it names a state. The user also chose a new launcher
mark over the rejected bird, chain, jar and glass concepts, and fixed the name
as **unhook**. The light theme was rejected; the app stays dark.

## Decision

### Identity

- Display name: **unhook**.
- Package id: `io.github.hammer1900.unhook` (permanent from the first release).
- Repository: `hammer1900/unhook`.
- Keystore: `~/.android/unhook.jks`; alias `unhook`.
- The previous working name and package are historical; they are not the
  release identity.

### Dark only

- The app always uses `DarkPalette`. It does not read the system light theme and
  has no light palette. The status and navigation bars are dark with light icons.
- The window background, splash and Compose theme are dark in both system modes.

### Palette

- Page `#131315`; surface `#1D1D20`; text `#ECEDEF`; muted `#A5A6AD`; line
  `#35353B`; shelf `#08080A`; on-shelf `#F4F5F7`; glass `#222227`.
- Fill: `#FFFFFF` meniscus, `#D3DCE6` body, `#8695A8` base.
- State colours on the dark material: steel `#9DB4CC` through the middle ranks,
  gold `#D9B45C` at banneret/champion, oxidised iron `#8F7673` at prisoner,
  rust `#E58A70` only for an irreversible destructive action (the together and
  delete confirmations).
- No brand green. Chroma is not decoration; it names rank or an irreversible
  act.

### The mark

- The launcher is the **drawn-down three-tank mark**: a circle cut into three
  upright tanks; two full, one partly emptied. Flat `#1D1D20` background,
  `#F4F5F7` mark. One path, adaptive and monochrome, legible at 48dp. No text,
  bird, chain, sunrise, gradient or gloss.
- The in-app crest is separate: a graphite plate, a plain ring, the seven radial
  **clock arms** and the interior light at the mean's position in the rank
  (ADR 0013). The arms keep their geometry; their colours change with the
  palette. The launcher mark is never put inside the crest.
- Wordmark: `unhook` in Lora Medium, lowercase, converted to outlines for the
  store; no customised hook letterforms.

### Screens

- Home is a near-black page with one full-width graphite shelf; the day counts
  sit above the glass and the component names below; the action is a daylight
  fill on the shelf. Setup, the Record/Fall dialogs and the Chronicle use the
  same dark tokens; the Chronicle is a ledger, not a colour-coded story.
- The five Home states are the phone matrix, all dark: 360×800 knight, 320×640
  200% banneret, split one-empty squire, all-empty prisoner, champion.

## Consequences

- The green paper and the light theme are gone. The app is dark-only by decision.
- The three-tank mark is the launcher; the clock-arm seal is the in-app crest.
  The old glass/bird/jar concepts are retired.
- The package id and repository are fixed; moving them later is a new install.
- The suite remains 111 JVM tests plus the 7 buildSrc gate tests. There is no
  screenshot framework; the phone is the visual proof.
- Existing progress and per-vessel delete are separate product work (ADR 0012);
  time-of-day is still next.
