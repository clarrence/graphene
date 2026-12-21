#!/usr/bin/env python3
"""Recolour Laurie's line icons (design/veg-icons/source, from SVG Repo) into gra-phene's own colours.
Each icon is one line shape (#333333) plus at most two accent shapes. Run: python3 tools/veg_recolour.py"""
import glob, os, re
HERE = os.path.join(os.path.dirname(__file__), "..", "design", "veg-icons")
LINE = {"night": "#EEF1F6", "day": "#0F1722"}          # Theme.ink
# The four people's colours, the audio violet, and one soft red the palette lacked.
GOLD, ORANGE, LIME, BLUE, VIOLET, ROSE, CREAM = "#FFB900", "#EE5A22", "#AAEA49", "#2A85FF", "#A78BFF", "#E8506A", "#FFE999"
BY_OLD = {"#2aff2a": LIME, "#fba021": ORANGE, "#ff4d4c": ROSE, "#355fd1": VIOLET, "#f0b210": GOLD}
BY_ICON = {"banana": GOLD, "lemon": GOLD, "potatoes": CREAM, "blueberry": BLUE, "mushrooms": CREAM, "orange": ORANGE, "mango": GOLD,
           "paprika": ROSE, "paprikas": ORANGE}
for path in sorted(glob.glob(os.path.join(HERE, "source", "*.svg"))):
    name = os.path.basename(path)
    slug = name.split("-", 1)[1][:-4]
    svg = open(path).read()
    for mode, ink in LINE.items():
        def swap(m):
            old = m.group(1).lower()
            if old == "#333333": return "fill:" + ink
            if slug == "avocado" and old == "#f0b210": return "fill:" + GOLD      # the stone
            return "fill:" + BY_ICON.get(slug, BY_OLD.get(old, old))
        out = re.sub(r"fill:(#[0-9a-fA-F]{6})", swap, svg)
        if mode == "day":      # three colours are too pale on white: deepen them
            for pale, deep in ((LIME, "#63A91F"), (CREAM, "#C08A2B"), (GOLD, "#E39E00")): out = out.replace("fill:" + pale, "fill:" + deep)
        open(os.path.join(HERE, mode, slug + ".svg"), "w").write(out)
print("done")
