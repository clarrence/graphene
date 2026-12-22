package tv.graphene.flash;

import android.app.Activity;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.InputDevice;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;

/**
 * Plays one Flash file (specs/051-flash-games.md). The stick's web engine shows one page; that page holds Ruffle, the
 * open-source Flash player, and Ruffle plays the file. Nothing comes from the internet: every address the page asks for is
 * answered here, from this app's own files or from the one game file. Anything else gets "not found".
 *
 * The remote and the controller become a keyboard and a mouse:
 *   arrows / stick: the arrow keys.   OK or A: Space.   B: Shift.   X: Z.   Y: X.   Play: Enter.
 *   Menu (or Start): the pointer. Then arrows move it, OK presses the mouse button, Menu again puts it away.
 *   Back: out.
 * A file beside the game with the same name and ".keys" may change the buttons: lines like "A=UP" or "OK=ENTER".
 */
public class Play extends Activity {
    private static final String HOME = "https://flash.graphene.invalid/";
    private WebView web;
    private Pointer pointer;
    private File swf;
    private boolean ruffle, pointing, pressed;
    private float px, py;
    private long downAt;
    private final HashMap<Integer, Integer> keys = new HashMap<>();
    private int stickX, stickY;      // -1, 0, 1: which arrow the stick is holding

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        String path = getIntent().getStringExtra("swf");
        swf = path == null ? null : new File(path);
        try { getAssets().open("ruffle/ruffle.js").close(); ruffle = true; } catch (java.io.IOException none) { ruffle = false; }
        buttons();

        web = new WebView(this);
        web.setBackgroundColor(0xFF000000);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setMediaPlaybackRequiresUserGesture(false);      // a game's sound starts with the game
        web.getSettings().setAllowFileAccess(false);
        web.getSettings().setBlockNetworkLoads(true);      // belt and braces: the app has no internet permission either
        web.setWebViewClient(new WebViewClient() {
            @Override public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest r) { return answer(r.getUrl().toString()); }
            @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) { return true; }      // a game's links go nowhere
        });
        pointer = new Pointer();
        FrameLayout all = new FrameLayout(this);
        all.addView(web, new FrameLayout.LayoutParams(-1, -1));
        all.addView(pointer, new FrameLayout.LayoutParams(-1, -1));
        setContentView(all);
        web.setFocusable(true); web.requestFocus();
        web.loadUrl(HOME);
    }

    @Override protected void onPause() { super.onPause(); web.onPause(); }
    @Override protected void onResume() { super.onResume(); web.onResume(); }
    @Override protected void onDestroy() { web.destroy(); super.onDestroy(); }

    // ---- the page and its files -----------------------------------------------------------------------------------

    private WebResourceResponse answer(String url) {
        try {
            if (!url.startsWith(HOME)) return none();
            String what = url.substring(HOME.length());
            int q = what.indexOf('?'); if (q >= 0) what = what.substring(0, q);
            if (what.length() == 0) return new WebResourceResponse("text/html", "utf-8", new ByteArrayInputStream(page().getBytes(StandardCharsets.UTF_8)));
            if (what.equals("game.swf") && swf != null && swf.isFile()) return file("application/x-shockwave-flash", new FileInputStream(swf));
            if (what.startsWith("ruffle/") && !what.contains("..")) {
                String kind = what.endsWith(".wasm") ? "application/wasm" : what.endsWith(".js") ? "text/javascript" : "application/octet-stream";
                return file(kind, getAssets().open(what));
            }
        } catch (java.io.IOException gone) { /* falls through to "not found" */ }
        return none();
    }
    private static WebResourceResponse file(String kind, InputStream in) { return new WebResourceResponse(kind, null, in); }
    private static WebResourceResponse none() {
        return new WebResourceResponse("text/plain", "utf-8", 404, "Not Found", new HashMap<String, String>(), new ByteArrayInputStream(new byte[0]));
    }

    /** The one page. Honest when it cannot play: it says which part is missing, and shows each key it is sent. */
    private String page() {
        String name = swf == null ? "" : swf.getName().replaceAll("[<>&\"']", "");
        String why = swf == null ? "No game was asked for."
                : !swf.isFile() ? "The game file is not there, or I may not read the games folder yet. The Mac can allow it."
                : !ruffle ? "The Flash player part (Ruffle) is not in this build yet." : null;
        String head = "<!doctype html><meta charset=utf-8><style>html,body{margin:0;height:100%;background:#000;color:#EEF1F6;"
                + "font:32px sans-serif;overflow:hidden;touch-action:none}#say{position:absolute;left:96px;top:96px;right:96px}"
                + "#k{color:#AEB8C9;margin-top:24px}ruffle-player,ruffle-embed{width:100vw;height:100vh;display:block}</style>";
        if (why != null) return head + "<div id=say>" + name + "<br>" + why + "<div id=k>Back: out</div></div>"
                + "<script>var k=document.getElementById('k');function s(t){k.textContent=t}"
                + "addEventListener('keydown',function(e){s('key down: '+e.key+' ('+e.keyCode+')')});"
                + "addEventListener('keyup',function(e){s('key up: '+e.key+' ('+e.keyCode+')')});"
                + "addEventListener('mousemove',function(e){s('mouse at '+e.clientX+', '+e.clientY)});"
                + "var n=0;addEventListener('click',function(e){document.title='clicks: '+(++n);s('mouse click '+n+' at '+e.clientX+', '+e.clientY)});</script>";
        return head + "<div id=say></div><script>window.RufflePlayer=window.RufflePlayer||{};"
                + "window.RufflePlayer.config={publicPath:'ruffle/',autoplay:'on',unmuteOverlay:'hidden',splashScreen:false,"
                + "letterbox:'on',contextMenu:'off',warnOnUnsupportedContent:false,openUrlMode:'deny',allowNetworking:'none',quality:'medium'};</script>"
                + "<script src='ruffle/ruffle.js'></script><script>"
                + "function fail(e){document.getElementById('say').textContent='" + name + " would not start. '+(e&&e.message?e.message:'')}"
                + "try{var r=window.RufflePlayer.newest(),p=r.createPlayer();document.body.appendChild(p);p.tabIndex=0;"
                + "var api=p.ruffle?p.ruffle():p;var go=api.load({url:'game.swf'});if(go&&go.catch)go.catch(fail);p.focus();"
                + "addEventListener('mousedown',function(){p.focus()});}catch(e){fail(e)}</script>";
    }

    // ---- buttons become keys ----------------------------------------------------------------------------------------

    /** Which button is which keyboard key: the usual ones, then the game's own ".keys" file if it has one. */
    private void buttons() {
        keys.put(KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_SPACE);
        keys.put(KeyEvent.KEYCODE_BUTTON_A, KeyEvent.KEYCODE_SPACE);
        keys.put(KeyEvent.KEYCODE_BUTTON_B, KeyEvent.KEYCODE_SHIFT_LEFT);
        keys.put(KeyEvent.KEYCODE_BUTTON_X, KeyEvent.KEYCODE_Z);
        keys.put(KeyEvent.KEYCODE_BUTTON_Y, KeyEvent.KEYCODE_X);
        keys.put(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE, KeyEvent.KEYCODE_ENTER);
        if (swf == null) return;
        File f = new File(swf.getPath().replaceAll("\\.[^./]*$", "") + ".keys");
        try (java.io.BufferedReader in = new java.io.BufferedReader(new java.io.FileReader(f))) {
            for (String line; (line = in.readLine()) != null; ) {
                String[] p = line.trim().toUpperCase(java.util.Locale.UK).split("\\s*=\\s*");
                if (p.length != 2 || p[0].startsWith("#")) continue;
                int from = KeyEvent.keyCodeFromString("KEYCODE_" + button(p[0])), to = KeyEvent.keyCodeFromString("KEYCODE_" + key(p[1]));
                if (from != KeyEvent.KEYCODE_UNKNOWN && to != KeyEvent.KEYCODE_UNKNOWN) keys.put(from, to);
            }
        } catch (java.io.IOException noFile) { /* the usual buttons stand */ }
    }
    private static String button(String s) {
        switch (s) {
            case "OK": return "DPAD_CENTER";
            case "PLAY": return "MEDIA_PLAY_PAUSE";
            case "REWIND": return "MEDIA_REWIND";
            case "FORWARD": return "MEDIA_FAST_FORWARD";
            case "A": case "B": case "X": case "Y": case "L1": case "R1": case "L2": case "R2": return "BUTTON_" + s;
            default: return s;
        }
    }
    private static String key(String s) {
        switch (s) {
            case "UP": case "DOWN": case "LEFT": case "RIGHT": return "DPAD_" + s;
            case "SHIFT": return "SHIFT_LEFT";
            case "CTRL": return "CTRL_LEFT";
            default: return s;      // SPACE, ENTER, A to Z, 0 to 9
        }
    }

    @Override public boolean dispatchKeyEvent(KeyEvent e) {
        int code = e.getKeyCode();
        boolean down = e.getAction() == KeyEvent.ACTION_DOWN;
        if (code == KeyEvent.KEYCODE_BACK || code == KeyEvent.KEYCODE_BUTTON_SELECT) { if (!down) finish(); return true; }
        if (code == KeyEvent.KEYCODE_MENU || code == KeyEvent.KEYCODE_BUTTON_START) {
            if (down && e.getRepeatCount() == 0) point(!pointing);
            return true;
        }
        if (pointing) {
            int dx = code == KeyEvent.KEYCODE_DPAD_LEFT ? -1 : code == KeyEvent.KEYCODE_DPAD_RIGHT ? 1 : 0;
            int dy = code == KeyEvent.KEYCODE_DPAD_UP ? -1 : code == KeyEvent.KEYCODE_DPAD_DOWN ? 1 : 0;
            if (dx != 0 || dy != 0) { if (down) glide(dx, dy, e.getRepeatCount()); return true; }
            if (code == KeyEvent.KEYCODE_DPAD_CENTER || code == KeyEvent.KEYCODE_BUTTON_A) {
                if (down && e.getRepeatCount() == 0) mouse(MotionEvent.ACTION_DOWN);
                if (!down) mouse(MotionEvent.ACTION_UP);
                return true;
            }
        }
        Integer to = keys.get(code);
        if (to == null) return super.dispatchKeyEvent(e);      // arrows and a real keyboard pass as they are
        if (e.getRepeatCount() == 0) send(to, down);
        return true;
    }
    private void send(int code, boolean down) {
        long now = SystemClock.uptimeMillis();
        web.dispatchKeyEvent(new KeyEvent(now, now, down ? KeyEvent.ACTION_DOWN : KeyEvent.ACTION_UP, code, 0));
    }

    /** The controller's stick and its cross (which Android reports as a second stick) are arrows too. */
    @Override public boolean dispatchGenericMotionEvent(MotionEvent e) {
        if ((e.getSource() & InputDevice.SOURCE_JOYSTICK) != InputDevice.SOURCE_JOYSTICK || e.getAction() != MotionEvent.ACTION_MOVE)
            return super.dispatchGenericMotionEvent(e);
        float x = e.getAxisValue(MotionEvent.AXIS_HAT_X), y = e.getAxisValue(MotionEvent.AXIS_HAT_Y);
        if (x == 0f) x = e.getAxisValue(MotionEvent.AXIS_X);
        if (y == 0f) y = e.getAxisValue(MotionEvent.AXIS_Y);
        int nx = x < -0.5f ? -1 : x > 0.5f ? 1 : 0, ny = y < -0.5f ? -1 : y > 0.5f ? 1 : 0;
        if (pointing) { if (nx != 0 || ny != 0) glide(nx, ny, 6); stickX = stickY = 0; return true; }
        if (nx != stickX) { arrow(stickX, true, false); arrow(nx, true, true); stickX = nx; }
        if (ny != stickY) { arrow(stickY, false, false); arrow(ny, false, true); stickY = ny; }
        return true;
    }
    private void arrow(int way, boolean across, boolean down) {
        if (way == 0) return;
        send(across ? way < 0 ? KeyEvent.KEYCODE_DPAD_LEFT : KeyEvent.KEYCODE_DPAD_RIGHT : way < 0 ? KeyEvent.KEYCODE_DPAD_UP : KeyEvent.KEYCODE_DPAD_DOWN, down);
    }

    // ---- the pointer: a mouse for the menus -------------------------------------------------------------------------

    private void point(boolean on) {
        if (pressed) mouse(MotionEvent.ACTION_UP);
        pointing = on;
        if (on && px == 0f && py == 0f) { px = web.getWidth() / 2f; py = web.getHeight() / 2f; }
        if (on) mouse(MotionEvent.ACTION_HOVER_MOVE);
        pointer.invalidate();
    }
    /** One step of the pointer; a held arrow gathers speed, so a nudge is fine and a hold crosses the screen. */
    private void glide(int dx, int dy, int held) {
        float step = Math.min(48f, 8f + 4f * held);
        px = Math.max(0f, Math.min(web.getWidth() - 1f, px + dx * step));
        py = Math.max(0f, Math.min(web.getHeight() - 1f, py + dy * step));
        mouse(pressed ? MotionEvent.ACTION_MOVE : MotionEvent.ACTION_HOVER_MOVE);
        pointer.invalidate();
    }
    private void mouse(int action) {
        long now = SystemClock.uptimeMillis();
        if (action == MotionEvent.ACTION_DOWN) { pressed = true; downAt = now; }
        if (action == MotionEvent.ACTION_UP) { if (!pressed) return; pressed = false; }
        MotionEvent.PointerProperties[] pp = {new MotionEvent.PointerProperties()};
        boolean hover = action == MotionEvent.ACTION_HOVER_MOVE;
        // Moving is a mouse; pressing is a finger. The web engine ignores a made-up mouse press (it wants a hidden field we may
        // not set; tried 21 Dec 2026: no click), and turns a finger's tap or drag into the same press, move and release.
        pp[0].id = 0; pp[0].toolType = hover ? MotionEvent.TOOL_TYPE_MOUSE : MotionEvent.TOOL_TYPE_FINGER;
        MotionEvent.PointerCoords[] pc = {new MotionEvent.PointerCoords()};
        pc[0].x = px; pc[0].y = py; pc[0].pressure = pressed ? 1f : 0f; pc[0].size = 1f;
        MotionEvent e = MotionEvent.obtain(hover ? now : downAt, now, action, 1, pp, pc, 0, 0,
                1f, 1f, 0, 0, hover ? InputDevice.SOURCE_MOUSE : InputDevice.SOURCE_TOUCHSCREEN, 0);
        if (hover) web.dispatchGenericMotionEvent(e); else web.dispatchTouchEvent(e);
        e.recycle();
    }

    /** The pointer's picture: a ring, drawn only when it moves. Nothing is drawn while it is put away. */
    private final class Pointer extends View {
        private final Paint ink = new Paint(Paint.ANTI_ALIAS_FLAG);
        Pointer() { super(Play.this); setFocusable(false); setClickable(false); }
        @Override protected void onDraw(Canvas g) {
            if (!pointing) return;
            ink.setStyle(Paint.Style.STROKE);
            ink.setStrokeWidth(6f); ink.setColor(0xFF0A0D12); g.drawCircle(px, py, pressed ? 10f : 14f, ink);
            ink.setStrokeWidth(3f); ink.setColor(0xFFEEF1F6); g.drawCircle(px, py, pressed ? 10f : 14f, ink);
        }
    }
}
