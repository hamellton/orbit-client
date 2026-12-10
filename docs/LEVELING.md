# Leveling an account from scratch to Prometheus lasers

Goal: the bot, on its own, leads a new account from level 1 to the full set of "Prometheus" lasers.
v2 (2026-11-25): decisions on the ship, equipment, auction, configs and log. Price facts — `docs/recon/SHOP-AUCTION.md`.
Open defects of the mode found by the code review of 2026-12-09, with the order to fix them: `docs/LEVELING-REVIEW.md`.

## Rules

- **All starters are the same** (rule of 2026-12-01). A rule for quests or leveling introduced for one group of starters
  (MMO, EIC) is applied to all at once: in the configs "Leveling MMO Quests", "Leveling EIC Quests" and "Leveling VRU
  Quests" identically (the quest module settings in the three configs match — `ConfigFoldersTest.allStartersFollowTheSameQuestRules`).
- **Do not break what already works.** Leveling only chooses a config and spends money; fighting, collecting, quests, safety, palladium,
  Skylab, enrichment — existing modules with their logic unchanged. The new code is separate classes (`orbit.bot.level`); in the old code —
  only the hook-up. An account not on a leveling config works exactly as before.
- **Everything through configs.** The leveling configs are the program's built-in folder "Leveling" (like "Default": closed for editing, a
  copy can be made). The leveling mode is on when the account's config is from this folder. The plan (goals and order) is also a built-in file
  (`orbit/bot/level/plan.json`), not editable in the window.
- **Hidden detailed log.** Every action of the mode (account snapshot, decision and reason, purchase, bid, config change, check
  after a purchase) goes to `logs/leveling-<account>.log` (logger `orbit.level`, not to the window or the journal): to analyse what the bot did and
  why. These lines are not in the interface.
- There is no money at the start: everything for credits first, uridium accumulates. **The first purchase for uridium — G3N-7900 engines (2 000 uridium each)**
  (chosen 2026-11-16).
- Every spending goes to the leveling log: what, for how much, why, which goal. The ammunition reserve (the config's purchase list) is not touched.
- An "advisor" first: the bot writes to the leveling log what it would buy, without buying or changing anything; purchases are switched on step by step once
  approved.

## Decisions (2026-11-25)

- **Goal and subgoals.** The main goal is Prometheus; before it — a chain of subgoals, each with its own "done" condition (below). The bot always knows
  the current subgoal, what it lacks and how to get it.
- **Ship.** Nostromo for credits until there is a Goliath; Goliath — from the auction as soon as possible (the main goal of the auction).
- **Lasers.** At once the best credit lasers of the shop — "Spectral Scalpel II" (300 000 cr). In parallel — bids at the auction for LF-3 and shields (SG3N-B02);
  this is not the main auction priority.
- **Ship generators and drones.** Config 1: on the ship all generators are engines, in the drones — damage (lasers). Config 2: on the ship
  all are engines, in the drones — shields. The ship's lasers — in both configs.
- **Auction budget.** Free credits are distributed among the needed items (by plan priority), so that there is always enough for
  buying ammunition.
- **Auction tactics.** Bid at the end of the hourly auction (fewer people manage to outbid). After a bid the bot watches the lot;
  outbid — it evaluates again and bids if the resources suffice.
- **After the auction.** What was won goes at once onto the ship or into the drones, by the plan of configs 1 and 2.
- The account for trying it out is a new account from the vault.

## Subgoals (plan v1, `bot/src/main/resources/orbit/bot/level/plan.json`)

The order is by number; the bot works on the first unfinished one. A subgoal becomes unfinished again if its condition stopped
holding (a new ship with more slots — G1 again: lasers onto it). The auction runs in parallel with any subgoal.
The plan's reserve: 30 000 credits (ammunition), uridium — no reserve.

| № | Subgoal | Done when | Shop purchase | Auction |
|---|---|---|---|---|
| G1 | "Spectral Scalpel II" lasers | all laser slots in configs 1 and 2 — Scalpel II or better (LF-3…LF-5, Prometheus) | Scalpel II, 300 000 cr | LF-3 |
| G2 | Nostromo | there is a Nostromo, a Goliath of any design or an Aegis | Nostromo, 195 000 cr | Goliath Bastion, Goliath, Veteran, Exalted, Enforcer |
| G3 | G3N-7900 engines | all generator slots in configs 1 and 2 — G3N-7900 | 2 000 uri each | G3N-7900 |
| G4 | Flax drones — up to 6, for credits before the P.E.T. (config 1 — lasers, config 2 — shields) | at least 6 drones (`general.drones`); do not take more than 6 Flax; equipping — "Drones" below | Flax, 100 000 cr | — |
| G4a | Lasers into the drones of config 1 — SLL-02 for credits, a laser per place (in parallel, after G1) | the places of all drones (Flax 1, Iris 2) in config 1 are filled with LF-4/LF-3/SLL-02 (slot set `drones`, `SiteHangars.withDrones`) | SLL-02, 300 000 cr | — |
| G4b | Shields into the drones of config 2 — SG3N-A03 for credits, a shield per place (better B02, S8) | the drone places in config 2 are filled with B02/B01/A03 | SG3N-A03, 128 000 cr | — |
| S12 | Auto Particle Cannon CPU — the cannon fires by itself when attacking with lasers (in parallel, after G1) | there is `equipment_extra_cpu_rg-sl`; buy only with uridium above 300 000 and with a Nidhogg in place (chosen) | 25 000 uri | — |
| G5 | Goliath | a Goliath of any design (Bastion, Veteran, Exalted, Enforcer…) or an Aegis | 50 000 uri | Goliath Bastion first, then Goliath and other designs |
| G6 | 8 drones: Iris | at least 8 drones; with no free place for an Iris — sell one Flax | Iris, 15 000 uri | Iris |
| G7 | LF-3 | all lasers — LF-3 or better | 10 000 uri | LF-3 |
| G8 | Aegis Elite or Aegis (heal) | there is an Aegis, Aegis Elite or Aegis Veteran | Aegis, 80 000 uri | daily: Aegis Elite, Aegis, Aegis Veteran |
| G9 | Level 17 — BL maps (palladium 5-3 is open from 12) | level ≥ 17 (BL opens from 17, mission 117041) | — | — |
| G10 | Zeta | no check yet (keys, UCB-100) | — | — |
| G11 | Blacklight | no check yet (Rinusk, RSB-75) | — | — |
| G12 | Prometheus | all lasers — Prometheus (`equipment_weapon_laser_pr-l`) | assembly: 75 keys, 2 500 RSB-75, 15 000 UCB-100, 6 000 Rinusk per cannon | — |

Side goals (`"side": true`) are written by the advisor next to the current one ("meanwhile: …"); they do not hold the chain and are taken when they come up:

| № | Goal | Done when | How |
|---|---|---|---|
| S1 | Solace | there is a Solace or a Solace Plus | assembly, as soon as the materials suffice: high-frequency cable ×10, microtransistors ×1, nanocapacitor ×8 (event only, once; `docs/CRAFT.md`) |
| S3 | Auto-repair processor | there is `nc-rrb-x` | hourly auction |
| S4 | Slot expander SLE-04 (+10 places) | there is an SLE-04 (since 2026-11-26: SLE-02/03 below it do not count) | hourly auction |
| S5 | Rocket launcher Hellstorm-2 | there is `hst-2` | hourly auction |
| S6 | Auto rocket launcher (auto-rocket processor) | there is `arol-x` | hourly auction |
| S7 | Rocket launcher autoloader ("Rocket launcher" processor) | there is `rllb-x` | hourly auction |
| S8 | SG3N-B02 shields into the drones of config 2 | 8 pieces | hourly auction |
| S9 | Repair robot REP-4 (hull in 90 s) | there is `rep-4` | hourly auction |
| S10 | ROK-T01 (double rocket launch speed) | there is `rok-t01` | hourly auction |
| S11 | G3X-CRGO-X (cargo bay ×2) | there is `g3x-crgo-x` | hourly auction |
| S2 | Citadel or Citadel Elite — for the future (a big hold) | there is a Citadel, Citadel Elite or Citadel Veteran | daily auction |

S3–S7 — chosen 2026-11-25: "everything for the ship" from the auction, in this order (S2 — after them). "There is" — the `has` check:
the item stands on the active ship or lies in the storage. Layout: extensions — SLE-04…02 first (they give slots), REP-4…1,
auto-repair, "Rocket launcher", auto-rocket, G3X-CRGO-X, ROK-T01, JP-02, JP-01; heavy weapons — Hellstorm-2, Hellstorm-1.
SLE-04, REP-4, ROK-T01 and G3X-CRGO-X at the auction — added 2026-11-26 (the items were found by the lot descriptions of the
hourly auction: "freeing 10 places", "in 90 seconds", "doubles the launch speed", "molecular compression").

Ships by the decision of 2026-11-25: a Goliath with a design counts as a Goliath, at the auction Bastion is first; until there are
materials for Solace — Aegis Elite (better) or Aegis for the heal; Vengeance is not needed. Drones: Flax can be sold (2026-11-25);
take no more than 6 Flax. Before a bid or buying an Iris the bot checks whether there is a place for the drone; if not — it sells one Flax (one for
each Iris). How the site sells a drone (the request, the sale price) — to be recorded when the first Flax appears.

A subgoal "no check yet" is not skipped by the advisor: it writes that it cannot check it, and goes no further.
The best laser for credits is "Spectral Scalpel II" (300 000 cr): stronger than MP-1 and Scalpel I, weaker only than the uridium LF-3 and above (chosen 2026-11-25).

Prices and where the facts come from — `docs/recon/SHOP-AUCTION.md`; the Prometheus recipe — the journal of one account (assemblies of 20.10, 03.11, 04.11).

## Plan v2: parallel tracks and the "Palladium" stage (decision of 2026-11-26; not in code yet)

This is how the bot should move on; `plan.json` and the advisor are reworked for it as a separate task. Until then plan v1 above applies
(with what is already done: Flax for credits "in another currency", the Flax ceiling 800 000, Iris at the auction from any level).

### What changes in the order of goals

1. **Drones are not links of the chain but a track parallel to it.** It starts as soon as all lasers for credits are in place (G1 —
   "Spectral Scalpel II" in all slots), and runs beside the uridium chain (P.E.T., the collector mechanism, "Moth"):
   - Flax for credits — up to 6 (price ceiling 800 000, as now);
   - Iris — at the auction all the time, in parallel with Flax, not after them;
   - as soon as there are 8 drones and a Flax among them: sell one Flax and win an Iris instead, one by one, until the Flax
     are gone (8 Iris is the track's goal).
   **Done 2026-11-26:** G4 (Flax) and G6 (8 Iris) in `plan.json` are side goals (`side`); drones from the site by kind lie in the state's
   storage (`drone_flax`, `drone_iris` — `SiteHangars.hangar`), G6 — "there are 8 `drone_iris`" (before — 8 drones of any kind);
   Flax is bought by the advisor "in parallel" (`Advisor.sideBuy`: after G1, the first side goal with a credit purchase;
   it does not touch uridium — that is for the chain), with a ceiling of 800 000; with 8 drones with a Flax among them the round sells the weakest Flax
   (`LevelWatch.sellFlaxForIris`, `Hangars.sellDrone`: `inventory.php action=sellDrone`, the drone's `itemId`, `quantity` 1 —
   the format from `inventory.swf`, check the first sale by the line "drones: sold Flax …"); the line "drones: total N, Flax N,
   Iris N" — every round.
2. **G7 LF-3 in all lasers is a side improvement, not a link of the chain** (done 2026-11-26: G7 is `side`). Bids for LF-3 run in parallel, like other
   side goals (S…), and hold nothing.
3. **Before G8 (Aegis), G9 (level 17), Zeta and Blacklight — a new "Palladium" stage** (below). The order after it:
   G8 Aegis → G9 level 17 → Zeta → Blacklight.

### The "Palladium" stage: why

Palladium is extra energy for Zeta: 15 palladium = 1 extra energy, one Zeta ≈ 1 500 extra energy. At least
3 625 keys to the green chests are needed — 35 "Prometheus" lasers × 75 keys = 2 625 and a reserve of 1 000 (the golden chests in
the Zeus promotion, Apis and Zeus parts; the chosen setting, 2026-12-10). With one
Zeta on Sundays 50 keys → 3 625 keys ≈ 73 Zeta ≈ 109 000 extra energy ≈ 1 630 000 palladium. So the bot
works on palladium for a long time, and the P.E.T. there collects all the time with the collector mechanism and burns fuel — uridium is needed for the fuel.

### The "Palladium" stage: subgoals in order

| № | Subgoal | Done when | How |
|---|---|---|---|
| PD1 | Nostromo — a ship of its own for palladium | there is `ship_nostromo` | shop, 195 000 credits (7 lasers, 10 generators, 3 extensions) |
| PD2 | Nostromo equipped separately from the Goliath | on the Nostromo in configs 1 and 2 — engines in all generators; shields in the drones; extensions — a set of its own of everything won at the auction (S3–S11) | own items for the Nostromo, so as not to take everything off the Goliath and put it on the Nostromo each time |
| PD3 | Vengeance — empty, to park at 5-2 | there is `ship_vengeance` (any) | win at the auction; no need to equip |
| PD4 | A uridium reserve for the P.E.T. fuel | uridium ≥ 50 000 (was 200 000–300 000, changed 2026-12-01) | accumulate before switching to palladium |
| PD5 | The P.E.T. on the Nostromo collects resources | the P.E.T. in the Nostromo's hangar has the resource collector mechanism (G-AR, level 3 — G3b), the collection mode, fuel is topped up | the P.E.T. layout on the site + the P.E.T. mode in the palladium config |
| PD6 | Hangars for palladium at 5-2 | Vengeance stands at the station 5-2 (it enters to sell palladium), Nostromo is the collecting ship | on the Goliath fly to the station 5-2, there do a ship warp (SW) to Vengeance, then a SW to Nostromo (see the questions) |
| PD7 | Work on palladium | the green keys and the Prometheus lasers owned (75 keys each, 35 at most) make 3 625 (≈ 73 Sunday Zeta; changed 2026-12-10, see «Palladium: wanted or not» below) — or decided otherwise | the config "Leveling Palladium" — a copy of the regular palladium config in the folder "Leveling" (read-only, cannot be changed, like other leveling configs) |

After PD7 — G8 Aegis, G9 level 17, Zeta (needs "Moth", G3c), Blacklight.

### Done: PD1–PD3, the Nostromo set (2026-11-26, not started yet — a restart when everything is ready)

- PD1: the `plan.json` goal "Nostromo" (side, a ship, shop 195 000 credits) stands before G4 — the advisor buys it
  "in parallel" for credits (`Advisor.sideBuy`) before Flax (a Flax at the price ceiling does not block the purchase).
- PD3: "Vengeance" is a side goal with an auction (`ship_vengeance`; any Vengeance counts).
- The set — `plan.json` → `palladium` (`PalladiumKit`): extensions (SLE-04, REP-4…2, auto-repair, RLLB-X, AROL-X,
  G3X-CRGO-X, ROK-T01), G3N-7900 engines (after G3a — P.E.T.; price 1 900 uridium), shields into the drones in both configs.
- Each round (`LevelWatch.nostromo`): of what is in `kitAuction` the account has fewer than two — auction bids (goals "PD2 …"
  are added to the plan and to the auction flow too, `LevelPlan.withGoals`); the Nostromo hangar is laid out from the storage (things
  on the main ship are not taken), its drones — with shields; after the P.E.T. — topping up engines with free uridium and laying them out.
  The log line "Nostromo: hangar N, slots …; still needed from the auction …; moves M (done K); engines lacking N".
- The Nostromo hangar is not stripped by the offline layout before switching ships (`fitOffline`), the Nostromo does not become the main ship.
- The main ship first (2026-11-26, after an error on one starter): the Nostromo takes from the storage an extension only of a kind that already
  stands on the main ship; an extension on the Nostromo of a kind the main ship does not have is taken off — the main ship takes it.
  What happened: SLE-03 was taken off for a won SLE-04 — the places became 3, the site threw AROL-X, RLLB-X, G3X-CRGO-X
  into the inventory, the Nostromo took them; now they will return to the main ship.
- The Nostromo's moves are like the main ship's: in the game the site changes a hangar only at the base station ("A station with a hangar…"), so at
  the station — at once, otherwise a re-entry and an offline layout (`fitOffline` → `nostromoMoves`: first the Nostromo gives up what is not its own,
  then the main ship is laid out and takes it); things of the main ship on the Nostromo — a re-entry at once, the rest — after waiting.
  The engines are laid out out of the game too: whether they are due (the P.E.T. goal done) is read from the site's hangars
  (`LevelWatch.enginesDue`; an "owned" goal needs no level or money from the game), the same in the game and out of it on any
  computer. Before 2026-12-06 the pass out of the
  game always left the engines out: the round in the game saw 13 engine moves and asked for a re-login, the pass out of the
  game found 0 moves, so an account farming away from the base station re-logged every two hours and never began the palladium stage.
  From 2026-12-06 to 2026-12-10 the flag was remembered from the round in the game in `local/leveling-engines-<account>.txt`;
  a lost file or another computer then left the engines out again, so it is read from the site since. The file is no longer
  read or written
  out. A pass by the base station that leaves moves undone (the ship flew on) asks for the re-login at once: before, such a
  pass cleared the wait and it began again, so a ship farming on a map with its base station never got the layout.
- In the round the Nostromo goes first: what it gave to the main ship (at the station) is re-read and put on the main ship in the same
  round, not half an hour later. A change of the expander (`FitPlanner.kind` "sle") — after it the hangar is re-read and what the site
  threw into the inventory because the places fell is put at once (`LevelWatch.fitMain`, in the game and offline).
- The layout (`FitPlanner`, both: the main ship and the Nostromo): extensions — one of each kind; repair robots —
  one kind (the best), slot expanders — one kind; an extra of the same kind is taken off even with free places.
- The expander takes one of the ship's own places itself. If all of them are occupied, the site does not place it, and no processor
  after it ("This item cannot be placed in this slot"). It happened on 2026-11-29 with two starters (G-Veteran,
  3 own places occupied by REP-4, NC-RRB-X, RLLB-X). Now `FitPlanner` first takes off the worst of the standing extensions,
  then puts the expander, then the other processors and returns the removed one last. The expander always goes first.
- An offline layout that placed nothing (the site refused everything) delays the next re-entry for equipment
  by 3 h (`LevelWatch.FUTILE_AT`, log "the previous re-entry placed nothing"). Before that two starters from 01:58 to
  17:30 re-entered every ~4 min and were in the game half an hour out of an hour.
- To check live: moves into an inactive hangar during play (the site might not allow them — then only offline).

### Done: the G-AR level 3 collector mechanism (G3b, PD5; 2026-11-26)

- It is a single item — `equipment_petgear_g-ar1`, the level is chosen on purchase (the shop tab `PetGear`: `isLevelSetable`,
  `levelGrades [1,2,3]`, `maxLevel` — up to which level the current P.E.T. allows, prices by level in `levelItemShopData`:
  2 500 / 6 000 / 17 500 uridium); the purchase form has the field `level` (`Shop.purchase(…, level)`). G-AR2/G-AR3 do not exist as separate
  items — the plan earlier had a guessed `g-ar3`.
- G3b: buying `g-ar1` for 17 500 uridium, level 3 only (`LevelWatch.GEAR_LEVEL`); while the shop gives lower — "on sale
  only up to level N (the P.E.T. is still small) — waiting". Done — when the account has a level 3 mechanism anywhere: the state
  carries it as `equipment_petgear_g-ar1@3` (level = the site's LV + 1; check on the first bought one by the line "collector
  mechanism: … level N"). G3c "Moth" waits for it too (`needs`).
- PD5: in the Nostromo round a level 3 mechanism (from the storage or already there) is put into the P.E.T. of the Nostromo hangar in both configs
  (`move` with `target "pet"`, `slotset "gears"`, `LevelWatch.collectorGear`); the P.E.T. mode and fuel — from the palladium config.

### Done: PD4, PD6, PD7 and palladium accounting (2026-11-26; not rebuilt)

- PD7: the config "Leveling Palladium" (`config/…/leveling/Leveling Palladium.json`, read-only) — a copy of the regular palladium
  config: module PALLADIUM, 5-3, its zones, NPCs, the formation "X"; differences — its own description, a P.E.T. with fuel top-up
  (`buyFuel: true`, the mechanism `AUTO_RESOURCE_COLLECTION` as it was), collection/selling hangars 0 (the bot takes them itself). On this
  config `LevelGear` does not put the P.E.T. into passive mode.
- PD4: the stage begins only when everything is ready (`LevelWatch.nostromo`, line "palladium: the stage is not ready yet — missing: …"):
  the auction set, the Nostromo layout, the Nostromo engines (after the P.E.T.), the collector mechanism in the Nostromo's P.E.T. (both
  configs), Vengeance, uridium ≥ 50 000 (`palladium.uridiumReserve`; until 2026-12-01 — 200 000).
- PD6 (`PalladiumStage`) — through the SW, the game's ship warp (not a hangar change on the site with leaving the game): Nostromo and Vengeance
  are marked as favourites on the site (`inventory.php action=setFavourite`, `params {hangarId, activate}` — only the favourites
  are in the SW window; `LevelWatch.favourite`, by `shipInfo[].fav` of the hangar list); the pair "collecting — Nostromo, selling —
  Vengeance" is written to the account settings (`local/accounts.json`, read by the palladium module and every login); the bot on pause
  (flight and repair go — they are before the pause in the loop) flies by order to 5-2 and into its station; there — the SW to Vengeance, on it — the
  SW to Nostromo (Vengeance stays at the trader), on the Nostromo — the config "Leveling Palladium", the pause lifted. The SW
  (`PalladiumStage.warp`, by the client of 2026-11-18 `WarpWindowMediator` and a reference bot's `ShipWarpProxy`): the window — like a menu button
  `UIButtonTriggerRequest{itemId "ship_warp"}`, the server sends `ShipWarpWindowCommand{isNearSpacestation, ships[ShipWarpModule
  {shipId, typeId, hangarId, mapId, uridiumPrice, voucherPrice}]}`; the warp — `ShipWarpRequest{shipId}`, the reply
  `ShipWarpCompletedCommand{currentShipLootId}` or `ShipWarpNotAllowedCommand`. At a station the SW is free, far away — uridium
  or jump vouchers: the bot warps only for free. The phase — in `local/palladium-stage-<account>.json` (after the program restarts it
  continues from it); if the ship did not become new in 5 min — the SW again. While the stage runs — no switching to the "best
  ship", the strategist does not change the config (in the RUN phase it holds "Leveling Palladium"), the offline layout does not strip the hangars.
- Accounting and the stage's end (changed 2026-12-10): each round in the RUN phase the stage ends when it is no longer wanted
  (below: the green keys, the server's own counter `0|A|BK|n`, `PalladiumStage.GREEN_KEYS`, with the Prometheus lasers owned reach
  3 625). The keys are the stage's purpose (the "Prometheus" lasers, the golden chests): a Sunday Zeta gives 50. The server's count does not depend on sessions, unlike the summed energy (lost between the last round and a relogin). No
  leveling config collects the chests that take green keys (`PIRATE_BOOTY`, `PIRATE_BOOTY_GOLD` off), so the count only grows; the
  end is never marked inside a gate (the Sunday Zeta is finished first) and DONE is kept in the stage file. The session's extra
  energy (`rewards.extra_energy`, 15 palladium = 1) is still added up for the log; it ends the stage only when `keysTarget` is 0
  (`energyTarget` 75 000). The line "palladium: green keys N of 3625; extra energy per stage M of 75000 (≈ P palladium)". After
  DONE the strategist leads again and the round sends the account to its best ship (the Goliath) from the Nostromo.
- The stage is read from the account, the file only remembers the phase:
  every round checks the account on the site and in the
  game (the Nostromo, its layout and engines, the Vengeance, uridium, the active ship) and starts the stage from that, so an account
  started on another computer or without its stage file gets the stage from the first round (1.5–2.5 min after the login).
- **Palladium: wanted or not** (2026-12-10). Whether the stage is wanted is decided each round from the account alone, never
  from the stage file (`PalladiumKit.wanted`, `PalladiumStage.settle`): it is wanted while **the green keys held + 75 × the
  "Prometheus" lasers owned < 3 625**. The account is to have 35 lasers (`palladium.prometheusTarget`), each takes 75 keys
  (`palladium.keysPerLaser`) — 2 625, and 1 000 keys are kept beside them (`palladium.keysReserve`); `keysTarget` = 3 625 is
  derived from these three. The lasers are counted wherever they are (any hangar, a drone, the inventory), at most 35.
  A key spent on a laser leaves that sum as it was, so crafting the lasers never sends the account back to the palladium; keys
  spent on anything else do. With all 35 lasers owned only the reserve is kept: fewer than 1 000 keys — wanted again. Each round,
  before the stage's own
  steps:
  - not wanted, not begun — marked passed, the account is never sent to 5-2 (an account moved here, a lost file);
  - wanted again after it was passed — back to "not begun", the round starts it when everything is ready;
  - wanted, not begun, and the account already flies the Nostromo while a better main ship and the Vengeance stand in its
    hangars — the stage was running on another computer's file: it runs on (phase RUN, the pair written to the account
    settings, the config "Leveling Palladium"), without the travel to 5-2 and the switches again;
  - running — ended in the RUN phase when it is no longer wanted (never inside a gate).
  Keys not told by the game yet — nothing changes. The log: "palladium: green keys N, Prometheus P of 35 (75 keys each,
  3625 keys in all) — stage passed already, not starting it" / "— stage wanted again" / "…, on Nostromo — stage running".
  The phase file `local/palladium-stage-<account>.json` keeps only the phase between two rounds (the travel and the switches
  take minutes) and the energy count for the log; its DONE is recomputed every round.
- To check live: the first SW (the window, price 0 at the station, the server's reply); that the SW ship appears at the station 5-2.

### What the bot needs (when we get to it)

- the advisor: tracks (the uridium chain, drones, side goals) instead of a single chain; selling Flax for Iris with 8 drones;
- the layout of the second ship (Nostromo) with its own items, in both configs, and the P.E.T. with the collector mechanism on it;
- switching by stage: the "best ship" is now by the list `ships`; at the "Palladium" stage the ship is the Nostromo, the parking — Vengeance;
- the move and the SW at 5-2 as one scenario; the config "Leveling Palladium" among the program's "Leveling" configs;
- the strategist: switching to palladium only with the PD4 uridium reserve, the counter of collected palladium towards the PD7 goal.

### Answers (2026-11-26)

1. The SW is a game function of ship warp (not just a hangar change): a ship from the favourite hangars (on the site) is carried to
   the player, free at a station; Vengeance stays parked at the station 5-2, the bot switches to the Nostromo there.
2. The drones are one for the whole account; what lies in the drones is its own for each hangar: the Nostromo hangar has its own shields in the drones.
3. A second set of engines for the Nostromo (10 × G3N-7900 ≈ 19 000 uridium) — after the P.E.T.
4. Pirate maps 5-1…5-3 — from level 12, together with 4-5; one gets there only through the portal on 4-5, the jump processor does not
   take there (level FAQ on the game forum and fan guides; the sources are old, check on the first entry). For the five 13 —
   palladium is open, the "Palladium" stage stands before G9; G9 is level 17 for the BL maps, not palladium.
5. The stage goal for now is whole: 75 000 extra energy (≈ 1 125 000 palladium). Later split the stage: collect less, go to
   Zeta and return to palladium in a circle. Galaxy Gates (Zeta) — only on Sundays: only on Sunday the game gives a
   double gate reward, that is twice as many keys from Zeta; on other days — palladium.

## The farming stage, the level 2 collector mechanism, "Moth" up to level 3 (decision of 2026-12-01)

Quests take too long when the ship is already built; waiting for the level 3 collector mechanism (P.E.T. 8) does too.

- **The farming stage** (`Advisor.farmStageMissing`, `Strategy`): level 12 or higher and ready G1 (credit lasers in all
  ship slots), G3 (G3N-7900 in all generators), G4a (a credit laser in each drone) and G6 (8 Iris) — the strategist no longer
  takes quests, but sets "Leveling <faction> x-6" and "x-7" in turn, 2 h each (`Strategy.FARM_TURN_MS`): Kristallin and
  Kristallon, bosses — do not hit, the rest as in x-3. While not ready — in the leveling log "farming stage (x-6/x-7 without quests): not
  yet — …". The "Palladium" stage and the daily Trinity, when they hold the account, are more important.
- **G3b — the level 2 collector mechanism** (`equipment_petgear_g-ar1@2`, 6 000 uridium, with P.E.T. 4), right after the P.E.T.; level 3 is
  accepted too. The purchase level is written in the plan item after "@" (`LevelWatch.buy`); without it — level 3, as before.
- **G3c "Moth"** — after the level 2 (or 3) mechanism (`needs` — any of a comma-separated list, `Advisor.needs`).
- **G3d — the level 3 collector mechanism** (17 500, with P.E.T. 8) — after "Moth".
- The "Palladium" stage accepts the level 2 mechanism (`palladium.collectorLevel` 2). Into the Nostromo's P.E.T. the best of
  what is available is put; a bought level 3 replaces level 2 (level 2 is first taken off the P.E.T., `LevelWatch.collectorGear`).
- Palladium 5-3 is open from level 12; the heading of G9 is corrected ("Level 17 — BL maps").
- The other conditions for starting palladium are as before (PD4): the Nostromo set, Vengeance; the uridium reserve for the P.E.T. fuel —
  50 000 instead of 200 000 (`palladium.uridiumReserve`, chosen 2026-12-01: palladium right after the level 2 mechanism).
  Zeta on Sundays is not done yet (see "Answers (2026-11-26)", item 5).
- Isolation: only the leveling mode (the strategist, the advisor, `plan.json`, the configs of the folder "Leveling", `LevelWatch`).
- **Foreign ore on palladium** (live 2026-12-01): the hold belongs to the pilot, not the ship; after the SW the Nostromo came with the ore
  of the main ship (prometium 678, promerium 880, duranium 880, free −329) and did not take palladium. A new setting of the palladium
  module `modules.palladium.sellOres` (off by default — regular palladium configs change nothing; on in "Leveling
  Palladium"): a full hold with ore from `collect.sellOres` also leads to the selling ship at the trader 5-2, and it sells it
  together with the palladium. Ore that is not in the prices of the 5-2 window does not count (if the 5-2 trader does not take it — check by the first
  sale: the CargoCare lines "Selling prometium …"). Checked 2026-12-01 23:18: Vengeance at the 5-2 trader sold
  2 438 units of foreign ore for 385 180 credits and returned to the Nostromo.
- **The collector mechanism in the Nostromo's P.E.T. — also only at the base station or offline** (live 2026-12-01, two starters on 2-6:
  the site "A station with a hangar at…", palladium did not start): in the game far from the base —
  and it is put offline (`nostromoMoves`) — a re-entry at once, without waiting 10 min for the station (a farming ship is never at the
  base); at the station — at once in the game. It waits only for an existing mechanism.
- **The ships of the "Palladium" stage are not the plan's ship** (live 2026-12-02): the advisor looked at the active ship and on the empty
  slots of Vengeance bought 7 "Spectral Scalpels II" (2 100 000 credits) at every sale (on eight starters);
  the offline layout at every ship change stripped the Nostromo and dressed Vengeance (~66 moves, ~5 min each
  way — a sale took 11 min instead of a minute). Now for the Nostromo/Vengeance the advisor looks at the main ship (the best of
  `ships`), there is no plan layout for them either in the game or offline (`LevelWatch.stageOffline`): Vengeance is stripped and stands
  empty, the Nostromo keeps its set.
- **A new empty main ship does not take the Nostromo's set** (live 2026-12-03): a won Aegis Elite became the
  main ship with no extension at all, and the rule "extensions of the main ship taken off for a while are its own" counted it as
  all kinds at once: offline all 7 extensions were taken off the Nostromo in both configs (with the REP-4 robot), and the main ship
  is laid out only when it flies — the Nostromo stayed without repair. Now a main ship without extensions (new, not yet
  dressed) takes nothing from the Nostromo (`PalladiumKit.moves`), and the Nostromo puts its set from the storage again.
- **Seprom and promerium on palladium are not sold but go to enrichment** (chosen 2026-12-01): in "Leveling Palladium"
  enrichment is on — promerium into engines, seprom into rockets, with no threshold (all there is in the hold), by 500 and 100 at a time,
  engines first; lasers and shields off, no trips for ore (`visit` off).

## Ships — only from the auction, except the Nostromo (chosen 2026-12-02)

Ships are not bought for uridium for starters: G5 (Goliath, 50 000 uridium) and G8 (Aegis, 80 000 uridium) no longer have a
shop purchase — only auction bids. In the shop only one Nostromo is bought (G2 / PD1, for credits).

## Zeta on Sundays (chosen 2026-12-02; not checked live — the first Sunday is 2026-12-06)

A starter at the "Palladium" stage on a Sunday by the server day (Europe/Berlin; on Sunday the gate reward is doubled) leaves
the Nostromo for the main ship (the best of `ships`) with all its equipment and builds/passes Zeta while there is extra energy from
palladium; then back to the Nostromo and palladium (`ZetaSunday`, a branch of the stage in `LevelWatch`).

- When the stage is in the RUN phase: Sunday and the Zeta of this Sunday is not over yet — the config "Leveling <faction> Zeta" and a change of
  hangar to the main ship (leave, site, enter; not the SW). The gate module writes "nothing to spin with" (no energy) and the ship is not in
  the gates — the Zeta of the Sunday is over (`local/zeta-sunday-<account>.txt`), back: the palladium config and the Nostromo. Sunday
  has passed and the ship is still in the gates — the gates are finished, then back. A re-entry and a switch in the gates are not made (`busy`).
- End of energy (since 2026-12-06): the gate module's "nothing to spin with" was at once overwritten by the line "nothing to launch", and the round, once
  every 30 min, did not see it — starters with empty energy stood at the base. Now the energy is out if the module writes "nothing to
  spin with" or "nothing to launch" with extra energy 0 in the build window (`ZetaSunday.energyOut`; on a refusal of a spin with energy —
  no). Between rounds, once a minute, a light check without the site (the module status and the snapshot, `LevelWatch.zetaSpent`): on Zeta, outside
  the gates, no energy — a round at once, but not earlier than 5 min after the previous (the switch is not instant).
- The configs "Leveling MMO/EIC/VRU Zeta" — from a regular Zeta gate config: its own map x-1 (the ζ portal), spins only for
  extra energy, keep 3 lives for uridium (a life is more important than "Moth", entry from 2), ammunition MCB-50, spare MCB-25, then
  LCB-10 (MCB from the build rewards), no SAB (the combat configuration has no shields — all lasers and engines); rockets, purchases
  (LCB-10, PLT-2026, ECO-10) and enrichment — as in the leveling configs, no boosters; the formation "Moth" (until it exists —
  the current one), flee "X"; P.E.T. — passive mode (since 2026-12-06, as a P.E.T. levels up in passive mode), fuel is
  topped up; revive at the base.
- The layout: the main ship is not stripped (it has its equipment), on the palladium ships there is no plan layout. Before
  entering on the main one (the daily Trinity, the Sunday Zeta) it is equipped offline by the plan (`LevelWatch.stageOffline`,
  2026-12-03): a ship won at the auction became the main one empty (Aegis Elite on one starter), and in the game the layout went only
  after the gates — it would have entered the gates without lasers. The equipment of other ships (the former main Goliath) is first taken off into the
  storage, and the main ship takes the best, as outside the stage; the Nostromo keeps its set, Vengeance is empty anyway. The site does not
  move cannons — a Nidhogg on the former ship stays there (`CannonCare` takes it off only the ship it flies on).

## Promerium trips on the palladium stage (chosen 2026-12-10)

The engines take only the promerium that NPC cargo brings into the hold (no refining in the hold, no Skylab transport). On
the palladium stage the Nostromo collects palladium and kills no NPCs, so the engines ran empty and the stage went slow.
Now, while the stage collects (phase RUN, no Sunday Zeta, no Trinity run), the advisor sends the account on a trip
(`PromeriumTrip`, `LevelWatch.promeriumTrip`):

- **Out:** the engines' lab below 2 000 (`PromeriumTrip.LOW`; 10 lab units a promerium). The runner is paused first, the
  config becomes "Leveling <faction> Promerium" and the ship the account's main one (the plan's best ship owned — a
  Goliath, an Aegis, a Solace…, the same hangar as Sunday's Zeta and Trinity fly) — out where the Nostromo stands, as
  Trinity leaves the stage (5-2 and 5-3 are not the plain maps an unpaused change waits for).
- **There:** "Leveling <faction> Promerium" is x-7 of the faction (a copy of "Leveling <faction> x-7"): Kristallin and
  Kristallon, bosses not hit, every NPC cargo kind picked (`FROM_SHIP`, `TURKEY_CARGO`, `CANDY_CARGO`, `PROSPEROUS_CARGO`,
  radius 1 200); the cargo's promerium goes into the engines at once (`Enricher`, below 10 000).
- **Back:** at 7 000 (`PromeriumTrip.FULL`; 10 000 at first, 7 000 since 2026-12-10, chosen: one company's starters
  reached only 2 400–4 200 in a 3 h trip while the others passed 10 000 in 75–183 min; the slow ones flew a G-Bastion or a
  Goliath, the fast ones an Aegis or an A-Elite, on another faction's x-7; refining was off in both groups' configs and no
  account logged «Processing in the hold», so the ship and the map, not the refining, made the difference) or after 3 h (`MAX_MS`) — the stage's config and the Nostromo, the usual way out
  from x-7, as Sunday's Zeta comes back. A trip ended by its time blocks a new one for 3 h (`AFTER_CAPPED_MS`). Never left
  from inside a gate.
- The moment is looked at every minute between the advisor's rounds (`LevelWatch.tripDue`, the snapshot and a small file
  only), so the trip starts and ends without waiting up to half an hour. The state (start, the last trip ended by its time)
  is in `local/promerium-trip-<account>.properties`; a restart goes on from it.
- Sunday's Zeta and the daily Trinity come first; a Zeta started on a trip ends it (Zeta comes back to the Nostromo).
- The leveling log: "promerium: engines N < 2000 — trip on «ship» …", "promerium: trip on «ship» — engines N of 7000, M min",
  "promerium: trip over after M min (…) — back to the Nostromo, palladium".
- Not known yet: how much promerium an hour Kristallin and Kristallon bring (to be measured on the first trips; another
  NPC set if it is little).

Before the stage nothing changed but the threshold: every leveling config with enrichment keeps the engines up to 10 000
(was 5 000; chosen 2026-12-10); the quest configs pick NPC cargo while the engines are below it.

## Configs of the "Leveling" folder

`config/src/main/resources/orbit/config/leveling/` (the list — `index.txt`), by the account's faction (MMO — 1-x, EIC — 2-x, VRU — 3-x):

| Config | Module | Map | Whom it hits |
|---|---|---|---|
| Leveling <faction> Quests | quests | its own x-1 (then wherever the quest leads) | what the quests require; the NPC table — x-1…x-3 of its faction |
| Leveling <faction> x-1 | kill & collect | 1-1 / 2-1 / 3-1 | Recruit Streuner, Streuner, Lordakia |
| Leveling <faction> x-2 | kill & collect | 1-2 / 2-2 / 3-2 | Lordakia, Recruit Streuner, Streuner; bosses — do not hit |
| Leveling <faction> x-3 | kill & collect | 1-3 / 2-3 / 3-3 | Lordakia, Saimon, Mordon, Devolarium; bosses — do not hit |
| Leveling Trinity | gates (Trinity Trials only) | its own x-1, portal 304 → the arena | the arena waves; once a day, see "Trinity for starters" |
| Leveling <faction> Promerium | kill & collect | 1-7 / 2-7 / 3-7 | Kristallin, Kristallon, all NPC cargo; bosses — do not hit; the palladium stage's promerium trip on the main ship, see "Promerium trips" |

Common: only bonus boxes (from level 12 — no: `untilLevel` 12 on `BONUS_BOX`, chosen 2026-12-03; cargo boxes and the rest — as they were,
boxes that a taken quest requires are collected at any level), LCB-10 ammunition (top-up 3 000 when below 1 000), no rockets and no pet, flee from enemies,
revive at the portal, as in the regular configs (`safety.revive` PORTAL; until 2026-11-26 it was at the base — changed by decision),
formations are not touched. Radii — as recommended by a reference bot (`reference/maps/npc-radius.json`): Streuner and
Lordakia 450, Mordon and Saimon 500, Devolarium 536 (Recruit Streuner — as Streuner). Who lives where — `reference/maps/npc-maps.json`.
The quest config: types STARTER (tutorial), MISSION, DAILY, WEEKLY, EVENT; to the quest giver — once an hour; no locator.
Crafting for quests (`craft`) is off in the leveling quest configs: on 2026-11-25 the bot crafted 6 "Precision Targeters" at 20 000
credits (120 000) for the Season Pass tasks "craft anything" — in leveling this money goes to equipment.

## The "Starter" choice (2026-12-05, chosen)

The choice is not a config of the "Leveling" folder but a mode: everywhere an account is given a config (the drop-down in the header of the
account view, the account window, the "Accounts" tab of the config windows with the schedule, launch sets), instead of the folder's 23 configs there is
the item **"🎓 Starter"** (`gui.StarterChoice`) — last in the "Default" folder (chosen: it is not the main one for users), not apart from it. The leveling
logic did not change: the strategist itself switches the configs of the folder, as before.

- The "Starter" choice sets the account faction's starting config — "Leveling MMO / EIC / VRU Quests". If the account is already on a
  starter config, it stays (the strategist's choice is not reset).
- A config set not by the strategist — "Starter" picked by hand, the day's Trinity going back to the config it found — is looked at
  by a round within a minute (from 2026-12-10; before, the next half-hourly round): an account on the palladium stage that
  got "Starter" goes back to "Leveling Palladium" and its Nostromo at once instead of playing quests for up to half an hour
  (`LevelWatch.changedElsewhere`; not while the day's Trinity runs, it sets its config back itself).
- The game reports the faction only after login: the program remembers it for each account (`AccountFactions`,
  `local/factions.properties`) under any config. The faction is known — one item "Starter"; unknown (a new account) —
  three: "Starter · MMO", "Starter · EIC", "Starter · VRU". In the schedule and launch sets — "Starter" (each
  account's own faction) and three by faction; an account of a set with an unknown faction keeps its config (a message).
- An account on the starter config is shown as "🎓 Starter · EIC x-2" — what it plays now. The "Configs" window shows the
  "Leveling" folder as before (read-only).
- Protection: a starter config of another faction (for example "Leveling MMO x-2" on an EIC account) after login changes itself to the same one of
  its own faction ("Leveling EIC x-2") — in the first minutes of the session (a check every 10 s until the advisor's first round) and in
  every round (`LevelWatch.factionCheck`, the leveling log "faction N: … is another faction's — switching to …"). Before there
  was only a log line.

## Leveling with quests (as designed)

Quests are the main source of level, credits, uridium and starting equipment; farming is between quests. The flow:

1. **Start.** The config "Leveling <faction> Quests". Tutorial quests (type STARTER; first — through this config's list "first",
   1010–1020; the quest module's general order is not touched; data — the wiki, check
   live): 1010 Liberator; 1011 kill Streuner → LF-2; 1012 bonus boxes 5 → the auto-repair processor; 1013 level 2 → shield SG3N-B01;
   1014 prometium 10 → 1 000 uridium; 1015 sell ore → 2 500 MCB-50; 1016 jump to x-2 → G3N-7900; 1017 kill Lordakia → 100
   prometium; 1018 upgrade a generator with prometium → LF-3; 1019 buy ammunition with "Buy now" → 500 PLT-2021; 1020 a group → Flax.
   What the bot cannot do (upgrading with prometium, a group, buying through "Buy now") — to be recorded when we see them on an account.
2. **Put on what was received at once.** Quest rewards arrive in the inventory — the layout advisor (`FitPlanner`) sees them in the next
   round and names a move: LF-2 and LF-3 — into the lasers of both configs, G3N-7900 — into the generators.
3. **Quests by level.** After each level the quest giver gets the missions of the next level (MISSION, `docs/quests/105000-124999.md`
   by level) — the bot takes those it can do. Maps closed for the level the bot learns from the server ("closed for the pilot: level N").
4. **Quests or earning — the strategist** (`Strategy`, below). Maps and bosses — by quests (chosen 2026-11-25): the quest
   module itself sets "hit" for the NPCs the quest requires (bosses too), the radius from the config; in the farming configs bosses are not hit.
   The quest configs have Boss Kristallon and Boss Lordakium (2026-11-27): radius 600, priority 2,
   "do not hit" — they are hit only for a quest; maps — Boss Kristallon only x-7 (on x-8 it appears only at promotions and is stronger — not taken, decided),
   Boss Lordakium x-5 (MMO: 1-7 and 1-5, EIC: 2-7 and 2-5). Both bosses get the movement "circle around the target", as a reference bot (other NPCs — "Auto";
   chosen 2026-11-27); the quest module now keeps an NPC's movement and formation from the config (before it lost them). Regular Kristallon — as they were.
5. **Level 17** — palladium ("Palladium" from Default) and the BL maps; the mission 117041 on BL gives the "Prometheus" laser.
6. **Purchases and the auction** go in parallel by subgoals (above), from the money of quests and farming.

## The quest module in leveling: what was seen live and what was added (2026-11-25)

- The tutorial chain of a new account is not 1010–1020 of the wiki but the "initial" (STARTER) ones from 20000: 20000 "Probation" — to the
  quest giver → 500 LCB-10 (counted when the bot reached the quest giver); 20001 "The Price of Betrayal" — kill Streuner 2, pick up
  cargo boxes 2, to the quest giver → 100 R-310, 12 000 credits, G3N-3310.
- The Season Pass quests (700041 "Boss Streuner 25; Kristallin 5; Boss Devolarium 3") are marked daily by the server — in the module's general order
  they went before missions; the mission 101001 ("Saimon 100, Boss Saimon 50, Boss Mordon 20") — before the easy 105010/105011 by number.
- Added to the quest module, by settings only (on in "Leveling … Quests", off in other configs):
  `do: GIVER` — the condition "to the quest giver" (type 62): a trip to the quest giver, no more often than once in 3 min; `starterFirst` — the initial ones before
  all; `typeOrder` — its own order of types (STARTER, MISSION, DAILY, WEEKLY, EVENT); `easyFirst` — within a type the quest with
  the least left to do first (the sum of open amounts).
  `avoidUber` (chosen 2026-11-30, on in the three "Leveling … Quests"): a quest whose unfinished condition
  has an Uber NPC (the name from `npcs.json` starts with "Uber") is not taken from the quest giver and not chosen for work, and an already
  taken one is cancelled (`QuestModule.cancelMarked`, one by one, the log "Quest N cancelling — it has an Uber NPC (…)"). The ships of starters
  do not handle Uber NPCs.
  `highLevelFirst` (chosen 2026-11-25): at the quest giver the offers are read and taken from the highest required
  level (`Offer.minLevel`, not above the pilot's level) — the places for missions are taken by the quests of the last level; of those taken within a type
  the first is the quest of a higher level (the level — from the offer, otherwise `QuestCatalog`).
  `killNoCount` (2026-11-25): the condition "kill" does not grow after 15 kills — the quest is postponed to the end of the session, the log has
  the server's raw conditions ("postponing to the end of the session; server conditions: …"). The case: 106008 "Saimon on 1-3" stood at 0/12 after 23
  Saimon on 1-3, while 101001 counted them. Later (23:00) it is seen: the server counts a kill for **one** quest — five Saimon went to 107005
  while the bot worked on 107002, and only then did 107002 move on. So the count resets while any other taken
  quest grows: only a quest is postponed when over 15 kills neither it nor the others grew.
  `finishFirst` (chosen 2026-11-25): go for new quests only when of the taken missions and initial ones none is left
  that the bot can do (not counted: pass tasks and dailies, postponed, impossible and long ones — more than 60
  left to do, like 101001: the bot does it, but new ones do not wait for it; it is not cancelled — chosen).
- Fixed live: a trip "to the quest giver" by a quest condition zeroed the current work, while the status read it — the bot's loop fell
  (NullPointerException, re-entry 17:35); the 3 min pause was counted from any trip, not from a trip for this quest — the ship stood.
  Now the pause is per quest, the status is written before the trip. A quest the bot cannot do is written to the log once per account for good (`local/quests-skipped-told.txt`, chosen 2026-11-25)
  (before — at every trip to the quest giver).
- Live 17:43–17:49: the quest 20003 ("collect resource_ore_prometium 10; sell prometium 10") was skipped — the ore came as "loot"
  (COLLECT_LOOT); `oreAsLoot` (in the leveling configs) collects it as ore. The mission 105011 (Aider Streuner, the bot had seen it only on
  2-2) led a level 1 Liberator to an EIC map; `ownMapsOnly` (in the leveling configs) — quests only on the maps of its own company.
- On the way the portal 1-2 → 1-3 did not let in (apparently 1-3 is closed for level 1; the server is silent), the bot pressed 35 times in 3 min, then a connection
  drop and standing at the portal. The flight (`Traveler`, for all) now gives up after 6 presses without a jump, remembers the map as closed for
  this level until the end of the run and no longer presses there; the quest module does not choose such maps; the bot on quests does not stop because of a closed map
  of a quest (`BotRunner`), but takes other work — for other modules "no path" still stops.
- The progress of big goals (fly 15 000 000, fire 250 000) is written to the log at each new percent, not every 1.5 s.
- Why 2-2 for MMO: where NPCs live, the bot knows from this machine's common reference (`local/npc-maps.json`, filled by all accounts);
  Aider Streuner was recorded only on 2-2 (an EIC account saw it), on 1-1 and 1-2 — from 17:45, already after the choice. Now with
  `ownMapsOnly` an NPC of a foreign 1-x/2-x/3-x is looked for on its own map of the same number (2-2 → 1-2 for MMO): the maps of the companies are built the same.
  The quest itself names maps ("Mordon on 2-4 or 3-4") — the bot flies there, to foreign maps too: kills count only there
  (a starter on 2026-11-29 hit on 1-4; decided). A portal closed for the level still does not let in.
- "The server did not send the conditions" (20003, 500483 at 17:56, while the server was correcting the ship's position): the quest is asked again at the end of
  the same trip to the quest giver (one repeat; for all quest modules).
- 18:11: the quest 20006 "Everybody to cover!" (after 20005 → SG3N-B02, 1 000 MCB-50) — "put an item on the bar" (type 70,
  `PUT_ITEM_IN_SLOT_BAR`: bar, cell, item; the client sends `SlotBarConfigSetRequest`: from where — empty/0, to where — the bar and
  the cell, the item) and "visit maps" (type 71, `VISIT_MULTIPLE_MAPS`: map numbers). Done: type 71 — a flight to the nearest of the
  maps (kind `VISITMAPS` in "do", only in the leveling configs). Type 70 — not yet: first the server's real values — for quests
  the bot cannot do, the raw conditions go to the log ("server conditions type:[…]").
- 2026-11-26: the quest 20008 "Experienced Pilot" (`71:[2]; 6:[14]; 6:[15]; 71:[1]; 75:[48]`: on 1-2, Boss Streuner, Boss Lordakia, on 1-1,
  visit a map object) — type 75 (`VISIT_MAP_ASSET`, the number is the object type by `AssetTypeModule`: 46 headquarters, 48 hangar, 50 ore
  trade, 53 repair). Done (kind `VISITASSET` in "do", only in the leveling configs): a flight to the x-1 of its company, there an approach to an object
  of this type, none — to the nearest part of the station.
- 2026-11-26: a starter did not take 20008 — the places for missions were occupied by four level 7 missions (taken first by `highLevelFirst`),
  the server was silent on acceptance: an initial quest also takes a place. Decision: in the configs "Leveling … Quests" the initial
  chain up to the quests with premium and they themselves (20000–20014, premium — 20012 and 20014 by the wiki) are written into `first` — taken at the
  quest giver and done before all; the rest — as it was (highest level first).
- 2026-11-26: four new accounts stood at the station on 20003 "sell prometium 10" — the rule "do not sell ore before level 17"
  (`keepAllBelowLevel`) took prometium off the quest's sale (for the first account on 25.11 the quest passed because the hold was full). Now the module's
  sale (the quest "sell ore") sells its ore under any enrichment rules, "any ore" — prometium.
- 2026-11-26: an initial quest takes a mission's place — after 20009 the server was silent on four missions in a row (~8 s each). The quest giver
  now counts a place for a taken initial quest too (initial ones are taken only by the leveling configs).
- 2026-11-26: a starter on 20003 "sell prometium 10" had 1 in the hold — picked up and sold one by one, counted the second sale (the next piece
  had already fallen into the hold) as failed and waited 5 min. The setting `sellAtOnce` (configs "Leveling … Quests"): first gather as much as is
  left to sell, then sell in one go.
- 2026-11-26: premium gives 20012 "Precautions" (`68:[]; 62:[HOME]`: pass the starter gate, to the quest giver). Type 68 —
  `FINISH_STARTER_GATE`; in the client the condition has no data, the gate map is 223 "Devolarium Attack" (maps-config). The first step (kind
  `STARTERGATE` in "do", only in the leveling quest configs): the quest is taken, the ship on the x-1 of its company; a portal not in the
  map catalog was taken for a gate portal — on 26.11 a starter pressed a jump like that at the portal of galaxy gates (kind 307). Now only a
  portal of kind 34 (by a reference bot: on "Devolarium Attack" only it leads, from the home maps; on 1-1 — 12500/8500), no more than 6 presses —
  approach and jump (26.11 01:47 — the jump went through, map 223; but the bot stopped "no path to 1-1": the work still led to x-1.
  At 01:57 entering the gates at once — the quest giver and the season quest on 1-1 again "no path".
  Now on map 223 the quest module does only the gates: hits all NPCs in view, no NPC for 20 s — to the nearest portal and a jump
  (exit); neither the quest giver nor work on other maps). The waves (02:01): Streuner, Boss Streuner, … Saimon, Mordon, the server's
  countdown "-=- 4 -=-" between them. One fighter for the whole gate, the NPC list grows with waves (a new fighter for each new name dropped the fight
  with a target at 1–5 %). 02:07 the gates are passed (the condition counted, the server returned to 1-1; loot: 5 000 uridium, 300 RSB-75, LF-2,
  2 log disks), but the gate work remained — the bot flew back "to the working map Devolarium Attack" by the remembered portal.
  Now outside the gates their work leads nowhere, a new one is chosen); on map 223 all NPCs in view are hit.
  What is seen on the map (portals: number, kind, place; active objects) — to the log at every change; no portal for 3 min — the quest
  is postponed. How the gates really open — check by the log and correct.
- 2026-11-26 02:30: a starter on 108002 "collect 50 duranium" (1 000 terbium and 500 endurium; there is almost no terbium on 1-1/1-2) — 0/50
  for more than 10 min, and by `finishFirst` new quests were not taken. The setting `stuckMinutes: 30` (configs "Leveling … Quests"): a condition
  that did not move for 30 min is postponed to the end of the session (not cancelled) and does not hold new quests (kept by decision
  of 2026-11-26); quests from `first`
  (the initial chain up to premium) — never (two starters on 20009 "Saimon 0/5" went almost 40 min). While another quest grows (the server counts a kill for
  one quest: Boss Saimon of one starter went to 101001, and 106002 stood at 0/2), the count starts anew —
  only conditions that grow from the work itself count (kills, damage, ore, cargo, boxes), not "fly" (700036 grew
  all the time, and 108002 of a starter was not postponed), and only for missions and initial quests (pass tasks, 700037 "1 500 cargo
  boxes", grow beside any work); the same for the `killNoCount` check. Kept by decision
  of 2026-11-26.
- 2026-11-26 04:17…09:20: the accounts of the group of five died from players on 1-3 and 1-4 (revive at the portal returned to the same place).
  At night there was a setting `playerDeathAvoidMinutes` (the death map was not chosen for quests for 30 min) — **removed by decision**
  of 2026-11-26.
- 2026-11-26 07:03: `killNoCount` postponed 108004 "Boss Mordon 0/2" of a starter after 15 kills of any NPCs — the rare boss had not
  turned up yet, while another starter turned in the same quest. Now only kills of the needed NPC (by the name from the quest) count.
- 2026-11-26 08:12: four of the five (level 8) took 108002 "collect 50 duranium" (1 000 terbium and 500 endurium for
  processing, there is almost no terbium on x-1…x-4) and 108011 "collect 20 promerium", at 08:52 also 108006 "collect 50 promethid" (promethid from processing in the hold the server does not
  count, ready-made is not found on the maps) — not doable without Skylab. At 11:50 two starters turned in 108002 and 108006 — duranium and promethid
  came in the festive NPC cargo (TURKEY_CARGO); both were removed from `skip`; at 12:11 one of them turned in 108011 too (promerium from the same cargo) — `skip` is empty. In `skip` of the configs
  "Leveling … Quests": not taken and not done. **Awaits confirmation** — set at night.
- 2026-11-26, decision: look for Boss Lordakia on the x-2 of its company (`npcMaps: {bosslordakia: 2}` in the configs
  "Leveling … Quests"; the bot led 109002 to 1-4, where it had once seen it) and hit it at once if a quest needs it (`sideAllQuests`: an NPC
  asked for by another taken mission or an initial quest is hit along the way when in view).
- 2026-11-26: at the quest giver, when reading quests, "taking" is replaced by "fits, queued": this is not yet
  taking — they are taken in turn while there are places; taken — the lines "Quest … taken" and the total "Quest giver: taken N [...]".
- 2026-11-26, decision: 101001 "A Step Behind" (100 Saimon, 50 Boss Saimon, 20 Boss Mordon) was added to `first`
  after the initial chain — it gives 20 000 000 experience (a starter turned it in at 13:22 and went far ahead; all other quests gave each
  less than 700 000). Long: it does not hold new quests by `finishFirst` (more than 60 left), the rule "30 min without movement" does not
  postpone it.
- The raw conditions of 20006: `70:[standardSlotBar, ammunition_laser_mcb-50]; 71:[2]; 6:[2]; 71:[1]; 62:[HOME]` — MCB-50 onto the standard
  bar, to 1-2, kill Lordakia 5, to 1-1, to the quest giver. Type 70 is done (kind `SLOTBAR` in "do", only in the leveling configs):
  `SlotBarConfigSetRequest` as the client's (from the menu, from where — empty/0, to where — the bar and the cell: the one named by the condition, otherwise the first
  empty — the server sends only occupied cells, an unnamed one is taken as empty; all occupied — the 10th), a repeat no more often than once in 30 s. The world snapshot now knows the bars' cells
  (`WorldSnapshot.slotBars`, from `MenuInitializationCommand`).
- Aider Streuner (105011): the bot saw it on 1-1 and 1-2 (17:45); not found in 10 min on the map — the module takes another. Frequent restarts
  reset this count.

## What was learned on a group of five starters (2026-11-26)

- Access to maps: a starter at level 13 (after 101001, 20 000 000 experience) was let in by the portal to 1-7 (mission 113002, Kristallon).
  Quests on x-6/x-7 by the reference (`reference/quests/research-en.json`) — from level 12 (112006 Kristallin, 112016 Kristallon),
  many — from 14; on x-5 — from 11. Below 12 the bot does not fly there itself: there is no work there.
- The box check (CaptchaTrigger) also comes to these accounts: on 26.11 for three at 11:34, 11:53, 12:10 — all passed.
  For one it came during a connection drop: the server sent "not passed — the ship is blown up", but after the reconnect it issued it
  again (5 s), the bot collected the boxes, "passed", the ship intact. The risk: a check during a drop without being reissued.
- A connection drop for all at once: on 26.11 06:12:33 the server was silent for ~50 s for all five, the bot reconnected itself;
  one at that time stood without control at Sibelon on 1-4 and died (repair was offered only at the base).
- Deaths from players on 1-3 and 1-4 (a player guarded 1-3 and killed again and again): fleeing starts at once, a level 8–9 ship
  dies in ~5 s; revive at the portal (free) — on the same map.
- ECO-10 for the rocket launcher — 1 500 credits each (100 pcs = 150 000); PLT-2026 — 500 credits.
- The processors AROL-X and RLLB-X: the game shows them in the item category `cpus` (beside others: pa-x, rg-sl…); switching on through
  `MenuActionRequest` was sent on 26.11 14:26 — **whether they really switch on is not checked yet** (there is no server reply in the log).

## What was learned on starters (2026-11-28)

- Accounts moved to another machine together with the `local/` files (including `<server>/buy-no-effect.json`):
  the mark "bought but did not arrive" travels with the file and works there too.
- EIC: a day without LCB-10 due to a false mark "bought but did not arrive" (22 pcs in the middle of a fight) — the lasers were silent in 50–70% of fights
  ("does not lose HP", "our damage 0"), kill quests stood; fixed (`BuyWatch.firedWithin`, section "Isolation"), the mark
  removed by hand. A sign of such starvation in the log — "No ammunition X (fewer than 200 pcs)" for all kinds of laser ammunition.
- MMO: all five stood on G3a (P.E.T.): the shop tab was not found, then the site required a name — fixed
  (section "Formations and P.E.T."); on 28.11 11:45 P.E.T. 10 were bought for all for 47 500 uridium (with a discount), released passive.
- The equipment of the MMO five at level 14: 15 lasers — 3–6 LF-3, the rest SLL-02; this is too little for bosses.
- **Quests for bosses (Boss Kristallon, Boss Lordakium) do not go:** over the night 30–46 fights with bosses each, no kills at all;
  an example — in 2.5–3.5 min the boss 78%→61%, the ship 100%→42%, repair, the boss at the next fight again 76–78%. The quest is postponed
  "to the end of the session" after 30 min without progress, but after a reconnect it is taken again — half an hour each time. A proposal (not
  done, to be decided): remember a postponed boss quest longer than a reconnect (several hours or until better
  lasers). At promotions NPCs are stronger (an observation).
- **2026-12-01, chosen: quests for Boss Kristallon and Boss Lordakium are skipped until the starters get stronger.**
  Over 28.11–1.12 the MMO five had 121–229 fights each with Boss Kristallon (11–29 killed) and 72–232 with Boss Lordakium (5–11 killed), in 60–90%
  of fights "aborted (repair, flee)". In "Leveling MMO Quests" `skip` has all quests with these bosses from docs/quests (missions
  114007, 114009, 114013, 114014, 115008, 116001, 116024, 117004, 117005, 117012, 117023, 118003, 118007, 119014, 120013,
  120025, the chain "100 missions" 122009…122091, dailies 311001, 311007, 317031, 318001, 500558, events 512301, 516021).
  Already taken ones (114014, 318001) are not cancelled and hold mission places. Remove from `skip` when the starters have better
  lasers (to be decided). Quests for other bosses ("Deep Space Echo" and others) go as before. The same list is in
  "Leveling EIC Quests" and "Leveling VRU Quests" (the second group of starters over the same days: 40–65 fights with Boss Kristallon, 2–8 killed; 4–110 with Boss
  Lordakium, 0–7 killed).
- **SG3N-B02 shields in the drones (S8), to check:** accounts have 2–5 shields, and the advisor writes "have 0 of 8" and keeps bidding at the auction;
  the same shields are moved into the drones every round — the Nostromo layout (shields into the drones of both configs) and the layout
  of the main ship (lasers into the drones of config 1) share the same drones (a starter had the same two shields at 01:50, 05:47, 08:10, 11:13).
- Lasers are not bought for the drones of config 1: only own lasers not needed by the ship go there; LF-3 from the auction (G7) — first onto the ship.
- The level 3 collector mechanism (G3b): bought when the shop sells level 3 (`maxLevel`, with P.E.T. 8); the P.E.T. level from the
  game (`PetLevelUpdateCommand`) is not used for the purchase.
- An internet outage on 28.11 10:02–10:39…10:51: all ten out of the game; the bot entered itself as the site appeared.

## Trinity for starters (chosen 2026-11-28)

A starter passes Trinity Trials every day from the day it has a **Goliath** (any ship of goal G5: Goliath, its
designs, Aegis) — the active ship — and on it **all lasers for credits** (goal G1 done: in each laser slot of configs 1 and 2
SLL-02 or better), so that the damage suffices (`Advisor.trinityReady`, goals — `TRINITY_SHIP`/`TRINITY_LASERS`). Before — no.
Seeing this, the advisor marks the account (`TrinityDaily.markReady`), the mark is kept in `local/trinity-<account>.properties`
(`ready=true`) and is never removed: a switch to a ship with more slots does not stop the runs.

Then — the same `TrinityDaily` as the account's checkbox (docs/GALAXY-GATES.md §14), but without the checkbox: if the account is marked and
a config of the "Leveling" folder is running now, once per server day it switches to **"Leveling Trinity"** and after the run
returns to its former leveling config. "Leveling Trinity" is a starter quest config (LCB-10 ammunition and its top-up, formation,
P.E.T., revive at the portal) with the gate module: Trinity only, the difficulty — the highest open one (grows with the OS module; since 2026-12-05 at once, without "difficulty 1 until fewer than 20 Prometheus"), with II — MCB-50, without them — UCB-100, MCB-25, LCB-10, the x-1 of its faction, does not spend keys. It is in the
"Leveling" folder, so the advisor works on it further (top-up, layout); the strategist does not change the config during a run, the "Palladium"
stage starts after the run. The account's checkbox, if on, is more important: its config. Death in the arena — as in quests:
the free entry of the day is lost, the bot returns to its former config (chosen).
In the gates (any `GateCatalog` map, the Trinity arena too) and while a Trinity run goes, the advisor does not re-enter for the layout and does not
switch to another ship (`LevelWatch.busy`): on 2026-11-28 a starter was thrown out of the arena in the middle of a run that way. The moves wait,
the advisor's next round after the gates re-enters.

**Trinity at the "Palladium" stage** (chosen 2026-12-02; before, the stage blocked runs): in the RUN phase (collecting), if it is
not the Sunday Zeta now, the daily run goes as usual, but on the main ship: `TrinityDaily` switches to "Leveling
Trinity" and asks for a hangar change to the main ship (`LevelWatch.mainHangar` — the plan's best ship, by the advisor's last
round; repeated every 2 min while the ship is the Nostromo/Vengeance). After the run "Leveling Palladium" returns, and the palladium
module itself switches to the collecting ship (the third ship → Nostromo). While a run goes, the advisor does not touch the stage config.
Live 2026-12-02 after a restart four starters flew to x-1 on the Nostromo and an empty Vengeance (one — up to 4-4): the main
hangar was learned only in the advisor's first round, while a run begun before the restart continued at once. Now: the main
hangar — at once from the account's ships (`local/accounts.json`, the best by plan); while the ship is a Nostromo or Vengeance the bot stands
(pause) and asks for a switch, on the main one the pause is lifted; in the gates a switch is not asked for.
The order at the start of a run: first the pause and the request for a switch, then the config change to Trinity; `TrinityDaily` at the stage
looks once a second (otherwise once in 5 s). Checked by `TrinityStageTest` (the stage ships, an unknown main hangar, the arena,
the main hangar from the account's ships after a restart).
Live 2026-12-02 12:02 (four starters) the switch request went every 2 min while the ship did not change: on pause
`BotRunner` did not reach the request (the pause exits earlier), and the request itself waited for an ordinary map, while 5-2/5-3 are maps of the
"pirate" type. Now on pause the request is taken at once, on any map except gates, and the exit — in place (the selling ship does not
leave the base 5-2). The common code: only on a pause with a ship request, and they are set together only by `TrinityDaily` at the stage. Checked by
`StartShipTest.aShipAskedForWhilePausedIsTakenAtOnce`.

Cannons dropped in Trinity (Nidhogg), their projectiles and what the bot does with them — docs/CANNONS.md.

## Laser ammunition in leveling (decision of 2026-11-26)

LCB-10 at 3 000 when "below 1 000" ran out in minutes (11–15 lasers, 6 purchases an hour and still "no ammunition"). Now in the
"Leveling" configs — `modules.buyScale`: per laser of the ship a threshold of 700 and a purchase of 1 400 (15 lasers — top up 21 000 when
below 10 500); the number of lasers — from the site, once per advisor round (`Stats.lasers`); while unknown — the config's rule: below
10 000 — buy 20 000.

## Formations and P.E.T. (decision of 2026-11-26)

- Plan goals (`plan.json`): G0 "Formation "X"" (`drone_formation_f-3d-x`, 300 000 credits) — first for credits; for uridium in
  order: G3 G3N-7900 engines → G3a P.E.T. 10 (`pet_pet10`, 50 000) → G3b the level 3 resource collector mechanism (no purchase:
  on sale with P.E.T. 8; do not buy levels 1 and 2) → G3c "Moth" (`drone_formation_f-09-mo`, 100 000 uridium), purchase only
  with G3b (`buy.needs`). The id of the level 3 mechanism `equipment_petgear_g-ar3` is a guess, check when the P.E.T. grows to 8.
  The P.E.T. is sold on the PetGear shop tab together with the mechanisms (`Shop.tabOf`: `pet_…` → PetGear; until 2026-11-28 the tab for
  `pet_pet10` was not found — "shop: I do not know the tab", and all five MMO starters stood on G3a with 50 000+ uridium).
  The site sells a P.E.T. only with a name (the page field `itemName`, 1–16 characters; without it "The P.E.T. name must contain from 1 to
  16 characters!"): the purchase sends `selectedName` "Pet", the name can be changed in the game.
- The "X" formation is written into the "Leveling" configs directly (attack, flight, flee — `general.offensive/roam/run.formation`), as in
  the regular configs (decided 2026-11-26): until bought, `ShipSetup` writes once "no formation on the bar —
  keeping the current". "Moth" for attack — when we get there (after the level 3 collector mechanism). `LevelGear` — the P.E.T. only: if there is one —
  always released, passive, fuel is topped up. The advisor's round writes "formations: on ship №N" (for two starters on 26.11 "X" did not take:
  the server did not reply to pressing it — being investigated). It is bought for all five (site: `drone_formation_f-3d-x=1`, game: available);
  to understand whether the drones are the matter, the round writes "drones on the site: N: L=… LV=… HP=… repair=…" (all fields of the drone except id).
- A P.E.T. counts as bought by the game (it is not among the items on the site); a P.E.T. is bought only when the game said "no".
- Levels of P.E.T. mechanisms (darkorbitwiki, "P.E.T."): level 2 — from P.E.T. 4, level 3 — from P.E.T. 8; G-AR: 2 500 / 6 000 / 17 500 uridium,
  G-AL: 7 500 / 17 500 / 37 500; they have no level 4 (there is "3X" — events, purchase). A P.E.T. gets 5 % of the pilot's experience;
  P.E.T. 8 — 4 096 000 experience.

## The strategist: quests or earning (`Strategy`, the advisor)

A special part of the leveling mode: it decides when to go by quests and when to earn credits or uridium, to buy what is needed faster, and
then return to quests. **It switches the config itself** (approved 2026-11-25) — by the same live switch as the button
in the header (the choice is kept in the account settings): only between configs of the "Leveling" folder, no more often than once in 30 min per account;
every decision and change goes to the leveling log ("strategist: …", "strategist: switching "…" → "…" (reason)").

- By default — quests ("Leveling <faction> Quests"): level, money and equipment.
- There are no quests the bot can do (the module writes "nothing to do") — farming on x-1…x-3 of its faction, where the quests last led
  (on a foreign or distant map — its own x-1), until the next trip to the quest giver.
- The current subgoal lacks money for a purchase — farming, if by measurements it gives at least 1.2 times more an hour than quests, and
  makes up the difference in an hour or faster; then back to quests. While earning is not measured (less than 0.5 h of each kind) — quests.
- Earning per hour is measured by the advisor (`LevelWatch.Meter`): the session's rewards without spending, separately for the time on a quest and on a farming config.
- The decision — in each advisor round (once in 30 min), so "no quests" is noticed in no more than half an hour.

## Stable point and the isolation rule (chosen 2026-11-25)

- The tag `stable-2026-11-25` (commit 295d027) — the stable build before the work on the leveling mode. The builds after it, while this
  work goes on, are **unstable**; one can return to the stable one by the tag.
- Everything before it must work as it worked: changes concern only the leveling mode (the configs of the "Leveling" folder,
  `orbit.bot.level`, `LevelWatch`, `AuctionWatch`, module settings off by default). A change to shared code — only as
  a bug fix, with the reason below.

### Finish the target instead of repair, the repair pod (2026-11-29, approved)

Two things are on in the leveling configs (all except "Leveling Palladium"):
- `modules.finishFirst {floorHp 0.15, margin 2}`. If HP is below the repair threshold, the bot still finishes the target when by the pace
  of the last 20 s it will die at least twice as fast as HP falls to 15%. Below 15% repair goes as always. The log says
  "finishing the target first". The reason: on 2026-11-29 a starter went for repair at HP 29% when Boss Lordakium had 6% left.
  While the bot was repairing, the boss recovered to 92%.
- `safety.heal.hpPodBelow 0.4`: the repair pod (for Aegis — `ability_aegis_repair-pod`) at HP below 40%.

## Isolation

Isolation from the old logic. The "Starter" choice (2026-12-05, chosen): the shared config choosers (`ConfigBox`, the account view header, the account
window, the "Accounts" tab of the config windows, launch sets, the manager's "Config" column) do not show the configs of the
"Leveling" folder — an item "Starter" instead. Other configs are chosen as before; regular accounts do not notice it.
`AccountRunner` remembers the faction of any account in `local/factions.properties` (read from the game only, it does not affect the game).

The new code is in `orbit.bot.level`, `orbit.app.LevelWatch`, `AuctionWatch`, `SiteRecon`, `bot/run/Refiner`, the configs of the "Leveling" folder and
`plan.json`. The shared code with the tag `stable-2026-11-25` (295d027) is touched as follows:

**Only additions and settings that are off by default** (accounts not on leveling behave as before):
`GameConnection.MoveWatch` (2026-12-11: a new connection when the server answers no real move for 12 s — a frozen session,
section «A portal never offered: the packet study»; a healthy session answers within 2.2–5.8 s, so it never fires there),
`DispatchCare` buying dispatch slots (2026-12-11: `buySlotsAbove`, 0 by default, set only in the "Leveling" configs; section
"Dispatch"), `Actions.dispatchBuySlot`,
`ConfigStore` (a second closed folder), the config window (a lock on it), `Hangars.listJson/hangarJson`, `Shop.byLoot/purchase/refused`
(in the text of a purchase error since 2026-12-06 also the site's reply — only a journal line, `Shop.bodyTail`; the purchases
posted with the page's AJAX headers, `HttpSession.postAjax` — the formations kept failing as a plain form, docs/api/http.md 3.2),
`Hangars.moveDroneDesign` (a new request, called only by the leveling layout),
the startup lines of `LevelWatch` and the ship switches in `OrbitMain`, the leveling logger in `logback-app.xml`; the quest module — `types: STARTER`,
`do: GIVER/VISITMAPS/SLOTBAR`, `starterFirst`, `avoidUber`, `typeOrder`, `easyFirst`, `oreAsLoot`, `ownMapsOnly`, `craft` (all — only if
set in the config); `Safety.finishFirst` (only with `modules.finishFirst`); `BotRunner.requestShip` and the call of `Refiner` (does nothing without `modules.enrich.refine`); `CargoCare` and
`BoxPicker` — rules with `refine`/`cargoWhenLow` (only in the leveling configs); `Enricher.low` (a factored-out check);
`Actions.slotBarPut`, `WorldSnapshot.slotBars`, `Quests.VISIT_MAP_TYPE/PUT_ITEM_IN_SLOT_BAR` (new data, the old is unchanged).
`TrinityDaily` — the `ready` mark and the config "Leveling Trinity" only for the configs of the "Leveling" folder (accounts with the Trinity checkbox and
all the rest — as before).
Drones (2026-11-29, a starter had 7 empty drones — the plan counted only the number of drones and bought no lasers or shields for them): goals G4a/G4b,
the drone places — the slot set `drones` in `AccountState` (only the leveling advisor); `FitPlanner.drones` puts into the drone of config N
items not standing on the ship in the same config (before — in none).
The Nidhogg cannon (docs/CANNONS.md): `WorldFeed` keeps the game's hangar replies (`GameHangar`, read-only), `Stats.cannon` (a new
field), `BuyWatch.neededOn` — a new value `cannon:<name>` in `modules.buyNeeds`, `Attacker.slug` — only with `modules.cannon.slug`
in the config: both keys exist only in the configs of the "Leveling" folder, other configs behave as before. `BotRunner` — a new
`StationTrip` (a flight to the base headquarters): works only with `Stats.stationWanted`, which only `CannonCare` sets in the round of the
leveling advisor, other configs do not see it. `BotConfig.BoxRule.untilLevel` (2026-12-03) — a box is collected while the
pilot's level is below the number; the field exists only on `BONUS_BOX` of the "Leveling" configs (quests and x-1…x-7), other configs do not have it —
they collect as before. Since 2026-12-03 it chooses the nearest of its x-1, x-8 and 5-2 (on 5-2 —
to the OreTrade station: cannons move there too; next to palladium 5-3) — still only for the leveling cannons.
`BuyWatch.fired` — cannon projectiles (`ammunition_slug_*`) as rockets: spent on the move, "bought, did not grow" is not
set for them (only leveling configs buy them); the frequency is held by `modules.buyLimit` COS-D01 `everyMin` 10.

Trinity for all (2026-11-30, chosen for all accounts, not only leveling, docs/CANNONS.md §6): the OS module
is upgraded before entry in any config with Trinity (`GateModule.moduleCare`, switched off by `trinityUpgrade`/`trinitySkip`); entry waits for
the module tab's reply for up to ~15 s. `Attacker.forceLaser` and `trinityHardLaser`/`trinityEasyUntil` work only in the Trinity arena and
only in configs where these keys exist (both Trinity configs of the program); other gates and fights — as before. `Stats.prometheus` is written
only by the leveling advisor.

**Bug fixes for all** (found in leveling, the shared logic was wrong):
`Traveler` — a portal without a jump: after 12 presses the flight gives up, the map is remembered as closed for the level (since 2026-12-09 by that account alone, for its session, and the presses start
again after a lost connection: in a storm of dropped connections one starter's false «4-5 closed for level 16» — 4 presses
between each drop — had taken the way to 5-3 from every starter of the program, and they stopped with «no route to 5-3») — **only on the configs
of the "Leveling" folder** (`Traveler.setClosedMaps`, by the current config's name; on any other configs the flight is as at the stable point,
at any pilot level — decided 2026-11-26);
`BotRunner` — a map of a quest closed for the level does not stop the bot on quests; likewise a map reachable only through a closed one
(a level 7 starter to 2-6: the path only through 4-x, the portal to 4-2 did not let in, the bot stopped with "no path to 2-6", 2026-11-27): `Traveler` on the
"Leveling" configs builds a path around closed maps, `Traveler.blocked` — quests do not take such a map;
`QuestModule` — the target of the current quest is always first (priority 0, the config's priority does not interfere), other conditions of the same
quest follow (1), NPCs of other quests (`sideAllQuests`) after (5): a starter on 1-7 for the quest "kill Boss Kristallon" hit regular
Kristallon of other quests — they had the same priority 0, while the boss from the config had 2 (2026-11-27);
"no target in view for 10 min — trying another map" — only if another map with this target exists and is available to the pilot (its own
company with `ownMapsOnly`, open by level); otherwise it keeps looking here (a starter's Boss Kristallon for MMO is only on 1-7, the quest
was postponed every 10 min, 2026-11-27); `QuestGiverVisit` — a quest without a server reply
is asked again, "cannot do" is written once (the file `local/quests-skipped-told.txt`), the raw conditions of incomprehensible quests go to the
log; `QuestBook` — the progress of big goals once per percent; `QuestTexts` — understandable condition texts; `CargoCare` — the reason of a sale in the
log, the same message with different amounts — no more often than once in 10 min; `Hud` — the formation name instead of the id;
`Enricher` — each message once (it was: in a loop with two items without ore).
`BotRunner`/`PetCare` (2026-12-08) — the two-ship palladium's selling ship keeps its pet in (`BotRunner.palladiumSellShip`: the
PALLADIUM module, its selling hangar in use, different from the collecting one): the stage's «Resource collector» is on the collecting
ship's pet alone (PD1–PD3), and the selling ship only sells at 5-2 and changes back; it launched its pet every visit and warned
«Pet has no mode «Resource collector»» (a starter, live). Only two-ship palladium is touched; the pet's recall line is now
«Removing pet — not needed here now» (it said «only at the Behemoth» for the Behemoth's option as well).
`BotRunner` — the way out blocked by mines (2026-12-09, for every config): flying to the portal or base to log out, no nearer by 300 for 30 s with mines within 2 000 — the logout where the ship stands, unless an enemy player is within 2 000 or a gate's or an event's portal is near ("Logging out: the way to the portal is blocked by mines … — logging out here"; live: a field of mines on 2-3 by the way to the base, the ship stood before it for minutes, a mine took 38 % of the hull, the logout came 5 minutes after the stop; `BotRunnerTest.minesBlockingTheWayOut…`). `Attacker` — a target that died in the tick the module took the next one is counted as a kill first (one-volley kills in Fiesta were logged as "changed target", "NPCs killed 0").
`BotRunner` — a logout that the server cancels without shooting at the ship is given up after `BotRunner.LOGOUT_TRIES` (8) presses in a row: the log "Logout does not go through (8 times in a row) — closing the connection", the session ends by closing the connection, as by the "Stop" button after two minutes (live 2026-12-02: Trinity on the main ship passed, jumped into the Trinity portal again, the Trinity window opened, a switch to the Nostromo came at once — logout was pressed for 6 h, the server cancelled each). Under a player's fire the count is reset — the old rules there. Under an NPC's fire the logout is given up the same way if the hull is intact — not below 80 % and not lower than at the first press (live 2026-12-02 12:54, a starter on 1-1 after Trinity: 25 cancelled presses, the defence was silent because an NPC was hitting it; `StartShipTest.aLogoutCancelledByAHarmlessNpcIsGivenUp`).
`SafePlaces`, `Flee` — only regular portals for repair and fleeing: a portal into the Experiment Zone (maps 401–404) does not count as a safe
place (on 1-8 two starters went to the portal into the Experiment Zone 2-1, the jump did not go, the ship died; a rule of 2026-11-27).
`QuestModule` (2026-11-30): quests postponed "to the end of the session" (`stuckMinutes`, `killNoCount`) and the marks "processing in the hold /
ore from Skylab does not count" are kept in the account session's `Stats` (`questsAside`, `refineNoCount`, `skylabNoCount`), not in the
module: a re-entry for equipment created a new module, and a postponed boss quest was taken again (20–57 times over a night per
starter, for one "Space Vagabonds" 36 times at 30 min each). A postponed quest is taken again only if there is nothing else among the taken ones
(the log "Quests: nothing to do except postponed — taking … again"), — the bot does not stand with occupied places. The check "processing does not
count" compared ore only by number, for a condition with an item ore (`resource_ore_promerium`, a starter on 108011: hours
at 0/20) it did not work at all, and worked only while the condition was the current work; now — by the condition's ore (`wantedOre`) and on every tick. The settings
`stuckMinutes`/`killNoCount`/`oreAsLoot` exist only in the "Leveling" configs, other configs behave as before.
`QuestModule` (2026-12-01, for all, approved): a postponed quest is taken again no earlier than an hour after
it was postponed (`Stats.questsAsideAt`, `ASIDE_AGAIN_NS`); until then, if there is nothing else, — "Quests: only
postponed ones are left — will take them again in N min" and the quest giver as usual (a starter postponed "Come at the Echo's Call" because of Boss Kristallon, which
is not on 1-7, and took it again the same second: an hour 10–11 without experience for four starters). A failed quest (`QuestFailedCommand`,
`Quests.failed`, `Stats.questsFailed`) is not read or taken at the quest giver until the end of the session
(`QuestGiverVisit.withRefused`), the log "Quest … failed — will not take it again until the end of the session" (a starter failed
"Hordes of Lordakia" — 30 Lordakia in 5 min — 34 times in half a day and "Modern Art" 25 times, other starters had 20–32 failures each). On other
configs postponed quests occur only by `killNoCount` and the starter gates — the same hour for them; timed quests are
usually not taken there.
`QuestModule` (2026-12-01, for all, approved): a quest by steps — the server marks active only the current step,
the others do not count; the bot works only on the active ones (if among the open ones there is at least one active; otherwise as before).
An active step the bot cannot do — the quest waits, inactive ones are not done. It was: a starter hit Saimon for 408001 "Operation
Alcatraz" while waiting for the step "fly to 170/65 (LoW)"; on "Modern Art" 179 Saimon in vain. The condition "fly to a
point" (type 11) — x, y, map (in the client `CoordinatesCondition` it is called z), radius; 200 = LoW: the points of the epic missions 4xxxxx
are there, and starters do not go through the LoW portal — the bot does not take such quests (it was for a time wrongly read as "no map",
fixed the same day).
`QuestModule`/`QuestGiverVisit` (2026-12-01, a rule, only the "Leveling … Quests" configs): `cancelUndoable` —
a quest taken at the quest giver that the bot cannot do (`doable` = no), seen as such for 2 min in a row, is cancelled: the log
"Quest N cancelling — the bot cannot do it, freeing the place"; not touched are the chain of starter quests (`first`, STARTER),
quests from `skip` (skipped by choice, progress is kept) and pass quests (Season Pass and others).
A quest by steps whose all active open steps the bot cannot do is also counted as undoable, even if the server
marked such a step optional (408001: "fly to 170/65 (LoW)" is optional, and the next step did not count).
A quest cancelled this way is not taken at the quest giver until the end of the session (`Stats.questsCancelled`, like failed ones): a starter cancelled 408001,
the quest giver offered it again, the bot took it and cancelled once more.
`idleFarm` (2026-12-01, a rule, the "Leveling … Quests" configs: `{"map": 7, "npcs": [Kristallon, Kristallin]}`): when
there are no quests the bot can do (no new at the quest giver, none taken; postponed ones wait their hour), the starter flies to the x-7
of its faction and hits Kristallon and Kristallin with box pickup, the pet released as always (`LevelGear`) — experience, uridium,
credits; to the quest giver — once per a quarter of `revisitMinutes` (15 min), a quest appeared — quests again. The log "Quests: nothing to do
— hitting … on 1-7". It was: two starters stood for an hour with 0 experience. Without the setting — the former "nothing to do — waiting".
`bestRewardsFirst` — of the fitting quests read at the quest giver the places are taken first by those giving more experience, with
equal — uridium (marked First ahead); the log "Quests: taking first with the best reward — …". On other configs both
settings are off — behaviour as before.
`BuyWatch` (2026-11-30, for all): a balance of 0 is no longer "unknown" — the log "… no credits (0) — not buying"; it is unknown only until
the hero data (a starter spent its last credits on LCB-10, while the log wrote "credit balance unknown"). Purchases do not change because of it.
- the navigator: before `POIReadyCommand` the route goes by the remembered map walls, on a new map it waits for the server's walls up to 5 s
  (a ship passed through a wall after a respawn — the route was built before the walls arrived; `docs/PLAN.md`, "Navigator").
- the navigator: a point inside an obstacle counts as reached at the nearest free place, the detour does not take points inside obstacles
  (a ship stood at a mine, clicking to a point inside its circle; `docs/PLAN.md`, "Navigator").

**2026-11-26, shared code for leveling:** `ConfigWatch.current()` applies the program's substitution to a config at every read
(before — once at load); the LoW substitution returns the same object for the same config, `LevelGear` — only for the configs
"Leveling", so on other configs the config is the same as it was. `BoxPicker`: NPC cargo in festive boxes (TURKEY_CARGO and
others) obeys `cargoWhenLow`, the cargo radius `cargoRadius` and the line "Cargo … not taking" — only with the settings of the "Leveling" configs.
`BuyWatch`: `modules.buyScale`, `modules.buyNeeds` and `modules.buyLimit` — only with these settings; for all — buying rockets
(PLT, launcher rockets) does not count as "bought but did not arrive": they are fired at once, the counter has no time to grow (2026-11-26: 100 ECO-10
bought, 4 s later the launcher fired, ECO-10 was not bought by anyone on the server for a day, PLT-2026 the same on another), earlier such marks
are not read; likewise laser ammunition bought in an amount that the ship's lasers manage to fire during the 2 min wait (a volley per
second): the counter falls all that time (2026-11-27: a starter bought 22 LCB-10 with the last 220 credits in the middle of a fight, LCB-10
was not bought for a day by any of the five accounts of the server, their lasers were silent — "does not lose HP", quests stood); large purchases and
lasers unknown — as before; and a shop refusal (a reply with `isError`, it comes in base64) is not a purchase: the log "shop refused",
there is no "did not arrive" mark, a repeat at the next check (2026-11-28: a starter in the middle of a fight bought 21 000 LCB-10, the shop replied
`{"isError":1,…"Error"}`, 2 min later LCB-10 was forbidden for a day for all five MMO accounts, they fired with leftovers). `World`: the line about the state of processors from
`CPUInfo…Command` — only a log.

**2026-11-26, a whole-bot bug:** the reverse portal by the place of appearance is no longer guessed
(`WorldFeed`), pairs of maps without a path — `noWay` in `portals.json` (5-1 → 4-5, `MapCatalog`); in detail — docs/PLAN.md, 5b.12.

**2026-11-26, "Foreign targets" (decided, for all configs):** the target choice does not take an NPC under another player's beam or the target
of another own account (`Targets.shotByOther`, `TargetClaims`); docs/PLAN.md, "Foreign targets".

**2026-11-26, x-8 is a regular map for a re-entry (bug):** `BotRunner.plainMap` counts 1-8/2-8/3-8 as regular (in the maps-config they
have no type): a re-entry for equipment and the leveling ship switch (only they look at `plainMap`) do not wait for the bot to leave
x-8 (a starter hit StreuneR on 1-8 for hours, the main ship's things stayed on the Nostromo).

**2026-11-26, the "Palladium" stage (decided):** `SafePlaces.bases` became public (the stage looks for the station 5-2); the ship
change in the stage is the game's SW (warp), `BotRunner` is not touched.

**2026-11-26, the "Packets" and "Play by hand" windows (for all configs):** `WorldFeed` keeps a packet journal;
`GameConnection.hold/release` — a new hold, changes nothing without a call; the sniffer got an exit through a proxy and its own packet
receiver (the old constructors are the same). In detail — docs/PLAN.md, the buttons "Packets" and "Play by hand".
A ship change on the site at the refusal "only at a station" (2026-12-05, shared code `OrbitMain.switchHangar` and the session loop;
the reason — two starters after Trinity: logout hung, the connection was closed, the ship stayed in space, the site for 13 min
answered "Switching between hangar halls is possible only at a station", the accounts stopped): such a refusal is no longer
waited out — the bot enters the game with the same ship (no more than twice per switch), the module asks for the switch again, and logout
goes the usual way. Other refusals of the site ("once more in …") are waited out, as before. It concerns palladium not in
leveling too: there the same refusal also stopped the account for nothing.
A palladium ship change in leveling — at the base (2026-12-05, chosen): a new setting `modules.palladium.changeAtBase`
(off by default, on only in "Leveling Palladium"). Before, the bot logged out where it stood (`goPortalChange:
false`) — after Trinity this is the Trinity portal on x-1, and a hung logout left the ship in space. Now, if the map has
its own or a common base (x-1 after Trinity, 5-2), the bot flies to it and logs out there; on 5-3 (no base) — still in place.
Palladium outside leveling (a regular palladium config) does not change.

A configuration switch before the login (2026-12-10, a fix to shared code): after a ship change the bot loop could tick on
the last world while the new login was still under way; `ShipSetup` then asked the configuration switch 1 ↔ 2, which needs
the game session, and the loop stopped with a NullPointerException (`GameSession.userId()` of no session) until the session
was started again (seen in live play on a palladium starter). Now `Actions.switchConfig` sends nothing without a session and
`ShipSetup` asks again after its pause. Any account could meet it on a ship change; the only change is that nothing is sent
instead of the loop stopping.

A portal not offered (2026-12-10, a fix to shared code): a promerium trip's ship, back from a failed sale on 2-8, stood on
the portal to 2-7 for over an hour after a relogin — the server offers a portal on the way into its range only, and the
travel waited for the offer without end. `Traveler` now steps out of the range and in again every 15 s without the offer
and says so in the log; it never presses without the offer, which took another ship back through the portal the server
had it at (docs/PLAN.md 4.3). Any account could meet it after a relogin at a portal; a portal that is offered
works as before.

A portal never offered brings a new login (2026-12-10, a fix to shared code): two leveling accounts on one game server
flew after a same-server jump while the server kept the ship at the arrival point. After 3 times out and in with no offer
(about 1.5 min) `Traveler` asks the runner's login again (docs/PLAN.md 4.3). Only the travel at a portal that is never
offered changes; an offered portal and every other part of the bot work as before.


A portal never offered: the packet study (2026-12-11, analysis only, no change). After the restart above, palladium
starters of one faction stood at the portal 2-5 → 4-5 (and 2-8 → 2-7) and went through only after several new logins
(5–8 «not offered» cycles each in an hour). Findings:
- It is not only the second program: «not offered» was logged since the release with the offer check (13 cycles on one
  starter in the first hour), and only on this faction's way through 2-5.
- Moves before «ready» are ruled out as the cause. In 34 logins and map changes of the official client's recordings the
  first `MoveRequest` came 0.2–5 s after the `ReadyRequest`s (once 85 ms before); the bot moved 28 ms after
  `ShipInitializationCommand`, before `LoginResponse` and the `ReadyRequest`s, and the server carried that move out
  (the next login placed the ship at its target).
- The packet record of the bot (`local/record-<account>`, about 1 GB an hour per account, so only for minutes): in a
  working session the server answers about every move with a `BeaconCommand` within ~1 s (46 beacons for 49 moves). In a
  stuck session the first move after the login is carried out, then the ship stands still on the server: one session
  took the next move's direction (`positionAhead` toward the portal) but its position did not change in 40 s, with the
  ship's speed 458 and no packet about a speed change or an immobilising effect; no beacons, no `MapAssetActionAvailable`
  for the portal. The bot reckons the ship at the portal; its next moves start from a point ~1 000 away from the server's,
  the server drops them and closes the connection about a minute later («the server closed the connection»).
- Around the ship meanwhile: an enemy-faction player cloaked on the portal itself, NPCs firing at the ship without a
  pause, the ship killed several times that evening and repaired at the portal.
- Open: why the server freezes the ship. Next steps proposed: record the official client through the same portal and
  compare; let the bot notice that the server stopped answering its moves (no beacons for a few seconds) and take the
  server's last position instead of flying on blind (this would not lift the freeze itself).
- Where (2026-12-11): every one of 97 «not offered» cycles of the starters in the logs was on one game server (2-5 44, 2-8
  24, 2-2 16, 2-3 13; maps on other servers 0), for all five accounts of that faction with their own proxies alike, none
  for the other starters on the same build — a fault of that game server instance, made visible by the offer check (the
  blind press before it hid it).
- A new connection as soon as a freeze shows (2026-12-11, chosen; a fix to shared code): `GameConnection.MoveWatch` — a
  real move (100 or more away from the ship) with no `BeaconCommand` for 12 s means the server holds the ship; the
  connection is closed at once and opened again by the usual reconnect («Connection lost: the server takes no move of
  the ship … — logging in again»), not more often than every 30 s. Measured first: the server answers a real move with
  the position within 2.2 s in the official client's recordings (~1 300 moves) and within 5.8 s in the bot's healthy
  sessions; clicks on the ship's own spot get no answer (47 s in a recording) and are not counted. Before, a frozen
  session lasted about 1.5 min (three steps out of the portal's range, then a new login, or the server closing it).

Local files replaced by the account's own state (2026-12-10): the palladium stage's "passed" (`PalladiumStage.settle`,
`PalladiumKit.wanted`) and the Nostromo engines' flag (`LevelWatch.enginesDue`) — both leveling only. Shared code:
`ServiceVisit` — a login on the Skylab ship with no visit kept on disk goes back to the account's start ship or palladium
collect ship (`ownShip`), as after a visit cut by a stop (docs/SKYLAB.md). Before, it stayed on the Skylab ship till the
start ship's own check took it away without finishing the visit; accounts with neither ship set behave as before.

## Engines: promerium from the hold while there is no Skylab (chosen 2026-11-25)

**2026-11-26, decided: enrichment in leveling — engines with promerium only.** In all "Leveling" configs: lasers and
shields are off, `order: [drive]`, processing in the hold (`refine`) is off, `keepAllBelowLevel` removed, `sellDuraniumAtBase`
off. NPC cargo in the quest configs is taken only while the engines are below the threshold (`cargoWhenLow`, as from the very start).
A full hold — to the nearest base and sell everything by `sellOres` (prometium, endurium, terbium, promethid, duranium), promerium
stays. The reason: over the night of 26.11 four starters' engines never got enriched — there was almost no NPC cargo (4–7 per night per account),
xenomit never. The reason was found the same day: NPC cargo on event days comes in another box — now (Thanksgiving) TURKEY_CARGO, there can be
CANDY_CARGO, PROSPEROUS_CARGO; the leveling configs had only FROM_SHIP, and festive cargo was not taken (TURKEY_CARGO was picked up
only at 01:19–01:27, when the quest 20004 "pick up cargo boxes" opened all kinds). Now all four kinds are in the collection of the "Leveling"
configs, the `cargoWhenLow` rule — for all. Cargo falls where the NPC died — 450–1 200 from the ship, beyond the collection radius 400: NPC cargo has its own radius
`modules.enrich.cargoRadius: 1200` and priority −1 (before the bonus box, which has 0) — chosen 2026-11-26. For analysis — the line "Cargo from the ship (type) at N not taking: reason" (`BoxPicker`, only in the leveling quest
configs, once per box). The description below (lasers, shields, processing) is history.

- All "Leveling" configs: enrichment (`modules.enrich`) — engines with promerium when the lab has less than 10 000 (5 000 chosen
  2026-11-25, 10 000 from 2026-12-10; 1 unit of promerium ≈ 10), up to 500 at a time. NPC cargo (`FROM_SHIP`, ore): the farming configs x-1…x-3 always pick it up (ore —
  for credits); "Leveling … Quests" — only while the engines are below the threshold (`modules.enrich.cargoWhenLow`, `BoxPicker.cargoWanted`),
  a quest to collect cargo picks it up always (the quest module lifts this condition for its work). Ore selling (`sellOres: [0, 1, 2, 4, 5]`, chosen 2026-11-25): while the engines are
  below the threshold (or the lab is not read yet) — raw ore, promethid and duranium are not sold, they go to promerium (`CargoCare.keepEnrichOres`
  with `refine`); charged — sold by the list; promerium and xenomit are never sold; the sale by a quest is its own.
  No xenomit in the hold — raw ore is not kept (promerium cannot be made from it), it is sold; promethid and duranium stay until xenomit
  (live 20:44: the hold got clogged with 1 300 raw ore without xenomit, the bot stopped taking cargo).
- Before level 17 (BL maps) ore is not sold at all (`modules.enrich.keepAllBelowLevel: 17`, chosen 2026-11-25):
  engines first — with promerium (below 5 000), lasers — always (no threshold, "you cannot have too much on lasers"): promerium, if
  the engines do not need it now, otherwise promethid (`items.laser.ores`, `promeriumAfterDrive`, `order: [drive, laser]`, up to 60 times an
  hour; chosen 2026-11-25). Ore is not mixed in the lab: when promethid goes to the lasers and the hold has free
  promerium, promethid is not topped up and runs out by itself, then — promerium. From level 17 — the rule above.
  An exception: raw ore that endurium will not process (terbium or prometium more than 4 × endurium + 100) is sold —
  2026-11-25: 1 442 terbium with 33 endurium clogged the hold, there was nothing to process and sell, the bot stopped taking cargo.
- Moves that wait for a base station for more than 10 min — a re-entry: logout in place, an offline layout, entry (`BotRunner.requestRefit`,
  the same branch as the ship switch, to its own hangar; chosen 2026-11-25). While waiting — an advisor round every 10 min.
  In the first round after entry the waiting moves (bought, won, left from last time) — a re-entry at once: the bot lays out
  itself, nothing has to be done by hand.
  Logout at a re-entry and a switch — the bot's usual way (to a portal or the base, the fight first), not in place: on 2026-11-25 on 1-4 NPCs hit
  the standing ship and interrupted logout 8 times (the program was closed by hand, the ship entered with HP 20 % and went for repair).
- Duranium (chosen 2026-11-25): on a map with its own company's base — sold as soon as there are 100 or more, without waiting for
  a full hold (`modules.enrich.sellDuraniumAtBase`, `CargoCare.duraniumAtBase`); on other maps — into shields
  (`items.shield` with duranium, `awayFromBase`). The enrichment order: engines, lasers, shields.
- Processing in the hold (`Refiner`, `modules.enrich.refine`, only these configs): prometium 20 + endurium 10 → promethid, terbium 20 +
  endurium 10 → duranium (endurium is split, first what there is less of), promethid 10 + duranium 10 + xenomit 1 → promerium; one
  processing at a time with a 6 s pause; the log "Processing in the hold: …", "Enrichment: engines ← …".
- Xenomit comes in NPC cargo: from 20:32 the bot made promerium itself and topped up the engines (it was 40 before the bot, became 86).

## ECO-10 rockets (chosen 2026-11-25)

When the ship has a rocket launcher (heavy weapon), in each round the advisor buys ECO-10 if there are fewer than 10: 20 pieces
(1 500 credits per rocket — 30 000; until 2026-12-03 — 100 pieces for 150 000 when fewer than 50: too expensive for starters)
from credits above the plan's reserve; it does not wait in the equipment queue — it is a consumable
(`LevelWatch.launcherRockets`). The rockets in the launcher are chosen by the fight (`loot.launcher` = ECO-10), the volleys — by the "Rocket launcher" processor.

## Auction results as of 2026-11-25 22:05

Won at 10 000 each: Goliath Bastion (18:57), the auto-repair processor, Hellstorm-2, the "Rocket launcher" processor (20:57). Not won:
slot expander 2 (20 000), the auto-rocket processor (20 000; at 21:58 a bid of 53 000 was not accepted by the site — "mine 0"; now the page of
an unaccepted bid is saved to `local/debug/auction-bid-*.html`).

## Dispatch (chosen 2026-11-25)

"Leveling" configs: dispatch is on (`modules.dispatch`): 2 retrievers R-01 for credits (200 000 each), sending — only if after
payment 330 000 credits remain (`keepCredits`: the plan's reserve 30 000 + Scalpel II 300 000 — equipment first). Ready
retrievers are collected as usual (`DispatchCare`). How many slots a new account has and whether to buy a second — check live.

2026-12-11, chosen: the starters fill all 5 slots. Every "Leveling" config (now also "Leveling Palladium" and "Leveling
Trinity", which had no dispatch block, so the palladium starters sent no retrievers) has `count` 5, `buySlotsAbove` 400 000
and `buySlotsUpTo` 5: an account holding 400 000 uridium or more buys the 3rd, 4th and 5th slots (50 000 + 100 000 +
100 000) one after another, by the rule in docs/DISPATCH.md, and keeps R-01 in all five. Why: retrievers are the steady
diametrion source (one account with 4 R-01 slots got ~43 a day, docs/PLUS-SHIPS.md), and R-01 costs only credits. Isolation:
the purchase is new code in the shared `DispatchCare`, run only with `buySlotsAbove` above 0, which only these configs set;
other configs send and collect exactly as before.

## Auction (plan, not done yet)

Recon by reading only: `scripts/site-recon.sh [account]` logs into the site and saves into
`local/recon/<date>-<account>/` all shop tabs, the auction page, the hangar list and the active hangar — secrets masked,
a 4–9 s pause between pages, nothing is bought or bid. The master password is asked in the terminal.

- Read the hourly auction (the page `internalAuction`, parsed as a reference bot's `AuctionData`): lots, leader, current bid, my bid.
- A few minutes before the end of the hour: the lots needed by the plan by priority (Goliath Bastion → Goliath and its designs → G3N-7900 → Iris → LF-3 →
  B02; daily — Aegis Elite → Aegis), the budget — free
  credits minus the ammunition reserve, distributed among lots.
- After a bid — watch the lot until the end; outbid — a new evaluation and a bid if the money suffices.
- After the hour — what was won (by hangar/inventory), at once onto the ship or into the drones.
- Iris: before bidding check for a place for the drone; none — sell one Flax, then bid (Flax — no more than 6).
- Unknown (recon by reading first): the bid step and minimum, when credits are deducted, whether they are returned on an outbid.

## What must be done in the bot

| Part | What | State |
|---|---|---|
| Hidden log | `logs/leveling-<a>.log`, logger `orbit.level`, not in the window | done |
| The "Leveling" folder | a built-in closed config folder, like "Default" | done |
| Account snapshot | level, money, ships, slots, what stands in configs 1 and 2, storage (ammunition by count), the number of drones — from the site (`getHangarList`, `getHangar`) and the game | done (drone equipment — fields to the log when a drone appears) |
| Plan and advisor | subgoals from `plan.json`, the first unfinished, what is lacking, what it would buy — to the leveling log | done |
| Config change | the strategist: quests ↔ farming x-1…x-3 (`Strategy`, `LevelWatch.switchTo`) | done, switches by itself |
| Shop purchase | ships, lasers, generators, drones (`ajax/shop.php`, like ammunition; `Shop.byLoot`, `Shop.purchase`) | done, buys by itself by subgoal |
| Equipment | lay out into the slots of the ship and drones in configs 1 and 2 (`inventory.php move`) | calculation for the ship (`FitPlanner`) — to the log; no moves; drones — later |
| Auction | reading (`AuctionBoard`), calculation (`BidPlanner`), bids in the last minutes, watching, outbid — again (`AuctionWatch`) | done, bids by itself |
| Skylab | a queue of module upgrades (plan — `docs/SKYLAB-LEVELING.md`) | no, a draft plan |

## Bids in practice (`AuctionWatch`, approved 2026-11-25 — for everything the plan advises)

- The auction flow runs beside the advisor, only on "Leveling" configs. It reads the hourly auction, sleeps until the last ~2.5–3 min
  of the hour; there: the page + the daily list → `BidPlanner` → bids that are "now": the page form (`reloadToken`, `auctionType`,
  `subAction=bid`, `lootId`, `itemId`, `credits`, the button) at `indexInternal.es?action=internalAuction&reloadToken=…`; from the reply —
  the new token and "my bid" for the lot, the site's text if any. It looks again every 45–60 s until 15 s before the end: outbid — a new
  bid if the money suffices. Daily lots — in the last hour of the day (in a 5 min window).
- Money — from the game at the moment of the bid; ships, drones, equipment — from the advisor's last snapshot.
- Chosen 2026-11-26: the last 2 min of the hour — it looks every 10–15 s and bids until 5 s before the end (it was 45–60 s and 15 s:
  at 22:59 all three lots were outbid in the last seconds); the bid ceiling — the median price of the lot in the hourly auction's chronicle
  (`AuctionBoard.medians`, read before bidding), a lot without sales in the chronicle — up to 50 000.
- Own accounts on one server bid on the same lots and may outbid each other — that is as it should be (chosen
  2026-11-27; the fix "do not outbid your own" was cancelled).
- Everything — to the leveling log ("auction, until the end of the hour …", "auction: bid N on … — HTTP …; the lot now: bid …, mine …").
- To learn live: the bid step, whether credits are deducted at once and returned on an outbid, what the site writes.
- The first bid 2026-11-25 18:57:40: 10 000 on Goliath Bastion — accepted by the site (HTTP 200, the reply has the lot "bid 10 000, mine 10 000"),
  nobody outbid it until the end of the hour. Fixed after it: a lot from the hidden "my bids" table on the page was counted a second time
  (the budget subtracted the bid twice); after the end of the hour the flow did not sleep until the next one but looked every minute; the page stub
  ("this text will be replace on ajax call") was written as the site's reply.

## Bid calculation (the advisor, `BidPlanner`)

- The needed lots are the auction lots of each unfinished goal: first the chain in order, then the side ones. One lot per goal (a second
  Goliath design is not needed; G2 and G5 share the Goliath lots): the first of its list that I lead, otherwise the first affordable
  (Aegis Elite is expensive — a bid on Aegis).
- Budget: credits − the plan's reserve (30 000 for ammunition) − my leading bids (I assume the site holds them; to check).
- Bid: 10 000 on a lot without bids, otherwise current + 10 000 (the site's step is not known yet). A lot I lead — I do not touch.
- Time: hourly — in the last 3 min, daily — in the last 5 min; earlier — I write when I would bid.
- Iris with 8 drones — first sell one Flax (while the numbers of Flax and Iris separately cannot be read — by the total number of drones).
- The log: "auction: lots …, until the end of the hour … s" and "bids (advisor mode — not bidding): …" in each advisor round.

## Shop purchase (in practice, approved 2026-11-25)

2026-11-26: a price in the shop lower than the plan — the purchase goes (before, any difference counted as "the plan is outdated": G3N-7900 cost
1 900 uridium against 2 000 in the plan, and over the night no account bought engines for uridium). More expensive than the plan or in another currency —
still not bought. Drones (Flax): each next is more expensive (the second — 200 000 against the first's 100 000), in the plan the price is raised
to 200 000; a drone more expensive than the plan is still bought if the credits above the reserve suffice (decided 2026-11-26) —
one per round (after each the price grows: a starter's fourth Flax 800 000; before, the price × the whole number was needed at once, and with
2.18 million free it bought none).
The Flax price ceiling — 800 000 (`buy.maxPrice` in `plan.json`, chosen 2026-11-26): the bot does not buy more expensive and writes
"above the ceiling" (the fifth Flax cost 1 520 000, the sixth — 1 600 000). The remaining drones up to 6 — Iris from the auction.

## SOLAR_CLASH promotion boxes (approved 2026-11-26)

In the "Leveling" configs `collect.boxes.SOLAR_CLASH` is on, like bonus boxes (wait 0, priority 0). They were collected by hand
on a starter (a recording in `recordings/`, 2026-11-26): 42 boxes on 1-5 — ammunition (LCB-10, MCB-25, SAB-50), rockets PLD-8 and WIZ-X,
ECO-10 and SAR-02 for the launcher, harpoons, GSP coils, fireworks, uridium, jump vouchers, xenomit. It is already
collected in all configs (39 configs).

## Drones: Flax before the P.E.T., Iris from the auction, equipment (chosen 2026-11-26)

- Flax for credits is bought before the P.E.T. — this is a purchase "in another currency" while the goal is a P.E.T. for uridium (G4 after G3a in the chain,
  but the P.E.T. does not need credits). Iris is bid on at the auction from any level (G6, as it was; there were no bids while the credits were held
  for "X").
- Drone equipment — the same layout (`FitPlanner.drones`, in the game — at the base station, otherwise a re-entry): the order in `plan.json`
  `fit.drone1` (config 1, combat: lasers not on the ship — for the five, LF-2 and LF-1) and `fit.drone2` (config 2, running:
  shields, SG3N-B02 first). Places of a drone: Flax — 1, Iris and better — 2. An item not from the order or not among the best is taken off first.
- The request (from `inventory.swf`, `DragComponent`): the same `move`, `to {"configId":c,"target":"drone","slotset":"default",
  "droneId":"<id>"}`, taking off — `from` with `droneId`. The drones and their items — `config.<c>.drones.<id>.EQ.default` in `getHangar`
  (`SiteHangars.droneView`). The first move on a live account — check by the lines "layout: put … into drone …".
- S8 "SG3N-B02 shields into the drones of config 2" — a side goal with an auction, up to 8 shields (a shield per drone).
- The Havoc droid design (a Zeta reward; a full set — a damage bonus; since 2026-12-06): each Havoc from the
  inventory is put on a drone without a design, one per drone; a drone with another design keeps it (`FitPlanner.designs`).
  Only on the main ship, not on the Nostromo (a rule; `LevelWatch.havoc` in the layouts of the main ship — at the
  base station, offline, before the palladium stage starts). The design put is remembered by the bot (`LevelWatch.DESIGNED`): the first
  layout put Havoc and at once tried again in the Nostromo layout, the site refused. A design belongs to the drone, not to the configuration: on the site
  `general.drones[].DE` (the design's loot, empty — none). The request from `inventory.swf` (`DragComponent`): `action=moveDroneDesign`,
  `from {"configId":1,"target":"inventory","items":[id]}`, `to {"configId":1,"target":"drone","slotset":"design",
  "droneId":"<id>"}`, the reply `ret.success`, `ret.newEffects` (`Hangars.moveDroneDesign`). Not checked live yet — watch the first
  placement by the line "layout: equip drone_designs_havoc … to drone …" or "layout: failed".

A purchase in another currency: while the current goal waits for one currency (credits for scalpels — for 15 Bastion slots about 4 million), the first
next goal of the chain for another currency (uridium — G3N-7900, 2 000 each) is bought when it suffices: uridium does not lie idle
(2026-11-25: 727 uridium with a goal in credits). The log: "buying in another currency: …".

When the advice is to buy, the advisor reads the shop tab of this item (Ships, Laser, Generator, Drones), finds the item by item id
(for drones the shop key is a number), checks the price and currency against the plan and
buys — no more than the shop's limit at a time (`Shop.purchase` with the item's tab as referer), the site's reply ("result") — to the leveling
log: "shop: bought N × … — site: …" or "not bought — site: …". Price or currency does not match the plan — it does not buy
("the plan is outdated"). The plan's reserve (30 000 credits) is not spent. The purchase goes to the storage; the layout puts it at the base station or on entry
(`inventory.php move`).

## Switching to the best ship and the layout in practice (approved 2026-11-25)

Logout for a re-entry for equipment and for a switch (2026-11-26, decided): only on a regular map (`normal` in the
maps-config: x-1…x-8), the usual way — at a regular portal of this map or at the base. In gates and other separate maps it waits until the
ship returns (a starter on 26.11 02:44 jumped into the starter gates, and logout began there — the server cancelled it again and again).

- The order of ships for flying — `plan.json` → `ships`: Solace+, Solace, Aegis Elite, Aegis, Aegis Veteran, Goliath Bastion, Goliath and
  its designs, Nostromo, Piranha, Liberator (Citadel — not for flying, for the future for the hold).
- The advisor's round: there is a ship above the current one (won at the auction, bought) — it asks the bot to switch (`BotRunner.requestShip`: when the module is not
  busy — logout in place, a hangar change on the site, entry — the palladium path). On the new ship in the next round — the layout.
- The layout (`FitPlanner`) is now done in practice: each "take off/put on" is a site request with a pause, to the leveling log; after —
  a re-entry (`GameConnection.refresh`), so that the game reads the equipment. Extensions (`fit.extras`): REP-4…REP-1, JP-02, JP-01.
- The first case: Goliath Bastion, won on 2026-11-25 at 19:00 for 10 000 credits.
- Live: in the game the site changes equipment only at the base station ("Equipping is impossible… A station with a hangar…" — when the ship went
  away from the base); the Bastion after the switch entered empty and flew into a fight (stopped by hand, without a fight). Now equipment is moved and
  laid out **offline**: at a ship switch (`OrbitMain`, after the hangar change on the site, before entry — `LevelWatch.fitOffline`:
  from other hangars everything is taken off, the active one is laid out by the plan; checked 19:17 — 23 moves without errors). In the game the layout is
  only at the HQ station of its company (within 1 500), otherwise it waits. By hand: `scripts/site-recon.sh 7 fit` (the account is not in the game).

## Layout by configs (the advisor, `FitPlanner`)

2026-11-26: places for extensions — the site gives a ship `extras` without the expander; the slot expander adds places by the game's
text: SLE-02 +4, SLE-03 +6, SLE-04 +10 (checked offline: G-Bastion "extras 3" with SLE-02 accepted a fifth processor). The processors
AROL-X (auto rocket launch) and RLLB-X (rocket launcher autoloader) by the game's text are switched on on the map ("Processors"): the leveling bot after
each entry sends `ActivationStatedRequest` (type 0 and 1, "on"), the server's reply — to the log ("Server: auto rocket launch …").
It did not switch on that way (no server reply, the launcher spent no rockets) — now as the client's "Processors" section: an item of the category
`cpus` (AROL-X, RLLB-X), if not selected, — `MenuActionRequest` "activate"; the list of the game's processors and their state — to the log once
per session. Rockets for AROL-X — PLT-2026 (decided): `loot.rocket` in the "Leveling" configs, auto-purchase 300 pcs when
fewer than 100 (500 credits each). ECO-10 for the launcher — 20 pcs for 30 000 when fewer than 10 (until 2026-12-03 — 100 for 150 000 when fewer than 50); since 26.11 also in the purchases of the
"Leveling" configs (a check every 10 s, not once per advisor round — with RLLB-X on, the launcher spends 100 rockets in under half an hour). They are bought
only while RLLB-X is in the game and on (`modules.buyNeeds`; for a starter without RLLB-X — ECO-10 are not bought).
ECO-10 are expensive (100 pcs = 150 000 credits; a starter on 2026-11-26 bought 5 times in 50 min): `modules.buyLimit` in all
"Leveling" configs — only with credits from 500 000 and no more often than once in 20 min (approved 2026-11-27; 2026-12-01 for the sake of "rockets getting bought" — from 60 min to 20: 100 rockets with RLLB-X go in 15–30 min, the launcher stood empty,
"No rockets for the launcher" 18–37 times a day on each starter; up to 300 rockets an hour = 450 000 credits, a starter's income ~1.1 million/h). The same limit applies to the purchase of ECO-10 by leveling itself (`LevelWatch.launcherRockets`, 100 pcs at a time,
when the game has fewer than 50): it bought them every half hour on each account on top of the purchase list. The two purchases have their own timers.

- The order "better — worse" — in `plan.json` → `fit` (data, not code). Lasers (damage to NPCs from the shop): Prometheus, LF-5, LF-4, LF-3 (175),
  Scalpel II (165), LF-2 (140), Scalpel I (130), MP-1 (75), LF-1 (65). The ship's generators — engines only (chosen:
  shields — in the drones): G3N-7900 (+10), 6900 (+7), 3310, 3210, 2010, 1010; while there are fewer engines than slots, a free
  slot is taken by a shield (chosen 2026-11-25): B02, FS-02, FS-01, B01, A03, A02, A01 — an engine arrived, the shield yields.
- For each config (1 and 2) and slot set: the best items of this hangar (in the storage or standing here; one item may stand in
  both configs) take the slots. If there is no room — first the worse is taken off (an item outside the order, a shield among generators — the worst),
  then the better is put on. Items standing in another hangar are not touched.
- The log: "layout (advisor mode — not moving): take off … / put on … into config N …" or "everything in place".
- A hint by the hero's faction (1 MMO, 2 EIC, 3 VRU): "faction N: the config is of another faction — "Leveling … Quests" is needed, now "…"" —
  only when the account's config is of a foreign faction.

## To check on a live account (later)

Chosen 2026-11-25: everything below is checked when a new account is started from scratch on this mode — on a config of the
"Leveling" folder; until then purchases and bids stay advice in the leveling log.

1. The advisor in the game: the log `logs/leveling-<account>.log` is written, its lines are not in the window; the snapshot, advice, "would send" for the shop and the bids
   look true (level, money, slots, time to the end of the auction).
2. One trial purchase in the shop — the cheapest by the plan, when the credits suffice: the reply `result`, the new price (`updatedPrice`),
   the item appeared in the hangar (`getHangar`).
3. Put the bought item on: `equipItems` or `inventory.php move` into configs 1 and 2, check by the hangar.
4. One trial bid at the auction — the minimum (10 000) on a cheap needed lot: the bid step, when credits are deducted,
   whether they are returned on an outbid, what the page shows after the end of the hour and who won.
5. The first Flax: how a drone looks in `general.drones`, how it is equipped by configs (damage in 1, shields in 2), whether the next one's price grows,
   how the site sells a drone (the request, the sale price).
6. The strategist: the switches quests ↔ farming are seen in the leveling log and the window header; "no quests" really leads to farming x-N, and
   half an hour later — back to quests; earning per hour is measured by kinds.
7. After each step — corrections to the plan and to `docs/recon/SHOP-AUCTION.md`; purchases and bids are switched on one step at a time, with approval.

## The advisor (how it works now)

On when the account's config is from the "Leveling" folder. A minute after entry and then once per 30 minutes: it reads from the site the hangar list
and the active hangar, from the game — level, credits, uridium; writes to the leveling log the snapshot, the current subgoal, what is lacking and what it would buy
(or how much more to save), reads the hourly auction and the daily list and writes which bids it would make. It buys nothing, bids nothing, switches nothing. The `getHangar` reply fields by configs (where the drones are) — once
to the log, to learn their structure.

## Galaxy Trek on the starters (2026-12-06)

Every config of the «Leveling» folder has `modules.quests.trekDailies` on (docs/GALAXY-TREK.md §8). The configs of another
module than «Quests» also have the quests alongside on (`alongside`), so the NPCs' cargo boxes are picked for a cargo
mission, with the alongside crafts and time-limited quests off (`craft`, `diminishing` false): the crafts spend credits
and uridium the plan keeps for equipment. Only the leveling configs changed.

## A reference starter-chain module: structure and an implementation plan (analysis 2026-12-06)

A common leveling module for new accounts («levels new accounts through the starter quest chain») was read at the
bytecode level. Its texts and numbers are encrypted, so known are: the settings, the states, the rules on booleans and
small literals, the record types, and the game requests it sends. Not known: quest ids, map ids, distances, timeouts and
the contents of its batch tables. The ids we need come from the game's own data instead (`docs/QUESTS.md`,
`docs/quests/*.md`, `local/quests-seen.json`).

### 1. Settings of the reference module

| Section | Setting | Default | Meaning |
|---|---|---|---|
| General | company (unset / MMO / EIC / VRU) | unset | the company chosen for a new account |
| General | show the account level in the window | on | |
| General | show quest status lines in the window | on | at most a fixed number of lines, «current/goal» per condition |
| Levels 0–7 | on | off | the starter chain |
| Levels 0–7 | clan tag | empty | the clan to apply to for «be in a clan»; a button applies at once |
| Levels 0–7 | stop at level 7 | on | |
| Levels 7–17 | on | off | |
| Levels 7–17 | respect the NPC table | off | kill only what the general NPC table allows |
| Levels 7–17 → player quests | players to kill (a tag of the player list) | — | targets for «kill players» |
| Levels 7–17 → player quests | use one NPC family instead | off | |
| Levels 7–17 → player quests | maps to visit | none | the maps where it looks for targets |
| Levels 7–17 → player quests | change map after N minutes | 5 | |
| Prometheus quests | on, respect the NPC table, safe mode | off | |
| Afterwards | on, working map (0), respect the NPC table, player quests (as above) | off | after the chain: any quest that can be done on the map |

### 2. Stage choice (read fully)

The number of stages switched on is counted; more than one → «conflict», the module does nothing and says so. Otherwise
the one that is on, checked in the order 7–17, 0–7, Prometheus, afterwards; none → off. A stage never switches to the
next by itself: the person moves an account from stage to stage.

### 3. States (51, in their order)

off, conflict; **7–17 single quest**: travel → find the giver → approach → open the giver → wait for the list → accept →
wait for the condition tree → farm → wait for completion; **7–17 batch**: travel → approach → open → accept →
privilege → wait for the trees → farm → wait for completion → batch done; **7–17 player quests**: wait, farm players,
farm NPCs; **7–17 ore**: ore boxes, ore update; 7–17 done, 7–17 unavailable; **afterwards**: travel, select, farm, idle;
**0–7**: travel, quest travel, find the giver, approach, open the giver, accept, farm, slot bar, travel to sell, sell, map
asset, enter the gate, gate, grind, return, wait, wait for the list, wait for an offer, stalled, done.

### 4. How it works a quest

- **Phase of a quest** (from its open conditions): slot bar, travel, field (kill/collect), sell, map asset, starter gate,
  clan, Skylab, giver, unknown.
- **Conditions it handles:** kill (any, NPC, NPCs, player, players), damage (NPCs, players, any), collect (loot, bonus
  box, bonus box of a type, booty box of a type, ship loot, ship design loot), cargo, on map, visit a map type, visit a
  map asset, visit the quest giver, put an item in the slot bar, sell ore, finish the starter gate, be in a clan, Skylab to
  a level, ore update.
- **Targets** of a quest: NPC names from the condition's matches, «any NPC», box types, and a gather target it cannot map
  (logged once). Names are compared by a normalised match; a name prefix marks special NPCs; some box kinds are taken
  only from ships. Kill and collect are the ordinary NPC killer and collector with an «include» and a «veto» filter; with
  «respect the NPC table» the table's own rules apply as well.
- **Maps are slots per company**: slots 1–4 — the company's x-1…x-4; slots 5…8 — its upper maps, computed as
  `first upper map + (company − 1) × 4 + (slot − 5)`; special slots for 4-5, 5-1, 5-2, the hunting map, the BL map and the
  starter gate's map. A mission step is (quest, map slot, «while killing NPC …», a map whose counter counts) or a fixed
  map id.
- **At the quest giver:** the nearest giver on the map; fly to it; send «giver approached»; wait for the list (with a
  limit); ask the quest's info; a pause after the info; accept with a limited number of tries and a resend after a time;
  when the server keeps the giver «out of range», a wider approach distance after a while (logged once). The lowest
  starter quest first; the running ones are collected up to a maximum.
- **Batches** (7–17 and Prometheus): a fixed table of batches — quests, the map slot of their giver, the steps. All quests
  of a batch are accepted at one giver, then a **privilege request** names the tracked quest (sends without an answer
  are counted; after a limit no more), then a pause until the condition trees settle (with a give-up time), then the steps
  in order. A finished mission is latched so a later empty list does not make it «not done». A final wave of quests at a
  centre map from a level, follow-up quests, and a target level announced once.
- **Starter gate:** activation of the gate's map asset, a «gate missing» line once, latched when done.
- **Skylab:** a trip only when it is worth it (the Skylab quest's level reached); a second visit if the panel did not
  show the level.
- **Ore sale:** to the refinery's map, open trade, sell each ore type with a pause between clicks, a time limit.
- **Ore update:** a lab update with the ore into the laser or the rocket slot (resend guard); missing ore — first ore
  boxes.
- **Slot bar:** the item to the bar named in the condition (resend guard).
- **Clan:** apply to the clan of the tag; a line once when the tag is empty; done when the hero has a clan id.
- **Player quests:** a target with the tag on the chosen maps, the maps in a fixed order, changed after N minutes;
  approach to a set distance; a player with the PvP-protection effect is skipped; no target — NPCs (one family if chosen).
- **Afterwards:** choose a quest whose every open condition is one it can do, remember the ones it cannot (logged once),
  work on the working map, idle when none.
- **Stalls:** a quest that does not move is marked stalled; the tree may come late (a grace time for the centre object).
- **Safe mode:** hunt an NPC → drag it to a portal in steps (giving up when the NPC stays too far) → hold and fight it at
  the portal.
- **A central plan:** the next step (idle, wait, stop, work, accept, grind, park, skip; with the quest, phase and map) is a
  pure function of the account's state; it is published to the manager, which can show it and drive every account.

### 5. Against ours

Already here (`QuestModule` with `types: STARTER`, `do: GIVER/VISITMAPS/SLOTBAR`, `LevelWatch`, `LevelPlan`): the chain
by giver with approach/info/accept, the lowest starter first, kill and collect with the NPC table and the work's own
NPCs, the slot bar, ore sale, the starter gate by its asset, map assets, Skylab (`SkylabPlanner`), cargo, the quest
progress in the window, stall detection (`stuck`, `UNDOABLE_NS`), the company choice in the leveling configs, and stages
that follow each other by the plan (`plan.json`) instead of by hand.

Missing, with the quests that need it (`local/quests-seen.json`):

| Feature | Condition | Quests seen | Effect today |
|---|---|---|---|
| Join a clan | `IN_CLAN` 66 | 1 «Parting Advice» (be in a clan 1; 50 000 experience, an LTM-HR module) | not doable, left |
| Player quests | `KILL_PLAYERS` 28, `KILL_PLAYER` 61, `DAMAGE_PLAYERS` 30 | 109006, 109010, 109015 (1 player), 110005 (5), 110011 (1, on 1-4 or 3-4), 111003, 111005, 111008, 112001–112003, 112013, 112019/112026 (damage 750 000 on R-Zones), 112020/112027 (5 on R-Zones), 113004, 113007, 114003, 114010, 114018, 114020, 312000 (daily, 3 on R-Zones) | not doable, left; rewards up to 2 000 000 experience and 2 500 uridium each |
| Ore update | `USE_ORE_UPDATE` 72 | 700050, 700051, 701050, 701051, 702050 (season dailies: promerium/seprom into rockets or lasers, 30–80 each) | `Enricher` enriches by its own thresholds, not for the quest |
| Privilege request | — (`QuestPrivilegeRequest`) | after accepting several quests | the server's privileged quest is only read (`QuestBook.privileged`) |
| Safe mode at a portal | — | dangerous quests (Prometheus, BL) | none |

### 6. Implementation plan (leveling only, off by default, nothing changes for other configs)

Every item below lives behind a key of `modules.quests` that is off by default and is turned on only in the read-only
«Leveling» configs (the isolation rule above). Each gets a test with a recorded or built world, a journal line, the en
key + ru + uk texts, and a line in the config window's «Season and quests» part.

**6.1 Join a clan (`IN_CLAN` 66).**
- Keys: `modules.quests.clanTag` (string, empty = off), `modules.quests.clanMessage` (string, default empty).
- Packets (all generated already): `ClanSearchNameTagRequest{lookup}` → `ClanSearchNameTagCommand{lookup,
  infoCommandList: ClanNameTagInfoCommand}` (the clan id by its tag); `ApplyClanRequest{clanId, message}`; the answer
  and the membership come through the clan commands and `WorldSnapshot.Hero.clanId`.
- `World`: keep the last search result (lookup → clan ids and tags) in the snapshot; nothing else per tick.
- `QuestModule.work(...)`: for an open `IN_CLAN` condition with `clanTag` set — a work «clan» that needs no travel: send
  the search once, on its answer pick the entry whose tag equals `clanTag` (case-insensitive), send the application
  once; then wait (the condition is passive until `hero.clanId != 0`). Resend at most once an hour; an unknown tag or no
  answer within 30 s → a journal line once and the quest is left for this session. With `clanTag` empty the condition
  stays undoable as today.
- `doable`: `IN_CLAN` counts as doable only when `clanTag` is set or the hero already has a clan.
- Risk: the clan must accept; an application that is never accepted keeps quest 1 open — it is a mission that blocks
  nothing (the chain goes on without it).

**6.2 Player quests (`KILL_PLAYERS` 28, `KILL_PLAYER` 61, `DAMAGE_PLAYERS` 30).**
- Keys: `modules.quests.players.enabled` (off), `players.names` (list of names or ids to hunt; empty = any enemy of
  another company), `players.maps` (map ids; empty = the condition's own maps, else the company's x-4/x-5 where enemies
  meet), `players.rotateMinutes` (5), `players.maxLevelGap` (a target at most this many levels above the hero, default
  2), `players.npcFallback` (on: farm the quest's other conditions or NPCs while no target).
- Targets: ships of `WorldSnapshot` of another company (or in the list), not in our group or clan, not the program's own
  accounts (`FollowBoard`), **without PvP protection** (the protection effect from the ship's modifiers; the newbie
  protection on x-1/x-2 and the after-revive invulnerability — no attack), not cloaked, alive, within the map's safe
  zone rules (not inside a base or portal protection radius).
- Fight: `PlayerFight` as in the Behemoth module (its ammo, `PlayerSupport` items if configured); the condition's map
  limit («on 1-4 or 3-4», R-Zones) taken from the condition's matches; R-Zone quests stay undoable unless a portal is
  known (as today).
- Map rotation: on a chosen map without a target for `rotateMinutes` → the next map of the list in order (wraps).
- Safety: the account's own flee rules apply first; a player who has killed us twice in this quest is left (the same
  counter as the offender rule); after a death the quest is paused 10 min.
- `doable`: player conditions become doable only with `players.enabled`; damage conditions count the damage the server
  reports (`progress`), no own counting.

**6.3 Ore update quests (`USE_ORE_UPDATE` 72).**
- The condition's matches name the lab item (lasers / rockets) and the ore (promerium / seprom); the goal is the amount.
- Work: when the hold has the ore — `Actions.labEnrich(item, ore, count)` (laser 0, rockets 1, the ore's `OreTypeModule`
  number) with `count = min(goal − progress, aboard)`, then `Actions.labInfo()` to refresh; when it lacks the ore —
  refine it (`Actions.labRefine`, `LabRefinementRequest`; promerium from prometid and duranium, seprom from promerium on its maps) or, failing
  that, collect the raw ore on the account's maps; a journal line «ore update for quest …: N of M».
- `Enricher` keeps its own thresholds; the quest's update is on top and does not wait for them.
- Guard: one update per 5 s, the progress checked 8 s after; two updates that did not count → leave the quest for the
  session.

**6.4 Privilege request after accepting.**
- After the bot accepts quests at a giver and the server's privileged quest is not one of ours (the `privileged` field of `Quests`, from `QuestPrivilegeCommand`) —
  send `QuestPrivilegeRequest{questId}` for the quest it works first; at most once per quest per minute; after three
  sends without a `QuestPrivilegeCommand` naming it — no more for that quest. Purpose: the quest window and the
  server's tracked quest match the work (the client does the same when a quest is pinned).
- To check first on a recording whether any counting depends on it; if nothing does, keep it only as the client-like
  behaviour.

**6.5 Safe fight at a portal (dangerous quests).**
- Key `modules.quests.safePortal` (off), only for quests on maps the leveling plan marks dangerous (BL maps, Prometheus).
- Steps: pick the quest's NPC nearest to a portal; approach it to lock and fire once; fly back towards the portal in
  steps of ~300 while the NPC follows (it stays within ~700 of the ship, else give up and pick another); at ~200 from the
  portal stop and fight; on the flee rule's danger — jump through the portal at once.
- Reuses `SafePlaces`, the portal list of `MapCatalog`, and the existing flee and jump actions.

**6.6 Small things worth taking.**
- A «conflict» check in `ConfigCheck` when a leveling config enables two exclusive stages (not needed while the plan
  orders the stages; kept as a note).
- A latch for missions seen completed, so an empty or late list does not bring a finished mission back (check
  `QuestBook` against a relogin recording first).
- A wider approach to a giver after 20 s «out of range», logged once.

### 7. Order and checks

Proposed order by worth: 6.2 player quests (the most experience and uridium in 109xxx–114xxx), 6.1 clan (one mission,
cheap), 6.3 ore update (season points), 6.4 privilege, 6.5 safe portal. Each: unit tests (worlds as in `bot/src/test/java/orbit/bot/run/QuestModuleTest.java`),
a live run on one starter with the journal watched, the load measured after (nothing per frame: target search once per
tick on the snapshot already built). Not decided yet — needs approval before any code.
