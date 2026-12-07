# Blacklight: NPC farming, invokes, behemoths, fighting for a spot

A description of the approach (2026-11-12). Everything is set by config. Built in stages: A → B → C, then D and E.

## What is known

- **Maps.** 1-BL (306), 2-BL (307), 3-BL (308). Entry:
  - from x-8 through the portal in the centre (110/110);
  - between BL maps through the portals in the corners.

  Your own BL opens at level 17, the others at level 24 (`Router.open`). For EIC the own BL is 2-BL.
- **NPCs on all three maps** (`reference/maps/npc-maps.json`). On BL the names have the form `\\ Name //`:

  | NPC | HP | How to fight | Radius in a common profile |
  |---|---|---|---|
  | Impulse II | 1.2 M | easy, alone | 560–680 |
  | Attend IX | 9 M | fight alone (chosen approach) | 560–620 |
  | Invoke XVI | group | reward only for the top 5 by damage | 720 |
  | Mindfire Behemoth | group | — | 800 |
  | Purpose XXI | — | on 3-8 | — |

- **Typical BL profiles** (as used on a GE5 build):
  - a ring-farming profile: only Impulse II, x1 ammo (LCB-10), repair at 35–45%, no fleeing, pet off;
  - an invoke profile: Invoke XVI with priority −100 and the flags `IGNORE_OWNERSHIP`, `IGNORE_ATTACKED`, `ATTACK_SECOND`, `PET_LOCATOR`; Impulse II while there is no invoke; collecting `SOLAR_CLASH` and `UNSTABLE_BLACKLIGHT_CACHE`; `ONLY_KILL_PREFERRED = false`, so that invoke spots are found all over the map.
- **What we already have that will be useful:**
  - `KILL_COLLECT` + the NPC table with ownership flags;
  - `Attacker` (chase, circling, lead);
  - the pet locator by NPC number — mandatory for invokes;
  - `SpawnMemory` (spawns and the Cubikon return time) — the same task as the behemoth points;
  - `CubikonModule` (wait at the spawn, fly to the next one);
  - `GroupWatch` (invitations, leader);
  - `Offenders` (who shot — avoid them);
  - `Flee`, `SafePlaces`.

## Facts from the web (2026-11-12)

Confidence in brackets. Sources:
- darkorbitwiki.com (?p=978 Invoke, ?p=981 Behemoth, /p-e-t/);
- the Blacklight FAQ on board-en (threads/blacklight-faq.123290);
- a Spanish-language community guide for a popular bot (black-light page);
- the OpenOrbit emulator (github.com/kaanumay/OpenOrbit, `server/data/npc.json`, `map_layout.json`): it relies on the board-fr forum thread 127829 and on its own recording of 2-BL.

Where they disagree with what was observed live, check live.

- **Invoke XVI:**
  - 36 M HP, no shield, damage 30,000;
  - **does not move**; hits the first one who entered its radius, not the one who deals the most; drops the target when it flew away (high);
  - for every so many HP taken off it releases 8 Impulse II (high);
  - x8 damage to it — A-BL ammo (high);
  - **3 per map, in one area** (medium):
    - 1-BL — a rectangle on the left;
    - 2-BL — a rectangle at the bottom;
    - 3-BL — on the right.
    - Approximate OpenOrbit points (low–medium):
      - 1-BL: 2000/2550, 2600/5000, 1700/8100;
      - 2-BL: 6250/11650, 9000/11750, 11700/11650;
      - 3-BL: 17800/3500, 19300/4700, 17800/5650.

    The FAQ says the places are fixed, while observation says they are random inside the area. The bot learns the places itself anyway and finds them with the locator.
  - respawn about 15 min (low–medium);
  - reward — the top 5 by damage (high).
- **Locator (G-EL):**
  - range 2000 / 3000 / 5000 (levels 1–3), up to 5900 for 3X (high);
  - gives the place of the mark, not a direction; marks arrive about every 0.5 s;
  - the NPC list for the locator comes from the pet-mode submenu in the game, the number is taken from there.
- **NPC numbers** (medium, OpenOrbit):
  - Impulse II — 175;
  - Attend IX — 176;
  - **Invoke XVI — 177**: closes the plan item «NPC 177, quest 117079»;
  - Mindfire Behemoth — 178 (matches our `npcs.json`).

  175–177 are not in our `npcs.json`. Check against the locator submenu live.
- **Impulse II:** 1.2 M HP, shield 750 k, damage 12,000, speed 450, 15–25 rings (high).
- **Attend IX:** 9 M HP, shield 4.8 M, damage 17,000, speed 150, 80–90 rings and 5–15 Blacklight Trace (high). The fight is long — check that the bot does not drop it too early.
- **Mindfire Behemoth:**
  - 135 M HP, damage 145,000;
  - **the longest attack range in the game**;
  - the shockwave hits those who come close and heals it; removes cloaking; slows;
  - at low HP it hits several;
  - reward — the top 8 by damage (high);
  - one per map, about 15 min (medium). OpenOrbit points (low–medium):
    - 1-BL: 19900/4400;
    - 2-BL: 6700/4100, in a fenced square;
    - 3-BL: 3500/4700.
- **Boxes:**
  - Unstable Cache stands on every BL map, is opened with a Blacklight Cipher, gives a Centurion design (high). Without a key the bot cannot open it — **do not collect by default**, a setting decides;
  - what `SOLAR_CLASH` gives was not found. The real names of the invoke and behemoth boxes are also unknown — look live.
- **Not found:** ready profiles for invokes, advice against groups that shoot approaching ships, how many players a behemoth needs.

## Stage A. Farming Impulse II and Attend IX

No separate module is needed: it is `KILL_COLLECT` on a BL map plus what is not there yet.

1. **Config template `BL_FARM`** (created from the configs window, like QUESTS):
   - work map — the own BL;
   - fight: Impulse II and Attend IX, a tick for each;
   - radii — by the table above;
   - ammo — by choice: x1 for rings or damage;
   - collect: `SOLAR_CLASH`, `UNSTABLE_BLACKLIGHT_CACHE`;
   - repair at 35–45%.
2. **Enemy clan battle stations** (`ASSETTYPE_BATTLESTATION` 36) shoot. Keep beyond their radius and do not take targets and boxes under them. Setting «Avoid foreign stations, radius». Own and own-clan stations are not avoided.
3. **Box catalogue:** add `UNSTABLE_BLACKLIGHT_CACHE`, check what the server calls it.
4. **Attend IX:**
   - 9 M HP — a long fight;
   - to work out: circling, rockets, repair in the middle of the fight (return to the same target if it was not taken) and «not own target» by the usual rules;
   - there is a fight time limit («loses no HP for N s — drop it»).
5. **Safety on BL:** many players of all companies are here.
   - The flee settings and «avoid those who shot» already exist.
   - Repair — at the portal: there are no bases on BL maps.
   - Check that the safe place is the portal on x-8.

Check: an account on 2-BL.

## Stage B. INVOKE module: hunting Invoke XVI

The invoke has no spawn points. It appears at a random place inside an area of the map. So it can be found only with the **pet locator**: without it the module does not start. Before the start there is a config check and a live check: the pet has no «Enemy locator» mode → stop with a clear reason.

- **Area.**
  - The bot remembers where it saw invokes: points per map, `local/invoke-areas.json`. They show in which part of the map to look and where to wait.
  - The area can also be hinted by hand: a «preferred» zone in the config.
- **Timer.**
  - The bot remembers how long after a death the next invoke appeared on this map.
  - This is not the return time to the same point, as with cubes, but the time to the next invoke on the map.
- **Cycle:**
  1. The locator (the invoke's NPC number) gives the direction and place.
  2. Fly there.
  3. Assess who is at the invoke (stage C).
  4. Fight: a not-own target is allowed, maximum damage, stay within the radius.
  5. Collect the box.
  6. Wait for the next: stay in the middle of the area, ask the locator by timer.
- **While waiting** (optional, one setting «While waiting: nothing / Impulse / Impulse and Attend»):
  - fight Impulse II or Attend IX inside the area;
  - drop at once when the locator has found an invoke.
  - Impulse does not lead far away on the way: «not farther than N from the middle of the area».
- **When to join the fight** (not alone):
  - «at least K other ships nearby»;
  - «the invoke already has at least X% HP taken off»;
  - «alone allowed»: yes / no.
- **Maps:** one or several BL. If on this map the next invoke is far off and on the neighbouring one it is already there (the locator does not reach there — by time only), a move is possible.

## Stage C. Fighting at the target when groups shoot approaching ships

A camp comes in two kinds, with different rules:
- **an invoke has no camp in place:** the invoke is in a new place every time, and groups follow it themselves. The «camp» is the group that is hitting this invoke right now and shoots those who approach it;
- **a behemoth has one point per map:** groups hold the point itself and wait for it there. This is a real camp at the spot, and it stands for a long time.

Done in three steps. Each is switched on separately.

**C1. See.** At every target (invoke, behemoth) and at the behemoth's point the bot watches:
- who shot at us;
- who shot at others when they approached the target (the server sends player-on-player shots);
- which of them are in one group or clan.

The result is «who holds the target»: who, how many of them, damage per second. Groups that shoot approaching ships are remembered by the bot until the end of the run, by clan tag and group composition: the same group will be met at the next invoke. In the window — a card «Invoke: held by [TAG] ×5, shoot approaching ships».

**C2. Decide without fighting** («If the target is held»):
- **invoke:**
  - skip this one and wait for the next: it will appear in another place, and the group may not make it;
  - approach at the end of the fight: the invoke has less than X% HP, the group is busy with it;
  - fight from the edge of the radius;
- **behemoth:**
  - do not stand in their camp;
  - wait outside their reach and approach when the behemoth has appeared and they are busy with it;
  - move to another BL map where the point is not held;
- **in both cases:** do not approach the group that killed us for N minutes.

**C3. Own group — a «train».** Several own accounts (all in one program) work together:
- **Gathering.** The leader and followers are set in the module config. `GroupWatch` can already invite.
- **Formation.** Followers keep near the leader. Only the leader needs the locator: the group flies after him. The leader chooses the target, everyone hits. The accounts agree inside the program, without the game chat.
- **Defence.** If a player hits any of ours, everyone hits him: the setting «Defend the group».
- **Clearing** — only when the setting is on:
  - at an invoke the group first attacks those who shoot approaching ships;
  - at a behemoth — those who hold the point;
  - conditions: «we are at least as many as they are», «their damage is lower than ours», «retreat if the group's HP is below N%».
- **What this needs:**
  - choosing a player as a target;
  - ammo and rockets against players (a separate set in the config);
  - ship abilities in fights with players.

C3 is a big stage. It is built only when C1 and C2 show that it cannot be avoided.

## Stage D. BEHEMOTH module: Mindfire Behemoth

**Done solo, as a reference «Mindfire Behemoth» module of a popular bot (2026-11-13)** — `BehemothModule`, the «Behemoth» tab, the
«Behemoth» module in «General». The settings come from the BEHEMOTH section of a reference profile `behe.json`; the points from the sources of a
community farming script; the 15 min timer from a community cycle script.

- **Maps** (`maps`, in the reference firstMap…thirdMap): 1-BL, 2-BL, 3-BL. The bot remembers when the behemoth appeared and died in
  its view (`<account data>/behemoth-spawns.json`, like the cube spawns), and flies to the one where it will be sooner (a transfer of ~90 s
  is counted; a map without data — a one-minute penalty). The respawn time is learned by the bot itself (15 min before that; `respawnMinutes`
  sets it by hand).
- **Waiting:** at a point near the spawn (community script: 1-BL 191/79, 2-BL 52/57, 3-BL 57/26; spawns 194/58, 69/50, 47/39);
  no behemoth `changeMapSeconds` (30 s) after arrival or after the spawn time — another map. While waiting:
  `defenceMode` — answer NPCs that shoot at us; `killOthers` — fight the others too (by the NPC list).
- **Fight:** a behemoth of any «owner» (damage counts for everyone), by its row in the NPC list (in the reference: radius 590,
  priority -100, A-BL, Drill, Ignore Attacked, Ignore Boxes, HP Link, Use ISH, Use RSB). EMP-01 — when ship HP is below
  `empPercent` (35 %), ISH-01 — below `ishPercent` (60 %); the consumption limits are shared («Consumption» in «Kill»).
- **After the kill:** the behemoth's box (`collectBox`; SOLAR_CLASH in «Collect») in configuration `collectBoxConfig` (2) and
  formation `collectBoxFormation` (Veteran), wait for it up to 5 s, collect for up to 20 s; then the next map by the timers.
- **Check live**: the waiting and spawn points, the respawn time, the box name, the EMP threshold — whose HP
  `empPercent` means in the reference (accepted: the ship's).

**Added from the reference (2026-11-13; what they do — by name, the code is closed):**
- `petOnlyOnBehemoth` — the pet is put away (the «put away» request) while the behemoth is not in view; it is released when it appears;
- `usePetCombatBeacon` and PET `useHpLink` / `hpLinkMinPercent` (65): in a fight HP Link (a row flag) while ship HP is below
  65 %, otherwise «Combat Beacon» (pet mode 18);
- `usePrismatic` / `prismaticPercent` (50): a prismatic shield — `ability_spectrum`, `ability_spectrum-plus_prismatic-
  reflecting`, `ability_citadel-plus_prismatic-endurance` (whichever the ship has), when ship HP is below the threshold;
- `useSpearheadJamx` / `jamxDistance` (750): JAM-X (`ability_spearhead_jam-x`, `ability_spearhead-plus_jamx-creed`) on the
  behemoth closer than the distance (like the community script — together with EMP);
- NPC flags `USE_LEECH` («Use Energy Leech»: `tech_energy-leech`) and `USE_ABILITY` («Use Ship Ability»: the first ready
  combat ability of the ship from the list `Attacker.FIGHT_ABILITIES` — Venom, Diminisher, Sentinel, Spectrum, Solace,
  Aegis, Tartarus, Hecate, Retiarus, Solaris, Zephyr, Berserker, Citadel Fortify and others; without teleports, cloaking,
  minimap, Draw Fire). They work for any NPC, not only the behemoth. The names are from the item bar the server sends.

**Not done from the reference settings:** `spearheadMode`, `useNovaOnce` (what it is is not clear), `useDrawFire` (Citadel: pulls
fire onto itself — for a group), `attackRandom`,
`chaseEnemy` / `chaseDistance`, `useRoamConfigOnLowHp`, `changeMapAfterDeath`, `useInfectionMine`, `buyCloak`,
`ignoreDisruptor`, `waitSecondsAfterJump`, `BLACKLIST`, `readMapInfo` / `channelID`.

### Group and foreign trains at the behemoth — analysis (2026-11-13)

**Reference profile A** (behemoth profiles `behe.json`, older `behehe.json`; logs 2026-10-23…27): a group is the behemoth module
with `followLeader` + `leaderId` (follow a leader player, `followSpeed`), invitations are the INIVITATION section (accept from
a list / from everyone). Enemies: `defenceMode` (answer), `chaseEnemy` + `chaseDistance` 1500 (chase enemies),
`killOthers`, `BLACKLIST`, `attackRandom`; abilities for a group — `useDrawFire`, `shipAbilityForGroupMembers`.
A separate player-hunting module SHIP_KILLER (`maxKillPerPlayer`, `strictFollow`, `onlyBlacklist`). In the logs of the solo behemoth
it is often killed by players (one — 26 and 29 times per session), it constantly buys cloaking, sets an infection
mine, burns a leech and a precise aim.

**Reference profile B** (7 behemoth profiles, 5 different modules; the code is closed/obfuscated — settings and the log are visible):
- a cycle module (solo) — farming among trains: `behemothPolicy = IGNORE_ATTACKED_USE_COUNT` (do not leave from attacks, count
  enemies; threshold 0 — never), `avoidEnemyOrbit` (do not stand in the ring of foreign ships), arrival exactly at the spawn, cloaking
  at Heart, HP Link; AntiPush (4 deaths → a 5 min pause). The log has 67+ behemoths at ~5,700 uridium each, no escapes; the kill counts
  by the uridium that arrived > 5,000; an unseen map — the timer shifts by a lap (~14 min); transfer 70 / 130 s.
- a behemoth module of another author (`BEHE-CLOAK`, `Berti…`): PVP_HELPER (hit the enemy first / last / after big NPCs,
  ENEMY_RADIUS 350), DEATH_COUNT (this many deaths — another map), CLEAR (clear NPCs), cloaking after the behemoth's death,
  a damage beacon 10 s before the spawn, PET_LINK_HP 0.6–0.65.
- a helper module (`BEHE SPEARHEAD`): pvp (enemyRadius 500, attackRadius 1250, onlyRespond), deathCount 3, waiting in a
  preferred zone, damage beacon and Spearhead.
- another profile with a PvP helper (`Behe_Clear`): players closer than 500 — hit (farther than 1,000 — no), RSB, no chasing.
- a follow module + defence mode (`Behemoth_CITA` — a train of Citadels): follow the group leader (STRICT_MODE), hit
  NPCs and players; defence: answer attackers, help own (clan, union, group), go to the group.

**Done on top (all by ticks, off by default — the former farming does not change), «Behemoth» tab:**
- «Foreign train at the behemoth» (`trainMode`): we do not leave from their attacks; `trainRadius` 1500 — who counts as a train;
  `trainEnemyLimit` (0 — do not leave) — more enemies → another map until the next behemoth; `avoidEnemyOrbit` —
  stand on the other side of the behemoth from the foreign ships on our radius and shoot from there; `deathsPerSpawn` — died this many times
  at the behemoth → skip the map until the next one.
  The first look decides (1.5 s after the behemoth is seen): a started fight is not dropped, even if a train has arrived.
  `trainEnemyLimit` is 12 by default; `trainAtLocator` (on) — the same crowd at the locator point before the behemoth →
  skip the map; `leaveSkipped` (on) — leave the skipped map at once, do not fly to the locator point on it;
  `empOnlyPlayers` (on, the «Fight» section) — EMP only when a player shoots. The button «Set proven settings»
  sets everything proven (`BehemothProven`: 1500 / 12 / 4 deaths, all three ticks, `avoidEnemyOrbit`,
  `learnSafeSpot`); the config check before the start names every difference from the proven.
- A cycle-module scenario (solo, analysis 2026-11-14): waits in the preferred zone of the config — one 75×75 cell per map:
  1-BL 18620/6549, 2-BL 5180/4977, 3-BL 2660/2357 (1,100–2,560 from the spawn place); goes to the behemoth by the locator
  (flag `PET_LOCATOR`), `IGNORE_ATTACKED`, radius 500, RSB, HP Link; EMP and ISH — extra flags (the OFFENSIVE flag at
  the behemoth: useEMP, useISH), the ability — custom abilities by NPC flag; respawn in the port, no repair. Ours:
  `waitInZone` + zones 306–308 from that scenario, `abilityAtStart` (the ability right at the behemoth), `empThenIsh` (a player shoots —
  EMP, right after it ISH, no HP thresholds), `pushThrough` (on behemoth maps do not leave from a train, EMP on the way, fly to the
  spawn place), `deathsPerSpawn` 1 (died — the next map); the button «Set as in the cycle scenario». The forbidden strip
  of 1-BL from that scenario (x 17,640–18,760) was not carried over: its own waiting point falls into it.
- «Players» (`PlayerFight`, a fight with a player: select, ammo `pvpAmmo`, hold ~550): `respondPlayers` +
  `respondRadius` — answer those who shoot at us; `defendGroup` — hit those who hit our group; `huntEnemies` +
  `huntRadius` — attack enemies nearby; `blacklist` — always; `enemyFocus` BEHEMOTH (players, only while there is no
  behemoth) / ENEMY (enemies first). An enemy is another faction or the blacklist; own clan, union, pact and group are not.
- «Group» (`followLeader`, `leader` — a name or number, empty = the group leader, `followDistance`): to the leader's map, near
  him, hits the player he hits (the leader's target from the group packets); hits the behemoth itself. No leader in the group — alone.
- Configs «behe - …»: `followLeader` and the leader number — as in the reference (without a group with him the bot works alone).
- **Train: leader or follower (2026-12-06; from an analysis of two reference follow/train modules).** `role` in the behemoth settings: `SOLO` — alone; `LEADER` — works alone, the followers are called by the «Group» tab
  (invite players from a list); `FOLLOWER` — follows the leader. Old configs without `role` — by `followLeader` (its window
  keeps writing it, for earlier builds). Whom to follow: `leader` (a name or number; empty — the group leader), then `followPlayers`
  in order — like players with a mark in the reference: a group member anywhere, otherwise a ship with this name on our map
  (`BehemothModule.pickLeader`). Nobody — works alone.
- **Support in a fight with a player** (`PlayerSupport`, from `PlayerFight` after the attack starts; as in the reference follow module):
  `supportIce` R-IC3, `supportDcr` DCR-250, `supportPld` PLD-8 — when the target's hull is not above the given % (default 100 /
  88 / 90, as in the reference config); `supportMine` — a mine `supportMineItem` (SLM-01 / DDM-01), when at least
  `supportMineEnemies` enemies are closer than 500. Only a ready item is pressed (in stock, not running and not cooling down), 2.5 s between presses and
  a human pause. All off by default.
- **Standard configs after the observed train setups (2026-12-06):** «Behemoth Follow» — a supporting follower (JAM-X 750,
  cold wave 100 %, DCR-250 88 %, PLD-8 90 %, SLM-01 mines, the pet's mega mine and sacrificial flame 50 %, boxes in Moth);
  «Behemoth Leader» — the leader farming the Behemoth (other NPCs too, cloak, boxes in Veteran, JAM-X 750, EMP 40 %,
  ISH 70 %, the pet's combat beacon and the pet only at the Behemoth, a map change after 15 s); «Behemoth Train Follow» —
  a fighting follower of the group's leader (defends him and itself, attacks enemies within 800 with UCB-100, NPCs too,
  the Behemoth's boxes during the fight, 20 s on after the leader dies, accepts group invitations).
  The names and ids of the leader and the followers are entered by hand.
- **Leader died** (`fightOnAfterLeaderSeconds`, default 20 — as in the reference `FIGHT_ON_AFTER_LEADER_DIES_SECONDS`):
  the leader is destroyed (hull 0 in the group data or destroyed before our eyes) — the follower does not follow while he is dead and for this many
  seconds after, fights on the current map (`chosen` — this map), then follows again.
- **Pet in a fight with a player** (as the reference `useMegaMine` / `useSacrificialFlame`): `supportMegaMine` — the «Mega Mine» mode
  (G-MM1, type 17), when at least `supportMineEnemies` enemies are closer than 500; `supportSacrifice` + `supportSacrificePercent`
  (50) — «Sacrificial Flame» (G-FS1, type 14), when the ship's shield is below. The mode is held for 5 s, a repeat of the same not more than once per
  30 s (`BehemothModule.petGear`); no such gear on the pet — `PetCare` says so once. In «Behemoth
  Follow» both are on, in «Behemoth Leader» off.

- **Following a leader who is not in the group (analysis 2026-12-06).** Three ways seen in common follow modules:
  1. *The same map:* the leader's ship is seen; it is found by its id or name (or a player mark) and followed — no group
     needed. Here: `followPlayers` does this for a ship on our map.
  2. *Another map, the game's contact list:* for online friends and clan members the server sends the current map
     (`ContactListEntryAttributeMapModule.currentMap` inside `ContactListEntryAttributeCommand`); a follower who has the
     leader in the friend list or the clan learns his map without a group and jumps there. Here: `World` keeps name, clan and
     online of a contact but not the map yet.
  3. *A shared channel:* the leading bot writes its map to a messenger channel (a webhook), the followers read it (settings
     «write / read map info» with a channel id; a «train sync» task with a leader id and a webhook). Not needed while all
     accounts run in one program or the leader is in the friend list.
  Done here (2026-12-06): `World` keeps a contact's `currentMap` (also from `ContactListEntryAttributeCommand` sent on
  its own — 19 in the recordings, ignored before) in `WorldSnapshot.Contact.mapId`; every account writes its id, name,
  map, place, target and whether it is alive to `FollowBoard` about once a second (`BotRunner`). `pickLeader` looks for
  each wanted player (`leader`, then `followPlayers`): a group member; with `followProgram` (on) an account of this
  program on the board; with `followContacts` (on) an online friend or clanmate with a known map; a ship of that name on
  our map. A leader on our map whose place is unknown (only the friend list's map) — the follower works on its own until
  he is in sight. Both switches in the «Group» part of the config window.
- **A follower set up like an observed one (2026-12-06).** Two follower setups seen in live play, and the settings that give
  the same behaviour here (a local config is a copy of the default; ids and names are entered by hand):

  | Observed behaviour | Settings here |
  |---|---|
  | A supporting follower of one fixed leader (by player id): jumps through portals after him; supports with ice, DCR-250, PLD-8, SLM-01 mines, the pet's mega mine and sacrificial flame, JAM-X within 750; boxes in Moth; attacks the players of its blacklist and enemies near; invites a fixed list of players every minute; never repairs; revives at the portal; the pet in combo guard, HP Link | a copy of «Behemoth Follow»: `leader` = the id, `blacklist`, `huntEnemies` 1 500, `hpLinkPercent` 80, the pet gear `COMBO_GUARD`; «Group»: invite the list, open invitations, accept off; safety: `repairHpMax` 0, revive `PORTAL` |
  | A fighting follower of the group's master or of players with a mark: goes to the group leader's map (checked every 5 s), defends him and itself, hits players and NPCs within 800–1 250 with UCB-100, takes the boss's boxes during the fight, fights on 20 s after the leader dies; repairs only with no NPC near and below 50 %; revives at the portal | a copy of «Behemoth Train Follow»: `role` `FOLLOWER`, `leader` empty (the group leader), `followPlayers` = the marked players' ids, `respondPlayers` (radius 1 250), `defendGroup`, `huntEnemies` 800, `pvpAmmo` UCB-100, `killOthers`, maps 1-, 2- and 3-BL; safety: `repairHpMax` 0, `repairHpNoNpc` 0.5, revive `PORTAL`, `waitAfterReviveSec` 3; «Group»: accept from anyone |

  Neither setup leaves the crowd or repairs early, so the pre-start check warns «behemoth among trains: does not leave the
  crowd» and «repair at HP below 0 %» — on purpose, both observed followers work this way. Observed besides: both died
  often (dozens of times a day); the fighting one ran in a limited mode that did only NPCs and boxes, so here it behaves as
  its settings say rather than as it was seen. One account runs in one program only: two programs on the same account
  throw each other out of the game. The map from the friend list needs the leader in the follower's friend list or clan; otherwise
  the follower finds him only in the group or on its own map.

**Added more (2026-11-13), by ticks:**
- `arriveOnTime` — arrival exactly at the spawn (a cycle module: «due 129 s, travel 130 s, lead 0 s»): while the next behemoth is
  further off than the flight, the bot waits on its map at the waiting point (cloaked, if on), leaving at the transfer time
  + 5 s; the transfer time between maps is learned by the bot (90 s before that); a map where the spawn was not seen — the timer a lap
  ahead (the cycle module's «unwatched rollover»).
- `rewardUridium` (5,000) — counting by uridium: this much arrived within a minute after the behemoth was in view — the kill is ours;
  one that left the view without a word from the server counts as dead (timer, box).
- `useCloak` + `cloakFormation` — CL04K cloaking while waiting (in the game's item panel it is the only one, `equipment_extra_cpu_cl04k`,
  counter = charges of the installed processor; `-xl/-m/-xs` — shop and site ids); a formation for that time (a reference cycle module — Heart).
  Purchase — the «Purchases» tab, CL04K-XL (in the shop the category is «special», 15,750 uridium — from a reference log; the
  shop page with it was not found, the offer was set by hand). Protection: bought, but not increased in the game within 2 min — do not buy until
  restart (in the reference 19 of 21 purchases took uridium without the cloaking arriving).
- `cloakRefill` (+ `cloakCraft`, `cloakCraftAmount`) — as the reference `autoCraftCloak` («cloak craft to base»: 2-BL → 2-8
  and back in ~1.5 min, once per ~30 min): the CL04K charges ran out (the counter in the item panel is 0) and the behemoth is more than 4 min away —
  to the own x-8, to the base; there the site (`flashAPI/inventory.php`, `getHangar`) says whether a spare processor exists; if not — a craft
  in assembly (`recipe_blueprint-cloakcpu-blacklight`) and collect; the spare with the most charges is installed through the site
  (`action=move`, like dragging on the inventory page) into every config that had cloaking, the empty one is removed; if the game
  did not see it within 20 s — re-enter. A failure — the next attempt in 15 min. Code — `orbit.bot.run.CloakCare`.
- Behemoth timings (analysis 2026-11-15: the log of our bot over a night, the reference cycle module — code and its debug file,
  reference logs): the next behemoth comes **15:00 after the death** (reference: constant 900,000 ms; another reference: reward →
  reward on one map 15:03–15:18). The map order is a ring 1-BL → 2-BL → 3-BL → 1-BL, it does not change; two short
  gaps (1:15–3:45) and one long (9:00–11:20), which of them is long floats: a behemoth that lived longer
  shifts its map. Our model was wrong: the death was dated by the spawn time, the respawn was taken as the minimum over the
  samples, unseen cycles were rolled over without limit — the forecast drifted early, the bot waited ~2 min and left (a night
  01:00–07:44 without behemoths). The reference: arrived on a map, 60 s after the due time there is no behemoth — the timer is unknown;
  no more than 3 unseen rollovers, then unknown; an unknown map — a fly-round in a free window; without timers — up to
  15 min on a map; timers expired by more than 900 s are thrown out on load.
  Done the same (2026-11-15): respawn — 15:00 from the death (own — `respawnSeconds`/`respawnMinutes`), the learned
  «minimum» is no longer taken; death — when the behemoth vanished from the locator list (no later than 10 s after the last
  time in the list), not the time of its appearance; the bot was on the map on time and there is no behemoth — the map's timer is forgotten; no more than 3
  unseen rollovers (`MAX_UNWATCHED`), then the timer is unknown.
- `relearnTimers` + `relearnMinutes` (20) — (2026-11-15): the bot already worked by timers, but no behemoth has been seen for this many
  minutes — the BL map timings are forgotten, on every map the bot waits until a spawn (up to 17 min), until it has learned all three.
- Behemoth boxes (`MINDFIRE_BEHEMOTH_BOX_*`) are personal to each player (2026-11-14): others do not see them and do not
  take them — a train at the spawn place will not collect our boxes, they wait for us until the server reboot.
- `petLasersOff` (yes by default; chosen 2026-11-15: pet lasers on the behemoth can push honour
  below zero, so they must be removed) — once per start the bot reads the pet's equipment on the site, `getHangar` (`config.N.pet.EQ.lasers`);
  if lasers are installed — in a free window the same trip to the own x-8 to the HQ, removal from every config with one `move`
  (`target "pet"`, `slotset "lasers"`), a check on the site, a re-entry so that the game re-reads the pet. Only with the
  pet on. The bot does not put the lasers back.
- Negative honour — a break (`safety.honorBreakMinutes`, default 15, 0 — none; for all modules): the reward line
  `0|LM|ST|HON|<minus>|<total>` and the pilot's total honour fell — leave the game (like a stop: portal, exit), a break, enter
  again. A reference bot (its honour check): a loss of 10,000 at once, by default only 100·2ⁿ (as for a kill) —
  exit and a full stop. Another reference: `GENERAL.breakIfLostHonor`.
- `beaconBeforeSeconds` — a damage beacon (DMG_BEACON in the reference = the pet's combat beacon, `g-bc`): N s before the spawn — to the
  spawn place, the pet in «Combat Beacon».
- Configs «behe train - <bot>» — for farming among a foreign train: as «behe - <bot>» + the cycle module's solo scenario: a train is not scary,
  we go round the ring, 4 deaths → another map (AntiPush), arrival at the spawn, cloaking in Heart, a beacon 10 s ahead, repair
  off (fight to the end, as in the reference), the pet — a behemoth locator (178), the behemoth row: radius 500, flags
  of the reference (Aggressive Follow, locator, Ignore Boxes/Attacked/Ownership, HP Link, ship ability), boxes
  MUCOSUM, AGATUS_BOX, SOLAR_CLASH. The reference formations are recorded as panel keys — left as in the reference.

**Craft from the shared Rinusk (2026-11-28):** the `buy.crafts` recipes do not share ingredients by priority — the one that is built
is whichever has its threshold fire when the ingredients suffice. RSB-75 (2,500 Rinusk per craft), A-BL (1,500) and Seprom (1,250) take Rinusk
from one stock (~100–115 per hour from bosses): on 28.11 at 07:30 with 1,323 Rinusk Seprom ran out and took 1,250, A-BL (199 pcs in
stock) waits again. Left so (chosen); if a priority is needed — an order by the list or a reserve per recipe.

**Not done (later):** a cloaking craft (the reference flies to base 2-8 and builds it in the assembly window from Rinusk and Blacklight
Trace; the recipe key is unknown — a recording of the assembly window is needed), an AntiPush pause, Draw Fire and abilities for a group,
SHIP_KILLER (hunting players as a separate module), a kill limit per player (`maxKillPerPlayer`).

**Next (2026-11-13), in order:**
1. Farming the behemoth when a foreign train nearby farms it and hits us — as in the reference (a cycle
   module: `behemothPolicy = IGNORE_ATTACKED_USE_COUNT`, `avoidEnemyOrbit`, arrival at the very
   spawn, cloaking, HP Link). Right after checking the ordinary farming.
2. In a group: follow the leader (`followLeader`, `leaderId`, `followSpeed` in the reference) — in the future.

Below is the first sketch.

- **Points.** One spawn point on each BL map. The bot remembers it, like the cube spawns.
- **Timer.** The respawn time on each map.
- **Cycle:**
  1. Wait at the point of the map where the behemoth will appear sooner.
  2. Go round the three maps by the timers.
- **Rules.** Join the fight not alone, as at an invoke. A camp at the point — the behemoth rules from stage C.

### Behemoth: points and time — checked live (2026-11-13/14)

The server sends nothing about the behemoth; it can be learned only by seeing it or from the target list of the pet locator
(`PetLocatorGearInitializationCommand`: NPC 178 is in the list — the behemoth is on the map, vanished — killed).

**Spawn places** (game coordinates; in brackets — the in-game form, ×100):

| Map | Spawn (exact) | How confirmed |
|---|---|---|
| 1-BL | 19 378 / 5 749 (193/57) | fight and locator, 5 times; community script: 194/58 |
| 2-BL | 6 900 / 5 000 (69/50) | locator and fight, 6 times; minimap marker 6 901–6 942 / 5 017–5 053 |
| 3-BL | 4 700 / 3 900 (47/39) | locator 47/38–47/39 and fight, 4 times |

**Time:**
- The behemoth appears again **~15 min 15–18 s after the previous appearance** (not after the death): 1-BL 00:18:50 → 00:34:08
  → 00:49:24 → (01:04:39) → 01:19:56 → 01:35:11 → 01:50:26; 2-BL 00:28:52 → 00:44:09 → 00:59:24 → 01:14:39 → 01:30:09 →
  01:45:09; 3-BL 00:32:03 → 00:47:18 → 01:02:37 → (01:17:52) → 01:33:10. In the «behe train» config: `respawnSeconds` 915.
- The order in each cycle: **2-BL → (+3:10) 3-BL → (+2:05) 1-BL → (+10:00) 2-BL** — trains go by it too.
- **The times above are examples of one night, not a schedule.** The interval «floats» 15:00–15:30 (2-BL: 15:15, 15:15, 15:30, 15:00,
  15:19), the cycle's shift against the clock is different in another session. So the bot keeps no fixed clock: every
  seen appearance (178 in the locator list) updates the map's timer; a missed one — the timer is carried a cycle ahead
  (an error of up to ~15 s per cycle) and corrected at the next seen one; no timers (a new session, a server restart) —
  `waitFirst`: wait on the first map until the first behemoth. Only the spawn places are reliable.
- The behemoth lives **9–60 s** (mostly 20–35 s): 1–2 trains of 6–15 players stand at the spawn.
- The locator blinks (a point / «nothing» every few seconds) — hold the point for ~10 s and while 178 is in the list (as in the reference,
  `graceMs=10000`).

**Where to wait** (the bot computes it; walls — the server's «no access» zones, grey on the minimap — are taken into account):
- the waiting point — 2,000 from the spawn, farthest from the «portal → spawn» paths, with a direct view of the spawn: 1-BL 200/38,
  2-BL 58/32 (69/70 — behind an L-shaped wall, not suitable), 3-BL 36/21;
- 12 s before the spawn (`closeBeforeSeconds`; 45 s with a train — death before the spawn) — the «near point»: 1,200–1,800 from the
  spawn, ≥ 1,500 from visible enemies, with a direct view of the spawn;
- `learnSafeSpot`: an enemy «heat» map (`local/behemoth-heat.json`, cells of 500, a mark every 2 s, a death — 40) —
  wait where enemies were seen least within 3,000 around, not closer than 2,000 to portals and 1,000 to train paths;
- closer than 1,200 at the spawn trains stand — they kill before the behemoth appears (01:29, 01:32).

**Reward:** split by damage; survived until the behemoth's death with 14 players of a train — +720,764 credits and +36 uridium
(01:45, 2-BL). In the reference cycle module — ~5,600 uridium per behemoth.

**Reward and the crowd (night 2026-11-14, 13 behemoths in a fight):** a reward came when 1–10 enemies stood at the behemoth on approach
— 1 → +1,870,629 cr. and +93 urid. (3-BL), 6 → +1,073,050 / +53, 8 → +720,764 / +36, 10 → +259,805 / +12 (killed not by
us, a damage share); at 14–15 — death within 4–13 s, nothing. The damage share counts **even after our death**:
04:49 2-BL — 8 enemies, the bot hit for 21 s (behemoth 90 → 58 %), died, the behemoth died later — +1,087,311 cr. and +54 urid.
So the main thing is to deal damage in the first seconds, not to survive to the end. Defence in order (prism from the start, ability, ISH, EMP)
extends life by seconds, but does not save against 13+. So in «behe train» `trainEnemyLimit` is 12: more than 12 enemies within
1,500 of the behemoth — the map is skipped until the next, the bot flies at once to wait on the next by the timers (the locator only
dates the skipped map). Most often 3-BL is freer: the train from 2-BL gets there at the end of the behemoth's life.

### The best build for now (2026-11-14, 17:30 Kyiv time)

Commit `f62d906` (the mark of the previous best — `behe-good-2026-11-14`, `b709da5`), the «behe train» configs — in
`local/good-2026-11-14/` (the enemy limit 0 was set later). What is good in it, checked live:
- the reference scenario: the reference zones, a prism at the behemoth at once, a player shoots — EMP and right away ISH, on the way it does not
  leave from a train, after death at the behemoth — the next map; enemy limit 0 — fights with any crowd;
- behemoth boxes (`MINDFIRE_BEHEMOTH_BOX_2`) at the spawn place are picked up while waiting, if there are no enemies nearby: per
  hour ~167 M credits and ~52,000 uridium — 25 times more than the damage share (~6.4 M, 5 rewards in ~15 fights);
- a false behemoth death (left the view, the locator still holds) is fixed; a skip ended — the map is chosen again;
- after a KIK re-entry in 20 s / 1 / 5 / 15 min without a stop, a planned re-entry once per ~40 min at a calm moment;
- a pause does not reset the module's plan, the wait after a click is an account setting (1 s).

Known and not done: the timer is counted only from a seen death (the bot leaves the map before the behemoth); «a train at the
spawn place — wait» is overridden by the «no behemoth» check; Fortify is switched on by the ability (switched off in the config);
the ship dies in almost every fight with a train (10–20 s), checks with boxes after series of deaths.

### One map: «Behemoth Train» single-map config and a live test (2026-11-16)

- A level-22 pilot goes only to 3-BL. A config for it (`local/configs`, not in git) — a copy of
  Default «Behemoth Train» with `maps: [308]` and the work map 308; the bot waits for every behemoth on 3-BL without transfers.
  The ship is not chosen in the config — the active one flies (in the test — Solace); the cloaks (CL04K, formation `f-11-he`) are on,
  a refill from the base is off, as in all train configs.
- The first hour: 3 behemoths on 3-BL. On entry the bot flew to 3-8 and removed the pet's lasers (14 pcs), cloaking after
  every fight (13 → 11 charges), a counted behemoth — +5,723 uridium, 18.7 M credits, 10.9 M experience, 68,508
  honour, resources (237 Eternal fragment, 119 Rinusk); the damage share when someone else finishes — 0.5–0.8 M credits.
- A death at 19:17: the connection lagged ~2 min both ways (Wi-Fi was fine, on another account the server in the same minutes
  corrected the position 5–10 times more often) — commands did not arrive, the ship's HP «froze» at 25 %, repair in the config is off.
  Fixed afterwards:
  - **RSB-75:** a shot is also counted by the drop in ammo — RSB shoots and the game returns A-BL between two looks of the
    bot, this was read as «the game does not switch ammo» and a minute without RSB;
  - **EMP/ISH:** a use is counted (and in «per day») only when the game answered — a cooldown started or a charge dropped;
    no answer for 4 s — «the game did not answer the use», the next attempt in 20 s (before: ISH every 5 s, all counted);
  - **revive:** one paid per death, however many times the button is pressed (a repeat in 15 s without an answer
    was counted as a second paid in a row and moved to the base).
- [ ] Proposed, not decided: the game does not answer commands several times in a row — the bot reconnects itself instead of standing under
  fire (one case — no rule is introduced without agreement).

### Died before the behemoth — time by our own death (2026-11-16)

A live test (1-BL, 21:06): the bot hit the behemoth, a player killed the bot before the behemoth died; the bot revived and
left on «skip the map», did not see the behemoth's death — the 1-BL timer vanished, although the bot later picked up this behemoth's
box (+5,809 uridium). The locator did not help: after the revival the pet is in «Combat Beacon», there is no target list. Now (chosen):
died in a fight with a behemoth, and its death since the spawn is not recorded — it is counted by our own
(`BehemothModule.diedBefore`, journal «Died before the behemoth … — counting its death by our own»). The error — how long it lived
after us: with a train, seconds (7–28 % HP, 74 % in 13 s). If it sees it alive later — the timer is unknown again until a real
death.

### Late for the behemoth — the timer is not erased (2026-11-16)

Live, 3-BL 22:41–22:47: the timer was right, the bot left 2-BL «just in time» (the transfer by the average 1:13, a margin of 5 s), and
the flight took 1:54 — late by ~40 s, the train had already killed the behemoth; the rule «by the timer it should be there — it is not — forget» erased
the right timer. Now: arrived later than the behemoth's time and did not see it — it is assumed that others killed it in that time,
the next one after the respawn («arrived … later than the behemoth's time — did not see …»); erased only if the bot was on the map
by the spawn. The departure — with a margin of 20 s (was 5), the transfer is remembered by the longer of the last ones (`max(new, average)`).

### A train at the spawn place — wait, do not blink (2026-11-17)

Live, 2-BL 08:05 and 08:19: the 2-BL timer is unknown, a train stands at the spawn place and waits for the behemoth; the bot wrote
«train at the spawn place — waiting on» and left after 2–4 s. From the waiting point the train is at the edge of view, players are visible
now and then not — the «train waits» check was dropped on the first frame with fewer than three of them. Now a train once seen at the spawn
place holds the wait for another 45 s after it vanished from view (`TRAIN_STICKY_NS`), within the former 3 min.

### The map's time is unknown — wait on it (2026-11-17)

The night of 16–17.11: the 2-BL timer was unknown, the bot waited there 2 min each time (`changeMapSeconds`) and
left — from 02:00 to 08:20 not one behemoth on 2-BL, although a train stood at the spawn place and waited for it. Without a timer
the bot must wait in place until the behemoth comes. Now `waitUnknown` («Behemoth» tab,
on in Default «Behemoth Train»): on a map with an unknown time the bot stands until the behemoth comes (up to the respawn +
2 min); it leaves earlier only for a behemoth with a known time on another map, when it is time to fly to it. If there
the timer did not come true (the bot was on the spot by the due time, no behemoth) — the timer is erased, and the bot stays to wait on this map, like on
any unknown one (a wrong timer is more often early). The tick is on in Default «Behemoth Train» and «Behemoth».

### The pet «works», but it is not on the map (2026-11-17)

At 01:42–01:45 the connection broke, the ship died, the bot re-entered already dead. There was no
`PetDeactivationCommand` packet — for 9 hours the bot counted the pet as released: the card «works», it did not try to release,
only sent mode changes (the game is silent), the locator is empty, not one behemoth. By the client recordings after entry the pet
is always put away (`PetInitializationCommand`, release — `PetRequest` 2 → `PetHeroActivationCommand`). Now every entry
(`ShipInitializationCommand`) clears «released»; only the server's answer makes it released.

Refinement (2026-11-21, gates α): «released» is cleared only on an entry by a new connection (the bot sent
`LoginRequest`) and on revival. On a jump into the next part of the gates the connection is the same, and the server leaves the pet
outside. The bot counted it as put away: the release stayed unanswered, and the kamikaze waited for the pet for half an hour.

## Stage E. Quests

- Lift the ban on Invoke XVI and Mindfire Behemoth in quests.
- Take quests on them by the join rules from B and D.
- Attend IX in quests — solo, as in stage A.

## Settings (draft)

The «Invoke» module tab:
- maps;
- while waiting: nothing / Impulse / Impulse and Attend;
- not farther than N from the middle of the area;
- join the fight:
  - ships nearby ≥ K;
  - the invoke has ≥ X% taken off;
  - alone allowed;
- if the target is held: skip and wait for the next / at the end of the fight / from the edge of the radius;
- do not return to those who killed for N min;
- group: leader / follower / none, defend the group, clear the spot and its conditions.

## B. Invokes — done as in the reference (2026-11-13)

Source: reference profiles «MAP - Invoke XVI». The reference has no separate module —
it is «Kill & Collect» on a BL map; ours is the same: the «kill and collect» module and NPC settings.

- **NPC row** («Kill» table): Invoke XVI — radius 560, priority -95, ammo A-BL, the «Formation» column = Drill,
  «Movement» = stand; ticks: IGNORE_ATTACKED, IGNORE_OWNERSHIP, PET_LOCATOR, IGNORE_BOXES, AGGRESSIVE_FOLLOW,
  HP_LINK, USE_EMP, USE_ISH.
- **New NPC ticks:** USE_EMP (EMP-01 once per fight in the radius), USE_ISH (ISH-01 when HP is below the threshold), HP_LINK (the pet
  in HP Link while we hit it); IGNORE_BOXES now works (boxes are not taken for 30 s at the place of its death).
- **New «Formation» column** — an own formation for this NPC (otherwise — from «Main»).
- **«Kill» tab, «Targets»:** «Avoid foreign trains» (this many players not from the group at the target — skip, by default
  3 in a radius of 1500), «ISH-01 when HP below» (60 %); RSB — «RSB when ready» now shoots.
- The BL NPC numbers for the locator (not in the client's game.xml): Impulse II 175, Attend IX 176, Invoke XVI 177, Strokelight 266,
  Abide I 268, Seeker Rocket 159 (from the reference).
- A ready config for 3-BL (while there is no invoke — Impulse II on MCB-25, priority 10).
- [ ] check live.
- **EMP-01 and ISH-01 consumption** («Kill» tab, the «Consumption» section, 0 — no limit): EMP-01 — how many times per fight (1),
  per hour, per day, a reserve «do not touch»; ISH-01 — a pause between uses (5 s), per hour, per day, a reserve. The count per pilot is in
  `local/ability-use.json`, a restart does not reset it; the limit exhausted — one line in the journal.
- **Auto-buying EMP-01** — in the «Purchases» tab (EMP-01 in the item list, like ammo). ISH-01 is not sold in the shop.
- **Configs one to one with the reference** (2026-11-13): four configs «MAP - Invoke XVI - …» —
  from the same-named reference profiles (`local/configs`, not in git). They fight only Invoke XVI on 1-BL and
  2-BL, not Impulse and the others (as there); zones, Drill/Wheel formations, repair 30→60 %, boosters, the invoke's box
  (SOLAR_CLASH), the pet — a locator on Invoke XVI.
- **Added from the reference:** «Buy fuel when it runs out» («Pet» tab; the game's «buy fuel» key —
  a pet request №6, no more than 5 attempts in a row, once per minute) and «…of them from one player» («Safety» tab:
  this many times one player destroyed the ship per start — the bot stops; NPCs do not count). What exactly the reference does
  with this limit is not visible (the code is closed) — ours is a stop, as with the general death limit.
- Not in ours from these profiles: anti-push (on in only one of the profiles), a break on a loss of honour.

## Points at the behemoth: where to wait and where to step back (2026-11-20)

![BL maps: the behemoth's place, train routes, points](img/bl-maps.png)

The picture — `tools/BlMap.java`, the walls — `reference/maps/bl-walls.json` (the server's NO_ACCESS zones, learned by the bot on
19.11). The train routes «portal → behemoth» — the shortest path round the walls (grid 100, 150 from walls, then
straightened), a strip of ±1,000, with corrections from how trains go in the game (2026-11-20):
- **trains go only between BL maps**: from the portals on x-8 (1-8, 2-8, 3-8) there are no routes;
- **3-BL** — the train from 2BL goes not over the upper wall, but **by the bottom, past the base** (118/120), under the end of the long
  vertical wall (62..72, up to 110) and from the bottom left up to the behemoth.

This is an approximation: trains fly similarly, but need not exactly so.

(2026-11-20) The bot must not ignore offenders and the circle from the config — stand at the edge of the offender's circle, follow
it when the circle moves, and stand when the circle stands; wait at the side of the behemoth's place so that those from the train that have not yet
arrived do not run into us; the waiting points — closer to the behemoth's place (on 1-BL by the radiation, not by the wall); «straight through» — only on the
approach to the behemoth. The points were chosen together (tried, not final):

| Map | Behemoth | Waits now | A1 side | A2 side | B at the wall | C at the edge (radiation) | D portal |
|---|---|---|---|---|---|---|---|
| 1-BL (306) | 194/58 | 189/65 | 202/43 (944) | 204/71 (1 570) | 193/19 (**362**) | 204/46 (1 103) | to 3BL |
| 2-BL (307) | 69/50 | 51/50 | 60/35 (791) | 53/57 (1 050) | 54/47 (1 507) | 69/6 (570) | to 1BL |
| 3-BL (308) | 47/39 | 26/23 | 31/31 (1 788) | 57/25 (1 720) | 23/7 (4 000) | 47/6 (3 300) | to 1BL |

In brackets — the distance to the nearest train route; bold — a point almost on a route (closer than 500). A1/A2 — where to wait
(1,700 from the behemoth's place, off the routes), B/C — where to step back if there is no room at the side, D — the nearest portal
(a jump and back, a last resort).

2-BL, B: at first it was 67/89 at the lower wall (3,900 from the behemoth) — replaced by decision: a wall closer to the
behemoth is needed, to have time to fly in and deal as much damage as possible for the box. Now 54/47 — at the left wall of
the «pocket», ~1,500 from the behemoth and from the routes.

What the routes show: on 1-BL the train from 2BL goes round the wall on the right, along the map edge (by B), from 3BL — from below; on 2-BL
the behemoth is in a «pocket» of walls, open at the top — trains from 1BL and 3BL come in from the top, and the current waiting point (51/50)
is not on the trains' way (there is no route from 2-8); on 3-BL both trains come from below (from 1BL — from the lower left corner, from 2BL —
past the base), there are no trains from above the behemoth.

### New points instead of those near the routes (variant 2)

![BL maps: new points instead of those near the routes](img/bl-maps-v2.png)

The same rules, but by routes round the walls (`tools/BlMap.java <dir> v2`): A — a ring of 1,500–2,200 from the behemoth's
place, not closer than 1,000 to the routes and not closer than 60° to another side point, the nearest; B — at a wall, 1,500–4,000 from the
behemoth, not closer than 1,200 to the routes, the nearest to the behemoth; C — at the map edge (600 inward), not closer than 1,200 to the routes,
the nearest to the behemoth. In the picture the old ones are grey, an arrow «was → became».

With the corrected routes only one replacement is needed: **1-BL, B 193/19 (362 from a route) → B\* 193/73** — at the wall under the
behemoth, next to A2, 1,457 from a route and 1,503 from the behemoth. On 3-BL the former points turned out far from trains
(A1 31/31 — 1,788, B and C above the upper wall — 3,300–4,000), on 2-BL C 69/6 — 570.

In total for a trial: 1-BL — wait at A1 or A2, step back to B\* or C, a last resort the portal to 3BL; 2-BL — A1 or A2, step back to B
(54/47) or C, the portal to 1BL; 3-BL — A1 or A2, step back to B or C (above the upper wall, ~3–4 thousand from the behemoth), the portal to
1BL.

### Variant 3: all points anew by the corrected routes (proposal)

![BL maps: points anew by the routes](img/bl-maps-v3.png)

`tools/BlMap.java <dir> v3`: A1/A2 — 1,300–2,000 from the behemoth's place, 1,000+ from the routes, from different sides (60°+),
the nearest; B — at a wall, 1,500–3,000 from the behemoth, 1,200+ from the routes, the nearest; C — at the map edge, 1,200+ from the
routes, the nearest to the behemoth. The aim is to reach the behemoth and deal damage for the box without standing on the trains' way.

| Map | A1 | A2 | B at the wall | C at the edge | D |
|---|---|---|---|---|---|
| 1-BL | 189/70 (1 300 / 1 271) | 204/65 (1 300 / 1 230) | 193/73 (1 503 / 1 457) | 204/66 (1 280 / 1 210) | to 3BL |
| 2-BL | 56/54 (1 299 / 1 299) | 81/47 (1 299 / 1 251) | 54/50 (1 500 / 1 500) | 77/6 (4 472 / 1 234) | to 1BL |
| 3-BL | 34/36 (1 299 / 1 299) | 42/26 (1 300 / 1 300) | 38/27 (1 500 / 1 500) | 47/6 (3 300 / 3 300) | to 1BL |

(in brackets: to the behemoth / to the nearest train route)

What is visible: on every map the place near the behemoth that is free of trains is one and on one side — on 1-BL the «pocket» under the behemoth at the
right edge (between the wall and the radiation), on 2-BL the left part of the «pocket» (A2 81/47 — on the right, at the right wall of the pocket),
on 3-BL top left, under the upper wall. The points there almost merge: there is essentially nowhere to step back from them except the portal (D) —
on 2-BL and 3-BL the edge point is far (3–4.5 thousand). So the main thing is not the points but the behaviour: stand at the edge of the
offender's circle and follow it (the idea above).

### Variant 4: wait outside the circle of a train standing at the behemoth (tried since 2026-11-20)

![BL maps: waiting points outside the train's reach](img/bl-maps-v4.png)

(2026-11-20) Stand on the point; an offender came — step back beyond its circle (the «Avoid» radius in the config), so as
not to be in it and so that the train does not see us; the circle left — straight back to the point; in the «pocket» — step back into the corner, not
stand in a dead end; an offender — any player who hit us, of any company; the retreat distance and the points — in the config. Only
for farming the behemoth among foreign trains, the rest is not touched.

Done (the behemoth module): the step-back at the waiting point also takes into account offenders of any company (`Stats.offenders` from
`Offenders`), the retreat distance — `dodgeMax` (by default the former 1,200; the «Behemoth» tab: «not farther from the point
than»). The return to the point — at once, as soon as there is no enemy/offender closer than the radius.

Points (`tools/BlMap.java <dir> v4`): a train at the behemoth — its players ~600 around the spawn place, with a radius of 1,200 it
reaches ~1,800 (orange); W — the nearest point to the behemoth outside this (+100) and 1,500+ from the routes; the blue dashes —
where one may step back to (2,500).

| Map | W wait | To the behemoth | To a route |
|---|---|---|---|
| 1-BL | 194/77 | 1 900 | 1 850 |
| 2-BL | 52/41 | 1 923 | 1 523 |
| 3-BL | 28/39 | 1 900 | 1 738 |

For a trial in the config «behe train - G1»: «Avoid» 1,200, `dodgeMax` 2,500, `waitPoints`
306 → 19400/7700, 307 → 5200/4100, 308 → 2650/2350 (the former — in `local/configs-backup-20261119/`).
On 3-BL W (28/39) was replaced by the former point 26/23 by decision: W is farther from the wall, the former worked.
Also in this config «wait in the preferred zone» (`waitInZone`) is off — otherwise the waiting points do not apply.

### Variant 5: forbidden zones on the approach to the point inside the «pocket» (tried since 2026-11-20)

![BL maps: approach zones and the bot's path](img/bl-maps-v5.png)

(2026-11-20) Close with zones only the approach to the waiting point inside the «pocket», do not touch the departure and the rest of the path:
on 1-BL in the pocket fly along the radiation on the right, on 2-BL — along the left wall, not cutting across, on 3-BL — along the
radiation on the left (trains do not go there), without a detour from above. The light blue in the picture is the bot's path from the portals (and the
revival place at the portal) to the point, `tools/BlMap.java <dir> v5`.

| Map | The «avoid» zone (x1..x2, y1..y2) | How the bot goes |
|---|---|---|
| 1-BL | 18 650..20 750, 1 450..7 000 — the pocket, except a strip of ~250 at the very right edge | the pocket is closed from below by a wall to the map edge: entry from above, down right along the radiation on the right, at the point — to it |
| 2-BL | 5 500..8 573, 2 600..6 133 — the pocket, except a strip under the upper wall and along the left | the pocket's right wall up to the upper edge: to the entry only from the left, round the pocket (as trains do); in the pocket — under the upper wall left and down along the left wall to the lower left corner |
| 3-BL | 250..6 200, 3 500..9 000 — up to a strip of ~250 at the very left edge | from 1BL — up right along the radiation on the left; from 2BL — by the bottom past the base and up along the left edge |

Refinements (2026-11-20): at the radiation — right up to the map edge; on 2-BL the point is in the lower left corner of the
pocket, fly there along the left wall, not cutting across. Then — at the very edges: the strip narrowed from ~600 to ~250
(the navigator keeps 80 from a zone and keeps no margin from the map edge, so the strip is passable).
After a live launch (2026-11-20) variant 5 with the strip of ~250 was accepted.

### The «Behemoth» section in the config window: simple and fine (2026-12-04, chosen)

At the top — only what everyone needs: maps, the «Other players nearby» style (**Careful** / **Bold**), a config for the time of
waiting (empty — just wait), three ticks (boxes, locator, cloaking). Everything else is under «▸ Fine tuning»
(closed on open), by groups: «When and where to fly», «Where to wait», «Fight», «Defence», «Boxes»,
«Pet», «Cloaking», «Other players», «Group». Nothing was removed, the keys in the file are the same. The style sets five
settings in which the standard configs differ: «Careful» = «Behemoth Careful» (was «Behemoth Avoid Trains v1») (`trainStyle` v1,
`waitInZone`, a step-back of 1,200 without a margin; boxes with other players — after the fight), «Bold» = «Behemoth Bold» (was «v2»; `trainStyle` v2, no zone,
a step-back of 2,500 + 150, boxes in the fight too). If one of them is changed by hand — the style is «custom», choosing a style replaces it (with a question).
The button «Set as in the cycle scenario» was removed: its set contradicted the «Bold» style; each of its settings is in the fine
tuning. The window texts have no v1/v2 and no names of other programs; «foreign / enemies / train» — «other players». The standard configs
were renamed (chosen: no v1/v2 in the names); the old name opens the same config (`ConfigStore.RENAMED`), so
accounts and the «config for the waiting time» with the old name work. The descriptions of the standard configs are in own words, without
sources.

### Two behaviours at trains and their default configs (2026-11-20)

Keep both the behaviour of the restore point (`best-2026-11-20`, 0e211dc) and the current one, switchable in the config as
simply as possible. The key `modules.behemoth.trainStyle`, in the window — «Behaviour at trains» at the start of the «Where to wait» section:

| | `"v1"` or no key — as in the restore point | `"v2"` — current |
|---|---|---|
| From whom to step back at the point | only a foreign company that stands there | and offenders of any company, with the flight taken into account (750 ahead) |
| Where to step back | rings of 300, 16 directions, up to 1,200 from the point, to the edge of the circle | rings of 150, 24 directions, up to `dodgeMax`, beyond the circle's edge by `dodgeMargin` |
| In an offender's circle on the way to the point | as it was | back from it, out — again to the point; when straight back runs into the map's edge, the way turns to a side (steps of 15°, up to ±150°) and slides along the edge, kept 500 inside the map and out of every offender's circle; no such way — the edge itself, the most room to the offenders (`BehemothModule.backAway`, 2026-12-08) |
| Straight through | only when flying to the behemoth | as soon as the locator has found the behemoth |
| Boxes of the previous behemoth in a fight (`fightBoxes`, 600 from it) | only if the behemoth has no foreign ships | and with foreign ships at the behemoth (2026-12-04, chosen; the tick «…and when the behemoth has foreign ships», `fightBoxesCrowd`, on) |

Backing out at the edge (2026-12-08, a live run on a BL map): the wait point lay in a corner near the radiation, an offender came
from the side, the straight way out of his circle led into the edge; the point there was clamped next to the ship, and it stood in
his fire for ~30 s. Now the way out slides along the edge (row above). Not changed: the moment the ship is out of the circle it
heads for the point again, so at the circle's edge it still turns back and forth (a margin before going back is an open idea).
The state before this change: tag `rollback-2026-12-08`.

Boxes in a fight (2026-12-04, a live run on 3-BL 11:55): the previous box lay at the behemoth (46/39), and in the fight the bot first stood «on the
other side» from the foreign ships (10 of them) and did not reach the boxes — it took it only after the fight. In v2 the boxes at the behemoth are now taken in
the fight, the lasers stay on the behemoth: the boxes are personal, and straight through trains v2 flies anyway. v1 — as in the restore point.
An hour later (13:58) the ship quickly collected two boxes with 13 foreign ships and died after 4 s; on request this was made
the setting `fightBoxesCrowd` (window: the behemoth section, under «In a fight — pick up boxes…»): off — in v2 too first «from the other
side», boxes after the fight; no key — on.

Without a key — v1: all other behemoth configs work as before 20.11, v2 is only where chosen. The rest (points, zones, radius) — in the config itself. The default configs in the «Default» folder: «Behemoth Avoid Trains v1» —
a copy of «behe train - G1» before the 20.11 edits (wait in the config's zone, the points and radius 1,000 as before), «Behemoth Avoid Trains v2» —
the current «behe train - G1» (the points and zones of variant 5, radius 1,200, `dodgeMax` 2,500, `dodgeMargin` 150).

The behemoth's place (2026-11-20 02:44): the variant 5 zones covered all three spawn places (1-BL 194/58, 2-BL 69/50,
3-BL 47/39), and the bot does not take a box in a forbidden zone — since 01:44 not one box either in a fight, or at the place, or after a kill
(on 1-BL a box stayed lying). By decision in
«behe train - G1» and «Behemoth Avoid Trains v2» a circle of 1,500 was cut out around each place; the code did not change.

The waiting points closer (2026-11-20 02:53, by decision: flying far, trains do not fly in that far): at 1,500
from the behemoth's place along the same line — 1-BL 194/73, 2-BL 56/57, 3-BL 35/30 (were 194/77, 51/58, 26/23; the v5 picture still shows
the former). Closer than 1,350 (circle 1,200 + a margin of 150) a train on the behemoth would keep the bot in a step-back. The cut-out in the zone around the place on
2-BL — 1,700 (the point fell on the edge of the 1,500 circle). In «behe train - G1» and «Behemoth Avoid Trains v2».
**Cancelled after 2 min** (02:55, by decision: too close, the bot was reached): on 2-BL the bot went from the old point to the new one
towards the trains at the place — a step-back, «in an offender's circle», killed in 4 s; before that it stood almost 2 min on the old one. The points are again 194/77,
51/58, 26/23; the cut-out 1,700 on 2-BL is kept.
Trying 1,700 (02:56, by decision): 1-BL 194/75, 2-BL 54/57, 3-BL 33/29; the cut-out around the
place on 2-BL — 1,900.
2-BL — 1,800 (03:11, by decision): 52/57.
Room to go round mines (03:20, by decision: reduce the forbidden zones so that room remains to go round mines; on
3-BL add a zone in the pocket on the right under the wall so that the bot flies on the left by the radiation): the bot goes round a mine in a circle of 330, a passage
of ~700 is needed. In all behemoth configs except «v1» the zone of 700 from the map edge was removed from the BL maps (the strips at the radiation 250 → 700);
in «behe train - G1» and «v2» also the passages in the 2-BL pocket under the upper wall and along the left — 700 (were ~620), on 3-BL a new
zone x 39..63, y 23..35 under the upper wall to the right of the point up to the pillar, except a circle of 1,000 around the behemoth's place. The old
corner zone of 2-BL (x 0..12, y 93..131) was cut at the edges, a strip x 7..12 is left of it. Copies before the edit —
`local/configs-backup-20261119/*.before-mines-20261120.json`.

The waiting points in the window (2026-11-20, by decision: set the waiting points through the config):
the «Zones» tab, the «Waiting point» mode (only for behemoth configs): a click sets the map's point in
`modules.behemoth.waitPoints`, the right button or «Clear» removes it (then the program's point, dashed); orange —
the behemoth's place, at the point — its distance to it.

Launched 2026-11-20 02:17 («behe train - G1» with `"trainStyle": "v2"`). Run the build on JDK 21:
the launcher without `JAVA_HOME` takes the system Java 17 and fails with `UnsupportedClassVersionError`.

Written into «behe train - G1» (grid 140, via `ConfigStore`): on 1-BL the old zone over the whole right corridor (17,700..21,000,
1,400..8,900) was **replaced** — both the behemoth's place and the waiting point fell into it, hence «No path… the config's forbidden zone
exists — going straight» in the logs at deaths; on 2-BL a new one was added to the former (the lower left corner); on 3-BL — a new one.
The waiting points now: 1-BL 194/77 (~1,900 from the behemoth), 2-BL 51/58 (the lower left corner of the pocket, ~1,950), 3-BL 26/23
(the former, ~2,570). The previous version of the config — `local/configs-backup-20261119/behe train - G1.before-zones-20261120.json`.

## While waiting for the behemoth — another config (2026-11-30, chosen)

Why: a pilot below level 24 goes to the behemoth only on the own BL (here 3-BL; on others level 24 is needed), between behemoths ~15 min it stands
idle; invokes are on the same 3-BL. Now in the pauses it can work by another config.

The setting `modules.behemoth.breakConfig` (the «Behemoth» tab, «While waiting for the behemoth — config»; empty — as before):
- the bot is on the behemoth config, the time of the nearest behemoth over all the config's maps is known (`BehemothModule.soonestDue`, the
  same timers as for choosing a map), it is 6 min or more away, there is no fight, box, or flight to the behemoth (`freeFor`), the bot is working
  (not dead, not repairing, not fleeing) — the named config is switched on (log «Behemoth in M:SS — working by config
  «…» while waiting»);
- back to the behemoth config: 4 min before the behemoth if that config's module is not fighting anyone, 2 min before — in any
  case (a minute for the flight over the map and a minute of margin); log «Behemoth in M:SS — back to config «…»»;
- the behemoth's time is unknown on at least one map — wait for it, as without the setting;
- the switch is the same as a live config change in the header, but without writing to the account settings: a new entry (reconnect,
  ship change) starts on the behemoth config; the behemoth timers in the file are not lost on a module change;
- another config change during the break (a daily one, by hand) — the break is over, the bot does not switch back;
- the named config did not switch on (no such one, with errors) — a log line about it and a new attempt in 15 min.

Done as a separate class `orbit.bot.run.BehemothBreaks` (ticks once a second in the bot loop beside `ConfigWatch`); the behemoth
and invoke modules did not change, only `soonestDue()` for reading was added to `BehemothModule`. Tests `BehemothBreaksTest`.

A config «Behemoth Invoke» (`local/configs`, not in git) — a copy of «Behemoth Avoid Trains v2» with
`breakConfig: "Blacklight Invoke 3-BL"`. Expected: with a 15-minute lap 8–10 min on invokes, ~5–6 invokes per hour on top.
- [ ] Check live: the switches in the log, the behemoth is not missed, invokes between them.
