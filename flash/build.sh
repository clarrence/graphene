#!/bin/bash
# Builds tv.graphene.flash (specs/051-flash-games.md): plain javac + d8 + aapt2, signed with gra-phene's own key.
# The big part, Ruffle's web build (ruffle.js and its .wasm, MIT/Apache, from github.com/ruffle-rs/ruffle releases), stays on
# the OWC drive, not in Dropbox. Without it the app still builds and says, honestly, that the player part is missing.
set -e
export JAVA_HOME="/opt/homebrew/opt/openjdk@17"; export PATH="$JAVA_HOME/bin:$PATH"
SDK="$HOME/Library/Android/sdk"; BT="$SDK/build-tools/35.0.0"; PLATFORM="$SDK/platforms/android-35/android.jar"
RUFFLE="${RUFFLE:-/Volumes/OWC-SSD/_unsorted/claude dumping/ruffle-web}"
cd "$(dirname "$0")"; rm -rf build; mkdir -p build/obj build/dex build/assets
if [ -f "$RUFFLE/ruffle.js" ]; then
    mkdir -p build/assets/ruffle
    # ruffle.js, its licences, and the one .wasm a modern web engine picks (the stick's is Chromium 152). The other, for old
    # engines (wasm_mvp), is left out: 14 MB the stick would never load.
    cp "$RUFFLE"/ruffle.js "$RUFFLE"/LICENSE_* build/assets/ruffle/
    for w in "$RUFFLE"/*.wasm; do case "$w" in *mvp*) ;; *) cp "$w" build/assets/ruffle/ ;; esac; done
    echo "=== Ruffle: $(du -sh build/assets/ruffle | cut -f1) from $RUFFLE"
else
    echo "=== No Ruffle at $RUFFLE: building the shell only (it will say the player part is missing)"
fi
"$BT/aapt2" link -I "$PLATFORM" --no-compile-sdk-metadata --manifest AndroidManifest.xml -A build/assets -o build/unsigned.apk
JOUT=$(javac -nowarn -source 1.8 -target 1.8 -bootclasspath "$PLATFORM" -classpath "$PLATFORM" -d build/obj $(find src -name "*.java") 2>&1) || { echo "$JOUT"; echo "=== javac failed"; exit 1; }
java -cp "$BT/lib/d8.jar" com.android.tools.r8.D8 --release --min-api 28 --lib "$PLATFORM" --output build/dex $(find build/obj -name "*.class")
(cd build/dex && zip -q -9 -j ../unsigned.apk classes.dex)
"$BT/zipalign" -f -p 4 build/unsigned.apk build/aligned.apk
[ -x "$HOME/miniconda3/bin/python3" ] && PATH="$HOME/miniconda3/bin:$PATH"
if python3 -c "import cryptography" 2>/dev/null; then
    python3 ../app/sign_v2.py build/aligned.apk build/gra-phene-flash.apk ../app/graphene-ec.keystore android
else      # as app/build.sh does: the same key, a few KB of padding
    "$BT/apksigner" sign --ks ../app/graphene-ec.keystore --ks-pass pass:android --key-pass pass:android \
        --v1-signing-enabled false --v2-signing-enabled true --v3-signing-enabled false --out build/gra-phene-flash.apk build/aligned.apk
fi
echo "=== Built: $(ls -la build/gra-phene-flash.apk | awk '{print $5" bytes"}')"
"$BT/apksigner" verify --min-sdk-version 28 build/gra-phene-flash.apk && echo "✓ signature valid"
