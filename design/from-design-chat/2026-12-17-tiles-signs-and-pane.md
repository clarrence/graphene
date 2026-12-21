# Tiles: one family of signs, one pane, a card with no cover

From the design chat, 17 Dec 2026, answering `DESIGN_BRIEF_TILES_2026-12-16.md`.

- Board: `2026-12-17-tiles-signs-and-pane.png`
- Every coordinate: `2026-12-17-tiles-signs.json` (same numbers the board was drawn from)

The skies on the board are stand-in gradients, not the build's. Hues are the ones `tileHue()` returns; which hue belongs to which app is my reading of it, so correct me.

## 1. The signs
All ten sit in a 320 x 180 panel, inside the box x 72..248, y 18..122, middle (160, 70).

**Family rules**
- Three colours only: **F** the app's colour (the face), **I** ink `#EEF1F6`, **N** navy `#0F173E`. Navy only ever sits on the face.
- One face per sign, with room for the eyes. `eyes: [x, y, scale]` is the middle of the pair.
- Lines 8 px (6 px on the face), round caps. Corners 12 on big shapes, 6 to 10 on small ones. Nothing under 6 px.
- Flat. No shading, no gradient inside a sign.

**What changed from the build**
- **Retro games** is new: an old brick pad (cross, two buttons, one ink button).
- **USM 2** is now a pitch seen from above, so it no longer shares the ball with **PC League**. The eyes sit in the centre circle.
- The others keep their idea and are redrawn to the shared box, weights and corners.

**Part kinds in the JSON**
`rr x y w h r` · `circ cx cy r` · `ell cx cy rx ry` · `line x1 y1 x2 y2 width` · `arc cx cy r from to width` (degrees, clockwise from 3 o'clock) · `ring cx cy r width` · `poly [points]` (filled; with `open: w` it is a stroked open path) · `rot: [degrees, pivot x, pivot y]`.

## 2. Sign and name
- **At rest:** the sign alone, scale 0.98, middle at (160, 90). No name.
- **Chosen:** scale 0.85, middle at (160, 70). Name 30 px bold, centred, baseline y 154. Eyes on.
- This is what the build does now. I would keep it.

## 3. The pane
Corner radius 16 (was 8), so the pane, the signs (12) and the ring (21) are one corner family.

| Layer | At rest | Chosen | Not installed |
|---|---|---|---|
| Underlay, field `#0A0D12` | 50% | 90% | 84% |
| Tint | blend(tile, hue, 0.10 + 0.14 x day) at alpha 0.55 + 0.10 x day | blend(tileFocus, hue, 0.24) at alpha 0.85 | none |
| Edge, 3 px | top: hue 55% toward white, alpha 0.30 + 0.30 x day; foot: hue, alpha 0.22 + 0.14 x day | the turning ring, 5 px, 5 px outside | ink-muted, dashed 10 on 9 off |
| Sign | filled | filled, with eyes | outline only, 4 px, ink-muted, scale 0.7, middle (160, 62), no navy parts |
| Words | none | name | name 30 px bold at y 138, "not installed" 26 px at y 168, both ink-muted |

Only the air and the edge react: the tint and edge follow `day`; the sign keeps its true colour.

**Contrast, measured on the board** (name in ink on the chosen pane): lowest is NTS at 8.2 to 1 by day; all others 8.9 to 12.5. "Not installed" in ink-muted: 8.7 to 1 by day.

**One thing to check in the build:** the chosen fill there blends 0.36 toward the hue. By my sum that puts a 30 px name at about 5 to 1 on the yellow and lime panes, under the brief's 7 to 1. At 0.24 it clears. I have not measured the build itself.

## 4. A game with no box cover
The game's first letter is its picture.
- Card 220 x 300, radius 10. Fill: the machine's colour blended 24% into the field, alpha 0.94.
- Letter: system bold, 200 px, right-aligned 8 px from the right edge, baseline y 166, clipped to the card. Colour: the fill, 62% toward the machine's colour.
- Title: 28 px bold, ink, left at x 18, up to three lines, 32 px apart, last baseline 22 px from the foot.
- A 44 x 4 px rule in the machine's colour, 44 px above the first title line.
- Edge: 3 px, the machine's colour at 35%. Chosen: the ring.

## Not done
- "Playing now" and "not set up" states.
- I have not tested the signs blind this time. Say the word and I will.
