# 056: Whisper on the stick, first timing (18 Dec 2026)

Laurie: "slow is fine. lets try whisper on the stick", then "dual stream, vosk tested also" and
"can Vosk look for glossary words and then Whisper grab the more complicated bits?" Yes: that is the plan.

## Plan (dual stream)
1. Vosk (already on the stick, the `tv.graphene.ear` app, spec 051) with the glossary: fast, English orders. Sure -> done.
2. Vosk says `[unk]` (an off-list word): the same sound goes to Whisper tiny on the stick, with the glossary as its prompt.
3. Both unsure: show a clear failure; do not send audio to another machine. Logs say only which engine answered and how long it took, never the words.
Whisper will live in the ear app (via JNI), not in gra-phene, so gra-phene stays small.

## Built
whisper.cpp v1.9.6 (github.com/ggml-org/whisper.cpp), NDK r27c, armeabi-v7a, NEON, static. whisper-cli stripped 1.55 MB.
Model ggml-tiny-q5_1.bin (multilingual, 32.2 MB, huggingface.co/ggerganov/whisper.cpp). Sources on the OWC drive: whisper-stick/.
Test files on the stick in /data/local/tmp/whisper/ (shell's own scratch folder, no app folder touched).

## Measured on the stick (Mac voices, 4 threads)
| settings | "friend" | "amigo" | "open youtube and play some music" | note |
|---|---|---|---|---|
| defaults, language auto | 50.2 s | 50.5 s | 51.0 s | right words; 448 tokens generated for one word |
| -ac 256, greedy (-bs 1 -bo 1), no fallback, language auto | 26.9 s | 26.9 s | 27.2 s | auto-detect forces two full 30 s encodes, 13 s each |
| **-l en -ac 256, greedy, no fallback, -mc 0** | **2.66 s** | **3.03 s** | **2.84 s** | right words; German voice "Freund" came back "Friend" (2.63 s) |
| -ac 128 | | | | repeats itself ("friend. friend. ..."): too small |
Encode 2.3 s of that; decoding ~75 ms. Load 0.22 s. CPU reached 55 deg C after the repeated runs (one-off tests, not normal use).

## Not known yet
- Laurie's real voice through the remote's mic (these were clean Mac voices).
- Non-Latin "friend" words (e.g. Japanese) in English mode: likely lost. Language auto costs ~27 s.
- Memory with Vosk and Whisper both held in the ear app.
- -ac 256 covers about 5 s of sound; longer phrases need a larger window (slower).

## Wired in (18 Dec 2026, about 11:30; Laurie: "Yes, wire it in")
- **Ear app** (`ear/`): `Whisper.java` + `jni/whisper_jni.c` -> `libwhisperjni.so` (1.2 MB, armeabi-v7a, needs only the stick's own
  system libraries; built by `ear/jni/build_whisper.sh`). Message 3 = "hear properly": the same sound to Whisper tiny, with the
  order words as its hint. Loaded on first use (~0.2 s), let go with Vosk. Logs only "vosk N ms" / "whisper N ms".
  Settings fixed in the bridge: English, greedy, no fallback, no context, single segment, 48 tokens at most, audio window 256
  (clips over 5 s get the full window).
- **gra-phene** (`Mic.words`, `Hear.deep`): Vosk first; sure -> done. Otherwise Whisper (12 s limit); sure if it is a "friend"
  word or an order -> done. If both engines are unsure, Whisper's non-empty words are shown anyway, so a wrong word to
  grandad still gets "That is not the word."
- Sizes: ear app 51.3 MB -> 84.7 MB (model 32.2 + bridge 1.2). gra-phene 351,220 -> 351,433 bytes.
- **On the stick** since about 11:35 (both). Home helper restored. Backups on the OWC drive:
  `gra-phene-ear-051-before-whisper-2026-12-18.apk` (the old one, for undo) and `gra-phene-ear-056-whisper-2026-12-18.apk`.
- **Undo:** `adb -s 192.168.0.182:5555 install -r -d "/Volumes/OWC-SSD/claude dumping/gra-phene-ear-051-before-whisper-2026-12-18.apk"`.

## Measured through the real path (18 Dec 2026, 11:26 to 11:43; Laurie: "you have ultimate control")
Mac-voice clips sent as `--es pcm64` (the same path as the remote's sound), gra-phene on screen.
| build | "friend" | "amigo" | "Freund" | "banana" (not a friend word, not an order) |
|---|---|---|---|---|
| first, with the order list as Whisper's hint | 12.1 s (too late: Mac) | 11.8 s | 11.6 s | Mac |
| + ear thread priority raised (URGENT_DISPLAY), wait 20 s | 9.2 s, stick | 14.7 s, stick | 9.1 s, stick | 11.4 s, Mac |
| **no hint (kept)** | **2.7 s, stick** | **4.8 s, stick** | **3.1 s, stick** | **3.2 s, then the Mac (right)** |
Vosk answers first in about 0.2 s each time (here it says `[unk]`, so Whisper is asked). No swapping seen (4 swap-ins over a clip).
The hint was the cost: 990 characters of prompt, 6 to 10 s more per clip inside the app (1.5 s more on the command line).
Mistake on the way: an edit made `Process` ambiguous, javac failed, the build script hid it and the ear shipped without its
service class (crash, "ClassNotFoundException"). Fixed; `ear/build.sh` now stops on a compile error.
Backups: `gra-phene-ear-056-whisper-2026-12-18.apk` (final), `gra-phene-023-whisper-2026-12-18.apk`.

## Still to test
- Laurie's real voice through the remote (these were clean Mac voices).
- Memory: the ear app holds about 327 MB with both engines (Vosk ~175 + Whisper). The stick had 36 to 104 MB free.
- Heat over an evening. CPU 49 deg C straight after the test runs.

## Current behavior (19 Dec 2026)

The Mac fallback has been removed. The same in-memory clip goes from Vosk to Whisper on the stick; if the helper does not answer,
the launcher reports that rather than sending audio over the network. The helper's Vosk grammar now includes the stargazing body
names. Spoken names resolve through the same body table used by the sky renderer, so a visible body gets a flight to its current
projected position; the Moon and stars below the horizon are not treated as reachable, and the Sun is not offered in the night view.
This follows the app's calculated live sky, not a separately verified astronomical catalogue; the existing star positions are
documented as approximate and unverified.

The installed helper and signature permission were confirmed during the read-only device audit, but the updated build has not yet
been installed or tested through the remote microphone. Its real-voice accuracy, memory pressure, and heat remain unmeasured.
