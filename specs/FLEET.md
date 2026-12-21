# gra-phene: how the fleet is run

Modelled on Laurie's `animation timings.xlsx` (read 3 Dec 2026), sheet "Microjoys", tier Bronze x5:
five small pieces, thirteen steps, every make followed by a check by someone who did not make it.

## Who plays which role

| Role in the spreadsheet | Played by | Does | Never does |
|---|---|---|---|
| Client | Laurie, on her phone by the stick | Reviews each RELEASE, approves or amends | n/a |
| Project Management | Claude, this chat | Briefs, gates, releases, the one voice to Laurie | Builds on unreviewed work |
| LE Designer | One small Claude helper | Storyboard as words: what each microjoy teaches or says | Writes code |
| Visual Designer | Laurie's taste; Shard model drafts options | Shapes, colours, the frames | Decides the look alone |
| Motion Designer | One Claude builder | Turns an approved storyboard into code | Invents motion not in section 1b |
| Quality Assurance | One small Claude checker plus the virtual telly | Reads every Shard answer and every build; says pass or fail with evidence | Fixes what it finds |
| External | The Shard (`gpt-oss:20b`) | First drafts in bulk: lines of copy, test lists, log summaries | Anything that ships unchecked |

At most three Claude helpers per job, small models for helpers. The Shard does the bulk drafting.

## The thirteen steps, per batch of five

| # | Spreadsheet step | Here |
|---|---|---|
| 1.1 | PM time | Brief written, budget set |
| 1.2, 1.3 | Storyboard QA (visual, motion) | Storyboard checked against the design tokens and the motion rules |
| 1.4 | Asset creation | Shapes and timings as numbers |
| 1.5, 1.6 | Asset QA | Checked by QA, not by the maker |
| 1.7 | Asset QA fixes | Maker fixes |
| 1.8 | Build | Code |
| 1.9, 1.10 | Build QA | Virtual telly: frames at rest, frames per key, crashes. Then the real stick: RAM, heat |
| 1.11 | Build QA fixes | Builder fixes |
| RELEASE | (PM) | Installed on the stick, screenshot and numbers sent to Laurie's phone |
| 1.12, 1.13 | Asset amends, build amends | One round, from Laurie's notes |

## Gates

- **Storyboard RELEASE** and **Build RELEASE** go to Laurie. Work that depends on her answer waits. Work that does not, carries on.
- A microjoy that draws a frame at rest, allocates while drawing, or adds a library fails QA whatever it looks like.
- Shard output is a draft until QA has read it. QA records what it rejected.
