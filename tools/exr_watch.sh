#!/bin/zsh
# Watch ~/Downloads for new .exr files (Laurie, 14 Dec 2026: "Watch this folder for more EXRs. You will store
# them. You will study them." then "you move them to graphene pls"). Each finished file is MOVED into the graphene
# folder's exr-skies (size checked by mv's own copy), measured with tools/exr_study.py, and given a small preview.
# Stops soon after the first new batch (so whoever started it hears), or after HOURS (default 6).
S="/Volumes/WorkDrive-2TB/Dropbox/WORK/2026-GrapheneCouch/exr-skies"; T="$(cd "$(dirname "$0")" && pwd)/exr_study.py"
mkdir -p "$S/previews"; end=$(( $(date +%s) + ${HOURS:-6} * 3600 )); got=0
while [ $(date +%s) -lt $end ]; do
  for f in ~/Downloads/*.exr(N); do
    b=$(basename "$f"); [ -e "$S/$b" ] && continue                                   # same name already kept: leave it be
    a=$(stat -f %z "$f"); sleep 5; [ "$a" = "$(stat -f %z "$f")" ] || continue      # still arriving
    mv -n "$f" "$S/$b" || continue
    k=${b%.exr}; [[ $k == ????????-????-????-????-???????????? ]] && k=${k[1,8]}     # old long codes: 8 letters; named skies: the whole name
    ~/miniconda3/bin/python3 -I "$T" "$S/$b" "$S/previews/$k.ppm" | tee -a "$S/study.jsonl"
    magick "$S/previews/$k.ppm" "$S/previews/$k.jpg" && rm "$S/previews/$k.ppm"
    got=$((got + 1))
  done
  [ $got -gt 0 ] && { sleep 45; [ -z "$(ls ~/Downloads/*.exr(N))" ] && break; }
  sleep 20
done
echo "new: $got; kept: $(ls "$S"/*.exr | wc -l)"
