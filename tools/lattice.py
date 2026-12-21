#!/usr/bin/env python3
"""lattice.py - report the gra-phene source files as a bond graph.

Atom = a .java file. Bond = one file refers to another file's top-level class
name as a whole word (undirected, counted once per pair). Graphene wants every
atom bonded to exactly three neighbours, and rings of six.
Report only: always exits 0. Usage: lattice.py [source-folder]
"""
import os
import re
import sys

DEFAULT = os.path.join(os.path.dirname(os.path.abspath(__file__)),
                       "..", "app", "src", "tv", "graphene")
RING_CAP = 2_000_000      # max search steps, so it cannot run away
RING_SHOW = 5


def strip(src):
    """Remove comments and string/char literals (state machine, Java-ish)."""
    out, i, n = [], 0, len(src)
    while i < n:
        c, d = src[i], src[i + 1] if i + 1 < n else ""
        if c == "/" and d == "/":
            while i < n and src[i] != "\n":
                i += 1
        elif c == "/" and d == "*":
            i += 2
            while i < n and not (src[i] == "*" and i + 1 < n and src[i + 1] == "/"):
                i += 1
            i += 2
        elif c == '"' and src.startswith('"""', i):
            i += 3
            while i < n and not src.startswith('"""', i):
                i += 2 if src[i] == "\\" else 1
            i += 3
        elif c in "\"'":
            i += 1
            while i < n and src[i] != c and src[i] != "\n":
                i += 2 if src[i] == "\\" else 1
            i += 1
            out.append(" ")
        else:
            out.append(c)
            i += 1
            continue
        out.append(" ")
    return "".join(out)


def six_rings(adj, cap):
    """Simple 6-cycles, each reported once. Returns (rings, truncated)."""
    names = sorted(adj)
    idx = {a: i for i, a in enumerate(names)}
    found, seen, steps = [], set(), [0]
    truncated = [False]

    def walk(start, path):
        if truncated[0]:
            return
        steps[0] += 1
        if steps[0] > cap:
            truncated[0] = True
            return
        last = path[-1]
        if len(path) == 6:
            if start in adj[last]:
                key = frozenset(path)
                # same vertex set may hold >1 distinct cycle; key on edge set
                edges = frozenset(frozenset((path[k], path[(k + 1) % 6])) for k in range(6))
                if edges not in seen:
                    seen.add(edges)
                    found.append(list(path))
            return
        for nb in sorted(adj[last]):
            # start is the smallest index in the ring: avoids rotations
            if idx[nb] > idx[start] and nb not in path:
                path.append(nb)
                walk(start, path)
                path.pop()

    for s in names:
        walk(s, [s])
        if truncated[0]:
            break
    return found, truncated[0]


def main():
    folder = os.path.normpath(sys.argv[1] if len(sys.argv) > 1 else DEFAULT)
    files = sorted(f for f in os.listdir(folder) if f.endswith(".java")) if os.path.isdir(folder) else []
    if not files:
        print("No .java files found in %s" % folder)
        return 0
    atoms = [f[:-5] for f in files]
    text = {}
    for f, a in zip(files, atoms):
        with open(os.path.join(folder, f), encoding="utf-8", errors="replace") as fh:
            text[a] = strip(fh.read())

    adj = {a: set() for a in atoms}
    for a in atoms:
        for b in atoms:
            if a != b and re.search(r"\b%s\b" % re.escape(b), text[a]):
                adj[a].add(b)
                adj[b].add(a)

    print("gra-phene lattice: %d atoms in %s\n" % (len(atoms), folder))
    order = sorted(atoms, key=lambda a: (-len(adj[a]), a))
    for a in order:
        n = len(adj[a])
        tag = "  OVER-BONDED" if n > 3 else "  free" if n == 0 else ""
        print("%-14s %2d bonds%s" % (a, n, tag))
        if adj[a]:
            print("    -> " + ", ".join(sorted(adj[a])))

    bonds = sum(len(v) for v in adj.values()) // 2
    three = sum(1 for a in atoms if len(adj[a]) == 3)
    big = max(atoms, key=lambda a: (len(adj[a]), a))
    over = [a for a in atoms if len(adj[a]) > 3]
    free = [a for a in atoms if not adj[a]]
    print("\nTotals: %d atoms, %d bonds, %d with exactly three bonds, "
          "%d over-bonded, %d free; largest: %s (%d)"
          % (len(atoms), bonds, three, len(over), len(free), big, len(adj[big])))

    rings, trunc = six_rings(adj, RING_CAP)
    print("\nSix-rings: %d found%s" % (len(rings), " (search capped, count may be low)" if trunc else ""))
    for r in rings[:RING_SHOW]:
        print("  " + " - ".join(r) + " - " + r[0])
    if len(rings) > RING_SHOW:
        print("  ... and %d more" % (len(rings) - RING_SHOW))

    if not over and three == len(atoms):
        verdict = "Graphene-like: every atom has three bonds; %d six-rings." % len(rings)
    else:
        verdict = "Not yet graphene: %s holds %d bonds; %d of %d atoms have three; %d six-rings." % (
            big, len(adj[big]), three, len(atoms), len(rings))
    print("\nVerdict: " + verdict)
    return 0


if __name__ == "__main__":
    try:
        main()
    except Exception as e:  # a report, not a gate
        print("lattice.py error: %s" % e)
    sys.exit(0)
