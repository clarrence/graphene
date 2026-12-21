#!/bin/bash
# Builds tv.graphene.ear (specs/051-voice-helper.md): plain javac + d8 + aapt2, signed with gra-phene's own key so that
# only gra-phene may use it. The big parts (the 68 MB model and the two native libraries, all from Maven Central and
# alphacephei.com, checksums checked 16 Dec 2026) stay on the OWC drive, not in Dropbox.
set -e
export JAVA_HOME="/opt/homebrew/opt/openjdk@17"; export PATH="$JAVA_HOME/bin:$PATH"
SDK="$HOME/Library/Android/sdk"; BT="$SDK/build-tools/35.0.0"; PLATFORM="$SDK/platforms/android-35/android.jar"
BIG="/Volumes/OWC-SSD/claude dumping/vosk-2026-12-16"
JARS="$BIG/x/vosk/classes.jar:$BIG/x/jna/classes.jar"
cd "$(dirname "$0")"; rm -rf build; mkdir -p build/obj build/dex build/assets build/lib/armeabi-v7a
cp -R "$BIG/run/vosk-model-small-en-us-0.15" build/assets/
cp "$BIG/x/vosk/jni/armeabi-v7a/libvosk.so" "$BIG/x/jna/jni/armeabi-v7a/libjnidispatch.so" build/lib/armeabi-v7a/
# Whisper tiny (specs/056): the model from huggingface.co/ggerganov/whisper.cpp and our own bridge, built by jni/build_whisper.sh.
WH="/Volumes/OWC-SSD/claude dumping/whisper-stick"
cp "$WH/model/ggml-tiny-q5_1.bin" build/assets/
cp "$WH/jni-out/libwhisperjni.so" build/lib/armeabi-v7a/
"$BT/aapt2" link -I "$PLATFORM" --no-compile-sdk-metadata --manifest AndroidManifest.xml -A build/assets -o build/unsigned.apk
# A compile error must stop the build (18 Dec 2026: an error was hidden here and the app shipped without its service class).
JOUT=$(javac -nowarn -source 1.8 -target 1.8 -bootclasspath "$PLATFORM" -classpath "$PLATFORM:$JARS" -d build/obj $(find src -name "*.java") 2>&1) || { echo "$JOUT"; echo "=== javac failed"; exit 1; }
java -cp "$BT/lib/d8.jar" com.android.tools.r8.D8 --release --min-api 28 --lib "$PLATFORM" --output build/dex $(find build/obj -name "*.class") "$BIG/x/vosk/classes.jar" "$BIG/x/jna/classes.jar" 2>&1 | grep -iv "warning" || true
(cd build/dex && zip -q -9 -j ../unsigned.apk classes.dex)
(cd build && zip -q -0 -r unsigned.apk lib)
"$BT/zipalign" -f -p 4 build/unsigned.apk build/aligned.apk
[ -x "$HOME/miniconda3/bin/python3" ] && PATH="$HOME/miniconda3/bin:$PATH"
python3 ../app/sign_v2.py build/aligned.apk build/gra-phene-ear.apk ../app/graphene-ec.keystore android
echo "=== Built: $(ls -la build/gra-phene-ear.apk | awk '{print $5" bytes"}')"
"$BT/apksigner" verify --min-sdk-version 28 build/gra-phene-ear.apk && echo "✓ signature valid"
