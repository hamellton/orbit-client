# The bot's own updates

The bot updates itself the way a self-updating program does: it downloads the new version, checks it, swaps its own
files and starts again with the same accounts and configs. The user never runs a script.

### Version numbers

What the user sees calls a published build a **version**, numbered **major.minor.patch** («This version: 1.2.0»,
«Available: version 1.2.1», «Bot update: version 1.2.1 downloaded»):

| Part | Grows when | Example |
|---|---|---|
| patch | a fix, nothing new; also every version the release server makes by itself after a game patch | 1.2.0 → 1.2.1 |
| minor | something new | 1.2.1 → 1.3.0 |
| major | a big change | 1.9.4 → 2.0.0 |

Inside, each published build also has a hidden **sequence number** (the manifest's `release`, `-PorbitRelease`), one
higher with every publication: it alone decides what is newer, so a bot of any age compares correctly; the version is
what people read (the manifest's `version`, `-PorbitVersion`, `orbit/app/update.properties` key `version`). The builder
refuses a version that is not higher than the last one (`release.sh`'s `higher`), so both orders always agree.

A program of the first numbering (before 1.0.0) does not know the `version` field: in its log the update it installs
is named by its sequence number («Bot update: version 4 downloaded» for 1.0.0); after the update it shows 1.0.0.

History of the numbering (2026-12-08): the test builds of that day were published as plain numbers 1–6, then removed;
the numbering started again at 1 with every machine reinstalled by hand, and the same day moved to 1.0.0 (sequence 3; a build published a minute before it as sequence 2 lacked the version: the builder had run from the older copy of itself, which `release-server.sh` now avoids),
which the machines on «1» took by themselves; a fix of the tabs then went out as 1.0.0 again (sequence 4) — the one
time a number was reused, on purpose, for the first version: the builder's last version was cleared for it.
On 2026-12-10 the numbering started again at 1.0.0 (sequence 1) after 1.1.9 (sequence 14): the machines ran builds made
by hand, which then took no release by themselves; the builder's state was reset (release 0, no version, the served
files moved aside) and every machine reinstalled with 1.0.0 once by hand. The hand install did what the updater does, by
a script per machine: the manifest and the archive downloaded and checked; each running account asked out by its stop file
only while its last «Ship … on map / Jump to map / Moving to map» line named an ordinary map (x-y or x-BL) and it was not in
the gates — a first try matched the locator's «targets on map …» line too and never asked anyone, so only these lines are
read; then «Sessions ended» waited for, only this folder's program closed, `lib`/`bin` swapped (the old kept as
`*.prev-<time>`) and the same accounts started again by the machine's own start file. 1.0.1 (sequence 2) was the first
version the machines took by themselves (§1): on all three (a Linux server, a Windows server, a Windows laptop with 11
accounts) at the 30-minute check after the publication, every account out in 20 s – 2 min, the install script's steps in
`update/install-update.log` (waiting for the program, closed, installed, started again — about 2 s on Windows), the program
back on 1.0.1 within 3–5 s with the same accounts, which then logged in through the login queue (docs/RELEASES.md 1.0.1).

Contents: 1. what the user sees · 2. how the bot does it (code) · 3. the release server · 4. setting a server up ·
5. publishing · 6. moving to another server · 7. what is where · 8. how it was built (step by step) · 9. load.

## 1. What the user sees

### When it updates

- **After a game patch (required).** The game server refuses the old protocol. Every account of the program that met
  it waits offline with the status «Waiting for the bot update» and tries the game again every 10 minutes (the server
  may also take a patch back). The program reads the published manifest every 2 minutes; once a release that speaks
  the server's new protocol (its `protocolHash` is the hash the server asked for) is there, it is downloaded and
  installed as soon as no account of the program is connected to the game. The accounts that were running start again
  after the restart. The release server builds such a release by itself within about 10 minutes of the patch (§3).
- **A newer release (regular).** Only a build that is itself a published release (release number above 0) looks for
  newer ones every 5 minutes ±1 minute at random (the first check one minute after the start; every 30 minutes before
  1.0.7). When one is there it is downloaded and
  each account that runs is logged out the usual way (as its stop file does: the fight finished, out at a portal or a
  base) — but never amid a run: an account in a gate (EBG too), LoW or a Mimesis escort (`GateCatalog.instanced` of its
  map) is asked only once it is back on an ordinary map, between runs; an account started meanwhile is asked too. Once
  all of them are out the program restarts with them on the new release. An account still waiting in the login queue
  (logins 15–45 s apart after a start) counts as running: it leaves the queue at once and starts again with the others.
  Until 1.0.5 it did not: a release found a minute after a restart (1.0.3 right after 1.0.2 on 2026-12-11) restarted
  the program with only the 4 accounts already logged in, and the 7 still queued were left out; the next update (1.0.4)
  then lost one more that was resting at that moment between its sessions.
  An account stopped by hand (Stop, Stop all, Close now) is never started again by an update, even when the update came
  while it was still logging out (`Updater.stoppedByHand`; until 1.0.11 an account stopped 13 s before an update was
  found ran again after it).
- Nothing else updates anybody: a build, a commit or a push on the development machine reaches no machine until a
  release is published (§5).

### The setting and «Install now»

The gear ⚙ on every look's bar opens the settings window (docs/UI.md): language, look, theme and «Updates» — the setting
«Update the bot by itself» (`local/update.properties`, key `auto`, on by default), this version (its release, or «built
by hand»), the newest version seen published («Available»), when the update server last answered, «Check now» and
«Install now».

- **Check now:** asks the update server at once (within 5 s) instead of waiting for the next check; a version found
  is installed as any other — by itself with the setting on, else by «Install now».

- **On:** both kinds of update above happen by themselves.
- **Off:** nothing is installed by itself. After a game patch the accounts stop as before, with the message; the
  program still reads the manifest (as rarely as above) to show what is published. «Install now» installs it the same
  way an automatic update would (a regular one waits for the runs' ends; after a patch the accounts the patch stopped
  start again after the restart). «Install now» works on a build made by hand too.
- A build made by hand (release 0) takes a regular release by itself when the release was made from a later commit
  than the build (since 2026-12-10: the build keeps its commit and that commit's time, `committed`, and the manifest
  the release's commit time; before, a build made by hand never took a regular release, so a machine updated once by
  hand stopped following the releases). A release of an older commit, or a manifest of an older builder without the
  time, is not taken by itself; after a game patch the published release is taken as before.

The account shows «The game was updated: this bot version does not support it yet — the bot needs an update» when it
meets a patch (no script names: the update is not the user's job); a build without the update address stops as before,
with that message.

## 2. How the bot does it (code)

| Piece | What it does |
|---|---|
| `app/build.gradle.kts`, task `updateInfo` | writes `orbit/app/update.properties` into the jar: `release` (`-PorbitRelease`, the hidden sequence number, 0 by default), `version` (`-PorbitVersion`, «major.minor.patch», empty by default), `commit` (`-PorbitCommit`), `url` (`orbitUpdateUrl`), `key` (`orbitUpdateKey`). The address and the key come from the build machine's own `~/.gradle/gradle.properties` or `-P`, never from the repository |
| `orbit.app.update.BuildInfo` | reads those values once (with `commit` and `committed`, the commit's time, which a build made by hand compares with the manifest's `committed`, `Updater.newer`); `enabled()` = an address and a key are there; `shown()` = what people see (the version, else the sequence number of a first-numbering build, else nothing) |
| `orbit.app.update.Manifest` | `verified(json, sig, key)`: checks the Ed25519 signature first, then reads `release`, `version` (empty in a first-numbering manifest), `commit`, `protocolHash`, `zip`, `sha256`, `size`, `committed` (the commit's time, 0 in an older manifest); `shown()` as above; refuses an incomplete manifest or a `zip` that is not a plain file name |
| `orbit.app.update.Updater` | the watch thread (`updater`, a check every 5 s, a request only when due): the manifest, the download (`HttpClient`), the size and SHA-256 check, unpacking into `<program>/update/release-<n>/` (entries never outside it), then the install script and `System.exit(0)`. It knows which accounts run (`accountStarted` / `accountEnded`), which are connected (`inGame`), which are amid a run (a `BooleanSupplier` per account), which the patch stopped; the setting (`auto`, `setAuto`), `status()` for the window (own and available sequence numbers, what they show, a patch met, updates possible), `installNow()`; its log lines name versions by `shown()` |
| `orbit.app.update.Restart` | the install script's text: `unix(...)` for `sh`, `windows(...)` for `cmd`, and `arguments(...)` — the manager with `--account` for each account to start again (other options kept), any other mode with its own arguments |
| `orbit.protocol.ProtocolOutdatedException` | the plain message (`MESSAGE`), `lastServerVersion()` = the protocol hash the server asked for |
| `OrbitMain` | starts the watch in the manager and bot modes; tells it each account's start and end, its connection (`onState`), its «amid a run» test (`GateCatalog.instanced` of the hero's map); after a patch with the setting on, the session loop waits («Waiting for the bot update», 10 minutes, then tries the game again) instead of counting a failure |
| `gui.SettingsDialog`, `deck.DeckIcons.gear` | the gear and the settings window in every look (docs/UI.md) |

### What is checked

- `manifest.json` is trusted only when `manifest.sig` is its Ed25519 signature by the public key built into the bot;
  anything else is ignored («the update is not signed by the bot's key»). The address may be plain HTTP: whoever sits
  in between can stop an update, not change one.
- The archive must have the manifest's size and SHA-256; its entries must stay inside the unpack folder.
- A regular update takes only a higher release number than the build's own.

### How it is installed

The script waits for the program's process to end (at most 10 minutes), renames the program's `lib` and `bin` to
`lib.prev-<time>` / `bin.prev-<time>`, moves the new ones in (the old ones back when a move fails), removes the stop
files of the accounts it starts and starts the program again; the console output goes to `logs/console.log`, the
script's own to `<program>/update/install-update.log`: on Linux and macOS its whole output; on Windows (started hidden,
no console) each step written there by the script itself with the time — waiting, closed, installed or failed (with
Windows' own error text of the move that failed), started again. Both scripts were run for real on test folders: the
swap, the stop file removed, the program started with its arguments; on Windows also the failure (a release without
`bin`: the old program kept and started, the failure in the log). The working folder (`local/`, `logs/`) is never touched; the
three newest put-aside programs are kept. The environment (the master password variable, `JAVA_HOME`, `JAVA_OPTS`, the
display) passes to the new program unchanged. On Linux the script runs under `setsid` (else `nohup`), on Windows through
`Start-Process` (minimized), so it outlives the program.

`<program>` is the folder above the running jar's `lib` (`app/` in an installation with `app/bin` and `app/lib`, or the
unpacked `orbit-0.1.0/` itself); a program not run from an installed build (from Gradle) does not update itself.

## 3. The release server

One always-on Ubuntu host builds and serves the releases. Everything it runs is in the repository:

| In the repository | On the server |
|---|---|
| `deploy/release-server/install.sh` | sets the server up or checks it (below) |
| `deploy/release-server/nginx-orbit-updates.conf` | nginx site `orbit-updates`: `/srv/orbit-updates/orbit/` on the chosen port, static files, GET only |
| `deploy/release-server/orbit-release-watch.service` / `.timer` | systemd: `release.sh watch` every 10 minutes, lowest CPU and disk priority |
| `scripts/release.sh` | the builder (§5), in the server's clone `~/orbit-build/repo` |
| `scripts/release-server.sh` | run on the development machine: setup, code, publish, backup, status, cloud port, move |

On the server (made by `install.sh`): `~/orbit-build/origin.git` (a bare repository the code arrives in as a git bundle
over ssh — the server needs no access to the code hosting), `~/orbit-build/repo` (its clone the builder checks out),
`~/orbit-build/state/` (`key.pem` the Ed25519 signing key, `pub.b64` its public key, `release` the last number,
`commit` the last release's commit, `manifest.json`/`.sig`, `protocol/` the protocol files made after patches,
`watch.log`), `~/orbit-build/env` (the builder's environment: state, served folder, public address, decompiler, JDK),
`~/tools/ffdec-*/` (the decompiler), `/srv/orbit-updates/orbit/` (served: `manifest.json`, `manifest.sig`, the three
newest `orbit-<n>.zip`).

On the development machine (never in git): `local/release-server/server.env` (`SERVER` the ssh host, `URL` the public
address, `PORT`), `local/release-server/state/` (a copy of the server's key and state — the key is what lets a moved
server's releases be trusted; keep a copy of this folder outside the machine too), and `orbitUpdateUrl` /
`orbitUpdateKey` in `~/.gradle/gradle.properties` (builds made here then update themselves after a patch).

`install.sh` step by step: packages (nginx, git, openssl, python3, JDK 21, iptables-persistent; needrestart only lists
what it would restart, so no service the bots depend on is restarted) → folders and the bare repository → the signing
key and state brought along (taken only when the server has none, or the same key with an older release; another key
on the server is kept) or a new key → the decompiler → `~/orbit-build/env` → the nginx site → the port in the host's
firewall (iptables, saved) → the timer → a local check of the address.

## 4. Setting a server up

On a fresh Ubuntu host reachable by ssh with sudo (any CPU: the build runs on ARM too):

```
scripts/release-server.sh setup <ssh host> <public host or ip> [port, 8080]
scripts/release-server.sh open-port        # only on OCI: opens the port in the cloud network (oci CLI); elsewhere
                                           # open TCP <port> in the cloud's console
scripts/release-server.sh publish 1.0.0   # the first version (then: publish patch | minor | major)
```

`setup` uploads `deploy/release-server/`, the decompiler from `~/tools` and the key and state from
`local/release-server/state/` (none = a new key), runs `install.sh`, sends the code, copies the key and state back,
writes the address and key into `~/.gradle/gradle.properties` and checks the address from here. Run it again at any time:
it only checks and fixes.

A new key means a new trust: builds made with the old key do not take this server's releases (they need one release by
hand). With the key brought along nothing changes for the bots but the address (§6).

## 5. Publishing

- `scripts/release-server.sh publish <patch|minor|major|X.Y.Z> [commit]` (default commit: `dev`'s head): the next
  version after the last one (copied from the server first, a patch version made by the timer included), sends the
  code, checks the server's clone out at that commit and runs that commit's own `release.sh publish <commit> <version>`
  (so a builder changed in the commit runs as changed), and copies the state back. The builder's exit code is the
  command's: a refused version or a failed build or test prints the reason (the failing test classes, the log
  `~/orbit-build/publish-<version>.log` on the server) and ends with an error, nothing published or copied back
  (before 2026-12-08 such a failure still ended as a success). Every machine running a release takes it within about 6 minutes,
  between its runs. Published on purpose only.
- `release.sh publish <commit> <version>` (on the server): the next sequence number and the given version (refused when
  not higher than the last), a clean checkout of the commit plus the protocol files
  made after patches, `./gradlew clean :protocol:test :game:test :app:distZip` at the lowest priority with the release
  number, commit, address and key, then the archive, the signature (`openssl pkeyutl -sign -rawin`), the manifest — in
  that order into the served folder; the three newest archives stay; the log in `~/orbit-build/publish-<n>.log`.
- `release.sh watch` (the timer): checks out the current release's commit, runs `tools/update_protocol.py --skip-build`;
  when the game's `main.swf` changed it keeps the new protocol files in `state/protocol/` and publishes the same commit
  again as the next patch version (1.2.0 → 1.2.1) — only when the protocol's `versionHash` differs from the published
  release's: a new client build with the same packets publishes nothing (its files are still kept). Until 2026-12-11 any
  new client build was published: 1.0.4 and 1.0.10 carried the same protocol as the release before them, and every bot
  logged out and restarted for nothing. No other code rides along with a patch.
- Every release gets its entry in `docs/RELEASES.md` (what it brought, how it was checked) in the commit it is built
  from.
- `scripts/release-server.sh status` shows the published manifest and the timer; `backup` copies the key and state here
  (after a release made by the timer).

## 6. Moving to another server

The address is built into every release, so a move needs one release that the bots fetch from the old address and that
points them to the new one:

```
scripts/release-server.sh move <new ssh host> <new public host or ip> [port]
scripts/release-server.sh open-port        # when the new host is on OCI
```

`move` does: (1) the newest key and state from the old server (or the local copy when it is gone); (2) `setup` of the
new server with that key; (3) the current release's commit published on the new server — built with the new address;
(4) that release copied onto the old server as its newest, and the old server's timer switched off. Every bot still
asking the old address takes it (as a regular update, between runs) and asks the new server from then on. Keep the old
server serving until every machine has updated (its manifest shows the moved release; each machine's settings window
shows it as «This version»), then switch it off.

If the old server is already gone, the bots on it cannot be told: install one release from the new server by hand on
each such machine (unpack `orbit-<n>.zip` over the program's `bin` and `lib`), after which they follow the new server.
A host name of one's own (DNS) instead of an IP address would make a future move a matter of pointing the name.

## 7. What is where (summary)

| Thing | Where |
|---|---|
| bot code of the updates | `app/src/main/java/orbit/app/update/`, `OrbitMain`, `gui/SettingsDialog` |
| builder | `scripts/release.sh` |
| server setup | `deploy/release-server/`, `scripts/release-server.sh` |
| this setup's host, address, key, state | `local/release-server/` (not in git) |
| address and key for local builds | `~/.gradle/gradle.properties` |
| the user's setting | `local/update.properties` of each installation |

## 8. How it was built (step by step)

1. A game patch stopped every account with «run update-protocol.sh» — a message for the developer. It became a plain
   message (`ProtocolOutdatedException.MESSAGE`), the details stay in the log file.
2. The update in the bot (`orbit.app.update`), the Gradle task with the build's release, address and key, tests: a
   signed manifest read, another key and a changed manifest refused, a manifest pointing out of its folder refused, the
   manager's restart arguments, the Windows script's text, an archive entry outside the folder refused, and the Unix
   script run for real on a temporary installation (the files swapped, the stop file removed, the program started
   with the right arguments).
3. The builder `scripts/release.sh` (publish and watch).
4. The release server on an always-on ARM host: nginx chosen over a Node/Nest service (it only serves three static
   files; a few MB of memory beside the bots), the port in the host firewall and in the cloud network, the code as a
   git bundle (no access from the server to the code hosting), the decompiler, a new Ed25519 key, the builder's
   environment, the timer.
5. Release 1 published and checked from outside: downloaded over the internet, the SHA-256, the signature checked by
   the release's own code, the release number, address and key inside the jar.
6. Regular updates made to wait for the runs' ends (gates, LoW, escorts); the setting «Update the bot by itself» and
   «Install now»; the gear ⚙ and the settings window in every look, replacing the language box, the look box and the
   theme button.
7. Everything the server needs moved into the repository (`deploy/release-server/`, `scripts/release-server.sh`), the
   key and state copied to `local/release-server/`, and the server set up again from the repository to prove it (the
   same key and release kept, nothing restarted).

## 8a. Cases (what happens when …)

- An install that did not go through (2026-12-09): before installing, the program writes the release and the time to
  `update/attempt.properties`; a program still older than that release after its restart had the install fail (on Windows a
  second program from the same folder holds the files: an idle manager beside the running one «installed» and restarted
  every minute). It leaves that release for 30 min and says so once («installing version … did not go through last
  time … trying again in 30 min»); «Install now» still tries at once.

- A second program with the same accounts (2026-12-10): a hand install had started the program by a one-time scheduled
  task that was left in place after its run; it fired again at its set time, while the program restarted by the
  automatic update already ran the same accounts. The two programs logged the same accounts in by turns (each login
  closed the other's connection, every few seconds, for about 10 minutes, with deaths at portals meanwhile) until the
  second one was stopped. The update itself did nothing wrong. Rule for hand starts on a test machine: a one-time task
  is deleted right after it has started the program; before a hand start, check that no program of the same folder runs.

| Case | What the bot does |
|---|---|
| A game patch, setting on, release not published yet | accounts offline «Waiting for the bot update», the game tried again every 10 min, the manifest every 2 min, one log line every 30 min |
| A game patch, setting on, release published | downloaded at once, installed once no account of the program is connected; the accounts that were running start again |
| A game patch, setting off | accounts stop after 3 failed sessions with the plain message; the window shows the patch; «Install now» installs and starts those accounts again |
| A game patch taken back by the server | the waiting accounts log in on their next try (10 min) as before |
| A newer release, setting on, accounts on ordinary maps | each logged out the usual way (stop file), the program restarts with them |
| A newer release while an account is in a gate, LoW or an escort | that account plays its run to the end; it is logged out once back on an ordinary map; the others are logged out at once; the restart waits for all |
| An account started while a regular update waits | it is logged out too and started again after the restart |
| A newer release, setting off | nothing installed; the window shows «Available: version N»; «Install now» does the regular update |
| A build made by hand (release 0) | a regular release made from a later commit is taken as any newer release; an older one is not; after a patch it takes the published release; «Install now» works |
| A manifest with a wrong signature or a changed one | ignored, «Bot update: the update is not signed by the bot's key — ignored» |
| An archive of another size or hash | deleted, the check fails, tried again at the next check |
| The release server unreachable | «Bot update: check failed: …», tried again at the next check; the accounts play on |
| A move of the swap fails (a locked file) | the old `lib`/`bin` are put back, the program starts again as it was; the reason in `update/install-update.log` |
| The program was started by hand without accounts | after an update it starts again without accounts (the manager open) |
| The release server moved (§6) | the bots take the moved release from the old address and ask the new one afterwards |
| A program not run from an installed build (Gradle) | «Updates: off — not run from an installed build» |

## 9. Load

One manifest request every 5 minutes (±1 at random), every 2 minutes only while waiting after a patch. The manifest is
asked for with its last ETag / Last-Modified: while nothing is published the answer is an empty «not modified» (304),
and the signature (64 bytes) is read only with a new manifest (268 bytes). For 500 programs that is about 3 requests a
second and a few GB a month, nothing for nginx; the load that counts is the archive (about 9 MB) once per release,
which 500 programs fetch within about 6 minutes (4.4 GB, about 120 Mbit/s at the peak). Nothing per frame or per account. On the server: nginx about 24 MB; the watch
every 10 minutes takes a fraction of a second of CPU when there is no patch; a build (rare) runs at the lowest priority.
