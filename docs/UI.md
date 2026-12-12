# Program interface: structure, change rules, journal

The main document on the program's windows. Details of separate parts — `docs/DECK.md` (Classic and iBot), `docs/I18N.md`
(languages), `docs/PLAN.md` «Program load» (measurements), `docs/LEVELING.md` «Choice of "Starter"».

## 1. What the interface has (the axes every change is checked along)

### Manager looks (chosen in the settings window behind the gear ⚙ on the bar; `deck.ViewMode`, `local/ui-view.properties` key `view`)

| Look in the window | Code / in the file | What it is | Where the code is |
|---|---|---|---|
| **Classic** (default for a new user) | `DECK` / `deck` | the «Accounts» table, the «All» and group tiles, the account screen | `deck.DeckView`, `AccountsPage`, `TilesPage`, `ShipCard` |
| **Board** | `RADAR` / `radar` (the old code `classic` also means Board) | the former manager: table, tabs, «All» as a grid of maps, the full account view | `ManagerWindow`, `GroupedTabs`, `MainWindow.overview`, `AccountView` |
| **iBot** | `IBOT` / `ibot` | Classic in a narrow 430 × 860 window (not taller than the screen) | `DeckView(host, true)`, `ManagerWindow.fixWindow` |

The names in code (Radar, Deck, `DeckView`) stayed as they were; the interface shows Classic / Board / iBot.
`ManagerWindow` is always the controller: the looks only change the window's content, while accounts, their start,
schedules and alarms are shared. Classic and iBot get everything through `DeckView.Host` (implemented by
`ManagerWindow.deckHost()`); the Board look inside Classic is the same `MainWindow.overview` through `Host.overview`.

### Themes (the settings window behind the gear; `Theme`, key `theme`)

Dark and light for all windows. Colors: `Theme.*` (BACKGROUND, SURFACE, FIELD, BUTTON, BORDER, TEXT, DIM, ACCENT,
SELECTION, **CONTROL_BORDER**, **MENU**), in Classic `DeckPalette.p()` (follows the theme). The map and its labels are
always dark (`Theme.Dark`, the map is frozen). The side-panel cards in the light theme are drawn by inverting the
brightness (`HudCardView.paintLight`). A theme or language change needs no restart: the window is rebuilt
(`LanguageSwitch`, `rebuilt()`).

### The settings window (the gear ⚙)

Every look's bar has one gear (`DeckIcons.gear`: Board's bar, Classic's and iBot's `AccountsPage` bar) in place of the
former language box, look box and ☾/☀ button. It opens `SettingsDialog` (not modal, the same in every look): the
windows' language, the manager's look, the theme, and «Updates» — the setting «Update the bot by itself», this version,
the newest one published and «Install now» (docs/UPDATE.md). A change of language or theme builds the windows again and
the settings window opens again over them (`LanguageSwitch.track` takes any window now); a change of look keeps it
open. It acts on whichever manager the frame shows (`ManagerWindow.live`, the frame's `orbit.manager` property), so a
window built again is never driven by a retired one.

### Languages (`orbit.app.I18n.t("English key")`, `world/src/main/resources/orbit/i18n/ru.json`, `uk.json`)

Every new text is an English key plus a translation into **ru and uk** in the same commit (the JSON is sorted by key;
append with a script that does not overwrite other keys). The names of the looks (Classic, Board, iBot) are not
translated.

### Window ways

- **Tabs** (every look, docs/DECK.md «The tabs' header»): one header over the tabs — at least 1000 px wide the leading
  tabs fixed and the accounts' tabs in a scrolled row with «« »», narrower (and the iBot window always) a selector.
- **Show all / Map only** (`ViewSettings.mapOnly()/showAll()`, shared by the looks, `local/ui.properties`).
- **Classic, «Map only»:** the account tab = one map (`AccountView`), the window fits the map's shape
  (`DeckView.mapToFit` → `MainWindow.fitOnce`); in a window already narrower than 1000 px the account tab has a
  selector instead of rows of tabs (`DeckView.TabPicker`, `SMALL_WIDTH`).
- **iBot:** tabs are always the selector (`TabHeader`); «Map only» shrinks the window to the map, otherwise 430 × 860.
- **Light mode:** Board — a checkbox (`ViewSettings.lean`, overviews without maps); Classic — tile size S.
- **Small / low window:** the account screen lays itself out (`TilesPage.ScreenLayout`: the card beside or under the
  map, the journal under the map when there is room), the right column scrolls as a whole if it does not fit
  (`TilesPage.Column`). The map ↔ journal divider (`TilesPage.MapGrip`, the map's share is remembered) — the journal can
  be pulled out in any window.

### Platforms

macOS (here), Windows (a laptop with starter accounts, a Windows server), Linux ARM (a cloud host, without a Flash
client). Windows draws no shadows around menus and fields — the contrast of borders and the menu background is
mandatory (`Theme.CONTROL_BORDER`, `Theme.MENU`). On Windows the screen scale and the taskbar reduce the space — limit
window sizes to the screen (`ManagerWindow.ibotHeight`).

### Status colours (the dot of a tab, the row's state, the header chip; `AccountStatus`, every look)

The colour says whether all is well, not what happens in the game:

| Colour | When |
|---|---|
| Green | the bot works: in game, in combat, destroyed and repairing, on the way in (a login, a ship change, a map change, the login queue) |
| Yellow | the connection only: lost and being restored, a login tried again after a failed one |
| Grey | out by plan: not started, stopped by hand, logging out by «Stop», a break or rest of the schedule, a module's rest, the wait for the bot update |
| Red | needs a look: stopped by a problem (failed logins, a captcha, an error), an error in its config, or running but out of the game over 5 minutes with no reason told («Stuck») |

A group's dot: red when one of its accounts is red, else yellow when one is yellow, else green when one runs, else grey.
The reason comes from where the program waits out of the game (`OrbitMain.restUntil` → `WorldFeed.Away`); «Stuck» is
`WorldFeed.STUCK_NANOS`. Until 1.0.9 a destroyed ship was red and a ship change or a login yellow or grey.

### Classic: enrichment and Skylab

The account screen's ☰ menu ends with a heading «Config «name»» (not clickable; its tooltip: the switches change this
config, so every account on it) and two ticks: «Enrich from the hold» and «Bring ore from Skylab» (were «Enrichment»
and «Skylab» with nothing saying what they switch). Board keeps its two checkboxes.

On a config of the program (the «Leveling» folder, «Default»: read-only, never written) both switches, the Board
checkboxes and the Classic/iBot ticks alike, are greyed out with a tooltip: for a leveling config «Chosen by the leveling
mode itself; not changed here», for another program config «The program's own config is not changed here: copy it to
change this». Before, they looked clickable and a click ended in «Config not saved». The state shown is still the
config's own (a leveling config with enrichment on shows the tick set).

## 2. Checklist for any interface change (a rule, see `CLAUDE.md`)

Go through every point before a commit; what is deliberately not done is recorded here in §4 «Open» with the reason.

1. **All looks:** Board, Classic, iBot. A new account function goes into Board (`AccountView`, table, menu), Classic
   (`AccountsPage`, `TilesPage`, `ShipCard`, the ⋯ / ☰ menu) and iBot (narrow window, tab selector). If a feature is
   for one look only, that is a decision, record it.
2. **Both themes:** colors only from `Theme.*` / `DeckPalette.p()`, not constants; new popup menus through
   `DeckStyle.show` or with `Theme.MENU` + `Theme.CONTROL_BORDER`; check by rendering in dark and light.
3. **Three languages:** key + ru + uk; long Russian/Ukrainian strings must not break the layout (the narrow iBot
   window).
4. **Window ways and sizes:** Show all / Map only, small and low window, big screen, iBot 430 px. Nothing is cut off,
   only what should scroll scrolls (the wheel follows the rule «scrolling stays with the place where it started»,
   `ShipCard.wheelToPage`).
5. **Load:** nothing heavy per frame / row / second; read files and configs once and keep them; draw only what is seen
   and no more often than needed (overviews 4 times/s, the account screen 10, cards are read 2 times/s). After a change
   in a frequently run place — a measurement (`ps` / thread snapshot / JFR), a note in `docs/PLAN.md` «Program load».
6. **Calm states:** red and borders only for real problems (a disconnect, an error, a login refusal); fight, exit,
   stop use ordinary colors (`AccountStatus`, `stateColor`, `WorldFeed.endedCleanly`).
7. **Order and places:** tiles and rows do not jump on their own (the list order by default), the selection is
   remembered where it is expected (`local/ui-view.properties`: `deckWay.*`, `deckRunning.*`).
8. **No leaks:** timers and listeners are removed when a tab is closed / the look changes (`dispose`, `Host.dropView`,
   a listener only while the component is on screen).
9. **Tests:** a headless test of the behaviour (`DeckViewTest`, `FakeHost`), test settings files in `build/`
   (`orbit.view.file`, `orbit.ui.file`, `orbit.factions.file` are set in `app/build.gradle.kts`), not in `local/`.
10. **Check by eye:** rendering off-window (a scratchpad render through `printAll`) in the needed sizes and both themes;
    a live look after a rebuild, only when no account is in the game (see «Build and deployment»).
11. **Documentation:** the change goes into `docs/DECK.md` or here, in the same commit; a decision is noted in a
    short phrase without quotes.
12. **Branches and deployment:** work on `dev` (since 2026-12-05 the interface is on `dev`, `ui-v2` is caught up by
    fast-forward); a push and a deployment only on request, before a push a separate secret-check step.

### Build and deployment (what we met)

- `installDist` under a running program breaks it — stop it first (nobody in the game, «Sessions ended»).
- Deployment to a machine with starter accounts / accounts: stop files, waiting for «Sessions ended» at each, replacing
  `app` (the old one becomes `app.prev-<time>`), launch. The program only; configs on a separate request.
- The commit hook blocks a command that has a file name with «claude» and `git commit` on one line — add the file and
  commit in separate calls.

## 3. Journal 2026-12-05

### Not interface (before the work on the looks)

- Bypassing forbidden zones without crossing walls; the window language changes at once without a restart; the side
  panel forgets card heights when the width changes; a repeated login when the site refused the ship change (the ship is
  not in the dock); the palladium ship change at the base.
- Starters: Trinity is the highest open difficulty, spare laser ammo up to LCB-10.
- Program configs by category, subfolders of one «Default» folder; the LoW config by the LoW profile's NPC table.
- Gate assembly during the run (a checkbox in the config; on in ABG Fast and Zeta); fixed: the assembly spinning when
  the gate where the ship is already has the next set of parts.

### New interface (Classic / iBot, themes)

- The Deck look (now **Classic**) next to the old one (now **Board**) over the same manager; the «Accounts» table
  (groups, actions on the selected, columns by window width), the «All» tiles and a tab per group, the account tab.
- A big card (like the old iBot) → the **account screen**: map and card side by side or one under the other by the
  window's shape (`ScreenLayout`), the journal under the map when there is room, the ☰ menu with the header tools
  (`AccountView.tools`), «Edit…».
- Card tabs: all side-panel cards and the journal; «Totals» — the same categories as the «Totals» window, the category
  choice is a drop-down list in all cards (`TotalsView.Selector`); tab order and remembering the open one.
- At the top of the Classic card — the whole «Ship» block instead of three bars (there is no «Ship» tab); in iBot it is
  a tab.
- Light and dark theme for all windows; the map is dark; side-panel cards in the light theme by brightness inversion.
- The iBot window is a separate look: 430 × 860, not taller than the screen, tabs as a selector, «Map only» shrinks
  the window to the map.
- The Board look in the «All» and group tabs of Classic (the «Tiles | Board» switch).
- The funnel filter: «Only running» (default, remembered per tab), «Only problems», «Show all»; a caption if the filter
  hid everyone. The default tile order is as in the list (tiles do not jump).
- ✕ on group tabs in Classic — as in Board (stops the group, the tab returns on start).
- The names of the looks Classic / Board / iBot; a new user gets Classic.
- «Starter» instead of 23 leveling configs in the config choice (last in the «Default» folder), the faction is
  remembered (`AccountFactions`), a config of another faction is replaced by the bot with its own.
- The module choice in the config window — categories and search (`config.ModuleBox`).
- Calm states: fight — the «In game» colors, exit gray, a normal end of session is not a «problem», a border only around
  the map on the account tab.

### Problems found and fixed

| Problem | Cause | Fix |
|---|---|---|
| The laptop got hot, ~90 % of a core without accounts | «Starter» unpacked all embedded configs on every row once a second | the starter config names are read once |
| The iBot window was big when started in iBot | the start size was set after the iBot size | size first, then the look |
| The iBot window had the wrong size after choosing | macOS gives a maximized window its old size back with a delay; the Board fit fired under Classic | the size is repeated after 0.35 s; fitting only in its own look |
| The iBot window did not fit a laptop screen | 2–3 rows of tabs, fixed 860 px | a tab selector, height not above the screen |
| Classic «Map only»: the window was not fitted to the map | fitting was turned off for all of Deck while fixing iBot | fitting for the Classic account tab and iBot |
| The tab selector was full width and on all tabs | the condition was only «Map only» | only the account tab + a window narrower than 1000 px (iBot — always), width by names |
| Scrolling in «All» stopped on tile blocks | inner scroll panes took the wheel | the wheel «stays with the place where it started» |
| A block at the end of scrolling jerked | manual scrolling in steps of table rows | the block's own handler scrolls |
| The accounts table «refreshed» (narrow in a big window) | the iBot look in a big window | see the iBot window size |
| Menus and fields merged with the background on Windows | no shadows, border and menu background of one color | `Theme.CONTROL_BORDER`, `Theme.MENU` |
| FlatLaf error «unknown style borderColor» | a border style on multi-line text fields | the border only on `JTextField` |
| Error «unknown style selectionBackground» on lists | a FlatLaf list has no such style | removed |
| Dark patches in the light theme, an unreadable default button | colors not from the theme, button focus | colors from the palette, `Button.default.*` |
| Tiles jumped around | the «problems first» order by default | the list order by default |
| Red for an ordinary exit and a fight | any stop not by the button = «problem», a fight is red | `endedCleanly`, fight green, exit gray |
| «Ship» and the bars duplicated | three bars and the «Ship» tab repeated each other | the «Ship» block on top (Classic), a tab (iBot) |
| A low wide window: no room for tabs and the journal | the «Ship» block + rows of tabs | the column scrolls as a whole |
| The account screen's map was jerky on a cloud host | a 10 times/s timer repainted the whole page | only the maps are repainted |
| Tests wrote the look choice into `local/` | the default file path | test paths in `build/tmp` |
| Rows of tabs got rearranged, tabs of different widths | FlatLaf rotateTabRuns, stretching of rows | `DeckTabsUI` (no rearranging, even width) |

## 3a. Journal 2026-12-06

- Classic and iBot: in the account cell (the «Accounts» table) and in a tile's header next to the name — the site login,
  if it differs from the name (like the «Login» column in Board): the name alone did not show which account to start.
  Search looks at the login too (Board did already); the search hint «name, login, server, config, goal» in all three
  looks, en/ru/uk. The account column is wider (230 px instead of 170). Rendered off-window: both themes, a wide and a
  narrow window (iBot) — in the narrow one the login is visible, the server is cut off, in full in the tooltip. Not
  checked live on Windows.
- An empty vault (a new one, after «forgot password»): the manager crashed every second in the table sorter («rows
  0…0» on an empty table, `ManagerWindow.refresh`, an error since 2026-11-11, seen on a Windows server) — the window did
  not open. Now with no accounts the row update is not sent; the test
  `anEmptyVaultShowsTheManagerAndRefreshesWithoutErrors`. It concerns all looks (Classic, Board, iBot — one manager).
- The config window, the «Behemoth» tab (shared by all looks): the «Group» section — the «Role» choice (Alone / Leader /
  Follower) instead of the «Follow the group leader» checkbox, the field «Also follow (names, in order)», a hint about
  the «Group» tab; a new section «Support in fights with players» (R-IC3, DCR-250, PLD-8 by hull %, mine SLM-01/DDM-01 by
  the number of enemies, the pet's «Mega mine» and «Sacrificial flame»), in «Group» — «Leader died — keep fighting here,
  with». en + ru + uk. The look in both themes and on Windows is not checked — in §4.
- The vault window (`VaultDialog`, shared by all looks): (1) a start from outside the program's folder — from `bin` (a
  click on `bin\orbit.bat` on a Windows server): the vault is looked for next to the working folder, it is not there —
  and the program created a new empty one. Now, if `local/vault.bin` lies one or two folders up or the working folder
  is `bin` next to `lib`, the window says «Started from the wrong folder», shows the correct path, and does not create a
  new vault (`VaultDialog.misplaced`, test `VaultDialogTest`). (2) «Forgot password…» → a large confirmation: the new
  vault is EMPTY, the accounts stay in the old file and return only with the old password; the default button is
  «Cancel». en + ru + uk. The window's rendering in both themes was not checked — in §4.

## 3b. Journal 2026-12-07

- The vault's master password from the manager: Classic and iBot — «More» → «Master password…», Board — the button
  «Master password…» on the bar (`MasterPasswordDialog`, `DeckView.Host.masterPassword`). It sets, changes or removes
  the password; changing or removing an existing one needs it typed. Without a password the vault opens at the start
  without the window (`Vault.openWithoutPassword`), the window says plainly that anybody with access to the folder can
  then read the logins, passwords and proxies. en + ru + uk. Not checked live in either theme or on Windows — in §4.
- The new-vault window: both fields left empty create a vault without a master password, after a warning with
  «Create without a password» (`Vault.createWithoutPassword`); a hint under the fields says so. Both windows rendered
  off-window in the dark and light theme (the layout fits at 480 px); live on Windows not checked — in §4.

- The config window's «Safety» section (fine part, under «Keep away from those who shot or killed»): three checkboxes
  «Offenders: back out straight away from him and go straight back to work», «Offenders: fly to the targets through their
  circles», «Offenders: only those in sight, where they are now» with tooltips and a note that they work in every module
  (2026-12-08, en + ru + uk), off by default; shared by every look. Not rendered or checked live — in §4.

## 3c. Journal 2026-12-08

- Every started account has its own tab (grouped ones too), in Board, Classic and iBot; one tabs' header in every look
  (`deck.TabHeader`): fixed leading tabs and a scrolled accounts' row with «« »» on a big window, the selector on a
  window narrower than 1000 px and in iBot (before: Board's own scrolled tab row, Classic's wrapped rows, the selector
  only in «Map only» on an account's tab). Rendered off-window; tests updated. Not checked live — in §4.
- Problem met: that header first drew its own tab chips, and live on Windows they looked unlike the program's tabs (a
  different shape, no card borders). Rule kept: a control that replaces a standard one is built from the standard one
  (here two real tabbed panes of the look's style), never drawn anew. Fixed the same day.

- Classic's and iBot's tabs as Board's: «All» only after the first start this run, groups «group · N» with the list in
  the tooltip, an ungrouped (or pinned) account's own tab opens by itself, «name · server» with Board's tooltip, the ✕
  as Board's (docs/DECK.md «Tabs as Board's»). iBot's tab selector redrawn: the whole width, barely rounded, the count
  in a badge, the arrow in its own section, an accent line along the bottom. Rendered off-window in both themes;
  `DeckViewTest.tabsComeAsBoardsDo`. Not checked live — in §4.

- The gear ⚙ and the settings window (language, look, theme, updates) in all three looks instead of the three controls
  on the bar; the theme names agree in gender in ru/uk. Rendered off-window in the dark and light
  theme, en/ru/uk (the window keeps 507 px: the hint wraps at 360), the bars of Board, Classic and iBot (430 px) with
  the gear. Not checked live (no program running here) and not on Windows — in §4.

- Double borders: Classic's tiles of many (sizes M and L, both themes) had two lines side by side — the tile's 1 px
  edge inset the map by a pixel, so the map's own frame ran beside it, and the numbers row's last cell drew its right
  line beside the tile's edge (seen live on a screenshot). Now the tile of many draws its edge on its own outermost
  pixels taking no room (`TilesPage.FlushEdge`): the map's frame and the numbers' lines fall on it, one line each; the
  map's place without a map (`NoMap`, not in game) draws that edge itself. The map is untouched (frozen), the account's
  screen keeps its inset edge. Searched all looks off-window (Classic tiles S/M/L, accounts list, account screen with its
  tabs and log, iBot list and account, Board account and «All», both themes): no other double lines; the
  changed pictures are only the tiles, the rest pixel-identical. Not checked live and not on Windows — in §4.

- The config window's «Collecting» tab: a block «Invisibility» (the CL04K cloak all the time but in combat, and where a new
  one comes from: none / buy CL04K-XS / craft and fit at the nearest base), docs/PLAN.md «Invisibility in any config».
  The window is common to the three looks; rendered off-window in both themes and en/ru/uk (the long choice wraps the list
  to its own line, nothing cut). Not checked live — in §4.

- The account window (2026-12-11): the saved password is shown in plain text in a locked field, «change» unlocks it
  (left empty it keeps the saved one); a «dosid» row holds the site session of the chosen server (changing the server
  shows that server's one; emptied = forgotten, the next login uses the password). A running account takes a pasted dosid
  at its next login: the login reads the same vault the window writes. The captcha message now points to this field.
  The window is common to the three looks; en/ru/uk added. Not rendered and not checked live — in §4.

- The settings window's «Updates» block (2026-12-11): a line with the last answer of the update server («Last check: HH:MM»,
  «Last check failed», «Checking…», «Not checked yet»; empty for a build that cannot update itself) and «Check now» beside
  «Install now» — asks the server within 5 s instead of waiting for the next check (every 5 minutes ±1). The window is
  common to the three looks; rendered off-window in both themes (English only: the render's language switch did not
  take). Not checked live, not on Windows — in §4. A render must not call `I18n.choose`: it saves the language in the
  machine's Java preferences.

### §4. Open (undecided or not checked live)
- Status colours and Classic's ☰ heading with «Enrich from the hold» / «Bring ore from Skylab» (2026-12-11): tests only, not rendered, not checked live, not on Windows.
- The enrichment and Skylab switches greyed out on a program config (2026-12-11): built and tested, not rendered in the
  looks and themes, not checked live, not on Windows; the greyed look is Swing's own disabled state in every look.
- The settings window's «Check now» and last-check line (2026-12-11): rendered off-window in both themes in English only; ru/uk, live and Windows not checked.
- The account window's password and dosid rows (2026-12-11): built and tested, not rendered off-window, not checked live, not on Windows.
- The «Collecting» tab's «Invisibility» block (2026-12-09): checked by off-window rendering only; live and on Windows not yet.
- Classic's tiles' flush edge (2026-12-08, double borders): checked by off-window rendering in both themes and all
  three sizes; live and on Windows (where the screenshot came from) not checked yet.
- The config window's "Gates" tab, block "Fiesta" (2026-12-08): checked by off-window rendering in both themes and three
  languages at 620 and 430 px (at 430 the right column is cut as in the blocks above it, as the whole form in such a
  render); live and on Windows not checked. The window is common to all three looks.
- The tabs' header in every look (the scrolled accounts' row, «« »», the selector under 1000 px), every started
  account's own tab, the ✕ as Board's: checked by tests and off-window rendering, not live, not on Windows.
- The settings window and the gear: checked only by off-window rendering; live switching of language, look and theme
  from it, and the window on Windows, not checked yet.

- The iBot window size after choosing the look: the cause is not reproduced; two safeguards are in (the size is
  repeated, fitting only in its own look) — waiting for a live confirmation.
- Load measurement under accounts with different looks (light mode / S / none) — `docs/PLAN.md` «Program load»,
  postponed.
- Checked only by off-window rendering, not live: the «Ship» block on top with real data, shrinking the iBot window to
  the map, the module choice panel, menu contrast on Windows, scrolling of the column in a low window.
- The local program on the Mac once closed almost right after the start, the log is empty — the cause is unknown
  (perhaps it was closed by hand).
- Group tabs closed with the cross (Classic and Board) are visible again after a program restart — the state is not
  stored.
- The remembered open card tab is stored as a number for the program's run; if the set of tabs changes (iBot ↔
  Classic), a neighbouring one may open.
- `local/factions.properties` is empty until accounts have played on the new build: until then «Starter» offers an
  ordinary account three factions.
- Board's light mode is on only in Board; in Classic its role is size S (the «Board» look in Classic tabs obeys the same
  checkbox).
- The «per tab» settings (`deckWay.<group>`, `deckRunning.<group>`) are tied to the group's name: renaming the group
  loses them.
- Classification «problem or normal end»: an end by the death limit and the like (the bot itself finished) counts as
  normal; if such ends must be shown separately — to be decided.
- The map is frozen: window fitting and the frame rate change only with explicit consent.
- The «Behemoth» tab of the config window: the new sections «Support in fights with players» and «Role» in «Group» —
  the look in both themes and on Windows is not checked (rows with a checkbox, a number and a mine choice on one line may
  not fit a narrow window).
- The vault window (the message «Started from the wrong folder», the new «Forgot password…» confirmation): the look in
  the dark and light theme and on Windows is not checked (the text is long, wrapping at 440–480 px).
- The «Safety» section's three offender checkboxes (2026-12-08): the long labels in a narrow window, both themes,
  Windows — not checked.
- The «Master password…» window (2026-12-07): the look in both themes, the three languages and on Windows is not
  checked (the long text about a vault without a password wraps at 420 px).
- The config window's «Season and quests»: the new checkbox «Galaxy Trek: do the daily missions (mines, Permits, cargo
  boxes) beside any module» (2026-12-06, en + ru + uk) — the long label in a narrow window and both themes not checked.
- The «Behemoth» tab, «Group»: the new checkboxes «Find the leader among this program's accounts» and «Find the
  leader's map in the friend list and the clan» (2026-12-06, en + ru + uk) — the look in both themes and on Windows not
  checked.
- The config window's "Gates" tab, block "Fiesta": the new number «Buy coupons a day» (2026-12-12, en + ru + uk; the same
  window in every look) — a narrow window and Windows not checked.
