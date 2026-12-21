# 009: in tune with nature, simple but bold

*6 Dec 2026. A proposal by the code instance. Nothing here is built, measured on the stick, or agreed. Laurie accepts, changes or cuts every part.*

Tags on numbers: **[M]** measured by me today (I ran it). **[N]** from the research notes in `research-2026-12-06/` (unchecked drafts). **[G]** a guess, with reasoning.

Notes used: `giants-shoulders.md`, `go-outside-nudge.md`, `alexa-voice-remote-pro.md`, `forums.md`. All four arrived. I took ideas and only repeat a fact where I can see its link.

## 1. The idea

The sky stops being a strip and becomes the screen. **Bigger:** one flat sun or moon disc, about a fifth of the screen's height (a guess to judge at ten feet), and shadows that fall from the sun. **Fewer:** three colours per time of day, 30 stars instead of 70, fewer words where a shape already says it (the weather's age stays: law 7). The code never knows the date. It only reads the sun's height, which `Sky.java` already works out, and everything else falls out of that:

- **Dawn** (sun between -6 and 10 degrees): warm grey field, the disc low on the left, long shadows falling right.
- **Noon:** palest field, disc high, shadows a few pixels under each tile.
- **Dusk:** amber then blue, disc low on the right, shadows long to the left.
- **Night:** today's dark field, moon at its true phase, no shadows (we do not compute the moon's height, so we do not fake it).
- **Rain or heavy cloud** (cloud over about 0.6, a guess): field one step greyer, disc hidden, no shadows. No sun, no shadow.
- **Full moon:** the moon disc drawn at full size, stars halved by glare, the existing glance on coming back.
- **Midwinter:** the sun only reaches about 15 degrees at the sofa's latitude [G: 90 - 51.45 - 23.44, worked by hand]. The field never reaches full day and the shadows stay long. No special code.
- **Midsummer:** the sun reaches about 62 degrees and, at midnight, sits about 15 degrees below the horizon [G, same sum]. Noon is short-shadowed; the night is deep blue, never black.

Still true: shapes rigid, no squash, one mover, zero drawings at rest bar the minute tick.

## 2. Byte budget

Ceiling 43,008 bytes (Laurie, 6 Dec). Today 19,763 [M], so room is 23,245 [M, by subtraction].

**Where today's 19,763 goes** (`unzip -lv` and a read of the zip tail, 6 Dec):

| Part | Bytes | Can it shrink? |
|---|---|---|
| classes.dex, compressed (26,988 raw) | 16,326 [M] | yes, this is the lever |
| AndroidManifest.xml, compressed | 1,169 [M] | a little |
| resources.arsc (stored) | 800 [M] | barely |
| res/xml/home_service.xml | 318 [M] | no |
| v2 signature block | 634 [M] | no |
| zip directory and end record | 298 [M] | no |
| local headers and alignment (what is left) | 218 [M, by subtraction] | no |

Fixed overhead that cannot shrink: 1,150 (signature, directory, headers) plus the manifest and the service file, so about 2,640 in all [M]; with the 800-byte resource table, 3,437. The other 16,326 is code.

**The dex is one file, so per-class numbers are estimates.** I shared the 16,326 by compiled class size before R8 (46,267 bytes of `.class` files [M]): GridView with its three inner classes about 10,900, Weather about 2,400, Sky 900, Sound 600, Apps 500, MainActivity 470, HomeService 450, Theme 230 [G]. GridView is two thirds of the app.

**The plan** (all new bytes are guesses; yardstick: spec 008 measured sound 692, eyes 388, sky 404, weather 408, river 612, The Land 156):

| Use | Bytes |
|---|---|
| Slices 1 to 8 below, summed | about 4,400 [G] |
| Cushion if my guesses are half what they should be (double) | 4,400 [G] |
| Savings from section 4, if all work | about -1,000 [G] |
| **Reserve, never touched without a new yes** | **at least 14,400** (floor Laurie asked for: 6,000) |
| Predicted APK after all eight | about 24,200; worst case about 28,600 [G] |

Holding the rest is deliberate. Spec 007 already names an APK shelf (200 to 400 [N, from spec 007]) and spec 009's old "last played" idea in `IDEAS_FUN` waits for room. The ceiling is not a target. RAM matters more than bytes: sound cost 1.5 MB PSS on the virtual telly [M, spec 008] and the stick's budget is under 24 MB. Every slice that adds sound or buffers is measured on the stick before the next.

## 3. Build order (ranked, one evening each)

### Slice 1: The big sky and the shadows. **BUILD THIS FIRST.**

Why first: it changes what the sofa sees on every return, from data we already have, with no new input, network, sound or RAM. And later slices (seasons, river, a place per child) draw on this sky, so they are cheaper after it.

- **Sees:** the big disc, a three-colour field by sun height, a flat offset shadow under each tile and each seated character. Hears: nothing.
- **Starts:** coming on screen and the minute tick (both exist). **Ends still:** it is a drawing. No animation at all.
- **Giant:** procedural shapes from a formula, not stored data (Inigo Quilez; [iquilezles.org/demoscene](https://iquilezles.org/demoscene) [N, primary]); one shape per character, as in Thomas Was Alone ([Wikipedia](https://en.wikipedia.org/wiki/Thomas_Was_Alone) [N, second-hand]).
- **Bytes:** about 900 [G]. Three colour constants and a blend on sun height (about 150), the existing moon/sun drawing at a bigger radius (about 100), one `drawRect` per tile for shadows (about 200), the cloud rule (about 60), the rest removing the 40 stars and some text.
- **Drawings added:** 0 at rest; 0 extra per key.
- **Laurie decides:** does the field go bright by day at all? `THEME_FOLLOWS_SUN` is off today and I do not know why. Also how big the disc is, and whether it may sit behind the tiles (contrast against 7:1 must hold).

### Slice 2: The voice of the place

- **Sees:** nothing new. **Hears:** each person's note as a plucked string, not a sine; a soft hiss on coming back in rain; a two-note rise or fall the first time the launcher appears after sunrise or sunset.
- **Starts:** a key press, or coming back. **Ends still:** each sound is a short buffer, 0.5 s at most.
- **Giant:** Karplus-Strong plucked string, 1983 ([Ben Lynn](https://theory.stanford.edu/~blynn/sound/karplusstrong.html) [N, primary]); bytebeat for formulas to try ([arXiv 1112.1368](https://ar5iv.labs.arxiv.org/html/1112.1368) [N, primary]). The note says filtered noise for rain has no source yet: I would try it by ear.
- **Bytes:** about 500 [G]. A delay-line loop is about a dozen lines against the sine loop already there.
- **Drawings:** 0. **RAM risk:** more buffers; render once, keep short, measure on the stick.
- **Laurie decides:** by ear, as she did with sound set A. Pluck or keep the sine? She keeps the old set if it is lost.

### Slice 3: The year and the moon

- **Sees:** the accent colour turns with the season (four values); below 0 degrees Celsius the horizon is dotted (frost); on the new moon the stars are all bright; on the strip a small tick where the sun's highest height of the day sits.
- **Starts:** the minute tick. **Ends still:** drawing only.
- **Giant:** the sun and moon formulas already in `Sky.java` (USNO low-accuracy sun, [aa.usno.navy.mil](https://aa.usno.navy.mil/faq/sun_approx) [N, primary]). The note says the mean-month moon can drift about a day [N]. Say so in the spec, not on screen.
- **Bytes:** about 400 [G]. IDEAS_FUN items 8 and 12 were guessed at 30 and 40 [N, from IDEAS_FUN]; the day-of-year is already worked out inside `Sky.update`.
- **Drawings:** 0 added.
- **Laurie decides:** the four season colours. Mine would be wrong.

### Slice 4: The river, drawn

- **Sees:** the river line gets a wobbling flat line along the strip's foot, length for hours since the last spill. The words and their age stay. When it is spilling the line is dotted and grey, never red (for children).
- **Starts:** coming on screen. **Ends still:** drawing only.
- **Giant:** value noise from a hash, two octaves at most ([IQ fBm](https://iquilezles.org/articles/fbm) [N, primary]); the same helper can place stars. Draw, then sleep: e-ink weather gadgets ([Hackaday](https://hackaday.com/2021/03/02/wireless-low-power-e-ink-weather-gadget) [N, second-hand]).
- **Bytes:** about 450 [G]. The note guessed 150 to 300 for noise [N]; the rest is a few line segments.
- **Drawings:** 0 added. **Honesty:** it is the overflow status, not the water. No new request.
- **Laurie decides:** whether a drawn river is wanted at all. A line that says "spill" in a child's mind may read as "dirty".

### Slice 5: The kind nudge (sun glance, dusk half-lid)

- **Sees:** coming back in daylight with fresh, dry weather, the nearest pair of eyes goes up to the disc, holds, and returns. After sunset all four lids rest half down and stay.
- **Starts:** coming back. **Ends still:** glance under 900 ms [N]; half-lid is a held pose, drawn once.
- **Giant:** calm technology, peripheral attention (Weiser and Brown, 1995, [Wikipedia summary](https://en.wikipedia.org/wiki/Calm_technology) [N, second-hand]). The note's reading of a University of Washington study is that warnings from a parent can make a screen cut-off harder and natural endings help ([UW News, 2016](https://www.washington.edu/news/2016/05/05/two-minute-warnings-make-kids-screen-time-tantrums-worse/) [N, press release; ages 1 to 5, ours are 5 to 10]). So: no countdown, no text, no lock.
- **Bytes:** about 200 [G]. The weather and full-moon glances reuse the same code (full-moon glance 8 to 31 drawings [M, spec 008]).
- **Drawings:** about 8 to 31 [M, from the full-moon glance, a guess for this one].
- **Laurie decides:** whether this is a nudge she wants, or pure mood. The note recommends the half-lid first [N].

### Slice 6: A place for each child

- **Sees:** on a child's shelf and the login screen, one small ground shape in their colour: a hill, a pond, a tree (my guess at the three; Laurie chooses). The cast's colours and shapes already exist.
- **Starts:** choosing a person. **Ends still:** drawing only. No counts, no streaks.
- **Giant:** Munari's circle, square and triangle ([TPL](https://tpl.ca/blogs/post/no-fairies-no-witches-the-revolutionary-childrens-books-of-bruno-munari/) [N, second-hand]); Dick Bruna's few flat colours ([Books for Keeps](https://booksforkeeps.co.uk/article/dick-bruna/) [N, second-hand]).
- **Bytes:** about 1,000 [G], about 250 each for four new shapes. The Land reused old shapes for 156 [M]; new ones cost more.
- **Drawings:** 0 added.
- **Laurie decides:** what each child's place is. She draws them; I only build them.

### Slice 7: Presses become a tune

- **Hears:** quick presses climb a five-note scale and a pause drops it, so any rhythm sounds kind. Hold OK on a person and their eyes go wide until you let go (IDEAS_FUN item 9, about 80 [G]).
- **Starts:** the remote's keys, hold length and rhythm, the only body signal it gives [N, IDEAS.md]. **Ends still:** a pause longer than a second.
- **Giant:** Eno and Chilvers' Bloom, where a touch sets off phrases and the machine stops ([Wikipedia](https://en.wikipedia.org/wiki/Bloom_(software)) [N, second-hand]); principle only.
- **Bytes:** about 350 [G]. One timestamp, one index, a note table beside `NOTE`.
- **Drawings:** 6 a move as today [M]; nothing new.
- **Laurie decides:** which scale. The wrong one sounds sad.

### Slice 8: Reeds on the Land (cut this first)

- **Sees:** a few reeds at the shelf's foot, grown once from rewrite rules, one sway on a gust.
- **Starts:** coming back in wind. **Ends still:** the gust is 1.5 s [M, spec 008].
- **Giant:** L-systems ([Algorithmic Beauty of Plants](https://algorithmicbotany.org/papers/lsfp.pdf) [N, primary]).
- **Bytes:** about 600 [G]; the note guessed 250 to 500 for a tree [N]. **Drawings:** about 33 on a gust [M, rain; a guess here].
- **Laurie decides:** whether she wants plants at all. They duplicate the cast's job.

## 4. Savings first (so new work costs less)

All guesses, none tried. Do step 0 before anything else.

0. **Measure per-class dex size** with Android's `apkanalyzer dex packages` or `dexdump`, if installed. It turns every per-class guess above into a number. Free.
1. **Fold the three GridView inner classes into one** (545 + 1,863 + 796 bytes before R8 [M]): about 250 [G].
2. **One shared hash for stars and noise**, and 30 stars not 70: about 100 [G].
3. **Zopfli on the zip:** 200 to 400 [G, `IDEAS_FUN`]; needs an install on Beefer, so Laurie's yes first.
4. **Drop `styles.xml` (177 bytes) if unused:** about 50 to 100 [G]. The manifest does not reference it [M].
5. **Trim the manifest** (versionName, the second `queries` intent if the first covers it): about 100 [G]. Test that every app still lists.
6. **Text deleted by the sky:** the line of words and footer parts that a picture now says: about 150 [G].

Expected, if all hold: about 1,000 [G]. ApkGolf found that code, not resources, is the lever: `classes.dex` about 74% of a normal app [N, second-hand].

## 5. What I would refuse even with 42 KB

- **Any library, image, audio file, shader, font or full-screen gradient.** Rules, and a full-screen shader is default-no on this GPU.
- **A third internet request** (swimming-spot water quality, tides, pollen, air). The cap is two. If she wants bathing water, it replaces the river, her choice.
- **Anything that moves with nobody there:** drifting clouds, breathing, boids, an idle twinkle. Zero frames at rest.
- **Streaks, counters, rewards or time limits for going outside, and any lock.** The research is mixed on warnings [N] and the nudge must stay a glance.
- **A fake moon shadow.** We have no moon height. Better honest and empty.
- **Buying the Alexa Voice Remote Pro for motion.** The note found nothing showing its motion sensor reaches apps, and no one has published key codes for its two buttons [N]. The Home, Menu and Voice keys are reported unreachable by apps ([forums.md](research-2026-12-06/forums.md), snippets only [N]). Test only a remote she already owns.
- **Spending to the ceiling.** 14,000 or more unspent is a fine result.

## 6. Open questions for Laurie

1. **Bright days?** May the field go pale by day, or must the telly stay dark all day for the children's eyes? (Slice 1.)
2. **How big is the disc,** and may it sit behind the tiles? I can build three sizes to judge from the sofa.
3. **Is the go-outside glance welcome,** or is mood enough? (Slice 5.)
4. **What is each child's place?** A hill, a pond, a tree, or something else. (Slice 6.)
5. **Drawn river or words only?** And if the swimming spots matter, should they replace the river?

*One thing I could not settle:* `forums.md` says BozosCorp's device page lists the AFTKM as a 2023 second-generation stick [N, snippet only]. Our notes say first-generation, 32-bit. Read the label on the back before anyone relies on either.
