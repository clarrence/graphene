# 044 Lore lines: four wells (14 Dec 2026)

Original kept at `specs/044-lore-lines-before.java.txt`. Structure, arrays, lengths, dates and method signatures are unchanged. Only strings changed. Compiles with javac --release 8 against the Android jar (UTF-8; the Irish letters are written as \u escapes).

Wells: **W1** folk custom and folk magic; **W2** the season outdoors; **W3** political folk ballads and songs; **W4** the Commons Bookshelf (file named, own words).
Confidence: high / med. Anything marked med is worth Laurie's eye. Maximum lengths kept (MONTH 48, OLD 52, CUSTOM 81). Note: `GridView` puts "In <Month>: " before every line that is not on one of the eight old days, MONTH and CUSTOM alike (existing behaviour, unchanged).

## MONTH (shown as "In <Month>: ...")
| # | Line | Well | Source / check |
|---|---|---|---|
| Jan | the orchards are wassailed on Old Twelvey | W1 | kept; Old Twelfth Night, 17 Jan, apple-tree wassail (Somerset, Devon, Herefordshire). high |
| Feb | hazel is cut a little at a time and grows again | W4 + W1 | `Permaculture/Steward_Wood_Management_Plan.pdf`: hazel by continuous coppicing, not clearing a whole stool at once. high |
| Mar | chiffchaffs arrive; blackthorn flowers white | W2 | chiffchaff returns March, blackthorn flowers March to April, southern England. high |
| Apr | swallows come home: Óró, sé do bheatha abhaile | W3 + W2 | traditional Irish words, "oh, welcome home"; the song in Laurie's Oró (`003-Oro/app/assets/www/lyrics.json`). Swallows arrive mid April. Phrase only, no more. high |
| May | Jack-in-the-Green walks out, all leaves | W1 | kept. high |
| Jun | the commons: wealth we pass on whole to children | W4 | `More_Books_and_Reports/The_Commons%20_Rising.pdf`, its definition of the commons (what we inherit or make together and pass on undiminished). Paraphrase. high |
| Jul | in 1549 Kett's men tore down enclosing hedges | W3 + W4 | `REconomy_Resource_Pack/Community_Land_Trusts/Community_Land_Trusts_History.pdf` (1549 anti-enclosure revolt, hedges "levelled"); Kett's name from general history. high |
| Aug | first blackberries; the swifts are leaving | W2 | high |
| Sep | the old rhyme of the goose and the common | W3 | "The Goose and the Common", anonymous English protest rhyme on enclosure. No date and no quotation given, on purpose (earliest printing uncertain to me). high that it exists, date left out |
| Oct | acorns are falling, and the redwings come in | W2 | oak mast falls Sept to Nov; redwings arrive October. high |
| Nov | the Charter of the Forest, 1217, names pannage | W1 | sealed 6 Nov 1217; its clause on pannage and a free man's pigs. high |
| Dec | 'The World Turned Upside Down', a 1646 ballad | W3 | the 1640s broadside lamenting the ban on Christmas. NOT Rosselson's 1975 song. med (year from memory) |

## OLD (the eight old days, shown without prefix)
Unchanged except Lammas. Midwinter, Candlemas, equinoxes, May Day, Midsummer, Hallowe'en: W2/W1, kept.
| Day | Line | Well | Source |
|---|---|---|---|
| 801 | Lammas: the first loaf, and the hay meadows open | W1 | Lammas lands: after hay the meadows were opened to common grazing. high |

## CUSTOM (by date, shown "In <Month>: ...")
Changed lines (others kept, all W1 unless noted, with the original "they said" hedges):
| Date | Line | Well | Source |
|---|---|---|---|
| 25 Mar | Lady Day: the year used to begin today, and the rents fell due | W1 + W4 | quarter day; English year began 25 March until 1752; rents: Community_Land_Trusts_History.pdf. high |
| 1 Apr | 1 April 1649: the Diggers dig St George's Hill. Their song: 'stand up now' | W3 | Winstanley and Everard, St George's Hill, 1649 (Community_Land_Trusts_History.pdf); "You noble Diggers all, stand up now", The Diggers' Song, 1649 (attributed to Winstanley). Three words only. high; "1 April" and the song's attribution med |
| 29 May | Oak Apple Day: a sprig of oak for a king, though the oak is older | W1 | Oak Apple Day, 1660 Restoration. "older" is editorial and true of the species and of many trees. med (tone) |
| 29 Sep | Michaelmas: goose for dinner, and by the old count the pigs go to the oaks | W1 | pannage counted from Michaelmas (Laurie's word; the dates varied by place, hence "by the old count"). med |
| 11 Nov | Martinmas: by the old count pannage ends; a warm day is St Martin's summer | W1 | same. med |
| 26 Dec | St Stephen's Day: the wren boys go round, and sing 'king of all birds' | W1 + W3 | traditional "The wren, the wren, the king of all birds". PD. high |

Kept as they were: New Year's Day, Twelfth Night, Old Christmas Day, Old Twelvey, St Agnes' Eve, Brigid, Valentine, David, George, St Mark's Eve, May Eve, Midsummer Eve, St Swithin, Old Michaelmas, All Hallows, All Souls, Bonfire Night, St Clement, St Lucy, Christmas Eve, New Year's Eve.

## Balance (47 lines)
Changed: MONTH 10 of 12, OLD 1 of 8, CUSTOM 6 of 27. Lines by well, primary: W1 about 30 (most dated customs), W2 about 7, W3 about 6, W4 about 4 (several lines carry two wells). The date-keyed CUSTOM lines must match the calendar, so they stay mostly W1; the other wells live in MONTH.

## Left out (unsure)
- "The Cutty Wren" as a code song of 1381: scholarly conjecture, not fact.
- Domesday / Oath of Salisbury on Lammas 1086: date not certain enough.
- Quoting "The Goose and the Common" verse, or dating it: earliest printing uncertain.
- Polanyi 1944 (`Transition_to_Co-operative_Commonwealth/104-...double movement.pdf`), Gibson-Graham ("shared and added to"), and the open-field strips that gave each family good and bad land: good, but no date-true slot and too long for MONTH. Candidates for a longer line.

## Oak lines (NEW, written by me for Laurie's idea; not tradition; for an empty shelf or login)
1. The oak does not ask whose acorns they are.
2. Shade is free. Sit.
3. The oak was here first, and says nothing about it.
4. Ask the oak if you may. It hears only wind.
5. In a mast year the oak gives to everyone.
6. The oak counts nothing. The pigs and the jays do not mind.
7. The king is a season. The oak is a long one.
8. Slowly is the only speed the oak has.
