# 013 — the game shelf

Status: **spec + phase 1 built, nothing on the stick yet.** 12 Dec 2026.
Asked for by Laurie: try-before-you-buy games for Dillian and Sam, and a way to keep heavy apps
off a stick that has 2.6 GB left.

> **Read this first: the save is not proved.** The whole idea rests on Android's `-k` flag keeping
> an app's saved data when the app is removed. The flag exists on this stick. **Nobody has watched
> it work here**, and the stick will not let anything read a save to check. So `shelf.sh remove`
> **refuses to run** until `tools/shelf_probe.sh` proves it with a throwaway app. Dillian's
> Minecraft world is not the thing to test a flag on.
>
> **Scope note.** `SCOPE.md` says lightweight, Stremio, Moonlight, and "anything that does not
> serve one of these three is out". A shelf that puts games *on* the stick is arguably none of
> them — it is a fourth thing. **This needs Laurie's yes to widen the scope**, the way amendments
> 39 and 42 widened other rules, or it stays a Mac-side tool that the launcher never knows about.

---

## 1. What Laurie asked for

1. "Is there a system where the heavier apks could live on my server and be redownloaded/installed as needed?"
2. "I fear we will run out of space soon… the same applies for roms of old games."
3. Saves must survive. Dillian's Minecraft world is not a disposable file.

## 2. What is actually true (measured on the stick, 12 Dec 2026)

Every line here was run on the real stick, read-only unless said otherwise. These are not guesses.

| Question | Answer | How it was measured |
|---|---|---|
| Free space | **2.6 GB** of 4.9 GB | `df -h /data /sdcard` |
| Are apps and files on one partition? | **Yes.** `/dev/block/dm-6` and `/dev/fuse`, same 4.9 GB | `df` shows one size for `/data`, `/sdcard` and `Android/obb` |
| Can we install without a temp copy? | **Yes.** `pm install … [-S BYTES] … [PATH\|-]` | `pm help` on the device |
| Can we uninstall but keep saves? | **The flag exists:** `uninstall [-k] [--user USER_ID]` | `pm help` |
| Can the shell write to `Android/obb`? | **No.** `drwxrws--x media_rw:ext_obb_rw`. Refused by `adb shell mkdir` *and* by `adb push` | both tried; both "Permission denied" |
| Can the shell read `Android/data/<pkg>`? | **No.** Permission denied for an installed app | `ls /sdcard/Android/data/com.stremio.one` |
| Can the shell read `/data/data/<pkg>`? | **No** | `ls /data/data/com.stremio.one` |
| Is `run-as` present? | Yes, but it only works for debuggable apps | `/system/bin/run-as` |
| Can the shell grant app-ops? | **Yes**, returns 0 | `appops set tv.graphene REQUEST_INSTALL_PACKAGES default` |
| Is the per-app "install unknown apps" screen reachable? | **Half.** The intent resolves, but to the generic device screen, not the per-app toggle | `cmd package resolve-activity -a android.settings.MANAGE_UNKNOWN_APP_SOURCES` |
| Sideloading switched on? | Yes, `install_non_market_apps = 1` | `settings get secure` |

On the Shard (12 Dec 2026): **682 GB free** on `C:`, Python 3.12 and Node present, no web server
installed. It answers at **192.168.0.86** now, not .85. SSH works with the existing key.

### What those measurements rule out

- **OBB games are out.** Many big Android games ship a `main.*.obb` beside the APK. Nothing without
  root can put one on this stick: both routes into `Android/obb` are refused. A game that needs an
  OBB cannot go on the shelf. It can still be played from the Shard through Moonlight.
- **Backing saves up to the Shard is out.** The shell cannot read either save location. So
  `pm uninstall -k` is the *only* way to keep a save, and we must say so plainly rather than
  promise a backup we cannot take.
- **Silent install from inside the launcher is out** (law 2 forbids the privileges that would allow it).
  Any on-stick install shows a system confirm box. That is phase 2's problem, not phase 1's.

## 3. The shape

Three parts. Only the first two exist today.

```
  the Shard  ──ssh──▶  the Mac  ──adb──▶  the stick
  C:\shelf\            tools/shelf.sh      pm install -S
  apks + shelf.json    the operator        no temp file
```

**The streaming install.** Because `/data` and `/sdcard` are one partition, the ordinary way
(copy the APK across, then install it) needs the game's size *three* times at the peak: the copy,
the installer's own staged copy, and the unpacked app. Streaming removes one of those three: the
APK is piped from the Shard, through the Mac, into `pm install -S <bytes> -`, which reads the app
from standard input, so no copy of our own is ever written down.

> **Correction, and it matters.** An earlier draft of this spec said "nothing is ever written to
> the stick except the installed app". **That was wrong**, and it was an inference dressed up as a
> measurement. Android's installer stages what it is given under `/data/app/vmdl*.tmp` before it
> unpacks it, so a staged copy still exists during the install. Streaming saves one copy, not two.
> **Nobody has measured the real peak on this stick.** `shelf.sh` therefore asks for 2.2× the file
> size plus 300 MB before it starts, which is a guess with a margin, not a number anyone watched.
> Measure it by watching `df /data` during a real install, and replace this paragraph with the number.

### Phase 1 — the Mac drives it (built)

`tools/shelf.sh`, with four verbs:

| Verb | What it does | State |
|---|---|---|
| `list` | what is on the shelf, what is on the stick, how much room is left | works |
| `add <file>` | puts one of her own installers on the shelf | works |
| `install <match>` | streams it from the Shard onto the stick | written, **never yet run against the stick** |
| `remove <match>` | takes it off, asking the system to keep the save | **refuses** until the save is proved |

No launcher change, so nothing is spent from the 42 KB budget. `install` is reversible. `remove`
is **not** reversible for the save: if `-k` does not do what it claims, the data is gone, and that
is exactly why it refuses to run. It also will not touch gra-phene, Stremio or Moonlight, and it
asks before anything happens.

### Phase 2 — the stick asks (not built)

A shelf screen in gra-phene, behind the grown-up code. The launcher reads a catalogue over HTTP
from the Shard and writes a request; something privileged does the install. Two open questions
before this is worth building, both listed in §6.

## 4. Rules this follows

- **Law 3, games she owns.** The shelf holds *her* installers. It is a cupboard, not a shop. It
  does not fetch from anywhere, and `shelf.sh` will not take a URL.
- **Law 4, nothing internet-exposed.** Phase 1 uses SSH between two machines in the house. Phase 2
  would add an HTTP server, and that needs a login before it is written.
- **Law 6, measure.** §2 is measurement. §6 says what is still unmeasured.
- **Law 7, honest.** `remove` says plainly that the save is kept by the system and is not backed up
  anywhere. If the system loses it, it is gone. No pretending otherwise.
- **Amendment 14.** The existing `apk-shelf/` on the Mac "holds apps only, never saved data." The
  Shard shelf follows the same rule for the same reason.

## 5. Try before you buy

Laurie asked whether the 100 modded APKs would work. The answer is in the chat, not here, and it is
no: they are cracked builds from a warez site, which law 3 forbids, and most are PC and console
games with no real Android version. The legitimate route for Sam is **Steam on the Shard** — demos,
or buy and refund inside 14 days and 2 hours — streamed to the sofa by Moonlight. That needs no
shelf at all. The shelf is for apps she owns and wants on the stick itself.

## 6. Not settled (do not claim these work)

1. **Does `pm uninstall -k` really keep a save on Fire OS?** The flag exists. Amazon patches the
   package manager, so "the flag exists" is not "the save comes back". **This must be proved with a
   throwaway app before anyone trusts it with Dillian's world.** Test in `tools/shelf_probe.sh`.
2. **Split APKs.** Three of Laurie's `.apkm` bundles are split sets. Streaming a split set needs
   `install-create` / `install-write -S` / `install-commit` rather than one `pm install`.
   `shelf.sh` handles single APKs today and says so when given a bundle.
3. **Whether the parental PIN interrupts an install.** Unknown. Laurie types the PIN; nobody else.
4. **Phase 2's install route.** Either the launcher asks the Mac, or `appops set … allow` is used to
   let gra-phene install things itself with one confirm box. The app-op is settable (§2), but
   setting it kills and restarts gra-phene, which is worth knowing before using it casually.

## 6b. What QA found, and what is still owed

Three reviewers went at this spec and the tool. They were right about more than they were wrong.
Fixed already: `remove` could uninstall *any* package including Moonlight and gra-phene itself
(it now refuses outright, keeps a denylist, and asks); a quoting fault made a working shelf look
empty (law 7 — a failure must not look like an empty state); `list` only ever showed one line.

**Still owed, in order:**

1. `tools/shelf_probe.sh` — the save test. Nothing else matters until this exists.
2. Measure the real peak space an install takes, and replace the 2.2× guess in §3.
3. Answer the ROMs half of Laurie's question (§1.2), which this spec simply does not address.
4. Say which of these games are playable at all with a remote and a Switch Pro controller.
   Most Android games expect a touchscreen. A game that installs and cannot be played is no use.
5. The shelf on the Shard is one copy on a machine with nine unexplained shutdowns. Not a backup.

## 7. Undo

- `shelf.sh` only installs and uninstalls. To undo an install: `shelf.sh remove <name>`.
- Nothing is written to the Shard except a folder of her own APK files.
- No launcher change, so no APK to roll back.
