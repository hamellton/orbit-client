# Versions

The bot's published versions, «major.minor.patch» (docs/UPDATE.md «Version numbers»): what each one brought and how it
was checked. Machines on a version take a newer one by themselves between their runs.

## 1.0.15 (2026-12-12)

- Account settings (`accounts.json`): the program's accounts no longer read the file while one of them replaces it (Windows
  refuses that), a change is one step so none is lost, a file held by another program is tried again for a second; the
  config set back after the daily Trinity run is tried again till it is written (docs/PLAN.md «The accounts' settings
  file»).
- The default config "Galaxy Gates Fiesta" buys 5 Galaxy Coupons a day (the reserve of 20 000 uridium kept).
- Checked: all tests, new ones for many accounts writing at once, a held file and the config set back later.

## 1.0.14 (2026-12-12)

- Fiesta: Galaxy Coupons bought in the shop for uridium, a set number a day within the shop's daily limit (the "Gates" tab,
  block "Fiesta", «Buy coupons a day»; 0 = none, the default). The price and the day's remainder come from the shop's page,
  the uridium reserve is kept, only while the event is seen (docs/FIESTA.md §7).
- Checked: all tests, new ones for the purchase; the settings block rendered in both themes; no live purchase yet.
- Rolled out by the self-update: three machines on 1.0.14 within 6 min of the publish, every account back in the game, no
  errors. Found on the way, older than this version: on Windows the config's return after the daily Trinity run failed once
  (`accounts.json` held by another reader while it was replaced); the running account went on with the right config, the
  next restart took the Trinity one and the ship stood idle. Fixed in 1.0.15.

## 1.0.13 (2026-12-11)

- Ship setup: on a change of situation the drone formation changes first and the configuration after it (was the other
  way, so the formation came 5.5 s after the configuration at best) (docs/PLAN.md «Order of the formation and the
  configuration»).
- Checked: all tests, new ones for the order and for a formation on cooldown that does not hold the configuration.

## 1.0.12 (2026-12-11)

- Proxy: map pictures are downloaded by each account's own way (its proxy, or direct only for an account without one);
  Play by hand passes the game host's name to the proxy instead of looking it up on this computer (docs/PLAN.md §3.2).
- Switches «Enrich from the hold» and «Bring ore from Skylab» greyed out on the program's own configs (Default, Leveling),
  with a hint why; before, a click only ended in «Config not saved» (docs/UI.md).
- Checked: all tests; the greyed switches not rendered and not checked live yet.
- Rolled out by the self-update: both running machines on 1.0.12 within 5 min of the publish, every account back in the
  game a few minutes later, no errors.

## 1.0.11 (2026-12-11)

- Update: an account stopped by hand is not started again by an update that comes while it is still logging out.
- Release server: after a new client build a release is published only when the protocol hash changed (docs/UPDATE.md).
- Checked: all tests, a new one for the account stopped by hand.

## 1.0.10 (2026-12-11, published by the release server)

- The commit of 1.0.9 after a new client build with the same protocol (`0d0ffeaa…`): a needless release, every bot logged
  out and restarted; an account stopped by hand 13 s before it was started again. Both fixed in 1.0.11. 1.0.4 was the
  same kind: the protocol it carried was already in 1.0.3.

## 1.0.9 (2026-12-11)

- Status colours: green while the bot works (a fight, a destroyed ship and its repair, a ship change, a login, the login
  queue), yellow for the connection only, grey when out by plan (stopped, a break, the wait for an update), red when it
  needs a look (stopped by a problem, an error in its config, or out of the game over 5 minutes with no reason). Before,
  a destroyed ship was red and a ship change yellow or grey (docs/UI.md «Status colours»).
- Classic: the ☰ menu's two switches under a heading with the config's name, «Enrich from the hold» and «Bring ore from
  Skylab» (docs/UI.md).
- Dispatch: the wait for a slot reads «slot N (P uridium) is bought at X uridium; not yet» (was «… bought from …», which
  read as a purchase).
- Checked: all tests, new ones for the colours.

## 1.0.8 (2026-12-11)

- Dispatch: a refused collect waits a minute and no longer stops the sending for 30 min; a refusal from an earlier session
  is not read again after a login; a slot is collected at 0, not a second before (docs/DISPATCH.md). Before, a starter
  with five slots left them idle after one refused collect, and every ship change renewed the pause.
- Checked: all tests, new ones for the old refusal after a login and the refused collect with the sending going on.

## 1.0.7 (2026-12-11)

- Update: a newer version is looked for every 5 minutes ±1 at random (was every 30); the manifest is asked for with its
  last ETag / Last-Modified, so while nothing is published the answer is an empty «not modified» and the signature is not
  read. The settings window shows when the update server last answered and has «Check now» (docs/UPDATE.md).
- Checked: all tests; the settings window rendered off-window in both themes.

## 1.0.6 (2026-12-11)

- Stop: a stop by hand waits for the logout as long as the ship is amid a run (gates, Trinity, LoW, an escort); the
  two-minute limit counts only on an ordinary map, «Close now» still closes at once. Before, «Stop all» amid a Trinity
  fight closed two accounts' connections after two minutes and the run was lost (docs/GALAXY-GATES.md).
- Account window: the saved password shown in a locked field («change» unlocks it); a «dosid» row with the site session of
  the chosen server, pasted from a browser after a captcha and taken at the next login (docs/UI.md).
- Checked: all tests; the window not rendered and not checked live yet.

## 1.0.5 (2026-12-11)

- Update: an account still waiting in the login queue counts as running, so a release found right after a restart logs it
  out and starts it again with the others. Before, a restart started only the accounts already logged in (docs/UPDATE.md
  «A newer release»).
- Checked: all tests.

## 1.0.4 (2026-12-11, built by the release server after a game patch)

- The commit of 1.0.3 with the game's new protocol, published by the server itself.
- Rollout of 1.0.3 and 1.0.4 (times UTC): a Windows server with 1 account — 1.0.3 at its check 23:40:27, out in 8 s,
  restarted 23:40:40; a Linux server with 4 accounts — 1.0.3 at 23:46, all four back. A Windows laptop with 11 accounts
  waited for 5 of them to finish a Trinity run, restarted on 1.0.2 at 00:34, found 1.0.3 a minute later while 7 accounts
  were still in the login queue and restarted with the 4 already logged in; at 1.0.4 (05:09) one more was resting between
  sessions and was left out too. The cause is fixed in 1.0.5; the missing accounts had to be started again by hand.

## 1.0.3 (2026-12-11)

- Connection: a frozen session is left at once — a real move with no position from the server for 12 s means the server
  holds the ship; a new connection right away, not more often than every 30 s (was about 1.5 min of flying blind, then a
  new login or the server closing it). All the starters' frozen sessions were on one game server (docs/LEVELING.md «A
  portal never offered: the packet study»).
- Checked: all tests, new ones for the freeze rule (an answered move, 12 s unanswered, the 30 s gap, a click on the ship's
  own spot).

## 1.0.2 (2026-12-10)

- Leveling: the starters buy the 3rd, 4th and 5th dispatch slots (50 000 + 100 000 + 100 000 uridium) once they hold
  400 000 uridium, one after another by their own slot count, and send R-01 into all five; the dispatch is on in the
  palladium and Trinity leveling configs too (docs/DISPATCH.md, docs/LEVELING.md «Dispatch»).
- Docs: Blacklight boxes give no diametrion (the drops counted for them were the retrievers'); the portal freeze study; the
  second program started by a leftover task.
- Checked: all tests, new ones for the slot rule (three at 400 000, none below, the 4th and 5th from 350 000 with three
  slots, none with the setting off).

## 1.0.1 (2026-12-10)

- Leveling: whether the palladium stage is wanted is read from the account every round, never from a local file: the green
  keys and 75 for each Prometheus laser owned (35 at most) against 3 625 (35 lasers and 1 000 kept). A craft of the lasers
  never sends the account back; keys spent on anything else do. An account already on the Nostromo goes on with the stage
  without flying to 5-2 again (docs/LEVELING.md «Palladium: wanted or not»).
- Leveling: whether the Nostromo's engines are due is read from the site's hangars, in the game and out of it.
- Skylab: a login on the Skylab ship with no visit kept on this computer finishes the visit and goes back to the account's
  start ship (or the palladium collect ship) (docs/SKYLAB.md).
- Checked: all tests, new ones for the stage's rule and the visit without its file. The first version every machine took by
  itself (2026-12-10, times UTC): published 16:50; a Linux server with 4 accounts — downloaded at its 30-minute check 17:12:34,
  the accounts out in 45 s, restarted on 1.0.1 at 17:13:24; a Windows server with 1 account — 17:15:08, out in 20 s, restarted
  17:15:31; a Windows laptop with 11 accounts — 17:14:45, out in 2 min, restarted 17:16:43. Every account started again by
  itself and logged in through the login queue.

## 1.0.0 (2026-12-10, the numbering started again)

The numbering started again at 1.0.0 (sequence 1), every machine reinstalled with it once by hand: the machines had been
updated by hand builds, which did not take releases by themselves. The versions below are the earlier numbering's.

- A build made by hand takes a release made from a later commit (builds and manifests carry their commit's time).
- Travel: a portal never offered — out of its range and back in, after three times a new login; never a blind press.
- The gate reward record starts only on gate and reward texts, its file capped at 64 MB.
- Leveling: a promerium trip ends at 7 000 in the engines (was 10 000).
- Checked: all tests; new ones for the hand build's update rule and the portal's new login.

## 1.1.8 (2026-12-09)

- Fix: the shop's CL04K-XS is one invisibility that starts at the purchase and adds nothing to the item bar — an accepted
  purchase is done (1.1.7 took it for «bought, nothing came» and stopped buying); bought only while the ship is visible and
  out of combat, at most once in 2 min, none more that run after three in a row that never made the ship invisible.
- Fiesta: each level's rewards (sure items and chances) and the activity rewards shown are logged as the server sends them;
  where the Galaxy Coupons come from (docs/FIESTA.md).
- Checked: all tests, new ones for the one-shot invisibility and the reward text.

## 1.1.7 (2026-12-09)

- Fix: the invisibility's «buy CL04K-XS in the shop» bought nothing — the cloaks are sold on the shop's «Specials» tab,
  and only the ammunition page was read («the shop has no such item»). Their offers and the account's own price now come
  from that tab, the purchase sent as that tab's page sends it.
- Checked: all tests, a new one for the Specials tab's cloak offer.

## 1.1.6 (2026-12-09)

- Invisibility in any config: the «Collecting» tab's «Invisibility (CL04K) all the time except in combat», and where a new
  cloak comes from — none, CL04K-XS bought in the shop at its current price (the uridium reserve kept, also with the
  purchases off) or a CL04K-CPU crafted and fitted at the nearest base (x-1 or x-8, the behemoth's trip; its base is now
  the nearer of the two for the behemoth too) (docs/PLAN.md «Invisibility in any config»).
- Fiesta: with «the next level» the bot aims at the highest level the game has opened, also after a restart (a restart had
  gone back to level I with III open).
- An update whose install did not go through (another program from the same folder holding the files) is left alone for
  30 min instead of every minute (docs/UPDATE.md §8a).
- Checked: all tests, new ones for the invisibility (the collector cloaked, the shop's cloak bought with the purchases off,
  the tab's settings), the Fiesta level after a restart and the update's back-off; the tab rendered off-window in both
  themes and three languages.

## 1.1.5 (2026-12-09)

- The way out blocked by mines: flying to the portal or base to log out, no nearer for 30 s with mines about and no enemy
  player near — the logout where the ship stands (a field of mines on 2-3 had held a stopping ship for 5 minutes).
- Fix: a target that died in the tick the module took the next one is counted as a kill (Fiesta's one-volley kills were
  logged as «changed target», «NPCs killed 0»).
- Checked: all tests, new ones for the mines on the way out and the kill on a target switch.

## 1.1.4 (2026-12-09)

- Fix: a named gate's wave and end lines («Fiesta Gate - Wave 1», «… Gate completed») are the game's notices; Fiesta's first
  wave had stopped the account as a person's line. First live Fiesta entry recorded (docs/FIESTA.md §6: portal 303, the
  window on the jump, prices I–V 1/5/10/15/23 coupons).
- Fix: the leveling mode's «map closed for this level» is each account's own, for its session, and the presses at a portal
  start again after a lost connection; in a storm of dropped connections one starter's false verdict had taken the way to
  5-3 from every starter of the program (docs/LEVELING.md «Isolation»).
- Checked: all tests, new ones for the Fiesta lines, presses broken by lost connections and verdicts kept per account.

## 1.1.3 (2026-12-08)

- Fix: Classic's tiles (sizes M and L, both themes) showed two lines side by side round the map and at the numbers
  row's right; the tile's edge now lies on its own outermost pixels and takes no room, so the map's frame and the
  numbers' lines fall on it (`TilesPage.FlushEdge`); the map itself is untouched (docs/UI.md 3c).
- Checked: all tests; every look rendered off-window before and after in both themes — only the tiles changed.

## 1.1.2 (2026-12-08)

- Fleeing from players as the reference memory bot's safety finder: a player who shot at the ship is remembered for
  `flee.rememberSec` as that player, and the danger lasts only while such a player (or, by the mode, an enemy or a listed
  player in sight) is in view — at the portal the ship goes back to work as soon as nobody counted is in view instead of
  waiting out the remembered time; the module gets a moment every 2 minutes of waiting; a death or a new login forgets the
  flight and the remembered players. Avoiding offenders is unchanged.
- Checked: all tests, three new ones for the flight's end, a remembered attacker in view and the pause.

## 1.1.1 (2026-12-08)

- Fix: the two-ship palladium's selling ship keeps its pet in. It launched the pet on every short visit to sell at 5-2 and
  warned that the pet has no «Resource collector» (that gear is on the collecting ship's pet alone, docs/LEVELING.md
  «Isolation»). The pet's recall line is now «Removing pet — not needed here now».
- The publish command fails when the builder refuses a version or its build fails; the portal jump startup test no
  longer depends on the order of its threads (it failed once on the release server).
- Checked: all tests, a new one for the selling ship's pet.

## 1.1.0 (2026-12-08)

- The Fiesta event gate (docs/FIESTA.md §6): the gate module enters it by its window at portal 303 on x-1 for Galaxy
  Coupons — the highest level the coupons pay or a set one, then the next after a cleared one, a coupon reserve, a pause
  when coupons are short; inside every NPC is killed at the reference radius and the ship waits for the server to send
  it home after wave 18; the activity rewards are claimed while the event is seen. Maps 494–498 have their own gate entry
  (they were listed under Trinity). The default config "Galaxy Gates Fiesta" and a "Fiesta" block in the config window's
  "Gates" tab.
- Checked: all tests (the Fiesta ones: the catalog, the level choice, the window, the entry, no event, the rewards); the
  config window's block by off-window rendering. Not checked live: the event is not on.

## 1.0.0 (2026-12-08)

- Version numbers «major.minor.patch» (shown in the settings window and the journal); a hidden sequence number decides
  what is newer; the release server refuses a version that is not higher and makes the next patch version itself after
  a game patch.
- Everything of «1» below.
- Fix: the tabbed panes whose own tab row is hidden under the tabs' header still had their tabs laid out over the top
  of the page, so a hover or a click on the page's empty spots just under the header (the bar with ⚙ ▶) acted as on a
  tab; hidden tabs are now never under the mouse (`TabHeader.NoAreaUI`, Classic's `DeckTabsUI`), checked by the tab
  tests of Classic and Board.
- Rolled out by the self-update (sequence 4; a 1.0.0 without this fix had been published as sequence 3 and was
  replaced by this one under the same number).

## 1 (2026-12-08, the first numbering)

Everything the self-update work of that day brought, in one version:

- The protocol of game build 63878630 after the patch of that day; a plain message after a game patch instead of a
  script name.
- The bot updates itself (docs/UPDATE.md): a signed manifest, the archive checked, an install script that swaps the
  program and starts the same accounts again; after a game patch the accounts wait for the update; a regular update
  never interrupts a run (a gate, LoW, an escort).
- The gear ⚙ and the settings window in every look: language, look, theme, «Update the bot by itself» (on by default),
  this version, the version available, «Install now».
- Tabs as Board's in every look (docs/DECK.md «Tabs as Board's»): «All» after the first start, groups «group · N»,
  every started account's own tab (grouped ones too), «name · server» with Board's tooltip, the ✕ as Board's.
- One tabs' header in every look: real tabs of the look's style, the leading ones fixed, the accounts' in a scrolled row
  with «« »»; the selector on a window narrower than 1000 px and in iBot.
- The Windows install script writes every step into `update/install-update.log`.
- The release server's whole setup in the repository and a move to another server by one command (docs/UPDATE.md
  §3–6).
- Checked: all tests; the install scripts run for real on test folders (Unix; Windows success and failure); the
  self-update live from one version to the next on two machines with the setting on and by «Install now» on a third,
  before the numbering was started again.
