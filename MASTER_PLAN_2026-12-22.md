# Master plan, 22 Dec 2026 (written about 05:30 by the coordinating chat)

Laurie, by voice: "Write a master plan... and then autonomously do the master plan. Take as long as you need. You have complete access to the stick... test everything that you've done with videos... a private GitHub so I can see this and artifacts for everything that needs artifacts... research everything one last time and then we build. Go hard or go home."

Two launches: **gra-phene V.002 on the stick** and **the portfolio website built on gra-phene**.

## Where we are

| Thing | State |
|---|---|
| On the stick | **V.002** (22 Dec, 06:43): leap to design's eight poses, bead hide fix, one-name system (off), cloud layer (off), ice unlock (off). 1,450,817 bytes. All tests pass. |
| Design | Answered at 04:14 with four proposals (leap poses, name system, six ice frames, a cloud). Laurie has seen none. |
| Website | v0000.001 tagged in `005-portfolio`, local only, private artifact with no client film. |
| GitHub | Not signed in on this Mac. A safe one-commit export exists but is a day old. |

## The plan, in order

### A. The stick, V.002 — DONE
1. ~~**Candidate 5 on the stick, filmed.**~~ Done. c5 filmed, five flights timed.
2. ~~**Find why stargazing is slow.**~~ Done. GPU-bound at 53 ms median — the base sky drawing (gradient, shapes, stars, labels) is the cost, not any single feature.
3. ~~**Soak test.**~~ Done. 19 voice words, 0 crashes, 0 ANRs, memory steady (22.9 MB native). Screenshots committed as `78bcbcf`.
4. ~~**Land the chats' fixes.**~~ Done. Leap to design's eight poses, bead hide fix, one-name system, cloud layer, card placement. Committed `b70c0cc`.
5. ~~**Candidate 6 = V.002.**~~ Done. 1,450,817 bytes, all nine tests pass, on the stick since 06:43 (`9e1c07e`). Release note in `specs/RELEASES.md`.
6. ~~**Voice feedback.**~~ Already built: `orderWords` and `orderSays` draw what the voice heard at y=850 and y=924 for 5.2 s.

### B. The website — CHECKED
7. ~~**Check v0000.001.**~~ Done (22 Dec, 06:52). Home, shelf (Learning films) and sky view all render at desktop and mobile. Clock ticks, weather words appear, stars draw, thumbnails load, "not cleared" labels show. No JS errors. Four screenshots saved.
8. **Decisions parked for Laurie** (below) stay parked; nothing goes public.

### C. Where Laurie can see it
9. ~~**Private artifact.**~~ Done. "gra-phene, where we are" at https://claude.ai/artifact/BPRV825kDySgbX5frb2sDz — stick screenshots, feature tables, decision queue. Needs updating with V.002 and portfolio check.
10. **GitHub private backup:** blocked on `gh auth login`.

### D. Research, one last time — DONE
11. ~~**Research pass.**~~ Done. GPU-bound sky confirmed by bisection (no single feature fix). Soak method tested (typed voices + memory watch). Folded into A.2 and A.5.

## What I will not do without Laurie
- Switch on ice, cloud, jazzy steps or design's new looks: he sees pictures first.
- Put client film or the Steps film in any artifact or on GitHub.
- Push anything before he has signed in, or make anything public.
- Feed real sound to the stick's microphone: an app cannot open it; only the held mic button can. "Voices" in the soak are typed words. Real voices need him and the remote.

## Waiting on Laurie
- `gh auth login` in a terminal (GitHub).
- Ice or glass; the short underline; cloud on or off; front page of the site; the "Hard-seam loops" artifact (client film): keep or delete.
- Trying the Pro controller in a PlayStation game (checklist in spec 061, section 6).
