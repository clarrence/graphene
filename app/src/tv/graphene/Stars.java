package tv.graphene;

/**
 * The real stars (Laurie, 14 Dec 2026: "the stars aren't real to this area"). The brighter ones that can be seen
 * from the sofa's latitude: where each sits among the others (right ascension in hours, declination in degrees)
 * and how bright it is (magnitude: smaller is brighter). Sky.starPlace turns one into a place in tonight's sky.
 * Written from memory on the Mac, to about a quarter of a degree; NOT yet checked against a catalogue.
 */
final class Stars {
    static final float[] RA = {
        6.752f, 14.261f, 18.616f, 5.278f, 5.242f, 7.655f, 5.919f, 19.846f, 4.599f, 13.420f,     // 0 Sirius .. 9 Spica
        16.490f, 7.755f, 22.961f, 20.690f, 10.140f, 7.577f, 5.419f, 5.438f, 5.604f, 5.679f,     // 10 Antares .. 19 Alnitak
        5.533f, 5.796f, 12.900f, 11.062f, 13.792f, 13.399f, 11.031f, 11.897f, 12.257f, 2.530f,  // 20 Mintaka .. 29 Polaris
        3.405f, 6.629f, 2.120f, 0.140f, 1.163f, 2.065f, 3.136f, 11.818f, 10.333f, 17.582f,      // 30 Mirfak .. 39 Rasalhague
        14.845f, 0.675f, 0.153f, 0.945f, 1.430f, 1.907f, 9.460f, 5.992f, 20.370f, 19.512f,      // 40 Kochab .. 49 Albireo
        20.770f, 19.750f, 21.736f, 23.063f, 23.079f, 0.220f, 15.578f, 14.750f, 17.943f, 17.507f, // 50 eps Cyg .. 59 Rastaban
        13.036f, 15.283f, 19.771f, 18.921f, 3.038f, 0.727f, 6.378f, 7.140f, 6.977f, 3.791f,     // 60 Vindemiatrix .. 69 Alcyone
        18.982f, 16.504f, 16.688f, 15.738f, 17.173f, 21.310f, 15.345f, 12.934f, 11.235f, 6.732f, // 70 gam Lyr .. 79 eps Gem
        16.006f, 16.091f};                                                                        // 80 Dschubba, 81 Acrab
    static final float[] DEC = {
        -16.72f, 19.18f, 38.78f, 46.00f, -8.20f, 5.22f, 7.41f, 8.87f, 16.51f, -11.16f,
        -26.43f, 28.03f, -29.62f, 45.28f, 11.97f, 31.89f, 6.35f, 28.61f, -1.20f, -1.94f,
        -0.30f, -9.67f, 55.96f, 61.75f, 49.31f, 54.93f, 56.38f, 53.69f, 57.03f, 89.26f,
        49.86f, 16.40f, 23.46f, 29.09f, 35.62f, 42.33f, 40.96f, 14.57f, 19.84f, 12.56f,
        74.16f, 56.54f, 59.15f, 60.72f, 60.24f, 63.67f, -8.66f, 44.95f, 40.26f, 27.96f,
        33.97f, 45.13f, 9.88f, 28.08f, 15.21f, 15.18f, 26.71f, 27.07f, 51.49f, 52.30f,
        10.96f, -9.38f, 10.61f, -26.30f, 4.09f, -17.99f, -17.96f, -26.39f, -28.97f, 24.11f,
        32.69f, 21.49f, 31.60f, 6.43f, -15.72f, 62.59f, 71.83f, 38.32f, 20.52f, 25.13f,
        -22.62f, -19.81f};
    static final float[] MAG = {
        -1.46f, -0.05f, 0.03f, 0.08f, 0.13f, 0.34f, 0.42f, 0.76f, 0.86f, 0.97f,
        1.06f, 1.14f, 1.16f, 1.25f, 1.36f, 1.58f, 1.64f, 1.65f, 1.69f, 1.74f,
        2.25f, 2.07f, 1.76f, 1.81f, 1.85f, 2.23f, 2.34f, 2.41f, 3.32f, 1.97f,
        1.79f, 1.93f, 2.01f, 2.07f, 2.07f, 2.10f, 2.10f, 2.14f, 2.01f, 2.08f,
        2.07f, 2.24f, 2.28f, 2.15f, 2.66f, 3.35f, 1.99f, 1.90f, 2.23f, 3.05f,
        2.48f, 2.87f, 2.38f, 2.44f, 2.49f, 2.83f, 2.22f, 2.35f, 2.24f, 2.79f,
        2.85f, 2.61f, 2.72f, 2.05f, 2.54f, 2.04f, 1.98f, 1.83f, 1.50f, 2.85f,
        3.25f, 2.78f, 2.81f, 2.63f, 2.43f, 2.45f, 3.00f, 2.89f, 2.56f, 3.00f,
        2.30f, 2.60f};
    static final int N = RA.length;
    /** The names worth saying at ten feet: the first eleven, and the Pole Star. */
    /** A line for each named star in stargazing, and the Pole Star last (written from memory, rounded; NOT checked against a catalogue). */
    static final String[] LORE = {"in the Great Dog  ·  the brightest star in the night  ·  about 9 light years away", "in the Herdsman  ·  an orange giant  ·  about 37 light years away",
        "in the Lyre  ·  about 25 light years away", "in the Charioteer  ·  about 43 light years away", "Orion's foot  ·  a blue supergiant  ·  hundreds of light years away",
        "in the Little Dog  ·  about 11 light years away", "Orion's shoulder  ·  a red supergiant  ·  hundreds of light years away", "in the Eagle  ·  about 17 light years away",
        "the Bull's eye  ·  an orange giant  ·  about 65 light years away", "in the Maiden  ·  about 250 light years away", "the Scorpion's heart  ·  a red supergiant",
        "in the Little Bear  ·  the whole sky turns round it  ·  it shows the way north"};
    static final String[] NAME = {"Sirius", "Arcturus", "Vega", "Capella", "Rigel", "Procyon", "Betelgeuse", "Altair", "Aldebaran", "Spica", "Antares"};
    /** The shapes people know, as pairs of stars to join: Orion, the Plough, Cassiopeia, the Swan, the Twins, the Lion. */
    static final int[] LINE = {
        6, 16, 6, 19, 16, 20, 20, 18, 18, 19, 19, 21, 20, 4, 4, 21,                 // Orion
        23, 26, 26, 27, 27, 28, 28, 23, 28, 22, 22, 25, 25, 24,                     // the Plough
        42, 41, 41, 43, 43, 44, 44, 45,                                             // Cassiopeia
        13, 48, 48, 49, 51, 48, 48, 50,                                             // the Swan
        15, 11, 15, 79, 11, 31,                                                     // the Twins
        14, 38, 38, 78, 78, 37, 37, 14};                                            // the Lion
}
