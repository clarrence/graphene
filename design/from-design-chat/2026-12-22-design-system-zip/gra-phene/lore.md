# Lore

Everything the launcher says beyond plain facts comes from here. Laurie's words are quoted; everything else is marked by who wrote it.

## The origin (Laurie, 14 Dec 2026)

"Perhaps in the lore of the APK there is a wizard, and the wizard whispered to this stick the hazel switch, and the wizard whispered to the carbon, and the carbon reformed to form graphene. And then the wizard evolved, and the wizard whispered to the graphene, and the graphene evolved to make graphene aerogel. Perhaps this is the origin story, and perhaps this could be encoded somewhere in a small way for now."

"This stick is silicon, but this stick is oak. This stick is the inalienable right to drive my pigs into the king's oak trees. The oaks are older than the king, and I will always drive my pigs."

Where it lives now: the string `origin` inside every built APK (no screen shows it) and a comment at the top of `MainActivity.java`. Whether the wizard is ever seen, and how small, is open.

## Carbon in the code (her idea, not built)

"the point at which we become really fancy is when we start to mimic the carbon structures of graphene and graphene aerogel into the code and into the file structure of our APK."

The build team's reading: three bonds each (every class talks to at most three others), rings of six, one atom thick (one Activity, one view), and aerogel is mostly nothing (the launcher at rest draws nothing and asks nothing). A tool already reports the source as atoms and bonds: "Not yet graphene".

## The four wells

"the phrases in the launcher will be cherry picked from the world of folk magic, true harmony with nature and with the commons bookshelf inpregnated into all."

Every line the launcher says (the month's lore in life mode, tips, the day's line) comes from one of four wells and can name it:

| Well | What | A line from the build |
|---|---|---|
| Folk custom and folk magic of this place | The West Country's days and customs | "the orchards are wassailed on Old Twelvey" |
| The season outdoors | Plain truths of the year | "acorns are falling, and the redwings come in" |
| Political folk ballads and songs | Commons rights people sang and fought for: pannage, the Charter of the Forest (1217), the Diggers (1649), Oak Apple Day, "Óró, sé do bheatha abhaile" | "the Charter of the Forest, 1217, names pannage" |
| The Commons Bookshelf | Laurie's library of free books, in its own words | "the commons: wealth we pass on whole to children" |

Rules:

- A line in the ballads well names the commons right or the people's song it comes from, and never treats the Crown as a joke. "The sentiment is Laurie's; the dates are checked against sources before any line goes on a screen."
- Words that would wound are changed: "the ashen faggot" is written "the ashen bundle", on her word.
- Plain words, short lines (a month line is at most 48 characters).

## The oak lines (written by the build team, not tradition)

Eight lines for an empty shelf or the login, written for her oak idea, not yet placed on a screen (her call): "The oak does not ask whose acorns they are." "Shade is free. Sit." "The oak was here first, and says nothing about it." "Ask the oak if you may. It hears only wind." "In a mast year the oak gives to everyone." "The oak counts nothing. The pigs and the jays do not mind." "The king is a season. The oak is a long one." "Slowly is the only speed the oak has."

Full list with sources: `specs/044-lore-lines.md` and `specs/LORE_ORIGIN.md`.
