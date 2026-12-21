# 046: kids mode as blocks, a theory (14 Dec 2026; Laurie: "theorise kids mode blocks"). Blocks 1 to 3 are now built and tested on the stick (see the end); the switch is still off.

**The rule it serves:** whatever a child finds must be the kids' side.
**The idea:** not one lock. Five small blocks, each closing one way round. Any one can be switched on alone, and
each has a plain test. Facts about today are in spec 045; this page is design intent only.

## The five blocks
| # | Block | What it stops | Where it lives | Cost | Test |
|---|---|---|---|---|---|
| 1 | **The door** | A child opening a grown-up's shelf | `Apps.LOCK` (built, off). Four presses on the remote. | none, it exists | OK on Sam asks the code |
| 2 | **The way back** | Home, held OK, Channel keys and "back to" chips landing on a grown-up's things | gra-phene. Home is fixed (045). Chips: hide a grown-up's chip unless a grown-up is the one chosen, whether or not the door is on. | a few lines | Open YouTube as Sam, Home: the people screen, no YouTube chip |
| 3 | **The sound** | A child starting or stopping what a grown-up left playing; seeing its title | gra-phene: play button, media keys and the now-playing words only for the person whose shelf holds that app | a few lines | As nobody chosen, Play/Pause does nothing |
| 4 | **The side door** | Three Home presses reaching the stock home; the stick's own Settings | Cannot be closed from gra-phene alone. The stick's parental PIN is the wall here. | Laurie switches the PIN on | Three Home presses, then any app: the PIN asks |
| 5 | **The small picture and the mic** | A grown-up's video still showing in the corner over a child's shelf; the mic button opening the stock voice app | Picture: set YouTube back to "Only audio", or accept it. Mic: unknown, needs a test. | a setting | Home from YouTube as Sam, choose Dillian: no picture |

## What a child should meet instead (the kids' side)
- Their own shape, their own colour, their own shelf with things on it. Today the shelf is empty.
- A wall that is kind: the built "nope" moments (spec 006), never a warning.
- Warm tile colours on a child's shelf, so the two sides look different at ten feet (`Theme.tileWarm` exists, unused).

## Who is holding the remote? The hard part
gra-phene cannot know. Three ways to treat "nobody chosen yet":
- **A. Nobody chosen is a child** (recommended). The people screen is the kids' side. Blocks 2 and 3 follow from this. A grown-up pays four presses.
- B. Whoever was last on stays on for some minutes. Kinder to grown-ups; a child who picks up the remote inherits it. Spec 004 chose against this.
- C. Time of day: after the children's bedtime the door stands open. Cheap, but it guesses.

## Order to build, if she says yes
1. Block 2 chips and block 3 (small, no decision about the code needed, they only take things away from "nobody").
2. Children's shelves filled, with her and them. Kids' colours.
3. Block 1 on, block 4's PIN on, together, the day before children use it.
4. Test the mic button in a child's hands.

## Hers to decide
- A, B or C above.
- Whether a child may see what is playing (title) even if they cannot stop it.
- Whether the small picture is allowed over a child's shelf.
- The code itself stays Up, Down, Left, Right, or changes.

## How the lock works, as built and tested (14 Dec 2026, 19:15). Laurie: "we need to make it so Dillian can't accidentally get into adult mode"

**One switch: `Apps.LOCK`.** Off (as the stick is now): nothing below happens. On: this is full kids mode.
A ready build with it on is `app/build/gra-phene-kids-mode-on.apk` (147,423 bytes); the stick runs the off build (147,135 bytes).

**The model: nobody chosen is a child.** The top view is the kids' side. A grown-up is only a grown-up while their own shelf is open.

| On the top view (anyone) | Measured on the stick, code on |
|---|---|
| "back to PC games / YouTube / NTS" chips | gone (they were a grown-up's launches) |
| Now-playing button and title for a grown-up's app | gone; the foot shows the sun and moon line instead |
| Play/Pause on the remote | does nothing: tried on the top view, the big sky and in life, the player's state did not change |
| OK on Sam or Uncle Lol | four boxes and "Grown-up code"; Up, Down, Left, Right opens the shelf |
| OK on Dillian or Leilani | their shelf, no code |

| On a grown-up's open shelf | Measured |
|---|---|
| Now-playing button and title | back |
| Play/Pause | works (paused to playing to paused) |
| Home | back to the top view, shelf put away, nothing of theirs offered |

**How a grown-up's shelf closes again** (all already built): Home, leaving for an app, losing the window, and five minutes untouched.
**Also built:** Home never returns to a grown-up's shelf with the code on; after Home, a grown-up's player is not started again behind the child's screen.

**Two holes found by testing and closed:** Android hands an unanswered Play/Pause to whatever is playing. Handing it to nobody was not enough; the key is now swallowed first thing, in every view.

### Still open in full kids mode
1. **The small picture stays.** A grown-up's YouTube picture (playing or paused) sits over the child's top view. gra-phene cannot close another app's picture. Ways: set YouTube back to "Only audio"; or try telling the player to stop on Home (untested, may or may not close the picture).
2. **The code is four presses anyone can watch.** It stops accidents, not a determined eight-year-old. The real wall is the stick's PIN.
3. **Three Home presses** still reach the stock home. PIN only.
4. **The mic button**: untested in a child's hands.
5. **Sound keeps coming** from a grown-up's app if it was "Only audio", and the child cannot pause it. Kinder rule to consider: a child may pause, never play.
6. **Children's shelves are empty**, so today kids mode offers a child nothing but life, toads and the sky.
7. **A grown-up's way back costs more:** code, then the tile. Idea: after the code, held OK on their shape opens their last app (that shortcut exists; it is switched off under the code today).

### New things jotted while testing
- A stock "Wi-Fi Performance" box (about Bluetooth headsets) appeared over gra-phene at 19:10 and took the remote. It has a "Do Not Show Again" button; hers to press.
- The small picture covers the fifth tile on Sam's top row (PC League), the date in life, and Óró's corner.
- Idea: in kids mode the foot could show a child something of their own in place of now-playing (their toad, their list).
- Idea: a child's shape could shake its head (the built "nope") when Play/Pause is pressed and kept from them, so the key is not simply dead.
