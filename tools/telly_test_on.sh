#!/usr/bin/env bash
# Counts the launcher's drawings on the virtual telly for each thing a person can do, and says PASS or FAIL.
# Usage: tools/telly_test_on.sh <serial> [--no-install]    Never point this at the stick: it presses keys and opens screens.
# First draft by qwen3:14b on the Shard (job 034): the list of steps survived; it pressed no keys, so that was added.
cd "$(dirname "$0")"
# Copy of telly_test.sh with the telly as an argument (spec 042). Names and serials: tools/tellies.sh names
SERIAL=${1:?usage: tools/telly_test_on.sh <serial> [--no-install]}; shift
case "$SERIAL" in emulator-*) ;; *) echo "only virtual tellies (emulator-NNNN), never the stick"; exit 1 ;; esac
e() { adb -s "$SERIAL" "$@"; }
draws() { e shell dumpsys activity tv.graphene | grep -o "draws=[0-9]*" | cut -d= -f2; }
pass=0; fail=0
# step NAME KEY(or -) LOW HIGH WAIT_SECONDS
step() {
  local before after n; before=$(draws)
  [ "$2" != - ] && e shell input keyevent "$2"
  sleep "$5"; after=$(draws); n=$((after - before))
  if [ "$n" -ge "$3" ] && [ "$n" -le "$4" ]; then echo "PASS $1: $n drawings ($3 to $4)"; pass=$((pass + 1))
  else echo "FAIL $1: $n drawings ($3 to $4)"; fail=$((fail + 1)); fi
}
[ "$1" != --no-install ] && e install -r ../app/build/gra-phene.apk >/dev/null
e logcat -c; e shell am force-stop tv.graphene; e shell input keyevent HOME; sleep 18      # the 15 s flash of brilliance on coming back has to end first (15 Dec 2026)
# Idle life (14 Dec 2026): on the people screen one character blinks every 4 to 8 s for 3 minutes after a key,
# so "rest" there allows up to four blinks of six drawings. True stillness is checked by tools/still_check.sh.
step "at rest, 20 s"            -            0 26 20
step "move right"               DPAD_RIGHT   14 110 1.5   # the blink, the colour passing along (260 ms), and the shape waking (620 ms; 14 Dec 2026)
step "move right"               DPAD_RIGHT   14 110 1.5   # the blink, the colour passing along (260 ms), and the shape waking (620 ms; 14 Dec 2026)
step "move right"               DPAD_RIGHT   14 110 1.5   # the blink, the colour passing along (260 ms), and the shape waking (620 ms; 14 Dec 2026)
step "wall on the right"        DPAD_RIGHT   4 7 1.5
step "Back with nothing behind" BACK         5 8 1.5
step "pick a person (the hop)"  DPAD_CENTER  14 200 3.0   # the hop, then the 1500 ms opening (was 1150 and 90 until 14 Dec 2026: the arrival was slowed)
step "move on the shelf"        DPAD_RIGHT   10 75 1.5   # the ring (260 ms) and the tile tipping (900 ms), 15 Dec 2026
step "Back to the people"       BACK         1 50 1.5   # the 560 ms wipe back out
step "at rest again, 20 s"      -            0 26 20
crash=$(e logcat -d | grep -c "FATAL EXCEPTION.*\|Process: tv.graphene")
[ "$crash" -gt 0 ] && { echo "FAIL the launcher crashed ($crash log lines)"; fail=$((fail + 1)); }
echo "$pass passed, $fail failed"; [ "$fail" -eq 0 ]
