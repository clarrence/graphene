# Small case, and a home feed (research, 18 Dec 2026)

No code changed, nothing installed or downloaded. Sizes measured from `app/build/gra-phene.apk` (956,571 bytes); Opus sizes from ffmpeg (libopus) run in the scratchpad.

## Recommendations first

1. **Ship the four sounds as Opus in Ogg (about 14 KB at 16 kHz / 8 kbps), decoded once to PCM at start-up with MediaExtractor + MediaCodec.** The APK drops from about 956 KB to about 375 KB, and nearly all of that is the dex. Keep the existing AudioTrack playback unchanged.
2. **Then move the almanac out of the dex** into one deflated raw file, or on to the feed (see 4). That saves only about 40 to 60 KB. Do it later.
3. **Feed: use the Mac pushing over ADB broadcast** for the few things worth changing. Nothing should be fetched by the stick. Skip the HTTP server.

## 1. Where the bytes are (zip entries, compressed)

| Item | Bytes | Share |
|---|---|---|
| res/raw/friend_open.wav | 220,544 | 23% |
| res/raw/friend_door.wav | 176,444 | 18% |
| res/raw/bonk_crack.wav | 101,472 | 11% |
| res/raw/friend_clue.wav | 97,064 | 10% |
| **4 WAVs total** | **595,524** | **63%** |
| classes.dex (415,856 raw, Deflate) | 231,814 | 24% |
| 6 sky webps (stored) | 86,000 approx | 9% |
| 25 vector drawables | about 25,000 | 3% |
| 6 small PNGs, digits.ttf, manifest, arsc, xml | about 11,000 | 1% |
| zip structure and signing block | about 6,000 | under 1% |

The WAVs are stored uncompressed, since aapt2 does not deflate them. Durations are 5.0, 4.0, 2.3 and 2.2 s, 13.5 s in all. The dex holds the 114 KB `Almanac.java` text (about 42 KB gzipped, 38 KB xz).

## 2. Keeping the sounds

| Option | Total for 4 | Cost | Verdict |
|---|---|---|---|
| Now: WAV 22.05 kHz 16-bit | 595,524 | none | too big |
| 8-bit, 11 kHz WAV | about 150,000 | hiss, still big | no |
| IMA ADPCM 11 kHz | about 75,000 | own decoder, dull | no |
| Opus 24 kHz, 16 kbps | 30,100 | decode | good |
| **Opus 16 kHz, 8 kbps** | **13,700** | decode | **best size** |
| Vorbis | about 25,000 | decode | the Mac's ffmpeg has no libvorbis; no gain over Opus |
| Make from numbers (as `Sound.RECIPE`) | 2 to 5 KB of code each | writing and tuning | no |

- **Android 11 plays it.** Opus in Ogg is supported by MediaExtractor and MediaCodec from API 21, and our minSdk is 28. Confidence: high from the Android docs, but **not yet tested on the stick**.
- **Decode once, not stream.** Read the file with `MediaExtractor.setDataSource(FileDescriptor)` on the raw resource, run MediaCodec to short[], then keep today's `bakedPcm` and AudioTrack path. This replaces only `readRaw` (about 40 lines). Only a short extra cost is incurred, and only the first time the sound is wanted.
- **CPU.** Opus decode is about 1 to 2% of one Cortex-A55 core in real time, so 5 s of audio takes roughly 50 to 100 ms on the `bakery` worker thread, plus codec start-up of about 30 to 80 ms. Estimated, unmeasured. `prime()` already hides it.
- **Quality.** 8 kbps at 16 kHz loses everything above 8 kHz. The sounds were chosen by ear, so Laurie should A/B the 16 and 8 kbps files. 24 kHz / 16 kbps (30 KB) is the safe fallback. Either is far below 956 KB.
- **Synthesis rejected.** The four were baked on the Shard with character that numbers would have to re-earn. It would also add code to the dex.

## 3. Other APK shrinking

- **zipalign and compression.** Already `-p 4` with 4-byte alignment, and `sign_v2.py` adds no padding. Nothing left. The webps and PNGs are stored, which is correct because they are already compressed.
- **resources.arsc** is 4.6 KB, so there is nothing to win.
- **dex** is 232 KB compressed, the only big item after the sounds. R8 is already running with repackaging. The 114 KB almanac and the 438 KB `GridView.java` are the bulk. The almanac as a raw file would not compress better, because the zip already deflates the dex strings (gzip -9 gives 42 KB, xz 38 KB). The gain is only that the strings leave the dex pool. Expect 40 to 60 KB at best.
- **Sky webps (86 KB):** lower quality, or fewer of them, might save 20 to 30 KB. This is a look decision for Laurie.
- Realistic floor with Opus 8 kbps: about 370 KB. About 300 KB if the almanac goes to the feed too.

## 4. The home feed

| Design | Law fit | When the feeder is asleep | Weight |
|---|---|---|---|
| Mac pushes by ADB broadcast (TELL) | Best. Nothing listens on the LAN. The sender needs DUMP, so only adb's shell can send. | Nothing happens. Last cached copy stays. | Reuses `Tell.java` |
| Stick pulls HTTP from the Mac, shared token | Needs a server on the LAN and a login | Request fails and times out | new client, server, token storage |
| Stick pulls from the Shard | Same, and the Shard hibernates and does not wake on LAN (BIOS) | Fails most of the time | worst |

**Recommended: push from the Mac by broadcast, with small payloads only.** Two constraints apply.

- **Size.** Intent extras are capped near 1 MB at the Binder, and the existing `echo64` / `pcm64` tests already send base64. That is fine for the almanac (about 40 KB gzipped) and for globe data. It is too large for sounds. Keep the sounds in the APK as Opus; they are small enough now.
- **Within the rule "no file pushes into app folders".** The receiver decodes the extra and writes it in the app's own storage with `openFileOutput`. This is app code writing its own files, not a push into the folder. The same approach as the current `SharedPreferences` writes in `Tell`. One broadcast per file, named `--es name almanac --es b64 ...`, plus a version number.
- **Honest failure.** Every fed item carries its date. If none has ever arrived, the launcher uses the built-in copy (keep a small one in the dex). If the copy is old, the launcher shows its age (law 7). Nothing says "live". The almanac is dated text, so staleness barely matters.
- **The Mac needs a pusher.** A small script run by hand, or by Laurie's existing LaunchAgent route (they fail with TCC unless wrapped in a small .app). The stick must be reachable over ADB, which is on at 192.168.0.182:5555 only while the stick is awake.

**Cost to build:** about 30 lines in `Tell`, one tool script. Break-even is poor for the almanac alone (about 50 KB saved), so build the feed only when something larger or more changing needs it (globe data, new text). The Opus change should come first.
