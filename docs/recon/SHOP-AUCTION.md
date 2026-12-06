# Shop, auction, hangar of a new account: facts (2026-11-16)

Read-only recon: a new account (level 1, company MMO) logged in to the website and saved the pages.
Nothing was bought or changed. The pages are local and do not go to git.

## Start of a new account

- Ship **Liberator**: 4 lasers, 6 generators, 2 extras, 1 heavy weapon, 3 upgrade modules, sells for 32 000 credits.
- Both configs hold: 1 × LF-1, 2 × G3N-7900, REP-2, JP-01 (10 charges). In stock: LCB-10 with 5 000 charges, R-310 with 20 rockets.
- One hangar. Uridium and credits are 0. Skylab: the base, solar and storage modules and three collectors are level 1;
  the xeno module and the refiners are 0. Storage: prometium, endurium, terbium 200 each.

## Pages

- Shop: `indexInternal.es?action=internalDock&tpl=internalDock<Tab>`, tabs `Ships`, `Laser`, `Generator`, `Drones`,
  `Ammo`, `Booster`, `PetGear`, `PetProtocols`, `ShipModel`, `Customization`, `Specials`. The goods are the object `Shop.Parameters.itemData`
  (as in `orbit.auth.Shop`): `price`, `currency` (`virtual` = credits, `real` = uridium), `maxAmount`, `isBuyable`,
  `requiresShipInActiveHangar`; the ship's stats are in the HTML of the `description` field ("Speed | 340 | Cargo | 700 | Lasers | 7 …").
- Hangars: `flashAPI/inventory.php?action=getHangarList` → besides the hangars, `itemInfo` (the ship's slots: `slotsets.lasers.Q` etc.)
  and `shipInfo` (all ships of the game: `owned`, `price.uridium/credits`, `hangarId`). `getHangar` returns the items and what sits where
  (`docs/recon/ASSEMBLY.md`).
- Auction: `indexInternal.es?action=internalAuction`. A bid (as common auction tools do it): POST `indexInternal.es` with
  `action=internalAuction`, `reloadToken`, `auctionType`, `subAction=bid`, `lootId`, `itemId`, `credits`,
  `auction_buy_button=BID`. Rows are parsed by a template (`itemKey="item_<hour|day|week>_<id>"`, name, type,
  leader, current bid, my bid, `buyPrice`, `lootId`). The page holds the hourly auction (61 lots), a choice of past auctions
  and the tabs "every hour / daily / weekly". With other tools the auction page is sometimes behind a captcha.
- The game protocol has an auction too: `AuctionListRequest{auctionType}`, `AuctionBidRequest{price, type, lootId}`,
  `AuctionQuickBuyRequest`; how the client uses them is not recorded.

## Shop prices

In credits:

| What | Price |
|---|---|
| Laser LF-1 / MP-1 | 10 000 / 40 000 |
| Spectral Scalpel I / II | 50 000 / 300 000 |
| Engine G3N-1010 / 2010 / 3210 / 3310 / 6900 | 2 000 / 4 000 / 8 000 / 16 000 / 50 000 |
| Shield SG3N-A01 / A02 / A03 | 8 000 / 16 000 / 128 000 |
| Synthesizing shield I / II | 256 000 / 2 560 000 |
| Rocket launcher Hellstorm-1 | 500 000 |
| Drone Flax | 100 000 (the price of the next one: does it grow, to be checked) |
| Formation "X" | 300 000 |
| Formations "Turtle", "Arrow" | 1 000 000 each |
| Formation "Wave" | 4 950 000 |
| Ships: Piranha / Nostromo / Bigboy / Bigboy Solemn | 100 000 / 195 000 / 285 000 / 500 000 |

In uridium:

| What | Price |
|---|---|
| Engine G3N-7900 | 2 000 |
| Shield SG3N-B02 | 10 000 |
| Laser LF-2 / LF-3 | 5 000 / 10 000 |
| Drone Iris | 15 000 |
| Rocket launcher Hellstorm-2 | 15 000 |
| P.E.T. 10 | 50 000 |
| Pet gears: resource collection, resource locator, repair | 2 500 each |
| Enemy locator, trade gear | 6 000 each |
| Auto-collect, "Kamikaze" | 7 500 each |
| "Sacrificial Flame" / HEAT release | 9 000 / 10 000 |
| Combo gears: repair, protection | 20 000 each |
| Formations "Star", "Double Arrow", "Chevron" | 75 000 each |
| Formations "Pincers", "Diamond", "Moth", "Heart", "Crab", "Barricade" | 100 000 each |
| 3D formations "Dome", "Drill", "Ring", "Veteran", "Wheel" | 150 000 each |
| Ships: Leonov / Vengeance / Spearhead / Goliath / Aegis, Citadel / Yamato, Defcom | 15 000 / 30 000 / 45 000 / 50 000 / 80 000 / 120 000 |

## Ships (from the shop descriptions)

Hull strength is as this server's shop states it: every ship has 100 000 more than the usual values (Phoenix 104 000 instead of
4 000, Goliath 356 000 instead of 256 000). Where the addition comes from is to be checked in the game on an account's ship.

| Ship | Price | Speed | Cargo | Lasers | Generators | Hull | Extras |
|---|---|---|---|---|---|---|---|
| Phoenix | 0 | 320 | 100 | 1 | 1 | 104 000 | 1 |
| Liberator (starting) | — | — | — | 4 | 6 | — | 2 |
| Piranha | 100 000 cr | 360 | 600 | 6 | 8 | 164 000 | 2 |
| Nostromo | 195 000 cr | 340 | 700 | 7 | 10 | 220 000 | 3 |
| Bigboy | 285 000 cr | 260 | 800 | 8 | 15 | 260 000 | 3 |
| Leonov | 15 000 uri | 360 | 500 | 6 | 6 | 164 000 | 1 |
| Vengeance | 30 000 uri | 380 | 1 000 | 10 | 10 | 280 000 | 2 |
| Goliath | 50 000 uri | 300 | 1 500 | 15 | 15 | 356 000 | 3 |
| Aegis | 80 000 uri | 300 | 2 000 | 10 | 15 | 375 000 | 3 |
| Citadel | 80 000 uri | 240 | 4 000 | 7 | 20 | 650 000 | 5 |

Leonov is stronger on its home maps (the shop's hint: "home maps 1-1 to 1-4" for MMO). Goliath designs (Veteran, Exalted…)
cost 100 000–150 000 uri, Elite and the like 200 000–250 000.

## Hourly auction (snapshot 2026-11-16 ~19:45)

Bids are in credits; "buy" is an instant purchase for uridium (= the shop price). Many lots have **no bids at all** (0): they can be
taken for credits. Lots: ships Leonov, Vengeance, Goliath and the Goliath/Vengeance designs; Iris; G3N-7900; SG3N-B02; LF-3
(bid 12.5 million credits); Hellstorm-2; processors (camouflage, JP-02, ISH-01, auto-buy, compartment expanders…); REP-3, REP-4;
boosters (damage: 704 million credits, honor: 200 million credits, the others cheap); ammunition and rockets; log discs; xenomit; Goliath designs.

Not known: the minimum bid and step, when credits are charged (at once or at the end), what the daily and weekly auctions hold.

## Recon 2026-11-25 (a new account, `scripts/site-recon.sh`, read-only)

The full list of goods and lots is `docs/ITEMS.md` (generated by `scripts/update-items-doc.sh`), all items of the game are in `docs/items/`.

### The new account

- Liberator, in both configs: laser LF-1, engines G3N-7900 × 2, extras REP-2 and JP-01 (10 charges). In stock LCB-10 5 000,
  R-310 20. Credits and uridium are 0 (`getHangar` → `data.money`).
- Drones are not in the configs but in `data.ret.hangars{…}.general.drones` (a list; empty for a new account). The drones' equipment by config:
  when the first drone appears, the advisor writes its fields to the leveling log.
- Items `getHangar.items[]`: `I`, `L`, `LV` (level), `EQH` (hangar), `EQC` (config), `EQT` (`SHIP`); ammunition has `Q`, the amount.

### Shop

- Tabs `internalDock<Tab>`: Ships 48, Laser 19 (9 lasers and 10 sets), Generator 12, Drones 20 (Flax, Iris, formations),
  Ammo 40, Booster 21, PetGear 12, PetProtocols 12, ShipModel 50, Customization 56, Specials 166. There is no tab `Extras` (the site returns Ships).
- A product: `category`, `code`, `name`, `description`, `price`, `currency` (`virtual` credits / `real` uridium / `null` for goods bought for
  real money, `isPaymentItem`), `maxAmount`, `amountsSelectable`, `dailyLimitMax`/`dailyLimitRemaining`, `isOwned`, `salePrice`,
  `discountPercent`; sets have `imageVars.loot_id`, the item inside.
- Lasers for credits: LF-1, MP-1, "Spectral Scalpel I" (50 000 cr, 130 damage to NPCs), "Spectral Scalpel II" (300 000 cr,
  165 to NPCs, 90 to players). For uridium: LF-2, LF-3 (10 000, up to 175), scattering laser I.
- Drones: Flax 100 000 cr (one slot), Iris 15 000 uri (two slots), one per purchase.

### Auction

- The page `indexInternal.es?action=internalAuction` carries only the hourly auction: 61 lots, rows `tr.auctionItemRow` with `itemKey`
  `item_hour_<n>`, columns: name, section, leader (`-` none), current bid, my bid, "buy now" (uridium); hidden fields
  `item_hour_<n>_{descr,bid,buyPrice,lootId,instantBuy}`.
- The remaining time is in the page's script: `counterHour`, `counterDay`, `counterWeek` `{second, minute, hour, day}`; my bids are
  `myBidCount {hour, day, week}`.
- The daily and weekly auctions, "my bids" and the chronicle come by a separate request (`js/auction.js`): `POST ajax/auction.php`,
  `command=getAuctionList`, `category=hour|day|week`, `list=current|mybids|history` → JSON `{code: <html>}`. The chronicle is by
  `history_<id>` in the drop-down list.
- A bid is the form `placeBid`: `POST indexInternal.es?action=internalAuction&reloadToken=…` with `reloadToken`, `auctionType`, `subAction=bid`,
  `lootId`, `itemId` (= `itemKey`), `credits`, `auction_buy_button`. An instant purchase is `GET …&subAction=buy&lootId=…&reloadToken=…`
  (uridium). After a ship is won the page may ask "equip the ship" (`ajax/dock.php command=equipLastShip`/`dontEquip`),
  for an item `ajax/shop.php action=equipItems`.
- Snapshot at 15:15 (44 min before the end of the hour): no bids on Goliath, Vengeance, Leonov, the Goliath/Vengeance designs, Iris, LF-3, G3N-7900,
  SG3N-B02, REP-3/4, all processors except CL04K-XL (10 000). Bids: log disc 160 000, damage boosters 222.7 million, hull boosters 162.7 million.
- Still not known: the minimum and step of a bid, when credits are charged and whether they return when a bid is outbid, what the
  page shows right after the hour ends, whether a captcha occurs (with other tools it does).

### Auction chronicle (snapshot 2026-11-25 16:25, `scripts/site-recon.sh <account> auction`)

- `getAuctionList list=history` returns the 12 latest auctions of its category at once (`tbody#auction_history_<id>`, the time is by
  `history_<id>` on the page): hourly 03:00–14:00 (server time, an hour earlier than local time at the recon site), daily 15.11–24.11, weekly
  04.10–16.11. A row holds: name, section, buyer, bid. **The chronicle has only sold lots**: a lot without bids does not get in.
- `list=mybids` answers the same as `current` (both tables in one answer).
- **The minimum bid is 10 000 credits** (this is how all lots without rivals go).
- Hourly, 12 auctions (sold / median / range, credits):

  | Lot | Sold | Median | Min – max |
  |---|---|---|---|
  | Goliath (plain) | 0 of 12 | — | — |
  | Goliath Veteran / Exalted / Bastion | 2 / 1 / 1 | 10 000 | 10 000 |
  | Vengeance | 2 | 10 000 | 10 000 |
  | Leonov | 1 | 10 000 | 10 000 |
  | Iris | 11 | 2 111 111 | 50 000 – 8 995 555 |
  | G3N-7900 | 12 | 225 000 | 40 000 – 3 000 000 |
  | SG3N-B02 | 12 | 645 000 | 90 000 – 3 010 000 |
  | LF-3 | 12 | 6 670 000 | 1 600 000 – 10 000 000 |
  | REP-4 | 7 | 10 000 | 10 000 – 20 000 |
  | Boosters damage / experience / hull | 12 | 199 million / 150 million / 75 million | from 3 million |

- Daily: the ships Aegis, Citadel, Spearhead (and Veteran/Elite) go on 10 of 12 days, medians 4.5–315 million; ship modules go for
  30 000–80 000. Weekly: Diminisher, Sentinel, Solace, Spectrum, Vengeance Lightning, Venom: 7 of 12, from 100 million.
- Design Goliaths (Veteran, Exalted, Bastion, Enforcer) and Vengeance with designs are rarely taken for the minimum bid, but they are taken:
  there are almost no rivals. The plain Goliath was not sold once in these 12 hours.

### Buying in the shop (the page script `resources/js/shop.js`, 2026-11-25)

- Any product is bought with one request, like ammunition: `POST ajax/shop.php` with `action=purchase`, `category` (of the product: `ship`, `weapon`,
  `generator`, `drone`…), `itemId` (the product's key in `itemData`), `amount`, `level`, `selectedName` (empty except for the pet and names).
- The product key is not always the item id: for drones `"1"` is Flax, `"2"` is Iris (the item id is `imageVars.loot_id`); for ships, lasers,
  generators the key = the id (`ship_nostromo`, `equipment_weapon_laser_sll-02`).
- The answer: `result` = `success` or `error` (with `message`); on success also `userShip`, `updatedPrice` (the new price, which is how the price of
  the next one grows), `updatedMaxAmount`, `dailyLimitRemaining`, `removeItem`, `removeBuyableDrones` (no more drones can be bought),
  `removeHangarSlot`, `showEquipOption`, `isShipDumpEmpty`.
- "Equip at once" after a purchase: the same request with `action=equipItems` (category, itemId, amount = how many were bought, level,
  selectedName). After a ship is bought the page offers to go to the hangar.
- Before the request the page checks: an empty active hangar for a product with `requiresShipInActiveHangar`, enough money, the allowed
  amount (room for batteries and rockets), the pet's level; drones with `isTechFactoryDrone` go through the Tech Factory.
- For a new account ships, lasers and generators have `requiresShipInActiveHangar: false`, ships have `maxAmount` 1.
- Snapshot at 17:02 (local; 2 min after the end of the hour): the new hourly auction has the same 61 lots, all bids 0 again (Goliath, its
  designs, Iris, LF-3 without bids). The chronicle did not update: the answer is byte-identical to the one at 16:25, the last auction in it is 14:00 by
  server time. A win right after the hour cannot be learned from the chronicle, only from the hangar and inventory (`getHangarList`, `getHangar`).


## Skylab of a new account (recon 2026-11-25 21:18, `scripts/site-recon.sh <account> "indexInternal.es?action=internalSkylab"`)

- An upgrade is the link `indexInternal.es?action=internalSkylab&subaction=upgrade&construction=<module>&reloadToken=…` (normal),
  `subaction=instantUpgrade` (urgent, for uridium, with a confirmation). The price of the next level is in the module's markup
  (`module_infobox_<module>_upgrade_large`: rows URI, credits, Time, Prometium, Endurium, Terbium; columns "urgent" and
  "standard").
- Levels: base, solar, storage, transport, collectors 1; xeno, refiners 0 (by the bot's parsing xeno is 1, to be checked).
- Prices (normal; urgent is the same + uridium): base, solar, storage 1→2: 16 352 cr, 707 ore each, 2:18 (urgent +1 487 uri);
  collectors 1→2: 13 081 cr, 566 each, 2:18 (+1 189); prometid and duranium refiners 0→1: 8 250 cr, 75 each, 1:40 (+750);
  xeno 0→1: 8 250, 75 each, 1:00 (+750); promerium 0→1: 13 750, 125 each, 3:00 (+1 250); seprom 0→1: 27 500, 250 each, 6:00 (+2 500).
- Storage: prometium, endurium, terbium 105 600 of 105 600 each (full); prometid, duranium 0 of 5 280; xenomit, promerium 0 of
  528; seprom 0 of 48. Robots on the collectors: 0.
