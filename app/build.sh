#!/usr/bin/env bash
# Build gra-phene.apk with just aapt2 + javac + R8 + zipalign, signed by sign_v2.py, checked by apksigner.
# No Gradle, no Android Studio. Produces build/gra-phene.apk.
set -euo pipefail

export JAVA_HOME="/opt/homebrew/opt/openjdk@17"
export PATH="$JAVA_HOME/bin:$PATH"
ANDROID_HOME="$HOME/Library/Android/sdk"
BUILD_TOOLS="$ANDROID_HOME/build-tools/35.0.0"
PLATFORM="$ANDROID_HOME/platforms/android-35/android.jar"

JAVAC="$JAVA_HOME/bin/javac"
KEYTOOL="$JAVA_HOME/bin/keytool"
AAPT2="$BUILD_TOOLS/aapt2"
D8="$BUILD_TOOLS/d8"
ZIPALIGN="$BUILD_TOOLS/zipalign"
APKSIGNER="$BUILD_TOOLS/apksigner"

cd "$(dirname "$0")"
rm -rf build
mkdir -p build/res-compiled build/obj build/dex

echo "[1/6] Compile resources"
"$AAPT2" compile --dir res -o build/res-compiled

# Default since 15 Dec 2026: the graphics chip draws. Measured on the stick, the same keys both ways: about 7 pictures a second with
# the processor while the light moves, 37 with the chip. SOFT=1 ./build.sh builds the processor version to compare.
cp AndroidManifest.xml build/AndroidManifest.xml
if [ "${SOFT:-0}" = 1 ]; then sed -i '' 's/hardwareAccelerated="true"/hardwareAccelerated="false"/' build/AndroidManifest.xml; fi
echo "[2/6] Link resources into unsigned APK"
"$AAPT2" link \
    -I "$PLATFORM" \
    --no-compile-sdk-metadata \
    --manifest build/AndroidManifest.xml \
    -o build/unsigned.apk \
    --java build/gen \
    build/res-compiled/*.flat

echo "[3/6] javac → .class"
rm -rf build/obj build/dex build/src && mkdir -p build/obj build/dex
# SUGGEST=1 ./build.sh builds the version with the suggestions list switched on (about 4 KB bigger).
cp -R src build/src
if [ "${SUGGEST:-0}" = 1 ]; then
    sed -i '' 's/SUGGEST = false;/SUGGEST = true;/' build/src/tv/graphene/Apps.java
fi
# FAKE=1 ./build.sh pretends it is cloudy, raining and blowing hard from the west, to see the weather move on a dry day.
if [ "${FAKE:-0}" = 1 ]; then
    sed -i '' 's|/\*FAKE\*/|cloud = 0.8f; rainMm = 1.5f; wind = 30f; windDir = 250f;|' build/src/tv/graphene/Weather.java
    sed -i '' 's|/\*FAKE2\*/|spills = 2;|' build/src/tv/graphene/Weather.java
    echo "      FAKE weather: this build must not go on the stick"
fi
# FAKE=moon ./build.sh pretends it is a clear night with a full moon.
if [ "${FAKE:-0}" = moon ]; then
    sed -i '' 's|/\*FAKEMOON\*/|moonLit = 1f; sunHeight = -20f;|' build/src/tv/graphene/Sky.java
    sed -i '' 's|/\*FAKE\*/|cloud = 0f; rainMm = 0f; snow = 0f;|' build/src/tv/graphene/Weather.java
    echo "      FAKE moon: this build must not go on the stick"
fi
# FAKENOW=<milliseconds since 1970> ./build.sh freezes the sky and clock at that moment, to see another time of day or year.
if [ -n "${FAKENOW:-}" ]; then
    sed -i '' "s|long now = System.currentTimeMillis();|long now = ${FAKENOW}L;|" build/src/tv/graphene/GridView.java
    echo "      FAKE time: this build must not go on the stick"
fi
# FAKEMUSIC=1 ./build.sh pretends music is playing, to see the playing effect on the virtual telly.
if [ -n "${FAKEMUSIC:-}" ]; then
    sed -i '' "s|FAKE_MUSIC = false;|FAKE_MUSIC = true;|" build/src/tv/graphene/GridView.java
    echo "      FAKE music: this build must not go on the stick"
fi
{ grep -c 'SUGGEST = true;' build/src/tv/graphene/Apps.java || true; } | sed 's/^/      suggestions switched on: /'
# Our code never reads R.java, so it is not compiled in.
find build/src -name "*.java" > build/sources.txt
"$JAVAC" -g:none -source 1.8 -target 1.8 \
    -bootclasspath "$PLATFORM" \
    -classpath "$PLATFORM" \
    -d build/obj \
    @build/sources.txt

echo "[4/6] R8 → classes.dex (shrinks and renames; rules in proguard.txt)"
"$(dirname "$JAVAC")/java" -cp "$BUILD_TOOLS/lib/d8.jar" com.android.tools.r8.R8 --release --min-api 28 --lib "$PLATFORM" --pg-conf proguard.txt --output build/dex $(find build/obj -name "*.class")

echo "[5/6] Add classes.dex into APK + zipalign"
(cd build/dex && zip -9 -j ../unsigned.apk classes.dex) > /dev/null
"$ZIPALIGN" -f -p 4 build/unsigned.apk build/aligned.apk

echo "[6/6] Generate debug keystore (if missing) and sign"
if [ ! -f graphene-ec.keystore ]; then
    "$KEYTOOL" -genkeypair -v \
        -keystore graphene-ec.keystore \
        -alias android \
        -keyalg EC -groupname secp256r1 -validity 10000 \
        -storepass android -keypass android \
        -dname "CN=gra-phene debug" \
        -noprompt
fi
# Our own signer writes the same v2 signature without apksigner's 3,515 bytes of page padding.
# If Python's cryptography module is missing, fall back to apksigner (bigger file, same signature scheme).
# A fresh shell may not have miniconda on its PATH (seen after a reboot, 13 Dec 2026): look there too.
[ -x "$HOME/miniconda3/bin/python3" ] && PATH="$HOME/miniconda3/bin:$PATH"
if python3 -c "import cryptography" 2>/dev/null; then
    python3 sign_v2.py build/aligned.apk build/gra-phene.apk graphene-ec.keystore android
else
    echo "      python cryptography not found: signing with apksigner (padded)"
    "$APKSIGNER" sign \
        --ks graphene-ec.keystore \
        --ks-pass pass:android --key-pass pass:android \
        --v1-signing-enabled false --v2-signing-enabled true --v3-signing-enabled false \
        --out build/gra-phene.apk \
        build/aligned.apk
fi

echo
echo "=== Built: $(ls -la build/gra-phene.apk | awk '{print $5" bytes — "$NF}')"
"$APKSIGNER" verify --min-sdk-version 28 build/gra-phene.apk && echo "✓ signature valid (checked by Google's apksigner)"
