#!/usr/bin/env python3
"""The world's sky names (spec 053): check each line against its source page, and bake them into SkyNames.java.
   tools/sky_names.py check    fetches every source page (on the Mac; the launcher never does) and looks for the words
   tools/sky_names.py bake     writes the rows between the DATA marks in app/src/tv/graphene/SkyNames.java
   tools/sky_names.py lines    prints the drawn lines"""
import sys, os, re, html, hashlib, urllib.request, tempfile, unicodedata
HERE = os.path.dirname(os.path.abspath(__file__))
TSV = os.path.join(HERE, '..', 'specs', '053-world-sky-names.tsv')
JAVA = os.path.join(HERE, '..', 'app', 'src', 'tv', 'graphene', 'SkyNames.java')
STELLARIUM = 'https://raw.githubusercontent.com/Stellarium/stellarium-skycultures/master/'
URL = {'IAU': 'https://exopla.net/star-names/modern-iau-star-names/',
       'HOK': 'http://archive.hokulea.com/ike/hookele/hawaiian_star_lines.html',
       'ASSA': 'https://assa.saao.ac.za/astronomy-in-south-africa/ethnoastronomy/'}
WIDE = 46
SHAPE = {'Orion, the hunter': 'Orion', 'the Plough': 'the Plough', 'Cassiopeia': 'Cassiopeia', 'the Swan': 'the Swan', 'the Twins': 'the Twins', 'the Lion': 'the Lion'}

def url(key):
    if key.startswith('S:'): return STELLARIUM + key[2:]
    if key.startswith('TEA:'): return 'https://www.teanglann.ie/en/fgb/' + key[4:]
    if key.startswith('LG:'): return 'https://learngaelic.net/litirbheag/litir.jsp?l=' + key[3:]
    return URL[key]

def rows():
    out = []
    for raw in open(TSV, encoding='utf-8'):
        if raw.startswith('#') or not raw.strip(): continue
        body, lead, name, meaning, key, words, conf = raw.rstrip('\n').split('\t')
        glue = lambda a, b: a + (' ' if a.endswith((' of', ' across')) else ', ') + b      # "part of Tiānjīn", "across the Swan"
        # The brief form for design's one name system (22 Dec 2026): one line, the name then the people ("Hoku-lei, in Hawaiian").
        # Nothing is dropped that changes the claim: "part of" stays with the name, other notes and the shape go in brackets;
        # with no name in Latin script the meaning stands in ("the Fire Star, in China").
        people, _, note = lead.partition(', ')
        joins = lead.endswith((' of', ' across'))      # "part of" and "across" belong to the word after them
        notes = [note] if note else []; core = name or meaning
        if body in SHAPE and 'the belt' not in lead: notes = [note + ' ' + SHAPE[body]] if joins and note else notes + [SHAPE[body]]
        elif name and joins and note: core = note + ' ' + name; notes = []
        brief = core + ', ' + people + (' (' + ', '.join(notes) + ')' if notes else '')
        if body in SHAPE and 'the belt' not in lead: lead = glue(lead, SHAPE[body])      # a shape's line is shown on a star's card, so it says which shape
        line = (glue(lead, name) if name else lead) + ': ' + meaning
        out.append(dict(body=body, lead=lead, name=name, meaning=meaning, key=key, words=words.split(';;'), conf=conf, line=line, brief=brief))
    return out

def page(u, cache):
    f = os.path.join(cache, hashlib.md5(u.encode()).hexdigest())
    if not os.path.exists(f):
        req = urllib.request.Request(u, headers={'User-Agent': 'Mozilla/5.0 (research reader)'})
        open(f, 'wb').write(urllib.request.urlopen(req, timeout=40).read())
    t = open(f, 'rb').read().decode('utf-8', 'replace')
    if '<html' in t[:3000].lower() or '<!doctype' in t[:300].lower():
        t = re.sub(r'(?is)<(script|style).*?</\1>', ' ', t); t = re.sub(r'<[^>]+>', ' ', t); t = html.unescape(t)
    return unicodedata.normalize('NFC', re.sub(r'\s+', ' ', t))

def cut(line):
    if len(line) <= WIDE: return [line]
    at = line.rfind(' ', 0, WIDE + 1); half = line.find(' ', len(line) // 2); colon = line.find(': ')
    if 0 < colon < WIDE and len(line) - colon - 2 <= WIDE: at = colon + 1
    elif 0 < half <= WIDE: at = half
    return [line[:at], line[at + 1:]]

def main():
    what = sys.argv[1] if len(sys.argv) > 1 else 'lines'; rs = rows(); bad = 0
    if what == 'check':
        cache = sys.argv[2] if len(sys.argv) > 2 else tempfile.mkdtemp(); os.makedirs(cache, exist_ok=True)
        for r in rs:
            try: text = page(url(r['key']), cache)
            except Exception as e: print('NO PAGE ', r['line'], '|', url(r['key']), e); bad += 1; continue
            missing = [w for w in r['words'] if w not in text]
            low = text.lower()      # a dictionary page may abbreviate its headword (An C~), so each long word of the name is looked for
            if r['name'] and not all(w.lower() in low for w in r['name'].split() if len(w) > 3): missing.append('name: ' + r['name'])
            if missing: print('MISSING ', r['line'], '|', r['key'], missing); bad += 1
        print(len(rs) - bad, 'of', len(rs), 'lines found on their source page')
    for r in rs:
        parts = cut(r['line'])
        if len(parts) > 2 or any(len(p) > WIDE for p in parts): print('TOO LONG', r['line'], [len(p) for p in parts]); bad += 1
    if what == 'brief':
        for r in rs: print(r['body'].ljust(18), r['brief'])
        print('longest', max(len(r['brief']) for r in rs))
    if what == 'lines':
        for r in rs: print(r['body'].ljust(18), ' / '.join(cut(r['line'])))
    if what == 'bake':
        bodies = []
        for r in rs:
            if r['body'] not in bodies: bodies.append(r['body'])
        q = lambda s: '"' + s.replace('\\', '\\\\').replace('"', '\\"') + '"'
        block = ''.join('        {' + q(b) + ',\n' + ''.join('            ' + q(r['line']) + ',\n' for r in rs if r['body'] == b) + '        },\n' for b in bodies)
        src = open(JAVA, encoding='utf-8').read()
        a, b = src.index('// DATA'), src.index('// END DATA')
        open(JAVA, 'w', encoding='utf-8').write(src[:a] + '// DATA (written by tools/sky_names.py bake from specs/053-world-sky-names.tsv; do not edit here)\n' + block + '        ' + src[b:])
        src = open(JAVA, encoding='utf-8').read()
        a, b = src.index('// BRIEF'), src.index('// END BRIEF')
        block = ''.join('        ' + q(r['line']) + ', ' + q(r['brief']) + ',\n' for r in rs)
        open(JAVA, 'w', encoding='utf-8').write(src[:a] + '// BRIEF (written by tools/sky_names.py bake: each line, then its brief form; do not edit here)\n' + block + '        ' + src[b:])
        print('baked', len(rs), 'lines for', len(bodies), 'bodies')
    sys.exit(1 if bad else 0)
main()
