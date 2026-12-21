# 010: the studio. How gra-phene gets made from now on

*12 Dec 2026. Written by the code instance from Laurie's `animation timings.xlsx` (all ten sheets read this evening) and her brief of the same day. Replaces `FLEET.md`'s one-sheet model; `FLEET.md` stays as history.*

Laurie, 12 Dec: "treat it like you are part of a structure, a company of like 250 people like Sponge, where there's all of these really important pipelines that must be followed and that work, that create good work. So I don't want you to just build stuff and ask me to look at it. I want you to build stuff and for it to be then tested as far as possible."

And the direction: "move from feeling like we've made a wireframe of a launcher for a few kilobytes ... towards a more finished feeling launcher that is more all-encompassing and does some clever stuff with the remote and does some fun things with what it can connect to in terms of online data sources." Still "light as hell, thinking about aerogel wherever you can." Lean "a bit more, not too hard" on the Lottie sensibilities: each shape has its own way of moving and its own eye rules; the hard cut on the jump. Delineate child from adult. Teenage Engineering as a second reference. In the long run, repeatable onto Chromecasts.

## 1. What the workbook says

Ten sheets. Nine are the same pipeline at three tiers (Custom, Custom Plus, Custom Premium) and three lengths (1, 2, 3 minutes); only the hours change. The tenth, Microjoys, is the Bronze short form: thirteen steps, five pieces a batch.

The long form, every tier:

| Phase | Steps | Gates |
|---|---|---|
| 1.1 Setup | Kick-off (VD, MD, LE) → Design spec (LE) → Mood board (VD) → **three reviews** (VD, MD, QA) → fixes → **RELEASE** → CLIENT REVIEW → amends → **RELEASE v2** | Two releases, one client review |
| 1.2 Animatic | Script (LE) → workshop → **Script QA** → RELEASE → client → animatic build → **four QA passes** → fixes → RELEASE v1..v2 → **CLIENT APPROVAL** → assets → **four Asset QA passes** → fixes → RELEASE v3..v5 → client | The approval gate sits here, before assets |
| 1.3 Animation | Build (MD) → **four Build QA passes** → fixes → RELEASE v1..v3 → client reviews | Three releases |
| 1.4 PM | Throughout | |

Hours by role at Custom, 1 minute: Visual Designer 23.75, Motion Designer 17.5, LE Designer 13.6, QA 2.5, PM 3.75. The client's review windows are the largest number on every sheet. Premium adds designer hours, never QA hours: QA is a fixed, non-negotiable 2.5 to 3.5 hours per job, and it happens **four times** at each build stage, by four different roles.

What the studio takes from this: **nothing ships that only its maker has seen.** Every build is reviewed by four pairs of eyes with different jobs. The client sees releases, not drafts. Amends are a step, not a surprise.

### 1b. The full scour (12 Dec, evening; every cell of all ten sheets, formulas and names included)

Ratios, not hours, are what carry over. Hours are a studio's money; ratios are its habits.

**How the tiers actually differ.** Only two cells make a tier: Asset Creation and Build Animation. Custom 1×, Plus 1.5×, Premium 2× (7.5 / 11.25 / 15 h at one minute). Length scales the same two cells 1 : 1.5 : 2. The client-amend passes scale harder: Plus 2×, Premium 3× of Custom. **QA time never scales with tier**: 0.5 h a reviewer at one and two minutes, 0.75 at three, on every sheet. A Premium job gets twice the build and the same four half-hour QA passes. For us: a Gold strand buys build time and amend time, not longer QA. The QA lists stay the same length whatever the ambition.

**Where the time goes** (internal hours only):

| | Custom 1 min | Premium 3 min |
|---|---|---|
| QA and reviews | 19% | 10% |
| Fixes and amends | 26% | 32% |
| Build, setup, PM | 55% | 58% |

A quarter to a third of all work is fixing and amending. The studio plans for that: every RELEASE line in a strand's plan has an amends step after it, and that step is not optional padding.

**The fix pass is twice one QA pass.** Four QA at 0.5 h, then one fix pass at 1 h, every time. Rule of thumb for us: reading the four lists takes half as long as acting on them.

**The client waits four times longer than the team works.** Custom 1 min: 61 internal hours against 240 hours of CLIENT REVIEW (22.5 h, three working days, each) and CLIENT APPROVAL (15 h, two days, each). Eleven RELEASE lines a job, every one 0 h and owned by PM: a release is a decision, not work. The animatic alone goes out five times (v1 to v5). For us: Laurie sees many small releases, and the studio never waits on her to continue; it moves to the next strand.

**Setup is flat.** Kick-off 0.5 h × three roles; Design Spec Overview 3.75 h (half a day) at every tier and length; mood board 1 h. The spec takes half a day whatever you are making. Our specs 011 to 016 get the same half-evening each, no more.

**Script before pictures, all three roles in the room.** Script workshop: LE, VD and MD each get the same hours; Script QA follows; the script is RELEASED and client-reviewed before any animatic. For us: the words on screen (copy list) are written and QA'd before anything is drawn. The LE-copy list goes first, not last.

**Project management is a flat half-day** on the long form and **"20% PM time"** on Microjoys. For us: the release note, tag, undo line and log are the PM 20% of a Bronze batch, budgeted, not squeezed.

**Microjoys has four tiers, not one.** Bronze, Silver, Gold and "Frames setup", all ×5, thirteen steps each. Totals 24 / 33.5 / 48 / 18.5 h. Only two reviewers (Visual Designer and Motion Designer, "MG"), no QA role, no LE, no client review, and **Storyboard QA comes first, before any asset exists.** Silver buys fix time, not build time (fixes 2 h against Bronze's 0.75, build 7.5 in both); Gold buys build (11.25) and fixes (3.75); Frames is the lightest (3.75 build). For us: a microjoy batch is reviewed by two roles, not four, and it starts with a storyboard check: the numbers of the moment (frames, hang, easing) are read before a line of Java.

**Oddities, for honesty's sake.** "Anamatic" on every sheet; defined name `CostGrpup`; task 1.1.3 lists itself as its own predecessor; the Setup's CLIENT APPROVAL (1.1.17) sits at the bottom of every sheet, out of order; Custom 1 min still says "Record Voiceover (needs updating)" and charges it to the client rather than External; Microjoys' step 1.10 reads as 1.1 (a float lost its zero); Premium 1 min's stock-media price formula is broken (`#REF!`). The cost columns all point at a parent pricing workbook that is not here (names such as DayRate, GPPercent, SignOffCheck, myMJ01–04, myAnim01–10, myBS01–10). Created by Adam Read, 26 Sep 2022; last saved by Laurie, 6 Nov 2023. None of this matters to gra-phene; it is noted so nobody treats the sheet as scripture.

**Six rules the studio adopts from the scour**, on top of the four-eyes rule:
1. Build time scales with ambition; QA time does not. The four lists are fixed length.
2. Budget amends at a third of the build. A RELEASE without a planned amends step is not a plan.
3. A fix pass costs two QA passes. Schedule it.
4. Copy first: the words are QA'd before the drawing starts.
5. Microjoys: two reviewers, storyboard numbers checked before code.
6. Releases are decisions, many and small; the studio never idles waiting for the sofa.

## 2. The studio, cast

| Sponge role | Here | Does | Never |
|---|---|---|---|
| Client | Laurie, on the sofa | Sees RELEASE notes; amends from the sofa; CLIENT APPROVAL only where section 4 says | Is asked to review drafts |
| Project Management | This chat (the code instance) | Briefs, gates, release notes, the one voice to Laurie | Builds on unreviewed work |
| LE Designer | A small Claude helper | Writes what a piece says or teaches, in words, before anything is drawn | Writes code |
| Visual Designer | A small Claude helper, Laurie's taste, the design system | Shapes, colours, sizes, as numbers; keeps the token set | Decides look alone against Laurie's rules |
| Motion Designer | A Claude builder | Turns a storyboard of numbers into Canvas code; owns the per-shape motion rules | Invents motion not in the measured rules |
| Engineer | A Claude builder | Plumbing: listeners, keys, intents, network, bytes and RAM | Adds a library |
| QA ×4 | Four small checkers: Visual, Motion, LE/copy, Engineering | Each reads the build against its own list (section 5) and says pass or fail with evidence | Fixes anything |
| External | The Shard (`qwen3:14b`, thinking off) | Bulk first drafts: copy variants, test lists, idea lists, script skeletons | Ships unchecked |
| Rigs | The virtual telly (`emulator-5584`), then the stick | Frames, bytes, RAM, heat | Are trusted without the numbers |

Cost rule (Laurie's plan limits): at most five Claude helpers per batch, Sonnet or Haiku for helpers and checkers; one Opus-class pass only for the final squeeze of a big strand. The Shard drafts in bulk when awake; it hibernates and does not wake over the network (BIOS; `shard/power/README.md`), so **the power button is step 0 of any Shard batch.**

## 3. Tiers

| Tier | Size | Example | Steps |
|---|---|---|---|
| **Bronze** | A microjoy: one moment, tens to a few hundred bytes | A glance, a note, a line of copy | The thirteen Microjoys steps (`FLEET.md`), five a batch; two reviewers (Motion, Visual); storyboard numbers checked before code |
| **Silver** | A feature: one evening, under 1,500 bytes | Now-playing line; app switcher; the chosen one's colourway | Setup → Build → four QA → fixes → RELEASE → amends |
| **Gold** | A strand: several evenings, a spec of its own | Music across three apps; the finished look; the remote | Full long form, with CLIENT APPROVAL at the animatic stage (a storyboard or a fake build on the virtual telly) before assets and build |

## 4. Gates and who signs

Laurie's words: build it, test it, don't make her look at every step. The law: she leads look, feel and motion.

| Gate | Signed by | Laurie's part |
|---|---|---|
| Spec RELEASE (Silver, Gold) | PM, after LE + VD + QA reviews | Gets a five-line note; may amend; work continues meanwhile |
| Animatic / CLIENT APPROVAL (Gold only) | Laurie | A storyboard as numbers, or a fake build on the virtual telly mirrored to the Mac. She says go, change, or cut. Only look-and-motion strands have this gate |
| Build RELEASE | PM, after four QA passes and the rig numbers | Installed on the stick with a tag `on-stick-<date>-<n>`, an undo line, and a release note in `RELEASES.md`. She reviews from the sofa; amends are the next Bronze |
| Anything in the law | Laurie, in words, first | Mains, firmware, debloat, a third internet request, a new permission that is not reversible by one adb line |

**Default for look changes she has not seen:** ship behind a build flag that is off in the stick build and on in the virtual telly build, until she has looked. The pale-day sky is the first case.

## 5. QA: the four lists

Every build. Fail on any line. Evidence is a number or a screenshot, never "looks fine".

**Engineering QA**
- Bytes: `wc -c app/build/gra-phene.apk` under 43,008; the delta recorded.
- `apksigner verify` passes; `sign_v2.py` used.
- Virtual telly: 0 frames at rest for 60 s (`tools/telly_test.sh`); frames per key as the storyboard says; no crash in logcat.
- Stick: PSS under 24 MB on screen, under 10 MB in background; frame time under 16.7 ms; `thermalservice` read.
- No allocation inside `onDraw` (code read, plus `dumpsys meminfo` steady over 100 presses).
- Every new permission or grant has an undo line in the spec.

**Motion QA**
- Every gesture traces to a numbered rule in `design/HANDOVER_DESIGN_GRAPHENE_2026-12-03.md` §1b or a measured line in `design/motion-sheets/measurements.txt`.
- Rigid shapes: height within 4% of rest. Eyes act first. One mover at a time. Blink 5 frames. Ends in stillness.
- Per-shape rules respected (section 7).
- Started by a person, or by one of the allowed moments (coming back, the minute tick, the weather).

**Visual QA**
- Reads at ten feet: type at or above 26 px; 7:1 contrast on words.
- Uses the token set, no new hex outside `Theme.java` and the person colours.
- Kids' side and grown-up side tell apart without reading (section 7).
- No image, font or audio file in the APK.

**LE / copy QA**
- Every line a five-year-old could read aloud; no "Amazon"; no fake live state; data shows its age.
- Honest failure states drawn (offline, no permission, nothing playing, app missing).
- Whatever a child can find is the kids' side.

## 6. The programme: strands

Order chosen by the PM from Laurie's 12 Dec brief; she may reorder. Each strand gets its own spec number when it starts.

| # | Strand | Tier | First release |
|---|---|---|---|
| S1 | **Colourways and the minimal shelf.** Keep the chosen person's figure gone (Laurie: good). The person's colour alone says who is on: tile border, ring, name pill. The Land removed. | Silver | This week |
| S2 | **Music the launcher knows.** SmartTube, NTS, Bandcamp as players: now-playing line, remote keys, background play. NTS and Bandcamp on Uncle Lol's shelf only. | Gold | Spec 011 |
| S3 | **The app switcher.** A real way to move between open apps from the launcher, honest about what "open" means on this stick. | Silver or Gold, after research | Spec 017 (012 became Home, Back and the people) |
| S4 | **Per-person shelves.** Football games (`no.mwmai.usm2.debug`, `no.mwmai.pcleague.debug`) on Sam's shelf only; music on Uncle Lol's; the children's shelves chosen with them. | Silver | With S1 |
| S5 | **The finished look.** Token set, moon redesign, child/adult delineation, Teenage Engineering restraint; fed back into the design system. | Gold, CLIENT APPROVAL on a fake build | Spec 013 |
| S6 | **Per-shape motion.** Each shape's own jump, sway and blink rate from the measured files; the hard cut on the jump; eyes rules per shape. | Gold | Spec 014 |
| S7 | **The remote and voice.** Pro remote buttons, every key that reaches us, the controller; voice via the Shard revived. | Gold, after a ten-minute key test | Spec 015 |
| S8 | **Of its place.** Seasons, what to plant, tides, moon, chosen for calm; baked where possible, fetched within the two-request rule unless she lifts it. | Silver pieces | Spec 016 |
| S9 | **Elsewhere.** Keep the code portable to Chromecast / Google TV: no Fire-only calls outside `HomeService`. | Rule, not a strand | Ongoing |

Research for S2, S3, S5, S7 and S8 came back the same evening: `research-2026-12-12/` (drafts until the checker's verdict). What it changes, in one line each:

- **S2 music:** feasible and partly measured. SmartTube and NTS both publish playback sessions (seen on the stick, state 3). The grant is `cmd notification allow_listener` from the Mac, which exists on this Fire OS. Bandcamp is unproven on a D-pad; it keeps its tile on Uncle Lol's shelf but makes no promises. First build: a listener class that does nothing, a read on coming back, one honest line, transport controls. Spec 011.
- **S3 switcher:** there is no honest "running" on this stick without root. The switcher becomes a **"Back to" row**: what gra-phene opened, in order, resumed by the plain launch intent, plus a playing mark from S2's sessions. Optional: `GET_USAGE_STATS` over adb to see apps opened from the stock home, tested first. Spec 012.
- **S7 remote:** buttons 1 and 2 never reach a running app; mic, finder and backlight are closed. The riches are the ordinary keys (Play/Pause, Rewind, FF, Menu, Channel up/down per Amazon's own doc) and their timing. The Pro remote's ten-minute `getevent` test still decides button use as a launcher opener. Voice stays a separate project. Spec 015 shrinks to "keys and timing".
- **S8 place:** tides from Open-Meteo marine (Severn-scale, ~1 KB) or local harmonics; soil temperature at 6 cm inside the weather call as the "sow now" gate; a hand-written baked calendar under 3 KB; aurora Kp as a rare moment. Every new host beyond weather and Wessex needs Laurie's yes first. Spec 016.
- **S5 look:** token roles, three type sizes, 5% safe area, 6 px ring; kids warm and saturated, grown-ups cool and desaturated; TE's lesson is one idea per screen and a fixed control-to-meaning map; moon as two flat discs, 8 phases. Spec 013 opens with a fake build for CLIENT APPROVAL.

## 7. Standing design rules the studio holds

- **Shapes:** Dillian triangle, Leilani circle, Sam square, Uncle Lol quarter-circle. Rigid. Each has its own colour (`GridView.P_COLOUR`), its own note (`Sound`), and will have its own blink rate and sway (S6; the measured medians: circle blinks every 2.2 to 2.6 s, square every 6.4 to 6.8 s, triangle about 3.3 to 7.2 s, quarter-circle about 5 to 6.6 s).
- **The child side and the grown-up side** must tell apart at a glance: by colour temperature and size of things before anything else. Numbers come from S5.
- **Zero frames at rest**, one drawing a minute for the clock. Motion starts with a person, coming back, the minute, or the weather, and ends in stillness.
- **Two internet requests** twice an hour. A third needs Laurie's yes.
- **No "Amazon" on screen. Measured, not claimed. Reversible. Honest.**

## 8. Release log

`specs/RELEASES.md`, one block per stick install: date, tag, bytes, PSS, what changed, what Laurie may want to amend, the undo line.

## 9. Open with Laurie (not blocking)

1. Sign-off default (section 4): QA-passed builds go to the stick without her look, look-changes behind a flag until she has looked. Say if she wants it tighter.
2. Pro remote: owned, paired? The key test is ten minutes with her at the telly.
3. The two football games are debug builds of community rebuilds; the USM2 one carries USM 2's own data, so law 3 asks whether she owns USM 2.
4. The first two strands this fortnight: S1+S4 (shelves) and S2 (music), with S3 as soon as its research lands. Say if she'd rather lead with look (S5/S6).
