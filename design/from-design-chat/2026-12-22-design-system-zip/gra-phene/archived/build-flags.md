# Honest build flags

Baked into every wireframe so the mockups are real.

**From the brief**
- **Rive is unmeasured on the GE9215.** Use it for small UI moments. Anything full-screen and ambient (the Night Post) is raw Canvas or a tiny GLES layer until you have numbers.
- **Render 1080p, upscale.** Not native 4K.
- **Icon switch governs liber8's own tiles only.**
- **Kids-mode exit is never voice.** It is a hidden long-press with no PIN (your handover v2).
- **"Live" = print the data's age on its face; grey it past 30 minutes.** No fake live badge anywhere.

**Added by me, check these**
1. **Where does the field's data come from?** I don't know where your DNS block lives. The field needs its query log. If the block is on the Shard or router, poll its API. If it is on the stick (a local VPN-style DNS sink), read it locally. The stick can't show what it can't see. Confidence this is the open question: high.
2. **Kids mode vs the Home and voice keys.** The system owns Home. Unless liber8 is the stick's launcher, a child can leave by pressing Home. Untested. Same for the voice button.
3. **Atkinson Hyperlegible Next** (OFL, Braille Institute). Designed specifically for distance legibility and low vision — measurably better disambiguation of I/l/1, 0/O, 8/B than any pixel font. TV-first by design. Latin letters only in the bundled files. Confidence: high.
4. **The icon pack is 23 files, not 24,** and 21 systems. Two have alternates.
5. **Pixel sharpness on a 4K telly.** The 1080p surface is upscaled by the system. Integer icon scales help, but the filter is not yours. Check on the actual telly.
6. **Does Rive keep pixels sharp?** Unverified. Test one 32px icon in Rive before committing the game shelf to it.
7. **Contrast numbers are WCAG maths on hex values.** TV picture modes will change what you see.
8. **Game shelf performance and the heavy systems:** the stick will not emulate PS2, GameCube, Dreamcast or Vita well. Hide empty shelves.
9. **Wireframe numbers and hostnames are samples.**
10. **Shimmer cost is unmeasured.** The preview draws it with a CSS mask; in the app pre-bake the edge as a sprite and scroll its UVs.
11. **Your Lotties are inspiration only.** Checked all five: pure vector, 24fps, 40 to 55 s loops. Their wiggle, excite, jump and burst moves were baked frame by frame from an After Effects plugin (up to 336 one-frame keys on one layer), and they use track mattes, time remap and layer effects. Do not ship them; rebuild each gesture in Rive from Motion language. Confidence: high.
12. **Custom launcher and the Home key.** Amazon has blocked custom launchers in several updates and patched the 2025 exploit that brought them back. Plan for liber8 as an app you return to, not the system home. Pro remote button 1 or 2 is the realistic "go to liber8" key (via an Amazon-store opener app; the buttons cannot open sideloaded apps directly). Confidence: medium, it changes with every update.
13. **Switch Pro pairing is untested.** Android 10+ maps it natively, but reports of it pairing with Fire TV are mixed. Fallback: any controller with an Android/X-input mode (8BitDo). Confidence: low until you try.
14. **The iPhone types only into standard text fields.** The Fire TV app's keyboard reaches Android text inputs; apps with their own on-screen keyboard do not get it. So liber8 search must be a real text field. Needs a multicast-capable router. Confidence: medium.
15. **Rive's GPU Canvas (WGSL shaders) on this GPU is unknown.** The Rive Renderer runs GLES on Android with a Canvas fallback, and rive-android ships 32-bit (armeabi-v7a) builds. Whether GPU Canvas shaders run on the GE9215 is untested. Do not plan the iridescence on it until measured.
16. **Do not request install permission.** Reported Fire OS 8 updates refuse to launch sideloaded apps that ask for it. liber8 never needs it. Confidence: medium (secondary reports).
17. **Game time cannot be promised to interrupt a game.** When a child's play window ends the launcher stops offering games. Drawing a "Last go" banner over a running game needs an overlay permission on Fire OS; whether that works is unmeasured. Do not promise it.
18. **Transport is a reserved slot, not a shipped font.** Atkinson Hyperlegible Next Bold stands in for every headline. The roads.org.uk Transport files are Crown Copyright under the Open Government Licence v1.0 and could not be downloaded in the session that wrote this. Drop the file into `fonts/` and the headline styles switch.
19. **Day and Night switch by sums, not by lookup.** Sunrise and sunset are worked out on the stick from a town set by hand (default Bristol). The preview uses the standard sunrise equation, good to a few minutes. No GPS, no network.
20. **The land's tones are taken once per app from its banner** and cached; its recipe is authored or generated per app. The first version was two blurred colour washes: in a render they read as stains, and blur is the dear thing on this GPU, so it was torn out for four flat shapes. Their cost is still unmeasured on the GE9215.
21. **Type floors are working numbers.** 36px (18sp) for sentences and 28px (14sp) as the floor come from 2px = 1sp at 1080p. They are not checked against Amazon's own guidance, and Fire OS font-scale behaviour is unverified.
22. **Pixel type was moved off every title and every system tag.** Rendered and looked at on 2 Dec: Micro 5's N reads as Π at 66px and 0 and O are identical in both pixel faces. Pixel faces are now the two game-mode wordmarks and big numerals only.
