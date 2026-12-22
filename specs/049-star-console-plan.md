# 049: star console plan (plan only, nothing built)

## 1. Purpose, appearance, leaving
One panel states plain facts about the body you have just orbited, so the sky can stay clear of text. It fades in 400 ms after the capture settles, as the old lore does now. It keeps the 048 rule: a body's text stays until three more bodies have been orbited. The newest body gets the full panel. The three before it shrink to name-only chips below it. A fourth newer body drops the oldest chip. Menu or leaving stargazing clears all of it. Nothing moves at rest.

## 2. Place (1080p)
- Panel: x 1370-1830, y 340-670 (460 x 330), right-hand column.
- Chips: x 1370-1830, y 690-810, three rows of 40 px.
- The picture window is 1424-1808 x 54-270 in the brief. The code's test rect is 1344-1824 x 54-324. The panel starts at 340 to clear both.
- Clear of the voice bar (y 860+), the speed strip (y 1000) and now-playing (bottom left).
- The sky's name placer treats the panel and chips as a no-go rectangle, so no star name sits under it. Off-screen signs clamp outside it.
- While it shows, the camera rests the chosen body at about x 640, not centre.
- Text: DM Sans, name 48 px `#EEF1F6`, four lines at 30 px `#AEB8C9`, 12-px gaps. The panel is `#121722` at 92%.

## 3. Fields
Four lines: **what** (type and colour), **where** (constellation), **how far** ("about N light years", baked), and **one line** of story. The story line is optional. Planets and the Moon show their real range from Earth, never "about".

| Body | What | Where | How far |
|---|---|---|---|
| Moon | grey rock | none | about 1 light-second |
| Mars | red-orange planet | none | about 3 to 22 light-minutes (check) |
| Jupiter | cream planet | none | about 33 to 54 light-minutes (check) |
| Saturn | pale-gold ringed planet | none | about 67 to 92 light-minutes (check) |
| Sirius | white star | Great Dog | about 9 ly |
| Betelgeuse | red supergiant | Orion | about 600 ly (check, 550 to 700) |
| Rigel | blue-white supergiant | Orion | about 860 ly |
| Vega | white star | Lyre | about 25 ly |
| Pollux | orange giant | Twins | about 34 ly |
| Castor | white, six stars in one | Twins | about 51 ly |
| Capella | yellow, four stars in one | Charioteer | about 43 ly |
| Aldebaran | orange giant | Bull | about 65 ly |
| Arcturus | orange giant | Herdsman | about 37 ly |
| Pole Star | yellow-white supergiant | Little Bear | about 430 ly (check) |
| Deneb | white supergiant | Swan | check; say "over 1,000 ly" |
| Altair | white star | Eagle | about 17 ly |
| Procyon | yellow-white star | Little Dog | about 11 ly |
| Regulus | blue-white star | Lion | about 79 ly |

Planet ranges are my arithmetic from published closest and furthest distances. Check them before baking.

**Errors in the Shard draft (12):**
1. "In the constellation no specific one" on the Moon and three planets is junk.
2. Mars, Jupiter and Saturn distances are from the Sun, not from us. They vary widely from Earth.
3. Mars "225 million km": the Sun-mean is about 228.
4. Moon "glowing silver ball": it gives no light of its own, and "silver" contradicts "grey".
5. Aldebaran "red": it is orange.
6. Castor "two close companions": it is six stars in three pairs.
7. Procyon "near the North Star": it is in the Little Dog, far from the Pole Star.
8. Deneb 1,550 ly: estimates run from about 1,400 to 2,600.
9. Betelgeuse 640 ly: unsettled, 550 to 700.
10. Capella 42 ly: should round to 43, and the app's own lore says 43.
11. False precision (16.7, 8.6, 11.4, 434, 860) against the "rounded" rule.
12. Mixed units (km against light years) and repeated "It is a..." lines.

Also in the app: `gzLore` gives Mercury (12) the same "planets shine steady" line, which is fine, and gives Venus (13) "brightest after the moon", which is true.

## 4. Relation to the big name card
**Recommend: replace the card's lore lines with the panel.** Keep the ring, the leader line and the 60-px name at the body. The collisions come from the lore lines (up to three, beside the body), so the facts can move out and the name card shrinks. The name beside the body stays while that body is current, which meets the stay-longer rule. Extending the card or sitting beside it would keep the collisions.

## 5. Cost
- Reuse: `gzSel`, `captureAt`, `gzName`, `Celestial.name`/`starIndex`/`lore`, `Stars.MAG`, `soft()`, the `note` and `stroke` paints, the card code near GridView.java line 3195, and the name candidate placer near line 3044 (it needs the exclusion rect).
- New baked data: about 18 rows by four short strings (about 1.2 KB of text), an `int[4]` history ring, and one rectangle constant. Other stars get name plus "a star in the night sky" until baked.
- New code: about 120 lines, with no libraries.

## 6. Open questions for the owner
1. The design chat hides the playing picture in stargazing. Should the panel then use the top right?
2. Should planet distances be baked ranges, or computed live from the sky's own planet positions?
3. Should every body get a one-line story, or only the named ones?
4. Should Dad's speech bubbles share the panel's column, or keep to the sky?
