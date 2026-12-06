# Mimesis (Mimesis Mutiny, EM Freighter escort)

Analysis of the 2026-11-18 event: how it works, its NPCs, and how other bots handle it (a core bot framework, its
shared and donor plugins, and a commercial bot). The program has its own module; the reference data and the protocol
are in place (see "How it is built here").
Sources: the DarkOrbit forum (November 2026 announcement and FAQ, March 2026 FAQ, feedback thread, 2021 NPC stats),
darkorbitwiki.com, a community guide; the source of a core bot and the bytecode of its plugins (`javap`, no
decompiler); imported `MIMESIS.json` profiles; two profiles of a commercial bot (`mimesis.json`,
`mimesis_backup.json`, logs 08.11-12.11, `deaths_*.txt`) and strings from its binary.

## The event

- Current edition: 11.11.2026 10:00 - 25.11.2026 23:59 (LST). Recipes can be crafted until 02.12; Byte Remnant is removed
  a day after the end. Earlier editions: March 2026, March 2021 and others.
- **Keys (Escort Key)**, one per entry:
  - the daily mission "Freighter Protection" (level 6+): fly 10 000 units in radiation, 1 key;
  - Mimesis NPCs on 4-1...4-4 and groups on x-2...x-4 (the harder the NPC, the higher the chance). A commercial bot on
    2-4: 619 lines "You received 1 Escort Key" per log, keys 62 -> 84 in an hour;
  - reward boxes of Terror and Reflector (to the top three by damage).
- **Entry**: a portal of type 54 at (10500, 6500) on x-1 and x-8 (a core bot registers it as `addGG(-3, "GG Escort")` with
  `accessOnlyBy(54, 10500, 6500, BASE_MAPS)`). The server puts the player on a random one of the 10 escort maps of their
  company; a group can land together.
- **Maps** (21 000 x 13 100, group `PayloadEscort` in `maps.json`; exit is a portal of type 1):

  | Company | 1-3 | 4-10 |
  |---|---|---|
  | VRU | 430-432 | 1439-1445 |
  | MMO | 433-435 | 1446-1452 |
  | EIC | 436-438 | 1453-1459 |

  In December-January the numbers 430-445 are taken by Frozen Labyrinth (a core bot's `StarManager.java:170-187`).
- **Schedule**: a freighter every hour, per the FAQ 10:00-23:59 server time; entry is open for the first 5 minutes, a run
  lasts up to 45 minutes. By a commercial bot's (local) clock the last run is 22:00 and the next 09:00 - the clock is
  shifted, trust only the server's timers.
- **Run**: the EM Freighter flies to the beacon only while a player is in its zone; outside the zone there is radiation.
  Mimesis NPCs and turrets hit the freighter and players. The freighter picks up boxes on its way (firepower). At the
  goal it blows up the beacon, explodes itself after 5 s, and an exit portal appears. Failure: 45 minutes pass or the
  freighter is destroyed. After a run the whole map is radiation; whoever is left at the next spawn is thrown out.
- **Death**: reviving at the base means no more entry to this map; reviving on the spot gives full HP. According to
  player feedback a disconnect resets progress and throws the player off the map (not verified).
- **Score (Escort Score)**: for kills, checkpoints and an end bonus by the freighter's HP %; the score of a failed run is
  kept. How much an NPC gives is not published. A commercial bot, 12.11: `runScore` ~325 per run, then +2850 as a bonus at
  20:29.
- **Reward per run by score**:

  | Score | Reward |
  |---|---|
  | 1000-1699 | 20 Byte Remnant, 1800 EMAA-20 |
  | 1700-2899 | 30 Byte, + 800 PLT-2026 |
  | 2900-4799 | 50 Byte, + 160 PLD-8 |
  | 4800-7999 | 90 Byte, + 200 SAR-02 |
  | 8000+ | 120 Byte, + 10 Extra Energy, 100 UCB-100 |

- **Ranking** by total score, rewards for places 1-100 (1st: 1.5 million uridium, 100k Seprom, 400k UCB-100, 40k RSB-75,
  15k EMAA-20, 500 SR-5, 40 Indoctrine Oil; 51-100: 25k uridium, 20k Seprom, 20k UCB, 2.5k RSB, 750 EMAA). The Guardian
  Goliath Plus design goes to places 1-10; titles "Supreme/Elite Mimesis Defender 2026". By one report the ranking
  score is capped at 51k (not verified).
- **Battle Pass** (200k uridium): 27 tasks, 159 Battle Keys in total - spend 5/15/30 keys, fire 25k/55k/80k EMAA-20,
  collect 15k/25k/40k Byte, earn 30k/80k/120k score, stay on an escort map 20:50 / 2:13:20 / 5:00:00, damage to NPCs
  (22 million to Hexor and so on). Key exchange: Citadel (30), Guardian Citadel Plus (25), LF-5 Mortifier (215),
  Odysseus (45), Asmodeus (35), modules X3/XV03/XT10/ZPVE. The Booty Box Battle Pass drops on x-2...x-8, combat and
  pirate maps, 1 Battle Key. Entry calendar 11-25.11.
- **Mimesis Chest** (new in November 2026, replaces the Mimesis Box): a reward plus a 30 % chance of an effect:

  | Effect | Chance | What |
  |---|---|---|
  | Heal | 25 % | +120k HP |
  | Heal Field | 25 % | +50k HP to self and players within 500 |
  | Shield | 15 % | +80k shield (needs a shield generator) |
  | Flux | 10 % | +10 % speed for 15 s |
  | Frost Field | 10 % | Frost Field |
  | Revenge | 10 % | Revenge for 10 s |
  | Assimilate | 5 % | Assimilate for 10 s |

  Equal effects are extended, not stacked; it does not trigger if the same ship skill is already active; effects reset on
  leaving the map and on a disconnect. Sources disagree on whether Heal Field heals the freighter. Entering an escort map
  switches off the Peace Ambassador CPU.
- **Items**: EMAA-20 does x4 damage, x7 against Mimesis NPCs; laser AA-1 (305 vs AI / 180 vs others), AAP-1 for the pet
  only (525 / 225); score booster RM-B00 (2 h). Byte Remnant is spent in assembly: AA-1 / AAP-1 at 1000 each; 10k EMAA-20
  for 3000 once or 1500 + 15k uridium repeatedly (`recipe_blueprint-emaa-20-10k-repeat`); modules HP-HAM01, DMG-LEO01,
  SHD-DIM01, SPC-C01, DMG-SG01 at 1500; ZPVE at 4500. The Tyrannos Disruptor design comes from boxes of hard NPCs.
  Ship upgrade modules (`equipment_shipupgrade_*`, descriptions from the client's `resource_items.xml`, 2026-11-25) -
  each only for its own ships:

  | Module | Gives | Ships |
  |---|---|---|
  | DMG-SG01 | +5 % damage | Goliath, Goliath-X, Goliath Plus, Spearhead, Spearhead Plus, S-Elite, S-Veteran, Sentinel, Solace, Solace Plus |
  | HP-HAM01 | +15 % HP | Hammerclaw, Aegis |
  | SHD-DIM01 | +25 % shield | Diminisher |
  | DMG-LEO01 | +20 % laser accuracy, +30 % rocket damage | Leonov |
  | SPC-C01 | +5 % laser and rocket accuracy | Citadel, Citadel Plus, C-Veteran, C-Elite |
  | DMG/HP/SHD/SPC-ZPVE | unstable bonus (damage / HP / shield / accuracy, evasion, speed or shield penetration) | "certain ships", mostly the Spectrum and Mimesis series |

  Bots fly the Solace, so of these DMG-SG01 fits; the recipe `recipe_blueprint-dmg-sg01-mm` is once per event (client:
  `USABLE_ONCE_PER_SCHEDULE`); the bot does not craft it itself (it crafts only EMAA-20). All recipes: `docs/CRAFT.md`.
- The abilities `ability_mimesis_hologram/_scramble/_phase-out` in the panel belong to the Mimesis ship, not to the
  event (Scramble: +65 % evasion, +25 % laser damage, +25 % speed for 10 % shield per second; Phase Out: a jump of 50 in
  a random direction, not allowed in gates). No bot uses them; the effect `MIMESIS_PHASE_OUT(95)` is only declared in a
  core bot.

## NPCs

Server names have digits instead of letters (`Hexor M1mesis`, `Raging Mimes1s`, `Obscured M1mes1s`, `Mim3si5 Turret`,
`-=[ Medic Mim3sis ]=-`, `-={EM Freighter}=-`) - compare only letters and digits, as `NpcRadius` does. Numbers come from
`reference/maps/npcs.json`.

**On ordinary maps** (x-3, x-4, 4-1...4-4; keys drop here). HP/shield - the wiki now, [in brackets] 2021:

| NPC (number) | HP / shield | Max damage | Experience / honor / credits / uridium / Byte | Behaviour |
|---|---|---|---|---|
| Hexor (233) | 495k / 200k [300k] | 6 500 | 25.6k / 128 / 128k / 100 / 5 | aggressive, slowing and ice rockets |
| Raging (234) | 1.045M [900k] / 600k | 20 000 | 102.4k / 512 / 512k / 300 / 10 | passive, 7-9k/s |
| Cloning (235) | 2.2M [1.8M] / 1.2M | 75 000 | 205.3k / 1024 / 1.024M / 600 / 25 | passive, 30-38k/s, sometimes 70k+; releases 3 Cloned once |
| Cloned (236) | 495k / 200k | 6 500 | as Hexor, no Byte | passive |
| Kamikaze (238) | 495k / 200k | bomb 20k | as Hexor, no Byte | clings to the nearest player and explodes beside them; damage is split inversely to shield absorption; EMP or cloaking breaks the lock; does not disappear |
| Terror (237) | 3.0M [2.7M] / 1.8M | 65 000 | 409.6k / - / 2.048M / 900 / 35 | 60-80k/s; below 50 % it flees, repairs and releases up to 3x2 Kamikaze, below 25 % up to 3x3 |
| Reflector (239) | 4.5M [3.75M] / 2.5M | 50 000 | 819.2k / - / 4.096M / 1250 / 50 | a cloud of 18k/s for 10 s through the shield, 6 s cooldown, EMP removes it; below 50 % it reverses the movement of nearby players |

The uridium of Terror and Reflector is shared among the attackers. Their box: Escort Key, Byte Remnant, EMAA-20, PLD-8.

**On escort maps** (experience/honor/credits by tier 102.4k / 204.8k / 409.6k / 819.2k):

| NPC (number) | HP / shield | Max damage | Uridium / Byte | Notes |
|---|---|---|---|---|
| Raider (241), Assailant (242) | 900k / 600k | 9 500 | 300 / 4 | |
| Medic (243) | 2.45M / 1.625M | 15 500 | 1250 / 17 | healer (from quest tasks, not exact) |
| Inspirit (286) | 2.8M / 1.75M | 15 500 | 1250 / - | buffer (not exact); drops no box |
| Hardy (244) | 3M / 6M | 0 | 1500 / 20 | does not shoot |
| Piercing (245), Hounding (247) | 5.25M / 3.5M | 25 500 | 1700 / 70 | |
| Sniper (250) | 5.25M / 3.5M | 28 500 | 1700 / 70 | |
| Obscured (246) | 4.2M / 2.8M | 12 000 | 2200 / 90 | sometimes lags behind the freighter; the main killer of bots in live runs |
| Mirror (248, 249) | 3M / 2M | 12 500 | 2200 / 90 | clones look the same; a clone has max HP < 3M |
| Marker (251) | 6.75M / 4.5M | 30k, bomb 300k | 2200 / 90 | |
| Mimesis Turret (287) | 2.1M / 0 | rocket 6k | - | |
| EM Freighter (240) | - | - | - | guarded, do not hit |

The abilities of the escort NPCs are not described anywhere. Kamikaze and Cloned appear again and again (feedback). Boxes:
the ordinary one holds Byte Remnant; the elite one Byte, EMAA-20, Extra Energy, Log Disk, PLT-2021, SAR-02, SR-5,
Tyrannos Disruptor. The top three by damage get extra boxes; for Piercing, Obscured, Hounding, Mirror, Sniper, Marker the
top five (Extra Energy, ammunition, a design). Radii recommended by a core bot (`reference/maps/npc-radius.json`): Raging
590, Kamikaze 580, Hexor 590, Reflector 670.

## Packets

- `PayloadEscortInfoCommand{isInSession, playerRankRanges[RankRewardRangeModule{from,to}], timeInfoCommand,
  keyInfoCommand{keyCount}, totalScore}` - on every entry and map change. Ranking ranges 1, 2, 3, 4-5, 6-10, 11-25,
  26-50, 51-100.
- `PayloadEscortTimeInfoCommand{timeToNextSpawn, timeToGateClose, timeToSessionEnd}` - at the start of the hour 3600 / 299 /
  2699; at XX:04:59 `timeToGateClose=1`; at XX:45 `timeToSessionEnd=0`. Last run of the day: `timeToNextSpawn=39600`.
- `PayloadEscortKeyInfoCommand{keyCount}`, `PayloadEscortScoreCommand{totalScore, runScore}`.
- On the home map from XX:58 to XX:00 the server writes every ~2 s "The EM Freighter has started its journey towards the
  signalling beacon. Wait for the next one to be ready."

## Reference approaches

### A core bot framework

30 escort maps and a virtual -3 (`StarManager.java:39, 189-220`, all `addGG`, exit `exitBy(1)`, home is -2 "Home Map");
an `EscortProxy` (facade `payload_escort`, `FacadeManager.java:78`) reads the keys and the timer from the client
(`EscortAPI.getKeys()/getTime()`). The core has no module for it.

### A gate plugin's module (`MimesisMutinyGate`)

Two versions (07-06 and 08-08-2026) are the same in logic. The gate is `MapInfo(-3, "Mimesis Mutiny", BASE_MAPS)`. A built-in
table (`NpcParam(radius, priority, flags)`, lower priority goes first; the name is matched by `contains`):

| NPC | Radius | Priority | Flags |
|---|---|---|---|
| Medic | 600 | -90 | stick to the target |
| Obscured, Mirror, Marker | 650 | -80 | stick to the target |
| Sniper | 600 | -70 | stick to the target |
| Piercing | 600 | -60 | stick to the target |
| Hounding | 600 | -50 | stick to the target |
| Inspirit | 600 | -30 | stick to the target |
| Hardy | 600 | -10 | stick to the target |
| Raider, Assailant | 600 | 0 | |
| Warhead | 560 | 10 | |
| Seeker Rocket | 560 | 20 | |
| Mimesis Turret | 560 | 50 | `NO_CIRCLE` |
| EM Freighter | 560 | 100 | `NO_CIRCLE`, `PASSIVE` |

- If the player's NPC already has `kill=true`, the player's radius wins; otherwise the plugin sets kill, radius, priority
  and flags. A Mirror clone (max HP < 3M) does not "stick to the target".
- Constants: `MAX_RADIUS` 1800, `TOLERANCE_DISTANCE` and `FAR_TARGET_DISTANCE` 1200, `REPAIR_RADIUS` 900,
  `START_EARLY_SECONDS` 20; targets are searched around the freighter (`useGuardableNpcAsSearchLocation`).
- Inside the gate: portals visible -> run mode, collect boxes, leave; a freighter present -> the map centre is the
  freighter, NPCs and boxes farther than 1800 from it are left alone, the freighter is not hit; nobody within 1800 of the
  freighter but the freighter -> boxes, otherwise guarding (`moveToTarget`); enemies present -> fight; no freighter ->
  boxes.
- Schedule by server time (`ServerTimeHelper`): wait 0 if the hour is 10-23 and the minute <= 4, otherwise until the next
  hour (10-22) or until 10:00; start 20 s early. While waiting - to the station or a safe point, "start in ... (N keys)";
  waiting > 60 s stops the bot (a 180 s timer when the wait is > 1 h, otherwise 60 s) and it restarts itself 60 s before
  the start.

### A reference escort module (`MimesisGateModule`)

A descendant of a loot-collector module, for donors; it is the one selected in the profiles examined.
- Settings `config.mimesis`: `START_TRAVEL` (0-300 in steps of 30, default 30), `PAUSE_AND_WAIT` (yes), and "after the
  freighter's death" `AFTER`: `STAY_INSIDE` (HP %, 0.8), `IGNORE_NPC`, `IGNORE_BOXES` (no).
- Maps: entry -3, exit -2; "on escort" means the map name starts with `Escort`.
- The clock is **local** (`LocalTime.now()`): the window is HH:59:55...HH:05:05. Inactive = not on escort and (no keys or
  the timer > (in the window ? 305 : `START_TRAVEL`)).
- Steps: inactive - without `PAUSE_AND_WAIT` it farms the working map, with it 5 s without a pet, stop, the bot pauses
  until active; active outside escort - fly to -3; portals visible and time to leave - to -2; otherwise guard the
  freighter.
- Guarding: a leash of 2500 (a box within 2500 of the freighter) / 2000 (enemies present) / 600; beyond the leash, or idle
  closer than 100, a point on an orbit 350-900 from the freighter at the angle freighter -> hero +/- 0.05 rad (without
  enemies + random up to 6 rad); "far" holds until 1700. Idle or far - only fly, otherwise fight and collect.
- Leave: portals visible, no freighter, and (HP < `STAY_INSIDE` or (no NPC or `IGNORE_NPC`) and (no box or
  `IGNORE_BOXES`)).
- Targets (a loot sub-module): not the freighter, not blacklisted, within 2000 of a live freighter (after its death - if
  not `IGNORE_NPC`). Order: table priority (the current target gets a bonus of 20 - hp%*10 if within 600 or locked) ->
  hits the freighter -> attacked by nobody -> lower HP -> closer. Radius x0.75 if the NPC does not hit the hero; a bad
  target goes to a blacklist for 2 s. A point's score: -1000 unreachable, minus the overlap with the radii of NPCs hitting
  the hero, minus (distance to the freighter - 1600)*10.
- Boxes (a collector sub-module): while the freighter lives and no portals - only within 2500 of it; after that all, unless
  `IGNORE_BOXES`. It has no NPC table of its own - it takes the profile's.
- Known problems (a community guide): after the gate it does not leave the game (only by inactivity); after the
  freighter's death it does not collect boxes and at HP < 50 % it leaves against the setting; "pause after exit" turns
  itself off.

### A key-press plugin (`PressKeyMimesis`)

Obfuscated: it works on the GG maps 430-438 - the new 1439-1459 seem to be missed (cannot be confirmed through the
obfuscation). Names are matched by `contains`: Raider, Assailant, Medic, Hardy, Piercing, Hounding, Sniper, Obscured,
Mirror, Marker, Inspirit.
- "NPCs present": hero HP < `MIN_HP` (0.25), 5 to 25 NPCs, one from the list is present, once per 10 s, the item is ready
  -> press the key. "NPCs absent" is the opposite (HP higher, none of the list; for abilities such as Solaris).
- Pet: HP Link if the pet has it, pet HP >= 0.7, hero HP < 0.7, a target exists (<= 600); otherwise repair the pet at
  HP < 0.9.

### An imported profile (`MIMESIS.json`; the second variant with differences in brackets)

The Donor module, working map 14 (4); attack config 1 + formation 9, flight 2; RSB on (off); repair 0.3-0.6, revive on
the spot; boxes AGATUS_BOX and TREASURE; pet GUARD. Donor: `START_TRAVEL` 240, `PAUSE_AND_WAIT` no, `STAY_INSIDE` 0.2,
`IGNORE_NPC` yes. Key presses: key 6 at HP < 0.7 (0.5), 5-31 NPCs, once per 10 s, if one of Hounding, Inspirit, Obscured,
Mirror, Marker, Sniper, Piercing is present; HP Link off (on). Plus a healing-ability plugin, an auto-best-rocket plugin
and a smart-x1 travel plugin, custom techs and simple items, pet repair and simple healing. The table (radius 560,
Cloning 550):

| NPC | Priority | Ammunition | Flags |
|---|---|---|---|
| Obscured | -150 | 1 | |
| Sniper | -120 (-150) | | |
| Inspirit, Piercing | -100 | 1 | RSB |
| Terror, Reflector | -50 | 3 (1) | TECH1, ITEM2, hit others' NPCs, RSB |
| Medic | -10 | 3 | RSB |
| Cloning | -4 | 3 | pet locator, RSB |
| Raider, Hexor | 0 | 3 | RSB |
| Hardy, Turret | 0 | 1 / - | RSB |
| Raging, Kamikaze, Cloned | 1, 2, 3 | 1 | RSB |

Do not hit: EM Freighter, Assailant, Warhead, Seeker Rocket, Barrage Seeker Rocket, Marker (the second variant also
Hounding and Mirror).

### A commercial bot

The binary is a GraalVM native image with obfuscated names; visible are `MimesisModule.java`, `MimesisPanel.java`, the
packages `PayloadEscort*`, the states `ON_ESCORT_MAP`, `ON_ESCORT_OR_BATTLE_MAP`. Panel settings: "Use working map",
"Deactivate deflector", "Min distance to npcs", "Use Solaris+ ability", "Energy leech percent", "Craft EMAA-20", "Craft
booster", "Min npc to use ability", "Change target after seconds", "Back to gate after minutes".

**Config** `mimesis.json` (both profiles are the same in the MIMESIS_MUTINY section): module "Mimesis Mutiny", working map 8
(2-4; for MMO 4, 1-4); formations attack 15, flight/roam 18; HP 50/80 %; revive at the portal; do not flee when attacked.
`backToGateAfterMinutes 3`, `changeTargetAfterSeconds 60`, `craftEmaa20` yes, `craftBooster` no, pet, ISH 45 %, EMP 50 %,
leech 30 %, `minNpcToUseAbility 5`, `minDistanceToNpcs 580`, `goToWorkingMap` yes, Solaris no (yes in an older MMO
variant). Default ammunition UCB-100 / LCB-10 (varies by profile), rockets PLT-2021, NPC radius 590.

| NPC | Hit | Priority | Ammunition |
|---|---|---|---|
| Terror, Reflector (ordinary maps) | yes | -50 | EMAA-20; ignore attacked, aggressive pursuit, ship ability |
| Cloning | yes | -4 | EMAA-20 |
| Hexor, Raging, Kamikaze, Cloned | yes | 0, 1, 2, 3 | UCB |
| Inspirit (escort) | yes | -100 | EMAA-20 |
| Medic | yes | -10 | EMAA-20 |
| Hardy | yes | 0 | EMAA-20 |
| Raider, Turret | yes | 0 | UCB (the turret MCB-50 in one profile) |
| Assailant, Hounding, Mirror, Piercing, Obscured, EM Freighter, Warhead, Seeker Rocket | no | | |

**Course by the logs** (11-12.11):
1. Between runs - Kill & Collect on 2-4 (keys).
2. About 155 s before the spawn it flies 2-4 -> 2-2 -> 2-1 (MMO: 1-4 -> 1-2 -> 1-1).
3. At XX:00:00.35 the jump (`jump iniate 5 436`), key -1. EIC maps 1/2/3 = 436/437/438, MMO 433-435; why it is sometimes
   the 2nd or 3rd is not visible in the log.
4. In a run - follow the freighter (move to a point), collect boxes; Solaris+ once a minute (MMO), craft EMAA-20 by recipe
   (42 times per log).
5. Exit by portal 1-2 minutes after the bonus (XX:30-XX:38, `jump iniate 436 5`), back to 2-4. If it did not leave, at
   XX:45 the server puts it on 2-1.
6. Death - revive on the spot, on the escort map. One account: 34 of 38 and 36 of 40 deaths were on escort, most from
   Obscured (which it does not hit), then Inspirit, Medic, Assailant, Piercing. Another: 1-2 deaths a day.

**Problems**: on every escort an `ArrayIndexOutOfBoundsException: Index 1 out of bounds for length 1` in packet reading
("readall while hata") and a fast transition every 3-40 s - about 1000 reconnects per log; the score still accrues.
Frequent jumps 2-4 <-> 2-3 while farming are unexplained.

## How it is built here (2026-11-18)

The chosen design: behaviour as in the core bot, automation as in the commercial bot, timing as best fits.

- The module `MIMESIS` (`orbit.bot.mod.MimesisModule`, "Mimesis (freighter escort)" in the "General" tab), settings
  `modules.mimesis`, the tab "Mimesis" (`MimesisSection`), defaults "Mimesis EIC 2-4", "Mimesis MMO 1-4", "Mimesis VRU 3-4".
- World: `WorldSnapshot.Gates.escort()` - keys, `inSession`, three timers (seconds since the packet arrived), the run
  score and the total - from the four `PayloadEscort*` packets.
- `GateCatalog.ESCORT_MAPS` (30 maps) and `GateCatalog.instanced(map)` - an escort map counts as a "gate" for repair
  (circles near the target instead of flying to a portal), for leaving the game (only through the home portal), for
  remembering portals, for the NPC radius (no adjustment) and for the edge margin. The map (`MinimapPanel`) is untouched -
  it is frozen.
- **Time**: server timers (`timeToGateClose` > 0 - entry is open; `timeToNextSpawn` <= `startTravelSeconds` - fly to the
  entry). While there are no timers - the computer's clock, as the reference module does (HH:00-HH:05).
- **Between runs** (`between`): `farm` - Kill & Collect on the working map (keys), as the commercial bot; `wait` - wait on
  x-1; `logout` - leave the game and log in `startTravelSeconds` + 2 min before the freighter (the reference module's "pause
  and wait"). With fewer keys than `minKeys` - do not enter.
- **Entry**: on the x-1 of its own company to the portal of type 54 at (10 500, 6 500), wait nearby; entry open - jump (no
  more than 4 attempts per hour). After a run in the same hour - do not enter again.
- **Run** (as the reference module): leash 600 / 2 000 with an NPC / 2 500 with a box at the freighter, orbit 350-900 (the
  angle to the hero +/- 0.05, random without NPCs), "far" - only back until closer than 1 700. Targets only within 2 000 of
  the freighter: the rule priority (the current or locked target gets a bonus of 20 - HP*10 within 600), then those
  hitting the freighter, locked by nobody, lower HP, closer; an NPC not hitting the ship gets 3/4 of the radius; the
  fight circle is pulled towards the freighter beyond 1 600. Boxes within 2 500 of the freighter, in a fight within 400 of
  the ship. No freighter and a portal present - leave when HP < `after.stayHp` or there are no NPCs (or `ignoreNpc`) and no
  boxes (or `ignoreBoxes`). The freighter out of sight - go to where it was.
- **Target table** for NPCs not in the config: escort - the gate plugin's (Medic -90, Obscured/Mirror/Marker -80, Sniper
  -70, Piercing -60, Hounding -50, Inspirit -30, Hardy -10, Raider/Assailant 0, Warhead 10, Seeker Rocket 20, Turret 50
  without a circle, the freighter is not hit; hard ones - "stick to the target"); ordinary maps - the imported profile
  (Terror and Reflector -50, hit others' NPCs; Cloning -4; Hexor 0, Raging 1, Kamikaze 2, Cloned 3; the radius is the
  core bot's recommended one). Names with digits reduce to letters (`M1m3si5` -> `mimesis`). The config's own rules win.
- **Automation** (as the commercial bot): EMAA-20 (`emaa.mode`: `heavy` by default - on Terror, Reflector, Cloning, Medic,
  Inspirit, Hardy and the heavy escort ones Obscured, Mirror, Marker, Piercing, Hounding, Sniper, the small ones get the
  config's ammunition UCB-100; `all` - all Mimesis NPCs) while there is at least `emaa.min` (1 000), otherwise the config's
  ammunition (in the journal: "EMAA-20 present / absent"); RSB is not switched on against Mimesis NPCs (a chosen
  setting); EMAA-20 crafting (`craftEmaa`, recipe `recipe_blueprint-emaa-20-10k-repeat`, through `CraftWatch`); in a run
  EMP-01 at HP < 50 %, ISH-01 < 45 % (spending limits - the "Attack" tab), leech < 30 %, Solace < 60 %, a combat ability
  (Solaris+ first) at 5 NPCs within 800; the pet's HP Link in a fight when the ship's HP < 70 % and the pet's >= 70 % (as
  the key-press plugin).
- Window: a "Mimesis" card in the place of "Gates" (keys, run and total score, "entry still open" / "freighter in"); the
  journal mark is ◈.
- Config check: revive not "on the spot" - a warning. Profile import: the reference module's `MimesisGateModule`
  (START_TRAVEL, PAUSE_AND_WAIT, AFTER) and the gate plugin's `gateId -3` -> the `MIMESIS` module.
- Tests: `MimesisModuleTest` (timers, names, farm -> x-1, entry, a target at the freighter, orbit, exit, craft), and the
  profile-import test.

- **As the core bot, also outside a run** (live test 2026-11-18 on 3-4: targets were dropped, fights with Reflector broke
  off): when farming keys the target is held while it is alive and reachable (`KillModule.keepTarget`, as the core bot's
  loot module) - it is not dropped for a more important one; repair only below the threshold (`BotModule.earlyRepair` =
  false, the core bot's safety finder: `REPAIR_HP_RANGE.min`, without a target `REPAIR_HP_NO_NPC`), not earlier because
  of a fast HP loss (the Reflector cloud - 4 %/s through the shield); a fight with Mimesis NPCs is always by circling
  (`CIRCLE`, the core bot has no "keep distance"). Default: repair 30 -> 60 %, without NPCs 25 % - the imported profile.
  Switching to the service ship (Skylab) only outside escort and no later than 10 min before the departure; a long trip
  can eat one run (a chosen trade-off: left as is).

- **Boxes as the core bot** (the first run 2026-11-19 00:00-00:33 on Escort VRU 1: 58 boxes, 7 times it flew to a box
  already taken): only the types from the config's list (Default: all `MIMESIS_AI_*` - the commercial bot's, `TREASURE`
  -10000 with a wait of 1 s and `AGATUS_BOX` - the imported profile), not those another player is flying to
  (`ignoreContested`), in a fight within the config's collect radius (1 000, the imported profile); while the freighter
  lives within 2 500 of it, afterwards any in sight.
- **Other players' NPCs on escort**: the server marks an NPC as the first hitter's, while the reward goes by damage; the
  reference module does not ask for an owner - here all rules on escort maps get `IGNORE_OWNERSHIP` (it used to be "not
  mine - dropping it" every 0.1 s).
- Formations as the commercial bot's `mimesis.json`: fight - Drill (15), flight and escape - Wheel (18), repair -
  configuration 2 + Ring.

- The minimap background (agreed, the map is frozen, 2026-11-19): the client takes the picture by the `minimap` attribute
  from the maps-config (all 30 escort maps have `minimap="430"`; `minimap-431-700.jpg` on the CDN is 404). `update_maps.py`
  stores it in `maps.json` (129 maps), `MapCatalog.minimapPicture`, `MinimapBackgrounds` loads by it.

- The "Quests" module and the event's Battle Pass (2026-11-19): "Byte collection" - from the Mimesis NPCs that drop Byte
  Remnant (Hexor 5, Raging 10, Cloning 25, Terror 35, Reflector 50; `QuestModule.LOOT_NPCS`), where they have been seen;
  escort and gate maps are closed to the quests module (Medic, Hardy and others live only there). Escort, keys, event
  score, time on escort - only the "Mimesis" module.

## Checked against recordings and other bots (2026-11-18)

- **The entry portal is visible all the time**, not only in the window: the recorder saw `JumpgateCreateCommand{designId=54,
  x=10500, y=6500}` on 2-8 at 19:14 (11.11), 15:13 (12.11), 18:39 and 19:16 (14.11) - outside HH:00-HH:05. So "a portal
  exists" is not "entry is open"; openness is known only by `timeToGateClose`. It stands on x-8 too (a core bot:
  BASE_MAPS x-1 and x-8).
- **The exit leads to the x-1 of the own company**: a commercial bot's logs - `jump iniate 436 5` (EIC 1 -> 2-1) 36 times,
  437 -> 5 14 times, 438 -> 5 2 times, `433/434/435 -> 1` (MMO -> 1-1) 20 times. The portal type is 1 (a core bot's
  `exitBy(1)`).
- **Boxes**: a commercial bot's `COLLECTOR.boxList` (learned by it on escort and other maps) holds
  `MIMESIS_AI_TERROR_BOX`, `MIMESIS_AI_REFLECTOR_BOX`, `MIMESIS_AI_RAIDER_BOX`, `MIMESIS_AI_MEDIC_BOX`,
  `MIMESIS_AI_ASSAILANT_BOX`, `MIMESIS_AI_HARDY_BOX`, `MIMESIS_AI_MINI_BOSS_BOX`, `MIMESIS_AI_BOSS_BOX`; the imported
  profile has only `AGATUS_BOX` and `TREASURE` (the event chest). In the Default "Mimesis ..." configs all `MIMESIS_AI_*`
  are on (key farming); on escort the bot takes any boxes at the freighter except mines.
- **The Mirror clone**: the gate plugin tells them apart - a Mirror with max HP < 3 000 000 does not "stick to the
  target"; here it is the same (`MimesisModule.clone`). The commercial bot does not hit Mirror at all.

## Not done / to check in a live test

- What the server answers to a jump without a key or outside the window (the bot tries 4 times an hour and waits for the
  next one).
- Whether the server lets the player leave the game on an escort map (the bot, as in gates, leaves through the home
  portal).
- **A portal jump during a server restart** (live case 2026-11-25, INT1): entry opened at 11:00:01, together with "Server
  restarting..."; the bot jumped, the server went into the restart. After it the site gave escort map 431 every time and
  the game server dropped the connection ~15 s after connecting (Connection reset, pauses growing to 300 s). Another
  account (INT7), which entered escort the same way, landed on its own map on the third attempt. How it ends - to check;
  no rules were derived from one case.
- Whether we hinder the freighter in collecting its boxes (it gets stronger from them) - the reference module collects too.
- The abilities of the escort NPCs are not described; the Marker bomb (300k) and Kamikaze are not dodged.
- Crafting the booster (the commercial bot's "Craft booster"), "Deactivate deflector", RM-B00 - not done.
- Entry only from x-1 (x-8 is not used).

## Links

- Announcement, November 2026: https://board-en.darkorbit.com/threads/defend-against-the-mimesis-mutiny-november-2026.130500/
- FAQ, November 2026: https://board-en.darkorbit.com/threads/f-a-q-mimesis-mutiny-event-november-2026.130498/
- Feedback: https://board-en.darkorbit.com/threads/mimesis-mutiny-event-november-2026-feedback.130499/
- FAQ, March 2026: https://board-en.darkorbit.com/threads/mimesis-mutiny-event-faq.130137/
- NPC stats 2021: https://board-en.darkorbit.com/threads/sc-mimesis-mutiny-npc-stats-efficiency-abilities.127094/
- Wiki: https://darkorbitwiki.com/?p=4001, https://darkorbitwiki.com/galaxy-gates/mimesis-mutiny-gate/,
  https://darkorbitwiki.com/ships/mimesis
