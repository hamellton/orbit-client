# HTTP-API сайта DarkOrbit — как его использует бот

Справочник по всем HTTP-запросам, которые программа шлёт сайту игры, его CDN и сторонним сервисам: что отправляется,
что приходит, что из ответа читается и кто это вызывает. Плюс адреса и параметры, найденные разведкой, которые бот пока
не использует (помечены **«не используется»**). Машиночитаемая версия — [`http-openapi.yaml`](http-openapi.yaml)
(OpenAPI 3.0). Игровой протокол (TCP) — не здесь: `docs/recon/REPORT.md`, `docs/api/protocol/`.

Все значения в примерах — заглушки: `<server>` (код сервера, например `int1`), `<origin>` = `https://<server>.darkorbit.com`,
`<dosid>`, `<userId>`, `<sessionId>`, `<token>`, `<hangarId>`, `<itemId>`. Номера строк — на момент написания (2026-12-06).

## Содержание

| № | Эндпоинт | Метод | Кто вызывает | Зачем |
|---|---|---|---|---|
| 1.1 | `http://darkorbit-22-client.bpsecure.com/bpflashclient/windows.x64/repository/Updates.xml` | GET | `AuthClient.useClientUserAgent` | версия официального клиента для User-Agent |
| 1.2 | `https://www.darkorbit.com/` | GET | `AuthClient.loginWithPassword` | главная с формой входа `bgcdw_login_form` |
| 1.3 | `https://sas.bpsecure.com/Sas/Authentication/Bigpoint?…` (action формы) | POST | `AuthClient.loginWithPassword` | вход по логину и паролю → `dosid` |
| 1.4 | `<origin>/indexInternal.es?action=internalMapRevolution` | GET | `AuthClient.loadGameSession` | страница игры: flashvars (`sessionID`, `userID`, `mapID`…) |
| 1.5 | `<host>/<basePath>/xml/maps.php` | GET | `AuthClient.loadGameSession`, `serverForMap` | карта → игровой сервер `host:port` |
| 1.6 | `<origin>/ajax/instances.php` `command=getInstanceList` | POST | `AuthClient.instances` | серверы логина (кнопка «Сервер») |
| 1.7 | `https://<server>.darkorbit.com/GameAPI.php?req=…&sign=…` | GET | `AuthClient.switchTo` | переход на другой сервер того же логина |
| 1.8 | `GameAPI.php?action=core.bpid&bpid=…` | GET | — | **не используется** (скрипт страниц) |
| 1.9 | `indexInternal.es?action=externalLogout` | GET | — | **не используется**, блокируется `SiteGuard` |
| 2.1 | `<origin>/flashAPI/inventory.php?action=getHangarList` | GET | `Hangars.listJson` | ангары, деньги, корабли, слоты |
| 2.2 | `<origin>/flashAPI/inventory.php` `action=getHangar` | POST | `Hangars.hangarJson/items/petItems` | предметы ангара и оснащение конфигов |
| 2.3 | `<origin>/flashAPI/inventory.php` `action=activateShip` | POST | `Hangars.activate` | сменить активный корабль |
| 2.4 | `<origin>/flashAPI/inventory.php` `action=move` | POST | `Hangars.move/moveDrone` | переложить предметы (корабль, питомец, дрон ↔ инвентарь) |
| 2.5 | `<origin>/flashAPI/inventory.php` `action=setFavourite` | POST | `Hangars.setFavourite` | отметить корабль избранным (для ССД) |
| 2.6 | `<origin>/flashAPI/inventory.php` `action=sellDrone` | POST | `Hangars.sellDrone` | продать дрон |
| 2.7 | `indexInternal.es?action=internalDock&subAction=changeHangar…` | GET | — | **не используется** (смена ангара ссылкой шапки) |
| 3.1 | `<origin>/indexInternal.es?action=internalDock&tpl=internalDock<Tab>` | GET | `Shop.page/byLoot` | вкладка магазина, `Shop.Parameters.itemData` |
| 3.2 | `<origin>/ajax/shop.php` `action=purchase` | POST | `Shop.purchase` | покупка |
| 3.3 | `<origin>/ajax/shop.php` `action=equipItems` | POST | — | **не используется** («поставить сразу») |
| 3.4 | `<origin>/ajax/dock.php` `command=equipLastShip/dontEquip` | POST | — | **не используется** |
| 4.1 | `<origin>/indexInternal.es?action=internalAuction` | GET | `AuctionWatch.read`, `LevelWatch.auction`, `SiteRecon` | часовой аукцион, таймеры, токен ставки |
| 4.2 | `<origin>/ajax/auction.php` `command=getAuctionList` | POST | `AuctionWatch`, `LevelWatch.auction`, `SiteRecon` | дневной/недельный список, мои ставки, хроника |
| 4.3 | `<origin>/indexInternal.es?action=internalAuction&reloadToken=<token>` | POST | `AuctionWatch.bid` | ставка (форма `placeBid`) |
| 4.4 | `indexInternal.es?action=internalAuction&subAction=buy…` | GET | — | **не используется** (мгновенная покупка за уридий) |
| 5.1 | `<origin>/indexInternal.es?action=internalSkylab` | GET | `Skylab.read`, `SkylabUpgrades.read`, `SkylabDump` | модули, склад, транспорт, цены улучшений, токены |
| 5.2 | `<origin>/indexInternal.es` `subaction=startTransport` | POST | `Skylab.transport` | транспорт руды со Скайлаба в трюм |
| 5.3 | `<origin>/indexInternal.es?action=internalSkylab&subaction=upgrade\|instantUpgrade…` | GET | `SkylabUpgrades.upgrade` | улучшение модуля |
| 5.4 | `<origin>/ajax/skylab.php` `command=buySkylabRobot` | POST | `SkylabUpgrades.buyRobot` | робот для сборщика |
| 5.5 | `…internalSkylab&subaction=setActive\|setInactive\|instantFinishUpgrade\|abortUpgrade…` | GET | — | **не используется** |
| 6.1 | `<origin>/flashAPI/dailyLogin.php?doBook=1` | GET | `DailyLogin.claim` | награда календаря входа за день |
| 7.1 | `<origin>/indexInternal.es?action=internalPilotSheet` | GET | `PilotName.change` | досье пилота (проверка, что смена имени есть) |
| 7.2 | `<origin>/indexInternal.es` `subAction=changeUsername` | POST | `PilotName.change` | новое имя пилота |
| 7.3 | прочие `indexInternal.es?action=internal…`, `flashAPI/openPayment.php` | — | — | **не используются** (перечень) |
| 8.1 | `<origin>/indexInternal.es?action=internalMapRevolution\|internalStart` | (клиент) | `HandPlay.launch` | открывает официальный клиент, бот сам не запрашивает |
| 9.1 | `https://darkorbit-22.bpsecure.com/spacemap/graphics/minimaps/minimap-<map>-700.jpg` | GET | `MinimapBackgrounds.load` | фон мини-карты |
| 9.2 | `…/spacemap/xml/resources.xml`, `…/graphics/maps-config.xml?__cv=<hash>` | GET | `tools/update_maps.py` | размеры карт |
| 9.3 | `…/spacemap/templates/<lang>/resource_items.xml` | GET | `tools/update_item_names.py`, `tools/craft_doc.py` | названия предметов |
| 9.4 | `…/spacemap/templates/<lang>/resource_quest.xml` | GET | `tools/update_quest_titles.py` | названия квестов |
| 9.5 | `…/spacemap/{main,preloader,loadingscreen}.swf?__cv=<time>` | GET | `tools/update_protocol.py` | клиент для разбора протокола |
| 10.1 | `https://github.com/kaiserdj/Darkorbit-client/releases/download/v<ver>/latest*.yml` | GET | `ClientSetup.install` | контрольная сумма клиента |
| 10.2 | `https://github.com/kaiserdj/Darkorbit-client/releases/download/v<ver>/<asset>` | GET | `ClientSetup.install` | скачать клиент |
| 10.3 | `https://github.com/ProjectOpenOrbit/darkorbit-netcode-parser.git` | git clone | `tools/update_protocol.py` | парсер протокола |
| 11.1 | `www.darkorbit.com:443` (TLS-рукопожатие, без HTTP) | — | `ProxyRoute.check` | прокси реально доходит до сайта |
| 11.2 | `https://ipinfo.io/json` | GET | `ProxyRoute.lookupGeo` | внешний IP и страна |
| 11.3 | `https://api.ipify.org` | GET | `ProxyRoute.lookupIp` | внешний IP (запасной) |

---

## 0. Обзор

### Базовые адреса

| Что | Адрес | Откуда берётся |
|---|---|---|
| Главная (вход) | `https://www.darkorbit.com/` | `AuthClient.Endpoints.production()` (`auth/.../AuthClient.java:44`) |
| Сервис входа Bigpoint | `https://sas.bpsecure.com/Sas/Authentication/Bigpoint?<одноразовый токен>` | `action` формы `bgcdw_login_form` на главной |
| Сайт сервера (аккаунта) | `https://<server>.darkorbit.com` — «origin» | шаблон `https://%s.darkorbit.com`; код сервера `[a-z]+\d+` (`int1` = GE1, `ru1`, `gb2`…) |
| CDN | flashvar `cdn` (у кластера 22 — `https://darkorbit-22.bpsecure.com/`) + `basePath` (обычно `spacemap`) | страница игры (1.4) |
| `maps.php` | `<flashvar host>/<basePath>/xml/maps.php` | только с сайта сервера, не с CDN (1.5) |
| Лента обновлений клиента | `http://darkorbit-22-client.bpsecure.com/bpflashclient/windows.x64/repository/Updates.xml` | константа, **http**, не https |

Все запросы к сайту после входа идут на origin своего сервера (`GameSession.host`). Хост считается «сервером аккаунта»,
если подходит под `^[a-z]+\d+\.darkorbit\.com$` (`AuthClient.java:47`).

### HTTP-клиент: `orbit.auth.HttpSession` (`auth/src/main/java/orbit/auth/HttpSession.java`)

Один экземпляр на аккаунт (не потокобезопасен), общий для входа и всех запросов к сайту (`AuthClient.http()`).

- `HttpURLConnection` через `Proxy` аккаунта: `Proxy.NO_PROXY` или локальный ретранслятор `LocalProxy`
  (`ProxyRoute.httpProxy()`), который сам проходит авторизацию на настоящем SOCKS5/HTTP-прокси.
- Таймауты соединения и чтения — 30 с (`TIMEOUT_MS`).
- Переадресации — вручную, до 10 (`MAX_REDIRECTS`), чтобы сохранить cookie каждого шага и между хостами
  (`execute`, строки 96–153). На 301/302/303 метод становится GET и тело отбрасывается; 307/308 повторяют метод и тело.
  `Referer` следующего шага — URL предыдущего. Ответ (`Response`) — статус, **итоговый** URL, заголовки, тело.
- Заголовки каждого запроса: `User-Agent` (см. ниже), `Accept: text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8`,
  `Accept-Language: ru-RU,ru;q=0.9,en;q=0.8`, `Accept-Encoding: gzip, deflate` (ответ распаковывается сам), `Referer`
  (если передан), `Cookie`. POST — `Content-Type: application/x-www-form-urlencoded`, поля в UTF-8 (`postForm`, строка 64).
  `X-Requested-With` бот **не шлёт** — сайт и без него отвечает на `ajax/*.php`.
- Тело ошибки (≥ 400) читается из `getErrorStream`, а не бросается исключением: вызывающий сам смотрит `status()`.
- **Cookie.** Хранилище — `java.net.CookieManager(ACCEPT_ALL)`, но заголовок `Cookie` бот собирает сам
  (`cookieHeader`, строка 162): `name=value; name=value`, с проверкой срока, `Secure` и пути. Причина: CDN сайта (Alibaba)
  ставит `acw_tc` с `Max-Age`, после чего `CookieManager.get` переходит на формат RFC 2965 (`$Version`, значения в кавычках,
  `$Path`), сайт читает `dosid` вместе с кавычками и отвечает переадресацией на `index.es?…&loginError=95`.
- Сохранённый `dosid` кладётся как cookie версии 0, домен = хост сервера, путь `/` (`setCookie`, строка 87).
- Журнал: `HTTP <метод> <хост><путь> -> <статус>` на уровне DEBUG, без строки запроса (в ней бывают токены). С переменной
  окружения `ORBIT_HTTP_TRACE` — ещё имена (без значений) параметров запроса, отправленных cookie и `Set-Cookie`, код
  `loginError` и `Location` без значений.

**User-Agent.** Страницу игры сайт отдаёт только официальному клиенту, поэтому перед любым входом `AuthClient` ставит
`BigPointClient/<версия>` (`useClientUserAgent`, строка 287); версия — из `Updates.xml` (1.1), при ошибке `1.6.9`.
Дальше этот же User-Agent уходит во **всех** запросах сайта этого аккаунта (магазин, ангар, аукцион…). Сам `Updates.xml`
запрашивается ещё с пустым User-Agent (сессия создаётся с `""`).

### Как устанавливается сессия

Сессия сайта — cookie `dosid`. Сайт выдаёт `dosid` **любому** посетителю, вход подтверждает только страница игры (1.4) с
flashvars `sessionID` и `userID`. Один `dosid` открывает только свой сервер.

`AccountLogin.login()` (`auth/.../AccountLogin.java:55`) бережёт пароль:

1. Сохранённый в хранилище `dosid` этого сервера → `AuthClient.loginWithDosid` (1.1 → 1.4 → 1.5). Если сайт его не принял
   (`SESSION_EXPIRED`) — `dosid` забывается.
2. `dosid` любого другого сервера того же логина → вход там (1.4, 1.5) → `switchTo` (1.6 → 1.7 → 1.4 → 1.5).
3. Пароль → `loginWithPassword` (1.1 → 1.2 → 1.3 → 1.4 → 1.5). Вход по паролю попадает на сервер, где играли последним;
   если это не нужный — `switchTo`. Если пароль принят, а игра не открылась (техработы), полученный `dosid` всё равно
   сохраняется, чтобы повторы шли без пароля.

Каждый новый `dosid` (в том числе повёрнутый сайтом — `loadGameSession` берёт из хранилища cookie текущее значение, строка
206) сохраняется в зашифрованное хранилище. В лог `dosid`, `sessionID`, пароль не попадают (`SecretMask`).

Результат — `GameSession` (`auth/.../GameSession.java`): `host` (origin), `dosid`, `userId`, `sessionId`, `instanceId` (`pid`),
`mapId`, `gameHost`, `gamePort`, `platform`, `mapsUrl`.

Когда вход повторяется: при каждом (пере)подключении игры (`OrbitMain.rig` → `SessionSource.fresh`, `OrbitMain.java:316`,
перед ним `ProxyRoute.verify`), плановый перевход раз в 40–45 мин (`OrbitMain.planRefresh`, строка 1235), после «сайт
прислал страницу вместо списка ангаров» при смене корабля, после отказа «корабль не на станции» (до 2 раз).

### Ограничения и известное поведение

- **hCaptcha.** Примерно 4 входа по паролю за несколько минут с одного IP — и форма входа на главной получает капчу (её видно
  уже в обычном GET главной). Тогда бот выдаёт `CAPTCHA_REQUIRED` и просит `dosid` из браузера. Поэтому основной путь — `dosid`.
- **Техработы.** Вместо страницы игры сайт переадресует на `indexInternal.es?action=maintenance` (сообщение о нападении
  пришельцев на серверы). Признак — `action=maintenance` в итоговом URL; ошибка `MAINTENANCE`.
- **5xx.** Ответ ≥ 500 (не техработы) — `UNAVAILABLE` («сайт временно недоступен», повтор позже). Живой пример — nginx
  «503 Service Temporarily Unavailable» на странице игры.
- **Запросы подряд к инвентарю.** Сайт отказывал в вызове `inventory.php` сразу после другого (2026-11-14): бот спрашивает
  активный ангар один раз и делает паузу 3–6 с (`OrbitMain.hangarFor`). the reference bot держит 12 с между действиями с ангаром,
  бот — 15 с (`SWITCH_GAP_MS`).
- **Смена корабля.** Сайт может ответить «Переключаться между кораблями можно ещё раз через …» — бот ждёт названное время
  (или растущую паузу 30 с → 5 мин) не дольше 15 мин. «Только на станции» — корабль остался в космосе: перевход и повтор.
- **Скайлаб.** Заказ транспорта, отправленный через 0 мс после чтения страницы, сайт иногда молча не принимал — перед
  отправкой пауза 2–5 с, как у человека.
- **Смена имени пилота** — примерно раз в 48 ч.
- **Паузы бота между страницами**: советчик прокачки — 4 с (`LevelWatch.GAP_MS`), разведка — 4–9 с, Скайлаб/имя — 2–5 с перед
  отправкой формы.
- У the reference bot страница аукциона бывает под капчей; у бота не встречалась, отдельной обработки нет.

### Типовые ошибки входа (`AuthException.Reason`)

| Причина | Когда |
|---|---|
| `UNAVAILABLE` | `IOException`, ответ ≥ 500, `maps.php` без нужной карты, прокси недоступен |
| `MAINTENANCE` | итоговый URL с `action=maintenance` |
| `CAPTCHA_REQUIRED` | в ответе на вход снова форма входа и в ней `data-sitekey` или `h-captcha` |
| `INVALID_CREDENTIALS` | снова форма входа без капчи; нет пилота на нужном сервере; в хранилище нет ни пароля, ни `dosid` |
| `ACCOUNT_BLOCKED` | в ответе `banned` / `gesperrt` / `заблокирован` |
| `SESSION_EXPIRED` | вход по `dosid`: нет flashvars и есть `loginError`, чужой хост или форма входа |
| `UNEXPECTED_PAGE` | всё прочее; страница сохраняется в `local/debug/unexpected-page.html` (секреты замаскированы) |
| `PROXY_REJECTED` | прокси отверг логин или это не тот тип прокси |

---

## 1. Вход и сессия

### 1.1 `GET Updates.xml` — версия клиента

- URL: `http://darkorbit-22-client.bpsecure.com/bpflashclient/windows.x64/repository/Updates.xml`
- Вызов: `AuthClient.useClientUserAgent` (`auth/.../AuthClient.java:287`, запрос — строка 290), один раз на `AuthClient`.
- Ответ: XML (репозиторий обновлений), бот берёт первое совпадение `>([^<]+)</Version` → `BigPointClient/<версия>`.
- Ошибка/нет совпадения → версия `1.6.9` (`FALLBACK_CLIENT_VERSION`), только предупреждение в лог.

### 1.2 `GET https://www.darkorbit.com/` — форма входа

- Вызов: `AuthClient.loginWithPassword` (строка 91).
- Ответ: HTML. Бот ищет `<form … name="bgcdw_login_form" … action="…">` (регулярка `LOGIN_FORM`). `action` (HTML-сущности
  раскодируются) — адрес 1.3, относительно итогового URL главной.
- Нет формы: итоговый URL с `action=maintenance` → `MAINTENANCE`, иначе `UNEXPECTED_PAGE` «на сайте нет формы входа».
- Если в форме `data-sitekey`/`h-captcha` — капча уже здесь (выяснится после POST, см. 1.3).

### 1.3 `POST <action формы>` — вход по паролю

- URL: `action` формы — `https://sas.bpsecure.com/Sas/Authentication/Bigpoint?…` с одноразовым токеном в строке запроса.
- Тело (`application/x-www-form-urlencoded`): `username` — логин, `password` — пароль. Других полей бот не шлёт.
- `Referer`: итоговый URL главной.
- Цепочка переадресаций (наблюдение, `docs/recon/STAGE3.md`): `sas.bpsecure.com/Sas/Authentication/Bigpoint` →
  `www.darkorbit.com/ProjectApi/Authentication` → `<server>.darkorbit.com/ProjectApi/Authentication` (ставит `lastLogin`)
  → `<server>.darkorbit.com/indexInternal.es`. Cookie каждого шага сохраняются.
- Успех: итоговый хост — сервер аккаунта и для него есть cookie `dosid`. Бот запоминает `Accepted(origin, dosid)` и сразу
  читает страницу игры (1.4) с `afterPasswordLogin = true`.
- Неудача (`classifyLoginFailure`, строка 254): техработы; снова форма входа — с капчей → `CAPTCHA_REQUIRED`, без →
  `INVALID_CREDENTIALS`; ≥ 500 → `UNAVAILABLE`; слова бана → `ACCOUNT_BLOCKED`; иначе `UNEXPECTED_PAGE` с сохранённой
  страницей (однажды сайт увёл вход на `tac.bpsecure.com` — что он там спрашивает, не выяснено).
- Отказ входа на сайте выглядит как переадресация на `index.es?…&loginError=<код>`; `95` — сайт не принял `dosid`
  (в том числе из-за кавычек RFC 2965, см. «Cookie»).

### 1.4 `GET <origin>/indexInternal.es?action=internalMapRevolution` — страница игры

- Вызов: `AuthClient.loadGameSession` (строка 158, запрос — 159). Без `Referer`. Cookie `dosid` обязателен; User-Agent —
  `BigPointClient/<версия>` (иначе flashvars не приходят).
- Ответ: HTML со скриптом, передающим параметры Flash-загрузчику. `FlashVars.parse` (`auth/.../FlashVars.java`) берёт все пары
  `"ключ": "значение"` (первое вхождение ключа выигрывает; `\/`, `\"`, `\\`, `\uXXXX` раскодируются).

  | flashvar | тип | что бот делает |
  |---|---|---|
  | `sessionID` | строка | ID игровой сессии → `LoginRequest`; секрет, маскируется |
  | `userID` | целое | ID аккаунта |
  | `pid` | целое | ID инстанса (сервера) → `LoginRequest.instanceId` (`ru1` = 68) |
  | `mapID` | целое | текущая карта корабля |
  | `cdn` | URL | CDN; пусто → `UNEXPECTED_PAGE` «сайт не дал адрес cdn» |
  | `basePath` | путь | по умолчанию `spacemap` |
  | `host` (иначе `dynamicHost`) | URL | сайт сервера; отсюда `maps.php` (1.5) |
  | `platform` | строка | `PC_CLIENT` → `isMiniClient = true` |

  Ещё известные, но не читаемые: `factionID`, `lang` и другие (`docs/recon/REPORT.md`).
- Нет `sessionID`/`userID`: техработы → `MAINTENANCE`; «отказ» (в итоговом URL есть `loginError`, или хост не сервер аккаунта,
  или на странице форма входа) → после пароля `UNEXPECTED_PAGE` «пароль принят, игра не открылась», после `dosid` —
  `SESSION_EXPIRED`; иначе страница сохраняется и `UNEXPECTED_PAGE`.
- Нечисловые `userID`/`pid`/`mapID` → `UNEXPECTED_PAGE`.

### 1.5 `GET <host>/<basePath>/xml/maps.php` — серверы карт

- URL строится в `loadGameSession` (строки 196–198): база — flashvar `host` (сайт сервера, например
  `https://<server>.darkorbit.com/`), если пуст — `cdn`; путь — `<basePath>/xml/maps.php`. Сохраняется в `GameSession.mapsUrl`.
- Важно: копия на CDN перечисляет игровые хосты другого сервера (int1) — вход по ним даёт в игре
  `LoginResponse.status = WrongInstanceId`. Поэтому только с `host`.
- Вызовы: `AuthClient.loadGameSession` (строка 199) при каждом входе; `AuthClient.serverForMap` (строка 231) — после
  `ReloginCommand` игры (`GameConnection.java:450`), когда карта на другом игровом сервере.
- Ответ: XML. `MapServers.parse` (`auth/.../MapServers.java`):

  ```xml
  <maps>
    <map id="<mapId>"><gameserverIP>gameserver-<cluster>-<n>-public.prod.darkorbit.com:<port></gameserverIP></map>
    …
  </maps>
  ```

  Порт по умолчанию — 5001 (если в `gameserverIP` его нет).
- Нет нужной карты (бывало сразу после техработ) → ответ сохраняется в `local/debug/unexpected-page.html`, `UNAVAILABLE`
  «сайт не дал сервер карты N», повтор позже.

### 1.6 `POST <origin>/ajax/instances.php` — серверы логина

- Тело: `command=getInstanceList`. `Referer`: `<origin>/indexInternal.es?action=internalStart`.
- Вызов: `AuthClient.instances` (строка 324), только из `switchTo` (1.7).
- Ответ: JSON `{"result": "OK", "code": "<html>"}`. `result` ≠ `OK` или не JSON → `UNEXPECTED_PAGE`.
- В HTML (`parseInstances`, строка 340) — элементы с `id="serverSelection_ini_<gameId>"` и `target="<ссылка входа>"` (порядок
  атрибутов любой). Из ссылки: хост → код сервера (`ru5`), `gameId` — номер инстанса, `hasPilot` — по раскодированному `req`
  (см. 1.7). Ссылка — секрет-эквивалент, не печатается.

### 1.7 `GET https://<server>.darkorbit.com/GameAPI.php?req=…&sign=…` — переход на другой сервер

- Ссылка — из 1.6 как есть (с `&amp;` → `&`). Параметры (по тестовым образцам): `req` — base64 PHP-сериализованного массива
  `{action, loginCryptId, gameId, locale}`; `sign` — подпись сайта; бывает `lang`.
  - `action = portal.loginByCryptId` — пилот на сервере есть, ссылка входит в него;
  - `action = portal.addInstanceByCryptId` — пилота нет, ссылка **создала бы** нового. Бот такую ссылку не открывает:
    `INVALID_CREDENTIALS` «нет пилота на <server>: создайте в браузере».
- `Referer`: `<origin старого сервера>/indexInternal.es?action=internalStart`.
- Вызов: `AuthClient.switchTo` (строка 377, запрос — 385). Ответ (после переадресаций) не разбирается; успех — появилась
  cookie `dosid` для `https://<server>.darkorbit.com/` (иначе `UNEXPECTED_PAGE`). Дальше 1.4 и 1.5 на новом сервере.

### 1.8 `GET GameAPI.php?action=core.bpid&bpid=<id>` — не используется

Скрипт страниц сайта шлёт его через `XMLHttpRequest`, если в браузере есть `bpid`. Бот не шлёт.

### 1.9 Прочие адреса входа — не используются

- `indexInternal.es?action=externalLogout` — «Выйти». Бот не вызывает; в окне «Сайт аккаунта» (официальный клиент через
  ретранслятор) `orbit.sniffer.SiteGuard` перехватывает этот запрос и отвечает `302 Location: /indexInternal.es?action=internalStart`
  (`sniffer/.../SiteGuard.java:91`), чтобы сессия бота не погибла.
- `indexInternal.es?action=internalStart` — стартовая страница. Бот её не запрашивает, но подставляет как `Referer` почти
  во все запросы (как будто пользователь пришёл с неё).
- `index.es?…&loginError=<код>` и `indexInternal.es?action=maintenance` — бот туда не ходит сам, а распознаёт, когда его
  переадресовали.

---

## 2. Ангар и снаряжение: `flashAPI/inventory.php`

Тот же API, что у Flash-страницы инвентаря (`swf_global/inventory/inventory.swf`, `ConnectionProxy`) и у the reference bot
(`HangarManager`). Класс — `orbit.auth.Hangars` (`auth/src/main/java/orbit/auth/Hangars.java`).

**Общий формат.** Запрос — `action=<имя>` и (кроме `getHangarList`) `params` = **base64 от JSON всего объекта запроса**;
в объекте `params.hi` — ангар (активный или тот, о котором речь). `Referer` — `<origin>/indexInternal.es?action=internalStart`.
Ответ — **base64 JSON** (бот раскодирует MIME-base64; если тело уже начинается с `{`, берёт как есть):

```json
{"isError": 0, "data": {"ret": …, "money": {"uridium": "<число с точками>", "credits": "<…>"}, "map": {"lootIds": ["ship_goliath", …], "types": […]}}}
```

Индексы `L` в ответах — позиции в `data.map.lootIds`. Деньги — строки с точками между тысячами (`"1.234.567.890"`).

**Ошибки (`Hangars.call`, строка 393):** статус ≠ 200 → `IOException`; тело начинается с `<` (HTML-страница вместо ответа —
вход на сайт устарел, бывало после ночи) → `Hangars.Expired`; не раскодировалось → «ответ сайта нечитаем»; `isError` ≠ 0 →
«сайт вернул ошибку» (тело обрезано до 200 знаков, замаскировано). Последний ответ `getHangarList` сохраняется в
`local/debug/hangars-answer.txt` (`dosid` замаскирован).

### 2.1 `GET <origin>/flashAPI/inventory.php?action=getHangarList`

- Вызов: `Hangars.listJson` (строка 110; `list()` — строка 105).
- Кто и когда:
  - `OrbitMain.watchHangar` (`app/.../OrbitMain.java:967`) — раз после входа при старте модуля: корабли аккаунта (окно «Ангар»),
    активный ангар;
  - `OrbitMain.hangarFor` (строка 460) — один раз за сессию, чтобы узнать активный ангар для CPU и лазеров питомца;
  - `OrbitMain.switchHangar` (строка 1371) — перед каждой сменой корабля;
  - `OrbitMain.siteShips` (строка 381) — кнопка окна аккаунта «корабли с сайта», без игры;
  - `LevelWatch.round` (строка 1175) и `LevelWatch.fitOffline` (строка 157) — режим прокачки;
  - `SiteRecon` (разведка, только чтение).
- Ответ `data.ret`: `hangars` (массив **или** объект), `itemInfo`, `shipInfo`, `userInfo`, `filters`; ещё `data.money`, `data.map`.

  | Поле | Что читает бот |
  |---|---|
  | `ret.hangars[].hangarID` | номер ангара |
  | `ret.hangars[].hangar_is_active` | активный ли (true/1) |
  | `ret.hangars[].general.ship.L` | корабль (индекс в `lootIds`) |
  | `ret.hangars[].general.ship.{SM,D,design}` | дизайн `design_…`, если есть (в ответах пока не встречался; `Hangars.lastShape()` пишет имена полей в лог) |
  | `ret.shipInfo[]` `{lootId, owned, fav, price, hangarId, factionBased, eventItem, eventActive, remodel}` | `owned == 1` — корабль есть; `fav` — избранный (`SiteHangars.favourite`) |
  | `ret.itemInfo[]` `{L, name, T, C, EB, levels}` | у `C == "ship"`: `levels[0].slotsets.<lasers\|generators\|extras\|…>.Q` — слоты корабля (`SiteHangars.slotsOf`) |
  | `data.money.credits`, `data.money.uridium` | деньги (`SiteHangars.list`) |

### 2.2 `POST <origin>/flashAPI/inventory.php` `action=getHangar`

- `params` = base64 `{"params":{"hi":<hangarId>}}`.
- Вызовы: `Hangars.hangarJson` (строка 133), `Hangars.items` (226), `Hangars.petItems` (297). Используют: `hangarFor.cpus`
  (CPU маскировки и т. п.), `hangarFor.petLasers` (лазеры питомца, `CloakCare`), советчик прокачки (`LevelWatch.round` строка 1179,
  раскладки), `SiteRecon`.
- Ответ `data.ret`: `items`, `hangars`, `itemInfo`, `shipInfo`, `userInfo`, `filters`.
  - `items[]`: `I` — id предмета, `L` — индекс loot id, `LV` — уровень, `EQH` — ангар, где стоит (`null` — запасной), `EQC` —
    конфиг, `EQT` — `SHIP`…, `Q` — количество (боеприпасы), `CH` — `"Charges: N"`, `properties.durability`. В списке есть и
    предметы, стоящие в других ангарах.
  - `hangars[…].config{"1","2"}.ship.EQ.{lasers,generators,heavy_guns,extras,ship_upgrades}` — id предметов по конфигам;
    `.pet.EQ.{lasers,generators,gears,protocols}` — питомец; `.drones{<droneId>}.EQ.default` — что в дроне.
  - `hangars[…].general.drones` — список дронов (у нового аккаунта пуст).

### 2.3 `POST <origin>/flashAPI/inventory.php` `action=activateShip` — смена корабля

- `params` = base64 `{"params":{"hi":<активный ангар>,"hangarId":<нужный>}}`.
- Вызов: `Hangars.activate` (строка 183) из `OrbitMain.switchHangar` (строка 1397): пауза 3 с → 2.1 → пауза 15 с → 2.3;
  корабль, которого нет на аккаунте, не запрашивается.
- Ответ не проверяется по `isError` через `call`: бот раскодирует тело и требует подстроку `"isError":0`. Иначе:
  - есть `error.message` → `Hangars.Refused` с текстом сайта. `waitSeconds()` ищет «через 15 с / 2 мин / 1 ч» (рус./англ.) —
    бот ждёт столько + 3 с; без числа — 30 с, удваивая до 5 мин; всего не дольше 15 мин (`SWITCH_REFUSED_MAX_MS`).
  - текст со «станци»/«station» — корабль не на станции → `NotDocked`, перевход в игру и повтор (до 2 раз).
  - иначе `IOException` с началом ответа; до 3 попыток через 15 с.
- `Hangars.Expired` (HTML вместо ответа) → один новый вход на сайт (`SessionSource.fresh`) и заново.

### 2.4 `POST <origin>/flashAPI/inventory.php` `action=move` — переложить предметы

- `params` = base64 одного из объектов:
  - в слот корабля/питомца: `{"action":"move","params":{"hi":H},"from":{"configId":C,"target":"inventory","items":["<id>",…]},"to":{"configId":C,"target":"ship|pet","slotset":"<slotset>"}}`
  - обратно: `from` = `{"configId":C,"target":"ship|pet","slotset":"<slotset>","items":[…]}`, `to` = `{"configId":C,"target":"inventory","index":0}`
  - в дрон: `to` = `{"configId":C,"target":"drone","slotset":"default","droneId":"<droneId>"}` (обратно — `from` с `droneId`).
- `slotset`: `extras` (CPU), `lasers`, `generators`, `heavy_guns`, `ship_upgrades`; у питомца — `lasers`, `generators`, `gears`,
  `protocols`. Несколько выделенных предметов — одним вызовом (`items` — массив).
- Успех: `{"isError":0,"data":{"ret":1,"money":{…}}}`; `data.ret` ≠ 1 → `IOException` «сайт не переложил предмет».
- Вызовы: `Hangars.move` (строки 288, 330), `Hangars.moveDrone` (350). Используют: `hangarFor.move` (CPU в `extras`),
  `hangarFor.petLasersOff` (снять лазеры питомца), режим прокачки (`LevelWatch.apply` 355, `moveOut` 275, `collectorGear` 962,
  Nostromo-раскладки). Проверено на живом аккаунте вне игры.

### 2.5 `POST <origin>/flashAPI/inventory.php` `action=setFavourite`

- `params` = base64 `{"params":{"hi":<активный>,"hangarId":<ангар>,"activate":true|false}}`.
- Зачем: игровой «ССД» (`ShipWarpWindowCommand`) предлагает только избранные корабли.
- Вызов: `Hangars.setFavourite` (строка 371) из `LevelWatch.favourite` (строка 941), если `shipInfo[].fav` ещё 0.
- Ошибка: `isError` ≠ 0.

### 2.6 `POST <origin>/flashAPI/inventory.php` `action=sellDrone`

- `params` = base64 `{"action":"sellDrone","params":{"hi":<ангар>},"itemId":"<droneId>","quantity":1}`; предметы из дрона
  возвращаются в инвентарь.
- Вызов: `Hangars.sellDrone` (строка 384) из `LevelWatch.sellFlaxForIris` (строка 1021): все места дронов заняты, есть Flax —
  продать самый слабый, чтобы было место для Iris с аукциона.

### 2.7 Не используется

- `GET indexInternal.es?action=internalDock&subAction=changeHangar&hangarId=<hangarId>&reloadToken=<token>` — смена ангара
  ссылкой в шапке страниц сайта (видно в сохранённых страницах). Бот меняет корабль через 2.3.
- `action=moveDroneDesign` — дизайн дроида из инвентаря на дрона (`Hangars.moveDroneDesign`, с 2026-12-06; из
  `inventory.swf DragComponent`): `{"action":"moveDroneDesign","params":{"hi":<hangarId>},"from":{"configId":1,"target":
  "inventory","items":["<itemId>"]},"to":{"configId":1,"target":"drone","slotset":"design","droneId":"<droneId>"}}`; ответ
  `data.ret.success`, `data.ret.newEffects`. Дизайн у дрона — `general.drones[].DE` (стат-дизайн, лут), `CU` (внешний вид,
  слот `visual`).
- Прочие действия `inventory.swf` (продажа предметов, ремонт, дизайны кораблей и т. п.) не каталогизированы.
- В игровом протоколе тоже есть ангар (`HangarListRequest`, `HangarShipMoveItemsRequest` — у мини-клиента только пушки).

---

## 3. Магазин

Класс — `orbit.auth.Shop` (`auth/src/main/java/orbit/auth/Shop.java`). Игровой клиент сам ничего не покупает
(`AmmunitionBuyRequest` не шлётся), всё — через сайт.

### 3.1 `GET <origin>/indexInternal.es?action=internalDock&tpl=internalDock<Tab>` — вкладка магазина

- `Tab`: `Ships`, `Laser`, `Generator`, `Drones`, `Ammo`, `Booster`, `PetGear`, `PetProtocols`, `ShipModel`, `Customization`,
  `Specials` (вкладки `Extras` нет — сайт отдаёт `Ships`). `Referer`: `…internalStart`.
- Вызовы:
  - `Shop.ammunition()` → `Ammo`, `Shop.boosters()` → `Booster` (строки 80–90) — `OrbitMain.shopFor` (строка 508) для
    `BuyWatch`: проверка раз в 10 с, при нехватке предмета из списка покупки конфига, не чаще раза в 10 мин на предмет;
  - `Shop.byLoot(tab)` (строка 153) — режим прокачки: `LevelWatch.buy` (строка 1044; вкладка по loot id: `ship_` → Ships,
    `equipment_weapon_` → Laser, `equipment_generator_` → Generator, `drone_` → Drones, `equipment_petgear_`/`pet_` → PetGear),
    `LevelWatch.launcherRockets` (строка 584, `Ammo`);
  - `SiteRecon` — все вкладки.
- Ответ: HTML. Бот вырезает JS-литерал после `Shop.Parameters` (сбалансированные скобки) и читает его нестрогим JSON
  (ключи без кавычек, одинарные кавычки, висячие запятые). Берёт `itemData`:

  | Поле товара | Смысл |
  |---|---|
  | ключ `itemData` | id товара для покупки (`itemId`); у кораблей/лазеров/генераторов = loot id, у дронов `"1"` Flax, `"2"` Iris |
  | `category` | категория для покупки (`ship`, `weapon`, `generator`, `drone`, `pet`, `special`…) |
  | `code` | код (`DMG-B01`, `LCB-10`…) |
  | `price` | цена за 1 шт. |
  | `currency` | `virtual` = кредиты, `real` (или `uridium`) = уридий, `null` — за деньги |
  | `maxAmount` | максимум за покупку |
  | `isLevelSetable`, `levelItemShopData.<n>.price`, `maxLevel` | цены по уровням (снаряжение питомца) |
  | `isPaymentItem` | за реальные деньги — пропускается |
  | `imageVars.loot_id` | настоящий loot id (у наборов — предмет внутри); `byLoot` индексирует по нему, `package_*` пропускает |

  Ещё есть (не читаются): `name`, `description` (HTML с характеристиками), `isBuyable`, `requiresShipInActiveHangar`,
  `amountsSelectable`, `dailyLimitMax`/`dailyLimitRemaining`, `isOwned`, `salePrice`, `discountPercent`, `isTechFactoryDrone`.
- Ошибки: статус ≠ 200 → `IOException`; нет `Shop.Parameters` или не разобрался → страница сохраняется в
  `local/shop-last-page.html` (права 600).

### 3.2 `POST <origin>/ajax/shop.php` `action=purchase` — покупка

- Тело (как `resources/js/shop.js processPurchase`): `action=purchase`, `category`, `itemId`, `amount`, `level` (уровень или
  пусто), `selectedName` (имя питомца `Pet` при `category=pet` — без имени сайт отказывает «Имя P.E.T. должно содержать от 1 до
  16 знаков!»; иначе пусто).
- `Referer`: страница вкладки (`Shop.purchase(item, amount, tab[, level])`, строка 223) или страница `Ammo`
  (`Shop.purchase(item, amount)`, строка 233 — путь `BuyWatch`).
- Ответ: JSON. Успех `{"result":"success", …}` с `userShip`, `updatedPrice` (новая цена — так растёт цена следующего дрона),
  `updatedMaxAmount`, `dailyLimitRemaining`, `removeItem`, `removeBuyableDrones`, `removeHangarSlot`, `showEquipOption`,
  `isShipDumpEmpty`. Отказ `{"result":"error","message":"…"}`.
- Что читает бот: ответ обрезается до 300/400 знаков и маскируется; `Shop.refused()` — `result` ≠ `success` (для обрезанного
  ответа — поиск `"result":"success"` в тексте); `Shop.isError()` — `isError` ≠ 0, `error: true` или слово `error` (путь
  `BuyWatch`, отказ → `IOException`). Статус ≠ 200 → `IOException` с текстом ответа (без тегов, до 200 знаков, с
  маской; `Shop.bodyTail`, с 2026-12-06). Формация «Мотылёк» (`drone_formation_f-09-mo`, категория `drone`, вкладка
  `Drones`) 2026-12-06 отвечала 500 всем стартерам, хотя запрос как у страницы (`shop.js processPurchase`) — причина
  не выяснена. С 2026-12-02 так же падает и формация «Икс» за кредиты (sta1), а 2026-12-01 st3 и st4 купили «Мотылька» с
  первой попытки тем же кодом. Поэтому: (1) из нескольких предложений вкладки с одним `loot_id` берётся то, чей ключ равен
  самому товару (`Shop.parseByLoot`; раньше — первое попавшееся); (2) после ответа ≠ 200 в журнал пишутся отправленные поля
  (без секретов), а страница вкладки сохраняется в `local/debug/shop-<вкладка>-<время>.html` (раз в час на вкладку) —
  чтобы сравнить предложение с прежним.
- Особый случай: CPU маскировки `CL04K-XL` не на странице `Ammo` — бот покупает его как товар `equipment_extra_cpu_cl04k-xl`,
  категория `special`, по одному, 15 750 уридия (`OrbitMain.shopFor`, факт из логов чужого бота).
- Перед запросом страница магазина сама проверяет пустой активный ангар (`requiresShipInActiveHangar`), деньги, количество,
  уровень питомца — бот проверяет деньги и цену по плану сам (`LevelWatch.buy`).

### 3.3 `POST ajax/shop.php action=equipItems` — не используется

«Поставить сразу» после покупки: те же поля (`category`, `itemId`, `amount` — сколько куплено, `level`, `selectedName`).

### 3.4 `POST ajax/dock.php command=equipLastShip | dontEquip` — не используется

Вопрос «поставить корабль» после выигрыша корабля на аукционе.

---

## 4. Аукцион

Разбор — `orbit.bot.level.AuctionBoard` (`bot/src/main/java/orbit/bot/level/AuctionBoard.java`), ставки — `orbit.app.AuctionWatch`
(режим прокачки, только конфиги папки «Leveling»). Ставки — кредиты, «купить сразу» — уридий. Минимальная ставка — 10 000.

### 4.1 `GET <origin>/indexInternal.es?action=internalAuction`

- `Referer`: `…internalStart`.
- Вызовы: `AuctionWatch.read` (`app/.../AuctionWatch.java:204`) — поток аукциона: первый раз через 2–3 мин после входа, затем
  спит до ~150–180 с до конца часа (не дольше 30 мин за раз); в «окне» (`window`, строка 78) — каждые 45–60 с, в последние
  120 с — каждые 10–15 с; `LevelWatch.auction` (строка 1131) — план ставок в лог; `SiteRecon`.
- Ответ: HTML, только **часовой** аукцион (около 61 лота). Что читает `AuctionBoard.parse`:
  - строки `tr.auctionItemRow` с `itemKey="item_<hour|day|week>_<n>"`; ячейки `auction_item_name_col` (название),
    `auction_item_type` (раздел), `auction_item_highest` (лидер, `-` — нет), `auction_item_current` (текущая ставка),
    `auction_item_you` (моя ставка), `auction_item_instant` (цена «сразу»); скрытые поля `item_<…>_lootId`,
    `item_<…>_instantBuy` (`1` — можно купить сразу); ещё есть `_descr`, `_bid`, `_buyPrice`. Лот, повторённый в таблице
    «мои ставки», берётся один раз.
  - таймеры `var counterHour|counterDay|counterWeek = {second, minute, hour, day}` → секунды до конца;
  - токен ставки `reloadToken = '<hex>'` (JS); кнопка `id="auction_place_bid" value="…"` (текст на языке страницы).
  - Не читаются: `myBidCount {hour, day, week}`, выбор прошлых аукционов `history_<id>`.
- Числа — с разделителями тысяч (`222.706.666`).

### 4.2 `POST <origin>/ajax/auction.php` `command=getAuctionList`

- Тело (как `js/auction.js`): `command=getAuctionList`, `category` = `hour` | `day` | `week`, `list` = `current` | `mybids` | `history`.
  `Referer`: `…internalAuction`.
- Вызовы: `AuctionWatch.readWithDay` (строка 215; `day`/`current` после каждой страницы 4.1 в «окне»), `AuctionWatch.history`
  (строка 122; `hour`/`history`, один раз перед ставками окна), `LevelWatch.auction` (`day`/`current`), `SiteRecon auction`
  (все 9 сочетаний).
- Ответ: JSON `{"result": "OK", "code": "<html>"}`. Бот читает `code`:
  - `current` / `mybids` — те же строки лотов, что на странице (`mybids` отвечает тем же, что `current`);
  - `history` — 12 последних аукционов категории: `tbody#auction_history_<id>`, в строках `auction_history_name_col` и
    `auction_history_current`; только **проданные** лоты. `AuctionBoard.medians` → медиана цены по названию = потолок ставки.
- Ошибка чтения: без дневного списка (только часовые лоты) / без потолка.

### 4.3 `POST <origin>/indexInternal.es?action=internalAuction&reloadToken=<token>` — ставка

- Тело (форма `placeBid`, `AuctionBoard.bidForm`): `reloadToken` (из 4.1), `auctionType` (`hour`|`day`|`week`), `subAction=bid`,
  `lootId`, `itemId` (= `itemKey` лота, `item_hour_<n>`), `credits` (ставка), `auction_buy_button` (значение кнопки со страницы,
  иначе `BID`). У the reference bot (`AuctionManager`) — то же на `indexInternal.es` с `action=internalAuction` в теле.
- `Referer`: `…internalAuction`.
- Вызов: `AuctionWatch.bid` (строка 141): нет токена — не ставит; ставки в последние 5 с часа не делаются; между ставками
  2–5 с.
- Ответ: HTML новой страницы аукциона (после переадресации). Бот разбирает его как 4.1: новый `reloadToken` для следующей
  ставки, по лоту — `current` и `mine`. Ставка не принята, если лота нет или `mine` < отправленной — страница сохраняется в
  `local/debug/auction-bid-<время>.html`. Текст сайта — из элементов с классом `error|success|message|infobox` (заглушка
  «this text will be replace on ajax call» отбрасывается).
- Не известно: шаг ставки, когда списываются кредиты, возвращаются ли при перебитой ставке.

### 4.4 Не используется

- `GET indexInternal.es?action=internalAuction&subAction=buy&lootId=<lootId>&reloadToken=<token>` — мгновенная покупка за уридий.
- Игровой протокол: `AuctionListRequest{auctionType}`, `AuctionBidRequest{price, type, lootId}`, `AuctionQuickBuyRequest`.

---

## 5. Скайлаб

Классы — `orbit.auth.Skylab` (чтение и транспорт) и `orbit.auth.SkylabUpgrades` (улучшения и роботы).

### 5.1 `GET <origin>/indexInternal.es?action=internalSkylab`

- `Referer`: `…internalStart`.
- Вызовы: `Skylab.read` (`auth/.../Skylab.java:72`) — `OrbitMain.watchSkylab` (строка 1192; через 20–60 с после входа, затем
  каждые 20–25 мин, карточка окна), кнопка «Обновить» (`refreshInfo`, строка 1162), `SkylabCare` через `skylabFor.stock`;
  `Skylab.transport` (строка 127) читает страницу до и после заказа; `SkylabUpgrades.read` (строка 53) — режим прокачки
  (`LevelWatch.skylab`, строка 635); `SkylabDump` сохраняет страницу в `local/skylab-<account>.html`.
- Ответ: HTML. Что читается:

  | Метка в разметке | Смысл | Кто |
  |---|---|---|
  | `Skylab.showModule('<module>')` … `level skylab_font_level[_inactive]">N` | уровень модуля, `_inactive` — выключен | `Skylab` |
  | `id="view_<ore>_stock"` … число | руда на складе | `Skylab` |
  | `id="view_<ore>_maximal"` … `maximal_number` | ёмкость склада | `Skylab` |
  | `progress_timer_transportModule` | транспорт в пути | `Skylab` |
  | `<module>_skylabPendingRobots>N<` | роботы, ждущие установки | `Skylab` |
  | `name="reloadToken" value="…"` | токен формы транспорта | `Skylab.transport` |
  | `"balance":{"uridium":N` (`User.Parameters`) | уридий (для отчёта) | `Skylab.transport` |
  | `module_infobox_<module>_footer` … `level_icon">N` | уровень | `SkylabUpgrades` |
  | `module_infobox_<module>_upgrade_large` … строки `firstRow`/`secondRow`/`thirdRow` (`URI`, `кредитов`/`credits`, `Время`/`Time`, `Прометиум`, `Эндуриум`, `Тербиум`) | цена следующего уровня: обычная и «срочно» (+уридий), время `ч:мм` | `SkylabUpgrades` |
  | `progress_timer_<module>` | идёт улучшение | `SkylabUpgrades` |
  | `<collector>_skylabActiveRobots">N` | активные роботы сборщика (из 12) | `SkylabUpgrades` |
  | `var rid = '<hex>'` | токен ссылок улучшения | `SkylabUpgrades` |

  Модули: `baseModule`, `solarModule`, `storageModule`, `transportModule`, `xenoModule`, `prometiumCollector`,
  `enduriumCollector`, `terbiumCollector`, `prometidRefinery`, `duraniumRefinery`, `promeriumRefinery`, `sepromRefinery`.
- Ошибки: статус ≠ 200 или нет ни модулей, ни руды → `IOException` («не та страница или сайт поменял разметку»).

### 5.2 `POST <origin>/indexInternal.es` `subaction=startTransport` — транспорт в трюм

- Тело (как SkylabSender у the reference bot-плагина): `reloadToken` (из 5.1), `action=internalSkylab`, `subaction=startTransport`,
  `mode` = `normal` | `fast` (быстрый, платный уридием), `construction=TRANSPORT_MODULE`, `count_<ore>` для 8 руд по порядку:
  `prometium`, `endurium`, `terbium`, `prometid`, `duranium`, `xenomit`, `promerium`, `seprom` (0 — не везти).
- `Referer`: `…internalSkylab`.
- Вызов: `Skylab.transport` (строка 127) из `SkylabCare` (`modules.skylab`, раз в `everyMinutes` и по нужде обогащения,
  не чаще раза в 2 мин). Порядок: GET 5.1 → нет токена или транспорт уже в пути → `IOException` → пауза 2–5 с → POST →
  GET 5.1 ещё раз.
- Ответ сам не разбирается (как и у the reference bot). Принят, если после заказа транспорт «в пути» **или** руда ушла со склада
  (быстрый приходит сразу и «в пути» не бывает). Иначе `Skylab.Refused` с текстом из блоков `error|failure|warning|alert|message|notice`.
  Статус ≥ 400 → `IOException`. Ответы принятых заказов (без токенов) — `local/debug/skylab-sent-*.html`, последние 30.

### 5.3 `GET <origin>/indexInternal.es?action=internalSkylab&subaction=upgrade|instantUpgrade&construction=<module>&reloadToken=<rid>`

- Ссылка страницы: `upgrade` — обычно (кредиты + руда), `instantUpgrade` — срочно (+уридий, на сайте с подтверждением).
  Токен — `var rid` из 5.1.
- Вызов: `SkylabUpgrades.upgrade` (строка 66) из `LevelWatch.skylab` (одно улучшение за обход советчика, раз в ~30 мин).
- Ответ: HTML страницы Скайлаба, разбирается как 5.1; началось, если модуль в `running` или его уровень вырос. Статус ≠ 200 → `IOException`.

### 5.4 `POST <origin>/ajax/skylab.php` `command=buySkylabRobot`

- Тело: `command=buySkylabRobot`, `type=1` (250 кредитов; `type=2` — 50 уридия, не используется), `construction=<collector>`
  (`prometiumCollector` | `enduriumCollector` | `terbiumCollector`). `Referer`: `…internalSkylab`.
- Вызов: `SkylabUpgrades.buyRobot` (строка 77) из `LevelWatch.skylab`: до 12 роботов на сборщик, пауза 2 с между покупками.
- Ответ: JSON с `result: OK` при успехе (бот ищет подстроку `"OK"`; точная форма не записана), обрезан до 300 знаков.

### 5.5 Не используется

Ссылки страницы с тем же `reloadToken`: `subaction=setActive` / `setInactive&construction=<module>` (включить/выключить модуль),
`subaction=instantFinishUpgrade` (закончить за уридий, `js/skylab.js`), `subaction=abortUpgrade` (отменить).

---

## 6. Календарь входа

### 6.1 `GET <origin>/flashAPI/dailyLogin.php?doBook=1`

- Отмечает сегодняшний день календаря входа (как the reference bot сразу после входа; плагин the reference plugin у the reference bot — раз в 24 ч).
  `Referer`: `…internalStart`.
- Вызов: `DailyLogin.claim` (`auth/.../DailyLogin.java:69`) из `OrbitMain.watchCalendar` (строка 1030): первый раз через
  30–90 с после входа, потом проверка раз в 10 мин, наступил ли новый серверный день (Europe/Berlin); после неудачи — через
  30 мин. Отмеченный день — в `local/calendar.properties`. Выключается в настройках аккаунта.
- Ответ: JSON (тело сжимается до 200 знаков и маскируется):
  - `{"success":true}` — отмечено сейчас (`booked()`);
  - `{"isError":1,"error":{"message":"Already booked today"}}` — уже отмечено раньше (клиентом или вручную) (`already()`);
  - иначе — предупреждение с кодом и текстом, повтор через 30 мин.

---

## 7. Пилот и прочие страницы

### 7.1 `GET <origin>/indexInternal.es?action=internalPilotSheet`

- Вызов: `PilotName.change` (`auth/.../PilotName.java:57`, запрос — 63). `Referer`: `…internalStart`.
- Проверка: статус 200 и на странице есть `changeUsername`, иначе `IOException`.

### 7.2 `POST <origin>/indexInternal.es` `subAction=changeUsername`

- Тело: `action=internalPilotSheet`, `subAction=changeUsername`, `userName=<новое имя>` (до 20 знаков, без пробелов по краям —
  проверяется до запроса). `Referer`: страница 7.1. Перед отправкой пауза 2–5 с.
- Вызовы: окно «Ещё ▾ → Имя в игре…» (`OrbitMain`, строка 783, `feed.setRenamer`) и `orbit.app.RenamePilot <аккаунт> <имя> […]`.
- Ответ: JSON `{"status": "OK" | …, "message": "<html>"}`; `ok` = `status` равен `OK` без учёта регистра, `message` без тегов.
  Не JSON или нет `status` → `IOException`. Сайт отказывает, если имя занято или не прошло ~48 ч.

### 7.3 Другие страницы сайта — не используются

Встречаются в ссылках сохранённых страниц (`local/recon/`): `indexInternal.es?action=internalStart` (стартовая; только как
`Referer`), `internalGalaxyGates`, `internalHallofFame`, `internalHistory`, `internalMessaging`, `internalNewClan`,
`internalNewClanDetails`, `internalCaptain`, `internalEvoucher`, `internalPayment`, `internalPaymentProxy`,
`flashAPI/openPayment.php?section=uridium`, `action=core`. Вкладки `internalDock` перечислены в 3.1.

---

## 8. Официальный клиент с сессией бота

### 8.1 `HandPlay.launch` (`app/src/main/java/orbit/app/HandPlay.java:243`)

Бот сам эти страницы не запрашивает: он запускает официальный клиент с аргументами `--url=<origin>/indexInternal.es?action=<action>`
и `--dosid=<dosid>`, профилем `local/client-profile-<account>` / `local/client-site-<account>` и прокси
`socks5://127.0.0.1:<порт ретранслятора>`; игровые хосты `*.prod.darkorbit.com` отображаются на loopback.

- «Играть руками» / «Смотреть» — `action=internalMapRevolution` (страница игры).
- «Сайт аккаунта» (`HandPlay.site`, строка 375) — `action=internalStart`; выход с сайта блокирует `SiteGuard` (1.9).

---

## 9. CDN игры

### 9.1 `GET https://darkorbit-22.bpsecure.com/spacemap/graphics/minimaps/minimap-<mapId>-700.jpg`

- Вызов: `MinimapBackgrounds.load` (`app/.../gui/MinimapBackgrounds.java:73`), один раз на карту; файл кешируется в
  `local/minimaps/<mapId>.jpg`. Через прокси первого аккаунта с прокси (`useProxy`), иначе напрямую. `java.net.http.HttpClient`,
  таймауты 10/20 с, переадресации следуются.
- Ответ: JPEG 700×436. Не 200 или `Content-Type` не `image/*` — картинки нет. Номер картинки может отличаться от карты
  (`MapCatalog.minimapPicture`: у карт сопровождения — картинка 430, 431 отдаёт 404).

### 9.2 `GET …/spacemap/xml/resources.xml` и `…/spacemap/<location>maps-config.xml?__cv=<hash>`

- Скрипт `scripts/update-maps.sh` → `tools/update_maps.py` (User-Agent `BigPointClient/1.6.9`; CDN шлёт gzip и без запроса).
  Из `resources.xml` — `<location id path>` и `<file id="maps-config" location name type hash>`; затем сам конфиг карт
  (`scaleFactor`, `<reference selector children>`) → `reference/maps/maps.json`.

### 9.3 `GET …/spacemap/templates/<lang>/resource_items.xml`

- `tools/update_item_names.py` (`scripts/update-item-names.sh`), `tools/craft_doc.py` (`scripts/update-craft-doc.sh`);
  User-Agent `Mozilla/5.0`. Тексты `items_<lootId>_fullname` и краткие эффекты.

### 9.4 `GET …/spacemap/templates/<lang>/resource_quest.xml`

- `tools/update_quest_titles.py` (`scripts/update-quest-titles.sh`) — названия квестов (сервер их не присылает).

### 9.5 `GET …/spacemap/{main,preloader,loadingscreen}.swf?__cv=<unix time>`

- `tools/update_protocol.py` (`scripts/update-protocol.sh`), заголовки `User-Agent: Mozilla/5.0`, `Cache-Control: no-cache`;
  `__cv` обходит старую копию в кеше CDN после патча. Дата `Last-Modified` у `main.swf` — дата клиента. Проверка: файл
  начинается с сигнатуры SWF.

---

## 10. Загрузка клиента и инструментов (GitHub)

### 10.1–10.2 `GET https://github.com/kaiserdj/Darkorbit-client/releases/download/v<VERSION>/…`

- `ClientSetup.install` (`app/src/main/java/orbit/app/ClientSetup.java:168`), версия `2.8.0`; `HttpClient` со следованием
  переадресациям (GitHub → хранилище файлов).
- Сначала лента системы — `latest.yml` (Windows), `latest-linux.yml` (Linux); из неё sha512 нужного файла (`checksum`). Для
  macOS лента устарела — сумма зашита в код (`Os.MAC.pinned`), лента не запрашивается.
- Затем сам файл: `DarkOrbit-Client-Setup-<v>.exe`, `DarkOrbit-Client-<v>.AppImage`, `DarkOrbit-Client-<v>-mac.zip` (~125 МБ,
  таймаут 20 мин) → проверка sha512 → установка.

### 10.3 `git clone https://github.com/ProjectOpenOrbit/darkorbit-netcode-parser.git`

- `tools/update_protocol.py` — парсер протокола из декомпилированного клиента.

---

## 11. Проверка прокси и внешний IP

`orbit.auth.proxy.ProxyRoute` (`auth/src/main/java/orbit/auth/proxy/ProxyRoute.java`). `verify()` (строка 111) — перед каждым входом;
без рабочего прокси вход не делается вовсе (никогда не напрямую). `check()` (строка 154) — ещё кнопка проверки в окнах
аккаунтов (`ManagerWindow`, `AccountDialog`) и проверка прокси из командной строки (`OrbitMain`).

### 11.1 TLS-рукопожатие с `www.darkorbit.com:443`

Не HTTP-запрос: через прокси (`ProxyConnector`, имя разрешает прокси) открывается туннель, и `tlsHandshake` (строка 212)
проводит TLS с проверкой сертификата и имени хоста. Таймаут 15 с. Открытый туннель без ответа сайта — «прокси фальшивый или
перегружен». Без прокси шаг пропускается.

### 11.2 `GET https://ipinfo.io/json`

- `lookupGeo` (строка 182), через тот же прокси (`HttpClient` с `selector()`), `Accept: application/json`, таймауты 10 с.
  Также без прокси — чтобы показать, с какого IP работает аккаунт.
- Ответ: JSON `{"ip": "<ip>", "country": "<CC>", …}`; бот берёт `ip` (проверка формы адреса) и `country` (две заглавные буквы).

### 11.3 `GET https://api.ipify.org`

- `lookupIp` (строка 221) — запасной, если 11.2 не ответил. Ответ: адрес простым текстом.

---

## 12. Что не удалось установить

- Точные имена параметров одноразового токена в `action` формы входа (бот берёт URL целиком) и полный список flashvars.
- Смысл `sign` в ссылках `GameAPI.php` и как он строится.
- Полный перечень действий `flashAPI/inventory.php`; точная форма ответа `activateShip` при успехе (бот проверяет лишь `"isError":0`).
- Формат ответа на заказ транспорта Скайлаба (бот его не разбирает) и точный JSON `buySkylabRobot`.
- Аукцион: шаг ставки, когда списываются кредиты и возвращаются ли при перебитой ставке; бывает ли капча.
- Числовые ограничения частоты запросов сайта, кроме перечисленных наблюдений.
