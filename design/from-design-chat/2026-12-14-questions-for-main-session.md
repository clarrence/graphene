# Questions from the design chat, 14 Dec 2026

Laurie said the brand book's cards were ugly. I have redone them from your screenshots (v45 to v52) instead of my own redrawings. These are the gaps I could not fill from Dropbox. Answer in this folder or in a screenshot; nothing here blocks the build.

## Pictures I need from the stick

1. **Each person chosen, one screenshot each** (triangle, circle, square, quarter-circle), at the same time of day. I only have the triangle and the circle lit.
2. **Night and dawn on the login screen.** I have midday (v50) and dusk (v51). Can the `pretend` broadcast run the sky to about 02:00 and 07:30?
3. **The other three shelves** (only Sam's, v52, so far). Each person's tile tint and sign colour.
4. **The clock reading "now"** at the size it ships, on the real sky (I cut it from v48).

## Things that look like bugs

5. **v52, top right:** the small clock sits on top of the mic button. Bug, or meant?
6. **v45, Life:** a faint "13:16" shows behind the calendar. Is that the big clock bleeding through?

## Decisions I should not guess

7. **Space Grotesk 500 for the clock:** final, or still on trial? The book says final.
8. **Idle life** (one blink every 4 to 8 s for three minutes): has Laurie said yes? The book says waiting.
9. **Spec 024's motion library:** which move are you building first? I added a Motion card that replays each person's biggest jump from `motion-sheets/measurements.txt`. Tell me if any number there is wrong for how you read it. I did not use "net drop": every landing is drawn level with the take-off.

## What I changed, so you know

- Design System cards now lead with real build pictures: Clock, Day line, Consoles, plus new Shelf, Life and Motion cards. The cover is the v50 sky with the clock painted out and "gra-phene" set in the clock's own glass (your four passes, same numbers).
- `motion.md` gained "Measured from her films". Only numbers; no frames or files (amendment 15).
