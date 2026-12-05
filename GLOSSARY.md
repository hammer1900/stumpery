# Glossary

Terms are fixed here and used with these meanings in code, tests, ADRs and UI
copy. The plant vocabulary is historical (ADR 0001/0002); the vessel and rank
vocabulary below is current (ADR 0005).

- **Vessel** — the hero of the Home screen: one or three tanks and the light they
  hold. It is a drawing of the record, never a stored value.
- **Tank** — one column in the vessel. It holds the clean days since its anchor.
  A vessel has one tank in together mode and three in split mode.
- **Anchor** — the setup date for a fresh tank, or that tank's last slip. Days
  held are counted from the anchor, excluding the anchor day.
- **Component** — the behaviour a tank stands for. The user names it if they
  want. The public repository uses neutral components.
- **Together** — one tank. The whole habit is one column. A cliff by contract.
- **Split** — three tanks, one per component. The default and the only mode
  where a fall can slide.
- **Clean day** — a calendar day after the anchor with no slip on that tank. The
  anchor day itself is 0, not 1.
- **Empty / dark** — a tank with zero clean days.
- **Rank / title** — the name of the highest ladder rung whose threshold is at or
  below `floor(mean(tanks))`. The two words are synonyms in the app. It is a
  motivational frame, not a neutral score, method or treatment.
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
  0..1. Champion has no next rung; its fill is 1. The fill drives the glow.
- **Glow** — the visual intensity of the vessel and crest at high fill. A
  prisoner near peasant is already glowing; a knight at the floor of the rung is
  not.
- **Rot** — the matte, ashen, unlit look at low fill. It is a drawing, not a
  separate state.
- **Slip** — one recorded event that empties one tank. It never empties the
  others by itself.
- **Fall** — the rank change after a slip. In split mode it is a slide; in
  together mode it is a cliff.
- **Slide** — any fall in split mode. At equal tanks and a gate it is one rank;
  uneven tanks can fall further.
- **Cliff** — in together mode, a slip empties the only tank, so the rank is
  prisoner. This is the stated contract, not a bug.
- **Floor** — the bottom of the ladder, prisoner. The rank clamps there. No debt,
  scar, cooldown or hidden counter is stored; the lost days are recorded.
- **Lost days** — the clean days a tank held when it was emptied. They are shown
  crossed out and dated in the chronicle and on the fall screen.
- **Chronicle** — the derived record of slips and rank changes at each slip date:
  tank, date, days lost, rank before and after. A late slip recomputes it; an
  undone slip disappears. The event log is the immutable record.
- **Fall screen** — a state of the Record a slip flow, not a sixth screen. It
  names the lost title, the days at the slip date, the tank, the date and the
  current vessel. It gives no advice and no cheer. A slip on an already-dark tank
  shows no fall screen.
- **Derived** — computed from the event log on read. The rank, mean, fill and
  glow are derived and never stored as mutable fields.
- **Event log** — the append-only JSONL file that is the source of truth. See
  ADR 0003.
- **Undo** — the sixty-second window after a slip. The undo appends a
  `slipUndone` event; the original line stays, but replay ignores the slip.
- **Day** — the user's local calendar date, stored as an ISO `LocalDate`. It is
  never derived from an instant at render time. The anchor day is 0; the next day
  is 1.
- **Fresh start** — deleting everything and beginning a new vessel. It is
  explicit and destructive, never automatic, and it works even when the log is
  read-only.
