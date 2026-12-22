# Stargazing QA on the real stick, 21 Dec 2026

Tester: side session (drives the stick, takes stills, edits nothing).
Stick: 192.168.0.182:5555. Stills are JPEG q85 in this folder.

## How to repeat (tools are in the session scratchpad, not the repo)
- Enter: gra-phene in front, on the home screen with a person selected. Press **Up, Up, OK** (D-pad). First Up goes to the day line, second Up opens the big sky, OK on the big sky at night (sun below -6 deg) calls `gaze()` (GridView.java:2086). Wait about 4 s.
- Builds 20:15 and later, home screen with the sky mark focused (ring under the clock): **OK, OK** (first OK opens the big sky, second enters stargazing). Leave: Back (big sky), Back (home). Menu toggles Earth and stars.
- By day OK does nothing there (starry() false). It is night now (19:30).
- Home key did NOT bring gra-phene back at 19:25 (stock home stayed). `am start -n tv.graphene/.MainActivity` did. Known open issue (CLAUDE.md amendment 40).
- Holding a key: `adb shell input keyevent` cannot hold. I wrote a tiny dex (`/data/local/tmp/inj.dex`, class `Inj`, run with `app_process`) that injects DOWN, sleep, UP through InputManager as shell uid. Example: `CLASSPATH=/data/local/tmp/inj.dex app_process / Inj d:23 s:1000 u:23` holds OK for 1 s. Works (thrust moved the comet).
- Controller: `/dev/input/event5` is the Pro Controller (Android device 6). It has ABS_X, ABS_Y, ABS_RX, ABS_RY, range -32767..32767, flat 500. `sendevent` to it is **Permission denied** (root:input, shell is in group input but SELinux blocks). `/dev/uinput` opens read/write for shell (a virtual pad is possible with a native program, not tried). The same dex can inject a joystick MotionEvent (source JOYSTICK, AXIS_X/AXIS_Y, device 6): `Inj j:0.8:0:1500` holds the stick right for 1.5 s then centres it. Not yet tried against the app, no build with stick steering seen yet.
- Stills: `adb exec-out screencap -p`, then `magick ... -quality 85`.

## Builds seen (lastUpdateTime of tv.graphene)
1. 19:23:58 (start; small ring comet, bottom strip "Comet . 35%")
2. 19:28:03
3. 19:30:08 (adds "tap OK . let go" hint)
4. 19:32:45 (green cone comet, speed picker with no number)
5. 19:36:51
6. 19:52:24 (Menu toggles Earth and stars)
7. 20:15:53 (small ring comet again, orange tail; "The Sun" label on the blue dot; joystick chevrons)
Each install killed the app and left the stock home in front. Seven builds in 52 minutes.

## Ranked faults (updated 20:24)
0a. (medium-high) Build 20:15:53: the comet is a ring about 14 px wide, halo about 40 px, tail about 30 px (r6-03-stick, full size). Builds 19:32 to 19:52 had a head about 40 px with a 100 px green cone (r1-15). On a TV at ten feet the new one is easy to lose. It is also orbiting inside Orion, nothing else there to help find it.
0b. (medium) Build 20:15:53 labels the blue-green dot "The Sun" (r8-rel35-t02). The dot looks like Earth, and the earlier builds treated it as the way back to Earth ("near" label with dots, r2-90). One of the two is wrong or at least confusing. No Sun is drawn at night otherwise.
0c. (medium) At 333% the comet is caught by the first star it meets within 2 s and circles it for the whole 30 s I watched (r8-rel333-montage, Deneb). It does not roam. At 35% it did leave open (r8-rel35-montage).
0e. (low-medium) Back on the home screen at 20:23 the sky pill says "20:16 . clear" while the clock says 20:23 (r9-final-home): the pill keeps the time the sky was last viewed instead of "Now". Earlier at 20:16 it said "Now . clear". Possible stale label.
0f. (positive, high) Lost-comet cues exist in build 20:15:53. After a tap at about 40% the comet flew into empty sky (r10-01-ff1-later, r10-12-recall left half): a word "near", "far" or "very far" grows as it goes, dots lead to the blue-green dot at the screen edge, and a small "↓ The Sun" label sits at the left edge. Recall = Back, OK (2 presses); the comet is back circling a star at once (r10-12 right half). Open question: nothing tells you what the dotted path leads to (Earth or the Sun?), see 0b.
0g. (positive, medium) A capture does get a card for planets: at the end of r11 the comet reached Venus and a card appears: "Venus / a planet / the brightest thing in the sky after the moon" (r11-06-stick-home, bottom two frames), with the "near" pointer still showing. Stars (Orion, Pollux, Deneb) gave no card in my stills. Same run: a stick held down-left for 6 s moved the comet from "far" to "near" the blue dot, so the stick does steer a free comet (medium). But that run began with an unexplained exit to the big sky and a voice screen ("Microphone is On", "listening", frame 2) that I did not ask for: either another session was driving the stick at the same time, or FF presses on the big sky trigger it. Not repeated (low).
0d. (positive, medium-high) Joystick injection works: a stick pushed left, up, down or diagonal shows a chevron beside the comet pointing the same way (r5-25-stick-dirs). Whether the stick can pull a bound comet off a star I could not show: the comet stayed in Orion and then at the Swan through 5 s of stick-right (r6-07).

1. (medium) At 333% a free comet is re-caught at once by the nearest star, so a release hops it from star to star and it never roams. Filmstrip r3-39: tap at 333% frees it from Orion, within about 1 s it is circling Pollux, and stays there for the 5 s I watched. At 35 to 200% it left to open sky. Nothing on screen says "caught by Pollux". This also means: the fast comet is not lost in this build, it is stuck. Build 19:52:24.
1b. (medium, open) A 60 ms OK tap about 3 s after a speed change did not release the comet on build 19:36:51 (tested twice, r2-70-wait-test: 3 s wait no release, 9 s wait released). On build 19:52:24 I could not repeat it cleanly because of the re-capture above (r3-24-swallow-x3). Treat as unproven on the new build.
2. (medium) Nothing tells you when the comet is bound to a star or the Moon. In r2-30..34 a 3 s thrust only slid the comet around the Swan star, no text, no change of camera. A person would think it is stuck. Needs a "caught by <name>" line or a cue to tap OK to let go (the 19:30 build had "tap OK . let go", later builds do not show it).
3. (medium) Entry orbit at night sits right beside the Moon icon (r2-40, r2-50): the comet is easy to mistake for orbiting the Moon, and the Sun is never drawn. Not wrong if it is the Sun's orbit offset, but nothing explains it.
4. (high) The music card (x1424-1808, y54-270) sits on top of the star map and covers labels: Altair, Vega, "the Swan", the Plough. r1-13, r2-11.
5. (medium) No number for the comet's speed in the newer build (19:32 onward): only `<<  comet  >>` while pressing. You cannot read 35% or 333% from the screen. The 19:23 build showed "Comet . 35%" always. r1-15, r1-22.
6. (medium) Frame rate in the star map: about 30 frames a second, p50 61 ms, 100% janky by Android's measure (build 19:36). Not smooth to the eye of gfxinfo, I did not judge it by eye.
7. (fixed in build 19:52:24, high) From Earth, Menu now returns to the star map with the comet still where it was (r4-14-earth-sheet). Before 19:52 you needed Back, then OK on the big sky (r1-08 to r1-11). OK on Earth shows "Bristol 7 deg, clear" (r4-11).
8. (low) Bottom text sizes: "near", "Comet . 35%", "tap OK . let go", "Menu . Earth" are 22 to 24 px (old build). The "near" label in r2-52 is about 18 px.
8b. (medium) Builds from 19:32 on show no controls text at all while the comet is in orbit (r3-enter-5): no "tap OK to let go", no Menu or Back hint. The 19:30 build had "tap OK . let go", "Menu . Earth", "REW . slower", "faster . FF" (r1-13). A person who has not been told has nothing to go on.
9a. (low, n=2) The controller's + button (BUTTON_START 108) takes you from the stars to Earth but does not take you back; the remote's Menu does (r4-35-start-menu). Looks like the START to Menu mapping only works while "gazing" (GridView.java:4841), and Earth is not gazing. Also: once (r4-24) OK on the big sky did not enter within 6 s.
9. (medium) Home key does not return to gra-phene after an install or at the stock home (known).
10. (low) A yellow dot sits on the "tap OK . let go" hint (r1-13).
11. (fixed in 19:52 build) Earth screen said "in 1 hour" at 19:30 (r1-10); r4-11 says only "7 deg, clear".

What works (high): enter by Up, Up, OK; Back leaves one level; Menu goes to Earth; Back then OK re-homes the comet in 2 presses (that is the recall); tap release at 35, 100, 200% leaves the Sun orbit and stays in view; a blue-green Earth dot and, when far, a "near" label with dots lead back (r2-52); speed 0% is a full stop; REW and FF step 5%.

## Round 1 (19:25 to 19:48), builds 19:23:58 to 19:36:51
Three installs landed mid-test and each one killed gra-phene and left the stock home in front (r1-19). Tests spanning an install were thrown away and redone.

- Enter: Up, Up, OK works every time (6 of 6). Back from the star map goes to the big sky (r1-14), not home. Menu goes to Earth (globe) (r1-07, r1-08), confidence high. A first Menu at 19:27 landed on the stock Fire TV menu (r1-04) but a build was installed at 19:28:03, so I take that as install damage (low).
- Comet at rest in orbit, build 19:23: ring about 28 px across with a short red trail, at (1083,778), no Sun drawn anywhere (r1-00). Build 19:32+: comet head about 40 px with a green cone tail about 100 px long and a soft halo about 95 px across (r1-15, r1-17). Much easier to find. High.
- Thrust, 1 s hold of OK, build 19:23: comet moved and the whole camera jumped from the first view to another part of the sky (r1-01 to r1-03). Not repeated yet with 3 s.
- Release by short tap (60 ms), build 19:30 to 19:36:
  - 35%: left orbit, ended near Cassiopeia after 30 s, still in view (r1-rel35-montage). High.
  - 100%: left orbit, in view at 2, 10, 30 s, camera follows it (r1-rel100-montage). High.
  - 200%: left orbit, in view, Earth dot visible in all three stills (r1-rel200-montage). High.
  - 333%: at 2 s it was beside the Moon; at 10 s and 30 s it sits next to the Moon with the same stars behind it, so it was caught by the Moon and is now orbiting it (r1-rel333-montage, r1-27). Medium: nothing on screen says "caught".
  - So far the comet did not get lost. The new build keeps the camera on it and shows a small blue-green Earth dot you can fly back to.
- Speed keys: FF (keycode 90) +5% a press, REW (89) -5%. While pressing, a picker shows `<<  [comet icon]  >>` at the bottom, with no number (r1-15, r1-18, r1-22). The old build (19:23) showed "Comet . 35%" permanently; the new build shows no number at all that I could find. Fault, medium.
- Speed 0: after 70 REW presses the picker shows, the comet stays beside the Moon. Release tap at 0% changes nothing in 15 s (r1-27 sheet). So 0% is a full stop. Medium.
- Performance in the star map (build 19:36): `dumpsys gfxinfo` after reset, 12 s: 365 frames (about 30 a second), 100% janky, p50 61 ms, p90 65 ms. Thermal: CPU 40.8, GPU 29.8, skin 29.9 C (read-only). App PSS 221 MB (budget in the constitution is 32 MB; the 32 MB figure may be old). Medium.
- Text: new build bottom strip is gone in orbit, only the picker shows. Star names are serif, about 28 to 32 px high letters, fine. Old build "Comet . 35%", "REW . slower", "faster . FF", "Menu . Earth" about 24 px type. Medium.
- The music card covers star labels (r1-13, r1-rel35-t10: Vega, Altair, Swan partly hidden). High.

## Rounds 2 to 4 (19:37 to 20:16, clock times approximate), builds 19:36:51 and 19:52:24
- Aim (D-pad) while the comet is bound to the Moon or a star: nothing visible changes (r2-01-aim-sheet). While the comet is free, holding Left for 1.5 s swings the tail and bends the path over about 3 s (r2-15-aim-flight-sheet). The only aim cue is the tail direction. A small chevron beside the comet shows during thrust (r2-31, r4-42). Medium.
- Thrust, 1 s from a free comet (r1-02) and 3 s while bound (r2-35): while bound, thrust only slides the comet round its star. Free, a 3 s hold carries it far across the sky and the camera pans with it (r4-46 frames 3 and 4); after release it drifts back and is caught again by the Twins within 5 s (frame 6). So in 19:52 a free comet does not keep momentum for ever, it is pulled back to the nearest star. High on the sequence, medium on the cause.
- Long flight at about 183% (r3-42-long-flight): the comet circles one star (Pollux) for about 100 s, then drifts to Saturn's side of the sky. It was never off screen. Earth dot visible in every frame but one.
- Where the comet starts: on the big ring (the horizon wheel), near the Twins and the Moon, not at a Sun. There is no Sun drawn at night. Medium.
- Capture: a comet passing a star is caught and circles it (Orion, Pollux, the Swan). The screen says nothing when it happens. High.
- Joystick: injected a stick up (r4-06) and stick right/left (r2-24, r2-85) with the Inj tool on both builds. The comet was bound to a star every time, so I cannot say if the stick steers. The checkout has joystick code (GridView.java:388 onGenericMotionEvent) but I saw no clear effect. Needs a free-flying comet with nothing near; open.
- Controller keys: L1 and R1 mapped to REW and FF only while gazing, not tested live on a gazing screen (the R1 test ran on the big sky by mistake, r4-24).
- Performance: build 19:36, 12 s: 365 frames, p50 61 ms, p90 65 ms. Build 19:52, 15 s: 517 frames (about 34 a second), p50 53 ms, p90 57 ms, 100% janky by Android's rule. Thermal: CPU 40.792, GPU 29.795, skin 29.854 C at both 19:44 and 20:14, identical to three decimals, so the thermal service is probably handing back a cached value; /sys/class/thermal is not readable from the shell. Treat temperature as unmeasured. Medium.
- Build 20:15:53 entry: from the home screen with the sky mark focused (ring under the clock, "Now . clear" pill) OK opens the big sky, a second OK enters stargazing (r7-03). Back from stars goes to big sky, Back again goes home. Performance on this build, 12 s in the star map: 457 frames, p50 48 ms, p90 53 ms, 100% janky; PSS 223 MB.
- Entry reliability: Up, Up, OK worked 9 of 10 tries; the one failure was straight after an install (r3-enter-1, landed on Dillian's shelf film). Back from stars always gives the big sky. Back from the big sky gives home.
- Text: "near" (the way-home label) x-height 14 px, about 26 px type, passes. The Earth chevron under it is clipped by the bottom edge of the screen (r2-90). Star names fade to low contrast when far (Deneb, Rigel, Procyon in r3-enter-5): hard to read at ten feet.

## Round 14 (about 20:40, build still 2026-12-21 20:15:53 — parent's newer builds e16286e / 046d NOT installed)
- `input joystick motionevent MOVE x y` works (rc=0, app reacts). Confidence high.
- Half stick (0.4 right) for 3 s: white ">" aim chevron by the comet, comet stays in orbit, no exhaust, no push. Still: `t3half-sheet.jpg`. Matches the brief (a). Confidence high.
- Full stick (1.0 right) for 3 s on a bound comet: red/orange exhaust, comet leaves the star, then is re-caught by the nearest star within ~3 s. Still: `t2stick-sheet.jpg`. Cannot say it moves further than held OK: the nearby stars catch it. Confidence medium.
- Held OK 3 s (after a 60 ms release tap): chevron "^" and strip with small comet between « » arrows appears after the release; comet re-caught by the Plough. Still: `t1ok-sheet.jpg`. Confidence medium.
- Note: Back from the stars goes to the big sky, Back again to home; one trial run left Stremio in front (the Stremio window opened from an earlier OK on home); Back x2 returned to gra-phene.
- NOT tested this round (waiting for new builds): free-comet 3 s comparison on the new build, Earth sign dots, named-star name persistence, wordless strip at rest, 333% tap timing.

## Round 15 (about 20:45 to 21:05) — parent says build 20:15:53 IS 046d (6678919). Screen recordings from the stick (screenrecord, 1 frame/s grids; stills were too slow at 4 s each)
- (2) Strip with no key: right after entering stars (OK pressed ~7 s earlier, no other key) the wordless strip (« comet ») was showing (`s2-entered.jpg`). A few seconds later it was gone (`s3-later.jpg`). Medium: could not time it exactly. Strip does show at rest just after entry.
- (3) Earth sign: blue disc was on screen in every shot, so the edge sign was not seen. NOT tested.
- (5) Release, 35%: tap at ~2.5 s; comet looped/wandered about 5 to 6 s, then was caught by Saturn (capture card "Saturn / a planet / planets shine steady, stars twinkle"). One try. `q35a-grid.jpg`. Medium.
- (5) Release, 333%: tap, comet leaves the Moon with exhaust and the strip shows, then flies free for at least 4 to 5 s across the sky with no re-capture in that time. One try. `q333a-grid.jpg`. Medium. This is different from the 1 to 2 s re-catch seen on older builds: on this build "let go" does leave.
- (5) Release, 100%: INVALID run (the key script left the app on the big sky, `q100a-grid.jpg`). Not done.
- (1) Names: when Saturn's card showed, Capella, Aldebaran and Schedar stayed on screen at +1 s (`q35a-grid.jpg` last frames). The 4 s and 8 s checks not done.
- (4) Menu on Earth: NOT done.
- Only one try per speed, not three. Setting speed by keys takes about 60 s, so runs are slow.
- Script slip: my script pressed OK from the home screen once and opened Uncle Lol's shelf, plus 80 REW/FF keys went to it. No harm seen; Back x3 returned to home.
