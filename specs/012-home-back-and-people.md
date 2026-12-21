# 012: Home, Back and the people

*12 Dec 2026. From Laurie's thought: "the home/back etc navigation needs more tuning to our system of profiles we are constructing". Section 2 is built (release 3). Section 3 is a proposal and waits for her.*
*The app switcher strand (S3) moves to spec 017 and leans on this one: switching is Home, then OK.*

## 1. What was wrong

Every way out of a shelf (Home, Back, opening an app) forgot who you were. The people screen came up with Dillian lit, and your shelf opened on its first tile. For Uncle Lol, going from NTS to YT-updater was Home, Right, Right, Right, OK, then back along the shelf.

## 2. Built: the couch remembers

| You do | Before | Now |
|---|---|---|
| Home from an app | People screen, Dillian lit | People screen, **you** lit. OK opens your shelf **on the tile you left** |
| Back from your shelf | People screen, Dillian lit | People screen, you lit |
| Nobody presses anything for 10 minutes | The highlight stayed where it was | It goes back to the first child |

The kids-first rule is untouched: a grown-up's shelf is still put away the moment the launcher is left, or after 5 idle minutes. Places are kept in memory only and are gone if gra-phene restarts.

Tested on the virtual telly, 12 Dec: person and tile kept after NTS and back; highlight back on Dillian after 12 idle minutes (screenshot taken); telly test 10 of 10.

**Known cost:** for ten minutes after Uncle Lol leaves, one OK opens his shelf. Before, it took three Rights first. With the grown-up code off (`Apps.LOCK = false`) neither was a lock.

> **Decided, 12 Dec 2026 (Laurie):** "home should go back to whatever user is logged in maybe" —
> yes, and for **everyone**, not kids-only: "the more stringent rules around kids/adults can
> follow when we have honed our UI and design". So build §3 with no per-person carve-out:
> Home from an app → the shelf of whoever is on (within the 10-minute memory); Home again →
> the people screen; Back goes up one step.

> **Built, 12 Dec 2026 evening** (`GridView.home()`, one method and one constant). How the two
> Home meanings are told apart: time since the launcher was last left (`leftAt`). A Home press on
> the couch bounces back through the stock home in about 270 ms; an app visit lasts seconds to
> hours. The line is `BOUNCE_MS = 4000`. A kid's shelf was never put away on leaving, so for kids
> the first branch changes nothing — the new behaviour is grown-ups coming back to their shelf,
> and Home-on-a-shelf going up to the people.
>
> Guard found on the virtual telly: a recreated activity has `leftAt == 0`, so "away" would count
> from boot and open a shelf uninvited; branch 1 now also requires `leftAt > 0` (a fresh instance
> goes to the people screen, as before).
>
> Measured (virtual telly, 12 Dec, build 21,794 bytes): Uncle Lol's shelf reopens after a 7 s NTS
> visit (screenshot `design/`); a 2 s away-and-back on a shelf lands on the people with the person
> still lit; the standard regression passed 10 of 10 with 0 drawings at rest. **Unmeasured:** the
> real Home button on the stick — the emulator has no stock home, so the HomeService path (and the
> other session's new churn guard, see their onScreen flag) is stick-only. The quick-return corner
> for a grown-up (out and back inside 4 s lands on the people, one OK reopens) is accepted.

## 3. The rule (built, see above)

One rule for both buttons: **Back goes up one step. Home goes to your shelf, and Home again goes to the people.**

| Where you are | Home | Back |
|---|---|---|
| In an app | Your shelf, on that tile | The app's own business |
| On your shelf | The people | The people |
| On the people screen | Nothing (a blink) | Nothing (a lean) |

Costs to know:
- **It loosens "kids first".** Press Home in Uncle Lol's film and a child is on his shelf. Laurie's rule of 3 Dec says no grown-up shelf survives leaving, so this is hers to change. A middle way: children's shelves behave like this, grown-ups' keep today's behaviour.
- Three quick Homes is the way out to the stock home (`specs/003`). Home, Home becomes a normal thing to do, so the escape needs watching.
- Children's shelves already stay open after Home; today there is no Home route from a child's shelf to the people, only Back.

## 4. Found on the way

After an install the stick is left on the stock home, where Home does nothing because no new window opens (`specs/003`, known behaviour). gra-phene has to be opened once from the app list.
