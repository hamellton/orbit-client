# Particle Cannons, refractors and slugs - Nidhogg on starter accounts

A summary of the particle weapon system and the plan for the bot. Cannons drop in Trinity Trials (docs/GALAXY-GATES.md
§13-14). The goal for starter accounts (chosen setting, 2026-11-28): when a Nidhogg drops, fit it on the ship in both
configurations; while a cannon is fitted, keep buying slugs for it, **for credits only**. The other cannons (Helios,
Indra) and the refractors are left alone by the bot for now.

Sources: the official forum FAQs "FAQ - Particle Weapon System" (board-en, 2025-12-03) and "FAQ - Trinity Trials"
(board-en, 2026-01-26), the wiki darkorbitwiki.com (pages "Particle Cannons", "Refractors" - unofficial), the decompiled
client `reference/decompiled/2026-11-04` (`ItemDataProvider.as`, window `warpControls`), the protocol
`reference/protocol/`, the shop from recon (docs/ITEMS.md), and own loot logs of 2026-11-28.

## 1. What dropped on 2026-11-28 (Genome I, difficulty 1)

Each of the 4 arena rewards (one per 5 waves): 21 Quantum-prism, 2 Xyralith and often one item - an MR-C refractor or a
cannon. C-Nidhogg cannons (`equipment_weapon_cannon_c-nidhogg`): two of them, to two starter accounts, one each. None to
the main accounts. MR-C01...C03 refractors - to almost everyone (by the loot lines of each account's log).

Which arena gives what: **Genome** - Nidhogg and MR-C refractors (corrosion), Tue/Thu/Sat; **Hellfire** - Helios and MR-T
refractors (fire), Mon/Wed/Fri; on Sunday both are open (two runs, 8 rewards). So Nidhogg only drops on Genome days.

| Day | Arenas | Rewards over 14 accounts | Cannons |
|---|---|---|---|
| 2026-11-28, Sat | Genome | 56 | C-Nidhogg: two starter accounts |
| 2026-11-29, Sun | Genome + Hellfire | 112 | C-Nidhogg: one more starter account and a second one for an account that already had one; C-Helios: a starter and a main account |
| 2026-11-30, Mon | Hellfire | 56 | C-Helios: a main account and 4 starters (5 of 56 - luck, the chance is the same ~3%) |

On 2026-11-30 all 14 cleared Hellfire I completely without deaths, 84 Quantum-prism and 9 Xyralith each; refractors MR-T01
x23, MR-T02 x2, MR-T03 x2. Everyone's window says "difficulty up to 1": nobody's OS module is upgraded (§6), the prisms
pile up unused.

## 2. Cannons

Three cannons, by element; a ship carries one cannon of each type, 3 cannon slots per ship (its own slot set, not the
laser ones):

| Cannon | Element | Attack effect | Trinity arena |
|---|---|---|---|
| **Nidhogg** | corrosion (Corrosive) | the target takes +5% corrosion damage for 20 s, up to 5 stacks | Genome (Tue/Thu/Sat, Sun) |
| Helios | fire (Thermal) | splash on 5 targets within 275 of the target, 40% damage | Hellfire (Mon/Wed/Fri, Sun) |
| Indra | electricity (Electric) | a chain of up to 7 targets, each next -15% | - (wiki only) |

Quality is at the start of the name: C (Common) -> UC -> R -> EP -> MA -> LEG -> UL (Ultimate). Base damage of Nidhogg
(the FAQ and the wiki agree):

| Nidhogg | C | UC | R | EP | MA | LEG | UL |
|---|---|---|---|---|---|---|---|
| damage | 3 247 | 6 494 | 9 741 | 21 431 | 27 275 | 29 224 | 32 406 |
| extra attributes | 1 | 2 | 2 | 3 | 3 | 4 | 4 |

Common to all cannons (does not grow with quality): range 600, hit chance 80, cooldown 4 s - **shared by all cannons of
the ship**, 1 slug slot, crit 10% / +15%, damage spread 75-100%. Element bonuses do not apply to lasers and rockets.
Cannons and refractors upgrade up to 20 levels (+0.5% per level; ABR, Indoctrine Oil, Diametrion), attributes are
rerolled with OptiGrad Chips (assembly, the Restabilize tab; the number of rerolls is limited, higher for higher
qualities); a cannon can be dismantled at any time (except UL) - 80% of the upgrade materials come back plus OptiGrad
Chips; a UL is stronger only on its own ship. The client also has UL design variants of Nidhogg
(`ul-nidhogg-goliath-plus`, `-cyborg`, `-venom` ...) and blueprints - not for starter accounts.

### All Nidhoggs in the client (22 items, `equipment_weapon_cannon_<...>`, names in `reference/maps/item-names-ru.json`)

| Variant | id | Source (by the client, the shop and the FAQ) |
|---|---|---|
| C-Nidhogg | `c-nidhogg` | Trinity Genome (drops most often: 80% of cannons at OS module level 1) |
| UC-Nidhogg | `uc-nidhogg` | Trinity Genome (10% of cannons at OS module level 1) |
| R-Nidhogg | `r-nidhogg` | Trinity Genome (10% of cannons at OS module level 1) |
| EP-Nidhogg | `ep-nidhogg` | Trinity Genome with an upgraded OS module (5.5% at level 40) |
| MA-Nidhogg | `ma-nidhogg` | Trinity (2.5% at module level 40); the set `package_event-deal-cannon-ma-nidhogg` - for money |
| LEG-Nidhogg | `leg-nidhogg` | Trinity (0.7% at module level 40); assembly by the blueprint `recipe_blueprint-leg-nidhogg` (10 Ether Shard, wiki) |
| UL-Nidhogg | `ul-nidhogg` | Trinity (0.1% at module level 40) |
| Nidhogg - UL design variants (15) | `ul-nidhogg-<ship>`: citadel-plus, cyborg, diminisher, goliath-plus, hammerclaw-plus, hyperion, orcus, paladin, pusat-plus, retiarus-plus, solace-plus, solaris-plus, spearhead-plus, spectrum-plus, venom | for its own ship; each needs the resource `resource_collectable_energy-nidhogg-<ship>`, Hyperion also the blueprint `recipe_blueprint-nidhogg-hyperion`; stronger only on its own ship |

Helios (22), Indra (23, plus `indra-goliath-plus`) and **Midas** (22) are built the same way - Midas is a fourth cannon:
it exists in the client, it is on neither the FAQ nor the wiki pages, its element is unknown. The bot takes only the
plain C...UL Nidhoggs (`CannonCare.rank`), not the design variants.

Each design variant also has a set in the event shop, `package_event-deal-s-n-<ship>` ("Energy Nidhogg <ship>"). In the
game's texts `equipment_weapon_cannon_indra-goliath-plus` is named "Nidhogg -Venom" - a mistake of the game itself: it is
an Indra, not a Nidhogg; identify a cannon by its id, never by its name.

### Where to get a Nidhogg other than Trinity (2026-12-01; Trinity ended on 30.11 - docs/GALAXY-GATES.md §14)

| Way | What it gives | Paid with | Now |
|---|---|---|---|
| Trinity Trials, arena Genome | C...UL, most often C (table below) | a free entry once a day | the event is off since 1.12; when it returns the bots run it by themselves |
| Armory Unlock - Lucky Draw | sets "C/UC/R/EP/MA/LEG-Helios or -Nidhogg" (50% for each variant) | armory tokens `armory-token`: daily missions (in `quests-seen.json` the reward is 10 tokens each) and Galaxy Trek | only while a lottery runs; the last one was 3-9.12.2025 (forum "FAQ - Armory Unlock", edited 15.09.2026). Not announced as of 1.12.2026 |
| Armory Unlock - Mega Draw | R for 10 draws, EP 200, MA 500, LEG 900, UL 1 200; UL for a ship | mega tokens - for money only | time-limited, the pool is Helios or Nidhogg in turn |
| Synthesis (Intensify) | 5 equal ones -> the next: EP = 5 R + 1 000 uridium, MA = 5 EP + 2 000, LEG = 5 MA + 5 000; UL = 4 LEG (Diminisher 5) + 10 000 + Energy Nidhogg <ship> | uridium; Energy - for money | permanent (FAQ 22.12.2025) |
| Assembly: LEG-Nidhogg | `recipe_blueprint-leg-nidhogg`: 10 ether shards + 30 000 uridium (client, docs/CRAFT.md; the wiki lists only the shards) | ether shards `ether-shard` | the recipe is permanent, but the shards were given by the Season Pass 1.08-25.10.2026; whether Season Pass XV (1.11.2026-24.01.2027) gives them is not known |
| Star Up | two equal ULs -> one with a star (damage 120 -> 200%) | 10 000 uridium | not a way to get one, only to improve |

Nidhoggs are not in the auction, in quests or in ordinary gates (no source names them; the auction in the recon is the
same). Conclusion: while there is no Trinity and no Armory Unlock, own Nidhoggs cannot be obtained except by synthesis
from those already dropped (5 equal ones) - there are few of them (three starter accounts with a C each). Armory Unlock
ran in early December last year - watch for the announcement; armory tokens accumulate from daily missions already now.
Sources: darkorbitwiki.com/equipment/particle-cannons/, /guides/intensify-synthesis/; forum "Armory Unlock and new
Particle Weapon System" (129993, 3.12.2025), "FAQ - Armory Unlock" (129989), "FAQ - Intensify" (130017),
"FAQ - Intensify-Cannon Star Up" (130392, 2.09.2026), "FAQ: Season Pass" (130346, 30.07.2026).

### How often a Nidhogg drops (Trinity, arena Genome)

By the Trinity FAQ (section 6): a reward per 5 waves, 4 rewards per run; on difficulty I an item is 60%, of which a cannon
is 3% (the rest are refractors); on II 5%; quality comes from the OS module. A calculation (own):

| | any Nidhogg | C-Nidhogg |
|---|---|---|
| per reward, difficulty I | 3% | 2.4% |
| per run, difficulty I | ~11% | ~9% |
| per run, difficulty II | ~18% | ~15% |

Genome runs 4 days a week (Tue, Thu, Sat, Sun): on difficulty I that is ~0.45 Nidhogg a week per account (about one in 2
weeks); over 14 accounts ~6 a week. Observation of 2026-11-28: 14 accounts x 4 rewards = 56 rewards, 2 cannons (3.6%) - as
the FAQ says. More often and better with the OS module: level 6 opens difficulty II (cannons almost twice as often),
higher up - more cannons better than C.

## 3. Slugs

A slug fires only from a cannon of its element: **COS** - corrosion (Nidhogg), THS - fire (Helios), ELS - electricity
(Indra); AUS exists in the client and is not described on the pages. Levels: D01 x1, C02 x2, B03 x3, A04 x4 of the
cannon's damage. Shop (recon, docs/ITEMS.md):

| Slug | Multiplier | Shop price |
|---|---|---|
| **COS-D01** (`ammunition_slug_cos-d01`) | x1 | **1 000 credits** - the only one for credits |
| COS-C02 | x2 | 30 uridium |
| COS-B03 | x3 | 100 uridium |
| COS-A04 | x4 | not sold (Armory Unlock, sets for money) |

In the client slugs are of type `AmmunitionType` (like laser ammunition, `typeValue` `COS_D01`), the sell-back price is 5
credits. So starter accounts use **COS-D01 only**. One shot of a C-Nidhogg with COS-D01 ~ 3 247 x (0.75...1) every 4 s ~
700 damage/s at 1 000 credits a shot (~15 000 credits a minute of continuous fire): restocking goes by the rules, as ECO-10
does (section 6).

## 4. How a cannon fires

- Manually: select a slug and fire (FAQ); a 4 s cooldown for all cannons. The slug can be changed in battle.
- Automatically: the processor **Auto Particle Cannon CPU** (`equipment_extra_cpu_rg-sl`, category AUTOCANNON, shop,
  **25 000 uridium**, goes in an extras slot, switched on in the processor panel) - while attacking with lasers the cannon
  fires the default slug by itself. For starter accounts (a chosen setting, 2026-11-29) it is goal P12 of the plan: bought
  only with more than 300 000 uridium (`buy.minMoney`) and only with a Nidhogg fitted (`Stats.cannon`; the site does not
  show cannons); it goes into the extras (`fit.extras`, after AROL-X) by the usual layout; in battle `Attacker` presses its
  button once per session if it is not selected, and logs its state - how the game shows "on" is **to be checked live**.
  Slug presses go on with it too: the cooldown is shared, no extra slugs are spent.
- The server reports a shot with the packet `CannonAttackCommand {attackerId, attackedId, cannonType, hit}`; the protocol
  has no "fire the cannon" request - a manual shot is evidently the activation of a slug (`MenuActionRequest` with
  `ammunition_slug_cos-d01`, like choosing laser ammunition with a target selected). **Checked live** on 2026-11-28/29 on
  two starter accounts: one press - one shot, the server confirms (`CannonAttackCommand`), the processor is not needed
  (section 8).
- What neither the FAQ nor the wiki say: whether the processor fires several cannons, whether it has drawbacks and limits,
  how many slugs can be held or bought at once, whether one can buy in battle (2026-11-29, section 8 - a missing purchase on
  a starter account).

## 5. Refractors (MR-*, "cannon shields")

Protection against cannons of their element (not against lasers and rockets); 6 refractor slots per ship, any elements.
MR-C - corrosion, MR-T - fire, MR-E - electricity (Fiesta Gate), MR-A exists in the client and is not on the pages.
Protection of MR-C/MR-T: 01 -> 40, 02 -> 120, 03 -> 240, 04 -> 480, 05 -> 560, 06 -> 640; extra attributes 1/2/2/3/3/4.
The bot does not fit them for now: against NPCs they are useless, they are for players' cannons.

## 6. Trinity: the OS module, quality, difficulty

- Difficulty is opened by the OS (Orbital Sweeper) module level: I - 1, II - 6, III - 11, IV - 21, V - 31; the bot enters at
  the highest opened one (docs/GALAXY-GATES.md §14).
- Item chance per 5 waves: I - 60% (57% refractor, 3% cannon), II - 100% (95% / 5%), III - 1 item 90% / 2 - 10%, IV - 75% /
  25%, V - 67% / 30% / 3 items 3%; the share of cannons is always about 5%.
- Quantum-prism comes only from Trinity, for upgrading the OS module (the upgrade time is shortened with Xyralith); the
  quality depends on the module level: level 1 - 80% C, 10% UC, 10% R; level 40 - 27.7% C, 40.5% UC, 23% R, 5.5% EP, 2.5%
  MA, 0.7% LEG, 0.1% UL. The bot upgrades the module since 2026-11-30 (below, "Done").

### How to get a better Nidhogg

Upgrading the OS module (the wiki darkorbitwiki.com, the Trinity Trials page; the forum FAQ gives no prices - "in the game
window"): paid with Quantum-prism, each level is dearer and longer (2.5 h on levels 2-6, 8 h 20 min on 12-22, 16 h 40 min
on 23-31, 25-33 h above; Xyralith shortens the time - the rate is not stated anywhere). The prisms needed in total (the
sum of the wiki table, own calculation):

| Module level | Prisms from level 1 | What it gives (Nidhogg/Helios) |
|---|---|---|
| 6 | 60 | difficulty II (cannons ~5% instead of 3%); EP 2.5%, the first MA 0.1% |
| 11 | 155 | difficulty III (sometimes 2 items); R 14%, EP 4.5% |
| 21 | 562 | difficulty IV; the first LEG 0.05% |
| 31 | 1 631 | difficulty V; the first UL 0.01%; MA 1.6%, LEG 0.52% |
| 40 | 3 977 | MA 2.5%, LEG 0.7%, UL 0.1% |

Prism income: a run of the arena - 84 (4 rewards x 21), 8 runs a week (Mon-Sat one each, Sun two) ~ 670 a week per account.
So level 6 takes one day, 11 two days, 21 a week (beyond that the upgrade time is the limit, not the prisms), 31 2.5 weeks,
40 six weeks. The earlier the module is upgraded, the more of the better cannons come from the same runs.

Other ways:
- **LEG-Nidhogg by the blueprint** `recipe_blueprint-leg-nidhogg` (Assembly, "always"): 10 Ether Shards + 30 000 uridium
  (docs/CRAFT.md); the Ether Shard comes from season pass rewards and shop promotions.
- **MA-Nidhogg** - the set `package_event-deal-cannon-ma-nidhogg` in the event shop (for money).
- **Trinity Pass VIP** (purchased): at level 1 - R-Helios or R-Nidhogg, by levels another 848 prisms and 546 Xyralith; +2
  free arena entries a day and +20% damage in Trinity. The free track of the pass - ammunition, COS/THS slugs, refractors.
- **Trinity keys** (shop, price not found) - extra entries beyond the free one; the bot does not spend them (`trinityKeys`
  false).
- Upgrading the cannon itself (up to 20 levels, +0.5% per level) and rerolling attributes - §2; it does not affect quality.

### The fastest way to a better Nidhogg (a plan, 2026-11-30; per-account setting later, a chosen approach)

The main point: **the cannon quality is set by the OS module level, not by the entry difficulty.** Difficulty affects only
how often an item drops and how many per reward (§6). So the module is upgraded on all accounts, and the difficulty of each
is set by the strength of its ship.

A trap: in "Galaxy Gates Trinity" and "Leveling Trinity" `trinityDifficulty` 0 = "the highest opened". As soon as the
module reaches 6, the bot goes to II on all accounts by itself, and weak ones (starters on a Goliath) may die there.
**Before the first module upgrade** weak accounts need difficulty 1.

Strength by a run of 2026-11-30 (Hellfire I, no deaths anywhere): main accounts - 10-11 min; starters - 17-20 min. How hard
II and above are - there is no data, test on one account at a time.

Order:
1. Difficulty 1 for weak accounts (starters) - until the module is upgraded.
2. Upgrade the module at once and without a break: level 6 - 60 prisms (each already has more), then each upgrade right
   after the previous one ends. Up to level ~21 the prisms from daily runs are enough, above that everything waits on the
   upgrade time (8-33 h) - spend Xyralith (9 per run) to shorten it.
3. Every day both free entries available (Sun - both arenas); Nidhogg only on Genome days (Tue, Thu, Sat, Sun).
4. For strong accounts - a higher difficulty once opened: on II cannons ~5% instead of 3%, with III sometimes 2 items. First
   one account tries the new difficulty, watch its HP, time and deaths. No step down was built: the difficulty is never
   lowered by deaths, and no cap is set for weak ships (chosen 2026-12-10, after the starters reached module levels 11–15
   and difficulty III; the module reaches 21 and difficulty IV in about one or two weeks of upgrades) — the first runs on IV
   are watched instead.
5. Trinity keys (extra entries: more prisms and chances) - by decision, if the shop price is worth it; the bot does not
   spend them without `trinityKeys`.
6. In parallel: Ether Shards from the season pass - for the LEG-Nidhogg by the blueprint (10 shards + 30 000 uridium).

### Done (2026-11-30, a chosen approach; not yet checked live)

Rules: the OS module is upgraded on all accounts, all use the highest opened difficulty; from difficulty 2 only MCB-50 is
fired in Trinity; starters like everyone else (until 2026-12-05 they had only LCB-10 and difficulty 1 while they had fewer
than 20 Prometheus; see below). The difficulty is **not lowered** after a death (a chosen setting).

- OS module (`GateModule.moduleCare`, decision - `TrinityModule.next`): for each Trinity window, before entering, the bot asks
  the module tab (`TrinityTrialsUIRequest` 2); the answer `TrinityTrialsDropLevelCommand` (level, next, `costLootId` /
  `costLootAmount`, how much there is, whether an upgrade is running) goes to `WorldSnapshot.Trinity.level`. It pays with the
  same request as the client's "upgrade" and "speed up" buttons (`TrinityTrialsDropLevelOptionalRequest` with the price from
  the answer, the client's `TrinityTrialsUpLevelCostGroup/SkipGroup`): an upgrade only with prisms, speed-up only with
  Xyralith, **never uridium**, even if the server names it. It looks again after the answer, at most 10 steps per window; if
  the tab does not answer twice - it enters without upgrading. The log line is "Trinity: OS module - ..." (level, what was
  paid, the server's answer "accepted"/"refused"; the exact text is the program's log format). Switched off by
  `trinityUpgrade` / `trinitySkip` false (both on by default, in any config with Trinity).
- Difficulty and ammunition: `trinityDifficulty` 0 (the highest opened) in both of the program's configs; `trinityHardLaser`
  MCB-50 with `trinityHardFrom` 2 - on the arena all NPCs get it on top of the NPC table, RSB and SAB
  (`Attacker.forceLaser`); on difficulty 1 - the config's ammunition as before. "Leveling Trinity" since 2026-12-05 (a
  chosen setting: main accounts cleared Genome II and III without losses, HP never below 79%) - like everyone: the highest
  opened difficulty, MCB-50 from II; without MCB-50 (fewer than 200) - the fallback `loot.fallback` UCB-100, MCB-25, LCB-10
  in order. The rule `trinityEasyUntil {prometheus, laser}` (difficulty 1 and only that ammunition while there are fewer
  Prometheus) stays in the code, no longer in the config. The number of Prometheus (on the ship + in the drones, the larger of
  the two configurations) is written by the leveling advisor into `Stats.prometheus` from the site's hangar.
- In the config window (the "Gates" tab, section "Trinity Trials", 2026-11-30): "Ammunition on the arena"
  (`trinityHardLaser`; if not chosen - as in the rest of the config), "...from difficulty" I-V (`trinityHardFrom`), the
  checkboxes "Upgrade the OS module with prisms" and "Speed up the module upgrade with Xyralith". The starter rule
  `trinityEasyUntil` is not shown in the window - only in "Leveling Trinity".
- Not done: the number of Prometheus on main accounts (they do not need it - they have no `trinityEasyUntil` rule).

## 7. How the bot will do it (starter accounts, the folder "Leveling")

**The protocol is already there** (generated from the client): the client's in-game hangar (the window "Warp Controls" =
cannons, refractors, engines, lenses) - not the site: the site's `getHangarList` knows nothing of cannon slots (checked
2026-11-28 on an account's answer: only `lasers`, `generators`, `heavy_guns`, `extras`, `ship_upgrades`).

- `HangarShipEquipmentRequest {shipId}` -> `HangarShipEquipmentCommand` (`hangarId`, `shipId`, `currentConfigId`,
  `shipConfigs[HangarShipEquipmentMsg {cannon[], cannonShield[], laser[] ...}]` and the inventory items
  `HangarShipEquipmentInventoryItem {itemid, lootId, lootType, ...}`) - what stands in each configuration and the cannon's
  id in the inventory.
- To fit: `HangarShipMoveItemsRequest {hangarId, items: [itemid], source "inventory", destination "ship", configId 1|2,
  slotSet "cannons", index, droneId}` - the client does so on a click in the window (`WarpControlsUIMediator.clickItem`); the
  answer is `HangarShipMoveItemsCommand {result, errorMessage}`.

Steps (one at a time, each checked on a starter account with a Nidhogg):
1. **Reading**: once per round the advisor asks the game's hangar and logs which cannons stand in configurations 1/2 and
   whether the inventory has a Nidhogg. It changes nothing. - checks the answer format.
2. **Fitting**: the best-quality Nidhogg (UL -> ... -> C, no design variants) that is not in configuration 1 or 2 -
   `HangarShipMoveItemsRequest` into each one where it is missing; the answer goes to the log; on an error - do not repeat
   more often than once an hour.
3. **Restocking slugs**: with a Nidhogg fitted - COS-D01 for credits from the shop (`ammunition_slug_cos-d01`), as ECO-10 for
   the rocket launcher: when below a threshold - a batch; only from credits above the plan's reserve (`reserveCredits`).
   The thresholds are configurable (a proposal: below 100 - buy 200 = 200 000 credits).
4. **Firing**: in a fight with an NPC, with a Nidhogg fitted and COS-D01 in stock - a slug every 4 s (`useItem`), checked
   against `CannonAttackCommand` from the own ship. Without the Auto Particle Cannon CPU - manually, as a player would.

All of it only on configs of the folder "Leveling" (docs/LEVELING.md "Isolation"); other accounts are unchanged.

## 8. Done (2026-11-28, not yet checked live)

- `GameHangar` (in `WorldFeed`) keeps the latest answers of the game's hangar and counts the shots of the own cannon
  (`CannonAttackCommand` from the hero); `CannonCare`, in every round of the leveling advisor (not in gates and not on a
  Trinity run), does steps 1-2: asks the hangar, fits the best Nidhogg in configurations 1 and 2, and logs a cannons line
  (what is fitted, the game's answer, the number of shots and hits); after the game refuses, a new attempt comes no sooner
  than an hour later; another Nidhogg in the slot is not replaced. It reports `Stats.cannon`.
- Restocking (step 3): in configs of the folder "Leveling" (except "Leveling Palladium", where purchases are off) - COS-D01,
  below 50 - buy 200 (200 000 credits); `modules.buyNeeds` `cannon:nidhogg` - only while a Nidhogg is fitted (`BuyWatch`).
- Firing (step 4): `modules.cannon.slug` in the same configs; while attacking, within 600 of the target, `Attacker` presses
  the slug every 4.3 s (`useItem`), with log lines "Cannon: firing ..." / "Cannon: no slugs ...". Whether it worked is known by
  `CannonAttackCommand` (the counter in the cannons line).
- Live on 2026-11-28: **first starter account** - the game fitted a C-Nidhogg into both configurations ("done", 21:46, at
  the quest giver on 1-8), 200 COS-D01 bought, a slug press - a shot: the server confirmed 25 shots in ~2 min, 20 hits, one
  slug per press - manual firing works without the Auto Particle Cannon CPU. **Second starter account** - three refusals
  (`result` 0, no text), everything sent was right (the active ship's hangar, the cannon free in the inventory, the slots
  empty), the same ship G-Bastion; the refusals came in battle and in flight. Now before fitting the bot waits up to 90 s
  for the end of the fight, retries in 10 min after a refusal, and logs where the ship was.
  A refusal also came outside a fight (2-5, 23:14) - so it is about the place: fitting only at the base station (a chosen
  approach).
- The base station: with no cannon fitted `CannonCare` sets `Stats.stationWanted` (up to 13 min) and waits for the ship at
  the HQ of its base (`LevelWatch.atHomeStation`, up to 12 min); the bot (`StationTrip` in `BotRunner`, in a free window of the
  module) flies to the nearest of x-1 and x-8, to the HQ, and waits there (up to 3 min), with the log "Base station: ...";
  at the HQ the fitting happens after 3 s, then the mark is cleared and the bot returns to work. If it did not arrive in 10
  min - a new attempt in 15 min. A refusal at the station too - the next attempt in 3 hours, not to fly to the base every
  round.
- 2026-11-29 (Trinity after midnight server time, all 14 accounts cleared both arenas on I without deaths): C-Nidhogg - a
  third starter account (Genome, fitted at 01:54 at once, both "done") and a second one for a starter account that had one.
  C-Helios - to two more accounts (not Nidhogg, left alone). That starter account fitted its first Nidhogg at 01:56 right
  after logging in, without a flight to the station: the place is neither confirmed nor refuted. Of two Nidhoggs of equal
  quality the one already on the ship is taken (otherwise the free second one would go into the slots every round).
- Slugs of the first starter account: at 23:43 200 COS-D01 were bought during firing - the credits were debited, the in-game
  counter did not grow and was 0 after a relog; `BuyWatch` forbade restocking for a day. At 22:05 (counter 0, the cannon was
  not firing) a purchase went through. The cause is not found. The chosen approach is to buy during firing too: the
  cannon's slugs are now treated like rockets (`BuyWatch.fired`, no daily ban, the old mark is not read at start), but no more
  often than once in 10 min (`modules.buyLimit`, 200 pieces - ~15 min of fire), so a lost purchase costs at most 200 000
  credits per 10 min.
- Consumption: continuous firing - ~14 shots a minute = ~14 000 credits a minute. If starter accounts run short of credits
  for the plan - limit it (fire only at big targets or less often) - by decision.
- **The best Nidhogg always on the main ship** (a required rule, 2026-12-03): the main ship is the best of the plan's
  `ships` (Goliath while it is the main one; Aegis as soon as there is one). Before, a Nidhogg was fitted to the ship the bot
  flew: at the "Palladium" stage a UC-Nidhogg that dropped after Trinity went onto the Nostromo (a starter ship, 03.12), and
  when the main ship changed the cannon stayed on the old one. Now `CannonCare.steps` in every round: the best Nidhogg of the
  account, wherever it is (of two equal ones - the one on the main ship, then a free one); first all Nidhoggs are taken off
  the ship the bot flies if it is not the main one, and the best from a third ship (the former main one), then the worse one
  on the main ship gives way, then the best is fitted into configurations 1 and 2 of the main ship. Taking off is
  `source "ship"`, `destination "inventory"`, like a click on a cannon in the window; a ship the bot does not fly - as the
  window does for the ship selected in it (the `hangarId` of that ship); all at the base station. Whether the game lets a
  cannon be moved on a ship one is not flying - to be checked by the first answers. If it refuses - such moves wait until
  the bot flies that ship (until the program restarts it does not fly to the station for them); from the ship it flies it
  always takes off, and the worse one on the main ship it takes off only if the better can be fitted at once (the main ship
  is never left without a cannon). Slugs and shots - only when a Nidhogg is on the ship the bot flies (`Stats.cannon`). The
  main ship is looked up in the game by the number of the site's hangar (the answer's `HangarShipEquipmentCommand.hangarId`),
  not by name.
- **The game does not show all ships** (live 2026-12-03): in its ship list ten starter accounts on a Nostromo had one
  `ship_nostromo` - the hangar window sees the ship one is flying and the ones favoured for the quick-select; the main ship
  (Bastion, Aegis) is not there. So at the "Palladium" stage the bot only takes the Nidhogg off the Nostromo into stock, and
  fits it on the main ship when it flies that outside gates and Trinity - on Sunday before Zeta (the cannon round does not
  run on Trinity: a trip to the station would interfere with entering). The best is chosen only among those that can be
  taken (free, on the main ship, on a ship that is visible): the best one on an invisible ship does not take the worse one
  off the main ship - the main ship is never left without a cannon.
- **A fresh look at the hangar before every move, like the client window** (live 2026-12-03): the bot read the hangar, flew
  ~7 min to the station 1-8 and took a UC-Nidhogg off the Nostromo - "refusal (0)" with no reason; the same request made by
  hand from the client (a recording of a manual session: `HangarShipMoveItemsRequest {slotSet "cannons", source "ship",
  hangarId 4460236, destination "inventory", items [id], index 0, configId 1}`, then configId 2) went through - before
  every click the client sends `HangarListRequest` and `HangarShipEquipmentRequest`. Now the bot sends them right before
  every move too.
- **Where cannons can be moved** (observed in play, 2026-12-03): at the bases x-1 and x-8 of its own company and at the
  station 5-2. The flight to the station (`StationTrip`) picks the nearest of the three by portals; on 5-2 - to the OreTrade
  station (99/66), from palladium 5-3 it is a neighbouring map instead of 1-8 / 2-8 / 3-8. "At the station" for a cannon is
  `CannonCare.atStation` (the HQ of its own base within 1 500, or OreTrade on 5-2).

## 9. The road to a LEG-Nidhogg (2026-12-10)

### What dropped on 2026-12-10 (Genome, Thursday)

Trinity runs again (the event was off on 1.12, see §2 "Where to get a Nidhogg"). Every starter account (11) passed the
day's free entry; the run started in the afternoon, not at the server's midnight, because the starters stood on a config
of another folder until then and the daily Trinity starts only from a config of the folder "Leveling". Cannons:

| Accounts | Cannons |
|---|---|
| 11 starter accounts | C-Nidhogg on one; C-Nidhogg and R-Nidhogg on another (two items from one run). Two more starters already had an R and a UC from earlier days; `CannonCare` moved them onto the main ship. |
| 4 main accounts (their runs right after the server's midnight) | UC-Nidhogg on two of them, nothing on the other two |

The OS module the same day (the log line "Trinity: OS module - level N"): starter accounts 11-15 (most 14), main accounts
15-19. Every module is being upgraded one level after another; the prisms held (about 430-1 100) are more than the next
levels ask, so the upgrade time is the limit, not the prisms.

### When MA and LEG can drop

The quality share of a dropped Nidhogg by the module level (§6; the values between the table's rows are an own
interpolation):

| Module level | MA | LEG | When the starters get there (upgrade time from §6) |
|---|---|---|---|
| 6 | 0.1% | - | passed |
| ~14 (now) | ~0.5% | 0 | now |
| 21 | ~1% | 0.05% (the first) | 2.5-3 days (8 h 20 min a level) |
| 31 | 1.6% | 0.52% | about a week more (16 h 40 min a level) |
| 40 | 2.5% | 0.7% | about 1.5 weeks more (25-33 h a level), ~3 weeks from now |

How many Nidhoggs come (own estimate): Genome is open on Tuesday, Thursday, Saturday and Sunday; about 5% of the dropped
items are cannons; so about one Nidhogg a week per account, about 10 a week over 11 starters. So:

- now: an MA about once in 5 months over all starters together; no LEG;
- at module 40: an MA about once a month and a LEG about once in 3-4 months over all starters together.

A drop alone is no plan for MA or LEG.

### Synthesis as a speed-up (own calculation)

Synthesis (Intensify, §2 "Where to get a Nidhogg"): 5 equal cannons of one quality -> 1 of the next. A LEG = 5 MA = 25 EP =
125 R, and every drop of R or better feeds the chain. Counted in R per week for one account at module 40 (about one
Nidhogg a week):

| Drop | Share | In R |
|---|---|---|
| R | 23% | 0.23 |
| EP (x5) | 5.5% | 0.28 |
| MA (x25) | 2.5% | 0.63 |
| LEG (x125) | 0.7% | 0.88 |
| Total | | ~2 R a week |

So one LEG by synthesis in about 60 weeks per account (125 / 2), against 2.5-3 years waiting for a LEG drop alone (0.7% of
one cannon a week): synthesis about doubles the speed, not more. The uridium is small: about 40 000 per LEG through the
whole chain (25 x 1 000 + 5 x 2 000 + 5 000). The limits:

- only within one account: cannons cannot be passed between accounts, so the five equal ones must all be one account's;
- only from R up: a synthesis C -> UC or UC -> R is named by no source used here (the wiki and the forum FAQs list EP, MA,
  LEG, UL); to be checked in the game's synthesis window;
- the fastest LEG stays the blueprint (§2): 10 Ether Shards + 30 000 uridium, the LEG at once.

### What a synthesis needs

In the game:

- 5 cannons of the same kind and quality on one account (5 x R-Nidhogg for an EP), not fitted on a ship (to be checked:
  whether fitted ones are offered);
- the uridium of the step (1 000 / 2 000 / 5 000; for a UL also the "Energy Nidhogg <ship>" bought for money);
- the synthesis window of the client (the FAQ "Intensify", 130017).

In the protocol (the game connection, docs/api/protocol; none of it seen in a recording, none used by the bot yet):

- `SynthesisInventoryRequest` (no fields) - asks what can be synthesised; the server answers `SynthesisInventoryCommand`
  (`equipmentInventoryItems` - the account's items with their ids, `remove`) and `SynthesisListCommand` (`groups` of
  `SynthesisGroupCommand`: `button`, `group`, `moduleList` of `SynthesisModuleListCommand`);
- a recipe is a `SynthesisModuleCommand`: `lootId` (what comes out), `star`, `affectedShip`, `moduleGroupType`, `costs`
  (`SynthesisCostLootCommand`: `lootId`, `amount`, `star`, `certain` - what is spent, cannons and uridium alike);
- the synthesis itself: `SynthesisItemRequest` (`itemIds` - the ids of the 5 cannons, `synthesisId` - the recipe's id).

What is missing for the bot: one recording of the official client opening the synthesis window and doing one synthesis
(`scripts/sniff-session.sh`), to see the recipe ids, whether fitted cannons are offered and the server's answer. Then a
part of `CannonCare` could synthesise on its own: 5 equal ones of R or better on a starter account -> the next quality, and
the best one onto the main ship as now. Not decided yet.
