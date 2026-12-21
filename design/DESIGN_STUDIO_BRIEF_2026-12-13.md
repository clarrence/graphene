# Brief for the design studio, 13 December 2026

From Laurie (client and design lead) through the code instance. This is everything the launcher is waiting on the studio for. Nothing below is a build order: each item is a question to answer with drawings or copy, which Laurie approves before any code is written.

## What gra-phene is

A tiny home screen for one old telly stick, shared by a family. It is drawn in plain shapes by a very small program (about 30 KB; the ceiling is 42 KB), at 1920 x 1080, read from a sofa three metres away. It shows the time, the sky, the weather, four people, and each person's few apps. Nothing moves unless someone presses a key.

## The direction, in Laurie's words

- "We're trying to make this stick feel quite grounding. We don't want it to feel like a casino where you can click anything and do anything."
- "The aesthetic really isn't about how can we use gradients, it's how can we mimic the natural world."
- "It is in fact just a stick we found outside that has been, as with a mage, suddenly activated ... we hold it and we feel close to nature."
- "We are working on a very snazzy wireframe. We're quite far away from working on a finished feeling thing."

## What the studio must work within

- **Flat shapes and a few tints.** No photographs, no image files, no blur, no full-screen shader. A soft edge is a handful of stacked flat bands.
- **Still at rest.** One redraw a minute for the clock. Motion happens only in answer to a key, one mover at a time, and then stops.
- **Shapes never squash.** Eyes and shadow do the acting. The four people: Dillian triangle, Leilani circle, Sam square, Uncle Lol quarter-circle.
- **Sofa distance.** Smallest text 26 px; strong contrast.
- **Honest.** Anything that is a guess or old says so. Nothing pretends to be live.
- **No company names on screen** for the stick's maker.

## The questions

### A. Sky and land
1. **Sunlight as a band, not a backdrop.** At the top, where the passage of the day already sits: "a subtle band of gradient filtered feathered light", showing "that sunlight will band across your land in this fashion today", perhaps the sun's arc, and "in a manner of onion skinning, you could have the last few days drifting back." Wanted: band height, how the arc reads, how many past days, how faint. The full-screen gradient now on the stick is not what she meant.
2. **Atmospheric perspective.** "Different white values of the same colour as though they are being swallowed into the atmosphere." A land made from a few tints of one hue. Wanted: the tints for day, dusk and night.
3. **The moon.** "Semicircles are dull"; it should feel "like those nice old hippie calendars". It will be shown only when the moon is actually up. Wanted: the phase drawings.

### B. Words on the screen
4. **App names.** The real names do not say what the apps are. First thoughts: "films and TV"; "games" or "PC games"; "maybe this needs a bit of thought." Wanted: a short copy list for every tile.
5. **What stays, what goes.** Keep the sun and moon writing ("I like the sun and the moon writing"). Remove the launcher's own name and the in-season line from the bottom left, and the river line "for now". Reconsider the frost and vegetable lines "as a whole". Wanted: one layout showing which words live where.
6. **Now playing, everywhere.** A single now-playing line, bottom left, on every screen. The current music line is liked but "a tiny bit busy underneath the person". Wanted: its wording and size, including how a best guess is marked.
7. **The carry-on line.** "Hold OK NTS 8 minutes ago" is "a tiny bit messy". "Maybe we would just keep the timing, keep the 8 minutes ago." Wanted: the words.

### C. People and tiles
8. **The person's name, top left:** a small version of their shape beside it.
9. **Tiles.** The miniature marks (clapperboard, arrow, keys) are "probably not the right way to go". Simpler tiles now; later "stylised, low-weight iconography" per person: games for Dillian, apps for Laurie and Sam, "probably just funny videos" for Leilani. Laurie has earlier console-icon work to dig out.
10. **An empty shelf.** Dillian's shelf has nothing on it today. Wanted: what an empty shelf looks like, or what belongs there.

### D. Motion (Laurie's own)
11. **Held OK.** Holding OK on a person carries on where they left off. It works but nobody would find it. "Can we not have a more sort of haptic, interactive, fun thing ... click and hold as a different animation where perhaps the shape scales up and then we fade down from the colour into the app that launches." Question for Laurie: an even scale-up is assumed to be within "shapes never squash".
12. **First open.** A short placeholder intro when the launcher first starts after the stick boots, never on a return Home. It could echo the stock boot animation and turn into ours. Later.

### E. Buttons that do nothing yet
13. On the people screen the menu button and the channel buttons are silent. Wanted: what, if anything, they should do there, in keeping with "not a casino".

### F. The stock home (parked)
14. Laurie still wants our apps to look good on the stick's original home screen. It is blocked on the technical side: that screen ignores the pictures inside apps while its server is blocked. If that changes, the artwork should be hers or the studio's.

### G. Added 13 December, late afternoon (Laurie, after using it on the telly)
15. **The bar across the top** (the day line with cloud dashes and the sun marker) "needs a lot of work" and "hasn't changed for ages". Wanted: "the majesty of arcing, orbiting celestial bodies". If the words say "sun up in 16 hours", the bar should show sunrise and sunset too. The cloud dashes show how much cloud there is, not where it is; say whether that is enough.
16. **The moon as something you can select:** move to it, press OK, and see the moon properly and usefully. Wanted: what that view shows.
17. **Symbols, not only words,** in the weather, sun and moon lines.
18. **Tile panels:** "a bit more character and a bit more colourway delineation". Tiles now carry plain names only (Films & TV, YouTube, PC games, Settings) and no icons.
19. **A visible hint for held OK.** Nothing on screen tells anyone that holding OK carries on where they left off.
20. **Listening.** The remote's microphone only sends sound while its mic button is held. Wanted: what the screen does while someone speaks, and when it did not understand.
21. **Each character moving as itself.** They "all move the same". Wanted, per shape: how it hops, lands, refuses and looks.

## What to send back

For each item: a drawing at 1920 x 1080 or a copy list, with colours as hex values and sizes in pixels. For motion: which shape moves, how far, how long in milliseconds, and what the eyes do.
