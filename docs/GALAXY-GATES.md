# Galaxy gates (GG): how they work, how reference bots pass them, how we do it

Task (2026-11-14): a gate module modelled on two reference bots (a packet bot and a plugin-based memory bot); first ABG (α, β, γ),
Zeta, Kappa and Trinity Trials are checked, then the rest; the test — only locally on one account.

Sources: the client (`reference/decompiled/2026-11-04`, `GalaxyGateBuilderModel.as`, the window `trinityTrials`), the protocol
(`reference/protocol/packets-2026-11-04.json`), the recording `recordings/session-20261114-183923-2.dorec` (the build window:
spins, parts, "prepare the jump"), the reference memory bot (star manager, galaxy builder proxy), its plugins (a readable
simple gate plugin; a feature-rich gate and trinity plugin; another gate plugin), the profiles of a feature-rich plugin
(`ABG.json`, `TT.json`), the reference packet bot (`GALAXY_GATES`, `TRINITY`, run logs). We do not copy code, only facts.

The Fiesta event gate (maps 494–498, `Birthday2025*` packets, reference behaviour and configs for a port): `docs/FIESTA.md`.

## 1. How gates work in the game

### Building (the window `ggBuilder`, all over the game socket)

| gate | number (`gateId`) | parts | waves | map | portal on x-1 (`designId`) |
|---|---|---|---|---|---|
| α Alpha | 1 | 34 | 40 | 51 GG α | 2 |
| β Beta | 2 | 48 | 40 | 52 GG β | 3 |
| γ Gamma | 3 | 82 | 40 | 53 GG γ | 4 |
| δ Delta | 4 | 128 | 29 | 55 | 5 |
| ε Epsilon | 5 | 99 | 30 | 70 | 53 |
| ζ Zeta | 6 | 111 | 40 (§12) | 71 → 72 → 73 (ζ1, ζ2, ζ3) | 54 (not at the map centre) |
| κ Kappa | 7 | 120 | 29 | 74 | 70 |
| λ Lambda | 8 | 45 | 21 | 75 | 71 |
| Kronos | 12 | 21 | 50 | 76 | 72 |
| Hades | 13 | 45 | 12 | 203 | 74 |
| Kuiper (ς) | 19 | 100 | 54 | 300–304 | 82 |
| Trinity Trials | — (its own window) | — | ~20 | Hellfire I–V 499–503, Genome I–V 504–508 (Fiesta 494–498) | 304 |

The numbers, parts and waves are from the client; the maps — `maps.json`; the portal types — from the reference bot's star manager (its portal type =
our `JumpgateCreateCommand.designId`: on 3-1 the recordings show 54, 55, 300, 304, 307 — ζ, events and Trinity). The gate portal
appears on the home x-1 (1-1, 2-1, 3-1) when the gate is set up. The "escort" portal is also 54, but exactly at the centre
(10 500 / 6 500) — the entry into ζ is the 54 that is not at the centre.

Packets (the client first opens the window: `UIWindowUpdateRequest{itemId="ggBuilder", maximized=true}`):
- `GalaxyGateBuilderInfoRequest` → `GalaxyGateBuilderInfoCommand`: `money` (uridium), `samples` (free energy for
  spins), `energy_cost`, `spinAmounts` (1/5/10/100), `spinamount_selected`, `gates[]` — for each gate `id`, `mode`
  ("alpha"…), `state` (0 running, 1 passed), `currPart`, `currWave`, `livesLeft` and `lifePrice` (−1 — not set up),
  `multiplier`. We send the request in `StartupSequence`, the reply comes (14.11: uridium 297 546, energy 9 546, α 5 parts).
- `GalaxyGateBuilderGetGatePartsRequest{gateId}` → `…GetGatePartsCommand{gatePartIds}` — which parts are collected (there too: α 5/34,
  β 45/48, γ 6/82, δ 0).
- A spin: `GalaxyGateBuilderSaveSpinAmountRequest{spinAmount}` (the choice 1/5/10/100), then
  `GalaxyGateBuilderMultiEnergyRequest{gateId, spinAmount, useMultiplier}` → `…MultiEnergyCommand{errorCode (0, 1 — no
  money), money, samples, multiplier, items[], gatePartIds}`. Each spin took 1 energy (`samples` 9546 → 9545…),
  uridium untouched; what drops: batteries, rockets, mines, ore, parts, the multiplier (`items[].type`). The client spins once in 0.3–0.8 s.
- Set up a gate ("prepare the jump"): `GalaxyGateBuilderSetupGateRequest{gateId}` →
  `…SetupGateCommand{id, livesLeft, lifePrice, errorCode}` (14.11: Kuiper, 5 lives, a life 5 000). After this the portal
  appears on x-1.
- Buy a life: `GalaxyGateBuilderBuyLifeRequest{gateId}` → `…BuyLifeCommand{livesLeft, lifePrice, money, errorCode}`.

### In the gates

The server sends: `GalaxyGateBuilderGateWaveUpdateCommand{gateId, currWave}`, `…GateLifeLostCommand{gateId, livesLeft}`,
`…GateCompleteCommand{gateId, currPart}`. In the game one sees (the reference packet bot's in-game logs): the countdown `-=- 15 -=-` … `-=- 0 -=-`,
`5 lives left`, `Wave 1` … and `Gate completed.` with the reward. How this looks in packets — see "How the reward arrives" below.

- ABG: 40 waves = 10 stages of 4 waves; after each stage a portal appears leading to **the same map**
  (`jump iniate 53 53`), there is again a 15 s countdown. One wave is ~11 s; γ in full ~16 min.
- ζ: three maps, the portal 54 inside leads ζ1 → ζ2 → ζ3.
- Death in the gates: −1 life, revive only at the base (the reference packet bot: options [1]); enter again through the portal on x-1, the waves
  continue (`Wave 33` after death). The server keeps the progress — after a re-entry the gate continues from the same wave.
- The end: `Gate completed.` + the reward (γ: 60 000 UCB-100, 600 xenomit, 10 log files, 12 Schism, 3 000 luminium,
  60 000 uridium). The reference packet bot re-enters the game at once ("kapı bitti yeniden giriş yapılıyor") — lands on x-1 and goes
  into the next gate; the reference memory bot leaves by a portal of type 1 (exit home).
- Trinity: entry without a portal: the window `trinitytrials_difficultyselect` (`TrinityTrialsGateWindowCommand{attributeType,
  openAttributes[] (param0 — the map, param1 "1" — free), openDifficulty, lootId, curLootAmount, isFree}`), entry —
  `TrinityTrialsGateEnterRequest{attributeType, difficulty}`. The reference packet bot: "kapı bilgisi alınıyor" (once in 5 s) → "Giriyor attr 1
  difficulty 4" → 1 s later a jump to 502 Hellfire IV. attr 1 = Hellfire, 2 = Genome; difficulty N = the map number I–V.
  20 waves in 5–6 min, no lives, at the end `Gate completed.`, back to x-1, at once again.

## 2. How a reference packet bot does it (`GALAXY_GATES`, `TRINITY`)

- The "Galaxy Gates" module; gates `gateInfo.<name> {gateId, jump, priority, livesLeft, exit}` (in one config: α 3, β 2, γ 1, all
  jump). In the logs the order is mixed — it enters those that are set up, priority on a tie. `minLivesToJump` 1–2.
- Building: `spin` yes, `spinAmount` 1, `spinMultiplier` 2, `spinDelay` 150–500 ms, `maxSpinCost` 55–100,
  `keepMinUriSpin` 1 000 000, `buyLife` no (`maxLifeToBuy` 2). It spins **also during the gate** (in the game "You received −140
  uridium" about once a second).
- Combat: NPCs from `KILL.npcList` with names of the form `-=[ Streuner ]=- α1` (the gate symbol + the wave number): radius 450–610,
  ammunition (MCB-50, LCB-10), formations, options "Aggressive Follow", "Use RSB" and the like; `dragShipToCenter`,
  `dontLetNpcToCorner` + `cornerAmmo`, `lockDiff`, `afRadius`; at the end of the gate — `endGateConfig` 2 + `endGateFormation`
  Veteran; `collectResources`, `collectBoxRadius` 400–2 500; the pet's kamikaze (`minNpcsToUseKamikaze` 8);
  `suicideIfGateBugged`.
- The cycle: entry from 2-1 ~15 s after entering the game → waves → "Gate completed" → re-entry → the next gate; death →
  base → into the gates again.
- Trinity: `TRINITY {jumpingMap X-1|X-8, attributeType Hellfire|Genome, difficulty Easy|Expert|Nightmare,
  useSecondConfig/secondConfig}`; config switching by a schedule.

## 3. How a reference memory bot does it (plugins)

The simple gate plugin (its logic is readable), by ticks:
1. In the gates (the map is not `x-y` and not `xBL`): there is an NPC from the list → fight; none — boxes; no boxes but there is a portal (except types
   1 and 302) — a jump into it (ζ1→2→3, Kuiper); otherwise wait at the centre (10 000 / 6 000). Stuck (`stuckInGateTimerMinutes` 1)
   — a re-entry, to the centre.
2. Left the gates (was "inside") — the gate is counted, the profile can be changed.
3. Not in the gates: on x-1 it looks for a visible gate portal (ABG — γ, β, α in order) and flies into it.
4. Building (`GateBuilder`): there is energy, or (`useExtraEnergyOnly` no) the spin price ≤ `maxSpinCost` and uridium ≥
  `minUriBalance`; spins 5/10/100 by progress; the multiplier at ≥ `useMultiAt`; all parts collected and no gate on the map →
  set up; set up but no portal — a re-entry.
5. NPCs: a name substring → radius; flags KAMIKAZE, STICK_TO_TARGET, FINISH_OFF (for ζ — boxes when the Devourer is below 25 %).
A feature-rich plugin's `ABG.json`: α priority 3, β 2, γ −1; repair 0.3–0.8; config 1 + Moth, the gate end — config 2 + Veteran;
`MAX_DEATHS` 10, revive at the base, a wait of 90 s; TT — `difficulty MAX`, `npcRadius` 580, hold the target until it dies.

## 4. NPCs by gate (radii from profiles, hit everyone)

- ABG (wave numbers): Streuner 1–4 (450), Lordakia 5–8 (500), Mordon 9–12 (550), Saimon 13–16 (580), Devolarium 17–20 (560),
  Kristallin 21–24 (605), Sibelon 25–28 (570), Sibelonit 29–32 (605), Kristallon 33–36 (610), Protegit 37–40 (630).
  The pet's kamikaze — on Kristallin, Saimon, Sibelonit.
  Ammunition in ABG (Default "Galaxy Gates ABG", since 2026-11-21, chosen): MCB-25 on Streuner, Lordakia, Mordon, Saimon
  in all three gates and on Devolarium in α and β. The rest, Devolarium in γ too, are hit with the config's common ammunition
  (`loot.ammo`); before, all had MCB-50.
- ζ: Infernal 550, Scorcher 590, Melter 590, Devourer 590 (priority), Streuner/StreuneR/Boss/Uber 550–590, Lordakia,
  Saimon, Sibelonit, Kristallin (Boss/Uber) 550–590.
- κ: Streuner, Vagrant, Infernal, Marauder, Scorcher, Boss Mordon, Outcast, Devolarium, Icy, Boss Sibelonit, Corsair,
  Hooligan, Kristallin, Melter, Interceptor, Barracuda, Annihilator, Boss Lordakium, Boss Sibelon, Protegit, Kucurbium,
  UberSaimon, Convict, Boss Kristallin, demaNeR, BossKucurbium, Century Falcon — radius 560 (nobody tuned it).
- Trinity (`⦓1…⦓24`): regular aliens + Magma/Spore/Veil Stalker (580, RSB), Pyrospire/Vinespire (620), Chronospire,
  P.E.T. Stalker — 560–620.

## 5. How we do it

The module `GALAXY_GATE` (`orbit.bot.mod.GateModule`) + the gate reference (`GateCatalog`: number, maps, portal type, parts,
waves, NPCs with default radii). `World` already reads the building and gate packets (`WorldSnapshot.Gates`) and removes
vanished portals (`JumpGateRemoveCommand`).

Settings (`modules.gate`):
- `gates` — a list in order: `{gate: "alpha"|"beta"|"gamma"|"zeta"|"kappa"|"trinity"…, on, minLives}`;
- building (the reference plugin's `GateBuilder` + the reference packet bot): `build`; `extraEnergyOnly` (yes) — only free energy;
  otherwise for uridium if the spin price (`energy_cost`) ≤ `maxSpinCost` (100) and uridium ≥ `minUridium` (1 000 000; the reference
  keys `minUriBalance`, `keepMinUriSpin`); how many at a time — `spinAmount` 1/5/10/100 (packet bot style) or by progress
  `spins100`/`spins10`/`spins5` — the share of collected parts (for ABG — the smaller of the three) below which 100/10/5 spins go with
  a pause of 500/250/200 ms (memory bot style); `spinDelay` (500 ms); the multiplier — `useMultiAt` N: switch on when the gate has xN and more
  (in the window the multiplier = the server's + 1; the reference `spinMultiplier`); `place` — set up the collected;
- lives (chosen 2026-11-14: 2 left — buy for uridium one at a time): `buyLives`, `keepLives` (3) —
  while a set-up gate has fewer lives, buy one by one if after the purchase uridium ≥ `lifeMinUridium` (0);
  `maxLivesToBuy` per gate (0 — no limit); both outside the gate and inside (after a lost life);
- combat: NPCs from the config's table, and those not there — from the reference (radius, hit); `boxRadius`; `toCenter` (wait at the centre);
  `endGateConfig`/`endGateFormation` on the last waves;
- Trinity: `trinityAttribute` (Hellfire/Genome), `trinityDifficulty` 1–5 or 0 — the highest open one.

The module's cycle:
1. **Preparation**: the build window (like the client), the gate information; choose the first in the list that have lives
   (set up) and lives ≥ `minLives`. Not set up but the parts are collected — set up (only the reply to this
   request within 10 s counts, otherwise we ask again: the reply to a past set-up of the same gate stays in the world, and with it on 21.11 two
   accounts stood for hours at the base with β and α collected). Not enough parts and `build` — spins
   (with a pause of 0.3–0.8 s, while there is energy or uridium above `keepUridium`); nothing to do — the next gate or wait.
2. **Flight**: to its own x-1; there the portal with the gate's `designId` (ζ — not at the centre); approach and jump.
3. **In the gates**: hit NPCs (the usual `Attacker`, targets — as in Kill), between waves — boxes within `boxRadius`, otherwise to the centre.
   A portal inside (an ABG stage, ζ1→2→3) — when there are no NPCs or boxes, jump.
4. **The end** (`GateCompleteCommand` of this gate): collect boxes, re-enter (as the reference packet bot) — on x-1, the next gate.
5. **Death**: revive by the config (at the base), lives remain — into the gates again; no lives — the gate is over.
6. **Trinity**: on x-1 request the window (`TrinityTrialsUIRequest`), by the reply — `TrinityTrialsGateEnterRequest(attribute,
   difficulty)`; inside — as in the gates; at the end — back to x-1 and again.

## 6. What is unknown — look at it in the first test (sniffer, official client, one account)

1. Entering a set-up gate: the `designId` of the portal on x-1 (we expect α 2, β 3, γ 4, ζ 54, κ 70, Trinity 304).
2. Packets inside: the countdown, waves, "lives left", the stage portal, "Gate completed" — in what form (packets or text).
3. Exit: a portal of type 1 or a re-entry; what the client sends.
4. Trinity: the values of `attributeType` and `openAttributes`, the reply to entry.

## 7. A test on one account (locally)

First one recording with the sniffer and the official client: set up α (the account has 5/34 parts — spins first; β 45/48 is nearly
collected), enter, pass 1–2 stages, exit. By the recording verify items 6.1–6.3 and finish the module. Then the bot: α → β → γ, then
ζ and κ (parts needed), then Trinity (a pass/key needed — `curLootAmount`).

## 8. ABG in reference bots (2026-11-15)

A live reference packet bot (`configs/Galaxy - Gate.json`, saved during a γ run) and a feature-rich plugin's `ABG.json` do
**not** use the pet's kamikaze: `useKamikaze: false`, the NPCs have no "Use Kamikaze"; that plugin has no kamikaze code at all,
the pet is GUARD.

Our `ABG` is made after the reference packet bot one to one (except the chosen rules: keep lives ≥ 3 for uridium, spins only for
free energy; the combat one is configuration 1, at the end of the gate too):
- fight — config 1 Moth (the reference `attackFormation 9`), flight — config 1 Wheel (18), flee and repair — config 2
  Veteran (16) (the reference formation numbers = the game's numbers: Ring 14, Drill 15, Veteran 16, Wheel 18 — by the game's order);
- NPCs α/β/γ — its list: radii 450–560, MCB-50 (spare MCB-25, LCB-10), Wheel on Streuner/Lordakia/Saimon, Drill on
  α-Kristallin, RSB only on Kristallin/Sibelonit/Kristallon/Protegit (flag `USE_RSB`), HP Link on β/γ Kristallon,
  do not hit Rabbit; plus our "hold the target until it dies";
- the pet GUARD, HP Link at the ship's HP < 75 % (`hpLinkBelow`); repair 35 → 84 %; revive at the base 5/5 s; deaths
  50, from one player 10; rockets PLT-2021 and the launcher ECO-10; no SAB; boosters DMG-B01/B02, EP-B01/B02, HON-B01/B02,
  DMG-H01; boxes in the gates 2 500; enter from 2 lives; spins by 1, a pause of 150 ms, the multiplier from x2, price ≤ 75; the gate end —
  config 1 Veteran.
Not ported: "Aggressive Follow" (here it chases in the flee configuration), `dontLetNpcToCorner`/`cornerAmmo`,
`dragShipToCenter`, `suicideIfGateBugged`, Nova, precision targeter, energy leech.

## 9. Kamikaze as in the reference memory bot (the reference gate plugin's `KamikazeHandler`)

By the plugin's bytecode (`GateKamikaze`, the gate module setting `kamikaze {enabled, minNpcs, level, mode, hpMin, shieldMin, hpAbort,
shieldAbort}`; the flag `KAMIKAZE` on Saimon, Kristallin, Sibelonit):
1. Counted are NPCs with the flag that fired at us during the last second and stand closer than 3 000 to the point K = (10 000, 6 000) −
   (1 500, 1 000) (or the wave has just begun — "primed"). Fewer than `minNpcs` (5) — a regular fight. There is no guess "a wave with the flag".
2. The ship in kamikaze mode (`mode`: run — the running configuration) does not shoot at NPCs, the pet is "Passive", the ship circles
   around K at 1 500 with the reference bot's step.
3. Readiness: no cooldown, the mode is in the game, the pet is released; the pet's HP < 19 % — otherwise (without a group) the ship chooses
   its own pet and fires rockets at it once a second; the ship's HP ≥ `hpMin` (0.25), shield ≥ `shieldMin` (0.95).
   Only then is the nearest NPC taken into the lock.
4. All pairwise closer than 300 (at the start of a wave — 5 s in a row) — the ship stands, the pet "Kamikaze". HP ≤ `hpAbort` (0.10) or shield
   ≤ `shieldAbort` (0.40) — abort with a cooldown; the pet exploded — a cooldown of 30/60/120 s; 10 s without an explosion — again.
The pet's default mode "Kamikaze" (as in the reference bot) is not adopted — it is considered a bug there.

## 10. The ship's behaviour in the gates as in the reference gate plugin (`CustomLootModule`, `GateHandler`)

- The target (`GateModule.pick`): the best by priority, distance, HP; the current one stays while we fire at it and it is no farther than
  the best by 100 (`targetSwitchOffset`); a far nearly dead one (> 4 000 from the centre, ≤ 25 %) is dropped if a healthy one is closer to the centre
  in the same quarter (`skipFarTarget`).
- Movement (`Attacker.gateStyle`): always the reference circle (without retreat, standing, diversions), with an estimate of the sides by the radii of other
  NPCs (`MAX_CIRCLE_ITERATIONS` = "smart circling"); `approachToCenter`: the ship and the target farther than 4 000 from the centre (until < 3 200)
  — the circle's direction is fixed. The mode: farther than 2 000 from the target — roam, otherwise combat.
- Repair in the gates (`GateModule.repairTick` through `Safety.gateRepair`): a circle around the target at 2 000 in the repair mode, firing
  continues; kamikaze — first. Without NPCs — we stand.
- Between waves: boxes, the stage portal, otherwise the point (9 500, 5 500), stop at 250, the running configuration. A minute without
  a wave — a re-entry; another minute — to (10 000, 0) (`handleStuckInGate`).
- The gate centre is (10 000, 6 000) from `GateHandler`, not the map's middle (GG β 21 000 × 13 160).
- **Gate movements of our own** (2026-12-03, as in the profiles of the reference packet bot; the memory bot has no such thing — only AGGRESSIVE_FOLLOW: a nearly
  dead one, below 25 %, is hit from a radius × 0.75; here it stayed as it was). All are off while absent from the config (`modules.gate`):
  - `follow {on, radius, npcs}` — the flag FOLLOW for the named NPCs: fight from the radius `radius` (the reference `afRadius`, in EBG 450) if it is
    smaller than the NPC's own radius; closer, the ship goes right behind the target. The flag can also be set in the NPC table.
  - `noCorner {on, margin, npcs}` — the flag NO_CORNER: an NPC closer than `margin` to the map edge — the ship goes around it to the side
    facing the gate centre and stays there (one circle step at a time); the NPC, following the ship, leaves the corner. The log "Gate: not letting
    … into the corner".
  - `dragToCentre` — the circle's direction is always the one that leads the ship closer to the gate centre (the target farther than 1 500 from the centre);
    NPCs follow the ship to the centre. The log "Gate: to the gate centre". Without the setting — as before (`approachToCenter` beyond 4 000).
  The names in the lists are "bare" gate names (`uberkristallon`, `attend ix`, `boss sibelon`). An optional `gates` (gate keys:
  `alpha`, `beta`, `gamma`…) limits the list to these gates; without it — in all. Enabled in the Default "EBG Fast"
  (docs/EBG.md) and "Galaxy Gates ABG Fast" (approved, as the reference packet bot's ABG profile): `follow` radius 100 only in γ
  on Streuner, Lordakia, Mordon, Saimon, Devolarium, Kristallin, Sibelon, Protegit (Sibelonit and Kristallon — no, as there);
  `noCorner` with a margin of 1 500 on all α/β/γ NPCs; `dragToCentre` off. In the reference packet bot this is a common gate section, not only EBG:
  in its common gate profile Aggressive Follow is on all α/β/γ NPCs and "drag to the centre" is on. In the config window — the "Gates" tab, fine tuning, the section "How to circle": checkboxes and the pursuit
  radius, the margin from the edge, "drag to the centre"; the NPC lists from the file are saved by the window as they are, NPCs are also marked with the flags
  FOLLOW / NO_CORNER in the NPC tab.

## 11. Brought to working order live on ABG (2026-11-15)

- **The target in lock is held:** the lock in the gates is slower, the bot changed the target every couple of seconds — the just locked one
  stays (a small delay), and a target within laser reach is not changed to a slightly closer one.
- **NPCs at the edge and beyond the map's edge** (Sibelonit in a corner): the circle is searched in small steps of the reference bot, the ship stands at the point
  of the map nearest to the target and fires from there; at the edge the distance is kept from the open part's side, towards the map centre.
  The radiation detour that we added ourselves is removed: the reference bot does not have it.
- **Radii — from the config, without selection** (radius selection was removed everywhere 2026-11-20, `docs/PLAN.md`).
- **Ammunition:** "no ammunition X" is decided only when the bar already shows lasers (right after entry it is not there yet).
- **Building — at the base:** spins and the jump to the gates — from the base, as the reference plugin first goes to the refinery; the refinery —
  once after the gates. A refused spin — ask for the build window again at once, not skip the gate for 5 min.
- **Spins:** for the gate nearest to completion, not the first in the list.
- **Stopping in the gates:** the stage is finished until the home portal shows, the exit — on x-1. The setting
  `holdBeforePortal` — wait before the stage portal (a safe moment for a restart). The program waits for that logout as
  long as the ship is on an instanced map (gates, Trinity, LoW, an escort); the two-minute limit of a stop counts only on
  an ordinary map, and «Close now» still closes at once. Until 2026-12-11 the limit counted in the gates too: «Stop all»
  pressed amid a Trinity fight closed two accounts' connections two minutes later, the run lost.
- **The last stage** — by the stage the server sends, and the NPC wave numbers.
- Kamikaze: the pet showed the old 5 % HP (Kristallin) and exploded for nothing — the pet's HP is forgotten when it is destroyed
  and repaired.
- Kamikaze (2026-11-21, α): after a jump into the next part of the gate the bot counted the pet as put away, though it stayed
  outside. The release gave no reply, the kamikaze waited for the pet endlessly, and the bot only flew and collected. Now "released"
  is cleared only on a new connection and on revive (`docs/BLACKLIGHT.md`, "The pet "works"…").

## 12. ζ and κ as in the reference memory bot; chromin farming as in the reference packet bot (2026-11-20)

Sources: the reference gate plugin of 2026-10-16 (its zeta handler, generic gate handler, simple gate plugin), the memory bot's profiles
`GG_ZETA` and `GG_KAPPA` (several copies each), a live Zeta run of the memory bot (log 2026-10-19), strings
of the packet bot's binary (a Zeta chromin farmer module).

**ζ by the live run of the memory bot.** ζ1 — stages of three waves (1–3, 4–6, 7–9). ζ2 — waves 10–18. ζ3 — 19–24, 25–26
(Devourer ζ25, Infernal ζ26), then 27–40: Devourer ζ27 stands all the time, guard waves go around it. Before each stage
a 15 s countdown and "Lives left: {N}", each wave — "Map Zeta - Wave N". Right after wave 40 came
"Teleport "Zeta" passed" and the reward: UCB-100 25 000, log disks, keys, the Havoc design. So ζ has 40 waves in the catalog,
although the memory bot's profiles have names up to ζ46.

**ζ (the reference zeta handler).** Like ABG: wait at the centre, jump into the portal of the next map, a circle with a turn to the centre,
skipping far nearly dead targets. The radii — the handler's table. Names that differ only in case the bot now
distinguishes: `StreuneR` 590 / `Streuner` 550, `UberStreuneR` 590 / `UberStreuner` 560. The handler's own rule: the target is
Devourer below 25 % HP without the flag IGNORE_BOXES — collect the map's boxes by the config's list without stopping the attack. This is the
chromin part of the memory bot: in its profiles `CHROMIN_BOX_3` is on with priority −100.

**κ, λ, Kronos (the reference generic gate handler)** — they have no handler of their own. The settings `modules.gate.anyGate`: <!-- neutral-ok: the saved config key -->
`npcRadius` (560, one radius for all NPCs), `killAllNpcs` (on; off — only NPCs from the table are hit), `jumpToNextMap`
(off by default in the plugin, on in the memory bot's profiles; off — portals are not taken, the server will send home),
`moveToCenter` (off — we wait for the wave where the ship is). No turn to the centre and no skipping of far targets. The exit as in
`findNextPortal`: if there is one portal — into it, so from κ the bot leaves through an exit portal of any type. The protection against "getting stuck"
in the gates (1 min without a wave — a re-entry) is common.

**Chromin farming (a reference packet bot's "Zeta chromin farmer").** That bot's code is closed. The behaviour is reconstructed from its status line
("Chromin Farmer | Lives | Status: Killing / Collect box / Suiciding | Chromins | Bought lives"), from the Devourer rule
of the reference zeta handler and from the Chromin Rush event (gate NPCs drop "Chromin Boxes", the event's cap — `ChrominUpdateCommand`
`currentAmt`/`maxAmt`, in past events 160 000). Settings: `modules.gate.zetaChrominFarmer` (off) and
`modules.gate.chromin.holdHp` (0.1), `waitSec` (10); in the "Gates" window the option is available when ζ is on in the list.
It works only in ζ and only while the event runs and the cap is not reached (`World`: "Chromin: X of Y"). How it works:
- Devourer is brought down to `holdHp` and not finished further; the other NPCs of the stage are killed, the chromin boxes are collected.
- No one to shoot at and no boxes for `waitSec` seconds — the ship flies to Devourer and waits to die: fire is off, the pet
  passive, no repair. A life is lost, the bot returns, and the stage is played again. Lives are bought by the "Lives"
  settings.
- The farmer does not spend the last life. If two deaths in a row gave no chromin or in 3 min the ship was not destroyed — farming
  is off until the end of these gates, Devourer is finished, the gate is passed to the end.
- In the status: "chromin farm — fight / picking up a box / holding Devourer, waiting for boxes / waiting for death", the wave, lives, chromin, the number of
  deaths, lives bought.

To check live during Chromin Rush: whether after death the stage with Devourer really starts anew; who
drops chromin (Devourer below 25 % or NPCs at death); whether `ChrominUpdateCommand` comes outside the event.

**Chromin of ordinary Zeta runs, measured (2026-12-06, two accounts of a cloud host on two servers, 9 whole runs, sums
of the loot journal from entering the gate to leaving it).** The farming mode has not run live yet; these figures are the
base to compare it with.

| | Value |
|---|---|
| One whole Zeta | ≈ 2 400 chromin on average (21 780 for 9 runs); usually 2 000–2 600, from 1 920 up to 4 200 (a run of 71 min instead of ≈ 30) |
| Per account | ≈ 2 110 (5 runs: 2 220, 2 100, 2 100, 2 160, 1 980) and ≈ 2 800 (4 runs: 2 580, 4 200, 1 920, 2 520) |
| A day | 12 120 and 11 220 in ≈ 9.5 h of gates (4–5 Zeta each; the extra energy ran out first, not the time); the day's chromin counter matched the loot journal exactly |
| Per hour of gates | ≈ 4 800 for a whole run; waves 1–24 ≈ 3 400, the Devourer stage (wave 25 to the exit) ≈ 2 600 |
| Where it drops | at the end of a stage (waves 3, 6, 9 …), most at stage 22–24 (≈ 470 a run); the Devourer stage ≈ 360 a run (3 600 over ≈ 10 runs, 8–9 min each); no drops from Devourer itself were seen |
| What it buys | one SG3N-B03 shield takes 1 800 chromin (plus 5 000 rinusk, 2 micro-transistors, 2 hybrid processors, docs/CRAFT.md), so one Zeta ≈ 1.3 shields and a day of 12 000 ≈ 6 shields |

An estimate of the farming mode from these figures (not checked): it repeats the Devourer stage, ≈ 360 chromin a circle,
one life a circle, up to 4 circles on the gate's own 5 lives (the last is not spent) — ≈ 2 400 + 4 × 360 ≈ 3 800 per Zeta
in ≈ 65–70 min instead of ≈ 30. Per hour this is less than ordinary runs, but while the day's Zeta are limited by extra
energy rather than time it is a gain on top (for the day above ≈ 19 000 and ≈ 17 000 instead of 12 120 and 11 220,
≈ 10 shields instead of 6). It pays off more only if a repeated stage or Devourer at low HP drops more than once — to see in
one live run with the mode on.

**Default configs** "Galaxy Gates Zeta" and "Galaxy Gates Kappa". The base is our "Galaxy Gates ABG" (spins only for
free energy, keep lives ≥ 3, enter from 2 lives). From the memory bot's `GG_ZETA`/`GG_KAPPA`: fight and flight —
configuration 1 and Moth, flee and repair — configuration 2 and Wheel. Healing by an ability: ζ — at HP below 75 %, the can —
below 50 %; κ — below 60 %. Ammunition: for ζ MCB-50, spare UCB-100 (since 2026-11-22); for κ UCB-100, spare MCB-50 (chosen). Chromin boxes 1–3 are collected
(priority −100). In ζ — the NPC table ζ1–ζ46 from `GG_ZETA` with the reference zeta handler's radii; the formations and ammunition by NPC from
ABG are removed. In κ — `anyGate` as in `GG_KAPPA` (560, hit all, jump, no centre). Chromin farming is off in the config, it is <!-- neutral-ok: the saved config key -->
switched on in the "Gates" window.

**Checking ζ against the reference plugin (2026-11-22).** By the bytecode of a plugin build (the zeta handler, gate handler,
simple gate plugin, custom loot module, custom collector module) and the memory bot's collector module; the version of 2026-10-16 is not here.
- It matches: the radii of all 21 names of the zeta handler (with case `StreuneR`/`Streuner`, `UberStreuneR`/`UberStreuner`) and the table
  ζ1–ζ46 of the config; there are no kamikaze flags in ζ either there or here; the Devourer rule (< 25 %, without IGNORE_BOXES) — boxes by
  priority, then the nearest, over the whole map (`boxRadius` 10 000 = no radius, like the memory bot's `findBox`); the centre
  (10 000, 6 000), waiting at (9 500, 5 500) until 250; a turn to the centre, skipping far ones, `targetSwitchOffset` 100; the portals
  ζ1 → ζ2 → ζ3, the exit — the only portal; getting stuck 1 min → re-entry → (10 000, 0) until 50 → the time ×2; entry — the same
  portal on x-1 (the memory bot by the destination map 71, we by type 54 not at the centre).
- Fixed: in ζ the portal is taken at once, like the plugin's `canJump`, — no NPC on the map at all (not only those we
  hit) and no boxes; the former 3 s of silence (`QUIET_MS`) stayed for the other gates.
- Fixed (in all gates, like `CustomLootModule.shouldKill`): an NPC behind an invincibility shield is not hit while there are
  NPCs without a shield on the map; when all have the shield — hit as before. The shield is the client's effect 16 (`NPC_ISH` in the memory bot): the server sends it
  with the packet `VisualModifierCommand` 33 INVINCIBILITY (`activated`), and it is also in `ShipCreateCommand.modifier` if the NPC is already under
  the shield; with the old text command `0|n|fx|start|INVINCIBILITY|<id>` (and `RESPAWN_PROTECTION`) until `fx|end` — the same. Plus
  the ISH-01 flash `0|n|ISH|<id>` (~3 s, `ISH` in the memory bot). The world keeps it in `Ship.invincible`, to the log — "Invincibility shield on
  …: on / off". At first only the text variant was parsed, and Devourer under the shield was hit all the same: the server
  sends the binary one. For a target behind the shield "does not lose HP" does not count (in the memory bot's
  `AttackAPI` such a target is not counted as hung). Found 2026-11-22: Devourer ζ25 under the shield was hit for over two hours
  without damage, although Infernal ζ26 was nearby.
- Fixed (in all gates, like the plugin's `canRefresh`: false while `isMapGG`): the planned re-entry once in ~40 min
  is not done on a gate map and while there is no connection. Before, it went in the middle of ζ ("a calm moment" between targets) and even during
  a reconnect (2026-11-22, 19:57).
- Fixed: the gate is set up and there is no portal on x-1 — a re-entry after 30 s, each next one for the same gate twice as late
  (up to 5 min), before it the build window is asked again. Found 2026-11-22: after death on the last stage of ζ
  the build window for 11 minutes showed "lives 3" without a portal, and the bot re-entered every 30 s (22 times) until the gate
  disappeared.
- Not a bot bug (2026-11-22): "the server is silent for 30 s" every 6–8 minutes in ζ on one game server for one account, in 32
  cases in a day, and the next entry often also 30 s without an answer. In the same minutes accounts of other servers from the same
  machine and to the same IP 170.33.12.50 did not lose the connection, and one of them with the same code and config has no drops in ζ. So
  the game server hangs. While the bot reconnects, the ship stays in the gates: 5 of 8 deaths of the account in an evening were during
  a drop.
- Left as is (chosen): between waves — the running configuration. In the plugin `useRunConfig` is off by default (the configuration does not change); what stood in the `GG_ZETA` profiles
  is not checked — their copies are not here.
- Not changed, does not affect behaviour: the plugin looks at the Devourer rule by the current target before choosing a new one and in that tick
  skips the attack altogether (without circling); we — after choosing the target, with `attacker.tick(false)` (fire without movement around
  the target). The result is the same.
- Other, known: NPCs that are neither in the config's table nor in the reference zeta handler are not hit by the memory bot (no `defaultNpcParam`), we hit them
  with radius 560; an NPC from the handler's table the memory bot hits even if the profile says "do not hit", here the config wins. This does not affect the default
  (ζ1–ζ46 are in the table, all are hit). Ours, not in the memory bot: HOLD_TARGET on ζ NPCs (only "no damage — do not drop"),
  the last waves (`useEndGateConfig`: configuration 1, the formation is empty — changes nothing), buying lives, chromin farming
  (off), a re-entry if there is no home portal 20 s after the end.
- Copies of the default "Galaxy Gates Zeta" lie in the account config folders ("Galaxy Gates Zeta <folder>").


## 13. Trinity Trials: the default config and the first test (2026-11-28)

The Default "Galaxy Gates Trinity": only `trinity` in the gate list, no spins, set-up or buying lives
(Trinity has none); the difficulty `trinityDifficulty` 0 — the highest open one (since 2026-11-28, chosen; before 1);
a copy for the test — in the account's folder, "Galaxy Gates Trinity <folder>".
No boosters in it (2026-12-01, chosen): there were DMG-B01/B02, EP-B01/B02, HON-B01/B02, DMG-H01 — at midnight
1.12 when switching to it each account on it bought 6–9 boosters at 10 000 uridium, while there was no Trinity. From the same day
the daily Trinity is off in these accounts' settings until the event returns: to switch it on — the checkbox
"pass Trinity every day" in the account window (`accounts.json` → `trinity.on`).

How the client enters (the recording `recordings/hand-1-20261128-170001`, by hand): on 2-1 the Trinity portal is type **304** at
10 700/3 000 (next to it type 55 at 10 000/2 000); the client approaches, the server gives `MapAssetActionAvailableCommand` of the portal 304, the client
sends `JumpRequest` — 80 ms later `TrinityTrialsGateWindowCommand{openAttributes [{"2","1"}], isFree false, curLootAmount 0,
openDifficulty 1}`; the client — `TrinityTrialsGateEnterRequest{2, 1}`, a jump to 504 Genome I (10 500/6 700). Its own window request
(`TrinityTrialsUIRequest` 0) and a jump outside this portal (at the base — the bot tried so on 2026-11-28 by the wrong first
analysis: `session-report --show` printed only 4 packets of each type, portal 304 was the fifth; now there is `--all`) the server does not
answer. So the module:
- on x-1 looks for the portal 304 (the map's portals must arrive; if it is absent for 10 s — there is no event on the server, Trinity is skipped), flies to it
  (without visiting the base: the gate builder is not needed) and jumps when the server offers it; no window for 30 s at the portal — skip for 5 min;
- the arena — `trinityAttribute`, if the window offers it, otherwise the first offered (arenas by day: Hellfire Mon/Wed/Fri, Genome
  Tue/Thu/Sat, both on Sunday — the forum FAQ);
- free — `openAttributes` {arena, "1"} (the common `isFree` was false for a free entry) or `isFree`; otherwise keys are needed
  (`curLootAmount`), none — the gate is skipped for 5 min;
- the map — `trinityMap` 1 (x-1, default) or 8 (the reference packet bot's `jumpingMap` X-8; the gate exists on both), only Trinity in the list.
- once a day: a free entry is one per arena per day, the reset at 00:00 by the server (FAQ); if no open arena
  has a free entry and there are no keys — Trinity waits until 00:00 Europe/Berlin (+1 min) and does not ask for the window before; on Sunday
  (both open) first the arena with a still free entry;
- a run by hand (the recording `session-20261128-170210-4`, 7 min): after it the client is again on 2-1 at the base (a new session).

## 14. Trinity Trials every day, on top of any config (2026-11-28, chosen)

An account setting (the account window, `local/accounts.json` → `trinity {on, config}`): "pass Trinity Trials every day" and
"Config for Trinity" — by default the program's "Galaxy Gates Trinity", or one's own. Its own — only a config of the "Gates" module where
only Trinity Trials are on in the list (`TrinityConfigs`): in the window only such ones are in the list, on saving — a check with the reason;
before switching, again (the config could have been changed) — not suitable, the Default is taken, with a warning once a day.

Trinity Trials is an event for a period, not a permanent gate: the game usually turns it on for a month (2026: 28.01–27.02, March,
September — announcements of the forum board-en/de/ro; November — by the logs of bots, the portal stood until 30.11). While the event runs — the portal (304)
on x-1 every day and a free entry once a day; outside the event there is no portal at all. On 1.12.2026 at 00:00 on four accounts
(different servers) the server sent the x-1 portals without 304: "no Trinity portal (304) on the map" → "the window did not come
in 3 min", the former config returned, it does not try until the next 00:00. This is expected: when the event returns, the run
starts by itself; it is not necessary to switch off the checkbox (about 5–7 min are lost every midnight on the flight to x-1).

`TrinityDaily` (the thread `trinity-<account>`, except LoW helpers):
- once per server day (Europe/Berlin, after 00:00; at start — if it has not been today yet): the account is in the game and **not in the gates**
  (Galaxy Gates, LoW, EBG — any `GateCatalog` maps: it waits for them; everything else — behemoth, quests, palladium farming — it interrupts;
  the palladium stage (`PalladiumStage.holds`) it waits for) — switches to the Trinity config with the live switch;
- remembers what to return to: the config that was running, one chosen by hand (none — the plan/schedule) and the config in the account settings, in
  `local/trinity-<account>.properties` — a program restart finishes the day the same way;
- the gate module passes (§13): the day's free entries, it **does not spend** keys (`trinityKeys` false by default); on Sunday both arenas;
- returns the former when: the window came after the switch and no arena has free entries; the window did not come in 3 min
  on x-1/x-8 outside the gates (the flight there does not count) (there is no Trinity on the server); 45 min in the game on the Trinity config (not in the gates); the config was changed by hand during
  the run — it does not switch back. The day is marked — nothing until the next 00:00;
- while a run goes, the leveling strategist does not change the config (`TrinityDaily.holds`), the schedule does not act (as with a choice by hand);
  after the return — again. Accounts are independent: at midnight all may switch at once.
- difficulty: levels are opened by the OS module gradually — I at level 1, II at 6, III at 11, IV at 21, V at 31 (the forum FAQ
  board-en "FAQ - Trinity Trials", the wiki darkorbitwiki.com; V is only on the wiki). The server in the window sends `openDifficulty` —
  the highest open one; `trinityDifficulty` 0 (in both of the program's configs) takes it, 1–5 — no higher than it (`GateModule.trinityDifficulty`);
  in the config window — "the highest open one".
- the OS module, difficulty and ammunition (2026-11-30, docs/CANNONS.md §6 "Done"): before entry — upgrading the module with prisms and
  acceleration for Xyralith (`trinityUpgrade`, `trinitySkip`, on by default); `trinityHardLaser` with `trinityHardFrom` — one
  ammunition on the arena from this difficulty; `trinityEasyUntil {prometheus, laser}` — difficulty 1 and only this ammunition while there are fewer Prometheus
  (since 2026-12-05 in no config of the program).
  In the config window — the section "Trinity Trials": "Ammunition on the arena", "…from difficulty", both module checkboxes.
- leveling starters — without the checkbox, with a Goliath and all lasers for credits, on the config "Leveling Trinity" (docs/LEVELING.md
  "Trinity for starters").

## 15. Fast passing as in a reference plugin (`modules.gate.fast`, 2026-11-29)

The task: extra logic for fast ABG passing modelled on a feature-rich paid gate plugin, behind a config checkbox, and its own
default config. The usual path of the gate module (§5, §10, §11) stays as it was: without the checkbox not one line of its behaviour
changes (approved: the current logic works, the new one is only an addition).

### What the reference plugin has

The profile `ABG.json` of that plugin is played not by the generic gate plugin but by the paid plugin's own galaxy module.
The code is obfuscated (class names `a`…`j`, strings encrypted), there is no decompiler here —
the logic is reconstructed from the names and descriptions of the settings (the language strings inside the jar),
the numeric constants of the classes and the profile values. It cannot be repeated byte for byte; where a formula is unknown — it is said below.

The module's settings (the values of the ABG profile):

| Section | Setting | Value | Meaning (from the description) |
|---|---|---|---|
| General | `REPAIR_BETWEEN` | 0.3–0.8 | repair from 30 % to 80 % |
| | `ATTACK_MODE` / `ROAM_MODE` / `REPAIR_MODE` | config 1 + Moth | fight, flight and repair in one mode |
| | `END_GATE_MODE` | config 2 + Veteran | the gate end |
| | `START_POSITION_X/Y` | 0.33 / 0.28 | where to stand before a wave begins (a share of the map: 0 — left/top) |
| Collecting | `KILLING_COLLECT_RADIUS` | 150 | boxes in a fight only this close |
| | `NPC_AWAY_COLLECT_RADIUS` | 3 000 | boxes while the NPCs are farther than this |
| | `COLLECT_ODD_BOXES_WITH_PET` | no | boxes of "odd" priority by the pet |
| Offensive | `HARD_LOCK_PERCENT` | 0.2 | a target with HP ≤ 20 % is not changed until it dies; below 25 % also a "commit chase"; 0 — off |
| | `COMMIT_RADIUS_REDUCTION` | 0.05 | at target HP < 25 % the circle is tighter by this much (no more than 50 %) |
| | `TARGET_SWITCH_COOLDOWN` | 0 s | the minimum between target changes |
| | `CORNER_ABORT_DISTANCE` | 1 500 | an NPC this close to the top-left or bottom-right corner — take another outside the corner (breaks the hard lock) |
| | `USE_FACTUAL_DISTANCE_FLOOR`, `FACTUAL_DISTANCE_TOLERANCE` | yes, 10 | the movement point is not deeper than the circle's radius minus the tolerance |
| Other | `RAIL_PULL` | 3.0 | the strength of attraction to the ring |
| | `CUSTOM_RAIL`, `CUSTOM_RAIL_X/Y/RADIUS`, `APPROACH_RAIL_1` | yes, 0.5/0.5, 3 000, yes | ring 1 for NPCs with the flag R1; "approach" — the circle's direction towards its centre |
| | `CUSTOM_RAIL_2`… | no | ring 2 for NPCs with the flag R2 |
| Gates | `JUMP_IN` / `PRIORITY` / `MINIMUM_LIVES` / `JUMP_OUT_WAVE` | α yes/3, β yes/2, γ yes/−1; 0; 0 | entry, priority, lives, exit at a wave |
| Dev Test | `prediction time`, `fixed NPC prediction speed` | — | lead by a table of the gate NPCs' maximum speeds (class `h`: 100–500) |

The module's NPC flags: `CUSTOM_RAIL` (R1), `CUSTOM_RAIL_2` (R2), `NO_RUSH` (do not finish off: the nearest NPC, without chasing a nearly
killed one), `PRIORITY_KILL` (hard lock as soon as the NPC lost any HP; not while repairing; NO_RUSH and the corner are stronger).
The module's stages: `TRAVELING`, `WAITING`, `WAITING_IN_GATE`, `ATTACKING`, `ATTACKING_IN_CORNER`, `COLLECTING`,
`COLLECTING_WITHOUT_NPC`, `REPAIRING`, `JUMPING`. The statistics file (count,
failures, fastest, slowest per gate) in the studied copy is empty — there is no proof of speed.

Other in the profile: in the NPC table nobody has the module's flags — the rings do not work; the flags `USE_KAMIKAZE` and
`WAIT_CENTER` belong to another plugin, which is switched off entirely in the profile (all its features are in `DISABLED_FEATURES`), so
there is no kamikaze in that ABG (as said in §8). The α NPCs have `kill: false` with the entry into α on — probably α is not
passed there; the β/γ radii match our catalog. `attackKey 3` (RSB) — on Protegit β/γ and Kristallin, Sibelonit, Kristallon γ.

### How we do it

`GateFast` (`orbit.bot.mod`) — the settings `modules.gate.fast`, `enabled: false` by default; works in all gates of the module,
except EBG and Trinity (they have their own paths). In the "Gates" tab — the section "Fast gates".

| Setting | Default | What it does |
|---|---|---|
| `enabled` | no | the checkbox; off — the module as before |
| `startX`, `startY` | 0.33, 0.28 | between waves wait here (a share of the map; ABG 21 000 × 13 100 → 6 930 / 3 668), not at (9 500, 5 500) |
| `hardLock` | 0.2 | a target with HP ≤ 20 % is held until it dies: neither a switch to a nearer one nor `skipFar` removes it |
| `commitReduction` | 0.05 | below 25 % of the target's HP the circle radius × 0.95 (no more than −50 %); with NO_RUSH and with `hardLock` 0 — none |
| `switchCooldownSec` | 0 | do not change the target more often (0 — as usual) |
| `cornerAbort` | 1 500 | an NPC within 1 500 of the corner (0,0) or (width, height) is not taken while there are others outside the corner; finishing off such a target is cancelled |
| `factualFloor`, `floorTolerance` | yes, 10 | the reference circle from afar aims half a radius inside — here not deeper than the radius − 10 |
| `fightBoxRadius` | 150 | in a fight boxes only within 150 of the ship (usually 400) |
| `awayBoxRadius` | 3 000 | no NPC for the fight within 3 000 of the ship — boxes within 3 000 first, fire does not stop |
| `railPull` | 3 | attraction to the ring: the circle's point is shifted towards the nearest point of the ring by `pull / (pull + 1)` of the way (our own formula: the reference one is unknown) |
| `rail1`, `rail2` | {on, to the centre, 0.5, 0.5, 3 000}; ring 2 off | rings for NPCs with the flags `CUSTOM_RAIL` / `CUSTOM_RAIL_2`; "to the centre" — of the two sides of the circle the one nearer to the ring's centre |

The NPC flags `CUSTOM_RAIL`, `CUSTOM_RAIL_2`, `NO_RUSH`, `PRIORITY_KILL` are added to `BotConfig.NpcFlag` (the flags window
in the NPC tab; the import of reference-bot profiles also recognises `…GalaxyFlag<name>`); they act only with fast gates on.

What is missing (not carried over by a module setting or unknown):
- the lead by a table of NPC speeds: the names in the table are encrypted; we have the reference lead of 0.4 s by the observed speed;
- the "commit chase" beyond the circle narrowing (what else exactly it does is not said); we have the config's `RUN_CONFIG_IN_CIRCLE`;
- `JUMP_OUT_WAVE` (exit at a wave) and `COLLECT_ODD_BOXES_WITH_PET` — off in the profile;
- `REPAIR_BETWEEN` and the modes `ATTACK/ROAM/REPAIR_MODE` — here these are the "Safety" and "General" tabs, they are set in the default
  config, not changed by the checkbox.

### Default "Galaxy Gates ABG Fast"

A copy of "Galaxy Gates ABG" with differences from that plugin's profile: `fast.enabled` yes (the profile's values); fight and flight — config 1 Moth;
repair 30 → 80 % in config 1 Moth; kamikaze off, the KAMIKAZE flags removed from the gate NPCs; formations by NPC not set (all — the Moth
of combat). Left as in our ABG (rules): the order α → β → γ, spins only for free energy, lives ≥ 3 for
uridium, the gate end — config 1 Veteran (the plugin: config 2 Veteran), HOLD_TARGET on gate NPCs, ammunition MCB-25 by NPC.

Compare speed by "Totals" → "Gates" → "Run, avg." (`Stats.gate` `seconds` / `done`, from entry to "passed"):
several runs on "Galaxy Gates ABG", then as many on "Galaxy Gates ABG Fast", on one account.

## 16. The gate end is held until exit (2026-11-29)

A bug: with "The last gate stage — its own configuration and formation" the bot set Veteran and at once changed it back. The gate end replaced
only the combat and flight modes, while between waves the module waits in the flee mode (Ring), repair goes in the repair mode, kamikaze — in
its own, the jump into the portal — in `travel`; each of them reset the end formation.

Now (`GateModule.endHeld` + `ShipSetup.hold`): as soon as the last stage has begun (the server's wave or the NPC's wave number, as
before), this is remembered until the exit from the gates, and the end mode (`endGateConfig` + `endGateFormation`) is held on the gate map under
any mode request — waiting for a wave, repair, kamikaze, boxes, flying to the home portal — until the server throws the ship out of the
gates (a map change removes the hold itself; death is also an exit, after returning to the last stage the end is held again).
In the log once: "Gate …: holding … until exit from the gates". Without the gate-end checkbox nothing changes.

## 17. The economics of ABG and cubes: uridium and ammunition (two runs, 29–30.11)

Run A: the evening of 29.11 on a copy of "Galaxy Gates ABG", the night and morning of 30.11 on cubes. The figures are from the hourly summaries and
`local/today-<account>.json`, rounded (k = thousand, m = million). The question: does the uridium for cubes pay back the ammunition
that ABG gives (we do not intend to buy UCB-100 for cubes).

**ABG, 29.11 16:19–22:52, about 6.5 h, 8 gates (α ×3, β ×3, γ ×2).** Sunday (the Gates Double Reward Day), no premium.
The spin price was 85 uridium: a weekend discount of −15 % (Saturday and Sunday; the log for 29.11 says "spin price 85"),
there were no other discounts. The double reward day does not double uridium and ammunition (the rest is doubled: experience, honor, resources),
so for uridium and UCB-100 Sunday is like any weekend day. Other spin prices — in the "Cheat sheet" below.

| Uridium | Total | Per hour |
|---|---|---|
| spent on spins | 554k | ~85k |
| spent on boosters | 20k | |
| earned (gate rewards, NPCs) | 407k | ~63k |
| **net spending on building** | **147k** | ~23k |
| net spending with boosters | 167k | |

| Ammunition received | Total | Per hour |
|---|---|---|
| **UCB-100** | **323k** | ~50k |
| MCB-25 | 420k | ~65k |
| MCB-50 | 152k | ~23k |
| SAB-50 | 122k | ~19k |

Also diametrion +144 (γ) and a Goliath Plus design. How much ammunition the gates burned themselves is not recorded for that day (the daily
counter keeps only the current day), so the UCB-100 spending in the gates is not in the count.

Not from ABG: on 29.11 between 22:52 and 23:11, while the bot stood, ~645k uridium and ~1.2 billion credits left the balance — the bot bought
nothing, not included in the calculation.

**ABG in run B, the same evening of 29.11, 16:19–23:22.** The same conditions: Sunday, the spin price 85 (the weekend
discount), no premium. 9 gates: α ×4, β ×4, γ ×1; eight from 17:19 to 22:16, the ninth β finished at 23:22 (after Trinity). The figures
below are for 16:00–23:00 (7 h, the first 19 min — invokes, which give no UCB-100); the reward of the ninth β in the summary 23:07–00:00
is mixed with Trinity and is not included here (there UCB-100 +40k).

| Uridium | Total | Per hour |
|---|---|---|
| spent on spins | 623k | ~89k |
| spent on boosters | 20k | |
| earned (gate rewards, NPCs) | 421k | ~60k |
| **net spending on building** | **202k** | ~29k |
| net spending with boosters | 222k | |

| Ammunition received | Total | Per hour |
|---|---|---|
| **UCB-100** | **347k** (with the ninth β ~387k) | ~50k |
| MCB-25 | 507k | ~72k |
| MCB-50 | 169k | ~24k |
| SAB-50 | 138k | ~20k |

Also diametrion +14.

**A and B: why B looks more expensive at first glance.** Head on: A ~0.45 uridium per UCB-100 (147k / 323k), B ~0.58
(202k / 347k). The difference is almost all from what is counted for the evening, not from the price:
- **the stock of parts.** Spins buy parts; part of the uridium goes into parts that have not yet become gates. A started with
  α 0/34, β 47/48, γ 73/82 (120 parts) and finished with 135 — set aside +15. B started with α 14/34, β 38/48, γ 0/82 (52) and
  finished with α 27/34, β 0/48, γ 65/82 (92) — set aside +40. A part costs ~1.3k uridium, so B invested in the stock
  ~55k, A ~20k; this is uridium for the next gates, not for this ammunition;
- **the ninth β.** B paid for its parts before 23:00, while its reward (~40k UCB-100) was not counted.

Adjusted for the stock of parts and the ninth β: A ~0.39 uridium per UCB-100 ((147k − 20k) / 323k), B ~0.38
((202k − 55k) / 387k) — **the same**. Per hour both give ~50k UCB-100. The set of gates is different (A has two γ, B one), but it
hardly affected the UCB-100 price.

**Cubes (run A), 30.11 00:00–13:24, about 13.4 h, 410 cubes.**

| | Total | Per hour |
|---|---|---|
| uridium earned | 334k | ~25k |
| uridium spent (boosters) | 35k | |
| UCB-100 burned | 395k | ~29k |
| SAB-50 burned | 149k | ~11k |
| MCB-25 burned | 72k | ~5k |

Per cube: ~960 UCB-100 and ~815 uridium.

**In plain numbers (clean data: without boosters, net of parts set aside into the stock, with the reward of B's ninth β)**

| | run A | run B |
|---|---|---|
| time on ABG | 6.5 h | 7 h |
| gates | 8 | 9 |
| uridium for spins | 554k | 623k |
| uridium earned | 407k | 421k |
| net spending on spins | 147k | 202k |
| of it into the stock of parts | ~20k (+15 parts) | ~55k (+40 parts) |
| **net spending on these gates** | **~127k** | **~147k** |
| **UCB-100 received** | **323k** | **~387k** |
| UCB-100 per hour | ~50k | ~55k |
| **uridium per 100k UCB-100** | **~39k** | **~38k** |
| uridium per 1m UCB-100 | ~390k | ~380k |

| Cubes (A) | Uridium |
|---|---|
| 100k UCB-100 burned on cubes bring | ~85k |
| 1m UCB-100 on cubes brings | ~850k |
| **difference with ABG per each 100k UCB-100** | **~+46k** |
| difference per 1m UCB-100 | ~+460k |

**The gate reward (the log "Loot" right after "passed", 29.11, Sunday — the same for A and B)**

| Gate | Parts | UCB-100 | Uridium |
|---|---|---|---|
| α | 34 | 20k | 20k |
| β | 48 | 40k | 40k |
| γ | 82 | 60k | 60k |

Uridium and ammunition are not doubled on the Double Reward Day (known), so on any day the reward is the same.

The rest of the UCB-100 and uridium come from spins and NPCs in the gates: for B over 7 h about 87k UCB-100 (~12k/h) and 161k uridium (~23k/h).
A part costs ~1.35k uridium on spins (B: 623k for ~450 parts). However much one builds, per part there are ~730 UCB-100 and ~730
uridium of reward (α 20k/34, β 40k/48, γ 60k/82 — all about 0.6–0.8k per part).

**Forecast: run B on ABG for two days, from Saturday 00:00 to the end of Sunday (48 h)** — the pace of the evening of 29.11 (spins ~89k/h,
spins and NPCs ~12k UCB-100 and ~23k uridium an hour, the set of gates as B's: α 4, β 4, γ 1 per 410 parts), without boosters, without
premium, the spin price 85 (the weekend discount works on both Saturday and Sunday). Uridium and ammunition are not
doubled on Sunday, so Saturday and Sunday are the same for them.

| | A day (24 h) | Total 48 h |
|---|---|---|
| uridium for spins | ~2.1m | **~4.3m** |
| parts (gates) | ~1 550 (~34) | ~3 100 (~68) |
| uridium: gate reward | ~1.13m | ~2.3m |
| uridium: spins and NPCs | ~0.55m | ~1.1m |
| **net uridium spending** | **~0.46m** | **~0.9m** |
| UCB-100: gate reward | ~1.13m | ~2.3m |
| UCB-100: spins and NPCs | ~0.29m | ~0.58m |
| **UCB-100 total** | **~1.4m** | **~2.8m** |
| uridium per 100k UCB-100 | ~32k | ~32k |

If these 2.8m UCB-100 are burned on cubes — ~2.4m uridium against ~0.9m of spending over two days, that is about +1.5m. Any day is the same
for uridium and ammunition; Sunday adds only the doubled rest (experience, honor, resources).

**Conclusion.** On weekends without premium the chain ABG → cubes is in the black, about +46k uridium per each 100k UCB-100,
while the gates themselves burn little UCB-100. The next ABG run will show exactly: since 30.11 the hourly summary writes "burned: …"
(ammunition fired in an hour, `HourlyReport.burnt`), so the spending in the gates will be visible.

### Cheat sheet: ABG → UCB-100 at different spin prices and with boosters

When asked whether ABG is worth it for UCB-100 or what it costs — answer with these tables (the answer is a table). The basis — run B on the evening of 29.11: in a day on ABG ~25 200 spins (2.14m uridium at
85), ~34 gates; the rewards and spins/NPCs give ~1.68m uridium and ~1.42m UCB-100 a day — this does not
depend on the spin price or the day of the week (double rewards do not touch uridium and ammunition). Only the spending on spins changes. Cubes return ~85k uridium
per 100k UCB-100 (run A, 30.11).

The spin price: 100 uridium. Discounts: premium −5 %, a spin promotion −25 %, weekends (Sat and Sun) −15 %;
they add up (the wiki: premium + weekend = 80), so all together — 55. If they multiplied, the total would be ~61. In a
recording the price is seen in the log: "spin price N".

**A day on ABG (24 h), without boosters** (net spending with the sign "+" — more uridium came than went into spins)

| Spin price | Discounts | Uridium for spins | Net spending | UCB-100 | Uridium per 100k UCB-100 | Gain on cubes per day |
|---|---|---|---|---|---|---|
| 100 | none (weekdays) | ~2.52m | ~0.84m | ~1.42m | ~59k | ~+0.37m |
| 95 | premium | ~2.39m | ~0.71m | ~1.42m | ~50k | ~+0.50m |
| **85** | **weekend (measured 29.11)** | **~2.14m** | **~0.46m** | **~1.42m** | **~32k** | **~+0.75m** |
| 80 | weekend + premium | ~2.02m | ~0.34m | ~1.42m | ~24k | ~+0.87m |
| 75 | promotion | ~1.89m | ~0.21m | ~1.42m | ~15k | ~+1.0m |
| 70 | promotion + premium | ~1.76m | ~0.08m | ~1.42m | ~6k | ~+1.13m |
| 60 | promotion + weekend | ~1.51m | +0.17m | ~1.42m | free | ~+1.38m |
| **55** | **promotion + weekend + premium** | **~1.39m** | **+0.29m** | **~1.42m** | **free** | **~+1.50m** |

The gain on cubes = the uridium that cubes give for these UCB-100 (~1.21m) minus the net spending (plus if it is in the black). For
two days — everything ×2. With a promotion on weekends ABG pays back with the uridium of rewards alone, and UCB-100 is free.

**With boosters.** On ABG the bot buys the damage boosters DMG-B01 and DMG-B02 at 10k uridium, each for 10 h — ~48k uridium a day
(with the boosters of experience, honor and damage/accuracy, as on the cubes for A, — 5 pieces, ~120k a day). Boosters do not
increase uridium and ammunition (the gates and dispatch FAQ: boosters do not act on the gate reward); killing faster — perhaps a few more gates an
hour, this is not measured.

| Spin price | Net spending without boosters | + DMG ×2 (~48k) | + 5 boosters (~120k) | Uridium per 100k UCB-100 (DMG ×2 / 5 boosters) |
|---|---|---|---|---|
| 100 | ~0.84m | ~0.89m | ~0.96m | ~63k / ~68k |
| 95 | ~0.71m | ~0.76m | ~0.83m | ~54k / ~58k |
| **85** | **~0.46m** | **~0.51m** | **~0.58m** | **~36k / ~41k** |
| 80 | ~0.34m | ~0.39m | ~0.46m | ~27k / ~32k |
| 75 | ~0.21m | ~0.26m | ~0.33m | ~18k / ~23k |
| 70 | ~0.08m | ~0.13m | ~0.20m | ~9k / ~14k |
| 60 | +0.17m | +0.12m | +0.05m | free |
| 55 | +0.29m | +0.24m | +0.17m | free |

Not counted in any table: the UCB-100 that the gates themselves burned (since 30.11 visible in the "burned" line of the hourly summary), and
the uridium set aside into the stock of parts (over a day it hardly changes).


## 18. Diametrion in ABG: the statistics of runs

The sample: one account, 706 ABG runs over 14 days (the hours of farming per day differ — these are not days without a break).
A run is the game message "Gate completed." (the reward has UCB-100, xenomit, log files). Diametrion "in the reward" — arrived
in the same second as the run's reward; "from NPCs" — the rest, received on the gate map.

**By gate**

| Gate | Runs | Rewards with Diametrion | Chance | Diametrion in the reward (min–max, avg.) | From rewards | From NPCs | Total | Per run |
|---|---:|---:|---:|---|---:|---:|---:|---:|
| α | 335 | 12 | 3.6 % | 70–141, avg. 79 | 953 | 199 | 1 152 | 3.4 |
| β | 233 | 9 | 3.9 % | 70–158, avg. 93 | 838 | 230 | 1 068 | 4.6 |
| γ | 138 | 12 | 8.7 % | 70–158, avg. 94 | 1 132 | 66 | 1 198 | 8.7 |
| **ABG** | **706** | **33** | **4.7 %** | avg. 89 | **2 923** | **495** | **3 418** | **4.8** |

**By day** (runs α/β/γ; Diametrion per day — rewards and NPCs together; days — from the 1st to the 14th with ABG)

| Day | α | β | γ | Runs | Diametrion |
|---|---:|---:|---:|---:|---:|
| 1 | 21 | 16 | 8 | 45 | 262 |
| 2 | 38 | 24 | 14 | 76 | **619** |
| 3 | 7 | 4 | 4 | 15 | 87 |
| 4 | 10 | 6 | 5 | 21 | 77 |
| 5 | 26 | 20 | 11 | 57 | 346 |
| 6 | 19 | 12 | 8 | 39 | 91 |
| 7 | 4 | 3 | 1 | 8 | 0 |
| 8 | 37 | 26 | 15 | 78 | 495 |
| 9 | 18 | 12 | 6 | 36 | 307 |
| 10 | 15 | 10 | 6 | 31 | 142 |
| 11 | 38 | 26 | 16 | 80 | 308 |
| 12 | 38 | 27 | 17 | 82 | 210 |
| 13 | 35 | 28 | 16 | 79 | 279 |
| 14 | 29 | 19 | 11 | 59 | 195 |
| **Total** | **335** | **233** | **138** | **706** | **3 418** |

Conclusions: Diametrion in ABG is mostly a rare reward for a run (~1 in 20, 70–158 at a time), most of all in γ (the chance is
twice as high, 8.7 per run against 3.4 in α); from NPCs — 2–10 at a time, ~0.7 per run. At ~80 runs a day — from 200 to 600
depending on luck, on average ~300–400 (4.8 × 80 ≈ 385).
To estimate for one's own account: Diametrion per day ≈ runs of α × 3.4 + β × 4.6 + γ × 8.7 (the spread from luck — up to ±50 % per
day, it evens out over a week).

## 19. Building the next gate during a run (2026-12-05, chosen; without a live check)

Before, spins went only outside: after the gate the ship flew to the base and spun there until the next ones were collected — and stood.
A reference packet bot spins in the gates too (in its game log "You received −N uridium" goes in the middle of waves), in the reference memory bot the same is done by
a spinner behaviour (of a reference plugin): it works every tick under any module and spins the chosen gates wherever the
ship is; the generic gate plugin's `GateBuilder` spins only in its own build state, at the base.

The checkbox "Collect the next gates during a run" (`modules.gate.buildInGate`, off by default; the "Gates" tab,
under the build choice; available when building is on). In the gates (`GateModule.buildInGate`, every tick before
the fight) the bot spins the same gates it would spin at the base (`toSpin`: not set up, not collected, nearest to completion), by the same
rules — energy or uridium by the settings, the spin price, how many at a time, the pause. It spins only if after this gate
there is nothing else to enter: no other gate of the list is set up and no gate of the list — and the ones the ship is in —
is fully collected (otherwise the next run is already
ready — as outside, where with set-up gates there are no spins). The build window in the gates is open while spins go, and
closes after the usual pause without them. The status line stays the combat one; spins are written to the log as at the base. At the exit the
ship, as before, flies to the base, but there the gate is already collected — only set up and fly into the portal.
Not for EBG and Trinity alone (they have no building).
Fixed 2026-12-05: the gate the ship was in was skipped altogether in the check "the next run is ready" — and when
its own next set was already collected (on a test account in α a second α was collected, β and γ not), spins went on; for ABG the generator
is common, and the parts dropped onto a full α were lost — uridium for nothing. Now for the current gate only its lives are not counted (that is
the present run), while a full set of parts is a ready next run: no spins. After set-up the gate's parts
are zeroed (the log shows "α 0/34" during α), so the current gate itself does not stop spins.
On in the program's configs "Galaxy Gates ABG Fast" and "Galaxy Gates Zeta" (chosen). In "Zeta" the list has only
ζ: while the ship is in ζ, they are set up, there is nothing to spin — the checkbox works only if other gates are added to the list.

## The "Gates" tab in the config window: simple and fine (2026-12-04, chosen)

At the top — what everyone needs: gates in order (on, lives, ↑ ↓), "How to pass: Normal / Fast" (`fast.enabled`),
"Building: Do not build / For free energy / And for uridium, keep at least N" (`build`, `extraEnergyOnly`,
`minUridium`), "Set up gates when all parts are collected", "Buy lives, keep at least N". The rest — under
"▸ Fine tuning" (closed on opening): spins and lives in detail, in the gates, how to circle, the pet's kamikaze, fast
passing in detail, κ/λ/Kronos, ζ: chromin, Trinity, formations by NPC. Nothing is removed, the keys in the file are as before. In the window's
texts there are no names of other programs; the NPC flags are named by their checkboxes in the NPC tab.

## How the reward arrives (2026-12-06)

What is known:

- The gate end is `GalaxyGateBuilderGateCompleteCommand{gateId, currPart}` (the bot marks the gate as passed, `World`,
  the "Passed" column of the totals). In 33 traffic recordings it is not there once — not one gate end is recorded.
- The reward itself, like any loot, is lines of the old protocol `LegacyModule`: `0|LM|ST|URI|<received>|<total>` (likewise
  `CRE` credits, `HON` honor, `EP` experience `…|<total>|<level>`), `0|LM|ST|BAT|<item>|<amount>` (ammunition, UCB-100),
  `LOT` (loot, ore, Diametrion), `ROK` (rockets), `AMI`, `LOG` (log disks), `XEN` (extra energy). The bot adds them into the
  totals (`World.reward`), for a gate they are told apart only by time — the same second as the gate end (the tables above).
- The protocol has reward types never met by us: `GalaxyGateBuilderBonusGGRewardModule`,
  `RewardContentCommand`, `RankRewardCommand`, `DispatchCollectGateRewardRequest` and others ([docs/api/protocol](api/protocol/index.md)).
- Trinity and Zeta: the reward (cannons, refractors) is seen in the same `LM` lines with an item; the Trinity reward window is not recorded.

Recording rewards (since 2026-12-06): when a packet arrives that looks like a reward or a gate end (`GateComplete`, `Reward`,
`Trinity`, `Prize`, `Completed` in the type name; the game text `…omplete…` in `LegacyModule`), the bot writes to
`logs/gate-rewards-<account>.log` the journal's packets for 5 s before it and all for 20 s after — decoded, the session and keys
hidden (`PacketJournal.rewardTrace`). Between gates nothing is written. By these records — add here the exact form of the rewards
of each gate and make a separate "gate reward" line in the totals.

### By the client's code and the reference memory bot (analysis of 2026-12-06)

Sources: the decompiled client of 2026-11-04 (`reference/decompiled/2026-11-04/main/scripts`, the paths below are from
`net/bigpoint/darkorbit/`), the fields checked against `reference/protocol/packets-2026-11-18.json`; the memory bot and the strings of the generic gate plugin.
**[code]** — directly seen in the code, **[inference]** — follows, but not checked live, **[unknown]** — only a recording.

**The builder's packets at the gate end.** The handlers `net/netty/handlers/galaxygatebuilder/*` only update the model
(`GalaxyGateBuilderModel`), do not open a window, and show no texts or rewards **[code]**.
- `GalaxyGateBuilderGateCompleteCommand{gateId, currPart}` (`updateGateComplete`, `GalaxyGateBuilderModel.as:1840`):
  `partsCount = currPart`, `livesLeft = -1`, `lifePrice = -1` — the gate is removed; at `currPart == partsTotal` — the next
  such gate is already collected (parts from spins during a run go into it). There are no rewards in the packet **[code]**. Whether it comes
  on a failure (the last life) — **[unknown]**.
- `…GateWaveUpdateCommand{gateId, currWave}` — only the wave number (for Hades — "stage"); `…GateLifeLostCommand` — only
  the lives; `…SetupGateCommand` — the gate is set up (`partsCount = 0`, the text `msg_gate_active`) **[code]**.
- `GalaxyGateBuilderInfoCommand` (the reply to opening the builder): for each gate `GalaxyGateBuilderGateModule{id, mode,
  state (0 in progress / 1 collected), currPart, currWave, livesLeft, lifePrice, multiplier, probabilityModules, boosts,
  multiGateProgressModules (the Kronos conditions), bonusGGRewardModules{lootId, amount, claimed, countdown}}` and the day flags
  `galaxyGateDay`, `bonusRewardsDay`. The gate's bonus reward (`bonusGGRewardModules`, in the window — a title, "amount +
  item", a timer, "received") is updated **only** by this packet: "bonus received" is seen only by a new
  `GalaxyGateBuilderInfoRequest` after the gate **[code + inference]**. The reward table in the builder window is from the resources' XML, not from the
  server **[code]**.

**The reward itself.** A separate window or packet "gate reward" for ABG/ζ/κ/λ/Kronos/Hades/LoW **does not exist** in the client:
`RewardContentCommand` is only for the PvP summer events and the Tiered Arena; `DispatchCollectGateRewardRequest` — retrievers (the dispatch
window), not galaxy gates; `LMLootCollectedCommand` has no handler **[code]**. The reward is lines of the old
protocol plus an update of the counters **[inference, matches the logs of a reference packet bot]**:
- "Gate completed." — `0|A|STD|<text>` (`SetAttributeAssembly.assembleLogMessage`, output as is, so in English
  in any language); beside it there is `0|A|STM|<key>|<label>|<value>…` (text by a translation key) and `0|A|CSTM|<key>|<category>`
  — the server may send them too **[unknown]**; our `World.legacy` parses only `STD`.
- Rewards — `0|LM|<profile>|<TYPE>|…` (`ConnectionManager.as:642`, `BoxCollectResponseAssembly.as:546`); the profile `ST` is
  a regular line, `HP` important (on screen 7 s instead of 3), `LO` journal only; the old form `0|y|<TYPE>|…` = `0|LM|ST|…`. The types
  (`initDelegateDict`, `ServerCommands.as`): `CRE`/`URI`/`HON` (received, total), `EP` (received, total, level), `JPE`
  jackpot, `EPP` event points, `BAT` ammunition / `ROK` rockets / `RL` launcher rockets / `SLU` special projectiles / `SPL` coils /
  `FW` fireworks (lootId, amount), `LOT` any item — ore, resource, module, cannon (lootId, amount), `AMI` mines, `LOG`
  log disks, `XEN` extra energy (not xenomit), `JV` jump vouchers, `PFL` pet fuel, `HTP`/`DHP` HP, `BMP` bank
  multiplier, `NB` reward booster (`QB`/`BB`), `DIS` a reduced reward, `QFC` the Quantum Fluid core, `SLE`, service
  `BTB`/`BAH`/`MIN`/`SLA`/`SLC`. An unknown type is output by the client as a translation key **[code]**.
- Ore from boxes is separate `LMCollectResourcesCommand`; the inventory changes silently with `InventoryItemUpdatedCommand` (for cannons and
  cores — also the warp window) **[code]**.
- **A gap in our parsing:** `World.reward` reads only the profile `ST` and the types `CRE, URI, HON, EP, XEN, LOG, LOT, BAT, ROK,
  AMI` — the lines `HP`/`LO`, the form `0|y|…` and the types `RL, SLU, SPL, FW, JV, PFL, EPP, JPE` do not get into the totals **[code]**.

**Events (EBG, GoP, Mimesis).** `EventRewardConfirmationCommand{rewardType, reward: RewardContentModule[], ranking}` —
the event's reward window with a confirmation; the types: 2 Plutus (GoP), 6 Mimesis, **7 Eternal Blacklight**, 8 Tiered Arena, 9 Astral
Ascension, 10/11 World Boss and others. For EBG this, judging by the place in the ranking, is the reward for the event's result, not for a run **[inference]**.
ABG/ζ/κ/λ/Kronos/LoW/Trinity have no such type **[code]**. LoW has no reward packets of its own, the same `STD` + `LM` **[inference]**.

**Trinity Trials.** `TrinityTrialsGateWindowCommand{attributeType, openAttributes[], openDifficulty, lootId,
curLootAmount, isFree}` — the choice window; entry `TrinityTrialsGateEnterRequest{attributeType, difficulty}`;
`TrinityTrialsPassCommand` — the Trinity pass (levels for points, rewards are claimed by hand `TrinityTrialsClaimPassRewardRequest`
— the second, deferred reward); `TrinityTrialsDropLevelCommand` — the OS module (quality chances); `TrinityTrialsRewardDescriptionCommand`
— the table "what drops at which difficulty" **[code]**. There is no packet "arena passed" / "Trinity reward": the end is the text
"Gate completed.", the cannon/refractor — `LM` `LOT` (a lootId like `c-nidhogg`) and `InventoryItemUpdatedCommand` **[inference]**.

**Gates and the hangar / ship.** No gate packet has a ship or hangar; in the 58 client files about the gate builder there is not
one reference to the hangar **[code]**. The warp in the game is `ShipWarpRequest{shipId}`, the refusal `ShipWarpNotAllowedCommand` with no fields and no
text; activating a ship from the hangar — `HangarShipActivateShipCommand{result, …, errorMessage}`, the error text is entirely the server's
**[code]**. Conclusions **[inference]**: the gate progress (wave, lives, collected parts) is kept by the server per account and gate type, not per
ship — it survives a re-entry and a hangar change; money, experience, honor — account counters, ammunition and items — the common
inventory; `GateComplete` gives the reward and removes the gate at one moment with any active ship — **the reward cannot be taken
by changing the hangar while keeping the gate**: a change gives only the same as a re-entry (unfinished gates are kept). A warp inside the gates
was removed in 2015 (docs/LOW.md).

**The reference memory bot.** The gate end is determined not by a packet but by the client model in memory (`GalaxyBuilderProxy.GateInfoImpl`:
`currentParts`, `totalParts`, `livesLeft`, `currentWave`, the bonus `lootId/amount/claimed/countdown`; on the map — `livesLeft > 0`);
the generic gate plugin counts a gate as passed when the bot left its map. A hangar change — the site
`flashAPI/inventory.php action=activateShip` (no more often than once in 12 s), the core does not call it for gates. The plugin can do
`builder.switch_ship` (`ship_for_gate` — the ship for the gates, `ship_for_build` — for building), switching **outside** the gates —
before entry and for the time of spins; in a feature-rich plugin's profiles it is off. `builder.build_until` — build the next gates while the
current ones go (the same as `currPart` in `GateComplete`). Why a separate "ship for building" — **[unknown]**.

**Not knowable without a live recording:** what and in which order comes in the second of the gate end (`STD` + `LM`, `STM`, `LogMessageCommand`,
`GateComplete`, `InventoryItemUpdatedCommand`), whether `GateComplete` comes outside the gate map and on a failure; the profile of the reward lines
(`ST`/`HP`/`LO`) and the form; how the bonus `bonusGGRewardModules` is given; whether Trinity has a `GateComplete`; whether EBG sends the event window
after a run; the server's reply to a hangar change with set-up gates. All this will be shown by the record
`logs/gate-rewards-<account>.log` (its filter since 2026-12-06 also catches `LogMessageCommand`,
`EventRewardConfirmationCommand` and `0|A|STM|…` — since 2026-12-10 only keys naming a gate, a reward, a prize, Trinity, a
jackpot or a bonus: every keyed text made `auto_ore_update`, sent every few seconds, keep the record running nearly all the
time, 0.6–2 GB a file in four days; the file also stops growing past 64 MB). The files written before it were deleted
by hand on a test machine (about 10 GB of them).
