# 018 — The Respawn Mechanism

**Status:** investigated, 12 Dec 2026. Mechanism found, not blockable without root.

## What respawns them

**OTA updates.** The build on the stick is `RS8186.3977N`, dated 16 Nov 2026. Android's
`PackageManagerService.scanPackageDirtyLI()` resets the `disabled-user` state for any system
package whose APK was updated by an OTA. This is standard AOSP behaviour, not an Amazon addition:
the system believes that if a package was updated, the user should see the new version. Fire OS
inherits it.

The OTA package (`com.amazon.device.software.ota`) runs as UID 1000 (system) and is not flagged
as PROTECTED, but disabling it stops security updates — not safe. The OTA's `OTABootReceiver`
fires on `BOOT_COMPLETED`; the actual re-enable happens inside the system server during the
boot-time package scan, before any receiver fires, so blocking the receiver would not help.

**Remote config (Arcus).** A secondary suspect. `com.amazon.arcus.ArcusJobScheduler` runs daily
(interval 1 day) as UID 1000, pulling from `arcus-uswest.amazon.com` (DNS-blocked on the stick
via NextDNS). It *could* carry "re-enable these packages" directives, but the DNS block should
prevent that path. If Arcus switches to an unblocked hostname, this route opens again.

**What we ruled out.**

- `com.amazon.ssm` / `com.amazon.ssmsys` (System State Manager): both are `disabled-user` on
  User 0. They track package changes (we saw our disables in their change log) but are not the
  ones doing the re-enabling.
- `com.amazon.application.compatibility.enforcer`: also tracks changes, also not the enabler.
- Scheduled jobs: nothing in `dumpsys jobscheduler` explicitly names a re-enable action.
- Settings database: no `required_packages` or `force_enabled` key. The `law_config` global
  setting lists apps for Launcher Active Watch but does not re-enable them.
- `preinstalled-packages-platform.xml` / `*-full-base.xml`: stock AOSP user-type install configs,
  not re-enable lists.

## Can we block it without root?

**No**, not permanently. The re-enable happens inside `system_server` during the boot-time
package scan, which runs before any user-space code. Without root, we cannot:
- Modify `/system/framework/services.jar` (the AOSP + Amazon PackageManagerService)
- Write to `/system/etc/sysconfig/` (read-only partition)
- Intercept the boot-time scan

**Mitigations we have:**

1. **DNS blocking** (already in place): the respawned packages cannot phone home. They waste
   RAM but send nothing.
2. **Re-debloat on demand** (the one-liner below): run it whenever they crawl back.
3. **Re-debloat on our install** (possible): bake the debloat into the stick install ritual
   so every gra-phene update re-disables the zombies automatically.

## The one-liner

Paste this into a terminal with ADB connected to the stick. It disables only the packages from
the original debloat that are known to re-enable themselves. PROTECTED packages are silently
skipped (they print "PROTECTED" but do nothing).

```bash
for p in com.amazon.alexa.datastore.app com.amazon.alexadirectivebrokerservice com.amazon.alexamediaplayer.runtime.ftv com.amazon.bueller.music com.amazon.cloud9 com.amazon.firebat com.amazon.ale com.amazon.hedwig com.amazon.ftvads.deeplinking com.amazon.adep com.amazon.device.crashmanager com.amazon.device.logmanager com.amazon.device.metrics com.amazon.tv.csapp; do adb -s 192.168.0.182:5555 shell pm disable-user --user 0 "$p" 2>&1; done
```

## Baking it into the install ritual

Add after the HomeService accessibility lines in every stick install:

```bash
# Re-debloat: disable packages that OTAs re-enable
for p in com.amazon.alexa.datastore.app com.amazon.alexadirectivebrokerservice \
  com.amazon.alexamediaplayer.runtime.ftv com.amazon.bueller.music com.amazon.cloud9 \
  com.amazon.firebat com.amazon.ale com.amazon.hedwig; do
  adb -s 192.168.0.182:5555 shell pm disable-user --user 0 "$p" 2>/dev/null
done
```

(The 6 PROTECTED packages are omitted since they always fail.)

---

## 17 Dec 2026, 17:00: a round of switching off (Laurie: "feel free to continue monitoring and zapping")

Undo for all of it: `bash stick/undo_20261217_170159.sh`.

- **A runaway loop.** `com.amazon.tv.devicecontrol` on the kids' profile (user 10, unused for 22 days) cannot write the time it last ran (permission denied), so its weekly sync starts again at once, for ever, towards `idc-service-oz-eu.amazon.com`. Measured: about 27 rounds a minute, about 5% of one core, 357 MB fetched and 97 MB sent between switching on and 17:00. Switched off for user 10 only; the copy for user 0, which works the telly, is untouched. The running copy ignores that, and the shell may not stop it: it needs a restart. **Restarted 17:37: gone, and still gone ten minutes later.** Nothing else came back on. Wi-Fi in one minute at rest: 1,110 KB fetched and 860 KB sent before, 90 and 16 after. CPU 46.5 °C before, 44.7 after ten minutes (one reading each).
- **The video app's crashes.** `com.amazon.firebat` is off, but the stick's "dynamic warming service" starts favourites early without asking whether they are off. It starts, crashes sending its statistics, and is started again: 14 times in two bursts on 17 Dec. Its list is Hulu, the stock YouTube and firebat. No setting found that the shell may change.
- **Switched off for user 0:** the live TV app (52 MB, 12 scheduled jobs) and its channel feed, the two smart-home (Matter) parts, the Spotify shelf, the voice-skills link, the legal pages. The remote's TV button may now do nothing.
- **Refused as protected:** usagestats.proxy, arcus.proxy, ftvads.deeplinking, adep, device.crashmanager, device.logmanager, device.metrics.
