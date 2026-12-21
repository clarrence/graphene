# Sky tools research, 18 Dec 2026

Web search only. Nothing downloaded or installed. Confidence is medium to low: several pages blocked fetching (extensions.blender.org returned 403) so many fields are marked UNVERIFIED.

## 1. Blender add-ons and node groups

| Tool | Where | Licence | Free? | Headless? | Notes |
|---|---|---|---|---|---|
| Nishita sky texture | Built into Blender | GPL | Yes | Yes | Physical sun and sky, no download. Baseline for the sky colour. |
| Easy Clouds | extensions.blender.org/add-ons/easy-clouds/ | Probably GPL-3.0 (UNVERIFIED) | Listed, price not seen | Likely, it is node-based (UNVERIFIED) | About 51K downloads reported. Version and size not checked. |
| Procedural Clouds (Suzanne studio) | superhivemarket.com/products/procedural-clouds | GPL | Paid ($25 personal) | Yes | Geometry nodes, Blender 4.5 to 5.0. Ruled out on price. |
| Rego Nimbus, Cloud Atelier, SkyFlow, Hamen Atmosphere | Superhive | GPL mostly | Paid or unclear | Probably | SkyFlow needs Blender 5.2 or newer. Not free as far as seen. |
| Free VDB Volumetric Cloud Pack | superhivemarket.com/products/vdb-volumetric-cloud-pack | Royalty free | Free but Superhive needs sign-in | n/a | Needs Laurie to sign in. |

Finding: I saw no clearly free, GPL, no-account cloud add-on that is verified. Easy Clouds is the only candidate. Blender's own Nishita sky plus a VDB cloud in a volume shader needs no add-on.

## 2. Volumetric cloud assets

| Asset | URL | Size | Licence |
|---|---|---|---|
| Disney WDAS cloud | https://assets.disneyanimation.com/wdas_cloud.zip (page: https://disneyanimation.com/resources/clouds/) | Not stated on the page (UNVERIFIED; expect hundreds of MB to low GB) | Reported as CC BY-SA 3.0 (UNVERIFIED). Licence PDF: https://media.disneyanimation.com/uploads/production/data_set_asset/6/asset/License_Cloud.pdf |
| Four free VDB clouds, VFX Assets | via cgchannel.com, Feb 2025 | UNVERIFIED | Free, terms unchecked |
| Studio Speets 29 free VDB clouds | Superhive | UNVERIFIED | Royalty free, sign-in likely |

Notes. The WDAS set was made for Mitsuba. It includes a VDB density grid (UNVERIFIED which file). No account needed on the Disney page. The Moana island scene is a different licence and not needed.
Private use is fine under CC BY-SA. Share-alike would matter only if the baked images were published. Keep them private, per amendment 15 style caution.

## 3. Standalone tools, rule in or out

| Tool | Verdict | Why |
|---|---|---|
| Terragen 4 Free | Rule out for now | Non-commercial only. Needs email registration to download. Render size and detail are capped (old figures 1280x900, detail 0.6, UNVERIFIED now). Windows GUI-first. |
| Houdini Apprentice | Rule out | Needs a SideFX account. |
| Unreal Engine | Rule out | Needs an Epic account. Heavy. |
| EmberGen | Rule out | Paid or trial. |

## 4. Python sky and colour libraries

| Library | Install | Licence | Notes |
|---|---|---|---|
| `skylight` (evgkanias/sky) | `pip install git+https://github.com/evgkanias/sky.git` (PyPI has 1.0 betas) | UNVERIFIED | Prague sky model, analytic model. Works on Mac or PC. |
| Hosek-Wilkie original C | Blender's own copy in `intern/sky/source/sky_model.cpp` | 3-clause BSD | Already inside Blender through Nishita and old Hosek. Nothing to install. |
| `hw-skymodel` | Rust crate | MIT | Only if a Rust toolchain is wanted. Skip. |
| `colour-science` | `pip install colour-science` | BSD-3 (from memory, UNVERIFIED) | Colour maths, spectral to RGB, tone curves. Mac or PC. |
| Bruneton precomputed scattering | github.com/ebruneton/precomputed_atmospheric_scattering | BSD-3 (from memory, UNVERIFIED) | C++ and GLSL. Not searched. Needs a GPU build. Skip. |

## 5. HDR merge from bracketed JPGs

| Tool | Install | Licence | Headless? | Notes |
|---|---|---|---|---|
| OpenCV `createCalibrateDebevec` and `createMergeDebevec` | `pip install opencv-python` | Apache-2.0 | Yes | Needs exposure times. EXR writing needs a build with OpenEXR and env var `OPENCV_IO_ENABLE_OPENEXR=1`; otherwise write Radiance .hdr. UNVERIFIED on the pip wheel. |
| `hugin_hdrmerge` (Hugin) | Hugin installer | GPL | Yes | Writes EXR directly: `hugin_hdrmerge -o out.exr in*.jpg`. Merge modes avg, avg_slow, khan. |
| Luminance HDR CLI | luminance-hdr-cli | GPL | Yes | Merges without tonemapping unless `-o`. Windows build availability UNVERIFIED. |
| PhotomatixCL | commercial | Paid | Yes | Ruled out. |
| jcelaya HDRMerge | n/a | GPL | n/a | Raw files only. Ruled out for JPGs. |

Caveat: JPG brackets have baked tone curves. OpenCV Debevec calibration recovers the curve; Hugin's merge does not. Prefer OpenCV.

## Ranked download list (max 6)

See the reply. Order: 1 WDAS cloud (PC), 2 OpenCV (Mac), 3 colour-science (Mac), 4 skylight (Mac), 5 Easy Clouds (PC, unverified), 6 Hugin (Mac, fallback).
