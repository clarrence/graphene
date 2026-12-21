# The eyes and the triangle, measured against the originals

*From the design chat, 13 Dec 2026. Answers Package 6, item 1 of brief v2 ("the eyes of each shape against her originals, the triangle first"). For the people screen and everywhere the cast is drawn.*

Laurie: "the eyes never match the original. That's not how the triangle is supposed to be."

She is right on both counts, and both can be measured. Nothing from the original files is used here except their numbers.

## Pictures

| File | What it shows |
|---|---|
| `2026-12-13-eyes-and-triangle-on-screen.png` | The real people screen: the build now (top), and the same screen with the originals' eyes and triangle (bottom) |
| `2026-12-13-eyes-and-triangle-sheet.png` | The four in their own colours at 150 px: build (top row), originals' proportions (bottom row) |
| `2026-12-13-eyes-and-triangle-originals.png` | Crops from the original animations that the numbers were measured from |

## Three differences

**1. The eye is a tall oval, not a round dot.**

| | Build now | Original, scaled to a 150 px body |
|---|---|---|
| Open eye | circle, 18 x 18 px | oval, 11 wide x 27 tall |
| Shut eye | dash, 18 x 5 | dash, 17 x 6 (about the same) |
| As a share of the body | 0.12 x 0.12 | 0.071 wide x 0.179 tall |

**2. The eyes sit much closer together.**

| | Build now | Original, scaled |
|---|---|---|
| Centre to centre | 44 px | 28 px (0.185 of the body's width) |

**3. The triangle is half a square, standing on one point.**

- The build draws a tall triangle with a 170 px base, sitting flat on the ground.
- The original is a right-angled triangle with two equal sides the same length as the square's side. It is the square cut corner to corner. All four of the cast come from one square.
- At rest it balances on one sharp corner, right angle uppermost, and rocks a little.

## Numbers for the code

For `P_SIZE = 150`. Scale everything by `P_SIZE / 150` elsewhere.

| Constant | Now | Change to |
|---|---|---|
| `EYE_R` (one radius) | 9 | two radii: 5.5 across, 13.5 down |
| `EYE_GAP` | 44 | 28 |
| Shut lid (`lid` floor) | 2.5 | 3, with the across radius widening to 8.5 as it shuts |

**The triangle.** `x0` is the point on the ground, `y0` the ground. The shape's box is centred when `x0 = cx - 53.5`.

| Corner | x | y |
|---|---|---|
| The point it stands on | x0 | y0 |
| The right angle | x0 - 21 | y0 - 151 |
| The far corner | x0 + 128 | y0 - 170 |

| Triangle's eyes | x | y | Lean |
|---|---|---|---|
| Left | x0 + 37 | y0 - 129 | 7.5 degrees, tops toward the right angle |
| Right | x0 + 64 | y0 - 134 | same |

- Its shadow sits about 31 px to the right of the point, not under the box's centre.
- For the circle, square and quarter-circle, keep the eyes' height on the body as it is now (`P_EYE_Y`). In the originals their eyes roam all over the body, so there is no single resting height to copy.

## What this costs

- Eyes: one `drawOval` each instead of `drawRoundRect`. No size cost worth naming.
- Triangle: three new corner numbers, but every move that assumes a flat base (the hop's landing, the turn in the air, the rock) pivots on the point now. That is real work in `pose()` and `body()`, and the motion will need looking at again.
- The small shape before a person's name, and the wipes cut in each person's shape, should take the same triangle.

## How it was measured

- Rendered frames 470 to 920 of the four-character masthead and frames 20 to 900 of the stairs piece, at full size, and measured the eye and body pixels in each.
- Eye width, height and spacing were the same in every frame where the eyes were open and level, to within a pixel.
- The triangle's three sides measured 194, 197 and 275 px: two equal sides and one 1.41 times longer, which is a right angle.

## What is a guess

- That the standing-on-a-point pose suits a launcher where the triangle is chosen, hops and turns. It is how the original rests; nobody has seen it move here.
- The exact lean of the triangle's eyes (measured from one frame).
- How tall ovals read at three metres compared with dots. They are thinner (11 px), so they may read fainter. Worth a look on the telly before committing.

## Against brief v2's ten lines

Passes 1 to 9. It is drawn on the real people screen. Line 10: yes.
