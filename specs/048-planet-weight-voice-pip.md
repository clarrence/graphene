# 048: the weight of the planet, the floating picture, and voice (15 Dec 2026, morning)

Laurie's waking-up note, built the same morning. On the stick since 09:33. Nothing committed. Pictures: `design/shots-2026-12-15/v71-*`.

## Built, and how it was checked

| Asked for | What it does now | Checked |
|---|---|---|
| Light "jerky", "gradual ... the weight of the planet" | The graphics chip draws. One movement curve (least jerk) that keeps its speed when a second key lands. 2.2 to 4.8 s between marks. The flash takes 15 s and settles when a key is pressed; it used to be cut dead | stick: 7 to 49 drawings a second, 0 late of 303 while gliding |
| Jumps in the colours | The light used to switch at fixed sun heights and on the hour. Everything blends now | film, stick |
| Day line: both ends, feathered, days run on | Stops at last midnight and tonight's. Three real days of hedge, haze and sun's road in one strip with one long fade | stick |
| People flat | No shading, no shadow. With the sky chosen: a moving run of their own colour, the sky's, rose and sea-green | stick |
| Clock | Plain at rest. With the sky chosen: windows onto a small starry sky, stars joined up, new every minute; a faint rainbow turns behind | stick |
| Words | "overcast", no "forecast:", no "your field" | stick |
| Big view | 14 days back, 7 ahead, each with its own sunrise, sunset and moon. Weather ahead is the Met Office's model (ukmo, through Open-Meteo); past its reach it says so. Hold to fly. Twinklier stars | ends walked on the virtual telly |
| Sound | Six old carols, one note a press; kalimba, celesta, felt, water-drop; about 1 press in 14 with echo and a small room | code and waveforms only. NOT heard by anyone |
| Dillian's flip | 2.0 s (was 0.75): eyes shut, 750 ms up, 520 ms hang, 540 ms down. From `design/motion-sheets/measurements.txt` (up 542 to 1000, hang 375 to 833, down 500 to 667). Her films never turn him right round: the full flip is ours | film, stick |
| The grid | A solver with a hard floor at y 914. Rows cannot reach the foot row; too many rows shrink the shelf | Uncle Lol, stick; Sam, virtual telly |
| Light on everything; 3D tiles; centred signs | One glow laid over every tile from where the sun is. The chosen tile tips, its sign slides in front, a gleam crosses | film, virtual telly |
| Floating YouTube | Found by the Home helper, wears a halo, the clock and shelf make room. Back on the people screen closes it; hold Back on a shelf. Opening Films & TV closes it first, and so does opening anything while it is paused | stick: 3 closes of 3 |
| Voice | Below | orders yes; a real voice through the remote NO |

## The floating picture: facts worth keeping

- Pause and stop do not close it. What does: open YouTube (the picture grows back to full size), one Back, leave. About 2 s.
- The Home helper needed `canRetrieveWindowContent` to be told where windows are. That permission would also let it read
  other apps' screens. The code asks only "is one floating, and where are its edges" (`HomeService.pip`).
- Android remembers the window list and only forgets it on a window event. We hear almost none, so `setServiceInfo` is called
  first to make it forget. Without that it answered "floating" two seconds after it was not.
- The lasting off switch, if ever wanted (not run): `adb shell cmd appops set app.smarttube.fdroid PICTURE_IN_PICTURE ignore`,
  undo with `allow` in place of `ignore`.

## Voice

Hold the mic button on any gra-phene screen and speak. Let go: the sound goes once to the Mac, words come back, the telly
shows them and what it will do, and waits 1.7 s. Back = never mind, OK = now.

- **Ear** (`Mic.ear`, corrected 15 Dec, 13:15): opens for two minutes after any key and afresh on each key.
  Shut otherwise (the stock voice app records all day, so "someone is recording" is no sign of the button), so the stick's own
  microphone badge is not on screen all day. It opens whether or not the stick lists the remote's microphone, as Oro does: the
  09:33 build waited for it to be listed and may never have heard anyone. Silence, HDMI and USB are thrown away. Never opened
  until a Mac has been told. Nothing kept; no words in any log.
- **Words** (`specs/030-voice-to-words/hear_server.py` on the Mac, whisper small.en): 12 of 12 orders right, about 0.4 s each,
  spoken by the Mac's own voice. The easiest case there is.
- **Orders** (`Voice.java`; test with `tools/voice_test.sh`): "watch Paddington" (Films & TV), "play Jake Thackray" (YouTube),
  "find X on YouTube / in films", any app or person by name, "pause", "stop", "close the picture", "show me tomorrow's sunset",
  "the sky next week", "the stars", "what's the weather", "where's the moon", "how many sleeps till Christmas", "do a backflip", "good night", "toads".
- Both searches tried on the stick: YouTube by a results link, Stremio by `stremio:///search?search=` (said online to be broken on tellies; it works here).
- Try an order without a voice: `adb shell "am broadcast -a tv.graphene.TELL --es say 'good night'"`

**Not done / not known**

1. Laurie allowed the Mac's pop-up at about 13:00; the stick now reaches the word engine (checked, 13:01).
2. Nobody has spoken through the remote into this build. The stock voice screen may open on the same button and cover ours.
3. The Mac's word engine was started by hand and stops when this session or the Mac does. A permanent one needs Laurie's yes.
4. With kids mode off, a child can search YouTube by voice. With it on (`Apps.LOCK`), voice works only on a grown-up's shelf.
5. Voice works on the launcher only, not inside Stremio or YouTube.

## Also not done

Dreamy music for the toads (asked 15 Dec, small hours). The new sunrise photographs had not reached the Mac at 09:40.

## The launcher's own work at rest (measured 13:05)

8 minutes of processor time in 3.5 hours, 50,000 drawings: nearly all of it the 15 s flash every fourth minute, plus testing.
Between flashes a minute costs 2 drawings and 0.1 s. Now, after half an hour with no key, the flash comes every 16 minutes.
