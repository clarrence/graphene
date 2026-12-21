# gra-phene: scope

Set by Laurie, 3 Dec 2026. Anything that does not serve one of these three is out.

1. **Lightweight.** The lightest launcher the stick has run. Cold chips.
2. **Stremio.** Watching telly.
3. **Moonlight.** Playing games, streamed from the Shard.

## In

- One screen, three tiles (Stremio, Moonlight, SmartTube), the sky strip with weather and stars.
- Two network requests, asked together twice an hour at most, only while on screen: the weather (Open-Meteo) and the river (Wessex Water's storm-overflow feed; added 4 Dec 2026 on branch `alive`).
- Measuring RAM, frames and heat on the real stick.
- The Shard, only as the machine Moonlight streams from.

## Working towards (see IDEAS.md)

- Custom icons whose effects are driven by sensors on the remote and by the person's movements.

## Out, archived on 3 Dec 2026

Everything in `../_archive/`: the Couchy fork and Couchy itself (uninstalled from the stick), the helper app and
Home redirect (disabled on the stick), the QA fleet and its timers, voice, kids mode, the diary and
snooping ideas, the app switcher, the portfolio write-up, the research folder, the old design system.
Nothing was deleted. Any of it can come back by being moved out of the archive.

## Added by Laurie, 3 Dec 2026, 20:15

People and kids first are now in the wireframe: see `004-people.md`. The rule: whatever a child finds on the telly must be the kids' side.

## Researched but not in scope yet (3 Dec 2026, very late)

See `007-research-3-dec-late.md` for full details.

- **Voice:** a path exists (remote-dictation + Whisper on the Shard), about 4–5 evenings, debloat first.
- **APK shelf / workshop:** buildable, behind a separate password, about 200–400 bytes.
- **Rive:** the runtime is 2.32 MB for ARM-v7a. Not happening. The state-machine concept already lives in GridView.
- **Vega OS:** does not affect the AFTKM. New sticks will be locked down.
