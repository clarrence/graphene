# 004: People, and kids first

*3 Dec 2026. Status: wireframe built and tested on the virtual telly. Installed on the stick at 20:36 on 3 Dec, not yet seen or tested there.*

## The rule (Laurie)

"If we accidentally go back to the stick it has to be in KIDS MODE, otherwise Dillian could watch anything."

## What is built

1. **The first screen asks who's on the couch.** Four tiles: Dillian, Leilani, Sam, Uncle Lol.
2. **A child's tile opens their shelf.** The shelves are empty until a grown-up adds lines to `Apps.java` with the child's name.
3. **A grown-up's tile says "locked"** and asks for a four-press code on the direction pad. All four presses are taken before it answers, so a wrong guess does not show which press was wrong.
4. **A grown-up's shelf locks again the moment the launcher is left.** The lock is set at four moments: the instant OK opens an app, when the window stops being in front, when the screen is paused, and when the launcher is opened again. Coming back always lands on the people screen. Tested on the virtual telly: OK on Settings then Back, and Home then reopen, both landed on the people screen.
5. **A grown-up's shelf left alone locks itself after 5 minutes.** A code prompt left alone closes after 30 seconds, so a half-typed code is never left for the next person (tested: 33 s, one drawing, prompt gone).
6. **Back** steps out of the code, then out of a shelf. On the people screen it does nothing.
7. Settings, Stremio, SmartTube and Moonlight are on the grown-up shelves only.

## What this is, and is not

- **It is a front door, not a wall.** The code is four presses that anyone watching can learn. It is set in `Apps.java`.
- **The wall is the stick's own parental PIN.** Today every app start asks for it, from our launcher and from the stock home alike. That is what actually stops a child opening an app.
- **Consequence today:** a child cannot start anything alone. A grown-up types the PIN for each app. That may be right for small children; it is Laurie's and Sam's call.
- **The stock home is still reachable** with three Home presses. Apps there ask the same PIN.
- **Honest limit:** if the telly is switched off while the stick stays awake, the stick is told nothing. A grown-up's shelf can then stay open for up to 5 minutes. Whether the stick's own sleep pauses the launcher is not yet tested on the stick.

## Checked by

Two independent checkers on 3 Dec. The first failed it (the lock ran on coming back, not on leaving). The second, after the fix, passed ten paths and failed two: no lock when the telly sleeps without telling us, and no timeout on the code prompt. The prompt timeout is now built. The first is the honest limit above.

## Not built (ideas, not promises)

- A Stremio set up for each person. Stremio decides whether that is possible, not us. Unresearched.
- What Dillian and Leilani want on their shelves. Theirs to choose; a grown-up adds the lines.
- A kinder unlock for grown-ups (stay unlocked for some minutes). Safer first, so not built.
- The TTGI look for the kids' shelves. Private only while the pitch is open.

## Privacy

The children's names are in `Apps.java` on this Mac and inside the app on the stick. Nothing sends them anywhere. Take them out before anything is published.
