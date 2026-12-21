#!/bin/zsh
# shard_snoop.sh — autonomous QA snooping via the Shard's vision models
# Run from the Mac. Captures a screenshot from the stick or an emulator,
# sends it to the Shard's Ollama vision API, and writes the critique.
#
# Usage:
#   ./tools/shard_snoop.sh                    # stick (default)
#   ./tools/shard_snoop.sh emulator-5586      # a virtual telly
#   ./tools/shard_snoop.sh --loop 300         # every 5 min on the stick
#
# Output goes to tools/snoop-reports/

set -euo pipefail
cd "$(dirname "$0")/.."

DEVICE="${1:-192.168.0.182:5555}"
LOOP=0
if [[ "${1:-}" == "--loop" ]]; then
    LOOP="${2:-300}"
    DEVICE="${3:-192.168.0.182:5555}"
fi

SHARD="http://192.168.0.86:11434"
MODEL="qwen2.5vl:7b"
OUTDIR="tools/snoop-reports"
mkdir -p "$OUTDIR"

snoop_once() {
    local ts=$(date +%Y%m%d-%H%M%S)
    local shot="$OUTDIR/shot-$ts.png"
    local report="$OUTDIR/report-$ts.md"

    # capture
    if ! adb -s "$DEVICE" exec-out screencap -p > "$shot" 2>/dev/null; then
        echo "[$ts] device $DEVICE not reachable" >> "$OUTDIR/snoop.log"
        return 1
    fi

    local size=$(wc -c < "$shot" | tr -d ' ')
    echo "[$ts] captured $size bytes from $DEVICE" >> "$OUTDIR/snoop.log"

    # ask the Shard — build JSON via python to handle the large base64
    local response=$(python3 -I -c "
import json, sys, base64, urllib.request
img = base64.b64encode(open(sys.argv[1],'rb').read()).decode()
body = json.dumps({
    'model': sys.argv[2],
    'messages': [{'role':'user','content':'You are QA-testing a Fire TV Stick launcher called gra-phene. This is a screenshot of the current screen. Check for: 1) Any text that overlaps or is cut off. 2) Any visual glitches or misalignment. 3) Whether the layout looks balanced at 10-foot viewing distance. 4) The sky/sun/moon - does it look like a Turner painting (warm, atmospheric, not cartoony)? 5) Any text that seems wrong or placeholder. Be specific and brief. If everything looks good, say so.','images':[img]}],
    'stream': False
}).encode()
req = urllib.request.Request(sys.argv[3]+'/api/chat', data=body, headers={'Content-Type':'application/json'})
try:
    resp = urllib.request.urlopen(req, timeout=120)
    print(json.loads(resp.read()).get('message',{}).get('content','(no content)'))
except Exception as e:
    print(f'(error: {e})', file=sys.stderr)
" "$shot" "$MODEL" "$SHARD" 2>>"$OUTDIR/snoop.log")

    if [[ -z "$response" ]]; then
        echo "[$ts] Shard did not respond" >> "$OUTDIR/snoop.log"
        return 1
    fi

    cat > "$report" <<EOF
# Shard QA snoop — $ts
Device: $DEVICE
Model: $MODEL

## Critique
$response
EOF

    echo "[$ts] report written to $report" >> "$OUTDIR/snoop.log"
    echo "Report: $report"

    # keep only last 20 screenshots to save space
    ls -t "$OUTDIR"/shot-*.png 2>/dev/null | tail -n +21 | xargs rm -f 2>/dev/null || true
}

if [[ "$LOOP" -gt 0 ]]; then
    echo "Snooping $DEVICE every ${LOOP}s. Reports in $OUTDIR/. Ctrl-C to stop."
    while true; do
        snoop_once || true
        sleep "$LOOP"
    done
else
    snoop_once
fi
