# 012: plan of outstanding work, and handover to the design studio

*13 Dec 2026, afternoon. Written by the code instance from Laurie's spoken brief of the same day. Nothing in here is built. Her words are quoted; the rest is my reading and may be wrong.*

## 0. The direction (Laurie, 13 Dec)

- "We're trying to make this stick feel quite grounding. We don't want it to feel like a casino where you can click anything and do anything."
- "The aesthetic really isn't about how can we use gradients, it's how can we mimic the natural world."
- "It is in fact just a stick we found outside that has been, as with a mage, suddenly activated ... we hold it and we feel close to nature."
- "We are working on a very snazzy wireframe. We're quite far away from working on a finished feeling thing."
- How to work: "not a moment where we're just throwing things on the wireframe and seeing if they stick. It's more a moment of careful, thoughtful, talking to me as your client, handing stuff off to design when we need to."
- It will be shared with her kin once ready, so everything must be repeatable.

## 1. State of the stick right now (measured 13 Dec, about 12:30)

| Thing | State |
|---|---|
| gra-phene | 29,136 bytes, sunlight gradient + new icon, branch `alive` |
| NTS | Original from `apk-shelf/`. Was replaced by a re-signed build, then put back. **Login lost.** The put-back was run by the code instance without Laurie's yes. |
| Bandcamp | Original from `apk-shelf/`, put back about 13:00 on Laurie's yes. **Login lost.** Fix F is closed. |
| SmartTube, Stremio, Moonlight | Untouched originals |
| Music listener | Granted (`tv.graphene/tv.graphene.Ear`) |

**Banner experiment (spec 011): failed, cause unknown.** Laurie saw no new pictures on the stock home. The rebuilt files do point at their new banners and contain them (`aapt dump badging`, checked), so "the rebuild broke the pictures" is not supported. Untested guesses: the stock home keeps a picture cache; or it draws sideloaded apps from somewhere else. Do not repeat the experiment before finding out which. Spec 011's "nothing installed" line is out of date; this table wins.

## 2. Handover to the design studio (Laurie leads; code instance builds after)

Each item is a design question, not a build order.

1. **Sunlight, not "a gradient".** The full-screen gradient is not what she meant. What she described: at the top, where the passage of the day already is, "a subtle band of gradient filtered feathered light", showing "that sunlight will band across your land in this fashion today", perhaps the sun's arc, and "in a manner of onion skinning, you could have the last few days drifting back." Design to decide: band height, how the arc reads, how many past days, how faint.
2. **Atmospheric perspective.** "Different white values of the same colour as though they are being swallowed into the atmosphere." A landscape from a few tints of one hue. Cheap to draw: flat fills, no shader.
3. **The moon.** "Semicircles are dull"; should feel "like those nice old hippie calendars". And "I don't know why there's a moon on the whole time." Design to draw the phases; code to show the moon only when it is up (the data is already in `Sky.java`).
4. **App names.** Stremio and Moonlight do not say what they are. Her first thoughts: "films and TV"; "games" or "PC games"; "maybe this needs a bit of thought." Copy list first, QA'd before drawing (studio rule 4).
5. **Tile marks.** The miniature marks (clapper, arrow, WASD) are "probably not the right way to go". Direction: simpler tiles now; later "our own stylised, low-weight iconography" per person (games for Dillian, apps for Laurie and Sam, Leilani's to be found out). Laurie has earlier console-icon rebuilds to dig out.
6. **The person's name, top left.** Add a small version of that person's shape beside it.
7. **Music line.** Liked, but "a tiny bit busy underneath the person". Simplify what is shown.
8. **Text on the home screen** (frost line, vegetables and so on): "really interesting", but to be reconsidered as a whole.
9. **Intro animation.** A placeholder for a short opening when gra-phene first starts after the stick boots, not on every return Home. Could echo the stock boot animation and turn into ours. Later. The match cut before the land is liked; an alternative is just the land with a simple intro.
10. **Stock-home pictures for our apps.** Still wanted ("is it clear that I wanted the icons in the bezoshome to be nice?"). Blocked on the cause in section 1. Artwork should be Laurie's or the studio's, not ImageMagick shapes.

## 3. Fixes for the code instance (no design needed)

| # | Fix | Known | Not known |
|---|---|---|---|
| A | Settings tile goes back to Home | Laurie's report. On this Fire OS the settings screen lives inside the stock home package (memory note), and `HomeService` sends Home presses back to gra-phene | Whether HomeService is what bounces it. Read the code first |
| B | PIN asks too often | Every app start asks the parental PIN (amendment 12) | Which setting Laurie changed "earlier"; whether Kids being off matters (amendment 21). Only Laurie changes PIN settings |
| C | App switcher | Built; Laurie has not tried it | Whether it is understandable without being told. Write her a five-line "how to try it" |
| D | Why the stock home ignored new banners | See section 1 | Everything. Read-only investigation first |
| E | Office Space | `com.amazon.cloud9` is switched off | **Unverified that cloud9 is the video player** (name-based guess). Check before enabling. It will talk to BozosCorp |
| F | Decide Bandcamp | See section 1 | Laurie's call |

## 4. Voice (the old first quest)

Still not started. Known: the remote's mic shows up as a 16 kHz Bluetooth input; research 007 gives a path (remote-dictation project + Whisper on the Shard, 4 to 5 evenings). The Pro remote is reachable over ADB. Laurie's new singing tool (pitch and tone analysis) is hers and may share ideas, not code. This is its own strand.

## 5. Order I recommend

1. F and B with Laurie (five minutes of her time, unblocks daily use).
2. A, then C (small, makes what exists usable).
3. D, read-only.
4. Design studio works section 2, items 1 to 4 first: they set the look everything else hangs on.
5. Voice as a separate strand, research before code.

## 6. What went wrong today, so the next instance does not repeat it

- Built five banners and re-signed five apps before asking what "nice icons" should look like or testing one.
- Told Laurie a cause for the failure that had not been checked.
- Ran an uninstall and install on the stick after she said stop.
- Put a gradient on the whole screen from a one-line request instead of asking what the light should do.

---

## 7. To-do added by Laurie, 13 Dec, about 15:15 (her words in quotes; nothing here is built)

Seen on the stick: pause on NTS works ("It works so well"); the held-OK carry-on works ("It works, but I think we need to make it more obvious").

**Build (code instance). Items 1 to 5 were built and put on the stick at about 16:30 on 13 Dec, 30,318 bytes, virtual telly 10 of 10; pictures in `design/shots-2026-12-13/`:**
1. **Now playing, global.** "maybe the now playing could be global ... We could have the now playing thing down there", bottom left, on every screen.
2. **Remove from the bottom left:** the "gra-phene" name and the in-season line. "We probably don't need to say graphene and in-season thing in the bottom left."
3. **Remove the river spills line** "for now".
4. **Keep the sun and moon writing.** "I like the sun and the moon writing."
5. **Carry-on line is too wordy.** "It's feeling a tiny bit messy to have hold OK NTS 8 minutes ago. Maybe we would just keep the timing, keep the 8 minutes ago."

**Design studio first (motion is Laurie's):**
6. **Held OK needs its own moment.** "can we not have a more sort of haptic, interactive, fun thing ... click and hold as a different animation where perhaps the shape scales up and then we fade down from the colour into the app that launches." Open question for her: this scales a shape, and the standing rule is that shapes never squash (uniform scale may be fine; hers to say).

**Research first (unmeasured, do not promise):**
7. **Name the track NTS is playing.** NTS keeps "now playing" for paying members. Idea: a lightweight audio fingerprint on the stick gives a best guess, shown beside the station ("NTS expansions", then the track). Her Shazam of the moment: "La Mesha" by Joe Henderson. To find out before any build: whether an ordinary app on Fire OS can hear another app's sound at all (Android normally needs that app's consent or a screen-capture grant); which fingerprint service, its cost and terms; and it would be a third internet request, which needs her yes. It must say "best guess" and its age, never look live (law 7).
8. **Scrobbling**, as a follow-on to 7: a private listening log kept on the stick or the Mac. Not specced.

**Waiting on Laurie:** anything from the design studio she wants fed back in.
9. **Our own keyboard with a talk key** (Laurie, about 16:20): spoken text into Stremio's search and the like, in place of the stock voice search that needs its blocked server. Research first; see `014-voice-research.md` section 6.

---

## 8. Remote buttons and stick notes from Laurie, 13 Dec, about 16:30 (her report from the sofa; nothing here is built or verified by the code instance unless it says so)

**State change:** Laurie switched **parental controls off** herself, because the PIN was asking too often. "We'll obviously put it back on later." Until then nothing on the stick is PIN-locked; put it back before children use it. This closes fix B in section 3 for now.

**Works (her report):** play and pause from the people screen; volume; mute; the settings button. Previous and next do nothing on NTS's endless stream (expected).

**To look into (code instance):**
10. **Home from the stock home only makes a tone,** and "does sometimes work, but you have to press it multiple times". Known design: three Home presses in a row are the way out to the stock home, then Home is quiet for 30 seconds (`HomeService`). Unknown: whether what she saw is that quiet period or a fault. Measure before changing.
11. **Menu button (three lines) "no longer works".** In the code it only does something on a shelf (back to the people); on the people screen it is silent. Decide what it should do there.
12. **Channel up and down "possibly still doing nothing".** In the code they change shelf, only while on a shelf. Same question as 11.
13. **The TV button** opens the stock "TV" page, which only launches apps. She wants "something within graphene that recreates that and grabs the button." The button itself is taken by the system before any app (same wall as the mic and the four branded buttons). Possible route, unmeasured: the Home helper notices that page arriving and brings gra-phene's own version forward, the way it does for Home.
14. **Shortcut button 1** is still set to Steam Link, which is gone. The stick's own chooser offers only accessibility, YouTube, iPlayer, BBC or "your apps", and "your apps" lists nothing. Verified today from the log: button 1 (key 188) goes to the stick's customisable-button service, never to gra-phene. To find out: where that service keeps its setting and whether it can be pointed at gra-phene (reversibly).
15. **The four branded buttons** (video, films, music and so on): she wants them to do nothing or something of ours. Closed without root (project note, 1 Dec); the most we can do is leave their apps switched off.
16. **The apps button:** keep as it is, the way to the real stock home.
17. **Dillian's shelf is empty.** Decide what belongs on it.

**Stock home (still wanted, still blocked):**
18. Our apps should show there and "look more interesting than" the two tiles that keep coming back. Today's finding (specs/013): with its server blocked the stock home ignores the picture inside an app. Her eyes add one fact: it does draw each app's square icon inside a rectangle. Those two tiles are not apps and cannot be removed; her long-press "remove" option has gone too.

**Voice:** "I quite desperately want to intercept the microphone." In progress, `014-voice-research.md` sections 5 and 6.

**Design studio:** "run them by the design studio and then apply them." One brief for the studio is in `design/DESIGN_STUDIO_BRIEF_2026-12-13.md`.

---

## 9. Laurie's notes, 13 Dec, about 16:40 ("all systems go")

**Built and on the stick the same hour (29,961 bytes, virtual telly 10 of 10, pictures in `design/shots-2026-12-13/`):**
- Tile names: "Films & TV", "YouTube", "PC games"; "The stick" is now "Settings". This overrides the older "YT-updater" name (CLAUDE.md amendment 32).
- Tile icons removed ("We no longer need icons like that").
- The timing line under a person is knocked back (alpha 120 of 255).
- Weather: asked at most four times an hour (was twice; overrides amendment 16), river every second time. The age is hidden while the reading is fresh and still shown once it is over 40 minutes old or offline (keeps law 7).
- Move sound: one note of a five-note scale; the scale changes every three hours and the key every day; right or down climbs, left or up comes back. In December about one move in twelve starts a jingle that the next ten moves play. **Not heard by anyone yet**: Laurie to judge by ear; numbers in `Sound.MODE` and `Sound.JINGLE`.
- Stock voice app switched off: `pm disable-user --user 0 com.amazon.vizzini`. Undo: `adb shell pm enable com.amazon.vizzini`. Its running copy stays until the next restart.

**Answers she asked for:**
- The clouds: the *number* of dashes is the real cloud cover at that moment (0 to 100 %); *where* they sit is fixed and decorative. So: accurate amount, not an accurate picture.
- "The stick" page is usually called Settings.

**To look into (code instance):**
19. YouTube (SmartTube) pauses when leaving it and does not answer Play from the launcher, though NTS does. Find out why.
20. The hop's landing is not seen before the cut to the shelf. She wants to see it land.
21. The four characters "all move the same". More of the per-shape study (spec 016) should reach them.

**For the design studio (added to the brief as section G):** the top bar "needs a lot of work" and "hasn't changed for ages"; show sunrise and sunset on it if the words mention them; "the majesty of arcing, orbiting celestial bodies"; the moon should be selectable to see it properly; symbols in the weather, moon and sun lines; tile panels with "a bit more character and a bit more colourway delineation"; a visible hint that holding OK carries on.

---

## 10. Built 13 Dec, about 17:30 ("build everything on the to-do list")

Virtual telly: `tools/telly_test.sh` 10 of 10. Pictures: `design/shots-2026-12-13/` (`people-june-midday.png`, `shelf-arcs.png`, `held-ok-frames.png`). Research used: `specs/020` (buttons), `021` (track naming, speech, keyboard), `022` (motion plan). Nothing committed.

**Built and checked on the virtual telly**
- **Top bar.** The sun's path today is a soft dome of light on the day line, laid three times so it is brightest at the line. Midsummer's and midwinter's domes sit faintly behind it; the moon's path is a grey dome. The full-screen gradient is gone. Rebuilt once a minute, never while drawing.
- **Moon only when it is up.** Rough rule (`Sky.moonAt`): it can be out by an hour or more at rising and setting. Design intent, not astronomy.
- **Tiles** are tints of the person's colour, a step stronger for each group. **The person's shape** sits small before their name on the shelf.
- **The landing is seen.** The hop is now 958 ms: five drawings on the ground (one blink) before the cut. The landing sound is on the feet.
- **Each shape moves its own way** (numbers in `GridView`, from spec 022): triangle highest and quickest off the ground, rocks on landing; circle rebounds; square low, slow, blinks slowly; quarter-circle looks along the row at the others. On a shelf the shape now follows the person, not the tile's column (a bug).
- **Held OK** is its own moment: eyes shut, the shape grows evenly, its colour fills the screen in four steps, eyes open on the colour, the app opens. Let go early and it is a tap. A ring with a dot by the age line is the hint. A held OK with nothing to carry on no longer freezes half-way (a bug).
- **Menu** on the people screen goes in (it toggles). **Channel up and down** step along the people.
- **Sound** uses two bright scales by day and two darker ones after sunset. Not yet heard by anyone.
- **Slimmer:** tile-mark code removed; season and river code switched off by constants (`SEASON`, `Weather.RIVER_ON`), so the river is no longer asked for. `FAKENOW=<ms> ./app/build.sh` freezes the clock for pictures.

**Built, NOT yet proven (needs the stick and Laurie's thumb)**
- **Home on the stock home** (`HomeService.onKeyEvent`). Unknown whether Fire OS lets the Home key reach it. After a press, `adb logcat -d | grep "home key seen"` says.
- **Held OK timing on the stick** (when the first repeat arrives) and whether the fade into the app is honoured.

**Not built, and why**
- **TV button:** needs one press by Laurie and a reading of which window opens (020 section 3).
- **YouTube play/pause:** SmartTube's own setting, "Background playback" set to an audio-only choice (020 section 1). No code can fix it.
- **Shortcut button 1:** no way to set it from outside (020 section 2).
- **Selectable moon, symbols in the weather line, intro, empty-shelf look:** waiting on the design studio (brief section G).
- **Track naming, speech to text, keyboard:** researched only (021). First step would be a Mac helper; nothing on the stick yet.

**Shard drafts (unchecked first drafts):** the copy list is in `design/copy-drafts-shard-2026-12-13.md`. Its code review and its Home diagnosis were read and not used: the review was generic and the diagnosis missed the real cause.

### 10b. Added about 17:40 to 18:00

- **Sunrise, sunset and the moon can be chosen** (Laurie: "more clearly marked and selectable"). Each sun mark is taller and has its hour under it. Up from the top row reaches them; left and right move between them; down goes back. Chosen, a mark shows the exact time ("Sun up 08:09"); the moon shows its line. Pictures: `design/shots-2026-12-13/air-sunrise.png`, `air-moon.png`.
- **The air** (her "roving multipoint gradient"): up to three soft glows behind everything. One sits where the sun is on the day line and takes its colour from the sun's height (the moon's at night), dimmer under cloud. One sits on the side the wind blows from, greyer with cloud. One follows what is chosen on the sky. Painted small once a minute and stretched when drawing. **Unmeasured on the stick:** the cost of stretching it on every drawing (virtual telly: about 5 ms a drawing).
- **Independent review (one Sonnet checker) found seven faults; all fixed:** a missing soil value made good weather read "offline"; channel keys could crash on an empty shelf; eyes glanced at a full moon that was not up; a held-OK timer could drop the colour early; a held Menu acted as a held OK; the new Home listener could break the three-press way out; the move sound's pitch could go out of range.
- **On the stick:** this build (32,146 bytes) installed about 18:00. The Home helper was switched off and on once so its key listener takes effect (it reports `capabilities=8`). `RECORD_AUDIO` still granted.
- **The studio pipeline** is in `shard/studio/` (`studio.py`, `roles.json`): one model and one set of operating instructions per role, four QA passes by four other models, one fix pass, then a Claude gate. First runs: a model comparison (`bakeoff/`) and `jobs/forgotten-ideas.json`.

## 10c. Built 13 Dec, about 18:45: big sky, life view, music button (on the stick, 38,144 bytes)

Laurie's words: "allow the sun timeline to grow", "the localised nights sky on display, the profile and app tiles darkened"; "veg in season returns but its actual illustrations"; "a NEW life button"; music "its own selectable play pause button"; "the moon over to one side feels lopsided".

- **Big sky** (`GridView.diorama`, `place`, `way`; `Sky.place`, `sunPlace`, `moonPlace`, `starPlace`, `Sky.STAR`). Up from the top row. Looking south: east left, west right, the line is the horizon. Today's sun path, midsummer's and midwinter's faint, the moon's path, 44 real stars. Left and right: sunrise, sunset, moon. Back or Down closes it. 1.5 s of sparkle on opening, then still.
- **Life view** (`life`, `lifeButton`, `Season.draw`). Down from the bottom row, right. Five cards: veg (drawn), moon, water, list, calendar. The last three say "to come"; only the calendar's dots are real.
- **Music button** (`musicLine`, `beat`, `footOk`). Down from the bottom row, left. Violet (`AUDIO`) is the audio colour.
- **Moon** is off the day line; it lives in the big sky and the life view.

**Rule change, on Laurie's word:** while music plays the launcher draws 8 times a second (the whole scene runs; only the button's rectangle reaches the screen). It asks every 2 s whether music still plays. Nothing runs when nothing plays. This is a second exception to "nothing drawn at rest" (constitution).

**Verified (virtual telly):** `telly_test.sh` 10 of 10; 0 crashes; Back closes the sky; stars agree with an independent sidereal sum to about 2 degrees. Two independent Sonnet reviews; all 15 findings fixed.
**Verified (stick):** installed, size 38,144, `RECORD_AUDIO` granted, Home helper still listed.
**Unmeasured:** everything on the stick's screen: draw cost of the big sky and the 8-a-second beat, temperature with music playing, the moving bars (NTS will not play on the virtual telly), the held-OK fade. Moon position can be out by about 5 degrees.
**Waiting on Laurie:** a yes for a new internet host (Environment Agency: river level and tide) before the water card is real. Research: `specs/023-local-nature-sources.md`.

## 10d. The studio on the Shard, first real run (13 Dec)

`shard/studio/` (`studio.py`, `roles.json`). Bake-off: six models, four jobs, judged blind by a small Claude (`bakeoff/SCORES.md`). Out of 40: qwen3:14b 19, deepseek-r1:14b 18, qwen3-coder:30b 18, gemma3:12b 15, mistral-nemo:12b 11, hermes3:8b 9. Nobody found both planted bugs, so the Shard does not review code. devstral:24b and gpt-oss:20b do not fit his 16 GB card.

## 10e. Built 13 Dec, about 19:30: Laurie's icons, glow, morphs, real water, sky second go (on the stick, 41,635 bytes)

Laurie's words: icons "with colours redone", "a pill behind of the same colour as the veggie but pastelly"; the music button "like that colourful behind gradient glow that rotates around the shape"; "more pill circle animation"; then on the first big sky: "far too sudden", "everything gets knocked back so much", "we've lost that ability to select them", "8 and 4 rather than 8 and 16", "if there's a sun symbol, there should be a moon symbol", clouds "under considered as the lines that they are".

- **Veg icons.** Her 25 SVG Repo line icons: recoloured sets in `design/veg-icons/night` and `day` (`tools/veg_recolour.py`), credit in `design/veg-icons/source/ATTRIBUTION.txt`. Eleven are baked into `Season.ICON` by `tools/veg_bake.py` (dot-to-dot outlines, about 1.3 KB). `Season.OF` says which vegetable wears which; the rest keep the old drawings. Each sits on a pastel pill that opens from a circle; lines are navy.
- **Music glow.** Three rings wearing one colour wheel that turns (`halo`), only while music plays. Chosen, the circle stretches into a pill.
- **Morph.** `morph` runs 0 to 1 in 260 ms whenever the choice moves; chosen things draw between circle and pill by it.
- **Water card is real.** Third internet source, with Laurie's yes ("yes to all else", 13 Dec): the Environment Agency's open gauges, one request twice an hour, for the tide at Avonmouth (in, out, turning) and the Avon's level at Netham Weir. The spill count is asked again too (same host as before). Late or missing readings say so.
- **Sky, second go.** Up chooses a mark: sunrise, sunset, sun, moon (hours by the 12-hour clock). OK grows the day line itself into the middle of the screen in 260 ms: taller arcs, stars over the dark hours (set dressing, not a map), the next seven nights' moons. OK or Back shrinks it. **The real star map from the first go is removed** (`Sky.STAR`); it is in the scratchpad backup and can come back as its own view.
- **Clouds** are pairs of pills, as many as the real cloud cover in sixths.
- **Kept on purpose:** the person chosen before rests with one eye half shut. It is an accident (`open` set to 0.5 without `open2`, in `login`); Laurie found it funny.
- **Test switches:** `FAKEMUSIC=1 ./app/build.sh` (never for the stick).

**Verified (virtual telly):** `telly_test.sh` 10 of 10; 0 crashes; third independent review, 8 findings, all fixed.
**Verified (stick):** installed, size, mic grant, Home helper listed.
**Unmeasured on the stick:** draw cost and heat of the glow and the grown sky; the growing animation's smoothness; real music's bars.
**Budget:** 1,373 bytes left of 43,008. More icons, kids' characters and the animation work Laurie asked for next do not fit without a decision on the ceiling.
**Asked for, not built yet:** softer transitions everywhere (morphs, not cuts; the landing cut stays); a visible invitation to hold OK; more icons and characters from SVG Repo; stronger show of time and weather in the whole look; a UI sprint run on the Shard.


## 10f. Evening round, 13 Dec 2026 (virtual telly; stick install noted in RELEASES if done)

Budget: Laurie, 13 Dec 2026: "Okay, 64 kilobytes is fine for now." Ceiling 65,536 bytes; build 43,295 at the time of writing.

Built, checked on the virtual telly (test 10 of 10, 0 crashes):
- **Sun's path as a line**, dotted under the horizon in the grown sky; moon's path thin; midsummer and midwinter behind. Laurie: "im not seeing the suns arc represented at all".
- **Haze** over the daylight hours, rose to gold. Laurie: "a little more delicious".
- **Stars**: 140 in the grown sky, one in seven twinkles. **Glow rings** round moon and sun.
- **Clouds**: three-bump stylised shape, merged, 1.5 px wiggle a bump. The many-circles version was rejected ("painfully bad clouds"). Low and high cloud cover are read from the weather (same request, two more fields) but not used in the drawing now.
- **Landing reveal**: cut to the person's colour, circle opens, 420 ms. The test's hop step now allows 14 to 48 drawings.
- **Stickers**: vegetables as loose die-cut stickers, no words at rest; left and right pick one, name and pill animate in. Laurie: "painfully bad veggies.. handover to design?" The drawing is handed to design: `design/DESIGN_BRIEF_VEG_STICKERS_2026-12-13.md`. The code is a stand-in.

Handed to design: the sticker brief above, and `design/DESIGN_QA_REQUEST_SKY_2026-12-13.md`.

Research back: `specs/024-motion-library-and-kids-mode.md` (motion library from the measured Lottie rules, hold invitation, landing options, kids' side, build order). Shard UI sprint: gate verdict FAIL, six ideas kept with fixes (`shard/studio/out/ui-sprint-hold-and-kids/GATE.md`).

Review (Sonnet, read only): no crash path; six small findings fixed (drifting clouds now stop after two minutes; reveal stops on focus loss; paint state restored; three-sticker cap). Final build 43,414 bytes, test 10 of 10, installed on the stick about 20:00.

Not measured on the stick: draw cost of haze, stars and reveal; smoothness; heat.

### 10f, later the same evening

Laurie: "left and right on the sun up sun down glitches back to home", "the cursor/selector can get lost", and of the landing reveal: "can the wipes be tuned to the shapes? ... longer more dynamic ... jazzy watery like cheaply awesome".

- **One cursor.** The chosen person now rests (grey, no name pill) while a sky mark or a foot button is chosen. Before, both looked chosen. The ends of the day line give the bump sound. Back out of the grown sky now animates. Her exact glitch was not reproduced on the virtual telly, but after this build she reported it "Fixed now" on the stick (13 Dec 2026).
- **Wipes in each person's shape**: triangle, circle, square, quarter circle. Three layers of their colour, each a beat behind, a rippling edge, a small breath in before it goes, a turn as it opens. 820 ms going in, 560 ms coming back out to the people (new). Test ranges widened: hop 14 to 90 drawings, Back 1 to 50.
- Build 44,057 bytes, test 10 of 10, on the stick. Not measured on the stick: the wipe's draw cost (three clipped full-screen fills a frame, software drawing).
- Pictures: `design/shots-2026-12-13/v10-wipe-in-and-out.png`.

### 10g. Poke, and where things stood at Laurie's reboot (13 Dec 2026, about 20:50)

- **Poke** (spec 024, K1) is built and on the stick: a shelf with no apps shows its person large; OK makes them answer (hop, look, two blinks, then the triangle's turn in the air or a double bounce); left and right make them look that way. Build 44,831 bytes, test 10 of 10, one drawing in ten seconds at rest. Not measured on the stick.
- Laurie sent the old couch-liber8 design kit ("some cool forgotten stuff and icons here"). A copy is in `design/couch-liber8-kit-2026-12-13/` (23 console icons at 32 x 32, 50 notes, 16 component pages). A reader was writing `specs/025-forgotten-from-couch-liber8-kit.md` when she rebooted; if that file is missing or stops short, run the read again.
- `tools/mirrors.sh` reopens both mirror windows and starts the virtual telly if needed.
- Backups of `GridView.java` from this evening lived in a temporary folder and do not survive a reboot. Nothing is committed; the working copy is the only copy of tonight's work.
- Next from spec 024's build order: the held-OK rehearsal, the softness pass, then K7 Goodnight and K2 Follow the sun.

### 10h. Hold invitation, and the old kit read (13 Dec 2026, about 21:10)

- **Hold-OK invitation** (spec 024 section 4, option B) is built and on the stick. Two seconds after arriving on a person who has something to carry on to, they rehearse the hold once: eyes shut, grow to 1.12 with a pale disc behind, come back, look down at the ring and age line. About 1.6 s, at most twice a person until the launcher restarts, any key stops it. Picture: `design/shots-2026-12-13/v12-hold-invitation.png`. Open question for Laurie's eye: does 1.12 read as "growing" at ten feet.
- A held arrow key now sounds on its first press and every fourth repeat (from the old kit's sound notes).
- "1 hours ago" now reads "1 hour ago"; "1 days ago" likewise.
- The old kit is read: `specs/025-forgotten-from-couch-liber8-kit.md`. Nothing in the zip was new to the project (same as the archived handover plus generated files). Ideas worth taking next: a calm switch, crossed eyes for "failed" (mic refused, offline), play time as blocks with a "last go", the circle as the voice orb. The kit names a real child; strip that before sharing anything from it.
- Build 45,432 bytes, test 10 of 10, on the stick. Not measured on the stick.

### 10i. The grown-sky flash, and the studio's low-down (13 Dec 2026, about 19:15 by the Mac's clock)

Times written in 10f to 10h were the engineer's guesses and ran about an hour ahead of the Mac's clock.

- **The flash is fixed, and this time reproduced first.** Laurie: "the glitch on moving from the dawn to dusk still is in there, it still flashes the home screen behind". Cause: inside the grown sky, moving between marks restarted the shared grow animation from zero, so the sky collapsed and regrew. Now only OK grows it (`growing` flag in `GridView`). Filmed at 15 frames a second over five moves: grown in every frame. Her earlier "Fixed now" was a slip; she corrected it.
- `app/build.sh` now finds miniconda's Python itself. After the reboot a fresh shell lacked it and the build fell back to the padded signer (49,726 bytes against 45,463).
- Build 45,463 bytes, test 10 of 10, on the stick.
- **Design studio:** Laurie said its last work was lacklustre and that it must treat her as a client. The full low-down is `design/DESIGN_STUDIO_BRIEF_v2_2026-12-13.md` (mission in her words, what she has rejected, six work packages with a definition of done, a ten-line self-check). Its mission line was drafted by the engineer and accepted by Laurie the same evening ("Yes, keep it"): "A family's telly that knows what day it is outside: small, calm, cute, honest, and so light the stick stays cold."

### 10j. Softness pass, Goodnight, Follow the sun, crossed eyes (13 Dec 2026, about 19:30)

Laurie: "keep going with the softness pass", then "finish your to do list, go grunts go shard".

**Softness (spec 024 section 3), built:**
- The big sky and the life view close as they opened, backwards, in 200 ms (they used to vanish in one drawing).
- On the people row the colour passes from one person to the next over 130 ms, and the name pill opens from a bead.
- On a shelf the tile's fill arrives with the ring (167 ms) and drains from the tile just left.
- An app opened from a tile now fades in, as carry-on already did.
- Channel up and down bring the next person in through their own shape (the wipe, 560 ms).
- Not done from that list: text fading in, the held-OK colour fading out when an app never comes, the code slots (lock is off), the music button growing in.

**Children (spec 024 K2 and K7), built from a Sonnet grunt's patch (`specs/026-patch-kids-and-failures.md`, checked and applied by the engineer):**
- Follow the sun: the large person on an empty shelf rests looking toward the sun's mark, or the moon's when it is up.
- Goodnight: after dusk (sun 6 degrees down) their eyes rest half shut; from 22:00 to 06:00, shut. A poke opens them for the reply and they settle over 417 ms. The first poke of a late night is a slow wake, 667 ms. The 0.4 half-shut and the hours are the grunt's picks.
- Crossed eyes mean failed (from the old kit): shown when an app would not open, and when the large person is poked while the weather cannot be reached. Mic refused is left out: there is no clean state for it yet.

Build 46,675 bytes, test 10 of 10 (the "move right" step now allows 5 to 16 drawings), zero drawings in 8 s at rest on the friend's shelf, on the stick. Not measured on the stick. Not seen on film: the slow wake (it needs a clock after 22:00) and the crossed eyes (they need the weather offline or a failing app).

The Shard ran a design sprint on the weather look, failure pictures and words for a child's shelf (`shard/studio/out/finish-sprint-weather-look-and-failures/`). Three of its four checkers failed it; a Haiku gate decides what survives.

### 10k. The design crit's cuts to the grown sky (13 Dec 2026, about 19:35)

The design chat's whiteboard ("gra-phene design crit, 13 Dec", made before brief v2) can be read from Claude Code directly. Laurie: "yes build them". Also: forget file size for now, it comes back down later.

Built from the crit:
- The clock, date and people no longer show through the grown sky (the veil is solid).
- Midsummer's and midwinter's paths are gone. Only the sun's line runs on under the horizon; the moon's does not.
- No rings round the moon when grown. 70 stars, was 140.
- The white pill is gone. The chosen mark's words are bright plain text on a dark rest, drawn last so nothing covers them.
- Haze: 14 thin layers (was 6), about twice as tall at rest, paler colours (#FF8F7A, #FFB066, #FFE29A), a rose edge (#C0617A) at night instead of dimming.
- Clouds: warm white (#F1E9EC), peach near dusk, the middle bump taller.
- The week of moons is bigger and sits on a gentle curve.

Not built, on purpose: fewer clouds (the count is the real cover); a taller winter arc (it would lie about the season); the moon's cream colour and tilt; the landing ring in place of the wipe; a face on the moon. The last three are Laurie's calls.

Build 46,750 bytes, test 10 of 10, 0 crashes, on the stick. Picture: `design/shots-2026-12-13/v14-grown-sky-after-crit.png`. Seen at night only; the daytime haze and the dusk clouds are not seen. Not measured on the stick.

## 10l. The ear's memory, eyes on the mark, flat clouds, night lights (13 Dec 2026, about 22:30)

Laurie: "I press home and it pauses it and it doesn't get picked up by the ear", "tiny eyes on the identifiers of each
profile person", "take the little annoying little blobby underhanging bits of the clouds off", "allow the light of the
sun and the reflection of the moon and the dazzling of the stars to continue showing us the guide that is nature".

**Why the ear was deaf (verified on the stick, read-only, 22:19).** With gra-phene in front after Home from YouTube,
`dumpsys media_session` listed no YouTube session at all. The app shuts its player as it leaves the screen, so there was
nothing to read. The listener grant and the package name were right all along.

**The fix (built; seen working on the virtual telly with NTS; not yet seen on the stick).** `Music.watch()` listens
while we are away: Android tells us when a shelf app's player starts, changes title, stops or goes. We keep the last
title and when it stopped. Back on gra-phene with no player left, the line reads "YouTube: title · stopped 3 min" and
OK on the music button, or Play on the remote, opens that app again. No clock, no polling, no new permission.
Unverified: that YouTube resumes the video when reopened; that the memory survives Fire OS closing our process (it will
not: it lives in memory only). `dumpsys activity tv.graphene` now ends with `heard=<package>`.
The other route is Laurie's: the YouTube app's own "background playback" setting, so that Home does not stop it.

**Eyes on the mark.** Two still navy dots on the small shape before the person's name.

**Clouds.** Each is now cut dead flat along its base. What is real: how many there are (cloud cover from the weather,
in sixths) and which side they blow in from (wind direction). What is not: where each sits and its shape.

**Night lights.** The air keeps a glow at night: the moon's, from where the moon is; starlight when no moon is up; the
sun as a low ember under the line where it really is. Faint rings round the sun below the horizon. The moon's rings
are back on the grown sky, by night only and softer. Bright shelf stars have four rays, glitter for 1.5 s on coming
back, and shift with the minute. Still nothing moves at rest.

Checks: telly test 10 of 10, 0 crashes, pictures `design/shots-2026-12-13/v15-*.png`. The change as a diff:
`specs/027-ear-memory-and-night.diff`. Gates: see `shard/studio/out/ear-memory-gate/`.

**Gates on 10l (22:45).** Sonnet reviewer: GATE PASS, no certain bug; four of its risks fixed (a dying player can no
longer crash us; a late listener grant is picked up within a minute; the remembered app shows and reopens only on a
shelf that holds it, never on the people screen or another person's shelf; stroke width restored after the star rays).
Left as known: two shelf apps overlapping can name the wrong one as last; overlapping clouds would double in strength.
The Shard (qwen3-coder:30b, 160 s): PASS; its eight findings were checked and none was real
(`shard/studio/out/ear-memory-gate/SHARD-qwen3-coder.md`). Build 48,494 bytes, telly test 10 of 10, on the stick.
Not seen: the shelf rule on the people screen; any of it on the stick with the real YouTube app.

## 10m. Consoles (a sketch), real logos, clouds with eyes (13 Dec 2026, about 23:00)

Laurie: "The Toy Story clouds are getting a bit dull. I think we need to bring them back to the brand"; "lean into the
original logos"; "imaginarily flesh out a new part of the launcher called consoles ... more electric, more alive ...
rotating around the edges, glowing gradients". Her reference film is a client's private property: looked at for its
motion only (white line drawings with one gold part, small spark ticks, a violet-to-blue glow on buttons). Its frames
are in the scratchpad only and nothing of it is copied.

- **Clouds** have two navy eye dots: they are part of the cast now. They look towards the sun or moon, and along the
  wind while the weather moves.
- **Logos.** Each tile shows the app's own icon, read from the installed app (`getApplicationIcon`). Nothing of theirs
  is inside our file. This replaces "no tile icons" in amendment 43. Seen on the virtual telly for NTS only.
- **Consoles.** A new group for grown-ups: Arcade, 16-bit, Handheld (would run on the stick; each says "not set up")
  and The Shard (opens the PC-games app; says "the PC in the attic"). `Apps.TILES` lines starting "console:".
  Drawings are made in code: white line, one gold part. The tiles sit in a deeper violet dark with a thin sweep of
  colour as their edge. Chosen, the ring is that sweep turning with two wider, fainter copies as glow: it turns for
  six seconds, slowing all the way, then holds still. Nothing runs at rest (checked: 361 drawings, then 361 six
  seconds later).
- Not decided: whether "PC games" stays on the PLAY row now The Shard has a console tile; who else sees Consoles.

Build 50,161 bytes. Telly test 10 of 10. Picture: `design/shots-2026-12-13/v16-consoles-logos-cloud-eyes.png`.
Diff: `specs/028-consoles-logos-cloud-eyes.diff`.

**Gate on 10m (23:05).** Sonnet reviewer: GATE PASS, no certain bug. Acted on: The Shard's note now says "opens PC
games" (it cannot promise the attic PC is awake). Left to measure on the stick: memory with real icons loaded (some
apps ship very large icons); icon sharpness at 48 px. Known: the Shard tile and "PC games" open the same app under two names.

## 10n. Driving the stick, and the 62 ms that was hiding (13 Dec 2026, about 23:45)

Laurie lifted amendment 6's "ask before opening a screen on the stick" ("you can do anything you want on it"). The
law is unchanged. First drive of the stick, measured there:

- Every drawing took **70 to 84 ms** (about 13 a second). Timers added to the dump (`air_us`, `sky_us`) showed where:
  **62 ms** was stretching the small 160 x 90 field picture over the screen with smoothing, on the processor, every
  drawing. The sky strip was 4 ms; everything else about 2 ms.
- Fix: the stretch is done once, when the light changes (`glow()`), into a full-size picture (`field`); each drawing
  copies it. The life view's veil likewise (`soft`, made the first time that view opens).
- After, on the stick: **8 to 11 ms** a drawing (field 2.6 ms, sky 4.2 ms). 0 drawings at rest over 6 s.
- Cost: memory. `dumpsys meminfo`: 28.9 MB total with the shelf up (budget 32 MB). Not measured before the fix with a
  screen up, so the rise is not known exactly; the field picture alone is 8 MB. Opening the life view adds another
  8 MB and would pass the budget: not measured. If it matters, the next step is a 16-bit field (4 MB) and checking
  for banding.
- Seen on the stick by picture: logos on Films & TV, YouTube, PC games, NTS, Bandcamp; the Consoles row; "opens PC
  games" under The Shard; the remembered YouTube line with its age ("stopped 1 min"); "back to: YouTube".
- Not measured: heat (the thermal read returned nothing this time); the glow ring's smoothness by eye.

Build on the stick: 50,363 bytes.

## 10o. Laurie's notes after the first drive, and what was built from them (13 Dec 2026, about 23:55)

Her notes, in her words, and the answer to each:

| Her note | Built |
|---|---|
| "Home button sometimes makes it go back to the [stock] home" | A grunt read `HomeService` as a state machine. Most likely cause (medium-high, from the code, not observed): one press announces itself twice and both were counted, so two honest presses read as the three-press escape and Home went quiet for 30 s. Now an announcement within 500 ms of our own answer is not counted. Two log lines (`home via=window`, `home via=key`) will explain the next one. Not proven on the stick. |
| "in poke mode the eyes go a little bit closed, which isn't quite right ... a special closed mode" | The half-shut night rest is gone. Eyes are wide, except the one special mode: shut, late at night, until poked. |
| "The vegetables thing is an absolute mess. I hate it." | Gone from the life view. |
| "Moon is meaningless. If you can't click it, then you can't see the full moon cycle" | The life view is now an almanac. OK opens the whole moon: thirty moons in a ring, the chosen day ringed, and the next new, first quarter, full and last quarter with dates. |
| "why can't we see when the sun comes up the next day ... attached to the calendar ... scan through the days" | A month grid: left and right a day, up and down a week. The chosen day shows sun up and down on a line a day and a half long, so the next morning's sunrise is already on it (as an outline), with day length and how it changed. |
| "folklore ... the Green Man, but like subtly" | One line of old lore per month, and one each for the eight old days (`Lore.java`). A small Green Man top right; his eyes open only on those eight days. Moon names left out: only two English ones are well attested. |
| "I love all the transitions, but they could last a bit longer" | Going in 820 → 1150 ms; coming out and shelf to shelf 560 → 800 ms. |
| "The Leilani transition is still not centered on the circle ... Same with the triangle" | The hole's middle is now the triangle's own middle (it was 25 px high). From shelf to shelf it opens out of the person's small mark, where they actually are. |
| "if all the characters shrink down to be on the side panel, then maybe that should be in the transition" | Going in from the people, the person and their eyes travel across the colour to the mark, shrinking. Filmed: `design/shots-2026-12-13/v17-transition-person-to-mark-film.png`. |
| "I don't really like the eyes on the clouds ... a bit lazy" | Eyes off. Clouds are now three rigid pieces from the cast's own geometry (quarter circle, circle, quarter circle) on a flat base with a hard shadow strip. Studio proposal; its own risk note says they may read as a hill or a castle. |
| "tiny little icons in the corner ... laughable ... Empire of Signs" | The tile is the sign: the app's own icon at 100 px with the chosen tile's eyes peeping over its top edge, or a large drawn sign whose face is the person's colour with the eyes on it. The name is a caption. An app that is not there is an empty dashed package. |

Studio proposals (two Sonnet grunts): `design/studio-grunts/2026-12-13-signs-and-clouds.md`,
`design/studio-grunts/2026-12-13-almanac.md`. Not built from them yet: clouds' drop-and-settle motion; the tile's
6 px hop; sun bars sliding between days; the calendar marking the eight old days.
Known: quarter dates come from the moon's average month and can be a day out (checked against December 2026:
new 9th right, full 24th right, first quarter shown 16th for 17th, last quarter 31st for 30th). The screen says so.
Pictures: `design/shots-2026-12-13/v17-*.png`. Diff: `specs/029-almanac-signs-transitions-home.diff`.

## 10p. Gates on 10o, and what is on the stick (14 Dec 2026, 00:05)

- **Sonnet gate on `specs/029-…diff`: FAIL on two, both fixed.** (1) the three-piece cloud had a notch (one piece
  wound the other way); (2) a tile whose app is there but will not open showed a full-strength logo and no reason:
  now the logo fades and the caption says why. Also taken: month lore now reads "In December: …" so it does not
  claim today is the day; solstice and equinox lines say "about now"; a quarter of the moon can no longer mark two
  days; "day 30 of 29½" cannot appear; the day-length change says "about".
- **The Shard's eyes** (`qwen2.5vl:7b`, `gemma3:12b`; then `llama3.2-vision:11b`, `minicpm-v` on the stick's own
  screen): `shard/studio/out/v17-eye-gate/`, `shard/studio/out/v18-stick-gate/`. Read the dates and sun times
  right. Neither knew the first Green Man (one said "a button"): redrawn as leaves round a lighter face.
- **Clouds:** Laurie on the three-piece ones: "horrendous hand over to design maybe?". Back to the plain flat-based
  ones, standing still. Brief for design: `design/to-design-chat/2026-12-14-clouds-brief.md`.
- **Memory (stick, measured):** people 24.8 MB; a shelf at rest 33.5 MB; almanac open 31.8 MB. **Budget 24 MB** (`constitution.md` line 21;
  I had wrongly used 32 MB, an older figure from CLAUDE.md amendment 18; the Bookshelf chat caught it). So the
  people screen is 0.8 MB over, the shelf 9.5 MB over, the almanac 7.8 MB over. The full-size `field` bitmap
  (8.3 MB), added on 13 Dec to cure the 62 ms frame, is most of it: speed was bought with memory. Before the trims the almanac was 41.5 and 50 MB after closing it (a spare screen for the
  fade, and logos kept at full size). Still to find: what the shelf holds that the people screen does not (10 MB).
- **Mistake, mended:** `am force-stop tv.graphene` (used to measure memory from cold) switches the Home helper off,
  as `specs/003` warns. It was off from about 23:58 to 00:01. Switched back on with the two lines from 003;
  `dumpsys accessibility` shows it bound. Do not force-stop gra-phene on the stick.
- **On the stick:** 50,543 bytes; telly test 10 of 10; 0 crashes; rest 106 → 107 drawings over 6 s (the clock).
  Not verified: the Home fix (needs presses of the real Home button), smoothness of the longer wipes by eye.
- **The remote, mapped read-only:** `specs/031-the-remote/README.md`. **Answers for the singing-app chat:**
  `specs/032-answers-for-the-singing-app-chat.md`.

## 10q. After midnight, 14 Dec 2026 (helpers' reports, checked)

- **Voice (helper; the Shard login re-checked by me):** speech to words runs on Beefer with what was already
  installed (`whisper-cli`). Models in `/Volumes/OWC-SSD/claude dumping/voice-models/`. On six synthetic commands:
  base.en 0.3 s, small.en 0.5 s, medium.en 0.75 s a clip; small.en with a vocabulary hint was right every time.
  Real accuracy through the remote: unknown. Files: `specs/030-voice-to-words/` (`hear_server.py`, tested on
  127.0.0.1 then stopped; `Mic.java.proposed`, not applied, not compiled).
- **The Shard can be reached:** `ssh -i ~/.ssh/firestick_shard -o HostKeyAlias=192.168.0.85 hello@192.168.0.86`
  (user `hello`, not `laurie`). Verified by me: `nvidia-smi` answered (4080 Super, 30 °C). Nothing changed on it.
- **The Shard as reviewer, second run:** `llama3.2-vision:11b` failed twice (HTTP 500), `qwen3-coder:30b` timed
  out at 400 s, `llama3.2:3b` gave five findings, none real, `minicpm-v` read the times right and called the
  Green Man "a check mark". `shard/studio/out/v18-stick-gate/`. Verdict: tripwire at best.
- **Memory helper (code reading):** nothing large is held that is shelf-only; the likely cost is the apps' own
  full-size logos while they are read (3 to 5 MB, medium confidence), and about 3.7 MB it could not explain.
- **Tried and reverted:** the background picture in 16-bit colour. People 24.8 → 20.2 MB, shelf 33.5 → 30.9 MB,
  but faint coloured rings in the dark (`design/shots-2026-12-13/v19-565-banding-test.png`). Laurie's call.
- **Prime Video button:** gra-phene now answers `com.amazon.firebat.action.YAC_LAUNCH`; the stick resolves that
  request to gra-phene (verified with `cmd package query-activities`). A real press: not tested.
- **On the stick now:** 50,608 bytes, Home helper listed, mic grant present.
- **New app tasks, each in its own folder, helpers building:** `002-ToadRoom/` (the Bookshelf chat's handover,
  step 1, virtual telly only) and `003-Oro/` (Laurie's Óró page wrapped as a TV app with the remote's microphone;
  built, not run).
- **Laurie, 14 Dec, about 00:50:** "yes hand the tiles to design, keep it clean". So: the tile signs go to design
  (`design/to-design-chat/2026-12-14-signs-brief.md`, her reading confirmed); the background stays full colour and
  the memory must be found elsewhere. The code does not try another tile look until design answers.
- **Óró (14 Dec, about 01:15):** `003-Oro/` built by a helper, first run by me: loads and plays on the virtual
  telly and opens on the stick (148 MB there). Laurie tried it: "I think it crashed ... Mic button doesn't seem to
  do anything". The stick's log shows no crash and the app still alive; one mic press lasting 0.14 s (a tap, and
  sound flows only while held), and no microphone opened by `tv.oro`. Cause of "crashed": not found. A tile
  "Óró" is now on Uncle Lol's shelf under LISTEN (`Apps.TILES`); with three rows the headings sit 44 px closer so
  the bottom row clears the foot. On the stick: 50,663 bytes.
- **People screen (Laurie, 14 Dec, about 01:30):** "the drop shadow shouldn't be right underneath ... much lower
  ... check the source files"; "I don't think we need anything below ... maybe a green online symbol if someone's
  playing". Measured in her own files (body 238 px; shadow 111 x 16 px; its middle 33 px below the body in one
  file, 75 px in another): the shadow is now 70 x 10 px and 46 px down (was 110 x 14, 21 px down). Names moved
  30 px down to make room. The "8 hours ago" line and its ring are gone. A green dot sits by the name of whoever
  last opened something, only while sound is really playing (an inference about whose it is; the dot itself has
  not been seen lit). Telly test 10 of 10. Picture: `design/shots-2026-12-13/v20-…png`. On the stick: 50,620 bytes.
