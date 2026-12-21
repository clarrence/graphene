# 002: Microjoys batch 1, the storyboard (steps 1.2 and 1.3)

*3 Dec 2026. Status: **Storyboard RELEASE, waiting for Laurie.** Nothing here is built.*

How it was made: the Shard's model drafted it in 23 s (`shard/aerogel/job003_microjoys_storyboard.md`). A QA checker read the draft against the brief and handover section 1b and failed 27 points. Project Management rewrote it below. All numbers are design intent, not measured.

Shared facts: times are from the key press. "Curve" means `cubic-bezier(0.7, 0, 0.3, 1)`. Shapes never change size.

## 1. Ring glide

1. 0 ms. The old tile goes back to its rest colour. The ring leaves it.
2. 0 to 169 ms (sideways, 352 px) or 0 to 157 ms (up or down, 304 px). The ring travels on the curve. It passes over the row label on the way down; it is an outline, so the label reads through it.
3. On arrival the new tile lights.

- **Length:** 157 or 169 ms. Longer jumps use `clamp(9 x sqrt(px), 140, 417)`.
- **If interrupted:** the ring heads for the new tile from wherever it is, with the time worked out again from the distance left.
- **Feeling:** it knows where it is going.

## 2. Tile blink

The focused tile has two eyes, top right: dots 10 px across, 28 px apart. Only the focused tile has eyes. A tile with eyes is awake.

1. Ring arrives. Eyes appear open.
2. +0 to 83 ms. Eyes close to two dashes (2 frames at 24 fps).
3. +83 to 125 ms. Shut (1 frame).
4. +125 to 208 ms. Eyes open (2 frames).

- **Length:** 208 ms, after the glide. Glide plus blink: 377 ms.
- **If interrupted:** the eyes go with the ring. The blink starts again on the next tile.
- **Feeling:** "oh, hello."

## 3. OK hop

1. 0 to 83 ms. Eyes shut. Nothing else moves.
2. 83 to 167 ms. Tile and ring dip 18 px (a tenth of the tile). Row 3 dips 12 px, to stay on screen.
3. 167 to 250 ms. Up 34 px from the dip, to 16 px above rest. Fast off the ground. The shadow under the tile shrinks.
4. 250 to 375 ms. Hang. Eyes still shut.
5. 375 to 420 ms. Drop to rest. Eyes open. The app opens.

- **Length:** 420 ms.
- **If interrupted:** a second OK, or the stick being slow, opens the app at once. Back or a direction key cancels the hop and the tile is at rest on the next frame.
- **Feeling:** a small "hup".
- **Honest limit:** your hang is 330 to 670 ms in the TTGI files. Here it is 125 ms, because the launch may only wait 420 ms. The lift is 16 px, because the label sits 32 px above the ring. See question 1.

## 4. Edge nudge

1. 0 to 83 ms. The ring leans 12 px towards the wall on the curve. The eyes dart the same way.
2. 83 to 208 ms. The ring settles back. Eyes return to centre.

- **Length:** 208 ms (one blink long).
- **If interrupted:** a key the other way starts a normal glide from where the ring is.
- **Feeling:** "nothing over there."

## 5. Star rhythm

No animation at all. It costs no extra frames.

1. Each key press already redraws the screen once. That one frame now counts the presses in the last 2 seconds.
2. One press: about 10 bright stars, as now. Each extra press inside 2 s lights 8 more, up to 42.
3. After a pause, the next press is back to 10.

- **Length:** 1 frame.
- **If interrupted:** nothing to interrupt.
- **Feeling:** the sky notices you are busy.
- **Honest limit:** the stars do not fade when you stop. They hold until the next press, because nothing may draw at rest.
- Only when the sun is more than 6 degrees below the horizon, and fewer under cloud, as now.

## What QA rejected from the Shard's draft

- A 180 px hop: it would hit the header from row 1 and the tile above from rows 2 and 3.
- "No interruption" on four of the five.
- Eyes shutting at the same moment as the dip, not before it.
- A 30 px nudge from a ring already 12 px past the safe edge.
- Star rhythm that ignored how fast you press.
- No up or down glide, and no curve named.

## Questions for Laurie (the client)

1. **OK hop: quick or funny?** Quick is 420 ms with a 125 ms hang (drawn above). Funny is about 750 ms with a 350 ms hang, and every app opens a third of a second later. PM recommends quick.
2. **Eyes on the focused tile:** yes or no? This is the biggest change to the look.
3. **Anything to cut or swap** from the five?
