# 011: music the launcher knows

*12 Dec 2026, evening. Strand S2 of `010-studio.md`, tier Gold. Written before the code, half an evening, as the charter says. Research: `research-2026-12-12/music.md`.*

## 1. The ask (Laurie, 12 Dec)

"I want SmartTube to behave like a music player that the launcher knows about. And I also want to be able to hook in like NTS or Bandcamp as well. Playing in the background. Yep." Earlier the same day: **a now-playing line and the media keys, no overlay.** NTS and Bandcamp on Uncle Lol's shelf only.

## 2. What is measured (stick, 12 Dec, read-only)

- `app.smarttube.fdroid` publishes a media session (state 3, playing, 16:4x).
- `nl.sanderjanssen.ntstv` publishes one (state 3, 17:1x, then again at 18:00 with NTS in front).
- `com.bandcamp.android`: not yet seen playing. Unproven.
- Amazon's own sessions (`vizzini`, `alexamediaplayer`) are always present and must be ignored.
- `cmd notification allow_listener` exists on this Fire OS 8. `enabled_notification_listeners` is empty.

## 3. The design, smallest honest version

**Reading.** Android only lets a *notification listener* read other apps' media sessions. gra-phene gets one, `Ear`, that does nothing: no notification callbacks are acted on, and on connecting it asks to be unbound again, so at rest it costs no wake-ups. The permission is a settings string the Mac writes once; the read works with the service unbound (Android checks the setting, not the binding: medium-high confidence, tested on the virtual telly before the stick).

**When.** The launcher asks for sessions in the same breath it reads the clock on coming back and on the minute tick, and again right after a media key. Never on an ordinary key press, never while drawing. One IPC a minute at most while on screen; none when off screen.

**Which.** The first session whose package has a tile on the shelf (`Apps.TILES`). Amazon's sessions never match. If no tile package is playing, there is no line; the launcher does not say "nothing playing".

**The line.** One line of plain words at the bottom of a grown-up's shelf, where the shelf's own notes already go, in the muted ink:

| State | Words |
|---|---|
| playing | `NTS: Poolside, balearic boogie…  ·  playing` |
| paused, read now | `NTS: Poolside…  ·  paused 3 min` (from the session's own timestamp, not ours) |
| paused long | `NTS: Poolside…  ·  paused 2 h` |
| live radio, stopped | `NTS: Channel 1  ·  stopped`, then `stopped 3 min` |
| no title in the session | `NTS  ·  playing` |
| listener not allowed | `music: listener off` (grown-up shelves only; the undo line below fixes it) |
| nothing from a shelf app | *(no line)* |

The tile's short name is used (NTS, Bandcamp, YT-updater), never the package. The title is cut to the shelf width once, when read, not every frame. Children's shelves show no line: the music tiles are not theirs, and what a child finds is the kids' side.

**Keys (rewritten 12 Dec, 19:00, after Laurie's sofa test: "play pause did nothing").** The launcher does not send anything itself. On each read it tells its window which player it means (`Activity.setMediaController`), and Android delivers Play/Pause, Rewind and Fast-forward to that player under Android's own name. 700 ms after a press the launcher looks again and redraws once. With no session, Android routes the key as it always did.

Why not under our name: NTS is built on Media3, whose trust check first asks Android whether the calling app exists. Since Android 11 apps cannot see each other unless they declare it, and NTS does not, so it hears "no such app" and refuses, without reaching the notification-listener test that gra-phene would pass. Read in the NTS app's own code; `pause()` and a button press sent by us were both ignored on the virtual telly, and the same press sent by Android was obeyed.

**Stopped is not gone.** Live radio has no pause: after Play/Pause NTS reports state "none". The session last seen playing is remembered, shown as `stopped`, and Play starts it again.

**No overlay, no motion.** No new eyes, no new sound. The playing tile wears nothing extra in this release; a mark is a later Bronze if Laurie wants one.

**Background play** is each app's own job. NTS holds a foreground service; SmartTube too. gra-phene adds nothing that runs.

## 4. Switch-on and undo (the Mac, once)

```
adb -s 192.168.0.182:5555 shell cmd notification allow_listener tv.graphene/tv.graphene.Ear
adb -s 192.168.0.182:5555 shell settings get secure enabled_notification_listeners
```
The second line must print `tv.graphene/tv.graphene.Ear`; the first line's exit code proves nothing.

Undo:
```
adb -s 192.168.0.182:5555 shell cmd notification disallow_listener tv.graphene/tv.graphene.Ear
```
If the grant ever vanishes (an update, a reset), the shelf says `music: listener off` and the two lines above bring it back.

## 5. Budgets, guessed before the build

| | Guess | Measured |
|---|---|---|
| APK | +1,000 to 1,400 bytes | +1,388 (19,970 → 21,358) |
| RAM on screen | +0 to 0.3 MB (one controller object) | 14.4 MB PSS total on the stick at 18:16 (16.4 on the 4 Dec build); no controller held, nothing was playing |
| RAM in background | +0 (service unbound) | 5.3 MB PSS on the stick after the grant (was 6.2 before the strand; noise) |
| Draws at rest | 0 | 0 (virtual telly, two 20 s windows, twice) |
| Read cost | one IPC, under 2 ms, on the minute tick | not measured |

Measured on the virtual telly, 12 Dec 18:10: before the grant the shelf said `music: listener off`; after `cmd notification allow_listener` the next minute tick cleared it. After a force-stop the ear never reconnected (`ear=-2`) and the read still worked, so **the read does not need the service bound** (now high confidence). A media key with no session cost 0 drawings and fell through to Android.

Measured on the stick, 18:14 to 18:16: grant written and read back; `ear=0` in the dump (the ear read the list and found nothing playing); `dumpsys notification` lists the ear under *allowed* and *snoozed*, not *live*, so it connected and unbound; `HomeService` rebound after the install. Still to see from the sofa: the line with NTS playing, and Play/Pause from the remote with gra-phene in front.

## 6. QA lists for this strand

**Engineering.** Zero draws at rest; no allocation in `onDraw`; SecurityException caught (grant off must give the "listener off" line, not a crash); no session → no line and no crash; Amazon sessions ignored; keys swallowed only when a session exists; `Ear` kept by R8 under its real name; `apksigner verify`; byte count.

**Motion.** No new motion. The minute-tick redraw already exists; the line rides on it.

**Visual.** The line sits where the shelf's notes sit, muted ink, 28 px note size; never overlaps Settings' second row; cut with an ellipsis, never wrapped.

**LE copy.** The six strings in section 3, lower-case prefix like `river:` and `weather:`; no package names; no company names; "paused 3 min" reads as age, not a promise.

## 7. Open with Laurie (not blocking)

1. A mark on the playing tile (two bars, or the eyes looking at it): a Bronze if wanted.
2. Whether a child's shelf should ever show the line.
3. Bandcamp's behaviour with a D-pad is unproven; its tile may get "not for the remote" if it fails.
