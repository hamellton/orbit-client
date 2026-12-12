# Work plan

Statuses: `[ ]` not started, `[~]` in progress, `[x]` done and confirmed.
After every stage — a stop, a demonstration, a confirmation.

Fixed decisions:
- Runs anywhere: a Windows server (24/7, headless), an ordinary Windows PC, a Mac. GUI and headless are equal modes on
  both OSes; both are checked on Windows and on a Mac.
- Tests run on a separate spare account without 2FA.
- Up to 5 accounts in one process, each with an optional proxy (SOCKS5/HTTP).
- The interface, logs and README are in English (Russian and Ukrainian are translations of the windows). Code and
  comments are in English.
- For personal use only. From other bots only facts and logic are taken, their code is not copied wholesale.
- Traffic is captured from the official `DarkOrbit Client.app`, without editing the swf where possible.
- No code or binaries of other bots are used. `reference/astra-config.json` is only a reference of options.
- An unsigned .dmg.

---

## Stage 0. Recon (without bot code)

- [~] 0.1 Environment: Temurin 21, JPEXS FFDec, git, the `reference/` and `tools/` structure.
- [~] 0.2 Study `DarkOrbit Client.app`: what it is built on (Electron + Flash/PPAPI?), where it loads
      `main.swf` from, how it gets the game server address (flashvars / `spacemap` / XML).
      *Check:* the path «site → main.swf URL → game server address/port» is described.
- [~] 0.3 Download the current `main.swf`, `preloader.swf`, `loadingscreen.swf`, record the version and hashes.
      *Check:* the files are in `reference/client/<version>/` (outside git), the version is in the report.
- [~] 0.4 A swf decryptor is not needed: the swf is not obfuscated.
      *Check:* FFDec opens the swf, the AS3 classes are readable.
- [~] 0.5 FFDec decompilation (CLI) into `reference/decompiled/<version>/`.
- [~] 0.6 Find the network layer: the socket, packet cutting (length, ID, byte order), the packet registry/factory,
      the handshake, encryption and the key source, the login sequence.
      *Check:* for each item — a class/method in the decompilation and a description in the report.
- [~] 0.7 Run a netcode parser on the current classes, fix it for the current client
      (in an own fork/copy in `tools/`).
      *Check:* a JSON with all packets; the number of packets in the JSON = the number of packet classes in the client.
- [~] 0.8 Study an existing netcode generator (conclusion: take it / write our own).
- [~] 0.9 Choose the MITM way for `DarkOrbit Client.app` (hosts/DNS, system proxy,
      a local policy server, etc.), check feasibility.
- [~] 0.10 The report `docs/recon/REPORT.md`: packet format, handshake, encryption, login, version,
      the MITM way, risks.
      *Stage done when:* the report + a JSON of all packets of the current version exist.

## Stage 1. Sniffer / MITM proxy

- [~] 1.1 Gradle skeleton (Kotlin DSL, Java 21, modules), Logback, JUnit 5, the CI script `./gradlew check`.
- [~] 1.2 The `net` module: cutting the stream into frames, reading the header.
- [~] 1.3 Implementation of encryption/handshake from the report, tests on synthetic data.
- [~] 1.4 A temporary (reflective/table) packet decoder from JSON — until the generator.
- [~] 1.5 The `sniffer` application: a «client ↔ server» proxy, decryption both ways,
      output of the packet name and fields, filters.
- [~] 1.6 Session recording to a file (format: time, direction, raw bytes, decrypted bytes).
      Session ids/keys are masked on export.
- [~] 1.7 Manual check: log into the game through the proxy, fly, shoot, collect a box, jump.
      *Done when:* the session is readable, unknown packets < 1%, the recording plays back.

## Stage 2. Protocol code generator

- [~] 2.1 A Java class generator from JSON (record/class + read/write codec), output to `protocol/build/generated`.
- [~] 2.2 The packet registry (ID → codec), the protocol version in the generated code.
- [~] 2.3 The script `scripts/update-protocol`: download the swf → decrypt → decompile →
      parse → generate → build (macOS/Linux + Windows).
- [~] 2.4 Round-trip tests for every packet (generated values).
- [~] 2.5 Tests on recorded traffic: decode → encode = the original bytes.
- [~] 2.6 Detecting an outdated protocol: a clear error «protocol version is outdated, run the regeneration».
      The account shows a plain message for the user, «The game was updated: this bot version does not support it yet —
      the bot needs an update» (no script names: the update is the maintainer's job); the log file keeps the details
      (the bot's client build and hash, the server's answer). Patch 2026-12-08: protocol updated to client build 63878630.
      Since then the bot installs the update itself: after a patch the accounts wait offline for a published release
      that speaks the new protocol (`docs/UPDATE.md`).
      *Done when:* all recorded packets are byte for byte; a full regeneration takes minutes.
      *Patch 2026-11-17:* the protocol was updated to client build 53972741. For several days the CDN served an old
      `main.swf` (build 81367938 — the first update was made from it); the script now downloads the client with
      `?__cv=<time>` bypassing the cache and checks the hash against what the server expects. The tests on recordings
      (`RecordedTrafficTest`, `StartupSequenceTest`, `LiveFactsReplay`, recorded quests, `WorldReplay`, `MapReplay`) fail
      until new recordings are made.

## Stage 3. Login and world

- [~] 3.1 `auth`: login by login/password and by a ready `dosid`, server choice, getting
      userID/sessionID/the game server address; clear errors (wrong password, captcha, ban, maintenance).
- [~] 3.2 A proxy per account (HTTP and the game TCP connection).
      *Done (2026-11-10):* an own SOCKS5 connector (RFC 1928/1929, the host name is resolved by the proxy) and HTTP
      CONNECT (Basic); a type without a scheme is detected itself. The site and minimap pictures go through a local
      relay on 127.0.0.1, own for every account (Java's built-in SOCKS resolves the name itself — a DNS leak; the SOCKS
      login in Java is global; Basic for tunnels is off in Java). A check before every login:
      no proxy — no login, the bot never connects directly. `vault set-proxy`, `orbit proxy-check`, the proxy and
      the external IP in the account header. Other bots have no public description of this (in one config there are only
      `respectProxyData`, `showProxyInfo`); another has no proxy per account (`USE_PROXY` is a local helper for win7).
      The proxy check is a TLS handshake with www.darkorbit.com (certificate and name): an open tunnel proves
      nothing. A probe on 2026-11-10 of ~900 free proxies: 47 replaced the certificate (MITM), ~10 more
      accepted any CONNECT and stayed silent; only a few passed through (10–20 s delay, the game's policy server answers).
      *Checked live (2026-11-10 21:56):* `game-check --account …` through a free SOCKS5 —
      the proxy check, a password login (the old dosid had expired), map 2-6, 2 min online, 942 packets, no
      errors; no secrets in the log. Free proxies live minutes: of ~900 only a few pass through.
      Risk: the game stream is not encrypted — the proxy owner sees the sessionID; an own/paid proxy is needed.
      *Two accounts at once (2026-11-11):* one through SOCKS5, the other through HTTP, each
      with its own external IP (`proxy-check` of both in one process), both 3 min in the game, no errors; the
      second one's free HTTP proxy dropped the connection after 2.5 min — the bot reconnected through it in 5 s.
      *Audit of every network call (2026-12-11):* the site (every `HttpSession` is made with the account's
      `route.httpProxy()`), the game socket and its policy request (`route.connector()`), the proxy check and the
      official client of «Play by hand» (Chromium with `--proxy-server` to the relay, the relay out by the account's
      connector) all go through the account's proxy; the selector holds the one relay and no DIRECT, so nothing falls
      back to a direct connection. Two gaps found and closed: the map pictures used one proxy for the whole program
      (the first proxied account's; a picture asked before it, or by an account without a proxy started first, went
      directly) — now each account's map downloads by that account's own way (`WorldFeed.way()`: its proxy, or directly
      for an account without one), the config's zones window by a started account's way (a proxied one first), and with
      no way known only what is on disk is shown (the observe/replay modes download nothing); «Play by hand» looked the
      game host up in the local DNS — now the host name goes to the relay and the proxy resolves it. Not through the
      account's proxy on purpose: the bot's own updates (the release server) and the client download (its release
      page) — no game server and no account in them.
- [~] 3.3 Secret vault: local encryption of passwords/sessions, masking in logs.
      A vault may go without a master password (chosen setting for now): it is then encrypted with a fixed internal
      key, opens without asking (the window, the CLI tools, `ORBIT_MASTER_PASSWORD` not needed) and stays readable to
      anybody with access to the program's folder. The password is set, changed or removed in the manager's «Master
      password…» window or by `vault password [--none]`, and a new vault is created without one by leaving both fields
      of the new-vault window empty; the file format is the same either way, so a password can be
      given back at any time. A running program keeps its key in memory and writes every new dosid with it, so the
      password of a vault in use is changed only in that program or while it is stopped.
- [~] 3.4 `net`: connection, handshake, entering a map, keep-alive, reconnection with pauses.
- [~] 3.5 `humanize` (base): the sequence and timing of login packets as the client's — checked against a recording.
- [~] 3.6 `world`: hero, ships, NPCs, boxes, ore, portals, stations, pet, group, map, zones.
      *Done:* ships/NPCs/pets with movement, the hero (checked against the client: median 7 units), boxes, ore,
      portals, stations, zones, items and ammo, the hold, configuration, keys, «target is taken».
      *Checked on recordings:* damage to the hero (39 hits, a death). The cooldown units are ms (by the client's code).
      *Checked live (sessions of 2026-11-09):* the group (2 members, 51 updates), cooldown (ms, 15 cases).
- [~] 3.7 Map data (sizes, portals, obstacles, radiation) — from the client / a reference bot as facts.
      *Done:* sizes and types of 243 maps from the client, the portal graph of 108 maps (from a reference bot), checked
      against recordings, zone geometry. *Not checked:* radiation beyond the map border, forbidden zones (not in
      recordings); GG gates.
- [~] 3.8 `gui` (basic): FlatLaf, minimap, log. Headless mode.
      *Done:* the `app` module — modes bot (with a window and `--headless`), observe (a window from the official client's
      traffic through the sniffer), replay and render (a recording's minimap to PNG).
      *Done when:* the bot is online > 1 hour without breaks; the minimap matches the game (compared with a screenshot).
      *Done 2026-11-11 (connection, finished):* «the world froze» — the server is silent about the world after a request
      to fly → reconnect; site maintenance — retries after 1, 2, 4, 8, then 10 min without a password; a 5xx site answer
      (a 503 from nginx) is a temporary unavailability, not a failed session; a site login retry no sooner than after
      1 min (a Wi-Fi restart); no `maps.php` for a map — a retry soon. *Checked live:* a 503 during a Wi-Fi restart (the bot
      logged in itself).
      *Done 2026-11-16:* after a power cut the server closed the new connection one second after login, and that was the
      fourth failure in a row — a 60 s pause. Now an attempt that reached the game starts the pauses anew; closed
      less than a minute after login — 15 s and a new site login; a drop by silence (30 s) after a long play —
      as before, 5 s without the site.

**Not done in stage 3 (as of 2026-11-09, to come back to).** A password login after the cookie fix was
confirmed live on 2026-11-09 22:14 (the captcha was gone by then).
- The stage criterion «the bot is online > 1 hour without breaks» is not checked: the bot itself held the connection no
  longer than a minute. A run of `orbit bot --account … --headless` ≥ 1 h is needed, with no playing on the account
  meanwhile (a second login knocks out the first). The minimap was compared with a screenshot (the observation session
  of 2026-11-09).
- 3.2 A proxy per account is done and checked live (login and play through SOCKS5 and HTTP, two accounts at once); the
  proxy is set and checked in the accounts window. A long run through a proxy was not done (free ones drop
  the connection after minutes — a paid one is needed).
- 3.7 Radiation beyond the map border and forbidden zones are not checked (they were not in recordings); the portal
  graph does not include GG gates and event portals.
- The client's cold start is compared on only 4 recordings — the ranges of pauses are wide; refine with new recordings.

## Stage 4. Movement and actions

- [~] 4.1 `nav`: flying to a point, speed/time as the client's, no «teleports».
      *Done:* `Navigator` — a long flight by one click on the minimap (the point on the minimap pixel grid:
      10 × scale × the map's scale — all 178 long flights in recordings), a short one — a click with
      spread, the position in the request = the model's prediction. Checked live 2026-11-09: 3-6, 22/22 → 40/40,
      one click, no server corrections.
      *Done 2026-11-11 (finished):* a new target is clicked at once without finishing the old flight («Exit at a portal»
      drops the current flight); to a far target — in the flight config, the fight one only on the approach (≤ radius +
      1500); the server's position correction is written to the log.
      *Done 2026-11-16:* the ship's speed changed in flight (a configuration switch) — a click to the target once more.
      After «Configuration 2» the server left the ship standing while the bot counted it as flying: «arrived» at a spawn
      ~4 000 before it, the locator showed a cube «856 from us, no cube», the bot flew away (the server's correction came
      a minute later).
- [~] 4.2 Pathfinding around obstacles and radiation; tests on maps.
      *Done:* `PathFinder` — a visibility graph + A* around NO_ACCESS/FACTION_NO_ACCESS zones (as the client does,
      + a margin), radiation and damage; inverted zones; a target in a zone → the nearest free point. The navigator
      flies by points and clicks the next corner ahead. *Not checked live:* the maps in recordings have no forbidden
      zones — a map with them is needed (gates, pirate maps).
      *Done 2026-11-11 (finished):* avoiding enemy bases — battle stations, headquarters and turrets of other
      factions («General → Avoid enemy bases at [500]», config — schema 2), a base does not interfere if the target is
      inside it; a ship inside a mine zone first leaves it.
- [~] 4.3 The map graph and portal transitions; route tests.
      *Done:* `Router` (the shortest path over the portal graph with distances inside maps, portals of another
      faction are skipped), `Traveler` (fly to the portal, wait for the server's jump offer,
      press after 0.2–1 s within 450, wait for the transition ~3.3 s, look around 0.8–2.5 s and fly on) —
      from 10 jumps in recordings. A test on a server imitation: 3-1 → 3-2 → 3-4. *Checked live 2026-11-09:*
      3-1 → 3-2 → 3-3 → 3-2 → 3-1 (the station), 4 jumps at the first try, transitions between servers.
      *Done 2026-11-11 (finished):* the jump CPU as the client's (5b.1); routes without Blacklight below level 24.
      *Done 2026-12-10:* a portal not offered — in the jump range 15 s without the server's offer (it offers on the
      way into the range only, so a ship already standing on the portal after a relogin gets none; live play: over an
      hour on 2-8's portal to 2-7, the travel waiting in silence): out of the range (450 + 700, kept inside the map,
      towards the middle from a corner) and in again, every 15 s while it is not offered; never a press without the offer:
      when the server holds the ship at another spot than the bot, a blind press jumps through the portal there (live
      play the same day: 2-3's portal to 2-4 pressed blind, the ship taken back to 2-2, round and round). Log lines
      "Portal to X not offered for 15 s — out of its range and back in", then "… still not offered after N times out and
      in — the server does not seem to have the ship where the bot does" (`Traveler.OFFER_WAIT_MS`,
      `TravelerTest.aPortalNotOfferedAfterAReloginIsEnteredAgain`, `…aPortalNeverOfferedIsNeverPressedBlind`). Every
      account and config travels so; before, the travel waited for the offer without end, in silence.
      *Done 2026-12-10:* a portal never offered brings a new login. Live, on one game server, after a portal jump on the
      same server: the bot flew across the map, the server kept the ship at the arrival point (no position corrections
      in the log, no portal offers), a jump pressed elsewhere took it back through the arrival portal. After 3 times out
      and in with no offer (about 1.5 min — a common approach refreshes the game after 90 s of a portal that does not
      jump) the travel asks the runner's login again ("Portal to X not offered after 3 times out and in — the server
      does not have the ship where the bot does: logging in again"), waits 20 s and goes on; a login places the ship
      anew (`Traveler.RELOG_STEP_OUTS`, `TravelerTest.aPortalNeverOfferedBringsANewLogin`). Only this path changes:
      a portal that is offered, and every other place of the bot, work as before. Why the server drops the ship after
      such a jump is not known; the login is the cure, as for a real client.
- [~] 4.4 `actions`: target choice, attack, switching ammo/rockets, abilities, switching configuration,
      formations, collecting boxes/ore, repair, jump, pet.
      *Done:* `Actions` — all actions as the client's, with its hidden corrections in requests (laser attack:
      x+1 if (x+y)%3=0; rocket: y+1; target choice: targetY −= sum%8 with the screen coordinates of the target and
      the mouse; box collection: posY+1 if (boxY+posX+posY)%3=0 — hold in all 90 recorded requests);
      items (ammo, rockets, CPUs, abilities, formations, pet modes) — `MenuActionRequest` from the
      slot bar or from the menu; configuration `S|CFG`; the pet; repair by the robot. `Hunter` — kill an NPC
      (choice → the ammo key after 0.8–1.5 s, as in recordings), collect a box, fly around the map if no targets
      are seen; repair by the robot before a flight at hull < 70 %; exit through the «logout» button.
      *Checked live 2026-11-09:* 3-1 → (3-2, 3-4, 4-3, 4-4, 3-5) → 3-6, a -=[ Kristallin ]=- killed, a box
      collected, a return to the portal 3-6 20/20, a normal exit (the server ended the session after 19 s).
      *Done 2026-11-11 (finished):* formations — the server's answer `DroneFormationChangeCommand` (not a repeat every
      3 s), one already set is not asked for, wait for the «ready» of cooldown group 47 (the server holds the change for up
      to a minute and longer; without «ready» — an attempt after 180 s), without an answer — ever rarer (8, 16, 32 s, then a
      minute) with one warning; the rocket launcher — its own rocket type (general and per NPC, the «Rocket launcher»
      column), with the RLLB-X CPU the server fires itself, without a CPU — a salvo at full charge («Salvo itself»; a
      manual press was not recorded — to check); a target without damage is dropped, without the needed ammo — any laser
      ammo; «no ammo» is not written until the game has sent the item panel.
      Ammo switching (2026-11-20, as a common approach of NPC attackers): one press per every change of the needed ammo.
      The game switches not at once but after the shot already underway (the RSB-75 cooldown is 3 s). A repeat only if
      after 5 s there is neither a choice in the game nor a use of that ammo; after three such presses — «The game does
      not switch ammo…» and a minute on what is selected. Before, the second press came after 1.5 s, and with the
      RSB-75 ↔ A-BL alternation a false warning appeared in almost every fight on all accounts (A-BL did fire, there was
      less of it).
      RSB-75 only when the ship already shoots at the target (2026-11-20): pressed when choosing a far target, it did not
      start the attack, and the ship did not shoot for 6–12 s (a profile at 1 000–1 900); the fight is started with
      ordinary ammo, RSB follows.
- [~] 4.5 Death and respawn handling.
      *Done:* the death screen in the model (who killed, repair options, price, waiting), the DEAD state instead of an
      endless «Connecting», repair as the client's (`KillScreenRepairRequest` with a login retry),
      after repair — «In game». *Checked live 2026-11-09:* login «dead», a free repair, a respawn
      on 3-1. *Open:* where the client gets the faction from on a login «dead» (it is not in the packets) — the bot takes
      it from the game or from `--faction` (the server accepted 3); store it in the vault.
      *Done when:* a manual scenario — a flight through 2+ maps, killing an NPC, collecting a box, repair.
      *Done 2026-11-11:* a login with an already destroyed ship — the server answers `ShipIsDestroyed` and the death
      screen; the bot, like the client, stays on the same connection and takes the available repair (before, it
      reconnected in circles with new site logins). The limit of paid respawns in a row (see 5.8).

**Postponed, to check live (stage 4):**
- 4.2 Avoiding forbidden zones, radiation and damage zones: checked only by tests — the maps in recordings have no
  such zones. Check on a map with them (GG gates, pirate maps 5-x): the route around the zone, the ship does not
  press against the border, the server does not correct the position.

## Stage 5. MVP modules

Decisions (2026-11-09): no configs of another bot were set up — import is not needed; the schedule
is needed at once; besides the MVP the first version includes the modules of stage 5b. Order: 5.0 → GENERAL + SAFETY → KILL →
COLLECTOR → PET → the rest of the MVP → 5b.
2026-11-10: the first working scenario is cubes — 5.1 (start by config and schedule) → GENERAL and
SAFETY to the extent cubes need → KILL for cubes → 5b.1 CUBIKON; the rest of the MVP and 5b come after.

- [ ] 5.0 Configs and profiles (the base of all modules, done first):
      - the account (login, password, dosid, proxy — in the vault) is separate from the config (what the bot does);
      - the config is a named JSON `local/configs/<name>.json`, sections per module as in a reference bot
        (the chosen module, GENERAL, KILL, COLLECTOR, PET, ZONES, SAFETY, BOOSTERS, gates…), a schema version
        number and migrations;
      - one config for several accounts, an account chooses its config; switching on the fly (the module
        stops and a new one starts without leaving the game); without a window — `--config <name>`;
      - the window: a list of configs (create, copy, rename, delete), forms per section, an NPC list
        with priorities, a zone editor on the minimap;
      - a config check before a start (no ammo, an unreachable map, etc.) with a clear error;
      - the schedule (like a reference bot's time table): which config at what time, breaks;
      - import of the profiles of a common bot format (`configs/*.json` of a GE5 build): the NPC table
        (radius, priority, hit or not, flags, maps), boxes, PREFERRED/AVOIDED zones, SAFETY by maps,
        attack/roam/flee configurations/formations, repair thresholds, the pet, module settings (gates,
        kamikaze, building, cubes, healing). The config schema is built so these profiles
        fit without loss; unknown keys are kept and shown in the import report.
      *Done:* the `config` module — schema v1 with migrations, `local/configs`, the check before a start,
      account → config and schedule (`local/accounts.json`, windows across midnight, a shift by days), import
      of profiles (all 15 profiles import; VoT has no module yet), the `configs` CLI.
      The config list has only files with a valid name: macOS service files `._name.json` (left after copying from macOS)
      are not shown — such a file could not be opened and the config window crashed (2026-11-28, a Linux server).
      The config window (`orbit configs`, modeled on a reference bot): a list of configs, tabs «General», «Attack»
      (the NPC table), «Collect», «Pet», «Safety», «Zones» (an editor on the map), «Cubes», «Gates» (JSON for now), the
      check; the «Accounts and schedule» page.
      The module choice in the header (2026-12-05, as in other bots): on a click — a panel with search
      and modules by category in two columns (`config.ModuleBox`): «Main» (kill and collect, NPC kill, box collection,
      palladium), «Tasks» (quests), «Gates» (GG, LoW), «Events and bosses» (cubikons, behemoth, mimesis);
      «Not supported» — only in an imported config where it is already chosen. Search is by the module's name and key,
      Enter takes the first found, Esc closes; an empty column takes no room during search.
      *Left:* `--config` and the schedule in the bot together with the module lifecycle (5.1), switching on the
      fly, «add the NPCs the bot has seen», binding the slot keys of an imported profile to items.
- [ ] 5.1 The module plugin interface, the lifecycle, the module's config.
- [ ] 5.2 GENERAL (the work map, attack/roam/flee configurations/formations, HP thresholds, deaths, breaks).
- [ ] 5.3 KILL — NPCs by a list with priorities.
- [ ] 5.4 COLLECTOR — boxes.
- [x] 5.5 PET. *Done 2026-11-11 (from a client recording):* release 2–5 s after login, death and a jump
      (`PetRequest 0`), a repeat after 15 s; the mode from the config (`PetGearActivationRequest`), for enemy search —
      the target number; the server names the mode with a delay of 12–32 s, so without an answer it does not repeat, only
      when the server itself changed the mode (Guard after a combo repair); a combo repair of the ship at HP below the
      threshold if the ship has not been shot at for ~11 s (the server refused at 0.2–8 s, repaired at 13.5 s), no more
      than once in 20 s, then the own mode back; repair of a destroyed pet (`PetRequest 4`, the price in the log, can be
      turned off in the config); no pet/fuel/mode — one log line. *Checked live:* release, locator,
      combo repair, a re-release after death, repair (350). The kamikaze is 5b.7, the locator is below.
      *Done 2026-11-11 — the locator (Enemy Locator):* the target is any NPC of the game by the name from the client's
      table (`game.xml` in main.swf + `InGameCatalog`, 244 NPCs, `scripts/update-npcs.sh`; 13 = Cubikon), a choice window
      with search and a map filter; the locator points (`PetGearLocatorUpdate`) — a ring on the minimap and a line in the
      pet card; the cube module flies to a cube found by the locator, before the spots (a point not older than
      10 s; an empty one — do not touch for 30 s; a point at a map corner = «nothing»). *Checked live:* two cubes found
      by the locator; a flight to the map corner fixed (check that it does not repeat).
      The «kill and collect» module (invokes, 2026-11-20): a place where the locator showed an already killed NPC and it
      is empty is not touched for 60 s — but as soon as that NPC appears again in the map's list (a new one), the mark is
      removed: a new invoke was left at the old place without us, others killed it. In the log every locator point and the
      decision on it («flying, N from us» or «not flying: a fight with …, picking up …, it was already empty there …») —
      once per point and reason.
- [~] 5.6 ZONES — preferred and forbidden zones (an editor on the minimap).
      *Done 2026-11-11:* the zone editor as in a common bot — a frame by cells: equal cells are toggled,
      mixed ones are painted by LMB, erased by RMB, the wheel toggles each; a click is one cell; highlighting of the
      cell under the mouse; «Clear»; the zone map is always whole in any window.
      *Not done:* the bot itself does NOT use the config's zones yet (it avoids only the game's zones: radiation,
      forbidden areas) — they must be taken into account in flying around, target choice and collecting.
- [x] 5.7 BOOSTERS. *Done 2026-11-10:* boosters are seen in the window, chosen ones are bought again when they run out.
  *2026-12-01:* a bought booster that the game then does not show as its own with a time is not bought again for 10 h
  (how long it works), the journal once says «Booster X bought, but the game does not show it as its own with a time (…)
  — not buying a new one for 10 h» with what the game shows instead. The case: on 30.11 an account bought DMG-B02 12
  times (10 000 uridium each, every 10 min, «left 0:00:00»). A booster the game showed is bought again when it ends, as
  before. That account's spending on 30.11 (350 793 uridium): boosters 190 000 (DMG-B02 ×12 — 120 000; on switching to
  «Galaxy Gates Trinity» at 00:00 server time — EP-B01/B02, HON-B01/B02, DMG-H01 at 10 000 each, all such accounts have
  6–9 boosters), Seprom BL craft ×9 — 90 000, A-BL ×5 — 50 000, repair at a portal 57 × 200 — 11 400.
  *The cause (found 2026-12-01):* the bot kept boosters one per name, and the group's shared booster (shared, without a
  time, on this account DMG-B02 ×1) overwrote its own DMG-B02 with a time; the bot saw «0:00:00» and bought again (on 1.12
  9 more times until 02:17, when the 10 h worked). Now boosters are stored by name and kind: a shared one neither
  overwrites nor removes the own one, and of several under one name the own one with a time is seen.
  *2026-12-07:* one damage booster piled up some 90 hours on an account. Two holes: the 10 h hold after a purchase lived
  only in memory, so every restart (many on a day of deploys) bought the booster again; and a booster the game lists
  without a time (as shared, with a count) counted as «run out». Now the purchase times are kept in
  `<data dir>/buy-boosters.json` (hero id and code, dropped after 10 h) and read at the session's start, and a booster the
  game lists without a time is taken as on while it is listed — bought again only once the game drops it; the journal
  says «Booster X is on as «shared» (the game shows no time) — not buying while it is listed» once.
- [~] 5.8 `safety`: fleeing by HP/enemies, repair, death rules, pauses, schedule, a full hold.
      *Done 2026-11-11:* the limit of paid respawns in a row («Safety → Death»: at a portal/in place no
      more than N times in a row, «in a row» — killed within M min after a respawn; then once at the base, the count
      starts anew; on exit from the game (a stop during death) — a repair by config too, including a paid one at a
      portal: by a chosen setting (2026-11-13);
      by default 2 and 3 min, stored between runs; the config — schema 3); «Exit at a portal» does not wait for repair
      and does not jump into a portal — straight to the portal and exit, healing on the way stays; after a respawn on an
      exit without a pause. *Checked live:* an exit at a portal at once (2 times).
      - [x] A full hold («Collect → Full hold», 2026-11-11): nothing / stop collecting cargo (FROM_SHIP boxes,
        ore_*, resource ores — bonus and booty boxes are still collected) / sell at the nearest own base (x-1
        or x-8: to the refiner, type 50/51/52, `TradeRequest` → prices → `TradeSellOreRequest` per ore,
        then back to work) / sell through the pet's trade module (mode 8, work is not interrupted);
        which ores to sell (by default promerium, endurium, terbium, prometid, duranium); the free space
        threshold. Free space = capacity − ore except xenomit (matches the server on two recordings:
        −11 175 and 1 181). Nothing to sell — it flies nowhere, just does not take cargo; trade did not open —
        a retry in 10 min. *Compared with a recording (2026-11-11, both sales by hand under the sniffer):*
        at base 2-8 the refiner is type 51 at 9736/1236, trade opened from about 500; `TradeRequest` → `OreTradeInfoCommand`
        (prices of promerium, endurium, terbium, prometid, duranium, promerium, seprom, osmium; palladium is an exchange);
        through the pet `TradeRequest` is not needed — mode 8 brings the prices at once (30 % higher) and the window; then
        `TradeSellOreRequest` for each ore whole and `TWC`. The bot was fixed accordingly (before, it waited for
        `TradeReplyCommand`). Before `TradeRequest` the client waits for the refiner's `MapAssetActionAvailableCommand`
        (~500) and clicks it (`MapAssetActivationRequest`) — without the click the server does not open trade (checked
        live).
        *Checked live 2026-11-11:* through the pet — 5 sales (2 times the server did not answer the mode, the cause is
        unknown; now the mode is asked again); at base 2-8 — 2 sales of 1 597 units and a return to 2-6. A box from a cube
        at a full hold is not waited for (the ore from a cube goes into the hold at once, the rest as a FROM_SHIP box).
        *To check live (later):*
        - [ ] the pet's trade module did not answer (2 times of 5, the cause is unknown): the log says «The trade module
          did not answer — asking again», and after the repeat the sale goes through; if not — capture the moment of the
          failure with the sniffer;
        - [x] a FROM_SHIP box from a cube at a full hold: do not wait (chosen setting 2026-11-12) — after a cube's death
          only a short 4 s while the box drops, then on, even if the pet is selling; no room — the box stays.
- [x] 5.4a The box catalog (`BoxCatalog`, a list chosen 2026-11-12): type (the common bot's name) → the display name,
      group, wait (palladium `ore_8` 750 ms, pirate and booty boxes 5 500 ms), collected or not. In the «Collect» tab
      «Add» is a choice from the catalog (or an own type), the wait is filled in, the table shows the name; the journal
      and session totals are in English. `mine_3` and `firework` are seen among resources but are not boxes — never
      collected, even with a check mark. We do not know what they give: `UBA_EXPO_BOX`, `HELIX_BOX`.
- [x] 5.4b Chests for keys as in a common bot (2026-11-20).
      *As that bot does it.* The bot's core does not look at keys: a chest is an ordinary box from the «Collect» table
      (collect, wait, priority), the collector flies up, presses and waits the box's wait. The box name in that bot is
      the first id of the client's picture (`Box.update`): the client draws several server types with one picture
      (the collectables XML in `main.swf`, `box_SOLAR_CLASH,box_MINDFIRE_BEHEMOTH_BOX_2,…`), so the behemoth and invoke
      boxes there are `SOLAR_CLASH`, the Mimesis boxes `MIMESIS_AI_*` — `TREASURE`, `FROM_SPACEBALL` — `FROM_SHIP`, etc.
      Chests have their own picture, the names equal the server's. Keys are considered only by a plugin of that bot: once
      per `checkInterval` (30 s) for every marked key (`bootyKeysToMonitor`) it sets its chest «collect» = keys above zero
      — and turns on and off whatever stands in the table. Its key → chest mapping: green → `PIRATE_BOOTY_GOLD`
      (the yellow chest), blue/red/silver → `PIRATE_BOOTY_BLUE/RED/SILVER`, «Apocalypse» → `MASQUE_BOOTY_BOX`,
      Prometheus, the obsidian microchip → `BLACK_BOOTY_BOX`, prosperity, astral, astral-prime, empyrean, Perseus,
      «Lucent», the BL cipher → `UNSTABLE_BLACKLIGHT_CACHE`, the BL decoder → `BLACKLIGHT-CRYPT`. The green
      `PIRATE_BOOTY` and the echo chests are not in this list.
      *A profile with yellow chests* (all copies are equal): the Solace follows the leader (a follow module, map 15,
      a collector with a radius of 2 000 and in a fight), `PIRATE_BOOTY_GOLD` collect, 5 500 ms,
      priority 0; `EMPYRIAN_BOOTY_BOX` 2 500 ms; `TREASURE` −500, `COSMIC_CACHE` −100. The key-watching plugin there is
      off (the key list is empty) — a chest is taken by the table, without keys the bot just clicks in vain. Other
      profiles: `PIRATE_BOOTY` 5 500, Prometheus/empyrean/«Lucent» 5 000 (LoW), obsidian 5 000.
      *Ours:* `BoxCatalog` has all the client's chests (the group «Chests (keys)», waits from these profiles) and all the
      groups of the client's pictures (`darkBotName`: the rule of that bot's name acts on the types of its group, a type's
      own rule is more important); `collect.bootyKeys` is the same `bootyKeysToMonitor` (keys by that bot's names): by the
      key counters from the server (`0|A|BK|n`) a chest is taken while there is a key and not taken when there is none
      (without a table row — with the wait from the catalog); the counter is looked at at once, without 30 s. The
      «Collect» tab → «Chests by keys», the import takes the list if the function is on in the profile. Empty by
      default — as in that bot, the table decides.
      *Reserve and spending limit* (our addition, `collect.keyLimits`: `{"GREEN": {"keep": 75, "spend": 20}}`): a chest
      is not taken while keys are not more than the reserve, and when as much as allowed was spent in the session (0 — no
      limit); spent is every decrease of the key counter from the server, bought keys do not decrease spending.
      *The yellow chest campaign (2026-11-20, on request):* the configs «Gold Chests <server>»
      (a folder per server) — the «Collect» module on 3-6, only `PIRATE_BOOTY_GOLD` by green keys, no NPCs and other
      boxes, purchases off; the ship, formations and safety from «Mimesis <server> new_user». Default is untouched.
- [x] 5.4c The launch ship (2026-11-20, on request): in the account window «Launch» → «Launch on»
      (`accounts.json` `startShipId`). At the start of an account's work, as soon as the active ship is known from the
      site, the bot, if it is another one, exits where it stands, makes the chosen ship active on the site and logs in
      again. The check is at the start of every session (start, relogin, after a break), except the session right after a
      ship change (palladium, Skylab): there the ship of that change stays; a choice made while the account works applies
      from the next session. In palladium with two ships the collecting ship is the main one (a chosen setting), the
      launch ship is not used there. «Not chosen» — the bot flies on the active ship, as before.
- [x] 5.9 STATS_TABLE: experience, honor, uridium, credits, kills, deaths (total and per hour).
      *Done 2026-11-10:* in the window and the session totals — per hour and for cubes, kills, boxes, loot.
- [~] 5.10 `manager`: up to 5 accounts, JSON profiles, separate logs.
      *Done (2026-11-11):* the accounts window (`orbit` without parameters): the master password in a window (creating
      the vault, «New vault…» on a forgotten password — the old file is renamed), the list of
      accounts (login, server, proxy, config, schedule, state, session, credits/uridium),
      add/edit/delete, «Check proxy», start and stop of each and all without restarting
      the program. An account tab appears on the first start and stays (the journal is not lost), «All».
      *Checked live:* an account was started, worked on CUBIKON, on «Stop» exited at a portal, started
      again and stopped again — no errors, no secrets in the journals. The window itself was not opened live
      (screenless snapshots and tests).
- [~] 5.11 GUI: module settings, start/stop, statistics, logs per account.
      *Done:* start/stop, state and session totals in the account list; module settings — the config
      window; the journal — in the account tab.
      *Done 2026-11-11:* account tabs are closable (×); a stop «at a portal» or «at once», not in game —
      at once; a tab's journal is only its own account's; site maintenance is recognized (a retry in 1–10 min, without a
      password); the window texts are shortened; the config window fits any screen (captions above fields,
      columns on a wide one, the tab scrolls as a whole only in a small window, the zone map is always whole).
      *Done 2026-11-16 (the map):* the map background by choice («Blocks» → «Map background», `ui.properties`
      `map.background`): the game's picture, dark, or an even blue-gray with a grid, as in a common bot. The map name is
      large and translucent in the center, under it the session time. Above the bottom strip (the strip itself does not
      change): on the right the target (name, what and how far, hull and shield; the «Target» card is no longer put on
      the map), on the left «per hour» (uridium/h, credits/h, deaths, hold). In gates at the top center a plate: the gate,
      wave N / total, lives, «⏱ wave in N s» from the server's countdown. Under it the game feed (`World.gameNotes`: the
      rewards `LM|ST` and the text `A|STD` as in the client: «You received 100 uridium», «500 uridium spent»): the last 4,
      a new one at once, old ones fade after 4 s over 1.5 s.
      Ore into the hold (palladium and others) is also a feed line, «You received palladium: 3» (2026-12-02, a map change
      by consent): the game sends no line for picking up ore, so the line comes from the growth of ore in the hold
      (`AttributeOreCountUpdateCommand`); the first list after login or a ship change and a decrease (a sale) give no
      lines.
      Statistics (credits/h … invisibility) on the «All» cards (2026-12-02, a map change by consent): before, the block
      was drawn only on a map from 260 points high — in groups the cards are bigger and it was seen, on «All» with 11
      accounts it was not; now from 150 points, on a small map a smaller font and rows, short of room without the last
      groups of rows, under the state line; the booster frames are still from 260. The game feed on cards is under the
      state line (it was over it) and to the right of the statistics block.
      The cards on the map (`Hud` with `onMap`) are their own, short: translucent, without a frame, only a colored line
      and a title; «State» and «Target» are not put on the map (the bottom strip and the target strip show them); the
      ship is one column «caption — value» without bars; attackers — all, a row each: name ×N, hull and shield in
      percent; session totals — loot, cubes or NPCs, deaths, spent; 3 quests. The columns end above «per hour» and the
      target strip; on a map below 700 px small card sizes; a card that does not fit — its mini view in 1–3 rows
      (`Hud.mini`: ship — credits, uridium, hold; totals; the first 3 boosters and attackers; enrichment; the Skylab
      transport), if that does not fit either — the title «NAME ▸». «Pet not released» is not put on the map. At the side
      the cards are full, as they were. The card column beside the map is no narrower than 340 and up to 480 (it was
      270–440: in a big window the cards were too narrow, 2026-11-27).
      Block places («Side», «On map», «Side and map», «Hide») are more important: the target strip is the «Target» on the
      map («Side»/«Hide» remove it); «State» and an unreleased pet on the map only if placed there on purpose (in «map
      only» they do not move there themselves); a place change lays out the side column at once (holding places is only
      for changing data).
      Captions: the target, a fight and the 3 nearest players, the others on hover; a caption looks for free space and
      does not overlap.
      *Done 2026-11-16 (window look):* cards in the classic style (`Hud`): straight corners, a background half a tone
      lighter than the window, a clear border, the card's color as a thin line on top; section headings in small gray
      capitals with a line under them and an indent (`heading`), cards with a name (ship, target, pet) — the name;
      captions gray, values white monospaced (`value`) — numbers in columns; rows 19 px; a muted palette, buttons and
      fields rounded 6.
      The card column does not jump (`SidePanel`): a card grows at once and gives the room back only if smaller for 10 s in
      a row; a vanished card keeps the room empty for 10 s; the column is pinned to a card until the width changes.
      A column width change (the panel shown again — «Show all», the window rebuilt on a language change) resets the held
      heights (2026-12-05): a height measured in a narrow column during the instant of rebuilding was held for 10 s —
      big gaps between cards.
      The «map / journal» divider (`Splits`): a double click collapses and restores the journal, the position is
      remembered. Instead of small arrows on the divider (2026-12-04, a chosen setting) — a full-width strip above the
      journal: «▾ Journal … ⚠ N  [Collapse]»; a collapsed journal leaves it at the bottom: «▴ Journal · time and the last
      line · ⚠ N [Expand]»; a click anywhere on the strip collapses or expands (`Splits.Bar`, updated once a second,
      only while the strip is visible); a collapsed journal stays collapsed when the «All» tab or a group's is rebuilt
      (after opening and closing an account tab; before: the journal opened again, 2026-11-27; 2026-11-28 once more: a tab
      rebuilt in an already open window becomes visible before it gets a size, and collapsing was not applied — now it is
      also applied on the first size).
      The journal (account tabs, «All» and groups) is collapsed at every program start (2026-11-27, a chosen setting):
      open it — by the «Journal» strip or a double click on the divider, it opens to the earlier size and stays open until
      the program ends. The journal: «↑ Prev · problems: N · Next ↓» (⌥↑/⌥↓), scrolled up — the
      «↓ New: N» button to the latest (⌘↓). Scroll bars 12 px, a visible thumb. «Additional settings» in
      «Enrichment» is a collapsible heading ▸/▾ (`Form.disclosure`).
      *Done 2026-11-16:* spending — every drop of the uridium or credit balance (`World.balance`: purchases, paid repair,
      lives and spins of gates, the quick transport of Skylab, CPUs…) in `Rewards.spentUridium/spentCredits`; seen in the
      «Session totals», the session total in the journal, the hourly summary («spent …») and the day's total
      (`today-<account>.json`).
      *Done 2026-11-16:* the «Reset statistics» button in the account header: «per session» (loot, cubes, NPCs, deaths,
      repairs, time) in the card, the account list and the session total counts from this moment — `WorldFeed` keeps the
      base (`Rewards.minus`, `Stats.since`); the bot's counters, the hourly summary and the day's total do not change. A new
      session also starts loot from zero (before, the world's rewards went through all sessions of one program run).
      *Done 2026-11-16 (the journal in plain words):* the «Journal» tab — its own lines (`orbit.app.log.Friendly`),
      «All» and «Problems» and the `logs/` files — the full log as it was. An event is one line; icons ▶ start, ■ stop
      (with the reason, time and total: uridium, credits, cubes or NPCs, palladium, deaths), ✖ death (who killed + the
      repair in the same line), ⚠ a problem, ✔ solved (connection — a pair «No connection» / «restored (without connection
      N min)», a planned relogin is not seen). Loot — each separately: «Cube killed: …», «Sibelonit killed: …» (the name
      from «Target:»/the fight total), else «Loot: …»; uridium, credits, experience, honor first; 1.6 mln, 614 thousand.
      Ammo and ore from boxes — «Box: …», each box in its own line, also when picked up right after a kill (2026-12-04: an
      invoke's box 8 s after an Impulse was recorded as «Impulse II killed: …»; loot without experience, credits, uridium
      and honor is always a box); loot is not folded either in the journal or in «All» (a chosen setting 2026-11-20: a sum
      ×N hid what and when came); spending — «Spent: N uridium» with the sum. Ships by the name from the account's
      hangars, quests without numbers. Not shown: formations, configurations, hangar and server numbers, reconnection
      attempts, position corrections. Checked on the logs of cubes, ABG and palladium.
      Gates: «parts 29 of 34» (one line, the number changes in place), «assembled and set», «Entered Gate α (lives 5)»,
      the server's countdown `A|STD| -=- 15 -=-` — one line «⏱ wave in N s» → «the wave went» (its own per stage),
      «Wave N» — «wave 8 of 40» (one per entry; the server sends it once per stage), «lives left N», «buying a life»,
      «✔ completed in N min», «Left Gate α (lives N) — will return». The server's text `A|STD` is written by `World`
      («Server: «…»»). Exit from the game: the server sends no countdown (the client runs it) — the line «⏱ Exit from the
      game … N s» counts the seconds itself (the window draws it once a second) and becomes «Left the game in N s».
      *Done 2026-11-16:* «Exit at a portal» (the button) — a fight is dropped at once, the ship flies to the exit (before,
      it waited for the end of the fight: at a Protegit cube they shoot all the time, the bot finished three more cubes and
      did not manage to exit in 2 min); in gates — as before, the stage is played out to the home portal. By the schedule
      («time is up») and by the file `local/stop-<account>` — still first the end of the fight (up to 5 min). The account's
      ships (Skylab, the palladium pair) from `accounts.json` are picked up on the fly, without a restart (once a second by
      the file's time). On a ship change the journal says «Ship change — the session continues»; «Session total» only at
      the end of the session.
      *Done 2026-11-11 (beyond the plan, finished):*
      - [x] The map in the account tab obeys the mouse: LMB — fly there (the module waits 5 s after arriving), RMB at a
        portal — «Jump to …», «Fly here», «Pause the bot»; a tooltip on hovering ships and portals.
      - [x] The «Pause / Resume» button in the tab: the module waits, the ship stops at once and flies only
        on clicks. *Checked live.*
      - [x] The NPC table on «Attack» takes all the free height; flags are checkboxes from a list with explanations
        (unimplemented ones — «does not work yet»); «Add» — all NPCs of the game with search and a map filter; the bot
        also knows an NPC by the name without decoration («Protegit» = «-=[ Protegit ]=-»).
      - [x] Which NPCs on which map: a start from session recordings + the «Maps» column of the config + everything the bot
        sees (`local/npc-maps.json`, shared by accounts) — a filter in the NPC choice windows.
      - [x] The card: the rocket launcher's rockets and its charge; the pet card — the locator.
      - [x] Clear log entries about the pet and the locator (in English, with the reason).
      *Done 2026-11-10 (beyond the plan, finished):* one dark-blue theme for all windows and a dark title bar;
      the blocks of the account tab — at the side, on the map, both, or hidden (a right click); an account strip under
      every map; the «map only» mode as in a common bot (the window takes the map's shape).
      *Done when:* 2+ accounts in parallel, several hours of farming without intervention.

## Stage 5b. Modules of the first version beyond the MVP

The bar is to run as reliably as the best-known automation bots. The behaviour (waves, NPCs, radii, priorities,
thresholds, kamikaze, building) is taken as facts from working profiles and READMEs of a common bot (a GE5 build,
2026-11-10) and from the open code of plugins; the packets of new actions (entering gates, spins,
building, taking a quest) — from the client's code and a short sniffer recording. Closed plugins
are not decompiled. The options are from `reference/astra-config.json` (sections in brackets).
- [~] 5b.1 CUBIKON (`CUBIKON`) — runs perfectly in the reference bot, repeat it the same way:
      *Done and checked live 2026-11-10 (10 runs of 15 min):* a start by config (`orbit bot
      --config`), config edits on the fly, repair at a portal/respawn by the configured rule, exit at a
      portal (`--minutes`, the window, `local/stop-<account>`); cubes: spawns and the return time (5:00 on 3-6)
      are remembered, the bot flies to the cube nearest in time, after a cube's death — straight on, at a
      spot it hits only the attackers (a leash), boxes only at a spot; ammo/SAB/rockets per NPC; purchases through
      the site's shop (checked: LCB-10 and PLT-2026); the session statistics in the window and the journal. The best run:
      7 cubes of 7, 1.7 mln credits in 15 min, no deaths.
      Done later 2026-11-10: healing with ship abilities (Solace, Solace Plus, Aegis/Hammerclaw —
      HP, shield, capsule; Orcus) by the «Safety» thresholds; sessions «work N / break M / spread» and
      the account schedule (logs in and out itself, checked live 3+2 min); fleeing from players (modes:
      do not flee / attackers / enemies nearby / a list of nicks and [clans], «never flee», a jump,
      waiting on the other side); repair after death by the configured rule (the chosen place at any price,
      else the base, one option — that one); the purchase does not buy until the game has sent the quantity.
      *To check live (later):* fleeing from players in all modes; healing with abilities on an account with
      Aegis/Hammerclaw/Solace; a start by the account schedule without `--config`; a purchase after a relogin (it
      must not buy again); a repair at a portal for uridium after death.
      Also done: circling around the target (the NO_CIRCLE flag), spare ammo, several accounts in one
      program (own windows, journals `logs/orbit-<account>.log`, stop; the vault and spawns are shared).
      *To check live (later):* circling at a cube; spare ammo.
      The group as in a reference bot (accept/decline/invite/kick/leadership) and a choice of players for
      the config lists («Add from the game…»: nearby, met, the contact list, clan members, own accounts).
      *Checked live (2026-11-10):* two accounts in one program (15 min, 12/12 cubes for the first);
      the first invited the second, the second accepted — by configs picked up on the fly.
      *Checked live (2026-11-10, 14:20–14:45):* login and exit by the schedule without `--config`; circling at a
      cube (cubes are finished, after a death — to the next spawn); spare ammo (no UCB-100 → LCB-10);
      after a relogin the purchase did not repeat; repair by the robot and going to repair at 48%.
      *Still to check live (when there is a chance):*
      - fleeing from players: the modes «attack» / «enemies near» / «from a list»; in the log «Fleeing from …», a portal,
        «… at the portal — jumping», «Waited after fleeing — returning» (on 3-6 there were no enemies in 25 min);
      - fleeing as the reference memory bot's safety finder (2026-12-08, chosen; `Flee`): a player who shot at the ship is
        remembered for `flee.rememberSec` as that player; the danger lasts only while such a player (or, by the mode, an
        enemy or a listed player in sight) is in view — begun, the flight goes on to the portal, and there the ship goes back
        to work as soon as nobody counted is in view («Danger is over»), the remembered time not waited out; waiting at the
        portal, the module gets a moment every 2 minutes; a pause of the ticks over 2.5 s (a death, a new login) forgets the
        flight and the remembered players («Fleeing forgotten after a pause»). Before, the ship stood at the portal for the
        whole remembered time after the last shot, also after a death (live 2026-12-08: 5 minutes at a portal of 3-3 with
        nobody there); the jump and the wait on the other side (`flee.waitSec`) are as before;
      - a repair at a portal for uridium after death (revive PORTAL): a portal is chosen if the funds suffice;
      - avoiding offenders (Safety → «Avoid those who shot or killed», radius 2500 by default,
        by a checkbox): during a session it remembers the players who shot the ship or killed it (id and nick, also after
        death and reconnection); while such a one is seen (or was seen 20 s ago) — it takes no targets and boxes in a circle
        around him, does not fly through the circle, flies around the map farther away; a ship in the circle leaves in
        another direction (not to the portal) and works there. The log says «Remembered an offender …», «… nearby —
        moving to the other side», «Moved away from …». The reason: on 2026-11-12 on 5-3 one player killed the palladium
        ship 5 times in 9 min The ship does not move away while the hold is being sold, while a ship
        change waits, or while the two-ship palladium is on its selling ship (it trades at 5-2's station and changes
        ships there; on 2026-12-06 the selling ship logged in by the station with a full hold and left it for a player
        seen there before selling);
        three switches beside it (2026-12-08, Safety under «Keep away from those who shot or killed», `flee.offendersBackOff`,
        `flee.offendersThrough`, `flee.offendersInSight`, off / absent by default — then nothing changes), in every module:
        «Offenders: back out straight away from him and go straight back to work» — out of a player's circle straight away
        from him (`Offenders.straightOut`, sliding along the map's edge by `BehemothModule.backAway`) instead of the
        nearest point beyond all circles, as at the behemoth's wait point; «Offenders: fly to the targets through their
        circles» — players' circles neither bar a target, box or ore nor bend the way to it (the navigator keeps only the
        stations' circles), and the ship working inside one is not pushed out (`BotRunner.headingInto`: an NPC fought, the
        module busy, the way leading into the circle, or the point the work led to for 15 s within 800 — ore and boxes are
        taken standing), no pause on a new sighting; repair and fleeing stay as set (unlike a RUSH target); «Offenders:
        only those in sight, where they are now» — only the players seen now count, at their current place
        (`Offenders.counted`); by default a circle stays 20 s where the player was last seen. Tests: `OffendersTest`
        (the palladium's ore and the invoke in an offender's circle, both ways). A copy of a config with them on is made
        beside the old one, the old configs are untouched;
      - a Wi-Fi drop: turn Wi-Fi off for ~1 min or change the network; the log says «the server is silent for 30 s —
        connection lost», «Connection to the game lost — doing nothing…», a reconnection, «Connection restored —
        continuing»; the bot continues from the same place;
      - the «Add from the game…» button (Group, Safety → fleeing): own accounts, nearby and met players, the group,
        contacts/clan members are visible; the checked ones are added without repeats;
      - mine avoidance («General → Avoid mines», on in CUBIKON and STARTER_2-1): «A mine on the way at X/Y —
        flying around», boxes by mines are not taken, mines on the minimap; the radius 250 (+80) — to be tuned by fact;
      - the repair robot: one click, no repeats while HP grows;
      - a login by the schedule after a break: accounts do not log in in the same second.
      *Left to do:* the repair threshold «while the cube is alive», an hour-long run (the pet's combo repair is done, 5.5).
      *Done 2026-11-11 (beyond the plan, all marked finished):*
      - [x] Cubes on several x-6 maps: a map choice in the config («Cubes → Maps»), the mode «where the cube is earlier»
        (counting the path) or «in a circle», a schedule by time with manual editing (windows, across midnight, any 1–3
        maps); a live cube holds the bot on the map; a cube under fire is finished even if the schedule changed.
      - [x] A flight between maps by portals or the jump CPU (`JCPU|GET/S/J`, as the client: coupons, then uridium
        within the daily limit, accounting in `local/.../jump-uridium.json`); the CPU jump only at a portal or at an
        own/neutral base (under fire the server cancelled the countdown); the CPU only if by portals 2+ jumps;
        a failure — by portals, a retry in 10 min (cancelled — 2 min, under fire — 30 s).
        A jump that was not continued for more than 5 s counts as finished (2026-12-03): the bot leads a jump only while the
        ship is not on the map, and did not learn of landing — the next jump to the same place (after a death) saw an old,
        long-passed countdown, wrote «the countdown passed, but the ship is not on …» and flew by portals for 10 min (cubes
        on 2-6).
        The jump CPU cools down after a jump (2026-12-07, cubes): a jump asked 6 min after the last one was answered
        `0|A|STM|ttip_block_cooldown` instead of a countdown, one 9.5 min after it went; the server sends no timer for
        it. The bot took the refusal for a failed jump and flew by portals with no retry for 10 min. Now the refusal is
        recognised at once: a cooldown that ends within 2 min (counted as 10 min from the last countdown, a guess) is
        waited out where the ship stands, otherwise portals and the jump again a minute later at a portal on the way.
        Every jump logs «countdown started, N s after the previous jump», to learn the real cooldown.
      - [x] Pilots below level 24 do not fly through Blacklight (306–308).
      - [x] A cube's return time is borrowed from other x-6 maps (5 min everywhere); on a map where the bot has not been
        longer than the return, old deaths are forgotten (the spots and the return time stay).
      - [x] The pet's locator leads to a cube (see 5.5).
      - [x] (2026-11-10) From a spot where the cube did not come — to a cube that will appear earlier at another spot, but
        only when the cube really is late; after a purchase in the shop — the balance from the shop's answer, the answer in
        the log in words.
      *Checked live:* cubes on 1-6/2-6/3-6, CPU jumps for a coupon, a flight by the locator, the kamikaze.
      - map 3-6 (MMO 1-6, EIC 2-6); a live Cubikon on the map (even someone else's fight) — straight to it;
      - no cube — a watch on 4 spawns in a circle: 75/39, 134/39, 134/79, 75/79 (the nearest first),
        an approach to 450, a 90 s wait at a spot, then the next;
      - Cubikon: radius 550, the highest priority, ignore ownership/being attacked; do not hit Protegit
        (passive); do not hit Curcubitor; optionally hit Kristallins while waiting;
      - collect boxes while the cube has more than 25% HP; else keep a safe distance;
      - the pet Enemy Locator; healing at HP 60–65%, repair 50–65%, the repair configuration 2;
      - to check on a live cube: which module the reference setup really runs (a camp module or
        a cube module) and what else it does between spawns.
      *3-6, 2026-11-16 (Solace):* 4 spawns learned — 75/40, 74/79, 135/80, 129/34; the cube
      returns exactly 300 s after its death. The first three the bot takes in a circle every ~5.5 min, at the place by the
      appearance, a fight of 20–35 s. 129/34 is skipped more often: its cube is usually finished by others (the death is not
      seen — no time), once — because of a position error above. Skips also from deaths to players (4 in 6 min at 12:01–12:07).
- [ ] 5b.2 Gates α, β, γ (ABG) (`GALAXY_GATES`): a jump into the gate, waves, lives, collecting, exit.
- [ ] 5b.3 Gate ζ (Zeta) (`GALAXY_GATES`, `zetaChrominFarmer`). Done 2026-11-20 by the common approach for the Zeta gate
  (Devourer below 25 % — boxes in a fight, radii counting the register, 40 waves), the chromin farm as another reference
  bot does it (an option), the config
  «Galaxy Gates Zeta» (`docs/GALAXY-GATES.md` §12); left to check live.
- [ ] 5b.4 Gate κ (Kappa) (`GALAXY_GATES`). Done 2026-11-20 by the common any-gate approach (`modules.gate.anyGate`, <!-- neutral-ok: the saved config key -->
  an exit through the only portal), the config «Galaxy Gates Kappa»; left to check live.
- [ ] 5b.5 EBG — Eternal Blacklight (`ETERNAL_BLACKLIGHT`: waves, ships, abilities, ISH/EMP).
- [ ] 5b.6 Automatic gate building: GG Builder — parts, energy, spins, limits (`spin`, `maxSpinCost`,
      `spinAmount`, `spinMultiplier`, `keepMinUriSpin`).
- [x] 5b.7 The pet's kamikaze — only in gates and only when needed (`useKamikaze`,
      `minHitpointsForKamikaze`, `minShieldForKamikaze`, `minNpcsToUseKamikaze`, `roamKamiRadius`).
      *Done 2026-11-11 (on any map, not only in gates):* «Pet → Kamikaze»: the condition — at least
      N NPCs within the pet's radius (for gates) or an NPC with the KAMIKAZE flag (for cubes — the flag on Cubikon); while
      the condition holds — the kamikaze mode, then the main mode; the bot repairs and releases the one that exploded; a
      repeat by the game's cooldown (the timer of the `g-kk1` button) and no sooner than 30 s, plus an own limit in
      minutes (0 — the game only).
      From the client's data: cooldown 120/60/30 s by level, an explosion at pet HP below 20 %, radius 163/228/293.
      *Checked live:* the kamikaze on a cube, the explosion, repair, the locator's return (several times).
      *To check:* the line «The kamikaze will be available again in N s» — the exact level-2 cooldown.
- [ ] 5b.8 Blacklight — the description and order in `docs/BLACKLIGHT.md` (decision 2026-11-12: first simply hit
      mobs, then invokes; everything is set by a config):
      - [ ] A. Farming Impulse II and Attend IX on an own BL (`KILL_COLLECT`, the template `BL_FARM`): avoiding other
        clans' stations, BL boxes, Attend IX alone, a check on 2-BL;
      - [ ] B. The INVOKE module: an invoke appears in a random place of the area — only the locator (without it the module
        does not start); the area and the timer of the next invoke are learned by the bot itself; «while waiting —
        Impulse / Attend» optionally; do not enter a fight alone (K ships nearby, X% HP removed);
      - [ ] C. A fight at the target when groups shoot those approaching (at an invoke a group follows it, at the
        behemoth it holds the point): C1 see, C2 decide without war (skip the invoke, near the end of the fight, from the
        edge of the radius; at the behemoth — wait out of reach, another map), C3 an own «train» group (a formation behind a
        leader with a locator, defence, clearing — only by setting);
      - [~] D. The BEHEMOTH module — solo is done as a reference bot does it (2026-11-13; `docs/BLACKLIGHT.md`, stage D):
        a round of 1-BL/2-BL/3-BL by timers, waiting at the spawn, a fight by the NPC row, EMP/ISH by HP, an answer to the
        NPCs that shoot, a box in Veteran; configs «behe - <bot>».
        - [ ] check live (points, timer, box);
        - [~] D2 farming among someone else's train that hits us, as another reference bot does: done by a checkbox (do not
          leave, an enemy limit, the other side from their ring, deaths → another map), arriving exactly at the appearance,
          the credit by uridium, disguise (use, a purchase with protection), the damage beacon; configs
          «behe train - <bot>»; check live; not done: the craft of the disguise (a recording of the assembly window is
          needed), the anti-push pause;
        - [~] D3 group and enemies (follow leader, defence mode, chase enemy, BLACKLIST of reference bots; a defence mode and
          a PvP helper of another): done by checkboxes — behind the leader, group defence, an answer to the shooters, hunting
          enemies, a blacklist; check live in a group;
        - [x] D4 from a reference bot's settings: the pet only at the behemoth, the combat beacon / HP Link by HP, the
          prismatic shield, JAM-X, the NPC flags «leech» and «ship ability» (2026-11-13); not done: spearheadMode,
          useNovaOnce, useDrawFire and others — the list is in `docs/BLACKLIGHT.md`;
      - [ ] E. Quests: lift the `group` ban for Invoke XVI and Mindfire Behemoth, take them by the rules of B and D.
- [ ] 5b.13 Movement in a fight — the description and order in `docs/FIGHT-MOVEMENT.md` (decision 2026-11-12: hold the
      radius and change the trajectory so that other NPCs and threats do not hit; for slow and standing ones — their own):
      - [x] M1 circling as a common bot does it (a step from speeds, a direction by 5 points ahead, a spiral on «not
        allowed»);
      - [x] M2 an estimate of a point's threats: the radii of other NPCs, enemy players, clan stations, mines, zones, the
        edge;
      - [x] M3 «Movement» per NPC: auto (by speed: a fast one — circle, a slow one — hold the distance, a standing one —
        stand at a safe point) or a manual choice;
      - [x] M4 do not take a target in a crowd, approach from the safe side;
      - [ ] M5 tests and a live check (BL_FARM, CUBIKON).
      - [ ] test 2-3 after the change of the «someone else's target» rule (2026-11-13: now only by the server's gray mark):
        before, Lordakia and Saimon there were most often dropped as someone else's — how many are killed now.
- [ ] 5b.9 Quests: it takes and does quests itself, including a chain of big quests (an example: from level 22 to
      24), dailies, Galaxy Trek, Season Pass (`QUEST_MODULE`). Decisions 2026-11-12:
      a separate «Quests» module; take missions (chains), dailies, weeklies, event ones.
      As in the client (decompilation 2026-11-04, `QuestGiver.as`, `QuestProxy.as`, `QuestManager.as`, `questfm/`):
      - a quest giver is a map object of type 34 (`AssetCreateCommand`); the server itself decides that the ship is near
        and turns on the icon (`QuestGiversAvailableCommand.mapObjectId` = `assetId`); a click →
        `QuestGiverApproachedRequest(assetId)`, an empty list → `QuestListRequest` → `QuestListCommand` (quests: number,
        types, min level, can it be taken 0 no/1 yes/2 in progress/3 done, free places `maxQuests`/`maxEventQuests`); a
        quest choice → `QuestInfoRequest(id)` → `QuestInfoCommand` (conditions and rewards before taking; the client asks
        for the first one itself); «Accept» → `QuestAcceptRequest(id)` → `QuestInitializationCommand`; closing the window →
        `QuestGiverWindowClosedRequest(assetId)`. A quest can be taken only at a quest giver;
      - progress `QuestConditionUpdateCommand`, completed `QuestCompletedCommand` (the reward itself, without a request),
        failed `QuestFailedCommand`, cancelled `QuestCancelRequest` → `QuestCancelledCommand`;
        `QuestPrivilegeCommand/Request` — which quest is shown in the HUD;
      - a condition is built by `displayType`; `matches`: KILL_NPC 6 — the NPC number (`npcs.json`, 12 = Protegit),
        KILL_NPCS 27 — a count and numbers, COLLECT 5 — the old ore number (1 promerium … 15 palladium), COLLECT_LOOT 67 —
        loot id, COLLECT_BONUS_BOX 55, VISIT_MAP 34 / MAP 16 / ON_MAP 77 — map numbers, COORDINATES 11 — x, y, z,
        radius, TRAVEL 13 — a distance, SELL_ORE 52, REFINE_ORE 69, AVOID_DEATH 10, TIMER 1 / HASTE 2 (ms);
        KILL_PLAYERS 28 and damage to players — do not do; FINISH_GALAXY_GATE 79 — no gate module yet;
      - Battle Pass / Season Pass — quests without taking, rewards by a button (`BattlePassCollectRequest`,
        `SeasonPassRewardClaimRequest`); Diminishing — its own window (`DiminishingQuestAcceptQuestRequest`); «Galaxy
        Trek» was not found in the client (the closest is Space Search, `SpaceSearchRequest`) — to ask.
      In recordings: the daily 1021; missions 118015, 120024, 120032 (kill players), 122001 (35 000
      Protegit, level 22).
      *A recording of 2026-11-12 15:13 (`session-20261112-151306-2`), the quest giver «Reginald Crowley» on 2-8
      at 9736/… (object 150000097, type 34):* the server turns the quest giver on at ~400 from it (on at 397, off at
      427) and itself sends `QuestListCommand` right after `QuestGiversAvailableCommand`; a click on it —
      `MapAssetActivationRequest(150000097)`, after 0.4–0.6 s `QuestGiverApproachedRequest(150000097)`, after 0.4 s
      `QuestSettingsRequest` (available and unattempted — true, the rest false); on the first opening the client even before
      that asks for the conditions of the first quest in the list; `QuestInfoRequest` for every chosen quest after 1–4 s;
      `QuestAcceptRequest` after 2–9 s after the conditions, the answer — `QuestInitializationCommand` and a new
      `QuestListCommand`; up to three quests were taken in one opening (2 s between takings);
      `QuestGiverWindowClosedRequest` after 2–7 s. `maxQuests` — free places for missions (0 with five missions, 1 after
      cancelling one); dailies and weeklies were taken at 0 too. Cancelling — `QuestCancelRequest`, the answer
      `QuestCancelledCommand` and a new list. Quests: the level-22 chain — 122000 (3 500 Cubikon), 122002 (65 000
      Interceptor), 122003 (10 500 Annihilator), 122004 (17 500 Saboteur, taken); dailies 317029 (4 Kristallon in 24 h —
      condition 63), 318001 (3 bosses each of Kristallin, Kristallon, Lordakium, StreuneR), 314008 (12 UberKristallin);
      weeklies 606002/606006/606009 — gates (do not do); the event 500483 (condition 19).
      We do:
      - [x] 1. see quests: the world model (`Quests` in `WorldSnapshot`: taken ones with progress, the quest giver's
        offers, conditions before taking, enabled quest givers; `QuestTexts` — conditions in words), the «Quests» card in
        the window (type, number, ★ the HUD quest, the condition with a progress bar); in the journal «Quest N taken /
        completed: rewards / failed / cancelled». Checked against a recording of 2026-11-11: 5 missions (3 on players, 4 122/35 000
        Protegit, 0/250 UberProtegit);
      - [~] 2. take (`QuestGiverVisit`): to the nearest own map with a quest giver (x-1, x-4, x-5, x-8 — decision
        2026-11-12; a quest giver on the ship's map — without a flight; none there — the next), to a quest giver (type 34)
        closer than 250, wait
        until the server turns it on, a click `MapAssetActivationRequest` → `QuestGiverApproachedRequest` + `QuestSettingsRequest`
        → `QuestInfoRequest` for each suitable one (a type from the settings, «can be taken», level, a free place) → take
        those the bot can do, one by one → `QuestGiverWindowClosedRequest`; pauses as in the recording; a test on a server
        imitation.
        The server sends quest conditions from afar too, but a quest can be taken only at a quest giver: if the ship was
        carried off (it left from a player while the window was open), before the next quest it flies back, waits until the
        server turns the quest giver on, clicks it again and takes the rest; if it did not return within 2 min — the visit
        is dropped (live 2026-12-02: 25 quests in a row «not taken: the server did not answer», the ship stood far away;
        `QuestGiverVisitTest.aShipTakenAwayFromTheGiverComesBackBeforeTakingTheQuests`).
        Not done: a call from the module (stage 3), a live check;
      - [~] 3. do (`QuestModule`, the «Quests» module): the first open condition in the order of types (dailies,
        weeklies, events, trials, missions) → killing an NPC — `KillModule` on the nearest map where these NPCs were
        seen (`npc-maps.json`: the built-in table and what the bot has seen; names by `npcs.json`; its «only» list keeps an NPC to the maps it lives on whatever was seen elsewhere: Boss Kristallon on x-7 and 4-5, Protegit on x-6 by its Cubikon), in the target list only
        they (the NPC settings from the config, if any); a map or a point — a flight there. Only quests are taken whose
        mandatory conditions the bot can all do (kill known NPCs, a map, a point, limits by time and deaths).
        To the quest giver: at start, after every handed-in quest (a chain), once per `revisitMinutes` (360) and, if
        there is nothing to do, once in 60 min. Also: damage to NPCs (`DAMAGE_NPCS` — their killing), bonus boxes
        (collecting only `BONUS_BOX` on the config's work map or where the ship is), ore (collecting only this ore on the
        nearest map where it was seen — `OreMaps`, `local/ore-maps.json`, the bot remembers ore on maps itself; the
        client's old ore numbers → map types), ore selling (`CargoPlan` with `always`: sell this ore even if the hold is not
        full, by the config's way — base or pet; none on board — collect first). The «Quests» tab in the config window:
        which types to take (`types`), what to do (`do`: KILL, DAMAGE, BOX, ORE, SELL, MAP), how often to the quest giver
        (`revisitMinutes`). Not done: «collect items» (`COLLECT_LOOT` — it is unknown what they drop from: a recording of
        such a quest is needed), a live check;
      - [x] 4. passes and events (2026-11-12, client facts: `SeasonPassUI*`, `BattlePassUI*`, `SpaceSearchUIMediator`,
        `DiminishingQuestUIWindowProxy`; «Galaxy Trek» = Space Search — `title_space_search` in flashres):
        - the missions of Season Pass, Battle Pass, Galaxy Trek and an accepted diminishing quest are in the common quest
          list (a quest has a `source`), they need not be taken, the module does them as ordinary ones;
        - Season Pass «Claim all» (`SeasonPassRewardClaimAllRequest(0)`) when there is a reward of the reached level on its
          own track (the level as the client counts: points by `[0]+pointsCost`; the golden one — if `goldPass`);
        - a free reroll of a season mission the bot cannot do (`SeasonPassRefreshRequest(id, 0)` while
          `dailyLeft`/`weeklyLeft` > 0) — a chosen setting; for uridium — never;
        - Battle Pass «Claim» (`BattlePassCollectRequest`) — only if the pass is bought (`purchased`);
        - Galaxy Trek: rewards for sectors (`SpaceSearchRequest(3, range)`, `unlock && !received`); a search (action 1)
          spends FTL keys — never;
        - Galaxy Trek, daily missions: the list comes only on `SpaceSearchRequest(4)`, and we do not send it — the bot does
          not see the missions; the analysis and the plan (kinds of missions, how to do them) are in `docs/GALAXY-TREK.md`
          (2026-12-04);
        - a diminishing quest: «Accept» (`DiminishingQuestAcceptQuestRequest`) if the bot can do it;
        - never by itself: buying season levels, a reroll for uridium, passes, exchanging Battle Pass keys (done by hand);
        - checkboxes in the «Quests» tab (`season`, `seasonReroll`, `battlepass`, `trek`, `diminishing`, on);
          check live.
      - [x] where NPCs live (decision 2026-11-12, in `reference/maps/npc-maps.json` together with what the bot saw itself):
        Devolarium — x-3; Saimon and Mordon — x-3 and x-4; Sibelon — only x-4; Lordakia — x-2 … x-5; their bosses — on the
        same maps; Sibelonit and Boss Sibelonit — x-5; on 4-5 there are Uber versions and bosses of these NPCs, but bosses
        are easier to hit not on 4-5 (the module counts 4-5 for bosses 4 jumps farther); the Blacklight NPCs — on BL maps.
        Uber Protegit — not on 4-5 but on a secret map. The module also hits NPCs whose name on the map is written slightly
        differently than in the table, and if on a map the needed NPCs are not seen for 10 min — it tries another map from
        the table;
      - [x] more: Kristallin and Boss Kristallin — x-6 and x-7; Kristallon — x-6 and x-7; Boss Kristallon — x-7 and 4-5, on
        other maps only in promotions (in the table the rule `only`: observations elsewhere do not count); UberKristallin —
        4-5;
      - [x] «Salvage» (condition 23, `SalvageCondition`: faction, ship type, NPC number, loot type, ore) — hit the NPCs of
        the condition (or the NPCs of other kill conditions of the quest, or the config's NPCs) and pick up their
        `FROM_SHIP` cargo;
      - [x] there is no full official «NPC → maps» list on the web (2026-11-12): the fan wiki is closed to automated
        requests (HTTP 402), the official forum has only a boss table («Boss Alien FAQ», 2013, edited 2017: Boss Streuner
        X-2, Boss Lordakia X-2, Boss Mordon X-3, Boss Saimon X-4, Boss Devolarium X-3, Boss Sibelon X-4, Boss Sibelonit X-5,
        Boss Lordakium X-5, Boss Kristallin X-6/X-7, Boss Kristallon X-7, Boss StreuneR X-8, all also on 4-5). From wiki
        excerpts: the Uber versions (Streuner, Lordakia, Saimon, Mordon, Devolarium, Sibelon, Sibelonit, Lordakium,
        Kristallin, Kristallon, StreuneR) — on 4-5 and in the gates Zeta, Hades, Kuiper; Cubikon and Protegit — x-6. What is
        confirmed by two sources (wiki/forum, stated facts, what the bot saw) was entered; on a disagreement — the stated
        facts (Boss Mordon and Boss Saimon — x-3 and x-4);
      - [x] check live: Boss Mordon and Boss Saimon — on x-3 and x-4 (not certain) or by the forum Boss Mordon only x-3,
        Boss Saimon only x-4; by the journal («on … not seen for 10 min …») and by the learned table; live 2026-11-13: on
        2-3 both exist (Boss Saimon — 86 fights, Boss Mordon — 75), so the forum's «Saimon only x-4» is wrong; on 2-4
        (40 min): Boss Saimon is there, Boss Mordon did not occur — Boss Saimon on x-3 and x-4, Boss Mordon only on x-3;
      - [x] Blacklight (the official «Blacklight FAQ», 2018-12-05; portals — `portals.json`): three maps 1-BL (MMO), 2-BL
        (EIC), 3-BL (VRU), entry from the own company's x-8 and between BL maps; the own BL map from level 17, others from
        24 (before, the bot let in all BL only from 24); a work map closed to the BL pilot: the bot stops with «no path … —
        it is closed to the pilot: level N, a foreign Blacklight opens from 24, the own one — X-BL» (2026-11-20, an account
        on «Blacklight Invoke 2-BL» did not enter the work map). NPCs: Impulse II, Attend IX, Invoke XVI, Mindfire
        Behemoth (in the game names like `\\ Purpose XXI //`), Purpose XXI — also on x-8; Invoke XVI (36 mln HP) and
        Mindfire Behemoth (135 mln HP) stand in place and are meant for a group — `group` in the table, the bot does not
        take quests on them yet (lift it when the invoke and behemoth modules exist — 5b.8: hit together with other
        players, not alone); «Blacklight Scouts» (Urge IV and others) occasionally fly into ordinary maps: Urge IV was seen
        by the bot on 5-2, and elsewhere on x-6 (in an imported cube config Urge IV is set to «hit»), in the table — on x-6
        and 5-2. What is missing: the BL NPC numbers in `npcs.json` (the client's `game.xml` knows only Mindfire Behemoth
        among them) — a quest on Impulse II/Attend IX cannot yet be matched to a map: on the first such quest write down
        the NPC number from the condition;
      - [x] where ore lies (the built-in `reference/maps/ore-maps.json`, the fan wiki «Ore»/«Lowers», the German wiki, the
        forum 2014): promerium — x-1, x-2; endurium — x-1 … x-4; terbium — x-2 … x-4; palladium — 5-3; the bot appends what
        it sees to `local/ore-maps.json` (2026-11-12 it saw endurium and terbium on 1-3 — matches). Quest 300013
        (20 each of promerium, endurium, terbium) is now taken;
      - [x] the locator for the quest's NPC (the checkbox «Look for the quest's NPC with the pet's locator», `locator`, off
        by default; 2026-11-12): while the bot hits a quest's NPC (kill, damage, cargo) on its map, the pet is the «Enemy
        Locator» on the NPC number from the condition (`BotModule.petLocator` → `PetCare`, instead of the config's mode; the
        trade module and the kamikaze are more important); the needed NPC is not seen — fly to the locator's point (fresh,
        after a target change), arrived and it is not there — this point does not count for 60 s. Other work, the quest handed
        in or the checkbox cleared — the pet's mode from the config. The pet must be on in the config. Several NPCs in a
        condition — the locator on the first. Check live;
      - [x] someone else's NPCs (2026-11-12: the reward goes only to the first shooter and his group; exceptions — cubes,
        invokes, the behemoth): `Targets.taken` — an NPC gray by the server (`LSH`) or shot by a player not from the group;
        such is not chosen, and in a fight dropped (gray — always, «already being hit» — until the bot itself has shot), not
        chosen again for 2 min; the flags «hit others'» (`IGNORE_OWNERSHIP`, `IGNORE_ATTACKED`) — as before. It concerns all
        modules. Check live;
      - [x] chasing a fleeing NPC (2026-11-12: Boss Kristallon fled, the bot stood at the edge of the radius and did not
        shoot; it must work as in common bots): `Attacker` computes the target's speed from its movement and aims at where it
        will be in 0.4–1.2 s (the idea: the target's place hundreds of ms ahead), catches up to 70 % of the radius, corrects
        the course once per 0.3–0.5 s, circles around the target's future place; the «aggressive pursuit» flag — to the NPC's
        destination point. A test: an NPC at 300/s from a ship at 400/s — in the radius > 80 % of the time (the old code —
        0 %). Check live;
      - [x] NPC radii (2026-11-12: the radii were wrong, the model — reference bots and their configs): in the 15 imported
        profiles (a GE5 build) almost all NPCs have 560, own ones for Boss Kristallon 650, Uber Battleray 720, Uber
        Interceptor 650, Blighted Kristallon 680, Impulse II 680, Attend IX 620, Invoke XVI 720, Mindfire Behemoth 800;
        in another reference bot — 590 and a «dynamic radius» (its code is not looked at). The QUESTS config got the NPC
        table of the profile `QUESTSLVL22` (59 NPCs: radii, priorities, flags; «hit others'» is left only on Cubikon — its
        rule), the fallback radius of an NPC without its own — 560 (it was 500 in quests and 550 in the other modules);
      - [x] the recommended radii of a common bot (a list that bot showed, 2026-11-12) — `reference/maps/npc-radius.json`
        (`NpcRadius`): x-1…x-4 (Streuner 450 … Boss Sibelon 570), x-5…x-8 (Sibelonit 575 … Boss Kristallon 615), Uber on
        4-5 (500…625), BL (Attend IX 670, Impulse II 615), pirates 5-2, Mimesis; names — by letters and digits, the register
        distinguishes Streuner (x-1) and StreuneR (x-8). Radius 0 in the config's NPC table = the recommended one, not in the
        list — 560; a new NPC in the table — 0; an import of that format: 560 (its default) → 0, own values are kept. Local
        configs converted: 560 → 0 (own 500/550/650/720/2000 and others left);
      - [x] quests by number (2026-11-12): a catalog of seen quests `local/quests-seen.json` (`QuestCatalog`: number, type,
        conditions, reward, level — from taken ones and from the conditions at a quest giver; on the first filling — from
        recordings) and a table in the «Quests» tab with a mark: «First» (`first`: taken at any type and done before all, in
        order), «Do not do» (`skip`: not taken, a taken one is not touched — progress is kept), «Cancel» (`cancel`:
        `QuestCancelRequest` one by one, once per 30 s until cancelled; not taken). The chain of 100 quests is opened by the
        level-22 mission «Silent Sabotage» — 17 500 Saboteur (the game forum, wiki) = 122004; in QUESTS: 122004 «First»,
        122001 (35 000 Protegit) «Do not do»;
      - [x] quest names (2026-11-12): the server does not send them, the client takes `quest_title_<id>` from its texts
        (`spacemap/templates/<lang>/resource_quest.xml` on the CDN, `QuestLocale.getTitleEx`) — the built-in table
        `reference/maps/quest-titles-ru.json` (2 289), refreshed by `scripts/update-quest-titles.sh`; names in the journal,
        in the «Quests» card and in the table of the «Quests» tab;
      - [x] conditions tied to a map (2026-11-12; 117079: «kill 10 NPC no. 177», a nested condition «on the map 1-BL or
        3-BL»): nested «on map» (16/77) and time/deaths are constraints of their own condition, the work is the condition
        itself (before, the parsing dropped «kill» and kept only the map); kills — only on these maps, going there — even if
        the bot has not seen these NPCs there; in the text «kill … (on 1-BL or 3-BL)». Pirate NPCs (Saboteur, Interceptor,
        Barracuda, Annihilator, Battleray and their Uber) without a map in the quest — on 5-2: a better chance of a group
        there;
      - [ ] the NPC number 177 (BL, quest 117079) is not in `npcs.json`; by an open-source emulator's table it is Invoke XVI
        (175 Impulse II, 176 Attend IX, 178 Mindfire Behemoth — matches ours): check by the locator submenu live;
      - [x] maps with a quest giver (2026-11-12: if there is a quest giver on 5-2, take there): in recordings — 2-5, 2-8,
        3-1, 3-4, 3-5 (x-1, x-4, x-5, x-8); no recordings from 5-2. The bot remembers every map where it sees a quest giver
        (type 34, objects come for the whole map on entry) — `local/giver-maps.json`, in the journal «A quest giver … is on
        … — remembered»; they are added to the own x-1/x-4/x-5/x-8 (except foreign bases), the nearest is chosen;
      - [x] on 5-2 there is no quest giver (2026-11-12 20:55: entered 5-2, no quest giver came, the bot flew to the nearest —
        2-5);
      - [ ] 5. (later, not soon) the secret map: Uber Protegit and others, the entry and the map's rules — to analyse
        separately.
- [~] 5b.10 Palladium (`PALLADIUM`) — exactly as in the reference setup (the profile `PALLADIUM` of a GE5 build,
      2026-11-11; there this profile works well). The sources are facts, not code: the profile's README, the settings of a
      closed hangar plugin «Palladium Hangar» from the profile (closed — not decompiled), the open «Palladium Module» and the
      hangar change of that bot's core (`HangarManager`, `LegacyHangarManager`).
      How it works in the reference setup:
      - collecting: map 5-3 (93), only `ore_8` (palladium) with a wait of 800 ms, the pet in «Resource collecting»;
        the preferred zone is the palladium field, the forbidden one is all of 5-3 except the field and the paths to the
        portals; NPCs are not hit (no «hit» in the profile); portals — never jump; a respawn at a portal after 60 s;
      - selling, the «two ships» variant (the plugin, the main one): the collecting ship (`collectHangar`) on 5-3, the
        selling ship (`sellHangar`) stands on 5-2 at the trader; the hold is full → (to a portal if `goPortalChange`) → exit
        from the game → a change of the active ship on the site (`flashAPI/inventory.php`, `action=activateShip`,
        params = base64 `{"params":{"hi":<active>,"hangarId":<wanted>}}`, success `"isError":0`, no more than once in
        12 s; the list — `action=getHangarList`) → login → selling palladium at the 5-2 refiner → a change back to the
        collecting ship → login → collecting on; `sellOnDie` — died with palladium: switch to the selling ship instead of
        respawning; `aditionalWaitingTime` 5 s — a pause after the change;
      - selling, the «one ship» variant (the open module, a fallback): the hold is full → the pet off → 5-2 → to the refiner
        (100–200 from it), stop, trade, sell palladium (ore 8), no more than once a minute → back to 5-3;
      - zones: flying around and collecting only in the preferred zone, a flight around the forbidden one (a shared
        refinement 5.6).
      We do:
      - [x] the config `PALLADIUM` from the reference profile (an import: module, map 5-3, zones, the box `ore_8`
        800 ms, collecting and selling hangars, the pet);
      - [x] the config's zones in the bot (5.6): flying around inside the preferred one, a path around the forbidden one,
        boxes only in the preferred one;
      - [x] the PALLADIUM module: collecting `ore_8` on 5-3 by zones, the pet «Resource collecting»;
      - [x] «one ship» selling: 5-2, the refiner, sell palladium (ore 8), back;
      - [x] a hangar change through the site: the hangar list, `activateShip`, exit → change → login; a hangar choice
        window;
      - [x] «two ships» selling: collecting → a change to the selling ship → selling → a change back; `sellOnDie`,
        `goPortalChange`, a pause after the change;
      - [x] hangars are read however long the login takes (2026-12-02): `watchHangar` waited for the game session only a
        minute; after maintenance the login went through after 9 min, the active hangar stayed unknown, and the «two ships»
        module did not know its ship — with a full hold it flew to 5-2 itself, as with one ship (it got stuck on the false
        portal 5-3 → 5-2). Now it waits while the connection is not closed.
      - [x] the palladium ships are an account setting (each account has its own hangars): in the account window a choice
        «Hangar N: ship (design)» from the list from the site (the bot saves it at every login, the button «Refresh from the
        site» — by the saved login, without a password, through the proxy); the numbers from the imported config are
        fallback ones and move to the account on the first login; in the «Palladium» tab only the way and options;
      - [x] the ship's design in the list: the site writes it in the name (`goliath_design_goliath-razer` → «Goliath
        (Razer)»);
      - [x] the hangar numbers from the imported profile — only if the account has both ships (live 2026-11-11: the numbers
        were from another account, the bot logged in and out every minute); a failure of the connection with the site — 3
        attempts after 15 s, then the account stops; «Refresh from the site» logs into the site itself (without the game),
        without starting the bot;
      - [x] the site's refusal «you can switch between ships again in …» (2026-11-22: usually the change back after 53 s
        went through, this time the site refused even after 2 min, the bot made 3 attempts in a minute and stopped the
        account) — now as a common bot does: we ask again until it passes. We wait the term from the site's text (+3 s), and
        if there is no term — 30 s, then doubling up to 5 min; in all up to 15 min, then the account stops. The full text of
        the refusal goes to the log («The site does not allow a ship change yet: «…» — again in N s»; before, the answer was
        cut to 200 characters and the term was lost), the state «Ship change: the site asks to wait»; stopping the account
        interrupts the waiting; a stop that comes while the bot is exiting for a ship change cancels the change — the account
        does not log in again
        (2026-12-04: a stop file 4 s after «ship change» was lost, the account logged in and went on working);
      - [x] the «Palladium» tab in the config window: the selling way, to a portal, on death, the pause;
      - [ ] a live check: both ways, several cycles.

- [x] 5b.11 Logs for long work (2026-11-12): the journal (main) / all (repeats folded ×N) / problems; sections
      in a drop-down list, the account, the period (ready ones and an own: «2h 10m»), search, a line's details; loot is its
      own section, sums in one line; an hourly summary; files: the account's journal, rotation to `logs/archive/`.
      The group card: HP and shield as numbers (a choice: numbers / percent / both), the members' targets with numbers.
      - [x] the line «Summary HH:00–HH:00 · …» in the journal — checked live 2026-11-13 (2-3, 05:00); the hold's resources
        are separate from picked-up boxes.
      - [x] «burned: UCB-100 …, SAB-50 …» in the summary (2026-11-30): the ammo fired per hour, the most first — to compare
        how much ammo a mode burns and how much it gives (ABG against cubes, docs/GALAXY-GATES.md §17).
      - [x] big numbers in logs grouped by three digits with a space (2026-11-20): the quest progress
        «20 226 544/75 000 000», HP and shield during repair, enrichment and service, the hold, boosters, crafting, EMAA-20,
        the spending of uridium and credits (`orbit.world.Num`, one separator on all systems — before it depended on the
        system's language). Quest, hangar numbers, uid and coordinates — without separators.
- [x] 5b.12 Repair and portals (2026-11-12): repair and exit — at an own or a shared base (outside the home maps the base
      first: on 5-2 a shared station), a portal without a way back (5-2 → 5-3) — do not jump, a portal that did not let in
      (5-2 → 5-4) — do not try again; the quest giver later, while on a map from which the only way out is a detour, there
      are quests; the portals 5-2 → 5-1 were entered into the data (a common bot lacks them), unknown portals the bot
      remembers by a jump (`local/portals-learned.json`; by the place of appearance — no longer, see below).
      - [x] a return portal by the place of appearance is no longer guessed (2026-11-26): from 5-1 to 4-5 there is no way
        (the three portals 4-5 → 5-1 are one-way, seen live), and the guessed «5-1 → 4-5 (return)» after fleeing or repair
        drove the ship into these portals again and again. Only a portal we jumped through ourselves is remembered; map
        pairs without a way — `noWay` in `reference/maps/portals.json` (5-1 → 4-5): such portals are not remembered, and
        those recorded earlier in `local/portals-learned.json` are dropped on reading.
      - [x] pirate maps after maintenance 2026-12-02: starters entered 4-4 and stood with «Flying to the work map 5-3» — the
        path went through the «portal 4-4 → 5-3» (273/19 at the portal on 2-5), remembered 2026-11-27; it does not exist in
        the game, the jump there led to 2-5, and from there the path led to 4-4 again. Now 4-4 → 5-3 is in `noWay`. On 4-5
        every company has its own portal to 5-1 (`faction` in `portals.json`): MMO 122/133, EIC 250/63 (seen from the
        jumps of starters 2026-12-01), VRU 250/207 — by remainder; a foreign one does not let in (a starter of a foreign
        company at 250/63 — 12 presses, «the map is closed for level 15»). Checked by `PirateRouteTest`.
        The same for the «portal 5-3 → 5-2» (382/66): from 5-3 the exit is only to 4-4, a starter on the way to the 5-2
        station pressed it 12 times, and 5-2 became «closed for level 15» — now 5-3 → 5-2 is also in `noWay`, the path to
        5-2 goes through 4-4. «By click: the jump did not happen» is written once, not at every tick of waiting after it.
      - [x] a stuck repair (2026-11-20, by the logs of 19.11: one ship an hour at the portal of 4-2 at 59% with a target of
        60%, another 40 min at the portal of 2-BL waiting for the shield, killed there 5 times — both in the repair
        configuration 2): they do not shoot, the ship stands, HP and shield do not grow for 60 s, and HP is not below the
        repair start threshold — the repair ends («The repair is not going: …»); the repair lines write HP and shield as
        numbers and the configuration.
        - [ ] find out why in configuration 2 HP/shield get stuck below the target (by the new log lines).

- [x] 5b.14 Out of plan, 2026-11-13 (fight details — `docs/FIGHT-MOVEMENT.md`):
      - [x] stopping: by time, by command and by the button — first finish the target (no longer than 5 min); on an exit
        under fire — a jump into a portal, and if there is nowhere to jump — back into the fight; from a BL map the exit is
        only by a jump to the own x-8; a respawn on exit — by the config, including a paid one at a portal (by a chosen
        setting);
      - [x] a server restart («Server restarting») — wait 5–8 min and log in again, not stop the account;
      - [x] BL maps: a portal is not a shelter — for repair straight a jump to the own x-8; with an unknown level foreign BL
        are closed;
      - [x] a station of an allied clan or one with a pact is not avoided even if of another company;
      - [x] someone else's target — only by the server's gray mark (LSH/USH); «already wounded» and «a player shoots it»
        are cancelled;
      - [x] «Others' targets» (2026-11-26, for all configs): when choosing a target (`Targets.best`, used by kill, quests,
        palladium, etc.; gates, LoW, behemoth, Cubikon, Mimesis — in their own way) an NPC is not taken if a player not from
        the group or his pet shoots it (`Targets.shotByOther`, by the beams `AttackLaserRunCommand` until
        `AttackAbortLaserCommand`, as a common bot's `isAttacked`), and an NPC another account of this program already
        fights (`TargetClaims`: a target is claimed at the start of a fight, confirmed at every step, released at the end,
        expires itself after 15 s). A fight already begun is not dropped because of someone else's beam — only by the
        server's gray, as before. The flags «hit others'» and «hit attacked» remove both checks. The reason: five accounts on
        the same maps — own accounts shot at one target until the server made it gray for the second (8–21 dropped targets a
        day per account).
      - [x] a target in an NPC crowd is taken, as a common bot does; skipping a crowd — the checkbox «Do not take a target in
        an NPC crowd»;
      - [x] a box in a forbidden zone is not taken, no more than 15 s per box;
      - [x] navigation: leaving a zone straight from the edge and farther by 80 (not to get stuck at walls);
      - [x] radii as in a common bot (2026-11-20, by consent): the number from the NPC table, else the recommended one,
        without fitting; closer — up to 550 while the ship is not yet shooting, up to 600 on a standing or almost dead
        target. The fitting (farther while the target hits more than 25 % of the fight) brought Invoke XVI to 740 — the
        lasers barely reached, the fight began after 6–12 s; removed together with `local/npc-radius-learned.json` (the file
        is no longer read). The aggressive kinds of NPC are remembered between runs (`local/npc-aggressive.json`);
      - [x] «not getting anywhere»: a judgement after 30 s, only if the target is not killed and at full HP; the config's
        only kind and a kind already killed in this run are not skipped; an almost dead target (< 10 %) is finished before an
        early repair;
      - [x] the window: «Today» under «Session totals» (all runs of the day, `local/today-<account>.json`); a collapsed
        journal line has every repeat with its time in the details; the hold's resources are separate from picked-up boxes;
      - [x] the «Hangar» button: a separate window — ammo, rockets and mines, resources and keys, ships, formations
        (2026-11-26: which are bought, which is on the ship — by the game; with «Show zero» also the not bought ones); names
        in English as in the game, zero ones hidden; «Resources and keys» has no ammo, rockets and mines (2026-12-04: the
        game sends updates of all items, and mines with rockets got there a second time);
      - [x] the manager: groups, filters, group tabs, sets (2026-11-27: many accounts with different goals, servers,
        groups — confusion in the list and tabs; colors untouched — `ManagerGroups`, `local/manager-groups.json`): an
        account has one group («Group…»: the name of an existing or a new one, empty — no group, the checkbox «Separate
        tab»); the columns «Group», «Module» (the config's module, as in the config window), «Goal / now» (the leveling
        advisor's goal, else what the bot does now); sorting by any column; a filter row — search (name, group, login,
        server, config, module, goal, state), «Group» (all / a group / no group), «Show» (all / running / stopped / with
        problems), «Server», «Module»; «Start group» / «Stop group» — the group from the filter. Tabs: «All», a tab per
        group with running accounts («Starters · 5» — their maps, a click opens an account), own tabs — for accounts without
        a group (as before) and pinned ones; the × of an account's tab in a group only hides it (the account works), for an
        account without a group — as before (stop and close). «Sets ▾»: «Save checked as a set…» (a name and the config at
        start — or an own one for each), «Start «…»» (the set's config is written to the accounts, running ones switch at
        once, then logins with a pause), «Delete set…».
        The tabs by groups are the same in the manager and in the `orbit bot` window (`GroupedTabs`): the tab caption is
        «account · server» («acc1 · de1»), the tooltip — the pilot, group, config, goal or what it does, the state; the
        cards of «All» and groups are captioned the same way. In the `orbit bot` window the × of a grouped account's tab
        hides it; a group can be set there too — «More ▾ → Group…» on the account tab (the tabs of both windows are rebuilt
        at once). The «All» and group tabs have a light (2026-11-27): yellow if at least one account has no connection, else
        green if at least one is in the game, else gray. On a group tab in the manager — «Start group» / «Stop group»
        (2026-11-27); its × (2026-11-27): the group's accounts are in the game —
        a stop window (exit at a portal or base / close at once / cancel), then the tab closes — since 2026-12-02 only when
        all the group's accounts have left (before, at once, and the exits were not seen); nobody in the game — it closes at
        once. The stop captions («Exit at a portal or base», button tooltips, «Exit at a portal or base…») since 2026-12-02
        say it as it is: the bot exits at the nearest safe place — a portal or a base (`SafePlaces.nearest`), before it
        said only «at a portal»; it returns when an account of the group is started (from «Accounts»). `orbit manager
        --account …` starts accounts like the buttons: logins 15–45 s apart (before 5 s), accounts without a saved site
        session (a password login) last. Group names are in English, the five accounts — «Starters».
      - [x] a shorter account header (2026-11-26: too many buttons, unreachable in a small window): in view — «Pause» and
        «Stop/Start», the checkboxes «Enrichment» and «Skylab»; windows — in «Windows ▾» (Hangar, Totals, Enrichment,
        Skylab, Packets, «Refresh window data»), the client — in «Client ▾» (Watch, Play by hand; the button says
        «watching»/«by hand» while the client is open; «Client ▾» exists only where a client stands — on a Linux server it
        is absent, 2026-11-27; on Windows — the same open-source DarkOrbit Client 2.8.0 from
        `%LOCALAPPDATA%\Programs\darkorbit-client`, 2026-11-28, by consent; Bigpoint's official launcher is another
        program, it does not fit; «The client for all», 2026-11-28: no client — in the menu «Install client…» (`ClientSetup`:
        release 2.8.0 from GitHub, a SHA-512 check — for Windows and Linux by the release file, for macOS by an own sum: the
        release's sums for mac are outdated, the archive was checked against all 100 files of the installed client) and
        «Set client…» (`local/client.properties`); Linux only x86-64 — on ARM the client does not run, no menu; the game
        ports are ten ports of the session's port (`HandPlay.gamePorts`), not only 6001–6007 of GE1; the description for
        users is the README «Client»), the rest — in «More ▾» (Blocks…, Configs…, Reset statistics…). «More ▾ → In-game
        name…» (2026-12-02): a new pilot name (up to 20 characters, no spaces at the edges) is changed on the site as in the
        pilot's dossier — open `indexInternal.es?action=internalPilotSheet`, after 2–5 s `POST indexInternal.es` with
        `action=internalPilotSheet`, `subAction=changeUsername`, `userName` (site recon 2026-12-02), the answer
        `{status, message}` is shown in a window and written to the log (`orbit.auth.PilotName`, `PilotNameTest`); free, the
        login name does not change, the site allows a change about once per 48 h; only for a running account that has logged
        into the site. The game sends the new name as `NameChangeCommand` — `World` changes the ship's name.
        Without a window — `orbit.app.RenamePilot <account> <name> [fallback …]` (a login as in site recon, names in turn
        until the site accepts one). The groups are short and wrap to the next line whole: at 1600 px — one line, at
        900 px — two, nothing cut off; the proxy line and «Edit…» are separate groups, so at 380 px everything is visible
        (narrower — only the config choice is cut, ~330 px).
      - [x] «Account site» in «Client ▾» (2026-11-26; `HandPlay.site`): the account's site (hangar, Skylab, shop…) in the
        window of the official client — it has Flash for the hangar page — with the bot's site session
        (`--url …internalStart`, `--dosid`, the profile `local/client-site-<account>`), through the account's proxy; the bot
        keeps working. «Logout» is not let through (`orbit.sniffer.SiteGuard`): the client is always started with
        `ignore-certificate-errors` (`core.js`), so the relay itself accepts HTTPS to `*.darkorbit.com` with its own
        certificate (`local/site-guard.p12`, made by `keytool`), reads the request line and answers `action=externalLogout`
        as a 302 to the main page; the rest goes on to the site over TLS with a check of the real certificate, one request
        per connection (`Connection: close`). The game addresses are closed: the game will not open in this window (a login
        from there would knock the bot out). The game ports are not taken — site windows can be opened for several accounts
        at once and together with «Watch». Checked live anonymously: the main page 200, logout 302, CDN 200.
      - [x] «Client reward» (2026-11-26; `MiniClientReward`): the daily reward of the downloadable client (the window
        `miniclient_reward`): on login the server sends `MiniClientRewardInfoCommand{isClaimable, daysClaimed, rewardList}`,
        the button sends `MiniClientRewardClaimRequest{}`, the answer `MiniClientRewardDayInfoCommand{daysClaimed+1,
        isClaimable=false}` (a recording, claimed by hand). The bot claims the same way, in the same cycle and by the same
        account setting as Monthly Deluxe; the lines «Client reward: claiming/claimed — day N (how much × what)». While
        playing by hand — it does not touch.
      - [x] the «Packets» button (2026-11-26): the «Packet window» — the account's game packets live in both directions (←
        from the server, → from the bot): time, name, fields; a filter by name and text, «from the server»/«from the bot»,
        «without frequent» (movement, keep-alive, HP and shield, shots), pause, «Clear», the selected packet whole at the
        bottom, «Save…» — the shown lines as text into `recordings/packets-<account>-<time>.txt`. The journal
        (`PacketJournal`, the last 20 000 packets) is always kept, so what was before the window opened is seen too; the
        fields with session/password/dosid/token/key in the name are replaced by `***` both in the window and in the file.
        The window only reads.
        A file record (2026-11-27): while the file `local/record-<account>` exists, all the account's packets are also
        written to `logs/packets-<account>.log` (the same text, secrets hidden); the flag is checked once per 5 s — remove
        the file and the recording stops.
      - [x] the «Play by hand» button (2026-11-26; `HandPlay`): the account's game is handed to the official client without
        exiting — the bot is paused (`BotRunner.setPaused`), the connection is released without LOGOUT
        (`GameConnection.hold`: the socket is closed, a new login only after `release`), the ship stays on the map. The
        client (`ORBIT_CLIENT_APP`, else `../DO Client/DarkOrbit Client.app`, else `/Applications`) starts with the same
        site session: `--url` the game page, `--dosid` (as the client itself starts it, `client.js`), an own profile
        `local/client-profile-<account>` (a login in your ordinary client is not overwritten). The site — through SOCKS5 on
        the loopback, the game — `MAP *.prod.darkorbit.com 127.0.0.1` on ports 6001–6007 (`orbit.sniffer.HandRelay`), out —
        through the account's proxy (`verify()` before the start; no proxy — the client does not start, never directly). The
        client's packets go to the account window (the map, «Packets» opens itself) and to the recording
        `recordings/hand-<account>-<time>/` (`.dorec`, the session hidden). The leveling detour is skipped for this time. The
        client closed (or «Return to the bot») — the bot logs in again with the saved session. One account at a time (the
        ports are the same); busy ports (a sniffer is running) — a refusal with the reason.
      - [x] the «Watch» button (2026-11-26; a prototype): the official client shows the bot's game and can do nothing itself.
        The bot plays as usual, the connection is one — the bot's. The client starts the same way (the same site session, an
        own profile), but its game sockets land in the program's mirror (`MirrorServer` on 6001–6007): to the version and
        login it answers with the bot's login (`MirrorCapture`: the login head — version, answer, settings, UI — and the map
        as it is now, not its history: boxes, ships, mines, assets, portals, what exists (creation without deletion), the
        last state of every item and window, the last `MoveCommand` of every ship, the last text command of every kind —
        drones `n|d|<ship>` and ranks `n|t` per ship, keys `A|BK…` by code; what passes — shots, hits, HP, sounds,
        keep-alive, loot lines `LM` — is not stored (without `n|d` the client did not draw drones and their icons over the
        ship); at the end — a fresh `BeaconCommand` with the bot's ship's place now). Before, the whole history of the map
        was shown (17 387 packets), the client scrolled through it for half a minute, the ship stood at the entry portal.
        After that — everything the server sends the bot, live. The client's packets are read and thrown away.
        The client moves its own ship itself by its clicks, the server does not send its movements (a recording: one
        `HeroMoveCommand` at login) — the mirror shows the bot's move as a `MoveCommand` with the hero's id to the target of
        its `MoveRequest` (time — by speed); how the client takes it — to check on the first run. A map change:
        `ReloginCommand` goes to the client, it reconnects and waits for the bot's next login. The site — through the
        account's proxy, the game addresses are closed there (`HandRelay.siteOnly`). One client per program (the ports are
        the same) — together with «Play by hand».
      - [x] the «Totals» button (2026-11-20: the «Picked up» line did not show what was picked up — a detail window is
        needed, like «Hangar»): the window `InfoWindows.totals` — «Picked up» by kind (behemoth boxes, invoke, bonus, ore…
        and «Total»), «Loot» by item, «Income and activity» (uridium, credits, experience, honor, NPCs, cubes, repairs,
        deaths, spent); columns «Session / Per hour / Today», exact numbers, once per second. The «Totals» card stayed as it
        was (the same code draws it as the map — the map is frozen). The «Spending» tab (2026-11-20): how much ammo and
        rockets of each kind was used (`ammunition_*`) — per session, per hour and today (the «per cube» column removed by
        choice); counted by the item panel: the number became smaller — spent, larger (a box, a purchase) — not, a drop of
        more than 1 000 at once — the panel came anew, not counted (`Stats.ammoSeen`, in `local/today-<a>.json` — `ammo`).
        The «NPC» tab (2026-11-20): killed by kind (the name without the game's frame) — per session, per hour, the average
        fight (from choosing the target to death, like «Fight with …: N s» in the log; for a behemoth counted by uridium
        there is no length) and today, the «Total» line (`Stats.killed`, `killed` in `today-<a>.json`). The names in
        «Totals» (2026-11-20) are as in the client: from the game's texts `resource_items.xml` («Blueprint fragment
        («Zeus»)», «Shield SG3N-B02», «Nanocondenser», «EMP pulse»), `reference/maps/item-names-ru.json`,
        `scripts/update-item-names.sh`; on the map and in its cards the names are as before (the map is frozen). The «Gates»
        tab (2026-11-21): per gate — set, completed (per session and per hour), the average run (from entry to «completed»,
        after a death — from the new entry), deaths in gates, lives bought, extra energy and uridium spent and completed
        today (`Stats.gate`, `gates` in `today-<a>.json`). Energy and uridium are counted by the building window's answer to
        each spin: by how much they became less. Uridium counts no more than the spin's price (the rest of the difference
        went elsewhere); the price of bought lives goes to it too;
      - [x] a breakdown of «Totals» by live data (2026-11-24). «Today» overstated uridium, credits, experience and loot many
        times over (for one account — 399 thousand uridium instead of 118 thousand by the hourly summaries): a new login in
        the same program
        started a «run» from zero, while the world's rewards go for the whole time of the program's work — they were counted a
        second time. Now `DailyTotals` adds the growth of each counter separately (a counter fell — started anew, the whole
        new value), in `today-<a>.json` — one day total `today`; the old file with `runs` is read with a correction (the
        rewards of a new run are counted from the end of the previous run of the same program). The hourly summary is no
        longer lost when an account stops: the started hour is written at once (`HourlyReport.finish`). Mimesis boxes are
        named by NPC («Mimesis box: Medic» instead of «mimesis ai medic box»), the old names in day totals are carried over.
        In the «Totals» window the «Income and activity» tab opens first; in it and in the card — «Net uridium» (and «Net
        credits» in the window): earned minus spent, if anything was spent. The «Gates» tab: α, β and γ have one generator (a
        spin gives a part to any of the three, which — the server's answer says), so the energy and uridium of ABG spins are
        a separate line «ABG (α β γ)», not an expense of the gate on which the bot pressed the spin; the gate's line keeps the
        uridium of its lives. The columns — «Energy on spins», «Uridium spent»; in the ABG spin's status — the parts of all
        three;
      - [x] in the account header — under which IP it works (through a proxy or directly, the country); checked on two
        accounts with different proxies (each has its own IP, no connections bypassing the proxy);
      - [x] a reference on other bots (the sources of a common bot, the BL/behemoth/invoke profiles, trains) — in private
        notes, not in git.
      - [ ] rejected: to count as hostile a station of the own company at which we were hit (one case is not a rule).

## Stage 5c. Client-likeness and account protection (later)

A comparison with a common bot, 2026-11-11: that bot launches a real client (the server sees ordinary traffic), but has
no proxy per account (`USE_PROXY` is only a local HTTPS layer for a helper player). We have the opposite: a strict proxy
per account (no proxy — no login, DNS through the proxy), and the main risk is that we are not the real client.
The login and the map change are already checked against recordings (3.5), the in-game behaviour by timings — not yet.

- [ ] 5c.1 Timings in the game against a client recording: record 20–30 min of manual play (the sniffer) and as much of the
      bot on the same actions; `session-report` compares the distributions: the intervals between `MoveRequest`, the
      frequency of clicks and turns, the time from a box/ore appearing to `CollectBoxRequest`/`HarvestRequest`, from
      choosing a target to the attack, ammo and formation changes, item use, exit. Differences — fix the pauses.
- [ ] 5c.2 Service packets of the client that we do not send: by the same recordings compare the set and frequency of all
      types of outgoing packets client/bot (background requests, windows, settings, pings); the missing ones — repeat as
      the client does.
- [ ] 5c.3 No «inhuman» actions: an audit of all actions for a reaction pause (`ctx.pause`), instant turns and clicks more
      often than a human can, equal intervals without spread; a test for minimum pauses.
- [ ] 5c.4 The site as the client does it: the order of requests, headers, referer and cookies at login, a hangar change,
      the shop — compare with a browser/client recording; make no extra requests.
- [x] 5c.5 Proxies and accounts (2026-11-12):
      - [x] this proxy is already set on account X (the same host, port and login; the type does not matter): a mark in the
        account list and a warning on saving an account; the same external IP through different proxies — also a mark;
      - [x] the account's external IP and country (`ipinfo.io` through the proxy, the fallback — the IP from
        `api.ipify.org`) at every check before login and by the button, stored in `local/proxy-seen.json`; the country
        changed — a warning in the journal and window, the login goes on; the country is seen in the list;
      - [x] without a proxy — «direct — this computer's IP», several such — «one IP with …».
      - [x] check live that `ipinfo.io` answers through the proxy (the country in the list) — it answers.
      - A «wrong» country (2026-11-17): proxies of France and another country were set, and the program wrote NL. Not a
        program error — it shows the answer of `ipinfo.io`, and geolocation databases for data-center addresses disagree:
        the proxy address of one account (Clouvider hosting) — `ipinfo.io` NL/Amsterdam, `ip-api.com` TR/Istanbul; the
        proxy address of another account — both TR. The proxy seller and the game's site may see a third country by their
        own databases. The country is used: in captions (the account header «IP … (NL)», the account list, the check
        journal) and in the warning «IP country changed» (`IpHistory`, `OrbitMain.noteIp`; the bot does not stop) — it
        compares the answer of `ipinfo.io` with the previous answer of `ipinfo.io`, a dispute of databases does not affect
        it. Options: remove the country only from the captions, keeping the warning (the recommendation), or remove it
        completely together with the warning; showing two databases («NL / TR») was found excessive. Not done for now — the
        decision is postponed.
- [ ] 5c.6 Accounts not in sync: a shift of schedules and actions between accounts of one computer/proxy (do not log in,
      jump or farm the same thing in the same minute); no transfer of resources between own accounts.
- [x] 5c.7 The in-game check with boxes (`CaptchaTriggerCommand`, boxes in a circle, live 2026-11-12): the bot drops all
      actions and stands, the journal and the map in large type say «CHECK: collect 3 black boxes of 5, 40 s left», a circle
      on the map; passed/failed — into the journal, work goes on.
      - [~] 5c.7a Doing the check: boxes are laid out as the client does (`BoxCaptchaTrait.addBoxes`: one ring
        0.6–0.93 of the radius, black numbers 0, 1…, red ones from the end), the bot reads the task for 1.5–3.5 s, flies
        straight to the nearest box of the needed color and on the spot sends `CaptchaCollectRequest(number)`, the next after
        0.3–0.9 s, until N are collected (or all); boxes on the map.
        *Checked live 2026-11-12:* «all red (6)» with 2 black — numbers 2–7 in 8 s, passed, +5 SAB-50; the server takes
        numbers and does not look at the path. The time for «all» (3 came) is not seconds: do not show it and do not shorten
        the pause by it.
      - [ ] 5c.7b Track every check of all four types («N black», «all black», «N red», «all red»): by the journal — the
        task, the time, the collected numbers, whether passed. Passed live: «all red» (2026-11-12, +5 SAB-50), «all black»
        (2026-11-12 11:56, 2 boxes in 3.5 s, +10 SAB-50), «4 red of 5» (2026-11-12 11:59, in 5 s of 6, +1 000 credits). «N
        black» not seen yet. Watch especially whether the time is enough in «N of …».
      - [ ] 5c.7c Track rare cases (not in tests):
        - the ship outside the circle when the task came (the client limits movement to the circle —
          `BoxCaptchaTrait.getBoundedPoint`). *Seen live 2026-11-12 on an account:* on the way through 5-1 the ship flew out of
          the circle (`nav.stop()` leaves the last click), no boxes in 2.5 min. Now the ship stops at once, a click on a box
          again, after 4 clicks the box is collected from the spot; in the journal the position at the task and every repeated
          click. To check whether the server counts a box collected not on the spot;
        - the ship was destroyed during the check. *Seen live 2026-11-12 on an account:* the check hung on, the bot did not
          respawn. Now the check is cleared by death and a map change, the bot respawns;
        - reversed controls (`controlsMirrored`): with such a debuff the client reverses mouse clicks.
- [~] 5c.7d The other signs of trouble → stop: a kick, an administration warning, unusual server messages — the account
      stops, a journal line and a notification in the window.
      - [x] by the client's commands (`ServerCommands`, `ConnectionManager`): `KIK` (kicked), `ERR|3` and `ERR|41` (logged
        in from another place — the client disconnects and writes «doubleloggedin»), `A|STD|<text>` (a server line as plain
        text, not a key of the client's dictionary; in recordings of many hours not one — a person writes this way). The
        connection is closed without reconnecting, the schedule does not repeat the login, the journal says «Sign of
        trouble: …», the manager window pops up a warning with a sound. `ERR|1` (login failed) — as before, a retry with a
        new login;
      - [ ] look live at what comes on a kick and from the administration (the sniffer: not one such case);
      - [ ] the chat (messages of administrators and moderators — `DOChatUserVO.TYPE_ADMIN`) and mail
        (`UserMessageNewCommand`) are not read: the bot does not connect to the chat.
- [ ] 5c.8 Buy 2 static ISP SOCKS5 proxies (dedicated, unlimited, the country you normally play from; ~2–3 $ per IP per
      month), enter both accounts, check with the «Check» button.

## Map: design and features frozen (2026-11-17)
The map's design and features are frozen — **no changes, only with explicit consent**.
This is the whole account map and the «All» tab (`MinimapPanel`, the overlays, the «map only» mode), as of the commit with
this entry: the map itself (background, grid, zones, marks, captions, the ship's trail, the large name and the session
time), the game lines at the top, the state and action line at top left, statistics on the left and boosters on the right
in the middle (as in a common bot), at the bottom — the pilot's name, configuration, the HP and shield bars of the pilot
and the target, the pet above the pilot; fitting the manager window to the map at calm moments. With consent (2026-11-17)
the lines of another reference bot were added to the statistics: ship, «config 1 | formation», speed, invisibility. Any
change of the map (look, placement, what is shown) — first propose it and get consent, then do it.

With consent after the freeze (2026-11-17):
- the statistics is a table: gray captions on the left, values on the right, thin lines between groups (income per hour /
  hold and deaths / ship, config, speed, invisibility);
- the state line in a fight appends the ammo: «lasers: A-BL · rockets: PLT-3030» (outside a fight — as it was);
- in the action line a quest by name, not number: «Quest «Transformation Theory»: …»;
- the locator ring is drawn on the NPC near the locator's last point (up to 1 500 units; the chosen target first, else
  the nearest) — before, it stood at the server's point and lagged behind a moving target.
- «map only» on the full screen (the window maximized or a full-screen mode, mac and windows; 2026-11-20): the screen is
  wider than the map (16:9 against 1.6 : 1), before, the excess was cut at the top and bottom (on 1920×1080 ~240 points).
  A choice from «a card at the side / stretch / margins»: the map is stretched in width (`MinimapPanel.projection`,
  `fullScreen()`: `MAXIMIZED_BOTH` or a full-screen window — the mac's full-screen mode does not change the state),
  nothing is cut and there are no margins. The circles on the map (zones, the box check, mines, the attackers' circles) are
  stretched with it — ovals in their places, clicks are recomputed per axis; icons and captions are not stretched. In an
  ordinary window — as it was (the window's height fits the map).
- the game lines («You received …») on the maps of the «All» tab too (2026-11-20): by the cell's size, not the number of
  accounts — a cell from 560 × 350 points shows the last 2 lines, from 500 in height — 3, smaller — none (as it was);
  under the state line, in the same font as on the account tab.
- the maps of the «All» tab are drawn exactly as on the account tab (2026-11-21): the large map name and session time,
  4 game lines at the top, the captions of portals, players and the locator, the same fonts and block sizes; the small
  mode is gone (and the rule «lines by cell size» above). The differences are only in control: a click opens the account
  tab, no right-click menu, no orders by click and no hint about the menu, the «map only» mode does not apply.
- on the maps of the «All» tab and the group tabs in the state line instead of «In game» — the account's name in the bot
  and the server («acc1 · de1  ·  Palladium: …»; the state is the color of the dot), the line is wider (up to 85 % of the
  map) — 2026-12-02: after a login the card showed only the in-game nick, and it was not clear which account it was.

## Fixes 2026-11-17 (evening), not included in other sections

**Fighting and collecting — 1 to 1 as a common bot:**
- `AGGRESSIVE_FOLLOW` — only that bot's `modifyRadius`: a target below 25 % HP — radius × 0.75, on all maps (before, only
  in gates). The own chase in the «running» configuration and «aim where it flies» are removed; the chase is only the
  general setting «Chase» (`runModeChase`).
- At the map edge (radiation) — circling as that bot's `moveToAnSafePosition`/`getBestDir`: points beyond the edge are
  «not allowed», the direction turns around, the ship moves in an arc on the map's side. The rule of 2026-11-15 «at the
  edge I do not circle, I keep the distance from the center side» (the ship stood) is removed entirely.
- Boxes in a fight: `IGNORE_BOXES` acts only in a fight with this NPC (the 30 s at the place of its death are removed); to
  a box farther than three target radii — the patrol mode, nearer — the fight mode (`setConfig(box)` of that bot). The
  rest already matched (the collecting radius, priority and distance, < 25 % HP — without boxes, others' boxes, a full
  hold — without cargo).

**Exit from the game and portals:**
- on x-1/x-8 the server sends the portals of galactic gates and events (on 3-1 there are 7, company 0) — they are not
  taken for an exit: the bot flew to a gate portal and exited there; the portals are known by type (`designId`) as in that
  bot (`PortalTypes`: 2 α, 3 β, 4 γ, 5 δ, 53 ε, 54 ζ, 70 κ, 71 λ, 72 Kronos, 84 QZ…; 300/304/307/55 are new, not in that
  bot either) and are no longer written to the journal as «a portal without a name»;
- «exiting, I am being hit — first I fight back»: a shooting NPC is a fight that must be finished, and not less than 15 s
  until the new exit (before: after 0.1 s an exit again, a minute and a half in circles without a single shot, then an
  emergency drop).

**The locator:** the target is again in the locator's list after the death of the former one (a new invoke) — the bot
chooses it anew: the game does not send points until the target is chosen again (after the first killed invoke the
locator was silent). In the «Pet» tab in the target list the BL NPCs (Impulse II 175, Attend IX 176, Invoke XVI 177,
Mindfire Behemoth 178, Strokelight Barrage 266, Abide I 268, Barrage Seeker Rocket 159) — they are not in the client's NPC
table.

**Formation:** the config's formation is on the panel but unavailable (not bought) — the warning «The Heart formation is on
the panel but unavailable…»; before, the bot silently left the current one (palladium on two accounts: no «Heart», they
flew on «Moth»/X). Since 2026-11-22 the formation number from the server's answer is remembered only for formations that
are not in the number table (Moth = 9, Ring = 14…): another number for a known one is not an answer to this request, the
request is repeated. Before, after a connection drop the login sent the former Ring, the bot wrote «Moth = 14» and for hours
hit Devolariums on Ring, considering it Moth.

**The accounts' settings file (since 1.0.15):** `local/accounts.json` is shared by every account of the program. Seen live on
Windows: after the daily Trinity run the account's own config was not written back (the file was open for reading
elsewhere, and Windows does not replace an open file); the running account went on rightly, the next restart took the
Trinity config from the file and the ship stood idle with the day's free entry used. Now `AccountSettings` reads under a
shared lock and replaces the file under an exclusive one, `AccountSettings.update` reads, changes and writes as one step
(two accounts changing it at once lost one change before), a file held by another program is tried again 20 times 50 ms
apart, and `TrinityDaily.setBack` tries again every tick till the config is back — unless another one was chosen by hand
meanwhile. Use `update` for every new change of the file, not `load` + `save`.

**Order of the formation and the configuration (since 1.0.13):** on a change of situation (a fight over, a flight, a
repair) the formation changes first and the configuration after it: the request for the formation, its answer from the
server (about 0.1 s; at most 2 s are waited, `ShipSetup.FORMATION_FIRST_MS`), then the switch 1 ↔ 2. Before, the
configuration went first and the formation came 5.5 s later at best, because the server ignores a formation change for a
while after a configuration switch (Cubikon killed with Drill on configuration 1: configuration 2 at once, Ring seconds
later). The recordings show that a switch asked for by the client leaves the formation as it is (every client «S|CFG|n»
answered without `DroneFormationChangeCommand`), so the formation set first is kept. A formation that cannot change now
(its cooldown, not bought, not on the bar) does not hold the configuration back; it follows when the server allows.

**Numbers in settings:** «14 000» with an ordinary space or «14,000» was read as 14 (the field shows a non-breaking space) —
now spaces and commas between digits do not count.

**Quests** (details — `docs/recon/MISSIONS-100.md`):
- in the journal «Quest …: starting — condition n/m, where» and «condition done»; every progress step — in the «All» tab;
- the «Quests» card: the quest in work first, «▶ … now», a bar on the left, its condition highlighted, the others muted;
- «picked up» is written only if the bot itself asked for the box; a box that vanished earlier — «vanished before I took it»;
- cargo from an NPC without a named NPC (300011 «Duranium collector») — the simple NPCs of the nearest own map; 10 picked-up
  cargos without progress — the next own map; the journal has the condition's fields from the server. The config no longer
  decides the map (a work map 1-1 on a VRU account led to a foreign map, 10 deaths at the portal);
- the chain «100 missions»: the config «QUESTS Chain 100» (local: no types chosen, «First» — 122004 and 122007…122106).

**Open questions:**
- quests with a condition the bot cannot do (the Gamma gate in 122012 and others): now such a quest is not taken even from
  «First», and one taken by hand waits on the first impossible condition. Proposed: take «First» quests if the bot can do
  at least one condition, do what it can, skip the impossible ones (except «in order» quests — keep the `ordered` flag from
  `QuestCaseModule`), in the journal «a quest waits for you: …». Waiting for a decision.
- the rule «only from the «First» list» as a separate checkbox («QUESTS Chain 100» without chosen types looks like «take
  nothing») — proposed, waiting for a decision.
- deaths on foreign maps and at a portal are not handled separately — decided (such care about deaths is not needed).
- a hold «83 922 / 2 000» on one account — seprom in the hold, not in the sell list: a config question.

## Fixes 2026-11-18, not included in other sections

**The navigator** (invokes: at obstacles the ship passed slowly and stood for a second in the offender's circle):
- the next corner of the route is clicked 0.5 s of flight before the current one (not nearer than 150 — each ship has its
  own speed), and a clicked corner is no longer clicked again — the ship flies around an obstacle without stopping;
- before, to the next corner only if the straight line to it is free (`PathFinder.clear`): otherwise a corner was cut
  through a wall;
- to the journal — a stop on the way (standing longer than 0.7 s) and a navigator turn (more than 120° in 3 s, farther than
  800): where it stands, where and why it clicked;
- a station of the own clan, an allied clan or one with a pact is not avoided («Avoid enemy bases»), even of another
  company.
- walls before the server sent them (2026-12-04, an account on 3-BL: the route after a resurrection was built before the
  walls came and went through a long wall; both ways together): the server sends the map's walls, and last
  `POIReadyCommand` («all zones sent», 1–3 s after entering the map; `World.zonesReady`). While it is absent, the route is
  built by the walls remembered on this map earlier (`local/map-features.json`, `MapFeatures.zones`) — without a pause; on
  a map where the bot has not been yet, the navigator does not click until the server's walls arrive, but no longer than
  5 s (then it flies and writes «The server did not send the map's walls in 5 s — flying without them»).
- leaving a «soft» zone not through a wall (2026-12-05, an account on 3-BL: several times at one place through a long wall
  with the server's walls known). The cause — the «Avoid» zone of a break config, drawn over the wall on both sides: a
  ship inside it first leaves toward the nearest free point in a straight line, and the nearest lay behind the wall
  (journal: «61/45 → 74/53 … STRAIGHT LINE THROUGH A WALL»). Now the exit point (`PathFinder.nearestExit`) is the nearest
  free one whose straight line does not cross the server's wall (except a wall in whose margin the ship already stands).
  Also: the margin from a polygon wall is built by sides (a corner is shifted along the bisector of the neighbouring
  sides), not from the center of the figure — for a curved wall the center lies aside, and a thin wall shrank instead of
  growing; and the wall itself without a margin is checked next to the inflated one (insurance for figures of an unusual
  shape). A test on the real wall and zone of 3-BL.
- a destination inside an obstacle (a mine's circle, a wall, the config's forbidden zone; an enemy base — no, we fly to a
  portal at it): the ship at the free place nearest to it — «arrived», with the entry «Point … is in an obstacle … I count
  it as arrived» (2026-12-04, an account on 3-BL: a roaming point 300 from a mine, the ship stood 2.5 min at the edge of the
  circle and clicked «the ship does not fly to the click»). The roaming of the «NPCs and boxes» module does not take a point
  inside an obstacle — it chooses another (`Navigator.blocked`).
- wall diagnostics (2026-12-04, an account on 3-BL: twice through a long wall, the walls were known, the cause is not seen
  in the log): the ship by our calculation entered a wall — «Ship in a wall (by calculation) at …, clicks: …» with the 8
  last clicks (from where, to where, why, speed, «STRAIGHT LINE THROUGH A WALL» if the click's straight line crossed it);
  the server in a beacon sees the ship in a wall — «Ship in a wall (by the server): server …, ahead …; by calculation …,
  flying to …, speed …». The behaviour does not change.

**Skylab** (`docs/SKYLAB.md`): an order — by the hold of the ship switched to, no more than the hangar's capacity; a site
refusal — a retry with half; an interrupted visit is finished on the Skylab ship, not postponed for 3 h.

**Invokes under trains** (`docs/recon/INVOKE-ZONES.md`): the «head-on» flag, the Default «Blacklight Invoke Train
1/2/3-BL», disguise outside a fight.

## The config window: the module header and sections by groups (2026-11-19)

In the window it was not visible whether quests work, there were too many tabs and it was unclear what is where — the
sections are split into groups with selectors, as in another reference bot. There were 18 tabs in one row, all equal. Now
(`ConfigWindow`, `Section.Group`), the config files did not change:
- **the header**: «Module» and «Work map» above everything (they were in «General»), under them a line — what the module
  does (`GeneralSection.about`);
- **on the left a list of sections by groups** instead of a ribbon of tabs:
  - «Module» — only the section of the chosen module (Cubes, Behemoth, Palladium, Quests, Gates + Eternal gates, LoW,
    Mimesis); sections of other modules are hidden, their settings in the file are not lost; for «Kill and collect», «NPC
    kill» and «Collect»
    has no section of its own — a hint where things are;
  - «Fight and flight» — General, Attack, Collect, Pet, Safety, Zones;
  - «Alongside · with any module» — Season and quests, Dispatcher, Enrichment, Purchasing, Group; each has a dot ● on / ○
    off (`Section.on`, updated on a click);
- **quests are split**: «Quests» (the «Module» group, only with the «Quests» module) — which to take, what to do, the
  locator, numbers, the quest giver; «Season and quests» (`SeasonSection`, «Alongside», always) — a selector «Off /
  Alongside / Main module» (the last switches the module in the header to «Quests», «Off»/«Alongside» — back) and the
  checkboxes of passes and crafting for quests.

**Postponed (2026-11-19)**: «Enrichment» and Skylab, «Purchasing» and crafting were left as they were — Skylab inside
«Enrichment», crafting inside «Purchasing». Later — decide whether to split them into separate sections «Skylab» and
«Crafting» in the «Alongside» group or to merge the pairs.

### Simple and fine (2026-12-04)

Big sections are in two levels (`TwoLevel`): on top what everybody needs, under «▸ Fine tuning» (closed on opening) —
everything else. Nothing is removed, the keys in the files are the same.
- «Behemoth» (the style «Careful / Bold», docs/BLACKLIGHT.md), «Gates» (docs/GALAXY-GATES.md), «Eternal gates»
  (docs/EBG.md);
- «Safety»: on top repair from/to, respawn, a stop after deaths, whom to flee from;
- «Attack» (NPCs and boxes): on top ammo, rockets, the rocket launcher, «In a fight»; the NPC list under them, now higher;
- «Mimesis»: on top between runs, keys, EMAA-20 and its craft;
- «LoW»: on top helpers, how to pass, the entry, helpers after the start, the group size.
The texts a person sees (windows, journal, config check) — without the names of other programs and without v1/v2: own words
and checkboxes by their names in the window. There is no profile import button in the window (a chosen setting): the import
itself remained — by the command `configs import-profile <folder | profile.json>`.

### The «Default» folder by category (2026-12-05)

There got to be many program configs, so in the config window and in the config drop-down lists the «Default» folder is one,
and inside it subfolders: Farming (Cubikon, Palladium), Galaxy Gates (ABG, ABG Fast, Zeta, Kappa, Trinity, Fiesta, LoW), Eternal
Gate (EBG), Behemoth, Blacklight (Invoke, Invoke Train, Impulse), Mimesis; then «Leveling» and the user's folders. In a closed
list the chosen config is seen as «🔒 Default (program) › Galaxy Gates › name». The subfolder's name is translated. A
subfolder is a line `[Category]` in `orbit/config/defaults/index.txt`; in `ConfigStore` it is the folder «Default ·
Category» (`ConfigStore.categoryOf`), the windows draw it under the common «Default» (`ConfigWindow.reloadList`,
`ConfigBox.fill`). It is only display: the config's name is the same, accounts and «while waiting» call it by one name, the
folder does not affect work. The subfolders are closed for editing, like «Default» (`ConfigStore.isProgramFolder`).

## The «map only» mode: the cut top in the manager (2026-11-17)

**Why.** The map is always 1.6 : 1 (21 000 × 13 100). Under it there is room in the window: the window minus the title
(~28 points) and the tab strip (~30 points). In «map only» the map covers this room entirely, without margins
(`MinimapPanel.projection`, `Math.max(sx, sy)`):
- the room exactly 1.6 : 1 — the whole map, nothing cut;
- the room wider than 1.6 : 1 — the map is stretched in width, the excess is cut equally at the top and bottom;
- the room narrower than 1.6 : 1 — the sides are cut.

**When.** It depends only on the window's shape. The title and tabs are a constant ~58 points of height: the smaller the
window, the larger the share they eat. An example: a window 640 × 430 → room 640 × 372 (1.72 : 1) → the map needs a height
of 400, 28 points are cut, 14 at the top and bottom. In a large window the cut is hardly seen.

**Why it seems to be because of several accounts.** The window of one account (`MainWindow`, a bot start) fits its height to
the map (`fitToMap`). The manager (`ManagerWindow`, several accounts) does not. On the «All» tab the maps fit whole, there
is no cut. The tabs are in one row anyway (`SCROLL_TAB_LAYOUT`), they do not wrap.

**What does not fit:** margins at the edges; a cut of any part (top, bottom, sides, «a camera behind the ship»); a window
fitting that is noticeable when resizing. A variant without automation — a menu item «Fit the window to the map» — is
acceptable, but an automatic fitting is needed.

**Done (a chosen setting):** the manager fits the window's height to the map at calm moments — on turning «map only» on, on
going to an account tab, at start (`ManagerWindow.fitAtQuietMoments` → `MainWindow.fitOnce`), and never while the window's
edge is being dragged by hand. If you stretch the window to another shape yourself — the top may be cut again until the next
switch of a tab or the mode.

## Exit from the game only at an ordinary portal or at a base (2026-12-06, a rule)

The bot exits the game only at an ordinary portal between maps (type 1, `PortalTypes.plain`) or at a base — not at a gate
portal, Trinity (304), an event one or one of an unknown type (in recordings — 300, 306, 307, 51, 52, 55, 71 and others). An
exit in place (a ship change, palladium with `goPortalChange` off on 5-3) — only when there is no unusual portal nearby
(1 500, `BotRunner.specialPortalNear`), else — to an ordinary portal or a base; on pause (the ship is steered by hand) — in
place. The reason: an account on a cloud host after Trinity began a ship change at its portal on 3-1, and the exit did not go
through for 25 minutes in a row.
A refinement (2026-12-06): an exit in place — only on a map without a base (5-3) and without an unusual portal nearby;
where there is a base (x-1, 5-2 and others) — always to the base or an ordinary portal. The reason: an account on a cloud
host logged in for a ship change at gate portals on 3-1 (185/71, farther than 1 500 from them by the server's data), the
exit did not go through 8 times in a row, the bot closed the connection and after the login found itself at the same point
— in circles.

## Program load (2026-11-16)

**The rule: the load is always minimal.** The program must carry very many accounts on one computer, so every decision is
weighed by load: nothing heavy per frame, table row or second (files, configs, world snapshots — read once and keep; draw
only what is seen and no more often than the eye needs);
after a change that runs often — a measurement (the process's CPU and memory, on suspicion a thread snapshot or JFR).
Keep watching the load, record findings and measurements in this section.

- Memory (2026-12-06): a Windows laptop, 11 starters, 10.5 h of work — 1.8 GB for the process (before 1.3–1.5 GB), CPU 7 %
  of all cores. On Windows the program runs without `-Xmx` (the ceiling is a quarter of memory, 8 GB of 32), Java takes
  memory from the system and does not give it back; on Windows a JRE without `jcmd` is installed, what is taken is not seen
  from outside. So once an hour there is a line for the whole program «Program memory: heap in use … MB, taken from the
  system … MB, ceiling … MB; threads …» (`MemoryReport`, from the accounts' hourly thread, the first in a new hour
  writes). If «heap in use» grows hour by hour — a leak; if only «taken» grows — set a ceiling (`-Xmx`) with a margin over
  the taken amount. Do not set a ceiling blindly: too little — all accounts fall at once.

- A measurement 2026-12-05 23:20 (a build df8965e1, 7–9 min after the start — the JIT still compiles, whichever window look is
  open): Windows, 11 starters, 8 cores — 9–21 % of all cores, on average 12.6 %, ~1.1 GB (2026-12-02 before the changes: 6–21
  %, ~0.9 GB right after the start, ~1.4 GB after several hours) — at the previous level. A cloud host, 4 accounts, 2 ARM
  cores — 22–36 % of one core (11–18 % of all); by threads over 10 s: the window (AWT) 13 % of a core, each account
  (`bot-loop` + `game-*`) ~1.5–3 %, the JIT compiler 3.6 %; memory is not indicative (`-Xms4g` takes 4 GB at once). There
  is no earlier measurement on that host.
- [x] 2026-12-06: the Classic account screen's map went in jerks on a cloud host — a timer 10 times a second repainted the
      whole page (the «Ship» block, tabs, tables, journal), on 2 weak cores without a graphics card and through xrdp it
      could not keep up. Now the timer repaints only the maps (the account screen — 10 times/s, tiles — 4), the rest once a
      second with new data. Board: the account view's side panel is still repainted together with the map 10 times/s
      (`AccountView`) — can be reduced the same way if needed.
- A slow window on a cloud host seen through a remote desktop (2026-12-06): the host itself was idle (70–80 % of the CPU
  free, load 0.5 on 2 cores, no swap, garbage collection ≈ 20 ms every few seconds, all accounts working). The bottleneck
  was the remote desktop channel: ≈ 42 GB passed through its tunnel in about a day (≈ 1 MB/s without a break), 2.7 MB of
  screen pictures waited in the host's send queue, so every click waited behind them. The cause is the maps redrawn on
  screen (an account's tab or «All»): the remote desktop sends every changed frame. What helps at once: leave the
  accounts page (no maps) or minimize the window when not watching; 16-bit colour, no wallpaper and no font smoothing in
  the remote desktop client. A lower map frame rate under a remote desktop (2–4 instead of 10) would unload the channel
  but changes the frozen map — only with consent, not done.
- [ ] **To check (postponed 2026-12-05):** a measurement with running accounts after lightening the overviews (maps 4 times a
      second, the light mode, size S in Deck): the process's CPU and memory, by threads (window, `bot-loop`, `game-*`), with
      the light mode and without; a JFR profile of 5–10 min — hot spots in the bots themselves.

- [x] The window's memory leak: Java2D on macOS (JDK 21) draws through Metal, and with our map the graphics memory
      (IOAccelerator) grew by ~300 MB a minute and was not freed even by garbage collection — in several hours all of the
      mac's memory ran out (macOS complained about memory, the program hung). Through OpenGL the memory stands still. The
      launch script passes `-Dsun.java2d.metal=false` (`app/build.gradle.kts`).
- [x] Map drawing: the background (fill, the game's picture, dimming, grid, frame, the large map name) is drawn once into a
      picture and anew only when the size, map or background changes; the session time — live. The cards are simple
      rectangles (rounding 0), labels are clipped by the rectangle. It was 33–37 % of a core and ~835 MB, now 26–28 % and
      ~600 MB (a repeated recording, one window); the look did not change.
- A measurement on two accounts with an open map: the accounts themselves (`game-*`, `bot-loop`) — ~1.7 % of a core and
  ~45 MB of data for both, the window — ~30 % of a core and ~550 MB. Each next account adds ~0.5–1 % of a core and ~20–30 MB;
  the window costs the same (only the open tab is drawn; in «All» — all maps at once).
- [x] 2026-11-26, five starters on «Leveling MMO Quests»: the program took 80–90 % of a core, of which `bot-loop` — ~68 %, the
      computer got hot. The cause: `QuestsAlongside.adjust` on every config request by the module (many times per tick) built
      a full world snapshot (`World.snapshot` copies all tables), even when quests «alongside» are off or the module itself is
      quests. Now without «alongside» the config is returned at once, and with it the world is looked at no more than once per
      250 ms. The behaviour did not change. To check after a rebuild: `bot-loop` must fall to a few percent.
- A minimized window: ~2 % of a core instead of ~28 %, the bots work at full strength (in a minute no thread wait was late by
  more than 50 ms — macOS does not put the program to sleep); memory is not freed (~600 MB), but does not grow. The Mac must
  not go to sleep.
- [x] A minimized window on Windows (2026-12-02): the load did not fall — the «tab is visible» check (`isShowing`) of a
      minimized window stays true, and the maps (in «All» — all at once) were repainted 10 times a second. Now maps and cards
      are not drawn while the window is minimized (`MainWindow.onScreen`), and are updated right after it is restored.
- A measurement 2026-12-02 (11 accounts in one program, Windows, 8 cores): 6–21 % of all cores, ~1.4 GB. For comparison (one
  short measurement each): a native-image bot ~1.7 % and ~100 MB per account, a client-based bot ~12 % and ~800 MB per account
  (its own copy of the program with the game client for each account).
- Memory in long work (2026-12-02): right after the start ~0.9 GB for 11 accounts, over several hours it grows to a plateau of
  ~1.4 GB (Java keeps the memory it has gained in reserve, the window's journal is limited to 100 000 lines). We set no heap
  ceiling — by default it is a quarter of RAM (on 31 GB ~7.7 GB), and a slow leak would be seen late. The longest runs without
  a restart are a day or two. If work for weeks is needed (not needed yet): a ceiling `-Xmx3g` in the starters' launch and a
  record of the program's memory once an hour, a check after a couple of days.
- The native-image bot for comparison (by its design, not a measurement): a GraalVM native-image exe (no JIT), its own copy of
  the program with a window per account; ours is one program for all accounts.
- [x] A font leak on Windows (2026-11-16): in an hour the program reached 3.6 GB (the day before yesterday ~500 MB). In the
      heap — 517 000 `CompositeFont` with glyph caches (>2 GB, soft references — with a heap ceiling of 12 GB they are hardly
      cleared). FlatLaf's base font on Windows is composite with fallbacks, and every `deriveFont` into another style makes a
      new composite font; `Hud.font` did so on every frame (booster plates, card headings — a JFR profile). Now the Hud fonts
      are made once and kept. The native-image bot for comparison — ~95 MB per account.
- [x] 2026-12-05 (by consent, the map is frozen — only the frame rate changes, not the look): the small maps of the
      overviews («All», groups) are drawn 4 times a second instead of 10 (`ViewSettings.OVERVIEW_MS` 250 ms); the open
      account's map — still 10. **The light mode** (the «Light mode» checkbox in the manager panel, `ViewSettings.lean`,
      `local/ui.properties` `lean`, off by default): the overviews do not draw maps at all — instead a caption and a «Show
      maps» button; the journal under them stays; the account's map — on its tab. For dozens of accounts in one program: the
      window loads the computer almost like a minimized one.
- [x] 2026-12-05: the «Starter» choice read all embedded configs for every table row once a second — ~90 % of a core with no
      accounts in the game; now the starter config names are read once (`StarterChoice.leveling`).
- [ ] More can be done: a heap ceiling and the simple garbage collector (~−100 MB) — after measuring the peak on 5 accounts;
      extra frame buffers (~15 instead of 3–6).

## Decisions and local files (a survey, 2026-12-10)

**The rule (chosen):** a decision about an account is tied to the game and the site, not to this computer's files — a
machine changed, an account moved or a file lost must not change what the bot does. A file may keep what lives a short
time (a day, a few hours) or what the game tells only once; a decision that holds for weeks is read from the account.
Learned knowledge of the maps is not an account's decision and stays on disk.

Moved to the account (2026-12-10):

| File | What it decided | Now |
|---|---|---|
| `palladium-stage-<a>.json` | the palladium stage passed | the green keys and the Prometheus lasers owned every round (docs/LEVELING.md «Palladium: wanted or not»); the file keeps only the phase of a few minutes |
| `leveling-engines-<a>.txt` | the Nostromo's engines due | the site's hangars (`LevelWatch.enginesDue`); not read or written any more |
| `service-return.json` | the ship a cut Skylab visit goes back to | still kept; without it the account settings' start ship or palladium collect ship (docs/SKYLAB.md) |

Left on disk, with the reason:

| File | Lives | Without it |
|---|---|---|
| `trinity-<a>.properties`, `zeta-sunday-<a>.txt`, `calendar.properties` | a server day | the day's run is tried again; the game refuses what is done (no entries, no energy, the calendar already booked) |
| `promerium-trip-<a>.properties` | a 3 h pause | a new trip at once when the engines are low (the engines' own level decides the trip) |
| `buy-boosters.json`, `buy-no-effect.json` | 10 h, 24 h | a purchase could be made again after a restart |
| `revive-streak.json`, `ability-use.json` | a streak, an hour or a day | the count starts again |
| `today-<a>.json`, `quests-skipped-told.txt` | a day; the log only | statistics and log lines |
| `factions.properties` | the game tells it at each login | the starter choice offers the three factions till the first login |
| `hangar-holds.json` | the game tells it at a login on that ship | the order waits 15 s and uses the login's free room |
| `stock-<a>.json` | the game tells a resource only when it changes | unknown till it changes; whether the site lists these resources is not checked |
| spawns, portals, ore, givers, NPC maps, aggressive NPCs and their radii, quests seen, map features | learned, not an account's | learned again; the first hours are worse |
| `accounts.json`, `configs/`, `vault.bin`, `client*.json`/`.properties`, `update.properties`, the windows' files | settings | carried with every deploy |

## Features not built yet (a survey, 2026-12-06)

A survey of what common DarkOrbit automation offers and this bot does not (only behaviour, for planning). Already present
and therefore not listed: Dispatch, Skylab, enrichment and refining, Assembly crafts for quests and LoW, Trinity and its
upgrades, the login calendar, pet repair, groups and invitations, ore selling, ship changes, supply buying, rockets,
EMP/ISH, cloaking, gate spins, the Behemoth train roles.

**Invisibility in any config (2026-12-09, chosen; `CloakSettings`, `modules.cloak`)** — the «Collecting» tab's block
«Invisibility»: «Invisibility (CL04K) all the time except in combat» keeps a CL04K cloak on whatever the module (the runner's
`Cloaker`: not while the module fights or the ship shoots; its own attack takes it off; the kill and behemoth modules' own
use-cloak comes first — `BotModule.cloaksItself`), and «When it runs out»: «only turn it on» (`none`), «buy CL04K-XS in the
shop» (`buy`: `BuyWatch` adds one CL04K-XS at 0 charges even with the purchases off, at the shop's price of the
moment — premium and discounts change it — the «Buying» tab's uridium reserve kept) or «craft a CL04K-CPU and fit it at the nearest base» (`craft`: the behemoth's trip `CloakCare` with `CloakPlan(craft)`;
its base is now the nearer of the company's x-8 and x-1 by jumps, for the behemoth too — from the Blacklight maps that is
x-8 as before). As a reference collector's «buy cloak» and «auto cloak». Tests: `BotRunnerTest.theInvisibilityOfAnyConfig…`,
`BuyWatchTest.theInvisibilityOfAnyConfig…`, `CollectSectionTest`. The cloaks' offers are read from the shop's «Specials» tab (category `special`,
the purchase with that tab as the referer); the first live run found no CL04K-XS while only the ammunition page was read
(`ShopTest.theSpecialsTabSellsTheCloaks`). Cloaking on with a cloak left checked live. The shop's CL04K-XS is one invisibility that
starts at the purchase (nothing goes to the hangar or the item bar): an accepted purchase is done, no «bought, nothing came»
for it; it is bought only while the ship is visible and neither the module fights nor the ship shoots, at most once in
2 min, and after three purchases in a row the ship was never seen invisible, none more that run
(`BuyWatchTest.theShopsOneShotInvisibility…`).

**Modules (a farming mode each)**

| Feature | What it would do |
|---|---|
| Galaxy Trek dailies | do the day's Galaxy Trek missions for FTL keys — **done in part** (docs/GALAXY-TREK.md §8: list, mines, Permits, cargo; gates, GGEU, DSE/VoG not yet) |
| Hades gate | the Hades event gate |
| Astral Ascension | the Astral gate |
| Quarantine Zone | the QZ event |
| Hitac | the Hitac event boss |
| Deep Space Echoes | the DSE event maps (also needed by the Galaxy Trek DSE mission) |
| Gauntlet of Plutus, Vortex of Terror, Voyager's Ascent | event gates (VoG is also a Galaxy Trek mission) |
| Frozen Lab, Chaos Protegit, Spaceball | seasonal events (the Fiesta gate — **done**, not checked live: docs/FIESTA.md §6) |
| Strokelight | the other Blacklight boss |
| Player fight module, player hunter | fight enemies, hold a map |
| A general follow-the-leader module | today following exists only inside the Behemoth module |
| Clan battle stations | build, defend, destroy stations, change their modules |
| Unknown map explorer | open maps the account has not seen |

**Background features (beside any module)**

| Feature | Here today |
|---|---|
| Item upgrades (laser and generator levels in the Assembly) | none |
| The auction for every account | only in the leveling mode |
| A config switch while an event runs | none |
| Remote control (status and commands from a messenger) | none |
| An enemy tracker (who is where, who kills us) | partly (escape, offenders) |
| A pause after N deaths from one player | similar: stop when one player kills too often |
| Ammunition rules by situation | only per NPC in the table |
| Train coordination between machines | the accounts of one program coordinate inside it |
| Healing the group from a Solace | none |
| A statistics table | «Totals» and the hourly summary |

Suggested order: Galaxy Trek dailies; item upgrades; a config switch for events together with the event modules running at
the time; the auction for all accounts; remote control.

## Stage 6. Distributions

- [ ] 6.1 `jpackage`: `.exe`/`.msi` (Windows), `.dmg` arm64 and x64.
- [ ] 6.2 A headless start on a Windows server as a service/autostart.
- [ ] 6.3 A check on a Windows server (headless), on Windows with a GUI and on a Mac (GUI and headless).
- [ ] 6.4 The README: installation, the first start, updating the protocol after a patch.
      *Done when:* a clean install on a Windows server and a Mac by the README.

## Stage 7. Other modules

One by one, in the chosen order. Before each — an analysis of the options from `reference/astra-config.json`,
questions on non-obvious sections.
Candidates: GALAXY_GATES, LOW, HADES, QZ, TRINITY, events, REFINE, CRAFT, DISPATCH, QUEST_MODULE,
FOLLOW, INVITATION, SHIP_KILLER and others.

- [~] 7.1 LoW (group gates) — `docs/LOW.md`: an analysis of common bots' plugins for it and of other logs was made 2026-11-18; the
      module `LowModule` (a leader + helpers from own accounts, the relays in the common order, 3 Vagrants at the boss, helpers
      exit after the start) is written from the client's packets, without a live check.
      *Next:* a live check by the plan `docs/LOW.md` item 10 (the main account + two new ones): a sniffer recording of one
      entry, a fix by the recording, then the whole LoW and every function by the list.

## The login calendar (2026-11-20)

The reward of the login calendar (now the Mimesis calendar of 11–25.11) is lost for a missed day. A reference bot marks the
day with a request to the site right after login (`flashAPI/dailyLogin.php?doBook=1`, the method `claimDailyLoginRewards`,
without a setting); another does it by plugins: a closed plugin `CalendarBonus` (the calendar window in the game, the
«Claim» button, up to 3 attempts; off in some profiles, on in the invoke profile) or a `DailyLogin` plugin (a request to the
site once per 24 h). The official client in our recordings of 09.11 did not send the calendar's game packets
(`DailyLoginRewardDayRequest`, `DailyLoginClaimTodayRequest`).
- [x] Done as a reference bot does it: `orbit.auth.DailyLogin`, `OrbitMain.watchCalendar` — 30–90 s after login and after
      every midnight by the server (Europe/Berlin) a request through the account's proxy; the marked day is in
      `local/calendar.properties`; an answer other than 200 — a retry in 30 min. The «Calendar» checkbox in the account
      window (on by default).
- [x] Checked live 2026-11-25/26 on six accounts: the site answers `{"success":true}` (the day is marked now) or
      `{"isError":1,"error":{"message":"Already booked today"}}` (already marked earlier); after the server's midnight
      (00:01–00:04 Berlin time) running bots marked the new day themselves, without a restart.
- [x] The bot tells the answers apart: «Login calendar: the reward for <day> claimed» / «…was already claimed earlier» — into
      the «Journal» (the «Loot» topic); another site error — a warning and a retry in 30 min. Before, the line went only to
      «All», so it was not seen in the window's journal.
- [x] The second calendar is the in-game **Monthly Deluxe** (the window opens itself after entering a map). It is not a site
      login: on every login the server sends `MonthlyDeluxeInfoCommand` (the month's rewards; `timeToPassEnd` — how many
      seconds until the pass ends; `dayInfoCommand`: `isClaimable`, `today`, `daysClaimed`), the client's «Claim» button
      sends `MonthlyDeluxeClaimRequest` with no fields (client 2026-11-04: `MonthlyDeluxeUIData`, `MonthlyDeluxeMediator`).
      The button exists only with a bought pass (`timeToPassEnd > 0`), without it — a «Buy» button. A closed plugin
      `CalendarBonus` (the package `monthlydeluxe`) of a common bot claims it the same way. An account on 20.11 had no pass
      (`timeToPassEnd` < 0).
      Done: `orbit.app.DeluxeCalendar` (by the packets from `WorldFeed`, the thread `deluxe` next to `calendar`): a pass
      exists and `isClaimable` — sends `MonthlyDeluxeClaimRequest`, no more than once a minute and no more than 3 times per
      calendar day; into the «Journal»: «Monthly Deluxe calendar: claiming the reward of day N» / «…the reward of day N
      claimed» / «…no pass — nothing to claim» (once per start). The same «Calendar» checkbox in the account window.
- [ ] To follow and check live:
      - Monthly Deluxe on an account with a pass: the journal says «claiming» and then «claimed», the day is marked in the game
        window; if after «claiming» the server did not send `isClaimable=false` — look at what it answered (record the
        client's click with the sniffer);
      - in the game (the calendar window) the day is really marked and the reward came — on one account, then on all;
      - after the server's midnight a running bot marks the day again, without a restart;
      - the checkbox off — no request;
      - if the site does not mark the day — a fallback: the game packets `DailyLoginRewardDayRequest` /
        `DailyLoginClaimTodayRequest` (first record with the sniffer whether the client sends them when opening the calendar).

## The craft reference (2026-11-25)

`docs/CRAFT.md` — all the Assembly recipes the client knows (634: ships, designs, drones, equipment, modules, ammo, upgrades
by level, resources, the pet): what it gives, the price of one assembly, the time, when available and how many times.
Below — every ingredient: where to get it (NPCs and maps, gates, boxes, collectors, events; links to sources; weak ones are
marked «not exact»), in how many recipes it is needed, whether it can be assembled. Generated by `tools/craft_doc.py`
(`scripts/update-craft-doc.sh`): the recipes from the client's `ItemDataProvider.as`, names and short effects from
`resource_items.xml`, sources — the manual `reference/craft/sources-en.json`. It changes nothing in the bot.

## Stock: boosters and diametrion (2026-11-25)

For Plus ships (`docs/CRAFT.md`: a ship, 1 mln uridium, 500 indoctrination boosters, 2 000–3 250 diametrion) `StockBook`
watches the boosters and diametrion in the account's stock: every change is a journal line «Stock: <resource> <was> →
<became> (±N)» (the «Rewards» captions), the last value with the time — in `local/stock-<account>.json`. The game names a
resource's quantity only when it changes (`InventoryItemUpdatedCommand`; at login there is no stock — the recordings of 12.11
and 14.11), so until the first change after the first start the quantity is not known. What came (collectors, boxes, NPCs)
is already counted in «Totals» → «Loot» by the rewards journal; there is no separate tab (a chosen setting). By the bots'
logs diametrion comes with the collectors' rewards (+2…+22), boosters never came.
Where else diametrion comes from and how Plus ships are made (gates, gates through the dispatcher, retrievers; BL boxes give none):
`docs/PLUS-SHIPS.md`.

## The quest reference (2026-11-25)

`docs/QUESTS.md` (the contents, special cases, the NPC table) and `docs/quests/<series>.md` — all the quests the client names
(2 303 without 70 stubs), by number from 0: type, level, what to do, reward, where and how, where the data is from. The
conditions and rewards from the server (`local/quests-seen.json`, 134 quests) are more important than the wiki; the rest is
`reference/quests/research-en.json` (the fan wiki, the forum, a Japanese fan wiki for old quests of 2011–2012; searching all
quests is a chosen setting), without data — 973. Special cases and NPCs (who comes out of whom, who is only at an escort/BL,
what drops) — `reference/quests/npc-notes-en.json`, the NPC maps — `reference/maps/npc-maps.json`, resource drops — the
craft sources. English names — `reference/maps/quest-titles-en.json` (`update-quest-titles.sh en`). Generated by
`tools/quest_doc.py` (`scripts/update-quest-doc.sh`, copies of `quests-seen.json` of other machines — as arguments). It
changes nothing in the bot. The server's condition codes by `QuestConditionModule.as` (22 ammo, 51 cargo boxes, 72 ammo
upgrade with ore, 80 gates, 85 take from Assembly, 89 use an item, 95 Season Pass quests, 97 during an event) are taken into
account in the data. In the bot (`QuestTexts`) all the client's codes are now in words: 22 «fire laser ammo / rockets», 72
«upgrade lasers with ore (promerium)», 80 «pass any of the gates», 89 «spend <item>», the rest — by their kind; «condition
N» remains only for a code the client does not know.

- The game's events by month and what of them is for bots — docs/EVENTS.md (December 2026 compiled 2026-12-01).
