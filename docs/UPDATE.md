# The bot's own updates

The bot updates itself the way a self-updating program does: it downloads the new version, checks it, swaps its own
files and starts again with the same accounts and configs. The user never runs a script.

## When it updates

- **After a game patch (required).** The game server refuses the old protocol. Every account of the program that met
  it waits offline with the status «Waiting for the bot update» and tries the game again every 10 minutes (the server
  may also take a patch back). The program reads the published manifest every 2 minutes; once a release that speaks
  the server's new protocol (its `protocolHash` is the hash the server asked for) is there, it is downloaded and
  installed as soon as no account of the program is connected to the game. The accounts that were running start again
  after the restart.
- **A newer release (regular).** Only a build that is itself a published release (release number above 0) looks for
  newer ones, every 30 minutes (the first check one minute after the start). When one is there it is downloaded and
  each account that runs is logged out the usual way (as its stop file does: the fight finished, out at a portal or a
  base) — but never amid a run: an account in a gate (EBG too), LoW or a Mimesis escort (`GateCatalog.instanced` of its
  map) is asked only once it is back on an ordinary map, between runs; an account started meanwhile is asked too. Once
  all of them are out the program restarts with them on the new release.

## The setting and «Install now»

The settings window behind the gear (docs/UI.md) has «Update the bot by itself» (`local/update.properties`, key `auto`,
on by default), this version (its release, or «built by hand»), the newest release seen published, and «Install now».

- **On:** both kinds of update above happen by themselves.
- **Off:** nothing is installed by itself. After a game patch the accounts stop as before, with the message; the
  program still reads the manifest (as rarely as above) to show what is published. «Install now» installs it the same
  way an automatic update would (a regular one waits for the runs' ends; after a patch the accounts the patch stopped
  start again after the restart). «Install now» works on a build made by hand too.
- A build made by hand (release 0) never takes a regular release: it is replaced only after a game patch, when it
  cannot play anyway.

The account shows «The game was updated: this bot version does not support it yet — the bot needs an update» when it
meets a patch; without the update address (below) it stops as before, with that message.

## What is checked

- `manifest.json` is trusted only when `manifest.sig` is its Ed25519 signature by the public key built into the bot;
  anything else is ignored («the update is not signed by the bot's key»).
- The archive must have the manifest's size and SHA-256; its entries must stay inside the unpack folder.
- The manifest names its archive by a plain file name next to it.

## How it is installed

`orbit.app.update.Updater` unpacks the archive into `<program>/update/release-<n>/`, writes a small script
(`install-update.sh` on Linux and macOS, `install-update.bat` on Windows, both in `<program>/update/`, its output in
`install-update.log` there) and closes the program. The script waits for the program's process to end, renames the
program's `lib` and `bin` to `lib.prev-<time>` / `bin.prev-<time>`, moves the new ones in (the old ones back when a move
fails), removes the stop files of the accounts it starts and starts the program again: the account manager with
`--account` for each account that ran (its other options kept), any other mode with its own arguments. The program's
console output goes to `logs/console.log`. The working folder (`local/`, `logs/`) is never touched; the three newest
put-aside programs are kept. The environment (the master password variable, `JAVA_HOME`, `JAVA_OPTS`, the display)
passes to the new program unchanged.

`<program>` is the folder above the running jar's `lib`; a program not run from an installed build (from Gradle) does
not update itself.

## What a build knows

`app/build.gradle.kts` writes `orbit/app/update.properties` into the jar:

| Key | From | Meaning |
|---|---|---|
| `release` | `-PorbitRelease` | the release number, 0 = made by hand |
| `commit` | `-PorbitCommit` | the source commit |
| `url` | `orbitUpdateUrl` | where `manifest.json`, `manifest.sig` and the archives lie |
| `key` | `orbitUpdateKey` | the Ed25519 public key (X.509, base64) |

The address and the key come from the build machine's own `~/.gradle/gradle.properties` (or `-P`), never from the
repository. Without both the build does not update itself («Updates: off — this build has no update address»).

## Publishing

`scripts/release.sh` runs on the always-on build machine (its environment: `ORBIT_RELEASE_HOME`, `ORBIT_RELEASE_WEB`,
`ORBIT_UPDATE_URL`, as the script's head says):

- `release.sh publish <commit>` builds that commit as the next release (the protocol and game tests run first, at the
  lowest CPU priority), signs the manifest with `key.pem` and puts the archive, then the signature, then the manifest
  into the served folder. The three newest archives stay.
- `release.sh watch`, every 10 minutes by a timer: runs the protocol update (`tools/update_protocol.py --skip-build`) on
  the current release's commit; when the game's `main.swf` changed it keeps the new protocol files and publishes the
  same commit again as the next release. No other code rides along with a patch.

A release is published on purpose (`publish`) or by a patch (`watch`); a push to the repository publishes nothing.

## Load

One manifest request (a few hundred bytes) every 30 minutes, every 2 minutes only while waiting after a patch; the
archive (about 9 MB) once per release. Nothing per frame or per account.
