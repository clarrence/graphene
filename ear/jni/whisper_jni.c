// The ear's bridge to whisper.cpp (specs/056). Three calls: open a model, hear one short clip, close.
// Settings measured on the stick, 18 Dec 2026: English, one guess, no fallback, no carried context, a 256 window (~5 s).
#include <jni.h>
#include <string.h>
#include <stdlib.h>
#include "whisper.h"

JNIEXPORT jlong JNICALL Java_tv_graphene_ear_Whisper_open(JNIEnv *e, jclass c, jstring path) {
    const char *p = (*e)->GetStringUTFChars(e, path, NULL);
    struct whisper_context_params cp = whisper_context_default_params();
    cp.use_gpu = false;
    struct whisper_context *ctx = whisper_init_from_file_with_params(p, cp);
    (*e)->ReleaseStringUTFChars(e, path, p);
    return (jlong) (intptr_t) ctx;
}

JNIEXPORT jstring JNICALL Java_tv_graphene_ear_Whisper_hear(JNIEnv *e, jclass c, jlong h, jfloatArray pcm, jstring prompt) {
    struct whisper_context *ctx = (struct whisper_context *) (intptr_t) h;
    if (!ctx) return (*e)->NewStringUTF(e, "");
    jsize n = (*e)->GetArrayLength(e, pcm);
    jfloat *s = (*e)->GetFloatArrayElements(e, pcm, NULL);
    const char *pr = prompt ? (*e)->GetStringUTFChars(e, prompt, NULL) : NULL;
    struct whisper_full_params w = whisper_full_default_params(WHISPER_SAMPLING_GREEDY);
    w.n_threads = 4; w.language = "en"; w.translate = false; w.no_context = true; w.single_segment = true;
    w.print_progress = false; w.print_realtime = false; w.print_timestamps = false; w.print_special = false;
    w.temperature_inc = 0.0f;             // no fallback: one pass only
    w.greedy.best_of = 1;
    w.audio_ctx = n > 16000 * 5 ? 0 : 256; // a 256 window covers about 5 s; longer clips get the full window
    w.max_tokens = 48;
    w.initial_prompt = pr;
    int ok = whisper_full(ctx, w, s, n);
    (*e)->ReleaseFloatArrayElements(e, pcm, s, JNI_ABORT);
    char out[1024]; out[0] = 0;
    if (ok == 0) {
        int segs = whisper_full_n_segments(ctx);
        for (int i = 0; i < segs; i++) {
            const char *t = whisper_full_get_segment_text(ctx, i);
            if (strlen(out) + strlen(t) < sizeof(out) - 1) strcat(out, t);
        }
    }
    if (pr) (*e)->ReleaseStringUTFChars(e, prompt, pr);
    return (*e)->NewStringUTF(e, out);
}

JNIEXPORT void JNICALL Java_tv_graphene_ear_Whisper_close(JNIEnv *e, jclass c, jlong h) {
    if (h) whisper_free((struct whisper_context *) (intptr_t) h);
}
