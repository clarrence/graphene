package tv.graphene.ear;

/** whisper.cpp through libwhisperjni.so (ear/jni/whisper_jni.c, specs/056). One model, one clip at a time, on the ear's own thread. */
final class Whisper {
    static { System.loadLibrary("whisperjni"); }
    static native long open(String modelPath);
    static native String hear(long ctx, float[] pcm, String prompt);
    static native void close(long ctx);
}
