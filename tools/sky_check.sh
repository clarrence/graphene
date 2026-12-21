#!/usr/bin/env bash
# Compile Sky.java with its checker and run it on the Mac. Nothing here goes into the app.
cd "$(dirname "$0")"; J=/opt/homebrew/opt/openjdk@17/bin; d=$(mktemp -d)
"$J/javac" -d "$d" ../app/src/tv/graphene/Sky.java SkyCheck.java && "$J/java" -cp "$d" tv.graphene.SkyCheck; r=$?; rm -rf "$d"; exit $r
