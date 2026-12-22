# Failure states, drawn honestly

Each says what failed, what still works, and offers one action. All four are drawn in FailureStates.

| State | Headline | Line under it | Action |
|---|---|---|---|
| Offline | No internet. | The stick can't reach the network. Game Mode and Kids still work. Field frozen, last seen N min ago. | Open network settings |
| No games | No games found :( | Add your own dumps to the folder you chose in Settings. | Open settings |
| Mic refused | Microphone is off. | liber8 can't hear you. Nothing was recorded. | Open permissions |
| Voice server asleep | The Shard isn't answering. | Voice needs it. It may be asleep. Last answered N min ago. | Try again |

Rules:
- The orb never fakes a state: offline is a hollow dashed ring, refused-mic is a ring with a slash and the word "off".
- Ages count up live in words. Past 30 minutes they go `ink-stale`.
- Never "Something went wrong". Never an apology.
- If a recovery can't be done from the remote, say so. Do not show a button that does nothing.
