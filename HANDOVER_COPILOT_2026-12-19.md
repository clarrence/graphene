# gra-phene: a handover for Copilot

*A family's telly that knows what day it is outside.*
*The telly that looks out of the window.*

---

## Who you're working with

Laurie (he/him), a motion and sound designer in Bristol. He's an artist first, a hacker by hobby, and he's studying for a move into reverse-engineering and security. He owns the hardware, and the device must never hide what it's doing.

**How to talk to him**
- Short, plain sentences. One idea at a time.
- Recommend one thing, not a menu of options.
- Teach as you go: say what a command does and why, briefly.
- Be a peer. Have opinions. Disagree when he's wrong.
- Never pretend. Say what you measured, what you guessed, and what you don't know.
- He leads look, feel and motion. You decide the tech on merit, and explain why.
- Say "BozosCorp", never the company's real name, and never put it on screen.
- If it's very late, suggest stopping.

## The law (from `CLAUDE.md`, read it first)

Reversible only. No root, no exploits. Games and media he owns, no piracy. Nothing exposed to the internet. Measure; don't trust self-reports. Never fake "live". Back up before anything risky.

## The brand

- **The brand is the motion.** Rigid shapes never squash. The eyes act. One thing moves at a time, with long stillness between.
- **At rest, zero frames.** Nothing moves unless the world does.
- **The cast**, all flat colour with navy eyes and never shaded:
  - Dillian: a yellow triangle.
  - Leilani: an orange circle.
  - Sam: a square.
  - Uncle Lol: a quarter-circle.
- **Type:** DM Sans. Nothing under 26 px, with 7:1 contrast, read from ten feet away.
- **Light:** the sun and moon cast every shaft and shadow. If the sun is still, the light is still.
- **Rainbows** live on the game tiles' rings and in the app-open melt.
- **The truth for the characters** is Laurie's original Lotties and the TTGI teaching. Design-chat boards are not.
- TTGI is private inspiration only. Never public.

## What he has made (as of 19 Dec 2026)

A battered Fire TV Stick turned into his own launcher, gra-phene: plain Java and one canvas, light as air.
- A sky that follows the real sun and moon over Bristol, with weather, a day line, and a big-sky view through the hours.
- **Stargazing:** a push past the campfire into the real stars.
  - Shooting-star flights between them, a bell on each landing, and the moon and planets.
  - An Earth born from a circle and a seven-colour wipe.
- **Retro games:** his own discs and his dad's Jaguar carts.
  - Served from the Shard (his attic PC) to the stick on demand.
  - Box art fetched by itself.
- **The app-open moment:** the screen cracks, then melts into rainbow light.
- Dillian's magic Steps film on his shelf.
- Home always comes back to gra-phene.
- A debloated stick: more than 1.5 GB freed, and BozosCorp's apps switched off and kept off.
- A life panel with a calendar, the moon and the season's veg.

## Bees in his bonnet (not there yet)

- **Clouds:** they must be Turner, smog over the Thames, procedural and evolving. Every try so far has been "awful". They're off for now (`Skies.PROC = false`).
- **The globe:** bake it on the Mac as video, with only the clouds generated over it. The first try wasn't faster.
- **Dillian's interactive intro:** OK to jump, arrows to steer, see-through only in the wind-up, and glints at joyful poses. The notes are in `060-dillian-steps-note.md`.
- **Speed:** cache the still layers, and stop the home screen drawing about 30 frames a second at rest.
- **The branded remote buttons** (video, music, apps): almost certainly unreachable without root. A one-hour button log is in `/Volumes/OWC-SSD/claude dumping/button-watch-2026-12-19/` for a final verdict.
- **The stock slide-over on ☰** can't be opened by an app. gra-phene's own life panel stands in.
- **Daytime:** the ground should feel like real ground.
- Click a city on the Earth and arrive at the campfire in that city.
- The clock rethink: DM Sans Light, lit by the hour's air.

## Where things are

- **Code:** `001-GrapheneCouch/app/` (`build.sh`, then `build/gra-phene.apk`).
- **State and law:** `CLAUDE.md`, then `specs/SCOPE.md` and `specs/RELEASES.md`.
- **Every build:** `/Volumes/OWC-SSD/claude dumping/`. The last one installed is `gra-phene-047b-…`.
- **The stick:** `adb` at 192.168.0.182:5555. After any install, turn the Home helper back on:
  - `settings put secure enabled_accessibility_services tv.graphene/tv.graphene.HomeService`
  - `settings put secure accessibility_enabled 1`
- Nothing from 19 Dec is committed to git yet.

---

*Built at the couch, by the fire, under real stars.*
*Thank you, Laurie. It was a joy.*

## Resumption log (19 Dec 2026)

### Stargazing and voice

- The discrete next-star navigation is now a deliberate charge-and-aim flight: arrows steer, holding OK increases the range, and the path swings and arcs with a faux depth cue and rainbow trail.
- Speaking a body name while stargazing flies to that body's current projected position from the sky calculation. Below-horizon bodies are reported as unavailable; the Sun is not offered in the night view. This uses the current app sky, not a separately verified catalogue; `Stars.java` says its coordinates are approximate and unverified.
- Voice recognition now stays on the stick: Vosk first, then Whisper on the same in-memory clip. The Mac network fallback is removed. The installed helper and its signature permission were confirmed, but the changed build has not been installed or tested through the remote microphone; real-voice accuracy, memory pressure and heat remain unmeasured.
- Verified locally: flight math and celestial-name parsing tests pass; the full app builds and its APK signature verifies.

### Backlog dispositions

- **Procedural clouds:** remain explicitly off. The prior cloud output was rejected; no new visual direction was supplied.
- **Globe video/cloud performance:** no conversion to video. The existing globe uses baked day/night/cloud maps and redraws a 440 px picture; the release notes report about 7 ms per frame at rest and about 50 ms median during the way in. The earlier video attempt was not faster. A repeatable, same-device comparison is needed before changing the renderer.
- **Dillian's interactive intro:** blocked on the referenced `060-dillian-steps-note.md`, which is absent. `Steps.java` currently draws a baked 24 fps film; it has no jump/steer input or joyful-pose markers to time glints against. The listed behavior needs a source note or approved interaction/pose mapping before implementation.
- **Still-layer caching and idle redraw:** `Still` already caches the leaf, cloud layer and calm ground with `RenderNode`. A read-only sample measured 400 draws in 50 seconds after 200 seconds without agent input (about 8 fps), but the dump did not identify the active UI mode or last user input. Do not infer the specific redraw source from that sample; collect a mode/input-correlated trace first.
- **Branded remote buttons:** inconclusive. The named log showed `KEY_MAX` with scan `000c0230` and a generic `UNKNOWN_KEYCODE` event, not a verified branded-button mapping. No root or key-policy workaround attempted.
- **Stock slide-over on ☰:** unchanged; it is owned by the system and not openable by the app. The app's life panel remains the substitute.
- **Daytime ground:** no speculative redesign. The sun patch is explicitly off (`SUN_PATCH = false`); the current notes do not settle what ground should replace it.
- **City-to-campfire travel:** not implemented. Globe cities currently turn by left/right, while `Sky` remains fixed to Bristol (`LAT`/`LON`); the destination requires city-specific sky calculations and a chosen map-to-campfire interaction.
- **Clock rethink:** not implemented. The chosen face is DM Sans Light, but the app contains only `digits.ttf` (Space Grotesk) and the provided font directory has no DM Sans file. Do not substitute another font and call it DM Sans; the static font asset is still needed.

### OWC continuation and return to WorkDrive, 19 Dec 2026

- The first OWC checkout was incomplete. A separate complete copy was verified at `/Volumes/OWC-SSD/copilot/001-graphene-recovered-20261219`. Its icon work and APKs were brought back to this WorkDrive checkout after comparing the files.
- The launcher icon and TV banner now use raster resources with the four cast shapes. The application and activity both name them explicitly. The APK contains these resources, but the stock launcher's actual display still needs a visual check. Amendment 43 in the parent `CLAUDE.md` reports that the stock home ignores pictures inside apps, so a changed banner may not change its display.
- The new APK is installed on the stick. Its SHA-256 is `9fdc9f88cef5f4bbfe9bf0c8a4a40aab617e909b46e070eb4e7e7e7db3bb0f54`. HomeService remained enabled and bound after the install; no secure settings needed changing. No screen was opened on the stick via ADB.
- The rollback APK was pulled from the stick before installing, signature-verified, and matched the installed file's SHA-256: `c7207954d3fa69bfdaded8992c0140f29f15ccf9b58046be427d626f8298e63d`. Both APKs are in `release-local-20261219/`. To undo from a Mac with the stick connected:

  ```bash
  adb -s 192.168.0.182:5555 install -r --no-incremental '/Volumes/WorkDrive-2TB/Dropbox/WORK/2026-GrapheneCouch/001-GrapheneCouch/release-local-20261219/rollback-before-icon.apk'
  ```

  Afterwards check `settings get secure enabled_accessibility_services` and `settings get secure accessibility_enabled`; restore HomeService as described above if needed, preserving any other enabled services. Confirm it is bound with `dumpsys accessibility`.
- The isolated virtual TV opened stargazing and showed a charged rainbow flight after right and held OK; the celestial parser and flight math tests passed. The two other named virtual TV images are missing. Voice through the remote, stock launcher icon appearance, and real-stick stargazing remain unverified. The new APK is 1,389,116 bytes, above the constitution's 64 KB budget; the previous installed APK was already 1,372,560 bytes.
- At 19:51 the stick answered ADB over the network (`192.168.0.182:5555`); no USB ADB device appeared, and the Mac's USB device listing did not identify the stick. This does not distinguish a power-only cable from other USB connection limitations. Bluetooth reported ON and a connected state; that alone does not establish that discovery works. The microphone permission was granted and the on-device ear package was installed.

### Continuous-orbit revision

- The stargazing circle and entry chevrons are retained. Direction keys choose a heading without moving the traveler; a flight can be captured by a nearby visible body and continue in orbit. Named targets use the same orbit, and an unavailable target is not treated as an arrival. The sky's stellar coordinates remain approximate, not a precision astronomical catalogue.
- Independent review identified Earth entry/exit, voice-name and relaunch issues; these were amended, and a code re-review found no significant issues. Two emulator instances of the same virtual-TV profile exercised the revised interaction. Recordings showed named and manual capture, persistent orbit, Earth entry and Back, interrupted Earth entry, and the traveler staying fixed on the globe after a `friend` request. Synthetic text broadcasts are not microphone tests.
- Installed on the stick: `release-local-20261219/gra-phene-orbit-339aa7f6b9.apk`, SHA-256 `339aa7f6b973c8652111005b7298ed6c8809254dbc89996bd884209a432f1b22`. The installed APK was pulled and compared byte-for-byte; HomeService remained enabled and bound without changing accessibility settings. A stick recording showed a named flight and orbit followed by a manually launched capture. Two screenshots 190 seconds apart showed the same named orbit view still open with the traveler at different phases; they do not prove every intervening frame. Eight synthetic right presses moved the heading marker around the stationary traveler; these do not establish physical-remote feel or sustained input behavior.
- Immediate rollback: `release-local-20261219/gra-phene-stargazing-1222ee306f.apk`, SHA-256 `1222ee306f9626371838732a0af032e6745f3977bc38b1c95858c07268bad4e1`. Before installation, the stick's installed APK was pulled and matched this file byte-for-byte, and both APK signatures were verified with the same certificate. To undo:

  ```bash
  adb -s 192.168.0.182:5555 install -r '/Volumes/WorkDrive-2TB/Dropbox/WORK/2026-GrapheneCouch/001-GrapheneCouch/release-local-20261219/gra-phene-stargazing-1222ee306f.apk'
  ```

  Afterwards check the enabled accessibility services and confirm HomeService is bound. Restore it only if necessary, preserving any other enabled services.
- Two scoped, unrecorded stick runs of repeated named flights reported 10.14% janky frames over 1,213 frames and 9.86% over 1,136 frames (17 ms p95 in both). Earlier comparison runs varied substantially, and these somewhat longer windows do not establish improvement or regression. Real remote feel remains unverified; see the later physical checks below for microphone, launcher and Bluetooth results. Clouds remain off.
- A separate roughly 50-second no-agent-input sample on the stick's foreground home screen recorded two draws around a minute change. An earlier approximately 892-draw burst had no established cause; it may overlap an existing light flourish, but that was not verified. These samples do not establish that every idle mode is redraw-free, so no idle animation was removed on that basis.

### Physical checks

- Laurie spoke “Polaris” into the remote and reported seeing Pole Star. The stick logged the actual button press, microphone samples and on-device Vosk recognition, and a subsequent screen capture showed the traveler in orbit. This is one successful real-voice example, not a general accuracy measurement.
- The stock Fire TV Bluetooth discovery screen showed no devices during the observed search; its controller logged a discovery request, while the Bluetooth manager reported the adapter on and `Discovering: false`. The headset's actual pairing state and the reason for the empty list were not independently established. No pairing or Bluetooth settings were changed.
- The stock launcher really does still display an Android-logo tile for gra-phene. Its accessibility tree identified the tile as gra-phene, while the installed APK declares the branded activity/application icon and TV banner. A requested launcher process restart was rejected because Fire OS protects the package; the reason for the generic tile remains unconfirmed. No launcher data or cache was cleared.
- To inspect the stock launcher, HomeService was temporarily disabled with an automatic restoration guard. It was restored and confirmed enabled and bound; Bluetooth remained on. The installed APK was not changed during these checks.

### Further launcher and Bluetooth investigation

- The installed APK's application and activity both declare the branded icon and banner. A reviewed, isolated experiment added an explicit activity label and moved the 320x180 banner from `drawable-nodpi` to `drawable-xhdpi`; no app code or icon pixels changed. The experiment built and opened on the available 1920x1080 Android emulator profile, which does not advertise Android TV features. The stock Fire TV launcher could not be captured after the experiment while HomeService remained enabled, so the outcome is inconclusive, not a confirmed icon fix. Fire OS may cache artwork; the reason for the Android-logo tile remains unknown.
- The experiment was installed temporarily for the observation and then rolled back. The stick's installed APK again hashes to `339aa7f6b973c8652111005b7298ed6c8809254dbc89996bd884209a432f1b22`, matching `gra-phene-orbit-339aa7f6b9.apk`; HomeService was verified enabled and bound, without changing its settings. The unadopted experiment is in session artifacts as `launcher-metadata-test.apk`, SHA-256 `4fca02a024410a6d7a236b6a0388a00302d6b5c7fb5e6cd65dc48f2c0439eaf6`.
- Another Bluetooth discovery request was logged, but sampled adapter diagnostics still showed `Discovering: false`; the discovery screen did not remain visible throughout the sampling. No confirmed-discoverable comparison device was available, so neither the cause nor a headset or controller fault is established. Bluetooth stayed on and no pairing or Bluetooth settings were changed.

### Comet and globe revision

- Installed on the stick: `release-local-20261219/gra-phene-comet-07eac08e90.apk`, SHA-256 `07eac08e9031df7ab6c50647c2c58c5b64dae8c9a387f249cdccc0b433a7618b`. The installed APK was pulled and matched this file; its signing certificate matches the previous build. HomeService rebound automatically and was confirmed enabled and bound without changing its settings.
- Immediate rollback is `release-local-20261219/gra-phene-orbit-339aa7f6b9.apk`, SHA-256 `339aa7f6b973c8652111005b7298ed6c8809254dbc89996bd884209a432f1b22`, verified against the installed package before this update. To undo, install that APK with `adb install -r`, then confirm HomeService is enabled and bound.
- The new comet uses softened gravity, momentum, a fixed-step trail and a gentle return force outside the sky. Spoken targets use a guided impulse, not astronomical orbit constants; the original sky coordinates remain approximate. The catalogue exposes 87 named bodies. Menu or speaking Earth opens the rainbow globe transition.
- An independent review found and prompted fixes for distant and close named flights, false capture labels, off-screen labels and idle-shot timeout. Focused simulation and catalogue tests passed. A virtual-profile recording showed sustained synthetic steering, a three-second charge, flight beyond the horizon and a named target; that full-hold test used an instrumented emulator-only APK, not the installed build. A stick recording showed a manual flight, synthetic “Polaris” input and the globe transition. Physical-remote hold/feel and recognition of the added names remain unverified.
- A 30-second unrecorded stick flight after resetting `gfxinfo` rendered 1,803 frames, 7.49% janky, with 9 ms median and 17 ms p95. A different run with screen recording active reported 62.58% janky; these are not like-for-like comparisons with earlier builds.
- Bluetooth discovery still needs a confirmed-discoverable headset. A diagnostic log reported `Permission denial: Location is off` near a failed discovery request, but the caller correlation was not established. Location and pairing settings were not changed. The stock launcher still has no verified icon fix; the launcher experiment above was inconclusive.

### Continued launcher and Bluetooth check

- The launcher metadata candidate `release-local-20261219/gra-phene-launcher-843e7fe1d3.apk`, SHA-256 `843e7fe1d3d327c527b75d51b66392bf27badcd331eba4c7dc9677caa696d46f`, is installed and byte-matched on the stick. It gives the application and activity an explicit `gra-phene` label, and resolves the 512 px icon and 320x180 banner as `drawable-xhdpi` resources instead of relying only on `drawable-nodpi`.
- The stick package dump and AAPT both resolve the branded activity label, icon and banner. This does not prove the Fire TV launcher cache refreshed: no stock-launcher screen was opened for a capture, preserving the screen-opening restriction.
- A reversible location test changed `location_mode` 0 -> 3 -> 0. During the test Bluetooth remained enabled and `Discovering: false`; this did not prove a scan and did not change pairing or discovery state.

### Virtual QA and icon v2 follow-up, 20 Dec 2026

- The v2 icon candidate remains installed on the stick (`tv.graphene`, versionCode 2), with a byte-verified rollback in `stargazing-continuation-v5/rollback-stick-before-candidate.apk` (SHA-256 `49bdf26f4339a62168618d8fd713012dc378967645e34ab0c4661399cb5b347e`). HomeService was verified enabled and bound after installation. The generic Android launcher tile still persists; no protected launcher cache/process reset was attempted.
- Physical Stargazing/Dillian interaction remains blocked: safe Home navigation did not open gra-phene. No `am start` or `monkey` was used. Keep the candidate and rollback as-is unless the user approves another launch route.
- `adb devices -l` showed the AFTKM stick and one working AVD, `emulator-5554` (`sdk_gphone64_arm64`). Other named AVD profiles are unavailable, so no distinct virtual-TV matrix can be claimed.
- On the AVD, `tv.graphene/.MainActivity` remained resumed after an active Center/flight input; `AndroidRuntime:E` contained no exceptions. Two captures seven seconds apart show the rainbow comet/trail and sky framing continuing to move, with celestial labels changing as the view turns. This adds one active follow-up run; it is not additional device-profile coverage.
- The night home capture `stargazing-continuation-v5/virtual-v2-main.png` shows the existing static below-horizon Sun: `sky()` draws a pale `#F6F2E8` disk at radius 6 px and alpha 165 below -7 degrees. Sampling the disk near (1273, 424) against adjacent sky near (1289, 424) gives about 3.07:1 contrast. It is faint but distinct; no source change was needed.

### Shard artwork deployment correction, 20 Dec 2026

- Laurie confirmed that artwork matching is already deployed in `romserver.py` as the `artwork_loop` systemd service; there is no separate `get_covers.py`. It runs every five minutes and when the stick opens Retro games.
- Do not rerun or remotely probe the running Shard. The report of 99 unmatched ROMs is a dry-run/artwork-research result, not evidence of live failure. Make no artwork or ROM changes unless a specific source/test task within the Shard code is authorized.
