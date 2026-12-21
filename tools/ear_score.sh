#!/bin/zsh
# Scores the stick's own ear (tv.graphene.ear) on the test recordings (specs/051). Test voices only, never anyone's real voice.
# Prints, for each recording: what the stick heard, and what gra-phene would do with it ("-> Mac" when the stick was unsure).
D=${D:-192.168.0.182:5555}; V="/Volumes/OWC-SSD/claude dumping/vosk-2026-12-16/wav"
cd "$(dirname "$0")"
for f in "$V"/*.raw; do
  base64 -i "$f" | tr -d '\n' > /private/tmp/ear_score.b64; adb -s $D push /private/tmp/ear_score.b64 /data/local/tmp/e.b64 >/dev/null
  t0=$(perl -MTime::HiRes=time -e 'printf "%.2f", time')
  w=$(adb -s $D shell "am broadcast -a tv.graphene.TELL --es echo64 \$(cat /data/local/tmp/e.b64)" | sed -n 's/.*data="\(.*\)".*/\1/p')
  t1=$(perl -MTime::HiRes=time -e 'printf "%.2f", time')
  n=${f:t:r}
  if [[ -z "$w" || "$w" == *"[unk]"* || "$w" == null ]]; then m="-> Mac"; else m=$(print -r -- "$w" | ./voice_test.sh 2>/dev/null | sed 's/.*->  //'); fi
  printf "%-42s %5.2fs  %-34s %s\n" "$n" $((t1-t0)) "\"$w\"" "$m"
done
adb -s $D shell rm -f /data/local/tmp/e.b64; rm -f /private/tmp/ear_score.b64
