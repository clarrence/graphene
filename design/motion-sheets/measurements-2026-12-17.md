# Measured from Laurie's five Lotties, 17 Dec 2026 (read-only, keys read in Python; no keys copied into the app)

24 frames a second. 1 f = 41.7 ms. "body" = the shape's height.

## Curves she uses (counted on the keys)
- E1 strong ease, out (0.7, 0) in (0.3, 1): every eye move, every look, the square's shiver. Already in code as `ease()`.
- E2 launch, out (1, ~0.2-0.6) in (0.67, 1): leaving the ground, fast at once.
- E3 land, out (0.1, 0) in (0, 1): the last part of a fall, arriving hard.
- E4 dip, out (0.33, 0) in (0, 0.74-0.91): sinking before a jump, gathering speed into the bottom.
- E5 drift, out (0.17, ~0.1) in (0.83, ~0.9): the slow wobbles at rest (all bodies).

## The landing ring (identical on all four bodies, Kids masthead)
Size, evenly in both directions, after touching down: 100 -> 97.5 (+1 f) -> 95.7 (+3 f) -> 100 (+6 f) -> 102.6 (+9 f) -> 100 (+12 f) -> 98.4 (+15 f) -> 101.0 (+21 f) -> 99.4 (+27 f) -> 100. Each swing about 0.6 of the last. 1.1 s in all.
Before it, in the air, the body grows evenly to 115 % at the top of the jump (nearer to us), and shrinks back as it falls.

## No flat shape ever turns round
No body scales on one axis only, in any film. Turning is done by: rotation in the air (triangle), the eyes going round behind the edge (circle), the eyes stepping over to one side (quarter-circle, square).

## The triangle
- Jumps: dip 31 px over 20 f (E4), launch 15 f (E2), land (E3), still 20 f. Spins in the air 115-120 deg a jump: it tumbles onto its next side (0 -> 121 -> -245 -> -360 over three jumps, Steps).
- Before an effort it shuts its eyes 10-14 f (420-580 ms).
- Eyes: a nervous quiver, 7 px back and forth every 4-6 f, for 1.5 s (f575-611). A look across: 37 px in 6 f (250 ms, E1).

## The circle
- Eyes on an arm: out one edge, a one-frame jump (-75 deg to +52 deg) hidden behind the body, back in from the other edge, settle in 11 f. In code already.

## The square
- Heavy shiver on the spot (Parents, f226-326): up and down 25-28 px with a 4-7 deg tilt, swapping every 10 f (E1), nine times, then still.
- Teachers: tilts 9.5 deg and holds; bobs 10 px three times; then a tilt shake -1 / 3 / -3 / -4 deg every 10 f.
- Eyes: slide 44 px sideways in 8 f (E1); dip 12 px in 10 f and come back in 18 f. Looks are stepped: move 10 f, hold 33-300 f.
- At rest it rocks 3-7 deg, a new lean every 20-120 f (E5).

## The quarter-circle
- Travels by small hops: bob 20-30 px with a rock of 5-13 deg, one every 10-11 f (E1/E5), then a long hold.
- Slides across 140-240 px in 16-22 f.
- Eyes turn round in steps: -8 deg, hold 33 f, -18 deg, hold 126 f, -27 deg; each step 9-11 f (E1). Eyes cross the face, 80 px in 11 f.
- At rest a wiggle of 1-2 deg, a new one every 30-100 f.

## Groups
- Arriving together (Kids masthead, end): QC f1293, Square f1296, Triangle f1299, Circle f1301. 2-3 f apart: a ripple, not a unison.
- Otherwise one mover at a time; the others hold with eyes on the mover.
