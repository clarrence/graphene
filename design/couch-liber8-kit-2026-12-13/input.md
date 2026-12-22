# Input

One focus model for three controllers. liber8 never needs to know which one is talking, except to draw the right button names.

## The rule

Everything moves by D-pad focus. Every controller is turned into the same six actions: **up, down, left, right, select, back**, plus **menu**. Nothing in liber8 needs a pointer, a stick, a long text or a voice.

## Alexa Voice Remote Pro

- Sends key events only, never motion events: D-pad, select, back, menu, play/pause, rewind, fast-forward.
- **Home, volume, power and the app buttons belong to Fire OS.** liber8 cannot read them.
- **Buttons 1 and 2:** cannot open a sideloaded app directly. With an opener app from the Amazon store, button 1 can open liber8. Use that as the "go to liber8" key.
- **Mic button:** Alexa owns it. liber8's voice (the front door) needs its own trigger: hold select for 1 s on the door.

## Switch Pro controller (and other Bluetooth pads)

- Buttons send key events; sticks and some D-pads send motion events (`AXIS_HAT_X/Y`, `AXIS_X/Y`). liber8 handles both: hat and stick become D-pad steps.
- Stick: deadzone 0.5, first repeat at 400ms, then every 140ms (`dur-focus-move`), so held movement matches a held D-pad.
- **Confirm = the bottom face button, back = the right one**, by position, not by printed letter. Nintendo prints A and B the other way round; a setting swaps them.
- **Pairing is untested on your stick.** If it will not pair, use a pad with an Android mode.

## iPhone (Fire TV app, same Wi-Fi)

- The official Amazon Fire TV app sends the same keys as the remote, so it already works with liber8.
- Its keyboard types into standard Android text fields only. liber8's search must be a real text field, not a drawn keyboard.
- Needs a router that passes multicast. If it can't find the stick, that is usually why.
- **Later, maybe:** a liber8 page on the LAN (pairing code on the telly, LAN only, nothing on the internet) for things the Fire TV app can't do. Not needed to start.

## Showing which one is talking

A small chip at top right names the last controller used, in `label`: "REMOTE", "PAD", "PHONE". Hint pills follow it: "OK  open" on the remote, "A  open" on a pad. It changes on the first press from a new device, never on a timer.

## KIDS

- All three controllers drive KIDS the same way.
- Exit is never voice. It is a hidden long-press, with no PIN (your handover v2).
- No keyboard, so the phone's typing does nothing there.

## Game modes

- A pad is the first-class controller; the remote still works for everything.
- Game Mode: Kids: a second pad joining adds a second buddy. Nothing else changes.
- Game Mode: Grown-ups: the pad strip names the connected pad and its battery, with the reading's age. No pad: it says so and shows the remote mapping.
