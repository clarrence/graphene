The time as iridescent glass: the one place glass is used.

**Use it for:** the clock on the people screen and the login, centred at x 960, baseline y 245, in `clock` (Space Grotesk 500, 160 px). Choosing the time replaces it with the word "now" ("because we are always living in now").

**The consumer provides:** the time (or "now"), the minute, and where the sun is across the day (0 to 1). Nothing animates: it is drawn once a minute, like the rest.

**Four passes of the same glyphs, in this order**
1. `clock-shadow` under white at `glass-breath`, so it reads on any sky.
2. The glass: the five `glass-*` stops (Turner's Naples yellow, rose, grey-blue, warm white, ochre) repeating along a slant from (660, 110) to (1040, 260), at `glass-body`. The slant moves 9 px a minute and leans up to 130 px toward the sun.
3. White at `glass-upper` over the top of the glyphs only (clipped at y 186), as glass catches light.
4. A 1.5 px rim in white at `glass-rim`.

**Don't**
- Use glass anywhere else without Laurie's word. Her brief is "sparingly".
- Blur it, animate it, or let the rainbow turn between minutes.
- Ship the face with more glyphs than it needs: the app's copy holds only 0 to 9, the colon and n, o, w (2,468 bytes).

Laurie is still looking at other faces (option sheets in `design/fonts-2026-12-14/`). The preview loads Space Grotesk from Google Fonts and approximates the four passes in CSS; the build is the truth.
