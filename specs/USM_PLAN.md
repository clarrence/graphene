# USM 98/99 on the stick: plan

Written 12 Dec 2026, updated the same day. Planning only: nothing was installed or changed, and nothing below has been tested.
This is a side quest, outside the three things in `SCOPE.md`.

**Changed:** Laurie wants it to work without the Shard ("the shard won't always be there"). The stick is now the goal. Streaming is the fallback.

## The answer

- **A DOS emulator alone will not run it.** The 98/99 edition is a Windows 95/98 game, and no DOS version turned up.
- **A DOS emulator with Windows 98 inside it can.** That is RetroArch with the DOSBox Pure core. It needs a Windows 98 CD and key you own.
- **It may be slow.** My estimate is that the stick lands below the Pentium 90 the box asks for. USM waits for your clicks, so slow may still be playable. Confidence: low until measured.
- **No rewrite by reverse engineering.** A native rewrite would be the lightest of all, but it is months to years of work.

## Correction, and a lighter route to try first

The first version of this plan said Windows translators need a 64-bit system. That is true of Winlator, but **not of Box86**, which is made for 32-bit ARM.

**Box86 + Wine** translates the game's instructions and stands in for Windows. It does not pretend to be a whole PC.

| Claim | Source | Confidence |
|---|---|---|
| Box86 + Wine runs inside Termux without root, mostly reported on phones | [Guide](https://ivonblog.com/en-us/posts/termux-proot-box86-box64/), 2022 to 2024 | Medium |
| It needs **no Windows 98 CD** (Wine is free) | Wine's purpose | High |
| USM 98/99 has run under Wine on a Linux PC (GDI renderer, Windows 95 mode) | [One user comment](https://www.myabandonware.com/game/ultimate-soccer-manager-98-99-bjq), 2024 | Low |
| It would be far faster than emulating Windows 98 | My estimate from how the two work | Medium |
| It works on a Fire TV Stick | Nothing found either way | Unknown |

**Risks:** space (a Linux system plus Wine may take 1 to 2.5 GB of the 2.7 GB free, unmeasured), about 700 MB of free memory, a fiddly setup, and known crashes under Termux.

**Order now:** steps 1 and 2 below, then REA (next), then Box86. Windows 98 (steps 3 to 8) is the second choice.

**REA, one evening, needs the game installed from your disc.** It lists which Windows functions the program asks for. That says how hard Wine or HX will have it. It reads the program and changes nothing.

**Box86 test:** install Termux (a download, ask first), then a small Linux system, Box86, Wine and Termux:X11 for the picture. First pass mark: any tiny Windows program opens on the telly. Second: USM's menu appears. Stop if space drops under 500 MB free.

## Other people's ports (searched 12 Dec)

**No Android port of USM 98/99 turned up** in two searches and one page of GitHub results (confidence: medium).

| Project | What it is | Use it? |
|---|---|---|
| [Matswm86/USM2](https://github.com/Matswm86/USM2) | Native Android rebuild of **USM 2** (1997), touch only, early | Not unless you own USM 2: its download carries that game's data and art |
| [AlisterRWood/USM98-99-Remake](https://github.com/AlisterRWood/USM98-99-Remake) | Early **Mac** remake of 98/99, mouse and keyboard | Not for the stick. It shows a rebuild is possible and how unfinished it still is |
| [terence1990/usm-2020](https://github.com/terence1990/usm-2020) | The original Windows game repackaged with newer data | No. It is a shared copy of the game |

## The game

| Claim | Source | Confidence |
|---|---|---|
| "29/99" is the **98/99 Season Edition**. You own the boxed PC CD (disc S0013749) | `shard/CM_EMULATION_MODULE.md`, and you | High |
| Windows 95/98, Pentium 90, 16 MB RAM, 65 MB disk, mouse, **CD in the drive to play** | Back cover and manual | High |
| The two earlier games were DOS. This one is not | [Wikipedia](https://en.wikipedia.org/wiki/Ultimate_Soccer_Manager) (Windows), a fan page (DOS claim) | Medium |

## How fast will it be?

| Fact | Source | Confidence |
|---|---|---|
| A Raspberry Pi 3 (four Cortex-A53, 1.2 GHz) under DOSBox is about a 486 at 66 MHz | [Raspberry Pi forum](https://forums.raspberrypi.com/viewtopic.php?t=245674), old reports, not DOSBox Pure | Low |
| The stick (Cortex-A55, 1.7 GHz) should be faster than a Pi 3, perhaps 1.5 to 2 times | My estimate from the chips | Low |
| Windows 98 itself takes a share of that speed | General knowledge | Medium |

So: somewhere between a fast 486 and a slow Pentium. Only a test settles it.

## Steps

Do one, see the result, then the next. Steps 1 to 3 cost nothing and can each stop the project.

### 1. Copy your disc on your dad's iMac
This needs an iMac with a built-in disc slot (roughly 2012 or older) or a USB drive that works.

Put the disc in, then:
```bash
drutil toc
```
`drutil` talks to the disc drive. `toc` prints the disc's list of tracks. More than one track, or any audio track, means stop and tell me, because a simple copy would miss some of it.

With one data track: **Disk Utility → File → New Image → Image from** the disc, format **DVD/CD master**. Rename the result from `.cdr` to `.iso`. Copy it to a USB stick.
- **See:** one file, no bigger than about 700 MB.

### 2. Look for a DOS program on the disc
While the disc is in (put its real name in place of `USM`):
```bash
find /Volumes/USM -iname "*.exe" -exec file {} +
```
`find` searches the disc. `-iname "*.exe"` picks programs, ignoring capitals. `-exec file {} +` asks what kind each one is. `PE32` means Windows. `MS-DOS executable` with no `PE32` means DOS.
- **See:** a list of programs and their kinds. The installer may be a DOS or old 16-bit program even if the game is not, so send me the list.

### 3. Find a Windows 98 CD and key
Ask your dad, and check old PC boxes. A downloaded copy is not allowed by the project rules.
- **See:** a disc and a key, or a clear no. With a no, go to "No Windows 98" below.

### 4. Build the Windows 98 disk on a computer (ask which one)
In RetroArch with the DOSBox Pure core, load the Windows 98 disc and choose [**Boot and Install New Operating System**](https://codeberg.org/schelling/dosbox-pure). Pick a 512 MB disk. Then install USM inside it from your disc file.
- **See:** USM starts inside Windows 98. This proves it works, not that the stick is fast enough.

### 5. Put RetroArch on the stick
From `apk-shelf/`:
```bash
./deploy.sh retroarch
```
`./deploy.sh` runs the shelf script. `retroarch` picks the installer with that in its name and installs it over ADB.

Then add the DOSBox Pure core from RetroArch's Online Updater. A [32-bit Android build](https://buildbot.libretro.com/nightly/android/latest/armeabi-v7a/) is listed, dated 12 Dec 2026.
- **See:** RetroArch in the app list, DOSBox Pure in its core list.

### 6. Copy the disk and the disc file across
Whether a disk built on a computer runs unchanged on the stick is unverified.
- **See:** Windows 98 boots on the telly.

### 7. Controls
In the core's Controller Mapper pick **Mouse with Left Analog Stick**. B and A are the two mouse buttons (A and B may be swapped on the Switch Pro pad).
- **See:** the pointer follows the stick.

### 8. Measure, then decide
Turn on the core's performance statistics. Read heat with `adb shell dumpsys thermalservice`.

**Pass mark (change it if you like):** boots in under 2 minutes, a menu click answers in under 2 seconds, one match plays through with sound, a save survives a restart.

If it fails, remove RetroArch:
```bash
adb -s 192.168.0.182:5555 uninstall com.retroarch.ra32
```
`-s` names which device. `uninstall` removes that app. It is one you added, not a system app.
- **See:** RetroArch gone from the app list.

## No Windows 98

One long shot: [HX DOS Extender](https://sourceforge.net/projects/hx-dos/) is free and runs some Windows programs from plain DOS, with no Windows. It would sit on FreeDOS inside the emulator.
Its graphics support is partial, and I found no one running this game, or any similar one cleanly. **I expect it to fail** (confidence in success: low). It is worth one evening on a computer, never on the stick first. Stop at the first error that names a missing Windows function.

## Fallback: stream from the Shard

When the Shard is on, this is the more likely route to work well.
1. Copy the disc file to `C:\Classics\USM9899\disc\` and mount it.
2. Install the game, then run it through DxWnd (**Flip emulation** ticked, Windows XP SP3 compatibility). Details: `shard/CM_EMULATION_MODULE.md`.
3. Add it to Sunshine and pair Moonlight on the stick.
4. In Moonlight, **hold Start** for mouse mode: stick moves, A and B click ([docs](https://github.com/moonlight-stream/moonlight-docs/wiki/Setup-Guide)).

## Honest limits

- **Stick speed is unmeasured.** Everything about it above is an estimate.
- **Stick space is tight** (estimate): RetroArch, a 512 MB Windows disk and the disc file could take 1.5 to 2 GB of the 2.7 GB free.
- **It is a mouse game.** A pad works, slowly. Typing a manager name needs RetroArch's on-screen keyboard (untested).
- **Small text** from a 1998 screen may be hard to read from the sofa.
- **The CD check** should pass with the disc file mounted (one forum report, on Windows, not in DOSBox).
