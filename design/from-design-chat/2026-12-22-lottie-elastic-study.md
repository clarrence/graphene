# Lottie "Elastic" study: hand-over

Tags: **[M]** measured by me. **[R]** measured by a reader only. **[I]** inference or guess.

## Answer first

The films are only partly baked. One spring repeats in three of them: a sine wobble at **2 Hz** with decay **2 per second** [M]. It drives the step squash, the Teachers grey row and four Kids Masthead pops. In the Steps film, all 817 baked keys can be rebuilt from two eased curves, that spring and 11 rows of numbers [M]. The baked runs in Parents and Teachers are **not** elastic. Kids Masthead and Logo have no baked runs at all. Lottie exports drop expressions, so "Elastic" is inferred from the curve shape [I].

## Per film

Baked means 8 or more keys exactly one frame apart. All films are 24 fps. Byte shares are for the baked keys. [M]

| Film | Size (bytes) | Keys | Baked keys | Baked bytes | What is elastic | Fit (A, f, d) | Error (RMS) |
|---|---|---|---|---|---|---|---|
| Steps | 145,405 | 1,033 | 817 (79%) | 68% | Step height, 11 landings | A 1.28 to 12.12 %; 2; 2 | 0.046 %, worst 0.66 |
| Kids Masthead | 178,385 | 987 | 0 | 0 | Scale pops on triangle, quarter-circle, circle, square | A 5.5, 5.5, 1.8, 5.5 %; 2; 2 | 0.0002 % |
| Logo | 87,255 | 166 | 0 | 0 | Nothing found | none | none |
| Parents | 214,930 | 1,624 | 337 (21%) | 18% | Nothing. Circle hop is three eased moves | hand keys at about frames 0, 10, 17, 29.5 | 0.002 px |
| Teachers | 198,201 | 1,150 | 172 (15%) | 10% | Grey row Y scale (not in the baked run) | A 11.58 %; 2; 2 | 0.0002 % |

Corrections to the reader reports [M]:
- Parents: the baked hop is not a damped wobble.
- Steps: not every dip reaches 78. The small hop only reaches 95.7.
- Teachers: A 10, f 1.98, d 2.06 was close. One odd key (frame 36, peak of the first pop) skewed it. I left it out of my fit.
- Kids Masthead: the house spring is there, although nothing counts as baked.

## The house spring

One setting: **f = 2, d = 2**. Only A changes. [M]

```java
static float spring(float t, float A, float f, float d) {   // t in seconds
    if (t <= 0f) return 0f;
    return (float) (A * Math.exp(-d * t) * Math.sin(2 * Math.PI * f * t));
}
// use: value = rest + spring(t, A, 2f, 2f);   A is negative if it dips first
```

For the steps, add the lead-in. It is a dip and return with a round bottom and **no hold** [M]:

```java
PathInterpolator DOWN = new PathInterpolator(.74f, 0f, .67f, 1f);
PathInterpolator UP   = new PathInterpolator(.73f, -.03f, .69f, .67f);
float stepY(float t, float D, float U, float depth, float A) {   // percent
    if (t <= 0) return 100;
    if (t < D) return 100 - depth * DOWN.getInterpolation(t / D);
    if (t < D + U) return 100 - depth * (1 - UP.getInterpolation((t - D) / U));
    return 100 + spring(t - D - U, A, 2f, 2f);
}
```

Landing rows [M]. Start, D and U are in frames (divide by 24 for seconds). A new landing replaces the old ring.

| Start frame (step) | D | U | depth % | A % |
|---|---|---|---|---|
| 0.1 (1), 2.7 (2), 5.4 (3) | 11.6 | 13.1 | 21.97 | 3.67 |
| 94.9 (3) | 4.1 | 4.1 | 22.84 | 12.12 |
| 208.4 (1) | 4.1 | 6.5 | 4.26 | 1.28 |
| 356.3 (1), 358.7 (2), 361.1 (3) | 10.8 | 12.2 | 21.99 | 3.94 |
| 727.1 (1), 729.6 (2), 732.0 (3) | 10.8 | 12.2 | 21.99 | 3.94 |

A is bigger when the step returns faster. It is roughly arrival speed divided by 4π [I]. Use the table values.

## What a formula does not replace

- Eye path morphs. They could become ellipses that blend width and height, but I have not checked the outline error [I].
- Kids Masthead "Path 1" shape morphs [R].
- Sparse hand keys: triangle leaps, turns, tumbles and eye moves [R].
- The Teachers circle run (one big jump, then more moves) [M].
- Kids Masthead slot wobbles. The house spring does not fit them [M].

## Eyes and bodies

Fractions of body side. The triangle is measured against its leg, not its bounding box. One frame per film. [M]

| | Films | Launcher | Match? |
|---|---|---|---|
| Open eye width | 0.068 to 0.076 (median 0.073) | 0.073 | Yes |
| Open eye height | 0.170 to 0.192 (median 0.184) | 0.180 | Yes |
| Gap: square, quarter, triangle | 0.183 to 0.189 | 0.187 | Yes |
| Gap: circle | 0.218 to 0.221 | 0.187 | **No**, films are wider |
| Shut eye (width x height) | about 0.11 to 0.13 x 0.025 to 0.029 | 0.113 x 0.040 | Launcher is thicker |

The reader's large triangle eyes came from using the box height as the width. Eye *positions* change with pose, so I did not judge them.

## Motion grammar worth keeping

- **Blink:** close in 5 frames. Usually no hold, sometimes 4 frames or longer [M].
- **Wide pop:** 6 to 7 frames after the last shut key, then settle in 5. Wide is 17.3 x 48.5 against open 18.5 x 46.2 [M].
- **Leaps:** eyes shut as the leap starts, not for the whole flight [R].
- **Shadow:** in the Parents hop it shrinks to 79% at the top and grows to 155% at the bottom [M for the values, I for the reading]. In Steps it swells, then vanishes in flight [R].
- **Characters:** scale stays uniform. No squash on bodies [R].
- **Steps:** squash in Y only [R for X staying fixed].
- **Chains:** 2 to 3 frames between neighbours (steps, slots) [M].

## Not determined

- Whether After Effects "Elastic" made these curves [I only].
- What the Kids Masthead "Amplitude" and "Frequency" controls drive [R].
- How big the saving is after conversion inside the launcher. I did not read its bake file.
- What hits the steps at frame 727, when the triangle has no keys [R].
