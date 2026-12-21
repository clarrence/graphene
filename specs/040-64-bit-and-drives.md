# 040 The 64-bit question, and network drives (14 Dec 2026)

Laurie asked: is there a crack in the 32-bit wall, and can the stick treat a networked drive as its own?

## 64-bit: measured on the stick, 14 Dec 2026, about 12:00 (read-only commands, plus one test file that was deleted)

- The kernel is **64-bit**: `/proc/config.gz` has `CONFIG_ARM64=y` and `CONFIG_COMPAT=y`. `uname -m` says `armv8l`, which is what a 32-bit program sees on a 64-bit kernel.
- Everything above the kernel is 32-bit: `ro.zygote=zygote32`, the ABI list is `armeabi-v7a,armeabi`, and there is no `/system/lib64` and no `linker64`.
- **A 64-bit program runs.** A 158-byte hand-made 64-bit program (seven instructions: print "64bit", exit) was pushed to `/data/local/tmp`, run from the adb shell, printed `64bit`, exit code 0, and was deleted. No exploit: the kernel simply supports it.
- What that means: a **self-contained (static) 64-bit command-line program** can run from the adb shell. Likely, not tested: the same program started by an app from its own library folder.
- What it does not mean: apps stay 32-bit. Android starts every app from the 32-bit "zygote", and there are no 64-bit system libraries for an app to use (no graphics, no sound, no Java). Changing that means replacing system files, which needs root or an unlocked bootloader. The law forbids both.
- Use worth testing later: 64-bit builds of heavy number work (speech-to-text, pitch detection, a model) run as a helper program beside a 32-bit app. 64-bit ARM code is often faster at that kind of maths (theory; unmeasured here).

## Network drives (from general Android knowledge; nothing tested on the stick today)

- The stick cannot attach a network share as a real drive for every app. That is a kernel "mount", which needs root.
- Each app can read a network share itself (Kodi, VLC and X-plore do this with their own SMB code). So a share is per app, not system-wide.
- A USB drive on an OTG cable does appear as real storage (FAT32). Fire OS decides how much of it apps may use. Not tested on this stick.
- For gra-phene and the bookshelf: the app would fetch files from the Mac over the home network itself. Law 4 wants a login on that, and it is a new network request, so it needs Laurie's yes.
