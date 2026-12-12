# Glossary

Terms are fixed here and used with these meanings in code, tests, ADRs and UI
copy. The plant vocabulary is historical (ADR 0001/0002); the vessel and rank
vocabulary below is current (ADR 0005, amended by ADR 0006/0007/0008/0009).

- **Vessel** — one habit: a required habit name, one tank in together mode or
  2–10 in split, and the light they hold. It is a drawing of the record, never a
  stored value. The habit name is the stable headline. The glass is a 90-day
  scale; the tank's light is its days / 90, and the day count continues above 90.
- **Habit name** — the required name of a vessel, stored once in its `setup`.
  Split: the collective name of the components. Together: the name of the one
  tank. A `habitRenamed` event changes it at any time (ADR 0015); the setup name
  is the fallback and the Chronicle shows the current name.
- **Rename** — an append-only `habitRenamed` or `tankRenamed` event. Cosmetic: no
  rank, date, day count or Chronicle entry changes. The habit and tank names are
  editable from the switcher; a read-only file cannot rename.
- **Tank** — one column in the vessel. It holds the clean days since its anchor.
  A vessel has 2–10 tanks in split mode and one in together mode.
- **Start date** — the `setup` envelope date: the anchor for each fresh tank and
  the head of the Chronicle. Any past date, never the future; immutable once
  saved. Days held are counted from it, excluding that day.
- **Anchor** — the start date for a fresh tank, or that tank's last slip. Days
  held are counted from the anchor, excluding the anchor day.
- **Component** — the behaviour a tank stands for. In split the user names it if
  they want; the fallback is `Tank n`. In together the single tank uses the habit
  name.
- **Together** — one tank. The whole habit is one column. A cliff by contract.
- **Split** — 2–10 tanks, one per component. The default and the only mode where
  a fall can slide.
- **Clean day** — a calendar day after the anchor with no slip on that tank. The
  anchor day itself is 0, not 1.
- **Empty / dark** — a tank with zero clean days.
- **Rank / title** — the name of the highest ladder rung whose threshold is at or
  below `floor(mean(tanks))`. The two words are synonyms for the rank. The habit
  name is **not** called a title. The rank is a motivational frame, not a method
  or treatment.
- **Mean** — the arithmetic mean of the tanks: their sum divided by their count.
  One tank: the tank itself. n tanks: the sum divided by n.
- **Ladder** — the ordered rungs and their day thresholds: prisoner 0, peasant 3,
  freeman 7, soldier 12, squire 20, knight 30, banneret 45, champion 90.
- **Gate / threshold** — the day value at which a rung begins. With three equal
  tanks, each rung from peasant to knight is at most two-thirds of the next; that
  spacing is the three-tank guarantee, not a rule for every tank count.
- **Fill** — the mean's position inside the current rung:
  `(mean - threshold(rank)) / (threshold(next) - threshold(rank))`, clamped to
  0..1. Champion has no next rung; its fill is 1. It is the seal's interior
  light (ADR 0013), not a meter on the tanks.
- **Glow** — the light in the glass and the seal's interior. The tank's light is
  its own days / 90; the seal's interior is the within-rank fill; the seal's
  rungs carry the rank.
- **Cap** — the tank glass stops at 90 days and the ladder tops at champion 90.
  The day count continues above 90; there is no overflow reserve yet (parked).
- **Rot** — the matte, unlit look of an empty tank or the prisoner seal. It is a
  drawing, not a separate state.
- **Crest / seal** — the rank mark beside the rank word: the vessel seen from
  above. A dark seal with a plain ring in the rank colour, seven radial clock arms at
  3/7/12/20/30/45/90 lit to the current rank, and an interior glass holding the
  mean's position in that rank. Gold at banneret and champion; oxidised iron at
  prisoner with a crack. It
  is drawn in Compose, not an asset; a state indicator, not an achievement badge.
- **Vessel switcher** — the names-only menu that moves between vessels and offers
  “Rename”, “New vessel” and “Delete this vessel”. It is navigation, not a
  dashboard of ranks. The Chronicle is a row on Home, not a menu entry.
- **Slip** — one recorded event that empties one tank. It never empties the
  others by itself.
- **Fall** — the rank change after a slip. In split mode it is a slide; in
  together mode it is a cliff.
- **Slide** — any fall in split mode. With three equal tanks at a gate it is one
  rank; uneven tanks, two tanks or four or more can fall further or less.
- **Cliff** — in together mode, a slip empties the only tank, so the rank is
  prisoner. This is the stated contract, not a bug.
- **Floor** — the bottom of the ladder, prisoner. The rank clamps there. No debt,
  scar, cooldown or hidden counter is stored; the lost days are recorded.
- **Lost days** — the clean days a tank held when it was emptied. They are shown
  crossed out and dated in the chronicle and on the fall screen.
- **Average days held** — the mean of every slip's lost days, per vessel, over all
  time: the sum divided by the slip count. A slip on an already-dark tank adds 0;
  an undone slip does not count. It is the run, not the gap between slips. Shown
  at the foot of the Chronicle; not stored.
- **Chronicle** — the derived per-vessel record of slips and rank changes at each
  slip date: tank, date, days lost, rank before and after. A late slip recomputes
  it; an undone slip disappears. Newest first on screen.
- **Fall screen** — a state of the Record a slip flow, not another screen. It
  names the habit, the lost rank, the days at the slip date, the tank, the date
  and the current vessel. It gives no advice and no cheer. A slip on an
  already-dark tank shows no fall screen.
- **Derived** — computed from the event log on read. The rank, mean, fill and
  glow are derived and never stored as mutable fields.
- **Event log** — the JSONL file that is the source of truth. It is append-only
  except for delete-everything and per-vessel delete, which rewrite it. One
  file holds every vessel; events carry `vesselId`. See ADR 0003/0006.
- **Undo** — historical. The sixty-second window was removed in 0.2.0 in favour
  of a Yes/No confirmation before the slip is written. A `slipUndone` line from an
  older build still removes its slip on replay; nothing in the app writes one now.
- **Day** — the user's local calendar date, stored as an ISO `LocalDate`. It is
  never derived from an instant at render time. The anchor day is 0; the next day
  is 1.
- **Fresh start** — deleting everything and beginning again. It is explicit and
  destructive, never automatic, and it works even when the log is read-only.
  Deleting the last vessel is this path and needs the habit name typed. Adding a
  vessel and deleting one of several are not fresh starts.
