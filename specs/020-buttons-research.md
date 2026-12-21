# 020: Remote buttons, research (13 Dec 2026)

*Read-only research. Nothing on the stick was changed. Nothing in `app/` was edited. No key was pressed and no screen was opened.*

How to read the tags: **verified** means I saw it on the stick or in the code. **likely** means the evidence points that way but I did not see it happen. **unknown** means I could not find out.

The stick had restarted at 16:57 on 13 Dec, so its logs and its "what was on screen" history only start then. Laurie's earlier button presses today are not in them.

Files I pulled to the Mac (all under `/private/tmp/claude-501/s/069108886904/scratchpad/buttons/`): SmartTube's APK and a decompile of it (`smarttube/`), the BozosCorp device-control settings app (`dcs/`), the device-control service app (`dc/`), `libinput.so` (`li32.so`).

---

## 1. SmartTube ignores Play from the launcher

### What I verified

1. **SmartTube does publish a media session, and it is a good one.** On the stick, while SmartTube was playing in front, `dumpsys media_session` showed it: `active=true`, `flags=3` (handles media buttons and transport controls), `state=3` (playing), and an actions number that includes Play, Pause and Play/Pause. It was the "media button session". So the flags are not the problem.
2. **The session lives inside SmartTube's player screen, not in a service.** In SmartTube's code (`PlaybackFragment.java`), the session is built in `createMediaSession()` and thrown away in `destroyPlayerObjects()`: `setActive(false)` then `release()`.
3. **Leaving the screen throws it away, with SmartTube's default setting.** `onStop()` calls `maybeReleasePlayer()`. That releases the player and the session, unless the player is "blocked" (kept alive) by a background-playback setting. In `PlaybackActivity.java` the kept-alive path is only taken when the background mode is not 0. Mode 0 is the default ("off", `BACKGROUND_MODE_DEFAULT`).
4. **There is no second way in.** SmartTube's manifest has no `MEDIA_BUTTON` receiver. I checked the receiver and the two services it declares. None of them listens for media buttons. So once the session is gone, Android has nothing to send Play to.
5. **gra-phene's side is fine.** `Music.find()` only picks a session that exists. With SmartTube's session gone, there is nothing to hand to `setMediaController`. NTS keeps its session while in the background (BozosCorp's audio list showed it earlier today at 16:57), so it works.
6. SmartTube has a setting for exactly this. In its code the choices are: Off, Picture-in-picture (pressing Home / Home+Back / Back), Audio only (pressing Home / Home+Back / Back), and Play behind. The English heading in the app is "Background playback (activation)".

### What I did not see (likely, not verified)

I could not watch the "left SmartTube, now paused" state. SmartTube was playing in front when I looked, and I must not press keys. So "the session is gone after leaving" is **likely** (from the code), not seen on the stick. Laurie's report (it pauses when she leaves) matches the code.

### Can gra-phene fix it?

No. If SmartTube is on "Off", the session no longer exists, so no change in gra-phene can send it Play. It is SmartTube's design. gra-phene cannot change SmartTube's setting.

If SmartTube is set to an **Audio only** option, the player is kept alive (`blockEngine(true)` in the code), so the session stays and the existing `setMediaController` route should work exactly as it does for NTS. That is **likely**, not tested.

### Recommendation

- Laurie, on the sofa: in SmartTube, open the Player settings, find "Background playback (activation)", and pick one of the **Audio only** choices. Pick the one whose key you do not use in normal viewing. Try "Audio only (pressing Home)" first, because Home is the key she uses to leave.
- Then: play something, press Home to come back to gra-phene, press Play/Pause. If the shelf line says `YT-updater: ... playing` and Play/Pause pauses it, it is solved.
- Do not change gra-phene code for this.
- One caution: with Audio only, SmartTube plays the sound only (no picture) in the background. That is the point, but she should know.

### What is still unknown

- Which choice SmartTube is on now (its settings file is private; the shell cannot read it).
- Whether SmartTube's Audio only mode still lets Home press reach gra-phene cleanly (the "Home" shortcut is SmartTube's own handling of Home).
- Whether the session survives the stick's memory clean-up when SmartTube has been in the background for a long time.

---

## 2. Shortcut button 1

### What I verified

1. **Which key.** The remote is `Vendor_0171_Product_0425`. Its layout file has `key 638 BUTTON_1 #CUSTOMIZABLE BUTTON 1` and `key 639 BUTTON_2`. In the BozosCorp key policy code, button 1 is Android key 188 and button 2 is 189 (`CustomAppLauncher.java`).
2. **What happens on a press.** The system does not start an app itself. It sends a broadcast, `com.amazon.keypolicymanager.CUSTOM_BUTTON_EVENT`, with the extras `remotePid`, `buttonCode` and `isLongPress` (a long press is a separate broadcast after a timer). To receive it you need `com.amazon.keypolicymanager.permission.RECEIVE_CUSTOM_BUTTON_EVENT`. I checked on the stick: that permission is `signature|privileged`. gra-phene cannot receive it. The key is eaten before any app sees it.
3. **Who owns the mapping.** The package `com.amazon.tv.devicecontrol` holds a native (Rust) service. Its library is `libcom_amazon_tv_devicecontrol.so`. Strings inside it name the pieces: `amzn-customizable-shortcut-native-library`, `set_customizable_shortcut`, `Handling customizable button press: button_type=`, `[Migration] Migrated shortcut for button '`, `App not found for package '`. The settings app `com.amazon.tv.devicecontrolsettings` is only the screen (`CustomizableButtonActivity`); it asks the native service through a private binder (`getPrivilegedService("com.amazon.tv.devicecontrol")`).
4. **Where it is stored.** Not in a `settings` key. I listed `global`, `secure` and `system`; there is nothing about buttons or shortcuts. Not in a file I can read: `/data/user/0/com.amazon.tv.devicecontrol` says "Permission denied" to the shell. The native code also mentions syncing "DCOS" (a BozosCorp cloud store: "DCOS input_shortcuts after sync"), so the mapping may be kept in the cloud as well. The stored value's shape is therefore **unknown**. The chooser's data type is `ShortcutOption` with fields `id`, `type`, `category`, `operation`. For an app, `id` is the app's display name (for example "Disney+"). That is the shape of what the screen shows, not necessarily what is stored.
5. **What decides which apps are offered.** The native code reads the list of apps from `content://com.amazon.venezia.AppsLibraryContentProvider/apps` (that string is in the library; the error text says "Failed to get installed apps"). That is the BozosCorp app store's own library. I tried to read it from the shell and it was refused: it needs `com.amazon.mas.client.CONTENT_PROVIDER_READ_com.amazon.venezia`, which the shell does not have. So I could not see the rows. It is **likely** (medium) that apps that did not come through the store, like `tv.graphene` and Stremio, are not in that list. That fits "the chooser lists no apps under your apps".
6. **No shell command can set it.** The chooser activity can be started by an intent (action `com.amazon.tv.devicecontrol.onboarding.CUSTOMIZABLE_BUTTON`, extras `buttonKeycode=KEYCODE_BUTTON_1`, `remotePid=0x0425`). That only opens the same screen Laurie already used. The broadcast receiver `CustomizableButtonBroadcastReceiver` (actions `..._SHORTCUT_ASSIGNED` and `..._TOGGLED`) only draws a notification; I read its code and it does not store anything. So there is **no** read-only or shell-level way to write this mapping.

### Can the mapping point at `tv.graphene`?

Not with a reversible shell command. I found none. I am not giving a command, because inventing one would be a guess. The two honest routes:

- The on-screen chooser, which does not list gra-phene (likely, see point 5).
- Nothing else without root, which the law forbids.

### Recommendation

- Stop here for button 1. Do not spend more time on pointing it at gra-phene.
- Practical fix for the stale Steam Link mapping: ask Laurie to open the chooser on the sofa (Settings, Controllers and Bluetooth Devices, Amazon Fire TV Remotes, customise button) and see whether it offers an "unassign" or "remove" row. That is **unverified**: I did not open it. If the code instance wants to open it from the Mac (`am start` of the activity above), that needs Laurie's yes first.
- The fallback is to leave button 1 as it is. A press on a mapping to an uninstalled app most likely does nothing visible (the native code has an "App not found" path), but I did not see that happen.

### What is still unknown

- The format and place of the stored mapping.
- Whether button 1 can be left empty.
- What the button does today (opens nothing, shows an error, or opens the store).
- Whether the chooser's list includes sideloaded apps on some other condition (for example, apps that declare a certain category). I could not read the list, so I cannot say what the filter is.

---

## 3. The TV (live guide) button

### What I verified

1. **The key.** In the remote's layout file: `key 362 LIVE_TV`. On the stick's `libinput.so` I read the label table: `LIVE_TV` is **Android key 300**. (For comparison the same table gives `GUIDE` 172, `TV` 170, `CHANNEL_UP` 166.) The BozosCorp profile code treats keys 172 and 300 together as "the channel guide button" (`AmazonProfileService`: `else if (i == 172 || i == 300) { mShouldStartChannelGuide = true; ...`). So this is the right key, and the system names it the channel guide.
2. **The system takes it first.** A generic key map handles key 300: `GenericKeyShortPressEvent` builds an intent (action `VIEW`, an optional data address, an optional component) and starts it as a service or activity. The map is read from a file called `generickeyconfig.json`. I searched `framework-res.apk`, `fosframework.jar` and `fosservices.jar` and could not find that file, so **I cannot say which intent it starts**. Because of that, the key never reaches an app, and `HomeService` cannot see it as a key.
3. **There is a live-TV app on the stick.** `com.amazon.tv.livetv` is installed. It answers the address scheme `livetv:` through `LoadingActivity` and `TuneServiceWrapperActivity`. The key code has a `livetv://showLiveTVButtonContent` intent aimed at its `TuneService`, but that is wired to another button on some stick models (key 295), so it may not be what key 300 uses. **Unknown.**
4. **`HomeService` as it stands.** It is only told about windows from `com.amazon.tv.launcher` and `com.amazon.firehomestarter` (`home_service.xml`, `android:packageNames`), and in code it only acts on a window class containing "HomeActivity". The stock home is `com.amazon.tv.launcher.ui.HomeActivity_vNext` (seen in the stick's `usagestats`).

### What I could not find

The window the TV button opens. The stick's history only goes back to 16:57 and holds no TV press. So I do not know its package or class. Laurie says the page "only lists apps". If that page is a different class inside `com.amazon.tv.launcher`, `HomeService` hears it but ignores it (the class does not contain "HomeActivity"). If it comes from `com.amazon.tv.livetv` or another package, `HomeService` does not hear it at all, because of `packageNames`.

### How to find out (read-only, one press)

Ask Laurie to press the TV button once and stay on that page. Then from the Mac:

```
adb -s 192.168.0.182:5555 shell dumpsys window | grep -E "mCurrentFocus|mFocusedApp"
adb -s 192.168.0.182:5555 shell dumpsys usagestats | grep ACTIVITY_RESUMED | sed 's/instanceId.*//' | tail -5
```

The first line names the window in front (package and class). The second line lists the last screens that came up. I used the second one today to read the boot sequence; it works.

### What would have to change (once the name is known)

I cannot write the exact lines until the package and class are measured. The shape of the change:

1. `app/res/xml/home_service.xml`: add the new package to `android:packageNames`, comma separated, if it is not one of the two already there. Dropping `packageNames` altogether would also work (the service would hear every window change), but then the code has to ignore every other app's windows. Adding the one package is smaller.
2. `HomeService.onAccessibilityEvent`: before the `HomeActivity` test, add a separate branch for the guide window. In words: if the event's class (or package) is the measured one, and `MainActivity.onScreen` is false, and the quiet time is over, then start `MainActivity` and return. Do **not** run it through `consider()`: that counts "presses" toward the three-press escape, and a guide press should not count.
3. Same caution as the settings guard: if the measured class is also used for something Laurie wants (for example, the guide being a screen the stick needs in setup), leave it alone. Only act when the window is clearly the apps list page.

### Recommendation

Measure first (the two commands above, after one TV press). Then make the change in point 1 and 2. Do not guess the class name.

Note on the side: the long press of the same button sends a broadcast (`com.amazon.tv.action.CHANNEL_GUIDE_LONGPRESSED`) that `com.amazon.tv.devicecontrol` receives. `HomeService` cannot receive it. A long press may open something else; it is not tested.

### What is still unknown

- The package and class of the page the TV button opens.
- The content of `generickeyconfig.json`.
- Whether the page is always the same or depends on what the stick thinks is connected (for example a cable box or aerial).

---

## 4. Home from the stock home only makes a tone

### What the code does (verified by reading)

`HomeService` is driven only by `TYPE_WINDOW_STATE_CHANGED` events (`home_service.xml`). It never sees a key press. It decides "that was a Home press" only because a stock-home window came to the front.

Path 1, Home pressed while another app or gra-phene is in front: the system starts the stock home. A window event fires. `consider()` answers it and puts gra-phene back in about 270 ms. This works.

Path 2, Home pressed while the stock home is already in front: **no new window opens.** The system just gives the stock home its Home press. No window-state event fires, so `onAccessibilityEvent` is never called and nothing happens. That is the dead press. Spec 003 already says the same ("Once you are on the stock home... pressing Home again does nothing, because no new window opens", measured 3 Dec).

What *does* bring her back, sometimes: the stock home keeps announcing itself when its content is blocked at DNS (measured 12 Dec, noted in the code comment: three announcements in seven seconds). Inside the 30 quiet seconds those are ignored by `if (now < quietUntil) return;`. Once the quiet time ends, the very next announcement looks like a Home press. `consider()` then acts and gra-phene comes back, with no key pressed. This is **likely** the "sometimes works" Laurie sees: she presses Home a few times, nothing happens, then a churn event arrives after the 30 seconds and it jumps. I did not see this happen. The log on the stick only goes back to 16:57 and holds no such event. The accessibility service is on now (`enabled_accessibility_services` reads `tv.graphene/tv.graphene.HomeService`, one `ServiceRecord` exists).

### The smallest change that works

Give `HomeService` a way to see the Home key itself. Android lets an accessibility service ask to filter key events. The change is three small pieces. The service must still return `false` so it never swallows a key.

**`app/res/xml/home_service.xml`, before:**
```xml
    android:accessibilityEventTypes="typeWindowStateChanged"
    android:accessibilityFeedbackType="feedbackGeneric"
    android:canRetrieveWindowContent="false"
```
**after:**
```xml
    android:accessibilityEventTypes="typeWindowStateChanged"
    android:accessibilityFeedbackType="feedbackGeneric"
    android:accessibilityFlags="flagRequestFilterKeyEvents"
    android:canRequestFilterKeyEvents="true"
    android:canRetrieveWindowContent="false"
```

**`HomeService.java`, field line, before:**
```java
    private long last, quietUntil, settings;   // settings: when their Settings screen was last seen
    private int recent;                        // redirects close together
```
**after:**
```java
    private long last, quietUntil, settings;   // settings: when their Settings screen was last seen
    private int recent;                        // redirects close together
    private boolean stockFront;                // the last window we heard was the stock home
```

**`onAccessibilityEvent`, before:**
```java
        // Guard one. If we are still the screen in front, this is one of two things, and right now
```
**after (add one line just above that comment):**
```java
        stockFront = true;
        // Guard one. If we are still the screen in front, this is one of two things, and right now
```

**`consider()`, before:**
```java
        try {
            startActivity(new Intent(this, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
```
**after:**
```java
        stockFront = false;
        try {
            startActivity(new Intent(this, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
```

**New method, add above `onInterrupt()`:**
```java
    /** A Home press while the stock home is already in front opens no window, so only the key can tell us. */
    @Override
    protected boolean onKeyEvent(android.view.KeyEvent k) {
        if (k.getKeyCode() == android.view.KeyEvent.KEYCODE_HOME
                && k.getAction() == android.view.KeyEvent.ACTION_DOWN && k.getRepeatCount() == 0
                && stockFront && !MainActivity.onScreen) {
            long now = SystemClock.uptimeMillis();
            if (now >= quietUntil && now - last > 400) {   // the quiet thirty seconds still holds
                last = now;
                recent = 0;
                stockFront = false;
                try {
                    startActivity(new Intent(this, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
                } catch (RuntimeException refused) {
                    quietUntil = now + 30000;
                }
            }
        }
        return false;   // never swallow a key
    }
```

Why this keeps the three-press way out: the three presses are still counted by `consider()` through window events, from gra-phene's side, exactly as now. During the quiet 30 seconds `now >= quietUntil` is false, so the new method does nothing. After the 30 seconds, one Home press on the stock home returns to gra-phene.

### The risk: this has not been tried

Whether the Home key reaches `onKeyEvent` on this stick is **unknown**. The key filter normally runs before the system's Home handling, so it should. But BozosCorp's key policy intercepts some keys earlier (`interceptKeyBeforeQueueing`), and in the 30 Nov research the branded buttons were eaten that way. Home is handled by a different path (a Home handler in the key policy), so I think it will arrive (medium confidence), but only a real press on the stick will say.

So test before building on it:
1. Build once with the new XML flags and a one-line `Log.i("graphene", "key " + k)` at the top of `onKeyEvent`.
2. Install, run the two "switch on" lines from spec 003 (an install switches the service off).
3. Go to the stock home with three presses, wait 30 seconds, press Home once.
4. `adb logcat -d | grep "graphene: key"` — a line with `KEYCODE_HOME` means the plan works. No line means the key never arrives.

If no key arrives, the fallback is a timer, not a key: when the three-press quiet time starts, also post a delayed check for the moment it ends, and if `stockFront` is still true then, bring gra-phene back once. The cost is that Laurie cannot stay on the stock home past 30 seconds. That is a weaker promise than "one press returns".

Also noted: the key filter puts the service in the path of every key. It still returns `false`, so keys pass on unchanged, but it is one more thing to watch for lag on the first test.

### Recommendation

Make the change above, with the one-line log in the first build, and have Laurie test one press on the stock home after the quiet 30 seconds. Keep the timer fallback in reserve.

### What is still unknown

- Whether a Home press on the stock home sometimes does produce a window event (Laurie's "sometimes"). I could not capture one.
- Whether the key reaches `onKeyEvent` (the test above answers it).
- Whether the stock home's churn alone explains the "sometimes works". It fits the code, but I did not see it.
