# Candidate c3, walked on a virtual telly (tester chat, 22 Dec 2026, about 03:35)

**What:** `gra-phene-001B-c3.apk` on my own virtual telly (port 5624, now stopped). Stick untouched. Route: home, Up, Up, OK into the stars, then spoken names: Orion, Jupiter, Pollux, the Moon, then Menu, Back, Back. Films of 12 s, one frame every 2 s (`c3-m-*.jpg`, read left to right, top to bottom; the first frames of each film still show the last card).
**Drawing time:** not given. A virtual telly draws in software, so it says nothing about the stick.
**Crash log:** 0 lines. **Memory:** 72,480 KB PSS.

## Fixed since c1 (seen)
- Cards no longer stack. At Pollux the old Betelgeuse card shrinks to a name (`c3-m-pollux.jpg`, frame 5). At the Moon the old cards shrink to their names (`c3-m-moon.jpg`).
- The Moon's card is clear of Cassiopeia.
- Bead colours hold (yellow triangle, orange circle, green square, blue quarter) in every film.
- No bead covers the comet's head in any frame.
- The way in, Menu to the Earth, and Back, Back all work (`c3-01..07`).

## Faults, worst first
1. **"Orion, the hunter" prints across Betelgeuse's card text, and stays.** It sits over "a red supergiant". It is in four frames in a row, so it is held, not a flicker (`c3-m-orion.jpg`, frames 3 to 6; close-up `c3-z-orion-over-card.jpg`). This is the same collision as c1 fault 1, so the stacking fix did not cover a constellation name against a card. High confidence.
2. **Beads and comet sit on a card title.** At "Jupiter" the green square and blue quarter sit on the "u" and "p" of the heading (`c3-z-beads-on-jupiter-title.jpg`). At the Moon the comet and two beads sit on "The Moon" (`c3-z-beads-on-moon-title.jpg`). The rule "beads hide only when touching words" did not fire in these frames. High confidence for both.
3. **Pollux's underline is long** and runs left across open sky to the edge of the Plough's stars (`c3-m-pollux.jpg`, frames 5 and 6). It does not cross another shape now. Known to the sky-names chat; low, a look call.
4. **Betelgeuse's rule starts inside Orion's lines** and the heading touches Rigel's star (`c3-m-jupiter.jpg`, frame 4). Medium, small.

## Not tested
The leap (needs the stick or a film of a four-body run; the coordinating chat has `c3-stick-leap-strip.jpg`), steering with the stick, and anything timed.
