# Eternal Blacklight Gate (EBG)

A one-to-one port of a common reference implementation of the gate, with additions (2026-11-16): the number of runs,
CPU crafting, quitting the game when everything is used up, enriched lasers before a run, abilities on heavy NPCs.
Sources: the reference plugin's bytecode, its star manager and proxy classes, the client (`EternalBlacklight*`),
imported reference profiles `EBG.json` and `EBG_OnSterodis.json`, and the logs and config (`ebg.json`) of a reference
packet bot (logs of 07.11 and 10.11).

## The game
- Maps 460–465 "Eternal Blacklight" (instances, 21 000 × 13 100). Entry: on 1/2/3-BL an Eternal CPU is used
  (`ammunition_ggportal_eternal-blacklight-cpu`), portal 54 appears, jump. The CPU is crafted in the assembly
  (`recipe_blueprint-eternal-cpu`). The server sends the CPU count itself (`EternalBlacklightCpuInfoCommand`).
- One life: death ends the run, the next one starts from wave 1. The portal home has type 1.
- Waves in cycles of 51: stages of 10 (1–10 … 41–50), 51 is the boss Strokelight Barrage (+ Barrage Seeker Rocket, Abide I,
  Steadfast III). After a stage — a portal to the same map and a 15 s countdown. The suffix `EBG<n>` in an NPC name is the
  wave of the cycle. Uber Kristallon — waves 23 and 47 (a reference packet bot died on 98 and 149 ≡ 47).
- Packets: `EternalBlacklightInfoCommand` (on entry: wave, boosters, CPU), `…WaveInfoCommand{currentWave, furthestWave}`,
  `…CpuInfoCommand{cpuCount}`, `…SkillPointInfoCommand`, `…BoosterInfoCommand{option1..3, currentBooster}`
  (type 0 cooldown, 1 damage, 2 laser damage, 3 rocket damage, 4 accuracy, 5 hull, 6 shield, 7 speed; the value is a %);
  the choice is `EternalBlacklightChooseOptionRequest{1..3}`, the window `eternal_blacklight`.
- Income (a reference packet bot up to wave 149, ~57 min): ≈ 346 million credits, 75 000 uridium.

## How it is built here
- `GateCatalog`: the gate `eternal` (`builderId` −4 — as the reference gate id, so an imported reference profile finds
  it), maps 460–465, portal 54, cycle 51, NPC radii from the reference NPC map (560 for the rest), Barrage Seeker Rocket
  — priority −90, Abide I and Steadfast III — do not hit (`EBG_PASSIVE`). The name parser understands `EBG<n>`.
- `World`: `WorldSnapshot.Gates.eternal` — CPU, wave, points and booster options.
- `EternalGate` (+ `GateModule`):
  - outside the gate: the runs are over → to the base and quit (`BotModule.stopRequest`) or wait; lasers below `lasersMin` →
    stand until "Enrichment" enriches them (no longer than `lasersWaitMinutes`, then go if `lasersGoAnyway`); on a BL
    without a portal and with CPU — the CPU every 3 s; a portal — into it; no CPU — craft (`CraftWatch`, the rule from
    `craft`) or "no CPU" → quit/wait; otherwise fly to the BL (`map`);
  - inside the gate: the fight as ABG (reference behaviour), the centre and tolerance by the Uber Kristallon wave (two
    closer than 300 — (6000, 4000), otherwise (14000, 8000), tolerance 1 500; normally (10000, 6000) and 4 000) — for the
    circle (`Attacker.gateStyle(centre, tolerance)`), distant targets and the waiting point; between waves — boosters by
    priority (smaller is more important, on a tie the larger %); only the stage portals, home only by the "quit" brake;
  - the brake `brakeOnWave` (0 — none): "suicide" — fire stop, the pet passive, to an NPC, closer than 1 000 — stand
    until death (no repair); "quit" — between waves into the portal home. A run counts on leaving the gate.
  - abilities (`ish`, `emp`, `ability` — NPC names; `leech` from a wave) — the flags USE_ISH/USE_EMP/USE_ABILITY/USE_LEECH
    on NPC rules; the ISH threshold is `loot.options.ishBelow`.
- Config: the tab "Eternal Blacklight Gate" (`EbgSection`), `modules.gate.eternal`; the Default "EBG" follows the reference
  profile; the map — a badge "Eternal gate · wave · CPU"; the journal — "∞ run started/ended, CPU, brake, booster".

## CPU crafting
- The CPU recipe: 500 Eternal fragment + 500 Rinusk + 150 000 credits. The prices of all recipes (648) are taken from the
  client (`ItemDataProvider`) into `config/.../recipes.json`, read by `RecipeCosts`.
- The assembly silently ignores a start without resources, and the game does not send the resource amounts on entry (only
  on change). Hence `CraftWatch`: a known shortage — do not start (`lacking`); a start that did not begin — a warning with
  the recipe price and the next attempt in 30 min; EBG waits for a craft no longer than 3 min, then "no CPU" → as in `whenOut`.

## First live test (2026-11-16)
- An account of company VRU cannot enter 1-BL → `map: "own"` = the BL of its own company (`factionId`-BL).
- The laser threshold was skipped while the lab was unknown → the bot waits for `labInfo`.
- The server line "Eternal Blacklight Gate - Wave 1" was taken by the bot for a human's words (a "sign of trouble") and
  stopped the account in the middle of the gate: the ship died, the run and the CPU were lost. Now it is in `GATE_NOTICE`
  (narrow, so that a human's "Wave 12 please stop" still stops it).
- "Quit the game" when there is no CPU entered again by the schedule → the flag `BotRunner.finished`, the account stays
  stopped.
- Boosters: in the Default "EBG" the buying section was copied from ABG — the bot bought 5 boosters at 10 000 uridium
  (EP-B01/B02, HON-B01/B02, DMG-H01) when their time ran out. The reference profile does the same; keep or remove is an open decision.
- Next: the account has no resources for the CPU — the run test waits for a CPU.

## Not done / to check by a live test
- The ISH shield on NPCs (the reference plugin skips such ones while there are others) — needs an analysis of `VisualModifierCommand`.
- How exactly to use the CPU (key/panel), how long the portal lives, when the server sends a wave without the window, where
  the portal home leads, when booster points are given, whether there are boxes and a "wave with mines".
- First test: a test config (1 run, brake 12 "quit", lasers ≥ 50 000).

## Possible later: keeping the fight circle away from the map edge (not done now, decided to postpone)

Observed in live play: runs of weaker accounts ended at wave 47 (UberKristallon) with a death whose killer was empty
and whose damage came mostly from no attacker (border radiation). Below 30 % HP the bot repairs while circling the
target at 2000; with the target near the edge the circle leaves the map, or the ship is pinned in a corner. Today the
circle point is only turned further when it is outright invalid; nothing penalises being close to the edge.

What a common approach does, and what could be added here later:
- in the choice of the circling direction, a penalty for points near the edge: soft from 1500 (`(1500 − d) × 1.5`),
  hard under 400 (+5000), and one when the ship itself is within 500 of the edge; a point outside the map is turned
  further along the circle; the radius is not shrunk and the centre not moved;
- outside gates a stricter variant: soft 2000 / hard 300, outside the map −10000, radiation zones −5000 inside, −2000
  within 500, −500 within 800; when no point scores well, a few radii and angle offsets are tried and the point is
  clamped inside the map;
- repair in gates by a straight retreat from the NPCs (a wall ahead turns it; the point clamped 300 from the edge),
  standing still once no NPC is within 2000, instead of a wide circle;
- for UberKristallon: its own safe radius while it moves, an earlier repair threshold (65–95 % HP), several of them
  split into different corners.

## Run statistics (three profiles on one server, ~15 h, 2 days)
Three accounts ran EBG at the same time: A — a fast profile (its settings went into "EBG Fast"), B — another bot's profile,
C — our "EBG 256". A and C have the ship Orcus Psyche, B — Orcus Prometheus. A run ends with death; the next starts from wave 1
in 2–5 min.

| | A (fast) | B | C ("EBG 256") |
|---|---|---|---|
| Runs | 15 | 5 | 8 |
| Waves per hour | 120–200, usually ~160 | 76–96 | 41–87, on average ~68 |
| Furthest | 228 | 149 | 191 |
| Credits / uridium / experience per hour | ~420 M / ~68 000 / ~150 M | ~118 M / ~24 000 / ~36 M* | ~157 M / ~33 000 / ~54 M |

\* for B — together with 6 h of idle time (below).

- **Where they die:** almost always Uber Kristallon on waves of cycle 47 (98, 149, 200) and 24 (177, 228); less often Attend IX (152),
  Icy (186, 191). Wave 149 is the most frequent death for all three: A died on it 6 times of 14, B — every time, C — 2 of 6. The time
  to 149 — 50–55 min for A, 92–130 min for B and C.
- **Uridium in chunks by wave** (one record per run): 24 — 1 024, 34 — 4 500, 38 — ~1 800, 47 — ~1 840, 51 — 4 000,
  75 — ~1 840, 85 — 8 100, 89 — 3 240, 98 — ~3 300; besides — uridium for each NPC (16–29). Hence the uridium per hour of
  one account jumps from 0 to 100 000.
- **The reward per NPC** grows with the cycle: in the first — 8 600–28 000 experience, 12 800–41 500 credits; by wave 140 — 124 740 experience,
  405 honor, 324 000 credits for Attend IX.
- **The map is cleared:** the game writes "Map neutralised. It's not safe to stay here for long. You will be sent home in 5 minutes
  if you do not proceed…" (at the end of a stage sometimes "in 5 second") — then one must go into the stage portal.
- **B's idle time:** after such a message it moved to the next map and for 6 h aimed at Attend IX ~2 900 away from itself without
  approaching: no waves, no rewards. The last NPC of a wave is far — it must be chased, otherwise the wave does not end.
- **Earnings and spending over the same 15 h** (earnings — before expenses; what each bot writes about spending differs):

  | | A (fast) | B | C ("EBG 256") |
  |---|---|---|---|
  | Credits | 6.29 bn | 1.30 bn | 2.36 bn |
  | Uridium | 1 014 715 | 263 589 | 492 484 |
  | Experience | 2.25 bn | 0.40 bn | 0.81 bn |
  | Honor | 53.2 M | 8.7 M | 14.9 M |
  | Main laser ammunition | RSB-75 (does not write consumption) | MCB-50 (does not write consumption) | MCB-50 635 630 (~42 000/h) |
  | UCB-100 | — | — | 229 308 (~15 300/h) |
  | RSB-75 | collected 300 000 (20 batches of 15 000) | — | not used |
  | Rockets ECO-10 / PLT-2021 | — | — | 10 390 / 2 341 |
  | COS-D01 / GSP-30 | — | — | 4 864 / 4 766 |
  | Mines ACM-01 / SMB-01, EMP-01 | — | — | 1 540 / 154, 188 |
  | EBG CPU (one per run) | ~14 | 3 | 6 |
  | Uridium for crafting RSB-75 (4 000 per batch) | 80 000 | — | — |
  | Uridium for crafting seprom (10 000 per batch) | 250 000 (25 batches, 125 000 seprom) | — | — |
  | Other uridium spending (boosters, lives, purchases) | not written | 30 000 | 94 205 |
  | **Uridium net of visible spending** | **~685 000** | **~234 000** | **~398 000** |

  "—" — the bot does not write it to its log (or does not do it). Also for A: Energy Leech for credits 4 times (1 million credits and 500
  seprom each), for crafting RSB-75 and seprom — 81 250 rinusk and 14 250 Black Light capsules. B: P.E.T. fuel — 6 purchases of
  10 000. The full "income minus ammunition" can be counted only where the bot writes what it burned (here — the hourly
  "Summary", "burned").
- A makes RSB-75 in batches of 75 000 about every ~3 h; seprom — also by itself, for uridium.
- To estimate one's own profile: "Totals" and the account's journal — the hourly "Summary" (uridium, credits, experience) and the lines "Eternal Blacklight
  Gate - Wave N" in the account's log; waves per hour = (the last wave of a run − the first) / its duration.

## Three Defaults for EBG (2026-12-03)
- **"EBG"** — the original, by the reference profile (above).
- **"EBG 256"** — "EBG" for 256 runs (then quit), boosters between waves: laser damage → damage → hull → cooldown →
  speed → accuracy → rockets → shield; in the booster purchases CD-B01/B02 instead of EP; sending drones (R-02, 5) and quests alongside.
  Ammunition, repair 40 → 65 %, ISH/EMP — as in "EBG".
- **"EBG Fast"** — "EBG" with the settings of a faster profile. A comparison of two profiles on the same ships
  (Orcus Psyche), ~15 h: the fast one — ~160 waves/h, ~420 M credits and ~68 000 uridium an hour; "EBG 256" — ~70 waves/h,
  ~157 M and ~33 000. Both die on the same waves (Uber Kristallon, 98/149/200/228); the fast one sometimes passes 149, "EBG 256"
  twice reached 186–191. The differences we have:
  - RSB-75 when ready (`loot.rsb`) and its crafting `recipe_blueprint-rsb75-blacklight` when below 5 000, by 5;
    the main ammunition is still MCB-50, UCB-100 on the heavy ones;
  - repair 15 → 90 % instead of 40 → 65 %: less time in the defensive config;
  - ISH and EMP on all heavy gate NPCs (Uber Kristallon/Kristallin/Lordakium/Sibelonit/Annihilator, Protegit, Uber Protegit,
    Ice Meteoroid, Icy, Kucurbium, Attend IX, Impulse II, Strokelight Barrage), ISH below 75 % HP;
  - the ship's ability — on Strokelight Barrage; Energy Leech — from wave 199;
  - P.E.T. — "Combat Beacon" (if the pet has none — the mode set in the game stays), fuel is topped up, HP Link below 70 %;
  - boosters: damage and laser damage → hull → cooldown → speed/accuracy → shield/rockets.
  - in the gates (`modules.gate` settings, docs/GALAXY-GATES.md §10): pursuit `follow` with radius 450 on 28 NPCs (flag
    FOLLOW), "do not let into the corner" `noCorner` with an edge of 1 500 on 15 NPCs (flag NO_CORNER) and `dragToCentre` — a circle to the gate centre.
  Not ported: the "fast mode" up to wave 251 and the EMP threshold by HP (here EMP is once per fight with an NPC). Crafting seprom for
  uridium is not enabled — 10 000 uridium per batch.
- A custom config with the same name as a Default (for example "EBG 256" in its own folder) overrides it: the custom one
  works, in the folder "Default" such a Default is not shown (`ConfigStore.folders`), the list has one name.

## The "Eternal Blacklight Gate" tab in the config window: simple and fine (2026-12-04, the chosen design)

At the top — on/off, how many runs, the BL map for entry, on which wave to end a run and how (suicide at an NPC or exit
by the portal), whether to craft the CPU and what to do when there are none. Under "▸ Fine tuning" (closed on opening): the CPU reserve, lasers
before a run, the fight (spreading Uber Kristallon), boosters, abilities. The keys `modules.gate.eternal` are unchanged.
