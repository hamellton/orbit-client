# DarkOrbit website HTTP API: how the bot uses it

A reference of all HTTP requests the program sends to the game's website, its CDN and third-party services: what is
sent, what comes back, what is read from the response and who calls it. Plus addresses and parameters found by recon
that the bot does not use yet (marked **"not used"**). The machine-readable version is [`http-openapi.yaml`](http-openapi.yaml)
(OpenAPI 3.0). The game protocol (TCP) is not here: `docs/recon/REPORT.md`, `docs/api/protocol/`.

All values in the examples are placeholders: `<server>` (server code, for example `int1`), `<origin>` = `https://<server>.darkorbit.com`,
`<dosid>`, `<userId>`, `<sessionId>`, `<token>`, `<hangarId>`, `<itemId>`. Line numbers are as of writing (2026-12-06).

## Contents

| № | Endpoint | Method | Caller | Purpose |
|---|---|---|---|---|
| 1.1 | `http://darkorbit-22-client.bpsecure.com/bpflashclient/windows.x64/repository/Updates.xml` | GET | `AuthClient.useClientUserAgent` | official client version for the User-Agent |
| 1.2 | `https://www.darkorbit.com/` | GET | `AuthClient.loginWithPassword` | home page with the login form `bgcdw_login_form` |
| 1.3 | `https://sas.bpsecure.com/Sas/Authentication/Bigpoint?…` (form action) | POST | `AuthClient.loginWithPassword` | login and password sign-in → `dosid` |
| 1.4 | `<origin>/indexInternal.es?action=internalMapRevolution` | GET | `AuthClient.loadGameSession` | game page: flashvars (`sessionID`, `userID`, `mapID`…) |
| 1.5 | `<host>/<basePath>/xml/maps.php` | GET | `AuthClient.loadGameSession`, `serverForMap` | map → game server `host:port` |
| 1.6 | `<origin>/ajax/instances.php` `command=getInstanceList` | POST | `AuthClient.instances` | servers of a login (the "Server" button) |
| 1.7 | `https://<server>.darkorbit.com/GameAPI.php?req=…&sign=…` | GET | `AuthClient.switchTo` | switch to another server of the same login |
| 1.8 | `GameAPI.php?action=core.bpid&bpid=…` | GET | — | **not used** (page script) |
| 1.9 | `indexInternal.es?action=externalLogout` | GET | — | **not used**, blocked by `SiteGuard` |
| 2.1 | `<origin>/flashAPI/inventory.php?action=getHangarList` | GET | `Hangars.listJson` | hangars, money, ships, slots |
| 2.2 | `<origin>/flashAPI/inventory.php` `action=getHangar` | POST | `Hangars.hangarJson/items/petItems` | hangar items and the equipment of configs |
| 2.3 | `<origin>/flashAPI/inventory.php` `action=activateShip` | POST | `Hangars.activate` | change the active ship |
| 2.4 | `<origin>/flashAPI/inventory.php` `action=move` | POST | `Hangars.move/moveDrone` | move items (ship, pet, drone ↔ inventory) |
| 2.5 | `<origin>/flashAPI/inventory.php` `action=setFavourite` | POST | `Hangars.setFavourite` | mark a ship as a favourite (for the service ship) |
| 2.6 | `<origin>/flashAPI/inventory.php` `action=sellDrone` | POST | `Hangars.sellDrone` | sell a drone |
| 2.7 | `indexInternal.es?action=internalDock&subAction=changeHangar…` | GET | — | **not used** (changing the hangar by the header link) |
| 3.1 | `<origin>/indexInternal.es?action=internalDock&tpl=internalDock<Tab>` | GET | `Shop.page/byLoot` | shop tab, `Shop.Parameters.itemData` |
| 3.2 | `<origin>/ajax/shop.php` `action=purchase` | POST | `Shop.purchase` | purchase |
| 3.3 | `<origin>/ajax/shop.php` `action=equipItems` | POST | — | **not used** ("equip at once") |
| 3.4 | `<origin>/ajax/dock.php` `command=equipLastShip/dontEquip` | POST | — | **not used** |
| 4.1 | `<origin>/indexInternal.es?action=internalAuction` | GET | `AuctionWatch.read`, `LevelWatch.auction`, `SiteRecon` | hourly auction, timers, bid token |
| 4.2 | `<origin>/ajax/auction.php` `command=getAuctionList` | POST | `AuctionWatch`, `LevelWatch.auction`, `SiteRecon` | daily/weekly list, my bids, history |
| 4.3 | `<origin>/indexInternal.es?action=internalAuction&reloadToken=<token>` | POST | `AuctionWatch.bid` | bid (form `placeBid`) |
| 4.4 | `indexInternal.es?action=internalAuction&subAction=buy…` | GET | — | **not used** (instant purchase for uridium) |
| 5.1 | `<origin>/indexInternal.es?action=internalSkylab` | GET | `Skylab.read`, `SkylabUpgrades.read`, `SkylabDump` | modules, storage, transport, upgrade prices, tokens |
| 5.2 | `<origin>/indexInternal.es` `subaction=startTransport` | POST | `Skylab.transport` | ore transport from the Skylab to the cargo hold |
| 5.3 | `<origin>/indexInternal.es?action=internalSkylab&subaction=upgrade\|instantUpgrade…` | GET | `SkylabUpgrades.upgrade` | module upgrade |
| 5.4 | `<origin>/ajax/skylab.php` `command=buySkylabRobot` | POST | `SkylabUpgrades.buyRobot` | robot for the collector |
| 5.5 | `…internalSkylab&subaction=setActive\|setInactive\|instantFinishUpgrade\|abortUpgrade…` | GET | — | **not used** |
| 6.1 | `<origin>/flashAPI/dailyLogin.php?doBook=1` | GET | `DailyLogin.claim` | login calendar reward for the day |
| 7.1 | `<origin>/indexInternal.es?action=internalPilotSheet` | GET | `PilotName.change` | pilot sheet (checks that a name change is available) |
| 7.2 | `<origin>/indexInternal.es` `subAction=changeUsername` | POST | `PilotName.change` | new pilot name |
| 7.3 | other `indexInternal.es?action=internal…`, `flashAPI/openPayment.php` | — | — | **not used** (list) |
| 8.1 | `<origin>/indexInternal.es?action=internalMapRevolution\|internalStart` | (client) | `HandPlay.launch` | opens the official client, the bot does not request it itself |
| 9.1 | `https://darkorbit-22.bpsecure.com/spacemap/graphics/minimaps/minimap-<map>-700.jpg` | GET | `MinimapBackgrounds.load` | minimap background |
| 9.2 | `…/spacemap/xml/resources.xml`, `…/graphics/maps-config.xml?__cv=<hash>` | GET | `tools/update_maps.py` | map sizes |
| 9.3 | `…/spacemap/templates/<lang>/resource_items.xml` | GET | `tools/update_item_names.py`, `tools/craft_doc.py` | item names |
| 9.4 | `…/spacemap/templates/<lang>/resource_quest.xml` | GET | `tools/update_quest_titles.py` | quest titles |
| 9.5 | `…/spacemap/{main,preloader,loadingscreen}.swf?__cv=<time>` | GET | `tools/update_protocol.py` | client for parsing the protocol |
| 10.1 | `https://github.com/kaiserdj/Darkorbit-client/releases/download/v<ver>/latest*.yml` | GET | `ClientSetup.install` | client checksum |
| 10.2 | `https://github.com/kaiserdj/Darkorbit-client/releases/download/v<ver>/<asset>` | GET | `ClientSetup.install` | download the client |
| 10.3 | `https://github.com/ProjectOpenOrbit/darkorbit-netcode-parser.git` | git clone | `tools/update_protocol.py` | protocol parser |
| 11.1 | `www.darkorbit.com:443` (TLS handshake, no HTTP) | — | `ProxyRoute.check` | the proxy really reaches the website |
| 11.2 | `https://ipinfo.io/json` | GET | `ProxyRoute.lookupGeo` | external IP and country |
| 11.3 | `https://api.ipify.org` | GET | `ProxyRoute.lookupIp` | external IP (fallback) |

---

## 0. Overview

### Base addresses

| What | Address | Where it comes from |
|---|---|---|
| Home page (login) | `https://www.darkorbit.com/` | `AuthClient.Endpoints.production()` (`auth/.../AuthClient.java:44`) |
| Bigpoint login service | `https://sas.bpsecure.com/Sas/Authentication/Bigpoint?<one-time token>` | `action` of the form `bgcdw_login_form` on the home page |
| Server (account) website | `https://<server>.darkorbit.com`: the "origin" | template `https://%s.darkorbit.com`; server code `[a-z]+\d+` (`int1` = GE1, `ru1`, `de2`…) |
| CDN | flashvar `cdn` (for cluster 22: `https://darkorbit-22.bpsecure.com/`) + `basePath` (usually `spacemap`) | game page (1.4) |
| `maps.php` | `<flashvar host>/<basePath>/xml/maps.php` | only from the server's website, not from the CDN (1.5) |
| Client update feed | `http://darkorbit-22-client.bpsecure.com/bpflashclient/windows.x64/repository/Updates.xml` | constant, **http**, not https |

After login, all requests to the website go to the origin of its own server (`GameSession.host`). A host counts as an
"account server" if it matches `^[a-z]+\d+\.darkorbit\.com$` (`AuthClient.java:47`).

### HTTP client: `orbit.auth.HttpSession` (`auth/src/main/java/orbit/auth/HttpSession.java`)

One instance per account (not thread-safe), shared by the login and all website requests (`AuthClient.http()`).

- `HttpURLConnection` through the account's `Proxy`: `Proxy.NO_PROXY` or the local relay `LocalProxy`
  (`ProxyRoute.httpProxy()`), which itself authenticates to the real SOCKS5/HTTP proxy.
- Connect and read timeouts are 30 s (`TIMEOUT_MS`).
- Redirects are followed by hand, up to 10 (`MAX_REDIRECTS`), to keep the cookies of every step and across hosts
  (`execute`, lines 96–153). On 301/302/303 the method becomes GET and the body is dropped; 307/308 repeat the method and body.
  The `Referer` of the next step is the previous URL. The response (`Response`) is the status, the **final** URL, headers, body.
- Headers of every request: `User-Agent` (see below), `Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8`,
  `Accept-Language: ru-RU,ru;q=0.9,en;q=0.8`, `Accept-Encoding: gzip, deflate` (the response is decompressed by itself), `Referer`
  (if given), `Cookie`. POST is `Content-Type: application/x-www-form-urlencoded`, fields in UTF-8 (`postForm`, line 64).
  The bot does **not** send `X-Requested-With`: the website answers `ajax/*.php` without it.
- The error body (≥ 400) is read from `getErrorStream` and not thrown as an exception: the caller looks at `status()`.
- **Cookies.** The store is `java.net.CookieManager(ACCEPT_ALL)`, but the bot builds the `Cookie` header itself
  (`cookieHeader`, line 162): `name=value; name=value`, checking expiry, `Secure` and path. Reason: the website's CDN (Alibaba)
  sets `acw_tc` with `Max-Age`, after which `CookieManager.get` switches to the RFC 2965 format (`$Version`, quoted values,
  `$Path`), the website reads `dosid` together with the quotes and answers with a redirect to `index.es?…&loginError=95`.
- A saved `dosid` is put in as a version 0 cookie, domain = the server's host, path `/` (`setCookie`, line 87).
- Log: `HTTP <method> <host><path> -> <status>` at DEBUG level, without the query string (it may hold tokens). With the
  environment variable `ORBIT_HTTP_TRACE` there are also the names (without values) of the request parameters, sent cookies
  and `Set-Cookie`, the `loginError` code and `Location` without values.

**User-Agent.** The website serves the game page only to the official client, so before any login `AuthClient` sets
`BigPointClient/<version>` (`useClientUserAgent`, line 287); the version comes from `Updates.xml` (1.1), `1.6.9` on error.
After that the same User-Agent goes with **all** website requests of this account (shop, hangar, auction…). `Updates.xml`
itself is requested with an empty User-Agent (the session is created with `""`).

### How a session is established

The website session is the cookie `dosid`. The website gives `dosid` to **any** visitor; only the game page (1.4) with the
flashvars `sessionID` and `userID` confirms a login. One `dosid` opens only its own server.

`AccountLogin.login()` (`auth/.../AccountLogin.java:55`) spares the password:

1. The `dosid` of this server saved in the vault → `AuthClient.loginWithDosid` (1.1 → 1.4 → 1.5). If the website did not accept it
   (`SESSION_EXPIRED`), the `dosid` is forgotten.
2. The `dosid` of any other server of the same login → sign-in there (1.4, 1.5) → `switchTo` (1.6 → 1.7 → 1.4 → 1.5).
3. Password → `loginWithPassword` (1.1 → 1.2 → 1.3 → 1.4 → 1.5). A password login lands on the server last played;
   if that is not the wanted one, `switchTo`. If the password is accepted but the game did not open (maintenance), the
   received `dosid` is still saved, so that retries go without the password.

Every new `dosid` (including one rotated by the website: `loadGameSession` takes the current value from the cookie store, line
206) is saved to the encrypted vault. `dosid`, `sessionID` and the password never reach the log (`SecretMask`).

The result is `GameSession` (`auth/.../GameSession.java`): `host` (origin), `dosid`, `userId`, `sessionId`, `instanceId` (`pid`),
`mapId`, `gameHost`, `gamePort`, `platform`, `mapsUrl`.

When login is repeated: at every (re)connection of the game (`OrbitMain.rig` → `SessionSource.fresh`, `OrbitMain.java:316`,
preceded by `ProxyRoute.verify`), a planned re-login every 40–45 min (`OrbitMain.planRefresh`, line 1235), after "the
website sent a page instead of the hangar list" when changing a ship, after the refusal "ship not on the station" (up to 2 times).

### Limits and known behaviour

- **hCaptcha.** About 4 password logins within a few minutes from one IP, and the login form on the home page gets a captcha
  (it is visible already in the plain GET of the home page). The bot then reports `CAPTCHA_REQUIRED` and asks for a `dosid`
  from a browser. This is why the main path is `dosid`.
- **Maintenance.** Instead of the game page the website redirects to `indexInternal.es?action=maintenance` (a message
  about aliens attacking the servers). The sign is `action=maintenance` in the final URL; the error is `MAINTENANCE`.
- **5xx.** A response ≥ 500 (not maintenance) is `UNAVAILABLE` ("website temporarily unavailable", retry later). A live
  example is nginx "503 Service Temporarily Unavailable" on the game page.
- **Back-to-back inventory requests.** The website refused an `inventory.php` call right after another one (2026-11-14): the
  bot asks for the active hangar once and pauses 3–6 s (`OrbitMain.hangarFor`). A common reference behaviour keeps 12 s
  between hangar actions; the bot keeps 15 s (`SWITCH_GAP_MS`).
- **Ship change.** The website may answer that switching between ships is possible again after a stated time; the bot
  waits the stated time (or a growing pause 30 s → 5 min) for at most 15 min. An "only at the station" refusal means the ship
  stayed in space: re-login and retry.
- **Skylab.** A transport order sent 0 ms after reading the page was sometimes silently not accepted; a pause of 2–5 s,
  like a human, is made before sending.
- **Pilot name change** is possible about once per 48 h.
- **Bot pauses between pages**: the leveling advisor 4 s (`LevelWatch.GAP_MS`), recon 4–9 s, Skylab/name 2–5 s before
  sending the form.
- In common reference behaviour the auction page is sometimes behind a captcha; the bot has not met it and has no special handling.

### Common login errors (`AuthException.Reason`)

| Reason | When |
|---|---|
| `UNAVAILABLE` | `IOException`, response ≥ 500, `maps.php` without the needed map, proxy unreachable |
| `MAINTENANCE` | final URL with `action=maintenance` |
| `CAPTCHA_REQUIRED` | the login response is the login form again and has `data-sitekey` or `h-captcha` |
| `INVALID_CREDENTIALS` | the login form again without a captcha; no pilot on the needed server; the vault has neither a password nor a `dosid` |
| `ACCOUNT_BLOCKED` | the response contains `banned` / `gesperrt` / `заблокирован` (the Russian word is matched literally by `AuthClient.classifyLoginFailure`) | <!-- neutral-ok: the site text matched literally -->
| `SESSION_EXPIRED` | `dosid` login: no flashvars and there is `loginError`, a foreign host or a login form |
| `UNEXPECTED_PAGE` | everything else; the page is saved to `local/debug/unexpected-page.html` (secrets masked) |
| `PROXY_REJECTED` | the proxy rejected the login or it is the wrong proxy type |

---

## 1. Login and session

### 1.1 `GET Updates.xml`: client version

- URL: `http://darkorbit-22-client.bpsecure.com/bpflashclient/windows.x64/repository/Updates.xml`
- Called by: `AuthClient.useClientUserAgent` (`auth/.../AuthClient.java:287`, request at line 290), once per `AuthClient`.
- Response: XML (the update repository); the bot takes the first match of `>([^<]+)</Version` → `BigPointClient/<version>`.
- Error or no match → version `1.6.9` (`FALLBACK_CLIENT_VERSION`), only a warning in the log.

### 1.2 `GET https://www.darkorbit.com/`: login form

- Called by: `AuthClient.loginWithPassword` (line 91).
- Response: HTML. The bot looks for `<form … name="bgcdw_login_form" … action="…">` (regex `LOGIN_FORM`). The `action` (HTML
  entities decoded) is the address of 1.3, relative to the final URL of the home page.
- No form: a final URL with `action=maintenance` → `MAINTENANCE`, otherwise `UNEXPECTED_PAGE` "no login form on the website".
- If the form has `data-sitekey`/`h-captcha`, the captcha is already here (it becomes clear after the POST, see 1.3).

### 1.3 `POST <form action>`: password login

- URL: the form's `action`, `https://sas.bpsecure.com/Sas/Authentication/Bigpoint?…` with a one-time token in the query string.
- Body (`application/x-www-form-urlencoded`): `username` is the login, `password` the password. The bot sends no other fields.
- `Referer`: the final URL of the home page.
- Redirect chain (observed, `docs/recon/STAGE3.md`): `sas.bpsecure.com/Sas/Authentication/Bigpoint` →
  `www.darkorbit.com/ProjectApi/Authentication` → `<server>.darkorbit.com/ProjectApi/Authentication` (sets `lastLogin`)
  → `<server>.darkorbit.com/indexInternal.es`. The cookies of every step are kept.
- Success: the final host is an account server and a `dosid` cookie exists for it. The bot remembers `Accepted(origin, dosid)` and
  reads the game page (1.4) at once with `afterPasswordLogin = true`.
- Failure (`classifyLoginFailure`, line 254): maintenance; the login form again: with a captcha → `CAPTCHA_REQUIRED`, without →
  `INVALID_CREDENTIALS`; ≥ 500 → `UNAVAILABLE`; ban words → `ACCOUNT_BLOCKED`; otherwise `UNEXPECTED_PAGE` with the page
  saved (once the website sent the login to `tac.bpsecure.com`; what it asks there was not found out).
- A login refusal on the website looks like a redirect to `index.es?…&loginError=<code>`; `95` means the website did not accept the `dosid`
  (including because of RFC 2965 quotes, see "Cookies").

### 1.4 `GET <origin>/indexInternal.es?action=internalMapRevolution`: game page

- Called by: `AuthClient.loadGameSession` (line 158, request at 159). No `Referer`. The `dosid` cookie is required; the User-Agent is
  `BigPointClient/<version>` (otherwise the flashvars do not come).
- Response: HTML with a script that passes parameters to the Flash loader. `FlashVars.parse` (`auth/.../FlashVars.java`) takes all
  pairs `"key": "value"` (the first occurrence of a key wins; `\/`, `\"`, `\\`, `\uXXXX` are decoded).

  | flashvar | type | what the bot does |
  |---|---|---|
  | `sessionID` | string | game session ID → `LoginRequest`; a secret, masked |
  | `userID` | integer | account ID |
  | `pid` | integer | instance (server) ID → `LoginRequest.instanceId` (`ru1` = 68) |
  | `mapID` | integer | the ship's current map |
  | `cdn` | URL | CDN; empty → `UNEXPECTED_PAGE` "the website gave no cdn address" |
  | `basePath` | path | `spacemap` by default |
  | `host` (else `dynamicHost`) | URL | the server's website; `maps.php` comes from here (1.5) |
  | `platform` | string | `PC_CLIENT` → `isMiniClient = true` |

  Others known but not read: `factionID`, `lang` and more (`docs/recon/REPORT.md`).
- No `sessionID`/`userID`: maintenance → `MAINTENANCE`; "refusal" (the final URL has `loginError`, or the host is not an account
  server, or the page has a login form) → after a password `UNEXPECTED_PAGE` "password accepted, the game did not open", after
  a `dosid` `SESSION_EXPIRED`; otherwise the page is saved and `UNEXPECTED_PAGE`.
- Non-numeric `userID`/`pid`/`mapID` → `UNEXPECTED_PAGE`.

### 1.5 `GET <host>/<basePath>/xml/maps.php`: map servers

- The URL is built in `loadGameSession` (lines 196–198): the base is the flashvar `host` (the server's website, for example
  `https://<server>.darkorbit.com/`), if empty `cdn`; the path is `<basePath>/xml/maps.php`. It is kept in `GameSession.mapsUrl`.
- Important: the copy on the CDN lists the game hosts of another server (int1); logging in through them gives in the game
  `LoginResponse.status = WrongInstanceId`. So only from `host`.
- Called by: `AuthClient.loadGameSession` (line 199) at every login; `AuthClient.serverForMap` (line 231) after the game's
  `ReloginCommand` (`GameConnection.java:450`), when the map is on another game server.
- Response: XML. `MapServers.parse` (`auth/.../MapServers.java`):

  ```xml
  <maps>
    <map id="<mapId>"><gameserverIP>gameserver-<cluster>-<n>-public.prod.darkorbit.com:<port></gameserverIP></map>
    …
  </maps>
  ```

  The default port is 5001 (if `gameserverIP` has none).
- The needed map is missing (it happened right after maintenance) → the response is saved to `local/debug/unexpected-page.html`,
  `UNAVAILABLE` "the website gave no server for map N", retry later.

### 1.6 `POST <origin>/ajax/instances.php`: servers of a login

- Body: `command=getInstanceList`. `Referer`: `<origin>/indexInternal.es?action=internalStart`.
- Called by: `AuthClient.instances` (line 324), only from `switchTo` (1.7).
- Response: JSON `{"result": "OK", "code": "<html>"}`. `result` ≠ `OK` or not JSON → `UNEXPECTED_PAGE`.
- In the HTML (`parseInstances`, line 340) there are elements with `id="serverSelection_ini_<gameId>"` and `target="<login link>"` (any
  attribute order). From the link: the host → server code (`ru5`), `gameId` is the instance number, `hasPilot` comes from the decoded `req`
  (see 1.7). The link is equivalent to a secret and is not printed.

### 1.7 `GET https://<server>.darkorbit.com/GameAPI.php?req=…&sign=…`: switch to another server

- The link comes from 1.6 as is (`&amp;` → `&`). Parameters (from test samples): `req` is base64 of a PHP-serialised array
  `{action, loginCryptId, gameId, locale}`; `sign` is the website's signature; sometimes `lang`.
  - `action = portal.loginByCryptId`: the pilot exists on the server, the link logs into it;
  - `action = portal.addInstanceByCryptId`: no pilot, the link **would create** a new one. The bot does not open such a link:
    `INVALID_CREDENTIALS` "no pilot on <server>: create one in a browser".
- `Referer`: `<origin of the old server>/indexInternal.es?action=internalStart`.
- Called by: `AuthClient.switchTo` (line 377, request at 385). The response (after redirects) is not parsed; success is a `dosid` cookie
  appearing for `https://<server>.darkorbit.com/` (otherwise `UNEXPECTED_PAGE`). Then 1.4 and 1.5 on the new server.

### 1.8 `GET GameAPI.php?action=core.bpid&bpid=<id>`: not used

The website's page script sends it via `XMLHttpRequest` if the browser has a `bpid`. The bot does not send it.

### 1.9 Other login addresses: not used

- `indexInternal.es?action=externalLogout` is "Log out". The bot does not call it; in the "Account website" window (the official client
  through a relay) `orbit.sniffer.SiteGuard` intercepts this request and answers `302 Location: /indexInternal.es?action=internalStart`
  (`sniffer/.../SiteGuard.java:91`), so that the bot's session does not die.
- `indexInternal.es?action=internalStart` is the start page. The bot does not request it, but puts it in as the `Referer` of almost
  all requests (as if the person came from it).
- `index.es?…&loginError=<code>` and `indexInternal.es?action=maintenance`: the bot does not go there itself, it recognises them when
  it was redirected.

---

## 2. Hangar and equipment: `flashAPI/inventory.php`

The same API as the Flash inventory page (`swf_global/inventory/inventory.swf`, `ConnectionProxy`) and as a common reference
behaviour (a hangar manager). The class is `orbit.auth.Hangars` (`auth/src/main/java/orbit/auth/Hangars.java`).

**General format.** A request is `action=<name>` and (except `getHangarList`) `params` = **base64 of the JSON of the whole request object**;
in the object `params.hi` is the hangar (the active one or the one in question). `Referer` is `<origin>/indexInternal.es?action=internalStart`.
The response is **base64 JSON** (the bot decodes MIME base64; if the body already starts with `{`, it takes it as is):

```json
{"isError": 0, "data": {"ret": …, "money": {"uridium": "<number with dots>", "credits": "<…>"}, "map": {"lootIds": ["ship_goliath", …], "types": […]}}}
```

The indexes `L` in responses are positions in `data.map.lootIds`. Money values are strings with dots between thousands (`"1.234.567.890"`).

**Errors (`Hangars.call`, line 393):** status ≠ 200 → `IOException`; the body starts with `<` (an HTML page instead of an answer, meaning the
website login is stale, it happened after a night) → `Hangars.Expired`; could not decode → "the website's answer is unreadable"; `isError` ≠ 0 →
"the website returned an error" (body cut to 200 characters, masked). The last `getHangarList` response is saved to
`local/debug/hangars-answer.txt` (`dosid` masked).

### 2.1 `GET <origin>/flashAPI/inventory.php?action=getHangarList`

- Called by: `Hangars.listJson` (line 110; `list()` is line 105).
- Who and when:
  - `OrbitMain.watchHangar` (`app/.../OrbitMain.java:967`): once after login when a module starts: the account's ships (the "Hangar" window),
    the active hangar;
  - `OrbitMain.hangarFor` (line 460): once per session, to learn the active hangar for the CPU and the pet's lasers;
  - `OrbitMain.switchHangar` (line 1371): before every ship change;
  - `OrbitMain.siteShips` (line 381): the account window's button "ships from the website", without the game;
  - `LevelWatch.round` (line 1175) and `LevelWatch.fitOffline` (line 157): the leveling mode;
  - `SiteRecon` (recon, read only).
- Response `data.ret`: `hangars` (an array **or** an object), `itemInfo`, `shipInfo`, `userInfo`, `filters`; also `data.money`, `data.map`.

  | Field | What the bot reads |
  |---|---|
  | `ret.hangars[].hangarID` | hangar number |
  | `ret.hangars[].hangar_is_active` | whether it is active (true/1) |
  | `ret.hangars[].general.ship.L` | ship (index in `lootIds`) |
  | `ret.hangars[].general.ship.{SM,D,design}` | design `design_…`, if any (not seen in responses yet; `Hangars.lastShape()` writes the field names to the log) |
  | `ret.shipInfo[]` `{lootId, owned, fav, price, hangarId, factionBased, eventItem, eventActive, remodel}` | `owned == 1` means the ship is owned; `fav` is a favourite (`SiteHangars.favourite`) |
  | `ret.itemInfo[]` `{L, name, T, C, EB, levels}` | for `C == "ship"`: `levels[0].slotsets.<lasers\|generators\|extras\|…>.Q` are the ship's slots (`SiteHangars.slotsOf`) |
  | `data.money.credits`, `data.money.uridium` | money (`SiteHangars.list`) |

### 2.2 `POST <origin>/flashAPI/inventory.php` `action=getHangar`

- `params` = base64 `{"params":{"hi":<hangarId>}}`.
- Called by: `Hangars.hangarJson` (line 133), `Hangars.items` (226), `Hangars.petItems` (297). Used by: `hangarFor.cpus`
  (cloaking CPU and the like), `hangarFor.petLasers` (the pet's lasers, `CloakCare`), the leveling advisor (`LevelWatch.round` line 1179,
  layouts), `SiteRecon`.
- Response `data.ret`: `items`, `hangars`, `itemInfo`, `shipInfo`, `userInfo`, `filters`.
  - `items[]`: `I` is the item id, `L` the loot id index, `LV` the level, `EQH` the hangar where it is fitted (`null` means spare), `EQC` the
    config, `EQT` is `SHIP`…, `Q` the quantity (ammunition), `CH` is `"Charges: N"`, `properties.durability`. The list also contains
    items fitted in other hangars.
  - `hangars[…].config{"1","2"}.ship.EQ.{lasers,generators,heavy_guns,extras,ship_upgrades}` are the item ids per config;
    `.pet.EQ.{lasers,generators,gears,protocols}` is the pet; `.drones{<droneId>}.EQ.default` is what is in a drone.
  - `hangars[…].general.drones` is the list of drones (empty for a new account).

### 2.3 `POST <origin>/flashAPI/inventory.php` `action=activateShip`: change the ship

- `params` = base64 `{"params":{"hi":<active hangar>,"hangarId":<wanted>}}`.
- Called by: `Hangars.activate` (line 183) from `OrbitMain.switchHangar` (line 1397): pause 3 s → 2.1 → pause 15 s → 2.3;
  a ship the account does not have is not requested.
- The response is not checked for `isError` through `call`: the bot decodes the body and requires the substring `"isError":0`. Otherwise:
  - there is `error.message` → `Hangars.Refused` with the website's text. `waitSeconds()` looks for "in 15 s / 2 min / 1 h" (Russian/English):
    the bot waits that long + 3 s; without a number 30 s, doubling up to 5 min; at most 15 min in total (`SWITCH_REFUSED_MAX_MS`).
  - a text mentioning the station: the ship is not at the station → `NotDocked`, re-login to the game and retry (up to 2 times).
  - otherwise `IOException` with the start of the response; up to 3 attempts 15 s apart.
- `Hangars.Expired` (HTML instead of an answer) → one new website login (`SessionSource.fresh`) and again.

### 2.4 `POST <origin>/flashAPI/inventory.php` `action=move`: move items

- `params` = base64 of one of the objects:
  - into a ship/pet slot: `{"action":"move","params":{"hi":H},"from":{"configId":C,"target":"inventory","items":["<id>",…]},"to":{"configId":C,"target":"ship|pet","slotset":"<slotset>"}}`
  - back: `from` = `{"configId":C,"target":"ship|pet","slotset":"<slotset>","items":[…]}`, `to` = `{"configId":C,"target":"inventory","index":0}`
  - into a drone: `to` = `{"configId":C,"target":"drone","slotset":"default","droneId":"<droneId>"}` (back: `from` with `droneId`).
- `slotset`: `extras` (CPU), `lasers`, `generators`, `heavy_guns`, `ship_upgrades`; for the pet `lasers`, `generators`, `gears`,
  `protocols`. Several selected items go in one call (`items` is an array).
- Success: `{"isError":0,"data":{"ret":1,"money":{…}}}`; `data.ret` ≠ 1 → `IOException` "the website did not move the item".
- Called by: `Hangars.move` (lines 288, 330), `Hangars.moveDrone` (350). Used by: `hangarFor.move` (CPU into `extras`),
  `hangarFor.petLasersOff` (take off the pet's lasers), the leveling mode (`LevelWatch.apply` 355, `moveOut` 275, `collectorGear` 962,
  Nostromo layouts). Verified live on an account outside the game.

### 2.5 `POST <origin>/flashAPI/inventory.php` `action=setFavourite`

- `params` = base64 `{"params":{"hi":<active>,"hangarId":<hangar>,"activate":true|false}}`.
- Why: the in-game ship warp window (`ShipWarpWindowCommand`) offers only favourite ships.
- Called by: `Hangars.setFavourite` (line 371) from `LevelWatch.favourite` (line 941), if `shipInfo[].fav` is still 0.
- Error: `isError` ≠ 0.

### 2.6 `POST <origin>/flashAPI/inventory.php` `action=sellDrone`

- `params` = base64 `{"action":"sellDrone","params":{"hi":<hangar>},"itemId":"<droneId>","quantity":1}`; the items from the drone
  return to the inventory.
- Called by: `Hangars.sellDrone` (line 384) from `LevelWatch.sellFlaxForIris` (line 1021): all drone places are taken, there is a Flax:
  sell the weakest one to make room for an Iris from the auction.

### 2.7 Not used

- `GET indexInternal.es?action=internalDock&subAction=changeHangar&hangarId=<hangarId>&reloadToken=<token>`: changing the hangar
  by the link in the header of website pages (seen in saved pages). The bot changes the ship through 2.3.
- `action=moveDroneDesign`: a droid design from the inventory onto a drone (`Hangars.moveDroneDesign`, since 2026-12-06; from
  `inventory.swf DragComponent`): `{"action":"moveDroneDesign","params":{"hi":<hangarId>},"from":{"configId":1,"target":
  "inventory","items":["<itemId>"]},"to":{"configId":1,"target":"drone","slotset":"design","droneId":"<droneId>"}}`; the response is
  `data.ret.success`, `data.ret.newEffects`. A drone's design is `general.drones[].DE` (stat design, loot), `CU` (appearance,
  slot `visual`).
- Other `inventory.swf` actions (selling items, repair, ship designs and so on) are not catalogued.
- The game protocol has a hangar too (`HangarListRequest`, `HangarShipMoveItemsRequest`; for the mini client only guns).

---

## 3. Shop

The class is `orbit.auth.Shop` (`auth/src/main/java/orbit/auth/Shop.java`). The game client buys nothing itself
(`AmmunitionBuyRequest` is not sent), everything goes through the website.

### 3.1 `GET <origin>/indexInternal.es?action=internalDock&tpl=internalDock<Tab>`: shop tab

- `Tab`: `Ships`, `Laser`, `Generator`, `Drones`, `Ammo`, `Booster`, `PetGear`, `PetProtocols`, `ShipModel`, `Customization`,
  `Specials` (there is no `Extras` tab; the website returns `Ships`). `Referer`: `…internalStart`.
- Called by:
  - `Shop.ammunition()` → `Ammo`, `Shop.boosters()` → `Booster` (lines 80–90): `OrbitMain.shopFor` (line 508) for
    `BuyWatch`: checked every 10 s, when an item of the config's shopping list runs short, at most once per 10 min per item;
  - `Shop.byLoot(tab)` (line 153): the leveling mode: `LevelWatch.buy` (line 1044; the tab by loot id: `ship_` → Ships,
    `equipment_weapon_` → Laser, `equipment_generator_` → Generator, `drone_` → Drones, `equipment_petgear_`/`pet_` → PetGear),
    `LevelWatch.launcherRockets` (line 584, `Ammo`);
  - `SiteRecon`: all tabs.
- Response: HTML. The bot cuts out the JS literal after `Shop.Parameters` (balanced brackets) and reads it as lenient JSON
  (unquoted keys, single quotes, trailing commas). It takes `itemData`:

  | Product field | Meaning |
  |---|---|
  | key `itemData` | the product id for purchase (`itemId`); for ships/lasers/generators = loot id, for drones `"1"` Flax, `"2"` Iris |
  | `category` | category for purchase (`ship`, `weapon`, `generator`, `drone`, `pet`, `special`…) |
  | `code` | code (`DMG-B01`, `LCB-10`…) |
  | `price` | price for 1 piece |
  | `currency` | `virtual` = credits, `real` (or `uridium`) = uridium, `null` = for money |
  | `maxAmount` | maximum per purchase |
  | `isLevelSetable`, `levelItemShopData.<n>.price`, `maxLevel` | prices by level (pet equipment) |
  | `isPaymentItem` | for real money; skipped |
  | `dailyLimitMax`, `dailyLimitRemaining` | how many may be bought a day, how many are left (Galaxy Coupons, docs/FIESTA.md §7) |
  | `imageVars.loot_id` | the real loot id (for bundles the item inside); `byLoot` indexes by it, skips `package_*` |

  Also present (not read): `name`, `description` (HTML with characteristics), `isBuyable`, `requiresShipInActiveHangar`,
  `amountsSelectable`, `isOwned`, `salePrice`, `discountPercent`, `isTechFactoryDrone`.
- Errors: status ≠ 200 → `IOException`; no `Shop.Parameters` or it could not be parsed → the page is saved to
  `local/shop-last-page.html` (permissions 600).

### 3.2 `POST <origin>/ajax/shop.php` `action=purchase`: purchase

- Body (as `resources/js/shop.js processPurchase`): `action=purchase`, `category`, `itemId`, `amount`, `level` (the level or
  empty), `selectedName` (the pet name `Pet` for `category=pet`; without a name the website refuses with "The P.E.T. name must contain 1 to
  16 characters!"; otherwise empty).
- `Referer`: the tab page (`Shop.purchase(item, amount, tab[, level])`, line 223) or the `Ammo` page
  (`Shop.purchase(item, amount)`, line 233; the `BuyWatch` path).
- Response: JSON. Success `{"result":"success", …}` with `userShip`, `updatedPrice` (the new price; this is how the price of the next drone grows),
  `updatedMaxAmount`, `dailyLimitRemaining`, `removeItem`, `removeBuyableDrones`, `removeHangarSlot`, `showEquipOption`,
  `isShipDumpEmpty`. Refusal `{"result":"error","message":"…"}`.
- What the bot reads: the response is cut to 300/400 characters and masked; `Shop.refused()` is `result` ≠ `success` (for a cut
  response, a search for `"result":"success"` in the text); `Shop.isError()` is `isError` ≠ 0, `error: true` or the word `error` (the
  `BuyWatch` path, a refusal → `IOException`). Status ≠ 200 → `IOException` with the response text (without tags, up to 200 characters, masked;
  `Shop.bodyTail`, since 2026-12-06). The "Moth" formation (`drone_formation_f-09-mo`, category `drone`, tab
  `Drones`) answered 500 for all starter accounts on 2026-12-06, although the request matches the page's (`shop.js processPurchase`); the cause
  was not found out. Since 2026-12-02 another credit formation fails the same way, while on 2026-12-01 two accounts bought the Moth on the
  first attempt with the same code. Therefore: (1) of several offers of a tab with the same `loot_id`, the one whose key equals
  the product itself is taken (`Shop.parseByLoot`; before, the first one found); (2) after a response ≠ 200 the sent fields
  (without secrets) are written to the journal and the tab page is saved to `local/debug/shop-<tab>-<time>.html` (once an hour per tab),
  to compare the offer with the earlier one.
  The saved page (2026-12-06) showed the Moth's offer unchanged against 2026-11-26 (same key, category, price, fields, the same
  `shop.js`), and the page sends `level` and `selectedName` empty as well. The one difference left was the request itself: the
  page posts through jQuery's `$.ajax` (`X-Requested-With: XMLHttpRequest`, `Accept: application/json, text/javascript, */*;
  q=0.01`, `charset=UTF-8`), the bot posted a plain form. Since then both purchase paths post as the page does
  (`HttpSession.postAjax`). Not confirmed live yet: if the Moth still fails with 500 on this build, the next step is to record
  what a real browser sends for the same purchase and compare it byte by byte (headers, cookies, field order).
- Special case: the cloaking CPU `CL04K-XL` is not on the `Ammo` page; the bot buys it as the product `equipment_extra_cpu_cl04k-xl`,
  category `special`, one at a time, 15 750 uridium (`OrbitMain.shopFor`, a fact seen in live play).
- Before the request the shop page itself checks for an empty active hangar (`requiresShipInActiveHangar`), money, quantity and
  the pet level; the bot checks money and price against the plan by itself (`LevelWatch.buy`).

### 3.3 `POST ajax/shop.php action=equipItems`: not used

"Equip at once" after a purchase: the same fields (`category`, `itemId`, `amount` is how many were bought, `level`, `selectedName`).

### 3.4 `POST ajax/dock.php command=equipLastShip | dontEquip`: not used

The "equip the ship" question after winning a ship at the auction.

---

## 4. Auction

Parsed by `orbit.bot.level.AuctionBoard` (`bot/src/main/java/orbit/bot/level/AuctionBoard.java`), bids by `orbit.app.AuctionWatch`
(leveling mode, only configs of the "Leveling" folder). Bids are in credits, "buy now" is in uridium. The minimum bid is 10 000.

### 4.1 `GET <origin>/indexInternal.es?action=internalAuction`

- `Referer`: `…internalStart`.
- Called by: `AuctionWatch.read` (`app/.../AuctionWatch.java:204`): the auction thread: the first time 2–3 min after login, then
  it sleeps until ~150–180 s before the end of the hour (at most 30 min at a time); in the "window" (`window`, line 78) every 45–60 s, in the last
  120 s every 10–15 s; `LevelWatch.auction` (line 1131): the bid plan to the log; `SiteRecon`.
- Response: HTML, only the **hourly** auction (about 61 lots). What `AuctionBoard.parse` reads:
  - rows `tr.auctionItemRow` with `itemKey="item_<hour|day|week>_<n>"`; cells `auction_item_name_col` (name),
    `auction_item_type` (section), `auction_item_highest` (leader, `-` means none), `auction_item_current` (current bid),
    `auction_item_you` (my bid), `auction_item_instant` (the "at once" price); hidden fields `item_<…>_lootId`,
    `item_<…>_instantBuy` (`1` means it can be bought at once); there are also `_descr`, `_bid`, `_buyPrice`. A lot repeated in the
    "my bids" table is taken once.
  - timers `var counterHour|counterDay|counterWeek = {second, minute, hour, day}` → seconds to the end;
  - the bid token `reloadToken = '<hex>'` (JS); the button `id="auction_place_bid" value="…"` (text in the page's language).
  - Not read: `myBidCount {hour, day, week}`, the choice of past auctions `history_<id>`.
- Numbers have thousands separators (`222.706.666`).

### 4.2 `POST <origin>/ajax/auction.php` `command=getAuctionList`

- Body (as `js/auction.js`): `command=getAuctionList`, `category` = `hour` | `day` | `week`, `list` = `current` | `mybids` | `history`.
  `Referer`: `…internalAuction`.
- Called by: `AuctionWatch.readWithDay` (line 215; `day`/`current` after every page 4.1 in the "window"), `AuctionWatch.history`
  (line 122; `hour`/`history`, once before the window's bids), `LevelWatch.auction` (`day`/`current`), `SiteRecon auction`
  (all 9 combinations).
- Response: JSON `{"result": "OK", "code": "<html>"}`. The bot reads `code`:
  - `current` / `mybids`: the same lot rows as on the page (`mybids` answers the same as `current`);
  - `history`: the 12 latest auctions of the category: `tbody#auction_history_<id>`, in the rows `auction_history_name_col` and
    `auction_history_current`; only **sold** lots. `AuctionBoard.medians` → the median price by name = the bid ceiling.
- On a read error: without the daily list (only hourly lots) / without a ceiling.

### 4.3 `POST <origin>/indexInternal.es?action=internalAuction&reloadToken=<token>`: bid

- Body (form `placeBid`, `AuctionBoard.bidForm`): `reloadToken` (from 4.1), `auctionType` (`hour`|`day`|`week`), `subAction=bid`,
  `lootId`, `itemId` (= the lot's `itemKey`, `item_hour_<n>`), `credits` (the bid), `auction_buy_button` (the button's value from the page,
  else `BID`). A common reference implementation does the same on `indexInternal.es` with `action=internalAuction` in the body.
- `Referer`: `…internalAuction`.
- Called by: `AuctionWatch.bid` (line 141): with no token it does not bid; no bids in the last 5 s of the hour; 2–5 s
  between bids.
- Response: the HTML of the new auction page (after a redirect). The bot parses it as 4.1: a new `reloadToken` for the next
  bid, and `current` and `mine` for the lot. The bid is not accepted if the lot is missing or `mine` < the sent one; the page is saved to
  `local/debug/auction-bid-<time>.html`. The website's text comes from elements with the class `error|success|message|infobox` (the placeholder
  "this text will be replace on ajax call" is dropped).
- Not known: the bid step, when credits are charged, whether they are returned when outbid.

### 4.4 Not used

- `GET indexInternal.es?action=internalAuction&subAction=buy&lootId=<lootId>&reloadToken=<token>`: instant purchase for uridium.
- Game protocol: `AuctionListRequest{auctionType}`, `AuctionBidRequest{price, type, lootId}`, `AuctionQuickBuyRequest`.

---

## 5. Skylab

The classes are `orbit.auth.Skylab` (reading and transport) and `orbit.auth.SkylabUpgrades` (upgrades and robots).

### 5.1 `GET <origin>/indexInternal.es?action=internalSkylab`

- `Referer`: `…internalStart`.
- Called by: `Skylab.read` (`auth/.../Skylab.java:72`): `OrbitMain.watchSkylab` (line 1192; 20–60 s after login, then
  every 20–25 min, the window card), the "Refresh" button (`refreshInfo`, line 1162), `SkylabCare` through `skylabFor.stock`;
  `Skylab.transport` (line 127) reads the page before and after an order; `SkylabUpgrades.read` (line 53): the leveling mode
  (`LevelWatch.skylab`, line 635); `SkylabDump` saves the page to `local/skylab-<account>.html`.
- Response: HTML. What is read:

  | Marker in the markup | Meaning | Who |
  |---|---|---|
  | `Skylab.showModule('<module>')` … `level skylab_font_level[_inactive]">N` | module level, `_inactive` means switched off | `Skylab` |
  | `id="view_<ore>_stock"` … a number | ore in storage | `Skylab` |
  | `id="view_<ore>_maximal"` … `maximal_number` | storage capacity | `Skylab` |
  | `progress_timer_transportModule` | transport under way | `Skylab` |
  | `<module>_skylabPendingRobots>N<` | robots waiting to be installed | `Skylab` |
  | `name="reloadToken" value="…"` | the transport form's token | `Skylab.transport` |
  | `"balance":{"uridium":N` (`User.Parameters`) | uridium (for the report) | `Skylab.transport` |
  | `module_infobox_<module>_footer` … `level_icon">N` | level | `SkylabUpgrades` |
  | `module_infobox_<module>_upgrade_large` … rows `firstRow`/`secondRow`/`thirdRow` (`URI`, `кредитов`/`credits`, `Время`/`Time`, `Прометиум`, `Эндуриум`, `Тербиум`) | price of the next level: normal and "urgent" (+uridium), time `h:mm` (the Russian row labels are matched literally by `SkylabUpgrades`; English ones are accepted too) | `SkylabUpgrades` | <!-- neutral-ok: the site text matched literally -->
  | `progress_timer_<module>` | an upgrade is running | `SkylabUpgrades` |
  | `<collector>_skylabActiveRobots">N` | the collector's active robots (of 12) | `SkylabUpgrades` |
  | `var rid = '<hex>'` | token of the upgrade links | `SkylabUpgrades` |

  Modules: `baseModule`, `solarModule`, `storageModule`, `transportModule`, `xenoModule`, `prometiumCollector`,
  `enduriumCollector`, `terbiumCollector`, `prometidRefinery`, `duraniumRefinery`, `promeriumRefinery`, `sepromRefinery`.
- Errors: status ≠ 200 or neither modules nor ore → `IOException` ("wrong page or the website changed its markup").

### 5.2 `POST <origin>/indexInternal.es` `subaction=startTransport`: transport to the cargo hold

- Body (as a common reference implementation of the Skylab sender): `reloadToken` (from 5.1), `action=internalSkylab`, `subaction=startTransport`,
  `mode` = `normal` | `fast` (fast, paid in uridium), `construction=TRANSPORT_MODULE`, `count_<ore>` for 8 ores in order:
  `prometium`, `endurium`, `terbium`, `prometid`, `duranium`, `xenomit`, `promerium`, `seprom` (0 means do not carry).
- `Referer`: `…internalSkylab`.
- Called by: `Skylab.transport` (line 127) from `SkylabCare` (`modules.skylab`, once per `everyMinutes` and when enrichment needs it,
  at most once per 2 min). Order: GET 5.1 → no token or a transport already under way → `IOException` → pause 2–5 s → POST →
  GET 5.1 once more.
- The response itself is not parsed (as in the common reference). Accepted if after the order the transport is "under way" **or** the ore left the storage
  (the fast one arrives at once and is never "under way"). Otherwise `Skylab.Refused` with the text from the blocks `error|failure|warning|alert|message|notice`.
  Status ≥ 400 → `IOException`. The responses of accepted orders (without tokens) are `local/debug/skylab-sent-*.html`, the last 30.

### 5.3 `GET <origin>/indexInternal.es?action=internalSkylab&subaction=upgrade|instantUpgrade&construction=<module>&reloadToken=<rid>`

- The page's link: `upgrade` is normal (credits + ore), `instantUpgrade` is urgent (+uridium, with a confirmation on the website).
  The token is `var rid` from 5.1.
- Called by: `SkylabUpgrades.upgrade` (line 66) from `LevelWatch.skylab` (one upgrade per advisor round, once per ~30 min).
- Response: the HTML of the Skylab page, parsed as 5.1; started if the module is in `running` or its level grew. Status ≠ 200 → `IOException`.

### 5.4 `POST <origin>/ajax/skylab.php` `command=buySkylabRobot`

- Body: `command=buySkylabRobot`, `type=1` (250 credits; `type=2` is 50 uridium, not used), `construction=<collector>`
  (`prometiumCollector` | `enduriumCollector` | `terbiumCollector`). `Referer`: `…internalSkylab`.
- Called by: `SkylabUpgrades.buyRobot` (line 77) from `LevelWatch.skylab`: up to 12 robots per collector, a 2 s pause between purchases.
- Response: JSON with `result: OK` on success (the bot looks for the substring `"OK"`; the exact form was not recorded), cut to 300 characters.

### 5.5 Not used

Links of the page with the same `reloadToken`: `subaction=setActive` / `setInactive&construction=<module>` (switch a module on/off),
`subaction=instantFinishUpgrade` (finish for uridium, `js/skylab.js`), `subaction=abortUpgrade` (cancel).

---

## 6. Login calendar

### 6.1 `GET <origin>/flashAPI/dailyLogin.php?doBook=1`

- Marks today's day of the login calendar (as a common reference behaviour does right after login; another reference does it once per 24 h).
  `Referer`: `…internalStart`.
- Called by: `DailyLogin.claim` (`auth/.../DailyLogin.java:69`) from `OrbitMain.watchCalendar` (line 1030): the first time
  30–90 s after login, then a check every 10 min whether a new server day (Europe/Berlin) has begun; after a failure, after
  30 min. The marked day goes to `local/calendar.properties`. Can be switched off in the account's settings.
- Response: JSON (the body is cut to 200 characters and masked):
  - `{"success":true}`: marked now (`booked()`);
  - `{"isError":1,"error":{"message":"Already booked today"}}`: already marked earlier (by the client or by hand) (`already()`);
  - otherwise a warning with the code and text, retry in 30 min.

---

## 7. Pilot and other pages

### 7.1 `GET <origin>/indexInternal.es?action=internalPilotSheet`

- Called by: `PilotName.change` (`auth/.../PilotName.java:57`, request at 63). `Referer`: `…internalStart`.
- Check: status 200 and the page contains `changeUsername`, otherwise `IOException`.

### 7.2 `POST <origin>/indexInternal.es` `subAction=changeUsername`

- Body: `action=internalPilotSheet`, `subAction=changeUsername`, `userName=<new name>` (up to 20 characters, no spaces at the ends;
  checked before the request). `Referer`: the page 7.1. A pause of 2–5 s before sending.
- Called by: the window "More ▾ → In-game name…" (`OrbitMain`, line 783, `feed.setRenamer`) and `orbit.app.RenamePilot <account> <name> […]`.
- Response: JSON `{"status": "OK" | …, "message": "<html>"}`; `ok` = `status` equals `OK` ignoring case, `message` without tags.
  Not JSON or no `status` → `IOException`. The website refuses if the name is taken or ~48 h have not passed.

### 7.3 Other website pages: not used

Found in the links of saved pages (`local/recon/`): `indexInternal.es?action=internalStart` (the start page; only as
`Referer`), `internalGalaxyGates`, `internalHallofFame`, `internalHistory`, `internalMessaging`, `internalNewClan`,
`internalNewClanDetails`, `internalCaptain`, `internalEvoucher`, `internalPayment`, `internalPaymentProxy`,
`flashAPI/openPayment.php?section=uridium`, `action=core`. The `internalDock` tabs are listed in 3.1.

---

## 8. The official client with the bot's session

### 8.1 `HandPlay.launch` (`app/src/main/java/orbit/app/HandPlay.java:243`)

The bot does not request these pages itself: it starts the official client with the arguments `--url=<origin>/indexInternal.es?action=<action>`
and `--dosid=<dosid>`, the profile `local/client-profile-<account>` / `local/client-site-<account>` and the proxy
`socks5://127.0.0.1:<relay port>`; the game hosts `*.prod.darkorbit.com` are mapped to loopback.

- "Play by hand" / "Watch": `action=internalMapRevolution` (the game page).
- "Account website" (`HandPlay.site`, line 375): `action=internalStart`; logging out of the website is blocked by `SiteGuard` (1.9).

---

## 9. Game CDN

### 9.1 `GET https://darkorbit-22.bpsecure.com/spacemap/graphics/minimaps/minimap-<mapId>-700.jpg`

- Called by: `MinimapBackgrounds.load` (`app/.../gui/MinimapBackgrounds.java:73`), once per map; the file is cached in
  `local/minimaps/<mapId>.jpg`. Through the proxy of the first account with a proxy (`useProxy`), otherwise directly. `java.net.http.HttpClient`,
  timeouts 10/20 s, redirects are followed.
- Response: JPEG 700×436. Not 200 or `Content-Type` not `image/*` means no picture. The picture number may differ from the map
  (`MapCatalog.minimapPicture`: for escort maps the picture is 430, 431 answers 404).

### 9.2 `GET …/spacemap/xml/resources.xml` and `…/spacemap/<location>maps-config.xml?__cv=<hash>`

- The script `scripts/update-maps.sh` → `tools/update_maps.py` (User-Agent `BigPointClient/1.6.9`; the CDN sends gzip even unasked).
  From `resources.xml`: `<location id path>` and `<file id="maps-config" location name type hash>`; then the map config itself
  (`scaleFactor`, `<reference selector children>`) → `reference/maps/maps.json`.

### 9.3 `GET …/spacemap/templates/<lang>/resource_items.xml`

- `tools/update_item_names.py` (`scripts/update-item-names.sh`), `tools/craft_doc.py` (`scripts/update-craft-doc.sh`);
  User-Agent `Mozilla/5.0`. The texts `items_<lootId>_fullname` and short effects.

### 9.4 `GET …/spacemap/templates/<lang>/resource_quest.xml`

- `tools/update_quest_titles.py` (`scripts/update-quest-titles.sh`): quest titles (the server does not send them).

### 9.5 `GET …/spacemap/{main,preloader,loadingscreen}.swf?__cv=<unix time>`

- `tools/update_protocol.py` (`scripts/update-protocol.sh`), headers `User-Agent: Mozilla/5.0`, `Cache-Control: no-cache`;
  `__cv` bypasses an old copy in the CDN cache after a patch. The `Last-Modified` date of `main.swf` is the client's date. Check: the file
  starts with the SWF signature.

---

## 10. Downloading the client and tools (GitHub)

### 10.1–10.2 `GET https://github.com/kaiserdj/Darkorbit-client/releases/download/v<VERSION>/…`

- `ClientSetup.install` (`app/src/main/java/orbit/app/ClientSetup.java:168`), version `2.8.0`; `HttpClient` following
  redirects (GitHub → file storage).
- First the system's feed: `latest.yml` (Windows), `latest-linux.yml` (Linux); from it the sha512 of the needed file (`checksum`). For
  macOS the feed is outdated: the sum is hard-coded (`Os.MAC.pinned`), the feed is not requested.
- Then the file itself: `DarkOrbit-Client-Setup-<v>.exe`, `DarkOrbit-Client-<v>.AppImage`, `DarkOrbit-Client-<v>-mac.zip` (~125 MB,
  timeout 20 min) → sha512 check → install.

### 10.3 `git clone https://github.com/ProjectOpenOrbit/darkorbit-netcode-parser.git`

- `tools/update_protocol.py`: the protocol parser for the decompiled client.

---

## 11. Proxy check and external IP

`orbit.auth.proxy.ProxyRoute` (`auth/src/main/java/orbit/auth/proxy/ProxyRoute.java`). `verify()` (line 111) runs before every login;
without a working proxy no login is made at all (never directly). `check()` (line 154) is also the check button in the account
windows (`ManagerWindow`, `AccountDialog`) and the proxy check from the command line (`OrbitMain`).

### 11.1 TLS handshake with `www.darkorbit.com:443`

Not an HTTP request: a tunnel is opened through the proxy (`ProxyConnector`, the proxy resolves the name), and `tlsHandshake` (line 212)
performs TLS with certificate and host name verification. Timeout 15 s. An open tunnel with no answer from the website means "the proxy is fake or
overloaded". Without a proxy the step is skipped.

### 11.2 `GET https://ipinfo.io/json`

- `lookupGeo` (line 182), through the same proxy (`HttpClient` with `selector()`), `Accept: application/json`, timeouts 10 s.
  Also without a proxy, to show which IP the account works from.
- Response: JSON `{"ip": "<ip>", "country": "<CC>", …}`; the bot takes `ip` (the address form is checked) and `country` (two capital letters).

### 11.3 `GET https://api.ipify.org`

- `lookupIp` (line 221): the fallback if 11.2 did not answer. Response: the address as plain text.

---

## 12. What could not be established

- The exact names of the parameters of the one-time token in the login form's `action` (the bot takes the whole URL) and the full list of flashvars.
- The meaning of `sign` in `GameAPI.php` links and how it is built.
- The full list of `flashAPI/inventory.php` actions; the exact response form of `activateShip` on success (the bot checks only `"isError":0`).
- The response format of a Skylab transport order (the bot does not parse it) and the exact JSON of `buySkylabRobot`.
- Auction: the bid step, when credits are charged and whether they are returned when outbid; whether a captcha appears.
- Numeric limits on the website's request rate, other than the observations listed.
