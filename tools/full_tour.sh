#!/bin/bash
# A tour of every screen we know how to reach, a screenshot of each, frame numbers and a crash check (18 Dec 2026).
# Usage: tools/full_tour.sh <out_dir>     Leaves gra-phene on the person picker. Opens Stremio once (and comes home).
A=(adb -s ${STICK:-192.168.0.182:5555}); O=${1:?out dir}; mkdir -p "$O"
shot() { "${A[@]}" exec-out screencap -p > "$O/$1.png"; echo "shot $1  focus: $("${A[@]}" shell dumpsys window | grep -m1 mCurrentFocus | sed 's/.* u0 //; s/}//')"; }
k() { "${A[@]}" shell input keyevent "$@"; }
"${A[@]}" logcat -c -b crash
"${A[@]}" shell am start -n tv.graphene/.MainActivity >/dev/null; sleep 5
"${A[@]}" shell dumpsys gfxinfo tv.graphene reset >/dev/null
shot 01-picker
k 22 22 22; sleep 3; k 23; sleep 3; shot 02-tiles-arriving; sleep 3; shot 03-tiles      # Uncle Lol: the shelf with apps
k 19; sleep 5; shot 04-big-sky
k 22; sleep 3; shot 05-big-sky-later; k 21; sleep 3      # and back to now
k 19 19 19 19; sleep 6; shot 06-friend-door
k 23; sleep 3; shot 07-friend-clue
"${A[@]}" shell am broadcast -a tv.graphene.TELL --es say friend >/dev/null; sleep 4; shot 08-world-arriving; sleep 6; shot 09-world
k 22; sleep 3; shot 10-world-next-city; k 19; sleep 2; shot 11-world-plus-1h
k 4; sleep 4; shot 12-after-back
k 4; sleep 3; k 4; sleep 3; shot 13-home-again
k 23; sleep 2; shot 14-app-crack; sleep 8; shot 15-app-opened
k 3; sleep 6; shot 16-home-button
"${A[@]}" shell dumpsys gfxinfo tv.graphene | grep -E "Total frames|50th per|90th per|99th per" | tee "$O/frames.txt"
"${A[@]}" shell dumpsys meminfo tv.graphene | grep -E "TOTAL PSS|TOTAL:" | head -2 | tee -a "$O/frames.txt"
echo "crashes: $("${A[@]}" logcat -d -b crash | grep -c 'Process: tv.graphene')" | tee -a "$O/frames.txt"
