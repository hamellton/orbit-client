# my-bot

Packet bot for DarkOrbit (Java 21, Gradle Kotlin DSL, multi-module). Personal use only.

Status: Stage 2 done; stage 3 in progress (login, game connection, vault, client-like startup). See `docs/PLAN.md` for the full task list and
`docs/recon/` for protocol findings (`REPORT.md` = stage 0, `STAGE1.md` = live traffic,
`STAGE3.md` = website login, client startup sequence, world model).

## Hard rules (user's rules, 2026-12-06 — never break, never relax without the user's explicit word)

1. **English only in every tracked file**: code, identifiers, comments, log and status lines, tests, configs and their
   descriptions, docs, README, scripts, generated references, commit messages. Russian and Ukrainian exist only as
   translations (`world/src/main/resources/orbit/i18n/*.json`) and as data the code parses or must recognise (the game's or
   the site's own texts, names saved by older builds, the languages' own names). Replies in the chat stay Russian.
2. **No quotes of the user** anywhere: no «the user said …», no dated quotes, no paraphrased wording attributed to the
   user. A decision the user made is stated as a plain fact in neutral words ("chosen setting", "required behaviour")
   with no quotation.
3. **No names of other bots, tools, plugins, their authors or modules** in tracked files or commit messages (no product
   names of third-party bots, their plugins, profile names or module names). This is our own bot: describe behaviour
   abstractly and correctly ("a common approach", "a reference behaviour", "observed in live play"). Third-party material
   may be studied locally (below) but is never named or cited in the repository.
4. **No mentions of the user's accounts, machines or people**: no account names, logins, player names or ids, no "VPS",
   "friend", "Oracle", "laptop", server-of-account labels used as identities, no dates tied to a person's actions.
   Write "an account", "a live run", "a test machine", "in live play" instead.
5. **Abstract, correct descriptions**: say what the code does and why in general terms; a live observation is described
   by what happened, not by whom or where.
6. Before every commit, scan the staged diff for rules 1–4 (`scripts/check-neutral.sh`); a finding blocks the commit. How the check works, the
   `neutral-ok` marker and cleaning the history: `docs/NEUTRAL.md`.

## Rules
- Third-party reference material lies in `vps-copy/` (not in git, with `vps.txt`) and notes in `docs/private/` (not in
  git); they may be studied for facts and logic. Never copy code wholesale, never copy credentials, never name or cite
  them in tracked files (hard rule 3).
- Do not touch binaries in `../DO-files/lib` and `../DO-files/plugins`.
- The English text is the translation key (`orbit.app.I18n.t("…")`, `docs/I18N.md`); Russian and Ukrainian are
  translations in `world/src/main/resources/orbit/i18n/` (`ru.json`, `uk.json` for the windows, `log-*.json` /
  `log-templates-*.json` for the journal and status lines, shown by `I18n.phrase`). The windows show English by default,
  Ukrainian or Russian by choice; log files are English.
- Document every change of behaviour, UI, logs or configs in `docs/` (the topic's file, else `docs/PLAN.md`) in the
  same commit as the change, not later.
- Commit small and often without asking; never push unless asked.
- Git: development happens on `dev` (base branch); `main` is updated only on request.
  Remote `origin` = `git@github-hamellton:hamellton/orbit-client.git` (personal account, private).
  Repo-local identity `hamellton <hamelltonn@gmail.com>` — never commit here with the work email.
- Never log passwords, dosid, sessionID or keys.
- Interface changes: every feature and fix goes into all three looks (Classic, Board, iBot), both themes (dark, light),
  all three languages (en key + ru + uk), every window way (show all, map only, small and low windows, the iBot window)
  and both macOS and Windows — unless decided otherwise, which is noted. Go through the checklist in `docs/UI.md` §2
  before every interface commit; what is left out or not checked live goes to `docs/UI.md` §4 "Open" with its reason,
  and the day's changes and the problems met go to its journal.
- Load: the program must stay as light as possible, to run very many accounts on one computer. Every change is weighed
  for its CPU and memory cost: nothing heavy per frame, per row or per second (read files, configs, snapshots once and
  keep them; draw only what is seen, as rarely as it still looks right); after a change that runs often, measure the
  load. Notes and open checks: `docs/PLAN.md` "Program load".
- Stable point: tag `stable-2026-11-25` (295d027) — the build before the leveling mode work. The leveling work must not
  touch what worked before it: everything it adds is for the leveling mode only (its configs, `orbit.bot.level`,
  `LevelWatch`/`AuctionWatch`, settings off by default); a fix to shared code only with a reason in docs/LEVELING.md
  "Isolation".
- The map (`MinimapPanel`, its overlays, map-only mode) is frozen: change its look or behaviour only with explicit
  consent (`docs/PLAN.md`, "Map: design and features frozen").

## How the system is built
- **Decisions come from the game and the site, not from this computer's files.** Whatever holds for weeks (a stage passed,
  a goal reached, which ship is the account's own) is read from the account each round: its items, counters, hangars,
  settings. A local file may keep only what lives a short time (a server day, a few hours, a phase of minutes), what the
  game tells only once, or learned map knowledge. A changed machine, a moved account or a lost file must not change what
  the bot does. Survey and table: `docs/PLAN.md` "Decisions and local files".
- **A rule is a count of the account's own state, so a later action cannot break it.** Example: the palladium stage counts
  keys already turned into lasers as keys held, so crafting never sends the account back. Before adding a "done" flag, ask
  what the game shows when it is done and what spending or crafting later does to that.
- **Targets and prices are data, not code.** Numbers a decision depends on (laser count, keys per laser, reserves,
  thresholds) go into `plan.json` or the config, with their meaning in the docs.
- **Fix the cause, not the symptom.** A fix that only lowers the chance of a bug (a timer, a retry, a blind press) is not
  a fix. Find why it happens. Read the logs and recordings. Study how reference behaviour solves it (studied locally,
  never named). Keep the fix isolated, so behaviour that worked before stays as it was.
- **One odd event is no rule.** A new rule, threshold or exception from one case is proposed to the user first, with the
  evidence.
- **Analysis is documented too.** Every finding goes into the topic's doc with its numbers, in the same commit as the
  change, or in its own commit when there is no change. Findings are live measurements, comparisons, causes found or
  ruled out, and options left open. Write in neutral words (hard rules).
- **Releases and machines.** A hand build must never stop a machine from taking releases. A release is published only on
  request (`scripts/release-server.sh publish`). After a release, watch every machine until it runs the new version with
  the same accounts back in the game, and record the result in `docs/UPDATE.md` / `docs/RELEASES.md`. Any restart or
  update asks accounts out only on an ordinary map, never in a gate or another instanced run, and waits for
  "Sessions ended" before the process is closed.

## Tools
- JPEXS FFDec: `~/tools/ffdec-26.4.0/ffdec.jar` (CLI: `java -jar ffdec.jar -help`).
- JDK 21 (Temurin) for the build; JDK 17 also installed.

## Modules
- `net` — framing (uint24 length), downstream LZ4 envelopes (`DOB3`/`DOL4`, CRC32), `.dorec` reader.
- `protocol-gen` — generator: `reference/protocol/{meta,packets}-*.json` → Java sources (newest meta wins).
- `protocol` — runtime (`PacketInput/Output`, rotations, `PacketCodec`, `ProtocolOutdatedException`) +
  generated `orbit.protocol.gen.*` (build output, not in git). Generated classes mirror client
  inheritance; field codecs are static `writeFields/readFields` to replay `super.write`.
  Test fixtures: every earlier wire (`versionHash`) generated into `orbit.protocol.old.b<build>` (`Legacy`);
  `Recorded` reads a recording by its own build and turns packets into the current classes by field names.
- `secrets` — encrypted account vault `local/vault.bin` (AES-GCM, PBKDF2 master password,
  `ORBIT_MASTER_PASSWORD` for headless; or no master password — `Vault.openWithoutPassword`, set/removed by
  `Vault.setPassword`, the manager's «Master password…», `vault password [--none]`), `SecretMask` + logback converters,
  `vault` CLI.
- `auth` — website login (`AuthClient`), `AccountLogin` (per server: its saved dosid, else another server's
  dosid + the site's server switch, the password last; stores every new dosid). Accounts `name@server`.
  `DailyLogin`: the login calendar booked on the site (`flashAPI/dailyLogin.php?doBook=1`) once a
  server day (Europe/Berlin) by `OrbitMain.watchCalendar`; claimed days in `local/calendar.properties`, off per account.
  `orbit.auth.proxy`: per-account `ProxyRoute` — own SOCKS5/HTTP CONNECT `ProxyConnector` (proxy resolves
  names) for game sockets, `LocalProxy` loopback relay for `HttpURLConnection`/`HttpClient`, `verify()`
  before every login (no proxy reachable = no login, never direct). `ProxySpec` (parsing) is in `secrets`.
- `world` — map model from server packets (`World.apply`) and own `MoveRequest`s (`applyOutgoing`);
  immutable `WorldSnapshot` with interpolated positions. Hero is dead-reckoned, beacons only fix jumps.
  `orbit.world.maps`: `MapCatalog` (sizes from client maps-config, portal graph from known map facts,
  `reference/maps/*.json` bundled as resources), `ZoneGeometry` (POI zone point tests).
- `config` — named bot configs `local/configs/[<folder>/]<name>.json` (names unique over folders; read-only program
  defaults in folder "Default" from `orbit/config/defaults/`, copied to be changed) (`BotConfig`, schema version +
  `Migrations`), `ConfigStore`, `ConfigCheck` (pre-start checks), `AccountSettings` (`local/accounts.json`: config and
  `Schedule` per account), profile import (the user's own profiles of another format → `BotConfig`), `configs` CLI.
- `game` — game connection (`GameConnection`), client-like `StartupSequence` (cold start vs map change,
  checked against recordings by `StartupSequenceTest`), `ClientProfile` (UI state replayed from a
  recording: `client-profile` → `local/client-profile.json`), `game-check` live tool.
- `bot` — the bot: `BotRunner` (safety, revive, pet, buying, travel to the module's map) and the modules
  (`orbit.bot.mod`: `KillModule` kill & collect, `CubikonModule`, `BehemothModule` Mindfire Behemoth on the BL maps —
  timers in `SpawnMemory`; train styles `modules.behemoth.trainStyle` "v1" (none = the restore point
  `best-2026-11-20`) or "v2" (offenders, backing out of circles, pushing through by the locator); roles in a train
  (`role` SOLO / LEADER / FOLLOWER, follow list, player-fight support), defaults "Behemoth Careful", "Behemoth Bold",
  "Behemoth Train", "Behemoth Follow", "Behemoth Train Follow", "Behemoth Leader", `docs/BLACKLIGHT.md`; `PalladiumModule`, `QuestModule`
  (season: cargo boxes, `QuestCrafts` cheap crafts for built-recipe conditions, meta missions never rerolled;
  `QuestsAlongside` = `modules.quests.alongside`, passes and crafts beside another module); fights by `Attacker`).
  `GateModule` galaxy gates (`docs/GALAXY-GATES.md`; the fast way `GateFast` by the tick `modules.gate.fast`, default
  "Galaxy Gates ABG Fast", §15; ζ, κ/λ/Kronos handlers, `ZetaChromin` the Zeta chromin farmer, §12); `Enricher`,
  `SkylabCare`, `ServiceVisit` lab enrichment and Skylab ore, also by a visit to the account's service ship
  (`docs/SKYLAB.md`).
  `orbit.bot.level` the leveling mode (docs/LEVELING.md): `AccountState` from the site (`SiteHangars`), `LevelPlan`
  (bundled `plan.json`), `Advisor` (first goal not done, what it would buy); runs as the app's `LevelWatch` only on
  configs of the read-only folder "Leveling" and logs to `logs/leveling-<a>.log` alone (logger `orbit.level`, not in
  the window).
  `EternalGate` the Eternal Blacklight gate (EBG): CPU on a BL map, runs, brake, boosters (`docs/EBG.md`).
  `LowModule` the LoW group gate (map 200, docs/LOW.md): the leader gathers own accounts on x-3 and jumps first, the
  relays in a fixed order, targeting at the Century Falcon leaving 3 Vagrants, the helpers out after the start
  (`LowBoard` = the accounts' word to each other in one program; `BotModule.restRequest` = out of the game till woken;
  the leader's config lists helper accounts he starts himself through `AccountRunner` = `LowBoard.Crew`, docs/LOW.md §11).
  `MimesisModule` the Mimesis Mutiny escort (docs/MIMESIS.md): the run round the EM Freighter with an NPC table, the
  automation round it (keys farmed between, x-1 before the hour by the server's `PayloadEscort*` times,
  EMP/ISH/leech/Solace/Solaris, HP Link, EMAA-20 and its craft); escort maps are `GateCatalog.instanced` like gates.
- `app` — the bot application `orbit`; without arguments the account manager (`ManagerWindow`: master
  password in `VaultDialog`, accounts add/edit/remove with proxy check, start/stop each or all through
  `AccountRunner`, a tab per started account; three looks over the same manager — Classic `orbit.app.gui.deck`
  (default), Board (the original manager), iBot (Classic in a narrow window) — two themes `Theme`; map of the code and
  the change checklist: `docs/UI.md`). Otherwise modes (FlatLaf window that fits any size: per account a header with a
  live config switch, the minimap on the game's own pictures, cards beside or under it, the log; "All"
  grid; `MainWindow.snapshot` renders it offscreen; modes bot / observe / replay / render; `--headless`). Logging config
  `orbit/app/logback-app.xml` (masking, `logs/orbit.log`, per account `logs/orbit-<a>.log` and the journal
  `logs/journal-<a>.log`, daily rotation to `logs/archive/`).
  `orbit.app.log`: `LogStore` folds repeats (×N), `LogRules` gives a line its subject and journal flag; `LogPanel` is the
  window's log (Journal / All / Problems, subjects, account, period, search); `HourlyReport` logs "Summary" each hour,
  `MemoryReport` the program's memory each hour. Buttons "Hangar", "Totals" (`InfoWindows.totals`: picked by kind,
  loot, income — session / per hour / today), "Skylab", "Enrichment" open windows per account.
  `orbit.app.update`: the bot updates itself (`Updater`: signed manifest, archive, an install script swaps `lib`/`bin`
  and starts the same accounts again; after a game patch and to a newer release), `docs/UPDATE.md`.
- `sniffer` — SOCKS5 + direct-port relay, session recording, `session-report` tool; uses generated classes.

## Build
Gradle needs JDK 21 (`export JAVA_HOME=$(/usr/libexec/java_home -v 21)`; the default `java` here is 17).
- `./gradlew test` — all tests.
- `./gradlew :sniffer:installDist` — builds `sniffer/build/install/sniffer/bin/{sniffer,session-report}`.
- `./gradlew :app:installDist` — `app/build/install/orbit/bin/orbit`. The launcher passes `-Dsun.java2d.metal=false`:
  Java2D's Metal pipeline leaks graphics memory drawing the map (~300 MB/min) — load notes in `docs/PLAN.md`.
- `scripts/release.sh publish <commit> <version>|watch` — the release builder for the bot's own updates (signed manifest,
  served archive; versions «major.minor.patch» with a hidden sequence number; `watch` republishes the current version's
  commit with a new protocol as the next patch version after a game patch): `docs/UPDATE.md`, versions in `docs/RELEASES.md`.
- `scripts/release-server.sh setup|sync|publish <patch|minor|major|X.Y.Z>|backup|status|open-port|move` — the release server
  from here: everything it runs is in `deploy/release-server/`, this setup's host, key and state in
  `local/release-server/` (not in git); a move to another server is one command (`docs/UPDATE.md` §4–6).
- `scripts/check-neutral.sh [--staged|<paths>]` — hard rules 1–4 scan (other bots' names, account/machine words,
  Cyrillic outside translations and parsed data); run before every commit.
- `scripts/sniff-session.sh [--observe]` — sniffer (or the bot window in observer mode) + official client (direct mode
  via `--host-resolver-rules`). Terminals inside VSCode set `ELECTRON_RUN_AS_NODE=1`; the script unsets it.
- `scripts/update-maps.sh` — refresh `reference/maps/maps.json` from the client's maps-config.
- `scripts/update-npcs.sh` — refresh `reference/maps/npcs.json` (game NPC number → name, 13 = Cubikon)
  from the client's embedded `game.xml`; the pet locator's targets are these numbers.
- `scripts/update-quest-titles.sh [lang]` — refresh `reference/maps/quest-titles-<lang>.json` (quest titles from the
  client's `resource_quest.xml` on the CDN; the server sends none).
- `scripts/update-item-names.sh [lang]` — refresh `reference/maps/item-names-<lang>.json` (item names as the client
  shows them, `items_<lootId>_fullname` from `resource_items.xml` on the CDN; `orbit.world.ItemNames`, the Totals window).
- `scripts/site-recon.sh [account]` — read-only site recon (shop tabs, auction, hangars) → `local/recon/<date>-<account>/`.
- `scripts/update-items-doc.sh [recon dir]` — regenerate `docs/ITEMS.md` (shop with prices, hourly auction lots, the
  account's hangar) and `docs/items/*.md` (every item the game names, where it is sold) from the latest recon.
- `scripts/update-craft-doc.sh` — regenerate `docs/CRAFT.md` (every Assembly recipe from the decompiled client's
  `ItemDataProvider.as`, names from the game's texts, where each ingredient comes from in `reference/craft/`).
- `scripts/update-quest-doc.sh [quests-seen.json ...]` — regenerate `docs/QUESTS.md` + `docs/quests/*.md` (every quest
  the client names, tasks/rewards from the server's `local/quests-seen.json` first, else `reference/quests/`).
- `scripts/update-protocol.sh [--force]` — after a game patch: download swf, decompile selected
  packages, parse, validate, diff, regenerate, build. Logic in `tools/update_protocol.py`.
- `scripts/update-protocol-doc.sh` — then regenerate the game protocol reference `docs/api/protocol/` (every packet:
  id, direction, fields on the wire, rotations, modules, constants, where the bot uses it, how often seen in
  `recordings/`; `tools/protocol_doc.py`, `tools/ProtocolSeen.java`). The site's HTTP API: `docs/api/http.md`.
- `RecordedTrafficTest` reads `recordings/` (local only) and requires byte-exact round trips.

## Protocol facts worth remembering
- Flash ignores the browser proxy; game sockets are captured only by redirecting `*.prod.darkorbit.com`.
- A cluster's game servers share one IP with ports 6001–6007. Map change = `ReloginCommand` + reconnect.
- `super.write` writes the parent's id again before the parent's fields.
- Website login is protected by hCaptcha; ~4 password logins in a few minutes trigger it per IP.
- The site's CDN sets `acw_tc` with `Max-Age`; `java.net.CookieManager` then emits RFC 2965 cookies
  (quoted values) and the site rejects `dosid` with `loginError=95`. `HttpSession` builds the header itself.
- The site gives every visitor a `dosid`; only the game page (flashvars) proves a login.
- A dosid opens only its own server. Servers of a login: `POST ajax/instances.php command=getInstanceList`;
  each entry links `GameAPI.php?req=…` (base64 PHP: `portal.loginByCryptId` = pilot exists,
  `portal.addInstanceByCryptId` = would create one — never follow that).
- `maps.php` must come from the flashvar `host` (the account server); the CDN copy lists another server's game
  hosts, and a login there fails with `LoginResponse.status` WrongInstanceId.
- Minimap pictures: `<cdn>spacemap/graphics/minimaps/minimap-<mapId>-700.jpg` (700×436).
