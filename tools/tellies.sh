#!/bin/bash
# Three virtual tellies, one per reviewer. Spec: specs/042-three-tellies.md
# Usage: tools/tellies.sh names | up | status | show | down
# lattice (emulator-5584) belongs to everyone: this script only ever looks at it and mirrors it.
# up and down only start and stop nanotube and buckyball. Never point any of this at the stick.

SDK="$HOME/Library/Android/sdk"
HERE="$(cd "$(dirname "$0")" && pwd)"
APK="$HERE/../app/build/gra-phene.apk"
STATE="/Volumes/OWC-SSD/claude dumping/tellies"   # the new AVDs and their pid files live here
PKG=tv.graphene

# One line per telly: code name, AVD name, port. The serial is emulator-<port>.
TELLIES="lattice graphene 5584
nanotube nanotube 5586
buckyball buckyball 5588"
NEW="nanotube buckyball"   # the only ones up and down may touch

serial_of() { echo "$TELLIES" | awk -v n="$1" '$1==n {print "emulator-" $3}'; }
avd_of()    { echo "$TELLIES" | awk -v n="$1" '$1==n {print $2}'; }
port_of()   { echo "$TELLIES" | awk -v n="$1" '$1==n {print $3}'; }
names()     { echo "$TELLIES" | awk '{print $1}'; }

# Is the telly answering adb as a booted device?
booted() { [ "$(adb -s "$1" shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')" = "1" ]; }

# The emulator process for one AVD and port (the qemu process that holds its memory).
qemu_pid() { pgrep -f "qemu-system.*-avd $1 -port $2( |$)" | head -1; }

# A fresh telly lacks what lattice was given by hand on 3 Dec: these three lines make them match.
setup() {
  local s=$1
  adb -s "$s" shell cmd package set-home-activity "$PKG/.MainActivity" >/dev/null   # gra-phene is the home app
  adb -s "$s" shell pm grant "$PKG" android.permission.RECORD_AUDIO 2>/dev/null      # the microphone, as on lattice
  adb -s "$s" shell cmd notification allow_listener "$PKG/$PKG.Ear" 2>/dev/null      # now-playing listener, as on lattice
}

cmd_names() {
  for n in $(names); do echo "$(serial_of "$n")  $n"; done
}

cmd_up() {
  [ -f "$APK" ] || { echo "no APK at $APK: build first"; exit 1; }
  [ -d "$STATE" ] || { echo "the OWC-SSD is not mounted ($STATE missing)"; exit 1; }
  for n in $NEW; do
    local s; s=$(serial_of "$n"); local a; a=$(avd_of "$n"); local p; p=$(port_of "$n")
    if [ -n "$(qemu_pid "$a" "$p")" ]; then echo "$n is already running ($s)"; continue; fi
    if lsof -nP -iTCP:"$p" -sTCP:LISTEN >/dev/null 2>&1; then echo "port $p is in use by something else: $n not started"; continue; fi
    echo "starting $n on $s"
    date +%s > "$STATE/$n.started"
    # -no-snapshot: always a cold boot, nothing saved on the way down, so each start is the same.
    nohup "$SDK/emulator/emulator" -avd "$a" -port "$p" -no-window -no-audio -no-boot-anim -no-snapshot \
      > "$STATE/$n.log" 2>&1 &
  done
  for n in $NEW; do
    local s; s=$(serial_of "$n"); local a; a=$(avd_of "$n"); local p; p=$(port_of "$n")
    # Wait up to five minutes for the boot to finish.
    local t=0
    until booted "$s"; do sleep 3; t=$((t + 3)); [ $t -ge 300 ] && { echo "$n did not boot in 5 minutes; see $STATE/$n.log"; continue 2; }; done
    local started; started=$(cat "$STATE/$n.started" 2>/dev/null || date +%s)
    echo "$n booted in $(( $(date +%s) - started )) s"
    qemu_pid "$a" "$p" > "$STATE/$n.pid"
    adb -s "$s" shell settings put global stay_on_while_plugged_in 7 >/dev/null   # keep the screen awake for mirrors
    adb -s "$s" install -r "$APK" >/dev/null && echo "$n: gra-phene installed"
    setup "$s"
    adb -s "$s" shell input keyevent HOME
    echo "$n: launcher open (pid $(cat "$STATE/$n.pid"))"
  done
}

cmd_status() {
  printf "%-10s %-14s %-8s %-9s %s\n" NAME SERIAL STATE LAUNCHER "RAM (MB)"
  for n in $(names); do
    local s; s=$(serial_of "$n"); local a; a=$(avd_of "$n"); local p; p=$(port_of "$n")
    local pid; pid=$(qemu_pid "$a" "$p")
    local state=stopped launcher=- ram=-
    if [ -n "$pid" ]; then
      state=running
      ram=$(( $(ps -o rss= -p "$pid") / 1024 ))
      if booted "$s"; then
        adb -s "$s" shell pm path "$PKG" >/dev/null 2>&1 && launcher=yes || launcher=no
      else state=booting; fi
    fi
    printf "%-10s %-14s %-8s %-9s %s\n" "$n" "$s" "$state" "$launcher" "$ram"
  done
}

cmd_show() {
  # One window per running telly, 960 x 540, in a grid that fits the main screen (screen width read from Finder, in points).
  local W; W=$(osascript -e 'tell application "Finder" to get item 3 of (get bounds of window of desktop)' 2>/dev/null)
  [ -n "$W" ] || W=1920
  local cols=$(( W / 960 )); [ $cols -lt 1 ] && cols=1
  # Spread the columns so the last one touches the right edge: macOS nudges the first one right past the Dock.
  local step=960; [ $cols -gt 1 ] && step=$(( (W - 960) / (cols - 1) ))
  local i=0
  for n in $(names); do
    local s; s=$(serial_of "$n")
    booted "$s" || { echo "$n is not running: no window"; continue; }
    if pgrep -f "scrcpy.*--window-title $n( |$)" >/dev/null; then echo "$n: window already open"; i=$((i + 1)); continue; fi
    local x=$(( (i % cols) * step )) y=$(( 30 + (i / cols) * 580 ))
    nohup scrcpy -s "$s" --no-audio --max-size 960 --window-title "$n" --window-x $x --window-y $y >/dev/null 2>&1 &
    echo "$n: window at $x,$y"
    i=$((i + 1))
  done
}

cmd_down() {
  for n in $NEW; do
    local f="$STATE/$n.pid"
    local pid; pid=$(cat "$f" 2>/dev/null)
    if [ -z "$pid" ] || ! kill -0 "$pid" 2>/dev/null; then echo "$n: not running (no live pid recorded)"; rm -f "$f"; continue; fi
    # Only stop it if that pid is still this telly's emulator, not a reused number.
    if ! ps -o command= -p "$pid" | grep -q -- "-avd $(avd_of "$n") "; then echo "$n: pid $pid is something else now; left alone"; continue; fi
    kill "$pid" && echo "$n: stopped (pid $pid)"
    rm -f "$f"
  done
}

case "$1" in
  names) cmd_names ;; up) cmd_up ;; status) cmd_status ;; show) cmd_show ;; down) cmd_down ;;
  *) echo "usage: tools/tellies.sh names | up | status | show | down"; exit 1 ;;
esac
