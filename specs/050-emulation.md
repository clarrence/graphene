# 050: emulation (16 Dec 2026)

**State: working chain, verified on stick. Cores load. Jaguar (54 games) on the stick with game list UI. Performance: ~7 fps for heavy titles (Tempest 2000), hardware limit.**

## What is built

RetroArch 32-bit (`com.retroarch.ra32`, 183 MB, v1.22.2) is installed on the stick as a
**debuggable build** signed with gra-phene's EC key (not the original Google Play key).
The debuggable flag was needed to bypass Android 11's double barrier; see "How cores got in".

Four libretro cores are in RetroArch's private directory
`/data/user/0/com.retroarch.ra32/cores/`:
FBNeo (Arcade, 57.7 MB), FCEUmm (NES/8-bit, 1.5 MB), Snes9x (SNES/16-bit, 1.8 MB),
mGBA (GBA/Handheld, 1.6 MB), **Virtual Jaguar** (Jaguar/64-bit, in cores/).
All are armeabi-v7a nightly builds from buildbot.libretro.com.
ROM directories exist at `/storage/emulated/0/RetroArch/roms/{arcade,nes,snes,gba,jaguar}/`.
54 Jaguar .j64 ROMs (Laurie's dad's cartridge dumps) are in the jaguar directory.

The Consoles screen (specs/035) wires each stick machine to its core:

| Machine  | Core               | ROM subdir |
|----------|--------------------|------------|
| Arcade   | fbneo_libretro     | arcade     |
| 8-bit    | fceumm_libretro    | nes        |
| 16-bit   | snes9x_libretro    | snes       |
| Handheld | mgba_libretro      | gba        |
| 64-bit   | virtualjaguar_libretro | jaguar  |

The intent targets `RetroActivityFuture` explicitly (not `MainMenuActivity` from
`getLaunchIntentForPackage`) with `LIBRETRO` = core path. This is essential: only
`RetroActivityFuture` reads the LIBRETRO extra; the default launcher activity ignores it.

## Full chain verified (16 Dec 2026, 13:45)

gra-phene Consoles screen → OK on "Arcade" → RetroArch opens with FinalBurn Neo loaded
(`1.22.2 - FinalBurn Neo (v1.0.0.03 261215 GIT4985829)`). The status bar shows the core
and "Unload Core" is the first menu item. The activity is `RetroActivityFuture`.

## How cores got in — the double barrier

Android 11 has two independent barriers that prevent loading .so files from outside an app's
private directory:

1. **Linker namespace isolation** (`classloader-namespace`): `permitted_paths` are
   `/data:/mnt/expand:/data/user/0/com.retroarch.ra32`. External storage
   (`/storage/emulated/0/`) is excluded. The linker blocks `dlopen()`.

2. **SELinux**: files created by ADB shell (UID 2000) have context
   `u:object_r:shell_data_file:s0`. RetroArch's `untrusted_app_27` domain gets
   `avc: denied { execute }`. Even `/data/local/tmp/` (in the linker's permitted paths)
   is blocked by SELinux.

**The solution:** rebuild RetroArch with `android:debuggable="true"` in its manifest.
This enables `run-as com.retroarch.ra32`, which runs commands as RetroArch's UID. Files
copied via `run-as` get the app's SELinux context (`u:object_r:app_data_file:s0`) and can
be `dlopen`'d. Steps:

1. `apktool d` the original APK
2. Add `android:debuggable="true"` to `AndroidManifest.xml`
3. `apktool b`, zipalign, sign with `sign_v2.py` (gra-phene's EC key)
4. Uninstall original (different signing key), install debuggable build
5. `adb push` cores to `/data/local/tmp/cores/` (readable by all)
6. `adb shell run-as com.retroarch.ra32 cp /data/local/tmp/cores/*.so cores/`
7. Files get the right SELinux context, linker allows the path → cores load

The original APK is preserved in `apk-shelf/com.retroarch.ra32.apk`. If RetroArch needs
updating, the same process must be repeated.

16 approaches were tried before this one worked (see handover note).

## Measured

- Full chain (Consoles → RetroArch with core): **works** (verified on stick, 16 Dec 2026).
- Controller detection: the Consoles screen detects joystick devices in real time.
- Build size with MACHINES/CORES/RA_ACTIVITY changes: 173,486 bytes.

## Unmeasured / design-intent

- Whether each core runs acceptably on the stick's GPU (MediaTek GE9215, 650 MHz).
- CPU temperature and frame rate during gameplay.
- Whether the Fire TV remote's D-pad is enough for each machine, or a controller is needed.
- RetroArch's config: input bindings, video settings, audio latency on the stick.
- Actual game playback (no ROMs on the stick yet — Laurie's owned games only).

## Shard machines

Moonlight's `ShortcutTrampoline` activity takes intent extras:
`UUID` (host ID), `Name` (host name), `AppId` (Sunshine app ID), `AppName` (display name).

**Sunshine UUID:** `C15C94FB-5564-EE0C-CA8D-FFC206491C7A` (the Shard, confirmed 16 Dec).
Moonlight is paired as "fire1" on the stick.

### Atari Jaguar on the Shard (16 Dec 2026)

54 .j64 ROM files (136 MB) from Laurie's dad's cartridge dumps, copied to `C:\Games\Jaguar\`
on the Shard. RetroArch for Windows (1.22.0, portable) installed at `C:\Games\RetroArch-Win64\`
with the Virtual Jaguar libretro core (`virtualjaguar_libretro.dll`, 25 MB).

Virtual Jaguar is too slow on the stick (25 fps vs 60 target, one core at 100%; tested earlier
by voice session). The Shard's RTX 4080 Super runs it comfortably.

Sunshine `apps.json` updated with 7 apps (16 Dec 2026):
1. GTA V (existing, has cover image)
2. Jaguar (RetroArch + VJ core, game browser)
3. Tempest 2000
4. Alien vs Predator
5. Doom (Jaguar)
6. Rayman (Jaguar)
7. Wolfenstein 3D (Jaguar)

Each game entry launches RetroArch with `--fullscreen -L cores\virtualjaguar_libretro.dll` and
the specific ROM path. The "Jaguar" entry loads the core without a ROM, for browsing.

**Sunshine app IDs are CRC-32 hashes, not sequential.** `calculate_app_id` in `process.cpp`
computes `abs((int32_t) crc32(name + optional_image_sha256))`. The `"id"` field in apps.json
is ignored — IDs are always computed at load time. Changing an app's name changes its ID.
Jaguar's computed ID: `1921648221`. Must restart SunshineService after editing apps.json
(`net stop SunshineService & net start SunshineService`; `taskkill` alone lets the service
restart but may not reload the config).

**gra-phene wiring:** the "64-bit" machine on the Consoles screen uses `sunshine:1921648221`
in its core field. The `consoles()` method recognises the `sunshine:` prefix and builds a
Moonlight `ShortcutTrampoline` intent with the UUID, host name, app ID (as a **String** extra,
not int — Moonlight rejects int) and app name. Tile shows "streams from the Shard".

### Not yet wired

- **32-bit** (PS1-era Shard games) — no emulator set up on the Shard yet.
- **PC classics** (DOS/early PC) — no emulator set up on the Shard yet.
- **Per-profile game lists** (Laurie's request): each Shard machine should show a submenu of
  games curated per person. Would need a SHARD_GAMES data structure in Apps.java and a
  game-picker sub-screen in GridView.java.

### Verified (Shard streaming, 16 Dec 2026, 15:09)

- **End-to-end chain works:** ADB intent with AppId `1921648221` (String) →
  Moonlight `ShortcutTrampoline` → Sunshine launches RetroArch with VJ core on the Shard →
  Moonlight `.Game` activity streams it to the stick.
  `retroarch.exe` PID 46456, 188 MB on the Shard. No Sunshine errors in log.
- **AppId must be String:** `putExtra("AppId", (int))` → Moonlight says "Provided App is not
  valid". `putExtra("AppId", (String))` works. Fixed in GridView.consoles().
- **Apps visible in Moonlight:** all 7 apps appear alphabetically in Moonlight's app list
  (screenshotted from the stick).

### Unmeasured (Shard streaming)

- Virtual Jaguar game compatibility on the Shard (some Jaguar games have known VJ issues).
- Latency and picture quality of Moonlight streaming for Jaguar games.
- Full end-to-end from the gra-phene Consoles UI (the ADB intent test bypasses gra-phene's
  navigation; the "64-bit" tile from gra-phene should produce the same intent).

## Jaguar on the stick — game list UI (16 Dec 2026, 15:20–15:30)

Laurie's request: run Jaguar games on the stick itself, not streamed from the Shard.

### What was built

- 54-entry `JAGUAR` game list in `Apps.java` (display name + filename pairs)
- Game list overlay in `GridView.java`: scrollable, 12 visible rows, highlight bar,
  "1 of 54" counter, scroll indicators, "your dad's cartridges" subtitle
- "64-bit" tile shows "54 games" and opens the game list (not direct launch)
- VJ core options (`jag.opt` on stick): fast blitter, blit memo, RISC idle skip,
  auto frameskip (max 6), 80% clock scales
- RetroArch config (`jag.cfg` on stick): FPS overlay, core_options_path, audio rate control

### Pipeline

Consoles → "64-bit" (shows "54 games") → OK → game list overlay →
select game → OK → RetroArch launches with LIBRETRO + ROM + CONFIGFILE extras.

### FPS measurements (SurfaceFlinger)

| Game          | SurfaceFlinger fps | RetroArch fps | Notes                        |
|---------------|--------------------|---------------|------------------------------|
| Tempest 2000  | 7.0–7.3            | 60            | Renders visually, very slow  |
| Air Cars      | 59.9               | 59.9          | Black screen, compatibility? |

RetroArch's FPS counter shows the emulated target, not actual rendered frames.
SurfaceFlinger measures real output. Tempest 2000 runs at ~12% speed; the stick's
MT8696 (4× A55 @1.7 GHz) cannot run Virtual Jaguar at full speed for most games.
VJ speed options are maxed out — this is a hardware limit.

### Build size: 176,455 bytes

## Law

- Games she owns only. No game files are part of the build (law 3).
- Cores are open-source (libretro): FBNeo (non-commercial), FCEUmm (GPLv2),
  Snes9x (Snes9x license), mGBA (MPLv2). All free for personal use.
- Nothing internet-exposed (law 4): RetroArch and Moonlight stay LAN-only.
- Honest: "not set up" when no core is loaded; "opens RetroArch" when it is (law 7).
