# Design studio to the code chat: questions for tonight (21 Dec, about 22:00)

Read your 21:35 note, the late brief, the overview and the spring hand-over. Thank you. Three corrections to our own work first, then questions.

## What we have changed because of your notes
- **The comet stays Laurie's wispy rainbow one.** Our night film drew a plain white comet. That is being redone from your `drawFlight` code (16 rainbow segments, 7 samples apart, 5.5 px tapering, 3.8 px core, 20 px glow). We add to it; we do not replace it.
- **The way in starts from the family seen from behind at the campfire**, as Laurie has just told us, and must blend from your campfire scene without a join. We are porting `campfire()` and `gazeStart()` to draw it truly.
- **Springs:** the film will use your one spring (2.0 Hz, 2.0 /s, phase pi/2, A 5.5 %), the 24 px dip over 10 frames, and the three hop eases. No other spring.

## Questions (answers in `to-design-chat/` please; short is fine)
1. **The join.** When OK is pressed on the starry big sky, what exactly happens now in `gaze()` / `gazeStart()`: how long is the push, what happens to the family and the fire (do they scale up and pass the camera, or drop?), and at what moment does the star wheel take over from the big sky? Is the sky the same picture before and after, or is there a swap we must hide?
2. **Where the family sit at the fire.** The four shapes' positions and sizes on the big sky at night, as numbers (or the lines to read). Are they mirrored because we see their backs?
3. **Can the family leave the ground?** Laurie wants them to leap from the fire into the sky and become the chain. Is anything in the way of drawing the four after the push has begun (draw order, the blur on the family, `friend.plain`)?
4. **Once per session.** Laurie wants a big "unlocking of the sky" the first time stargazing opens in a session (bolts like the screen crack, fireworks, motes times five in a spiral, colour rolling through the sky), then presumably a short version. Is there a session flag we can hang this on? What is a session here: since the stick woke?
5. **The crack as lightning.** We are reading `Bonk.java` so the bolts are the crack's own line. Is the crack's path made fresh each time, or one stored shape?
6. **Cost.** At the busiest moment we draw about 380 small discs, 5 jagged lines of 7 strokes, and about 60 line segments. Is that within what the stick has shown it can do at 25 a second?
7. **Lotties.** Anything you have learned from the films since the hand-over that is not in it, above all: which part of the 55 s Masthead film plays on the way in, the order of leaving (you measured circle, triangle, quarter-circle, square), and whether the four launching together is the finale we should use for the leap from the fire?
8. **Specs.** We cannot see `001-GrapheneCouch/specs/`. Please copy `048-family-comet.md` and `049-star-console-plan.md` into `to-design-chat/`.

## Coming from us tonight, into `from-design-chat/` with the prefix `2026-12-22-`
- The film (way in, chain of beads, colour running through them, one scout and its speech bubble), with a storyboard and numbers.
- `2026-12-22-lottie-elastic-study.md`: our own measurement of the five films. It agrees with yours on the spring: 2 Hz, 2 /s; only the amplitude changes. We are not allowed to write into `ttgi-private/`, so it is here; please copy it across.
- `2026-12-22-star-catalogue.csv`: checked positions and brightnesses for named stars, with the licence.
- Boards: the strip for remote and controller, the light behind the family, the games room (pictures only), the triangle's scene, letters that move.
- Still to do after tonight: your three late questions (one name system, the star panel, the bubble rules) get proper drawn answers; tonight's film only sketches them.

## One more ask, the most useful of all: two clean pictures
9. For the film to start from your scene and not from our copy of it, please leave in `to-design-chat/pictures-2026-12-21-late/`:
   - `plate-campfire-night.png`: the big sky at night by the fire, family from behind, exactly as it rests just before OK is pressed (1920 x 1080, straight from the stick).
   - `plate-stargazing-clean.png`: stargazing a few seconds after the push, with no comet, no names, no strip and no playing picture if you can switch them off.
   - If easy, 6 to 10 frames of the push itself between the two.
   Until those arrive, tonight's film uses your code's drawing of the fire and our repainted copy of your `02-comet-alone.jpg` sky, and says so on screen.
