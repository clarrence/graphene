package tv.graphene;

import android.view.KeyEvent;

/**
 * Who uses the telly, and which tiles each of them sees. Edit these lists, rebuild.
 * The launcher always starts on the "who's on the couch" screen, and a grown-up's shelf
 * locks again the moment the launcher is left. So what a child finds is never a grown-up's shelf.
 */
final class Apps {
    static final String SETTINGS = "settings";
    /**
     * "My Fire TV" (developer options, about, storage). It opens the settings app itself, so it
     * still works while the stock home cannot load its own screens. Added 12 Dec 2026, when
     * Settings became unreachable from the stock home. See specs/013-game-shelf.md.
     */
    static final String DEVICE = "device";
    static final String GROWN_UPS = "grown-ups";

    static final String[] PEOPLE     = {"Dillian", "Leilani", "Sam", "Uncle Lol"};
    static final boolean[] GROWN_UP  = {false,     false,     true,  true};

    /**
     * The grown-up code: four presses on the direction pad. Change it here.
     * It keeps small children out of the grown-up shelves. It is not a real lock: anyone who
     * watches you press it knows it. The real lock is the stick's own parental PIN on app starts.
     */
    static final boolean LOCK = false;   // OFF (Laurie, 15 Dec 2026: "turn off the kids mode, because it's just annoying"). true: a grown-up's shelf asks for the code.

    static final int[] CODE = {
        KeyEvent.KEYCODE_DPAD_UP, KeyEvent.KEYCODE_DPAD_DOWN, KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.KEYCODE_DPAD_RIGHT,
    };

    /**
     * Each line: what to open; the row it sits in if Android cannot tell us; who sees it
     * (GROWN_UPS, or names from PEOPLE with commas between); and, if wanted, a shorter name.
     * "settings" is special: it opens the stick's own system settings screen.
     * A child's shelf is empty until a grown-up puts a line here with the child's name on it.
     */
    /**
     * The Consoles screen (specs/035): a name, where it would run, and the app that opens it ("" for none yet).
     * Only games Laurie owns. Nothing here is set up until its app is on the stick; the screen says so.
     */
    static final String CORES_DIR = "/data/user/0/com.retroarch.ra32/cores/";
    static final String ROMS_DIR  = "/storage/emulated/0/RetroArch/roms/";
    static final String RA_ACTIVITY = "com.retroarch.browser.retroactivity.RetroActivityFuture";
    static final String FLASH = "tv.graphene.flash";      // the Flash player beside us (flash/, specs/051-flash-games.md)
    static final String ML_TRAMPOLINE = "com.limelight.ShortcutTrampoline";
    static final String SUNSHINE_UUID = "C15C94FB-5564-EE0C-CA8D-FFC206491C7A";
    static final String SUNSHINE_NAME = "The Shard";

    static final String[][] MACHINES = {
        {"Arcade",      "for this stick", "com.retroarch.ra32", "fbneo_libretro_android.so",   "arcade"},
        {"8-bit",       "for this stick", "com.retroarch.ra32", "fceumm_libretro_android.so",  "nes"},
        {"16-bit",      "for this stick", "com.retroarch.ra32", "snes9x_libretro_android.so",  "snes"},
        {"Handheld",    "for this stick", "com.retroarch.ra32", "mgba_libretro_android.so",    "gba"},
        {"PlayStation 1", "for this stick", "com.retroarch.ra32", "pcsx_rearmed_libretro_android.so", "ps1"},
        {"N64",         "for this stick", "com.retroarch.ra32", "mupen64plus_next_gles3_libretro_android.so", "n64"},
        {"Dreamcast",   "for this stick", "com.retroarch.ra32", "flycast_libretro_android.so", "dreamcast"},      // 19 Dec 2026, Laurie: "PlayStation 1, then N64, then Dreamcast"
        {"Jaguar",      "for this stick", "com.retroarch.ra32", "virtualjaguar_libretro_android.so", "jaguar"},
        {"PC games",    "from the Shard", "",                   "",                            ""},      // was "PC classics" (Laurie, 19 Dec 2026)
        {"The Shard",   "PC games",       "com.limelight",      "",                            ""},
    };

    /** Jaguar games on the stick: display name, filename. Laurie's dad's cartridge dumps (54 games, all owned). */
    static final String[][] JAGUAR = {
        {"Air Cars",                             "Air Cars (World).j64"},
        {"Alien vs Predator",                    "Alien vs Predator (World).j64"},
        {"Atari Karts",                          "Atari Karts (World).j64"},
        {"Attack of the Mutant Penguins",        "Attack of the Mutant Penguins (World).j64"},
        {"Battle Sphere Gold",                   "Battle Sphere Gold (World).j64"},
        {"Brutal Sports Football",               "Brutal Sports Football (World).j64"},
        {"Bubsy in Fractured Furry Tales",       "Bubsy in Fractured Furry Tales (World).j64"},
        {"Cannon Fodder",                        "Cannon Fodder (World).j64"},
        {"Checkered Flag",                       "Checkered Flag (World).j64"},
        {"Club Drive",                           "Club Drive (World).j64"},
        {"Cybermorph",                           "Cybermorph (World) (Rev 2).j64"},
        {"Defender 2000",                        "Defender 2000 (World).j64"},
        {"Doom",                                 "Doom (World).j64"},
        {"Double Dragon V",                      "Double Dragon V - The Shadow Falls (World).j64"},
        {"Dragon: The Bruce Lee Story",          "Dragon - The Bruce Lee Story (World).j64"},
        {"Evolution: Dino Dudes",                "Evolution - Dino Dudes (World).j64"},
        {"Fever Pitch Soccer",                   "Fever Pitch Soccer (World) (En,Fr,De,Es,It).j64"},
        {"Fight for Life",                       "Fight for Life (World).j64"},
        {"Flashback",                            "Flashback - The Quest for Identity (World) (En,Fr).j64"},
        {"Flip Out!",                            "Flip Out! (World).j64"},
        {"Hover Strike",                         "Hover Strike (World).j64"},
        {"Hyper Force",                          "Hyper Force (World).j64"},
        {"I-War",                                "I-War (World).j64"},
        {"Iron Soldier",                         "Iron Soldier (World) (v1.04).j64"},
        {"Kasumi Ninja",                         "Kasumi Ninja (World).j64"},
        {"Missile Command 3D",                   "Missile Command 3D (World).j64"},
        {"NBA Jam T.E.",                         "NBA Jam T.E. (World).j64"},
        {"Pinball Fantasies",                    "Pinball Fantasies (World).j64"},
        {"Pitfall: The Mayan Adventure",         "Pitfall - The Mayan Adventure (World).j64"},
        {"Power Drive Rally",                    "Power Drive Rally (World).j64"},
        {"Protector: Special Edition",           "Protector - Special Edition (World).j64"},
        {"Raiden",                               "Raiden (World).j64"},
        {"Rayman",                               "Rayman (World).j64"},
        {"Ruiner Pinball",                       "Ruiner Pinball (World).j64"},
        {"Sensible Soccer",                      "Sensible Soccer - International Edition (World).j64"},
        {"Skyhammer",                            "Skyhammer (World).j64"},
        {"Soccer Kid",                           "Soccer Kid (World).j64"},
        {"Super Burnout",                        "Super Burnout (World).j64"},
        {"SuperCross 3D",                        "SuperCross 3D (World).j64"},
        {"Syndicate",                            "Syndicate (World).j64"},
        {"Tempest 2000",                         "Tempest 2000 (World).j64"},
        {"Theme Park",                           "Theme Park (World).j64"},
        {"Total Carnage",                        "Total Carnage (World).j64"},
        {"Towers II",                            "Towers II (World).j64"},
        {"Trevor McFur in the Crescent Galaxy",  "Trevor McFur in the Crescent Galaxy (World).j64"},
        {"Troy Aikman NFL Football",             "Troy Aikman NFL Football (World).j64"},
        {"Ultra Vortek",                         "Ultra Vortek (World).j64"},
        {"Val d'Isere Skiing",                   "Val d'Isere Skiing and Snowboarding (World).j64"},
        {"White Men Can't Jump",                 "White Men Can't Jump (World).j64"},
        {"Wolfenstein 3D",                       "Wolfenstein 3D (World).j64"},
        {"Worms",                                "Worms (World).j64"},
        {"Zero 5",                               "Zero 5 (World).j64"},
        {"Zool 2",                               "Zool 2 (World).j64"},
        {"Zoop!",                                "Zoop! (World).j64"},
    };

    /**
     * The games for each of the first five machines: whatever is in its folder under RetroArch/roms, on the stick or on a USB drive,
     * read when the games screen opens. The family's own only. Never null: an empty list is "none", and romsShut says the folder
     * would not open to us. (PlayStation only until 17 Dec 2026; now Arcade, 8-bit, 16-bit and Handheld have their boxes too.)
     */
    static final String[][][] shelf = {{}, {}, {}, {}, {}, {}, {}};
    static final String[] WHOSE = {"for the arcade", "cartridges and tapes", "cartridges and discs", "cartridges", "your brother’s discs", "cartridges", "discs"};

    /**
     * Where each card's games live (18 Dec 2026, 38 more RetroArch cores): a folder under RetroArch/roms, the kinds of file in it,
     * and the core that plays them. A card shows the games of all its folders together. The first folder of each card is the one
     * it had before. Saturn, Dreamcast, 3DO and CD-i have cores in RetroArch but no card: likely too slow here (unmeasured).
     */
    static final String[][][] FOLDERS = {
        {{"arcade", "zip|7z", "fbneo"}, {"mame", "zip", "mame2003_plus"},
         {"flash", "swf", "flash"}},      // Flash games (specs/051-flash-games.md): not RetroArch; FLASH, our own small player, opens them
        {{"nes", "nes|unf|fds|zip", "fceumm"}, {"mastersystem", "sms|zip", "genesis_plus_gx"}, {"atari2600", "a26|bin|zip", "stella2014"},
         {"atari5200", "a52|bin|zip", "a5200"}, {"atari7800", "a78|bin|zip", "prosystem"}, {"atari800", "atr|xex|xfd|car|zip", "atari800"},
         {"colecovision", "col|rom|zip", "gearcoleco"}, {"intellivision", "int|bin|rom|zip", "freeintv"}, {"odyssey2", "bin|zip", "o2em"},
         {"vectrex", "vec|bin|zip", "vecx"}, {"msx", "rom|mx1|mx2|dsk|zip", "bluemsx"}, {"c64", "d64|t64|prg|crt|tap|zip", "vice_x64"},
         {"zxspectrum", "tzx|tap|z80|sna|zip", "fuse"}, {"amstradcpc", "dsk|sna|cdt|zip", "cap32"}},
        {{"snes", "sfc|smc|zip", "snes9x"}, {"megadrive", "md|gen|smd|bin|zip", "genesis_plus_gx"}, {"megacd", "chd|cue|iso", "genesis_plus_gx"},
         {"sega32x", "32x|zip", "picodrive"}, {"pcengine", "pce|zip", "mednafen_pce_fast"}, {"pcenginecd", "chd|cue", "mednafen_pce_fast"},
         {"neogeocd", "chd|cue", "neocd"}, {"amiga", "adf|hdf|lha|zip", "puae2021"}, {"dos", "zip|dosz|exe", "dosbox_pure"}},
        {{"gba", "gba|gb|gbc|zip", "mgba"}, {"gameboy", "gb|gbc|zip", "gambatte"}, {"gamegear", "gg|zip", "genesis_plus_gx"},
         {"lynx", "lnx|zip", "handy"}, {"ngp", "ngp|ngc|zip", "mednafen_ngp"}, {"wonderswan", "ws|wsc|zip", "mednafen_wswan"},
         {"nds", "nds|zip", "desmume2015"}, {"virtualboy", "vb|vboy|zip", "mednafen_vb"}, {"psp", "iso|cso|pbp", "ppsspp"},
         {"pokemini", "min|zip", "pokemini"}, {"gameandwatch", "mgw", "gw"}},
        {{"ps1", "chd|cue|bin|iso|pbp", "pcsx_rearmed"}},
        {{"n64", "n64|z64|v64|zip", "mupen64plus_next_gles3"}},
        {{"dreamcast", "chd|cdi|gdi", "flycast"}},      // a card since 19 Dec 2026; how well the stick plays it is unmeasured
    };

    /** Machine files that sit beside the games (RetroArch looks for them there) and must not show as games. */
    static final java.util.regex.Pattern BIOS = java.util.regex.Pattern.compile(
        "(?i)neogeo|colecovision|exec|grom|o2rom|5200|disksys|gba_bios|syscard\\d|lynxboot|bios.*|scph\\d+|kick\\d+.*|panafz\\d+|cdimono\\d");

    /** The core for a game file, from the folder it sits in. Null if the folder is not one of ours. */
    static String coreFor(String file) {
        String folder = new java.io.File(file).getParentFile().getName();
        for (String[][] card : FOLDERS) for (String[] f : card) if (f[0].equals(folder)) return f[2];
        return null;
    }
    static boolean romsShut;
    static void scan(android.content.Context c) {
        java.util.List<java.io.File> roots = new java.util.ArrayList<>();
        roots.add(new java.io.File(ROMS_DIR));
        // Android will not let an app list /storage itself (that null crashed us, 16 Dec 2026), so it is asked for the drives.
        if (android.os.Build.VERSION.SDK_INT >= 30) {
            android.os.storage.StorageManager sm = (android.os.storage.StorageManager) c.getSystemService(android.content.Context.STORAGE_SERVICE);
            if (sm != null) for (android.os.storage.StorageVolume v : sm.getStorageVolumes())
                if (!v.isPrimary() && v.getDirectory() != null) roots.add(new java.io.File(v.getDirectory(), "RetroArch/roms"));
        }
        romsShut = c.checkSelfPermission(android.Manifest.permission.READ_EXTERNAL_STORAGE) != android.content.pm.PackageManager.PERMISSION_GRANTED;
        for (int m = 0; m < shelf.length; m++) {
            java.util.List<String[]> found = new java.util.ArrayList<>();
            for (java.io.File r : roots) for (String[] where : FOLDERS[m]) {
                java.io.File d = new java.io.File(r, where[0]);
                String[] names = d.list();
                if (names == null) continue;
                boolean cues = java.util.Arrays.toString(names).contains(".cue");
                for (String n : names) {
                    int dot = n.lastIndexOf('.');
                    if (dot < 1 || n.charAt(0) == '.') continue;
                    String base = n.substring(0, dot), kind = n.substring(dot + 1).toLowerCase(java.util.Locale.UK);
                    if (!kind.matches(where[1]) || kind.equals("bin") && cues || BIOS.matcher(base).matches()) continue;   // a .bin beside a .cue is the cue's own data; neogeo.zip is a machine, not a game
                    int paren = base.indexOf('(');
                    found.add(new String[] {paren > 1 ? base.substring(0, paren).trim() : base, new java.io.File(d, n).getPath()});
                }
            }
            // Games on the Shard and not on the stick (spec 059): on the shelf too, fetched when chosen.
            java.util.HashSet<String> here = new java.util.HashSet<>();
            for (String[] g : found) here.add(new java.io.File(g[1]).getName());
            for (String[] where : FOLDERS[m]) for (String[] g : Fetch.listed(c, where[0])) {
                String n = g[0];
                int dot = n.lastIndexOf('.');
                if (dot < 1 || here.contains(n) || !n.substring(dot + 1).toLowerCase(java.util.Locale.UK).matches(where[1])
                        || BIOS.matcher(n.substring(0, dot)).matches()) continue;
                here.add(n);
                found.add(new String[] {Fetch.plain(n), Fetch.MARK + where[0] + "/" + n});
            }
            java.util.Collections.sort(found, new java.util.Comparator<String[]>() {
                public int compare(String[] a, String[] b) { return a[0].compareToIgnoreCase(b[0]); }
            });
            shelf[m] = found.toArray(new String[0][]);
        }
    }

    static final String[][] TILES = {
        {"com.stremio.one",      "WATCH", GROWN_UPS, "Films & TV"}, // names say what a tile is for, not what the
        {"app.smarttube.fdroid", "WATCH", GROWN_UPS, "YouTube"},    // app is called (Laurie, 13 Dec 2026)
        {"com.limelight",        "PLAY",  GROWN_UPS, "PC games"},   // (014: never a package name on screen)
        // Football managers, Sam's shelf only (Laurie, 12 Dec 2026). 19 Dec: one tile of their own instead of app icons,
        // opening his football games as Retro games opens the Jaguar: "those games are just for Sam".
        {"football:",             "PLAY", "Sam", "Football games"},
        {"nl.sanderjanssen.ntstv",  "LISTEN", "Uncle Lol", "NTS"},       // music, Uncle Lol's shelf only
        {"com.bandcamp.android",    "LISTEN", "Uncle Lol", "Bandcamp"},  // (Laurie, 12 Dec 2026)
        {"au.com.shiftyjelly.pocketcasts", "LISTEN", "Uncle Lol", "Pocket Casts"},      // its own telly version (Laurie, 17 Dec 2026)
        {"tv.oro",                  "LISTEN", "Uncle Lol", "\u00d3r\u00f3"},      // her sing-along app, 003-Oro (Laurie, 14 Dec 2026: "Where's my app?")
        // No "Settings" tile: ACTION_SETTINGS resolves (by priority) to com.amazon.tv.launcher, the
        // stock-home package, which is DNS-broken AND watched by HomeService, so that tile only ever
        // bounced back to us. The real Settings app (com.amazon.tv.settings.v2) has no all-settings
        // home outside the launcher; its working entry is DeviceActivity, which "The stick" opens.
        // Verified on the stick 13 Dec 2026, see specs/013-stick-fixes.md. SETTINGS constant kept for DEVICE's shared branch.
        // Consoles (Laurie, 13 Dec 2026): a first sketch of a new part. "console:" lines are not apps. Three are
        // games that would run on the stick itself, and are not set up; the last one opens the PC in the attic.
        // Laurie, 14 Dec 2026: "bring back in the awesome retro console stuff, icon and stuff that I had". The four
        // drawn machines stand on the shelf again; each opens the Consoles screen (specs/035) on its own machine.
        // Laurie, 16 Dec 2026: "I think perhaps it's one subfolder." One tile, beside PC games, opens the one games screen.
        {"console:",              "PLAY", GROWN_UPS, "Retro games"},
        {DEVICE,                 "MORE",  GROWN_UPS, "Settings"},    // the usual name for it (Laurie asked, 13 Dec 2026)
    };

    /**
     * Suggestions: a short text list of things to watch, one list for children and one for grown-ups.
     * OFF by default, and off means the code is not even in the app. The launcher never asks the internet
     * for it: tools/suggest.py on the Mac makes a small file and puts it on the stick. See specs/005.
     */
    static final boolean SUGGEST = false;

    /** Behind Sam's "Football games" tile: {name on the card, the app}. The name also finds a cover in graphene/covers. */
    static final String[][] FOOTBALL = {
        {"Ultimate Soccer Manager 2",     "no.mwmai.usm2.debug"},
        {"PC League",                     "no.mwmai.pcleague.debug"},
        {"Ultimate Soccer Manager 98-99", "tv.graphene.usm"},       // our own port, read from Sam's disc
    };

    /** Does this person see this tile? */
    static boolean sees(int person, int tile) {
        String who = TILES[tile][2];
        if (GROWN_UPS.equals(who)) return GROWN_UP[person];
        return ("," + who + ",").contains("," + PEOPLE[person] + ",");
    }

    /** Is this app on any child's shelf? What is not, a child is never offered (spec 046). */
    static boolean kidsMay(String pkg) {
        // Laurie, 21 Dec 2026: Sam is 40, a grown-up; Dillian and Leilani are the children. His football games are not a child's.
        for (int t = 0; t < TILES.length; t++)
            if (TILES[t][0].equals(pkg))
                for (int p = 0; p < PEOPLE.length; p++) if (!GROWN_UP[p] && sees(p, t)) return true;
        return false;
    }

    private Apps() {}
}
