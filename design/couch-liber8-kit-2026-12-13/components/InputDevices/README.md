Three controllers, one focus model: everything becomes up, down, left, right, select, back and menu.

**You provide:** the last input device (from the Android `InputDevice` of the latest event) so the chip and hints can name it.

- REMOTE (Alexa Voice Remote Pro): key events only. Home, volume, power, app buttons and the mic belong to Fire OS.
- PAD (Switch Pro or any Bluetooth pad): handle key events and motion events; hat and stick become D-pad steps with a 0.5 deadzone and the same repeat as a held D-pad.
- PHONE (Fire TV app): sends the remote's keys; its keyboard reaches real text fields only.
- The chip changes on the first press from a new device, never on a timer. Hints match it.
- Details and the honest gaps: Input, and build flags 12 to 14.