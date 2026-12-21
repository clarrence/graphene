# 057: Laurie's real skies, all of them (plan, 18 Dec 2026)

Laurie, 18 Dec: "Yes, I would like you to use the real images." Earlier the same evening: analyse the images first, then plan the ultimate Blender or low-cost local simulation, where cost means the storage footprint.

## The decision

**Her photographs are the sky. Blender only fills gaps, and says so.**

- The launcher already draws its day sky from six strips cut from her EXRs (`Skies.java`, 86 KB). This plan widens that from 6 strips to about 12, chosen from 49 captures, and replaces the made-up colour tint with colours measured from her own skies.
- Blender on the Shard (`tools/shard_sky/`) stays a gap-filler: weather she hasn't photographed (summer noon, thunder, snow). Any plate it makes is marked "imagined".
- An on-stick simulation was weighed (`research-2026-12-18-sky-sim-options.md`). It can't beat her photos per byte, so it's out, except for rain, which none of the photos has.

## What the analysis found (`research-2026-12-18-sky-captures.md`)

- **Captures:** 49, from 2 Dec to 18 Dec. Each has 16 directions × 5 exposures:
  - 8 level, at 45° steps;
  - 4 looking up about 49°;
  - 4 looking down.
  - Each frame's direction is known from the phone's gravity reading in the file.
- **Sun heights:** they cover night, twilight, dawn and the whole December day. Bristol's sun peaks at 15.3° in December, so a high summer sun is the main gap.
- **Horizon:** trees hide 20° to 40° of it everywhere, so horizon glow comes from the EXRs, not the brackets.
- **Overcast:** her overcast is near-neutral grey. Her clear zenith at an 11.7° sun is #6897C6. Her dawn overcast is teal (#6E9BB3).

## Steps

1. **Stitch** each capture into a level 360° panorama (`tools/sky_stitch.py`, in progress). Panos go to OWC, never the repo.
2. **Sort** the panos by sun height and cloud: clear, few, fair, broken, overcast, mist; and dawn/dusk, day, twilight, night.
3. **Cut strips** with `exr_clouds.py`. Its tree removal and levelling already work, so it gets a pano input.
   - Target about 12 strips at about 12 KB each as WebP, so about 150 KB in all.
4. **Pay for it:** re-encode the three globe maps as WebP. That should save more than the new strips cost, which is unmeasured until done.
5. **Colours:** replace `Skies.light()`'s made-up tint with a small table measured per sun-height band from her captures (fixed exposure), about 60 bytes.
6. **Choose:** at draw time, pick the two nearest real skies by (sun height, cloud cover, low/mid/high) and blend them, as `Skies.draw` already does by cloud alone.
7. **Test** on the stick:
   - frames while drifting;
   - 0 frames at rest;
   - memory with all strips loaded;
   - one screenshot per weather.
8. **Virtual client** review, amend, then deliver to Laurie.

## Rules kept

- No new internet request: the weather we already fetch picks the sky.
- Strips go into the app with EXIF stripped. The originals stay on OWC with their times.
- Photos are private. The Disney cloud (CC BY-SA 3.0) is used only for gap plates, credited, and never published.
