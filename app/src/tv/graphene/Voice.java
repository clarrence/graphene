package tv.graphene;

/**
 * What the telly does with words (Laurie, 15 Dec 2026: "pipe it into Stremio and YouTube and everything else. And then
 * ... special voice command activities"). Words in, one small order out: a verb, what it is about, and the sentence
 * shown before anything happens. Plain matching, no guessing engine: the same words always do the same thing.
 * Nothing in here touches Android, so it can be tested locally (tools/voice_test.sh). Words are never kept and never logged.
 *
 * verb: app, person, films, youtube, play, pause, stop, sky, life, toads, flip, chaos, night, say (an answer, nothing opens), none
 */
final class Voice {
    final String verb, arg, says;
    private Voice(String v, String a, String s) { verb = v; arg = a; says = s; }

    static Voice of(String heard) {
        String w = " " + heard.toLowerCase(java.util.Locale.UK).replace('’', '\'').replaceAll("[^a-z0-9à-ÿ' ]", " ").replaceAll("\\s+", " ").trim() + " ";
        w = w.replaceAll("^ (?:hey |ok |okay |please |can you |could you |can we |i want to |i'd like to |let's |lets |um |uh |so |graphene |gra phene )+", " ");
        w = w.replaceAll(" (?:please|thanks|thank you|now) $", " ");
        w = w.replace(" n t s ", " nts ").replace(" n. t. s. ", " nts ");      // spelt out; or the "'s" rule below eats the s
        String t = w.trim();
        if (heard.equals("[unsure]")) return new Voice("none", "", "I couldn't make that out. Try saying it again.");
        if (t.isEmpty() || heard.trim().startsWith("[") || heard.trim().startsWith("(")) return new Voice("none", "", "I heard nothing");

        // The floating picture and whatever is playing.
        if (t.matches("(close|quit|kill|shut|get rid of|turn off)( the| that)?( youtube| picture| video| floating picture| little picture| picture in picture| it)+")) return new Voice("stop", "", "Closing YouTube");
        if (t.matches("(pause|hold on|wait)( it| that| the music| the video| youtube)?")) return new Voice("pause", "", "Pausing");
        if (t.matches("(play|carry on|keep going|resume|unpause|continue|go on)( it| that| the music| the video)?")) return new Voice("play", "", "Playing");
        if (t.matches("(stop|shush|be quiet|quiet|silence)( it| that| the music| everything)?")) return new Voice("stop", "", "Stopping");

        // The sky. A moment is a day and a time of day: "sunset", "tomorrow's sunrise", "next friday at noon".
        int day = t.matches(".*\\byesterday('?s)?\\b.*") ? -1 : t.matches(".*\\bday after tomorrow\\b.*") ? 2 : t.matches(".*\\btomorrow('?s)?\\b.*") ? 1
                : t.matches(".*\\b(next|a) week('?s)?\\b.*") ? 7 : t.matches(".*\\blast week\\b.*") ? -7 : t.matches(".*\\btwo weeks ago\\b.*") ? -14 : 0;
        String bare = t.replaceAll("^(show me|take me to|go to|show|see|look at|what's|what is|when's|when is|when does|when will|where's|where is) ", "").replaceAll("^the ", "");
        String rest = bare.replaceAll("\\b(yesterday('?s)?|day after tomorrow|tomorrow('?s)?|today('?s)?|tonight('?s)?|in a week|next week('?s)?|last week('?s)?|two weeks ago|the|at|sky)\\b", " ").replaceAll("\\s+", " ").trim();
        if (rest.matches("sunrise|sun rise|sun up|dawn|morning")) return new Voice("sky", day + " rise", "Sunrise" + when(day));
        if (rest.matches("sunset|sun set|sun down|dusk|evening|sun go down|sun goes down|sun going down")) return new Voice("sky", day + " set", "Sunset" + when(day));
        if (rest.matches("noon|midday|mid day|lunchtime|afternoon")) return new Voice("sky", day + " noon", "Midday" + when(day));
        if (rest.matches("midnight|mid night|night|stars|planets")) return new Voice("sky", day + " night", "The night" + when(day));
        if (rest.isEmpty() && (bare.contains("sky") || day != 0)) return new Voice("sky", day + " now", "The sky" + when(day));
        if (rest.matches("(moon|sun)( doing| up to| now)?")) return new Voice("say", rest.substring(0, rest.startsWith("sun") ? 3 : 4), "");
        // More ways to ask, first drafted by the Shard (qwen3:14b, 16 Dec 2026) and checked here: shard/aerogel/out/voice-phrases-2026-12-16.md
        if (bare.matches("(weather|weather like|weather doing|forecast)( today| now)?") || t.matches("how's the weather( today)?|is it (raining|cold|going to rain)( today)?")) return new Voice("say", "weather", "");
        if (bare.matches("time|time is it") || t.matches("tell me the time|what time is it now")) return new Voice("say", "time", "");
        if (t.matches("how (many|long) (sleeps |days )?(till|until|til|to) christmas|(how )?many (more )?sleeps( till christmas| until christmas| left| to go)?")) return new Voice("say", "christmas", "");

        // Small magic.
        if (t.matches("(go |turn on |switch on )?(chaos|chaos mode|go wild|go crazy|mayhem|moto perpetuo)( mode)?")) return new Voice("chaos", "on", "Chaos!");
        if (t.matches("(calm down|calm|chill|chill out|stop the chaos|no more chaos|chaos off|be calm)")) return new Voice("chaos", "off", "Calm again");
        if (t.matches("(dillian |dylan |dillon )?(do a |do another |do the )?(back ?flip|flip|somersault)( dillian| dylan)?")) return new Voice("flip", "", "Watch this");
        if (t.matches("(good ?night|night night|nighty night|sleep|go to sleep|bed ?time|time for bed)( everyone| everybody| telly)?")) return new Voice("night", "", "Night night");
        if (t.matches("(open |go to |show me )?(the |my )?(toads?|toad room|frogs?)")) return new Voice("toads", "", "To the toads");
        if (t.matches("(open |go to |show me )?(the |my )?(life|calendar|list|almanac)")) return new Voice("life", "", "Life");

        // Find something. Where it looks is said first, so it can be stopped.
        String q = t.replaceAll("^(watch|find|search for|search|look for|look up|play|put on|show me|i want|get)( me| us)? ", "").replaceAll("^for ", "");
        boolean asked = !q.equals(t);
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("^(?:(youtube|stremio|films?(?: and | & )?(?:tv)?|movies?) for |)(.*?)(?: (?:on|in|from) (youtube|you tube|stremio|films?(?: and tv)?|movies|tv|telly))?$").matcher(q);
        if (m.matches()) {
            String where = m.group(1) != null ? m.group(1) : m.group(3), what = m.group(2).trim();
            if (where != null && !what.isEmpty()) return find(where.startsWith("you") ? "youtube" : "films", what);
        }
        // Then an app or a person by name.
        String name = t.replaceAll("^(open|start|launch|go to|put on|take me to|play|i'm|i am|it's|it is|this is|show me|switch to) ", "").replaceAll("^(the|up) ", "").replaceAll("('s| s)( shelf| room| page)?$", "");
        for (int i = 0; i < Apps.PEOPLE.length; i++) {
            String p = Apps.PEOPLE[i].toLowerCase(java.util.Locale.UK);
            if (name.equals(p) || i == 0 && name.matches("dylan|dillon|dilian|dillan") || i == 1 && name.matches("lelani|lailani|leylani|layla ?ni") || i == 3 && name.matches("uncle l.{1,4}|lol|uncle laurie"))
                return new Voice("person", "" + i, Apps.PEOPLE[i]);
        }
        String app = name.matches("you ?tube|tube|you tube") ? "app.smarttube.fdroid" : name.matches("films?( and tv| & tv| tv)?|movies|tv|stremio|streamio|stream io") ? "com.stremio.one"
                : name.matches("(pc )?games|moonlight|the shard|shard|steam") ? "com.limelight" : name.matches("nts|n t s|radio|nts radio") ? "nl.sanderjanssen.ntstv"
                : name.matches("band ?camp|band camp") ? "com.bandcamp.android" : name.matches("pocket ?casts?|podcasts?") ? "au.com.shiftyjelly.pocketcasts" : name.matches("oro|óró|auro|aura|sing ?along|singing|karaoke") ? "tv.oro" : name.matches("settings") ? Apps.DEVICE : null;
        if (app != null) for (String[] a : Apps.TILES) if (a[0].equals(app)) return new Voice("app", app, "Opening " + a[3]);
        // Anything else asked for is looked for: a song or a clip on YouTube, something to watch in Films & TV.
        if (t.startsWith("watch ")) return find("films", q);
        if (asked) return find("youtube", q);
        return new Voice("none", "", "I don't know how to do that yet");
    }

    /**
     * The words the stick's own ear listens for (tv.graphene.ear): the words of the orders above, and "[unk]" for anything
     * else, which goes to Whisper on the stick. No audio is sent to another machine.
     */
    static final String WORDS = "[\"close the picture\", \"close youtube\", \"turn it off\", \"pause\", \"hold on\", \"wait\", \"play\", \"carry on\", \"keep going\", \"resume\", \"unpause\", \"continue\", \"go on\", \"stop\", \"be quiet\", \"shush\", \"quiet\", \"silence\", \"show me\", \"take me to\", \"go to\", \"what's\", \"where's\", \"when's\", \"when does\", \"what is\", \"how's\", \"is it\", \"tell me\", \"the\", \"sky\", \"sun\", \"go down\", \"going down\", \"sunrise\", \"sunset\", \"dawn\", \"dusk\", \"morning\", \"evening\", \"midday\", \"noon\", \"midnight\", \"night\", \"stars\", \"planets\", \"moon\", \"doing\", \"weather\", \"forecast\", \"raining\", \"cold\", \"time\", \"how many\", \"how long\", \"sleeps\", \"days\", \"till\", \"until\", \"left\", \"to go\", \"christmas\", \"today\", \"tonight\", \"tomorrow\", \"tomorrow's\", \"yesterday\", \"next week\", \"last week\", \"do a\", \"backflip\", \"flip\", \"somersault\", \"chaos\", \"mode\", \"go wild\", \"calm down\", \"calm\", \"chill out\", \"good night\", \"everyone\", \"night night\", \"nighty night\", \"bedtime\", \"time for bed\", \"sleep\", \"toads\", \"life\", \"calendar\", \"open\", \"youtube\", \"films and tv\", \"films\", \"movies\", \"telly\", \"settings\", \"games\", \"radio\", \"sam\", \"uncle\", \"lol\", \"dylan\", \"watch\", \"find\", \"search for\", \"please\", \"now\", \"n t s\", \"band camp\", \"stremio\", \"moonlight\", \"pc games\", \"sing along\", \"karaoke\", \"start\", \"[unk]\"]";

    static String grammar() {
        return WORDS.substring(0, WORDS.length() - 1) + Celestial.grammarWords() + "]";
    }

    private static Voice find(String where, String what) {
        what = what.replaceAll("^(some|a bit of) ", "");
        return new Voice(where, what, "Looking for “" + what + "” " + (where.equals("films") ? "in Films & TV" : "on YouTube"));
    }
    private static String when(int d) { return d == 0 ? "" : d == 1 ? " tomorrow" : d == -1 ? " yesterday" : d == 2 ? " the day after tomorrow" : d == 7 ? " a week from now" : d == -7 ? " a week ago" : " two weeks ago"; }

    /** For the local parser test only: "verb|arg|says" for each line typed in. */
    public static void main(String[] a) throws java.io.IOException {
        java.io.BufferedReader in = new java.io.BufferedReader(new java.io.InputStreamReader(System.in, "UTF-8"));
        for (String l; (l = in.readLine()) != null; ) { Voice v = of(l); System.out.println(l + "  ->  " + v.verb + " | " + v.arg + " | " + v.says); }
    }
}
