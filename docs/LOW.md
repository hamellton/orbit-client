# LoW («Lord of War», group gate): how it works, how it is cleared, how bots do it, how we do it

Analysis of 2026-11-18 for the task of adding LoW to our bot. Sources: other bots' cores, plugin modules (bytecode read with
`javap`) and profiles, bot logs from 2026-08, 2026-10 (two bots), the client (`reference/decompiled/2026-11-04`), our
protocol (`reference/protocol/packets-2026-11-18.json`), and the web (official EN/DE/TR/ES forums, darkorbitwiki, public
sources of two other bots from 2020 and 2026). No code is copied, only facts.

## 0. Summary

- LoW is not a "ring" gate: nothing is built, there are no parts, keys or lives. A portal of type 34 always stands at x-3 of
  every company (1-3, 2-3 at the top left, 3-3 at the top right); map 200 "LoW", 21 000 × 13 100, its own copy (instance) per group.
- Entry only as a group of **3 or more**: the leader jumps first and opens the instance, the others must enter within **5 minutes**,
  otherwise the instance is cancelled and everybody is thrown out to x-1. The gate is "brought online" (`The LoW Gate has been brought online!`)
  once all group members have entered.
- Inside: walls (red rocks; NPCs fly over them, players do not), the start in the bottom left corner, a headquarters in the centre (HP
  regeneration out of combat: 2 500/s, after the relays 5 000 → 10 000 → 20 000/s), **4 relays**. A relay is charged with lasers only when there are no
  NPCs on the map; a charged relay calls the next wave and the next relay. After the 4th, the boss **Century Falcon** (12 M HP / 9 M shield,
  ~70 k damage) with an escort of Vagrants. When the boss dies: `You’ve completed the LoW Gate. Great job!`, everybody is thrown out to x-1.
- There is no way out except death or the boss. After death the ship respawns outside; a return is possible while the gate runs and you are in the group; if the
  whole group is dead there are 5 minutes to return. The pet's kamikaze has been forbidden by the rules since 2015. Warping a ship inside was removed in 2015.
- There is no final reward, only rewards for NPCs, ×3 of the usual; the "pot" is ≈ 35 400 uridium, 7 M experience, 26 400 honor for the whole gate; it is
  split among the participants (3 → ≈ 11 800 each). The boss gives 15 000 uridium, 3 M credits, 15 000 honor (in one bot's log they
  arrive as one line). A strong group clears it in 12–16 min by the logs; another bot's log shows ~10 min.
- The main trick of bots: helpers leave the group right after the instance starts, so the main account clears the gate alone and gets
  the whole pot (one bot has a `leaveGroupAndStay` setting; another bot's log shows a helper leaving the group right after "Instance found";
  the main account received all 15 000 uridium for the boss). By the game rules solo play is "not allowed", although it works technically.

## 1. About a third-party bot's settings seen on a screenshot

**No** page on the web contains the strings "Wait for all group members on entry", "Wait at relay", "Leave 3 Vagrants
alive", "Shoot same target as group leader", "2nd hangar", "Ship warp slot", "Complete gate solo (optimizations)": such an
interface is not indexed (a Discord client or a panel behind a login). Under the name DOPE there are two different bots: DOPE 2019–2020
(packet-based, C#, closed in 2020, the sources leaked; LoW is **not** there, gates α…κ, VoT, Kronos, Kuiper, QZ)
and DOPE Legacy / "DOPE v2" 2026 (cloud-based, €0.20/day; its site has no LoW, groups or hangars).
No source calls DOPE a "second version" of another bot. So the settings on the screenshot are read by the
mechanics of the gate, not by someone else's documentation (decoded in §5). **Request:** hover over every ⓘ icon next to those
settings and send the tooltips; they would give the exact wording.

## 2. Gate mechanics (confirmed facts)

### Entry, group, instance

| what | fact | source |
|---|---|---|
| map | id 200 "LoW", 21 000 × 13 100 | `maps.json`, a reference bot's star manager: `.addGG(200, "LoW").accessOnlyBy(34, "1-3", "2-3", "3-3")` |
| portal | `JumpgateCreateCommand.designId` 34 at x-3, permanent; no building, parts, energy, keys, rank | a reference bot, FAQ 2013/2015 |
| group | at least 3 (at most 8), the leader jumps first, the others within 5 minutes; fewer than three on the map → a ~5 min countdown and a throw-out to x-1 | redesign 04.02.2015 (board-en 99464), TR FAQ |
| queue | after a `JumpRequest` into portal 34 the server answers `PlayerQueueRegistrationCommand{gateId, positionInQueue}` (a repeat: `PlayerQueueAlreadyRegisteredCommand{gateId}`); a reference bot's log shows "Instance found - Beaming players to the instance ...", then a transfer to map 200 (like a map change: `ReloginCommand` + reconnect) | protocol, a reference bot's log 2026-10-24 |
| start | "The LoW Gate has been brought online!" when all participants have entered; before that the relays cannot be charged | a bot log, rules 2015 |
| left the group before the start | thrown out to x-1 | rules 2015 |
| left / kicked after the start | may keep playing, but cannot return after dying | rules 2015 |
| disconnected | the gate goes on, a return is possible while in the group | rules 2015 |
| death | respawn outside (no lives, unlike ABG); re-entry through the portal while the gate is active; the whole group dead: 5 minutes to return, otherwise the gate is lost | rules 2015 |
| exit | none: death or the boss. After the boss everybody is moved to x-1 | ES FAQ, Wikipedia, logs |
| stages | every player has a "raid gate stage" (`RaidGateGameStageModule{isInGate, gameStage}`, part of `GroupMemberInitializationCommand` and the member updates); the client colours a member's icon: same stage / other stage / not in a gate (`RaidGateConstants`); a handy sign of "everybody is inside on the same stage" (see §9: it is in fact the Hades stage, not LoW) | client |
| bans | the pet's kamikaze is forbidden; ship warp inside was removed (2015); solo is "not allowed" (2016, 2020), but there are no limits except "3 in the group"; the gate has no cooldown | board-en 2015/2016, board-de 2020 |

### Map, relays, headquarters

- The start is the bottom left corner; red rocks are walls for players (NPCs fly over them); radiation lies beyond the walls.
- The centre is a pirate HQ / healing station: HP is restored only out of combat, 2 500/s until the relays, 5 000 after the 1st,
  10 000 after the 3rd, 20 000 after the 4th. After all relays: "hangar functions: repair and ore trading" (TR/ES FAQ).
- The relays are 4 stations. In the client they are an `AssetCreateCommand` with `type` 31 (`ASSETTYPE_RELAY_STATION`, class `Relay`, picture
  `relay`); in a reference bot they are a `Relay extends MapNpc` without a name. **The ids are fixed: 100000101–100000104**; a reference plugin attacks them
  in the order **104 → 102 → 103 → 101** (its author's comment: "in spawn order"), the relay number = id − 100000100. A relay is selected
  like a ship: the client sends `ShipSelectRequest` with the asset id (`TryToSelectMapAssetCommand`), hits arrive as
  `AttackHitAssetCommand`. A relay can be charged only when there are no NPCs on the map (otherwise a warning); relay 1 calls no wave,
  relays 2–4 call NPCs around themselves. Charging takes a few seconds of laser fire (2014: 5–6 s), bots use a radius of 400.
- In-game messages: "Relay station activated" (3–4 per run), "The LoW Gate has been brought online!", "You’ve completed
  the LoW Gate. Great job!". In which packet they travel is **not recorded**; the first recording will show it.

### NPCs (current values are ×3 after 2015; darkorbitwiki ≈ 2023 = board-de 2020)

| NPC | count | HP | shield | experience | honor | credits | uridium | our number (`npcs.json`) |
|---|---|---|---|---|---|---|---|---|
| Vagrant | 14 (+ the boss's escort) | 80 000 | 80 000 | 9 000 | 12 | 45 000 | 24 | 42 / 67 |
| Marauder | 17–20 | 200 000 | 120 000 | 18 000 | 24 | 90 000 | 48 | 43 / 68 |
| Outcast | 17–18 | 300 000 | 160 000 | 27 000 | 36 | 150 000 | 72 | 44 / 69 |
| Corsair | 10 | 400 000 | 240 000 | 39 000 | 48 | 240 000 | 96 | 45 / 70 |
| Hooligan | 17 | 750 000 | 600 000 | 48 000 | 96 | 375 000 | 192 | 46 / 71 |
| Ravager | 17 | 900 000 | 600 000 | 54 000 | 192 | 480 000 | 384 | 47 / 72 |
| Convict | 16–17 | 1 200 000 | 600 000 | 480 000 | 300 | 660 000 | 450 | 48 / 73 |
| Century Falcon | 1 | 12 000 000 | 9 000 000 | 3 000 000 | 15 000 | 3 000 000 | 15 000 | 49 / 120 |

In-game names are `-=[ Vagrant ]=-` … `-=[ Century Falcon ]=-`. The waves go from weak to strong (Vagrant → Marauder →
Outcast → Corsair → Hooligan → Ravager → Convict, sometimes mixed); waves appear at the blue circles and when a relay is charged;
since 2015 each wave comes once (≈126 NPCs + the boss). NPCs shoot lasers and rockets, flee to a random point at ~10 % HP (they do not
respawn) and chase the player themselves (since 2014). Vagrants are faster than the player. In one bot's death logs a
weak account dies to Century Falcon and Vagrants, a strong one occasionally to Ravager/Convict/Corsair/Outcast.

### Century Falcon and its escort

- It appears after the 4th relay (top left by the DE FAQ, in the centre by the TR one); it always chases the player; it changes its target after
  a volley; rockets PLT, "Rocket Turbo and REP-5" (2014); **it regenerates HP and shield while nobody hits it**, so fire without pauses;
  at ~10 % HP it goes to a corner and heals back if the fight drags on.
- The escort is Vagrants: 20–30 on appearance, as many again at about 1/4 of the boss's HP; players believe (2018, 2022, PL/FR
  forums) that a new pack comes when the whole previous one is killed, so they **keep at least 3 Vagrants alive** and hit the boss.
  The staff never confirmed this; one plugin module leaves ≤ 4 in code, the third-party bot's screenshot setting says 3.
- The boss reward arrives whole; the "Falconer" achievement goes to those who were shooting when it died.

### Rewards and economy

- There is no final reward (all FAQs, staff 2020: "uridium per time, not per player"); the pot is ≈ 35 400 uridium / 7 M experience / 26 400 honor /
  35.4 M credits, split among the participants: 2 → 17 700, 3 → 11 800, 4 → 8 850 … 8 → 4 425 uridium each.
- Boxes drop only from the boss. Videos of 2024: "130k uri/h at 15-minute LoW gate", "100k uri/hour LoW gates".
- Missions: level 21 "Contact Request" (200 Vagrants on LoW), "And Carry On" (50 Outcasts + 10 Hooligans + 3 Century Falcons);
  the chain "Nightmares Unbound" (no. 45, 46, 48, 50: 40 M damage to Falcon, 74).

## 3. How people clear it

- Three players: two shoot, one tanks (SAB + ring/Spectrum) or they take turns healing at the HQ; on the boss at least one always
  shoots so that it does not regenerate; the tank leads the boss away, the others kill Vagrants, leaving 3; "SAB while the boss has
  a shield, then x4". Weak players use Citadel, Aegis healers; fast damage is Cyborg/Venom; Diamond against the boss's volleys.
- Vagrants chase and flee: hit them with "aggressive chase", but not farther than 1 000–1 500 from the group (a bot's
  `maxDistanceToChase`).
- Guides mention no mines; EMP/ISH/the Orcus ability appear only as "life savers" in bots on the boss.
- Changing ship inside: warp inside was removed (2015); on x-1 after the gate warp and hangar change are available. Where the third-party bot's "2nd
  hangar"/"Ship warp slot" come from: see §5.

## 4. How bots do it

### 4.1 A reference plugin's `LowGate` (a simple galaxy gate module, `gateId` 200; a common profile `LoW.json`)

- Map 200, entry from x-3; a relay = an NPC without a name with an id from `RELAY_IDS` = [100000104, 100000102, 100000103, 100000101]
  (attack order), status "Attacking Relay %d", relay radius 400; **relays are hit only when there are no NPCs**
  (`shouldKillNpc`: a relay with living NPCs → NO).
- NPCs by default 540 + AGGRESSIVE_FOLLOW; Vagrant 540 / priority 100; Century Falcon 580 / 50 / NO_CIRCLE. Gate
  flags: no jumps, no centre, no "far targets", "safe refresh" off, kamikaze "never".
- The boss state goes NONE → ARRIVED (Falcon appeared) → DESTROYED → `forceRefresh` (re-entry). Statuses "Boss has arrived!",
  "Boss destroyed!". It does not leave Vagrants, does not wait for the group, has no mines and no hangars.
- The common profile: NPCs on map 200 are Convict 590 (priority −95, first, STICK_TO_TARGET, RSB), Outcast/Ravager/Corsair/
  Hooligan/Marauder 540 (AGGRESSIVE_FOLLOW, STICK_TO_TARGET), Century Falcon 580 (priority 50, RSB, HP Link, ability,
  items), Vagrant 540 (priority 100, last), "! SHIP TYPE 9999 NOT DEFINED !" 540, an unknown ship type on
  map 200 (probably the relay as a ship entity; check with a recording). GROUP: accept invitations, whitelist / invite
  the tag "LOW", open invitations. Repair 25–65 %, endless deaths, respawn at the base, wait 90 s. A `RefreshGateComplete{low: true}`
  message makes the bot re-enter after "completed".

### 4.2 A plugin's separate LoW module (configured in the same profile)

Settings: `REPAIR {min 0.5, max 0.9}`, `ATTACK_CONFIG/REPAIR_CONFIG/ROAM_CONFIG`, `WAIT_FOR_ALL_MEMBERS` (yes in the profile),
`FALCON_LIFE_SAVER {USE_EMP_AT, USE_ISH_AT, USE_ORCUS_ABILITY_AT}` (HP fractions, 0 = off in the profile). Logic per tick:
1. Not on map 200 → TRAVELING: pet off, the roam configuration, a map module goes to map 200 (through portal 34 itself).
2. Only `MapNpc` (relays) are left on the map and `WAIT_FOR_ALL_MEMBERS` is set, and not every group member has `mapId == 200` →
   WAITING_FOR_MEMBERS: the repair configuration, the relays are **not touched** (it stands).
3. Repair with hysteresis (HP < min → repairs up to max) → REPAIRING: does nothing (stands).
4. Only relays → ATTACKING_RELAY: the target is the NPC nearest to the point **(12 000, 6 000)**, circle 450, shoot.
5. Otherwise ATTACKING: the target = the minimum of (distance + 100 if not the current one, − 400 if Century Falcon); **with Falcon alive and
   ≤ 4 Vagrants on the map Vagrants are not chosen** (the escort is left); configuration: a target farther than 2 000 → roam, otherwise combat;
   circling by the NPC's radius; on Falcon a "life saver": HP below the threshold → the Orcus ability (`ability_orcus_assimilate`, once per
   1 s), ISH (`equipment_extra_cpu_ish-01`), EMP (`ammunition_specialammo_emp-01`), special items once per 3 s.
Group: waits by `GroupMember.mapId`, does not copy the leader's targets, does not wait for a relay "by number".

### 4.3 Another bot (module `LoW`, section `LOW`; in the logs, a group of three accounts)

`LOW {followEscapingNpc true, lockDiff 50, maxDistanceToChase 1000 (1500 by default), waitAllMembers false, followMode
false, leaveGroupAndStay false, reloginAfterLowGate false, infectShip false, useIsh (yes in one profile, 40 %), useEmp false (45 %),
useOrcusAssimilate true}`. Its site: "LoW with chase distance, follow mode and leave-group for more uridium". NPCs of the LoW map:
all 540, UCB-100, Moth, "Ignore Attacked", "Aggressive Follow", RSB (Hooligan: RCB), "Ignore Boxes"; Vagrant priority
100, the rest 2, Century Falcon −1000 (first) + HP Link, Energy Leech, EMP, ISH, Pet Locator, ability; Convict:
ability. The pet's HP Link from 70 %. Working map 7 (2-3), configuration 1, formation Wheel everywhere.
Group (`INIVITATION`): the leader is set by name (the others have `accept` + `setLeader`), the others invite each other
(`invite true`, `acceptAny` on one of them), `openInvite`. There is a profile "LoW Noob Acc": a weak account that is carried through
for rewards (in the 2026-10 log it dies to Falcon/Vagrants 2–5 times an hour).
Log of 2026-08-17 (73 runs over several days): 2-3 → `jump iniate 7 200` → after 3 min "brought online" → after
12–15 min "completed" + 3 420 000 experience, 20 315 honor, 3 000 000 credits, 15 000 uridium → thrown out to 2-1 → re-entry →
a jump CPU straight to map 200 ("CPU jump completed", see 4.3.1) (the whole cycle ≈ 15–17 min). Entries without "online" last exactly
5.5 min and end with a throw-out: the participants did not gather within 5 minutes.

### 4.3.1 How that bot clears LoW (by its in-game logs, August and 2.11.2026)

Its `ingameLogs_*` (rewards and game texts), `deaths_*` and the profile `MAP - Low.json`.

- **Entry by a jump CPU straight to map 200** (`GENERAL.useJumpCpu true`, in the log `jump iniate 7 200`): after
  "completed" it is thrown out to x-1, after ~30 s "CPU jump completed. Map switched.", after another ~25 s the rewards for
  LoW NPCs arrive (45 000 / 90 000 credits): it is already on map 200 and does not fly to the portal at x-3. "brought online" comes 2 min
  (median, August) or 40 s (November) after the jump; NPCs are hit even before this text.
- **The run.** August: "online" → "completed" median 12–14 min, a cycle of 15–18 min, 50–80 runs a day; per run
  ~16–17 Convicts, ~17 Hooligans, ~17 Outcasts, 15–20 Ravagers, 20–28 Marauders, 5–10 Corsairs and few Vagrants. The pot is not split:
  the boss gives 3 000 000 credits and 15 000 uridium whole, NPCs the table sums, ~35k uridium per run. 2.11: a run of 6 min,
  a cycle of 7 min, 178 runs in 36 h, but all sums ≈ 1/3 (boss 1 056 077 credits and 5 146 uridium, NPCs 128 165 / 66 uridium): they went
  as a group of three, rewards were split, but each of the three got a share (~73k uridium/h net per account).
- **The end of a run = the death of Century Falcon**: "You’ve completed the LoW Gate" and the boss reward arrive within the same second.
- **NPCs.** All 540, UCB-100, RSB (Hooligan: RCB), formation Moth, "Ignore Attacked", "Aggressive Follow", "Ignore Boxes",
  Outcast/Ravager/Convict/Hooligan: "Don't let to corner". Priority: Century Falcon −1000 (first, as soon as seen),
  all the others 2, **Vagrant 100: last** (it does not leave exactly 3 Vagrants, it just hits the escort at the very end);
  relays are in the NPC list as "Relay 101…104|LoW", priority 0, radius 500, MCB-25.
- **The boss.** UCB-100 + RSB, the ship's ability, the pet's HP Link from 70 %, Energy Leech, Pet Locator; EMP and ISH are ticked in the NPC
  row but switched off in the `LOW` section (`useIsh/useEmp false`), Orcus assimilate is on. DMG/HP/CD boosters.
- **Expenses.** Crafting with uridium: RSB-75 at 150 000 for 28 000 uridium and Seprom at 50 000 for 70 000 (`CRAFT`, when fewer than 5 000),
  the leech for credits (`craftLeechCredits`: −1 000 000 credits → "1 Energy leech" every ~2 runs). Over 26 h / 78 runs
  274 000 uridium (~3.5k per run, ~10k/h) against an income of 2.7 M.
- **Deaths** are rare: 1 in 26 h (24.08), 2 in 14 h (21.08); the killers are Century Falcon, occasionally Convict/Ravager/Outcast/Vagrant.
- Group (`INIVITATION`): invites the two other participants by name, accepts anyone, `waitAllMembers false`.

### 4.4 How it runs in a reference bot (log 2026-10-24)

"Invite from <leader>" → (the helper "<id> left the group", is invited again: "No player exists with this name")
→ "Instance found - Beaming players to the instance ..." → after ~1 min the first rewards → "Relay station activated"
14:33, 14:35 → "completed" 14:36 (≈ 4.5 min from the instance!) → re-entry → "Invite from" again → "This player is already
in a group" … A run every ~10 min; the helper leaves the group right after the instance starts.

### 4.5 Others

Another bot of 2026 (C#, sources): a full set of group packets (`InvitationCreationRequest`, `GroupMemberUpdateCommand`,
`TargetModule`, `RaidGateGameStageModule`), hangar change through the site `changeHangar&hangarId=`, no LoW module.
The 2020 bot: a group "Assist" (help a member with their NPC, priority 50), hangars "Default / 5-3 collector / 5-2 seller".
A follower plugin: go after the leader, copy the formation, jump after them, help to hit. Another bot claims LoW.

## 5. The third-party bot's screenshot settings: what they mean by the mechanics and how we do them

| setting | mechanics | who has it | how we do it |
|---|---|---|---|
| Wait for all group members on entry | the gate goes online when all have entered; before that the relays must not be charged | a plugin module's `WAIT_FOR_ALL_MEMBERS`, another bot's `waitAllMembers` | wait at relay 1 until every member has `mapId == 200` / `isInGate`, then "brought online" |
| Wait at relay (Relay 1…4) | before charging relay N, stop: gather the group, heal at the HQ (regeneration grows with every relay), let the weak catch up | none in the reference bots | a "wait at relay N" setting: stand at the relay (circle 450) until the members are near (≤ 1 500) and HP ≥ the threshold |
| Leave 3 Vagrants alive | with Falcon alive do not finish the last N Vagrants, otherwise a new pack comes | a plugin module (hard ≤ 4) | the number N in the config (3), the condition is Falcon on the map |
| Always chase | NPCs flee at 10 % and chase on their own; chase always, not only within a radius | a bot's `followEscapingNpc` + `maxDistanceToChase`, a reference plugin's AGGRESSIVE_FOLLOW | our `AGGRESSIVE_FOLLOW` + a limit of distance from the group/HQ |
| Shoot same target as group leader | focused fire: followers hit the leader's target (the group packets carry a `TargetModule{name, health, shipType}` for each member's target, **without an id**) | a follower plugin's "help to hit", the 2020 bot's "Assist" | the follower looks among visible NPCs for one of the same name with the same HP/shield (± 1 %) as the leader's target; otherwise its own target |
| Use mines (type) | mines against the pack of Vagrants around the boss / at the relays (a bot's FOLLOW `useDDM01`, `typeOfMine`) | one bot (in follow) | `useItem` of mines (`mine_…`) from the slot bar when ≥ K NPCs are near and the mine is not on cooldown; player guides mention no mines, so the benefit is in doubt |
| 2nd hangar | the ship/equipment for LoW in another hangar (as a reference plugin's `switchShip: ship_for_gate / ship_for_build`): switch before the gate and back after | a reference plugin, a follower plugin, the 2020 bot, a 2026 bot (hangar change on the site) | we have no hangar change yet (`HangarShipActivateShipRequest{shipId}` exists in the protocol); **a guess**, the ⓘ tooltips are needed |
| Ship warp slot (0…) | ship warp on the map (the `ship_warp` window: `ShipWarpWindowCommand{ships[] {shipId, hangarId, hangarName, mapId, uridiumPrice, voucherPrice}}` → `ShipWarpRequest{shipId}`, 200 uridium or 1 voucher, a 10 s countdown, broken by moving/attacking); a "slot" is more likely the ship's number in this list | none | warp to x-1/x-3 to the gate ship, not inside (inside is forbidden); **a guess** |
| Complete gate solo (optimizations) | helpers leave the group (or fly away) after "online", the main account finishes alone and gets the whole pot; "optimizations" are probably not waiting for members, not sharing targets, not spending time at the relays | one bot's `leaveGroupAndStay`, visible in bot logs | an account role: "main" / "helper: enter, wait for online, leave the group and wait at x-1 for the next entry" |

## 6. What we already have and what is missing

We have: map 200 in `maps.json`; the NPC numbers; `AssetCreateCommand`/`AssetRemoveCommand` → `WorldSnapshot.Asset(id, type,
x, y…)` (type 31 = relay); the group: `GroupInitializationCommand`/`GroupMemberUpdateCommand`/`LeaderChangeCommand` →
`WorldSnapshot.Group(id, leaderId, members[Member{id, name, mapId, x, y, health, targetName, targetHealth…}])`;
the group rules `BotConfig.GroupRules` and `GroupWatch` (accept/invite/leave/kick/hand over leadership, as a reference bot does);
target selection `ShipSelectRequest` (`Actions.select`), fire `AttackLaserRequest`, items `Actions.useItem`; `GateModule`
with gate combat as in a reference plugin, `Attacker.gateStyle`, life saving/repair `Safety`; re-entry; the portal model.

Missing (in the order of work):
1. **A recording** of one entry with the sniffer and the official client (3 accounts are needed): the queue packets
   (`PlayerQueueRegistrationCommand`), the transfer to the instance, the relays (asset 31 + a ship entity? id 100000101–104?), relay
   charging (is there progress in the packets), the system texts "brought online"/"Relay station activated"/"completed", the throw-out to
   x-1 after the boss, what arrives on death and return. Without a recording the module is written blind.
2. `World`: the relay as a target (asset of type 31 → `Relay(id, x, y)` in the snapshot; selected through `ShipSelectRequest` with the asset id,
   hits `AttackHitAssetCommand`); a member's `RaidGateGameStageModule` (`isInGate`, `gameStage`) in `Member`;
   `PlayerQueue…` in the hero's state ("in the instance queue").
3. `GateCatalog`: the gate `low` (map 200, portal 34 at x-3, no building, NPCs with radii from the profiles: all 540, Falcon 580
   NO_CIRCLE, Convict 590).
4. The module `LoWModule` (separate, like `EternalGate`), config `modules.low`:
   - the account role: `leader` / `member` / `helper` (a helper leaves after online);
   - gathering: the leader waits at the portal at x-3 for everybody in the group list (online, at x-3, in the group) and jumps first; followers jump
     on seeing `mapId == 200` (or `isInGate`) on the leader, within 5 minutes at the latest; if nobody gathered within `gatherTimeout`,
     postpone the attempt;
   - inside: `waitForAll` (do not charge relay 1 until everybody is inside / "online"), `waitAtRelay` N, the NPCs from the table, the relays in
     the reference plugin's order (104, 102, 103, 101) only when there are no NPCs, radius 400; `leaveVagrants` 3 with Falcon alive;
     `chase` (chase, a limit from the group); `followLeaderTarget`; Falcon: NO_CIRCLE, `lifeSaver` (EMP/ISH/Orcus by HP),
     the pet's HP Link; repair: a circle at the target / a retreat to the HQ (centre, regeneration); mines optionally;
   - after "completed" (or a throw-out): from x-1 to x-3 (on our own or by a jump CPU, as another bot does), gather again; death:
     respawn, back into the portal while the gate is active and we are in the group; "whole group dead": return within 5 minutes;
   - statistics: runs, uridium per run, run time (like `HourlyReport`).
5. Accounts for LoW: in `AccountSettings` a group of accounts ("LoW group": who is the leader, who are the helpers); the manager starts
   them together; helpers need only minimal equipment, they just enter (an example is the profile "LoW Noob Acc" of another bot); the main account
   must pull the boss alone (12 M HP + the escort, ~15 min with a strong ship). Each has its own proxy (as now).

## 7. Open questions

1. The ⓘ tooltips of the third-party bot's settings (especially "2nd hangar", "Ship warp slot", "Complete gate solo"): screenshots.
2. How many accounts will go into LoW and which: one strong and two weak "for entry" (the scheme seen in bot logs) or three equal?
3. The reward scheme: split fairly among three, or the helpers leave the group after "online" (by the game rules solo is "not
   allowed"; bots have worked this way for months)?
4. Can a run be recorded with the sniffer by three own accounts on another server, or only on GE1?

## 8. How it is done here (2026-11-18, the first version, without live checks)

The decision: exactly as a reference bot does, but leave 3 Vagrants; three accounts invite each other, there is always
one leader; the leader clears the gate alone and the group leaves after entering; once the gate is cleared the whole group goes into LoW again.

**The module `LoW (group gates)`** (`BotConfig.Module.LOW`, `orbit.bot.mod.LowModule`, the tab "LoW" in the config window,
settings `modules.low`). The same config is set on all accounts of the group; the role is decided by the name: `leader` is the leader, the others
from `members` are helpers (modes `solo`/`anchor`) or participants (`together`).

- **Gathering.** The leader flies to x-3 of its company, stands by the portal of type 34 (not on it), invites the participants (`GroupWatch`
  with the module's rules: accept only its own, invite, leadership to the leader), waits until the group has at least `minGroup` (3)
  members and all from the list are at x-3 within 2 500 of the portal, but no longer than `gatherMinutes` (10); then jumps first. The helpers, by the
  board (`LowBoard`, shared within the program, by the leader's name), come to x-3, accept invitations, stand by the portal and jump
  when the leader's group packets show map 200 / `isInGate` (or the board says "entered"), no later than 4 minutes after the leader.
- **In the gate** (`pick`): NPCs by priority and distance (the target is held while we fire at it and it is in reach);
  the relays (`World.RELAY_NAME`, an asset of type 31 as a ship target, radius 400) only when there are no NPCs, in the reference plugin's order
  104 → 102 → 103 → 101 (unknown ids: the nearest to the point 12 000/6 000 used by a plugin module); with `waitForAll` the relays are not touched until
  the text "brought online" arrives or all group members are on map 200; `waitAtRelay` N: before charging relay N
  wait for the members within 1 500 of it (no longer than 90 s). With Century Falcon alive the rule of that plugin module applies: the nearest target (the current one
  is 100 closer, Falcon 400 closer), **Vagrants are not touched when `leaveVagrants` (3) or fewer of them are left**. Falcon
  without circling, 580, the pet's HP Link, a life saver `lifeSaver` (EMP/ISH by HP thresholds, the ship's ability).
  `chaseMax` (1 500): a target that has fled farther than this is dropped for a nearer one. `followLeaderTarget`: a member hits the leader's
  target (by the name and HP from `TargetModule`; the server sends no id). Mines `mines` are optional, when ≥ `minNpcs` NPCs are near.
  Between waves boxes within `boxRadius`, otherwise we stand. Repair: a circle at the target at 2 000 (as in the gates).
- **Gate start and helpers.** The text "The LoW Gate has been brought online!" (or everybody in the group inside): the leader writes STARTED to the
  board. After 10 s a helper in `solo` leaves the group, then (`helpersExit = exit`) stops shooting and stands by the
  NPCs until it is destroyed (there is no exit from the gates and the game cannot be left there), respawns at the base and asks for "rest"
  (`BotModule.restRequest`: out of the game until the leader's GATHER phase, no longer than `restMinutes`); `anchor` is the same without leaving
  the group (one who left the game stays in the group, so the leader can return after dying); `helpersExit = stay` stays
  and hits its own NPCs. `together`: all fight in the group and return after dying while the gate is active.
- **The end.** "You’ve completed the LoW Gate. Great job!" (or a transfer alive to x-1): the run is counted (log "LoW: gate
  cleared in N min, +U uridium"), the board goes DONE, the helpers wake up on GATHER, the leader gathers the group again. The leader's death:
  while the gate is active (40 min) and the group exists, back into the portal, otherwise a new gathering.
- **World:** `WorldSnapshot.Low` (the queue `PlayerQueueRegistrationCommand`, the online/relay/completed texts),
  `Member.inGate/gameStage` (`RaidGateGameStageModule`), the relay as an NPC target without HP. `GateCatalog`: the gate `low` (map 200,
  portal 34, NPC radii, `LOW_RELAY_ORDER`).

**Not checked live** (a sniffer recording of one entry is needed, §6): whether the gate texts arrive as `0|A|STD|…`; whether the relay is an asset 31
with id 100000101–104 and is hit by `ShipSelectRequest`/`AttackLaserRequest` by the asset id (or also arrives as a ship);
the instance queue and the transfer; whether one who left the game stays in the group; whether a group of one dissolves; whether the pot is split.
The other settings of the third-party bot ("2nd hangar", "Ship warp slot") are not done; the ⓘ tooltips are awaited.

## 9. Cross-check with 2024–2026 sources (2026-11-18): what we know and what we do not

Only 2024–2026 material is relied on. Sources:
- the live client strings file `https://www.darkorbit.com/spacemap/templates/en/flashres.xml` (Last-Modified 18.11.2026): the
  exact game texts;
- darkorbitwiki `https://darkorbitwiki.com/galaxy-gates/low/` (edited 21.09.2024);
- videos and the author's replies in the comments (a video guide author): `P5T1IVc2ja0` (27.03.2025, 100k uridium/h), `81GULfMt5g4` (05.06.2025,
  32k uridium in 32 min with weak equipment), `ZgXP7DQ4FKo` (17.07.2025, under 10 min), `mMOhajvRBBo` (23.10.2025),
  `38BrZ6ytoaM` (05.08.2026, 15 min ≈ 130k uridium/h); another video `3BaolGsHNRI` (20.02.2024);
- forums: board-de "Offensichtliches BOT-Using" (01.2026), "100 quest" (09.2025), board-en "LoW gate bug with IgniDrive
  weapon" (07.2026), board-tr "low kapısı" (02.2024), a board-fr guide (01.2026, excerpts only);
- the history of a reference plugin's `LowGate.java` (03–07.2026, several pull requests);
- bot in-game logs: one bot 08.2026 and 10.2026, another 24.10.2026.
Official syncs and patches of 2024–2026 (board-de, board-en, Unity, Steam GE5) say nothing about LoW: the gate has not changed.

### What we know (confirmed 2024–2026)

**Entry and start**
- A group of three or more is needed. The leader jumps first and opens the instance, the others have 5 minutes, otherwise it is cancelled and everybody is thrown out to x-1
  (wiki 2024). The countdown in TR 2024 starts at 294 seconds.
- The gate goes online when three are inside at the same time: the timer at the top stops (video author, 2025–2026). The others
  do not need to stay: "They also don't need to stay in the gate".
- There is no cooldown or limit on entries: runs go back to back (the video author, bot logs, a "bot clan 24/7" on DE2 in 01.2026).
- Client texts (verbatim): "You must be part of a group to jump to this map.", "Your group is the wrong size (Min.:
  %MINSIZE%, Max.: %MAXSIZE%).", "No instance found - Creating instance for group leader ...", "Instance found - Beaming
  players to the instance ...", "Group leader must create an instance before you can jump to the map.", "Maximum number
  of instances reached - Please try again soon.", "You're missing %MISSINGMEMBERCOUNT% members for this Gate group. You
  have %WAITINGTIME% seconds until the mission is cancelled!", "You did not reach this Gate's required group size in
  time!", "Not enough players on the map - All players will be returned and the instance canceled.", "The LoW Gate has
  been brought online!".

**Inside**
- 4 relays. A relay is charged with lasers only when there are no NPCs on the map; after charging the next one appears and a wave; after the 4th,
  Century Falcon (wiki 2024). Texts: "You need to boot up the LoW Gate before the relay stations can be brought online!",
  "The relay stations can't be brought online while pirates are on the map!", "Relay station activated", "Relay station
  deactivated" (the charge can be lost), "Incoming pirates".
- The relay order is id 100000104, 102, 103, 101 ("in specific spawn order", a reference plugin 2026).
- Waves stand at the blue circles on the map and appear when you fly up to them, and when a relay is charged. The wave to the right of the station in the
  centre switches on if you approach the station from the right; approaching from the left is safe (video author 2025).
- The repair zone in the centre (the pirate HQ) switches on after the first relay and gets stronger with each next one: "Pirate HQ
  activated", "Reactivating it triggered the HQ repair zone. Fly into the zone and repair your ships."
- NPCs (wiki 2024): Vagrant 14 pcs 80k/80k, Marauder 17 pcs 200k/120k, Outcast 18 pcs 300k/160k, Corsair 10 pcs
  400k/240k, Hooligan 17 pcs 750k/600k, Ravager 17 pcs 900k/600k, Convict 16 pcs 1.2M/600k, Century Falcon 12M/9M,
  15 000 uridium. There have been no new NPCs since 2024.

**The boss and Vagrants**
- "Century Falcon sighted", "Century Falcon called reinforcements".
- Video author 2025: "Vagrants always spawn in waves of 3. Century Falcon will spawn all waves of Vagrants if less than one
  wave is alive. This means you need to keep at least 3 Vagrants alive. But it is best to keep exactly 3 alive". The same
  in the 01.2026 guide: do not kill them all at once, otherwise a new wave comes.
- Damage: Falcon about 20k, a Vagrant about 6k each per volley; solo you need to withstand 40–50k damage (video author 2025–2026).
- Falcon heals back when nobody fights it (video author 2025). At ~10 % it may go to a corner and heal if the fight drags on
  (guide 01.2026, an excerpt only).
- Ship advice (video author): the Venom or Cyborg ability to leave combat and heal; formation Crab, tank with the shield; Moth, Drill with good
  penetration modules; Odysseus lasers are better than Asmodeus; about 30k x4 ammunition and 30k Seprom
  per run; the leech and ammunition above x4 do not pay off; Orcus is not recommended.

**Reward and the scheme with alts**
- There is no final reward, NPC kills are paid (wiki 2024). The reward goes to those who shoot: the video author sends two
  alts to die in the radiation "so they don't steal any alien rewards". The alts' level does not matter ("level 5 or something").
- After the gate goes online everybody can be removed from the group and the leader finishes alone (video author 2025–2026).
- **Dying in the radiation is possible**: the video author does this with alts (confirmed in live play 2026-11-18).
- Time and income: 10–13 min from "online" to "completed" (bot logs 10.2026), 15 min ≈ 130k uridium/h, 17 min on GE2, under
  10 min only for show, the ammunition would not last.
- The end: "You've completed the LoW Gate. Great job!", "Mission completed". Failure: "Mission failed - Get some better gear
  and try again!".

**Death and the group**
- Died while the group is still inside: you can return while you are in the group; all died: 5 minutes to return, then the gate is lost
  (wiki 2024). The client adds a condition: "Your ship was destroyed - If three or more group members are still on the map,
  you can jump back to it."
- Left the group before the gate went online: sent home: "You have been sent back to your home map because you left your group before
  the Gate was brought online!"
- Warp and kamikaze: "Warp not allowed on this map.", "Kamikaze Detonator may not be used in this map.": general strings,
  the server decides per map; a reference bot of 2026 does not use kamikaze in LoW.
- The raid gate stage icon in the group window is the **Hades** stage ("You and this player are at the same Hades Gate stage"),
  not related to LoW.
- No bans for LoW were found in 2024–2026. On DE2 players complain about a bot clan in LoW 24/7 (01.2026), the admin's answer: to support.
  A viewer of the video author (2026): several accounts from one IP may get banned.
- A bug of 07.2026: the IgniDrive weapon in LoW summons a motionless Santa Bot NPC and causes disconnects.

### What was fixed in the module after the cross-check

- A member's raid gate stage was removed from the logic: "inside" is by map 200 only.
- Return after death: only while someone else of the group is on map 200 and there was no "Mission failed", for no longer than 3 minutes.
- The texts are read: boss appearance, reinforcements, failure, instance cancellation (`WorldSnapshot.Low`).
- The boss is remembered: if it disappears from view, the ship flies to where it saw it, rather than standing and finishing Vagrants
  (a reference plugin dropped its own Vagrant rule on 13.04.2026 because it got stuck).
- **Helpers die in the radiation** (`helpersExit = radiation`, the default): the nearest point inside a radiation zone from the
  server, 400 deep; to the edge by the navigator, the last 2 000 by a direct click (the navigator does not enter radiation). If no radiation
  zones are seen: death at an NPC without shooting (`npc`); `stay`: stay and fight.

### What we do not know (check with a sniffer recording of one entry)

1. Is there a separate queue for LoW (`PlayerQueueRegistrationCommand`) or only the "Instance found" texts.
2. Does relay 1 call a wave (2024–2026 say nothing; old TR sources: "except the first").
3. Can one leave the game inside the gate and what happens on re-entry.
4. Does one who left the game stay in the group: the "anchor" mode depends on it. By the client string "three or more group
   members are still on the map" it is most likely useless: a return after death is possible only with three on the map.
5. Where the radiation zones in LoW are: do they arrive as server zones (`MapAddPOICommand`, type 8) or is the radiation only beyond the edge of the
   map; this decides whether a helper finds radiation; otherwise it dies at an NPC.
6. How the relay arrives in the packets: an asset of type 31 with id 100000101–104 and whether selection by the asset id hits it.
7. Do the gate texts arrive as `0|A|STD|…` or in another packet (`MessageLocalizedCommand` etc.).
8. How long exactly the server waits (`%WAITINGTIME%`, 294 s by TR 2024) and the group maximum (`%MAXSIZE%`, 8 by old
   sources).
9. The speed of HQ repair per relay (no figures anywhere).
10. Is the reward split if a helper stays in the group but does not shoot (by the video author and the wiki, shooters are paid).
11. The third-party bot's settings "2nd hangar", "Ship warp slot", "Complete gate solo (optimizations)": nowhere on the web; the ⓘ
    tooltips from the screenshot are awaited.

## 10. Live check plan (decided 2026-11-18: check later, the whole of LoW and every function)

Scheme: the main account is the leader, two new accounts ("alts", level does not matter) are the helpers. All three on one server and in
one company, each with its own proxy, one config with the module "LoW" (leader: the main account's nickname, members: the alts' nicknames,
mode "the leader clears alone", helpers "die in the radiation").

**Preparation**
- [ ] Create two accounts on the site (by hand), the same company as the main one.
- [ ] Bring the alts to x-3 (check whether the game lets a low level into x-3; if not, which level is needed).
- [ ] Add the alts to the manager, each with its own proxy, `verify()` passes.
- [ ] The main account pulls the boss alone: Venom/Cyborg or similar, Crab, x4 ~30k, Seprom ~30k, a repair bot (as the video author does).

**Step 0. A sniffer recording of one entry** (the official client or the bot in observer mode): the answers to "What we do not know" (§9):
- [ ] the instance queue: does `PlayerQueueRegistrationCommand` arrive, what arrives on "Instance found";
- [ ] gate texts: `0|A|STD|…` or another packet; all the strings of §9 ("brought online", "Relay station activated",
      "Century Falcon sighted", "called reinforcements", "completed", "Mission failed", instance cancellation);
- [ ] relays: an asset of type 31, id 100000101–104, the order of appearance, whether selection by the asset id and `AttackLaserRequest` hit it,
      whether there is charge progress in the packets, when "Relay station deactivated" comes;
- [ ] whether relay 1 calls a wave; where the waves are at the blue circles;
- [ ] radiation zones in LoW: do `MapAddPOICommand` of type 8 arrive, where is the border;
- [ ] the transfer to x-1 after the boss (`ReloginCommand`?), what is seen on death and return;
- [ ] `%WAITINGTIME%` and the group maximum (the texts on entry).

**Step 1. Gathering and entry**
- [ ] The leader flies to x-3, stands by the portal of type 34, not on it.
- [ ] Invitations: the leader invites the alts, the alts accept only their own; leadership stays with the main account.
- [ ] The leader does not jump while the group has fewer than three or someone is not at the portal; after `gatherMinutes` it jumps if three are there.
- [ ] The leader jumps first; the alts jump on seeing it on map 200; all three are inside within 5 minutes.
- [ ] Queue: the bot does not press jump again while in the queue.
- [ ] Instance cancellation (one alt was late): the leader sees the cancellation and gathers the group again.

**Step 2. Start and helpers**
- [ ] "brought online" is read; before it relay 1 is not touched (`waitForAll`).
- [ ] After 10 s the alts leave the group (mode "the leader alone"), fly into the radiation (to the edge by the navigator, then a direct click),
      and die; if no radiation is seen they die at an NPC without shooting.
- [ ] The alts respawn at the base and leave the game ("rest"), the leader goes on alone; the gate is not cancelled.
- [ ] The alts get no NPC rewards (the alts' journal).

**Step 3. The leader's run**
- [ ] Waves: targets by priority and distance, the target is held; fleeing ones are chased no farther than `chaseMax`.
- [ ] Relays: only without NPCs, in the order 4, 2, 3, 1, radius 400; status "charging relay N", count "relay N/4".
- [ ] `waitAtRelay` (if on): waits for members at relay N, no longer than 90 s.
- [ ] Repair: a circle at the target at 2 000; the repair zone in the centre after the relays.
- [ ] Boxes between waves within `boxRadius`.
- [ ] The boss: Century Falcon without circling, the pet's HP Link, the ability, EMP/ISH by thresholds (if on).
- [ ] **3 Vagrants:** the fourth and further are finished, the last three are not touched; no new pack arrives (the "reinforcements"
      counter in the status does not grow after that).
- [ ] The boss left view: the ship flies to where it saw it, rather than standing and finishing Vagrants.
- [ ] Mines (if on): placed when ≥ `minNpcs` NPCs are near.
- [ ] The run time and uridium per run in the journal ("LoW: gate cleared in N min, +U uridium"), compare with 10–15 min.

**Step 4. The end and the next round**
- [ ] "completed" is read, the leader is moved to x-1, the board goes DONE → GATHER.
- [ ] The leader flies to x-3 (on its own or by CPU), the alts log in by themselves and fly to the portal.
- [ ] Several rounds in a row without intervention; the "stop" button stops everybody gracefully.

**Step 5. Errors and edge cases**
- [ ] The leader's death inside: return only if someone is still on the map; otherwise a new gathering after 3 min.
- [ ] "Mission failed": the gate is failed, a new gathering.
- [ ] An alt did not log in (proxy, captcha): the leader waits, writes to the journal, does not jump with two.
- [ ] A connection drop of the leader inside the gate.
- [ ] The modes "anchor" and "all together" are checked separately; "anchor" is most likely useless (client: a return needs three on the map).
- [ ] `helpersExit = stay` and `npc`.

**Risks:** several own accounts in one group from one place are multi-accounting and "solo", punishable by the game rules
(TR 2020); no bans for LoW were found in 2024–2026. A separate proxy for each account is mandatory.

## 11. Simplification: helpers as the leader's "keys" (decided 2026-11-18; done 2026-11-18, without live checks)

Now all three accounts get the same config, the nicknames are typed in by hand, each account is started on its own. This
is replaced as follows: the operator starts only the leader, and the leader brings the helpers up by itself.

**How the operator sees it**
- In the leader's LoW config there is "Accounts for entry": checkboxes over the list of own accounts (only the same server as the
  leader's). Accounts (`name@server`) are stored, not nicknames: the bot learns the nickname itself after login.
- The same is conveniently set in the manager's "LoW group" window: the leader and its helpers; the window writes into the leader's config.
- Any own account can be a helper: one created specially or another main account.

**Rules**
- **A running account is not taken.** If a helper is already working (started by hand or by schedule), the leader does not
  take it and writes "<account> already busy". An idle account the leader takes itself. While a helper is busy with a leader, it is not started
  separately (the button is inactive, the status "busy: LoW for <leader>"), and its schedule does not fire.
- **Stopping the leader = stopping the helpers**, the same as if they were stopped by hand (gracefully, with a respawn
  per config).
- **A helper has its own config.** From the leader only the role in the gates is taken (fly to x-3, enter after the leader, leave after the
  start). Repair, buying, pet, respawn, safety come from the helper's config.
- **The helper's proxy** is only its own (as now: without an available proxy there is no login, never direct). If it did not
  log in (proxy, captcha), the leader learns of it, writes to the journal and does not jump with an incomplete group.
- **Login by the saved dosid** (already in `AccountLogin`): the password only when the dosid did not fit. In the live
  check count how many times a day a password was needed.
- **Two leaders** are possible: each has its own board (`LowBoard` by the leader's name) and its own helpers. One account helps
  only one leader; a leader cannot take another leader (it is running). There are no shared helpers with a queue yet.

**Between entries** (a choice per helper)
- **By default, wait at the base** (in the game): the fewest logins, more reliable for the first live check.
- **Better later: leave the game and log in when the leader calls** (already there as `BotModule.Rest`): the helper does not sit
  idle in the game. Enable after LoW runs without errors, and after counting password logins.
- **Its own config** between entries (level up and drop the farm on the leader's call) is a possible continuation, not in the first version.

**How it is done (2026-11-18)**
- The leader's config: `modules.low.helpers` is the accounts; `between` = `base` (default) | `logout`. The old `leader`/`members`
  (each account with its own config) still work if `helpers` is empty; the tab "LoW" no longer shows them.
- The program appends to the LoW settings who started the config (`account`); to a helper `role = helper` and `crew` (the leader's
  account) on top of its own config, the module becomes LoW (`LowModule.override`, applied in `ConfigWatch`).
  A helper has no schedule and no "work/break": it works while the leader works.
- `LowBoard` by the leader's account: the leader writes its nickname and the LoW settings, a helper its nickname; the leader invites by these nicknames,
  a helper accepts the leader's invitation. `LowBoard.Crew` is the `AccountRunner`: `take` starts a free account
  (in the background, not in the leader's tick), `holds` tells whether it currently works for the leader. A busy one: "already busy", the leader asks
  again every 5 minutes. One stopped by hand is not taken until the leader starts anew.
- The manager: the helper's row "LoW for «leader»: …", its "Start" button answers "Busy", the helper's tab
  opens by itself. The button "LoW group…" writes the helpers into the leader's config (a config from "Default" is only a copy; the module
  is set to LoW).
- The leader waits at the portal for all taken helpers (`gatherMinutes`) and jumps with a group of `minGroup` or more.
- Tests: `LowModuleTest` (the leader takes free accounts and reports busy ones, a helper plays by the leader's settings and accepts it,
  waiting at the base, `override`).
- Not done: helpers only from the accounts window (not in `orbit bot` with several `--account`); changing the leader's config to
  another module does not stop the helpers on the fly (they stop together with the leader).

**Additional live checks**
- [ ] The leader is started alone: the helpers log in by themselves, tabs appear, the rows say "LoW for …".
- [ ] A helper is already started by hand: the leader's journal says "already busy", it is left alone.
- [ ] Stopping the leader: the helpers leave at the portal, as with a manual stop.
- [ ] A helper waits at the base between entries and flies to x-3 by itself when the leader gathers the group.
- [ ] A helper with its own proxy logs in only through it; without a proxy it does not log in and the leader waits.

## 12. Entry by a jump CPU (2026-12-01, without live checks)

Following another bot's example (4.3.1), the setting `modules.low.entry`, in the config window "Entry into the gate".
- `portal` (the default, as before): the leader gathers the group at the portal at x-3 and jumps into the portal, the helpers after it.
- `cpu`: nobody flies to x-3 (`workingMap` 0). The leader gathers the group where it stands: ready when everybody from the list is in the group,
  on whichever map. Then it jumps by CPU (`CpuJumper`, as for flights: `JCPU|GET` → `JCPU|S|200` → `JCPU|J`)
  straight to map 200. The helpers in the group wait at the nearest portal or at their station (the CPU works only there) and
  jump by CPU once the leader is in. A return after death is also by a CPU jump.
- The server charges a coupon; without coupons, uridium within `jumpUridiumPerDay` (0 by default: coupons only; one shared
  daily count with flights, `jump-uridium.json`).
- No CPU on the ship: straight to the portal. No LoW in the price table, no coupons and no uridium within the limit, the server did not confirm or
  cancelled the jump: for 10 min (under fire, 30 s) we fly to the portal at x-3, then CPU again.
- **Not checked live:** whether the server offers a jump to 200 in the price table (it is absent in the recording of 2026-11-11, which has prices
  only for ordinary maps), whether the jump moves into the group's instance, whether there is a queue as with portal entry.

## 13. The ship's ability and the leech by NPC list (2026-12-01, without live checks)

As approved, exactly like another bot's flags in the NPC table (4.3.1): in the config window "Ship ability
(Orcus etc.) on" and "Energy leech on" are checkboxes over the gate's NPCs (Vagrant … Century Falcon), the settings
`modules.low.abilityNpcs` and `leechNpcs` (NPC names). By default as in that bot's profile: the ability on Convict and Century Falcon, the leech
(`tech_energy-leech`) on Century Falcon. The module sets the flags `USE_ABILITY` / `USE_LEECH` on these NPCs; `Attacker` presses them when the
item is ready and the target is under fire within range. An old config without lists: the ability on Convict and Falcon (Falcon if
`lifeSaver.ability` is not switched off), the leech on Falcon; `lifeSaver.ability` is written as "Falcon in the ability list".
The Orcus Assimilation (`ability_orcus_assimilate`, the ship from that bot's profile) was added to the general list of combat abilities
`Attacker.FIGHT_ABILITIES`: it was not there, so the "ability" flag on Orcus pressed nothing. It affects any module with the ability flag,
but only on Orcus.

**Leech crafting** (as approved, like that bot's `CRAFT.craftLeechCredits`): `modules.low.craftLeech {on, pay, below,
amount}`, in the window "Craft the leech … when fewer than … by …". By default as in that bot: on, for credits
(`recipe_blueprint-tech-energyleech`: 1 000 000 credits, 500 Seprom, 5 log disks), when fewer than 5 leeches, one at a time;
`pay: uridium`: the recipe for 6 500 uridium. The rule is added by `CraftWatch` while the account has the LoW module (like Mimesis's EMAA-20);
without resources the journal says "missing …" and the craft waits.

## 14. The target with Century Falcon alive (2026-12-01, without live checks)

A selectable setting, the default is as before: `modules.low.falconTarget`, in the window "Target with Century Falcon alive".
- `nearest` (the default): the plugin module's rule: the nearest target (the current one is 100 closer, Falcon 400 closer), the escort
  is shot down while there are more than `leaveVagrants` (3) of them, the boss in between.
- `boss`: another bot's priorities (4.3.1): Century Falcon always first when seen; the rest by distance
  (the current one is 100 closer); Vagrants last. The `leaveVagrants` threshold applies here too. The boss falls faster and has no time to
  heal, but the pack hits the ship for longer.

## 15. The rocket sight (Precision Targeter) (2026-12-01, without live checks)

As approved, as in another bot. `tech_precision-targeter`: by the game text "raises the accuracy of ordinary rockets
to 100 % for a certain time" (ordinary rockets: PLT-2021, PLT-2026 etc.; in that profile PLT-2021 with ECO-10). In the profile
`usePrecisionTargeter` is on: in the 24.08 log the sight is pressed exactly once per ~20 min when ready, regardless of the target
(the first time already at 2-1), 18 times until the stock ran out; the sight's crafting (`craftPrecision`) is off in the profile.
Here: `modules.low.precisionTargeter` (yes by default): pressed when ready while we hit NPCs (not relays);
`craftPrecision {on, pay, below, amount}` is off by default; for 20 000 credits (`recipe_blueprint-tech-precisiontargeter`)
or 250 uridium, when fewer than 5, one at a time. The LoW craft rules (leech and sight) are `LowModule.craftRules`, added by
`CraftWatch`.

## 14. The program config "Galaxy Gates LoW" (2026-12-05, approved; without live checks)

A read-only config in the folder "Default · Galaxy Gates", so that LoW need not be assembled by hand. The base is "Galaxy Gates ABG" (the ship
configurations, MCB-50 ammunition with spares, purchases, pet, flight, respawn), the module `LOW`, working map 200, formation Wheel
in combat and on approach (as in the other bots' profiles). From a common profile for LoW (a reference plugin's LowGate + a plugin module's LoW module) were taken:

- the NPC table of map 200: Vagrant (priority 100), Century Falcon (50, radius 580), Convict (−95, 590), Corsair, Hooligan,
  Marauder, Outcast, Ravager (540); the flags are translated into ours: STICK_TO_TARGET → `HOLD_TARGET`, the pet's HP Link → `HP_LINK`,
  the slot 1 ability → `USE_ABILITY`, plus `AGGRESSIVE_FOLLOW`/`USE_RSB` as there; the profile's item and tech flags are not
  carried over: the module's `lifeSaver`, `abilityNpcs`, `leechNpcs` do that;
- repair 50–90 % (`safety.repairHpMin/Max`, the plugin module's `REPAIR`); "wait for all" (`waitForAll`) and the EMP/ISH life saving are off,
  as in that plugin module.

`modules.low` holds the window's default values (§8–§13): solo helpers leave after the start, at the base between entries, a group of 3 or more,
gathering up to 10 min, `leaveVagrants` 3. The program config has no helpers, and the config check says so; a copy is given to the leader and
the helpers are chosen ("LoW group…" or the tab "LoW").
