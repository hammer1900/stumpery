# unhook — v2 brief

Status: implemented 2026-12-05; visual choice 2026-12-06. Supersedes the
one-vessel/three-tank parts of the v1 brief. ADR 0006 (model and schema v2),
ADR 0007 (native chrome, edge-to-edge and the crest) and ADR 0009 (the chosen
Haiku shelf) are the decisions; ADR 0008 holds the paper/glass material; ADR
0003 still governs storage.

## One line

A quiet Android record of the habits you are stepping away from: each habit is a
vessel of light with a name, one or more tanks, and a rank that can be lost.

## The model

- **Many vessels, one log.** Each habit is its own vessel with its own tanks,
  rank and chronicle. A switcher moves between them. The switcher shows names
  only; it is navigation, not a dashboard of ranks.
- **Every vessel has a required habit name.** Split: the habit name is the
  collective name and the tank names are its components. Together: one
  habit/tank name, no second name.
- **Split is the default.** 2–10 tanks; the default is 3 and 10 is the hard
  maximum. Four or more shows one factual line: each tank is a smaller part of
  the average. It is arithmetic, not advice, and it does not block.
- **Together is one tank and a cliff.** It keeps the explicit confirmation.
- A vessel is immutable in mode, tank count, tank ids, start date and habit
  name. A new habit is a new vessel. Tank names stay cosmetic; there is no habit
  rename in v2.
- **The rank is the average of the tanks**, read against the ladder:
  `0 prisoner · 3 peasant · 7 freeman · 12 soldier · 20 squire · 30 knight ·
  45 banneret · 90 champion`. Names and the top rungs remain provisional.
- **The one-empty promise is a three-tank property.** In split with three equal
  tanks at a gate, one empty costs one rank from peasant through knight. With
  two or four or more, the fall is whatever the average says; the fall shows the
  actual before and after means. Every doc example names its tank count.
- **All tanks empty is prisoner. The floor clamps.** No debt, scar, cooldown or
  hidden counter. Lost days are recorded, not stored as a penalty.
- **The glass is a 90-day scale.** A 30-day tank is a third, 60 is two thirds,
  90 is full; the day count continues above 90. There is no average line or tag;
  the mean appears once in the rank line.
- **The crest is the vessel seen from above:** a seal whose interior light is
  the mean's position inside the current rank and whose seven radial clock arms
  light to the current rank. Gold at banneret and above; the rank word stays, so
  state is not carried by colour alone. The tanks are absolute; the seal is the
  rank position, not a second meter of the glass.
- **No daily check-in.** A day with no slip is held. The app records slips; it
  does not ask for good days.

## Schema v2

- `SCHEMA_VERSION = 2`.
- `setup` data: `{mode, name, tanks:[{id,name}]}`. `name` is required and
  non-blank. Split has ids `0..n-1` with 2 ≤ n ≤ 10; together has one.
- Multiple setup events are allowed, one per `vesselId`. A second setup for the
  same vessel fails closed. `setup` appends; it never replaces the log.
- v1 migrates in memory: known v1 events become v2 on the next save; unknown v1
  kinds stay byte-for-byte at v1; mixed files are accepted. A v1 split vessel
  gets the habit name `Vessel`; a v1 together vessel keeps its single tank name.
- `seq` is global; replay sorts by `(localDate, seq, id)` and groups by
  `vesselId`. Event ids are global.
- A line with `v > 2` makes the whole file read-only: no vessel is shown in
  part; every append is refused; export and delete-everything still work.
- Delete-everything is global. Per-vessel delete is built in the switcher; the
  last-vessel delete is delete-everything with a typed confirmation (ADR 0012).

## Screens

1. **Setup** — create a vessel. Split/Together rows, a required habit name, a
   tank count 2–10, optional component names, the 4+ line, the How it works
   dialog (the model and the 90-day glass), the together confirmation. Cancel
   returns to Home when a vessel exists.
2. **Home** — habit name, rank crest and word, the vessel in a full-width dark
   shelf, the vessel switcher (names only), the Chronicle row, and a filled
   “Record a slip” on the shelf.
3. **Record a slip** — tank, date (today by default, no future, retroactive
   allowed), confirm, then the fall or the already-dark confirmation. The fall
   names the habit, the tank, the lost days crossed out, the date, before/after
   means, the vessel now, and the sixty-second undo. The undo is restored from
   the persisted `ts` if the app returns within the window.
4. **Chronicle** — per vessel, newest first: date, tank, lost days crossed out,
   rank before and after; an already-dark entry says the rank held. Derived;
   a late slip recomputes it; an undone slip disappears.
5. **About / settings** — deferred: export (a file, not a restore path; no
   import in v2), delete everything, crisis resources. Per-vessel delete is in
   the switcher, below New vessel.

## Visual and platform

- A near-black page with the habit name and rank in ink at a 24dp gutter, one
  full-width graphite shelf for the vessel, day counts above the glass and
  component names below, and a filled action on the shelf. Edge-to-edge with
  dark status/navigation bars; 48dp touch targets; font scale 2 at 320dp. The
  fill is colourless daylight; the app is dark-only.
- One to three tanks draw in one row; four to ten draw in two rows of at most
  five, with adaptive widths. Component names are the captions (one line,
  ellipsis; 7sp base at 200% to keep the name); the full names, days, rank and
  average are one accessible summary.
- Bundled Lora/Raleway (SIL OFL 1.1); six type styles; no tracked capitals.
- Five Home states plus the 90-day champion, the 60-day banneret, the Setup
  How it works dialog and both delete dialogs are the phone matrix, all in the
  dark identity: 360×800 knight, 320×640 200% banneret, split one-empty squire,
  all-empty prisoner, champion. The five older states were checked; the new
  ones are owed. They show the near-black page, the full-width graphite shelf,
  the tank cell with the terminal nub, the day counts above the 90-day glass,
  the component names below and the 56dp clock-arm seal. There is no screenshot
  framework and no stored screenshots.
- Previews cover Home 360/320 and 2/3/10 tanks, the 90-day champion, Setup,
  the Setup How it works dialog, Record, Fall, both delete dialogs, Chronicle,
  and the crest at prisoner/knight/champion. The app is dark-only.
- One interim device pass on the TECNO at 360×820, dark, API 33, plus a 320dp /
  200% pass. The ADR 0004 release pass and an Android 15 edge-to-edge check are
  still owed.

## Non-goals for v2

- Import does not exist. Per-vessel delete, a past start date and the habit and
  tank rename (ADR 0015) do.
- No achievement badges, streak heroes, advice, daily check-ins or notifications.
- No accounts, sync, analytics, ads, network or cloud backup.
- No built-in habit preset; the public repo stays generic.
- No plant, Rive, Lottie or illustration pipeline.

## Acceptance

- Multiple vessels load, switch and keep separate tanks, ranks and chronicles.
- Setup appends a vessel and never replaces the file; one setup per vessel.
- 2 and 10 tanks are accepted; 1 and 11 are rejected; the 4+ line is factual.
- The rank is the average; two equal tanks at a gate fall two ranks; four and ten
  fall one at the same gate; the three-tank gate cases stay pinned.
- A v1 fixture migrates to v2, preserves an unknown line at v1, and re-derives
  its vessel.
- A future v3 line is read-only, exportable and deletable.
- The five Home states are checked on the phone; the device pass is interim; the
  release pass is owed.
- The Chronicle is per vessel, newest first, and recomputes after a late slip or
  undo.
- No private-case wording in docs, fixtures, screenshots or commits.

## Open

- Final rank names, the top rungs, the tone review.
- The exact fall/floor and 4+ copy.
- Habit rename, export, import.
- Whether the top rungs are retuned.
