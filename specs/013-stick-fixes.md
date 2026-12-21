# 013 — stick fixes A, C, D

*13 Dec 2026. Written by a code instance from spec 012 §3. Branch `alive`. Nothing here has been*
*installed on the stick. The virtual telly test is on `emulator-5584`. Read-only ADB only on the stick.*
*Confidence is marked. "Verified" = I saw it with a read-only command; "guess" = I did not.*

---

## Summary

- **A — Settings tile.** Fixed in code and tested on the telly. The broken "Settings" tile is removed;
  "The stick" (already there) is the one working settings route. **Needs your yes to go on the stick.**
- **C — app switcher.** It is the *hold-OK* shortcut. Five-line how-to is in §C below.
- **D — no new banners.** Found a verified cause candidate and separated it from the guesses. §D.

---

## A. The Settings tile went back to Home — FIXED (telly), awaiting your yes for the stick

### What is wrong, verified on the stick (read-only)

The tile fired the standard "open settings" intent, `android.settings.SETTINGS`. On this stick that
intent has **two** handlers, and Android picks the higher-priority one:

```
android.settings.SETTINGS ->
  com.amazon.tv.launcher/.ui.SettingsActivity        priority=100   <-- wins
  com.amazon.tv.settings.v2/.compliance.CTSDummy...  priority=0
```

So the tile opened an activity **inside the stock-home package** (`com.amazon.tv.launcher`). That
package is the one we must never touch (law 1), it is the one DNS blocking leaves on the "Home is
Currently Unavailable" error page, and it is the one `HomeService` watches: any `HomeActivity`
window it sees while gra-phene is not in front gets bounced straight back to gra-phene. So the tile
could never land — it went back to our home. Two independent reasons, either one is enough.

The **real** Settings app is a different package, `com.amazon.tv.settings.v2`, and it works. But it
has **no single "all settings" home** outside the launcher — its sections are separate screens:

```
android.settings.DEVICE_INFO_SETTINGS -> com.amazon.tv.settings.v2/.tv.device.DeviceActivity   (isDefault=true)
android.settings.WIFI_SETTINGS        -> com.amazon.tv.settings.v2/.tv.network.NetworkActivity
android.settings.DISPLAY_SETTINGS     -> com.amazon.tv.settings.v2/.tv.display_sounds.DisplayAndSoundsActivity
```

The tile **already in the launcher that works** is "The stick" — it uses `DEVICE_INFO_SETTINGS`, so it
opens `settings.v2` directly, skipping the launcher. (This was added 12 Dec for exactly this reason;
the comment in `Apps.java` said so.) So we already had a working settings door — the "Settings" tile
next to it was a dead one.

### The fix (smallest honest change)

Removed the broken "Settings" tile from `Apps.TILES` (and its `MARK` entry). "The stick" stays as the
one settings door. `app/src/tv/graphene/Apps.java`, ~line 48. No other code changed; the `SETTINGS`
constant and its branch in `GridView` stay because `DEVICE` shares that branch.

- Built: `app/build.sh` → **29,124 bytes** (was 29,136; −12). Budget 42 KB. apksigner verified.
- Telly test `tools/telly_test.sh` on `emulator-5584`: **10 passed, 0 failed**, 0 drawings at rest,
  no crash.

### Your call (design)

I did **not** rename anything. Two choices, yours:
1. **Keep as built** — one grown-up settings tile, labelled "The stick", lands on My-Fire-TV (device,
   storage, developer, about). Recommended: smallest, honest, already working.
2. **Relabel "The stick" to "Settings"** if that word reads better to you. One string change; I can do
   it if you say. (It would still land on the same screen — that is the only working door.)

Note: neither can reach the *full* settings menu (network, display, etc. as one list), because that
list lives only in the broken launcher. The individual screens are reachable; if you ever want, say,
a Wi-Fi tile, that is a one-line `WIFI_SETTINGS` tile and it would work.

### Exact commands to put it on the stick (only after your yes)

Nothing below has been run. gra-phene is **our** app (not a system package), so this is allowed under
law 1 once you say yes.

```bash
# from 001-GrapheneCouch/
adb -s 192.168.0.182:5555 install -r app/build/gra-phene.apk
```

That replaces gra-phene with the new build. It does not touch any other app. To go back:

```bash
# the previous build is whatever is tagged on-stick; or rebuild from the alive branch and reinstall
git -C . stash          # drops the Apps.java change, if you want the old tile back first
./app/build.sh && adb -s 192.168.0.182:5555 install -r app/build/gra-phene.apk
```

---

## C. The app switcher — how to try it

It is the **"carry on"** feature (spec 017): hold the OK button on a person to jump straight back into
the last app they used. Here is the five-line note for you:

> **Trying the app switcher**
> 1. On the "who's on the couch" screen, move to a person (don't press yet).
> 2. Under their name, a faint line reads e.g. `Hold OK: NTS · 2 h ago` — that is their last app.
> 3. **Hold** OK (about half a second): that app opens straight away, no shelf.
> 4. A quick **tap** of OK still just opens their shelf as before — hold is the shortcut, tap is normal.
> 5. If the line is missing (they've opened nothing yet) the hold does a little "no" wobble.

What it is, honestly: gra-phene only remembers what **it** launched (one small saved file, survives a
restart), so the line says "opened", never "running" — it cannot know what is truly alive without a
permission we chose not to take. From inside the carried-on app, Home brings you back to that person's
shelf. Not yet tried on the stick; measured working on the telly 12 Dec.

---

## D. Why the stock home showed no new banner — verified vs guess

The question: NTS and Bandcamp were rebuilt and re-signed with new banner artwork on 13 Dec, but the
stock home ("bezoshome") drew no new picture.

### Verified (read-only commands, 13 Dec)

- **The rebuilt APKs really do carry a banner.** `aapt dump badging`:
  - NTS rebuild: `application: ... banner='res/drawable-xhdpi/banner.png'`
  - Bandcamp rebuild: `application: ... banner='res/drawable-xhdpi/atv_banner.png'`
  - So "the rebuild broke the picture" is **not** the cause. (Confirms spec 012.)
- **The version number did not change.** Original vs rebuild, `aapt dump badging`:
  - NTS: `versionCode='3'` → `versionCode='3'` (same)
  - Bandcamp: `versionCode='220489'` → `versionCode='220489'` (same)
- **The banner sits on `<application>`, not on the launcher activity.** In both APKs the
  leanback-launchable-activity line shows `banner=''`. So the home has to fall back to the
  application-level banner; the activity itself declares none.
- **Bandcamp's original had no TV banner at all** (`application:` line has only `icon=`, no `banner=`);
  the rebuild *added* one. NTS's original had `banner='res/7y.xml'`; the rebuild has a `.png`.
- **The stock home's own artwork cache is not readable by us.** `/data/data/com.amazon.tv.launcher/`
  and its external dir are `Permission denied` to the ADB shell user, so I could not inspect or prove
  the cache contents read-only. The appstore package that feeds home artwork is `com.amazon.venezia`.

### Guess (plausible, NOT verified on this stick)

Ranked by how likely I think they are:

1. **Same `versionCode` → the home keeps its cached tile.** Fire OS's home/PackageManager caches a
   package's icon/banner and, on a reinstall with an unchanged version, has no reason to re-read the
   APK's artwork. This is standard Fire OS behaviour and fits the facts exactly (both apps unchanged
   version). **Most likely.** To test without guessing: bump `versionCode` in the rebuild and
   reinstall; if the banner then appears, this was it. (Needs your yes — it installs.)
2. **The home draws sideloaded apps from the appstore catalog (venezia), not the APK banner**, so a
   new in-APK banner is never looked at for these packages. Would also explain it; harder to prove
   read-only.
3. **The home wants the banner on the launchable activity, not on `<application>`**, and ignores the
   application-level one. The empty activity `banner=''` is consistent with this, but I cannot confirm
   the home's preference read-only.

### What I did not do

I did not reinstall, bump a version, clear any cache, or open any screen on the stick. All of the
above is read-only.

### Recommendation

Before any more banner work (spec 012 §2.10 wants our apps to look nice on the bezoshome), settle
guess 1 cheaply: rebuild **one** app with `versionCode` bumped by 1, reinstall, look. If the picture
changes, we know the cache was the wall and the fix is "always bump the version". If it does not, the
home is using venezia/catalog artwork and in-APK banners will never show — a different plan.

### UPDATE after attempting the test (13 Dec, ~13:00) — the plan has to change

I set out to run the versionCode test and checked the installed signing certs first. Two things:

- **Both NTS and Bandcamp on the stick right now are the ORIGINAL vendor builds, not the graphene
  re-signed ones.** Verified with `apksigner verify --print-certs` on the pulled `base.apk`:
  - NTS signer: `CN=Android Debug, O=Android` — SHA-256 `1204f80f…242a` (the app author's debug key)
  - Bandcamp signer: `CN=Android Release, O=Bandcamp Inc` — SHA-256 `bfb897aa…71e7`
  - graphene key, for contrast: SHA-256 `995bfd64…688f`
  - **So spec 012's table line "Bandcamp still the re-signed build" is out of date.** The graphene
    banner builds are not installed at all; both apps were put back to originals.
- **There is therefore no clean `install -r` test.** `install -r` needs a matching signing cert. The
  graphene build's cert matches neither installed app, so the only way to put a banner build on is
  **uninstall first**, which loses that app's login. Not the cheap, no-loss test I told you it was —
  that was my error, same shape as spec 012 §6. I did not uninstall anything.
- **The versionCode theory is now weaker, not stronger.** Spec 011's own install commands did a full
  `uninstall` + `install` (a fresh install) of the banner build and the banner still did not show. A
  fresh install normally re-reads artwork, so a stale per-version cache is probably **not** the wall.

**Better-supported suspects now:**
1. Fire TV reads the app-row banner from the **leanback launcher activity**, and in both rebuilds that
   activity has `banner=''` — the banner is only on `<application>`. (Verified by `aapt`.) If the home
   ignores the application-level banner, no banner would ever show however we install.
2. The home draws sideloaded-app artwork from the **venezia/appstore catalog**, not the APK at all.

**The right next test is not a versionCode bump.** It is: rebuild ONE app with the banner declared on
its `LEANBACK_LAUNCHER` activity (not just `<application>`), then uninstall + install and look. That
still costs one login and needs your yes. Cheapest app to spend is whichever login you care about
least. Proposed, NOT run:

```bash
# after rebuilding NTS with android:banner on its leanback launcher activity, signed graphene:
adb -s 192.168.0.182:5555 uninstall nl.sanderjanssen.ntstv      # loses NTS login
adb -s 192.168.0.182:5555 install <path-to-new-nts>.apk
# undo: adb ... install -r apk-shelf/nl.sanderjanssen.ntstv.apk   # back to the original
```

### RESULT of the activity-banner test (13 Dec, ~13:03)

Laurie confirmed NTS login is nothing to lose (only Stremio and Moonlight hold real logins), so I ran it.

- Built NTS from the graphene banner build with `android:banner="@drawable/banner"` added to the
  **leanback launcher activity** (`MainActivity`), not just `<application>`. Verified by `aapt`:
  `leanback-launchable-activity ... banner='res/drawable-xhdpi/banner.png'` (was `banner=''`).
- Signed graphene (`995bfd64…`), zipaligned. Uninstalled the original NTS, installed fresh
  (firstInstallTime 13:02:57). Clean install, so no stale state carried over.
- **VERDICT: the activity-banner change did NOT work. In-APK banners are a dead end on this stick.**
  Laurie authorised stick screenshots, so I captured it myself (`adb shell screencap`, read-only;
  no keys pressed — the stock home was already foreground). Shots:
  `scratchpad/shots/01_now.png` and `02…` (zoom). What the stock home drew in its app row:
  - The NTS tile is the **plain square NTS logo**, not `banner.png` (which is verified to be the
    orange-waves "NTS LIVE RADIO" art — `scratchpad/nts-banner-test/dec/res/drawable-xhdpi/banner.png`).
  - Every other sideloaded app is a **grey blank placeholder**.
  - The page is "Home is Currently Unavailable" (DNS-blocked, kept on purpose per amendment 40).
  - Read: the Fire TV home fetches its app-row artwork from the **BozosCorp catalog over the network**
    (venezia), which is DNS-blocked → grey placeholders; for NTS it shows a cached/launcher-generated
    square logo and **ignores the APK's `android:banner` and `android:icon` entirely**. So no amount of
    re-signing, version-bumping or moving the banner attribute will make our art show while the home
    is on the error page. Guess 2 from §D is the answer; guesses 1 and 3 are not the wall.
- **Consequence for spec 012 §2.10 ("nice pictures on the bezoshome"):** not reachable through the
  APK while DNS blocking is on. Options are (a) accept the stock home can't show our art and lean on
  gra-phene's own tiles instead, or (b) a different mechanism entirely. Not an in-APK fix. Design call.
- Undo to the original NTS (if wanted): needs its own uninstall first (keys differ), then
  `adb -s 192.168.0.182:5555 install apk-shelf/nl.sanderjanssen.ntstv.apk` — say the word.
- Build kept at: `/private/tmp/claude-501/s/534096333441/scratchpad/nts-banner-test/nts-aligned.apk`
  (scratchpad — not durable; re-buildable from the steps above).

---

## E. Office Space / the video player — cause found (read-only)

Asked for 13 Dec. Spec 012 §3E and amendment 40 guessed `com.amazon.cloud9` was the video player.
**That guess is wrong, verified read-only:**

- `com.amazon.cloud9` is the **Silk web browser** (`PARENT_MONITORING`, version 156.x) — not video.
- The real Fire TV video app is **`com.amazon.firebat`**, and it is **disabled** (`enabled=3`).
  Verified it is the video player: `versionName=PVFTV-325.0023-L` (PVFTV = Prime Video Fire TV) and it
  owns the deeplinks `app.primevideo.com`, `watch.amazon.com/.co.uk/.co.de/.co.jp`, scheme `amzn:`,
  path `/detail`. So a film like Office Space, launched from a BozosCorp video deeplink, has nobody to
  open it while firebat is off.

**Tension to decide (yours):** turning firebat back on is how Office Space plays, but firebat is a
heavy BozosCorp video+telemetry app — the opposite of "total lockdown". You can't have both for that
one film. If you want it: the enable is reversible.

```bash
# re-enable Prime Video (reversible). Needs your yes — it talks to BozosCorp.
adb -s 192.168.0.182:5555 shell pm enable com.amazon.firebat
# undo: adb -s 192.168.0.182:5555 shell pm disable-user --user 0 com.amazon.firebat
```

Not run. Note: even enabled, firebat may need its own sign-in / the DNS denylist may block playback —
untested.

## The Shard fleet — blocked (cannot run it from here)

Asked to "wake the shard fleet / use the ollama sponge fleet". Status, verified:

- `192.168.0.86` answers ping (the Shard is powered and on the network). `192.168.0.85` does not.
- **SSH authentication fails:** `ssh shard` offers key `~/.ssh/firestick_shard` (ED25519) and the
  Shard returns `Permission denied (publickey,password,keyboard-interactive)`. The key is not
  authorised on the box. I cannot log in, so I cannot run `fleet_run.py` or reach ollama.
- This is an access wall only Laurie can clear: add that public key to the Shard's `authorized_keys`,
  or (per amendment 42, autologin is boot-only) power-cycle it at the button so its session comes up.
  Until then the fleet is unreachable; I did not pretend to run it.

## Commands that still need your yes (all in one place)

1. ~~Put the Settings fix on the stick~~ — **DONE** (installed 12:57, your yes).
2. ~~The banner test~~ — **DONE** (NTS activity-banner build installed 13:02; verdict negative, §D).
3. Office Space: `adb -s 192.168.0.182:5555 shell pm enable com.amazon.firebat` (re-enables Prime
   Video; conflicts with "total lockdown"; reversible). — awaiting your call (§E).
4. "Total bezos lockdown" = run `001-GrapheneCouch/stick/hardcore_debloat.sh` with `APPLY=1`
   (amendment 34: written, NOT run, writes its own undo, needs your explicit yes). I have not run it.
5. Put NTS back to the original (optional; the banner build gave nothing): needs an uninstall first.

Unblockers only you can do: authorise my SSH key on the Shard (or boot it) for the fleet.
