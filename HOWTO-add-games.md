# How to add a game to the stick (no Claude needed)

Written 16 Dec 2026. Use games you own only: your own rips, or Sam's or your dad's rips of their own discs and cartridges, passed to you directly. Nothing downloaded from MEGA or ROM sites.

## 1. Where games go

On the stick: `/sdcard/RetroArch/roms/<machine>/`

| Folder | Machine | On the telly |
|---|---|---|
| `ps1` | PlayStation (`.chd` is best; `.cue` + `.bin`, `.iso`, `.pbp` also work) | Retro games, then PlayStation 1 |
| `jaguar` | Atari Jaguar | Retro games, then Jaguar |
| `snes` | Super Nintendo | 16-bit |
| `nes` | NES | 8-bit |
| `gba` | Game Boy Advance | Handheld |
| `arcade` | Arcade | Arcade |

The stick has about 1.7 GB free. A PS1 game is 200 to 600 MB.

## 2. Copy it: the easy way (MacDroid)

Drag the file into `MacDroid > storage > emulated > 0 > RetroArch > roms > ps1`. It can take a while over Wi-Fi: wait until it is really on the stick (step 4) before you try it.

## 3. Copy it: the sure way (Terminal on the Mac)

```bash
adb connect 192.168.0.182:5555
```
(This joins the Mac to the stick over Wi-Fi.)

```bash
adb -s 192.168.0.182:5555 push "~/Downloads/My Game.chd" /sdcard/RetroArch/roms/ps1/
```
(`push` sends the file from the Mac to the stick. The quotes keep the spaces in the name together. Change the path to where your file is, and `ps1` to the right machine.)

## 4. Check it is there

```bash
adb -s 192.168.0.182:5555 shell ls -l /sdcard/RetroArch/roms/ps1/
```
(`ls -l` lists the folder with sizes. The size should match the file on the Mac.)

## 5. Play

On the telly: Uncle Lol, then Retro games, then the machine's card, then pick the game. You need a controller connected.

## 6. Get its box cover

```bash
python3 /Volumes/WorkDrive-2TB/Dropbox/WORK/2026-GrapheneCouch/001-GrapheneCouch/tools/get_covers.py
```
(It looks at the games on the stick, finds any missing covers in RetroArch's open cover library on GitHub, and puts them on the stick. Add `--look` to only list what is missing. It does not know arcade games. PlayStation and Jaguar use the same names as the library; a game it cannot find is named, so you can add the picture by hand.)

The cover need not have exactly the same name as the game: anything in brackets is ignored, and so is a last "1".

## If it does not work
- Not in the list: it is in the wrong folder, or has not finished copying (step 4).
- Black screen in RetroArch: press Home to come back. The game file may be broken: copy it again.
- Stick not found by `adb connect`: the stick's Wi-Fi is asleep or weak. Press a button on the remote and try again.
