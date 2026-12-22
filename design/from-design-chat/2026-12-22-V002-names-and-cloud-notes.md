# V.002: one name system, one cloud layer

22 Dec 2026. Answers items 2 and 4 of `2026-12-22-V002-by-morning.md`. Both are proposals: nothing is built, nothing has been on the telly.

Boards: `2026-12-22-V002-name-system.png`, `2026-12-22-V002-cloud-layer.png`. Full cloud frames (1920 x 1032, emulator bar cropped): `2026-12-22-V002-cloud-frames/`.

## Needs Laurie's eye first

1. **One typeface.** DM Sans replaces both the sans card title and the serif quiet names. This changes a look on the stick, so it stays off until she has seen the board.
2. **The clock by day.** On a daylight cloud the white clock measures 1.5:1 (6.7:1 on that sky with no cloud). Our pick is a navy clock (#141B2D, 7.7:1 computed) whenever day cloud is behind it. Not drawn yet.
3. **The world line gets shorter.** Spec 053's built form is "in Hawaiian, Hoku-lei: star-wreath". We propose "Hoku-lei, in Hawaiian" in the sky and the meaning in the panel.

## Names: the numbers

| State | Type | Colour | Extras |
|---|---|---|---|
| Quiet | DM Sans 400, 30 px | #F5EFDA at 72 %, raised until 7:1 | 26 px from the star |
| Current | DM Sans 600, 60 px | #F5F5FA | rule 3 px #E4DDE4, name width + 12 px; leader 56 px at 35 degrees, stops 20 px from the star; 15 px ring |
| World line | DM Sans italic 400, 30 px | cream at 100 % | 8 px under the rule, one line |
| Kept | DM Sans 500, 36 px | #F5F5FA | 28 px from the star, no rule, the last three bodies |
| Shape name | DM Sans italic 400, 32 px | #B2BEF4 at 92 % | 26 px clear of its figure's lines |

- **Facts** go in spec 049's panel (x 1370 to 1830, y 340 to 670), not in the sky.
- **Placing:** eight places round the star, in a fixed order; the first that touches no other name, card, figure line, bright star or the panel wins. If none is free, the same eight at 2.3 times the distance. If the current name still has no room, it shows in the kept form.
- **Shape name under a card:** it steps to the far side of the figure's long axis. If that is taken too, it stays at 35 %. Never hidden.
- **Timing:** quiet to current 420 ms, house ease (0.7, 0, 0.3, 1), rule in the last 180 ms. Current to kept 600 ms. Kept to quiet 2,000 ms. Firelight: within 260 px of the comet a quiet name rises to 100 % over 400 ms and falls over 2,500 ms, never below 72 %.

## Cloud: the numbers

- **One height picture**, 512 x 512, made on the stick from a seed. Laid back like a ceiling: cells at the horizon are 3.4 times narrower and about 12 times flatter than overhead.
- **Three cuts, three flat tones.** Day: rim #F1E9EC (warming to #FFE29A within 560 px of the sun), body #A9ADBA, core #8D92A2. Night: rim #46506A (12 % far from the moon, up to 100 % beside it), body #0D1119, core #080A10.
- **Cover** sets the height of the first cut. Rim is the next 0.045 (day) or 0.030 (night); core starts at +0.14. At 100 % the body is everywhere with two quiet bands. Under 8 %, no cloud.
- **Movement:** spec 057's sum at 1.5 km. At 16 km/h across the view, 0.64 px a second. At rest the layer steps once a minute with the clock; on coming back it glides for the 1.5 s already allowed.
- **Late data** (over 45 minutes): the layer stops and the weather line prints the age. No data: no cloud, and the line says so.

## What is a guess

- Every colour was judged on a laptop screen. The 7:1 figures are computed from pixels, not measured at ten feet.
- Cloud cost (three fills baked into the still sky, about 260 KB) is unmeasured. The frames here were made per pixel in Python; the Canvas route (a mesh draw with a threshold filter) is untested.
- The 512 size, the 4 km/h calm threshold, the 45 minute lateness and the 8 % floor are our picks, not from a spec.
- The before/after pair uses a cleaned screenshot: faint soft patches remain where the old names were.
- The moon is simply covered by cloud. Whether it should show through thin cloud is not decided.

## Not decided

- Whether spec 049's chips are still wanted once kept names stay in the sky.
- Whether day cloud should use Laurie's #F1E9EC as the body. We used it for the lit rim only, because a pale body made the clock unreadable.
