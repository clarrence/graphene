#!/bin/zsh
# A live bar for a file being copied to the stick. Usage: tools/push_progress.sh "<file on the Mac>" "<folder on the stick>"
# Reads the size on the stick every 10 s; Ctrl-C to stop watching (the copy carries on).
SRC="$1"; DST="$2/${1:t}"; S=192.168.0.182:5555
total=$(stat -f %z "$SRC"); t0=$(date +%s)
last=$(adb -s $S shell stat -c %s "\"$DST\"" 2>/dev/null | tr -d '\r'); last=${last:-0}; sleep 10
while true; do
  now=$(adb -s $S shell stat -c %s "\"$DST\"" 2>/dev/null | tr -d '\r'); now=${now:-0}
  pct=$(( now * 100 / total )); fill=$(( pct / 2 ))
  bar=$(printf '%*s' $fill '' | tr ' ' '#')$(printf '%*s' $(( 50 - fill )) '' | tr ' ' '.')
  el=$(( $(date +%s) - t0 )); rate=$(( el > 0 ? (now - last) / 10 : 0 ))
  left=$(( rate > 0 ? (total - now) / rate / 60 : -1 ))
  printf '\r[%s] %3d%%  %d of %d MB  %s   ' "$bar" $pct $(( now / 1048576 )) $(( total / 1048576 )) \
    "$( (( left >= 0 )) && echo "about $left min left" || echo "measuring...")"
  (( now >= total )) && { echo "\nDone: on the stick."; break; }
  last=$now; sleep 10
done
