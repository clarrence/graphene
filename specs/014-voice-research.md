# 014: voice research — press the mic button to text in gra-phene

*13 Dec 2026. Research only, nothing built. Read-only probes run live on the stick (192.168.0.182:5555) this session; raw captures named below. Confidence in brackets. "Verified" = seen in a decompiled source or a live reading on the stick; "design-intent" = a plan, not yet tested; "unmeasured" = plausible, never tested here.*

---

## Recommendation (one paragraph)

The mic button itself is a dead end and should be abandoned as the trigger: Fire OS's key policy swallows it (keycode **322**) before any app or accessibility service can see it, and that wall is vendor-signed and closed (verified, decompiled + live). But the button and the microphone are **separable** — the remote's mic is just a Bluetooth-LE audio input that the system wakes, and it is connected and un-muted on the stick right now (verified live today). So the honest shape of voice is: **a trigger gra-phene owns** (an on-screen push-to-talk, or a D-pad long-press inside its own focused view) → **`AudioRecord` on the BLE input** → **speech-to-text off the stick** (streamed to the Shard, or a cheap LAN/phone path), → text handed straight back to gra-phene. Two unknowns gate everything and both are cheap to test: (1) does a `RECORD_AUDIO` grant to an ordinary app **survive**, given Fire OS's `AudioRecordPermissionEnforcer` revokes it from non-allowlisted apps, and (2) can an ordinary app actually route `AudioRecord` to the BLE remote mic rather than HDMI-ARC. Note gra-phene does not even declare `RECORD_AUDIO` yet (verified). My advice: do not touch voice until the debloat and the design-studio look are done (it is a 4–5 evening strand, per spec 007); when it starts, the very first move is the one-command grant-persistence test in §4, because if the grant will not stick, the whole on-stick plan drops to the phone/Shard fallback and we save ourselves the build.

---

## 1. What is already known about the remote microphone

Gathered from `specs/007-research-3-dec-late.md`, `_archive/stick-liberation/` (the Shard research handoff, the decompiled framework sources, the helper-app source), and the memory notes.

### 1a. The key-code "contradiction", laid side by side

The three numbers in the old notes are **not three rival answers to one question** — they are three different layers, plus one plain mistake. Here they are together:

| Number | What it actually is | Where it comes from | Status |
|---|---|---|---|
| **217** | The **Linux kernel scan code** the remote emits when the mic button is pressed. The keylayout file maps it to the label `ALEXA`. | `/system/usr/keylayout/Vendor_0171_Product_0425.kl`, line `key 217 ALEXA` — **read live today**. | Verified (live) |
| **322** | The **Android keycode** that is actually delivered up the stack when that `ALEXA` label is pressed. | 1 Dec live watch: 191 physical mic-button presses, every one arrived as keycode 322. | Verified (live, 1 Dec) |
| **84** | `KEYCODE_SEARCH`. The **wrong number**. The old Uncle Lols helper (`HomeRedirectService` / `MascotActivity`) and `fleet/qa_voice.py` both waited for / injected 84, so a real press never reached the voice screen — and injecting 84 over ADB bypasses the key policy, so a "pass" proved nothing. | `helper-apk/src/.../MascotActivity.java`; memory note `project-firestick-voice`. | Verified mistake |
| **130** | A single hobbyist gist's claim for the voice key. Conflated scan code with keycode. | `specs/research-2026-12-12/remote.md`, ref to a gist [low]. | Dismiss |

So: **217 is the scan code and 322 is the keycode of the same button press.** The keylayout read live today contains **no `SEARCH` mapping at all** — confirming 84 was never going to fire. Trust the stick's own `getevent`/`.kl` over any blog.

### 1b. What the button does, and why it is closed (verified, 1 Dec, decompiled + live)

- The mic button's keycode **322** is caught by `FireTVKeyPolicyManager` (in `services.jar`) **before any app**, and handed to the vendor IME / assistant — the same wall as the branded APP_1–4 buttons. An accessibility key filter does **not** receive it.
- The two legitimate "foreground app receives the voice key" paths are gated by vendor-signed permissions: `ACCEPT_VOICE_INPUT` (`signature|vendor`), `ACCEPT_VOICE_INPUT_BY_SETTINGS` and the assistant's `SPEECH_RECOGNIZER` (`signature|privileged`). **Closed to an ordinary app.**
- On button-down the key policy calls `AudioManager.setParameters("search_source_…")` naming the remote — **this is the switch that wakes the BLE mic.** The button's only real job, for us, is that it wakes the mic; we cannot have the button, but we may be able to wake the mic ourselves.

### 1c. The microphone itself (verified live today + 1 Dec)

- The remote is a **BLE audio input**. Live today in `dumpsys audio` → Connected devices: `[DeviceInfo: type:0x84000000 (bt_ble) name:Amazon Fire TV Remote addr:90:39:5F:01:AA:AC]`. It is connected **now**.
- In `dumpsys input` the Fire TV Remote reports `HasMic: false` — i.e. the mic is **not** an input-event device; it is a separate audio endpoint. This is the hardware fact behind "button and mic are separable."
- 1 Dec live watch: a 16 kHz mono PCM input opened and its signal level rose and fell while speaking. The mic hardware is **not locked**.
- The mic is **not muted**: `dumpsys audio` → `mic mute FromSwitch=false FromRestrictions=false FromApi=false from system=false` (live today). Matters because Fire OS's enforcer (below) checks a "complete mic access" state.
- Only **one** capture slot: the vendor assistant held it open for minutes after a press (1 Dec). Freeing it may need the assistant reversibly disabled.

### 1d. The real permission wall (verified today, decompiled — this is new emphasis)

The older notes said "`RECORD_AUDIO` declared but never granted" and "a sideloaded app loses `RECORD_AUDIO` at every reboot." The mechanism is now pinned down. Fire OS ships `com.amazon.android.service.audio.AudioRecordPermissionEnforcer`:

- On every **Arcus sync** and on `PACKAGE_ADDED` / `PACKAGE_REPLACED`, it runs `revokePermissionIfAppNotInAllowlist()` → `revokeRuntimePermission(pkg, RECORD_AUDIO)` for any package that is **not a system app**, **not on the Arcus allowlist**, and **not installed through a trusted store** (`com.amazon.venezia` or `com.amazon.device.rdmapplication`).
- `shouldAllowMicAccess(pkg)` gates live mic opens on the same allowlist / system-app test when "complete mic access" is not fully on.

**Live fingerprint of the enforcer, read today:** three non-system apps declare `RECORD_AUDIO` — `com.firestick.homeredirect`, `app.smarttube.fdroid`, `com.stremio.one` — all three have `installer=null` (not a trusted store), and **none currently holds the grant**. That is exactly what the enforcer would leave behind. (It is also consistent with the grant simply never having been made; §4's test tells the two apart.)

**Consequence:** `pm grant tv.graphene RECORD_AUDIO` will likely be **revoked** on the next sync/reboot unless gra-phene is added to the allowlist (an Arcus-synced system resource we cannot write) or is a system app (it is not, and making it one is not reversible-only). This is the true gate, above and beyond the button.

### 1e. The proven approach on other hardware (from 007)

`remote-dictation` (GitHub) does offline push-to-talk on a 3rd-gen Stick — but on **LineageOS**, where the button arrives as a plain `KEYCODE_SEARCH` and `RECORD_AUDIO` is not clawed back. Neither is true on Fire OS. So it is a proof the **audio pipeline** works on this class of hardware, not a recipe we can run.

---

## 2. What can be confirmed on the stick, read-only (run this session)

Commands run against `192.168.0.182:5555`. Nothing was changed; no screen opened; no `setprop`; no grant. Raw captures in the session scratchpad: `getprop.txt`, `dumpsys_input.txt`, `dumpsys_audio.txt`, `getevent_lp.txt`, `remote_keylayout.kl`.

**Command card — the four read-only probes**
```bash
adb -s 192.168.0.182:5555 shell getprop            # device identity + any voice props
adb -s 192.168.0.182:5555 shell dumpsys input      # input devices, keylayout, HasMic
adb -s 192.168.0.182:5555 shell dumpsys audio       # connected audio devices, mic-mute state
adb -s 192.168.0.182:5555 shell getevent -lp        # input-device capabilities (lists, does not read presses)
```
- `getprop` → device identity; `dumpsys X` → dump the live state of service X; `getevent -lp` → **-l** human-readable labels, **-p** print capabilities and exit (so it never waits for or records a key press — read-only and safe).

**What came back:**

| Probe | Reading | Meaning |
|---|---|---|
| `getprop` | `ro.product.device=karat`, `model=AFTKM`, release `11` / sdk `30`, `Fire OS 8.1.8.6 (RS8186/3977)`, `ro.hardware=mt8696` | Matches every prior note. No stray `alexa/voice/mic` props of use. |
| `dumpsys input` | Device 10 "Amazon Fire TV Remote", `/dev/input/event5`, vendor `0x0171` product `0x0425`, KeyLayout `Vendor_0171_Product_0425.kl`, **`HasMic: false`** | Mic is not an input-event device → separate audio endpoint, as expected. |
| keylayout file | `key 217 ALEXA`; **no `SEARCH` line**; also `638 BUTTON_1`, `639 BUTTON_2` (customisable), `640 BUTTON_3 (HEADSET)`, `744–747 APP_1..4` | Confirms 217→ALEXA and kills the "84 / SEARCH" path at the source. |
| `dumpsys audio` | Connected devices include `type:0x84000000 (bt_ble) name:Amazon Fire TV Remote`; `mic mute … =false` everywhere | The BLE mic is a **connected, un-muted** audio input right now. |
| `pm` / `dumpsys package` | `tv.graphene` v0.1-wireframe declares **0** `RECORD_AUDIO`; the 3 apps that do declare it are `installer=null` and currently **ungranted** | gra-phene can't record at all yet; the enforcer fingerprint is visible. |
| controller | No Nintendo/`057e`/event6 in the input list | Pro controller **not connected** right now (so not available as a trigger today). |

---

## 3. The shortest honest path: mic button → text in gra-phene

The button cannot be our trigger (§1b). So the real pipeline is five steps. Size costs are **Java added to the gra-phene APK**; the STT model never enters the APK. Current APK ≈ 26,962 bytes, budget 42 KB (~16 KB free), so the launcher-side cost fits easily.

| # | Step | How | Status | APK size cost |
|---|---|---|---|---|
| 1 | **Trigger gra-phene owns** (not the mic button) | On-screen push-to-talk tile, or a D-pad long-press caught in gra-phene's own focused `View.onKeyDown`. The Pro controller's HEADSET/custom button is a candidate only when it is connected. | design-intent | ~150–300 B |
| 2 | **Declare + hold `RECORD_AUDIO`** | Add `<uses-permission android:name="android.permission.RECORD_AUDIO"/>`; grant via `pm grant`. **Open question: does it survive the enforcer?** (§1d, §4) | unmeasured (gate) | ~60 B (manifest) |
| 3 | **Open the BLE mic** | `AudioRecord` with `VOICE_RECOGNITION` source at 16 kHz mono; `setPreferredDevice()` to the `bt_ble` endpoint so it does not grab HDMI-ARC. May need the vendor assistant reversibly disabled to free the single slot, and may need `setParameters("search_source_…")` to wake it (reserved? unknown). | unmeasured | ~300–500 B |
| 4 | **Speech-to-text, off the stick** | Whisper/Vosk do **not** fit in-APK (82 MB / 40 MB vs a 42 KB budget — 007). Three on-/near-device routes, ranked by "listening stays in the room": **(a)** a tiny LAN socket streaming 16 kHz PCM to the Shard running `whisper.cpp` + CUDA; **(b)** a *separate* sideloaded STT helper app on the stick (Vosk-small / sherpa-onnx — a separate APK, 0 bytes to gra-phene) that returns text via intent/socket; **(c)** push-to-talk from Laurie's phone over the LAN, stick never records. | design-intent | ~300–400 B (socket); **0 B** for the model |
| 5 | **Text into gra-phene** | Because gra-phene itself did the recording, it gets the string back **directly** — no accessibility-service text injection needed (that is where remote-dictation spends its complexity; we skip it). Act on it: launch an app by name, switch shelves, etc. | design-intent | ~100–200 B |

**Launcher-side total: ~0.9–1.5 KB of Java.** The heavy part (the model) lives on the Shard or in a separate helper APK, never in the 42 KB.

**Fallback ladder** (each rung is the result that drops you to it), from the Shard handoff:
1. Remote BLE mic → recognised (headline). *Drops if step 2 or 3 fails.*
2. A cheap paired Bluetooth mic/headset as its own input → recognised. *Drops if the BLE remote input can't be routed but another mic can.*
3. Push-to-talk from the phone on the LAN → stick. *The floor: no stick mic at all.*

---

## 4. The first on-stick test that needs Laurie's yes

**Why this one first:** step 2 above is the gate. If a `RECORD_AUDIO` grant to an ordinary app does **not** survive a sync/reboot, the entire on-stick mic plan is blocked and we go straight to the phone/Shard fallback — no build wasted. This test is pure commands, changes one reversible thing, and is decisive. It needs Laurie's yes because it **grants mic permission to a third-party app** and **reboots the stick**.

**Test — does a `RECORD_AUDIO` grant stick?** (uses `com.stremio.one`, which already declares it and is ungranted now, so no gra-phene rebuild needed)

```bash
adb -s 192.168.0.182:5555 shell pm grant com.stremio.one android.permission.RECORD_AUDIO
```
```bash
adb -s 192.168.0.182:5555 shell "dumpsys package com.stremio.one | grep RECORD_AUDIO"
```
*(expect to see it now granted)*
```bash
adb -s 192.168.0.182:5555 reboot
```
*(wait ~90 s for the stick to come back, then reconnect)*
```bash
adb -s 192.168.0.182:5555 shell "dumpsys package com.stremio.one | grep RECORD_AUDIO"
```
**Reading:** if the grant is **gone** after reboot → the enforcer revoked it → the on-stick mic plan needs the allowlist (which we can't write) → drop to fallback (b)/(c). If the grant **survives** → the enforcer is not clawing it back here → the on-stick path is open and the next test is a 60-line recorder build that opens `AudioRecord` on the BLE device and shows a live level meter.

**Undo (run regardless of result):**
```bash
adb -s 192.168.0.182:5555 shell pm revoke com.stremio.one android.permission.RECORD_AUDIO
```
This returns Stremio to exactly its current state (ungranted). The reboot has no undo but is harmless and reversible by its nature.

*Lighter, slower variant (no reboot):* grant, then simply re-check after a day of normal use — an Arcus sync will fire on its own. Decisive only if it comes back revoked; a reboot forces the question now.

---

## Sources

- Live stick probes, 13 Dec 2026 (scratchpad: `getprop.txt`, `dumpsys_input.txt`, `dumpsys_audio.txt`, `getevent_lp.txt`, `remote_keylayout.kl`).
- `_archive/stick-liberation/research/framework/fos-src/.../AudioRecordPermissionEnforcer.java` — the revoke-if-not-allowlisted mechanism (decompiled).
- `_archive/stick-liberation/research/framework/fos-src/.../FireTVKeyPolicyManager.java` — key-322 interception (decompiled).
- Memory note `project-firestick-voice` — the 1 Dec live watch (191 presses, keycode 322, 16 kHz PCM stream, single mic slot).
- `_archive/stick-liberation/notes/HANDOFF_RESEARCH_SHARD.md` — the smallest-experiment framing and the fallback ladder.
- `specs/007-research-3-dec-late.md` §3 — remote-dictation, Whisper/Vosk sizes, the stream-to-Shard plan, the 4–5 evening estimate.
- `specs/research-2026-12-12/remote.md` — the 12 Dec shallow sweep (buttons, the 130 claim, the reboot-revoke blog lead).

---

## 5. Result of the first test (13 Dec 2026, about 14:20, run on Laurie's yes)

- Before: `com.stremio.one` declared `RECORD_AUDIO`, not granted.
- `pm grant` worked: `android.permission.RECORD_AUDIO: granted=true` (verified).
- After `adb reboot`: the grant was **gone**. Read twice, at under 1 minute and at about 1 minute of uptime; the runtime-permissions section was empty both times (verified).
- What removed it: **not seen**. A log search for the enforcer and for a revoke found nothing, so "the enforcer did it" fits the decompiled code but is not proven by this run.
- Undo run (`pm revoke`); Stremio is as it was before the test.
- Not tested: whether the microphone can be opened at all while a fresh grant is still in place (the `shouldAllowMicAccess` gate), and whether a grant survives a sync without a restart.

**Meaning:** an ordinary app does not keep the permission across a restart on this stick. The on-stick path only stays open if something re-grants it after every start (only ADB can), and only if the microphone opens during that window.

---

## 6. Result of the level-meter test (13 Dec 2026, 16:13 by the stick's clock; test build 30,398 bytes, `Mic.java`)

Set-up: gra-phene declares `RECORD_AUDIO`, granted from the Mac with `pm grant`; key F12 sent from the Mac starts 8 seconds of listening (16 kHz, mono, `VOICE_RECOGNITION`) and draws the level. Raw log: session scratchpad `mic-run3.txt.full` (not kept in the repo).

- **The microphone opened.** No refusal, no error, with gra-phene in front (verified).
- **Real sound arrived:** 30 or more readings in a row between 19,000 and 30,000 out of 32,767, about 4 seconds, while Laurie spoke. She saw the bar move on the telly (verified, log + her eyes).
- **Sound only flows after the remote wakes its microphone.** Listening started at 16:13:53 and got nothing for 19 seconds. Three readings came straight after a `search_source_…` message at 16:14:11, then nothing for 10 seconds, then a steady flow from the next `search_source_…` message at 16:14:22 (verified by timestamps). Not yet known: whether only the mic button sends that message or any remote key does, and whether the flow needs the button held.
- **The app cannot see the remote in its list of inputs.** It was offered types 10 and 25 only, and the system reported no routed device, yet the sound that arrived was the remote's (medium: by level and timing, not by a device name).
- **The grant survived a reinstall** (`install -r`, read 5 seconds after). It did not survive a restart (section 5).
- **BUTTON_1 (key 188) is not ours:** `FireTVKeyPolicyManager` hands it to the stick's customisable-button service. Do not use it as a trigger.
- Fault in the test itself: while the microphone is asleep the read waits for ever, so a second press does nothing until sound arrives.

**Meaning:** the on-stick route is open while the grant is in place. The next unknown is whether gra-phene can wake the microphone itself by sending the same `search_source_…` message (`AudioManager.setParameters`), so that our own key starts it and not the mic button.

**New idea from Laurie, same day:** the stock voice search fails ("unable to connect to the server") because its server is blocked. Our own keyboard with a talk key could put spoken text into any app's search box. Unmeasured: whether Fire OS lets the keyboard be changed on this stick.

---

## 7. Result of the wake test (13 Dec 2026, 16:25 by the stick's clock)

Test: three 8-second listens with gra-phene in front and no remote button pressed. One plain; two after gra-phene read the remote's details from the sound system (`getParameters("search_source_pid;search_source_serial;search_source_vid")`, 166 characters came back) and sent them straight back with `setParameters`.

- **No sound at all in any of the three:** 240 readings, every one empty (0 samples) (verified).
- The sound system did log our message arriving, so it was not refused; it simply does not wake the remote (verified).
- What does wake it, from the 16:14 log: in the same millisecond as the mic-button report, the Bluetooth layer writes a 2-byte report (`0xf2`) to the remote, before the key policy or the voice app run. An ordinary app cannot write that report (design-intent: not tried, it needs a system-only Bluetooth permission).

**Meaning:** our own key cannot start the microphone. The mic button is the only switch, and it is a physical one: the remote sends nothing until it is pressed. So the shape of voice is: gra-phene listens while it is in front, and sound exists only while someone holds the mic button.

**Next unknowns, in order:** (1) pressing the mic button also starts the stock voice app (`com.amazon.vizzini`), which shows its failing search screen; does the microphone still stream to us with that app switched off (`pm disable-user`, reversible)? (2) the permission is lost at every restart; what re-grants it. (3) where the speech is turned into text.

---

## 8. Mic button with the stock voice app switched off (13 Dec 2026, 16:39 by the stick's clock)

`pm disable-user --user 0 com.amazon.vizzini` reported "new state: disabled-user" (verified). Its process (pid 1999) was still running afterwards and `am force-stop` did not end it; it is a persistent system process, so it lives until the next restart (verified).

- **First listen, Laurie holding the mic button:** 41 of 80 readings above 3,000, loudest 32,767 (the top of the scale, so close speech clips) (verified).
- **Second listen, after the button was let go:** nothing, 79 empty readings (verified). Sound follows the button.
- **Third listen did not run:** gra-phene was no longer in front. The leftover voice process was still logging during the run (50 lines), so it probably still put its screen up. Not seen directly.

**Meaning:** the mic button still delivers sound to gra-phene with the voice app marked off. Whether its screen stops appearing cannot be judged until the stick restarts and the leftover process is gone. After a restart `RECORD_AUDIO` must be granted again from the Mac.

---

## 9. After the restart (13 Dec 2026, 16:41 by the stick's clock)

- **The stock voice app came back on.** After `adb reboot`, `com.amazon.vizzini` reads `enabled=1` for user 0 and is running again (pid 3039). Kids, Luna and the video app, switched off the same way on other days, stayed off (verified). So something on the stick re-enables this one at start-up, and since its running copy cannot be stopped without a restart, `pm disable-user` cannot keep it off. What re-enables it: not found.
- **gra-phene's `RECORD_AUDIO` was still granted** about 45 seconds after the restart, before it was granted again by hand (verified, one reading). Stremio's grant was gone within a minute of the earlier restart. Why they differ is unknown (gra-phene was the Home app and in front; Stremio was not running). It may still be removed later by a sync. Re-check it over the next days before relying on it.
- The Home helper was still on, the remote still connected, and gra-phene was in front after the restart (verified).

**Where this leaves the voice app's screen:** it cannot be switched off for good from the Mac. Routes left, none tried: let the Home helper send its screen away while gra-phene is in front; or live with it and take the sound anyway (both apps received sound at once in sections 6 and 8).

**Listening run after the restart (16:43 to 16:44):** with the stock voice app back on and the mic button pressed ten times, two 8-second listens each took 40 or more loud readings (loudest 31,060 and 21,809); the third, with the button let go, stayed quiet. gra-phene still had focus before each listen, so the stock voice screen did not take the front at those moments (verified by focus checks; whether it drew anything over the top is for Laurie's eyes). The permission was still granted three minutes after the restart.
