# 034: a list per person (Laurie, 14 Dec 2026: "build the to-do list per person")

**State: built, compiles (51,836 bytes), NOT yet run on any telly.**

- **Where:** in the almanac (the life view), under the month, for the person whose shelf it was opened from.
  Opened from the people screen there is no list.
- **What:** up to four short things (38 letters each), kept on the stick only. Nothing leaves it.
- **Ticking:** Menu steps into the list; up and down choose; OK ticks or unticks; Back or Menu goes back to the
  calendar. A ticked thing is struck through and stays until cleared.
- **Writing:** from the Mac for now, because the telly has no keyboard: `tools/todo.sh Sam "feed the cat"`,
  `tools/todo.sh Sam -` (clear the ticked), `tools/todo.sh Sam --` (clear all). The screen says so when a list
  is empty. Voice is the intended way later (specs/030).
- **Decisions made without Laurie, hers to overrule:** four items; lives in the almanac, not on the shelf; a
  child can tick their own list but nobody can write one from the sofa; ticked things do not vanish by themselves.
- **Known weakness:** the message that adds an item is an ordinary app-to-app message, so any app installed on
  the stick could add to a list. Only apps Laurie installed are on it. To close later: accept it from the shell only.
- **To test:** add items on the virtual telly, open the almanac from a shelf, Menu, tick, Back; check nothing
  draws at rest; check a 6-row month does not collide with the list; then the stick.
