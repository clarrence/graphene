# Signs and clouds (studio proposal, 13 Dec 2026)

Answers Laurie's two rejections. Unbuilt, untested.

## 1. Tiles as signs

**Lens (Barthes).** A sign is surface and gesture, not a label for hidden meaning. The package matters. The centre can be empty. So: one big gesture per tile, lots of empty field, the name as a plain station-name caption. No corner badges.

**System (field #16254A).**
- The sign fills y 0 to 128. One gesture, three flat colours at most, at least 35 percent empty.
- Name: bottom-left, x 20, baseline y 160, 30 px bold, #EEF1F6.
- Two kinds. **App's own icon** drawn large: 100 x 100 at x 110, y 28 (a banner, if that is all there is: 176 x 99 at x 72, y 24). **Code-drawn** only where no app owns the thing.
- Person's colour ("face"): the 6 px ring on every tile, and the face shape of every code-drawn sign. Icons are never recoloured.
- **Eyes when chosen belong to the sign.** Code-drawn: on the face shape, navy #0F173E, positions below. Icons: two eyes peek over the icon's top edge, centres (142,28) and (178,28), r 8, half hidden. The tile hops 6 px (100 ms up, 160 ms hang), then one blink at 208 ms. Nothing else moves.
- **Not installed or not set up.** Field #101B38. Sign is outline only: 3 px dashes (10 on, 8 off) in #5D6A8F, no fill, no icon. Name #8C97B8. State word (26 px) right-aligned on the name's baseline, x 300. Chosen eyes are outlines (3 px #5D6A8F).

Ink is #EEF1F6. Coordinates are inside the 320 x 180 box.

| Tile | Sign |
|---|---|
| Films & TV | Stremio's icon, large, eyes peek. |
| YouTube | SmartTube's icon (else banner), large, eyes peek. |
| PC games | Moonlight's icon, large, eyes peek. |
| NTS | NTS's icon, large, eyes peek, plus a 3 px ink edge (its black square sinks into navy). |
| Bandcamp | Bandcamp's icon, large, eyes peek. |
| Settings | Code. Three 8 px ink lines x 70 to 250 at y 30, 62, 94. Face knobs r 18 at (110,30), (200,62), (140,94). Eyes on the middle knob: (193,60), (207,60), r 4. |
| Arcade | Code. Slab rect x 80 to 240, y 96 to 120, r 6, ink. Shaft line (160,96) to (160,50), 10 px, ink. Ball (160,38) r 24, face. Eyes (151,36), (169,36), r 5. Button (216,84) r 9, ink. |
| 16-bit | Code. Slab rect x 60 to 260, y 30 to 104, r 16, face. D-pad rects 36 x 12 and 12 x 36 centred (104,67), navy. Buttons (216,74) and (240,58), r 9, navy. Eyes (150,62), (176,62), r 6. |
| Handheld | Code. Slab rect x 118 to 202, y 10 to 122, r 12, face. Screen rect x 130 to 190, y 22 to 64, r 4, ink. Eyes on screen (150,43), (170,43), r 5. D-pad 20 x 8 and 8 x 20 at (142,92), navy. Buttons (176,90), (188,100), r 5, navy. |
| The Shard | Code. Polygon (130,122), (158,6), (186,28), (202,122), face. Floor line (96,122) to (236,122), 6 px, ink. Eyes (158,70), (178,70), r 5. |

All consoles are generic forms. The Shard is just a shard on an attic floor.

## 2. Clouds

**Made of the cast's geometry.** Three rigid flat pieces, one colour, on one baseline, with a flat base. Origin is the baseline's left end.
- Quarter-circle r 20, right angle at (0,0), arc rising to (0,-20) and (20,0). (Uncle Lol's shape.)
- Circle r 22, centre (32,-22), tangent to the baseline. (Leilani's shape.)
- Quarter-circle r 16, mirrored, right angle at (68,0).
- Base rect x 0 to 68, y -6 to 0.
- Under it a 68 x 5 hard shadow strip. The shadow does the acting, not a face. No eyes.
- Total 68 x 44. Scale evenly to 60, 64, 66, 70, 72 or 75 px wide. Never squash.

**Layout.** Six slots on the 1080 px line, centres at x 90 + 180k, k = 0 to 5. Baselines sit 10 px above the line. Cover in sixths gives the count. Slots fill in the order 2, 4, 0, 3, 5, 1, so any count looks spread. Widths in that order: 66, 72, 60, 75, 64, 70.

**Motion.** At rest nothing moves and nothing draws.
- Arrive (cover rises): drops 24 px in 180 ms, one frame held on landing (hard cut), then the three pieces settle 3 px out of step, at 0, 40 and 80 ms. That is the position wiggle. No piece changes shape.
- Leave (cover falls): hops 14 px up in 120 ms, hangs 160 ms, cuts out.
- One mover at a time, 400 ms apart.
- Day-line key press: the nearest cloud hops 10 px (110 ms up, 140 hang, 90 down).

**Colour.**
- Day: body #F4F7FB, strip #C9D3E6.
- Night: body #6B7799, strip #4A5578.
- Heavy cover or rain: body #9AA5BD day, #56627F night, strip one step darker.

## 3. Risks

1. **Real icons are out of my hands.** Some apps may have no icon, a poor one, or a banner that is wrong at 100 px. I have not seen any of them at three metres. Build one first.
2. **Peeking eyes may read as a glitch.** Half-hidden eyes over an icon are a guess. The fallback, eyes beside the name, is weaker.
3. **The clouds may read as a hill or a castle.** Two quarter-circles, a circle and a rect are rigid and on-brand, but could miss. Test at 66 px on the real line before she sees them.
