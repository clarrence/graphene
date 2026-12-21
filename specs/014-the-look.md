# 014 — the look: tokens, the moon, the TE pass

Status: **built on the emulator, 12 Dec 2026 night: tokens, ten pass points, the moon (gate passed, design/moon-gate-emulator-2026-12-12.png). Not on the stick.** Login-footer point deferred with the login redraw; WASD at 2 px flagged; radius 8 and the dash clouds await Laurie's sofa eye.
Source: the Claude Design project's reply to our handover, kept whole with its three pictures at
`design/design-reply-2026-12-12/`. This spec records only the decisions; the reply is the detail.

## 1. What we adopt as-is (build next, in this order)

1. **The tokens** (reply §1): named colours, four type sizes (floor 28), the 8-multiple grid.
   They are almost all renames of what GridView already hardcodes, so the diff should be small
   and behaviour-free. The two weak rings (Leilani 5.7:1, Uncle Lol 5.5:1) are never text.
2. **The moon** (reply §2): one path, half circle + half ellipse, correct at every phase.
   Lit `MOON`, dark `PANEL_2`, 2 px `LINE` outline. r 48 login / r 22 shelf. Redraws on the
   minute tick only. **Gate:** screenshot against `gra-phene moon phases.png` at phases
   0.12 / 0.25 / 0.38 / 0.5 / 0.62 / 0.75 / 0.88 before trusting it — the design side says its
   Java is translated, not compiled.
3. **The TE pass, all eleven points** (reply §4): wordmark off shelves; ring-only focus; no
   stars below the sky line; human names instead of package names on not-installed tiles;
   one status baseline (y 1000); marks in a 36×36 box; one name baseline; one login footer
   baseline; **radius 16 → 8**; clouds as 6 px dashes; sky line inside the safe area with the
   moon riding it.

## 2. What waits

- **The sticker** (reply §3): fully specified and lovely, but it belongs to the game shelf
  (013), whose on-launcher phase is not started. Its 21 console marks do not exist yet
  (16×16, one colour + holes, 32 bytes each ≈ 672 bytes for all — the design side wants to
  redraw them from scratch, not shrink the old 32×32 pack). Park until 013 phase 2.
- **The login screen after the pass**: the reply drew only the shelf; the login redraw is
  design work still owed.
- **The old couch-liber8 design artifact** has not been updated to match; the reply says so.

## 3. Judgement calls to show Laurie (not blockers)

- **Radius 8** and the **6 px cloud dashes** need looking at from the sofa — the design side
  flagged both as unseen at ten feet.
- The design side pushes back, a little, on "the colourway says who is on": with the person
  gone from the shelf, the ring colour alone is weak for Leilani and Uncle Lol, so **the name
  stays in the row label**. It already does; no change.

## 4. Order of work

Tokens → TE pass → moon (each telly-tested, one commit each; the moon gate in §1.2 is a hard
stop). Sticker and login redraw ride later releases. Nothing installs on the stick until the
12 Dec combined build (the other session's) is confirmed on and behaving.
