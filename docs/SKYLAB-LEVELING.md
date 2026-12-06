# Upgrading the Skylab in the account leveling mode

Draft 2026-11-25: what is known about the Skylab (the web and our recon), which order of upgrades is proposed and how to do it in the bot.
Items marked [?] wait for a decision. Related: `docs/LEVELING.md` (the leveling mode), `docs/SKYLAB.md` (what the bot already does with the
Skylab).

## Why

Engines (and later lasers) are enriched with promerium. While there is no Skylab, the ship makes promerium itself: it picks up cargo drops from NPCs and
refines the ore in the cargo (`Refiner`, `docs/LEVELING.md` "Engines"). This is slow and depends on the xenomit in the drops. The Skylab
gives ore and promerium by itself: collectors mine raw material, refineries make prometid, duranium, promerium, seprom from it; a transport
brings it to the cargo. The goal is for the bot on a starter account to upgrade the Skylab by a plan on its own, without getting in the way of buying equipment.

## What the bot already does

- Reads the Skylab page: modules with levels and activity, ore in the storage, whether a transport is on the way, robots (`auth/Skylab.read`,
  in the "Skylab" window).
- Transports ore to the cargo (`Skylab.transport`, `SkylabCare`, `modules.skylab`) and enriches from the cargo (`Enricher`, `modules.enrich`).
- Upgrading modules: **no**; we have not yet seen the request that starts an upgrade (below, "Recon").

## What is known (the web and our recon)

Sources: [Beginners Guide to Skylab](https://board-en.darkorbit.com/threads/beginners-guide-to-skylab.1210/) (forum, 2013 and
2022), [darkorbitwiki.com/skylab](https://darkorbitwiki.com/skylab/) (fan wiki), [Skylab building
guide](https://darkorbit.fandom.com/wiki/Skylab_building_guide) (fan wiki, the page did not open: HTTP 402). These are fan
sources of different years: everything below is to be checked on an account's page.

Modules:

| Module | Key on the page (`construction=`) | What it does |
|---|---|---|
| Base | `baseModule` | no module can be raised above its level; the levels of collectors and refineries depend on it |
| Solar | `solarModule` | the energy limit (forum: 170 at level 1); active modules spend it, above the limit part of them does not work |
| Storage | `storageModule` | capacity of the ore storage |
| Transport | `transportModule` | delivery of ore to the cargo; by the wiki only level 1 |
| Collectors of prometium, endurium, terbium | `prometiumCollector`, `enduriumCollector`, `terbiumCollector` | mining raw material; robots: +1 % for 250 credits or +4 % for 50 uridium, up to 12, live 48 h |
| Refineries of prometid, duranium, promerium, seprom | `prometidRefinery`, `duraniumRefinery`, `promeriumRefinery`, `sepromRefinery` | processing in the storage |
| Xeno module | `xenoModule` | xenomit for promerium and seprom; xenomit is not stored and not sent to the ship: it is spent at once |

Rules (by the sources, to be checked):

- While a module is being upgraded, no ore is mined (wiki).
- Payment is credits and ore, or uridium instead of credits (forum). Finishing instantly costs uridium
  (`subaction=instantFinishUpgrade`, the page script `js/skylab.js`), cancelling is `subaction=abortUpgrade`.
- Modules are switched on and off (`subaction=setActive` / `setInactive`, visible on the page, `construction=...&reloadToken=...`);
  a switched-off one spends no energy.
- How many upgrades at once is not stated.
- Transport: instant dispatch costs 1 250 uridium (forum), ordinary is with a delay; the bot already has both (`fast`).

Cost (wiki, levels 1-10; the wiki's columns are not labelled, which module is which is not checked; time is hours:minutes):

| Lvl | Time | group A: uri / cr / ore | group B | group C |
|---|---|---|---|---|
| 1 | 1:00 | 0 / 0 / 0 | 500 / 5 500 / 50 | 750 / 8 250 / 75 |
| 2 | 2:18 | 1 487 / 16 352 / 707 | 1 189 / 13 081 / 566 | 1 784 / 19 622 / 849 |
| 3 | 3:44 | 2 468 / 27 144 / 2 923 | 1 974 / 21 715 / 2 338 | 2 961 / 32 573 / 3 507 |
| 4 | 5:17 | 3 536 / 38 891 / 8 000 | 2 825 / 31 113 / 6 400 | 4 243 / 46 669 / 9 600 |
| 5 | 6:54 | 4 673 / 51 403 / 17 469 | 3 738 / 41 122 / 13 978 | 5 608 / 61 683 / 20 963 |
| 10 | 15:15 | 11 114 / 122 257 / 197 642 | 8 891 / 97 805 / 158 114 | 13 337 / 146 708 / 237 171 |

Refineries (wiki): level 1 is 1:40 / 750 uri / 8 250 cr / 75 ore, 3:00 / 1 250 / 13 750 / 125, 6:00 / 2 500 / 27 500 / 250
(three refineries in ascending order, which is which is not labelled); level 10 is up to 95 h and 790 000 ore.

A new account (our recon of 2026-11-16, `docs/recon/SHOP-AUCTION.md`): base, solar, storage and the three collectors are at level 1; the
xeno module and the refineries at 0. The storage holds 200 each of prometium, endurium and terbium (the forum says "105 600 of each at the start"; it is
not so for us).

## Order of upgrades (stages A-D, approved 2026-11-25)

The sources advise: base first, then solar, storage; collectors exactly with them (forum: base, solar, storage 2 levels
above the collectors). The forum's path: base -> solar -> storage -> terbium -> endurium -> prometium, round and round up to 10; then prometid and
duranium up to 5; all the main ones up to 15; prometid and duranium up to 10; then promerium, xeno, seprom up to 5; further everything up to 20.

For account leveling the goal is promerium sooner, so the proposal is:

1. **Stage A (ore):** base, solar, storage, collectors of terbium, endurium, prometium: round and round, one level at a time, up to 5.
2. **Stage B (the first promerium):** refineries of prometid and duranium up to 3, the xeno module up to 3, the promerium refinery up to 3; switch on
   the promerium transport to the cargo (`modules.skylab`); the engine enrichment already exists.
3. **Stage C:** the main modules and collectors up to 10, refineries of prometid and duranium up to 5, promerium and xeno up to 5.
4. **Stage D:** as the forum's path: up to 15, then seprom and up to 20.

The bot's rules for any order: the base is always not lower than the others; the solar's energy has a reserve for the enabled modules (otherwise the
next in the queue is the solar); one upgrade at a time [?]; while a collector is upgraded its mining stops: take that into account.

## Money (decisions 2026-11-25)

- Credits for the Skylab come **after equipment**: an upgrade only if the credits suffice above the plan's reserve (30 000) and above the price of the
  current equipment purchase. Checked 2026-11-25 21:41: with 223 320 credits and the goal "scalpel II" (300 000) the Skylab
  and the dispatch wait; this was left so: all the scalpels first.
- Urgent for uridium: **only the refineries of promerium and seprom**, and only if more than 800 000 uridium stays on the account after payment.
- Robots on the collectors for credits (250 per +1 %, up to 12, live 48 h): **yes**.
- Dispatch: 2 collectors for credits when there is a credit reserve (`docs/LEVELING.md` "Dispatch").

## Done (2026-11-25)

- `auth/SkylabUpgrades`: module levels, the price of the next level (credits, ore, minutes, urgent in uridium), the upgrade in progress
  (`progress_timer_<module>`), collector robots, the token; an upgrade is a page link (`subaction=upgrade|instantUpgrade`), a robot is
  `ajax/skylab.php command=buySkylabRobot type=1`.
- `plan.json` -> `skylab`: stages A (the main modules and collectors up to 5), B (prometid, duranium, xeno, promerium up to 3), C (up to 10; prometid,
  duranium, promerium, xeno up to 5), D1 (up to 15; prometid, duranium up to 10), D2 (promerium, xeno, seprom up to 5), D3 (everything up to 20).
- `SkylabPlanner` (a pure function): one upgrade at a time; the first unfinished stage, in it the lowest module (in the
  stage's order); not above the base: the base first; ore from the Skylab storage; credits after the reserve and the current equipment purchase;
  urgent only for promerium and seprom, if more than 800 000 uridium stays after payment.
- In the advisor's pass (`LevelWatch.skylab`): the decision and the upgrade go to the leveling log ("Skylab: ..."), checked by the page after
  the request; robots on the collectors cost 250 credits each, up to 12 per collector, from the same free credits.
- Not done: the solar's energy limit (not found on the page; if an upgrade does not start, look at the log), the promerium transport to the
  cargo (`modules.skylab`) once there is promerium in the storage.

## How to do it in the bot

1. **Recon (read only).** Save the account's Skylab page (`scripts/site-recon.sh <account>
   "indexInternal.es?action=internalSkylab"`) while the account is out of the game: the upgrade buttons of every module, the price of the next level
   (credits, ore, uridium), the time, the energy, the solar's limit, the request that starts an upgrade (link or form, `subaction=...`),
   what is seen during an upgrade (the timer). Write it into `docs/recon/` and here.
2. **Parsing.** `auth/Skylab.Info`: for a module, the next level, the price (credits, ore by kind, uridium), the time, whether an upgrade is on
   and how much is left; energy: the limit and the consumption. Tests on a saved page (secrets masked) or on an invented copy.
3. **The plan as data.** `plan.json` -> `skylab`: the stages as above (module -> target level), the order inside a stage, the rules (the base
   not lower than the others, an energy reserve).
4. **The planner as a pure function** (`orbit.bot.level.SkylabPlanner`): from the Skylab's state, the money and the plan, the next upgrade
   or "wait" with a reason (an upgrade is on, few credits/ore, the base is in the way, not enough energy -> the solar).
5. **Execution** in the advisor's pass (`LevelWatch`, every 30 min and at once after an upgrade ends): the request that starts an upgrade as
   the page does it, re-read the page: the upgrade is on; everything goes to the leveling log. First as advice in the log, then in action, after approval.
6. **Transport and enrichment:** when the Skylab has promerium, switch on `modules.skylab` (promerium to the cargo) in the leveling configs;
   raw material for the ship's own refining is then not kept.
7. **Live checks:** the first upgrade of the base module: the price is charged, the timer runs, after the end the level has grown.

## What is needed from the owner

1. The order of stages A-D: agreed (2026-11-25).
2. The share of credits for the Skylab against equipment and the auction; uridium for the Skylab: yes/no; robots for credits: yes/no.
3. The recon of the Skylab page: agreed (2026-11-25).
