# 019 — Vizzini probe: why the voice app can't be switched off

**13 Dec 2026.** Decompiled `com.amazon.vizzini` (19 MB APK) and
`fosservices.jar` (Amazon's system_server additions) with jadx on the Mac.

## The mechanism

1. **Boot:** `ActivityManagerService.startPersistentApps()` calls
   `getPersistentApplications(MATCH_DISABLED_COMPONENTS)` — returns
   vizzini even when it's `disabled-user`.
2. **Process start:** `addAppLocked()` starts the process regardless
   of package state, because `FLAG_PERSISTENT` is set in the manifest.
3. **Self re-enable:** `SimApplicationImpl.onCreate()` (line 360)
   calls `mAppInit.alterVizziniEnablementState()`.
4. **The re-enable code** in `Utils.java`:
   ```java
   private static void alterApplicationState(Context c, String pkg, boolean enable) {
       if (!"com.amazon.vizzini".equals(pkg)) {
           Log.wtf(TAG, "Trying to alter enablement state of disallowed package " + pkg);
           return;
       }
       pm.setApplicationEnabledSetting(pkg, enable ? 1 : 2, 0);
   }
   ```
   Hardcoded to `com.amazon.vizzini`. Called with `true` on every
   Application.onCreate().

## Why only vizzini, not Kids or Luna

| Package | PERSISTENT | UPDATED_SYSTEM_APP | Re-enables on boot |
|---------|-----------|-------------------|-------------------|
| com.amazon.vizzini | YES | NO | YES — self-heals |
| com.amazon.tahoe (Kids) | NO | YES | NO |
| com.amazon.spiderpork (Luna) | NO | YES | NO |

Without `PERSISTENT`, the process doesn't start when the package is
disabled. No process → no `onCreate()` → no self-re-enable.

## What can't be done without root

- **Change the manifest:** `android:persistent="true"` is baked in.
- **Revoke the permission:** `CHANGE_COMPONENT_ENABLED_STATE` is
  `signature` protection, can't be revoked from shell.
- **Disable individual receivers:** Shell gets SecurityException on
  `pm disable com.amazon.vizzini/<any-component>`.
- **Kill the process:** UID 2000 can't signal UID 10212; `force-stop`
  is ignored for persistent system apps.
- **Remove from ASSISTANT role:** `RoleControllerServiceImpl` blocks
  it (vizzini is the fallback holder).

## What stays true

- `pm disable-user --user 0` works and lasts until the next restart.
- DNS blocking stops it phoning home (confirmed: 0 TCP connections
  from UID 10212 while NextDNS is active).
- gra-phene's `RECORD_AUDIO` permission survived the restart (but
  Stremio's did not — unknown why).
- The process runs at ~65 MB RSS whether enabled or disabled.

## Routes still open

1. **Live with it:** vizzini runs regardless, DNS-blocked, deaf and
   mute. gra-phene takes the mic via `RECORD_AUDIO`. The stock search
   screen may appear on mic-button press — the Home helper can dismiss
   it. Cost: ~65 MB RAM for a silenced process.
2. **Block at DNS and ignore:** what we're already doing.
3. **Schedule re-debloat after every boot:** a boot-completed receiver
   in gra-phene that re-disables vizzini. It would re-enable itself
   within seconds (the persistent process restarts immediately), but
   this would at least create a window. Probably not worth the churn.

## Source files examined

- `com/amazon/vizzini/utils/Utils.java` — the self-re-enable code
- `com/amazon/vizzini/SimApplicationInitHelper.java` — calls it
- `com/amazon/vizzini/SimApplicationImpl.java:360` — calls it in onCreate
- `com/amazon/alexa/timeoutmanager/receiver/BootCompletedReceiver.java` —
  only initialises Arcus, doesn't re-enable
- `com/android/server/am/ActivityManagerService.java:19605-19624` —
  startPersistentApps with MATCH_DISABLED_COMPONENTS
- `com/android/server/am/ActivityManagerService.java:10191-10218` —
  addAppLocked starts the process
- Decompiled APK at `/Volumes/OWC-SSD/claude dumping/vizzini-probe/`

## The crack: `pm suspend`

**Suspension is a separate state from enabled/disabled.**

- `setApplicationEnabledSetting(ENABLED)` does NOT call
  `setPackagesSuspendedAsUser(false)`. They are independent fields
  in `PackageUserState`.
- Vizzini's self-heal code calls ONLY `setApplicationEnabledSetting`.
  It never touches suspension.
- `unsuspendForSuspendingPackage` is called only when:
  1. A suspending package is removed
  2. A package with `SUSPEND_APPS` is disabled
  3. A package with `SUSPEND_APPS` is uninstalled
  None of those apply to vizzini at boot.
- Vizzini's decompiled code has no suspend-related methods at all.
- Fire OS's fosservices.jar has no package-suspension boot code.
- The suspending package is `com.android.shell` (the ADB shell).
  The shell package will never be disabled or removed.

### What suspension does

A suspended app:
- **Process still runs** (PERSISTENT flag still forces it up)
- **Activities cannot be launched** ← this may block the stock search screen
- **Most broadcasts are blocked** (except protected system ones)
- **Still consumes ~65 MB RAM** (unchanged — the process runs either way)
- **DNS blocking still works** on top of this

### Status: UNTESTED across reboot

The theory is solid in the code, but the state needs a reboot test.
Current state: `suspended=true enabled=3 (disabled-user)`.
After reboot, self-heal should set `enabled=1` but leave
`suspended=true`. We need Laurie to reboot the stick to confirm.

### Undo

```
adb shell pm unsuspend com.amazon.vizzini
```

## CONFIRMED: suspension survives reboot (13 Dec 2026)

Before reboot: `suspended=true enabled=3 (disabled-user)`
After reboot:  `suspended=true enabled=1 (enabled)`

The self-heal ran: `enabled` went from 3 → 1, proving
`SimApplicationImpl.onCreate()` → `alterVizziniEnablementState(true)`
fired. But `suspended=true` was not cleared. The side window holds.

Process: PID 2767, running (PERSISTENT), ~157 MB RSS at boot.
gra-phene: still installed.

**This is the route.** Vizzini's process runs (unavoidable without root),
but suspension blocks its activities from launching. The stock voice
search screen should not appear when the mic button is pressed.

Next: test mic-button press with vizzini suspended to confirm the
search screen doesn't appear.
