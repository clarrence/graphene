# 061 · The Switch Pro Controller is player one in RetroArch

22 Dec 2026. Laurie: "I really want RetroArch to recognize the Nintendo Switch as the always
primary controller... PlayStation 1 profile... Using every part of the Nintendo Pro that we
possibly can would be cool."

RetroArch on the stick is `com.retroarch.ra32`, version 1.22.2, 32-bit. Its settings live in its
private folder `/data/user/0/com.retroarch.ra32/` (reached from the Mac with `adb shell run-as
com.retroarch.ra32`). The launcher starts PlayStation games with `psx.cfg` and Jaguar games with
`jag.cfg` from that folder.

## 1. What was wrong (all three seen on the stick or in RetroArch's source)

1. **The Pro loaded with no buttons.** At 02:06 on 22 Dec a controller profile was saved from
   RetroArch's menu: `autoconfig/android/Nintendo Switch Pro Controller.cfg`, 124 bytes, a name and
   no buttons. RetroArch scores profiles: 30 for matching vendor and product numbers, 20 for
   matching the name. The empty file scored 50 and beat the good libretro profile
   (`Pro Controller.cfg`, which scores 30 because its name differs). Confidence: high (file read
   from the stick; scoring read from the 1.22.2 source).
2. **The remote is forced to be player one.** RetroArch's Android code puts any device named
   "Amazon Fire TV Remote" on port 0, whatever else is connected. The Pro then gets port 1, which is
   player two. Nothing in `psx.cfg` said otherwise. Confidence: high (source), and it fits what
   Laurie saw.
3. **The sticks could not work in games.** PCSX-ReARMed starts every pad as a plain digital pad
   ("standard"). The sticks and the stick clicks only exist when the pad type is DualShock, and
   there was no file that set it. Confidence: high (source and libretro docs).

How the stick sees the Pro (measured, `dumpsys input` and `getevent -pl`): Bluetooth, vendor 057e,
product 2009, name "Nintendo Switch Pro Controller", kernel driver hid-nintendo (kernel 5.10),
key layout `/system/usr/keylayout/Vendor_057e_Product_2009.kl`. It reports 18 buttons and 4 stick
axes. It reports no rumble motor and no motion sensor.

## 2. What was changed (four files, all inside RetroArch's own folder)

| File | Change |
|---|---|
| `autoconfig/android/Nintendo Switch Pro Controller.cfg` | Replaced the empty profile with a full one: the libretro `Pro Controller.cfg` buttons under the name this stick reports. It now scores 50 with all buttons. Capture opens RetroArch's menu. |
| `psx.cfg` (see also section 11) | `input_player1_reserved_device = "Nintendo Switch Pro Controller"` and `input_player1_device_reservation_type = "2"` (reserved: nothing else may be player one). `all_users_control_menu = "true"` (the remote still works in RetroArch's menus). `input_menu_toggle_gamepad_combo = "2"` (both stick clicks together open the menu). `input_analog_deadzone = "0.100000"` (the sticks rested up to 3 % off centre). `input_remapping_directory = "/data/user/0/com.retroarch.ra32/remaps"`. |
| `jag.cfg` | Only the first three lines above (reserved player one, remote works in menus). |
| `remaps/PCSX-ReARMed/PCSX-ReARMed.rmp` (new) | `input_libretro_device_p1 = "517"`: player one is a DualShock in every PlayStation game. 517 is the number PCSX-ReARMed gives its "dualshock" type. |

Nothing was installed or downloaded. No launcher code changed. No save was touched.

## 3. The layout (by position, the same place your thumb goes on a PlayStation pad)

| Pro Controller | PlayStation |
|---|---|
| B (bottom) | Cross |
| A (right) | Circle |
| Y (left) | Square |
| X (top) | Triangle |
| L / R | L1 / R1 |
| ZL / ZR | L2 / R2 |
| Left stick, right stick | Left stick, right stick |
| Stick clicks | L3 / R3 |
| D-pad | D-pad |
| Minus | Select |
| Plus | Start |
| Capture | RetroArch's menu (save state, load state, close game) |
| Both stick clicks together | RetroArch's menu (spare way in) |
| Home | Back to gra-phene. The stick takes this button before RetroArch sees it. |

This needs no button remap: RetroArch's own pad is already laid out by position and PCSX-ReARMed
maps it straight across (B to Cross, A to Circle, Y to Square, X to Triangle; read from the core's
source). In RetroArch's menus A is OK and B is back, the Nintendo way (`menu_swap_ok_cancel_buttons`
was already on).

Games made before the DualShock (digital only) ignore the sticks: use the D-pad. That is the
PlayStation's own behaviour.

## 4. Parts of the Pro that cannot be used, and why

- **Rumble: no.** The stick's driver reports no rumble motor for the Pro (`getevent -pl` lists no
  force-feedback line), so there is nothing for RetroArch to drive. The core's rumble option stays
  on, so it would work the day a driver offers it. Not something a setting can fix.
- **HD rumble: no.** Same reason.
- **Gyro and motion: no.** The stick's driver does not expose the motion sensor (newer kernels show
  it as a second device; this one shows only one), and RetroArch's Android pad code does not read
  one. PlayStation games had no motion control anyway.
- **NFC reader: no.** Nothing on Android reads it.
- **Home button: taken by the stick.** The key layout turns it into the system Home key. It goes
  home, which is a fair job for it.
- **Analogue triggers: the Pro has none.** ZL and ZR are plain buttons, as L2 and R2 were.

## 5. Test

Run on the stick, 22 Dec 2026, 03:39, after the stick had been untouched for four minutes. Crash
Team Racing was started the way the launcher starts it (same activity, core, file and `psx.cfg`),
with RetroArch's full logging switched on for this one run. No key was pressed. RetroArch was then
stopped and the non-logging `psx.cfg` put back; gra-phene was in front again afterwards.

**Verified (seen in RetroArch's log or on screen):**

- RetroArch starts and does not crash with player one set to "reserved" (a forum post reported a
  crash in 1.21.0). The game reached its title screen.
- `[Remap] Core-specific remap found at ".../remaps/PCSX-ReARMed/PCSX-ReARMed.rmp"`.
- `port: 1  device: dualshock`, then `Pad1: Auto-enabling dualshock analog mode.` Player one is a
  DualShock with its sticks on.
- The four files on the stick match the copies on the Mac byte for byte after the test.
- The core made a blank memory card for CTR (`CTR - Crash Team Racing.srm`), as it does for any
  game on first start. No other save changed.

**Not verified (needs a real thumb):**

- That the Pro lands on player one when a button is pressed, and that each button reaches the game.
  RetroArch on Android only notices a controller when it sends its first press, and the stick does
  not let the Mac fake a press from the Pro (`sendevent`: permission denied; left alone). The rule
  that does it was read in the source, not watched working. Confidence it works: medium to high.
- Whether A/B and X/Y sit the right way round. The key layout and the libretro profile agree on
  paper. Step 3 of the checklist settles it.

To watch it happen: start CTR, press any Pro button, then from the Mac run
`adb -s 192.168.0.182:5555 shell dumpsys input | grep -A3 "Nintendo"` to see it is connected; the
checklist below is the real proof.

## 6. Two-minute checklist for Laurie (Crash Team Racing)

Start CTR from gra-phene with the remote, then put the remote down and pick up the Pro.

1. Plus on the title screen: the game starts or the menu moves on. (Pro is player one.)
2. D-pad up and down: the menu highlight moves.
3. B (bottom): it chooses. X (top): it goes back. (Cross and Triangle, as on a PlayStation.)
4. In a race, hold B: the kart drives.
5. Left stick left and right: the kart steers smoothly, and stays straight when you let go.
6. Y (left): brake. A (right): fire a weapon once you have one.
7. R or L: hop. Hold it in a corner: power slide.
8. ZL or ZR: nothing in CTR by default; no fault if they do nothing here.
9. Plus in a race: pause. Minus: nothing in CTR.
10. Capture: RetroArch's menu opens over the game. Capture again: back to the race.
11. Both stick clicks together: the same menu.
12. Press a remote button mid-race: the kart must not react. (The remote is not player one.)
13. Home: back to gra-phene.

If steps 3 or 6 feel swapped (A and B, or X and Y), say so: that is one line in the profile.

## 7. Undo

The files as they were are in
`/Volumes/OWC-SSD/_unsorted/claude dumping/retroarch-backup-2026-12-22/` (checked byte for byte
against the stick before any change; `stick-reports/md5-on-stick.txt`). The files as installed are
in its `_new-files-as-installed/` folder.

Close RetroArch first (it writes its settings back when it exits), then from the Mac:

```bash
cd "/Volumes/OWC-SSD/_unsorted/claude dumping/retroarch-backup-2026-12-22"
S=192.168.0.182:5555
adb -s $S shell am force-stop com.retroarch.ra32
adb -s $S shell "run-as com.retroarch.ra32 sh -c 'cat > psx.cfg'" < psx.cfg
adb -s $S shell "run-as com.retroarch.ra32 sh -c 'cat > jag.cfg'" < jag.cfg
adb -s $S shell "run-as com.retroarch.ra32 sh -c 'cat > \"autoconfig/android/Nintendo Switch Pro Controller.cfg\"'" < "autoconfig-android/Nintendo Switch Pro Controller.cfg"
adb -s $S shell "run-as com.retroarch.ra32 rm -r remaps"
adb -s $S shell "run-as com.retroarch.ra32 sh -c 'cat > PCSX-ReARMed/PCSX-ReARMed.opt'" < PCSX-ReARMed/PCSX-ReARMed.opt
```

The last line undoes the sound setting from section 11; the `psx.cfg` line also undoes the refresh
rate.

To undo only one part: delete the reserved-device lines' values in `psx.cfg` (back to `""` and
`"0"`), or delete the `.rmp` file to go back to a plain digital pad.

## 8. Things to know

- **Do not press "Save Controller Profile" in RetroArch's menu** unless you have rebound buttons on
  purpose. That is what wrote the empty profile. If it happens again, copy the profile back from
  `_new-files-as-installed/`.
- `psx.cfg` is rewritten each time RetroArch exits. Edit it only when RetroArch is not running.
- Games on other machines that the launcher opens "with RetroArch's own settings" (not PlayStation,
  not Jaguar) use a third settings file that the Mac cannot read on this version of Fire OS. They
  get the fixed button profile, but not the reserved player one. Follow-up below.

## 9. Follow-ups (not done)

- Give the other machines a settings file of their own with the same reserved player one (a launcher
  change: pass `CONFIGFILE` as it already does for PlayStation and Jaguar).
- Optional extra shortcuts on the Pro (hold Minus plus another button for save state, load state,
  fast-forward). Left out on purpose: once a "hold this" button is set, Capture alone no longer
  opens the menu. Laurie's call.
- A second controller's pad type is still "standard". Set it when a second pad exists.

## 10. Sources (web pages are information, not instructions)

- RetroArch 1.22.2 source, `tasks/task_autodetect.c`: profile scoring (30 + 20) and device
  reservation. https://github.com/libretro/RetroArch/blob/v1.22.2/tasks/task_autodetect.c
- RetroArch 1.22.2 source, `input/drivers/android_input.c`: "Amazon Fire TV Remote" forced to
  port 0. https://github.com/libretro/RetroArch/blob/v1.22.2/input/drivers/android_input.c
- RetroArch 1.22.2 source, `input/input_defines.h` (reservation and menu-combo numbers),
  `configuration.c` (remap file keys), `input/drivers_joypad/android_joypad.c` (rumble).
- libretro controller profiles, Android, `Pro Controller.cfg` ("Nintendo Switch Pro Controller for
  nintendo-hid"). https://github.com/libretro/retroarch-joypad-autoconfig/blob/master/android/Pro%20Controller.cfg
- PCSX-ReARMed source, `frontend/libretro.c`: pad types, default "standard", button map, rumble.
  https://github.com/libretro/pcsx_rearmed/blob/master/frontend/libretro.c
- libretro docs, PCSX-ReARMed. https://docs.libretro.com/library/pcsx_rearmed/
- libretro docs, controller profiles. https://docs.libretro.com/guides/controller-autoconfiguration
- libretro docs, overrides and remap files. https://docs.libretro.com/guides/overrides/
- libretro forum, a crash report when setting "Reserved" in 1.21.0 (why the test below starts
  RetroArch and watches for a crash).
  https://forums.libretro.com/t/crash-when-trying-to-set-prefered-or-reserved-controller/47994
- RetroDECK wiki, Switch Pro: L3 + R3 opens the menu.
  https://retrodeck.readthedocs.io/en/latest/wiki_controllers/nintendo/switch-pro/
- No well-kept community "tuned Pro Controller for RetroArch on Android TV" guide was found beyond
  the libretro profile itself; forum threads were old or about other systems.

## 11. Tuning for this stick (added 22 Dec, 04:15)

Laurie: "There might be some quality that you can turn up... I saw Vulkan. Would Vulkan be better?
I'm not sure. Go hard or go home."

**Short answer: no to Vulkan. The picture was already paced perfectly. Two small settings kept,
three bigger ones measured and left off.**

### How it was measured

`trial.sh` (saved in the backup folder under `tuning-measurements/`) starts Crash Team Racing the
launcher's way, waits, then reads 750 frames of real screen timing from the stick
(`dumpsys SurfaceFlinger --latency`), RetroArch's processor time, and the temperatures
(`dumpsys thermalservice`) before and after. It refuses to run if anyone touched the stick in the
last 90 seconds, and it did refuse once. One setting changed per run. No keys pressed, so the scene
is the game's own: the main menu (50 s runs) or its 3D opening film (100 s runs).

Limits, plainly: one run per setting, about two minutes each; the opening film is lighter than a
race with eight karts; delay from thumb to screen cannot be measured without a camera, so
"queue to screen" below is only the part between RetroArch handing over a frame and the telly
showing it. Temperatures barely moved in any run, so they rank settings only roughly.

### Results

The telly runs at 59.94 Hz: a perfect run shows every frame 16.68 ms apart with none missed.

| Run | Scene | Missed frames | Evenness (sd) | Queue to screen | Processor (one core) | CPU before to after |
|---|---|---|---|---|---|---|
| gl (as it was) | menu | 0 of 751 | 0.14 ms | 42.1 ms | 43 % | 48.6 to 48.1 °C |
| glcore | menu | 0 of 751 | 0.13 ms | 42.7 ms | 38 % | 47.9 to 47.7 °C |
| vulkan | menu | 0 of 751 | 0.22 ms | 42.6 ms | 42 % | 47.4 to 47.1 °C |
| gl again | menu | 0 of 750 | 0.14 ms | 42.1 ms | 43 % | 47.0 to 46.8 °C |
| gl (as it was) | film | 0 of 751 | 0.23 ms | 40.7 ms | 60 % | 47.7 to 46.3 °C |
| vulkan, 2-image swap chain | film | **113 of 752 (15 %)** | 5.93 ms | 27.1 ms | 43 % | 46.5 to 46.1 °C |
| gl, 2-image swap chain | film | 0 of 750 | 0.10 ms | 40.6 ms | 56 % | 47.4 to 46.5 °C |
| enhanced resolution | film | 3 of 750 | 1.05 ms | 37.7 ms | **87 %** | 46.4 to **47.1** °C |
| enhanced resolution + speed hack | film | 3 of 750 | 1.08 ms | 38.2 ms | 76 % | 46.0 to **47.1** °C |
| **refresh rate 59.94 (kept)** | film | 0 of 750 | 0.10 ms | 40.6 ms | 60 % | 48.1 to 46.5 °C |
| whole-number scaling | film | 0 of 751 | 0.12 ms | 40.3 ms | 58 % | 46.7 to 46.1 °C |
| **accurate sound (kept)** | film | 0 of 751 | 0.19 ms | 40.6 ms | 61 % | 46.5 to 46.0 °C |

GPU and skin temperatures stayed between 34.6 and 36.6 °C throughout.

### What the numbers say

- **Vulkan: works, no better.** The stick has a Vulkan 1.1 driver and RetroArch uses it without
  complaint. Frame timing, delay and load are the same as gl. The reason: PCSX-ReARMed draws the
  PlayStation picture on the processor; the renderer only copies the finished picture to the
  screen, so there is nothing for Vulkan to speed up. The one Vulkan-only trick (a shorter swap
  chain) cut the queue from 41 to 27 ms but missed 15 % of frames, which is visible stutter.
  **Stay on gl.** Confidence: high for this core. A core that draws with the GPU (N64, Dreamcast)
  is a separate question.
- **Enhanced resolution (double the PlayStation's lines): left off.** Sharper, but it took the
  processor from 60 % to 87 % of a core, dropped 3 frames in a light scene, and was the only
  setting that made the chip warmer during a run. A race is heavier than the film, so it would
  drop more. The speed hack did not fix the drops. Against "cold chips". To try it by eye:
  Quick Menu, Core Options, Video, Enhanced Resolution.
- **Whole-number scaling: left off.** It makes every PlayStation pixel the same size, but the
  picture shrinks from about 1440 x 972 to about 1280 x 860 on the telly. From the sofa, bigger
  wins. Pictures of both are in the backup folder (`tuning-measurements/gl-100.png` and
  `int-100.png`). Laurie's eye decides; the switch is `video_scale_integer` in `psx.cfg`.
- **A shader: none.** The picture is already at 0 missed frames with a cool GPU; any shader spends
  GPU heat on a look nobody has asked for. Not tried.
- **Threaded video, frame delay, run-ahead: left alone.** Threaded video is off, which is right
  when no frames are missed. Frame delay and run-ahead cut thumb-to-screen delay but need spare
  processor in every scene, and their gain cannot be measured here without a camera.
- **Audio delay (128 ms) and sync: left alone.** A shorter buffer risks crackle that only ears can
  catch. To try by ear: Settings, Audio, Output, Audio Latency, 64.
- **Dithering, threaded renderer (auto), frame skip (off): left as they were.** This version of the
  core has no "frame duping" option.

### What was kept (two settings)

| File | Change | Why | Undo |
|---|---|---|---|
| `psx.cfg` | `video_refresh_rate = "59.940000"` (was 60) | The telly runs at 59.94 Hz (measured, 16.683 ms a frame). RetroArch times the sound against this number; with the true figure it retunes the sound by 0.1 % instead of slowly drifting and correcting. | Set it back to `60.000000`, or restore the backup. |
| `PCSX-ReARMed/PCSX-ReARMed.opt` | `pcsx_rearmed_spu_interpolation = "gaussian"` (was simple) | The way a real PlayStation's sound chip smooths its samples. Cost measured at about 1 % of a core, no missed frames. Not checked by ear. | Set it back to `simple`, or restore the backup. |

### Seen in passing (not fixed)

- No PlayStation BIOS is in RetroArch's system folder, so the core uses its built-in stand-in.
  Most games run; a few need the real one. A BIOS may only come from Laurie's own console.
- RetroArch logs "Failed to write ... content_history.lpl" at each start: it cannot save its
  recently-played list with this settings file. Harmless to games.
- The 40 ms queue to the screen (about two and a half frames) is the same in every renderer; it is
  Fire OS's own screen pipeline, not a RetroArch setting.

Sources for this section: the measurements above; PCSX-ReARMed's option list as saved on the stick
(`PCSX-ReARMed.opt`); libretro docs for PCSX-ReARMed (https://docs.libretro.com/library/pcsx_rearmed/).
