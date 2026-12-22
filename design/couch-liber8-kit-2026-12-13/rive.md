# Rive map

You said this gets rebuilt in Rive. Build these artboards with these state machine inputs so the app code never changes when the art does. Token names match, so copy hex values across by name.

| Artboard | Size | State machine | Inputs | Notes |
|---|---|---|---|---|
| Orb | 512x512 | `voice` | Number `state` (0 idle, 1 listening, 2 thinking, 3 speaking, 4 failed, 5 offline); Number `level` 0 to 100; Boolean `calm`; Trigger `shimmer` | Build this first. It is small, so it is the best first measurement of Rive on the GE9215. |
| Tile | 320x180 | `focus` | Boolean `focused`; Boolean `pressed`; Boolean `stale`; Trigger `shimmer` | Same machine skins every surface by theme. |
| Sticker | 256x256 | `sticker` | Boolean `focused`; Number `variant` 0 to 2 | Replaces the pre-baked sticker and bloom. |
| Creature | 400x400 | `mood` | Number `mood` (0 idle, 1 sorting, 2 pleased) | KIDS. One per creature. |
| Guide | 400x400 | `guide` | Number `lookX` -100 to 100; Trigger `hop`; Trigger `pop`; Trigger `yawn` | KIDS and Game Mode: Kids: the creature that looks at the focused target and hops under it. |
| Skin | 320x180 | `skin` | Number `skin` 0 to 3 | Swap the icon image at runtime; check it supports your pack. |

| Cast | 400x400 each | `cast` | Number `who` (0 circle, 1 square, 2 tri, 3 leaf); Number `eyes` (0 open, 1 look, 2 closed, 3 crossed); Triggers `pop`, `hop`, `excite`, `bob`, `press`; Boolean `idle`; Boolean `calm` | One artboard, four shapes. Gestures in Motion language. The Orb can be the circle with `voice` driving `eyes`. |

**Rive only, and light.** Your Lotties are references, not imports. Rive's own advice is to build from scratch rather than import Lottie. Light means:
- [ ] Flat fills only: no blend modes, no feathering, no clipping on the main artboard.
- [ ] Few vertices: the cast is four primitives plus two ellipses each.
- [ ] One state machine per artboard, idle settles so the runtime stops drawing.
- [ ] Pause off-screen and under `calm`.
- [ ] Export only the artboards in use; embed only the glyphs you use if any text lives in Rive.

**Order of work**
1. [ ] Build the Orb (the circle creature). Run it on the stick. Read `adb shell dumpsys gfxinfo <package> framestats`.
2. [ ] Only if frame times are fine, build Cast, then Tile, then Sticker.
3. [ ] Keep the Night Post in Canvas or GLES until a Rive version is measured against it.
4. [ ] Test pixel-sharp icons in Rive (flag 6).

## The Rive "GPU console": what it is

Two different things, both worth knowing.
- **Debug Panel → Console** (in the editor). Shows script `print()` output, runtime errors and State Machine activity. Use it to watch your inputs fire while you build the Cast. It is an editor tool; it does not measure the stick.
- **GPU Canvas** (Scripting). Write WGSL shaders that run on the GPU and draw into a Rive file, with runtime support including Android. This is the only route to a live iridescent shader inside Rive. It is rung 2 or 3 of the ladder: test on a small quad first, and measure.

**What measures the stick:** `gfxinfo framestats` (p95 frame under 33 ms at 30 fps), not the editor. Rive on Android uses the Rive Renderer on GLES (Vulkan where supported) and falls back to Android Canvas if that fails, so log which one you got on first run.
