# Crafting, retrievers, gates: packets (recording 2026-11-14)

Recording `recordings/session-20261114-183923-2.dorec` (local only): the official client through the sniffer, one
account, cluster 502 (ports 6101–6107). Everything below is the game connection; the website shop goes over HTTPS and
does not appear in the recording (buying on the website is already implemented: `orbit.auth.Shop`, `ajax/shop.php`).
The `new_shop` window in the game is a different shop.

## Assembly (window `assembly`)

Open the window: `UIButtonTriggerRequest{itemId="assembly"}`. Section filter: `AssemblySetFilterRequest{filterType=0,
assemblyItemFilters=[ammunition|weapons|extras|…]}`, which only changes the window's view.

Crafting takes two requests:
1. `AssemblyBuildRequest{amount, targetItemId=0, recipeLootId}`: the start; `amount` is how many pieces (2 gives a batch of two).
2. `AssemblyCollectRequest{recipeLootId, targetItemId=0}`: collect the whole batch in one request.

Server answers for RSB-75 ×2:
- right after the start, an `InventoryItemUpdatedCommand` for every spent resource (new balances: credits, uridium,
  `resource_collectable_rinusk`, `resource_collectable_blacklight-trace`…) and an `AssemblyRecipeContentModule` with the
  status `AssemblyRecipeBuildStatusModule{buildAmount=2, prevBuildCount=0, remainingTimeMillis=4831}`;
- when done (~5 s), the status `AssemblyRecipeReadyToCollectStatusModule{buildAmount=2}`;
- after collecting, `InventoryItemUpdatedCommand{lootId="ammunition_laser_rsb-75", amount=<new amount>}` and the status
  `AssemblyRecipeAvailableStatusModule{currentBuildCount=0}`.

Recipes from the recording (`recipeLootId`):

| What | Recipe |
|---|---|
| cloaking processor (BL) | `recipe_blueprint-cloakcpu-blacklight` |
| seprom | `recipe_blueprint-seprom-blacklight` |
| EBG processor | `recipe_blueprint-eternal-cpu` |
| "Prometheus" cannon | `recipe_blueprint-prometheus-laser` |
| RSB-75 | `recipe_blueprint-rsb75-blacklight` |
| A-BL | `recipe_blueprint-a-bl-laser-ammo` |

More about assembly (recording 2026-11-14 and live play 2026-11-20):
- the game sends the state of all recipes only at login (`AssemblyRecipeContentModule` with all recipes); opening the
  `assembly` window sends nothing. If the bot changes map right after starting a build (a transition to another
  server), "ready" (`AssemblyRecipeReadyToCollectStatusModule`) does not reach it: the batch is paid for and sits in
  the assembly. `CraftWatch`: a build that is still "building" a minute after its time is collected blindly
  (`AssemblyCollectRequest`, once a minute), and the game answers with a new status;
- "Seprom (BL)" `recipe_blueprint-seprom-blacklight` (client `ItemDataProvider`): 5 s, yields 5000
  `resource_ore_seprom` for 10 000 uridium, 1250 Rinusk and 250 Blacklight Trace. Seprom goes into the cargo hold and
  the game counts it only as hold ore (`AttributeOreCountUpdateCommand`), not as an item: the craft counts
  `resource_ore_<ore>` from the hold (otherwise "the game did not send the amount of resource_ore_seprom, not crafting").
  "If less" for seprom is a threshold in the hold; enrichment (`Enricher`) takes seprom from the hold into the lasers,
  and the next batch is crafted when it runs low again.

## Retrievers (window `dispatch`)

- `DispatchGetRetrieverListRequest{statusType=1}`: the list;
- `DispatchCollectRetrieverRequest{slotId}`: collect from a slot (1–5);
- `DispatchSendRetrieverRequest{dispatchId}`: send out (in the recording `dispatchId=13`, five times for five slots).

## Gates (window `ggBuilder`)

- `GalaxyGateBuilderGetGatePartsRequest{gateId}`: the gate's parts;
- `GalaxyGateBuilderSetupGateRequest{gateId}`: choose the gate to build;
- `GalaxyGateBuilderSaveSpinAmountRequest{spinAmount}`: how many spins at a time (1, 5, 10, 100);
- `GalaxyGateBuilderMultiEnergyRequest{gateId, spinAmount, useMultiplier}`: a spin.

## Other things from the recording

- hangar: `HangarShipMoveItemsRequest{hangarId, slotSet="cannons"|"cannon_shields", source="ship"|"inventory",
  destination=…, items=[id]}`;
- Armory: `ArmoryUnlockInfoRequest`, `ArmoryUnlockDrawRequest{count, type}`.

## Equipping through the website (inventory page, 2026-11-14)

The hangar window in the game for the mini client has only cannons (`hangarCannons`); processors are fitted on the
website. The inventory page is the Flash `swf_global/inventory/inventory.swf` (decompiled with FFDec): all its calls are
`POST flashAPI/inventory.php`, `action=<name>`, `params` = base64 JSON of the whole request object, with `params.hi` =
the hangar added to it.

- `getHangar`, `{"params":{"hi":<hangar>}}` → `data.ret.items[]` (`I` id, `L` index into `data.map.lootIds`, `EQH` the
  hangar where it is fitted, `null` = spare, `EQC` config, `CH` "Charges: N", `properties.durability`),
  `data.ret.hangars{…}.config{"1","2"}.ship.EQ.{lasers,generators,heavy_guns,extras,ship_upgrades}`: ids per config.
  The list includes items fitted in other hangars. One processor can be fitted in both configs at once.
- `move` (drag and drop, `DragComponent` → `ConnectionProxy.itemMoveRequest`):
  `{"action":"move","params":{"hi":H},"from":{"configId":C,"target":"inventory","items":["id"]},
  "to":{"configId":C,"target":"ship","slotset":"extras"}}`; to remove, `from` is the ship with a `slotset`, `to` is
  `{"configId":C,"target":"inventory","index":0}`. Answer `{"isError":0,"data":{"ret":1,"money":{…}}}`.
  Verified: a CL04K-XL was removed from config 1 and put back (the account was not in the game).
- Pet: in `getHangar`, next to `ship`, there is `config{"1","2"}.pet.EQ.{lasers,generators,gears,protocols}` (in the
  recording: 7 lasers per config), `general.pet.lockedSlots`. Moving uses the same `move` with `"target":"pet"` and a
  `slotset` (`ActionIdentifiers.PET`); `from.items` is an array: the page moves several selected items in one call.
  Removing the pet's lasers is done here by `Hangars.move(h, ids, c, false, "pet", "lasers")`. Verified 2026-11-14:
  for hangars 2-8, 24 lasers from two configs in two calls; the website no longer shows the lasers afterwards,
  re-login 4 s.
