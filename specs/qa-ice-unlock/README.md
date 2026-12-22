# Ice unlock, slice 1 (22 Dec 2026, about 04:15)

## Second pass, 22 Dec about 05:30 (Laurie: "Bend the spokes")

Pictures 7 to 11. Switch still off. What changed:

- **Bent spokes.** A spoke now goes from real star to real star (three at most) and turns at each one, by 4 to 40 degrees. About four of the nine stop at a star; the rest run on. Each keeps to its own ninth of the circle, so no two cross. On the four real test skies: 4 to 6 spokes stop at a star.
- **Inside the horizon circle.** The cracks are cut at the circle, as the shape lines are (Laurie's rule of 19 Dec).
- **Stronger fringe.** 1.6 px wide (was 1.3), 2.4 to 4.2 px off the line (was 1.6 to 4.2), and about two thirds strength (was two fifths).
- Cross cracks and late cracks now stop on whichever piece of a bent spoke is nearest.

Checks: the layout test passes with new rules (a spoke bends only at a real star, turns at every one, no two spokes cross). Lines at the peak on real skies: 213 to 255. No crash on the virtual telly; nothing left at rest (picture 10). Drawing time was not measured again: the virtual telly could not tell on from off the first time, and the only new cost is one cut to the circle. **Still not measured on the stick.**

What looks wrong to me now:

1. **Close up, a thin crack is three equal lines: red, white, blue** (picture 9). From across the room it reads as a pink and blue tint, which is the aim, but it is near to a stripe. If it is too much, `FRINGE_LIT` is the one number to lower.
2. **Fringe width is 1.6 px, not design's 1.3.**
3. The test build was made from the shared folder as it stood, so it also carried other chats' unfinished work (cards, sky names, the leap). The pictures of the cracks are not affected.
4. Points 2, 5 and 6 of the first list below still stand (the day line is crossed for half a second; the impact is the nearest star; the fade is plain).

Everything below is the first pass, kept for the record. Pictures 0 to 6 show the straight spokes.

Design's brief: `design/from-design-chat/2026-12-22-design-system-zip/gra-phene/stargazing.md`, "Glass and ice: the unlock".
Code: `app/src/tv/graphene/IceUnlock.java`. **Switched off** (`IceUnlock.ON = false`). Not on the stick.

## What was built

- On OK into stargazing, one point of light at a real star: the star nearest where the comet is born.
- 9 spokes run straight out to the screen's edge at 2.4 px a millisecond. Each is aimed through another real star where one lies within 14 degrees of its way.
- Cross cracks leave the star on a spoke 110 ms after the spoke reached it, and stop on the next spoke. Six at most, so there are always gaps.
- 6 late cracks leave other stars and stop square on a spoke (a T).
- The constellation figures on screen are the boldest cracks (3 px white). Each breaks outward from its star nearest the impact.
- Fringe on every line: red `#FF7068` on the side facing the impact, blue `#8CB0FF` on the far side, 1.3 px wide, 1.6 to 4.2 px off the line.
- Lines take sideways steps of up to 3 px, in pieces of about 140 px.
- All grown by about 800 ms, held, faded from 1,900 ms, nothing drawn from 2,600 ms. Once per life of the app (`ONCE`).
- Laid out once, on the first frame after OK. One call in `GridView.java`, after the shape lines.

## Sharing the moment with the family's leap

The sky breaks first; the family leap through it. The cracks are grown by about 800 ms. The first of the family leaves the ground at about 720 ms and the last lands at about 2,175 ms. The cracks fade from 1,900 to 2,600 ms, as the four become beads and just before the first name arrives. Why: one fast mover at a time, and 2,600 ms is when the build's own shape lines start to brighten, so the cracks hand over to them. Seen with `FAMILY_LEAP` on: picture 5.

## What was measured

| What | Result | How sure |
|---|---|---|
| Layout test (`tools/IceUnlockTest.java`, in `tools/voice_test.sh`) | Passes. 300 made-up skies and 4 real Bristol skies: every crack starts at a real star, none leaves the screen, fringe 1.6 to 4.2 px, cross cracks 110 ms late, late cracks square, nothing at 2,600 ms | high |
| Lines at the peak, real skies | 240 to 279 (design guessed 320) | high |
| Seen on the virtual telly | Pictures 1 to 3 and the clip. No crash. Nothing left at rest (picture 3). No crack on a second entry (picture 6) | high |
| Drawing time, switch on against off | Not measurable on the virtual telly: three runs each, middle frame 105 to 150 ms both ways, the runs differ more from each other than on differs from off | low |
| Drawing time on the stick | **Not measured.** Not on the stick | none |
| APK size | 1,450,817 bytes off; 1,454,913 on (padded signing on this Mac) | high |

## What looks wrong to me

1. **It reads as a spider's web.** Nine dead-straight spokes to every edge. Design's picture has spokes that bend at stars and stop short. I thinned the spokes (1.5 px, fainter) so the figures lead; it helps but does not cure it. Next try: let each spoke turn a little at its star and let three or four stop at a star.
2. **The first half second crosses the day line** (the hours, "Yesterday", "Today") while it fades. Busy for about 600 ms.
3. **The cracks run outside the horizon circle.** Laurie asked for the shape lines to stay inside it (19 Dec). The cracks ignore that, as design's picture does. His call.
4. **The fringe is very quiet** at ten feet. That is the brief ("pale, never a stripe"), but it may not be seen at all on the telly.
5. **The impact is not at the comet's first place.** It is the nearest star to it; that night the two were about 130 px apart.
6. **The fade is plain.** Everything dims together over 660 ms. No last glint.

## Where design's numbers were not met

- **"The five figures":** it cracks the figures that are on screen, five at most. On the test night three or four showed.
- **Fringe offset** is set in the sky's own measure, so at the end of the push (1.3 times) it sits up to 5.5 px off, not 4.2.
- **"Where the comet is born":** nearest real star, see 5 above.

## Not built

Slice 2 (icicles, fern frost), facets, the moon ring, light pillars, the rainbow fan, any sound.

## Pictures

0 before OK · 1 eight frames of the way in · 2 fully cracked · 3 at rest, nothing left · 4 the clip (the virtual telly stutters) · 5 with the family's leap · 6 second entry, no crack.
