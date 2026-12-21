#!/bin/bash
# Builds libwhisperjni.so for the stick (armeabi-v7a) from whisper.cpp v1.9.6 and whisper_jni.c (specs/056).
# Needs the Android NDK r27c in ~/Library/Android/sdk/ndk/android-ndk-r27c. Output goes to the OWC drive, read by ../build.sh.
set -e
W="/Volumes/OWC-SSD/claude dumping/whisper-stick/whisper.cpp"; NDK=~/Library/Android/sdk/ndk/android-ndk-r27c
TC=$NDK/toolchains/llvm/prebuilt/darwin-x86_64/bin; HERE="$(cd "$(dirname "$0")" && pwd)"
cmake -S "$W" -B "$W/build-lib" -DCMAKE_TOOLCHAIN_FILE=$NDK/build/cmake/android.toolchain.cmake -DANDROID_ABI=armeabi-v7a \
  -DANDROID_ARM_NEON=ON -DANDROID_PLATFORM=android-28 -DANDROID_STL=c++_static -DCMAKE_BUILD_TYPE=Release \
  -DCMAKE_POSITION_INDEPENDENT_CODE=ON -DBUILD_SHARED_LIBS=OFF -DGGML_OPENMP=OFF -DWHISPER_BUILD_TESTS=OFF -DWHISPER_BUILD_EXAMPLES=OFF >/dev/null
cmake --build "$W/build-lib" -j 10 >/dev/null
mkdir -p "$W/../jni-out"
$TC/armv7a-linux-androideabi28-clang++ -shared -fPIC -O2 -o "$W/../jni-out/libwhisperjni.so" -x c "$HERE/whisper_jni.c" -x none \
  -I "$W/include" -I "$W/ggml/include" "$W/build-lib/src/libwhisper.a" "$W/build-lib/ggml/src/libggml.a" \
  "$W/build-lib/ggml/src/libggml-cpu.a" "$W/build-lib/ggml/src/libggml-base.a" -static-libstdc++ -llog -lm \
  -Wl,--gc-sections -Wl,--exclude-libs,ALL
$TC/llvm-strip "$W/../jni-out/libwhisperjni.so"
ls -l "$W/../jni-out/libwhisperjni.so"
