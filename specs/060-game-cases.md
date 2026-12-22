# 060 — game cases: the line of fetches, the stacks, the fan

Status, 22 Dec 2026: sections 1 to 3 are built (commits `2f86761`, `4627d70` and the one after). Section 4 is a stretch goal and is **not built**.
Pictures: `specs/qa-stacks-2026-12-21/`. Code: `Fetch.java`, `Series.java`, and `GridView.java` from "Series stacks and their cases" to `covers()`.

## 1. What is built

- **A line of fetches.** OK on a second game while one is coming puts it in a line; OK again takes it out. Each card says its true state: waiting (with its place), coming (with a bar), here, or failed (with why). The line is kept in memory only.
- **Series stacks.** Games of one series stand as one stack of jewel cases. The rule works from names alone (`Series.java`); a small table joins series whose names differ. The shelf stands genre by genre.
- **The fan.** OK on a stack: the cases leave it one after another onto an arc, the shelf and its words go soft and dark behind, Left and Right choose, Back gathers them.

## 2. The fan's speed (22 Dec 2026)

Measured on the stick before the change: about 93 ms a drawing while the fan opened and closed (59 drawings, one run).

The cause was work nobody sees. Three cures, all with the look kept:

1. While the fan is fully open, the shelf under it is not drawn at all.
2. The soft shelf and its dark veil are made into one half-size picture once, then only copied.
3. Each case (cover, hinge, light) is drawn once into its own picture, then only moved.

| On the virtual telly, 3 s from OK, three runs | Drawings | Middle drawing time |
|---|---|---|
| Before | 35, 37, 37 | 200 to 250 ms |
| After | 61, 59, 56 | 117 to 150 ms |

- Confidence: high that it is faster (about 1.6 times on the virtual telly); **not measured on the stick after the change.**
- Look: inside the cases, old and new pictures differ by about 1 brightness level in 255 on average (made-up covers with hard edges, the worst case).
- Cost: while a fan is open, about 2 MB for the backdrop and 0.46 MB for each case. All of it is freed when the fan closes.
- Not changed: the lit ring on the chosen case still redraws the screen for as long as the fan is open.

## 2b. Two small look fixes (22 Dec 2026, seen on the stick the night before)

- **Small fans had no room.** Cases are 310 wide and stood 300 apart, so a fan of three overlapped. Fans of two to five now stand 360 apart; six and more are as before. Picture: `qa-stacks-2026-12-21/10-fan-of-three-roomier.png`.
- **A genre's name read as the case above's.** It stood in the gutter between rows. It is now a dark tab on the top corner of its own first case. Picture: `qa-stacks-2026-12-21/9-genre-tabs.png`.
- Both seen on the virtual telly only, with made-up covers.

## 3. A game whose file has gone

- A game deleted from the telly shows as "On the Shard" the next time the shelf is read (seen on the stick, 22 Dec).
- Deleted while its shelf is open: OK now says "<name> is no longer on this telly." and the shelf is read again (seen on the virtual telly).
- The "back to <game>" chip: if the game's file went back to the Shard, the chip says so and does not open bare RetroArch. **Not seen running**: the virtual telly has no Shard list.

## 3b. The open fan at rest, and the download line (22 Dec 2026, about 03:40)

All on a virtual telly, committed work plus these changes. Not seen on the stick.

- **The fault, seen first:** with a fan open and nothing moving, the launcher drew 176 to 242 times in 10 seconds.
  Two causes. The picked case's ring asked for a new drawing every time. And the Retro games cards were still drawn
  underneath, fully hidden, and their drifting light books a drawing every 50 ms for two minutes after a press.
- **The cure:** the ring runs at 24 drawings a second for 6 seconds after the last press, then stands still
  (`FAN_RING_MS`). The hidden cards are not drawn while the fan's backdrop covers the screen (`fanHides()`).
- **After:** 0 drawings in 10 seconds, twice. 58 drawings in the 3 seconds from OK. 66 in the 3 seconds after Right.
- **Genre tabs over real covers:** picture 12 (40 cover pictures copied from the stick, on made-up game names, so
  covers and names do not match). The tab covers the top of the spine and about 80 px of the art's top edge.
- **The download line, against a pretend server:** the Shard's own server program, run on the Mac for loopback only,
  with five empty made-up 60 MB games, slowed to about 5 MB a second. Four games asked for in a row (one from the
  shelf, three inside a stack) came one after another: "Waiting its turn: 2 of 2 in the line", then "Coming from the
  Shard: 80%  48 MB of 60 MB", then the arrow mark gone (pictures 14 and 15). The server stopped part-way: the mark
  turned red; OK after a restart carried on from 23 MB and the whole file came.
- **One wording fix (`Fetch.java`):** that dropped download said "unexpected end of stream", the system's words. It
  now says "The Shard went quiet part-way. OK carries on from 23 MB." (picture 16).
- **Not done, on purpose:** the same test against the real Shard. Reading its list from a telly also copies box
  pictures and swaps saves, which is more than "names only, nothing copied". From the Mac: the real server answers
  401 without the login and 200 with it.
- **Left alone:** the shelf itself (no fan) still draws about 14 times a second for two minutes after a press: the
  drifting light, and the cards drawn under the shelf. Not this chat's to change without a word.

## 4. Stretch goal: cases with real depth, lit by the sky (not built)

Laurie, 22 Dec 2026: "an actual very lightweight GPU that reacts to some of our EXR or simulated EXRs, which does actually have a bit of genuine 3D rotation on them, the stacks and the games... a simulated cartridge reacting to a simulated animated EXR. This could be a stretch goal for when I get a slightly better GPU on my Android device."

### The shape

- **One small GLES view, for cases and cartridges only.** It sits over the Canvas view on the games shelves and nowhere else. Everything else stays as it is, drawn by the processor.
- **A case is a box of 12 triangles**: the cover as a texture on the front, plain plastic on the sides. A cartridge is a few boxes more. A stack of six is under 100 triangles.
- **Lit by a tiny baked sky.** The Mac (or the launcher, once an hour) samples the sky for the time of day into a cube map of 6 faces of 8 x 8 pixels, from an EXR or from the simulated sky. That is 384 pixels. The shader looks up one reflection and one soft light from it. No full-screen shader, ever (CLAUDE.md, the iridescence ladder).
- **Real rotation.** The fan tilts cases in depth instead of flat; the chosen case turns a few degrees with the remote, and its lid catches the sun or moon where it really is.
- **Zero frames at rest.** The GL view draws only when asked (`RENDERMODE_WHEN_DIRTY`). When the fan settles, it draws once and stops. The sky map changes at most once a minute, which is one drawing.

### What to measure first on this stick (GE9215)

Nothing here is known. Each line is a number to get before any building.

1. **Does a GL surface cost memory at rest?** The launcher is about half the RAM because it has none (amendment 18). Read `dumpsys meminfo tv.graphene` with and without one empty GL view.
2. **Frame time for 100 lit triangles on a 600 x 400 patch:** `dumpsys gfxinfo tv.graphene framestats`. Pass: under 16 ms, 99 times in 100.
3. **Temperature after 5 minutes of it moving:** `dumpsys thermalservice` (amendment 9). Pass: no warmer than the shelf today.
4. **Drawings at rest:** must be 0, counted the way `tools/telly_test.sh` counts.
5. **Texture upload:** time to hand six 512-pixel covers to the chip, since the fan must open without a wait.

### A first cheap test (an evening)

One spinning case, no sky. A throwaway APK with one `GLSurfaceView`, one textured box, one fixed light. Run it on the stick for 5 minutes and take numbers 1, 2 and 3. If the box costs more than about 10 MB at rest or misses 16 ms, stop: the answer is to wait for the better device, and nothing in gra-phene has changed.

The second test, only if the first passes: the 8 x 8 sky cube from one EXR, to see whether so few pixels still reads as light from a sky.

### Why wait

- The stick's GPU is unmeasured for this, and the launcher is fast and cool today because it does not use it.
- The Canvas fan already gives stacks, depth by overlap and a lit ring. The 3D version is a nicer version of something that works.
