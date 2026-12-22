# 054: gra-phene as Laurie's portfolio website: research and plan

21 Dec 2026. Research and plan only; nothing is built. Answers strand 5 of spec 052. Site due 15 Jan 2027: 25 days, Christmas inside them.

Web reading was done by helper agents; "unverified" means no source was found. Qwen on the Shard drafted the table; I corrected it.

## The recommendation

**Build a small live front door in the browser, put plain fast work pages behind it, and show the deep parts of the launcher as films recorded from the virtual telly.** Do not port the Java. The work pages come first.

## 1. The reference

**Way to Go** (Studio AATOAA with the NFB and France Télévisions; shown 2015, one source gives the web release as February 2016). [Site](https://a-way-to-go.com) · [press kit](http://a-way-to-go.com/epk/) · [Shots interview](https://shots.net/news/view/vincent-morisset-s-way-to-go-gives-interactive-some-feeling) · [Wikipedia](https://en.wikipedia.org/wiki/Way_to_Go_(interactive)) · [AATOAA](https://aatoaa.com/)

- **What it is:** a walk through woods and fields, filmed all the way round. You walk, run, fly or crouch, as a small hand-drawn figure. It "maybe lasts six minutes; maybe forever".
- **Why it feels alive:** the music is built from your walking speed. Standing still is rewarded (flies gather round your head). Over 100 hidden moments. The figure is plain on purpose, so it carries the visitor's feeling.
- **How it was built:** a GoPro on a steadied pole; WebGL (three.js), Web Audio, 83 small shaders. Whether it still plays today is unverified.
- **A nod, not a copy.** Take the rules, leave the look: stillness is rewarded (gra-phene already does this); the sound follows the visitor's pace (`Sound.RECIPE` is already pitch numbers); small hidden moments (the toads); plain figures whose eyes act. Leave the filmed walk, the drawn figure and the guide.

**Sites you step into** (described by others; I did not visit them):

- [Henry Heffernan](https://henryheffernan.com): a 3D room; the camera goes into an old computer. Shell and inner site are separate builds: the model to follow.
- [daedalOS](https://dustinbrett.com): a whole desktop in the browser. The visitor must hunt for the work.
- [ryOS](https://os.ryo.lu): Mac-style windows, an iPod. The site is the showpiece.
- **Works:** it proves skill in the first 30 seconds, and people share it.
- **Wears thin:** [recruiters do not explore](https://dev.to/zenoguy/why-i-ditched-terminal-uis-for-recruiters-57p7); hidden work; keyboard-only visitors locked out. Slow loading and poor phone use are widely said, unverified here.
- **The rule:** every piece of work is one click from the front door, on its own plain page.

## 2. How the launcher can run as a website

**What the code is** (measured tonight): 17,042 lines in 38 files. `GridView.java` is 7,739 lines and its `onDraw` alone is about 2,480. About 650 drawing calls; 17 files paint pixel by pixel. It uses things a browser canvas lacks (off-screen layers, `RenderNode`, `drawVertices`) and Android services. Several chats change `GridView.java` daily.

| Route | The visitor gets | Effort | Main risk | Download | Verdict |
|---|---|---|---|---|---|
| **a1. Compile with [TeaVM](https://www.teavm.org/docs/wasm-gc-backend.html)** | The real code, live | 10 to 15 days to a first right frame, then unknown | TeaVM has no Android classes. All of `android.graphics` must be hand-written on the browser canvas. The copy drifts daily | 1 to 2 MB (guess) | Not by 15 Jan |
| **a2. [CheerpJ](https://cheerpj.com/licensing/)** | The same, in a whole Java machine | As a1, plus slow start | Also no Android classes. Runtime size unverified. Free for personal sites, with a credit | Several MB (unverified) | No |
| **a3. Hand port to TypeScript** | The real thing, rewritten | 20 to 30 days | Two code bases for ever | Small | No |
| **b. Films with hotspots** | The real launcher, filmed; fixed paths | 3 to 5 days | Not live. The sky is not the visitor's. Any change means filming again | 10 to 30 MB, streamed | Good for the deep parts |
| **c. Rebuild the look from the same numbers** | A live home row: shapes, eyes, hop, sky, dust, sound | 5 to 6 days small; 8 to 12 full | Must be judged by eye against the stick | Under 200 KB | Good for the front door |
| **d. Mix: c in front, b behind, plain pages for work** | Live where it counts, real where it is deep | 10 to 14 days, in slices | Medium to low | Small first, films on demand | **Yes** |

Efforts are my estimates (confidence: medium for b and c, low for a1).

**What does not survive the move**

- **The remote** becomes arrow keys and Enter, a mouse (hover is focus, click is OK), touch (tap is OK, swipe moves), and a gamepad if one is plugged in. Back is Escape and an always-visible "back" mark.
- **The voice:** dropped. A site asking for the microphone frightens people.
- **The weather's place:** dropped. No location is asked for. Sun and moon come from the visitor's own clock; `Sky.java` is plain arithmetic with no Android in it, so it moves almost line for line.
- **The sound made from numbers** survives well (Web Audio does the same sums). One limit: browsers keep sound off until the first click or key.
- **Zero frames at rest** survives: the page draws nothing while nothing moves.

## 3. What must not go public

**Laurie's decision, and the one that blocks the front door:**

- **The four shapes.** The triangle, circle, square and quarter-circle with navy eyes, their colours, and their hop and blink timings all come from the TTGI pitch (amendments 15, 17, 35, 41). A plain square belongs to nobody; a cast of four with those eyes, colours and gestures is that pitch's look. Either the client clears it in writing, or the site gets **new shapes, new colours and newly judged timings**. Plan for redrawn ones until he decides.
- **The Steps film** (amendment 45): never public.

**Private whatever he decides:**

- **Family names.** `Apps.PEOPLE` holds them. The site has visitor types and no names. No to-do lists.
- **Films are recorded from the virtual telly, never the stick:** no device identifiers, network names, now-playing lines or family shelves.
- **Game files, covers, dumped cartridges, his brother's disc rips:** never shown, not even as tiles.
- **`Town.java`** (lights from his own photograph near home) and the sofa's place in `Sky.java`: out.
- **The Shard, network addresses, the DNS list:** out.
- **Other people's logos and names** (the stick's maker, streaming apps). Say "a reclaimed telly stick". "Cracked" suggests piracy to a corporate visitor; his call.
- **To check before use:** who owns `moon_photo.jpg`; the licence of the almanac lines.

## 4. What Laurie must supply

- [ ] Showreel: one film, 60 to 90 seconds, with a still for its first frame
- [ ] The fourth visitor type (my suggestion: "curious": the launcher itself, how it was made, the reverse-engineering study)
- [ ] For each visitor type: 3 pieces of work, in order
- [ ] For each piece: title, year, client (may it be named?), his role, 2 or 3 sentences, the film or a link, 2 stills
- [ ] Credits for each piece: who else made it
- [ ] Permission in writing for each client's work, and for any music that plays
- [ ] About: 80 words, a photograph or none, where he works
- [ ] Contact: one address made for the site
- [ ] The site's name and web address

## 5. The plan

**Version 1, by 15 January: "the door and the work".**

1. **Week 1 (to 28 Dec):** plain work pages from the checklist: fast, good on a phone, findable by search. If all else fails, this is the site.
2. **Week 2 (to 4 Jan):** the live front door, small. Four shapes under the visitor's own sky. The one you point at wakes and looks at you; choose it and its shelf of three pieces opens. Sounds from the recipe. About 800 lines.
3. **Week 3 (to 11 Jan):** one film, about 60 seconds, "recorded on the real launcher", on the fourth visitor's shelf. Then four days of testing: phones, keyboard only, slow connections.

*Cut:* clock, weather, voice; stargazing, globe, toads and game except on film; dust and light shafts if they cost a day.

**Step 2, February: "the deep parts".** Films with hotspots for stargazing, the globe and the toads; sound that follows the visitor's pace; hidden moments.

**Step 3, spring: "the real numbers".** The self-contained parts (stars, comet, vegetable basket) run live in the browser, and the game is playable. *Still cut:* voice, weather, a full port. TeaVM is worth a trial only here, on small files, never on `GridView.java`.

## Open questions for Laurie

1. What is the fourth visitor type?
2. May the four shapes, their colours and their timings be public, or are they redrawn? (This decides week 2.)
3. "Cracked" or "reclaimed" on the page?
