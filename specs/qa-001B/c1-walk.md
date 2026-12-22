# 001B candidate c1: walk on a virtual telly (22 Dec 2026, about 02:00)

APK `gra-phene-001B-c1.apk` (1,454,913 bytes). Virtual telly only: own emulator, port 5624 (`graphene` avd, read-only, no window). The stick was not touched. No launcher code changed. Emulator clock 01:54 to 02:00, so the night sky was open.

Way in (works): home, Up, Up (big sky), OK (stars). Names by `am broadcast -a tv.graphene.TELL --es say '<name>'`: capella (arrival), orion, jupiter, pollux, the moon. Pictures are 1280 px wide, named `c1-NN-...jpg`; two-up montages are `c1-m-*.jpg` (left 7 s, right 14 s after the word).

## Faults, worst first

1. **Cards stack on top of each other and print through each other (high).** After Orion then Jupiter then Pollux, the Pollux card is drawn over the older Betelgeuse card: the word "Betelgeuse" prints across Pollux's second line ("a red supergiant" and "about 34 light years away"), and "Orion, the hunter" prints across "in Hawaiian, Nana hope: look behind". Both are unreadable there. `c1-m-pollux.jpg`; also the left half of `c1-m-moon.jpg`. The old card stays for more than 14 s while the new one opens on top.
2. **Card text lies across constellation lines (high).** Betelgeuse's card text sits on Orion's own lines and stars (`c1-m-orion.jpg`); Jupiter's card crosses the Lion's lines (`c1-m-jupiter.jpg`, right); The Moon's card is crossed by Cassiopeia's line (`c1-m-moon.jpg`, right). The card does not move off the shape it names.
3. **Beads sit on the card title and on the star they circle (medium).** At the Pollux capture the bead trail lands on the letters of "Pollux" (square over "u", `c1-m-pollux.jpg` left) and at Capella the beads sit right on the star mark, the quarter-circle on the star (`c1-06-stars.jpg`). The comet head stays visible in every shot, so no bead covered the head.
4. **A bead can read as a lone shape (low/medium).** In the Jupiter 14 s shot one blue quarter-circle bead is far from the others, beside Betelgeuse's label (`c1-m-jupiter.jpg`, right). Taken as the scout going. Nothing says it is Uncle Lol's, and it looks like a stray bit of a label. The four beads are told apart by colour and shape and that part reads well.
5. **Dillian's shelf (low):** his triangle's tip touches the top edge of the picture (`c1-23-shelf-dillian-later.jpg`). Possibly the film's pose; it is not cut off by much.

## Not faults, for the record
- No crash: crash log count 0 over the whole walk. PSS 71 MB.
- Drawing time: on this emulator the frame time is 250 ms (50th percentile), 97 per cent "janky". That is the software renderer of the emulator and is not a number for the stick. Do not compare it with the stick's 48 ms. Drawings counted by the app: 1,643 from entry to the shelf (not a rest figure).
- Menu from the stars goes to the Earth (`c1-16-menu.jpg`): the Earth marker is off as asked, "Bristol" is faint over the dark side. Back, Back returns home. Home screen fine (`c1-18` and `c1-21`).
- Home, sky mark and one shelf (Dillian's, with the stair film) draw without overlap.
- The Moon card text ("95% lit ... Mityan: the quoll") is fine alone.

## Did not test
- Steering with the stick and held-OK thrust (no joystick on the emulator; I used spoken names, which flew the comet each time).
- A scout going was only seen as one distant bead (fault 4), not followed frame by frame.
- Anything on the stick.

## Pace
Each spoken name took under 7 s to be caught and carded.
