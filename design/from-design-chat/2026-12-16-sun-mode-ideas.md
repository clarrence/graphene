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
