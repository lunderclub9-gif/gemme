# RIFT RUNNER: EXTINCTION — Campaign implementation

## Direction
- Military science-fiction campaign told through briefings, radio chatter, field dialogue, evidence chips and chapter-end reports.
- Built on the original 2D side-scrolling Kotlin/Compose engine. Offline, local saves only.
- Original protagonist: Elias Voss, callsign WRAITH. Setting: Kestrel City, Sector 09, year 2049.

## Cast
- Elias Voss / WRAITH — special operations scout, returns after a distress beacon uses his missing sister's call sign.
- Mara Velez / PATCH — combat medic and field engineer.
- Jonah Reed / SPECTER — reconnaissance marksman who exposes contradictory orders.
- Commander Imani Okafor / ACTUAL — Rift Unit command, signed the quarantine order before the public breach alarm.
- Lena Voss — missing signals analyst; her voice appears in impossible transmissions.

## Chapters (all 12 have authored data and playable objectives)
| # | Title | Environment | Objective type | Enemy focus | Decision / evidence |
|---|-------|-------------|----------------|-------------|---------------------|
| 01 | THE LAST SIGNAL | Kestrel City streets | REACH relay | Scorpion, bat | 2 evidence |
| 02 | ASHES OF KESTREL | Ash District | ESCORT survivor transport | Scorpion, bat, stalker | Decision `ch2_evac` |
| 03 | PROJECT ZERO | Blackridge Research Annex | ELIMINATE 14 + extract | Brute, spitter join | 3 evidence |
| 04 | NO WAY BACK | Iron Gate base | SURVIVE 30s in defend arena | Mixed | Decision `ch4_gate` |
| 05 | THE QUIET ONES | Shelter 12 | REACH bunker | Stalker, spitter, brute | Decision `ch5_bunker` |
| 06 | BROKEN ORDERS | Command relay | ELIMINATE 16 + extract | Elite joins | Decision `ch6_orders` |
| 07 | THE SILENT ZONE | Northline frozen station | BOSS "THE QUIET" (30 HP) | Frozen theme | 2 evidence |
| 08 | THE HOLLOW CITY | Hollow District | ELIMINATE 18 + extract | Heaviest mix | 3 evidence |
| 09 | LAST LIGHT | Refugee road | ESCORT refugee convoy (220 HP) | Mixed | Decision `ch9_convoy` |
| 10 | THE FIRST BREACH | First breach site | BOSS "THE ARCHITECT" (34 HP) | Elite + brute | 3 evidence |
| 11 | A NAME IN THE DARK | Deep signal node | BOSS "THE VOICE" (40 HP) | Mixed | Decision `ch11_lena` |
| 12 | EXTINCTION | Breach core | BOSS "WARDEN PRIME" (52 HP) | Final mix | Decision `ch12_final` + ending |

Each chapter defines its own palette/motif, level length, enemy mix, spawn pressure, threat scaling, briefings, in-field radio lines, optional evidence spots, aftermath dialogue, XP reward and (where listed) a decision.

## Objective types implemented in the engine
- **REACH** — reach the extraction beacon.
- **ELIMINATE** — reach the kill quota with real bullet kills, then extract. Reinforcements spawn if the quota is incomplete at extraction.
- **SURVIVE** — hold a clamped arena for a fixed time while waves spawn.
- **BOSS** — advance to the arena to spawn the named boss; victory on boss kill. Bosses enrage at half health and fire projectile volleys.
- **ESCORT** — convoy moves when the player stays near and no enemy is adjacent; enemies damage the convoy; the mission fails if the convoy is destroyed and wins when it reaches extraction.

## Decisions and endings
Decisions are stored in the campaign save and change rescued characters / later checks. The final ending is resolved from chapter 12's final choice, trust in Lena, rescued companions and evidence count:
- **LAST LIGHT** — seal the Rift, trust Lena, ≥ 14 evidence, PATCH alive.
- **COLD PEACE** — seal the Rift without the full truth.
- **THE OTHER SIDE** — enter the Rift with trust in Lena.
- **EXTINCTION** — enter the Rift without trust in Lena.

## Honest scope notes
- Briefings and aftermaths are stylised text/radio panels over themed gradients, not rendered video cutscenes or recorded voice acting.
- Enemy and player art is generated procedurally as pixel sprites in `PixelSprites.kt`; no external art was added.
- All 12 chapters share the same engine and are playable. Difficulty scales with chapter threat level; balance was verified with automated tests, not with a human playtest on a physical phone.
