# 021 Track naming, speech to text, and a talking keyboard: research

Research only. Nothing was installed, run on the stick, or changed. Written 13 Dec 2026.

Labels used on every claim:

- **verified** = I read it in a primary source (official docs, the project's own page, or a live fetch of the NTS API today).
- **likely** = common knowledge or inferred from sources, not read directly.
- **unknown** = not found, or needs a test on the stick.

"BozosCorp" is the stick's maker.

---

## A. Naming the track a radio app is playing

### A1. Can the stick hear its own playback?

**Short answer: not in a way gra-phene can rely on.**

1. Android 10 and later have `AudioPlaybackCapture`. It lets one app copy audio another app plays. (verified)
2. The capturing app needs all three of these (verified, Android docs):
   - the `RECORD_AUDIO` permission;
   - the user must approve the system prompt from `MediaProjectionManager.createScreenCaptureIntent()`;
   - both apps must be in the same user profile.
3. The playing app must allow it. (verified)
   - Its audio must use `USAGE_MEDIA`, `USAGE_GAME` or `USAGE_UNKNOWN`.
   - Its capture policy must be "allow by all".
   - Apps that target Android 10 (API 29) or higher allow capture by default. Apps that target Android 9 or lower do not, unless the manifest says `android:allowAudioPlaybackCapture="true"`.
   - The most restrictive setting always wins.
4. So the NTS app (`nl.sanderjanssen.ntstv`) is capturable only if its target SDK and audio settings allow it. I did not inspect it. (unknown) A quick `aapt dump badging` on its APK would answer the target SDK.
5. The MediaProjection prompt is the hard part on a TV. Someone must press "Start now" on a system dialog. Whether BozosCorp's Fire OS 8 ships that dialog at all is unknown. (unknown) Many TV builds leave it out. (likely)
6. A notification listener or accessibility service does not grant audio capture. The documented requirements above list only the three items, and neither service is among them. (verified for the list; likely for "no back door")
7. A notification listener does let an app read other apps' media sessions. `MediaSessionManager.getActiveSessions(listener)` needs either the system-only `MEDIA_CONTENT_CONTROL` permission or an enabled notification listener. (verified) That gives title and artist as the *playing app publishes them*. The NTS app probably publishes only the show or channel name. (unknown) Cheap to test: enable a listener and read the metadata while it plays.
8. No-root route on a TV: none found that is both ordinary and quiet. scrcpy's audio capture on Android 11 needs a screen flash and hits the parental PIN gate (this project's own note, amendment 28). That is a developer tool run from the Mac, not something the launcher can do. (verified locally, in project notes)

### A2. Honest alternatives

**(a) Listen to the same public stream from another machine. This is the best route.**

- NTS says these are for hi-fi and media players that accept custom stream URLs (verified, NTS support article via search result; I did not open the article itself):
  - NTS 1: `https://stream-relay-geo.ntslive.net/stream?client=direct`
  - NTS 2: `https://stream-relay-geo.ntslive.net/stream2?client=direct`
- The mixtapes endpoint lists a stream per mixtape (verified, fetched today). Expansions is `https://stream-mixtape-geo.ntslive.net/mixtape3`. The same list gives HLS (AAC and MP3) URLs on `streams.radiomast.io`.
- The Mac can pull 15 seconds of the same stream with `ffmpeg`. The stream is shared, so it should be within a few seconds of what the telly plays. (likely) A mixtape stream is a continuous loop, so the offset between two listeners should be small. (unknown, measure it)
- Caveat: I did not read NTS's terms of use for automated listening. Personal, low-rate use is the lightest possible ask. (unknown)

**(b) NTS's public API. Fetched today, 13 Dec 2026.**

- `https://www.nts.live/api/v2/live` (verified):
  - Returns `results`, with channels `"1"` and `"2"`.
  - Each channel has `now`, `next`, `next2` … `next17`. Each slot has `broadcast_title`, `start_timestamp`, `end_timestamp` (UTC) and `links`.
  - `now` and `next` also have `embeds.details`: `name`, `description`, `genres`, `moods`, `location_short`, `location_long`, `status`, `media`, `episode_alias`, `show_alias`, `audio_sources` and more.
  - There is **no tracklist inline**, only a link to a tracklist endpoint of the form `/api/v2/shows/<show>/episodes/<episode>/tracklist`. (verified)
  - Live shows had `status: "pending"`; replays had `"published"`. (verified for this one snapshot)
  - I did not fetch a tracklist endpoint, so I cannot say what it returns or whether it is empty for non-supporters. (unknown)
- `https://www.nts.live/api/v2/mixtapes` (verified):
  - 16 mixtapes. Fields: `mixtape_alias`, `title`, `subtitle`, `description`, `audio_stream_endpoint` and two HLS fields, `credits` (show names), `media`, `now_playing_topic`, `links`.
  - `now_playing_topic` was an **empty string for every mixtape**. There is no now-playing track and no timing.
  - Expansions: alias `expansions`, stream `mixtape3`.
- So the API gives the **show or mixtape name and time slot**, not the track. It can honestly label "NTS 1: Loose Bones, 17:00 to 19:00". It cannot name a track.

**(c) The remote's microphone hearing the telly.**

- Proven today: the mic streams 16 kHz mono only while the button is held. (project fact)
- So the user must hold the button next to a speaker. It is awkward, the quality is poor (16 kHz, far-field), and it records the room. It works as a manual "what is this song?" press, not as a log. (likely)
- Honest use: a deliberate "name this" gesture, nothing automatic.

### A3. Fingerprinting services

| Option | Short radio excerpt? | Cost and terms | What leaves your network | Verdict |
|---|---|---|---|---|
| AcoustID / Chromaprint | **Poor fit.** AcoustID's lookup needs the *whole track's duration* plus a fingerprint, and it matches against fingerprints of full recordings. The pages I read do not state a minimum clip or say it works on partial clips. (verified for "needs duration", unknown for accuracy). It is built for tagging files, not for naming a song heard mid-play. (likely) | Free for **non-commercial use only**, about 3 requests a second, app key needed; a user key is required for lookups from 1 Jan 2027. (verified) | Fingerprint plus duration | Not suited. |
| AudD | Standard endpoint analyses about 12 s per request. (verified) Accuracy on live radio: unknown. | 300 free requests for new accounts; then $5 a month for 1,000 requests, $0.005 each beyond. Stream monitoring is $45 a stream a month (not needed). Formal terms of service not read. (verified pricing, unknown terms) | Page says audio is fingerprinted then discarded, over HTTPS. Whether the Mac sends audio or a fingerprint depends on the call; the URL/file/base64 options send audio. (verified claim by AudD, not independently checked) | Good paid fallback. |
| ACRCloud | Audio length needed: not stated on the page I read. | 14-day free trial, then pay for use. Personal-use terms not read. (verified for trial, unknown for terms) | Not stated | Second fallback; trial only. |
| ShazamKit | Official Android SDK exists. Audio length not stated. (verified) | Needs Apple Developer set-up (media identifier and private key). A third-party page says it costs nothing beyond the $99 a year membership; Apple's page does not say. Android licence text is reported as hard to find. (likely) | Apple says "audio is not shared with Apple" and signatures cannot be inverted. (verified, Apple's claim) | Heavy sign-up for a personal project. Not first choice. |
| `songrec` (unofficial Shazam client) | Built for it: recognises a file or continuous microphone/speaker audio. (verified) | Free, no account. Licence GPL-3.0. Talks only to Shazam's servers. Uses reverse-engineered access, so it can break or breach Shazam's terms. macOS is not officially supported. (verified README) | A fingerprint (frequency peaks), not raw audio. (verified, README) | Best on privacy and price; fragile. |
| Self-hosted (Chromaprint, Dejavu or similar) | Only matches songs you already hold fingerprints for. | Free | Nothing | Useless for a radio of unknown music. (likely) |

**Pick one: `songrec` on the Mac, with AudD as the fallback.**

- Reason: only a fingerprint leaves the house, it costs nothing, and it needs no account.
- Cost of that choice: it is unofficial. If it breaks, flip the Mac script to AudD (300 free, then $5 a month).
- Accuracy on a 12 to 15 s excerpt of eclectic radio (ambient, experimental, DJ mixes): unknown. Expect many misses. (likely)

### A4. Lightest honest design

1. **Where capture happens:** a small script on the Mac (or the Windows PC). Every 60 to 90 seconds, only while the stick says something is playing, it runs `ffmpeg` to take about 15 s of the stream URL and make a 16 kHz mono WAV.
2. **Where recognition happens:** the same script. It runs `songrec recognize` (or an AudD call) on that WAV. It keeps nothing but the text answer.
3. **What the stick fetches:** one tiny text line from the Mac, for example `TRACK|Artist - Title|age_seconds|source`, over HTTP on the home network with a shared-secret header. Poll every 30 to 60 s only while the NTS tile is on screen. At rest, no request. (fits the existing "zero frames at rest" rule)
4. **How it tells the stick what is playing:** the stick sends "NTS 1" or "mixtape3" when the user starts it from the launcher. The launcher already knows what it launched. (likely; a stream the user starts from inside the NTS app would not be known, so the launcher can only be sure for what it launched)
5. **How the screen marks a guess:**
   - always prefix with "guess:" or a mark, for example "NTS: Expansions · guess: Artist, Title · 2 min ago";
   - show nothing, not a stale name, when the age is over about 5 minutes or the script is unreachable;
   - show "no match" in place of a name when recognition fails;
   - never show the track name in the same style as the show name from the API (the show name is a fact, the track is a guess).
6. **Listening log ("scrobbling"):** the Mac script appends `time, source, show (from API), guess, service` to a local file. Nothing is sent to Last.fm until Laurie decides. Mark guesses as guesses in the file too.
7. **Fallback line without any recognition:** the live API gives "NTS 1: LOOSE BONES, 17:00 to 19:00". That is a fact with a time, and costs one small request. Do this first; it is already useful.

### Recommendation (A)

Build in two steps.

1. Show the **show name and time slot** from the NTS live API for NTS 1 and 2, and the mixtape title for the mixtapes. This is fact, and cheap.
2. Add a Mac-side script that fingerprints the same public stream with `songrec` (AudD as fallback) and serves one line to the stick, shown as "guess" with its age.

Skip stick-side audio capture, and keep the remote mic for a manual "name this" press only.

### What is unknown until tested on the stick

- Whether the Fire OS 8 stick has a working MediaProjection consent dialog.
- The target SDK and audio usage of `nl.sanderjanssen.ntstv`.
- What media metadata the NTS app publishes (test with a notification listener).
- What the NTS tracklist endpoint returns, and whether it is empty during live shows or for non-supporters.
- NTS's terms for automated listening.
- How many seconds the Mac's copy of the stream is out of step with the telly.
- `songrec` hit rate on NTS programming, and whether it still works on macOS.

### Sources (A)

- Android audio capture docs (verified): https://developer.android.com/media/platform/av-capture
- MediaSessionManager reference (verified): https://developer.android.com/reference/android/media/session/MediaSessionManager
- NotificationListenerService reference (partly read; I did not read the last third of the page): https://developer.android.com/reference/android/service/notification/NotificationListenerService
- NTS live API (fetched 13 Dec 2026): https://www.nts.live/api/v2/live
- NTS mixtapes API (fetched 13 Dec 2026): https://www.nts.live/api/v2/mixtapes
- NTS show API (fetched): https://www.nts.live/api/v2/shows/loose-bones
- NTS stream URLs, via NTS's support article (seen in search results, article not opened): https://ntslive.freshdesk.com/support/solutions/articles/77000587257-tunein
- AcoustID web service terms: https://acoustid.org/webservice
- Chromaprint: https://acoustid.org/chromaprint
- AudD: https://audd.io/ and https://docs.audd.io/streams
- ACRCloud: https://www.acrcloud.com/music-recognition/
- ShazamKit: https://developer.apple.com/shazamkit/
- songrec: https://github.com/marin-m/SongRec

---

## B. Turning the remote's speech into text

### B1. Options compared

Clip shape: 16 kHz mono PCM, 2 to 8 seconds.

| Option | What it is | Notes | Label |
|---|---|---|---|
| `whisper.cpp` | C/C++ Whisper, MIT licence | Model memory: tiny ~273 MB, base ~388 MB, small ~852 MB, medium ~2.1 GB, large ~3.9 GB. Runs fully on the GPU via Metal on Apple Silicon; optional Core ML encoder is said to be over 3 times faster than CPU alone. CUDA supported (`-DGGML_CUDA=1`). Has an HTTP server example (`POST /inference`, multipart `file`, `response_format=json`). `whisper-cli` takes 16-bit WAV only. | verified |
| `faster-whisper` | Python, CTranslate2, MIT | On an RTX 3070 Ti, large-v2 fp16 took 1m03s for 13 min of audio (about 12 times faster than real time). It needs CUDA 12 and cuDNN 9 for GPU. The page does not mention Apple Silicon GPU support. | verified |
| Vosk small | Offline recogniser, Apache 2.0 | `vosk-model-small-en-us-0.15` is 40 MB, word error rate about 9.9 to 10.4 on the test sets quoted (LibriSpeech, TED-LIUM). Described as lightweight for Android and Raspberry Pi. | verified |
| `sherpa-onnx` | ONNX runtime, Apache-2.0 | Streaming and offline models, including Whisper tiny.en and Moonshine tiny. The platform table suggests Android 32-bit ARM is supported; the page itself says to verify. A websocket server exists in third-party projects. | verified for the model list, likely for armv7 |
| On the stick | Vosk or sherpa-onnx as a *separate helper app* | 700 MB RAM free is enough for a 40 MB model. A separate APK would be many MB (native libraries) and slower on four A55 cores. I did not find a measured figure for speed on this stick. Does not touch gra-phene's 42 KB. | speed unknown |

Speed figures I did **not** find in a primary source:

- whisper.cpp timings on a particular Mac chip.
- whisper.cpp on an RTX 4080 Super.

From general knowledge: a 5 s clip with small or base should take about 1 to 3 s on Apple Silicon, and well under 1 s with a large-v3-turbo model on the 4080 Super. (likely, not measured, test it)

### B2. The simplest setup

**Mac (Mac Studio):**

- Build `whisper.cpp` with Metal (default on Apple Silicon). Download `ggml-small.en` (or `base.en` to start; `small.en` for better accuracy). (likely)
- Run `whisper-server` bound to `127.0.0.1` only.

**Windows PC (RTX 4080 Super):**

- Easiest: the same `whisper.cpp` server built with CUDA, so the Mac and the PC speak the same interface.
- Alternative: `faster-whisper` behind a few lines of Python, if Laurie wants a larger model. It needs CUDA 12 and cuDNN 9.
- The GPU priority rule (game first, model last) still applies: this job should wait if a game is running.

### B3. Wire format

Recommended: **raw PCM over a plain TCP socket with a shared secret**, handled by a small Python relay on the Mac.

1. Stick opens a `java.net.Socket` to the Mac.
2. It sends the secret as one text line (for example 32 random hex characters), then a 4-byte length, then the raw 16 kHz 16-bit mono PCM.
3. The Mac relay checks the secret, wraps the bytes in a 44-byte WAV header, and posts it to `whisper-server` on localhost.
4. The relay sends back one line of text and closes.

Why not HTTP POST of a WAV from the stick: `whisper-server` is documented with no authentication that I could find (unknown, not stated). It should never be exposed. A relay keeps it on localhost and carries the secret check.

A tiny Java client needs only:

- `java.net.Socket` with `getOutputStream()` and `getInputStream()`;
- `DataOutputStream.writeInt` for the length;
- a read loop for the reply line.

No libraries. If HTTP is preferred, `HttpURLConnection` can send a WAV body with a header such as `X-Secret` to the same relay.

Honest limits:

- The secret travels in the clear on the home Wi-Fi. That meets "needs a shared secret" but is not encrypted. Say so on the screen docs.
- The remote's mic is low quality (16 kHz, far-field), so expect more mistakes than the figures above suggest. (likely)

### B4. Latency to expect (all likely, to be measured)

- Network on a home LAN: tens of milliseconds.
- Recognition on the Mac with small.en: roughly 1 to 3 s for a short clip.
- On the 4080 Super: under 1 s for small or base; a bit more for large models.
- Model load time is paid once if the server stays running.
- So about 1 to 3 s from letting go of the button to text on screen.

### Recommendation (B)

Use `whisper.cpp`'s server on the Mac (Metal, `small.en` model), the same on the Windows PC with CUDA, behind a tiny Python relay on each that checks a shared secret over a raw TCP socket. The stick sends PCM on button release and reads back one text line. Do not run recognition on the stick for now.

### What is unknown until tested on the stick

- The real word error rate on audio from this remote's mic (16 kHz BTLE audio).
- Whether the button-up event reliably lets us send the final bytes before the system closes the mic.
- Real timings for `small.en` on this Mac and on the 4080 Super.
- Whether `whisper-server` has any built-in authentication (I found none documented).
- Whether Vosk or sherpa-onnx runs at useful speed on this stick as a helper app.

### Sources (B)

- whisper.cpp (verified): https://github.com/ggml-org/whisper.cpp
- faster-whisper (verified): https://github.com/SYSTRAN/faster-whisper
- sherpa-onnx (verified): https://github.com/k2-fsa/sherpa-onnx
- Vosk models (verified): https://alphacephei.com/vosk/models

---

## C. A replacement on-screen keyboard with a talk key

### C1. Can a sideloaded keyboard be enabled and chosen?

- The Android shell commands `ime list -a`, `ime enable <id>`, `ime set <id>`, and `settings put secure default_input_method <id>` are standard Android. (likely; I did not read their docs today)
- This project already found that the shell user can write some secure settings on this stick (project notes). So `ime enable` and `ime set` probably work from ADB. (likely, test it)
- LeanKeyboard's README says it can be sideloaded to a Fire TV with `adb install -r LeanKeyboard.apk`. (verified) It does not say how to set it as default. (verified, silent)
- **Does Fire OS keep the choice across restarts? Unknown.** I found no report either way.
- **Reports of BozosCorp resetting or blocking third-party keyboards on Fire TV? I found none, and I also found nothing that says it does not.** My searches returned nothing about `ime set` on Fire OS. (unknown)
- Android lets only one IME be the active default, but several can be enabled. (verified, Android docs: "Only one IME can be enabled at a time" is the doc wording; real behaviour allows several enabled with one selected, so read the doc line as loose.)

### C2. The minimum an input method needs

All verified from the Android docs.

- A `Service` that extends `InputMethodService`.
- Manifest entry:
  - `android:permission="android.permission.BIND_INPUT_METHOD"`;
  - an intent filter for `android.view.InputMethod`;
  - `<meta-data android:name="android.view.im" android:resource="@xml/method"/>` pointing at a small XML file.
- `onCreateInputView()` returns the keyboard view. It can be built in code (any `View`), so no layout XML is needed. (likely)
- Text goes to the app with `getCurrentInputConnection().commitText("text", 1)`. Delete with `deleteSurroundingText(1, 0)`. Preview with `setComposingText`.
- It receives hardware key events first and can pass them on (`onKeyDown` and `onKeyUp`). Handy for the D-pad.
- The method XML file is needed. Whether gra-phene's build handles resources (it appears to avoid them, to keep size) is a build question. (unknown)

**Talk key:**

- The IME would need `RECORD_AUDIO` and would record only while the user holds a key, then use the B3 wire format and `commitText` the reply. (likely)
- Whether an IME is allowed to receive the remote's microphone button, or its audio, is **unknown**. The button is handled specially by the system. gra-phene receiving audio while the button is held is proven. An IME doing the same is not.
- A softer design: the keyboard has an on-screen "talk" key activated with the select button. The IME records from the normal `AudioRecord` for as long as the key is held on the D-pad, which avoids the mic button. (likely, test it)

### C3. How small could it be in plain Java?

- No source I read gives a size. My estimate: a code-drawn keyboard with a D-pad focus ring, one talk key and the socket client is probably 8 to 15 KB of dex and a little more for the APK. (likely, an estimate, not measured)
- It would be a **separate APK**, not part of gra-phene, because gra-phene must stay under 42 KB with everything else in it. (project rule)

### C4. Open-source TV keyboards worth reading

| Project | What it is | Licence |
|---|---|---|
| LeanKeyboard (yuliskov) | Keyboard for Android TV and Fire TV, dozens of languages, sideloads with `adb install -r`. https://github.com/yuliskov/LeanKeyboard | The page's sidebar and README say MIT, but a badge's alt text says MPLv2, and one index lists GPL-3.0. **Conflicting; read the LICENSE file in the repo before reusing any code.** (verified conflict) |
| KeyMapperLeanbackKeyboard | A Key Mapper compatible keyboard for Android TV, forked from AOSP's LeanbackIME. https://github.com/keymapperorg/KeyMapperLeanbackKeyboard | Apache-2.0 (verified, from the repo page) |
| AOSP LeanbackIME | The stock Android TV keyboard; the source of the one above | Apache-2.0 (likely) |

Read these for structure and D-pad focus handling, not to copy; a keyboard drawn in code will be far smaller.

### Recommendation (C)

Do a **cheap test before any design**:

1. On the stick, install a small, known keyboard, for example LeanKeyboard, then run `ime list -a`, `ime enable`, `ime set`.
2. Restart the stick and check `settings get secure default_input_method`.
3. If the choice survives, write a tiny code-drawn IME with an on-screen talk key. If it does not, drop the idea, and make talk a button inside gra-phene's own search screen instead.

### What is unknown until tested on the stick

- Whether `ime enable` and `ime set` work from ADB on Fire OS 8.1.
- Whether the choice survives a restart, an OTA update, or opening BozosCorp's own search.
- Whether BozosCorp's apps ignore the chosen keyboard and use their own.
- Whether an IME can use `AudioRecord` and receive the remote's mic button.
- Whether the build can include the method XML file within the size budget.

### Sources (C)

- Creating an input method (verified): https://developer.android.com/develop/ui/views/touch-and-input/creating-input-method
- LeanKeyboard (verified README): https://github.com/yuliskov/LeanKeyboard
- KeyMapperLeanbackKeyboard (verified): https://github.com/keymapperorg/KeyMapperLeanbackKeyboard
- Android TV on-screen keyboard (seen in search results, not opened): https://developer.android.com/training/tv/get-started/onscreen-keyboard

---

## Things I could not fetch or check

- NTS tracklist endpoints, and NTS's terms of use.
- BozosCorp's own documentation on keyboards or MediaProjection on Fire OS 8.
- Any speed benchmark for whisper.cpp on Apple Silicon or the RTX 4080 Super.
- ShazamKit pricing and Android licence text (only secondary mentions).
- `ime` command documentation (stated from general Android knowledge).
