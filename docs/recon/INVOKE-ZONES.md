# Invoke farming on BL and a reference zone profile (2026-11-14)

Analysis of a running instance of a third-party bot (read only, nothing was changed). The active profile was an
"Invoke 1-BL defence" profile saved on 2026-11-14 19:52. A copy of the profile for analysis lives only in a temporary
folder and is not put in git.

## Module and general settings

- The module is the ordinary **Kill & collect** of that bot, not a separate "invoke module" (plugin modules for
  invokes exist in the profile but are not enabled).
- Working map: **1-BL (306)**. Configs: attack 1 / formation 9, avoiding 1, fleeing 2, repair 2 / formation `p`.
- Repair: leave at HP 20–50 %, with no NPC at 5 %; revive at the **base** (`REVIVE: BASE`), instant repair
  (`INSTANT_REPAIR 500`), unlimited deaths (`MAX_DEATHS -1`).
- **No fleeing from players** (`RUN_FROM_ENEMIES false`).
- Pet: the enemy locator. Boxes are not collected.

## Targets (NPCs on BL maps)

| NPC | attack | radius | priority | flags |
|---|---|---|---|---|
| `\\ Invoke XVI //` | yes | 500 | **−10000** (always first) | PET_LOCATOR, IGNORE_ATTACKED, IGNORE_OWNERSHIP, USE_RSB |
| `\\ Impulse II //` | yes | 560 | 0 | IGNORE_ATTACKED, IGNORE_OWNERSHIP, USE_RSB |
| `\\ Steadfast III //` | no | 560 | 0 | PASSIVE, USE_RSB |
| Attend IX, Abide I, Mindfire Behemoth, Strokelight Barrage, Barrage Seeker Rocket | no | | | |

The pet locator looks for Invoke XVI; the bot ignores foreign targets and "already attacked", so it hits an Invoke even
when others are hitting it. It leaves the Behemoth and Strokelight alone.

## Zones: the main point

The zones of that bot are a **30×30** grid per map (a cell is ~700×436 on a 21 000×13 100 map), a base64 bit grid
(read by the importer of external profiles). All three BL maps are done the same way:

1. **The preferred zone is 4 separate cells at the corners of a rectangle.** Kill & collect wanders over random points
   of the preferred zone, and there are no other cells, so the ship **goes in a circle between four points** like a
   patrol. Invokes appear and fly to it.
2. **The forbidden zone is walls.** Large blocks close almost the whole map, leaving narrow **corridors** from the
   portals to the patrol rectangle. The Behemoth spawn places lie **inside forbidden blocks** (2-BL, 3-BL) or are cut
   off by a wall (1-BL), so the bot never gets to the Behemoth's trains.

Legend below: `P` is a preferred cell, `#` forbidden, `O` a portal, `B` a Behemoth spawn.

### 1-BL (the working map)

```
..............................
..............................
...##.........................
..####....O..............##...
..####...................##...
...##....................##...
.........................##...
.........................##...
..P..P...................##...
.........................##...
.........................##...
.........................##...
.........................##...
.........................##B..
.............#####.......##...
.............#####.......##...
..P..P.......#####.......##...
.............#####.......##...
.........................#####
.........................#####
..............................
..............................
..............................
..............................
..............................
..............................
.O..........................O.
..............................
..............................
..............................
```

Patrol: the western edge, points ~(1 750, 3 711), (3 850, 3 711), (1 750, 7 205), (3 850, 7 205). A vertical wall at
x ≈ 17 500–18 900 cuts off the east with the Behemoth spawn (19 300 / 5 700). The blocks in the centre
(~9 100–12 600 / 6 100–7 900) are at the clan station (a safety point at 10 935 / 7 260) and at the top left. The rest
of the map is open.

### 2-BL

```
..............................
.......######.O###############
#############..###############
##############...#############
##############...#############
##############..............##
###############.............##
###############..#########..##
###############..#########..##
###############..#########..##
###############..#########..##
..#######B#####..#########..##
..#############..#########..##
O.#############..#########..##
.##############..#########..##
.##############..#########..##
.##############..#########...#
.##############..#########....
.#############.......#######.O
.#############.......#######..
.############.................
......................##......
......................########
.....................#########
..........P.....P....#########
######...............#########
######...............#########
######...............#########
######....P.....P....#########
######...............#########
```

Three corridors: from the portal to 1-BL down (x ≈ 10 500–11 900), from the portal to 3-BL along the right edge, from
the portal to 2-8 down the left edge; all converge on the patrol at the bottom ~(7 350–11 550 / 10 700–12 450).

### 3-BL

```
.###############..............
.###############..............
.###############........P...P.
.###############..............
.###############..............
.###############..............
.###############..............
.###############....O.........
.#####B##############...P...P.
.####################.........
.####################.........
.####################.........
.####################.........
.####################.........
.####################.........
.####################...######
.####################...######
.####################...######
.####################...######
.####################...######
.####################...######
.####################...######
.####################.........
..............................
..............................
..............................
..............................
..O........................O..
..............................
..............................
```

The left half is closed entirely together with the Behemoth; the patrol is the top right corner
~(17 150–19 950 / 1 090–3 710), a corridor down to the portal to 2-BL (x ≈ 14 700–16 800), the bottom of the map is
open for the way from the portal to 1-BL.

## Defence and behaviours

- A "supreme conditions" behaviour: when a **player** shoots at us within 800, **EMP-01** is used; also **ISH-01**
  ("ISH 70%") and **PET Link**. Nothing is switched on against NPCs.
- An anti-push repair behaviour: after 5 deaths in a row, revive at the base for 10 min, falling back to the portal.
- An assembly behaviour (premium): crafting **seprom** (keep 50 000, batch 10), **RSB-75** and **A-BL** (keep
  100 000, 1 at a time), every 20 s, at most 20 in a row.
- Safety: portals on BL are marked "do not flee / do not jump", except 3-BL → 2-BL (jump when fleeing).
- Other enabled things: automatic booster purchase, sending retrievers (Dispatch), the gate spinner, pet repair at
  80 %, the calendar bonus, smart BL travel.

## What the log shows

- 374 deaths since 13.11 18:03, and on 14.11 from 19:41 to 19:54 **12 deaths in 13 minutes** (several different
  players): players hunt the patrol. Repair is instant (counter ~41 thousand), so the bot simply returns.
- An error in the automatic booster purchase (`StringIndexOutOfBoundsException` in a booster-stats routine) repeats.

## What can be taken over

- The scheme "a patrol of 4 corner cells + walls with corridors" transfers as is: we have preferred and forbidden
  zones (`BotConfig.Zones`, the navigator avoids forbidden ones), and the importer of external profiles already
  reads such grids.
- The Behemoth and its trains are excluded by walls, not by logic, which is a simple and reliable way not to reach the
  trains.
- Defence against players only (EMP → ISH); against NPCs, ordinary combat with Invoke priority.

## Our configs "like the reference profile" (2026-11-14, not tested)

`invoke - 1-BL`, `invoke - 2-BL`, `invoke - 3-BL` in `local/configs/`, assigned to no account. Made by importing the
profile, identical except for the working map (306 / 307 / 308).

Carried over one to one:
- the Kill & collect module (`KILL_COLLECT`), the zones of all three BL maps (4 patrol cells and walls): the same grids;
- NPCs: Invoke XVI (radius 500, priority −10000, locator, "ignore who attacks / whose"), Impulse II (560,
  "ignore"), the other BL NPCs are not attacked; RSB-75 by flag;
- repair 20–50 % HP, 5 % with no NPC, up to 45 % shield, config 2; revive at the base; unlimited deaths; no fleeing
  from players; safety points (portals "do not flee", 3-BL → 2-BL "jump when fleeing", clan stations);
- mine avoidance; circling (`circle`, 5 attempts), ignoring targets farther than 3 000, NPC grouping;
- crafting as the assembly behaviour: seprom up to 50 000 in batches of 10, RSB-75 and A-BL up to 100 000, 1 at a time.

Done by meaning (the reference uses keys, we use names):
- ammo: UCB-100 by default (key 1), Invoke XVI gets A-BL (key 3), Impulse II MCB-50, rockets and launcher as in our
  Behemoth train config; formations: combat Drill, avoiding and fleeing Wheel (the reference uses keys 9 and 0);
- the "supreme conditions" defence (a player shoots within 800 → EMP-01, ISH-01) is the flags `USE_EMP`, `USE_ISH` on
  Invoke and Impulse, ISH at HP below 70 % (`loot.options.ishBelow`);
- the anti-push repair (5 deaths in a row → 10 min at the base) is absent here, since revival is at the base anyway.

Unknown, to be checked in a test:
- **the number of Invoke XVI for the pet locator**: it is not in `reference/maps/npcs.json` (the import set 13 =
  Cubikon; it is set to 0). On BL the locator shows numbers 175–177 ("Locator: targets on the map [176, 175, 177]");
  which of them is the Invoke has to be read from the log in a test and entered in `pet.locatorTarget`;
- that the reference's keys 1/3/9/0 are the same ammo and formations on the test account;
- that the flags `USE_EMP`/`USE_ISH` fire here on a player's attack like the reference's conditions (the reference
  fires them only on players).

Test: assign the config to an account on a map without a Behemoth config; watch that the ship goes between the 4
patrol points, does not enter forbidden blocks (towards the Behemoth), hits Invoke first, and EMP/ISH fire only when
players attack.

## A new profile export (2026-11-16) and what changed here

The profile was exported again (working map 307, 2-BL). The zones of all three BL maps are the same grids as in
`invoke - 2-BL` (compared cell by cell). What changed in the reference itself:
- **Impulse II has the flag `PASSIVE`**: the reference takes such an NPC as a target only when it aims at the ship, and
  finishes a fight once begun. Here the flag now works the same way (`Targets.passiveIdle`: the NPC shoots the ship,
  by `attackTargetId` or a recent hit on it; otherwise it is not a target). It affects target choice of the "kill and
  collect" module; the Behemoth and Cubikon have their own target choice.
- **Revival at the portal** (`REVIVE: PORTAL`) instead of the base.
- **Formations are keys `t` (combat and fleeing), `r` (avoiding), `p` (repair)** instead of 9 and 0. Fleeing now uses
  the same key as combat; here fleeing = the combat formation (Drill). Which formation is on `r` and `p` is not visible
  from the profile: avoiding was left as Wheel, repair has no formation of its own.

`invoke - 2-BL` was adjusted accordingly (a copy before the change is `*.before-passive-20261116.bak`); the Default
"Blacklight Invoke" is now this same config (before, it was a variant for 3-BL, kept as `BL_INVOKE_GB2`).

## Boxes on invokes, as in the reference (2026-11-16)

The profile: collect only SOLAR_CLASH (priority −10000, wait 0), radius 400, "do not take contested" yes, "keep away
from enemies" no; `invoke - 2-BL` has the same. The reference's logic (its loot-and-collect and collector modules; the
profile runs on its shared kill-and-collect module, which is what was ported) and what was done here:
- **without a target**: any box of the map that can be reached (best by priority, then nearest); it was so here too;
- **in combat**: the best box of the map if it is not farther than 400 from the ship and the target's HP is not below
  25 %; the ship flies to it and keeps shooting; for a target with `IGNORE_BOXES`, only boxes not farther than 2 radii
  of the target (at most 800). Before, no boxes were taken in combat here; now `KillModule.fightBox` /
  `BoxPicker.tickFight`;
- **contested**: another player is flying to the box and will arrive earlier than the ship in twice the time (we do not
  know others' speed, so it is taken equal to ours). Before here: any player closer than 300 to the box;
- **at a forbidden zone**: the reference takes a box while the nearest free point is closer than 200; the same here
  (8 directions at 190). Before, no box in a forbidden zone was taken.
Kept our own: not taking boxes near mines and near players who shot at the ship. The 30 s near the death place of an
NPC with `IGNORE_BOXES` (the flag's meaning in another bot) was removed 2026-11-17: the flag works in combat only, as in
the reference; in combat, a box farther than three radii of the target means patrol mode, nearer means combat mode.

**Box name.** In the reference profile the boxes of Invoke (and of the Behemoth) are `SOLAR_CLASH`, while the server
sends `INVOKE_XVI_BOX_2` (`MINDFIRE_BEHEMOTH_BOX_2`). Live test 2026-11-16: the Invoke was killed, the box not taken,
since the type did not match. Now the `SOLAR_CLASH` rule also applies to these types (`BoxCatalog.darkBotName`).

## Locator and "drop everything" (2026-11-17)

Live: after finding an Invoke the bot flew with a delay. The main cause: in combat the module stopped asking the locator
to search for the Invoke (it was already in the sights), and the pet took the config's "Search enemies" mode with the
target 13 (Cubikon, from the profile import), so for the duration of the fight and ~5 s after, the locator was blind to
the next Invoke. Now the locator always looks for the best target of the list with the "locator" flag, in combat too
(`KillModule.petLocator`).

The setting "Drop everything for a higher-priority target" (the "Kill" tab, `modules.kill.dropForHigher`; enabled in the
Default "Blacklight Invoke" and `invoke - 2-BL`): a higher-priority target appeared nearby or the locator gave a fresh
point, and the fight is dropped at once, even if the current target is almost dead or shoots at the ship. Without the
tick it is as before: only if the current one is not shooting and not nearly dead, and only for a visible target. A
point where the target no longer is does not make it drop the fight. The game's own delay (the locator point comes
0.1–2.5 s after the target list) remains.

## Why the other bot got there first (2026-11-17)

On one account the bot finds the Invoke on average at 45–72 % HP, our damage share ~60 % (after 13:00 ~43 %), from 100 %
HP about 10 fights of 50 per hour; "Target: Invoke XVI at 6xx" is always a bit under 700. Causes:
1. The rule "another player is nearer" (`Targets.someoneNearer`, 13.11, for ordinary maps: the reward goes to the first
   hitter): at an Invoke someone almost always stands, so the bot flew to the locator's point silently until it was
   itself nearer than 700. The Invoke's reward is by damage. Now the rule does not apply to NPCs with the flags
   "ignore who hit first / who attacks" (`Targets.ownerIgnored`: Invoke, Behemoth, Cubikon), as in the reference.
2. Human pauses: 0.3–0.9 s before choosing a target, 0.8–1.5 s before a shot. Now this is the tick "Human pauses before
   actions" (the "General" tab, `modules.human.pauses`), **off by default**: no config has it, so it is off. It switches
   only the reaction before an action (`BotContext.react`: target choice, shot, rockets, a jump when fleeing, logout,
   releasing the pet, a click on a box, a random addition before repair). Repeats and rhythm (`BotContext.pause`: repeated
   target choice, movement step, captcha, website, invitations, selling) are always on.

## Three Defaults per map (2026-11-17)
The Default "Blacklight Invoke" is replaced by three: "Blacklight Invoke 1-BL", "... 2-BL", "... 3-BL". Each is a 1:1 copy
of the config `invoke - 2-BL` run on 17.11 (Invoke XVI flags, boosters DMG-B01/B02 with purchase off, locator target
13), differing only in the working map (306/307/308) and the description. The zones and safety points of all three BL
maps are already in it, from the same reference profile (preferred zone = 4 cells on each map).

## Invokes under enemy trains: "straight through" (2026-11-17)
One account on 2-BL lost 122 times in a day to the same players: "avoid offenders" takes the ship 1 500 away from where
the player was seen, and the player catches up and kills within ~8 s. Required behaviour: push straight through to the
Invoke, with the EMP and the wall, as on the Behemoth; leave the ordinary configs alone.
- The NPC flag **RUSH** ("straight through"), only on Invoke XVI. While such a target is the fight's target, the locator
  leads to it or it is visible: no repair (healing by abilities goes on), no fleeing, no "avoid offenders", offenders'
  circles do not hinder the route and target choice, nor do trains; the approach is in the running configuration. Once
  the Invoke is killed, everything is as in the config again (boxes are picked up while the fight goes on).
- EMP-01: an enemy shoots at the ship or is closer than 1 500 to it, and the Invoke is closer than
  `modules.kill.rushEmpWithin` (1 500, the "Kill" tab); ISH-01: a loss of 15 % HP in 2 s or HP below the ISH threshold
  under players' fire; not together (ISH holds 3 s, EMP→ISH 5 s), within the use limits.
- The Defaults "Blacklight Invoke Train 1-BL / 2-BL / 3-BL" are copies of "Blacklight Invoke ..." with RUSH on Invoke
  XVI; "Blacklight Invoke 1/2/3-BL" are unchanged.
- In the Defaults "... Train" (not in the ordinary "Blacklight Invoke 1/2/3-BL"): "avoid those who shot or killed", 1 500
  around (while the target is an Invoke, the "straight through" rule disables it), and **no forbidden zones**: the
  forbidden zones were removed in the configs, not in the code (the zones took the ship away from the Invoke and under
  a train).
- Cloaking outside combat (`Cloaker`, the "Kill" tab tick `modules.kill.useCloak`, on in Train): CL04K while the ship is
  not hitting and not collecting; its own attack removes it; not more often than once a minute; if it did not switch on
  twice in a row (charges ran out), it does not try for 5 min; with no CL04K, one line in the journal. Deaths under
  trains are no reason to retreat (a chosen policy): the main thing is damage to Invokes; the HP flee in the config is
  kept, but while the target is an Invoke it does not apply ("straight through"). The preferred cells in Train stay.
