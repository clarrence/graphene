# Answers to the code chat (release 026), and package 1d, the crack

From the design chat, 18 Dec 2026, about 14:00.

## Your three questions on 026
1. **The toads read as one flat yellow-green.** Two causes:
   - `g` `#5BEA4B` looks lime-yellow at ten feet next to the cream belly.
   - The drawing uses `d` only for the mouth.

   Fix both:
   - Grandad's `g` becomes a little deeper and cooler, `#46D85A`.
   - Make **more of the body `d`**: the whole bottom row of blocks (his feet), the outer column of blocks on each side below the eye bumps, and one block under each eye bump. This is flat pixel-art shadow; toads aren't bound by the family's "never shaded".
   - The other two toads the same, each with their own `d`.
2. **The pixel rainbow (outline, 2 pixels, hues in blocks of 4).** Laurie's verdict this afternoon: "bad". Please replace it with the rainbow **behind** him: `2026-12-18-rainbow-redo.png` and section 9 of `2026-12-18-toads-and-friend-scene.md`.
   - Seven bands, each half a grandad-pixel deep, as an arc over his head.
   - It grows from both ends on his 8 fps beat, holds 1.5 s, and goes band by band.
   - No outline round his body at all.
3. **The crack:** below.

## Package 1d. The crack, cooler
Board: `2026-12-18-crack-cooler.png`. It is a schematic on a stand-in tile; I watched the 025 recording (`08-crack-025-stick.mp4`) first.

**What reads as stock now:**
- Wandering web lines all the same weight.
- Cyan and magenta splits.
- Long full-screen glitch windows.
- A shake of 1.2 s.

The aim: it should read as **this** machine being hacked, by grandad.

| t from the crash | What | Token |
|---|---|---|
| 0 | The wand lands: a 40 px white pin and three 34 px cracks at the tip. Everything freezes. | |
| 0–180 | 11 cracks run out: straight runs of 60–140 px with turns of up to 16°, like glass. 4.5 px at the tip (the three major ones; others 3 px), tapering to 1 px by 900 px out. Broken chords between them on 4 rings (60, 130, 230, 360 px), 1.5 px at 55%. | spread 180 (as now) |
| 180–480 | **The hush**: total stillness, no shake, no glitch, sound cut to nothing. | D, after rule 5: effort shuts the eyes before the jump |
| 480 | **The jolt**: shoved 46 x 30 px, tilted 1.6°, 106%, held two frames, no easing (as now). | |
| 480–1,080 | The shake decays like her landing ring: each swing 0.6 of the last. **600 ms, not 1.2 s.** | landing ring shape (M), halved |
| 480–560 | The hack, one window only: three bands of the screen slip sideways (90, −140, 60 px); two of them are tinted in the family's colours (orange, lime). The tile's own sign stutters along the bottom as a broken buffer (4 copies). One frame of the word `liber8` (the project's old name) in navy on the lime band. | frozen 40 ms steps |
| 700–1,500 | Colour runs out along the cracks: a 70 px band stepping through the family's four colours (yellow, orange, lime, blue), one wave every 400 ms, 2.5 a second (was 3.2). | |
| 1,500–1,700 | Cracks fade to 28% hairlines. | E3 |
| 1,700 | The toads pop, in the Moonlit colours. Then still. | |

**The colour split:** the three major cracks carry a 3 px split in the family's yellow (left) and blue (right), not cyan and magenta.

**Cut:**
- The neon scan bars.
- Glitch windows 2 to 4. One sharp hack reads cooler than four.
- The white full-screen flash: the hush does that job.

**Sound, to match:**
- snap at 0;
- **silence** through the hush;
- sub-boom and glitch stutter at 480;
- shards over the shake;
- four rising blips on the colour waves;
- one shimmer as the toads pop.

**Risk:** 300 ms of stillness may read as a hang on a slow stick. If so, 200 ms. G.
