# 049: calmer sky, one Back, quiet films (16 Dec 2026, midday)

On the stick, 168,581 bytes. Nothing committed. Pictures: `design/shots-2026-12-16/`.

| Laurie said | Done | Checked on the stick |
|---|---|---|
| Iridescent people, rainbow clock, raindrops "not quite there" | Off, all kept: `OPAL`, `RAINBOW_CLOCK`, `DROPS`, `RAIN_ON_LINE` in `GridView`. The clock now only warms a little towards the horizon's colour. Studio prompt: `design/PROMPT_SUN_MODE_2026-12-16.md` | seen |
| "pips ... joggling around" | Most likely the rain strokes under the line: two of them, dancing 1.5 s on each return. Off. The names in the big view could also only land on whole pixels while gliding; now they may land between | strokes gone: seen. Smoother names: not judged |
| Space between Uncle Lol and the tiles | 8 px more between every shelf name and its tiles | seen |
| Stremio played on after exit, "a crazy glitchy mess" | Our fault: "keep it playing" told every shelf app to play on. Now only YouTube, NTS, Bandcamp. Stremio still playing 0.5 s after Home is paused | a film: playing, Home, paused in 0.5 s |

Also found and fixed while testing:
- Holding Back on a shelf stopped the music and left the picture. A held Back is now one Back; at its first repeat it closes the picture.
- Opening an app while YouTube floated, then leaving it, landed in YouTube. gra-phene now goes underneath.
- The ear waited for the remote to be listed (fixed 15 Dec). With the remote awake it is joined to the remote's own 16 kHz microphone (seen).
- The shelf's clock is always top left: the stick's microphone badge sits top right.
- The word engine starts with `tools/hear_up.sh`; `tools/hear_up.sh tell` gives the stick the address and key. A recording
  sent from the stick came back as the right words. Still no real voice through the remote.

## The words on the stick itself: measured 16 Dec 2026, 12:30

Vosk 0.3.47 for Android with the small English model (40 MB download, 68 MB unpacked). Run from the stick's shell
(`app_process`) with nothing installed; the files were in `/data/local/tmp/vosk` and are deleted. Test kit and
recordings: `/Volumes/OWC-SSD/claude dumping/vosk-2026-12-16/`. Both libraries matched Maven Central's checksums.
24 recordings: 12 orders in two of the Mac's voices (English, Irish). Mac voices are clean; a real voice through
the remote will do worse.

| | Free listening | Held to a list of 24 orders |
|---|---|---|
| Time per order (1 to 2 s of sound) | 0.3 to 2.6 s, mostly 0.5 to 1.0 | **0.18 to 0.50 s** |
| Right, of 24 | 13 ("goodnight every one", "play jake factory", "uncle hello") | **19**, and every miss said "I don't know" (`[unk]`) rather than a wrong order |
| Missed | | "Dillian" twice, "Jake Thackray", "dub reggae" twice (neither is in the list or the model's words) |
| Memory | about 220 MB | about 175 MB |
| Model load | 2.6 s, once | the same |

**Reading:** on the stick, the list of orders is fast and safe; names and searches are not. The model does not know
"Dillian" or "Thackray" at all. 175 MB is a lot next to gra-phene's 64 to 90 MB and 440 MB free.
**Suggested:** a separate helper app holding the list of orders, loaded only while the mic is held or for a minute
after a key; searches ("play ...", "watch ...") still go to the Mac or the Shard. Not built.
