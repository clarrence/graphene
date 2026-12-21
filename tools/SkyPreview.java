package tv.graphene;
import java.awt.image.BufferedImage; import javax.imageio.ImageIO; import java.io.File;
public class Prev {
    // args: out.png then groups of h cloud wet [skip]
    public static void main(String[] a) throws Exception {
        int n = (a.length - 2) / 4; int cols = Math.min(n, Integer.parseInt(a[1])), rows = (n + cols - 1) / cols;
        BufferedImage im = new BufferedImage(cols * 480, rows * 111, BufferedImage.TYPE_INT_RGB);
        int[] px = new int[Skies.PW * Skies.PH];
        for (int i = 0; i < n; i++) {
            float h = Float.parseFloat(a[2 + i * 4]), c = Float.parseFloat(a[3 + i * 4]), w = Float.parseFloat(a[4 + i * 4]);
            Skies.skip = Integer.parseInt(a[5 + i * 4]);
            Skies.fill(px, h, c, w, 960f, 0f);
            for (int y = 0; y < 111; y++) for (int x = 0; x < 480; x++) {
                int p = px[Math.min(Skies.PH - 1, y * Skies.PH / 111) * Skies.PW + Math.min(Skies.PW - 1, x * Skies.PW / 480)];
                int al = p >>> 24; int r = (p >> 16 & 255) * al / 255, g = (p >> 8 & 255) * al / 255, b = (p & 255) * al / 255;
                im.setRGB((i % cols) * 480 + x, (i / cols) * 111 + y, r << 16 | g << 8 | b);
            }
        }
        ImageIO.write(im, "png", new File(a[0]));
    }
}
