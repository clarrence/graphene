# 020: ear fingerprinting — research and decision

*14 Dec 2026. Answers the question from spec 011: can we identify a track when the media session's metadata is thin?*

## The question

The ear reads whatever apps expose through MediaSession (title, artist, state, position). YouTube shuts its session on leaving, so we remember the last title while away. Can we go further — fingerprint the actual audio to identify tracks the session doesn't name?

## Approaches investigated

### 1. Chromaprint / AcoustID (open audio fingerprinting)
- **How:** C library turns raw PCM into a fingerprint. Identification is a web lookup against AcoustID's database.
- **Size:** ~2 MB native library, needs NDK/JNI build for armeabi-v7a (no Java binding exists).
- **Internet:** fingerprinting is offline, but **identification needs the AcoustID web service** (free non-commercial only; from Jan 2027 needs a user key).
- **Verdict: OUT.** Needs internet for identification (breaks amendment 16 and law 4). The library alone is 30× our APK budget. No Android binding means building and maintaining JNI ourselves.

### 2. AudioPlaybackCapture (capture other apps' audio output)
- **How:** `AudioRecord` + `AudioPlaybackCaptureConfiguration` via a `MediaProjection` token.
- **Requires:** RECORD_AUDIO + a per-session user consent prompt (MediaProjection intent). API 29+.
- **Limits:** only captures MEDIA/GAME/UNKNOWN usages; apps can set `allowAudioPlaybackCapture="false"`. Streaming apps (Stremio, YouTube) commonly do this. Fire OS's MediaProjection on Fire TV is unverified.
- **Verdict: OUT.** Even if we captured audio, we'd still need a database to identify it. The consent prompt is hostile on a TV remote.

### 3. MediaSession metadata (what we already use)
- **How:** `MediaSessionManager.getActiveSessions()` returns metadata: title, artist, album, duration, position, state.
- **Size:** zero — framework API.
- **Internet:** none.
- **Verdict: THIS IS THE PATH.** Already built, already works, no extra cost.

### 4. Metadata + local history
- **How:** hash (title + artist + duration) as a cheap dedup key. Keep a journal of what was played, when, and from which app. Over time, the launcher builds its own catalogue from metadata alone.
- **Size:** a few KB of SharedPreferences.
- **Internet:** none.
- **Verdict: THE EXTENSION.** Cheap, honest, and offline.

## Decision

**No audio fingerprinting.** The ear stays metadata-only. The useful next step is a local play history (a journal, not a fingerprint), which could power:
- "Last played" on the people screen (spec 009 idea from the handover)
- A play button that resumes the last thing
- Per-person listening stats (which app, how often, what time of day)

None of these need audio content or internet.

## What would change this

If the launcher ever gets internet access beyond weather (Laurie's decision), AcoustID becomes possible but still needs the C library compiled for armeabi-v7a and a commercial licence for a released product. The honest path is metadata.
