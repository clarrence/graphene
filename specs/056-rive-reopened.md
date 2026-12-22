# 056 Rive reopened (21 Dec 2026)

Laurie asked: Rive for the UI, "and maybe even Rive for the experimental GPU on a small space". Web reading only; nothing downloaded, nothing built, nothing on the stick. Pages read 21 Dec 2026 by two helper agents; most Rive docs pages carry no date, so the dates below are release or issue dates. **Stated** = a page says it. **Inferred** = our reading. **Not found** = looked, nothing.

## Recommendation

**A small boxed experiment, in a separate throwaway helper app, never in the launcher.** The launcher stays as it is. Expect it to fail on weight; run it only because it is cheap and it is the one way to learn how Rive behaves on this Mali chip. It needs Laurie's yes for the downloads (runtime, Kotlin, build tools) first.

## What the facts say

| Question | Finding | Source, date | Status |
|---|---|---|---|
| Current runtime | rive-android 11.17.2 | GitHub releases, 5 Dec 2026 | Stated |
| Size | AAR 14,026,408 bytes, all four ABIs. Per-ABI sizes not published. A Wikimedia test measured about 12.3 MB of native libraries over four ABIs. Our 7 Dec note: 2.32 MB for armeabi-v7a | Maven Central 5 Dec 2026; Wikimedia Phabricator T433250 | AAR stated; v7a share inferred |
| Android version | minSdk 21 (the stick is Android 11, fine) | rive-android README | Stated |
| Renderer | Rive renderer only. The Canvas and Skia renderers were removed in v10. OpenGL by default; Vulkan optional, from API 29 | Rive docs, choose-a-renderer | Stated |
| Minimum GLES | Not stated. Needs 3.0 or later (inferred). The stick has 3.2 | | Not found |
| Mali chips | Open reports: crash on Mali GPUs (#414, Sep 2025), SIGSEGV in Mali shader linking (#488, 23 Nov 2026). A Mali mutex bug (#471) was closed 22 Oct 2026. "Crashes on low-end devices" (#427) closed Mar 2026. The stick's GPU is Mali-class | GitHub issues | Stated; relevance inferred |
| Dependencies | Kotlin stdlib, androidx core-ktx, customview, lifecycle, startup, Compose runtime and UI, Volley, ReLinker | 11.17.2 POM, 5 Dec 2026 | Stated |
| Licence | MIT, runtime and renderer (open source). Editor is free with 3 files; paid plans for export options | rive.app/pricing; runtime README | Stated; check pricing before relying on it |
| Memory | No published figure | | Not found |
| Idle cost | Rive says most runtimes pause until the next transition, so an idle graphic uses almost no CPU or GPU. The host still has to stop its own loop | Rive best-practices doc | Stated; host side inferred |
| Small region of an existing Canvas | Not supported (inferred from the Canvas renderer's removal). It draws on its own GPU surface. The "GPU Canvas" mode is experimental; first draw about 0.8 s (#485) and GPU memory not freed (#484), both open in Nov 2026 | GitHub, Rive docs | Mostly inferred |
| Fire TV evidence | None found. "Runs on modest GPUs" is Rive's marketing | rive.app/renderer | Not found |

## What it would cost at rest

Rive's runtime is meant to stop on its own. But gra-phene draws with the processor only (amendment 18) and has about 4 ms a frame at 0 frames at rest. Rive would add a GL context, a second surface, Kotlin, AndroidX and Compose, in a 32-bit process on a stick with about 700 MB free. The code chat's own QA (qa-fleet fault 1) found the launcher already draws at rest when it should not; a second renderer would double that problem to chase. **Unmeasured:** every number about the stick.

## What Rive gives that hand-drawn Canvas does not

- **State machines and listeners** drawn in an editor, not written in Java.
- **Data binding and scripting (Luau)**: the code only sets values; the motion lives in the file.
- **A designer's own file**: Laurie could change a blink without touching Java.
- **Not given:** After Effects import. Rive has no AE exporter; Lottie import is Enterprise-only, partial, and being phased out. The motion would be rebuilt by hand in Rive's editor.

Against that, the project already has a Mac-side bake (`tools/bake_steps.py`: Lottie evaluated on the Mac, drawn with plain paths). It gives the same "made in an animation tool" result with no runtime at all. Rive's gain is authoring, not rendering.

## The boxed experiment

- **What:** one helper app (like `tv.graphene.flash`) with the Rive runtime and one small `.riv` (a blink with a state machine on a remote key), in a 480 x 270 region. Launched from the shelf, nothing added to the launcher.
- **Measure, on the stick, one driver, nothing else running:**
  1. APK size and `dumpsys meminfo` PSS idle and playing. Couchy was 69 MB, the stock home 123 MB.
  2. `dumpsys gfxinfo` frames drawn in 10 s with the state machine settled. Pass is 0.
  3. 20 open and close cycles, `logcat` for SIGSEGV or tombstones (#414, #488).
  4. Time to first picture (the 0.8 s in #485).
  5. `dumpsys thermalservice` CPU temperature after 10 minutes, against gra-phene's 42.7 °C.
- **Stop at once if:** any Mali crash, any frames at rest, or PSS over 100 MB.
- **Not covered:** a mirror costs about 1.5 of the 4 cores, so measure without scrcpy.
