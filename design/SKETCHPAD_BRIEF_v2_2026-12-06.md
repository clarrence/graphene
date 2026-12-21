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
