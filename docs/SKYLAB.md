# Skylab and enrichment

## What the window shows
- The "Skylab" card: the page `indexInternal.es?action=internalSkylab` once every 20-25 min (the first time 20-60 s
  after login): transport, modules (levels, switched off ones), the storage by ore with its capacity. Parsing: `auth/Skylab.parse`
  (the markup was checked on a live page on 2026-11-15; the helper `SkylabDump <account>` saves the page to `local/`).
- The "Enrichment" card: the lab's reply `LabUpdateItemCommand` (lasers 0, rockets 1, engines 2, shields 3: ore and
  remainder). The client sends `LabUpdateRequest` at login; the bot sends it again every 5 min. The "Refresh" button in the header does both at once.

## Enrichment from the cargo (`modules.enrich`, bot `Enricher`)
- Units of the remainder are as in the game's lab: lasers are shots, rockets are pieces, engines and shields are minutes (the game's window
  on 2026-11-15 matched our numbers). Thresholds and "enrich up to" are per item, in its own units.
- `LabUpdateItemRequest{item, ore, count}` works like the lab's button; 1 ore = 10 enrichment units (records
  2026-11-11/12: 1 000 seprom -> +10 000, 7 000 promerium -> +70 000); the reply is immediate: the new remainder and the cargo's ore.
- An item below the threshold `below` (in the card's units) gets `load` ore (but not more than is in the cargo above
  `keepInCargo`); an enrichment in progress is topped up with its own ore (we do not mix). One request at a time, then we wait for the reply;
  at most `maxPerHour` per hour.
- No ore in the cargo: it is passed to the Skylab ("what is missing").

## Skylab -> cargo (`modules.skylab`, bot `SkylabCare`, site `auth/Skylab.transport`)
- As a common transport-sender plugin does: POST `indexInternal.es` with the form's `reloadToken`, `subaction=startTransport`,
  `mode=normal|fast`, `construction=TRANSPORT_MODULE`, `count_<ore>` for 8 ores. After sending, the page is read
  again: the order is accepted if the transport is "on the way" **or the ore left the storage** (a fast one arrives at once and is never "on the
  way": on 2026-11-16 the bot mistook it for a refusal), otherwise an error goes to the journal.
- Once per `everyMinutes` and (with `forEnrich`) at once when the enrichment lacks ore (at most once per 2 min); while a transport
  is on the way we wait; not more than the free place in the cargo and the storage above `keepOnSkylab`.
- Fast (`fast`) was checked on 2026-11-16: 2 997 Promerium arrived at once. The price is not recorded (see `LootLog`).

## Not done (later)
- Upgrading modules and robots, switching the seprom refinery on/off, ore for quests,
  refining in the lab (`LabRefinementRequest`: 20 prometid <- 400 prometium + 200 endurium).

## Switching to the Skylab ship (`ServiceVisit`, `modules.enrich.visit`)
- The ship is in the account settings ("Skylab and enrichment" -> "Ship", `accounts.json` `serviceShipId`), for example a Citadel.
- When: an enabled item is below `visitBelow` and its ore in the cargo is less than `load`; the module is calm (`freeFor` 10 min, not
  busy, not in gates, nobody hits it); not more often than `visitEveryHours`.
- How: a hangar change by the same path as palladium's (`hangarRequest` -> leave at a portal/base -> site -> enter; the visit state
  is carried over by `carryOver`). On the ship: the lab's reply; if the enrichment there is different (another ore or a larger remainder), it is
  "each ship has its own", and visits are off until a restart; otherwise an order from the Skylab of what is missing up to `fillTo` (fast:
  `visitFast`), waiting for the ore in the cargo (`visitWaitMinutes`), enriching each item up to `fillTo`, and back to the
  previous hangar. Any error also returns, with a journal entry. While a visit is on, the ordinary enrichment and
  "Skylab -> cargo" stay silent.
- Several trips per visit (2026-11-16): an order is as much as fits into the cargo; the ore arrived and went into the lab, but
  `fillTo` is still not reached: a new order ("again from the Skylab", "trip N"). The end: the items reached the level, no ore
  in the storage or no place in the cargo, or 10 trips (`MAX_TRIPS`). The `visitWaitMinutes` wait counts from the last order.
- A fast transport arrives before the site's page is read again: ore that went into the lab while the order is still
  being placed also counts as arrived (on 2026-11-16 a visit otherwise waited 15 min for ore already spent).
- Journal: "trip N: from the Skylab to the cargo ..." for every order and one line when returning: "total for the visit: trips 2,
  promerium 14 056; lasers 49 440 -> 190 000".
- Stopped in the middle of a visit: where to return is in `local/<server>/service-return.json` (by the Skylab ship's
  hangar). The next start on the Skylab ship with enrichment and switching on completes the visit there
  ("entered on the Skylab ship after an interrupted visit: finishing the visit"), then back to the own ship; nothing to
  enrich: back at once (2026-11-18: it used to leave at once, and the next visit waited 3 h, the lasers fell to 0).
  Enrichment or switching off: back to the own ship at once. No record (the file lost, the account moved to another computer,
  since 2026-12-10): the account settings say where its own ship is — the start ship ("Run on"), else the two-ship palladium's
  collect ship — and the login on the Skylab ship is finished the same way, then back to that ship (`ServiceVisit.ownShip`).
  Neither set: the ship was chosen as the working one on purpose, it is not touched.
- How much to order (2026-11-18: an order by the previous ship's ore, the site did not accept it): after entering the ship
  for the Skylab, the cargo counts only by the ore list that came after entering (`Inventory.oresSinceLogin`; before it
  `cargoFree` is the game's number), and the bot waits up to 15 s for it ("waiting for the cargo data"). An order is at most the hangar's capacity minus what is occupied:
  each hangar's capacity is remembered in `local/<server>/hangar-holds.json`. If the site does not accept the transport: up to four more
  attempts of **the same** volume and the same transport (pauses below; earlier, two after 25 s) (2026-11-19: refusals came on orders 1-4 s after
  the previous delivery, half did not help; the bot does not switch to the ordinary transport instead of the fast one, as chosen),
  a 15 s pause between trips; the page of the site's reply to a refusal is in `local/debug/skylab-refused-*.html`
  (tokens cut out; the site loads the reason by a separate ajax request, the order's reply has only a placeholder).
- A visit that ended on a site refusal (three attempts "not accepted"): the next one in 30 min, not after `visitEveryHours`
  (2026-12-01, approved): on the evening of 2026-11-30 the site rejected the second fast trip (at 18:46 and the first),
  the lasers stood at 80 000 of 190 000, ran out in 1.5 h and waited another 1.5 h for the next visit. The site does not give a reason:
  the order's reply has only the popup placeholder, the storage (62 000 Promerium) and uridium are fine, the transport is free.
- A pause before an order and patient retries (2026-12-02): an order went out 0 ms after the page was read, retries twice after 25 s. By the logs of one account for 01-02.12, of 36 orders 23 were refused; a visit whose first order
  was refused was refused whole (so: the first visit after each program start), while the next one 30 min later went through;
  a retry after a minute once went through after two refusals. Now there are 2-5 s between reading the page and the order, like a human
  (`Skylab.thinkPause`, for `ServiceVisit` and `SkylabCare`), and a refusal means up to 5 attempts with a growing pause of 60, 120, 180, 240 s
  (`ServiceVisit.REFUSED_WAIT_MS`, `TRANSPORT_TRIES`), up to ~10 min on the Skylab ship instead of two switches and 30 min.
  Journal: "site did not accept the transport: next visit in 30 min". A visit without a refusal waits its hours, as before.
- Every transport order is a line "Skylab: order accepted / NOT accepted: ..." (2026-12-01, approved: the site
  refuses silently, so the difference between accepted and refused orders has to be found): volume and kind, page read / before sending / sending
  in ms, seconds since the previous order (by the site, since the program start), the reply (HTTP and the page after redirects),
  the transport on the way before -> after, the storage by ore before -> after, uridium before -> after (`User.Parameters` of the page). The site's reply
  to an accepted order is in `local/debug/skylab-sent-*.html` (the last 30), to a refusal as before in `skylab-refused-*.html`;
  the form's token is cut out in both.
- A transport cannot be ordered through the game "like the client": the Skylab button in the Flash client opens the same site page
  (`JavascriptProxy.referToURL("internalSkylab")`); `SkylabActionRequest` / `SkylabUnifiedReceiptCommand` exist in the protocol
  but the client does not send them (apparently for Unity), so the bot does not send them either. The common transport-sender plugin sends only the
  ordinary transport by the same form every 20 min; another bot's "Fast transport" uses the same site form.
- Ore moves with the pilot when the ship changes: a game reward put into an overflowing cargo (18.11:
  +20 000 seprom) lies on the Skylab ship too ("free in the cargo by the game -12 003"); then there is nowhere to carry, and the visit goes
  back at once until the cargo is freed.
- No ship chosen while the config has switching: once "ship not chosen" in the journal, no switches. The ship for the
  Skylab is in `accounts.json`, configs do not carry it. The choice is picked up on the fly.

## Checked live (2026-11-15)
- Ordinary transport of 100 Seprom: the site accepted, ~12 min, credits and uridium were not charged; the ore arrived in the cargo of the **current**
  ship; the bot enriched the shields at once (`shields <- Seprom 100 (was 0)`).
- A second order 2 s before the ore arrived was rejected by the site ("transport not on the way"); now the shortage must hold for a minute.

## Checked live (2026-11-16, Citadel Elite)
- Lasers 40 220 < 50 000, no Promerium in the cargo -> switch to the Citadel, a fast order, back to Solace, lasers
  <- 2 997 Promerium (+29 970 shots).
- 2 997 of 14 000 were brought not because of the storage but because of the cargo: 8 000 (the Citadel without premium also has 8 000), with 5 000
  Seprom and 3 palladium in it. Seprom is not sold; it was removed by hand. The journal now says "in the cargo room for X of the
  needed Y" and separately "in the Skylab storage X of the needed Y".
- Ore in the cargo seems to be shared by the account's ships: Seprom took room on the Citadel too, and the Promerium ordered there
  ended up on Solace. The enrichment of Solace and the Citadel is one (the "each ship has its own" check did not fire). Seen once.

## To check later: CUBIKON (`local/configs/CUBIKON.json`, copies `*.before-enrich-*.bak`)
- Lasers: Promerium, less than 20 000 shots, 10 000 ore at a time (+100 000 shots); no switching.
- Skylab -> cargo: only for enrichment ("at once when lacking"), **a fast transport for uridium**.
- To check: the price and time of the fast one (`LootLog` will show the uridium charge), that Promerium is not sold (it is in CUBIKON's
  sell list: the bot now does not sell the ore of an enabled enrichment itself), that the lasers get enriched.

## Cases and how they are covered
| Case | What the bot does |
|---|---|
| Not enough uridium for a fast one (or the site refused for another reason) | after sending, the page shows no transport and the ore did not leave the storage -> "cannot send ... (fast: is there enough uridium?)", once in the journal; the next attempt after "check every" min |
| "How much to carry" is more than the free room | the warning "in the cargo free X of the needed Y: carrying X" and it carries what fits; no room at all: "no room in the cargo: waiting" (once) |
| Fast (paid) and not everything fits | carries only if free >= `fastMinFreePercent` % of the cargo (default 50); otherwise waits with one journal entry, so as not to pay for small trips. What fits in full is carried at once |
| After an incomplete trip | a second order only if the item is still below the threshold (6 000 ore = +60 000 shots is usually above it already) |
| The Skylab storage has less than needed | the warning "in the storage X of the needed Y: carrying what there is"; none at all: "nothing to carry" (once) |
| A transport is already on the way | waits, does not send a new one |
| The ore arrived while deciding | the shortage must hold for >= 1 min, otherwise no order goes out |
| The enrichment's ore is in the sell list | not sold while the enrichment is on |
| The cargo has less than "put by" | puts what there is (above "keep in cargo") |
| An item is enriched with another ore | tops up with the same, does not mix; orders it from the Skylab |
| The lab did not reply | the next request not earlier than the reply or 10 s; data older than 6 min: asks again |
| Too often | not more than "per hour" enrichments |
| Site/session unavailable | an error in the journal, a retry later; the game does not stop |
| Switching: the service ship has another enrichment | return, no switches until a restart |
| Switching: ore did not arrive / the visit dragged on / an error | return to the own ship with the reason in the journal |
| Switching: the site did not accept the transport three times | return; the next visit in 30 min (if ore is still lacking), not after "not more often" |
| The ship is killed / not in the game | the enrichment waits for the login |

Not covered (unknown): the price of the fast transport; whether the ore arrives on the previous ship if the ship was changed while an
ordinary transport is on the way (palladium changes ships by itself).
