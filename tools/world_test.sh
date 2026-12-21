#!/bin/bash
# Install the build, choose the first person, open the big sky, open the friend scene, say "friend", record.
# Usage: tools/world_test.sh <out.mp4> <seconds> [extra shell keys run after the word, e.g. "sleep 10; input keyevent 19"]
A=(adb -s ${STICK:-192.168.0.182:5555}); OUT=$1; T=${2:-20}; EXTRA=${3:-true}
"${A[@]}" install -r app/build/gra-phene.apk | tail -1
"${A[@]}" shell settings put secure enabled_accessibility_services tv.graphene/tv.graphene.HomeService
"${A[@]}" shell settings put secure accessibility_enabled 1
"${A[@]}" shell am start -n tv.graphene/.MainActivity >/dev/null; sleep 7      # opened directly: Home pressed three times in a row goes to the stock home (amendment 18)
"${A[@]}" shell dumpsys window | grep -q "mCurrentFocus.*tv.graphene" || { echo "gra-phene not in front"; exit 1; }
"${A[@]}" shell input keyevent 23; sleep 6
"${A[@]}" shell input keyevent 19; sleep 5
[ -z "$PLAIN" ] && { "${A[@]}" shell input keyevent 19 19 19 19; sleep 6; }
"${A[@]}" shell dumpsys gfxinfo tv.graphene reset >/dev/null
"${A[@]}" shell "screenrecord --time-limit $T --bit-rate 8000000 /data/local/tmp/wt.mp4 & sleep 1; ${SAY:-am broadcast -a tv.graphene.TELL --es say friend >/dev/null}; $EXTRA; wait"
"${A[@]}" shell dumpsys gfxinfo tv.graphene | grep -E "Total frames|50th per|90th per|99th per"
"${A[@]}" pull /data/local/tmp/wt.mp4 "$OUT" >/dev/null
