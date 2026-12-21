# 007: Research from the wastes of hobbyist forums and further afield

*3 Dec 2026, late. Answers to Laurie's questions, with sources. Nothing here is built.*

## 1. pretext — extract parts for the launcher?

**Answer: no need.** `@chenglou/pretext` is a JavaScript library that solves a web-browser problem (DOM reflow makes text measurement expensive). Android's `Paint.measureText()` and `StaticLayout` already do the same job natively, with no reflow, and they're what gra-phene already uses. There's nothing to port or extract.

## 2. APK shelf behind a separate password

**Answer: yes, buildable. Here's how.**

The `apk-shelf/` directory already has installers for 12 uninstalled apps, with `deploy.sh` tested for install and remove. A hidden "workshop" screen in gra-phene could show the catalog.

**Design:**
- A different code from the grown-up one (so the kids can't reach it even if they learn the grown-up code).
- Shows a list of available APKs with names and sizes.
- Selecting one doesn't install directly — Android 11 requires `REQUEST_INSTALL_PACKAGES` (a special permission, likely blocked on Fire OS). Instead, selecting one shows the ADB command to run from the Mac, or signals the Mac's `deploy.sh` to install it.
- Better: a companion Mac script watches for a "please install X" file on the stick (via `adb pull`), and triggers `adb install`. Then the launcher just writes a request file and the Mac does the rest.
- Size cost: a list, a code check, an intent or file write. Perhaps 200–400 bytes.

**Simpler version first:** the workshop screen just shows what's on the shelf. The Mac script already handles the actual install. No new permissions needed.

## 3. Voice mode: when and how

**Answer: not soon, but there's a real path now.**

### The discovery: remote-dictation

A project called [remote-dictation](https://github.com/antomanc/remote-dictation) does exactly what we need: offline push-to-talk dictation on a Fire TV Stick using the remote's mic button. It was tested on a 3rd-gen Stick running LineageOS (not Fire OS).

**How it works:**
1. The kernel driver (`hid-ftv-bleremote.c`) decodes the remote's Opus Bluetooth LE audio into 16 kHz mono PCM.
2. An `AudioRecord` thread reads the mic while the voice button is held (arrives as `KEYCODE_SEARCH` on LineageOS).
3. On release, it runs the audio through whisper.cpp (Whisper base.en, q8_0, about 82 MB) or Vosk (about 40 MB).
4. Text is typed into the focused field via an accessibility service.
5. No root, no Google, no internet permission.

**Performance:** 2% word error rate with Whisper, 26% with Vosk. Latency 1.6–2.8 s after releasing the button.

### What this means for us

The approach is proven, but on LineageOS, not Fire OS. On Fire OS, the unknowns are:

| Question | Status |
|---|---|
| Does the remote's BTLE audio stream work the same way on Fire OS? | Likely yes — the hardware is the same. Our own notes say the remote mic is a 16 kHz BTLE input. |
| Does the mic button fire a keycode with vizzini disabled? | Unknown. On stock Fire OS, vizzini (Alexa) grabs it. With vizzini switched off (in the debloat), the button might become a normal keycode. |
| Can AudioRecord read the BTLE input on Fire OS? | Unknown. It needs RECORD_AUDIO permission granted to gra-phene. |
| Can we fit Whisper in a 19.75 KB APK? | No. 82 MB is 4,000 times our budget. |

### The path: stream to the Shard

We can't run Whisper on the stick. But we can run it on the Shard (RTX 4080 Super).

1. **Disable vizzini** (in the debloat — it's already in tier 2).
2. **Grant RECORD_AUDIO** to gra-phene: `adb shell pm grant tv.graphene android.permission.RECORD_AUDIO`.
3. **Capture audio** from the BTLE input using `AudioRecord` on the stick.
4. **Stream to the Shard** over LAN. The Shard runs `whisper.cpp` with its GPU. Projects like [whisper-to-input](https://github.com/tyfnacici/whisper-to-input) already do this (send audio to a LAN whisper.cpp server).
5. **Receive transcription**, act on it in the launcher (search, open an app by name).

**Size cost in gra-phene:** AudioRecord + a socket to the Shard. No Whisper model on the stick. Perhaps 500–800 bytes of Java.

**What the Shard needs:** `whisper.cpp` compiled with CUDA. The RTX 4080 Super should transcribe in real time. This is a separate setup step.

### Timeline estimate

This is a real engineering project, not an evening's work:
- **1 evening:** test whether the mic button fires a keycode with vizzini disabled (the debloat must happen first).
- **1 evening:** build whisper.cpp with CUDA on the Shard and test it from the Mac.
- **1–2 evenings:** add AudioRecord + LAN streaming to gra-phene, integrate with the Shard.
- **1 evening:** test end-to-end, measure latency and accuracy.

Total: about 4–5 evenings, assuming the debloat is done and the Shard cooperates. The first evening is the gate: if the mic button doesn't fire on Fire OS with vizzini disabled, the whole plan stops until we find another way.

## 4. Hitchhiker's Guide scripts on the stick

**Answer: she needs to own a copy.** The radio scripts are copyrighted by Douglas Adams' estate. The published book is *The Hitchhiker's Guide to the Galaxy: The Original Radio Scripts* (edited by Geoffrey Perkins). The ebook is a few pounds.

Once she owns it, I can help get it onto the stick as a text file. The stick has no ebook reader, but gra-phene could show a text file in a simple scroll view — or Stremio/SmartTube are media apps, not readers. The simplest route: put the ebook on the stick's storage, install a lightweight reader from the shelf.

## 5. Could the whole thing be a .riv file?

**Answer: no, not within our constraints.**

### The numbers

From [Rive's official docs](https://rive.app/docs/runtimes/runtime-sizes) (January 2026):

| Target | Download | Install |
|---|---|---|
| ARM-v8a | 2.40 MB | 7.03 MB |
| **ARM-v7a (our target)** | **2.32 MB** | **6.00 MB** |

Our entire APK is **13,107 bytes**. The Rive runtime alone would be **177 times our current size**.

### Why it doesn't fit

- The runtime needs Kotlin and Compose (we use neither).
- It includes HarfBuzz, Miniaudio, SheenBidi, Yoga as static dependencies.
- A `-PnoAudio` flag removes Miniaudio but needs a custom build.
- Even stripped down, the native `.so` alone dwarfs our budget.
- We'd lose system integration: the accessibility service, Home interception, intent launching, all need Java code that can't live inside a .riv.

### What's true about the idea

Rive's state machine model — states, transitions, inputs driving visual changes — is *conceptually* what gra-phene already does. The eyes, the blinks, the locked-button crouch, the lockdown: these are state machines. We're doing Rive's job in about 13 KB of Java instead of megabytes of runtime. That's the art of it.

**A .riv file could be useful for prototyping animations on the Mac** (Rive's editor is free), then reading the state machine logic and re-implementing it in Java. But the .riv itself never goes on the stick.

## 6. Vega OS: is the stick safe?

**Answer: yes, Laurie's stick is safe.** The AFTKM (Fire TV Stick 4K, 2018) runs Fire OS 8. Vega OS affects only:

- Fire TV Stick 4K Select (2025)
- Fire TV Stick HD (2026)
- 3rd-gen Fire TV Stick 4K (2026)

On Vega OS, standard APK sideloading is gone. The only route is a developer account and USB cable. gra-phene, Stremio, Moonlight and SmartTube would not install.

**If Laurie ever replaces the stick:** buy a used AFTKM or another Fire OS model, not a Vega OS one. Or switch to a different platform entirely (a cheap Android TV box).

Sources: [AFTVnews on Vega OS models](https://www.aftvnews.com/these-are-the-fire-tvs-that-dont-support-sideloading-or-downloader-due-to-vega-os-replacing-fire-os/), [Tom's Guide on sideloading](https://www.tomsguide.com/uk/entertainment/streaming-devices/amazon-kills-fire-stick-sideloading-apparently-malware-and-piracy-are-to-blame), [Kunal Ganglani 2026 guide](https://www.kunalganglani.com/blog/fire-tv-sideloading-restrictions).

## Sources

- [remote-dictation (GitHub)](https://github.com/antomanc/remote-dictation) — offline push-to-talk dictation for Fire TV on LineageOS
- [whisper-to-input (GitHub)](https://github.com/tyfnacici/whisper-to-input) — Android keyboard that sends audio to a LAN whisper.cpp server
- [whisper_streaming (GitHub)](https://github.com/E-Sensia/whisper_streaming) — real-time local STT with FastAPI
- [Rive runtime sizes (official)](https://rive.app/docs/runtimes/runtime-sizes) — Android: 2.32 MB download for ARM-v7a
- [rive-android (GitHub)](https://github.com/rive-app/rive-android) — the official Android runtime
- [AFTVnews: Vega OS models](https://www.aftvnews.com/these-are-the-fire-tvs-that-dont-support-sideloading-or-downloader-due-to-vega-os-replacing-fire-os/)
- [XDA: custom launcher on Fire TV](https://www.xda-developers.com/swapping-out-fire-tv-default-launcher-gave-aging-stick-4k-second-life/)
- [SlashGear: Fire TV secret menu](https://www.slashgear.com/1454159/amazon-fire-tv-stick-secret-menu/)
- [How-To Geek: developer menu](https://www.howtogeek.com/your-fire-tv-stick-has-a-developer-menu-that-unlocks-features-amazon-doesnt-advertise/)
- [DEV Community: Whisper + LLM local voice assistant](https://www.local-llm.net/guides/local-voice-assistant/)
