# Stage 3: website login and start of a game session

Observations of 2026-11-09: the official client (macOS, 2D), one account. Six sniffer recordings:
`session-…-2` is a cold start of the client, `-4 … -9` are map changes inside one client process
(each previous session ends with `ReloginCommand`).

## Website login

- The form `bgcdw_login_form` → `sas.bpsecure.com/Sas/Authentication/Bigpoint` → `www.darkorbit.com/ProjectApi/Authentication`
  → `<server>.darkorbit.com/ProjectApi/Authentication` (sets `lastLogin`) → `indexInternal.es`.
- The website gives a `dosid` to any visitor, including without a login. A login is confirmed only by the game
  page (`indexInternal.es?action=internalMapRevolution` with the Flash parameters). A refusal is a redirect
  to `index.es?…&loginError=95`.
- The CDN (Alibaba) sets the cookie `acw_tc` with `Max-Age`. Because of it `java.net.CookieManager` switches to
  the RFC 2965 format (`$Version`, quoted values), and the website rejects a quoted `dosid`
  (`loginError=95`). `HttpSession` builds the `Cookie` header itself.
- About 4 password logins within a few minutes from one IP turn on hCaptcha in the login form (visible
  already on a plain GET of the main page). So the bot keeps the `dosid` and logs in with it.

## First packets after login

The server's answer is the same in all recordings: ~0.4 s after `LoginRequest` a batch arrives with
`UserSettingsCommand`, `UserKeyBindingsUpdate`, `UILayoutCommand`, `ShipInitializationCommand`…,
and `LoginResponse` another ~0.4 s later. The client starts answering when the ship and the map are loaded.

Pauses are counted from `LoginResponse` (the first row) and from the client's previous packet (the others).

**Cold start** (no UI yet):

| packet | pause, ms |
|---|---|
| `HangarListRequest` | ~9 200 (client loading) |
| `SpaceSearchRequest` action 0, 4, 2 | 25–45, 30–45, 0–10 |
| `LabUpdateRequest` | 5–12 |
| `ReadyRequest` 0 (`MAP_LOADED_2D`), 2 (`UI_READY`) | 1–5, 45–65 |
| `LegacyModule "LF\|w"` | 150–220 |
| `AudioSettingsRequest` (values from `UserSettingsCommand`) | 35–60 |
| `CommandCenterGetDontShowRequest` | 8–20 |
| `UserKeyBindingsUpdate` (the client's full table) | 35–60 |
| `GalaxyGateBuilderInfoRequest` | 20–35 |
| `KeepAlive` | ~700 |

**Map change / reconnect** (the UI already exists):

| packet | pause, ms |
|---|---|
| `SpaceSearchRequest` action 0, 4, 2 | 700–1 800, 12–45, 1–45 |
| `WindowSettingsRequest` (the layout of the client's panels) | 15–65 |
| `ReadyRequest` 0, 2 | 0–30 (rarely up to 280), 15–70 |
| `LegacyModule "LF\|w"` | 5–40 (rarely up to 280) |
| `AudioSettingsRequest` | 0–40 |
| `UserKeyBindingsUpdate` | 10–60 (rarely up to 265) |
| `KeepAlive` | 10–45 (rarely up to 475) |
| `CommandCenterGetDontShowRequest` | 0–60 (rarely up to 480) |

"Rarely" means client hangs (rendering, GC); the bot reproduces them with a probability of 15 %.

The tables above are from the first recordings. Over 14 sessions (3 cold starts, 11 map changes, 2 jumps) the order is not
fixed: the settings requests are sent by independent parts of the interface as they load. Cold start:
loading takes 1–9 s, then strictly hangar → `SpaceSearch` ×3 → lab → `Ready` ×2 → `LF|w`, then sound
(not always) and `CommandCenter`/keys/`GalaxyGate` in any order, then `KeepAlive`. Map change: the tail
"keys, KeepAlive, CommandCenter" or "KeepAlive, CommandCenter, keys"; the first pause is 0.07–2.2 s from
`LoginResponse`. Jump: three `SpaceSearch` or one. The bot picks one of the allowed variants,
the pauses from all measurements; `StartupSequenceTest` checks that each recording matches one of them.

Where things come from (client code 2026-11-04):
- `ReadyRequest` ×2 and `LF|w` come from `ConnectionManager`, when `isHeroLoaded && isMapLoaded`.
- `WindowSettingsRequest` comes from `SaveBarsSettingsCommand`, only when the UI panels are already created (so
  it is absent on a cold start). The values are the client UI's local state, not from the server:
  `slotmenuPosition` goes out before the server sends it in `MenuInitializationCommand`.
- `UserKeyBindingsUpdate` is the client's full key table (35 entries, its own order, actions 8 and 16
  without keys), not an echo of the server's 25.
- The bot takes these two packets and the `ReadyRequest` row from a recording of the client of this account
  (`client-profile` → `local/client-profile.json`) and repeats them byte for byte.

Not sent (yet):
- `ChatAuthenticateUserRequest` goes out only when the client is connected to a separate chat server;
  the `endpointId` is issued by the chat server (when the chat drops, the client sends an empty one). The bot does not connect to the chat.
- `CommandCenterNewsInfoRequest` (the news list from the website), `UIWindowUpdateRequest`,
  `ReturneeLoginHideUIItemRequest`, `LegacyModule "i|<id>"` (hovering over objects) are UI reactions and
  player actions.

## Reactions to the server

- `LegacyModule "0|7|HS"` (`CLIENT_SETTING`) arrives around `ReadyRequest`. The client answers
  `"JCPU|GET"` always after its `LF|w`: after 0.15–1.3 s, sometimes up to 3.6 s.
- `ReloginCommand` → after 4–9 ms the client sends `ChannelCloseRequest{close=true}` and reconnects
  (sometimes the server closes the connection earlier).
- A repeated `ShipInitializationCommand` in the middle of a session is a jump through a portal to a map of the same server
  (see below); the bot answers with the warm sequence.

## World model (`world`)

- Ships, NPCs (`ShipCreateCommand.npc`), pets (`PetActivationCommand`, own `PetHeroActivationCommand`)
  move by `MoveCommand`: a straight line to a point in `timeToTarget` ms. Removal is `ShipRemoveCommand`,
  destruction `ShipDestroyedCommand`.
- Boxes and ore are `AddBoxCommand`/`AddOreCommand` by `hash`, collecting/disappearing is `RemoveCollectableCommand`.
  Portals are `JumpgateCreateCommand`, stations and other objects `AssetCreateCommand`, zones `MapAddPOICommand`
  (`shape`: 0 circle x,y,r; 1 polygon; 2 rectangle; `inverted`: the zone is outside the shape).
- The map's content is sent by the server after the client's `ReadyRequest`; `ShipInitializationCommand` (login,
  respawn) and `ReloginCommand` clear the map.
- For the hero the server does not send `MoveCommand`: the client moves the ship itself (speed from
  `ShipInitializationCommand`/`AttributeShipSpeedUpdateCommand`, units per second), and about once a second the server
  sends `BeaconCommand` with `position`, `positionAhead` and zone flags. Beacons arrive with an uneven
  delay. Compared with the position the client reports itself in each `MoveRequest` (438 points):
  moving the hero by its own `MoveRequest`s only gives median 7, p90 46, p99 157 units; correcting by the beacon's
  `position` gives 12 / 86 / 368; by `positionAhead` 12 / 226 / 329. So a beacon is used only
  when the difference is above 1000 units (a jump, a teleport, an old position after a map change).
- Cargo: `ShipInitializationCommand.cargoSpace` is the **free** room (108 ore were sold and `cargoSpace`
  grew by exactly 108), `cargoSpaceMax` and `0|A|c|<max>` are the capacity. Ore in the hold is
  `AttributeOreCountUpdateCommand` (the full list), resources are `InventoryItemUpdatedCommand`.
- Items (ammunition, rockets, mines, CPUs, technologies, abilities): the full list with categories is in
  `MenuInitializationCommand` at login, later changes come in `MenuItemStatusCommand` (`counterValue`,
  `selected`, `available`…). Cooldown: `MenuItemTimerCommand` for one item and
  `MenuItemCooldownGroupTimerCommand` for all items with the same `cooldownGroup`
  (`UpdateMenuItemCooldownGroupTimerCommand`). `time` is in milliseconds: the client passes it to a Flash
  `Timer` and compares it with `getTimer()` (`ItemTimerVO`, `CountDownTimer`). Not checked live: the recordings hold
  only zero timers; `LiveFactsReplayTest` will check it as soon as a recording with a cooldown appears.
- Damage: `AttackHitCommand` carries the target's absolute HP, shield and nanohull (for the hero too, `AttackHitHandler`),
  `AttackHitNoLockCommand` also the maxima. `AttributeHitpointUpdateCommand` is not handled by the client.
  The hero's shield maximum is changed by `AttributeShieldUpdateCommand` (configuration change: 263 900 ↔ 343 070);
  a hit may arrive a fraction of a millisecond before the new maximum. Checked on recording `-8`: 39
  hits on the hero before its death.
- The client repeats the `sessionID` in clear text when the configuration changes (`S|CFG|<n>|<userID>|<sessionID>`).
  The sniffer masks it in all outgoing packets of the connection (before the fix, only in `LoginRequest`).

### `LegacyModule` messages in the model

| message | meaning (client handler) |
|---|---|
| `0\|A\|c\|N` | hold capacity (`CARGO_CHANGE`) |
| `0\|A\|CC\|N`, `0\|S\|CFG\|N` | the selected configuration (both change `Settings.selectedConfiguration`) |
| `0\|A\|v\|N` | the hero's speed (`VELOCITY_UPDATE`) |
| `0\|A\|BK…\|N` | keys (`BOOTY_KEYS_*`) |
| `0\|n\|w\|N` | number of enemies for the warning (`ENEMY_WARNING`) |
| `0\|n\|INV\|id\|0/1` | the ship is invisible (`TARGET_INVISIBLE`) |
| `0\|n\|LSH\|id\|attacker` | the target is attacked by another player (not the hero or the group); the client greys it out (`TARGET_FADE_TO_GRAY`) |
| `0\|n\|USH\|id` | the target is free again |
| `0\|A\|JV\|N` | jump CPU vouchers left |
| `0\|A\|JCPU\|I\|<price>\|<maps;>\|…` | jump CPU price table (uridium per group of maps, -1 = not reachable), after `JCPU\|GET` |
| `0\|A\|JCPU\|C\|<map>\|<price>\|…` | the chosen map confirmed, after `JCPU\|S\|<map>` |
| `0\|A\|JCPU\|S\|<s>\|<map>` | the countdown started, after `JCPU\|J`; the ship is moved when it ends |
| `0\|A\|STM\|ttip_block_cooldown` | a text key: the item is still cooling down; the answer to `JCPU\|J` asked too soon after the last jump (refused 6 min after it, went 9.5 min after it; no timer is sent for the jump CPU) |

Not in the model (interface): `0|n|t` titles, `0|n|d` drones, `0|n|MSG`, `0|LM` rewards log, `0|UI|MM` minimap
marks. `0|l`: the server ends the session (the client closes).

Note: the client changes the configuration with the command `S|CFG|<n>|<userID>|<sessionID>`, which holds the `sessionID`;
such packets must not be written to the log as they are (the bot registers the `sessionID` in `SecretMask`).

### A jump through a portal on the same server

`JumpRequest` → `JumpInitiatedCommand{mapId}` → (~3 s) `JumpToServerCommand` and a full repeated
initialisation in the same connection (`UserSettingsCommand`, …, `ShipInitializationCommand`), without
`LoginResponse`. After ~30 ms the client sends the warm sequence (without `KeepAlive` and
`CommandCenterGetDontShowRequest`); `JCPU|GET` again after its `LF|w`. If the map is on another server,
`ReloginCommand`.

## Map data (3.7)

- **Size** is in the client's `Map.init`: `21000 × 13100 × scaleFactor`, `scaleFactor` from
  `graphics/maps-config.xml` (by the hash from `xml/resources.xml`; `<reference … children="true">` copies
  only child elements, not attributes). Ordinary maps are 21000×13100, 4-4/4-5/5-1/5-3 are 42000×26200,
  experimental zones and JP are 10500×6550. `tools/update_maps.py` → `reference/maps/maps.json`
  (243 maps). Checked: 223 hero beacons in the recordings lie inside their maps' sizes (on 4-4, y up to 25 175).
- **Portals**: the server sends only the position (`JumpgateCreateCommand`); where a portal leads is neither in the
  packets nor in the client. The graph of ordinary maps (108 maps, 124 portals: 1-x…5-x, BL, experimental zones) is
  facts from a common bot's star-map data (`tools/import_darkbot_portals.py` → `reference/maps/portals.json`, the source
  commit is recorded in the file). Checked against recordings: all 24 ordinary portals (`designId = 1`) matched to the unit,
  all 9 transitions (`ReloginCommand`/`JumpInitiatedCommand`) lead where the graph says. Portals with another
  `designId` (on 3-1: 54, 55, 300, 304, 307) are GG gates and events, not in the graph.
- **Obstacles** are the server's POI zones: the client checks movement through `POIZoneManager.checkCollisions`.
  A rectangle is the frame of all points (`RectangleZone`). On the maps of the recordings there are no forbidden zones or radiation zones,
  only the objects' circles (`ENTER_LEAVE`) and the station zone (`EQUIPPABLE_ZONE`).
- **Radiation** in the model is "outside the map or in a `POITYPE_RADIATION` zone"; not checked: in the recordings
  beacons never reported `inRadiationZone`.
- **Peace zone** is the flag `BeaconCommand.inPeaceArea` (24 beacons near a station); the server does not send it as a zone.
