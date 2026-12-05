# my-bot

Packet bot for DarkOrbit (Java 21, Gradle Kotlin DSL, multi-module). Personal use only.

Status: Stage 2 done; stage 3 in progress (login, game connection, vault, client-like startup). See `docs/PLAN.md` for the full task list and
`docs/recon/` for protocol findings (`REPORT.md` = stage 0, `STAGE1.md` = live traffic,
`STAGE3.md` = website login, client startup sequence, world model).

## Rules
- the reference bot and other bots copied from the friend's test machine lie in `vps-copy/` (not in git, with `vps.txt`); they may be studied.
  What is where and where to look per topic (the reference bot's full sources in `vps-copy/DarkOrbit BOTS/DB/src`, BL/behemoth/invoke
  profiles, the reference bot logs, the reference bot configs): `docs/private/REFERENCE-BOTS.md` (not in git). Never copy credentials from those files.
- the reference bot (GPL): take facts and logic, do not copy code wholesale.
- Do not touch binaries in `../DO-files/lib` and `../DO-files/plugins`.
- Everything in code is English (user's choice, 2026-12-04): UI texts, log and status lines, comments, names, tests. The
  English text is the translation key (`orbit.app.I18n.t("…")`, `docs/I18N.md`); Russian and Ukrainian are translations in
  `world/src/main/resources/orbit/i18n/` (`ru.json`, `uk.json` for the windows, `log-*.json` / `log-templates-*.json` for
  the journal and status lines, shown by `I18n.phrase`). The windows show English by default, Ukrainian or Russian by the
  user's choice; log files are English. Russian stays in code only where it is data: the site's or server's Russian texts
  the code parses, old saved names it still reads (`LootNames.renamed`), the languages' own names. Docs and README stay
  Russian.
- Never paste the user's words as quotes into code or docs (no «the user, <date>: «…»», no «Пользователь: «…»»).
  Write the fact and the reason in your own words. A decision the user made or approved is noted in one short phrase
  without a quote («выбор пользователя», «с согласия пользователя»), so it is not changed without asking.
- Document every change of behaviour, UI, logs or configs in `docs/` (the topic's file, else `docs/PLAN.md`) in the
  same commit as the change, not later.
- Commit small and often without asking; never push unless asked.
- Git: development happens on `dev` (base branch); `main` is updated only on request.
  Remote `origin` = `git@github-hamellton:hamellton/orbit-client.git` (personal account, private).
  Repo-local identity `hamellton <hamelltonn@gmail.com>` — never commit here with the work email.
- Never log passwords, dosid, sessionID or keys.
- Interface changes (user's rule, 2026-12-05): every feature and fix goes into all three looks (Classic, Board, iBot),
  both themes (dark, light), all three languages (en key + ru + uk), every window way (show all, map only, small and
  low windows, the iBot window) and both macOS and Windows — unless the user decided otherwise, which is noted. Go
  through the checklist in `docs/UI.md` §2 before every interface commit; what is left out or not checked live goes
  to `docs/UI.md` §4 «Открыто» with its reason, and the day's changes and the problems met go to its journal.
- Load: the program must stay as light as possible, to run very many accounts on one computer (user's rule,
  2026-12-05). Every change is weighed for its CPU and memory cost: nothing heavy per frame, per row or per second
  (read files, configs, snapshots once and keep them; draw only what is seen, as rarely as it still looks right); after
  a change that runs often, measure the load. Notes and open checks: `docs/PLAN.md` «Нагрузка программы».
- Stable point: tag `stable-2026-11-25` (cfee6aa) — the build before the leveling mode work; the builds after it are unstable
  while the leveling mode is being built. The leveling work must not touch what worked before it: everything it adds is for the
  leveling mode only (its configs, `orbit.bot.level`, `LevelWatch`/`AuctionWatch`, settings off by default); a fix to shared
  code only with a reason in docs/LEVELING.md «Изоляция» (user's rule, 2026-11-25).
- The map (`MinimapPanel`, its overlays, map-only mode) is frozen as of 2026-11-17: change its look or behaviour only
  with the user's explicit consent (`docs/PLAN.md`, «Карта: дизайн и функции заморожены»).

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
  `ORBIT_MASTER_PASSWORD` for headless), `SecretMask` + logback converters, `vault` CLI.
- `auth` — website login (`AuthClient`), `AccountLogin` (per server: its saved dosid, else another server's
  dosid + the site's server switch, the password last; stores every new dosid). Accounts `name@server`.
  `DailyLogin`: the login calendar booked on the site (`flashAPI/dailyLogin.php?doBook=1`, as the reference bot) once a
  server day (Europe/Berlin) by `OrbitMain.watchCalendar`; claimed days in `local/calendar.properties`, off per account.
  `orbit.auth.proxy`: per-account `ProxyRoute` — own SOCKS5/HTTP CONNECT `ProxyConnector` (proxy resolves
  names) for game sockets, `LocalProxy` loopback relay for `HttpURLConnection`/`HttpClient`, `verify()`
  before every login (no proxy reachable = no login, never direct). `ProxySpec` (parsing) is in `secrets`.
- `world` — map model from server packets (`World.apply`) and own `MoveRequest`s (`applyOutgoing`);
  immutable `WorldSnapshot` with interpolated positions. Hero is dead-reckoned, beacons only fix jumps.
  `orbit.world.maps`: `MapCatalog` (sizes from client maps-config, portal graph from the reference bot facts,
  `reference/maps/*.json` bundled as resources), `ZoneGeometry` (POI zone point tests).
- `config` — named bot configs `local/configs/[<folder>/]<name>.json` (names unique over folders; read-only program
  defaults in folder «Default» from `orbit/config/defaults/`, copied to be changed) (`BotConfig`, schema version + `Migrations`),
  `ConfigStore`, `ConfigCheck` (pre-start checks), `AccountSettings` (`local/accounts.json`: config and
  `Schedule` per account), `DarkBotImport` (user's own the reference bot profiles → `BotConfig`), `configs` CLI.
- `game` — game connection (`GameConnection`), client-like `StartupSequence` (cold start vs map change,
  checked against recordings by `StartupSequenceTest`), `ClientProfile` (UI state replayed from a
  recording: `client-profile` → `local/client-profile.json`), `game-check` live tool.
- `bot` — the bot: `BotRunner` (safety, revive, pet, buying, travel to the module's map) and the modules
  (`orbit.bot.mod`: `KillModule` kill & collect, `CubikonModule`, `BehemothModule` Mindfire Behemoth on the BL maps as
  the reference bot's module — timers in `SpawnMemory`; among trains `modules.behemoth.trainStyle` "v1" (none = the restore point
  `best-2026-11-20`) or "v2" (offenders, backing out of circles, «напролом» by the locator), defaults «Behemoth Careful» / «Behemoth Bold» (former «Behemoth Avoid Trains v1/v2»), `docs/BLACKLIGHT.md`; `PalladiumModule`, `QuestModule` (season: cargo boxes, `QuestCrafts` cheap crafts for built-recipe
  conditions, meta missions never rerolled; `QuestsAlongside` = `modules.quests.alongside`, passes and crafts beside
  another module); fights by `Attacker`). Behemoth stage,
  what is not done and what comes next (farming among trains like the reference bot, groups): `docs/BLACKLIGHT.md`, stage D.
  `GateModule` galaxy gates as the reference bot's the reference plugin (`docs/GALAXY-GATES.md`; the fast way as the reference bot's GalaxyModule
  `GateFast` by the tick `modules.gate.fast`, default «Galaxy Gates ABG Fast», §15; ζ as ZetaGate, κ/λ/Kronos as AnyGate,
  `ZetaChromin` the reference bot's Zeta chromin farmer, §12); `Enricher`, `SkylabCare`, `ServiceVisit`
  lab enrichment and Skylab ore, also by a visit to the account's service ship (`docs/SKYLAB.md`).
  `orbit.bot.level` the leveling mode (docs/LEVELING.md): `AccountState` from the site (`SiteHangars`), `LevelPlan` (bundled
  `plan.json`), `Advisor` (first goal not done, what it would buy); runs as the app's `LevelWatch` only on configs of the read-only
  folder «Leveling» and logs to `logs/leveling-<a>.log` alone (logger `orbit.level`, not in the window).
  `EternalGate` the Eternal Blacklight gate (EBG) as the reference plugin: CPU on a BL map, runs, brake, boosters (`docs/EBG.md`).
  `LowModule` the LoW group gate (map 200, docs/LOW.md): the leader gathers own accounts on x-3 and jumps first, the relays
  in the reference plugin's order, the reference plugin's targeting at the Century Falcon leaving 3 Vagrants, the helpers out after the start
  (`LowBoard` = the accounts' word to each other in one program; `BotModule.restRequest` = out of the game till woken;
  the leader's config lists helper accounts he starts himself through `AccountRunner` = `LowBoard.Crew`, docs/LOW.md §11).
  `MimesisModule` the Mimesis Mutiny escort (docs/MIMESIS.md): the run as the reference bot's the reference plugin round the EM Freighter
  with the reference plugin's NPC table, the reference bot's automation round it (keys farmed between, x-1 before the hour by the server's
  `PayloadEscort*` times, EMP/ISH/leech/Solace/Solaris, HP Link, EMAA-20 and its craft); escort maps are
  `GateCatalog.instanced` like gates.
- `app` — the bot application `orbit`; without arguments the account manager (`ManagerWindow`: master
  password in `VaultDialog`, accounts add/edit/remove with proxy check, start/stop each or all through
  `AccountRunner`, a tab per started account; three looks over the same manager — Classic `orbit.app.gui.deck`
  (default), Board (the original manager), iBot (Classic in a narrow window) — two themes `Theme`; map of the code and
  the change checklist: `docs/UI.md`). Otherwise modes (FlatLaf window that fits any size: per account a header with a
  live config switch, the minimap on the game's own pictures, cards beside or under it, the log; «Все»
  grid; `MainWindow.snapshot` renders it offscreen; modes bot / observe / replay / render; `--headless`). Logging config `orbit/app/logback-app.xml` (masking, `logs/orbit.log`,
  per account `logs/orbit-<a>.log` and the journal `logs/journal-<a>.log`, daily rotation to `logs/archive/`).
  `orbit.app.log`: `LogStore` folds repeats (×N), `LogRules` gives a line its subject and journal flag; `LogPanel` is the
  window's log (Журнал / Всё / Проблемы, subjects, account, period, search); `HourlyReport` logs «Summary» each hour. Buttons «Ангар», «Итоги» (`InfoWindows.totals`: picked by kind, loot, income — session / per hour / today), «Скайлаб», «Обогащение» open windows per account.
- `sniffer` — SOCKS5 + direct-port relay, session recording, `session-report` tool; uses generated classes.

## Build
Gradle needs JDK 21 (`export JAVA_HOME=$(/usr/libexec/java_home -v 21)`; the default `java` here is 17).
- `./gradlew test` — all tests.
- `./gradlew :sniffer:installDist` — builds `sniffer/build/install/sniffer/bin/{sniffer,session-report}`.
- `./gradlew :app:installDist` — `app/build/install/orbit/bin/orbit`. The launcher passes `-Dsun.java2d.metal=false`:
  Java2D's Metal pipeline leaks graphics memory drawing the map (~300 MB/min) — load notes in `docs/PLAN.md` «Нагрузка».
- `scripts/sniff-session.sh [--observe]` — sniffer (or the bot window in observer mode) + official client (direct mode via `--host-resolver-rules`).
  Terminals inside VSCode set `ELECTRON_RUN_AS_NODE=1`; the script unsets it.
- `scripts/update-maps.sh` — refresh `reference/maps/maps.json` from the client's maps-config.
- `scripts/update-npcs.sh` — refresh `reference/maps/npcs.json` (game NPC number → name, 13 = Cubikon)
  from the client's embedded `game.xml`; the pet locator's targets are these numbers.
- `scripts/update-quest-titles.sh [lang]` — refresh `reference/maps/quest-titles-ru.json` (quest titles from the
  client's `resource_quest.xml` on the CDN; the server sends none).
- `scripts/update-item-names.sh [lang]` — refresh `reference/maps/item-names-ru.json` (item names as the client shows
  them, `items_<lootId>_fullname` from `resource_items.xml` on the CDN; `orbit.world.ItemNames`, the Totals window).
- `scripts/site-recon.sh [account]` — read-only site recon (shop tabs, auction, hangars) → `local/recon/<date>-<account>/`.
- `scripts/update-items-doc.sh [recon dir]` — regenerate `docs/ITEMS.md` (shop with prices, hourly auction lots, the account's
  hangar) and `docs/items/*.md` (every item the game names, where it is sold) from the latest recon.
- `scripts/update-craft-doc.sh` — regenerate `docs/CRAFT.md` (every Assembly recipe from the decompiled client's
  `ItemDataProvider.as`, names from the game's texts, where each ingredient comes from in `reference/craft/sources-ru.json`).
- `scripts/update-quest-doc.sh [quests-seen.json ...]` — regenerate `docs/QUESTS.md` + `docs/quests/*.md` (every quest the
  client names, tasks/rewards from the server's `local/quests-seen.json` first, else `reference/quests/research-ru.json`).
- `scripts/update-protocol.sh [--force]` — after a game patch: download swf, decompile selected
  packages, parse, validate, diff, regenerate, build. Logic in `tools/update_protocol.py`.
- `scripts/update-protocol-doc.sh` — then regenerate the game protocol reference `docs/api/protocol/` (every packet:
  id, direction, fields on the wire, rotations, modules, constants, where the bot uses it, how often seen in
  `recordings/`; `tools/protocol_doc.py`, `tools/ProtocolSeen.java`). The site's HTTP API: `docs/api/http.md`.
- `RecordedTrafficTest` reads `recordings/` (local only) and requires byte-exact round trips.

## Protocol facts worth remembering
- Flash ignores the browser proxy; game sockets are captured only by redirecting `*.prod.darkorbit.com`.
- GE1 = cluster 22, `170.33.12.50`, ports 6001–6007. Map change = `ReloginCommand` + reconnect.
- `super.write` writes the parent's id again before the parent's fields.
- Website login is protected by hCaptcha; ~4 password logins in a few minutes trigger it per IP.
- The site's CDN sets `acw_tc` with `Max-Age`; `java.net.CookieManager` then emits RFC 2965 cookies
  (quoted values) and the site rejects `dosid` with `loginError=95`. `HttpSession` builds the header itself.
- The site gives every visitor a `dosid`; only the game page (flashvars) proves a login.
- A dosid opens only its own server. Servers of a login: `POST ajax/instances.php command=getInstanceList`;
  each entry links `GameAPI.php?req=…` (base64 PHP: `portal.loginByCryptId` = pilot exists,
  `portal.addInstanceByCryptId` = would create one — never follow that).
- `maps.php` must come from the flashvar `host` (the account server); the CDN copy lists int1's game
  hosts, and a login there fails with `LoginResponse.status` WrongInstanceId. ru1 = instance 68.
- Minimap pictures: `<cdn>spacemap/graphics/minimaps/minimap-<mapId>-700.jpg` (700×436).
