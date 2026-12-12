# Fiesta gate: what it is, how reference bots pass it, what a port needs

Status (2026-12-08): built in the gate module (§6) and the default config "Galaxy Gates Fiesta"; checked by tests, not live
(the event is not on now). §1–§5 are the analysis it is built from.

Sources: the protocol (`reference/protocol/packets-2026-12-07.json`, `docs/api/protocol/`: the `Birthday2025*` packets), the
maps (`reference/maps/maps.json`), and reference material studied locally (not in git): a memory bot's simple gate plugin, a
packet bot with a dedicated Fiesta module (decompiled, its obfuscated strings and numbers decoded offline), a second packet
bot's Fiesta profile, the strings of its program and its run logs. Facts only, no code is copied.

## 1. The game

- An event gate of the game's birthday; in the protocol everything is named `Birthday2025*`. It is not always on: run logs of a
  reference bot show it live in August 2026; outside the event there is no portal.
- Five levels, five maps: **494 Fiesta I, 495 Fiesta II, 496 Fiesta III, 497 Fiesta IV, 498 Fiesta V** (`maps.json`: 10 500 × 6 550,
  scale 0.5, minimap 112 — half of a normal map, like Trinity's 499–508).
- Level names: **1 Tranquil, 2 Standard, 3 Fierce, 4 Savage, 5 Mythic**.
- Entry: a portal of **type 303** on the home maps x-1 (a memory-bot plugin also travels to x-8 from the far maps; its list of
  access maps is the home maps). A run log: from 2-1 (map 5) a jump straight into 494.
- The price: **Galaxy Coupons** (`resource_collectable_galaxy-coupon`). Each level has its own price, sent by the server in the
  window (`costAmount`, `costLootId`). Coupons drop slowly in ordinary fights while the event runs (a run log: +1 in about
  15 s of fighting on a BL map; balances of 308–313 seen).
- Levels open one after another. The window's `curLevel` is a **bit mask** of the open levels (1, 2, 4, 8, 16); the level on the
  wire is a bit too: `wire(n) = 1 << (n − 1)` for n 1..5. The highest open level = index of the highest set bit + 1 (at most 5;
  `curLevel` 0 is treated as level 1 open).
- Inside: waves of NPCs; the wave number is in the NPC's name after **«⦓» (U+2993)**, e.g. `-=[ Streuner ]=- ⦓1` — the same mark
  as Trinity (`GateCatalog` symbol `⦓`). 18 waves seen on levels I and II (a reference profile that records NPCs as met):
  - **Fiesta I**: 1 Streuner, 2 Lordakia, 3 Mordon, 4 Saimon, 5 Devolarium, 6 Kristallin, 7 Sibelon, 8 Sibelonit, 9 Kristallon,
    10 Barracuda, 11 Saboteur, 12 `..::{ Boss Lordakium }::..`, 13 Protegit, 14 `( UberStreuner )`, 15 `-={ demaNeR }=-`,
    16 Magma Stalker, 17 Spore Stalker, 18 Veil Stalker.
  - **Fiesta II**: 1 Saimon, 2 Kristallin, 3 Boss Devolarium, 4–5 Magma Stalker, 6 `..::{ Pyrospire }::..`, 7 Magma Stalker,
    8 Pyrospire, 9–10 Spore Stalker, 11 `..::{ Vinespire }::..`, 12 Spore Stalker, 13 Vinespire, 14–15 Veil Stalker,
    16 `..::{ Chronospire }::..`, 17 Veil Stalker, 18 Chronospire.
  - III–V: not seen anywhere.
  These are the NPCs of our Trinity table (`GateCatalog.trinity()`: radii 560–620), so the same table fits.
- Duration with one ship (run logs): Fiesta I 6 min 16 s and 6 min 40 s, Fiesta II 8 min 35 s. At the end the server itself sends
  the ship back to the home map (a relogin onto 2-1); there is no next map inside.
- Apart from entering: **activity point rewards** — `Birthday2025PointRewardCommand` (`curPoints`, `curLevelPoints`,
  `curRewardLevel`, `claimedIndexes`, `lootShowCommandList`), claimed by `Birthday2025ClaimRequest(rewardLevel)`.

## 2. The protocol (all packets are generated already; none seen in our recordings)

| packet | way | fields | use |
|---|---|---|---|
| `MapAssetActivationRequest(mapAssetId)` | → | the portal's id | opens the Fiesta window at the portal (a reference module sends it with the jump, at most every 2.5 s) |
| `Birthday2025GateWindowCommand` | ← | `curLootAmount`, `curLevel` (mask), `commandList` | the window: coupons, open levels, per level a `Birthday2025GateRewardCommand` |
| `Birthday2025GateRewardCommand` | ← (in the window) | `level` (bit), `costAmount`, `costLootId`, `lootShowCommandList`, `lootProbabilityModuleList` | a level's price and rewards |
| `Birthday2025GateEnterRequest(level)` | → | the level as a bit | enter |
| `Birthday2025PointRewardRequest(openWindow)` | → | bool | ask for the points (a reference module sends `true`) |
| `Birthday2025PointRewardCommand` | ← | see above | activity points |
| `Birthday2025ClaimRequest(rewardLevel)` | → | int | claim; a reference module sends **0 = claim all** |

Wire details, rotations and ids by build: `docs/api/protocol/commands.md`, `requests.md`.

## 3. How reference bots pass it

### A memory bot's simple gate plugin
- Fiesta = gate 494, nothing to build, reached from the home maps; one setting: the level, Tranquil (1) by default.
- Outside: if the difficulty window is open — wait 3 s, open the level list, pick the row of the level, press GO; at most 3 GO
  presses 10 s apart, then give up (close the window, go to the refinery, allow a profile switch). No window — jump at the
  portal of type 303 (the jump opens the window). No portal — travel home: from the maps x-1…x-4 to **x-1**, from any other map to **x-8**.
- Inside: **every NPC is killed with radius 580** unless the NPC table says otherwise; boxes are collected; no jump to a next map;
  wait near the centre; stuck for the set minutes — a reload, then a move away. No reload inside the gate.
- After the gate: 3 s, to the refinery, a profile switch if set.

### A packet bot with a Fiesta module (the most complete one)
Settings: `DIFFICULTY_TIER` 0 (0 = the highest affordable; 1–5 = not higher than that), `COUPON_RESERVE` 0 (coupons not to
spend), `AUTO_CLAIM_REWARDS` true, `LOG_STATUS` false, `CORNER_RULE` true.

The list of Fiesta maps and the NPCs' radii come from that bot's own server (a data bundle per event); without it the module
waits. Every NPC of the bundle is put into the NPC table of each Fiesta map with `kill = true` and its radius.

Timings: jump wait 10 s; the window counts as fresh for 30 s; 1.5 s after the window before entering; 15 s after the enter request
for the map to come; points asked every 60 s; claims at most every 10 s; no coupons — a pause of 5 min; the window request at
most every 2.5 s.

Outside, in order:
1. Just left the gate → reset (level, wave, time), ask for the points, reset the fight.
2. No point data or 60 s passed → `PointRewardRequest(true)`.
3. Claiming on, a reward level not claimed yet (`1..curRewardLevel` not in `claimedIndexes`), 10 s passed → `ClaimRequest(0)`.
4. The no-coupon pause still runs → nothing.
5. The safety (repair, flight) is busy → wait.
6. Entering and < 15 s since the request → wait; otherwise back to idle.
7. The window came (< 30 s old): wait 1.5 s, then pick the level — wanted = setting (0 → 5), the highest ≤ min(wanted, highest
   open) that the coupons pay; with a reserve: go down while `price > coupons − reserve`. None → "not enough coupons", 5 min
   pause; else `EnterRequest(1 << (level − 1))`.
8. Waiting for the window < 10 s → fly at the portal again and repeat `MapAssetActivationRequest`.
9. A Fiesta portal on the map (target map in the bundle, or a target map name containing "Fiesta") → `travelAndJump(portal)` +
   `MapAssetActivationRequest(portal.id)`.
10. No portal → travel to the faction's home map (x-1).

Inside: the level from the map; the pet on; **boxes not collected**; without a target — drift, the idle point is the map's
centre; the wave = the largest number after «⦓» among visible NPCs (shown as "W3"); no reload in the gate. The fight: nearest
target first, a target bias of 40, no finishing bonus; with the corner rule — drop fleeing NPCs beyond 1 500 and out-of-reach
ones beyond 650; a straight flight to repair; backing out of a herd (from 1 NPC, ×1.6, 600). The loadout context is "gate".

### A second packet bot (no code; settings, program strings and logs)
Its Fiesta section: `completeGate true`, `startAtLevel "1"`, `lockDiff 200`, `useEmp false`, `useIsh false`, `empPercent 50`,
`ishPercent 50`. Its status lines: "Moving to Fiesta Gate | Coupons: N", "No enough coupons | Coupons: N", "complete gate- trying
to jump level N", "settings- trying to jump level N". Reading (not verified): `startAtLevel` — the level to enter;
`completeGate` — after a level, try the next one (a run log: Fiesta I, home, straight into Fiesta II). `lockDiff` exists in all
its gate sections (50–500) next to chase settings — probably the distance margin for switching to a nearer target. EMP/ISH by an
HP percent (off). The module needs that bot's paid licence.

### Side by side

| | memory-bot plugin | packet bot with a module | second packet bot |
|---|---|---|---|
| Entry | clicks in the window + GO, ≤ 3 tries | packets: jump + window request → window → enter (bit) | packets (`Birthday2025*`) |
| Where | portal 303 on x-1 (x-8 from far maps) | portal on the faction's home map | x-1 (2-1 in the logs) |
| Level | fixed 1–5 | 0 = highest affordable, 1–5 = not higher; a coupon reserve | start level + "go on to the next" |
| Coupons | not counted | counted: price from the window, reserve, 5 min pause | logged, "not enough" |
| NPCs | all, radius 580 | all, radii per NPC from its server | all, radius 590 in the profile |
| Boxes | collected | not collected | not collected |
| Waves | — | from «⦓N» | — |
| Point rewards | no | claimed automatically (`ClaimRequest(0)`) | not seen |
| After the gate | refinery, profile switch | the loop again | the next level |

## 4. Reference configs for a port

Only one reference profile is a real Fiesta profile (the second packet bot's `fiesta.json`; the same file in every copy studied).
The memory-bot plugin's Fiesta level is at its default (Tranquil) and no profile of it selects gate 494; the packet bot with the
module has never run Fiesta in the configs studied (only its loadout context "gate" is set), so its defaults above are its
settings.

The profile, section by section, and what it means for our `BotConfig`:

| reference setting | value | ours (`BotConfig`) | note |
|---|---|---|---|
| module | Fiesta Gate | `module` GALAXY_GATE, gate `fiesta` | a new gate entry (§5) |
| workingMap | 23 (2-7) | `general.workingMap` | not used by the gate (entry is x-1) |
| attack config / formation | 1 / 15 Drill | `general.offensive {config 1, formation f-3d-dr}` | our Trinity default uses Moth |
| roam config / formation | 1 / 18 Wheel | `general.roam {config 1, formation f-3d-wl}` | |
| run config / formation | 2 / 18 Wheel | `general.run {config 2, formation f-3d-wl}`, `safety.repairMode` | as in our Trinity default |
| HP min / max | 20 % / 89 % | `safety.repairHpMin 0.2`, `repairHpMax 0.89` | our Trinity: 0.4 / 0.95 |
| revive | Portal, wait 5 s before and after | `safety.revive`, `waitBeforeReviveSec 5`, `waitAfterReviveSec 5` | inside a gate the server decides; keep ours |
| maxDeaths / per player | 9999 / 999 | `safety.maxDeaths`, `maxDeathsPerPlayer` | |
| break on lost honour | on, 30 min | `safety.honorBreakMinutes 30` | |
| run if enemy in sight / attacked, anti-push | off | `flee.mode OFF`, `general.runFromEnemies false` | an instance: no players inside |
| jump CPU | on | (travel to x-1) | |
| OS module upgrade | on | as `trinityUpgrade` | the same OS module as Trinity |
| laser | MCB-50, default MCB-50 | `loot.ammo ammunition_laser_mcb-50` | |
| RSB / SAB / RCB | on / off / off | `loot` RSB rule; `sabBelow` off | |
| rockets / launcher | PLT-2021 / HSTRM-01 (default ECO-10) | `loot.rocket plt-2021`, `launcher` | |
| min hero / NPC shield | 10 % / 10 % | (SAB rules) | SAB is off anyway |
| avoid trains, avoid mines, roam in order | on | `loot.options.avoidTrains`, `general.avoidMines` | |
| boxes | none collected | `collect` all off | as the module bot |
| pet | off; HP link at 65 % | `pet.enabled false` or `modules.gate.hpLinkBelow 0.65` | the module bot keeps the pet on inside |
| boosters | DMG-B01, DMG-B02, HP-B01, HP-B02 | `buy.boosters` | our Trinity default has none (cost, §14 of GALAXY-GATES) |
| crafts | Seprom, RSB, A-BL, EBG CPU, credit leech, precision targeter | general crafting | not Fiesta-specific |
| zones | only BL maps and 1-3, 1-7 | — | nothing for Fiesta maps |
| Fiesta section | start level 1, next level on, lockDiff 200, EMP/ISH off at 50 % | `modules.gate.fiesta*` (§5) | |
| NPC list | Fiesta I/II NPCs, radius 590, `kill false` | `npcs` per map 494–498 | recorded automatically; the module kills all; our Trinity radii fit |

The profile's group, invitation and draw sections hold player names and display options — nothing to carry over.

## 5. What a port needs (proposal, not built)

1. **A live recording first** (sniffer + official client, one account, while the event runs): the portal type (303?) and its place
   on x-1/x-8; whether the jump alone opens the window or `MapAssetActivationRequest` is needed; the prices of all levels;
   `curLevel` on a new account; the end of a run (the return to x-1); coupons per hour of ordinary fighting.
2. **`GateCatalog`**: maps 494–498 are listed today under `trinity` (they are Fiesta's; Trinity's are 499–508). A separate `fiesta`
   entry (portal 303, symbol `⦓`, 18 waves, the Trinity NPC table) — then `instanced()` and the wave mark keep working.
3. **The module**, as Trinity's: `fiestaLevel` 0 = the highest affordable, 1–5 = not higher; `fiestaReserve` coupons kept;
   `fiestaNext` (after a level go on to the next, as the second packet bot); no coupons → pause; no portal for 10 s / no window
   for 30 s → no event, skip until 00:00; kill all with the Trinity radii (references: 580–590); boxes off; no reload inside;
   the wave from «⦓N» for the status line.
4. **Point rewards, cheap and useful on any config while the event runs**: every few minutes `Birthday2025PointRewardRequest(true)`
   and, if a reward level is not claimed, `Birthday2025ClaimRequest(0)` — points come from ordinary fighting, no gate needed.
5. **A default config "Galaxy Gates Fiesta"** from our Trinity default (formations, ammunition, safety, no boosters, no spins)
   with the gate list `[fiesta]`; the reference profile's values above are the alternatives where they differ.

Unknown: the waves of levels III–V, the prices, an entry limit per day, the event's dates.

## 6. How we do it (built 2026-12-08, not checked live)

The logic of the entry and the levels follows the packet module (§3), the fight inside follows the memory-bot plugin (every NPC
killed at the reference radius, no jump to a next map); what the plugin lacks — the coupon count, the reserve, the pause when
coupons are short, the activity rewards — is the packet module's automation, and «the next level after a cleared one» is the
second packet bot's.

- **Catalog** (`GateCatalog`): the gate `fiesta` — maps 494–498 (no longer under Trinity; Trinity keeps 499–508), entry portal
  303, 18 waves, mark «⦓», its own NPC table (`fiesta()`: 580; UberStreuner 600; Pyrospire and Vinespire 620 as Trinity's); an
  NPC no table names — 580 (`FIESTA_RADIUS`). `PortalTypes`: 303 = "Fiesta".
- **World** (`World`, `WorldSnapshot.Fiesta`): the window — coupons, the open levels' mask, each level's price (levels on the
  wire as bits; a 3 or a 5 among them would mean plain numbers); the activity points — points, the reward level reached, the
  levels claimed.
- **Requests** (`Actions`): `fiestaEnter(level)` sends the bit, `fiestaPoints()`, `fiestaClaim(0)`.
- **Out of a gate** (`GateModule.fiesta`), Fiesta in the gate list: on x-1 (event gates alone — no visit to the base) to portal 303;
  near it the jump (as Trinity's window) and the portal's activation (`MapAssetActivationRequest`, as the packet module; every 3 s);
  no portal for 10 s — no event, the gate skipped for 5 min; no window for 30 s — skipped for 5 min. A window is used for one
  entry, 1.5 s after it came: the level `fiestaPick` — wanted `fiestaLevel` (0 = 5), with `fiestaNext` at least the highest
  level the game has opened (since 2026-12-09: the memory of the cleared level is lost at a restart, the window's open
  level is not) and the next after one cleared in this session, never above the highest open, down while the price is above the coupons less
  `fiestaReserve`; none — "not enough Galaxy Coupons", skipped for 5 min; after the request 15 s for the map.
- **Activity rewards** (`fiestaClaim`, on by default): once the event is seen in the session (its portal or window), out of a gate
  the points are asked every minute and every reward level reached is claimed (`ClaimRequest(0)`); no event seen — nothing is
  sent.
- **In the gate**: the common gate fight (circling round the centre, the catalog's rules, the config's first); the wave from the
  NPCs' names; no next portal; the home portal only after wave 18 (the server sends the ship home itself); no fast way. The
  status line: "Gates Fiesta: fight, wave 7 of 18, level 2". Leaving after wave 18 without a death — the level counts as
  cleared (Totals: done, seconds, deaths).
- **Settings** (`modules.gate`): `fiestaLevel` 0–5, `fiestaReserve`, `fiestaNext`, `fiestaClaim`; the config window's
  "Gates" tab has the gate in the list and a "Fiesta" block (level, coupons kept, next level, rewards).
- **Default config "Galaxy Gates Fiesta"** (Default › Galaxy Gates), the reference profile's values (§4): fight configuration 1
  Drill, travel 1 Wheel, run and repair 2 Wheel; MCB-50, RSB-75, PLT-2021; repair 20–89 %; revive at the portal, 5 s before and
  after; honour break 30 min; boxes off; pet off (HP Link below 65 % when it is on); DMG-B01/B02 and HP-B01/B02 bought; level I
  and the next one after each cleared (`fiestaLevel` 1, `fiestaNext` on), no reserve, rewards claimed; no spins, no kamikaze.

First live run (2026-12-09, one account, the default config): on 3-1 the portal of **type 303** at 104/68; the window came
30 ms after the jump press at it; coupons 11, open levels mask 1 (level I only), **prices I 1, II 5, III 10, IV 15, V 23**
coupons (the levels on the wire as bits, as read); entered level I for 1 coupon, moved to Fiesta I (494) on another game server
(55/30); a countdown «-=- 15 -=-» … «-=- 0 -=-», then «Fiesta Gate - Wave 1». That wave line stopped the account as a
person's line (only EBG's «… Gate - Wave N» was known): since then any «<name> Gate - Wave N» and «<name> Gate completed» is a
gate's notice (`GameConnection.gateNotice`).

Live 2026-12-09 (one account, the default config): levels I and II cleared one after the other by themselves (18 waves each,
the last waves seconds apart); after II the window showed level III open (`curLevel` 4, a single bit — the highest open one,
not a mask of all); a restart then went into I again, which the «highest open» rule above now prevents. Not checked yet:
the waves of levels III–V.

**The rewards in the log** (`World.fiestaRewards`): the window's own list per level — the sure items
(`lootShowCommandList`) and the chances (`lootProbabilityModuleList`: amount or range, item, percentage) — is logged as
«Fiesta: level N rewards — …», and the activity rewards the points window shows as «Fiesta: activity rewards shown (points of
this level N) — …»; each once while the server sends the same, so the numbers are the account's server's own, not a page's.
The Galaxy Coupons an account has are known only from the window (`curLootAmount`, at portal 303 on x-1); they come from the
login calendar, the activity rewards, the event's daily mission and vouchers or payment packages, and are never dropped in a
fight here (none in the loot lines of a day's run on four accounts).

**A live comparison (2026-12-10, read from the logs only).** A reference bot on another computer, one account, 2026-12-08:
level I in 5:52, II in 18 min (three crashes of its own program on the way), III in 8:24, IV in 10:28 — 31 coupons for the
four (1 + 5 + 10 + 15), the exit through the home portal about 16 s after «Fiesta Gate completed». Ours on the same day's
runs: level I in 12–13 min; most waves came on the server's own timer (about 93 s between waves) rather than after the last
NPC of the wave was killed, so the kills, not the travel, set the time. One account of ours cleared III with 13 coupons and then,
with 3 left, entered level I three times: «the next level» goes down while the price is above the coupons (II costs 5), so
a level I with the coupons left is the rule's own result, not a fault. Open, not decided: a faster kill in the gate (the
waves' own timer is the floor), the exit at once after «completed», a setting for the lowest level worth a coupon.

## 7. Coupons bought in the shop (built 2026-12-12, no live purchase yet)

- **The offer** (a live read of the shop, nothing bought): tab «Specials», item `resource_collectable_galaxy-coupon`, category
  `special`, for uridium, **5 at most per purchase and 5 a day** (`dailyLimitMax` / `dailyLimitRemaining`). The price is the
  account's own: 5 000 each on the page read, 3 500 each (17 500 for five) reported for another account; the bot takes the
  page's. The coupon bundles `package_event-deal-galaxy-coupon-*` on the same tab are for real money and never touched. The
  offer carries no event mark, so it may stay in the shop without the event.
- **The setting** `modules.gate.fiestaBuy` — coupons to buy a day, 0 = none (a config without the
  setting); the default config "Galaxy Gates Fiesta" buys 5 (chosen 2026-12-12). Config window: tab "Gates", block
  "Fiesta", «Buy coupons a day». It works without «Enable buying»; the uridium reserve of the "Buying" tab
  (`buy.keepUridium`) is always kept, fewer are bought when it does not pay for all.
- **When** (`BuyWatch.coupons`): a gate config with Fiesta on its list, the event seen in this session (portal 303, the window,
  the points or a Fiesta map). Bought are the day's coupons less those already bought today by the shop's own count — so a
  restart, another machine or a purchase by hand never leads to a second set. The shop is looked at again after 2 h or just after
  the server's midnight; after a refusal or a lack of uridium every 10 min, and with the price known the page is not read
  until the uridium pays one coupon. An offer without a daily limit is not bought: nothing would tell how many were.
- **After a purchase** the 5-minute skip «not enough Galaxy Coupons» ends at once and the window is asked again.
- **What five a day give** at the prices of §6 (I 1, II 5, III 10, IV 15, V 23): one run of II or five of I a day; III needs two
  days' coupons. `fiestaReserve` keeps coupons for a higher level.
- Open: the purchase itself and the moment the daily limit resets are not seen live.
