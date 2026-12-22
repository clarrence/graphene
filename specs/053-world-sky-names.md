# 053: the world's names in the stargazing sky

22 Dec 2026, about 00:20; second pass the same morning (the Swan, the Lion, Mercury, the fainter stars). Laurie's brief is in `052-wisdom-and-portfolio-brief.md` ("pepper in some cultural names ... There is wisdom in this stick").

**State:** built and **switched ON** in the code (`SkyNames.WORLD_NAMES = true`; Laurie, 22 Dec 2026: "switch it on"). Seen on my own virtual telly. **Not yet on the stick**: it arrives with the next build installed there. Committed on branch `alive`, not pushed.

## What it does when switched on

The newest star's card gets one extra line after its lore, in the form **"to the [people], [name]: [meaning]"** (or "in [language], ..."). A star takes its lines in turn, one each time its card arrives. A star that stands in a joined shape takes one of its own, then one of the shape's, and so on.

- The line changes only when a card arrives, never while it shows, so it cannot flicker.
- A line is one or two drawn lines, 32 px, at most 46 letters each. A card never has more than four lines under the name; if the lore already has three and the world line needs two, the last lore line (the distance) gives way for that visit.
- The Western lore lines are all still there.
- No internet: the lines are baked strings in `app/src/tv/graphene/SkyNames.java`.

Pictures (virtual telly, switch on): `specs/qa-world-names-2026-12-22/card-alcyone.jpg` (the one to look at), `card-dubhe.jpg`, `card-bellatrix.jpg`.

**To switch it off again:** change `WORLD_NAMES = true` to `false` in `SkyNames.java` and flip the first check in `tools/SkyNamesTest.java`, then `bash app/build.sh`. Off, the lines cost no bytes.

## Size (law 6: measured)

| Build | Bytes |
|---|---|
| Before this work | 1,442,625 |
| After, switch off | 1,442,625 |
| After, switch on, first pass (117 lines) | 1,446,721 |
| After, switch off, second pass | 1,442,625 |
| After, switch on, second pass (265 lines) | 1,450,817 |

Signed with apksigner on this Mac, which pads to 4,096-byte steps, so "on" costs between 1 byte and 4,096 bytes over the step; so the second pass's lines cost between 4,097 and 8,192 bytes more than none. Confidence: high (same machine, same morning). The shared folder held other chats' uncommitted work during the second-pass builds; the switch-off size did not move.

## How each line was checked

1. Four reading agents gathered names from the web with a link and a quotation for each. Their reports are drafts.
2. I put each candidate line in `specs/053-world-sky-names.tsv` with its source page and **the exact words that must be on that page**.
3. `python3 tools/sky_names.py check` fetches each page and looks for those words. Result: **265 of 265 found** (second pass). This is rerunnable by anyone.
4. For lines from Stellarium data files I also checked, by catalogue (HIP) number, that the name is attached to *that* star or to a shape containing it: 35 of 35 (run before the last corrections, which touched no Stellarium line). (The Boorong Moon, Venus and Jupiter are keyed by name in the file, read by eye.)
5. Qwen (`qwen3:14b` on the Shard, thinking off) judged every line against a 450-letter excerpt of its page: 98 OK, 21 doubts (`specs/qa-world-names-2026-12-22/qwen-verdicts.txt`; its numbers refer to the list before the last corrections). 19 doubts were "the excerpt does not say which star", which step 4 answers. **Two were right and useful** (Enif and Scheat: the source says the Arabic word was moved to that star by mistake), and led me to a third (Saiph). All three are out.

6. **Second pass.** I swept every Stellarium sky-culture file by catalogue number for each of the launcher's stars and shapes, so a name can only be picked up where the file itself ties it to that star. The new Stellarium lines were written by a script that reads the name and its English from the same entry and refuses the line unless the star (or two or more stars of the shape) is in that entry: 115 written, none refused after two spelling fixes. The IAU and planet lines were read by eye and carry their own words-on-the-page check. Qwen read each new file's description for who the people are, who recorded it, and the licence; I checked the licence lines and the Tupi, Tukano, Siberian and Māori introductions myself.
7. **No model second opinion on the second pass's wording.** I asked the portal's `swarm` (three models) to flag clumsy or lumping wording in the 148 new lines. In twenty minutes only the smallest model had answered and the merge never came; a single larger model also gave nothing in seven minutes. Both were stopped. The portal's `summary` job did work (twelve description pages read, each in about a second to a minute) and its `draft` job worked earlier for sorting keep from reject.

What this proves: each name and meaning is on the page I cite, attached to that body. What it does not prove: that the page is right. Confidence in the table is therefore the confidence in the source, noted below.

## The names, body by body

265 lines, 82 bodies. "(none given in Latin script)" means the source gives the meaning in English only, so the card shows the meaning without a name. "part of" and "across" mean the star sits inside a bigger figure of that people's, not that the figure is that star.

**Sirius**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| in China | Tiānláng | the Celestial Wolf | Stellarium `chinese/index.json` | high |
| to the Boorong | Warepil | the wedge-tailed eagle | Stellarium `boorong/description.md` | high |
| to the Sotho | Kgogamashego | drawer up of the night | ASSA | high |
| in Hawaiian | ‘A‘a | burning brightly | PVS | high |
| to the Anutans | Te Tino A Manu | the bird's body | Stellarium `anutan/description.md` | high |
| to the Bugis, part of | Manu' | chicken | Stellarium `bugis/index.json` | high |
| in Romania, part of | Dulaul | the Mastiff | Stellarium `romanian/index.json` | high |
| in ancient Greek | (none given in Latin script) | the scorching one | IAU list | high |

**Arcturus**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| in Hawaiian | Hokule‘a | star of gladness | PVS | high |
| in China | Dàjiǎo | the Great Horn | Stellarium `chinese/index.json` | high |
| in India | Svātī | the honest one | Stellarium `indian/index.json` | high |
| to the Sámi | Favdna | the hunter who aims at the elk | Stellarium `sami/description.md` | high |
| in Belarus, part of | Rataj | the Ploughman | Stellarium `belarusian/index.json` | high |
| in ancient Greek | (none given in Latin script) | the guard, or guardian | IAU list | high |

**Vega**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| in Arabic, before Islam | (none given in Latin script) | the swooping eagle | IAU list | high |
| in China | Zhinǚ | the Weaving Girl | Stellarium `chinese/index.json` | high |
| to the Boorong | Neilloan | the mallee fowl | Stellarium `boorong/description.md` | high |
| in India | Abhijit | the invincible one | Stellarium `indian/index.json` | high |
| in Mongolia, one of | Gurvan Maral Od | the Three Stags | Stellarium `mongolian/index.json` | high |
| in Belarus, part of | Niavesta | the Bride | Stellarium `belarusian/index.json` | high |
| in Korea, part of | JikNyeo | the Weaver | Stellarium `korean/index.json` | high |
| in Romania, part of | Ciobanul cu oile | the Shepherd with His Sheep | Stellarium `romanian/index.json` | high |

**Capella**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| in Hawaiian | Hoku-lei | star-wreath | PVS | high |
| to the Boorong | Purra | the red kangaroo | Stellarium `boorong/description.md` | high |
| to the Zulu | iNtshola | the cattle thief | ASSA | high |
| in Belarus | Kaza | the She-Goat | Stellarium `belarusian/index.json` | high |
| in Romania, part of | Capra | the She-Goat with Three She-Goat's Kids | Stellarium `romanian/index.json` | high |
| in Sardinia, part of | Sa Mandra | the Fence for Sheep | Stellarium `sardinian/index.json` | high |
| in China, part of | Wǔchē | the Five Chariots | Stellarium `chinese/index.json` | high |
| in ancient Rome | (none given in Latin script) | the she-goat | IAU list | high |

**Rigel**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| in Arabic | rijl al-jauza' | the foot of al-jauza' | IAU list | high |
| in Hawaiian | Puana-kau | suspended blossom | PVS | high |
| to the Boorong | Colowgulloric Warepil | the female eagle, wife of Warepil | Stellarium `boorong/index.json` | high |

**Procyon**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| to the Anutans | Te Kapakau Pakatokerau | the north wing | Stellarium `anutan/description.md` | high |
| to the /Xam | (none given in Latin script) | the male eland | ASSA | high |
| to the Bugis, part of | Manu' | chicken | Stellarium `bugis/index.json` | high |
| in Romania, part of | Catelul | the Little Dog | Stellarium `romanian/index.json` | high |
| in China, part of | Nánhé | the South River | Stellarium `chinese/index.json` | high |
| in ancient Greek | (none given in Latin script) | the one preceding the dog | IAU list | high |

**Betelgeuse**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| in Arabic | yad al-jauza' | the hand of al-jauza' | IAU list | high |
| in Hawaiian | Kauluakoko | brilliant red star | PVS | high |
| in India | Ārdrā | the moist one | Stellarium `indian/index.json` | high |

**Altair**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| in Arabic | (none given in Latin script) | the flying eagle | IAU list | high |
| to the Boorong | Totyarguil | the purple-crowned lorikeet | Stellarium `boorong/description.md` | high |
| to the Anutans | Te Aamonga | the carrying stick | Stellarium `anutan/description.md` | high |
| in India | Śravaṇa | the ear | Stellarium `indian/index.json` | high |
| to the Bugis | Bintoéng Timoro' | Eastern Star | Stellarium `bugis/index.json` | high |
| in Romania, part of | Fata de imparat | the Emperor's Daughter with a Yoke | Stellarium `romanian/index.json` | high |
| to the Tukano, part of | Pamõ | armadillo | Stellarium `tukano/index.json` | high |
| in China, part of | Hégǔ | the Drum at the River | Stellarium `chinese/index.json` | high |

**Aldebaran**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| in Arabic | al-dabaran | possibly the follower | IAU list | high |
| in Hawaiian | Hoku'ula | red star | PVS | high |
| to the Boorong | Gellarlec | the pink cockatoo | Stellarium `boorong/index.json` | high |
| in India | Rohiṇī | the spirited one | Stellarium `indian/index.json` | high |
| to the /Xam | (none given in Latin script) | the male hartebeest | ASSA | high |
| to the Bugis | Wara-wara | burning coal | Stellarium `bugis/index.json` | high |
| in Belarus, part of | Vuzhy | the Grass Snakes | Stellarium `belarusian/index.json` | high |
| in Sardinia, part of | Su Pinnetu | the Hut | Stellarium `sardinian/index.json` | high |

**Spica**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| in India | Chitrā | the bright one | Stellarium `indian/index.json` | high |
| in China, part of | Jiǎoxiù | the Horn | Stellarium `chinese/index.json` | high |
| in ancient Rome | (none given in Latin script) | the ear of grain | IAU list | high |

**Antares**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| in Hawaiian | Lehuakona | southern lehua blossom | PVS | high |
| to the Boorong | Djuit | the red-rumped parrot | Stellarium `boorong/index.json` | high |
| in India | Jyeṣṭhā | the eldest one | Stellarium `indian/index.json` | high |
| to the !Xu | (none given in Latin script) | the fire-finishing star | ASSA | high |
| to the Mandar, part of | Bittoéng Lambaru | stingray | Stellarium `mandar/index.json` | high |
| in China | (none given in Latin script) | the Great Fire | Stellarium `chinese/index.json` | high |
| in ancient Greek | (none given in Latin script) | like Ares | IAU list | high |

**Pole Star**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| in Hawaiian | Hokupa'a | fixed star | PVS | high |
| to the Inuit | Nuuttuittuq | never moves | Stellarium `inuit/index.json` | high |
| to the Sámi | Boahjenaste | the sky support | Stellarium `sami/description.md` | high |
| to the Blackfoot | (none given in Latin script) | the star that stands still | Stellarium `blackfoot/description.md` | high |
| in Belarus | Gvozd | the Nail | Stellarium `belarusian/index.json` | high |
| in Mongolia | Altan Hadaas | Golden Stake | Stellarium `mongolian/index.json` | high |

**Pollux**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| in Hawaiian | Nana-hope | look behind | PVS | high |
| to the Boorong | Wanjel | the long-necked tortoise | Stellarium `boorong/description.md` | high |

**Castor**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| in Hawaiian | Nana-mua | look forward | PVS | high |
| to the Boorong | Yurree | the fan-tailed cockatoo | Stellarium `boorong/description.md` | high |

**Deneb**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| in Arabic | (none given in Latin script) | tail | IAU list | high |
| in China, part of | Tiānjīn | the Celestial Ford | Stellarium `chinese/index.json` | high |
| in Sardinia, its cross | Sa Rughe de Santu Antinu | the Cross of St. Constantine | Stellarium `sardinian/index.json` | high |
| in Mongolia, one of | Gurvan Maral Od | the Three Stags | Stellarium `mongolian/index.json` | high |

**Regulus**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| in India | Maghā | the bountiful one | Stellarium `indian/index.json` | high |
| in Sumerian | LUGAL | the king | IAU list | high |

**Dubhe**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| in Hawaiian | Hiku-kahi | seven-one | PVS | high |
| in China | (none given in Latin script) | the Celestial Pivot | Stellarium `chinese/index.json` | high |
| in Arabic, its constellation | al-dubb | the bear | IAU list | high |

**Schedar**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| in Arabic | al-sadr | the breast | IAU list | high |

**Fomalhaut**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| in China | Běiluò Shīmén | north gate of the military camp | Stellarium `chinese/index.json` | high |

**Elnath**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| in Arabic | al-naṭh | the butting, with the horns | IAU list | high |
| in Sardinia, part of | Sa Mandra | the Fence for Sheep | Stellarium `sardinian/index.json` | high |
| in Macedonia | Petal | rooster | Stellarium `macedonian/index.json` | high |

**Alnilam**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| in Arabic, the belt | al-nizam | the string of pearls | IAU list | high |

**Mintaka**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| in Arabic, the belt | mintaqat al-jauza' | the belt of al-jauza' | IAU list | high |

**Alioth**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| in Arabic | al-jaun | the black horse, or bull | IAU list | high |
| in China | (none given in Latin script) | the Jade Sighting-Tube | Stellarium `chinese/index.json` | high |

**Alkaid**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| in Arabic | al-qa'id | the leader | IAU list | high |
| in China | (none given in Latin script) | the Twinkling Brilliance | Stellarium `chinese/index.json` | high |

**Mizar**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| in China | (none given in Latin script) | the Opener of Heat | Stellarium `chinese/index.json` | high |

**Merak**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| in China | (none given in Latin script) | the Celestial Rotating Jade | Stellarium `chinese/index.json` | high |
| in Arabic | maraqq al-dubb al-akbar | the flank of the Greater Bear | IAU list | high |

**Phecda**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| in China | (none given in Latin script) | the Celestial Shining Pearl | Stellarium `chinese/index.json` | high |
| in Arabic | fakhidh al-dubb al-akbar | the thigh of the Greater Bear | IAU list | high |

**Megrez**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| in China | (none given in Latin script) | the Celestial Balance | Stellarium `chinese/index.json` | high |
| in Arabic | maghriz al-dubb al-akbar | the root of the tail of the Greater Bear | IAU list | high |

**Mirfak**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| in Arabic | mirfaq al-thurayya | the elbow of the Pleiades | IAU list | high |
| in Romania, part of | Barda | the Axe | Stellarium `romanian/index.json` | high |
| in Sardinia, part of | Su Corru 'e Chervu | the Deer Horn | Stellarium `sardinian/index.json` | high |

**Alhena**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| in Arabic | al-bana | possibly the mark on a camel's neck | IAU list | high |

**Hamal**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| in Arabic, its constellation | al-hamal | the lamb | IAU list | high |

**Almach**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| in Arabic | ʿanaq al-ard | the caracal | IAU list | high |

**Algol**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| in Arabic | ras al-ghul | the demon's head | IAU list | high |
| in Romania, part of | Barda | the Axe | Stellarium `romanian/index.json` | high |
| in Sardinia, part of | Su Corru 'e Chervu | the Deer Horn | Stellarium `sardinian/index.json` | high |

**Denebola**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| in Arabic | dhanab al-asad | the lion's tail | IAU list | high |
| in India | Uttara phālgunī | the latter red one | Stellarium `indian/index.json` | high |

**Caph**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| in Arabic | al-kaff al-khadib | the stained hand | IAU list | high |

**Alphard**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| in Arabic | al-fard | the solitary one | IAU list | high |

**Sadr**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| in Arabic | (none given in Latin script) | breast | IAU list | high |

**Eltanin**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| in Arabic, its constellation | al-tinnīn | the serpent | IAU list | high |
| in Belarus, part of | Zmej | the Serpent | Stellarium `belarusian/index.json` | high |
| in Romania, part of | Balaurul | the Dragon | Stellarium `romanian/index.json` | high |

**Zubeneschamali**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| in Arabic | (none given in Latin script) | the northern claw of the scorpion | IAU list | high |

**Unukalhai**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| in Arabic | 'unuq al-hayya | the serpent's neck | IAU list | high |

**Dschubba**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| in Arabic | jabhat al-'aqrab | the scorpion's forehead | IAU list | high |
| to the Mandar, part of | Bittoéng Lambaru | stingray | Stellarium `mandar/index.json` | high |

**Alphecca**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| to the Blackfoot, its crown | (none given in Latin script) | the lodge of the Spider Man | Stellarium `blackfoot/description.md` | high |
| in Belarus, part of | Karona | the Crown | Stellarium `belarusian/index.json` | high |
| in Romania, part of | Hora | the Ring Dance | Stellarium `romanian/index.json` | high |
| in Sardinia, part of | Su Ballu de sas Fiuda | the Dance of Widows | Stellarium `sardinian/index.json` | high |

**Alcyone**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| to the Boorong, the Pleiades | Lamankurrk | girls, young women | Stellarium `boorong/index.json` | high |
| in Hawaiian, the Pleiades | Makali‘i | little eyes | PVS | high |
| to the Inuit, the Pleiades | Sakiattiak | the breastbone | Stellarium `inuit/index.json` | high |
| in India, the Pleiades | Kṛittikā | nurses of Kārtikeya | Stellarium `indian/index.json` | high |
| to the Blackfoot, the Pleiades | (none given in Latin script) | the Lost Children, six poor children | Stellarium `blackfoot/description.md` | high |
| to the Sámi, the Pleiades | Rougot | the dog pack | Stellarium `sami/description.md` | high |
| in Swahili, the Pleiades | Kilimia | the digging stars | ASSA | high |
| to the Namaqua Khoikhoi | Khunuseti | the stars of spring | ASSA | high |
| to the Anutans, the Pleiades | Matariki | small face, or small eyes | Stellarium `anutan/description.md` | high |
| in Belarus, the Pleiades | Kurki | the Hens | Stellarium `belarusian/index.json` | high |
| in Macedonia, the Pleiades | Kvachka | Mother Hen | Stellarium `macedonian/index.json` | high |
| in Romania, the Pleiades | Closca cu pui | the Hatching Hen with Her Chicks | Stellarium `romanian/index.json` | high |
| in Sardinia, the Pleiades | S'Udrone | the Bunch | Stellarium `sardinian/index.json` | high |
| to the Tukano, the Pleiades | Nhorkoatero | group of stars | Stellarium `tukano/index.json` | high |

**Orion, the hunter**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| in Scottish Gaelic | An Sealgair Mòr | the great hunter | An Litir Bheag 663 | high |
| to the Inuit, the belt | Ullaktut | runners, three hunters after the polar bear | Stellarium `inuit/index.json` | high |
| to the Sámi, the belt | Gallabarneck | the ski runners | Stellarium `sami/description.md` | high |
| to the Anutans, the belt | Ara Toru | the path of three | Stellarium `anutan/description.md` | high |
| to the Nyae Nyae !Kung, the belt | (none given in Latin script) | the three zebras | ASSA | high |
| to the Sotho, the belt | Makolobe | three pigs | ASSA | high |
| in Arabic, the belt | al-nizam | the string of pearls | IAU list | high |
| in Tongan, the belt | Toloa | the wild duck | Stellarium `tongan/index.json` | high |
| in Belarus | Kreselca Pana Jezusa | the Throne of Jesus | Stellarium `belarusian/index.json` | high |
| in Belarus, the belt | Kastsy | the Mowers | Stellarium `belarusian/index.json` | high |
| in Sardinia, the belt | Sas Tres Marias | Three Marias | Stellarium `sardinian/index.json` | high |
| in Romania, the belt | Trisfetitele | the Three Saints | Stellarium `romanian/index.json` | high |
| to the Mandar, around the belt | Bittoéng Tallu-tallu | group of three stars | Stellarium `mandar/index.json` | high |
| to the Bugis | Bintoéng Rakkalaé | plough | Stellarium `bugis/index.json` | high |
| in Romania | Rarita | the Little Plough | Stellarium `romanian/index.json` | high |
| in Sardinia | Sos Bacheddos | the Sticks | Stellarium `sardinian/index.json` | high |
| to the Tukano | Sioyahpu | adze handle | Stellarium `tukano/index.json` | high |
| in China | Shēnxiù | Three Stars | Stellarium `chinese/index.json` | high |

**the Plough**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| in Irish | An Camchéachta | the Plough | teanglann.ie | high |
| in Hawaiian | Na Hiku | the seven | PVS | high |
| to the Inuit | Tukturjuit | the caribou | Stellarium `inuit/index.json` | high |
| in China | Běidǒu | the Northern Dipper | Stellarium `chinese/index.json` | high |
| to the Blackfoot | (none given in Latin script) | seven brothers and their sister, chased by a bear | Stellarium `blackfoot/description.md` | high |
| in Belarus | Illyouo voz | Elias's Cart | Stellarium `belarusian/index.json` | high |
| in Romania | Carul Mare | the Great Chariot | Stellarium `romanian/index.json` | high |
| in Macedonia | Aramii | thieves | Stellarium `macedonian/index.json` | high |
| in Mongolia | Doloon Burkhan | the Seven Buddhas | Stellarium `mongolian/index.json` | high |
| in Sardinia | Sos Sette Frades | the Seven Brothers | Stellarium `sardinian/index.json` | high |
| to the Mandar, across | Bittoéng Panjala | fishing net | Stellarium `mandar/index.json` | high |
| to the Tukano | Sipé Phairó | snake | Stellarium `tukano/index.json` | high |

**Cassiopeia**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| in Scottish Gaelic | A’ Chathair | the seat | An Litir Bheag 665 | high |
| to the Inuit | Pituaq | the lamp stand | Stellarium `inuit/index.json` | high |
| in Mongolia | Hun Tavan Od | the Five Stars Woman | Stellarium `mongolian/index.json` | high |
| in Romania | Tronul | God's Chair | Stellarium `romanian/index.json` | high |
| in Sardinia | Sa Tona | the Throne | Stellarium `sardinian/index.json` | high |
| in Macedonia | Ushi | ears | Stellarium `macedonian/index.json` | high |

**the Twins**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| in Hawaiian | Na Mahoe | the twins | PVS | high |
| in Tongan | Lua tangata | two men | Stellarium `tongan/index.json` | high |
| to the Blackfoot | (none given in Latin script) | Ashes-Chief and Stuck-Behind, twins | Stellarium `blackfoot/description.md` | high |
| to the /Xam | (none given in Latin script) | the female elands | ASSA | high |
| in India | Punarvasu | the restorers of goods | Stellarium `indian/index.json` | high |
| in Belarus | Blizniuki | the Twins | Stellarium `belarusian/index.json` | high |
| in Romania | Fratii | the Brothers | Stellarium `romanian/index.json` | high |
| in Korea | BuukHa | Northern River | Stellarium `korean/index.json` | high |
| in China | Běihé | North River | Stellarium `chinese/index.json` | high |

**The Moon**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| to the Boorong | Mityan | the quoll | Stellarium `boorong/index.json` | high |

**Venus**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| to the Boorong | Chargee Gnowee | elder sister of the sun | Stellarium `boorong/index.json` | high |
| to the Herero, at dawn | okanumaihi | little drinker of sweet milk | ASSA | high |
| to the Blackfoot | (none given in Latin script) | Morning Star, the boy's father | Stellarium `blackfoot/description.md` | high |
| in China | (none given in Latin script) | the Metal Star | Stellarium `chinese/description.md` | high |
| to the Mandar | Bittoéng Pambawa Allo | Star Carrying the Sun | Stellarium `mandar/index.json` | high |
| in ancient Egypt | (none given in Latin script) | the God of the Morning | Stellarium `egyptian/description.md` | medium |

**Mars**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| in China | (none given in Latin script) | the Fire Star | Stellarium `chinese/description.md` | high |
| in India | Maṅgala | god of war | Stellarium `indian/description.md` | high |
| in ancient Egypt | (none given in Latin script) | Horus of the Horizon | Stellarium `egyptian/description.md` | medium |

**Jupiter**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| to the Boorong | Ginabongbearp | sulphur-crested cockatoo, pulling up daylight | Stellarium `boorong/index.json` | high |
| in China | (none given in Latin script) | the Wood Star | Stellarium `chinese/description.md` | high |
| in ancient Egypt | (none given in Latin script) | Horus Who Limits the Two Lands | Stellarium `egyptian/description.md` | medium |

**Saturn**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| in China | (none given in Latin script) | the Earth Star | Stellarium `chinese/description.md` | high |
| in ancient Egypt | (none given in Latin script) | Horus the Bull of the Sky | Stellarium `egyptian/description.md` | medium |

**the Swan**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| in Belarus | Petrou Krest | the Cross of Saint Peter | Stellarium `belarusian/index.json` | high |
| in Romania | Crucea mare | the Great Cross | Stellarium `romanian/index.json` | high |
| in Mongolia | Num Sum | the Bow and the Arrow | Stellarium `mongolian/index.json` | high |
| in Korea, across | CheonJin | Ferry of Sky | Stellarium `korean/index.json` | high |

**the Lion**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| in Romania | Calul | the Horse | Stellarium `romanian/index.json` | high |
| in Sardinia, the head of | Sa Frache | the Sickle | Stellarium `sardinian/index.json` | high |
| to the Bugis, across | Watang-mpata | Job's tears stalk | Stellarium `bugis/index.json` | high |

**Menkalinan**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| in Sardinia, part of | Sa Mandra | the Fence for Sheep | Stellarium `sardinian/index.json` | high |
| in China, part of | Wǔchē | the Five Chariots | Stellarium `chinese/index.json` | high |
| in Arabic | (none given in Latin script) | the shoulder of the rein-holder | IAU list | high |

**Kochab**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| in Belarus, part of | Maly Vos | the Small Cart | Stellarium `belarusian/index.json` | high |
| in Romania, part of | Carul mic | the Little Chariot | Stellarium `romanian/index.json` | high |
| in China | (none given in Latin script) | the Emperor | Stellarium `chinese/index.json` | high |

**Pherkad**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| in Belarus, part of | Maly Vos | the Small Cart | Stellarium `belarusian/index.json` | high |
| in Romania, part of | Carul mic | the Little Chariot | Stellarium `romanian/index.json` | high |
| in China | (none given in Latin script) | the Crown Prince | Stellarium `chinese/index.json` | high |
| in Arabic, before Islam, with Kochab | al-farqadan | the two calves | IAU list | high |

**Izar**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| in Romania, part of | Vacarul | the Herdsman | Stellarium `romanian/index.json` | high |
| in China, part of | Gěnghé | the Celestial Lance | Stellarium `chinese/index.json` | high |
| in Arabic | izwar | girdle | IAU list | high |

**Acrab**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| to the Mandar, part of | Bittoéng Lambaru | stingray | Stellarium `mandar/index.json` | high |
| in India, part of | Anurādhā | followers of Radha | Stellarium `indian/index.json` | high |
| in Arabic, its constellation | al-'Aqrab | the scorpion | IAU list | high |

**Nunki**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| to the Mandar, part of | Bittoéng Mangiwang | shark | Stellarium `mandar/index.json` | high |
| in China, part of | Dǒuxiù | the Dipper | Stellarium `chinese/index.json` | high |
| in India, part of | Uttara āṣāṛā | the latter undefeated one | Stellarium `indian/index.json` | high |

**Alderamin**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| in Romania, part of | Coasa | the Scythe | Stellarium `romanian/index.json` | high |
| in China, part of | Tiāngōu | the Celestial Hook | Stellarium `chinese/index.json` | high |

**Adhara**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| in China, part of | Húshǐ | the Bow and Arrow | Stellarium `chinese/index.json` | high |
| in Arabic, its star group | al-'adhara | the virgins | IAU list | high |

**Wezen**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| in China, part of | Húshǐ | the Bow and Arrow | Stellarium `chinese/index.json` | high |

**Mirzam**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| in China, part of | Jūnshì | the Market for Soldiers | Stellarium `chinese/index.json` | high |

**Menkar**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| in China, part of | Tiānqūn | the Circular Celestial Granary | Stellarium `chinese/index.json` | high |

**Sulafat**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| in China, part of | Jiàntái | the Clepsydra Terrace | Stellarium `chinese/index.json` | high |
| in Arabic, its constellation | al-sulabfat | the tortoise | IAU list | high |

**Ruchbah**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| in China, part of | Gédào | the Flying Corridor | Stellarium `chinese/index.json` | high |
| in Arabic | rukbat dhat al-kursiy | the knee of the lady of the chair | IAU list | high |

**Segin**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| in China, part of | Gédào | the Flying Corridor | Stellarium `chinese/index.json` | high |

**Aljanah**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| in China, part of | Tiānjīn | the Celestial Ford | Stellarium `chinese/index.json` | high |
| in Arabic | al-Janāḥ | the wing | IAU list | high |

**Fawaris**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| in China, part of | Tiānjīn | the Celestial Ford | Stellarium `chinese/index.json` | high |

**Markab**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| in China, part of | Shìxiù | the Encampment | Stellarium `chinese/index.json` | high |
| in India, part of | Pūrba bhādrapada | the first of the blessed feet | Stellarium `indian/index.json` | high |

**Algenib**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| in China, part of | Bìxiù | the Wall | Stellarium `chinese/index.json` | high |
| in India, part of | Uttara bhādrapada | the second of the blessed feet | Stellarium `indian/index.json` | high |

**Mebsuta**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| in China, part of | Jǐngxiù | the Well | Stellarium `chinese/index.json` | high |

**Rasalhague**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| in China | Hòu | the Astrologer | Stellarium `chinese/index.json` | high |
| in Arabic | ra's al-ḥawwa' | the head of the serpent collector | IAU list | high |

**Diphda**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| in China | Tǔsīkōng | the Master of Constructions | Stellarium `chinese/index.json` | high |
| in Arabic, before Islam | al-difdi' al-thani | the second frog | IAU list | high |

**Zosma**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| in India, part of | Pūrba phālgunī | the former red one | Stellarium `indian/index.json` | high |
| in China | (none given in Latin script) | the Great Western Premier | Stellarium `chinese/index.json` | high |

**Tarazed**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| in India, part of | Śrabaṇā | the Ear | Stellarium `indian/index.json` | high |
| in Persian, its star group | shanin-i tarazu | the scale beam | IAU list | high |

**Vindemiatrix**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| in China | (none given in Latin script) | the Second Eastern General | Stellarium `chinese/index.json` | high |

**Alnitak**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| in Arabic, the belt | nitaq al-jauza | the belt of al-jauza | IAU list | high |

**Mirach**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| in Arabic | (none given in Latin script) | the girdle | IAU list | high |

**Algieba**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| in Arabic, its star group | al-jabha | the forehead | IAU list | high |

**Mercury**

| To whom | Name | Meaning | Source | Confidence |
|---|---|---|---|---|
| in China | (none given in Latin script) | the Water Star | Stellarium `chinese/description.md` | high |
| in India | Budha | son of the Moon | Stellarium `indian/description.md` | high |
| in ancient Egypt | Sebegu | linked with the god Set | Stellarium `egyptian/description.md` | medium |

## Stories that separate peoples share

Kept to what the checked lines themselves show, plus what scholars claim (marked as claims).

1. **The Pleiades are a group of girls, sisters or children.** Checked: Boorong *Lamankurrk*, "girls, young women"; Blackfoot "Lost Children", six poor children; Namaqua Khoikhoi *Khunuseti*, the daughters of the sky god Tsui //Goab (ASSA page, read). Also sourced but not in the build: Kamilaroi and Euahlayi *Miyay Miyay*, seven sisters, one of them shy so only six show (Stellarium `kamilaroi`); the Greek seven daughters of Atlas, chased by Orion, one of whom "faded from sight" (Norris and Norris 2021, read by a helper, not by me).
   - **The claim:** Ray and Barnaby Norris ("Why are there Seven Sisters?", arXiv 2101.09170) argue the Greek and Aboriginal Australian stories are so alike (girls, a man in Orion, a chase, a lost seventh) that they may share an origin about 100,000 years old, when a seventh star stood clear. **This is a hypothesis**, in the authors' own words; they note counter-examples (Yolngu, Torres Strait). No published critique was found, and none was looked for hard. Confidence that the paper says this: medium (helper read the paper; I read only its abstract page).
2. **The Pleiades tell farmers and herders the season.** Checked: Swahili *Kilimia*, the digging stars; Namaqua Khoikhoi *Khunuseti*, the stars of spring; the Xhosa watch for *isiLimela* in June (ASSA, not in the build because the page gives no meaning).
3. **Someone follows the Pleiades.** Checked: Arabic *al-dabaran*, "possibly the follower" (Aldebaran). On the ASSA page Aldebaran is the Khunuseti's husband, sent by them to hunt the three zebras (Orion's belt). In the Kamilaroi account Aldebaran is an old man who guards the sisters.
4. **The Plough is a hunt, or something being chased.** Checked: Blackfoot "seven brothers and their sister", who fled to the sky from a bear; Sámi, the bow of the hunter *Favdna* (Arcturus), aimed at the elk *Sarva*; Inuit *Tukturjuit*, the caribou.
   - **The claim:** Julien d'Huy and Bradley Schaefer argue the bear-and-hunters reading is older than the crossing into the Americas (figures of 14,000 to 15,000 years are quoted). I could not open either paper; a statistician's blog disputes d'Huy's method. **Do not print the ages.** The Mi'kmaq story of Muin the bear and the seven bird hunters is the best-known telling; it belongs to the Mi'kmaq and I could not read the version published with their elders, so it is not in the build.
5. **Orion's belt is three in a row.** Checked: three hunters after the polar bear (Inuit *Ullaktut*), ski runners (Sámi *Gallabarneck*), three zebras (Nyae Nyae !Kung), three pigs (Sotho *Makolobe*), the path of three (Anutan *Ara Toru*), a string of pearls (Arabic *al-nizam*), a wild duck (Tongan *Toloa*). No scholar was found who argues these share a root; three bright stars in a line may simply look like three of something. That last sentence is my reading, not a source's.
6. **Castor and Pollux are a pair.** Checked: twins (Hawaiian *Na Mahoe*; Blackfoot Ashes-Chief and Stuck-Behind), two men (Tongan *Lua tangata*), two female elands (/Xam), "the restorers of goods" (India, *Punarvasu*).
7. **The Pole Star is the one that stays.** Checked: "fixed star" (Hawaiian), "never moves" (Inuit), "the star that stands still" (Blackfoot), "the sky support" (Sámi).
8. **Sirius is a dog or a wolf.** Checked: China, *Tiānláng*, the Celestial Wolf; the West's Great Dog is already in the lore line. Others (Pawnee, Seri) were found only on Wikipedia and are out.
9. **The Pleiades are a hen with her chicks** (second pass). Checked: Belarus *Kurki*, the Hens; Macedonia *Kvachka*, Mother Hen; Romania *Closca cu pui*, the Hatching Hen with Her Chicks. Three neighbours in one corner of Europe; I found no scholar's claim about it and make none.
10. **The Swan is a cross** (second pass). Checked: Belarus, the Cross of Saint Peter; Romania, the Great Cross; Sardinia, the Cross of St. Constantine. In China and Korea the same stars are a ford or ferry across the sky river.
11. **The Plough is a cart, or seven people** (second pass). Checked: Elias's Cart (Belarus), the Great Chariot (Romania); the Seven Brothers (Sardinia), the Seven Buddhas (Mongolia), thieves (Macedonia), beside the Blackfoot seven brothers above. To the Mandar it is a fishing net, to the Tukano a snake.
12. **Orion's belt, more threes** (second pass): the Mowers (Belarus), Three Marias (Sardinia), the Three Saints (Romania), "group of three stars" (Mandar), Three Stars (China).

## Sources, credit and licences

Nothing here is distributed while it stays on the private stick. **Before any of it appears in the portfolio or anywhere public, the credits below must be shown and the marked questions answered.** I am not a lawyer; names and one-word meanings are facts, but the files they came from carry these terms.

| Source | What I took | Licence as the source states it | Credit it asks for |
|---|---|---|---|
| IAU star-name list as published at exopla.net/star-names/modern-iau-star-names/ (cites Kunitzsch and Smart, *A Dictionary of Modern Star Names*, 2006) | Arabic, Persian, Greek, Roman and Sumerian origins, 51 lines | Not stated on the page (not checked further) | IAU Working Group on Star Names; Kunitzsch and Smart 2006 |
| Stellarium sky cultures, `chinese` | 47 lines | "Text and line: CC BY-SA" | Karrie Berglund (Digitalis), Sun Shuwei, the Stellarium team; after the Hong Kong Space Museum glossary |
| Stellarium `indian` | 19 lines | "CC BY-SA" | Tanmoy Saha, Vishvas Vasuki and the sanskrit-coders community; reworked by Susanne M Hoffmann |
| Stellarium `boorong` | 13 lines | "Data and illustrations: CC-BY SA" | John Morieson and Alex Cherney; after W. Stanbridge's 1857 record |
| Stellarium `inuit` | 5 lines | "Text and data: GNU GPL v2.0" (**question:** GPL text inside an app) | Karrie Berglund, after John MacDonald, *The Arctic Sky* |
| Stellarium `sami` | 4 lines | "CC BY-SA" | Jonas Persson; after Bo Lundmark and Johan Turi |
| Stellarium `blackfoot` | 6 lines | "CC BY-SA" | Doina Bucur; after Wissler and Duvall 1908, McClintock 1910 |
| Stellarium `anutan` | 5 lines | "CC BY-SA" | Doina Bucur, Dan Smale; after Richard Feinberg 1988 |
| Stellarium `tongan` | 2 lines | "CC BY-SA" | Dan Smale; after Collocott 1922 |
| Stellarium `belarusian` | 15 lines | "Text and data: CC BY-SA" | Alexander Wolf, Tsimafei Avilin (*Belarusian Folk Constellations*, 2009) |
| Stellarium `romanian` | 21 lines | "Text, lines and illustrations: CC BY-SA" | Mircea Lite, Baia Mare Planetarium; after Ion Ottescu |
| Stellarium `sardinian` | 14 lines | "GNU GPL v2.0" (**question**, as for Inuit) | Tonino Bussu, Marco Puddu, Giuseppe Putzolu |
| Stellarium `macedonian` | 4 lines | "GNU GPL v2.0" (**question**) | Gjore Cenev, Vancho Stojkoski; *Sky over Macedonia*, 2004. The page says the map was "reconstructed" from what elderly villagers described |
| Stellarium `mongolian` | 6 lines | "CC BY-SA" | Anthony Lagain, Batiste Rousseau; reworked by Susanne M Hoffmann; from oral tales |
| Stellarium `korean` | 3 lines | "GNU GPL v2.0" (**question**) | Jeong Tae-Min; after the 1395 stone star map |
| Stellarium `bugis` | 6 lines | "CC BY-SA" | Doina Bucur; after Orchiston and others, 2021. The page says "there is some uncertainty in these constellation lines" |
| Stellarium `mandar` | 7 lines | "CC BY-SA" | Doina Bucur; after Rasyid, Hidayat and Orchiston, 2021 |
| Stellarium `tukano` | 4 lines | "Text, lines and illustrations: CC BY-SA" | Walmir Thomazi Cardoso (doctoral survey on the Rio Tiquié, 2005 to 2007) |
| Stellarium `egyptian` (planet names only) | 5 lines | "GNU GPL v2.0" (**question**) | Karrie Berglund; updated by Susanne M Hoffmann. The planet names rest on one reference in the file |
| Polynesian Voyaging Society, "Hawaiian Star Lines and Names for Stars" (archive.hokulea.com) | 14 Hawaiian lines | Not stated (**question:** ask before public use) | Polynesian Voyaging Society; many glosses are Maud Makemson's |
| Astronomical Society of Southern Africa, ethnoastronomy page (assa.saao.ac.za) | 11 lines | Not stated (**question**) | ASSA; the fuller source is P. G. Alcock, *Venus Rising* (2014) |
| Foclóir Gaeilge-Béarla (Ó Dónaill), teanglann.ie | 1 Irish line | Copyright Foras na Gaeilge | as named |
| An Litir Bheag 663 and 665, learngaelic.net | 2 Scottish Gaelic lines | Not stated | LearnGaelic |

CC BY-SA means: credit, and share anything built from it under the same terms.

## Left out, and why

- **Kamilaroi and Euahlayi (Miyay Miyay, Birray Birray, Dthillar).** The Stellarium file is CC BY-NC-ND with "special permission ... to Stellarium developers" only, by Robert Fuller with Ghillar Michael Anderson. It is the best "seven sisters" telling found, and it is not ours to reuse without asking. Its text also includes material about the dead that is not for a children's screen.
- **The Arabic Stellarium files** (four, by Khalid al-Ajaji): CC BY-ND, permission to Stellarium only. They hold the stories (the Plough as the daughters of Na'sh carrying their father's bier; Aldebaran in love with al-Thurayya). The Arabic lines in the build come from the IAU list instead, which gives the word and its meaning but not the stories.
- **Sacred or restricted knowledge.** Norris and Norris say the Pleiades are "frequently associated with sacred women's ceremonies"; Norris 2016 says much is "sacred, and therefore secret". Only names from published, public tables are used; no ceremony, initiation or songline detail.
- **Lakota, Ojibwe, Diné (Navajo).** Stellarium has no Lakota or Ojibwe file. Its Navajo file gives English words only, with no Diné names and no star identifications in words ("Revolving Male"). Left out rather than guessed.
- **Māori.** Stellarium gives names with no meanings; Te Ara (the scholarly source) refused the fetch; the meanings found were on Wikipedia only. Matariki, Puanga, Rehua and Tautoru deserve to be here and are not yet.
- **Welsh.** *Llys Dôn* (Cassiopeia) and *Caer Arianrhod* are reported by one source as probably eighteenth-century inventions; *Caer Gwydion* (the Milky Way) is sound but the Milky Way has no card. The university dictionary page would not load. Nothing Welsh is in.
- **Irish and Scottish Gaelic names whose meaning I could not see on the page** (An Tréidín, An Bhanlámh, Slat an Rí, An Grioglachan).
- **Norse.** The Stellarium table gives names without sources for most; Friggerock was on Wikipedia only.
- **Ancient Egyptian.** Sopdet (Sirius) on Wikipedia only; Sah and Meskhetyu not found on a fetched page.
- **Hawaiian names the source calls new** (Puana, ʻIwa Keliʻi, Ka Hei-hei o na Keiki and others): modern teaching names by Nainoa Thompson, not old lore. They could go in if labelled as new.
- **/Xam tortoises (Orion's belt):** the web page and the book it summarises disagree on which are male and which female.
- **Enif, Scheat, Saiph (Arabic):** the source says the word was transferred to these stars in error.
- **The Dogon and Sirius:** disputed; not read, not used.
- **Lines only on Wikipedia** (Yolŋu Djulpan, Three Kings and Three Marys, Lakota and Cree pole-star names, bird's-path Milky Way names).
- **Stars with nothing sourced still:** Bellatrix (it shows Orion's lines), Alpheratz, Albireo (it shows the Swan's lines), Rastaban, Kornephoros, Zeta Herculis, Sabik, Cor Caroli, Scheat, Enif, Saiph. For most the IAU list says the name was moved there by mistake or its meaning is unknown.
- **Second pass, left out:**
  - **Siberian (Stellarium).** One file for all "native Siberian peoples and tribes"; its own text says they are "poorly studied". Lumping, so out.
  - **Tupi-Guarani (Stellarium).** The file names a family of languages, not a people. Out until a source says whose names they are.
  - **Māori, again.** The Stellarium file has one usable gloss (*Te-Ra-o-Tainui*, the Sail of Tainui, across Orion and the Hyades) and a 900-letter description. Not enough to stand on; Matariki still deserves a proper source.
  - **Zodiac figures in the Romanian and Belarusian files that are plain translations of the West's** (the Bull, the Ram, the Virgin, the Scorpion, the Archer, the Whale): likely borrowed, they add nothing.
  - **The Egyptian "Lion".** The file's figures are from the Dendera zodiac, which is the borrowed Greek zodiac, not old Egyptian sky lore.
  - **"Heap of corpses"** (the Pleiades in the Korean file, *JeokShi*; the Beehive in the Chinese file). Sourced and true to the files, left off a children's screen. Laurie's call.
  - **Most Korean glosses.** The file's English is awkward ("Position of Holy King") and I cannot judge it; only three plain ones are in.
  - **Kochab, Mirzam, Wezen, Sabik, Segin, Alderamin, Albireo, Zosma, Markab, Algenib, Menkar (Arabic or Greek):** the IAU list calls each unknown, uncertain or wrongly transferred. They carry Chinese or Indian lines instead where the files give one.
  - **Chinese glosses that are only a number or a state's name** (Xuanyuan XIV, Song, Hezhong).

## What I am unsure of

- **"in India", "in China", "in Arabic", "in Hawaiian"** name a country or a language, not a people. The Indian names are the nakshatras (lunar mansions); the Chinese file says of its own English glosses that "these are only possible translations".
- **Spellings are the source's.** Hawaiian is written without its long-vowel marks on the PVS page (*Hokule'a*, where a Hawaiian speaker writes Hōkūleʻa). *Zhinǚ* is as the file spells it. *Kārtikeya* is spelled two ways in the Indian file.
- **Which Inuit, which Sámi, which Blackfoot:** the files do not say. The Sámi names were written down in the nineteenth century and combine several groups.
- **"Boorong"** is the clan name the source uses (north-west Victoria, Lake Tyrrell), recorded by one settler in 1857.
- **The southern African lines** rest on one summary page that does not cite line by line. "Bushmen" is that page's word; the lines use the group's own name (/Xam, !Xu, Nyae Nyae !Kung).
- **The Vega and Altair Arabic names** are misprinted on the source page ("alnasr", "al-nars al-ta)ir"), so the card gives the meaning without the name.
- **I read the shared-story papers at second hand** (a helper read Norris and Norris; nobody could open d'Huy).
- **Second pass.** "in Belarus", "in Romania", "in Sardinia", "in Macedonia", "in Mongolia", "in Korea" name countries; the files call them folk constellations of those nations and do not say which villages. **"to the Tukano"**: the file says Tukano is "the common name for a group" of peoples on the Rio Tiquié (it names Dessano and Tuyuka); I kept the file's word. **The Macedonian map is a reconstruction** by its authors. **The Bugis lines are marked uncertain by their own file.** **Egyptian planet names are medium**: one reference, and "linked with the god Set" is my wording of "associated with Set". **Korean and Chinese names for the same stars** (the Weaver, the Ford, the River) are one tradition seen twice, not two witnesses. **"the virgins" (Adhara)** is the source's word; it says the significance is unknown.
- **The second pass was looked at on my own virtual telly** (22 Dec, 01:35 to 01:42; pictures `specs/qa-world-names-2026-12-22/pass2-*.jpg`): Algieba twice (its own Arabic line, then the Lion's Romanian line on the second visit), Kochab, Albireo (the Swan's line), Mercury, Rasalhague. Lines fit, the marks render (ò in Hòu), Mercury does get a card, no crash in the log. Six of 82 bodies seen. A card can still sit over a shape's drawn lines (Albireo over the Swan, Kochab over the Plough); that is the cards' existing behaviour, not new.
- **Decisions Laurie may overrule:** four lines at most under a name; a shape's names shown on its stars' cards rather than under the shape's own label (tried there first: it ran into the card, see the fault in the picture history); country and language wording; whether the filler "a star in the night sky" should go when a world line is present.

## Cards that keep off the shapes (22 Dec, about 02:30)

Seen on the stick: Betelgeuse's lore lay across Orion's lines; on my virtual telly Albireo's card crossed the Swan and Kochab's touched the Plough. A world line makes the card taller, so it got worse.

**Built, switched OFF** (`CardPlace.AVOID = false`). With it on, a big card still has the same four corners about its star, the same look, and the same rules (on the screen, on no other big card). Of the corners that pass, it takes the one whose words hide the fewest pixels of the joined shapes' lines; the comet's head counts as 120 px of line, lightly, because it circles the star and passes every corner.

- **Why it needed more than a score.** A card used to choose in its first frame, while the view was still sliding its star to the middle (measured: Betelgeuse at y = 841 on arrival, 540 one second later, zoom steady at 1.3). Nothing of the card shows for 350 ms, so until then it now chooses afresh each frame, for where everything will be when the slide ends.
- **The small name of the chosen star's shape is hidden** while its big blue name shows: it used to be hidden by the card sitting on it, and appeared under the card's words once the card moved away.
- **Test:** `tools/CardPlaceTest.java` (line-in-box arithmetic; clear corner wins; least hidden wins when all are crossed; never a corner that does not fit; the comet; ties keep the old corner).
- **Pictures, before and after, virtual telly:** `specs/qa-world-names-2026-12-22/cards-before-*.jpg` and `cards-after-*.jpg` for Betelgeuse, Albireo and Kochab. All three are clear after. Taken with the switch on, a few minutes apart.
- **Unsure:** three stars looked at, not all 82 bodies. When every corner crosses a line the card takes the least bad one, so some crossing can remain. The comet will still pass over a card's words as it circles (seen on Kochab). The "star settles in the middle of the screen" figure (960, 540) is measured, and written into the choice; if the framing changes, that number must too. Not seen on the stick.
- **APK:** 1,450,817 bytes, the same 4,096-byte step as before.

## Cards that never stack (22 Dec, about 03:15)

The tester's walk of 001B candidate 1 (`specs/qa-001B/c1-walk.md`) found the worst fault: after Orion, Jupiter, Pollux, the Pollux card sat on the old Betelgeuse card and both printed through. I saw it happen on my own virtual telly with the switch off **and** with my first version on (`walk-before-pollux.jpg`).

**Cause:** an older card whose star is off the screen while the view slides has no box, so the new card could not see it coming; and a card with no free corner fell back to "overlap anyway".

**Now, with `CardPlace.AVOID` on (still committed OFF), in this order:**
1. **Never on another big name.** The new card chooses against where the older names *will be* after the slide. It then holds its place. An older name that meets it moves to a free corner, and if it has none it waits out of sight until one is free (seen: Jupiter's name hides while Pollux's card covers Jupiter).
2. **Off the shapes' lines**, as before. The chosen shape's big blue name and other named bodies also count (the name's edges as lines; a named body as 200 px).
3. **The comet and its beads:** anything within 130 px of the head (the beads chat's figure), counted lightly as before.
- A shape's small name now keeps 280 px to the side and 60 px above and below every big name: it is as wide as a card and may be set either side of its point.

**Pictures, the tester's four flights in a row** (Orion, Jupiter, Pollux, the Moon; my own virtual telly): `specs/qa-world-names-2026-12-22/walk-before-*.jpg` (switch off) and `walk-after-*.jpg` (switch on). After: no card on a card, Betelgeuse clear of Orion, Jupiter clear of the Lion, the Moon clear of Cassiopeia.

**Still true after, and why:** Pollux's long underline runs over the Jupiter dot and one line of the Lion (`walk-after-pollux.jpg`): every other corner was worse (the Twins' own lines, or the Betelgeuse name). The card has only four corners; a fifth place, or a shorter underline, would be a change of look for Laurie to decide. An older name may hop to another corner when a new card arrives. One walk of four flights seen, on a virtual telly; not on the stick; the switched-off path is tested by the unit tests, and `walk-before-*` shows it behaving as before.

## The to-do list (22 Dec, about 04:30)

**1. A short rule, as a second switch: `CardPlace.SHORT_RULE` (committed OFF).** On, the rule under a card's name is as long as the name, not the longest line of words under it. Pollux's rule then stops before the Jupiter dot and the Lion. Pictures for Laurie to choose from, same flights, same build otherwise: `rule-long-pollux.jpg` / `rule-short-pollux.jpg`, and `-jupiter`. My view: the short rule is cleaner on the sky, but the words under it then hang out past the rule on the far side, which is a new look. His call (rule f).

**2. The stars with no line.** Nine more stars now have lines (19 new, 284 lines for 91 bodies): Bellatrix, Saiph, Alpheratz, Rastaban, Kornephoros, Sabik, Cor Caroli, Scheat, Enif. All 284 were found again on their source pages by `sky_names.py check`.
- **Left out on purpose:** Albireo (the star-name list calls its name a copying error and gives no meaning; nothing else names the star itself beyond shapes it already speaks for through the Swan). "Zeta Herculis" is not in the catalogue under that name.
- **Not used though the source has them:** Bellatrix "the Female Warrior" (the source says the name was first given to another star and moved), Alpheratz ("origin unclear"), Rastaban (moved from another star "in recent times"). The Shard's draft on these five answered for one star only and wrote a translation that is not in the source, so I read them myself.

**3. A wider walk: 24 bodies in a row** on my own virtual telly with `AVOID` on (`qa-world-names-2026-12-22/walk24/`), each still read by the Shard's `vision` job for text on text (`walk24/shard-vision-draft.txt`, a draft) and the flagged ones by me.
- **Found and fixed:** the shape's big blue name printed across the card's first line ("the Lion" over Regulus: `shape-name-before-regulus.jpg`). Under `AVOID` it now steps below the card's words, or above the card if there is no room (`shape-name-after-regulus.jpg`); the beads are told where it went.
- **Second pass:** the Shard flagged 2 of 24. Regulus: the small faint "Jupiter" label touches the end of Regulus's rule (true; small labels belong to the label placer, not this chat). Mars: nothing touching (a false alarm).
- **Not checked:** the other 58 bodies; anything on the stick.

**4. The beads' new 3 px margin** (`6bb358e`) changes how near a bead may come to words, not how far the string reaches (40 + 3 x 26 = 118 px behind the head). `CardPlace.HEAD = 130` still suits; unchanged.

## The shape's name is a wall for the card's words (22 Dec, about 05:45)

**Seen by others:** on the stick in 001B candidate 3, "the Twins" lay over Pollux's "in the Twins" (`specs/qa-001B/c3-stick-pollux-twins-label.jpg`); the tester saw "Orion, the hunter" over Betelgeuse's words (`c3-z-orion-over-card.jpg`). **Candidate 3 was built from `13115ce`, before my fix in `f311180`**, so it did not have it. I could not install a copy of `13115ce` on my virtual telly to film it (a clean copy signs with another key), so their pictures and my `shape-name-before-regulus.jpg` are the "before".

**Now, under `CardPlace.AVOID` (still committed OFF):**
- The blue name moves, never the card: `CardPlace.clearY` steps it below every card it meets, or above if there is no room. Tested in `CardPlaceTest` (four checks).
- Small labels hide under the moved name (seen: it landed on "Sirius").
- **New fault found on the way and fixed:** with two old names beside it, Betelgeuse's words were laid across Orion (`wall-before-orion-words-on-shape.jpg`). Now a new card's own shape counts twice, and where every free corner is costly an old name counts as cost, not as a wall, and gives way (`wall-after-orion.jpg`: Pollux's old name moved aside).
- **For the beads chat:** `GridView.cardTitle[slot]` holds the letters of each big name as last drawn (left, top, right, bottom; left == right when not showing).

**After pictures** (my own virtual telly, flights in a row): `wall-after-orion.jpg`, `-pollux`, `-castor`, `-dubhe`. The tester's four flights were also flown again: no stacked cards.

**Not fixed, and why:**
- Betelgeuse's rule still starts at the star, which is a corner of Orion; the "B" touches the shape's lowest point at that zoom.
- The comet's head can still cross a card's rule or title after the card has chosen (seen at Dubhe): the card holds its place and the comet keeps moving. The beads hide on words; the head does not.
- Not seen on the stick.

## Every named body, walked (22 Dec, about 07:15)

Laurie: "go hard or go home". All **91 bodies that have a line** were flown to in a row on my own virtual telly with `AVOID` on (13 s each, no crash). Contact sheets, nine to a sheet, in the order of the list: `specs/qa-world-names-2026-12-22/walk91/sheet-01..11.jpg`.

**Two readers.** The Shard's `vision` job (qwen3.5:9b, one still at a time) flagged 8 of 91 (`walk91/shard-vision-draft.txt`); I then looked at all 91 on the sheets myself.
- Of the Shard's 8: 1 real (Alcyone), 7 false alarms (a comet or bead near words, or a shape name close under a card but not touching).
- It **missed** the same fault at the Pole Star and Merak, and words across a shape at Alnilam, Alnitak and Phecda. So: a useful first reader, not a judge. A clean sheet from it is not proof.

**Found and fixed (under `AVOID`):** a small star label printing into a card's words from the right or from below ("Aldebaran" on Alcyone's and the Pole Star's lines, "Betelgeuse" on Merak's rule, "Rigel" on Aldebaran's last line). A small label may sit either side of its star and above or below, so the hiding margin round a card is now the same on both sides (190 px) and 60 px above and below. Flown again: `walk91/after-fix-1.jpg`, `after-fix-2.jpg`, clean.

**Seen and left, with reasons:**
- **A star inside its own shape** (Alnilam, Alnitak in Orion's belt; Phecda, Megrez in the Plough's bowl): every corner lays words on the shape. The card takes the least bad. A longer leader would clear it; that is a change of look, so not done.
- **The comet's head or a bead on a title or a line** (Dubhe, Kochab, Alhena, Capella, Regulus): the comet arrives after the card has chosen. Beads belong to the beads chat (`cardTitle` is there for them).
- **The Moon beside Aldebaran's first line:** the Moon is close to Aldebaran tonight; it does not count as an obstacle unless it has a card.
- **An old name-only card across its own shape** (old "Regulus" on the Lion): old names only avoid other cards.
- Many of the 91 are below the horizon at the telly's hour; their cards show with the sky turned to them, which is what was flown.
- One night, one hour, one virtual telly. Not on the stick.

## Files

- `specs/053-world-sky-names.tsv`: the table that everything is made from.
- `tools/sky_names.py`: `check` (against the web, on the Mac), `bake` (into the Java), `lines`.
- `app/src/tv/graphene/SkyNames.java`: the switch, the baked lines, turn-taking, line cutting.
- `app/src/tv/graphene/GridView.java`: three small hunks (`figOf`, one line in `pushCard`, one in `drawCard`), all behind the switch.
- `tools/SkyNamesTest.java`, run by `tools/voice_test.sh`.
- `app/src/tv/graphene/CardPlace.java` and `tools/CardPlaceTest.java`: where a card sits; the hunks in `GridView.java` are `cardFits` and the choice in `drawCard`.
