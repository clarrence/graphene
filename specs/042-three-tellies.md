# 042 — Three tellies

14 Dec 2026. Tools only. No launcher code changes.

## What

Three virtual tellies on the Mac instead of one, each with a code name from graphene's family:

| Code name | AVD | Serial | Why the name |
|---|---|---|---|
| **lattice** | `graphene` (existing) | `emulator-5584` | The first one: graphene itself is one flat hexagonal lattice of carbon. |
| **nanotube** | `nanotube` (new) | `emulator-5586` | Graphene rolled into a tube: the same sheet, a second shape. |
| **buckyball** | `buckyball` (new) | `emulator-5588` | Graphene curled into a ball (a fullerene): the same sheet, a third shape, and a cute word for a kids' launcher. |

"aerogel" was not used: the Shard fleet already lives in `shard/aerogel/` and the lore uses it for the launcher's own lightness.

## Why

Laurie: "Each reviewer could have its own virtual telly?" Several helpers share `emulator-5584`. When two press keys on one telly at once, both tests lie. One telly per reviewer stops that.

## Acceptance checks

1. `tools/tellies.sh names` prints three serials with their code names.
2. `tools/tellies.sh up` starts nanotube and buckyball headless, waits for boot, installs `app/build/gra-phene.apk`, makes it the home app, and opens it. lattice is never touched by `up` or `down`.
3. `tools/tellies.sh status` shows for each: running or not, launcher installed, RAM of its emulator process.
4. `tools/tellies.sh show` opens one mirror window per running telly, titled with its code name, side by side.
5. `tools/tellies.sh down` stops only the two new ones, by the process ids `up` recorded.
6. `tools/telly_test_on.sh emulator-5586` runs the same regression as `tools/telly_test.sh` and its last line is "N passed, 0 failed".
7. The new AVDs share the system image (no copy of the 2 GB `system.img`) and keep their disks on the OWC-SSD, so the home disk does not lose space.
8. Measured and written below: boot time, RAM per emulator, Mac free memory before and after, disk used.

## Plan

- New AVDs are made by hand, not by `avdmanager` (it is not installed): a folder holding only `config.ini` (copied from `graphene`, with a new name) plus a pointer file `~/.android/avd/<name>.ini` whose `path=` is on the OWC-SSD. The emulator builds fresh userdata from the system image on first start.
- Same hardware as lattice (1920 x 1080, 320 dpi, 2 GB RAM, 4 cores, arm64), so a test means the same thing on all three.
- `up` does the setup a fresh telly lacks (found by comparing with lattice): gra-phene as home app, microphone granted, its notification listener (`Ear`) allowed.
- `telly_test_on.sh` is a copy of `telly_test.sh` with the serial as an argument (the original hard-codes `emulator-5584` and belongs to another helper).

## Tasks

- [x] T1 Write this spec.
- [x] T2 Make the nanotube and buckyball AVDs.
- [x] T3 Write `tools/tellies.sh` (names, up, status, show, down).
- [x] T4 Boot both with `up`; measure.
- [x] T5 Write `tools/telly_test_on.sh`; run it on nanotube.
- [x] T6 Run `show`; leave both running.

## Undo

```sh
tools/tellies.sh down                                   # stop the two new tellies
rm ~/.android/avd/nanotube.ini ~/.android/avd/buckyball.ini
rm -rf "/Volumes/OWC-SSD/claude dumping/tellies/nanotube.avd" "/Volumes/OWC-SSD/claude dumping/tellies/buckyball.avd"
rm tools/tellies.sh tools/telly_test_on.sh specs/042-three-tellies.md
```
lattice (`graphene`, `emulator-5584`) is not changed by any of this, so it needs no undo.

## Measurements

Measured 14 Dec 2026, about 18:00, Mac Studio 32 GB. One run each; confidence medium.

- **Boot (cold, first ever start):** nanotube 25 s, buckyball 27 s, started together. `up` took 31 s in all, with installs.
- **Emulator RAM (ps rss):** lattice 3.9 GB (17 h old), nanotube 4.4 GB, buckyball 4.6 GB. About 13 GB for three.
- **Mac memory:** "free" (memory_pressure) 77 % before, 70 % after both booted and tested. Compressor grew from 3.7 GB to 6.0 GB. **Swap used: 0 before and after.** Three at once is fine on this Mac; no need to drop to two.
- **Disk:** nanotube 1.2 GB, buckyball 1.4 GB, both on the OWC-SSD. Home disk unchanged (16 GB free). The 2.1 GB system image is shared, not copied. `-no-snapshot` means nothing is saved on shutdown, so they grow only with installs.
- **Regression:** `tools/telly_test_on.sh emulator-5586 --no-install` and `tools/telly_test_on.sh emulator-5588`: both "10 passed, 0 failed" on the first try.

## Setup a fresh telly needs (found by comparing with lattice)

1. `cmd package set-home-activity tv.graphene/.MainActivity` (the test presses Home).
2. `pm grant tv.graphene android.permission.RECORD_AUDIO` (lattice has it).
3. `cmd notification allow_listener tv.graphene/tv.graphene.Ear` (lattice has it).
4. `settings put global stay_on_while_plugged_in 7` (so mirrors never show a sleeping screen).

All four are in `up`. The test passed without checking whether each one is needed.

## Known differences from lattice

- lattice also holds Bandcamp, NTS, SmartTube, Moonlight, the two football games and others; the new tellies hold only gra-phene, so their shelves are emptier.
- The emulator warns that ports 5587 and 5589 are "outside the recommended range"; adb still finds both. If adb ever loses them: `adb connect localhost:5587` (nanotube) or `localhost:5589` (buckyball).
- They need the OWC-SSD mounted.

