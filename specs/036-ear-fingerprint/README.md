# 036 The ear, with a fingerprint

Research and a reference. Nothing in `app/` changed. No device touched. No network used. Written 14 Dec 2026.
Labels: **verified** = read in local code or docs; **likely** = standard Android knowledge, not tested here; **guess** = my estimate.

## 1. Can an ordinary app hear another app?

| Path | Verdict | Label |
|---|---|---|
| AudioPlaybackCapture | Needs `RECORD_AUDIO`, plus a MediaProjection consent dialog every time, plus the playing app allowing capture (default allowed if it targets API 29+). Whether Fire OS 8 ships the dialog, and whether NTS opts out, are unknown. | verified (docs via 021), NTS unknown |
| `REMOTE_SUBMIX` / `CAPTURE_AUDIO_OUTPUT` | Signature permission. An ordinary app cannot hold it. Dead. | likely |
| Visualizer on session 0 | Needs `RECORD_AUDIO` and `MODIFY_AUDIO_SETTINGS` (both in our manifest). Since API 28 the global mix needs `RECORD_AUDIO` and is the one Android has been closing; on API 30 it may throw or return silence. Output is 8-bit, poor for fingerprints. Cheap to try; I expect a refusal or silence. | likely |
| Notification listener (`Ear`) | Reads titles the playing app publishes. No audio. NTS publishes show or channel name only (021). | verified |
| The remote's mic | Proven in `Mic.java`: 16 kHz, only while the button is held, hears the room, not the telly's feed. A manual "name this" press only. | verified (code), quality guess |

**Honest candidates:** MediaProjection capture (if the dialog exists and NTS allows it) and the remote's mic for a deliberate press. Visualizer is a ten-minute test, unlikely to help.

## 2. The fingerprint

`Fingerprint.java` is a Shazam-style constellation. Steps: 512-point FFT every 256 samples, strongest bin in each of four bands per frame, then each peak is paired with the next three peaks within 30 frames. Hash = low bin, high bin, frame gap, packed in one int. Output is `[hash, frame, hash, frame, ...]`. `score(a, b)` counts hashes that agree on one time offset, so a start 0.5 s late still matches.

Test output (`test-output.txt`, JDK 17 on the Mac, 8,000 Hz, 12 s tunes):

```
hashes: A=2590 B=2496 query=2293
A vs A (self)        : 6818
A vs A noisy, -0.5 s : 5206
B vs A noisy, -0.5 s : 561
A vs B               : 712
fingerprint 12 s of audio: 2.5 ms on this Mac (JIT warm-up included)
```

The right tune scores 7 to 9 times the wrong one, through noise as loud as the music and a 0.5 s offset. Caveat: synthetic tones; real radio will be worse (guess). `Fingerprint.class` is 2,377 bytes (limit lifted, not trimmed). `score` is a plain double loop: fine for one track, too slow for a catalogue.

## 3. The hard truth

A fingerprint names nothing. A name needs a catalogue.

| Option | Needs internet | Names an unknown track | Notes |
|---|---|---|---|
| (a) Heard-before memory | No | No. Says "heard this Tuesday" | Store hashes of clips already heard, match new ones. |
| (b) Small catalogue baked on the Mac from Laurie's own music | No | Only her music | Names what she owns; NTS is mostly not that. |
| (c) Mac sends fingerprint to an outside service, shown as "guess" with its age | Yes, from the Mac | Sometimes | Matches spec 021's route; stick stays silent. |

**Recommendation: (c), done on the Mac, not the stick**, as spec 021 already says: the Mac listens to NTS's public stream URL and the stick fetches one text line. Keep (a) as a later, free extra.

Capture on the stick is unproven and needs a consent dialog a TV may lack. If section 4 shows it works, the stick could fingerprint a 10 s clip locally and send only hashes, about 2 KB.

**Costs, stick-side version:**
- Bytes: about 5 KB in all (guess): 2.4 KB fingerprint, capture and sender.
- Permissions: `RECORD_AUDIO` already held; MediaProjection needs a foreground service of type `mediaProjection` (likely).
- Internet: **a new request; needs Laurie's yes in her own words** (host, rate, what is sent). The Mac route changes nothing on the stick.
- Heat: a 512-point FFT is about 25,000 operations; 31 frames a second is under 1 million operations a second, under 1% of one A55 core even at 10 times the Mac's JIT time (guess). Run once a minute, so zero frames at rest holds.

**Measure on the stick first:** the consent dialog, NTS's target SDK, real `hashes()` time on 10 s, temperature before and after ten runs, the service's hit rate on real NTS audio, and the Mac stream's lag.

## 4. Plan to test capture later (not to be run now)

Needs Laurie's yes. Use a debug build.

1. `adb shell dumpsys package nl.sanderjanssen.ntstv | grep -i targetSdk` . 30 or higher: capture allowed by default. 28 or lower: blocked, stop here.
2. `adb shell pm grant tv.graphene android.permission.RECORD_AUDIO` (already granted? `adb shell dumpsys package tv.graphene | grep RECORD_AUDIO`).
3. Build a test Activity that calls `createScreenCaptureIntent()` and watch: `adb logcat -s ActivityManager | grep -i -E "media.projection|screenrecord"`. Dialog appears: path open. `ActivityNotFoundException` or instant cancel: path closed.
4. Start NTS playing. Run the capture for 10 s into a file via the test Activity; `adb pull` it; play it on the Mac. Speech heard: capture works. Silence: NTS opted out (`USAGE` or policy). 
5. Visualizer: `new Visualizer(0)`. `UnsupportedOperationException` or `RuntimeException`: closed. Values all 128: silent. Varying: open (unlikely).
6. Thermal: `adb shell dumpsys thermalservice` before, and after ten captures.

Result table: dialog missing = stop, use the Mac route; dialog present and clip silent = NTS blocks, Mac route; clip audible = stick-side route possible, ask Laurie about the internet host.
