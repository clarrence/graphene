# Giants and shoulders: techniques for a tiny, nature-based, calm launcher

Research note, 6 Dec 2026. Scope: borrowable ideas for gra-phene's look, motion and sound, within the 42 KB ceiling (about 20 KB now). Method: 16 standard web searches. Nothing here is built or measured on the stick.

Key for every row:
- **Source type:** P = primary (the author's own page, code or paper), S = second-hand (a summary, wiki or article about it).
- **Bytes:** every byte figure is a **guess** for compiled Java, not a measurement.
- **Stillness:** can it end in stillness (draw once, or move for about 1 s after a key press, then stop)?

## Ten best things to borrow

| # | Technique | Who it comes from | Guessed bytes (guess) | Why it suits this launcher | Ends in stillness? | Source type |
|---|---|---|---|---|---|---|
| 1 | Procedural shapes from a formula, not stored data: the whole picture is a short expression evaluated per pixel or per shape | Inigo Quilez; the 4k demoscene generally | 200–600 for a helper | Four characters and a sun can be a handful of parametric shapes. Matches "procedural, no image files" | Yes: draw once, then stop | P (IQ site), S (summaries) |
| 2 | Seeded hash for stars: the same star field from a small integer hash, no stored list | Demoscene and shader practice (IQ's hash work) | 60–120 | Stars stay the same every run and cost almost no code | Yes: static | S |
| 3 | Sun and moon on their real arcs from the date and time (low-accuracy formula) | US Naval Observatory simple algorithm; NOAA low-accuracy equations | 150–300 for sun; 300–600 for moon phase (the phase needs Meeus-style corrections) | Gives honest arcs without a network call. Accuracy about 1 arcminute near 2000 (USNO claim) | Yes: recompute once a minute at most | P (USNO FAQ), S (Wikipedia, NOAA) |
| 4 | Plucked string (Karplus-Strong) for the chime sounds | Karplus and Strong, 1983; Ben Lynn's write-up | 80–150 | A buffer, a random fill and an average: very few bytes, and it sounds like wood and water, not a synth | Yes: the sound stops by itself | P (Lynn page), S (Wikipedia) |
| 5 | Bytebeat: one formula over a time counter gives a whole sound | Viznut (Ville-Matias Heikkilä), 2011 | 40–120 per formula | Lets the wind and river sound be a tiny integer formula, rendered once into a buffer at start-up | Yes: a buffer plays, then stops | P (arXiv 1112.1368 is the academic study; Viznut's blog is primary), S (summaries) |
| 6 | Rigid-shape and one-mover discipline from the TTGI and Thomas Was Alone pattern: rectangles with character, one thing moves at a time | Mike Bithell (Thomas Was Alone); Laurie's own TTGI rules | 0 (a rule, not code) | Matches the "shapes never squash, eyes act" brief | Yes by design | S (Wikipedia, interview summary) |
| 7 | Integer-scaled pixel art and a fixed pixel grid for icons (a 32 x 32 grid, black and white, no antialiasing) | Susan Kare, original Macintosh icons | 0 to 300 for a bitmap, but the rule is free | Keeps the telly's 26 px minimum and crisp lines at 1080p | Yes: static | S (MindStudio, Smithsonian, Stanford interview) |
| 8 | Value noise and fBm for cloud, river or wind shapes, with octaves in powers of two | Inigo Quilez (fBm and value-noise articles) | 150–300 | A few lines of hash plus lerp give organic edges. Use it only for the river line | Yes: compute once, draw once | P (IQ articles, MIT-licensed code), S (Book of Shaders) |
| 9 | L-system tree or branch, grown once at start-up and drawn as a bitmap or path | Lindenmayer (1968); Prusinkiewicz and Lindenmayer, *The Algorithmic Beauty of Plants* | 250–500 | A tree or a reed as a few rewrite rules. The result is static, so the cost at rest is zero | Yes: grown at load, not animated | P (Algorithmic Botany book, free), S (lecture notes) |
| 10 | Tiny APK discipline: manifest-only or near-empty resources, no `resources.arsc` if you can avoid it, resource optimisation on | ApkGolf (Fractalwrench); Jake Wharton's resource optimisation write-up; Android developer docs | 0 to 700 saved (the arsc of a minimal app was about 680 B in Wharton's test) | Each saved byte counts against the 20 KB now and the 42 KB ceiling | Not applicable | P (ApkGolf repo, Android docs), S (Wharton blog) |

Notes on the table:
- Rows 1, 2 and 8 are one family: procedural shapes plus a hash. Build one shared hash helper and reuse it for stars, river and noise.
- Row 5 is the most sound-per-byte idea, but bytebeat output is harsh by default. Use it only with a low-pass filter or gentle formulas. Laurie picked the soft sound set by ear already, so treat bytebeat as a source of *formulas to try*, not a replacement.
- Row 6 is a design rule with zero code cost. It is the most useful row for the look.

## 1. Size-coding culture

### Demoscene 4k and 64k intros (Inigo Quilez, Farbrausch)
- **Inigo Quilez (IQ):** says he has made about 60 demoscene productions since 1998, mostly realtime and procedural. His 2009 PC 4k intro *Elevated* won the Breakpoint 4k compo; he describes it as "a huge formula that the computer evaluates" that encodes shapes, textures, colours and rhythms. [P: iquilezles.org/demoscene](https://iquilezles.org/demoscene); [S: summary of Breakpoint 2009](https://widerscreen.fi/?p=1503). His 2008 talk *Making graphics in 4 kilobytes* is on his site with C source. [P: iquilezles.org/articles/nvscene2008](https://iquilezles.org/articles/nvscene2008)
- **Core trick (carries over):** no bitmap is stored; the content is a formula, and size is spent on the formula. This carries over to Java Canvas as "draw shapes from parameters", with no shader needed.
- **Farbrausch, .kkrieger (2004):** a 96 KB first-person shooter from .theprodukkt (a Farbrausch offshoot), made with the .werkkzeug node editor, with procedural textures and a custom MIDI software synth. [S: Wikipedia](https://en.wikipedia.org/wiki/.kkrieger); [S: GitHub blog, ten years of Farbrausch](https://github.blog/news-insights/the-library/ten-years-of-farbrausch-productions-on-github). Core trick: operator graphs, not assets. Carries over in principle; the graph editor itself is far too big for us.
- **Research gap:** I did not find an article explaining the internal encodings of IQ's *Elevated* or .kkrieger's texture graphs. The source code is in the fr_public repository [S: GitHub].

### 256-byte intros, PICO-8 and TIC-80 tweetcarts
- **Not searched in depth.** I ran out of search budget. The known pattern (a tiny cartridge with a fixed palette and grid) is the same idea as Kare's grid, so treat row 7 as the stand-in. Needs a follow-up search before anyone cites these.

### Dwitter (140-character canvas sketches)
- **Format (S):** a challenge to make animated visuals in 140 characters of JavaScript on a canvas, with short aliases for maths functions; the frame function is called 60 times a second. [P: dwitter.net/about](https://dwitter.net/about); [S: Ben Coveney's overview](https://bencoveney.github.io/posts/dwitter.html). Some of the 1920x1080 canvas detail is second-hand, so treat it as medium confidence.
- **Core trick:** a frame function plus a time variable gives motion from maths, with no state. The whole piece is one formula.
- **Carries over?** Partly. The idea (state-free drawing from time) carries over; the animation loop does not, because our launcher must draw nothing at rest. Use the formula idea for the sun arc, not the 60 fps loop.

### js13k (13 KB JavaScript games)
- **Format (S):** browser games at most 13 KB zipped, per the contest rules. [S: Mozilla Hacks](https://hacks.mozilla.org/2016/08/js13kgames-code-golf-for-game-devs/); [S: GitHub blog winners](https://github.blog/open-source/gaming/js13k-2023-winners/).
- **Useful detail (S):** one winner draws basic 2D shapes on a canvas, then post-processes them; the articles warn that audio can inflate size quickly.
- **Carries over?** The culture of "measure the zipped size" carries over directly. Our build already does this.

## 2. Tiny Android APKs

- **Smallest APK (S/P):** the ApkGolf project holds a record for the smallest APK, reported at 678 bytes. It shows the APK can be installable with almost no resources. [P: github.com/fractalwrench/ApkGolf](https://github.com/fractalwrench/ApkGolf); blog post in the same repo.
- **Required files (P):** only `AndroidManifest.xml` is mandatory; `resources.arsc` can be left out if there are no compiled resources. [P: developer.android.com, reduce APK size](https://developer.android.com/topic/performance/reduce-apk-size)
- **Measured example (S):** in Jake Wharton's minimal APK with one layout, the `resources.arsc` entry was about 682 B before optimisation and 674 B after, with resource optimisation enabled (`android.enableResourceOptimizations=true`). [S: Jake Wharton](https://jakewharton.com/smaller-apks-with-resource-optimization/)
- **Typical breakdown (S):** in ApkGolf's measurement of a normal app, `resources.arsc` was about 4% and `classes.dex` about 74%. So code is the lever, not resources. [S: ApkGolf blog]
- **Our APK:** about 20 KB now. The fixed overhead (manifest, signature, zip directory) is probably a few KB. That is a guess; I have not measured it. Measure before choosing a plan.
- **Signature size, zopfli, recompression:** not resolved by my searches. The `sign_v2.py` route already removes padding. No source found on zopfli gains for a signed APK; treat as unknown.

## 3. Nature from numbers

- **Sun position (P/S):** the USNO FAQ gives a short algorithm for the Sun's coordinates to about 1 arcminute, within two centuries of 2000. [P: aa.usno.navy.mil/faq/sun_approx](https://aa.usno.navy.mil/faq/sun_approx). The NOAA low-accuracy equations are a PDF [P: gml.noaa.gov/grad/solcalc/solareqns.PDF](https://gml.noaa.gov/grad/solcalc/solareqns.PDF). Wikipedia notes that a plain sine approximation can be off by up to about 0.26 degrees [S: Wikipedia, Position of the Sun]. Guess: 150–300 bytes. Stillness: yes (compute on minute tick).
- **Moon phase (P/S):** the synodic month is about 29.530588 days; real months vary from about 29.26 to 29.80 days, so a mean count can drift by about a day. [S: NASA-derived source]. Meeus, *Astronomical Algorithms*, chapter 49, has the full phase method. [P: book]. I did not find the simple formula in the results. From memory only, unverified: a reference new moon around 6 Jan 2000 plus 29.530588861 days per lunation; check Meeus before use. Guess: 300–600 bytes with corrections, 60–100 without. Honest choice: the mean-month version is good enough for a child's moon disc, and the drift should be stated, not hidden.
- **Tides, sunrise colour, seasons from the date:** not searched. Seasons from the date follow from the same Sun formula (declination), so no extra work is needed. Tides and sunrise colour: no source found.
- **Star field from a seeded hash:** the technique is from the shader and demoscene world (IQ's hash work). Guess: 60–120 bytes. Stillness: yes.
- **Perlin and value noise in a few lines (P):** IQ's *morenoise* and *fbm* articles, with MIT-licensed code. [P: iquilezles.org/articles/morenoise](https://iquilezles.org/articles/morenoise); [P: iquilezles.org/articles/fbm](https://iquilezles.org/articles/fbm). Guess: 150–300 bytes. Keep to two octaves. Note: IQ says fBm frequencies in multiples of two need very few iterations.
- **L-systems and space colonisation (P/S):** Lindenmayer (1968); the free book *The Algorithmic Beauty of Plants*. [P: algorithmicbotany.org/papers/lsfp.pdf](https://algorithmicbotany.org/papers/lsfp.pdf). Space colonisation: Runions et al. (2007), attraction points that are removed when a branch reaches them; the method ignores other botany. [S: summary via arXiv 2204.03237](https://arxiv.org/pdf/2204.03237). Guess for an L-system: 250–500 bytes. Stillness: yes, grow once.
- **Boids:** not searched. Verdict by the brief: boids move continuously, so they break the stillness rule unless they run only for about 1 s after a key press. Treat as "maybe, later".
- **Reaction-diffusion:** not searched. Verdict on weight: a grid simulation every frame is too heavy for a 32-bit stick with a processor-only Canvas. Do not use it. Note: this is my judgement, not a measured result.
- **Wind fields and seasons:** wind as a noise field sampled by time is the same as row 8. Guess: small, reuses the noise helper.

## 4. Sound from numbers

- **Karplus-Strong plucked string (P/S):** a delay buffer filled with noise, read out and averaged; the averaging is a low-pass filter that makes the string die away. Published 1983 by Karplus and Strong. [P: Ben Lynn, theory.stanford.edu/~blynn/sound/karplusstrong.html](https://theory.stanford.edu/~blynn/sound/karplusstrong.html); [P: Julius O. Smith, CCRMA](https://ccrma.stanford.edu/~jos//pasp//Karplus_Strong_Algorithm.html). Guess: 80–150 bytes. Fits. Stillness: yes; the sound ends by itself. Render to a short buffer at start-up, play on a key press.
- **Bytebeat (P/S):** one integer expression over `t` gives a sound; Viznut started it in September 2011. Research paper: arXiv 1112.1368 (71 formulas as of October 2011). [P: arxiv.org/abs/1112.1368 (ar5iv copy)](https://ar5iv.labs.arxiv.org/html/1112.1368); [S: summary and formula examples](https://blog.toplap.org/2020/02/17/bytebeat-floatbeat-rampcode/). Guess: 40–120 bytes per formula. Caveat: formulas are harsh; filter them. Stillness: yes, if rendered once and played for a bounded length.
- **FM bells, birdsong, filtered noise for wind and rain:** not searched. From general knowledge, an FM bell is two sine oscillators (about 60–100 bytes, guess); filtered noise is a few lines (guess 40–80). Need a source before citing.
- **Brian Eno, Bloom (P/S):** a generative iOS app by Eno and Peter Chilvers (2008). Touch produces tones; if left alone it makes its own music, and the engine never exactly repeats. [S: Wikipedia, Bloom (software)](https://en.wikipedia.org/wiki/Bloom_(software)); [P: App Store page](https://apps.apple.com/app/id292792586). Carries over as a principle: the key press sets off a short phrase, and the machine then stops. Not as code.
- **Oblique Strategies, ambient principle:** not found in my searches.

Which fit a few hundred bytes with AudioTrack: Karplus-Strong (yes), one bytebeat formula (yes), sine bells (yes), filtered noise (yes). Full generative music systems (no).

## 5. Bold, simple visual languages

One line each on the principle to borrow:
- **Thomas Was Alone (Mike Bithell):** rectangles with a personality; the shape is the character, and a narrator gives warmth to a cold look. [S: Wikipedia](https://en.wikipedia.org/wiki/Thomas_Was_Alone); [S: developer interview summary via WhatCulture](https://whatculture.com/gaming/thomas-was-alone-developer-interview-exclusive). Borrow: rigid shape + the voice carries the feeling.
- **Dick Bruna (Miffy):** cut out simple shapes in primary colours; drop detail so small hands can read it. [S: Books for Keeps](https://booksforkeeps.co.uk/article/dick-bruna/); [S: Operacity exhibition](https://operacity.jp/ag/exh190/e/exh02.php). Borrow: a fixed format and a few flat colours.
- **Bruno Munari:** children's books built from circle, square and triangle studies; play as the point. [S: Toronto Public Library blog on Munari's books](https://tpl.ca/blogs/post/no-fairies-no-witches-the-revolutionary-childrens-books-of-bruno-munari/); [S: Artnet](https://news.artnet.com/art-world/bruno-munari-picasso-childrens-books-316667). Borrow: the four shapes as the grammar of the cast.
- **Susan Kare (Macintosh icons):** a 32 x 32 pixel grid (one source says 16 x 16 as well), black and white, no antialiasing; text letterforms only vertical, horizontal or 45 degrees. [P-ish: Stanford interview](https://web.stanford.edu/dept/SUL/sites/mac/primary/interviews/kare/mac.html); [S: Smithsonian](https://www.smithsonianmag.com/innovation/how-susan-kare-designed-user-friendly-icons-for-first-macintosh-180973286/). Borrow: the grid rule for the tile marks, which suits the integer-scaling rule in the handover.
- **Saul Bass, Paul Rand, Otl Aicher (pictograms), Bauhaus teaching exercises:** not searched. Not sourced here; treat as ideas to look up next.

## 6. Hobbyist projects for a calmer telly or home screen

- **E-ink weather dashboards (S):** many DIY builds wake, fetch a forecast, redraw and sleep; the main weakness is slow refresh. The stick cannot use e-ink, but the pattern of "draw, then sleep" matches our zero-frames rule. [S: Hackaday, low-power e-ink weather gadget](https://hackaday.com/2021/03/02/wireless-low-power-e-ink-weather-gadget); [S: Hackster, e-paper dashboard](https://www.hackster.io/rsappia/e-paper-dashboard-where-sport-ai-and-epaper-meet-10c0f0).
- **Calm, glanceable tech (S):** a cyclist's e-ink display author finds most weather apps slow; the aim is ambient information, not active checking. Same source as above.
- **"Slow" interfaces:** no specific source found in this search. Gap.

## What I could not find (gaps)

- PICO-8, TIC-80 and 256-byte intro write-ups: not searched.
- Saul Bass, Paul Rand, Otl Aicher, Bauhaus exercises: not searched.
- Oblique Strategies and Eno's ambient principle: not found.
- Tides, sunrise colour, boids, reaction-diffusion: not searched, or no usable source.
- Birdsong synthesis, FM bell code, filtered noise recipes: not searched.
- Smallest-APK signature size, zopfli on signed APKs: not resolved. ApkGolf's `resources.arsc` size was not stated.
- Exact Meeus moon-phase constants: from memory only, marked unverified.
- Bytes: all figures are guesses. None measured on the stick.

## Sources

- [IQ demoscene page](https://iquilezles.org/demoscene)
- [IQ, Making graphics in 4 kilobytes (2008)](https://iquilezles.org/articles/nvscene2008)
- [IQ, morenoise (value noise derivatives)](https://iquilezles.org/articles/morenoise)
- [IQ, fBm](https://iquilezles.org/articles/fbm)
- [Summary of Elevated, Breakpoint 2009](https://widerscreen.fi/?p=1503)
- [Wikipedia, .kkrieger](https://en.wikipedia.org/wiki/.kkrieger)
- [GitHub blog, ten years of Farbrausch](https://github.blog/news-insights/the-library/ten-years-of-farbrausch-productions-on-github)
- [Dwitter, about](https://dwitter.net/about)
- [Ben Coveney, Dwitter overview](https://bencoveney.github.io/posts/dwitter.html)
- [Mozilla Hacks, js13kGames](https://hacks.mozilla.org/2016/08/js13kgames-code-golf-for-game-devs/)
- [GitHub blog, js13k 2023 winners](https://github.blog/open-source/gaming/js13k-2023-winners/)
- [ApkGolf repository](https://github.com/fractalwrench/ApkGolf)
- [Android docs, reduce APK size](https://developer.android.com/topic/performance/reduce-apk-size)
- [Jake Wharton, smaller APKs with resource optimisation](https://jakewharton.com/smaller-apks-with-resource-optimization/)
- [USNO, simple sun algorithm FAQ](https://aa.usno.navy.mil/faq/sun_approx)
- [NOAA, solar equations PDF](https://gml.noaa.gov/grad/solcalc/solareqns.PDF)
- [Wikipedia, Position of the Sun](https://www.wikipedia.org/wiki/Solar_declination)
- [Algorithmic Beauty of Plants (free book PDF)](https://algorithmicbotany.org/papers/lsfp.pdf)
- [Runions et al. space colonisation, via arXiv 2204.03237](https://arxiv.org/pdf/2204.03237)
- [UMD lecture notes, L-systems](https://www.cs.umd.edu/class/fall2018/cmsc425/Lects/lect13-L-systems.pdf)
- [Ben Lynn, Karplus-Strong](https://theory.stanford.edu/~blynn/sound/karplusstrong.html)
- [Julius O. Smith, CCRMA, Karplus-Strong](https://ccrma.stanford.edu/~jos//pasp//Karplus_Strong_Algorithm.html)
- [Wikipedia, Karplus-Strong string synthesis](https://www.wikipedia.org/wiki/Karplus-Strong_string_synthesis)
- [arXiv 1112.1368, bytebeat study (ar5iv copy)](https://ar5iv.labs.arxiv.org/html/1112.1368)
- [TOPLAP, Bytebeat, Floatbeat, Rampcode](https://blog.toplap.org/2020/02/17/bytebeat-floatbeat-rampcode/)
- [Wikipedia, Bloom (software)](https://en.wikipedia.org/wiki/Bloom_(software))
- [Wikipedia, Thomas Was Alone](https://en.wikipedia.org/wiki/Thomas_Was_Alone)
- [WhatCulture, Thomas Was Alone developer interview](https://whatculture.com/gaming/thomas-was-alone-developer-interview-exclusive)
- [Books for Keeps, Dick Bruna](https://booksforkeeps.co.uk/article/dick-bruna/)
- [Operacity, Dick Bruna exhibition](https://operacity.jp/ag/exh190/e/exh02.php)
- [TPL, Bruno Munari's children's books](https://tpl.ca/blogs/post/no-fairies-no-witches-the-revolutionary-childrens-books-of-bruno-munari/)
- [Artnet, Bruno Munari](https://news.artnet.com/art-world/bruno-munari-picasso-childrens-books-316667)
- [Stanford, Susan Kare interview](https://web.stanford.edu/dept/SUL/sites/mac/primary/interviews/kare/mac.html)
- [Smithsonian, Susan Kare's icons](https://www.smithsonianmag.com/innovation/how-susan-kare-designed-user-friendly-icons-for-first-macintosh-180973286/)
- [MindStudio, Susan Kare's original Mac icons](https://www.mindstudio.ai/blog/susan-kare-original-mac-icon-design/)
- [Hackaday, low-power e-ink weather gadget](https://hackaday.com/2021/03/02/wireless-low-power-e-ink-weather-gadget)
- [Hackster, e-paper dashboard](https://www.hackster.io/rsappia/e-paper-dashboard-where-sport-ai-and-epaper-meet-10c0f0)
