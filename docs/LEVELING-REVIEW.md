# Leveling ("Starter") mode: code review of 2026-12-09 — open defects to fix

A full read of the leveling mode: the app side (`LevelWatch`, `AuctionWatch`, `TrinityDaily`, `ZetaSunday`, `CannonCare`,
`AccountFactions`, `gui.StarterChoice`), the planners (`orbit.bot.level`, `plan.json`, `Shop`), the quest side used by the
starters (`QuestModule`, `QuestGiverVisit`, `CargoCare`, the "Leveling * Quests" configs) and the local live logs.
Nothing was changed by the review. Line numbers are those of `dev` at 0ebbb5a9.

The local live logs of the starters cover only 2026-11-25 … 2026-11-28; everything added later (the palladium stage, Zeta,
the Starter choice) is checked by the code alone. Items marked **verified** were re-read on the code path after the review;
the others are the review's findings with their confidence.

Rules for the fixes: the isolation rule of docs/LEVELING.md ("Isolation") — a fix in shared code (`Attacker`,
`QuestModule` outside the leveling keys, `AccountSettings`, `ConfigStore`) needs its reason written there; every fix gets
a test and its line in docs/LEVELING.md; after a fix on a hot path the load is measured (docs/PLAN.md "Program load").

Status: `[ ]` open, `[x]` fixed (with the date).

## 1. Critical

### C1 [x] On a Nostromo the round does nothing; the ship never changes to a Goliath — verified
- **Fixed (2026-12-10):** `LevelWatch.view` — from a stage ship the round looks at the main ship when one is owned, and
  at the stage ship itself when it is the best ship owned and the stage does not hold (only then it skips); the layout is held
  only while `PalladiumStage.holds`, so after the stage the round sends the account to its best ship. Tests:
  `PalladiumStageEndTest`. Also changed with it: the stage ends by the green keys held (2 500, `palladium.keysTarget`)
  instead of the summed extra energy, which lost the energy of every relogin (docs/LEVELING.md, PD7 accounting).
- `app/src/main/java/orbit/app/LevelWatch.java:1303-1317`: `stageShip` is true whenever the active ship is the palladium
  kit's ship (`ship_nostromo`) or one of its park ships, **whether or not `PalladiumStage.holds(account)`**. Added by
  9d8308c7e (2026-12-02).
- The plan's ship ranking (`plan.json` "ships") puts the Nostromo below every Goliath, and G2 makes it the main ship.
  With only a Nostromo and the start ship, `bestShip` is the Nostromo = the active hangar → the round logs
  "on the ship of stage «Palladium» … main ship not found — skipping" and returns: no `LAST_STATE`, no purchases, no
  layout, no strategist, no Skylab.
- After a program restart `LAST_STATE` stays empty, so `AuctionWatch` logs "no account snapshot yet — not bidding"
  (`AuctionWatch.java:97-99`): no Goliath is ever won — a stall.
- With a Goliath already owned the round reads the Goliath's view, but `:1400-1401` ("not laying out by plan") replaces
  the `better` branch, so `requestShip` is never sent; the account keeps the Nostromo until the whole kit is ready.
  `Advisor.trinityReady` on the Goliath's view can then start the daily Trinity on the Nostromo.
- Fix: `stageShip` also requires `PalladiumStage.holds(account)` (or: the active ship is not the plan's best ship).
  Test: a round on a Nostromo with and without the stage, with and without an owned Goliath.

### C2 [ ] No bid ceiling when the auction history cannot be read — verified
- `AuctionWatch.java:122-137` returns `Map.of()` on any read error; `AuctionBoard.medians` returns an empty map when the
  history page changes or has no rows; `BidPlanner.java:123` then uses `caps.isEmpty() ? Long.MAX_VALUE`.
- The caps are read once per hourly window: one failed read → for that window the bot outbids "current + 10 000" every
  10–15 s on contested lots until all credits above the 30 000 reserve are committed.
- Fix: empty caps = no bidding in that window (or a fixed hard ceiling per goal in `plan.json`); log it once.

### C3 [ ] The Nostromo is bought twice in one round — verified
- `plan.json` G2 (chain) and PD1 (side) both buy `ship_nostromo` for 195 000 credits. `Advisor.advise:55-58` calls
  `sideBuy` when `otherCurrency` is null and does not exclude the main purchase's item; `LevelWatch.round` (1367-1386)
  calls `buy()` for both from the same credit snapshot.
- In the local logs the Nostromo was bought once per account — the site seems to refuse a second copy, but that is the
  only guard. `Shop.Item` ignores the page's `isOwned` field.
- Fix: `sideBuy` skips the main purchase's item; `buy()` refuses an item the shop marks owned (ships).

### C4 [ ] `TrinityDaily` reads every bundled config each tick — verified
- `TrinityDaily.java:164` calls `settings()` every tick before the cheap checks; `settings()` → `leveling()` →
  `ConfigStore.openDefault()` (`:340`), whose constructor reads all bundled default and Leveling JSON from the jar
  (`ConfigStore.java:55-75`, about 6 MB) with no cache.
- Every ready starter: every 5 s, every 1 s on the palladium stage. Every account (any config, online or not): a parse of
  `local/accounts.json` every 5 s, plus a full `feed.snapshot()` copy.
- Same pattern elsewhere: `AuctionWatch.java:49` calls `openDefault()` every 5 min for every non-leveling account;
  `LevelWatch` every 30 min; `LevelPlan.bundled()` re-parsed in `buy`, `fitOffline`, `mainHangar`, `skylab`.
- Fix: a cached "is this a Leveling config" test (as `StarterChoice.leveling` does), `settings()` after the cheap
  checks and cached until `accounts.json` changes; the plan parsed once. Measure the load after.

### C5 [ ] A healing target is never given up — verified (shared code)
- `bot/src/main/java/orbit/bot/mod/Attacker.java:1849-1870` (`noDamage`): any HP drop below the last value restarts the
  30 s timer, so a target that is healed back and then drops a little is fought forever.
- Live (2026-11-27, level 1 starters on x-1): one Recruit Streuner fought for 2 885 s and 4 749 s (another 3 227 s),
  the fight log "our damage 191 591 (13675% of the target's HP)", up to 3 192 circling direction changes in one fight.
- Fix: progress over a window — give up when the target's HP has made no new minimum for N s, or when our damage
  exceeds a multiple of its full HP. Shared code: the reason goes to docs/LEVELING.md "Isolation" (or the change is
  limited to the leveling configs by a key).

### C6 [ ] The quest giver visit can hang forever — verified
- `bot/src/main/java/orbit/bot/run/QuestGiverVisit.java:176-181, 197-210`: `travel(base)` is sent once; `toBase` only
  ticks the traveler and never re-sends the order when the traveler is ARRIVED/IDLE elsewhere; no timeout.
- The traveler is shared: `CargoCare` (`CargoCare.java:290`, ticks before the module, `BotRunner.java:863` vs 899),
  `StationTrip`, `CloakCare` and a manual jump (`BotRunner.java:998`) call `traveler.travel`. When one of them ends on
  another base, the visit stays in TO_BASE ("flying to the quest giver on X") for good.
- `StationTrip.java:76-78` already re-sends when not TRAVELLING. Fix: the same in `toBase`, plus a time limit → `fail`.

### C7 [ ] "Leveling VRU Quests" lacks the boss entries — verified
- MMO and EIC quest configs have Boss Kristallon and Boss Lordakium (radius 600, priority 2, circle; docs/LEVELING.md
  377-380); `Leveling VRU Quests.json` has neither, so VRU fights them with radius 0 and no circle. Breaks "all starters
  are the same".
- `ConfigFoldersTest.allStartersFollowTheSameQuestRules` (138-147) compares only `modules.quests`.
- Fix: add the entries with VRU maps; extend the test to the NPC table (by name, maps mapped per faction) and the other
  shared keys.

## 2. Important

### I1 [ ] Concurrent writes to `local/accounts.json`
- `OrbitMain.switchConfig:944-952`, `TrinityDaily.finish:316-319`, `PalladiumStage:114`, `OrbitMain:401` each do
  load → modify → save with no lock; `AccountSettings.save` (`AccountSettings.java:276`) uses one shared `.tmp` path.
- At 00:00 Europe/Berlin every Trinity account switches within ~5 s: lost updates (an account restarts on a wrong
  config), two writers on one tmp file can produce a garbled file.
- Fix: one lock (and one writer) for `AccountSettings` load-modify-save; a unique tmp name.

### I2 [ ] A round acts on the config read at its start
- `round()` reads `cfg` once (`LevelWatch.java:97`); a round lasts minutes (4 s gaps per site call, up to ~13.5 min in
  `CannonCare.toStation`). At the end `switchTo` (`:513`), `case NONE` (`:1516`) and `factionCheck(cfg)` (`:1525`) can
  switch an account back to a Leveling config after it was moved to another config by hand; `requestShip` /
  `requestRefit` still act on it.
- Fix: re-read `config.get()` (and the folder test) before every switch, ship or refit request.

### I3 [ ] Zeta on Sunday switches the config before the ship, without a pause
- `LevelWatch.java:1493-1500`: the Zeta config first, then `requestShip(main)` without `runner.setPaused`; an unpaused
  `shipWanted` is taken only on a plain map (`BotRunner.java:835-836, 1537-1543`), so the gate module drives the
  Nostromo (with palladium aboard) towards x-1 first. Same failure as was fixed for Trinity (docs/LEVELING.md 578-589).
- Also: Trinity at 00:00 Sunday, then the palladium module back to the Nostromo, then the next round to the main ship —
  two extra ship changes every Sunday.
- Fix: pause → ship → config, as Trinity does.

### I4 [ ] `TrinityDaily`'s palladium-stage branch is not limited to Leveling configs
- `TrinityDaily.java:137, 166-170, 195-196, 272` depend only on `PalladiumStage.holds`, loaded from
  `local/palladium-stage-<acc>.json` on any config: a former starter on a normal config with the Trinity checkbox gets
  the 1 s tick, the runner paused and ship switches. Contradicts docs/LEVELING.md 681-682.

### I5 [ ] A stage starter with the Trinity checkbox on enters unfitted
- With the checkbox on, `settings()` returns the account's own (non-Leveling) Trinity config; `shipToMain` still
  changes to the main ship, but `OrbitMain:852` runs `fitOffline` only for Leveling configs → the main ship can log in
  bare (the failure `stageOffline` was written for).

### I6 [ ] The round goes on while the refit runs out of the game
- After `requestRefit` (`LevelWatch.java:924, 935, 1445`) the round continues (Flax sale, auction reads, ECO, Skylab)
  while `OrbitMain` logs out and runs `fitOffline` on the same site session: parallel site calls break the `GAP_MS`
  rule; refused moves give `done == 0` → `FUTILE_AT` blocks refits for 3 h.
- `CannonCare.toStation` (`:362`) has no liveness check and leaves `stationWanted` on a `Stats` that a ship change
  carries into the next session (`OrbitMain:1611`).
- Fix: end the round right after a refit or ship request; clear `stationWanted` when the round ends.

### I7 [ ] Auction: a lead on a later lot of the same goal is not seen
- `BidPlanner.java:113-134` walks the goal's lots in order and stops at the first affordable one; a lot it leads further
  down is never reached → e.g. G5 leads on "Goliath" and also bids on a "G-Bastion": two ships. `findFirst()` by loot
  (`:114`) also misses a lead on a second copy of the same loot (hourly and daily lists).
- Fix: first pass over all the goal's lots for `leading()`, then the bid.

### I8 [ ] Auction: daily lots are capped at 50 000; Aegis is missing from the plan
- `AuctionWatch.history` reads only `category=hour`; daily lots (Aegis Elite, Aegis, A-Veteran for G8, Citadel for S2)
  get `NO_HISTORY_CAP` = 50 000 (`BidPlanner:123`) → G8 practically unwinnable.
- `plan.json` G2 (155) and G5 (384) accepted lists have no Aegis, while docs/LEVELING.md 51, 57, 557 say "or an Aegis";
  `Advisor.trinityReady` uses G5 → an account whose main ship became an Aegis is never Trinity-ready and G5 keeps
  bidding for Goliaths.

### I9 [ ] Auction: own accounts outbid each other; rejected bids
- Live (2026-11-25…28): 773 of 1 709 bids rejected — the site requires the previous bid + at least 10 000 (all sampled
  saved pages say so); in 183 of 273 hour/lot pairs 2–10 of the program's own accounts bid on the same lot. The ceiling
  (median of past sales) includes the program's own wins, so it climbs (LF-3 up to 4.2M, Iris 3.0M).
- After a rejection a second INFO line "HTTP 200 … mine 0" reads like a success.
- `local/debug/auction-bid-HHmmss.html` (`AuctionWatch.java:155`): no account in the name, same-second pages overwrite
  each other, never cleaned (122 MB, 660 files).
- Fix: one lot per program (a shared board of who bids what, like `LowBoard`), the bid step from the page, the ceiling
  without own wins, the debug page named by account and kept only the last N.

### I10 [ ] Several spends in one round from one money snapshot
- The main purchase, the other/side purchase and the Nostromo engines (`LevelWatch:975-986`) all compute "free" from the
  same `state`: the S12 floor "only above 300 000 uridium" (`Advisor:188`) can be broken; Nostromo engine buys ignore
  the PD4 50 000 fuel reserve. Leading auction bids are not subtracted from shop spending.
- Fix: subtract each purchase from the snapshot before the next; one shared "free money" after leading bids.

### I11 [ ] The Nostromo takes spares meant for the main ship
- `PalladiumKit.moves` → `FitPlanner.plan/drones` take any spare engine or shield; `mainKinds` guards extras only;
  `enginesMissing:176-181` counts spare engines as the Nostromo's. `nostromo()` runs after the purchases and before the
  main layout (`LevelWatch:1388`), so fresh spares go to the Nostromo first: G3 engines and G4b shields are bought again.

### I12 [ ] Session marks of quests are lost on every connection end
- `OrbitMain.java:1609` makes a new `Stats` unless the login follows a ship change; after "Game connection ended —
  retry" the sets `questsAside`, `questsFailed`, `questsCancelled`, `refineNoCount` are empty → failed timed quests and
  set-aside boss quests are taken again. The "…OverARelogin" tests reuse one `Stats`.
- Fix: keep the quest marks per account across connections (until the program stops or the server day changes).

### I13 [ ] A `first` quest or idle farm on a map closed for the level loops
- Live (2026-11-27, a level 1 starter): `first` 101001 pointed to x-3; "Quests: 2-3 closed for level 1 — taking another
  job" about once a second (59 times) until stopped by hand. `BotRunner.java:1143-1153` resets `travelTarget`, the
  module picks the same map again.
- `QuestModule.idleFarm` (1028-1043) has no `closed`/`blocked` check either.
- Fix: a closed map makes the condition undoable for the level (also for `first` and idle farm).

### I14 [ ] Silent refusals at the giver are tried through the whole queue
- Live: "Quest N not taken: server did not answer" 855 times, ~8 s each (~1.9 h), up to 85 in a row (11 min at the
  giver) when the giver shows a free mission place but the server refuses all.
- `QuestGiverVisit.accepting` (~491-497) has no stop after K silent refusals in a row.
- Related: `slotFor` (331-339) treats STARTER like a daily (always a slot) while the accept takes a mission slot.

### I15 [ ] Other quest-module defects
- `finishedOne` (286-287) lasts one tick and the visit needs `!busy()` (311): after a kill completes a mission the
  trigger is usually lost; the next visit waits up to `revisitMinutes`. `activeSeen` also counts pass/Trek quests.
- `notThere` with `ownMapsOnly`: `notFound`/`noCount` mark the swapped own-company map (1151-1157 → 847/647) but
  `workAnywhere` filters the original maps (1246) → the same map again every 10 min.
- `avoidUber` (`cancelMarked` 923-931) has no source/STARTER/`first` filter: a Season, Battle Pass or Trek mission with
  an Uber NPC is cancelled every 30 s forever.
- `RECIPES` is a `Map.of` (`QuestModule.java:91-94`, verified): random iteration per JVM; with no ingredient aboard
  `refinedWork` picks the first tie — sometimes xenomit (no map) → the promerium quest undoable in that run only.
- `noCount` uses `stats.boxes` (635-641), which counts bonus boxes and ore too → a cargo map marked wrong.
- Starter gate: `gatePresses`/`gateSince` (1609-1613) never reset on a successful entry → a second entry is set aside
  after one or two presses.
- `first` quests are exempt only from `stuck`: `killsNotCounted` (662-696) and the GATE branch (471-493) set them aside
  for an hour (e.g. 20009, 20012).
- SLOTBAR retried every 30 s forever, GIVER every 3 min to the nearest giver ignoring the condition's "HOME".
- VISIT_MAP_TYPE with more than two maps removes only the current one (1352-1355): A ↔ B, never C.
- Promerium sale for a quest never happens with `refine` false (`CargoCare` 178-180 inside the refine branch).
- `QuestGiverVisit.waitOn` (261-268) stores the click time as a negative number (works only while `nanoTime` > 0).

## 3. Load

- C4 above (the largest).
- `QuestModule.questContext` (1807-1812) builds the quest config on every `config().get()` (about 17 call sites in
  `KillModule`/`Attacker`/`BoxPicker`, 10 Hz): two scans of all ships, every active quest's leaves, the synchronized
  shared `npcMaps.on(map)` with a TreeSet copy, three BotConfig copies, `enrich.deepCopy()` for SALVAGE. Cache it per
  work and snapshot, as `QuestsAlongside.adjust` does.
- `choose()` / `cancelMarked` per tick: `doable`/`work`/`workAnywhere` for every quest and leaf, `QuestTargets.where`
  over every map, `Router.route` per candidate map, comparator keys that allocate (`typeOrder` strings, offer streams,
  `leaves()`), JSON lists re-parsed per quest (961), the GATE portal string (460-461) and the progress text (383) built
  every tick, `QuestBook.snapshot` copying never-pruned `details`.
- One platform thread per account in `TrinityDaily` (a virtual thread would do); an `AuctionWatch` thread may sleep up
  to 30 min holding a closed connection (`:62`).
- Per starter round 8–15 site requests including a duplicate auction read used only for a log line.

## 4. Smaller items

- `Meter` is per session (`LevelWatch.java:79`): every refit, ship change or relogin resets the rates. Live: 0 strategist
  switches in about 4 000 strategist lines — the farm rate is always "0.0 h", so "quests until earnings are measured"
  never ends and the farm branch is never used.
- Rockets were 55–65 % of all spending live (13–15M per account in 1.5 days); ECO-10 bought by both the leveling mode and
  the config's buy list ("bought but did not arrive" 41 times). Re-check after the 2026-12-03 cut.
- `ecoLimit` returns `null` ("may buy") on a read error (`LevelWatch.java:635-637`): fail-open.
- `ZetaSunday.markDone` ignores I/O errors (`ZetaSunday.java:103`): Zeta → back → Zeta ship ping-pong.
- `Integer.parseInt` on an "@N" plan suffix (`LevelWatch.java:1146`) outside the try ends the advisor thread for the
  session; `LevelPlan.read:124` `Kind.valueOf` throws on an unknown kind (`bundled()` catches only `IOException`).
- `AuctionBoard.amount:157-166` returns -1 on overflow → a bid of 9 999.
- A Trinity run across midnight records the finish day (`TrinityDaily.java:306-308`) → the next day's run is skipped.
- `DESIGNED` (`LevelWatch.java:391`) global and never cleared.
- `StarterChoice.resolve` (`:139`) keeps a faction-less Leveling config (Trinity, Palladium) even when another faction's
  "@starter:N" is chosen.
- File-name sanitising differs (`[^\w.@-]` in LevelWatch/TrinityDaily, `[^\w.-]` in PalladiumStage, none in
  `ZetaSunday.file`).
- Planners: G1 accepts `sll-03` but `fit.lasers` lacks it (removed first); `EXTENDER_SLOTS` gives SLE-01 +2 while
  `fit.extras` lacks it; `SiteHangars.droneView:136-149` fallback maps kinds by TreeMap string order ("10" before "9");
  FILL counts "owned" as the max of the configs + spares (overbuy when configs differ); the ship plan can pull items out
  of drones (`FitPlanner.plan:139-141`); `sideBuy` uses plan prices, not shop prices; the levelled P.E.T. gear branch
  (`LevelWatch.buy` 1166-1185) has no currency check; gear level = LV + 1 (`SiteHangars:269-271`) is still unconfirmed —
  if wrong, a level 3 gear is bought every round.
- Iris is bid on with no drone place (`BidPlanner:146-148` only adds a note).
- Live: formation X "server did not answer" 183 times; SLL-02 into a drone of config 1 refused 43 times, retried every
  round; 142 relogins only to equip ("base far — re-entering").
- Duplicated logic: faction tags and start configs in `LevelWatch:750-797`, `StarterChoice:24-95`,
  `ZetaSunday.config`, `Strategy`; the Leveling-folder test in five places; the plan + drones + havoc move build four
  times; the auction page read in both `LevelWatch` and `AuctionWatch`. Several Javadoc blocks detached from their
  members (`LevelWatch.java:359-361, 537-551, 799-808, 828-834, 995-1000`).

## 5. docs/LEVELING.md out of date

- "The advisor" (1052-1058) and the `LevelWatch` class Javadoc: "a minute after entry … buys nothing, bids nothing,
  switches nothing" — it starts after 90–150 s and buys, fits, bids and switches.
- "Configs of the Leveling folder" (326-337): lists only Quests, x-1…x-3 and Trinity (also x-6, x-7, Zeta, Palladium);
  the common buy list is stale (now LCB-10 20 000 below 10 000, PLT-2026 300 below 100, ECO-10 20 below 10, COS-D01 200
  below 50).
- The v1 goals table (46-62): G4 price, G5/G6/G8 buys, G0 and G3a–G3d missing, G6 is 8 `drone_iris`.
- "Plan v2 … not in code yet" (98), "Auction (plan, not done yet)" (876), "no moves; drones — later" (901).
- The tutorial chain "1010–1020" (369-370): the configs hold 20000–20014 and 101001.
- `killNoCount`/`stuckMinutes` "to the end of the session" (401-404, 474-484): the code takes a set-aside quest back after
  1 h (`ASIDE_AGAIN_NS`), and a "session" is one game connection (I12).
- The traveler "gives up after 6 presses" (~395): `REFUSED_PRESSES = 12` (`Traveler.java:53`).
- "To the quest giver once an hour": live median gap 14 min; "a round once in 30 min": restarts start a round at once.
- Bids: the site's step is known now (+10 000); the doc's "the first of its list that I lead" (927) is not what the code
  does (I7); no word on the no-ceiling fallback (C2).
- §5 "the starter gate by its asset" (1152-1155): the code uses the portal with design id 34.
- `easyFirst` "within a type": `highLevelFirst` sorts first, so `easyFirst` only breaks ties within a level.
- Ship switch (994-996) "logs out in place": `BotRunner.java:839` uses the usual way out; only the paused path logs out
  in place.
- `PalladiumKit.Kit` Javadoc says `collectorLevel` 3 and the parser defaults to 3; `plan.json:816` has 2.

## 6. Test gaps

- `LevelWatch.round` as a whole: the Nostromo cases (C1), the `better` switch, `switchTo`'s gap and folder guard, the
  palladium Zeta branch.
- `TrinityDaily.Watch.tick` / `running`: start conditions, the order on the stage, midnight, NO_WINDOW and LIMIT, resume
  after a restart, `finish` restoring the configs.
- `fitOffline` / `stageOffline`, `PENDING_SINCE` / `FUTILE_AT`, `Meter`, `buy()` rules, `ecoLimit`, `sellFlaxForIris`.
- Auction on a masked real page; empty caps; daily lots; a lead on a later lot; the same loot in both lists; budget
  with held bids; kit goals via `withGoals`; `AuctionWatch` window timing.
- `Advisor.advise` with the same item as main and side purchase; several purchases from one snapshot.
- `QuestModule`: `killNoCount`, `finishFirst`, `starterFirst`, `typeOrder`, `easyFirst`, `highLevelFirst`, `ownMapsOnly`
  with `notThere`, GIVER/SLOTBAR/VISITASSET/VISITMAPS/STARTERGATE, `finishedOne` while busy, `avoidUber` on pass quests,
  idle farm to a closed map, `RECIPES` ties, gate counters, `noCount` with bonus boxes, marks over a real relogin.
- `QuestGiverVisit`: a TO_BASE flight taken over by another traveler user (C6), no mission slot, silent refusals.
- Faction parity of the whole quest configs, not only `modules.quests` (C7).
- Concurrency: `accounts.json` writers (I1), TrinityDaily vs LevelWatch switches.

## 7. Suggested order

C1 → C2 → C3 → C4 → C7 → C6 → C5 (shared code, decide first) → I1 → I2 → I3 → I7/I8/I9 → I12/I13/I14 → the rest;
docs/LEVELING.md corrections (§5) together with the fixes they belong to.
