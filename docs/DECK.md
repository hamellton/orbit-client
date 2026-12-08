# Classic (Deck in code) and iBot — manager looks (on `dev` since 2026-12-05)

> The general structure of the interface, the change checklist for all looks, themes and languages, and the 2026-12-05
> journal are in `docs/UI.md`.

Chosen setup (2026-12-05): the present manager look — **Radar** (a big map, cards at the side) — stays as it is, whole;
next to it a second look is built — **Deck** (accounts as a table, tiles and cards, closer to the old iBot), in the
colors and elements of our program. The names of the looks are chosen, the same in all languages. The looks do not
overlap, switch without a restart, and accounts keep playing during a switch. The main point is to break nothing in
Radar.

The work goes on the `ui-v2` branch; into `dev` only on request. Mockups (local, not in git):
`local/mockups/accounts.html`, `local/mockups/tiles.html`.

## How it works

- The account manager (`ManagerWindow`) always works, in any look: its update every second shows alarms, opens tabs for
  the LoW helpers, closes stopped groups, holds the accounts' runners. So Deck does not replace it: the switch changes
  only what is shown in the window (`ManagerWindow.showView`) — the Radar tabs or Deck (`orbit.app.gui.deck.DeckView`).
- Deck only reads what the manager already knows and asks the manager to act (`DeckView.Host`). It does not touch the
  bot's logic, login, modules or configs.
- The look choice is `orbit.app.gui.deck.ViewMode` (Radar / Deck; the value `radar` or `deck`, the earlier `classic` /
  `new` are still read), stored in its own file `local/ui-view.properties` (the window's general settings
  `local/ui.properties` are not touched). No file or an unknown value — Radar.
- The switch is a drop-down list next to the language choice in both looks. The choice applies at once and is
  remembered.
- Leaving Deck (`DeckView.dispose`) stops its timer; on a language change the manager is rebuilt and builds Deck anew,
  the old one is released — nothing accumulates.
- The map is frozen: Deck draws it with the same code and without changes; everything new is under the map.

## Stages

1. Done (2026-12-05): the look switch and a Deck stub, switching back and forth without a restart.
2. Done (2026-12-05): the «Accounts» tab in Deck (`deck.AccountsPage`, a row is `deck.AccountRow`, built by
   `ManagerWindow.deckRow` from the same data as a Radar table row and the account tab):
   - «Start / Stop» work on the selected rows (one, several with Ctrl/Shift, a whole group — select its header);
     «Start checked» — as in Radar, only the checked ones (an account that works on another machine is not checked
     there and will not start); «Stop all», «Add…»;
   - «Problems N» — a list of accounts with a problem (stopped by themselves, an alarm), a click shows only them;
     language, look, «More ▾» (configs, the LoW group, sets);
   - filters: search, all / running / problems / stopped with counts; split by groups, by servers or one list;
   - the table: a group is a section with a header (running out of how many, red on a problem, sums of uridium and
     credits per hour, deaths, ▶ ■ buttons for the whole group), a click on the header collapses it; problem rows first
     in a section; columns — account (state dot, the site login if it differs from the name, and the server; in full in
     the tooltip), what it does (the module's line or the goal; for a problem account the reason in red), map, HP bar,
     config (a click opens the config menu by folders, Default with subfolders; the account switches at once),
     uridium/h, credits/h, deaths, session, the ■/▶ and ⋯ buttons;
   - the row menu (right button or ⋯): open the tab, start/stop, config, check the proxy, group, LoW group, edit,
     delete;
   - at the bottom the totals of all: running, Σ uridium/h, Σ credits/h, deaths per session, problems.
   All actions are methods of the Radar manager (`DeckView.Host`, implemented in `ManagerWindow.deckHost`): the account
   is selected in the Radar table and its own method is called — the same dialogs and checks. A double click for now
   opens the account tab in Radar (switches the look); an own account tab is stage 5.
3. Done (2026-12-05): «All» in Deck (`deck.TilesPage`): on top a summary of all (running, uridium/h, credits/h, deaths,
   problems) in the colors of the side-panel cards; a tile per account is the program's map (`MinimapPanel` in overview
   mode, the same code and look as in Radar's «All»; a new instance per tile, repainted 10 times a second only while the
   page is on screen and the window is not minimized — the overview rule of Radar) and under it a card: name, server,
   config (a click opens the config menu), what it does or the reason of a problem (red), uridium/h, credits/h, deaths,
   ■/▶ and ⋯ (the account menu). The frame: red — a problem, yellow — a transition (login, relogin), otherwise the card's
   color. Size S (without map and numbers — for many accounts), M, L (larger; the card as in iBot — stage 4); order:
   problems on top, by groups, by name; «Only problems»; «Start checked», «Stop all». A double click on the map opens
   the account tab.
4. Done (2026-12-05): tile L — a card as in the old iBot (`deck.ShipCard`, the data is `deck.AccountDetails`, built by
   `ManagerWindow.deckDetails` from the world snapshot and the account's session, read-only): under the map and name —
   «Configuration 1 | 2» (the one on the ship now is highlighted; switching comes later), three thick bars with numbers
   in the center (HP, shield, hold — the colors of the account tab's bars) and tabs: «Totals» (credits, uridium,
   experience, honor — per session, per hour, total on the account, like «User» in iBot), «Ammo» (lasers and rockets,
   how much is left), «Gates» (a gate being built or set up: parts and lives). In L the row of three numbers is removed
   (they are in the «Totals» tab), in S the map and numbers are removed.
5. Done (2026-12-05): group tabs and account tabs in Deck (`DeckView`):
   - after «All» a tab per group (by name), the title as Board's «group · N» (N = its accounts started this run, the
     tooltip lists them; before 2026-12-08 it was «group  running/total»), the dot is the worst state (red — a
     problem, green — someone works, gray — all stand); inside the same tiles (`TilesPage` with a group): a summary of
     the group, «Start group» / «Stop group». A group is gone — its tab too;
   - a double click (on a table row or a tile's map) and «Open the account tab» open the account tab in Deck itself,
     Radar is no longer switched on: the tab is the same account view as in Radar (`AccountView`: map, cards, journal),
     but its own instance (`Host.accountView`); it is closed by its own ✕, the view is released (`Host.dropView` →
     `AccountView.dispose`: timers and journal subscriptions), on leaving Deck all are released.
   The pages get the manager through a wrapper (`DeckView.local`): the same, only «open an account» is a Deck tab.

## Fixes after the first live look (2026-12-05)

- The size choice (and other Deck switches) showed a wrong item after a tab change: the selected one looked ordinary
  and the focus frame looked like the choice. Now the selected item is filled with the selection color and bold,
  buttons without focus (`DeckStyle.toggle`).
- ▶/■ and ⋯ on a tile — right under the map, next to the name, large, with a word («▶ Start», «■ Stop»), width by the
  text.
- The config on a tile and in the «Accounts» table — like a closed drop-down list: a field, a frame, the name (a long one
  with «…»), a clear arrow (`DeckStyle.ConfigButton`, `ConfigCell`); a click opens the config menu.
- The L card is compact: the tabs «Totals / Ammo / Gates» are five rows high, longer ones scroll inside (no empty strip
  under a short tab).
- The account tab in a narrow window (narrower than 900 px) shows the L card, as on «All» (`TilesPage.single`), in a wide
  one the full account view; it switches itself when the width changes (`DeckView.AccountTab`).
- A narrow window on «All»: the tiles are rearranged into fewer columns instead of going past the edge.
- The iBot logo at the start of Deck's «Accounts» top bar, next to it the language choice and the Radar / Deck switch —
  as in Radar.

## As in iBot: pause, icons, all tabs, themes (2026-12-05)

- Pause is the same as the «Pause» button in the account view (`BotRunner.setPaused`: the module waits, the ship moves
  only on map clicks; `Host.pause`). In a table row a second button (❚❚ / ▶ resume), in the row menu «Pause» /
  «Resume», on top ❚❚ for the selected, ▶ resumes the selected ones on pause and starts the stopped ones; on a tile
  three buttons as in iBot: ▶ (start or resume), ❚❚, ■, then ⋯. In «What it does» — «Paused · …» in yellow.
- Icons instead of words (as in the old iBot, `DeckIcons`, drawn with shapes — sharp at any screen scale): ▶ ❚❚ ■,
  ▶▶ (start checked), ■■ (stop all), ＋ (add), ⚠ N (problems), ☰ (more); the word is in the popup tooltip.
- The L card: the tabs «Totals», «Ammo» and all side-panel cards of the account view — State, Ship, Target, Attackers,
  Boosters, P.E.T., Session totals, Group, Quests, Gates, Skylab, Enrichment — and «Journal»; the card is drawn by the
  same code as in the side panel (`gui.HudCardView` over `Hud.blocks`), the journal is the account's `LogPanel`; a tab
  is created on first opening and released together with the tile. The tabs are in rows, as in iBot (not one line with
  arrows), and so are the tabs of Deck itself.
- The «Totals» tab of the big card is the same as the «Totals» window (`gui.TotalsView` from
  `InfoWindows.totalsParts`): its own tabs «Income and activity», «Collected», «Loot», «Spending», «NPC», «Gates», each
  per session / per hour / today, updated once a second. Instead of these tabs there is one drop-down choice (since
  2026-12-05 in all cards, not only in the iBot window; the separate «Totals» window still has tabs)
  (`TotalsView.Selector`: «Totals · <category>», number N/6, an arrow; a list with a check mark at the chosen one, the
  mouse wheel flips through) — six rows of tabs took half the card.
- The mouse wheel over a card's tab scrolls it while there is room, then the page (`ShipCard.passWheelAtEdge`).
- Two Deck themes: the light one — the colors of the old iBot, more modern (silver panels, white tables, a green HP
  bar, blue shield, yellow hold) — the default, and the dark one — the program's colors. The theme is chosen in the
  settings window behind the gear (docs/UI.md); the choice is stored in `local/ui-view.properties` (`deckTheme`), Deck is rebuilt at once. The palette is
  `deck.DeckPalette`; standard elements are painted by a FlatLaf style on each element (`DeckStyle.apply`, menus —
  `DeckStyle.show`), the program's general theme does not change: Radar and the other windows stay as they were. The
  map, the full account view, the side-panel cards and the journal are not recolored (`DeckStyle.keep`).
- The light theme without dark patches (2026-12-05): while an account is not in the game, a tile shows its own stub
  instead of the map in the theme's colors — a grid and «Not in game» / the state (`TilesPage.NoMap`; the map itself is
  untouched, it is frozen); tabs have the colors of the selected, hovered and focused ones set explicitly (the dark
  theme's white words were unreadable on a light tab); drop-down lists, their lists, scroll corners — in the theme's
  colors; the yellow «pause» is darker to read on white. The side-panel cards in the L card's tabs are drawn by their own
  code in dark colors; in the light theme the finished picture is recolored: lightness reversed, the same hues
  (`HudCardView.lighten`) — Radar's side-panel code and colors do not change. The journal in a tab is in the theme's
  colors. Only the map itself (the game's picture) and the full account view in the account tab of a wide window (that
  is the Radar view) stay dark, as do the tooltips (shared by the program).
- The scrollable part of the L card is 380 px instead of 150 (more than twice): most cards are seen whole.

## Themes for the whole program (2026-12-05)

A light and a dark theme for all windows, not only Deck: the manager (Radar and Deck), the account view, the journal,
the config window, dialogs, hangar, totals. One theme for everything, chosen with the language and the look in the
settings window behind the gear in every look. Switching is like a language change: windows are closed and opened in the same places, the manager
is rebuilt over the same accounts, they keep playing (`ManagerWindow.toggleTheme`). The choice is stored in
`local/ui-view.properties` (`theme=light|dark`, the earlier `deckTheme` is removed); the default is dark, as it was.

- `Theme`: two palettes; the colors `Theme.BACKGROUND …` are taken from the chosen one (no longer constants),
  `Theme.switchTo` sets FlatLaf Light or Dark with the palette's colors and updates all windows (`FlatLaf.updateUI`).
- The map and everything on it (the minimap, its bars and labels, the zone editor) is always in dark colors
  (`Theme.Dark`, `Hud.TEXT/DIM` constants): the game's pictures are dark, the map is frozen.
- The side-panel cards are drawn by their own dark code and recolored whole in the light theme: lightness reversed, the
  same hues (`SidePanel` → `HudCardView.paintLight`, at the screen scale — sharp on Retina).
- The journal (`LogPanel`): row background, warnings, errors, totals — light shades on white; the colors of sections and
  accounts are the same hues, but darker, to be readable (`LogPanel.ink`). The «Journal» strip above it (`Splits`) is
  silver.
- Small things: «Start» in Radar is an accent with white words; the state in the Radar table is darker on light; config
  check warnings in dark yellow and red; the selected journal button has white words (before, a set color overrode the
  selected one's color).
- Deck takes its palette from the same theme (`DeckPalette.p()`).

Checked with screenless snapshots: the manager, the account view and the config window in both themes, Deck in both; the
dark theme as before.
- «All» without a summary on top (the totals are in the bottom row of «Accounts»); the order (⚠ problems on top, ▤ by
  groups, AZ by name), «Only problems» (the funnel), ▶▶ / ■■ (start checked / stop all; on a group tab — the group) — as
  icons with the word in the tooltip.
- Translation: «Gates: nothing to run (…)» was translated by pieces (a mix of Russian and English) — the template
  «Gates: {}» fired before the longer piece; both whole strings were added to `log-ru.json` / `log-uk.json`.

## The iBot window and three window ways (2026-12-05)

Three window ways in Deck: «Show all», «Map only» (both are the earlier settings of the account view, `ViewSettings`)
and «iBot window» (Deck only, `deck.DeckWindow`, stored in `local/ui-view.properties`: `deckWindow=ibot`). The choice is
in the account view's menu next to «Map only» / «Show all» (the «iBot window» item is visible only in Deck) and in the
«Window» submenu in Deck's menu (☰ and the account's ⋯).

- «Map only» — as before Deck: the account tab always shows the program's account view (one map), at any window size.
  The L card in the account tab — only with «Show all» and a window narrower than 900 px.
- «iBot window» — a window like the old iBot's: 430 × 860, the size does not change (`ManagerWindow.fixWindow`; on
  leaving the way or Deck the window is free again, where and as it was). The account tab is a card (map, buttons
  ▶ ❚❚ ■, config, configuration 1 | 2, bars, tabs below); «All» and groups are S tiles in one column; «Accounts» is a
  narrow table: account, what it does, buttons (the other columns return to their places on leaving). Turning «iBot
  window» on removes «Map only».
- In «Map only» and the «iBot window» the tabs on top (Accounts, All, groups, accounts) are of one middle width
  (110–150 px, rows when there is not enough room).
- The «Accounts» table works with the model's column numbers (columns may be hidden).
- Fixed: Deck's drop-down style set selection colors that FlatLaf does not have — an error went to the log.
- The iBot window, fixes after a live look (2026-12-05): the map in the account's card (its tab) is live, as in the Radar
  tab (`Host.liveMap`, `MinimapPanel` not in overview mode): a click — fly, a portal — jump, the right button — orders
  and window ways (Show all / Map only / iBot window); tiles of many accounts are still the overview map (a double click
  — the tab). Rows of tabs are not rearranged (`TabbedPane.rotateTabRuns` false: the selected tab's row moved down, the
  order got confused). The «Accounts» table: the group header is one line with «…» (HTML wrapped it to a cut-off second
  line), «running / total» is in the «What it does» column; the bottom line is the totals whole, the hint hides in a
  narrow window (they overlapped). Translation: the account's «Stopped» is the Russian singular (it was the plural, same
  as the filter); the Radar and Deck filters are a separate phrase «Stopped ones».
- The Deck tabs (`DeckView.DeckTabsUI`, own styling over FlatLaf): rows are never rearranged; in the «iBot window» and
  «Map only» every tab is 140 px wide, rows are not stretched to the edge (one tab took a whole row). The row with the
  first tabs is next to the content, as in the old iBot.
- In the iBot window «All» and groups show tiles of the chosen size S / M / L in one column (before, the size was
  replaced by S and the choice did nothing).
- Fixed: when the program was started in the iBot look the window became big again (the usual start size was set after
  the iBot size) — a narrow iBot table in a wide window. Now the usual size first, then the look, the window centered.
- Fixed: the iBot window got a wrong size after choosing the look — a maximized macOS window was returned to its
  earlier size with a delay, over 430 × 860 (the size is set once more after 0.35 s); fitting the window to Radar's map
  («Map only») no longer fires when Deck or the iBot window is shown. Deck's style no longer sets a border color on
  multi-line text fields (FlatLaf has none — an error went to the log).

## iBot — a third look instead of a window way (2026-12-05)

The «iBot window» as a way inside Deck is removed: it changed Deck (the table, the window size on tab changes), and
there was no way to change the way while an account has no map. Now iBot is a third look in the same switch as Radar and
Deck (`ViewMode.IBOT`, `view=ibot`): it is Deck in the narrow window of the old iBot (`DeckView(host, true)`): 430 × 860,
the size does not change, tabs of one width, a narrow «Accounts» table (account, what it does, buttons; the group
header is one line, «running / total» next to it), «All» and groups are tiles of the chosen size in one column, the
account tab is a card with a live map. Deck is as before the iBot way: the whole table, the group header with the
number next to it, a free window; «Map only» as it was (the account tab is the program's map, tabs of one width). The
«iBot window» item is removed from the account view menu and the «Window» submenu (`deck.DeckWindow` deleted). The
account menu is on the right button over the whole tile and card (on the stub without a map, the overview map, the name,
the bars), not only on ⋯; the live map keeps its own orders menu.
- Fixes after a live look (2026-12-05, evening): the default button in the light theme is always an accent with white
  words, and with focus too (in the «Stop» window it was light with white words; `Theme`:
  `Button.default.focusedBackground` and neighbours). The account card (the account tab in iBot and in a narrow window)
  does not scroll as a whole: the map on top in its own shape, under it buttons, config and bars, the tabs below take the
  rest and scroll themselves (`TilesPage.single`, `Shaped`). Deck and iBot tabs have separators between tabs
  (`showTabSeparators`, a line darker than the frames). The «Accounts» table at any window width: the group header is one
  line with «…», «running / total» is in the «What it does» column; the account name does not wrap; columns that do not
  fit hide one by one (session, deaths, credits/h, HP, map, uridium/h, config) and return to their places when widened
  (`AccountsPage.fitColumns`); every column has a minimum width; the hint in the bottom line only when it fits next to
  the totals.

## The account screen (2026-12-05)

The account tab in Deck with «Show all» (and in the iBot window) is a screen like the iBot card, without scrolling the
whole page: a live map and a card (name, ▶ ❚❚ ■ ⋯ ☰, config and «Edit…», what it does, configuration 1 | 2, bars HP /
shield / hold, tabs). Only the content of the open tab scrolls. «Map only» is still the program's account view (one
map); Radar did not change. The rollback point before this work is the tag `ui-v2-before-account-screen`.

- The layout by window size (`TilesPage.ScreenLayout.place`, changes on the fly): the card on the right (a third of the
  width, 360–560 px, wider when the map hits the height) or under the map (not lower than 330 px) — whichever gives the
  map more room; the map is always in the shape of the game's 700 × 436 minimap, centered in its part. A window lower
  than ~420 px — only the card. Checked by a test on all sizes 300 × 300 … 3840 × 2160 (no overlaps, nothing sticks out).
- With the card on the right and room left under the map (from 100 px) — the account's journal (`LogPanel`) is there, the
  full width of the map.
- ☰ — the account view's header tools as one menu (`AccountView.tools`): «Edit config…», Windows (hangar, totals,
  enrichment, Skylab, packets, refresh data), Client (watch, play by hand, the account's site, install / set the
  client), More (configs, group, in-game name, statistics reset; «Blocks…» is not needed — there is no side panel),
  the checkboxes «Enrichment» and «Skylab». The items do the same as the header buttons.
- Card tabs: Totals, State, Ship, Boosters, Gates, Quests, P.E.T., Skylab, Enrichment, then Ammo and the rest (Target,
  Attackers, Session totals, Group), the last is Journal. The open tab is remembered for the account (while the program
  runs: after a theme or look change the same one opens). The same order in the iBot window.

## The «Radar» look in the «All» and group tabs (2026-12-05)

On the tab bar of «All» and of each group there is a «Tiles | Radar» switch. «Radar» shows Radar's «All» page by the
same code (`MainWindow.overview` through `Host.overview`): maps as a grid, the «Show:» row with checkboxes, the journal
of all accounts below; in a group only its accounts. A click on a map opens the account tab in Deck (the account
screen). Size, order and «only problems» are hidden in this look (they are for tiles), the start and stop buttons stay.
The choice is stored for every tab in `local/ui-view.properties` (`deckWay.*` for «All», `deckWay.<group>`). The Radar
page is made anew when the tab's account list changes, and released (timers, journal) on returning to tiles. Tests write
the look choice to `app/build/tmp/test-ui-view.properties`, not to `local/`.
- Fixed: on «All» and in groups the page's wheel scrolling stopped when the mouse hit the journal, the totals or an L
  tile's tab. Now scrolling «stays» with the place where it started (as in browsers and macOS, `ShipCard.wheelToPage`):
  a page scrolled by the wheel keeps moving over parts of tiles until the wheel has stood for 0.5 s; with the mouse on
  the journal, the totals or a tab the wheel scrolls them; having reached the end, the scrolling in the same movement
  does not jump to the page (a new movement after a pause does). On the account screen as it was. The part's own handler
  does the scrolling itself (FlatLaf's smooth scrolling, the journal's «follow») — manual steps by rows jerked at the
  end.

- Config choice in Deck (the config menu in the table, tiles and on the account screen) — as everywhere since
  2026-12-05: instead of the «Leveling» folder an item «🎓 Starter» — last in the «Default» submenu
  (docs/LEVELING.md «Choice of "Starter"»); an account on a starter config is shown as «🎓 Starter · EIC x-2».

- Load (2026-12-05, docs/PLAN.md «Program load»): the small maps of the «All» and group tiles are drawn 4 times a second
  (the account screen's map — 10). Deck's light mode is tile size S (tiles without maps, their page is not repainted);
  there is no separate button (a chosen setting). The «Radar» look in tabs follows the «Light mode» checkbox in Radar
  (one setting); the account screen shows the map as usual.

## Names of the looks (2026-12-05)

In the look switch and everywhere a person sees: Deck is called **Classic**, Radar — **Board**, iBot — as it was; the
names are the same in all languages. In code and in the file `local/ui-view.properties` the earlier names stay
(`DeckView`, `view=deck` / `radar` / `ibot`), so a choice made earlier is kept. If a look has not been chosen yet (no
file or no `view` key, or an unknown value in it) — **Classic** opens (`ViewMode.DEFAULT`). The old code `classic` in
the file still means Radar (Board) — it was written before the names appeared. In this document further on the earlier
names Deck and Radar are used.

- Fixed (2026-12-05, seen on Windows): in the dark theme the drop-down menus and the frames of fields, buttons and lists
  merged with the background — Windows draws no shadows around them as macOS does. Now menus have their own background
  a step lighter than tables (`Theme.MENU`), menus, fields, buttons and lists have a frame a step brighter
  (`Theme.CONTROL_BORDER`); in the light theme as it was.

- Filter (2026-12-05): a funnel icon on the tab bar of «All» and groups in Classic opens a menu — «Only running»
  (started), «Only problems» (both can be on at once) and «Show all»; the icon is highlighted while a filter is on. It
  works both in tiles and in the «Board» look (its page is made for the remaining accounts). «Only running» is on by
  default; one removed on a tab stays removed after a restart (`local/ui-view.properties`, `deckRunning.*` for «All»,
  `deckRunning.<group>`). A filter that left no account — the page has a caption about it, not emptiness.

- «Map only» in Classic (2026-12-05): instead of rows of tabs on top — one selector (`DeckView.TabPicker`: state dot,
  tab name, «i / n» in a small badge, an arrow in its own section; a click — a list of all tabs as wide as the box, for
  an account tab — «Close tab»; the wheel flips through; since 2026-12-08 the window's whole width less 8 px margins,
  corners rounded by 6 px only, a thin accent line along its bottom as under a selected tab, 40 px high), the map gets
  their place. The selector
  only when all conditions hold: «Map only», an account tab is open, the window is narrower than 1000 px
  (`DeckView.SMALL_WIDTH`; the height is not looked at — fitting to the map changes it); otherwise the tabs are as they
  were (on «Accounts», «All», groups, in a big window). The window is fitted to the account map's shape again, as in
  Board (`DeckView.mapToFit`, `MainWindow.fitOnce`): fitting disappeared when Classic appeared. The iBot window is still
  not fitted and holds its own size.

- ✕ on group tabs in Classic (2026-12-05, as in Board): closes the group's tab and stops its running accounts (the same
  question: exit at a portal or the base, close at once, cancel); the tab goes when all have stopped, and returns when
  one of the group's accounts is started again. «All» and «Accounts» have no cross.

- The account card (2026-12-05): on top — the whole «Ship» card (hull, shield, credits, uridium, experience, honor,
  speed, hold, configuration, formation, keys), by the same code as in the side panel, instead of our three bars and the
  «Configuration 1 | 2» row; there is no «Ship» tab any more — the information repeated. The content of the side-panel
  cards in tabs and on top is read at most twice a second (`HudCardView.READ_NANOS`), although the screen repaints 10
  times a second — less load. In the iBot window the «Ship» card is still a tab (after «State»), and nothing on top:
  the narrow window had no room for tabs that scroll.

- The order of the «All» and group tiles (2026-12-05): by default as in the account list, as in Board (the list button
  first among «Order»): a tile stays in its place when an account's state changes (before, the default was «problems
  first» and tiles were rearranged). «Problems first», «by groups», «by name» — by choice.

- The iBot window (2026-12-05): tabs on top are always chosen by a selector (`DeckView.TabPicker`) — two or three rows of
  tabs in the narrow window did not let it fit a laptop screen. The iBot window's height is 860 px, but not more than the
  free space on the screen (without the taskbar / Dock, `ManagerWindow.ibotHeight`); the bottom of the window is put on
  the screen.

- Calm states (2026-12-05: the ordinary must not look alarming): «In a fight» — the «In game» colors, not red
  (`AccountStatus.FIGHT`); leaving the game, while it goes, is gray (Board and Classic, `stateColor` STOPPING); stopping
  by itself is a problem only if the session ended not normally: normal is an exit confirmed by the server (a stop file,
  a schedule) or the bot's own end (the module has nothing to do, its limits) — `WorldFeed.endedCleanly`,
  `AccountRunner`; a problem is a connection break, an error, a login refusal. The colored state frame is only around
  the map on the account tab; the «All» and group tiles have an ordinary frame.

- «Map only» in the iBot window (2026-12-05): on the account tab one live map, and the iBot window shrinks to its shape
  (width 430, height by the map + the tab selector; `DeckView.mapToFit`, `MainWindow.fitOnce`); «Map only» turned off or
  «Accounts», «All», a group opened — the window is 430 × 860 again (not taller than the screen). Before, in iBot the
  account tab always had a card, and «Map only» changed nothing.

- A low window (2026-12-05): the right column of the account screen (header, «Ship», tabs) scrolls as a whole if it does
  not fit by height (`TilesPage.Column`): the tab content keeps its usual height — before, in a wide low window nothing
  was left of the tabs and the journal had no room. If it fits — no scrolling, as it was. The wheel as on «All»: the
  column's scrolling goes on over the journal and tables, with the mouse standing on them they scroll.

- The map ↔ journal divider on the Classic account screen (2026-12-06): when the card is on the right, a strip with dots
  is under the map (`TilesPage.MapGrip`); drag up — the map is smaller in its shape (centered in its part), the journal
  higher; a double click — the layout as before. The right column does not change (a chosen setting). The map's share is
  remembered (`local/ui-view.properties`, `deckMapShare`). No room for the journal — the divider is at the bottom of the
  map so it can be pulled. In the iBot window and when the card is under the map there is no divider.

- Which accounts and tabs are visible — as in Board (2026-12-06; the tile look as before): the «Only running» filter (the
  default) shows the accounts started since the program began — one that left the game stays (on the card «Not in
  game») until it is removed with the «Remove from "All"» item in its menu (like the ✕ of a tab in Board; `Host.forget`,
  `GroupedTabs.started`, `AccountRow.started`); started again — visible again. A group tab appears when the first of its
  accounts is started, and stays until closed with ✕. The «Accounts» and «All» tabs are always there.

## Tabs as Board's (2026-12-08)

Classic, iBot and Board open, title and show their tabs alike:

- «Accounts» always; «All» only once an account has been started this run;
- a group's tab once one of its accounts has been started this run, titled «group · N started», the tooltip
  «Group «X»: a, b»;
- **every** started account gets its own tab at once, not selected — a grouped one too, beside its group's tab
  (Board: `GroupedTabs.add`; Classic and iBot: `DeckView.openStarted`), titled «name · server» with Board's tooltip
  (`Host.tabTooltip` → `GroupedTabs.tooltip`: pilot, server, group, config, what it does);
- the ✕: a grouped account's tab is hidden (the account goes on) and comes back when the account is started again; an
  ungrouped account's tab stops the account after the usual question (`Host.closeAccountTab` → `StopDialog`, cancelled —
  the tab stays) and leaves this run's tabs.

### The tabs' header (`deck.TabHeader`, every look)

The tabbed panes have no tab area of their own (`TabHeader.NoAreaUI` in Board, `deck.noTabArea` in Classic); one
header above shows the tabs:

- **a window at least 1000 px wide** (`TabHeader.SMALL_WIDTH`): two rows of real tabs side by side, of the look's own
  tab style (FlatLaf card tabs; Classic's through `DeckStyle.apply`) — so the tabs look exactly as they did before the
  header: «Accounts», «All» and the groups at the left, as wide as their tabs, never scrolled; a thin line; the
  accounts' tabs in one scrolled row (FlatLaf's scroll layout and its arrows, the mouse wheel) with «« »» at the right
  (to the first / to the last account's tab) only when the row does not fit. A first version drew its own tab chips;
  they looked unlike the program's tabs and were replaced the same day;
- **a narrower window, and the iBot window always**: one selector — the tab's dot and name, «i / n» in a badge, the
  arrow in its own section, an accent line along the bottom; a click lists the leading tabs, a line, the accounts'
  tabs, and «Close the tab» for a closable one; the wheel flips through.

The pane under the header keeps its tabs laid out (Swing places them though their row has no height), over the top of
its page; so its UI answers «no tab here» to every point (`tabForCoordinate` = −1): a hover or a click on the page's top
never reaches a hidden tab (seen live on Windows: the empty spots of the bar under the header acted as tabs).

The header mirrors the pane (titles, dots, tooltips, `JTabbedPane.tabClosable`, `JTabbedPane.tabCloseCallback`): its
rows are built again only when the tabs changed (count, order, titles, the ✕ — checked on every manager refresh and
twice a second while it is shown; its timer stops when it leaves the screen), otherwise only changed dots and tooltips
are copied; a click on a row's tab selects the pane's tab, the row of the other part has no selection.

Checked by `DeckViewTest.tabsComeAsBoardsDo`, `theHeaderIsASelectorInASmallWindowAndTabsInABigOne`,
`ManagerWindowTest.aGroupedAccountIsSeenOnItsGroupsTabAndOpenedFromItsCard` and off-window renders (Board 1400 and
900 px with 14 accounts, Classic 1100 px, iBot 430 px, dark and light).
