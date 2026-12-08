# Releases

The bot's published releases (docs/UPDATE.md): what each one brought and how it was checked. A release is a commit
built by the release server; machines on releases take a newer one by themselves between their runs.

## Release 6 (2026-12-08)

- The Windows install script writes every step into `update/install-update.log` (it runs hidden, its own output was
  lost and the log stayed empty): waiting, closed, installed or failed with Windows' error text, started again. Run
  for real on a test folder on Windows, the success and the failure.

## Release 5 (2026-12-08)

- Fix of release 4: the tabs' header drew its own tab chips, which looked unlike the program's tabs; its two rows are
  now real tabs of the look's own style, so the tabs look as before (only the split into a fixed part and a scrolled
  accounts' row stays). Checked by the tab tests and off-window renders of Board and Classic.

## Release 4 (2026-12-08)

- Every started account has its own tab, a grouped one too (Board, Classic, iBot); a grouped account's hidden tab comes
  back with its next start.
- One tabs' header in every look (docs/DECK.md «The tabs' header»): on a window of 1000 px and more «Accounts», «All»
  and the groups fixed at the left and the accounts' tabs in a scrolled row with «« »»; narrower, and in the iBot window,
  the selector.
- Checked: the tab tests of Classic and Board, off-window renders in both themes and three widths; rolled out by the
  self-update on the machines with the setting on, by «Install now» where it is off.

## Release 3 — the code of commit efed1505, built with this log (2026-12-08)

- Classic and iBot tabs as Board's (docs/DECK.md «Tabs as Board's»): «All» only after the first start this run; group
  tabs «group · N started» with the list in the tooltip; an ungrouped or pinned account's own tab opens by itself, not
  selected, titled «name · server» with Board's tooltip; the ✕ hides a grouped account's tab and stops an ungrouped
  account after the usual question (cancelled — the tab stays); a closed tab comes back only after a new start.
- iBot's tab selector redrawn: the window's whole width, corners barely rounded, the count «i / n» in a badge, the
  arrow in its own section, an accent line along the bottom, the list as wide as the box.
- Checked: `DeckViewTest.tabsComeAsBoardsDo` and the updated group-title test, off-window renders in both themes;
  rolled out as the first live check of the regular self-update (two machines with the setting on, one by «Install
  now»).

## Release 2 — commit 60d5f9dd (2026-12-08)

- The gear ⚙ and the settings window in every look (language, look, theme, updates) instead of three controls on the
  bar; the setting «Update the bot by itself» (on by default) and «Install now» (docs/UPDATE.md §1).
- A regular update never interrupts a run: an account in a gate, LoW or an escort is logged out only back on an
  ordinary map.
- The release server's whole setup in the repository (`deploy/release-server/`, `scripts/release-server.sh`), a move
  to another server by one command (docs/UPDATE.md §3–6).
- Installed by hand on the machines that ran older builds (the last manual installation they need); one machine with
  the setting off.

## Release 1 — commit cb71c2f5 (2026-12-08)

- The protocol of game build 63878630 (commit bf5cd642) after the patch of that day.
- A plain message after a game patch instead of a script name (commit 42e4a2c6).
- The bot's own updates: signed manifest, archive check, install script, restart with the same accounts; after a game
  patch the accounts wait for the update (docs/UPDATE.md §2).
- Checked from outside the server: downloaded over the internet, SHA-256, signature checked by the release's own code,
  release number, address and key inside the jar.
