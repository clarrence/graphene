package tv.graphene;

import android.app.Activity;
import android.os.Bundle;

/*
 * The origin story (Laurie, 14 Dec 2026), also carried inside the built app as the string "origin":
 *
 *   A wizard whispered to the stick, and it was a hazel switch.
 *   The wizard whispered to the carbon, and the carbon reformed, and was graphene.
 *   The wizard grew, and whispered to the graphene, and it grew, and was graphene aerogel.
 *
 * Hazel switch: the stick. Graphene: the launcher, one sheet thick. Aerogel: the same, grown, and still nearly nothing.
 */
/** The whole app: one screen holding one view. */
public final class MainActivity extends Activity {
    /**
     * True while we are the screen in front. HomeService reads it: if we are already here, a
     * stock-home window announcing itself is that screen churning underneath us, not a Home press.
     */
    static volatile boolean onScreen;

    private GridView view;

    @Override
    protected void onResume() {
        super.onResume();
        onScreen = true;
    }

    @Override
    protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        Tell.listen(getApplicationContext());
        view = new GridView(this);
        view.todoFrom(getIntent().getStringExtra("todo"));
        setContentView(view);
        // The theme is Android's own black full-screen one (ours cost 300 bytes to say the same thing).
        // This line keeps what ours added: the screen appears at once, with no slide or fade.
        getWindow().setWindowAnimations(0);
    }

    /** Kids first: the moment we are no longer in front, a grown-up's shelf is put away. */
    @Override
    protected void onPause() {
        onScreen = false;
        view.paused();
        super.onPause();
    }

    /** Opened again while already running (the app list, or the Home helper): same rule. */
    @Override
    protected void onNewIntent(android.content.Intent again) {
        super.onNewIntent(again);
        view.todoFrom(again.getStringExtra("todo"));   // "Sam|feed the cat", sent from the Mac (specs/034)
        view.magicStop();      // Home called the opening off
        view.lock();
        view.home();   // Home brought us back: the focused one blinks once
    }

    /** Answers "adb shell dumpsys activity tv.graphene" with how long drawing takes. */
    @Override
    public void dump(String prefix, java.io.FileDescriptor fd, java.io.PrintWriter out, String[] args) {
        out.println("graphene draws=" + GridView.draws
                + " last_us=" + GridView.lastDrawNs / 1000 + " air_us=" + GridView.nsAir / 1000 + " sky_us=" + GridView.nsSky / 1000 + " worst_us=" + GridView.worstDrawNs / 1000
                + " ear=" + Music.seen + " music=\"" + Music.last + "\" heard=" + Music.leftPkg);
    }
}
