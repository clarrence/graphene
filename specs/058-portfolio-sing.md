# 058: making the portfolio sing

22 Dec 2026. Research only; nothing built, no code changed. Laurie's brief: "research interesting and lightweight ways to make this website portfolio really sing". Adds to spec 054.

Four helper agents read the web; the Shard's Qwen drafted the table (I rewrote its knob column). **[V]** = read at the link. **[U]** = unverified. **[E]** = my estimate. Nothing about Laurie was sent anywhere.

## 1. What the work says he cares about

- **Motion is the brand.** Rigid shapes, eyes that act, long stillness, one mover at a time, the hang at the top of a jump. (`memory/project_brand_is_motion.md`; CLAUDE.md amendments 3, 17)
- **Stillness is the default.** "At rest, zero frames"; effects last under a second, then stop. (`IDEAS.md`, "Graphene rule for effects")
- **Sound made from numbers, never samples.** In the launcher (`Sound.RECIPE`, amendment 39) and in Levellers (`places.py`, first line: "nothing is sampled").
- **The real sky.** Sun, moon, weather with its age shown; "a family's telly that knows what day it is outside"; light that moves slowly enough to "feel the weight of the planet". (`memory/project_graphene_mission.md`, `feedback_look_flat_people_soft_light.md`)
- **Honest devices.** Never fake "live"; draw the failure; print the data's age. (CLAUDE.md, law 6 and 7)
- **Lightness as pride.** A 13 KB launcher; cold chips. (amendments 9, 30)
- **Listening.** Field recordings every few years since 2010: Athens, Rome, Pembrokeshire, binaural, birds. Jam sessions with friends. Former foley editor and voice-over artist. (`specs/portfolio-trees/not-dropbox-folders.txt`; `LEVELLERS-SPEC-KIT.md`)
- **The commons and dissent.** Quaker; the Commons Bookshelf archive; folk tunes; "I own the parts." (CLAUDE.md lore; `memory/project_commons_bookshelf.md`; Levellers)
- **Small hidden moments.** Full-moon glance, frost line, "notice the bee". (`specs/IDEAS_FUN_2026-12-04.md`)
- **The work itself.** Music videos (Gengahr, Metallica, Paul Draper); about 70 corporate clients through one studio; a 2023 showreel. (`specs/portfolio-trees/project-library-work-*.txt`)
- **The last site was a template** (Mobirise, 2024): reel, two featured projects, "Motion Playground", three testimonials. (`clarrence.github.io/index.html`, `About.html`)

**My guesses:** he wants a place, not a brochure; "Play" was the page he liked best.

## 2. The Levellers project

**What it is.** A novel in progress, written by talking, heard back as a dramatised audiobook he edits by ear. After the AI industry falls, people calling themselves Levellers strip a Devon data centre and grow a garden in it. They call each other *friend*; nobody is in charge. It starts and ends at a loom with a missing beat: "that gap is where the book lives". (`LEVELLERS-SPEC-KIT.md`; `Levellers - handover to voice chat.md`)

**What exists.** A full read-back (v4, 21 Dec); a revised script; a Python sound engine; 30 folk tunes as note lists with copyright status; a browser "listening room" under 30 KB.

**How it sounds** (`source-v3/engine.py`, `places.py`, `score.py`): several Kokoro voices; a hall reverb built from decay times; an organ-pipe drone; a "speaking piano"; a spectral "weave" of frozen threads with gaps; PaulStretch, so each chapter's tune is also slowed to last the whole chapter; harp, recorder and crumhorn made from sums.

**Its ideas.** Enclosure: what was free is sold back. In tune = control; off the grid = commons (drones sit about 43 cents off). The missing third. Credit: whose hand did the work. Every line is marked as his words or the machine's, and research is tagged read / summarised / inferred.

**What could carry into the portfolio.**

1. **Tone:** say *friend*; say plainly what the page does.
2. **Sound:** tune the site's notes a little off the grid, in a scale with no third. Use the gap: silence as a beat.
3. **Credit:** every work page says who did what. The site says which parts a machine helped with.
4. **Subject:** the listening room is a strong piece for the sound-design shelf, **not yet**. It names real people, quotes a commercial record, and seven tunes are marked "Check" in `tunes/INDEX.md`. His call, later.

**The history, as far as the project uses it** (agent report; the big institutional sites blocked fetching, so confidence is medium):

- "Leveller" was an opponents' word, first seen November 1647. Rainsborough at Putney: "the poorest he that is in England hath a life to live, as the greatest he." ([1911 Britannica](https://en.wikisource.org/wiki/1911_Encyclop%C3%A6dia_Britannica/Levellers); [Clarke Papers text](https://press-pubs.uchicago.edu/founders/print_documents/v1ch15s1.html))
- The Diggers began on St George's Hill, Surrey, on 1 April 1649, called themselves True Levellers, and moved to Cobham. ([Wikipedia, pointer only](https://en.wikipedia.org/wiki/Gerrard_Winstanley)) The colony's end in 1650 is [U].
- **Soften in the script:** "the Digger who became a Friend". A Gerrard Winstanley is in Quaker burial records, 1676; most scholars accept it is him, but it is not proven. ([EBSCO](https://www.ebsco.com/research-starters/history/gerrard-winstanley))
- **Soften:** the Diggers' Song is *attributed* to Winstanley; first printed 1894. ([Goldsmiths](https://research.gold.ac.uk/id/eprint/34703))
- **Fix a file name:** the old "World Turned Upside Down" ballad is about 1646; 1643 is its tune. Rosselson's 1975 song is a different work. ([EBBA](https://ebba.english.ucsb.edu/ballad/36622/citation))
- Pannage is in the Charter of the Forest, 1217, and still happens in the New Forest. ([text](https://info.sjc.ox.ac.uk/forests/Carta.htm); [National Trust](https://www.nationaltrust.org.uk/visit/hampshire/new-forest-northern-commons/the-history-of-the-new-forest))

## 3. Light ways to sing

| Idea | Bytes | Effort [E] | Knobs | Main limit |
|---|---|---|---|---|
| Notes from numbers, with a mute button | about 1 KB | half a day, plus a real-phone test | 2 (scale, length) | Silent until the first click or key |
| Sky from the visitor's clock | 1 to 3 KB | 1 to 2 days | 1 (how slowly colours turn) | Place is a guess from the time zone |
| Weather | 0.5 KB | half a day | 0 | Shows the visitor's address to a third party |
| Stillness reward | 0.5 KB | half a day | 1 (seconds) | Must stop under reduced motion |
| Hidden moments | 0.3 KB each | 1 to 2 hours each | 0 to 1 | Easy to add too many |
| Poster-first video | 0.3 to 0.8 MB a loop; poster 10 to 40 KB | 2 to 4 hours | 0 | Showreel 10 to 25 MB; client clearance |
| Type that moves | font 20 to 60 KB [U]; CSS 0.5 KB | half a day | 3 or more | The most tunable: risky for him |
| Keyboard, touch, reduced motion | 1 to 1.5 KB | 1 to 2 days | 0 | Needs a real test pass |
| Page-to-page transition | 0.1 KB | 1 hour | 1 (duration) | Older browsers ignore it, harmlessly |

**Sound.** Browsers keep an audio context suspended until a gesture; resume it inside the click. ([Chrome](https://developer.chrome.com/blog/autoplay), [MDN](https://developer.mozilla.org/en-US/docs/Web/API/Web_Audio_API/Best_practices)) The listening room already plays notes this way. Reverb without a file: a decaying noise buffer in a [ConvolverNode](https://developer.mozilla.org/en-US/docs/Web/API/ConvolverNode). iPhones' silent switch mutes it [U]: test on a phone. Give a real mute button and remember it ([WCAG 1.4.2](https://www.w3.org/WAI/WCAG22/Understanding/audio-control.html)).

**The visitor's sky.** [SunCalc](https://github.com/mourner/suncalc) (BSD, about 3 KB [U]) gives sun and moon to a tenth of a degree. The browser's time-zone name gives a rough place with no prompt and no request; a 30-row table is under 1 KB [E]. Honest fallback: unknown zone means clock only, and the page says so. **Weather: leave it out.** [Open-Meteo](https://open-meteo.com/en/terms) is free and keyless, but any weather request hands the visitor's address to someone else. If wanted later: on a click, place rounded, said in words.

**Video.** One MP4 with `+faststart`, a poster, `preload="none"`; loops are `muted playsinline`, and a file with no audio track is never blocked. ([MDN autoplay](https://developer.mozilla.org/en-US/docs/Web/Media/Guides/Autoplay), [ffmpeg](https://trac.ffmpeg.org/wiki/HowToCheckIfFaststartIsEnabledForPlayback)) H.264 plays everywhere; AV1 first, H.264 last, only if bytes matter ([MDN codecs](https://developer.mozilla.org/en-US/docs/Web/Media/Guides/Formats/Video_codecs)). No HLS. Limits: GitHub Pages 1 GB a site; Cloudflare Pages 25 MiB a file ([GitHub](https://docs.github.com/en/pages/getting-started-with-github-pages/github-pages-limits), [Cloudflare](https://developers.cloudflare.com/pages/platform/limits/)).

**Type.** `text-wrap: balance` is free ([MDN](https://developer.mozilla.org/en-US/docs/Web/CSS/text-wrap-style)). Skip animated variable fonts for January: many knobs ([web.dev](https://web.dev/articles/variable-fonts)).

**Access.** Real buttons beside the canvas; `:focus-visible`; under `prefers-reduced-motion` draw one still frame ([MDN](https://developer.mozilla.org/en-US/docs/Web/CSS/@media/prefers-reduced-motion)); targets 24 px or more ([WCAG 2.5.8](https://www.w3.org/WAI/WCAG22/Understanding/target-size-minimum.html)); anything moving over five seconds needs a pause ([2.2.2](https://www.w3.org/WAI/WCAG22/Understanding/pause-stop-hide.html)).

**Six small sites, and why they sing** (the agent read their text; none was watched in a browser):

1. [Low-tech Magazine](https://solar.lowtechmagazine.com): solar server, battery level in the header, prints its own page weight.
2. [Alistair Shepherd](https://alistairshepherd.uk): a drawn landscape recolours to your local time, once a minute ([write-up](https://dev.to/accudio/svg-landscape-with-live-colour-theming-new-site-part-2-4i04)).
3. [Henry Desroches](https://henry.codes): header carries temperature, local time and a song.
4. [Josh Comeau](https://www.joshwcomeau.com): interface sounds, with a plain "Disable sounds".
5. [Rauno Freiberg](https://rauno.me): earlier years stay live; the site admits it is a draft.
6. [Bartosz Ciechanowski](https://ciechanow.ski): hand-built things you drag, nothing else.

**AATOAA beyond Way to Go:** in [BLA BLA](https://mediaspace.nfb.ca/epk/bla-bla/) the characters stay still until you touch them; in [Composition](https://phi.ca/en/antenna/vincent-morisset-composition/) arranging blocks changes picture and sound.

**What small sites do that big ones do not:** one cheap true number drives the look; limits are stated; sound has an off switch; the page is dated. One search found no small site joining reactive sound to the visitor's sky (low confidence).

## 4. Ten ideas, ranked by delight for the cost

1. **A note for each shape:** point at a shape and it sounds its own note, in a five-note scale with no third, a little off the grid.
2. **Your sky, from your clock:** page colours follow the visitor's own sun, and the moon is tonight's moon, with no request made.
3. **Stillness is rewarded:** do nothing for eight seconds and one shape looks at you; move, and it stops.
4. **The honest footer:** one line with the page's weight, "asked the internet for nothing", where the sun came from, and a version number.
5. **Poster-first films:** every work page opens on a still; a six-second silent loop plays only when pointed at.
6. **The colour carries:** the chosen shape's colour slides into the work page with a two-line page transition.
7. **One hidden moment per shelf**, no more: for example, on a full moon every eye glances up once.
8. **A dated field recording** as the sound-design shelf's room tone, on a click, labelled with place and year.
9. **Who did what:** every piece lists hands and roles, his and others'.
10. **Sound follows pace** (February): pointer speed opens a filter on a quiet pipe drone; stopping lets it settle.

**Build first: 1, 2 and 3.** About 5 KB, three days, three knobs: the launcher's own habits. Idea 4 takes an hour and rides along.

**Blocked until Laurie decides** (spec 054, section 3): the shapes' look, colours and timings come from the private pitch, so ideas 1, 3 and 6 need the redrawn shapes; `Sound.RECIPE`'s pitches were chosen for those characters, so pick the web notes afresh.
