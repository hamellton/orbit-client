# Galaxy Trek — daily missions (an analysis for implementation)

Galaxy Trek (in the client — Space Search, `title_space_search`) is an event with daily missions. Each mission gives
FTL keys (`resource_ftl-key`, 1–7 per mission). The keys are spent on searching sectors; there are rewards for the sectors passed.
The analysis was compiled on 2026-12-04 from the "Galaxy Trek Dailies" module of a reference bot: its settings, its logs for 2–4.12 (two game
days), the structure of its classes (no code, names and constants only), and the game client (decompiled 2026-11-18).

## 1. Protocol (client)

`SpaceSearchRequest(action, id, count)`, the actions from `SpaceSearchRequest.as`:

| action | name in the client | what it does | here |
|---|---|---|---|
| 0 | `ssAtlas` | event state: keys, search price, planet and % (`SpaceSearchInfoCommand`) | not sent |
| 1 | `ssSearch` | a search, `count` 1/5/10 (spends `cost × count` keys) | `TrekCare` with `trekSearch` (since 2026-12-06) |
| 2 | `ssSectorRewardsList` | list of sector rewards (`SpaceSearchSectorRewardsCommand`) | not sent |
| 3 | `ssSectorRewardsGet` | take a sector reward (`count` = range) | `PassCare`, the checkbox `trek` |
| 4 | `ssMissionList` | the day's mission list (`SpaceSearchMissionListCommand`) | at login (`StartupSequence`, as the client); again after a mission is turned in and after the day reset (`TrekCare`) |

- `SpaceSearchMissionListCommand.missions` — `EventQuestDefinitionModule` (`module` = a regular quest, `completed`,
  `claimed`). `QuestBook` already turns them into quests with `source = trek`, but the server sends the list only in reply to
  action 4. The login sequence sends it as the client does, so the missions are seen (`local/quests-seen.json` lists 5040xx).
- `UpdateSpaceSearchKeyCommand` (the keys became so many): the client replies with action 0.
- The missions are regular quests with numbers 504001–504015. Progress comes as for all quests
  (`QuestConditionUpdateCommand`), turning in is `QuestCompletedCommand`, the reward comes by itself, plus the line "Daily Mission Completed".
- The day reset. The server cancels yesterday's missions (`Quest cancelled` 504007…504015) and at once turns in LOGIN (504001) around
  04:32–04:34 UTC: so it was on 3.12 and on 4.12. The reference bot counts a new day from 00:00 by the machine's clock and after midnight gets
  the same list of yesterday.

## 2. Kinds of missions

A mission's condition is a regular quest condition, the kind is determined by `type` and `matches`. Recorded from a reference bot on 3–4.12
(the day's list had 10 missions):

| kind | quest | condition (type → matches) | target | how the reference bot does it |
|---|---|---|---|---|
| LOGIN | 504001 | 1 (timer), target 1 | log in | counted by itself at the day reset |
| ENDURANCE | 504002 | 1 (timer), target 3 600 000 ms | 1 h in the game | by itself while the bot is in the game |
| NPC_DAMAGE | 504004 | 29 (NPC damage) → [0, 0] | 30 000 000 | by itself on any farming |
| ROCKETS | 504006 | 20 (spend ammunition) → [2, 0] | 1 500 | rockets in combat |
| MINES | 504007 | 20 → [3, 0] | 30 | lays a mine (`MINE_TYPE` ACM_01) every 30 s wherever it flies |
| CARGO_BOXES | 504008 | 51 (cargo) | 50 | turns on collecting NPC cargo (`FROM_SHIP`) |
| PERMIT_PLUS | 504010 | 89 (collect the made) → `resource_collectable_permit-plus` | 1 | Dispatch: retriever R-06 into a free slot |
| GGEU | 504012 | 89 → `resource_collectable_ggeu` | 3 | Dispatch: "gate" LAMBDA (`GGEU_GATE`), every 5–60 min |
| DSE_DAMAGE | 504013 | 29 + subcondition 77 (on maps 474–481 = Deep Space Echoes) | 35 000 000 | damage in DSE |
| ABG_GATES | 504015 | 80 (pass a gate) → [3, ALPHA, BETA, GAMMA, 51, 52, 53] | 1 | passes one gate α/β/γ (`ABG_GATE` ANY) |

Present in the reference bot's code but not dropped on those days (the conditions are derived from constant names, not verified):

| kind | condition | how the reference bot does it |
|---|---|---|
| LASER_AMMO | 20 → [1, …] | laser ammunition in combat |
| TRAVEL_DISTANCE | distance (here TRAVEL 13) | by itself while flying |
| PERMITS | 89 → permit | retriever R-03 (`PERMIT_RETRIEVER`) |
| ASSEMBLY | 89 (collect a recipe) | craft `ASSEMBLY_RECIPE` (isochronate) |
| VOG_DAMAGE | 29 + VoG maps | damage in the VoG gates |
| DZK_GATES | 80 → δ/ζ/κ | one gate of δ/ζ/κ (`DZK_GATE` ANY, off) |

Categories in the reference bot: PASSIVE (by itself on the way: LOGIN, ENDURANCE, NPC_DAMAGE, TRAVEL, ammunition), RESOURCE (Dispatch and
Assembly), MAP_SPECIFIC (DSE, VoG), GATE (ABG, DZK). The module's constants: its own pauses for requests, mines, crafting and
Dispatch, a "stuck" timeout, gate spins ×100 up to 30 % / ×10 up to 50 % / ×5 up to 90 % of parts (as regular ABG spins).

## 3. The reference bot's settings (as they stood)

- Missions on/off and priority (1 — first): PERMITS 1, ASSEMBLY 1, GGEU 1, PERMIT_PLUS 1, MINES 1, DSE_DAMAGE 2,
  VOG_DAMAGE 2, ABG_GATES 3, DZK_GATES 3 (off), ENDURANCE / LASER_AMMO / NPC_DAMAGE / TRAVEL / CARGO / ROCKETS 5,
  LOGIN 6.
- `MINE_TYPE` ACM_01, `ASSEMBLY_RECIPE` isochronate, `GGEU_GATE` LAMBDA, `ABG_GATE` ANY, `DZK_GATE` ANY,
  `PERMIT_RETRIEVER` R03, `PERMIT_PLUS_RETRIEVER` R06.
- If there is nothing to do (`NO_ATTEMPTS`): a pause of 3 600 s, a check again after 3 600 s, the profile or module can be changed.
- `BACKGROUND_DAILIES` off (do missions in the background under other modules), `SPIN_GATES` on,
  `SPIN_FREE_ENERGY_ONLY` off, `SPIN_URIDIUM_RESERVE` 100 000, `BUILD_GGEU_ASSEMBLY` on, `CORNER_RULE` on,
  `DARKBOT_COMBAT` off.
- In the schedule (auto rotation) Galaxy Trek is a separate slot with priority 5, between Trinity and Voyager's Ascent; the main
  module is EBG. While the slot is open the bot does missions (3.12: 20:20–23:00), then moves on by the schedule.

## 4. How it went for the reference bot (3–4.12)

- 20:20 — the mission list, 10 items. Mines: 7 were laid on maps 24, 23, 21, 16, 8, 6. Then on map 473 it laid a mine every 30 s
  for 10 minutes while the counter stayed at 7/30 (mines do not count there). The mines burned for nothing, and after midnight
  the same happened again.
- 20:30–20:43 — an ABG gate passed (MOTH, "far travel"), the mission turned in.
- 20:43 — GGEU. It set LAMBDA itself, then Dispatch "sent a gate": 2 of 3 overnight. After that ~30 attempts
  every 5–60 min (`ERROR_SEND_GATE` 15 times, `ERROR_NO_GATE` 15 times): there were no gates for Dispatch, and it sent again.
- 03:07 — PERMIT_PLUS: R-06, when a slot was freed.
- DSE_DAMAGE and CARGO_BOXES (0/50) did not move in two days.
- The day's result: LOGIN, ENDURANCE, ABG, later GGEU 2/3. Keys per mission +1…+7 (ABG with GGEU — +7). The reference bot
  accumulates the keys: it has no search setting, action 1 does not appear in the logs.

Weak points not to repeat: laying mines without checking whether the counter grows; sending Dispatch without gates; counting the
day by the machine's midnight instead of the server reset.

## 5. What we already have

- `QuestBook` parses `SpaceSearchMissionListCommand` into quests `source = trek`. `QuestModule` and `QuestsAlongside`
  do such quests like regular ones if they understand the condition (kill, NPC damage, map, boxes, ore, craft).
- `PassCare` takes the sector rewards (action 3, the checkbox `trek`). Searching for keys — never.
- `DispatchCare` — the Dispatch retrievers, `QuestCrafts` — crafting for the conditions "collect the made".
- `GateModule` — ABG/δ/ζ/κ with spins and lives.
- Missing: the list request (action 4), the conditions 20 (spend mines, rockets, ammunition), 51 (cargo), 80 (pass a gate) as
  quest tasks, Dispatch gates for GGEU, DSE and VoG.

## 6. Implementation plan (a proposal, stages)

1. **See the missions.** Send `SpaceSearchRequest(4)` after login, after each Galaxy Trek mission turned in, after the day
   reset (the server cancelled yesterday's) and no more than once a minute. The "Quests" card and the journal: "Galaxy Trek: mission … taken /
   done (+3 FTL)". The keys — from `UpdateSpaceSearchKeyCommand`. A separate checkbox, off by default
   ([Isolation](LEVELING.md)).
2. **In the background under any module** (in `QuestsAlongside`, like passes). LOGIN and ENDURANCE count by themselves, NPC_DAMAGE —
   on farming. ROCKETS and LASER_AMMO — allow the needed ammunition in combat until the mission is done. MINES — lay a mine
   (the type from the config) every 30 s only on a regular map and check the counter: if two mines in a row did not count, do not lay on this
   map any more. CARGO_BOXES — temporarily turn on collecting NPC cargo (`FROM_SHIP`) in the current module.
3. **Resources.** PERMITS and PERMIT_PLUS — the retriever from the config (R-03 / R-06) into a free slot through `DispatchCare`.
   ASSEMBLY — `QuestCrafts`. GGEU — Dispatch gates: first record them live (how the client puts gates into Dispatch and
   what replies come). Send only if there are gates; on `ERROR_NO_GATE` — do not repeat until tomorrow.
4. **Gates.** ABG_GATES — one run of α/β/γ by the gate module (the choice `ABG_GATE`, spins by the config policy), after turning in
   return to the main module. DZK — likewise, off by default.
5. **Special maps.** DSE_DAMAGE and VOG_DAMAGE — only when the DSE and VoG modules appear. Until then such missions
   are skipped.
6. **Schedule.** Make a window in the account's schedule ("Galaxy Trek from … to …"), like the reference bot's slot, or, simpler, do
   stages 4–5 at the first free window of the main module. If there is nothing to do — a 1 h pause (`NO_ATTEMPTS`).

Settings in the config (`modules.quests.trek`): `on`; missions on and priority; `mineType`; `permitRetriever`;
`permitPlusRetriever`; `abgGate`; `dzkGate`; `ggeuGate`; `assemblyRecipe`; `spinGates`; `spinFreeEnergyOnly`;
`spinUridiumReserve`; `noAttemptsPauseSec`.

## 7. Decisions (2026-12-04)

- Uridium for spins and lives for the gate missions — as the reference bot: spend it, keep a reserve of 100 000 (`spinUridiumReserve`),
  not only free energy.
- Turn on all missions. DSE_DAMAGE and VOG_DAMAGE the bot can do only when the DSE and VoG modules appear; until then
  they are skipped (shown in the card with the reason).
- Searching for FTL keys — "never" for now (decision of 2026-11-12), awaiting an answer.

## 8. Done (2026-12-06): the daily missions beside any module

`TrekCare` (bot/run, ticked by `BotRunner` beside any module), the checkbox «Galaxy Trek: do the daily missions» in the
config window's «Season and quests» (`modules.quests.trekDailies`, off by default):

- **The list.** Asked again (action 4) a few seconds after a mission leaves the list (turned in), after the server's day
  reset (04:40 UTC), and every 20 min while no mission is seen; never more often than once a minute.
- **Mines** («fire ammo», the condition `SPEND_AMMUNITION` with the first match 3): one mine (`trekMine`,
  ACM-01 by default) every 30 s on an ordinary map, outside gates and escorts and not in the middle of a fight; the counter
  is checked 8 s after each — two mines in a row that did not count end the mines on that map.
- **Permits** («spend Permit», `SPEND_ITEM` `resource_collectable_permit`; «spend Permit+» with the `-plus` item): the
  retriever that costs one (`trekPermitRetriever` R-03, `trekPermitPlusRetriever` R-06) asked from the dispatch once
  (`DispatchCare.want`): the price and permit checks stay, it goes even with the config's dispatch off, again no sooner
  than 5 min while the mission is open.
- **Cargo boxes** go with the quests alongside on (`modules.quests.alongside`, a killing module picks the NPCs' cargo while
  a cargo condition is open); **travel, NPC damage, rockets and lasers** count by themselves.
- **The journal:** «Galaxy Trek: N missions, open M: <quest> current/target; …» when it changes (a mission turned in at
  once, the progress at most every 15 min).
- **The FTL keys** (`trekSearch`, on with the missions): the event's state (`SpaceSearchInfoCommand`: `quantity` keys,
  `cost` per search; `UpdateSpaceSearchKeyCommand` the keys anew) is kept in `Quests.Passes`; a search goes as the window's
  «Explore» (`SpaceSearchUIMediator`): action 1 with `count` the largest of 10, 5, 1 for which `cost × count ≤ keys`, one at
  a time, at least 6 s apart; after the keys change the state is asked again (action 0, as the client's key handler). A
  search the keys did not answer within 20 s — no searches for 10 min. The sector rewards it reaches are taken as before.
- **Not yet:** passing a galaxy gate (`FINISH_GALAXY_GATES`), the GGEU dispatch gates, damage on DSE and VoG maps.

**Live (2026-12-06, starters and a cloud host).** Half a minute after entering, a starter saw its 5 missions (a gate, DSE
damage, Permits, one more and mines) and within a minute spent all 52 FTL keys (5 searches of 10, then 1 and 1; a search
costs 1 key), then took the reward of the sector it reached. Another starter saw cargo, a gate, DSE, GGEU and Permit+.
Starters keep no ACM-01, so the mine mission is skipped with one journal line — the mission gives 3 keys a day.

- [ ] Mines for the mine mission: buy a few ACM-01 for credits while the mission is open (exactly what it needs). Not
      decided.
- [ ] The gate mission (7 keys, the most valuable): pass any galaxy gate the account can build or already has.
- [ ] Permit retrievers: check in the journal that one goes out when a Permit is in stock.
