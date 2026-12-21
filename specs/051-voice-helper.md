# 051: the stick's own ear (16 Dec 2026)

Laurie: "build the voice orders helper app". On the stick since 12:53 (helper) and 12:57 (gra-phene 171,255 bytes). Nothing committed.

## What it is
- **`tv.graphene.ear`**, a separate app (51 MB: the Vosk small English model, 68 MB unpacked; `libvosk.so` and JNA for 32-bit ARM).
  Source `001-GrapheneCouch/ear/`, build `ear/build.sh`. The big parts stay on the OWC drive (`vosk-2026-12-16/`); libraries from
  Maven Central, checksums matched.
- **Who may use it:** only an app signed with gra-phene's key (`tv.graphene.permission.HEAR`, signature level).
- **When it is in memory:** while gra-phene is in front and a key was pressed in the last 10 minutes (about 120 to 140 MB). It
  loads in 3 to 10 s; the first time ever it also unpacks its model (about 10 s).
- **What it hears:** only a list of order words, sent by gra-phene (`Voice.WORDS`). Anything else comes back as "[unk]".
- **The decision** (`Mic.words`): the stick first; sure, and the order is carried out. Unsure (a search, a name it does not know,
  nothing it knows) and the Mac is there: the sound goes to the Mac. No Mac: "I only know my own orders without the Mac".
- Nothing heard is kept or logged. The log says only "words from the stick" or "words from the Mac".

## Measured
| | |
|---|---|
| Laurie's real voice, 12:55 | 4 phrases understood by the stick itself, 0.6 to 1.2 s after she let go; the rest handed to the Mac (0.4 to 0.6 s there) |
| Mac voices, from the shell test | 19 of 24 right with the order list, 0.18 to 0.50 s each |
| Memory, helper held | 120 to 139 MB, beside gra-phene |

**Not known yet:** which words Laurie saw on screen for each phrase (she has to say); heat over a long evening; whether 10 minutes
held is the right length.

## Undo
`adb -s 192.168.0.182:5555 uninstall tv.graphene.ear`. gra-phene keeps working: it then asks the Mac only.

## Test without a voice
`adb shell "am broadcast -a tv.graphene.TELL --es pcm64 <base64 of 16 kHz 16-bit mono>"`: the same path as the remote's sound.

## Over other apps (16 Dec 2026, 13:00 to 13:08). Laurie: the voice "does not overlay the Stremio app or the YouTube app"
- **The strip (`Over.java`)**: drawn by the Home helper as an accessibility overlay. It cannot be touched or focused, sits
  bottom centre in navy (#0F173E) with white words, and is up only for about 5 s after an order (20 drawings a second while sound comes in).
- **Verified on the stick, over Stremio:** a question ("what's the weather") answered in the strip; "watch Paddington" (a recording)
  heard, shown in the strip, and Stremio opened the Paddington results. The stick's ear sent the name to the Mac, as designed.
- **Orders about the launcher's own screen** (sky, a person, good night, flip, toads, life) bring gra-phene forward first.
- **Fire OS never gives the helper the remote's keys**, although it asks (flags 0x60, key filter capability 8; no key reached it,
  tried with injected keys). So a key in another app cannot wake the ear. **Instead it wakes when the remote's microphone appears**
  as a sound source (AudioDeviceCallback). **Not yet known:** whether the microphone appears when the button is held in another
  app, Needs Laurie's real voice in Stremio.
- **Measured 13:09: Android does not silence gra-phene behind another app.** With RetroArch in front and the ear woken
  (`am broadcast -a tv.graphene.TELL --ez wake true`), `dumpsys audio` lists `VOICE_RECOGNITION 16000Hz pack:tv.graphene silenced:false`.
  Most likely because its accessibility helper is switched on (unconfirmed).
- **Fire OS shows "Microphone is On"** at the top right when the ear opens over another app. That is honest; it is also a
  visible flash each time.
- If no launcher screen is in memory, words open gra-phene and are acted on there (`GridView.waiting`).
- **More ways to say things:** the Shard drafted 72 phrases (`shard/aerogel/out/voice-phrases-2026-12-16.md`, 11 s); about half
  were checked in (is it raining, how many sleeps left, when does the sun go down, continue, go on, time for bed, tell me the time).
  The stick's word list also gained words `Voice` already knew but the ear did not (resume, shush, nighty night, somersault).
- **The cost of an open ear, measured 13:29:** 4 processor ticks in 30 s (about 0.1% of one core). Fire OS shows "Microphone is On"
  for a few seconds, then **a small grey microphone dot stays at the top right for as long as the ear is open**. So "always
  listening over films" is cheap for the processor but puts a dot over every film. **Laurie, 16 Dec 2026: "Only when woken".** So no always-open ear over films; the build on the stick already works this way.

## Scored on the stick, 16 Dec 2026, about 14:50 (`tools/ear_score.sh`; the 24 Mac-voice test recordings, never a real voice)
| | before | after |
|---|---|---|
| Right, by the stick alone | 14 | **16** |
| Wrong, by the stick alone | 1 ("many sleeps till christmas" meant nothing) | **0** |
| Sent on to the Mac | 9 | 8 (6 are searches for names the stick cannot know; 2 it was unsure of) |
| Time per phrase on the stick | 0.3 to 0.6 s | same |

Changes: **the stick is only "sure" when its words also mean something** to `Voice`; otherwise the Mac is asked. "n t s"
(spelt out) became NTS (the "'s" rule had been eating its s). App names joined the stick's word list. Test readback:
`am broadcast -a tv.graphene.TELL --es echo64 <base64>` returns the stick's words (test recordings only).
Build 173,745 bytes on the stick; virtual telly test walk 10 of 10.
