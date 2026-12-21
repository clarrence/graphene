# 003: Home and Back

*3 Dec 2026. Status: **switched on and working on the stick** since 20:08. Undo below.*

## Back

Back on gra-phene does nothing. There is nothing behind a home screen. Tested on the virtual telly.

## Home

Fire OS 8 always opens its own home screen when Home is pressed. Without root nothing can stop that.
Every hobbyist route does the same thing: a helper notices the stock home and puts the launcher back on top.
Sources read: Home on Fire (GitHub), Launcher Manager (XDA), firetv-launcher (GitHub), and our own archived helper.

Ours is `HomeService`, about 40 lines, inside gra-phene itself. No second app.

- It is told only about windows from the two stock home packages. It cannot read what is on screen.
- It reacts only to the home screen itself. Settings lives in the same package and is left alone.
- **Escape hatch:** three Home presses inside 8 seconds, and it leaves the stock home alone for 30 seconds.
- If the system refuses the launch, it goes quiet for 30 seconds instead of crashing.

### Measured on the stick, 3 Dec 2026, 20:08

1. **No PIN on a Home press.** The helper brings gra-phene's existing screen forward; the parental-controls PIN is not asked. Opening gra-phene from the app list, or over ADB, does ask it.
2. **270 ms** from the stock home starting to gra-phene being asked back (system log timestamps, one press).
3. The stock home is still `HomeActivity_vNext`, so the filter matches.
4. The escape hatch works: the third Home press in a row stays on the stock home.
5. ~~A reinstall with `adb install -r` did **not** switch the helper off on the stick (it did on the virtual telly).~~
   **Wrong, and corrected 12 Dec 2026 by measurement.** A reinstall on the stick at 19:56 **did**
   switch it off: straight afterwards `enabled_accessibility_services` read `null` and
   `accessibility_enabled` read `0`, and no service was bound. Home was dead until it was switched
   back on by hand. The 3 Dec reading was one run and is not safe to rely on.
   **So: every `adb install -r` of gra-phene is followed by the two "Switch on" lines below, then
   by checking a `ServiceRecord` exists.** Install, and you have turned Home off until you do.

Still unknown: what happens if Android kills gra-phene in the background (the helper lives in the same process), and after a restart of the stick.

### Full install ritual (copy-paste as one block)

```bash
adb -s 192.168.0.182:5555 install -r app/build/gra-phene.apk && \
adb -s 192.168.0.182:5555 shell settings put secure enabled_accessibility_services tv.graphene/tv.graphene.HomeService && \
adb -s 192.168.0.182:5555 shell settings put secure accessibility_enabled 1 && \
sleep 2 && \
echo "--- HomeService check ---" && \
adb -s 192.168.0.182:5555 shell dumpsys activity services tv.graphene 2>&1 | grep ServiceRecord && \
echo "--- re-debloat (OTA zombies) ---" && \
for p in com.amazon.alexa.datastore.app com.amazon.alexadirectivebrokerservice com.amazon.alexamediaplayer.runtime.ftv com.amazon.bueller.music com.amazon.cloud9 com.amazon.firebat com.amazon.ale com.amazon.hedwig; do adb -s 192.168.0.182:5555 shell pm disable-user --user 0 "$p" 2>/dev/null; done && \
echo "--- done ---"
```

Run from `001-GrapheneCouch/`. The debloat step re-disables 8 packages that OTAs re-enable
(see `specs/018-respawn-hunt.md`). The 6 PROTECTED packages are omitted since they always fail;
they're DNS-blocked via NextDNS instead.

### Switch on (just the accessibility, if already installed)

```bash
adb -s 192.168.0.182:5555 shell settings put secure enabled_accessibility_services tv.graphene/tv.graphene.HomeService
```

```bash
adb -s 192.168.0.182:5555 shell settings put secure accessibility_enabled 1
```

### Undo (Home is factory again at once)

```bash
adb -s 192.168.0.182:5555 shell settings delete secure enabled_accessibility_services
```

Uninstalling gra-phene also undoes it.

### Known behaviour

- **Every reinstall or force-stop switches it off.** Android clears the setting. Run the two "switch on" lines again after each install. Seen on the virtual telly.
- gra-phene has to stay alive in the background for this to work. That was 8.1 MB on the stick.
- Once you are on the stock home (after the escape hatch), pressing Home again does nothing, because no new window opens. Open gra-phene from the app list.

## The tidy: tried, does not work (3 Dec 2026)

Idea (Laurie): on every Home press, close every app except Stremio, Moonlight, SmartTube and gra-phene.

- **From ADB it works.** `adb shell am kill <package>` on 16 idle packages: nine closed, 89 MB more free memory, still free six minutes later. Four refused ("protected package"). They come back: 15 minutes later 7 of the 9 were running again.
- **From inside gra-phene it does nothing.** Built into `HomeService` with `killBackgroundProcesses` and its permission. On a real Home press, 21:52:54: all nine requests sent in 7 ms, no error, and **no process closed** (no "Killing" line in the log, while the ADB run left one per package). Fire OS accepts the request from an ordinary app and ignores it.
- So it was taken out again. It is in no commit.
- Heat was never shown to change: none of the nine was among the busiest processes.
- What would work: the Mac running `am kill` over ADB. That needs the Mac awake and on the network, so it is not "on every Home press". Not built.

## Which build

Software drawing is the default since 3 Dec 2026 (constitution rule 9). `HARD=1 ./build.sh` makes the graphics-chip build.
Read the draw time with `adb shell dumpsys activity tv.graphene | grep "graphene draws"`.
