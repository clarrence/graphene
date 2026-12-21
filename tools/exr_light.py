"""Her skies as light, not as pictures (Laurie, 14 Dec 2026: "deeply read the EXRs ... encode it into our APK").
For each sky: the colour of the light in 36 directions round the circle and 8 heights (0 to 90 degrees up),
288 colours, written as hex for GridView.SKY_GLOW. Read from the sky-only 96 x 32 renders made from the EXRs
(land painted out, tone-mapped), blurred so no object survives: only where the light is and what colour.
Run: python3 -I tools/exr_light.py <folder of tiny pngs> key key ...   (prints Java lines)"""
import sys
from PIL import Image, ImageFilter
src = sys.argv[1]
for key in sys.argv[2:]:
    im = Image.open(f"{src}/{key}_png_rgb.png").convert("RGB")
    w, h = im.size
    wide = Image.new("RGB", (w * 3, h))                 # wrap round the circle so the blur has no seam
    for k in range(3): wide.paste(im, (k * w, 0))
    wide = wide.filter(ImageFilter.GaussianBlur(2.2)).crop((w, 0, 2 * w, h))
    small = wide.resize((36, 8), Image.BOX)
    print('        "' + "".join("%02x%02x%02x" % small.getpixel((x, y)) for y in range(8) for x in range(36)) + '",   // ' + key)
