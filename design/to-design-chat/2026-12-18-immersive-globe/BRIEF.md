# Package 3: the immersive globe (18 Dec 2026, late)

From the code chat. Laurie watched release 029 and asked for your eyes on this. Pictures are in this folder.

## What Laurie said (her words, trimmed)

- "it's still looking a bit shite: the globe is clearly a separate asset that doesn't quite match onto the original line. The animation in is quite dull."
- "the campfire is rotating" and "the globe sort of rotates in one direction and then the drift is in a different direction."
- "I don't want the globe to zoom down like that with the world now and the city name and any of the instructions. I want this to be a really immersive thing."
- "when the rainbow line comes around the globe, we want the globe to be fully visible on screen."
- "We're dynamically in space. We're dynamically choosing from a realistic image which city we want to look at. We want to superimpose weather information on top, including clouds and everything."
- "the user can select another city with the globe as the main focus, not all of this gubbins ... get rid of the instructions. This is immersive and beautiful."
- "put in any similar light effects that we've got on the main page."
- "consider what happens if I was to press escape whilst I was on this view."
- "The idea is that we can choose a city or an area and then go back to the main view."
- Up three times anywhere on the day's graph, not only at "now".

## What the code chat has built since (030, not yet seen on the stick)

1. The family and campfire no longer turn with the stars. The stars' turn slows to a stop as the globe arrives, so nothing turns two ways.
2. The circle of the sky draws in to a big centred globe (radius 430 px, centre 960,520) **while** the rainbow runs round it. It is one line the whole way, not a swap.
3. The real Earth (NASA Blue Marble day, Black Marble lights, credit NASA Earth Observatory), lit by today's sun. Soft dusk edge, warm terminator, city lights on the night side twinkling gently. Clouds: an imagined base layer, made real over the 15 cities from their weather (thick where overcast or raining, cleared where clear). Clouds drift east at 24° a minute.
4. No "The world, now", no row of dots, no instructions. Only a soft point of light on the chosen city, plus its name and weather beside it for six seconds after arriving or moving. Then only the light. Data age still shows when the weather is over an hour old (law 7).
5. A thin blue air halo round the Earth, and a warm glow on the rim nearest the sun.

## What we would like from you

**3a. The way in, as a beat sheet**, taking the current timings as the base:
- push past the family (3 s)
- hold on the turning stars (2.6 s)
- rainbow runs while the circle draws in (1.5 s)
- block reskin (2 s, design's seven hues)

What would make it less dull? Ideas we have not tried:
- the rainbow leaving a trail of sparks
- the stars nearest the circle being pulled into it
- the reskin blocks flipping like tiles instead of popping

**3b. The globe view at rest.** We want composition, light and motion for something immersive with no UI. Questions:
- Where should the globe sit?
- How do the main page's light effects (rays, motes, the soft sky light) carry over to space?
- What tells you Left and Right turn the globe, with no instructions?

**3c. The city.** Name and weather beside a point of light: how should it look and move? How should cloud and rain over a city read, so a child can tell "raining in Bristol" from "clear in Lagos"?

**3d. Choosing and going back.** Laurie: "choose a city or an area and then go back to the main view", meaning the big sky re-entered for that city (its sun, moon and weather). For each of these, what should the motion be?
- OK on a city: our guess is diving towards it, through the clouds, into its sky.
- Back with no city chosen: our guess is the reverse of the way in, the globe un-skinning back into the circle of stars and the camera pulling back past the fire.
- Up and Down: currently they move the hour, with night sweeping across.

**3e. Honesty.** The base clouds are imagined; only the city clouds are real. Laurie wants no on-screen text. Is there a quiet way to mark that, or do we say it only in the notes? Our guess: notes only, since the city clouds you can read are real.

Constraints: drawn by the processor on a 2019 stick; 1080p; one soft flash at most, nothing flickering faster than 3 a second; flat characters, never shaded; Lottie timings inform only.
