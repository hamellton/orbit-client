<!-- Сгенерировано tools/protocol_doc.py из reference/protocol/packets-2026-11-18.json (сборка клиента 53972741, 2026-11-18); не править руками. -->

# Прочие типы (имя без Request / Command / Module)

42 типов. Как читать: [README](README.md).

<a id="ammunitionprizeitem"></a>
### AmmunitionPrizeItem

| | |
|---|---|
| id | `39` (int16; сборка 53972741) |
| направление | не определено (нет в записях, имя не говорит) |
| встречается внутри | [AmmunitionPrizeInfoCommand](commands.md#ammunitionprizeinfocommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `ammunitionType` | модуль: int16 id + поля (0 — null) | ammunitiontypemodule |  | [AmmunitionTypeModule](modules.md#ammunitiontypemodule) |
| 2 | `currencyType` | int16 BE (2 байта) | short |  |  |
| 3 | `amount` | int32 BE (4 байта) | int | rotl 29 |  |
| 4 | `summedPrize` | int32 BE (4 байта) | int | rotl 9 |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `CURRENCYTYPE_URIDIUM` | int | `0` |
| `CURRENCYTYPE_CREDIT` | int | `1` |
| `CURRENCYTYPE__MAX` | int | `2` |

<a id="assetdeselection"></a>
### AssetDeselection

| | |
|---|---|
| id | `51` (int16; сборка 53972741) |
| направление | не определено (нет в записях, имя не говорит) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело пустое: на проводе только `id:int16`.

<a id="autopilotstatus"></a>
### AutopilotStatus

| | |
|---|---|
| id | `-31323` (int16; сборка 53972741) |
| направление | не определено (нет в записях, имя не говорит) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `status` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `AUTO_STATUS_START` | int | `0` |
| `AUTO_STATUS_STOP` | int | `1` |
| `AUTO_STATUS__MAX` | int | `2` |

<a id="createminimapmark"></a>
### CreateMinimapMark

| | |
|---|---|
| id | `2922` (int16; сборка 53972741) |
| направление | не определено (нет в записях, имя не говорит) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `soundModule` | модуль: int16 id + поля (0 — null) | soundtriggermodule |  | [SoundTriggerModule](modules.md#soundtriggermodule) |
| 2 | `inverse` | bool (1 байт: 0/1) | boolean |  |  |
| 3 | `positionY` | int32 BE (4 байта) | int | rotl 16 |  |
| 4 | `scale` | float32 BE (4 байта) | number |  |  |
| 5 | `type` | int16 BE (2 байта) | short |  |  |
| 6 | `count` | int32 BE (4 байта) | int | rotl 6 |  |
| 7 | `positionX` | int32 BE (4 байта) | int | rotl 7 |  |
| 8 | `interval` | float32 BE (4 байта) | number |  |  |
| 9 | `uid` | строка: u16 длина + UTF-8 | string |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `MINIMAPMARKTYPE_PING` | int | `0` |
| `MINIMAPMARKTYPE__MAX` | int | `1` |

<a id="diminishingquestacceptquestresponse"></a>
### DiminishingQuestAcceptQuestResponse

| | |
|---|---|
| id | `31610` (int16; сборка 53972741) |
| направление | не определено (нет в записях, имя не говорит) |
| в записях сессий | не встречался |
| в коде бота | `QuestBook` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `timeToQuestEnd` | float64 BE (8 байт) | number |  |  |
| 2 | `acceptabilityStatus` | модуль: int16 id + поля (0 — null) | questacceptabilitystatusmodule |  | [QuestAcceptabilityStatusModule](modules.md#questacceptabilitystatusmodule) |

<a id="exchangesshopitem"></a>
### ExchangesShopItem

| | |
|---|---|
| id | `-3220` (int16; сборка 53972741) |
| направление | не определено (нет в записях, имя не говорит) |
| встречается внутри | [ExchangeShopCommand](commands.md#exchangeshopcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `maxLimit` | int32 BE (4 байта) | int | rotl 12 |  |
| 2 | `eid` | int32 BE (4 байта) | int | rotl 9 |  |
| 3 | `reward` | модуль: int16 id + поля (0 — null) | rewardmodule |  | [RewardModule](modules.md#rewardmodule) |
| 4 | `isSpecial` | bool (1 байт: 0/1) | boolean |  |  |
| 5 | `limitType` | int16 BE (2 байта) | short |  |  |
| 6 | `costs` | массив модулей: длина u8, у каждого int16 id + поля | vector.<rewardmodule> |  | элементы — [RewardModule](modules.md#rewardmodule) или наследники |
| 7 | `limit` | int32 BE (4 байта) | short | rotl 26 |  |

<a id="halloffamepages"></a>
### HallOfFamePages

| | |
|---|---|
| id | `32546` (int16; сборка 53972741) |
| направление | не определено (нет в записях, имя не говорит) |
| встречается внутри | [HallOfFameDataListCommand](commands.md#halloffamedatalistcommand), [HallOfFameTopDataListCommand](commands.md#halloffametopdatalistcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `currentPage` | int32 BE (4 байта) | int | rotl 23 |  |
| 2 | `myList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<halloffamedatacommand> |  | элементы — [HallOfFameDataCommand](commands.md#halloffamedatacommand) или наследники |
| 3 | `dataList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<halloffamedatacommand> |  | элементы — [HallOfFameDataCommand](commands.md#halloffamedatacommand) или наследники |
| 4 | `totalPage` | int32 BE (4 байта) | int | rotl 30 |  |
| 5 | `pageSize` | int32 BE (4 байта) | int | rotl 24 |  |
| 6 | `pageType` | строка: u16 длина + UTF-8 | string |  |  |
| 7 | `type` | int16 BE (2 байта) | short |  |  |

<a id="halloffamerankingpoints"></a>
### HallOfFameRankingPoints

| | |
|---|---|
| id | `-7361` (int16; сборка 53972741) |
| направление | не определено (нет в записях, имя не говорит) |
| встречается внутри | [HallOfFameTopDataListCommand](commands.md#halloffametopdatalistcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `DestroyedByRadiationZone` | int32 BE (4 байта) | int | rotl 21 |  |
| 2 | `shipsCategoryName` | строка: u16 длина + UTF-8 | string |  |  |
| 3 | `honorPoints` | float64 BE (8 байт) | number |  |  |
| 4 | `ExperiencePoints` | float64 BE (8 байт) | number |  |  |
| 5 | `abovePoints` | int32 BE (4 байта) | int | rotl 29 |  |
| 6 | `yourRanking` | int32 BE (4 байта) | int | rotl 2 |  |
| 7 | `DestroyedByEnemies` | int32 BE (4 байта) | int | rotl 20 |  |
| 8 | `yourLevel` | int32 BE (4 байта) | int | rotl 13 |  |
| 9 | `friendlyPlayersDestroyed` | int32 BE (4 байта) | int | rotl 28 |  |
| 10 | `npcShotPoints` | int32 BE (4 байта) | int | rotl 31 |  |
| 11 | `yourShipType` | int32 BE (4 байта) | int | rotl 26 |  |
| 12 | `belowPoints` | int32 BE (4 байта) | int | rotl 17 |  |
| 13 | `phoenixDestroyed` | int32 BE (4 байта) | int | rotl 11 |  |
| 14 | `belowRanking` | int32 BE (4 байта) | int | rotl 16 |  |
| 15 | `playerShotPoints` | int32 BE (4 байта) | int | rotl 18 |  |
| 16 | `rankPoints` | float64 BE (8 байт) | number |  |  |
| 17 | `daysSinceRegistration` | int32 BE (4 байта) | int | rotl 9 |  |
| 18 | `aboveRanking` | int32 BE (4 байта) | int | rotl 23 |  |
| 19 | `missionsCompleted` | int32 BE (4 байта) | int | rotl 14 |  |

<a id="hangardroneequipmentmsg"></a>
### HangarDroneEquipmentMsg

| | |
|---|---|
| id | `-2800` (int16; сборка 53972741) |
| направление | не определено (нет в записях, имя не говорит) |
| встречается внутри | [HangarShipEquipmentCommand](commands.md#hangarshipequipmentcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `setId` | int32 BE (4 байта) | int | rotl 8 |  |
| 2 | `setDroneEquipment` | массив модулей: длина u8, у каждого int16 id + поля | vector.<singledroneequipmentmsg> |  | элементы — [SingleDroneEquipmentMsg](other.md#singledroneequipmentmsg) или наследники |
| 3 | `active` | bool (1 байт: 0/1) | boolean |  |  |
| 4 | `position` | int32 BE (4 байта) | int | rotl 26 |  |

<a id="hangarpetequipmentmsg"></a>
### HangarPetEquipmentMsg

| | |
|---|---|
| id | `-19310` (int16; сборка 53972741) |
| направление | не определено (нет в записях, имя не говорит) |
| встречается внутри | [HangarShipEquipmentCommand](commands.md#hangarshipequipmentcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `heat` | массив: длина u8, элементы int32 BE (4 байта) | vector.<int> | rotl 25 |  |
| 2 | `gear` | массив: длина u8, элементы int32 BE (4 байта) | vector.<int> | rotl 18 |  |
| 3 | `setId` | int32 BE (4 байта) | int | rotl 2 |  |
| 4 | `generator` | массив: длина u8, элементы int32 BE (4 байта) | vector.<int> | rotl 28 |  |
| 5 | `laser` | массив: длина u8, элементы int32 BE (4 байта) | vector.<int> | rotl 16 |  |
| 6 | `protocol` | массив: длина u8, элементы int32 BE (4 байта) | vector.<int> | rotl 1 |  |
| 7 | `visual` | массив: длина u8, элементы int32 BE (4 байта) | vector.<int> | rotl 23 |  |
| 8 | `active` | bool (1 байт: 0/1) | boolean |  |  |

<a id="hangarshipdroneview"></a>
### HangarShipDroneView

| | |
|---|---|
| id | `7751` (int16; сборка 53972741) |
| направление | не определено (нет в записях, имя не говорит) |
| встречается внутри | [HangarShipRepairDroneCommand](commands.md#hangarshiprepairdronecommand), [HangarShipSellDroneCommand](commands.md#hangarshipselldronecommand), [HangarShipsCommand](commands.md#hangarshipscommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `position` | int32 BE (4 байта) | int | rotl 4 |  |
| 2 | `damage` | float32 BE (4 байта) | number |  |  |
| 3 | `droneTypeId` | int32 BE (4 байта) | int | rotl 20 |  |
| 4 | `level` | int32 BE (4 байта) | int | rotl 5 |  |
| 5 | `droneId` | int32 BE (4 байта) | int | rotl 16 |  |
| 6 | `lootId` | строка: u16 длина + UTF-8 | string |  |  |
| 7 | `points` | int32 BE (4 байта) | int | rotl 21 |  |
| 8 | `nextLevel` | int32 BE (4 байта) | int | rotl 27 |  |

<a id="hangarshipequipmentinventoryitem"></a>
### HangarShipEquipmentInventoryItem

| | |
|---|---|
| id | `-13158` (int16; сборка 53972741) |
| направление | не определено (нет в записях, имя не говорит) |
| встречается внутри | [InventoryItemPack](other.md#inventoryitempack), [SynthesisInventoryCommand](commands.md#synthesisinventorycommand), [XenoResonatorInventoryResult](other.md#xenoresonatorinventoryresult) |
| в записях сессий | не встречался |
| в коде бота | `CannonCare` |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `level` | int32 BE (4 байта) | int | rotl 19 |  |
| 2 | `modifiers` | строка: u16 длина + UTF-8 | string |  |  |
| 3 | `modifier` | строка: u16 длина + UTF-8 | string |  |  |
| 4 | `itemid` | float64 BE (8 байт) | number |  |  |
| 5 | `attachedAmmo` | строка: u16 длина + UTF-8 | string |  |  |
| 6 | `star` | int32 BE (4 байта) | int | rotl 5 |  |
| 7 | `setBonusActiveConfig1` | bool (1 байт: 0/1) | boolean |  |  |
| 8 | `moduleRepairCosts` | float64 BE (8 байт) | number |  |  |
| 9 | `maxHitPoints` | int32 BE (4 байта) | int | rotl 28 |  |
| 10 | `lootId` | строка: u16 длина + UTF-8 | string |  |  |
| 11 | `isUnstableShipUpgrade` | bool (1 байт: 0/1) | boolean |  |  |
| 12 | `itemCount` | float64 BE (8 байт) | number |  |  |
| 13 | `hangarId` | float64 BE (8 байт) | number |  |  |
| 14 | `setBonusAmt` | int32 BE (4 байта) | int | rotl 8 |  |
| 15 | `lootType` | строка: u16 длина + UTF-8 | string |  |  |
| 16 | `currentHitPoints` | int32 BE (4 байта) | int | rotl 1 |  |
| 17 | `setBonus` | bool (1 байт: 0/1) | boolean |  |  |
| 18 | `asteroidId` | int32 BE (4 байта) | int | rotl 7 |  |
| 19 | `UpgradeLevel` | массив: длина u8, элементы строка: u16 длина + UTF-8 | vector.<string> |  |  |
| 20 | `charges` | int32 BE (4 байта) | int | rotl 8 |  |
| 21 | `setBonusInfo` | массив модулей: длина u8, у каждого int16 id + поля | vector.<setbonusinfo> |  | элементы — [SetBonusInfo](other.md#setbonusinfo) или наследники |
| 22 | `extAttributes` | массив модулей: длина u8, у каждого int16 id + поля | vector.<tupletwomodule> |  | элементы — [TupleTwoModule](modules.md#tupletwomodule) или наследники |
| 23 | `ships` | строка: u16 длина + UTF-8 | string |  |  |
| 24 | `setBonusActiveConfig2` | bool (1 байт: 0/1) | boolean |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `SETBONUSID_none` | int | `0` |
| `SETBONUSID_SET_BONUS_ABILITY_FERVOR` | int | `1` |
| `SETBONUSID_SET_BONUS_ATTRIBUTE_LF5_LDN` | int | `2` |
| `SETBONUSID_SET_BONUS_SLOW_TARGET` | int | `3` |
| `SETBONUSID_SET_BONUS_STRIKE_RATE` | int | `4` |
| `SETBONUSID_SET_BONUS_ATTRIBUTE_LF5_LD` | int | `5` |
| `SETBONUSID_SET_BONUS_ATTRIBUTE_DRIVE_RANGE` | int | `6` |
| `SETBONUSID_SET_BONUS_ATTRIBUTE_DRIVE_DAMAGE` | int | `7` |
| `SETBONUSID_SET_BONUS_ATTRIBUTE_DRIVE_EFFECT_TIME` | int | `8` |
| `SETBONUSID_SET_BONUS_ATTRIBUTE_DRIVE_VISUAL` | int | `9` |
| `SETBONUSID_SET_BONUS_ATTRIBUTE_DRIVE_LEFT_DAMAGE` | int | `10` |
| `SETBONUSID__MAX` | int | `11` |

<a id="hangarshipequipmentmsg"></a>
### HangarShipEquipmentMsg

| | |
|---|---|
| id | `-22767` (int16; сборка 53972741) |
| направление | не определено (нет в записях, имя не говорит) |
| встречается внутри | [HangarShipEquipmentCommand](commands.md#hangarshipequipmentcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `rocket` | массив: длина u8, элементы int32 BE (4 байта) | vector.<int> | rotl 11 |  |
| 2 | `laser` | массив: длина u8, элементы int32 BE (4 байта) | vector.<int> | rotl 21 |  |
| 3 | `cannonShield` | массив: длина u8, элементы int32 BE (4 байта) | vector.<int> | rotl 9 |  |
| 4 | `QuantumFluidCore` | массив: длина u8, элементы int32 BE (4 байта) | vector.<int> | rotl 10 |  |
| 5 | `generators` | массив: длина u8, элементы int32 BE (4 байта) | vector.<int> | rotl 23 |  |
| 6 | `extra` | массив: длина u8, элементы int32 BE (4 байта) | vector.<int> | rotl 21 |  |
| 7 | `lens` | массив: длина u8, элементы int32 BE (4 байта) | vector.<int> | rotl 19 |  |
| 8 | `drive` | массив: длина u8, элементы int32 BE (4 байта) | vector.<int> | rotl 5 |  |
| 9 | `setId` | int32 BE (4 байта) | int | rotl 15 |  |
| 10 | `xenoResonators` | массив модулей: длина u8, у каждого int16 id + поля | vector.<xenoresonatorslotmodule> |  | элементы — [XenoResonatorSlotModule](modules.md#xenoresonatorslotmodule) или наследники |
| 11 | `upgrades` | массив: длина u8, элементы int32 BE (4 байта) | vector.<int> | rotl 16 |  |
| 12 | `active` | bool (1 байт: 0/1) | boolean |  |  |
| 13 | `cannon` | массив: длина u8, элементы int32 BE (4 байта) | vector.<int> | rotl 23 |  |

<a id="hangarshippetview"></a>
### HangarShipPetView

| | |
|---|---|
| id | `-31531` (int16; сборка 53972741) |
| направление | не определено (нет в записях, имя не говорит) |
| встречается внутри | [HangarShipsCommand](commands.md#hangarshipscommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `fuel` | int32 BE (4 байта) | int | rotl 30 |  |
| 2 | `rootId` | строка: u16 длина + UTF-8 | string |  |  |
| 3 | `maxGeneratorSlots` | int32 BE (4 байта) | int | rotl 26 |  |
| 4 | `damageDistribution` | int32 BE (4 байта) | int | rotl 12 |  |
| 5 | `maxHeatSlots` | int32 BE (4 байта) | int | rotl 7 |  |
| 6 | `maxProtocolSlots` | int32 BE (4 байта) | int | rotl 6 |  |
| 7 | `exp` | float64 BE (8 байт) | number |  |  |
| 8 | `maxLaserSlots` | int32 BE (4 байта) | int | rotl 28 |  |
| 9 | `shieldGenerators` | int32 BE (4 байта) | int | rotl 1 |  |
| 10 | `petGeneratorsSlotPrice` | int32 BE (4 байта) | int | rotl 3 |  |
| 11 | `level` | int32 BE (4 байта) | int | rotl 26 |  |
| 12 | `maxGearSlots` | int32 BE (4 байта) | int | rotl 15 |  |
| 13 | `maxLasers` | int32 BE (4 байта) | int | rotl 1 |  |
| 14 | `petRenamePrice` | int32 BE (4 байта) | int | rotl 9 |  |
| 15 | `petProtocolsSlotPrice` | int32 BE (4 байта) | int | rotl 28 |  |
| 16 | `lasers` | int32 BE (4 байта) | int | rotl 24 |  |
| 17 | `maxDamageDistribution` | int32 BE (4 байта) | int | rotl 21 |  |
| 18 | `maxHitPoints` | float64 BE (8 байт) | number |  |  |
| 19 | `petLasersSlotPrice` | int32 BE (4 байта) | int | rotl 7 |  |
| 20 | `petGearsSlotPrice` | int32 BE (4 байта) | int | rotl 14 |  |
| 21 | `petHeatSlotPrice` | int32 BE (4 байта) | int | rotl 24 |  |
| 22 | `name` | строка: u16 длина + UTF-8 | string |  |  |
| 23 | `hitPoints` | float64 BE (8 байт) | number |  |  |
| 24 | `maxFuel` | int32 BE (4 байта) | int | rotl 25 |  |
| 25 | `expNextLevel` | float64 BE (8 байт) | number |  |  |

<a id="hintwindowaddcomand"></a>
### HintWindowAddComand

| | |
|---|---|
| id | `-24694` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 2 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `window` | модуль: int16 id + поля (0 — null) | hintwindowmodule |  | [HintWindowModule](modules.md#hintwindowmodule) |
| 2 | `addToList` | bool (1 байт: 0/1) | boolean |  |  |
| 3 | `openedFromArchive` | bool (1 байт: 0/1) | boolean |  |  |
| 4 | `soundModule` | модуль: int16 id + поля (0 — null) | soundtriggermodule |  | [SoundTriggerModule](modules.md#soundtriggermodule) |
| 5 | `visibility` | int16 BE (2 байта) | short |  |  |
| 6 | `paymentLink` | строка: u16 длина + UTF-8 | string |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `HINTWINDOWVISIBILITY_OPEN` | int | `0` |
| `HINTWINDOWVISIBILITY_NOTIFICATION_BAR` | int | `1` |
| `HINTWINDOWVISIBILITY_HINTLIST` | int | `2` |
| `HINTWINDOWVISIBILITY__MAX` | int | `3` |

<a id="inventoryitempack"></a>
### InventoryItemPack

| | |
|---|---|
| id | `-18667` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| встречается внутри | [HangarShipsCommand](commands.md#hangarshipscommand) |
| в записях сессий | клиент→сервер 0, сервер→клиент 274 |
| в коде бота | `MirrorCapture` |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `items` | массив модулей: длина u8, у каждого int16 id + поля | vector.<hangarshipequipmentinventoryitem> |  | элементы — [HangarShipEquipmentInventoryItem](other.md#hangarshipequipmentinventoryitem) или наследники |

<a id="inventoryitemsellpack"></a>
### InventoryItemSellPack

| | |
|---|---|
| id | `-7480` (int16; сборка 53972741) |
| направление | не определено (нет в записях, имя не говорит) |
| встречается внутри | [HangarShipSellItemRequest](requests.md#hangarshipsellitemrequest) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `quantity` | int32 BE (4 байта) | int | rotl 28 |  |
| 2 | `itemId` | int32 BE (4 байта) | int | rotl 20 |  |

<a id="keepalive"></a>
### KeepAlive

| | |
|---|---|
| id | `2` (int16; сборка 53972741) |
| направление | клиент → сервер (наблюдалось) |
| в записях сессий | клиент→сервер 466, сервер→клиент 0 |
| в коде бота | `ConnectionSettings`, `GameConnection`, `MirrorCapture`, `PacketWindow`, `SessionReport`, `StartupSequence` (создаёт) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `MouseClick` | bool (1 байт: 0/1) | boolean |  |  |

<a id="loginresponse"></a>
### LoginResponse

| | |
|---|---|
| id | `1808` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 33 |
| в коде бота | `GameConnection`, `StartupSequence` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `status` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `STATUS_Success` | int | `0` |
| `STATUS_Error` | int | `1` |
| `STATUS_ShuttingDown` | int | `2` |
| `STATUS_InvalidData` | int | `3` |
| `STATUS_WrongInstanceId` | int | `4` |
| `STATUS_WrongServer` | int | `5` |
| `STATUS_InvalidSessionId` | int | `6` |
| `STATUS_ShipIsDestroyed` | int | `7` |
| `STATUS_PlayerIsLoggedOut` | int | `8` |
| `STATUS_IPRestricted` | int | `9` |
| `STATUS__MAX` | int | `10` |

<a id="petfuelcargofullmessage"></a>
### PetFuelCargoFullMessage

| | |
|---|---|
| id | `23271` (int16; сборка 53972741) |
| направление | не определено (нет в записях, имя не говорит) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело пустое: на проводе только `id:int16`.

<a id="petgearlocatorupdate"></a>
### PetGearLocatorUpdate

| | |
|---|---|
| id | `237` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 57 |
| в коде бота | `World`, `WorldSnapshot` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `x` | int32 BE (4 байта) | int | rotl 9 |  |
| 2 | `y` | int32 BE (4 байта) | int | rotl 4 |  |

<a id="publicworldbossraidintensity"></a>
### PublicWorldBossRaidIntensity

| | |
|---|---|
| id | `20829` (int16; сборка 53972741) |
| направление | не определено (нет в записях, имя не говорит) |
| встречается внутри | [PublicWorldBossRaidCommand](commands.md#publicworldbossraidcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `maxDamage` | float64 BE (8 байт) | number |  |  |
| 2 | `claimLimit` | int32 BE (4 байта) | int | rotl 19 |  |
| 3 | `rewards` | массив модулей: длина u8, у каждого int16 id + поля | vector.<rewardmodule> |  | элементы — [RewardModule](modules.md#rewardmodule) или наследники |
| 4 | `claim` | int32 BE (4 байта) | int | rotl 28 |  |
| 5 | `currDamage` | float64 BE (8 байт) | number |  |  |
| 6 | `intensity` | int32 BE (4 байта) | int | rotl 19 |  |

<a id="publicworldbossrankreward"></a>
### PublicWorldBossRankReward

| | |
|---|---|
| id | `9268` (int16; сборка 53972741) |
| направление | не определено (нет в записях, имя не говорит) |
| встречается внутри | [PublicWorldBossRankCommand](commands.md#publicworldbossrankcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `to` | int32 BE (4 байта) | int | rotl 14 |  |
| 2 | `rewardTitleModule` | модуль: int16 id + поля (0 — null) | rewardtitlemodule |  | [RewardTitleModule](modules.md#rewardtitlemodule) |
| 3 | `rewards` | массив модулей: длина u8, у каждого int16 id + поля | vector.<rewardmodule> |  | элементы — [RewardModule](modules.md#rewardmodule) или наследники |
| 4 | `from` | int32 BE (4 байта) | int | rotl 16 |  |

<a id="publicworldbosstier"></a>
### PublicWorldBossTier

| | |
|---|---|
| id | `14664` (int16; сборка 53972741) |
| направление | не определено (нет в записях, имя не говорит) |
| встречается внутри | [PublicWorldBossInfoCommand](commands.md#publicworldbossinfocommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `tierName` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `to` | int32 BE (4 байта) | int | rotl 17 |  |
| 3 | `rewardTitleModule` | модуль: int16 id + поля (0 — null) | rewardtitlemodule |  | [RewardTitleModule](modules.md#rewardtitlemodule) |
| 4 | `from` | int32 BE (4 байта) | int | rotl 17 |  |
| 5 | `rewardModuleList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<rewardmodule> |  | элементы — [RewardModule](modules.md#rewardmodule) или наследники |

<a id="quantumfluidcoredata"></a>
### QuantumFluidCoreData

| | |
|---|---|
| id | `-23575` (int16; сборка 53972741) |
| направление | не определено (нет в записях, имя не говорит) |
| встречается внутри | [QuantumFluidCoreDataListCommand](commands.md#quantumfluidcoredatalistcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `spendPrice` | int32 BE (4 байта) | int | rotl 22 |  |
| 2 | `lootId` | строка: u16 длина + UTF-8 | string |  |  |
| 3 | `maxLv` | int32 BE (4 байта) | int | rotl 23 |  |
| 4 | `sellPrice` | int32 BE (4 байта) | int | rotl 13 |  |
| 5 | `shipIds` | массив: длина u8, элементы строка: u16 длина + UTF-8 | vector.<string> |  |  |
| 6 | `equipAttributes` | массив модулей: длина u8, у каждого int16 id + поля | vector.<equipattributemodule> |  | элементы — [EquipAttributeModule](modules.md#equipattributemodule) или наследники |
| 7 | `quality` | int32 BE (4 байта) | int | rotl 22 |  |
| 8 | `useLootId` | строка: u16 длина + UTF-8 | string |  |  |
| 9 | `lv` | int32 BE (4 байта) | int | rotl 6 |  |
| 10 | `unlock` | int32 BE (4 байта) | int | rotl 14 |  |
| 11 | `itemId` | float64 BE (8 байт) | number |  |  |

<a id="recallbattlepassmissionrefreshinfo"></a>
### RecallBattlePassMissionRefreshInfo

| | |
|---|---|
| id | `-22283` (int16; сборка 53972741) |
| направление | не определено (нет в записях, имя не говорит) |
| встречается внутри | [RecallBattlePassMissionInfoCommand](commands.md#recallbattlepassmissioninfocommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `weeklyCount` | int32 BE (4 байта) | int | rotl 11 |  |
| 2 | `nextDailyUridium` | int32 BE (4 байта) | int | rotl 29 |  |
| 3 | `weeklySequence` | int32 BE (4 байта) | int | rotl 22 |  |
| 4 | `dailyLeft` | int32 BE (4 байта) | int | rotl 10 |  |
| 5 | `nextWeeklyUridium` | int32 BE (4 байта) | int | rotl 5 |  |
| 6 | `dailySequence` | int32 BE (4 байта) | int | rotl 15 |  |
| 7 | `weeklyLeft` | int32 BE (4 байта) | int | rotl 20 |  |
| 8 | `dailyCount` | int32 BE (4 байта) | int | rotl 23 |  |

<a id="refreshquestinfo"></a>
### RefreshQuestInfo

| | |
|---|---|
| id | `-20767` (int16; сборка 53972741) |
| направление | не определено (нет в записях, имя не говорит) |
| встречается внутри | [SeasonPassMissionInfoCommand](commands.md#seasonpassmissioninfocommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `dailyCount` | int32 BE (4 байта) | int | rotl 16 |  |
| 2 | `nextWeeklyUridium` | int32 BE (4 байта) | int | rotl 21 |  |
| 3 | `weeklyLeft` | int32 BE (4 байта) | int | rotl 1 |  |
| 4 | `nextDailyUridium` | int32 BE (4 байта) | int | rotl 22 |  |
| 5 | `dailyLeft` | int32 BE (4 байта) | int | rotl 17 |  |
| 6 | `weeklyCount` | int32 BE (4 байта) | int | rotl 15 |  |

<a id="removeminimapmark"></a>
### RemoveMinimapMark

| | |
|---|---|
| id | `-7412` (int16; сборка 53972741) |
| направление | не определено (нет в записях, имя не говорит) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `uid` | строка: u16 длина + UTF-8 | string |  |  |

<a id="reqdroneboostinfo"></a>
### ReqDroneBoostInfo

| | |
|---|---|
| id | `9152` (int16; сборка 53972741) |
| направление | не определено (нет в записях, имя не говорит) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело пустое: на проводе только `id:int16`.

<a id="setbonusinfo"></a>
### SetBonusInfo

| | |
|---|---|
| id | `-20827` (int16; сборка 53972741) |
| направление | не определено (нет в записях, имя не говорит) |
| встречается внутри | [HangarShipEquipmentInventoryItem](other.md#hangarshipequipmentinventoryitem) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `setBonusId` | int16 BE (2 байта) | short |  |  |
| 2 | `showValue` | массив: длина u8, элементы int32 BE (4 байта) | vector.<int> | rotl 27 |  |

<a id="shipdesignpack"></a>
### ShipDesignPack

| | |
|---|---|
| id | `2315` (int16; сборка 53972741) |
| направление | не определено (нет в записях, имя не говорит) |
| встречается внутри | [HangarShipsCommand](commands.md#hangarshipscommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `designList` | массив: длина u8, элементы строка: u16 длина + UTF-8 | vector.<string> |  |  |

<a id="shoplabelprompt"></a>
### ShopLabelPrompt

| | |
|---|---|
| id | `-5076` (int16; сборка 53972741) |
| направление | не определено (нет в записях, имя не говорит) |
| встречается внутри | [ShopItemListCommand](commands.md#shopitemlistcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `promptType` | int16 BE (2 байта) | short |  |  |
| 2 | `category` | строка: u16 длина + UTF-8 | string |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `PROMPTTYPE_PROMPT_NONE` | int | `0` |
| `PROMPTTYPE_PROMPT_DISCOUNTS` | int | `1` |
| `PROMPTTYPE_PROMPT_ACTIVITY` | int | `2` |
| `PROMPTTYPE_PROMPT_DISCOUNTS_AND_ACTIVITY` | int | `3` |
| `PROMPTTYPE__MAX` | int | `4` |

<a id="singledroneequipmentmsg"></a>
### SingleDroneEquipmentMsg

| | |
|---|---|
| id | `-15679` (int16; сборка 53972741) |
| направление | не определено (нет в записях, имя не говорит) |
| встречается внутри | [HangarDroneEquipmentMsg](other.md#hangardroneequipmentmsg) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `design` | массив: длина u8, элементы int32 BE (4 байта) | vector.<int> | rotl 1 |  |
| 2 | `repairValue` | строка: u16 длина + UTF-8 | string |  |  |
| 3 | `damage` | float32 BE (4 байта) | number |  |  |
| 4 | `shieldUpgradeLevel` | int32 BE (4 байта) | int | rotl 10 |  |
| 5 | `weaponBouns` | float32 BE (4 байта) | number |  |  |
| 6 | `shieldBouns` | float32 BE (4 байта) | number |  |  |
| 7 | `visual` | массив: длина u8, элементы int32 BE (4 байта) | vector.<int> | rotl 21 |  |
| 8 | `droneId` | int32 BE (4 байта) | int | rotl 2 |  |
| 9 | `position` | int32 BE (4 байта) | int | rotl 16 |  |
| 10 | `repairType` | строка: u16 длина + UTF-8 | string |  |  |
| 11 | `damageUpgradeLevel` | int32 BE (4 байта) | int | rotl 11 |  |
| 12 | `level` | int32 BE (4 байта) | int | rotl 2 |  |
| 13 | `defaults` | массив: длина u8, элементы int32 BE (4 байта) | vector.<int> | rotl 24 |  |
| 14 | `weaponEffect` | float32 BE (4 байта) | number |  |  |
| 15 | `shieldEffect` | float32 BE (4 байта) | number |  |  |

<a id="spacesearchsectorrewards"></a>
### SpaceSearchSectorRewards

| | |
|---|---|
| id | `29426` (int16; сборка 53972741) |
| направление | не определено (нет в записях, имя не говорит) |
| встречается внутри | [SpaceSearchSectorRewardsCommand](commands.md#spacesearchsectorrewardscommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `unlock` | bool (1 байт: 0/1) | boolean |  |  |
| 2 | `received` | bool (1 байт: 0/1) | boolean |  |  |
| 3 | `range` | int32 BE (4 байта) | int | rotl 10 |  |
| 4 | `count` | int32 BE (4 байта) | int | rotl 19 |  |

<a id="starmapstationinfo"></a>
### StarmapStationInfo

| | |
|---|---|
| id | `1151` (int16; сборка 53972741) |
| направление | не определено (нет в записях, имя не говорит) |
| встречается внутри | [StarmapStationCommand](commands.md#starmapstationcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `mapId` | int32 BE (4 байта) | int | rotl 3 |  |
| 2 | `xPositionPercentage` | int32 BE (4 байта) | int | rotl 7 |  |
| 3 | `yPositionPercentage` | int32 BE (4 байта) | int | rotl 30 |  |
| 4 | `status` | int16 BE (2 байта) | short |  |  |
| 5 | `lastChangedTimestamp` | float64 BE (8 байт) | number |  |  |
| 6 | `clanName` | строка: u16 длина + UTF-8 | string |  |  |
| 7 | `asteroidName` | строка: u16 длина + UTF-8 | string |  |  |
| 8 | `owningFaction` | модуль: int16 id + поля (0 — null) | factionmodule |  | [FactionModule](modules.md#factionmodule) |

Константы:

| имя | тип | значение |
|---|---|---|
| `STATIONSTATUS_ASTEROID` | int | `0` |
| `STATIONSTATUS_OWN_STATION` | int | `1` |
| `STATIONSTATUS_NEUTRAL_STATION` | int | `2` |
| `STATIONSTATUS_HOSTILE_STATION` | int | `3` |
| `STATIONSTATUS__MAX` | int | `4` |

<a id="stayinalive"></a>
### StayinAlive

| | |
|---|---|
| id | `25998` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 466 |
| в коде бота | `MirrorCapture` |

Тело пустое: на проводе только `id:int16`.

<a id="userkeybindingsupdate"></a>
### UserKeyBindingsUpdate

| | |
|---|---|
| id | `801` (int16; сборка 53972741) |
| направление | оба направления (наблюдалось) |
| в записях сессий | клиент→сервер 55, сервер→клиент 40 |
| в коде бота | `ClientProfile`, `StartupSequence` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `changedKeyBindings` | массив модулей: длина u8, у каждого int16 id + поля | vector.<userkeybindingsmodule> |  | элементы — [UserKeyBindingsModule](modules.md#userkeybindingsmodule) или наследники |
| 2 | `remove` | bool (1 байт: 0/1) | boolean |  |  |

<a id="xenoresonatorconfigresult"></a>
### XenoResonatorConfigResult

| | |
|---|---|
| id | `-17883` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 5 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `status` | int16 BE (2 байта) | short |  |  |
| 2 | `gems` | массив модулей: длина u8, у каждого int16 id + поля | vector.<xenoresonatorgemconfigmodule> |  | элементы — [XenoResonatorGemConfigModule](modules.md#xenoresonatorgemconfigmodule) или наследники |

Константы:

| имя | тип | значение |
|---|---|---|
| `STATUS_NONE` | int | `0` |
| `STATUS_SUCCESS` | int | `1` |
| `STATUS_SERVER_ERROR` | int | `2` |
| `STATUS__MAX` | int | `3` |

<a id="xenoresonatoreffect"></a>
### XenoResonatorEffect

| | |
|---|---|
| id | `-26645` (int16; сборка 53972741) |
| направление | не определено (нет в записях, имя не говорит) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело пустое: на проводе только `id:int16`.

Константы:

| имя | тип | значение |
|---|---|---|
| `EFFECT_NONE` | int | `0` |
| `EFFECT_EXPANSION` | int | `1` |
| `EFFECT_COLLAPSE` | int | `2` |
| `EFFECT_ETERNAL_NIGHT` | int | `3` |
| `EFFECT_AFTERSHOCK` | int | `4` |
| `EFFECT_STASIS` | int | `5` |
| `EFFECT_ADHESION` | int | `6` |
| `EFFECT_GRAVITY_RESISTANCE` | int | `7` |
| `EFFECT_ENTRY_BUFFER` | int | `8` |
| `EFFECT_FIELD_ADAPTATION` | int | `9` |
| `EFFECT_SLOW_RESISTANCE` | int | `10` |
| `EFFECT_DETACHMENT` | int | `11` |
| `EFFECT__MAX` | int | `12` |

<a id="xenoresonatoreffectresult"></a>
### XenoResonatorEffectResult

| | |
|---|---|
| id | `-19409` (int16; сборка 53972741) |
| направление | не определено (нет в записях, имя не говорит) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `effectLevel` | int32 BE (4 байта) | int | rotl 3 |  |
| 2 | `operation` | int16 BE (2 байта) | short |  |  |
| 3 | `itemId` | float64 BE (8 байт) | number |  |  |
| 4 | `status` | int16 BE (2 байта) | short |  |  |
| 5 | `effect` | int16 BE (2 байта) | int |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `STATUS_NONE` | int | `0` |
| `STATUS_SUCCESS` | int | `1` |
| `STATUS_INVALID_ITEM` | int | `2` |
| `STATUS_ITEM_NOT_MAX_LEVEL` | int | `3` |
| `STATUS_ITEM_EQUIPPED` | int | `4` |
| `STATUS_EFFECT_ALREADY_EXISTS` | int | `5` |
| `STATUS_EFFECT_NOT_FOUND` | int | `6` |
| `STATUS_INVALID_EFFECT` | int | `7` |
| `STATUS_EFFECT_MAX_LEVEL` | int | `8` |
| `STATUS_INSUFFICIENT_MATERIALS` | int | `9` |
| `STATUS_INVALID_OPERATION` | int | `10` |
| `STATUS_BUSY` | int | `11` |
| `STATUS_INTERNAL_ERROR` | int | `12` |
| `STATUS__MAX` | int | `13` |

<a id="xenoresonatorinventoryresult"></a>
### XenoResonatorInventoryResult

| | |
|---|---|
| id | `-7727` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 3 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `status` | int16 BE (2 байта) | short |  |  |
| 2 | `batchCount` | int32 BE (4 байта) | int | rotl 23 |  |
| 3 | `items` | массив модулей: длина u8, у каждого int16 id + поля | vector.<hangarshipequipmentinventoryitem> |  | элементы — [HangarShipEquipmentInventoryItem](other.md#hangarshipequipmentinventoryitem) или наследники |
| 4 | `batchIndex` | int32 BE (4 байта) | int | rotl 26 |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `STATUS_NONE` | int | `0` |
| `STATUS_SUCCESS` | int | `1` |
| `STATUS_BUSY` | int | `2` |
| `STATUS_SERVER_ERROR` | int | `3` |
| `STATUS__MAX` | int | `4` |

<a id="xenoresonatorupgraderesult"></a>
### XenoResonatorUpgradeResult

| | |
|---|---|
| id | `-29809` (int16; сборка 53972741) |
| направление | не определено (нет в записях, имя не говорит) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `consumedItemIds` | массив: длина u8, элементы float64 BE (8 байт) | vector.<number> |  |  |
| 2 | `oldLevel` | int32 BE (4 байта) | int | rotl 16 |  |
| 3 | `mainItemId` | float64 BE (8 байт) | number |  |  |
| 4 | `status` | int16 BE (2 байта) | short |  |  |
| 5 | `newLevel` | int32 BE (4 байта) | int | rotl 12 |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `STATUS_NONE` | int | `0` |
| `STATUS_SUCCESS` | int | `1` |
| `STATUS_FAILED` | int | `2` |
| `STATUS_INVALID_REQUEST` | int | `3` |
| `STATUS_BUSY` | int | `4` |
| `STATUS_SERVER_ERROR` | int | `5` |
| `STATUS__MAX` | int | `6` |

