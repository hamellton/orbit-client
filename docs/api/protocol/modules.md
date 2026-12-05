<!-- Сгенерировано tools/protocol_doc.py из reference/protocol/packets-2026-11-18.json (сборка клиента 53972741, 2026-11-18); не править руками. -->

# Модули — вложенные данные (*Module)

240 типов. Как читать: [README](README.md).

<a id="activeperkmodule"></a>
### ActivePerkModule

| | |
|---|---|
| id | `-21867` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [ActivePerkUpdateCommand](commands.md#activeperkupdatecommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `modifierValue` | float32 BE (4 байта) | number |  |  |
| 2 | `perkTypeId` | строка: u16 длина + UTF-8 | string |  |  |

<a id="activitymodule"></a>
### ActivityModule

| | |
|---|---|
| id | `-18816` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| родитель | [PlayerAttributeModule](modules.md#playerattributemodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [PlayerAttributeModule](modules.md#playerattributemodule) |
| 2 | `active` | bool (1 байт: 0/1) | boolean |  |  |

<a id="alignmentmodule"></a>
### AlignmentModule

| | |
|---|---|
| id | `152` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [DisplayOfferCommand](commands.md#displayoffercommand), [UILayerAdvertisementCommand](commands.md#uilayeradvertisementcommand), [UIWindowCreateCommand](commands.md#uiwindowcreatecommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `alignmentValue` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `ALIGNMENT_NORTH` | int | `0` |
| `ALIGNMENT_NORT_EAST` | int | `1` |
| `ALIGNMENT_EAST` | int | `2` |
| `ALIGNMENT_SOUTH_EAST` | int | `3` |
| `ALIGNMENT_SOUTH` | int | `4` |
| `ALIGNMENT_SOUTH_WEST` | int | `5` |
| `ALIGNMENT_WEST` | int | `6` |
| `ALIGNMENT_NORTH_WEST` | int | `7` |
| `ALIGNMENT_CENTER` | int | `8` |
| `ALIGNMENT__MAX` | int | `9` |

<a id="ammunitiontypemodule"></a>
### AmmunitionTypeModule

| | |
|---|---|
| id | `38` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [AmmunitionBuyCommand](commands.md#ammunitionbuycommand), [AmmunitionBuyRequest](requests.md#ammunitionbuyrequest), [AmmunitionPrizeItem](other.md#ammunitionprizeitem), [HellstormAttackCommand](commands.md#hellstormattackcommand), [LMCollectAmmunitionCommand](commands.md#lmcollectammunitioncommand), [SettingsOldFlashCommand](commands.md#settingsoldflashcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `typeValue` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `AMMUNITIONTYPE_ROCKET` | int | `0` |
| `AMMUNITIONTYPE_TORPEDO` | int | `1` |
| `AMMUNITIONTYPE_WIZARD` | int | `2` |
| `AMMUNITIONTYPE_PRANK` | int | `3` |
| `AMMUNITIONTYPE_BATTERY` | int | `4` |
| `AMMUNITIONTYPE_FIREWORK` | int | `5` |
| `AMMUNITIONTYPE_FIREWORK_1` | int | `6` |
| `AMMUNITIONTYPE_FIREWORK_2` | int | `7` |
| `AMMUNITIONTYPE_FIREWORK_3` | int | `8` |
| `AMMUNITIONTYPE_MINE` | int | `9` |
| `AMMUNITIONTYPE_MINE_EMP` | int | `10` |
| `AMMUNITIONTYPE_MINE_SAB` | int | `11` |
| `AMMUNITIONTYPE_MINE_DD` | int | `12` |
| `AMMUNITIONTYPE_MINE_SL` | int | `13` |
| `AMMUNITIONTYPE_SMARTBOMB` | int | `14` |
| `AMMUNITIONTYPE_INSTANT_SHIELD` | int | `15` |
| `AMMUNITIONTYPE_PLASMA` | int | `16` |
| `AMMUNITIONTYPE_EMP` | int | `17` |
| `AMMUNITIONTYPE_LASER_AMMO` | int | `18` |
| `AMMUNITIONTYPE_ROCKET_AMMO` | int | `19` |
| `AMMUNITIONTYPE_RSB` | int | `20` |
| `AMMUNITIONTYPE_HELLSTORM` | int | `21` |
| `AMMUNITIONTYPE_UBER_ROCKET` | int | `22` |
| `AMMUNITIONTYPE_ECO_ROCKET` | int | `23` |
| `AMMUNITIONTYPE_SAR01` | int | `24` |
| `AMMUNITIONTYPE_SAR02` | int | `25` |
| `AMMUNITIONTYPE_X1` | int | `26` |
| `AMMUNITIONTYPE_X2` | int | `27` |
| `AMMUNITIONTYPE_X3` | int | `28` |
| `AMMUNITIONTYPE_X4` | int | `29` |
| `AMMUNITIONTYPE_SAB` | int | `30` |
| `AMMUNITIONTYPE_CBO` | int | `31` |
| `AMMUNITIONTYPE_R310` | int | `32` |
| `AMMUNITIONTYPE_PLT2026` | int | `33` |
| `AMMUNITIONTYPE_PLT2021` | int | `34` |
| `AMMUNITIONTYPE_PLT3030` | int | `35` |
| `AMMUNITIONTYPE_BDR1211` | int | `36` |
| `AMMUNITIONTYPE_RB214` | int | `37` |
| `AMMUNITIONTYPE_DECELERATION` | int | `38` |
| `AMMUNITIONTYPE_CBR` | int | `39` |
| `AMMUNITIONTYPE_HITAC_LASER` | int | `40` |
| `AMMUNITIONTYPE_JOB100` | int | `41` |
| `AMMUNITIONTYPE_BDR1212` | int | `42` |
| `AMMUNITIONTYPE_FIREWORK_COM` | int | `43` |
| `AMMUNITIONTYPE_FIREWORK_RZ` | int | `44` |
| `AMMUNITIONTYPE_RIC3` | int | `45` |
| `AMMUNITIONTYPE_PIR_100` | int | `46` |
| `AMMUNITIONTYPE_K300M` | int | `47` |
| `AMMUNITIONTYPE_OBR_100` | int | `48` |
| `AMMUNITIONTYPE__MAX` | int | `49` |

<a id="apotheosisrankingentrymodule"></a>
### ApotheosisRankingEntryModule

| | |
|---|---|
| id | `32228` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [ApotheosisProgressCommand](commands.md#apotheosisprogresscommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `damage` | float64 BE (8 байт) | number |  |  |
| 2 | `userId` | float64 BE (8 байт) | number |  |  |
| 3 | `rewards` | массив модулей: длина u8, у каждого int16 id + поля | vector.<rewardmodule> |  | элементы — [RewardModule](modules.md#rewardmodule) или наследники |
| 4 | `name` | строка: u16 длина + UTF-8 | string |  |  |

<a id="apotheosisrewardmodule"></a>
### ApotheosisRewardModule

| | |
|---|---|
| id | `-25541` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [ApotheosisProgressCommand](commands.md#apotheosisprogresscommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `claimedCount` | int32 BE (4 байта) | int | rotl 16 |  |
| 2 | `rewards` | массив модулей: длина u8, у каждого int16 id + поля | vector.<lootprobabilitymodule> |  | элементы — [LootProbabilityModule](modules.md#lootprobabilitymodule) или наследники |
| 3 | `weeklyLimit` | int32 BE (4 байта) | int | rotl 21 |  |

<a id="arenamatchresultmodule"></a>
### ArenaMatchResultModule

| | |
|---|---|
| id | `16810` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| наследники | [JackpotArenaMatchResultModule](modules.md#jackpotarenamatchresultmodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `damageDealt` | int32 BE (4 байта) | int | rotl 12 |  |
| 2 | `damageRecieved` | int32 BE (4 байта) | int | rotl 22 |  |
| 3 | `playerName` | строка: u16 длина + UTF-8 | string |  |  |
| 4 | `durationInSeconds` | int32 BE (4 байта) | int | rotl 25 |  |
| 5 | `peakDamage` | int32 BE (4 байта) | int | rotl 19 |  |

<a id="assemblyrecipeavailablestatusmodule"></a>
### AssemblyRecipeAvailableStatusModule

| | |
|---|---|
| id | `-20436` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| родитель | [AssemblyRecipeStatusModule](modules.md#assemblyrecipestatusmodule) |
| в записях сессий | не встречался |
| в коде бота | `World` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [AssemblyRecipeStatusModule](modules.md#assemblyrecipestatusmodule) |
| 2 | `currentBuildCount` | int32 BE (4 байта) | int | rotl 2 |  |
| 3 | `isNew` | bool (1 байт: 0/1) | boolean |  |  |

<a id="assemblyrecipebuildstatusmodule"></a>
### AssemblyRecipeBuildStatusModule

| | |
|---|---|
| id | `-1863` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| родитель | [AssemblyRecipeStatusModule](modules.md#assemblyrecipestatusmodule) |
| в записях сессий | не встречался |
| в коде бота | `World` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [AssemblyRecipeStatusModule](modules.md#assemblyrecipestatusmodule) |
| 2 | `remainingTimeMillis` | float64 BE (8 байт) | number |  |  |
| 3 | `buildAmount` | float64 BE (8 байт) | number |  |  |
| 4 | `prevBuildCount` | int32 BE (4 байта) | int | rotl 23 |  |

<a id="assemblyrecipecontentmodule"></a>
### AssemblyRecipeContentModule

| | |
|---|---|
| id | `21945` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 139 |
| в коде бота | `World`, `WorldSnapshot` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `recipes` | массив модулей: длина int16, у каждого int16 id + поля | vector.<assemblyrecipemodule> |  | элементы — [AssemblyRecipeModule](modules.md#assemblyrecipemodule) или наследники |

<a id="assemblyrecipekeymodule"></a>
### AssemblyRecipeKeyModule

| | |
|---|---|
| id | `-13656` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [AssemblyRecipeRemoveCommand](commands.md#assemblyreciperemovecommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `lootId` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `targetId` | float64 BE (8 байт) | number |  |  |

<a id="assemblyrecipemodule"></a>
### AssemblyRecipeModule

| | |
|---|---|
| id | `-5435` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [AssemblyRecipeContentModule](modules.md#assemblyrecipecontentmodule) |
| в записях сессий | не встречался |
| в коде бота | `World` |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `status` | модуль: int16 id + поля (0 — null) | assemblyrecipestatusmodule |  | [AssemblyRecipeStatusModule](modules.md#assemblyrecipestatusmodule) |
| 2 | `type` | модуль: int16 id + поля (0 — null) | assemblyrecipetypemodule |  | [AssemblyRecipeTypeModule](modules.md#assemblyrecipetypemodule) |
| 3 | `recipeLootId` | строка: u16 длина + UTF-8 | string |  |  |
| 4 | `targetItemId` | float64 BE (8 байт) | number |  |  |

<a id="assemblyrecipereadytocollectstatusmodule"></a>
### AssemblyRecipeReadyToCollectStatusModule

| | |
|---|---|
| id | `-27328` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| родитель | [AssemblyRecipeStatusModule](modules.md#assemblyrecipestatusmodule) |
| в записях сессий | не встречался |
| в коде бота | `World` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [AssemblyRecipeStatusModule](modules.md#assemblyrecipestatusmodule) |
| 2 | `buildAmount` | float64 BE (8 байт) | number |  |  |
| 3 | `prevBuildCount` | int32 BE (4 байта) | int | rotl 12 |  |

<a id="assemblyreciperegulartypemodule"></a>
### AssemblyRecipeRegularTypeModule

| | |
|---|---|
| id | `31687` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| родитель | [AssemblyRecipeTypeModule](modules.md#assemblyrecipetypemodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [AssemblyRecipeTypeModule](modules.md#assemblyrecipetypemodule) |

<a id="assemblyrecipestatusmodule"></a>
### AssemblyRecipeStatusModule

| | |
|---|---|
| id | `11073` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| наследники | [AssemblyRecipeAvailableStatusModule](modules.md#assemblyrecipeavailablestatusmodule), [AssemblyRecipeBuildStatusModule](modules.md#assemblyrecipebuildstatusmodule), [AssemblyRecipeReadyToCollectStatusModule](modules.md#assemblyrecipereadytocollectstatusmodule), [AssemblyRecipeUnavailableStatusModule](modules.md#assemblyrecipeunavailablestatusmodule) |
| встречается внутри | [AssemblyRecipeModule](modules.md#assemblyrecipemodule), [AssemblyRecipeStatusUpdateCommand](commands.md#assemblyrecipestatusupdatecommand) |
| в записях сессий | не встречался |
| в коде бота | `World` |

Тело пустое: на проводе только `id:int16`.

<a id="assemblyrecipetemporarytypemodule"></a>
### AssemblyRecipeTemporaryTypeModule

| | |
|---|---|
| id | `-26702` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| родитель | [AssemblyRecipeTypeModule](modules.md#assemblyrecipetypemodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [AssemblyRecipeTypeModule](modules.md#assemblyrecipetypemodule) |
| 2 | `remainingTimeMillis` | float64 BE (8 байт) | number |  |  |

<a id="assemblyrecipetypemodule"></a>
### AssemblyRecipeTypeModule

| | |
|---|---|
| id | `-2605` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| наследники | [AssemblyRecipeRegularTypeModule](modules.md#assemblyreciperegulartypemodule), [AssemblyRecipeTemporaryTypeModule](modules.md#assemblyrecipetemporarytypemodule) |
| встречается внутри | [AssemblyRecipeModule](modules.md#assemblyrecipemodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело пустое: на проводе только `id:int16`.

<a id="assemblyrecipeunavailablestatusmodule"></a>
### AssemblyRecipeUnavailableStatusModule

| | |
|---|---|
| id | `9638` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| родитель | [AssemblyRecipeStatusModule](modules.md#assemblyrecipestatusmodule) |
| в записях сессий | не встречался |
| в коде бота | `World` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [AssemblyRecipeStatusModule](modules.md#assemblyrecipestatusmodule) |
| 2 | `type` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `RECIPEUNAVAILABLETYPE_ALREADY_OWNS_ITEM_MAX_AMOUNT` | int | `0` |
| `RECIPEUNAVAILABLETYPE_ALREADY_USED_RECIPE` | int | `1` |
| `RECIPEUNAVAILABLETYPE_ALREADY_USED_RECIPE_LIMIT` | int | `2` |
| `RECIPEUNAVAILABLETYPE__MAX` | int | `3` |

<a id="assemblywindowsettingsmodule"></a>
### AssemblyWindowSettingsModule

| | |
|---|---|
| id | `-376` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| встречается внутри | [AssemblySetFilterRequest](requests.md#assemblysetfilterrequest) |
| в записях сессий | клиент→сервер 0, сервер→клиент 96 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `filterType` | int16 BE (2 байта) | short |  |  |
| 2 | `assemblyItemFilters` | массив: длина u8, элементы строка: u16 длина + UTF-8 | vector.<string> |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `FILTERTYPE_ASSEMBLY` | int | `0` |
| `FILTERTYPE_UPGRADE` | int | `1` |
| `FILTERTYPE_DISASSEMBLY` | int | `2` |
| `FILTERTYPE__MAX` | int | `3` |

<a id="assetinformationmodule"></a>
### AssetInformationModule

| | |
|---|---|
| id | `-1871` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| наследники | [InstantRepairAssetInformationModule](modules.md#instantrepairassetinformationmodule) |
| встречается внутри | [MapAssetActionAvailableCommand](commands.md#mapassetactionavailablecommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело пустое: на проводе только `id:int16`.

<a id="assettypemodule"></a>
### AssetTypeModule

| | |
|---|---|
| id | `146` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [AssetCreateCommand](commands.md#assetcreatecommand), [AssetInfoCommand](commands.md#assetinfocommand), [AssetRemoveCommand](commands.md#assetremovecommand), [MapAssetAddBillboardCommand](commands.md#mapassetaddbillboardcommand) |
| в записях сессий | не встречался |
| в коде бота | `CloakCare`, `MapFeatures`, `Offenders`, `PathFinder`, `QuestModule`, `SafePlaces`, `World`, `WorldSnapshot` |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `typeValue` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `ASSETTYPE_BOXTYPE_FROM_SHIP_BLOCKED` | int | `0` |
| `ASSETTYPE_BOXTYPE_FROM_SHIP` | int | `1` |
| `ASSETTYPE_BOXTYPE_BONUS_BOX` | int | `2` |
| `ASSETTYPE_BOXTYPE_ALIEN_EGG` | int | `3` |
| `ASSETTYPE_BOXTYPE_UNIQUE_COLLECTABLE` | int | `4` |
| `ASSETTYPE_BOXTYPE_GIANT_PUMPKIN` | int | `5` |
| `ASSETTYPE_BOXTYPE_MINI_PUMPKIN` | int | `6` |
| `ASSETTYPE_BOXTYPE_TURKEY` | int | `7` |
| `ASSETTYPE_BOXTYPE_STAR_BIG` | int | `8` |
| `ASSETTYPE_BOXTYPE_STAR_SMALL` | int | `9` |
| `ASSETTYPE_BOXTYPE_FLOWER` | int | `10` |
| `ASSETTYPE_BOXTYPE_ITALY` | int | `11` |
| `ASSETTYPE_BOXTYPE_FROM_SPACEBALL` | int | `12` |
| `ASSETTYPE_BOXTYPE_VUELTA_TSHIRT` | int | `13` |
| `ASSETTYPE_BOXTYPE_CRESCENT_STAR` | int | `14` |
| `ASSETTYPE_BOXTYPE_INDEPENDANCE_POLAND` | int | `15` |
| `ASSETTYPE_BOXTYPE_GIFT_BOX` | int | `16` |
| `ASSETTYPE_BOXTYPE_CARNIVAL` | int | `17` |
| `ASSETTYPE_BOXTYPE_FUELCAN` | int | `18` |
| `ASSETTYPE_BOXTYPE_SUMMERGAMES_2011` | int | `19` |
| `ASSETTYPE_BOXTYPE_PIRATE_BOOTY` | int | `20` |
| `ASSETTYPE_BEACON_MMO_FOR_EIC` | int | `21` |
| `ASSETTYPE_BEACON_MMO_FOR_VRU` | int | `22` |
| `ASSETTYPE_BEACON_EIC_FOR_MMO` | int | `23` |
| `ASSETTYPE_BEACON_EIC_FOR_VRU` | int | `24` |
| `ASSETTYPE_BEACON_VRU_FOR_MMO` | int | `25` |
| `ASSETTYPE_BEACON_VRU_FOR_EIC` | int | `26` |
| `ASSETTYPE_FIREWORK_SIZE_SMALL` | int | `27` |
| `ASSETTYPE_FIREWORK_SIZE_MEDIUM` | int | `28` |
| `ASSETTYPE_FIREWORK_SIZE_LARGE` | int | `29` |
| `ASSETTYPE_BILLBOARD_ASTEROID` | int | `30` |
| `ASSETTYPE_RELAY_STATION` | int | `31` |
| `ASSETTYPE_WRECK` | int | `32` |
| `ASSETTYPE_HEALING_POD` | int | `33` |
| `ASSETTYPE_QUESTGIVER` | int | `34` |
| `ASSETTYPE_ASTEROID` | int | `35` |
| `ASSETTYPE_BATTLESTATION` | int | `36` |
| `ASSETTYPE_SATELLITE` | int | `37` |
| `ASSETTYPE_BOOSTER_STATION` | int | `38` |
| `ASSETTYPE_GENERIC_SHIP` | int | `39` |
| `ASSETTYPE_SECTOR_CONTROL_EXIT_POINT` | int | `40` |
| `ASSETTYPE_SECTOR_CONTROL_SECTOR_ZONE` | int | `41` |
| `ASSETTYPE_SECTOR_CONTROL_BATTLEMASTER` | int | `42` |
| `ASSETTYPE_TEAMDEATHMATCH_BATTLEMASTER` | int | `43` |
| `ASSETTYPE_TEAMDEATHMATCH_EXIT_POINT` | int | `44` |
| `ASSETTYPE_BUFF_CAPSULE` | int | `45` |
| `ASSETTYPE_COMPANY_HQ_HOME` | int | `46` |
| `ASSETTYPE_COMPANY_HQ_OUTPOST` | int | `47` |
| `ASSETTYPE_HANGAR_HOME` | int | `48` |
| `ASSETTYPE_HANGAR_OUTPOST` | int | `49` |
| `ASSETTYPE_ORE_TRADE_HOME` | int | `50` |
| `ASSETTYPE_ORE_TRADE_OUTPOST` | int | `51` |
| `ASSETTYPE_ORE_TRADE_INVISIBLE` | int | `52` |
| `ASSETTYPE_INSTANT_REPAIR_HOME` | int | `53` |
| `ASSETTYPE_INSTANT_REPAIR_OUTPOST` | int | `54` |
| `ASSETTYPE_STATION_TURRET_SMALL_HOME` | int | `55` |
| `ASSETTYPE_STATION_TURRET_SMALL_OUTPOST` | int | `56` |
| `ASSETTYPE_STATION_TURRET_LARGE_HOME` | int | `57` |
| `ASSETTYPE_STATION_TURRET_LARGE_OUTPOST` | int | `58` |
| `ASSETTYPE_PLAGUE_EXPLODING_RANGE` | int | `59` |
| `ASSETTYPE_NPC_BEACON` | int | `60` |
| `ASSETTYPE_BURNING_TRAIL` | int | `61` |
| `ASSETTYPE_GOP_GENERATOR` | int | `62` |
| `ASSETTYPE_GOP_GENERATOR_GREEN` | int | `63` |
| `ASSETTYPE_GOP_GENERATOR_RED` | int | `64` |
| `ASSETTYPE_GOP_MINE` | int | `65` |
| `ASSETTYPE_WAR_GAME_BATTLEMASTER` | int | `66` |
| `ASSETTYPE_WAR_GAME_EXIT_POINT` | int | `67` |
| `ASSETTYPE_PAYLOAD_BOX_NODE` | int | `68` |
| `ASSETTYPE_SPRAY` | int | `69` |
| `ASSETTYPE_PET_MEGA_MINE` | int | `70` |
| `ASSETTYPE_PET_HP_BEACON` | int | `71` |
| `ASSETTYPE_PET_COMBAT_BEACON` | int | `72` |
| `ASSETTYPE_NOXIOUS_NEBULA` | int | `73` |
| `ASSETTYPE_EXPEDITION_HOME` | int | `74` |
| `ASSETTYPE__MAX` | int | `75` |

<a id="attacktypemodule"></a>
### AttackTypeModule

| | |
|---|---|
| id | `27` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [AttackHitCommand](commands.md#attackhitcommand), [AttackHitNoLockCommand](commands.md#attackhitnolockcommand), [AttackMissedCommand](commands.md#attackmissedcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `attackTypeValue` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `ATTACKTYPE_ROCKET` | int | `0` |
| `ATTACKTYPE_LASER` | int | `1` |
| `ATTACKTYPE_MINE` | int | `2` |
| `ATTACKTYPE_RADIATION` | int | `3` |
| `ATTACKTYPE_PLASMA` | int | `4` |
| `ATTACKTYPE_ECI` | int | `5` |
| `ATTACKTYPE_SL` | int | `6` |
| `ATTACKTYPE_CID` | int | `7` |
| `ATTACKTYPE_SINGULARITY` | int | `8` |
| `ATTACKTYPE_KAMIKAZE` | int | `9` |
| `ATTACKTYPE_REPAIR` | int | `10` |
| `ATTACKTYPE_DECELERATION` | int | `11` |
| `ATTACKTYPE_SHIELD_ABSORBER_ROCKET_CREDITS` | int | `12` |
| `ATTACKTYPE_SHIELD_ABSORBER_ROCKET_URIDIUM` | int | `13` |
| `ATTACKTYPE_STICKY_BOMB` | int | `14` |
| `ATTACKTYPE_POLARITY` | int | `15` |
| `ATTACKTYPE_INCINERATE` | int | `16` |
| `ATTACKTYPE_SPREAD` | int | `17` |
| `ATTACKTYPE_SLOW_AND_BLIND_ATTACK` | int | `18` |
| `ATTACKTYPE_HEAT_RELEASE` | int | `19` |
| `ATTACKTYPE_MULTIPLE_ROCKET` | int | `20` |
| `ATTACKTYPE_CANNON` | int | `21` |
| `ATTACKTYPE_DRIVE` | int | `22` |
| `ATTACKTYPE__MAX` | int | `23` |

<a id="audiosettingsmodule"></a>
### AudioSettingsModule

| | |
|---|---|
| id | `271` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [UserSettingsCommand](commands.md#usersettingscommand) |
| в записях сессий | не встречался |
| в коде бота | `StartupSequence` |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `notSet` | bool (1 байт: 0/1) | boolean |  |  |
| 2 | `sound` | int32 BE (4 байта) | int | rotl 14 |  |
| 3 | `music` | int32 BE (4 байта) | int | rotl 3 |  |
| 4 | `voice` | int32 BE (4 байта) | int | rotl 29 |  |
| 5 | `playCombatMusic` | bool (1 байт: 0/1) | boolean |  |  |

<a id="battlepasskeyexchangelootmodule"></a>
### BattlePassKeyExchangeLootModule

| | |
|---|---|
| id | `11465` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [BattlePassKeyExchangeRewardModule](modules.md#battlepasskeyexchangerewardmodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `lootId` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `amount` | int32 BE (4 байта) | int | rotl 23 |  |

<a id="battlepasskeyexchangerewardmodule"></a>
### BattlePassKeyExchangeRewardModule

| | |
|---|---|
| id | `-29959` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [BattlePassKeyExchangeInfoCommand](commands.md#battlepasskeyexchangeinfocommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `claimCount` | int32 BE (4 байта) | int | rotl 26 |  |
| 2 | `limit` | int32 BE (4 байта) | int | rotl 6 |  |
| 3 | `listOfloot` | массив модулей: длина u8, у каждого int16 id + поля | vector.<battlepasskeyexchangelootmodule> |  | элементы — [BattlePassKeyExchangeLootModule](modules.md#battlepasskeyexchangelootmodule) или наследники |
| 4 | `cost` | int32 BE (4 байта) | int | rotl 8 |  |
| 5 | `exchangeReward` | строка: u16 длина + UTF-8 | string |  |  |
| 6 | `priority` | int32 BE (4 байта) | int | rotl 19 |  |
| 7 | `isSpecial` | bool (1 байт: 0/1) | boolean |  |  |

<a id="battlepassquestmodule"></a>
### BattlePassQuestModule

| | |
|---|---|
| id | `-17497` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [BattlePassInfoCommand](commands.md#battlepassinfocommand) |
| в записях сессий | не встречался |
| в коде бота | `QuestBook` |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `acceptabilityStatus` | модуль: int16 id + поля (0 — null) | questacceptabilitystatusmodule |  | [QuestAcceptabilityStatusModule](modules.md#questacceptabilitystatusmodule) |
| 2 | `questDefinition` | модуль: int16 id + поля (0 — null) | questdefinitionmodule |  | [QuestDefinitionModule](modules.md#questdefinitionmodule) |

<a id="battlepasswindowsettingsmodule"></a>
### BattlePassWindowSettingsModule

| | |
|---|---|
| id | `15508` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| встречается внутри | [BattlePassSetFilterRequest](requests.md#battlepasssetfilterrequest) |
| в записях сессий | клиент→сервер 0, сервер→клиент 8 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `battlePassItemFilters` | массив: длина u8, элементы строка: u16 длина + UTF-8 | vector.<string> |  |  |

<a id="boostedattributetypemodule"></a>
### BoostedAttributeTypeModule

| | |
|---|---|
| id | `1311` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [SectorControlBonusCommand](commands.md#sectorcontrolbonuscommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `typeValue` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `ATTRIBUTETYPE_EP` | int | `0` |
| `ATTRIBUTETYPE_HONOUR` | int | `1` |
| `ATTRIBUTETYPE_DAMAGE` | int | `2` |
| `ATTRIBUTETYPE_SHIELD` | int | `3` |
| `ATTRIBUTETYPE_REPAIR` | int | `4` |
| `ATTRIBUTETYPE_SHIELDRECHARGE` | int | `5` |
| `ATTRIBUTETYPE_RESOURCE` | int | `6` |
| `ATTRIBUTETYPE_MAXHP` | int | `7` |
| `ATTRIBUTETYPE_ABILITY_COOLDOWN` | int | `8` |
| `ATTRIBUTETYPE_BONUSBOXES` | int | `9` |
| `ATTRIBUTETYPE_QUESTREWARD` | int | `10` |
| `ATTRIBUTETYPE_CHANCE` | int | `11` |
| `ATTRIBUTETYPE_NEWRESOURCE` | int | `12` |
| `ATTRIBUTETYPE__MAX` | int | `13` |

<a id="boosterbattlestationdetailmodule"></a>
### BoosterBattleStationDetailModule

| | |
|---|---|
| id | `15988` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| родитель | [BoosterDetailModule](modules.md#boosterdetailmodule) |
| в записях сессий | не встречался |
| в коде бота | `World` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [BoosterDetailModule](modules.md#boosterdetailmodule) |
| 2 | `percentage` | float32 BE (4 байта) | number |  |  |

<a id="boosterdetailmodule"></a>
### BoosterDetailModule

| | |
|---|---|
| id | `-28690` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| наследники | [BoosterBattleStationDetailModule](modules.md#boosterbattlestationdetailmodule), [BoosterEquipmentDetailModule](modules.md#boosterequipmentdetailmodule), [BoosterPlayerDetailModule](modules.md#boosterplayerdetailmodule), [BoosterSharedDetailModule](modules.md#boostershareddetailmodule) |
| встречается внутри | [AttributeBoosterUpdateCommand](commands.md#attributeboosterupdatecommand) |
| в записях сессий | не встречался |
| в коде бота | `World` |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `lootId` | строка: u16 длина + UTF-8 | string |  |  |

<a id="boosterequipmentdetailmodule"></a>
### BoosterEquipmentDetailModule

| | |
|---|---|
| id | `26000` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| родитель | [BoosterDetailModule](modules.md#boosterdetailmodule) |
| в записях сессий | не встречался |
| в коде бота | `World` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [BoosterDetailModule](modules.md#boosterdetailmodule) |
| 2 | `amount` | int32 BE (4 байта) | int | rotl 5 |  |

<a id="boosterplayerdetailmodule"></a>
### BoosterPlayerDetailModule

| | |
|---|---|
| id | `-11579` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| родитель | [BoosterDetailModule](modules.md#boosterdetailmodule) |
| в записях сессий | не встречался |
| в коде бота | `World` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [BoosterDetailModule](modules.md#boosterdetailmodule) |
| 2 | `secondsLeft` | int32 BE (4 байта) | int | rotl 22 |  |

<a id="boostershareddetailmodule"></a>
### BoosterSharedDetailModule

| | |
|---|---|
| id | `-21017` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| родитель | [BoosterDetailModule](modules.md#boosterdetailmodule) |
| в записях сессий | не встречался |
| в коде бота | `World` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [BoosterDetailModule](modules.md#boosterdetailmodule) |
| 2 | `numberOfBoosters` | int32 BE (4 байта) | int | rotl 30 |  |

<a id="boosterupdatemodule"></a>
### BoosterUpdateModule

| | |
|---|---|
| id | `100` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [AttributeBoosterUpdateCommand](commands.md#attributeboosterupdatecommand) |
| в записях сессий | не встречался |
| в коде бота | `Hud` |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `attributeType` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `value` | float32 BE (4 байта) | number |  |  |

<a id="buttonidmodule"></a>
### ButtonIDModule

| | |
|---|---|
| id | `124` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [UIButtonActionModule](modules.md#uibuttonactionmodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `idValue` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `BUTTONID_LASER_x1` | int | `0` |
| `BUTTONID_LASER_x2` | int | `1` |
| `BUTTONID_LASER_x3` | int | `2` |
| `BUTTONID_LASER_x4` | int | `3` |
| `BUTTONID_LASER_SAB` | int | `4` |
| `BUTTONID_LASER_RSB` | int | `5` |
| `BUTTONID_ROCKET_1` | int | `6` |
| `BUTTONID_ROCKET_2` | int | `7` |
| `BUTTONID_ROCKET_3` | int | `8` |
| `BUTTONID_WIZARD` | int | `9` |
| `BUTTONID_PLASMA` | int | `10` |
| `BUTTONID_DECELERATION_ROCKET` | int | `11` |
| `BUTTONID_EMP` | int | `12` |
| `BUTTONID_MINE_ACM` | int | `13` |
| `BUTTONID_MINE_EMP` | int | `14` |
| `BUTTONID_MINE_SAB` | int | `15` |
| `BUTTONID_MINE_DD` | int | `16` |
| `BUTTONID_ROCKET_LAUNCHER` | int | `17` |
| `BUTTONID_HELLSTORM_01` | int | `18` |
| `BUTTONID_UBR_100` | int | `19` |
| `BUTTONID_ECO_10` | int | `20` |
| `BUTTONID_CPU_DRONE_REPAIR` | int | `21` |
| `BUTTONID_CPU_AIM` | int | `22` |
| `BUTTONID_CPU_AROL` | int | `23` |
| `BUTTONID_CPU_CLOAK` | int | `24` |
| `BUTTONID_CPU_JUMP` | int | `25` |
| `BUTTONID_CPU_REPAIR_ROBOT` | int | `26` |
| `BUTTONID_CPU_HM7` | int | `27` |
| `BUTTONID_CPU_AMMOBUY` | int | `28` |
| `BUTTONID_JUMP` | int | `29` |
| `BUTTONID_FAST_REPAIR` | int | `30` |
| `BUTTONID_LOGOUT` | int | `31` |
| `BUTTONID_MENU_LASER` | int | `32` |
| `BUTTONID_MENU_ROCKET` | int | `33` |
| `BUTTONID_MENU_EXPLOSIVES` | int | `34` |
| `BUTTONID_MENU_CPU` | int | `35` |
| `BUTTONID_MENU_EXTRAS` | int | `36` |
| `BUTTONID_MENU_TECHS` | int | `37` |
| `BUTTONID_MENU_SKILLS` | int | `38` |
| `BUTTONID__MAX` | int | `39` |

<a id="cannonunstablemodulemodule"></a>
### CannonUnstableModuleModule

| | |
|---|---|
| id | `-27749` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| родитель | [UnstableModuleModule](modules.md#unstablemodulemodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [UnstableModuleModule](modules.md#unstablemodulemodule) |
| 2 | `upgradeLevel` | int32 BE (4 байта) | int | rotl 6 |  |
| 3 | `upgradeReturns` | массив модулей: длина u8, у каждого int16 id + поля | vector.<lootmodule> |  | элементы — [LootModule](modules.md#lootmodule) или наследники |

<a id="captchaboxmodule"></a>
### CaptchaBoxModule

| | |
|---|---|
| id | `11432` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `index` | int32 BE (4 байта) | int | rotl 26 |  |
| 2 | `boxType` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `EBOXTYPE_BLACK` | int | `0` |
| `EBOXTYPE_RED` | int | `1` |
| `EBOXTYPE__MAX` | int | `2` |

<a id="ccabstractrangemodule"></a>
### CCAbstractRangeModule

| | |
|---|---|
| id | `22847` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| наследники | [CCBooleanRangeModule](modules.md#ccbooleanrangemodule), [CCDateRangeModule](modules.md#ccdaterangemodule), [CCListRangeModule](modules.md#cclistrangemodule), [CCNumericRangeModule](modules.md#ccnumericrangemodule) |
| встречается внутри | [CCAttributeModule](modules.md#ccattributemodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело пустое: на проводе только `id:int16`.

<a id="ccattributemodule"></a>
### CCAttributeModule

| | |
|---|---|
| id | `-27632` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [CCAttributeModule](modules.md#ccattributemodule), [CCommandModule](modules.md#ccommandmodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `singleAttributeSelection` | bool (1 байт: 0/1) | boolean |  |  |
| 2 | `subAttributes` | массив модулей: длина int16, у каждого int16 id + поля | vector.<ccattributemodule> |  | элементы — [CCAttributeModule](modules.md#ccattributemodule) или наследники |
| 3 | `toolTip` | строка: u16 длина + UTF-8 | string |  |  |
| 4 | `name` | строка: u16 длина + UTF-8 | string |  |  |
| 5 | `range` | модуль: int16 id + поля (0 — null) | ccabstractrangemodule |  | [CCAbstractRangeModule](modules.md#ccabstractrangemodule) |

<a id="ccbooleanrangemodule"></a>
### CCBooleanRangeModule

| | |
|---|---|
| id | `10199` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| родитель | [CCAbstractRangeModule](modules.md#ccabstractrangemodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [CCAbstractRangeModule](modules.md#ccabstractrangemodule) |

<a id="ccbooleanvaluemodule"></a>
### CCBooleanValueModule

| | |
|---|---|
| id | `-17251` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| родитель | [CCValueModule](modules.md#ccvaluemodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [CCValueModule](modules.md#ccvaluemodule) |
| 2 | `value` | bool (1 байт: 0/1) | boolean |  |  |

<a id="cccooldownvaluemodule"></a>
### CCCooldownValueModule

| | |
|---|---|
| id | `6109` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| родитель | [CCValueModule](modules.md#ccvaluemodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [CCValueModule](modules.md#ccvaluemodule) |
| 2 | `cdCom` | строка: u16 длина + UTF-8 | string |  |  |

<a id="ccdaterangemodule"></a>
### CCDateRangeModule

| | |
|---|---|
| id | `-5767` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| родитель | [CCAbstractRangeModule](modules.md#ccabstractrangemodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [CCAbstractRangeModule](modules.md#ccabstractrangemodule) |
| 2 | `minDate` | модуль: int16 id + поля (0 — null) | ccdatevaluemodule |  | [CCDateValueModule](modules.md#ccdatevaluemodule) |
| 3 | `maxDate` | модуль: int16 id + поля (0 — null) | ccdatevaluemodule |  | [CCDateValueModule](modules.md#ccdatevaluemodule) |

<a id="ccdatevaluemodule"></a>
### CCDateValueModule

| | |
|---|---|
| id | `-29601` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| родитель | [CCValueModule](modules.md#ccvaluemodule) |
| встречается внутри | [CCDateRangeModule](modules.md#ccdaterangemodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [CCValueModule](modules.md#ccvaluemodule) |
| 2 | `value` | float64 BE (8 байт) | number |  |  |

<a id="ccintvaluemodule"></a>
### CCIntValueModule

| | |
|---|---|
| id | `-4756` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| родитель | [CCValueModule](modules.md#ccvaluemodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [CCValueModule](modules.md#ccvaluemodule) |
| 2 | `value` | int32 BE (4 байта) | int | rotl 22 |  |

<a id="ccitemvaluemodule"></a>
### CCItemValueModule

| | |
|---|---|
| id | `25403` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| родитель | [CCValueModule](modules.md#ccvaluemodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [CCValueModule](modules.md#ccvaluemodule) |
| 2 | `lootId` | строка: u16 длина + UTF-8 | string |  |  |

<a id="cclistrangemodule"></a>
### CCListRangeModule

| | |
|---|---|
| id | `19331` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| родитель | [CCAbstractRangeModule](modules.md#ccabstractrangemodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [CCAbstractRangeModule](modules.md#ccabstractrangemodule) |
| 2 | `valueList` | массив модулей: длина int16, у каждого int16 id + поля | vector.<ccvaluemodule> |  | элементы — [CCValueModule](modules.md#ccvaluemodule) или наследники |

<a id="ccnumericrangemodule"></a>
### CCNumericRangeModule

| | |
|---|---|
| id | `10978` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| родитель | [CCAbstractRangeModule](modules.md#ccabstractrangemodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [CCAbstractRangeModule](modules.md#ccabstractrangemodule) |
| 2 | `max` | int32 BE (4 байта) | int | rotl 10 |  |
| 3 | `min` | int32 BE (4 байта) | int | rotl 9 |  |

<a id="ccommandmodule"></a>
### CCommandModule

| | |
|---|---|
| id | `7689` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [CCInitCommand](commands.md#ccinitcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `toolTip` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `singleAttributeSelection` | bool (1 байт: 0/1) | boolean |  |  |
| 3 | `args` | массив модулей: длина int16, у каждого int16 id + поля | vector.<ccattributemodule> |  | элементы — [CCAttributeModule](modules.md#ccattributemodule) или наследники |
| 4 | `name` | строка: u16 длина + UTF-8 | string |  |  |

<a id="ccquestvaluemodule"></a>
### CCQuestValueModule

| | |
|---|---|
| id | `25346` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| родитель | [CCValueModule](modules.md#ccvaluemodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [CCValueModule](modules.md#ccvaluemodule) |
| 2 | `value` | int32 BE (4 байта) | int | rotl 27 |  |

<a id="ccrequestattributemodule"></a>
### CCRequestAttributeModule

| | |
|---|---|
| id | `-23805` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [CCRequestAttributeModule](modules.md#ccrequestattributemodule), [CCommandRequest](requests.md#ccommandrequest) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `name` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `value` | модуль: int16 id + поля (0 — null) | ccvaluemodule |  | [CCValueModule](modules.md#ccvaluemodule) |
| 3 | `subAttributes` | массив модулей: длина int16, у каждого int16 id + поля | vector.<ccrequestattributemodule> |  | элементы — [CCRequestAttributeModule](modules.md#ccrequestattributemodule) или наследники |

<a id="ccstringvaluemodule"></a>
### CCStringValueModule

| | |
|---|---|
| id | `25479` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| родитель | [CCValueModule](modules.md#ccvaluemodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [CCValueModule](modules.md#ccvaluemodule) |
| 2 | `value` | строка: u16 длина + UTF-8 | string |  |  |

<a id="ccvaluemodule"></a>
### CCValueModule

| | |
|---|---|
| id | `-25947` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| наследники | [CCBooleanValueModule](modules.md#ccbooleanvaluemodule), [CCCooldownValueModule](modules.md#cccooldownvaluemodule), [CCDateValueModule](modules.md#ccdatevaluemodule), [CCIntValueModule](modules.md#ccintvaluemodule), [CCItemValueModule](modules.md#ccitemvaluemodule), [CCQuestValueModule](modules.md#ccquestvaluemodule), [CCStringValueModule](modules.md#ccstringvaluemodule) |
| встречается внутри | [CCListRangeModule](modules.md#cclistrangemodule), [CCRequestAttributeModule](modules.md#ccrequestattributemodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `name` | строка: u16 длина + UTF-8 | string |  |  |

<a id="clanmembermodule"></a>
### ClanMemberModule

| | |
|---|---|
| id | `3336` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `userId` | int32 BE (4 байта) | int | rotl 11 |  |
| 2 | `userName` | строка: u16 длина + UTF-8 | string |  |  |

<a id="clanmodule"></a>
### ClanModule

| | |
|---|---|
| id | `20351` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| родитель | [PlayerAttributeModule](modules.md#playerattributemodule) |
| встречается внутри | [GroupMemberInitializationCommand](commands.md#groupmemberinitializationcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [PlayerAttributeModule](modules.md#playerattributemodule) |
| 2 | `clanId` | int32 BE (4 байта) | int | rotl 9 |  |
| 3 | `clanTag` | строка: u16 длина + UTF-8 | string |  |  |

<a id="clanrelationmodule"></a>
### ClanRelationModule

| | |
|---|---|
| id | `7010` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [AssetCreateCommand](commands.md#assetcreatecommand), [ClanRelationChangedCommand](commands.md#clanrelationchangedcommand), [ContactListEntryAttributeClanRelationModule](modules.md#contactlistentryattributeclanrelationmodule), [PetActivationCommand](commands.md#petactivationcommand), [ShipCreateCommand](commands.md#shipcreatecommand) |
| в записях сессий | не встречался |
| в коде бота | `Flee`, `PlayerFight`, `WorldSnapshot` |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `type` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `TYPE_NONE` | int | `0` |
| `TYPE_ALLIED` | int | `1` |
| `TYPE_NON_AGGRESSION_PACT` | int | `2` |
| `TYPE_AT_WAR` | int | `3` |
| `TYPE__MAX` | int | `4` |

<a id="cloakdeviceactivitymodule"></a>
### CloakDeviceActivityModule

| | |
|---|---|
| id | `-2460` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| родитель | [PlayerAttributeModule](modules.md#playerattributemodule) |
| в записях сессий | не встречался |
| в коде бота | `World` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [PlayerAttributeModule](modules.md#playerattributemodule) |
| 2 | `active` | bool (1 байт: 0/1) | boolean |  |  |

<a id="commandcenternewsmodule"></a>
### CommandCenterNewsModule

| | |
|---|---|
| id | `811` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [CommandCenterInfoCommand](commands.md#commandcenterinfocommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `eventId` | float64 BE (8 байт) | number |  |  |
| 2 | `clickCount` | int32 BE (4 байта) | int | rotl 9 |  |
| 3 | `newsId` | строка: u16 длина + UTF-8 | string |  |  |

<a id="companyhierarchyrankingmodule"></a>
### CompanyHierarchyRankingModule

| | |
|---|---|
| id | `6008` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [CompanyHierarchyInitializationCommand](commands.md#companyhierarchyinitializationcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `clanId` | int32 BE (4 байта) | int | rotl 17 |  |
| 2 | `rank` | int32 BE (4 байта) | int | rotl 22 |  |
| 3 | `clanName` | строка: u16 длина + UTF-8 | string |  |  |
| 4 | `leaderName` | строка: u16 длина + UTF-8 | string |  |  |
| 5 | `cbsNamesAndLocations` | строка: u16 длина + UTF-8 | string |  |  |
| 6 | `rankingPoints` | int32 BE (4 байта) | int | rotl 4 |  |

<a id="contactlistblockinvitationsmodule"></a>
### ContactListBlockInvitationsModule

| | |
|---|---|
| id | `20596` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [ContactListInitializationCommand](commands.md#contactlistinitializationcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `blockAllInvitations` | bool (1 байт: 0/1) | boolean |  |  |

<a id="contactlistentryattributebasemodule"></a>
### ContactListEntryAttributeBaseModule

| | |
|---|---|
| id | `2416` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| наследники | [ContactListEntryAttributeClanModule](modules.md#contactlistentryattributeclanmodule), [ContactListEntryAttributeClanRelationModule](modules.md#contactlistentryattributeclanrelationmodule), [ContactListEntryAttributeClanTagModule](modules.md#contactlistentryattributeclantagmodule), [ContactListEntryAttributeLevelModule](modules.md#contactlistentryattributelevelmodule), [ContactListEntryAttributeMapModule](modules.md#contactlistentryattributemapmodule), [ContactListEntryAttributeNameModule](modules.md#contactlistentryattributenamemodule), [ContactListEntryAttributeOnlineModule](modules.md#contactlistentryattributeonlinemodule) |
| встречается внутри | [ContactListEntryAttributeCommand](commands.md#contactlistentryattributecommand) |
| в записях сессий | не встречался |
| в коде бота | `World` |

Тело пустое: на проводе только `id:int16`.

<a id="contactlistentryattributeclanmodule"></a>
### ContactListEntryAttributeClanModule

| | |
|---|---|
| id | `-16010` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| родитель | [ContactListEntryAttributeBaseModule](modules.md#contactlistentryattributebasemodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [ContactListEntryAttributeBaseModule](modules.md#contactlistentryattributebasemodule) |
| 2 | `clanId` | int32 BE (4 байта) | int | rotl 21 |  |

<a id="contactlistentryattributeclanrelationmodule"></a>
### ContactListEntryAttributeClanRelationModule

| | |
|---|---|
| id | `-20015` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| родитель | [ContactListEntryAttributeBaseModule](modules.md#contactlistentryattributebasemodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [ContactListEntryAttributeBaseModule](modules.md#contactlistentryattributebasemodule) |
| 2 | `clanRelation` | модуль: int16 id + поля (0 — null) | clanrelationmodule |  | [ClanRelationModule](modules.md#clanrelationmodule) |

<a id="contactlistentryattributeclantagmodule"></a>
### ContactListEntryAttributeClanTagModule

| | |
|---|---|
| id | `-7645` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| родитель | [ContactListEntryAttributeBaseModule](modules.md#contactlistentryattributebasemodule) |
| в записях сессий | не встречался |
| в коде бота | `World` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [ContactListEntryAttributeBaseModule](modules.md#contactlistentryattributebasemodule) |
| 2 | `clanTag` | строка: u16 длина + UTF-8 | string |  |  |

<a id="contactlistentryattributelevelmodule"></a>
### ContactListEntryAttributeLevelModule

| | |
|---|---|
| id | `-11419` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| родитель | [ContactListEntryAttributeBaseModule](modules.md#contactlistentryattributebasemodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [ContactListEntryAttributeBaseModule](modules.md#contactlistentryattributebasemodule) |
| 2 | `level` | int32 BE (4 байта) | int | rotl 24 |  |

<a id="contactlistentryattributemapmodule"></a>
### ContactListEntryAttributeMapModule

| | |
|---|---|
| id | `25883` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| родитель | [ContactListEntryAttributeBaseModule](modules.md#contactlistentryattributebasemodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [ContactListEntryAttributeBaseModule](modules.md#contactlistentryattributebasemodule) |
| 2 | `currentMap` | int32 BE (4 байта) | int | rotl 9 |  |

<a id="contactlistentryattributenamemodule"></a>
### ContactListEntryAttributeNameModule

| | |
|---|---|
| id | `13831` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| родитель | [ContactListEntryAttributeBaseModule](modules.md#contactlistentryattributebasemodule) |
| в записях сессий | не встречался |
| в коде бота | `World` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [ContactListEntryAttributeBaseModule](modules.md#contactlistentryattributebasemodule) |
| 2 | `userName` | строка: u16 длина + UTF-8 | string |  |  |

<a id="contactlistentryattributeonlinemodule"></a>
### ContactListEntryAttributeOnlineModule

| | |
|---|---|
| id | `15522` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| родитель | [ContactListEntryAttributeBaseModule](modules.md#contactlistentryattributebasemodule) |
| в записях сессий | не встречался |
| в коде бота | `World` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [ContactListEntryAttributeBaseModule](modules.md#contactlistentryattributebasemodule) |
| 2 | `online` | bool (1 байт: 0/1) | boolean |  |  |

<a id="contactlistentrymodule"></a>
### ContactListEntryModule

| | |
|---|---|
| id | `-1463` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [ContactListUpdateContactsCommand](commands.md#contactlistupdatecontactscommand) |
| в записях сессий | не встречался |
| в коде бота | `World` |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `typeCommand` | модуль: int16 id + поля (0 — null) | contactlistentrytypecommand |  | [ContactListEntryTypeCommand](commands.md#contactlistentrytypecommand) |
| 2 | `attributeCommand` | модуль: int16 id + поля (0 — null) | contactlistentryattributecommand |  | [ContactListEntryAttributeCommand](commands.md#contactlistentryattributecommand) |

<a id="contactlistentrytypemodule"></a>
### ContactListEntryTypeModule

| | |
|---|---|
| id | `19630` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [ContactListEntryTypeCommand](commands.md#contactlistentrytypecommand) |
| в записях сессий | не встречался |
| в коде бота | `World` |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `entryType` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `CONTACTLISTENTRYTYPE_FRIEND` | int | `0` |
| `CONTACTLISTENTRYTYPE_CLAN_MEMBER` | int | `1` |
| `CONTACTLISTENTRYTYPE_INCOMING_REQUEST` | int | `2` |
| `CONTACTLISTENTRYTYPE_OUTGOUING_REQUEST_PENDING` | int | `3` |
| `CONTACTLISTENTRYTYPE_OUTGOUING_REQUEST_DECLINED` | int | `4` |
| `CONTACTLISTENTRYTYPE_BLOCKED_CONTACT` | int | `5` |
| `CONTACTLISTENTRYTYPE__MAX` | int | `6` |

<a id="contactlistsettingsmodule"></a>
### ContactListSettingsModule

| | |
|---|---|
| id | `25766` (int16; сборка 53972741) |
| направление | клиент → сервер (наблюдалось) |
| встречается внутри | [ContactListInitializationCommand](commands.md#contactlistinitializationcommand) |
| в записях сессий | клиент→сервер 2, сервер→клиент 0 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `showFriends` | bool (1 байт: 0/1) | boolean |  |  |
| 2 | `showClanMembers` | bool (1 байт: 0/1) | boolean |  |  |
| 3 | `showRequests` | bool (1 байт: 0/1) | boolean |  |  |
| 4 | `showBlacklistPlayers` | bool (1 байт: 0/1) | boolean |  |  |

<a id="cooldowntypemodule"></a>
### CooldownTypeModule

| | |
|---|---|
| id | `92` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [CooldownReachedCommand](commands.md#cooldownreachedcommand), [CooldownStartedCommand](commands.md#cooldownstartedcommand), [MenuItemCooldownGroupTimerCommand](commands.md#menuitemcooldowngrouptimercommand), [MenuItemInitializationCommand](commands.md#menuiteminitializationcommand) |
| в записях сессий | не встречался |
| в коде бота | `WorldSnapshot` |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `typeValue` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `COOLDOWNTYPE_NONE` | int | `0` |
| `COOLDOWNTYPE_MINE` | int | `1` |
| `COOLDOWNTYPE_SMARTBOMB` | int | `2` |
| `COOLDOWNTYPE_INSTANT_SHIELD` | int | `3` |
| `COOLDOWNTYPE_ROCKET` | int | `4` |
| `COOLDOWNTYPE_WIZARD` | int | `5` |
| `COOLDOWNTYPE_PRANK` | int | `6` |
| `COOLDOWNTYPE_PLASMA` | int | `7` |
| `COOLDOWNTYPE_DECELERATION_ROCKET` | int | `8` |
| `COOLDOWNTYPE_ELECTRO_MAGNETIC_PULSE` | int | `9` |
| `COOLDOWNTYPE_RAPID_SALVO_BLAST` | int | `10` |
| `COOLDOWNTYPE_ROCKET_LAUNCHER` | int | `11` |
| `COOLDOWNTYPE_LASER_GOBAL_COOLDOWN` | int | `12` |
| `COOLDOWNTYPE_PETGEAR_GLOBAL_COOLDOWN` | int | `13` |
| `COOLDOWNTYPE_SR5_ROCKET` | int | `14` |
| `COOLDOWNTYPE_K300M_ROCKET` | int | `15` |
| `COOLDOWNTYPE_SP100X_ROCKET` | int | `16` |
| `COOLDOWNTYPE_AGT500_ROCKET` | int | `17` |
| `COOLDOWNTYPE_ENERGY_LEECH_ARRAY` | int | `18` |
| `COOLDOWNTYPE_ENERGY_CHAIN_IMPULSE` | int | `19` |
| `COOLDOWNTYPE_ROCKET_PROBABILITY_MAXIMIZER` | int | `20` |
| `COOLDOWNTYPE_SHIELD_BACKUP` | int | `21` |
| `COOLDOWNTYPE_SPEED_LEECH` | int | `22` |
| `COOLDOWNTYPE_BATTLE_REPAIR_BOT` | int | `23` |
| `COOLDOWNTYPE_ANTI_MINE_TRANSMITTER` | int | `24` |
| `COOLDOWNTYPE_DRAW_FIRE_ABILITY` | int | `25` |
| `COOLDOWNTYPE_HEALING_BEAM` | int | `26` |
| `COOLDOWNTYPE_ULTIMATE_CLOAK_ABILITY` | int | `27` |
| `COOLDOWNTYPE_SHIELD_RECHARGE` | int | `28` |
| `COOLDOWNTYPE_HEALING_POD` | int | `29` |
| `COOLDOWNTYPE_MARK_TARGET` | int | `30` |
| `COOLDOWNTYPE_TRAVEL_MODE` | int | `31` |
| `COOLDOWNTYPE_PROTECT` | int | `32` |
| `COOLDOWNTYPE_FORTIFY` | int | `33` |
| `COOLDOWNTYPE_ULTIMATE_EMP` | int | `34` |
| `COOLDOWNTYPE_DOUBLE_MINIMAP` | int | `35` |
| `COOLDOWNTYPE_INSTANT_HEAL` | int | `36` |
| `COOLDOWNTYPE_WEAKEN_SHIELDS` | int | `37` |
| `COOLDOWNTYPE_PRISMATIC_SHIELDING` | int | `38` |
| `COOLDOWNTYPE_FORTRESS` | int | `39` |
| `COOLDOWNTYPE_SINGULARITY` | int | `40` |
| `COOLDOWNTYPE_SPEED_BUFF` | int | `41` |
| `COOLDOWNTYPE_SPEED_DEBUFF` | int | `42` |
| `COOLDOWNTYPE_CPU_SPECIALJUMP` | int | `43` |
| `COOLDOWNTYPE_PET_TRADE_GEAR` | int | `44` |
| `COOLDOWNTYPE_PET_KAMIKAZE_GEAR` | int | `45` |
| `COOLDOWNTYPE_PET_COMBO_SHIP_REPAIR` | int | `46` |
| `COOLDOWNTYPE_DRONE_FORMATION` | int | `47` |
| `COOLDOWNTYPE_DEATHLOCATION_REPAIR` | int | `48` |
| `COOLDOWNTYPE_ICY_ROCKET` | int | `49` |
| `COOLDOWNTYPE_RED_CARD` | int | `50` |
| `COOLDOWNTYPE_CPU_PLAGUE_CURE` | int | `51` |
| `COOLDOWNTYPE_CPU_PEACE_AMBASSADOR` | int | `52` |
| `COOLDOWNTYPE_VISUAL_PERK_GHOST_EFFECT` | int | `53` |
| `COOLDOWNTYPE_FROZEN_PORTAL` | int | `54` |
| `COOLDOWNTYPE_CUBI_PORTAL` | int | `55` |
| `COOLDOWNTYPE_ALIEN_CPU` | int | `56` |
| `COOLDOWNTYPE_SPRAY` | int | `57` |
| `COOLDOWNTYPE_EMOTE` | int | `58` |
| `COOLDOWNTYPE_MINE_AGL` | int | `59` |
| `COOLDOWNTYPE_CANNON_GOBAL_COOLDOWN` | int | `60` |
| `COOLDOWNTYPE_DRIVE_GOBAL_COOLDOWN` | int | `61` |
| `COOLDOWNTYPE__MAX` | int | `62` |

<a id="countdownstatustypemodule"></a>
### CountdownStatusTypeModule

| | |
|---|---|
| id | `4714` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [CountdownStatusCloseWindowCommand](commands.md#countdownstatusclosewindowcommand), [CountdownStatusCommand](commands.md#countdownstatuscommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `type` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `STATUSTYPE_HALLOWEEN_2012` | int | `0` |
| `STATUSTYPE__MAX` | int | `1` |

<a id="destructiontypemodule"></a>
### DestructionTypeModule

| | |
|---|---|
| id | `259` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [KillScreenPostCommand](commands.md#killscreenpostcommand) |
| в записях сессий | не встречался |
| в коде бота | `Revive` |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `cause` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `DESTRUCTIONCAUSE_PLAYER` | int | `0` |
| `DESTRUCTIONCAUSE_NPC` | int | `1` |
| `DESTRUCTIONCAUSE_RADITATION` | int | `2` |
| `DESTRUCTIONCAUSE_MINE` | int | `3` |
| `DESTRUCTIONCAUSE_MISC` | int | `4` |
| `DESTRUCTIONCAUSE_BATTLESTATION` | int | `5` |
| `DESTRUCTIONCAUSE__MAX` | int | `6` |

<a id="dispatchgatemodule"></a>
### DispatchGateModule

| | |
|---|---|
| id | `-10514` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [DispatchGetGateListCommand](commands.md#dispatchgetgatelistcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `timeLeft` | float64 BE (8 байт) | number |  |  |
| 2 | `status` | int16 BE (2 байта) | short |  |  |
| 3 | `gateId` | int16 BE (2 байта) | short | rotl 10 |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `STATUSTYPE_AVAILABLE` | int | `0` |
| `STATUSTYPE_IN_PROGRESS` | int | `1` |
| `STATUSTYPE_READY_TO_COLLECT` | int | `2` |
| `STATUSTYPE__MAX` | int | `3` |

<a id="dispatchmodule"></a>
### DispatchModule

| | |
|---|---|
| id | `-26843` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [DispatchGetRetrieverListCommand](commands.md#dispatchgetretrieverlistcommand) |
| в записях сессий | не встречался |
| в коде бота | `World` |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `duration` | float64 BE (8 байт) | number |  |  |
| 2 | `id` | int16 BE (2 байта) | short | rotl 2 |  |
| 3 | `slotId` | int16 BE (2 байта) | short | rotl 5 |  |

<a id="dispatchrewardmodule"></a>
### DispatchRewardModule

| | |
|---|---|
| id | `-1213` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| родитель | [RewardContentModule](modules.md#rewardcontentmodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [RewardContentModule](modules.md#rewardcontentmodule) |
| 2 | `chance` | int16 BE (2 байта) | short | rotl 9 |  |
| 3 | `lootId` | строка: u16 длина + UTF-8 | string |  |  |
| 4 | `amount` | int32 BE (4 байта) | int | rotl 21 |  |

<a id="dispatchslotmodule"></a>
### DispatchSlotModule

| | |
|---|---|
| id | `-4818` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [DispatchSlotCostCommand](commands.md#dispatchslotcostcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `slotId` | int32 BE (4 байта) | int | rotl 12 |  |
| 2 | `costList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<lootmodule> |  | элементы — [LootModule](modules.md#lootmodule) или наследники |

<a id="displaysettingsmodule"></a>
### DisplaySettingsModule

| | |
|---|---|
| id | `270` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [UserSettingsCommand](commands.md#usersettingscommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `notSet` | bool (1 байт: 0/1) | boolean |  |  |
| 2 | `displayPlayerName` | bool (1 байт: 0/1) | boolean |  |  |
| 3 | `displayResources` | bool (1 байт: 0/1) | boolean |  |  |
| 4 | `displayBoxes` | bool (1 байт: 0/1) | boolean |  |  |
| 5 | `displayHitpointBubbles` | bool (1 байт: 0/1) | boolean |  |  |
| 6 | `displayChat` | bool (1 байт: 0/1) | boolean |  |  |
| 7 | `displayDrones` | bool (1 байт: 0/1) | boolean |  |  |
| 8 | `displayCargoboxes` | bool (1 байт: 0/1) | boolean |  |  |
| 9 | `displayPenaltyCargoboxes` | bool (1 байт: 0/1) | boolean |  |  |
| 10 | `showNotOwnedItems` | bool (1 байт: 0/1) | boolean |  |  |
| 11 | `displayWindowBackground` | bool (1 байт: 0/1) | boolean |  |  |
| 12 | `displayMinimapBackground` | bool (1 байт: 0/1) | boolean |  |  |
| 13 | `displayNotifications` | bool (1 байт: 0/1) | boolean |  |  |
| 14 | `preloadUserShips` | bool (1 байт: 0/1) | boolean |  |  |
| 15 | `alwaysDraggableWindows` | bool (1 байт: 0/1) | boolean |  |  |
| 16 | `shipHovering` | bool (1 байт: 0/1) | boolean |  |  |
| 17 | `showSecondQuickslotBar` | bool (1 байт: 0/1) | boolean |  |  |
| 18 | `useAutoQuality` | bool (1 байт: 0/1) | boolean |  |  |
| 19 | `displayUse2d` | bool (1 байт: 0/1) | boolean |  |  |
| 20 | `displaySetting3DqualityAntialias` | int32 BE (4 байта) | int | rotl 31 |  |
| 21 | `displaySetting3DqualityBackground` | int32 BE (4 байта) | int | rotl 8 |  |
| 22 | `displaySetting3DqualityEffects` | int32 BE (4 байта) | int | rotl 11 |  |
| 23 | `displaySetting3DqualityLights` | int32 BE (4 байта) | int | rotl 25 |  |
| 24 | `displaySetting3DqualityTextures` | int32 BE (4 байта) | int | rotl 12 |  |
| 25 | `displaySetting3DqualityZones` | int32 BE (4 байта) | int | rotl 30 |  |
| 26 | `displaySetting3DsizeTextures` | int32 BE (4 байта) | int | rotl 4 |  |
| 27 | `displaySetting3DtextureFiltering` | int32 BE (4 байта) | int | rotl 10 |  |
| 28 | `proActionBarEnabled` | bool (1 байт: 0/1) | boolean |  |  |
| 29 | `proActionBarKeyboardInputEnabled` | bool (1 байт: 0/1) | boolean |  |  |
| 30 | `proActionBarAutohideEnabled` | bool (1 байт: 0/1) | boolean |  |  |
| 31 | `displayMyDrones` | bool (1 байт: 0/1) | boolean |  |  |
| 32 | `pixelatedRenderingEnabled` | bool (1 байт: 0/1) | boolean |  |  |

<a id="epicfightmessagemodule"></a>
### EpicFightMessageModule

| | |
|---|---|
| id | `-18688` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| наследники | [EpicFightMessageTypeModule](modules.md#epicfightmessagetypemodule), [EpicNumberedFightMessageTypeModule](modules.md#epicnumberedfightmessagetypemodule) |
| встречается внутри | [EpicFightMessageCommand](commands.md#epicfightmessagecommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело пустое: на проводе только `id:int16`.

<a id="epicfightmessagetypemodule"></a>
### EpicFightMessageTypeModule

| | |
|---|---|
| id | `22115` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| родитель | [EpicFightMessageModule](modules.md#epicfightmessagemodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [EpicFightMessageModule](modules.md#epicfightmessagemodule) |
| 2 | `type` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `EPICMIGHTMESSAGETYPE_ROUND_WIN` | int | `0` |
| `EPICMIGHTMESSAGETYPE_ROUND_LOSE` | int | `1` |
| `EPICMIGHTMESSAGETYPE_FIGHT` | int | `2` |
| `EPICMIGHTMESSAGETYPE_FINAL_ROUND` | int | `3` |
| `EPICMIGHTMESSAGETYPE_DOUBLE_KO` | int | `4` |
| `EPICMIGHTMESSAGETYPE_DRAW` | int | `5` |
| `EPICMIGHTMESSAGETYPE_ROUND_OVER` | int | `6` |
| `EPICMIGHTMESSAGETYPE__MAX` | int | `7` |

<a id="epicnumberedfightmessagetypemodule"></a>
### EpicNumberedFightMessageTypeModule

| | |
|---|---|
| id | `-11296` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| родитель | [EpicFightMessageModule](modules.md#epicfightmessagemodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [EpicFightMessageModule](modules.md#epicfightmessagemodule) |
| 2 | `number` | int32 BE (4 байта) | int | rotl 21 |  |
| 3 | `type` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `EPICNUMBEREDFIGHTMESSAGETYPE_ROUND_NUMBER` | int | `0` |
| `EPICNUMBEREDFIGHTMESSAGETYPE_ROUND_COUNTDOWN` | int | `1` |
| `EPICNUMBEREDFIGHTMESSAGETYPE_ROUND_ENDS_IN_SECONDS` | int | `2` |
| `EPICNUMBEREDFIGHTMESSAGETYPE_ROUND_ENDS_IN_MINUTES` | int | `3` |
| `EPICNUMBEREDFIGHTMESSAGETYPE__MAX` | int | `4` |

<a id="equipattributemodule"></a>
### EquipAttributeModule

| | |
|---|---|
| id | `-1631` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [QuantumFluidCoreData](other.md#quantumfluidcoredata) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `upMin` | int32 BE (4 байта) | int | rotl 30 |  |
| 2 | `upMax` | int32 BE (4 байта) | int | rotl 21 |  |
| 3 | `maxAttributeValue` | int32 BE (4 байта) | int | rotl 8 |  |
| 4 | `AttributeID` | строка: u16 длина + UTF-8 | string |  |  |
| 5 | `AttributeValue` | int32 BE (4 байта) | int | rotl 18 |  |

<a id="equippedmodulesmodule"></a>
### EquippedModulesModule

| | |
|---|---|
| id | `6014` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [AsteroidProgressCommand](commands.md#asteroidprogresscommand), [BattleStationStatusCommand](commands.md#battlestationstatuscommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `modules` | массив модулей: длина int16, у каждого int16 id + поля | vector.<stationmodulemodule> |  | элементы — [StationModuleModule](modules.md#stationmodulemodule) или наследники |

<a id="eternalblacklightrankmodule"></a>
### EternalBlacklightRankModule

| | |
|---|---|
| id | `3575` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [EternalBlacklightRankInfoCommand](commands.md#eternalblacklightrankinfocommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `lastUpdateTime` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `waves` | int32 BE (4 байта) | int | rotl 17 |  |
| 3 | `rank` | int32 BE (4 байта) | int | rotl 22 |  |
| 4 | `name` | строка: u16 длина + UTF-8 | string |  |  |

<a id="eternalgaterankmodule"></a>
### EternalGateRankModule

| | |
|---|---|
| id | `26469` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [EternalGateRankInfoCommand](commands.md#eternalgaterankinfocommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `rank` | int32 BE (4 байта) | int | rotl 14 |  |
| 2 | `name` | строка: u16 длина + UTF-8 | string |  |  |
| 3 | `waves` | int32 BE (4 байта) | int | rotl 2 |  |
| 4 | `lastUpdateTime` | строка: u16 длина + UTF-8 | string |  |  |

<a id="eventactivationattributemodule"></a>
### EventActivationAttributeModule

| | |
|---|---|
| id | `-10196` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| наследники | [EventActivationFactionAttributeModule](modules.md#eventactivationfactionattributemodule), [EventActivationIntegerAttributeModule](modules.md#eventactivationintegerattributemodule), [EventActivationMapExchangeAttributeModule](modules.md#eventactivationmapexchangeattributemodule) |
| встречается внутри | [EventActivationStateCommand](commands.md#eventactivationstatecommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело пустое: на проводе только `id:int16`.

<a id="eventactivationfactionattributemodule"></a>
### EventActivationFactionAttributeModule

| | |
|---|---|
| id | `16513` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| родитель | [EventActivationAttributeModule](modules.md#eventactivationattributemodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [EventActivationAttributeModule](modules.md#eventactivationattributemodule) |
| 2 | `faction` | модуль: int16 id + поля (0 — null) | factionmodule |  | [FactionModule](modules.md#factionmodule) |

<a id="eventactivationintegerattributemodule"></a>
### EventActivationIntegerAttributeModule

| | |
|---|---|
| id | `-12535` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| родитель | [EventActivationAttributeModule](modules.md#eventactivationattributemodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [EventActivationAttributeModule](modules.md#eventactivationattributemodule) |
| 2 | `value` | int32 BE (4 байта) | int | rotl 2 |  |

<a id="eventactivationmapexchangeattributemodule"></a>
### EventActivationMapExchangeAttributeModule

| | |
|---|---|
| id | `-26602` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| родитель | [EventActivationAttributeModule](modules.md#eventactivationattributemodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [EventActivationAttributeModule](modules.md#eventactivationattributemodule) |
| 2 | `mapId` | int32 BE (4 байта) | int | rotl 12 |  |
| 3 | `replacement` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `REPLACEMENTTYPE_FOOTBALL_4_4` | int | `0` |
| `REPLACEMENTTYPE_FOOTBALL_TDM` | int | `1` |
| `REPLACEMENTTYPE_FOOTBALL_INVASION` | int | `2` |
| `REPLACEMENTTYPE__MAX` | int | `3` |

<a id="eventmodule"></a>
### EventModule

| | |
|---|---|
| id | `2038` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [EventUpdateCommand](commands.md#eventupdatecommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `id` | float64 BE (8 байт) | number |  |  |
| 2 | `timeLeft` | int32 BE (4 байта) | int | rotl 21 |  |
| 3 | `type` | строка: u16 длина + UTF-8 | string |  |  |
| 4 | `lang` | строка: u16 длина + UTF-8 | string |  |  |

<a id="eventquestdefinitionmodule"></a>
### EventQuestDefinitionModule

| | |
|---|---|
| id | `-18207` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [EventANewHopeQuestCommand](commands.md#eventanewhopequestcommand), [EventQuestListCommand](commands.md#eventquestlistcommand), [EventReturnOfHeroQuestCommand](commands.md#eventreturnofheroquestcommand), [SpaceSearchMissionListCommand](commands.md#spacesearchmissionlistcommand) |
| в записях сессий | не встречался |
| в коде бота | `QuestBook` |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `module` | модуль: int16 id + поля (0 — null) | questdefinitionmodule |  | [QuestDefinitionModule](modules.md#questdefinitionmodule) |
| 2 | `claimed` | bool (1 байт: 0/1) | boolean |  |  |
| 3 | `completed` | bool (1 байт: 0/1) | boolean |  |  |

<a id="factionmodule"></a>
### FactionModule

| | |
|---|---|
| id | `9999` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| родитель | [PlayerAttributeModule](modules.md#playerattributemodule) |
| встречается внутри | [BattleStationBuildingStateCommand](commands.md#battlestationbuildingstatecommand), [BattleStationManagementUiInitializationCommand](commands.md#battlestationmanagementuiinitializationcommand), [CompanyHierarchyInitializationCommand](commands.md#companyhierarchyinitializationcommand), [EventActivationFactionAttributeModule](modules.md#eventactivationfactionattributemodule), [EventSummaryScoreCommand](commands.md#eventsummaryscorecommand), [ExpeditionClearanceTimeCommand](commands.md#expeditionclearancetimecommand), [FactionScoreModule](modules.md#factionscoremodule), [GroupMemberInitializationCommand](commands.md#groupmemberinitializationcommand), [MapAddControlPOIZoneCommand](commands.md#mapaddcontrolpoizonecommand), [SectorControlBonusCommand](commands.md#sectorcontrolbonuscommand), [SectorControlPlayerCountModule](modules.md#sectorcontrolplayercountmodule), [SectorControlSectorStateCommand](commands.md#sectorcontrolsectorstatecommand), [SectorControlTicketCountCommand](commands.md#sectorcontrolticketcountcommand), [StarmapStationInfo](other.md#starmapstationinfo), [TdmResultCommand](commands.md#tdmresultcommand), [TeamDeathMatchDetailCommand](commands.md#teamdeathmatchdetailcommand), [TeamDeathMatchOverviewModule](modules.md#teamdeathmatchoverviewmodule), [TeamDeathMatchResultScreenCommand](commands.md#teamdeathmatchresultscreencommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [PlayerAttributeModule](modules.md#playerattributemodule) |
| 2 | `faction` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `FACTION_NONE` | int | `0` |
| `FACTION_MMO` | int | `1` |
| `FACTION_EIC` | int | `2` |
| `FACTION_VRU` | int | `3` |
| `FACTION__MAX` | int | `4` |

<a id="factionscoremodule"></a>
### FactionScoreModule

| | |
|---|---|
| id | `9667` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [TeamDeathMatchStatusUpdateCommand](commands.md#teamdeathmatchstatusupdatecommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `faction` | модуль: int16 id + поля (0 — null) | factionmodule |  | [FactionModule](modules.md#factionmodule) |
| 2 | `score` | int32 BE (4 байта) | int | rotl 19 |  |

<a id="fightactivitymodule"></a>
### FightActivityModule

| | |
|---|---|
| id | `29143` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| родитель | [PlayerAttributeModule](modules.md#playerattributemodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [PlayerAttributeModule](modules.md#playerattributemodule) |
| 2 | `active` | bool (1 байт: 0/1) | boolean |  |  |

<a id="frozenlabyrinthrankmodule"></a>
### FrozenLabyrinthRankModule

| | |
|---|---|
| id | `32075` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [FrozenLabyrinthRankInfoCommand](commands.md#frozenlabyrinthrankinfocommand), [FrozenLabyrinthTopRankerInfoCommand](commands.md#frozenlabyrinthtoprankerinfocommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `rank` | int32 BE (4 байта) | int | rotl 6 |  |
| 2 | `lastKillTime` | строка: u16 длина + UTF-8 | string |  |  |
| 3 | `name` | строка: u16 длина + UTF-8 | string |  |  |
| 4 | `kills` | int32 BE (4 байта) | int | rotl 23 |  |

<a id="galaxygatebuilderbatteryitemmodule"></a>
### GalaxyGateBuilderBatteryItemModule

| | |
|---|---|
| id | `2487` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| родитель | [GalaxyGateBuilderLootItemModule](modules.md#galaxygatebuilderlootitemmodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [GalaxyGateBuilderLootItemModule](modules.md#galaxygatebuilderlootitemmodule) |
| 2 | `defaultOutput` | bool (1 байт: 0/1) | boolean |  |  |

<a id="galaxygatebuilderbonusggrewardmodule"></a>
### GalaxyGateBuilderBonusGGRewardModule

| | |
|---|---|
| id | `4129` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [GalaxyGateBuilderGateModule](modules.md#galaxygatebuildergatemodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `countdown` | int32 BE (4 байта) | int | rotl 8 |  |
| 2 | `lootId` | строка: u16 длина + UTF-8 | string |  |  |
| 3 | `claimed` | bool (1 байт: 0/1) | boolean |  |  |
| 4 | `amount` | int32 BE (4 байта) | int | rotl 24 |  |

<a id="galaxygatebuildergatemodule"></a>
### GalaxyGateBuilderGateModule

| | |
|---|---|
| id | `14099` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [GalaxyGateBuilderInfoCommand](commands.md#galaxygatebuilderinfocommand) |
| в записях сессий | не встречался |
| в коде бота | `World`, `WorldSnapshot` |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `currPart` | int16 BE (2 байта) | short | rotl 10 |  |
| 2 | `state` | int16 BE (2 байта) | short |  |  |
| 3 | `id` | int8 (1 байт) | byte | rotl 4 |  |
| 4 | `boosts` | массив модулей: длина u8, у каждого int16 id + поля | vector.<galaxygatebuilderitemmodule> |  | элементы — [GalaxyGateBuilderItemModule](modules.md#galaxygatebuilderitemmodule) или наследники |
| 5 | `multiGateProgressModules` | массив модулей: длина u8, у каждого int16 id + поля | vector.<galaxygatebuildermultigateprogressmodule> |  | элементы — [GalaxyGateBuilderMultiGateProgressModule](modules.md#galaxygatebuildermultigateprogressmodule) или наследники |
| 6 | `bonusGGRewardModules` | массив модулей: длина u8, у каждого int16 id + поля | vector.<galaxygatebuilderbonusggrewardmodule> |  | элементы — [GalaxyGateBuilderBonusGGRewardModule](modules.md#galaxygatebuilderbonusggrewardmodule) или наследники |
| 7 | `multiplier` | int8 (1 байт) | byte | rotl 6 |  |
| 8 | `probabilityModules` | массив модулей: длина u8, у каждого int16 id + поля | vector.<galaxygatebuilderprobabilitymodule> |  | элементы — [GalaxyGateBuilderProbabilityModule](modules.md#galaxygatebuilderprobabilitymodule) или наследники |
| 9 | `lifePrice` | int32 BE (4 байта) | int | rotl 7 |  |
| 10 | `currWave` | int16 BE (2 байта) | short | rotl 6 |  |
| 11 | `livesLeft` | int32 BE (4 байта) | int | rotl 24 |  |
| 12 | `mode` | строка: u16 длина + UTF-8 | string |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `GATESTATE_IN_PROGRESS` | int | `0` |
| `GATESTATE_FINISHED` | int | `1` |
| `GATESTATE__MAX` | int | `2` |

<a id="galaxygatebuilderitemmodule"></a>
### GalaxyGateBuilderItemModule

| | |
|---|---|
| id | `8293` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| наследники | [GalaxyGateBuilderLootItemModule](modules.md#galaxygatebuilderlootitemmodule), [GalaxyGateBuilderMultiplierItemModule](modules.md#galaxygatebuildermultiplieritemmodule), [GalaxyGateBuilderPartItemModule](modules.md#galaxygatebuilderpartitemmodule) |
| встречается внутри | [GalaxyGateBuilderGateModule](modules.md#galaxygatebuildergatemodule), [GalaxyGateBuilderMultiEnergyCommand](commands.md#galaxygatebuildermultienergycommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `type` | int16 BE (2 байта) | short |  |  |
| 2 | `date` | float64 BE (8 байт) | number |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `ITEMTYPE_INVALID` | int | `0` |
| `ITEMTYPE_BATTERY` | int | `1` |
| `ITEMTYPE_ROCKET` | int | `2` |
| `ITEMTYPE_MINE` | int | `3` |
| `ITEMTYPE_ORE` | int | `4` |
| `ITEMTYPE_VOUCHER` | int | `5` |
| `ITEMTYPE_PART` | int | `6` |
| `ITEMTYPE_HITPOINTS` | int | `7` |
| `ITEMTYPE_LOGFILE` | int | `8` |
| `ITEMTYPE_MULTIPLIER` | int | `9` |
| `ITEMTYPE__MAX` | int | `10` |

<a id="galaxygatebuilderlootitemmodule"></a>
### GalaxyGateBuilderLootItemModule

| | |
|---|---|
| id | `-27212` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| родитель | [GalaxyGateBuilderItemModule](modules.md#galaxygatebuilderitemmodule) |
| наследники | [GalaxyGateBuilderBatteryItemModule](modules.md#galaxygatebuilderbatteryitemmodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [GalaxyGateBuilderItemModule](modules.md#galaxygatebuilderitemmodule) |
| 2 | `spins` | int8 (1 байт) | byte | rotl 2 |  |
| 3 | `multiplier_used` | int16 BE (2 байта) | short | rotl 12 |  |
| 4 | `multiplier_amount` | int32 BE (4 байта) | int | rotl 3 |  |
| 5 | `item_id` | int8 (1 байт) | byte | rotl 3 |  |
| 6 | `amount` | int32 BE (4 байта) | int | rotl 22 |  |

<a id="galaxygatebuildermultigateprogressmodule"></a>
### GalaxyGateBuilderMultiGateProgressModule

| | |
|---|---|
| id | `-18319` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [GalaxyGateBuilderGateModule](modules.md#galaxygatebuildergatemodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `current` | int16 BE (2 байта) | short | rotl 5 |  |
| 2 | `total` | int16 BE (2 байта) | short | rotl 4 |  |
| 3 | `name` | строка: u16 длина + UTF-8 | string |  |  |

<a id="galaxygatebuildermultiplieritemmodule"></a>
### GalaxyGateBuilderMultiplierItemModule

| | |
|---|---|
| id | `-26064` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| родитель | [GalaxyGateBuilderItemModule](modules.md#galaxygatebuilderitemmodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [GalaxyGateBuilderItemModule](modules.md#galaxygatebuilderitemmodule) |
| 2 | `amount` | int8 (1 байт) | byte | rotl 6 |  |

<a id="galaxygatebuilderpartitemmodule"></a>
### GalaxyGateBuilderPartItemModule

| | |
|---|---|
| id | `12543` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| родитель | [GalaxyGateBuilderItemModule](modules.md#galaxygatebuilderitemmodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [GalaxyGateBuilderItemModule](modules.md#galaxygatebuilderitemmodule) |
| 2 | `current` | int16 BE (2 байта) | short | rotl 5 |  |
| 3 | `part_id` | int16 BE (2 байта) | short | rotl 9 |  |
| 4 | `multiplier_used` | int8 (1 байт) | byte | rotl 6 |  |
| 5 | `lifePrice` | int32 BE (4 байта) | int | rotl 27 |  |
| 6 | `state` | int16 BE (2 байта) | short |  |  |
| 7 | `duplicate` | bool (1 байт: 0/1) | boolean |  |  |
| 8 | `gate_id` | int8 (1 байт) | byte | rotl 2 |  |
| 9 | `livesLeft` | int32 BE (4 байта) | int | rotl 24 |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `GATESTATE_IN_PROGRESS` | int | `0` |
| `GATESTATE_FINISHED` | int | `1` |
| `GATESTATE__MAX` | int | `2` |

<a id="galaxygatebuilderprobabilitymodule"></a>
### GalaxyGateBuilderProbabilityModule

| | |
|---|---|
| id | `-25192` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [GalaxyGateBuilderGateModule](modules.md#galaxygatebuildergatemodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `percentage` | int8 (1 байт) | byte | rotl 2 |  |
| 2 | `category` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `CATEGORY_INVALID` | int | `0` |
| `CATEGORY_AMMUNITION` | int | `1` |
| `CATEGORY_RESOURCE` | int | `2` |
| `CATEGORY_VOUCHER` | int | `3` |
| `CATEGORY_PART` | int | `4` |
| `CATEGORY_SPECIAL` | int | `5` |
| `CATEGORY_LOGFILE` | int | `6` |
| `CATEGORY__MAX` | int | `7` |

<a id="gameplaysettingsmodule"></a>
### GameplaySettingsModule

| | |
|---|---|
| id | `273` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [UserSettingsCommand](commands.md#usersettingscommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `notSet` | bool (1 байт: 0/1) | boolean |  |  |
| 2 | `autoBoost` | bool (1 байт: 0/1) | boolean |  |  |
| 3 | `autoRefinement` | bool (1 байт: 0/1) | boolean |  |  |
| 4 | `quickslotStopAttack` | bool (1 байт: 0/1) | boolean |  |  |
| 5 | `doubleclickAttack` | bool (1 байт: 0/1) | boolean |  |  |
| 6 | `autoChangeAmmo` | bool (1 байт: 0/1) | boolean |  |  |
| 7 | `autoStart` | bool (1 байт: 0/1) | boolean |  |  |
| 8 | `autoBuyGreenBootyKeys` | bool (1 байт: 0/1) | boolean |  |  |
| 9 | `showBattlerayNotifications` | bool (1 байт: 0/1) | boolean |  |  |
| 10 | `showLowHealthWarning` | bool (1 байт: 0/1) | boolean |  |  |

<a id="healthmodule"></a>
### HealthModule

| | |
|---|---|
| id | `25484` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| родитель | [PlayerAttributeModule](modules.md#playerattributemodule) |
| встречается внутри | [GroupMemberInitializationCommand](commands.md#groupmemberinitializationcommand), [TargetModule](modules.md#targetmodule) |
| в записях сессий | не встречался |
| в коде бота | `World` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [PlayerAttributeModule](modules.md#playerattributemodule) |
| 2 | `hp` | float64 BE (8 байт) | number |  |  |
| 3 | `hpMax` | float64 BE (8 байт) | number |  |  |
| 4 | `nanoHullMax` | int32 BE (4 байта) | int | rotl 8 |  |
| 5 | `shield` | int32 BE (4 байта) | int | rotl 16 |  |
| 6 | `nanoHull` | int32 BE (4 байта) | int | rotl 6 |  |
| 7 | `shieldMax` | int32 BE (4 байта) | int | rotl 18 |  |

<a id="highlighttypemodule"></a>
### HighlightTypeModule

| | |
|---|---|
| id | `29705` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [UIItemAddHighlightCommand](commands.md#uiitemaddhighlightcommand), [UIItemRemoveHighlightCommand](commands.md#uiitemremovehighlightcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `type` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `HIGHLIGHTTYPE_FLASH` | int | `0` |
| `HIGHLIGHTTYPE_FLASH_WINDOW` | int | `1` |
| `HIGHLIGHTTYPE_ARROW` | int | `2` |
| `HIGHLIGHTTYPE_FLASH_AND_ARROW` | int | `3` |
| `HIGHLIGHTTYPE_FLASH_AND_SOUND` | int | `4` |
| `HIGHLIGHTTYPE_RED_BLINK` | int | `5` |
| `HIGHLIGHTTYPE_ACTIVE` | int | `6` |
| `HIGHLIGHTTYPE_RED_DOT` | int | `7` |
| `HIGHLIGHTTYPE_PROGRESS_BAR` | int | `8` |
| `HIGHLIGHTTYPE__MAX` | int | `9` |

<a id="hintmodule"></a>
### HintModule

| | |
|---|---|
| id | `-213` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [TeamDeathMatchResultScreenCommand](commands.md#teamdeathmatchresultscreencommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `messageKey` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `replacements` | массив модулей: длина u8, у каждого int16 id + поля | vector.<replacementmodule> |  | элементы — [ReplacementModule](modules.md#replacementmodule) или наследники |

<a id="hintwindowmodule"></a>
### HintWindowModule

| | |
|---|---|
| id | `-6191` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [HintWindowAddComand](other.md#hintwindowaddcomand), [HintWindowClosedRequest](requests.md#hintwindowclosedrequest), [HintWindowListInitCommand](commands.md#hintwindowlistinitcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `content` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `HINTTYPE_SHIP_REPAIR` | int | `0` |
| `HINTTYPE_SKYLAB` | int | `1` |
| `HINTTYPE_PVP_WARNING` | int | `2` |
| `HINTTYPE_THE_SHOP` | int | `3` |
| `HINTTYPE_CHANGING_SHIPS` | int | `4` |
| `HINTTYPE_INSTALLING_NEW_EQUIPMENT` | int | `5` |
| `HINTTYPE_JUMP_GATES` | int | `6` |
| `HINTTYPE_PREPARE_BATTLE` | int | `7` |
| `HINTTYPE_GET_MORE_AMMO` | int | `8` |
| `HINTTYPE_BOOST_YOUR_EQUIP` | int | `9` |
| `HINTTYPE_SELL_RESOURCE` | int | `10` |
| `HINTTYPE_WEALTHY_FAMOUS` | int | `11` |
| `HINTTYPE_WELCOME` | int | `12` |
| `HINTTYPE_HOW_TO_FLY` | int | `13` |
| `HINTTYPE_REQUEST_MISSION` | int | `14` |
| `HINTTYPE_CONFIG_SWITCH` | int | `15` |
| `HINTTYPE_POLICY_CHANGES` | int | `16` |
| `HINTTYPE_EQUIP_YOUR_ROCKETS` | int | `17` |
| `HINTTYPE_UNKOWN_DANGERS` | int | `18` |
| `HINTTYPE_ATTACK` | int | `19` |
| `HINTTYPE_JUMP_DEVICE` | int | `20` |
| `HINTTYPE_FULL_CARGO` | int | `21` |
| `HINTTYPE_SECOND_CONFIGURATION` | int | `22` |
| `HINTTYPE_ITEM_UPGRADE` | int | `23` |
| `HINTTYPE_GALAXY_GATE` | int | `24` |
| `HINTTYPE_SKILL_TREE` | int | `25` |
| `HINTTYPE_TECH_FACTORY` | int | `26` |
| `HINTTYPE_CLAN_BATTLE_STATION` | int | `27` |
| `HINTTYPE_PALLADIUM` | int | `28` |
| `HINTTYPE_AUCTION_HOUSE` | int | `29` |
| `HINTTYPE_ROCKET_LAUNCHER` | int | `30` |
| `HINTTYPE_EXTRA_CPU` | int | `31` |
| `HINTTYPE_SHIP_DESIGN` | int | `32` |
| `HINTTYPE_LOOKING_FOR_GROUPS` | int | `33` |
| `HINTTYPE_CONTACT_LIST` | int | `34` |
| `HINTTYPE_ORE_TRANSFER` | int | `35` |
| `HINTTYPE_TRAINING_GROUNDS` | int | `36` |
| `HINTTYPE_PRO_ACTION_BAR_INFO` | int | `37` |
| `HINTTYPE_MOTIVATIONAL_SURVEY` | int | `38` |
| `HINTTYPE_ASSEMBLY` | int | `39` |
| `HINTTYPE__MAX` | int | `40` |

<a id="instantrepairassetinformationmodule"></a>
### InstantRepairAssetInformationModule

| | |
|---|---|
| id | `28828` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| родитель | [AssetInformationModule](modules.md#assetinformationmodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [AssetInformationModule](modules.md#assetinformationmodule) |
| 2 | `instantRepairCount` | int32 BE (4 байта) | int | rotl 19 |  |

<a id="inventoryitemattributemodule"></a>
### InventoryItemAttributeModule

| | |
|---|---|
| id | `-24430` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [InventoryItemModule](modules.md#inventoryitemmodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `value` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `key` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `INVENTORYITEMATTRIBUTEKEY_HP` | int | `0` |
| `INVENTORYITEMATTRIBUTEKEY_LEVEL` | int | `1` |
| `INVENTORYITEMATTRIBUTEKEY_AUTO_BUY_ITEM` | int | `2` |
| `INVENTORYITEMATTRIBUTEKEY__MAX` | int | `3` |

<a id="inventoryitemmodule"></a>
### InventoryItemModule

| | |
|---|---|
| id | `-7216` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [ExchangeShopCommand](commands.md#exchangeshopcommand), [InventoryItemUpdatedCommand](commands.md#inventoryitemupdatedcommand), [RogueLiteCashOutCommand](commands.md#roguelitecashoutcommand), [RogueLiteDroneModule](modules.md#roguelitedronemodule), [RogueLiteInventoryCommand](commands.md#rogueliteinventorycommand), [RogueLiteSelectRewardCommand](commands.md#rogueliteselectrewardcommand), [RogueLiteShipModule](modules.md#rogueliteshipmodule), [UserInventoryModule](modules.md#userinventorymodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `inventoryItemAttributes` | массив модулей: длина u8, у каждого int16 id + поля | vector.<inventoryitemattributemodule> |  | элементы — [InventoryItemAttributeModule](modules.md#inventoryitemattributemodule) или наследники |
| 2 | `amount` | float64 BE (8 байт) | number |  |  |
| 3 | `hangarId` | float64 BE (8 байт) | number |  |  |
| 4 | `lootId` | строка: u16 длина + UTF-8 | string |  |  |
| 5 | `itemId` | float64 BE (8 байт) | number |  |  |
| 6 | `extAttributes` | массив модулей: длина u8, у каждого int16 id + поля | vector.<tupletwomodule> |  | элементы — [TupleTwoModule](modules.md#tupletwomodule) или наследники |
| 7 | `isNew` | bool (1 байт: 0/1) | boolean |  |  |
| 8 | `upgradeLevel` | int32 BE (4 байта) | int | rotl 24 |  |
| 9 | `star` | int32 BE (4 байта) | int | rotl 12 |  |

<a id="invitationblockmodule"></a>
### InvitationBlockModule

| | |
|---|---|
| id | `-32688` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| родитель | [PlayerAttributeModule](modules.md#playerattributemodule) |
| в записях сессий | клиент→сервер 0, сервер→клиент 32 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [PlayerAttributeModule](modules.md#playerattributemodule) |
| 2 | `active` | bool (1 байт: 0/1) | boolean |  |  |

<a id="invitationmodemodule"></a>
### InvitationModeModule

| | |
|---|---|
| id | `-8917` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| встречается внутри | [GroupInitializationCommand](commands.md#groupinitializationcommand), [InvitationModeRequest](requests.md#invitationmoderequest) |
| в записях сессий | клиент→сервер 0, сервер→клиент 1 |
| в коде бота | `Actions` (создаёт) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `mode` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `INVITATIONMODE_BOSS_ONLY` | int | `0` |
| `INVITATIONMODE_FREE_FOR_ALL` | int | `1` |
| `INVITATIONMODE__MAX` | int | `2` |

<a id="jackpotarenamatchresultmodule"></a>
### JackpotArenaMatchResultModule

| | |
|---|---|
| id | `-14922` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| родитель | [ArenaMatchResultModule](modules.md#arenamatchresultmodule) |
| встречается внутри | [JackpotArenaMatchResultCommand](commands.md#jackpotarenamatchresultcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [ArenaMatchResultModule](modules.md#arenamatchresultmodule) |
| 2 | `jackpotLosses` | int32 BE (4 байта) | int | rotl 21 |  |
| 3 | `jackpotWinRate` | float32 BE (4 байта) | number |  |  |
| 4 | `jackpotWins` | int32 BE (4 байта) | int | rotl 4 |  |

<a id="jumpcpupricemappingmodule"></a>
### JumpCPUPriceMappingModule

| | |
|---|---|
| id | `66` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [JumpCPUUpdateCommand](commands.md#jumpcpuupdatecommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `price` | int32 BE (4 байта) | int | rotl 9 |  |
| 2 | `mapIdList` | массив: длина u8, элементы int32 BE (4 байта) | vector.<int> | rotl 16 |  |

<a id="jumpgatetypemodule"></a>
### JumpGateTypeModule

| | |
|---|---|
| id | `141` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `typeValue` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `JUMPGATETYPE_NORMAL` | int | `0` |
| `JUMPGATETYPE_HOME_GATE` | int | `1` |
| `JUMPGATETYPE_RANDOM_GATE` | int | `2` |
| `JUMPGATETYPE_GALAXY_GATE` | int | `3` |
| `JUMPGATETYPE_GALAXY_GATE_1` | int | `4` |
| `JUMPGATETYPE_GALAXY_GATE_2` | int | `5` |
| `JUMPGATETYPE_GALAXY_GATE_3` | int | `6` |
| `JUMPGATETYPE_GALAXY_GATE_4` | int | `7` |
| `JUMPGATETYPE_GALAXY_GATE_5` | int | `8` |
| `JUMPGATETYPE_GROUP_GATE` | int | `9` |
| `JUMPGATETYPE_TEAM_DEATHMATCH` | int | `10` |
| `JUMPGATETYPE_TEAM_DEATHMATCH_1` | int | `11` |
| `JUMPGATETYPE_TEAM_DEATHMATCH_2` | int | `12` |
| `JUMPGATETYPE_INVASIONMAP_GATE` | int | `13` |
| `JUMPGATETYPE_INVASIONMAP_GATE_1` | int | `14` |
| `JUMPGATETYPE_INVASIONMAP_GATE_2` | int | `15` |
| `JUMPGATETYPE_INVASIONMAP_GATE_3` | int | `16` |
| `JUMPGATETYPE_INVASIONMAP_LVL_GATE` | int | `17` |
| `JUMPGATETYPE_INVISIBLE` | int | `18` |
| `JUMPGATETYPE_NC_GATE` | int | `19` |
| `JUMPGATETYPE_ORBSTER_GATE` | int | `20` |
| `JUMPGATETYPE_BDAY_IV_GATE` | int | `21` |
| `JUMPGATETYPE_BREACH_GATE` | int | `22` |
| `JUMPGATETYPE__MAX` | int | `23` |

<a id="killscreenoptionmodule"></a>
### KillScreenOptionModule

| | |
|---|---|
| id | `253` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [KillScreenPostCommand](commands.md#killscreenpostcommand), [KillScreenUpdateCommand](commands.md#killscreenupdatecommand) |
| в записях сессий | не встречался |
| в коде бота | `World`, `WorldSnapshot` |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `repairType` | модуль: int16 id + поля (0 — null) | killscreenoptiontypemodule |  | [KillScreenOptionTypeModule](modules.md#killscreenoptiontypemodule) |
| 2 | `price` | модуль: int16 id + поля (0 — null) | pricemodule |  | [PriceModule](modules.md#pricemodule) |
| 3 | `affordableForPlayer` | bool (1 байт: 0/1) | boolean |  |  |
| 4 | `cooldownTime` | int32 BE (4 байта) | int | rotl 21 |  |
| 5 | `descriptionKey` | модуль: int16 id + поля (0 — null) | messagelocalizedwildcardcommand |  | [MessageLocalizedWildcardCommand](commands.md#messagelocalizedwildcardcommand) |
| 6 | `descriptionKeyAddon` | модуль: int16 id + поля (0 — null) | messagelocalizedwildcardcommand |  | [MessageLocalizedWildcardCommand](commands.md#messagelocalizedwildcardcommand) |
| 7 | `toolTipKey` | модуль: int16 id + поля (0 — null) | messagelocalizedwildcardcommand |  | [MessageLocalizedWildcardCommand](commands.md#messagelocalizedwildcardcommand) |
| 8 | `buttonKey` | модуль: int16 id + поля (0 — null) | messagelocalizedwildcardcommand |  | [MessageLocalizedWildcardCommand](commands.md#messagelocalizedwildcardcommand) |

<a id="killscreenoptiontypemodule"></a>
### KillScreenOptionTypeModule

| | |
|---|---|
| id | `254` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [KillScreenOptionModule](modules.md#killscreenoptionmodule), [KillScreenRepairRequest](requests.md#killscreenrepairrequest) |
| в записях сессий | не встречался |
| в коде бота | `BotContext`, `GameConnection`, `OrbitMain`, `Revive`, `WorldSnapshot` (создаёт, разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `repairTypeValue` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `OPTIONTYPE_FREE_PHOENIX` | int | `0` |
| `OPTIONTYPE_BASIC_REPAIR` | int | `1` |
| `OPTIONTYPE_AT_JUMPGATE_REPAIR` | int | `2` |
| `OPTIONTYPE_AT_DEATHLOCATION_REPAIR` | int | `3` |
| `OPTIONTYPE_AT_SECTOR_CONTROL_SPAWNPOINT` | int | `4` |
| `OPTIONTYPE_EXIT_SECTOR_CONTROL` | int | `5` |
| `OPTIONTYPE_BASIC_FULL_REPAIR` | int | `6` |
| `OPTIONTYPE_RAID_GATE_REPAIR` | int | `7` |
| `OPTIONTYPE_TDM_REPAIR` | int | `8` |
| `OPTIONTYPE_PAYMENT` | int | `9` |
| `OPTIONTYPE_REFRACTION_ZONE_FACTION_BASE` | int | `10` |
| `OPTIONTYPE_REFRACTION_ZONE_DEATH_LOCATION` | int | `11` |
| `OPTIONTYPE_WAR_GAME_REPAIR` | int | `12` |
| `OPTIONTYPE_STRIKE_AND_EXIT` | int | `13` |
| `OPTIONTYPE__MAX` | int | `14` |

<a id="labitemmodule"></a>
### LabItemModule

| | |
|---|---|
| id | `134` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [LabUpdateItemRequest](requests.md#labupdateitemrequest), [UpdateItemModule](modules.md#updateitemmodule) |
| в записях сессий | не встречался |
| в коде бота | `Actions`, `Hud` (создаёт) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `itemValue` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `LABITEM_LASER` | int | `0` |
| `LABITEM_ROCKETS` | int | `1` |
| `LABITEM_DRIVING` | int | `2` |
| `LABITEM_SHIELD` | int | `3` |
| `LABITEM__MAX` | int | `4` |

<a id="legacymodule"></a>
### LegacyModule

| | |
|---|---|
| id | `1` (int16; сборка 53972741) |
| направление | оба направления (наблюдалось) |
| в записях сессий | клиент→сервер 348, сервер→клиент 36805 |
| в коде бота | `Actions`, `GameConnection`, `MirrorCapture`, `Secrets`, `StartupSequence`, `World`, `WorldFeed` (создаёт, разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `message` | строка: u16 длина + UTF-8 | string |  |  |

<a id="levelmodule"></a>
### LevelModule

| | |
|---|---|
| id | `3300` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| родитель | [PlayerAttributeModule](modules.md#playerattributemodule) |
| в записях сессий | не встречался |
| в коде бота | `World` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [PlayerAttributeModule](modules.md#playerattributemodule) |
| 2 | `level` | int32 BE (4 байта) | int | rotl 4 |  |

<a id="locationmodule"></a>
### LocationModule

| | |
|---|---|
| id | `-128` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| родитель | [PlayerAttributeModule](modules.md#playerattributemodule) |
| встречается внутри | [GroupMemberInitializationCommand](commands.md#groupmemberinitializationcommand) |
| в записях сессий | не встречался |
| в коде бота | `World` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [PlayerAttributeModule](modules.md#playerattributemodule) |
| 2 | `x` | int32 BE (4 байта) | int | rotl 19 |  |
| 3 | `y` | int32 BE (4 байта) | int | rotl 21 |  |
| 4 | `mapId` | int32 BE (4 байта) | int | rotl 27 |  |

<a id="lockattributeitemmodule"></a>
### LockAttributeItemModule

| | |
|---|---|
| id | `30467` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [LockAttributeItemListCommand](commands.md#lockattributeitemlistcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `lockAttributeLevels` | массив: длина u8, элементы int32 BE (4 байта) | vector.<int> | rotl 4 |  |
| 2 | `lootId` | строка: u16 длина + UTF-8 | string |  |  |
| 3 | `itemId` | float64 BE (8 байт) | number |  |  |
| 4 | `upgradeLevel` | int32 BE (4 байта) | int | rotl 13 |  |
| 5 | `attributes` | массив модулей: длина u8, у каждого int16 id + поля | vector.<unstableattributemodule> |  | элементы — [UnstableAttributeModule](modules.md#unstableattributemodule) или наследники |
| 6 | `lockCostLoot` | строка: u16 длина + UTF-8 | string |  |  |
| 7 | `restabilizeCostLootAmounts` | массив: длина u8, элементы int32 BE (4 байта) | vector.<int> | rotl 9 |  |
| 8 | `restabilizeCostLoot` | строка: u16 длина + UTF-8 | string |  |  |
| 9 | `lockCostLootAmounts` | массив: длина u8, элементы int32 BE (4 байта) | vector.<int> | rotl 16 |  |

<a id="logmessengerprioritymodule"></a>
### LogMessengerPriorityModule

| | |
|---|---|
| id | `202` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [LMBoxCollectionCancelledCommand](commands.md#lmboxcollectioncancelledcommand), [LMCollectAmmunitionCommand](commands.md#lmcollectammunitioncommand), [LMCollectBankingMultiplierCommand](commands.md#lmcollectbankingmultipliercommand), [LMCollectCreditsCommand](commands.md#lmcollectcreditscommand), [LMCollectExperiencePointsCommand](commands.md#lmcollectexperiencepointscommand), [LMCollectHonorPointsCommand](commands.md#lmcollecthonorpointscommand), [LMCollectLogFilesCommand](commands.md#lmcollectlogfilescommand), [LMCollectResourcesCommand](commands.md#lmcollectresourcescommand), [LMCollectUridiumCommand](commands.md#lmcollecturidiumcommand), [LMColletJackpotCommand](commands.md#lmcolletjackpotcommand), [LMDiscountInfoCommand](commands.md#lmdiscountinfocommand), [LMGGEnergyCollectedCommand](commands.md#lmggenergycollectedcommand), [LMInvisibilityDetectorInfoCommand](commands.md#lminvisibilitydetectorinfocommand), [LMItemCollectedCommand](commands.md#lmitemcollectedcommand), [LMJackpotLeftShipsCommand](commands.md#lmjackpotleftshipscommand), [LMLootCollectedCommand](commands.md#lmlootcollectedcommand), [LMMineExplodedCommand](commands.md#lmmineexplodedcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `priorityModeValue` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `PRIORITYMODE_STANDARD` | int | `0` |
| `PRIORITYMODE_HIGH_PRIORITY` | int | `1` |
| `PRIORITYMODE__MAX` | int | `2` |

<a id="lootmodule"></a>
### LootModule

| | |
|---|---|
| id | `2016` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [AbsUserMessageInfoCommand](commands.md#absusermessageinfocommand), [CannonUnstableModuleModule](modules.md#cannonunstablemodulemodule), [DispatchLootMessageCommand](commands.md#dispatchlootmessagecommand), [DispatchSlotModule](modules.md#dispatchslotmodule), [QuestDefinitionModule](modules.md#questdefinitionmodule), [UnstableModuleModule](modules.md#unstablemodulemodule) |
| в записях сессий | не встречался |
| в коде бота | `KillModule`, `MimesisModule`, `QuestBook`, `Targets` |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `lootId` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `amount` | int32 BE (4 байта) | int | rotl 26 |  |
| 3 | `modifier` | строка: u16 длина + UTF-8 | string |  |  |

<a id="lootprobabilitymodule"></a>
### LootProbabilityModule

| | |
|---|---|
| id | `-13889` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [ApotheosisRewardModule](modules.md#apotheosisrewardmodule), [ArmoryUnlockLootShowListCommand](commands.md#armoryunlocklootshowlistcommand), [Birthday2025GateRewardCommand](commands.md#birthday2025gaterewardcommand), [VoyagersGateStarRewardCommand](commands.md#voyagersgatestarrewardcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `maxLootAmount` | int32 BE (4 байта) | int | rotl 10 |  |
| 2 | `lootId` | строка: u16 длина + UTF-8 | string |  |  |
| 3 | `minLootAmount` | int32 BE (4 байта) | int | rotl 12 |  |
| 4 | `probabilityPercentage` | float64 BE (8 байт) | number |  |  |

<a id="memberloggedoutmodule"></a>
### MemberLoggedOutModule

| | |
|---|---|
| id | `-31428` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| родитель | [PlayerAttributeModule](modules.md#playerattributemodule) |
| в записях сессий | не встречался |
| в коде бота | `World` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [PlayerAttributeModule](modules.md#playerattributemodule) |
| 2 | `loggedOut` | bool (1 байт: 0/1) | boolean |  |  |

<a id="messagekeylistwildcardmodule"></a>
### MessageKeyListWildcardModule

| | |
|---|---|
| id | `11245` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [MessageKeyListWildcardCommand](commands.md#messagekeylistwildcardcommand), [WildcardMessageModule](modules.md#wildcardmessagemodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `baseKeyType` | модуль: int16 id + поля (0 — null) | replacementtypemodule |  | [ReplacementTypeModule](modules.md#replacementtypemodule) |
| 2 | `wildCardReplacements` | массив модулей: длина u8, у каждого int16 id + поля | vector.<messagewildcardreplacementmodule> |  | элементы — [MessageWildcardReplacementModule](modules.md#messagewildcardreplacementmodule) или наследники |
| 3 | `baseKey` | строка: u16 длина + UTF-8 | string |  |  |
| 4 | `textStyle` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `TEXTSTYLE_STANDARD` | int | `0` |
| `TEXTSTYLE_RED` | int | `1` |
| `TEXTSTYLE__MAX` | int | `2` |

<a id="messagemodule"></a>
### MessageModule

| | |
|---|---|
| id | `6163` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| наследники | [WildcardMessageModule](modules.md#wildcardmessagemodule) |
| встречается внутри | [MessageCommand](commands.md#messagecommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело пустое: на проводе только `id:int16`.

<a id="messagequeuemodule"></a>
### MessageQueueModule

| | |
|---|---|
| id | `249` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `messageQueue` | массив модулей: длина u8, у каждого int16 id + поля | vector.<activationrequest> |  | элементы — [ActivationRequest](requests.md#activationrequest) или наследники |

<a id="messagewildcardreplacementmodule"></a>
### MessageWildcardReplacementModule

| | |
|---|---|
| id | `48` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [MessageKeyListWildcardModule](modules.md#messagekeylistwildcardmodule), [MessageLocalizedWildcardCommand](commands.md#messagelocalizedwildcardcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `wildcard` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `replacement` | строка: u16 длина + UTF-8 | string |  |  |
| 3 | `replacementType` | модуль: int16 id + поля (0 — null) | replacementtypemodule |  | [ReplacementTypeModule](modules.md#replacementtypemodule) |

<a id="mileagemarketpackagemodule"></a>
### MileageMarketPackageModule

| | |
|---|---|
| id | `-3078` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [MileageMarketInfoCommand](commands.md#mileagemarketinfocommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `discountPerStep` | float32 BE (4 байта) | number |  |  |
| 2 | `imageKey` | строка: u16 длина + UTF-8 | string |  |  |
| 3 | `isBought` | bool (1 байт: 0/1) | boolean |  |  |
| 4 | `packagePrice` | строка: u16 длина + UTF-8 | string |  |  |
| 5 | `packageId` | строка: u16 длина + UTF-8 | string |  |  |
| 6 | `maxDiscountSteps` | int32 BE (4 байта) | int | rotl 21 |  |
| 7 | `priority` | int32 BE (4 байта) | int | rotl 27 |  |
| 8 | `claimedDiscountSteps` | int32 BE (4 байта) | int | rotl 19 |  |

<a id="miniclientitemrewardmodule"></a>
### MiniClientItemRewardModule

| | |
|---|---|
| id | `3997` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [MiniClientRewardInfoCommand](commands.md#miniclientrewardinfocommand) |
| в записях сессий | не встречался |
| в коде бота | `MiniClientReward` |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `lootId` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `special` | bool (1 байт: 0/1) | boolean |  |  |
| 3 | `amount` | int32 BE (4 байта) | int | rotl 16 |  |

<a id="minimapstrategymodule"></a>
### MinimapStrategyModule

| | |
|---|---|
| id | `-26660` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [PetActivationCommand](commands.md#petactivationcommand), [PetHeroActivationCommand](commands.md#petheroactivationcommand), [ShipCreateCommand](commands.md#shipcreatecommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `minimapStrategy` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `MINIMAPSTRATEGY_DEFAULT` | int | `0` |
| `MINIMAPSTRATEGY_RED_AND_BLUE` | int | `1` |
| `MINIMAPSTRATEGY_COMPANY_COLORS` | int | `2` |
| `MINIMAPSTRATEGY_PLAYER_NPC_AND_INVADERS` | int | `3` |
| `MINIMAPSTRATEGY__MAX` | int | `4` |

<a id="monthlydeluxerewardmodule"></a>
### MonthlyDeluxeRewardModule

| | |
|---|---|
| id | `18434` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [MonthlyDeluxeInfoCommand](commands.md#monthlydeluxeinfocommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `amount` | int32 BE (4 байта) | int | rotl 25 |  |
| 2 | `lootId` | строка: u16 длина + UTF-8 | string |  |  |

<a id="orecountmodule"></a>
### OreCountModule

| | |
|---|---|
| id | `105` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [AttributeOreCountUpdateCommand](commands.md#attributeorecountupdatecommand), [LMCollectResourcesCommand](commands.md#lmcollectresourcescommand), [LabRefinementRequest](requests.md#labrefinementrequest), [LabUpdateItemRequest](requests.md#labupdateitemrequest), [TradeSellOreRequest](requests.md#tradesellorerequest), [UpdateItemModule](modules.md#updateitemmodule) |
| в записях сессий | не встречался |
| в коде бота | `Actions`, `World` (создаёт) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `oreType` | модуль: int16 id + поля (0 — null) | oretypemodule |  | [OreTypeModule](modules.md#oretypemodule) |
| 2 | `count` | float64 BE (8 байт) | number |  |  |

<a id="orepricemodule"></a>
### OrePriceModule

| | |
|---|---|
| id | `129` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [TradeReplyCommand](commands.md#tradereplycommand) |
| в записях сессий | не встречался |
| в коде бота | `World` |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `oreType` | модуль: int16 id + поля (0 — null) | oretypemodule |  | [OreTypeModule](modules.md#oretypemodule) |
| 2 | `price` | int32 BE (4 байта) | int | rotl 30 |  |

<a id="oretypemodule"></a>
### OreTypeModule

| | |
|---|---|
| id | `-28083` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [AddOreCommand](commands.md#addorecommand), [MapEventOreCommand](commands.md#mapeventorecommand), [OreCountModule](modules.md#orecountmodule), [OrePriceModule](modules.md#orepricemodule) |
| в записях сессий | не встречался |
| в коде бота | `Actions`, `BotConfig`, `CraftWatch`, `Enricher`, `Hud`, `OreMaps`, `PalladiumModule`, `QuestModule`, `QuestTargets`, `SkylabCare`, `Stats`, `WorldSnapshot` (создаёт) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `typeValue` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `ORETYPE_PROMETIUM` | int | `0` |
| `ORETYPE_ENDURIUM` | int | `1` |
| `ORETYPE_TERBIUM` | int | `2` |
| `ORETYPE_XENOMIT` | int | `3` |
| `ORETYPE_PROMETID` | int | `4` |
| `ORETYPE_DURANIUM` | int | `5` |
| `ORETYPE_PROMERIUM` | int | `6` |
| `ORETYPE_SEPROM` | int | `7` |
| `ORETYPE_PALLADIUM` | int | `8` |
| `ORETYPE_MUCOSUM` | int | `9` |
| `ORETYPE_BOLTRUM` | int | `10` |
| `ORETYPE_SCRAPIUM` | int | `11` |
| `ORETYPE_PRISMATIUM` | int | `12` |
| `ORETYPE_PROXIM` | int | `13` |
| `ORETYPE_DUOTHRIN` | int | `14` |
| `ORETYPE_TRITTOTHRIN` | int | `15` |
| `ORETYPE_QUADROTHRIN` | int | `16` |
| `ORETYPE_KYHALON` | int | `17` |
| `ORETYPE_TETRATHRIN` | int | `18` |
| `ORETYPE_BIFENON` | int | `19` |
| `ORETYPE_INDOCTRINEOIL` | int | `20` |
| `ORETYPE_HYBRID_ALLOY` | int | `21` |
| `ORETYPE_RINUSK` | int | `22` |
| `ORETYPE_BLACKLIGHT_TRACE` | int | `23` |
| `ORETYPE_MINDFIRE_CEREBRUM` | int | `24` |
| `ORETYPE_TARNOM` | int | `25` |
| `ORETYPE_OPITITE` | int | `26` |
| `ORETYPE_CHROMIN` | int | `27` |
| `ORETYPE_OSMIUM` | int | `28` |
| `ORETYPE_CANDY_CORN` | int | `29` |
| `ORETYPE_AXION` | int | `30` |
| `ORETYPE_ISOCHRONATE` | int | `31` |
| `ORETYPE_CHAOS_FRAGMENT` | int | `32` |
| `ORETYPE_CHAROPOS_SHARD` | int | `33` |
| `ORETYPE_STYXUS_SHARD` | int | `34` |
| `ORETYPE_BYTE_REMNANT` | int | `35` |
| `ORETYPE_AGATE_SPLINTER` | int | `36` |
| `ORETYPE_CHAMPION_TOKEN` | int | `37` |
| `ORETYPE_FLOWER_TOKEN` | int | `38` |
| `ORETYPE_GOLDEN_CANDY_CORN` | int | `39` |
| `ORETYPE_ETERNAL_FRAGMENT` | int | `40` |
| `ORETYPE_INDOCTRINE_ACCELERATOR` | int | `41` |
| `ORETYPE_GGEU` | int | `42` |
| `ORETYPE_HYDRA_ALLOY` | int | `43` |
| `ORETYPE_NEPTUNE_ALLOY` | int | `44` |
| `ORETYPE_TRISKELION_ALLOY` | int | `45` |
| `ORETYPE_PERMIT` | int | `46` |
| `ORETYPE_QUICKCOUPON` | int | `47` |
| `ORETYPE_SOLIDUS` | int | `48` |
| `ORETYPE_DIAMETRION` | int | `49` |
| `ORETYPE_POLYCHROMIUM` | int | `50` |
| `ORETYPE_PERMIT_PLUS` | int | `51` |
| `ORETYPE_LUMINIUM` | int | `52` |
| `ORETYPE_EVOCATION_CHIP` | int | `53` |
| `ORETYPE_SEASON_PASS_GOLD_VOUCHER` | int | `54` |
| `ORETYPE_NEU` | int | `55` |
| `ORETYPE_INFILTRATOR_FRAGMENT` | int | `56` |
| `ORETYPE_MILEAGE_COIN` | int | `57` |
| `ORETYPE_CALLING_CHIP` | int | `58` |
| `ORETYPE_STELLAR_COIN` | int | `59` |
| `ORETYPE_NEUTRON_SHARD` | int | `60` |
| `ORETYPE_ARMORY_TOKEN` | int | `61` |
| `ORETYPE_ARMORY_TOKEN_MEGA` | int | `62` |
| `ORETYPE_PULSE_CORE` | int | `63` |
| `ORETYPE_GALAXY_COUPON` | int | `64` |
| `ORETYPE_QUANTUM_PRISM` | int | `65` |
| `ORETYPE_TRINITY_TOKEN` | int | `66` |
| `ORETYPE_XYRALITH` | int | `67` |
| `ORETYPE_VOYAGERS_TOKEN` | int | `68` |
| `ORETYPE_ETHER_SHARD` | int | `69` |
| `ORETYPE_OUROBOROS_ALLOY` | int | `70` |
| `ORETYPE_UMBRA_ALLOY` | int | `71` |
| `ORETYPE__MAX` | int | `72` |

<a id="partnertypemodule"></a>
### PartnerTypeModule

| | |
|---|---|
| id | `3261` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [MapAssetAddBillboardCommand](commands.md#mapassetaddbillboardcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `typeValue` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `PARTNERTYPE_ANTEC` | int | `0` |
| `PARTNERTYPE_DARKORBIT` | int | `1` |
| `PARTNERTYPE_RAZER` | int | `2` |
| `PARTNERTYPE_ROCCAT` | int | `3` |
| `PARTNERTYPE_FROST` | int | `4` |
| `PARTNERTYPE__MAX` | int | `5` |

<a id="passitemmodule"></a>
### PassItemModule

| | |
|---|---|
| id | `31788` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [PassEventCommand](commands.md#passeventcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `level` | int32 BE (4 байта) | int | rotl 25 |  |
| 2 | `lootId` | строка: u16 длина + UTF-8 | string |  |  |
| 3 | `amount` | int32 BE (4 байта) | int | rotl 7 |  |
| 4 | `statusType` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `PASSITEMSTATUSTYPE_LOCK` | int | `0` |
| `PASSITEMSTATUSTYPE_CLAIMED` | int | `1` |
| `PASSITEMSTATUSTYPE_CLAIMABLE` | int | `2` |
| `PASSITEMSTATUSTYPE_BELOW_LEVEL` | int | `3` |
| `PASSITEMSTATUSTYPE__MAX` | int | `4` |

<a id="petgeartypemodule"></a>
### PetGearTypeModule

| | |
|---|---|
| id | `164` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [PetGearActivationChangeCommand](commands.md#petgearactivationchangecommand), [PetGearActivationRequest](requests.md#petgearactivationrequest), [PetGearAddCommand](commands.md#petgearaddcommand), [PetGearRemoveCommand](commands.md#petgearremovecommand), [PetGearSelectCommand](commands.md#petgearselectcommand), [PetLocatorGearInitializationCommand](commands.md#petlocatorgearinitializationcommand) |
| в записях сессий | не встречался |
| в коде бота | `Actions`, `BehemothModule`, `BotConfig`, `BotModule`, `GateKamikaze`, `GateModule`, `Hud`, `ItemCatalog`, `KillModule`, `LowModule`, `MimesisModule`, `PetCare` (создаёт) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `typeValue` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `PETGEARTYPE_BEHAVIOR` | int | `0` |
| `PETGEARTYPE_PASSIVE` | int | `1` |
| `PETGEARTYPE_GUARD` | int | `2` |
| `PETGEARTYPE_GEAR` | int | `3` |
| `PETGEARTYPE_AUTO_LOOT` | int | `4` |
| `PETGEARTYPE_AUTO_RESOURCE_COLLECTION` | int | `5` |
| `PETGEARTYPE_ENEMY_LOCATOR` | int | `6` |
| `PETGEARTYPE_RESOURCE_LOCATOR` | int | `7` |
| `PETGEARTYPE_TRADE_POD` | int | `8` |
| `PETGEARTYPE_REPAIR_PET` | int | `9` |
| `PETGEARTYPE_KAMIKAZE` | int | `10` |
| `PETGEARTYPE_COMBO_SHIP_REPAIR` | int | `11` |
| `PETGEARTYPE_COMBO_GUARD` | int | `12` |
| `PETGEARTYPE_ADMIN` | int | `13` |
| `PETGEARTYPE_FRIENDLY_SACRIFICE` | int | `14` |
| `PETGEARTYPE_RETARGETING` | int | `15` |
| `PETGEARTYPE_HP_LINK` | int | `16` |
| `PETGEARTYPE_MEGA_MINE` | int | `17` |
| `PETGEARTYPE_COMBAT_BEACON` | int | `18` |
| `PETGEARTYPE_HP_BEACON` | int | `19` |
| `PETGEARTYPE_HEAT_RELEASE` | int | `20` |
| `PETGEARTYPE__MAX` | int | `21` |

<a id="playerattributemodule"></a>
### PlayerAttributeModule

| | |
|---|---|
| id | `-32446` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| наследники | [ActivityModule](modules.md#activitymodule), [ClanModule](modules.md#clanmodule), [CloakDeviceActivityModule](modules.md#cloakdeviceactivitymodule), [FactionModule](modules.md#factionmodule), [FightActivityModule](modules.md#fightactivitymodule), [HealthModule](modules.md#healthmodule), [InvitationBlockModule](modules.md#invitationblockmodule), [LevelModule](modules.md#levelmodule), [LocationModule](modules.md#locationmodule), [MemberLoggedOutModule](modules.md#memberloggedoutmodule), [RaidGateGameStageModule](modules.md#raidgategamestagemodule), [ShipIconModule](modules.md#shipiconmodule), [TargetModule](modules.md#targetmodule) |
| встречается внутри | [GroupMemberUpdateCommand](commands.md#groupmemberupdatecommand), [PlayerUpdateCommand](commands.md#playerupdatecommand) |
| в записях сессий | не встречался |
| в коде бота | `World` |

Тело пустое: на проводе только `id:int16`.

<a id="plutusscoreentrymodule"></a>
### PlutusScoreEntryModule

| | |
|---|---|
| id | `-12487` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [PlutusInfoCommand](commands.md#plutusinfocommand), [PlutusPointsUpdateCommand](commands.md#plutuspointsupdatecommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `timeInSeconds` | int32 BE (4 байта) | int | rotl 28 |  |
| 2 | `score` | int32 BE (4 байта) | int | rotl 10 |  |

<a id="poidesignmodule"></a>
### POIDesignModule

| | |
|---|---|
| id | `6675` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [MapAddPOICommand](commands.md#mapaddpoicommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `designValue` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `POIDESIGN_NONE` | int | `0` |
| `POIDESIGN_ASTEROIDS` | int | `1` |
| `POIDESIGN_ASTEROIDS_BLUE` | int | `2` |
| `POIDESIGN_ASTEROIDS_MIXED_WITH_SCRAP` | int | `3` |
| `POIDESIGN_SCRAP` | int | `4` |
| `POIDESIGN_NEBULA` | int | `5` |
| `POIDESIGN_SIMPLE` | int | `6` |
| `POIDESIGN_SECTOR_CONTROL_HOME_ZONE` | int | `7` |
| `POIDESIGN_SECTOR_CONTROL_SECTOR_ZONE` | int | `8` |
| `POIDESIGN_ACTIVATION_ZONE` | int | `9` |
| `POIDESIGN_OUTLINE_ZONE` | int | `10` |
| `POIDESIGN_PET_DISRUPTION_ZONE` | int | `11` |
| `POIDESIGN_STREUNER_ASTEROIDS` | int | `12` |
| `POIDESIGN_SIMPLE_LOW_ONLY` | int | `13` |
| `POIDESIGN_Z_GATE_ASTEROIDS` | int | `14` |
| `POIDESIGN_Z_GATE_ASTEROIDS_SPARSE` | int | `15` |
| `POIDESIGN_Z_GATE_ASTEROIDS_ICE` | int | `16` |
| `POIDESIGN__MAX` | int | `17` |

<a id="poitypemodule"></a>
### POITypeModule

| | |
|---|---|
| id | `6674` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [MapAddPOICommand](commands.md#mapaddpoicommand) |
| в записях сессий | не встречался |
| в коде бота | `LowModule`, `MapFeatures`, `MinimapPanel`, `Navigator`, `PathFinder`, `World`, `WorldSnapshot`, `ZoneGeometry` |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `typeValue` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `POITYPE_GENERIC` | int | `0` |
| `POITYPE_FACTORIZED` | int | `1` |
| `POITYPE_TRIGGER` | int | `2` |
| `POITYPE_DAMAGE` | int | `3` |
| `POITYPE_HEALING` | int | `4` |
| `POITYPE_NO_ACCESS` | int | `5` |
| `POITYPE_FACTION_NO_ACCESS` | int | `6` |
| `POITYPE_ENTER_LEAVE` | int | `7` |
| `POITYPE_RADIATION` | int | `8` |
| `POITYPE_CAGE` | int | `9` |
| `POITYPE_MINE_FIELD` | int | `10` |
| `POITYPE_BUFF_ZONE` | int | `11` |
| `POITYPE_SECTOR_CONTROL_HOME_ZONE` | int | `12` |
| `POITYPE_SECTOR_CONTROL_SECTOR_ZONE` | int | `13` |
| `POITYPE_ACTIVATION_ZONE` | int | `14` |
| `POITYPE_OUTLINE_ZONE` | int | `15` |
| `POITYPE_EQUIPPABLE_ZONE` | int | `16` |
| `POITYPE_PET_DISRUPTION_ZONE` | int | `17` |
| `POITYPE_Z_GATE_ASTEROIDS` | int | `18` |
| `POITYPE__MAX` | int | `19` |

<a id="pricemodule"></a>
### PriceModule

| | |
|---|---|
| id | `13131` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [KillScreenOptionModule](modules.md#killscreenoptionmodule) |
| в записях сессий | не встречался |
| в коде бота | `Revive`, `WorldSnapshot` |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `type` | int16 BE (2 байта) | short |  |  |
| 2 | `amount` | int32 BE (4 байта) | int | rotl 18 |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `CURRENCYTYPE_CREDITS` | int | `0` |
| `CURRENCYTYPE_URIDIUM` | int | `1` |
| `CURRENCYTYPE__MAX` | int | `2` |

<a id="qualitysettingsmodule"></a>
### QualitySettingsModule

| | |
|---|---|
| id | `269` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [UserSettingsCommand](commands.md#usersettingscommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `notSet` | bool (1 байт: 0/1) | boolean |  |  |
| 2 | `qualityAttack` | int16 BE (2 байта) | short | rotl 3 |  |
| 3 | `qualityBackground` | int16 BE (2 байта) | short | rotl 13 |  |
| 4 | `qualityPresetting` | int16 BE (2 байта) | short | rotl 6 |  |
| 5 | `qualityCustomized` | bool (1 байт: 0/1) | boolean |  |  |
| 6 | `qualityPOIzone` | int16 BE (2 байта) | short | rotl 5 |  |
| 7 | `qualityShip` | int16 BE (2 байта) | short | rotl 5 |  |
| 8 | `qualityEngine` | int16 BE (2 байта) | short | rotl 3 |  |
| 9 | `qualityExplosion` | int16 BE (2 байта) | short | rotl 6 |  |
| 10 | `qualityCollectables` | int16 BE (2 байта) | short | rotl 15 |  |
| 11 | `qualityEffect` | int16 BE (2 байта) | short | rotl 6 |  |

<a id="questacceptabilitystatusmodule"></a>
### QuestAcceptabilityStatusModule

| | |
|---|---|
| id | `10101` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [BattlePassQuestModule](modules.md#battlepassquestmodule), [DiminishingQuestAcceptQuestRequest](requests.md#diminishingquestacceptquestrequest), [DiminishingQuestAcceptQuestResponse](other.md#diminishingquestacceptquestresponse), [DiminishingQuestInitializationCommand](commands.md#diminishingquestinitializationcommand), [DiminishingQuestRemoveQuestCommand](commands.md#diminishingquestremovequestcommand), [QuestSlimInfoModule](modules.md#questsliminfomodule) |
| в записях сессий | не встречался |
| в коде бота | `Actions`, `Quests` (создаёт) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `type` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `ACCEPTABILITYTYPE_NOT_ACCEPTABLE` | int | `0` |
| `ACCEPTABILITYTYPE_NOT_STARTED` | int | `1` |
| `ACCEPTABILITYTYPE_RUNNING` | int | `2` |
| `ACCEPTABILITYTYPE_COMPLETED` | int | `3` |
| `ACCEPTABILITYTYPE_DISABLED` | int | `4` |
| `ACCEPTABILITYTYPE__MAX` | int | `5` |

<a id="questcasemodule"></a>
### QuestCaseModule

| | |
|---|---|
| id | `2000` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [QuestDefinitionModule](modules.md#questdefinitionmodule), [QuestElementModule](modules.md#questelementmodule) |
| в записях сессий | не встречался |
| в коде бота | `QuestBook` |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `id` | int32 BE (4 байта) | int | rotl 11 |  |
| 2 | `active` | bool (1 байт: 0/1) | boolean |  |  |
| 3 | `mandatory` | bool (1 байт: 0/1) | boolean |  |  |
| 4 | `ordered` | bool (1 байт: 0/1) | boolean |  |  |
| 5 | `mandatoryCount` | int32 BE (4 байта) | int | rotl 31 |  |
| 6 | `modifier` | массив модулей: длина u8, у каждого int16 id + поля | vector.<questelementmodule> |  | элементы — [QuestElementModule](modules.md#questelementmodule) или наследники |

<a id="questchallengeratingmodule"></a>
### QuestChallengeRatingModule

| | |
|---|---|
| id | `4321` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [QuestInfoCommand](commands.md#questinfocommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `name` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `epppLink` | строка: u16 длина + UTF-8 | string |  |  |
| 3 | `rank` | int32 BE (4 байта) | int | rotl 13 |  |
| 4 | `rating` | int32 BE (4 байта) | int | rotl 17 |  |
| 5 | `diffToFirst` | int32 BE (4 байта) | int | rotl 25 |  |

<a id="questconditionmodule"></a>
### QuestConditionModule

| | |
|---|---|
| id | `2002` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [QuestConditionModule](modules.md#questconditionmodule), [QuestElementModule](modules.md#questelementmodule) |
| в записях сессий | не встречался |
| в коде бота | `QuestBook`, `QuestTexts`, `Quests` |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `id` | int32 BE (4 байта) | int | rotl 27 |  |
| 2 | `matches` | массив: длина u8, элементы строка: u16 длина + UTF-8 | vector.<string> |  |  |
| 3 | `type` | int16 BE (2 байта) | short |  |  |
| 4 | `displayType` | int16 BE (2 байта) | short |  |  |
| 5 | `targetValue` | float64 BE (8 байт) | number |  |  |
| 6 | `mandatory` | bool (1 байт: 0/1) | boolean |  |  |
| 7 | `state` | модуль: int16 id + поля (0 — null) | questconditionstatemodule |  | [QuestConditionStateModule](modules.md#questconditionstatemodule) |
| 8 | `subConditions` | массив модулей: длина u8, у каждого int16 id + поля | vector.<questconditionmodule> |  | элементы — [QuestConditionModule](modules.md#questconditionmodule) или наследники |

Константы:

| имя | тип | значение |
|---|---|---|
| `CONDITIONTYPE_QUESTCASE` | int | `0` |
| `CONDITIONTYPE_TIMER` | int | `1` |
| `CONDITIONTYPE_HASTE` | int | `2` |
| `CONDITIONTYPE_ENDURANCE` | int | `3` |
| `CONDITIONTYPE_COUNTDOWN` | int | `4` |
| `CONDITIONTYPE_COLLECT` | int | `5` |
| `CONDITIONTYPE_KILL_NPC` | int | `6` |
| `CONDITIONTYPE_DAMAGE` | int | `7` |
| `CONDITIONTYPE_AVOID_DAMAGE` | int | `8` |
| `CONDITIONTYPE_TAKE_DAMAGE` | int | `9` |
| `CONDITIONTYPE_AVOID_DEATH` | int | `10` |
| `CONDITIONTYPE_COORDINATES` | int | `11` |
| `CONDITIONTYPE_DISTANCE` | int | `12` |
| `CONDITIONTYPE_TRAVEL` | int | `13` |
| `CONDITIONTYPE_FUEL_SHORTAGE` | int | `14` |
| `CONDITIONTYPE_PROXIMITY` | int | `15` |
| `CONDITIONTYPE_MAP` | int | `16` |
| `CONDITIONTYPE_MAP_DIVERSE` | int | `17` |
| `CONDITIONTYPE_EMPTY` | int | `18` |
| `CONDITIONTYPE_MISCELLANEOUS` | int | `19` |
| `CONDITIONTYPE_AMMUNITION` | int | `20` |
| `CONDITIONTYPE_SAVE_AMMUNITION` | int | `21` |
| `CONDITIONTYPE_SPEND_AMMUNITION` | int | `22` |
| `CONDITIONTYPE_SALVAGE` | int | `23` |
| `CONDITIONTYPE_STEAL` | int | `24` |
| `CONDITIONTYPE_KILL` | int | `25` |
| `CONDITIONTYPE_DEAL_DAMAGE` | int | `26` |
| `CONDITIONTYPE_KILL_NPCS` | int | `27` |
| `CONDITIONTYPE_KILL_PLAYERS` | int | `28` |
| `CONDITIONTYPE_DAMAGE_NPCS` | int | `29` |
| `CONDITIONTYPE_DAMAGE_PLAYERS` | int | `30` |
| `CONDITIONTYPE_DAMAGE_ENEMY_PLAYERS` | int | `31` |
| `CONDITIONTYPE_KILL_MAPASSETS` | int | `32` |
| `CONDITIONTYPE_DAMAGE_MAPASSETS` | int | `33` |
| `CONDITIONTYPE_VISIT_MAP` | int | `34` |
| `CONDITIONTYPE_DIE` | int | `35` |
| `CONDITIONTYPE_AVOID_KILL_NPC` | int | `36` |
| `CONDITIONTYPE_AVOID_KILL_NPCS` | int | `37` |
| `CONDITIONTYPE_AVOID_KILL_PLAYERS` | int | `38` |
| `CONDITIONTYPE_AVOID_DAMAGE_NPCS` | int | `39` |
| `CONDITIONTYPE_AVOID_DAMAGE_PLAYERS` | int | `40` |
| `CONDITIONTYPE_PREVENT` | int | `41` |
| `CONDITIONTYPE_JUMP` | int | `42` |
| `CONDITIONTYPE_AVOID_JUMP` | int | `43` |
| `CONDITIONTYPE_STEADINESS` | int | `44` |
| `CONDITIONTYPE_MULTIPLIER` | int | `45` |
| `CONDITIONTYPE_STAY_AWAY` | int | `46` |
| `CONDITIONTYPE_IN_GROUP` | int | `47` |
| `CONDITIONTYPE_KILL_ANY` | int | `48` |
| `CONDITIONTYPE_WEB` | int | `49` |
| `CONDITIONTYPE_CLIENT` | int | `50` |
| `CONDITIONTYPE_CARGO` | int | `51` |
| `CONDITIONTYPE_SELL_ORE` | int | `52` |
| `CONDITIONTYPE_LEVEL` | int | `53` |
| `CONDITIONTYPE_USER_DEFINED` | int | `54` |
| `CONDITIONTYPE_COLLECT_BONUS_BOX` | int | `55` |
| `CONDITIONTYPE_FINISH_QUEST` | int | `56` |
| `CONDITIONTYPE_QUICK_BUY` | int | `57` |
| `CONDITIONTYPE_ENTER_GROUP` | int | `58` |
| `CONDITIONTYPE_RESTRICT_AMMUNITION_KILL_NPC` | int | `59` |
| `CONDITIONTYPE_RESTRICT_AMMUNITION_KILL_PLAYER` | int | `60` |
| `CONDITIONTYPE_KILL_PLAYER` | int | `61` |
| `CONDITIONTYPE_VISIT_QUEST_GIVER` | int | `62` |
| `CONDITIONTYPE_REAL_TIME_HASTE` | int | `63` |
| `CONDITIONTYPE_BELOW_HONOUR` | int | `64` |
| `CONDITIONTYPE_SPECIAL_HONOUR` | int | `65` |
| `CONDITIONTYPE_IN_CLAN` | int | `66` |
| `CONDITIONTYPE_COLLECT_LOOT` | int | `67` |
| `CONDITIONTYPE_FINISH_STARTER_GATE` | int | `68` |
| `CONDITIONTYPE_REFINE_ORE` | int | `69` |
| `CONDITIONTYPE_PUT_ITEM_IN_SLOT_BAR` | int | `70` |
| `CONDITIONTYPE_VISIT_MAP_TYPE` | int | `71` |
| `CONDITIONTYPE_USE_ORE_UPDATE` | int | `72` |
| `CONDITIONTYPE_VISIT_JUMP_GATE_TO_MAP_TYPE` | int | `73` |
| `CONDITIONTYPE_ACTIVATE_MAP_ASSET_TYPE` | int | `74` |
| `CONDITIONTYPE_VISIT_MAP_ASSET` | int | `75` |
| `CONDITIONTYPE_UPDATE_SKYLAB_TO_LEVEL` | int | `76` |
| `CONDITIONTYPE_ON_MAP` | int | `77` |
| `CONDITIONTYPE_BEACON_TAKEOVER` | int | `78` |
| `CONDITIONTYPE_FINISH_GALAXY_GATE` | int | `79` |
| `CONDITIONTYPE_FINISH_GALAXY_GATES` | int | `80` |
| `CONDITIONTYPE_GAIN_INFLUENCE` | int | `81` |
| `CONDITIONTYPE_GENERIC_TEXT` | int | `82` |
| `CONDITIONTYPE_DISRUPTED` | int | `83` |
| `CONDITIONTYPE_REAL_TIME_DATE_HASTE` | int | `84` |
| `CONDITIONTYPE_COLLECT_BUILT_RECIPE` | int | `85` |
| `CONDITIONTYPE_COLLECT_BONUS_BOX_TYPE` | int | `86` |
| `CONDITIONTYPE_COMPLETED_OBJECTIVES` | int | `87` |
| `CONDITIONTYPE_ACTIVATE_CPU` | int | `88` |
| `CONDITIONTYPE_SPEND_ITEM` | int | `89` |
| `CONDITIONTYPE_CLEAR_GALAXY_GATE_WAVE` | int | `90` |
| `CONDITIONTYPE_SCORE_ROGUE_LITE` | int | `91` |
| `CONDITIONTYPE_COLLECT_BOOTY_BOX_TYPE` | int | `92` |
| `CONDITIONTYPE_SPEND_RECIPE_INGREDIENTS` | int | `93` |
| `CONDITIONTYPE_HAS_GOLD_PASS` | int | `94` |
| `CONDITIONTYPE_COMPLETE_SEASON_PASS_QUESTS` | int | `95` |
| `CONDITIONTYPE_LOGIN` | int | `96` |
| `CONDITIONTYPE_DURING_EVENT` | int | `97` |
| `CONDITIONTYPE_COLLECT_SHIP_LOOT` | int | `98` |
| `CONDITIONTYPE_COLLECT_SHIP_DESIGN_LOOT` | int | `99` |
| `CONDITIONTYPE_RECHARGE_AMOUNT` | int | `100` |
| `CONDITIONTYPE_BOOSTER_AMOUNT` | int | `101` |
| `CONDITIONTYPE__MAX` | int | `102` |

<a id="questconditionstatemodule"></a>
### QuestConditionStateModule

| | |
|---|---|
| id | `2037` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [QuestConditionModule](modules.md#questconditionmodule), [QuestConditionUpdateCommand](commands.md#questconditionupdatecommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `currentValue` | float64 BE (8 байт) | number |  |  |
| 2 | `active` | bool (1 байт: 0/1) | boolean |  |  |
| 3 | `completed` | bool (1 байт: 0/1) | boolean |  |  |

<a id="questdefinitionmodule"></a>
### QuestDefinitionModule

| | |
|---|---|
| id | `2099` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [BattlePassQuestModule](modules.md#battlepassquestmodule), [DiminishingQuestInitializationCommand](commands.md#diminishingquestinitializationcommand), [EventQuestDefinitionModule](modules.md#eventquestdefinitionmodule), [QuestInfoCommand](commands.md#questinfocommand), [QuestInitializationCommand](commands.md#questinitializationcommand), [RecallBattlePassMissionModule](modules.md#recallbattlepassmissionmodule), [SeasonPassMissionModule](modules.md#seasonpassmissionmodule) |
| в записях сессий | не встречался |
| в коде бота | `QuestBook` |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `id` | int32 BE (4 байта) | int | rotl 17 |  |
| 2 | `types` | массив модулей: длина u8, у каждого int16 id + поля | vector.<questtypemodule> |  | элементы — [QuestTypeModule](modules.md#questtypemodule) или наследники |
| 3 | `rootCase` | модуль: int16 id + поля (0 — null) | questcasemodule |  | [QuestCaseModule](modules.md#questcasemodule) |
| 4 | `rewards` | массив модулей: длина u8, у каждого int16 id + поля | vector.<lootmodule> |  | элементы — [LootModule](modules.md#lootmodule) или наследники |
| 5 | `icons` | массив модулей: длина u8, у каждого int16 id + поля | vector.<questiconmodule> |  | элементы — [QuestIconModule](modules.md#questiconmodule) или наследники |
| 6 | `textKeyFoundation` | строка: u16 длина + UTF-8 | string |  |  |
| 7 | `portraitId` | строка: u16 длина + UTF-8 | string |  |  |
| 8 | `star` | int32 BE (4 байта) | int | rotl 31 |  |

<a id="questelementmodule"></a>
### QuestElementModule

| | |
|---|---|
| id | `2001` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [QuestCaseModule](modules.md#questcasemodule) |
| в записях сессий | не встречался |
| в коде бота | `QuestBook` |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `questCase` | модуль: int16 id + поля (0 — null) | questcasemodule |  | [QuestCaseModule](modules.md#questcasemodule) |
| 2 | `condition` | модуль: int16 id + поля (0 — null) | questconditionmodule |  | [QuestConditionModule](modules.md#questconditionmodule) |

<a id="questgivermodule"></a>
### QuestGiverModule

| | |
|---|---|
| id | `2085` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [QuestGiversAvailableCommand](commands.md#questgiversavailablecommand) |
| в записях сессий | не встречался |
| в коде бота | `QuestBook` |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `questGiverId` | int32 BE (4 байта) | int | rotl 20 |  |
| 2 | `mapObjectId` | int32 BE (4 байта) | int | rotl 5 |  |
| 3 | `toolTip` | модуль: int16 id + поля (0 — null) | messagekeylistwildcardcommand |  | [MessageKeyListWildcardCommand](commands.md#messagekeylistwildcardcommand) |

<a id="questiconmodule"></a>
### QuestIconModule

| | |
|---|---|
| id | `2100` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [QuestDefinitionModule](modules.md#questdefinitionmodule), [QuestSlimInfoModule](modules.md#questsliminfomodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `icon` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `ICONTYPE_KILL` | int | `0` |
| `ICONTYPE_COLLECT` | int | `1` |
| `ICONTYPE_DISCOVER` | int | `2` |
| `ICONTYPE_PVP` | int | `3` |
| `ICONTYPE_TIME` | int | `4` |
| `ICONTYPE_SUMMERGAMES3` | int | `5` |
| `ICONTYPE_WINTERGAMES09` | int | `6` |
| `ICONTYPE_HALLOWEEN2012` | int | `7` |
| `ICONTYPE_EPIC` | int | `8` |
| `ICONTYPE_DAILY_QUEST_DIFFICULTY_LEVEL_EASY` | int | `9` |
| `ICONTYPE_DAILY_QUEST_DIFFICULTY_LEVEL_MEDIUM` | int | `10` |
| `ICONTYPE_DAILY_QUEST_DIFFICULTY_LEVEL_HARD` | int | `11` |
| `ICONTYPE__MAX` | int | `12` |

<a id="questlocalizationmodule"></a>
### QuestLocalizationModule

| | |
|---|---|
| id | `-10465` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [QuestRequirementModule](modules.md#questrequirementmodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `textKeyFoundation` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `questId` | int32 BE (4 байта) | int | rotl 10 |  |

<a id="questrequirementmodule"></a>
### QuestRequirementModule

| | |
|---|---|
| id | `3366` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [QuestSlimInfoModule](modules.md#questsliminfomodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `requirementType` | int16 BE (2 байта) | short |  |  |
| 2 | `minValue` | float64 BE (8 байт) | number |  |  |
| 3 | `maxValue` | float64 BE (8 байт) | number |  |  |
| 4 | `matches` | массив модулей: длина u8, у каждого int16 id + поля | vector.<questlocalizationmodule> |  | элементы — [QuestLocalizationModule](modules.md#questlocalizationmodule) или наследники |
| 5 | `missingMatches` | массив модулей: длина u8, у каждого int16 id + поля | vector.<questlocalizationmodule> |  | элементы — [QuestLocalizationModule](modules.md#questlocalizationmodule) или наследники |

Константы:

| имя | тип | значение |
|---|---|---|
| `QUESTREQUIREMENTTYPE_LEVEL` | int | `0` |
| `QUESTREQUIREMENTTYPE_NUMBER_OF_QUESTS_ACCEPTED` | int | `1` |
| `QUESTREQUIREMENTTYPE_DATE` | int | `2` |
| `QUESTREQUIREMENTTYPE_PRE_QUEST` | int | `3` |
| `QUESTREQUIREMENTTYPE_HOURS_AFTER_QUEST` | int | `4` |
| `QUESTREQUIREMENTTYPE_EVENT` | int | `5` |
| `QUESTREQUIREMENTTYPE_EXCLUSIVE_POOL_QUEST_RUNNING` | int | `6` |
| `QUESTREQUIREMENTTYPE__MAX` | int | `7` |

<a id="questsettingsmodule"></a>
### QuestSettingsModule

| | |
|---|---|
| id | `17298` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [UserSettingsCommand](commands.md#usersettingscommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `attemptedFilter` | bool (1 байт: 0/1) | boolean |  |  |
| 2 | `unattemptedFilter` | bool (1 байт: 0/1) | boolean |  |  |
| 3 | `availableFilter` | bool (1 байт: 0/1) | boolean |  |  |
| 4 | `completedFilter` | bool (1 байт: 0/1) | boolean |  |  |
| 5 | `unavailableFilter` | bool (1 байт: 0/1) | boolean |  |  |
| 6 | `inLevelRangeFilter` | bool (1 байт: 0/1) | boolean |  |  |

<a id="questsliminfomodule"></a>
### QuestSlimInfoModule

| | |
|---|---|
| id | `2078` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [QuestListCommand](commands.md#questlistcommand), [QuestListUpdateCommand](commands.md#questlistupdatecommand) |
| в записях сессий | не встречался |
| в коде бота | `QuestBook` |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `questId` | int32 BE (4 байта) | int | rotl 29 |  |
| 2 | `rootCaseId` | int32 BE (4 байта) | int | rotl 4 |  |
| 3 | `minLevel` | int32 BE (4 байта) | int | rotl 2 |  |
| 4 | `priority` | int32 BE (4 байта) | int | rotl 7 |  |
| 5 | `types` | массив модулей: длина u8, у каждого int16 id + поля | vector.<questtypemodule> |  | элементы — [QuestTypeModule](modules.md#questtypemodule) или наследники |
| 6 | `icon` | модуль: int16 id + поля (0 — null) | questiconmodule |  | [QuestIconModule](modules.md#questiconmodule) |
| 7 | `acceptabilityStatus` | модуль: int16 id + поля (0 — null) | questacceptabilitystatusmodule |  | [QuestAcceptabilityStatusModule](modules.md#questacceptabilitystatusmodule) |
| 8 | `missingAcceptRequirements` | массив модулей: длина u8, у каждого int16 id + поля | vector.<questrequirementmodule> |  | элементы — [QuestRequirementModule](modules.md#questrequirementmodule) или наследники |
| 9 | `textKeyFoundation` | строка: u16 длина + UTF-8 | string |  |  |
| 10 | `portraitId` | строка: u16 длина + UTF-8 | string |  |  |
| 11 | `star` | int32 BE (4 байта) | int | rotl 21 |  |

<a id="questtypemodule"></a>
### QuestTypeModule

| | |
|---|---|
| id | `4141` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [QuestDefinitionModule](modules.md#questdefinitionmodule), [QuestSlimInfoModule](modules.md#questsliminfomodule) |
| в записях сессий | не встречался |
| в коде бота | `QuestBook`, `Quests` |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `type` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `QUESTTYPE_UNDEFINED` | int | `0` |
| `QUESTTYPE_STARTER` | int | `1` |
| `QUESTTYPE_MISSION` | int | `2` |
| `QUESTTYPE_DAILY` | int | `3` |
| `QUESTTYPE_CHALLENGE` | int | `4` |
| `QUESTTYPE_EVENT` | int | `5` |
| `QUESTTYPE_WEEKLY` | int | `6` |
| `QUESTTYPE_BATTLEPASS` | int | `7` |
| `QUESTTYPE_DIMINISHING` | int | `8` |
| `QUESTTYPE_SEASONPASS` | int | `9` |
| `QUESTTYPE_FREE_PERIOD` | int | `10` |
| `QUESTTYPE__MAX` | int | `11` |

<a id="raidgategamestagemodule"></a>
### RaidGateGameStageModule

| | |
|---|---|
| id | `24615` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| родитель | [PlayerAttributeModule](modules.md#playerattributemodule) |
| встречается внутри | [GroupMemberInitializationCommand](commands.md#groupmemberinitializationcommand) |
| в записях сессий | не встречался |
| в коде бота | `World`, `WorldSnapshot` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [PlayerAttributeModule](modules.md#playerattributemodule) |
| 2 | `isInGate` | bool (1 байт: 0/1) | boolean |  |  |
| 3 | `gameStage` | int32 BE (4 байта) | int | rotl 8 |  |

<a id="rankingseventsinfomodule"></a>
### RankingsEventsInfoModule

| | |
|---|---|
| id | `-30281` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `rankInfo` | массив: длина u8, элементы строка: u16 длина + UTF-8 | vector.<string> |  |  |
| 2 | `rank` | int32 BE (4 байта) | byte | rotl 20 |  |

<a id="rankmodule"></a>
### RankModule

| | |
|---|---|
| id | `-17398` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [RankInfoCommand](commands.md#rankinfocommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `points` | int32 BE (4 байта) | int | rotl 10 |  |
| 2 | `lastUpdateTime` | float64 BE (8 байт) | number |  |  |
| 3 | `rank` | int32 BE (4 байта) | int | rotl 31 |  |
| 4 | `name` | строка: u16 длина + UTF-8 | string |  |  |

<a id="rankrewardrangemodule"></a>
### RankRewardRangeModule

| | |
|---|---|
| id | `-10985` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [EternalBlacklightRankingEventInfoCommand](commands.md#eternalblacklightrankingeventinfocommand), [EternalGateInfoCommand](commands.md#eternalgateinfocommand), [HuntInfoCommand](commands.md#huntinfocommand), [HuntRewardCommand](commands.md#huntrewardcommand), [PVPSummerEventInfoCommand](commands.md#pvpsummereventinfocommand), [PayloadEscortInfoCommand](commands.md#payloadescortinfocommand), [PlutusInfoCommand](commands.md#plutusinfocommand), [RankRewardCommand](commands.md#rankrewardcommand), [RogueLiteRankEventInfoCommand](commands.md#rogueliterankeventinfocommand), [TieredArenaEventInfoCommand](commands.md#tieredarenaeventinfocommand), [TitleFrenzyInfoCommand](commands.md#titlefrenzyinfocommand), [WorldBossRankingRewardsInfoCommand](commands.md#worldbossrankingrewardsinfocommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `to` | int32 BE (4 байта) | int | rotl 16 |  |
| 2 | `from` | int32 BE (4 байта) | int | rotl 26 |  |

<a id="recallbattlepasslevelmodule"></a>
### RecallBattlePassLevelModule

| | |
|---|---|
| id | `1960` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [RecallBattlePassViewCommand](commands.md#recallbattlepassviewcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `requiredExperience` | int32 BE (4 байта) | int | rotl 15 |  |
| 2 | `returnClaimed` | bool (1 байт: 0/1) | boolean |  |  |
| 3 | `freeAmount` | int32 BE (4 байта) | int | rotl 15 |  |
| 4 | `vipLootId` | строка: u16 длина + UTF-8 | string |  |  |
| 5 | `freeClaimed` | bool (1 байт: 0/1) | boolean |  |  |
| 6 | `returnLootId` | строка: u16 длина + UTF-8 | string |  |  |
| 7 | `returnAmount` | int32 BE (4 байта) | int | rotl 16 |  |
| 8 | `vipAmount` | int32 BE (4 байта) | int | rotl 24 |  |
| 9 | `level` | int32 BE (4 байта) | int | rotl 21 |  |
| 10 | `freeLootId` | строка: u16 длина + UTF-8 | string |  |  |
| 11 | `vipClaimed` | bool (1 байт: 0/1) | boolean |  |  |

<a id="recallbattlepassmissionmodule"></a>
### RecallBattlePassMissionModule

| | |
|---|---|
| id | `681` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [RecallBattlePassMissionInfoCommand](commands.md#recallbattlepassmissioninfocommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `period` | int16 BE (2 байта) | short |  |  |
| 2 | `experience` | int32 BE (4 байта) | int | rotl 11 |  |
| 3 | `nextReset` | float64 BE (8 байт) | number |  |  |
| 4 | `periodStart` | float64 BE (8 байт) | number |  |  |
| 5 | `missionStatus` | модуль: int16 id + поля (0 — null) | recallbattlepassmissionstatusmodule |  | [RecallBattlePassMissionStatusModule](modules.md#recallbattlepassmissionstatusmodule) |
| 6 | `sourceQuestId` | int32 BE (4 байта) | int | rotl 6 |  |
| 7 | `questDefinitionModule` | модуль: int16 id + поля (0 — null) | questdefinitionmodule |  | [QuestDefinitionModule](modules.md#questdefinitionmodule) |

Константы:

| имя | тип | значение |
|---|---|---|
| `PERIOD_DAILY` | int | `0` |
| `PERIOD_WEEKLY` | int | `1` |
| `PERIOD_SEASON` | int | `2` |
| `PERIOD__MAX` | int | `3` |

<a id="recallbattlepassmissionstatusmodule"></a>
### RecallBattlePassMissionStatusModule

| | |
|---|---|
| id | `12990` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [RecallBattlePassMissionModule](modules.md#recallbattlepassmissionmodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `type` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `MISSIONSTATUSTYPE_NORMAL_RUNNING` | int | `0` |
| `MISSIONSTATUSTYPE_VIP_RUNNING` | int | `1` |
| `MISSIONSTATUSTYPE_VIP_LOCKED_INCOMPLETE` | int | `2` |
| `MISSIONSTATUSTYPE_NORMAL_COMPLETED` | int | `3` |
| `MISSIONSTATUSTYPE_VIP_COMPLETED` | int | `4` |
| `MISSIONSTATUSTYPE_VIP_LOCKED_COMPLETE` | int | `5` |
| `MISSIONSTATUSTYPE__MAX` | int | `6` |

<a id="recallbattlepassrewardtrackmodule"></a>
### RecallBattlePassRewardTrackModule

| | |
|---|---|
| id | `9953` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [RecallBattlePassRewardClaimRequest](requests.md#recallbattlepassrewardclaimrequest), [RecallBattlePassRewardClaimResultCommand](commands.md#recallbattlepassrewardclaimresultcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `type` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `TYPE_FREE` | int | `0` |
| `TYPE_RETURN` | int | `1` |
| `TYPE_VIP` | int | `2` |
| `TYPE__MAX` | int | `3` |

<a id="replacementmodule"></a>
### ReplacementModule

| | |
|---|---|
| id | `25540` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [HintModule](modules.md#hintmodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `regex` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `value` | строка: u16 длина + UTF-8 | string |  |  |

<a id="replacementtypemodule"></a>
### ReplacementTypeModule

| | |
|---|---|
| id | `22418` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [MessageKeyListWildcardModule](modules.md#messagekeylistwildcardmodule), [MessageLocalizedWildcardCommand](commands.md#messagelocalizedwildcardcommand), [MessageWildcardReplacementModule](modules.md#messagewildcardreplacementmodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `typeValue` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `REPLACEMENTTYPE_PLAIN` | int | `0` |
| `REPLACEMENTTYPE_LOOT_ID_CODE` | int | `1` |
| `REPLACEMENTTYPE_LOOT_ID_SHORT` | int | `2` |
| `REPLACEMENTTYPE_LOOT_ID_FULLNAME` | int | `3` |
| `REPLACEMENTTYPE_LOOT_ID_DESCRIPTION` | int | `4` |
| `REPLACEMENTTYPE_LOCALIZED` | int | `5` |
| `REPLACEMENTTYPE_MAP_ID` | int | `6` |
| `REPLACEMENTTYPE_LOOT_ID_TOOLTIP_DESCRIPTION` | int | `7` |
| `REPLACEMENTTYPE_LOOT_ID_SOURCE` | int | `8` |
| `REPLACEMENTTYPE__MAX` | int | `9` |

<a id="rerollwindowsettingsmodule"></a>
### RerollWindowSettingsModule

| | |
|---|---|
| id | `-12439` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| встречается внутри | [RerollWindowSettingsRequest](requests.md#rerollwindowsettingsrequest) |
| в записях сессий | клиент→сервер 0, сервер→клиент 32 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `rerollPopupSettings` | bool (1 байт: 0/1) | boolean |  |  |

<a id="returneeloginitemrewardmodule"></a>
### ReturneeLoginItemRewardModule

| | |
|---|---|
| id | `763` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [ReturneeLoginInitialRewardInfoCommand](commands.md#returneelogininitialrewardinfocommand), [ReturneeLoginRewardInfoCommand](commands.md#returneeloginrewardinfocommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `amount` | int32 BE (4 байта) | int | rotl 16 |  |
| 2 | `lootId` | строка: u16 длина + UTF-8 | string |  |  |

<a id="rewardachievementmodule"></a>
### RewardAchievementModule

| | |
|---|---|
| id | `-18609` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| родитель | [RewardContentModule](modules.md#rewardcontentmodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [RewardContentModule](modules.md#rewardcontentmodule) |
| 2 | `level` | int32 BE (4 байта) | int | rotl 6 |  |
| 3 | `achievementKey` | строка: u16 длина + UTF-8 | string |  |  |

<a id="rewardcontentmodule"></a>
### RewardContentModule

| | |
|---|---|
| id | `-13731` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| наследники | [DispatchRewardModule](modules.md#dispatchrewardmodule), [RewardAchievementModule](modules.md#rewardachievementmodule), [RewardModule](modules.md#rewardmodule), [RewardTitleModule](modules.md#rewardtitlemodule) |
| встречается внутри | [DispatchGetRewardPackageCommand](commands.md#dispatchgetrewardpackagecommand), [EventRewardConfirmationCommand](commands.md#eventrewardconfirmationcommand), [HuntRewardCommand](commands.md#huntrewardcommand), [RankRewardCommand](commands.md#rankrewardcommand), [RewardContentCommand](commands.md#rewardcontentcommand), [TrainingArenaSeasonRewardEntryCommand](commands.md#trainingarenaseasonrewardentrycommand), [WarGameInitLobbyCommand](commands.md#wargameinitlobbycommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело пустое: на проводе только `id:int16`.

<a id="rewardmodule"></a>
### RewardModule

| | |
|---|---|
| id | `1725` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| родитель | [RewardContentModule](modules.md#rewardcontentmodule) |
| встречается внутри | [ApotheosisRankingEntryModule](modules.md#apotheosisrankingentrymodule), [ArmoryUnlockDrawCommand](commands.md#armoryunlockdrawcommand), [DisplayOfferCommand](commands.md#displayoffercommand), [ExchangesShopItem](other.md#exchangesshopitem), [PublicWorldBossRaidIntensity](other.md#publicworldbossraidintensity), [PublicWorldBossRankReward](other.md#publicworldbossrankreward), [PublicWorldBossTier](other.md#publicworldbosstier), [SpaceSearchEventsCommand](commands.md#spacesearcheventscommand), [TeamDeathMatchResultScreenCommand](commands.md#teamdeathmatchresultscreencommand), [TrainingGroundSummingUpStatusCommand](commands.md#traininggroundsummingupstatuscommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [RewardContentModule](modules.md#rewardcontentmodule) |
| 2 | `lootId` | строка: u16 длина + UTF-8 | string |  |  |
| 3 | `amount` | int32 BE (4 байта) | int | rotl 13 |  |

<a id="rewardtitlemodule"></a>
### RewardTitleModule

| | |
|---|---|
| id | `-11636` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| родитель | [RewardContentModule](modules.md#rewardcontentmodule) |
| встречается внутри | [PublicWorldBossRankReward](other.md#publicworldbossrankreward), [PublicWorldBossTier](other.md#publicworldbosstier) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [RewardContentModule](modules.md#rewardcontentmodule) |
| 2 | `titleKey` | строка: u16 длина + UTF-8 | string |  |  |

<a id="roguelitedronemodule"></a>
### RogueLiteDroneModule

| | |
|---|---|
| id | `4201` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [RogueLiteShipModule](modules.md#rogueliteshipmodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `lootId` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `level` | int32 BE (4 байта) | int | rotl 10 |  |
| 3 | `equipments` | массив модулей: длина u8, у каждого int16 id + поля | vector.<inventoryitemmodule> |  | элементы — [InventoryItemModule](modules.md#inventoryitemmodule) или наследники |

<a id="roguelitegaterewardmodule"></a>
### RogueLiteGateRewardModule

| | |
|---|---|
| id | `-10536` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `lootId` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `amount` | int32 BE (4 байта) | int | rotl 23 |  |
| 3 | `level` | int32 BE (4 байта) | int | rotl 25 |  |

<a id="roguelitemodifiermodule"></a>
### RogueLiteModifierModule

| | |
|---|---|
| id | `-26402` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [RogueLiteSelectShipCommand](commands.md#rogueliteselectshipcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `modifierId` | int32 BE (4 байта) | int | rotl 13 |  |

<a id="rogueliteshipmodule"></a>
### RogueLiteShipModule

| | |
|---|---|
| id | `26040` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [RogueLiteSelectShipCommand](commands.md#rogueliteselectshipcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `spread` | int32 BE (4 байта) | int | rotl 27 |  |
| 2 | `equipments` | массив модулей: длина u8, у каждого int16 id + поля | vector.<inventoryitemmodule> |  | элементы — [InventoryItemModule](modules.md#inventoryitemmodule) или наследники |
| 3 | `hp` | int32 BE (4 байта) | int | rotl 2 |  |
| 4 | `loadOutId` | строка: u16 длина + UTF-8 | string |  |  |
| 5 | `shipId` | int32 BE (4 байта) | int | rotl 19 |  |
| 6 | `speed` | int32 BE (4 байта) | int | rotl 20 |  |
| 7 | `petEquipments` | массив модулей: длина u8, у каждого int16 id + поля | vector.<inventoryitemmodule> |  | элементы — [InventoryItemModule](modules.md#inventoryitemmodule) или наследники |
| 8 | `lootId` | строка: u16 длина + UTF-8 | string |  |  |
| 9 | `shield` | int32 BE (4 байта) | int | rotl 10 |  |
| 10 | `drones` | массив модулей: длина u8, у каждого int16 id + поля | vector.<roguelitedronemodule> |  | элементы — [RogueLiteDroneModule](modules.md#roguelitedronemodule) или наследники |

<a id="rzoneclosingmapstatusmodule"></a>
### RzoneClosingMapStatusModule

| | |
|---|---|
| id | `28531` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| родитель | [RzoneStatusModule](modules.md#rzonestatusmodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [RzoneStatusModule](modules.md#rzonestatusmodule) |
| 2 | `timeLeft` | int32 BE (4 байта) | int | rotl 9 |  |

<a id="rzoneconfirmationstatusmodule"></a>
### RzoneConfirmationStatusModule

| | |
|---|---|
| id | `3024` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| родитель | [RzoneStatusModule](modules.md#rzonestatusmodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [RzoneStatusModule](modules.md#rzonestatusmodule) |
| 2 | `timer` | int32 BE (4 байта) | int | rotl 4 |  |

<a id="rzoneleavingstatusmodule"></a>
### RzoneLeavingStatusModule

| | |
|---|---|
| id | `27107` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| родитель | [RzoneStatusModule](modules.md#rzonestatusmodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [RzoneStatusModule](modules.md#rzonestatusmodule) |
| 2 | `timeInSec` | int32 BE (4 байта) | int | rotl 11 |  |

<a id="rzoneonrzonestatusmodule"></a>
### RzoneOnRZoneStatusModule

| | |
|---|---|
| id | `-26306` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| родитель | [RzoneStatusModule](modules.md#rzonestatusmodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [RzoneStatusModule](modules.md#rzonestatusmodule) |
| 2 | `abelToLeave` | bool (1 байт: 0/1) | boolean |  |  |

<a id="rzonequeueingstatusmodule"></a>
### RzoneQueueingStatusModule

| | |
|---|---|
| id | `-19777` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| родитель | [RzoneStatusModule](modules.md#rzonestatusmodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [RzoneStatusModule](modules.md#rzonestatusmodule) |

<a id="rzoneregistrationstatusmodule"></a>
### RzoneRegistrationStatusModule

| | |
|---|---|
| id | `10817` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| родитель | [RzoneStatusModule](modules.md#rzonestatusmodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [RzoneStatusModule](modules.md#rzonestatusmodule) |

<a id="rzonestatusmodule"></a>
### RzoneStatusModule

| | |
|---|---|
| id | `-21226` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| наследники | [RzoneClosingMapStatusModule](modules.md#rzoneclosingmapstatusmodule), [RzoneConfirmationStatusModule](modules.md#rzoneconfirmationstatusmodule), [RzoneLeavingStatusModule](modules.md#rzoneleavingstatusmodule), [RzoneOnRZoneStatusModule](modules.md#rzoneonrzonestatusmodule), [RzoneQueueingStatusModule](modules.md#rzonequeueingstatusmodule), [RzoneRegistrationStatusModule](modules.md#rzoneregistrationstatusmodule), [RzoneUnavailibleStatusModule](modules.md#rzoneunavailiblestatusmodule) |
| встречается внутри | [RzoneStatusCommand](commands.md#rzonestatuscommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело пустое: на проводе только `id:int16`.

<a id="rzoneunavailiblestatusmodule"></a>
### RzoneUnavailibleStatusModule

| | |
|---|---|
| id | `16640` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| родитель | [RzoneStatusModule](modules.md#rzonestatusmodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [RzoneStatusModule](modules.md#rzonestatusmodule) |

<a id="seasonpassmissionmodule"></a>
### SeasonPassMissionModule

| | |
|---|---|
| id | `-4954` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [SeasonPassMissionInfoCommand](commands.md#seasonpassmissioninfocommand) |
| в записях сессий | не встречался |
| в коде бота | `QuestBook` |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `questDefinitionModule` | модуль: int16 id + поля (0 — null) | questdefinitionmodule |  | [QuestDefinitionModule](modules.md#questdefinitionmodule) |
| 2 | `missionStatus` | модуль: int16 id + поля (0 — null) | seasonpassmissionstatusmodule |  | [SeasonPassMissionStatusModule](modules.md#seasonpassmissionstatusmodule) |

<a id="seasonpassmissionstatusmodule"></a>
### SeasonPassMissionStatusModule

| | |
|---|---|
| id | `28646` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [SeasonPassMissionModule](modules.md#seasonpassmissionmodule) |
| в записях сессий | не встречался |
| в коде бота | `QuestBook` |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `type` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `MISSIONSTATUSTYPE_NORMAL_RUNNING` | int | `0` |
| `MISSIONSTATUSTYPE_GOLD_RUNNING` | int | `1` |
| `MISSIONSTATUSTYPE_GOLD_LOCKED_INCOMPLETE` | int | `2` |
| `MISSIONSTATUSTYPE_NORMAL_COMPLETED` | int | `3` |
| `MISSIONSTATUSTYPE_GOLD_COMPLETED` | int | `4` |
| `MISSIONSTATUSTYPE_GOLD_LOCKED_COMPLETE` | int | `5` |
| `MISSIONSTATUSTYPE__MAX` | int | `6` |

<a id="seasonpassrewardmodule"></a>
### SeasonPassRewardModule

| | |
|---|---|
| id | `-30811` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [SeasonPassRewardInfoCommand](commands.md#seasonpassrewardinfocommand) |
| в записях сессий | не встречался |
| в коде бота | `QuestBook` |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `extGoldPass` | bool (1 байт: 0/1) | boolean |  |  |
| 2 | `level` | int32 BE (4 байта) | int | rotl 28 |  |
| 3 | `claimed` | bool (1 байт: 0/1) | boolean |  |  |
| 4 | `amount` | int32 BE (4 байта) | int | rotl 16 |  |
| 5 | `goldPass` | bool (1 байт: 0/1) | boolean |  |  |
| 6 | `lootId` | строка: u16 длина + UTF-8 | string |  |  |

<a id="sectorcontrolmatchoverviewmodule"></a>
### SectorControlMatchOverviewModule

| | |
|---|---|
| id | `523` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [SectorControlMatchOverviewCommand](commands.md#sectorcontrolmatchoverviewcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `matchId` | int32 BE (4 байта) | int | rotl 9 |  |
| 2 | `matchState` | int16 BE (2 байта) | short |  |  |
| 3 | `playersOfOwnFaction` | int32 BE (4 байта) | int | rotl 12 |  |
| 4 | `maxPlayerPerFaction` | int32 BE (4 байта) | int | rotl 24 |  |
| 5 | `remainingTickets` | int32 BE (4 байта) | int | rotl 1 |  |
| 6 | `totalTickets` | int32 BE (4 байта) | int | rotl 31 |  |
| 7 | `playersInQueue` | int32 BE (4 байта) | int | rotl 7 |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `MATCHSTATE_MATCH_MAKING` | int | `0` |
| `MATCHSTATE_RUNNING` | int | `1` |
| `MATCHSTATE__MAX` | int | `2` |

<a id="sectorcontrolplayercountmodule"></a>
### SectorControlPlayerCountModule

| | |
|---|---|
| id | `7770` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [SectorControlMatchDetailCommand](commands.md#sectorcontrolmatchdetailcommand), [SectorControlMatchStateInfoCommand](commands.md#sectorcontrolmatchstateinfocommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `faction` | модуль: int16 id + поля (0 — null) | factionmodule |  | [FactionModule](modules.md#factionmodule) |
| 2 | `playerCount` | int32 BE (4 байта) | int | rotl 30 |  |
| 3 | `maxPlayers` | int32 BE (4 байта) | int | rotl 8 |  |

<a id="shipboosteventattributemodule"></a>
### ShipBoostEventAttributeModule

| | |
|---|---|
| id | `24313` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [ShipBoostEventModule](modules.md#shipboosteventmodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `boostValue` | float32 BE (4 байта) | number |  |  |
| 2 | `attribute` | строка: u16 длина + UTF-8 | string |  |  |

<a id="shipboosteventmodule"></a>
### ShipBoostEventModule

| | |
|---|---|
| id | `-24874` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [ShipBoostEventInfoCommand](commands.md#shipboosteventinfocommand), [ShipBoostEventUpdateInfoCommand](commands.md#shipboosteventupdateinfocommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `day` | int8 (1 байт) | byte | rotl 4 |  |
| 2 | `startTime` | строка: u16 длина + UTF-8 | string |  |  |
| 3 | `endTime` | строка: u16 длина + UTF-8 | string |  |  |
| 4 | `shipTypes` | массив: длина u8, элементы строка: u16 длина + UTF-8 | vector.<string> |  |  |
| 5 | `eventNameTextKeys` | массив: длина u8, элементы строка: u16 длина + UTF-8 | vector.<string> |  |  |
| 6 | `attributeBoosts` | массив модулей: длина u8, у каждого int16 id + поля | vector.<shipboosteventattributemodule> |  | элементы — [ShipBoostEventAttributeModule](modules.md#shipboosteventattributemodule) или наследники |

<a id="shipiconmodule"></a>
### ShipIconModule

| | |
|---|---|
| id | `12008` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| родитель | [PlayerAttributeModule](modules.md#playerattributemodule) |
| встречается внутри | [GroupMemberInitializationCommand](commands.md#groupmemberinitializationcommand), [InvitationInitializationCommand](commands.md#invitationinitializationcommand), [TargetModule](modules.md#targetmodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [PlayerAttributeModule](modules.md#playerattributemodule) |
| 2 | `shipIcon` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `SHIPICON_NONE` | int | `0` |
| `SHIPICON_DEFAULT` | int | `1` |
| `SHIPICON_PHOENIX` | int | `2` |
| `SHIPICON_YAMATO` | int | `3` |
| `SHIPICON_LEONOV` | int | `4` |
| `SHIPICON_DEFCOM` | int | `5` |
| `SHIPICON_LIBERATOR` | int | `6` |
| `SHIPICON_PIRANHA` | int | `7` |
| `SHIPICON_NOSTROMO` | int | `8` |
| `SHIPICON_VENGEANCE` | int | `9` |
| `SHIPICON_BIGBOY` | int | `10` |
| `SHIPICON_GOLIATH` | int | `11` |
| `SHIPICON_ADEPT` | int | `12` |
| `SHIPICON_CORSAIR` | int | `13` |
| `SHIPICON_LIGHTNING` | int | `14` |
| `SHIPICON_JADE` | int | `15` |
| `SHIPICON_ADMIN_SHIP` | int | `16` |
| `SHIPICON_LEONOV_ENHANCED` | int | `17` |
| `SHIPICON_AEGIS` | int | `18` |
| `SHIPICON_MAMBA` | int | `19` |
| `SHIPICON_GIGA_BIGBOY` | int | `20` |
| `SHIPICON_AMBER` | int | `21` |
| `SHIPICON_CRIMSON` | int | `22` |
| `SHIPICON_SAPPHIRE` | int | `23` |
| `SHIPICON_ENFORCER` | int | `24` |
| `SHIPICON_INDEPENDANCE` | int | `25` |
| `SHIPICON_REVENGE` | int | `26` |
| `SHIPICON_BASTION` | int | `27` |
| `SHIPICON_AVENGER` | int | `28` |
| `SHIPICON_VETERAN` | int | `29` |
| `SHIPICON_EXALTED` | int | `30` |
| `SHIPICON_SOLACE` | int | `31` |
| `SHIPICON_DIMINISHER` | int | `32` |
| `SHIPICON_SPECTRUM` | int | `33` |
| `SHIPICON_SENTINEL` | int | `34` |
| `SHIPICON_VENOM` | int | `35` |
| `SHIPICON_QUAL0R` | int | `36` |
| `SHIPICON_CRAWLER` | int | `37` |
| `SHIPICON_MOTHERSHIP` | int | `38` |
| `SHIPICON_POLICE_SHIP` | int | `39` |
| `SHIPICON_IGNITE` | int | `40` |
| `SHIPICON_CITADEL` | int | `41` |
| `SHIPICON_SPEARHEAD` | int | `42` |
| `SHIPICON_KICK` | int | `43` |
| `SHIPICON_REFEREE` | int | `44` |
| `SHIPICON_GOAL` | int | `45` |
| `SHIPICON_SATURN` | int | `46` |
| `SHIPICON_CENTAUR` | int | `47` |
| `SHIPICON_STREUNER` | int | `48` |
| `SHIPICON_LORDAKIA` | int | `49` |
| `SHIPICON_DEVOLARIUM` | int | `50` |
| `SHIPICON_MORDON` | int | `51` |
| `SHIPICON_SIBELON` | int | `52` |
| `SHIPICON_SAIMON` | int | `53` |
| `SHIPICON_SIBELONIT` | int | `54` |
| `SHIPICON_LORDAKIUM` | int | `55` |
| `SHIPICON_KRISTALLIN` | int | `56` |
| `SHIPICON_KRISTALLON` | int | `57` |
| `SHIPICON_StreuneR` | int | `58` |
| `SHIPICON_SMALL_KUBIKON` | int | `59` |
| `SHIPICON_BIG_KUBIKON` | int | `60` |
| `SHIPICON_BOSS_STREUNER` | int | `61` |
| `SHIPICON_BOSS_LORDAKIA` | int | `62` |
| `SHIPICON_BOSS_MORDON` | int | `63` |
| `SHIPICON_BOSS_SAIMON` | int | `64` |
| `SHIPICON_BOSS_DEVOLARIUM` | int | `65` |
| `SHIPICON_BOSS_SIBELONIT` | int | `66` |
| `SHIPICON_BOSS_SIBELON` | int | `67` |
| `SHIPICON_BOSS_LORDAKIUM` | int | `68` |
| `SHIPICON_BOSS_KRISTALLIN` | int | `69` |
| `SHIPICON_BOSS_KRISTALLON` | int | `70` |
| `SHIPICON_BOSS_StreuneR` | int | `71` |
| `SHIPICON_UFONIT` | int | `72` |
| `SHIPICON_UFO` | int | `73` |
| `SHIPICON_AGGRO_STREUNER` | int | `74` |
| `SHIPICON_UBER_STREUNER` | int | `75` |
| `SHIPICON_UBER_LORDAKIA` | int | `76` |
| `SHIPICON_UBER_MORDON` | int | `77` |
| `SHIPICON_UBER_SAIMON` | int | `78` |
| `SHIPICON_UBER_DEVOLARIUM` | int | `79` |
| `SHIPICON_UBER_SIBELONIT` | int | `80` |
| `SHIPICON_UBER_SIBELON` | int | `81` |
| `SHIPICON_UBER_LORDAKIUM` | int | `82` |
| `SHIPICON_UBER_KRISTALLIN` | int | `83` |
| `SHIPICON_UBER_KRISTALLON` | int | `84` |
| `SHIPICON_UBER_StreuneR` | int | `85` |
| `SHIPICON_DEMANER` | int | `86` |
| `SHIPICON_KUCURBIUM` | int | `87` |
| `SHIPICON_BOSS_KUCURBIUM` | int | `88` |
| `SHIPICON_HENCHMAN` | int | `89` |
| `SHIPICON_MARAUDER` | int | `90` |
| `SHIPICON_OUTCAST` | int | `91` |
| `SHIPICON_HOOLIGAN` | int | `92` |
| `SHIPICON_RAVAGER` | int | `93` |
| `SHIPICON_CONVICT` | int | `94` |
| `SHIPICON_BOSS` | int | `95` |
| `SHIPICON_UNIDENTIFIED_DESTROYER` | int | `96` |
| `SHIPICON_UNIDENTIFIED_DREADNOUGHT` | int | `97` |
| `SHIPICON_QQQ_CUBKION` | int | `98` |
| `SHIPICON_QQQ_PROTEGIT` | int | `99` |
| `SHIPICON_SNOWY` | int | `100` |
| `SHIPICON_ICE_METEROID` | int | `101` |
| `SHIPICON_SUPER_METEROID` | int | `102` |
| `SHIPICON_CRAZY_ROBOT_1100101` | int | `103` |
| `SHIPICON_INTERCEPTOR` | int | `104` |
| `SHIPICON_BARRACUDA` | int | `105` |
| `SHIPICON_SABOTEUR` | int | `106` |
| `SHIPICON_ANNIHILATOR` | int | `107` |
| `SHIPICON_BATTLERAY` | int | `108` |
| `SHIPICON_IFREET_INFERNAL` | int | `109` |
| `SHIPICON_IFREET_SCORCHER` | int | `110` |
| `SHIPICON_IFREET_MELTER` | int | `111` |
| `SHIPICON_IFREET_DEVOURER` | int | `112` |
| `SHIPICON_GG_HENCHMAN` | int | `113` |
| `SHIPICON_GG_MARAUDER` | int | `114` |
| `SHIPICON_GG_OUTCAST` | int | `115` |
| `SHIPICON_GG_CORSAIR` | int | `116` |
| `SHIPICON_GG_HOOLIGAN` | int | `117` |
| `SHIPICON_GG_RAVAGER` | int | `118` |
| `SHIPICON_GG_CONVICT` | int | `119` |
| `SHIPICON_CRAZY_SANTA_ROBOT` | int | `120` |
| `SHIPICON_CRAZY_REFEREE_ROBOT` | int | `121` |
| `SHIPICON_CRAZY_SOLAR_ROBOT` | int | `122` |
| `SHIPICON_SATURN_PHOENX` | int | `123` |
| `SHIPICON_SATURN_YAMATO` | int | `124` |
| `SHIPICON_SATURN_DEFCOM` | int | `125` |
| `SHIPICON_SATURN_LIBERATOR` | int | `126` |
| `SHIPICON_SATURN_NOSTROMO` | int | `127` |
| `SHIPICON_SATURN_PIRANHA` | int | `128` |
| `SHIPICON_SATURN_BIGBOY` | int | `129` |
| `SHIPICON_SATURN_VENGEANCE` | int | `130` |
| `SHIPICON_SATURN_GOLIATH` | int | `131` |
| `SHIPICON_SATURN_LEONOV` | int | `132` |
| `SHIPICON_SATURN_VENOM` | int | `133` |
| `SHIPICON_SATURN_SENTINEL` | int | `134` |
| `SHIPICON_SATURN_SPECTRUM` | int | `135` |
| `SHIPICON_SATURN_DIMINISHER` | int | `136` |
| `SHIPICON_SATURN_SOLACE` | int | `137` |
| `SHIPICON_SATURN_REVENGE` | int | `138` |
| `SHIPICON_SATURN_LIGHTNING` | int | `139` |
| `SHIPICON_SATURN_AVENGER` | int | `140` |
| `SHIPICON_SATURN_BASTION` | int | `141` |
| `SHIPICON_SATURN_ENFORCER` | int | `142` |
| `SHIPICON_SATURN_SPEARHEAD` | int | `143` |
| `SHIPICON_SATURN_CITADEL` | int | `144` |
| `SHIPICON_SATURN_AEGIS` | int | `145` |
| `SHIPICON_SATURN_CRIMSON` | int | `146` |
| `SHIPICON_SATURN_JADE` | int | `147` |
| `SHIPICON_SATURN_SAPPHIRE` | int | `148` |
| `SHIPICON_SATURN_EVIL_YOU` | int | `149` |
| `SHIPICON_IRIS_MINION` | int | `150` |
| `SHIPICON_HITAC_MINION` | int | `151` |
| `SHIPICON_HITAC` | int | `152` |
| `SHIPICON_CRAZY_UFO` | int | `153` |
| `SHIPICON_BOSS_CURCUBITOR` | int | `154` |
| `SHIPICON_CURCUBITOR` | int | `155` |
| `SHIPICON_ASTEROID` | int | `156` |
| `SHIPICON_BATTLE_STATION_HUB` | int | `157` |
| `SHIPICON_BATTLE_STATION_SATELLITE` | int | `158` |
| `SHIPICON_BILLBOARD_ASTEROID` | int | `159` |
| `SHIPICON_BOOSTER_ZONE` | int | `160` |
| `SHIPICON_HEALING_POD` | int | `161` |
| `SHIPICON_PET` | int | `162` |
| `SHIPICON_RELAY_STATION` | int | `163` |
| `SHIPICON_SPACEBALL` | int | `164` |
| `SHIPICON_WRECK` | int | `165` |
| `SHIPICON_PROTEKID` | int | `166` |
| `SHIPICON_CUBIKID` | int | `167` |
| `SHIPICON_EMPEROR_SIBELON` | int | `168` |
| `SHIPICON_EMPEROR_LORDAKIUM` | int | `169` |
| `SHIPICON_EMPEROR_KRISTALLON` | int | `170` |
| `SHIPICON_BUFF_CAPSULE` | int | `171` |
| `SHIPICON_BOLLERWAGEN` | int | `172` |
| `SHIPICON_CITADEL_ELITE` | int | `173` |
| `SHIPICON_AEGIS_ELITE` | int | `174` |
| `SHIPICON_SPEARHEAD_ELITE` | int | `175` |
| `SHIPICON_SOLEMN` | int | `176` |
| `SHIPICON_CITADEL_SUPERELITE` | int | `177` |
| `SHIPICON_AEGIS_SUPERELITE` | int | `178` |
| `SHIPICON_SPEARHEAD_SUPERELITE` | int | `179` |
| `SHIPICON_NOSTROMO_DIPLOMAT` | int | `180` |
| `SHIPICON_NOSTROMO_ENVOY` | int | `181` |
| `SHIPICON_NOSTROMO_AMBASSADOR` | int | `182` |
| `SHIPICON_VANQUISHER` | int | `183` |
| `SHIPICON_SOVEREIGN` | int | `184` |
| `SHIPICON_PEACEMAKER` | int | `185` |
| `SHIPICON_GOLIATH_RAZER` | int | `186` |
| `SHIPICON_NOSTROMO_RAZER` | int | `187` |
| `SHIPICON_TURKISH_GOLIATH` | int | `188` |
| `SHIPICON_DEMANER_FREIGHTER` | int | `189` |
| `SHIPICON_SKOLL` | int | `190` |
| `SHIPICON_PUSAT` | int | `191` |
| `SHIPICON_PLAGUE_BOSS` | int | `192` |
| `SHIPICON_PLAGUE_MINION` | int | `193` |
| `SHIPICON_GOLD` | int | `194` |
| `SHIPICON_SILVER` | int | `195` |
| `SHIPICON_BRONZE` | int | `196` |
| `SHIPICON_IRON` | int | `197` |
| `SHIPICON_DEMON_DRONE` | int | `198` |
| `SHIPICON_STREUNER_TURRET` | int | `199` |
| `SHIPICON_STREUNER_SOLDIER` | int | `200` |
| `SHIPICON_STREUNER_SPECIALIST` | int | `201` |
| `SHIPICON_STREUNER_EMPEROR` | int | `202` |
| `SHIPICON_STREUNER_RECRUIT` | int | `203` |
| `SHIPICON_STREUNER_AIDER` | int | `204` |
| `SHIPICON_STREUNER_ROCKETEER` | int | `205` |
| `SHIPICON_SEEKER_ROCKET` | int | `206` |
| `SHIPICON_GOLIATH_FROST` | int | `207` |
| `SHIPICON_AEGIS_FROST` | int | `208` |
| `SHIPICON_SPEARHEAD_FROST` | int | `209` |
| `SHIPICON_CITADEL_FROST` | int | `210` |
| `SHIPICON_PUSAT_FROST` | int | `211` |
| `SHIPICON_NOSTROMO_AMBASSADOR_FROST` | int | `212` |
| `SHIPICON_LIGHTNING_FROST` | int | `213` |
| `SHIPICON_SPECTRUM_FROST` | int | `214` |
| `SHIPICON_SENTINEL_FROST` | int | `215` |
| `SHIPICON_VENOM_FROST` | int | `216` |
| `SHIPICON_MIMESIS` | int | `217` |
| `SHIPICON_TARTARUS` | int | `218` |
| `SHIPICON_G_CHAMPION_ALBANIA` | int | `219` |
| `SHIPICON_G_CHAMPION_AUSTRIA` | int | `220` |
| `SHIPICON_G_CHAMPION_BELGIUM` | int | `221` |
| `SHIPICON_G_CHAMPION_TURKEY` | int | `222` |
| `SHIPICON_G_CHAMPION_CROATIA` | int | `223` |
| `SHIPICON_G_CHAMPION_CZECH_REPUBLIC` | int | `224` |
| `SHIPICON_G_CHAMPION_ENGLAND` | int | `225` |
| `SHIPICON_G_CHAMPION_FRANCE` | int | `226` |
| `SHIPICON_G_CHAMPION_GERMANY` | int | `227` |
| `SHIPICON_G_CHAMPION_HUNGARY` | int | `228` |
| `SHIPICON_G_CHAMPION_ICELAND` | int | `229` |
| `SHIPICON_G_CHAMPION_ITALY` | int | `230` |
| `SHIPICON_G_CHAMPION_NORTHERN_IRELAND` | int | `231` |
| `SHIPICON_G_CHAMPION_POLAND` | int | `232` |
| `SHIPICON_G_CHAMPION_PORTUGAL` | int | `233` |
| `SHIPICON_G_CHAMPION_REPUBLIC_OF_IRELAND` | int | `234` |
| `SHIPICON_G_CHAMPION_ROMANIA` | int | `235` |
| `SHIPICON_G_CHAMPION_RUSSIA` | int | `236` |
| `SHIPICON_G_CHAMPION_SLOVAKIA` | int | `237` |
| `SHIPICON_G_CHAMPION_SPAIN` | int | `238` |
| `SHIPICON_G_CHAMPION_SWEDEN` | int | `239` |
| `SHIPICON_G_CHAMPION_SWITZERLAND` | int | `240` |
| `SHIPICON_G_CHAMPION_UKRAINE` | int | `241` |
| `SHIPICON_G_CHAMPION_WALES` | int | `242` |
| `SHIPICON_SPECTRUM_LAVA` | int | `243` |
| `SHIPICON_SPECTRUM_POISON` | int | `244` |
| `SHIPICON_SPECTRUM_SANDSTORM` | int | `245` |
| `SHIPICON_PUSAT_LAVA` | int | `246` |
| `SHIPICON_PUSAT_POISON` | int | `247` |
| `SHIPICON_PUSAT_SANDSTORM` | int | `248` |
| `SHIPICON_A_ELITE_BLAZE` | int | `249` |
| `SHIPICON_A_ELITE_LAVA` | int | `250` |
| `SHIPICON_A_ELITE_LEGEND` | int | `251` |
| `SHIPICON_A_ELITE_OCEAN` | int | `252` |
| `SHIPICON_A_ELITE_POISON` | int | `253` |
| `SHIPICON_A_ELITE_SANDSTORM` | int | `254` |
| `SHIPICON_PUSAT_BLAZE` | int | `255` |
| `SHIPICON_PUSAT_OCEAN` | int | `256` |
| `SHIPICON_PUSAT_LEGEND` | int | `257` |
| `SHIPICON_SPECTRUM_BLAZE` | int | `258` |
| `SHIPICON_SPECTRUM_OCEAN` | int | `259` |
| `SHIPICON_SPECTRUM_LEGEND` | int | `260` |
| `SHIPICON_GOLIATH_X` | int | `261` |
| `SHIPICON_GOLIATH_X_SANDSTORM` | int | `262` |
| `SHIPICON_GOLIATH_X_BOREALIS` | int | `263` |
| `SHIPICON_GOLIATH_X_OCEAN` | int | `264` |
| `SHIPICON_YAMATO_RONIN` | int | `265` |
| `SHIPICON_DEFCOM_RAVEN` | int | `266` |
| `SHIPICON_HITAC_HATCHINGOUT` | int | `267` |
| `SHIPICON_EGG` | int | `268` |
| `SHIPICON_I_GYGERTHALL` | int | `269` |
| `SHIPICON_CYBORG` | int | `270` |
| `SHIPICON_HAMMERCLAW` | int | `271` |
| `SHIPICON_UBER_INTERCEPTOR` | int | `272` |
| `SHIPICON_UBER_BARRACUDA` | int | `273` |
| `SHIPICON_UBER_SABOTEUR` | int | `274` |
| `SHIPICON_UBER_ANNIHILATOR` | int | `275` |
| `SHIPICON_UBER_BATTLERAY` | int | `276` |
| `SHIPICON_REVENANT_SLENDER` | int | `277` |
| `SHIPICON_BLACK_LIGHT` | int | `278` |
| `SHIPICON_CENTURION` | int | `279` |
| `SHIPICON_PURPOSE_XXI` | int | `280` |
| `SHIPICON_IMPULSE_II` | int | `281` |
| `SHIPICON_ATTEND_IX` | int | `282` |
| `SHIPICON_INVOKE_XVI` | int | `283` |
| `SHIPICON_MINDFIRE_BEHEMOTH` | int | `284` |
| `SHIPICON_URGE_IV` | int | `285` |
| `SHIPICON_ATTEND_XIII` | int | `286` |
| `SHIPICON_CAPITAL_I` | int | `287` |
| `SHIPICON_REGARD_CXI` | int | `288` |
| `SHIPICON_OBSERVE_X` | int | `289` |
| `SHIPICON_FIND_VII` | int | `290` |
| `SHIPICON_SANCTION_XXXIII` | int | `291` |
| `SHIPICON_DEMAND_VII` | int | `292` |
| `SHIPICON_RESERVE_VIII` | int | `293` |
| `SHIPICON_SUBJUGATE_XXVII` | int | `294` |
| `SHIPICON_DISCTATE_XCIC` | int | `295` |
| `SHIPICON_PARAGON_XX` | int | `296` |
| `SHIPICON_HECATE` | int | `297` |
| `SHIPICON_COTE_LO` | int | `298` |
| `SHIPICON_KODKOD` | int | `299` |
| `SHIPICON_AURA_DUN_JIG` | int | `300` |
| `SHIPICON_LAC_LION` | int | `301` |
| `SHIPICON_NATAL_NAP` | int | `302` |
| `SHIPICON_PLUTUS` | int | `303` |
| `SHIPICON_WARHEAD` | int | `304` |
| `SHIPICON_PLUTUS_TURRET` | int | `305` |
| `SHIPICON_DISRUPTOR` | int | `306` |
| `SHIPICON_BERSERKER` | int | `307` |
| `SHIPICON_ZEPHYR` | int | `308` |
| `SHIPICON_SYNK` | int | `309` |
| `SHIPICON_LANATUM` | int | `310` |
| `SHIPICON_STYXUS` | int | `311` |
| `SHIPICON_CHAROPOS` | int | `312` |
| `SHIPICON_SOLARIS` | int | `313` |
| `SHIPICON_EM_FREIGHTER` | int | `314` |
| `SHIPICON_MIMESIS_AI_ASSAILANT` | int | `315` |
| `SHIPICON_MIMESIS_AI_CLONED` | int | `316` |
| `SHIPICON_MIMESIS_AI_CLONING` | int | `317` |
| `SHIPICON_MIMESIS_AI_HARDY` | int | `318` |
| `SHIPICON_MIMESIS_AI_HEXOR` | int | `319` |
| `SHIPICON_MIMESIS_AI_HOUNDING` | int | `320` |
| `SHIPICON_MIMESIS_AI_KAMIKAZE` | int | `321` |
| `SHIPICON_MIMESIS_AI_MARKER` | int | `322` |
| `SHIPICON_MIMESIS_AI_MEDIC` | int | `323` |
| `SHIPICON_MIMESIS_AI_MIRROR` | int | `324` |
| `SHIPICON_MIMESIS_AI_MIRROR_CLONE` | int | `325` |
| `SHIPICON_MIMESIS_AI_OBSCURED` | int | `326` |
| `SHIPICON_MIMESIS_AI_PIERCING` | int | `327` |
| `SHIPICON_MIMESIS_AI_RAGING` | int | `328` |
| `SHIPICON_MIMESIS_AI_RAIDER` | int | `329` |
| `SHIPICON_MIMESIS_AI_REFLECTOR` | int | `330` |
| `SHIPICON_MIMESIS_AI_SNIPER` | int | `331` |
| `SHIPICON_MIMESIS_AI_TERROR` | int | `332` |
| `SHIPICON_CYBORG_AI_COWERING` | int | `333` |
| `SHIPICON_CYBORG_AI_DEMOLITION` | int | `334` |
| `SHIPICON_CYBORG_AI_PHASING` | int | `335` |
| `SHIPICON_CYBORG_AI_SHIELDED` | int | `336` |
| `SHIPICON_CYBORG_AI_SINGULARITY` | int | `337` |
| `SHIPICON_CYBORG_AI_TROUBLEMAKER` | int | `338` |
| `SHIPICON_KERES` | int | `339` |
| `SHIPICON_AGATUS` | int | `340` |
| `SHIPICON_SPINEL` | int | `341` |
| `SHIPICON_SPINELUS` | int | `342` |
| `SHIPICON_RETIARUS` | int | `343` |
| `SHIPICON_BOSS_FRIGHTFUL_CURCUBITOR` | int | `344` |
| `SHIPICON_ORCUS` | int | `345` |
| `SHIPICON_STROKELIGHT_BARRAGE` | int | `346` |
| `SHIPICON_BARRAGE_SEEKER_ROCKET` | int | `347` |
| `SHIPICON_ICEMINOS` | int | `348` |
| `SHIPICON_HOLO` | int | `349` |
| `SHIPICON_THE_STINGER` | int | `350` |
| `SHIPICON_PIKE` | int | `351` |
| `SHIPICON_BARB` | int | `352` |
| `SHIPICON_LANTERNFISH` | int | `353` |
| `SHIPICON_SPOOKFISH` | int | `354` |
| `SHIPICON_GOLIATH_PLUS` | int | `355` |
| `SHIPICON_CITADEL_PLUS` | int | `356` |
| `SHIPICON_LIBERATOR_PLUS` | int | `357` |
| `SHIPICON_SOLACE_PLUS` | int | `358` |
| `SHIPICON_SOLARIS_PLUS` | int | `359` |
| `SHIPICON_PUSAT_PLUS` | int | `360` |
| `SHIPICON_HECATE_PLUS` | int | `361` |
| `SHIPICON_HAMMERCLAW_PLUS` | int | `362` |
| `SHIPICON_SPEARHEAD_PLUS` | int | `363` |
| `SHIPICON_TEMPEST` | int | `364` |
| `SHIPICON_TARTARUS_PLUS` | int | `365` |
| `SHIPICON_MIMESIS_AI_INSPIRIT` | int | `366` |
| `SHIPICON_MIMESIS_AI_TURRET` | int | `367` |
| `SHIPICON_ENDLESS_ARMADA_DUPLICANT` | int | `368` |
| `SHIPICON_HITAC_UNDERLING` | int | `369` |
| `SHIPICON_HITAC_UNDERBOSS` | int | `370` |
| `SHIPICON_BASILISK` | int | `371` |
| `SHIPICON_SPECTRUM_PLUS` | int | `372` |
| `SHIPICON_RABBIT` | int | `373` |
| `SHIPICON_ENDLESS_COLOSSUS_DUPLICANT` | int | `374` |
| `SHIPICON_PLAYER_CAMP_NPC` | int | `375` |
| `SHIPICON_MISSILE_STORM` | int | `376` |
| `SHIPICON_PALADIN` | int | `377` |
| `SHIPICON_DREADFYRE_HARBINGER` | int | `378` |
| `SHIPICON_DREADFYRE_GUARDIAN` | int | `379` |
| `SHIPICON_DREADFYRE_FORTRESS` | int | `380` |
| `SHIPICON_BARRACUDA_SAE` | int | `381` |
| `SHIPICON_DEADLY_BATTLERAY_SAE` | int | `382` |
| `SHIPICON_INTERCEPTOR_SAE` | int | `383` |
| `SHIPICON_SABOTEUR_SAE` | int | `384` |
| `SHIPICON_CHRONOSPIRE` | int | `385` |
| `SHIPICON_MAGMA_STALKER` | int | `386` |
| `SHIPICON_PYROSPIRE` | int | `387` |
| `SHIPICON_SPORE_STALKER` | int | `388` |
| `SHIPICON_VEIL_STALKER` | int | `389` |
| `SHIPICON_VINESPIRE` | int | `390` |
| `SHIPICON_RETIARUS_PLUS` | int | `391` |
| `SHIPICON_BOSS_VOIDMARE` | int | `392` |
| `SHIPICON_VOYAGERS_WHISPER` | int | `393` |
| `SHIPICON_HYPERION` | int | `394` |
| `SHIPICON__MAX` | int | `395` |

<a id="shipwarpmodule"></a>
### ShipWarpModule

| | |
|---|---|
| id | `293` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [ShipWarpWindowCommand](commands.md#shipwarpwindowcommand) |
| в записях сессий | не встречался |
| в коде бота | `PalladiumStage` |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `shipId` | int32 BE (4 байта) | int | rotl 29 |  |
| 2 | `typeId` | строка: u16 длина + UTF-8 | string |  |  |
| 3 | `shipDesignName` | строка: u16 длина + UTF-8 | string |  |  |
| 4 | `uridiumPrice` | int32 BE (4 байта) | int | rotl 3 |  |
| 5 | `voucherPrice` | int32 BE (4 байта) | int | rotl 14 |  |
| 6 | `hangarId` | int32 BE (4 байта) | int | rotl 3 |  |
| 7 | `hangarName` | строка: u16 длина + UTF-8 | string |  |  |
| 8 | `mapId` | int32 BE (4 байта) | int | rotl 25 |  |

<a id="soundtriggermodule"></a>
### SoundTriggerModule

| | |
|---|---|
| id | `-1121` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [CreateMinimapMark](other.md#createminimapmark), [HintWindowAddComand](other.md#hintwindowaddcomand), [MapAssetIconAddHighlightCommand](commands.md#mapasseticonaddhighlightcommand), [UIItemAddHighlightCommand](commands.md#uiitemaddhighlightcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `soundId` | int32 BE (4 байта) | int | rotl 18 |  |
| 2 | `playSound` | bool (1 байт: 0/1) | boolean |  |  |

<a id="spaceplaguecounterdatamodule"></a>
### SpacePlagueCounterDataModule

| | |
|---|---|
| id | `14333` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [SpacePlagueBossSummoningProgressCommand](commands.md#spaceplaguebosssummoningprogresscommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `currentValue` | int32 BE (4 байта) | int | rotl 17 |  |
| 2 | `maxValue` | int32 BE (4 байта) | int | rotl 13 |  |
| 3 | `active` | bool (1 байт: 0/1) | boolean |  |  |

<a id="stationmodulemodule"></a>
### StationModuleModule

| | |
|---|---|
| id | `6017` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [AvailableModulesCommand](commands.md#availablemodulescommand), [EquippedModulesModule](modules.md#equippedmodulesmodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `asteroidId` | int32 BE (4 байта) | int | rotl 20 |  |
| 2 | `itemId` | int32 BE (4 байта) | int | rotl 7 |  |
| 3 | `slotId` | int32 BE (4 байта) | int | rotl 19 |  |
| 4 | `type` | int16 BE (2 байта) | short |  |  |
| 5 | `currentHitpoints` | int32 BE (4 байта) | int | rotl 16 |  |
| 6 | `maxHitpoints` | int32 BE (4 байта) | int | rotl 26 |  |
| 7 | `currentShield` | int32 BE (4 байта) | int | rotl 11 |  |
| 8 | `maxShield` | int32 BE (4 байта) | int | rotl 21 |  |
| 9 | `upgradeLevel` | int32 BE (4 байта) | int | rotl 19 |  |
| 10 | `ownerName` | строка: u16 длина + UTF-8 | string |  |  |
| 11 | `installationSeconds` | int32 BE (4 байта) | int | rotl 16 |  |
| 12 | `installationSecondsLeft` | int32 BE (4 байта) | int | rotl 3 |  |
| 13 | `emergencyRepairSecondsLeft` | int32 BE (4 байта) | int | rotl 6 |  |
| 14 | `emergencyRepairSecondsTotal` | int32 BE (4 байта) | int | rotl 4 |  |
| 15 | `emergencyRepairCost` | int32 BE (4 байта) | int | rotl 31 |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `MODULETYPE_NONE` | int | `0` |
| `MODULETYPE_DESTROYED` | int | `1` |
| `MODULETYPE_HULL` | int | `2` |
| `MODULETYPE_DEFLECTOR` | int | `3` |
| `MODULETYPE_REPAIR` | int | `4` |
| `MODULETYPE_LASER_HIGH_RANGE` | int | `5` |
| `MODULETYPE_LASER_MID_RANGE` | int | `6` |
| `MODULETYPE_LASER_LOW_RANGE` | int | `7` |
| `MODULETYPE_ROCKET_MID_ACCURACY` | int | `8` |
| `MODULETYPE_ROCKET_LOW_ACCURACY` | int | `9` |
| `MODULETYPE_HONOR_BOOSTER` | int | `10` |
| `MODULETYPE_DAMAGE_BOOSTER` | int | `11` |
| `MODULETYPE_EXPERIENCE_BOOSTER` | int | `12` |
| `MODULETYPE__MAX` | int | `13` |

<a id="statusmodule"></a>
### StatusModule

| | |
|---|---|
| id | `70` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [TechStatusItemModule](modules.md#techstatusitemmodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело пустое: на проводе только `id:int16`.

Константы:

| имя | тип | значение |
|---|---|---|
| `TECHSTATUS_CRAFTING` | int | `0` |
| `TECHSTATUS_READY` | int | `1` |
| `TECHSTATUS_ACTIVE` | int | `2` |
| `TECHSTATUS_COOLING_DOWN` | int | `3` |
| `TECHSTATUS_INACTIVE` | int | `4` |
| `TECHSTATUS__MAX` | int | `5` |

<a id="targetmodule"></a>
### TargetModule

| | |
|---|---|
| id | `12465` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| родитель | [PlayerAttributeModule](modules.md#playerattributemodule) |
| встречается внутри | [GroupMemberInitializationCommand](commands.md#groupmemberinitializationcommand) |
| в записях сессий | не встречался |
| в коде бота | `World`, `WorldSnapshot` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [PlayerAttributeModule](modules.md#playerattributemodule) |
| 2 | `health` | модуль: int16 id + поля (0 — null) | healthmodule |  | [HealthModule](modules.md#healthmodule) |
| 3 | `shipType` | модуль: int16 id + поля (0 — null) | shipiconmodule |  | [ShipIconModule](modules.md#shipiconmodule) |
| 4 | `name` | строка: u16 длина + UTF-8 | string |  |  |

<a id="teamdeathmatchoverviewmodule"></a>
### TeamDeathMatchOverviewModule

| | |
|---|---|
| id | `1523` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [TeamDeathMatchOverviewCommand](commands.md#teamdeathmatchoverviewcommand), [TeamDeathMatchOverviewInitCommand](commands.md#teamdeathmatchoverviewinitcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `matchId` | int32 BE (4 байта) | int | rotl 18 |  |
| 2 | `opponent` | модуль: int16 id + поля (0 — null) | factionmodule |  | [FactionModule](modules.md#factionmodule) |
| 3 | `matchState` | int16 BE (2 байта) | short |  |  |
| 4 | `playersInOwnTeam` | int32 BE (4 байта) | int | rotl 25 |  |
| 5 | `maxPlayerPerTeam` | int32 BE (4 байта) | int | rotl 22 |  |
| 6 | `pointsOfOwnTeam` | int32 BE (4 байта) | int | rotl 13 |  |
| 7 | `pointsOfOpponentTeam` | int32 BE (4 байта) | int | rotl 21 |  |
| 8 | `playersInQueue` | int32 BE (4 байта) | int | rotl 4 |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `MATCHSTATE_MATCH_MAKING` | int | `0` |
| `MATCHSTATE_RUNNING` | int | `1` |
| `MATCHSTATE__MAX` | int | `2` |

<a id="teamdeathmatchresultscreenplayermodule"></a>
### TeamDeathMatchResultScreenPlayerModule

| | |
|---|---|
| id | `1724` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [TeamDeathMatchResultScreenCommand](commands.md#teamdeathmatchresultscreencommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `kills` | int32 BE (4 байта) | int | rotl 31 |  |
| 2 | `deaths` | int32 BE (4 байта) | int | rotl 11 |  |
| 3 | `pointsDelta` | int32 BE (4 байта) | int | rotl 14 |  |
| 4 | `totalDamageGiven` | float64 BE (8 байт) | number |  |  |
| 5 | `totalDamageTaken` | float64 BE (8 байт) | number |  |  |
| 6 | `peakDamageGiven` | int32 BE (4 байта) | int | rotl 9 |  |
| 7 | `winningStreak` | int32 BE (4 байта) | int | rotl 31 |  |
| 8 | `name` | строка: u16 длина + UTF-8 | string |  |  |

<a id="techstatusitemmodule"></a>
### TechStatusItemModule

| | |
|---|---|
| id | `71` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [TechStatusCommand](commands.md#techstatuscommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `techStatus` | модуль: int16 id + поля (0 — null) | statusmodule |  | [StatusModule](modules.md#statusmodule) |
| 2 | `amount` | int32 BE (4 байта) | int | rotl 18 |  |
| 3 | `seconds` | int32 BE (4 байта) | int | rotl 3 |  |

<a id="techtypemodule"></a>
### TechTypeModule

| | |
|---|---|
| id | `68` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [TechActivationCommand](commands.md#techactivationcommand), [TechActivationRequest](requests.md#techactivationrequest), [TechDeactivationCommand](commands.md#techdeactivationcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `typeValue` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `TECHTYPE_ENERGY_LEECH_ARRAY` | int | `0` |
| `TECHTYPE_ENERGY_CHAIN_IMPULSE` | int | `1` |
| `TECHTYPE_ROCKET_PROBABILITY_MAXIMIZER` | int | `2` |
| `TECHTYPE_SHIELD_BACKUP` | int | `3` |
| `TECHTYPE_SPEED_LEECH` | int | `4` |
| `TECHTYPE_BATTLE_REPBOT` | int | `5` |
| `TECHTYPE_CLINGING_IMPULSE_DRONE` | int | `6` |
| `TECHTYPE_ANTI_MINE_TRANSMITTER` | int | `7` |
| `TECHTYPE__MAX` | int | `8` |

<a id="timerstatemodule"></a>
### TimerStateModule

| | |
|---|---|
| id | `1426` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [MenuItemCooldownGroupTimerCommand](commands.md#menuitemcooldowngrouptimercommand), [MenuItemTimerCommand](commands.md#menuitemtimercommand) |
| в записях сессий | не встречался |
| в коде бота | `LowModule`, `ShipSetup`, `World`, `WorldSnapshot` |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `timerStateValue` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `TIMERSTATE_READY` | int | `0` |
| `TIMERSTATE_ACTIVE` | int | `1` |
| `TIMERSTATE_COOLING_DOWN` | int | `2` |
| `TIMERSTATE__MAX` | int | `3` |

<a id="titlefrenzyrankinginfomodule"></a>
### TitleFrenzyRankingInfoModule

| | |
|---|---|
| id | `-1136` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [TitleFrenzyRankingInfoCommand](commands.md#titlefrenzyrankinginfocommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `username` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `score` | float32 BE (4 байта) | number |  |  |
| 3 | `rank` | int32 BE (4 байта) | int | rotl 3 |  |

<a id="trackintvariablemodule"></a>
### TrackIntVariableModule

| | |
|---|---|
| id | `-14909` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| родитель | [TrackVariableModule](modules.md#trackvariablemodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [TrackVariableModule](modules.md#trackvariablemodule) |
| 2 | `value` | int32 BE (4 байта) | int | rotl 27 |  |

<a id="trackstringvariablemodule"></a>
### TrackStringVariableModule

| | |
|---|---|
| id | `-14524` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| родитель | [TrackVariableModule](modules.md#trackvariablemodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [TrackVariableModule](modules.md#trackvariablemodule) |
| 2 | `value` | строка: u16 длина + UTF-8 | string |  |  |

<a id="trackvariablemodule"></a>
### TrackVariableModule

| | |
|---|---|
| id | `758` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| наследники | [TrackIntVariableModule](modules.md#trackintvariablemodule), [TrackStringVariableModule](modules.md#trackstringvariablemodule) |
| встречается внутри | [TrackVariableRequest](requests.md#trackvariablerequest) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `key` | строка: u16 длина + UTF-8 | string |  |  |

<a id="traininggroundstatusdatamodule"></a>
### TrainingGroundStatusDataModule

| | |
|---|---|
| id | `30307` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| наследники | [TrainingGroundConfirmationStatusCommand](commands.md#traininggroundconfirmationstatuscommand), [TrainingGroundFightStatusCommand](commands.md#traininggroundfightstatuscommand), [TrainingGroundLookingForOpponentStatusCommand](commands.md#traininggroundlookingforopponentstatuscommand), [TrainingGroundPreparingForFightStatusCommand](commands.md#traininggroundpreparingforfightstatuscommand), [TrainingGroundRegistrationStatusCommand](commands.md#traininggroundregistrationstatuscommand), [TrainingGroundRegistrationUnavailableLowGearScoreCommand](commands.md#traininggroundregistrationunavailablelowgearscorecommand), [TrainingGroundRegistrationUnavailableStatusCommand](commands.md#traininggroundregistrationunavailablestatuscommand), [TrainingGroundSummingUpStatusCommand](commands.md#traininggroundsummingupstatuscommand) |
| встречается внутри | [TrainingGroundStatusCommand](commands.md#traininggroundstatuscommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело пустое: на проводе только `id:int16`.

<a id="tuplethreemodule"></a>
### TupleThreeModule

| | |
|---|---|
| id | `-10482` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [TrinityTrialsRewardDescriptionCommand](commands.md#trinitytrialsrewarddescriptioncommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `param0` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `param2` | строка: u16 длина + UTF-8 | string |  |  |
| 3 | `param1` | строка: u16 длина + UTF-8 | string |  |  |

<a id="tupletwomodule"></a>
### TupleTwoModule

| | |
|---|---|
| id | `-24804` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [ChatParamCommand](commands.md#chatparamcommand), [HangarShipEquipmentInventoryItem](other.md#hangarshipequipmentinventoryitem), [InventoryItemModule](modules.md#inventoryitemmodule), [TrinityTrialsDropLevelCommand](commands.md#trinitytrialsdroplevelcommand), [TrinityTrialsGateWindowCommand](commands.md#trinitytrialsgatewindowcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `param0` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `param1` | строка: u16 длина + UTF-8 | string |  |  |

<a id="uibuttonactionmodule"></a>
### UIButtonActionModule

| | |
|---|---|
| id | `125` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [UIButtonActionCommand](commands.md#uibuttonactioncommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `buttonAction` | int16 BE (2 байта) | short |  |  |
| 2 | `buttonID` | модуль: int16 id + поля (0 — null) | buttonidmodule |  | [ButtonIDModule](modules.md#buttonidmodule) |
| 3 | `maxFlashes` | int32 BE (4 байта) | int | rotl 5 |  |
| 4 | `showArrow` | bool (1 байт: 0/1) | boolean |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `BUTTONACTION_SHOW_BUTTON` | int | `0` |
| `BUTTONACTION_HIDE_BUTTON` | int | `1` |
| `BUTTONACTION_SHOW_BUTTON_FLASH` | int | `2` |
| `BUTTONACTION_HIDE_BUTTON_FLASH` | int | `3` |
| `BUTTONACTION_ENABLE_MENU_BUTTON` | int | `4` |
| `BUTTONACTION_DISABLE_MENU_BUTTON` | int | `5` |
| `BUTTONACTION__MAX` | int | `6` |

<a id="uiitemsourcemodule"></a>
### UiItemSourceModule

| | |
|---|---|
| id | `-3317` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [UIItemAddHighlightCommand](commands.md#uiitemaddhighlightcommand), [UIItemRemoveHighlightCommand](commands.md#uiitemremovehighlightcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `itemSource` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `ITEMSOURCE_MENU_ITEM_BARS` | int | `0` |
| `ITEMSOURCE_FEATURE_BARS` | int | `1` |
| `ITEMSOURCE_WINDOW` | int | `2` |
| `ITEMSOURCE__MAX` | int | `3` |

<a id="uiwindowactionmodule"></a>
### UIWindowActionModule

| | |
|---|---|
| id | `123` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [UIWindowActionCommand](commands.md#uiwindowactioncommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `windowAction` | int16 BE (2 байта) | short |  |  |
| 2 | `windowID` | модуль: int16 id + поля (0 — null) | windowidmodule |  | [WindowIDModule](modules.md#windowidmodule) |
| 3 | `maxFlashes` | int32 BE (4 байта) | int | rotl 6 |  |
| 4 | `showArrow` | bool (1 байт: 0/1) | boolean |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `WINDOWACTION_SHOW_WINDOW` | int | `0` |
| `WINDOWACTION_HIDE_WINDOW` | int | `1` |
| `WINDOWACTION_MINIMIZE_WINDOW` | int | `2` |
| `WINDOWACTION_MAXIMIZE_WINDOW` | int | `3` |
| `WINDOWACTION_SHOW_WINDOW_FLASH` | int | `4` |
| `WINDOWACTION_HIDE_WINDOW_FLASH` | int | `5` |
| `WINDOWACTION_SHOW_MENU` | int | `6` |
| `WINDOWACTION_HIDE_MENU` | int | `7` |
| `WINDOWACTION__MAX` | int | `8` |

<a id="uiwindowsettingmodule"></a>
### UIWindowSettingModule

| | |
|---|---|
| id | `342` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [UIWindowSettingsCommand](commands.md#uiwindowsettingscommand), [UIWindowSettingsRequest](requests.md#uiwindowsettingsrequest) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `windowID` | модуль: int16 id + поля (0 — null) | windowidmodule |  | [WindowIDModule](modules.md#windowidmodule) |
| 2 | `x` | int32 BE (4 байта) | int | rotl 31 |  |
| 3 | `y` | int32 BE (4 байта) | int | rotl 26 |  |
| 4 | `maximized` | bool (1 байт: 0/1) | boolean |  |  |

<a id="unstableattributemodule"></a>
### UnstableAttributeModule

| | |
|---|---|
| id | `-5551` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [LockAttributeItemModule](modules.md#lockattributeitemmodule), [UnstableModuleModule](modules.md#unstablemodulemodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `boostValue` | float32 BE (4 байта) | number |  |  |
| 2 | `attribute` | строка: u16 длина + UTF-8 | string |  |  |

<a id="unstablemodulemodule"></a>
### UnstableModuleModule

| | |
|---|---|
| id | `-21036` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| наследники | [CannonUnstableModuleModule](modules.md#cannonunstablemodulemodule) |
| встречается внутри | [RogueLiteInventoryCommand](commands.md#rogueliteinventorycommand), [RogueLiteSelectRewardCommand](commands.md#rogueliteselectrewardcommand), [UnstableModuleRestabilizeResultCommand](commands.md#unstablemodulerestabilizeresultcommand), [UnstableModulesListCommand](commands.md#unstablemoduleslistcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `retainCost` | массив модулей: длина u8, у каждого int16 id + поля | vector.<lootmodule> |  | элементы — [LootModule](modules.md#lootmodule) или наследники |
| 2 | `rerollCost` | int32 BE (4 байта) | int | rotl 3 |  |
| 3 | `recycleReturns` | int32 BE (4 байта) | int | rotl 19 |  |
| 4 | `rerollsLeft` | int32 BE (4 байта) | int | rotl 8 |  |
| 5 | `rerollsMax` | int32 BE (4 байта) | int | rotl 29 |  |
| 6 | `shipDesigns` | массив: длина u8, элементы строка: u16 длина + UTF-8 | vector.<string> |  |  |
| 7 | `lootId` | строка: u16 длина + UTF-8 | string |  |  |
| 8 | `itemId` | float64 BE (8 байт) | number |  |  |
| 9 | `attributes` | массив модулей: длина u8, у каждого int16 id + поля | vector.<unstableattributemodule> |  | элементы — [UnstableAttributeModule](modules.md#unstableattributemodule) или наследники |

<a id="updateitemmodule"></a>
### UpdateItemModule

| | |
|---|---|
| id | `136` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [LabUpdateItemCommand](commands.md#labupdateitemcommand) |
| в записях сессий | не встречался |
| в коде бота | `World` |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `itemToUpdate` | модуль: int16 id + поля (0 — null) | labitemmodule |  | [LabItemModule](modules.md#labitemmodule) |
| 2 | `oreCountToUpdateWith` | модуль: int16 id + поля (0 — null) | orecountmodule |  | [OreCountModule](modules.md#orecountmodule) |

<a id="userinventorymodule"></a>
### UserInventoryModule

| | |
|---|---|
| id | `29646` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 32 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `activePremiumDiscount` | int32 BE (4 байта) | int | rotl 22 |  |
| 2 | `inventoryItemModules` | массив модулей: длина int16, у каждого int16 id + поля | vector.<inventoryitemmodule> |  | элементы — [InventoryItemModule](modules.md#inventoryitemmodule) или наследники |
| 3 | `activeHappyUpgradeDiscount` | int32 BE (4 байта) | int | rotl 22 |  |
| 4 | `activeRebateSubDiscount` | int32 BE (4 байта) | int | rotl 8 |  |

<a id="userkeybindingsmodule"></a>
### UserKeyBindingsModule

| | |
|---|---|
| id | `800` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [UserKeyBindingsUpdate](other.md#userkeybindingsupdate) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `actionType` | int16 BE (2 байта) | short |  |  |
| 2 | `keyCodes` | массив: длина u8, элементы int32 BE (4 байта) | vector.<int> | rotl 25 |  |
| 3 | `parameter` | int32 BE (4 байта) | int | rotl 18 |  |
| 4 | `charCode` | int16 BE (2 байта) | short | rotl 14 |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `ACTIONTYPE_JUMP` | int | `0` |
| `ACTIONTYPE_CHANGE_CONFIG` | int | `1` |
| `ACTIONTYPE_ACTIVATE_LASER` | int | `2` |
| `ACTIONTYPE_LAUNCH_ROCKET` | int | `3` |
| `ACTIONTYPE_PET_ACTIVATE` | int | `4` |
| `ACTIONTYPE_PET_GUARD_MODE` | int | `5` |
| `ACTIONTYPE_LOGOUT` | int | `6` |
| `ACTIONTYPE_QUICKSLOT` | int | `7` |
| `ACTIONTYPE_QUICKSLOT_PREMIUM` | int | `8` |
| `ACTIONTYPE_TOGGLE_WINDOWS` | int | `9` |
| `ACTIONTYPE_PERFORMANCE_MONITORING` | int | `10` |
| `ACTIONTYPE_ZOOM_IN` | int | `11` |
| `ACTIONTYPE_ZOOM_OUT` | int | `12` |
| `ACTIONTYPE_PET_REPAIR_SHIP` | int | `13` |
| `ACTIONTYPE_FOCUS_CHAT` | int | `14` |
| `ACTIONTYPE_TOGGLE_CATEGORY_BAR` | int | `15` |
| `ACTIONTYPE_TOGGLE_PRO_ACTION_BAR` | int | `16` |
| `ACTIONTYPE_AUTO_ACTION_BAR` | int | `17` |
| `ACTIONTYPE__MAX` | int | `18` |

<a id="vipmerchantexchangeitemmodule"></a>
### VIPMerchantExchangeItemModule

| | |
|---|---|
| id | `-30805` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [VIPMerchantExchangeModule](modules.md#vipmerchantexchangemodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `amountOwned` | float64 BE (8 байт) | number |  |  |
| 2 | `amount` | int32 BE (4 байта) | double | rotl 22 |  |
| 3 | `lootId` | строка: u16 длина + UTF-8 | string |  |  |

<a id="vipmerchantexchangemodule"></a>
### VIPMerchantExchangeModule

| | |
|---|---|
| id | `-17272` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [VIPMerchantExchangeInfoCommand](commands.md#vipmerchantexchangeinfocommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `priority` | int32 BE (4 байта) | int | rotl 23 |  |
| 2 | `claimCount` | int32 BE (4 байта) | int | rotl 12 |  |
| 3 | `costs` | массив модулей: длина u8, у каждого int16 id + поля | vector.<vipmerchantexchangeitemmodule> |  | элементы — [VIPMerchantExchangeItemModule](modules.md#vipmerchantexchangeitemmodule) или наследники |
| 4 | `isSpecial` | bool (1 байт: 0/1) | boolean |  |  |
| 5 | `claimLimit` | int32 BE (4 байта) | int | rotl 1 |  |
| 6 | `reward` | модуль: int16 id + поля (0 — null) | vipmerchantexchangeitemmodule |  | [VIPMerchantExchangeItemModule](modules.md#vipmerchantexchangeitemmodule) |

<a id="wargamelobbystatusmodule"></a>
### WarGameLobbyStatusModule

| | |
|---|---|
| id | `8723` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [WarGameInitLobbyCommand](commands.md#wargameinitlobbycommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `status` | int16 BE (2 байта) | short |  |  |
| 2 | `playerCount` | int32 BE (4 байта) | int | rotl 27 |  |
| 3 | `minPlayers` | int32 BE (4 байта) | int | rotl 7 |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `STATUS_GEAR_SCORE_TOO_LOW` | int | `0` |
| `STATUS_READY` | int | `1` |
| `STATUS_IN_QUEUE` | int | `2` |
| `STATUS__MAX` | int | `3` |

<a id="wildcardmessagemodule"></a>
### WildcardMessageModule

| | |
|---|---|
| id | `-11366` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| родитель | [MessageModule](modules.md#messagemodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [MessageModule](modules.md#messagemodule) |
| 2 | `message` | модуль: int16 id + поля (0 — null) | messagekeylistwildcardmodule |  | [MessageKeyListWildcardModule](modules.md#messagekeylistwildcardmodule) |

<a id="windowidmodule"></a>
### WindowIDModule

| | |
|---|---|
| id | `121` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [UIWindowActionModule](modules.md#uiwindowactionmodule), [UIWindowBlockModeCommand](commands.md#uiwindowblockmodecommand), [UIWindowSettingModule](modules.md#uiwindowsettingmodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `idValue` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `WINDOWID_USER_INFO` | int | `0` |
| `WINDOWID_SHIP_INFO` | int | `1` |
| `WINDOWID_QUEST` | int | `2` |
| `WINDOWID_LOG` | int | `3` |
| `WINDOWID_MINIMAP` | int | `4` |
| `WINDOWID_SETTINGS` | int | `5` |
| `WINDOWID_HELP` | int | `6` |
| `WINDOWID_TRADE` | int | `7` |
| `WINDOWID_SPACEMAP` | int | `8` |
| `WINDOWID_BOOSTER` | int | `9` |
| `WINDOWID_SPACEBALL` | int | `10` |
| `WINDOWID_INVASION` | int | `11` |
| `WINDOWID_CTB` | int | `12` |
| `WINDOWID_TDM` | int | `13` |
| `WINDOWID_CHAT` | int | `14` |
| `WINDOWID_CLI` | int | `15` |
| `WINDOWID_GROUP` | int | `16` |
| `WINDOWID_REFINEMENT` | int | `17` |
| `WINDOWID_ACHIEVEMENTS` | int | `18` |
| `WINDOWID_PET` | int | `19` |
| `WINDOWID_VIDEO_WINDOW` | int | `20` |
| `WINDOWID_ASSIST_WINDOW` | int | `21` |
| `WINDOWID_MINIMAP_WINDOW` | int | `22` |
| `WINDOWID_ADVERTISEMENT` | int | `23` |
| `WINDOWID_MENU_MAIN` | int | `24` |
| `WINDOWID_MENU_QUICK` | int | `25` |
| `WINDOWID_MENU_TOP` | int | `26` |
| `WINDOWID__MAX` | int | `27` |

<a id="windowsettingsmodule"></a>
### WindowSettingsModule

| | |
|---|---|
| id | `272` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [UserSettingsCommand](commands.md#usersettingscommand) |
| в записях сессий | не встречался |
| в коде бота | `World` |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `minmapScale` | int32 BE (4 байта) | int | rotl 3 |  |
| 2 | `barStatus` | строка: u16 длина + UTF-8 | string |  |  |
| 3 | `hideAllWindows` | bool (1 байт: 0/1) | boolean |  |  |

<a id="wordpuzzlelettermodule"></a>
### WordPuzzleLetterModule

| | |
|---|---|
| id | `6279` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [WordPuzzleLetterAchievedCommand](commands.md#wordpuzzleletterachievedcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `letterValue` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `letterIndex` | int32 BE (4 байта) | int | rotl 6 |  |

<a id="worldbosscompletionmodule"></a>
### WorldBossCompletionModule

| | |
|---|---|
| id | `-31840` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [WorldBossRewardModule](modules.md#worldbossrewardmodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `completionTo` | int32 BE (4 байта) | int | rotl 7 |  |
| 2 | `normalAmount` | int32 BE (4 байта) | int | rotl 11 |  |
| 3 | `completionFrom` | int32 BE (4 байта) | int | rotl 16 |  |
| 4 | `lootId` | строка: u16 длина + UTF-8 | string |  |  |
| 5 | `easyAmount` | int32 BE (4 байта) | int | rotl 19 |  |

<a id="worldbossrankinginfomodule"></a>
### WorldBossRankingInfoModule

| | |
|---|---|
| id | `-24471` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [WorldBossRankingInfoCommand](commands.md#worldbossrankinginfocommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `rank` | int32 BE (4 байта) | int | rotl 28 |  |
| 2 | `score` | int32 BE (4 байта) | int | rotl 29 |  |
| 3 | `username` | строка: u16 длина + UTF-8 | string |  |  |
| 4 | `timeTaken` | float64 BE (8 байт) | number |  |  |

<a id="worldbossrewardmodule"></a>
### WorldBossRewardModule

| | |
|---|---|
| id | `10824` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [WorldBossRewardsInfoCommand](commands.md#worldbossrewardsinfocommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `rewards` | массив модулей: длина u8, у каждого int16 id + поля | vector.<worldbosscompletionmodule> |  | элементы — [WorldBossCompletionModule](modules.md#worldbosscompletionmodule) или наследники |

<a id="xenoresonatoreffectconfigmodule"></a>
### XenoResonatorEffectConfigModule

| | |
|---|---|
| id | `-6582` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [XenoResonatorGemConfigModule](modules.md#xenoresonatorgemconfigmodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `values` | массив: длина u8, элементы int32 BE (4 байта) | vector.<int> | rotl 7 |  |
| 2 | `weight` | int32 BE (4 байта) | int | rotl 16 |  |
| 3 | `effect` | int16 BE (2 байта) | short |  |  |
| 4 | `maxLv` | int32 BE (4 байта) | int | rotl 5 |  |
| 5 | `materialLootId` | строка: u16 длина + UTF-8 | string |  |  |

<a id="xenoresonatorgemconfigmodule"></a>
### XenoResonatorGemConfigModule

| | |
|---|---|
| id | `20921` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [XenoResonatorConfigResult](other.md#xenoresonatorconfigresult) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `type` | int16 BE (2 байта) | short |  |  |
| 2 | `levels` | массив модулей: длина u8, у каждого int16 id + поля | vector.<xenoresonatorlevelconfigmodule> |  | элементы — [XenoResonatorLevelConfigModule](modules.md#xenoresonatorlevelconfigmodule) или наследники |
| 3 | `effects` | массив модулей: длина u8, у каждого int16 id + поля | vector.<xenoresonatoreffectconfigmodule> |  | элементы — [XenoResonatorEffectConfigModule](modules.md#xenoresonatoreffectconfigmodule) или наследники |

<a id="xenoresonatorlevelconfigmodule"></a>
### XenoResonatorLevelConfigModule

| | |
|---|---|
| id | `-28802` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [XenoResonatorGemConfigModule](modules.md#xenoresonatorgemconfigmodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `damageBasisPoints` | int32 BE (4 байта) | int | rotl 11 |  |
| 2 | `effectChanceBasisPoints` | int32 BE (4 байта) | int | rotl 25 |  |
| 3 | `level` | int32 BE (4 байта) | int | rotl 16 |  |
| 4 | `upgradeSuccessBasisPoints` | int32 BE (4 байта) | int | rotl 31 |  |
| 5 | `lootId` | строка: u16 длина + UTF-8 | string |  |  |

<a id="xenoresonatorslotmodule"></a>
### XenoResonatorSlotModule

| | |
|---|---|
| id | `11626` (int16; сборка 53972741) |
| направление | вложенный модуль (внутри других пакетов) |
| встречается внутри | [HangarShipEquipmentMsg](other.md#hangarshipequipmentmsg) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `slotId` | int32 BE (4 байта) | int | rotl 16 |  |
| 2 | `type` | int16 BE (2 байта) | short |  |  |
| 3 | `itemId` | float64 BE (8 байт) | number |  |  |
| 4 | `enabled` | bool (1 байт: 0/1) | boolean |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `TYPE_NONE` | int | `0` |
| `TYPE_DRIVE_ATK` | int | `1` |
| `TYPE_DRIVE_DEF` | int | `2` |
| `TYPE__MAX` | int | `3` |

