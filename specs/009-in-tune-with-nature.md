# 009: in tune with nature, simple but bold

*6 Dec 2026, second draft, written by the code instance itself (the first draft was a helper's and is kept at `research-2026-12-06/009-draft-1.md`). A proposal. Nothing here is built or agreed. Laurie accepts, changes or cuts every part.*

Laurie, 6 Dec: "Hobbyist giants shoulders and how to flesh out graphene in the ways I love but keeping the file size as low as possible. Have it in tune with nature and simple but bold as hell. Stay to 42kb for now but edge up only when absolutely unavoidable." Then: "apply the research to it. The pro remote not to be forgotten too."

**How to read the numbers**

- **[M]** I measured it today (I ran the command).
- **[C]** I read it in the code today.
- **[N]** One of the four research notes reports it. The notes are helpers' drafts built mostly from search snippets. Nobody has opened the pages.
- **[G]** A guess, with my reasoning.

## 1. The idea in plain words

**The sky stops being a strip and becomes the whole screen.** One big flat disc, the sun by day and the moon by night, sits where the real one is. The field behind everything takes its colour from how high the sun is. Shadows fall away from the sun. That is the bold part: one disc, one field colour, long shadows, big type.

**Simple** means fewer things, each larger. The cast, the clock, three tiles, the disc. Words only where a shape cannot say it. The weather and the river keep their words and their age (law 7).

**In tune with nature** means the screen is never the same twice in a day, and never moves by itself:

| When | What the sofa sees |
|---|---|
| Dawn | Disc low on the left, warm field, shadows long to the right |
| Noon | Disc high, palest field, shadows short and under things |
| Dusk | Disc low on the right, amber going blue, shadows long to the left |
| Night | Dark field, moon at its true phase, stars, no sun shadows |
| Rain or heavy cloud | Field a step greyer, disc hidden, no shadows |
| Full moon | The moon at full size, fewer stars, every eye glances up once on coming back (built) |
| Midwinter | The sun only reaches about 15 degrees here, so shadows stay long all day [G: 90 minus latitude minus tilt] |
| Midsummer | The sun reaches about 62 degrees; noon shadows nearly vanish [G, same sum] |

None of this needs a new sum. `Sky.java` already gives the sun's height, the day fraction, sunrise, sunset and the moon's phase [C].

## 2. What the research changed in this plan

| Finding | Note | What it changed |
|---|---|---|
| The sun formula the note recommends is already in `Sky.java`, and so is the moon's mean month from the 6 Jan 2000 new moon [C] | giants-shoulders | Astronomy costs 0 new bytes. The first draft was right not to budget for it. The note warns the mean month can drift about a day [N]: say so in the spec, never on screen |
| Stars from a seeded hash [N] | giants-shoulders | Already built: 70 stars from a small counter-and-multiply seed [C]. Nothing to add |
| Plucked string (Karplus and Strong, 1983): a short buffer of noise, averaged, dies away by itself [N] | giants-shoulders | Slice 5. A sound that ends itself is the sound version of "ends in stillness" |
| Bytebeat formulas are harsh unless filtered [N] | giants-shoulders | Not used for the main sounds. Rain hiss is tried by ear only |
| Rectangles with character; a few flat colours; circle, square, triangle as a grammar (Bithell, Bruna, Munari) [N] | giants-shoulders | Slices 1 and 8: bigger, flatter, fewer. No outlines, no gradients |
| Draw, then sleep (e-ink weather gadgets) [N] | giants-shoulders | Confirms zero frames at rest as a style, not just a budget |
| Code is the lever, not resources: about 74% of a normal app is its code [N] | giants-shoulders | Matches ours: 16,326 of 19,763 bytes are code [M]. Savings in section 6 aim at code |
| A parent's two-minute warning made young children more upset; natural endings went better (University of Washington, 2016, a press release; ages 1 to 5) [N] | go-outside-nudge | Slice 3 has no countdown, no words, no lock, no timer |
| No children's product was found that nudges from real weather or daylight [N] | go-outside-nudge | Ours would be the first the helper could find. Worth doing carefully |
| "Dusk half-lid": all four lids at half after sunset [N] | go-outside-nudge | Adapted. In the code only the focused one has open eyes; the rest are shut already [C]. So the half lid goes on the focused one |
| Another launcher (FireFrame) is reported to listen for the stock home's "Home pressed" broadcast, with the window event as a back-up [N, snippet] | forums | Section 7. Our helper uses the window event only [C]. Worth reading their page before the next Home fault |
| A Settings update emptied the "install unknown apps" list for a week in September 2026 [N] | forums | Section 7: a check after any update |
| Apps are reported unable to capture Home or the voice key [N, snippet] | forums | No slice depends on the voice key |
| Pro remote: nothing shows its motion sensor reaching apps; nobody has published what its two buttons send [N] | alexa-voice-remote-pro | Section 5. The plan works without it and gains from it only if a ten-minute test passes |
| The stick is probably the second-generation 4K (2023) | forums, and my own check | Fire OS 8 and the MT8696 chip in our notes fit the 2023 model; the 2018 one never ran Fire OS 8. High confidence, from my own knowledge. The label on the stick confirms it |

## 3. Byte budget

Ceiling **43,008** bytes (42 KB). Today **19,763** [M]. Room **23,245**.

| Part of today's APK | Bytes |
|---|---|
| Code (`classes.dex`, compressed; 26,988 raw) | 16,326 [M] |
| Manifest, compressed | 1,169 [M] |
| Resource table | 800 [M] |
| Home helper's settings file | 318 [M] |
| Signature, zip directory, headers | 1,150 [M, by subtraction] |

Yardstick for guesses, all measured in spec 008: sound 692, controller eyes 388, login sky 404, moving weather 408, river 612, The Land 156.

| Use | Bytes |
|---|---|
| Slices 1 to 8 and the remote slice, summed | about 3,700 [G] |
| The same again, in case every guess is half what it should be | about 3,700 [G] |
| Savings in section 6, if they all work | about -500 [G] |
| Predicted APK | about 23,500; worst case about 27,200 [G] |
| **Reserve, not touched without a new yes** | **about 15,800 at worst** (Laurie's floor was 6,000) |

The ceiling is not a target. Finishing at 24 KB with 18 KB unspent is a good result.

RAM is the tighter budget: under 24 MB on screen (`constitution.md`), and sound alone cost about 1.5 MB on the virtual telly (spec 008). Any slice that adds sound is measured on the stick before the next one starts.

## 4. Build order

One evening each. Ranked. Every byte figure is a guess.

### Slice 0: Which keys do we get? (ten minutes, about 20 bytes)

The launcher listens to seven keys: the four directions, OK, Enter and Back [C]. The ordinary remote also has Menu, Rewind, Play/Pause and Fast-forward. I believe those four reach ordinary apps, but that is from memory, not measured here. One note reports Menu cannot be captured, from a page about web apps [N, snippet].

- **Test:** add the last key code to the line the launcher already prints for `adb shell dumpsys activity tv.graphene` (read-only; it opens no screen). Press each key. Read the line.
- **Why first:** every free key is a free input. Slices 4 and 6 and the Pro remote all hang on the answer.

### Slice 1: The big sky. BUILD THIS FIRST (about 900 bytes)

Why first: it changes what the sofa sees on every return, using sums we already have, with no new input, network, sound or RAM. And slices 2, 3, 4 and 7 all draw on it, so they get cheaper.

- **Sees:** the disc at its true place across the full width, large. The field colour follows the sun's height. Stars and moon by night as now.
- **Starts:** coming back, a key press, the minute tick (all exist). **Ends still:** it is one drawing.
- **Borrowed:** the picture is a formula, not stored data ([Inigo Quilez](https://iquilezles.org/demoscene) [N]); few flat colours ([Dick Bruna](https://booksforkeeps.co.uk/article/dick-bruna/) [N]); draw, then sleep ([e-ink weather gadget](https://hackaday.com/2021/03/02/wireless-low-power-e-ink-weather-gadget) [N]).
- **Why 900:** the login sky strip cost 404 [M]. This moves the same drawing to full size, adds a colour blend on sun height, and a cloud rule.
- **Drawings added:** 0.
- **Laurie decides:** may the field go pale by day? The code says "Night only (Laurie, 3 Dec 2026)" and a Day palette already sits unused in `Theme.java` [C]. Also: how big is the disc, and may it pass behind the tiles?

### Slice 2: Shadows tell the time (about 250 bytes)

- **Sees:** each character's shadow, which already exists and already acts, leans away from the sun and stretches as the sun gets low. Short at noon. Gone at night and under cloud.
- **Starts and ends:** with the drawing. No motion added.
- **Borrowed:** your own rule that eyes and shadow act; the shape is the character ([Thomas Was Alone](https://en.wikipedia.org/wiki/Thomas_Was_Alone) [N]).
- **Why 250:** one offset and one stretch from `sunHeight` and `dayFraction`, applied where the oval is drawn. The Land reused old drawing for 156 [M].
- **Laurie decides:** do shadows lean on the tiles too, or only the cast?

### Slice 3: The kind nudge (about 200 bytes)

- **Sees:** after sunset, the focused one's lids rest at half, and stay. Coming back in daylight with fresh, dry weather, the focused one looks up at the disc, holds, and looks back: under a second.
- **Starts:** coming back. **Ends still:** the half lid is a held pose; the glance is the same kind as the full-moon glance (8 to 31 drawings, spec 008).
- **Borrowed:** attention at the edge, never demanded ([calm technology](https://en.wikipedia.org/wiki/Calm_technology) [N]); no warnings, because a warning made endings harder in the one study found ([UW News, 2016](https://www.washington.edu/news/2016/05/05/two-minute-warnings-make-kids-screen-time-tantrums-worse/) [N; that study was ages 1 to 5, ours are older]).
- **Honest:** stale or wet weather means no glance. It says "there is daylight", not "go out".
- **Laurie decides:** nudge, or simply mood? Both are the same code.

### Slice 4: Turn the day (about 250 bytes; needs slice 0)

- **Sees:** hold Fast-forward and the sun runs ahead along its arc: dusk, night, the moon. Hold Rewind and it runs back to this morning. Let go and it settles to now and stops. Shadows and field follow.
- **Starts:** a held key, its length is the input. **Ends still:** on release, about 8 drawings back to now.
- **Borrowed:** one formula with time as its only input ([Dwitter](https://dwitter.net/about) [N]). We call `Sky.update` with a different clock; nothing else is new.
- **Honest:** it is a sum, not a forecast. The weather and river hide while the day is turned, and the clock shows the turned time in a quieter colour.
- **If those keys do not reach us:** the same thing from holding Left or Right at the end of the row.
- **Laurie decides:** is this a toy she wants? A child can learn where the sun goes. It is also the first thing I would cut.

### Slice 5: The voice of the place (about 450 bytes)

- **Hears:** each person's note as a plucked string, to compare by ear with today's soft sine. A short hiss on coming back in rain, by ear, kept only if it is kind.
- **Starts:** a key, or coming back. **Ends still:** a plucked string dies by itself.
- **Borrowed:** [Karplus-Strong, explained by Ben Lynn](https://theory.stanford.edu/~blynn/sound/karplusstrong.html) [N].
- **How:** as on 4 Dec, a second set behind a build switch (`SOUNDS=B ./build.sh`), judged on the virtual telly's mirror, the loser removed.
- **Why 450:** all five sine sounds cost 692 [M]; this is one more loop of the same kind.
- **Risk:** RAM. Measure on the stick.
- **Laurie decides:** everything. This is her field. I only make the two sets.

### Slice 6: Presses become a phrase (about 230 bytes)

- **Hears and sees:** the launcher already counts quick presses, 0 to 4, to light more stars [C]. Let the same count climb the four notes that already exist, so a run of presses plays a rising phrase and a pause resets it. Hold OK on a person: eyes go wide while held, the hop comes on letting go.
- **Starts:** the rhythm and length of presses, the only body signal an ordinary remote gives. **Ends still:** a two-second pause.
- **Borrowed:** a touch sets off a phrase and the machine stops ([Bloom, Eno and Chilvers](https://en.wikipedia.org/wiki/Bloom_(software)) [N]; the principle only).
- **Laurie decides:** the scale.

### Slice 7: The year and the moon (about 300 bytes)

- **Sees:** the accent colour turns with the season; below freezing the horizon line is dotted; on the new moon every star is bright.
- **How:** the season is the sun's tilt, already worked out inside `Sky.update` [C]. Frost needs the temperature kept as a number; today it is only kept as words [C].
- **Laurie decides:** the four season colours.

### Slice 8: A place for each child (about 1,000 bytes)

- **Sees:** one small flat ground shape in each child's colour on their shelf and under them on the login screen. No counts, no streaks.
- **Borrowed:** circle, square, triangle as the whole grammar ([Bruno Munari](https://tpl.ca/blogs/post/no-fairies-no-witches-the-revolutionary-childrens-books-of-bruno-munari/) [N]).
- **Why 1,000:** new shapes cost more than reused ones. This is the dearest slice and the least certain.
- **Laurie decides:** what each place is. She draws; I build.

## 5. The remotes

### The ordinary remote: already rich

It gives which key, how long it is held, and the rhythm of presses. Slice 4 uses length. Slice 6 uses rhythm and length. Slice 0 may add four keys for nothing. Play/Pause is left free on purpose: the "last played" idea from 4 Dec wants it.

### The Alexa Voice Remote Pro: kept in view

**Known** [N]: backlit keys that light when it is picked up, a finder speaker, two buttons marked 1 and 2 that are set in the stick's own settings, two AAA cells, about 23 to 35 pounds, on sale since late 2022.

**Not known** [N]: what the two buttons send; whether an ordinary app receives them; which sensor wakes the backlight; any way for an app to sound the finder or light the keys. The helper found no teardown and no published key codes. One review says a sideloaded app cannot be picked from the buttons' list.

**So, honestly:** it is not a route to "the person's movements". It may be two extra buttons. That is all it could add.

**Will it pair?** Probably. One review lists it as working with the Stick 4K [N], and ours is very likely the 2023 model (section 2).

**The ten-minute test, if she buys one:**

1. Pair it. In the stick's settings, set button 1 to anything.
2. On the Mac: `adb shell getevent -lt` (read-only; it prints what the remote sends and opens no screen). Press 1, then 2.
3. Then press them with gra-phene in front and read slice 0's line.

- **Pass:** a key code shows in step 3. gra-phene can use them. Keep it.
- **Half pass:** something shows in step 2 only. The stick takes the press before apps see it, as it does with the branded buttons. Return it.
- **Fail:** nothing shows. Return it.

**The remote slice (about 120 bytes, only after a pass):**

- **Button 1, "outside":** every eye looks to the disc while the weather plays once, then stillness. The same moment the launcher already plays on coming back.
- **Button 2, "who":** straight to the people screen from anywhere.
- Both also work without the Pro remote: "outside" on the Menu key or a long hold of Up; "who" is Back held. So nothing in this plan waits on a purchase.

**My recommendation:** do slice 0 first. If Menu, Rewind and Fast-forward arrive, the ordinary remote has all the buttons this plan needs, and the Pro buys only a backlight and a finder. If she wants it anyway for those, it is a fair price and the test costs ten minutes.

## 6. Savings first

| Saving | Bytes | Note |
|---|---|---|
| Measure each class's share of the code (`apkanalyzer` or `dexdump`, if installed) | 0 | Turns guesses into numbers. Do it before slice 1 |
| Keep the two launcher lines I added on 4 Dec for the virtual telly out of the stick's build | 64 [M: 16,616 to 16,680] | They also make gra-phene a second Home candidate on the stick, which nobody has measured |
| Fold `GridView`'s three small helper objects together | about 150 [G] | Three exist [C] |
| Words the big sky makes needless | about 150 [G] | Laurie chooses which |
| Recompress the zip harder (zopfli) | 200 to 400 [G, from `IDEAS_FUN`] | Needs an install on Beefer: her yes first |

Two "savings" from the first draft do not hold. Showing 30 stars instead of 70 saves no bytes: the count is one number [C]. And `styles.xml` is not unused: it holds the sentence the Home helper shows in settings [C].

## 7. Housekeeping the forums note raised (not slices)

- **Home trigger.** Read FireFrame's page and see what broadcast it names. If it is real on our stick, listening for it beside the window event could explain or cure the 02:10 fault of 4 Dec, when the stock home's "unavailable" page may have been a different window. Unmeasured; perhaps 200 bytes [G].
- **After any stick update:** check the "install unknown apps" list still fills.
- **Debloat:** the helper found no safe list for Fire OS 8 and nothing on the remote's Bluetooth package. That package stays untouched.

## 8. What I would refuse even at 42 KB

- Any library, image, audio file, font or shader.
- A third internet request. Swimming spots would replace the river, her choice, never join it.
- Anything that moves with nobody there: drifting cloud, breathing, flocking, an idle twinkle.
- Streaks, counters, rewards, countdowns or locks around going outside.
- A moon shadow. We do not work out the moon's height, so we do not fake it.
- A drawn river and reeds, for now: both were in the first draft, and both repeat what the cast and the words already do.
- Spending to the ceiling.

## 9. Open questions for Laurie

1. **Bright days?** May the field go pale by day, or does the telly stay dark for the children's eyes?
2. **The disc:** how big, and may it pass behind the tiles?
3. **The nudge:** welcome as a nudge, or wanted only as mood?
4. **Turn the day:** a toy worth 250 bytes, or cut?
5. **Each child's place:** what is it, for each of them?
