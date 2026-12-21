# 031: The remote, button by button (13 Dec 2026, night)

*Read-only research. Nothing on the stick was changed. No key was pressed, no screen opened, no broadcast sent. Nothing else in the project was edited.*

Tags: **verified** = I saw it on the stick tonight, or read it in the BozosCorp key code we decompiled earlier. **likely** = evidence, not seen. **unknown** = could not find out.

Builds on `specs/020-buttons-research.md` and `specs/014-voice-research.md`. Where tonight disagrees with them, section 7 says so.

Sources tonight: `dumpsys input`, `getevent -pl`, the layout file `Vendor_0171_Product_0425.kl`, `dumpsys package`, `dumpsys hdmi_control`, `dumpsys media_session`, `dumpsys accessibility`, `cmd package resolve-activity` and `query-activities`, `settings list`, `logcat -d`. The key code is the decompile of the stick's own key policy in `_archive/stick-liberation/research/framework/fos-src/.../keypolicymanager/` (FireTVKeyPolicyManager.java, CustomAppLauncher.java). Same build as the stick (Fire OS 8.1.8.6): **likely**, not re-checked byte for byte.

---

## 0. The one idea that explains everything

A key press goes through gates, in this order:

1. The remote talks to the stick over Bluetooth. The kernel sees a scan code.
2. The layout file turns the scan code into an Android key.
3. **BozosCorp's key policy** (inside the system, `FireTVKeyPolicyManager`) looks at the key first. For some keys it does its own job and says "consumed". The key goes no further. No app, and no accessibility service, ever sees it.
4. If the policy lets it through, an accessibility service that asked for keys can see it (and must say "not mine" to let it on).
5. Then the app in front gets it.
6. If the app ignores a media key, the system hands it to the active media session.

So "can an app get this button" is really "does the key policy eat it at gate 3". Section 1 sorts every key.

---

## 1. Every key on the remote

### What the stick lists

**Verified tonight.** `getevent -pl` lists six input devices:

| Device | What it is |
|---|---|
| `Amazon Fire TV Remote` (event5) | The remote. Its capability list is a huge generic list of keys (the whole keyboard). That list says what the Bluetooth descriptor *allows*, not what buttons exist. The layout file is the real list. |
| `kcmouse` (event4) | A virtual mouse. Not a button source. |
| `WOW_INPUT_DEVICE` (event3), `hdmipower` (event0) | Each only has `KEY_POWER`. Likely: wake-on-wireless and an HDMI power signal. |
| `WOBLE_INPUT_DEVICE` (event1) | Only has `KEY_WAKEUP`. Likely: wake on Bluetooth LE (the remote waking the stick). |
| `amazon_touch` (event2) | A touch pad that reports `BTN_TOUCH`. Unknown what drives it. |

`dumpsys input` (verified): the remote is vendor 0x0171, product 0x0425, and uses the layout file `/system/usr/keylayout/Vendor_0171_Product_0425.kl`. Its version number is 0x003a (58). There is no `/vendor/usr/keylayout/` folder on this stick; the layouts are all in `/system/usr/keylayout/`.

### The layout file, read tonight (verified), with Android key numbers

How I got the Android numbers: standard Android numbers where the key is a standard one; numbers from the key policy code where BozosCorp added keys (tags say which).

| Scan | Layout name | Android key | Who gets it today | What an ordinary app can do |
|---|---|---|---|---|
| 116 | POWER | 26 POWER | Key policy, `handlePowerKeyEvent` (verified in code). On a stick with the Device Control feature (this stick: feature `amazon.software.device_control` = true, verified), a press while the screen is on is **consumed** ("DC is enabled..."). While asleep it passes on. | **The system eats it.** |
| 217 | ALEXA (the mic) | 322 (verified live 1 Dec) | Key policy `handleSearchEvent`: wakes the remote's mic and opens the stick's assistant. | **The system eats it.** Accessibility does not get it. Closed (014). |
| 96 | DPAD_CENTER | 23 | Passes through. | **An app in front gets it.** Our service could also see it. |
| 103 / 108 / 105 / 106 | DPAD_UP / DOWN / LEFT / RIGHT | 19 / 20 / 21 / 22 | Passes through. | **An app in front gets it.** |
| 172 | HOME | 3 | Key policy `handleHomeKey` runs (it sends a "home pressed" intent to BozosCorp packages) and **returns "not consumed"**, so Home goes on to the stock home. Verified in code. | **Our accessibility service could get it** (see below), but only as a key *beside* the system's own Home. We cannot stop the stock home opening. We catch the window it opens (works today) or the key (built, not yet seen to fire). |
| 158 | BACK | 4 | Key policy `handleBackEventLongPress`: starts a 3 second timer (a long press broadcasts `BACK_LONGPRESSED`) and **returns "not consumed"** (verified in code). | **An app in front gets it.** Our service could see it. The long-press broadcast needs `RECEIVE_CUSTOM_KEY_ACTION` (signature or amazon, verified), so we cannot hear it. |
| 139 | MENU | 82 | Passes through. (It is consumed only if a BozosCorp app has registered for it over a signature-protected channel: `GET_KEYEVENTS` is signature or amazon, verified.) | **An app in front gets it.** |
| 168 / 208 / 164 | MEDIA_REWIND / FAST_FORWARD / PLAY_PAUSE | 89 / 90 / 85 | Passes through (code only touches 85 in the registered-app case). | **An app in front gets it.** If no app handles it, likely the system sends it to the active media session (that is how `Music` plays and pauses a shelf app). **Likely.** |
| 113 | VOLUME_MUTE | 164 | Key policy `handleVolumeControlEvent` toggles the stick's music mute itself and **returns "consumed"** (verified in code). | **The system eats it.** |
| 114 / 115 | VOLUME_DOWN / UP | 25 / 24 | Same function. It changes the stick's own music volume and returns "consumed" (verified in code, all branches I read). | **The system eats it.** (See section 4 for what it controls.) |
| 362 | LIVE_TV | 300 (verified from the stick's key table in 020) | Key policy treats 172 and 300 as "the channel guide button" (020). A generic key map starts something; I could not find which. | **Unknown.** Probably the system eats it. |
| 402 / 403 | CHANNEL_UP / DOWN | 166 / 167 (standard Android) | Nothing in the key policy mentions them. | **Likely: an app in front gets it.** Our service could see it. Not tested. |
| 249 | SETTINGS | 176 | Key policy hands it to `CustomAppLauncher`. On a stick that is not a TV set, it sends an **ordered broadcast guarded by `RECEIVE_SETTING_BUTTON_PRESSED_ACTION`** (signature or amazon). Key consumed. | **The system eats it.** |
| 744 / 745 / 746 / 747 | APP_1 / APP_2 / APP_3 / APP_4 (the four branded buttons) | Likely 293 / 294 / 295 / 299 (the key numbers the launcher code uses for Netflix, Prime Video, "app 3", "app 4"). The order of scan code to key number is **likely**, not seen. | Key policy `startAppKeyService` -> `CustomAppLauncher`. **Consumed.** Section 2. | **The system eats it.** But see section 2: one of them ends in an intent that another app could answer. |
| 638 / 639 | BUTTON_1 / BUTTON_2 (customisable shortcuts) | 188 / 189 (verified in code) | Key policy -> `CustomAppLauncher.handleCustomButtonEvent` -> broadcast `CUSTOM_BUTTON_EVENT`. **Consumed.** Section 3. | **The system eats it.** |
| 640 | BUTTON_3 (headset button) | 190 (standard Android) | Not named in the policy code I read. | **Likely: an app in front gets it.** Unknown whether any physical button sends it. |
| 767 | BUTTON_16 | 203 | Key policy: "Virtual key for logging received" -> starts the connectivity controller, **consumed** (verified in code). | **The system eats it.** Probably no physical button sends it. |

Three more keys exist in the policy but not in this layout, so this remote cannot send them: 307 (Recents), 308 (Tempo/Luna), 350 (Quick Action). They are for other remotes.

I cannot tell from the stick which of these keys have a **physical button** on Laurie's remote. The layout lists what the stick would accept, not what the plastic has. Laurie names the buttons she has; the press session in section 5 turns each one into a key number.

### Does `HomeService` already ask for keys? (verified)

Yes. `app/res/xml/home_service.xml` has `android:accessibilityFlags="flagRequestFilterKeyEvents"` and `android:canRequestFilterKeyEvents="true"`. `dumpsys accessibility` tonight shows the service bound with `capabilities=8`, which is exactly "can filter key events". `HomeService.onKeyEvent` exists and returns `false` (never swallows). It only acts on Home: it writes the log line `home key seen` and, 600 ms later, may bring gra-phene back.

`dumpsys input` also shows `InputFilterEnabled: true`, which is what the accessibility key filter switches on. **Verified.**

What is **not** known: whether the Home key really arrives in `onKeyEvent` on this stick. The log on the stick only starts at 23:02 tonight and holds no `home key seen` line. **Unknown**, and 020 already said the same. The `android:packageNames` line does not limit keys, only window events.

What the service can see, in theory: any key the key policy lets through (D-pad, Back, Menu, Home, play/pause, rewind, fast forward, probably channel up and down). It cannot see the "system eats it" rows.

---

## 2. The four branded buttons

### What the system does on a press (verified in the decompiled code)

On key down, for these buttons, the policy:

1. Starts a loading screen first (`com.amazon.tv.keypolicymanager` `AppInterstitial`), then
2. Checks the network is "connected" and the stick is registered, then
3. Runs the job for that button, then removes the loading screen.

The job per button, for **this** remote:

| Key (likely) | Job | Target on Laurie's stick |
|---|---|---|
| 293 (Netflix) | If `com.netflix.ninja` has a launch screen: start it. If not: start an intent `VIEW amzns://apps/android?asin=B00OGRMULA&clickStreamReftag=r_btn_app_1`. | `com.netflix.ninja` is **not installed** (verified: not in `pm list packages -u`). So the second path runs. Tonight `resolve-activity` for that address gives exactly one answer: `com.amazon.venezia/.pdi.AppLaunchActivity` (BozosCorp's app store, enabled). So Netflix press = open the store page for Netflix. **Verified** for the lookup; **likely** for the press itself (not seen). The store page probably shows an error, because the store's servers are blocked at DNS. |
| 294 (Prime Video) | Starts an intent with the action `com.amazon.firebat.action.YAC_LAUNCH`, no address, no package. If nothing answers, the system logs "Could not find PrimeVideos activity" and does nothing. | `com.amazon.firebat` is **installed and disabled** (`enabled=3`, "lastDisabledCaller: shell", verified). Tonight `resolve-activity` and `query-activities` for that action both say **No activity found**. So a Prime press does **nothing visible** except a flash of the loading screen. **Verified** for the lookup, **likely** for the press. |
| 295 and 299 (the other two) | `mapKeyToApp(...)`. The result depends on a "remote SKU" number. For a SKU the code does not know, it returns "Undefined" and does nothing. | The remote's version is 58 (0x3a). The allowed list in the code (10 to 19, 21, 22, 26, 34, 35, 36, 40, 46, 53, 60, 71, 72, 73) does not contain 58, so the code falls back to the property `persist.sys.remote.sku`. That property is **empty** tonight (verified), so the SKU is 0 and both buttons do nothing but flash the loading screen. **Likely** (the trace is by reading, not by watching). |

Other targets, for completeness (verified present or absent tonight): `com.amazon.spiderpork` (Luna) installed and disabled. `com.amazon.venezia` (the store) enabled. `com.amazon.tv.keypolicymanager` present. `com.hulu.plus`, `com.disney.disneyplus` not installed.

### Is there a path into gra-phene? Honest answer: one, narrow.

**The keys themselves: no.** They are consumed before any app, and the permissions around them are signature or amazon (verified). Nothing changes that without root.

**The intent a press ends in: yes, for Prime Video, maybe.** The system starts it with a plain "start whatever answers this action". Nothing checks who answers. Tonight **nobody** answers, because the real answerer (`com.amazon.firebat`, activity `IgnitionActivity`, filter: action `com.amazon.firebat.action.YAC_LAUNCH` plus the default category, verified in `dumpsys package`) is switched off. If gra-phene declares an activity (best: an `activity-alias`) with that same action and the default category, then that press would resolve to gra-phene, the only match.

What would make it fail (all **unknown** until tried):
- The key numbers: if scan 745 is not Prime (294), the route is a different button. The press session (section 5, test 1) settles this.
- The stick re-enables `com.amazon.firebat` (it re-enables some packages at restart, per the voice notes). Then two things answer and the system shows a chooser. Check `pm list packages -d` for `firebat` before each test.
- Some condition earlier in the chain eats the press (loading screen, registration check). I read these and saw nothing that blocks it: `frozenMode` is null tonight (verified), the network check only asks "is a network connected".

**Netflix: a different, uglier route, not recommended.** The press first asks "does a package called `com.netflix.ninja` have a launch screen?". There is no signature check in the code I read. So an app that *is called* `com.netflix.ninja` would be launched by the press. That means installing a second APK with someone else's trademarked name. It is her own stick, but it would also break the day the real app is installed. I would not do it. If she wants a Netflix-button route, the cleaner option is to leave it alone.

**Taking over the store address** (`amzns://apps/android...`) with our own filter would also catch every other store link, and the system would show a chooser (an ordinary app's filter priority does not outrank a system app's: **likely**, standard Android, not tested). Not worth it.

**Summary: no path for keys 293, 295, 299. A plausible path for 294 (Prime), by intent, until tested.**

---

## 3. The Apps button and the two shortcut buttons

### Which button is "Apps"?

**Unknown.** On this layout nothing is labelled Apps. In the code, the "Apps" job (open the store's apps page, `amzn://apps/android?a_lib`, which `resolve-activity` tonight sends to `com.amazon.venezia/.deeplink.UriMatchActivity`, verified) is only reached for some remote SKUs, and Laurie's SKU looks like 0 (section 2). The "Recents" job (`com.amazon.tv.action.NAVIGATE_TO_RECENTS`, goes to `com.amazon.tv.launcher/.deeplink.activity.RecentDeepLinkActivityDI`, verified) needs key 307, which this layout does not map. So the key behind "the Apps button" cannot be named from the stick alone. One press in the session below names it.

### Keys 188 and 189 and `CUSTOM_BUTTON_EVENT`

What happens (verified in code): short press sends the broadcast `com.amazon.keypolicymanager.CUSTOM_BUTTON_EVENT` with extras `buttonCode`, `remotePid`, `isLongPress`. A press held for 3 seconds sends a second broadcast with `isLongPress` true. The broadcast is sent **with a permission**, so only apps holding it receive it.

**Can an ordinary app receive it? No.** The permission `com.amazon.keypolicymanager.permission.RECEIVE_CUSTOM_BUTTON_EVENT` is **`signature|privileged`** (verified tonight with `pm list permissions -f`). tv.graphene is neither. Android lets an app register a receiver for any action, but the system skips receivers that do not hold the sender's permission, so it would register without error and hear nothing (**likely**, standard Android). `query-receivers` tonight finds **no receiver at all** declared in any manifest for that action (verified), so the real listener must register while running, inside `com.amazon.tv.devicecontrol`.

The same pattern holds for the other button broadcasts. All checked tonight, all unreachable for us: `RECEIVE_CUSTOM_KEY_ACTION` (back long press), `RECEIVE_HOME_LONGPRESSED_ACTION`, `RECEIVE_KEY_PRESS`, `GET_KEYEVENTS` (all `signature|amazon`), `amazon.intent.permission.HOME_PRESSED` (`signature|privileged`).

### Can `tv.graphene` appear in the stock chooser?

**Unknown, likely no.** The chooser is `com.amazon.tv.devicecontrolsettings` (`CustomizableButtonActivity`, verified present). The code that builds the list lives in a native library inside `com.amazon.tv.devicecontrol`, and from its strings it reads the list of apps from `content://com.amazon.venezia.AppsLibraryContentProvider/apps` (020). That provider is BozosCorp's store library, and the shell is refused (020, a permission the shell lacks). tv.graphene has no store installer (`pm list packages -i` shows `installer=null`, verified tonight), so it is **likely** not in the store's library. That matches Laurie's report that the chooser shows no sideloaded apps. I cannot read the rows, so this stays a likely, not a fact. There is also no stored setting for the mapping that I can write (020 section 2).

---

## 4. Volume, mute, power: infrared, CEC, or keys to the stick?

What tonight shows (all **verified** unless marked):

- **The keys do reach the stick.** The layout maps volume up, down, mute and power, and the key policy has code for each (section 1). So the stick hears them. What the stick *does* with them is the question.
- **The stick's own volume is a soft number.** `dumpsys audio`: music volume has an `hdmi` device level (index 5 of 15 for music) and `mFixedVolumeDevices` lists HDMI (0x400). A fixed-volume output does not change the picture or sound level on the telly by itself.
- **CEC volume forwarding is on, system audio is off.** `dumpsys hdmi_control`: `mHdmiControlEnabled: true`, `mHdmiCecVolumeControlEnabled true`, `mSystemAudioActivated: false`. The stick is a CEC playback device at address 8, shown as "Laurie's Fire TV".
- **Device Control volume is off.** `dc_volume_control_enabled=0` in `secure`. That is BozosCorp's name for "the remote controls the TV's volume itself". The stick has the Device Control feature (`amazon.software.device_control` true) but **no** infrared emitter of its own (`android.hardware.consumerir` false, verified).
- **The CEC message history (248 messages, most recent about 22:17 to 22:52) contains no "User Control Pressed" message.** That is the CEC message a volume or power key would use. Seen instead: Active Source, Menu Status, Text View On (the stick waking the telly), Give and Report Power Status, and two Standby messages **from** the telly (22:46). So **in this window, neither volume nor power went over CEC.**

**What that adds up to:**

- **Volume and mute, likely:** the remote sends the key to the stick (the stick draws its own volume bar and does nothing to the telly), and the remote's **own infrared** (if it has an emitter, the Pro does) sends volume to the telly directly. I cannot see infrared from the stick, so this is **likely**, not verified. The stick eats the volume keys either way (section 1).
- **Power, likely:** the remote sends power by infrared to the telly, and the stick eats the power key while its screen is on (the "DC is enabled" branch). While asleep the key passes through and is used to wake. **Likely.**
- **The telly's brand and model: the stick does not know it.** `dumpsys display` shows a built-in screen with `deviceProductInfo null` (no screen name or brand is passed on). The stick's own CEC name is "Laurie's Fire TV". The telly answered a CEC vendor-id query with the number **0x080046**. The 30 Nov note read this as Panasonic. I believe the public list of CEC vendor numbers gives that number to Sony, but I could not look it up from here: **low confidence either way**. The key policy also contains a Panasonic-named broadcast (`com.panasonic.dtv.action.SCREEN_POWER_ON`), which proves nothing about this telly. No brand or model field appears in `settings` (searched the `global`, `secure`, `system` keys for brand, model, tv, equipment, ir). The `dcs_remote_address` key holds the remote's address (a device identifier, not printed here).

**What to try to settle it:** run `timeout 8 getevent -l` from the Mac while Laurie presses volume up and power once (section 5, test 1). If `KEY_VOLUMEUP` appears, the key reaches the stick. Whether the telly also moved by infrared is then something she sees on the screen.

---

## 5. The three most promising things to try next

Each test below needs Laurie's yes, because it presses keys or installs. Ranked by how much it unlocks per minute spent.

### 1. The press session: which button is which key (no change to anything)

**Why first:** every other plan above assumes a button-to-key mapping we have only read from code. This costs nothing and decides tests 2 and 3.

**Laurie allows:** "press each button once, on the stick's home screen, slowly (two seconds between)." Prime, the other three branded buttons, the Apps button if she has one, the two shortcut buttons, Settings, the TV button, channel up and down, Menu, rewind, fast forward, volume up, mute.

**One line for the Mac** (starts before the presses, ends in 60 seconds, read-only):

```
timeout 60 adb -s 192.168.0.182:5555 shell getevent -l /dev/input/event5
```

**Then, right after:**

```
adb -s 192.168.0.182:5555 shell "logcat -d -v time | grep -E 'Starting app key service|Could not find|Custom button|Launching|key hash set'"
```

**A pass looks like:** `getevent` prints a `KEY_...` line (or its scan number) per button, so we know which physical button is which scan code. The log prints `Starting app key service, received action down for keycode 294 ... version property` for the branded buttons, which names the Android key number, and `Could not find PrimeVideos activity` for the Prime press. The `version property` number settles the SKU (0 means 295 and 299 are dead buttons).

**Undo:** nothing to undo. `getevent` stops when the timer ends. Do not leave it streaming longer than 10 seconds in normal use (this one is 60 because it must cover all the presses; a stuck shell can be ended with Ctrl-C).

### 2. A Prime button route into gra-phene (a few lines of manifest)

**Why:** the one branded-button path found. If it works, one hardware button opens gra-phene directly, no root.

**What changes:** one `activity-alias` in `AndroidManifest.xml` that points to `MainActivity` with the intent filter action `com.amazon.firebat.action.YAC_LAUNCH` and category `android.intent.category.DEFAULT`. About 150 bytes.

**Laurie allows:** build and install this test build (an install switches the Home helper off, per spec 003, so the two switch-on lines must follow), then one press of the Prime button.

**Before pressing, check (read-only):**

```
adb -s 192.168.0.182:5555 shell "cmd package query-activities --brief -a com.amazon.firebat.action.YAC_LAUNCH; pm list packages -d com.amazon.firebat"
```

Pass: the first command lists **tv.graphene only** (no firebat), the second still shows `com.amazon.firebat` (disabled).

**A pass looks like:** after the press, gra-phene comes to the front (after the loading screen flashes). Log: `adb shell "logcat -d | grep -E 'Starting app key service|Launching Prime'"` shows key 294 and no `Could not find PrimeVideos activity`.

**Fails if:** a chooser appears (firebat was re-enabled), or nothing happens (the key is not 294, or something earlier ate it).

**Undo:** reinstall the build without the alias. Quicker, without a rebuild: `adb -s 192.168.0.182:5555 shell pm disable tv.graphene/tv.graphene.PrimeKey` (alias name to be chosen).

### 3. Log every key `HomeService` is offered (one line of code)

**Why:** it turns "likely" into "known" for Home, Menu, play/pause, rewind, fast forward and channel keys, the ones an ordinary app could use as extra shortcuts in the launcher. It also answers the old open question: does the Home key arrive at all?

**What changes:** in `HomeService.onKeyEvent`, one line before the Home test: `android.util.Log.w("graphene", "key " + k.getKeyCode() + " " + k.getAction());`. It still returns `false`. (Remove the line afterwards; it logs every press.)

**Laurie allows:** build and install, switch the helper on again (spec 003), then press: Menu, play/pause, rewind, fast forward, channel up, channel down, Home (on the stock home, after waiting 30 seconds), D-pad centre, Back.

**One line for the Mac:**

```
adb -s 192.168.0.182:5555 shell "logcat -d -v time | grep 'graphene: key'"
```

**A pass looks like:** one line per press with the key numbers 82, 85, 89, 90, 166, 167, 3, 23, 4. A key that is missing is eaten by the key policy. Home appearing means the key route works; Home missing means only the window-event route works.

**Undo:** reinstall the build without the line.

---

## 6. What a designer can take from this

- **Free for the launcher (keys an app in front gets):** D-pad, centre, Back, Menu, play/pause, rewind, fast forward, probably channel up and down. These are the buttons gra-phene can give meaning to.
- **Home:** we cannot stop the stock home opening, only bring ourselves back (works today, about 270 ms).
- **Never available:** power, mic, volume, mute, Settings, the shortcut buttons, three of the four branded buttons, the TV button.
- **One door left ajar:** the Prime button (test 2), only for as long as `com.amazon.firebat` stays switched off.

---

## 7. Where tonight disagrees with, or sharpens, the earlier notes

1. **"Keys 744 to 747" are scan codes, not Android key numbers.** The key policy sees 293, 294, 295, 299 (likely). The earlier notes use 744 to 747 as if they were Android keys. They are the kernel numbers in the layout file. The fix does not change the conclusion, but anything that listens for "key 744" would hear nothing.
2. **"Netflix, Prime, Disney+, Music" is the wrong list for this remote.** Those names belong to other remote models. For Laurie's remote (version 58, SKU property empty) the code only does something for the first two; the other two do nothing but flash the loading screen. (Likely, by reading; test 1 settles it.)
3. **The branded-button wall is not total.** The 30 Nov note says "no path". The keys really are eaten before any app, so that part stands. But what the Prime press starts is an open action name that nothing answers tonight. That is a narrow door the earlier notes did not look at. (Not yet tried.)
4. **The old note says the accessibility service "doesn't receive keys" (2 Dec).** Tonight the service holds the key-filter capability (`capabilities=8`, verified) and `InputFilterEnabled: true`. The 2 Dec doubt was about a different, older helper app. Whether Home arrives is still not seen.
5. **Volume, mute and power are eaten by the key policy (verified in code).** 020 listed only the branded and shortcut buttons as eaten. Volume and power are also consumed on this stick, which matters if gra-phene ever wants to draw its own volume bar.
6. **020 says the shell cannot list the store library.** Still true; I did not retry.
7. **The CEC vendor of the telly:** the 30 Nov note says Panasonic. Tonight's log shows the vendor number 0x080046 and I cannot confirm the brand from the stick. Treat "Panasonic" as unverified.
8. **A new side fact:** a "startConnectivityController" warning appears about once a minute in the log (key policy code). It is not a key press. Unknown cause. Not investigated.

---

## 8. Commands used tonight (all read-only, all against `192.168.0.182:5555`)

`getevent -pl`; `ls /system/usr/keylayout/`; `cat /system/usr/keylayout/Vendor_0171_Product_0425.kl`; `dumpsys input`; `dumpsys accessibility`; `dumpsys media_session`; `dumpsys hdmi_control`; `dumpsys audio`; `dumpsys display`; `dumpsys package <pkg>` for firebat and devicecontrol; `pm list packages` (with `-u`, `-d`, `-i`); `pm list permissions -f`; `dumpsys package permissions`; `cmd package resolve-activity --brief` and `query-activities --brief` and `query-receivers --brief`; `cmd package has-feature`; `settings list` and `get`; `getprop`; `logcat -d`.

Not run: any key injection, `am`, `monkey`, `pm enable/disable/grant`, `settings put`, `setprop`, install, reboot.
