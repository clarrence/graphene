#!/bin/zsh
# Runs the local celestial/flight checks, then the launcher's Voice.java parser.
#   echo "watch paddington" | tools/voice_test.sh        or with no input: the standard list, checked
set -eu
cd "${0:h}/../app"; O=$(mktemp -d)
trap 'rm -rf "$O"' EXIT
export ANDROID_HOME="$HOME/Library/Android/sdk"; J="/opt/homebrew/opt/openjdk@17"      # as in build.sh
find src -name '*.java' -print > "$O/sources.txt"
printf '%s\n' ../tools/CelestialTest.java ../tools/CometTest.java ../tools/BeadsTest.java ../tools/ScoutsTest.java ../tools/LeapTest.java ../tools/StarflightTest.java ../tools/SeriesTest.java ../tools/SkyNamesTest.java ../tools/CardPlaceTest.java ../tools/IceUnlockTest.java ../tools/CloudLayerTest.java >> "$O/sources.txt"
"$J/bin/javac" -nowarn -encoding UTF-8 -cp "$ANDROID_HOME/platforms/android-35/android.jar" -d "$O" @"$O/sources.txt"
"$J/bin/java" -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp "$O:$ANDROID_HOME/platforms/android-35/android.jar" tv.graphene.CelestialTest
"$J/bin/java" -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp "$O:$ANDROID_HOME/platforms/android-35/android.jar" tv.graphene.CometTest
"$J/bin/java" -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp "$O:$ANDROID_HOME/platforms/android-35/android.jar" tv.graphene.BeadsTest
"$J/bin/java" -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp "$O:$ANDROID_HOME/platforms/android-35/android.jar" tv.graphene.ScoutsTest
"$J/bin/java" -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp "$O:$ANDROID_HOME/platforms/android-35/android.jar" tv.graphene.LeapTest
"$J/bin/java" -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp "$O:$ANDROID_HOME/platforms/android-35/android.jar" tv.graphene.StarflightTest
"$J/bin/java" -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp "$O:$ANDROID_HOME/platforms/android-35/android.jar" tv.graphene.SeriesTest
"$J/bin/java" -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp "$O:$ANDROID_HOME/platforms/android-35/android.jar" tv.graphene.SkyNamesTest
"$J/bin/java" -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp "$O:$ANDROID_HOME/platforms/android-35/android.jar" tv.graphene.CardPlaceTest
"$J/bin/java" -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp "$O:$ANDROID_HOME/platforms/android-35/android.jar" tv.graphene.IceUnlockTest
"$J/bin/java" -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp "$O:$ANDROID_HOME/platforms/android-35/android.jar" tv.graphene.CloudLayerTest
"$J/bin/java" -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp "$O:$ANDROID_HOME/platforms/android-35/android.jar" tv.graphene.Voice
