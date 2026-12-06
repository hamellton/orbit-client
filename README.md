# iBot

![iBot](app/src/main/resources/orbit/app/icon/icon-128.png)

**iBot** (formerly Orbit, repository `orbit-client`) is a custom packet client-bot for DarkOrbit (Java 21). A personal
project, not for distribution. The launch command and the packages in code are still called `orbit` — the rename goes
in steps, `docs/RENAME-IBOT.md`.

Status: protocol recon, the sniffer and the protocol code generator are done (stages 0–2); stage 3 is almost
finished: website login, a client-like game connection, the secret vault, the world model, map data, a window with a
minimap.
The work plan is `docs/PLAN.md`, the protocol description is in `docs/recon/`.

## What is needed for development

- JDK 21 (Temurin). On macOS: `brew install --cask temurin@21` or unpack a build into
  `~/Library/Java/JavaVirtualMachines`.
- To update the protocol also: Python 3, git and JPEXS FFDec
  (a zip from https://github.com/jindrapetrik/jpexs-decompiler/releases, the path to `ffdec.jar` in `FFDEC_JAR`,
  by default `~/tools/ffdec-26.4.0/ffdec.jar`).

## Build and tests

```sh
export JAVA_HOME=$(/usr/libexec/java_home -v 21)   # macOS
./gradlew build
```

The packet classes (`orbit.protocol.gen`, ~1400) are generated at build time from
`reference/protocol/packets-*.json` and are not kept in git.

Protocol tests:
- every packet is filled with random data → encoded → decoded → encoded again,
  the bytes must match;
- all packets from recorded sessions (`recordings/*.dorec`) are decoded and encoded back
  byte for byte. The recordings are kept only locally (they hold account data); without them the test is skipped.

## Sniffer

Shows the live traffic of the official client with packet names and fields and writes the session to a file.

```sh
scripts/sniff-session.sh          # starts the sniffer and DarkOrbit Client.app through it
```

- Log: `logs/sniffer.log`, recordings: `recordings/session-*.dorec` (`sessionID` is masked).
- Report on recordings: `sniffer/build/install/sniffer/bin/session-report recordings`
  (`--show MoveRequest,AddBoxCommand` — show examples of packets with fields).

## Accounts window

The usual start of the bot: the `orbit` command without parameters.

```sh
export JAVA_HOME=$(/usr/libexec/java_home -v 21)
./gradlew :app:installDist
app/build/install/orbit/bin/orbit
```

First the bot asks for the vault's master password. On the first start it offers to make up a password and
creates a new vault. A forgotten master password cannot be recovered: the «New vault…» button does not
delete the old file but renames it (`local/vault.old-<date>.bin`), and accounts are added again.

Then the list of accounts opens. For each one the login, server, proxy, config, schedule, state (in game, in a fight,
login queue, break, error), the session time, and credits and uridium per session are visible.

- «Add…» and «Edit…» — the name in the bot, login, password, server, proxy and config. The same window has a
  «Check proxy» button. A password left empty on editing is not changed. Changes of the login,
  password and proxy of a running account apply from the next start.
- «Delete» removes the account from the vault together with its config and schedule. The account must be stopped first.
- «Check proxy» checks the connection through the proxy to the game's site and shows the external IP and its country.
  The bot does not enter the game for it.
- The «Proxy» column shows the country of the IP the account last logged in with. There are the marks «same proxy as
  …», «same IP as …» and for accounts without a proxy — «direct — this computer's IP» («one IP with …» if there are
  several). The game may link accounts with one address. If an account is saved with someone else's proxy, the window
  warns about it.
- «Start» and «Stop» work for the selected account. «Start checked» starts the accounts with a check mark in the first
  column (all checked — all start), leaves the others alone; a click on «✓» in the header checks all or unchecks all.
  The check marks are remembered, a new account is checked at once. «Stop all» stops all running ones. The program need
  not be restarted. A stop is a flight to a portal and an exit from the game. With «Start checked» the logins are spread
  over 15–45 s.
- A running account gets its own tab (map, cards, journal, a «Start» or «Stop» button). The «All» tab shows all
  running accounts side by side.
- If there are running accounts when the window is closed, the bot first takes them out of the game.

## Accounts and the secret vault

Logins, passwords and site sessions (`dosid`) are kept in the encrypted file `local/vault.bin`
(AES-256-GCM, a key from the master password). The accounts window asks for the master password in a window, the
commands `vault`, `orbit bot` and `game-check` — in the terminal. For a start without a console (a headless server) the
password can be passed in the variable `ORBIT_MASTER_PASSWORD`. Passwords, `dosid` and `sessionID` in logs are replaced
by `***`.

It is easier to create accounts in the accounts window. The same actions exist on the command line:

```sh
./gradlew :secrets:installDist :game:installDist
V=secrets/build/install/vault/bin/vault
$V add main                       # asks for the login, password and (optionally) dosid
$V import main creds.txt          # or take the login and password from a file, then delete the file
$V set-dosid main                 # if the site asks for a captcha: a dosid from the browser
$V set-dosid main --server ru5    # a dosid of another server of the same login
$V set-server main ru1            # the default server (without @server in --account)
$V set-proxy main                 # the account's proxy (input hidden); Enter — no proxy
$V list
```

### Proxy

Every account may have its own proxy (SOCKS5 or HTTP). It is set in the accounts window («Edit…» →
«Proxy») or by the command `vault set-proxy <name>` and kept in the encrypted vault. These formats fit:

```
socks5://login:password@host:port     http://login:password@host:port     socks5://host:port
host:port:login:password              login:password@host:port            host:port
```

If the type is not given (`socks5://` or `http://`), the bot detects it on the first connection. If the
login or password in the `://` form has `@` or `:`, they are written as `%40` and `%3A`. In the
`host:port:login:password` form the password is taken as is.

Everything goes through the account's proxy: the site login, `maps.php`, the game connections (and the policy request
before them), the minimap pictures. Host names are resolved by the proxy itself, so DNS queries do not leave from your
IP. Before every site login the bot checks the proxy: if the proxy is unavailable, the login
is postponed and repeated later. If the proxy rejected the login or the type is wrong, the account
stops with a clear error. The bot never connects directly, bypassing the proxy. In the window an
account shows the proxy and the external IP with its country: the bot learns them from `ipinfo.io` through the same
proxy (if it did not answer — only the IP from `api.ipify.org`). The IP and country of each account are remembered in
`local/proxy-seen.json`. If before a login the country turned out different, the journal and the window show the
warning «IP country changed». The login is not cancelled.

```sh
app/build/install/orbit/bin/orbit proxy-check --account main --account alt   # a check without entering the game
```

One login plays on any of its servers: `--account main@ru5`, `--account main@int7`, etc.
(without `@` — the default server). Every server has its own site session (`dosid`), the bot keeps them all.
Login: the saved session of the needed server; otherwise the session of any other server of the login and a transition
through the site's server list (like the «Server» button in the browser); the password only if the site rejected all
sessions. Frequent password logins make the site demand a captcha. The bot does not enter a server where the login has
no pilot yet (the site would create a new one) — visit it once in the browser.

Checking the login and the game connection (the bot does nothing in the game, only holds the connection):

```sh
game/build/install/game-check/bin/client-profile recordings   # once: the client's UI state from recordings
game/build/install/game-check/bin/game-check --account main --seconds 60
```

After the login the bot sends the same packets as the official client, in the same order and with the same
pauses (`docs/recon/STAGE3.md`). The window layout, the key table and the `ReadyRequest` string are taken by the client
from its local state, so the bot repeats them from the sniffer recording of this account:
`client-profile` saves them to `local/client-profile.json`. Without a profile these packets are not sent.

The official client's outgoing packets at the start of a session:
`sniffer/build/install/sniffer/bin/session-report --upstream 20 recordings`.

## Configs

What the bot does is set by a named config `local/configs/<name>.json`: the module, the work map,
the NPC list with priorities, boxes, the pet, repair thresholds, zones, the module's settings (cubes, gates…).
The account and the config are stored separately: one config fits several accounts, every account has
its own config and schedule (`local/accounts.json`, without secrets).

It is easiest to edit configs in the window: `orbit configs` (or the «Configs…» button in the bot window). On the left
a list of configs (new, copy, rename, delete, import of profiles from a common bot's format), on the right tabs by
modules: «General», «Attack» (ammo and the NPC list), «Collect», «Pet», «Safety»,
«Zones» (drawn with the mouse on the map), «Cubes», «Gates». At the bottom — the check before a start. The second page is
«Accounts and schedule»: each account's config and schedule windows.

Profiles of that format are carried over by import (only `configs/*.json` and `*_README.txt` are read, copies
`_old`/`_before_`/`autosave` are skipped, `credentials.json` is not opened). What is not yet
supported is kept in the config and listed in the import report.

```sh
./gradlew :config:installDist
C=config/build/install/configs/bin/configs
$C import-profile ~/"Profiles folder"   # all profiles; --overwrite to replace, --prefix DB_ for names
$C list
$C check CUBIKON                    # the check before a start
$C assign main CUBIKON              # an account's config
$C accounts                         # accounts, configs and what the schedule says now
```

An account's schedule is windows «days, from — to, config» (a window without a config is a break; a window may
cross midnight), outside the windows the bot is not in the game. `jitterMinutes` shifts the start and end of windows by
a few minutes, differently every day.

## Starting the bot from the command line

Without the accounts window, for example on a headless server:

```sh
export JAVA_HOME=$(/usr/libexec/java_home -v 21)
app/build/install/orbit/bin/orbit bot --account main                 # the account's config and schedule
app/build/install/orbit/bin/orbit bot --account main --config CUBIKON --minutes 15   # a test
app/build/install/orbit/bin/orbit bot --account main --account second   # several accounts
app/build/install/orbit/bin/orbit bot --account main@ru1 --account main@int1   # one login, two servers
```

- An account's config: «All configs…» → «Accounts» (for `main@ru5` an own entry can be made, without it the entry
  `main` is used), or in the bot window — the «Config» list in the tab header: the choice applies at once,
  without a relogin, and is remembered.

- Sessions and breaks — «General» → «Sessions»; working hours — the account's schedule. The bot logs in itself,
  at the end of a session flies to a portal and exits, after a break logs in again.
- Several accounts — one program: each has its own window, its own journal `logs/orbit-<account>.log`
  and its own stop command; logins are spread over 15–45 s. Shared: the vault and the memory of cube spawns.
- To stop cleanly (portal, exit): close the account's window or create the file `local/stop-<account>`.

## Bot window

```sh
./gradlew :app:installDist
O=app/build/install/orbit/bin/orbit
$O bot --account main                 # the bot enters the game itself; the window: minimap, state, journal
$O bot --account main --headless      # without a window (a server): a world summary in the journal every 30 s
scripts/sniff-session.sh --observe    # you play, the bot window builds the minimap from your traffic
$O replay recordings/<recording>.dorec --speed 4     # play back a sniffer recording
$O render recordings/<recording>.dorec --at 40 --out minimap.png   # the minimap at the 40th second of a recording
```

The journal is written to `logs/orbit.log`; passwords, `dosid` and `sessionID` in it are replaced by `***`.
While the bot is in the game it does nothing: it logs in, holds the connection and builds the world model.

The window fits any size. Every account has a tab (the dot is the state: green — in game, red — in a fight, orange — no
connection, gray — not in game), with several — also «All»: the maps of the chosen accounts as a grid, a click opens the
account.
- header — account, state, session time, config (a list — switch on the fly), «Edit…»,
  «All configs…», «Stop»;
- map — with the game's background (minimap pictures from the game's CDN, cache `local/minimaps/`), keeps proportions;
- cards — in a wide window as a column on the right, in a narrow one under the map in 2–3 columns: action, config,
  the hero's place and state, ammo, hold; hero (hull, shield, configuration, level); target;
  who attacks (equal NPCs in one line «×N»); P.E.T.; group (★ leader); session totals;
- journal — at the bottom, collapsible.

Marks: a light-blue dot is the hero (the line — where it flies), red circles are NPCs (gray — attacked by another
player), diamonds with nicknames are players (orange — another faction, blue — own, green — clan and
group), gray dots are pets, white rings are portals with a caption where they lead, yellow — boxes,
turquoise — ore, squares — stations in the faction's color. A red line — whom the hero shoots, orange ones — who shoots
the hero. Hover over a mark — a tooltip with the name, ship, HP, shield and distance. The server reports another ship's
hull only for the selected target and those who are being hit; otherwise — «HP unknown». Statistics per hour — stage 5
(item 5.9).

The map in an account's tab obeys the mouse while the bot is in the game. A left click — the ship flies to that point,
the module waits 5 seconds after arriving and goes on. A right click at a portal — «Jump to …»; there also «Fly here»
and «Pause the bot»: the module waits, the ship flies only on clicks (otherwise after a jump the bot would return to the
work map). The same pause is the «Pause» / «Resume» button in the tab header.

### Client: watch, play by hand, the account's site

The «Client ▾» menu in an account's tab opens the game in a separate client with the same session (without a new login
and through the account's proxy):
- «Watch» — the client shows how the bot plays; presses in it go nowhere;
- «Play by hand» — the game is given to the client, the bot is paused; close the client — the bot logs in again and
  continues;
- «Account site» — hangar, Skylab, shop; the bot keeps working meanwhile.

This needs the DarkOrbit Client 2.8.0 — an open project
[kaiserdj/Darkorbit-client](https://github.com/kaiserdj/Darkorbit-client) (AGPL-3.0), not Bigpoint's official
launcher: with the launcher from the game's site this does not work. The program does not contain the client but
downloads it from the project's GitHub release:
- no client — in the «Client ▾» menu the item «Install client…»: download ~125 MB, verify the checksum, install
  for the current user (macOS — `~/Applications/DarkOrbit Client.app`, Windows —
  `%LOCALAPPDATA%\Programs\darkorbit-client`, Linux — `~/.local/share/orbit-client/…AppImage`); if the checksum does not
  match nothing is installed;
- the client is already installed elsewhere — «Set client…» and choose its program (`DarkOrbit Client.app`, `.exe` or
  `.AppImage`); the choice is stored in `local/client.properties`;
- the program also finds the client itself: next to the project (`../DO Client/`), in macOS «Applications», in the
  install places above, or by the variable `ORBIT_CLIENT_APP`.

The client is built only for x86-64 (Flash inside): on a Mac with Apple silicon and on Windows for ARM it works
through the system's built-in emulation, on Linux for ARM (for example an Ampere cloud server) it does not, there the
«Client ▾» menu is not shown. On Linux the client needs a desktop (for example a remote one through xrdp).

The client takes the game ports from its session (about ten ports of its cluster: GE1 — 6000–6009, int7 — 6070–6079,
etc.); while the client is open these ports on the computer must be free (no sniffer running), and the client is open
for one account at a time.

## Map data

`reference/maps/maps.json` — map sizes and types from the client, `reference/maps/portals.json` — where the
portals lead (facts from a reference bot: the game itself does not report this). After a game patch:

```sh
scripts/update-maps.sh            # macOS / Linux
scripts\update-maps.ps1           # Windows (PowerShell)
```

## Updating the protocol after a game patch

When the game was updated, the bot (and the sniffer) will say: «Protocol version is outdated… run the regeneration».

```sh
scripts/update-protocol.sh        # macOS / Linux
scripts\update-protocol.ps1       # Windows (PowerShell)
```

The script downloads the new `main.swf` itself, decompiles the needed packets, parses them, shows which
packets were added/removed/changed, generates the classes, builds the project and runs the tests.
Usually it takes less than a minute. If `main.swf` did not change, the script just reports that the
protocol is current (`--force` — regenerate anyway).

If after an update a test on recorded traffic fails — the old recordings were made on an earlier
protocol version: delete `recordings/` and record a new session with the sniffer.

If the script says the client's structure changed (packets or constants not found), the game's
developers changed the client's design — a manual analysis is needed.
