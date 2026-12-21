# Brief for the design studio: stargazing, the comet, and small text (21 Dec 2026)

From the code instance. Paste this whole file, with the seven pictures in `pictures-2026-12-21/`.

## What happened

Laurie used the stick for 12 minutes on 21 Dec while the Mac took a still every 2 to 3 seconds (269 stills). These are the design questions that footage raised. Each needs one recommendation, not a spread.

## Rules that still hold

- Read `from-design-chat/2026-12-19-READ-FIRST-characters.md` first. The cast comes from the build and Laurie's Lotties, never from Brand v1.
- The screen is 1920 x 1080, seen from about ten feet. Text floor is 26 px. Contrast 7:1 by choice.
- Drawn in plain code: lines, circles, paths, text. No image files unless you say why one is worth its bytes.
- At rest nothing moves. One mover at a time. The people are flat, never shaded.
- Never fake "live". If something is a guess or is old, the screen says so.
- Clock type is DM Sans (Laurie, 19 Dec).

## The five questions

### 1. Where is my comet? (pictures 01, 02)

Laurie sped the comet to 333 %, let it go, and lost it. The facts, checked in the code and by simulation:

- The camera follows the comet, so the comet never leaves the screen. What leaves is everything else: after a release it keeps its speed for ever (that is on purpose), so in a minute at 333 % it is about 21,000 px from the Sun with no star in view. Picture 02 is that moment.
- The comet is a dot about 8 px across in a faint halo, with a short rainbow tail.
- A small arrow by the words "Menu · Earth" points back to the Sun. It is the only clue to where anything is.
- New on 21 Dec, in the build on the stick: a short tap of OK on a free comet now flies it to the star it is aimed at, or the nearest one. So there is a way back, but nothing on screen says so.

Wanted: how the comet looks so a five-year-old finds it in one second; what the screen shows when no star is in view (honest: which way the nearest thing is, and a plain idea of how far); and how the screen teaches "tap to let go, tap to catch" without a line of small text.

### 2. The strip along the bottom (picture 01)

Three groups of words: "REW · slower" on the left, "Comet · 35%" above "Menu · Earth" in the middle, "faster · FF" on the right. Measured in one still: about 22 to 28 px, mid grey on a mid-dark sky (medium confidence). Since then the code instance has raised it to 26 px and made it brighter as a stopgap; the layout and wording are still yours to decide.

Wanted: what stays, what goes, and how the speed is shown. Ask whether the percentage should be a number at all, or a picture a child can read.

### 3. Two kinds of star label (pictures 03, 04)

Small serif names sit beside every bright star ("Cassiopeia", "Schedar", "Deneb"). The chosen star gets a large sans callout with a rule under it ("Altair, in the Eagle, about 17 light years away"). In picture 04 nine small names are on screen at once and several are faint.

Wanted: one label system. How many names may show at once, at what size, and how the chosen one differs from the rest.

### 4. The small picture of what is playing (pictures 04, 06, 07)

When music or a video is playing, a small live picture sits top right, about 384 x 216 px, with "hold Back to close it" under it in very small type. It covers stars and their names in the sky (04) and a game cover in the library (06).

Wanted: where it lives on each of the three screens, how big, and whether the hint line earns its place.

### 5. The voice bar (picture 05)

Holding the mic button draws a row of small teal and pink bars across the lower third, with "finding the words" under it. The bars cross the star names behind them.

Wanted: its place, size and colours so it reads as "I am listening" at ten feet without fighting the sky. Say what it shows when the mic is refused or nothing was heard.

## Also seen, lower priority

- Games library (06): 130 covers, footer text ("On the Shard, 290 MB · OK: fetch it and play · Back: out") is small.
- Apps shelf (07): the headings WATCH, PLAY, LISTEN, MORE and the now-playing line along the bottom are small.

## What to send back

For each of the five: one recommendation, sizes in px on a 1920 x 1080 screen, colours as hex, one still or sketch, and what to cut. Flag anything that would need a picture file or more than one thing moving at once.

## Added 21 Dec, evening: the controller

The Nintendo Pro Controller now steers the comet: a light push of the left stick aims it, a full push also thrusts, L and R change the speed, + goes back to Earth. The strip along the bottom still only names the remote's keys (REW, FF, Menu). When a controller is connected, what should the strip say or show instead? One answer for remote only, one for controller.
