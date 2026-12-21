# Review pack: "the circle becomes the world" (gra-phene 028 draft, 18 Dec 2026)

gra-phene is a tiny, cute family launcher for an old TV stick (1080p, weak graphics chip, seen from a sofa at ten feet). Flat shapes, never shaded; long stillness; rigid bodies, eyes act. Family: a triangle, a circle, a square, a quarter-circle, seen from behind round a little campfire. Grandad is a green pixel toad with a wand.

## The client's own brief (the owner, a motion designer)
"When we're in the starry view, there's a circle that you've put around the stars. That's the circle that should become the globe via a beautiful strip of rainbow magic, and then elegantly, gently, over 6 seconds, animating in with excellent sound effects and leaning on the great work you've just done on the crack on the other screen. We want it to be super duper dramatic and fun, but also make it very clear that it's the world map and that people can switch to a different city, and we still have the time of day perhaps and weather, but in a much more simplified fashion ... they can select a new city and then they can go change the time of day and see weather and go back and go forward."
Earlier: no new scene; the same starry sky; the family moves a little back, as if the camera pushes forward; we look through the family's eyes; the map goes over the stars.

## What is built (timeline after the password word "friend", which opens grandad's star door)
- 0 to 2.8 s: the door's runes light and it fills with moonlight (existing).
- 1.8 s: grandad's wand taps the circle round the stars (the horizon of the star wheel); a rainbow strip starts running round it from there, with the circle itself still faintly drawn.
- 3.6 to 5.1 s: the whole circle draws in to globe size, the rainbow lengthening to a full ring.
- 5.1 s: it locks: a white flash, a camera jolt and shake, magenta/cyan split rings and neon glitch bars (the vocabulary of the app-opening crack).
- 5.1 to 6.4 s: sea, then land fill in, the coastline traces on, night falls on the night side with a warm band at the edge of day; the rainbow cools to moonlight. The family shrink a little (step back).
- 6.4 s on: city lights in the dark part; "The world, now" above; the city name, its local time and day/night, and the weather there ("9°, drizzle") below; key hints at the bottom.
- Left/Right: 15 cities west to east (the globe turns to each). Up/Down: an hour later/earlier (night moves, weather follows), a day back to two days on. Back: home.
- Sound: a 6 s piece: rising bell arpeggio, a whoosh as it draws in, a short impact + glitch crunch at the lock, a warm pad with plucks like lights switching on.
- Weather: one request for all 15 cities when the globe opens, at most every 30 minutes; shows "asking", "no answer", or the age if over an hour. Coastlines are hand-drawn approximations (~300 points).

## Measured on the stick
Frames: median 16 to 42 ms across runs (target 16-33), 90th 61 to 89 ms, 99th 150 ms (the lock). APK 1.23 MB (the new sound is 265 KB of it).

## Files
1-reveal-sheet.jpg (the reveal, 2 frames a second, read left to right, top to bottom), 2-cities-hours-sheet.jpg (Right, Right, then Up x4), 3-final-frame.png (full size), world-reveal-stick.mp4.

## Round 2 (after the client review)
Changed: globe radius 215 → 255; the circle arrives 0.25 s early and holds before the lock; glitch bars 0.42 → 0.22 s; rainbow 8 px (20 px glow), ring overshoots 4% and settles; rays pass behind the globe; the night is flat in three steps (day, amber band, night); text 28-56 px; < > beside the city name (nudge on press); a row of 15 city dots; hint line white at y 1000.
Not changed: grandad's eyes following the ring (his face is a baked picture).
1-reveal-sheet.jpg is now 5 frames a second from 5 s to 9 s after the word.
