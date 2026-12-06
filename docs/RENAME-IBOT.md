# Renaming Orbit → iBot

The program is called **iBot** (the name the bot had long ago); the logo is original, drawn from scratch (not taken from
the web). The rename goes in steps: first what a person sees, the code later.

## Step 1. What a person sees (done now)

- [x] Window titles: account manager, bot window, config window, vault («Orbit — …» → «iBot — …»); the name in the macOS
      menu (`apple.awt.application.name`).
- [x] Logo (chosen setting, motif of the old iBot — a green alien head, drawn from scratch): the head is the icon of all
      windows and of the Dock / taskbar (`AppIcon`, resources `orbit/app/icon/icon-16…512.png`, including 20, 24, 40 for
      Windows scales of 125–150 %; the head in the manager is a set of sizes 24…96, the sharpest one is picked at the
      current scale); in the account manager the head is 24 px with «iBot» on one line, like the buttons (a square logo
      was too large); the head above «iBot» is in the account manager (`logo.png`). Drawn by `tools/logo/Alien.java`
      (`java Alien <out> <resources dir>`).
- [ ] Name of the launched program: `bin/orbit` → `bin/ibot`, build archive `ibot-….zip` (`applicationName` in
      `app/build.gradle.kts`). Moved to step 2: it changes together with the launch scripts on the machines, otherwise
      the next install breaks them.
- [x] README: the name iBot, the icon.

## Step 2. Machines (only on request, at install time)

- [ ] Linux host: the start script runs `app/bin/orbit` — replace it with `app/bin/ibot`.
- [ ] Windows machine: the start batch files and the scheduled task (`bin\orbit.bat` → `bin\ibot.bat`); the desktop
      shortcut — name and icon.
- [ ] Windows server: the start batch file and the scheduled task.
- [ ] Second Mac: the start command file.
- [ ] Folders (`C:\orbit`, `~/orbit`, `Desktop\orbit`) stay for now; rename them as a separate step if wanted (then also
      the paths in tasks, deployment scripts and notes).

## Step 3. Code (later, as one separate large change — deliberately left untouched for now)

Everywhere the code and the build have «orbit», replace it with «ibot»:
- [ ] Java packages `orbit.*` (`orbit.app`, `orbit.bot`, `orbit.config`, `orbit.world`, `orbit.net`, `orbit.protocol`,
      `orbit.auth`, `orbit.secrets`, `orbit.game`, `orbit.sniffer`) and the source folders.
- [ ] Classes named after the program: `OrbitMain` and others; `mainClass` in `app/build.gradle.kts`.
- [ ] Generated protocol classes `orbit.protocol.gen.*`, `orbit.protocol.old.*` — in the `protocol-gen` generator.
- [ ] Resources: `orbit/app/logback-app.xml`, `orbit/config/defaults/`, `orbit/config/leveling/`, `orbit/world/…` and
      every `getResource("/orbit/…")`.
- [ ] Loggers (`orbit.level` and others) and the journal rules `LogRules` (logger names, «OrbitMain»).
- [ ] Java Preferences settings (`orbit/log`, nodes `Splits`, `ViewSettings`) — carry the values over from the old nodes,
      otherwise window and divider positions are lost.
- [ ] Environment variables (`ORBIT_MASTER_PASSWORD`) — keep the old name working as a fallback.
- [ ] Repository name (`orbit-client`) and `CLAUDE.md`.
- [ ] Tests that name packages and resources.

Order for step 3: one branch, a rename with the IDE's refactoring tool, a full build and all tests, then a launch check
on this Mac and only then the install on the machines (together with step 2).
