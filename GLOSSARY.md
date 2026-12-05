# Glossary

Terms are fixed here and used with these meanings in code, tests, ADRs and UI
copy. The plant vocabulary is historical (ADR 0001/0002); the vessel and rank
vocabulary below is current (ADR 0005).

- **Vessel** — the hero of the Home screen: one or three tanks and the light they
  hold. It is a drawing of the record, never a stored value.
- **Tank** — one column in the vessel. It holds the clean days since the last
  slip on its component. A vessel has one tank in together mode and three in
  split mode.
- **Component** — the behaviour a tank stands for. The user names it if they
  want. The public repository uses neutral components.
- **Together** — one tank. The whole habit is one column.
- **Split** — three tanks, one per component. The only mode where a fall can
  slide.
- **Clean day** — a calendar day with no slip on that tank.
- **Empty / dark** — a tank with zero clean days.
- **Rank / title** — the name of the highest ladder rung whose threshold is at or
  below `floor(mean(tanks))`. The two words are synonyms in the app.
- **Mean** — the arithmetic mean of the tanks: their sum divided by their count.
  One tank: the tank itself. Three tanks: the sum divided by three.
- **Ladder** — the ordered rungs and their day thresholds. Current provisional
  ladder: prisoner 0, peasant 3, freeman 7, soldier 12, squire 20, knight 30,
  banneret 45, champion 60.
- **Gate / threshold** — the day value at which a rung begins. The spacing is
  part of the rule: each rung from peasant to knight is at most two-thirds of the
  next.
- **Fill** — the position of the mean inside the current rung:
  `(mean - threshold(rank)) / (threshold(next) - threshold(rank))`, clamped to
  0..1. The fill drives the glow.
- **Glow** — the visual intensity of the vessel and crest at high fill. A
  prisoner near peasant is already glowing; a knight at the floor of the rung is
  not.
- **Rot** — the matte, ashen, unlit look at low fill. It is a drawing, not a
  separate state.
- **Slip** — one recorded event that empties one tank. It never empties the
  others by itself.
- **Fall** — the rank change after a slip. In split mode it is a slide; in
  together mode it is a cliff.
- **Slide** — a fall of one rank at a gate, caused by the mean dropping by the
  emptied tank's share.
- **Cliff** — in together mode, a slip empties the only tank, so the rank is
  prisoner. This is the stated contract, not a bug.
- **Floor** — the bottom of the ladder, prisoner. The rank clamps there. No debt,
  scar, cooldown or hidden counter is stored; the lost days are recorded.
- **Lost days** — the clean days a tank held when it was emptied. They are shown
  crossed out and dated in the chronicle and on the fall screen.
- **Chronicle** — the record of slips and rank changes: tank, date, days lost,
  rank before and after. The honest history; not a scoreboard.
- **Fall screen** — the screen shown after a slip. It names the lost title, the
  days, the tank, the date and the current vessel. It gives no advice and no
  cheer.
- **Derived** — computed from the event log on read. The rank, mean, fill and
  glow are derived and never stored as mutable fields.
- **Event log** — the append-only JSONL file that is the source of truth. See
  ADR 0003.
- **Undo** — the sixty-second window after a slip. The undo appends a
  `slipUndone` event; the original line stays, but replay ignores the slip.
- **Day** — the user's local calendar date, stored as an ISO `LocalDate`. It is
  never derived from an instant at render time.
- **Fresh start** — deleting everything and beginning a new vessel. It is
  explicit and destructive, never automatic.
