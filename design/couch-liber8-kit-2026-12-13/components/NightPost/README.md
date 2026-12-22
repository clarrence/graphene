The Night Post is the central image: a quiet field where the stick's own network calls drift past as named particles, over stars at Night and a light sky by Day.

**You provide:** a call stream with hostname, class (caught, passed, unknown) and payload size.

- Envelope = passed, parcel that turns to dust = caught, postcard = unknown. Colour from `caught`, `passed`, `unknown`.
- 64 particles at most, 30 fps, one atlas, one draw call, 1080p render.
- At Night at most 40 stars sit behind the particles; by Day the same post drifts over the light field.
- Show a hostname only for particles near the centre band, at most 8 at once, in `data-name`. Each label sits on its own plate of `field` colour (bake it into the cached texture), so a star never shows through a word.
- Caught particles dissolve over `dur-dissolve` and sound one tone (see Sound).
- Build in Canvas or GLES, not Rive, until a Rive version has been measured.
