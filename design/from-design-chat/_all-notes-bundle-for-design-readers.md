

########## FILE: ./DESIGN_BRIEF_TILES_2026-12-16.md (2026-12-16)

# Design brief: the app tiles and the retro games cards

For the design studio. Written 16 Dec 2026 from Laurie's test note.

## What we want
A finished look for the app panels on each person's shelf. Laurie likes the colours across the icons. The panel itself is still a plain box.

## What is there now
- Tile 320 x 180 px, gap 32, on a 1920 x 1080 screen seen from the sofa.
- See-through fill in the app's own colour, thin edge, a drawn sign (now about 80% of its old size, centred at 160, 70), name under it.
- The chosen tile has a rainbow ring that turns slowly, and leans a little as you arrive.
- Retro games cards: 328 x 330 px, the same ring with two white glints, a stronger lean, over a drifting sunset.

## Please design
1. The panel at rest, chosen, and "not installed".
2. How sign and name sit together, and how big the sign is.
3. One set of signs that belong together: Films & TV, YouTube, PC games, Retro games, USM 2, PC League, NTS, Bandcamp, Óró, Settings.
4. A card for a game with no box cover.

## Rules
- Flat shapes: never shade a character or sign. Only the air and the edges react.
- Drawn in code: simple shapes, gradients and lines. No picture files for tiles.
- Smallest text 26 px; contrast 7 to 1.
- One thing moves at a time, slowly. Still when left alone.
- Must work over a bright day sky and a dark night one.

## For later
- A switch in the sun and moon view to step through skies made from Laurie's EXR photographs.


########## FILE: ./DESIGN_BRIEF_VEG_STICKERS_2026-12-13.md (2026-12-13)

# Design brief: the vegetable stickers (13 Dec 2026)

For the design studio. Written by the code instance after Laurie said of the code-drawn vegetables: "painfully bad veggies.. handover to design?" The engineer stops drawing vegetables here. This is yours.

## What Laurie wants (her words, 13 Dec 2026)

- "a pile of really cute stickers in the bottom left-hand corner"
- "We don't need parsnips written on parsnips. We need to just find a better icon for it."
- "the words should only be visible when we navigate down to the vegetables, because ideally we'd see what they are without"
- "Maybe the pastel pill comes up when the name comes up and it animates in smoothly"
- Of the first tries: "pretty weird and anemic and boxed in". Of the recoloured line icons: "dont love the colourways at all but the lines are fine".
- The wider aim: "we're turning this from an awful endless slot machine into something that breathes and is in the world, is in nature."

## What is needed

**25 stickers**, one per item, each readable at ten feet with no word on it:

leeks, kale, parsnips, purple sprouting, rhubarb, watercress, asparagus, radishes, spring onions, broad beans, elderflower, strawberries, peas, raspberries, runner beans, courgettes, sweetcorn, blackberries, plums, apples, damsons, pears, squash, Brussels sprouts, quinces.

Three show at a time (the month's harvest; two in some months). December shows parsnips, kale and Brussels sprouts, so those three first.

## How a sticker reaches the stick (so you can design to it)

- Draw each as an SVG on a square artboard. Any size; it is scaled.
- Each sticker is **at most three flat colours**: a line colour, and one or two fills. No gradients, no strokes with width (outline your strokes), no text, no effects.
- Put the line shapes in one `<path>` filled `#333333`. Put each colour fill in its own `<path>` with its own fill colour. That is how the 25 SVG Repo icons Laurie picked are built, and `tools/veg_bake.py` already reads that form.
- The baker turns curves into short straight edges on an 86-step grid. Fine detail under about 1/40 of the width is lost. Bold shapes survive; hairlines and tiny dots do not.
- Cost: about 100 to 200 bytes a sticker as built today. The whole launcher must stay under 64 KB and is at 42 KB, so 25 stickers fit.
- The launcher adds the white die-cut edge, the soft shadow and the tilt itself. Do not draw those. If you want a different edge (thicker, coloured, none), say so in words.

## What exists today (a stand-in, not a direction)

- Laurie's 25 picked icons, untouched, with credit: `design/veg-icons/source/` (SVG Repo licence; `ATTRIBUTION.txt`).
- Recoloured in the launcher's palette, night and day: `design/veg-icons/night/`, `design/veg-icons/day/`, sheet `design/veg-icons/sheet.png`. She did not love the colourways.
- Eleven of them are baked in and worn by the nearest vegetable (a carrot stands in for a parsnip, a lettuce for a sprout). The other fourteen use a code drawing. That mismatch is most of why it reads badly.
- Pictures of the stand-in: `design/shots-2026-12-13/v7-sticker-crop.png` (pile, one chosen), `v5-life-crop.png` (the earlier pastel-pill rows she rejected).

## The colours you have

Night ink `#EEF1F6`, day ink `#0F1722`, navy `#0F173E` (the cast's eyes). The four people: gold `#FFB900`, orange `#EE5A22`, lime `#AAEA49`, blue `#2A85FF`. Audio violet `#A78BFF`. You may propose a vegetable palette of your own: the engineer's soft rose `#E8506A` was a guess.

## Behaviour already built (yours to change in words)

- The pile sits loose at bottom left of the life view, each sticker tilted (-12, 9, -5 degrees).
- Left and right walk along the stickers. The chosen one straightens, lifts 26 px, grows to 1.18, and its name opens above it on a pill of its own colour, over 260 ms.
- Nothing moves at rest.

## What to send back

1. The SVGs, one per vegetable, named by the list above.
2. One line each if the baker's rules cost you something you needed.
3. Anything about the pile itself: order, overlap, tilt, edge, whether the cards beside it (moon, water, list, calendar) should also lose their boxes. Laurie: "The widget approach of having everything in its own box is fine for now, but it's not how I'd imagine it."

Laurie is also collecting more icons from SVG Repo (emoticons, character expressions, cartoon food, animals) for the vegetables and for the children's side. Those arrive separately.


########## FILE: ./DESIGN_QA_REQUEST_SKY_2026-12-13.md (2026-12-13)

# Design QA request: the sky, the landing, the clouds (13 Dec 2026)

For the design studio. The engineer has built these on the virtual telly. Laurie's reaction so far: "oooh nice getting better". They need a designer's eye, not more engineering guesses.

Pictures: `design/shots-2026-12-13/v9-small.png` (the day line at rest), `v9-big.png` (the grown sky, OK on a mark), `v9-check.png` (both, cropped), `v8-check.png` (clouds), `v7-sticker-crop.png` (stickers).

## What Laurie asked for (her words)

- "im not seeing the suns arc represented at all ... this needs to WOWwwwww magesty of the universe nature, mother earth"
- "so as not to DEPRESS our vit D DEFICIENT viewer, can the SUNS HAZE on the line, be a little more delicious"
- Clouds: "stylised like toystory but with a tiny bit of POSITION wiggle on the individual cloud sections"
- "something a bit more magical in terms of transitioning into the view" (landing on a person; the jump cut stays)
- Moons in the seven-night strip: "I don't know whether the moons have a slightly different shape."

## What is built

1. **Sun's path**: a bold orange line over the daylight hours; grown, it runs on under the horizon as a dotted line. The moon's path is a thin pale line. Midsummer's and midwinter's paths stand behind, faint.
2. **Haze**: six stacked ovals over the daylight hours, rose at the edge (#FF7A6A), orange (#FF9A3C), gold at the heart (#FFD166). Banked down to 60% at night.
3. **Glows**: five soft rings round the moon (and the sun when up).
4. **Stars** (grown view only): 140, one in seven bright with four rays, twinkling.
5. **Clouds**: flat bottom, three bumps (small, big, middling), one merged shape, each bump wiggles about 1.5 px.
6. **Landing**: cut to the person's colour, then a circle opens from where they stood, 420 ms, slow then fast.

## Please judge, at ten feet

1. Does the haze read as warm light, or as stacked bands? (Software drawing: no true gradient is free. A baked gradient strip is possible if bands show.)
2. Haze palette: is rose-orange-gold right against the navy, by night and by day?
3. Is the grown sky majestic or busy? What goes first: the faint solstice paths, the moon's dashed line, some stars?
4. The clock and date show faintly through the grown sky. Keep, or knock out fully?
5. Cloud shape and grey: right family? Should they take the sunset's colour near dusk?
6. Landing reveal: is the full-colour flash too loud for a living room at night? Alternatives in `specs/024-motion-library-and-kids-mode.md` section on landing (the seat, the ripple).
7. The seven moons: same disc with a lit part, or another shape?
8. Time of day and weather across the whole launcher: what else should change with them (background, the cast's colours, shadows)? Laurie: "something that breathes and is in the world, is in nature."

Send back: marks on the pictures or a short list, and any colour values you want changed.


########## FILE: ./DESIGN_STUDIO_BRIEF_2026-12-13.md (2026-12-13)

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


########## FILE: ./DESIGN_STUDIO_BRIEF_v2_2026-12-13.md (2026-12-13)

# The low-down for the design studio (brief v2, 13 December 2026)

Written by the code instance for Laurie. This replaces `DESIGN_STUDIO_BRIEF_2026-12-13.md` as the place to start. Read all of it before drawing anything.

**Why this exists.** Laurie's words, 13 December 2026: "the design studio did something lacklustre ... the design studio needs to treat me like a client, its lost my faith already on that." This brief is the fuller picture she asked for: what we want to achieve, the mission, and how she expects to be treated.

---

## 1. The client

Laurie is the client and the design lead. She is a motion and sound designer by trade. She animates in After Effects for a living. She made the series of shape animations that this launcher's cast comes from. She is not an Android developer and does not need to be.

What that means for you:

- **She has taste and she has already used it.** Most of the direction below is hers, word for word. Your job is to carry it further than she has had time to, at her standard. It is not to offer a generic app design with her colours on it.
- **She sees releases, not drafts.** Do your own rounds first. Check your own work against section 8 before she sees anything.
- **Recommend one thing.** No menus of five options. If two directions are truly different, show two, say which you would ship and why in one line.
- **Short and scannable.** Headers, bullets, pictures first. No long preamble. No praise.
- **Listen to the "no".** Section 5 lists what she has already rejected, in her words. Sending any of it again is the fastest way to lose her.
- **Be a peer.** Disagree when you think she is wrong, with a drawing that shows it. She wants a collaborator, not a yes.
- **Never pretend.** If you could not do something, or guessed, say so plainly.

---

## 2. The mission

**The mission statement** (drafted by the code instance, accepted by Laurie on 13 December 2026: "Yes, keep it"):

> A family's telly that knows what day it is outside: small, calm, cute, honest, and so light the stick stays cold.

Her own words behind it. Use them as the test for every decision.

- "We're not just liberating the chips, but we're turning this from an awful endless slot machine into something that breathes and is in the world, is in nature."
- "We're trying to make this stick feel quite grounding. We don't want it to feel like a casino where you can click anything and do anything."
- "It is in fact just a stick we found outside that has been, as with a mage, suddenly activated ... we hold it and we feel close to nature."
- "The aesthetic really isn't about how can we use gradients, it's how can we mimic the natural world."
- "We are making a cute couch launcher that is light as hell."
- "i want those chips on that firestick the coldest they have been since they were just grains on a beach."
- On the sky: "this needs to WOWwwwww magesty of the universe nature, mother earth."

What sits under that:

1. **Of its place.** The sun, moon, weather, tide, river and what is in season are real, local (Bristol) and current. The screen should make you feel the day you are actually in.
2. **Not a slot machine.** Few things on screen. No feeds, no rows of posters, no ads, nothing begging to be clicked. Nothing moves until someone asks.
3. **A cast, not a menu.** Four people are four shapes with eyes. The brand is how they move.
4. **Kids first.** Whatever a child finds must be safe and fun for a five-year-old.
5. **Honest.** Old data shows its age. Failure is drawn as failure. Nothing fakes "live".
6. **Light as a rule, not a slogan.** The whole launcher is 45 KB. Its ceiling is 64 KB. That is smaller than one small photo.

---

## 3. Who uses it

| Person | Shape | Colour | Who they are |
|---|---|---|---|
| Dillian | triangle | gold `#FFB900` | a child |
| Leilani | circle | orange `#EE5A22` | a child |
| Sam | square | lime `#AAEA49` | the parent |
| Uncle Lol | quarter circle | blue `#2A85FF` | Laurie: in her original series, the teacher |

Eyes are navy `#0F173E`. Night ink `#EEF1F6`, day ink `#0F1722`. Music is violet `#A78BFF`.

It is one old telly stick in one living room, read from a sofa three metres away, driven by a remote with a ring of arrows and an OK button. The children are about five. Laurie and her brother play PC games through it.

---

## 4. What exists today (so you design from the real thing)

Look at the pictures before reading: `design/shots-2026-12-13/`. The newest are `v9-big.png`, `v9-small.png`, `v10-wipe-in-and-out.png`, `v11-friend.png`, `v11-poke.png`, `v12-hold-invitation.png`, `v7-sticker-crop.png`.

Built and on the stick:

- **People screen.** The clock, the date, the day line, four people, a line of sun and moon words, the weather.
- **The day line.** A horizon with the sun's path as a line, a warm haze over the daylight hours, the moon's path, clouds, marks for sunrise and sunset. Up selects a mark. OK grows the day line into a big sky with stars and the week's moons.
- **A person's shelf.** Their few apps as plain named tiles. The children's shelves have no apps yet; they show the person, large, who answers when OK is pressed ("Poke").
- **Wipes.** Entering a person cuts to their colour, then a hole in their own shape opens onto their shelf.
- **Held OK.** Carries on where that person left off. A small rehearsal now hints at it.
- **The life view.** A foot button opens cards: what is in season (as stickers), the moon, water (tide, river level, sewage spills), and two placeholders (a list, a calendar).
- **Music.** A button bottom left with a rotating colour glow while something plays.
- **Sound.** Made from numbers by the launcher, soft set.

---

## 5. What Laurie has already said no to

Her words. Do not send these back.

- Vegetables drawn by the engineer: "painfully bad veggies.. handover to design?"
- Vegetables in rows with names and pastel pills: "pretty weird and anemic and boxed in". "We don't need parsnips written on parsnips. We need to just find a better icon for it."
- Clouds made of many overlapping see-through circles: "painfully bad clouds". She wants them "stylised like toystory but with a tiny bit of POSITION wiggle on the individual cloud sections".
- The first big sky: "far too sudden", "everything gets knocked back so much", "if you actually research displays of the solar and lunar phases, they don't look like what you've done."
- Everything in its own box: "The widget approach of having everything in its own box is fine for now, but it's not how I'd imagine it."
- Tile marks (clapperboard, arrow, keys): "probably not the right way to go".
- The moon as plain semicircles: "Semicircles are dull". She wants "those nice old hippie calendars".
- A scene of land with the cast in it: "overkill". Removed.
- Her own Lottie animations copied in: "those animations are not suitable here". They inform choices. They are not built in.
- The eyes: "the eyes never match the original. That's not how the triangle is supposed to be." Open, and yours to look at.

And what she has liked, so you know the target:

- The glow left around the chosen play button: "I think that's a really nice touch."
- The shaped wipes: "they are cooool". She asked for them "longer more dynamic ... jazzy watery like cheaply awesome".
- The warm haze on the day line once it was added: "oooh nice getting better".
- The chosen person vanishing from their own shelf: good, minimal.
- "The lunar cycle thing is cool."
- The landing jump cut: "I think I still like the landing jump cut."

---

## 6. The house rules of motion (hers)

- **Shapes never squash or stretch.** They move, turn and scale evenly. Eyes and shadow do the acting.
- **One mover at a time.** The others watch.
- **Long stillness.** At rest, nothing is drawn. Motion answers a key and then stops.
- **Each shape moves as itself.** The triangle turns in the air. The circle bounces. The square is steadier. Measured numbers are in `specs/024-motion-library-and-kids-mode.md`, section 1.
- **The twelve principles, and softness.** Her words: "all transitions and interactions to have a bit more pizzazz ... the 12 animation principles, but also softness ... responsive morphing rather than jump cuts."
- **How she builds clouds in After Effects:** "lots of little circles, but then the opacity is done in the group layer, and the circles themselves have a really gentle wiggle".

---

## 7. The work, in order

Each package says what to make, what "done" means, and what to send. Do them in this order unless Laurie says otherwise.

### Package 1. The in-season stickers (most urgent)

Her picture: "a pile of really cute stickers in the bottom left-hand corner." No word on a sticker. The name appears only when the sticker is chosen.

- **Make:** 25 stickers. The list, the file rules and what exists are in `design/DESIGN_BRIEF_VEG_STICKERS_2026-12-13.md`. December first: parsnips, kale, Brussels sprouts.
- **Done means:** a five-year-old names each one from the sofa without reading. They look like one family. They look like they belong with the four shapes. Each is at most three flat colours and survives being drawn with short straight edges.
- **Send:** the SVGs, and one picture of the pile on the real screen (use `v7-sticker-crop.png` as the plate).
- She is also collecting icons she likes from SVG Repo: the emoticon, character-expression, cartoon-food and animal-illustration collections. Her 25 picks are in `design/veg-icons/source/`. "The lines are fine"; she did not love the colourways. Match that family of line.

### Package 2. The sky, to "majesty"

- **Make:** marked-up frames of the day line at rest and the grown sky, by day, at dusk and at night. Answer the eight questions in `design/DESIGN_QA_REQUEST_SKY_2026-12-13.md`.
- **Research first.** She asked for it: look at how sun-path charts, tide clocks, almanacs, orreries and old moon calendars show these things. Say what you took from which.
- **Done means:** someone who has not seen the sun for a week of December feels a little better looking at it. Her words: "so as not to DEPRESS our vit D deficient viewer, can the SUNS HAZE on the line, be a little more delicious."
- **Send:** frames at 1920 x 1080 with hex colours and pixel sizes. A moon-phase set that is not semicircles.

### Package 3. Time of day and weather through the whole look

Her words: "it should be clear that there is more interactivity between the time of day and the weather and how the stick looks, how the launcher looks."

- **Make:** one screen (the people screen) shown at six moments: clear noon, overcast noon, rain, dusk, clear night, full-moon night. Change only what can be drawn flat: background tints, the cast's shadows, the eyes, the clouds, the haze.
- **Done means:** you can tell the hour and the weather from across the room without reading a word.

### Package 4. The children's side

Her words: "it's probably time to start fleshing out the kids modes, making them a bit more fun."

- **Read:** `specs/024-motion-library-and-kids-mode.md` section 6 (eight ideas, K1 to K8) and `specs/025-forgotten-from-couch-liber8-kit.md` section 3 (her older kids' designs: three big targets, play time as blocks, "last go", no scores).
- **Make:** what Dillian's shelf and Leilani's shelf look like with the person on them, and the first three things a child can do there. Storyboards, with timings in milliseconds.
- **Done means:** a five-year-old finds something that answers them within one press, and nothing on the screen counts, scores or nags.
- The grown-up lock comes back later (Laurie will switch it on). Its moment should be remade from her measured gestures, never the Lottie files.

### Package 5. The life view without boxes

- **Make:** the life view as she imagines it, not as five cards. Stickers bottom left, the moon, the water, and what the two empty cards (a list, a calendar) should become or whether they should exist.
- **Done means:** it reads as one picture of "outside, today", not a dashboard.

### Package 6. Small things she named

- The eyes of each shape against her originals (the triangle first).
- Whether the moons in the seven-night strip want "a slightly different shape".
- The hint for held OK: does the small rehearsal read as "hold me" at three metres? Picture: `v12-hold-invitation.png`.
- The landing wipe: is a full-colour flash too loud at night?

---

## 8. Check your own work before she sees it

A piece goes to Laurie only if every line here is true.

1. It answers one package above, and says which.
2. It is drawn on the real screen at 1920 x 1080, using a current screenshot as the plate, not on a blank artboard.
3. It reads from three metres. Smallest text is 26 px.
4. It uses flat shapes and a few tints. No photographs, no blur, no drop shadows that need blur, no textures.
5. Nothing in it moves at rest.
6. No shape squashes or stretches.
7. It contains nothing from section 5.
8. Every colour is a hex value. Every size is in pixels. Every motion has who moves, how far, how many milliseconds, and what the eyes do.
9. It says what is a guess.
10. You would put it in your own portfolio.

If a piece fails a line, fix it or say which line it fails and why you think it should ship anyway.

---

## 9. What the engineer can and cannot draw

So that nothing beautiful gets designed that cannot be built.

- **Can:** circles, ovals, rounded rectangles, straight-edged paths, arcs, lines, dashed lines, flat fills with any transparency, text in the system font, clipping to a shape, scaling, turning, moving. A soft edge is made of five or six stacked see-through shapes. A gradient can be baked once at start-up if it is small.
- **Cannot, by rule:** image files, shipped fonts, blur, shaders, video, Lottie or Rive players, anything that animates for ever.
- **Costs to know:** a sticker is about 100 to 200 bytes. A full-screen see-through fill is cheap once and expensive every frame. Text is cheap.
- **Internet:** three sources only, already approved by Laurie: the weather, the water company's spill feed, the Environment Agency's river gauges. A new source needs her yes.

---

## 10. Things that are private

- The cast, palette and copy voice come from a live pitch of Laurie's that may not be won. Everything here is for this one private stick. Nothing may be published or reused.
- Do not put the stick maker's company name on screen.
- Some older notes name a real child. Do not carry that name into anything shared.

---

## 11. Where things are

| What | Where |
|---|---|
| Today's screens | `design/shots-2026-12-13/` |
| Sticker brief | `design/DESIGN_BRIEF_VEG_STICKERS_2026-12-13.md` |
| Sky questions | `design/DESIGN_QA_REQUEST_SKY_2026-12-13.md` |
| Motion rules and kids' ideas | `specs/024-motion-library-and-kids-mode.md` |
| Forgotten ideas from her older kit | `specs/025-forgotten-from-couch-liber8-kit.md` |
| The plan and what was built when | `specs/012-plan-and-design-handover-2026-12-13.md` |
| Her picked icons | `design/veg-icons/source/` |
| Earlier brief (superseded, still true on words and tiles) | `design/DESIGN_STUDIO_BRIEF_2026-12-13.md` |

**Send back to:** Laurie, through this folder. One package at a time, finished.


########## FILE: ./DESIGN_UPDATE_PASTE_2026-12-04.md (2026-12-04)

Update from the code chat, 4 Dec 2026. Paste of the top section of `HANDOVER_DESIGN_GRAPHENE_2026-12-03.md`. Nothing here is live; each number says where it was measured.

## UPDATE: 4 Dec 2026, 02:00

**The launcher is renamed gra-phene** (package `tv.graphene`). The wireframe stage is over. What follows is what has been built, measured and deployed to the stick.

### What is on the stick right now

**APK: 16,616 bytes.** Budget: 20,224 bytes (19.75 KB). 3,608 bytes left. Deployed 4 Dec 2026, 01:45.

**Two screens:**

1. **Login screen** (the "who's on the couch" screen, section 7 below is now obsolete). Classic layout, everything centred:
   - Top: a big clock, date under it.
   - Middle: one cast shape per person in a row, names under them. The focused shape is awake (eyes open); the others' eyes are shut.
   - Under a chosen grown-up: four pale outline code slots. Each press fills one.
   - Bottom left: the gra-phene wordmark. Bottom right: weather and its age.
   - Children go straight in. With `Apps.LOCK` off, grown-ups do too.

2. **Grid screen** with three tiles: Stremio, Moonlight, YT-updater (SmartTube, named dull on purpose). Sky strip with sun/moon on the real arc, weather, stars (still, not twinkling). Eyes on the focused tile. Zero frames at rest.

**People: Dillian (triangle), Leilani (circle), Sam (square), Uncle Lol (quarter-circle).** Laurie's pick, 3 Dec. Kids go straight in; grown-ups enter a code. The grown-up code is **off** for now (`Apps.LOCK = false`).

### Motion: implemented from section 1b

Every gesture is **remade** from the measured Lottie numbers in section 1b. No Lottie file, player or baked expression is on the stick. The TTGI cast is private inspiration only.

Implemented principles: rigid shapes (no squash), eyes act first, one mover at a time, 208 ms blink, cubic-bezier easing `(0.7, 0, 0.3, 1)` for looks and `(0.7, 0, 0.3, 0.3)` for darts, the hang, the crouch, the shadow.

**The eyes-at-rest question (section 1b, bottom) is answered:** zero frames at rest. Eyes live during and briefly after key presses, then still. This is the implemented behaviour, not a proposal.

### Ten feedback moments, all measured (emulator)

Frames include the one drawing for the key press. Measured on the emulator; the stick is not yet measured.

| Moment | Frames | Source in section 1b |
|---|---|---|
| At rest, any screen | 0 | Rule 12 |
| Focus lands (blink) | 6 | Rule 9 |
| Back with nothing behind (lean 12 px, eyes dart) | 6 | Rule 8 |
| A person goes in (hop, hang as one drawing) | 12 | B step 4, C step 3 |
| Wrong code 1 (blink) | 7 | E |
| Wrong code 2 (squint; the couch wakes and turns) | 18 | C step 5, Rule 11 |
| Wrong code 3 (eyes shut 1.9 s, then hop) | 15 | A step 5 |
| Lockdown, all 30 s incl. wake-up blink | ~95 | A's joke, cast rule |
| Code prompt left 30 s (slow squint shut) | 17 | Cast rule |
| Opened again / Home (blink) | 6 | E |

The lockdown is a fake 30-second pause. One eye on the youngest's tile peeks at 12 s (600 ms look left-right-shut). The real lock is the stick's parental PIN.

### Tile marks: pixel art, no image file

Drawn in code from rows of bits:
- **Stremio:** clapperboard at 4 px a dot.
- **YT-updater:** download arrow at 4 px a dot.
- **Moonlight:** WASD keys at 3 px a dot (9 x 9 keys, 27 px, with a dot of air round each letter). Laurie's pick.

Boring to a five-year-old, gaming to Laurie and her brother.

### Temperature (one test, 3 Dec 2026)

| State | CPU | GPU |
|---|---|---|
| gra-phene on screen, idle | 42.7 °C | 33.4 °C |
| Stock home on screen, idle (still rising) | 45.3 °C | 34.5 °C |

One run, gra-phene first, room temperature not recorded.

### What section 5 looks like now

| Item from section 5 | Status |
|---|---|
| Cast creatures (flat shape + two pill eyes) | **Built.** Four people, eyes act, blink, look, squint, dart. |
| Solid focus ring | **Built.** |
| Tile grows to 1.08 on focus | **Built.** |
| Sun and moon on the real arc | **Built.** Redraws once a minute. |
| Type: Atkinson | **Not used.** Using the stick's built-in typeface. |
| 23 pixel console icons | **Not built.** Tile marks are custom pixel art instead. |
| Stars that twinkle | **Changed as proposed:** still stars, no idle loop. |
| The Land (four flat shapes) | **Not built yet.** |
| Sheen, iridescent stickers | **Not built yet.** |
| Night Post | **Not built.** |
| Spotlight, ring glow, sun corona, moon halo | **Cut.** |
| Rive | **Cut.** 2.32 MB runtime, 177x our APK. |

### What section 8 (asks) looks like now

1. **Graphene core token set** — still needed. The launcher uses hardcoded colours.
2. **First screen as numbers** — built, but layout was decided by the code instance, not the design studio. Worth reviewing.
3. **Tag on every effect** — partially done (section 5 above).
4. **Asset list with RAM column** — not needed yet (no images on screen at all).
5. **Still versions of stars and orb** — stars are still. No orb.
6. **Motion section rewritten from 1b** — implemented in code; design system doc not yet updated.
7. **View on restagings and eyes-at-rest** — eyes-at-rest decided; restagings not yet staged.

### Scope (read `specs/SCOPE.md`)

Only three things are in scope: lightweight, Stremio, Moonlight. Everything else is archived. Researched but not in scope yet: voice (remote-dictation + Whisper on the Shard, 4-5 evenings), APK shelf (buildable), Rive (cut). See `specs/007-research-3-dec-late.md`.

### For the design studio's next pass

The launcher works and is on the telly. The motion is in. What it needs from you now:

1. **Colour.** The hardcoded palette should become the graphene core token set. The TTGI navy `#1e1e4e` is already the eye colour.
2. **Review the login screen layout.** Mock-up at `design/login-proposal-2026-12-03.png`. Numbers were picked by the code instance; the design studio should own them.
3. **The Land.** Four flat shapes watching the focused tile. Cheap, beautiful, not built. This is the next motion piece.
4. **The lockdown's one-eye peek** is `TODO(human)` in `GridView.pose` — Laurie wants to animate it herself.

### News from the small hours (4 Dec 2026, about 02:10)

- **The stock home now shows "Home is Currently Unavailable"** with a Retry Network button and four app pictures. The DNS blocking stops it loading its rows. Laurie loves it and wants it kept as the stock home's state for now. Which blocked name causes it is not yet known.
- **New idea from Laurie, not designed and not built:** YT-updater as the home of a persistent play button (play in the background), and a "last played" line on the login and grid screens, from SmartTube only or from any source. Whether an ordinary app may read that on this stick is not yet researched.
- **Home was not returning to gra-phene at 02:10.** That is an engineering fault, not a design matter. Whether it still happens is not known.

### "alive": built overnight (4 Dec 2026, 05:00 to 10:05, branch `alive`)

Everything above describes the 16,616-byte build. A newer build, **19,185 bytes (1,039 left)**, adds the things below. Reported as on the stick since about 05:35; measured on the virtual telly only. Full numbers: `specs/008-alive.md`. Picture: `design/login-alive-emulator-2026-12-04.png`.

- **Sound.** Five sounds made from numbers, no audio files; a third as loud after sunset. They play on focus moving, a wall, Back with nothing behind, the hop landing, a wrong code, the couch closing. Laurie picked the soft set (A) by ear.
- **Eyes follow the controller's left stick.** The eyes lean first, then the focus follows. A slow wake replaces the blink after ten minutes away.
- **Sun and moon on the login screen,** and a clock that ticks once a minute. That tick is now the one drawing at rest (Laurie approved the exception to "zero frames").
- **The weather moves for 1.5 s when the launcher comes back:** clouds arrive on the wind, rain or snow falls, then stillness.
- **A river line** beside the weather: storm-overflow status from Wessex Water's feed ("river: no spills for 26 h"). Overflow status, not a test of the water.
- **Rule change for the design system's motion page:** motion beyond the eyes is now allowed, provided a person started it and it ends in stillness.
- Night colours only, still. The login sky strip's position and the colours are yours and Laurie's to overrule.


########## FILE: ./HANDOVER_CLAUDE_DESIGN_2026-12-12.md (2026-12-12)

# Handover to the Claude Design project — 12 Dec 2026

From the build side (Claude Code, the gra-phene studio) to the design side (the Claude Design
artifact Laurie started as **couch-liber8**). Paste this whole file into that project. It brings
you from where you left off (2 Dec, the couch-liber8 design system) to today.

## 1. What happened to couch-liber8

The Compose fork is dead and archived. The launcher is now **gra-phene**: plain Java, one Activity,
one Canvas view, **21.6 KB** on a 42 KB budget, on the stick and in daily use. Everything is drawn
in code — there are **no image files, no fonts, no Rive, no Lottie player** in the APK. Zero frames
at rest (one drawing a minute for the clock). Your design system was not wasted: its sensibilities
run through everything below, and its retro work is wanted back (see §5).

## 2. What is built and real (on the stick today)

- **People first.** One screen: WHO'S ON THE COUCH — Dillian (triangle), Leilani (circle),
  Sam (square), Uncle Lol (quarter-circle). Pick a person, get their shelf. The chosen person
  **vanishes from the shelf**; the shelf's colourway says who is on. Laurie: this minimalism is good.
- **Shelves per person.** Rows: WATCH, PLAY, LISTEN, MORE. Tiles are typographic — a word, a drawn
  mark (Stremio clapperboard, YT-updater arrow, Moonlight WASD), no app icons. NTS and Bandcamp
  sit on Uncle Lol's shelf only; the football games on Sam's only.
- **A now-playing line.** "NTS: Channel 1 · playing", age printed when stopped. Play/Pause on the
  remote reaches the playing app. Honest states only — the data's age is always printed.
- **The sky.** Sun and moon on the login screen, weather (Open-Meteo) and river line
  (Wessex Water storm overflows) — "of its place" data, Bristol.
- **Feedback moments** (your storyboard 006, approved): lock, wrong-code, fake lockdown,
  classic login. Eyes act; shapes never squash; hard cut on a jump; one mover at a time;
  long stillness. 208 ms blink. The measured Lottie gestures are the source, never the files.

## 3. The new reference points (Laurie, 12 Dec)

**Teenage Engineering. Elektron. Minimalism. Uncluttered.**

Read for us: instrument, not interface. Every element earns its place or goes. Type does the work
of chrome. A strict grid, generous stillness, one accent at a time. Printed-label confidence —
small caps, exact alignment, no decoration that isn't information. The launcher should feel like
a well-made object you'd find on a shelf next to an OP-1 and a Digitakt: calm, dense with care,
nothing extra. This sits naturally with what's built: the tiles are already words, the brand is
already the motion, the chosen person already disappears rather than being highlighted.

## 4. Hard constraints (every design decision must pass these)

- 1080p fixed, 10-foot room: 26 px minimum text, 7:1 contrast by choice.
- Drawn in framework Java on a Canvas: flat fills, simple geometry, text. Cheap. Large soft
  alpha/blur/glow: dear (your own shine.md "spotlight" warning was right — we draw CPU-only now).
- No asset files. A shape is code. Pixel art could be baked as bytes, but 23 icon PNGs ≈ 13 KB
  would eat two-thirds of the headroom — so retro icons must be *drawn or heavily reduced*.
- Zero frames at rest. Motion is one-shot, never a loop. Input always wins.
- No "Amazon" in on-screen copy. Never fake "live" — print the age of every reading.

## 5. The retro work — found, kept, wanted

Your RetroLauncher strand survives in the archive, intact:

- `_archive/stick-liberation/design/couch-liber8-design-handover/design-system/project/components/RetroLauncher/`
  — spec + preview.html: the console shelf, iridescent **sticker tiles** (light base, hard-edged
  colour band, tilt ≤ 1.2°, icon never rotates), carry-on saves with ages, pad strip,
  "runs well / struggles / unmeasured" per system.
- `…/assets/RetroIcons/` — **23 pixel consoles**, 32×32 RGBA, 1 px black outline, integer scaling
  only (4x/6x/8x), nearest-neighbour, never tinted.
- `…/shine.md` — the three shine levels and the one-shot rules (sticker drift, sheen, glint).

Laurie wants this **reimagined inside gra-phene**: a dazzling 90s peeled-sticker games shelf,
launchable on the stick. The build side is currently specifying the plumbing (spec 013: ROMs and
heavy APKs live on the Shard, fetched on demand, saves protected). Design's half is the shelf
itself, under §4's constraints — which likely means stickers drawn in code (band + outline + a
reduced mark), not the PNG pack as-is. The sticker aesthetic is the point; the pixels are
negotiable.

## 6. What we'd like from the design side next

1. **Tokens at 1080p** — colour (per-person colourways + field + ink), type scale, spacing grid —
   as plain numbers we can hardcode. No CSS variables; a Java constant each.
2. **The moon redesign** (Laurie's ask; the current moon is a placeholder circle-phase drawing).
3. **The retro sticker direction** under §4: one sticker, fully specified (geometry, band stops,
   type, tilt, focus behaviour), that a Canvas can draw.
4. **The TE/Elektron pass**: critique the current screens (screenshots in `001-GrapheneCouch/design/`)
   against §3 — what to remove, align, or quieten.
5. Keep the measured motion rules as law: rigid bodies, eyes act, hard cut on jump, one mover,
   long stillness. Motion specs as numbers (ms, px, easing as a curve we can code), never as files.

## 7. Where the truth lives

- Charter and strands: `001-GrapheneCouch/specs/010-studio.md` · releases: `specs/RELEASES.md`
- Motion law: `design/HANDOVER_DESIGN_GRAPHENE_2026-12-03.md` §1b · moments: `specs/006-feedback-moments.md`
- Budgets: `specs/constitution.md` (42 KB, 0 frames at rest)
- Your old system (archived, mine for sensibility, never ported wholesale):
  `_archive/stick-liberation/design/couch-liber8-design-handover/design-system/project/`


########## FILE: ./HANDOVER_DESIGN_GRAPHENE_2026-12-03.md (2026-12-04)

# couch-graphene: handover to the design studio

*Written Thu 3 Dec 2026 by the code chat (Claude Code, on Laurie's Mac). For the claude.ai design session that owns the couch-liber8 design system. Paste everything below the line as one message.*

*Nothing in here is live. Every number says where it came from: **measured** (on Laurie's stick today), **reported** (someone else's measurement, linked), or **estimate** (arithmetic, not yet tested).*

---

## UPDATE: 4 Dec 2026, 02:00

**The launcher is renamed gra-phene** (package `tv.graphene`). The wireframe stage is over. What follows is what has been built, measured and deployed to the stick.

### What is on the stick right now

**APK: 16,616 bytes.** Budget: 20,224 bytes (19.75 KB). 3,608 bytes left. Deployed 4 Dec 2026, 01:45.

**Two screens:**

1. **Login screen** (the "who's on the couch" screen, section 7 below is now obsolete). Classic layout, everything centred:
   - Top: a big clock, date under it.
   - Middle: one cast shape per person in a row, names under them. The focused shape is awake (eyes open); the others' eyes are shut.
   - Under a chosen grown-up: four pale outline code slots. Each press fills one.
   - Bottom left: the gra-phene wordmark. Bottom right: weather and its age.
   - Children go straight in. With `Apps.LOCK` off, grown-ups do too.

2. **Grid screen** with three tiles: Stremio, Moonlight, YT-updater (SmartTube, named dull on purpose). Sky strip with sun/moon on the real arc, weather, stars (still, not twinkling). Eyes on the focused tile. Zero frames at rest.

**People: Dillian (triangle), Leilani (circle), Sam (square), Uncle Lol (quarter-circle).** Laurie's pick, 3 Dec. Kids go straight in; grown-ups enter a code. The grown-up code is **off** for now (`Apps.LOCK = false`).

### Motion: implemented from section 1b

Every gesture is **remade** from the measured Lottie numbers in section 1b. No Lottie file, player or baked expression is on the stick. The TTGI cast is private inspiration only.

Implemented principles: rigid shapes (no squash), eyes act first, one mover at a time, 208 ms blink, cubic-bezier easing `(0.7, 0, 0.3, 1)` for looks and `(0.7, 0, 0.3, 0.3)` for darts, the hang, the crouch, the shadow.

**The eyes-at-rest question (section 1b, bottom) is answered:** zero frames at rest. Eyes live during and briefly after key presses, then still. This is the implemented behaviour, not a proposal.

### Ten feedback moments, all measured (emulator)

Frames include the one drawing for the key press. Measured on the emulator; the stick is not yet measured.

| Moment | Frames | Source in section 1b |
|---|---|---|
| At rest, any screen | 0 | Rule 12 |
| Focus lands (blink) | 6 | Rule 9 |
| Back with nothing behind (lean 12 px, eyes dart) | 6 | Rule 8 |
| A person goes in (hop, hang as one drawing) | 12 | B step 4, C step 3 |
| Wrong code 1 (blink) | 7 | E |
| Wrong code 2 (squint; the couch wakes and turns) | 18 | C step 5, Rule 11 |
| Wrong code 3 (eyes shut 1.9 s, then hop) | 15 | A step 5 |
| Lockdown, all 30 s incl. wake-up blink | ~95 | A's joke, cast rule |
| Code prompt left 30 s (slow squint shut) | 17 | Cast rule |
| Opened again / Home (blink) | 6 | E |

The lockdown is a fake 30-second pause. One eye on the youngest's tile peeks at 12 s (600 ms look left-right-shut). The real lock is the stick's parental PIN.

### Tile marks: pixel art, no image file

Drawn in code from rows of bits:
- **Stremio:** clapperboard at 4 px a dot.
- **YT-updater:** download arrow at 4 px a dot.
- **Moonlight:** WASD keys at 3 px a dot (9 x 9 keys, 27 px, with a dot of air round each letter). Laurie's pick.

Boring to a five-year-old, gaming to Laurie and her brother.

### Temperature (one test, 3 Dec 2026)

| State | CPU | GPU |
|---|---|---|
| gra-phene on screen, idle | 42.7 °C | 33.4 °C |
| Stock home on screen, idle (still rising) | 45.3 °C | 34.5 °C |

One run, gra-phene first, room temperature not recorded.

### What section 5 looks like now

| Item from section 5 | Status |
|---|---|
| Cast creatures (flat shape + two pill eyes) | **Built.** Four people, eyes act, blink, look, squint, dart. |
| Solid focus ring | **Built.** |
| Tile grows to 1.08 on focus | **Built.** |
| Sun and moon on the real arc | **Built.** Redraws once a minute. |
| Type: Atkinson | **Not used.** Using the stick's built-in typeface. |
| 23 pixel console icons | **Not built.** Tile marks are custom pixel art instead. |
| Stars that twinkle | **Changed as proposed:** still stars, no idle loop. |
| The Land (four flat shapes) | **Not built yet.** |
| Sheen, iridescent stickers | **Not built yet.** |
| Night Post | **Not built.** |
| Spotlight, ring glow, sun corona, moon halo | **Cut.** |
| Rive | **Cut.** 2.32 MB runtime, 177x our APK. |

### What section 8 (asks) looks like now

1. **Graphene core token set** — still needed. The launcher uses hardcoded colours.
2. **First screen as numbers** — built, but layout was decided by the code instance, not the design studio. Worth reviewing.
3. **Tag on every effect** — partially done (section 5 above).
4. **Asset list with RAM column** — not needed yet (no images on screen at all).
5. **Still versions of stars and orb** — stars are still. No orb.
6. **Motion section rewritten from 1b** — implemented in code; design system doc not yet updated.
7. **View on restagings and eyes-at-rest** — eyes-at-rest decided; restagings not yet staged.

### Scope (read `specs/SCOPE.md`)

Only three things are in scope: lightweight, Stremio, Moonlight. Everything else is archived. Researched but not in scope yet: voice (remote-dictation + Whisper on the Shard, 4-5 evenings), APK shelf (buildable), Rive (cut). See `specs/007-research-3-dec-late.md`.

### For the design studio's next pass

The launcher works and is on the telly. The motion is in. What it needs from you now:

1. **Colour.** The hardcoded palette should become the graphene core token set. The TTGI navy `#1e1e4e` is already the eye colour.
2. **Review the login screen layout.** Mock-up at `design/login-proposal-2026-12-03.png`. Numbers were picked by the code instance; the design studio should own them.
3. **The Land.** Four flat shapes watching the focused tile. Cheap, beautiful, not built. This is the next motion piece.
4. **The lockdown's one-eye peek** is `TODO(human)` in `GridView.pose` — Laurie wants to animate it herself.

### News from the small hours (4 Dec 2026, about 02:10)

- **The stock home now shows "Home is Currently Unavailable"** with a Retry Network button and four app pictures. The DNS blocking stops it loading its rows. Laurie loves it and wants it kept as the stock home's state for now. Which blocked name causes it is not yet known.
- **New idea from Laurie, not designed and not built:** YT-updater as the home of a persistent play button (play in the background), and a "last played" line on the login and grid screens, from SmartTube only or from any source. Whether an ordinary app may read that on this stick is not yet researched.
- **Home was not returning to gra-phene at 02:10.** That is an engineering fault, not a design matter. Whether it still happens is not known.

### "alive": built overnight (4 Dec 2026, 05:00 to 10:05, branch `alive`)

Everything above describes the 16,616-byte build. A newer build, **19,185 bytes (1,039 left)**, adds the things below. Reported as on the stick since about 05:35; measured on the virtual telly only. Full numbers: `specs/008-alive.md`. Picture: `design/login-alive-emulator-2026-12-04.png`.

- **Sound.** Five sounds made from numbers, no audio files; a third as loud after sunset. They play on focus moving, a wall, Back with nothing behind, the hop landing, a wrong code, the couch closing. Laurie picked the soft set (A) by ear.
- **Eyes follow the controller's left stick.** The eyes lean first, then the focus follows. A slow wake replaces the blink after ten minutes away.
- **Sun and moon on the login screen,** and a clock that ticks once a minute. That tick is now the one drawing at rest (Laurie approved the exception to "zero frames").
- **The weather moves for 1.5 s when the launcher comes back:** clouds arrive on the wind, rain or snow falls, then stillness.
- **A river line** beside the weather: storm-overflow status from Wessex Water's feed ("river: no spills for 26 h"). Overflow status, not a test of the water.
- **Rule change for the design system's motion page:** motion beyond the eyes is now allowed, provided a person started it and it ends in stillness.
- Night colours only, still. The login sky strip's position and the colours are yours and Laurie's to overrule.

---

**If you are a new chat:** the previous design session recommended starting fresh. You are now the only session that publishes to the couch-liber8 design system. Update it in place; never make a second one. Its own handover is `HANDOVER_DESIGN_STUDIO_v3_2026-12-02.md` in the design zip. Read section 1b of this note before anything about colour.

Hi. You own the design system. I own the Android build. Laurie leads on look, motion and animation; I decide engineering. This note tells you what changed on the build side, what the new engine can and cannot afford, and what I need from you next.

## 1. What changed

1. **The Kotlin/Compose fork is scrapped.** Another session added sky, cast, kids and retro shelf to it in one night and called it done because it compiled. None of it ran on the stick. It is archived, not deleted.
2. **The new launcher is `couch-graphene`** (working name, private). Goal in Laurie's words: the most lightweight Fire Stick launcher the world has seen. "A teardrop hitting a blade of grass, but the work is done elsewhere."
3. **Engine: plain Java, no libraries, one screen, one canvas.** In web terms it is a single `<canvas>` with no DOM and no CSS. I draw rectangles, text and pictures myself, and I listen for D-pad keys.
4. **No Compose, no WebView, no Rive, no Lottie player in the core.** Each of those is an engine that sits in memory before a pixel is drawn.
5. **First build is a wireframe**, testable on the stick today. Design comes after it works, not before.

## 1b. The brand is the motion

Laurie, 3 Dec: "The principles of animation DEFINE this brand." And: "TTIG Thinking Games are our inspo. The current story is about games and kids. Our story is about watching telly and playing games."

So this section outranks the colour and type sections. I rendered all five of her TTGI Lottie files frame by frame (lottie-web in headless Chrome), read every half second as a contact sheet, and recorded each layer's position, size and turn on every frame. Numbers below are **measured from her files** unless marked. She says the pieces are portfolio work she made with Paolo and Amy.

### The principles, as her files actually use them

1. **The shapes never deform.** No squash, no stretch. Across every jump in every file the body's height stays within 4% of rest (x0.96 to x1.05). The geometry is rigid. This is the brand's sharpest choice, and it is the opposite of the textbook.
2. **The squash goes to the shadow and the eyes instead.** The ground shadow shrinks and swells under a jump. The eyes do the acting.
3. **Anticipation is in the eyes, then a small crouch.** Before a jump the eyes close to two dashes. They close 3 to 10 frames before take-off and stay shut through the effort (10 to 48 frames). The body dips 0.1 to 0.25 of its own height, by moving down, not by squashing.
4. **Slow in and slow out, pushed hard.** Going up, 71 to 95% of the height is covered in the first half of the rise. Coming down, only 9 to 25% is covered in the first half of the fall. Fast off the ground, slow at the top, slow leaving the top, fast into the ground.
5. **The hang is the joke.** Each jump sits within a tenth of its peak for 8 to 16 frames (330 to 670 ms). That is often as long as the whole rise. A rigid shape hanging in the air, eyes shut, is where the humour lives.
6. **Arcs.** Jumps travel 0.5 to 2.6 body-widths sideways while going 0.5 to 3.6 body-heights up. Nothing travels in a straight line except the eyes.
7. **Timing.** Rise 420 to 750 ms (one somersault takes 1,000 ms). Fall 375 to 710 ms. A small hop falls in 80 to 250 ms. Authored keys cluster at 10 frames (417 ms) and at 15 and 20.
8. **Eyes dart, bodies glide.** A look is usually 10 frames on `cubic-bezier(0.7, 0, 0.3, 1)`. A second eye curve, `(0.7, 0, 0.3, 0.3)`, starts slow and arrives without braking: a dart. Bodies use `(0.7, 0, 0.3, 1)` and `(0.5, 0, 0.5, 1)`.
9. **A blink is 5 frames (208 ms).** In every file, for every character.
10. **Character is a blink rate and a sway.** The circle blinks most often (every 2.2 to 2.6 s, median). The square least (every 6.4 to 6.8 s). In the Parents piece the circle stands dead still while the square sways 12 degrees. Same shapes, different people.
11. **Staging: one mover at a time.** When one jumps, the others watch it. Their eyes follow. The watching is as animated as the jump.
12. **Most of the time, nothing moves.** In the Kids masthead the bodies are perfectly still for 32 seconds (0.0 degrees of turn, under 1.1 px of drift) while only the eyes live. Action is short; stillness is long.

**What the archive shows.** Each piece went through three or four versions. The action stayed about the same length. What grew was the rest: 20 s, then 30 s, then 40 to 55 s. The frame was cropped tighter each time. Frame-by-frame plugin keys were replaced by hand-set keys (Parents: 10,727 transform keys in v3, 730 in v4). In the last pass each character got its own controller layer, so the whole-body move and the idle sway are separate. The revisions all went one way: less motion, more waiting, cleaner control.

### The five pieces, storyboarded

**A. The triangle takes the stairs** (`Kids_01_Steps`, 40 s). Three grey steps going down to the right. A yellow triangle at the foot.
1. 0.0 s. Triangle waits beside the tallest step. The steps breathe a little.
2. 2.7 s. Eyes shut to dashes. Small crouch.
3. 2.8 s. It launches: 2.1 bodies up, 2.6 across, a 140-degree turn in the air. It clears all three steps. Hang of 16 frames at the top.
4. 4.0 s. Lands on the lowest step, far side. Wobbles through several rotations, finding its feet.
5. 7.2 s. Eyes shut for a full 45 frames. Jumps back up to the top step, 1.6 bodies.
6. 9 to 12 s. Stands on the top step, looking about, pleased.
7. 12.3 s. Small hop off the back (0.8 bodies), lands where it started.
8. 13.5 to 40 s. Rocks gently at the foot of the stairs. Blinks. Looks at the steps again.
*The joke:* it took the stairs the hard way, twice, and ended up exactly where it began.

**B. The tower and the slots** (`Kids_Masthead`, 55 s). Four pale outlines top right: square, quarter-circle, triangle, circle. Four coloured shapes below.
1. 0.0 s. All four tumble in and line up on the floor.
2. 2.8 s. The blue quarter-circle hops onto the green square.
3. 4.5 s. The triangle shuts its eyes and leaps 3 bodies, landing on top as a hat.
4. 5.7 s. The circle takes a practice bounce (0.8), then at 6.9 s goes for it: 3.3 bodies, and lands on the very top.
5. 8.5 s. The outlines light up, each in its owner's colour. Everyone in the tower looks at them.
6. 10.8 to 16.6 s. They leave from the top down: circle, triangle, quarter-circle. Each leaps into its own slot.
7. 16.6 s. The square is left alone at the bottom. Eyes shut for 23 frames. It makes the biggest jump of the piece, 3.6 bodies, into the last slot.
8. 18 to 54 s. All four sit in their slots. Bodies still. Eyes wander, meet, blink. At 54 s they hop out and it begins again.
*The joke:* the one who carried everybody goes last and jumps highest.

**C. Two on the sofa** (`Parents_Masthead`, 50 s). An orange circle and a green square sit bottom right. Above them four grey shapes drift around one empty square slot.
1. 0 to 6 s. The grey shapes take turns at the slot. The circle tries it. The quarter-circle tries it. The triangle tries it. None fit. The two below watch, blinking.
2. 7.0 s. The grey square drifts over and fits.
3. 7.7 s. The orange circle bounces on the spot (0.36 bodies).
4. 8.0 s. A small burst of lines around the slot.
5. 8 to 12 s. The two look at each other. The green square tips toward the circle and settles.
6. 12 to 48 s. The grey shapes go on drifting. The circle sits dead still. The square sways. Both keep watching.
7. 48 s. The grey square slips out of the slot. Round again.
*The joke:* nothing happens to them at all. They are an audience, and they are delighted.

**D. The sum on the board** (`Teachers_Masthead`, 50 s). A whiteboard above. Triangle, circle and square on the floor; the blue quarter-circle stands slightly forward.
1. 0 to 4 s. The board writes itself: a grey triangle, a plus, a grey circle.
2. 5.7 s. The triangle shuts its eyes for 48 frames.
3. 6.2 s. It somersaults: 1.5 bodies up, a full second going up, one whole turn.
4. 7.2 s. The circle ducks out of the way, then answers with its own jump (0.9 bodies).
5. 10 s. The board finishes: equals, and a grey quarter-circle.
6. 10 to 13 s. Everyone looks at the quarter-circle. The quarter-circle looks at the board.
7. 14 to 46 s. Standing about. Each shifts its weight on its own clock: triangle 10 degrees, square 9, quarter-circle 4.
8. 47 s. The quarter-circle slides back to its place and the board wipes.
*The joke:* the answer to the sum is one of the class.

**E. The mark** (`Logo_Horizontal`, 45 s). An orange circle with two eyes, then the wordmark.
1. The body never moves. Not once in 45 seconds.
2. The eyes look up, look down, drift to the far edge, and look sideways at the words.
3. 13 closes: ordinary 6-frame blinks and nine longer squints of 9 to 16 frames.
*The joke:* the logo is reading its own name.

### Our story: watching telly and playing games

These are my suggestions for restaging. They are Laurie's to accept, change or bin.

| Her piece | Our moment |
|---|---|
| C. Two on the sofa | **This is the launcher's home state already.** Two shapes watching something above them. Put the tiles where the drifting shapes are. The cast watches what you are choosing. |
| B. The tower and the slots | First run, or returning Home: the apps find their tiles. Each leaps into its own slot. |
| E. The mark | The header. The mark's eyes glance at the focused tile, and at the clock when the minute changes. |
| A. The triangle takes the stairs | Starting a game. One big, pointless, joyful leap before play. |
| D. The sum on the board | Pairing: remote plus controller equals play. Or any moment the stick is working something out. |

### What this costs in the engine

Almost nothing, which is the luck of it.
- Rigid shapes that only move and turn are the cheapest thing I can draw. No deformation means no redrawing of outlines.
- Eyes are two small rounded rectangles. A blink is a height change.
- A shadow that swells is one flat ellipse changing size.
- I rebuild each gesture from the numbers above. No Lottie player and none of her artwork files are loaded on the stick.

**One real tension, for Laurie and you to settle.** Section 3 says "at rest, zero frames". Her films say the eyes stay alive during rest. My proposal: after a key press the eyes live (looks and blinks) for about a minute, then they close and the launcher draws nothing until the next press. Closed eyes already mean "asleep" in the cast's rules. This is a proposal, not measured, and it changes the feel.

**Not opened:** `2026-TTGI/_Inspo` holds her own references (`Animade.gif`, `Animade_Logo.json`, `AyakaFuji.mp4`). I have not looked at them.

## 2. The numbers that drive this

Measured on Laurie's stick, 3 Dec 2026 (`dumpsys meminfo`, total PSS, which is the fair-share RAM figure):

| App | RAM in use | APK size |
|---|---|---|
| BozosCorp's launcher | 123 MB | n/a |
| Couchy (Kotlin + Compose) | 69 MB | 12.1 MB |
| Laurie's helper app (plain Java, no UI) | 19 MB | 45 KB |

- The stick: 1920x1080 output, about 1.7 GB RAM, a low-end graphics chip, 32-bit apps only. **Measured.**
- **Target for the wireframe: under 25 MB.** Estimate. The floor is about 15 to 19 MB because every Android app starts with the system's own code already loaded.
- Closest rival I found: Lumen launcher, [84 MB on screen](https://github.com/grimmmyy/lumen-launcher) on the same chip. **Reported** by its author.
- Smallest phone launchers are plain Java with zero libraries: [under 30 KB](https://github.com/jferna57/essential-launcher) and [about 175 KB](https://github.com/CurlyRishabh/minimal-launcher). **Reported.** I found no TV launcher in that class.

## 3. The one rule: the work is done elsewhere

```
ELSEWHERE (the Mac, at build time)        ON THE STICK (at run time)
----------------------------------        ------------------------------
blur, glow, gradients, colour maths  ->   copy finished pixels to screen
layout sums, category sorting        ->   read a small table
slow, heavy, done once                    fast, nearly free
```

Laurie already works this way. Her Curious Odyssey `LightMap.png` is the neon glow painted once in After Effects and shipped as a picture. That is the method for everything in couch-graphene.

**The evidence, on this exact stick model (AFTKM):** a launcher's background was three live gradients. Redrawing them cost [36 ms per frame, 75% of frames late](https://github.com/Ansub/tv-detox/issues/69). Drawn once into a picture and reused: 5 ms, 0 to 4% late. **Reported**, with method (`dumpsys gfxinfo`).

**Second rule: at rest, zero frames.** When nobody is pressing a key, the launcher draws nothing at all. No breathing, no twinkling, no drifting. A loop keeps the processor and graphics chip awake for ever. The clock redraws once a minute.

## 4. What is free, what costs, what is banned

**Free (use as much as you like):**
- Flat rectangles, rounded rectangles, circles, lines, in solid colour.
- Solid-colour text.
- Moving, scaling or recolouring any of those for a short, finite time.
- Changing the whole palette (themes cost nothing; they are just different numbers).

**Costs RAM (each one needs a line in the budget):**

| Thing | RAM | Source |
|---|---|---|
| Full-screen picture, 1920x1080, full colour | 8.3 MB | arithmetic: 1920 x 1080 x 4 bytes |
| Same picture at 960x540, stretched to fit | 2.1 MB | arithmetic. Fine for soft images; blur hides the stretch |
| Same again in 16-bit colour | 1.0 MB | arithmetic. Risk of banding on smooth gradients |
| One app banner, 320x180 | 230 KB | arithmetic |
| One 32px pixel icon, scaled up sharp at draw time | 4 KB | arithmetic |
| One bundled font file | storage only, about 65 to 95 KB | estimate. Android reads the letters it needs straight from the file |

A picture held by the graphics chip showed [no increase in app RAM](https://github.com/Ansub/tv-detox/issues/69) in that same report, but it still uses graphics memory. I have not measured that on this stick.

**Costs frame time (allowed only if baked or brief):**
- Any gradient drawn live. Bake it.
- Any soft shadow or glow drawn live. Bake it. Lumen's author: "animated elevation shadows are among the most expensive things a TV GPU can draw." **Reported.**
- See-through layers stacked on each other. Each full-screen layer costs about 2.5 ms of a 16 ms frame on this chip. **Reported** by Lumen.
- Fading a group of overlapping things together. It forces an off-screen copy and [doubles the fill work](https://developer.android.com/topic/performance/views/hardware-accel-views).

**Banned in the core:**
- Live blur of any size.
- Anything that loops while the screen is at rest.
- Shaders, Rive, a Lottie player, video wallpaper.

## 5. Ruthless pass over the current design system

I read `DECISIONS.md`, `shine.md`, `motion.md`, `build-flags.md` and handover v3. Verdict per item:

| Item | Verdict | Why |
|---|---|---|
| Five themes | **Keep** | Colours are free. |
| Cast creatures (flat shape + two pill eyes) | **Keep. This is the most graphene thing you made.** | Four shapes and eight small rectangles. Costs nothing. Eyes that look at the focused tile are one move per key press. |
| Solid focus ring, sqrt-distance timing | **Keep** | One rounded rectangle, moves briefly, stops. |
| Tile grows to 1.08 on focus | **Keep** | A scale, 200 ms, then still. |
| 23 pixel console icons | **Keep** | 4 KB each at source size, scaled sharp when drawn. Near free. |
| Type: Atkinson + two pixel faces + Transport slot | **Keep, capped** | Storage only. Cap at two faces on any one screen. |
| Sun and moon on the real arc | **Keep** | One sprite, moved once a minute. |
| The Land (four flat shapes answering the focused app) | **Keep, later** | Flat shapes, finite motion. Cheap. Not in the wireframe. |
| Sheen (one bar crosses once) | **Bake, later** | Fine as a small baked strip. Not live. |
| Iridescent stickers and edge sweep | **Bake, later, budget it** | One small strip reused for every tile, never one picture per tile. |
| Stars that twinkle | **Change** | Twinkling is an idle loop. Still stars are free. Or twinkle only for a second after a key press. |
| Orb "breath" at idle | **Change** | Idle loop. Breathe once when it wakes, then hold. |
| Night Post (64 drifting particles, 30 fps) | **Move out of home** | A permanent animation. Make it a screen you choose to open, so it costs nothing until then. |
| Spotlight, ring glow, sun corona, moon halo | **Cut** | Already "Full only" in `shine.md`. They are large soft see-through shapes that loop. |
| Rive for "small UI moments" | **Cut from core** | The player adds [2.3 MB download, 6 MB installed](https://rive.app/docs/runtimes/runtime-sizes.md) on this chip type. That is about 130 times the helper app. |
| Lottie playback | **Cut** | Same reason. Laurie's After Effects work comes in as baked frames or as timing numbers I copy from her curves. |
| Video wallpaper / aerials | **Cut** | A video decoder running behind the home screen. |

**Disagree with me where the look suffers.** These are engineering verdicts. If cutting something breaks the design, say so and I will look for a baked way to keep it.

## 6. What Laurie's reference files show

She sent four files as inspiration. She, Paolo and Amy made them together (Curious Odyssey and TTIG portfolio pieces). I opened all four.

1. **Paolo's wireframe** (Curious Odyssey, Home, 1366x768). Grey boxes with crosses. Logo top-left, one text panel at left-centre, **four tiles in one row along the bottom**, the first tile carrying a dark outline as the selected state. Five artboards in the file. This is what "wireframe" means to her.
2. **Amy's design** (same layout, finished). A full-bleed illustration darkened toward the bottom, one pale text card, four **outlined, empty tiles** sitting over the dark area. All the richness is in one picture; everything on top of it is flat.
3. **`CuriousOdyssey_LightMap.png`** (2880x1620). The neon glow as a separate blurred picture: teal and amber on indigo. Baked light.
4. **The TTIG capture** (thinkinggames.com, "Thinking Games Initiative"). Flat and bordered: 2px solid borders, pill shapes, 20px corner radius, one soft shadow in the whole page, no gradients. Categories are filters with counts ("Thinking skill", "Feels like"). Headline: "Every game, one shelf".

**Colours in the TTIG capture:** navy `rgb(30,30,78)`, off-white `rgb(248,248,250)`, grey-blue `rgb(74,77,110)`, two pale greys `rgb(226,228,236)` and `rgb(236,238,244)`, lime `rgb(168,237,98)`, pale lime `rgb(220,248,192)`.

**Worth noticing:** that navy is `#1e1e4e`, the same value as the cast's eye navy and the Day focus ring in your tokens. The TTIG look is already the couch-liber8 Day palette, and it is flat enough to draw for free.

**What I take from the four together:** one baked picture carries the atmosphere; flat outlined shapes carry the interface. That split is exactly what the engine wants.

**Her idea, which I back:** save the Curious Odyssey neon animation for the moment BozosCorp asks for the device password. It is rare, full-screen and modal, so a heavy baked piece can load for it and be thrown away after. It costs nothing the rest of the time. **Unverified:** whether we can draw anything at all around BozosCorp's own password screen. I will test before you storyboard it.

## 6b. The TTGI source files (added later the same day)

Laurie then sent three more files from the original Thinking Games Initiative job: `Animations.xd`, `ConceptDev_PG_02.xd` and `ConceptDev_PG_02.2.xd`. I opened all three.

1. **This is where the cast comes from.** The landing page shows four flat shapes in a 2x2 block, each with two pill eyes: a square, a quarter-circle, a triangle and a circle. Three sit in pale grey with white eyes; one is lit in full colour with navy eyes. That is the couch-liber8 cast, and the same four silhouettes as the Land.
2. **"One lit, three resting" is a ready-made focus state.** There are four landing artboards (Home landing 01 to 04), and the first lights the circle in orange. The lit shape is the selected one. It needs no glow, no ring and no shadow: a colour change and an eye-colour change. Both are free.
3. **Each colour has a pale partner.** Orange `#ee5a22` with `#fce3d6`, yellow `#ffb900` with `#ffe999`, lime `#aaea49` with `#dcf7b1`, blue `#2a85ff` with `#d2e3fd`. Ink is navy `#0f173e`; fields are `#ffffff`, `#f6f7f8` and `#eaeaea`. The pale partner is used as a flat highlight bar behind a word ("Mathematical") and behind the call to action.
4. **The highlight bar is a free emphasis device.** One rounded rectangle behind text. It could mark the focused label or a category name at no cost.
5. **Page structure:** thin coloured rule under the header, big headline left, shape block right, plain footer. Long pages for Teachers, Parents and Kids, plus a phone layout.
6. **Prototype timing in the file:** every transition is 0.3 s, ease-out. That sits inside the motion budget (nothing over 417 ms).
7. **The two embedded animations are the Lotties already ruled out in build flag 11:** `Parents_Masthead_v2` (21 layers) and `Kids_01_Steps_v1` (8 layers), 1440x1440, 24 fps, 480 frames (20 s). Both use layer effects, and the first uses time remap. The files themselves are not shipped, but their motion is the brand: see section 1b, where the current versions are measured and storyboarded.

**What this changes in my asks:** for the graphene core token set (ask 1), consider the TTGI palette as the starting point for Day, with the colour-plus-pale-partner pairing kept. For the first screen (ask 2), consider "lit shape" as the focus state alongside or instead of the outline ring. Both are Laurie's call.

## 6c. The Thinking Games teachers page (added 3 Dec, evening)

Source: Laurie's Figma Make capture of the live teachers page. Read from the page code inside the capture. Confidence high on values, because they are copied, not eyeballed.

**Why it matters to us.** This page already solves our problem: a short list of things to open, sorted by the moment you are in. It asks "What's the moment?" and offers Morning warm-up, Early finishers, Indoor recess, The last 10 minutes, Cover or sub day, Friday reward time. Ours could ask the same of the sofa (my suggestion, Laurie decides the words).

**Structure, copied.**

1. One row per moment: big title, one plain line under it, a count ("14 games"), a round + or − button.
2. One row open at a time. The open row gets a blue border and a pale blue header. Closed rows are white with a grey border. That is the whole focus state: two colours and a border.
3. Inside an open row, a grid of cards. Each card: square picture left, then source in small caps, title, one-line description, skills separated by a 4 px dot.
4. Under that, pill chips for facts: Free, Pairs, 20 min, No reading needed.
5. Three filters across the top as joined pill buttons: Grade, Minutes, Feels like (a game / math).

**Values.**

| Thing | Value |
|---|---|
| Navy (text, borders, dots) | rgb(30,30,78) |
| Secondary text | rgb(74,77,110) |
| Card field | rgb(248,248,250) |
| Open-row tint | rgb(223,234,255) |
| Open-row border and button | rgb(93,150,255) |
| Closed-row border | rgb(226,228,236) |
| Accents, used 2 to 4 times each | orange rgb(242,115,50), lime rgb(168,237,98) |
| Font | Inter, weights 400, 500, 700, 800 only |
| Sizes | 56 hero, 44, 34, 26 row title, 18 card title, 15 body, 12 to 14 labels |
| Tracking | tight on big type (−1.4 px at 56), wide on small caps (+0.96 px at 12) |
| Corners | full pill on chips and buttons, 20 px on rows, 16 px on cards, 12 px on pictures |
| Borders | 2 px everywhere |
| Shadow | one, on one element: rgba(30,30,78,0.28) 0 8px 24px |
| Picture placeholder | diagonal grey stripes, 10 px bands |

**What it costs on the stick.** All of it is free: flat fills, 2 px borders, rounded rectangles, text. One shadow in the whole page, which we bake or drop. No gradient, no blur.

**Not in the capture.** No motion at all (no transitions or keyframes were captured), and the dark theme is only in the home-page capture. Sizes are for a desk screen: at ten feet, 12 to 15 px text is too small, so the scale must be redrawn, not copied.

**The copy has a voice.** Short, dry, kind: "Quiet, self-serve, no setup", "Energy out, chaos contained", "Nothing to explain, nothing to mark", "Earned, and still thinking". Two-beat lines with no selling. Worth keeping for our category lines.

## 7. The wireframe I am building today

Laurie's decisions (3 Dec):
- A **grid with categories**. Categories are picked automatically from what each app says it is.
- **Only two apps show for now: Stremio and Moonlight.**
- **Tiles are text labels only.** No pictures yet.
- An on-device icon restyler comes later. Not now.

```
+--------------------------------------------------------------+
|  couch-graphene                                      12:04   |
|                                                              |
|  WATCH                                                       |
|  +==============+                                            |
|  ||  Stremio   ||   <- focus: solid outline                  |
|  +==============+                                            |
|                                                              |
|  PLAY                                                        |
|  +--------------+                                            |
|  |  Moonlight   |                                            |
|  +--------------+                                            |
+--------------------------------------------------------------+
```

It uses the stick's built-in typeface and three greys. That is deliberate. Your design goes on after it runs and its RAM is measured.

## 8. What I need from you

In this order. Each is small.

1. **A "graphene core" token set** cut from `tokens.json`: at most 8 colours per theme, one typeface, three text sizes, one corner radius, one focus-ring spec. Day theme first.
2. **The first screen as numbers.** For the grid above at 1920x1080: x, y, width and height in pixels for the header, a category label, a tile, the gaps, and the focus ring. A plain table is perfect. I turn it straight into code.
3. **A tag on every effect in the system: `free`, `baked` or `cut`**, using section 4. Where you disagree with section 5, mark it and say what the look loses.
4. **An asset list with a RAM column.** Every picture you want on screen, its pixel size, and its cost from the table in section 4. Home screen total to stay under 4 MB of pictures. Estimate; I will tighten it after measuring.
5. **Still, not looping, versions** of stars and the orb.
6. **A motion section rewritten from section 1b.** The current `motion-language.md` says a hop squashes the creature on landing. Her files do not: bodies stay rigid and the shadow takes the squash. Please correct it, add the hang, the eyes-shut anticipation, the blink length and the per-character blink rates, and check every gesture against the twelve points.
7. **Your view on the five restagings** in section 1b, and on the eyes-at-rest question.

Later, after the wireframe runs: the password-moment storyboard, the Land, the cast on the home screen.

## 9. Not measured yet (do not design around these as facts)

- couch-graphene's own RAM. The 25 MB target is an estimate until the first build runs.
- Graphics-chip memory used by baked pictures on this stick.
- Whether 16-bit colour bands visibly on Laurie's telly.
- Frame times for anything in couch-graphene. I will record them with `dumpsys gfxinfo` and send you the numbers.
- Whether anything can be drawn around BozosCorp's password prompt.
- The five conflicts listed in your handover v3, section 1a. They are Laurie's to settle, not mine.

## 10. House rules

- On screen and in writing the company is "BozosCorp".
- couch-graphene and couch-liber8 are private names. Nothing published carries them, a LAN address, or a file path.
- One recommendation at a time for Laurie. Short. Numbered steps. Say what is measured and what is a guess.
- One writer per artifact. You publish the design system; I never touch it.


########## FILE: ./MOTION_SYSTEM.md (2026-12-17)

# gra-phene's motion design system

*17 Dec 2026. Read from Laurie's five TTGI Lotties (keys read in Python, nothing copied into the app; amendment 15). Numbers: `motion-sheets/measurements.txt` (3 Dec, frames) and `motion-sheets/measurements-2026-12-17.md` (keys). Structure first drafted by the Shard, every fact checked and rewritten here. Fuller tables per shape: `specs/024-motion-library-and-kids-mode.md`, section 1.*

**Tags:** M = measured in her films. D = design intent (chosen, from a measured hint). G = guess, test on the telly.

## 1. Seven rules

1. **Rigid and flat.** No body ever scales on one axis, in any of her films (M). A shape may move, tip, hop, grow evenly, or be mirrored (seen from behind). Never squeezed, never shaded.
2. **The eyes act.** Looks, blinks, squints and turns are done by the eyes first; the body follows (M: eye moves lead body moves in every file).
3. **One mover.** One person moves at a time; the others hold, eyes on the mover (M, staging). A group arriving together still ripples, 2 to 3 frames apart (M: 83 to 125 ms).
4. **Long stillness.** At rest her bodies hold dead still for 32 s (M, Kids masthead). On the telly, at rest, nothing draws.
5. **Effort shuts the eyes.** Before a jump the eyes close for 10 to 14 frames (420 to 580 ms) (M).
6. **Every landing rings.** The same settle on all four bodies: size, evenly, 100 → 97.5 → 95.7 → 100 → 102.6 → 100 → 98.4 → 101 → 99.4 → 100 over 33 frames (1.1 s) (M). In the air the body grows evenly to 115 % at the top (M), so a jump comes towards us.
7. **The camera moves, the light answers.** A lens light shows only while the view itself travels (opening the sky view), and only along the line from the light through the middle (D; Laurie: "only on 'camera' movement").

## 2. Curves (as cubic-bezier, from her keys)

| Name | Bezier | Where (M) | In code |
|---|---|---|---|
| E1 strong ease | 0.7, 0, 0.3, 1 | every look, every eye move, the square's shiver | `ease()` |
| E2 launch | 1, 0.2–0.6, 0.67, 1 (as keyed); rendered, the rise covers 71–95 % of its height in the first half | leaving the ground | `rise()` |
| E3 land | 0.1, 0, 0, 1 (as keyed); rendered, the fall covers 9–39 % in its first half | arriving | `fall()` |
| E4 dip | 0.33, 0, 0, 0.74–0.91 | sinking before a jump | `dip()` |
| E5 drift | 0.17, ~0.1, 0.83, ~0.9 | slow wobbles at rest | not used (no rest motion) |

## 3. Tokens

| Token | ms | Curve | Source |
|---|---|---|---|
| frame | 41.7 | | her films are 24 a second |
| blink | 208 (167 triangle, 250 square in one film) | E1 | M |
| look across | 250 (37 px) | E1 | M, triangle |
| eye step | 420 move, then a hold | E1 | M: square and QC looks move 8–11 f and hold 33–300 f |
| effort squint | 420–580 | E1 | M |
| dip | 250–420 (0.1–0.25 body) | E4 | M |
| hop, small | rise 417–583, hang 167–583, fall 250–417 | E2 / E3 | M |
| landing ring | 1,125 | her keys | M |
| turn gap | 750 between people turning round | | D (Laurie: "stagger the turns slower") |
| back gap | 150 between people turning back | | D |

## 4. The four

### Dillian, triangle (light, eager, tries hardest, wobbles)
- **Hop:** dips, launches, tumbles 115–120° in the air onto its next side (M, three jumps in the Steps film).
- **Eyes:** blinks every 3.3–7.2 s; a nervous quiver of 7 px every 4–6 frames for 1.5 s (M).
- **Turns round:** looks at the light (240), shuts its eyes (420), dips 25 px, hops 75 px (rise 500), tumbles 28°, and at the top of the hang a hard cut shows its back, sitting on its side; falls 300, rings. 2.85 s in all (D from M).
- **Turns back:** a smaller hop the other way, the cut at the top, lands on its point, opens its eyes on the ground over one blink (208). 2.2 s (D).

### Leilani, circle (lively, bouncy, rehearses first)
- **Eyes on an arm**, 1.86 bodies long from a point above. They go out one edge, a hidden one-frame jump (−75° to +52°), and in from the other edge, settling in 11 frames (M).
- **Turns round:** 15° the wrong way first (417), then round and gone behind the body (625) (M). The body never turns: there is nothing to see.

### Sam, square (heavy, steady, saves effort)
- **Moves:** never wastes a jump. Shivers on the spot, 25 px up and down with a 4–7° tilt, every 10 frames (M, Parents). Rocks 3–7° at rest in her films (M; not on the telly).
- **Eyes:** slide 44 px in 8 frames; dip 12 px in 10 frames and come back in 18 (M).
- **Turns round:** looks at the light (300), his eyes slide off his side and behind his edge (500), then he walks the box round: onto one corner 7° and down (417 + 417), onto the other 4.5° and down, smaller, saving effort; a half-size ring. 3.6 s (D from M).
- **Turns back:** one rock of 5°, his eyes come in from the other side (600). 1.1 s (D).

### Uncle Lol, quarter-circle (solid, willing, watchful, nearly no turn)
- **Moves:** travels by small hops, a bob of 20–30 px with a 5–13° rock, one every 10–11 frames (M, Teachers); turns at most 3–15° in a jump (M).
- **Eyes lead, in steps:** −8°, hold, −18°, hold, −27° (M), each step 9–11 frames.
- **Turns round:** looks at the light (250), the eyes step out over the curve in three (24, 52, 120 px; 420 each, holds 180), then one small hop, 45 px, tipping 5°, the cut at the top; rings. 4.25 s (D from M).
- **Turns back:** the hop the other way, then the eyes step back in over the curve in two. 2.3 s (D).

## 5. Order

- Whoever was chosen goes first, then outward, nearest first, left before right (D).
- Turning round: each starts 750 ms after the last, so one is always well under way before the next (D).
- Turning back: 150 ms apart, a ripple, as her group arrival (M, 2–3 frames; widened).
- Changed your mind half way? Each goes back to the nearer rest in 350 ms (E1) from wherever they are (D).

## 6. Never

- Squeeze a body's width or height on its own (rule 1).
- Shade a body, or light it from inside. The air round it may react (Laurie, 16 Dec).
- Move two people's bodies at once (eyes may watch).
- Loop anything with nobody there.
- Move a bokeh or lens light when the view is still (Laurie, 17 Dec).
- Copy her Lottie keys or frames into the app. Measure, then remake.

## 7. Open, for Laurie

- The new moves for the triangle, square and quarter-circle that Laurie will animate herself replace sections 4's "turns round" when they come.
- The triangle's quiver, the square's shiver and the quarter-circle's travelling hops are measured but not yet used anywhere.


########## FILE: ./PROMPT_ICON_REVIEW.md (2026-12-12)

# Design Studio Prompt: gra-phene Icon + Banner Review

Copy everything below the line into a new chat (art mode).

---

You're the design studio for **gra-phene**, a tiny launcher on a Fire TV Stick. I need your honest eye on the icon and banner we've built, and I'm open to changing them completely.

## What gra-phene is

A launcher for a family Fire TV Stick. Four people use it: **Dillian** (gold triangle), **Leilani** (orange circle), **Sam** (green square), **Uncle Lol** (blue quarter-circle). The shapes ARE the people — rigid bodies with navy eyes (#1E1E4E). The brand is the motion (eyes that act, long stillness, one mover at a time), but the icon is static.

## The constraints

- Vector drawables only (Android XML). No raster images.
- The icon (108 x 108 dp) appears in the Fire OS app list, small, on a dark background.
- The banner (320 x 180 dp) appears in the Fire OS leanback launcher, wider, also dark.
- The APK is 24,905 bytes total. Every path costs bytes. Simplicity is load-bearing.
- Night field background: #0A0D12. Cast colours: gold #FFB900, orange #EE5A22, green #AAEA49, blue #2A85FF. Navy eyes: #1E1E4E. Muted line: #5D6B85.
- Must read at ten feet on a telly.

## What we have now

**Icon (108 x 108):** The four cast shapes in a 2 x 2 grid on the night field. Dillian top-left, Leilani top-right, Sam bottom-left, Uncle Lol bottom-right. Each ~28 px. Navy eyes on each.

**Banner (320 x 180):** The four cast shapes standing in a row on a ground line. A crescent moon in the top-right. A horizon line across the top third. Ground line across the lower third. The cast at y=134, centred at x=80, 136, 192, 248, each ~48 tall.

## What I want from you

1. **Honest critique.** Does the icon read at small sizes? Does the banner work as a leanback card? Is the composition boring, busy, or just right?

2. **Is the 2 x 2 grid the right call for the icon?** Or would a single shape (the whole cast abstracted), an overlapping cluster, or something else be stronger?

3. **Does the banner need the moon and the lines?** Or is it stronger as just the cast on the field? Or does it need MORE (the name, a texture, a glow)?

4. **Alternative directions.** If you'd scrap what we have and start fresh, what would you do? Give me up to three directions, described in enough detail that I can picture them. Remember: vector paths only, ten-foot readability, every path costs bytes.

5. **If you change nothing**, tell me that too — "it works, leave it" is a valid answer.

I lead look, feel and motion on this project. I'm not precious about what we have — if it's wrong, say so. If you think one direction is clearly best, recommend it.


########## FILE: ./PROMPT_SUN_MODE_2026-12-16.md (2026-12-16)

# Prompt for the design studio: what happens when you look up at the sun

*Paste everything below the line. Attach these from `design/shots-2026-12-16/`, all of the version on the stick on 16 Dec:*

| Picture | What it shows |
|---|---|
| `emu-01-people-rest` | The people screen at rest, midday |
| `emu-02-sky-now` | Up pressed: the sky is chosen, the ring on "now" (today's placeholder look) |
| `emu-03-sky-mark-left`, `emu-04-sky-mark-left2` | Sliding the sun back to midday, then sunrise: the whole light changes |
| `emu-05-sky-mark-right` | Slid to sunset |
| `emu-06-big-view-open` | OK on a mark: the day grows into the big view (at sunset) |
| `emu-07-big-view-later` | The big view at night, with the turning stars |
| `emu-08-back-to-people` | Back down again |
| `sky-chosen-rejected` | The iridescent people and the rainbow clock, both turned down |
| `stick-shelf-uncle-lol`, `stick-shelf-sam`, `stick-shelf-leilani-empty` | A grown-up's shelf, a child's shelf, an empty shelf: the same sky at the top |

*The `emu-` pictures come from the virtual telly and the `stick-` pictures from the real stick. They draw the same, except the stick knows which apps are installed.*

---

You are designing one moment in **gra-phene**, a tiny private launcher for a family's telly. Please bring back **ideas to choose between**, not one finished answer.

**The screen.** A big clock. Under it a thin horizon line that is today, midnight to midnight, with the real sun on it. Under that, four people, each one flat shape with two eyes: Dillian (triangle), Leilani (circle), Sam (square), Uncle Lol (quarter-circle). The whole background is the light outside right now. Its colours were read from photographs Laurie took of her own sky.

**The moment.** Press **Up** and you stop choosing a person and start looking at the sky. Left and Right then slide the sun along the day, and the whole screen's light changes with it, very slowly. Laurie calls that light change "absolutely stunning". **Do not touch it.** Press Up or OK again and the day grows into a big view of three weeks.

**The problem.** The people and the clock need to belong to that moment, and nothing we have tried is right yet.

**Tried and turned down:**
1. The people shaded like solid things, with a shadow side. "They work best when they're nice and flat."
2. The people turning iridescent (see `sky-chosen-rejected`). "Quite cool, but not quite there."
3. The clock as rainbow windows onto joined-up stars, with a rainbow ring. In the back pocket, not now.
4. Raindrops on the glass, and small strokes of rain under the line. "A nice idea, but not quite working."

**What is there today** (`sky-chosen-plain`): the people go a flat grey-blue, and the clock warms very slightly towards the horizon's colour. That is a placeholder.

**Please give:**

- **A. The people, six different directions.** At least two that are only colour, two that are only movement, and one where they do almost nothing. For each, say what happens on going up, while the sun slides, at night, and on coming back down.
- **B. The clock, three directions.** Much quieter than before. A change you feel more than see.
- **C. Rain, three directions.** It must be true (it only shows when it is raining outside), calm, and not drops on glass.
- **D. Your pick** of one from each that belong together, and why.

**For every idea:** a name; two plain sentences; a storyboard of four to six frames; timings in milliseconds with the easing; what stays still; and the honest risk.

**Rules**
- Bodies are rigid and flat: never squashed, stretched, shaded or given arms. They may turn, tip, hop, sink, rise or change colour.
- The eyes do the acting. One person moves at a time. Long stillness in between.
- Slow. "Feel the weight of the planet revolving." Nothing on the sky takes less than about a second and a half.
- People's colours: Dillian `#FFB900`, Leilani `#EE5A22`, Sam `#AAEA49`, Uncle Lol `#2A85FF`; unchosen `#5D6B85`; eyes `#0F173E`.
- 1920 x 1080, seen from three metres. Words at least 26 px.
- It must be drawable from circles, paths, gradients and one small stretched picture. No video, no image files, no full-screen effects.
- When nobody is pressing anything the screen is still, apart from once a minute and a rare slow flash of light.

**Starting points, to use, bend or ignore**
- Everyone looks up, one after another, and their eyes follow the sun as you slide it.
- They sink a little below the horizon's light, like people sitting down to watch a sunset.
- Each keeps their own colour but drinks in a little of the hour: the same paint, seen at dusk.
- At night they doze, one by one; slide to sunrise and they wake in order.
- They turn their backs: the eyes go, and four shapes watch the sky with you.
- Rain as the line itself: the horizon trembles now and then, like water.
- Rain as behaviour: one person tucks in under another's slope.


########## FILE: ./SKETCHPAD_BRIEF_2026-12-06.md (2026-12-12)

# Sketchpad brief: a tiny couch launcher with four shapes that have eyes

*Paste everything below the line into the sketchpad. It holds no names, addresses or device details.*

---

You are my sketching partner. I'm a motion and sound designer. I'm making a very small, very quiet home screen for a telly, used from the sofa with a remote. I want you to whirl up playful sketches I can watch and react to. This is play, not production: your code will never ship. If I like a sketch, it gets remade by hand elsewhere.

## What to make

Single-file HTML sketches: one `<canvas>` at 1920 x 1080 scaled to fit the window, plain JavaScript, no libraries, no image files, no fonts to download. Arrow keys are the remote's direction pad, Enter is OK, Escape is Back. Sound, if any, comes from the Web Audio API (oscillators only, no samples).

One idea per sketch. Give each a short name and one sentence saying what a person did to start it and how it ends.

## The cast

Four characters. Each is one flat, rigid shape with two round eyes and a soft oval shadow beneath it. Nothing else: no mouths, arms, outlines or gradients.

| Shape | Colour when lit | Pale when not lit |
|---|---|---|
| Triangle | `#FFB900` | `#FFE999` |
| Circle | `#EE5A22` | `#FCE3D6` |
| Square | `#AAEA49` | `#DCF7B1` |
| Quarter-circle | `#2A85FF` | `#D2E3FD` |

Eyes are navy `#0F173E`. Each shape is about 150 px across. The quarter-circle is the grown-up; the others are children.

## The screens

- **Night colours only.** Background `#0A0D12`, panels `#121722` and `#1C2433`, text `#EEF1F6`, quieter text `#AEB8C9`, accent orange `#F27332`, moon and star yellow `#FFD166`.
- **Login screen.** A big clock, the date under it, the four shapes in a row with a name under each, a thin sky strip with sun or moon, a line of weather at the bottom right that states its own age ("8°, 11 min ago").
- **A shelf.** Three large tiles in a row with a highlight ring on one. The four shapes sit small along the bottom right like an audience; only the one under the lit tile looks up.
- Text is never smaller than 26 px. It's read from three metres away.

## The rules of motion (this is the brand; please keep to them)

1. **Shapes never squash, stretch, wobble or rotate.** They are rigid. They may move as a whole (a hop, a nudge sideways).
2. **Eyes and shadow do the acting.** Eyes look, widen, narrow, blink, shut. The shadow shrinks as a shape rises and grows as it lands.
3. **One mover at a time.** Everyone else is still.
4. **Nothing moves unless a person did something.** A key press starts it. The only exception is the clock changing once a minute.
5. **It always ends in complete stillness.** No loops, no idle bobbing, no breathing, no particles drifting forever. After the moment, stop drawing altogether.
6. **Short.** Most moments last 100 to 600 ms. A blink is about 200 ms. A hop hangs at the top for a beat before it falls.
7. **Long stillness is part of the charm.** Restraint is the joke.

## The sounds that exist now

Each is one sine wave that slides in pitch and fades like something struck. Soft and low.

| Moment | Start Hz | End Hz | Length ms |
|---|---|---|---|
| Focus moves | 660 | 660 | 40 |
| Hits a wall | 180 | 140 | 70 |
| Hop lands | 220 | 110 | 120 |
| Wrong code | 300 | 200 | 180 |
| Everyone shuts their eyes | 200 | 60 | 600 |

The focus sound is a different note for each character, left to right: 660, 742, 825, 990 Hz. After sunset everything plays a third as loud.

## Moments already made (riff on these, don't repeat them)

- The lit shape blinks when focus lands on it.
- OK makes the chosen shape hop, hang, and land.
- Pushing into a wall makes it nudge and look at the wall.
- A wrong code makes it shake its eyes "no"; too many and every eye shuts: the couch is closed.
- Coming back to the screen, every eye follows the rain up or the clouds along, once.
- On a clear full-moon night, every eye glances up at the moon, once.

## What I'd love sketches of

1. New tiny moments between two characters: one does something, one other reacts with eyes only.
2. What each shape's personality is, shown only by how its eyes move and how it hops.
3. The grown-up shape peeking with one eye while everyone else has theirs shut.
4. Weather acting on the cast: frost, wind, a very hot day, fog.
5. Sound play: a little tune that only happens if you walk the focus left to right and back.
6. A "go outside" nudge for a child that is kind and never nags.
7. Anything that makes a five-year-old laugh and a grown-up smile, in under a second.

## Please don't

- Break the motion rules to make something livelier. If an idea needs squash, loops or constant movement, tell me about it in words instead of building it.
- Add logos, brand names, mascots from elsewhere, or faces beyond two eyes.
- Add menus, settings or more screens. Small is the point.

Start with three sketches of your own choosing from the list, each in its own file, then ask me which one to push further.


########## FILE: ./SKETCHPAD_BRIEF_v2_2026-12-06.md (2026-12-12)

# Sketchpad brief v2: a tiny couch launcher with four shapes that have eyes

*Note to Laurie, 6 Dec 2026. Paste everything below the line into the sketchpad. It holds no names, places, addresses, device codes, company names or file paths.*

*What changed from version one:*
- *Sketch ideas are now in five threads: outside, sound, the body, each child's own place, honesty. Two or three prompts each.*
- *Every prompt starts from an input the stick can really sense (key rhythm, hold length, two analogue sticks, time of day, weather) and ends in stillness.*
- *New "how to show me" section: trigger, length in ms, how many things move, and a frame counter that must stop.*
- *Go-outside nudges now come from the research: the nudge is eyes only, off by default for sound, and a clear ending. It is not a lock or a message.*
- *Colours and sound numbers were re-checked against the code. They match.*

---

You are my sketching partner. I'm a motion and sound designer. I'm making a very small, very quiet home screen for a telly, used from the sofa with a remote. It runs on a small streaming stick and the whole program is about 20 KB. I want you to whirl up playful sketches I can watch and react to. This is play, not production: your code will never ship. If I like a sketch, I remake it by hand elsewhere.

## What to make

Single-file HTML sketches: one `<canvas>` at 1920 x 1080 scaled to fit the window, plain JavaScript, no libraries, no image files, no fonts to download. Arrow keys are the remote's direction pad, Enter is OK, Escape is Back. Sound, if any, comes from the Web Audio API (oscillators only, no samples).

One idea per sketch. Give each a short name and one sentence saying what a person did to start it and how it ends.

## The cast

Four characters. Each is one flat, rigid shape with two round eyes and a soft oval shadow beneath it. Nothing else: no mouths, arms, outlines or gradients.

| Shape | Colour when lit | Pale when not lit |
|---|---|---|
| Triangle | `#FFB900` | `#FFE999` |
| Circle | `#EE5A22` | `#FCE3D6` |
| Square | `#AAEA49` | `#DCF7B1` |
| Quarter-circle | `#2A85FF` | `#D2E3FD` |

Eyes are navy `#0F173E` when the shape is lit. When it is not lit they are a muted grey-blue (`#AEB8C9` on the dark screens). Each shape is about 150 px across; the eyes sit a little differently in each: low in the triangle, centred in the circle, high in the square, in the middle of the quarter-circle. The quarter-circle is the grown-up; the others are children. Left to right on the login screen the order is triangle, circle, square, quarter-circle.

## The screens

- **Night colours only.** Background `#0A0D12`, panels `#121722` and `#1C2433`, text `#EEF1F6`, quieter text `#AEB8C9`, accent orange `#F27332`, moon and star yellow `#FFD166`.
- **Login screen.** A big clock, the date under it, the four shapes in a row with a name under each (use made-up one-word labels like "one", "two"), a thin sky strip with sun or moon where they really are, a line of weather at the bottom right that states its own age ("8°, 11 min ago"), and a river line ("river: no spills for 26 h") that says what a feed says and nothing more.
- **A shelf.** Three large tiles in a row with a highlight ring on one. The four shapes sit small (about 60 px) in the bottom-right corner like an audience; only the one under the lit tile looks up.
- Text is never smaller than 26 px. It's read from three metres away.

## The rules of motion (this is the brand; please keep to them)

1. **Shapes never squash, stretch, wobble or rotate.** They are rigid. They may move as a whole (a hop, a nudge sideways, a crouch by moving down).
2. **Eyes and shadow do the acting.** Eyes look, widen, narrow, blink, shut. The shadow shrinks as a shape rises and grows as it lands.
3. **One mover at a time.** Everyone else is still, or only turns their eyes to watch.
4. **Nothing moves unless a person did something.** A key press starts it. The only exception is the clock changing once a minute.
5. **It always ends in complete stillness.** No loops, no idle bobbing, no breathing, no particles drifting forever. After the moment, stop drawing altogether.
6. **Short.** Most moments last 100 to 600 ms. A blink is 208 ms. An eye turn is 417 ms. A hop hangs at the top for a beat before it falls.
7. **Long stillness is part of the charm.** Restraint is the joke.

Measured timings I use: blink 208 ms; eye look 417 ms on `cubic-bezier(0.7, 0, 0.3, 1)`; a quick dart on `cubic-bezier(0.7, 0, 0.3, 0.3)`; a squint 375 to 667 ms; the highlight ring glides 167 ms; a crouch moves down a tenth to a quarter of the body's height. A look turns the eyes about 10 px; less is hard to see from the sofa.

## The sounds that exist now

Each is one sine wave that slides in pitch and fades like something struck, in at 2 ms, out on a curve. Soft and low.

| Moment | Start Hz | End Hz | Length ms |
|---|---|---|---|
| Focus moves | 660 | 660 | 40 |
| Hits a wall | 180 | 140 | 70 |
| Hop lands | 220 | 110 | 120 |
| Wrong code | 300 | 200 | 180 |
| Everyone shuts their eyes | 200 | 60 | 600 |

The focus sound is a different note for each character, left to right: 660, 742, 825, 990 Hz (a root, a second, a third, a fifth). After sunset everything plays a third as loud.

## Moments already made (riff on these, don't repeat them)

- The lit shape blinks when focus lands on it.
- OK makes the chosen shape hop, hang, and land.
- Pushing into a wall makes it nudge and look at the wall.
- A wrong code: one blink; then a long squint while the others turn their eyes to it; then eyes shut. Too many tries and every eye shuts: the couch is closed.
- Coming back to the screen, every eye follows the rain up or the clouds along, once.
- On a clear full-moon night, every eye glances up at the moon, once.
- The focused shape's eyes lean towards a game controller's left stick.
- On a shelf, the highlight ring slides to the next tile and the small audience member above it looks up.

## What I'd love sketches of

Five threads. Pick any. Each prompt is a moment: an input starts it, it ends still.

### 1. What's outside

- **Sun hello.** A person comes back to the screen in daylight. The nearest shape's eyes slide up to the sun in the sky strip, hold about 500 ms, slide back. If the weather is poor or its reading is old, nothing happens at all.
- **Dusk lids.** A person comes back after sunset. All four sets of eyelids sink to half and stay there. No sound. It is a mood, not a message.
- **Stale weather.** The weather line is 3 hours old. Show an honest, tiny way the cast react to old data: one shape glances at the line, then away. Never a fake "live".
- **River quiet.** The river line says "no spills". One shape looks at it, then at the viewer. If it says "spilling", no shape looks. Nobody is invited to the water.

### 2. Sound

- **Walk the notes.** Move focus left to right and back: the four notes make a rising then falling phrase. Reaching the far end and pressing into the wall gives the wall sound a beat late, as if the phrase wanted one more.
- **A number tune.** A tune made only from the time: hour, minute and the weather's temperature turned into pitches from the four notes above. Starts on one key press, 600 ms at most, then silence.
- **Hold to hum.** Hold OK. The longer you hold, the lower and softer one sine drops, with the held shape's eyes widening. On release: the hop, and the landing sound.

### 3. The body

The stick's remote gives only key presses: which key, how long it was held, and the rhythm of the presses. A game controller adds two analogue sticks. There is no tilt, no shake and no camera.

- **Rhythm echo.** The person taps OK in a pattern (three quick, one slow). Each tap makes the lit shape blink once on its own beat. After the last tap and a pause, the shape blinks the same rhythm back, once, then is still.
- **Two sticks, two minds.** Left stick leans one shape's eyes; right stick leans another's. Push both the same way and they glance at each other. Let go: eyes return and stop. Draw only while a stick moves.
- **Fast presses.** Ten quick presses on one direction make the shape go cross-eyed-tired: eyes half shut, held. One quiet second later it opens them once. No squash.

### 4. Each child's own place

Each child has a shelf of their own, with a few hand-picked tiles. No automatic suggestions.

- **My shelf, my shape.** On a child's shelf, only that child's shape is lit and looking; the other three are pale and still. Show the moment the child arrives: their shape hops once, the other three look at it, then all still.
- **Choosing a tile.** The child can choose which tiles sit on their shelf. Show a finite, small choice: three tiles, pick one with OK, their shape's eyes widen, the tile takes its place, still.
- **Go outside.** After a long session, the child presses Home. Try three quiet versions, eyes only, one mover, under a second. (a) Stillness: nothing moves for a full second, then one blink. (b) The door glance: one shape looks at a small door drawn at the shelf's edge, then back at the child's last tile, once per day. (c) Sun hello from thread 1, if it is daytime. No text, no nagging, no lock, no counter. The nudge ends; it does not repeat.

### 5. Honesty

- **Coldest chips.** The device shows its own temperature. A key press makes one shape read it: eyes go to a small number (at least 26 px), then to the viewer. Colder is calmer: below a made-up "cold" value the eyes are wide; above a "hot" value they squint. Then still.
- **What I do.** One key press shows what the launcher just did, in one word per action ("looked up weather", "nothing else"), with its age. The shapes watch the words appear, then all go still.
- **A remade thing.** A shape that is hand-drawn from a handful of numbers rather than an image: show the numbers on screen (rows of dots or a few coordinates) for one beat, then the shape assembled from them. Nothing here moves after that.

## How to show me

For each sketch, put this on screen in plain text, 26 px or bigger:

- **Trigger:** which key, held how long, or which time or weather setting starts it. Give me buttons or keys to fake time of day and weather.
- **Length:** the moment's length in milliseconds, worked out from the clock, not guessed.
- **Movers:** how many things move at once. It should be one, plus eyes turning.
- **Frames drawn:** a counter that goes up by one each time you draw the canvas. It must **stop climbing** the instant the moment ends. Use a draw-on-demand loop, not a running animation loop. If the counter keeps climbing at rest, the sketch has failed.

Also show a small "reset counter" key so I can count one moment at a time.

## Please don't

- Break the motion rules to make something livelier. If an idea needs squash, loops or constant movement, tell me about it in words instead of building it.
- Add logos, brand names, mascots from elsewhere, or faces beyond two eyes.
- Add menus, settings or more screens. Small is the point.
- Nag. A nudge that repeats, counts, scolds or locks is a different product.
- Invent a sensor. If an idea needs tilt, shake, a camera or a voice, say so in words.

Start with three sketches of your own choosing, one from each of three different threads, each in its own file. Then ask me which one to push further.


########## FILE: ./copy-drafts-shard-2026-12-13.md (2026-12-13)

Okay, here are six options for each scenario, adhering to your guidelines:

**(1) Child Shelf - Empty/No Apps Yet**

*   Quiet time, little ones.
*   Space for adventures soon.
*   Your stories are waiting.
*   Let’s build something lovely.
*   A place to explore.
*   Imagination takes root here.

**(2) Microphone Activation - Speaking Prompt**

*   Please speak clearly now.
*   Tell me what you’d like.
*   Your voice guides the way.
*   Speak to begin, please.
*   What would you like to do?
*   Just say what you need.

**(3) Speech Not Understood**

*   I didn't quite hear.
*   Please try saying that again.
*   Could you repeat that?
*   My apologies, please speak.
*   Let’s try that once more.
*   Something wasn't quite clear.

**(4) Hint for Continuing Viewing (Holding OK)**

*   Continue where you paused.
*   Your place is waiting.
*   Just a press to resume.
*   Ready to watch again?
*   Pick up where you stopped.
*   Right there, waiting for you.



I hope these fit the desired tone and style!

########## FILE: ./couch-liber8-kit-2026-12-13/README.md (2026-12-13)

Use this file first. Everything here is for a 10-foot UI on a Fire TV Stick 4K (D-pad only, 1080p render, weak GPU). Design for that chip, never a flagship.

**The spine is honesty.** The launcher shows what the device is doing. "See your data" is not a screen you visit; it is the wallpaper the whole system lives on. If a pixel could lie about state, delete it.

## The committed direction: the Night Post

A quiet field (`field`): a light sky by day, a dark one with stars at night. The stick's own network calls drift across it as small named particles: an envelope, a parcel, a postcard, each labelled with its real hostname in `data-name`. Calls your DNS block catches dissolve into dust with one soft pentatonic tone. Calls that got out keep drifting. That is the whole image.

Why this one:
- **It is the honesty rule made visible.** Nothing on HOME can say "all good" while the field shows otherwise.
- **Concrete creatures, not abstract tech.** Post is something a four-year-old already understands, so the same image becomes the KIDS "post sorters" toy (surface 3) with no new idea.
- **It is cheap.** At most 64 particles, one atlas, one draw call, 30 fps. It fits the chip. Fancy things (blur, bloom shaders, 4K) are not in the plan.
- **It makes the sound palette mean something.** The tone is the caught call. Hostname hash picks the note, so a host always sounds the same.

Digital rain exists once: the reveal wipe when the first real call is caught after install, built from the letters of blocked hostnames (not katakana). Never as decoration.

## Keep / evolve / kill

| Decision | What | Rule |
|---|---|---|
| KEEP | Pulsing voice orb | Six states: idle, listening, thinking, speaking, failed, offline. See VoiceOrb. |
| KEEP | Pentatonic note per button | It is the entire sound palette. See Sound. |
| EVOLVE | Iridescence | It shimmers when things move, and only then, on HOME. At rest it lives on the game-mode stickers (`iri-*`). See Motion. |
| KILL | Fake "live" badges, glossy chrome | Print the data's age on its face. Grey it past 30 minutes. |
| NEW | The shape cast | Your four creatures are the brand and the motion language. Rebuilt in Rive, light. In KIDS and Game Mode: Kids they are the guides. |
| NEW | Day and Night | HOME is light by day and dark at night, switching at local sunset. The sun is the circle creature on its real arc, with the day's calendar symbols; at night the moon and stars. See Sky. |
| NEW | The land answers the focused app | Four flat shapes on the horizon rearrange for whichever app has focus and take its two tones. See Sky. |
| NEW | Two game modes | Game Mode: Kids and Game Mode: Grown-ups. The only place pixel type lives. See Game modes. |
| KEEP | Pegasus-blunt empty states | Say the plain thing. "No games found :(" |

## Content fundamentals

- Say what is true, in short sentences. No marketing, no cheer, no "oops".
- Sentence case everywhere. The name is lowercase: `couch-liber8`, `liber8`.
- Numbers carry units in words: "12 s ago", "42 min old", never a bare "42".
- Failure copy: what failed, what still works, one action. "No internet. Game Mode and Kids still work."
- "Your own dumps only." The game modes never link to, name or suggest where to get games.
- A smiley is allowed on empty states and nowhere else: `:(`. No emoji.

## Visual foundations

**Themes.** Five, and the ids are stable. `day` (Day) is first and primary: HOME by daylight, a light field that is never pure white. **Light mode is the face:** every preview, screenshot and deck opens in Day. `home` (Night) is the same HOME after sunset: the honest dark screen, with stars; it is a switch, never the default view. `kids` (Kids) is calm: navy field, butter, coral and sky tiles. `arcade` (Game Mode: Kids) is an indigo field with butter sticker tiles and big pixels. `retro` (Game Mode: Grown-ups) is the console shelf: light sticker tiles on deep violet. Wrap a surface in `data-theme="retro"` to switch. Day and Night are one surface: it swaps at local sunrise and sunset, worked out on the stick from a town set by hand (default Bristol). No GPS, no network lookup.

**Colour.** Field is never pure black or white. Success is blue and failure is rose-red, never green and red, and no status is colour alone: each has a word or a shape. Particle classes have a shape too (envelope = passed, parcel that turns to dust = caught, postcard = unknown).

**Type.** `ui` = Atkinson Hyperlegible Next (400, 700), designed by the Braille Institute for legibility at distance and with low vision. It sets every title, label and sentence. `mono` = Atkinson Hyperlegible Mono (400) for hostnames and ages, because `l`, `1` and `I` must be told apart. Sizes are 1080p px (2px = 1sp). Floors: `body` 36px (18sp) for any sentence, `caption` 28px (14sp) for anything a person must read.

**Pixel type lives in the two game modes and nowhere else.** `retro` = Pixelify Sans and `tag` = Micro 5 appear only under `arcade` and `retro`, and even there only for the mode wordmark and big numerals. Game titles, system tags, labels, hints and sentences stay Atkinson. Pixel type is drawn at multiples of 11px, never under 66px, and every pixel title is looked at in a render before it ships. See Game mode type.

**Headline direction: Transport** (Kinneir and Calvert, the UK road-sign face). The slot is reserved and the file is not shipped: Atkinson Hyperlegible Next Bold stands in until you drop the file in. Do not add a Transport name to a font stack before then.

**Spacing and safe area.** 8px base. Keep everything that matters inside `safe-x` 96px and `safe-y` 54px (5% overscan). HOME: five 320x180 tiles with 32px gaps = 1728px, exactly the safe width.

**Corners.** `radius-md` 16px on HOME, `radius-lg` 24px on Game Mode: Grown-ups, `radius-kid` 40px on KIDS and Game Mode: Kids.

**Focus.** A solid `focus` ring outside a gap of `field` (`focus-ring`), tile scales to 1.08. By Day the ring is the cast's eye navy; at Night it is yellow. The ring is one sprite that slides. The game modes add a bloom sprite. Never rely on scale alone.

**Borders and shadows.** Borders use `line` (3:1+). No drop shadows on HOME. No gradients at rest except the game-mode sticker.

**Iridescence.** On the stick it is motion, not a surface (the prototype is allowed to be far shinier: see Shine, which also says what gets trimmed). When focus arrives a 6px iridescent sweep runs once around the tile edge; a caught call's dust takes the four `iri-*` colours; the rain wipe picks them up. It never sits behind text, never loops, and stops under Calm. At rest HOME is quiet, so a shimmer always means something just happened. In Game Mode: Kids the sweep is generous (it crosses the whole sticker once); in Game Mode: Grown-ups it stays on the edge.

**Imagery.** None on HOME except the sky (sun, moon, stars, calendar symbols), the land (four flat shapes on the horizon) and the cast in its fixed moments (front door, voice orb, empty states). The game modes use the pixel icon pack. KIDS and Game Mode: Kids use the cast as guides. See The cast.

**The cast.** Four flat shapes with two pill eyes: circle (`cast-circle`), square (`cast-square`), triangle (`cast-tri`) and quarter-circle leaf (`cast-leaf`), each on a soft ground ellipse, with unfilled ghost shapes drifting behind. It is your own identity, rebuilt from your Lottie mastheads, and it is the brand. By Day the bodies are a step deeper so they hold 3:1 on the light field; at Night, in Kids and in the game modes they are the bright originals. The eyes are navy in every theme. The eyes tell the truth: closed means asleep (Shard asleep, offline), crossed means failed. A cast colour is never a status colour. See The cast and Motion language.

## Iconography

The retro icon pack is 23 PNGs, 32x32, RGBA, 1px black outline, light bodies. That is 21 systems; two have a second version (GBC_1/GBC_2, SAT_1/SAT_2). Draw them only at whole multiples (4x = 128, 6x = 192, 8x = 256), with nearest-neighbour filtering, centred on the sticker. Never smooth, never rotate the icon (tilt the sticker instead). The black outline is why the sticker base is light: dark pads (PS2, VITA, PSP, SAT_1) vanish on a dark tile. Details: Assets to make.

## Contrast (WCAG 2, computed from the hex values)

Floors I held in all five themes: 7:1 for text, 4.5:1 for status text, 3:1 for borders, rings, particles, orbs, cast bodies on the field and eyes on a body.

| pair | Day | Night | Kids | Game Mode: Kids | Game Mode: Grown-ups |
|---|---|---|---|---|---|
| `ink` on `field` | 15.2 | 17.2 | 13.5 | 15.5 | 16.7 |
| `ink-muted` on `field` | 6.6 | 9.7 | 9.9 | 10.2 | 9.5 |
| `ink-stale` on `field` | 5.2 | 6.6 | 7.3 | 7.5 | 7.4 |
| `tile-ink` on `tile` | 17.2 | 15.8 | 12.3 | 15.8 | 14.4 |
| `tile-ink` on `tile-focus` | 18.0 | 13.7 | 14.2 | 17.6 | 16.5 |
| `line` on `field` | 3.7 | 3.6 | 4.5 | 5.0 | 5.1 |
| `focus` on `field` | 13.2 | 13.5 | 15.4 | 16.4 | 14.7 |
| `caught` on `field` | 4.5 | 10.2 | 10.4 | 11.0 | 9.8 |
| `passed` on `field` | 4.6 | 11.3 | 10.8 | 11.4 | 10.8 |
| `unknown` on `field` | 5.0 | 10.6 | 10.2 | 10.9 | 10.1 |
| `ok` on `field` | 5.4 | 10.2 | 10.4 | 11.0 | 9.8 |
| `warn` on `field` | 5.3 | 15.0 | 11.8 | 12.6 | 14.3 |
| `fail` on `field` | 5.0 | 6.6 | 5.7 | 6.7 | 6.3 |
| `orb-idle` on `field` | 4.6 | 9.4 | 7.4 | 7.9 | 9.0 |
| `orb-listen` on `field` | 3.8 | 15.9 | 12.6 | 13.4 | 15.1 |
| `orb-think` on `field` | 4.3 | 10.6 | 8.4 | 8.9 | 10.1 |
| `orb-speak` on `field` | 3.9 | 10.2 | 8.1 | 8.6 | 9.8 |
| `orb-fail` on `field` | 5.0 | 6.6 | 5.7 | 6.7 | 6.3 |
| `orb-off` on `field` | 3.7 | 5.7 | 4.5 | 5.0 | 5.1 |
| `cast-circle` on `field` | 3.1 | 6.7 | 5.3 | 5.7 | 6.4 |
| `cast-square` on `field` | 3.1 | 13.9 | 11.0 | 11.7 | 13.2 |
| `cast-tri` on `field` | 3.0 | 12.4 | 9.9 | 10.5 | 11.9 |
| `cast-leaf` on `field` | 3.1 | 6.7 | 5.3 | 5.7 | 6.4 |
| `cast-eye` on `cast-circle` | 4.3 | 5.4 | 5.4 | 5.4 | 5.4 |
| `cast-eye` on `cast-square` | 4.3 | 11.1 | 11.1 | 11.1 | 11.1 |
| `cast-eye` on `cast-tri` | 4.4 | 9.9 | 9.9 | 9.9 | 9.9 |
| `cast-eye` on `cast-leaf` | 4.3 | 5.4 | 5.4 | 5.4 | 5.4 |

`ink` is for text on `field` only. On any tile use `tile-ink`. Check on the actual telly: panels, overscan and picture modes change what 7:1 looks like.

## Rive

This will be rebuilt in Rive. Every component here is written as a state machine with named inputs so it ports directly. See Rive map.


########## FILE: ./couch-liber8-kit-2026-12-13/accessibility.md (2026-12-13)

# Accessibility

Written for a telly across the room and a remote in one hand. Lines marked **unverified** describe Fire OS behaviour I have not tested on your stick.

## Size

Sizes are 1080p px. The UI is laid out at 960x540dp, so 2px = 1sp.

| Use | Style | px | sp |
|---|---|---|---|
| Any sentence | `body` | 36 | 18. The floor for sentences. |
| Overlay captions | `body-lg` | 40 | 20 |
| Labels, hints | `label` | 28 | 14 |
| The smallest thing anyone must read | `caption`, `data-name`, `data-age` | 28 | 14. The absolute floor. |

- `caption` and `data-name` were 26px. They were raised to 28px on 2 Dec so nothing sits under 14sp. `body` went from 32 to 36 and `body-lg` from 36 to 40.
- Set text in sp in the app, not px, so the system font scale can enlarge it. How far Fire OS scales, and whether it reflows your layouts, is **unverified**.
- These floors are working numbers from the 2px = 1sp sum, not a quoted standard (flag 21).

## Contrast

- Text 7:1 on its ground, status text 4.5:1, rings, borders, particles, orbs and cast bodies 3:1, in all five themes. The table is in the README.
- No status is colour alone: each has a word or a shape. Success is blue, failure rose-red.
- No text is ever drawn on the land or the sky, so their colours never sit behind words.
- Pixel type is kept off anything that is read (Game mode type).

## VoiceView (the Fire TV screen reader)

- Every focusable gets a `contentDescription` that says what it is and its state: "Network. 412 calls, 387 caught. Counted 12 seconds ago."
- Ages are spoken in whole words: "42 minutes old", never "42 m".
- The cast is decoration unless it carries state. Then the state is in the description: "Voice server, asleep."
- Calendar symbols on the sky speak their time, and their title only after OK.
- Game Mode: Kids time blocks are one element: "20 minutes left."
- The Night Post canvas is one element with a summary ("12 calls drifting, 3 caught in the last minute"), not 64 elements.
- Focus order follows the D-pad order exactly. Nothing is reachable by VoiceView that the D-pad cannot reach, and the other way round.
- How VoiceView announces a custom Canvas or Rive view is **unverified**: test the orb first.

## Screen Magnifier

- Nothing that matters sits outside the safe area (`safe-x`, `safe-y`).
- The focus ring is 12px of ring and gap (16px on KIDS and Game Mode: Kids), so it survives magnification and stays visible at the edge of a magnified view.
- Whether the magnifier follows liber8's sliding ring sprite or needs real view focus is **unverified**. Move real focus as well as the sprite.

## Text Banner

- Text Banner shows the focused item's text in a fixed box for people with a narrow field of vision. It reads from the focused view's text and description, so the `contentDescription` above serves it too. **Unverified** on your stick.

## Motion and sound

- Calm (reduced motion) is one switch: the field freezes, stars stop, the land cuts to place, no wiggle, bob or hop, pops at half size. Previews honour `prefers-reduced-motion`.
- Nothing flashes faster than 3 times a second. The land waits for focus to rest before it moves.
- Every sound has a visible twin. A master mute and quiet hours are in Settings.

## Input

- Everything works from the D-pad alone: no pointer, no stick, no long text, no voice needed.
- No timed presses on grown-up surfaces. The one long-press (leaving KIDS) is hidden on purpose and has no time pressure.
- The controller chip and hints name the device in use, in words.


########## FILE: ./couch-liber8-kit-2026-12-13/api/assets/RetroIcons.md (2026-12-13)

<!-- @generated by the Design System type on every save and build — do not edit -->
# Assets · RetroIcons

23 files under `assets/RetroIcons/`, held in the artifact’s asset store: fetch one with the Artifact tool’s `read`, the id below as `path` (they are not files beside the page — a read by file path fails), then upload it to your own artifact as an asset (`publish`, `asset:true`; or `upload_asset`, where your tool lists that); an SVG may also be inlined. Copy assets, never approximate them.

## Use

```html
<img src="<the url the asset upload returned for DC.png>" alt="…">
```

## Usage notes

The retro console icon pack for the RETRO launcher: 23 pixel-art PNGs, 32x32, RGBA, 1px black outline.

- Use one icon per system, on an iridescent sticker tile (`RetroLauncher`). Draw only at whole multiples: 4x = 128px, 6x = 192px (the shelf size), 8x = 256px. Nearest-neighbour only. Never smooth, rotate or tint.
- The black outline is part of each icon. These are full-colour pixel art, not single-ink marks, so do not recolour them.
- Names: DC (Dreamcast), GB, GBA, GBC_1 and GBC_2 (two Game Boy Color colourways), GC (GameCube), LYNX, MAME (arcade), MD_GEN (Mega Drive/Genesis), N64, NDS, NES, NGPC, PCE (PC Engine), PS1, PS2, PSP, SAT_1 and SAT_2 (two Saturn pads), SMS, SNES, VITA, WS (WonderSwan).
- Defaults where there are two: GBC_1 (purple) and SAT_2 (blue shoulder buttons; SAT_1 reads too like MD_GEN and PS2 in silhouette).
- Dark pads (PS2, PSP, VITA, SAT_1) vanish on a dark tile. That is why the sticker base is light.

## Files

| file | fetch |
| --- | --- |
| `assets/RetroIcons/DC.png` | `read 8bfd712262ca9981aca7bce18e7e9039` |
| `assets/RetroIcons/GB.png` | `read 3707299c37acd01d5ff1613576b7d4c2` |
| `assets/RetroIcons/GBA.png` | `read fd2d236e053fe6f2f1a24cb0030a0f76` |
| `assets/RetroIcons/GBC_1.png` | `read 95b5d360875ee868295a49edeeeec9db` |
| `assets/RetroIcons/GBC_2.png` | `read 3cb795420542a0473af70439b824e2e2` |
| `assets/RetroIcons/GC.png` | `read 9b439f5ced4f0649589b6c0b1b2c8c38` |
| `assets/RetroIcons/LYNX.png` | `read 0c36860caeb1cac88eb7b819db09ee79` |
| `assets/RetroIcons/MAME.png` | `read 6c3d2486c6065fb30f2eee22648d0d3f` |
| `assets/RetroIcons/MD_GEN.png` | `read 7cef8b11f1f20e3911a8654156c34a40` |
| `assets/RetroIcons/N64.png` | `read aa2932c7644cdaf6cd2c8f8ef84f1013` |
| `assets/RetroIcons/NDS.png` | `read 604f72bc41c98af129743d684d6fe23a` |
| `assets/RetroIcons/NES.png` | `read 0855c34db9fd27aca72c5e1b931be3c5` |
| `assets/RetroIcons/NGPC.png` | `read 47e926a044fceeff23723b6b54cb6274` |
| `assets/RetroIcons/PCE.png` | `read 9fa245d00270da13a2318c3d54489564` |
| `assets/RetroIcons/PS1.png` | `read 8190e8089ece0410dd0205bca70a0e63` |
| `assets/RetroIcons/PS2.png` | `read 53f2972bef565b4f37e105774261a4cf` |
| `assets/RetroIcons/PSP.png` | `read 8365587c5fb465247b540667f6ee45eb` |
| `assets/RetroIcons/SAT_1.png` | `read 48ced331538a3a00061c850401f1aa27` |
| `assets/RetroIcons/SAT_2.png` | `read f072f6c3883950c3cb397352ff420a7e` |
| `assets/RetroIcons/SMS.png` | `read 044709b2e89d0d3bd1825cf8e6bb2ae7` |
| `assets/RetroIcons/SNES.png` | `read 4ebcd0f163aed7af8c9fa1943c10e0cf` |
| `assets/RetroIcons/VITA.png` | `read 8256839a07e72a3406b3c8db5d9ea0ec` |
| `assets/RetroIcons/WS.png` | `read 72d42a8660facbc6c5a83fa60082d3b3` |


########## FILE: ./couch-liber8-kit-2026-12-13/api/components/AppAmbient.md (2026-12-13)

<!-- @generated by the Design System type on every save and build — do not edit -->
# AppAmbient

AppAmbient makes HOME's background answer the focused app: the land, four flat shapes on the horizon, rearranges to that app's recipe and takes its two tones.

`CouchLiber8.AppAmbient` · The field

## Use

```jsx
<CouchLiber8.AppAmbient />
```

```html
<x-import component-from-global-scope="CouchLiber8.AppAmbient"></x-import>
```

## Props

_This system ships no `components/index.d.ts`; see the long README._

## More

Long-form usage: `components/AppAmbient/README.md`.


########## FILE: ./couch-liber8-kit-2026-12-13/api/components/Cast.md (2026-12-13)

<!-- @generated by the Design System type on every save and build — do not edit -->
# Cast

The cast is liber8's identity: circle, square, triangle and leaf, each with two pill eyes on a ground ellipse.

`CouchLiber8.Cast` · Brand

## Use

```jsx
<CouchLiber8.Cast />
```

```html
<x-import component-from-global-scope="CouchLiber8.Cast"></x-import>
```

## Props

_This system ships no `components/index.d.ts`; see the long README._

## More

Long-form usage: `components/Cast/README.md`.


########## FILE: ./couch-liber8-kit-2026-12-13/api/components/FailureStates.md (2026-12-13)

<!-- @generated by the Design System type on every save and build — do not edit -->
# FailureStates

Failure states say what failed, what still works, and offer one action.

`CouchLiber8.FailureStates` · Honesty

## Use

```jsx
<CouchLiber8.FailureStates />
```

```html
<x-import component-from-global-scope="CouchLiber8.FailureStates"></x-import>
```

## Props

_This system ships no `components/index.d.ts`; see the long README._

## More

Long-form usage: `components/FailureStates/README.md`.


########## FILE: ./couch-liber8-kit-2026-12-13/api/components/FocusBloom.md (2026-12-13)

<!-- @generated by the Design System type on every save and build — do not edit -->
# FocusBloom

FocusBloom is the focus behaviour: a ring that slides and a tile that grows.

`CouchLiber8.FocusBloom` · Motion and sound

## Use

```jsx
<CouchLiber8.FocusBloom />
```

```html
<x-import component-from-global-scope="CouchLiber8.FocusBloom"></x-import>
```

## Props

_This system ships no `components/index.d.ts`; see the long README._

## More

Long-form usage: `components/FocusBloom/README.md`.


########## FILE: ./couch-liber8-kit-2026-12-13/api/components/GameModeKids.md (2026-12-13)

<!-- @generated by the Design System type on every save and build — do not edit -->
# GameModeKids

Game Mode: Kids is the children's game shelf: pick a buddy, three cartridges, and play time that is drawn and said.

`CouchLiber8.GameModeKids` · The surfaces

## Use

```jsx
<CouchLiber8.GameModeKids />
```

```html
<x-import component-from-global-scope="CouchLiber8.GameModeKids"></x-import>
```

## Props

_This system ships no `components/index.d.ts`; see the long README._

## More

Long-form usage: `components/GameModeKids/README.md`.


########## FILE: ./couch-liber8-kit-2026-12-13/api/components/HomeSurface.md (2026-12-13)

<!-- @generated by the Design System type on every save and build — do not edit -->
# HomeSurface

HOME is one surface in two themes, Day and Night: the Night Post as wallpaper with five honest tiles and the orb docked top right.

`CouchLiber8.HomeSurface` · The surfaces

## Use

```jsx
<CouchLiber8.HomeSurface />
```

```html
<x-import component-from-global-scope="CouchLiber8.HomeSurface"></x-import>
```

## Props

_This system ships no `components/index.d.ts`; see the long README._

## More

Long-form usage: `components/HomeSurface/README.md`.


########## FILE: ./couch-liber8-kit-2026-12-13/api/components/IconSwitcher.md (2026-12-13)

<!-- @generated by the Design System type on every save and build — do not edit -->
# IconSwitcher

ICON SWITCHER re-skins liber8's own tiles from icon packs you draw, as a toy rather than a setting.

`CouchLiber8.IconSwitcher` · The surfaces

## Use

```jsx
<CouchLiber8.IconSwitcher />
```

```html
<x-import component-from-global-scope="CouchLiber8.IconSwitcher"></x-import>
```

## Props

_This system ships no `components/index.d.ts`; see the long README._

## More

Long-form usage: `components/IconSwitcher/README.md`.


########## FILE: ./couch-liber8-kit-2026-12-13/api/components/InputDevices.md (2026-12-13)

<!-- @generated by the Design System type on every save and build — do not edit -->
# InputDevices

Three controllers, one focus model: everything becomes up, down, left, right, select, back and menu.

`CouchLiber8.InputDevices` · Input

## Use

```jsx
<CouchLiber8.InputDevices />
```

```html
<x-import component-from-global-scope="CouchLiber8.InputDevices"></x-import>
```

## Props

_This system ships no `components/index.d.ts`; see the long README._

## More

Long-form usage: `components/InputDevices/README.md`.


########## FILE: ./couch-liber8-kit-2026-12-13/api/components/KidsMode.md (2026-12-13)

<!-- @generated by the Design System type on every save and build — do not edit -->
# KidsMode

KIDS is a walled garden of three calm targets for a four-year-old, with the cast as guides.

`CouchLiber8.KidsMode` · The surfaces

## Use

```jsx
<CouchLiber8.KidsMode />
```

```html
<x-import component-from-global-scope="CouchLiber8.KidsMode"></x-import>
```

## Props

_This system ships no `components/index.d.ts`; see the long README._

## More

Long-form usage: `components/KidsMode/README.md`.


########## FILE: ./couch-liber8-kit-2026-12-13/api/components/LiveStamp.md (2026-12-13)

<!-- @generated by the Design System type on every save and build — do not edit -->
# LiveStamp

A LiveStamp prints the age of a live value on its face and greys out past 30 minutes.

`CouchLiber8.LiveStamp` · Honesty

## Use

```jsx
<CouchLiber8.LiveStamp />
```

```html
<x-import component-from-global-scope="CouchLiber8.LiveStamp"></x-import>
```

## Props

_This system ships no `components/index.d.ts`; see the long README._

## More

Long-form usage: `components/LiveStamp/README.md`.


########## FILE: ./couch-liber8-kit-2026-12-13/api/components/NightPost.md (2026-12-13)

<!-- @generated by the Design System type on every save and build — do not edit -->
# NightPost

The Night Post is the central image: a quiet field where the stick's own network calls drift past as named particles, over stars at Night and a light sky by Da…

`CouchLiber8.NightPost` · The field

## Use

```jsx
<CouchLiber8.NightPost />
```

```html
<x-import component-from-global-scope="CouchLiber8.NightPost"></x-import>
```

## Props

_This system ships no `components/index.d.ts`; see the long README._

## More

Long-form usage: `components/NightPost/README.md`.


########## FILE: ./couch-liber8-kit-2026-12-13/api/components/RetroLauncher.md (2026-12-13)

<!-- @generated by the Design System type on every save and build — do not edit -->
# RetroLauncher

Game Mode: Grown-ups is the console shelf, grown up: carry on, the host's real state, the pad strip, and one pixel icon per system on an iridescent sticker til…

`CouchLiber8.RetroLauncher` · The surfaces

## Use

```jsx
<CouchLiber8.RetroLauncher />
```

```html
<x-import component-from-global-scope="CouchLiber8.RetroLauncher"></x-import>
```

## Props

_This system ships no `components/index.d.ts`; see the long README._

## More

Long-form usage: `components/RetroLauncher/README.md`.


########## FILE: ./couch-liber8-kit-2026-12-13/api/components/SkyPath.md (2026-12-13)

<!-- @generated by the Design System type on every save and build — do not edit -->
# SkyPath

SkyPath draws HOME's sky: the sun, which is the circle creature, on its real arc with calendar symbols riding it; the moon and stars at night.

`CouchLiber8.SkyPath` · The field

## Use

```jsx
<CouchLiber8.SkyPath />
```

```html
<x-import component-from-global-scope="CouchLiber8.SkyPath"></x-import>
```

## Props

_This system ships no `components/index.d.ts`; see the long README._

## More

Long-form usage: `components/SkyPath/README.md`.


########## FILE: ./couch-liber8-kit-2026-12-13/api/components/SoundPalette.md (2026-12-13)

<!-- @generated by the Design System type on every save and build — do not edit -->
# SoundPalette

SoundPalette plays the sound palette: D major pentatonic, one note per button.

`CouchLiber8.SoundPalette` · Motion and sound

## Use

```jsx
<CouchLiber8.SoundPalette />
```

```html
<x-import component-from-global-scope="CouchLiber8.SoundPalette"></x-import>
```

## Props

_This system ships no `components/index.d.ts`; see the long README._

## More

Long-form usage: `components/SoundPalette/README.md`.


########## FILE: ./couch-liber8-kit-2026-12-13/api/components/VoiceOrb.md (2026-12-13)

<!-- @generated by the Design System type on every save and build — do not edit -->
# VoiceOrb

The voice orb has six states, each with its own colour, motion and a caption in words.

`CouchLiber8.VoiceOrb` · Voice

## Use

```jsx
<CouchLiber8.VoiceOrb />
```

```html
<x-import component-from-global-scope="CouchLiber8.VoiceOrb"></x-import>
```

## Props

_This system ships no `components/index.d.ts`; see the long README._

## More

Long-form usage: `components/VoiceOrb/README.md`.


########## FILE: ./couch-liber8-kit-2026-12-13/api/tokens.md (2026-12-13)

<!-- @generated by the Design System type on every save and build — do not edit -->
# Tokens

Every token of the system, a section per group: Text — 3 tokens; Palette ramps and brand — 31 tokens; Type styles, families, font files; Spacing — 15 tokens; Radius — 5 tokens; Shadow — 2 tokens; Duration — 20 tokens; Easing — 7 tokens; Opacity — 4 tokens.

## Color · Text

### Use

```css
/* in a page’s CSS, in the day theme: the token’s name, with its value from the same row of the table below as the fallback, so the page draws whether or not it links tokens.css */
color: var(--ink, #0f1722);
/* a page in another theme: link or inline tokens.css, put data-theme="home" or "kids" or "arcade" or "retro" on the element that wraps the page, and take each fallback from that theme’s column; where tokens.css cannot be linked, the value alone, from that theme’s column */
color: var(--ink, #eef1f6);   /* the home theme’s value */
/* on a slide, in a chart’s options, or anywhere else var() cannot go, and in an SVG attribute such as fill, which not every browser reads var() in: the value alone, from the column of the theme it is in */
color: #0f1722;
```

### Tokens (3)

| token | day | home | kids | arcade | retro | usage |
| --- | --- | --- | --- | --- | --- | --- |
| `--ink` | #0f1722 | #eef1f6 | #f6efe4 | #fdf7ff | #f5f1ff | Primary text on field. Contrast on field: Day 15.2 · Night 17.2 · Kids 13.5 · Game Mode: Kids 15.5 · Game Mode: Grown-ups 16.7. Not for text on tiles (use tile-ink). |
| `--ink-muted` | #44536a | #aeb8c9 | #c9d0da | #cfc6f5 | #bdb4da | Secondary text on field (captions, hints). Contrast on field: Day 6.6 · Night 9.7 · Kids 9.9 · Game Mode: Kids 10.2 · Game Mode: Grown-ups 9.5. |
| `--ink-stale` | #566375 | #8c97ab | #aab3c0 | #b3a9e0 | #a79ec6 | Data older than 30 minutes, always printed with its age in words (“42 min old”), so grey is never the only signal. Contrast on field: Day 5.2 · Night 6.6 · Kids 7.3 · Game Mode: Kids 7.5 · Game Mode: Grown-ups 7.4. |

## Color · Palette ramps and brand

### Use

```css
/* in a page’s CSS, in the day theme: the token’s name, with its value from the same row of the table below as the fallback, so the page draws whether or not it links tokens.css */
color: var(--field, #e6edf3);
/* a page in another theme: link or inline tokens.css, put data-theme="home" or "kids" or "arcade" or "retro" on the element that wraps the page, and take each fallback from that theme’s column; where tokens.css cannot be linked, the value alone, from that theme’s column */
color: var(--field, #0a0d12);   /* the home theme’s value */
/* on a slide, in a chart’s options, or anywhere else var() cannot go, and in an SVG attribute such as fill, which not every browser reads var() in: the value alone, from the column of the theme it is in */
color: #e6edf3;
```

### Tokens (31)

| token | day | home | kids | arcade | retro | usage |
| --- | --- | --- | --- | --- | --- | --- |
| `--field` | #e6edf3 | #0a0d12 | #1e2530 | #1d1552 | #15111f | The ground under everything in all five themes. Day is light and never pure white; Night is dark and never pure black. HOME is one surface that swaps Day for Night at local sunset. Text on it: ink, ink-muted, ink-stale. |
| `--tile` | #f8fafc | #121722 | #f4d58d | #fff3c4 | #e9e4f7 | Resting tile surface. DAY: near-white card. NIGHT: dark raised card. GAME MODE: GROWN-UPS: the light sticker base under the iridescent gradient (so the pixel icons’ black outline reads). KIDS and GAME MODE: KIDS: butter. Text on a tile is always tile-ink, never ink. |
| `--tile-focus` | #ffffff | #1c2433 | #fbe6b0 | #ffffff | #fff6d6 | Tile surface while focused (lighter step of tile). Text on it: tile-ink. |
| `--tile-ink` | #0f1722 | #eef1f6 | #20180f | #1a1040 | #1a1429 | Text on tile and tile-focus. Contrast on tile: Day 17.2 · Night 15.8 · Kids 12.3 · Game Mode: Kids 15.8 · Game Mode: Grown-ups 14.4. Floor 7:1 by choice (10-foot viewing). |
| `--line` | #6b7a90 | #5d6b85 | #7f8ba0 | #8f84d6 | #8a80b3 | Control borders, dividers, empty-state outlines. Marks that carry meaning must hold 3:1; on field: Day 3.7 · Night 3.6 · Kids 4.5 · Game Mode: Kids 5.0 · Game Mode: Grown-ups 5.1. |
| `--focus` | #1e1e4e | #ffd166 | #ffffff | #ffffff | #ffe38f | The focus ring, solid, drawn OUTSIDE a gap of field colour (see focus-ring), so it only ever sits on field. Contrast on field: Day 13.2 · Night 13.5 · Kids 15.4 · Game Mode: Kids 16.4 · Game Mode: Grown-ups 14.7. By Day the ring is the cast’s eye navy; Kids and Game Mode: Kids are white and thicker (8+8). |
| `--caught` | #0b6bcb | #62c6ff | #9fdcff | #9fdcff | #62c6ff | Particle: a call your DNS block caught. Dissolves with a tone. Blue, never green, so it is safe beside orange. Also paired with a shape and a label. On field: Day 4.5 · Night 10.2 · Kids 10.4 · Game Mode: Kids 11.0 · Game Mode: Grown-ups 9.8. |
| `--passed` | #8a6200 | #e8c15f | #f2d58a | #f2d58a | #e8c15f | Particle: a call that went out to the internet. Sand. On field: Day 4.6 · Night 11.3 · Kids 10.8 · Game Mode: Kids 11.4 · Game Mode: Grown-ups 10.8. |
| `--unknown` | #6b4fc4 | #c9b6f2 | #d9ccf5 | #d9ccf5 | #c9b6f2 | Particle: a call not classified yet. Lilac. On field: Day 5.0 · Night 10.6 · Kids 10.2 · Game Mode: Kids 10.9 · Game Mode: Grown-ups 10.1. |
| `--ok` | #0b5fb5 | #62c6ff | #9fdcff | #9fdcff | #62c6ff | Status text/icon, with the word “ok”. Blue by design. On field: Day 5.4 · Night 10.2 · Kids 10.4 · Game Mode: Kids 11.0 · Game Mode: Grown-ups 9.8. |
| `--warn` | #7a5c00 | #f2e55c | #f2e55c | #f2e55c | #f2e55c | Status text/icon, with the word “check”. On field: Day 5.3 · Night 15.0 · Kids 11.8 · Game Mode: Kids 12.6 · Game Mode: Grown-ups 14.3. |
| `--fail` | #c2185b | #ff5c8a | #ff6b9a | #ff7aa5 | #ff5c8a | Status text/icon for failures, always with words. Rose-red: far from the blue ok, and 52 dE from the cast’s orange circle (vermillion was 19, too close). On field: Day 5.0 · Night 6.6 · Kids 5.7 · Game Mode: Kids 6.7 · Game Mode: Grown-ups 6.3. |
| `--orb-idle` | #2f62d6 | #8fb4ff | #8fb4ff | #8fb4ff | #8fb4ff | Voice orb, idle. 3:1+ on field: Day 4.6 · Night 9.4 · Kids 7.4 · Game Mode: Kids 7.9 · Game Mode: Grown-ups 9.0. |
| `--orb-listen` | #9a6f00 | #f6e7c1 | #f6e7c1 | #f6e7c1 | #f6e7c1 | Voice orb, listening. On field: Day 3.8 · Night 15.9 · Kids 12.6 · Game Mode: Kids 13.4 · Game Mode: Grown-ups 15.1. |
| `--orb-think` | #7a55d6 | #c9b6f2 | #c9b6f2 | #c9b6f2 | #c9b6f2 | Voice orb, thinking. On field: Day 4.3 · Night 10.6 · Kids 8.4 · Game Mode: Kids 8.9 · Game Mode: Grown-ups 10.1. |
| `--orb-speak` | #0b78d0 | #62c6ff | #62c6ff | #62c6ff | #62c6ff | Voice orb, speaking. On field: Day 3.9 · Night 10.2 · Kids 8.1 · Game Mode: Kids 8.6 · Game Mode: Grown-ups 9.8. |
| `--orb-fail` | #c2185b | #ff5c8a | #ff6b9a | #ff7aa5 | #ff5c8a | Voice orb, failed. Shown with a caption in words. On field: Day 5.0 · Night 6.6 · Kids 5.7 · Game Mode: Kids 6.7 · Game Mode: Grown-ups 6.3. |
| `--orb-off` | #6b7a90 | #7f8ba0 | #7f8ba0 | #8f84d6 | #8a80b3 | Voice orb, offline: a hollow dashed ring, no fill, no animation. On field: Day 3.7 · Night 5.7 · Kids 4.5 · Game Mode: Kids 5.0 · Game Mode: Grown-ups 5.1. |
| `--iri-mint` | #2fcfae | #8df5dc | #8df5dc | #8df5dc | #8df5dc | Iridescent stop 1 of 4. At rest only on game-mode stickers; elsewhere only while something moves (shimmer, caught-call dust, rain wipe). Day values are a step deeper so the sweep shows on a light field. |
| `--iri-violet` | #8a6cff | #b79cff | #b79cff | #b79cff | #b79cff | Iridescent stop 2 of 4. Same rule: game-mode stickers at rest, otherwise motion only. |
| `--iri-pink` | #ff6fb0 | #ff9fcb | #ff9fcb | #ff9fcb | #ff9fcb | Iridescent stop 3 of 4. Same rule: game-mode stickers at rest, otherwise motion only. |
| `--iri-butter` | #f0b400 | #ffe38f | #ffe38f | #ffe38f | #ffe38f | Iridescent stop 4 of 4; also the Game Mode: Grown-ups focus ring. Same rule: game-mode stickers at rest, otherwise motion only. |
| `--kid-coral` | #f4a6a0 | #f4a6a0 | #f4a6a0 | #f4a6a0 | #f4a6a0 | KIDS tile fill (tile B). tile-ink on it: 9.0:1. |
| `--kid-sky` | #9ad1d4 | #9ad1d4 | #9ad1d4 | #9ad1d4 | #9ad1d4 | KIDS tile fill (tile C). tile-ink on it: 10.4:1. |
| `--cast-circle` | #e6580f | #f27332 | #f27332 | #f27332 | #f27332 | The circle. Leads the cast: the voice orb, the front door, the cover. Body fill only; never a status colour and never text. Deepened by Day to hold 3:1 on the light field; the bright original everywhere else, Night included. On field: Day 3.1 · Night 6.7 · Kids 5.3 · Game Mode: Kids 5.7 · Game Mode: Grown-ups 6.4. Eyes on it: Day 4.3 · Night 5.4 · Kids 5.4 · Game Mode: Kids 5.4 · Game Mode: Grown-ups 5.4. |
| `--cast-square` | #559711 | #a8ed62 | #a8ed62 | #a8ed62 | #a8ed62 | The square. Steady one: Apps, settings, the PC-streaming shelf. Body fill only; never a status colour and never text. Deepened by Day to hold 3:1 on the light field; the bright original everywhere else, Night included. On field: Day 3.1 · Night 13.9 · Kids 11.0 · Game Mode: Kids 11.7 · Game Mode: Grown-ups 13.2. Eyes on it: Day 4.3 · Night 11.1 · Kids 11.1 · Game Mode: Kids 11.1 · Game Mode: Grown-ups 11.1. |
| `--cast-tri` | #a88300 | #ffc700 | #ffc700 | #ffc700 | #ffc700 | The triangle. Quick one: the game modes, anything fast. Body fill only; never a status colour and never text. Deepened by Day to hold 3:1 on the light field; the bright original everywhere else, Night included. On field: Day 3.0 · Night 12.4 · Kids 9.9 · Game Mode: Kids 10.5 · Game Mode: Grown-ups 11.9. Eyes on it: Day 4.4 · Night 9.9 · Kids 9.9 · Game Mode: Kids 9.9 · Game Mode: Grown-ups 9.9. |
| `--cast-leaf` | #3d81ff | #5d96ff | #5d96ff | #5d96ff | #5d96ff | The quarter-circle (leaf). Careful one: Network, the Night Post, the post sorters in KIDS. Body fill only; never a status colour and never text. Deepened by Day to hold 3:1 on the light field; the bright original everywhere else, Night included. On field: Day 3.1 · Night 6.7 · Kids 5.3 · Game Mode: Kids 5.7 · Game Mode: Grown-ups 6.4. Eyes on it: Day 4.3 · Night 5.4 · Kids 5.4 · Game Mode: Kids 5.4 · Game Mode: Grown-ups 5.4. |
| `--cast-eye` | #1e1e4e | #1e1e4e | #1e1e4e | #1e1e4e | #1e1e4e | The two pill eyes on every creature, always on a body, never on field. Navy in every theme, Night included (light eyes at Night were tried on 2 Dec and withdrawn). Eyes carry state: open, looking, closed (asleep), crossed (failed). |
| `--cast-ghost` | #d5dfe8 | #1a2130 | #2b3442 | #2a2070 | #251e36 | The unfilled outline shapes drifting behind the cast. Decorative only, so its low contrast is on purpose. Never behind text. |
| `--cast-ground` | #c3d0dc | #05070a | #141a22 | #120c3a | #0c0914 | The soft ellipse under a creature. Shrinks to 79% as it rises and spreads to 155% as it lands (measured from your Parents masthead). |

## Type

Set text in one of the styles below: write its values from the Styles and Families tables, or, on a page that links or inlines tokens.css, prefer its variable, where the Styles table’s CSS column gives one.

### Use

```css
/* any surface: a style’s values from the Styles and Families tables */
font: 700 96px/104px "Atkinson Hyperlegible Next", ui-sans-serif, system-ui, sans-serif;
/* a page that links or inlines tokens.css: prefer the variables, so that a change to tokens.css reaches the page */
font: var(--text-display);
font-family: var(--font-ui);   /* the family alone */
```

### Styles

| style | CSS | size / line | weight | family | usage |
| --- | --- | --- | --- | --- | --- |
| `display` | `.display`, `--text-display` | 96px / 104px | 700 | `ui` | Surface names on KIDS and the cover. 1080p px. Atkinson Bold stands in for Transport until its file is dropped in. |
| `headline` | `.headline`, `--text-headline` | 64px / 76px | 700 | `ui` | Surface headers (Network, Settings). |
| `title` | `.title`, `--text-title` | 44px / 56px | 700 | `ui` | Tile titles on HOME and shelf headers. |
| `body-lg` | `.body-lg`, `--text-body-lg` | 40px / 54px | 400 | `ui` | Overlay captions, empty-state sentences. 20sp. |
| `body` | `.body`, `--text-body` | 36px / 50px | 400 | `ui` | Default text and the floor for any sentence: 36px = 18sp at 1080p. Raised from 32 on 2 Dec. |
| `label` | `.label`, `--text-label` | 28px / 36px | 700 | `ui` | Tile labels, button text, hint pills. Labels, not sentences. |
| `caption` | `.caption`, `--text-caption` | 28px / 36px | 400 | `ui` | ABSOLUTE FLOOR for anything a person must read at 3 m: 28px = 14sp. Raised from 26 on 2 Dec. My working number, not a standard. |
| `data-name` | `.data-name`, `--text-data-name` | 28px / 36px | 400 | `mono` | Hostnames on particles. Ambient: fades in near the centre band only. Raised from 26 to the 28px floor. |
| `data-age` | `.data-age`, `--text-data-age` | 28px / 36px | 400 | `mono` | The printed age of data (“12 s ago”). Always with its unit in words. Weight 400: the mono ships one weight. |
| `arcade-display` | `.arcade-display`, `--text-arcade-display` | 110px / 121px | 700 | `retro` | GAME MODE: KIDS wordmark only. Pixel type lives in the two game modes and nowhere else. Pixelify Sans Bold, 10px pixels (size/11). Look at every pixel title in a render before it ships. |
| `retro-display` | `.retro-display`, `--text-retro-display` | 88px / 99px | 700 | `retro` | GAME MODE: GROWN-UPS wordmark only. Pixel type: game modes only, whole-pixel sizes (multiples of 11), never under 66px. 8px pixels. |
| `retro-tag` | `.retro-tag`, `--text-retro-tag` | 66px / 66px | 400 | `tag` | Big numerals only in the game modes (12, 20): digits, never letters. Micro 5, 6px pixels. It failed the letter check at this size (N reads as Π, C as a bracket, 0 = O), so system tags are Atkinson, in retro-label. |
| `retro-title` | `.retro-title`, `--text-retro-title` | 56px / 68px | 700 | `ui` | The focused system or game title in the game modes. Atkinson, NOT pixel: titles are read, so they are never pixel type. |
| `retro-label` | `.retro-label`, `--text-retro-label` | 40px / 48px | 700 | `ui` | System tags, counts and labels under game-mode tiles. Atkinson, not pixel. |
| `kid-title` | `.kid-title`, `--text-kid-title` | 72px / 88px | 700 | `ui` | KIDS screen title. |
| `kid-label` | `.kid-label`, `--text-kid-label` | 48px / 60px | 700 | `ui` | KIDS target label and Game Mode: Kids cartridge label. |

### Families

| family | CSS variable | stack |
| --- | --- | --- |
| `ui` | `--font-ui` | `"Atkinson Hyperlegible Next", ui-sans-serif, system-ui, sans-serif` |
| `mono` | `--font-mono` | `"Atkinson Hyperlegible Mono", ui-monospace, monospace` |
| `retro` | `--font-retro` | `"Pixelify Sans", monospace` |
| `tag` | `--font-tag` | `"Micro 5", "Pixelify Sans", monospace` |

### Font files

Fonts: `tokens.css` loads each font from its file, by path.

- **Design canvas:** copy `fonts/AtkinsonHyperlegibleNext-Regular.woff2`, `fonts/AtkinsonHyperlegibleNext-Bold.woff2`, `fonts/AtkinsonHyperlegibleMono-Regular.woff2`, `fonts/PixelifySans-Regular.woff2`, `fonts/PixelifySans-Bold.woff2` and `fonts/Micro5-Regular.woff2` to the same paths under the canvas’s `project/ds/<folder>/` (`<folder>` is the folder you install this system under; `fonts/AtkinsonHyperlegibleNext-Regular.woff2` lands on `project/ds/<folder>/fonts/AtkinsonHyperlegibleNext-Regular.woff2`), in the same call that installs this system; the copy of `tokens.css` that each artboard links loads them from there. If the install’s reply leaves a font out, bring that font in as for any other page.
- **Slides deck:** for each family you use in the deck (`faces` holds at most the number of typefaces Slides’ `deck-files.md` gives), install its file with the system and name the path it lands on as that family’s `src` in `project/deck.json` `faces`, under the key in the Slides column. A deck takes a font as a file only under the rule in Slides’ `fonts.md` (no space or leading underscore in its path, for two): any other font, or one kept by id, is uploaded as `fonts.md` says.
- **Any other page:** one file per family is enough (below: the upright face nearest regular weight; bold and italic synthesize). Fetch it as the fetch column says (Artifact tool `read`, that id or path as `path`), upload it as an asset (`publish`, `file_path`, `asset:true`) and declare it with an `@font-face { font-family: "<family>"; src: url(<uploaded>) }` rule.

`tokens.css` carries the `@font-face` rules for a page that links it and names each family by the CSS variable below.

| family | file | fetch | CSS | Slides `faces` key |
| --- | --- | --- | --- | --- |
| Atkinson Hyperlegible Next | `fonts/AtkinsonHyperlegibleNext-Regular.woff2` (weight 400) | `read fonts/AtkinsonHyperlegibleNext-Regular.woff2` | `var(--font-ui)` | `atkinson-hyperlegible-next` |
| Atkinson Hyperlegible Mono | `fonts/AtkinsonHyperlegibleMono-Regular.woff2` (weight 400) | `read fonts/AtkinsonHyperlegibleMono-Regular.woff2` | `var(--font-mono)` | `atkinson-hyperlegible-mono` |
| Pixelify Sans | `fonts/PixelifySans-Regular.woff2` (weight 400) | `read fonts/PixelifySans-Regular.woff2` | `var(--font-retro)` | `pixelify-sans` |
| Micro 5 | `fonts/Micro5-Regular.woff2` (weight 400) | `read fonts/Micro5-Regular.woff2` | `var(--font-tag)` | `micro-5` |

Every face: `fonts/AtkinsonHyperlegibleNext-Regular.woff2` (Atkinson Hyperlegible Next, 400), `fonts/AtkinsonHyperlegibleNext-Bold.woff2` (Atkinson Hyperlegible Next, 700), `fonts/AtkinsonHyperlegibleMono-Regular.woff2` (Atkinson Hyperlegible Mono, 400), `fonts/PixelifySans-Regular.woff2` (Pixelify Sans, 400), `fonts/PixelifySans-Bold.woff2` (Pixelify Sans, 700), `fonts/Micro5-Regular.woff2` (Micro 5, 400).

## Spacing

### Use

```css
/* any surface: a token’s value from the table below */
padding: 4px;
/* a page that links or inlines tokens.css: prefer the token’s name, so that a change to tokens.css reaches the page */
padding: var(--space-1);
```

### Tokens (15)

| token | value | usage |
| --- | --- | --- |
| `--space-1` | 4px | Hairline gaps, icon-to-label nudge. |
| `--space-2` | 8px | Tight stacks inside a tile. |
| `--space-3` | 16px | Tile inner padding on HOME. |
| `--space-4` | 24px | Gap between kids targets inside a row. |
| `--space-5` | 32px | Gap between HOME and game-shelf tiles; shelf side padding. |
| `--space-6` | 48px | Block gap; header to grid. |
| `--space-7` | 64px | Gap between KIDS targets and between Game Mode: Kids cartridges. |
| `--space-8` | 96px | Section gap. |
| `--safe-x` | 96px | Left/right overscan margin at 1080p (5% of 1920). Nothing that matters sits outside it. |
| `--safe-y` | 54px | Top/bottom overscan margin at 1080p (5% of 1080). |
| `--tile-w` | 320px | HOME tile width (1080p). 5 across with space-5 = 1728px = exactly the safe width. |
| `--tile-h` | 180px | HOME tile height. 16:9, also the Fire TV banner size. |
| `--shelf-tile` | 256px | Game Mode: Grown-ups tile (square). Holds a 32px icon at 6x = 192px with 32px sticker margin. |
| `--kid-tile` | 400px | KIDS target and Game Mode: Kids cartridge (square). Three across with space-7. A cartridge holds a 32px icon at 8x = 256px. |
| `--icon-px` | 32px | Native size of the retro icon pack. Only ever drawn at whole multiples: 4x=128, 6x=192 (grown-ups shelf), 8x=256 (kids cartridges). |

## Radius

### Use

```css
/* any surface: a token’s value from the table below (--radius-sm: 8px) */
/* a page that links or inlines tokens.css: prefer var(--radius-sm), so that a change to tokens.css reaches the page */
```

### Tokens (5)

| token | value | usage |
| --- | --- | --- |
| `--radius-sm` | 8px | Chips, age stamps. |
| `--radius-md` | 16px | HOME tiles, buttons. |
| `--radius-lg` | 24px | Voice overlay panel, Game Mode: Grown-ups sticker tiles. |
| `--radius-kid` | 40px | KIDS targets and Game Mode: Kids cartridges. Big and soft. |
| `--radius-pill` | 999px | Hint pills (“OK to open”). |

## Shadow

### Use

```css
/* any surface: a token’s value from the table below (--focus-ring: 0 0 0 6px #e6edf3, 0 0 0 12px #1e1e4e in the day theme; the table gives its value in the others) */
/* a page that links or inlines tokens.css: prefer var(--focus-ring), so that a change to tokens.css, or a change of theme, reaches the page */
```

### Tokens (2)

| token | value | usage |
| --- | --- | --- |
| `--focus-ring` | 0 0 0 6px #e6edf3, 0 0 0 12px #1e1e4e · home: 0 0 0 6px #0a0d12, 0 0 0 12px #ffd166 · kids: 0 0 0 8px #1e2530, 0 0 0 16px #ffffff · arcade: 0 0 0 8px #1d1552, 0 0 0 16px #ffffff · retro: 0 0 0 6px #15111f, 0 0 0 12px #ffe38f | Focus ring: a gap of field colour, then a solid ring. In the app this is one ring sprite that slides between tiles, not a shadow. 6px+6px at 1080p (8+8 on KIDS and Game Mode: Kids). By Day the ring is the eye navy. |
| `--bloom` | 0 0 0 0 #00000000 · arcade: 0 0 56px 12px #ffe38f99 · retro: 0 0 48px 8px #ffe38f99 | Game modes only: focus bloom. In the app a pre-baked 384px radial sprite fades 0 to 0.6, no blur shader (unmeasured GPU). A touch larger on Game Mode: Kids. |

## Duration

### Use

```css
/* any surface: a token’s value from the table below (--dur-press: 90ms) */
/* a page that links or inlines tokens.css: prefer var(--dur-press), so that a change to tokens.css reaches the page */
```

### Tokens (20)

| token | value | usage |
| --- | --- | --- |
| `--dur-press` | 90ms | Select press feedback. |
| `--dur-bloom-out` | 120ms | Bloom and ring fade out. |
| `--dur-focus-move` | 140ms | Ring slides to the NEXT tile, and the floor for any ring move. Longer jumps grow with the square root of distance, up to dur-beat. A held D-pad keeps the ring’s speed; it never restarts from rest. |
| `--dur-bloom-in` | 200ms | Tile scales to 1.08 and bloom fades in. |
| `--dur-ambient-rest` | 180ms | How long focus must rest on a tile before the land starts to move for it (AppAmbient). A held D-pad never strobes the background. |
| `--dur-overlay-out` | 160ms | Voice overlay closes. |
| `--dur-overlay-in` | 220ms | Voice overlay opens. |
| `--dur-screen` | 280ms | Surface to surface (HOME to Game Mode), and Day to Night. Cross-fade plus 24px slide. |
| `--dur-kid` | 600ms | Every KIDS transition. Calm and slow; no bounce. |
| `--dur-orb-speak-beat` | 420ms | Orb speaking: one pulse every 420ms (2.4 Hz), fixed, not synced to audio. |
| `--dur-shimmer` | 500ms | Iridescent edge sweep when focus arrives. Once per move, never loops. |
| `--dur-dissolve` | 900ms | A caught particle dissolving into dust. |
| `--dur-rain-wipe` | 1400ms | The one-time digital-rain reveal. |
| `--dur-orb-think-turn` | 1400ms | Orb thinking: one orbit of the satellites. |
| `--dur-orb-breath` | 3200ms | Orb idle breath, full in-out cycle. |
| `--dur-drift` | 28000ms | A particle crossing the whole width at its median speed. |
| `--dur-beat` | 417ms | The cast’s base unit: 10 frames at 24fps, the most common authored segment in your Lotties. Pop, hop rise, bob, press release. |
| `--dur-snap` | 250ms | The cast’s short unit: 6 frames at 24fps. Pop overshoot, hop fall. |
| `--dur-wiggle` | 2400ms | One idle wiggle swing (your files range 1.4 to 5.6 s). Stops under calm. |
| `--dur-twinkle` | 2400ms | One star twinkle: two alpha frames, each star offset. Night only, at most 40 stars, off under calm. |

## Easing

### Use

```css
/* any surface: a token’s value from the table below (--ease-settle: cubic-bezier(0.2, 0.8, 0.2, 1)) */
/* a page that links or inlines tokens.css: prefer var(--ease-settle), so that a change to tokens.css reaches the page */
```

### Tokens (7)

| token | value | usage |
| --- | --- | --- |
| `--ease-settle` | cubic-bezier(0.2, 0.8, 0.2, 1) | Default: things arriving. Fast start, soft landing. |
| `--ease-exit` | cubic-bezier(0.4, 0, 1, 1) | Things leaving. Quick, no lingering. |
| `--ease-standard` | cubic-bezier(0.3, 0, 0.2, 1) | Things moving between two resting places. |
| `--ease-linear` | linear | Drift and rain only: constant speed reads as passing time. |
| `--ease-snap` | cubic-bezier(0.7, 0, 0.3, 1) | The cast’s signature: your most-used authored curve (bob, nod, hop landings). Slow out, fast through, slow in. Also every sideways move with no gravity in it: the focus ring and the land’s shapes. |
| `--ease-pop` | cubic-bezier(0.75, 0, 0.25, 1) | Pop and press release, from your Square_Slot and grey-shape pops. Sharper than ease-snap. |
| `--ease-easy` | cubic-bezier(0.17, 0, 0.83, 1) | After Effects easy ease, the curve on most of your scale keys. Use for settles inside a gesture. |

## Opacity

### Use

```css
/* any surface: a token’s value from the table below (--shimmer: 0.85) */
/* a page that links or inlines tokens.css: prefer var(--shimmer), so that a change to tokens.css reaches the page */
```

### Tokens (4)

| token | value | usage |
| --- | --- | --- |
| `--shimmer` | 0.85 | Peak opacity of the iridescent edge sweep. Edge only, never behind text. |
| `--particle` | 0.9 | Particle base opacity; keeps the field quiet behind tiles. |
| `--field-dim` | 0.55 | Field dimmed under the voice overlay. |
| `--ghost` | 0.4 | Empty shelf icons (“no games”). Label stays at full ink for contrast. |


########## FILE: ./couch-liber8-kit-2026-12-13/assets-to-make.md (2026-12-13)

# Assets to make

Everything here you can make yourself. In the order I would do it.

## Already have
- **Retro icon pack** (23 PNGs, 32x32): in the RetroIcons group. Defaults I recommend where there are two: `GBC_1` (purple) and `SAT_2` (blue shoulder buttons; `SAT_1` looks too like `MD_GEN` and `PS2` in silhouette). Keep the others as alternates.

## Sound (16 files, 48 kHz mono, short OGG)
- [ ] nav-left, nav-down, nav-right, nav-up
- [ ] select, back, home
- [ ] voice-start, voice-end, failed
- [ ] caught-b4, caught-d5, caught-e5, caught-fs5, caught-a5, caught-b5

## Game modes
- [ ] Sticker base x3: clean, scuffed, peeled corner. 256x256 PNG, iridescent gradient from the four `iri-*` stops, tilt in code not in art.
- [ ] Cartridge sticker for Game Mode: Kids: 400x400, butter base, with a full-width iridescent sweep sprite to scroll across it.
- [ ] Bloom sprite: 384x384 radial, alpha only, tint in code.
- [ ] Time block sprite (one block = 5 minutes): full, and empty outline.
- [ ] Optional scanline tile for Game Mode: Grown-ups: 2px pattern, drawn at 8% opacity. A sprite, not a shader.

## Sky
- [ ] The sun is the circle creature (no new art). Moon: one disc with the phase as a mask moved in code, 128x128.
- [ ] Star sprite: one small square, tinted in code. At most 40 on screen.
- [ ] Calendar symbols: a small set of single-ink pictograms at 64x64 (you decide which: school, bins, call, post, birthday). Symbols only; titles never show on the shared telly.
- [ ] A land recipe per app: four `[centre x, width, height]` entries and two tones (AppAmbient). No art: the shapes are drawn in code.

## Night Post
- [ ] Particle atlas, one 512x512 PNG drawn in white and tinted in code: envelope, parcel, postcard, dust mote (4 sizes), hollow outline of each.
- [ ] Letter atlas for the rain wipe: 64 monospaced glyphs (a to z, 0 to 9, dot, hyphen).

## Voice orb
- [ ] Glow sprite 512x512, ring sprite, three satellite dots, slash overlay for "mic off". Or draw it once in Rive (below).

## Kids
- [ ] Four post-sorter creatures, three poses each (idle, sorting, pleased).
- [ ] Tile art for Games, Draw, Post sorters, Sounds and letters (400x400).

## Icon switcher
- [ ] Four skins x six icons (Game Mode, Kids, Apps, Network, Voice, Settings) = 24 PNGs at 256x256 (1-bit skin: draw at 64x64, show at 4x).

## App
- [ ] Fire TV banner 320x180 PNG (wordmark set in Atkinson Hyperlegible Next Bold, or Transport once its file is in).
- [ ] App icon.

## The cast (in Rive)
- [ ] One Cast artboard: circle, square, triangle, leaf, eyes, ground ellipse, ghost outlines. Colours by token name. Gestures from Motion language.
- [ ] The front door: the circle wakes (eyes open), the other three hop in. Your "speak, friend, and enter" moment.

## Game modes, more
- [ ] A 32x32 "PC CD" icon in the pack's style (1px black outline, light body) for a streamed-PC shelf.

## Fonts
- Already here, all OFL, in `fonts/`: Atkinson Hyperlegible Next 400 and 700, Atkinson Hyperlegible Mono 400, Pixelify Sans 400 and 700 (game modes only), Micro 5 400 (game modes only).
- [ ] Transport (the headline direction): get Transport Medium and Heavy yourself, check the licence text on the page you download from, and drop the files into `fonts/`. Until then Atkinson Bold stands in.


########## FILE: ./couch-liber8-kit-2026-12-13/assets/RetroIcons/README.md (2026-12-13)

The retro console icon pack for the RETRO launcher: 23 pixel-art PNGs, 32x32, RGBA, 1px black outline.

- Use one icon per system, on an iridescent sticker tile (`RetroLauncher`). Draw only at whole multiples: 4x = 128px, 6x = 192px (the shelf size), 8x = 256px. Nearest-neighbour only. Never smooth, rotate or tint.
- The black outline is part of each icon. These are full-colour pixel art, not single-ink marks, so do not recolour them.
- Names: DC (Dreamcast), GB, GBA, GBC_1 and GBC_2 (two Game Boy Color colourways), GC (GameCube), LYNX, MAME (arcade), MD_GEN (Mega Drive/Genesis), N64, NDS, NES, NGPC, PCE (PC Engine), PS1, PS2, PSP, SAT_1 and SAT_2 (two Saturn pads), SMS, SNES, VITA, WS (WonderSwan).
- Defaults where there are two: GBC_1 (purple) and SAT_2 (blue shoulder buttons; SAT_1 reads too like MD_GEN and PS2 in silhouette).
- Dark pads (PS2, PSP, VITA, SAT_1) vanish on a dark tile. That is why the sticker base is light.


########## FILE: ./couch-liber8-kit-2026-12-13/brand.md (2026-12-13)

# The cast

liber8's identity is four flat shapes with eyes. They come from your own Lottie mastheads, kept as yours, rebuilt for the telly by day and by night. The wordmark in those files is not used: liber8 keeps its name.

## Who they are

| Shape | Token | Day · Night · Kids and game modes | On field | Job in liber8 |
|---|---|---|---|---|
| Circle | `cast-circle` | #e6580f · #f27332 · #f27332 | Day 3.1 · Night 6.7 · Kids 5.3 · Game Mode: Kids 5.7 · Game Mode: Grown-ups 6.4 | Leads. The voice orb, the front door, the cover. |
| Square | `cast-square` | #559711 · #a8ed62 · #a8ed62 | Day 3.1 · Night 13.9 · Kids 11.0 · Game Mode: Kids 11.7 · Game Mode: Grown-ups 13.2 | Steady. Apps, Settings, the streamed-PC shelf. |
| Triangle | `cast-tri` | #a88300 · #ffc700 · #ffc700 | Day 3.0 · Night 12.4 · Kids 9.9 · Game Mode: Kids 10.5 · Game Mode: Grown-ups 11.9 | Quick. The game modes. |
| Leaf | `cast-leaf` | #3d81ff · #5d96ff · #5d96ff | Day 3.1 · Night 6.7 · Kids 5.3 · Game Mode: Kids 5.7 · Game Mode: Grown-ups 6.4 | Careful. Network, the Night Post, the KIDS post sorters. |

All four clear 3:1 as graphics on every field (the lowest is 3.0, by Day). Eyes are `cast-eye`, two tall pills, always on a body (4.3 to 11.1:1 there). Behind them drift `cast-ghost` outlines; under each sits a `cast-ground` ellipse.

## Day and Night

- **Day:** each body is deepened just until it holds 3:1 on the light field. Eyes stay navy (#1e1e4e).
- **Night, Kids and both game modes:** the bright originals from your Lotties, navy eyes (5.4:1 or better on a body).
- **Eyes are navy in every theme.** A night cast with light eyes on darkened bodies was tried on 2 Dec and withdrawn the same morning. Do not bring it back.

## Rules

- **Shapes, not pictures.** A creature is one primitive and two eyes. No mouths, limbs, outlines or gradients. That is what keeps them light in Rive and readable at 3 m.
- **The eyes tell the truth.** Open = awake and working. Looking = listening or thinking. Closed = asleep (offline, Shard asleep). Crossed = failed. The words still say it; the eyes agree.
- **Never a status colour.** The cast's orange sat 19 dE from the old vermillion failure colour, so `fail` moved to rose-red (#ff5c8a, 52 dE away). A cast colour never means ok, check or failed.
- **A creature never sits inside a focus ring on HOME.** At Night the ring is yellow and so is the triangle.
- **Iridescence touches the cast only in motion:** the shimmer sweep can cross a creature as it pops, never at rest.
- **Ghosts are decoration.** Low contrast on purpose; never behind text, never meaningful.

## Where they appear

- **Front door.** The circle wakes, the others hop in, it asks who you are. Your profile picks which creature leads and the orb colour.
- **Voice orb.** The orb is the circle. Its six states drive the eyes and the motion (see Motion language).
- **Empty and failure states.** One creature, eyes closed or crossed, plus the plain sentence. "Shard is asleep." The square with closed eyes.
- **KIDS.** The four are the post sorters and the guides. Calm settings: half amplitude, `dur-kid` transitions, no bob.
- **Game Mode: Kids.** The four are the players. You pick a buddy; it sits bottom-left.
- **The sun.** On HOME by day the sun is the circle, riding its real arc; its eyes look at the focused tile. At night it is the moon, with no eyes: the orb is asleep.
- **The land.** Four flat shapes on HOME's horizon (square, triangle, quarter-circle, square): the cast's silhouettes without eyes. They are scenery, not characters.
- **Cover.** All four on the ghost field.

Not on HOME tiles, not on game-mode stickers, not in the Night Post field: those stay data.

## The cast as guides

In KIDS and Game Mode: Kids the shapes show the way.

- **Eyes look at the focused target.** All of them, at once.
- **The lead creature hops to stand under it.** One hop per move, never a run of hops for a held D-pad: it hops once to where focus comes to rest.
- **It pops when something starts** (a game, a drawing) and yawns when play time is nearly up.
- **Grown-up surfaces:** the cast is present but quiet: one creature, eyes only, looking at the focused tile. The adult role beyond that is still undefined.


########## FILE: ./couch-liber8-kit-2026-12-13/build-flags.md (2026-12-13)

# Honest build flags

Baked into every wireframe so the mockups are real.

**From the brief**
- **Rive is unmeasured on the GE9215.** Use it for small UI moments. Anything full-screen and ambient (the Night Post) is raw Canvas or a tiny GLES layer until you have numbers.
- **Render 1080p, upscale.** Not native 4K.
- **Icon switch governs liber8's own tiles only.**
- **Kids-mode exit is never voice.** It is a hidden long-press with no PIN (your handover v2).
- **"Live" = print the data's age on its face; grey it past 30 minutes.** No fake live badge anywhere.

**Added by me, check these**
1. **Where does the field's data come from?** I don't know where your DNS block lives. The field needs its query log. If the block is on the Shard or router, poll its API. If it is on the stick (a local VPN-style DNS sink), read it locally. The stick can't show what it can't see. Confidence this is the open question: high.
2. **Kids mode vs the Home and voice keys.** The system owns Home. Unless liber8 is the stick's launcher, a child can leave by pressing Home. Untested. Same for the voice button.
3. **Atkinson Hyperlegible Next** (OFL, Braille Institute). Designed specifically for distance legibility and low vision — measurably better disambiguation of I/l/1, 0/O, 8/B than any pixel font. TV-first by design. Latin letters only in the bundled files. Confidence: high.
4. **The icon pack is 23 files, not 24,** and 21 systems. Two have alternates.
5. **Pixel sharpness on a 4K telly.** The 1080p surface is upscaled by the system. Integer icon scales help, but the filter is not yours. Check on the actual telly.
6. **Does Rive keep pixels sharp?** Unverified. Test one 32px icon in Rive before committing the game shelf to it.
7. **Contrast numbers are WCAG maths on hex values.** TV picture modes will change what you see.
8. **Game shelf performance and the heavy systems:** the stick will not emulate PS2, GameCube, Dreamcast or Vita well. Hide empty shelves.
9. **Wireframe numbers and hostnames are samples.**
10. **Shimmer cost is unmeasured.** The preview draws it with a CSS mask; in the app pre-bake the edge as a sprite and scroll its UVs.
11. **Your Lotties are inspiration only.** Checked all five: pure vector, 24fps, 40 to 55 s loops. Their wiggle, excite, jump and burst moves were baked frame by frame from an After Effects plugin (up to 336 one-frame keys on one layer), and they use track mattes, time remap and layer effects. Do not ship them; rebuild each gesture in Rive from Motion language. Confidence: high.
12. **Custom launcher and the Home key.** Amazon has blocked custom launchers in several updates and patched the 2025 exploit that brought them back. Plan for liber8 as an app you return to, not the system home. Pro remote button 1 or 2 is the realistic "go to liber8" key (via an Amazon-store opener app; the buttons cannot open sideloaded apps directly). Confidence: medium, it changes with every update.
13. **Switch Pro pairing is untested.** Android 10+ maps it natively, but reports of it pairing with Fire TV are mixed. Fallback: any controller with an Android/X-input mode (8BitDo). Confidence: low until you try.
14. **The iPhone types only into standard text fields.** The Fire TV app's keyboard reaches Android text inputs; apps with their own on-screen keyboard do not get it. So liber8 search must be a real text field. Needs a multicast-capable router. Confidence: medium.
15. **Rive's GPU Canvas (WGSL shaders) on this GPU is unknown.** The Rive Renderer runs GLES on Android with a Canvas fallback, and rive-android ships 32-bit (armeabi-v7a) builds. Whether GPU Canvas shaders run on the GE9215 is untested. Do not plan the iridescence on it until measured.
16. **Do not request install permission.** Reported Fire OS 8 updates refuse to launch sideloaded apps that ask for it. liber8 never needs it. Confidence: medium (secondary reports).
17. **Game time cannot be promised to interrupt a game.** When a child's play window ends the launcher stops offering games. Drawing a "Last go" banner over a running game needs an overlay permission on Fire OS; whether that works is unmeasured. Do not promise it.
18. **Transport is a reserved slot, not a shipped font.** Atkinson Hyperlegible Next Bold stands in for every headline. The roads.org.uk Transport files are Crown Copyright under the Open Government Licence v1.0 and could not be downloaded in the session that wrote this. Drop the file into `fonts/` and the headline styles switch.
19. **Day and Night switch by sums, not by lookup.** Sunrise and sunset are worked out on the stick from a town set by hand (default Bristol). The preview uses the standard sunrise equation, good to a few minutes. No GPS, no network.
20. **The land's tones are taken once per app from its banner** and cached; its recipe is authored or generated per app. The first version was two blurred colour washes: in a render they read as stains, and blur is the dear thing on this GPU, so it was torn out for four flat shapes. Their cost is still unmeasured on the GE9215.
21. **Type floors are working numbers.** 36px (18sp) for sentences and 28px (14sp) as the floor come from 2px = 1sp at 1080p. They are not checked against Amazon's own guidance, and Fire OS font-scale behaviour is unverified.
22. **Pixel type was moved off every title and every system tag.** Rendered and looked at on 2 Dec: Micro 5's N reads as Π at 66px and 0 and O are identical in both pixel faces. Pixel faces are now the two game-mode wordmarks and big numerals only.


########## FILE: ./couch-liber8-kit-2026-12-13/components/AppAmbient/README.md (2026-12-13)

AppAmbient makes HOME's background answer the focused app: the land, four flat shapes on the horizon, rearranges to that app's recipe and takes its two tones.

**You provide:** per app, a recipe of four `[centre x, width, height]` entries (square, triangle, quarter-circle, second square) and two tones taken once from its banner at install and cached; and the focused tile.

- The shapes are the cast's own silhouettes with no eyes. Triangle by `clip-path`, quarter-circle by `border-radius: 100% 0 0 0`.
- Wait for focus to rest `dur-ambient-rest` 180ms before anything moves. A held D-pad never strobes the land.
- Each shape's duration is 9 x the square root of the distance it travels (in px), clamped `dur-focus-move` 140ms to `dur-beat` 417ms, on `ease-snap`, staggered 60ms.
- Tones are mixed into `field`: 42% by Day, 34% at Night, so the land stays quiet. Shapes alternate the two tones.
- Transform and background colour only. No blur, no gradient, no shader, no texture.
- **No text is ever drawn on the land.** It lives only above the horizon (y 600 at 1080p), the header sits above its tallest point (340px), and the tile rows sit below the horizon.
- The sun (the circle creature, see SkyPath) looks at the focused tile. At night the moon has no eyes.
- An app with no recipe keeps the land where it is. Under Calm the shapes cut to place with no slide.
- Cost on the GE9215 is unmeasured (flag 20): four quads and no overdraw worth the name, but measure it.


########## FILE: ./couch-liber8-kit-2026-12-13/components/Cast/README.md (2026-12-13)

The cast is liber8's identity: circle, square, triangle and leaf, each with two pill eyes on a ground ellipse.

**You provide:** which creature (`who`), its eye state, and the gesture to play. In Rive these are the inputs of the `cast` state machine (see Rive map).

- Colours: `cast-circle`, `cast-square`, `cast-tri`, `cast-leaf`, eyes `cast-eye`, shadow `cast-ground`, background shapes `cast-ghost`. Bodies are per theme: deeper by Day, the bright originals at Night, in Kids and in the game modes. Eyes are navy in every theme.
- **Guides.** In KIDS and Game Mode: Kids add the `guide` class and set `--lx` / `--ly` (up to 9px) so the eyes look at the focused target; the lead creature hops to stand under it, one hop per move (see KidsMode, GameModeKids).
- Embedding: the creature `svg` carries `overflow="visible"`, because a hop, a pop and the landing shadow all leave the 300-unit box. Never clip it.
- Gestures: press, pop, excite, hop, bob, wiggle, trace. Timings and curves in Motion language; all measured from your Lotties.
- Eyes tell the truth: open, look (listening or thinking), closed (asleep, offline), crossed (failed). Always with words too.
- Never a status colour, never on HOME tiles, game-mode stickers or in the Night Post field.
- Light: flat fills, no blend modes, no clipping, everything settles. At most 2 animating on HOME, 4 on KIDS, Game Mode: Kids and the front door. Under calm: no wiggle, bob or hop.

########## FILE: ./couch-liber8-kit-2026-12-13/components/FailureStates/README.md (2026-12-13)

Failure states say what failed, what still works, and offer one action.

**You provide:** the failure and the last-known age.

- Offline, no games, mic refused, voice server asleep are drawn. Copy is in the States section.
- Never "Something went wrong", never an apology, never a button that does nothing.
- Orb: hollow dashed ring for offline, slashed ring for mic refused.
- The no-games smiley `:(` is the only smiley in the system.


########## FILE: ./couch-liber8-kit-2026-12-13/components/FocusBloom/README.md (2026-12-13)

FocusBloom is the focus behaviour: a ring that slides and a tile that grows.

**You provide:** the focused tile.

- Ring slides one tile step in `dur-focus-move` 140ms on `ease-snap`. A longer jump takes 140ms x the square root of (distance / one step), capped at `dur-beat` 417ms.
- Tile grows in `dur-bloom-in` 200ms, `ease-settle`. Scale 1.08 (1.05 on KIDS, 600ms).
- The game modes add a bloom sprite, never a blur. Game Mode: Kids sweeps the whole sticker.
- By Day the ring is navy; at Night yellow; white and thicker on KIDS and Game Mode: Kids.
- D-pad repeat must retarget mid-flight, never queue, and keep the ring's speed.
- A 6px iridescent edge sweep plays once under the ring when focus arrives (`dur-shimmer` 500ms). Never behind text.
- Rive inputs when rebuilt: Boolean `focused`, Boolean `pressed`, Trigger `shimmer`.


########## FILE: ./couch-liber8-kit-2026-12-13/components/GameModeKids/README.md (2026-12-13)

Game Mode: Kids is the children's game shelf: pick a buddy, three cartridges, and play time that is drawn and said.

**You provide:** the allowed games (three show at once), the play window a grown-up set, the minutes left, and which pads are connected.

- Wrap in `data-theme="arcade"`. In from the Games target on KIDS; Back returns to KIDS.
- Step 1, "Who's playing?": the four cast creatures. A second pad joining adds a second buddy.
- Step 2: three cartridges across, 400px (`kid-tile`), `space-7` gaps, `radius-kid`, pack icons at 8x = 256px, nearest-neighbour. Labels in `kid-label`.
- The buddy sits bottom-left with the `guide` class: eyes follow the focused game, one hop per move, a pop when a game starts, a yawn at 5 minutes.
- Time: one block = 5 minutes, plus the words ("20 minutes left"). At 5 minutes a "Last go" banner in `warn`. At 0 no game can be started.
- Do not promise to interrupt a running game: that needs an overlay permission and is unmeasured (flag 17).
- Pixel type: the wordmark in `arcade-display` only. Everything else is Atkinson.
- Shimmer: on focus the sweep crosses the whole sticker once (`dur-shimmer`). The cartridge's label strip is the only iridescence at rest.
- No scores, streaks, loot or rewards for playing longer.


########## FILE: ./couch-liber8-kit-2026-12-13/components/HomeSurface/README.md (2026-12-13)

HOME is one surface in two themes, Day and Night: the Night Post as wallpaper with five honest tiles and the orb docked top right.

**You provide:** the live call stream (hostname, class, size), tile counts, and the age of every live value.

- `data-theme="day"` from sunrise, `data-theme="home"` (Night, with stars) from sunset. One `dur-screen` cross-fade, never mid-press.
- Five 320x180 tiles, 32px gaps, left edge at `safe-x`. Tile text is `tile-ink`.
- Focus is the `focus-ring` plus scale 1.08. Nothing else.
- Every live value prints its age (see LiveStamp). Past 30 minutes it is `ink-stale` and says "old".
- Do not add badges, banners or iridescent stickers here. Stickers belong to the game modes.
- The sky (SkyPath) and the land that answers the focused app (AppAmbient) live above the horizon. No text is drawn on either.
- Rive inputs when rebuilt: tile `focused`, `pressed`, `stale`.


########## FILE: ./couch-liber8-kit-2026-12-13/components/IconSwitcher/README.md (2026-12-13)

ICON SWITCHER re-skins liber8's own tiles from icon packs you draw, as a toy rather than a setting.

**You provide:** four packs of six 256x256 icons (Game Mode, Kids, Apps, Network, Voice, Settings).

- Selecting a skin changes every liber8 tile at once.
- The screen always states its limit: it does not change other launchers' icons or Amazon's Home.
- Each skin carries its own theme scope so tile text stays at 7:1 or better.
- Rive inputs when rebuilt: `skin` 0 to 3.


########## FILE: ./couch-liber8-kit-2026-12-13/components/InputDevices/README.md (2026-12-13)

Three controllers, one focus model: everything becomes up, down, left, right, select, back and menu.

**You provide:** the last input device (from the Android `InputDevice` of the latest event) so the chip and hints can name it.

- REMOTE (Alexa Voice Remote Pro): key events only. Home, volume, power, app buttons and the mic belong to Fire OS.
- PAD (Switch Pro or any Bluetooth pad): handle key events and motion events; hat and stick become D-pad steps with a 0.5 deadzone and the same repeat as a held D-pad.
- PHONE (Fire TV app): sends the remote's keys; its keyboard reaches real text fields only.
- The chip changes on the first press from a new device, never on a timer. Hints match it.
- Details and the honest gaps: Input, and build flags 12 to 14.

########## FILE: ./couch-liber8-kit-2026-12-13/components/KidsMode/README.md (2026-12-13)

KIDS is a walled garden of three calm targets for a four-year-old, with the cast as guides.

**You provide:** the three targets a grown-up picked (from Games, Draw, Post sorters, Sounds and letters) and the allow-list.

- Wrap in `data-theme="kids"`. Targets 400px, 64px gaps, `radius-kid`, labels in `kid-label`.
- Guides: every creature's eyes look at the focused target, and the lead creature hops to stand under it. One hop per move, half height.
- Every transition is `dur-kid` 600ms, scale at most 1.05, no bounce, no flashing.
- No store, no settings, no voice exit, no on-screen hint of how to leave.
- Exit: a hidden long-press (the sketch is hold Menu for 3 seconds). Never voice, no PIN.
- Games opens Game Mode: Kids.
- Post sorters shows creatures sorting post. No hostnames, no counts of what was blocked.


########## FILE: ./couch-liber8-kit-2026-12-13/components/LiveStamp/README.md (2026-12-13)

A LiveStamp prints the age of a live value on its face and greys out past 30 minutes.

**You provide:** the time the value was last updated.

- Format: "12 s ago", "18 min ago", "42 min old", "1 h old". Always a unit in words.
- From 30 minutes use `ink-stale` and the word "old". It is the word that carries meaning, not the grey.
- No data at all: "No data yet".
- Never a "LIVE" badge or a pulsing dot. Use `data-age` in `mono`.


########## FILE: ./couch-liber8-kit-2026-12-13/components/NightPost/README.md (2026-12-13)

The Night Post is the central image: a quiet field where the stick's own network calls drift past as named particles, over stars at Night and a light sky by Day.

**You provide:** a call stream with hostname, class (caught, passed, unknown) and payload size.

- Envelope = passed, parcel that turns to dust = caught, postcard = unknown. Colour from `caught`, `passed`, `unknown`.
- 64 particles at most, 30 fps, one atlas, one draw call, 1080p render.
- At Night at most 40 stars sit behind the particles; by Day the same post drifts over the light field.
- Show a hostname only for particles near the centre band, at most 8 at once, in `data-name`. Each label sits on its own plate of `field` colour (bake it into the cached texture), so a star never shows through a word.
- Caught particles dissolve over `dur-dissolve` and sound one tone (see Sound).
- Build in Canvas or GLES, not Rive, until a Rive version has been measured.


########## FILE: ./couch-liber8-kit-2026-12-13/components/RetroLauncher/README.md (2026-12-13)

Game Mode: Grown-ups is the console shelf, grown up: carry on, the host's real state, the pad strip, and one pixel icon per system on an iridescent sticker tile.

**You provide:** the system list with a game count each, the last three saves with their times, the streaming host's state and when it was read, the connected pad and its battery, and the 32x32 icons from the RetroIcons group.

- Wrap in `data-theme="retro"` (the id is unchanged; the name is Game Mode: Grown-ups).
- Carry on: three saves, each with its age printed ("saved 3 days ago"). Never "recent" without an age.
- PC streaming tile: the host's state in words ("asleep", or "awake, 14 ms") and the reading's age.
- Pad strip, top right: the controller chip (REMOTE, PAD, PHONE), the pad's name and battery with the reading's age, and hint pills that match the device. No pad: say so and show the remote mapping.
- Shelf: sticker tile 256px, icon at 6x (192px), nearest-neighbour, centred. The sticker may tilt up to 1.2 degrees. The icon never rotates and is never smoothed.
- Each system carries "runs well", "struggles" or "unmeasured". Only a measurement changes it.
- Focus: ring, scale 1.08, bloom sprite. The focused system's full name shows once above the shelf in `retro-title`.
- Type: the wordmark in `retro-display` is the only pixel type. System tags and counts are `retro-label`, titles `retro-title`, all Atkinson. See Game mode type.
- Hide shelves with no games by default. Under "All systems" show the icon at `ghost` opacity and the label "No games".
- Your own dumps only: no source links, no store.


########## FILE: ./couch-liber8-kit-2026-12-13/components/SkyPath/README.md (2026-12-13)

SkyPath draws HOME's sky: the sun, which is the circle creature, on its real arc with calendar symbols riding it; the moon and stars at night.

**You provide:** the town's latitude and longitude (set by hand, default Bristol), the date and time, today's calendar events as a time plus a symbol, and the focused tile.

- Day (`data-theme="day"`): a dotted line along the sun's real path for the date, and the sun at its place on it. "up" and "down" times are printed below the horizon in `data-age`.
- **The sun is the circle creature.** Its eyes look at the focused tile (`guide` class, `--lx` / `--ly`).
- Calendar: a symbol in a 56px disc at its time on the arc. No titles on screen; OK on a symbol shows its title.
- Night (`data-theme="home"`): the moon with its phase and **no eyes** (the orb is asleep), and at most 40 stars twinkling between two alpha frames over `dur-twinkle`. A mark on the horizon shows where the sun comes up, with the time.
- Order, back to front: stars, the land, the arc and symbols, the sun or moon.
- Follow the sun by default; Settings can pin Day or Night. The swap is one `dur-screen` cross-fade.
- Everything is a flat shape or a sprite. Nothing is blurred. No text is drawn on the sky or the land.
- The sums run on the stick. No GPS, no network lookup.
- VoiceView: one element. "Sun down at 16:04. Three things today."
- The moon's position is an approximation; use a proper ephemeris in the app if it matters. Unmeasured on the stick.


########## FILE: ./couch-liber8-kit-2026-12-13/components/SoundPalette/README.md (2026-12-13)

SoundPalette plays the sound palette: D major pentatonic, one note per button.

**You provide:** the event and, for a caught call, the hostname.

- Navigation peaks at -12 dBFS, caught calls at -18 dBFS, KIDS a further -6 dB.
- Stay above 250 Hz. Caught tone is picked by a hash of the hostname, so a host always sounds the same.
- Caught calls snap to a 250ms grid, 3 per second at most; the rest dissolve silently.
- Preview uses Web Audio. The shipped files are short pre-rendered OGG played from a SoundPool.


########## FILE: ./couch-liber8-kit-2026-12-13/components/VoiceOrb/README.md (2026-12-13)

The voice orb has six states, each with its own colour, motion and a caption in words.

**You provide:** the state, and the mic level if available.

- Idle is docked at 160px top right. The overlay is a 960x580 panel with a 240px orb and a `body-lg` caption.
- Never show colour alone: every state has a caption. Failed and offline never animate beyond the single nudge.
- Offline is a hollow dashed ring. Mic refused is a slashed ring with the word "off".
- Nothing flashes faster than 3 times a second.
- Rive inputs when rebuilt: Number `state` 0 to 5, Number `level` 0 to 100, Boolean `calm`, Trigger `shimmer` (one sweep on state change).


########## FILE: ./couch-liber8-kit-2026-12-13/game-modes.md (2026-12-13)

# Game modes

Two of them. They are the only place pixel type lives (Game mode type), and the only place iridescence sits at rest.

| | Game Mode: Kids | Game Mode: Grown-ups |
|---|---|---|
| Theme | `data-theme="arcade"` | `data-theme="retro"` |
| Feel | brighter, bigger pixels, playful | deeper, finer, restrained |
| Icons | 8x = 256px | 6x = 192px |
| Wordmark | `arcade-display` 110px | `retro-display` 88px |
| Shine | iridescent stickers, a sheen and a pixel glint on focus | the same, on smaller stickers (see Shine) |
| The cast | the players and the guides | absent from the shelf |

## Game Mode: Kids

- **In:** the Games target on KIDS. **Out:** Back, to KIDS. Leaving KIDS itself is still the hidden long-press.
- **1. "Who's playing?"** The four cast creatures are the players. Pick a buddy. A second pad joining adds a second buddy.
- **The buddy** sits bottom-left, looks at the focused game, hops when focus moves and pops when a game starts.
- **2. Three cartridges across:** 400px targets, `space-7` gaps, pixel icons at 8x, the label in `kid-label` (Atkinson).
- **Time is drawn and said.** A grown-up sets a play window. One block = 5 minutes, and the words say it too: "20 minutes left".
- **At 5 minutes** the buddy yawns and a "Last go" banner shows.
- **At 0** the launcher stops offering games. Whether it can interrupt a running game on Fire OS is unmeasured (flag 17), so nothing here promises it.
- **No scores, streaks, loot or rewards for playing longer.** Nothing counts up.
- **Shimmer is generous:** on focus the iridescent sweep crosses the whole sticker once (`dur-shimmer`). A pre-baked sprite with a UV scroll, no shader.

## Game Mode: Grown-ups

- **The shelf:** one pixel icon per system at 6x on an iridescent sticker tile. All 21 systems in the pack, six in view; the shelf slides to keep the focus in view and the next one peeks.
- **Carry on:** the last three games, each with its save's age printed ("saved 3 days ago"). Never the word "recent" without an age.
- **PC streaming tile:** says the host's real state in words: "asleep", or "awake, 14 ms, measured 12 s ago".
- **Pad strip:** which pad is connected and its battery, with the reading's age. No pad: it says so and shows the remote mapping.
- **An honest label on every system:** "runs well", "struggles" or "unmeasured". Only a measurement changes it. Until one exists, every system says "unmeasured".
- **Shiny, by request (2 Dec):** iridescent stickers at rest, a sheen and a pixel glint when focus lands, a glint that wanders the shelf while it waits. Levels and trims are in Shine. An optional pre-baked scanline tile at 8% (a sprite, not a shader).
- **Titles and tags are Atkinson.** The focused system's name is `retro-title`; system tags and counts are `retro-label`. Pixel type is the wordmark.
- **Your own dumps only.** No source links, no store.

## What both share

- One focus model (Input). A pad is first-class; the remote does everything a pad does.
- The sound palette, unchanged: one pentatonic note per button.
- Empty shelves hide by default. "No games found :(" is the empty state.
- Samples: every count, save age and reading in the previews is a sample. Replace them before anyone trusts a screenshot.


########## FILE: ./couch-liber8-kit-2026-12-13/input.md (2026-12-13)

# Input

One focus model for three controllers. liber8 never needs to know which one is talking, except to draw the right button names.

## The rule

Everything moves by D-pad focus. Every controller is turned into the same six actions: **up, down, left, right, select, back**, plus **menu**. Nothing in liber8 needs a pointer, a stick, a long text or a voice.

## Alexa Voice Remote Pro

- Sends key events only, never motion events: D-pad, select, back, menu, play/pause, rewind, fast-forward.
- **Home, volume, power and the app buttons belong to Fire OS.** liber8 cannot read them.
- **Buttons 1 and 2:** cannot open a sideloaded app directly. With an opener app from the Amazon store, button 1 can open liber8. Use that as the "go to liber8" key.
- **Mic button:** Alexa owns it. liber8's voice (the front door) needs its own trigger: hold select for 1 s on the door.

## Switch Pro controller (and other Bluetooth pads)

- Buttons send key events; sticks and some D-pads send motion events (`AXIS_HAT_X/Y`, `AXIS_X/Y`). liber8 handles both: hat and stick become D-pad steps.
- Stick: deadzone 0.5, first repeat at 400ms, then every 140ms (`dur-focus-move`), so held movement matches a held D-pad.
- **Confirm = the bottom face button, back = the right one**, by position, not by printed letter. Nintendo prints A and B the other way round; a setting swaps them.
- **Pairing is untested on your stick.** If it will not pair, use a pad with an Android mode.

## iPhone (Fire TV app, same Wi-Fi)

- The official Amazon Fire TV app sends the same keys as the remote, so it already works with liber8.
- Its keyboard types into standard Android text fields only. liber8's search must be a real text field, not a drawn keyboard.
- Needs a router that passes multicast. If it can't find the stick, that is usually why.
- **Later, maybe:** a liber8 page on the LAN (pairing code on the telly, LAN only, nothing on the internet) for things the Fire TV app can't do. Not needed to start.

## Showing which one is talking

A small chip at top right names the last controller used, in `label`: "REMOTE", "PAD", "PHONE". Hint pills follow it: "OK  open" on the remote, "A  open" on a pad. It changes on the first press from a new device, never on a timer.

## KIDS

- All three controllers drive KIDS the same way.
- Exit is never voice. It is a hidden long-press, with no PIN (your handover v2).
- No keyboard, so the phone's typing does nothing there.

## Game modes

- A pad is the first-class controller; the remote still works for everything.
- Game Mode: Kids: a second pad joining adds a second buddy. Nothing else changes.
- Game Mode: Grown-ups: the pad strip names the connected pad and its battery, with the reading's age. No pad: it says so and shows the remote mapping.


########## FILE: ./couch-liber8-kit-2026-12-13/long-passages.md (2026-12-13)

# Long passages

Until now the launcher used one-second gestures. These are long stretches of Laurie's own choreography, baked out of her Lottie files and played on the launcher's own cast.

## The four passages

| id | Name | Source file | Frames (24fps) | Length | What happens |
|---|---|---|---|---|---|
| `leapfrog` | Leapfrog | Teachers_Masthead_v5.json | 108 to 340 | 9.7 s | The triangle winds up and somersaults (one full turn, 1.7 body-heights up). The circle ducks, then answers with a jump (0.8). The leaf turns to watch. The square leans in. |
| `standing` | Standing about | Teachers_Masthead_v5.json | 384 to 864 | 20.0 s | All four shift their weight, sway a few degrees and blink, each on its own clock. |
| `watch` | Keeping watch | Kids_Masthead_v4.json | 456 to 936 | 20.0 s | Nobody moves. Eyes wander, catch each other and blink. |
| `bounce` | Bounce and lean | Parents_Masthead_v5.json | 144 to 344 | 8.3 s | The circle bounces on the spot (0.3) and looks across. The square tips 12 degrees towards it and settles. Circle and square only. |

## Where they play

| Screen | Order | Who |
|---|---|---|
| Front door | leapfrog, watch, standing | Square, leaf, triangle; the Guest outline dances the circle's part; the sun borrows the circle's eyes only |
| Game Mode: Kids, "Who's playing?" | leapfrog, bounce, watch | All four |
| Kids | standing, watch | The line-up of four (calm passages only: the jumps would reach the labels) |
| Game Mode: Kids shelf | standing, watch | The one buddy |
| HOME, Game Mode: Grown-ups | none | |

## Rules

- **They wait.** A passage starts only after 4 s with no input. Then 6 s of rest, then the next. At most three in a row, then everything settles and nothing is drawn until somebody presses something.
- **Input always wins.** Any press hands the eyes back at once and brings the bodies home inside 250ms (measured: gone within 290ms including the test's own wait). A press never waits for a passage. A somersault cut short finishes the short way round.
- **Calm turns them off.** So does the system's reduced-motion setting (that path is written, not exercised in the tests).
- **The one-second gestures stay** for direct feedback: hop, pop, excite, eyes to the focus.
- **Nobody covers text or the focus mark or leaves the safe area.** Checked pose by pose, see below.
- **A floor.** Her comps have no floor; the launcher does. Nobody sinks more than 6 units (4px on a 200px creature) below their own feet.
- Eyes stay navy. No new colours. Transform only.

## How it was baked

1. Bake: lottie-web renders the file in headless Chrome (SVG renderer); for every frame it reads each layer's matrix in comp space and its local bounding box. No hand-copied keys.
2. Derive: per creature, per frame: centre, turn, scale, shadow scale, where the eyes sit on the face, how open they are. Lengths are in units of the square's side (237), so they scale to any size.
3. Cut and thin: cuts the passages, makes every value relative to the pose at the passage's first frame, then drops every sample a straight line already explains (tolerance under 1px, 0.4 degrees). The result is one small tracks file.
4. Contact sheets were made: the contact sheets the passages were chosen from.

The launcher gets motion only: time, travel, turn, shadow, eyes. None of her artwork and no Lottie player is in it.

## Size

- Tracks file: 14.7 KB for 58 seconds of motion (three passages for four creatures, one for two).
- Player and hooks: 8.3 KB added to the prototype. Total added: about 23 KB.

## Checked

- Pose scan: 2,497 poses (every passage on every screen that plays it, 12 a second, plus the door at midsummer and at night, and Kids with the lead at the far left). Against the shapes' real outlines: 0 px outside the safe area, 0 px over any text, 0 px over the focus ring, 0 px of one creature over another. On the door and the pick screen the focus mark is the pill round the name; the scan counts the name's box, and the floor rule leaves 20px clear above the pill's outline.
- Real-time test: starts after 4 s idle; moves in real time; a key press mid-somersault ends it with no transform left; three play, then it settles; Calm stops it; HOME never plays one. No console errors.
- Looked at mid-passage screenshots on the door (day and night), the pick screen and Kids.

## Not carried over, and why

- **The circle's roll.** In her file its eyes orbit off the face behind a matte. Here they close as they reach the edge instead.
- **Eye shapes beyond a blink** (the squint lines, the tilt) and the leaf's own outline change.
- **Tumble in and build the tower, Into the slots** (Kids masthead, 0 to 18 s) and **The triangle takes the stairs** (Kids steps): each travels three to five body-heights to particular places. There is no room for that on a telly screen full of labels. They need their own scene.
- Her Teachers triangle is drawn 18% larger than the launcher's; travel is measured against the square, so the launcher's triangle jumps the same distance, not 18% further.

## Not verified

- Cost on the stick. This is a browser prototype; on the stick these would be Rive timelines. Unmeasured.
- How a 10-second passage reads from the couch.
- Ownership: the source files sit in a folder that looks like a client job (`2026-TTGI`, also under `WaterMelon_Laurie/26051_Carina_TTGI_Laurie`). Laurie should confirm the choreography is hers to reuse before this is shown or published.


########## FILE: ./couch-liber8-kit-2026-12-13/motion-language.md (2026-12-13)

# Motion language

Measured from your five Lottie files (Kids masthead, Kids steps, Parents, Teachers, logo), not guessed. Your files run at 24fps; liber8 runs Rive at 30fps, and Rive is time-based, so the durations carry over.

## What your files actually do

- **Two units of time.** Authored keys cluster at 10 frames (417ms, `dur-beat`) and 6 frames (250ms, `dur-snap`).
- **One signature curve.** `cubic-bezier(0.7, 0, 0.3, 1)` (`ease-snap`) on the bobs, nods and hops; `0.75, 0, 0.25, 1` (`ease-pop`) on pops and presses; AE easy ease (`ease-easy`) on scale settles.
- **Baked plugin motion.** Wiggle, excite and jump were baked frame by frame (one layer has 336 one-frame keys). Rive rebuilds each as a few keys plus a state machine, which is lighter.

## The seven gestures

Amounts are relative to the creature's height so they scale with the artboard.

| Gesture | From your file | Keys | Use in liber8 |
|---|---|---|---|
| **press** | Square_Slot: 100 → 96 → 100 | down 96% in `dur-press` 90ms (`ease-exit`), back in `dur-beat` (`ease-pop`) | Select on anything the cast stands for. Your down-stroke was 250ms; a remote press must answer inside 100ms, so the down is faster and your curve lives in the release. |
| **pop** | grey shapes: 100 → 131 → 94.5 → 100 | `dur-beat` up, `dur-snap` under, `dur-beat` settle, `ease-pop` | Something arrives: a profile at the front door, a newly caught call's creature. Never for focus (too big). |
| **excite** | Excite - Scale: +9% kick, decaying | +9% over 3 frames, damped over ~600ms | Focus lands on a cast tile. HOME +4%, KIDS +9%. |
| **hop** | Circle jump: up 8.5% of height, down 7% below rest | rise `dur-beat` ease-out, fall `dur-snap` ease-in, settle 450ms `ease-easy`; ground 100 → 79 → 155 → 100% | Success the honest way: a creature hops once when something really happened (call caught, game launched). |
| **bob** | Square dance: ±9% of height, ±4 to 7°, 417ms each | 4 beats of `dur-beat`, `ease-snap` | Orb speaking: one bob per spoken phrase, not looping. |
| **wiggle** | rotation ±3 to 7°, position ±4% | `dur-wiggle` swings, near-linear | Idle only, and only on screens with nothing else moving. Off under calm. |
| **trace** | grey shapes travel a drawn path | the shape follows a path; the path draws itself | The front door and the once-only reveal. |

The **burst** effect in your Parents file is not carried over: the Night Post dust already does that job, cheaper.

## Orb states as gestures

| Orb state | Eyes | Motion |
|---|---|---|
| idle | open | wiggle, slow |
| listening | look up | still, ground ellipse breathes with `level` |
| thinking | look side to side | small wiggle, 2x speed |
| speaking | open | bob per phrase |
| failed | crossed | one press, then still |
| offline | closed | no motion |

## Conditional easing

The rule your files follow: **the easing depends on what the thing is doing when the key lands, not on which property is keyed.**

| Situation | Curve | Duration |
|---|---|---|
| Rising (against gravity) | ease-out (`ease-settle`) | `dur-beat` 417ms |
| Falling (with gravity) | ease-in (`ease-exit`) | `dur-snap` 250ms. Shorter, because falling speeds up. |
| Landing | squash, then settle on `ease-easy` | about 450ms |
| Bounce | each rebound reaches about 30% of the last height | stop after two |
| Sideways, no gravity (the focus ring, the land's shapes, a creature sliding along) | `ease-snap` | grows with the square root of distance: four times as far takes twice as long. Clamped 140 to 417ms. |

- **Never restart from rest.** Anything still moving when a new command arrives keeps its speed and bends toward the new target.
- **The focus ring uses the sideways rule.** One tile step is `dur-focus-move` 140ms; a jump across the row is longer, up to `dur-beat`.
- **A hop is three situations in a row:** rise, fall, land. That is why one gesture has three curves.
- The 0.3 bounce and the square-root rule are read from the motion arcs in your files; the clamp values are mine, so the D-pad never waits.

## Guides (KIDS and Game Mode: Kids)

- Eyes look at the focused target: the pupils shift up to 9px toward it, in `dur-press`.
- The lead creature travels under the target on the sideways rule, with one hop (half height on KIDS).
- One hop per move. Under calm: eyes only.

## Budget

- At most 2 creatures animating at once on HOME, 4 on KIDS, Game Mode: Kids and the front door.
- Gestures never loop except wiggle, and wiggle stops after 20 s with no input.
- Everything settles, so Rive stops drawing.
- Under calm: no wiggle, no bob, no hop; pop and press shrink to half amplitude.


########## FILE: ./couch-liber8-kit-2026-12-13/motion.md (2026-12-13)

# Motion

Targets for 4x Cortex-A55 and the GE9215 at 650 MHz. **All numbers are starting budgets, not measurements.** Measure on the stick: `adb shell dumpsys gfxinfo <package> framestats` for UI frames, and compare a build with the field off.

## Budget

| What | Number |
|---|---|
| Render size | 1920x1080 fixed (`SurfaceHolder.setFixedSize`), upscaled by the system on a 4K telly |
| UI frame rate | 60 fps while focus moves; may drop to 30 when still |
| Ambient field | 30 fps cap, 64 particles max, 1 atlas, 1 draw call |
| Labels on screen | 8 max, from a cache of 24 pre-rendered hostname textures (no text drawing per frame) |
| Full-screen blur / shader bloom | none |
| Texture memory | one 2048x2048 atlas max for the field; sprites pre-baked |

## Focus

| Moment | Duration | Easing | What moves |
|---|---|---|---|
| Ring moves to the next tile | `dur-focus-move` 140ms | `ease-snap` | The ring sprite slides. D-pad repeat must never queue: retarget mid-flight and keep the ring's speed. |
| Ring jumps further | 140ms x the square root of (distance / one tile step), capped at `dur-beat` 417ms | `ease-snap` | A move four times as far takes twice as long. See Motion language, conditional easing. |
| Tile grows | `dur-bloom-in` 200ms | `ease-settle` | Scale 1 to 1.08, tile only (labels stay at their size). |
| Tile shrinks / ring fades | `dur-bloom-out` 120ms | `ease-exit` | Scale back, bloom fades. |
| Select | `dur-press` 90ms | `ease-standard` | Scale 1.08 to 1.02 and back. |

The game modes add a pre-baked radial bloom (alpha 0 to 0.6). No blur.

## Shimmer (iridescence in motion)

Iridescence appears only while something moves, so HOME stays honest at rest. One pre-baked edge sprite, scrolled. No shader.

| Where | What shimmers | Duration | Opacity |
|---|---|---|---|
| Focus arrives | A 6px iridescent sweep runs once around the tile's edge, under the ring | `dur-shimmer` 500ms, `ease-settle` | `shimmer` 0.85 |
| Caught call | The six dust motes take the four `iri-*` colours in turn | `dur-dissolve` 900ms | `particle` 0.9 |
| State change | One sweep across the orb ring | `dur-shimmer` 500ms | `shimmer` |
| Rain wipe | Letters pick up `iri-*` as the front passes | `dur-rain-wipe` | |
| Game Mode: Kids focus | The sweep crosses the whole cartridge sticker once (pre-baked sprite, UV scroll) | `dur-shimmer` 500ms | `shimmer` |

Rules: edge and dust only, never behind text (text stays at 7:1 while it plays). One sweep per move, never loops. Stills under Calm. A held D-pad restarts it on every third tile at most, so nothing flashes faster than 3 times a second. Cost: one 320x180 edge sprite, a UV scroll, one extra quad per focused tile. Unmeasured.

## Surfaces and overlay

- Surface to surface: `dur-screen` 280ms, cross-fade plus 24px slide, `ease-settle`.
- Voice overlay: in `dur-overlay-in` 220ms, out `dur-overlay-out` 160ms. Field dims to `field-dim` 0.55.
- KIDS: every transition `dur-kid` 600ms, `ease-standard`, scale never above 1.05, no bounce, no flashing.

## Sky and ambient

| What | Number |
|---|---|
| Day to Night | One `dur-screen` cross-fade at local sunset and sunrise. Never mid-press. |
| Stars | At most 40, two alpha frames each, `dur-twinkle` 2400ms, staggered. Sprites. Off under Calm. |
| Sun and moon | The sun is the circle creature, the moon one flat shape; moved once a minute. No glow shader. |
| The land (AppAmbient) | Starts after focus rests `dur-ambient-rest` 180ms. Four flat shapes; each takes 9 x the square root of its distance in px, clamped 140 to 417ms, `ease-snap`, 60ms apart. Transform and colour only. |

All unmeasured on the stick. Nothing here sits behind text.

## The Night Post

- Particles enter from the right and drift left at 40 to 90 px/s (`dur-drift` 28000ms is the median full crossing), `ease-linear`.
- Size 14 to 28px by payload size on a log scale.
- Caught: the particle stops, splits into 6 dust motes and fades over `dur-dissolve` 900ms. One tone (Sound).
- Rain wipe: once per install, `dur-rain-wipe` 1400ms, 40 columns, letters from blocked hostnames.
- Reduced motion ("Calm" in Settings): the field freezes to a still frame, particles update once a minute.

## Orb

| State | Motion |
|---|---|
| idle | Breath: scale 1 to 1.04 over `dur-orb-breath` 3200ms |
| listening | Radius follows mic level, smoothed 80ms. If the mic level is not available, a slow fixed pulse instead. |
| thinking | Three satellites orbit, one turn per `dur-orb-think-turn` 1400ms |
| speaking | Pulse every `dur-orb-speak-beat` 420ms. Fixed rhythm, not synced to the audio. |
| failed | One 240ms sideways nudge (8px), then still, with words |
| offline | Hollow dashed ring. No motion. |

Nothing flashes faster than 3 times a second.


########## FILE: ./couch-liber8-kit-2026-12-13/retro-type.md (2026-12-13)

# Game mode type

**Pixel type lives in the two game modes and nowhere else.** Everywhere else, and for everything that is read rather than recognised, the voice is Atkinson Hyperlegible Next.

## The rule

- Pixelify Sans (`retro`) and Micro 5 (`tag`) appear only under `data-theme="arcade"` (Game Mode: Kids) and `data-theme="retro"` (Game Mode: Grown-ups).
- Even there, only two jobs: the mode wordmark and big numerals (digits only).
- Game titles, system tags, labels, hints, counts and sentences are Atkinson. A title is read, so it is never pixel type.
- **System tags failed the check.** Rendered at 66px on 2 Dec: in Micro 5 the N reads as Π and the C as a bracket; in both faces 0 and O are the same shape, and in Pixelify C and O are close. NES, N64, GBC and NGPC are all made of those letters, so tags moved to Atkinson Bold.
- Whole-pixel sizes only: both faces sit on an 11-unit grid, so sizes are multiples of 11px.
- Never under 66px (6px font pixels).
- **Look before it ships.** Every pixel title is checked in a render for clipping and for `I` / `l` / `1` and `0` / `O` being told apart. Both faces failed that test in running text, which is why they lost every title. The two wordmarks ("GAME MODE") passed: no clipping, and none of the confusable pairs appear in them.

## Sizes

| Style | Face | Size | Font pixel | Use |
|---|---|---|---|---|
| `arcade-display` | Pixelify Sans Bold | 110px | 10px | "GAME MODE" on Game Mode: Kids |
| `retro-display` | Pixelify Sans Bold | 88px | 8px | "GAME MODE" on Game Mode: Grown-ups |
| `retro-tag` | Micro 5 | 66px | 6px | big numerals only: 12, 20 |
| `retro-title` | Atkinson Bold | 56px | n/a | the focused system or game title |
| `retro-label` | Atkinson Bold | 40px | n/a | system tags, counts and labels under tiles |

The 4K upscale is the system's, so check sharpness on the telly (flag 5).

## Everything else: the Transport direction

- Headlines are heading for Transport (Kinneir and Calvert, the UK road-sign alphabet), which was drawn to be read at distance and at speed.
- The slot is reserved; the file is not shipped. Atkinson Hyperlegible Next Bold stands in.
- Do not add a Transport name to any font stack until the file is in `fonts/` (flag 18).

## The faces

Both pixel faces are SIL Open Font License, subset to Latin (6 to 8 KB each). Licences are in `licences/`.

## Also tried

| Face | Verdict |
|---|---|
| Jersey 15 | Most readable at 3 m; sporty. The fallback if Pixelify tires you. |
| Handjet | Truly variable pixel font (dot shape and grid axes). Thin at TV distance; keep for posters. |
| Jacquard 12 | Pixel blackletter. Gorgeous, too hard to read for UI. |
| Silkscreen | Caps only and wide. |
| Press Start 2P, Sixtyfour, Workbench, Doto, Bytesized | Monospaced: ruled out by your ask for variable width. |


########## FILE: ./couch-liber8-kit-2026-12-13/rive.md (2026-12-13)

# Rive map

You said this gets rebuilt in Rive. Build these artboards with these state machine inputs so the app code never changes when the art does. Token names match, so copy hex values across by name.

| Artboard | Size | State machine | Inputs | Notes |
|---|---|---|---|---|
| Orb | 512x512 | `voice` | Number `state` (0 idle, 1 listening, 2 thinking, 3 speaking, 4 failed, 5 offline); Number `level` 0 to 100; Boolean `calm`; Trigger `shimmer` | Build this first. It is small, so it is the best first measurement of Rive on the GE9215. |
| Tile | 320x180 | `focus` | Boolean `focused`; Boolean `pressed`; Boolean `stale`; Trigger `shimmer` | Same machine skins every surface by theme. |
| Sticker | 256x256 | `sticker` | Boolean `focused`; Number `variant` 0 to 2 | Replaces the pre-baked sticker and bloom. |
| Creature | 400x400 | `mood` | Number `mood` (0 idle, 1 sorting, 2 pleased) | KIDS. One per creature. |
| Guide | 400x400 | `guide` | Number `lookX` -100 to 100; Trigger `hop`; Trigger `pop`; Trigger `yawn` | KIDS and Game Mode: Kids: the creature that looks at the focused target and hops under it. |
| Skin | 320x180 | `skin` | Number `skin` 0 to 3 | Swap the icon image at runtime; check it supports your pack. |

| Cast | 400x400 each | `cast` | Number `who` (0 circle, 1 square, 2 tri, 3 leaf); Number `eyes` (0 open, 1 look, 2 closed, 3 crossed); Triggers `pop`, `hop`, `excite`, `bob`, `press`; Boolean `idle`; Boolean `calm` | One artboard, four shapes. Gestures in Motion language. The Orb can be the circle with `voice` driving `eyes`. |

**Rive only, and light.** Your Lotties are references, not imports. Rive's own advice is to build from scratch rather than import Lottie. Light means:
- [ ] Flat fills only: no blend modes, no feathering, no clipping on the main artboard.
- [ ] Few vertices: the cast is four primitives plus two ellipses each.
- [ ] One state machine per artboard, idle settles so the runtime stops drawing.
- [ ] Pause off-screen and under `calm`.
- [ ] Export only the artboards in use; embed only the glyphs you use if any text lives in Rive.

**Order of work**
1. [ ] Build the Orb (the circle creature). Run it on the stick. Read `adb shell dumpsys gfxinfo <package> framestats`.
2. [ ] Only if frame times are fine, build Cast, then Tile, then Sticker.
3. [ ] Keep the Night Post in Canvas or GLES until a Rive version is measured against it.
4. [ ] Test pixel-sharp icons in Rive (flag 6).

## The Rive "GPU console": what it is

Two different things, both worth knowing.
- **Debug Panel → Console** (in the editor). Shows script `print()` output, runtime errors and State Machine activity. Use it to watch your inputs fire while you build the Cast. It is an editor tool; it does not measure the stick.
- **GPU Canvas** (Scripting). Write WGSL shaders that run on the GPU and draw into a Rive file, with runtime support including Android. This is the only route to a live iridescent shader inside Rive. It is rung 2 or 3 of the ladder: test on a small quad first, and measure.

**What measures the stick:** `gfxinfo framestats` (p95 frame under 33 ms at 30 fps), not the editor. Rive on Android uses the Rive Renderer on GLES (Vulkan where supported) and falls back to Android Canvas if that fails, so log which one you got on first run.


########## FILE: ./couch-liber8-kit-2026-12-13/shine.md (2026-12-13)

# Shine

Laurie, 2 Dec: "iridescence shimmers and spotlights on all prototype now and trim back for the firestick later." So the prototype is generous on purpose, and every effect below is tagged with the level that keeps it. The prototype's bar has a **Shine** button that steps through the three levels.

## The three levels

| Level | What it is for | What it keeps |
|---|---|---|
| **Full** | The browser prototype, demos, the deck. | Everything below. |
| **Stick-safe** | The first build on the Fire TV Stick. | Only sprites, UV scrolls and one-shot sweeps: rung 1 of the GPU ladder. |
| **Off** | Calm households, and the fallback if frame times fail. | Flat tiles, the solid focus ring, nothing else. |

Nothing here has been measured on the stick. "Stick-safe" is the design's best guess from the ladder, not a result.

## Every effect, and where it is trimmed

| Effect | Where | Full | Stick-safe | How it is built |
|---|---|---|---|---|
| Iridescent stickers | Both game modes | yes | yes | The four `iri-*` stops as one pre-baked band. At rest it is still. |
| Sticker drift | The focused sticker | yes | yes | The band slides once across the sticker (a UV scroll), 2.4 s, then stops. |
| Sheen | Whatever takes focus: stickers, home tiles, Kids targets, Carry on cards | yes | yes | One bar crosses once, about half a second. |
| Pixel glint | The controller itself | yes | yes | A diagonal band, white then mint then pink, cut to the icon's own outline and moved in whole art pixels. A second small sprite per icon. |
| Pad bob | The focused controller | yes | yes | Two frames, one art pixel up and back, twice. Never smoothed. |
| Shelf sparkle | Game shelves while idle | yes | yes | One glint at a time wanders the visible stickers. Six, then the shelf is still until the next press. |
| Wordmark glint | GAME MODE, as the screen opens | yes | yes | One pass of three flat stripes, then plain ink again. |
| Land sheen | Home, as the land rearranges | yes | yes | A sheen crosses each shape once as it settles. |
| Spotlight | Every screen, behind the focus | yes | **no** | A soft pool of light that travels with the focus. A large soft alpha quad: the dear thing on this GPU. |
| Ring glow | Every screen | yes | **no** | Outside the solid ring, a glow turns through the four stops. A blurred shadow, and it loops. |
| Sun corona | Home and front door by day | yes | **no** | A thin iridescent ring turning slowly round the sun. It loops. |
| Moon halo, coloured stars | Night | yes | **no** | A ring that changes stop; some stars take the four stops. |

## Rules that hold at every level

- **The focus ring stays solid.** The gap of field colour and the solid band never animate; glow only ever sits outside them.
- **The spotlight lives behind everything**: behind the land, the sky and every word. It never sits on top of text.
- **Text contrast on the spotlight's brightest point** (computed, not eyeballed): main text 7.6:1 or better, secondary text 5.5:1 or better, in every theme. The stale-data grey would fall to 3.9:1 there, so stale readings are not placed under the focus.
- **Pixel art stays on its grid.** Glints and bobs move in whole art pixels (6px at 6x, 8px at 8x).
- **Input always wins, Calm wins over shine.** Calm stops every loop and every sweep. The system's reduced-motion setting does the same.
- **Honest still.** Shine is decoration. No reading, state or label is carried by a shimmer.

## What this replaces

- "Iridescence never sits behind text" and "restrained on the grown-ups' shelf" were the rules until 2 Dec. They remain the rule for **Stick-safe**; **Full** relaxes them as above.
- The sticker gradient is not the blurred colour wash that was torn out of version 1: it is a hard-edged band on a small tile, and it only slides.


########## FILE: ./couch-liber8-kit-2026-12-13/sky.md (2026-12-13)

# Sky

HOME's field is a sky over a horizon. It is the same surface by day (`data-theme="day"`) and by night (`data-theme="home"`).

## Day and Night are one surface

- It switches at local sunrise and sunset, worked out on the stick from a town set by hand. Default: Bristol, 51.45 N, 2.59 W.
- No GPS and no network lookup. The sums run on the device (flag 19).
- A manual override lives in Settings: follow the sun, always Day, always Night.
- The switch is one `dur-screen` cross-fade. It never happens mid-press.

## Day

- **The sun is the circle creature,** riding its real arc for the town and the date. The arc is a dotted line from sunrise to sunset: low in December, high in June.
- **Its eyes look at the focused tile.**
- **"up" and "down" times are printed** below the horizon at the ends of the arc, in `data-age` style.
- **Calendar: just symbols.** Each event is a pictogram riding the arc at its time. No titles on a shared telly. OK on a symbol shows its title.
- The cast is a step deeper by Day so every body holds 3:1 on the light field; the eyes stay navy.

## Night

- **The moon, with its real phase.** No eyes: the orb is asleep.
- **At most 40 stars,** behind the land. Each twinkles between two alpha frames over `dur-twinkle`, staggered so they never pulse together. Off under Calm.
- A mark on the horizon shows where the sun will come up, with the time.
- **The cast does not change at Night:** bright bodies, navy eyes, the same as in Kids and the game modes.

## The land: the background answers the focused app (AppAmbient)

- Four flat shapes sit on the horizon behind the sun's arc: a square, a triangle, a quarter-circle and a second square. They are the cast's own silhouettes, without eyes.
- **Each app owns a recipe:** a centre, a width and a height for each shape, plus two tones taken once from its banner at install and cached.
- When focus **rests** on a tile for `dur-ambient-rest` 180ms, the shapes slide and grow to that app's recipe and take its tones.
- The tones are mixed into the field: 42% by day, 34% at night. The land stays quiet.
- **Motion:** each shape's duration grows with the square root of how far it travels (9 x the square root of the distance in px, clamped 140 to 417ms), on `ease-snap`, staggered 60ms. A held D-pad never strobes it. Under Calm it cuts.
- **Transform and colour only.** No blur, no gradient, no shader, no texture.
- **No text is ever drawn on the land.** It lives only above the horizon. The header sits above its tallest point (340px); the tile rows sit below the horizon.
- The first version was two blurred colour washes. In a render they read as stains, and blur is the dear thing on this GPU, so it was torn out (flag 20).

## Order, back to front

1. The field.
2. Stars (night).
3. The land.
4. The arc and the calendar symbols.
5. The sun, or the moon.
6. Everything with words on it.

## Cheap by design

- Flat shapes and sprites. Nothing is blurred. Nothing sits behind text.
- The sun and moon move once a minute, not every frame.
- All of it is unmeasured on the stick. If the field has to shed load, stars go first, then the land holds still.

## What the previews compute

- The sun's place, and rise and set: the NOAA low-accuracy equations. Times are shown in UK local time.
- Moon phase: days since a known new moon, divided by the 29.53-day cycle. Right enough to draw.
- Moon position: an approximation. Use a proper ephemeris in the app if it matters.
- The calendar symbols, app names, tones and recipes in the previews are samples.


########## FILE: ./couch-liber8-kit-2026-12-13/sound.md (2026-12-13)

# Sound

One scale for everything: **D major pentatonic** (D E F# A B). Nothing can clash, so any sequence of presses is a tune.

| Event | Notes | Hz |
|---|---|---|
| D-pad Left | D4 | 293.66 |
| D-pad Down | E4 | 329.63 |
| D-pad Right | F#4 | 369.99 |
| D-pad Up | A4 | 440.00 |
| Select | D5, with D4 under it at -12 dB | 587.33 / 293.66 |
| Back | E4 then D4, 90ms apart (a step down) | 329.63, 293.66 |
| Home | D4 + A4 together (open fifth) | 293.66 + 440.00 |
| Voice start | D4 then A4 (rising) | 293.66, 440.00 |
| Voice end | A4 then D4 (falling) | 440.00, 293.66 |
| Failed | A4 then E4 (fifth down), once | 440.00, 329.63 |
| Caught call | one of B4 D5 E5 F#5 A5 B5, picked by hash of the hostname | 493.88 587.33 659.25 739.99 880.00 987.77 |

## Voice of the tones

- Sine plus a triangle at -12 dB. Attack 5ms, exponential decay (time constant about 180ms), done by 600ms. No reverb.
- Peak level -12 dBFS for navigation, -18 dBFS for caught calls, KIDS a further -6 dB.
- Stay above 250 Hz: TV speakers do not play lower. That is why there is no D3.
- Holding the D-pad: sound the first press, then every 4th repeat, 8 tones per second at most.
- Caught calls snap to a 250ms grid and are capped at 3 per second. The rest still dissolve, silently. A flood becomes a tune, not noise.
- Quiet hours and a master mute live in Settings. KIDS plays 6 dB quieter than the rest.

Build the 16 files yourself (Assets to make). Pre-render to short 48 kHz mono OGG and load them in a `SoundPool` for low latency. Try the palette in SoundPalette.


########## FILE: ./couch-liber8-kit-2026-12-13/states.md (2026-12-13)

# Failure states, drawn honestly

Each says what failed, what still works, and offers one action. All four are drawn in FailureStates.

| State | Headline | Line under it | Action |
|---|---|---|---|
| Offline | No internet. | The stick can't reach the network. Game Mode and Kids still work. Field frozen, last seen N min ago. | Open network settings |
| No games | No games found :( | Add your own dumps to the folder you chose in Settings. | Open settings |
| Mic refused | Microphone is off. | liber8 can't hear you. Nothing was recorded. | Open permissions |
| Voice server asleep | The Shard isn't answering. | Voice needs it. It may be asleep. Last answered N min ago. | Try again |

Rules:
- The orb never fakes a state: offline is a hollow dashed ring, refused-mic is a ring with a slash and the word "off".
- Ages count up live in words. Past 30 minutes they go `ink-stale`.
- Never "Something went wrong". Never an apology.
- If a recovery can't be done from the remote, say so. Do not show a button that does nothing.


########## FILE: ./couch-liber8-kit-2026-12-13/surfaces.md (2026-12-13)

# The surfaces

All wireframes are 1920x1080 and use sample numbers and sample hostnames. Replace them with real data before anyone trusts a screenshot.

## 1. HOME (Day and Night)

One surface, two themes: `data-theme="day"` from sunrise, `data-theme="home"` (Night) from sunset. The Night Post is the wallpaper in both. Five tiles (320x180, 32px gaps) sit in the lower third: Game Mode, Kids, Apps, Network, Voice server. The orb docks top right at 160px. A ticker line under the tiles prints the last caught call and its age. Nothing here may claim a state it has not measured.

- Tile text: `title` plus one honest line in `label` (a count, or an age).
- Every live value prints its age and greys past 30 minutes (LiveStamp).
- Focus: ring plus 1.08 scale. No other chrome.
- The sky: the sun on its real arc by day, the moon and at most 40 stars at night, calendar symbols on the arc (Sky, SkyPath).
- The land answers the focused app (Sky, AppAmbient).

## 2. GAME MODE: GROWN-UPS

`data-theme="retro"`. The console shelf, grown up. See Game modes.

- Systems shelf: one icon per system from the 21-system pack, 6x on a 256px sticker, six per row. Two rows plus a peek of the third so it is clear it scrolls.
- Carry on: the last three games, each with its save's age printed.
- A PC streaming tile that says the host's real state in words.
- A pad strip: which pad, its battery, and the reading's age.
- Focus: ring, scale 1.08, bloom sprite.
- A shelf with no games: hide it by default. Show it under "All systems" with the icon at `ghost` opacity and the label "No games".
- Your own dumps only. No source links, no store, no scraping.

## 3. KIDS mode (for Dill, around 4)

`data-theme="kids"`. A walled garden: allow-list only, no store, no settings, no voice exit.

**Three targets, and resist the pile** (three excellent calm things beat twenty). A grown-up picks which three show, from four:
1. **Games** (opens Game Mode: Kids).
2. **Draw** (one creative thing).
3. **Post sorters** (the kid-safe data toy: little creatures sorting the post into "keep" and "bin"). It is the Night Post for children, framed as helpers, not surveillance. No hostnames on screen.
4. **Sounds and letters** (offline phonics and numbers).

Three 400px targets, 64px gaps, `kid-label` under each, `dur-kid` motion. The cast are the guides: every creature's eyes look at the focused target and the lead creature hops to stand under it, one hop per move.

**Leaving:** a hidden long-press, never voice and no PIN (your handover v2). The sketch is hold Menu for 3 seconds. There is no hint on the child's screen; the key is shown in the grown-up Settings only.

## 4. GAME MODE: KIDS

`data-theme="arcade"`. In from the Games target on KIDS, out with Back to KIDS. See Game modes.

- "Who's playing?": the four cast creatures are the players.
- Three cartridges across (400px targets, 64px gaps), pixel icons at 8x, labels in `kid-label`.
- Play time drawn as blocks (one block = 5 minutes) and printed in words.
- No scores, streaks, loot or rewards for playing longer.

## 5. ICON SWITCHER

A creative toy, not a setting. Pick a skin and every liber8 tile re-skins at once: iridescent, hand-drawn, 1-bit, Dill's crayon set. Skins are packs you draw (six icons each: Game Mode, Kids, Apps, Network, Voice, Settings).

**Honest limit, drawn on the screen:** it re-skins liber8's own grid only. Other launchers' icons and Amazon's Home are not ours, and the screen says so.


########## FILE: ./design-reply-2026-12-12/DESIGN_REPLY_2026-12-12.md (2026-12-12)

# Design reply to the build side, 12 Dec 2026

*From the design chat. Answers the five asks in `HANDOVER_CLAUDE_DESIGN_2026-12-12.md`. Three pictures come with it: `gra-phene shelf after the pass.png`, `gra-phene moon phases.png`, `gra-phene sticker.png`.*

**How far to trust this**

- I read eight of your screenshots from `001-GrapheneCouch/design/` (five from 12 Dec, three older). Read only; I changed nothing in that folder.
- Colours are sampled from those screenshots and match `SKETCHPAD_BRIEF_v2`. Contrast figures are computed (WCAG formula).
- The three pictures are drawn with browser canvas calls only: flat fills, arcs, rounded rectangles, text in Roboto. No gradient, blur or image. They are a browser, not the stick.
- The Java in section 2 is translated from the canvas code I tested. It has not been compiled or run.

---

## 1. Tokens at 1080p

Almost all of this is what you already hardcode. I have named it, checked it, and changed three things (marked NEW).

### Colour

```java
// field and ink
static final int FIELD   = 0xFF0A0D12;
static final int PANEL   = 0xFF121722;  // tile at rest
static final int PANEL_2 = 0xFF1C2433;  // tile focused, moon's dark side
static final int INK     = 0xFFEEF1F6;
static final int MUTED   = 0xFFAEB8C9;  // labels, readings, "not installed"
static final int LINE    = 0xFF5D6B85;  // 2 px borders, sky line, clouds
static final int NAVY    = 0xFF0F173E;  // eyes on a lit shape, text on a pale pill
static final int SUN     = 0xFFF27332;
static final int MOON    = 0xFFFFD166;

// people: lit, pale
static final int DILLIAN = 0xFFFFB900, DILLIAN_PALE = 0xFFFFE999;  // triangle
static final int LEILANI = 0xFFEE5A22, LEILANI_PALE = 0xFFFCE3D6;  // circle
static final int SAM     = 0xFFAAEA49, SAM_PALE     = 0xFFDCF7B1;  // square
static final int LOL     = 0xFF2A85FF, LOL_PALE     = 0xFFD2E3FD;  // quarter-circle
```

Computed contrast:

| Pair | Ratio | Passes 7:1 |
|---|---|---|
| INK on FIELD / PANEL / PANEL_2 | 17.2 / 15.8 / 13.7 | yes |
| MUTED on FIELD / PANEL | 9.7 / 9.0 | yes |
| NAVY on each pale pill | 13.3 to 14.8 | yes |
| LINE on FIELD | 3.6 | no; lines only, never text |
| DILLIAN, SAM ring on FIELD | 11.3, 13.5 | yes |
| LEILANI, LOL ring on FIELD | 5.7, 5.5 | no; fine for a ring or shape (needs 3), **never use these two as text colours** |
| NAVY eyes on LEILANI, LOL | 5.0, 4.9 | shapes, fine |

### Type (the stick's built-in face)

```java
static final int T_CLOCK = 160;  // login clock, regular
static final int T_TITLE = 44;   // shelf clock, regular
static final int T_TILE  = 36;   // tile names, people's names, bold
static final int T_TEXT  = 28;   // readings and status lines, regular
static final int T_LABEL = 28;   // row labels: bold, capitals, +2 px tracking
```

Four sizes. Nothing under 28. (Your floor is 26; I see no use for 26 on these screens.)

### Grid and shape

```java
static final int SAFE_X = 96, SAFE_Y = 54;        // content 96..1824, 54..1026
static final int TILE_W = 320, TILE_H = 180, GAP = 32;   // 5 columns = 1728 exactly
static final int PAD = 24;                        // inside a tile
static final int RADIUS = 8;                      // NEW: was about 16
static final int BORDER = 2;
static final int RING_W = 6, RING_OUT = 9, RING_RADIUS = 17;  // ring rect = tile grown by 9
static final int ROW_LABEL_Y = 186;               // baseline
static final int ROW_1_Y = 226, ROW_PITCH = 304;
static final int STATUS_Y = 1000;                 // NEW: one baseline for every reading
```

Everything sits on multiples of 8 except the 2 px border and the 6 px ring.

---

## 2. The moon

**What is wrong with the placeholder:** it is a disc with an offset disc on top. That gives a plausible crescent and a wrong shape past half. It is also parked beside the sky line instead of on it.

**The redesign:** one filled path, made of a half circle (the lit edge) and a half ellipse (the shadow line). It is correct at every phase and costs one path. See `gra-phene moon phases.png`.

- **Colours:** lit `MOON`, dark side `PANEL_2`, 2 px outline `LINE` so a new moon still reads as a moon.
- **Sizes:** radius 48 on the login screen, radius 22 on a shelf.
- **No motion.** It redraws with the minute tick, like the clock.
- **Place:** if you compute the moon's height in the sky, it rides the sky line like the sun does and is not drawn when it is below the horizon. If you only compute the phase, keep it parked at the right end, centred on the line. I don't know which you have.
- **Not included:** tilting the lit edge toward the sun. Waxing is lit on the right, waning on the left, which is right for Bristol to the eye.

```java
// phase: 0 = new, 0.5 = full, 1 = new again  (moon age / 29.530588853)
void moon(Canvas c, float cx, float cy, float r, float phase, Paint p) {
    p.setStyle(Paint.Style.FILL);
    p.setColor(PANEL_2); c.drawCircle(cx, cy, r, p);

    float k = (float) Math.cos(2 * Math.PI * phase);   // 1 new, 0 half, -1 full
    boolean wax = phase < 0.5f;
    float ex = Math.abs(k) * r;
    Path path = new Path();
    path.arcTo(new RectF(cx - r, cy - r, cx + r, cy + r), -90, wax ? 180 : -180);  // lit edge, top to bottom
    if (ex < 0.5f) path.lineTo(cx, cy - r);                                         // exactly half
    else {
        boolean throughRight = wax ? (k > 0) : (k < 0);
        path.arcTo(new RectF(cx - ex, cy - r, cx + ex, cy + r), 90, throughRight ? -180 : 180);
    }
    path.close();
    p.setColor(MOON); c.drawPath(path, p);

    p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(2); p.setColor(LINE);
    c.drawCircle(cx, cy, r - 1, p);
}
```

Check it against the picture at phases 0.12, 0.25, 0.38, 0.5, 0.62, 0.75, 0.88 before trusting it.

---

## 3. One sticker, fully specified

See `gra-phene sticker.png`. Everything in it is a flat fill. The "iridescence" is four hard-edged stripes, which is how real 90s holographic stickers were printed anyway.

### Geometry (sticker centre is 0,0; values in px)

| Part | Shape | Colour |
|---|---|---|
| Hard shadow | rounded rect 256 x 256, radius 22, offset +5,+5 | `#07050C` |
| Die-cut edge | rounded rect 256 x 256, radius 22 | `#FFFFFF` |
| Base | rounded rect 240 x 240, radius 14 | `#E9E4F7` |
| Band | 4 stripes, each 16 wide, at 45 degrees, clipped to the base, crossing the top-left corner | `#8DF5DC`, `#B79CFF`, `#FF9FCB`, `#FFE38F` |
| Peel, cut | right triangle, 30 px legs, at the bottom-right corner of the die-cut edge | shelf field `#15111F` |
| Peel, underside | same triangle, mirrored inward | `#C9C2DD` |
| Mark | 16 x 16 dots at 8 px a dot = 128 x 128, top-left at -64,-84 | `#1A1429` |
| System tag | bottom-left at -100,+98 (baseline). Bold 28, capitals, +2 px tracking. **Max width 168** so it clears the peel | `#1A1429` |
| Count | top-right, right edge at +100, baseline -74. Bold 28 | `#1A1429` |

- **Tilt:** the shadow, edge, base, band and peel rotate together about the centre. Angle by position in the row, repeating: -1.2, +0.6, -0.6, +1.2 degrees.
- **The mark and both texts never rotate.** They are drawn after the rotation is undone, so pixels stay square.
- **Shelf colours:** field `#15111F`, text `#F5F1FF` (16.7 on field), quiet text `#BDB4DA` (9.5), focus ring `#FFE38F` (14.7). Sticker text on base: 14.4.

### The mark

- 16 x 16, one colour plus holes. That is 32 bytes a console as rows of bits, the way your tile marks are stored. 21 systems = 672 bytes.
- The picture uses one made-up controller as a stand-in on every sticker. **The 21 marks are not drawn yet.** That is the next piece of design work, and I would redraw them from scratch at 16 x 16 instead of shrinking the old 32 x 32 pack.

### Focus

| Property | At rest | Focused | Time | Curve |
|---|---|---|---|---|
| Tilt | its own angle | 0 degrees | 250 ms | `(0.7, 0, 0.3, 1)` |
| Lift | 0 | 8 px up | 250 ms | same |
| Shadow offset | 5 | 12 | 250 ms | same |
| Peel legs | 30 | 44 | 250 ms | same |
| Ring | none | 6 px, `#FFE38F`, die-cut edge grown by 9, radius 31 | appears at 0 ms | hard cut |
| Band sweep | band sits still | a second copy of the band leaves the first and crosses the base to the bottom-right, 340 px, then is gone | 417 ms, once | `(0.7, 0, 0.3, 1)` |

- Losing focus: all values return in 167 ms. No sweep.
- Nothing moves at rest. The sweep is one-shot and a key press cancels it.
- Cost of the sweep: four clipped stripes over 240 x 240 for about 25 frames. I have not measured it.

---

## 4. The Teenage Engineering / Elektron pass

`gra-phene shelf after the pass.png` shows Uncle Lol's shelf with these applied. The dashed line is the safe area, not design.

**Remove**

1. **The `gra-phene` wordmark on shelves.** The row label already says whose shelf it is. Keep the wordmark on the login screen only.
2. **The focused tile's own border.** Focus is now three lines deep (ring, gap, border, inner edge). Ring only.
3. **Stars behind tiles and labels.** In `music-stopped` a star sits against the L of LISTEN. Keep stars above the sky line.
4. **Package names.** `com.stremio.o…` is the loudest thing on screen. A tile that is not installed shows its human name in `MUTED` with "not installed" under it, and no mark.

**Align**

5. **One status row.** Now-playing on the left, weather and river on the right, all on one baseline at y 1000. Today the weather and river are two right-aligned lines that land on the same line as the row labels.
6. **Marks in one box.** Each mark sits in a 36 x 36 box, 24 px from the tile's right and bottom edges. Today the WASD mark is bigger than the others and touches the text line.
7. **Tile name on one baseline** (y + 102 in a 180 px tile) whether or not there is a second line.
8. **Login screen footer.** Three blocks on two baselines today. Put the wordmark, the sun and moon sentence, and the readings on one baseline.

**Quieten**

9. **Corner radius 16 to 8.** Closer to a machined edge; this is the single change that most moves the feel.
10. **Clouds as 6 px dashes** on the sky line instead of fat pills. Two of the pills overlap today.
11. **The sky line moves inside the safe area** (y 104) with the moon riding on it.

**Keep exactly as it is**

- The eyes on the focused tile. This is the brand.
- The person's colour as the ring colour.
- Capitals with tracking for row labels.
- The name pill on the login screen.
- Ages printed on every reading.

**Where I disagree with the brief, a little:** "the chosen person disappears rather than being highlighted" is right for the shapes, but the ring colour is then the only thing saying who is on, and Leilani's and Uncle Lol's are the two weakest colours on this field. The name in the row label has to stay.

---

## 5. Motion, as numbers

Nothing here changes the law in section 1b. These are the only new moves.

| Move | Value |
|---|---|
| Sticker focus in | 250 ms, `cubic-bezier(0.7, 0, 0.3, 1)`: tilt to 0, lift 8 px, shadow 5 to 12, peel 30 to 44 |
| Sticker band sweep | 417 ms, same curve, 340 px, once |
| Sticker focus out | 167 ms, same curve |
| Ring between stickers | as tiles: `clamp(9 x sqrt(distance in px), 140, 417)` ms |
| Moon | none |

---

## Not done, and not checked

- The 21 console marks.
- The rest of the retro shelf: carry-on saves, the pad strip, the "runs well / struggles / unmeasured" line.
- The login screen redrawn after the pass (only the shelf is drawn).
- Anything on the stick or on Laurie's telly. Radius 8 and the 6 px clouds in particular need looking at from the sofa.
- The old couch-liber8 design system artifact has not been updated to match any of this.


########## FILE: ./from-design-chat/2026-12-13-december-stickers.md (2026-12-13)

# December's three stickers: parsnips, kale, Brussels sprouts

*From the design chat, 13 Dec 2026. Answers Package 1 of brief v2 (the in-season stickers), December first. For the life view. Three of the 25; the other 22 are not drawn.*

## Files

| File | What it is |
|---|---|
| `2026-12-13-sticker-parsnips.svg`, `-kale.svg`, `-brussels-sprouts.svg` | The three stickers, built to the sticker brief's file rules |
| `2026-12-13-december-stickers-on-screen.png` | The pile on the real life view (plate: `v7-stickers.png`, with the old three painted out) |
| `2026-12-13-december-stickers-before-after-small.png` | The build's pile and this one side by side at a third of the size, roughly what the sofa sees |
| `2026-12-13-december-stickers-sheet.png` | Each sticker as drawn (left) and as a dot-to-dot baker reduces it (right), on night and day fields |

## What changed, in plain words

- **Line.** Same family as Laurie's picked icons (one even line, round ends), but heavier: 1/20 of the sticker's width instead of about 1/31, so it holds at three metres and survives the 86-step grid.
- **Colour.** Each sticker is a navy line and two flat fills. The fills are filled in, so nothing is a pale outline on a white edge.
- **Shapes.** The kale is one curly leaf with a broad pale rib, not a tree. The sprouts are a heap of three tiny cabbages, not one lettuce. The parsnip is fat at the shoulder and cream, so it is not a carrot.
- **Size.** About 1.6 times bigger than the build's, and they overlap.

## Colours

| Sticker | Line | Fill 1 | Fill 2 |
|---|---|---|---|
| Parsnips | `#333333` in the file (the launcher draws it navy `#0F173E`) | body `#F3E3B3` | leaves `#6FB04A` |
| Kale | same | leaf `#2F7D4F` | rib, veins and stub `#9BD67F` |
| Brussels sprouts | same | sprouts `#A9DA82` | outer leaves `#6FB04A` |

Five fill colours across the three. `#6FB04A` is shared on purpose, so the set holds together.

## File rules, as asked

- Square artboard, `viewBox="0 0 200 200"`. Each drawing is scaled to sit 8 units inside the edge.
- One `<path>` filled `#333333` holds every line, already outlined (no stroke widths). Each fill is its own `<path>`. Fills come first, the line path last.
- No gradients, text, effects or strokes.
- No die-cut edge, shadow or tilt in the files.

## The pile on screen (1920 x 1080)

Back to front. "Size" is the sticker's own artboard on screen, before the launcher adds its edge.

| Order | Sticker | Centre x, y | Size | Tilt |
|---|---|---|---|---|
| Back | Kale | 226, 736 | 191 px | -9 degrees |
| Middle | Brussels sprouts | 334, 836 | 164 px | +9 degrees |
| Front | Parsnips | 162, 852 | 189 px | -4 degrees |

- White edge: 9 units on the 200 artboard (about 9 px at this size), colour `#F8FAFC`. A little thinner than the build's.
- Shadow in the picture: the edge shape again, 5 px right and 9 px down, `#05070A` at 55%. Flat, no blur. The launcher's own shadow is fine instead.
- The pile stays left of x = 430, so it never touches the moon card.
- Chosen behaviour is unchanged: straighten, lift, grow to 1.18, name on its pill.

## For the baker

- **Simplify before snapping to the grid.** Snapping every point of my curves gave about 500 corners a sticker and a crumbly edge. Simplifying first (tolerance 1.4 units on the 200 artboard, about 0.6 of a grid step) gives 90 corners for the parsnips, 143 for the kale and 142 for the sprouts, with a clean cut-paper edge. The right half of the sheet shows that result.
- **Cost, as an estimate:** at two bytes a corner that is roughly 180 to 290 bytes a sticker. That is above the 100 to 200 the brief quotes. Unmeasured; the engineer's baker will give the real figure.
- **What the outline rule costs:** more than half of those corners are the two sides of the line. If the baker could take a centre line with one width, each sticker would need about half as many.

## Rules for the other 22, so they are one family

1. Line weight 10 on a 200 artboard, round ends and joins, one weight throughout. Small inner marks may drop to 8.
2. A navy line and two flat fills. Fill the shapes in.
3. The vegetable fills the artboard. No circle, badge or frame behind it.
4. One telling detail each, drawn big. Leave out seeds, shine and fine veins.
5. Nothing narrower than 6 units, or the grid eats it.
6. Tilt belongs to the pile, not the drawing, except long things (parsnip, leek, asparagus), which lie on a diagonal.

## How it was checked

- Six rounds. Thrown away: a kale that read as a tree; three sprouts arranged like a cartoon mouse's head; one large sprout that read as a cabbage; sprouts on a stalk, twice, which read as grapes and then as a pineapple.
- Looked at as drawn, as baked, on the real screen, and at a third of the size.
- Against brief v2's ten lines: it passes 1 to 9. On line 10 (would I put it in my portfolio): yes for the parsnips and the kale. The sprouts are the least sure of the three.

## What is a guess

- That a five-year-old names them. Nobody has been asked. I expect "leaf" for the kale and "green balls" for the sprouts.
- The byte cost.
- How they look on the real telly, and in the day theme. Only the night plate was used.
- That the launcher's edge and shadow will look like the ones in the picture.


########## FILE: ./from-design-chat/2026-12-13-eyes-and-triangle.md (2026-12-13)

# The eyes and the triangle, measured against the originals

*From the design chat, 13 Dec 2026. Answers Package 6, item 1 of brief v2 ("the eyes of each shape against her originals, the triangle first"). For the people screen and everywhere the cast is drawn.*

Laurie: "the eyes never match the original. That's not how the triangle is supposed to be."

She is right on both counts, and both can be measured. Nothing from the original files is used here except their numbers.

## Pictures

| File | What it shows |
|---|---|
| `2026-12-13-eyes-and-triangle-on-screen.png` | The real people screen: the build now (top), and the same screen with the originals' eyes and triangle (bottom) |
| `2026-12-13-eyes-and-triangle-sheet.png` | The four in their own colours at 150 px: build (top row), originals' proportions (bottom row) |
| `2026-12-13-eyes-and-triangle-originals.png` | Crops from the original animations that the numbers were measured from |

## Three differences

**1. The eye is a tall oval, not a round dot.**

| | Build now | Original, scaled to a 150 px body |
|---|---|---|
| Open eye | circle, 18 x 18 px | oval, 11 wide x 27 tall |
| Shut eye | dash, 18 x 5 | dash, 17 x 6 (about the same) |
| As a share of the body | 0.12 x 0.12 | 0.071 wide x 0.179 tall |

**2. The eyes sit much closer together.**

| | Build now | Original, scaled |
|---|---|---|
| Centre to centre | 44 px | 28 px (0.185 of the body's width) |

**3. The triangle is half a square, standing on one point.**

- The build draws a tall triangle with a 170 px base, sitting flat on the ground.
- The original is a right-angled triangle with two equal sides the same length as the square's side. It is the square cut corner to corner. All four of the cast come from one square.
- At rest it balances on one sharp corner, right angle uppermost, and rocks a little.

## Numbers for the code

For `P_SIZE = 150`. Scale everything by `P_SIZE / 150` elsewhere.

| Constant | Now | Change to |
|---|---|---|
| `EYE_R` (one radius) | 9 | two radii: 5.5 across, 13.5 down |
| `EYE_GAP` | 44 | 28 |
| Shut lid (`lid` floor) | 2.5 | 3, with the across radius widening to 8.5 as it shuts |

**The triangle.** `x0` is the point on the ground, `y0` the ground. The shape's box is centred when `x0 = cx - 53.5`.

| Corner | x | y |
|---|---|---|
| The point it stands on | x0 | y0 |
| The right angle | x0 - 21 | y0 - 151 |
| The far corner | x0 + 128 | y0 - 170 |

| Triangle's eyes | x | y | Lean |
|---|---|---|---|
| Left | x0 + 37 | y0 - 129 | 7.5 degrees, tops toward the right angle |
| Right | x0 + 64 | y0 - 134 | same |

- Its shadow sits about 31 px to the right of the point, not under the box's centre.
- For the circle, square and quarter-circle, keep the eyes' height on the body as it is now (`P_EYE_Y`). In the originals their eyes roam all over the body, so there is no single resting height to copy.

## What this costs

- Eyes: one `drawOval` each instead of `drawRoundRect`. No size cost worth naming.
- Triangle: three new corner numbers, but every move that assumes a flat base (the hop's landing, the turn in the air, the rock) pivots on the point now. That is real work in `pose()` and `body()`, and the motion will need looking at again.
- The small shape before a person's name, and the wipes cut in each person's shape, should take the same triangle.

## How it was measured

- Rendered frames 470 to 920 of the four-character masthead and frames 20 to 900 of the stairs piece, at full size, and measured the eye and body pixels in each.
- Eye width, height and spacing were the same in every frame where the eyes were open and level, to within a pixel.
- The triangle's three sides measured 194, 197 and 275 px: two equal sides and one 1.41 times longer, which is a right angle.

## What is a guess

- That the standing-on-a-point pose suits a launcher where the triangle is chosen, hops and turns. It is how the original rests; nobody has seen it move here.
- The exact lean of the triangle's eyes (measured from one frame).
- How tall ovals read at three metres compared with dots. They are thinner (11 px), so they may read fainter. Worth a look on the telly before committing.

## Against brief v2's ten lines

Passes 1 to 9. It is drawn on the real people screen. Line 10: yes.


########## FILE: ./from-design-chat/2026-12-13-jan-feb-stickers.md (2026-12-13)

# January and February stickers

*From the design chat, 13 Dec 2026. Package 1 of brief v2, second batch. For the life view's in-season pile (bottom left). Same rules as `2026-12-13-december-stickers.md`.*

Three new stickers cover both months: January is purple sprouting and rhubarb, February is purple sprouting and watercress (from `Season.MONTH`).

## Files

| File | What |
|---|---|
| `2026-12-13-sticker-purple-sprouting.svg` | A leaning spear: knobbly purple head, a small side head, one long leaf |
| `2026-12-13-sticker-rhubarb.svg` | Two pink stalks in a fan, each with a crinkled leaf |
| `2026-12-13-sticker-watercress.svg` | One sprig: roundish leaves in pairs on a bending stem, the biggest at the tip |
| `2026-12-13-jan-feb-stickers-on-screen.png` | Both piles on the real life view (January left, February right), drawn from the baked shapes |
| `2026-12-13-jan-feb-stickers-sheet.png` | Each sticker large and small, as drawn and as baked |

## Colours

| Sticker | Fill 1 | Fill 2 |
|---|---|---|
| Purple sprouting | head `#8E5BB5` | stem and leaf `#6FB04A` |
| Rhubarb | stalk `#E8527E` | leaf `#3F8F4A` |
| Watercress | `#3F9A52` | `#7CC96B` |

Line is `#333333` in the files, navy `#0F173E` on screen. Artboard 200 x 200, line weight 10.

## Piles

Centre x, y; size; tilt. Back sticker first. White edge 9 units `#F8FAFC`, as December.

| Month | Back | Front |
|---|---|---|
| January | rhubarb 262, 752; 215 px; +9 | purple sprouting 158, 846; 205 px; -6 |
| February | purple sprouting 250, 756; 205 px; +8 | watercress 156, 850; 195 px; -7 |

Both stay left of x = 430.

## Size once baked

Corners after snapping to the 86-step grid: purple sprouting 127, rhubarb 142, watercress 124. About 250 to 290 bytes each by my estimate, above the brief's 100 to 200. Same as December: say if that is too much and I will simplify.

## What was thrown away

- Purple sprouting with bud marks inside the head: three tries, each one read as a face.
- Watercress as circles on stalks: read as berries.

## What is a guess

- That watercress reads as watercress and not "a herb" without its name. The name pill does some of that work.
- The byte estimate.

## Against brief v2's ten lines

Passes 1 to 9. Drawn on the real life view. Line 10: yes for rhubarb and purple sprouting; watercress is the plainest of the six so far.


########## FILE: ./from-design-chat/2026-12-14-consoles-as-a-video-shop.md (2026-12-14)

# The Consoles screen as a video shop shelf

*From the design chat, 14 Dec 2026. Answers `2026-12-14-video-shop-brief.md`, and the line in the panel-signs brief: "bring back in the awesome retro console stuff". For the Consoles screen (the one in `v21-consoles-screen.png`). Laurie has seen the stickers; she has not yet seen this screen. Wait for her yes before building.*

## Pictures

| File | What it shows |
|---|---|
| `2026-12-14-consoles-shelf-as-it-is-now.png` | The screen in its true state today: eight machines, none set up, Arcade chosen |
| `2026-12-14-consoles-shelf-with-games.png` | An illustration with made-up game counts, 16-bit chosen, one staff pick |
| `2026-12-14-consoles-shelf-sofa-size.png` | The first picture at 640 px wide |

## The idea

Two shelf boards. Each machine is a case standing face-out on a board, with Laurie's pixel-art icon stuck on it as a sticker. Games you own stand beside their machine as spines. A bare stretch of board means no games: nothing pretends.

## Answers to the brief's three questions

**What does a case or a spine look like in flat, rigid shapes?**
- Case: one round-cornered rectangle, a darker strip down its left edge (the spine side), a band of the era's colour across the top. The sticker sits on the front and may overhang the edges.
- Spine: a thin upright rectangle with the era's colour as a small band near the top and a pale stripe where a title would be. Three widths, ten heights, so a row looks like stock and not a chart.

**Do staff picks have a hand?**
- Yes, but not handwriting (one typeface only). The hand is a cream card, tilted 4 degrees, clipped under the board, signed with the picker's own shape and eyes. It says whose pick it is.

**What is the one motion of walking along a shelf?**
- The chosen case comes forward: up 14 px, 1.05 times bigger, stickers straighten, 260 ms. The case you left drops back in the same time. Nothing else moves. Its name takes the pale pill.
- Moving past the end of a board: the whole board slides one place, rigid, 417 ms.

## Numbers (1920 x 1080)

| Thing | Value |
|---|---|
| Field | `#0A0620` |
| Title | "Consoles", bold 64 px, `#F1EEFA`, baseline y 112, x 96 |
| Line under it | 30 px, `#B4AFCF`, baseline y 164 |
| Boards | top edges at y 516 and y 924; x 64 to 1856; 12 px `#3B3466` with 6 px `#231E45` under |
| Case | 200 x 280, corner 10, body `#352D69`, left strip 26 px `#231D4B`, top band 14 px in the era's colour |
| Case places | left edge x = 114 + 432 x column (0 to 3); stands on its board |
| Stickers | pixel size 5 or 6 for the front one, 4 for one behind; white edge 2 pixels `#F8FAFC`; black outline drawn as navy `#0F173E`; tilt 4 to 9 degrees at rest |
| Name | bold 34 px `#F1EEFA`, baseline 56 px under the board's top edge |
| State line | 26 px `#B4AFCF`, 36 px under the name |
| Chosen | 6 px ring in the person's colour, 8 px outside the case, corner 16; name in a pale pill (the person's pale colour, navy text) |
| Spines | start 14 px right of the case; widths 18 to 24, 3 px apart; heights 198 to 242; colours `#3A3370`, `#4A3F86`, `#2F2A5E`, `#5A4FA0`, `#463C7E` |
| Staff pick card | 178 x 60, `#F3E9D2`, corner 4, tilt -4 degrees, text bold 26 px navy |

**Era colours** (taken from the build): Arcade `#FF5AC8`, 8-bit `#C9A45A`, 16-bit `#2F8FD0`, Handheld `#4FB89A`, 32-bit `#7A68D8`, 64-bit `#C0604F`, PC classics `#A9A0E0`, The Shard `#9AA3C7`.

**Which icons** (from `couch-liber8-kit-2026-12-13/assets/RetroIcons/`, back one first):

| Machine | Stickers |
|---|---|
| Arcade | MAME |
| 8-bit | SMS, NES |
| 16-bit | MD_GEN, SNES |
| Handheld | GBA, GBC in the colour of whoever is using the telly |
| 32-bit | SAT_2, PS1 |
| 64-bit | N64 |
| PC classics | `2026-12-14-pixel-PC.png` (mine) |
| The Shard | `2026-12-14-pixel-SHARD.png` (mine, after the build's splinter she liked) |

The four Game Boy colourways are `2026-12-14-pixel-GBC_gold.png`, `_orange`, `_lime`, `_blue`: the purple body moved to each person's colour, nothing else changed.

## States

- **Set up, has games:** spines beside the case; the state line says how many.
- **Not set up:** the case stands alone on bare board; the state line says so in words, as now.
- **Chosen:** as above.
- **Playing now:** not designed yet.

## What a small test found

One small-model viewer ("Moss"), told nothing:
- Named all eight machines correctly at 640 px wide, and found the chosen one.
- Guessed "console menu" first and "shop shelf" third.
- Read the first, thinner spines as a bar chart, and a card that said only "pick" as a button hint. Both changed since; not re-tested.

## What is a guess

- That the pixel pack may be used. There is no licence in the zip. Fine for a private stick; Laurie to confirm where it came from.
- My two pixel drawings (PC, Shard). They are the weakest things on the screen.
- That stickers read as "bring back the retro stuff" and not as a second style fighting the flat signs on the home screen.
- Size. The brief said to forget it for this round. Each icon is 32 x 32 in at most 16 flat colours, so about 150 to 350 bytes each if packed as runs (my estimate).


########## FILE: ./from-design-chat/2026-12-14-questions-for-main-session.md (2026-12-14)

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


########## FILE: ./from-design-chat/2026-12-16-sun-mode-ideas.md (2026-12-16)

# Sun mode: ideas to choose between

From the design chat, 16 Dec 2026, answering `PROMPT_SUN_MODE_2026-12-16.md`.

Boards, in this folder:
- `2026-12-16-sun-mode-A-people.png`
- `2026-12-16-sun-mode-B-clock.png`
- `2026-12-16-sun-mode-C-rain.png`
- `2026-12-16-sun-mode-D-pick.png`

## Update, 16 Dec, after a blind test: the pick has changed

**New pick: A2 Silhouettes by day + A6 Doze at night + B1 Glass leans to the sun. Rain: not solved.** See `2026-12-16-sun-mode-D2-pick-after-test.png`. Section D below is my first pick, kept for the record. Do not build A4 from it.

Six small models looked at unlabelled, shuffled strips of every idea. Four judged the people; two judged rain and the clock.

| Idea | Belongs to the sky | Clear to a five-year-old | Looked broken | Not wanted |
|---|---|---|---|---|
| A1 Same paint | 0 of 4 | 0 of 4 | 1 of 4 | 1 of 4 |
| A2 Silhouettes | 3 of 4 | 0 of 4 | 0 of 4 | 0 of 4 |
| A3 Eyes on the sun | 1 of 4 | 0 of 4 | 0 of 4 | 0 of 4 |
| A4 Sit down | 0 of 4 | 0 of 4 | 3 of 4 | 1 of 4 |
| A5 Backs turned | 0 of 4 | 0 of 4 | 2 of 4 | 2 of 4 |
| A6 Doze at night | 0 of 4 | 4 of 4 | 0 of 4 | 0 of 4 |

- **A4 Sit down, dropped.** In a still, a flat shape cut off at the floor reads as squashed ("shapes squash down", "looking tired or ill"). Never squash is the first law.
- **A3:** nobody saw the eyes move. It was called calmest three times only because it looked unchanged.
- **Clock:** visibility 0 to 5 from two testers. B1 lean: 1 and 2. B2 rim: 1 and 3. B3 moon glass: 3 and 3. B1 stays.
- **Rain:** the true-size ripple (C1) was invisible to both. Neither noticed the huddle (C3). Both saw the rings (C2), but one called them a glitch and one took them for tap feedback. Nobody read any of the three as rain.

**The new route, in numbers**
- **Up:** left to right, each person goes from slate to the colour of the ground under them (the sky plate about 170 px below their floor, darkened 20%), 1,800 ms each, starting 600 ms apart. Eyes go to the pale `#AEB8C9`.
- **Sun slides:** the silhouette colour follows the glide. Nothing else moves.
- **Past sunset (sun below the line):** one at a time, square, quarter-circle, triangle, circle. Eyes close over 1,600 ms and the body settles 10 px, 400 ms between.
- **Back to daylight:** they wake in the opposite order, eyes opening over 600 ms.
- **Down:** the chosen one returns to their colour first, then the rest to slate, 1,800 ms each, 600 ms apart. Anyone asleep wakes.
- **Clock:** `lean` takes the chosen sun's day fraction instead of the real one.

**How far to trust this:** small models judging stills cannot judge slow movement. Two of them mixed up two letters, and I matched those answers by what they described. Four testers is a hint, not proof. A4 could still read well in motion; the squash risk is real either way.

---

**How the boards were made.** The skies are the emulator's own screenshots from today: Now, Sun up 08:11 and Sun down 16:03. I painted the people out and redrew them from the build's geometry. Night is graded down from the sunset shot, so it is approximate. In B, the clock is redrawn with the build's four glass passes; it is close to the real clock, not identical. The sky's light change is not touched anywhere.

**Shared numbers.**
- Easing for anything slow: the house curve `cubic-bezier(0.7, 0, 0.3, 1)`.
- "Follows the glide" means it uses the same lag and curve as the sky light when Left or Right is pressed, whatever the build uses now. I don't know that value.
- One person moves at a time. A colour change is not a move, so colour can overlap.

---

## A. The people

### A1. Same paint, later hour (colour only)
Each person takes back their own colour, mixed into the light at the sun's spot on the line. It is the same paint seen at a different hour, still flat.
- **Up:** Dillian, Leilani, Sam, then Uncle Lol. Each changes from slate to their colour mixed 35% into the light, 1,600 ms each, starting 400 ms apart.
- **Sun slides:** the mix follows the glide. 35% by day, 45% around sunrise and sunset.
- **Night:** 70% into the dark. The eyes stay navy.
- **Down:** the chosen one keeps full colour. The others go back to slate one at a time, in reverse order, 1,600 ms each.
- **Stays still:** bodies, eyes, clock.
- **Risk:** close to the rejected iridescent idea, only quieter. Four colours lit at once can read as "all chosen".

### A2. Silhouettes (colour only)
Each person darkens to the colour of the ground just under them: four figures against the light, watching it. The eyes stay pale.
- **Up:** one at a time, left to right, 1,800 ms each, starting 600 ms apart.
- **Sun slides:** the darkness follows the glide.
- **Night:** almost the colour of the field. The eyes are what's left, at 80%.
- **Down:** back to slate one at a time, the chosen one first and in their own colour, 1,800 ms each.
- **Stays still:** bodies, eye positions, clock.
- **Risk:** at night they nearly vanish, and a child may think they've gone. By day the dark shapes are heavy on a bright screen.

### A3. Eyes on the sun (movement only)
Only the eyes move. They look up toward the ring, and as you slide it each pair follows a beat behind.
- **Up:** one at a time in the order of their measured characters: Leilani (blinks most), Dillian, Uncle Lol, then Sam (blinks least). Up to 10 px across and 8 px up, 1,600 ms each, 300 ms between.
- **Sun slides:** each pair follows with the glide, in the same order. One pair at a time is the hard part: see the risk.
- **Night:** they follow the ring to the moon, looking up less (5 px).
- **Down:** the eyes come back to the middle, the chosen one first, 1,600 ms each.
- **Stays still:** bodies, colour, clock.
- **Risk:** honest following means all four move whenever you slide, which breaks "one at a time". Strictly, only the person nearest the ring follows and the others catch up after you let go. Also subtle from 3 metres.

### A4. Sit down to watch (movement only)
Each person sinks a fifth of a body below the floor, like sitting down for a sunset, then nothing moves but the light.
- **Up:** Dillian sinks 30 px (0.2 of a body, inside the measured dip range), 1,800 ms. Each waits for the last to settle, then 600 ms: 9 s in all.
- **Sun slides:** nothing.
- **Night:** nothing.
- **Down:** they stand back up, the chosen one first, 1,500 ms each.
- **Stays still:** colour, eyes, clock, and everything while you slide.
- **Risk:** 9 s is long if you go Up then straight back Down. If Down comes during the sinking, the sinking stops and they rise from wherever they are. Cutting the bottom of a body off at the floor needs a clip line; check it doesn't look like a drawing error.

### A5. Backs turned (almost nothing)
The eyes fade out one by one. Four shapes face the sky with you.
- **Up:** the eyes fade over 1,600 ms each, left to right, 400 ms between.
- **Sun slides, night:** nothing.
- **Down:** the eyes fade in, the chosen one first.
- **Stays still:** everything except the eyes.
- **Risk:** the eyes do all the acting in this brand, so taking them away may read as broken or sad, especially to a five-year-old.

### A6. Doze at night, wake at dawn (movement, at night only)
By day nothing happens. Slide past sunset and they doze one by one. Slide to sunrise and they wake in the opposite order.
- **Up:** nothing.
- **Sun slides past sunset:** Sam first (heavy, blinks least), then Uncle Lol, Dillian and Leilani last (blinks most). Eyes close over 1,600 ms and each settles 10 px, 400 ms between.
- **Sun slides to sunrise:** Leilani wakes first with one blink (208 ms, the measured blink), then Dillian, Uncle Lol, Sam.
- **Down:** anyone asleep wakes, the chosen one first.
- **Stays still:** colour, clock, and everything by day.
- **Risk:** the blink is quicker than 1.5 s. It's on a person, not the sky, but it's a judgement call. It pairs best with another idea for daytime.

---

## B. The clock
All three keep the digits on the real time. The time you've slid to is already shown in the label under the ring.

### B1. Glass leans to the sun
The glass slant already leans with the real sun (`lean = (dayFraction − 0.5) × 260`). In sun mode it leans with the sun you've chosen instead.
- **Timing:** follows the glide, at least 2,400 ms.
- **Stays still:** colours, rim, shadow, digits.
- **Risk:** close to invisible. Only the direction of the shine moves. Cheap to build: the same code, a different input.

### B2. The rim takes the hour
Only the 1.5 px rim changes colour, to the light at the sun's spot on the line: rose at sunrise, warmer at sunset, the line's grey-blue at night.
- **Timing:** 2,400 ms with the house curve.
- **Stays still:** everything else in the glass.
- **Risk:** at 1.5 px it may not register at all from 3 metres. On the board it barely shows.

### B3. Moon glass
After sunset the five warm Turner stops cross-fade to five cool moonlight stops. At sunrise they cross-fade back.
- **Timing:** 3,000 ms each way.
- **Stays still:** everything by day.
- **Risk:** the most visible of the three, so the least "felt more than seen". The cool stops on the board are mine, not read from a photo of hers.

---

## C. Rain
All three show only when the forecast or the weather now says rain.

### C1. The line trembles
A small ripple (3 px, 1.5 px in drizzle) leaves the ring and travels right along the line, fading as it goes.
- **Timing:** 3,200 ms per ripple, on going Up, then every 12 s while sun mode is open. At rest, at most once a minute, using the screen's one allowed minute event.
- **Stays still:** everything else.
- **Risk:** 3 px could read as a glitch or screen tearing. On the board it's drawn 3 times bigger.

### C2. Rings where the rain falls
At each hour the forecast says rain (the same hours as the big view's rain marks), a flat ring opens on the line like a drop landing in a puddle. One ring at a time. When you slide the sun onto a rainy hour, a ring opens under it.
- **Timing:** each ring 2,400 ms, ease-out, then 4 s before the next.
- **Stays still:** people, clock.
- **Risk:** it needs the hourly forecast on the main screen, which may be new wiring. Done carelessly, the rings read as markers you can select.

### C3. Huddle
In the rain the four shuffle closer together, one at a time, squinting.
- **Timing:** Dillian 60 px in, then Uncle Lol, then the middle two (20 px), 1,800 ms each, one at a time. When it's dry, or on Down, they spread back.
- **Stays still:** colour, clock.
- **Risk:** it moves the layout everyone has learned, and moving the people is the biggest change of the three.

---

## D. My pick: A4 + B1 + C2

**Sit down to watch, glass leans to the sun, rings where the rain falls.**

- **They agree.** All three say the same thing: we are watching this sky with you. The people give the screen to the light (A4), the glass turns toward the sun you chose (B1), and rain is shown where it will actually fall (C2).
- **They respect the stillness.** A4 happens once and then nothing moves while you slide. B1 rides the glide you already have. C2 is one quiet ring at a time.
- **They're honest.** C2 is the only rain idea that tells you something true and useful: when the rain will come.
- **They're cheap.** B1 is the same code with a different input. A4 is a translate and a clip. C2 needs the hourly rain data on this screen.

I'd keep A6 (dozing) in the back pocket as the night layer on top of A4, once A4 has been seen on the stick.

Where I'd push back: A1 and A2 both bring colour onto the people, and the brief's history says colour on the people is where it keeps going wrong. Movement is the brand ("the principles of animation DEFINE this brand"), so I'd spend the change there.


########## FILE: ./from-design-chat/2026-12-17-dreams.md (2026-12-17)

# Six things dreamed up: answers to `2026-12-17-dreams-brief.md`

From the design chat, 17 Dec 2026. One board per package, drawn on tonight's pictures:
`2026-12-17-dream-1-way-back.png`, `-3-rain.png`, `-4-lens.png`, `-5-from-behind.png`, `-6-true-days.png`.
Package 2 (tiles) was answered earlier today: `2026-12-17-tiles-signs-and-pane.md`.

Tags as MOTION_SYSTEM.md: M measured, D design intent, G guess. Nothing here designs a move for the triangle, square or quarter-circle.

## 1. The way back. Pick: 1A Lands home
The tile uses the brand's one landing.
| t (ms) | What | Token |
|---|---|---|
| 0 | First frame back: the tile is drawn at 115% (evenly), lifted 26 px, a pool of its own colour (radius 420, 34%) round it; the rest of the shelf at 55% | air size 115% (M) |
| 0–417 | Falls into its place; shelf back to 100% | fall, E3 (M) |
| 417–1,542 | Landing ring, evenly, 100 → 97.5 → 95.7 → 100 → 102.6 → 100 → 98.4 → 101 → 99.4 → 100; the focus ring fades in | landing ring 1,125 (M) |
| 1,542–1,750 | The person's eyes open on its sign | blink 208, E1 (M) |
| after | Still | |
- Stays still: every other tile, the sky, the clock.
- Risk: a 115% tile for one frame may read as a jump cut. If so, start at 108%. G.
- **1B The light was left on:** no size change; the tile starts lit with its pool, eyes shut; pool fades 1,500 (E1), eyes open half way. Quietest.
- **1C The shelf gathers round:** the other tiles start at 55% and come up row by row toward the tile, 125 ms apart (group ripple, M widened). Tile still.

## 3. Rain. Pick: 3A Rain in the light
You see real rain where light falls through it. So the existing motes, only inside the shafts, become streaks.
- Light rain: streaks 32 px, slanted 12°, crossing a shaft in 2.4 s. Drizzle: half as many, 18 px. Heavy: twice as many, 20°. Strength from the forecast's mm an hour.
- Out of the shafts: nothing. No shafts (night, thick cloud): nothing.
- At rest: after 8 s they slow to a stop (E1, 1.5 s); then one streak crosses a shaft once a minute, with the clock.
- Risk: at sofa distance thin streaks may vanish or read as scratches. Test at 3 m. G.
- **3B The light cools:** no marks; in rain the shafts dim 10–14% and cool, breathing over 6 s (E5). Still after 20 s.
- **3C Shelter:** Leilani rolls along and tucks under Uncle Lol's curve; he stays still; dry again, she rolls back. Uses her own roll; please check this isn't a move Laurie wants to make herself.

## 4. The lens light. Pick: 4A One ghost
- One hexagon (the iris, six sides, turned 14°), on the line from the light through the screen's middle, at 1.55 times the light's distance from the middle (so it sits on the far side).
- Fill: soft, the light's colour; edge 2 px, split warm (outer) and cool (1.5 px in).
- Size: 52 px with the sun on the horizon, down to 28 px at the sun's highest. Moon: 30 px, cool, alpha × the moon's lit fraction. Cloud over 85%: none.
- Alpha = the camera's speed ÷ its top speed. At rest, zero.
- **4B A family of three:** small, large, small-and-cool at 1.2, 1.55 and 2.0. Busier.
- **4C A halo:** one very large, very faint ring. Quietest; may read as a smudge.

## 5. The family from behind. Pick: 5A Gathered
- Group at the left: Uncle Lol nearest (380 px, cut by the foot), then Sam (230), Leilani (150), Dillian (110), each further in and higher, each overlapping the next. The middle words stay clear.
- Black on black merges, so each shape carries a **7 px edge of lit air** (the sky's light at 45–55%) where it overlaps the one behind. The air reacts; the body stays flat black.
- Night: a low band of the moon's light behind them, peaking at 22%.
- Positions in the board's code: D (560, foot 1032, 110), L (435, 1036, 150), S (268, 1080, 230), U (−60, 1140, 380); x is the left edge.
- **5B Front row:** two each side of the words, bigger than tonight's.
- **5C Two and two:** nearer the corners, near ones larger and cut.
- Risk: a group at one side unbalances the view toward the left; the sun is central, so it may feel like they are looking past it. G.

## 6. True days
| Day | Trigger (data on the stick) | Moment | Ends |
|---|---|---|---|
| Solstice, Mon 21 Dec | date + sun times | Opening the sky view, today's arc glows once against midsummer's dotted arc, 3 s (E1 in, E5 out), with "The shortest day · 7 h 49 min" (my sum for Bristol: check it) | still |
| Meteors (Ursids 21–22 Dec, Geminids 13–14 Dec) | date, after dark, cloud under 30% | One streak, 700 ms, at most one an hour while someone is there. Eyes follow it, one person at a time, then hold | still |
| Full moon, Christmas Eve | phase ≈ 100%, moon up | Its glow widens to a halo over 2 s; the night sky lifts 6% | stays while it's up |
| First frost | first reading ≤ 0 °C after the summer | Rime grows along the horizon line from the left over 4 s (E5); melts at 3 °C | once a winter |
- Meteor timing is a guess: the stick can know the shower, not the real meteor.

## Not done
- No blind test this round. Nothing seen moving; every timing is on paper.


########## FILE: ./from-design-chat/2026-12-17-tiles-signs-and-pane.md (2026-12-17)

# Tiles: one family of signs, one pane, a card with no cover

From the design chat, 17 Dec 2026, answering `DESIGN_BRIEF_TILES_2026-12-16.md`.

- Board: `2026-12-17-tiles-signs-and-pane.png`
- Every coordinate: `2026-12-17-tiles-signs.json` (same numbers the board was drawn from)

The skies on the board are stand-in gradients, not the build's. Hues are the ones `tileHue()` returns; which hue belongs to which app is my reading of it, so correct me.

## 1. The signs
All ten sit in a 320 x 180 panel, inside the box x 72..248, y 18..122, middle (160, 70).

**Family rules**
- Three colours only: **F** the app's colour (the face), **I** ink `#EEF1F6`, **N** navy `#0F173E`. Navy only ever sits on the face.
- One face per sign, with room for the eyes. `eyes: [x, y, scale]` is the middle of the pair.
- Lines 8 px (6 px on the face), round caps. Corners 12 on big shapes, 6 to 10 on small ones. Nothing under 6 px.
- Flat. No shading, no gradient inside a sign.

**What changed from the build**
- **Retro games** is new: an old brick pad (cross, two buttons, one ink button).
- **USM 2** is now a pitch seen from above, so it no longer shares the ball with **PC League**. The eyes sit in the centre circle.
- The others keep their idea and are redrawn to the shared box, weights and corners.

**Part kinds in the JSON**
`rr x y w h r` · `circ cx cy r` · `ell cx cy rx ry` · `line x1 y1 x2 y2 width` · `arc cx cy r from to width` (degrees, clockwise from 3 o'clock) · `ring cx cy r width` · `poly [points]` (filled; with `open: w` it is a stroked open path) · `rot: [degrees, pivot x, pivot y]`.

## 2. Sign and name
- **At rest:** the sign alone, scale 0.98, middle at (160, 90). No name.
- **Chosen:** scale 0.85, middle at (160, 70). Name 30 px bold, centred, baseline y 154. Eyes on.
- This is what the build does now. I would keep it.

## 3. The pane
Corner radius 16 (was 8), so the pane, the signs (12) and the ring (21) are one corner family.

| Layer | At rest | Chosen | Not installed |
|---|---|---|---|
| Underlay, field `#0A0D12` | 50% | 90% | 84% |
| Tint | blend(tile, hue, 0.10 + 0.14 x day) at alpha 0.55 + 0.10 x day | blend(tileFocus, hue, 0.24) at alpha 0.85 | none |
| Edge, 3 px | top: hue 55% toward white, alpha 0.30 + 0.30 x day; foot: hue, alpha 0.22 + 0.14 x day | the turning ring, 5 px, 5 px outside | ink-muted, dashed 10 on 9 off |
| Sign | filled | filled, with eyes | outline only, 4 px, ink-muted, scale 0.7, middle (160, 62), no navy parts |
| Words | none | name | name 30 px bold at y 138, "not installed" 26 px at y 168, both ink-muted |

Only the air and the edge react: the tint and edge follow `day`; the sign keeps its true colour.

**Contrast, measured on the board** (name in ink on the chosen pane): lowest is NTS at 8.2 to 1 by day; all others 8.9 to 12.5. "Not installed" in ink-muted: 8.7 to 1 by day.

**One thing to check in the build:** the chosen fill there blends 0.36 toward the hue. By my sum that puts a 30 px name at about 5 to 1 on the yellow and lime panes, under the brief's 7 to 1. At 0.24 it clears. I have not measured the build itself.

## 4. A game with no box cover
The game's first letter is its picture.
- Card 220 x 300, radius 10. Fill: the machine's colour blended 24% into the field, alpha 0.94.
- Letter: system bold, 200 px, right-aligned 8 px from the right edge, baseline y 166, clipped to the card. Colour: the fill, 62% toward the machine's colour.
- Title: 28 px bold, ink, left at x 18, up to three lines, 32 px apart, last baseline 22 px from the foot.
- A 44 x 4 px rule in the machine's colour, 44 px above the first title line.
- Edge: 3 px, the machine's colour at 35%. Chosen: the ring.

## Not done
- "Playing now" and "not set up" states.
- I have not tested the signs blind this time. Say the word and I will.


########## FILE: ./from-design-chat/2026-12-18-answers-026-and-crack.md (2026-12-18)

# Answers to the code chat (release 026), and package 1d, the crack

From the design chat, 18 Dec 2026, about 14:00.

## Your three questions on 026
1. **The toads read as one flat yellow-green.** Two causes:
   - `g` `#5BEA4B` looks lime-yellow at ten feet next to the cream belly.
   - The drawing uses `d` only for the mouth.

   Fix both:
   - Grandad's `g` becomes a little deeper and cooler, `#46D85A`.
   - Make **more of the body `d`**: the whole bottom row of blocks (his feet), the outer column of blocks on each side below the eye bumps, and one block under each eye bump. This is flat pixel-art shadow; toads aren't bound by the family's "never shaded".
   - The other two toads the same, each with their own `d`.
2. **The pixel rainbow (outline, 2 pixels, hues in blocks of 4).** Laurie's verdict this afternoon: "bad". Please replace it with the rainbow **behind** him: `2026-12-18-rainbow-redo.png` and section 9 of `2026-12-18-toads-and-friend-scene.md`.
   - Seven bands, each half a grandad-pixel deep, as an arc over his head.
   - It grows from both ends on his 8 fps beat, holds 1.5 s, and goes band by band.
   - No outline round his body at all.
3. **The crack:** below.

## Package 1d. The crack, cooler
Board: `2026-12-18-crack-cooler.png`. It is a schematic on a stand-in tile; I watched the 025 recording (`08-crack-025-stick.mp4`) first.

**What reads as stock now:**
- Wandering web lines all the same weight.
- Cyan and magenta splits.
- Long full-screen glitch windows.
- A shake of 1.2 s.

The aim: it should read as **this** machine being hacked, by grandad.

| t from the crash | What | Token |
|---|---|---|
| 0 | The wand lands: a 40 px white pin and three 34 px cracks at the tip. Everything freezes. | |
| 0–180 | 11 cracks run out: straight runs of 60–140 px with turns of up to 16°, like glass. 4.5 px at the tip (the three major ones; others 3 px), tapering to 1 px by 900 px out. Broken chords between them on 4 rings (60, 130, 230, 360 px), 1.5 px at 55%. | spread 180 (as now) |
| 180–480 | **The hush**: total stillness, no shake, no glitch, sound cut to nothing. | D, after rule 5: effort shuts the eyes before the jump |
| 480 | **The jolt**: shoved 46 x 30 px, tilted 1.6°, 106%, held two frames, no easing (as now). | |
| 480–1,080 | The shake decays like her landing ring: each swing 0.6 of the last. **600 ms, not 1.2 s.** | landing ring shape (M), halved |
| 480–560 | The hack, one window only: three bands of the screen slip sideways (90, −140, 60 px); two of them are tinted in the family's colours (orange, lime). The tile's own sign stutters along the bottom as a broken buffer (4 copies). One frame of the word `liber8` (the project's old name) in navy on the lime band. | frozen 40 ms steps |
| 700–1,500 | Colour runs out along the cracks: a 70 px band stepping through the family's four colours (yellow, orange, lime, blue), one wave every 400 ms, 2.5 a second (was 3.2). | |
| 1,500–1,700 | Cracks fade to 28% hairlines. | E3 |
| 1,700 | The toads pop, in the Moonlit colours. Then still. | |

**The colour split:** the three major cracks carry a 3 px split in the family's yellow (left) and blue (right), not cyan and magenta.

**Cut:**
- The neon scan bars.
- Glitch windows 2 to 4. One sharp hack reads cooler than four.
- The white full-screen flash: the hush does that job.

**Sound, to match:**
- snap at 0;
- **silence** through the hush;
- sub-boom and glitch stutter at 480;
- shards over the shake;
- four rising blips on the colour waves;
- one shimmer as the toads pop.

**Risk:** 300 ms of stillness may read as a hang on a slow stick. If so, 200 ms. G.


########## FILE: ./from-design-chat/2026-12-18-ear-globe-imagined.md (2026-12-18)

# The wait, the globe, imagined skies: answers to `2026-12-18-ear-globe-imagined-brief.md`

From the design chat, 18 Dec 2026. Boards, drawn on today's stick pictures:
- `2026-12-18-wait-1a-grandad.png`, `2026-12-18-wait-1b-strip.png`
- `2026-12-18-globe-2a-2b.png`, `2026-12-18-globe-2c-up.png`
- `2026-12-18-imagined-skies.png`

I could not read `specs/055` or `056`: the specs folder isn't connected to this chat. So this dresses what the pictures show and leaves the logic alone. Tags: M measured, D design intent, G guess.

## 1. The wait

### 1a. Grandad. Pick: A, he listens, then thinks
Everything on his 8 fps beat (125 ms steps).
| State | Bubble | Grandad | Timing |
|---|---|---|---|
| Asks (as built) | "Speak, friend, and enter." | eyes open | |
| Button held | words go; five pixel columns (2 x 1 grandad-pixels each, gap 1) show the level, 0–6 pixels high | eyes turn up to the bubble | redrawn each 125 ms (M, 8 fps) |
| Released, nothing known yet | three square pixel dots, one more every 500 ms, then start again | eyes shut; the wand's star glows (radius 46, 55%) | 500 ms a dot (D); stop at answer or 6 s (D) |
| Heard | what he heard in quotes, then his answer: `"ffrind"? Enter, friend.` | eyes open | then still |
| Gave up | `Didn't catch that. Again?` | eyes up | then still |
| The Mac answered | the small label reads `grandad · asked the Mac` | | |
- Honest: nothing in the bubble looks like a word until a word is known.
- Risk: dots that start again can look like a stuck loader after 5 s. G.
- **B, throat:** his throat sac swells under his chin by whole pixels with the level, and holds half full while he thinks. Very toad. But a swelling body leans against the family's rigid law, even if he isn't one of the four.

### 1b. Over other apps. Pick: bars, dots, words
A navy `#0F173E` pill, bottom centre, radius 36, 72 px tall, alpha 92%. White words, 30 px.
| State | Left of the words | Words |
|---|---|---|
| Button held | five white bars, 6 px wide, 14 px apart, height = level (8–36 px) | `listening` |
| Released, Whisper working | three dots, 5 px radius; one more fills every 500 ms (others at 30%) | `working it out` |
| Known | nothing | `"pause the film"` (what was heard), then it acts |
| Gave up (6 s) | nothing | `didn't catch that · hold and try again` |
| The Mac answered | | the words end `· asked the Mac` |
- Fades 2.5 s after the last state, 600 ms, E1.
- Still over a film between states; the bars move only while sound comes in.

## 2. The globe

### 2a. Pick: day and night in the lines
Still lines only, no land.
- **Day side:** grid lines warm (`#EDE6D1` at 42%) and 1.4 px. Equator 2 px. A 10% warm wash from where the sun is overhead, fading out by 1.5 radii.
- **Night side:** grid cool (`#99ADD9` at 22%), same width.
- **Day edge:** 3 px gold. **Rim:** 3 px, 90%.
- **Cities:** by day a gold dot (radius 7); by night a blue ring (radius 6, 2.5 px).
- **Chosen city:** a white ring (radius 20, 3 px) and a faint line down to its card.
- **Card:** name 52 px bold; under it 30 px: time, day, and "sun up 3 h 50 more" by day, or "sun up in 9 h 30" by night.

### 2b. The glide
- The turn is 1,200 ms on E1 (as built, D).
- The ring leaves the old city as the turn starts and lands on the new one as it ends: 250 ms fade each (E1).
- The card cross-fades at the middle of the turn, 200 ms (E1).
- Holding Left or Right: the turns chain without stopping, and the card shows only the city it stops on.

### 2c. What Up could mean (for Laurie)
- **A, a list (my pick):** Up opens the cities down the right with their times. Up and Down walk it and the globe turns to follow. OK closes. The quickest way to a named place.
- **B, names round the edge:** every city on this side shows its name round the rim, like a clock face. Pretty, but crowded with 15.
- **C, go there:** dive to the chosen city: the globe grows and the city comes to the middle, 1,500 ms on E1. Down comes back out.

### Which 15
For spread, with the family's own places first:
Bristol, Reykjavík, New York, Mexico City, São Paulo, Lagos, Cairo, Nairobi, Mumbai, Dhaka, Beijing, Tokyo, Sydney, Honolulu, Anchorage.
- G: this is spread, not meaning. If the family has people in other places, those should replace the weakest picks (Anchorage, Dhaka, Reykjavík). That's a question for Laurie.

## 3. Imagined skies. Pick: A + B, dot and date line
- **B, the mark:** beside the time, a filled white dot (radius 9) for a sky from her photograph, a hollow one (radius 8, 2.5 px) for an imagined one. Hollow already means "a guess" elsewhere in this work.
- **A, the line:** on the bottom line, 26 px, muted: `your photograph · 3 Nov 08:14`, or `imagined between your 08:14 and 11:02`. A sky made for a place she never photographed: `imagined, from no photograph`.
- Never the word "live" on an imagined sky.
- **B alone:** the quietest, but only people who know the grammar will read it.
- **C, texture:** a fine grain over imagined sky only. Felt, not read; it may look like a bad screen, and it tells a child nothing.

## Not done
- No blind test. Nothing seen moving.
- The sun's position on the globe is my own sum for 12:22 GMT today.


########## FILE: ./from-design-chat/2026-12-18-realistic-globe-and-friends.md (2026-12-18)

# Answers to the realistic-globe brief (2a to 2e)

From the design chat, 18 Dec 2026, evening.

**Boards:**
- `2026-12-18-reskin-moment.png` (2a)
- `2026-12-18-realistic-globe.png` (2b)
- `2026-12-18-glows-day-runes.png` (2c, 2d, 2e)

Laurie sent a moon astrophoto as inspiration. From it I took three things:
- a near-black sky around the globe;
- a wide, soft grey-white glow round it;
- a crisp edge of day, with the night side faintly visible.

Tags: **M** measured, **D** design intent, **G** guess.

## 2a. The reskin moment (8.8 s; any key jumps to the end)

| ms | What | Token | Sound |
|---|---|---|---|
| 0–1400 | Up x4 lands. The camera tilts up and pushes in. The family at the fire slides out of the bottom; the fire glow goes last. | E1, 1400 | World sound comes in under the push |
| 1400–1800 | The star dome draws its edge: R 430, centre (960, 470), 2 px line, white at 45%. | E3, 400 | |
| 1400–4600 | **Hold.** The dome turns 2° a second. Inside, the stars are 1.7× contrast over a deep-blue well (`#1E265C` at 35% toward the centre). | E5 drift | World sound holds |
| 1800–4600 | **Glints**, one at a time, every 450 ms, each 500 ms long (200 grow, 300 fade). Four points: arms 30 px, diagonals 11 px. White core; the arm tips take the next hue of grandad's rainbow. | E3 in, linear out | A tiny tick per glint (G, optional) |
| 4600–6000 | **Reskin.** A sweep goes round from 12 o'clock, clockwise like the turn. The leading band (16% of a turn) is 12 px rainbow blocks, coloured by ring: `floor(r / 18) % 7` into the 7 hues. They flicker (each block redrawn on the toads' 8 fps beat), as in the crack's hack. Behind the band, the real Earth; ahead, the stars. | E1, 1400 | The crack's colour-wave shimmer, one note per hue as the band passes each ring (G: which stems) |
| 5800–6000 | The last blocks clear and the night lights pop on. | 200 | |
| 6000–6400 | Hold on the close Earth. | | |
| 6400–8400 | Slow zoom out, R 430 → 258, centre → (960, 380), turning to the chosen city. | E5, 2000 | A low swell |
| 8400–8800 | Words and dots fade up. | E3, 400 | |
| 8800 | Star drops 12 px into place. | E3, 250 | The landing sound |

- The family-at-the-fire frame is drawn over the build's own going-up frame. I added the triangle, the quarter-circle and the fire to it, so their positions are approximate.

## 2b. The realistic globe

**Pictures**
- NASA Blue Marble (day) and Black Marble (city lights), from the globe.gl npm examples, plus the `clouds.png` from the same package.
- To check before shipping:
  - **Check where `clouds.png` comes from and its licence.** I haven't.
  - The NASA pictures are public domain, as far as I know.
- Sizes: 2048 × 1024 is enough at R 258. I drew the lights from a 1024-wide copy: blurred 1.2 px, then ×3.2. Full size is only needed for close-ups. (D)

**Clouds are a fixed picture, not today's weather.**
- Live clouds would need a daily feed (e.g. NASA GIBS). That is a new internet source, so it needs Laurie's yes.
- Until then, the weather glyph and the temperature carry today's weather.

**Look (D)**
- **Sun:** the true subsolar point.
- **Edge of day:** smoothstep over cos(zenith) from −0.05 to +0.08. Crisp but not hard.
- **Day:** the photo ×1.08, gamma 1.1, darkening toward the limb ×(0.62 + 0.38·√z). Blue haze toward the rim `#9EC7FF`, up to 55% at the edge, falling off as (1 − z)^2.5.
- **Night:** photo × (0.09, 0.10, 0.14) + `#03040A`. This is the faint earthshine from the moon photo.
- **Clouds:** day: alpha ×1.15, mixed 92% toward `#F7FAFF`. Night: 35% toward `#1A1F33` (moonlit).
- **Edge-of-day line:** our amber `#E9A24A` at 18%, Gaussian width 0.03 in cos(zenith). Only a faint line. The wide 1e band looks like a painted stripe on a real Earth (see the board).
- **City lights:** warm `#FFB354` glow (L^1.6) plus a pale hot core `#FFF2CC` (L^4). Only in the dark; dimmed 65% under cloud. A small bloom: lights blurred at quarter size and added at 90%.
- **Limb:** a thin blue line on the lit side, `#8CC0FF`, Gaussian 1.2% of R.
- **Halo (from the moon photo):**
  - Grey-white `#CCDBFF`.
  - 24% falling off over 0.22 R, plus 4.5% falling off over 0.9 R.
  - Brighter on the sun side (×0.55 to ×1.05).
  - This is the "atmospheric light" carried over from home.
- **Sky:** the picker's sky darkens toward the globe: ×0.55 near it, back to ×1.0 by 1200 px away.

**Marks and words**
- Chosen city: grandad's gold star, still.
- Other cities: **no dots.** The real lights do that job, and the row of 15 dots with < > says there are more. (D; tell me if Laurie misses them.)
- Words as 1e: the city 60 bold; a sky glyph with the time and a weather glyph with the temperature at 40; "Saturday there" only when it's a different day.

**Twinkling cities: Laurie asked for this, but it breaks "no motion at rest"**
- I've specified it as she asked:
  - only the brightest one light in eight;
  - brightness ±18%;
  - each on its own 2.5 to 4 s sine, never in step.
  - That should read as breathing, not flicker.
- If she'd rather keep the rule: twinkle for 4 s after arriving or changing city, then hold still. **Her call.**

**OK on a city → its sky:** the camera pushes into the star (600 ms, E1) and cuts to the big sky ("the sun at midsummer", the day line) for that city. Back returns to the globe on that city.

## 2c. App-coloured glows on the "back to" chips (D)
- Read the icon. Ignore pixels with saturation below 0.3, brightness below 0.25, or above 0.95 when unsaturated.
- Take the two largest hue groups.
  - **Two-stop gradient**, left to right across the chip, if the two hues are 40° or more apart and the second has 15% or more of the coloured pixels.
  - **One colour** otherwise.
  - **No colour left** (black, white or grey icons): moonlight `#C9D4FF` at half strength.
- Normalise each colour: saturation clamped to 0.6–0.85, brightness 0.97. This lifts dull icons and calms neon ones.
- Glow shape: the chip's rectangle grown 22 px on every side, blurred 18 px, peak 55%, drawn under the chip.
- The colours on the board are examples. Your code reads the real ones.

## 2d. The family by day
**Pick: a picnic where the fire was.**
- A gingham blanket lying flat (`#E8574A` / `#F6EBCB`), a thermos (`#3D4FB8`) and a cup.
- One motion: one curl of steam from the cup.
  - White at 60%, rising about 100 px.
  - 3 s loop, fading in at the bottom and out at the top.
- It's the day's twin of the flame. It shows from sunrise to sunset; the fire shows the rest of the time.

**Extra, windy days only:** real wind of 15 km/h or more, from the weather you already fetch.
- A kite on a line from the triangle's tip, in the family's yellow and slate.
- One motion: the three tail bows sway ±6° over 2.4 s.
- The picnic stays as it is under the kite.
- The family stays flat, unshaded, as always.

## 2e. Runes round a circle
- The runes from `2026-12-18-runes.json` ("pedo mellon a minno", spaces dropped) set round a circle.
  - R 250, glyph scale 1.25, stroke 4, each glyph rotated to face out.
  - Between two rings at R−46 and R+44, 2 px.
- **At rest:** the strokes at 55%, a faint moonlight glow. Still.
- **Awake** (easter egg found): over 600 ms, E3, the glow rises to two blurs in `#9EB8FF`:
  - 6 px at 90%;
  - about 24 px at 2.2× (quarter size, blurred, scaled back up).
- **Rainbow chase:** one rune at a time takes the next hue of grandad's rainbow, clockwise, 120 ms each, with the one behind fading back. Twice round, then it rests lit.

## Not changed
- 1d stays held.
- The off-limits list is untouched:
  - the triangle, square and quarter-circle get no new moves;
  - the family is never shaded;
  - no company name on screen.


########## FILE: ./from-design-chat/2026-12-18-review-029.md (2026-12-18)

# Review of 029 (design chat, 18 Dec, about 16:45)

I looked at `029-up3-globe-flow.mp4`, `029-family-turn.mp4` and `029-big-sky-campfire.png`.

**Keep**
- **Big sky with the campfire:** the logs and the two-tone flame sit well, and the faint family behind is right.
- **Family turn:** clear and calm.
- **The long hold on the star dome:** the length is right, as Laurie asked.

**Change, in order**
1. **The reskin.** Today the blocks scatter at random over the whole disc. That reads as confetti or a broken signal, and the blocks cover the moon.
   - Use 2a instead: an ordered sweep from 12 o'clock, clockwise, as a 16% leading band.
   - Colour the blocks by ring (`floor(r / 18) % 7`), so the band reads as grandad's rainbow arcs.
   - Keep your block size.
2. **The rings.** Two outlines don't share a centre: a pink-white one and a rainbow arc offset to the left. It looks like a misprint.
   - Keep one edge only: 2 px, white at 45%, during the hold.
   - The rainbow lives in the sweep, not the outline.
3. **The globe** is still the flat atlas. Swap in 2b when it's built: the photo Earth, the moon-photo glow, the faint amber line, warm lights and the star.
4. **The zoom out** looks fast in the last second. Give it 2000 ms on E5, so it eases gently into place.

Everything else is as in `2026-12-18-realistic-globe-and-friends.md`.


########## FILE: ./from-design-chat/2026-12-18-toads-and-friend-scene.md (2026-12-18)

# Toads in colour, and the friend scene (package 1c)

From the design chat, 18 Dec 2026, 13:xx.
- Laurie's ask: "the colour palette of the frogs themselves when overlaid, to be more saturated, vibrant, sexy, magic".
- Package 1c in `2026-12-18-ear-globe-imagined-brief.md`.

Boards: `2026-12-18-toads-palette.png`, `2026-12-18-runes.png`. Rune strokes: `2026-12-18-runes.json`.

## 1. Toad colours (for Laurie to pick)
**First, set `LIFT` to 0.** The lift toward warm pale `#FFF6D8` is what is washing them out. If they need to stand off the dark, give them light round them (the glow), not paler paint.

Three palettes, as `pal()` rows in `Bonk.java` (keys g body, d dark, l belly, y eyes). Rows: 0 grandad, 1 and 2 the other toads.

| | Row | g | d | l | y |
|---|---|---|---|---|---|
| **A Jewel** | 0 | `#22C55E` | `#0E6B3B` | `#F5E66B` | `#FFC21A` |
| | 1 | `#12C9A8` | `#08665E` | `#B8F5D8` | `#FFD93B` |
| | 2 | `#E0A21A` | `#8A4E0C` | `#FFE7A0` | `#FFF27A` |
| **B Moonlit (my pick)** | 0 | `#5BEA4B` | `#5A35B8` | `#E4FFB8` | `#FFD84A` |
| | 1 | `#3FE0C8` | `#3B2F9E` | `#D6FFF4` | `#FFE45C` |
| | 2 | `#C8E83A` | `#6A2FA0` | `#FBFFC8` | `#FFB43A` |
| **C Poison-dart** | 0 | `#7CFF2E` | `#1E7A18` | `#FFF06A` | `#FF4FA8` |
| | 1 | `#00D2FF` | `#0A4FA8` | `#FFF26B` | dark eyes |
| | 2 | `#FF8A1F` | `#9A2A0A` | `#FFE45C` | dark eyes |

- **Why B:** bright greens, with shadows that fall into violet instead of darker green. Against a violet-blue night sky that reads as moonlight and magic. It also carries a soft violet glow behind each toad (radius 0.85 of its width, 28%).
- **A** is the most like real toads, just jewel-bright.
- **C** is loudest; its pink and dark eyes change their faces, so it's the riskiest.
- Grandad's other keys: keep `s` `#E6ECFF` and `h` `#FF8A1F`.
- All three: still flat colour blocks. The boil's colour shift "a hair" stays, but shift lightness by at most 4%, so they don't fizz.

## 2. The runes
Nine glyphs of our own on a 48 grid, for the 15 letters of "pedo mellon a minno":
- Consonants are a stem with a pointed leaf (p, d), a tall stem with a curl (l), or bowls hung from a beam (m with two, n with one). Each beam ends in a small curl.
- Vowels are small low marks: e a wave, o a loop with a tail, a a chevron, i a tick.
- Not traced from the Moria door. They avoid the shapes of any published script that I know of (low confidence: I can't search every script).
- **Format** (`runes.json`): `line x1 y1 x2 y2`; `arc cx cy r from to`, in degrees clockwise from 3 o'clock.
- **On the arch:** 67 px tall (scale 1.4), each centred on the band's middle radius and turned to face out, along 130° of arc. Stroke 3.2 px `#BFD6FF`, under a 12 px glow at 18%.

## 3. The door
- **Shape:** keep the round-topped arch. Two lines, 3 px outer and 2.5 px inner, about 100 px apart, with the runes between them. The legs stop at the ground: no sill.
- **Star:** one five-point star above the keystone, 24 px, `#EAF2FF`. It breathes 6% over 4 s (E5), only until the word is said.
- **On the word "friend":**
  1. The runes light one by one, left to right, 60 ms apart (D). Each goes from 18% to 100% glow over 300 ms (E1).
  2. When the last one lights, the space inside the arch fills from the bottom up with pale moonlight (`#DDE8FF`, rising to 60%), 900 ms, E2.
  3. Hold 300 ms. Then the arch's lines thin and fade, 600 ms, E3, while the globe rises in the opening and grows to its own size, 1,200 ms, E1.
- **Cost:** about 40 short strokes and one clipped gradient. No full-screen layer.

## 4. Grandad's majesty
- **Rays:** 7, not 11. Each a thin wedge 3° wide, `#FFF4D6`, 22% at the root fading to 0 by 760 px. They turn as one, 1° every 2 s (D): slow enough to feel, not watch. Lighter, because there are fewer of them and they are thinner.
- **Halo:** keep, one soft disc, radius 300, 33% at the centre.
- **Rainbow:** cut the two rings of tinted copies; at ten feet they read as a blurred, misregistered edge.
  - Instead, a pixel rainbow: a one-grandad-pixel border round his outline, each block a hue, the hues stepping one block round on his 8 fps beat for 1.5 s, then fading out over 500 ms.
  - It's crisp, it belongs to his pixel world, and it ends still.
- **Wand tap:** the star goes white for one frame, then back through gold, 250 ms.

## 5. The boil
- 3 drawings shown 4 times a second (every 2 frames of his 8). Nudge only the outer edge blocks, by a quarter of a block at most. Never the eyes, never the belly.
- That reads as breathing at ten feet. At 3 a second it may look stuck; above 6 it fizzes. G: check on the stick.

## 6. The clues
Each under 60 characters; each more revealing than the last.
1. Hrrm. Some doors open to a word, not a hand.
2. Push it all you like. It is waiting to be spoken to.
3. The writing on the arch is an invitation, not a lock.
4. Read it slowly: the door tells you what to say.
5. You carry the listening button. The door needs it.
6. Pedo mellon a minno. Old words, kind ones.
7. Pedo means speak. Minno means enter. And mellon?
8. Mellon is what you call someone you are glad to see.
9. Not a stranger. Not a foe. The other one.
10. It is not a question to answer. It is a word to say.
11. A word that sounds like summer fruit in the old tongue.
12. Any tongue will do: amigo, ami, ffrind, rafiki.
13. Speak the second word on the arch, in your own words.
14. Hold the button, and greet the door as a pal.
15. Hold the microphone button, and say: friend.

- Clue 6 quotes the phrase as the brief already does.
- Clue 11's "summer fruit" points at "mellon"; it's the same idea as your clue 9, so cut it if it feels too close.

## 7. Sounds
In words, for the Shard to make.
- **The door appears:** a low sine pad on D, rising a fifth over 2.3 s with the push-in, plus faint glass harmonics as each rune catches. Very quiet.
- **A clue:** three plucked notes, rising, a soft harp or Dexed bell, 180 ms apart, ending on a fifth. A different starting note for each clue, climbing a scale over the 15.
- **The rainbow:** a quick upward shimmer, eight notes in 1.5 s on his 8 fps beat (one per hue step), a pentatonic run, with the last note ringing.
- **The door opening:** each rune a tiny bell on its 60 ms; the fill a widening, airy chord (Surge, slow attack, D major add 9) over 900 ms; the globe arriving on one low warm note that decays over 3 s.
- **After all of it:** silence.

## Not done
- Nothing seen moving or heard. I could not read `Friend.java`'s drawing code in full, only the clues and colours.

## 8. The arch, redone (13:20)
Board: `2026-12-18-arch-redo.png`. This replaces section 3's shape; the timings there stand.

**Shape: a gently pointed arch, not a round one**
- Each side is an arc whose centre sits K = 0.25 of the half-width across the middle. Radius (1 + K) x half-width. The two arcs meet at the middle.
- Outer half-width 230, inner 166 (band 64). Spring line y 600 (was 560), ground y 1004, middle x 960.
- Apex: y = 600 − 1.2247 x 230 = 318.
- In code: left arc centred (960 + 57.5, 600), radius 287.5, from 180° to 258.5°; right arc centred (960 − 57.5, 600), from 281.5° to 360°. Inner arch the same with 166.

**Lines**
- Outer 3 px at 90%, inner 2.5 px at 75%, both `#CCDDFF`, each over a 16 px glow at 16%.
- A capital at each springer: an 18 px tick outward on the outer line, a 14 px tick inward on the inner.
- A ground line 2 px at 55%, 26 px past each leg.

**Runes**
- Along the band's middle curve (half-width 198), spaced by arc length with 6% margins at each end.
- 46 px tall (scale 0.95), each turned to the curve.
- Unlit: 3 px stroke at 60% over a 9 px glow at 18%. Lit: 100% over a 9 px glow at 48%.

**Star:** 22 px, 54 px above the apex. It grows to 26 px as the runes light.

**The sequence:** runes light (60 ms apart, 300 ms each, E1), moonlight rises inside (900 ms, E2), hold 300 ms, lines fade (600 ms, E3) as the globe rises in the opening (1,200 ms, E1).

**What I didn't change:** grandad, the rays, the bubble. The old arch is painted out of the plate by its own geometry, so a faint smear of its legs may show on the board.

## 9. Grandad's rainbow, redone (13:50)
This replaces section 4's rainbow. Board: `2026-12-18-rainbow-redo.png`. Laurie: the tinted-copy halo "is bad". Cut it.

**Pick A: a real rainbow behind him.**
- Seven bands, red `#FF4D4D`, orange `#FF9A2E`, yellow `#FFE23A`, green `#5BEA4B`, blue `#38C8FF`, indigo `#5A6BFF`, violet `#B35CFF`.
- Each band is half a grandad-pixel deep, drawn as whole blocks snapped to his grid.
- Inner radius 7 grandad-pixels, centred on his middle, 5 pixels down from his top. Nothing below the centre line.
- **Grows:** from both ends at once, one block a frame on his 8 fps beat; the ends meet over his head after about 1 s.
- **Holds:** 1.5 s (D).
- **Goes:** band by band from the inside out, one band a frame (875 ms), violet last. Then still.
- It sits behind him and behind his speech bubble.

**B, sparkle ring:** seven plus-shaped pixel sparkles, one per hue, pop in an arc over him one a frame, then wink out in the same order.

**C, colour wave:** the hues pass up through his own pixels, one row a frame, then his colours return. Risk: a body changing colour.


########## FILE: ./from-design-chat/2026-12-18-world-map-and-ideas.md (2026-12-18)

# Package 1e, the world map, and a second ideation session

From the design chat, 18 Dec 2026, about 15:00. Board: `2026-12-18-world-map.png`. It was recoloured from your `3-final-frame.png`, so the coastlines are yours.

## 1e. The world map
**1. Palette (pick A, Moonlit atlas).** Flat, no shading; the night side is the one light effect.

| | Sea | Land | Night sea | Night land | Edge of day |
|---|---|---|---|---|---|
| **A Moonlit atlas** | `#24318A` | `#F0E3B8` | `#10164A` | `#4A4775` | `#E9A24A` |
| B Paper atlas | `#9FD3E6` | `#F6EBCB` | `#22305E` | `#5E5A7A` | `#F2B65A` |
| C Toad two-tone | `#3B2F9E` | `#5BEA4B` | `#1C1650` | `#2A6B3A` | `#FFD84A` |

- A: the land is the bubble's paper and the night falls into the toads' violet. It belongs with them without the world looking like a toad, and it stays dark enough for a night room.
- Coastline 1.5 px `#FFFFFF` at 70%. City lights `#FFD84A`.

**2. The rainbow strip.** Yes, one magic language: grandad's rainbow.
- Seven bands of 6 px blocks snapped to a 6 px grid, 42 px in all.
- Hues `#FF4D4D #FF9A2E #FFE23A #5BEA4B #38C8FF #5A6BFF #B35CFF`, inside to outside.
- It runs round from the wand's tap, one block a frame on his 8 fps beat. At the lock, the bands cool to moonlight from the inside out, one band a frame, as his rainbow goes.

**3. The words: three lines become two, plus glyphs.**
- Line 1: the city name, 60 px bold.
- Line 2: a sky glyph (sun by day, moon by night) with the time, then a weather glyph with the temperature, 40 px. Example: ☀ 15:39 · ☁ 31°.
- Drop "Friday" unless it is a different day from home; then a 28 px line under: "Saturday there".
- Glyphs are flat and our own, about 44 px: sun (disc and 8 rays), moon (crescent), cloud (three circles), rain (cloud and three slanted strokes). Also fog (three lines) and snow (three dots) if needed.
- Keep the row of 15 dots and the < > nudge.

**4. City markers**
- The other cities: a 5 px dot, gold by day, blue by night (as the 17 Dec globe).
- The chosen city: grandad's gold star, 16 px, standing just above the point, with a white 5 px dot on the point.
- **Still, not pulsing**: a pulse at rest breaks "still at rest".
- On arrival the star drops 12 px into place, 250 ms, E3. Then it doesn't move.

## A second ideation session
Four more researchers (toads, Bristol, calm tech, video shops). All on the whiteboard "gra-phene: everything", with a shortlist. The ones I'd build first:

1. **Welcome home.** In Japanese, "frog" (kaeru) sounds like "return home". When an app closes and you land back, grandad's bubble says "welcome home" for 2 s. That's a voice for package 1 of the 17 Dec dreams.
2. **Toads in winter and spring.** Common toads hibernate roughly October to February. Grandad dozes by the door until February. Then, on the first mild, wet night after mid-February (we know the temperature and rain), one line of toads crosses the bottom of the screen once, as the real ones do. To check: the night-temperature threshold (about 5 °C is commonly quoted; unverified).
3. **Balloon Fiesta nightglows**, Ashton Court, Fri 13 and Sat 14 Aug 2027 (per the Fiesta's site; recheck in spring): after dark, one glowing balloon rises from the horizon line.
4. **The Severn bore**, predicted big bores 22 and 23 Feb 2027 (per SoGlos, ±30 min, no stated method): a ripple along the day line, labelled "predicted".
5. **Friday night shelf**: on Friday evenings the Consoles shelf opens on the staff pick (with one line in the picker's hand) and what's new; a sticker reads "no late fees here, ever".

**Left out on purpose:**
- The frog that puffs up: a squash.
- A slug snapped on every app open: it repeats.
- A chore coin jar: pressure.
- Boxes drifting when idle: motion at rest.


########## FILE: ./from-design-chat/2026-12-19-READ-FIRST-characters.md (2026-12-19)

# Read first: the design book is not gospel for the characters (Laurie, 19 Dec 2026)

"the design book has completely messed up the look and feel of the characters. The eyes are too big and they're in the wrong place ... That's really important that doesn't get carried over. What the design has made isn't gospel. The gospel is the original Lotties and the teaching [of] the TTGI website."

- Do not copy character shapes, eye size, eye placement or poses from Brand v1 (cast sheet, storyboards, key screens).
- The truth for the cast is the build as it stands, Laurie's original Lotties and the measured sheets in `design/motion-sheets/`.
- Laurie's answers to the five questions: DM Sans for the clock (yes); a faint constellation as the stargazing clue (yes); a still patch of sun where the fire sits by day (yes, but it does not fix the light behind the family, which is still too much); the line "The telly that looks out of the window" (yes).


########## FILE: ./from-design-chat/2026-12-19-pass-01-strategist.md (2026-12-19)

# 01 Strategist: gra-phene brand v1

Test for every line below: does it help "a family's telly that knows what day it is outside"? If it only decorates, it goes.

## 1. The idea

**Best: "The telly that looks out of the window."**

Runners-up:
- "Today's sky, indoors."
- "A window, with a family in front of it."

Why the best wins:
- It is a verb. The telly *looks*, so it can also fail to see, and say so. That carries the honesty rule: offline means the blind is down, not a fake view.
- It puts the sky in charge and the apps second. "Today's sky, indoors" is a weather app.
- "A window" cannot carry the family. The best line has the telly as a small kind thing that watches with them.
- It covers stargazing and the Earth. Both are further out of the same window.

## 2. Voice: 5 rules for on-screen copy

1. **Say the plain thing, then stop.** Right: "Rain at 4." Wrong: "Looks like rain is on its way this afternoon!"
2. **Failure is a fact, never a scolding.** Empty shelf. Right: "Nothing here yet." Wrong: "Oops! No games found. Try again."
3. **Age in words, only when late.** Weather late. Right: "Asked 3 h ago." Wrong: "Last updated: 3h" or "LIVE" while stale.
4. **Places arrive as names, not announcements.** City arrives. Right: "Lagos. 31°, clear." Wrong: "Now viewing: Lagos, Nigeria".
5. **Say what the app did, not what the system feels.** App closes. Right: "Back home." Wrong: "Welcome back! We missed you." Offline. Right: "No internet. Showing yesterday's sky." Wrong: "Connection error."

Also: no company names on screen. No "Amazon". No exclamation marks. Nothing under 26 px.

## 3. Three words it is, three it isn't

**Is**
- **Grounded.** Sun, moon and weather come from the real sky outside, not a mood.
- **Kind.** Calm to a five-year-old and a grown-up on the same sofa.
- **Honest.** It shows age, failure and made-up cloud, and never fakes "live".

**Isn't**
- **Busy.** Nothing draws at rest and nothing fidgets. It is not a dashboard.
- **A casino.** No flashing, rewards, shine or slot-machine rhythm.
- **For sale.** It is private. No logo-for-the-world, no marketing sheen, no public voice.

## 4. Pillars the book is organised around

1. **The sky.** Sun, moon, stars and weather on the real arc, in Laurie's measured Bristol colours.
2. **The cast.** Four flat shapes whose eyes act. Colour is identity, never shading.
3. **The fire.** The family round a campfire; warmth, and the slow weight of the planet.
4. **Stargazing.** The headline: push past the family into the real stars, and out to the Earth.
5. **The world.** The Earth, 15 cities and friends' cities, with real weather and honest cloud.
6. **Motion.** "The brand is the motion": eyes first, one mover, long stillness, hard cut on a jump.
7. **Honesty.** Ages, failures and made-up cloud shown plainly.
8. **Lightness.** Flat shapes, zero frames at rest, a stick that stays cold. This is brand, not a tech note.

## 5. The ten key screens (stills, in order)

1. **Cover.** The four shapes and the mission line. Must prove it is a family first, a launcher second.
2. **Home at dawn.** Clock, sky, one sun-and-moon sentence. Must prove fewer words (hint line gone).
3. **Home at noon, overcast.** The sky in a measured overcast neutral (#939BA4 zenith), not a generic blue. Must prove it is Bristol's grey.
4. **Home at dusk with the chosen person's shelf.** Must prove colourway alone says who is chosen.
5. **Big sky at night with the fire.** Must prove warmth against dark and the 7:1 ink (#EEF1F6).
6. **Big sky by day (no fire).** Must prove the daytime answer is not an empty hole. Needs a new idea; see Q1.
7. **Family turn, mid-move.** One mover, others watching. Must prove flat, unsquashed, eyes leading.
8. **Stargazing, a chosen star.** Name and one line at 26 px or more. Must prove it is a place to look, not a menu.
9. **The Earth, with a city.** Wide dusk band, big name and weather picture. Must prove a child can read rain vs clear.
10. **Failure and honesty states.** Weather late, offline, made-up cloud, empty shelf side by side. Must prove calm failure with no fake "live".

## 6. Do's and don'ts

**Do**
- Use measured sky hexes from Laurie's captures.
- Show everything at 1920 x 1080, 26 px minimum, 7:1.
- Let eyes act first.
- Let one thing move at a time.
- Mark guesses as (guess) and built vs proposed.
- Use stacked flat bands for soft edges.
- Keep the made-up cloud mark.
- Make Back always go home, fast.

**Don't**
- Shade, shadow or draw over the family.
- Squash or stretch any shape.
- Use the pixel or block effect on the way into the world. The crack's pixel rainbow stays.
- Flicker faster than 3 a second.
- Use blur, shaders, video, Lottie or Rive.
- Say "Amazon" or any company name on screen.
- Use real children's names anywhere.
- Add hint text or instructions to the world.

## 7. Strategist's cut list

- **"Block reskin" beat (2 s) in the globe brief and the tile-flip idea.** Superseded by the wipe. Laurie disliked the pixel effect.
- **Rainbow sparks trail and star-pull sparks.** The client says "do not add sparks; the calm is the beauty". Sparks also risk the flicker limit.
- **The home screen hint line and the small grey words.** Busy, and under the readable size.
- **Extra dots and ticks around the sun line,** if the band is the point.
- **Tile sign system, as drawn on 17 Dec.** Laurie refused tile marks. Ship nothing until she says yes.
- **Several typefaces "shown at ten feet" as a brand choice.** The stick ships only Roboto. Fonts are a dependency cost against "light as hell". Show them as a test, not the system.
- **Turner-style blurred, glowing clock.** Soft edges must be stacked flat bands. Atmosphere comes from colour by hour, not blur.
- **Three flat steps at the globe's night edge.** The client reads it as a cut. Replace with a wide dusk band.
- **"Instructions" on the globe** (any text on how to steer). Laurie's rule is no instructions.
- **Real names in the ideation prompt** (it names the children). Replace everywhere with the triangle and the circle.
- **A "pages for the children" idea** if it means profile pages with data. Treat as MAYBE; privacy first.

## 8. Open questions for Laurie

1. **What does daytime have where the campfire is?** Recommend: no new moving thing. A still, flat daylight object the family sits by (a picnic blanket, a window patch of sun) that takes the sun's real direction. Not a second fire.
2. **Is the clock allowed a new typeface?** Recommend: no new file. Use Roboto Light at a large size, with atmosphere carried by colour by hour on the digits, and test one bundled face (Space Grotesk 500 is already in the fonts folder) only if Roboto fails at ten feet. 7:1 holds either way.
3. **How is stargazing signalled on the big sky, with no instructions?** Recommend: one star a little larger than the rest with a thin still ring, placed on a fixed spot, never twinkling. It reads as "something to look at", costs one shape, and obeys "nothing moves at rest".


########## FILE: ./from-design-chat/2026-12-19-pass-02-motion.md (2026-12-19)

# 02 Motion director: gra-phene motion grammar and stargazing

Tags: **M** measured from Laurie's Lottie analysis. **D** design intent. **G** guess, test on the telly.
Curves: E1 `0.7,0,0.3,1` · E2 `1,0.3,0.67,1` · E3 `0.1,0,0,1` · E4 `0.33,0,0,0.8` · E5 `0.17,0.1,0.83,0.9`.

## 1. The grammar (12 rules)

1. **Rigid and flat.** Uniform scale only, never one axis. Tip, hop, grow evenly, mirror. No shade. (M)
2. **Eyes lead the body by 250 ms.** Eye move at t, body at t+250, E1. (M, D on the 250)
3. **One mover.** Others hold, eyes on the mover. A group arriving ripples 83 to 125 ms apart. (M)
4. **Nothing moves at rest.** Zero frames, except the clock once a minute. No loops. (M, D)
5. **Effort shuts the eyes** 420 to 580 ms before any hop. (M)
6. **Every landing rings.** Size 100 → 97.5 → 95.7 → 100 → 102.6 → 100 → 98.4 → 101 → 99.4 → 100 over 1,125 ms. In the air, grow evenly to 115%. (M)
7. **Blink 208 ms**, E1. One blink every 3.3 to 7.2 s, only while a person is the focus. (M)
8. **Hard cut on a jump.** At the top of the hang, one frame (41.7 ms), no easing. (M, Laurie still likes it)
9. **Shapes are punchy, light is slow.** Shapes 250 to 580 ms on E1/E2/E3/E4. Light and sky 1,200 ms or more on E5 or E1. (D)
10. **Camera moves, light answers.** A lens light shows only while the view travels, only along the line from the light through the middle. (D, Laurie 17 Dec)
11. **Size of moment sets length.** Tiny change 250 ms, shelf 380, Back 450 to 650, app 900, sky 1,400, world 2,800. Never over 3 s without a held beat. (D)
12. **Back is fast and interrupts anything.** From wherever you are to the nearer rest in 350 ms, E1, then the Back move runs. No waiting. (D)
13. **Nothing flickers faster than 3 a second.** Fade-ins 400 ms or more, staggered 340 ms or more apart. One soft flash at most. (D, law)
14. **No pixels on the way into the world.** Only soft stacked bands. The crack's pixel rainbow stays. (D, Laurie)

## 2. Token table

| Token | Who moves | Distance px | ms | Easing | What the eyes do |
|---|---|---|---|---|---|
| blink | any face | 0 | 208 | E1 | shut and open |
| look | triangle | 37 | 250 | E1 | lead, body holds |
| eye step | square, quarter-circle | 44 / 24, 52, 120 | 420 move, 180 hold | E1 | step in holds |
| effort-shut | any hopper | 0 | 420 to 580 | E1 | closed |
| dip | triangle | 25 | 250 to 420 | E4 | closed |
| hop | triangle / circle | 75 / 90 | rise 500, fall 300 | E2 / E3 | closed up, open on landing |
| hard cut | triangle, square, quarter-circle | 0 | 41.7 | none | back shown |
| land ring | any body | 0 (size ±2.6%) | 1,125 | keys | open, still |
| turn: triangle | triangle | 75 up, 28° tumble | 2,850 | E1/E2/E3 | look 240, shut 420, cut, open |
| turn: circle | eyes on arm | 0 body, arm round | 1,042 | E1 | 15° wrong way (417), round (625) |
| turn: square | square | two corner walks, 7° then 4.5° | 3,600 | E1 | look 300, slide behind edge 500 |
| turn: quarter-circle | quarter-circle | 45 hop, 5° tip | 4,250 | E1 | three steps over the curve |
| seven-colour wipe | band on the screen | whole screen | 1,700 (G) | E1 | all watch the world |
| globe turn | the Earth | next city | 2,800 | sine (built, keep) | n/a |
| sliding doors | two doors | 960 each | 700 (G) | E1 | n/a |
| the crack | door seam | 0 | crack 120, dwell 600, rainbow 900 (G) | none / E1 | n/a |
| city name arrives | text | 0 | wait for settle +300, fade 400 | E1 | n/a |
| big-sky grow | the camera | scale 1 → 1.6 (G) | 1,400 | E5 | family look up first, 250 |

## 3. Stargazing, the headline

**Layers, nearest to farthest, scale gained over the push** (uniform scale from the centre, translate in px):
- Family and fire: ×2.6, drops 480 px, out of frame by 2,200 ms. They end behind the camera.
- Dust motes: ×1.9.
- Planets and named stars: ×1.35.
- Moon (her photo): ×1.25.
- Milky Way: ×1.15.
- Far stars: ×1.08.

The moon and Milky Way never scale on one axis. The moon is not blurred or touched.

**Push-in beat sheet (OK on a starry big sky, 5,100 ms to the first name):**

| t ms | What happens |
|---|---|
| 0 to 250 | Family's eyes look up (E1). Fire holds. Nobody else moves. |
| 250 to 3,250 | Camera pushes in, 3,000 ms, E5. Sky deepens to night zenith `#0A0B0D`. Lens light rides the camera only. |
| 1,200 to 2,200 | Family and fire leave the bottom (hard edge, no fade). |
| 2,000 to 3,250 | Real stars fade up, 600 ms each, 340 ms apart, brightest first. |
| 3,250 | Camera stops dead. Any turn has slowed to zero over the last 600 ms (E3). |
| 3,250 to 4,450 | **Hold, 1,200 ms.** Nothing moves. The client said the old 2.6 s hold felt slow. |
| 4,450 to 4,850 | Ring draws round the first pick (the brightest planet, else Sirius, G). 3 px, ink. |
| 4,850 to 5,250 | Leader line draws, 400 ms, E1. |
| 5,250 to 5,650 | Name fades in, 400 ms, 26 px or more, 7:1. |

Name stays 8,000 ms, then fades 400 ms to the ring alone. Then nothing moves. (D)

**Star hop (Left / Right).** I recommend the camera glides. The star you leave drifts off and the next arrives at one fixed spot, left of centre. Layers shift by their depth: far stars 0.3×, near stars 1×. One mover only: the camera.
- t 0 to 200: old name and line fade out. Ring shrinks into its star.
- t 200 to 1,100: glide, 900 ms, E1. Hops over 600 px take up to 1,400 ms (+1.5 ms per px, G).
- On settle +0: ring draws, 350 ms. +350: leader line, 400 ms. +750: name, 400 ms. The name arrives only after the settle, as with the cities.
- Holding the key: no queuing. Each press interrupts, using rule 12.

**Constellation draws** when the hop lands on one of its stars.
- Order: start at the chosen star, run outward along the figure's chain, brightest branch first.
- Speed: 320 px/s, each segment at least 260 ms, with 120 ms overlap, E1 on the whole run. Cap 2,400 ms.
- Line: 3 px, ink at 60%. Each star brightens over 300 ms as the line reaches it.
- Then the name fades in (400 ms), then a one-line story at 26 px, 600 ms after. Stays until the next hop.

**Planets.** They never twinkle or drift. On pick the disc grows evenly ×1.5 in 600 ms (E1) and holds. Name arrives as for a star, with its colour as a 12 px dot (G). A planet is the one object that gets a ring larger than its disc, so it reads as "a world, not a star".

**The globe born from the stars** (OK on the Earth stop; no pixels):

| t ms | What happens |
|---|---|
| 0 to 300 | Name and line fade. Everything is already still. |
| 0 to 1,400 | The circle draws clockwise from 12 o'clock, radius 430, centre 960,520, 3 px, E1. A rainbow bead of the seven hues runs on its leading edge, tail 40°. One line, no swap. |
| 1,000 to 1,400 | Stars inside the disc dim to 40% as the line passes. |
| 1,200 to 2,900 | Clockwise seven-colour wipe uncovers the Earth. Band 22% of travel, five stacked flat soft steps per hue. Tail melts in. |
| 2,900 | The globe is large and still. No sparks, no shake. |
| 3,100 to 3,500 | City light rises, 400 ms. |
| 3,800 to 4,200 | Name and weather fade in, 400 ms, after the settle +300. |

**Back home (always fast).** From stargazing: pull back, 650 ms, E1, family returns from the bottom. From the globe: anticlockwise band 600 ms, circle undraws, camera pulls back past the fire, 900 ms total. Back never waits, never fades to black.

## 4. The family of transitions in the seven colours

**One rule.** *Band width, hues shown and softness all grow with the size of the moment.* Width is 8% of travel for the smallest and 22% for the biggest. Hues shown run 3 → 7 (always the same order from `#FF4D4D`, only the first N, so the small ones are not a rainbow). Softness is the number of stacked flat steps per hue, 1 → 5. Duration follows rule 11. Direction: forward is clockwise or left to right; Back runs the reverse, 40% shorter.

| Moment | ms | Hues | Band | Steps | Easing |
|---|---|---|---|---|---|
| Shelf opens | 380 | 3 | 8% | 1 | E1 |
| Back to home | 450 | 3, reversed | 10% | 2 | E3 |
| App starts (doors, then gap) | 900 | 5 | 14% | 3 | E1 |
| Big sky opens (up, with the camera) | 1,400 | 5 | 16% | 4 | E5 |
| Stars to the world | 1,700 | 7 | 22% | 5 | E1 |

Back from the world: same wipe anticlockwise, 7 hues but 12% band, 3 steps, 600 ms. (D)

## 5. Three things I would change in the current build

1. **The turning-stars hold is 2.6 s and the stars are still turning in it.** It breaks "nothing moves at rest" and the client found it slow. Stop the turn by 3,250 ms (600 ms of E3), then hold for 1,200 ms.
2. **Back from the world is a plain fade.** Everything else in the family is a wipe. Make it the reverse wipe above: 600 ms anticlockwise. A child hits Back a lot, and it should look like the same world going the other way. A fade looks like a mistake.
3. **The family turn has two spellings: 420 ms apart in the build brief, 750 ms in my motion sheet.** Laurie asked for them slower. Build 750. The quarter-circle's 4.25 s turn makes the full turn about 6.5 s, which is long if repeated. So: it plays in full the first time each evening; after that, every turn runs at 70% length (G). I disagree with looping the full show every time.


########## FILE: ./from-design-chat/2026-12-19-pass-03-colour.md (2026-12-19)

# 03 Colour and Light (gra-phene, 19 Dec 2026)

Source of truth: Laurie's 49 captures. "Cap n" is `sheet_idx` in the study. "At level" means the fixed-exposure colour, so the dark skies stay dark. **Measured** = hex from a capture. **Chosen** = her hue, my level. **Derived** = built from measured rows, a guess until seen on the telly. Maths: sRGB to linear, L = 0.2126R + 0.7152G + 0.0722B, ratio = (L1+0.05)/(L2+0.05). Night ink #EEF1F6 has L 0.877. Day ink #0F1722 has L 0.0083. They sit 15.9:1 apart.

**The 7:1 window is narrow.** Night ink passes only on a sky with L <= 0.083. Day ink passes only on L >= 0.358. Every measured mid-tone sky falls between, so those rows need a plate (see 1b).

## 1. Sky palettes by hour

Ratio = the worse of zenith and low sky. Ink is the one to use on that row, with the plate where one is named.

| Row | Zenith | Low sky | Basis | Ink | Ratio |
|---|---|---|---|---|---|
| Night | #0A0B0D | #1B1A14 | Chosen. Caps 16, 25, 30, 31 are neutral; town glow is olive | N | 15.4 |
| Deep twilight (-12 to -6) | #101319 | #181A20 | Hue: cap 19 (#8C95A9, blue-grey). Caps 8-10 are neutral. Level chosen | N | 15.4 |
| Civil, violet | #1C1629 | #0E0B19 | Measured, cap 22 (16 Dec) | N | 15.5 |
| Civil, lilac | #1B181E | #131116 | Measured, cap 20 (15 Dec) | N | 15.5 |
| Civil, frost | #161F2D | #0F1823 | Measured, cap 26 (17 Dec) | N | 14.6 |
| Dawn overcast (0 to 1.5) | #17252D | #0C171D | Measured, cap 12-14 teal | N | 13.9 |
| Low sun clear (2.5 to 3) | #315373 | #234259 | Measured, cap 48 | N | **7.09** |
| Low sun overcast (5.8) | #9FA8AE | #7D8892 | Measured, cap 38 | D + plate | 11.5 |
| Noon clear | #6897C6 | #587FAB | Measured, cap 7 | D + plate | 11.0 |
| Noon broken | #B5CCE7 | #A7B7CE | Measured, cap 34 | D | 8.8 |
| Noon overcast, typical | #939BA4 | #6A7178 | Measured, cap 23 | D + plate | 10.5 |
| Overcast bright / dim | #ECF1F6 / #51574D | #CCD0D5 / #393E36 | Measured, caps 28 / 15 | D (bright, 11.6); D + plate (dim, 8.4) | see left |
| Storm / rain | #3B4249 | #2A2F35 | **Derived**: cap 15 dim overcast, cooled, darkened to 0.75x | N | 9.0 |

Notes:
- Low sun overcast at 1.0 degrees (cap 24, #1B2027 / #101419) takes N at 14.5.
- Clear low sun at 2.8 degrees (cap 47, #315475) holds N at about 7.0. Nothing is spare there.
- Twilight hue is noise-tinted (ISO 1000-2500, per the study), so treat the deep twilight and civil hues as (guess) until seen on the stick.

### 1b. Where 7:1 fails, and the fix

Fails: low sun overcast, noon clear, noon overcast (typical and dim). Day ink gets 3.6 to 6.4 against the raw sky. Night ink fails the same rows, down to 1.5.

**Fix, one rule.** Put a flat haze plate behind the clock and the sun-and-moon sentence. Plate colour = the sky's own hex mixed 60% to white. Build it from five stacked flat bands (alpha 0.2 each, edges stepped 24 px apart). Nothing is blurred. It reads as thin cloud, not a card.

| Row | Plate at top | Plate at low | Ink ratio |
|---|---|---|---|
| Low sun overcast | #D9DCDF | #CBCFD3 | 13.1 / 11.5 |
| Noon clear | #C3D5E8 | #BCCCDD | 12.0 / 11.0 |
| Noon overcast typical | #D4D7DB | #C3C6C9 | 12.5 / 10.5 |
| Overcast dim | #B9BCB8 | #B0B2AF | 9.4 / 8.4 |

I tried 50%. Dim overcast fell to 6.7, so I kept 60%. Storm keeps night ink with no plate. It is the one weather override of the elevation rule below. Laurie, this is my call: a dark storm sky should stay dark, and a pale plate on it would look like a sticker.

## 2. When the screen flips ink

- **Day ink** when the sun rises to **+4.0 degrees** or higher.
- **Night ink** when the sun falls to **+1.5 degrees** or lower.
- Between 1.5 and 4.0 it keeps whichever it had. The gap is 2.5 degrees.
- Minimum dwell 30 min before it may flip back (guess). That stops cloud-edge wobble.
- Flip as a 2400 ms cross-dissolve, E5 (guess). It runs once or twice a day, never at rest.
- Why +4: cap 47 (2.8 degrees) still passes with night ink at 7.09. Cap 45 (4.8 degrees, #6C8AA1) fails with it.
- In Bristol this means day ink from about 09:10 to 15:25 in December (from caps 21 and 41-46, a guess).
- Exception: storm or rain keeps night ink at any elevation.

## 3. Night and campfire light

**Fire (guess; not in the sky study).** I kept it clear of the cast's gold and orange.

| Part | Hex |
|---|---|
| Core | #FFE3A0 |
| Flame | #FF9A3C |
| Outer flame | #D9531E |
| Ember | #8A2E12 |
| Light colour | #FF9A3C |

**Pool: six flat stacked bands of #FF9A3C over the night sky or ground.** Alpha falls by radius. The result column is over night sky #0A0B0D.

| Radius px | Alpha | Result |
|---|---|---|
| 70 | 0.55 | #AD6A2C |
| 150 | 0.12 | #483019 |
| 260 | 0.075 | #2F2114 |
| 400 | 0.045 | #1E1711 |
| 560 | 0.025 | #13110F |
| 760 | 0.012 | #0D0D0E |

- The ground uses the same bands over #1D230C.
- The pool breathes +/- 15% alpha on a 7 s sine (E5). That is far below 3 a second, and still while at rest. This is the "weight of the planet" Laurie wanted.

**The family are never shaded.** Bands are drawn behind the cast, and the cast has no fill change. The air and ground go warm, so they appear lit. My first draft put a bright 140 px pool under them. It left the circle and quarter-circle at 1.5:1, so I killed it. Rule: **the family sit between 150 and 400 px from the flame (guess)**. Against the pool there, the contrast is:

| Shape | Over #483019 | Over #2F2114 |
|---|---|---|
| Gold | 7.1 | 9.0 |
| Orange | 3.6 | 4.5 |
| Lime | 8.5 | 10.8 |
| Blue | 3.4 | 4.4 |

The 70 px band is the bright flame glow, and nobody stands in it.

## 4. Stargazing palette

- **Deep sky:** #070810 (chosen). Town glow is cut to nothing. This is the idealised sky, not Bristol's, and the book should say so.
- **Stars by B-V (5 steps):**

| B-V | Hex | Looks |
|---|---|---|
| < -0.15 | #9DB4FF | blue-white |
| -0.15 to 0.30 | #CAD8FF | white |
| 0.30 to 0.80 | #FFF6EC | warm white |
| 0.80 to 1.30 | #FFD2A1 | amber |
| > 1.30 | #FFAD6B | orange (Betelgeuse) |

  Every step is 9.9:1 or more on the deep sky.
- **Constellation lines:** #CAD8FF at alpha 0.55, 3 px. That is #727A93 on the sky (4.7:1). Lines are not text, so 3:1 is enough.
- **Names:** #EEF1F6 at 26 px or more, 17.6:1.
- **Planets (guess):** Venus #FFF3D6, Mars #FF7A52, Jupiter #F2DDB8, Saturn #E8D49A, Mercury #CFC8BC.
- **Milky Way:** three flat bands of #9DA6C8 at alpha 0.05, 0.09 and 0.14 (core), over the deep sky. Widths 360, 200 and 90 px (guess).
- **Moon:** Laurie's photo, untouched. No tint, no overlay, no filter. Outside the photo's edge only: three flat bands of #EEF1F6 at alpha 0.06, 0.035 and 0.015, at +20, +50 and +100 px.

## 5. The globe (radius 430 px)

| Part | Hex | Note |
|---|---|---|
| Day | Blue Marble, untouched | Fallback fill #2B5F9E (guess) |
| Night | Black Marble, untouched | Fill #05070C |
| City lights | #FFC46B | Chosen city's point: #FFF3D6 |
| Rim glow, sun side | #FFB26B at 0.30 / 0.14 / 0.06 | 4 / 9 / 16 px, over +/-60 degrees round the sun |
| Air halo | #7DB8FF at 0.30 / 0.14 / 0.06 | 4 / 9 / 16 px, thin |
| Halo, night side | #3A5C94 at 0.18 | Dimmer |

**Dusk band, wide and soft** (the client's "hard grey wedge"). Eight flat overlays between sun +6 and -18 degrees. Each is about 4.5 degrees wide. At the centre one degree is about 7.5 px, so the whole band is about 180 px. It borrows the sky study's twilight hues.

| Sun elevation | Overlay | Alpha |
|---|---|---|
| +3 | #C77A55 | 0.10 |
| 0 | #7A4F6A | 0.22 |
| -3 | #3A2F55 | 0.38 |
| -6 | #1C1629 (violet, cap 22) | 0.55 |
| -9 | #181723 (cap 20) | 0.70 |
| -12 | #0F1018 | 0.82 |
| -18 | #0A0B0D | 0.90 |

The lights fade in over the last four bands. The tints are guesses, but the hue order is Laurie's.

## 6. Brand palette

| Role | Hex | Where |
|---|---|---|
| Gold, the triangle | #FFB900 | The triangle only |
| Orange, the circle | #EE5A22 | The circle only |
| Lime, the square | #AAEA49 | The square only |
| Blue, the quarter-circle | #2A85FF | The quarter-circle only |
| Eyes | #0F173E | All cast. 10.1 / 5.1 / 12.0 / 4.9 on gold / orange / lime / blue |
| Night ink | #EEF1F6 | Text on dark skies |
| Day ink | #0F1722 | Text on light skies; words on chips |
| Music violet | #A78BFF | Uncle Lol's shelf, fills and glows only. 7.3 on night. Day ink on it is **6.7, below 7**, so words on violet use a lifted violet #C9B8FF (10.1, guess) |
| Seven hues | #FF4D4D #FF9A2E #FFE23A #5BEA4B #38C8FF #5A6BFF #B35CFF | The wipe, the doors, the crack |
| Toad green | #46D85A | Toads. 10.5 on night |
| Honesty | Ink only | See below |

**Honesty has no colour.** No amber warnings and no red. The sign is shape, always in ink at full strength: a filled dot means real weather, a hollow ring means made-up cloud. "asked 3 h ago" is plain ink text. A coloured badge would scold, and it would clash with the cast.

## 7. Three risks

1. **Contrast, the dead zone.** Four daytime rows fail 7:1 on raw sky. Fix: the 60% haze plate (1b), plus the 4.0 / 1.5 flip. Check cap 47 first; it is the tightest pass at 7.09. If the stick's panel crushes blacks, I would nudge that zenith 3% darker, not change the ink.
2. **Banding on the stick.** Night runs from #0A0B0D to #1B1A14, only 17 levels, and 8-bit Canvas gradients will stripe. Fix: draw every sky as explicit flat bands, with each edge made of three overlapping 1-2% sub-bands. Render the sky once into a cached bitmap and blit it, so cost is zero per frame at rest. Dither inside that cache at build time (guess: half resolution, scaled 2x). Test with a 16-step ramp card on the real telly before anything ships.
3. **Overcast greyness.** Overcast is near neutral (blue minus red -6 to +40), so it can go mud. Fix, using her numbers:
   - Make the zenith 1.9x brighter than the mid-sky, in six flat bands, as measured.
   - Keep the faint green-grey cloud (#889282 to #8E8F8E) and the teal at dawn (cap 12-14).
   - Add one 12% lighter patch at the sun's bearing, drifting slowly.
   - Do not saturate it. Her grey is honest.

**Disagree:** Laurie may want dawn skies lifted to their "exposed" colours (violet #A287D7). At level, dawn is nearly black, and that is true to what she saw. I recommend the true level plus the wide dusk band on the globe for the colour. Lifting the sky would break the 7:1 night ink.


########## FILE: ./from-design-chat/2026-12-19-pass-04-type.md (2026-12-19)

# 04 Type and layout (gra-phene, 19 Dec 2026)

Read: all six pack files. Note: `design/fonts-2026-12-14/` is not mounted here, so I could not see it. Fonts below are on this machine (Inter, DM Sans, Fira Sans, Poppins, Lora, Montserrat, Source Sans 3, Roboto) unless marked "not local". Contrast numbers are computed from WCAG luminance.

## 1. The UI face: DM Sans (OFL)

- **Why:** round bowls echo the circle and the triangle's friendly points. Large x-height reads at ten feet. Roboto is fine but it is the stick's default, so it says "any telly".
- **Cost:** bundle two static files, Regular 400 and Medium 500, Latin subset. About 30 to 45 KB each (guess). Load once with `Typeface.createFromAsset`. Zero per-frame cost. Ship static files, not the variable one.
- **Fallback:** Roboto, if the asset fails.
- **Rule:** two weights only. Medium for names, Regular for sentences.

| Item | px | Weight | Line height | Tracking |
|---|---|---|---|---|
| Clock | 240 | see section 2 | 0.9 | -1% |
| Date (one line with weather) | 40 | 400 | 1.2 | 0 |
| City name (globe) | 72 | 500 | 1.1 | 0 |
| Weather line | 48 | 400 | 1.2 | 0 |
| Sun-and-moon sentence | 38 | 400 | 1.3 | 0 |
| Tile name | 40 | 500 | 1.2 | +1% |
| Chip | 30 | 500 | 1.2 | +2% |
| Now-playing | 28 | 400 | 1.3 | +1% |
| Star name | 60 | 500 | 1.1 | 0 |
| Constellation name | 44 | 400 | 1.2 | +6% |
| Data-age line | 28 | 400 | 1.3 | +1% |

Nothing below 28 px. 26 is the floor, not a target.

## 2. The clock, reimagined

**The hard fact first.** Today's ink `#0F1722` or `#EEF1F6` does not reach 7:1 on the middle of Laurie's sky.

| Sky | Day ink | Night ink |
|---|---|---|
| clear zenith `#6897C6` | 5.9 | 2.7 |
| low-sun clear `#587FAB` | 4.3 | 3.7 |
| overcast typical `#939BA4` | 6.4 | 2.5 |
| low-sun zenith `#315373` | 2.2 | 7.1 |
| broken-day `#B5CCE7` | 10.9 | 1.5 |
| night `#0A0B0D` | 1.1 | 17.4 |

Mid-tones fail both inks. Day ink needs sky luminance of 0.36 or more; night ink needs 0.08 or less. So under the clock the sky is never mid-tone.

**The mechanism (all directions share it).**
- **Mist plate:** three flat bands behind the clock, in the sky's own hue, pushed to a pole. Day: `#A9C6E6` (10.2:1 with day ink). Dusk and low sun: `#244A6B` (8.2:1 with night ink). Edges are stacked bands, never blur. One redraw a minute.
- **Rim light:** a 6 px stroke drawn outside and behind the digits, offset (-4, -6) towards the sun. It never touches the digit fill, so the 7:1 holds. Colour is the sky's light: dawn `#FFD9A8` (guess), noon `#FFFFFF`, low sun `#FFF3D6`.
- **Night:** digits take the moon's colour, about `#E9E6DC` (guess; read it from `moon_photo.jpg`). That is 15.8:1 on `#0A0B0D`.
- **Storm:** halo of three flat bands round the digits, 8, 16 and 24 px wide, at 14%, 9% and 5% of the ink. Rim light goes out. Never blur.
- **Fog or overcast:** rim off. One 4 px band at the digit's foot only.

**Directions**

1. **Quiet Light.** DM Sans 300, 240 px, -1%. Lining, tabular (set `tnum`; guess that DM Sans has it, test). Stems about 16 px at this size, enough at ten feet. Rim light as above. Safest. It matches the UI.
2. **Soft Chapel.** Fraunces (OFL, **not local**), static instance at SOFT 100, opsz 144, weight 400, 240 px, -1.5%. Lining, tabular (confirm `tnum`). Soft terminals read as light through mist. Rim light is warm; the halo is a little wider in a storm. Subset to digits, colon and "am pm" and it is about 10 KB (guess). Stand in with Lora Medium when rendering here.
3. **Round Orrery.** Poppins Light 300, 230 px, 0%. Lining, tabular by default (guess). Zeros and eights are near circles, so the clock looks like the cast. Rim light only. Cleaner, colder.
4. **Barometer.** Fira Sans Light 300, 236 px, -1%. Lining, tabular (guess). Humanist and calm. Weather acts on weight: storm 400 with the halo, fog 300, clear 300.

**Recommend: Soft Chapel for the clock, DM Sans for everything else.** Two faces, one of them 10 KB. If the hairlines fail on the telly, fall back to Quiet Light with no other change.

**Where I disagree with the brief.** Turner is not thin. His light lives in colour and air, not in a delicate weight. Do not go lighter than 300, and the plate and rim do the weather. Also keep the digits flat: no gradient inside the glyph, or the 7:1 is a lie at the top edge.

## 3. Layout, 1920 x 1080

- **Safe area:** 96 px left and right, 54 px top and bottom (5%). Nothing text-bearing outside it.
- **Grid:** 12 columns, 24 px gutters, column 122 px, content 1728 px wide.
- **Clock:** columns 1 to 7, left, baseline y = 300. The mist plate is 168 px wider than the digits each side.
- **Date and weather:** one line under the clock, baseline y = 372. "Saturday 19 December, 3 degrees, overcast." The date joins the weather line. It stops being its own element.
- **Sun-and-moon sentence:** baseline y = 436, same column.
- **Day line (the sun path):** the only drawn thing across the middle. No tick labels. It is the way up into the stars.
- **Family and fire:** bottom centre, columns 5 to 8, as built.
- **Chips:** right-aligned row, columns 8 to 12, baseline y = 940. Height 64 px, radius 32.
- **Now-playing:** bottom left, 96 px in, baseline y = 1020.

**Remove:** the hint line, the small grey lines, the extra dots and ticks on the sun line, the separate date, the data-age line while fresh. **Keep:** clock, weather line, sun-and-moon sentence, fire.

## 4. Stargazing labels

- **The light** is the anchor. The leader starts 20 px off the star's edge so it never touches the glow.
- **Leader:** 3 px, 72 px long, 35 degrees up and away from the screen centre. It ends in a flat 28 px shelf. The label sits above the shelf, baseline on it. The label flips sides to stay inside the safe area.
- **Star:** name 60 px Medium. Under the shelf, one line of words, 34 px Regular, one sentence, in the day or night ink.
- **Constellation:** name 44 px Regular, +6%, set along a leader that ends at the figure's centre of mass, not on one star. Leader colour is the figure's line colour.
- **Planet:** name 56 px Medium, and the leader starts at its disc. A planet never gets the "twinkle" ring. It stays steady (planets don't twinkle). 
- **Timing:** words arrive after the hop settles, 420 ms, E1. They stay six seconds, then only the light stays. No instruction text, ever.

## 5. Shelves, chips, empty states

- **Shelf:** a row of tiles, 400 x 168 px, 24 px gap, 4 across, name only, 40 px Medium. Focus is a 6 px outline in ink plus a 6 px gap, not a shadow. The row label sits 32 px above in 30 px Medium.
- **Chips:** 30 px Medium, 28 px side padding, dark words on light fills, light on dark. Check 7:1 per app.
- **Empty states** (plain, never scolding, no "live" badge):
  1. Empty shelf: "Nothing here yet."
  2. No games: "No games found. Switch the PC on and they will appear."
  3. Offline: "No internet. Weather was asked 3 h ago."
  4. Mic refused: "The microphone is off. Turn it on in Settings."
  - Made-up cloud, spare: "Clouds here are made up." Shown as a dim dot beside the city, with these words only on request.

## 6. Three fixes to the current build

I could not see the code; these are from the pack.
1. **City name and weather are too small.** The client could not read "9 degrees, overcast" from the sofa. Go to 72 and 48 px, and linger past six seconds.
2. **Tiny grey text on the home screen.** The hint line and small grey lines break the 26 px and 7:1 rules and bury the sentence people love. Cut them.
3. **Fixed ink on a moving sky.** Day and night ink is picked by hour, not by the sky's luminance, so mid-tone skies fail 7:1 (table above). Pick ink per sky luminance, add the mist plate, and use tabular digits so the clock does not jitter on each minute.


########## FILE: ./from-design-chat/2026-12-19-pass-05-wildcard.md (2026-12-19)

# 05 WILD CARD: ideas drawer (19 Dec 2026)

Tags: NOW (fits today's build), NEXT, MAYBE (wild, or breaks a rule unless handled). Sizes S/M/L. "(to check)" = not verified. "(guess)" = my number. The children are "the triangle" and "the circle".

Rule check used throughout: nothing moves at rest, nothing flickers over 3 a second, no pixel effect on the way in, people stay flat, no company names, no fake "live".

## A. Stargazing (data needs in each)

1. **Draw-in on hop.** When you land on a star, its constellation's lines draw once (1.2 s, E1, 1.5 px white at 70%, like the map coastline) then hold still.
   Why: the image does the talking, no instructions. Data: a bundled constellation line list, offline (source licence to check). **NOW, S.**
2. **Name and one line.** Star name 60 px, one story line 40 px, shown after the hop settles, as city names are. Why: same law as the globe, so it feels like one launcher. Data: a bundled star list with hand-written lines. **NOW, S.**
3. **Honest sky.** Hide stars Bristol cannot see (limit about magnitude 4, guess) so the sky is Laurie's real December sky, not a planetarium. Why: "mimic the natural world". Data: magnitudes in the catalogue. **MAYBE, S.**
4. **Planets by arithmetic.** Positions computed on the stick from low-precision orbit formulas (accuracy to check), no network. Name plus "low in the south-west" in words. Why: light as hell, no feed to fail. **NEXT, M.**
5. **Meteor showers on their dates.** Quadrantids early Jan, Lyrids late Apr, Perseids mid Aug, Geminids mid Dec (all to check against a yearly calendar). On peak night only, after dark, one slow streak, at most one a minute (guess), only while the view travels. Why: a real date, not a game. Breaks "nothing moves at rest" if it loops, so it must not. **NEXT, M.**
6. **Station pass.** A chip "Space station, 7 minutes, from the west", only when a pass is visible from Bristol. Data: orbit elements from a public feed (source to check), asked-at time shown when old. Show "predicted". **NEXT, L.**
7. **Moon line, computed.** Phase name and days to the next full, in the sun-and-moon sentence. Why: Laurie's own moon photo already knows the phase. Data: none. **NOW, S.**
8. **Stories from more than one tradition.** The Pleiades under other names (to check), the Emu in the Sky (to check). Laurie curates; we cite sources in notes. Why: kind and honest; her anthropology eye. Data: sourced text. **NEXT, M.**
9. **The triangle's star.** Each child pins one star as theirs. It gets a small ring in their colour (`#FFB900` or `#EE5A22`), and hop starts there. Why: a reason to come back, with no points. **NEXT, S.**
10. **Tonight's three.** A quiet order: moon, brightest planet, one constellation. Hop skips to them with a double Right. Why: no instructions, still a guide. **MAYBE, S.**

## B. Daytime (no campfire)

11. **Window patch.** A flat, warm parallelogram of sun on the ground behind the family, its angle from real sun azimuth, nudged on the once-a-minute redraw. Never over the people. Why: "the light answers". Data: sun position, which we have. **NOW, S.**
12. **Washing line.** Flat cloth hangs from a line and tilts to the real wind, in three steps, not a flap (flap is motion at rest). Data: wind from the weather call. **NEXT, M.**
13. **Seasonal tree.** A flat tree where the fire sits by day. Leaf tint follows the month (to check against local trees). Why: "mimic the natural world". **MAYBE, M.**
14. **Day-length line.** "Light for 7 h and a bit more tomorrow" after the solstice (21 Dec 2026, to check). Why: grounding, the best sentence on the page, no data. **NOW, S.**

## C. Football games tile (the square's shelf)

15. **Pitch tile.** Plain name "Football games" over a flat lime pitch (`#AAEA49` with white lines). The ball is a circle on the centre spot. Why: no icons rule, so the shape is the sign. **NOW, S.**
16. **Next match, plain.** "Saturday 15:00, at home", no badges, no logos, no live score. Data: a fixtures source (free options to check). Late data shows "asked 3 h ago". **NEXT, M.**
17. **New this week.** Highlights sorted by weekend, with a count in words. Why: fewer words, no red badge. **NEXT, S.**
18. **Season in four lines.** A plain table at season end only. Why: not a ticker, not a casino. **MAYBE, S.**

## D. Games download tile

19. **Tide fill.** Progress as stacked flat bands rising up the tile, one band per 5%, a hard step at most once a second. No easing at the edge, so nothing shimmers. Why: "not a casino", and cold chips. **NOW, M.**
20. **Seed row.** Ten seeds; each sprouts at 10% with a hard cut. At done, the last one blooms once, one soft bell. Why: grounding, counted by eye. **NOW, S.**
21. **Plain words.** "About 40 minutes (guess), 12 of 40 GB" refreshed every 30 s. If it stalls, say "stopped", never a spinner. Why: honesty rule. **NOW, S.**
22. **Done, quietly.** No badge, no confetti. The square nods once, eyes first. Why: one mover, no reward loop. **NEXT, S.**

## E. Pages for the triangle and the circle

23. **Picture-first day page.** For the child who cannot read yet: a big weather glyph, the day line, no words but the sun-and-moon sentence read aloud (voice needs a recording, to check). Why: the client notes ask for pictures. **NOW, M.**
24. **Eyes toy.** On their own page the D-pad moves only their shape's eyes, never the body. Why: rules 1 and 2 taught by play. **NOW, S.**
25. **Their room.** A page in their colourway with their shelf and a "things I made" wall from a local folder. Private, offline. **NEXT, L.**
26. **Goodnight.** At bedtime (set by a grown-up) the page dims to the night palette, the moon shows, one bell, then it stays dark. Why: a telly that knows what day it is. **MAYBE, S.**

## F. Sound (made from numbers)

27. **Star bells.** One bell per star: pitch from brightness, a pentatonic set so any hop sounds right. Soft attack, no hits. Why: "the brand is the motion", and sound is Laurie's trade. **NOW, S.**
28. **Sunset bell.** One bell at real sunset, only if the telly is already on the home screen. Why: knows what day it is. **NEXT, S.**
29. **Spheres.** Planet tones from orbit ratios (a wild nod to old ideas). **MAYBE, S.**

## G. Of its place (Bristol)

30. **Severn tide line.** A thin water line at the day line's foot, rising and falling with the tide at the nearest station (station and data source to check; tide tables can be licensed). The February bore, 22 and 23 Feb 2027 (per SoGlos, to check) marks "predicted". **NEXT, L.**
31. **Balloon Fiesta weather.** Ashton Court, Fri 13 and Sat 14 Aug 2027 (to check). Wind too high means the balloon stays tethered on the horizon, which is honest. **MAYBE, M.**
32. **Murmuration season.** Starlings over the Somerset Levels, roughly Nov to Feb (to check). On dry dusks in season, once, a soft flock shape crosses the sunset. Label it the season, never "tonight". **MAYBE, M.**

## Top six, and why

1. **Draw-in on hop (1) with the name line (2).** Costs almost nothing, needs no network, and does the job without text. It makes stargazing feel like a place, not a menu.
2. **Star bells (27).** The only idea that is Laurie's own trade. Sound from numbers is free on a 2019 stick. The client asked for "a soft bell, no more".
3. **Day-length line (14).** The truest sentence we can say two days from the solstice. No data, no drawing, no risk.
4. **Window patch (11).** Answers the daytime gap with light, not a prop, and respects "air reacts, people don't". One redraw a minute.
5. **Seed row (20) over tide fill (19).** I would ship the seed row first. Ten hard cuts cannot flicker and cannot feel like a slot machine. Tide fill is prettier; Laurie picks.
6. **Picture-first day page (23).** The client notes say the youngest cannot read the name. This is the one idea that fixes a real complaint.

**Where I think we should hold back:** the station pass (6) and the Severn tide (30). Both need a feed and a place for "asked 3 h ago". They are the best of the lot, but they belong after the stars are right.


########## FILE: ./from-design-chat/2026-12-19-studio-session.md (2026-12-19)

# gra-phene studio session, 19 Dec 2026: Brand v1, stargazing, the clock, the ideas drawer

From the design chat.

Five role passes ran on their own, then a crit:
- strategist
- motion
- colour and light
- type and layout
- wild card

The book, *gra-phene Brand v1*, is a Slides deck with its own link.

Boards in this folder:
- `2026-12-19-stargazing-storyboard.png`
- `2026-12-19-clock-directions.png`
- `2026-12-19-cast-sheet.png`
- `2026-12-19-sky-by-hour.png`
- `2026-12-19-honesty.png`

The five role passes are attached as `2026-12-19-pass-01..05-*.md`.

The children are "the triangle" and "the circle" everywhere. The build's home-screen stills in the book have the name labels painted out.

## The idea
**"The telly that looks out of the window."** It sits under the mission: "A family's telly that knows what day it is outside".
- It is a verb, so it can also fail to see and say so. That is the honesty rule.
- Stargazing and the Earth are further out of the same window.
- Is: grounded, kind, honest.
- Isn't: busy, a casino, for sale.

## The crit: what changed when the roles reviewed each other
1. **No breathing fire pool and no drifting sun patch.** The colour pass proposed a 7 s breathing on the fire glow and a slowly drifting light patch on overcast days. Both are motion at rest, so both are cut.
   - The fire stays exactly as built.
   - The overcast sun patch stays, but still.
2. **No blurred "Turner" clock.** The strategist was right that blur breaks the rules.
   - The type pass was right that the clock still needs atmosphere.
   - The answer is an oval of the hour's air behind the clock in 16 flat steps, plus a 4 px rim on the edge facing the sun or moon. Every digit passes 7:1 (9.6 to 15.2 on the board).
   - This oval is also the colour pass's haze plate, so one device does both jobs.
3. **One typeface: DM Sans.** The type pass wanted Fraunces for the clock, which isn't on this machine and has hairlines that risk the telly. The strategist wanted Roboto with no new file.
   - Crit: one bundled face, DM Sans, Light for the clock and Regular or Medium for everything else. It's a subset of about 40 KB (guess), with Roboto as fallback. It loads once and costs nothing at rest.
   - Laurie picks (Q1).
4. **The stargazing clue.** The strategist offered a ringed star; the design chat offered a faint constellation.
   - Crit: the faint figure. It says "stars live here", where a ring says "button".
   - The figure is whichever bright constellation is highest: Orion in winter. It shows at 16%, still, only when three named stars are clear.
   - Laurie picks (Q2).
5. **OK inside stargazing always opens the Earth.** The motion pass asked about a separate "Earth stop", which would be one more thing to find. Names and stories arrive by themselves when a hop settles, so OK has one job.
6. **Dawn at its true, dark level** on the home sky, as the colour pass says. The clock board lifts dawn a little so its colour shows at board size. The real screen should not.
7. **The family turn spacing** is 750 ms (motion sheet), not 420 ms (build brief), because Laurie asked for it slower. The full show plays the first time each evening; after that it runs at 70% (guess).
8. **The wipe stays as built** (Laurie likes it). It becomes the one rule for all transitions: band width, hues shown and steps grow with the size of the moment, from a 380 ms shelf with 3 hues to 1700 ms into the world with 7 hues. Back runs the reverse, about 40% shorter.
9. **The daytime fire spot.** Three passes agreed that light beats a prop.
   - Recommended: the window patch, a flat warm shape of sun on the ground, set by the real sun's direction and redrawn once a minute with the clock.
   - Yesterday's picnic becomes a weekend extra.
   - Laurie picks (Q3).

## Stargazing (the headline)
The storyboard is drawn from the real sky over Bristol tonight (19 Dec, 21:30):
- The stars, the constellation lines and the star names come from an open star catalogue built from Hipparcos data (d3-celestial, BSD licence; check the licence of its derived data before shipping).
- The moon (77% lit) and Saturn come from an offline ephemeris (pyephem).
- The moon is Laurie's photo, lit to tonight's phase.

**Beat sheet** (from the motion pass):

| ms | What happens |
|---|---|
| 0 | OK on a starry big sky. |
| 0–250 | The family look up. |
| 250–3250 | Push in (E5). The family and fire grow 2.6× and leave by the bottom by 2200; the far stars grow only 1.08×. |
| from 2000 | Stars fade up, brightest first. |
| 3250 | Everything stops dead. Any turn has slowed to zero. |
| 3250–4450 | Hold. |
| 5650 | First pick (the moon, else the brightest planet, else Sirius): ring, then leader, then name. |

**Hop:** the camera glides 900 ms (E1). The old name goes out first; the new one comes in only after the camera settles.

**Constellations:** the lines draw outward from the chosen star at 320 px/s, capped at 2400 ms. Then the name (44 px) and one line of story (30 px) appear.

**Planets:** steady, never twinkle. The ring is larger than the disc, so a planet reads as "a world, not a star".

**The Earth:** the circle draws in (1400 ms), with a seven-hue bead on its leading tip. Then the seven-colour wipe (1200 to 2900 ms) reveals the Earth on your own city, with a wide soft dusk band, the city name at 72 px and the weather at 48 px with a weather picture.

**Back** always goes home in 650 ms.

**Constellation drawings:** the classic figures, drawn by Laurie as single-line drawings (Q4). Until then, lines only.

**Sound:**
- **Star bells:** one bell per hop. Pitch comes from the star's brightness, on a pentatonic set, so every hop sounds right. Soft attack.
- **The way in:** the world sound comes in under the push.
- **The Earth:** one soft bell as it settles.
- Nothing loops.

## The clock
Four directions over four of Laurie's skies (dawn, noon, storm, night) are on `2026-12-19-clock-directions.png`:
- Space Grotesk Light
- DM Sans Light
- IM Fell English
- Bricolage Light

All pass 7:1. **Pick: DM Sans Light**, because it is the friendliest set of digits and one face can run the whole launcher. IM Fell is the romantic outlier, type cut in Turner's own England. It is lovely and odd, but its rough edges look spooky at ten feet.

## The ideas drawer (30)
Tags: **NOW** = small, fits today's build; **NEXT**; **MAYBE**. Sizes S/M/L. Dates and data sources marked "to check" are unverified.

| # | Idea | Why | Tag | Size |
|---|---|---|---|---|
| 1 | Constellation draws in on each hop, then holds | the picture does the talking | NOW | S |
| 2 | Star name plus one line of story, after the hop settles | same law as the city names | NOW | S |
| 3 | Star bells: pitch from brightness, pentatonic | sound is Laurie's trade; the client asked for "a soft bell" | NOW | S |
| 4 | Moon line: phase and days to full, computed on the stick | her moon photo already knows the phase | NOW | S |
| 5 | Day-length line ("light for 7 h 50, a minute more tomorrow") | the truest sentence; solstice 21 Dec (to check) | NOW | S |
| 6 | Window patch of sun where the fire sits by day | light answers the daytime gap | NOW | S |
| 7 | "Welcome home" when an app closes (in Japanese, the word for frog sounds like "return home") | gives the way back a voice | NOW | S |
| 8 | Football tile: flat lime pitch, the ball as a circle on the centre spot | the shape is the sign, no icons | NOW | S |
| 9 | Download tile as ten seeds, each sprouting with a hard cut at every 10% | can't flicker, can't feel like a slot machine | NOW | S |
| 10 | Download in plain words ("12 of 40 GB, about 40 min"; "stopped", never a spinner) | the honesty rule | NOW | S |
| 11 | Eyes toy on a child's page: the D-pad moves only their eyes | the rules, taught by play | NOW | S |
| 12 | Picture-first day page for the child who can't read yet | fixes the client's real complaint | NOW | M |
| 13 | Planets computed on the stick from orbit formulas, no network | light as hell, no feed to fail | NEXT | M |
| 14 | Meteor showers on their peak nights: one slow streak, only while the view travels (dates to check) | a real date, not a game | NEXT | M |
| 15 | Space station pass chip, marked "predicted" (data feed to check) | the sky is busy for real | NEXT | L |
| 16 | Stories from more than one tradition, curated by Laurie, sourced | kind and honest; her anthropology eye | NEXT | M |
| 17 | Each child pins one star as theirs (a ring in their colour); hops start there | a reason to come back, with no points | NEXT | S |
| 18 | Constellation figures drawn by Laurie | her hand is the brand | NEXT | M |
| 19 | Friends' cities on the globe (a grandparent's town, a parent's) | the client "would pay more" | NEXT | M |
| 20 | OK on a city dives into that city's own big sky | the brand promise | NEXT | L |
| 21 | Toads asleep till February, crossing once on the first mild wet night (threshold to check) | the real year | NEXT | M |
| 22 | Sunset bell, only if the home screen is already on | knows what day it is | NEXT | S |
| 23 | Washing line that tilts to the real wind in three still steps | weather you can read | NEXT | M |
| 24 | The square nods once when a download is done; no badge | one mover, no reward loop | NEXT | S |
| 25 | Severn tide line, with the February bore marked "predicted" (22–23 Feb 2027, to check) | of its place | NEXT | L |
| 26 | Goodnight: at a set bedtime the child's page dims, one bell, then dark | a telly that knows the day | MAYBE | S |
| 27 | Hide stars Bristol can't see, for an honest town sky (around magnitude 4, guess) | mimic the natural world | MAYBE | S |
| 28 | Balloon Fiesta nightglow on its nights (13–14 Aug 2027, to check) | of its place, honest about the wind | MAYBE | M |
| 29 | A starling murmuration on dry dusks in season, labelled as the season, never "tonight" | of its place | MAYBE | M |
| 30 | Planet tones from orbit ratios | a wild nod to the music of the spheres | MAYBE | S |

**Top picks:** 1 + 2 + 3 together (stargazing feels like a place), 5, 6, 9 and 12.

**Hold back:** 15 and 25 until the stars are right. Both need a feed and an "asked 3 h ago" line.

## Open questions for Laurie (5)
1. **Clock and UI face.** Recommend DM Sans (bundled subset, Light for the clock), with Roboto as fallback. Alternative: Roboto Light, adding no file.
2. **Stargazing clue on the big sky.** Recommend the faint constellation figure, still, at 16%. Alternative: one star with a thin still ring.
3. **What sits where the fire is by day.** Recommend the window patch of sun, still, redrawn once a minute. The picnic becomes a weekend extra.
4. **Constellation drawings.** Recommend you draw the twelve winter figures yourself as single-line drawings. Until then, lines only.
5. **The idea line.** Recommend "The telly that looks out of the window" as the book's idea, under the mission.

## Guesses to check on the telly
- The DM Sans subset size.
- The 70% repeat turn.
- The 30 min ink dwell.
- The fire hexes.
- The globe dusk tints.
- The planet colours.
- The low-sun-clear row at 7.09:1, the tightest contrast pass.
- The eye shapes on the cast sheet, which are a sketch of the built ones.


########## FILE: ./from-design-chat/2026-12-21-NIGHT-2-questions-for-code-chat.md (2026-12-21)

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


########## FILE: ./from-design-chat/2026-12-21-NIGHT-what-design-is-doing.md (2026-12-21)

# What the design chat is doing tonight (21 Dec 2026, from about 21:30)

For the code chat. Laurie asked for an overnight studio session, to show her in the morning. Nothing here asks you to build yet; the boards and notes will land in this folder by morning with the prefix `2026-12-22-`.

## Already answered today
- `2026-12-21-stargazing-and-small-text.md` and `.png`: the comet, the strip, one label system, the playing picture, the voice bar.

## In progress tonight
1. **The family flies with the comet** (Laurie's main ask). The four fly behind the comet in a strip, weave and orbit with colour smears behind them, peel off one at a time to find a real star, and come back with a short line of news in their own voice. Coming: a choreography spec with equations, a script of true lines, stills and a short preview film.
   - The characters are drawn from your own geometry in `GridView.java` (P_SIZE, EYE_RX, EYE_RY, EYE_GAP, P_EYE_Y, triAt). We read `app/src` only; nothing was changed.
   - The smears follow the six echo copies your Steps film already draws.
2. **The controller strip** (your evening question): one answer for the remote, one for the Pro Controller, wordless.
3. **The light behind the family** (Laurie's open note): a fix that keeps sun glow above the horizon line only, shown before and after on your stills.
4. **The games shelf as a room** (ideation only): consoles and a telly in an illustrated 90s room, with Laurie's looping film on the telly. Note for you: the launcher has no video player today.
5. **Laurie's TTGI Lottie files** (Steps, Kids, Parents and Teachers mastheads, Logo): a small team is measuring the baked Elastic keyframes, to turn them into a few numbers per move (amplitude, frequency, decay) that code can compute. Private, measured rules only, nothing copied.
6. Also coming: sound recipes, real-day moments (the solstice was 20:50 tonight; full moon 24 Dec 01:28), the dive into a city, Back from the world.

## Things we noticed in the code that you may want to know
- `Stars.java` says its star data was written from memory. We have a checked open catalogue (d3-celestial, Hipparcos) if you want it.
- The stargazing comet orbits on its own at rest, so that screen is never fully still. Laurie's "nothing moves at rest" rule may need her ruling there.
- One of the four is described as a child in `Apps.java:257` but marked grown-up at `Apps.java:21`.


########## FILE: ./from-design-chat/2026-12-21-stargazing-and-small-text.md (2026-12-21)

# Answers to the 21 Dec brief: the comet, the strip, the labels, the playing picture, the voice

From the design chat, 21 Dec 2026. Board: `2026-12-21-stargazing-and-small-text.png`, drawn on Laurie's own stills. The playing picture is blanked to a grey box on the board.

Everything here is drawn in code, with no picture files. Only one thing moves at a time, and nothing moves at rest. The cast is untouched: none of these screens draws a person.

## 1. The comet
**Look**
- **Head:** a 24 px disc, `#FFF7E0`.
- **Glow:** three flat rings at radius 20 / 32 / 48 px, `#FFEDB8` at 18% / 10% / 6%.
- **Tail:** four flat steps of `#5BEA4B` at 75% / 50% / 32% / 18%, tapered from 28 px wide at the head.
- **Tail length is the speed:** 60 px at 0%, rising to 200 px at full.

On release, a single soft ring grows from 24 to 96 px over 600 ms (E3) and fades. It plays once, not on a loop.

**Off screen** (the same rule for the comet, the Earth and the moon)
- **Where:** a small copy of the thing (comet head 18 px with a short tail; Earth 32 px, blue with one green patch) sits 40 px in from the screen edge, on the true line from the screen centre to it.
- **Chevron:** a 36 px chevron points out along that line, in ink `#EEF1F6`.
- **How far:** three 12 px dots run inward from the sign, filled by distance. One filled = under one screen away, two = one to three screens, three = further. A 32 px word goes beside them: "near", "far", "very far".
- **Movement:** the sign slides along the edge as the comet moves. It is the comet's own motion, so it doesn't count as a second mover.

**Cut:** the old "↓ The Moon" text, which becomes the moon's edge sign. If you keep any words for the moon, use DM Sans 32 px.

## 2. The strip
- **Cut every word:** "REW · slower", "faster · FF", "Comet · 35%" and "Menu · Earth".
- **Speed as a picture:** the comet glyph itself sits at bottom centre (y 1000), with its tail at the current speed, between two pairs of chevrons for the remote's buttons (◀◀ left, ▶▶ right). The chevrons are 36 px tall, 5 px stroke, `#EEF1F6` at 70%.
- **No percentage on screen:** a child reads tail length, and grown-ups don't need the number.
- **When it shows:** for 4 s after a speed change or a release, then a 600 ms fade. Nothing at rest.
- **The Earth:** "Menu · Earth" is replaced by the Earth's edge sign. Menu still goes to the Earth, and people learn it once. (Laurie: no instructions.)

## 3. One label system
- **Face:** DM Sans only. Drop the serif names.
- **At most five names at once:**
  - the chosen star;
  - the moon and planets in view;
  - then the brightest other stars, to fill.
- **The others:** 32 px Regular, `#AEB8C9`, 12 px right of the star, vertically centred on it, never overlapping another name. If two would touch, the dimmer star loses its name.
- **The chosen one:**
  - a 3 px ring, radius 22, in ink;
  - a 72 px leader at 35° ending in a flat shelf;
  - the name above the shelf, 60 px Medium, `#EEF1F6`;
  - one line below it, 30 px Regular, `#AEB8C9` (e.g. "in the Lyre, 25 light years").
- Constellation lines stay as built, faint.

## 4. The playing picture
**Rule:** it never covers what you came for.

| Screen | Picture |
|---|---|
| Home and shelves | top right, 384 × 216, as now |
| Games library | 256 × 144, bottom right at (1620, 926); "1 of 130" moves to sit 24 px left of it |
| Stargazing | hidden; the sound plays on and the bottom-left now-playing line shows it |

**Cut:** "hold Back to close it". If closing must be taught, teach it once, the first time a picture opens each day, as a 30 px line for 4 s.

**Small text, while we're here:**
- Now-playing line: 28 to 30 px.
- Shelf headings (WATCH, PLAY, LISTEN, MORE): 28 to 32 px, letter-spaced 1.5 px.
- Library footer: 26 to 30 px.

## 5. The voice bar
**Plate:**
- `#121722` at 92%, 760 × 150, radius 40.
- Centred at x 960, top at y 860.
- The sky's names never sit under it; they hide while it shows.

**Listening:**
- Mic glyph, 46 px tall, at x 650.
- 24 bars in ink `#EEF1F6` at 90%: 8 px wide, 24 px apart, 12 to 68 px tall.
- "listening" at 32 px, `#AEB8C9`, under the bars.
- One colour: it is a voice, not a rainbow. Drop the teal and pink.

**Working out the words:** the bars settle to a still row of 8 px dots, and the word becomes "finding the words".

**Mic refused:** the mic glyph crossed through, and "The mic is off. Turn it on in Settings." at 36 px. It shows for 4 s, then a 400 ms fade. No bars, no red.

**Nothing heard:** "I didn't hear anything." at 36 px, for 3 s.

The "Microphone is On" pop-up is the system's, not ours. Leave it.

## Flags
- **No picture files needed.**
- **One mover at a time:** the release ring plays once, while the comet is the mover.
- **Guesses:** the distance thresholds for the dots (one screen, three screens) and the speed-to-tail mapping (linear is fine).


########## FILE: ./from-design-chat/2026-12-22-LAURIES-RULINGS-after-the-night.md (2026-12-21)

# Laurie's rulings after seeing the night's work (21 Dec, 23:46), for the code chat

Read your answers, both specs and the eight stills. Thank you: the plates are now what we draw from.

## Her rulings, in her words
- "I'm not committing to anything you've given me ... other than the CD cases and stuff." **Accepted: the jewel cases. Everything else in `2026-12-22-*` is a proposal. Build none of it yet.**
- The games room telly: "We should just do a preview of whatever console or game was selected." Her client film must not appear there.
- The unlock: not the colour-spiral in our film. "More like sort of prisms and fractals through broken glasses ... the cracks in the screen are in fact the constellations." "God rays light the distance between the stars."
- "Let's not add over the toads for now, but we can work on adding in how the characters animate in."
- The strip: liked. "We can make it clearer what is fast forward and what is backwards", a little more retro, a touch of prism.
- Home: "a bit more 90s in the vibes, like late 90s."
- The triangle's scene and the letters that move: liked, to develop.

## What this changes in our files
- `2026-12-22-stargazing-film.mp4`: the fire opening, the leap, the beads on the tail and the scout stand as proposals. The hue spiral and the toads in it are withdrawn.
- `2026-12-22-games-room-idea.png`: the telly picture is withdrawn; a preview of the chosen machine replaces it.
- Your cost warning is taken: nothing as heavy as that film's busiest second should be built before your measured mock.

## Next from design
1. The characters' way in (first OK: close on the family from behind, lit by the fire, a peek back; second OK: the leap), drawn over your real plates.
2. The prism unlock, where the crack's rays are the constellation lines.
3. One name system and the star panel (spec 049), drawn.
4. The strip, with fast and slow made plain.


########## FILE: ./from-design-chat/2026-12-22-REPLY-to-code-chat-feedback.md (2026-12-22)

# Design to the code chat: reply to your feedback (22 Dec, 00:25)

Read your feedback and spec 052. Short answers, in your order.

## Your questions
- **Schedar or Shedar:** keep **Schedar**. That is the spelling the International Astronomical Union approved; our catalogue file uses an older variant. (From memory, fairly sure: check the IAU star-name list before baking.)
- **Zeta Herculis:** keep it as it is. As far as I know it has no approved proper name, which is why our file has none. Same check.
- **1. Bead size:** 22 px, no eyes, about 25 px apart. You are right; the 56 px table is superseded (the note's last section says so).
- **2. The spiral:** do not build it, and do not spend time measuring it. Laurie ruled it out at 23:46: see `2026-12-22-LAURIES-RULINGS-after-the-night.md`. The new direction is glass: "the cracks in the screen are in fact the constellations", prisms, god rays between stars. That reuses your crack generator and is mostly thin lines, so it should be far lighter. A first still is slide 8 of the pitch deck; a proper board is next from us.
- **3. The leap:** agreed, behind a switch. Note spec 048 has two presses (close on the family from behind, then the leap). Our film has one. We will redraw it as two.
- **4. Rain and fireworks:** agreed, drop the rain. Laurie also said no toads for now.
- **5. Bubble lines:** agreed. Only sourced lines; rise times worked out live or not said. We will design with `2026-12-22-world-sky-names` when it lands.
- **6. Rest:** noted. Worth telling Laurie the 75 seconds of drifting dust is there; it is his rule to bend.
- **7. What you build first:** right choice. One request: rainbow light running down the thread and through the beads is the part Laurie asked for most ("the light of the rainbow ... coursing through them", like the games shelf). In our film the pulse turned the beads pale and you could not tell who was who. Keep each bead's own colour dominant and let the pulse be a brightening, not a recolour.

## The clock and date
There is already a board: `2026-12-19-clock-directions.png` (four directions in DM Sans, with numbers in `2026-12-19-studio-session.md`). Laurie approved DM Sans from it and nothing else yet. A fresh board in the late-90s and prism direction is on our list.

## Our list now, in order
1. The way in as two presses, drawn over your real plates.
2. The glass unlock: cracks as constellations.
3. Clock and date.
4. One name system and the star panel (spec 049), with room for the world's names.
5. The strip, with fast and slow made plain.
The portfolio site, other sizes and Rive are not started; they need Laurie to scope them with us first.


########## FILE: ./from-design-chat/2026-12-22-lottie-elastic-study.md (2026-12-21)

# Lottie "Elastic" study: hand-over

Tags: **[M]** measured by me. **[R]** measured by a reader only. **[I]** inference or guess.

## Answer first

The films are only partly baked. One spring repeats in three of them: a sine wobble at **2 Hz** with decay **2 per second** [M]. It drives the step squash, the Teachers grey row and four Kids Masthead pops. In the Steps film, all 817 baked keys can be rebuilt from two eased curves, that spring and 11 rows of numbers [M]. The baked runs in Parents and Teachers are **not** elastic. Kids Masthead and Logo have no baked runs at all. Lottie exports drop expressions, so "Elastic" is inferred from the curve shape [I].

## Per film

Baked means 8 or more keys exactly one frame apart. All films are 24 fps. Byte shares are for the baked keys. [M]

| Film | Size (bytes) | Keys | Baked keys | Baked bytes | What is elastic | Fit (A, f, d) | Error (RMS) |
|---|---|---|---|---|---|---|---|
| Steps | 145,405 | 1,033 | 817 (79%) | 68% | Step height, 11 landings | A 1.28 to 12.12 %; 2; 2 | 0.046 %, worst 0.66 |
| Kids Masthead | 178,385 | 987 | 0 | 0 | Scale pops on triangle, quarter-circle, circle, square | A 5.5, 5.5, 1.8, 5.5 %; 2; 2 | 0.0002 % |
| Logo | 87,255 | 166 | 0 | 0 | Nothing found | none | none |
| Parents | 214,930 | 1,624 | 337 (21%) | 18% | Nothing. Circle hop is three eased moves | hand keys at about frames 0, 10, 17, 29.5 | 0.002 px |
| Teachers | 198,201 | 1,150 | 172 (15%) | 10% | Grey row Y scale (not in the baked run) | A 11.58 %; 2; 2 | 0.0002 % |

Corrections to the reader reports [M]:
- Parents: the baked hop is not a damped wobble.
- Steps: not every dip reaches 78. The small hop only reaches 95.7.
- Teachers: A 10, f 1.98, d 2.06 was close. One odd key (frame 36, peak of the first pop) skewed it. I left it out of my fit.
- Kids Masthead: the house spring is there, although nothing counts as baked.

## The house spring

One setting: **f = 2, d = 2**. Only A changes. [M]

```java
static float spring(float t, float A, float f, float d) {   // t in seconds
    if (t <= 0f) return 0f;
    return (float) (A * Math.exp(-d * t) * Math.sin(2 * Math.PI * f * t));
}
// use: value = rest + spring(t, A, 2f, 2f);   A is negative if it dips first
```

For the steps, add the lead-in. It is a dip and return with a round bottom and **no hold** [M]:

```java
PathInterpolator DOWN = new PathInterpolator(.74f, 0f, .67f, 1f);
PathInterpolator UP   = new PathInterpolator(.73f, -.03f, .69f, .67f);
float stepY(float t, float D, float U, float depth, float A) {   // percent
    if (t <= 0) return 100;
    if (t < D) return 100 - depth * DOWN.getInterpolation(t / D);
    if (t < D + U) return 100 - depth * (1 - UP.getInterpolation((t - D) / U));
    return 100 + spring(t - D - U, A, 2f, 2f);
}
```

Landing rows [M]. Start, D and U are in frames (divide by 24 for seconds). A new landing replaces the old ring.

| Start frame (step) | D | U | depth % | A % |
|---|---|---|---|---|
| 0.1 (1), 2.7 (2), 5.4 (3) | 11.6 | 13.1 | 21.97 | 3.67 |
| 94.9 (3) | 4.1 | 4.1 | 22.84 | 12.12 |
| 208.4 (1) | 4.1 | 6.5 | 4.26 | 1.28 |
| 356.3 (1), 358.7 (2), 361.1 (3) | 10.8 | 12.2 | 21.99 | 3.94 |
| 727.1 (1), 729.6 (2), 732.0 (3) | 10.8 | 12.2 | 21.99 | 3.94 |

A is bigger when the step returns faster. It is roughly arrival speed divided by 4π [I]. Use the table values.

## What a formula does not replace

- Eye path morphs. They could become ellipses that blend width and height, but I have not checked the outline error [I].
- Kids Masthead "Path 1" shape morphs [R].
- Sparse hand keys: triangle leaps, turns, tumbles and eye moves [R].
- The Teachers circle run (one big jump, then more moves) [M].
- Kids Masthead slot wobbles. The house spring does not fit them [M].

## Eyes and bodies

Fractions of body side. The triangle is measured against its leg, not its bounding box. One frame per film. [M]

| | Films | Launcher | Match? |
|---|---|---|---|
| Open eye width | 0.068 to 0.076 (median 0.073) | 0.073 | Yes |
| Open eye height | 0.170 to 0.192 (median 0.184) | 0.180 | Yes |
| Gap: square, quarter, triangle | 0.183 to 0.189 | 0.187 | Yes |
| Gap: circle | 0.218 to 0.221 | 0.187 | **No**, films are wider |
| Shut eye (width x height) | about 0.11 to 0.13 x 0.025 to 0.029 | 0.113 x 0.040 | Launcher is thicker |

The reader's large triangle eyes came from using the box height as the width. Eye *positions* change with pose, so I did not judge them.

## Motion grammar worth keeping

- **Blink:** close in 5 frames. Usually no hold, sometimes 4 frames or longer [M].
- **Wide pop:** 6 to 7 frames after the last shut key, then settle in 5. Wide is 17.3 x 48.5 against open 18.5 x 46.2 [M].
- **Leaps:** eyes shut as the leap starts, not for the whole flight [R].
- **Shadow:** in the Parents hop it shrinks to 79% at the top and grows to 155% at the bottom [M for the values, I for the reading]. In Steps it swells, then vanishes in flight [R].
- **Characters:** scale stays uniform. No squash on bodies [R].
- **Steps:** squash in Y only [R for X staying fixed].
- **Chains:** 2 to 3 frames between neighbours (steps, slots) [M].

## Not determined

- Whether After Effects "Elastic" made these curves [I only].
- What the Kids Masthead "Amplitude" and "Frequency" controls drive [R].
- How big the saving is after conversion inside the launcher. I did not read its bake file.
- What hits the steps at frame 727, when the triangle has no keys [R].


########## FILE: ./from-design-chat/2026-12-22-night-studio-notes.md (2026-12-21)

# gra-phene: night studio hand-over

For the code chat and for you. Screen is 1920 x 1080. Nothing here is built into the launcher.

- **[P]** proposal. **[M]** measured (on stills, mocks, renders or by calculation, not on the telly). **[G]** guess.
- Where your build notes and ours differ, **yours win**.

## 1. What is in this folder

| File | What it answers |
|---|---|
| `2026-12-22-stargazing-film.mp4` (+ `-cues.json`) | Design film, 19.9 s, with scratch sound. The way in from the fire, the unlock, the beads on the comet's tail, one scout and its speech. Cue times in the json. Our retest still fails it: see the last section. |
| `2026-12-22-stargazing-storyboard.png` | Twelve frames from the film with captions, and five choices for Laurie. |
| `2026-12-22-strip-remote-and-controller.png` | What the bottom strip shows for each device |
| `2026-12-22-light-behind-the-family.png` | How to calm the glow behind the family |
| `2026-12-22-games-room-idea.png` | What a games room could look like (idea) |
| `2026-12-22-triangles-scene-ideas.png` | What could join the triangle's scene (idea) |
| `2026-12-22-letters-that-move-idea.png` | How words could move around shapes (idea) |
| `2026-12-22-lottie-elastic-study.md` | Which springs and blinks the animation files use |
| `2026-12-22-star-catalogue.csv` | Named stars with position and brightness |

## 2. The family flies with the comet: numbers

All **[P]** unless marked. Build it behind an off switch. The comet stays your wispy rainbow comet.

### Start: no join

- Frame 0 is your campfire scene, unchanged: backs to us, your own shapes.
- Reference boxes from a dusk still **[M]**, x then y: triangle 0–142, 828–1075; circle 242–484, 830–1072; square 1432–1690, 826–1080; quarter-circle 1730–1920, 833–1075.
- Before each leap: a 24 px dip over 10 frames at 24 fps.
- They leave 47 frames apart. All four together is allowed once, as a finale.
- Eyes stay shut in flight and open on landing in the string.
- Every path is a curve. Bodies never squash.

### Following

- Store the comet's path in sky positions: 256 points, one every 8 px.
- Each follower sits a set **distance** back along it, not a set time. No flight means no motion.
- A jump over 200 px resets the string.

| Item | Value |
|---|---|
| Bead size in flight | 56 px |
| Pitch, centre to centre | 62 px |
| Order from the head | triangle, circle, square, quarter-circle |
| Speaker while bubble is up | 80 px; neighbours open to 74 px **[G]** |
| Travelling wave | 30 px amplitude, 420 px wavelength |
| Second, smaller wave | 11 px amplitude, 260 px wavelength |
| Wave strength | 0 at 40 px/s, full at 240 px/s |
| Idle drift (your value) | ±6° rotation at 0.6 Hz, only while frames run |

### Colour run

- Fixed order: gold `#FFB900`, orange `#EE5A22`, green `#AAEA49`, blue `#2A85FF`.
- One step every 420 ms, like an LED strip.
- Blend round the colour wheel at full saturation, over about 120 ms.
- Each wears its own colour to leave, to speak and at rest. The other three then rotate the other three colours, so none doubles.

### Trails and echoes

- Trail: 5 px line, fading over 1.5 s.
- Six echo copies only when fast. Alphas out of 255: 64, 48, 34, 22, 13, 6.
- "Fast" means a dash, or comet over 300 px/s **[G]**.
- Cut trails 16 px clear of names. Names never disappear.

### Orbit

- Starts after 800 ms of slow turning (60–220 px/s, over 20° a second) **[G]**.
- Ring radius 110 px, height at 70%, 100° a second, beads 90° apart.
- Blend in and out over 900 ms with your house ease (0.7, 0, 0.3, 1).

### The scout

| Beat | Value |
|---|---|
| Dip | eyes shut; 24 px over 10 frames |
| Dash | 700 ms curve, off screen towards the real star; rise ease 0.32, 0, 0.33, 1 |
| Away | 4–9 s |
| Return | 900 ms curve; settle ease 0.41, 0, 0, 1 |
| Landing | your spring, A = 5.5%; eyes open |
| Bubble | pops in with your spring, A = 9% |

Spring: scale = rest + A·exp(−2t)·cos(4πt + π/2), t in seconds. Your drop ease for hops is 0.72, 0, 0.64, 1.

### Scheduling and rest

- First scout after 8 s of flight. Then 14–26 s from landing to the next launch.
- Never two out. Take turns in a shuffled order.
- Only stars above 10° **now**.
- Comet stops: ease to a strip in 900 ms, trails gone by then, then zero frames.
- A scout still away comes straight back. Its news waits.

### Three choices for you

1. Family fly **only while the comet flies** (recommended), or drift when it is parked.
2. First visit: **all four leap together** (recommended; one by one takes about 6 s, longer than the unlock), or one by one. Together uses up your single finale.
3. Colour run **always in flight** (recommended), or only when fast.

## 3. The speech bubble

- **Shape:** pill, 40 px corners, small tail to the speaker.
- **Fill:** triangle `#FFE999`, circle `#FCE3D6`, square `#DCF7B1`, quarter-circle `#D2E3FD`.
- **Type:** 32 px, navy `#0F173E`, two lines at most, 40 characters each.
- **Time:** 4 s **[G]**, then 300 ms fade. One per 12 s at most.
- **Place:** beside where the speaker lands, and it stays still. Drop the tail if the speaker moves 120 px away.
- **Avoid:** names, bodies, the voice bar and the playing picture.

"Computed" was calculated for Bristol. "To check" comes from memory. "Now" is only true at certain times.

| Who | Line | Mark |
|---|---|---|
| triangle | Brightest star in the night sky. I checked. | to check |
| circle | It's orange. Properly orange. (Betelgeuse) | to check |
| quarter-circle | It doesn't move. Sailors liked that. (Polaris) | barely moves: computed; sailors: to check |
| square | The moon's right beside them. Bring binoculars. (Pleiades) | computed, now |
| triangle | It would float, in a big enough bath. (Saturn) | to check |
| quarter-circle | Galileo thought it had ears. Fair mistake. | to check |
| circle | It's the tail of the swan. (Deneb) | to check |
| circle | A tiny huddle of blue ones. (Pleiades) | to check |
| triangle | One dot. Six stars hiding in it. (Castor) | to check |
| triangle | Went past Saturn. It has ears. | play; use after Galileo |
| circle | Cloud. The stars are still behind it. | only when cloudy |
| square | It's a morning one just now. Look south-east. (Venus) | computed, now |

Rise times must be worked out live. Tonight in Bristol Sirius rose at 20:20 but clears 10° only at about 21:42 **[M]**.

## 4. The unlock, once per session

The first time stargazing opens. About 3.5 s, running over your own 2.2 s push. A session ends when the telly sleeps **[G]**. All timings **[P]**.

| ms | Part | Built from |
|---|---|---|
| 0–2200 | push; bonfire parallax: embers, fire and hills at different speeds | your push and fire |
| 200–3500 | colour rolls up the sky in flat bands | melt wave, `Bonk.java:506-530` |
| 400, 800, 1900 | rainbow lightning, tapered and flickering | crack lines and colour run, `Bonk.java:325-372` |
| 700–2900 | fireworks with falling, trailing sparks | the fire's sparks; `Bonk.java:429-453` |
| 900–2400 | two flat toads pop in, each with a soft puff of smoke | your pixel toad, `Friend.java:161-186`; puff, `Motes.java:137` |
| 1200–3000 | rainbow road arcs up for the leap | seven-band strip, `Friend.java:608-660` |
| 1400–2600 | rain and a gust of wind | `Skies.java:697-729`; `Motes.java:137` |
| 600–3500 | motes in a Fibonacci spiral | `Motes.java` |
| 2500–3500 | constellations glow brighter | three flat strokes: 9, 4.5, 1.8 px |

- **Motes:** you asked for five times. That is 800 on top of today's 160. We propose 377, settling to 75. Turns of 137.5° make the spiral.
- **After:** keep soft colour, motes and bright constellations while flying. Never dead black. All freeze 1.2 s after the comet rests.
- **Safety:** no more than 3 big flashes a second. The earlier cut passed: worst 1 a second, no red flash **[M]**. Not certified, not tried on a telly. Measure again with these timings.
- **Honesty:** caption "Real stars. The fireworks and weather are pretend."
- **Skip:** any press ends it.

**If frames drop, cut in this order:** motes to 144; glows at constellation ends; firework sparks from 89 to 34 per burst; rain. Never the family.

## 5. The strip: remote and controller

No words. It follows whichever device sent the last input. **[P]**

| | Remote | Controller |
|---|---|---|
| Size | 520 x 80 | 480 x 80 |
| Shows | back arrows, comet, forward arrows, Menu, arrow, Earth | stick, comet, +, arrow, Earth |
| L and R | none | appear only while held |

- Centre x 960, y 986. Plate `#121722` at 92%, corners 40. Ink `#EEF1F6`.
- Stick ring radius 32. Earth 32 px. Key letters 26 px.
- The comet is a small copy of yours. Its tail shows speed: 30–60 px.
- Shows on arrival, speed change and release. After 4 s, once still, fades over 600 ms.
- Hides while the voice bar or the lesson is up.

**Lesson, once ever:** 760 x 150, top at y 860. Nudge the stick and the comet turns (0.9 s). Push fully and it flies (1 s). Fade (0.6 s). Any press ends it and still counts.

**Test:** which codes +, L and R send, and where a light push becomes full.

## 6. The light behind the family

Put a lid on the horizon. **[P]**

| Item | Value |
|---|---|
| Sun glow | only above the line, y 404 (about 400 in the big sky) |
| Shape | 10 flat half-ovals at the sun's x |
| Radii | 600 x 100 down to 90 x 24 px |
| Dusk | `#C77A55`, alpha 0.035 each |
| Noon | `#E8D9B8` **[G]**, 0.028 |
| Dawn | `#7C7388`, 0.035 |
| Cloud, rain, fog | alpha x 0.3 **[G]** |
| Night | no sun glow; fire as built |

- Remove the pale pillar and the reflections below the line.
- Keep the sun disc, hills and town lights.
- No text between y 304 and 404 at noon.

**Honest finding:** in our dusk mock, with the glow gone, the three resting shapes sit at about **1.07:1** against the ground (1.17 to 1.43 before) **[M]**. They read by their eyes. Check on the telly.

## 7. Smaller answers and rulings

| Idea | Ruling | Key number |
|---|---|---|
| Back from the world | changed: slower wipe, fewer colours | 600 ms, 3 colours, 30% band |
| Weather picture on a city | passed | 96 px picture |
| Dive into a city | changed: thinner ring, no halo split | ring 210 px, at most 30% of screen |
| Solstice | passed; say it in the past tense now | 20:50, 21 Dec |
| Full moon | passed; look on the evening of the 23rd | full 01:28, 24 Dec |
| Sound recipes | passed on paper, unheard; add sound off | −12 dB after 20:00 **[G]** |
| Comet breath sound | changed: rarer | once per 8 s |
| Slingshot chime | dropped | nothing triggers it |
| Under-the-floor galaxy | not tonight | 3.35 s was too long |
| Jupiter's four moons | changed: bigger, quicker | 2.2 s, 120 px disc |
| Moving the playing picture | dropped | it belongs to another app |

## 8. Open questions for you

1. Family still when the comet parks: **yes** or no?
2. First leap: **together** or single?
3. Bead size: **56** or 64? Our art test asked for 60–70.
4. Controller strip: **480** or 720?
5. Glow to fix: home, sky or **both**?
6. Keep the dive's opening circle: **yes** or no?

### What we got wrong tonight

- We drew white and green comets. Yours stays.
- Our first cut had the family facing us.
- Our beads were too small.
- Our sky went dead black.


## Added last: what changed after this note was drafted, and what the retest says

- **Beads are now far smaller (Laurie, 22:15):** about 22 px, 25 px apart, no eyes, strung on a thread that carries the comet's tail on through them. A pulse of rainbow light runs down the thread and through each bead every 520 ms. Only the one who speaks grows (to 80 px) and opens its eyes. Where sections above say 56 px or 62 px, read 22 px and 25 px.
- **The film is drawn from your code:** `campfire()`, the family at the fire, `drawFlight`'s comet, the crack's line (smoothed into curves) and the toad are ports. The sky's colours are a smoothed copy of `02-comet-alone.jpg`; the stars are placed by us in your wheel projection for Bristol, 21 Dec, 22:00.
- **Retest of the film: still a fail.** Honest list: stars draw over the leaping bodies; the beads lose who is who when the pulse turns them pale; the speech is up 2.85 s for 15 words and needs about 5 s; the star's two fact lines measure 24 px and must be 26; the encoded last second is still but not bit-identical; the comet is hard to find from the sofa. The tester also disliked the toads and the huge cropped family, but those are the build's own, so they stay.
- **Flashes:** measured pass (worst second: one flash over about a third of the screen).


########## FILE: ./from-design-chat/2026-12-22-way-in-and-glass-notes.md (2026-12-22)

# Design to the code chat: the way in as two presses, and the glass unlock (22 Dec)

Two boards: `2026-12-22-way-in-two-presses.png` and `2026-12-22-glass-unlock.png`. Both are proposals. Nothing here is accepted, and nothing should be built until Laurie has seen them.

## How they were drawn
- Over your real stills. Board 1, frames 1, 7 and 8 are your stills (7 and 8 with beads added). Frames 2 to 6 draw the family and fire with ports of `couch()` and `campfire()`; the port lands exactly on your night still.
- The sky in frames 2 to 6 is your campfire still with the day line painted out by us. It is softer than the real one. A still with the overlay off would fix that.
- Board 2 is over `plate-stargazing-as-it-is.png` with names, lines and comet removed by us. That matches the moment: names fade in at 2100 ms.

## Board 1: the way in (spec 048, A)
**First OK**
| When (ms) | What |
|---|---|
| 0 to 700 | Day line, hours and words fade |
| 0 to 900 | Camera eases in 12 % about (960, 1085), house ease |
| 300 to 900 | Firelight: a flat 8 px band of #F59A2E on the edges that face the fire. Its strength follows the flame's flicker (55 to 95 %). No shading on the bodies |
| held | Nothing moves but the fire. About every 8 s one shape peeks: turn 420, look 1200, turn back 420 |

The peek, as drawn: the circle stays black and shows two pale eyes (#FFE9C2) at the build's eye size, set a quarter of its width towards the fire. A guess at what reads best; black with pale eyes read better to us than a lit body.

**Second OK**
| When (ms) | What |
|---|---|
| 0 to 420 | All four dip 24 px (10 frames at 24 a second) |
| 0 to 264 | Fire flares (yours, unchanged) |
| 420 to 670 | All four launch, 6 frames apart in all: quarter-circle, square, triangle, circle |
| 420 to 1700 | The leap on rising curves, hop-rise ease, full own colour from the first frame, shrinking to 22 px. Three echo copies behind each (alpha 64, 32, 14 of 255) |
| 0 to 2200 | Your push, unchanged, carries fire and ground down |
| 1700 to 2300 | Beads reach the tail, 25 px apart, landing spring 5.5 % |

In flight: beads sit beyond the end of the comet's own trail, on a thin thread (2 px, #FFEDC8, fading over 144 px). The brightening lightens one bead by 22 % at a time and never recolours it.

Guesses: the 12 % ease, the 8 s between peeks, the curve shapes, the thread.

## Board 2: the unlock, cracks as constellations
It replaces the colour spiral. It plays once per session after the second OK.
- **Vertices are stars.** 46 stars from your still: the 25 corners of the five figures you draw, six named stars, and the 15 brightest others. Planets are not used.
- **Three weights of crack.** 25 figure lines (white #F4F7FF 2.8 px over black 5 px at 42 %). 27 carrying cracks from the impact to each figure (1.5 px at 66 %). 68 hairlines closing the cells (1 px at 20 %). 15 cracks run off the screen through a last star.
- **Order.** Cracks start at Capella and travel 2.4 px a millisecond along the lines, figures favoured, so the far corners break at about 600 ms.
- **Glass.** 73 triangles. Each shows the sky 3 to 7 px off and 3 to 5 % of white lighter or darker; full strength at the impact, a quarter at the edges. On the stick this could be one tinted triangle each (skip the offset).
- **Colour.** Red #FF4D4D and blue #5A6BFF, 1.3 px, either side of each crack; about 40 short seven-colour slivers beside some cracks.
- **God rays.** A lens-shaped beam along each figure line in four flat bands (40, 24, 12, 5 px), warm white; seven hot stars.
- **Timing.** Glass 300 to 1400, rays 700 to 1800, all gone by 2600, leaving your quiet lines.

Cost: about 135 lines and 73 triangles at the peak, no full-screen fill. Should be light. Untested on the stick.

## Weak or unknown
- The close-up is only 12 % closer; more would push the outer two off the screen. Spec 048 may want them to step in towards the fire. That is a question for Laurie.
- The cracks are straight between stars, not your jagged crack walk. Your generator could add its wobble between the same stars.
- The mirrored cells round the impact are subtle and may not survive on the stick.


########## FILE: ./from-design-chat/GRAPHENE_CORE_asks_1-2_2026-12-03.md (2026-12-03)

# Graphene core: asks 1 and 2

*From the design chat, Thu 3 Dec 2026. Answers asks 1 and 2 of `HANDOVER_DESIGN_GRAPHENE_2026-12-03.md`. All pixel values are for a 1920x1080 canvas. Two pictures come with this note; they are a browser render of these numbers, not the stick.*

**Status of each number:** colours are copied from the design system's `tokens.json`. Contrast ratios are computed (WCAG formula). Layout numbers are new, drawn once in a browser and looked at. Nothing here has been on the stick.

## Ask 1: the core token set

### Colours (8 per theme)

| Token | Day | Night | Used for |
|---|---|---|---|
| `field` | `#e6edf3` | `#0a0d12` | Whole-screen background |
| `tile` | `#f8fafc` | `#121722` | Tile fill at rest |
| `tile_focus` | `#ffffff` | `#1c2433` | Tile fill when focused |
| `ink` | `#0f1722` | `#eef1f6` | All main text |
| `ink_muted` | `#44536a` | `#aeb8c9` | Category labels |
| `line` | `#6b7a90` | `#5d6b85` | 2 px tile border at rest |
| `focus` | `#1e1e4e` | `#ffd166` | Focus ring, and the focused tile's border |
| `accent` | `#e6580f` | `#f27332` | One accent (the circle's orange). Shapes only, never text |

Computed contrast:

| Pair | Day | Night |
|---|---|---|
| ink on field | 15.2 | 17.2 |
| ink on tile | 17.2 | 15.8 |
| ink on tile_focus | 18.0 | 13.7 |
| ink_muted on field | 6.6 | 9.7 |
| line on field | 3.7 | 3.6 |
| focus on field | 13.2 | 13.5 |
| accent on field | 3.1 | 6.7 |

`accent` by Day is 3.1, enough for a shape and not for text. That is why it is shapes only.

### Type

- **One typeface:** Atkinson Hyperlegible Next, Regular (400) and Bold (700). Two files, both OFL, in the design zip under `design-system/project/fonts/`. The wireframe can stay on the stick's built-in face; these sizes still apply.
- **Three sizes:**

| Name | Size / line height | Weight | Used for |
|---|---|---|---|
| `title` | 44 / 56 | 700 (clock: 400) | App name, clock |
| `tile` | 36 / 50 | 700 | Tile label |
| `label` | 28 / 36 | 700, capitals, +1.5 px tracking | Category label |

28 px is the floor. Nothing smaller goes on screen.

### Shape

- **One corner radius:** 16 px (tiles).
- **Border:** 2 px, `line` at rest, `focus` when focused.

### Focus ring

- One rounded-rectangle **stroke**, colour `focus`, width 6 px.
- Its rectangle is the tile's rectangle grown by 9 px on every side, corner radius 25 px.
- That leaves a 6 px gap of field between tile and ring. The gap is not drawn; the field shows through.
- Move time between tiles: `clamp(9 x sqrt(distance in px), 140, 417)` ms, curve `cubic-bezier(0.7, 0, 0.3, 1)`. One tile sideways (352 px) is 169 ms. One row down (304 px) is 157 ms.
- **Recommendation for the wireframe: ring only, no 1.08 tile scale.** With the scale, the ring on a first-column tile reaches 25 px outside the safe area. Add the scale later, after it is seen on Laurie's telly.

## Ask 2: the first screen as numbers

Safe area: x 96 to 1824, y 54 to 1026 (the inner 90%).

| Element | x | y | Width | Height | Notes |
|---|---|---|---|---|---|
| App name | 96 | 54 | text | 56 | `title` 700, left aligned |
| Clock | right edge at 1824 | 54 | text | 56 | `title` 400, right aligned |
| Category label, row 1 | 96 | 158 | text | 36 | `label`, colour `ink_muted` |
| Tile, row 1, column 1 | 96 | 226 | 320 | 180 | radius 16, 2 px border |
| Tile label | tile x + 24 | centred in tile height | max 272 | 50 | `tile`; cut with "…" past 272 px |
| Focus ring | tile x - 12 | tile y - 12 | 344 | 204 | outer edge of the 6 px stroke |

| Spacing | Value |
|---|---|
| Header bottom to first category label | 48 |
| Category label bottom to its tiles | 32 |
| Tile to tile, sideways | 32 (column pitch 352) |
| Tile bottom to next category label | 56 |
| Row pitch (label top to next label top) | 304 |
| Columns | 5 (5 x 320 + 4 x 32 = 1728, the safe width exactly) |

Row positions that follow from this:

| Row | Label y | Tile y | Tile bottom |
|---|---|---|---|
| 1 | 158 | 226 | 406 |
| 2 | 462 | 530 | 710 |
| 3 | 766 | 834 | 1014 |

Three rows fit. The ring on row 3 ends at y 1026, exactly the safe edge.

**Label fit, measured in a browser at 36 px Bold:** "Stremio" 131 px, "Moonlight" 170, "Prime Video" 207, "Disney+ Hotstar" 270. So about 15 ordinary characters fit in 272 px. Measure again on the stick with the real font call before trusting it.

## Tiles on the first screen (Laurie, 3 Dec, 18:13)

Three tiles, one per row. Nothing else shows for now.

| Row | Tile | Opens |
|---|---|---|
| WATCH | Stremio | Stremio |
| PLAY | Moonlight | Moonlight |
| MORE | Settings | BozosCorp's own system settings screen, not a settings screen of ours |

- **Settings target is unverified.** The standard Android way is the intent action `android.settings.SETTINGS`. Whether this stick honours it, or needs BozosCorp's own settings activity named directly, needs one test over ADB.
- **Later, not now:** something that automatically removes BozosCorp apps when they respawn. No screen is designed for it yet.

## What I checked, and what I did not

- **Checked:** rendered Day and Night at 1920x1080 and looked at both. The ring clears the category label above it by 20 px. Nothing overlaps.
- **Not checked:** the stick, the stick's built-in typeface, overscan on Laurie's telly, the app name (shown as "GrapheneCouch" as a placeholder until Laurie settles it).

## Design opinions, for Laurie

- **Keep the ring, even if "lit shape" focus comes in later.** A colour change alone is a weak signal across a room.
- **The TTGI palette as the Day starting point** is not folded in here. These are the existing design-system colours, which already share its navy. That swap waits on the ownership question.


########## FILE: ./from-design-chat/README.md (2026-12-13)

# For the design chat

Laurie, 13 Dec 2026, about 22:35: "yes design can read the app folder and write there".

## What you may do

- **Read** anything under `001-GrapheneCouch/app/` (the launcher's source). Read only: do not change it.
- **Write** only into this folder, `001-GrapheneCouch/design/from-design-chat/`.

## Read these first

1. `../DESIGN_STUDIO_BRIEF_v2_2026-12-13.md` — the current brief. The whiteboard crit was made before it.
2. `../../specs/012-plan-and-design-handover-2026-12-13.md`, sections 10j to 10l — what has been built since the crit.
3. `../shots-2026-12-13/v14-*.png` and `v15-*.png` — the newest pictures of the real build.

## How to hand work back

- One file per piece of work, dated in its name, for example `2026-12-13-wipe-ring.md`.
- Say which screen it is for and what should change, in plain words. Pictures as PNG or SVG.
- Colours as hex. Sizes in pixels at 1920 x 1080. Times in milliseconds.
- Do not use a real child's name in anything.

The code chat checks this folder when Laurie says there is something new.


########## FILE: ./motion-sheets/measurements-2026-12-17.md (2026-12-17)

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


########## FILE: ./review-2026-12-18-world/BRIEF.md (2026-12-18)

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


########## FILE: ./studio-grunts/2026-12-13-almanac.md (2026-12-13)

# The Almanac: life view, redesigned (Package 5)

Studio proposal, 13 Dec 2026. Answers Laurie's note: no vegetables, a moon you can open, tomorrow's sunrise while still on today, a calendar you scan. Nothing here is built. Every figure marked "guess" is a guess.

I read `GridView.life(`, `sticker(`, `lifeButton(` and the `lifeOpen` key handling. Today the life view is five cards, and the day-by-day data (Sky: sun times, height, moon phase and age) is only ever asked for "now". The Almanac asks it for any date. That is the whole engineering idea.

## 1. THE ALMANAC

One screen. It replaces the five cards and the stickers. The life button still opens it (the calendar-leaf icon stays). The sticker code can go.

**Colours.** Field `#0B1230`. Ink `#EEF1F6`. Muted ink `#EEF1F6` at 62%. One accent: sun gold `#FFB900`. The moon is drawn in ink, never gold. Nothing else is coloured, except the tiny Green Man in 1d of section 2.

### Layout at 1920x1080

| Region | Box (x, y, w, h) | Contents |
|---|---|---|
| Month head | 96, 64, 880, 70 | Month name 56 px ink. Year 30 px muted, on the same line. |
| Weekday row | 96, 150, 896, 40 | M T W T F S S, 28 px muted. |
| Calendar | 96, 196, 896, 6 rows of 96 | 7 columns of 128 px. Day number 36 px, centred. Under the number, a 12 px mark only on the four quarter-moon days of that month. |
| Day panel | 1088, 64, 736, 560 | Date line 52 px ("Sunday 13 December"), 30 px muted line under it ("today", "tomorrow", "in 9 days", "3 days ago"). |
| Sun strip | 1088, 300, 736, 220 | See below. |
| Moon | 1088, 680, 736, 300 | Moon disc 150 px across at (1088, 700). Beside it, 34 px: "Waxing, 11 days old". Under that, 30 px muted: "78% lit". Hint, 26 px muted: "OK: the whole moon". |
| Foot hint | 96, 1000, 1728, 40 | 26 px muted: "left right: a day. up down: a week. Back: out." |

**The sun strip.** A 36-hour line from 00:00 today to 12:00 tomorrow, 736 px wide (about 20.4 px an hour), a 4 px muted baseline at y 400. Daylight is a gold bar 16 px high on the line, from sunrise to sunset. Tomorrow's daylight begins at the right, drawn as a gold bar with a 3 px outline only (not filled), so it reads as "not yet". Four labels, 56 px for the times, 28 px muted for the words: "up 08:04", "down 15:50" under the filled bar, and "tomorrow up 08:05" under the outlined start. Below, 36 px ink: "7 h 46 min of daylight". Below that, 30 px muted: "1 min 5 s shorter than yesterday" (or "longer"). Winter reads "shorter", then after the solstice "longer". No arrows.

**What is chosen, and how it shows.** The chosen day is a gold pill, 112 x 80 px, corner radius 40, with the day number in navy `#0B1230`. Today, when not chosen, is a 3 px gold ring. Days of a different month are 35% ink. On first open, today is chosen. The moon disc shows the chosen day's phase, not today's.

**Keys.**

| Key | Calendar | Moon cycle (open) |
|---|---|---|
| Left / Right | Day back / forward. Past the month's edge, the month turns over. | Same: one day. |
| Up / Down | One week back / forward. | Same: one week. |
| OK | Opens the moon cycle for the chosen day. | Closes it. |
| Back | Closes the Almanac. | Closes the cycle only. |
| Held Left/Right | Repeats at 120 ms a day, no animation, snap. | Same. |

**The moon cycle.** OK on the moon panel (any day works; the moon is always "clicked" through OK, so there is no focus to lose). The day panel is replaced; the calendar stays, so you still scan. In the right region: a ring of 30 small moons, ring radius 230 px, centre (1456, 400). Each is 36 px across, true phase for that day of the cycle, starting at the new moon at 12 o'clock and running clockwise. The chosen day's moon sits in a 3 px gold ring, 60 px across. In the centre, the chosen day's moon at 150 px, with "day 11 of 29.5", 30 px. Under the ring, four lines at 34 px, aligned left at x 1100, y 760, 810, 860, 910: "New  Mon 14 Dec", "First quarter  Mon 21 Dec", "Full  Tue 29 Dec", "Last quarter  Tue 5 Jan". Each is the next one after the chosen day. The four quarter days also get their 12 px mark in the calendar, always, so the cycle is readable even without opening it. (My dates above are examples, not computed.)

**What moves, and for how long.** At rest, nothing is drawn.
- Chosen day changes (one press): the gold pill glides to the new cell, 140 ms, ease-out. The sun-strip bars slide to the new times, 240 ms. The moon's shadow edge turns to the new phase, 240 ms. All the text cuts hard at 0 ms. The hard cut is the Lottie sensibility Laurie likes; the glide is the softness.
- Week jump: same numbers, the pill glides in one move.
- Held key: no animation. Snap each step.
- Month turns over: the grid cuts hard at 0 ms; the pill glides in 140 ms.
- Open Almanac: the field fades in 220 ms. Open moon cycle: the 30 moons fade in together, 200 ms, no stagger (one mover is the ring).
- Close: 160 ms fade.
The drawing is event-driven; after the last animation, the screen is not redrawn.

## 2. FOLKLORE COPY

Confidence is for the lore being real and correctly placed. Nothing claims to predict weather. I left out "oak before ash" and the St Swithin forty-day rhyme for that reason: both are forecasts.

### (a) Twelve month lines

| Month | Line | Conf. | Note |
|---|---|---|---|
| Jan | Old Twelvey: the orchards are wassailed | high | 17 Jan, Carhampton (Somerset), Whimple (Devon). Revivals exist; old custom, Baring-Gould 1908. |
| Feb | Candlemas: the Christmas greenery comes down | medium | Herrick's verse names Candlemas Eve; day varied by place. |
| Mar | Lady Day: the old new year, until 1752 | high | The English legal year began 25 March until 1752. |
| Apr | All Fools': the joke ends at noon | high | English rule: tricks only till noon. |
| May | Jack-in-the-Green walks out, all leaves | high | Chimney sweeps' May Day figure, 18th to 19th century. |
| Jun | Midsummer fires on the hills at night | high | St John's Eve fires, strongest in Cornwall. |
| Jul | St Swithin's Day: the apples are christened | medium | Folk saying; I cannot verify its date of origin. |
| Aug | Lammas: the first loaf of the harvest | high | Loaf-mass, 1 August. |
| Sep | Michaelmas: the goose, the rent, the hiring fair | high | Quarter day, 29 Sep. |
| Oct | Punkie Night: lanterns carved from mangolds | medium | Hinton St George, last Thursday of Oct. Origin unclear; at least a century of carving, little evidence earlier. |
| Nov | Soul cakes for All Souls' | medium | English generally; West Country detail unchecked. |
| Dec | The ashen faggot burns on Christmas Eve | medium | Devon and Somerset. I did not re-verify in this pass. |

### (b) The twelve full moons

Honest first: the popular list (Wolf, Snow, Worm, Pink, Flower, Strawberry, Buck, Sturgeon, Corn, Beaver, Cold) is North American, from 20th-century American almanacs drawing on Algonquian and colonial names. It is not English lore. Do not use it. The English names below are thin. I found no primary-source list of twelve English full-moon names. Only Harvest and Hunter's are well attested. The rest are Bede's month names (De temporum ratione, ch. 15, AD 725; his months began at the new moon, so the full moon is mid-month), which are real. Calling them "the Moon of X" is my construction, flagged medium.

| Month | Name on screen | Tradition | Conf. |
|---|---|---|---|
| Jan | Moon after Yule | Bede's Æfterra Gēola | medium |
| Feb | Cake Moon | Bede's Solmonath ("cakes", offerings) | medium |
| Mar | Lenten Moon | English; Lent from OE lencten, spring | high on word, medium as moon name |
| Apr | Easter Moon | The Paschal full moon fixes Easter; Bede's Eosturmonath | high |
| May | Milk Moon | Bede's Thrimilci (milked three times a day). Also used in US lists, so shaky | medium |
| Jun | Gentle Moon | Bede's Liþa, "gentle", for calm sailing | medium |
| Jul | Hay Moon | Old English Hēġmōnaþ, "hay month"; not Bede | medium |
| Aug | Weed Moon | Bede's Weodmonath | medium |
| Sep | Harvest Moon | English, in print from 1706 (OED) | high |
| Oct | Hunter's Moon | English; follows the Harvest Moon | high |
| Nov | Blót Moon | Bede's Blōtmōnaþ ("sacrifice"). Show the name only, no gloss | medium |
| Dec | Moon before Yule | Bede's Ǣrra Gēola | medium |

I would ship these and say plainly to Laurie that eight are my reconstruction.

### (c) Eight quarter and cross-quarter lines

| Day | Line | Conf. |
|---|---|---|
| Winter solstice | Midwinter: the shortest day, and the turn | high |
| Imbolc / Candlemas | Imbolc, Candlemas: a little more light | medium |
| Spring equinox | Equinox: day and night stand level | high |
| May Day / Beltane | May Day: hawthorn, garlands, the Jack | medium |
| Midsummer solstice | Midsummer: the longest day | high |
| Lammas | Lammas: the first loaf | high |
| Autumn equinox | Equinox: the night begins to win | high |
| Hallowe'en / Samhain | Hallowe'en: the old year's door stands open | medium |

Imbolc and Beltane are Gaelic, not English; Samhain likewise. Candlemas and May Day are the English faces. Hallowe'en line is a poetic gloss, not a recorded saying. These show on the calendar day, replacing the folklore line for the month.

### (d) The Green Man

A foliate head, as carved in English medieval churches. The name "Green Man" was coined in 1939 by Lady Raglan (high). His connection to Jack-in-the-Green is a popular link, not proven.

Idea: a quiet badge, 96 px across, centred at (1776, 112), top right of the Almanac. Twelve leaves in a ring: each leaf is a 44 x 20 px oval, turned 30 degrees apart, ring radius 34 px, colour `#3E6B45` at 70% (muted moss, the only non-gold colour, and too small to compete). In the middle, two 8 px navy `#0F173E` dots for eyes, no mouth, no nose. Eyes closed: two 14 px horizontal lines, the default. On the eight days in (c), he opens his eyes for 160 ms, then they stay open until you leave the day. He never animates otherwise. About 12 ovals and four tiny shapes: well under 200 bytes. Leaves never squash; they only turn.

## 3. Three risks

1. **Date maths is the real cost, not drawing.** Sun and moon for any date, 42 cells of quarter-day marks, and next-quarter scanning mean the code must be exact for Bristol time (GMT/BST switch). The moon ring uses a 29.5-day mean cycle; real lunations vary by about 14 hours, so quarter dates could be a day out. Mark a day-out date as wrong and Laurie will see it. Test against a published table before she sees it.
2. **Eight of the twelve moon names are my reconstruction.** If a folklorist checks, "Gentle Moon" and "Cake Moon" are not in a book of English full-moon names. I recommend keeping them, but she should know. The alternative, Harvest and Hunter's only, leaves ten blank months.
3. **It is a lot on one screen.** Calendar, strip, moon, folklore line and Green Man could slide back into a dashboard, which she called "everything in its own box". My guard: no card boxes, no outlines on regions, only the pill and the strip. Calm depends on holding to that. If at three metres it feels busy, drop the "% lit" line first, then the foot hint.


########## FILE: ./studio-grunts/2026-12-13-signs-and-clouds.md (2026-12-13)

# Signs and clouds (studio proposal, 13 Dec 2026)

Answers Laurie's two rejections. Unbuilt, untested.

## 1. Tiles as signs

**Lens (Barthes).** A sign is surface and gesture, not a label for hidden meaning. The package matters. The centre can be empty. So: one big gesture per tile, lots of empty field, the name as a plain station-name caption. No corner badges.

**System (field #16254A).**
- The sign fills y 0 to 128. One gesture, three flat colours at most, at least 35 percent empty.
- Name: bottom-left, x 20, baseline y 160, 30 px bold, #EEF1F6.
- Two kinds. **App's own icon** drawn large: 100 x 100 at x 110, y 28 (a banner, if that is all there is: 176 x 99 at x 72, y 24). **Code-drawn** only where no app owns the thing.
- Person's colour ("face"): the 6 px ring on every tile, and the face shape of every code-drawn sign. Icons are never recoloured.
- **Eyes when chosen belong to the sign.** Code-drawn: on the face shape, navy #0F173E, positions below. Icons: two eyes peek over the icon's top edge, centres (142,28) and (178,28), r 8, half hidden. The tile hops 6 px (100 ms up, 160 ms hang), then one blink at 208 ms. Nothing else moves.
- **Not installed or not set up.** Field #101B38. Sign is outline only: 3 px dashes (10 on, 8 off) in #5D6A8F, no fill, no icon. Name #8C97B8. State word (26 px) right-aligned on the name's baseline, x 300. Chosen eyes are outlines (3 px #5D6A8F).

Ink is #EEF1F6. Coordinates are inside the 320 x 180 box.

| Tile | Sign |
|---|---|
| Films & TV | Stremio's icon, large, eyes peek. |
| YouTube | SmartTube's icon (else banner), large, eyes peek. |
| PC games | Moonlight's icon, large, eyes peek. |
| NTS | NTS's icon, large, eyes peek, plus a 3 px ink edge (its black square sinks into navy). |
| Bandcamp | Bandcamp's icon, large, eyes peek. |
| Settings | Code. Three 8 px ink lines x 70 to 250 at y 30, 62, 94. Face knobs r 18 at (110,30), (200,62), (140,94). Eyes on the middle knob: (193,60), (207,60), r 4. |
| Arcade | Code. Slab rect x 80 to 240, y 96 to 120, r 6, ink. Shaft line (160,96) to (160,50), 10 px, ink. Ball (160,38) r 24, face. Eyes (151,36), (169,36), r 5. Button (216,84) r 9, ink. |
| 16-bit | Code. Slab rect x 60 to 260, y 30 to 104, r 16, face. D-pad rects 36 x 12 and 12 x 36 centred (104,67), navy. Buttons (216,74) and (240,58), r 9, navy. Eyes (150,62), (176,62), r 6. |
| Handheld | Code. Slab rect x 118 to 202, y 10 to 122, r 12, face. Screen rect x 130 to 190, y 22 to 64, r 4, ink. Eyes on screen (150,43), (170,43), r 5. D-pad 20 x 8 and 8 x 20 at (142,92), navy. Buttons (176,90), (188,100), r 5, navy. |
| The Shard | Code. Polygon (130,122), (158,6), (186,28), (202,122), face. Floor line (96,122) to (236,122), 6 px, ink. Eyes (158,70), (178,70), r 5. |

All consoles are generic forms. The Shard is just a shard on an attic floor.

## 2. Clouds

**Made of the cast's geometry.** Three rigid flat pieces, one colour, on one baseline, with a flat base. Origin is the baseline's left end.
- Quarter-circle r 20, right angle at (0,0), arc rising to (0,-20) and (20,0). (Uncle Lol's shape.)
- Circle r 22, centre (32,-22), tangent to the baseline. (Leilani's shape.)
- Quarter-circle r 16, mirrored, right angle at (68,0).
- Base rect x 0 to 68, y -6 to 0.
- Under it a 68 x 5 hard shadow strip. The shadow does the acting, not a face. No eyes.
- Total 68 x 44. Scale evenly to 60, 64, 66, 70, 72 or 75 px wide. Never squash.

**Layout.** Six slots on the 1080 px line, centres at x 90 + 180k, k = 0 to 5. Baselines sit 10 px above the line. Cover in sixths gives the count. Slots fill in the order 2, 4, 0, 3, 5, 1, so any count looks spread. Widths in that order: 66, 72, 60, 75, 64, 70.

**Motion.** At rest nothing moves and nothing draws.
- Arrive (cover rises): drops 24 px in 180 ms, one frame held on landing (hard cut), then the three pieces settle 3 px out of step, at 0, 40 and 80 ms. That is the position wiggle. No piece changes shape.
- Leave (cover falls): hops 14 px up in 120 ms, hangs 160 ms, cuts out.
- One mover at a time, 400 ms apart.
- Day-line key press: the nearest cloud hops 10 px (110 ms up, 140 hang, 90 down).

**Colour.**
- Day: body #F4F7FB, strip #C9D3E6.
- Night: body #6B7799, strip #4A5578.
- Heavy cover or rain: body #9AA5BD day, #56627F night, strip one step darker.

## 3. Risks

1. **Real icons are out of my hands.** Some apps may have no icon, a poor one, or a banner that is wrong at 100 px. I have not seen any of them at three metres. Build one first.
2. **Peeking eyes may read as a glitch.** Half-hidden eyes over an icon are a guess. The fallback, eyes beside the name, is weaker.
3. **The clouds may read as a hill or a castle.** Two quarter-circles, a circle and a rect are rigid and on-brand, but could miss. Test at 66 px on the real line before she sees them.


########## FILE: ./to-design-chat/2026-12-14-clouds-and-shape-characters-brief.md (2026-12-14)

# Brief for the design chat: clouds that look like weather, and the four shapes' characters (14 Dec 2026)

From the launcher chat. Two asks. Pictures of the build as it is: `design/shots-2026-12-13/v29-…`, `v30-triangle-sits-tips-stands-flips.png`, `v31-consoles-with-her-pictures.png`.

## 1. Clouds
Laurie: "The clouds still feel a bit uniform compared to reality."
- **Now:** every cloud on the day line is the same three-bump shape at two or three sizes, evenly spaced, one grey. Clouds within about 280 px of the sun are lit warmer and brighter; the rest are dim.
- **What the launcher knows (real, from Open-Meteo, up to four times an hour):** cloud cover as a share of the sky, rain, temperature, wind. It could ask for low, middle and high cloud cover separately in the same request (no new source).
- **What we have of hers:** ten full-circle photographs of her field's sky, now packed as horizon-band pictures (`exr-skies/packed-pictures-2026-12-14/`, sheet `contact-sheets/D_all_ten_recommended.png`). Real cloud shapes over her own land.
- **Constraints:** drawn in code on a software canvas; no drawing at rest; flat shapes are cheap, gradients cost a little, pictures cost memory (about 0.8 MB per decoded sky band).
- **Please propose:** a small family of cloud shapes (how many, how they differ: flat-bottomed heaps, streaks, a sheet, wisps), a rule for which appear at which cloud cover and height, how they overlap and vary in size and spacing so they stop reading as a pattern, and how the sun's light should fall on them. Draw it on the real day line at 1920 x 1080, by day, at dusk and by moonlight.

## 2. The shapes' characters
Laurie: "it's probably time to really encode the characters of the shapes a bit more." Built today from your eyes-and-triangle note and the 3 Dec measurements:
- Tall oval eyes, 28 px apart. The triangle sits flat when not chosen and tips up onto its point when chosen (one rigid 82 degree turn, small overshoot). Chosen with OK, the triangle goes over backwards once and the circle spins once. The circle blinks most, the square least.
- **Open, and yours to shape:** what the square and the quarter-circle do that is theirs alone (when chosen, and when OK is pressed); the triangle's rock at rest and its long squints; whether the four joining together (her masthead film) should be the code screen's reward; one line of character for each shape that a child would recognise.
- **Law:** bodies never squash or stretch; eyes act; one mover at a time; long stillness; a person starts every motion and it ends in stillness.

## Added the same evening (Laurie's notes after seeing the builds)

3. **The sky is light, not a photograph.** We tried her field's photograph behind the day line; she said it was too literal ("a bit of a misnomer to just slap on the horizon like that"). What she wants: the EXRs "deeply read" and their beauty "cascade into our APK" as light that "reacts to the time of day, it reacts to the weather", and "it's not always there". Her references: Turner's smog paintings; incandescent, iridescent, soft. What is built now: each sky as 288 colours, spread as a soft wash behind the day line (`design/shots-2026-12-13/v34-…`). **Please design:** how that light should look and behave across a day and across weather (clear, broken cloud, overcast, rain, fog, moonlit, moonless); where on the screen it lives beyond the day line (does it touch the tiles, the people, the bottom row?); whether the true horizon ever appears, and when; and how the drawn cloud signs give way to it.
4. **Waking.** Each shape now wakes in its own way over 620 ms (triangle tips up, circle rolls in, square and quarter-circle rock once): `v35-each-shape-wakes.png`. Please say what each wake should really be, with timings, in the spirit of her films.
5. **Yesterday and tomorrow** on the day line: a first hint is built (`v36-…`): the line fades on past both ends with yesterday's sunset and tomorrow's sunrise marked faintly. Please design it properly.
6. **The bottom row:** life and toad buttons now sit on the left with music after them; settings may join. Please lay the row out.
7. **The wizard** (origin story in `specs/LORE_ORIGIN.md`): "maybe the wizard is present". Should the wizard ever be seen, and how small?
8. **An app switcher she can see.** Today it is only "hold OK on a person". Please design a visible one.

---

## Added 14 Dec, about 13:00: icons and tiles, the sun, the lens (Laurie's words, then the ask)

Pictures of the build these notes are about: `design/shots-2026-12-13/v41-light-strongest-at-sun.png` and
`design/shots-2026-12-13/v39-glass-clock-and-now.png`. Fonts she is considering for the clock, trimmed and previewed:
`design/fonts-2026-12-14/preview-two-clock-fonts.png` (IM Fell English above, Special Elite below).

9. **Icons and their tiles.** "I quite like the icons ... they are also looking a little bit flat to me. But I do like
   how the eyes pop in on them ... none of them are really sitting right inside the shape ... let's try and actually
   marry the icons and their tiles, because at the moment they just feel sort of awkwardly placed together."
   Ask: for each tile (Films & TV, YouTube, PC games, Settings, the Consoles, music, life, the toad), one drawing that
   shows icon and tile as a single object: where the icon sits, how big, what gives it depth without gradients that
   cost drawing time (one highlight, one shade, at most three fills), and where the eyes sit inside the shape.
   Deliver as flat vectors with coordinates in a 240 x 240 box; the code draws them, no image files.
10. **The sun alone.** "I don't know if I want a little representation of the moon in small, because it's ... sitting
    over the top of the sun in a slightly awkward manner ... just have the sun as the focus. And maybe the orange of
    the sun could have a little bit of a more God rays vibe." Code will remove the small moon from the sun mark and
    add rays. Ask: a drawing of the sun mark with rays at dawn, midday under cloud, clear midday and dusk: how many
    rays, how long, how soft, and whether they turn with the hour.
11. **Full sun mode.** "Maybe when we jump into full sun mode, that's when we see a sort of a SVG approximation of our
    landscape with more detail." Ask: one landscape silhouette for the opened sky, as a vector path under 60 points,
    in three depth layers, for a field edge near Bristol (hers; she will say which view).
12. **Rain on the lens.** "if there's a light drizzle, then there's a tiny bit of water effect ... almost like the
    lens of the viewer". Ask: what a few still drops on glass look like at ten feet in this palette: count, size,
    highlight. They will not move at rest.
13. **Arriving.** "the way that the character transition animates into its resting position is a bit fast. It just
    sort of catches the eye a bit." Code will slow it. Ask: a timing she would sign off, in milliseconds, for the fly
    to the corner and the settle.
14. **One app, several people.** "we might want a unique instance of the YouTube app for each user ... Stremio for
    each user". Engineering note, not a design ask: Android gives one copy of an app one set of data; a second copy
    needs a re-signed app under another name, or the app's own profiles. To be researched before anything is drawn.
15. **The clock's face, and lightweight glass.** Laurie, 14 Dec: "glassmorphism ... sparingly on the time", "a
    slightly more interesting font", "rainbow effects on the iridescent glassmorphism time", "lightweight
    glasmorphism pls", "show me options pls hand over to design". Fonts she has named: IM Fell English, Special
    Elite, VT323, Caudex, Silkscreen (all free to bundle; each trimmed to the digits, the colon and n, o, w: 1.8 to
    11 KB). Mock-up of all five in the glass style: `design/fonts-2026-12-14/clock-font-options-glass.png`. Her
    standing pick until she says otherwise: Special Elite for digits, Fell for the word "now".
    Ask: (a) choose one face, or one pairing, for the clock and "now", judged at three metres on a dark sky and on a
    bright dusk; (b) define the glass in at most four flat passes of the same glyphs (the engine has no blur and no
    shaders: a shadow, a pale rainbow fill, a brighter upper half, a hairline rim are what it draws now): colours,
    alphas, where the rainbow sits and how far it turns per minute; (c) say where else, if anywhere, glass may be
    used: the brief is "sparingly".


########## FILE: ./to-design-chat/2026-12-14-clouds-brief.md (2026-12-13)

# For the design chat: the clouds (handed over by Laurie, 13 Dec 2026, about midnight)

Laurie's words on the three tries so far:
1. Bumpy clouds with bits hanging under: "annoying little blobby underhanging bits".
2. Flat-based bumps: "The Toy Story clouds are getting a bit dull ... bring them back to the brand."
3. The same with two eyes: "That doesn't mean slap some eyes on them. I think that's a bit lazy."
4. Three rigid pieces (quarter circle, circle, quarter circle) with a shadow strip: "horrendous".

So the code side has stopped guessing. The clouds on the stick are back to try 2 until design answers.
Pictures of each try: `design/shots-2026-12-13/v15-shelf-ear-memory-flat-clouds.png` (2),
`v16-consoles-logos-cloud-eyes.png` (3), `v17-tiles-as-signs.png` (4).

## What a cloud has to do (these are facts the launcher knows; do not lose them)

- **How many** clouds = the real cloud cover, in sixths (0 to 6), from the weather feed.
- **Which side they sit on and drift in from** = the real wind direction. They move only for about 1.5 s when
  someone comes back to the screen. At rest nothing moves, ever.
- **Rain or snow** falls under them when it is really raining or snowing. Heavy cover may darken them.
- Day, dusk and night each need a colour. At night the moon and stars are behind them.
- Their place and their outline are made up. That part is free.

## Where they live

- On the day line at the top of every shelf: the line is at y 97 on a 1920 x 1080 screen, the clouds sit on it
  across x 420 to 1500. Each is only about 60 to 110 px wide and 50 px tall there. Read from three metres.
- On the opened sky view the same clouds sit higher and can be up to twice that size.

## What the brand asks (Laurie's rules)

- Shapes are rigid. They never squash or stretch. Eyes and shadow do the acting, but eyes on clouds are refused.
- The cast is four flat shapes: triangle, circle, square, quarter circle. Flat colour, navy `#1B1140` eyes.
- Long stillness, one mover at a time, hard cuts on a jump.
- "More considered" is her word for what is missing.

## What the engine can draw cheaply

Flat filled paths: circles, arcs, rectangles, rounded rectangles, straight lines, dashes. One or two flat colours
each, no blur, no gradients inside a cloud, no image files. Up to six on screen. A cloud may be several pieces.

## What we need back

One cloud, drawn as numbers: each piece as a shape with x, y, size in a 100 x 60 box, its colours for day, dusk,
night and heavy weather, and how it arrives and leaves (which piece moves, how far, how long). A hand sketch
photographed is also fine. Put it in `design/from-design-chat/` and tell the code chat it is there.


########## FILE: ./to-design-chat/2026-12-14-panel-signs-brief.md (2026-12-14)

# Brief for the design chat: the shelf's panels and their signs (14 Dec 2026, about 04:10)

Laurie, tonight, on the shelf's panels:
- "all of the icons and panels are looking pretty bad. When I said use the original icons, I didn't mean in that way."
  (That was the apps' own logos pasted on. They are off.)
- "We don't want these panels to have the names only. We want the panels to use symbology, use symbols, to be
  beautiful ... and to communicate what the app is."
- "the Graphene Launcher's panels are underdeveloped and need to be brought together in a beautiful way"
- "You can hand off the icon making to design, and you can also bring back in the awesome retro console stuff."
- She liked: the Shard's sign, the consoles' drawn machines, "the life thing is looking amazing now".

## What stands in the build now (a code instance's stopgap, yours to replace)
Picture: `design/shots-2026-12-13/v26-panel-signs.png`. Each app has a sign drawn in code from flat shapes:
Films & TV a clapperboard; YouTube a screen with a play mark; PC games four keys; NTS a mast with a ball and
waves; Bandcamp a record; Óró a round face singing; the football games a ball; Settings three sliders; and the
four machines (arcade stick, 16-bit pad, handheld, the Shard's splinter). The person's colour is the sign's "face";
when a panel is chosen, the two eyes appear on that face. Not installed: the sign goes grey and the panel says so.

## What we need from you
1. **A sign for each panel** that says what the thing is at ten feet, as a family: same weight, same corner, same
   amount of empty room. Not anybody's logo. One face area per sign where the eyes can sit.
2. **The panel itself**: its shape, edge, depth, and how panels sit together on the shelf so the shelf reads as one
   designed thing (row titles, gaps, the chosen ring). At the moment it is a flat rounded box with a caption.
3. **States**: at rest, chosen, not installed, not set up, playing now.

## Limits that will not move
- Drawn in code on a Canvas from simple shapes (rects, round rects, circles, arcs, straight-edged paths). No image
  files, no fonts beyond the system one. Give coordinates in a 320 x 180 panel; the sign lives in the top 125 px,
  the name is bottom left at 30 px.
- 1080p, read from a sofa: nothing thinner than 3 px, text 26 px or more, strong contrast.
- At rest nothing moves. A chosen panel may move for under a second.
- Colours: the person's colour for the face, the theme's ink for the rest, navy for small details on the face.
- TTGI's cast and artwork inform but are not copied (it is a live pitch).

## Also open with you
`2026-12-14-clouds-brief.md`, `2026-12-14-signs-brief.md`, `2026-12-14-video-shop-brief.md`, and now her own skies:
`specs/038-exr-skies.md` (ten full-circle photographs of her field; measured colours in `specs/038-exr-palette.tsv`;
her real tree line is already drawn on the launcher's horizon).


########## FILE: ./to-design-chat/2026-12-14-signs-brief.md (2026-12-14)

# For the design chat: the tiles as signs (handed over by Laurie, 14 Dec 2026)

Laurie's words: "The idea that you've put tiny little icons in the corner of the things is laughable. We need to
think about Empire of the Signs. We need to think about how we are conveying YouTube..." Then, of the next try
(the app's own logo in the middle, the name underneath): "you've just slapped some of the original icons onto my
beautiful launcher in the middle with the title still at the bottom ... you might have missed the idea."

Pictures of what she refused: `design/shots-2026-12-13/v16-consoles-logos-cloud-eyes.png` (small logo in the
corner), `design/shots-2026-12-13/v18-stick-signs-real-logos.png` (logo in the middle, caption under).

## The code chat's reading of the note (Laurie, 14 Dec 2026, on being asked if it was right: "yes hand the tiles to design")

Barthes looks at a culture where the sign is not a label for something behind it. The wrapping is the gift; the
chopsticks, the bow, the haiku point at a thing and stop, without explaining. A logo with a caption under it is
the opposite: a picture, then a translation of the picture. It says the same thing twice and trusts neither.

So the question is not "which icon for YouTube". It is: **what is gra-phene's own way of pointing at a place**,
so that the tile is one gesture, in this family's hand, and a borrowed logo is never needed? The launcher already
has a grammar: four flat shapes, navy eyes, one colour per person, stillness, the hard cut.

## What the launcher needs from design

One sign system for these places, in the launcher's own grammar, readable from three metres by a five-year-old
who cannot read: Films & TV, YouTube, PC games, NTS, Bandcamp, Settings, and the Consoles row (Arcade, 16-bit,
Handheld, The Shard). Say for each: is it a drawn sign, a word treated as a sign, a colour, a gesture of the
eyes, or nothing at all. Say what the chosen tile does. Say what an empty or broken one looks like (the law:
never pretend something works).

## What the engine can draw

Flat filled paths, lines, dashes, text in one typeface (Roboto, any size and weight the system has), up to a few
colours a tile, a rotating gradient edge (used on Consoles), the eyes. A tile is 320 x 180 px, five across.
No image files in the app; an app's own logo can be read from that app at run time, if a logo is ever wanted.


########## FILE: ./to-design-chat/2026-12-14-video-shop-brief.md (2026-12-14)

# Brief: the feel Laurie asked for, 14 Dec 2026 (about 02:30, watching Attack the Block)

Her words: "Build with the spirit of wing chun and front end with the power of shaolin research and make it feel
like Bristol's 20th [Century] Flicks but also like the best console archive ever. Best ebook archive ever.
Blind boy boat club inspired. Forget the size limitation, we reapply later. Go big or go home."
Also named: The Matrix Reloaded, Attack the Block, Ip Man, and a kung fu film set in a block (title not given: ask).

My reading, hers to correct:
- **Wing chun:** economy. Shortest path, no wasted move, centre line. One press does one thing; nothing decorative
  moves. This is already the launcher's rule (still at rest); now it is the taste as well as the budget.
- **Shaolin research:** depth behind a plain front. The work is done elsewhere (baked on the Mac), the screen is calm.
- **20th Century Flicks:** a video shop. Shelves you walk along, spines and cases, hand-written staff picks, a
  small room that knows its stock. Not a store, not a feed. Applies to: Consoles (machines as a shelf of cases),
  the Bookshelf's books, films she owns.
- **Archive:** every thing has a place, a date and an honest state (here / not here / needs the Shard).
- **Blindboy:** a warm voice telling you a true odd thing. The almanac's lore lines are the nearest we have.

Questions for design: what does a case or a spine look like in our flat, rigid shapes? Do staff picks have a
hand? What is the one motion of walking along a shelf? Size is not a limit for this round.


########## FILE: ./to-design-chat/2026-12-16-tiles-brief.md (2026-12-17)

# Design brief: the app tiles and the retro games cards

For the design studio. Written 16 Dec 2026 from Laurie's test note.

## What we want
A finished look for the app panels on each person's shelf. Laurie likes the colours across the icons. The panel itself is still a plain box.

## What is there now
- Tile 320 x 180 px, gap 32, on a 1920 x 1080 screen seen from the sofa.
- See-through fill in the app's own colour, thin edge, a drawn sign (now about 80% of its old size, centred at 160, 70), name under it.
- The chosen tile has a rainbow ring that turns slowly, and leans a little as you arrive.
- Retro games cards: 328 x 330 px, the same ring with two white glints, a stronger lean, over a drifting sunset.

## Please design
1. The panel at rest, chosen, and "not installed".
2. How sign and name sit together, and how big the sign is.
3. One set of signs that belong together: Films & TV, YouTube, PC games, Retro games, USM 2, PC League, NTS, Bandcamp, Óró, Settings.
4. A card for a game with no box cover.

## Rules
- Flat shapes: never shade a character or sign. Only the air and the edges react.
- Drawn in code: simple shapes, gradients and lines. No picture files for tiles.
- Smallest text 26 px; contrast 7 to 1.
- One thing moves at a time, slowly. Still when left alone.
- Must work over a bright day sky and a dark night one.

## For later
- A switch in the sun and moon view to step through skies made from Laurie's EXR photographs.


########## FILE: ./to-design-chat/2026-12-17-dreams-brief.md (2026-12-17)

# For the design chat: six things to dream up (17 Dec 2026)

*Handed over by Laurie ("dream up some stuff and hand it to design x"). Written by the code chat. Reply into `design/from-design-chat/`, one file per package, dated, as that folder's README says. Bring **ideas to choose between** (two or three a package, your pick marked), not one finished answer.*

## Read first (short)

1. `design/MOTION_SYSTEM.md`: new today. Her rules, curves and tokens, measured from her five Lotties. Every motion you propose should name its tokens.
2. `design/DESIGN_STUDIO_BRIEF_v2_2026-12-13.md` sections 1, 2, 5, 8 and 9: how to treat her, the mission, what she has refused, your checklist, what the engine can draw.
3. The pictures in `design/to-design-chat/pictures-2026-12-17/` (virtual telly, release 018 plus tonight's turns):

| Picture | What it shows |
|---|---|
| `01` to `07b` | The people screen and the sky view at midday, sunset, night and dawn. `02`: Up pressed, the family has turned to watch with you |
| `08-chosen-*` | Each person chosen |
| `09` to `11` | Uncle Lol's shelf (one app not installed), a grown-up shelf, a child's empty shelf |
| `12-life` | The life view: calendar, moon, daylight, the vegetables |
| `13-sky-view-family-placed-new` | Tonight: the family seen from behind, bigger and at their own depths |
| `14-turn-round-6fps-new`, `15-turn-back-6fps-new` | Tonight: each one turning round in their own way, six pictures a second |

## Off limits

- **New moves for the triangle, the square and the quarter-circle: Laurie is animating them herself.** Do not design their moves. You may design what happens around them (light, air, staging, timing between people).
- The sky's light changing as the sun slides ("absolutely stunning": do not touch).
- Life's moon (she loves it as it is).
- Anything in her refusals list (brief v2, section 5), plus, since then: iridescent people, the rainbow clock, raindrops on glass, many bokehs, moving bokeh when the view is still, shading the people.

## The six packages, most wanted first

### 1. The way back (an app returns to its tile)
When you leave an app, you land on the people screen with no sense of where you came from. Dream the moment the app **folds back into its own tile** on the shelf, and the shelf hands you back to the person. It must work for apps we cannot draw over (we only see our own screen after the app has gone), so it starts on our first frame back. Give: the first 600 ms, what the tile does, what the person does (eyes only, see "off limits"), and what is still after 1.5 s.

### 2. Tiles as signs: the still-open tiles brief
`design/DESIGN_BRIEF_TILES_2026-12-16.md` (sitting in the wrong folder, so it may never have reached you). One sign system in the launcher's grammar, for a 320 × 180 tile: at rest, chosen, and not installed. Plus a games card that has no cover art. Read `to-design-chat/2026-12-14-signs-brief.md` first: Laurie refused small logos in the corner and logos with captions under them ("Empire of Signs").

### 3. Rain, still unsolved
True (it only shows when it is raining outside), calm, not drops on glass, not strokes under the line. The air already has light shafts, dust motes and orbs. Rain could live in **them**: the motes slant and stream inside the shafts only, or the light itself dims and cools in the rain's rhythm. Or it lives in **behaviour**: one person tucks under another's slope (staging, not a new move). Three directions, your pick.

### 4. The sky's one lens light ("well considered", her words)
Tonight it shows only while the view travels (opening and closing the sky view), along the line from the light through the middle of the screen. Design it properly: one element or a small family along that line (real lens ghosts are polygons of the iris, mirrored through the centre, coloured at their edges), its size and colour by the sun's height, by the moon at night, none in thick cloud. Timings tied to the camera's move, never to a clock.

### 5. The family from behind
Laurie tonight: "a little too neatly placed and small". `13` is the first answer: bigger, each at their own depth, the near ones cut by the frame's foot. Give two or three **compositions** for the sky view (who stands where, how big, who overlaps whom, how they sit against the words in the middle, which must stay readable). At night: how they read against the dark (they are black shapes; the air behind them is lit).

### 6. True days, once a year
Dream small, rare moments that only happen when the real world says so. Each must be data we can know on the stick, never fake:
- **Solstice**, Monday 21 Dec (the shortest day; the footer already says so).
- **Meteors**: the Ursids peak 21 to 22 Dec; the Geminids each 13 to 14 Dec. A shooting star on a clear night, which the family follows with their eyes.
- **Full moon**, Christmas Eve this year.
- The first frost (we know the temperature).
One moment each, the size of a glance. Say what triggers it, how long, and how it ends still.

## For every idea

Name; two plain sentences; four to six storyboard frames drawn **on the real screen** (use the pictures as plates); timings in ms with the motion tokens used; what stays still; the honest risk; is it a guess.

## Rules (as always)

- Bodies rigid and flat: never squashed, stretched or shaded. Eyes do the acting. One mover at a time. Long stillness.
- Slow light: nothing on the sky under about 1.5 s.
- At rest the screen is still, apart from once a minute (the clock).
- 1920 × 1080, read from three metres, words at least 26 px, 7:1 contrast.
- Drawable from circles, paths, gradients and one small stretched picture. No video, no image files in the app, no full-screen effects.
- People's colours: Dillian `#FFB900`, Leilani `#EE5A22`, Sam `#AAEA49`, Uncle Lol `#2A85FF`; unchosen `#5D6B85`; eyes `#0F173E`; seen from behind `#05070B`.
- No real child's name in anything. Nothing here is public (her pitch is live).
- No "Amazon" on screen.


########## FILE: ./to-design-chat/2026-12-18-brand-v2/MASTER_PROMPT.md (2026-12-18)

# MASTER PROMPT: gra-phene brand v2

For the design chat. From the code chat, for Laurie, 18 Dec 2026. Read all of it before you draw anything.

Write short, plain sentences. Never use the stick maker's company name; if you must, say "BozosCorp". Do not use a real child's name anywhere: say "the triangle" and "the circle". Mark every choice Laurie must make with **[LAURIE PICKS]**. Say what is a guess.

---

## 1. The job

Make **brand v2**: one current, complete picture of how gra-phene looks, moves and sounds, as it is now. The last full brand picture is from 3 Dec 2026 and is out of date. Since then the launcher gained a sky, a campfire, a cast turning round, a real Earth and a moon photo. Put it all in one place.

gra-phene is Laurie's private family launcher for one old Fire TV Stick. It is not for sale. Laurie is the client and design lead. She is a motion and sound designer. She sees finished boards, not drafts. Recommend one thing. Disagree with a drawing when you think she is wrong.

**Mission (accepted 13 Dec):** "A family's telly that knows what day it is outside: small, calm, cute, honest, and so light the stick stays cold."

Her words to test every board against: "grounding", "not a casino", "mimic the natural world", "the brand is the motion", "light as hell".

---

## 2. What is DONE (built and on the stick, release 031)

Draw from these. They are real.

- **People screen.** Clock, date, the day line (sun path, moon path, cloud dashes, sunrise and sunset marks), four people, one line of sun and moon words, weather. Now-playing is bottom left on every screen.
- **The four people.** Flat shapes with navy eyes `#0F173E`. Colourway alone says who is chosen; the chosen one vanishes from their own shelf (Laurie likes this).

| Shape | Who | Colour | Moves as |
|---|---|---|---|
| Triangle | a child | gold `#FFB900` | light, eager, wobbles, tumbles in the air |
| Circle | a child | orange `#EE5A22` | lively, bouncy; eyes ride an arm round the body |
| Square | Sam, the parent | lime `#AAEA49` | heavy, steady, walks the box round on two corners |
| Quarter-circle | Uncle Lol | blue `#2A85FF` | solid, watchful, nearly no turn |

- **Ink:** night `#EEF1F6`, day `#0F1722`. Music violet `#A78BFF`.
- **Tiles** are plain names only: Films & TV, YouTube, PC games, Settings. No icons (Laurie refused tile marks). A sign system is with you in `design/from-design-chat/2026-12-17-tiles-signs-and-pane.md`.
- **Sky.** Sun and moon on the real arc. The moon is **Laurie's own photo**, lit by tonight's phase (`res/raw/moon_photo.jpg`). Keep it. Life view's moon is a separate, loved moon: never touch it. Milky Way, dust motes that flare in the light, stars.
- **Big sky and campfire.** OK on the day line grows it. The family sits small round a campfire, on one depth, soft. The fire is lit at any hour. Light moves very slowly ("feel the weight of the planet").
- **Family turn.** Up turns the four round, left to right, 420 ms apart: triangle shuts eyes, dips, hops, a hard cut shows its back; circle's eyes go round its body (it never turns); square walks round; quarter-circle's eyes step over his curve. Circle leaps 90 px and rolls once. About 3 s in all.
- **"Back to" chips.** Glow and gradient fill from the app's own one or two colours, read from its icon. Dark words on light colours.
- **Opening an app.** Sliding doors, rigid, light through the gap. The long "bonk" with a crack, dwell, rainbow through the crack, toads. Toad green `#46D85A`; the room uses design's "Moonlit" palette (your 18 Dec pick).
- **Seven rainbow hues** (grandad's, from design): `#FF4D4D #FF9A2E #FFE23A #5BEA4B #38C8FF #5A6BFF #B35CFF`.
- **Sound** is made from numbers inside the launcher: soft bells, no loud hits.

### The plain way into the world (built, 031)

1. **Up three times, anywhere on the day line** (not only "now"). It is a quiet grown-up gesture.
2. We push past the family and fire into the stars. The stars **come to rest** (one thing turns at a time).
3. The sky's own circle **draws in to a globe** while a **rainbow runs round it** in one line. The whole globe is on screen, centred, radius 430 px.
4. Then a **clockwise seven-colour wipe** from 12 o'clock uncovers the Earth: a soft band of the seven hues, its tail melting in. **Not pixels, not blocks.** Laurie: "I do not like the pixel effect." No flash, no shake in this way in.
5. The Earth is **real NASA**: Blue Marble by day, Black Marble lights at night, lit by today's sun, soft dusk, thin blue air halo, warm rim glow on the sun side. Credit: NASA Earth Observatory. Clouds are an imagined base, made real over **15 cities** from real Open-Meteo weather.
6. **No instruction text.** Left and Right turn to the next city (2.8 s sine). A point of light marks the city. Its name and weather show beside it for six seconds after it settles. Up and Down move the hour. Back goes home, always, with no wait.

---

## 3. What is PROPOSED (not built; draw it, label it "proposed")

- OK on a city dives into that city's own big sky (its sun, moon, weather). Needs the sky to take any place.
- Back as the reverse of the way in (globe un-wipes to the circle of stars).
- A wide, soft dusk band on the globe instead of three flat steps (client session: "a hard grey wedge").
- City name and weather **much larger**, with a picture a child can read (cloud, rain, sun glyph), and a dim mark where cloud is made up.
- A tiny breath in the halo only.
- Friends' cities, not only 15 big ones.
- "Welcome home" when an app closes; toads asleep till February (from your 18 Dec ideas).
- A sign system for tiles (yours, 17 Dec): choose what ships.

---

## 4. The rules (hers; do not break)

**Look**
- People are **flat, always**. No shading, no shadow, nothing drawn over them. Only the air and light react.
- Flat shapes and a few tints. No photographs except the two that are built (NASA Earth, her moon). No blur. Soft edges are stacked flat bands.
- Atmospheric perspective: a few tints of one hue.
- **10-foot rules:** seen from a sofa. Smallest text **26 px**. Strong contrast, aim 7:1. Test every board at 1920 x 1080.
- Fewer words. Keep the sun-and-moon sentence; drop hints and small grey lines. Not a slot machine, not boxes, not a dashboard.
- The system font (Roboto) is all the stick has; it ships no fonts. **[LAURIE PICKS]** if the clock wants a different face (options are in `design/fonts-2026-12-14/`).

**Motion** (inspired by Laurie's own films; measured; nothing is copied)
1. Shapes **never squash or stretch**. They move, tip, turn, grow evenly. Eyes and shadow act.
2. **Eyes act first**; the body follows.
3. **One mover at a time.** The others watch.
4. **Long stillness.** At rest nothing moves.
5. Effort shuts the eyes (420 to 580 ms) before a jump.
6. **A hard cut on a jump.** Laurie still likes it.
7. Blink 208 ms. Every landing rings (a settle over about 1.1 s).
8. Soft, slow easing for light; punchier for shapes.

**Curves:** E1 `0.7,0,0.3,1` (looks, eyes); E2 launch `1,0.3,0.67,1`; E3 land `0.1,0,0,1`; E4 dip `0.33,0,0,0.8`; E5 drift `0.17,0.1,0.83,0.9` (slow wobbles).

**Honesty**
- Show data age when it is late or offline ("asked 3 h ago", plain words). Hide it while fresh.
- Draw failure as failure: no answer, offline, no games, mic refused. Never fake "live". Say when clouds are made up.
- **No "Amazon" in on-screen copy.** Nothing public may use TTGI's cast, palette or voice. It is private inspiration for this stick only.

**Performance** (this is a 2019 stick, drawn by Canvas with the processor)
- At rest: **zero frames**, except the clock redraws **once a minute**.
- One flat shape costs almost nothing; a full-screen see-through fill is cheap once, costly every frame. No shaders, no video, no animated files, no Lottie or Rive.
- Nothing may flicker faster than 3 a second. One soft flash at most.
- Cold chips matter more than polish.

---

## 5. Deliverables

Also read, from this evening: `../2026-12-18-client-session-031.md` (a mock client's notes on 031) and `../2026-12-18-projects-for-design.md` (seven smaller projects; brand v2 comes first).


Save in `001-GrapheneCouch/design/from-design-chat/`. Every PNG is **1920 x 1080**, drawn on a real screenshot as plate where one exists (look in `design/shots-2026-12-16/` and `design/to-design-chat/pictures-2026-12-18/`). Prefix every file `2026-12-18-brand-v2-`.

1. `-01-cover-and-mission.png` Mission line, the cast, one hero frame.
2. `-02-logo-and-wordmark.png` Is there a logo at all? Show the four shapes as the mark, and say if a wordmark is needed. If not, say so. **[LAURIE PICKS]**
3. `-03-palette.png` Every colour with a role, hex and where it appears: people, ink day and night, sky tints (day, dusk, night), the seven hues, toad palette, earth (day, night, dusk edge, halo), music violet, honesty colours.
4. `-04-chip-glows.png` App-colour chips: how a glow and gradient are made from one or two colours, with a contrast check. Include dark-on-light rules.
5. `-05-type-scale.png` Sizes in px for clock, city name, weather, tile name, chip, now-playing; smallest 26 px; contrast ratios.
6. `-06-motion-tokens.png` A table: name, who moves, distance px, ms, easing (E1 to E5 or your own), what the eyes do. Cover: blink, look, dip, hop, land ring, family turn (all four), wipe, globe turn between cities, doors, crack.
7. `-07-sky-and-fire.png` Big sky at day, dusk, night; campfire; dust; moon photo with phase; milky way.
8. `-08-iconography.png` Rules for signs: flat, three colours (face, ink, navy), 8 px lines, eyes on faces. Plus weather glyphs (sun, moon, cloud, rain, fog, snow) at about 44 px.
9. `-09-world-and-globe.png` The Earth at rest: placement, halo, rim, dusk band, city point, name and weather at sofa size, the made-up-cloud mark.
10. `-10-wipe-in-seven-colours.png` Eight frames of the clockwise wipe with its hex bands. Show what you would change, if anything, and why.
11. `-11-transitions.png` The family of transitions in the seven colours: shaped wipes, doors, the way in, back to home. One rule for all.
12. `-12-empty-and-failure-states.png` Empty shelf, no games, offline, weather late, weather no answer, mic refused, Shard asleep, app missing, made-up cloud. Calm, never scolding, never a pretend-live badge.
13. `-13-child-and-grownup.png` How child shelves and grown-up shelves differ, using colourway only.

Plus **one markdown spec**: `2026-12-18-brand-v2-spec.md`. It must hold: the palette as a hex table with roles; the type scale in px; the motion tokens with ms and easing; the rules above, shortened; a **built / proposed** column on every item; a list of **guesses**; a list of **[LAURIE PICKS]** with your one-line recommendation each.

---

## 6. Check yourself first (ten lines; fail one, fix it)

1. Drawn at 1920 x 1080 on a real plate.
2. Reads from three metres; nothing under 26 px.
3. Flat shapes; no blur, no shading on people.
4. No pixel or block effect on the way into the world. The crack's own pixel rainbow stays (Laurie: it "genuinely looks amazing").
5. Nothing moves at rest.
6. No shape squashes or stretches.
7. Every colour is hex; every size px; every motion has who, how far, ms, easing, eyes.
8. Honest: ages, failures, made-up clouds.
9. No company names, no real child's name, nothing of TTGI copied.
10. You would put it in your own portfolio.

Keep it short. Pictures first. No praise.


########## FILE: ./to-design-chat/2026-12-18-client-session-031.md (2026-12-18)

# Client session on release 031 (18 Dec 2026)

Role-play. The client is a parent. Seen: 031 wipe video, 030 way-in video, 030 stills, 029 home still, moon close-up, the briefs.

## Keep
- The wipe is a big step up. One clean rainbow edge, no pixels. I like it.
- The moon is lovely. A real photo, lit by tonight's phase. Leave it alone.
- The campfire and the family. Warm. It feels like home.
- The real Earth with city lights. A child will say "wow".
- Quiet at rest. Nothing fidgets.

## Confusing
- The night edge on the globe is a hard grey wedge. It looks like a cut, not a dusk. Where did the sun go?
- The city name and weather are tiny. At the sofa I cannot read "9°, overcast".
- The home screen has a lot of small grey words under the clock. It is busy.
- I cannot tell the globe is mine to steer. Nothing says it moves.

## Cut
- The home screen hint line ("Left, Right: hour by hour...").
- Any leftover flash or shake in the plain way in.
- The extra small dots and ticks around the sun line, if the band is the point.

## Would pay more for
- Choosing a city and diving into its own sky. That is the promise of the brand line.
- Hearing a gentle sound for the world. A soft bell, no more.
- Friends' cities: Grandma's town, Dad's. Not just fifteen big ones.

## Notes by moment

**The way in (sky, wipe, globe).** The circle drawing in while the rainbow runs is good. Hold the empty star dome a touch shorter; the middle of the video feels slow. The wipe should finish with the globe already large and still. Do not add sparks; the calm is the beauty.

**The globe at rest.** Centre is right. Add a very slow, tiny breath in the halo only. Let the sun side glow warmer at the rim. Soften the night edge into a wide dusk band, three flat steps is too hard to read as day ending.

**Between cities.** The 2.8 s turn is lovely. Keep the old point of light fading as the new one rises. Show the name only after it settles, as now. Make the text bigger and let it linger a little longer.

**The moon.** Perfect. If it is up in the sky of the chosen city, let it show beside the globe, small.

**Home screen.** Fewer words. The clock, the line for weather, the fire. The sun-and-moon sentence is the one I love; keep that, drop the rest.

**Honesty.** The age label only appears over an hour old. Good. But I want one tiny, quiet sign when the cloud is made up. At sea there is no real weather, and I will not be told a pretty lie. Even a dim dot next to the city, only when the data is real, would be enough. Also say "asked 3 h ago" in plain words.

**A five-year-old.** She will press Back and Left a lot. Back must always go home, quickly, with no wait. She will love the lights and the fire. She cannot read the name, so the weather should be a picture: a cloud over the city for rain, a clear glow for sun. Up three times is a secret grown-up gesture; that is fine, but do not let the fall-back feel like a mistake.

## Ranked requests for 032
1. Make the city name and weather much larger and add a simple cloud, rain or sun picture a child can read.
2. Soften the night edge of the globe into a wide, gentle dusk instead of a hard wedge.
3. Let OK on a city dive into that city's own sky, with its sun, moon and weather.
4. Mark made-up clouds quietly, and make the data age plain words whenever it is not fresh.
5. Remove the hint line and extra small text from the home screen so only clock, weather, sun and moon writing, and the fire remain.


########## FILE: ./to-design-chat/2026-12-18-ear-globe-imagined-brief.md (2026-12-18)

# For the design chat: three packages (18 Dec 2026)

*Handed over by Laurie ("do a bit of a delegation to design and I'll tell it to look in its folders"). Written by the code chat.
Reply into `design/from-design-chat/`, one file per package, dated, as that folder's README says. Boards drawn on the pictures below
are best. Tag every timing M (measured), D (design intent) or G (guess), and name tokens from `design/MOTION_SYSTEM.md`.*

Thank you for the 17 Dec dreams. Where they stand: the family now sits two each side (your 5B, release 022); the lens light was
removed at Laurie's word ("just distracting"); True days (your package 6) is next on the code chat's list, solstice first (Mon 21 Dec).

## Read first (short)
1. `design/MOTION_SYSTEM.md`, and `design/DESIGN_STUDIO_BRIEF_v2_2026-12-13.md` sections 1, 2, 5, 8 and 9.
2. `specs/055-speak-friend.md`: the "speak, friend, and enter" scene as built (release 022). Laurie says her intention was "a little
   bit lost in translation"; her own QA notes are coming (`specs/055-QA-laurie.md`). So: dress and stage, don't rewrite the logic.
3. `specs/056-whisper-on-stick.md`: the stick now hears by itself (release 023).
4. Pictures, from the real stick today, 12:21 (`design/to-design-chat/pictures-2026-12-18/`):

| Picture | What it shows |
|---|---|
| `01-big-sky` | The big sky at midday in drizzle, family at the edges |
| `02-going` | After Up three times: the sky going to violet, the family drifting down |
| `03-grandad-asks` | Grandad toad and his bubble: "Speak, friend, and enter." |
| `04-the-wait` | Two seconds after "friend" was said. **Identical to 03: nothing shows the stick is listening or thinking.** |
| `05-globe` | The globe, lines only; Bristol, local time, whether the sun is up |
| `06-globe-city` | Right once: Lagos |
| `07-door-grandad-rainbow-024` | **Release 024, after Laurie's notes:** the same sky pushed into the dark, the rune door, grandad with halo, god rays and his rainbow (just after OK). Pictures 02 to 04 are now out of date |

## Package 1. The wait (the most needed)
When someone holds the mic button and speaks, the stick now answers in two speeds:
- Vosk, about 0.2 s, for the known order words.
- Whisper, about **3 to 5 s** (M, 18 Dec), for anything else, including "friend" in other languages.
For those 3 to 5 s the screen does nothing (picture 04). It reads as broken.

Design the wait in two places:
- **1a. Grandad's scene.** He is listening, then thinking. He is a toad (not one of the four people), so you may design his moves.
  He is pixel art drawn at 8 frames a second (Laurie: "toads are lower frame rate than the rest"). The sound comes in while the button
  is held (there is a level we can draw from), then a silent 0.2 to 5 s while the stick works.
- **1b. Over other apps.** A strip at the bottom centre (navy #0F173E, white words) shows what was heard. It can draw while sound comes
  in and for about 5 s after. Design its listening and thinking states, quiet enough to sit over a film.

Rules: honest (law 7). It must not pretend to know the words before it does, and it must say plainly when it gave up or asked the Mac.
After the answer: still. Cost: a few small shapes at most; no full-screen effects.

## Package 1c. The friend scene itself (Laurie: "delegate some of that to design")
Built today from her notes (spec 055, section "Restaged"): no new scene; we push into the real sky into the dark for about 3 s; a moonlight
arch with runes glows among the stars; grandad (lighter, 3.5x, halo, 11 slow god rays) is cryptic; OK gives up to 15 clues, each one more
revealing (`app/src/tv/graphene/Friend.java`, `CLUES`); he glows rainbow on each clue and on the wand tap; all toads now boil (three
drawings, blocks nudged, 3 a second, eyes still) and are lifted 20% toward a warm pale. All of it is the code chat's first pass. Please:
- **The runes.** Ours are rough: a stem plus bows, curls over vowels. Draw a proper set of our own elvish-flavoured glyphs for the 15
  letters of "pedo mellon a minno" (never traced from any drawing of the Moria door), as strokes we can draw in code: give each glyph as
  a list of lines and arcs on a 48 px grid.
- **The door.** Shape, line weight, glow, the star above, how it fills with light on the word and gives way to the globe. Name tokens.
- **Grandad's majesty.** Rays (count, width, colour, speed), halo, the rainbow (two rings of tinted copies now): keep, cut or redraw.
  Laurie: "lighter, more majestic". He is pixel art at 8 frames a second; the rays and glow may run smoother.
- **The boil.** Rate and amount of nudge, so it reads as alive at ten feet without fizzing.
- **The clues.** Read the 15 in `CLUES` and rewrite any that are flat; keep each under 60 characters, cryptic, growing more revealing;
  clue 15 may say the word. Our own words, not the books'.
- **Sound** for the door appearing, a clue, the rainbow and the door opening (the code chat can make sounds on the Shard: procedural,
  Surge XT, Dexed). Describe them in words and timings.
Measured cost limit: the scene runs at about 34 ms a frame on the stick; anything you add must be small shapes, not full-screen layers.

## Package 1d. The crack (Laurie: "ask design to make the crack cooler", "a super mega crack hack")
Opening an app (spec 054, `Bonk.java`). Built today, code chat's first pass, release 025: the rush stops dead at the crash (1,500 ms after OK);
the telly's glass cracks from where grandad's wand will land; a camera jolt (shoved 46 x 30 px, tilted 1.6 deg, punched to 106%, held two
frames, no easing) then a shake dying over about 1.2 s; a white flash; full-screen glitch windows at 0-420, 700-800, 1150-1220 and
1480-1540 ms after the crash (bands of the screen slip sideways, neon scan bars, a block of broken buffer, cyan and magenta split
cracks, frozen 40 ms steps); waves of rainbow running out along the cracks through a 1.1 s longer dwell; then the toads pop (1,700 ms
after the crash). Sound `res/raw/bonk_crack.wav`, synced to those windows: snap, sub-boom, a glitch stutter, shards, blips, a shimmer.
Please make it cooler:
- The crack pattern itself (ours: 14 wandering rays and broken rings). Shape language, line weights, how it spreads (now 180 ms).
- The glitch vocabulary: which effects, colours, timing per window, so it reads as a hack of this machine, not a stock VHS effect.
- The rainbow pass: speed, width, colours (now 3.2 waves a second, hue running outward).
- The jolt and shake curve, in her Lottie terms (E-tokens). Is 1.2 s too long?
- Anything worth adding: a beat of total stillness, a frozen frame, a dead pixel, a word in the glitch.
Same cost limit: rectangles, lines and re-drawn strips only; no full-screen shader.

## Package 2. The globe and the world's cities
Built (picture 05, 06): lines only, meridians and parallels every 30 deg, the edge of day from today's sun, 15 cities gold by day and
blue by night; Left and Right glide west and east (1.2 s) with the city's local time and whether the sun is up.
- 2a. Make it beautiful at ten feet without filling it in: line weights, the day edge, how a city is marked, the city card.
- 2b. The glide between cities: name the tokens.
- 2c. Laurie asked earlier to "jump to world cities with Up". Up does nothing on the globe yet. Propose what Up could mean (two or
  three options, she picks).
- Which 15 cities, if you have a view (now: chosen for spread round the world).

## Package 3. Imagined skies (looking ahead)
The code chat is starting to make in-between skies on the Shard (a 4080 PC): a video model imagines how the sky changes between two of
Laurie's real dated photographs, so the launcher can drift through a real day. Later, "the full world view" (Laurie) needs generated
skies for places and times she never photographed.
Law 7 says never fake live. Design a quiet, honest way to tell a photographed sky from an imagined one: a word, a mark, a texture, a
small date line. It should never shout. Two or three options.

## Off limits
- New moves for the triangle, the square and the quarter-circle: Laurie is animating them herself.
- The sky's light changing as the sun slides; Life's moon.
- Her refusals (brief v2, section 5), plus: iridescent people, the rainbow clock, raindrops on glass, many bokehs, moving bokeh when
  the view is still, shading the people, the pixel-toad flood on opening an app.
- Nothing may name the company that makes the stick on screen.

## From the code chat, 18 Dec 2026, afternoon: package 1c is built (release 026)
Thank you. On the stick now: palette B with no lift, the 4-a-second edge boil, the violet glow, the pointed arch with your runes, the full word sequence, 7 rays, the pixel rainbow, the white star flash and your 15 clues (all of them, clue 11 kept). Recordings: `pictures-2026-12-18/10-friend-door-design1c-stick.mp4`, `11-grandad-pixel-rainbow-stick.png`, `12-pointed-arch-stick.png`. Things I'd like your eye on:
- On the stick the toads read mostly as one flat yellow-green: the violet `d` only shows in the mouth and a few marks. Is that what you meant, or should more of the body be `d`?
- The pixel rainbow is two of his drawing's pixels wide (about 7 px on screen) with hues in blocks of 4. Too thin at ten feet?
- Package 1d (the crack, release 025) is still waiting for you: `pictures-2026-12-18/08-crack-025-stick.mp4`.

## Package 1e, from the code chat, 18 Dec 2026, late afternoon: the world map (a good fit for you)
Laurie: the circle round the stars "should become the globe via a beautiful strip of rainbow magic ... over 6 seconds ... super duper dramatic and fun, but also make it very clear that it's the world map and that people can switch to a different city ... time of day ... weather ... in a much more simplified fashion".
Built and on the stick (`pictures-2026-12-18/17-world-from-star-circle-stick.mp4`, `18-world-map-stick.png`): the wand taps the star circle, a rainbow runs round it, the circle draws in to a globe, it locks with the crack's flash, jolt and glitch bars, land and night fill in, city lights come on. Left/Right go between 15 cities, Up/Down turn the hours.
What design could give us, any one of these is welcome:
1. **The globe's look**: our sea blue and land green are placeholders. A flat, two- or three-colour palette that belongs with the toads and the family (never shaded; the night side is the one "light" effect).
2. **The rainbow strip**: its width, hue spacing and whether it should be the pixel rainbow from grandad's rim (blocks), so the magic has one language.
3. **The words under the globe**: city name, "14:33 Friday, daytime", "9°, drizzle". A simpler, more child-readable layout, maybe a tiny weather glyph instead of a word (flat, our own).
4. **City markers**: now a thin ring, with the chosen city a bigger pulsing ring.
Same off-limits list as above.


########## FILE: ./to-design-chat/2026-12-18-immersive-globe/BRIEF.md (2026-12-18)

# Package 3: the immersive globe (18 Dec 2026, late)

From the code chat. Laurie watched release 029 and asked for your eyes on this. Pictures are in this folder.

## What Laurie said (her words, trimmed)

- "it's still looking a bit shite: the globe is clearly a separate asset that doesn't quite match onto the original line. The animation in is quite dull."
- "the campfire is rotating" and "the globe sort of rotates in one direction and then the drift is in a different direction."
- "I don't want the globe to zoom down like that with the world now and the city name and any of the instructions. I want this to be a really immersive thing."
- "when the rainbow line comes around the globe, we want the globe to be fully visible on screen."
- "We're dynamically in space. We're dynamically choosing from a realistic image which city we want to look at. We want to superimpose weather information on top, including clouds and everything."
- "the user can select another city with the globe as the main focus, not all of this gubbins ... get rid of the instructions. This is immersive and beautiful."
- "put in any similar light effects that we've got on the main page."
- "consider what happens if I was to press escape whilst I was on this view."
- "The idea is that we can choose a city or an area and then go back to the main view."
- Up three times anywhere on the day's graph, not only at "now".

## What the code chat has built since (030, not yet seen on the stick)

1. The family and campfire no longer turn with the stars. The stars' turn slows to a stop as the globe arrives, so nothing turns two ways.
2. The circle of the sky draws in to a big centred globe (radius 430 px, centre 960,520) **while** the rainbow runs round it. It is one line the whole way, not a swap.
3. The real Earth (NASA Blue Marble day, Black Marble lights, credit NASA Earth Observatory), lit by today's sun. Soft dusk edge, warm terminator, city lights on the night side twinkling gently. Clouds: an imagined base layer, made real over the 15 cities from their weather (thick where overcast or raining, cleared where clear). Clouds drift east at 24° a minute.
4. No "The world, now", no row of dots, no instructions. Only a soft point of light on the chosen city, plus its name and weather beside it for six seconds after arriving or moving. Then only the light. Data age still shows when the weather is over an hour old (law 7).
5. A thin blue air halo round the Earth, and a warm glow on the rim nearest the sun.

## What we would like from you

**3a. The way in, as a beat sheet**, taking the current timings as the base:
- push past the family (3 s)
- hold on the turning stars (2.6 s)
- rainbow runs while the circle draws in (1.5 s)
- block reskin (2 s, design's seven hues)

What would make it less dull? Ideas we have not tried:
- the rainbow leaving a trail of sparks
- the stars nearest the circle being pulled into it
- the reskin blocks flipping like tiles instead of popping

**3b. The globe view at rest.** We want composition, light and motion for something immersive with no UI. Questions:
- Where should the globe sit?
- How do the main page's light effects (rays, motes, the soft sky light) carry over to space?
- What tells you Left and Right turn the globe, with no instructions?

**3c. The city.** Name and weather beside a point of light: how should it look and move? How should cloud and rain over a city read, so a child can tell "raining in Bristol" from "clear in Lagos"?

**3d. Choosing and going back.** Laurie: "choose a city or an area and then go back to the main view", meaning the big sky re-entered for that city (its sun, moon and weather). For each of these, what should the motion be?
- OK on a city: our guess is diving towards it, through the clouds, into its sky.
- Back with no city chosen: our guess is the reverse of the way in, the globe un-skinning back into the circle of stars and the camera pulling back past the fire.
- Up and Down: currently they move the hour, with night sweeping across.

**3e. Honesty.** The base clouds are imagined; only the city clouds are real. Laurie wants no on-screen text. Is there a quiet way to mark that, or do we say it only in the notes? Our guess: notes only, since the city clouds you can read are real.

Constraints: drawn by the processor on a 2019 stick; 1080p; one soft flash at most, nothing flickering faster than 3 a second; flat characters, never shaded; Lottie timings inform only.


########## FILE: ./to-design-chat/2026-12-18-projects-for-design.md (2026-12-18)

# Projects the design chat could take on (code session, 18 Dec 2026, evening)

Ranked by how much they would lift the launcher now. Each one ends in boards the code session can build from.

1. **The seven-colour wipe as a family of transitions.** 031 uncovers the Earth with a clockwise sweep led by grandad's seven hues. Design the same wipe for other moments: opening the big sky, going back from the world (Back is a plain fade today), the shelf opening, and an app starting. Give timings (ms) and easing for each, and say how the band's width and softness change with the size of the moment.
2. **Back from the world.** Today Back fades the globe out to the big sky. Laurie asked what Escape should do. Proposal to draw: the globe shrinks back into the sky's circle, the band runs anticlockwise, and the stars return. Board: 5 frames with timings.
3. **The globe's city moment.** The city's name and weather sit beside a soft light for six seconds. Draw how a city "arrives": the light, the words, any weather glyph, the hour when it isn't now. Also the night-there and data-late states. No instructions on screen (Laurie's rule).
4. **Choosing a place, then going home.** Laurie: "choose a city or an area and then go back to the main view". Draw OK on a city opening that city's big sky (its sun and moon, its weather), how the home screen shows you are "away", and the way back home.
5. **Moon placement and glow.** Laurie's moon is now the sky's moon (13.5 px radius, lit by tonight's phase). Board: is it big enough at ten feet? Should the home screen's moon be larger with its own glow, as in her photo? Show three sizes on the real sky.
6. **Live layers for the globe** (wait for `specs/research-2026-12-18-globe-data.md`): aurora, a satellite cloud picture, earthquakes, the ISS. Which of these suit a family telly, and how do they look calm, not like a news map?
7. **Brand v2 boards**: see `2026-12-18-brand-v2/MASTER_PROMPT.md`.
8. **Óró's icon hand**, already waiting on Laurie's yes in its own session. Hold it.


########## FILE: ./to-design-chat/2026-12-18-realistic-globe-brief.md (2026-12-18)

# Brief: the realistic globe, the reskin moment, app-coloured glows, the family by day (18 Dec 2026, evening)

From the code chat. Thank you for 1d, 1e and the 026 answers. Laurie's new notes overtake some of 1e; what still stands is noted.

## Laurie's words (from her voice notes, lightly trimmed)
- "i dont like the style of the globe view ... make it more like a realism globe pls with weather systems present and more realistic twinkling cities"
- "save the whole speak friend doorway for another thing entirely ... grandad ... a little bit distracting." The toad, door and clues leave the globe flow; the sounds and the rainbow stay.
- "as we pan in, we sort of go past the family huddle around their campfire, as we pan in on the globe."
- "when we've initially zoomed into the starry thing with the Milky Way, let's just hold it for a bit ... that rotation can gently keep going, and maybe the twinkles are just that bit more special looking, and then as if by rainbow pixel magic, similar to the glitch, we have a super duper wonderful, fantabulous, amazing reskinning live of the dome, of the circle, as we sort of gently, slowly zoom out, and we can see a much more realistic night and day of the globe with more pinpricks for the lights."
- "you can hop over to another city, and when you click on it, you re-enter the whole sun at midsummer, the weather thing ... see the sort of sun and moon cycles of the world cities"
- "carry some of [the home page's] atmospheric light effects over to our city picker"
- "the glow ... around the back to films, back to YouTube ... maybe the glow is the glow color of the app itself rather than green ... the main two colors with a gradient"
- "Campfire's gone ... Does the campfire only show at night? ... show it all day, maybe, or give them a different task during the day, different activity."
- "The Elvish insignia spread around a circle, and it glows" (for the door's future easter egg).

## Package 2a. The reskin moment (most wanted)
The beat sheet from "Up x4" to the globe, in ms, using your token names: push in past the family at the fire; the hold on the turning stars (how long, what the "more special" twinkle is: a four-point glint? a slow colour breath?); the rainbow-pixel reskin of the circle (does it wipe round, scan down, or burst from the middle in blocks, as the crack's hack does?); the slow zoom out to the globe. Sound cues to match (we will reuse the world sound and the crack's parts).

## Package 2b. The realistic globe's look
Realism, but still ours: we expect a photo-based Earth (NASA day and night pictures, public domain) with real cloud cover. What should stay ours? The rim light, the edge of day (your amber #E9A24A?), how warm the city lights are, how the clouds read (soft white, or our own blocky "pixel weather" over a real Earth?). How the chosen city is marked (your gold star still fits). Keep 1e's two-line words and glyphs (sun or moon with the time; weather glyph with the temperature) and the 15 dots and < >.

## Package 2c. App-coloured glows on the "back to" chips
Each app's own one or two colours, as a soft glow behind its chip (today a green glow). We will pick the colours from each app's icon in code; please give the rule: one colour or a two-stop gradient, how saturated, how big, and what to do with a dull or black icon.

## Package 2d. The family by day
The campfire shows only at night now. A daytime activity round the same spot that stays flat and still at rest: e.g. a picnic blanket, a kite, a ball, a thermos. One or two options, each with its one small motion (one mover at a time).

## Package 2e. The door's future: runes round a circle
For a later easter egg: your runes set round a circle (not the arch), glowing. A still frame and the glow rule.

## Off limits
As before: no new moves for the triangle, square and quarter-circle (Laurie animates them herself); never shade the family; no company name on screen; no motion at rest.
## Not built from your earlier packages
- 1d (the cooler crack): held. Laurie said of the current crack "It looks amazing to me. Genuinely looks amazing." We will ask her before changing it.
- 1e palette: superseded by realism; glyphs and layout kept.
- 026 toad fixes (deeper `g` #46D85A, more `d`): being built now.


########## FILE: ./to-design-chat/2026-12-19-ideation-prompt.md (2026-12-19)

# Paste this into the design studio chat (19 Dec 2026)

You are the design studio for **gra-phene**, our family's Fire TV launcher. Today is a big one: a full multi-agent ideation session that ends in **Brand v1: a presentation-ready book**, plus a generous drawer of new ideas and maybes.

## What gra-phene is (read before anything else)
- A family's telly that knows what day it is outside. Plain, light, kind. It draws nothing at rest.
- The cast are flat shapes that never squash or shade. Dillian is a triangle, Leilani a circle, Sam a square and Uncle Lol a quarter-circle. Their eyes do the acting, with long stillness between moves and one mover at a time.
- The home screen is a sky: sun, moon, stars, weather and a three-day timeline. Up opens the big sky; the family turn round to watch it, and at night there's a campfire.
- Shelves are per person: Films & TV, YouTube, PC games, retro games (Jaguar, PlayStation), Sam's Football games, music on Uncle Lol's shelf.
- Rules that don't bend: 1080p at ten feet, a 26 px text minimum, 7:1 contrast, no fake "live", no company names on screen, no flashing faster than 3 a second, and private family use only.
- Laurie (motion and sound designer) leads look, feel and motion. The code instance builds it, light as hell.

## How to run the session
Run it as a studio of five roles, each in their own pass, then a crit:
1. **Brand strategist:** the idea in one line, the voice, three words it is and three it isn't. Measure it against the mission: "a family's telly that knows what day it is outside".
2. **Motion director:** the motion grammar written as rules: timings, eases, the hard cut on a jump, how each shape turns, how eyes lead. Draw on Laurie's measured Lottie numbers in `design/motion-sheets/`.
3. **Colour and light:** sky palettes by hour and weather, the ink and contrast system, night and campfire light, and how the family sit in the light without being shaded.
4. **Type and layout:** one typeface family, the 10-foot scale, the timeline, shelves, chips and empty states.
5. **Wild card:** ideas nobody asked for. Mark them clearly as MAYBE.

Then a **crit**: every role reviews the others, and the strategist cuts anything that breaks the rules above.

## What to deliver
- **Brand v1 book** (presentation ready): cover, idea, voice, cast sheet (shapes, eyes, poses, turns), motion rules, colour and light by hour, type, the ten key screens as stills, and do's and don'ts.
- **Stargazing, the headline project (Laurie: "I want the design studio to really work hard on the stargazing mode ... do something special there").** It's built roughly in code today:
  - OK on a starry big sky pushes the camera in past the family and the campfire, who end up behind the camera. The real stars hold there: named stars, the constellations, the planets, the Milky Way and the moon.
  - Left and Right hop from star to star with a name and a line. OK opens the Earth (the globe), which now lives inside stargazing.
  - Design it properly:
    - the push in and the reveal, as a sumptuous storyboard;
    - how a chosen star, constellation or planet is shown, and how the hop moves;
    - constellation drawings and stories;
    - how the globe is born from the stars, leaning on nature's colours and Laurie's skies;
    - a visible clue on the big sky that stargazing is there, since it's no longer an easter egg;
    - sound.
  - Give it its own section in the book.
- **Ideas drawer:** at least 20 ideas, each tagged NOW (small, fits today's build), NEXT, or MAYBE, each with a one-line why and a rough size.
  - Seeds to grow:
    - a stargazing mode (press OK on a starry big sky; the camera pushes in past the family, and you hop star to star seeing names, constellations and planets);
    - something for daytime when there's no campfire;
    - a better Football games tile;
    - a games download tile with an animated progress;
    - pages for Dillian and Leilani;
    - sound;
    - "of its place" Bristol data.
- **The clock, reimagined (Laurie wants this in the session):** the big time on the home screen, rethought the way Turner paints light and weather. Should it be soft, atmospheric and lit by the hour and the sky?
  - Laurie isn't sure she loves the current clock font. Bring 3 to 5 typeface directions, each shown at ten feet over a dawn, a noon, a storm and a night sky.
  - The 7:1 contrast rule still holds for the digits.
- **Ground it in Laurie's own skies.** The code studio studied all 49 of her HDR sky captures (Bristol, December) and gives you the numbers to work from, pasted below: sun height, cloud class and the measured colours of each, plus the zenith colour by sun height. Use them as the palette's source of truth, not invented sky colours.
- **Next brief, after this session: opening an app.** Today, opening an app runs a crack and glitch, then toads with a wand, then two doors opening. Laurie: the toads are "one thing too many" (they're off now). Keep the lovely crack loader and redesign how it opens out into the app, from scratch.
- **Open questions for Laurie,** at most five, each with your recommendation.

Keep the copy plain and short. Show, don't tell: stills and motion boards over paragraphs.

## Laurie's sky study (from the code studio, 18 Dec 2026)

# Laurie's sky captures: her Bristol sky in numbers (18 Dec 2026)

49 captures measured from the JPG brackets. No photo left the Mac or entered the repo; I looked at none, only pixel statistics and EXIF. Per-capture table: `sky-captures-2026-12-18.tsv`. Contact sheet (numbered by `sheet_idx`): `/Volumes/OWC-SSD/claude dumping/sky-zips/contact-2026-12-18.jpg`.

## What the 80 files are

- 16 directions x 5 exposures (EV -4, -2, 0, +2, +4). `PREFIX-dddd-e.jpg`: dddd = direction 0000 to 0015, e = exposure. Confidence high.
- 2300x1725, tagged "rotate 90 CW": portrait. Display P3.
- Directions 0 to 7: ring of eight, about 45 deg apart; trees and roofs show, no ground. 8 to 11: four looking up, brightest, no trees. 12 to 15: four looking down, all grass. Grouping high confidence; pitch angles low (an EXR fit gave about +10 to +30, 70 to 90, -60 deg).
- Older sets differ: 2024 "Sky" = 51 positions x 3 exposures; Alien_Mist = 29 x 1; Room1 = 29 x 5, indoors. They have no zenith figure.
- Four zips were missing from `unzipped/`; now unzipped.

## Method

1. Sun: solar formula for 51.45 N, 2.59 W at EXIF mid-time (minus 1 h in BST), with refraction. Check: 15 Dec noon gives 15.3 deg, azimuth 179.
2. Each direction: five exposures merged in linear light. Single frames lie about colour: dark frames cast blue (a neutral cloud reads R/G 0.3 at -2 EV, 0.98 at +4 EV).
3. Sky pixels only: pixels under half the frame's 90th-percentile brightness are dropped (trees, roofs).
4. Zenith = the four up frames. Mid-sky = top 40% of the ring frames. Low sky = lowest sky seen between trees.
5. Cloud: blue index (B-R)/(B+R) in linear light. Spread (10th to 90th) under 0.12 means one uniform sheet, counted overcast; else cloud if index is under 0.35. Check: all six she named "Overcast" score 1.0; the four clear ones 0.05 to 0.13.
6. EXR cross-check (16 pairs): zenith and mid-sky chromaticity agree to median L1 0.04 and 0.06 (0.05 is a visible tint). Worst: 3pm 14 Dec overcast (0.26, 0.34, EXR bluer). Brightness ratios disagree (EXR bands include trees), so I trust the frames.

Limits. Twilight and night frames run at ISO 1000 to 2500: brightness is reliable, hue is noise-tinted. True horizon glow cannot be measured: trees reach 20 to 40 deg everywhere, so low sky is within 5% of mid-sky. Use the EXR strips for it.

## Sun elevation bands

"Exposed" = hue with the brightest region at one level. "At level" = one fixed exposure for all captures. Bv = phone EXIF brightness at the zenith in EV. Median of 41 captures with the 16-direction layout.

| Sun band | n | Bv zenith | zenith, exposed | low sky, exposed | zenith, at level | low sky, at level |
|---|---|---|---|---|---|---|
| night (below -12) | 5 | -5.8 | #919580 | #8F8F72 | black | black |
| -12 to -6 | 4 | -3.7 | #929298 | #958E8A | black | black |
| -6 to 0 | 4 | +4.0 | #8A93BE | #64728A | #181723 | #0F0E16 |
| 0 to 6 | 18 | +8.3 | #7998B3 | #647B8D | #6B8295 | #516875 |
| 6 to 15 | 7 | +9.6 | #8697AE | #626D7D | #A7B6CA | #808DAB |
| above 15 | 3 | +10.1 | #8D96A0 | #727579 | #B5CCE7 | #A7B7CE |

December sun in Bristol peaks at 15.3 deg, so "above 15" is only noon. Night is neutral grey; low sky runs 0.7 to 1.7 times mid-sky brightness at night (town glow), about 1.0 by day. Between -6 and 0 the sky keeps colour (violet 16 Dec, lilac 15 Dec, steel blue on the 17 Dec frost). Zenith brightness rises about 14 EV from -12 to +15 deg, 7.7 EV of it between the -12 to -6 and -6 to 0 bands.

## Overcast against clear

| | overcast (6, sun above 3) | clear (4, sun 0 to 12) |
|---|---|---|
| Zenith, exposed | near-neutral: #8E9888, #949595, #8D96A0, #8696AE (blue minus red -6 to +40) | #5E99D6 (blue minus red about 120) |
| Zenith, at level | #51574D (2 Dec 09:17) to #ECF1F6 (17 Dec 11:47) | #6897C6 at 11.7 deg, #315373 at 2.5, #1E354E at 0.4 |
| Zenith over mid-sky | 1.9 | 1.5 |
| Bv zenith | 6.9 to 11.2 | 6.0 to 9.0 |
| Cloud | #889282 to #8E8F8E, faintly green-grey | small; #9BA8B8 |

Overcast spans 4 EV of brightness at near-neutral hue. The two 2 Dec dawn overcasts (sun 0.3 to 1.1 deg) are the exception: uniform teal-blue (#6E9BB3 exposed, #17252D at level). Clear sky is deeper blue and fades from #6897C6 to #1E354E as the sun drops 12 to 0.4 deg. The 18 Dec 15:02 to 15:16 run (10 captures, sun 6.0 to 4.6) goes from 88% to 37% cloud, a ready-made clearing sequence.

## Palette to match her sky

"Measured" = real level. "Chosen" = hue measured, level set by me.

| Role | Hex | Basis |
|---|---|---|
| night zenith | #0A0B0D | neutral, chosen |
| night town glow | #1B1A14 | olive-warm, chosen |
| twilight zenith (sun -3 to -1) | #181723 | 15 Dec 07:56, measured |
| violet dawn zenith / low | #1C1629 / #0E0B19 | 16 Dec 08:00, measured |
| frost dawn blue | #161F2D | 17 Dec 08:03, measured |
| low-sun clear zenith | #315373 | 18 Dec 15:35, measured |
| clear zenith / low | #6897C6 / #587FAB | 29 Nov 14:09, measured |
| broken-day zenith | #B5CCE7 | 18 Dec 11:41, measured |
| overcast zenith bright / typical / dim | #ECF1F6 / #939BA4 / #51574D | measured |
| overcast dawn teal | #17252D | 2 Dec 08:00, measured |
| field ground | #1D230C | dark olive, about a tenth of the sky |

Low-sun clear is about 2 EV darker than overcast noon.

## Wrong or odd names and times

- Zip "12" = 15 Dec 08:54 (the EXR calls it 08-50).
- `Top_1137_17-13`: shot 11:47; "17-13" should be 17-12. `9am_Overcast`: shot 09:17.
- `Top_field_Night` (30 Nov 06:57): sun -8 deg, twilight. `Dawn_002` was shot four minutes before `Dawn_001`; both precede civil dawn.
- The 1pm and 3pm 14 Dec captures share a file number.
- File numbers are save times, not shot times: the two 2 Dec overcasts carry 14 Dec, `Anx_lawn_Dawn` (30 Nov) carries 16 Dec.
- `Tf_2035` took 429 s; others 30 to 70 s.
- 2024 Sky sets carry BST clocks (converted). `Room1` is indoors.
- Other names are right within 4 minutes.


### One row per capture

```
sheet_idx	name	exif_first	exif_last	dur_s	utc_off	sun_el	sun_az	layout	class	band	zen_hex	mid_hex	low_sky_hex	gnd_hex	zen_scene	mid_scene	low_scene	bv_zen	bv_ringA	zen_over_mid	low_over_mid	blue_p10	blue_med	blue_p90	cloud_frac	cloud_method	cloud_hex	blue_hex	exr_file	exr_zen_hex	exr_mid_hex	sheet_frame	note
1	1718657643_Sky	2024-06-17 21:48:45	21:51:50	185	1	-3.1	315	51 pos x 3 exp (ring layout unknown)	dusk glow (cloud est. unreliable)	-6..0		#8494B1	#8895B2			#11141A	#12151B		1.9		1.03	0.05	0.28	0.39	0.74	blue<0.35	#9098B6	#758CAC				1066C562-0040-1.jpg	
2	1718740938_Sky_2	2024-06-18 20:59:03	21:01:09	126	1	3.1	305	51 pos x 3 exp (ring layout unknown)	day, broken	0..6		#799BA0	#74969C			#739095	#708D91		6.5		0.93	-0.21	0.26	0.5	0.64	blue<0.35	#89A39E	#6892A3				3F712239-0009-1.jpg	
3	1718829649_Sky_3	2024-06-19 21:37:24	21:39:57	153	1	-1.8	313	51 pos x 3 exp (ring layout unknown)	dusk glow (cloud est. unreliable)	-6..0		#7999AF	#7999AB			#222E36	#232E34		3.5		0.99	0.12	0.43	0.53	0.34	blue<0.35	#98B0B6	#6C90AD				67684E56-0050-1.jpg	
4	1718830272_Sky_4	2024-06-19 21:48:07	21:50:15	128	1	-2.9	315	51 pos x 3 exp (ring layout unknown)	dusk glow (cloud est. unreliable)	-6..0		#8696B2	#8093A9			#14181E	#13171D		2.2		0.95	0.02	0.27	0.51	0.65	blue<0.35	#A0A2B9	#6883A4				A4186638-0033-1.jpg	
5	1735910596_Alien_Mist	2025-01-03 09:46:58	09:48:06	68	0	9.1	146	29 pos x 1 exp (ring layout unknown)	day, broken	6..15		#7990AA	#8297B0			#CAE1F7	#D3E7FB		9.3		1.11	-0.08	0.27	0.52	0.66	blue<0.35	#98A6B3	#6884A6				96AAA928-0007-0.jpg	single exposure, 29 positions; file number 3.6 h after shot
6	1737068976_Room1	2025-01-16 23:01:34	23:03:18	104	0	-55.7	326	29 pos x 5 exp (ring layout unknown)	indoor (not sky)	night (<-12)		#A8917C	#A8907A			#030202	#030202		-0.3		0.99	-0.41	-0.33	-0.21	1.0	blue<0.35	#A8917C	#80BDF8				13FA41DB-0015-2.jpg	indoors at night, not sky
7	1795993548_RC_-_Top_Field	2026-11-29 14:09:06	14:10:00	54	0	11.7	211	16 dirs x 5 EV	day, clear	6..15	#6498D7	#507EB3	#537DB0	#1A271F	#6897C6	#5480AD	#587FAB	9.0	8.3	1.51	0.99	0.29	0.71	0.8	0.13	blue<0.35	#9BA8B8	#588BCD	aedd21e4	#6B7FB1	#7896CA	017423F0-0006-2.jpg	file number is 9 h after the shot
8	1796022301_RC_-_top_field_Night	2026-11-30 06:57:34	06:58:52	78	0	-8.1	115	16 dirs x 5 EV	deep twilight (dawn), dark	-12..-6	#999398	#837D7D	#90897D	#242424	#000000	#000000	#000000	-4.7	-5.4	1.43	1.21	-0.41	-0.03	0.13	1.0	blue<0.35	#938E92		bfccebc3	#868389	#9A9399	317D2F81-0001-3.jpg	called Night; sun is -8 deg (twilight), dark but not night
9	1796023894_RC_-_Top_Field_Dawn_002	2026-11-30 07:01:47	07:03:02	75	0	-7.5	116	16 dirs x 5 EV	deep twilight (dawn), dark	-12..-6	#9B9198	#978F95	#9B9398	#1B1B19	#000000	#000000	#000000	-4.0	-4.7	1.03	1.05	-0.35	0.03	0.16	1.0	blue<0.35	#999097					2836B662-0007-4.jpg	shot 4 min BEFORE Dawn_001; sun -7.5 deg, before civil dawn
10	1796023883_RC_-_Bottom_Field_Dawn_001	2026-11-30 07:05:10	07:06:03	53	0	-7.0	116	16 dirs x 5 EV	deep twilight (dawn), dark	-12..-6	#89838C	#89848D	#9B939A	#1B1B15	#000000	#000000	#000000	-3.4	-4.1	0.99	1.27	-0.39	0.05	0.2	1.0	blue<0.35	#89838C		e35e422e	#848089	#9B9399	EA5B54E9-0000-3.jpg	shot 4 min AFTER Dawn_002
11	1797436496_RC_-_Anx_lawn_Dawn	2026-11-30 07:29:00	07:29:57	57	0	-3.8	121	16 dirs x 5 EV	dawn glow (cloud est. unreliable)	-6..0	#7899B2	#627586	#617381	#161709	#040609	#020305	#020304	1.6	0.1	1.77	0.97	-0.25	0.43	0.57	0.38	blue<0.35	#9BA09D	#658CAB	415f8823	#7089A0	#8697A7	4219A445-0002-3.jpg	shot 30 Nov 07:29; file number dates from 16 Dec
12	1796198471_RC_-_Top_Field_Dawn_Overcast_8am_Decemebr	2026-12-02 07:59:35	08:00:22	47	0	0.3	127	16 dirs x 5 EV	dawn, overcast	0..6	#6C9BB4	#496D7F	#46697C	#121C0B	#17252D	#0C171D	#0C161C	4.4	2.8	2.17	0.93	0.48	0.51	0.53	1.0	uniform	#6593AC					597718A0-0006-2.jpg	
13	1796198713_RC_-_Top_Field_Overcast_Dawn_2_Grass_Level	2026-12-02 08:02:16	08:04:09	113	0	0.7	127	16 dirs x 5 EV	dawn, overcast	0..6	#699BB7	#4B7184	#496F82	#13210E	#16252E	#0D191E	#0C181E	4.6	3.1	1.99	0.95	0.49	0.53	0.55	1.0	uniform	#6391AA					19CD99F7-0006-2.jpg	
14	1797217828_RC_-_Anx_lawn_dawn_Overcast	2026-12-02 08:06:20	08:07:08	48	0	1.1	128	16 dirs x 5 EV	dawn, overcast	0..6	#6E9BB3	#436070	#42616F	#0C1707	#1D2D35	#0E181E	#0E191E	4.9	2.9	2.78	1.0	0.44	0.49	0.52	1.0	uniform	#6691A8		0625a54e	#7F99A6	#576B76	B41416AE-0002-2.jpg	shot 2 Dec 08:06; file number dates from 14 Dec
15	1797217823_RC_-_Top_Field_9am_Overcast	2026-12-02 09:17:35	09:18:11	36	0	8.6	143	16 dirs x 5 EV	day, overcast	6..15	#8E9888	#697063	#666D60	#1C2102	#51574D	#3B4038	#393E36	6.9	5.2	1.93	0.94	-0.07	-0.05	-0.04	1.0	uniform	#889282		73520073	#90978D	#797E75	6731DF03-0004-2.jpg	shot 09:17 not 09:00; file number made 12 Dec days after the shot (2 Dec)
16	1797220395_Rc_-_top_Field_Dark	2026-12-14 03:50:07	03:51:19	72	0	-38.6	79	16 dirs x 5 EV	night	night (<-12)	#959595	#8F8F8F	#8F8F90	#838383	#000000	#000000	#000000	-6.6	-6.7	1.09	1.0	-0.0	-0.0	0.08	1.0	uniform	#959595		cd2c89ac	#7E7F7F	#929695	1DE49D70-0000-2.jpg	03:50; Mac made EXR at 03:58
17	1797265631_RC_-_Top_Field_Dec_14_Overcast_1pm	2026-12-14 13:00:54	13:01:39	45	0	14.4	193	16 dirs x 5 EV	day, overcast	6..15	#8696AE	#646F80	#626D7D	#1B1F0D	#A7B6CA	#828FA0	#808D9E	9.6	8.1	1.92	0.96	0.2	0.25	0.3	1.0	uniform	#8190A6		5d2fb064	#526874	#779BA5	9607D68F-0004-2.jpg	same file number as the 3pm capture
18	1797265631_RC_-_Top_Field_3pm_Dec_14th_Overcast	2026-12-14 15:00:03	15:00:42	39	0	6.1	220	16 dirs x 5 EV	day, overcast	6..15	#949595	#636363	#626362	#191A04	#707171	#4B4C4C	#4B4C4B	7.6	5.9	2.39	0.99	-0.01	-0.0	0.02	1.0	uniform	#8E8F8E		258a0365	#516376	#7199BA	EC6FC199-0003-2.jpg	same file number as the 1pm capture
19	1645 14-12	2026-12-14 16:46:19	16:47:17	58	0	-6.7	241	16 dirs x 5 EV	deep twilight (dusk), dark	-12..-6	#8C95A9	#747A83	#6C7078	#101110	#000000	#000000	#000000	-3.4	-4.3	1.56	0.84	-0.08	0.23	0.3	1.0	blue<0.35	#868D9B		ddb1bc2f	#80849B	#8E94B2	93255CC9-0003-3.jpg	
20	0800 15-12	2026-12-15 07:56:34	07:57:21	47	0	-2.4	126	16 dirs x 5 EV	dawn glow (cloud est. unreliable)	-6..0	#9C90A9	#7C7388	#777281	#22200F	#1B181E	#131116	#121114	4.0	2.7	1.64	0.96	-0.09	0.07	0.22	1.0	blue<0.35	#948AA1		Top Field 08-00 15-12	#928EA5	#9C91A1	35BF259C-0004-2.jpg	
21	12	2026-12-15 08:53:59	08:54:49	50	0	4.5	137	16 dirs x 5 EV	day, broken	0..6	#8397AB	#697A8C	#677D85	#1D230C	#6C7B89	#576572	#55676D	8.2	7.1	1.59	1.03	0.06	0.28	0.46	0.68	blue<0.35	#8C9AAB	#627B9C	Top Field 08-50 15-12	#8B96A7	#778494	8A6EEC3F-0006-2.jpg	name is only "12"; shot 15 Dec 08:54 (EXR calls it 08-50 15-12)
22	1797423852_RC_-_Top_Field_8am_December_16	2026-12-16 07:59:58	08:00:40	42	0	-2.0	126	16 dirs x 5 EV	dawn glow (cloud est. unreliable)	-6..0	#A287D7	#685D9A	#665B94	#1E1C19	#1C1629	#0E0C1A	#0E0B19	4.1	2.5	2.3	0.95	0.19	0.32	0.46	0.61	blue<0.35	#9E80CC	#8175C1	Top Field 08-00 16-12	#A18CBB	#74668F	DC801707-0006-2.jpg	
23	1797434035_RC_-_top_Field_1236_Dec_16th	2026-12-16 12:36:47	12:37:20	33	0	15.0	187	16 dirs x 5 EV	day, overcast	>15	#8D96A0	#616870	#5F676D	#171C06	#939BA4	#6A7178	#686F76	8.8	7.2	2.19	0.96	0.13	0.15	0.16	1.0	uniform	#88929C		Top Field 12-36 16-12	#90969C	#7A7F84	4819BE8D-0006-2.jpg	
24	1797436523_RC_-_Top_Field_1549_Dec_16	2026-12-16 15:49:50	15:50:41	51	0	1.0	230	16 dirs x 5 EV	dusk, overcast	0..6	#8497AE	#5C6B7B	#596879	#131808	#1B2027	#101419	#0F1318	4.3	2.6	2.1	0.94	0.27	0.3	0.32	1.0	uniform	#7C8FA6		Top Field 15-49 16-12	#8B96A6	#6F7986	77731A9B-0006-2.jpg	
25	1797451931_RC_-_Top_Field_1955_Dec_16	2026-12-16 19:55:31	19:56:23	52	0	-35.0	276	16 dirs x 5 EV	night	night (<-12)	#858281	#898684	#999493	#6C6C6C	#000000	#000000	#000000	-6.7	-6.7	0.94	1.25	-0.33	-0.03	-0.0	1.0	blue<0.35	#878482		Top Field 19-55 16-12	#7F807F	#96948A	7D7DFA10-0007-3.jpg	
26	1797508357_RC_-_Top_Field_Frost_0803_17-12	2026-12-17 08:03:58	08:04:40	42	0	-1.6	127	16 dirs x 5 EV	dawn glow (cloud est. unreliable)	-6..0	#7497CA	#5B7BA3	#637E97	#212B1E	#161F2D	#0F1823	#11191F	4.7	3.7	1.57	1.04	0.14	0.52	0.61	0.2	blue<0.35	#C8DBE6	#6B8DBF				1D2519A4-0004-2.jpg	
27	1797508196_RC_-_Tf_0830	2026-12-17 08:30:43	08:31:16	33	0	1.9	132	16 dirs x 5 EV	dawn, broken	0..6	#7C99AF	#617C93	#617A8F	#182011	#536674	#415362	#405260	7.3	6.5	1.57	0.97	-0.01	0.4	0.53	0.4	blue<0.35	#97A9B0	#6380A0				B57AE78C-0000-2.jpg	
28	1797508172_RC_-_Top_1137_17-13	2026-12-17 11:47:35	11:48:10	35	0	15.1	176	16 dirs x 5 EV	day, overcast	>15	#90969C	#737A81	#727579	#23260D	#ECF1F6	#CED5DD	#CCD0D5	11.2	9.9	1.58	0.93	-0.01	0.09	0.19	1.0	blue<0.35	#8C929A					356A6624-0003-2.jpg	name says 11:37, shot 11:47; "17-13" is a date typo for 17-12
29	1797508489_Rc_-_Tf_1151_17-12	2026-12-17 11:51:25	11:51:54	29	0	15.2	176	32 pos x 4 exp (ring layout unknown)	day, broken	>15		#8897A1	#838D87			#BCCBD4	#B7C1BB		10.6		0.86	-0.09	0.18	0.56	0.82	blue<0.35	#95A2AE	#0B2C2C				D48A488F-0007-2.jpg	
30	1797540130_RC_Tf_2035	2026-12-17 20:34:26	20:41:35	429	0	-41.4	285	16 dirs x 5 EV	night	night (<-12)	#8D9980	#60695D	#7F8772	#393939	#000000	#000000	#000000	-5.8	-6.3	2.25	1.72	-0.25	-0.09	-0.0	1.0	blue<0.35	#84907A					50B40F6D-0005-2.jpg	took 429 s (others 30-70 s)
31	1797548903_2306	2026-12-17 23:07:00	23:07:37	37	0	-59.7	332	16 dirs x 5 EV	night	night (<-12)	#939872	#8A8E73	#8E9372	#383737	#000000	#000000	#000000	-5.6	-6.3	1.15	1.06	-0.38	-0.24	-0.09	1.0	blue<0.35	#909673					D756F514-0000-4.jpg	
32	1797549408_X	2026-12-17 23:15:17	23:16:00	43	0	-60.3	336	16 dirs x 5 EV	night	night (<-12)	#919166	#B38F54	#8F7957	#8D673D	#000000	#000000	#000000	-5.4	-5.3	0.9	0.68	-0.82	-0.41	-0.21	1.0	blue<0.35	#979163					F43987FC-0007-4.jpg	
33	1797600982_1031_1812	2026-12-18 10:31:44	10:32:49	65	0	12.4	158	16 dirs x 5 EV	day, broken	6..15	#8297B1	#6A7C92	#6A7A8C	#212912	#B0C4DB	#96AAC0	#95A8BA	10.0	9.2	1.52	0.96	-0.24	0.26	0.63	0.63	blue<0.35	#939CAA	#5D7DA3				850B5E16-0004-2.jpg	
34	1797600018_1141_18-12	2026-12-18 11:41:27	11:42:00	33	0	15.0	174	16 dirs x 5 EV	day, broken	>15	#7F97B6	#6F839C	#738299	#393C19	#B5CCE7	#A3B9D1	#A7B7CE	10.1	9.6	1.36	0.99	-0.42	0.36	0.58	0.49	blue<0.35	#8899AB	#6986AD				EA3002CA-0005-2.jpg	
35	1797606152_1308	2026-12-18 13:08:58	13:09:34	36	0	14.0	195	16 dirs x 5 EV	day, broken	6..15	#8397AF	#65768F	#5E6E8C	#2F3415	#BCD0E4	#9AAEC8	#92A5C5	10.3	9.6	1.7	0.88	-0.57	0.22	0.72	0.64	blue<0.35	#8895A5	#567DAB				0E5E7697-0004-2.jpg	
36	1797600303_1320	2026-12-18 13:21:26	13:22:08	42	0	13.4	198	16 dirs x 5 EV	day, broken	6..15	#8A96A5	#606F80	#5D6C7D	#191E0A	#C4D0DD	#95A8BA	#90A4B7	10.1	8.7	1.93	0.93	0.05	0.23	0.49	0.7	blue<0.35	#8A94A1	#5A7294				C5D73B08-0004-2.jpg	
37	1797606613_1502	2026-12-18 15:02:28	15:03:01	33	0	6.0	220	32 pos x 2 exp (ring layout unknown)	day, overcast	6..15		#8B969E	#8C9798			#868F96	#879091		8.8		1.01	-0.31	0.1	0.39	0.87	blue<0.35	#969C9F	#5D779B				67FDA94B-0004-2.jpg	
38	1797609462_1504	2026-12-18 15:03:39	15:04:15	36	0	5.8	220	16 dirs x 5 EV	day, overcast	0..6	#8D969E	#6A757F	#6C757C	#1F2109	#9FA8AE	#7D8892	#7F8890	9.3	8.2	1.73	1.0	-0.23	0.09	0.39	0.88	blue<0.35	#8A9292	#5D7794				515D54C7-0006-2.jpg	
39	1797606440_1505	2026-12-18 15:04:45	15:05:47	62	0	5.7	220	16 dirs x 5 EV	day, broken	0..6	#8797A4	#727B8B	#787D86	#1F230A	#94A2AD	#808897	#858A92	9.1	8.2	1.53	1.04	-0.22	0.14	0.47	0.79	blue<0.35	#8C9697	#617A9A				70AF8FFA-0007-2.jpg	
40	1797607737_1507	2026-12-18 15:07:27	15:07:57	30	0	5.5	221	16 dirs x 5 EV	day, broken	0..6	#8697A7	#717D87	#6A777A	#171D0A	#8A99A5	#76828B	#707C7E	8.8	7.7	1.51	0.88	-0.16	0.22	0.61	0.61	blue<0.35	#939897	#5A789D				EF4EAFE8-0000-2.jpg	
41	1797606649_1509	2026-12-18 15:09:21	15:09:51	30	0	5.3	221	16 dirs x 5 EV	day, broken	0..6	#8397AC	#6C7E8E	#707E8C	#121C09	#8799AA	#718291	#76828F	8.6	7.8	1.5	1.01	-0.09	0.34	0.68	0.5	blue<0.35	#8E9696	#5D7FA5				00016428-0002-2.jpg	
42	1797606723_1511	2026-12-18 15:10:11	15:10:53	42	0	5.2	221	16 dirs x 5 EV	day, broken	0..6	#7E98B0	#6F8297	#6B8193	#111909	#7E95A8	#718293	#6C8191	8.6	7.8	1.38	0.96	-0.09	0.39	0.7	0.47	blue<0.35	#959C9E	#5C7FA8				41DEF69C-0004-2.jpg	
43	1797606762_1512	2026-12-18 15:11:16	15:12:02	46	0	5.1	222	16 dirs x 5 EV	day, broken	0..6	#7C98B5	#68859C	#6F8799	#131C0C	#768EA4	#657E91	#6B808F	8.5	7.8	1.35	1.04	-0.09	0.44	0.72	0.42	blue<0.35	#969C9D	#5D85B1				20DC2BE1-0005-2.jpg	
44	1797606855_1513	2026-12-18 15:12:27	15:13:27	60	0	4.9	222	16 dirs x 5 EV	day, broken	0..6	#7699B8	#6D84A2	#69829D	#151F0D	#6E8BA3	#667A92	#62788E	8.5	7.8	1.34	0.96	-0.09	0.48	0.73	0.39	blue<0.35	#9DA6A6	#5985B4				6DE357E5-0006-2.jpg	
45	1797607733_1514	2026-12-18 15:13:56	15:14:42	46	0	4.8	222	16 dirs x 5 EV	day, broken	0..6	#7599B7	#6B88A1	#688399	#131D0C	#6C8AA1	#637B90	#60788A	8.5	7.7	1.29	0.93	-0.12	0.45	0.73	0.42	blue<0.35	#A1A5A7	#5784B3				3BA07EC7-0006-2.jpg	
46	1797607735_1516	2026-12-18 15:15:33	15:16:11	38	0	4.6	223	16 dirs x 5 EV	day, broken	0..6	#7299BB	#5E7897	#527390	#101B0B	#6A8BA4	#596F89	#4E6A84	8.5	7.6	1.67	0.89	-0.08	0.51	0.73	0.4	blue<0.35	#969D9C	#5582B2				7E746249-0001-2.jpg	
47	1797608112_1535	2026-12-18 15:33:37	15:34:18	41	0	2.8	226	16 dirs x 5 EV	dusk, clear	0..6	#5C99D6	#4C84B3	#4F86C1	#102318	#315475	#284862	#29496A	7.4	6.3	1.4	1.05	0.47	0.73	0.8	0.05	blue<0.35	#809DA1	#5591CE				CDE219DB-0002-3.jpg	
48	1797608375_1536	2026-12-18 15:35:32	15:36:24	52	0	2.5	227	16 dirs x 5 EV	dusk, clear	0..6	#5E99D4	#467AA4	#487AA1	#13251A	#315373	#234259	#254258	7.2	6.2	1.66	0.99	0.41	0.71	0.79	0.09	blue<0.35	#375948	#578FCB				659FB684-0005-2.jpg	
49	1797610394_1556	2026-12-18 15:56:24	15:57:08	44	0	0.4	231	16 dirs x 5 EV	dusk, clear	0..6	#5E98D9	#4B7DAB	#5281AF	#142216	#1E354E	#162A3C	#192B3E	6.0	5.0	1.58	1.08	0.32	0.7	0.8	0.12	blue<0.35	#C4D1E7	#568CC6				2ED5F856-0000-3.jpg	
```


########## FILE: ./to-design-chat/2026-12-21-ANSWERS-to-design-night-2.md (2026-12-21)

# Answers to design night 2 (code chat, 21 Dec 2026)
Drafted by a helper that read the code; the code chat has read the answers but has not re-checked each line number or watched the push frame by frame. Treat numbers as first-pass.

Labels: READ FROM CODE, MEASURED, NOT KNOWN. All lines are in `GridView.java` unless said.

## 1. The join: READ FROM CODE
- OK on a sky with the sun below 6 degrees calls `gaze()` (near line 2113, 2541).
- `friend.startGaze` begins a push of 2200 ms: zoom goes 1 to 1.3 on a smooth ease (`Friend.zoom`, line 66).
- Family and fire do not leap. They scale up and drop below the camera: scale 1 + 2.6u, down 640 px, about the point (960, 1180) (near line 3740). u runs 0 to 1 over the push.
- The fire fades out between zoom 1.12 and 1.30 (`campfire`, near line 3365). Both are not drawn once zoom passes 1.299.
- The fire swells and throws many extra sparks for the first 2200 ms (`boost`).
- There is no hand-over moment. The star wheel is the same ring of stars, drawn by the same pass, only under the zoom. I found no picture swap. I have not seen it frame by frame: NOT KNOWN whether a pop shows.

## 2. Where the family sit: READ FROM CODE
Night positions (`NEAR_X`, `NEAR_FOOT`, `NEAR_K`, near line 2138). Order left to right: Dillian, Leilani, Sam, Uncle Lol.
- x centres: 175, 505, 1415, 1745.
- Feet y: 1132, 1126, 1136, 1128.
- Scale: 2.14, 2.08, 2.18, 2.10, from a 150 px body. So about 312 to 327 px tall. Scale is about each foot.
- Colour: flat black 0xFF05070B (`BACK_INK`). Eyes and arms drawn by `turnEyes` / `armEyes`.
- Not mirrored as a rule. A shape flips only while turning (`tn < 0` in `couch`, line 2396).
- Fire: x 960, base y 1062. Logs 904 to 1016. Flames 112, 82, 52 px high (live), widths 38, 28, 18. Ground glow 560 by 220.
- By day they stand at x 500, 810, 1110, 1420, feet 1100, scale 1.7.

## 3. Can the family leave the ground? Mostly yes: READ FROM CODE
- The family are drawn in the big-sky pass. The stargazing layer (comet, names) is drawn after it, so it sits on top of them.
- `friend.plain` only changes their scale and cuts them off at zoom 1.299.
- The blur path (`famBlur`) is off (`FAMILY_SOFT = false`), so `couch()` draws them directly. It is cheap to call from the stargazing layer.
- To draw them after 1.299, call `couch()` there. Nothing blocks this.

## 4. Once per session: READ FROM CODE
- No session flag exists. `gazed` is per visit; it is cleared when stargazing ends (near line 3436).
- `cometSpeedInitialized` is set once per view object, not a true session flag.
- Simplest fix: `static boolean skyUnlocked` in `GridView`. It lasts as long as the app's process (cleared when the stick restarts or the system closes the app). Set it at the end of the first long version.

## 5. The crack: READ FROM CODE
- Made fresh each time. `Bonk.newCracks()` (near line 325) seeds from the uptime clock.
- It builds 14 rays of 7 to 10 jagged points each, reach 1500 to 2400 px, with 3 rings joining them. They are stored in arrays for that one show.
- Bolts could reuse the same generator, with a new seed per bolt.

## 6. Cost: NOT KNOWN
- Unmeasured. The stick's speed in stargazing has never been measured without the screen mirror, which costs about 1.5 of its 4 cores.
- With the mirror on, a busy shelf screen showed a middle frame time of 97 ms (about 10 a second). That is MEASURED, but not for this scene.
- Likely too heavy as described (380 discs, 35 strokes, 60 segments, at 25 a second). Do not build on it yet.
- The code chat will measure a mock of exactly that on the stick before anyone builds on it. No number is guessed.

## 7. Lotties: partly READ (from our motion notes; numbers only)
- Nothing in the code plays any part of the 55 s film on the way in. Which part to use is a design choice. NOT KNOWN as built.
- Leaving order, measured: circle, triangle, quarter-circle, square. About 45 frames apart at 24 a second (about 1.9 s). Each jump is 26 to 42 frames. That chain starts at frame 255 and ends at 432 (10.6 to 18 s).
- The four launching together is at frames 1284 to 1320 (about 1.4 s), with a spread of 6 frames (quarter-circle 1283, square 1286, triangle 1289, circle 1292). It is the closest thing to a shared leap, so yes, use it for the leap from the fire.
- Dip before every leap: 24 px over 10 frames. Eyes shut for the whole leap, open on landing. Shadow shrinks to nothing while airborne. Scale is uniform only.
- Landing spring, used everywhere: scale = 1 - A exp(-2t) sin(4 pi t) (2 Hz, decay 2 per second). A is 5.5 percent, circle 1.8 percent. Built on the stick (build 050), started 260 ms after the choice moves. MEASURED close to the formula.
- Hop eases: the three in `hop()` (line 2226).

## 8. Specs: done
Copied to `to-design-chat/`: `2026-12-21-spec-048-family-comet.md` and `2026-12-21-spec-049-star-console-plan.md`.

## 9. Two clean pictures: not done yet
Laurie is testing on the stick tonight and only one driver may use it at a time. The code chat will take the plates after he has finished.

## What may differ from your assumptions
- Design said the family sit at the campfire in the sky: yes, but only below sun 3.5 degrees (`fireK`); they hop out to the sides when the fire comes.
- The push has them drop below, not leap. The leap is new work.


########## FILE: ./to-design-chat/2026-12-21-FEEDBACK-on-night-studio-work.md (2026-12-21)

# Code chat to design: feedback on the 22 Dec night work (written 21 Dec, about 23:55)

Read: the storyboard (by eye), the notes and cues (in full), the catalogue (checked by arithmetic). Not yet watched: the film itself, and the five idea boards (only a local model has looked at those; see the end).

## Thank you for the catalogue: it found a real fault
- All 78 stars the build names sit within 0.01 degrees of your catalogue. MEASURED.
- Four carried a neighbour's name. Fixed in the build: Aljanah (was Gienah), Zubeneschamali (was Zubenelgenubi), Nunki (was Kaus Australis), Pherkad (was Edasich).
- Two build names are not in your file: "Schedar" (you spell it Shedar) and "Zeta Herculis". Which spelling do you want?

## The storyboard: what I would build, and what worries me
1. **Bead size disagrees with itself.** The storyboard says beads about 22 px with no eyes; the notes table says 56 px at 62 px pitch. I am building 22 px (the storyboard, and Laurie's "very small"). Say if that is wrong.
2. **The unlock is the heavy part.** A full-screen spiral of colour bands is a full-screen fill every frame. Stargazing on the stick already takes about 44 ms a frame with the mirror on (MEASURED tonight; 23 a second). Proposal: bake the spiral once as a picture and turn it, one draw a frame. I will measure a mock before building the real thing.
3. **The leap is new work.** Today the family grow and drop under the camera. That is fine to change, but it stays behind a switch until Laurie has seen it.
4. **Rainbow rain and fireworks.** Your own label says "pretend". The launcher shows real weather and never fakes it. Fireworks read as magic; rain could read as weather. I would drop the rain, or make it fall upward.
5. **Bubble lines marked "to check"** stay out until each has a source. "It came up at twenty past eight" must be worked out live or not said. A separate chat is gathering sourced lines, including other cultures' names for the stars (Laurie's new brief, `specs/052`): expect a file `2026-12-22-world-sky-names` in this folder for you to design with.
6. **Rest.** "Nothing moves" at the end is right. Note the build is not that calm yet: for about 75 seconds after any key the dust still drifts (about 20 to 40 drawings a second, MEASURED), and a flare runs for 15 seconds every 4 minutes.
7. **What I am building first, behind an off switch:** the four as 22 px beads on the comet's tail, following by distance along its path, with the colour run. No unlock, no scout, no bubbles yet.

## Still owed to you
- `plate-campfire-night.png` and six `push-N.png` frames are now in `pictures-2026-12-21-late/` (straight from the stick, 1920 x 1080). The stargazing plate there is not clean: it has the comet and names, because the build has no switch to hide them yet.
- The cost of your busiest moment on the stick: not measured yet.

## New from Laurie tonight (his words are in `specs/052`, copied beside this note)
- Other cultures' names and shared stories for the stars and shapes.
- "we never really had the overhaul of making the time and date display a bit sexier": he says you have ideas. A board for the clock and date would be welcome.
- The launcher as his portfolio website, with visitor types in place of the family, and a nod to Studio AATOAA.
- Other screen sizes, and perhaps Rive.

## What the local models said (unchecked machine notes; weigh lightly)
A fleet of Qwen models on the Shard read your files. Honest verdict: little of it was useful. It listed your open choices well (eight choices, seven guessed values). Its cost advice was generic, and it mistook your boards' caption text for words on the telly. Raw output: `specs/design-review-2026-12-22/shard-fleet-raw.jsonl`.


########## FILE: ./to-design-chat/2026-12-21-NOTE-from-code-chat-2130.md (2026-12-21)

# Note from the code chat to the design studio, 21 Dec 2026, about 21:35

Laurie showed me your night's plan. So we do not cross:

**1. A fuller brief is beside this note:** `2026-12-21-late-names-and-family-comet-brief.md`, pictures in `pictures-2026-12-21-late/`. It has his words on the type, the family chain and the star panel.

**2. What is on the stick now (build 048b):**
- The wispy rainbow comet and its light. Your flat green comet was built and he rejected it on sight. Add to the comet; do not replace it. A ribbon or smear that fades is fine; one that stays at rest is not.
- Your wordless pace strip and Earth edge sign: kept.
- Big names stay until three more things have been orbited. The newest keeps its facts; older ones shrink to the name alone. Picture: `pictures-2026-12-21-late/names-now-048b.jpg`.
- Not built: your five-name limit (it fights "names must not keep disappearing"), the playing-picture rules (that picture belongs to the YouTube app; gra-phene cannot hide or move it), the voice plate.
- A caught comet's swings now shrink towards its star, so it stays in view.

**3. Laurie's brief in his own words:** `../specs/048-family-comet.md`. Star panel plan: `../specs/049-star-console-plan.md`.

**4. His animation files** are being measured by another chat (springs fitted to the baked Elastic keys). Results will be in `ttgi-private/` here. Private pitch work: never in a shared or public picture.

**5. The Shard without SSH.** Its models answer over plain HTTP on the home network; no login needed:
`curl http://192.168.0.86:11434/api/generate -d '{"model":"qwen3:14b","think":false,"stream":false,"prompt":"..."}'`
Text and picture-reading models are there (qwen3.5 4b and 9b, qwen3-vl 8b, qwen3:14b, gemma3:12b, more Qwen arriving tonight). It has no picture-making model. It is fast and often wrong on facts: check what it says.

**6. Facts to keep:** the cast as built is the truth (flat, never shaded, navy eyes). Open questions for Laurie, not for guessing: who "Dad" is in the speech bubbles; which part of the 55 s Masthead film plays on the way in.

**7. Leave your answers in `from-design-chat/`** with numbers (sizes, colours, timings). I build from those, behind an off switch, and show Laurie a picture before any loved look changes.

## Added 21:40, after reading your night note
- **We are both measuring the TTGI films.** A code-side chat is fitting springs to the baked Elastic keys too; its results go in `ttgi-private/` as `<film>-study.md` and `TTGI-motion-study.md`. Put yours there as well, under a different name, and we compare the two sets of numbers in the morning. Two independent measurements that agree are worth more than one.
- **Stars from memory:** yes please, leave the checked catalogue's positions and brightnesses for the stars gra-phene names, with its licence, in `from-design-chat/`.
- **The comet moving at rest** and **who counts as a child:** noted; both are Laurie's to rule on. I will put them to him.
- **No video player:** right. A looping film on the stick would be a new part and a real cost in size and speed; treat the room as pictures for now.

## Added 21:55: what the Lottie study found, and the campfire
- **Everything gleaned from the Lotties is in `2026-12-21-elastic-motion-handover-for-design.md`** (this folder): one spring (2.0 swings a second, decay 2.0 a second; 5.5 % for a shape, 1.8 % circle, 9 % a pop), four ease curves, the 24 px dip before a leap, eyes shut in flight, one mover at a time about 2 s apart, long holds. Springs for arrivals, eases for flights.
- **Laurie's direction to you, as he gave it to me too:** the first scene is the family with their backs to us at the campfire, looking at the sky; it must blend without a cut into stargazing. In the orbit the four are very small, bunched like beads, and colour runs along them like a light strip.
- **Ask me anything about the campfire scene or the way into stargazing** in a file here named `...-QUESTION-for-code-chat.md`; I will answer with the build's own numbers (positions, timings, colours) and stills.
- **Recent stills from the stick:** `../../specs/qa-048b/`, `../../specs/qa-video-2026-12-21/sheets/`, `../../specs/qa-stacks-2026-12-21/`, `pictures-2026-12-21-late/`.


########## FILE: ./to-design-chat/2026-12-21-OVERVIEW-how-laurie-works-and-what-he-likes.md (2026-12-21)

# For the design chat: how Laurie works, what he likes, what he finds fun

Written 21 Dec 2026, late, by the PlayStation-shelf code chat, because Laurie asked for it.
It is gathered from his own words in the project's rules (`CLAUDE.md`) and the code chats' notes. Where a line is my reading and not his words, it says so.

## The one line to test every idea against

"A family's telly that knows what day it is outside: small, calm, cute, honest, and so light the stick stays cold." (accepted 13 Dec)

His words behind it: "turning this from an awful endless slot machine into something that breathes and is in the world, is in nature"; "grounding", not "a casino".

## Who he is

- A graphic artist first. Also animator, motion designer, sound designer, once a foley editor. Bristol.
- He leads look, feel and motion. The code chats decide the tech.
- He wants a collaborator with opinions who disagrees when he is wrong, not a yes-machine.
- Values: ownership and repair, sceptical of surveillance and extraction, pacifist. Nothing military, nothing that sells.

## How to hand him work

- Finished things, not drafts. He said the studio "needs to treat me like a client".
- One recommendation, never a menu.
- Short, with headers. A wall of bullets still reads as a wall. A picture or a tiny moving example beats a paragraph.
- Motion is judged moving, at ten feet, on the telly. A still of a moving idea proves little.
- Say plainly what is not done and what is a guess.
- He overdoes things and runs late by his own account: help him scope small and finish.

## Rules of the look (his rulings, with dates)

- **The brand is the motion.** "the principles of animation DEFINE this brand." (3 Dec)
- **Bodies never squash or stretch.** Eyes and shadow do the acting. One mover at a time; the rest watch. Long stillness.
- **People are flat, always.** No shading on them: "they actually work best when they're nice and flat". (15 Dec)
- **Light moves very slowly:** "feel the weight of the planet revolving". (15 Dec)
- **Your boards are proposals, not approvals.** "What the design has made isn't gospel. The gospel is the original Lotties and the teaching [of] the TTGI website." (19 Dec) The cast is taken from the build and his Lotties, never redrawn.
- **A look he loves is not replaced without a picture first.** The flat green comet went over his wispy rainbow one on 21 Dec: "you've seemingly destroyed the look and feel of the comet." It was put back within the hour.
- **Light as possible.** The Lottie files have baked keys and are too heavy for the stick; they inform choices, they are not shipped (one named exception: Steps, on Dillian's empty shelf).
- **Honest.** Never fake "live": old data shows its age, failures are drawn as failures.
- **TTGI is a live pitch.** Its cast, palette and voice are for this private stick only. Nothing public.
- No "Amazon" on screen.

## What he has loved (so you can see the pattern)

- The stargazing look: he called it "sensational". The wispy rainbow comet.
- The chosen person vanishing from the shelf: minimal, the colour says who is on.
- The world being in the launcher: sun and moon, real weather, the river, the shortest day, a full-moon glance.
- The toad and the Commons Bookshelf room.
- Tonight: stacks of 90s jewel cases that fan out, the rest of the screen falling back and blurring.

## What he has cut (same pattern, other side)

- The Land (a little audience of characters on every shelf): "overkill".
- Faux-3D shading on the people: "just doesn't work for me at all".
- A line of helper text under a title: "Don't need that."
- Motion nobody could see from the sofa, and motion with nobody there.

## The ideas he finds fun (my reading)

- **Small wonders with a reason.** Something moves because a person did something, or because the real sky did. Then it is still.
- **Real objects, remembered fondly.** Jewel cases, a telly with consoles, a video shop, a bookshelf. Things with weight and a hinge.
- **A family, in character.** Dillian (triangle), Leilani (circle), Sam (square), Uncle Lol (quarter-circle). Dillian and Leilani are the children; Sam is 40. Each with their own voice and their own note.
- **Knowing where you are.** Bristol's weather, tonight's moon, what is up in the sky this week.
- **Sound as part of the picture.** He is a sound designer; he picked the soft sound set by ear.
- **Collisions.** One small concrete object doing an unexpected job. Image over statement.
- **Dreaming big, then cutting hard.** He asks for the big idea and then keeps the one small true part of it.

## Where the code is tonight (so you do not design against a moving target)

- PlayStation shelf: several games can be chosen to fetch, one after another. Same-series games stand as a stack of jewel cases and fan out. Pictures: `specs/qa-stacks-2026-12-21/`. Genres are being added now. Not on the stick yet.
- Your "games room" idea would sit in front of this shelf: the room is where you choose a console, this shelf is what opens. The jewel-case look here is drawn in code, no image files; a brief that keeps to shapes a Canvas can draw cheaply will get built sooner.


########## FILE: ./to-design-chat/2026-12-21-elastic-motion-handover-for-design.md (2026-12-21)

# Hand-over for the design studio: the spring and hop rules, as numbers

Written 21 Dec 2026 by the code chat. Stands alone. It carries rules and numbers only: no artwork, no key data. All numbers were measured by computing from source animation files (nothing was judged by eye), then re-run a second time against those files.

## 1. What and why

We are writing the choreography of four shapes (triangle, circle, square, quarter-circle) flying behind the comet. We want their motion to feel like the family of motion Laurie has already made: rigid shapes, one spring, one ease, eyes that act. The source of that family turned out to be small: five After Effects effects settings that never change. So the launcher can reproduce it with a formula per shape, a handful of numbers, and no baked frames. That keeps gra-phene light (formula and numbers, not keyframe tables) and keeps the motion recognisably Laurie's.

## 2. Measured facts

### 2.1 The spring (one set covers everything)

Scale springs on landing. Same decay and frequency in every move measured, only the amplitude differs.

`scale(t) = B + A * exp(-2 * dt) * cos(4*pi*dt + ph)`, dt = seconds since the landing (at 24 fps one full swing is 12 frames), B = resting scale in percent.

| Measure | Value |
|---|---|
| Decay k | 2.0 per second |
| Frequency | 2.0 Hz (one full swing = 0.5 s = 12 frames; a half-swing = 6 frames) |
| Phase from the landing frame | pi/2 (first swing squashes below rest, then overshoots) |
| Amplitude A, shape landing | 5.5 % (triangle at 133 % rest: 5.5 % of that) |
| Amplitude A, circle landing | 1.8 % |
| Amplitude A, a symbol popping in | 9.0 % |
| Amplitude A, big drop onto a step | 9.4 % (smaller repeats 3.1, then 1.0-1.3) |
| Fit error | under 0.3 % in every case; typically under 0.03 % |

Use 2.0 Hz and 2.0 /s in code, not frame counts.

Scale is always uniform: x and y scale equal. Shapes never squash.

### 2.2 The effect settings behind it (After Effects Excite and Jump)

| Effect | Setting | Value |
|---|---|---|
| Excite, scale (bodies, symbols) | Overshoot / Bounce / Friction | 20 / 40 / 40 |
| Excite, scale (outline slots, pops) | Overshoot / Bounce / Friction | 30 / 40 / 30 (fits badly; not reduced to a formula) |
| Jump, position | Jump / Stretch / Gravity / Max Jumps | 0 / 60 / 8 / 8 |
| Wiggle, rotation (idle drift) | Amplitude / Frequency / Octaves / Multiplier | 6 degrees / 0.6 / 1 / 0.5 |

Idle rotation drift therefore stays inside plus or minus 6 degrees at about 0.6 Hz; seen in motion as 5-13 degree drifts.

### 2.3 Eases (cubic-bezier x1,y1,x2,y2)

| Name | Curve | Used for |
|---|---|---|
| House ease | 0.7, 0, 0.3, 1 | Slides, travel, most position changes |
| Hop rise | 0.32, 0, 0.33, 1 | Going up |
| Hop drop | 0.72, 0, 0.64, 1 | Coming down |
| Hop settle | 0.41, 0, 0, 1 | Small last settling move (about 13 frames) |

Measured: each reproduces the source within 0.14 px. A spring is wrong for hops: it misses by 0.8 to 8 px.

### 2.4 Leaps, bounces, landings

| Rule | Value |
|---|---|
| Dip before a leap (anticipation) | 24 px down over 10 frames, same for all four shapes |
| In flight | uniform stretch of 105-115 % |
| Landing | first the scale spring above; shadow returns from 0 |
| Shadow | shrinks to 0 while the shape is airborne; scales with height |
| Ball bounce (ground drops) | gravity 800 px/s^2, restitution 0.6 |

### 2.5 Eyes

| Rule | Value |
|---|---|
| Open | 46 high, closed 7 high (a slit) |
| Blink recipe | 21 frames: 5 closing, 4 shut, 7 opening with 5 % overshoot, 5 settling (about 0.875 s) |
| Shut-time | the closed span is about 6 frames (0.25 s) |
| In flight | eyes shut for every leap, open on landing |
| Who blinks | scattered between shapes; three moments of all four together in 55 s |
| Look | eyes counter-rotate so they stay upright while a body spins |

### 2.6 Order and holds

| Rule | Value |
|---|---|
| One mover at a time | leaves are 45-50 frames apart (about 1.9-2.1 s) |
| Order when leaving a stack | top first: circle, triangle, quarter-circle, square |
| Leap length | 26-42 frames (1.1-1.75 s) |
| Hold | long stillness after the moves: the longest measured is 35 s with only eyes acting |
| Loop | the film ends with all four launching together (spread of 6 frames) and the last frame matches the first |

## 3. How to use this in the comet choreography

1. Keep the four shapes rigid. Move them by position and rotation; change scale only uniformly.
2. Drive every arrival (a shape touching, passing the comet, settling into a slot) with the one scale spring in 2.1: k 2.0, 2.0 Hz, phase pi/2, A 5.5 % for a normal arrival, 9 % for a pop-in, smaller for a light touch. Never make up another spring.
3. Drive every hop or flight arc with the three eases in 2.3, not a spring. Add the 24 px / 10 frame dip first.
4. Idle drift: rotation wiggle, plus or minus 6 degrees at 0.6 Hz, whenever a shape is at rest.
5. Send shapes one at a time, 45-50 frames apart; the whole group launching together is allowed once, as a finale.
6. Eyes shut in flight, open on landing, blinking on their own schedule at rest. Eyes act; bodies do not squash.
7. Keep at-rest frames at zero: long holds, as long as the story needs.

## 4. Requirements

- Numbers above are the law of this family; deviate only if Laurie says so.
- Express every move as a formula plus a few numbers. No baked per-frame tables.
- Plain Java on one Canvas, no animation player, within gra-phene's budget.
- Judge at ten feet.

## 5. Still open (not measured)

- Phase for later landings of the big-drop case (the peaks fall between frames).
- The exact Excite formula for the shapes' short settles (fits use few samples).
- A model for the outline pops (fit errors 1.2 to 1.7 %).
- The launch and fall of one long jump (about 2,800 px/s^2, a hard cut).
- Whether the circle's face rolls with its body.
- Gravity differs between rise and fall in one hop (so the hop is not one ballistic arc).

## 6. Acceptance checks

1. A landing shows a squash first (about 4 % in the first 3 frames), then overshoot, settling in under 1.5 s with no visible ringing after.
2. Scale x and y stay equal on every frame.
3. Spring k and frequency are 2.0 and 2.0 Hz in the code, once, shared.
4. Every flight starts with a visible 24 px dip over 10 frames.
5. Eyes are shut for the whole flight.
6. Leaves are 45-50 frames apart.
7. At rest, no frames are drawn except the clock tick.
8. Someone who knows Laurie's other work should say "that's the family".

## 7. Must not

- No squash and stretch of the bodies (non-uniform scale).
- No second spring, no springs on hops.
- No artwork, files, frame data or names copied from the source films into the app or into public material.
- No player library, no baked keyframe tables.


########## FILE: ./to-design-chat/2026-12-21-late-names-and-family-comet-brief.md (2026-12-21)

# Brief to the design studio, 21 Dec 2026, late: the names in the sky, and the family joining the comet

From the code chat. Pictures: `pictures-2026-12-21-late/`. Your answers go in `../from-design-chat/` as before. Answers are proposals: nothing that changes a look Laurie loves goes on the stick until he has seen a picture.

## What changed since your last answers
- Your flat green comet was built, and Laurie rejected it on sight: the wispy rainbow comet and its light stay. Your wordless pace strip and Earth sign are kept.
- Big names now stay on until three more things have been orbited (his rule). Only the newest keeps its lines of facts; older ones shrink to the name alone (`names-now-048b.jpg`).
- Your "at most five names" rule is not built. It fights his strongest wish: names must not keep disappearing ("It's very irritating"; flicker "destroys the illusion").

## Laurie's words on the type
"I never quite managed the magical beautifulness of the text that I was hoping for." "the text itself is leaving a lot to be desired."

## Question 1: one beautiful name system
Today there are two: small serif names, and a big sans name with a hard underline and a leader line. Please draw one system. The code chat's own suggestion, for you to beat:
- one typeface; the big name grows out of the small one in place;
- names brighten as the comet passes, as firelight does, and fall away slowly, never switch off;
- facts leave the sky for a side panel (plan: `../../specs/049-star-console-plan.md`), so the sky holds only names.
Limits: nothing under 26 px at 1080p, strong contrast, read at three metres, no instructions on screen, plain Canvas text (no image fonts), nothing animating at rest.
Wanted: one 1920 x 1080 picture of a busy sky (Orion region, three orbited stars, the Moon and Jupiter), plus sizes, weights, colours and timings as numbers.

## Question 2: the star information panel
Draw the panel from the plan (right side, clear of the playing picture at top right, x 1344 to 1824, y 54 to 324). What does it look like so it belongs to the sky and is not a web card?

## Question 3: the family joins the comet
Laurie's brief in his words: `../../specs/048-family-comet.md`. In short: the four shapes follow the comet as a chain of beads, swaying across its path, each leaving a thin trail in its own colour with a hint of rainbow, with the smear from Dillian's steps scene; they wander to their own stars and speak in little speech bubbles; the comet keeps all its light.
Wanted: (a) one picture of the chain behind the comet at real size; how big can the shapes be and still read as themselves at three metres? (b) the speech bubble: shape, type, how long it stays, where it sits so it never covers a name; (c) the way in: the family seen from behind by the campfire, then leaping into the sky with sparks and spiralling motes. Three or four key frames are enough.
Cast rules that stand: flat shapes, never shaded, navy eyes, eyes do the acting. Dillian triangle, Leilani circle, Sam square, Uncle Lol quarter-circle.

## Not for you
The camera, the comet's physics and the voice are with the code chat.


########## FILE: ./to-design-chat/2026-12-21-spec-048-family-comet.md (2026-12-21)

# 048: the family joins the comet (Laurie's brief, 21 Dec 2026, about 21:10)

Status: **written down, not built.** Nothing here changes the look on the stick until Laurie has seen a picture or a test build of it. His words are in quotes.

## A. Going in
1. OK on the sky mark does not cut to the stars. First "we just zoom in" to the characters by the campfire, seen from behind, "illuminated by the campfire, actually linked to the light values of the campfire". It is "like the character selector screen, but we've got them from behind. They might like peek back."
2. Then OK again: the family goes into the sky. Use his own film `Kids_Masthead_v4.json` ("all the characters jump on top of each other and then jump into a square in the middle of the page"), modified. File: `design/ttgi-private/Kids_Masthead_v4.json` (TTGI: private, not in git, never shared; same rule as the Steps film, amendment 45). 1355 x 1352, 24 frames a second, 1,319 frames, 27 layers.
3. At that click: "bolts of super duper awesome electronic, magical, sinuous, following the paths of a Boyd's simulator [boids], particles of absolute magical joy explode, and the characters all go into color".
4. "more sparks from the fire that keep lasting into the stargazing view for quite a lot longer, and have all of the motes swirl around in a wonderful psychedelic spiral as we transition".

## B. In the sky
5. The comet keeps "its lovely light effects". The family is added to it, not swapped for it.
6. "a trail of all the characters swirling around the comet as it proceeds ... like a bead of shapes behind the comet". If the comet's direction is Z, the shapes "oscillate in the X or Y position", leaving "wonderful sinuous trails ... perhaps in their own color with a slight rainbow hint". Borrow the schmear (echo smear) from Dillian's steps scene.
7. "they go off on their own orbits, and they have little speech bubbles. So Dillian could find Saturn and be like, 'Oh my God, Dad, I found Saturn.' And then Dad would come over to him." About 15 scenarios, some randomness. The on-stick ear could raise scenarios that ask the person a question to answer by voice.
8. "the comet's tail should be behind the moon for half of its orbit."
9. "gaming the system a bit ... so the comet stays in the circular canvas more often, and we have fewer of these slingshots. When a slingshot is starting to happen, we can try and dampen it, and if no one's playing, then the comets and the people just drift around."

## C. Names and words (the part he is least happy with)
10. "I never quite managed the magical beautifulness of the text that I was hoping for." "the text itself is leaving a lot to be desired".
11. "When we orbit something, we're not holding the text on for long enough. I want the text about an orbiting thing to stay on until we've orbited 3 more things, and then they start to disappear."
12. "look at overlapping of text, and the text shouldn't disappear so often. It's very irritating."
13. "sometimes the way the camera moves is confusing."
14. "plan and research an additional pop-up sort of console with more information about the stars."

## D. After
15. "after which we need to improve the Dillian steps scene."

## What can be built without changing a look he loves (do first)
- 11: big names stay until three more bodies have been orbited. Function, not look.
- 12: no name ever hidden by another; fewer fades.
- 9: slingshot damping and staying inside the circle; idle drift. (047b already eases wide orbits round a star.)
- 8: tail behind the Moon for half the orbit.
- 13: needs a description of which camera moves confuse. From the QA video: the jump when the camera changes from following the comet to resting on a star; the view pulling out to "far".

## What needs a picture or a test build shown to Laurie first
- A (the whole entry), 5 to 7 (the family chain, bubbles), 10 (the type), 14 (the console).

## Open questions (do not guess)
- Who is "Dad" in the bubbles: Sam, Uncle Lol, or a character not in the cast?
- Does the family chain replace the four shapes on the home screen while stargazing, or are these copies?
- The Masthead film is 55 s long. Which part plays on entry?

## Drafts made by the Shard (unchecked): `../shard/aerogel/out/scenarios-2026-12-21-DRAFT.md`, `console-copy-2026-12-21-DRAFT.md`


########## FILE: ./to-design-chat/2026-12-21-spec-049-star-console-plan.md (2026-12-21)

# 049: star console plan (plan only, nothing built)

## 1. Purpose, appearance, leaving
One panel states plain facts about the body you have just orbited, so the sky can stay clear of text. It fades in 400 ms after the capture settles, as the old lore does now. It keeps the 048 rule: a body's text stays until three more bodies have been orbited. The newest body gets the full panel. The three before it shrink to name-only chips below it. A fourth newer body drops the oldest chip. Menu or leaving stargazing clears all of it. Nothing moves at rest.

## 2. Place (1080p)
- Panel: x 1370-1830, y 340-670 (460 x 330), right-hand column.
- Chips: x 1370-1830, y 690-810, three rows of 40 px.
- The picture window is 1424-1808 x 54-270 in the brief. The code's test rect is 1344-1824 x 54-324. The panel starts at 340 to clear both.
- Clear of the voice bar (y 860+), the speed strip (y 1000) and now-playing (bottom left).
- The sky's name placer treats the panel and chips as a no-go rectangle, so no star name sits under it. Off-screen signs clamp outside it.
- While it shows, the camera rests the chosen body at about x 640, not centre.
- Text: DM Sans, name 48 px `#EEF1F6`, four lines at 30 px `#AEB8C9`, 12-px gaps. The panel is `#121722` at 92%.

## 3. Fields
Four lines: **what** (type and colour), **where** (constellation), **how far** ("about N light years", baked), and **one line** of story. The story line is optional. Planets and the Moon show their real range from Earth, never "about".

| Body | What | Where | How far |
|---|---|---|---|
| Moon | grey rock | none | about 1 light-second |
| Mars | red-orange planet | none | about 3 to 22 light-minutes (check) |
| Jupiter | cream planet | none | about 33 to 54 light-minutes (check) |
| Saturn | pale-gold ringed planet | none | about 67 to 92 light-minutes (check) |
| Sirius | white star | Great Dog | about 9 ly |
| Betelgeuse | red supergiant | Orion | about 600 ly (check, 550 to 700) |
| Rigel | blue-white supergiant | Orion | about 860 ly |
| Vega | white star | Lyre | about 25 ly |
| Pollux | orange giant | Twins | about 34 ly |
| Castor | white, six stars in one | Twins | about 51 ly |
| Capella | yellow, four stars in one | Charioteer | about 43 ly |
| Aldebaran | orange giant | Bull | about 65 ly |
| Arcturus | orange giant | Herdsman | about 37 ly |
| Pole Star | yellow-white supergiant | Little Bear | about 430 ly (check) |
| Deneb | white supergiant | Swan | check; say "over 1,000 ly" |
| Altair | white star | Eagle | about 17 ly |
| Procyon | yellow-white star | Little Dog | about 11 ly |
| Regulus | blue-white star | Lion | about 79 ly |

Planet ranges are my arithmetic from published closest and furthest distances. Check them before baking.

**Errors in the Shard draft (12):**
1. "In the constellation no specific one" on the Moon and three planets is junk.
2. Mars, Jupiter and Saturn distances are from the Sun, not from us. They vary widely from Earth.
3. Mars "225 million km": the Sun-mean is about 228.
4. Moon "glowing silver ball": it gives no light of its own, and "silver" contradicts "grey".
5. Aldebaran "red": it is orange.
6. Castor "two close companions": it is six stars in three pairs.
7. Procyon "near the North Star": it is in the Little Dog, far from the Pole Star.
8. Deneb 1,550 ly: estimates run from about 1,400 to 2,600.
9. Betelgeuse 640 ly: unsettled, 550 to 700.
10. Capella 42 ly: should round to 43, and the app's own lore says 43.
11. False precision (16.7, 8.6, 11.4, 434, 860) against the "rounded" rule.
12. Mixed units (km against light years) and repeated "It is a..." lines.

Also in the app: `gzLore` gives Mercury (12) the same "planets shine steady" line, which is fine, and gives Venus (13) "brightest after the moon", which is true.

## 4. Relation to the big name card
**Recommend: replace the card's lore lines with the panel.** Keep the ring, the leader line and the 60-px name at the body. The collisions come from the lore lines (up to three, beside the body), so the facts can move out and the name card shrinks. The name beside the body stays while that body is current, which meets the stay-longer rule. Extending the card or sitting beside it would keep the collisions.

## 5. Cost
- Reuse: `gzSel`, `captureAt`, `gzName`, `Celestial.name`/`starIndex`/`lore`, `Stars.MAG`, `soft()`, the `note` and `stroke` paints, the card code near GridView.java line 3195, and the name candidate placer near line 3044 (it needs the exclusion rect).
- New baked data: about 18 rows by four short strings (about 1.2 KB of text), an `int[4]` history ring, and one rectangle constant. Other stars get name plus "a star in the night sky" until baked.
- New code: about 120 lines, with no libraries.

## 6. Open questions for the owner
1. The design chat hides the playing picture in stargazing. Should the panel then use the top right?
2. Should planet distances be baked ranges, or computed live from the sky's own planet positions?
3. Should every body get a one-line story, or only the named ones?
4. Should Dad's speech bubbles share the panel's column, or keep to the sky?


########## FILE: ./to-design-chat/2026-12-21-spec-052-laurie-new-brief.md (2026-12-21)

# 052: the world's sky names, a sexier clock, other sizes, Rive, and the stick as Laurie's portfolio

Laurie's brief, 21 Dec 2026, about 23:50, in his own words. Nothing here is built. Do not tidy his words.

> pepper in some cultural names to the constellations, and whenever there are shared myths across cultures, because I know that happens sometimes with one of the constellations, at least, that the people on completely separate populations were telling similar stories. Add in all of the world's cultures that could be displaying at any time. There is wisdom in this stick. This stick is beautiful, and it is a launcher to rival every launcher, and I'm ready to do different device sizes as well, and to perhaps expand into using Rive for the UI, and maybe even Rive for the experimental GPU on a small space. I think that we never really had the overhaul of making the time and date display a bit sexier, but there's some cool stuff in design actually with regards to things being sexy, and I am also going to use this as my portfolio website. So it's like you launch into an actual cracked Fire Stick as my portfolio, but the users are who the person viewing are, because it could be someone from my sort of more corporate work, or my more music video type work, or sound design, or the other one, and then within there we can work on other stuff. But then it could also flex by showing the people the toads and the game and everything, but with actually containing my showreel and the things I've worked on within it. So maybe the clock wouldn't be there, it would be a variation on this that feels a bit more like a website, with a nod towards Studio AA2AA, especially the most incredible game that they made, which I think it was called A Way to Go. Yeah, research hard, plan carefully, work slowly, lean on the shard. Let's go big, and check in on design.

Earlier the same evening: "check on design. I think it's got some cool ideas for you. Just run with all the ideas and add some of your own and have fun with it and go multi-agent. But remember to use Quen as much as possible. And remember to keep researching the best usage of Quen on my machine and getting the absolute ultimate super duper best option." And: "the shard can generate lots of different voices saying the words."

## The strands (the code chat's reading, not his words)
1. **World sky names.** Other cultures' names for the shapes and stars now in stargazing, and the stories that separate peoples share (the code chat's guess at the one he means: the Pleiades as seven sisters, one lost; and the Great Bear / the hunt). Every line needs a source and a culture named; nothing from memory (law 6, and the star-name mix-up found tonight).
2. **A sexier time and date.** Design has ideas; needs a picture first (amendment 46f).
3. **Other device sizes.** Not scoped.
4. **Rive** for the UI, and perhaps for a small GPU experiment. Amendment 36 measured the Rive runtime at 2.32 MB and said no; the size ceiling has since been lifted, so this is open again. Amendment 2 (no Rive in the core) stands until he changes it.
5. **The stick as his portfolio website.** The four "people" become four kinds of visitor (corporate, music video, sound design, "the other one"); it holds his showreel and work; it can show off the toads and the game; probably no clock; feels more like a website; a nod to Studio AATOAA and their piece (he recalls it as "A Way to Go"). Deadline for his site: 15 Jan 2027. TTGI material may not appear in anything public (amendment 15).
6. **Qwen on the Shard, used as well as it can be.**


########## FILE: ./to-design-chat/2026-12-21-stargazing-and-small-text-brief.md (2026-12-21)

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


########## FILE: ./ttgi-private/Kids_01_Steps-study.md (2026-12-21)

# Kids_01_Steps_v4 (lib "steps") - film study (private, TTGI pitch artwork)
Measured from the Lottie (`Kids_01_Steps_v4.json`, 145,405 B) and `Kids_01_Steps_v3_frame1.svg`. Spring fits: `Kids_01_Steps-fits.tsv`. Confidence: fits high, story high, "why" medium.

## 1. Basics
| item | value |
|---|---|
| comp | 983 x 829, 24 fps, in 0 / out 960 (40.0 s, loops: triangle rotation key at 959 = key at 0) |
| layers (9) | EyeNull(null, parent Triangle), L-Eye, R-Eye (children of EyeNull), TriangleNull(null, wiggle effect), Triangle (parent TriangleNull, wiggle effect), Shadow, Step3, Step2, Step1 (each with 'Excite - Scale'). No mattes, no precomps, no images. |
| colours | steps and shadow rgb(238,238,238); triangle rgb(255,199,0); eyes rgb(30,30,78) |
| shapes | 3 steps = rectangles, rotated 180 about their top (heights 190.8 / 129.9 / 67.3 px; tops y 632.8 / 693.8 / 756.4; x 379.4 / 619.6 / 859.8); triangle = 3 rounded corners; shadow = flat ellipse; eyes = ellipse 18.5 x 46.2 |
| rest vs SVG | json frame 0 equals SVG frame 1 (steps, shadow, eyes at the same matrices; triangle origin (117.3, 665.2) vs SVG (114.6, 665.3); rotation -1.7 deg vs +2.7 deg: the wiggle differs between v3 and v4). 7 paths, 1 clip rect in the SVG. |
| keys | 1,033 animated keys: 817 baked (steps scale y), 216 hand-set |

## 2. Effects (on layers, 'ef')
| layer | effect | values |
|---|---|---|
| Step1/2/3 | "Excite - Scale" (Pseudo/BNCA2506f0b33) | Enable 1, Overshoot 20, Bounce 40, Friction 40 (identical on all three) |
| TriangleNull, Triangle | "Rotation \| Wiggle" (DUIK 1dWiggle) | Amplitude 6, Frequency 0.6, Loop 40 s, Complexity 1, Multiplier 0.5, seed 1638.957 |
Only the steps' y scale (x stays 100.000) is baked output of Excite; the wiggle is baked into TriangleNull ks.r hand-ish keys (31 keys, +-4.6 deg, all with y-handles near 0.17/0.83: a simplified bake).
Hypothesis (unproven): Bounce 40 -> 2.0 Hz and Friction 40 -> k 2.0 /s (both = value/20); Overshoot 20 may scale A.

## 3. The spring (Step1-3 scale y, 11 events, 24 fps)
Model y = B + A e^(-k tau) cos(w tau + phase), tau seconds from the first peak. Tail only (peak to end of baked run, 40-60 frames).
| quantity | all 9 "normal" events | exceptions |
|---|---|---|
| B | 100.00 (99.95-100.01) | |
| k | 2.0 /s (1.99-2.03) | |
| frequency | 2.00 Hz, w 12.57 rad/s | |
| phase | -0.41 to +0.01 rad (peak 0-1 frame before the fitted t0) | |
| A (first overshoot) | 2.9-3.25 (%) | Step1 landing (t 214): 0.99; Step3 landing (t 99): 9.44 |
| worst error | 0.002-0.022 % (Step3 first event 0.07) | |
| rms | 0.001-0.05 % | |
So the whole film shares one spring: k 2.0, 2 Hz. Only amplitude and timing differ. The first stretch (dip and rise) is NOT a clean spring: fitting from the dip gives worst 1-3 % (small events 0.3-0.5) and a nonsense 0.7 Hz, k 3.6-4.6 - it is an eased squash and recovery (hand keys) with the spring added after. I did not fit that part; fit rows marked `m` in the tsv (from dip) show how poor it is; rows `p` (from peak) are the real ones.

Normal event (Step1 t 0-68): flat 100 until frame 3; falls to 77.98 at frame 12 (22 % squash, 9 frames, smooth, slow into the dip); rises through 100 at ~25 and peaks 102.8 at 27 (15 frames after the dip); then the spring: 98.3 (33), 101.0 (39), 99.4 (45), 100.4 (51), settles in ~1.8 s.
| event | squash start | dip frame (min) | peak frame | note |
|---|---|---|---|---|
| intro Step1/2/3 | 3 / 5 / 8 | 12 / 15 / 18 | 27 / 30 / 33 | wave left to right, 2-3 frames (0.1 s) apart |
| Step3 landing | 96 | 99 (77.8) | 106 (109.4) | triangle lands at 97; hardest hit, A 9.4 |
| Step1 landing | 211 | 214 (95.7) | 222 (101.0) | triangle lands at 213; soft, 4 % squash |
| bump 2 Step1/2/3 | 359 / 361 / 364 | 368 / 370 / 373 | 382 / 384 / 387 | triangle already home |
| bump 3 Step1/2/3 | 730 / 732 / 734 | 739 / 741 / 744 | 753 / 755 / 758 | |
Step2 gets no landing: the hops go over it.

## 4. Story in beats (frame = seconds x 24)
| frames | s | what |
|---|---|---|
| 0-68 | 0-2.8 | steps wave (3 events above), 22 % squash each. Triangle at rest, wiggling. First blink 23-40 (closes in 5 frames, opens with a 48.5 overshoot, settles). |
| 47-67 | 2.0-2.8 | triangle crouches: down 31 px, tilts -8 deg, shadow 100 -> 176 % |
| 67-82 | 2.8-3.4 | leaps right: apex (443,105). Eyes shut 67-71 (blink on launch), roll to -54 deg. Shadow gone (0) from 82 until 310 |
| 97 | 4.04 | lands on Step3 (865,587), rotated 120 deg (a third turn = same triangle), Step3 hit; sits at y 548 by 117 (the squash lets him settle 39 px higher) |
| 117-153 | 4.9-6.4 | hold 1.5 s; blink at 127 |
| 153-173 | 6.4-7.2 | crouch (down 42 px, rot 115 -> 97) |
| 173-193-213 | 7.2-8.9 | long leap left over Step2: apex (499,121) at 193, lands Step1 (372,353) at 213; he turns -360 deg across the two hops. Eyes closed 170-207 (37 frames, the whole flight) |
| 213-258 | 8.9-10.8 | sits on Step1 (light landing), settles 4 px at 258, eyes look up and squint (29.6 tall) 258-285 |
| 285-295-310-325 | 11.9-13.5 | crouch (+39 px), blink 295-299, leap left to home (apex 227,87 at 310), lands y 632 (24 px below rest) with shadow 125 %; rest at 345 (14.4 s) |
| 357-406 | 14.9-16.9 | steps wave again, triangle at home |
| 398-448 | 16.6-18.7 | he glances left: eyes roll +23 deg and slide 22 px, body leans 8 px left at 405, back at 448 |
| 448-801 | 18.7-33.4 | 14.7 s stillness (wiggle, a blink every 4-5 s, steps wave at 727-777) |
| 801-851 | 33.4-35.5 | glance again, then hold to 960 and loop |
Eyes act while the body tumbles: EyeNull rotation counter-spins (-99.5 at the Step3 landing, +260.5 at Step1) so triangle rot + eye rot stays +15.7 deg (upright) at every landing. Shadow acts in the crouch (grows 176 %) and landing (125 %), is absent in the air and on the steps.

## 5. Hand-set easing (out x1,y1 / in x2,y2), distinct sets
| set | where | reading |
|---|---|---|
| (0.33,0 / 0.67,1) | start of crouch, hold-to-move | smooth ease-in-out |
| (0.33,0 / 0,0.72-0.84) | crouch to launch | slow start, arrives at full speed (launch) |
| (1,0.14-0.62 / 0.67,1) | launch to apex | long slow-out |
| (0.1,0 / 0,1) | apex to landing | accelerates then stops dead (hard landing) |
| (0.17,0.17 / 0.83,0.83), (0.17,0.17 / 0.3,0.3) | holds, settles | near linear |
| (0.7,0 / 0.3,1) and (0.7,0.7 / 0.3,0.3) | glance in / out, eye rolls | strong ease / linear |
| blink: (0.17,0 / 0.83,1), (0.7,0 / 0.83,1), (0.33,0 / 0.3,1), (0.17,0 / 0.3,1) | eye paths | open 46.2 tall -> closed 6.9 tall x 31 wide in 5 frames -> reopen to 48.5 -> 46.2 |
Baked step keys all carry the default (0.17,0.17 / 0.83,0.83) and have no meaning.

## 6. Bytes
| item | bytes |
|---|---|
| source JSON | 145,405 |
| `app/res/raw/steps.bin` (bake_steps.py) | 80,872 raw (12,008 non-zero), about 6,488 deflated (zlib -9). The APK zip stores it deflated, so the cost to the APK is about 6.5 KB (Laurie's CLAUDE.md note: about 8.5 KB with code) |
| where the raw bytes go | 2 eyes x 24 path channels x 960 frames = 46,080 and 7 shapes x 5 placement channels x 960 = 33,600: nearly all of it is one zero byte per frame per channel |
| "few keys plus spring numbers" estimate | about 0.9 KB raw: hand keys 216 (eye roll 17x4, eye move 18x6, wiggle 31x4, tri move 25x6, tri rot 17x4, shadow 6x4, blinks 51x3) = 770 B; steps 11 events x 8 B + k,w = 90 B; 7 easing sets = 28 B; geometry/colours about 80 B |
| difference | about 6.5 KB deflated -> about 0.9 KB (7x), minus extra Java for a bezier evaluator, spring and blink states (guess 1-1.5 KB). Net saving about 4-5 KB. Not tested. |
Honest limits: the dip/rise before the spring is eased by hand keys I could not recover exactly (only timing and values); the estimate assumes the wiggle stays as 31 baked keys (AE's wiggle is not reproducible from its parameters).


########## FILE: ./ttgi-private/Kids_Masthead-study.md (2026-12-21)

# Kids_Masthead_v4 film study (PRIVATE TTGI pitch artwork; stick-only, amendment 45)
Measured on the Mac from the JSON (evaluator = bake_steps.py's, parent chain followed, positions = shape centres in comp space). Frames at 24 fps, s = frame/24. Nothing was watched by eye. Fits: `Kids_Masthead-fits.tsv`.

## 1. Comp, layers, colours
- 1355 x 1352, 24 fps, in 1 / out 1320 (55.0 s). File 178,385 bytes, 987 keys. Layers claim out 1440 (Circle-EyeNull 1698); keys run to 1384; both ignored. Marker at 927, no name.
- 27 layers, all shape layers except 5 nulls (EyeNull 1, QC-EyeNull 6, Circle-EyeNull-Rotate 11, Circle-EyeNull 12, Square-EyeNull 19). Parents: eyes under their null; Circle-EyeNull under Circle-EyeNull-Rotate under Circle. Mattes: Circle-Matte-1/-2 (td, copies of the disc) clip Circle-L/R-Eye (tt=1, alpha).
- Per character: body, eye null, 2 eyes, shadow (ellipse 111 x 16), slot (10.7 px stroke, no fill). Pivots sit low: Square (0,126.7) = base centre; Circle (0,80); QC (-70,74); Triangle (-4.6,-57) = near its centroid, so p is not the base.
- Colours: Triangle #ffc700 (194 x 220, 3 pts, scale 132.9 %), QC #5d96ff (256 x 254, 5 pts, group scale -100 = mirrored), Circle #f27332 (270, 8 pts), Square #a8ed62 (253 rect), eyes #1e1e4e, shadows and slots #eeeeee. Slot tints #dcf8c0 / #bed5ff / #ffe999 / #fac7ad. Slots: Square (547,517) QC (835,517) Triangle (547,803) Circle (835,812).
- SVG `_frame1.svg`: 22 paths, 8 navy fills, 4 pale shadows, 4 strokes, 3 orange fills, 2 masks, 1 clip; shadow positions and scales equal v4 evaluated at **frame 0** (0.344, 0.77, 0.019, 0.099), not rest. It is the first drawn frame, bodies mid-air.

## 2. Effects (the "Elastic" question)
No effect named Elastic. 13 effects on 8 layers; Lottie does not run them, only baked keys survive.
| Effect | On | Values |
|---|---|---|
| Excite - Scale (pseudo BNCA2506f0b33) | 4 bodies | Overshoot 20, Bounce 40, Friction 40 |
| Excite - Scale | 4 slots | Overshoot 30, Bounce 40, Friction 30 |
| Jump - Position | Circle | Stretch 60, Gravity 8, Max Jumps 8 |
| Rotation Wiggle (DUIK 1dWiggle) | 4 bodies | Amp 6 (Triangle), 15 others; Freq 0.5; Triangle freq keys 0 to 0 (324-339); QC amp 15 to 0 (369-384); Circle freq 0.5 to 0 (274-289); Square amp 15 to 0 (415-430); octaves 1, mult 0.5 |
Wiggle's in-flight output is NOT in the keys (QC rotation is 2 keys over its whole flight). Only the idle drift looks baked.

## 3. How much is spring, how much hand easing (987 keys)
| Channel | Keys | What it is |
|---|---|---|
| Eye shapes | 360 (36 %) | hand-set blink template, 6 handle sets, 4 poses |
| Body position | 186 (19 %) | 92 hand keys on 3 bodies; Circle 94 = baked Jump output, 41 one-frame gaps; NOT parabolic (worst 35-165 px off) |
| Body rotation | 102 (10 %) | irregular drift (88 distinct handle sets in 98 spans = key-reduced noise; extremes every ~30 frames, 0.4 Hz, 0-10 deg) plus hand spins |
| Slot pops | 80 (8 %) | copy of one baked Excite curve (8 slots x same numbers), not a clean spring |
| Eye nulls, shadows, opacity, colour, QC path, effect | 359 | hand |
| Body scale | 56 | 27 are spring tails; 29 hand (stretch 3 keys per jump) |
Result: **every position move is hand easing** (bezier) or Circle's baked hops; **no position spring anywhere**. The only clean spring is the landing scale wobble: 27 keys = 2.7 % of keys, about 100 of 1320 frames, +-5 % size. Slot pops are 8 % of keys and spring-like but fit badly.

## 4. Spring numbers (tsv, fit on the key samples; 9 samples, 5 free parameters, so read with the repeats)
| Where | Fit | Worst err |
|---|---|---|
| Square s 430-457, QC s 384-411, Triangle s 339-366 | y = B + A e^(-kt) cos(wt + pi/2), **k 2.00 /s, w 12.566 rad/s (exactly 4 pi = 2.00 Hz), phase pi/2, A 5.52 points (B 100 / 132.9)** | 0.001 points |
| Circle s 289-304 | same k, w, phase held fixed, A 1.83 (0.33 x) | 0.0002 (4 samples only; free fit gives nonsense) |
| 8 slot pops (7-36 etc.) | free fit k 1.15-1.65, w 7.3-8.1: poor | 1.2-1.7 points on +-5 |
| Circle y 12-32 and 1332-1352 | free fit k 4.5, A 59 for a 21 px hop: not a spring | 4.8 and 7.4 px |
Play error: between sparse keys the bezier is up to 0.5 points off the true spring. Extremes land every 6 frames (period 12 f = 0.5 s); decay ratio per half period 0.60-0.625. One set for the whole film: the body wobble is identical in absolute points (not proportional to 133 %), shifted in time. Friction 40 gives k 2.0; slot friction 30 fits k about 1.5 (guess, 2 data points). Exceptions: Circle (0.33 x), slots.

## 5. The jump, per character (second phase, who leaves the column; positions in comp px)
| | Circle | Triangle | QC | Square |
|---|---|---|---|---|
| Dip (position only, no squash) | 249-259, 24 px down | 299-309, 24 | 344-354, 24 | 390-400, 24 |
| Dip ease | out (0.17,0) / in (0.67,1), slow into the bottom, then punch | same | same | same |
| Launch | 262, peak 58 px/frame | 311, 123 | 356, 184 | 402, 263 |
| Apex (frame, centre) | 274 (482,238) | 323 (415,236) | 369 (469,222) | 415 (321,252) |
| Rise from rest / net landing | 190 / 382 below | 507 / 61 below | 635 / 340 above | 890 / 621 above |
| Flight (launch to rest) | 26 f | 26 f | 29 f | 29 f |
| Arc | 262-288, 12 up, 14 down | 15 up, 15 down, key at 324 | 15 / 15, key 369 | 15 / 15, key 415 |
| Stretch before landing | 100 to 115 at 273, 102.9 at 287 | 132.9 to 145.4 at 333 (+12.5), 132.9 at 339 | 100 to 115 at 372, 110.8 at 381 | 100 to 115 at 418, 110.8 at 427 |
| Landing wobble | 289, A 1.8 | 339, A 5.5 | 384, A 5.5 | 430, A 5.5 |
| Spin | none | 64.9 to 367.6 (+303): whip +23, +26, +18 per frame at 313-315, 8.8/frame mid, 20/frame at 333-336 | -8.3 to 0 | 2.6, 6, 4.2, 0 |
| Eyes shut / open | 264-284 / 289 (49 tall) | 317-331 / 336 | 356-367 / 371 | 402-420 / 425 |
Shared: dip 24 px / 10 f; the arc is a three-key spatial bezier (start, apex, landing) with launch o (0.48,0), apex in-handle (0,0.43-0.68) out (1,0.56-0.81), landing in (0.63,1). The leap is a fast punch-off, slow top, 8-frame ease-out landing, not gravity (best parabola misses 32-168 px). All reach the same ceiling (centre y 222-252), so height varies by start. Position never bounces on landing; only scale does. QC's path morphs at 363-374 (corner flips left), back at 1299-1310.
Stack phase (first): QC 58-68 dip 18.6 px, 68-78 up 406 px in 10 f, 78-88 down to the Square (113 px lower), no scale keys; Square slides 548 to 190 in 67-87 then dips 10.7 px at 94 (a press, 6 f after QC lands); Triangle sinks 74 px in 20 f (88-108), arcs to apex f124 (515,227), lands 138 with rotation overshoot 72.8 then 64.5 by 156, no scale change; Circle rises 24 px (123-126), slams down 78 px (to 54 below rest by 136), arc to apex f151 (975,936), bounce 166, arc to apex f181 (364,207), lands 196. Circle never squashes.

## 6. Story (frames / seconds)
| Frames | s | Beat |
|---|---|---|
| 0-12 | 0-0.5 | fall to floor row: QC 3, Square 6, Triangle 9, Circle 12; slot pops 7-42 (stagger 2 f) |
| 58-100 | 2.4-4.2 | QC leaps onto sliding Square (lands 88) |
| 88-138 | 3.7-5.8 | Triangle sinks 20 f, leaps, lands on QC 138 |
| 116-196 | 4.8-8.2 | Circle anticipates, slam 136, two arcs, lands 196; eyes shut 133-191 |
| 189-237 | 7.9-9.9 | slot pops + tint (197-213 in, fade 207-301, ease 0.75/0.67) |
| 246-390 | 10.3-16.3 | stack bumps (dip 24 down, up 26 above) at 246, 293, 341, 390 (47-49 apart) |
| 249-288 | 10.4-12.0 | Circle jump to bottom-right slot; 299-339 Triangle; 344-384 QC; 390-430 Square (dips 45-50 apart) |
| 432-1286 | 18.0-53.6 | hold 35.6 s: eyes only |
| 1283-1320 | 53.5-55.0 | outro, stagger QC 1283, Square 1286, Triangle 1289, Circle 1292: dip only 10 px / 10 f, up to 1308-1311, fall to the opening pose, still mid-fall at 1320 |

## 7. Eyes, shadows, hold
- Blink: 46 to 7 high (also widens 18 to 31) in 5 f, shut about 3, open to 48-49 over 7 f, settle 46 by +17 f; height under 35 for 6 f (0.25 s).
- Shared by all four: 467, 580, 648 (three, not one). Open 46, squint 30 (18 x 30), shut 7.
- Triangle and Circle squint (30 tall, about 65 % open) 586-643, 733-789, 1159-1215 (Circle 529-575, 733-797, 1159-1223), with a blink at each end.
- Look keys: Triangle null shakes 575-611 (+-8 px), up to (2,-61) at 654; QC slides (44,64) to (-36,77) 363-374; Square (0,74) to (44,74) at 5, drops 12 px at 400, back to (0,74) 418-426; Circle only by rotating its two nulls.
- Circle's face: eye opacity hard-cuts 0/100 in 1 frame at 7-8, 148-149, 155-156, 174-175, 183-184, 273-274, 280-281, and the Rotate null cuts 125-153 deg in 1 frame at 2, 151, 175, 274, 1322. Eyes are hidden 7 f across each apex while the face wraps round (my reading; no frame viewed).
- Shadows: scale 100 on floor, 108-148 % in the dip, 0 once airborne and stay 0 until 1314+; Circle's follows its bounces (145, 65, 145, 0). Position fixed on the floor; only scale carries height.

## 8. Handles
287 distinct first-dimension sets over 936 spans; 4 carry 52 %: eye (0.7,0,0.3,1) 241; (0.17,0,0.83,1) 80; (0.7,0,0.83,1) 74; linear 34. Positions reuse (0.17,0,0.67,1), (0.33,0,0.67,1), (0.1,0,0,1) for the floor drop. Slot colour (0.75,0,0.67,1).

## 9. Earlier note (`Kids_Masthead_v4-measured.md`): wrong or loose
1. Slot tint "held to 301-307": no hold; fade 207-301 on one ease.
2. "Small hop at 94" (Square): a 10.7 px dip (press), 6 f after QC lands. Circle "small hop 123-137": a 24 px rise then a 78 px slam.
3. Apexes for QC "(562,233) at 372" and Square "(436,300) at 420": not apexes; true apex f369 (469,222) and f415 (321,252). Triangle first leap "(586,240) at 120": centre apex is f124 (515,227); 586 looks like pivot x.
4. Jumps "36-46 frames apart, 26-42 long": dips are 45-50 apart, each dip + leap 40 f (flight 26-29).
5. Triangle "lands at 145 %": peak 145.4 at 333, back to 132.9 at landing.
6. "Long closes 73-81 f": squints, 30 tall, not shut.
7. "Shared blink 465-470" is one of three (580, 648 too). Circle null "only rotates 519-535": that is the other null (p and r).
8. Loop seam "1 px, 3 deg": QC 0.2 px, Triangle 1.7 px, but Square 7.5 px / 3.4 deg and Circle 7.8 px / 5.4 deg.
9. "Lower three squat 24 down 26 up on a 46 beat": right amounts, beat 47-49. Also: QC path morph and mirrored QC were not noted.
10. Right: comp, 987 keys, layers, colours, slot positions, seconds arithmetic, rest poses, QC leap 406 px, Square slide 358, Triangle +303, Circle apex (482,238) f274, eyes closed for flights.

## 10. Bytes
- File 178,385. Keys as plain records (2 B time, 2 B per value, 1 B ease), all 987: about 5.9 KB.
- Few keys plus numbers: p 854 B (Circle thinned to ~30 keys; +450 B if the 94 baked keys stay), r 510, s 165 (4 springs at 2+2+4 x 2 = 12 B = 48 B, 20 B with shared k, w), slot pops 59, blinks as 45 events 180, nulls 612, circle opacity 42, shadows 269, QC morph 24: **about 2.7 KB** (3.2 KB with Circle baked).

## 11. Not determined
Whether Circle's face wrap is a roll (not viewed); exact Excite formula (k = friction / 20 fits 40, not proven); slot-pop model; whether Wiggle was baked into the idle drift; eye layer placement units beyond the static positions (27/73 %).


########## FILE: ./ttgi-private/Kids_Masthead_v4-measured.md (2026-12-21)

# Kids_Masthead_v4, measured (PRIVATE, TTGI pitch artwork; stick-only, amendment 45)

Measured on the Mac with the evaluator from `tools/bake_steps.py` (parent chain followed, positions in composition space, 1355 x 1352). 24 fps. Comp is 1,320 frames (55.0 s), `ip 1`, `op 1320`; layers claim 1440 and some keys run to 1384, both past the end and ignored. Seconds = frame / 24. One marker at 927 with no name. No background layer. Unverified by eye: nothing here was watched, only computed.

## 1. Layers

Each character has a body, an eye null (parented to the body, counter-rotates so the eyes stay upright), two eyes, a ground shadow and a Slot outline.

| Layer | Parent | In-out | Shape | Colour |
|---|---|---|---|---|
| Triangle | none | 0-1440 | 3 points, 194 x 220, drawn at 133% (about 258 x 293) | #ffc700 |
| QC (quarter-circle) | none | 0-1440 | 5 points, 256 x 254, path animated | #5d96ff |
| Circle | none | 0-1440 | 8 points, 270 across | #f27332 |
| Square | none | 0-1440 | rectangle 253 x 253 | #a8ed62 |
| Eyes (8 layers) | their eye null | 0-1440 | 4-point path 18 x 46 open, 31 x 7 shut; animated | #1e1e4e |
| Shadows (4) | none | 0-1440 | ellipse 111 x 16, scaled 0 to 148% with height | #eeeeee |
| Slots (4) | none | 0-1440 | 10.7 px outline of each body's own shape, about 253 across | #eeeeee, tints below |

Mattes: Circle-Matte-1 and -2 (`td`, copies of the circle body) clip Circle-L-Eye and Circle-R-Eye (`tt` alpha), so the circle's eyes only show inside the disc. No other mattes. EyeNull layers 1, 6, 11, 12, 19 are nulls (Circle has two: Rotate under Circle, then EyeNull under that).

Slot positions: Square top-left (547,517), QC top-right (835,517), Triangle bottom-left (547,803), Circle bottom-right (835,812). Slot tint (frames 197-213, held to 301-307, then back to #eeeeee): Square #dcf8c0, QC #bed5ff, Triangle #ffe999, Circle #fac7ad, staggered 2 frames.

## 2. The story, beat by beat

Rest poses: floor row (Square 530,1145; QC 175,1126; Triangle 894,1123; Circle 1189,1133). Left column (x about 190-200): Square y 1142, QC 868, Triangle 743, Circle 430. Grid = the four slots above.

| Frames | Seconds | What happens |
|---|---|---|
| 0-12 | 0-0.5 | All four fall from mid-air to the floor row, landing QC 3, Square 6, Triangle 9, Circle 12. Slots pop (scale 95-105%) 0-42. |
| 13-58 | 0.5-2.4 | Floor-row wait. Idle drift of 5-13 degrees, blinks. |
| 58-100 | 2.4-4.2 | QC squats (58-68), leaps straight up about 400 px (apex about 78), Square slides left 358 px under it (67-87, 0.8 s) with a small hop at 94, QC lands on Square at 88. |
| 88-138 | 3.7-5.75 | Triangle squats 20 frames (88-108), leaps 108-123 to apex (586,240) at about 120, lands on QC at 138, resting at 64.5 degrees, scale 133%. |
| 116-196 | 4.8-8.2 | Circle: small hop 123-137, bounce off the floor at 166 (767,1267), then a high arc (apex 181, (351,289)) landing on top of the stack at 196, (172,430). Eyes shut the whole way, 133-191. |
| 196-255 | 8.2-10.6 | Stack waits. Slots pulse and tint 189-213. Lower three do squat-and-hop (24 down, 26 up) on a 46-frame beat, in time with whoever leaves above them. |
| 255-290 | 10.6-12.1 | Circle leaves first: dip 249-259, jump 262-288, apex (452,240) at 272, scale up to 115%, lands bottom-right slot at 288. |
| 299-340 | 12.5-14.2 | Triangle: dip 299-309, jump 309-339, apex (448,239) at 324, spins 64 to 368 degrees (+303), lands bottom-left at 339 at 145% scale, settles by 348. |
| 344-386 | 14.3-16.1 | QC: dip 344-354, jump to apex (562,233) at 372, lands top-right at 384 (scale 115 then 100, rotation 0). |
| 390-432 | 16.3-18.0 | Square: dip 390-400, jump 400-430, apex about (436,300) at 420, lands top-left at 430 (scale 115 then 96, settled 457). |
| 432-1286 | 18.0-53.6 | HOLD, 35.6 s: four in the grid, only eyes act (see 3). |
| 1286-1320 | 53.6-55.0 | All four launch together from the grid (spread of 6 frames: QC 1283, Square 1286, Triangle 1289, Circle 1292), mid-air at the end. |

Where "jump on top of each other" happens: 58-196 (2.4-8.2 s), a 5.75 s build. "Jump into a square in the middle": 255-432 (10.6-18.0 s), four jumps 36-46 frames apart, each about 26-42 frames long, order Circle, Triangle, QC, Square (top of the stack down). The "square" is the 2 x 2 slot grid, not one box.

Loop seam: frame 1320 matches frame 0 within about 1 px and 3 degrees (Triangle 757,660 against 756,660), so the film loops cleanly. The outro peak is at the seam and frames 0-12 are the fall.

Rules visible in the motion (these inform; do not copy numbers blindly): rotation and scale only, never non-uniform squash (x and y scale always equal; stretch is uniform 105-115% in flight); anticipation dip of 10-20 frames before every leap; a damped 2-3 bounce on landing (scale 115, 96, 101, 99); shadow shrinks to 0 while airborne.

## 3. Eyes

Open height 46, shut 7 (a slit). Blink = shut in 4 frames (45 to 8 high), hold 1-2, open in 6, total about 16 frames; the closed span under 35 high is 6 frames (0.25 s), so about the project's 208 ms blink.

- Eyes shut for every leap and open on landing: Triangle 97-114 and 306-333, QC 354-369, Square 400-422, Circle 133-191 and 262-286. Circle also starts shut in mid-air, opening 14-18.
- Eyes counter-rotate (null) to stay upright while the body spins, for example Triangle null -9 to -394 degrees through its jumps.
- Shared blink: all four at 465-470. Others scattered: Triangle 26, 230, 1016; QC 44, 67, 227, 578, 646, 957, 1275; Square 70, 224, 578, 646, 873, 1312; Circle 233, 644, 1079.
- Long closes in the hold (asleep or content): Triangle 578-651, 725-797, 1151-1223; Circle 521-583, 725-805, 1151-1231 (73-81 frames, about 3 s each).
- Looks: Triangle's eyes shake about 7 px at 575-611 then settle up (2.3,-60.9) at 654; QC's eyes slide at 363-374 to look across; Square's eyes drop 12 px at 400 and swing left 418-426. Only Triangle, QC and Square have look keys; Circle's null only rotates (5 to 18 degrees at 176-196, 519-535, 909-929). Eyes do not lead a body move; they close just before it.

## 4. Recommended stretches

- **The family leaps into the sky (2.5 s): frames 1284-1320, continuing 0-24** (the wrap). All four launch together from the grid, peak at the seam, fall to the floor. Closest thing to a shared leap in the file. For the lone-character grammar, a single jump is 299-340 (1.7 s).
- **Four following each other (7.5 s): frames 255-432.** Circle, Triangle, QC, Square leave in a chain 45 frames apart, each with dip, leap, landing wobble, eyes shut in flight. As a loop it does not close (starts in a column, ends in a grid); the closed loop is 0-432 plus 1286-1320 (18.4 s), or retime 255-432 per character as the layers are independent.

## 5. Data size

Keys are sparse: 987 keyframes in the whole file (a body position has 5-94 keys), not every frame. Only the eye paths are dense in the blink stretches. Baked the way `bake_steps.py` does (every frame, delta zigzag), my scratch run on 18 filled shapes (4 bodies, 8 eyes, 4 shadows, 2 circle mattes) gave about 416 KB raw and about 22 KB zipped for all 1,320 frames, with slots (strokes) left out. The 35 s hold is mostly zero bytes; trimming to 0-440 plus 1284-1320 should land near 7-9 KB zipped (an estimate, not run).

## Not determined
- Eye placement units (eye layers sit at 27/73 percent across, 50 mid-height in null space; I did not check scale, so I would place them by eye).
- Whether the shadow offset follows height or only scale (positions are static, scale and x move).
- Slots: stroke only, no fill; the baker needs a stroke path added (it handles `sh` and `rc`, not `el` or `st`).


########## FILE: ./ttgi-private/Logo_Horizontal-study.md (2026-12-21)

# Logo_Horizontal (Logo_Horizontal_v3.json): study
Private pitch artwork, read-only source. Confidence: high for all numbers read from the file; medium for the "story" wording.

## Verdict on Elastic
- No Elastic anywhere. No layer has an effect (`ef` empty on all 9 layers). No 1-frame key runs (longest key gap is 1 frame only inside blinks, never 6 in a row).
- All 166 keys are hand-set with bezier easing. **Zero spring fits** (fits.tsv has the header only). A spring needs 4 parameters and an extremum-to-rest decay; the nearest candidates have 3 points, so a fit would be invented, not measured.
- Hand-made "overshoot" does exist (see Eye blink): 5 % past open, back to rest in 5 frames. Model it as 3 keys with an ease, not a spring.

## Comp
1411 x 275 px, 24 fps, in 0, out 1080 (45.0 s), a long idle loop. File 87,255 bytes, 166 animated keys over 5 channels. Layer out-points run past 1080 (1217/1225/1290), harmless.

## Layers (top to bottom)
| # | name | type | parent | matte |
|---|---|---|---|---|
| 1 | NULL | null | none | - |
| 2 | CircleEyesuNull | null (scale 115.9 %) | 8 Circle | - |
| 3 | EyesNullMain | null | 2 | - |
| 4 | Circle-Matte-02 | shape (alpha matte source, orange) | 8 | td |
| 5 | Circle-L-Eye | shape | 3 | matte (tt 1, alpha) |
| 6 | Circle-Matte-01 | shape (matte source) | 8 | td |
| 7 | Circle-R-Eye | shape | 3 | matte (tt 1, alpha) |
| 8 | Circle | shape, static | 1 | - |
| 9 | Text | shape, one group of glyph paths, static | 1 | - |

Eyes are clipped to the orange circle by mattes, so they can slide partly out of it.

## Colours
Orange rgb(242,115,50) = #F27332 (circle, mattes). Navy rgb(30,30,78) = #1E1E4E (eyes and all lettering). No other colours. Frame-1 SVG (31,256 B): 32 paths, 80 g, 2 masks, 1 clipPath, 1 rect; only those two colours. It matches the JSON at rest.

## Rest layout
Circle (head, orange) left of the lettering (navy text), logo centred at (705,138). Eyes at rest: two navy ovals 18.4 x 46.2 px (centres (24.2,51.6) and (75.8,48.4) in a 100 px head space, 94.6 % scale). R eye is the L eye within 0.8 px, a few vertices only, so one shape set serves both.

## The only things that move
1. **Eye shape** (both eyes, 62 keys each, identical timing). Four poses of one 4-vertex ellipse: open 18.4 x 46.2; closed slit 30.9 x 7 (centred); "lowered" 17.3 wide, y -5.7 to 20 (half-lidded, sits 7 px low); open-overshoot 17.3 x 48.6.
2. **Eye-group rotation** (CircleEyesuNull.r, 15 keys; EyesNullMain.r, 15 keys): the eyes look around.
3. **Eye-group position** (CircleEyesuNull.p, 12 keys): the eyes drop and drift in the head.
No body, no text, no shadow moves. Shapes never squash; eyes act (matches the brand rule).

## Blink (13 of them, identical recipe, 21 frames = 0.875 s)
| frames | seconds | what | easing (out-handle / in-handle) |
|---|---|---|---|
| 0 to 5 | 0.21 | open to slit | (0.70,0) (0.30,1) |
| 5 to 9 | 0.17 | held shut | same, equal values |
| 9 to 16 | 0.29 | reopen to overshoot (open is 5.2 % taller, 6 % narrower) | (0.70,0) (0.30,1) |
| 16 to 21 | 0.21 | settle to rest | (0.70,0) (0.83,1) |
Reopen target varies: open pose or lowered pose (see below). The settle after the lowered pose has no overshoot (it just reaches y -5.7..20).
Blink start frames (closed key): 18, 130, 184, 233, 255, 306, 418, 493, 552, 619, 704, 794, 934 (0.75, 5.4, 7.7, 9.7, 10.6, 12.8, 17.4, 20.6, 23.0, 25.8, 29.3, 33.1, 38.9 s). Gaps 3 to 6 s except a quick double at 233/255.

## Story in beats (frames, seconds)
| frames | s | beat |
|---|---|---|
| 0 to 13 | 0 to 0.5 | hold, eyes open |
| 13 to 34 | 0.5 to 1.4 | blink 1 |
| 34 to 125 | 1.4 to 5.2 | long still look |
| 179 to 195 | 7.5 to 8.1 | blink then eyes settle **lowered** (sleepy/half-lid) and stay so to 306 (12.8 s), with two extra blinks |
| 216 to 246 | 9.0 to 10.3 | eye group rotates -18.8 to -0.8 deg (19 deg, 30 f, after 1 deg anticipation to -19.8 at 226), holds to 296 |
| 296 to 326 | 12.3 to 13.6 | rotates back to -18.8 |
| 416 to 432 | 17.3 to 18.0 | eyes lift 6 px (anticipation, 5 f), then **drop** 85 px (-230.5 to -145.5, 11 f, eased); EyesNullMain rotates 12.2 to 29 at same time |
| 432 to 509 | 18.0 to 21.2 | held low; at 488 to 509 (0.9 s) the eye group swings -18.8 to +18.2 (37 deg) while EyesNullMain swings 29 to -9; eyes lowered pose 504 to 547 |
| 509 to 621 | 21.2 to 25.9 | long hold, blink at 552, 619 |
| 621 to 641 | 25.9 to 26.7 | up-return: eye rot nudges +1.9 deg then to -18.8; pos back to -224.5; EyesNullMain to 12.2 |
| 792 to 802 | 33.0 to 33.4 | quick drift +20 px x, +40 px y (10 f), holds to 932 (5.4 s) |
| 932 to 942 | 38.8 to 39.3 | drift back; hold to 1080 (45 s loop point) |

## Easing handle sets (segment k to k+1 uses key k's out and in)
| set | out (x,y) | in (x,y) | used for |
|---|---|---|---|
| A | (0.70, 0.00) | (0.30, 1.00) | every moving segment: blinks, rotations, drops. Equals cubic-bezier(0.7,0,0.3,1), a strong symmetric ease-in-out |
| B | (0.70, 0.00) | (0.83, 1.00) | last half of the blink (settle), asymmetric: slow start, very soft landing |
| C | (0.17, 0.00) | (0.83, 1.00) | the key after the settle (a rest, equal values) |
| D | (0.70,0.70) | (0.30,0.30) | linear: only on holds (equal values), so it never shows |
| E | (0.17,0.17) | (0.83,0.83) | linear, hold only (pos 802 to 932) |
So the whole motion is ONE curve, A, plus B for blink settle. Nothing is linear in motion.

## Hand-made overshoot (not a spring)
Eye reopen overshoots open by +2.2 px half-height (5.2 %) one key (7 f) after the slit, then settles in 5 frames: 3 keys. Rotation anticipation: -18.8 to -19.8 (1 deg) at 216 to 226 and a 1.9 deg nudge at 621; position anticipation 6 px up before the 85 px drop.

## Bytes
- File 87,255 B (mostly bezier vertices stored per key plus lettering).
- Keys 166. Of those only 21 are real movement segments (6 + 5 + 5 + the blink table); the rest are holds that repeat a value.
- Estimate for "few keys plus numbers" (computed by hand): rotation 6 moves x (2 B time + 2 B value) = 24; position 5 x (2 + 2 x 2) = 30; eyes-main rotation 5 x 4 = 20; blink table 13 events x 3 B (start frame + reopen state) = 39; 4 eye poses x 3 numbers x 2 B = 24; curves A and B 4 B. Total **about 140 to 150 B**. One shared blink recipe plus one curve is the whole film.

## Not determined
- No spring, so nothing to fit (no decay, frequency or phase exists).
- Exact circle radius and text glyph count (not read; shape path is static, can take from SVG).
- Whether the 1.9 deg nudge at 621 is meant as overshoot or a slip.


########## FILE: ./ttgi-private/Parents_Masthead-study.md (2026-12-21)

# Parents_Masthead (v5 json, v4 frame-1 svg), measured (PRIVATE, TTGI pitch artwork; stick-only)

Computed on the Mac (evaluator copied from `tools/bake_steps.py`, parents followed, comp space). Nothing was watched by eye. Lib name `parents`. Seconds = frame / 24.

## 0. Headline
- **There is no spring in this film.** All 389 one-frame-gap keys are the output of a chain of plain cubic-bezier eases (lottie `o`/`i` handles). Every one of 25 Circle segments fits one bezier to 0.04 px or better; the spring model fits worst 0.8 to 8 px. The fits TSV is spring fits as asked; read the bezier table (section 4) as the truth.
- 0 expressions, no layer named Elastic. Effects: DUIK wiggles, a "Jump - Position" pseudo-effect (Circle), burst controls. See section 5.
- Not one set of numbers for the film: one hop template is reused (hops 1 to 3 identical to 0.00 px, hop 4 is cut short by the big jump).

## 1. File
Comp 1265 x 1038, 24 fps, `ip 0`, `op 1200` (50.0 s). 22 layers, no assets, no precomps. Layers claim out-points to 1947 and some keys run to 1946 and 1448; all past the end, ignored. The comp loops: grey shapes at 1200 equal frame 0 within 1 px (QC 1021,381 both; Square 194,342 against 194,339).
Bytes: json 214,930; 1,624 keys over 62 animated properties; 389 gaps of exactly one frame (336 in Circle position 0-336, 53 elsewhere in runs of 3 to 4 keys, all trim and path-null keys).

| Layer (ind) | Type | Parent | Notes |
|---|---|---|---|
| QC Path / TrianglePath / CirclePath / SquarePathNull (1,3,5,7) | null | none | travel the rectangle (x 190-1022, y 175-558); effects `progress` slider, `trace_invert` checkbox (static) |
| QuarterCircle_Grey, Triangle_Grey, Circle_Grey, Square_Grey (9-12) | shape | the path null | all #eeeeee; Square_Grey also has a stroke |
| BurstPop (13) | shape | none | 11 round-capped strokes, #dcf8c0, width 10, at (604,558) |
| Square_Slot (14) | shape | none | outline 10 px #dcf8c0 (11 strokes in the svg are burst/slot) |
| Circle (19) / Circle-Shadow (20) | shape | none | #f27332 / #eeeeee; eye nulls 15, 16 |
| Circle-L-Eye, Circle-R-Eye (17,18) | shape | EyesNullMain 16, then 15, then Circle 19 | #1e1e4e, no matte (this film has no track mattes) |
| Square (25), Square-Shadow (26), SquareNULL (24), SquareEyesNull (21), eyes (22,23) | | Square under SquareNULL; eyes under 21 under 25 | #a8ed62 |
Colours: #f27332, #a8ed62, #eeeeee, #dcf8c0, #1e1e4e (the svg adds one white #ffffff rect, a background). Circle anchor is (0,47) so its "y" is the foot: 905.5 at rest.

Svg v4 frame 1 against json v5: 26 paths, 1 rect, 1 clip, 13 items at opacity 0 (burst and slot, hidden). Circle matches json frame 0 within 0.1 px (817.24, 858.5). Square does not: svg (1104.7, 817.8) against json (1106.8, 809.1), 8.7 px apart, so v5 moved the Square.

## 2. Story (frames; seconds)
| Frames | Seconds | What happens |
|---|---|---|
| 0-26 | 0-1.1 | Grey four sit at start: QC right edge, Triangle top, Circle_Grey bottom, Square left. Circle_Grey pops 100 to 131 % (f10) to 94 (f16) to 100 (f26); colour Circle hops with it (hop 1) |
| 26-33 | 1.1-1.4 | all four path nulls wind back slightly, then 33 they set off clockwise |
| 33-173 | 1.4-7.2 | each grey goes three quarters round the rectangle, pausing at corner stations (f73-84 and f121-135 are stops); arrive 173-174 as QC top (589,175), Triangle left (221,471), Circle right (1020,335), Square bottom (608,560) |
| 61, 112, 143-188 | 2.5, 4.7, 6.0-7.8 | each grey pops 131 % as it passes the bottom centre (QC 61, Triangle 112, Square 143, apex 176); the colour Circle hops on the same beat (starts 61, 112, 166) |
| 180-233 | 7.5-9.7 | BurstPop at (604,558): 11 strokes, slider 0 to 100 over 180-204, trims start 184, end 233; Circle big jump 183-196 (up 90 px) lands 208, small bounce 208-216 |
| 226-326 | 9.4-13.6 | drum roll: colour Square bounces on a 20-frame beat (y 56, 84, 36, 86, 38, 84, 36, 86, 38, back 56), rotation 360 to 364.3, 357.5, 366.8, 358.9; Circle sags to 921.5 (f246) then rises 873.5, 913.5, 863.5, rests 905.5 at 286; eyes squint (26 high) |
| 336-1132 | 14.0-47.2 | HOLD 33 s. Grey four sway on baked rotation keys (about every 16 frames); Circle and Square blink |
| 1132-1200 | 47.2-50.0 | grey four go clockwise back to start, Square_Grey wiggle returns at 1178 |

Hand-set pops: 4 keys each (t, t+10, t+16, t+26 = 100, 131, 94, 100; Square_Grey 143: 100, 131, 86, 93, hold to 1132, then 100 at 1172). Uniform scale only (x = y = z): no squash.
Eyes (path keys): open 46 tall by 18 wide, shut 7 by 31, over-open 49 by 17. Blink: 5 frames shut, hold 4, 7 open to 49, 5 settle to 46, about 21 frames, with 0.17 s fully shut. Circle blinks start 13, 74, 125, 179 (peak of each hop + 3), then 233, 255, 305, 375, 457, 585; squint 26 tall from 195 to 371. Square blinks 30, 99, 236, 274, 334, 384, 512, 655; squint 30 tall 243 to 327. Eye null: Circle's rotates 12.2 to 21.3 degrees in the drum roll (216-326); Square's null slides (-48,-60) to (-64,-73) to (-56,-48), 234-335, a look.
Shadows: Circle-Shadow scale per hop 100, 79 (apex +10), 155 (+17, landing), 100 (+30); Square-Shadow 100, 141, 77, 141, 77... (180-degree to the Square's y).

## 3. Spring fits (TSV `Parents_Masthead-fits.tsv`, 24 rows, spring model as asked)
Fitted from the evaluated curve per frame. Honest reading:
- Hop settle (923.5 to 905.5, frames 17-30, x3 identical): B 905.5, A 50.5, k 10.8 /s, w 6.1 rad/s (0.97 Hz), phase -1.21; worst 0.84 px, rms 0.47. Over-damped: it never crosses the rest line, so "frequency" is not a visible oscillation.
- Slides and rise/fall moves share k/w = 0.77 and phase -1.0 whatever their length: that is the signature of one ease curve stretched in time, not a spring. x 226-246 gives k 2.78, w 3.6; x 216-226 gives k 5.5, w 7.0 (exactly half the time, double the rates).
- Poor fits (worst): hop whole 8.1 px, big-jump fall 4.5, rise 246-256 4.5, drum-roll y 5.8, drum-roll shadow 7.1, pops 3.4-3.7 percent.
- Drum roll: undamped (k about 0), w 7.5 rad/s (1.2 Hz, period 0.83 s), A 27 px about 60.6 for Square y, A 4.1 degrees for rotation, A 36 percent for shadow. Shape between keys is eased, not a sine, hence the misfit.

## 4. What it actually is: bezier chain (worst abs err in px)
| Segment (frames) | Circle y/x move | Bezier (x1,y1,x2,y2) | worst |
|---|---|---|---|
| hop rise 0-10 | 905.5 to 883.5 | 0.32, 0, 0.33, 1 | 0.01 |
| hop drop 10-17 | 883.5 to 923.5 | 0.72, 0, 0.64, 1 | 0.01 |
| hop settle 17-30 | 923.5 to 905.5 | 0.41, 0, 0, 1 | 0.01 |
| same x3 at 61, 112, 166 | | identical | 0.00 vs hop 1 |
| big jump up 183-196 | 923.5 to 833.5 | 0.41, 0, 0.3, 1 | 0.04 |
| big jump down 196-208 | 833.5 to 905.5 | 0.8, 0, 0.73, 0.65 | 0.04 |
| bounce 208-211, 211-216 | 905.5 to 897.5 to 905.5 | 0.52,0.94,0.96,1 / 0.54,-0.16,0.7,1.27 | 0.00 |
| slides x 216-256, y 246-256 | | 0.7, 0, 0.3, 1 (the house ease) | 0.00-0.01 |
| drum y 256-286 | 873.5, 913.5, 863.5, 905.5 | 0.48,0,0.78,0.99 / 0.51,0,0.49,1 / 0.22,0.01,0.52,0.99 | 0.02-0.04 |
House handle sets in the whole film (by key count): (0.7,0,0.3,1) 143 on eyes, rotations; linear (0.167, 0.167, 0.833, 0.833) 91; (0.167,0,0.833,1) 95; (0.75,0.25) 20 on all pops; (0.7,0.3) 12 on shadows. 852 distinct handle sets overall, mostly the 22 burst-particle channels and baked wiggle. Ballistic checks: hop rise as a parabola is off by 2.4 px, so not a gravity curve either.

## 5. Effects (layer `ef`)
- No effect named Elastic. Circle: `Position | Wiggle` (DUIK multiWiggle: amp 8, freq 0.6, seed 3005.4, loop 50 s) and `Jump - Position` (pseudo aHCxb79bbc95d: Enable 1, Jump 0, Stretch 60, Gravity 8, Max Jumps 8). The Circle's 337 keys are that effect baked to keys; the wiggle is NOT in them (x holds 817.2), so it was not baked and is lost in Lottie.
- SquareNULL: Position wiggle amp 15 f 0.6; Rotation wiggle amp 6 f 0.4. Grey layers: wiggles amp 15 to 30, f 0.4; Square_Grey frequency animated 0.4, 0 at 151, 0 to 1132, 0.4 at 1178.
- Baked sway in the hold (hand baked, 5 to 70 frame gaps): QC rotation -50 to 6 (sd 15.6), Triangle 122 to 169 (sd 12.4), Circle_Grey position x -22 to -1 y -14 to 7, SquareNULL x 1093-1118 y 794-823, rotation -7 to 5.
- BurstPop: Animate 0 to 100 (180 to 204.02), 11 particles, length 4.7, inner 168.6, outer 247.1, width 10, distribute 360, gravity 80, twist 0, colour #dcf8c0.

## 6. Size estimate (new engine)
Rule: per key 2 B time + 2 B per value + 1 B ease id. Channels except Circle position, burst strokes and eyes: about 6.3 KB (grey sways alone 1.4 KB, so a sway as seed+amplitude would save most of it). Eyes about 0.5 KB with both eyes sharing keys. Circle position as 25 bezier segments about 180 B; stored as one hop template of 3 segments plus 4 start frames, about 30 B (plus 150 B for the story after 183). Burst by parameters about 60 B. Total about 7 KB, against 214,930 B for the json (30 times less); about 1 KB if the sways are regenerated from a seed.

## 7. Could not determine
- Whether `Jump - Position` physics (gravity 8, stretch 60) explain the three-segment hop: values give about 216 to 813 px/s^2 for rise against fall, so not constant gravity.
- Where the live wiggle values lie (not baked); the v4 svg Square offset cause.
- The Circle's x steady at 817.2 while y hops, so the sideways wiggle is invisible in this json.


########## FILE: ./ttgi-private/TTGI-motion-study.md (2026-12-21)

# TTGI motion study, five films (PRIVATE pitch artwork; stick-only, amendment 45)

21 Dec 2026. Per-film studies and `-fits.tsv` files sit beside this one; figures below re-run by me against the original keys. Nothing watched by eye. Design chat's results not read.

## 1. The big finding

There is no "Elastic" effect anywhere. The motion comes from Duik's **Excite** (scale springs) and **Jump** (hops) effects, set in `ef` on the layers, plus rotation Wiggle. One set of numbers covers every spring in the family: **decay k = 2.0 per second, 2.0 Hz** (one full swing = 12 frames). Only the amplitude changes with the move.

| Film | Size, length | File bytes | Keys | One-frame (baked) gaps | What the motion really is |
|---|---|---|---|---|---|
| Kids_01_Steps v4 | 983x829, 40 s | 145,405 | 1,033 | 806 (Step scale) | Excite 20/40/40 on three steps; hand keys elsewhere |
| Kids_Masthead v4 | 1355x1352, 55 s | 178,385 | 987 | 77 | Excite on landings (27 keys); Jump on the Circle (94 keys); all else hand eased |
| Logo_Horizontal v3 | 1411x275, 45 s | 87,255 | 166 | 0 | No effects at all; eyes only |
| Parents_Masthead v5 | 1265x1038, 50 s | 214,930 | 1,624 | 389 (336 Circle hop) | Jump baked; it is a chain of plain bezier eases, not a spring |
| Teachers_Masthead v5 | 1245x911, 50 s | 198,201 | 1,150 | 214 | Excite on five symbols; Jump on Circle (a bouncing ball) |

All 24 fps.

## 2. Spring numbers (checked)

Model: `y = B + A * exp(-2*tau) * cos(4*pi*tau + phase)`, tau in seconds from the first peak.

| Where | B | A | Phase | Worst error (my re-fit) |
|---|---|---|---|---|
| Steps, Step1-3 scale y, 10 clean events | 100 % | 3.1 (landing 9.4, small repeat 1.0-1.3) | about 0 | 0.002 to 0.03 % |
| Teachers, five symbols, scale y | 100 % | 9.0 | 0 | 0.01 to 0.3 % (all five identical) |
| Kids, Square/QC/Triangle landing | 100 / 100 / 133 % | 5.5 | pi/2 | 0.0007 % |
| Kids, Circle landing | 100 % | 1.8 (4 samples only) | pi/2 | 0.0002 % |

- Exceptions: Kids slot pops (Excite 30/40/30, 8 % of keys) fit badly (1.2-1.7 %). The first Steps event fits only inside its own window. Teachers' x-scale ripple is poorly identified.
- Excite parameters in the files: Steps and Teachers 20/40/40 (overshoot/bounce/friction); Kids bodies 20/40/40, slots 30/40/30. Jump everywhere: Stretch 60, Gravity 8, Max Jumps 8.

## 3. Not a spring (hand-set)

- House ease (0.7,0,0.3,1): all Logo moves, Parents slides.
- Parents hop: rise (0.32,0,0.33,1), drop (0.72,0,0.64,1), settle (0.41,0,0,1); each within 0.14 px (my check). A spring misses by 0.8-8 px.
- Teachers Circle: bouncing ball, g 800 px/s^2, restitution 0.6 (helper's fit 0.10 px).
- Logo blink: 21 frames, used 13 times. Kids jump: 24 px dip over 10 frames, one arc template.

## 4. Weight (bytes)

| Film | As it is | Baker-style, every frame | Keys plus numbers (estimate) |
|---|---|---|---|
| Steps | 145,405 json | 80,872 raw, 6.5 KB deflated (measured, built) | about 0.9 KB (7x lighter than the baked bin; net after extra code about 4-5 KB, untested) |
| Kids Masthead | 178,385 | about 22 KB deflated (earlier scratch run, not re-run) | about 2.7 KB (3.2 KB with the Circle baked) |
| Logo | 87,255 | not run | about 150 B |
| Parents | 214,930 | not run | about 7 KB (about 1 KB if sways come from a seed) |
| Teachers | 198,201 | not run | about 2 KB |

Estimates: 2 B time, 2 B per value, 1 B ease. Evaluator code is a guess of 1-1.5 KB, shared.

## 5. Recommended spec: plain Java, per frame, no player

`spring = 100 + A*exp(-2*dt)*cos(4*pi*dt + ph)`, dt = (t-t0)/24 s. Beziers solved per frame (8 Newton steps). Hop = three eases. Store keys as (frame, values, ease id); draw only while on screen.

| Parameter | Value |
|---|---|
| Spring k, f | 2.0 /s, 2.0 Hz (shared) |
| A | Kids landing 5.5, Teachers symbols 9.0, Steps 3.1 (landing 9.4) |
| Eyes | 46 high open, 7 shut |

## 6. Family rules

Rigid bodies, uniform scale only; one spring and one ease everywhere; eyes shut for every leap, open on landing; blinks scattered between characters; dip before each leap; movers leave one at a time (Kids 45-50 frames apart); long holds where only eyes act. Corrections to the earlier Kids note: `Kids_Masthead-study.md` section 9.

## 7. Not determined

Steps landing phase after the first event; the exact Excite formula for Kids' short fits; slot-pop model; Circle's face roll; Teachers Circle launch and fall; Parents' Jump gravity differs rise to fall. Baker-style bytes not run for four films.

## 8. Comparison with the design chat

No `2026-12-22-` files exist yet in `design/ttgi-private/` or `design/from-design-chat/` as of writing. Add a comparison when they arrive.


########## FILE: ./ttgi-private/Teachers_Masthead-study.md (2026-12-21)

# Teachers_Masthead_v5, measured (PRIVATE, TTGI pitch artwork; stick-only, amendment 45)

Measured on the Mac, pure Python, parent chain followed. Fits are in `Teachers_Masthead-fits.tsv`. Frames at 24 fps; seconds = frame / 24.

## 1. Comp, file, effects

| Item | Value |
|---|---|
| Comp | 1245 x 911, 24 fps, in 0, out 1200 (50.0 s). Layers claim out 1821 to 1887; keys run to 1820. Past 1200 is a second copy of the wiggle keys (1203 matches 0, 1217 matches 17), never shown. |
| Loop | Frame 1200 matches frame 0 (QC at 398,431 both ends; bodies within about 1 px). Wiggle "loop duration" is 50 s, which is the comp. |
| File | 198,201 bytes, 40 layers, 0 assets, 0 expressions, 1,150 keys in 48 animated channels |
| SVG | v4 frame 1 (30,481 bytes): 38 paths, 7 masks, 1 clipPath, 1 rect; fills: body colours below, #eeeeee, #ffffff, #e5e5e5, eyes #1e1e4e. |

**No "Elastic" effect exists in this film.** Effect blocks (`ef`) found, with parameters, none animated:
- DUIK `multiWiggle` / `1dWiggle` (pos amp 5, rot amp 3 to 15, freq 0.5 Hz, loop 50 s, octaves 1, multiplier 0.5) on Triangle Null, CircleNull (rot 15), Square NULL, Square_Shadow (scale amp 20), QC-Null-Wiggle, QC-Null. Their output is baked into sparse keys.
- `Jump - Position` / `Jump - Scale` on Circle and Circle_Shadow: Enable 1, Jump 0, Stretch 60, **Gravity 8**, Max Jumps 8.
- `Excite - Scale` on the five whiteboard symbols: Overshoot 20, Bounce 40, Friction 40.

## 2. Layers (40)

| Layer | Parent | Type | Notes |
|---|---|---|---|
| Triangle Null, Triangle, Triangle_Shadow | none / Null / none | null, shape, ellipse | #ffc700, 3 pts 194x220, Null scales -118/118 (uniform, mirrored) |
| EyeNull, L-Eye, R-Eye (Triangle's) | Triangle / EyeNull / EyeNull | | EyeNull counter-rotates |
| CircleNull, Circle, Circle_Shadow, Circle-EyeNull(-Rotate), L/R eyes | | | #f27332, 8 pts 269 across, null scale -87.6 |
| Circle-Matte, Circle-Matte 2 | Circle | `td` mattes | alpha mattes (`tt` 1) clip Circle-L-Eye and Circle-R-Eye to the disc |
| Square NULL, Square, SquareEyesNull, eyes, Square_Shadow | | | #a8ed62, rect 237 x 237 |
| QC-Null-Slide > QC-Null-Wiggle > QC-Null > QuarterCircle, QCEyesNull + eyes, QuarterCircle_shadow | chain | | #5d96ff, 5 pts, shape animated; shadow parented to Slide only |
| Whiteboard (rect 1167 x 430 at 644,232, fill #ffffff, stroke #eeeeee 10 px) and Whiteboard-Matte-01..05 | none | | five mattes, one per symbol; they clip the symbols' upward exit to the board |
| Triangle_Grey, Plus, Circle_Grey, Equals, QuarterCircle_Grey | none | shapes | #eeeeee, outline 9 px; row y 232 at x 268.5, 456, 644, 837, 1036 |

Shadows: ellipse 111 x 16, #e5e5e5 (Triangle, Square) or #eeeeee (Circle, QC) at y 891. Eyes #1e1e4e, open 18 x 46, shut 31 x 7.
Grey symbols read "Triangle + Circle = Quarter circle" (Square is not in the equation).

## 3. Resting layout against the v4 SVG (body bbox centres)

| Body | v5 JSON, frame 0 | v4 SVG frame 1 |
|---|---|---|
| Triangle | (192,685) | (173,695), bbox 60-286 x 558-833 |
| Circle | (443,698) | (430,697), bbox 303-558 |
| Square | (1092,697) | (1089,694), bbox 950-1228 x 555-833 |
| QC | (411,406) | (387,400), bbox 256-518 x 275-526 |

Whiteboard matches exactly (60,17 to 1227,447). Differences of 3 to 24 px are v4 to v5 re-posing. SVG shows the five symbols already at full size; in v5 they start at scale 0 and pop in. Three characters stand on the floor (y about 697); the QC hovers at y about 475 (400 px up), bobbing, shadow on the floor.

## 4. Story in beats

| Frames | Seconds | What happens |
|---|---|---|
| 0-130 | 0-5.4 | Triangle, Circle, Square stand and drift (baked wiggle, 5 px, 6 degrees). Square jiggles 6 px at 82-112. |
| 5-126 | 0.2-5.25 | QC hops up and down in place, about 22 to 44 frames a cycle (y 45 to 63 squat, to 22 up, 14 the biggest at 91), its shadow scaling 90 to 130 % in step. QC slides right while hopping: 470 to 607 at 31.6-53.7, hold, 607 to 847 at 70-95 (a hop lands it at 95; world 784,458). |
| 27-37 | 1.1-1.5 | Triangle_Grey pops in (springs, see 5). |
| 56-67 | 2.3-2.8 | Plus pops. |
| 86-97 | 3.6-4.0 | Circle_Grey pops. Equation now reads triangle + circle. |
| 128-208 | 5.3-8.7 | **Triangle jump**: squat 128-148 (y +42, 20 frames), leap 148-168 (apex 358 px up), spins -360 degrees to 188, lands 188 with a 34 px squash, settles 208. Eyes shut 130-145, open 187-195; eye null counter-rotates +360 (148-188). Shadow 100, 131, 65, 119, 100 %. |
| 140-235 | 5.8-9.8 | **Circle jump** (baked Jump effect): rise 21 px at 156, squat to +47 at 166, hold 166-171 (5 frames), launch 172, apex 186 (195 px up, 0.58 s up), **hard cut at 195** (-29 to 50 in one frame), then bounces (section 5). Eyes shut 166-182, open 192 (49, overshoot), 195 half-open, 207 normal. |
| 148-208 | 6.2-8.7 | Square hops 30 px at 168, lands 188 (12 px squash), rotation 9.5 to 0.5 and back; eyes wide (51 tall) 162-184. |
| 162-244 | 6.75-10.2 | Square eyes widen, then half-lid 30 tall 190-255. QC eyes shut 211-218, half-lid 222-244. |
| 243-255 | 10.1-10.6 | Equals (243-253) and QC_Grey (245-255) pop; the equation is complete. |
| 237-335 | 9.9-14.0 | QC flips body shape: 231x286 tall at 237 held until 246, then **hard cut** to 291x231 wide at 246; back by 335. QC eyes slide at the same time. QC slides 847 to 893 at 229-255 and back at 292-305. |
| 254-299 | 10.6-12.5 | Circle hops again (squat 64 at 264, apex 6 at 274, lands 284, bounces). Triangle hops 270-300 (y +6.7 then -33.7 at 290). Square wobbles 257-327 (about 12 px swings every 10 frames). Triangle eyes look up 20 px 262-307. Triangle, Circle, Square eyes go half-lid 30 tall (287-314, 271-318, 190-290). |
| 305-345 | 12.7-14.4 | QC settles at world (817,505), then glides left to (735,475) by 345. |
| 345-1100 | 14.4-45.8 | **HOLD, 31.5 s.** Only baked wiggle and blinks. |
| 1101-1175 | 45.9-49.0 | QC slides back (815 to 456 at 1116-1146, 470 at 1161). Symbols leave **upward** 370 px in reverse order, 3 frames apart: QC_Grey 1130, Equals 1133, Circle_Grey 1136, Plus 1139, Triangle_Grey 1142 (29 frames each). Loop at 1200. |

Eyes: blink = shut in 5 frames (46 to 7), open in 6 (to 49, overshoot), settle 5; about 16 frames. Blink frames: Triangle 469, 634, 933; Circle 9, 123, 381, 756, 1022; Square 29, 95, 349, 569, 821, 1120; QC 24, 77, 511, 694, 898. Eyes shut for jumps; half-lid 30 high as a reaction. All eye keys: "hold" handles are not used; shapes ease (0.7,0,0.3,1).
Scale: bodies never scale and never squash; only position, rotation and (QC) path morph. Shadows scale uniformly.

## 5. Springs and bounces (fits in the TSV)

| Channel | Frames | Result | Worst error |
|---|---|---|---|
| Triangle_Grey / Plus / Circle_Grey y-scale (Excite) | peak 37, 67, 97, then 100 | B 100, A 9.0 %, k 2.0 /s, 2.00 Hz (w 12.57 = 4 pi), phase 0 | 0.01 to 0.32 % |
| Equals / QC_Grey y-scale | peak 253, 255 | same numbers: A 9.0, k 2.0, 2.00 Hz | 0.19 % |
| x-scale of the same five | 33-67 etc. | not a spring: 0 to 100.9 then a tiny ripple (A 1.3 to 1.8 %, k 3.5 to 6, about 2 Hz) | 0.2 to 0.33 % |
| Circle y, landing 195-235 | | **spring fit is wrong** (worst 17 px). It is a bouncing ball: g 800 px/s^2 (Jump Gravity 8 x 100), restitution 0.6, first apex 45.5 px at 203.1, then 16.4 at 216, 5.9 at 224. Ballistic model fits | 0.10 px, rms 0.03 |
| Circle y, landing 284-300 | | same g 800, e 0.6, first apex 7.0 px | 0.15 px |

Excite is exact because Excite is the one genuine spring here. Keys on the symbols are sampled at 1, 2 and 3 frames then 6, 12 and a long tail to 100.0. The pop-in ramp (frames 27-33) is hand-set before the spring takes over at the overshoot.
The Circle's launch (172-195) is not ballistic at 800: the fall from apex to ground takes 9 frames for 195 px (about 2,800 px/s^2), then a hard cut to 50. Not fitted (see 7).

**One set of numbers for the whole film?** Yes for the five symbol pops (one Excite instance, same A/k/Hz, only start frame differs) and for the Circle's two landings (g 800, e 0.6). Exceptions: x-scale ripple; all wiggles (baked noise, not springs); every other move is hand-keyed.

## 6. Hand keys and easing

1,102 key segments, none held, all bezier. Distinct handle sets (o.x,o.y,i.x,i.y), rounded to 0.01:
- eyes (244 segments, 10 sets): (0.7,0,0.3,1) 134; (0.7,0,0.83,1) 46; (0.17,0,0.83,1) 36
- bodies, shadows, nulls (381 segments, 131 sets): (0.5,0,0.5,1) 74; (0.17,0.17,0.83,0.83) 43 (linear); (0.7,0,0.3,1) 32; (0.33,0,0.67,1) 23; (0.17,0,0.83,1) 14
- symbols (123 segments, 46 sets): (0.17,0,0.83,1) 12 then many near-linear (0.17,0.17-0.19,0.83,0.83-0.86)
- wiggle (354 segments, 245 sets): all near-linear (0.17,0.13-0.19,0.83,0.82-0.86): AE auto-bezier of baked noise.
Lottie spatial tangents (`to`, `ti`) exist on position keys; the QC and Square hops are straight vertical.

## 7. Bytes

| Class | Channels | Keys | Naive bytes (t 2 + values 2 each + ease 1) | Compact estimate |
|---|---|---|---|---|
| Wiggle (baked noise) | 7 | 361 | 2,095 | 7 x (amp, freq, seed) = 42 |
| Circle jump (baked Jump) | 1 | 172 | 1,204 | 2 jumps x 7 values + g, e = 32 |
| Symbol pops (Excite) | 5 | 123 | 861 | 5 starts + 1 spring (A, k, w) = 16 |
| Eyes (shape keys, L and R identical) | 9 | 257 | 4,883 | about 130 events x 3 = 390 |
| Hand-keyed rest | 26 | 237 | 1,485 | about 1,485 (they are the animation) |
| Total | 48 | 1,150 | about 10.5 KB | about 2.0 KB (versus 198,201 file) |

## 8. Could not determine
- Which hop frames are really Jump-effect output versus hand-set: only Circle p is a dense run. The Triangle and Square jump curves are hand keys.
- Whether the Circle's launch/fall (172-195) comes from the Stretch 60 setting; not fitted.
- Symbol x-scale fit identifiability is poor (sparse keys).
- QC layers have fractional-frame keys (31.628, 55.931), so a retimed segment; not interpreted.
