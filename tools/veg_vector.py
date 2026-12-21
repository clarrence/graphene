#!/usr/bin/env python3
"""Laurie's line vegetables (design/veg-icons/source, from their Graphene.zip, 13 Dec 2026) as Android vector drawings, recoloured.
Ten the set lacks are drawn here in the same hand: one line weight, round ends, two colours. Run from 001-GrapheneCouch."""
import os, re, xml.etree.ElementTree as ET
SRC, OUT = 'design/veg-icons/source', 'app/res/drawable'
GREEN = '#8FD27A'
# number in Veg.java: source drawing, colour of the dark lines, colour of the bright ones
OURS = {0: ('carrot', GREEN, '#FF8F45'), 3: ('potatoes', '#E6C48F', '#C99A5C'), 5: ('garlic', '#EFE6F8', '#EFE6F8'), 6: ('leek', '#B4E08E', '#B4E08E'),
        7: ('lettuce', '#86D3A2', '#86D3A2'), 13: ('paprika', GREEN, '#FFA23F'), 15: ('corn', GREEN, '#FFD257'), 16: ('food', GREEN, '#FF6F6B'),
        17: ('strawberry', GREEN, '#FF6583'), 19: ('grapes', GREEN, '#B79CFF')}
def el(cx, cy, rx, ry): return f'M{cx-rx},{cy} a{rx},{ry} 0 1,0 {2*rx},0 a{rx},{ry} 0 1,0 {-2*rx},0 Z'
# number: turn, then (colour, path) lines
NEW = {
 1: (0, [('#F6E3B4', 'M90,100 C108,78 174,78 192,100 C198,152 160,208 141,258 C122,208 84,152 90,100 Z M112,130 h26 M148,158 h22 M122,188 h18'), (GREEN, 'M141,82 V28 M141,82 L110,40 M141,82 L172,40')]),
 2: (0, [('#F0649A', 'M141,112 C205,112 222,150 214,178 C206,212 170,226 141,232 C112,226 76,212 68,178 C60,150 77,112 141,112 Z M141,232 C141,250 150,256 160,262 M92,168 C92,154 100,144 112,140'), (GREEN, 'M141,112 C141,88 126,76 108,72 C80,70 70,44 84,24 C110,22 122,46 108,72 M141,112 C141,88 156,76 174,72 C202,70 212,44 198,24 C172,22 160,46 174,72')]),
 4: (0, [('#EFAA58', 'M141,56 C141,96 52,106 52,172 C52,218 96,238 141,238 C186,238 230,218 230,172 C230,106 141,96 141,56 Z M141,104 C102,134 102,204 126,238 M141,104 C180,134 180,204 156,238'), (GREEN, 'M141,56 L122,26 M141,56 L160,26'), ('#EFAA58', 'M120,244 v12 M141,244 v16 M162,244 v12')]),
 8: (0, [('#A2E36F', el(141, 132, 88, 88) + ' M141,220 C139,180 140,150 146,118 M140,176 C120,152 102,146 80,148 M143,146 C160,126 178,120 200,122 M60,100 C104,104 140,84 158,46'), ('#E3F2C2', 'M118,222 L114,250 H168 L164,222')]),
 9: (0, [('#A8E36B', 'M141,250 C120,250 112,238 110,224 C82,228 64,206 76,184 C50,174 48,146 70,134 C52,114 66,88 90,92 C88,66 112,54 128,66 C136,46 160,48 166,66 C186,54 206,72 200,94 C224,92 236,114 216,134 C236,146 232,174 206,184 C218,206 200,228 172,224 C170,238 162,250 141,250 Z'), ('#E3F2C2', 'M141,250 V108 M141,206 L110,176 M141,206 L172,176 M141,160 L116,136 M141,160 L166,136')]),
 10: (-24, [('#7FD46B', 'M30,140 C62,236 220,236 252,140 C204,176 78,176 30,140 Z M252,140 L268,112'), ('#C6F08E', el(96, 134, 21, 21) + el(141, 142, 21, 21) + el(186, 134, 21, 21))]),
 11: (-34, [('#8BCB86', 'M40,141 C40,92 222,92 222,141 C222,190 40,190 40,141 Z M222,141 h32'), ('#D4EFB4', el(86, 141, 16, 22) + el(131, 141, 16, 22) + el(176, 141, 16, 22))]),
 12: (-34, [('#6FC47C', 'M50,112 H196 C226,112 226,170 196,170 H50 C26,170 26,112 50,112 Z M62,132 h56 M92,151 h74'), ('#FFD257', 'M220,128 L250,112 V170 L220,154')]),
 14: (0, [('#FF6A55', 'M141,92 C216,66 240,128 228,174 C216,222 176,238 141,238 C106,238 66,222 54,174 C42,128 66,66 141,92 Z M84,170 C80,152 84,140 94,130'), (GREEN, 'M141,92 V46 M141,92 L106,112 M141,92 L176,112 M141,92 V128')]),
 18: (0, [('#FF8098', 'M128,136 L112,252 H136 L141,136 M154,136 L170,252 H146'), (GREEN, 'M141,134 C92,146 50,118 64,86 C60,52 102,38 120,52 C130,26 160,28 166,50 C192,38 224,56 216,88 C232,118 190,146 141,134 Z M141,134 V88')]),
}
def write(n, body):
    open(f'{OUT}/veg{n}.xml', 'w').write('<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="148dp" android:height="148dp" android:viewportWidth="281.25" android:viewportHeight="281.25">' + body + '</vector>\n')
def tidy(d): return re.sub(r'-?\d*\.\d+', lambda m: ('%.1f' % float(m.group())).rstrip('0').rstrip('.') if float(m.group()) else '0', ' '.join(d.split()))
def full(name): return next(f for f in sorted(os.listdir(SRC)) if re.fullmatch(rf'\d+-{name}\.svg', f))
for n, (name, dark, bright) in OURS.items():
    out = []
    def walk(e, tx, ty, fill):
        m = re.fullmatch(r'translate\(([-\d.]+),([-\d.]+)\)', e.get('transform', '') or 'translate(0,0)'); assert m, (name, e.get('transform'))
        tx += float(m[1]); ty += float(m[2])
        st = re.search(r'fill:\s*(#\w+)', e.get('style', '')); fill = (st and st[1]) or e.get('fill') or fill
        if e.tag.endswith('path'):
            c = fill.lstrip('#').lower(); c = c if len(c) == 6 else ''.join(2 * x for x in c)
            r, g, b = (int(c[i:i + 2], 16) for i in (0, 2, 4)); ink = bright if max(r, g, b) - min(r, g, b) > 40 else dark
            out.append(f'<group android:translateX="{tx:.2f}" android:translateY="{ty:.2f}"><path android:fillColor="{ink}" android:pathData="{" ".join(e.get("d").split())}"/></group>')
        for k in e: walk(k, tx, ty, fill)
    walk(ET.parse(f'{SRC}/{full(name)}').getroot(), 0, 0, '#333333'); write(n, ''.join(out))
for n, (turn, lines) in NEW.items():
    p = ''.join(f'<path android:strokeColor="{c}" android:strokeWidth="9.4" android:strokeLineCap="round" android:strokeLineJoin="round" android:pathData="{d}"/>' for c, d in lines)
    write(n, f'<group android:rotation="{turn}" android:pivotX="141" android:pivotY="141">{p}</group>' if turn else p)
