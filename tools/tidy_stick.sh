#!/bin/bash
# Close background apps on the stick that are not showing or playing, to free memory (Laurie, 18 Dec 2026).
# The stick ignores an app's own request to close others (tested 3 Dec, specs/003), so this runs from the Mac over ADB.
# Dry run by default: prints what it would close. APPLY=1 closes them with `am kill` (only safe-to-kill background
# processes; nothing is uninstalled or switched off, and each app simply starts fresh next time it is opened).
# Never closes: the app in front, anything with a playing media session, gra-phene, the stock home (law 1), persistent
# or system-critical processes. Usage: tools/tidy_stick.sh   or   APPLY=1 tools/tidy_stick.sh
S=${STICK:-192.168.0.182:5555}; A=(adb -s "$S")
free() { "${A[@]}" shell dumpsys meminfo 2>/dev/null | grep -m1 "Free RAM" | sed 's/  */ /g'; }
lru=$("${A[@]}" shell dumpsys activity lru 2>/dev/null)
front=$(echo "$lru" | grep -m1 " TOP " | sed -E 's/.*[0-9]+:([^/:]+).*/\1/')
playing=$("${A[@]}" shell dumpsys media_session 2>/dev/null | awk '/package=/{p=$1; sub("package=","",p)} /state=PlaybackState \{state=3/{print p}' | sort -u)
keep="^(tv\.graphene|com\.amazon\.tv\.launcher|com\.amazon\.firehomestarter|com\.android\.systemui|com\.android\.bluetooth|com\.amazon\.tv\.ime|com\.android\.providers\.media|android|system)$"
echo "in front: $front"; echo "playing:  ${playing:-nothing}"; echo "before:  $(free)"
targets=$(echo "$lru" | grep -E "^ +#.*(cch|svcb|bsvc|cem|CEM)" | grep -vE " (PER|pers) " | sed -E 's/.* [0-9]+:([^/]+)\/.*/\1/; s/:.*//' | sort -u)
n=0
for p in $targets; do
  [[ "$p" == "$front" ]] && continue
  echo "$playing" | grep -qx "$p" && continue
  [[ "$p" =~ $keep ]] && continue
  if [[ "$APPLY" == "1" ]]; then "${A[@]}" shell am kill "$p" >/dev/null 2>&1; echo "closed  $p"; else echo "would close  $p"; fi
  n=$((n+1))
done
[[ "$APPLY" == "1" ]] && { sleep 2; echo "after:   $(free)"; }
echo "$n app(s)"
