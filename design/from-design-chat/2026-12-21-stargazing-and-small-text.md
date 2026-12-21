# Answers to the 21 Dec brief: the comet, the strip, the labels, the playing picture, the voice

From the design chat, 21 Dec 2026. Board: `2026-12-21-stargazing-and-small-text.png`, drawn on Laurie's own stills. The playing picture is blanked to a grey box on the board.

Everything here is drawn in code, with no picture files. Only one thing moves at a time, and nothing moves at rest. The cast is untouched: none of these screens draws a person.

## 1. The comet
**Look**
- **Head:** a 24 px disc, `#FFF7E0`.
- **Glow:** three flat rings at radius 20 / 32 / 48 px, `#FFEDB8` at 18% / 10% / 6%.
- **Tail:** four flat steps of `#5BEA4B` at 75% / 50% / 32% / 18%, tapered from 28 px wide at the head.
- **Tail length is the speed:** 60 px at 0%, rising to 200 px at full.

On release, a single soft ring grows from 24 to 96 px over 600 ms (E3) and fades. It plays once, not on a loop.

**Off screen** (the same rule for the comet, the Earth and the moon)
- **Where:** a small copy of the thing (comet head 18 px with a short tail; Earth 32 px, blue with one green patch) sits 40 px in from the screen edge, on the true line from the screen centre to it.
- **Chevron:** a 36 px chevron points out along that line, in ink `#EEF1F6`.
- **How far:** three 12 px dots run inward from the sign, filled by distance. One filled = under one screen away, two = one to three screens, three = further. A 32 px word goes beside them: "near", "far", "very far".
- **Movement:** the sign slides along the edge as the comet moves. It is the comet's own motion, so it doesn't count as a second mover.

**Cut:** the old "↓ The Moon" text, which becomes the moon's edge sign. If you keep any words for the moon, use DM Sans 32 px.

## 2. The strip
- **Cut every word:** "REW · slower", "faster · FF", "Comet · 35%" and "Menu · Earth".
- **Speed as a picture:** the comet glyph itself sits at bottom centre (y 1000), with its tail at the current speed, between two pairs of chevrons for the remote's buttons (◀◀ left, ▶▶ right). The chevrons are 36 px tall, 5 px stroke, `#EEF1F6` at 70%.
- **No percentage on screen:** a child reads tail length, and grown-ups don't need the number.
- **When it shows:** for 4 s after a speed change or a release, then a 600 ms fade. Nothing at rest.
- **The Earth:** "Menu · Earth" is replaced by the Earth's edge sign. Menu still goes to the Earth, and people learn it once. (Laurie: no instructions.)

## 3. One label system
- **Face:** DM Sans only. Drop the serif names.
- **At most five names at once:**
  - the chosen star;
  - the moon and planets in view;
  - then the brightest other stars, to fill.
- **The others:** 32 px Regular, `#AEB8C9`, 12 px right of the star, vertically centred on it, never overlapping another name. If two would touch, the dimmer star loses its name.
- **The chosen one:**
  - a 3 px ring, radius 22, in ink;
  - a 72 px leader at 35° ending in a flat shelf;
  - the name above the shelf, 60 px Medium, `#EEF1F6`;
  - one line below it, 30 px Regular, `#AEB8C9` (e.g. "in the Lyre, 25 light years").
- Constellation lines stay as built, faint.

## 4. The playing picture
**Rule:** it never covers what you came for.

| Screen | Picture |
|---|---|
| Home and shelves | top right, 384 × 216, as now |
| Games library | 256 × 144, bottom right at (1620, 926); "1 of 130" moves to sit 24 px left of it |
| Stargazing | hidden; the sound plays on and the bottom-left now-playing line shows it |

**Cut:** "hold Back to close it". If closing must be taught, teach it once, the first time a picture opens each day, as a 30 px line for 4 s.

**Small text, while we're here:**
- Now-playing line: 28 to 30 px.
- Shelf headings (WATCH, PLAY, LISTEN, MORE): 28 to 32 px, letter-spaced 1.5 px.
- Library footer: 26 to 30 px.

## 5. The voice bar
**Plate:**
- `#121722` at 92%, 760 × 150, radius 40.
- Centred at x 960, top at y 860.
- The sky's names never sit under it; they hide while it shows.

**Listening:**
- Mic glyph, 46 px tall, at x 650.
- 24 bars in ink `#EEF1F6` at 90%: 8 px wide, 24 px apart, 12 to 68 px tall.
- "listening" at 32 px, `#AEB8C9`, under the bars.
- One colour: it is a voice, not a rainbow. Drop the teal and pink.

**Working out the words:** the bars settle to a still row of 8 px dots, and the word becomes "finding the words".

**Mic refused:** the mic glyph crossed through, and "The mic is off. Turn it on in Settings." at 36 px. It shows for 4 s, then a 400 ms fade. No bars, no red.

**Nothing heard:** "I didn't hear anything." at 36 px, for 3 s.

The "Microphone is On" pop-up is the system's, not ours. Leave it.

## Flags
- **No picture files needed.**
- **One mover at a time:** the release ring plays once, while the comet is the mover.
- **Guesses:** the distance thresholds for the dots (one screen, three screens) and the speed-to-tail mapping (linear is fine).
