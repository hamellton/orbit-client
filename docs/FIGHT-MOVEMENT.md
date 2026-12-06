# Movement in combat: circling, distance, threats around

Requirements (2026-11-12):
- on a BL map and on ordinary maps the bot holds its radius in combat and changes its trajectory so that other NPCs and other threats do not hit it;
- for slow and stationary NPCs (cubes, Attend IX, Invokes, Behemoth) circling does not help: they need their own handling.

This was first only a description, with no code change.

## How the common reference approach does it (facts from a reference bot's open sources: take the logic, not the code)

Sources: the current and the older versions of the reference bot's loot module, its NPC attacker, its drive and pathfinder utilities.

No public description of the behaviour of a second, commercial bot was found; only its exported configuration is visible (`reference/astra-config.json`, what its user sees).

1. **Where to aim.** At the place where the NPC will be in 250 ms (`destinationInTime`). The angle is computed from that point to the ship.
2. **Radius** comes from the NPC table. The older version changes it:
   - the NPC stands still or has less than 25% HP: at most 600;
   - not yet targeted / not shooting: at most 550;
   - flag `AGGRESSIVE_FOLLOW` with low NPC HP: radius x0.75.
3. **Circling:**
   - **Angle step** = max(0, 0.625 * ship speed + 0.625 * NPC speed - distance to the point on the circle) / radius. The faster both are, the faster the orbit; a ship that fell behind the circle first catches up.
   - **Radius** is corrected by at most +-radius/2 per step, so the circle is smooth.
   - **Direction** (`getBestDir`): 5 points ahead in each direction. The direction changes if one side's sum went negative and the other did not, or the other is better by 300.
   - **Point score:** -1000 if the point is forbidden (map edge, obstacle, forbidden zone, mines). Minus "how deep the point is inside each other NPC's radius" (max(0, its radius - distance)). **This is how the reference approach avoids other NPCs: softly, by their radii from the table.** The target is not changed because of them.
   - **Point not allowed** (`searchValidLocation`): a spiral outwards (angle +-0.3, distance +2 per step). If nothing is found, a point 500 from the NPC.
4. **Flag `NO_CIRCLE`** ("do not circle, just stay within the radius"):
   - stand while the distance to the NPC is between min(radius-200, radius/2) and the radius;
   - when out of the band, a random point in the band at almost the same angle;
   - with a radius over 750 the flag has no effect.
5. **Ship configurations:**
   - "run" if the NPC has less than 25% HP and is farther than 2 radii;
   - "roam" if farther than 3 radii;
   - otherwise "attack".
6. **Giving up a target:**
   - farther than 3000 (`NPC_DISTANCE_IGNORE`);
   - deep inside an obstacle;
   - an Invoke with flag PASSIVE: blacklisted for 10 min after being targeted.
7. **Target choice:** lower priority first, then the current target gets a bonus of up to 20 (it grows as its HP drops), then lower HP %, then closer.
8. **What the reference approach does not have:**
   - a "keep distance / back off" mode (kite);
   - special rules for slow and stationary NPCs (other than the radius limit);
   - avoiding clan stations (a class exists but is switched off);
   - special rules for BL.

   Players are avoided not by circling but by "safety": escape to a portal, a base or a station.

## What we have now

- **Circling** (`Attacker.circle`):
  - a fixed 35 degree step, towards the NPC's predicted place;
  - the direction is random and does not change;
  - other NPCs are not considered.
- **Keeping distance** (`Attacker.kite`, 2026-11-12):
  - out of 24 directions it picks the one where the target is closest to the radius; when the target is too close, it moves straight away from it;
  - it takes the preferred and forbidden zones and danger circles (offenders, clan stations) into account;
  - a penalty for a point closer than 900 to any other NPC;
  - a smooth turn.
- **Standing at the radius.**
- **Avoiding others:** mines and obstacles in the navigator; offenders and clan stations as danger circles.

## What we will do

### D1. Circling as in the reference approach, but with a threat score

- **Angle step** from the ship's and the NPC's speeds (formula above), not a fixed 35 degrees.
- **Direction** from 5 points ahead in both directions, by their score, with the same switching rule. Not random and not forever.
- **Point not allowed**: a spiral search.
- **Radius**: the reference rules for standing and wounded NPCs.

### D2. Threat score for every point (shared by circling, distance and standing)

A point gets penalties:
- **other NPCs:**
  - inside their attack radius (our radius from the table, else the recommended one, else 560): a penalty by depth, as in the reference approach;
  - stronger if the NPC is aggressive (attacks on its own) or is already hitting us;
  - peaceful ones that nobody touches may count less;
- **enemy players nearby:** by their reach (~700) and stronger if they hit us (offenders);
- **stations of other clans:** forbidden (already there);
- **mines, obstacles, forbidden zone, map edge:** forbidden;
- **preferred zone:** a bonus if the ship is in it.

### D3. Mode by NPC type: "auto" and manual choice

- **A "Movement" column in the NPC table:** auto / circle / keep distance / stand. Plus a general "In combat" in the default config.
- **"Auto" decides by the NPC's speed**, which the bot sees itself (we already measure the target's speed):
  - **fast chaser** (Impulse II, most ordinary NPCs): **circle** with the threat score (D1+D2). It cannot be outrun: it is faster or nearly as fast. Circling on the safe side leads away from other NPCs, and the trajectory changes by the score;
  - **slow** (Attend IX: 150, cubes): **keep distance**: hit from the radius, back off when it comes close. The retreat goes to the side with the better threat score;
  - **stationary** (Invoke XVI, Mindfire Behemoth: speed 0): **stand**: pick a point on the radius around it with the best threat score and stay there. Move only if a threat approaches (the Behemoth has a close-range shock wave, so the radius is not less than the set one).

### D4. Do not take a target in a crowd

When choosing a target, consider its surroundings: "N more aggressive ones nearby, take another first, or approach from the side where they are not". The path to the target goes around the radii of other aggressive NPCs.

### D5. Verification

- **Tests:** a chasing NPC plus a second NPC nearby: the points and the trajectory do not enter its radius; a stationary NPC: the ship stands at a safe point; a slow one: the distance is kept.
- **Live:** BL_FARM on 2-BL (Impulse and Attend), CUBIKON (the cube is slow: do not circle, stand or keep distance, as chosen).

## Decisions (2026-11-13)

- **Cubes stay as now:** circling, in "auto" too.
- **NPCs shoot when they are hit.** So the strongest avoidance goes to those hitting us now (their reach is radius + 250); then to the kinds that attacked on their own (the bot remembers); NPCs nobody touches count weakly.

## Done (2026-11-13)

- `Threats`: the point score (D2).
- `Attacker`:
  - a mode per NPC: the "Movement" column in the table or "In combat" of the config, "Auto" by the speed of the NPC kind (D3);
  - circling as in the reference approach with a threat score: step from speeds, side by 5 points, spiral (D1);
  - backing off and standing with a threat score;
  - approach from the safe side (D4).
- `Targets`: among equal priorities, a target without a crowd of aggressive NPCs nearby goes first (D4).
- Tests: circling away from a shooting NPC, standing out of its reach, "auto" for a stationary target, backing off from a chaser.
- **Left (D5): live check, BL_FARM on 2-BL, CUBIKON.**

## Overnight tests (2026-11-13, Solace, LCB-10, everything on credits)

Maps of the own company (EIC), 15-25 min each. Combat records are in `local/fight-log.csv`.

| Map | Killed per cycle | Per hour | Repairs / deaths | What is seen |
|---|---|---|---|---|
| 2-1 | 9-10 | 30-35 | 0 / 0 | starter map: newcomers finish Streuners first, almost no rewards; not suitable for farming |
| 2-2 | 24 | 70 | 0 / 0 | Lordakia "vanished" at the edge of view; fixed (fly to the last place for 3 s) |
| 2-3 | 61-83 | 179-276 | 0 / 0 | Mordon, Devolarium and all bosses can be killed; Lordakia and Saimon are almost always someone else's already; chasing in the run configuration gave +50 % |
| 2-6 | 67 | 195 | 0 / 0 | Kristallin, Plagued Kristallin, Boss Kristallin |
| 2-7 | 71 in 25 min | 167 | 0 / 0 | Kristallin, Kristallon; Boss Kristallon on LCB-10: "cannot handle" |
| 2-8 | 78 | 228 | 0 / 0 | StreuneR, Boss StreuneR |
| 2-BL | 0 | 0 | frequent / 4 deaths | a crowd of Abide I and Steadfast III, a ship without shields in the combat configuration: cannot handle |

**Learned radii** (`local/npc-radius-learned.json`; the learning was removed on 2026-11-20, radii are as in the reference approach, see `docs/PLAN.md`):
- Kristallin: 605;
- Kristallon: 680, the limit: farther, the lasers do not reach;
- Plagued Kristallin: 740;
- Boss Kristallon: 675;
- Boss Mordon: 550.

**What changed overnight:**
- **Target choice:**
  - "only in the preferred zone" now works;
  - a target in a crowd of aggressive NPCs is skipped;
  - a target closer to another player is skipped;
  - an NPC wounded not by us is someone else's.
- **Course of the fight:**
  - "cannot handle": give up a target that cannot be killed before a repair, and skip its kind for 10 -> 20 -> 40 min;
  - a target that left the view: fly to the last place for 3 s;
  - circling tightens only around a fleeing target;
  - backing off at 85 % of the radius;
  - "Auto" decides by speed after 1.5 s.
- **Radius learning per NPC kind:** farther while the target deals more than 25 % of the fight, closer if the lasers do not reach.
- **The pet locator in the "kill and collect" module** (flag `PET_LOCATOR`).
- **Run configuration:** only to chase a nearly dead target, as `RUN_CONFIG_IN_CIRCLE` of the reference approach; chasing in the run configuration (`runModeChase`) is on in the test configs.
- **Survival:**
  - the repair is checked before backing off from an NPC;
  - an early repair on fast HP loss;
  - backing off from a crowd, not from one NPC to another;
  - a nearly dead target is finished before backing off.

## Morning 2026-11-13

| Map | Result | What is seen |
|---|---|---|
| 2-3, 63 min | 210 NPCs (200/h), 0 repairs / 0 deaths | Lordakia dies with the first volley: the fight was logged as "vanished from view", and the kill was not counted |
| 2-7, 60 min | 62 NPCs, ~32 million credits/h, 1 death | Boss Kristallon can be killed (14 of 14, ~140 s, -11 % HP per fight); the death: time ran out in the middle of a boss fight |

**What changed:**
- a target destroyed by the server next to the ship is our kill, even if the server has not yet confirmed the attack;
- a server restart ("Server restarting...") is not a sign of trouble: wait 5-8 min and log in again;
- for a standing or nearly dead target the radius is not cut to 600 (the reference rule) if a larger one is learned for the kind;
- "time ran out": finish the fight first (at most 5 min), then leave; if an NPC hits at the portal while leaving, jump through the portal and leave on the other side;
- in the summary the cargo resources are separate from the picked-up boxes.

## Day 2026-11-13: 3-BL (Impulse II on MCB-25, Attend IX on UCB-100)

**Circling as in the reference approach** (checked against its sources):
- the side is chosen every step: up to N points ahead and back (the setting "Look ahead when circling" = the reference
  `MAX_CIRCLE_ITERATIONS`, default 5, carried over from imported profiles); the side changes only if one side
  is clear and the other is not, or the difference is more than 300;
- point score: -1000 where it is forbidden (mines, forbidden zones, stations of other clans, offenders), minus "how deep
  the point is inside the radius" of every other NPC; the radius comes from the NPC table, the weight is 1 for all, and the pack counts too.
- Result: an Impulse pack hits for ~3 s per fight instead of 10-23, the target itself ~3 s; ~120 Impulses/h, 3-4 repairs per 40 min.

**Beyond the reference approach:**
- a slow NPC of another kind next to the target (Attend IX, Steadfast III): the target is led away ("Leading ... away from ..."), instead of
  circling past it; it does not lead away from a pack of its own kind (useless, the pack is fast);
- Attend IX: "Auto" picks "keep distance" (the radius settled at 670 -> 700); Impulses with the
  same priority were added to the Attend config: the bot fights off the pack, fewer repairs, ~10 Blacklight traces per Attend.

**Not solved:** Steadfast III hits from farther than its radius in the table (up to 29 s per fight). Options: a larger radius by hand
or remembering from which distance an NPC reaches. In common BL profiles Steadfast and Abide usually do not hit (`PASSIVE`).

## Removed 2026-11-16: "Back off from NPCs I do not hit if they shoot" (`flee.npcs`)

The checkbox was added on 2026-11-13 for 2-BL (Abide I hit the ship while it farmed Impulses). It broke other scenarios:
at Cubikon its Protegits shoot all the time and the bot backed off instead of fighting; on 5-3 palladium was not collected because of Interceptor
and Barracuda. By decision the feature was removed entirely: from `Offenders` (the account of shooting NPCs and their circles), from
`BotConfig.Flee`, from the "Safety" and "Palladium" tabs. The key `"npcs"` in old configs is ignored. Avoiding
shooting players and foreign stations stayed, as did the choice of a retreat point in the allowed part of the map.

**2026-11-16:** "Lead the target away from an NPC that attacks on its own" (instead of a circle) is not enabled in the fight with Cubikon: its Protegits
fly together with it, the bot led the cube away and was within reach only ~55 % of the fight. The bot circles the cube as the reference approach does.
