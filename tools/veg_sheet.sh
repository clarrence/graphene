#!/usr/bin/env bash
# Draws every vegetable in Veg.java on the virtual telly, so a person can look at them (specs/041).
# Builds a throwaway app, tv.vegsheet, from app/src/tv/graphene/Veg.java plus a test view written below,
# installs it on emulator-5584, takes one screenshot per page, prints the month table, then uninstalls it
# and brings gra-phene back to the front. Never point this at the stick.
#
# Usage: tools/veg_sheet.sh [OUT_DIR]          build, install, shoot pages 0-6 into OUT_DIR, uninstall
#        NOINSTALL=1 tools/veg_sheet.sh [OUT]  build only (compile check)
# Pages: 0 all at 96 px (glossy, then muted)   1 glossy at 192 px   2 muted at 192 px
#        3 baskets + the twelve month lines     4 panel, December, sprouts   5 panel, June, strawberry
#        6 panel, December, strawberry, tall space (stacked layout)
set -euo pipefail
HERE="$(cd "$(dirname "$0")/.." && pwd)"
OUT="${1:-$(mktemp -d)}"
EMU="${EMU:-emulator-5584}"
export JAVA_HOME="/opt/homebrew/opt/openjdk@17"; export PATH="$JAVA_HOME/bin:$PATH"
SDK="$HOME/Library/Android/sdk"; BT="$SDK/build-tools/35.0.0"; JAR="$SDK/platforms/android-35/android.jar"
rm -rf "$OUT/src" "$OUT/obj" "$OUT/dex"; mkdir -p "$OUT/src/tv/graphene" "$OUT/src/tv/vegsheet" "$OUT/obj" "$OUT/dex"
cp "$HERE/app/src/tv/graphene/Veg.java" "$OUT/src/tv/graphene/"

cat > "$OUT/AndroidManifest.xml" <<'EOF'
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android" package="tv.vegsheet">
    <uses-sdk android:minSdkVersion="28" android:targetSdkVersion="30" />
    <application android:label="veg sheet" android:theme="@android:style/Theme.Black.NoTitleBar.Fullscreen">
        <activity android:name=".Main" android:exported="true" android:hardwareAccelerated="false"
            android:screenOrientation="landscape">
            <intent-filter><action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" /></intent-filter>
        </activity>
    </application>
</manifest>
EOF

cat > "$OUT/src/tv/vegsheet/Main.java" <<'EOF'
package tv.vegsheet;
public class Main extends android.app.Activity {
    @Override protected void onCreate(android.os.Bundle b) {
        super.onCreate(b);
        tv.graphene.VegSheet.table();
        setContentView(new tv.graphene.VegSheet(this, getIntent().getIntExtra("page", 0)));
    }
}
EOF

cat > "$OUT/src/tv/graphene/VegSheet.java" <<'EOF'
package tv.graphene;
import android.graphics.Canvas;
import android.graphics.Paint;
public class VegSheet extends android.view.View {
    private final int page;
    private final Paint t = new Paint(Paint.ANTI_ALIAS_FLAG);
    public VegSheet(android.content.Context c, int page) { super(c); this.page = page; t.setColor(0xFFE8E4D8); }
    private static final String M = "JFMAMJJASOND";
    public static void table() {
        StringBuilder b = new StringBuilder();
        b.append(String.format("%-16s %-12s %-12s %-12s%n", "", "eat", "sow", "pick"));
        b.append(String.format("%-16s %s %s %s%n", "", M, M, M));
        for (int v = 0; v < Veg.count(); v++) {
            b.append(String.format("%-16s ", Veg.name(v)));
            for (int k = 0; k < 3; k++) {
                for (int m = 0; m < 12; m++) {
                    boolean on = k == 0 ? Veg.eat(v, m) : k == 1 ? Veg.sow(v, m) : Veg.pick(v, m);
                    b.append(on ? (k == 0 ? 'E' : k == 1 ? 'S' : 'P') : '.');
                }
                b.append(' ');
            }
            b.append(Veg.tip(v).length()).append(' ').append(Veg.tip(v)).append('\n');
        }
        for (int m = 0; m < 12; m++) b.append(Veg.line(m).length()).append(' ').append(Veg.line(m)).append('\n');
        for (String s : b.toString().split("\n")) android.util.Log.i("VEGSHEET", s);
    }
    @Override protected void onDraw(Canvas g) {
        g.drawColor(0xFF15191D);
        int W = getWidth(), H = getHeight();
        t.setTextSize(26); t.setTextAlign(Paint.Align.LEFT);
        g.drawText("page " + page + "  " + W + "x" + H, 20, 34, t);
        t.setTextAlign(Paint.Align.CENTER); t.setTextSize(20);
        if (page == 0) {
            float cw = W / 10f;
            for (int k = 0; k < 2; k++) for (int v = 0; v < Veg.count(); v++) {
                float cx = (v % 10 + .5f) * cw, cy = 140 + (v / 10) * 210 + k * 450;
                Veg.draw(g, v, cx, cy, 96, k == 0);
                g.drawText(Veg.name(v), cx, cy + 84, t);
            }
        } else if (page == 1 || page == 2) {
            float cw = W / 7f;
            for (int v = 0; v < Veg.count(); v++) {
                float cx = (v % 7 + .5f) * cw, cy = 170 + (v / 7) * 300;
                Veg.draw(g, v, cx, cy, 192, page == 1);
                g.drawText(Veg.name(v), cx, cy + 130, t);
            }
        } else if (page == 3) {
            Veg.basket(g, 140, 200, 96, 11); Veg.basket(g, 380, 200, 192, 11); Veg.basket(g, 760, 220, 300, 11);
            Veg.basket(g, 140, 520, 96, 5); Veg.basket(g, 380, 520, 192, 5); Veg.basket(g, 760, 540, 300, 5);
            t.setTextAlign(Paint.Align.LEFT); t.setTextSize(26);
            for (int m = 0; m < 12; m++) g.drawText(Veg.line(m), 1000, 120 + m * 70, t);
            g.drawText("December (top) and June (bottom), at 96, 192 and 300 px", 40, 760, t);
        } else {
            int month = page == 5 ? 5 : 11, chosen = page == 4 ? 8 : 17;
            float l, tp, w, h;
            if (page == 6) { l = 600; tp = 50; w = 720; h = 960; } else { l = 80; tp = 80; w = W - 160; h = H - 160; }
            Paint edge = new Paint(); edge.setStyle(Paint.Style.STROKE); edge.setColor(0xFF444C55);
            g.drawRect(l, tp, l + w, tp + h, edge);
            t.setTextSize(30);
            Veg.open(g, l, tp, w, h, month, chosen, t, 0xFFF2EEE2, 0xFF9AA2AA);
        }
    }
}
EOF

find "$OUT/src" -name '*.java' > "$OUT/sources.txt"
javac -Xlint:-options -source 8 -target 8 -bootclasspath "$JAR" -classpath "$JAR" -d "$OUT/obj" @"$OUT/sources.txt"
"$BT/d8" --min-api 28 --lib "$JAR" --output "$OUT/dex" $(find "$OUT/obj" -name '*.class')
"$BT/aapt2" link -I "$JAR" --manifest "$OUT/AndroidManifest.xml" -o "$OUT/unsigned.apk"
(cd "$OUT/dex" && zip -q -j ../unsigned.apk classes.dex)
"$BT/zipalign" -f -p 4 "$OUT/unsigned.apk" "$OUT/aligned.apk"
[ -f "$OUT/debug.keystore" ] || keytool -genkeypair -keystore "$OUT/debug.keystore" -alias a -keyalg EC \
    -groupname secp256r1 -validity 365 -storepass android -keypass android -dname "CN=vegsheet" -noprompt >/dev/null 2>&1
"$BT/apksigner" sign --ks "$OUT/debug.keystore" --ks-pass pass:android --key-pass pass:android --out "$OUT/vegsheet.apk" "$OUT/aligned.apk"
echo "built $OUT/vegsheet.apk; Veg.class $(find "$OUT/obj" -name 'Veg.class' -exec stat -f %z {} \;) bytes (unshrunk)"
[ "${NOINSTALL:-0}" = 1 ] && exit 0

e() { adb -s "$EMU" "$@"; }
e install -r "$OUT/vegsheet.apk" >/dev/null
e logcat -c
for p in 0 1 2 3 4 5 6; do
    for try in 1 2 3; do                 # the virtual telly is shared: shoot only when the sheet is on top
        e shell am start -S -W -n tv.vegsheet/.Main --ei page $p >/dev/null
        sleep 2
        e shell dumpsys activity activities | grep -q "topResumedActivity=.*tv.vegsheet" || continue
        e exec-out screencap -p > "$OUT/page-$p.png"
        e shell dumpsys activity activities | grep -q "topResumedActivity=.*tv.vegsheet" && break
    done
done
e logcat -d -s VEGSHEET:I | sed 's/^.*VEGSHEET: //' | awk '!seen[$0]++' > "$OUT/table.txt"
e uninstall tv.vegsheet >/dev/null
e shell am start -n tv.graphene/.MainActivity >/dev/null || true
echo "pages and table.txt in $OUT"
