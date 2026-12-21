#!/usr/bin/env bash
# After idle life ends (3 minutes after the last key) the launcher must draw nothing, except the clock once a minute.
# Usage: tools/still_check.sh [device]   Leaves the launcher alone for 200 s, then counts drawings over 50 s.
DEV="${1:-emulator-5584}"; n() { adb -s "$DEV" shell dumpsys activity tv.graphene | grep -o "graphene draws=[0-9]*" | cut -d= -f2; }
sleep 200; a=$(n); sleep 50; b=$(n); echo "drawings in 50 s after idle life ended: $((b - a)) (0 or 1 is right)"
