<!-- Сгенерировано tools/protocol_doc.py из reference/protocol/packets-2026-11-18.json (сборка клиента 53972741, 2026-11-18); не править руками. -->

# Команды сервера (*Command)

780 типов. Как читать: [README](README.md).

<a id="abilityeffectactivationcommand"></a>
### AbilityEffectActivationCommand

| | |
|---|---|
| id | `275` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 23 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `selectedAbilityId` | int32 BE (4 байта) | int | rotl 29 |  |
| 2 | `activatorId` | int32 BE (4 байта) | int | rotl 11 |  |
| 3 | `isPersistent` | bool (1 байт: 0/1) | boolean |  |  |
| 4 | `targetIds` | массив: длина u8, элементы int32 BE (4 байта) | vector.<int> | rotl 31 |  |

<a id="abilityeffectdeactivationcommand"></a>
### AbilityEffectDeActivationCommand

| | |
|---|---|
| id | `282` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `selectedAbilityId` | int32 BE (4 байта) | int | rotl 25 |  |
| 2 | `activatorId` | int32 BE (4 байта) | int | rotl 15 |  |
| 3 | `targetIds` | массив: длина u8, элементы int32 BE (4 байта) | vector.<int> | rotl 29 |  |

<a id="abilitystartcommand"></a>
### AbilityStartCommand

| | |
|---|---|
| id | `279` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 18 |
| в коде бота | `MirrorCapture` |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `selectedAbilityId` | int32 BE (4 байта) | int | rotl 12 |  |
| 2 | `activatorId` | int32 BE (4 байта) | int | rotl 28 |  |
| 3 | `noStopCommand` | bool (1 байт: 0/1) | boolean |  |  |

<a id="abilitystatusfullcommand"></a>
### AbilityStatusFullCommand

| | |
|---|---|
| id | `277` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `abilities` | массив модулей: длина u8, у каждого int16 id + поля | vector.<abilitystatussinglecommand> |  | элементы — [AbilityStatusSingleCommand](commands.md#abilitystatussinglecommand) или наследники |

<a id="abilitystatussinglecommand"></a>
### AbilityStatusSingleCommand

| | |
|---|---|
| id | `276` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [AbilityStatusFullCommand](commands.md#abilitystatusfullcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `abilityTypeId` | int32 BE (4 байта) | int | rotl 26 |  |
| 2 | `isActivatable` | bool (1 байт: 0/1) | boolean |  |  |

<a id="abilitystopcommand"></a>
### AbilityStopCommand

| | |
|---|---|
| id | `278` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 12 |
| в коде бота | `MirrorCapture` |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `selectedAbilityId` | int32 BE (4 байта) | int | rotl 11 |  |
| 2 | `activatorId` | int32 BE (4 байта) | int | rotl 6 |  |
| 3 | `targetIds` | массив: длина u8, элементы int32 BE (4 байта) | vector.<int> | rotl 19 |  |

<a id="absusermessageinfocommand"></a>
### AbsUserMessageInfoCommand

| | |
|---|---|
| id | `-22216` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| наследники | [UserMessageAuctionInfoCommand](commands.md#usermessageauctioninfocommand), [UserMessageClanInfoCommand](commands.md#usermessageclaninfocommand), [UserMessageInfoCommand](commands.md#usermessageinfocommand), [UserMessageInfoInfoCommand](commands.md#usermessageinfoinfocommand), [UserMessageSystemInfoCommand](commands.md#usermessagesysteminfocommand) |
| встречается внутри | [UserMessageDeleteCommand](commands.md#usermessagedeletecommand), [UserMessageInboxListCommand](commands.md#usermessageinboxlistcommand), [UserMessageNewCommand](commands.md#usermessagenewcommand), [UserMessageOutboxListCommand](commands.md#usermessageoutboxlistcommand), [UserMessageSendCommand](commands.md#usermessagesendcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `messageId` | int32 BE (4 байта) | int | rotl 1 |  |
| 2 | `subject` | строка: u16 длина + UTF-8 | string |  |  |
| 3 | `status` | int32 BE (4 байта) | int | rotl 11 |  |
| 4 | `parent` | bool (1 байт: 0/1) | boolean |  |  |
| 5 | `insertDate` | строка: u16 длина + UTF-8 | string |  |  |
| 6 | `boxId` | float64 BE (8 байт) | number |  |  |
| 7 | `body` | строка: u16 длина + UTF-8 | string |  |  |
| 8 | `replacements` | строка: u16 длина + UTF-8 | string |  |  |
| 9 | `type` | int32 BE (4 байта) | int | rotl 29 |  |
| 10 | `isReceived` | int32 BE (4 байта) | int | rotl 30 |  |
| 11 | `senderId` | int32 BE (4 байта) | int | rotl 6 |  |
| 12 | `attachments` | массив модулей: длина u8, у каждого int16 id + поля | vector.<lootmodule> |  | элементы — [LootModule](modules.md#lootmodule) или наследники |

<a id="accountstatuschangecommand"></a>
### AccountStatusChangeCommand

| | |
|---|---|
| id | `9958` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `premium` | bool (1 байт: 0/1) | boolean |  |  |

<a id="achievementearnedcommand"></a>
### AchievementEarnedCommand

| | |
|---|---|
| id | `107` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `state` | int16 BE (2 байта) | short |  |  |
| 2 | `achievementId` | int32 BE (4 байта) | int | rotl 31 |  |
| 3 | `done` | bool (1 байт: 0/1) | boolean |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `BARGAINSTATE_USER_NOT_ELIGIBLE_YET` | int | `0` |
| `BARGAINSTATE_PENDING` | int | `1` |
| `BARGAINSTATE_USED` | int | `2` |
| `BARGAINSTATE_NO_OFFER` | int | `3` |
| `BARGAINSTATE__MAX` | int | `4` |

<a id="achievementendcommand"></a>
### AchievementEndCommand

| | |
|---|---|
| id | `108` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело пустое: на проводе только `id:int16`.

<a id="achievementinfocommand"></a>
### AchievementInfoCommand

| | |
|---|---|
| id | `10059` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [AchievementListCommand](commands.md#achievementlistcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `level` | int32 BE (4 байта) | int | rotl 29 |  |
| 2 | `score` | float64 BE (8 байт) | number |  |  |
| 3 | `achievementId` | строка: u16 длина + UTF-8 | string |  |  |
| 4 | `lastUpdate` | строка: u16 длина + UTF-8 | string |  |  |

<a id="achievementlistcommand"></a>
### AchievementListCommand

| | |
|---|---|
| id | `-11722` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `titleCommandList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<achievementtitlecommand> |  | элементы — [AchievementTitleCommand](commands.md#achievementtitlecommand) или наследники |
| 2 | `list` | массив модулей: длина u8, у каждого int16 id + поля | vector.<achievementinfocommand> |  | элементы — [AchievementInfoCommand](commands.md#achievementinfocommand) или наследники |
| 3 | `unlockAchievements1` | массив модулей: длина u8, у каждого int16 id + поля | vector.<achievementinfocommand> |  | элементы — [AchievementInfoCommand](commands.md#achievementinfocommand) или наследники |
| 4 | `nextAchievements` | массив модулей: длина u8, у каждого int16 id + поля | vector.<achievementinfocommand> |  | элементы — [AchievementInfoCommand](commands.md#achievementinfocommand) или наследники |
| 5 | `unlockAchievements2` | массив модулей: длина u8, у каждого int16 id + поля | vector.<achievementinfocommand> |  | элементы — [AchievementInfoCommand](commands.md#achievementinfocommand) или наследники |
| 6 | `displayTitleId` | int32 BE (4 байта) | int | rotl 17 |  |

<a id="achievementtitlecommand"></a>
### AchievementTitleCommand

| | |
|---|---|
| id | `-22207` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [AchievementListCommand](commands.md#achievementlistcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `id` | int32 BE (4 байта) | int | rotl 8 |  |
| 2 | `key` | строка: u16 длина + UTF-8 | string |  |  |

<a id="achievementvaluecommand"></a>
### AchievementValueCommand

| | |
|---|---|
| id | `-22332` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `key` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `value` | float64 BE (8 байт) | number |  |  |

<a id="activationzonestatuscommand"></a>
### ActivationZoneStatusCommand

| | |
|---|---|
| id | `-7890` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `poiId` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `maxValue` | int32 BE (4 байта) | int | rotl 8 |  |
| 3 | `currentValue` | int32 BE (4 байта) | int | rotl 13 |  |

<a id="activeperkupdatecommand"></a>
### ActivePerkUpdateCommand

| | |
|---|---|
| id | `23065` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `activePerkModuleList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<activeperkmodule> |  | элементы — [ActivePerkModule](modules.md#activeperkmodule) или наследники |

<a id="addbeaconcommand"></a>
### AddBeaconCommand

| | |
|---|---|
| id | `4440` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| родитель | [AddMapEntityCommand](commands.md#addmapentitycommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [AddMapEntityCommand](commands.md#addmapentitycommand) |
| 2 | `beaconId` | int32 BE (4 байта) | int | rotl 23 |  |

<a id="addboxcommand"></a>
### AddBoxCommand

| | |
|---|---|
| id | `-24584` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| родитель | [AddMapEntityCommand](commands.md#addmapentitycommand) |
| в записях сессий | клиент→сервер 0, сервер→клиент 1811 |
| в коде бота | `GameConnection`, `MirrorCapture`, `World` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [AddMapEntityCommand](commands.md#addmapentitycommand) |
| 2 | `boxType` | строка: u16 длина + UTF-8 | string |  |  |

<a id="addfireworkboxcommand"></a>
### AddFireworkBoxCommand

| | |
|---|---|
| id | `22025` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| родитель | [AddMapEntityCommand](commands.md#addmapentitycommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [AddMapEntityCommand](commands.md#addmapentitycommand) |
| 2 | `typeId` | int32 BE (4 байта) | int | rotl 16 |  |
| 3 | `colourCode` | int32 BE (4 байта) | int | rotl 25 |  |
| 4 | `eventModifier` | строка: u16 длина + UTF-8 | string |  |  |

<a id="addmapentitycommand"></a>
### AddMapEntityCommand

| | |
|---|---|
| id | `31838` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| наследники | [AddBeaconCommand](commands.md#addbeaconcommand), [AddBoxCommand](commands.md#addboxcommand), [AddFireworkBoxCommand](commands.md#addfireworkboxcommand), [AddMineCommand](commands.md#addminecommand), [AddOreCommand](commands.md#addorecommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `x` | int32 BE (4 байта) | int | rotl 31 |  |
| 2 | `hash` | строка: u16 длина + UTF-8 | string |  |  |
| 3 | `y` | int32 BE (4 байта) | int | rotl 11 |  |

<a id="addminecommand"></a>
### AddMineCommand

| | |
|---|---|
| id | `-28406` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| родитель | [AddMapEntityCommand](commands.md#addmapentitycommand) |
| в записях сессий | клиент→сервер 0, сервер→клиент 20 |
| в коде бота | `MirrorCapture`, `World`, `WorldSnapshot` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [AddMapEntityCommand](commands.md#addmapentitycommand) |
| 2 | `maxSkill5b` | bool (1 байт: 0/1) | boolean |  |  |
| 3 | `maxSkill1` | bool (1 байт: 0/1) | boolean |  |  |
| 4 | `typeId` | int32 BE (4 байта) | int | rotl 16 |  |

<a id="addorecommand"></a>
### AddOreCommand

| | |
|---|---|
| id | `147` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| родитель | [AddMapEntityCommand](commands.md#addmapentitycommand) |
| в записях сессий | клиент→сервер 0, сервер→клиент 616 |
| в коде бота | `BoxPicker`, `MirrorCapture`, `OreMaps`, `World`, `WorldFeed` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [AddMapEntityCommand](commands.md#addmapentitycommand) |
| 2 | `oreType` | модуль: int16 id + поля (0 — null) | oretypemodule |  | [OreTypeModule](modules.md#oretypemodule) |

<a id="advertisementviablecommand"></a>
### AdvertisementViableCommand

| | |
|---|---|
| id | `67` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело пустое: на проводе только `id:int16`.

<a id="agatuseventbossinfocommand"></a>
### AgatusEventBossInfoCommand

| | |
|---|---|
| id | `-31974` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| встречается внутри | [AgatusEventInfoCommand](commands.md#agatuseventinfocommand) |
| в записях сессий | клиент→сервер 0, сервер→клиент 4 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `bossCount` | int32 BE (4 байта) | int | rotl 19 |  |
| 2 | `leftToKill` | int32 BE (4 байта) | int | rotl 13 |  |

<a id="agatuseventinfocommand"></a>
### AgatusEventInfoCommand

| | |
|---|---|
| id | `23108` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 4 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `timeInfoCommand` | модуль: int16 id + поля (0 — null) | agatuseventtimeinfocommand |  | [AgatusEventTimeInfoCommand](commands.md#agatuseventtimeinfocommand) |
| 2 | `type` | int16 BE (2 байта) | short |  |  |
| 3 | `npcID` | int32 BE (4 байта) | int | rotl 9 |  |
| 4 | `textKey` | строка: u16 длина + UTF-8 | string |  |  |
| 5 | `bossInfoCommand` | модуль: int16 id + поля (0 — null) | agatuseventbossinfocommand |  | [AgatusEventBossInfoCommand](commands.md#agatuseventbossinfocommand) |

<a id="agatuseventtimeinfocommand"></a>
### AgatusEventTimeInfoCommand

| | |
|---|---|
| id | `19620` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [AgatusEventInfoCommand](commands.md#agatuseventinfocommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `timeToEndSpawn` | float64 BE (8 байт) | number |  |  |
| 2 | `timeToNextSpawn` | float64 BE (8 байт) | number |  |  |

<a id="allowunityonlycommand"></a>
### AllowUnityOnlyCommand

| | |
|---|---|
| id | `-21429` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело пустое: на проводе только `id:int16`.

<a id="ammunitionbuycommand"></a>
### AmmunitionBuyCommand

| | |
|---|---|
| id | `42` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `transactionStatus` | int16 BE (2 байта) | short |  |  |
| 2 | `ammunitionType` | модуль: int16 id + поля (0 — null) | ammunitiontypemodule |  | [AmmunitionTypeModule](modules.md#ammunitiontypemodule) |
| 3 | `amount` | int32 BE (4 байта) | int | rotl 1 |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `TRANSACTIONSTATUS_SUCCESSFULL` | int | `0` |
| `TRANSACTIONSTATUS_NOT_ENOUGH_CREDITS` | int | `1` |
| `TRANSACTIONSTATUS_NOT_ENOUGH_URIDIUM` | int | `2` |
| `TRANSACTIONSTATUS_NOT_ENOUGH_SPACE` | int | `3` |
| `TRANSACTIONSTATUS__MAX` | int | `4` |

<a id="ammunitionemptycommand"></a>
### AmmunitionEmptyCommand

| | |
|---|---|
| id | `12` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `ammunitionType` | int16 BE (2 байта) | short |  |  |
| 2 | `alternativeAvailable` | bool (1 байт: 0/1) | boolean |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `AMMUNITIONTYPE_LASER` | int | `0` |
| `AMMUNITIONTYPE_ROCKET` | int | `1` |
| `AMMUNITIONTYPE_MINES` | int | `2` |
| `AMMUNITIONTYPE__MAX` | int | `3` |

<a id="ammunitionfallbackcommand"></a>
### AmmunitionFallbackCommand

| | |
|---|---|
| id | `13` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `ammunitionType` | int16 BE (2 байта) | short |  |  |
| 2 | `typeIdOld` | int32 BE (4 байта) | int | rotl 22 |  |
| 3 | `typeIdNew` | int32 BE (4 байта) | int | rotl 16 |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `AMMUNITIONTYPE_LASER` | int | `0` |
| `AMMUNITIONTYPE_ROCKET` | int | `1` |
| `AMMUNITIONTYPE_MINES` | int | `2` |
| `AMMUNITIONTYPE__MAX` | int | `3` |

<a id="ammunitionprizeinfocommand"></a>
### AmmunitionPrizeInfoCommand

| | |
|---|---|
| id | `40` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `ammunitionPrizeItemList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<ammunitionprizeitem> |  | элементы — [AmmunitionPrizeItem](other.md#ammunitionprizeitem) или наследники |

<a id="apotheosisprogresscommand"></a>
### ApotheosisProgressCommand

| | |
|---|---|
| id | `5006` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 144 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `rewardStatusIncluded` | bool (1 байт: 0/1) | boolean |  |  |
| 2 | `totalPoints` | int32 BE (4 байта) | int | rotl 4 |  |
| 3 | `participationReward` | модуль: int16 id + поля (0 — null) | apotheosisrewardmodule |  | [ApotheosisRewardModule](modules.md#apotheosisrewardmodule) |
| 4 | `phase` | int16 BE (2 байта) | short |  |  |
| 5 | `lastHitReward` | модуль: int16 id + поля (0 — null) | apotheosisrewardmodule |  | [ApotheosisRewardModule](modules.md#apotheosisrewardmodule) |
| 6 | `remainingSeconds` | float64 BE (8 байт) | number |  |  |
| 7 | `weeklyRanking` | массив модулей: длина u8, у каждого int16 id + поля | vector.<apotheosisrankingentrymodule> |  | элементы — [ApotheosisRankingEntryModule](modules.md#apotheosisrankingentrymodule) или наследники |
| 8 | `timeToEventEndSeconds` | float64 BE (8 байт) | number |  |  |
| 9 | `nextResetTime` | float64 BE (8 байт) | number |  |  |
| 10 | `bossLevel` | int32 BE (4 байта) | int | rotl 30 |  |
| 11 | `victoryReward` | модуль: int16 id + поля (0 — null) | apotheosisrewardmodule |  | [ApotheosisRewardModule](modules.md#apotheosisrewardmodule) |
| 12 | `hpPercent` | int32 BE (4 байта) | int | rotl 3 |  |
| 13 | `currentPoints` | int32 BE (4 байта) | int | rotl 30 |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `PHASE_WAITING` | int | `0` |
| `PHASE_COLLECTING` | int | `1` |
| `PHASE_BOSS` | int | `2` |
| `PHASE__MAX` | int | `3` |

<a id="applyacceptcommand"></a>
### ApplyAcceptCommand

| | |
|---|---|
| id | `-16822` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `errorMsg` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |
| 2 | `applyId` | int32 BE (4 байта) | int | rotl 17 |  |
| 3 | `command` | модуль: int16 id + поля (0 — null) | clanmemberlistcommand |  | [ClanMemberListCommand](commands.md#clanmemberlistcommand) |
| 4 | `success` | bool (1 байт: 0/1) | boolean |  |  |

<a id="applyclancommand"></a>
### ApplyClanCommand

| | |
|---|---|
| id | `-22750` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `clanId` | int32 BE (4 байта) | int | rotl 11 |  |
| 2 | `errorMsg` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |
| 3 | `credits` | int32 BE (4 байта) | int | rotl 14 |  |
| 4 | `success` | bool (1 байт: 0/1) | boolean |  |  |
| 5 | `applyId` | int32 BE (4 байта) | int | rotl 9 |  |

<a id="applydeclinecommand"></a>
### ApplyDeclineCommand

| | |
|---|---|
| id | `-16645` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `success` | bool (1 байт: 0/1) | boolean |  |  |
| 2 | `errorMsg` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |
| 3 | `applyId` | int32 BE (4 байта) | int | rotl 24 |  |

<a id="arenastatuscommand"></a>
### ArenaStatusCommand

| | |
|---|---|
| id | `793` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `survivors` | int32 BE (4 байта) | int | rotl 22 |  |
| 2 | `secondsLeftInPhase` | int32 BE (4 байта) | int | rotl 13 |  |
| 3 | `arenaType` | int16 BE (2 байта) | short |  |  |
| 4 | `warpWarningOffsetSeconds` | int32 BE (4 байта) | int | rotl 19 |  |
| 5 | `status` | int16 BE (2 байта) | short |  |  |
| 6 | `opponentName` | строка: u16 длина + UTF-8 | string |  |  |
| 7 | `opponentId` | int32 BE (4 байта) | int | rotl 14 |  |
| 8 | `currentRound` | int32 BE (4 байта) | int | rotl 4 |  |
| 9 | `opponentInstanceId` | int32 BE (4 байта) | int | rotl 8 |  |
| 10 | `participants` | int32 BE (4 байта) | int | rotl 16 |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `MATCHSTATUS_SCHEDULED` | int | `0` |
| `MATCHSTATUS_WAITING_FOR_PLAYERS` | int | `1` |
| `MATCHSTATUS_COUNTDOWN` | int | `2` |
| `MATCHSTATUS_FIGHTING` | int | `3` |
| `MATCHSTATUS_RADIATION_ACTIVE` | int | `4` |
| `MATCHSTATUS_DONE` | int | `5` |
| `MATCHSTATUS_DESTROYABLE` | int | `6` |
| `MATCHSTATUS_NONE` | int | `7` |
| `MATCHSTATUS__MAX` | int | `8` |
| `ARENATYPE_JACKPOT` | int | `0` |
| `ARENATYPE__MAX` | int | `1` |

<a id="arenasurvivorsupdatecommand"></a>
### ArenaSurvivorsUpdateCommand

| | |
|---|---|
| id | `-21740` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `survivors` | int32 BE (4 байта) | int | rotl 31 |  |
| 2 | `arenaId` | int32 BE (4 байта) | int | rotl 21 |  |
| 3 | `participants` | int32 BE (4 байта) | int | rotl 5 |  |

<a id="argstackcommand"></a>
### ArgStackCommand

| | |
|---|---|
| id | `10462` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [BaseStackCommand](commands.md#basestackcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `value` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `value2` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |
| 3 | `key` | int16 BE (2 байта) | short |  |  |
| 4 | `type` | int32 BE (4 байта) | int | rotl 28 |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `ARGKEY__COOLDOWN_` | int | `0` |
| `ARGKEY__BOOSTERNAME_` | int | `1` |
| `ARGKEY__module_` | int | `2` |
| `ARGKEY__level_` | int | `3` |
| `ARGKEY__date_` | int | `4` |
| `ARGKEY__userlevel_` | int | `5` |
| `ARGKEY__maxMessages_` | int | `6` |
| `ARGKEY__notesLimit_` | int | `7` |
| `ARGKEY__MINIMUM_BID_` | int | `8` |
| `ARGKEY__NAME_` | int | `9` |
| `ARGKEY__AMOUNT_` | int | `10` |
| `ARGKEY__CURRENCY_` | int | `11` |
| `ARGKEY_XXX` | int | `12` |
| `ARGKEY_YYY` | int | `13` |
| `ARGKEY_DATETIME` | int | `14` |
| `ARGKEY__MAX_BID_` | int | `15` |
| `ARGKEY__MAX` | int | `16` |

<a id="armoryunlockclaimcommand"></a>
### ArmoryUnlockClaimCommand

| | |
|---|---|
| id | `-8550` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `index` | int32 BE (4 байта) | int | rotl 2 |  |
| 2 | `claimed` | bool (1 байт: 0/1) | boolean |  |  |

<a id="armoryunlockclaiminfocommand"></a>
### ArmoryUnlockClaimInfoCommand

| | |
|---|---|
| id | `-17303` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [ArmoryUnlockClaimInfoGroupCommand](commands.md#armoryunlockclaiminfogroupcommand), [ArmoryUnlockInfoCommand](commands.md#armoryunlockinfocommand), [ArmoryUnlockLootShowListCommand](commands.md#armoryunlocklootshowlistcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `special` | bool (1 байт: 0/1) | boolean |  |  |
| 2 | `lootAmount` | int32 BE (4 байта) | int | rotl 3 |  |
| 3 | `lootId` | строка: u16 длина + UTF-8 | string |  |  |
| 4 | `claimed` | bool (1 байт: 0/1) | boolean |  |  |
| 5 | `progressQuantity` | int32 BE (4 байта) | int | rotl 9 |  |
| 6 | `desc` | строка: u16 длина + UTF-8 | string |  |  |
| 7 | `currentProgress` | int32 BE (4 байта) | int | rotl 12 |  |
| 8 | `canClaim` | bool (1 байт: 0/1) | boolean |  |  |
| 9 | `index` | int32 BE (4 байта) | int | rotl 10 |  |

<a id="armoryunlockclaiminfogroupcommand"></a>
### ArmoryUnlockClaimInfoGroupCommand

| | |
|---|---|
| id | `24137` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [ArmoryUnlockInfoCommand](commands.md#armoryunlockinfocommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `claimInfoCommandList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<armoryunlockclaiminfocommand> |  | элементы — [ArmoryUnlockClaimInfoCommand](commands.md#armoryunlockclaiminfocommand) или наследники |
| 2 | `group` | int32 BE (4 байта) | int | rotl 11 |  |

<a id="armoryunlockdrawcommand"></a>
### ArmoryUnlockDrawCommand

| | |
|---|---|
| id | `-6046` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 13 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `count` | int32 BE (4 байта) | int | rotl 11 |  |
| 2 | `type` | int32 BE (4 байта) | int | rotl 26 |  |
| 3 | `rewardModuleList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<rewardmodule> |  | элементы — [RewardModule](modules.md#rewardmodule) или наследники |

<a id="armoryunlockinfocommand"></a>
### ArmoryUnlockInfoCommand

| | |
|---|---|
| id | `-22641` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 28 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `selectedGroup` | int32 BE (4 байта) | int | rotl 16 |  |
| 2 | `canReset` | bool (1 байт: 0/1) | boolean |  |  |
| 3 | `selectedClaimInfoGroupCommand` | массив модулей: длина u8, у каждого int16 id + поля | vector.<armoryunlockclaiminfocommand> |  | элементы — [ArmoryUnlockClaimInfoCommand](commands.md#armoryunlockclaiminfocommand) или наследники |
| 4 | `eventRemainSeconds` | int32 BE (4 байта) | int | rotl 27 |  |
| 5 | `specials` | массив модулей: длина u8, у каждого int16 id + поля | vector.<armoryunlocklootshowlistcommand> |  | элементы — [ArmoryUnlockLootShowListCommand](commands.md#armoryunlocklootshowlistcommand) или наследники |
| 6 | `claimInfoGroupCommands` | массив модулей: длина u8, у каждого int16 id + поля | vector.<armoryunlockclaiminfogroupcommand> |  | элементы — [ArmoryUnlockClaimInfoGroupCommand](commands.md#armoryunlockclaiminfogroupcommand) или наследники |
| 7 | `normal` | модуль: int16 id + поля (0 — null) | armoryunlocklootshowlistcommand |  | [ArmoryUnlockLootShowListCommand](commands.md#armoryunlocklootshowlistcommand) |

<a id="armoryunlocklootshowcommand"></a>
### ArmoryUnlockLootShowCommand

| | |
|---|---|
| id | `16491` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| родитель | [EventLootShowCommand](commands.md#eventlootshowcommand) |
| встречается внутри | [ArmoryUnlockLootShowListCommand](commands.md#armoryunlocklootshowlistcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [EventLootShowCommand](commands.md#eventlootshowcommand) |
| 2 | `showShipIcon` | bool (1 байт: 0/1) | boolean |  |  |
| 3 | `line` | int32 BE (4 байта) | int | rotl 7 |  |

<a id="armoryunlocklootshowlistcommand"></a>
### ArmoryUnlockLootShowListCommand

| | |
|---|---|
| id | `-29831` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [ArmoryUnlockInfoCommand](commands.md#armoryunlockinfocommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `group` | int32 BE (4 байта) | int | rotl 12 |  |
| 2 | `resourceLootId` | строка: u16 длина + UTF-8 | string |  |  |
| 3 | `shipLootId` | строка: u16 длина + UTF-8 | string |  |  |
| 4 | `resourceAmount` | int32 BE (4 байта) | int | rotl 3 |  |
| 5 | `probabilityModuleList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<lootprobabilitymodule> |  | элементы — [LootProbabilityModule](modules.md#lootprobabilitymodule) или наследники |
| 6 | `showLootCommandList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<armoryunlocklootshowcommand> |  | элементы — [ArmoryUnlockLootShowCommand](commands.md#armoryunlocklootshowcommand) или наследники |
| 7 | `claimInfoCommandList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<armoryunlockclaiminfocommand> |  | элементы — [ArmoryUnlockClaimInfoCommand](commands.md#armoryunlockclaiminfocommand) или наследники |

<a id="assemblyreciperemovecommand"></a>
### AssemblyRecipeRemoveCommand

| | |
|---|---|
| id | `-1554` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `recipes` | массив модулей: длина int16, у каждого int16 id + поля | vector.<assemblyrecipekeymodule> |  | элементы — [AssemblyRecipeKeyModule](modules.md#assemblyrecipekeymodule) или наследники |

<a id="assemblyrecipestatusupdatecommand"></a>
### AssemblyRecipeStatusUpdateCommand

| | |
|---|---|
| id | `-31202` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | `World`, `WorldSnapshot` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `status` | модуль: int16 id + поля (0 — null) | assemblyrecipestatusmodule |  | [AssemblyRecipeStatusModule](modules.md#assemblyrecipestatusmodule) |
| 2 | `lootId` | строка: u16 длина + UTF-8 | string |  |  |
| 3 | `targetItemId` | float64 BE (8 байт) | number |  |  |

<a id="assetcreatecommand"></a>
### AssetCreateCommand

| | |
|---|---|
| id | `23711` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 543 |
| в коде бота | `MirrorCapture`, `World`, `WorldFeed` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `posY` | int32 BE (4 байта) | int | rotl 21 |  |
| 2 | `clanRelation` | модуль: int16 id + поля (0 — null) | clanrelationmodule |  | [ClanRelationModule](modules.md#clanrelationmodule) |
| 3 | `factionId` | int32 BE (4 байта) | int | rotl 1 |  |
| 4 | `designId` | int32 BE (4 байта) | int | rotl 27 |  |
| 5 | `clanId` | int32 BE (4 байта) | int | rotl 2 |  |
| 6 | `expansionStage` | int32 BE (4 байта) | int | rotl 17 |  |
| 7 | `assetId` | int32 BE (4 байта) | int | rotl 1 |  |
| 8 | `clanTag` | строка: u16 длина + UTF-8 | string |  |  |
| 9 | `showBubble` | bool (1 байт: 0/1) | boolean |  |  |
| 10 | `modifier` | массив модулей: длина u8, у каждого int16 id + поля | vector.<visualmodifiercommand> |  | элементы — [VisualModifierCommand](commands.md#visualmodifiercommand) или наследники |
| 11 | `posX` | int32 BE (4 байта) | int | rotl 17 |  |
| 12 | `detectedByWarnRadar` | bool (1 байт: 0/1) | boolean |  |  |
| 13 | `userName` | строка: u16 длина + UTF-8 | string |  |  |
| 14 | `invisible` | bool (1 байт: 0/1) | boolean |  |  |
| 15 | `type` | модуль: int16 id + поля (0 — null) | assettypemodule |  | [AssetTypeModule](modules.md#assettypemodule) |
| 16 | `visibleOnWarnRadar` | bool (1 байт: 0/1) | boolean |  |  |

<a id="assetinfocommand"></a>
### AssetInfoCommand

| | |
|---|---|
| id | `80` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 4 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `assetId` | int32 BE (4 байта) | int | rotl 28 |  |
| 2 | `type` | модуль: int16 id + поля (0 — null) | assettypemodule |  | [AssetTypeModule](modules.md#assettypemodule) |
| 3 | `designId` | int32 BE (4 байта) | int | rotl 23 |  |
| 4 | `expansionStage` | int32 BE (4 байта) | int | rotl 2 |  |
| 5 | `hitpoints` | float64 BE (8 байт) | number |  |  |
| 6 | `maxHitpoints` | float64 BE (8 байт) | number |  |  |
| 7 | `shielded` | bool (1 байт: 0/1) | boolean |  |  |
| 8 | `shieldEnergy` | int32 BE (4 байта) | int | rotl 21 |  |
| 9 | `maxShieldEnergy` | int32 BE (4 байта) | int | rotl 20 |  |

<a id="assetremovecommand"></a>
### AssetRemoveCommand

| | |
|---|---|
| id | `3245` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 102 |
| в коде бота | `MirrorCapture`, `World` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `assetType` | модуль: int16 id + поля (0 — null) | assettypemodule |  | [AssetTypeModule](modules.md#assettypemodule) |
| 2 | `uid` | int32 BE (4 байта) | int | rotl 16 |  |

<a id="asteroidprogresscommand"></a>
### AsteroidProgressCommand

| | |
|---|---|
| id | `6002` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [BattleStationBuildingUiInitializationCommand](commands.md#battlestationbuildinguiinitializationcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `battleStationId` | int32 BE (4 байта) | int | rotl 26 |  |
| 2 | `ownProgress` | float32 BE (4 байта) | number |  |  |
| 3 | `bestProgress` | float32 BE (4 байта) | number |  |  |
| 4 | `ownClanName` | строка: u16 длина + UTF-8 | string |  |  |
| 5 | `bestProgressClanName` | строка: u16 длина + UTF-8 | string |  |  |
| 6 | `state` | модуль: int16 id + поля (0 — null) | equippedmodulesmodule |  | [EquippedModulesModule](modules.md#equippedmodulesmodule) |
| 7 | `buildButtonActive` | bool (1 байт: 0/1) | boolean |  |  |

<a id="attackabortlasercommand"></a>
### AttackAbortLaserCommand

| | |
|---|---|
| id | `22713` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 5714 |
| в коде бота | `MirrorCapture`, `Targets`, `World` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `uid` | int32 BE (4 байта) | int | rotl 2 |  |

<a id="attackhitassetcommand"></a>
### AttackHitAssetCommand

| | |
|---|---|
| id | `5` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | `MirrorCapture` |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `assetId` | int32 BE (4 байта) | int | rotl 3 |  |
| 2 | `hitpointsMax` | float64 BE (8 байт) | number |  |  |
| 3 | `hitpointsNow` | float64 BE (8 байт) | number |  |  |

<a id="attackhitcommand"></a>
### AttackHitCommand

| | |
|---|---|
| id | `28` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 2397 |
| в коде бота | `GameConnection`, `MirrorCapture`, `PacketWindow`, `World`, `WorldSnapshot` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `attackType` | модуль: int16 id + поля (0 — null) | attacktypemodule |  | [AttackTypeModule](modules.md#attacktypemodule) |
| 2 | `attackerId` | int32 BE (4 байта) | int | rotl 25 |  |
| 3 | `victimId` | int32 BE (4 байта) | int | rotl 3 |  |
| 4 | `victimHitpoints` | float64 BE (8 байт) | number |  |  |
| 5 | `victimShield` | int32 BE (4 байта) | int | rotl 19 |  |
| 6 | `victimNanoHull` | int32 BE (4 байта) | int | rotl 8 |  |
| 7 | `damage` | int32 BE (4 байта) | int | rotl 8 |  |
| 8 | `skilled` | bool (1 байт: 0/1) | boolean |  |  |
| 9 | `strike` | bool (1 байт: 0/1) | boolean |  |  |
| 10 | `cannonType` | int16 BE (2 байта) | short |  |  |

<a id="attackhitnolockcommand"></a>
### AttackHitNoLockCommand

| | |
|---|---|
| id | `8806` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | `MirrorCapture`, `World` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `damage` | int32 BE (4 байта) | int | rotl 26 |  |
| 2 | `victimHitpoints` | float64 BE (8 байт) | number |  |  |
| 3 | `attackerId` | int32 BE (4 байта) | int | rotl 21 |  |
| 4 | `skilled` | bool (1 байт: 0/1) | boolean |  |  |
| 5 | `victimNanoHull` | int32 BE (4 байта) | int | rotl 28 |  |
| 6 | `victimMaxHitpoints` | float64 BE (8 байт) | number |  |  |
| 7 | `victimShield` | int32 BE (4 байта) | int | rotl 26 |  |
| 8 | `victimMaxShield` | int32 BE (4 байта) | int | rotl 4 |  |
| 9 | `victimMaxNanohull` | int32 BE (4 байта) | int | rotl 14 |  |
| 10 | `strike` | bool (1 байт: 0/1) | boolean |  |  |
| 11 | `victimId` | int32 BE (4 байта) | int | rotl 13 |  |
| 12 | `attackType` | модуль: int16 id + поля (0 — null) | attacktypemodule |  | [AttackTypeModule](modules.md#attacktypemodule) |

<a id="attacklaserruncommand"></a>
### AttackLaserRunCommand

| | |
|---|---|
| id | `3` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 8404 |
| в коде бота | `GameConnection`, `MirrorCapture`, `PacketWindow`, `Targets`, `World`, `WorldSnapshot` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `attackerId` | int32 BE (4 байта) | int | rotl 2 |  |
| 2 | `targetId` | int32 BE (4 байта) | int | rotl 31 |  |
| 3 | `laserColor` | int32 BE (4 байта) | int | rotl 16 |  |
| 4 | `isDiminishedBySkillShield` | bool (1 байт: 0/1) | boolean |  |  |
| 5 | `skilledLaser` | bool (1 байт: 0/1) | boolean |  |  |
| 6 | `visualType` | int32 BE (4 байта) | int | rotl 23 |  |

<a id="attackmissedcommand"></a>
### AttackMissedCommand

| | |
|---|---|
| id | `163` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 59 |
| в коде бота | `MirrorCapture`, `PacketWindow` |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `attackType` | модуль: int16 id + поля (0 — null) | attacktypemodule |  | [AttackTypeModule](modules.md#attacktypemodule) |
| 2 | `targetUserId` | int32 BE (4 байта) | int | rotl 2 |  |
| 3 | `skillColorId` | int32 BE (4 байта) | int | rotl 9 |  |

<a id="attackrangeexceededcommand"></a>
### AttackRangeExceededCommand

| | |
|---|---|
| id | `-11970` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 31 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `maxRange` | int32 BE (4 байта) | int | rotl 17 |  |
| 2 | `uid` | int32 BE (4 байта) | int | rotl 24 |  |
| 3 | `type` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `ATTACKTYPE_LASER` | int | `0` |
| `ATTACKTYPE_ROCKET` | int | `1` |
| `ATTACKTYPE_HELLSTORM` | int | `2` |
| `ATTACKTYPE_MISC` | int | `3` |
| `ATTACKTYPE_CANNON` | int | `4` |
| `ATTACKTYPE__MAX` | int | `5` |

<a id="attackrocketcommand"></a>
### AttackRocketCommand

| | |
|---|---|
| id | `6` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | `MirrorCapture` |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `attackerId` | int32 BE (4 байта) | int | rotl 16 |  |
| 2 | `targetId` | int32 BE (4 байта) | int | rotl 11 |  |
| 3 | `rocketType` | int32 BE (4 байта) | int | rotl 3 |  |
| 4 | `smokeId` | int32 BE (4 байта) | int | rotl 3 |  |
| 5 | `hit` | bool (1 байт: 0/1) | boolean |  |  |
| 6 | `isHeatSeeking` | bool (1 байт: 0/1) | boolean |  |  |

<a id="attributeboosterupdatecommand"></a>
### AttributeBoosterUpdateCommand

| | |
|---|---|
| id | `101` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 72 |
| в коде бота | `World`, `WorldSnapshot` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `boostedAttributes` | массив модулей: длина u8, у каждого int16 id + поля | vector.<boosterupdatemodule> |  | элементы — [BoosterUpdateModule](modules.md#boosterupdatemodule) или наследники |
| 2 | `boostedDetailsUpdate` | массив модулей: длина u8, у каждого int16 id + поля | vector.<boosterdetailmodule> |  | элементы — [BoosterDetailModule](modules.md#boosterdetailmodule) или наследники |
| 3 | `boostedDetailsRemove` | массив модулей: длина u8, у каждого int16 id + поля | vector.<boosterdetailmodule> |  | элементы — [BoosterDetailModule](modules.md#boosterdetailmodule) или наследники |

<a id="attributeconfigcountupdatecommand"></a>
### AttributeConfigCountUpdateCommand

| | |
|---|---|
| id | `98` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `configCount` | int32 BE (4 байта) | int | rotl 26 |  |

<a id="attributecreditsupdatecommand"></a>
### AttributeCreditsUpdateCommand

| | |
|---|---|
| id | `9` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | `World`, `WorldFeed` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `credits` | int32 BE (4 байта) | int | rotl 2 |  |
| 2 | `uridium` | int32 BE (4 байта) | int | rotl 13 |  |
| 3 | `jackpot` | float32 BE (4 байта) | number |  |  |

<a id="attributehitpointupdatecommand"></a>
### AttributeHitpointUpdateCommand

| | |
|---|---|
| id | `8` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | `MirrorCapture`, `PacketWindow`, `World` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `hitpointsNow` | int32 BE (4 байта) | int | rotl 25 |  |
| 2 | `hitpointsMax` | int32 BE (4 байта) | int | rotl 22 |  |

<a id="attributelevelupupdatecommand"></a>
### AttributeLevelUpUpdateCommand

| | |
|---|---|
| id | `95` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | `World` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `level` | int32 BE (4 байта) | int | rotl 27 |  |
| 2 | `epToNextLevel` | int32 BE (4 байта) | int | rotl 3 |  |

<a id="attributeorecountupdatecommand"></a>
### AttributeOreCountUpdateCommand

| | |
|---|---|
| id | `106` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 306 |
| в коде бота | `MirrorCapture`, `World`, `WorldSnapshot` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `oreCountList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<orecountmodule> |  | элементы — [OreCountModule](modules.md#orecountmodule) или наследники |

<a id="attributeshieldupdatecommand"></a>
### AttributeShieldUpdateCommand

| | |
|---|---|
| id | `248` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 745 |
| в коде бота | `MirrorCapture`, `PacketWindow`, `World` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `shieldNow` | int32 BE (4 байта) | int | rotl 16 |  |
| 2 | `shieldMax` | int32 BE (4 байта) | int | rotl 12 |  |

<a id="attributeshipspeedupdatecommand"></a>
### AttributeShipSpeedUpdateCommand

| | |
|---|---|
| id | `96` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 121 |
| в коде бота | `World` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `newSpeed` | int32 BE (4 байта) | int | rotl 20 |  |
| 2 | `displaySpeed` | int32 BE (4 байта) | int | rotl 31 |  |

<a id="attributeskillrepairupdatecommand"></a>
### AttributeSkillRepairUpdateCommand

| | |
|---|---|
| id | `102` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `repairSkillMaxed` | bool (1 байт: 0/1) | boolean |  |  |

<a id="attributeskillshieldupdatecommand"></a>
### AttributeSkillShieldUpdateCommand

| | |
|---|---|
| id | `103` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 745 |
| в коде бота | `MirrorCapture` |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `shieldSkillId` | int32 BE (4 байта) | int | rotl 26 |  |
| 2 | `minSkinShieldTwinkle` | int32 BE (4 байта) | int | rotl 13 |  |
| 3 | `maxSkinShieldTwinkle` | int32 BE (4 байта) | int | rotl 2 |  |

<a id="attributespaceupdatecommand"></a>
### AttributeSpaceUpdateCommand

| | |
|---|---|
| id | `97` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `spaceType` | int16 BE (2 байта) | short |  |  |
| 2 | `spaceLeft` | int32 BE (4 байта) | int | rotl 20 |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `SPACETYPE_CARGO` | int | `0` |
| `SPACETYPE_BATTERIES` | int | `1` |
| `SPACETYPE_ROCKETS` | int | `2` |
| `SPACETYPE__MAX` | int | `3` |

<a id="auctionbidcommand"></a>
### AuctionBidCommand

| | |
|---|---|
| id | `16795` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `success` | bool (1 байт: 0/1) | boolean |  |  |
| 2 | `stack` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |
| 3 | `myBid` | модуль: int16 id + поля (0 — null) | auctiondatacommand |  | [AuctionDataCommand](commands.md#auctiondatacommand) |
| 4 | `curBid` | модуль: int16 id + поля (0 — null) | auctiondatacommand |  | [AuctionDataCommand](commands.md#auctiondatacommand) |

<a id="auctiondatacommand"></a>
### AuctionDataCommand

| | |
|---|---|
| id | `26660` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [AuctionBidCommand](commands.md#auctionbidcommand), [AuctionListCommand](commands.md#auctionlistcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `group` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `price` | float64 BE (8 байт) | number |  |  |
| 3 | `id` | строка: u16 длина + UTF-8 | string |  |  |
| 4 | `highestBidderName` | строка: u16 длина + UTF-8 | string |  |  |
| 5 | `amount` | int32 BE (4 байта) | int | rotl 2 |  |
| 6 | `instantBuy` | bool (1 байт: 0/1) | boolean |  |  |
| 7 | `highestBidderId` | int32 BE (4 байта) | int | rotl 29 |  |
| 8 | `myBid` | float64 BE (8 байт) | number |  |  |
| 9 | `type` | строка: u16 длина + UTF-8 | string |  |  |
| 10 | `highestBid` | float64 BE (8 байт) | number |  |  |

<a id="auctionhistorycommand"></a>
### AuctionHistoryCommand

| | |
|---|---|
| id | `12356` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [AuctionListCommand](commands.md#auctionlistcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `currendBid` | float64 BE (8 байт) | number |  |  |
| 2 | `winnerName` | строка: u16 длина + UTF-8 | string |  |  |
| 3 | `lootId` | строка: u16 длина + UTF-8 | string |  |  |
| 4 | `auctionStartTime` | строка: u16 длина + UTF-8 | string |  |  |
| 5 | `group` | строка: u16 длина + UTF-8 | string |  |  |
| 6 | `type` | строка: u16 длина + UTF-8 | string |  |  |
| 7 | `winnerId` | int32 BE (4 байта) | int | rotl 13 |  |

<a id="auctionlistcommand"></a>
### AuctionListCommand

| | |
|---|---|
| id | `-27668` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `myBidList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<auctiondatacommand> |  | элементы — [AuctionDataCommand](commands.md#auctiondatacommand) или наследники |
| 2 | `auctionList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<auctiondatacommand> |  | элементы — [AuctionDataCommand](commands.md#auctiondatacommand) или наследники |
| 3 | `daySubSec` | int32 BE (4 байта) | int | rotl 4 |  |
| 4 | `historyList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<auctionhistorycommand> |  | элементы — [AuctionHistoryCommand](commands.md#auctionhistorycommand) или наследники |
| 5 | `hourSubSec` | int32 BE (4 байта) | int | rotl 29 |  |
| 6 | `weekSubSec` | int32 BE (4 байта) | int | rotl 20 |  |

<a id="auctionquickbuycommand"></a>
### AuctionQuickBuyCommand

| | |
|---|---|
| id | `10002` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `success` | bool (1 байт: 0/1) | boolean |  |  |
| 2 | `stack` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |

<a id="auctiontestcommand"></a>
### AuctionTestCommand

| | |
|---|---|
| id | `28227` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `args` | массив: длина u8, элементы строка: u16 длина + UTF-8 | vector.<string> |  |  |

<a id="autopilotinfocommand"></a>
### AutopilotInfoCommand

| | |
|---|---|
| id | `-22267` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `result` | bool (1 байт: 0/1) | boolean |  |  |
| 2 | `remainingSeconds` | float64 BE (8 байт) | number |  |  |
| 3 | `laserRange` | int32 BE (4 байта) | int | rotl 18 |  |
| 4 | `autopilotInfos` | строка: u16 длина + UTF-8 | string |  |  |

<a id="autopilotinfosavecommand"></a>
### AutopilotInfoSaveCommand

| | |
|---|---|
| id | `-4472` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `result` | bool (1 байт: 0/1) | boolean |  |  |

<a id="availablemodulescommand"></a>
### AvailableModulesCommand

| | |
|---|---|
| id | `6001` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [BattleStationBuildingUiInitializationCommand](commands.md#battlestationbuildinguiinitializationcommand), [BattleStationManagementUiInitializationCommand](commands.md#battlestationmanagementuiinitializationcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `modules` | массив модулей: длина int16, у каждого int16 id + поля | vector.<stationmodulemodule> |  | элементы — [StationModuleModule](modules.md#stationmodulemodule) или наследники |

<a id="balanceinfocommand"></a>
### BalanceInfoCommand

| | |
|---|---|
| id | `30899` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [BalanceInfoListCommand](commands.md#balanceinfolistcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `userId` | int32 BE (4 байта) | int | rotl 16 |  |
| 2 | `infoText` | int32 BE (4 байта) | int | rotl 25 |  |
| 3 | `description` | строка: u16 длина + UTF-8 | string |  |  |
| 4 | `insertDate` | строка: u16 длина + UTF-8 | string |  |  |
| 5 | `amountType` | строка: u16 длина + UTF-8 | string |  |  |
| 6 | `internalInfo` | строка: u16 длина + UTF-8 | string |  |  |
| 7 | `amount` | float64 BE (8 байт) | number |  |  |

<a id="balanceinfolistcommand"></a>
### BalanceInfoListCommand

| | |
|---|---|
| id | `-31083` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `list` | массив модулей: длина u8, у каждого int16 id + поля | vector.<balanceinfocommand> |  | элементы — [BalanceInfoCommand](commands.md#balanceinfocommand) или наследники |
| 2 | `page` | int32 BE (4 байта) | int | rotl 24 |  |
| 3 | `pageCount` | int32 BE (4 байта) | int | rotl 12 |  |

<a id="basestackcommand"></a>
### BaseStackCommand

| | |
|---|---|
| id | `-16884` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [ApplyAcceptCommand](commands.md#applyacceptcommand), [ApplyClanCommand](commands.md#applyclancommand), [ApplyDeclineCommand](commands.md#applydeclinecommand), [ArgStackCommand](commands.md#argstackcommand), [AuctionBidCommand](commands.md#auctionbidcommand), [AuctionQuickBuyCommand](commands.md#auctionquickbuycommand), [BlackListAddCommand](commands.md#blacklistaddcommand), [BlackListDeleteCommand](commands.md#blacklistdeletecommand), [CaptainDismissBackCommand](commands.md#captaindismissbackcommand), [CaptainUpdateActiveBackCommand](commands.md#captainupdateactivebackcommand), [CaptainUpgradPerkBackCommand](commands.md#captainupgradperkbackcommand), [ChangeClanDescriptionCommand](commands.md#changeclandescriptioncommand), [ChangeClanFirmaCommand](commands.md#changeclanfirmacommand), [ChangeClanLeaderCommand](commands.md#changeclanleadercommand), [ChangeClanTaxCommand](commands.md#changeclantaxcommand), [ClanAddNewsCommand](commands.md#clanaddnewscommand), [ClanDeleteAllMessageCommand](commands.md#clandeleteallmessagecommand), [ClanDeleteDiploCommand](commands.md#clandeletediplocommand), [ClanDeleteMessageCommand](commands.md#clandeletemessagecommand), [ClanDeleteOpenDiploCommand](commands.md#clandeleteopendiplocommand), [ClanDeleteRankCommand](commands.md#clandeleterankcommand), [ClanEditDiploOfferCommand](commands.md#claneditdiplooffercommand), [ClanNewDiplomacyCommand](commands.md#clannewdiplomacycommand), [ClanNewRankCommand](commands.md#clannewrankcommand), [ClanReportAdminCommand](commands.md#clanreportadmincommand) … и ещё 47 |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `stringBasekey` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `enumBaseKey` | int16 BE (2 байта) | short |  |  |
| 3 | `type` | int32 BE (4 байта) | int | rotl 7 |  |
| 4 | `argsList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<argstackcommand> |  | элементы — [ArgStackCommand](commands.md#argstackcommand) или наследники |

Константы:

| имя | тип | значение |
|---|---|---|
| `BASEKEY_empty` | int | `0` |
| `BASEKEY_eqt_error_generic` | int | `1` |
| `BASEKEY_info_text_switch_hangar_station_only` | int | `2` |
| `BASEKEY_hangar_switchship_cooldown` | int | `3` |
| `BASEKEY_info_text_switch_active_hangar_success` | int | `4` |
| `BASEKEY_eqt_error_playerMayNotEquipWithoutHangarFacility` | int | `5` |
| `BASEKEY_banking_error_no_Uridium` | int | `6` |
| `BASEKEY_error_pet_name_length` | int | `7` |
| `BASEKEY_error_pet_name_char` | int | `8` |
| `BASEKEY_items_hangarSlot_max_favs` | int | `9` |
| `BASEKEY_err_no_pearls` | int | `10` |
| `BASEKEY_err_no_gold` | int | `11` |
| `BASEKEY_error_unknown` | int | `12` |
| `BASEKEY_err_support` | int | `13` |
| `BASEKEY_err_eventitem_not_available` | int | `14` |
| `BASEKEY_items_booster_bought` | int | `15` |
| `BASEKEY_items_drone_formation_already_in_use` | int | `16` |
| `BASEKEY_label_empty_pet_tab` | int | `17` |
| `BASEKEY_pet_gear_shop_level_limit` | int | `18` |
| `BASEKEY_pet_gear_requirement` | int | `19` |
| `BASEKEY_err_no_ship` | int | `20` |
| `BASEKEY_items_error_ship_owned` | int | `21` |
| `BASEKEY_skylab_message_transport_isNotActive` | int | `22` |
| `BASEKEY_items_shop_buy_error_unique` | int | `23` |
| `BASEKEY_buy_pet_invalidFuelAmount` | int | `24` |
| `BASEKEY_Internal_error` | int | `25` |
| `BASEKEY_hangar_overview_no_pet` | int | `26` |
| `BASEKEY_shop_item_not_found` | int | `27` |
| `BASEKEY_items_shop_buy_error_infected` | int | `28` |
| `BASEKEY_captain_popup_nova_roster_full` | int | `29` |
| `BASEKEY_skylab_message_upgrade_maximumLevel` | int | `30` |
| `BASEKEY_skylab_message_upgrade_basemoduleLevel` | int | `31` |
| `BASEKEY_skylab_message_upgrade_credits` | int | `32` |
| `BASEKEY_skylab_message_upgrade_prometium` | int | `33` |
| `BASEKEY_skylab_message_upgrade_endurium` | int | `34` |
| `BASEKEY_skylab_message_upgrade_terbium` | int | `35` |
| `BASEKEY_skylab_history_module_activate_notBuiltYet` | int | `36` |
| `BASEKEY_skylab_history_module_deactivated` | int | `37` |
| `BASEKEY_skylab_history_module_activated` | int | `38` |
| `BASEKEY_skylab_history_module_activate_lowpower` | int | `39` |
| `BASEKEY_skylab_message_upgrade_success` | int | `40` |
| `BASEKEY_skylab_history_module_upgrade_lowpower` | int | `41` |
| `BASEKEY_skylab_message_upgrade_inProgress` | int | `42` |
| `BASEKEY_skylab_history_upgrade_canceled` | int | `43` |
| `BASEKEY_skylab_message_upgrade_uridium` | int | `44` |
| `BASEKEY_skylab_history_upgrade_instant` | int | `45` |
| `BASEKEY_skylab_history_upgrade_finished` | int | `46` |
| `BASEKEY_skylab_message_transport_notEnoughUridium` | int | `47` |
| `BASEKEY_skylab_message_transport_alreadyActive` | int | `48` |
| `BASEKEY_skylab_message_transport_requestedOreAmountIsZero` | int | `49` |
| `BASEKEY_skylab_message_transport_notEnoughSpaceInShipStorage` | int | `50` |
| `BASEKEY_skylab_message_transport_isEmpty` | int | `51` |
| `BASEKEY_skylab_history_transfer_ship_started` | int | `52` |
| `BASEKEY_skylab_history_transfer_ship_finished` | int | `53` |
| `BASEKEY_messaging_errorLayer_restrictionUnknownUser_text` | int | `54` |
| `BASEKEY_messaging_errorLayer_spam_title` | int | `55` |
| `BASEKEY_messaging_errorLayer_spam_text` | int | `56` |
| `BASEKEY_messaging_errorLayer_noRecipient_title` | int | `57` |
| `BASEKEY_messaging_errorLayer_noRecipient_text` | int | `58` |
| `BASEKEY_messaging_errorLayer_tooManyRecipients_title` | int | `59` |
| `BASEKEY_messaging_errorLayer_tooManyRecipients_text` | int | `60` |
| `BASEKEY_messaging_captcha_msg_info` | int | `61` |
| `BASEKEY_messaging_errorLayer_blacklisted_title` | int | `62` |
| `BASEKEY_messaging_errorLayer_blacklisted_text` | int | `63` |
| `BASEKEY_messaging_errorLayer_blocked_title` | int | `64` |
| `BASEKEY_messaging_errorLayer_blocked_text` | int | `65` |
| `BASEKEY_messaging_successLayer_messageSent_title` | int | `66` |
| `BASEKEY_messaging_successLayer_messageSent_text` | int | `67` |
| `BASEKEY_messaging_errorLayer_system_title` | int | `68` |
| `BASEKEY_messaging_errorLayer_system_text` | int | `69` |
| `BASEKEY_messaging_errorLayer_notesLimitReached_title` | int | `70` |
| `BASEKEY_messaging_errorLayer_notesLimitReached_text` | int | `71` |
| `BASEKEY_messaging_successLayer_messageSavedAsNote_title` | int | `72` |
| `BASEKEY_messaging_successLayer_messageSavedAsNote_text` | int | `73` |
| `BASEKEY_messaging_errorLayer_subjectTooShort_title` | int | `74` |
| `BASEKEY_messaging_errorLayer_subjectTooShort_text` | int | `75` |
| `BASEKEY_messaging_errorLayer_subjectTooLong_title` | int | `76` |
| `BASEKEY_messaging_errorLayer_subjectTooLong_text` | int | `77` |
| `BASEKEY_messaging_errorLayer_bodyTooShort_title` | int | `78` |
| `BASEKEY_messaging_errorLayer_bodyTooShort_text` | int | `79` |
| `BASEKEY_messaging_errorLayer_bodyTooLong_title` | int | `80` |
| `BASEKEY_messaging_errorLayer_bodyTooLong_text` | int | `81` |
| `BASEKEY_auction_error_generic` | int | `82` |
| `BASEKEY_drone_have_max` | int | `83` |
| `BASEKEY_items_shop_error_ship_contains_ship` | int | `84` |
| `BASEKEY_items_design_already_in_use` | int | `85` |
| `BASEKEY_auction_buy_instant_invalid` | int | `86` |
| `BASEKEY_too_fast` | int | `87` |
| `BASEKEY_not_enough_uridium` | int | `88` |
| `BASEKEY_auction_bid_toofast` | int | `89` |
| `BASEKEY_auction_buy_toofast` | int | `90` |
| `BASEKEY_auction_bid_max` | int | `91` |
| `BASEKEY_captcha` | int | `92` |
| `BASEKEY_auction_bid_credits_to_little` | int | `93` |
| `BASEKEY_auction_bid_minBid_not_reached` | int | `94` |
| `BASEKEY_auction_bid_saved` | int | `95` |
| `BASEKEY_err_user_in_clan` | int | `96` |
| `BASEKEY_clan_errmsg_required` | int | `97` |
| `BASEKEY_clan_errmsg_to_long` | int | `98` |
| `BASEKEY_clan_errmsg_desc_to_long` | int | `99` |
| `BASEKEY_clan_errmsg_clanname_exists` | int | `100` |
| `BASEKEY_clan_name_not_allowed` | int | `101` |
| `BASEKEY_clan_errmsg_clantag_exists` | int | `102` |
| `BASEKEY_clan_errmsg_clantag_not_allowed` | int | `103` |
| `BASEKEY_clan_user_2dayblock` | int | `104` |
| `BASEKEY_clan_errmsg_user_not_enough_money` | int | `105` |
| `BASEKEY_not_enough_credits` | int | `106` |
| `BASEKEY_err_select_clan` | int | `107` |
| `BASEKEY_err_clan_apply` | int | `108` |
| `BASEKEY_err_clan_apply_send` | int | `109` |
| `BASEKEY_err_clan_exist` | int | `110` |
| `BASEKEY_err_clan_noRights` | int | `111` |
| `BASEKEY_err_clan_full` | int | `112` |
| `BASEKEY_clan_not_your_clan` | int | `113` |
| `BASEKEY_clan_user_in_clan` | int | `114` |
| `BASEKEY_err_clan_decline` | int | `115` |
| `BASEKEY_err_clan_no_access` | int | `116` |
| `BASEKEY_clan_remove_member` | int | `117` |
| `BASEKEY_clan_errmsg_leave_at_station` | int | `118` |
| `BASEKEY_clan_changed_tax` | int | `119` |
| `BASEKEY_clan_err_wrong_value` | int | `120` |
| `BASEKEY_err_clan_user_not_in_clan` | int | `121` |
| `BASEKEY_err_clan_no_money` | int | `122` |
| `BASEKEY_clan_message_error_payout_userMax_reached` | int | `123` |
| `BASEKEY_success_clan_payout` | int | `124` |
| `BASEKEY_clan_msg_send` | int | `125` |
| `BASEKEY_clan_msg_delete` | int | `126` |
| `BASEKEY_clan_msg_all_delete` | int | `127` |
| `BASEKEY_success_clan_change_descr` | int | `128` |
| `BASEKEY_err_no_clanname` | int | `129` |
| `BASEKEY_err_clantag_exist` | int | `130` |
| `BASEKEY_clan_tag_not_allowed` | int | `131` |
| `BASEKEY_err_clannameChange2Days` | int | `132` |
| `BASEKEY_err_clan_other_fractionID` | int | `133` |
| `BASEKEY_success_change_data` | int | `134` |
| `BASEKEY_err_clan_no_rank` | int | `135` |
| `BASEKEY_err_clan_no_change_rank` | int | `136` |
| `BASEKEY_success_clan_change_rank` | int | `137` |
| `BASEKEY_err_clan_emptyRankNotAllowed` | int | `138` |
| `BASEKEY_err_clan_maxRank` | int | `139` |
| `BASEKEY_err_clan_rankExist` | int | `140` |
| `BASEKEY_clan_new_rank_insert` | int | `141` |
| `BASEKEY_clan_delete_my_rank_success` | int | `142` |
| `BASEKEY_success_clan_edit_rank` | int | `143` |
| `BASEKEY_firmChange_notavailable` | int | `144` |
| `BASEKEY_err_clan_firmchange_closeQuest` | int | `145` |
| `BASEKEY_firmChange_done` | int | `146` |
| `BASEKEY_err_diplo_default` | int | `147` |
| `BASEKEY_clan_message_report_to_admin` | int | `148` |
| `BASEKEY_err_clan_you_are_leader` | int | `149` |
| `BASEKEY_success_clan_changeLeader` | int | `150` |
| `BASEKEY_err_clan_noClanID` | int | `151` |
| `BASEKEY_err_diplo_not_with_own_clan` | int | `152` |
| `BASEKEY_err_clan_diploRequest_exist` | int | `153` |
| `BASEKEY_err_diplo_war_is_running` | int | `154` |
| `BASEKEY_err_diplo_applyIsRunning` | int | `155` |
| `BASEKEY_err_diplo_isRunning` | int | `156` |
| `BASEKEY_clan_newDiploOffer` | int | `157` |
| `BASEKEY_err_clan_firmchange_notSpacestation_notMapX1` | int | `158` |
| `BASEKEY_success_war_is_closed` | int | `159` |
| `BASEKEY_diplo_new_allow` | int | `160` |
| `BASEKEY_diplo_new_deny` | int | `161` |
| `BASEKEY_diplo_request_delete` | int | `162` |
| `BASEKEY_diplo_end_success` | int | `163` |
| `BASEKEY_change_pilotname_error_signs_number` | int | `164` |
| `BASEKEY_change_pilotname_error_signs_illegal` | int | `165` |
| `BASEKEY_change_pilotname_error_user_blocked` | int | `166` |
| `BASEKEY_change_pilotname_error_inUse` | int | `167` |
| `BASEKEY_change_pilotname_success` | int | `168` |
| `BASEKEY_messaging_confirmLayer_blockAllInvites_title` | int | `169` |
| `BASEKEY_messaging_successLayer_blockAllInvites_text` | int | `170` |
| `BASEKEY_messaging_successLayer_unblockAllInvites_text` | int | `171` |
| `BASEKEY_eqt_error_playerMayNotEquip2` | int | `172` |
| `BASEKEY_special_generic_hint` | int | `173` |
| `BASEKEY_error_can_not_equip_to_slot` | int | `174` |
| `BASEKEY_captain_error_unhandled` | int | `175` |
| `BASEKEY_captain_error_not_near_spacestation` | int | `176` |
| `BASEKEY_captain_error_captain_no_energy` | int | `177` |
| `BASEKEY_captain_popup_dismiss_active_nova` | int | `178` |
| `BASEKEY_captain_hangar_error_perk_lvl_cap` | int | `179` |
| `BASEKEY_captain_hangar_error_not_enough_resources` | int | `180` |
| `BASEKEY_popup_save_success_title` | int | `181` |
| `BASEKEY_popup_save_success_description` | int | `182` |
| `BASEKEY_popup_load_success_title` | int | `183` |
| `BASEKEY_popup_load_success_description` | int | `184` |
| `BASEKEY_eqt_error_playerMayNotRepair` | int | `185` |
| `BASEKEY_err_changing_company_tips` | int | `186` |
| `BASEKEY_window_a_new_hope_answer_popup_full` | int | `187` |
| `BASEKEY_window_a_new_hope_answer_popup_unvalid` | int | `188` |
| `BASEKEY_dse_ticket_lack` | int | `189` |
| `BASEKEY_dse_ship_not_exist` | int | `190` |
| `BASEKEY_dse_ship_destroy` | int | `191` |
| `BASEKEY_dse_skip_unavailable` | int | `192` |
| `BASEKEY_dse_ship_num_fault` | int | `193` |
| `BASEKEY__MAX` | int | `194` |

<a id="battlepassinfocommand"></a>
### BattlePassInfoCommand

| | |
|---|---|
| id | `19941` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 8 |
| в коде бота | `QuestBook` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `filename` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `statusCommand` | модуль: int16 id + поля (0 — null) | battlepassupdatestatuscommand |  | [BattlePassUpdateStatusCommand](commands.md#battlepassupdatestatuscommand) |
| 3 | `battlePassQuestModuleList` | массив модулей: длина int16, у каждого int16 id + поля | vector.<battlepassquestmodule> |  | элементы — [BattlePassQuestModule](modules.md#battlepassquestmodule) или наследники |

<a id="battlepasskeyexchangeinfocommand"></a>
### BattlePassKeyExchangeInfoCommand

| | |
|---|---|
| id | `8758` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 8 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `exchangeType` | int16 BE (2 байта) | short |  |  |
| 2 | `rewardList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<battlepasskeyexchangerewardmodule> |  | элементы — [BattlePassKeyExchangeRewardModule](modules.md#battlepasskeyexchangerewardmodule) или наследники |
| 3 | `numOfKeys` | int32 BE (4 байта) | int | rotl 27 |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `EXCHANGETYPE_BattlePass` | int | `0` |
| `EXCHANGETYPE_ANewHope` | int | `1` |
| `EXCHANGETYPE_ReturnOfHero` | int | `2` |
| `EXCHANGETYPE__MAX` | int | `3` |

<a id="battlepasskeyexchangeupdatecommand"></a>
### BattlePassKeyExchangeUpdateCommand

| | |
|---|---|
| id | `21624` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 584 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `lootId` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `numOfKeys` | int32 BE (4 байта) | int | rotl 10 |  |
| 3 | `claimCount` | int32 BE (4 байта) | int | rotl 21 |  |
| 4 | `exchangeReward` | строка: u16 длина + UTF-8 | string |  |  |
| 5 | `spcId` | int32 BE (4 байта) | int | rotl 1 |  |

<a id="battlepassupdatestatuscommand"></a>
### BattlePassUpdateStatusCommand

| | |
|---|---|
| id | `-24259` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [BattlePassInfoCommand](commands.md#battlepassinfocommand) |
| в записях сессий | не встречался |
| в коде бота | `QuestBook` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `purchased` | bool (1 байт: 0/1) | boolean |  |  |
| 2 | `questsToCollectReward` | массив: длина int16, элементы int32 BE (4 байта) | vector.<int> | rotl 18 |  |

<a id="battlestationbuildingstatecommand"></a>
### BattleStationBuildingStateCommand

| | |
|---|---|
| id | `6003` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `mapAssetId` | int32 BE (4 байта) | int | rotl 9 |  |
| 2 | `battleStationId` | int32 BE (4 байта) | int | rotl 22 |  |
| 3 | `battleStationName` | строка: u16 длина + UTF-8 | string |  |  |
| 4 | `secondsLeft` | int32 BE (4 байта) | int | rotl 16 |  |
| 5 | `totalSeconds` | int32 BE (4 байта) | int | rotl 10 |  |
| 6 | `ownerClan` | строка: u16 длина + UTF-8 | string |  |  |
| 7 | `affiliatedFaction` | модуль: int16 id + поля (0 — null) | factionmodule |  | [FactionModule](modules.md#factionmodule) |

<a id="battlestationbuildinguiinitializationcommand"></a>
### BattleStationBuildingUiInitializationCommand

| | |
|---|---|
| id | `6016` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `mapAssetId` | int32 BE (4 байта) | int | rotl 28 |  |
| 2 | `battleStationId` | int32 BE (4 байта) | int | rotl 18 |  |
| 3 | `battleStationName` | строка: u16 длина + UTF-8 | string |  |  |
| 4 | `progress` | модуль: int16 id + поля (0 — null) | asteroidprogresscommand |  | [AsteroidProgressCommand](commands.md#asteroidprogresscommand) |
| 5 | `availableModules` | модуль: int16 id + поля (0 — null) | availablemodulescommand |  | [AvailableModulesCommand](commands.md#availablemodulescommand) |
| 6 | `buildTimeInMinutesMin` | int32 BE (4 байта) | int | rotl 1 |  |
| 7 | `buildTimeInMinutesMax` | int32 BE (4 байта) | int | rotl 5 |  |
| 8 | `buildTimeInMinutesIncrement` | int32 BE (4 байта) | int | rotl 10 |  |

<a id="battlestationerrorcommand"></a>
### BattleStationErrorCommand

| | |
|---|---|
| id | `6012` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `type` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `ERRORTYPE_UNSPECIFIED` | int | `0` |
| `ERRORTYPE_NO_CLAN` | int | `1` |
| `ERRORTYPE_STATION_ALREADY_BUILDING` | int | `2` |
| `ERRORTYPE_ITEM_HITPOINTS_ZERO` | int | `3` |
| `ERRORTYPE_ITEM_ALREADY_EQUIPPED_IN_ANOTHER_ASTEROID` | int | `4` |
| `ERRORTYPE_CONCURRENT_EQUIP` | int | `5` |
| `ERRORTYPE_REPLACE_RIGHT_MISSING` | int | `6` |
| `ERRORTYPE_ITEM_NOT_OWNED` | int | `7` |
| `ERRORTYPE_OUT_OF_RANGE` | int | `8` |
| `ERRORTYPE_EQUIP_OF_SAME_PLAYER_RUNNING` | int | `9` |
| `ERRORTYPE_SATELLITE_ONLY` | int | `10` |
| `ERRORTYPE_HUB_ONLY` | int | `11` |
| `ERRORTYPE_ITEM_NOT_IN_STATION` | int | `12` |
| `ERRORTYPE_MAX_NUMBER_OF_MODULE_TYPE_EXCEEDED` | int | `13` |
| `ERRORTYPE_DEFLECTOR_NO_RIGHTS` | int | `14` |
| `ERRORTYPE_DEFLECTOR_ALREADY_OFF` | int | `15` |
| `ERRORTYPE_REPAIR_NO_MODULE` | int | `16` |
| `ERRORTYPE_REPAIR_NO_MONEY` | int | `17` |
| `ERRORTYPE_REPAIR_ALREADY_RUNNING` | int | `18` |
| `ERRORTYPE_UPGRADE_RUNNING` | int | `19` |
| `ERRORTYPE__MAX` | int | `20` |

<a id="battlestationhistoryinfocommand"></a>
### BattleStationHistoryInfoCommand

| | |
|---|---|
| id | `-14608` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [BattleStationHistoryListCommand](commands.md#battlestationhistorylistcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `stationName` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `type` | строка: u16 длина + UTF-8 | string |  |  |
| 3 | `stationId` | int32 BE (4 байта) | int | rotl 7 |  |
| 4 | `mapName` | строка: u16 длина + UTF-8 | string |  |  |
| 5 | `buildSeconds` | int32 BE (4 байта) | int | rotl 13 |  |
| 6 | `values` | строка: u16 длина + UTF-8 | string |  |  |
| 7 | `userName` | строка: u16 длина + UTF-8 | string |  |  |
| 8 | `date` | строка: u16 длина + UTF-8 | string |  |  |
| 9 | `opponentClanName` | строка: u16 длина + UTF-8 | string |  |  |

<a id="battlestationhistorylistcommand"></a>
### BattleStationHistoryListCommand

| | |
|---|---|
| id | `-30550` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `total` | int32 BE (4 байта) | int | rotl 21 |  |
| 2 | `startIndex` | int32 BE (4 байта) | int | rotl 5 |  |
| 3 | `commandList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<battlestationhistoryinfocommand> |  | элементы — [BattleStationHistoryInfoCommand](commands.md#battlestationhistoryinfocommand) или наследники |

<a id="battlestationmanagementuiinitializationcommand"></a>
### BattleStationManagementUiInitializationCommand

| | |
|---|---|
| id | `6004` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `mapAssetId` | int32 BE (4 байта) | int | rotl 21 |  |
| 2 | `battleStationId` | int32 BE (4 байта) | int | rotl 2 |  |
| 3 | `battleStationName` | строка: u16 длина + UTF-8 | string |  |  |
| 4 | `clanName` | строка: u16 длина + UTF-8 | string |  |  |
| 5 | `faction` | модуль: int16 id + поля (0 — null) | factionmodule |  | [FactionModule](modules.md#factionmodule) |
| 6 | `state` | модуль: int16 id + поля (0 — null) | battlestationstatuscommand |  | [BattleStationStatusCommand](commands.md#battlestationstatuscommand) |
| 7 | `availableModules` | модуль: int16 id + поля (0 — null) | availablemodulescommand |  | [AvailableModulesCommand](commands.md#availablemodulescommand) |
| 8 | `deflectorShieldMinutesMin` | int32 BE (4 байта) | int | rotl 13 |  |
| 9 | `deflectorShieldMinutesMax` | int32 BE (4 байта) | int | rotl 8 |  |
| 10 | `deflectorShieldMinutesIncrement` | int32 BE (4 байта) | int | rotl 17 |  |
| 11 | `deflectorDeactivationPossible` | bool (1 байт: 0/1) | boolean |  |  |

<a id="battlestationnoclanuiinitializationcommand"></a>
### BattleStationNoClanUiInitializationCommand

| | |
|---|---|
| id | `6030` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `mapAssetId` | int32 BE (4 байта) | int | rotl 16 |  |

<a id="battlestationoverviewinfocommand"></a>
### BattleStationOverviewInfoCommand

| | |
|---|---|
| id | `-16549` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [ClanBattleStationInfoCommand](commands.md#clanbattlestationinfocommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `buildCompleted` | bool (1 байт: 0/1) | boolean |  |  |
| 2 | `damageBonus` | float32 BE (4 байта) | number |  |  |
| 3 | `deflectorDownTime` | int32 BE (4 байта) | int | rotl 22 |  |
| 4 | `stationName` | строка: u16 длина + UTF-8 | string |  |  |
| 5 | `stationId` | int32 BE (4 байта) | int | rotl 2 |  |
| 6 | `hasDeflectorModul` | bool (1 байт: 0/1) | boolean |  |  |
| 7 | `honourBonus` | float32 BE (4 байта) | number |  |  |
| 8 | `deflectorIsActive` | bool (1 байт: 0/1) | boolean |  |  |
| 9 | `timerCounter` | int32 BE (4 байта) | int | rotl 8 |  |
| 10 | `maxAmountOfModule` | int32 BE (4 байта) | int | rotl 10 |  |
| 11 | `allModuleCount` | int32 BE (4 байта) | int | rotl 6 |  |
| 12 | `defStatus` | bool (1 байт: 0/1) | boolean |  |  |
| 13 | `xpBonus` | float32 BE (4 байта) | number |  |  |
| 14 | `deflectorTime` | int32 BE (4 байта) | int | rotl 26 |  |
| 15 | `mapName` | строка: u16 длина + UTF-8 | string |  |  |

<a id="battlestationstatuscommand"></a>
### BattleStationStatusCommand

| | |
|---|---|
| id | `6005` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| встречается внутри | [BattleStationManagementUiInitializationCommand](commands.md#battlestationmanagementuiinitializationcommand) |
| в записях сессий | клиент→сервер 0, сервер→клиент 2 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `mapAssetId` | int32 BE (4 байта) | int | rotl 11 |  |
| 2 | `battleStationId` | int32 BE (4 байта) | int | rotl 1 |  |
| 3 | `battleStationName` | строка: u16 длина + UTF-8 | string |  |  |
| 4 | `deflectorShieldActive` | bool (1 байт: 0/1) | boolean |  |  |
| 5 | `deflectorShieldSeconds` | int32 BE (4 байта) | int | rotl 12 |  |
| 6 | `deflectorShieldSecondsMax` | int32 BE (4 байта) | int | rotl 11 |  |
| 7 | `attackRating` | int32 BE (4 байта) | int | rotl 25 |  |
| 8 | `defenceRating` | int32 BE (4 байта) | int | rotl 25 |  |
| 9 | `repairRating` | int32 BE (4 байта) | int | rotl 1 |  |
| 10 | `honorBoosterRating` | int32 BE (4 байта) | int | rotl 7 |  |
| 11 | `experienceBoosterRating` | int32 BE (4 байта) | int | rotl 16 |  |
| 12 | `damageBoosterRating` | int32 BE (4 байта) | int | rotl 29 |  |
| 13 | `deflectorShieldRate` | int32 BE (4 байта) | int | rotl 16 |  |
| 14 | `repairPrice` | int32 BE (4 байта) | int | rotl 8 |  |
| 15 | `equipment` | модуль: int16 id + поля (0 — null) | equippedmodulesmodule |  | [EquippedModulesModule](modules.md#equippedmodulesmodule) |
| 16 | `isOreTradeAvailable` | bool (1 байт: 0/1) | boolean |  |  |

<a id="beaconcommand"></a>
### BeaconCommand

| | |
|---|---|
| id | `21095` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 2561 |
| в коде бота | `MirrorCapture`, `MirrorServer`, `World`, `WorldSnapshot` (создаёт, разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `positionAheadY` | int32 BE (4 байта) | int | rotl 20 |  |
| 2 | `nearJumpGate` | bool (1 байт: 0/1) | boolean |  |  |
| 3 | `inRadiationZone` | bool (1 байт: 0/1) | boolean |  |  |
| 4 | `positionAheadX` | int32 BE (4 байта) | int | rotl 14 |  |
| 5 | `inStation` | bool (1 байт: 0/1) | boolean |  |  |
| 6 | `positionY` | int32 BE (4 байта) | int | rotl 21 |  |
| 7 | `positionX` | int32 BE (4 байта) | int | rotl 31 |  |
| 8 | `inPeaceArea` | bool (1 байт: 0/1) | boolean |  |  |
| 9 | `repairBotSkilled` | bool (1 байт: 0/1) | boolean |  |  |
| 10 | `isAlarmEffectActive` | bool (1 байт: 0/1) | boolean |  |  |
| 11 | `repairRobotLootId` | строка: u16 длина + UTF-8 | string |  |  |
| 12 | `repairRobotActive` | bool (1 байт: 0/1) | boolean |  |  |

<a id="birthday2025gaterewardcommand"></a>
### Birthday2025GateRewardCommand

| | |
|---|---|
| id | `19363` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [Birthday2025GateWindowCommand](commands.md#birthday2025gatewindowcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `lootShowCommandList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<eventlootshowcommand> |  | элементы — [EventLootShowCommand](commands.md#eventlootshowcommand) или наследники |
| 2 | `costAmount` | int32 BE (4 байта) | int | rotl 28 |  |
| 3 | `costLootId` | строка: u16 длина + UTF-8 | string |  |  |
| 4 | `level` | int32 BE (4 байта) | int | rotl 24 |  |
| 5 | `lootProbabilityModuleList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<lootprobabilitymodule> |  | элементы — [LootProbabilityModule](modules.md#lootprobabilitymodule) или наследники |

<a id="birthday2025gatewindowcommand"></a>
### Birthday2025GateWindowCommand

| | |
|---|---|
| id | `24366` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `curLootAmount` | int32 BE (4 байта) | int | rotl 27 |  |
| 2 | `commandList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<birthday2025gaterewardcommand> |  | элементы — [Birthday2025GateRewardCommand](commands.md#birthday2025gaterewardcommand) или наследники |
| 3 | `curLevel` | int32 BE (4 байта) | int | rotl 15 |  |

<a id="birthday2025pointrewardcommand"></a>
### Birthday2025PointRewardCommand

| | |
|---|---|
| id | `-24857` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `curLevelPoints` | int32 BE (4 байта) | int | rotl 14 |  |
| 2 | `curRewardLevel` | int32 BE (4 байта) | int | rotl 18 |  |
| 3 | `openWindow` | bool (1 байт: 0/1) | boolean |  |  |
| 4 | `curPoints` | int32 BE (4 байта) | int | rotl 7 |  |
| 5 | `claimedIndexes` | массив: длина u8, элементы int32 BE (4 байта) | vector.<int> | rotl 18 |  |
| 6 | `lootShowCommandList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<eventlootshowcommand> |  | элементы — [EventLootShowCommand](commands.md#eventlootshowcommand) или наследники |

<a id="blacklistaddcommand"></a>
### BlackListAddCommand

| | |
|---|---|
| id | `-4209` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `blackNameList` | массив: длина u8, элементы строка: u16 длина + UTF-8 | vector.<string> |  |  |
| 2 | `blackList` | массив: длина u8, элементы int32 BE (4 байта) | vector.<int> | rotl 26 |  |
| 3 | `success` | bool (1 байт: 0/1) | boolean |  |  |
| 4 | `titleCommand` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |
| 5 | `blackUserId` | int32 BE (4 байта) | int | rotl 27 |  |
| 6 | `textCommand` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |

<a id="blacklistdeletecommand"></a>
### BlackListDeleteCommand

| | |
|---|---|
| id | `-19984` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `blackList` | массив: длина u8, элементы int32 BE (4 байта) | vector.<int> | rotl 2 |  |
| 2 | `success` | bool (1 байт: 0/1) | boolean |  |  |
| 3 | `textCommand` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |
| 4 | `titleCommand` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |
| 5 | `blackUserId` | int32 BE (4 байта) | int | rotl 26 |  |
| 6 | `blackNameList` | массив: длина u8, элементы строка: u16 длина + UTF-8 | vector.<string> |  |  |

<a id="blacklistgetcommand"></a>
### BlackListGetCommand

| | |
|---|---|
| id | `-9203` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `blackList` | массив: длина u8, элементы int32 BE (4 байта) | vector.<int> | rotl 19 |  |
| 2 | `blackNameList` | массив: длина u8, элементы строка: u16 длина + UTF-8 | vector.<string> |  |  |

<a id="boosterfoundonmapcommand"></a>
### BoosterFoundOnMapCommand

| | |
|---|---|
| id | `187` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 1 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `lootId` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `hours` | int32 BE (4 байта) | int | rotl 22 |  |

<a id="cameralocktocoordinatescommand"></a>
### CameraLockToCoordinatesCommand

| | |
|---|---|
| id | `2280` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `x` | int32 BE (4 байта) | int | rotl 23 |  |
| 2 | `y` | int32 BE (4 байта) | int | rotl 15 |  |
| 3 | `duration` | float32 BE (4 байта) | number |  |  |

<a id="cameralocktoherocommand"></a>
### CameraLockToHeroCommand

| | |
|---|---|
| id | `2281` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело пустое: на проводе только `id:int16`.

<a id="cameralocktoshipcommand"></a>
### CameraLockToShipCommand

| | |
|---|---|
| id | `2282` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `lockedShipUserID` | int32 BE (4 байта) | int | rotl 13 |  |
| 2 | `zoomFactor` | float32 BE (4 байта) | number |  |  |
| 3 | `duration` | float32 BE (4 байта) | number |  |  |

<a id="cannonattackcommand"></a>
### CannonAttackCommand

| | |
|---|---|
| id | `18730` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 107 |
| в коде бота | `GameHangar` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `hit` | bool (1 байт: 0/1) | boolean |  |  |
| 2 | `attackerId` | int32 BE (4 байта) | int | rotl 7 |  |
| 3 | `attackedId` | int32 BE (4 байта) | int | rotl 10 |  |
| 4 | `cannonType` | int16 BE (2 байта) | short |  |  |

<a id="captaincommand"></a>
### CaptainCommand

| | |
|---|---|
| id | `-6772` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [CaptainRosterListCommand](commands.md#captainrosterlistcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `sellItemObtained` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `captainEnergy` | int32 BE (4 байта) | int | rotl 16 |  |
| 3 | `captainId` | int32 BE (4 байта) | int | rotl 27 |  |
| 4 | `captainTypeId` | строка: u16 длина + UTF-8 | string |  |  |
| 5 | `captainName` | строка: u16 длина + UTF-8 | string |  |  |
| 6 | `perkList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<captainperkcommand> |  | элементы — [CaptainPerkCommand](commands.md#captainperkcommand) или наследники |
| 7 | `maxEnergy` | int32 BE (4 байта) | int | rotl 22 |  |
| 8 | `isSelected` | bool (1 байт: 0/1) | boolean |  |  |
| 9 | `sellingPrice` | int32 BE (4 байта) | int | rotl 16 |  |

<a id="captaindismissbackcommand"></a>
### CaptainDismissBackCommand

| | |
|---|---|
| id | `32517` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `errorId` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |
| 2 | `captainId` | int32 BE (4 байта) | int | rotl 30 |  |
| 3 | `result` | bool (1 байт: 0/1) | boolean |  |  |

<a id="captaingetresourcesbackcommand"></a>
### CaptainGetResourcesBackCommand

| | |
|---|---|
| id | `-11894` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 32 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `amount` | float64 BE (8 байт) | number |  |  |
| 2 | `lootId` | строка: u16 длина + UTF-8 | string |  |  |

<a id="captainperkcommand"></a>
### CaptainPerkCommand

| | |
|---|---|
| id | `-20988` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [CaptainCommand](commands.md#captaincommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `perkTypeId` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `perkId` | int32 BE (4 байта) | int | rotl 16 |  |
| 3 | `perkDrain` | int32 BE (4 байта) | int | rotl 27 |  |
| 4 | `upgradLevelList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<captainperkupgradlevelcommand> |  | элементы — [CaptainPerkUpgradLevelCommand](commands.md#captainperkupgradlevelcommand) или наследники |
| 5 | `level` | int32 BE (4 байта) | int | rotl 12 |  |
| 6 | `levelMax` | int32 BE (4 байта) | int | rotl 26 |  |
| 7 | `perkModifier` | float32 BE (4 байта) | number |  |  |

<a id="captainperkupgradlevelcommand"></a>
### CaptainPerkUpgradLevelCommand

| | |
|---|---|
| id | `-13624` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [CaptainPerkCommand](commands.md#captainperkcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `modifier` | float32 BE (4 байта) | number |  |  |
| 2 | `upgradeLevel` | int32 BE (4 байта) | int | rotl 21 |  |
| 3 | `costList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<captainperkupgradlevelcostcommand> |  | элементы — [CaptainPerkUpgradLevelCostCommand](commands.md#captainperkupgradlevelcostcommand) или наследники |

<a id="captainperkupgradlevelcostcommand"></a>
### CaptainPerkUpgradLevelCostCommand

| | |
|---|---|
| id | `1688` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [CaptainPerkUpgradLevelCommand](commands.md#captainperkupgradlevelcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `amount` | int32 BE (4 байта) | int | rotl 20 |  |
| 2 | `lootId` | строка: u16 длина + UTF-8 | string |  |  |

<a id="captainrosterlistcommand"></a>
### CaptainRosterListCommand

| | |
|---|---|
| id | `14033` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 32 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `captainList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<captaincommand> |  | элементы — [CaptainCommand](commands.md#captaincommand) или наследники |

<a id="captainupdateactivebackcommand"></a>
### CaptainUpdateActiveBackCommand

| | |
|---|---|
| id | `-24658` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `result` | bool (1 байт: 0/1) | boolean |  |  |
| 2 | `errorId` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |
| 3 | `captainId` | int32 BE (4 байта) | int | rotl 18 |  |

<a id="captainupgradperkbackcommand"></a>
### CaptainUpgradPerkBackCommand

| | |
|---|---|
| id | `30396` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `level` | int32 BE (4 байта) | int | rotl 22 |  |
| 2 | `captainId` | int32 BE (4 байта) | int | rotl 27 |  |
| 3 | `perkId` | int32 BE (4 байта) | int | rotl 16 |  |
| 4 | `errorId` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |
| 5 | `result` | bool (1 байт: 0/1) | boolean |  |  |

<a id="captchaexplodecommand"></a>
### CaptchaExplodeCommand

| | |
|---|---|
| id | `-23903` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | `World`, `WorldSnapshot` (разбирает) |

Тело пустое: на проводе только `id:int16`.

<a id="captcharesolvedcommand"></a>
### CaptchaResolvedCommand

| | |
|---|---|
| id | `-29570` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | `World`, `WorldSnapshot` (разбирает) |

Тело пустое: на проводе только `id:int16`.

<a id="captchatriggercommand"></a>
### CaptchaTriggerCommand

| | |
|---|---|
| id | `-6782` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | `World`, `WorldSnapshot` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `posY` | int32 BE (4 байта) | int | rotl 12 |  |
| 2 | `captchaParam` | int32 BE (4 байта) | int | rotl 31 |  |
| 3 | `redBox` | int32 BE (4 байта) | int | rotl 21 |  |
| 4 | `Radius` | int32 BE (4 байта) | int | rotl 10 |  |
| 5 | `blackBox` | int32 BE (4 байта) | int | rotl 9 |  |
| 6 | `posX` | int32 BE (4 байта) | int | rotl 8 |  |
| 7 | `type` | int16 BE (2 байта) | short |  |  |
| 8 | `captchaTimer` | int32 BE (4 байта) | int | rotl 22 |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `ECAPTCHATYPE_SOME_BLACK` | int | `0` |
| `ECAPTCHATYPE_ALL_BLACK` | int | `1` |
| `ECAPTCHATYPE_SOME_RED` | int | `2` |
| `ECAPTCHATYPE_ALL_RED` | int | `3` |
| `ECAPTCHATYPE__MAX` | int | `4` |

<a id="ccinitcommand"></a>
### CCInitCommand

| | |
|---|---|
| id | `13544` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `commands` | массив модулей: длина int16, у каждого int16 id + поля | vector.<ccommandmodule> |  | элементы — [CCommandModule](modules.md#ccommandmodule) или наследники |

<a id="changeclandescriptioncommand"></a>
### ChangeClanDescriptionCommand

| | |
|---|---|
| id | `15093` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `desc` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `errorMsg` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |
| 3 | `success` | bool (1 байт: 0/1) | boolean |  |  |

<a id="changeclanfirmacommand"></a>
### ChangeClanFirmaCommand

| | |
|---|---|
| id | `-300` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `firm` | int32 BE (4 байта) | int | rotl 31 |  |
| 2 | `errorMsg` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |
| 3 | `companyDateInfoCommand` | модуль: int16 id + поля (0 — null) | companydateinfocommand |  | [CompanyDateInfoCommand](commands.md#companydateinfocommand) |
| 4 | `success` | bool (1 байт: 0/1) | boolean |  |  |

<a id="changeclanleadercommand"></a>
### ChangeClanLeaderCommand

| | |
|---|---|
| id | `14542` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `command` | модуль: int16 id + поля (0 — null) | claninfocommand |  | [ClanInfoCommand](commands.md#claninfocommand) |
| 2 | `stack` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |
| 3 | `success` | bool (1 байт: 0/1) | boolean |  |  |
| 4 | `newLeaderId` | int32 BE (4 байта) | int | rotl 11 |  |

<a id="changeclantaxcommand"></a>
### ChangeClanTaxCommand

| | |
|---|---|
| id | `-21869` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `errorMsg` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |
| 2 | `tax` | int32 BE (4 байта) | int | rotl 2 |  |
| 3 | `success` | bool (1 байт: 0/1) | boolean |  |  |

<a id="chatparamcommand"></a>
### ChatParamCommand

| | |
|---|---|
| id | `3651` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 32 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `moduleList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<tupletwomodule> |  | элементы — [TupleTwoModule](modules.md#tupletwomodule) или наследники |

<a id="chrominupdatecommand"></a>
### ChrominUpdateCommand

| | |
|---|---|
| id | `14750` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 2 |
| в коде бота | `World`, `WorldSnapshot`, `ZetaChromin` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `currentAmt` | float64 BE (8 байт) | number |  |  |
| 2 | `maxAmt` | float64 BE (8 байт) | number |  |  |

<a id="clanaddnewscommand"></a>
### ClanAddNewsCommand

| | |
|---|---|
| id | `-13898` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `clanNewsInfoCommand` | модуль: int16 id + поля (0 — null) | clannewsinfocommand |  | [ClanNewsInfoCommand](commands.md#clannewsinfocommand) |
| 2 | `success` | bool (1 байт: 0/1) | boolean |  |  |
| 3 | `errorMsg` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |

<a id="clanallinfocommand"></a>
### ClanAllInfoCommand

| | |
|---|---|
| id | `-13628` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [JoinClanCommand](commands.md#joinclancommand), [LoginInitClanCommand](commands.md#logininitclancommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `clanNewsInfoCommands` | массив модулей: длина int16, у каждого int16 id + поля | vector.<clannewsinfocommand> |  | элементы — [ClanNewsInfoCommand](commands.md#clannewsinfocommand) или наследники |
| 2 | `clanMessageInfoCommands` | массив модулей: длина int16, у каждого int16 id + поля | vector.<clanmessageinfocommand> |  | элементы — [ClanMessageInfoCommand](commands.md#clanmessageinfocommand) или наследники |
| 3 | `clanTaxInfoCommand` | модуль: int16 id + поля (0 — null) | clantaxinfocommand |  | [ClanTaxInfoCommand](commands.md#clantaxinfocommand) |
| 4 | `companyDateInfoCommand` | модуль: int16 id + поля (0 — null) | companydateinfocommand |  | [CompanyDateInfoCommand](commands.md#companydateinfocommand) |
| 5 | `clanDiploInfoCommands` | массив модулей: длина int16, у каждого int16 id + поля | vector.<clandiploinfocommand> |  | элементы — [ClanDiploInfoCommand](commands.md#clandiploinfocommand) или наследники |
| 6 | `myClanDiploReqInfoCommands` | массив модулей: длина int16, у каждого int16 id + поля | vector.<clandiploreqinfocommand> |  | элементы — [ClanDiploReqInfoCommand](commands.md#clandiploreqinfocommand) или наследники |
| 7 | `clanDiploReqInfoCommands` | массив модулей: длина int16, у каждого int16 id + поля | vector.<clandiploreqinfocommand> |  | элементы — [ClanDiploReqInfoCommand](commands.md#clandiploreqinfocommand) или наследники |
| 8 | `clanApplyInfoListCommand` | модуль: int16 id + поля (0 — null) | clanapplyinfolistcommand |  | [ClanApplyInfoListCommand](commands.md#clanapplyinfolistcommand) |
| 9 | `clanInfoCommand` | модуль: int16 id + поля (0 — null) | claninfocommand |  | [ClanInfoCommand](commands.md#claninfocommand) |
| 10 | `clanMemberInfoCommandList` | массив модулей: длина int16, у каждого int16 id + поля | vector.<clanmemberinfocommand> |  | элементы — [ClanMemberInfoCommand](commands.md#clanmemberinfocommand) или наследники |
| 11 | `clanRankInfoCommands` | массив модулей: длина u8, у каждого int16 id + поля | vector.<clanrankinfocommand> |  | элементы — [ClanRankInfoCommand](commands.md#clanrankinfocommand) или наследники |

<a id="clanapplyinfocommand"></a>
### ClanApplyInfoCommand

| | |
|---|---|
| id | `19858` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [ClanApplyInfoListCommand](commands.md#clanapplyinfolistcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `userName` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `level` | int32 BE (4 байта) | int | rotl 31 |  |
| 3 | `company` | int32 BE (4 байта) | int | rotl 20 |  |
| 4 | `clanApplyId` | int32 BE (4 байта) | int | rotl 18 |  |
| 5 | `applyDesc` | строка: u16 длина + UTF-8 | string |  |  |
| 6 | `insertDate` | строка: u16 длина + UTF-8 | string |  |  |
| 7 | `EP` | float64 BE (8 байт) | number |  |  |

<a id="clanapplyinfolistcommand"></a>
### ClanApplyInfoListCommand

| | |
|---|---|
| id | `8675` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [ClanAllInfoCommand](commands.md#clanallinfocommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `applyClanInfoCommandList` | массив модулей: длина int16, у каждого int16 id + поля | vector.<clanapplyinfocommand> |  | элементы — [ClanApplyInfoCommand](commands.md#clanapplyinfocommand) или наследники |

<a id="clanbattlestationinfocommand"></a>
### ClanBattleStationInfoCommand

| | |
|---|---|
| id | `10885` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `stations` | int32 BE (4 байта) | int | rotl 12 |  |
| 2 | `battleStationOverviewInfoCommands` | массив модулей: длина u8, у каждого int16 id + поля | vector.<battlestationoverviewinfocommand> |  | элементы — [BattleStationOverviewInfoCommand](commands.md#battlestationoverviewinfocommand) или наследники |
| 3 | `stationOwnedLongestTime` | строка: u16 длина + UTF-8 | string |  |  |
| 4 | `destroyedStations` | int32 BE (4 байта) | int | rotl 7 |  |
| 5 | `maxStationAtOnce` | int32 BE (4 байта) | int | rotl 24 |  |
| 6 | `allStations` | int32 BE (4 байта) | int | rotl 15 |  |

<a id="clandeleteallmessagecommand"></a>
### ClanDeleteAllMessageCommand

| | |
|---|---|
| id | `29357` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `errorMsg` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |
| 2 | `success` | bool (1 байт: 0/1) | boolean |  |  |

<a id="clandeletediplocommand"></a>
### ClanDeleteDiploCommand

| | |
|---|---|
| id | `7792` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `diploId` | int32 BE (4 байта) | int | rotl 10 |  |
| 2 | `baseStackCommand` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |
| 3 | `success` | bool (1 байт: 0/1) | boolean |  |  |

<a id="clandeletemessagecommand"></a>
### ClanDeleteMessageCommand

| | |
|---|---|
| id | `17748` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `success` | bool (1 байт: 0/1) | boolean |  |  |
| 2 | `messageId` | int32 BE (4 байта) | int | rotl 20 |  |
| 3 | `errorMsg` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |

<a id="clandeleteopendiplocommand"></a>
### ClanDeleteOpenDiploCommand

| | |
|---|---|
| id | `-9181` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `errorMsg` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |
| 2 | `success` | bool (1 байт: 0/1) | boolean |  |  |
| 3 | `diploId` | int32 BE (4 байта) | int | rotl 5 |  |

<a id="clandeleterankcommand"></a>
### ClanDeleteRankCommand

| | |
|---|---|
| id | `-8386` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `clanRankListCommand` | модуль: int16 id + поля (0 — null) | clanranklistcommand |  | [ClanRankListCommand](commands.md#clanranklistcommand) |
| 2 | `success` | bool (1 байт: 0/1) | boolean |  |  |
| 3 | `errorMsg` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |

<a id="clandiploinfocommand"></a>
### ClanDiploInfoCommand

| | |
|---|---|
| id | `-9274` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [ClanAllInfoCommand](commands.md#clanallinfocommand), [ClanEditDiploOfferCommand](commands.md#claneditdiplooffercommand), [NotifyNewDiploCommand](commands.md#notifynewdiplocommand), [NotifyNewDiploReqCommand](commands.md#notifynewdiploreqcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `diploType` | int32 BE (4 байта) | int | rotl 30 |  |
| 2 | `clanName` | строка: u16 длина + UTF-8 | string |  |  |
| 3 | `desc` | строка: u16 длина + UTF-8 | string |  |  |
| 4 | `cdiId` | int32 BE (4 байта) | int | rotl 2 |  |
| 5 | `insertDate` | строка: u16 длина + UTF-8 | string |  |  |
| 6 | `daysLeft` | int32 BE (4 байта) | int | rotl 20 |  |
| 7 | `fromClanId` | int32 BE (4 байта) | int | rotl 1 |  |

<a id="clandiploreqinfocommand"></a>
### ClanDiploReqInfoCommand

| | |
|---|---|
| id | `-29689` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [ClanAllInfoCommand](commands.md#clanallinfocommand), [ClanEditDiploOfferCommand](commands.md#claneditdiplooffercommand), [ClanNewDiplomacyCommand](commands.md#clannewdiplomacycommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `insertDate` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `toClanId` | int32 BE (4 байта) | int | rotl 12 |  |
| 3 | `diploType` | int32 BE (4 байта) | int | rotl 11 |  |
| 4 | `clanName` | строка: u16 длина + UTF-8 | string |  |  |
| 5 | `desc` | строка: u16 длина + UTF-8 | string |  |  |
| 6 | `fromClanId` | int32 BE (4 байта) | int | rotl 13 |  |
| 7 | `cdrId` | int32 BE (4 байта) | int | rotl 4 |  |

<a id="claneditdiplooffercommand"></a>
### ClanEditDiploOfferCommand

| | |
|---|---|
| id | `23776` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `status` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `clanDiploReqInfoCommand` | модуль: int16 id + поля (0 — null) | clandiploreqinfocommand |  | [ClanDiploReqInfoCommand](commands.md#clandiploreqinfocommand) |
| 3 | `clanDiploInfoCommand` | модуль: int16 id + поля (0 — null) | clandiploinfocommand |  | [ClanDiploInfoCommand](commands.md#clandiploinfocommand) |
| 4 | `stack` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |
| 5 | `success` | bool (1 байт: 0/1) | boolean |  |  |

<a id="clanfiltersearchinfocommand"></a>
### ClanFilterSearchInfoCommand

| | |
|---|---|
| id | `-3162` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `count` | int32 BE (4 байта) | int | rotl 8 |  |
| 2 | `list` | массив модулей: длина u8, у каждого int16 id + поля | vector.<claninfocommand> |  | элементы — [ClanInfoCommand](commands.md#claninfocommand) или наследники |

<a id="claninfocommand"></a>
### ClanInfoCommand

| | |
|---|---|
| id | `28095` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [ChangeClanLeaderCommand](commands.md#changeclanleadercommand), [ClanAllInfoCommand](commands.md#clanallinfocommand), [ClanFilterSearchInfoCommand](commands.md#clanfiltersearchinfocommand), [EditClanInfoCommand](commands.md#editclaninfocommand), [LoginInitMyApplyCommand](commands.md#logininitmyapplycommand), [PayoutClanCommand](commands.md#payoutclancommand), [ShowClanInfoCommand](commands.md#showclaninfocommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `recruitionStatus` | int32 BE (4 байта) | int | rotl 13 |  |
| 2 | `memberCount` | int32 BE (4 байта) | int | rotl 16 |  |
| 3 | `clanLeaderName` | строка: u16 длина + UTF-8 | string |  |  |
| 4 | `insertDate` | строка: u16 длина + UTF-8 | string |  |  |
| 5 | `clanTag` | строка: u16 длина + UTF-8 | string |  |  |
| 6 | `clanDesc` | строка: u16 длина + UTF-8 | string |  |  |
| 7 | `recruitionInfo` | int32 BE (4 байта) | int | rotl 28 |  |
| 8 | `clanCredits` | float64 BE (8 байт) | number |  |  |
| 9 | `clanId` | int32 BE (4 байта) | int | rotl 3 |  |
| 10 | `ranking` | int32 BE (4 байта) | int | rotl 11 |  |
| 11 | `clanLeaderId` | int32 BE (4 байта) | int | rotl 17 |  |
| 12 | `company` | int32 BE (4 байта) | int | rotl 17 |  |
| 13 | `clanRank` | int32 BE (4 байта) | int | rotl 16 |  |
| 14 | `clanIcon` | строка: u16 длина + UTF-8 | string |  |  |
| 15 | `clanName` | строка: u16 длина + UTF-8 | string |  |  |
| 16 | `taxRate` | int32 BE (4 байта) | int | rotl 14 |  |
| 17 | `teamspeakAdd` | строка: u16 длина + UTF-8 | string |  |  |

<a id="clanlistcommand"></a>
### ClanListCommand

| | |
|---|---|
| id | `708` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `type` | int32 BE (4 байта) | int | rotl 19 |  |
| 2 | `infoCommandList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<clannametaginfocommand> |  | элементы — [ClanNameTagInfoCommand](commands.md#clannametaginfocommand) или наследники |

<a id="clanmemberinfocommand"></a>
### ClanMemberInfoCommand

| | |
|---|---|
| id | `15790` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [ClanAllInfoCommand](commands.md#clanallinfocommand), [ClanMemberListCommand](commands.md#clanmemberlistcommand), [DeleteMyRankCommand](commands.md#deletemyrankcommand), [EditClanMemberCommand](commands.md#editclanmembercommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `name` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `rank` | int32 BE (4 байта) | int | rotl 12 |  |
| 3 | `maxPayout` | int32 BE (4 байта) | int | rotl 13 |  |
| 4 | `faction` | int32 BE (4 байта) | int | rotl 6 |  |
| 5 | `insertDate` | строка: u16 длина + UTF-8 | string |  |  |
| 6 | `ep` | float64 BE (8 байт) | number |  |  |
| 7 | `userId` | int32 BE (4 байта) | int | rotl 28 |  |
| 8 | `ranksId` | int32 BE (4 байта) | int | rotl 9 |  |
| 9 | `mapName` | строка: u16 длина + UTF-8 | string |  |  |

<a id="clanmemberlistcommand"></a>
### ClanMemberListCommand

| | |
|---|---|
| id | `-23066` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [ApplyAcceptCommand](commands.md#applyacceptcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `memberList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<clanmemberinfocommand> |  | элементы — [ClanMemberInfoCommand](commands.md#clanmemberinfocommand) или наследники |

<a id="clanmessageinfocommand"></a>
### ClanMessageInfoCommand

| | |
|---|---|
| id | `13298` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [ClanAllInfoCommand](commands.md#clanallinfocommand), [ClanMessageListCommand](commands.md#clanmessagelistcommand), [ClanSendAllMessageCommand](commands.md#clansendallmessagecommand), [ClanSendMessageCommand](commands.md#clansendmessagecommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `mailText` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `sendUserName` | строка: u16 длина + UTF-8 | string |  |  |
| 3 | `textParams` | строка: u16 длина + UTF-8 | string |  |  |
| 4 | `messageId` | int32 BE (4 байта) | int | rotl 11 |  |
| 5 | `subject` | строка: u16 длина + UTF-8 | string |  |  |
| 6 | `sendUserId` | int32 BE (4 байта) | int | rotl 2 |  |
| 7 | `subjectIncName` | строка: u16 длина + UTF-8 | string |  |  |
| 8 | `type` | int32 BE (4 байта) | int | rotl 18 |  |
| 9 | `subjectParams` | строка: u16 длина + UTF-8 | string |  |  |
| 10 | `insertDate` | строка: u16 длина + UTF-8 | string |  |  |
| 11 | `textIncName` | строка: u16 длина + UTF-8 | string |  |  |

<a id="clanmessagelistcommand"></a>
### ClanMessageListCommand

| | |
|---|---|
| id | `-3769` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `messageList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<clanmessageinfocommand> |  | элементы — [ClanMessageInfoCommand](commands.md#clanmessageinfocommand) или наследники |

<a id="clannametaginfocommand"></a>
### ClanNameTagInfoCommand

| | |
|---|---|
| id | `4985` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [ClanListCommand](commands.md#clanlistcommand), [ClanSearchNameTagCommand](commands.md#clansearchnametagcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `id` | int32 BE (4 байта) | int | rotl 30 |  |
| 2 | `tag` | строка: u16 длина + UTF-8 | string |  |  |
| 3 | `name` | строка: u16 длина + UTF-8 | string |  |  |

<a id="clannewdiplomacycommand"></a>
### ClanNewDiplomacyCommand

| | |
|---|---|
| id | `6916` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `errorMsg` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |
| 2 | `success` | bool (1 байт: 0/1) | boolean |  |  |
| 3 | `clanDiploReqInfoCommand` | модуль: int16 id + поля (0 — null) | clandiploreqinfocommand |  | [ClanDiploReqInfoCommand](commands.md#clandiploreqinfocommand) |

<a id="clannewrankcommand"></a>
### ClanNewRankCommand

| | |
|---|---|
| id | `10709` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `errorMsg` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |
| 2 | `success` | bool (1 байт: 0/1) | boolean |  |  |
| 3 | `command` | модуль: int16 id + поля (0 — null) | clanranklistcommand |  | [ClanRankListCommand](commands.md#clanranklistcommand) |

<a id="clannewsinfocommand"></a>
### ClanNewsInfoCommand

| | |
|---|---|
| id | `2294` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [ClanAddNewsCommand](commands.md#clanaddnewscommand), [ClanAllInfoCommand](commands.md#clanallinfocommand), [ClanNewsListCommand](commands.md#clannewslistcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `type` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `context` | строка: u16 длина + UTF-8 | string |  |  |
| 3 | `clanName` | строка: u16 длина + UTF-8 | string |  |  |
| 4 | `clanNewsId` | int32 BE (4 байта) | int | rotl 10 |  |
| 5 | `clanId` | int32 BE (4 байта) | int | rotl 12 |  |
| 6 | `userName` | строка: u16 длина + UTF-8 | string |  |  |
| 7 | `userId` | int32 BE (4 байта) | int | rotl 2 |  |
| 8 | `insertDate` | строка: u16 длина + UTF-8 | string |  |  |

<a id="clannewslistcommand"></a>
### ClanNewsListCommand

| | |
|---|---|
| id | `-20396` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `newsList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<clannewsinfocommand> |  | элементы — [ClanNewsInfoCommand](commands.md#clannewsinfocommand) или наследники |

<a id="clanrankinfocommand"></a>
### ClanRankInfoCommand

| | |
|---|---|
| id | `-15944` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [ClanAllInfoCommand](commands.md#clanallinfocommand), [ClanRankListCommand](commands.md#clanranklistcommand), [EditClanRanksRequest](requests.md#editclanranksrequest) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `rights` | массив: длина u8, элементы строка: u16 длина + UTF-8 | vector.<string> |  |  |
| 2 | `rankName` | строка: u16 длина + UTF-8 | string |  |  |
| 3 | `rankId` | int32 BE (4 байта) | int | rotl 1 |  |
| 4 | `clanId` | int32 BE (4 байта) | int | rotl 28 |  |

<a id="clanranklistcommand"></a>
### ClanRankListCommand

| | |
|---|---|
| id | `31839` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [ClanDeleteRankCommand](commands.md#clandeleterankcommand), [ClanNewRankCommand](commands.md#clannewrankcommand), [EditClanRanksCommand](commands.md#editclanrankscommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `ranks` | массив модулей: длина u8, у каждого int16 id + поля | vector.<clanrankinfocommand> |  | элементы — [ClanRankInfoCommand](commands.md#clanrankinfocommand) или наследники |

<a id="clanrelationchangedcommand"></a>
### ClanRelationChangedCommand

| | |
|---|---|
| id | `29031` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `newRelation` | модуль: int16 id + поля (0 — null) | clanrelationmodule |  | [ClanRelationModule](modules.md#clanrelationmodule) |
| 2 | `clanId` | int32 BE (4 байта) | int | rotl 7 |  |
| 3 | `userId` | int32 BE (4 байта) | int | rotl 21 |  |

<a id="clanreportadmincommand"></a>
### ClanReportAdminCommand

| | |
|---|---|
| id | `-28960` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `success` | bool (1 байт: 0/1) | boolean |  |  |
| 2 | `errorMsg` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |

<a id="clansearchnametagcommand"></a>
### ClanSearchNameTagCommand

| | |
|---|---|
| id | `-23833` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `lookup` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `infoCommandList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<clannametaginfocommand> |  | элементы — [ClanNameTagInfoCommand](commands.md#clannametaginfocommand) или наследники |

<a id="clansendallmessagecommand"></a>
### ClanSendAllMessageCommand

| | |
|---|---|
| id | `-8229` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `success` | bool (1 байт: 0/1) | boolean |  |  |
| 2 | `clanMessageInfoCommand` | модуль: int16 id + поля (0 — null) | clanmessageinfocommand |  | [ClanMessageInfoCommand](commands.md#clanmessageinfocommand) |
| 3 | `errorMsg` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |

<a id="clansendmessagecommand"></a>
### ClanSendMessageCommand

| | |
|---|---|
| id | `-6015` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `errorMsg` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |
| 2 | `clanMessageInfoCommand` | модуль: int16 id + поля (0 — null) | clanmessageinfocommand |  | [ClanMessageInfoCommand](commands.md#clanmessageinfocommand) |
| 3 | `success` | bool (1 байт: 0/1) | boolean |  |  |

<a id="clantagchangedcommand"></a>
### ClanTagChangedCommand

| | |
|---|---|
| id | `4444` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `clanTag` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `clanId` | int32 BE (4 байта) | int | rotl 2 |  |
| 3 | `userId` | int32 BE (4 байта) | int | rotl 20 |  |

<a id="clantaxinfocommand"></a>
### ClanTaxInfoCommand

| | |
|---|---|
| id | `-22213` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [ClanAllInfoCommand](commands.md#clanallinfocommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `logList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<clantaxlogcommand> |  | элементы — [ClanTaxLogCommand](commands.md#clantaxlogcommand) или наследники |
| 2 | `income` | int32 BE (4 байта) | int | rotl 22 |  |

<a id="clantaxlogcommand"></a>
### ClanTaxLogCommand

| | |
|---|---|
| id | `5795` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [ClanTaxInfoCommand](commands.md#clantaxinfocommand), [PayoutClanCommand](commands.md#payoutclancommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `toName` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `balanceUserId` | int32 BE (4 байта) | int | rotl 9 |  |
| 3 | `moneyType` | строка: u16 длина + UTF-8 | string |  |  |
| 4 | `credits` | float64 BE (8 байт) | number |  |  |
| 5 | `insertDate` | строка: u16 длина + UTF-8 | string |  |  |
| 6 | `fromName` | строка: u16 длина + UTF-8 | string |  |  |
| 7 | `reason` | строка: u16 длина + UTF-8 | string |  |  |

<a id="clantestcommand"></a>
### ClanTestCommand

| | |
|---|---|
| id | `32747` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `args` | массив: длина u8, элементы строка: u16 длина + UTF-8 | vector.<string> |  |  |

<a id="clearclancommand"></a>
### ClearClanCommand

| | |
|---|---|
| id | `-9629` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `clanId` | int32 BE (4 байта) | int | rotl 2 |  |

<a id="clearmarkerscommand"></a>
### ClearMarkersCommand

| | |
|---|---|
| id | `17315` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело пустое: на проводе только `id:int16`.

<a id="clientloggedincommand"></a>
### ClientLoggedInCommand

| | |
|---|---|
| id | `245` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело пустое: на проводе только `id:int16`.

<a id="collectionbeamstartcommand"></a>
### CollectionBeamStartCommand

| | |
|---|---|
| id | `250` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `isPlayer` | bool (1 байт: 0/1) | boolean |  |  |
| 2 | `mapObjectId` | int32 BE (4 байта) | int | rotl 3 |  |
| 3 | `duration` | int32 BE (4 байта) | int | rotl 22 |  |

<a id="collectionbeamstopcommand"></a>
### CollectionBeamStopCommand

| | |
|---|---|
| id | `251` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `isPlayer` | bool (1 байт: 0/1) | boolean |  |  |
| 2 | `mapObjectId` | int32 BE (4 байта) | int | rotl 12 |  |

<a id="combatmusiccommand"></a>
### CombatMusicCommand

| | |
|---|---|
| id | `-29513` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 7 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `combatEvent` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `COMBATEVENT_COMBAT_START` | int | `0` |
| `COMBATEVENT_COMBAT_END` | int | `1` |
| `COMBATEVENT__MAX` | int | `2` |

<a id="combatstatecommand"></a>
### CombatStateCommand

| | |
|---|---|
| id | `11` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 56 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `combatState` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `COMBATSTATETYPE_TARGET_OUT_OF_RANGE` | int | `0` |
| `COMBATSTATETYPE_TARGET_BACK_IN_RANGE` | int | `1` |
| `COMBATSTATETYPE_ESCAPED` | int | `2` |
| `COMBATSTATETYPE_FIGHT_IN_DMZ` | int | `3` |
| `COMBATSTATETYPE_ATTACK_STOPPED` | int | `4` |
| `COMBATSTATETYPE_TARGET_REGISTERED_FOR_TG` | int | `5` |
| `COMBATSTATETYPE_YOU_REGISTERED_FOR_TG` | int | `6` |
| `COMBATSTATETYPE_YOU_REGISTERED_FOR_TG_NO_TARGET` | int | `7` |
| `COMBATSTATETYPE__MAX` | int | `8` |

<a id="commandcenterdontshowinfocommand"></a>
### CommandCenterDontShowInfoCommand

| | |
|---|---|
| id | `13293` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 46 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `inspected` | bool (1 байт: 0/1) | boolean |  |  |

<a id="commandcenterinfocommand"></a>
### CommandCenterInfoCommand

| | |
|---|---|
| id | `26457` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 14 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `ids` | массив модулей: длина u8, у каждого int16 id + поля | vector.<commandcenternewsmodule> |  | элементы — [CommandCenterNewsModule](modules.md#commandcenternewsmodule) или наследники |

<a id="companydateinfocommand"></a>
### CompanyDateInfoCommand

| | |
|---|---|
| id | `-20537` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [ChangeClanFirmaCommand](commands.md#changeclanfirmacommand), [ClanAllInfoCommand](commands.md#clanallinfocommand), [LoginInitMyApplyCommand](commands.md#logininitmyapplycommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `EP` | float64 BE (8 байт) | number |  |  |
| 2 | `ranking` | float64 BE (8 байт) | number |  |  |
| 3 | `hounr` | float64 BE (8 байт) | number |  |  |
| 4 | `ships` | float64 BE (8 байт) | number |  |  |
| 5 | `members` | float64 BE (8 байт) | number |  |  |
| 6 | `aliens` | float64 BE (8 байт) | number |  |  |

<a id="companyhierarchyinitializationcommand"></a>
### CompanyHierarchyInitializationCommand

| | |
|---|---|
| id | `6007` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `mmoRanking` | массив модулей: длина u8, у каждого int16 id + поля | vector.<companyhierarchyrankingmodule> |  | элементы — [CompanyHierarchyRankingModule](modules.md#companyhierarchyrankingmodule) или наследники |
| 2 | `eicRanking` | массив модулей: длина u8, у каждого int16 id + поля | vector.<companyhierarchyrankingmodule> |  | элементы — [CompanyHierarchyRankingModule](modules.md#companyhierarchyrankingmodule) или наследники |
| 3 | `vruRanking` | массив модулей: длина u8, у каждого int16 id + поля | vector.<companyhierarchyrankingmodule> |  | элементы — [CompanyHierarchyRankingModule](modules.md#companyhierarchyrankingmodule) или наследники |
| 4 | `ownRanking` | модуль: int16 id + поля (0 — null) | companyhierarchyrankingmodule |  | [CompanyHierarchyRankingModule](modules.md#companyhierarchyrankingmodule) |
| 5 | `ownFaction` | модуль: int16 id + поля (0 — null) | factionmodule |  | [FactionModule](modules.md#factionmodule) |

<a id="contactbaseinfocommand"></a>
### ContactBaseInfoCommand

| | |
|---|---|
| id | `-16708` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| наследники | [ContactFriendInfoCommand](commands.md#contactfriendinfocommand), [ContactInvitationInfoCommand](commands.md#contactinvitationinfocommand) |
| встречается внутри | [ContactListCommand](commands.md#contactlistcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `userName` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `type` | int32 BE (4 байта) | int | rotl 26 |  |
| 3 | `avatarURL` | строка: u16 длина + UTF-8 | string |  |  |
| 4 | `userId` | int32 BE (4 байта) | int | rotl 6 |  |

<a id="contactfriendaccepttipscommand"></a>
### ContactFriendAcceptTipsCommand

| | |
|---|---|
| id | `6215` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело пустое: на проводе только `id:int16`.

<a id="contactfriendinfocommand"></a>
### ContactFriendInfoCommand

| | |
|---|---|
| id | `12114` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| родитель | [ContactBaseInfoCommand](commands.md#contactbaseinfocommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [ContactBaseInfoCommand](commands.md#contactbaseinfocommand) |

<a id="contactinvitationinfocommand"></a>
### ContactInvitationInfoCommand

| | |
|---|---|
| id | `14600` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| родитель | [ContactBaseInfoCommand](commands.md#contactbaseinfocommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [ContactBaseInfoCommand](commands.md#contactbaseinfocommand) |

<a id="contactlistblockinvitationstipscommand"></a>
### ContactListBlockInvitationsTipsCommand

| | |
|---|---|
| id | `31118` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `title` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |
| 2 | `text` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |

<a id="contactlistcommand"></a>
### ContactListCommand

| | |
|---|---|
| id | `-24525` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `startIndex` | int32 BE (4 байта) | int | rotl 1 |  |
| 2 | `contactList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<contactbaseinfocommand> |  | элементы — [ContactBaseInfoCommand](commands.md#contactbaseinfocommand) или наследники |
| 3 | `total` | int32 BE (4 байта) | int | rotl 30 |  |

<a id="contactlistentryattributecommand"></a>
### ContactListEntryAttributeCommand

| | |
|---|---|
| id | `30100` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| встречается внутри | [ContactListEntryModule](modules.md#contactlistentrymodule) |
| в записях сессий | клиент→сервер 0, сервер→клиент 19 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `userId` | int32 BE (4 байта) | int | rotl 25 |  |
| 2 | `attributes` | массив модулей: длина u8, у каждого int16 id + поля | vector.<contactlistentryattributebasemodule> |  | элементы — [ContactListEntryAttributeBaseModule](modules.md#contactlistentryattributebasemodule) или наследники |

<a id="contactlistentrytypecommand"></a>
### ContactListEntryTypeCommand

| | |
|---|---|
| id | `-2813` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [ContactListEntryModule](modules.md#contactlistentrymodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `userId` | int32 BE (4 байта) | int | rotl 9 |  |
| 2 | `contactEntryTypes` | массив модулей: длина u8, у каждого int16 id + поля | vector.<contactlistentrytypemodule> |  | элементы — [ContactListEntryTypeModule](modules.md#contactlistentrytypemodule) или наследники |

<a id="contactlistinitializationcommand"></a>
### ContactListInitializationCommand

| | |
|---|---|
| id | `-1083` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 32 |
| в коде бота | `World`, `WorldSnapshot` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `contactsCommand` | модуль: int16 id + поля (0 — null) | contactlistupdatecontactscommand |  | [ContactListUpdateContactsCommand](commands.md#contactlistupdatecontactscommand) |
| 2 | `blockInvitations` | модуль: int16 id + поля (0 — null) | contactlistblockinvitationsmodule |  | [ContactListBlockInvitationsModule](modules.md#contactlistblockinvitationsmodule) |
| 3 | `filterSettings` | модуль: int16 id + поля (0 — null) | contactlistsettingsmodule |  | [ContactListSettingsModule](modules.md#contactlistsettingsmodule) |

<a id="contactlistremovecontactscommand"></a>
### ContactListRemoveContactsCommand

| | |
|---|---|
| id | `16728` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | `World` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `contactUserIds` | массив: длина u8, элементы int32 BE (4 байта) | vector.<int> | rotl 20 |  |

<a id="contactlistupdatecontactscommand"></a>
### ContactListUpdateContactsCommand

| | |
|---|---|
| id | `-1718` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [ContactListInitializationCommand](commands.md#contactlistinitializationcommand) |
| в записях сессий | не встречался |
| в коде бота | `World` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `contacts` | массив модулей: длина int16, у каждого int16 id + поля | vector.<contactlistentrymodule> |  | элементы — [ContactListEntryModule](modules.md#contactlistentrymodule) или наследники |

<a id="contactuiunblockcommand"></a>
### ContactUiUnblockCommand

| | |
|---|---|
| id | `-9976` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело пустое: на проводе только `id:int16`.

<a id="convertresearchpointscommand"></a>
### ConvertResearchPointsCommand

| | |
|---|---|
| id | `30048` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `required` | int32 BE (4 байта) | int | rotl 4 |  |
| 2 | `researchPoints` | int32 BE (4 байта) | int | rotl 17 |  |
| 3 | `success` | bool (1 байт: 0/1) | boolean |  |  |
| 4 | `logfiles` | int32 BE (4 байта) | int | rotl 18 |  |

<a id="cooldownreachedcommand"></a>
### CooldownReachedCommand

| | |
|---|---|
| id | `91` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `type` | модуль: int16 id + поля (0 — null) | cooldowntypemodule |  | [CooldownTypeModule](modules.md#cooldowntypemodule) |

<a id="cooldownstartedcommand"></a>
### CooldownStartedCommand

| | |
|---|---|
| id | `93` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `type` | модуль: int16 id + поля (0 — null) | cooldowntypemodule |  | [CooldownTypeModule](modules.md#cooldowntypemodule) |
| 2 | `seconds` | int32 BE (4 байта) | int | rotl 16 |  |

<a id="countdownstatusclosewindowcommand"></a>
### CountdownStatusCloseWindowCommand

| | |
|---|---|
| id | `4715` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `type` | модуль: int16 id + поля (0 — null) | countdownstatustypemodule |  | [CountdownStatusTypeModule](modules.md#countdownstatustypemodule) |

<a id="countdownstatuscommand"></a>
### CountdownStatusCommand

| | |
|---|---|
| id | `4713` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `type` | модуль: int16 id + поля (0 — null) | countdownstatustypemodule |  | [CountdownStatusTypeModule](modules.md#countdownstatustypemodule) |
| 2 | `currentAmount` | int32 BE (4 байта) | int | rotl 9 |  |
| 3 | `maxAmount` | int32 BE (4 байта) | int | rotl 19 |  |

<a id="cpuinfoaimcommand"></a>
### CPUInfoAimCommand

| | |
|---|---|
| id | `58` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `possibleChargesLeft` | int32 BE (4 байта) | int | rotl 23 |  |
| 2 | `isActive` | bool (1 байт: 0/1) | boolean |  |  |

<a id="cpuinfoautorocketcommand"></a>
### CPUInfoAutoRocketCommand

| | |
|---|---|
| id | `60` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | `World` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `isActive` | bool (1 байт: 0/1) | boolean |  |  |

<a id="cpuinfoautorocketlaunchercommand"></a>
### CPUInfoAutoRocketLauncherCommand

| | |
|---|---|
| id | `86` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | `World` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `active` | bool (1 байт: 0/1) | boolean |  |  |

<a id="cpuinfocloakcommand"></a>
### CPUInfoCloakCommand

| | |
|---|---|
| id | `59` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `cloakChargesLeft` | int32 BE (4 байта) | int | rotl 27 |  |

<a id="cpuinfohomejumpcommand"></a>
### CPUInfoHomeJumpCommand

| | |
|---|---|
| id | `57` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `level` | int32 BE (4 байта) | int | rotl 17 |  |
| 2 | `homeMapId` | int32 BE (4 байта) | int | rotl 10 |  |
| 3 | `chargesLeft` | int32 BE (4 байта) | int | rotl 28 |  |

<a id="cpuinfotradedronecommand"></a>
### CPUInfoTradeDroneCommand

| | |
|---|---|
| id | `62` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `chargesLeft` | int32 BE (4 байта) | int | rotl 8 |  |

<a id="cpuinitializationcommand"></a>
### CPUInitializationCommand

| | |
|---|---|
| id | `-14768` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 54 |
| в коде бота | `World`, `WorldSnapshot` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `radarCPUEquipped` | bool (1 байт: 0/1) | boolean |  |  |
| 2 | `advancedJumpCPUEquipped` | bool (1 байт: 0/1) | boolean |  |  |

<a id="ctbbeaconcapturedcommand"></a>
### CTBBeaconCapturedCommand

| | |
|---|---|
| id | `220` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `userId` | int32 BE (4 байта) | int | rotl 11 |  |
| 2 | `beaconId` | int32 BE (4 байта) | int | rotl 19 |  |

<a id="ctbbeaconpositioncommand"></a>
### CTBBeaconPositionCommand

| | |
|---|---|
| id | `222` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `beaconId` | int32 BE (4 байта) | int | rotl 20 |  |
| 2 | `mapId` | int32 BE (4 байта) | int | rotl 18 |  |

<a id="ctbbeaconreleasedcommand"></a>
### CTBBeaconReleasedCommand

| | |
|---|---|
| id | `221` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `userId` | int32 BE (4 байта) | int | rotl 11 |  |
| 2 | `beaconId` | int32 BE (4 байта) | int | rotl 3 |  |

<a id="ctbmatchstatecommand"></a>
### CTBMatchStateCommand

| | |
|---|---|
| id | `219` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 40 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `running` | bool (1 байт: 0/1) | boolean |  |  |

<a id="ctbscoreupdatecommand"></a>
### CTBScoreUpdateCommand

| | |
|---|---|
| id | `218` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `score_MMO` | int32 BE (4 байта) | int | rotl 3 |  |
| 2 | `score_EIC` | int32 BE (4 байта) | int | rotl 18 |  |
| 3 | `score_VRU` | int32 BE (4 байта) | int | rotl 20 |  |

<a id="ctbsethomezonescommand"></a>
### CTBSetHomeZonesCommand

| | |
|---|---|
| id | `198` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `beaconId` | int32 BE (4 байта) | int | rotl 8 |  |
| 2 | `x` | int32 BE (4 байта) | int | rotl 23 |  |
| 3 | `y` | int32 BE (4 байта) | int | rotl 12 |  |

<a id="curcubitor2019command"></a>
### Curcubitor2019Command

| | |
|---|---|
| id | `22519` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `timeToNext` | float64 BE (8 байт) | number |  |  |
| 2 | `bossCount` | int32 BE (4 байта) | int | rotl 9 |  |
| 3 | `curcubitorLeftToKill` | int32 BE (4 байта) | int | rotl 12 |  |

<a id="curcubitor2019timeupdatecommand"></a>
### Curcubitor2019TimeUpdateCommand

| | |
|---|---|
| id | `-14560` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `timeToNext` | float64 BE (8 байт) | number |  |  |

<a id="dailyloginclaimtodaycommand"></a>
### DailyLoginClaimTodayCommand

| | |
|---|---|
| id | `16700` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `claimed` | bool (1 байт: 0/1) | boolean |  |  |
| 2 | `day` | int32 BE (4 байта) | int | rotl 27 |  |
| 3 | `err` | строка: u16 длина + UTF-8 | string |  |  |

<a id="dailyloginrewarddaycommand"></a>
### DailyLoginRewardDayCommand

| | |
|---|---|
| id | `-8451` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `claimed` | bool (1 байт: 0/1) | boolean |  |  |
| 2 | `month` | int32 BE (4 байта) | int | rotl 3 |  |
| 3 | `nextMonthSeconds` | int32 BE (4 байта) | int | rotl 20 |  |
| 4 | `day` | int32 BE (4 байта) | int | rotl 17 |  |
| 5 | `end` | bool (1 байт: 0/1) | boolean |  |  |

<a id="debuggingservershippositioncommand"></a>
### DebuggingServerShipPositionCommand

| | |
|---|---|
| id | `151` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `x` | int32 BE (4 байта) | int | rotl 10 |  |
| 2 | `y` | int32 BE (4 байта) | int | rotl 16 |  |

<a id="delclancommand"></a>
### DelClanCommand

| | |
|---|---|
| id | `-30775` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `success` | bool (1 байт: 0/1) | boolean |  |  |
| 2 | `errorMsg` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |

<a id="deleteclanapplycommand"></a>
### DeleteClanApplyCommand

| | |
|---|---|
| id | `-26631` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `errorMsg` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |
| 2 | `applyId` | int32 BE (4 байта) | int | rotl 29 |  |
| 3 | `success` | bool (1 байт: 0/1) | boolean |  |  |

<a id="deleteclancommand"></a>
### DeleteClanCommand

| | |
|---|---|
| id | `17210` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `success` | bool (1 байт: 0/1) | boolean |  |  |
| 2 | `errorMsg` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |

<a id="deleteclanmembercommand"></a>
### DeleteClanMemberCommand

| | |
|---|---|
| id | `-13089` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `removeUserID` | int32 BE (4 байта) | int | rotl 29 |  |
| 2 | `errorMsg` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |
| 3 | `success` | bool (1 байт: 0/1) | boolean |  |  |

<a id="deletemyrankcommand"></a>
### DeleteMyRankCommand

| | |
|---|---|
| id | `30790` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `success` | bool (1 байт: 0/1) | boolean |  |  |
| 2 | `errorMsg` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |
| 3 | `command` | модуль: int16 id + поля (0 — null) | clanmemberinfocommand |  | [ClanMemberInfoCommand](commands.md#clanmemberinfocommand) |

<a id="designsetupdatecommand"></a>
### DesignSetUpdateCommand

| | |
|---|---|
| id | `22428` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 15 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `userId` | int32 BE (4 байта) | int | rotl 26 |  |
| 2 | `active` | bool (1 байт: 0/1) | boolean |  |  |
| 3 | `name` | строка: u16 длина + UTF-8 | string |  |  |

<a id="diminishingquestinitializationcommand"></a>
### DiminishingQuestInitializationCommand

| | |
|---|---|
| id | `11948` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | `QuestBook` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `quest` | модуль: int16 id + поля (0 — null) | questdefinitionmodule |  | [QuestDefinitionModule](modules.md#questdefinitionmodule) |
| 2 | `acceptabilityStatus` | модуль: int16 id + поля (0 — null) | questacceptabilitystatusmodule |  | [QuestAcceptabilityStatusModule](modules.md#questacceptabilitystatusmodule) |
| 3 | `timeToQuestEnd` | float64 BE (8 байт) | number |  |  |

<a id="diminishingquestremovequestcommand"></a>
### DiminishingQuestRemoveQuestCommand

| | |
|---|---|
| id | `7453` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | `QuestBook` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `acceptabilityStatus` | модуль: int16 id + поля (0 — null) | questacceptabilitystatusmodule |  | [QuestAcceptabilityStatusModule](modules.md#questacceptabilitystatusmodule) |

<a id="dispatchactiveeventcommand"></a>
### DispatchActiveEventCommand

| | |
|---|---|
| id | `-17325` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 51 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `activeEvent` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `EVENTTYPE_NONE` | int | `0` |
| `EVENTTYPE_DISPATCH_DAY` | int | `1` |
| `EVENTTYPE_GALAXY_GATE_DAY` | int | `2` |
| `EVENTTYPE__MAX` | int | `3` |

<a id="dispatchgetgatelistcommand"></a>
### DispatchGetGateListCommand

| | |
|---|---|
| id | `-30414` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 2 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `gateList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<dispatchgatemodule> |  | элементы — [DispatchGateModule](modules.md#dispatchgatemodule) или наследники |

<a id="dispatchgetretrieverlistcommand"></a>
### DispatchGetRetrieverListCommand

| | |
|---|---|
| id | `6100` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 49 |
| в коде бота | `World`, `WorldSnapshot` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `retrieverList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<dispatchmodule> |  | элементы — [DispatchModule](modules.md#dispatchmodule) или наследники |
| 2 | `statusType` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `STATUSTYPE_AVAILABLE` | int | `0` |
| `STATUSTYPE_IN_PROGRESS` | int | `1` |
| `STATUSTYPE__MAX` | int | `2` |

<a id="dispatchgetrewardpackagecommand"></a>
### DispatchGetRewardPackageCommand

| | |
|---|---|
| id | `27604` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `rewards` | массив модулей: длина u8, у каждого int16 id + поля | vector.<rewardcontentmodule> |  | элементы — [RewardContentModule](modules.md#rewardcontentmodule) или наследники |
| 2 | `name` | строка: u16 длина + UTF-8 | string |  |  |

<a id="dispatchlootmessagecommand"></a>
### DispatchLootMessageCommand

| | |
|---|---|
| id | `30965` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 4 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `loots` | массив модулей: длина u8, у каждого int16 id + поля | vector.<lootmodule> |  | элементы — [LootModule](modules.md#lootmodule) или наследники |
| 2 | `messageType` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `MESSAGETYPE_NO_RESOURCE` | int | `0` |
| `MESSAGETYPE_COLLECTED` | int | `1` |
| `MESSAGETYPE__MAX` | int | `2` |

<a id="dispatchmessagecommand"></a>
### DispatchMessageCommand

| | |
|---|---|
| id | `-18054` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 10 |
| в коде бота | `DispatchCare`, `World`, `WorldSnapshot` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `messageType` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `MESSAGETYPE_DISPATCH_SUCCESS_SEND_RETRIEVER` | int | `0` |
| `MESSAGETYPE_DISPATCH_SUCCESS_SEND_GATE` | int | `1` |
| `MESSAGETYPE_DISPATCH_SUCCESS_ADD_SLOT` | int | `2` |
| `MESSAGETYPE_DISPATCH_ERROR_NO_GATE` | int | `3` |
| `MESSAGETYPE_DISPATCH_ERROR_NO_SLOT` | int | `4` |
| `MESSAGETYPE_DISPATCH_ERROR_NO_RESOURCE` | int | `5` |
| `MESSAGETYPE_DISPATCH_ERROR_NOT_READY` | int | `6` |
| `MESSAGETYPE_DISPATCH_ERROR_COLLECT` | int | `7` |
| `MESSAGETYPE_DISPATCH_ERROR_SEND_RETRIEVER` | int | `8` |
| `MESSAGETYPE_DISPATCH_ERROR_SEND_GATE` | int | `9` |
| `MESSAGETYPE_DISPATCH_ERROR_INCOMPLETE_GATE` | int | `10` |
| `MESSAGETYPE_DISPATCH_ERROR_MAX_SLOT` | int | `11` |
| `MESSAGETYPE__MAX` | int | `12` |

<a id="dispatchslotcostcommand"></a>
### DispatchSlotCostCommand

| | |
|---|---|
| id | `-13582` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `slotCosts` | массив модулей: длина u8, у каждого int16 id + поля | vector.<dispatchslotmodule> |  | элементы — [DispatchSlotModule](modules.md#dispatchslotmodule) или наследники |

<a id="dispatchslotinfocommand"></a>
### DispatchSlotInfoCommand

| | |
|---|---|
| id | `-13342` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 44 |
| в коде бота | `DispatchCare`, `World`, `WorldSnapshot` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `availableSlotCount` | int16 BE (2 байта) | short | rotl 7 |  |
| 2 | `currentMaxSlotCount` | int16 BE (2 байта) | short | rotl 14 |  |

<a id="displayoffercommand"></a>
### DisplayOfferCommand

| | |
|---|---|
| id | `22147` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 5 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `percentage` | int32 BE (4 байта) | int | rotl 23 |  |
| 2 | `key` | строка: u16 длина + UTF-8 | string |  |  |
| 3 | `price` | строка: u16 длина + UTF-8 | string |  |  |
| 4 | `lootIds` | массив модулей: длина u8, у каждого int16 id + поля | vector.<rewardmodule> |  | элементы — [RewardModule](modules.md#rewardmodule) или наследники |
| 5 | `alignment` | модуль: int16 id + поля (0 — null) | alignmentmodule |  | [AlignmentModule](modules.md#alignmentmodule) |
| 6 | `link` | строка: u16 длина + UTF-8 | string |  |  |
| 7 | `packageName` | строка: u16 длина + UTF-8 | string |  |  |
| 8 | `closeable` | bool (1 байт: 0/1) | boolean |  |  |
| 9 | `moveable` | bool (1 байт: 0/1) | boolean |  |  |

<a id="dominationfactioninfluenceupdatecommand"></a>
### DominationFactionInfluenceUpdateCommand

| | |
|---|---|
| id | `-18229` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| родитель | [FactionInfluenceUpdateCommand](commands.md#factioninfluenceupdatecommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [FactionInfluenceUpdateCommand](commands.md#factioninfluenceupdatecommand) |
| 2 | `eicDominationPoints` | int32 BE (4 байта) | int | rotl 16 |  |
| 3 | `vruDominationPoints` | int32 BE (4 байта) | int | rotl 29 |  |
| 4 | `mmoDominationPoints` | int32 BE (4 байта) | int | rotl 25 |  |

<a id="droneformationavailableformationscommand"></a>
### DroneFormationAvailableFormationsCommand

| | |
|---|---|
| id | `258` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `availableFormations` | массив: длина u8, элементы int32 BE (4 байта) | vector.<int> | rotl 14 |  |

<a id="droneformationchangecommand"></a>
### DroneFormationChangeCommand

| | |
|---|---|
| id | `257` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 114 |
| в коде бота | `ShipSetup`, `World`, `WorldSnapshot` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `uid` | int32 BE (4 байта) | int | rotl 15 |  |
| 2 | `selectedFormationId` | int32 BE (4 байта) | int | rotl 24 |  |

<a id="droneremovedcommand"></a>
### DroneRemovedCommand

| | |
|---|---|
| id | `26346` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `droneId` | float64 BE (8 байт) | number |  |  |

<a id="editclaninfocommand"></a>
### EditClanInfoCommand

| | |
|---|---|
| id | `-12691` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `clanInfoCommand` | модуль: int16 id + поля (0 — null) | claninfocommand |  | [ClanInfoCommand](commands.md#claninfocommand) |
| 2 | `success` | bool (1 байт: 0/1) | boolean |  |  |
| 3 | `errorMsg` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |
| 4 | `clanId` | int32 BE (4 байта) | int | rotl 1 |  |

<a id="editclanmembercommand"></a>
### EditClanMemberCommand

| | |
|---|---|
| id | `1022` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `errorMsg` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |
| 2 | `clanId` | int32 BE (4 байта) | int | rotl 17 |  |
| 3 | `success` | bool (1 байт: 0/1) | boolean |  |  |
| 4 | `command` | модуль: int16 id + поля (0 — null) | clanmemberinfocommand |  | [ClanMemberInfoCommand](commands.md#clanmemberinfocommand) |

<a id="editclanrankscommand"></a>
### EditClanRanksCommand

| | |
|---|---|
| id | `-28108` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `errorMsg` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |
| 2 | `success` | bool (1 байт: 0/1) | boolean |  |  |
| 3 | `command` | модуль: int16 id + поля (0 — null) | clanranklistcommand |  | [ClanRankListCommand](commands.md#clanranklistcommand) |

<a id="emoteactivationcommand"></a>
### EmoteActivationCommand

| | |
|---|---|
| id | `-2968` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `lootId` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `userId` | int32 BE (4 байта) | int | rotl 27 |  |

<a id="emperorsibelonbuffringcommand"></a>
### EmperorSibelonBuffRingCommand

| | |
|---|---|
| id | `-31753` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `y` | int32 BE (4 байта) | int | rotl 18 |  |
| 2 | `radius` | int32 BE (4 байта) | int | rotl 31 |  |
| 3 | `avatarId` | int32 BE (4 байта) | int | rotl 10 |  |
| 4 | `x` | int32 BE (4 байта) | int | rotl 7 |  |
| 5 | `type` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `BUFFTYPE_DAMAGE` | int | `0` |
| `BUFFTYPE_SHIELD` | int | `1` |
| `BUFFTYPE_HEALTH` | int | `2` |
| `BUFFTYPE__MAX` | int | `3` |

<a id="endeventsummaryscorecommand"></a>
### EndEventSummaryScoreCommand

| | |
|---|---|
| id | `5625` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `eventType` | строка: u16 длина + UTF-8 | string |  |  |

<a id="energyupdatecommand"></a>
### EnergyUpdateCommand

| | |
|---|---|
| id | `-25898` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 34 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `maxCaptainEnergy` | int32 BE (4 байта) | int | rotl 17 |  |
| 2 | `currentCaptainEnergy` | int32 BE (4 байта) | int | rotl 19 |  |
| 3 | `captainEnergyDrain` | int32 BE (4 байта) | int | rotl 2 |  |

<a id="epicfightmessagecommand"></a>
### EpicFightMessageCommand

| | |
|---|---|
| id | `-7078` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `duration` | int32 BE (4 байта) | int | rotl 27 |  |
| 2 | `type` | модуль: int16 id + поля (0 — null) | epicfightmessagemodule |  | [EpicFightMessageModule](modules.md#epicfightmessagemodule) |

<a id="equipreadycommand"></a>
### EquipReadyCommand

| | |
|---|---|
| id | `26057` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 53 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `ready` | bool (1 байт: 0/1) | boolean |  |  |

<a id="eternalblacklightboostercommand"></a>
### EternalBlacklightBoosterCommand

| | |
|---|---|
| id | `-3295` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [EternalBlacklightBoosterInfoCommand](commands.md#eternalblacklightboosterinfocommand) |
| в записях сессий | не встречался |
| в коде бота | `EternalGate`, `World` |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `boosterType` | int16 BE (2 байта) | short |  |  |
| 2 | `value` | int32 BE (4 байта) | int | rotl 16 |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `BOOSTERTYPE_ABILITY_COOLDOWN_TIME` | int | `0` |
| `BOOSTERTYPE_DAMAGE` | int | `1` |
| `BOOSTERTYPE_DMG_LASER` | int | `2` |
| `BOOSTERTYPE_DMG_ROCKET` | int | `3` |
| `BOOSTERTYPE_HITCHANCE_LASER` | int | `4` |
| `BOOSTERTYPE_HITPOINTS` | int | `5` |
| `BOOSTERTYPE_SHIELD` | int | `6` |
| `BOOSTERTYPE_SPEED` | int | `7` |
| `BOOSTERTYPE__MAX` | int | `8` |

<a id="eternalblacklightboosterinfocommand"></a>
### EternalBlacklightBoosterInfoCommand

| | |
|---|---|
| id | `20090` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [EternalBlacklightInfoCommand](commands.md#eternalblacklightinfocommand) |
| в записях сессий | не встречался |
| в коде бота | `World` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `option1` | модуль: int16 id + поля (0 — null) | eternalblacklightboostercommand |  | [EternalBlacklightBoosterCommand](commands.md#eternalblacklightboostercommand) |
| 2 | `option3` | модуль: int16 id + поля (0 — null) | eternalblacklightboostercommand |  | [EternalBlacklightBoosterCommand](commands.md#eternalblacklightboostercommand) |
| 3 | `skillPointInfo` | модуль: int16 id + поля (0 — null) | eternalblacklightskillpointinfocommand |  | [EternalBlacklightSkillPointInfoCommand](commands.md#eternalblacklightskillpointinfocommand) |
| 4 | `currentBooster` | массив модулей: длина u8, у каждого int16 id + поля | vector.<eternalblacklightboostercommand> |  | элементы — [EternalBlacklightBoosterCommand](commands.md#eternalblacklightboostercommand) или наследники |
| 5 | `option2` | модуль: int16 id + поля (0 — null) | eternalblacklightboostercommand |  | [EternalBlacklightBoosterCommand](commands.md#eternalblacklightboostercommand) |

<a id="eternalblacklightcpuinfocommand"></a>
### EternalBlacklightCpuInfoCommand

| | |
|---|---|
| id | `11289` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| встречается внутри | [EternalBlacklightInfoCommand](commands.md#eternalblacklightinfocommand) |
| в записях сессий | клиент→сервер 0, сервер→клиент 1 |
| в коде бота | `World` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `cpuCount` | int32 BE (4 байта) | int | rotl 11 |  |

<a id="eternalblacklightinfocommand"></a>
### EternalBlacklightInfoCommand

| | |
|---|---|
| id | `28445` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 32 |
| в коде бота | `World` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `cpuInfoCommand` | модуль: int16 id + поля (0 — null) | eternalblacklightcpuinfocommand |  | [EternalBlacklightCpuInfoCommand](commands.md#eternalblacklightcpuinfocommand) |
| 2 | `boosterInfoCommand` | модуль: int16 id + поля (0 — null) | eternalblacklightboosterinfocommand |  | [EternalBlacklightBoosterInfoCommand](commands.md#eternalblacklightboosterinfocommand) |
| 3 | `waveInfo` | модуль: int16 id + поля (0 — null) | eternalblacklightwaveinfocommand |  | [EternalBlacklightWaveInfoCommand](commands.md#eternalblacklightwaveinfocommand) |

<a id="eternalblacklightrankinfocommand"></a>
### EternalBlacklightRankInfoCommand

| | |
|---|---|
| id | `10915` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| встречается внутри | [EternalBlacklightRankingEventInfoCommand](commands.md#eternalblacklightrankingeventinfocommand) |
| в записях сессий | клиент→сервер 0, сервер→клиент 13 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `topRankers` | массив модулей: длина u8, у каждого int16 id + поля | vector.<eternalblacklightrankmodule> |  | элементы — [EternalBlacklightRankModule](modules.md#eternalblacklightrankmodule) или наследники |
| 2 | `myRank` | модуль: int16 id + поля (0 — null) | eternalblacklightrankmodule |  | [EternalBlacklightRankModule](modules.md#eternalblacklightrankmodule) |

<a id="eternalblacklightrankingeventinfocommand"></a>
### EternalBlacklightRankingEventInfoCommand

| | |
|---|---|
| id | `25356` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 8 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `isEventEnabled` | bool (1 байт: 0/1) | boolean |  |  |
| 2 | `rankInfoCommand` | модуль: int16 id + поля (0 — null) | eternalblacklightrankinfocommand |  | [EternalBlacklightRankInfoCommand](commands.md#eternalblacklightrankinfocommand) |
| 3 | `playerRankRanges` | массив модулей: длина u8, у каждого int16 id + поля | vector.<rankrewardrangemodule> |  | элементы — [RankRewardRangeModule](modules.md#rankrewardrangemodule) или наследники |

<a id="eternalblacklightskillpointinfocommand"></a>
### EternalBlacklightSkillPointInfoCommand

| | |
|---|---|
| id | `6852` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [EternalBlacklightBoosterInfoCommand](commands.md#eternalblacklightboosterinfocommand) |
| в записях сессий | не встречался |
| в коде бота | `World` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `skillPoint` | int32 BE (4 байта) | int | rotl 27 |  |

<a id="eternalblacklightwaveinfocommand"></a>
### EternalBlacklightWaveInfoCommand

| | |
|---|---|
| id | `18162` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [EternalBlacklightInfoCommand](commands.md#eternalblacklightinfocommand) |
| в записях сессий | не встречался |
| в коде бота | `World` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `furthestWave` | int32 BE (4 байта) | int | rotl 30 |  |
| 2 | `currentWave` | int32 BE (4 байта) | int | rotl 29 |  |

<a id="eternalgateboostercommand"></a>
### EternalGateBoosterCommand

| | |
|---|---|
| id | `11912` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [EternalGateBoosterInfoCommand](commands.md#eternalgateboosterinfocommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `value` | int32 BE (4 байта) | int | rotl 4 |  |
| 2 | `boosterType` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `BOOSTERTYPE_ABILITY_COOLDOWN_TIME` | int | `0` |
| `BOOSTERTYPE_DAMAGE` | int | `1` |
| `BOOSTERTYPE_DMG_LASER` | int | `2` |
| `BOOSTERTYPE_DMG_ROCKET` | int | `3` |
| `BOOSTERTYPE_HITCHANCE_LASER` | int | `4` |
| `BOOSTERTYPE_HITPOINTS` | int | `5` |
| `BOOSTERTYPE_SHIELD` | int | `6` |
| `BOOSTERTYPE_SPEED` | int | `7` |
| `BOOSTERTYPE__MAX` | int | `8` |

<a id="eternalgateboosterinfocommand"></a>
### EternalGateBoosterInfoCommand

| | |
|---|---|
| id | `11901` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [EternalGateInfoCommand](commands.md#eternalgateinfocommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `currentBooster` | массив модулей: длина u8, у каждого int16 id + поля | vector.<eternalgateboostercommand> |  | элементы — [EternalGateBoosterCommand](commands.md#eternalgateboostercommand) или наследники |
| 2 | `option3` | модуль: int16 id + поля (0 — null) | eternalgateboostercommand |  | [EternalGateBoosterCommand](commands.md#eternalgateboostercommand) |
| 3 | `option2` | модуль: int16 id + поля (0 — null) | eternalgateboostercommand |  | [EternalGateBoosterCommand](commands.md#eternalgateboostercommand) |
| 4 | `skillPointInfo` | модуль: int16 id + поля (0 — null) | eternalgateskillpointinfocommand |  | [EternalGateSkillPointInfoCommand](commands.md#eternalgateskillpointinfocommand) |
| 5 | `option1` | модуль: int16 id + поля (0 — null) | eternalgateboostercommand |  | [EternalGateBoosterCommand](commands.md#eternalgateboostercommand) |

<a id="eternalgateinfocommand"></a>
### EternalGateInfoCommand

| | |
|---|---|
| id | `-31929` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `waveInfo` | модуль: int16 id + поля (0 — null) | eternalgatewaveinfocommand |  | [EternalGateWaveInfoCommand](commands.md#eternalgatewaveinfocommand) |
| 2 | `boosterInfoCommand` | модуль: int16 id + поля (0 — null) | eternalgateboosterinfocommand |  | [EternalGateBoosterInfoCommand](commands.md#eternalgateboosterinfocommand) |
| 3 | `playerRankRanges` | массив модулей: длина u8, у каждого int16 id + поля | vector.<rankrewardrangemodule> |  | элементы — [RankRewardRangeModule](modules.md#rankrewardrangemodule) или наследники |
| 4 | `keyInfo` | модуль: int16 id + поля (0 — null) | eternalgatekeyinfocommand |  | [EternalGateKeyInfoCommand](commands.md#eternalgatekeyinfocommand) |
| 5 | `rankInfoCommand` | модуль: int16 id + поля (0 — null) | eternalgaterankinfocommand |  | [EternalGateRankInfoCommand](commands.md#eternalgaterankinfocommand) |

<a id="eternalgatekeyinfocommand"></a>
### EternalGateKeyInfoCommand

| | |
|---|---|
| id | `-20211` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [EternalGateInfoCommand](commands.md#eternalgateinfocommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `keyCount` | int32 BE (4 байта) | int | rotl 9 |  |

<a id="eternalgaterankinfocommand"></a>
### EternalGateRankInfoCommand

| | |
|---|---|
| id | `-10558` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [EternalGateInfoCommand](commands.md#eternalgateinfocommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `topRankers` | массив модулей: длина u8, у каждого int16 id + поля | vector.<eternalgaterankmodule> |  | элементы — [EternalGateRankModule](modules.md#eternalgaterankmodule) или наследники |
| 2 | `myRank` | модуль: int16 id + поля (0 — null) | eternalgaterankmodule |  | [EternalGateRankModule](modules.md#eternalgaterankmodule) |

<a id="eternalgateselectioncommand"></a>
### EternalGateSelectionCommand

| | |
|---|---|
| id | `22682` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `selectedOption` | int32 BE (4 байта) | int | rotl 12 |  |

<a id="eternalgateskillpointinfocommand"></a>
### EternalGateSkillPointInfoCommand

| | |
|---|---|
| id | `-27697` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [EternalGateBoosterInfoCommand](commands.md#eternalgateboosterinfocommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `skillPoint` | int32 BE (4 байта) | int | rotl 17 |  |

<a id="eternalgatewaveinfocommand"></a>
### EternalGateWaveInfoCommand

| | |
|---|---|
| id | `-20851` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [EternalGateInfoCommand](commands.md#eternalgateinfocommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `currentWave` | int32 BE (4 байта) | int | rotl 20 |  |
| 2 | `nextMilestone` | int32 BE (4 байта) | int | rotl 15 |  |
| 3 | `furthestWave` | int32 BE (4 байта) | int | rotl 23 |  |

<a id="eventactivationstatecommand"></a>
### EventActivationStateCommand

| | |
|---|---|
| id | `2211` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 42 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `type` | int16 BE (2 байта) | short |  |  |
| 2 | `attributes` | массив модулей: длина u8, у каждого int16 id + поля | vector.<eventactivationattributemodule> |  | элементы — [EventActivationAttributeModule](modules.md#eventactivationattributemodule) или наследники |
| 3 | `active` | bool (1 байт: 0/1) | boolean |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `EVENTTYPE_FROSTED_GATES` | int | `0` |
| `EVENTTYPE_CHRISTMAS_TREES` | int | `1` |
| `EVENTTYPE_CARNIVAL_2013` | int | `2` |
| `EVENTTYPE_APRIL_FOOLS` | int | `3` |
| `EVENTTYPE_INFLUENCE_BATTLE` | int | `4` |
| `EVENTTYPE_INFLUENCE_BATTLE_VICTORY_BANNER` | int | `5` |
| `EVENTTYPE_MAP_REPLACEMENT` | int | `6` |
| `EVENTTYPE_EVENT_DOMINATING_FACTION` | int | `7` |
| `EVENTTYPE_DEMOLISHED_HQ` | int | `8` |
| `EVENTTYPE_BREACH` | int | `9` |
| `EVENTTYPE_ICEBERG` | int | `10` |
| `EVENTTYPE_PLAGUE_MOOD_ASSET` | int | `11` |
| `EVENTTYPE_PROPAGANDA_ASTEROIDS` | int | `12` |
| `EVENTTYPE_PROPAGANDA_ASTEROIDS_CARNIVAL` | int | `13` |
| `EVENTTYPE_PROPAGANDA_ASTEROIDS_EASTER2016` | int | `14` |
| `EVENTTYPE_PIXELATED_RENDERING_SETTING` | int | `15` |
| `EVENTTYPE_PERMAFROST_FISSURE_ASSEMBLY_WINDOW` | int | `16` |
| `EVENTTYPE__MAX` | int | `17` |

<a id="eventanewhopeactioncommand"></a>
### EventANewHopeActionCommand

| | |
|---|---|
| id | `29679` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `eventANewHopeContributorListCommand` | модуль: int16 id + поля (0 — null) | eventanewhopecontributorlistcommand |  | [EventANewHopeContributorListCommand](commands.md#eventanewhopecontributorlistcommand) |
| 2 | `bootKeyLootId` | строка: u16 длина + UTF-8 | string |  |  |
| 3 | `inviterId` | int32 BE (4 байта) | int | rotl 16 |  |
| 4 | `inviterName` | строка: u16 длина + UTF-8 | string |  |  |
| 5 | `eventANewHopeQuestCommand` | модуль: int16 id + поля (0 — null) | eventanewhopequestcommand |  | [EventANewHopeQuestCommand](commands.md#eventanewhopequestcommand) |
| 6 | `bootKeyAmount` | float64 BE (8 байт) | number |  |  |
| 7 | `errorMessage` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |
| 8 | `returnType` | int16 BE (2 байта) | short |  |  |
| 9 | `activityStatus` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `RETURNTYPE_ERROR` | int | `0` |
| `RETURNTYPE_OPEN` | int | `1` |
| `RETURNTYPE_SUCCESS` | int | `2` |
| `RETURNTYPE__MAX` | int | `3` |
| `ACTIVITYSTATUS_NONE` | int | `0` |
| `ACTIVITYSTATUS_FAKE_INVITER` | int | `1` |
| `ACTIVITYSTATUS_FAKE_INVITEE` | int | `2` |
| `ACTIVITYSTATUS_INVITER` | int | `3` |
| `ACTIVITYSTATUS_INVITEE` | int | `4` |
| `ACTIVITYSTATUS__MAX` | int | `5` |

<a id="eventanewhopecontributorcommand"></a>
### EventANewHopeContributorCommand

| | |
|---|---|
| id | `-12120` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [EventANewHopeContributorListCommand](commands.md#eventanewhopecontributorlistcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `count` | int32 BE (4 байта) | int | rotl 9 |  |
| 2 | `name` | строка: u16 длина + UTF-8 | string |  |  |

<a id="eventanewhopecontributorlistcommand"></a>
### EventANewHopeContributorListCommand

| | |
|---|---|
| id | `25579` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [EventANewHopeActionCommand](commands.md#eventanewhopeactioncommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `contributorList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<eventanewhopecontributorcommand> |  | элементы — [EventANewHopeContributorCommand](commands.md#eventanewhopecontributorcommand) или наследники |

<a id="eventanewhopequestcommand"></a>
### EventANewHopeQuestCommand

| | |
|---|---|
| id | `-12841` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [EventANewHopeActionCommand](commands.md#eventanewhopeactioncommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `dailyQuests` | массив модулей: длина u8, у каждого int16 id + поля | vector.<eventquestdefinitionmodule> |  | элементы — [EventQuestDefinitionModule](modules.md#eventquestdefinitionmodule) или наследники |
| 2 | `noRepeatNextRefreshSecond` | int32 BE (4 байта) | int | rotl 26 |  |
| 3 | `dailyNextRefreshSecond` | int32 BE (4 байта) | int | rotl 12 |  |
| 4 | `noRepeatQuests` | массив модулей: длина u8, у каждого int16 id + поля | vector.<eventquestdefinitionmodule> |  | элементы — [EventQuestDefinitionModule](modules.md#eventquestdefinitionmodule) или наследники |

<a id="eventanewhopestatuscommand"></a>
### EventANewHopeStatusCommand

| | |
|---|---|
| id | `-13957` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело пустое: на проводе только `id:int16`.

<a id="eventcommand"></a>
### EventCommand

| | |
|---|---|
| id | `-31399` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [SpaceSearchEventsCommand](commands.md#spacesearcheventscommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `eventId` | int32 BE (4 байта) | int | rotl 29 |  |
| 2 | `planetId` | int32 BE (4 байта) | int | rotl 24 |  |

<a id="eventlootshowcommand"></a>
### EventLootShowCommand

| | |
|---|---|
| id | `-29011` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| наследники | [ArmoryUnlockLootShowCommand](commands.md#armoryunlocklootshowcommand) |
| встречается внутри | [Birthday2025GateRewardCommand](commands.md#birthday2025gaterewardcommand), [Birthday2025PointRewardCommand](commands.md#birthday2025pointrewardcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `bg` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `lootId` | строка: u16 длина + UTF-8 | string |  |  |
| 3 | `lootAmount` | int32 BE (4 байта) | int | rotl 19 |  |

<a id="eventpaymentactorcommand"></a>
### EventPaymentActorCommand

| | |
|---|---|
| id | `-19060` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| встречается внутри | [SpecialEventPaymentActorCommand](commands.md#specialeventpaymentactorcommand) |
| в записях сессий | клиент→сервер 0, сервер→клиент 32 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `layerImage` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `special` | bool (1 байт: 0/1) | boolean |  |  |
| 3 | `description` | строка: u16 длина + UTF-8 | string |  |  |
| 4 | `eventName` | строка: u16 длина + UTF-8 | string |  |  |
| 5 | `bgImage` | строка: u16 длина + UTF-8 | string |  |  |
| 6 | `secondsUntilEnd` | float64 BE (8 байт) | number |  |  |

<a id="eventprogressinfocommand"></a>
### EventProgressInfoCommand

| | |
|---|---|
| id | `28934` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `remainingTimeInMS` | float64 BE (8 байт) | number |  |  |

<a id="eventprogressupdatecommand"></a>
### EventProgressUpdateCommand

| | |
|---|---|
| id | `32320` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `id` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `progress` | int32 BE (4 байта) | int | rotl 22 |  |
| 3 | `statusCode` | int32 BE (4 байта) | int | rotl 31 |  |

<a id="eventquestcompletedcommand"></a>
### EventQuestCompletedCommand

| | |
|---|---|
| id | `-2160` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `repeatableType` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `eventType` | строка: u16 длина + UTF-8 | string |  |  |

<a id="eventquestlistcommand"></a>
### EventQuestListCommand

| | |
|---|---|
| id | `24668` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [EventUnityClientRewardQuestCommand](commands.md#eventunityclientrewardquestcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `quests` | массив модулей: длина u8, у каждого int16 id + поля | vector.<eventquestdefinitionmodule> |  | элементы — [EventQuestDefinitionModule](modules.md#eventquestdefinitionmodule) или наследники |

<a id="eventreturnofheroactioncommand"></a>
### EventReturnOfHeroActionCommand

| | |
|---|---|
| id | `10801` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 26 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `activityStatus` | int16 BE (2 байта) | short |  |  |
| 2 | `errorMessage` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |
| 3 | `bootKeyLootId` | строка: u16 длина + UTF-8 | string |  |  |
| 4 | `returnType` | int16 BE (2 байта) | short |  |  |
| 5 | `bootKeyAmount` | float64 BE (8 байт) | number |  |  |
| 6 | `eventReturnOfHeroContributorListCommand` | модуль: int16 id + поля (0 — null) | eventreturnofherocontributorlistcommand |  | [EventReturnOfHeroContributorListCommand](commands.md#eventreturnofherocontributorlistcommand) |
| 7 | `btnEnable` | bool (1 байт: 0/1) | boolean |  |  |
| 8 | `inviterName` | строка: u16 длина + UTF-8 | string |  |  |
| 9 | `eventReturnOfHeroQuestCommand` | модуль: int16 id + поля (0 — null) | eventreturnofheroquestcommand |  | [EventReturnOfHeroQuestCommand](commands.md#eventreturnofheroquestcommand) |
| 10 | `inviterId` | int32 BE (4 байта) | int | rotl 16 |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `RETURNTYPE_ERROR` | int | `0` |
| `RETURNTYPE_OPEN` | int | `1` |
| `RETURNTYPE_SUCCESS` | int | `2` |
| `RETURNTYPE_NONE` | int | `3` |
| `RETURNTYPE__MAX` | int | `4` |
| `ACTIVITYSTATUS_NONE` | int | `0` |
| `ACTIVITYSTATUS_FALSE` | int | `1` |
| `ACTIVITYSTATUS_TRUE` | int | `2` |
| `ACTIVITYSTATUS_INVITER` | int | `3` |
| `ACTIVITYSTATUS_INVITEE` | int | `4` |
| `ACTIVITYSTATUS__MAX` | int | `5` |

<a id="eventreturnofherocontributorcommand"></a>
### EventReturnOfHeroContributorCommand

| | |
|---|---|
| id | `32248` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [EventReturnOfHeroContributorListCommand](commands.md#eventreturnofherocontributorlistcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `count` | int32 BE (4 байта) | int | rotl 7 |  |
| 2 | `name` | строка: u16 длина + UTF-8 | string |  |  |

<a id="eventreturnofherocontributorlistcommand"></a>
### EventReturnOfHeroContributorListCommand

| | |
|---|---|
| id | `-8673` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [EventReturnOfHeroActionCommand](commands.md#eventreturnofheroactioncommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `contributorList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<eventreturnofherocontributorcommand> |  | элементы — [EventReturnOfHeroContributorCommand](commands.md#eventreturnofherocontributorcommand) или наследники |

<a id="eventreturnofheroquestcommand"></a>
### EventReturnOfHeroQuestCommand

| | |
|---|---|
| id | `-22667` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [EventReturnOfHeroActionCommand](commands.md#eventreturnofheroactioncommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `noRepeatNextRefreshSecond` | int32 BE (4 байта) | int | rotl 21 |  |
| 2 | `noRepeatQuests` | массив модулей: длина u8, у каждого int16 id + поля | vector.<eventquestdefinitionmodule> |  | элементы — [EventQuestDefinitionModule](modules.md#eventquestdefinitionmodule) или наследники |
| 3 | `dailyQuests` | массив модулей: длина u8, у каждого int16 id + поля | vector.<eventquestdefinitionmodule> |  | элементы — [EventQuestDefinitionModule](modules.md#eventquestdefinitionmodule) или наследники |
| 4 | `dailyNextRefreshSecond` | int32 BE (4 байта) | int | rotl 22 |  |

<a id="eventreturnofherostatuscommand"></a>
### EventReturnOfHeroStatusCommand

| | |
|---|---|
| id | `-13054` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело пустое: на проводе только `id:int16`.

<a id="eventrewardconfirmationcommand"></a>
### EventRewardConfirmationCommand

| | |
|---|---|
| id | `-23086` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `ranking` | int32 BE (4 байта) | int | rotl 24 |  |
| 2 | `rewardType` | int16 BE (2 байта) | short |  |  |
| 3 | `reward` | массив модулей: длина u8, у каждого int16 id + поля | vector.<rewardcontentmodule> |  | элементы — [RewardContentModule](modules.md#rewardcontentmodule) или наследники |

Константы:

| имя | тип | значение |
|---|---|---|
| `REWARDTYPE_HUNT_PLAYER` | int | `0` |
| `REWARDTYPE_HUNT_CLAN` | int | `1` |
| `REWARDTYPE_PLUTUS` | int | `2` |
| `REWARDTYPE_DEFAULT` | int | `3` |
| `REWARDTYPE_PVP_SUMMER_REPUTATION` | int | `4` |
| `REWARDTYPE_PVP_SUMMER_REPUTATION_PER_KILL` | int | `5` |
| `REWARDTYPE_PAYLOAD_ESCORT` | int | `6` |
| `REWARDTYPE_ETERNAL_BLACKLIGHT` | int | `7` |
| `REWARDTYPE_TIERED_ARENA_REPUTATION` | int | `8` |
| `REWARDTYPE_ROGUELITE_ASTRAL_ASCENSION` | int | `9` |
| `REWARDTYPE_WORLD_BOSS_EVENT` | int | `10` |
| `REWARDTYPE_WORLD_BOSS_DAILY` | int | `11` |
| `REWARDTYPE__MAX` | int | `12` |

<a id="eventsummaryscorecommand"></a>
### EventSummaryScoreCommand

| | |
|---|---|
| id | `-5893` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [UpdateEventSummaryScoreCommand](commands.md#updateeventsummaryscorecommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `score` | float64 BE (8 байт) | number |  |  |
| 2 | `factionModule` | модуль: int16 id + поля (0 — null) | factionmodule |  | [FactionModule](modules.md#factionmodule) |

<a id="eventunityclientrewardquestcommand"></a>
### EventUnityClientRewardQuestCommand

| | |
|---|---|
| id | `-10710` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `nowQuests` | модуль: int16 id + поля (0 — null) | eventquestlistcommand |  | [EventQuestListCommand](commands.md#eventquestlistcommand) |
| 2 | `beforeQuests` | массив модулей: длина u8, у каждого int16 id + поля | vector.<eventquestlistcommand> |  | элементы — [EventQuestListCommand](commands.md#eventquestlistcommand) или наследники |
| 3 | `afterQuests` | массив модулей: длина u8, у каждого int16 id + поля | vector.<eventquestlistcommand> |  | элементы — [EventQuestListCommand](commands.md#eventquestlistcommand) или наследники |

<a id="eventupdatecommand"></a>
### EventUpdateCommand

| | |
|---|---|
| id | `31783` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 32 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `timestamp` | float64 BE (8 байт) | number |  |  |
| 2 | `utcTimeOffset` | int32 BE (4 байта) | int | rotl 8 |  |
| 3 | `activeCommands` | массив модулей: длина u8, у каждого int16 id + поля | vector.<eventmodule> |  | элементы — [EventModule](modules.md#eventmodule) или наследники |

<a id="evoucherhistoryinfocommand"></a>
### EvoucherHistoryInfoCommand

| | |
|---|---|
| id | `-16541` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [EvoucherHistoryListCommand](commands.md#evoucherhistorylistcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `redeemDate` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `code` | строка: u16 длина + UTF-8 | string |  |  |
| 3 | `description` | строка: u16 длина + UTF-8 | string |  |  |
| 4 | `itemType` | строка: u16 длина + UTF-8 | string |  |  |
| 5 | `amount` | int32 BE (4 байта) | int | rotl 1 |  |

<a id="evoucherhistorylistcommand"></a>
### EvoucherHistoryListCommand

| | |
|---|---|
| id | `-4082` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `list` | массив модулей: длина u8, у каждого int16 id + поля | vector.<evoucherhistoryinfocommand> |  | элементы — [EvoucherHistoryInfoCommand](commands.md#evoucherhistoryinfocommand) или наследники |

<a id="exchangeshopcommand"></a>
### ExchangeShopCommand

| | |
|---|---|
| id | `17924` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `isVIP` | bool (1 байт: 0/1) | boolean |  |  |
| 2 | `assets` | массив модулей: длина u8, у каждого int16 id + поля | vector.<inventoryitemmodule> |  | элементы — [InventoryItemModule](modules.md#inventoryitemmodule) или наследники |
| 3 | `shopId` | строка: u16 длина + UTF-8 | string |  |  |
| 4 | `items` | массив модулей: длина u8, у каждого int16 id + поля | vector.<exchangesshopitem> |  | элементы — [ExchangesShopItem](other.md#exchangesshopitem) или наследники |
| 5 | `isVIPShop` | bool (1 байт: 0/1) | boolean |  |  |
| 6 | `eventName` | строка: u16 длина + UTF-8 | string |  |  |
| 7 | `vipEndSeconds` | float64 BE (8 байт) | number |  |  |

<a id="expeditionbuyticketcommand"></a>
### ExpeditionBuyTicketCommand

| | |
|---|---|
| id | `-4078` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `result` | bool (1 байт: 0/1) | boolean |  |  |
| 2 | `stack` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |

<a id="expeditionclearancetimecommand"></a>
### ExpeditionClearanceTimeCommand

| | |
|---|---|
| id | `9612` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [ExpeditionInfoCommand](commands.md#expeditioninfocommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `seconds` | int32 BE (4 байта) | int | rotl 19 |  |
| 2 | `userName` | строка: u16 длина + UTF-8 | string |  |  |
| 3 | `shipLootId` | строка: u16 длина + UTF-8 | string |  |  |
| 4 | `userId` | int32 BE (4 байта) | int | rotl 20 |  |
| 5 | `faction` | модуль: int16 id + поля (0 — null) | factionmodule |  | [FactionModule](modules.md#factionmodule) |

<a id="expeditioninfocommand"></a>
### ExpeditionInfoCommand

| | |
|---|---|
| id | `1486` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `conditionNpcId` | int32 BE (4 байта) | int | rotl 28 |  |
| 2 | `failureCondition` | строка: u16 длина + UTF-8 | string |  |  |
| 3 | `rankRewards` | массив модулей: длина u8, у каждого int16 id + поля | vector.<rankrewardcommand> |  | элементы — [RankRewardCommand](commands.md#rankrewardcommand) или наследники |
| 4 | `expeditionClearanceTimeCommand` | модуль: int16 id + поля (0 — null) | expeditionclearancetimecommand |  | [ExpeditionClearanceTimeCommand](commands.md#expeditionclearancetimecommand) |
| 5 | `normalRewards` | массив модулей: длина u8, у каждого int16 id + поля | vector.<expeditionrewardcommand> |  | элементы — [ExpeditionRewardCommand](commands.md#expeditionrewardcommand) или наследники |
| 6 | `victoryCondition` | строка: u16 длина + UTF-8 | string |  |  |
| 7 | `firstRewards` | массив модулей: длина u8, у каждого int16 id + поля | vector.<expeditionrewardcommand> |  | элементы — [ExpeditionRewardCommand](commands.md#expeditionrewardcommand) или наследники |
| 8 | `ranks` | массив модулей: длина u8, у каждого int16 id + поля | vector.<expeditionrankuserinfocommand> |  | элементы — [ExpeditionRankUserInfoCommand](commands.md#expeditionrankuserinfocommand) или наследники |
| 9 | `maxLevel` | int32 BE (4 байта) | int | rotl 18 |  |
| 10 | `eventEndTime` | строка: u16 длина + UTF-8 | string |  |  |
| 11 | `keyCount` | int32 BE (4 байта) | int | rotl 3 |  |
| 12 | `myRank` | int32 BE (4 байта) | int | rotl 20 |  |
| 13 | `timeLimit` | int32 BE (4 байта) | int | rotl 20 |  |
| 14 | `curLevel` | int32 BE (4 байта) | int | rotl 19 |  |
| 15 | `popup` | bool (1 байт: 0/1) | boolean |  |  |

<a id="expeditionjumplevelinfocommand"></a>
### ExpeditionJumpLevelInfoCommand

| | |
|---|---|
| id | `24052` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `levels` | массив: длина u8, элементы int32 BE (4 байта) | vector.<int> | rotl 16 |  |
| 2 | `costs` | массив: длина u8, элементы int32 BE (4 байта) | vector.<int> | rotl 10 |  |

<a id="expeditionjumptargetlevelcommand"></a>
### ExpeditionJumpTargetLevelCommand

| | |
|---|---|
| id | `5565` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `stack` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |
| 2 | `result` | bool (1 байт: 0/1) | boolean |  |  |

<a id="expeditionrankuserinfocommand"></a>
### ExpeditionRankUserInfoCommand

| | |
|---|---|
| id | `-30193` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [ExpeditionInfoCommand](commands.md#expeditioninfocommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `curLevel` | int32 BE (4 байта) | int | rotl 19 |  |
| 2 | `clearanceTime` | int32 BE (4 байта) | int | rotl 9 |  |
| 3 | `userName` | строка: u16 длина + UTF-8 | string |  |  |
| 4 | `rank` | int32 BE (4 байта) | int | rotl 4 |  |
| 5 | `userId` | int32 BE (4 байта) | int | rotl 14 |  |

<a id="expeditionrewardcommand"></a>
### ExpeditionRewardCommand

| | |
|---|---|
| id | `-7477` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [ExpeditionInfoCommand](commands.md#expeditioninfocommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `amount` | int32 BE (4 байта) | int | rotl 24 |  |
| 2 | `lootId` | строка: u16 длина + UTF-8 | string |  |  |

<a id="expeditionselectedshiplistcommand"></a>
### ExpeditionSelectedShipListCommand

| | |
|---|---|
| id | `-9684` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `shipCommands` | массив модулей: длина u8, у каждого int16 id + поля | vector.<expeditionshipcommand> |  | элементы — [ExpeditionShipCommand](commands.md#expeditionshipcommand) или наследники |
| 2 | `selectedHangarId` | int32 BE (4 байта) | int | rotl 31 |  |

<a id="expeditionselectshipcommand"></a>
### ExpeditionSelectShipCommand

| | |
|---|---|
| id | `13893` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `result` | bool (1 байт: 0/1) | boolean |  |  |
| 2 | `stack` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |

<a id="expeditionshipcommand"></a>
### ExpeditionShipCommand

| | |
|---|---|
| id | `-24404` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [ExpeditionSelectedShipListCommand](commands.md#expeditionselectedshiplistcommand), [ExpeditionShipListCommand](commands.md#expeditionshiplistcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `hp` | int32 BE (4 байта) | int | rotl 27 |  |
| 2 | `shield` | int32 BE (4 байта) | int | rotl 6 |  |
| 3 | `maxNano` | int32 BE (4 байта) | int | rotl 23 |  |
| 4 | `destroyed` | bool (1 байт: 0/1) | boolean |  |  |
| 5 | `nano` | int32 BE (4 байта) | int | rotl 12 |  |
| 6 | `maxHp` | int32 BE (4 байта) | int | rotl 26 |  |
| 7 | `lootId` | строка: u16 длина + UTF-8 | string |  |  |
| 8 | `rockets` | int32 BE (4 байта) | int | rotl 3 |  |
| 9 | `lasers` | int32 BE (4 байта) | int | rotl 13 |  |
| 10 | `maxShield` | int32 BE (4 байта) | int | rotl 13 |  |
| 11 | `generators` | int32 BE (4 байта) | int | rotl 13 |  |
| 12 | `extras` | int32 BE (4 байта) | int | rotl 10 |  |
| 13 | `hangarId` | float64 BE (8 байт) | number |  |  |
| 14 | `modules` | int32 BE (4 байта) | int | rotl 23 |  |

<a id="expeditionshiplistcommand"></a>
### ExpeditionShipListCommand

| | |
|---|---|
| id | `13721` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `shipCommands` | массив модулей: длина u8, у каждого int16 id + поля | vector.<expeditionshipcommand> |  | элементы — [ExpeditionShipCommand](commands.md#expeditionshipcommand) или наследники |

<a id="expeditionshowuicommand"></a>
### ExpeditionShowUiCommand

| | |
|---|---|
| id | `-5642` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `param0` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `type` | int16 BE (2 байта) | short |  |  |
| 3 | `param1` | строка: u16 длина + UTF-8 | string |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `UITYPE_NONE` | int | `0` |
| `UITYPE_TICKET` | int | `1` |
| `UITYPE_RESET` | int | `2` |
| `UITYPE_CLEAR_SHIP` | int | `3` |
| `UITYPE_CLEAR_ACTIVATE_SHIP` | int | `4` |
| `UITYPE_LEAVE` | int | `5` |
| `UITYPE_SELECT_ERR` | int | `6` |
| `UITYPE__MAX` | int | `7` |

<a id="expeditionstartinstancecommand"></a>
### ExpeditionStartInstanceCommand

| | |
|---|---|
| id | `28780` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `seconds` | int32 BE (4 байта) | int | rotl 23 |  |

<a id="extrainfocommand"></a>
### ExtraInfoCommand

| | |
|---|---|
| id | `56` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `droneCPU` | int32 BE (4 байта) | int | rotl 19 |  |
| 2 | `diploCPU` | int32 BE (4 байта) | int | rotl 21 |  |
| 3 | `jumpCPU` | int32 BE (4 байта) | int | rotl 26 |  |
| 4 | `ammoCPU` | int32 BE (4 байта) | int | rotl 11 |  |
| 5 | `smartBomb` | int32 BE (4 байта) | int | rotl 10 |  |
| 6 | `instaShield` | int32 BE (4 байта) | int | rotl 30 |  |
| 7 | `mineTurbo` | int32 BE (4 байта) | int | rotl 16 |  |
| 8 | `aimCPU` | int32 BE (4 байта) | int | rotl 29 |  |
| 9 | `arolCPU` | int32 BE (4 байта) | int | rotl 8 |  |
| 10 | `cloakCPU` | int32 BE (4 байта) | int | rotl 21 |  |
| 11 | `autoRlCPU` | int32 BE (4 байта) | int | rotl 16 |  |
| 12 | `rocketBuyCPU` | int32 BE (4 байта) | int | rotl 1 |  |
| 13 | `specialJumpCPU` | int32 BE (4 байта) | int | rotl 28 |  |

<a id="factioninfluenceupdatecommand"></a>
### FactionInfluenceUpdateCommand

| | |
|---|---|
| id | `25325` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| наследники | [DominationFactionInfluenceUpdateCommand](commands.md#dominationfactioninfluenceupdatecommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `eicScore` | float64 BE (8 байт) | number |  |  |
| 2 | `mmoScore` | float64 BE (8 байт) | number |  |  |
| 3 | `vruScore` | float64 BE (8 байт) | number |  |  |

<a id="foundclancommand"></a>
### FoundClanCommand

| | |
|---|---|
| id | `17704` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `clanId` | int32 BE (4 байта) | int | rotl 14 |  |
| 2 | `errorMsg` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |
| 3 | `success` | bool (1 байт: 0/1) | boolean |  |  |

<a id="frozenlabyrinthinfocommand"></a>
### FrozenLabyrinthInfoCommand

| | |
|---|---|
| id | `28256` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `timeInfo` | модуль: int16 id + поля (0 — null) | frozenlabyrinthtimeinfocommand |  | [FrozenLabyrinthTimeInfoCommand](commands.md#frozenlabyrinthtimeinfocommand) |
| 2 | `rankInfo` | модуль: int16 id + поля (0 — null) | frozenlabyrinthrankinfocommand |  | [FrozenLabyrinthRankInfoCommand](commands.md#frozenlabyrinthrankinfocommand) |
| 3 | `labyrinthKeys` | int32 BE (4 байта) | int | rotl 1 |  |

<a id="frozenlabyrinthkeyinfocommand"></a>
### FrozenLabyrinthKeyInfoCommand

| | |
|---|---|
| id | `-6943` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `labyrinthKeys` | int32 BE (4 байта) | int | rotl 29 |  |

<a id="frozenlabyrinthrankinfocommand"></a>
### FrozenLabyrinthRankInfoCommand

| | |
|---|---|
| id | `-8577` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [FrozenLabyrinthInfoCommand](commands.md#frozenlabyrinthinfocommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `topRankers` | массив модулей: длина u8, у каждого int16 id + поля | vector.<frozenlabyrinthrankmodule> |  | элементы — [FrozenLabyrinthRankModule](modules.md#frozenlabyrinthrankmodule) или наследники |
| 2 | `myRank` | модуль: int16 id + поля (0 — null) | frozenlabyrinthrankmodule |  | [FrozenLabyrinthRankModule](modules.md#frozenlabyrinthrankmodule) |

<a id="frozenlabyrinthsynkinfocommand"></a>
### FrozenLabyrinthSynkInfoCommand

| | |
|---|---|
| id | `-17725` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `isGateActive` | bool (1 байт: 0/1) | boolean |  |  |
| 2 | `respawnInSeconds` | float64 BE (8 байт) | number |  |  |
| 3 | `mapName` | строка: u16 длина + UTF-8 | string |  |  |
| 4 | `zone` | int32 BE (4 байта) | int | rotl 23 |  |

<a id="frozenlabyrinthtimeinfocommand"></a>
### FrozenLabyrinthTimeInfoCommand

| | |
|---|---|
| id | `-15933` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [FrozenLabyrinthInfoCommand](commands.md#frozenlabyrinthinfocommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `timeToNextLabyrinth` | float64 BE (8 байт) | number |  |  |
| 2 | `timeToEndLabyrinth` | float64 BE (8 байт) | number |  |  |

<a id="frozenlabyrinthtoprankerinfocommand"></a>
### FrozenLabyrinthTopRankerInfoCommand

| | |
|---|---|
| id | `27827` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `topRankers` | массив модулей: длина u8, у каждого int16 id + поля | vector.<frozenlabyrinthrankmodule> |  | элементы — [FrozenLabyrinthRankModule](modules.md#frozenlabyrinthrankmodule) или наследники |

<a id="galaxygatebuilderbuylifecommand"></a>
### GalaxyGateBuilderBuyLifeCommand

| | |
|---|---|
| id | `17816` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | `World` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `samples` | float64 BE (8 байт) | number |  |  |
| 2 | `multiplier` | int8 (1 байт) | byte |  |  |
| 3 | `lifePrice` | int32 BE (4 байта) | int | rotl 23 |  |
| 4 | `livesLeft` | int32 BE (4 байта) | int | rotl 16 |  |
| 5 | `errorCode` | int16 BE (2 байта) | short |  |  |
| 6 | `gateMode` | строка: u16 длина + UTF-8 | string |  |  |
| 7 | `gateId` | int8 (1 байт) | byte | rotl 7 |  |
| 8 | `money` | float64 BE (8 байт) | number |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `ERRORCODE_NONE` | int | `0` |
| `ERRORCODE_NOT_ENOUGH_MONEY` | int | `1` |
| `ERRORCODE_UNCLASSIFIED_ERROR` | int | `2` |
| `ERRORCODE__MAX` | int | `3` |

<a id="galaxygatebuildergatecompletecommand"></a>
### GalaxyGateBuilderGateCompleteCommand

| | |
|---|---|
| id | `7562` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | `World`, `WorldSnapshot` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `currPart` | int16 BE (2 байта) | short |  |  |
| 2 | `gateId` | int8 (1 байт) | byte | rotl 7 |  |

<a id="galaxygatebuildergatelifelostcommand"></a>
### GalaxyGateBuilderGateLifeLostCommand

| | |
|---|---|
| id | `-10508` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | `World` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `gateId` | int8 (1 байт) | byte | rotl 5 |  |
| 2 | `livesLeft` | int32 BE (4 байта) | int | rotl 9 |  |

<a id="galaxygatebuildergatewaveupdatecommand"></a>
### GalaxyGateBuilderGateWaveUpdateCommand

| | |
|---|---|
| id | `30382` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | `World` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `currWave` | int16 BE (2 байта) | short | rotl 14 |  |
| 2 | `gateId` | int8 (1 байт) | byte | rotl 1 |  |

<a id="galaxygatebuildergetgatepartscommand"></a>
### GalaxyGateBuilderGetGatePartsCommand

| | |
|---|---|
| id | `16605` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 28 |
| в коде бота | `World` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `gateId` | int8 (1 байт) | byte | rotl 6 |  |
| 2 | `gatePartIds` | массив: длина int16, элементы int16 BE (2 байта) | vector.<int> | rotl 14 |  |
| 3 | `errorCode` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `ERRORCODE_NONE` | int | `0` |
| `ERRORCODE_UNCLASSIFIED_ERROR` | int | `1` |
| `ERRORCODE__MAX` | int | `2` |

<a id="galaxygatebuilderinfocommand"></a>
### GalaxyGateBuilderInfoCommand

| | |
|---|---|
| id | `24186` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 14 |
| в коде бота | `World` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `gates` | массив модулей: длина u8, у каждого int16 id + поля | vector.<galaxygatebuildergatemodule> |  | элементы — [GalaxyGateBuilderGateModule](modules.md#galaxygatebuildergatemodule) или наследники |
| 2 | `spinOnSale` | bool (1 байт: 0/1) | boolean |  |  |
| 3 | `samples` | float64 BE (8 байт) | number |  |  |
| 4 | `money` | float64 BE (8 байт) | number |  |  |
| 5 | `bonusRewardsDay` | bool (1 байт: 0/1) | boolean |  |  |
| 6 | `spinAmounts` | массив: длина u8, элементы int8 (1 байт) | vector.<int> | rotl 5 |  |
| 7 | `spinamount_selected` | int8 (1 байт) | byte | rotl 1 |  |
| 8 | `galaxyGateDay` | bool (1 байт: 0/1) | boolean |  |  |
| 9 | `energy_cost` | int16 BE (2 байта) | short | rotl 3 |  |

<a id="galaxygatebuildermultienergycommand"></a>
### GalaxyGateBuilderMultiEnergyCommand

| | |
|---|---|
| id | `-26669` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 22 |
| в коде бота | `World` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `errorCode` | int16 BE (2 байта) | short |  |  |
| 2 | `items` | массив модулей: длина u8, у каждого int16 id + поля | vector.<galaxygatebuilderitemmodule> |  | элементы — [GalaxyGateBuilderItemModule](modules.md#galaxygatebuilderitemmodule) или наследники |
| 3 | `spinamount_selected` | int8 (1 байт) | byte | rotl 7 |  |
| 4 | `money` | float64 BE (8 байт) | number |  |  |
| 5 | `gatePartIds` | массив: длина int16, элементы int16 BE (2 байта) | vector.<int> | rotl 6 |  |
| 6 | `gateMode` | строка: u16 длина + UTF-8 | string |  |  |
| 7 | `multiplier` | int8 (1 байт) | byte | rotl 5 |  |
| 8 | `samples` | float64 BE (8 байт) | number |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `ERRORCODE_NONE` | int | `0` |
| `ERRORCODE_NOT_ENOUGH_MONEY` | int | `1` |
| `ERRORCODE_UNCLASSIFIED_ERROR` | int | `2` |
| `ERRORCODE__MAX` | int | `3` |

<a id="galaxygatebuildersetupgatecommand"></a>
### GalaxyGateBuilderSetupGateCommand

| | |
|---|---|
| id | `-6898` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 2 |
| в коде бота | `World` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `errorCode` | int16 BE (2 байта) | short |  |  |
| 2 | `id` | int8 (1 байт) | byte |  |  |
| 3 | `lifePrice` | int32 BE (4 байта) | int | rotl 17 |  |
| 4 | `livesLeft` | int32 BE (4 байта) | int | rotl 17 |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `ERRORCODE_NONE` | int | `0` |
| `ERRORCODE_UNCLASSIFIED_ERROR` | int | `1` |
| `ERRORCODE__MAX` | int | `2` |

<a id="getnamflagcommand"></a>
### GetNamFlagCommand

| | |
|---|---|
| id | `10773` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `open` | bool (1 байт: 0/1) | boolean |  |  |

<a id="groupclosecommand"></a>
### GroupCloseCommand

| | |
|---|---|
| id | `23912` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 1 |
| в коде бота | `World` (разбирает) |

Тело пустое: на проводе только `id:int16`.

<a id="grouperrorcommand"></a>
### GroupErrorCommand

| | |
|---|---|
| id | `-7909` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `type` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `ERRORTYPE_PING_FAILED` | int | `0` |
| `ERRORTYPE_NO_GROUP` | int | `1` |
| `ERRORTYPE_FOLLOW_FAILED` | int | `2` |
| `ERRORTYPE_NO_INVITATION` | int | `3` |
| `ERRORTYPE__MAX` | int | `4` |

<a id="groupinitializationcommand"></a>
### GroupInitializationCommand

| | |
|---|---|
| id | `28888` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 1 |
| в коде бота | `World` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `id` | int32 BE (4 байта) | int | rotl 12 |  |
| 2 | `invitationMode` | модуль: int16 id + поля (0 — null) | invitationmodemodule |  | [InvitationModeModule](modules.md#invitationmodemodule) |
| 3 | `leaderId` | int32 BE (4 байта) | int | rotl 15 |  |
| 4 | `members` | массив модулей: длина u8, у каждого int16 id + поля | vector.<groupmemberinitializationcommand> |  | элементы — [GroupMemberInitializationCommand](commands.md#groupmemberinitializationcommand) или наследники |
| 5 | `maxSize` | int32 BE (4 байта) | int | rotl 18 |  |

<a id="groupmemberinitializationcommand"></a>
### GroupMemberInitializationCommand

| | |
|---|---|
| id | `-12192` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [GroupInitializationCommand](commands.md#groupinitializationcommand) |
| в записях сессий | не встречался |
| в коде бота | `World` |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `name` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `cloaked` | bool (1 байт: 0/1) | boolean |  |  |
| 3 | `loggedOut` | bool (1 байт: 0/1) | boolean |  |  |
| 4 | `location` | модуль: int16 id + поля (0 — null) | locationmodule |  | [LocationModule](modules.md#locationmodule) |
| 5 | `level` | int32 BE (4 байта) | int | rotl 21 |  |
| 6 | `clan` | модуль: int16 id + поля (0 — null) | clanmodule |  | [ClanModule](modules.md#clanmodule) |
| 7 | `active` | bool (1 байт: 0/1) | boolean |  |  |
| 8 | `faction` | модуль: int16 id + поля (0 — null) | factionmodule |  | [FactionModule](modules.md#factionmodule) |
| 9 | `blockingInvitations` | bool (1 байт: 0/1) | boolean |  |  |
| 10 | `raidGateGameStage` | модуль: int16 id + поля (0 — null) | raidgategamestagemodule |  | [RaidGateGameStageModule](modules.md#raidgategamestagemodule) |
| 11 | `target` | модуль: int16 id + поля (0 — null) | targetmodule |  | [TargetModule](modules.md#targetmodule) |
| 12 | `health` | модуль: int16 id + поля (0 — null) | healthmodule |  | [HealthModule](modules.md#healthmodule) |
| 13 | `inFight` | bool (1 байт: 0/1) | boolean |  |  |
| 14 | `id` | int32 BE (4 байта) | int | rotl 22 |  |
| 15 | `shipIcon` | модуль: int16 id + поля (0 — null) | shipiconmodule |  | [ShipIconModule](modules.md#shipiconmodule) |

<a id="groupmemberupdatecommand"></a>
### GroupMemberUpdateCommand

| | |
|---|---|
| id | `-9296` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 51 |
| в коде бота | `World` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `playerId` | int32 BE (4 байта) | int | rotl 23 |  |
| 2 | `updates` | массив модулей: длина u8, у каждого int16 id + поля | vector.<playerattributemodule> |  | элементы — [PlayerAttributeModule](modules.md#playerattributemodule) или наследники |

<a id="halloffamedatacommand"></a>
### HallOfFameDataCommand

| | |
|---|---|
| id | `28125` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [HallOfFameDataListCommand](commands.md#halloffamedatalistcommand), [HallOfFamePages](other.md#halloffamepages), [HallOfFameTopDataListCommand](commands.md#halloffametopdatalistcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `value` | float64 BE (8 байт) | number |  |  |
| 2 | `time` | строка: u16 длина + UTF-8 | string |  |  |
| 3 | `rank` | int32 BE (4 байта) | int | rotl 4 |  |
| 4 | `points` | float64 BE (8 байт) | number |  |  |
| 5 | `userName` | строка: u16 длина + UTF-8 | string |  |  |
| 6 | `userId` | float64 BE (8 байт) | number |  |  |

<a id="halloffamedatalistcommand"></a>
### HallOfFameDataListCommand

| | |
|---|---|
| id | `-20502` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `pages` | массив модулей: длина u8, у каждого int16 id + поля | vector.<halloffamepages> |  | элементы — [HallOfFamePages](other.md#halloffamepages) или наследники |
| 2 | `dataList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<halloffamedatacommand> |  | элементы — [HallOfFameDataCommand](commands.md#halloffamedatacommand) или наследники |
| 3 | `myList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<halloffamedatacommand> |  | элементы — [HallOfFameDataCommand](commands.md#halloffamedatacommand) или наследники |
| 4 | `type` | int16 BE (2 байта) | short |  |  |

<a id="halloffametopdatalistcommand"></a>
### HallOfFameTopDataListCommand

| | |
|---|---|
| id | `14817` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `type` | int16 BE (2 байта) | short |  |  |
| 2 | `pages` | массив модулей: длина u8, у каждого int16 id + поля | vector.<halloffamepages> |  | элементы — [HallOfFamePages](other.md#halloffamepages) или наследники |
| 3 | `myRankingPoints` | модуль: int16 id + поля (0 — null) | halloffamerankingpoints |  | [HallOfFameRankingPoints](other.md#halloffamerankingpoints) |
| 4 | `allRankList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<halloffamedatacommand> |  | элементы — [HallOfFameDataCommand](commands.md#halloffamedatacommand) или наследники |
| 5 | `myRankList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<halloffamedatacommand> |  | элементы — [HallOfFameDataCommand](commands.md#halloffamedatacommand) или наследники |

<a id="hangarshipactivateshipcommand"></a>
### HangarShipActivateShipCommand

| | |
|---|---|
| id | `-25723` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `successMessage` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |
| 2 | `result` | int32 BE (4 байта) | int | rotl 22 |  |
| 3 | `currentShipLootId` | строка: u16 длина + UTF-8 | string |  |  |
| 4 | `errorMessage` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |

<a id="hangarshipautobuycpuammocommand"></a>
### HangarShipAutoBuyCpuAmmoCommand

| | |
|---|---|
| id | `-25256` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `ammoLootId` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `cpuItemId` | float64 BE (8 байт) | number |  |  |
| 3 | `errorMessage` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |
| 4 | `result` | int32 BE (4 байта) | int | rotl 27 |  |

<a id="hangarshipbriefcommand"></a>
### HangarShipBriefCommand

| | |
|---|---|
| id | `28648` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [HangarShipsCommand](commands.md#hangarshipscommand) |
| в записях сессий | не встречался |
| в коде бота | `CannonCare` |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `lootId` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `shipId` | float64 BE (8 байт) | number |  |  |
| 3 | `isActive` | bool (1 байт: 0/1) | boolean |  |  |
| 4 | `isFavorite` | bool (1 байт: 0/1) | boolean |  |  |

<a id="hangarshipchangeshipmodelcommand"></a>
### HangarShipChangeShipModelCommand

| | |
|---|---|
| id | `10795` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `resultId` | int32 BE (4 байта) | int | rotl 2 |  |
| 2 | `errorMessage` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |

<a id="hangarshipclearconfigcommand"></a>
### HangarShipClearConfigCommand

| | |
|---|---|
| id | `-26032` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `resultId` | int32 BE (4 байта) | int | rotl 1 |  |
| 2 | `errorMessage` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |

<a id="hangarshipdetailcommand"></a>
### HangarShipDetailCommand

| | |
|---|---|
| id | `-21504` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `shieldGenerators` | int32 BE (4 байта) | int | rotl 11 |  |
| 2 | `shield` | int32 BE (4 байта) | int | rotl 12 |  |
| 3 | `speedGenerators` | int32 BE (4 байта) | int | rotl 16 |  |
| 4 | `laserAmmo` | float64 BE (8 байт) | number |  |  |
| 5 | `isActive` | bool (1 байт: 0/1) | boolean |  |  |
| 6 | `hp` | int32 BE (4 байта) | int | rotl 3 |  |
| 7 | `maxHp` | int32 BE (4 байта) | int | rotl 3 |  |
| 8 | `hull` | int32 BE (4 байта) | int | rotl 31 |  |
| 9 | `laserCount` | int32 BE (4 байта) | int | rotl 25 |  |
| 10 | `designList` | массив: длина u8, элементы строка: u16 длина + UTF-8 | vector.<string> |  |  |
| 11 | `maxSpeed` | int32 BE (4 байта) | int | rotl 2 |  |
| 12 | `lootId` | строка: u16 длина + UTF-8 | string |  |  |
| 13 | `upgradeModuleCount` | int32 BE (4 байта) | int | rotl 20 |  |
| 14 | `repairVouchers` | int32 BE (4 байта) | int | rotl 26 |  |
| 15 | `isFavorite` | bool (1 байт: 0/1) | boolean |  |  |
| 16 | `curDesignLootId` | строка: u16 длина + UTF-8 | string |  |  |
| 17 | `maxNano` | int32 BE (4 байта) | int | rotl 16 |  |
| 18 | `nano` | int32 BE (4 байта) | int | rotl 29 |  |
| 19 | `shipId` | float64 BE (8 байт) | number |  |  |
| 20 | `rockets` | int32 BE (4 байта) | int | rotl 12 |  |

<a id="hangarshipequipmentcommand"></a>
### HangarShipEquipmentCommand

| | |
|---|---|
| id | `20640` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 59 |
| в коде бота | `CannonCare`, `GameHangar` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `droneConfigs` | массив модулей: длина u8, у каждого int16 id + поля | vector.<hangardroneequipmentmsg> |  | элементы — [HangarDroneEquipmentMsg](other.md#hangardroneequipmentmsg) или наследники |
| 2 | `currentConfigId` | int32 BE (4 байта) | int | rotl 26 |  |
| 3 | `shipId` | float64 BE (8 байт) | number |  |  |
| 4 | `shipConfigs` | массив модулей: длина u8, у каждого int16 id + поля | vector.<hangarshipequipmentmsg> |  | элементы — [HangarShipEquipmentMsg](other.md#hangarshipequipmentmsg) или наследники |
| 5 | `lootId` | строка: u16 длина + UTF-8 | string |  |  |
| 6 | `petConfigs` | массив модулей: длина u8, у каждого int16 id + поля | vector.<hangarpetequipmentmsg> |  | элементы — [HangarPetEquipmentMsg](other.md#hangarpetequipmentmsg) или наследники |
| 7 | `extrasSlotsSize2` | int32 BE (4 байта) | int | rotl 18 |  |
| 8 | `extrasSlotsSize1` | int32 BE (4 байта) | int | rotl 2 |  |
| 9 | `hangarId` | float64 BE (8 байт) | number |  |  |

<a id="hangarshipfavouritecommand"></a>
### HangarShipFavouriteCommand

| | |
|---|---|
| id | `14267` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `resultId` | int8 (1 байт) | byte | rotl 7 |  |
| 2 | `errorMessage` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |

<a id="hangarshipimportconfigcommand"></a>
### HangarShipImportConfigCommand

| | |
|---|---|
| id | `-31897` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `shipId` | float64 BE (8 байт) | number |  |  |
| 2 | `resultId` | int32 BE (4 байта) | int | rotl 18 |  |
| 3 | `errorMessage` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |

<a id="hangarshiploadconfigcommand"></a>
### HangarShipLoadConfigCommand

| | |
|---|---|
| id | `29222` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `description` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |
| 2 | `resultId` | int32 BE (4 байта) | int | rotl 25 |  |
| 3 | `title` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |

<a id="hangarshipmoveitemscommand"></a>
### HangarShipMoveItemsCommand

| | |
|---|---|
| id | `2700` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 15 |
| в коде бота | `CannonCare`, `GameHangar` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `errorMessage` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |
| 2 | `result` | int32 BE (4 байта) | int | rotl 3 |  |

<a id="hangarshiprenamepetcommand"></a>
### HangarShipRenamePetCommand

| | |
|---|---|
| id | `17453` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `resultId` | int32 BE (4 байта) | int | rotl 14 |  |
| 2 | `errorMessage` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |
| 3 | `newName` | строка: u16 длина + UTF-8 | string |  |  |

<a id="hangarshiprepairdronecommand"></a>
### HangarShipRepairDroneCommand

| | |
|---|---|
| id | `-23954` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `damage` | float32 BE (4 байта) | number |  |  |
| 2 | `shildEffect` | float32 BE (4 байта) | number |  |  |
| 3 | `resultId` | int32 BE (4 байта) | int | rotl 4 |  |
| 4 | `level` | int32 BE (4 байта) | int | rotl 2 |  |
| 5 | `weaponEffect` | float32 BE (4 байта) | number |  |  |
| 6 | `droneId` | float64 BE (8 байт) | number |  |  |
| 7 | `drones` | массив модулей: длина u8, у каждого int16 id + поля | vector.<hangarshipdroneview> |  | элементы — [HangarShipDroneView](other.md#hangarshipdroneview) или наследники |
| 8 | `errorMessage` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |

<a id="hangarshiprepairmodulecommand"></a>
### HangarShipRepairModuleCommand

| | |
|---|---|
| id | `-28291` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `errorMessage` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |
| 2 | `resultId` | int32 BE (4 байта) | int | rotl 26 |  |
| 3 | `currentHitPoints` | int32 BE (4 байта) | int | rotl 3 |  |
| 4 | `itemId` | float64 BE (8 байт) | number |  |  |
| 5 | `maxHitPoints` | int32 BE (4 байта) | int | rotl 10 |  |

<a id="hangarshipsaveconfigcommand"></a>
### HangarShipSaveConfigCommand

| | |
|---|---|
| id | `-11364` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `title` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |
| 2 | `description` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |
| 3 | `resultId` | int32 BE (4 байта) | int | rotl 25 |  |

<a id="hangarshipscommand"></a>
### HangarShipsCommand

| | |
|---|---|
| id | `-29480` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 50 |
| в коде бота | `CannonCare`, `GameHangar` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `drones` | массив модулей: длина u8, у каждого int16 id + поля | vector.<hangarshipdroneview> |  | элементы — [HangarShipDroneView](other.md#hangarshipdroneview) или наследники |
| 2 | `allDesignPack` | массив модулей: длина u8, у каждого int16 id + поля | vector.<shipdesignpack> |  | элементы — [ShipDesignPack](other.md#shipdesignpack) или наследники |
| 3 | `ships` | массив модулей: длина u8, у каждого int16 id + поля | vector.<hangarshipbriefcommand> |  | элементы — [HangarShipBriefCommand](commands.md#hangarshipbriefcommand) или наследники |
| 4 | `petView` | модуль: int16 id + поля (0 — null) | hangarshippetview |  | [HangarShipPetView](other.md#hangarshippetview) |
| 5 | `items` | массив модулей: длина u8, у каждого int16 id + поля | vector.<inventoryitempack> |  | элементы — [InventoryItemPack](other.md#inventoryitempack) или наследники |

<a id="hangarshipselldronecommand"></a>
### HangarShipSellDroneCommand

| | |
|---|---|
| id | `-3562` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `drones` | массив модулей: длина u8, у каждого int16 id + поля | vector.<hangarshipdroneview> |  | элементы — [HangarShipDroneView](other.md#hangarshipdroneview) или наследники |
| 2 | `errorMessage` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |
| 3 | `resultId` | int32 BE (4 байта) | int | rotl 16 |  |

<a id="hangarshipsellitemcommand"></a>
### HangarShipSellItemCommand

| | |
|---|---|
| id | `-30625` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `errorMessage` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |
| 2 | `resultId` | int32 BE (4 байта) | int | rotl 20 |  |

<a id="hangarshipunlockslotcommand"></a>
### HangarShipUnlockSlotCommand

| | |
|---|---|
| id | `-6461` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `nextProtocolsSlotUridium` | int32 BE (4 байта) | int | rotl 8 |  |
| 2 | `nextGeneratorSlotUridium` | int32 BE (4 байта) | int | rotl 31 |  |
| 3 | `resultId` | int32 BE (4 байта) | int | rotl 2 |  |
| 4 | `nextGearsSlotUridium` | int32 BE (4 байта) | int | rotl 6 |  |
| 5 | `nextHeatSlotUridium` | int32 BE (4 байта) | int | rotl 27 |  |
| 6 | `errorMessage` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |
| 7 | `nextLasersSlotUridium` | int32 BE (4 байта) | int | rotl 31 |  |

<a id="healbeamcommand"></a>
### HealBeamCommand

| | |
|---|---|
| id | `7779` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `sourceId` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `sourcePositionX` | int32 BE (4 байта) | int | rotl 15 |  |
| 3 | `sourcePositionY` | int32 BE (4 байта) | int | rotl 27 |  |
| 4 | `targetId` | int32 BE (4 байта) | int | rotl 17 |  |

<a id="healcommand"></a>
### HealCommand

| | |
|---|---|
| id | `31` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `healType` | int16 BE (2 байта) | short |  |  |
| 2 | `healerId` | int32 BE (4 байта) | int | rotl 13 |  |
| 3 | `healedId` | int32 BE (4 байта) | int | rotl 29 |  |
| 4 | `currentHitpoints` | int32 BE (4 байта) | int | rotl 28 |  |
| 5 | `healAmount` | int32 BE (4 байта) | int | rotl 25 |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `HEALTYPE_HITPOINTS` | int | `0` |
| `HEALTYPE_SHIELD` | int | `1` |
| `HEALTYPE__MAX` | int | `2` |

<a id="hellstormattackcommand"></a>
### HellstormAttackCommand

| | |
|---|---|
| id | `287` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 113 |
| в коде бота | `MirrorCapture` |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `attackerId` | int32 BE (4 байта) | int | rotl 30 |  |
| 2 | `targetId` | int32 BE (4 байта) | int | rotl 16 |  |
| 3 | `hit` | bool (1 байт: 0/1) | boolean |  |  |
| 4 | `currentLoad` | int32 BE (4 байта) | int | rotl 1 |  |
| 5 | `rocketType` | модуль: int16 id + поля (0 — null) | ammunitiontypemodule |  | [AmmunitionTypeModule](modules.md#ammunitiontypemodule) |

<a id="heromovecommand"></a>
### HeroMoveCommand

| | |
|---|---|
| id | `29` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 7 |
| в коде бота | `PacketWindow` |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `x` | int32 BE (4 байта) | int | rotl 9 |  |
| 2 | `y` | int32 BE (4 байта) | int | rotl 25 |  |

<a id="hintwindowlistinitcommand"></a>
### HintWindowListInitCommand

| | |
|---|---|
| id | `-5753` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 40 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `windows` | массив модулей: длина u8, у каждого int16 id + поля | vector.<hintwindowmodule> |  | элементы — [HintWindowModule](modules.md#hintwindowmodule) или наследники |

<a id="hitpointinfocommand"></a>
### HitpointInfoCommand

| | |
|---|---|
| id | `1300` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 668 |
| в коде бота | `MirrorCapture`, `PacketWindow`, `World` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `hitpoints` | float64 BE (8 байт) | number |  |  |
| 2 | `hitpointsMax` | float64 BE (8 байт) | number |  |  |
| 3 | `nanoHull` | int32 BE (4 байта) | int | rotl 19 |  |
| 4 | `nanoHullMax` | int32 BE (4 байта) | int | rotl 6 |  |

<a id="hunteventnotificationcommand"></a>
### HuntEventNotificationCommand

| | |
|---|---|
| id | `197` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `notificationType` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `NOTIFICATIONTYPE_START` | int | `0` |
| `NOTIFICATIONTYPE_END` | int | `1` |
| `NOTIFICATIONTYPE__MAX` | int | `2` |

<a id="hunteventrankingpointsupdatecommand"></a>
### HuntEventRankingPointsUpdateCommand

| | |
|---|---|
| id | `194` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `updateMode` | int16 BE (2 байта) | short |  |  |
| 2 | `score` | int32 BE (4 байта) | int | rotl 31 |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `UPDATEMODE_PLAYER` | int | `0` |
| `UPDATEMODE_CLAN` | int | `1` |
| `UPDATEMODE__MAX` | int | `2` |

<a id="huntinfocommand"></a>
### HuntInfoCommand

| | |
|---|---|
| id | `28809` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `timeLeft` | float64 BE (8 байт) | number |  |  |
| 2 | `clanRanges` | массив модулей: длина u8, у каждого int16 id + поля | vector.<rankrewardrangemodule> |  | элементы — [RankRewardRangeModule](modules.md#rankrewardrangemodule) или наследники |
| 3 | `playerPoints` | int32 BE (4 байта) | int | rotl 31 |  |
| 4 | `playerRanges` | массив модулей: длина u8, у каждого int16 id + поля | vector.<rankrewardrangemodule> |  | элементы — [RankRewardRangeModule](modules.md#rankrewardrangemodule) или наследники |
| 5 | `filename` | строка: u16 длина + UTF-8 | string |  |  |
| 6 | `totalClanPoints` | int32 BE (4 байта) | int | rotl 31 |  |

<a id="huntrewardcommand"></a>
### HuntRewardCommand

| | |
|---|---|
| id | `-28629` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `rewardType` | int16 BE (2 байта) | short |  |  |
| 2 | `rewardRange` | модуль: int16 id + поля (0 — null) | rankrewardrangemodule |  | [RankRewardRangeModule](modules.md#rankrewardrangemodule) |
| 3 | `huntReward` | массив модулей: длина u8, у каждого int16 id + поля | vector.<rewardcontentmodule> |  | элементы — [RewardContentModule](modules.md#rewardcontentmodule) или наследники |

Константы:

| имя | тип | значение |
|---|---|---|
| `REWARDTYPE_PLAYER` | int | `0` |
| `REWARDTYPE_CLAN` | int | `1` |
| `REWARDTYPE__MAX` | int | `2` |

<a id="infiltrationstatuscommand"></a>
### InfiltrationStatusCommand

| | |
|---|---|
| id | `4712` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `currentNpcs` | int32 BE (4 байта) | int | rotl 2 |  |
| 2 | `maxNpcs` | int32 BE (4 байта) | int | rotl 15 |  |
| 3 | `secondsRemaining` | int32 BE (4 байта) | int | rotl 19 |  |

<a id="internalpilotbioupdateresultscommand"></a>
### InternalPilotBioUpdateResultsCommand

| | |
|---|---|
| id | `20696` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `success` | bool (1 байт: 0/1) | boolean |  |  |
| 2 | `baseStackCommand` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |

<a id="internalpilotbiouserprofilecommand"></a>
### InternalPilotBioUserProfileCommand

| | |
|---|---|
| id | `13311` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `privacySettingsMessages` | int16 BE (2 байта) | short |  |  |
| 2 | `clanRank` | int32 BE (4 байта) | int | rotl 5 |  |
| 3 | `playTime` | int32 BE (4 байта) | int | rotl 21 |  |
| 4 | `interest` | строка: u16 длина + UTF-8 | string |  |  |
| 5 | `rank` | int32 BE (4 байта) | int | rotl 13 |  |
| 6 | `statusMessage` | строка: u16 длина + UTF-8 | string |  |  |
| 7 | `privacySettingsSkilltree` | int16 BE (2 байта) | short |  |  |
| 8 | `clanName` | строка: u16 длина + UTF-8 | string |  |  |
| 9 | `EntryDate` | строка: u16 длина + UTF-8 | string |  |  |
| 10 | `country` | строка: u16 длина + UTF-8 | string |  |  |
| 11 | `userId` | int32 BE (4 байта) | int | rotl 4 |  |
| 12 | `sex` | строка: u16 длина + UTF-8 | string |  |  |
| 13 | `clanMemberCount` | int32 BE (4 байта) | int | rotl 5 |  |
| 14 | `registrationDate` | строка: u16 длина + UTF-8 | string |  |  |
| 15 | `contact` | строка: u16 длина + UTF-8 | string |  |  |
| 16 | `day` | int32 BE (4 байта) | int | rotl 25 |  |
| 17 | `userProfileId` | int32 BE (4 байта) | int | rotl 26 |  |
| 18 | `ranking` | int32 BE (4 байта) | int | rotl 1 |  |
| 19 | `age` | int32 BE (4 байта) | short | rotl 21 |  |
| 20 | `privacySettingsEquipment` | int16 BE (2 байта) | short |  |  |
| 21 | `result` | bool (1 байт: 0/1) | boolean |  |  |
| 22 | `profilePicBlock` | int32 BE (4 байта) | int | rotl 21 |  |
| 23 | `city` | строка: u16 длина + UTF-8 | string |  |  |
| 24 | `privacySettingsUserInfo` | int16 BE (2 байта) | short |  |  |
| 25 | `userName` | строка: u16 длина + UTF-8 | string |  |  |
| 26 | `profilePicDate` | строка: u16 длина + UTF-8 | string |  |  |
| 27 | `month` | int32 BE (4 байта) | int | rotl 16 |  |
| 28 | `profilePic` | строка: u16 длина + UTF-8 | string |  |  |
| 29 | `privacySettingsClan` | int16 BE (2 байта) | short |  |  |
| 30 | `year` | int32 BE (4 байта) | int | rotl 9 |  |
| 31 | `profileLikes` | массив: длина u8, элементы int32 BE (4 байта) | vector.<int> | rotl 14 |  |
| 32 | `uniqueProfileUrl` | строка: u16 длина + UTF-8 | string |  |  |

<a id="invasioneventinitcommand"></a>
### InvasionEventInitCommand

| | |
|---|---|
| id | `223` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `score_MMO` | float64 BE (8 байт) | number |  |  |
| 2 | `score_EIC` | float64 BE (8 байт) | number |  |  |
| 3 | `score_VRU` | float64 BE (8 байт) | number |  |  |
| 4 | `waveCount` | int32 BE (4 байта) | int | rotl 10 |  |

<a id="inventoryitemmodifycommand"></a>
### InventoryItemModifyCommand

| | |
|---|---|
| id | `-28286` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `itemId` | float64 BE (8 байт) | number |  |  |
| 2 | `quantity` | float64 BE (8 байт) | number |  |  |
| 3 | `hangarId` | float64 BE (8 байт) | number |  |  |

<a id="inventoryitemremovedcommand"></a>
### InventoryItemRemovedCommand

| | |
|---|---|
| id | `-21857` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 1 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `itemId` | float64 BE (8 байт) | number |  |  |

<a id="inventoryitemupdatedcommand"></a>
### InventoryItemUpdatedCommand

| | |
|---|---|
| id | `6708` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 1869 |
| в коде бота | `StockBook`, `World`, `WorldSnapshot` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `item` | модуль: int16 id + поля (0 — null) | inventoryitemmodule |  | [InventoryItemModule](modules.md#inventoryitemmodule) |

<a id="invitationerrorcommand"></a>
### InvitationErrorCommand

| | |
|---|---|
| id | `27714` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 1 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `candidateId` | int32 BE (4 байта) | int | rotl 25 |  |
| 2 | `error` | int16 BE (2 байта) | short |  |  |
| 3 | `inviterId` | int32 BE (4 байта) | int | rotl 25 |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `ERRORTYPE_GROUP_FULL` | int | `0` |
| `ERRORTYPE_CANDIDATE_IN_GROUP` | int | `1` |
| `ERRORTYPE_CANDIDATE_NONEXISTENT` | int | `2` |
| `ERRORTYPE_INVITER_NONEXISTENT` | int | `3` |
| `ERRORTYPE_NO_INVITATION` | int | `4` |
| `ERRORTYPE_BOSS_ONLY` | int | `5` |
| `ERRORTYPE_MAX_INVITATIONS_INVITER` | int | `6` |
| `ERRORTYPE_MAX_INVITATIONS_CANDIDATE` | int | `7` |
| `ERRORTYPE_CANDIDATE_BLOCKING` | int | `8` |
| `ERRORTYPE_DUPLICATE_INVITATION` | int | `9` |
| `ERRORTYPE_INVITER_IN_PAYLOAD` | int | `10` |
| `ERRORTYPE__MAX` | int | `11` |

<a id="invitationinitializationcommand"></a>
### InvitationInitializationCommand

| | |
|---|---|
| id | `26587` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 2 |
| в коде бота | `World`, `WorldSnapshot` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `candidateId` | int32 BE (4 байта) | int | rotl 6 |  |
| 2 | `inviterId` | int32 BE (4 байта) | int | rotl 27 |  |
| 3 | `candidateShip` | модуль: int16 id + поля (0 — null) | shipiconmodule |  | [ShipIconModule](modules.md#shipiconmodule) |
| 4 | `inviterName` | строка: u16 длина + UTF-8 | string |  |  |
| 5 | `inviterShip` | модуль: int16 id + поля (0 — null) | shipiconmodule |  | [ShipIconModule](modules.md#shipiconmodule) |
| 6 | `candidateName` | строка: u16 длина + UTF-8 | string |  |  |

<a id="invitationremovalcommand"></a>
### InvitationRemovalCommand

| | |
|---|---|
| id | `22681` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 2 |
| в коде бота | `World` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `candidateId` | int32 BE (4 байта) | int | rotl 19 |  |
| 2 | `inviterId` | int32 BE (4 байта) | int | rotl 12 |  |
| 3 | `reason` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `REASON_NONE` | int | `0` |
| `REASON_TIMEOUT` | int | `1` |
| `REASON_REVOKE` | int | `2` |
| `REASON_REJECT` | int | `3` |
| `REASON_ACKNOWLEDGE` | int | `4` |
| `REASON__MAX` | int | `5` |

<a id="itemcommand"></a>
### ItemCommand

| | |
|---|---|
| id | `21392` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| наследники | [WindowItemCommand](commands.md#windowitemcommand) |
| встречается внутри | [UIFeatureBarCommand](commands.md#uifeaturebarcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `itemId` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `visible` | bool (1 байт: 0/1) | boolean |  |  |
| 3 | `toolTip` | модуль: int16 id + поля (0 — null) | messagekeylistwildcardcommand |  | [MessageKeyListWildcardCommand](commands.md#messagekeylistwildcardcommand) |

<a id="jackpotarenamatchresultcommand"></a>
### JackpotArenaMatchResultCommand

| | |
|---|---|
| id | `21579` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `loserData` | модуль: int16 id + поля (0 — null) | jackpotarenamatchresultmodule |  | [JackpotArenaMatchResultModule](modules.md#jackpotarenamatchresultmodule) |
| 2 | `isWinner` | bool (1 байт: 0/1) | boolean |  |  |
| 3 | `hint` | модуль: int16 id + поля (0 — null) | messagelocalizedcommand |  | [MessageLocalizedCommand](commands.md#messagelocalizedcommand) |
| 4 | `winnerData` | модуль: int16 id + поля (0 — null) | jackpotarenamatchresultmodule |  | [JackpotArenaMatchResultModule](modules.md#jackpotarenamatchresultmodule) |

<a id="joinclancommand"></a>
### JoinClanCommand

| | |
|---|---|
| id | `16138` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `clanAllInfoCommand` | модуль: int16 id + поля (0 — null) | clanallinfocommand |  | [ClanAllInfoCommand](commands.md#clanallinfocommand) |

<a id="jumpcpupowerupstatuscommand"></a>
### JumpCPUPowerupStatusCommand

| | |
|---|---|
| id | `64` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `mapId` | int32 BE (4 байта) | int | rotl 11 |  |
| 2 | `runtime` | int32 BE (4 байта) | int | rotl 1 |  |

<a id="jumpcpuselectcommand"></a>
### JumpCPUSelectCommand

| | |
|---|---|
| id | `63` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `mapId` | int32 BE (4 байта) | int | rotl 19 |  |
| 2 | `price` | int32 BE (4 байта) | int | rotl 9 |  |
| 3 | `seletionAllowed` | bool (1 байт: 0/1) | boolean |  |  |

<a id="jumpcpuupdatecommand"></a>
### JumpCPUUpdateCommand

| | |
|---|---|
| id | `65` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `priceList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<jumpcpupricemappingmodule> |  | элементы — [JumpCPUPriceMappingModule](modules.md#jumpcpupricemappingmodule) или наследники |

<a id="jumpdeniedcommand"></a>
### JumpDeniedCommand

| | |
|---|---|
| id | `18` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `mandatoryLevel` | int32 BE (4 байта) | int | rotl 6 |  |

<a id="jumpgatecreatecommand"></a>
### JumpgateCreateCommand

| | |
|---|---|
| id | `3389` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 155 |
| в коде бота | `GateCatalog`, `MirrorCapture`, `PortalTypes`, `World`, `WorldFeed` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `gateId` | int32 BE (4 байта) | int | rotl 10 |  |
| 2 | `factionId` | int32 BE (4 байта) | int | rotl 30 |  |
| 3 | `designId` | int32 BE (4 байта) | int | rotl 17 |  |
| 4 | `x` | int32 BE (4 байта) | int | rotl 11 |  |
| 5 | `y` | int32 BE (4 байта) | int | rotl 9 |  |
| 6 | `isVisibleOnMinimap` | bool (1 байт: 0/1) | boolean |  |  |
| 7 | `showBubble` | bool (1 байт: 0/1) | boolean |  |  |
| 8 | `decoratorAssetTypes` | массив: длина u8, элементы int32 BE (4 байта) | vector.<int> | rotl 30 |  |

<a id="jumpgateremovecommand"></a>
### JumpGateRemoveCommand

| | |
|---|---|
| id | `-1293` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | `World` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `gateId` | int32 BE (4 байта) | int | rotl 12 |  |

<a id="jumpinitiatedcommand"></a>
### JumpInitiatedCommand

| | |
|---|---|
| id | `19` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 19 |
| в коде бота | `Traveler`, `World`, `WorldFeed` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `mapId` | int32 BE (4 байта) | int | rotl 25 |  |
| 2 | `gateId` | int32 BE (4 байта) | int | rotl 26 |  |

<a id="jumptoservercommand"></a>
### JumpToServerCommand

| | |
|---|---|
| id | `20` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 23 |
| в коде бота | `StartupSequence` |

Тело пустое: на проводе только `id:int16`.

<a id="killscreenpostcommand"></a>
### KillScreenPostCommand

| | |
|---|---|
| id | `252` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 3 |
| в коде бота | `GameConnection`, `World`, `WorldFeed`, `WorldSnapshot` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `killerName` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `killerEpppLink` | строка: u16 длина + UTF-8 | string |  |  |
| 3 | `playerShipAlias` | строка: u16 длина + UTF-8 | string |  |  |
| 4 | `cause` | модуль: int16 id + поля (0 — null) | destructiontypemodule |  | [DestructionTypeModule](modules.md#destructiontypemodule) |
| 5 | `options` | массив модулей: длина u8, у каждого int16 id + поля | vector.<killscreenoptionmodule> |  | элементы — [KillScreenOptionModule](modules.md#killscreenoptionmodule) или наследники |

<a id="killscreenupdatecommand"></a>
### KillScreenUpdateCommand

| | |
|---|---|
| id | `6777` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | `World` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `options` | массив модулей: длина u8, у каждого int16 id + поля | vector.<killscreenoptionmodule> |  | элементы — [KillScreenOptionModule](modules.md#killscreenoptionmodule) или наследники |

<a id="killuiclosemessagecommand"></a>
### KillUiCloseMessageCommand

| | |
|---|---|
| id | `-16392` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `mapId` | int32 BE (4 байта) | int | rotl 4 |  |

<a id="killuifullmessagecommand"></a>
### KillUiFullMessageCommand

| | |
|---|---|
| id | `-13445` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `mapId` | int32 BE (4 байта) | int | rotl 9 |  |
| 2 | `totalAmountOfNpcOnMap` | int32 BE (4 байта) | int | rotl 22 |  |
| 3 | `npcId` | int32 BE (4 байта) | int | rotl 6 |  |

<a id="killuiinfomessagecommand"></a>
### KillUiInfoMessageCommand

| | |
|---|---|
| id | `-4053` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `currentNpcKills` | int32 BE (4 байта) | int | rotl 11 |  |
| 2 | `maxNpcAmountForMap` | int32 BE (4 байта) | int | rotl 28 |  |
| 3 | `spawnNpcId` | int32 BE (4 байта) | int | rotl 19 |  |
| 4 | `killNpcId` | int32 BE (4 байта) | int | rotl 13 |  |
| 5 | `currentNpcOnMap` | int32 BE (4 байта) | int | rotl 31 |  |
| 6 | `mapId` | int32 BE (4 байта) | int | rotl 18 |  |

<a id="labupdateitemcommand"></a>
### LabUpdateItemCommand

| | |
|---|---|
| id | `135` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 197 |
| в коде бота | `World`, `WorldSnapshot` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `itemsUpdatedInfo` | массив модулей: длина u8, у каждого int16 id + поля | vector.<updateitemmodule> |  | элементы — [UpdateItemModule](modules.md#updateitemmodule) или наследники |

<a id="leaderchangecommand"></a>
### LeaderChangeCommand

| | |
|---|---|
| id | `25566` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | `World` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `leaderId` | int32 BE (4 байта) | int | rotl 18 |  |

<a id="leaveclancommand"></a>
### LeaveClanCommand

| | |
|---|---|
| id | `-26548` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `success` | bool (1 байт: 0/1) | boolean |  |  |
| 2 | `errorMsg` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |

<a id="levelupcommand"></a>
### LevelUpCommand

| | |
|---|---|
| id | `7513` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `uid` | int32 BE (4 байта) | int | rotl 23 |  |
| 2 | `newLevel` | int32 BE (4 байта) | int | rotl 16 |  |

<a id="lmboxcollectioncancelledcommand"></a>
### LMBoxCollectionCancelledCommand

| | |
|---|---|
| id | `216` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `priorityMode` | модуль: int16 id + поля (0 — null) | logmessengerprioritymodule |  | [LogMessengerPriorityModule](modules.md#logmessengerprioritymodule) |
| 2 | `reason` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `REASON_BOX_TOO_BIG` | int | `0` |
| `REASON_BOX_ALREADY_COLLECTED` | int | `1` |
| `REASON__MAX` | int | `2` |

<a id="lmcollectammunitioncommand"></a>
### LMCollectAmmunitionCommand

| | |
|---|---|
| id | `210` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `priorityMode` | модуль: int16 id + поля (0 — null) | logmessengerprioritymodule |  | [LogMessengerPriorityModule](modules.md#logmessengerprioritymodule) |
| 2 | `collectedAmmunitionType` | модуль: int16 id + поля (0 — null) | ammunitiontypemodule |  | [AmmunitionTypeModule](modules.md#ammunitiontypemodule) |
| 3 | `collectedAmount` | int32 BE (4 байта) | int | rotl 16 |  |

<a id="lmcollectbankingmultipliercommand"></a>
### LMCollectBankingMultiplierCommand

| | |
|---|---|
| id | `211` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `priorityMode` | модуль: int16 id + поля (0 — null) | logmessengerprioritymodule |  | [LogMessengerPriorityModule](modules.md#logmessengerprioritymodule) |
| 2 | `factor` | int32 BE (4 байта) | int | rotl 16 |  |

<a id="lmcollectcreditscommand"></a>
### LMCollectCreditsCommand

| | |
|---|---|
| id | `206` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `priorityMode` | модуль: int16 id + поля (0 — null) | logmessengerprioritymodule |  | [LogMessengerPriorityModule](modules.md#logmessengerprioritymodule) |
| 2 | `collectedAmount` | int32 BE (4 байта) | int | rotl 23 |  |
| 3 | `summedAmount` | int32 BE (4 байта) | int | rotl 3 |  |

<a id="lmcollectexperiencepointscommand"></a>
### LMCollectExperiencePointsCommand

| | |
|---|---|
| id | `208` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `priorityMode` | модуль: int16 id + поля (0 — null) | logmessengerprioritymodule |  | [LogMessengerPriorityModule](modules.md#logmessengerprioritymodule) |
| 2 | `collectedAmount` | int32 BE (4 байта) | int | rotl 1 |  |
| 3 | `summedAmount` | int32 BE (4 байта) | int | rotl 29 |  |
| 4 | `currentLevel` | int32 BE (4 байта) | int | rotl 20 |  |

<a id="lmcollecthonorpointscommand"></a>
### LMCollectHonorPointsCommand

| | |
|---|---|
| id | `209` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `priorityMode` | модуль: int16 id + поля (0 — null) | logmessengerprioritymodule |  | [LogMessengerPriorityModule](modules.md#logmessengerprioritymodule) |
| 2 | `collectedAmount` | int32 BE (4 байта) | int | rotl 26 |  |
| 3 | `summedAmount` | int32 BE (4 байта) | int | rotl 13 |  |

<a id="lmcollectlogfilescommand"></a>
### LMCollectLogFilesCommand

| | |
|---|---|
| id | `205` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `priorityMode` | модуль: int16 id + поля (0 — null) | logmessengerprioritymodule |  | [LogMessengerPriorityModule](modules.md#logmessengerprioritymodule) |
| 2 | `collectedAmount` | int32 BE (4 байта) | int | rotl 12 |  |
| 3 | `summedAmount` | int32 BE (4 байта) | int | rotl 18 |  |

<a id="lmcollectresourcescommand"></a>
### LMCollectResourcesCommand

| | |
|---|---|
| id | `203` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 7 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `priorityMode` | модуль: int16 id + поля (0 — null) | logmessengerprioritymodule |  | [LogMessengerPriorityModule](modules.md#logmessengerprioritymodule) |
| 2 | `contentList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<orecountmodule> |  | элементы — [OreCountModule](modules.md#orecountmodule) или наследники |

<a id="lmcollecturidiumcommand"></a>
### LMCollectUridiumCommand

| | |
|---|---|
| id | `207` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `priorityMode` | модуль: int16 id + поля (0 — null) | logmessengerprioritymodule |  | [LogMessengerPriorityModule](modules.md#logmessengerprioritymodule) |
| 2 | `collectedAmount` | int32 BE (4 байта) | int | rotl 13 |  |
| 3 | `summedAmount` | int32 BE (4 байта) | int | rotl 16 |  |

<a id="lmcolletjackpotcommand"></a>
### LMColletJackpotCommand

| | |
|---|---|
| id | `204` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `priorityMode` | модуль: int16 id + поля (0 — null) | logmessengerprioritymodule |  | [LogMessengerPriorityModule](modules.md#logmessengerprioritymodule) |
| 2 | `collectedAmount` | float32 BE (4 байта) | number |  |  |
| 3 | `summedAmmount` | float32 BE (4 байта) | number |  |  |

<a id="lmdiscountinfocommand"></a>
### LMDiscountInfoCommand

| | |
|---|---|
| id | `201` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `priorityMode` | модуль: int16 id + поля (0 — null) | logmessengerprioritymodule |  | [LogMessengerPriorityModule](modules.md#logmessengerprioritymodule) |
| 2 | `discountType` | int16 BE (2 байта) | short |  |  |
| 3 | `percentage` | float64 BE (8 байт) | number |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `DISCOUNTTYPE_LOOT` | int | `0` |
| `DISCOUNTTYPE_REWARD` | int | `1` |
| `DISCOUNTTYPE__MAX` | int | `2` |

<a id="lmggenergycollectedcommand"></a>
### LMGGEnergyCollectedCommand

| | |
|---|---|
| id | `212` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `priorityMode` | модуль: int16 id + поля (0 — null) | logmessengerprioritymodule |  | [LogMessengerPriorityModule](modules.md#logmessengerprioritymodule) |

<a id="lminvisibilitydetectorinfocommand"></a>
### LMInvisibilityDetectorInfoCommand

| | |
|---|---|
| id | `217` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `priorityMode` | модуль: int16 id + поля (0 — null) | logmessengerprioritymodule |  | [LogMessengerPriorityModule](modules.md#logmessengerprioritymodule) |

<a id="lmitemcollectedcommand"></a>
### LMItemCollectedCommand

| | |
|---|---|
| id | `213` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `priorityMode` | модуль: int16 id + поля (0 — null) | logmessengerprioritymodule |  | [LogMessengerPriorityModule](modules.md#logmessengerprioritymodule) |
| 2 | `lootId` | строка: u16 длина + UTF-8 | string |  |  |

<a id="lmjackpotleftshipscommand"></a>
### LMJackpotLeftShipsCommand

| | |
|---|---|
| id | `199` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `priorityMode` | модуль: int16 id + поля (0 — null) | logmessengerprioritymodule |  | [LogMessengerPriorityModule](modules.md#logmessengerprioritymodule) |
| 2 | `leftShips` | int32 BE (4 байта) | int | rotl 27 |  |

<a id="lmlootcollectedcommand"></a>
### LMLootCollectedCommand

| | |
|---|---|
| id | `214` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `priorityMode` | модуль: int16 id + поля (0 — null) | logmessengerprioritymodule |  | [LogMessengerPriorityModule](modules.md#logmessengerprioritymodule) |
| 2 | `lootId` | строка: u16 длина + UTF-8 | string |  |  |
| 3 | `collectedAmount` | int32 BE (4 байта) | int | rotl 24 |  |

<a id="lmmineexplodedcommand"></a>
### LMMineExplodedCommand

| | |
|---|---|
| id | `215` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | `MirrorCapture`, `World` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `priorityMode` | модуль: int16 id + поля (0 — null) | logmessengerprioritymodule |  | [LogMessengerPriorityModule](modules.md#logmessengerprioritymodule) |
| 2 | `hash` | строка: u16 длина + UTF-8 | string |  |  |

<a id="lockattributeitemlistcommand"></a>
### LockAttributeItemListCommand

| | |
|---|---|
| id | `30402` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 33 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `moduleList` | массив модулей: длина int16, у каждого int16 id + поля | vector.<lockattributeitemmodule> |  | элементы — [LockAttributeItemModule](modules.md#lockattributeitemmodule) или наследники |
| 2 | `remove` | bool (1 байт: 0/1) | boolean |  |  |

<a id="lockattributeitemrerollcommand"></a>
### LockAttributeItemRerollCommand

| | |
|---|---|
| id | `-6494` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `result` | bool (1 байт: 0/1) | boolean |  |  |

<a id="logbookdatacommand"></a>
### LogbookDataCommand

| | |
|---|---|
| id | `-2152` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [LogbookDataListCommand](commands.md#logbookdatalistcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `count` | int32 BE (4 байта) | int | rotl 20 |  |
| 2 | `quest` | int32 BE (4 байта) | int | rotl 27 |  |
| 3 | `insertDate` | строка: u16 длина + UTF-8 | string |  |  |
| 4 | `questDone` | int32 BE (4 байта) | int | rotl 15 |  |
| 5 | `info` | строка: u16 длина + UTF-8 | string |  |  |
| 6 | `infoText` | строка: u16 длина + UTF-8 | string |  |  |
| 7 | `args` | строка: u16 длина + UTF-8 | string |  |  |

<a id="logbookdatalistcommand"></a>
### LogbookDataListCommand

| | |
|---|---|
| id | `-12179` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `startIndex` | int32 BE (4 байта) | int | rotl 13 |  |
| 2 | `total` | float64 BE (8 байт) | number |  |  |
| 3 | `list` | массив модулей: длина u8, у каждого int16 id + поля | vector.<logbookdatacommand> |  | элементы — [LogbookDataCommand](commands.md#logbookdatacommand) или наследники |

<a id="loginerrorcommand"></a>
### LoginErrorCommand

| | |
|---|---|
| id | `61` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `errorCode` | int16 BE (2 байта) | short |  |  |
| 2 | `mapId` | int32 BE (4 байта) | int | rotl 26 |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `ERRORCODE_NO_HITPOINTS_LEFT` | int | `0` |
| `ERRORCODE_NOT_LOGGED_IN_ON_WEBSERVER` | int | `1` |
| `ERRORCODE_ALREADY_LOGGED_IN` | int | `2` |
| `ERRORCODE_INVALID_SESSION_ID` | int | `3` |
| `ERRORCODE_MAP_NOT_ON_SERVER` | int | `4` |
| `ERRORCODE_NO_OLD_CLIENT_ALLOWED` | int | `5` |
| `ERRORCODE_NO_COMMAND_SESSION_FOUND` | int | `6` |
| `ERRORCODE__MAX` | int | `7` |

<a id="logininitclancommand"></a>
### LoginInitClanCommand

| | |
|---|---|
| id | `-7271` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `clanAllInfoCommand` | модуль: int16 id + поля (0 — null) | clanallinfocommand |  | [ClanAllInfoCommand](commands.md#clanallinfocommand) |

<a id="logininitmyapplycommand"></a>
### LoginInitMyApplyCommand

| | |
|---|---|
| id | `-1828` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `foundCost` | int32 BE (4 байта) | int | rotl 8 |  |
| 2 | `companyDateInfoCommand` | модуль: int16 id + поля (0 — null) | companydateinfocommand |  | [CompanyDateInfoCommand](commands.md#companydateinfocommand) |
| 3 | `rejectApplyClanList` | массив: длина u8, элементы int32 BE (4 байта) | vector.<int> | rotl 16 |  |
| 4 | `applyClanList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<claninfocommand> |  | элементы — [ClanInfoCommand](commands.md#claninfocommand) или наследники |

<a id="logmessagecommand"></a>
### LogMessageCommand

| | |
|---|---|
| id | `29544` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `visibility` | int16 BE (2 байта) | short |  |  |
| 2 | `message` | модуль: int16 id + поля (0 — null) | messagelocalizedwildcardcommand |  | [MessageLocalizedWildcardCommand](commands.md#messagelocalizedwildcardcommand) |
| 3 | `style` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `STYLE_LARGE` | int | `0` |
| `STYLE_SMALL` | int | `1` |
| `STYLE__MAX` | int | `2` |
| `VISIBILITY_LOG` | int | `0` |
| `VISIBILITY_SCREEN` | int | `1` |
| `VISIBILITY_LOG_AND_SCREEN` | int | `2` |
| `VISIBILITY__MAX` | int | `3` |

<a id="logoutcommand"></a>
### LogoutCommand

| | |
|---|---|
| id | `16` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `command` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `COMMANDTYPE_LOGOUT_DONE` | int | `0` |
| `COMMANDTYPE_LOGOUT_CANCELLED` | int | `1` |
| `COMMANDTYPE__MAX` | int | `2` |

<a id="lotteryeventflushcommand"></a>
### LotteryEventFlushCommand

| | |
|---|---|
| id | `-25437` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 32 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `spcId` | int32 BE (4 байта) | int | rotl 16 |  |
| 2 | `state` | bool (1 байт: 0/1) | boolean |  |  |

<a id="lotterylogcommand"></a>
### LotteryLogCommand

| | |
|---|---|
| id | `1254` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [LotteryRequestCommand](commands.md#lotteryrequestcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `amountCapsules` | int32 BE (4 байта) | int | rotl 29 |  |
| 2 | `converter` | строка: u16 длина + UTF-8 | string |  |  |
| 3 | `lotteryLogRewardCommandList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<lotterylogrewardcommand> |  | элементы — [LotteryLogRewardCommand](commands.md#lotterylogrewardcommand) или наследники |
| 4 | `lcId` | int32 BE (4 байта) | int | rotl 13 |  |
| 5 | `date` | строка: u16 длина + UTF-8 | string |  |  |

<a id="lotterylogrewardcommand"></a>
### LotteryLogRewardCommand

| | |
|---|---|
| id | `5036` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [LotteryLogCommand](commands.md#lotterylogcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `lootId` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `amount` | int32 BE (4 байта) | int | rotl 25 |  |

<a id="lotteryrequestcommand"></a>
### LotteryRequestCommand

| | |
|---|---|
| id | `-26715` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `lotteryItems` | int32 BE (4 байта) | int | rotl 22 |  |
| 2 | `lotteryLogCommandList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<lotterylogcommand> |  | элементы — [LotteryLogCommand](commands.md#lotterylogcommand) или наследники |
| 3 | `change` | int32 BE (4 байта) | int | rotl 21 |  |
| 4 | `quantity` | int32 BE (4 байта) | int | rotl 3 |  |

<a id="mapaddcontrolpoizonecommand"></a>
### MapAddControlPOIZoneCommand

| | |
|---|---|
| id | `-30317` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| родитель | [MapAddPOICommand](commands.md#mapaddpoicommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [MapAddPOICommand](commands.md#mapaddpoicommand) |
| 2 | `progressOwner` | модуль: int16 id + поля (0 — null) | factionmodule |  | [FactionModule](modules.md#factionmodule) |
| 3 | `captured` | bool (1 байт: 0/1) | boolean |  |  |
| 4 | `captureProgress` | int32 BE (4 байта) | int | rotl 27 |  |
| 5 | `timeTillUnlock` | float64 BE (8 байт) | number |  |  |
| 6 | `captureThreshold` | int32 BE (4 байта) | int | rotl 23 |  |

<a id="mapaddpoicommand"></a>
### MapAddPOICommand

| | |
|---|---|
| id | `-18337` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| наследники | [MapAddControlPOIZoneCommand](commands.md#mapaddcontrolpoizonecommand) |
| в записях сессий | клиент→сервер 0, сервер→клиент 213 |
| в коде бота | `MapFeatures`, `MinimapPanel`, `PathFinder`, `World`, `WorldFeed`, `WorldSnapshot`, `ZoneGeometry` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `poiType` | модуль: int16 id + поля (0 — null) | poitypemodule |  | [POITypeModule](modules.md#poitypemodule) |
| 2 | `shapeCoordinates` | массив: длина u8, элементы int32 BE (4 байта) | vector.<int> | rotl 6 |  |
| 3 | `inverted` | bool (1 байт: 0/1) | boolean |  |  |
| 4 | `poiId` | строка: u16 длина + UTF-8 | string |  |  |
| 5 | `poiTypeSpecification` | строка: u16 длина + UTF-8 | string |  |  |
| 6 | `shape` | int16 BE (2 байта) | byte |  |  |
| 7 | `design` | модуль: int16 id + поля (0 — null) | poidesignmodule |  | [POIDesignModule](modules.md#poidesignmodule) |
| 8 | `active` | bool (1 байт: 0/1) | boolean |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `SHAPETYPE_CIRCLE` | int | `0` |
| `SHAPETYPE_POLYGON` | int | `1` |
| `SHAPETYPE_RECTANGLE` | int | `2` |
| `SHAPETYPE__MAX` | int | `3` |

<a id="mapassetactionavailablecommand"></a>
### MapAssetActionAvailableCommand

| | |
|---|---|
| id | `6530` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 256 |
| в коде бота | `CargoCare`, `Traveler`, `World`, `WorldSnapshot` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `mapAssetId` | int32 BE (4 байта) | int | rotl 20 |  |
| 2 | `state` | int16 BE (2 байта) | short |  |  |
| 3 | `activatable` | bool (1 байт: 0/1) | boolean |  |  |
| 4 | `toolTip` | модуль: int16 id + поля (0 — null) | messagekeylistwildcardcommand |  | [MessageKeyListWildcardCommand](commands.md#messagekeylistwildcardcommand) |
| 5 | `additionalInformation` | модуль: int16 id + поля (0 — null) | assetinformationmodule |  | [AssetInformationModule](modules.md#assetinformationmodule) |

Константы:

| имя | тип | значение |
|---|---|---|
| `AVAILABILITYSTATE_ON` | int | `0` |
| `AVAILABILITYSTATE_OFF` | int | `1` |
| `AVAILABILITYSTATE__MAX` | int | `2` |

<a id="mapassetaddbillboardcommand"></a>
### MapAssetAddBillboardCommand

| | |
|---|---|
| id | `3260` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `hash` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `type` | модуль: int16 id + поля (0 — null) | assettypemodule |  | [AssetTypeModule](modules.md#assettypemodule) |
| 3 | `partnerType` | модуль: int16 id + поля (0 — null) | partnertypemodule |  | [PartnerTypeModule](modules.md#partnertypemodule) |
| 4 | `x` | int32 BE (4 байта) | int | rotl 31 |  |
| 5 | `y` | int32 BE (4 байта) | int | rotl 2 |  |
| 6 | `uid` | int32 BE (4 байта) | int | rotl 9 |  |

<a id="mapasseticonaddhighlightcommand"></a>
### MapAssetIconAddHighlightCommand

| | |
|---|---|
| id | `21448` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `soundModule` | модуль: int16 id + поля (0 — null) | soundtriggermodule |  | [SoundTriggerModule](modules.md#soundtriggermodule) |
| 2 | `mapAssetId` | int32 BE (4 байта) | int | rotl 30 |  |

<a id="mapasseticonremovehighlightcommand"></a>
### MapAssetIconRemoveHighlightCommand

| | |
|---|---|
| id | `8189` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `mapAssetId` | int32 BE (4 байта) | int | rotl 23 |  |

<a id="mapchangedcommand"></a>
### MapChangedCommand

| | |
|---|---|
| id | `138` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `newMapId` | int32 BE (4 байта) | int | rotl 4 |  |

<a id="mapeventattackedobjectownedcommand"></a>
### MapEventAttackedObjectOwnedCommand

| | |
|---|---|
| id | `177` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `ownedObjectId` | int32 BE (4 байта) | int | rotl 22 |  |
| 2 | `ownerId` | int32 BE (4 байта) | int | rotl 22 |  |

<a id="mapeventattackedobjectreleasedcommand"></a>
### MapEventAttackedObjectReleasedCommand

| | |
|---|---|
| id | `178` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `releasedObjectId` | int32 BE (4 байта) | int | rotl 10 |  |

<a id="mapeventcloakstatecommand"></a>
### MapEventCloakStateCommand

| | |
|---|---|
| id | `179` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `shipId` | int32 BE (4 байта) | int | rotl 5 |  |
| 2 | `visible` | bool (1 байт: 0/1) | boolean |  |  |

<a id="mapeventdroneinfocommand"></a>
### MapEventDroneInfoCommand

| | |
|---|---|
| id | `180` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `simple` | bool (1 байт: 0/1) | boolean |  |  |
| 2 | `legacyDroneCommandString` | строка: u16 длина + UTF-8 | string |  |  |

<a id="mapeventempactivationcommand"></a>
### MapEventEMPActivationCommand

| | |
|---|---|
| id | `186` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `activatorId` | int32 BE (4 байта) | int | rotl 14 |  |
| 2 | `x` | int32 BE (4 байта) | int | rotl 9 |  |
| 3 | `y` | int32 BE (4 байта) | int | rotl 26 |  |

<a id="mapeventenemywarningcommand"></a>
### MapEventEnemyWarningCommand

| | |
|---|---|
| id | `181` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `enemyCount` | int32 BE (4 байта) | int | rotl 9 |  |

<a id="mapeventinstashieldactivationcommand"></a>
### MapEventInstashieldActivationCommand

| | |
|---|---|
| id | `185` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `shieldedObjectId` | int32 BE (4 байта) | int | rotl 7 |  |

<a id="mapeventmaptitleupdatecommand"></a>
### MapEventMapTitleUpdateCommand

| | |
|---|---|
| id | `188` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `mapId` | int32 BE (4 байта) | int | rotl 8 |  |
| 2 | `mapTitle` | строка: u16 длина + UTF-8 | string |  |  |

<a id="mapeventorecommand"></a>
### MapEventOreCommand

| | |
|---|---|
| id | `143` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `eventType` | int16 BE (2 байта) | short |  |  |
| 2 | `oreType` | модуль: int16 id + поля (0 — null) | oretypemodule |  | [OreTypeModule](modules.md#oretypemodule) |
| 3 | `hash` | строка: u16 длина + UTF-8 | string |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `EVENTTYPE_COLLECTION_IN_PROGRESS` | int | `0` |
| `EVENTTYPE_COLLECTION_FINISHED` | int | `1` |
| `EVENTTYPE_COLLECTION_FAILED_CARGO_FULL` | int | `2` |
| `EVENTTYPE_COLLECTION_FAILED_ALREADY_COLLECTED` | int | `3` |
| `EVENTTYPE__MAX` | int | `4` |

<a id="mapeventsetshipattackablecommand"></a>
### MapEventSetShipAttackableCommand

| | |
|---|---|
| id | `189` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `userId` | int32 BE (4 байта) | int | rotl 25 |  |
| 2 | `isAttackable` | bool (1 байт: 0/1) | boolean |  |  |

<a id="mapeventsmartbombexplosioncommand"></a>
### MapEventSmartbombExplosionCommand

| | |
|---|---|
| id | `184` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `ownerId` | int32 BE (4 байта) | int | rotl 7 |  |

<a id="mapeventtitleupdatecommand"></a>
### MapEventTitleUpdateCommand

| | |
|---|---|
| id | `183` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `type` | int16 BE (2 байта) | short |  |  |
| 2 | `titleAction` | int16 BE (2 байта) | short |  |  |
| 3 | `userId` | int32 BE (4 байта) | int | rotl 5 |  |
| 4 | `titleKey` | строка: u16 длина + UTF-8 | string |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `ACTION_SET_TITLE` | int | `0` |
| `ACTION_REMOVE_TITLE` | int | `1` |
| `ACTION__MAX` | int | `2` |
| `TITLETYPE_UNIQUE_PERMANENT` | int | `0` |
| `TITLETYPE_UNIQUE_LOSABLE` | int | `1` |
| `TITLETYPE_MULTIPLE_PERMANENT` | int | `2` |
| `TITLETYPE_MULTIPLE_USABLE` | int | `3` |
| `TITLETYPE__MAX` | int | `4` |

<a id="mapremovepoicommand"></a>
### MapRemovePOICommand

| | |
|---|---|
| id | `6676` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | `World` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `poiId` | строка: u16 длина + UTF-8 | string |  |  |

<a id="markpositioncommand"></a>
### MarkPositionCommand

| | |
|---|---|
| id | `-23528` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `y` | int32 BE (4 байта) | int | rotl 18 |  |
| 2 | `color` | int32 BE (4 байта) | int | rotl 8 |  |
| 3 | `x` | int32 BE (4 байта) | int | rotl 20 |  |
| 4 | `durationMillis` | int32 BE (4 байта) | int | rotl 8 |  |

<a id="markrangecommand"></a>
### MarkRangeCommand

| | |
|---|---|
| id | `-11259` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `color` | int32 BE (4 байта) | int | rotl 17 |  |
| 2 | `durationMillis` | int32 BE (4 байта) | int | rotl 24 |  |
| 3 | `uid` | int32 BE (4 байта) | int | rotl 17 |  |
| 4 | `range` | int32 BE (4 байта) | int | rotl 16 |  |

<a id="marktargetcommand"></a>
### MarkTargetCommand

| | |
|---|---|
| id | `281` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `userId` | int32 BE (4 байта) | int | rotl 30 |  |
| 2 | `targetId` | int32 BE (4 байта) | int | rotl 13 |  |
| 3 | `positionX` | int32 BE (4 байта) | int | rotl 5 |  |
| 4 | `positionY` | int32 BE (4 байта) | int | rotl 2 |  |

<a id="memberdestructioncommand"></a>
### MemberDestructionCommand

| | |
|---|---|
| id | `-17162` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `victimId` | int32 BE (4 байта) | int | rotl 12 |  |

<a id="memberjumpcommand"></a>
### MemberJumpCommand

| | |
|---|---|
| id | `25019` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `fromMapId` | int32 BE (4 байта) | int | rotl 9 |  |
| 2 | `toMapId` | int32 BE (4 байта) | int | rotl 25 |  |
| 3 | `memberId` | int32 BE (4 байта) | int | rotl 20 |  |

<a id="memberleavecommand"></a>
### MemberLeaveCommand

| | |
|---|---|
| id | `1403` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `playerId` | int32 BE (4 байта) | int | rotl 3 |  |
| 2 | `reason` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `LEAVEREASON_NONE` | int | `0` |
| `LEAVEREASON_LEAVE` | int | `1` |
| `LEAVEREASON_KICK` | int | `2` |
| `LEAVEREASON__MAX` | int | `3` |

<a id="menucategoryinitializationcommand"></a>
### MenuCategoryInitializationCommand

| | |
|---|---|
| id | `-25902` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [MenuInitializationCommand](commands.md#menuinitializationcommand) |
| в записях сессий | не встречался |
| в коде бота | `World` |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `menuItems` | массив модулей: длина u8, у каждого int16 id + поля | vector.<menuiteminitializationcommand> |  | элементы — [MenuItemInitializationCommand](commands.md#menuiteminitializationcommand) или наследники |
| 2 | `categoryId` | строка: u16 длина + UTF-8 | string |  |  |

<a id="menuinitializationcommand"></a>
### MenuInitializationCommand

| | |
|---|---|
| id | `21020` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 45 |
| в коде бота | `World`, `WorldSnapshot` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `categories` | массив модулей: длина u8, у каждого int16 id + поля | vector.<menucategoryinitializationcommand> |  | элементы — [MenuCategoryInitializationCommand](commands.md#menucategoryinitializationcommand) или наследники |
| 2 | `itemBarPosition` | строка: u16 длина + UTF-8 | string |  |  |
| 3 | `slotBars` | массив модулей: длина u8, у каждого int16 id + поля | vector.<slotbarinitializationcommand> |  | элементы — [SlotBarInitializationCommand](commands.md#slotbarinitializationcommand) или наследники |

<a id="menuitemcooldowngrouptimercommand"></a>
### MenuItemCooldownGroupTimerCommand

| | |
|---|---|
| id | `-21444` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 244 |
| в коде бота | `World`, `WorldSnapshot` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `timerState` | модуль: int16 id + поля (0 — null) | timerstatemodule |  | [TimerStateModule](modules.md#timerstatemodule) |
| 2 | `maxTime` | float64 BE (8 байт) | number |  |  |
| 3 | `time` | float64 BE (8 байт) | number |  |  |
| 4 | `cooldownType` | модуль: int16 id + поля (0 — null) | cooldowntypemodule |  | [CooldownTypeModule](modules.md#cooldowntypemodule) |

<a id="menuiteminitializationcommand"></a>
### MenuItemInitializationCommand

| | |
|---|---|
| id | `-18947` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [MenuCategoryInitializationCommand](commands.md#menucategoryinitializationcommand) |
| в записях сессий | не встречался |
| в коде бота | `World` |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `cooldownGroup` | модуль: int16 id + поля (0 — null) | cooldowntypemodule |  | [CooldownTypeModule](modules.md#cooldowntypemodule) |
| 2 | `status` | модуль: int16 id + поля (0 — null) | menuitemstatuscommand |  | [MenuItemStatusCommand](commands.md#menuitemstatuscommand) |
| 3 | `showTooltipCooldownTimer` | bool (1 байт: 0/1) | boolean |  |  |
| 4 | `counterType` | int16 BE (2 байта) | short |  |  |
| 5 | `defaultIndex` | int32 BE (4 байта) | int | rotl 12 |  |
| 6 | `timer` | модуль: int16 id + поля (0 — null) | menuitemtimercommand |  | [MenuItemTimerCommand](commands.md#menuitemtimercommand) |
| 7 | `actionStyle` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `ACTIONSTYLE_ONE_SHOT` | int | `0` |
| `ACTIONSTYLE_TOGGLE` | int | `1` |
| `ACTIONSTYLE_SELECTION` | int | `2` |
| `ACTIONSTYLE_TIMER` | int | `3` |
| `ACTIONSTYLE__MAX` | int | `4` |
| `COUNTERTYPE_NONE` | int | `0` |
| `COUNTERTYPE_NUMBER` | int | `1` |
| `COUNTERTYPE_BAR` | int | `2` |
| `COUNTERTYPE_DOTS` | int | `3` |
| `COUNTERTYPE__MAX` | int | `4` |

<a id="menuitemstatuscommand"></a>
### MenuItemStatusCommand

| | |
|---|---|
| id | `18645` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| встречается внутри | [MenuItemInitializationCommand](commands.md#menuiteminitializationcommand) |
| в записях сессий | клиент→сервер 0, сервер→клиент 17221 |
| в коде бота | `MirrorCapture`, `World` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `counterValue` | float64 BE (8 байт) | number |  |  |
| 2 | `maxCounterValue` | float64 BE (8 байт) | number |  |  |
| 3 | `menuItemId` | строка: u16 длина + UTF-8 | string |  |  |
| 4 | `buyable` | bool (1 байт: 0/1) | boolean |  |  |
| 5 | `blocked` | bool (1 байт: 0/1) | boolean |  |  |
| 6 | `selected` | bool (1 байт: 0/1) | boolean |  |  |
| 7 | `available` | bool (1 байт: 0/1) | boolean |  |  |
| 8 | `visible` | bool (1 байт: 0/1) | boolean |  |  |
| 9 | `toolTipItemBar` | модуль: int16 id + поля (0 — null) | messagekeylistwildcardcommand |  | [MessageKeyListWildcardCommand](commands.md#messagekeylistwildcardcommand) |
| 10 | `toolTipSlotBar` | модуль: int16 id + поля (0 — null) | messagekeylistwildcardcommand |  | [MessageKeyListWildcardCommand](commands.md#messagekeylistwildcardcommand) |
| 11 | `counterStyle` | int16 BE (2 байта) | short |  |  |
| 12 | `activatable` | bool (1 байт: 0/1) | boolean |  |  |
| 13 | `iconLootId` | строка: u16 длина + UTF-8 | string |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `COUNTERSTYLE_DEFAULT` | int | `0` |
| `COUNTERSTYLE_RED` | int | `1` |
| `COUNTERSTYLE_GREEN` | int | `2` |
| `COUNTERSTYLE_YELLOW` | int | `3` |
| `COUNTERSTYLE_BLUE` | int | `4` |
| `COUNTERSTYLE_CYAN` | int | `5` |
| `COUNTERSTYLE_ORANGE` | int | `6` |
| `COUNTERSTYLE__MAX` | int | `7` |

<a id="menuitemtimercommand"></a>
### MenuItemTimerCommand

| | |
|---|---|
| id | `31096` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| встречается внутри | [MenuItemInitializationCommand](commands.md#menuiteminitializationcommand) |
| в записях сессий | клиент→сервер 0, сервер→клиент 9669 |
| в коде бота | `MirrorCapture`, `World` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `menuItemId` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `timerState` | модуль: int16 id + поля (0 — null) | timerstatemodule |  | [TimerStateModule](modules.md#timerstatemodule) |
| 3 | `activatable` | bool (1 байт: 0/1) | boolean |  |  |
| 4 | `time` | float64 BE (8 байт) | number |  |  |
| 5 | `maxTime` | float64 BE (8 байт) | number |  |  |

<a id="menuitemtooltipreplacementcommand"></a>
### MenuItemToolTipReplacementCommand

| | |
|---|---|
| id | `405` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `key` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `value` | строка: u16 длина + UTF-8 | string |  |  |

<a id="messagecommand"></a>
### MessageCommand

| | |
|---|---|
| id | `-18076` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 51 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `messageModule` | модуль: int16 id + поля (0 — null) | messagemodule |  | [MessageModule](modules.md#messagemodule) |
| 2 | `displayStyle` | int16 BE (2 байта) | short |  |  |
| 3 | `displayTarget` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `DISPLAYTARGET_LOG` | int | `0` |
| `DISPLAYTARGET_SCREEN` | int | `1` |
| `DISPLAYTARGET_BOTH` | int | `2` |
| `DISPLAYTARGET__MAX` | int | `3` |
| `DISPLAYSTYLE_BIG` | int | `0` |
| `DISPLAYSTYLE_NORMAL` | int | `1` |
| `DISPLAYSTYLE__MAX` | int | `2` |

<a id="messagegameeventcommand"></a>
### MessageGameEventCommand

| | |
|---|---|
| id | `176` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `messageKey` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `wildCard` | строка: u16 длина + UTF-8 | string |  |  |
| 3 | `replacementValue` | строка: u16 длина + UTF-8 | string |  |  |

<a id="messagekeylistwildcardcommand"></a>
### MessageKeyListWildcardCommand

| | |
|---|---|
| id | `-8618` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [ItemCommand](commands.md#itemcommand), [MapAssetActionAvailableCommand](commands.md#mapassetactionavailablecommand), [MenuItemStatusCommand](commands.md#menuitemstatuscommand), [QuestGiverModule](modules.md#questgivermodule), [WindowItemCommand](commands.md#windowitemcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `commandList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<messagekeylistwildcardmodule> |  | элементы — [MessageKeyListWildcardModule](modules.md#messagekeylistwildcardmodule) или наследники |

<a id="messagelocalizedcommand"></a>
### MessageLocalizedCommand

| | |
|---|---|
| id | `46` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [JackpotArenaMatchResultCommand](commands.md#jackpotarenamatchresultcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `messageKey` | строка: u16 длина + UTF-8 | string |  |  |

<a id="messagelocalizedwildcardcommand"></a>
### MessageLocalizedWildcardCommand

| | |
|---|---|
| id | `47` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [KillScreenOptionModule](modules.md#killscreenoptionmodule), [LogMessageCommand](commands.md#logmessagecommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `baseKey` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `baseKeyType` | модуль: int16 id + поля (0 — null) | replacementtypemodule |  | [ReplacementTypeModule](modules.md#replacementtypemodule) |
| 3 | `wildCardReplacements` | массив модулей: длина u8, у каждого int16 id + поля | vector.<messagewildcardreplacementmodule> |  | элементы — [MessageWildcardReplacementModule](modules.md#messagewildcardreplacementmodule) или наследники |

<a id="messagemapeventcommand"></a>
### MessageMapEventCommand

| | |
|---|---|
| id | `174` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `type` | int16 BE (2 байта) | short |  |  |
| 2 | `priority` | int32 BE (4 байта) | int | rotl 21 |  |
| 3 | `message` | строка: u16 длина + UTF-8 | string |  |  |
| 4 | `replacementObjectList` | массив: длина u8, элементы строка: u16 длина + UTF-8 | vector.<string> |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `MESSAGETYPE_STANDARD` | int | `0` |
| `MESSAGETYPE__MAX` | int | `1` |

<a id="mileagemarketbuycommand"></a>
### MileageMarketBuyCommand

| | |
|---|---|
| id | `13798` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `paymentLink` | строка: u16 длина + UTF-8 | string |  |  |

<a id="mileagemarketinfocommand"></a>
### MileageMarketInfoCommand

| | |
|---|---|
| id | `-10361` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `exchangePackages` | массив модулей: длина u8, у каждого int16 id + поля | vector.<mileagemarketpackagemodule> |  | элементы — [MileageMarketPackageModule](modules.md#mileagemarketpackagemodule) или наследники |
| 2 | `packageList` | массив: длина u8, элементы строка: u16 длина + UTF-8 | vector.<string> |  |  |
| 3 | `timeToEventEnd` | float64 BE (8 байт) | number |  |  |
| 4 | `coinCount` | int32 BE (4 байта) | int | rotl 7 |  |

<a id="mileagemarketinfoupdatecommand"></a>
### MileageMarketInfoUpdateCommand

| | |
|---|---|
| id | `26003` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `coinCount` | int32 BE (4 байта) | int | rotl 21 |  |

<a id="mileagemarketinsufficientresourcescommand"></a>
### MileageMarketInsufficientResourcesCommand

| | |
|---|---|
| id | `-9019` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело пустое: на проводе только `id:int16`.

<a id="mileagemarketpackageupdatecommand"></a>
### MileageMarketPackageUpdateCommand

| | |
|---|---|
| id | `-370` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `claimedDiscountSteps` | int32 BE (4 байта) | int | rotl 13 |  |
| 2 | `packageID` | строка: u16 длина + UTF-8 | string |  |  |
| 3 | `isBought` | bool (1 байт: 0/1) | boolean |  |  |

<a id="miniclientrewarddayinfocommand"></a>
### MiniClientRewardDayInfoCommand

| | |
|---|---|
| id | `18739` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 1 |
| в коде бота | `MiniClientReward` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `daysClaimed` | int16 BE (2 байта) | short | rotl 1 |  |
| 2 | `isClaimable` | bool (1 байт: 0/1) | boolean |  |  |

<a id="miniclientrewardinfocommand"></a>
### MiniClientRewardInfoCommand

| | |
|---|---|
| id | `312` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 16 |
| в коде бота | `MiniClientReward` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `isClaimable` | bool (1 байт: 0/1) | boolean |  |  |
| 2 | `daysClaimed` | int16 BE (2 байта) | short | rotl 13 |  |
| 3 | `rewardList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<miniclientitemrewardmodule> |  | элементы — [MiniClientItemRewardModule](modules.md#miniclientitemrewardmodule) или наследники |
| 4 | `timeToEndEvent` | float64 BE (8 байт) | number |  |  |

<a id="modulestatusupdatecommand"></a>
### ModuleStatusUpdateCommand

| | |
|---|---|
| id | `7002` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `asteroidId` | int32 BE (4 байта) | int | rotl 24 |  |
| 2 | `slotId` | int32 BE (4 байта) | int | rotl 30 |  |
| 3 | `hitpoints` | int32 BE (4 байта) | int | rotl 1 |  |
| 4 | `hitpointsMax` | int32 BE (4 байта) | int | rotl 20 |  |
| 5 | `shield` | int32 BE (4 байта) | int | rotl 25 |  |
| 6 | `shieldMax` | int32 BE (4 байта) | int | rotl 14 |  |
| 7 | `emergencyRepairSecondsLeft` | int32 BE (4 байта) | int | rotl 13 |  |
| 8 | `emergencyRepairSecondsTotal` | int32 BE (4 байта) | int | rotl 28 |  |

<a id="monthlydeluxedayinfocommand"></a>
### MonthlyDeluxeDayInfoCommand

| | |
|---|---|
| id | `-20598` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [MonthlyDeluxeInfoCommand](commands.md#monthlydeluxeinfocommand) |
| в записях сессий | не встречался |
| в коде бота | `DeluxeCalendar` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `isClaimable` | bool (1 байт: 0/1) | boolean |  |  |
| 2 | `today` | int16 BE (2 байта) | short | rotl 12 |  |
| 3 | `daysClaimed` | массив: длина u8, элементы int16 BE (2 байта) | vector.<int> | rotl 1 |  |

<a id="monthlydeluxeinfocommand"></a>
### MonthlyDeluxeInfoCommand

| | |
|---|---|
| id | `-13258` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 32 |
| в коде бота | `DeluxeCalendar` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `timeInfoCommand` | модуль: int16 id + поля (0 — null) | monthlydeluxetimeinfocommand |  | [MonthlyDeluxeTimeInfoCommand](commands.md#monthlydeluxetimeinfocommand) |
| 2 | `rewardList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<monthlydeluxerewardmodule> |  | элементы — [MonthlyDeluxeRewardModule](modules.md#monthlydeluxerewardmodule) или наследники |
| 3 | `dayInfoCommand` | модуль: int16 id + поля (0 — null) | monthlydeluxedayinfocommand |  | [MonthlyDeluxeDayInfoCommand](commands.md#monthlydeluxedayinfocommand) |

<a id="monthlydeluxetimeinfocommand"></a>
### MonthlyDeluxeTimeInfoCommand

| | |
|---|---|
| id | `-22530` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [MonthlyDeluxeInfoCommand](commands.md#monthlydeluxeinfocommand) |
| в записях сессий | не встречался |
| в коде бота | `DeluxeCalendar` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `timeToPassEnd` | float64 BE (8 байт) | number |  |  |

<a id="movecommand"></a>
### MoveCommand

| | |
|---|---|
| id | `90` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 51477 |
| в коде бота | `GameConnection`, `MirrorCapture`, `MirrorServer`, `PacketWindow`, `World` (создаёт, разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `userId` | int32 BE (4 байта) | int | rotl 16 |  |
| 2 | `x` | int32 BE (4 байта) | int | rotl 13 |  |
| 3 | `y` | int32 BE (4 байта) | int | rotl 16 |  |
| 4 | `timeToTarget` | int32 BE (4 байта) | int | rotl 18 |  |

<a id="namechangecommand"></a>
### NameChangeCommand

| | |
|---|---|
| id | `-22524` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | `World` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `newName` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `userId` | int32 BE (4 байта) | int | rotl 2 |  |

<a id="newquestsavailablecommand"></a>
### NewQuestsAvailableCommand

| | |
|---|---|
| id | `911` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `newQuestIds` | массив: длина u8, элементы int32 BE (4 байта) | vector.<int> | rotl 10 |  |

<a id="normaltipscommand"></a>
### NormalTipsCommand

| | |
|---|---|
| id | `31227` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `messageKey` | строка: u16 длина + UTF-8 | string |  |  |

<a id="notifynewdiplocommand"></a>
### NotifyNewDiploCommand

| | |
|---|---|
| id | `6131` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `command` | модуль: int16 id + поля (0 — null) | clandiploinfocommand |  | [ClanDiploInfoCommand](commands.md#clandiploinfocommand) |

<a id="notifynewdiploreqcommand"></a>
### NotifyNewDiploReqCommand

| | |
|---|---|
| id | `14868` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `command` | модуль: int16 id + поля (0 — null) | clandiploinfocommand |  | [ClanDiploInfoCommand](commands.md#clandiploinfocommand) |

<a id="npceventbossinfocommand"></a>
### NpcEventBossInfoCommand

| | |
|---|---|
| id | `-21817` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [NpcEventInfoCommand](commands.md#npceventinfocommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `bossCount` | int32 BE (4 байта) | int | rotl 3 |  |
| 2 | `leftToKill` | int32 BE (4 байта) | int | rotl 4 |  |

<a id="npceventinfocommand"></a>
### NpcEventInfoCommand

| | |
|---|---|
| id | `-6853` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `type` | int16 BE (2 байта) | short |  |  |
| 2 | `textKey` | строка: u16 длина + UTF-8 | string |  |  |
| 3 | `bossInfoCommand` | модуль: int16 id + поля (0 — null) | npceventbossinfocommand |  | [NpcEventBossInfoCommand](commands.md#npceventbossinfocommand) |
| 4 | `npcID` | int32 BE (4 байта) | int | rotl 1 |  |
| 5 | `timeInfoCommand` | модуль: int16 id + поля (0 — null) | npceventtimeinfocommand |  | [NpcEventTimeInfoCommand](commands.md#npceventtimeinfocommand) |

Константы:

| имя | тип | значение |
|---|---|---|
| `WINDOWTYPE_STANDARD` | int | `0` |
| `WINDOWTYPE_STANDARD_NO_BOSS` | int | `1` |
| `WINDOWTYPE_NO_WINDOW` | int | `2` |
| `WINDOWTYPE__MAX` | int | `3` |

<a id="npceventtimeinfocommand"></a>
### NpcEventTimeInfoCommand

| | |
|---|---|
| id | `22330` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [NpcEventInfoCommand](commands.md#npceventinfocommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `timeToEndSpawn` | float64 BE (8 байт) | number |  |  |
| 2 | `timeToNextSpawn` | float64 BE (8 байт) | number |  |  |

<a id="npcundockcommand"></a>
### NpcUndockCommand

| | |
|---|---|
| id | `11902` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `motherShipId` | int32 BE (4 байта) | int | rotl 2 |  |
| 2 | `minionId` | int32 BE (4 байта) | int | rotl 16 |  |

<a id="oretradeinfocommand"></a>
### OreTradeInfoCommand

| | |
|---|---|
| id | `-24142` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 2 |
| в коде бота | `CargoCare`, `World` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `type` | int16 BE (2 байта) | short |  |  |
| 2 | `enduriumPrice` | int32 BE (4 байта) | int | rotl 16 |  |
| 3 | `prometidPrice` | int32 BE (4 байта) | int | rotl 7 |  |
| 4 | `promeriumPrice` | int32 BE (4 байта) | int | rotl 21 |  |
| 5 | `prometiumPrice` | int32 BE (4 байта) | int | rotl 15 |  |
| 6 | `osmiumPrice` | int32 BE (4 байта) | int | rotl 11 |  |
| 7 | `palladiumExchangeRate` | int32 BE (4 байта) | int | rotl 19 |  |
| 8 | `duraniumPrice` | int32 BE (4 байта) | int | rotl 12 |  |
| 9 | `sepromPrice` | int32 BE (4 байта) | int | rotl 22 |  |
| 10 | `terbiumPrice` | int32 BE (4 байта) | int | rotl 28 |  |
| 11 | `remainingCharges` | int32 BE (4 байта) | int | rotl 30 |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `TRADETYPE_INACTIVE` | int | `0` |
| `TRADETYPE_SPACE_STATION` | int | `1` |
| `TRADETYPE_DRONE` | int | `2` |
| `TRADETYPE_PET` | int | `3` |
| `TRADETYPE_BATTLE_STATION` | int | `4` |
| `TRADETYPE_PIRATE_STATION` | int | `5` |
| `TRADETYPE_GROUP_GATE_STATION` | int | `6` |
| `TRADETYPE__MAX` | int | `7` |

<a id="outofbattlestationrangecommand"></a>
### OutOfBattleStationRangeCommand

| | |
|---|---|
| id | `6015` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 25 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `battleStationId` | int32 BE (4 байта) | int | rotl 1 |  |

<a id="pagerefreshcommand"></a>
### PageRefreshCommand

| | |
|---|---|
| id | `4437` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `pageType` | int16 BE (2 байта) | short |  |  |
| 2 | `openPage` | bool (1 байт: 0/1) | boolean |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `PAGETYPE_TECH_FACTORY` | int | `0` |
| `PAGETYPE__MAX` | int | `1` |

<a id="passeventcommand"></a>
### PassEventCommand

| | |
|---|---|
| id | `-26565` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| наследники | [TrinityTrialsPassCommand](commands.md#trinitytrialspasscommand), [VoyagersPassCommand](commands.md#voyagerspasscommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `nextLevelExp` | int32 BE (4 байта) | int | rotl 25 |  |
| 2 | `currentLevel` | int32 BE (4 байта) | int | rotl 22 |  |
| 3 | `normalItemList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<passitemmodule> |  | элементы — [PassItemModule](modules.md#passitemmodule) или наследники |
| 4 | `vipItemList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<passitemmodule> |  | элементы — [PassItemModule](modules.md#passitemmodule) или наследники |
| 5 | `currentExp` | int32 BE (4 байта) | int | rotl 29 |  |
| 6 | `vipParams` | массив: длина u8, элементы int32 BE (4 байта) | vector.<int> | rotl 24 |  |
| 7 | `isVip` | bool (1 байт: 0/1) | boolean |  |  |
| 8 | `remainSeconds` | int32 BE (4 байта) | int | rotl 26 |  |

<a id="payloadescortinfocommand"></a>
### PayloadEscortInfoCommand

| | |
|---|---|
| id | `-1393` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 8 |
| в коде бота | `World`, `WorldSnapshot` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `timeInfoCommand` | модуль: int16 id + поля (0 — null) | payloadescorttimeinfocommand |  | [PayloadEscortTimeInfoCommand](commands.md#payloadescorttimeinfocommand) |
| 2 | `isInSession` | bool (1 байт: 0/1) | boolean |  |  |
| 3 | `keyInfoCommand` | модуль: int16 id + поля (0 — null) | payloadescortkeyinfocommand |  | [PayloadEscortKeyInfoCommand](commands.md#payloadescortkeyinfocommand) |
| 4 | `totalScore` | int32 BE (4 байта) | int | rotl 16 |  |
| 5 | `playerRankRanges` | массив модулей: длина u8, у каждого int16 id + поля | vector.<rankrewardrangemodule> |  | элементы — [RankRewardRangeModule](modules.md#rankrewardrangemodule) или наследники |

<a id="payloadescortkeyinfocommand"></a>
### PayloadEscortKeyInfoCommand

| | |
|---|---|
| id | `-17666` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [PayloadEscortInfoCommand](commands.md#payloadescortinfocommand) |
| в записях сессий | не встречался |
| в коде бота | `World`, `WorldSnapshot` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `keyCount` | int32 BE (4 байта) | int | rotl 22 |  |

<a id="payloadescortscorecommand"></a>
### PayloadEscortScoreCommand

| | |
|---|---|
| id | `21693` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | `World`, `WorldSnapshot` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `runScore` | int32 BE (4 байта) | int | rotl 6 |  |
| 2 | `totalScore` | int32 BE (4 байта) | int | rotl 14 |  |

<a id="payloadescorttimeinfocommand"></a>
### PayloadEscortTimeInfoCommand

| | |
|---|---|
| id | `5336` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| встречается внутри | [PayloadEscortInfoCommand](commands.md#payloadescortinfocommand) |
| в записях сессий | клиент→сервер 0, сервер→клиент 2 |
| в коде бота | `MimesisModule`, `World`, `WorldSnapshot` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `timeToSessionEnd` | float64 BE (8 байт) | number |  |  |
| 2 | `timeToNextSpawn` | float64 BE (8 байт) | number |  |  |
| 3 | `timeToGateClose` | float64 BE (8 байт) | number |  |  |

<a id="payoutclancommand"></a>
### PayoutClanCommand

| | |
|---|---|
| id | `17463` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `clanInfoCommand` | модуль: int16 id + поля (0 — null) | claninfocommand |  | [ClanInfoCommand](commands.md#claninfocommand) |
| 2 | `success` | bool (1 байт: 0/1) | boolean |  |  |
| 3 | `clanTaxLogCommand` | модуль: int16 id + поля (0 — null) | clantaxlogcommand |  | [ClanTaxLogCommand](commands.md#clantaxlogcommand) |
| 4 | `errorMsg` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |

<a id="performancetrackinggetcommand"></a>
### PerformanceTrackingGetCommand

| | |
|---|---|
| id | `149` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело пустое: на проводе только `id:int16`.

<a id="petactivationcommand"></a>
### PetActivationCommand

| | |
|---|---|
| id | `232` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 99 |
| в коде бота | `World` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `ownerId` | int32 BE (4 байта) | int | rotl 25 |  |
| 2 | `petId` | int32 BE (4 байта) | int | rotl 11 |  |
| 3 | `petDesignId` | int16 BE (2 байта) | short | rotl 3 |  |
| 4 | `expansionStage` | int16 BE (2 байта) | short | rotl 10 |  |
| 5 | `petName` | строка: u16 длина + UTF-8 | string |  |  |
| 6 | `petFactionId` | int16 BE (2 байта) | short | rotl 5 |  |
| 7 | `petClanID` | int32 BE (4 байта) | int | rotl 18 |  |
| 8 | `petLevel` | int16 BE (2 байта) | short | rotl 8 |  |
| 9 | `clanTag` | строка: u16 длина + UTF-8 | string |  |  |
| 10 | `clanRelationship` | модуль: int16 id + поля (0 — null) | clanrelationmodule |  | [ClanRelationModule](modules.md#clanrelationmodule) |
| 11 | `x` | int32 BE (4 байта) | short | rotl 30 |  |
| 12 | `y` | int32 BE (4 байта) | int | rotl 5 |  |
| 13 | `petSpeed` | int32 BE (4 байта) | int | rotl 21 |  |
| 14 | `isInIdleMode` | bool (1 байт: 0/1) | boolean |  |  |
| 15 | `isVisible` | bool (1 байт: 0/1) | boolean |  |  |
| 16 | `minimapStrategyModule` | модуль: int16 id + поля (0 — null) | minimapstrategymodule |  | [MinimapStrategyModule](modules.md#minimapstrategymodule) |

<a id="petblockuicommand"></a>
### PetBlockUICommand

| | |
|---|---|
| id | `246` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 2 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `blocked` | bool (1 байт: 0/1) | boolean |  |  |
| 2 | `blockAll` | bool (1 байт: 0/1) | boolean |  |  |

<a id="petbuffcommand"></a>
### PetBuffCommand

| | |
|---|---|
| id | `239` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 6 |
| в коде бота | `World`, `WorldSnapshot` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `effectAction` | int16 BE (2 байта) | short |  |  |
| 2 | `effectId` | int16 BE (2 байта) | short | rotl 3 |  |
| 3 | `addingParameters` | массив: длина u8, элементы int32 BE (4 байта) | vector.<int> | rotl 28 |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `ACTION_ADD` | int | `0` |
| `ACTION_REMOVE` | int | `1` |
| `ACTION__MAX` | int | `2` |

<a id="petdeactivationcommand"></a>
### PetDeactivationCommand

| | |
|---|---|
| id | `156` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 9 |
| в коде бота | `World`, `WorldSnapshot` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `petId` | int32 BE (4 байта) | int | rotl 9 |  |

<a id="petevasioncommand"></a>
### PetEvasionCommand

| | |
|---|---|
| id | `228` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 21 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `petId` | int32 BE (4 байта) | int | rotl 8 |  |
| 2 | `evasionActive` | bool (1 байт: 0/1) | boolean |  |  |

<a id="petexperiencepointsupdatecommand"></a>
### PetExperiencePointsUpdateCommand

| | |
|---|---|
| id | `159` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `currentExperiencePoints` | float64 BE (8 байт) | number |  |  |
| 2 | `maxExperiencePoints` | float64 BE (8 байт) | number |  |  |

<a id="petfuelupdatecommand"></a>
### PetFuelUpdateCommand

| | |
|---|---|
| id | `162` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 11 |
| в коде бота | `World` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `petFuelNow` | int32 BE (4 байта) | int | rotl 1 |  |
| 2 | `petFuelMax` | int32 BE (4 байта) | int | rotl 29 |  |

<a id="petgearactivationchangecommand"></a>
### PetGearActivationChangeCommand

| | |
|---|---|
| id | `19650` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `active` | bool (1 байт: 0/1) | boolean |  |  |
| 2 | `gearType` | модуль: int16 id + поля (0 — null) | petgeartypemodule |  | [PetGearTypeModule](modules.md#petgeartypemodule) |

<a id="petgearaddcommand"></a>
### PetGearAddCommand

| | |
|---|---|
| id | `234` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 133 |
| в коде бота | `PetCare`, `World`, `WorldSnapshot` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `gearType` | модуль: int16 id + поля (0 — null) | petgeartypemodule |  | [PetGearTypeModule](modules.md#petgeartypemodule) |
| 2 | `level` | int32 BE (4 байта) | int | rotl 8 |  |
| 3 | `amount` | int32 BE (4 байта) | int | rotl 12 |  |
| 4 | `enabled` | bool (1 байт: 0/1) | boolean |  |  |

<a id="petgearremovecommand"></a>
### PetGearRemoveCommand

| | |
|---|---|
| id | `233` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | `World` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `gearType` | модуль: int16 id + поля (0 — null) | petgeartypemodule |  | [PetGearTypeModule](modules.md#petgeartypemodule) |
| 2 | `level` | int32 BE (4 байта) | int | rotl 21 |  |
| 3 | `amount` | int32 BE (4 байта) | int | rotl 30 |  |

<a id="petgearresetcommand"></a>
### PetGearResetCommand

| | |
|---|---|
| id | `235` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 22 |
| в коде бота | `World` (разбирает) |

Тело пустое: на проводе только `id:int16`.

<a id="petgearselectcommand"></a>
### PetGearSelectCommand

| | |
|---|---|
| id | `236` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 59 |
| в коде бота | `PetCare`, `World`, `WorldSnapshot` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `gearType` | модуль: int16 id + поля (0 — null) | petgeartypemodule |  | [PetGearTypeModule](modules.md#petgeartypemodule) |
| 2 | `optionalParams` | массив: длина u8, элементы int32 BE (4 байта) | vector.<int> | rotl 3 |  |

<a id="petharvesteffectcommand"></a>
### PetHarvestEffectCommand

| | |
|---|---|
| id | `241` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело пустое: на проводе только `id:int16`.

<a id="petheatupdatecommand"></a>
### PetHeatUpdateCommand

| | |
|---|---|
| id | `15226` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 10 |
| в коде бота | `World` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `heatLevel` | int32 BE (4 байта) | int | rotl 21 |  |
| 2 | `heatState` | int16 BE (2 байта) | short |  |  |
| 3 | `petHeatAmountMax` | float32 BE (4 байта) | number |  |  |
| 4 | `petHeatAmount` | float32 BE (4 байта) | number |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `HEATSTATE_GAINING_HEAT` | int | `0` |
| `HEATSTATE_IN_COOLING_DELAY` | int | `1` |
| `HEATSTATE_LOSING_HEAT` | int | `2` |
| `HEATSTATE__MAX` | int | `3` |

<a id="petheroactivationcommand"></a>
### PetHeroActivationCommand

| | |
|---|---|
| id | `155` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 7 |
| в коде бота | `World`, `WorldSnapshot` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `ownerId` | int32 BE (4 байта) | int | rotl 14 |  |
| 2 | `petId` | int32 BE (4 байта) | int | rotl 27 |  |
| 3 | `shipType` | int16 BE (2 байта) | short | rotl 15 |  |
| 4 | `expansionStage` | int16 BE (2 байта) | short | rotl 11 |  |
| 5 | `petName` | строка: u16 длина + UTF-8 | string |  |  |
| 6 | `factionId` | int16 BE (2 байта) | short | rotl 15 |  |
| 7 | `clanId` | int32 BE (4 байта) | int | rotl 12 |  |
| 8 | `petLevel` | int16 BE (2 байта) | short | rotl 7 |  |
| 9 | `clanTag` | строка: u16 длина + UTF-8 | string |  |  |
| 10 | `x` | int32 BE (4 байта) | short | rotl 20 |  |
| 11 | `y` | int32 BE (4 байта) | short | rotl 11 |  |
| 12 | `petSpeed` | int32 BE (4 байта) | int | rotl 9 |  |
| 13 | `minimapStrategyModule` | модуль: int16 id + поля (0 — null) | minimapstrategymodule |  | [MinimapStrategyModule](modules.md#minimapstrategymodule) |

<a id="pethitpointsupdatecommand"></a>
### PetHitpointsUpdateCommand

| | |
|---|---|
| id | `158` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 25 |
| в коде бота | `MirrorCapture`, `PacketWindow`, `World` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `hitpointsNow` | int32 BE (4 байта) | int | rotl 19 |  |
| 2 | `hitpointsMax` | int32 BE (4 байта) | int | rotl 24 |  |
| 3 | `useRepairGear` | bool (1 байт: 0/1) | boolean |  |  |

<a id="petidlemodecommand"></a>
### PetIdleModeCommand

| | |
|---|---|
| id | `242` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 2 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `petId` | int32 BE (4 байта) | int | rotl 18 |  |
| 2 | `isIdle` | bool (1 байт: 0/1) | boolean |  |  |

<a id="petinitializationcommand"></a>
### PetInitializationCommand

| | |
|---|---|
| id | `229` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 42 |
| в коде бота | `World`, `WorldSnapshot` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `hasPet` | bool (1 байт: 0/1) | boolean |  |  |
| 2 | `hasFuel` | bool (1 байт: 0/1) | boolean |  |  |
| 3 | `petIsAlive` | bool (1 байт: 0/1) | boolean |  |  |

<a id="petisdestroyedcommand"></a>
### PetIsDestroyedCommand

| | |
|---|---|
| id | `227` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | `World` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `destroyedType` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `DESTROYEDTYPE_NONE` | int | `0` |
| `DESTROYEDTYPE_USED_KAMIKAZE` | int | `1` |
| `DESTROYEDTYPE__MAX` | int | `2` |

<a id="petlaserattackstopcommand"></a>
### PetLaserAttackStopCommand

| | |
|---|---|
| id | `243` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 692 |
| в коде бота | `MirrorCapture` |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `petId` | int32 BE (4 байта) | int | rotl 14 |  |

<a id="petlevelupdatecommand"></a>
### PetLevelUpdateCommand

| | |
|---|---|
| id | `160` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | `World` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `petLevel` | int16 BE (2 байта) | short | rotl 2 |  |
| 2 | `petExperiencePointsUntilNextLevel` | float64 BE (8 байт) | number |  |  |
| 3 | `designId` | int16 BE (2 байта) | short |  |  |
| 4 | `expansionStage` | int16 BE (2 байта) | short | rotl 3 |  |

<a id="petlocatorgearinitializationcommand"></a>
### PetLocatorGearInitializationCommand

| | |
|---|---|
| id | `166` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 124 |
| в коде бота | `BehemothModule`, `World`, `WorldSnapshot` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `locatorType` | модуль: int16 id + поля (0 — null) | petgeartypemodule |  | [PetGearTypeModule](modules.md#petgeartypemodule) |
| 2 | `possibleTargetValues` | массив: длина u8, элементы int32 BE (4 байта) | vector.<int> | rotl 27 |  |

<a id="petoutoffuelcommand"></a>
### PetOutOfFuelCommand

| | |
|---|---|
| id | `226` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | `World` (разбирает) |

Тело пустое: на проводе только `id:int16`.

<a id="petpurchasedcommand"></a>
### PetPurchasedCommand

| | |
|---|---|
| id | `231` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело пустое: на проводе только `id:int16`.

<a id="petrepaircompletecommand"></a>
### PetRepairCompleteCommand

| | |
|---|---|
| id | `230` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | `World` (разбирает) |

Тело пустое: на проводе только `id:int16`.

<a id="petshieldupdatecommand"></a>
### PetShieldUpdateCommand

| | |
|---|---|
| id | `161` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 73 |
| в коде бота | `MirrorCapture`, `PacketWindow`, `World` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `petShieldNow` | int32 BE (4 байта) | int | rotl 19 |  |
| 2 | `petShieldMax` | int32 BE (4 байта) | int | rotl 6 |  |

<a id="petstatuscommand"></a>
### PetStatusCommand

| | |
|---|---|
| id | `157` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 176 |
| в коде бота | `World` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `petId` | int32 BE (4 байта) | int | rotl 11 |  |
| 2 | `petLevel` | int32 BE (4 байта) | int | rotl 27 |  |
| 3 | `petExperiencePoints` | float64 BE (8 байт) | number |  |  |
| 4 | `petExperiencePointsUntilNextLevel` | float64 BE (8 байт) | number |  |  |
| 5 | `petHitPoints` | int32 BE (4 байта) | int | rotl 20 |  |
| 6 | `petHitPointsMax` | int32 BE (4 байта) | int | rotl 5 |  |
| 7 | `petShieldEnergyNow` | int32 BE (4 байта) | int | rotl 19 |  |
| 8 | `petShieldEnergyMax` | int32 BE (4 байта) | int | rotl 30 |  |
| 9 | `petCurrentFuel` | int32 BE (4 байта) | int | rotl 28 |  |
| 10 | `petMaxFuel` | int32 BE (4 байта) | int | rotl 26 |  |
| 11 | `petSpeed` | int32 BE (4 байта) | int | rotl 12 |  |
| 12 | `petName` | строка: u16 длина + UTF-8 | string |  |  |
| 13 | `petLootId` | строка: u16 длина + UTF-8 | string |  |  |

<a id="pettradewindowshowcommand"></a>
### PetTradeWindowShowCommand

| | |
|---|---|
| id | `247` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 1 |
| в коде бота | `CargoCare`, `World`, `WorldSnapshot` (разбирает) |

Тело пустое: на проводе только `id:int16`.

<a id="petuirepairbuttoncommand"></a>
### PetUIRepairButtonCommand

| | |
|---|---|
| id | `244` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | `World`, `WorldSnapshot` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `enabled` | bool (1 байт: 0/1) | boolean |  |  |
| 2 | `repairCosts` | int32 BE (4 байта) | int | rotl 1 |  |

<a id="pingcommand"></a>
### PingCommand

| | |
|---|---|
| id | `21369` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `y` | int32 BE (4 байта) | int | rotl 5 |  |
| 2 | `x` | int32 BE (4 байта) | int | rotl 13 |  |

<a id="planetcommand"></a>
### PlanetCommand

| | |
|---|---|
| id | `-22913` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [SpaceSearchEventsCommand](commands.md#spacesearcheventscommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `planetPct` | int32 BE (4 байта) | int | rotl 7 |  |
| 2 | `planetId` | int32 BE (4 байта) | int | rotl 31 |  |
| 3 | `increase` | int32 BE (4 байта) | int | rotl 9 |  |

<a id="playerinfluenceupdatecommand"></a>
### PlayerInfluenceUpdateCommand

| | |
|---|---|
| id | `15426` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `playerScore` | float64 BE (8 байт) | number |  |  |

<a id="playerqueuealreadyregisteredcommand"></a>
### PlayerQueueAlreadyRegisteredCommand

| | |
|---|---|
| id | `6672` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | `World` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `gateId` | int32 BE (4 байта) | int | rotl 26 |  |

<a id="playerqueueregistrationcommand"></a>
### PlayerQueueRegistrationCommand

| | |
|---|---|
| id | `6671` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | `World`, `WorldSnapshot` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `gateId` | int32 BE (4 байта) | int | rotl 29 |  |
| 2 | `positionInQueue` | int32 BE (4 байта) | int | rotl 11 |  |

<a id="playerupdatecommand"></a>
### PlayerUpdateCommand

| | |
|---|---|
| id | `27190` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 44 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `updates` | массив модулей: длина u8, у каждого int16 id + поля | vector.<playerattributemodule> |  | элементы — [PlayerAttributeModule](modules.md#playerattributemodule) или наследники |

<a id="playsoundcommand"></a>
### PlaySoundCommand

| | |
|---|---|
| id | `26779` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 297 |
| в коде бота | `MirrorCapture` |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `soundType` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `SOUNDTYPE_HELLSTORM_LAUNCHER_INITIATE_LOADING` | int | `0` |
| `SOUNDTYPE_HELLSTORM_LAUNCHER_LOAD` | int | `1` |
| `SOUNDTYPE_HELLSTORM_LAUNCHER_FULL` | int | `2` |
| `SOUNDTYPE_NEW_SHIP_RECEIVED` | int | `3` |
| `SOUNDTYPE_NPC_SLENDER_ATTACK` | int | `4` |
| `SOUNDTYPE_NPC_SLENDER_MENACE` | int | `5` |
| `SOUNDTYPE_NPC_SLENDER_REVEAL` | int | `6` |
| `SOUNDTYPE_NPC_SLENDER_VANISH` | int | `7` |
| `SOUNDTYPE__MAX` | int | `8` |

<a id="playvisualeffectcommand"></a>
### PlayVisualEffectCommand

| | |
|---|---|
| id | `22204` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 59 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `activatorId` | int32 BE (4 байта) | int | rotl 12 |  |
| 2 | `visualEffect` | int16 BE (2 байта) | short |  |  |
| 3 | `targetIds` | массив: длина u8, элементы int32 BE (4 байта) | vector.<int> | rotl 23 |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `VISUALEFFECTTYPE_CPU_PLAGUE_CURE_WAS_USED` | int | `0` |
| `VISUALEFFECTTYPE_PLAGUE_IMPACT` | int | `1` |
| `VISUALEFFECTTYPE_LONG_RANGE_LASER_ATTACK_PLAGUE` | int | `2` |
| `VISUALEFFECTTYPE_NORMAL_LASER_ATTACK_PLAGUE` | int | `3` |
| `VISUALEFFECTTYPE_LEECH_ATTACK_PLAGUE` | int | `4` |
| `VISUALEFFECTTYPE_SHIELD_LEECH` | int | `5` |
| `VISUALEFFECTTYPE_PET_FRIENDLY_SACRIFICE_EXPLOSION` | int | `6` |
| `VISUALEFFECTTYPE_LEECH_ATTACK_SHIELD` | int | `7` |
| `VISUALEFFECTTYPE_CANNON_SKILL_THERMAL` | int | `8` |
| `VISUALEFFECTTYPE_CANNON_SKILL_ELECTRO` | int | `9` |
| `VISUALEFFECTTYPE_SOLACE` | int | `10` |
| `VISUALEFFECTTYPE_CHSP_SHOT` | int | `11` |
| `VISUALEFFECTTYPE_CHSP_OUT_BREAK` | int | `12` |
| `VISUALEFFECTTYPE_CHSP_HIT` | int | `13` |
| `VISUALEFFECTTYPE_CHSP_W_SHOT` | int | `14` |
| `VISUALEFFECTTYPE_CHSP_W_OUT_BREAK` | int | `15` |
| `VISUALEFFECTTYPE_CHSP_W_HIT` | int | `16` |
| `VISUALEFFECTTYPE_DA_SHOT_01` | int | `17` |
| `VISUALEFFECTTYPE_DA_SHOT_02` | int | `18` |
| `VISUALEFFECTTYPE_DA_SHOT_03` | int | `19` |
| `VISUALEFFECTTYPE_GRAVITATIONAL_ANCHOR_SHOT` | int | `20` |
| `VISUALEFFECTTYPE__MAX` | int | `21` |

<a id="plutusinfocommand"></a>
### PlutusInfoCommand

| | |
|---|---|
| id | `-27128` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `playerPoints` | int32 BE (4 байта) | int | rotl 1 |  |
| 2 | `scoreEntriesList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<plutusscoreentrymodule> |  | элементы — [PlutusScoreEntryModule](modules.md#plutusscoreentrymodule) или наследники |
| 3 | `filename` | строка: u16 длина + UTF-8 | string |  |  |
| 4 | `playerRanges` | массив модулей: длина u8, у каждого int16 id + поля | vector.<rankrewardrangemodule> |  | элементы — [RankRewardRangeModule](modules.md#rankrewardrangemodule) или наследники |
| 5 | `status` | модуль: int16 id + поля (0 — null) | plutusstatuscommand |  | [PlutusStatusCommand](commands.md#plutusstatuscommand) |

<a id="plutuspointsupdatecommand"></a>
### PlutusPointsUpdateCommand

| | |
|---|---|
| id | `-16260` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `scoreEntriesList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<plutusscoreentrymodule> |  | элементы — [PlutusScoreEntryModule](modules.md#plutusscoreentrymodule) или наследники |
| 2 | `score` | int32 BE (4 байта) | byte | rotl 14 |  |

<a id="plutusstatuscommand"></a>
### PlutusStatusCommand

| | |
|---|---|
| id | `-5463` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [PlutusInfoCommand](commands.md#plutusinfocommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `lifes` | int32 BE (4 байта) | int | rotl 10 |  |
| 2 | `mode` | int16 BE (2 байта) | short |  |  |
| 3 | `timeLeft` | float64 BE (8 байт) | number |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `MODE_DONE` | int | `0` |
| `MODE_FAIL` | int | `1` |
| `MODE_RUNNING` | int | `2` |
| `MODE_INSIDE` | int | `3` |
| `MODE_LASTDAY_FINISHED` | int | `4` |
| `MODE__MAX` | int | `5` |

<a id="poireadycommand"></a>
### POIReadyCommand

| | |
|---|---|
| id | `6677` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 40 |
| в коде бота | `Navigator`, `World` (разбирает) |

Тело пустое: на проводе только `id:int16`.

<a id="poivisualmodifiercommand"></a>
### POIVisualModifierCommand

| | |
|---|---|
| id | `3530` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `poiId` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `visualModifier` | модуль: int16 id + поля (0 — null) | visualmodifiercommand |  | [VisualModifierCommand](commands.md#visualmodifiercommand) |

<a id="popuperrormessagecommand"></a>
### PopupErrorMessageCommand

| | |
|---|---|
| id | `-24279` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `errorCode` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `ERROR_CODE_ASSEMBLY_GENERAL_ERROR` | int | `0` |
| `ERROR_CODE__MAX` | int | `1` |

<a id="preblackfridaysalesinfocommand"></a>
### PreBlackFridaySalesInfoCommand

| | |
|---|---|
| id | `-7704` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 6 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `packBought` | int16 BE (2 байта) | short | rotl 13 |  |

<a id="publicworldbossinfocommand"></a>
### PublicWorldBossInfoCommand

| | |
|---|---|
| id | `-3898` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `maxHealth` | float64 BE (8 байт) | number |  |  |
| 2 | `currHealth` | float64 BE (8 байт) | number |  |  |
| 3 | `currTier` | int32 BE (4 байта) | int | rotl 16 |  |
| 4 | `publicWorldBossTierList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<publicworldbosstier> |  | элементы — [PublicWorldBossTier](other.md#publicworldbosstier) или наследники |
| 5 | `timeToNextRaidSeconds` | float64 BE (8 байт) | number |  |  |
| 6 | `raiding` | bool (1 байт: 0/1) | boolean |  |  |
| 7 | `timeToEventEndSeconds` | float64 BE (8 байт) | number |  |  |

<a id="publicworldbossraidcommand"></a>
### PublicWorldBossRaidCommand

| | |
|---|---|
| id | `-3447` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `raidlist` | массив модулей: длина u8, у каждого int16 id + поля | vector.<publicworldbossraidintensity> |  | элементы — [PublicWorldBossRaidIntensity](other.md#publicworldbossraidintensity) или наследники |

<a id="publicworldbossrankcommand"></a>
### PublicWorldBossRankCommand

| | |
|---|---|
| id | `626` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `ranklist` | массив модулей: длина u8, у каждого int16 id + поля | vector.<publicworldbossrankreward> |  | элементы — [PublicWorldBossRankReward](other.md#publicworldbossrankreward) или наследники |

<a id="pvpsummereventfeverinfocommand"></a>
### PVPSummerEventFeverInfoCommand

| | |
|---|---|
| id | `12202` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `timeToEndFever` | float64 BE (8 байт) | number |  |  |
| 2 | `timeToNextFever` | float64 BE (8 байт) | number |  |  |

<a id="pvpsummereventinfocommand"></a>
### PVPSummerEventInfoCommand

| | |
|---|---|
| id | `6699` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `timeToEndFever` | float64 BE (8 байт) | number |  |  |
| 2 | `perKillRanges` | массив модулей: длина u8, у каждого int16 id + поля | vector.<rankrewardrangemodule> |  | элементы — [RankRewardRangeModule](modules.md#rankrewardrangemodule) или наследники |
| 3 | `shuffleInfoCommand` | модуль: int16 id + поля (0 — null) | pvpsummereventshuffleinfocommand |  | [PVPSummerEventShuffleInfoCommand](commands.md#pvpsummereventshuffleinfocommand) |
| 4 | `reputationRanges` | массив модулей: длина u8, у каждого int16 id + поля | vector.<rankrewardrangemodule> |  | элементы — [RankRewardRangeModule](modules.md#rankrewardrangemodule) или наследники |
| 5 | `timeToNextFever` | float64 BE (8 байт) | number |  |  |
| 6 | `reputationUpdateCommand` | модуль: int16 id + поля (0 — null) | pvpsummereventselfreputationupdatecommand |  | [PVPSummerEventSelfReputationUpdateCommand](commands.md#pvpsummereventselfreputationupdatecommand) |

<a id="pvpsummereventreputationupdatecommand"></a>
### PVPSummerEventReputationUpdateCommand

| | |
|---|---|
| id | `22751` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `reputation` | int32 BE (4 байта) | int | rotl 26 |  |
| 2 | `uid` | int32 BE (4 байта) | int | rotl 3 |  |

<a id="pvpsummereventselfreputationupdatecommand"></a>
### PVPSummerEventSelfReputationUpdateCommand

| | |
|---|---|
| id | `20388` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [PVPSummerEventInfoCommand](commands.md#pvpsummereventinfocommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `nextMilestone` | int32 BE (4 байта) | int | rotl 1 |  |
| 2 | `reputation` | int32 BE (4 байта) | int | rotl 15 |  |
| 3 | `repPerKill` | int32 BE (4 байта) | int | rotl 26 |  |

<a id="pvpsummereventshuffleinfocommand"></a>
### PVPSummerEventShuffleInfoCommand

| | |
|---|---|
| id | `-5711` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [PVPSummerEventInfoCommand](commands.md#pvpsummereventinfocommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `timeToNextShuffle` | float64 BE (8 байт) | number |  |  |

<a id="quantumfluidcoredatalistcommand"></a>
### QuantumFluidCoreDataListCommand

| | |
|---|---|
| id | `32227` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 916 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `allModules` | массив модулей: длина int16, у каждого int16 id + поля | vector.<quantumfluidcoredata> |  | элементы — [QuantumFluidCoreData](other.md#quantumfluidcoredata) или наследники |

<a id="questcancelledcommand"></a>
### QuestCancelledCommand

| | |
|---|---|
| id | `2006` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 6 |
| в коде бота | `QuestBook` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `id` | int32 BE (4 байта) | int | rotl 31 |  |

<a id="questcompletedcommand"></a>
### QuestCompletedCommand

| | |
|---|---|
| id | `2004` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 5 |
| в коде бота | `QuestBook` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `id` | int32 BE (4 байта) | int | rotl 2 |  |
| 2 | `rating` | int32 BE (4 байта) | int | rotl 13 |  |

<a id="questconditionupdatecommand"></a>
### QuestConditionUpdateCommand

| | |
|---|---|
| id | `2014` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 4344 |
| в коде бота | `QuestBook` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `questConditionId` | int32 BE (4 байта) | int | rotl 30 |  |
| 2 | `state` | модуль: int16 id + поля (0 — null) | questconditionstatemodule |  | [QuestConditionStateModule](modules.md#questconditionstatemodule) |

<a id="questfailedcommand"></a>
### QuestFailedCommand

| | |
|---|---|
| id | `2005` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | `QuestBook`, `Quests` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `id` | int32 BE (4 байта) | int | rotl 5 |  |

<a id="questgiversavailablecommand"></a>
### QuestGiversAvailableCommand

| | |
|---|---|
| id | `2345` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 53 |
| в коде бота | `QuestBook`, `Quests` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `questGivers` | массив модулей: длина u8, у каждого int16 id + поля | vector.<questgivermodule> |  | элементы — [QuestGiverModule](modules.md#questgivermodule) или наследники |

<a id="questinfocommand"></a>
### QuestInfoCommand

| | |
|---|---|
| id | `2090` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 12 |
| в коде бота | `Actions`, `QuestBook`, `Quests`, `WorldFeed` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `definition` | модуль: int16 id + поля (0 — null) | questdefinitionmodule |  | [QuestDefinitionModule](modules.md#questdefinitionmodule) |
| 2 | `ratings` | массив модулей: длина u8, у каждого int16 id + поля | vector.<questchallengeratingmodule> |  | элементы — [QuestChallengeRatingModule](modules.md#questchallengeratingmodule) или наследники |
| 3 | `playersRating` | модуль: int16 id + поля (0 — null) | questchallengeratingmodule |  | [QuestChallengeRatingModule](modules.md#questchallengeratingmodule) |

<a id="questinitializationcommand"></a>
### QuestInitializationCommand

| | |
|---|---|
| id | `2017` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 106 |
| в коде бота | `MirrorCapture`, `QuestBook`, `WorldFeed` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `quest` | модуль: int16 id + поля (0 — null) | questdefinitionmodule |  | [QuestDefinitionModule](modules.md#questdefinitionmodule) |

<a id="questlistcommand"></a>
### QuestListCommand

| | |
|---|---|
| id | `2075` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 38 |
| в коде бота | `QuestBook`, `Quests`, `WorldFeed` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `list` | массив модулей: длина int16, у каждого int16 id + поля | vector.<questsliminfomodule> |  | элементы — [QuestSlimInfoModule](modules.md#questsliminfomodule) или наследники |
| 2 | `onlyStarter` | bool (1 байт: 0/1) | boolean |  |  |
| 3 | `maxQuests` | int32 BE (4 байта) | int | rotl 11 |  |
| 4 | `maxEventQuests` | int32 BE (4 байта) | int | rotl 15 |  |

<a id="questlistremovecommand"></a>
### QuestListRemoveCommand

| | |
|---|---|
| id | `12121` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | `QuestBook` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `list` | массив: длина int16, элементы int32 BE (4 байта) | vector.<int> | rotl 6 |  |

<a id="questlistupdatecommand"></a>
### QuestListUpdateCommand

| | |
|---|---|
| id | `12122` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | `QuestBook` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `list` | массив модулей: длина int16, у каждого int16 id + поля | vector.<questsliminfomodule> |  | элементы — [QuestSlimInfoModule](modules.md#questsliminfomodule) или наследники |

<a id="questprivilegecommand"></a>
### QuestPrivilegeCommand

| | |
|---|---|
| id | `2022` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 41 |
| в коде бота | `QuestBook` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `questId` | int32 BE (4 байта) | int | rotl 15 |  |

<a id="rankinfocommand"></a>
### RankInfoCommand

| | |
|---|---|
| id | `6453` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| наследники | [RogueLiteRankInfoCommand](commands.md#rogueliterankinfocommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `topRankers` | массив модулей: длина u8, у каждого int16 id + поля | vector.<rankmodule> |  | элементы — [RankModule](modules.md#rankmodule) или наследники |
| 2 | `myRank` | модуль: int16 id + поля (0 — null) | rankmodule |  | [RankModule](modules.md#rankmodule) |

<a id="rankrewardcommand"></a>
### RankRewardCommand

| | |
|---|---|
| id | `2124` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [ExpeditionInfoCommand](commands.md#expeditioninfocommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `rankType` | int16 BE (2 байта) | short |  |  |
| 2 | `rewardRange` | модуль: int16 id + поля (0 — null) | rankrewardrangemodule |  | [RankRewardRangeModule](modules.md#rankrewardrangemodule) |
| 3 | `rewardContentModuleList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<rewardcontentmodule> |  | элементы — [RewardContentModule](modules.md#rewardcontentmodule) или наследники |

Константы:

| имя | тип | значение |
|---|---|---|
| `RANKTYPE_HUNT_PLAYER` | int | `0` |
| `RANKTYPE_HUNT_CLAN` | int | `1` |
| `RANKTYPE_GAUNTLET_OF_PLUTUS` | int | `2` |
| `RANKTYPE_PVP_SUMMER_EVENT_REPUTATION` | int | `3` |
| `RANKTYPE_PVP_SUMMER_EVENT_REPUTATION_PER_KILL` | int | `4` |
| `RANKTYPE_PAYLOAD_ESCORT` | int | `5` |
| `RANKTYPE_ETERNAL_GATE` | int | `6` |
| `RANKTYPE_ETERNAL_BLACKLIGHT` | int | `7` |
| `RANKTYPE_TIERED_ARENA_EVENT_REPUTATION` | int | `8` |
| `RANKTYPE_ROGUE_LITE` | int | `9` |
| `RANKTYPE_WORLD_BOSS_DAILY` | int | `10` |
| `RANKTYPE_WORLD_BOSS_EVENT` | int | `11` |
| `RANKTYPE_TITLE_FRENZY` | int | `12` |
| `RANKTYPE_EXPEDITION` | int | `13` |
| `RANKTYPE__MAX` | int | `14` |

<a id="recallbattlepassactionresultcommand"></a>
### RecallBattlePassActionResultCommand

| | |
|---|---|
| id | `28118` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `requestId` | int32 BE (4 байта) | int | rotl 6 |  |
| 2 | `specialId` | int32 BE (4 байта) | int | rotl 19 |  |
| 3 | `result` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `RESULT_INACTIVE` | int | `0` |
| `RESULT_STALE_ACTIVITY` | int | `1` |
| `RESULT_INVALID_REQUEST` | int | `2` |
| `RESULT_SERVER_ERROR` | int | `3` |
| `RESULT__MAX` | int | `4` |

<a id="recallbattlepasslevelpurchasecommand"></a>
### RecallBattlePassLevelPurchaseCommand

| | |
|---|---|
| id | `-15289` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `targetLevel` | int32 BE (4 байта) | int | rotl 10 |  |
| 2 | `result` | int16 BE (2 байта) | short |  |  |
| 3 | `success` | bool (1 байт: 0/1) | boolean |  |  |
| 4 | `uridiumCost` | int32 BE (4 байта) | int | rotl 31 |  |
| 5 | `amount` | int32 BE (4 байта) | int | rotl 19 |  |
| 6 | `requestId` | int32 BE (4 байта) | int | rotl 27 |  |
| 7 | `quoteOnly` | bool (1 байт: 0/1) | boolean |  |  |
| 8 | `currentPoints` | int32 BE (4 байта) | int | rotl 15 |  |
| 9 | `originalLevel` | int32 BE (4 байта) | int | rotl 20 |  |
| 10 | `resultingPoints` | int32 BE (4 байта) | int | rotl 8 |  |
| 11 | `specialId` | int32 BE (4 байта) | int | rotl 3 |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `RESULT_SUCCESS` | int | `0` |
| `RESULT_INACTIVE` | int | `1` |
| `RESULT_STALE_ACTIVITY` | int | `2` |
| `RESULT_INVALID_REQUEST` | int | `3` |
| `RESULT_DISABLED` | int | `4` |
| `RESULT_LEVEL_CAP` | int | `5` |
| `RESULT_STALE_POINTS` | int | `6` |
| `RESULT_PRICE_CHANGED` | int | `7` |
| `RESULT_INSUFFICIENT_URIDIUM` | int | `8` |
| `RESULT_SERVER_ERROR` | int | `9` |
| `RESULT__MAX` | int | `10` |

<a id="recallbattlepassmissioninfocommand"></a>
### RecallBattlePassMissionInfoCommand

| | |
|---|---|
| id | `-22951` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 733 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `refreshInfo` | модуль: int16 id + поля (0 — null) | recallbattlepassmissionrefreshinfo |  | [RecallBattlePassMissionRefreshInfo](other.md#recallbattlepassmissionrefreshinfo) |
| 2 | `requestId` | int32 BE (4 байта) | int | rotl 16 |  |
| 3 | `missionInfoType` | int16 BE (2 байта) | short |  |  |
| 4 | `specialId` | int32 BE (4 байта) | int | rotl 28 |  |
| 5 | `missionItems` | массив модулей: длина u8, у каждого int16 id + поля | vector.<recallbattlepassmissionmodule> |  | элементы — [RecallBattlePassMissionModule](modules.md#recallbattlepassmissionmodule) или наследники |

Константы:

| имя | тип | значение |
|---|---|---|
| `MISSIONINFOTYPE_REPLACE` | int | `0` |
| `MISSIONINFOTYPE__MAX` | int | `1` |

<a id="recallbattlepassmissionrefreshresultcommand"></a>
### RecallBattlePassMissionRefreshResultCommand

| | |
|---|---|
| id | `9693` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `requestId` | int32 BE (4 байта) | int | rotl 31 |  |
| 2 | `result` | int16 BE (2 байта) | short |  |  |
| 3 | `specialId` | int32 BE (4 байта) | int | rotl 1 |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `RESULT_SUCCESS` | int | `0` |
| `RESULT_INACTIVE` | int | `1` |
| `RESULT_STALE_ACTIVITY` | int | `2` |
| `RESULT_STALE_MISSION` | int | `3` |
| `RESULT_INVALID_REQUEST` | int | `4` |
| `RESULT_NO_FREE_REFRESH` | int | `5` |
| `RESULT_USE_FREE_REFRESH_FIRST` | int | `6` |
| `RESULT_INSUFFICIENT_URIDIUM` | int | `7` |
| `RESULT_PRICE_CHANGED` | int | `8` |
| `RESULT_NO_REPLACEMENT` | int | `9` |
| `RESULT_SERVER_ERROR` | int | `10` |
| `RESULT__MAX` | int | `11` |

<a id="recallbattlepasspointsinfocommand"></a>
### RecallBattlePassPointsInfoCommand

| | |
|---|---|
| id | `-18904` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 6 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `points` | int32 BE (4 байта) | int | rotl 8 |  |
| 2 | `specialId` | int32 BE (4 байта) | int | rotl 26 |  |

<a id="recallbattlepassrewardclaimallresultcommand"></a>
### RecallBattlePassRewardClaimAllResultCommand

| | |
|---|---|
| id | `7759` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `specialId` | int32 BE (4 байта) | int | rotl 3 |  |
| 2 | `requestId` | int32 BE (4 байта) | int | rotl 31 |  |
| 3 | `result` | int16 BE (2 байта) | short |  |  |
| 4 | `claimedCount` | int32 BE (4 байта) | int | rotl 4 |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `RESULT_SUCCESS` | int | `0` |
| `RESULT_INACTIVE` | int | `1` |
| `RESULT_STALE_ACTIVITY` | int | `2` |
| `RESULT_INVALID_REQUEST` | int | `3` |
| `RESULT_SERVER_ERROR` | int | `4` |
| `RESULT__MAX` | int | `5` |

<a id="recallbattlepassrewardclaimresultcommand"></a>
### RecallBattlePassRewardClaimResultCommand

| | |
|---|---|
| id | `31841` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `requestId` | int32 BE (4 байта) | int | rotl 7 |  |
| 2 | `specialId` | int32 BE (4 байта) | int | rotl 9 |  |
| 3 | `track` | модуль: int16 id + поля (0 — null) | recallbattlepassrewardtrackmodule |  | [RecallBattlePassRewardTrackModule](modules.md#recallbattlepassrewardtrackmodule) |
| 4 | `level` | int32 BE (4 байта) | int | rotl 15 |  |
| 5 | `result` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `RESULT_SUCCESS` | int | `0` |
| `RESULT_ALREADY_CLAIMED` | int | `1` |
| `RESULT_INACTIVE` | int | `2` |
| `RESULT_STALE_ACTIVITY` | int | `3` |
| `RESULT_INVALID_REQUEST` | int | `4` |
| `RESULT_LEVEL_LOCKED` | int | `5` |
| `RESULT_RETURN_INELIGIBLE` | int | `6` |
| `RESULT_VIP_REQUIRED` | int | `7` |
| `RESULT_SERVER_ERROR` | int | `8` |
| `RESULT__MAX` | int | `9` |

<a id="recallbattlepassviewcommand"></a>
### RecallBattlePassViewCommand

| | |
|---|---|
| id | `24593` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 2 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `timeToEventEnd` | float64 BE (8 байт) | number |  |  |
| 2 | `specialId` | int32 BE (4 байта) | int | rotl 3 |  |
| 3 | `uridiumCost` | массив: длина u8, элементы int32 BE (4 байта) | vector.<int> | rotl 14 |  |
| 4 | `inviteCount` | int32 BE (4 байта) | int | rotl 11 |  |
| 5 | `heroState` | int16 BE (2 байта) | short |  |  |
| 6 | `levelPurchaseEnabled` | bool (1 байт: 0/1) | boolean |  |  |
| 7 | `levels` | массив модулей: длина u8, у каждого int16 id + поля | vector.<recallbattlepasslevelmodule> |  | элементы — [RecallBattlePassLevelModule](modules.md#recallbattlepasslevelmodule) или наследники |
| 8 | `levelPurchaseCap` | int32 BE (4 байта) | int | rotl 25 |  |
| 9 | `vipPurchaseEnabled` | bool (1 байт: 0/1) | boolean |  |  |
| 10 | `returnEligible` | bool (1 байт: 0/1) | boolean |  |  |
| 11 | `claimsEnabled` | bool (1 байт: 0/1) | boolean |  |  |
| 12 | `requestId` | int32 BE (4 байта) | int | rotl 20 |  |
| 13 | `pointsCost` | массив: длина u8, элементы int32 BE (4 байта) | vector.<int> | rotl 7 |  |
| 14 | `vipOwned` | bool (1 байт: 0/1) | boolean |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `HEROSTATE_NONE` | int | `0` |
| `HEROSTATE_FALSE` | int | `1` |
| `HEROSTATE_TRUE` | int | `2` |
| `HEROSTATE_INVITER` | int | `3` |
| `HEROSTATE_INVITEE` | int | `4` |
| `HEROSTATE__MAX` | int | `5` |

<a id="refreshselecteduicategorycommand"></a>
### RefreshSelectedUICategoryCommand

| | |
|---|---|
| id | `4315` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 338 |
| в коде бота | `MirrorCapture` |

Тело пустое: на проводе только `id:int16`.

<a id="relogincommand"></a>
### ReloginCommand

| | |
|---|---|
| id | `-14270` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 18 |
| в коде бота | `AuthClient`, `GameConnection`, `MirrorCapture`, `World`, `WorldFeed` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `delayInMillis` | int32 BE (4 байта) | int | rotl 9 |  |
| 2 | `mapID` | int32 BE (4 байта) | int | rotl 16 |  |

<a id="removecollectablecommand"></a>
### RemoveCollectableCommand

| | |
|---|---|
| id | `-32187` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 2341 |
| в коде бота | `MirrorCapture`, `World` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `hash` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `collected` | bool (1 байт: 0/1) | boolean |  |  |

<a id="removeminecommand"></a>
### RemoveMineCommand

| | |
|---|---|
| id | `32406` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 20 |
| в коде бота | `MirrorCapture`, `World` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `hash` | строка: u16 длина + UTF-8 | string |  |  |

<a id="resetskilltreecommand"></a>
### ResetSkillTreeCommand

| | |
|---|---|
| id | `927` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `resetCount` | int32 BE (4 байта) | int | rotl 16 |  |
| 2 | `researchPoints` | int32 BE (4 байта) | int | rotl 30 |  |
| 3 | `resetPrice` | int32 BE (4 байта) | int | rotl 4 |  |
| 4 | `success` | bool (1 байт: 0/1) | boolean |  |  |
| 5 | `list` | массив модулей: длина u8, у каждого int16 id + поля | vector.<skilltreeinfocommand> |  | элементы — [SkillTreeInfoCommand](commands.md#skilltreeinfocommand) или наследники |
| 6 | `logFiles` | int32 BE (4 байта) | int | rotl 13 |  |
| 7 | `stack` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |

<a id="returneeloginbundlebuycommand"></a>
### ReturneeLoginBundleBuyCommand

| | |
|---|---|
| id | `-20025` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `paymentLink` | строка: u16 длина + UTF-8 | string |  |  |

<a id="returneeloginbundleinfocommand"></a>
### ReturneeLoginBundleInfoCommand

| | |
|---|---|
| id | `-24045` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 32 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `timeToEndEvent` | float64 BE (8 байт) | number |  |  |

<a id="returneelogininitialrewardclaimableinfocommand"></a>
### ReturneeLoginInitialRewardClaimableInfoCommand

| | |
|---|---|
| id | `-271` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `isClaimable` | bool (1 байт: 0/1) | boolean |  |  |

<a id="returneelogininitialrewardinfocommand"></a>
### ReturneeLoginInitialRewardInfoCommand

| | |
|---|---|
| id | `22185` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 32 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `rewardList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<returneeloginitemrewardmodule> |  | элементы — [ReturneeLoginItemRewardModule](modules.md#returneeloginitemrewardmodule) или наследники |
| 2 | `isClaimable` | bool (1 байт: 0/1) | boolean |  |  |

<a id="returneeloginrewarddayinfocommand"></a>
### ReturneeLoginRewardDayInfoCommand

| | |
|---|---|
| id | `-31341` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 2 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `daysClaimed` | int16 BE (2 байта) | short | rotl 7 |  |
| 2 | `isClaimable` | bool (1 байт: 0/1) | boolean |  |  |

<a id="returneeloginrewardinfocommand"></a>
### ReturneeLoginRewardInfoCommand

| | |
|---|---|
| id | `27998` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 32 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `rewardList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<returneeloginitemrewardmodule> |  | элементы — [ReturneeLoginItemRewardModule](modules.md#returneeloginitemrewardmodule) или наследники |
| 2 | `isClaimable` | bool (1 байт: 0/1) | boolean |  |  |
| 3 | `timeToEndEvent` | float64 BE (8 байт) | number |  |  |
| 4 | `daysClaimed` | int16 BE (2 байта) | short | rotl 15 |  |

<a id="rewardcontentcommand"></a>
### RewardContentCommand

| | |
|---|---|
| id | `10344` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `rewardContentModuleList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<rewardcontentmodule> |  | элементы — [RewardContentModule](modules.md#rewardcontentmodule) или наследники |
| 2 | `rewardType` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `REWARDTYPE_PVP_SUMMER_EVENT_MILESTONE` | int | `0` |
| `REWARDTYPE_TIERED_ARENA_EVENT_PARTICIPATION` | int | `1` |
| `REWARDTYPE__MAX` | int | `2` |

<a id="roguelitecashoutcommand"></a>
### RogueLiteCashOutCommand

| | |
|---|---|
| id | `27375` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [RogueLiteInfoCommand](commands.md#rogueliteinfocommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `chanceUpList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<inventoryitemmodule> |  | элементы — [InventoryItemModule](modules.md#inventoryitemmodule) или наследники |
| 2 | `confirmedList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<inventoryitemmodule> |  | элементы — [InventoryItemModule](modules.md#inventoryitemmodule) или наследники |

<a id="roguelitecpuinfocommand"></a>
### RogueLiteCpuInfoCommand

| | |
|---|---|
| id | `16177` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| встречается внутри | [RogueLiteInfoCommand](commands.md#rogueliteinfocommand) |
| в записях сессий | клиент→сервер 0, сервер→клиент 1 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `keys` | int32 BE (4 байта) | int | rotl 27 |  |
| 2 | `showCpu` | bool (1 байт: 0/1) | boolean |  |  |

<a id="roguelitedisableequipcommand"></a>
### RogueLiteDisableEquipCommand

| | |
|---|---|
| id | `-31544` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело пустое: на проводе только `id:int16`.

<a id="rogueliteinfocommand"></a>
### RogueLiteInfoCommand

| | |
|---|---|
| id | `-6140` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 32 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `cashoutInfo` | модуль: int16 id + поля (0 — null) | roguelitecashoutcommand |  | [RogueLiteCashOutCommand](commands.md#roguelitecashoutcommand) |
| 2 | `isAtGate` | bool (1 байт: 0/1) | boolean |  |  |
| 3 | `cpuInfo` | модуль: int16 id + поля (0 — null) | roguelitecpuinfocommand |  | [RogueLiteCpuInfoCommand](commands.md#roguelitecpuinfocommand) |
| 4 | `shipId` | int32 BE (4 байта) | int | rotl 2 |  |
| 5 | `progress` | int32 BE (4 байта) | int | rotl 25 |  |
| 6 | `highscore` | int32 BE (4 байта) | int | rotl 4 |  |
| 7 | `score` | int32 BE (4 байта) | int | rotl 30 |  |

<a id="rogueliteinventorycommand"></a>
### RogueLiteInventoryCommand

| | |
|---|---|
| id | `30881` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `equipments` | массив модулей: длина u8, у каждого int16 id + поля | vector.<inventoryitemmodule> |  | элементы — [InventoryItemModule](modules.md#inventoryitemmodule) или наследники |
| 2 | `inventory` | массив модулей: длина u8, у каждого int16 id + поля | vector.<inventoryitemmodule> |  | элементы — [InventoryItemModule](modules.md#inventoryitemmodule) или наследники |
| 3 | `unstableModules` | массив модулей: длина u8, у каждого int16 id + поля | vector.<unstablemodulemodule> |  | элементы — [UnstableModuleModule](modules.md#unstablemodulemodule) или наследники |

<a id="rogueliterankeventinfocommand"></a>
### RogueLiteRankEventInfoCommand

| | |
|---|---|
| id | `-12382` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `rankInfoCommand` | модуль: int16 id + поля (0 — null) | rogueliterankinfocommand |  | [RogueLiteRankInfoCommand](commands.md#rogueliterankinfocommand) |
| 2 | `isEventEnabled` | bool (1 байт: 0/1) | boolean |  |  |
| 3 | `playerRankRanges` | массив модулей: длина u8, у каждого int16 id + поля | vector.<rankrewardrangemodule> |  | элементы — [RankRewardRangeModule](modules.md#rankrewardrangemodule) или наследники |

<a id="rogueliterankinfocommand"></a>
### RogueLiteRankInfoCommand

| | |
|---|---|
| id | `18870` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| родитель | [RankInfoCommand](commands.md#rankinfocommand) |
| встречается внутри | [RogueLiteRankEventInfoCommand](commands.md#rogueliterankeventinfocommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [RankInfoCommand](commands.md#rankinfocommand) |

<a id="roguelitescoreinfocommand"></a>
### RogueLiteScoreInfoCommand

| | |
|---|---|
| id | `-21467` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `progress` | int32 BE (4 байта) | int | rotl 29 |  |
| 2 | `score` | int32 BE (4 байта) | int | rotl 15 |  |

<a id="rogueliteselectrewardcommand"></a>
### RogueLiteSelectRewardCommand

| | |
|---|---|
| id | `21246` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `content` | массив модулей: длина u8, у каждого int16 id + поля | vector.<inventoryitemmodule> |  | элементы — [InventoryItemModule](modules.md#inventoryitemmodule) или наследники |
| 2 | `module` | массив модулей: длина u8, у каждого int16 id + поля | vector.<unstablemodulemodule> |  | элементы — [UnstableModuleModule](modules.md#unstablemodulemodule) или наследники |

<a id="rogueliteselectshipcommand"></a>
### RogueLiteSelectShipCommand

| | |
|---|---|
| id | `1689` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `modifierList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<roguelitemodifiermodule> |  | элементы — [RogueLiteModifierModule](modules.md#roguelitemodifiermodule) или наследники |
| 2 | `shipList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<rogueliteshipmodule> |  | элементы — [RogueLiteShipModule](modules.md#rogueliteshipmodule) или наследники |

<a id="rzonestatuscommand"></a>
### RzoneStatusCommand

| | |
|---|---|
| id | `-15681` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 230 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `statusType` | модуль: int16 id + поля (0 — null) | rzonestatusmodule |  | [RzoneStatusModule](modules.md#rzonestatusmodule) |

<a id="seasonpasscaptainlimitcommand"></a>
### SeasonPassCaptainLimitCommand

| | |
|---|---|
| id | `24872` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело пустое: на проводе только `id:int16`.

<a id="seasonpasslevelpurchasecommand"></a>
### SeasonPassLevelPurchaseCommand

| | |
|---|---|
| id | `-14647` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `success` | bool (1 байт: 0/1) | boolean |  |  |

<a id="seasonpassmissioninfocommand"></a>
### SeasonPassMissionInfoCommand

| | |
|---|---|
| id | `-16435` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 32 |
| в коде бота | `QuestBook` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `missionItems` | массив модулей: длина u8, у каждого int16 id + поля | vector.<seasonpassmissionmodule> |  | элементы — [SeasonPassMissionModule](modules.md#seasonpassmissionmodule) или наследники |
| 2 | `refreshInfo` | модуль: int16 id + поля (0 — null) | refreshquestinfo |  | [RefreshQuestInfo](other.md#refreshquestinfo) |
| 3 | `missionInfoType` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `MISSIONINFOTYPE_REPLACE` | int | `0` |
| `MISSIONINFOTYPE_APPEND` | int | `1` |
| `MISSIONINFOTYPE__MAX` | int | `2` |

<a id="seasonpassrefreshcountcommand"></a>
### SeasonPassRefreshCountCommand

| | |
|---|---|
| id | `24729` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `isGold` | bool (1 байт: 0/1) | boolean |  |  |
| 2 | `weekCurrent` | int32 BE (4 байта) | int | rotl 19 |  |
| 3 | `weekMax` | int32 BE (4 байта) | int | rotl 16 |  |
| 4 | `dayCurrent` | int32 BE (4 байта) | int | rotl 2 |  |
| 5 | `dayMax` | int32 BE (4 байта) | int | rotl 24 |  |

<a id="seasonpassrewardclaimcommand"></a>
### SeasonPassRewardClaimCommand

| | |
|---|---|
| id | `23618` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | `QuestBook` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `goldPass` | bool (1 байт: 0/1) | boolean |  |  |
| 2 | `level` | int32 BE (4 байта) | int | rotl 12 |  |
| 3 | `claimed` | bool (1 байт: 0/1) | boolean |  |  |
| 4 | `extGoldPass` | bool (1 байт: 0/1) | boolean |  |  |

<a id="seasonpassrewardinfocommand"></a>
### SeasonPassRewardInfoCommand

| | |
|---|---|
| id | `-10680` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 32 |
| в коде бота | `QuestBook` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `freeRewardItems` | массив модулей: длина u8, у каждого int16 id + поля | vector.<seasonpassrewardmodule> |  | элементы — [SeasonPassRewardModule](modules.md#seasonpassrewardmodule) или наследники |
| 2 | `extGoldPassRewardItems` | массив модулей: длина u8, у каждого int16 id + поля | vector.<seasonpassrewardmodule> |  | элементы — [SeasonPassRewardModule](modules.md#seasonpassrewardmodule) или наследники |
| 3 | `goldPassRewardItems` | массив модулей: длина u8, у каждого int16 id + поля | vector.<seasonpassrewardmodule> |  | элементы — [SeasonPassRewardModule](modules.md#seasonpassrewardmodule) или наследники |

<a id="seasonpassrewardunclaimedinfocommand"></a>
### SeasonPassRewardUnclaimedInfoCommand

| | |
|---|---|
| id | `20177` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `captainLimit` | int32 BE (4 байта) | int | rotl 11 |  |
| 2 | `captainWarning` | bool (1 байт: 0/1) | boolean |  |  |
| 3 | `seasonName` | строка: u16 длина + UTF-8 | string |  |  |
| 4 | `captainPending` | int32 BE (4 байта) | int | rotl 22 |  |
| 5 | `captainOwned` | float64 BE (8 байт) | number |  |  |
| 6 | `marketingImage` | строка: u16 длина + UTF-8 | string |  |  |
| 7 | `spcId` | int32 BE (4 байта) | int | rotl 16 |  |

<a id="seasonpassstatuscommand"></a>
### SeasonPassStatusCommand

| | |
|---|---|
| id | `30132` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 32 |
| в коде бота | `QuestBook` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `timeToEventEnd` | float64 BE (8 байт) | number |  |  |
| 2 | `showTips` | bool (1 байт: 0/1) | boolean |  |  |
| 3 | `uridiumCost` | массив: длина u8, элементы int32 BE (4 байта) | vector.<int> | rotl 14 |  |
| 4 | `goldPass` | bool (1 байт: 0/1) | boolean |  |  |
| 5 | `marketingImage` | строка: u16 длина + UTF-8 | string |  |  |
| 6 | `seasonName` | строка: u16 длина + UTF-8 | string |  |  |
| 7 | `extGoldPass` | bool (1 байт: 0/1) | boolean |  |  |
| 8 | `pointsCost` | массив: длина u8, элементы int32 BE (4 байта) | vector.<int> | rotl 10 |  |

<a id="seasonpointsinfocommand"></a>
### SeasonPointsInfoCommand

| | |
|---|---|
| id | `5955` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 35 |
| в коде бота | `QuestBook` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `points` | int32 BE (4 байта) | int | rotl 26 |  |

<a id="sectorcontrolbonuscommand"></a>
### SectorControlBonusCommand

| | |
|---|---|
| id | `6668` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [SectorControlMatchStateInfoCommand](commands.md#sectorcontrolmatchstateinfocommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `faction` | модуль: int16 id + поля (0 — null) | factionmodule |  | [FactionModule](modules.md#factionmodule) |
| 2 | `bonusType` | модуль: int16 id + поля (0 — null) | boostedattributetypemodule |  | [BoostedAttributeTypeModule](modules.md#boostedattributetypemodule) |
| 3 | `bonusFactor` | float32 BE (4 байта) | number |  |  |

<a id="sectorcontrolcaptureparticipationcommand"></a>
### SectorControlCaptureParticipationCommand

| | |
|---|---|
| id | `6678` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `sectorId` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `capturing` | bool (1 байт: 0/1) | boolean |  |  |

<a id="sectorcontroldraftconfirmationcommand"></a>
### SectorControlDraftConfirmationCommand

| | |
|---|---|
| id | `7124` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `seconds` | int32 BE (4 байта) | int | rotl 19 |  |

<a id="sectorcontrolerrorcommand"></a>
### SectorControlErrorCommand

| | |
|---|---|
| id | `7123` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `errorType` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `ERRORTYPE_LEVEL_TOO_LOW` | int | `0` |
| `ERRORTYPE_NO_TICKETS_LEFT` | int | `1` |
| `ERRORTYPE_QUEUE_FULL` | int | `2` |
| `ERRORTYPE__MAX` | int | `3` |

<a id="sectorcontrolmatchdetailcommand"></a>
### SectorControlMatchDetailCommand

| | |
|---|---|
| id | `527` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `matchId` | int32 BE (4 байта) | int | rotl 11 |  |
| 2 | `ticketCounts` | массив модулей: длина u8, у каждого int16 id + поля | vector.<sectorcontrolticketcountcommand> |  | элементы — [SectorControlTicketCountCommand](commands.md#sectorcontrolticketcountcommand) или наследники |
| 3 | `playerCounts` | массив модулей: длина u8, у каждого int16 id + поля | vector.<sectorcontrolplayercountmodule> |  | элементы — [SectorControlPlayerCountModule](modules.md#sectorcontrolplayercountmodule) или наследники |
| 4 | `runningTimeInSecs` | int32 BE (4 байта) | int | rotl 20 |  |

<a id="sectorcontrolmatchoverviewcommand"></a>
### SectorControlMatchOverviewCommand

| | |
|---|---|
| id | `521` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `minLevel` | int32 BE (4 байта) | int | rotl 2 |  |
| 2 | `maxLevel` | int32 BE (4 байта) | int | rotl 25 |  |
| 3 | `minPlayersPerTeam` | int32 BE (4 байта) | int | rotl 21 |  |
| 4 | `queuedForMatch` | int32 BE (4 байта) | int | rotl 3 |  |
| 5 | `overviewModules` | массив модулей: длина u8, у каждого int16 id + поля | vector.<sectorcontrolmatchoverviewmodule> |  | элементы — [SectorControlMatchOverviewModule](modules.md#sectorcontrolmatchoverviewmodule) или наследники |

<a id="sectorcontrolmatchstateinfocommand"></a>
### SectorControlMatchStateInfoCommand

| | |
|---|---|
| id | `6667` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `bonusInformation` | массив модулей: длина u8, у каждого int16 id + поля | vector.<sectorcontrolbonuscommand> |  | элементы — [SectorControlBonusCommand](commands.md#sectorcontrolbonuscommand) или наследники |
| 2 | `ticketCounts` | массив модулей: длина u8, у каждого int16 id + поля | vector.<sectorcontrolticketcountcommand> |  | элементы — [SectorControlTicketCountCommand](commands.md#sectorcontrolticketcountcommand) или наследники |
| 3 | `playerCounts` | массив модулей: длина u8, у каждого int16 id + поля | vector.<sectorcontrolplayercountmodule> |  | элементы — [SectorControlPlayerCountModule](modules.md#sectorcontrolplayercountmodule) или наследники |

<a id="sectorcontrolsectorstatecommand"></a>
### SectorControlSectorStateCommand

| | |
|---|---|
| id | `31105` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `invaders` | массив модулей: длина u8, у каждого int16 id + поля | vector.<factionmodule> |  | элементы — [FactionModule](modules.md#factionmodule) или наследники |
| 2 | `sectorId` | строка: u16 длина + UTF-8 | string |  |  |
| 3 | `captureProgress` | int32 BE (4 байта) | int | rotl 13 |  |
| 4 | `actionType` | int16 BE (2 байта) | short |  |  |
| 5 | `progressOwner` | модуль: int16 id + поля (0 — null) | factionmodule |  | [FactionModule](modules.md#factionmodule) |
| 6 | `timeTillUnlock` | float64 BE (8 байт) | number |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `ACTIONTYPE_NONE` | int | `0` |
| `ACTIONTYPE_CAPTURING` | int | `1` |
| `ACTIONTYPE_NEUTRALIZING` | int | `2` |
| `ACTIONTYPE__MAX` | int | `3` |

<a id="sectorcontrolticketcountcommand"></a>
### SectorControlTicketCountCommand

| | |
|---|---|
| id | `6669` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [SectorControlMatchDetailCommand](commands.md#sectorcontrolmatchdetailcommand), [SectorControlMatchStateInfoCommand](commands.md#sectorcontrolmatchstateinfocommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `faction` | модуль: int16 id + поля (0 — null) | factionmodule |  | [FactionModule](modules.md#factionmodule) |
| 2 | `ticketCount` | int32 BE (4 байта) | int | rotl 23 |  |
| 3 | `maxTickets` | int32 BE (4 байта) | int | rotl 27 |  |

<a id="serverchangecommand"></a>
### ServerChangeCommand

| | |
|---|---|
| id | `21` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `mapId` | int32 BE (4 байта) | int | rotl 4 |  |

<a id="settingsetcommand"></a>
### SettingSetCommand

| | |
|---|---|
| id | `85` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `key` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `value` | строка: u16 длина + UTF-8 | string |  |  |

<a id="settingsoldflashcommand"></a>
### SettingsOldFlashCommand

| | |
|---|---|
| id | `88` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `autoBoost` | bool (1 байт: 0/1) | boolean |  |  |
| 2 | `displayDamage` | bool (1 байт: 0/1) | boolean |  |  |
| 3 | `displayAllLasers` | bool (1 байт: 0/1) | boolean |  |  |
| 4 | `displayExplosions` | bool (1 байт: 0/1) | boolean |  |  |
| 5 | `displayPlayerName` | bool (1 байт: 0/1) | boolean |  |  |
| 6 | `displayFractionIcon` | bool (1 байт: 0/1) | boolean |  |  |
| 7 | `displayAlphaBG` | bool (1 байт: 0/1) | boolean |  |  |
| 8 | `ignoreResources` | bool (1 байт: 0/1) | boolean |  |  |
| 9 | `ignoreCargoBoxes` | bool (1 байт: 0/1) | boolean |  |  |
| 10 | `simpleGates` | bool (1 байт: 0/1) | boolean |  |  |
| 11 | `simpleOpponents` | bool (1 байт: 0/1) | boolean |  |  |
| 12 | `sound` | bool (1 байт: 0/1) | boolean |  |  |
| 13 | `music` | bool (1 байт: 0/1) | boolean |  |  |
| 14 | `displayMessages` | bool (1 байт: 0/1) | boolean |  |  |
| 15 | `displayHitpointsBubbles` | bool (1 байт: 0/1) | boolean |  |  |
| 16 | `displayDigits` | bool (1 байт: 0/1) | boolean |  |  |
| 17 | `displayChat` | bool (1 байт: 0/1) | boolean |  |  |
| 18 | `dsplyDrones` | bool (1 байт: 0/1) | boolean |  |  |
| 19 | `showStarsystem` | bool (1 байт: 0/1) | boolean |  |  |
| 20 | `ignoreCARGO` | bool (1 байт: 0/1) | boolean |  |  |
| 21 | `ignoreHostileCARGO` | bool (1 байт: 0/1) | boolean |  |  |
| 22 | `autochangeAmmo` | bool (1 байт: 0/1) | boolean |  |  |
| 23 | `enableFastBuy` | bool (1 байт: 0/1) | boolean |  |  |
| 24 | `selectedLaser` | модуль: int16 id + поля (0 — null) | ammunitiontypemodule |  | [AmmunitionTypeModule](modules.md#ammunitiontypemodule) |
| 25 | `selectedRocket` | модуль: int16 id + поля (0 — null) | ammunitiontypemodule |  | [AmmunitionTypeModule](modules.md#ammunitiontypemodule) |

<a id="shipboosteventboostinfocommand"></a>
### ShipBoostEventBoostInfoCommand

| | |
|---|---|
| id | `22994` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [ShipBoostEventUpdateInfoCommand](commands.md#shipboosteventupdateinfocommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `isShipBoosted` | bool (1 байт: 0/1) | boolean |  |  |

<a id="shipboosteventinfocommand"></a>
### ShipBoostEventInfoCommand

| | |
|---|---|
| id | `18347` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 8 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `boostUpdateInfo` | модуль: int16 id + поля (0 — null) | shipboosteventupdateinfocommand |  | [ShipBoostEventUpdateInfoCommand](commands.md#shipboosteventupdateinfocommand) |
| 2 | `shipBoostSlots` | массив модулей: длина u8, у каждого int16 id + поля | vector.<shipboosteventmodule> |  | элементы — [ShipBoostEventModule](modules.md#shipboosteventmodule) или наследники |

<a id="shipboosteventupdateinfocommand"></a>
### ShipBoostEventUpdateInfoCommand

| | |
|---|---|
| id | `-16613` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [ShipBoostEventInfoCommand](commands.md#shipboosteventinfocommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `isBoostActive` | bool (1 байт: 0/1) | boolean |  |  |
| 2 | `currentSlot` | модуль: int16 id + поля (0 — null) | shipboosteventmodule |  | [ShipBoostEventModule](modules.md#shipboosteventmodule) |
| 3 | `boostInfo` | модуль: int16 id + поля (0 — null) | shipboosteventboostinfocommand |  | [ShipBoostEventBoostInfoCommand](commands.md#shipboosteventboostinfocommand) |
| 4 | `timeToWindowChange` | float64 BE (8 байт) | number |  |  |

<a id="shipcreatecommand"></a>
### ShipCreateCommand

| | |
|---|---|
| id | `83` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 2158 |
| в коде бота | `GameConnection`, `MirrorCapture`, `World`, `WorldFeed` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `userId` | int32 BE (4 байта) | int | rotl 15 |  |
| 2 | `typeId` | строка: u16 длина + UTF-8 | string |  |  |
| 3 | `expansionStage` | int32 BE (4 байта) | int | rotl 8 |  |
| 4 | `clanTag` | строка: u16 длина + UTF-8 | string |  |  |
| 5 | `userName` | строка: u16 длина + UTF-8 | string |  |  |
| 6 | `x` | int32 BE (4 байта) | int | rotl 26 |  |
| 7 | `y` | int32 BE (4 байта) | utf | rotl 17 |  |
| 8 | `factionId` | int32 BE (4 байта) | int | rotl 1 |  |
| 9 | `clanId` | int32 BE (4 байта) | int | rotl 15 |  |
| 10 | `dailyRank` | int32 BE (4 байта) | int | rotl 31 |  |
| 11 | `warnBox` | bool (1 байт: 0/1) | boolean |  |  |
| 12 | `clanDiplomacy` | модуль: int16 id + поля (0 — null) | clanrelationmodule |  | [ClanRelationModule](modules.md#clanrelationmodule) |
| 13 | `galaxyGatesDone` | int32 BE (4 байта) | int | rotl 12 |  |
| 14 | `useSystemFont` | bool (1 байт: 0/1) | boolean |  |  |
| 15 | `npc` | bool (1 байт: 0/1) | boolean |  |  |
| 16 | `cloaked` | bool (1 байт: 0/1) | boolean |  |  |
| 17 | `motherShipId` | int32 BE (4 байта) | int | rotl 10 |  |
| 18 | `positionIndex` | int32 BE (4 байта) | int | rotl 1 |  |
| 19 | `designSet` | строка: u16 длина + UTF-8 | string |  |  |
| 20 | `modifier` | массив модулей: длина u8, у каждого int16 id + поля | vector.<visualmodifiercommand> |  | элементы — [VisualModifierCommand](commands.md#visualmodifiercommand) или наследники |
| 21 | `minimapStrategyModule` | модуль: int16 id + поля (0 — null) | minimapstrategymodule |  | [MinimapStrategyModule](modules.md#minimapstrategymodule) |
| 22 | `specialNpcType` | строка: u16 длина + UTF-8 | string |  |  |

<a id="shipdeselectioncommand"></a>
### ShipDeselectionCommand

| | |
|---|---|
| id | `17` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 245 |
| в коде бота | `World` (разбирает) |

Тело пустое: на проводе только `id:int16`.

<a id="shipdesignaddedcommand"></a>
### ShipDesignAddedCommand

| | |
|---|---|
| id | `31826` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 1 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `lootId` | строка: u16 длина + UTF-8 | string |  |  |

<a id="shipdestroyedcommand"></a>
### ShipDestroyedCommand

| | |
|---|---|
| id | `30` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 1134 |
| в коде бота | `GameConnection`, `MirrorCapture`, `World`, `WorldFeed`, `WorldSnapshot` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `destroyedUserId` | int32 BE (4 байта) | int | rotl 27 |  |
| 2 | `explosionTypeId` | int32 BE (4 байта) | int | rotl 7 |  |

<a id="shipextensionscommand"></a>
### ShipExtensionsCommand

| | |
|---|---|
| id | `288` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 134 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `userId` | int32 BE (4 байта) | int | rotl 30 |  |
| 2 | `extensionStage` | int32 BE (4 байта) | int | rotl 12 |  |

<a id="shipinitializationcommand"></a>
### ShipInitializationCommand

| | |
|---|---|
| id | `49` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 42 |
| в коде бота | `GameCheck`, `GameConnection`, `MirrorCapture`, `StartupSequence`, `World`, `WorldFeed`, `WorldSnapshot` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `userId` | int32 BE (4 байта) | int | rotl 14 |  |
| 2 | `userName` | строка: u16 длина + UTF-8 | string |  |  |
| 3 | `typeId` | строка: u16 длина + UTF-8 | string |  |  |
| 4 | `speed` | int32 BE (4 байта) | int | rotl 20 |  |
| 5 | `shield` | int32 BE (4 байта) | int | rotl 18 |  |
| 6 | `shieldMax` | int32 BE (4 байта) | int | rotl 19 |  |
| 7 | `hitPoints` | float64 BE (8 байт) | number |  |  |
| 8 | `hitMax` | float64 BE (8 байт) | number |  |  |
| 9 | `cargoSpace` | int32 BE (4 байта) | int | rotl 22 |  |
| 10 | `cargoSpaceMax` | int32 BE (4 байта) | int | rotl 14 |  |
| 11 | `nanoHull` | int32 BE (4 байта) | int | rotl 11 |  |
| 12 | `maxNanoHull` | int32 BE (4 байта) | int | rotl 15 |  |
| 13 | `x` | int32 BE (4 байта) | int | rotl 14 |  |
| 14 | `y` | int32 BE (4 байта) | utf | rotl 4 |  |
| 15 | `mapId` | int32 BE (4 байта) | int | rotl 21 |  |
| 16 | `factionId` | int32 BE (4 байта) | int | rotl 27 |  |
| 17 | `clanId` | int32 BE (4 байта) | int | rotl 3 |  |
| 18 | `expansionStage` | int32 BE (4 байта) | int | rotl 5 |  |
| 19 | `premium` | bool (1 байт: 0/1) | boolean |  |  |
| 20 | `ep` | float64 BE (8 байт) | number |  |  |
| 21 | `honourPoints` | float64 BE (8 байт) | number |  |  |
| 22 | `level` | int32 BE (4 байта) | int | rotl 15 |  |
| 23 | `credits` | float64 BE (8 байт) | number |  |  |
| 24 | `uridium` | float64 BE (8 байт) | number |  |  |
| 25 | `jackpot` | float32 BE (4 байта) | number |  |  |
| 26 | `dailyRank` | int32 BE (4 байта) | int | rotl 18 |  |
| 27 | `clanTag` | строка: u16 длина + UTF-8 | string |  |  |
| 28 | `galaxyGatesDone` | int32 BE (4 байта) | int | rotl 27 |  |
| 29 | `useSystemFont` | bool (1 байт: 0/1) | boolean |  |  |
| 30 | `cloaked` | bool (1 байт: 0/1) | boolean |  |  |
| 31 | `refreshMap` | bool (1 байт: 0/1) | boolean |  |  |
| 32 | `captainEnergy` | int32 BE (4 байта) | int | rotl 23 |  |
| 33 | `maxCaptainEnergy` | int32 BE (4 байта) | int | rotl 31 |  |
| 34 | `modifier` | массив модулей: длина u8, у каждого int16 id + поля | vector.<visualmodifiercommand> |  | элементы — [VisualModifierCommand](commands.md#visualmodifiercommand) или наследники |

<a id="shipremovecommand"></a>
### ShipRemoveCommand

| | |
|---|---|
| id | `52` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 2235 |
| в коде бота | `GameConnection`, `MirrorCapture`, `World` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `userId` | int32 BE (4 байта) | int | rotl 5 |  |

<a id="shipselectioncommand"></a>
### ShipSelectionCommand

| | |
|---|---|
| id | `50` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 936 |
| в коде бота | `World` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `userId` | int32 BE (4 байта) | int | rotl 24 |  |
| 2 | `shipType` | int32 BE (4 байта) | int | rotl 27 |  |
| 3 | `shield` | int32 BE (4 байта) | int | rotl 25 |  |
| 4 | `shieldMax` | int32 BE (4 байта) | int | rotl 17 |  |
| 5 | `hitpoints` | float64 BE (8 байт) | number |  |  |
| 6 | `hitpointsMax` | float64 BE (8 байт) | number |  |  |
| 7 | `nanoHull` | int32 BE (4 байта) | int | rotl 31 |  |
| 8 | `maxNanoHull` | int32 BE (4 байта) | int | rotl 29 |  |
| 9 | `shieldSkill` | bool (1 байт: 0/1) | boolean |  |  |

<a id="shipspawnchildswarmcommand"></a>
### ShipSpawnChildSwarmCommand

| | |
|---|---|
| id | `182` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `motherShipId` | int32 BE (4 байта) | int | rotl 17 |  |

<a id="shipupgrademoduleupdatecommand"></a>
### ShipUpgradeModuleUpdateCommand

| | |
|---|---|
| id | `-28162` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 807 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `moduleTypeIds` | массив: длина u8, элементы int32 BE (4 байта) | vector.<int> | rotl 1 |  |
| 2 | `max` | int32 BE (4 байта) | int | rotl 13 |  |
| 3 | `uid` | int32 BE (4 байта) | int | rotl 3 |  |

<a id="shipwarpcanceledcommand"></a>
### ShipWarpCanceledCommand

| | |
|---|---|
| id | `1010` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | `PalladiumStage` (разбирает) |

Тело пустое: на проводе только `id:int16`.

<a id="shipwarpcompletedcommand"></a>
### ShipWarpCompletedCommand

| | |
|---|---|
| id | `1001` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 2 |
| в коде бота | `PalladiumStage` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `currentShipLootId` | строка: u16 длина + UTF-8 | string |  |  |

<a id="shipwarpnotallowedcommand"></a>
### ShipWarpNotAllowedCommand

| | |
|---|---|
| id | `1002` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | `PalladiumStage` (разбирает) |

Тело пустое: на проводе только `id:int16`.

<a id="shipwarpwindowclosecommand"></a>
### ShipWarpWindowCloseCommand

| | |
|---|---|
| id | `1011` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело пустое: на проводе только `id:int16`.

<a id="shipwarpwindowcommand"></a>
### ShipWarpWindowCommand

| | |
|---|---|
| id | `291` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 3 |
| в коде бота | `Hangars`, `PalladiumStage` |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `jumpVoucherCount` | int32 BE (4 байта) | int | rotl 18 |  |
| 2 | `uridium` | float64 BE (8 байт) | number |  |  |
| 3 | `isNearSpacestation` | bool (1 байт: 0/1) | boolean |  |  |
| 4 | `ships` | массив модулей: длина u8, у каждого int16 id + поля | vector.<shipwarpmodule> |  | элементы — [ShipWarpModule](modules.md#shipwarpmodule) или наследники |

<a id="shopitembuycommand"></a>
### ShopItemBuyCommand

| | |
|---|---|
| id | `-29185` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `userHasBoosterPackage` | bool (1 байт: 0/1) | boolean |  |  |
| 2 | `hintEquipTo` | строка: u16 длина + UTF-8 | string |  |  |
| 3 | `action` | строка: u16 длина + UTF-8 | string |  |  |
| 4 | `lootId` | строка: u16 длина + UTF-8 | string |  |  |
| 5 | `sucessMessage` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |
| 6 | `slotSet` | строка: u16 длина + UTF-8 | string |  |  |
| 7 | `secondsLeft` | float64 BE (8 байт) | number |  |  |
| 8 | `configId` | int32 BE (4 байта) | int | rotl 31 |  |
| 9 | `errorMessage` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |
| 10 | `category` | строка: u16 длина + UTF-8 | string |  |  |
| 11 | `canBeSubscribedTo` | bool (1 байт: 0/1) | boolean |  |  |
| 12 | `isSubscriptionRunning` | bool (1 байт: 0/1) | boolean |  |  |
| 13 | `droneId` | float64 BE (8 байт) | number |  |  |
| 14 | `hangarId` | float64 BE (8 байт) | number |  |  |
| 15 | `emptySlotCount` | int32 BE (4 байта) | int | rotl 21 |  |
| 16 | `resultId` | int32 BE (4 байта) | int | rotl 26 |  |
| 17 | `realBuyAmount` | int32 BE (4 байта) | int | rotl 4 |  |
| 18 | `allowAutoEquip` | int32 BE (4 байта) | int | rotl 22 |  |
| 19 | `isSubscriptionPaused` | bool (1 байт: 0/1) | boolean |  |  |
| 20 | `buyCategory` | строка: u16 длина + UTF-8 | string |  |  |
| 21 | `canEquipItemId` | массив: длина u8, элементы float64 BE (8 байт) | vector.<number> |  |  |

<a id="shopitemcommand"></a>
### ShopItemCommand

| | |
|---|---|
| id | `22938` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [ShopItemListCommand](commands.md#shopitemlistcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `isActiveEventItem` | int32 BE (4 байта) | int | rotl 15 |  |
| 2 | `maxAmount` | int32 BE (4 байта) | int | rotl 7 |  |
| 3 | `currency` | строка: u16 длина + UTF-8 | string |  |  |
| 4 | `canBeSubscribedTo` | bool (1 байт: 0/1) | boolean |  |  |
| 5 | `expiresSeconds` | int32 BE (4 байта) | int | rotl 8 |  |
| 6 | `amountsSelectable` | строка: u16 длина + UTF-8 | string |  |  |
| 7 | `elite` | int32 BE (4 байта) | int | rotl 25 |  |
| 8 | `LevelDataList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<shopitemleveldatacommand> |  | элементы — [ShopItemLevelDataCommand](commands.md#shopitemleveldatacommand) или наследники |
| 9 | `saleRemainingTime` | float64 BE (8 байт) | number |  |  |
| 10 | `maxlevel` | int32 BE (4 байта) | int | rotl 19 |  |
| 11 | `discountPercent` | строка: u16 длина + UTF-8 | string |  |  |
| 12 | `levelGrades` | строка: u16 длина + UTF-8 | string |  |  |
| 13 | `isPaymentItem` | int32 BE (4 байта) | int | rotl 25 |  |
| 14 | `lootId` | строка: u16 длина + UTF-8 | string |  |  |
| 15 | `isSubscriptionRunning` | bool (1 байт: 0/1) | boolean |  |  |
| 16 | `limitMax` | int32 BE (4 байта) | int | rotl 28 |  |
| 17 | `isSubscriptionPaused` | bool (1 байт: 0/1) | boolean |  |  |
| 18 | `secondsLeft` | float64 BE (8 байт) | number |  |  |
| 19 | `cost` | строка: u16 длина + UTF-8 | string |  |  |
| 20 | `category` | строка: u16 длина + UTF-8 | string |  |  |
| 21 | `price` | массив: длина u8, элементы float32 BE (4 байта) | vector.<number> |  |  |
| 22 | `limitAmount` | int32 BE (4 байта) | int | rotl 21 |  |
| 23 | `limitType` | int16 BE (2 байта) | short |  |  |
| 24 | `userHasBoosterPackage` | bool (1 байт: 0/1) | boolean |  |  |
| 25 | `buyMore` | bool (1 байт: 0/1) | boolean |  |  |
| 26 | `isServerExclusive` | int32 BE (4 байта) | int | rotl 18 |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `LIMITTYPE_none` | int | `0` |
| `LIMITTYPE_daily` | int | `1` |
| `LIMITTYPE_weekly` | int | `2` |
| `LIMITTYPE_monthly` | int | `3` |
| `LIMITTYPE_eventLimited` | int | `4` |
| `LIMITTYPE__MAX` | int | `5` |

<a id="shopitemleveldatacommand"></a>
### ShopItemLevelDataCommand

| | |
|---|---|
| id | `15386` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [ShopItemCommand](commands.md#shopitemcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `isPaymentItem` | int32 BE (4 байта) | int | rotl 31 |  |
| 2 | `price` | int32 BE (4 байта) | int | rotl 7 |  |
| 3 | `cost` | строка: u16 длина + UTF-8 | string |  |  |
| 4 | `currency` | строка: u16 длина + UTF-8 | string |  |  |
| 5 | `isElite` | int32 BE (4 байта) | int | rotl 16 |  |
| 6 | `discountPercent` | строка: u16 длина + UTF-8 | string |  |  |

<a id="shopitemlistcommand"></a>
### ShopItemListCommand

| | |
|---|---|
| id | `3915` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 32 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `promptList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<shoplabelprompt> |  | элементы — [ShopLabelPrompt](other.md#shoplabelprompt) или наследники |
| 2 | `currentShipLootId` | строка: u16 длина + UTF-8 | string |  |  |
| 3 | `category` | строка: u16 длина + UTF-8 | string |  |  |
| 4 | `itemList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<shopitemcommand> |  | элементы — [ShopItemCommand](commands.md#shopitemcommand) или наследники |

<a id="showclaninfocommand"></a>
### ShowClanInfoCommand

| | |
|---|---|
| id | `-7755` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `errorMsg` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |
| 2 | `success` | bool (1 байт: 0/1) | boolean |  |  |
| 3 | `clanInfoCommand` | модуль: int16 id + поля (0 — null) | claninfocommand |  | [ClanInfoCommand](commands.md#claninfocommand) |

<a id="skilltreeinfocommand"></a>
### SkillTreeInfoCommand

| | |
|---|---|
| id | `7085` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [ResetSkillTreeCommand](commands.md#resetskilltreecommand), [SkillTreeListCommand](commands.md#skilltreelistcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `id` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `curLevel` | int32 BE (4 байта) | int | rotl 26 |  |

<a id="skilltreelistcommand"></a>
### SkillTreeListCommand

| | |
|---|---|
| id | `30871` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `researchPoints` | int32 BE (4 байта) | int | rotl 16 |  |
| 2 | `logFiles` | int32 BE (4 байта) | int | rotl 7 |  |
| 3 | `required` | int32 BE (4 байта) | int | rotl 19 |  |
| 4 | `resetCount` | int32 BE (4 байта) | int | rotl 30 |  |
| 5 | `resetPrice` | int32 BE (4 байта) | int | rotl 15 |  |
| 6 | `list` | массив модулей: длина u8, у каждого int16 id + поля | vector.<skilltreeinfocommand> |  | элементы — [SkillTreeInfoCommand](commands.md#skilltreeinfocommand) или наследники |

<a id="skylabactiverobotslefttimecommand"></a>
### SkylabActiveRobotsLeftTimeCommand

| | |
|---|---|
| id | `1889` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [SkylabModuleProductivityCommand](commands.md#skylabmoduleproductivitycommand), [SkylabUnifiedReceiptCommand](commands.md#skylabunifiedreceiptcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `uridium` | int32 BE (4 байта) | int | rotl 21 |  |
| 2 | `leftTime` | float64 BE (8 байт) | number |  |  |

<a id="skylabcollectorinfocommand"></a>
### SkylabCollectorInfoCommand

| | |
|---|---|
| id | `28926` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [SkylabViewModuleBackCommand](commands.md#skylabviewmodulebackcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `production` | int32 BE (4 байта) | int | rotl 26 |  |
| 2 | `leftTime` | float64 BE (8 байт) | number |  |  |
| 3 | `maxTime` | float64 BE (8 байт) | number |  |  |

<a id="skylabmainviewcommand"></a>
### SkylabMainViewCommand

| | |
|---|---|
| id | `31128` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `listModule` | массив модулей: длина u8, у каждого int16 id + поля | vector.<skylabmainviewmodulecommand> |  | элементы — [SkylabMainViewModuleCommand](commands.md#skylabmainviewmodulecommand) или наследники |
| 2 | `oreList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<skylabstorageorecommand> |  | элементы — [SkylabStorageOreCommand](commands.md#skylabstorageorecommand) или наследники |

<a id="skylabmainviewmodulecommand"></a>
### SkylabMainViewModuleCommand

| | |
|---|---|
| id | `-32467` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [SkylabMainViewCommand](commands.md#skylabmainviewcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `maxLevel` | int32 BE (4 байта) | int | rotl 8 |  |
| 2 | `currentPower` | int32 BE (4 байта) | int | rotl 3 |  |
| 3 | `maxPower` | int32 BE (4 байта) | int | rotl 14 |  |
| 4 | `state` | строка: u16 длина + UTF-8 | string |  |  |
| 5 | `level` | int32 BE (4 байта) | int | rotl 27 |  |
| 6 | `efficiency` | int32 BE (4 байта) | int | rotl 21 |  |
| 7 | `moduleType` | строка: u16 длина + UTF-8 | string |  |  |

<a id="skylabmoduleproductivitycommand"></a>
### SkylabModuleProductivityCommand

| | |
|---|---|
| id | `-6027` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [SkylabViewModuleBackCommand](commands.md#skylabviewmodulebackcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `type2Price` | модуль: int16 id + поля (0 — null) | skylabrobotpricecommand |  | [SkylabRobotPriceCommand](commands.md#skylabrobotpricecommand) |
| 2 | `bonus` | int32 BE (4 байта) | int | rotl 8 |  |
| 3 | `inStorage` | int32 BE (4 байта) | int | rotl 17 |  |
| 4 | `active` | int32 BE (4 байта) | int | rotl 3 |  |
| 5 | `efficienty` | int32 BE (4 байта) | int | rotl 8 |  |
| 6 | `maxActive` | int32 BE (4 байта) | int | rotl 22 |  |
| 7 | `robotsLeftTimeList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<skylabactiverobotslefttimecommand> |  | элементы — [SkylabActiveRobotsLeftTimeCommand](commands.md#skylabactiverobotslefttimecommand) или наследники |
| 8 | `type1Price` | модуль: int16 id + поля (0 — null) | skylabrobotpricecommand |  | [SkylabRobotPriceCommand](commands.md#skylabrobotpricecommand) |

<a id="skylabmoduleupgradecommand"></a>
### SkylabModuleUpgradeCommand

| | |
|---|---|
| id | `12887` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [SkylabViewModuleBackCommand](commands.md#skylabviewmodulebackcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `timeLeft` | float64 BE (8 байт) | number |  |  |
| 2 | `credits` | int32 BE (4 байта) | int | rotl 1 |  |
| 3 | `uridiumInstant` | int32 BE (4 байта) | int | rotl 16 |  |
| 4 | `terbium` | int32 BE (4 байта) | int | rotl 30 |  |
| 5 | `timeNormal` | float64 BE (8 байт) | number |  |  |
| 6 | `endurium` | int32 BE (4 байта) | int | rotl 12 |  |
| 7 | `prometium` | int32 BE (4 байта) | int | rotl 5 |  |

<a id="skylabrobotpricecommand"></a>
### SkylabRobotPriceCommand

| | |
|---|---|
| id | `2858` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [SkylabModuleProductivityCommand](commands.md#skylabmoduleproductivitycommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `priceType` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `value` | int32 BE (4 байта) | int | rotl 29 |  |

<a id="skylabstorageinfocommand"></a>
### SkylabStorageInfoCommand

| | |
|---|---|
| id | `24876` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [SkylabViewModuleBackCommand](commands.md#skylabviewmodulebackcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `efficiency` | int32 BE (4 байта) | int | rotl 9 |  |
| 2 | `infoOreList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<skylabstorageorecommand> |  | элементы — [SkylabStorageOreCommand](commands.md#skylabstorageorecommand) или наследники |

<a id="skylabstorageorecommand"></a>
### SkylabStorageOreCommand

| | |
|---|---|
| id | `25850` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [SkylabMainViewCommand](commands.md#skylabmainviewcommand), [SkylabStorageInfoCommand](commands.md#skylabstorageinfocommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `current` | int32 BE (4 байта) | int | rotl 11 |  |
| 2 | `oreName` | строка: u16 длина + UTF-8 | string |  |  |
| 3 | `capacity` | int32 BE (4 байта) | int | rotl 2 |  |
| 4 | `oreId` | int32 BE (4 байта) | int | rotl 28 |  |

<a id="skylabunifiedreceiptcommand"></a>
### SkylabUnifiedReceiptCommand

| | |
|---|---|
| id | `12836` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `robotsLeftTimeList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<skylabactiverobotslefttimecommand> |  | элементы — [SkylabActiveRobotsLeftTimeCommand](commands.md#skylabactiverobotslefttimecommand) или наследники |
| 2 | `resultId` | int32 BE (4 байта) | int | rotl 27 |  |
| 3 | `transportPrice` | int32 BE (4 байта) | int | rotl 12 |  |
| 4 | `errorId` | массив модулей: длина u8, у каждого int16 id + поля | vector.<basestackcommand> |  | элементы — [BaseStackCommand](commands.md#basestackcommand) или наследники |
| 5 | `sucessId` | массив модулей: длина u8, у каждого int16 id + поля | vector.<basestackcommand> |  | элементы — [BaseStackCommand](commands.md#basestackcommand) или наследники |
| 6 | `subaction` | строка: u16 длина + UTF-8 | string |  |  |
| 7 | `construction` | строка: u16 длина + UTF-8 | string |  |  |

<a id="skylabviewmodulebackcommand"></a>
### SkylabViewModuleBackCommand

| | |
|---|---|
| id | `-21175` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `strorageInfo` | модуль: int16 id + поля (0 — null) | skylabstorageinfocommand |  | [SkylabStorageInfoCommand](commands.md#skylabstorageinfocommand) |
| 2 | `xenoInfo` | модуль: int16 id + поля (0 — null) | skylabxenoinfocommand |  | [SkylabXenoInfoCommand](commands.md#skylabxenoinfocommand) |
| 3 | `collectorInfo` | модуль: int16 id + поля (0 — null) | skylabcollectorinfocommand |  | [SkylabCollectorInfoCommand](commands.md#skylabcollectorinfocommand) |
| 4 | `upgrade` | модуль: int16 id + поля (0 — null) | skylabmoduleupgradecommand |  | [SkylabModuleUpgradeCommand](commands.md#skylabmoduleupgradecommand) |
| 5 | `productivity` | модуль: int16 id + поля (0 — null) | skylabmoduleproductivitycommand |  | [SkylabModuleProductivityCommand](commands.md#skylabmoduleproductivitycommand) |
| 6 | `moduleName` | строка: u16 длина + UTF-8 | string |  |  |

<a id="skylabxenoinfocommand"></a>
### SkylabXenoInfoCommand

| | |
|---|---|
| id | `-1386` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [SkylabViewModuleBackCommand](commands.md#skylabviewmodulebackcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `activeEnergy` | int32 BE (4 байта) | int | rotl 23 |  |
| 2 | `activeEfficiency` | int32 BE (4 байта) | int | rotl 7 |  |
| 3 | `activeConsumption` | int32 BE (4 байта) | int | rotl 29 |  |
| 4 | `inactiveConsumption` | int32 BE (4 байта) | int | rotl 5 |  |

<a id="slotbarinitializationcommand"></a>
### SlotBarInitializationCommand

| | |
|---|---|
| id | `15188` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [MenuInitializationCommand](commands.md#menuinitializationcommand) |
| в записях сессий | не встречался |
| в коде бота | `World` |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `slotBarPosition` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `visible` | bool (1 байт: 0/1) | boolean |  |  |
| 3 | `slotBarOrder` | строка: u16 длина + UTF-8 | string |  |  |
| 4 | `slotBarId` | строка: u16 длина + UTF-8 | string |  |  |
| 5 | `slots` | массив модулей: длина int16, у каждого int16 id + поля | vector.<slotinfocommand> |  | элементы — [SlotInfoCommand](commands.md#slotinfocommand) или наследники |

<a id="slotinfocommand"></a>
### SlotInfoCommand

| | |
|---|---|
| id | `-12099` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [SlotBarInitializationCommand](commands.md#slotbarinitializationcommand) |
| в записях сессий | не встречался |
| в коде бота | `World` |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `slotId` | int32 BE (4 байта) | int | rotl 28 |  |
| 2 | `menuItemId` | строка: u16 длина + UTF-8 | string |  |  |

<a id="spaceballinitializescorecommand"></a>
### SpaceBallInitializeScoreCommand

| | |
|---|---|
| id | `190` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `scoreMars` | int32 BE (4 байта) | int | rotl 2 |  |
| 2 | `scoreEarth` | int32 BE (4 байта) | int | rotl 27 |  |
| 3 | `scoreVenus` | int32 BE (4 байта) | int | rotl 8 |  |
| 4 | `ownerFactionId` | int32 BE (4 байта) | int | rotl 12 |  |
| 5 | `speed` | int32 BE (4 байта) | int | rotl 29 |  |

<a id="spaceballupdatescorecommand"></a>
### SpaceBallUpdateScoreCommand

| | |
|---|---|
| id | `191` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `factionId` | int32 BE (4 байта) | int | rotl 31 |  |
| 2 | `score` | int32 BE (4 байта) | int | rotl 10 |  |
| 3 | `gateId` | int32 BE (4 байта) | int | rotl 23 |  |

<a id="spaceballupdatespeedcommand"></a>
### SpaceBallUpdateSpeedCommand

| | |
|---|---|
| id | `192` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `factionId` | int32 BE (4 байта) | int | rotl 12 |  |
| 2 | `speed` | int32 BE (4 байта) | int | rotl 31 |  |

<a id="spaceplaguebosssummoningprogresscommand"></a>
### SpacePlagueBossSummoningProgressCommand

| | |
|---|---|
| id | `5504` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [SpacePlagueStatusCommand](commands.md#spaceplaguestatuscommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `waveGroup` | int16 BE (2 байта) | short |  |  |
| 2 | `minionsCounter` | модуль: int16 id + поля (0 — null) | spaceplaguecounterdatamodule |  | [SpacePlagueCounterDataModule](modules.md#spaceplaguecounterdatamodule) |
| 3 | `bossCounter` | модуль: int16 id + поля (0 — null) | spaceplaguecounterdatamodule |  | [SpacePlagueCounterDataModule](modules.md#spaceplaguecounterdatamodule) |

Константы:

| имя | тип | значение |
|---|---|---|
| `SPACEPLAGUEBOSSSUMMONINGWAVEGROUPTYPE_WAVE_1` | int | `0` |
| `SPACEPLAGUEBOSSSUMMONINGWAVEGROUPTYPE_WAVE_2` | int | `1` |
| `SPACEPLAGUEBOSSSUMMONINGWAVEGROUPTYPE_WAVE_3` | int | `2` |
| `SPACEPLAGUEBOSSSUMMONINGWAVEGROUPTYPE__MAX` | int | `3` |

<a id="spaceplagueinfectionstatuscommand"></a>
### SpacePlagueInfectionStatusCommand

| | |
|---|---|
| id | `-6959` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [SpacePlagueStatusCommand](commands.md#spaceplaguestatuscommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `infected` | bool (1 байт: 0/1) | boolean |  |  |
| 2 | `remainingTime` | int32 BE (4 байта) | int | rotl 16 |  |

<a id="spaceplagueratingstatuscommand"></a>
### SpacePlagueRatingStatusCommand

| | |
|---|---|
| id | `20900` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [SpacePlagueStatusCommand](commands.md#spaceplaguestatuscommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `infectedPoints` | int32 BE (4 байта) | int | rotl 3 |  |
| 2 | `healthyPoints` | int32 BE (4 байта) | int | rotl 25 |  |

<a id="spaceplaguestatuscommand"></a>
### SpacePlagueStatusCommand

| | |
|---|---|
| id | `-4760` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `rating` | модуль: int16 id + поля (0 — null) | spaceplagueratingstatuscommand |  | [SpacePlagueRatingStatusCommand](commands.md#spaceplagueratingstatuscommand) |
| 2 | `infection` | модуль: int16 id + поля (0 — null) | spaceplagueinfectionstatuscommand |  | [SpacePlagueInfectionStatusCommand](commands.md#spaceplagueinfectionstatuscommand) |
| 3 | `bossSummoningInfos` | массив модулей: длина u8, у каждого int16 id + поля | vector.<spaceplaguebosssummoningprogresscommand> |  | элементы — [SpacePlagueBossSummoningProgressCommand](commands.md#spaceplaguebosssummoningprogresscommand) или наследники |

<a id="spacesearcheventscommand"></a>
### SpaceSearchEventsCommand

| | |
|---|---|
| id | `8799` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 1 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `eventIds` | массив модулей: длина u8, у каждого int16 id + поля | vector.<eventcommand> |  | элементы — [EventCommand](commands.md#eventcommand) или наследники |
| 2 | `rewards` | массив модулей: длина u8, у каждого int16 id + поля | vector.<rewardmodule> |  | элементы — [RewardModule](modules.md#rewardmodule) или наследники |
| 3 | `planets` | массив модулей: длина u8, у каждого int16 id + поля | vector.<planetcommand> |  | элементы — [PlanetCommand](commands.md#planetcommand) или наследники |

<a id="spacesearchinfocommand"></a>
### SpaceSearchInfoCommand

| | |
|---|---|
| id | `-12212` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 355 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `cost` | float64 BE (8 байт) | number |  |  |
| 2 | `quantity` | float64 BE (8 байт) | number |  |  |
| 3 | `planetIndex` | int32 BE (4 байта) | int | rotl 3 |  |
| 4 | `planetPct` | int32 BE (4 байта) | int | rotl 31 |  |
| 5 | `lootId` | строка: u16 длина + UTF-8 | string |  |  |

<a id="spacesearchmissionlistcommand"></a>
### SpaceSearchMissionListCommand

| | |
|---|---|
| id | `-2653` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 20 |
| в коде бота | `QuestBook` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `missions` | массив модулей: длина u8, у каждого int16 id + поля | vector.<eventquestdefinitionmodule> |  | элементы — [EventQuestDefinitionModule](modules.md#eventquestdefinitionmodule) или наследники |

<a id="spacesearchsectorrewardscommand"></a>
### SpaceSearchSectorRewardsCommand

| | |
|---|---|
| id | `-8852` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 39 |
| в коде бота | `QuestBook` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `rewards` | массив модулей: длина u8, у каждого int16 id + поля | vector.<spacesearchsectorrewards> |  | элементы — [SpaceSearchSectorRewards](other.md#spacesearchsectorrewards) или наследники |

<a id="spacestationcommand"></a>
### SpaceStationCommand

| | |
|---|---|
| id | `8256` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 11 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `id` | int32 BE (4 байта) | int | rotl 17 |  |
| 2 | `type` | int32 BE (4 байта) | int | rotl 19 |  |
| 3 | `posX` | int32 BE (4 байта) | int | rotl 20 |  |
| 4 | `posY` | int32 BE (4 байта) | int | rotl 17 |  |
| 5 | `peaceRadius` | int32 BE (4 байта) | int | rotl 12 |  |

<a id="specialeventpaymentactorcommand"></a>
### SpecialEventPaymentActorCommand

| | |
|---|---|
| id | `396` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `eventType` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `command` | модуль: int16 id + поля (0 — null) | eventpaymentactorcommand |  | [EventPaymentActorCommand](commands.md#eventpaymentactorcommand) |

<a id="spotlightpositioncommand"></a>
### SpotLightPositionCommand

| | |
|---|---|
| id | `17350` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `id` | int32 BE (4 байта) | int | rotl 25 |  |
| 2 | `y` | int32 BE (4 байта) | int | rotl 26 |  |
| 3 | `x` | int32 BE (4 байта) | int | rotl 17 |  |

<a id="starmapstationcommand"></a>
### StarmapStationCommand

| | |
|---|---|
| id | `1150` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 44 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `currentServerTimestamp` | float64 BE (8 байт) | number |  |  |
| 2 | `stations` | массив модулей: длина u8, у каждого int16 id + поля | vector.<starmapstationinfo> |  | элементы — [StarmapStationInfo](other.md#starmapstationinfo) или наследники |

<a id="startcapsulecollectcommand"></a>
### StartCapsuleCollectCommand

| | |
|---|---|
| id | `25904` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `timer` | int32 BE (4 байта) | int | rotl 3 |  |
| 2 | `collectorId` | int32 BE (4 байта) | int | rotl 31 |  |
| 3 | `assetId` | int32 BE (4 байта) | int | rotl 28 |  |

<a id="stopcapsulecollectcommand"></a>
### StopCapsuleCollectCommand

| | |
|---|---|
| id | `-14584` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `collectorId` | int32 BE (4 байта) | int | rotl 25 |  |

<a id="strikeandexitinfocommand"></a>
### StrikeAndExitInfoCommand

| | |
|---|---|
| id | `28061` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `vip` | bool (1 байт: 0/1) | boolean |  |  |
| 2 | `nextOpenSeconds` | int32 BE (4 байта) | int | rotl 8 |  |
| 3 | `currentGetStellarCoin` | int32 BE (4 байта) | int | rotl 29 |  |
| 4 | `inDouble` | bool (1 байт: 0/1) | boolean |  |  |
| 5 | `StellarCoinLimit` | int32 BE (4 байта) | int | rotl 31 |  |
| 6 | `inSession` | bool (1 байт: 0/1) | boolean |  |  |

<a id="strikeandexitmapinfocommand"></a>
### StrikeAndExitMapInfoCommand

| | |
|---|---|
| id | `14238` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `nextSpawnSeconds` | int32 BE (4 байта) | int | rotl 29 |  |
| 2 | `remainingTime` | int32 BE (4 байта) | int | rotl 8 |  |
| 3 | `npcRemainingQuantity` | массив: длина u8, элементы int32 BE (4 байта) | vector.<int> | rotl 8 |  |
| 4 | `spotLightUserY` | int32 BE (4 байта) | int | rotl 8 |  |
| 5 | `nextSpawnBossSeconds` | int32 BE (4 байта) | int | rotl 16 |  |
| 6 | `bossAlive` | bool (1 байт: 0/1) | boolean |  |  |
| 7 | `bossType` | int32 BE (4 байта) | int | rotl 22 |  |
| 8 | `boxType` | строка: u16 длина + UTF-8 | string |  |  |
| 9 | `spotLightUserX` | int32 BE (4 байта) | int | rotl 13 |  |
| 10 | `stellarCoinLimit` | int32 BE (4 байта) | int | rotl 13 |  |
| 11 | `npcTypes` | массив: длина u8, элементы int32 BE (4 байта) | vector.<int> | rotl 4 |  |
| 12 | `boxRemainingQuantity` | int32 BE (4 байта) | int | rotl 25 |  |
| 13 | `spotLightUserName` | строка: u16 длина + UTF-8 | string |  |  |

<a id="strikeandexitremovescorecommand"></a>
### StrikeAndExitRemoveScoreCommand

| | |
|---|---|
| id | `-29514` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело пустое: на проводе только `id:int16`.

<a id="strikeandexitscorecommand"></a>
### StrikeAndExitScoreCommand

| | |
|---|---|
| id | `-26419` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `score` | int32 BE (4 байта) | int | rotl 30 |  |
| 2 | `uid` | int32 BE (4 байта) | int | rotl 10 |  |

<a id="synthesiscostlootcommand"></a>
### SynthesisCostLootCommand

| | |
|---|---|
| id | `28836` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [SynthesisModuleCommand](commands.md#synthesismodulecommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `lootId` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `star` | int32 BE (4 байта) | int | rotl 10 |  |
| 3 | `certain` | bool (1 байт: 0/1) | boolean |  |  |
| 4 | `amount` | int32 BE (4 байта) | int | rotl 7 |  |

<a id="synthesisgroupcommand"></a>
### SynthesisGroupCommand

| | |
|---|---|
| id | `-24849` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [SynthesisListCommand](commands.md#synthesislistcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `button` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `group` | строка: u16 длина + UTF-8 | string |  |  |
| 3 | `moduleList` | массив модулей: длина int16, у каждого int16 id + поля | vector.<synthesismodulelistcommand> |  | элементы — [SynthesisModuleListCommand](commands.md#synthesismodulelistcommand) или наследники |

<a id="synthesisinventorycommand"></a>
### SynthesisInventoryCommand

| | |
|---|---|
| id | `12881` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `equipmentInventoryItems` | массив модулей: длина int16, у каждого int16 id + поля | vector.<hangarshipequipmentinventoryitem> |  | элементы — [HangarShipEquipmentInventoryItem](other.md#hangarshipequipmentinventoryitem) или наследники |
| 2 | `remove` | bool (1 байт: 0/1) | boolean |  |  |

<a id="synthesislistcommand"></a>
### SynthesisListCommand

| | |
|---|---|
| id | `-4042` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 32 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `groups` | массив модулей: длина int16, у каждого int16 id + поля | vector.<synthesisgroupcommand> |  | элементы — [SynthesisGroupCommand](commands.md#synthesisgroupcommand) или наследники |

<a id="synthesismodulecommand"></a>
### SynthesisModuleCommand

| | |
|---|---|
| id | `23620` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [SynthesisModuleListCommand](commands.md#synthesismodulelistcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `affectedShip` | int32 BE (4 байта) | int | rotl 30 |  |
| 2 | `moduleGroupType` | строка: u16 длина + UTF-8 | string |  |  |
| 3 | `star` | int32 BE (4 байта) | int | rotl 17 |  |
| 4 | `costs` | массив модулей: длина u8, у каждого int16 id + поля | vector.<synthesiscostlootcommand> |  | элементы — [SynthesisCostLootCommand](commands.md#synthesiscostlootcommand) или наследники |
| 5 | `lootId` | строка: u16 длина + UTF-8 | string |  |  |

<a id="synthesismodulelistcommand"></a>
### SynthesisModuleListCommand

| | |
|---|---|
| id | `29263` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [SynthesisGroupCommand](commands.md#synthesisgroupcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `modules` | массив модулей: длина u8, у каждого int16 id + поля | vector.<synthesismodulecommand> |  | элементы — [SynthesisModuleCommand](commands.md#synthesismodulecommand) или наследники |
| 2 | `moduleListGroupType` | строка: u16 длина + UTF-8 | string |  |  |

<a id="tdmresultcommand"></a>
### TdmResultCommand

| | |
|---|---|
| id | `-6150` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `winnerScore` | int32 BE (4 байта) | int | rotl 11 |  |
| 2 | `winner` | модуль: int16 id + поля (0 — null) | factionmodule |  | [FactionModule](modules.md#factionmodule) |
| 3 | `loser` | модуль: int16 id + поля (0 — null) | factionmodule |  | [FactionModule](modules.md#factionmodule) |
| 4 | `loserScore` | int32 BE (4 байта) | int | rotl 16 |  |
| 5 | `matchDurationInSeconds` | int32 BE (4 байта) | int | rotl 1 |  |
| 6 | `targetScore` | int32 BE (4 байта) | int | rotl 25 |  |

<a id="teamdeathmatchdetailcommand"></a>
### TeamDeathMatchDetailCommand

| | |
|---|---|
| id | `1527` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `matchId` | int32 BE (4 байта) | int | rotl 25 |  |
| 2 | `ownFaction` | модуль: int16 id + поля (0 — null) | factionmodule |  | [FactionModule](modules.md#factionmodule) |
| 3 | `opponentFaction` | модуль: int16 id + поля (0 — null) | factionmodule |  | [FactionModule](modules.md#factionmodule) |
| 4 | `playersInOwnTeam` | int32 BE (4 байта) | int | rotl 20 |  |
| 5 | `playersInOpponentTeam` | int32 BE (4 байта) | int | rotl 3 |  |
| 6 | `pointsOfOwnTeam` | int32 BE (4 байта) | int | rotl 24 |  |
| 7 | `pointsOfOpponentTeam` | int32 BE (4 байта) | int | rotl 9 |  |
| 8 | `minPlayersPerTeam` | int32 BE (4 байта) | int | rotl 28 |  |
| 9 | `maxPlayersPerTeam` | int32 BE (4 байта) | int | rotl 11 |  |
| 10 | `remainingTimeInSecs` | int32 BE (4 байта) | int | rotl 28 |  |
| 11 | `maxTimeInSecs` | int32 BE (4 байта) | int | rotl 18 |  |

<a id="teamdeathmatchdraftconfirmationcommand"></a>
### TeamDeathMatchDraftConfirmationCommand

| | |
|---|---|
| id | `19521` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `seconds` | int32 BE (4 байта) | int | rotl 27 |  |

<a id="teamdeathmatcherrorcommand"></a>
### TeamDeathMatchErrorCommand

| | |
|---|---|
| id | `9131` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `errorType` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `ERRORTYPE_LEVEL_TOO_LOW` | int | `0` |
| `ERRORTYPE_QUEUE_FULL` | int | `1` |
| `ERRORTYPE_NO_MATCH_FOR_FACTION` | int | `2` |
| `ERRORTYPE_MATCH_ENDED` | int | `3` |
| `ERRORTYPE__MAX` | int | `4` |

<a id="teamdeathmatchoverviewcommand"></a>
### TeamDeathMatchOverviewCommand

| | |
|---|---|
| id | `1521` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `minLevel` | int32 BE (4 байта) | int | rotl 11 |  |
| 2 | `maxLevel` | int32 BE (4 байта) | int | rotl 12 |  |
| 3 | `queuedForMatch` | int32 BE (4 байта) | int | rotl 7 |  |
| 4 | `overviewModules` | массив модулей: длина u8, у каждого int16 id + поля | vector.<teamdeathmatchoverviewmodule> |  | элементы — [TeamDeathMatchOverviewModule](modules.md#teamdeathmatchoverviewmodule) или наследники |

<a id="teamdeathmatchoverviewinitcommand"></a>
### TeamDeathMatchOverviewInitCommand

| | |
|---|---|
| id | `2521` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `minLevel` | int32 BE (4 байта) | int | rotl 25 |  |
| 2 | `maxLevel` | int32 BE (4 байта) | int | rotl 30 |  |
| 3 | `queuedForMatch` | int32 BE (4 байта) | int | rotl 29 |  |
| 4 | `overviewModules` | массив модулей: длина u8, у каждого int16 id + поля | vector.<teamdeathmatchoverviewmodule> |  | элементы — [TeamDeathMatchOverviewModule](modules.md#teamdeathmatchoverviewmodule) или наследники |

<a id="teamdeathmatchresultscreencommand"></a>
### TeamDeathMatchResultScreenCommand

| | |
|---|---|
| id | `-1217` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `opponentFaction` | модуль: int16 id + поля (0 — null) | factionmodule |  | [FactionModule](modules.md#factionmodule) |
| 2 | `resultState` | int16 BE (2 байта) | short |  |  |
| 3 | `ownFaction` | модуль: int16 id + поля (0 — null) | factionmodule |  | [FactionModule](modules.md#factionmodule) |
| 4 | `opponentPlayers` | массив модулей: длина u8, у каждого int16 id + поля | vector.<teamdeathmatchresultscreenplayermodule> |  | элементы — [TeamDeathMatchResultScreenPlayerModule](modules.md#teamdeathmatchresultscreenplayermodule) или наследники |
| 5 | `playerSessionKills` | int32 BE (4 байта) | int | rotl 27 |  |
| 6 | `rewards` | массив модулей: длина u8, у каждого int16 id + поля | vector.<rewardmodule> |  | элементы — [RewardModule](modules.md#rewardmodule) или наследники |
| 7 | `playerSessionDeaths` | int32 BE (4 байта) | int | rotl 29 |  |
| 8 | `ownPlayers` | массив модулей: длина u8, у каждого int16 id + поля | vector.<teamdeathmatchresultscreenplayermodule> |  | элементы — [TeamDeathMatchResultScreenPlayerModule](modules.md#teamdeathmatchresultscreenplayermodule) или наследники |
| 9 | `hint` | модуль: int16 id + поля (0 — null) | hintmodule |  | [HintModule](modules.md#hintmodule) |

Константы:

| имя | тип | значение |
|---|---|---|
| `RESULTSTATE_WIN` | int | `0` |
| `RESULTSTATE_LOSE` | int | `1` |
| `RESULTSTATE_NO_LIFES_LEFT` | int | `2` |
| `RESULTSTATE_DRAW` | int | `3` |
| `RESULTSTATE__MAX` | int | `4` |

<a id="teamdeathmatchstatusupdatecommand"></a>
### TeamDeathMatchStatusUpdateCommand

| | |
|---|---|
| id | `1667` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `currentFactionScores` | массив модулей: длина u8, у каждого int16 id + поля | vector.<factionscoremodule> |  | элементы — [FactionScoreModule](modules.md#factionscoremodule) или наследники |
| 2 | `maxScore` | int32 BE (4 байта) | int | rotl 11 |  |
| 3 | `remainingLifes` | int32 BE (4 байта) | int | rotl 16 |  |
| 4 | `remainingSeconds` | int32 BE (4 байта) | int | rotl 28 |  |
| 5 | `initSeconds` | int32 BE (4 байта) | int | rotl 21 |  |
| 6 | `overallEventScores` | массив модулей: длина u8, у каждого int16 id + поля | vector.<factionscoremodule> |  | элементы — [FactionScoreModule](modules.md#factionscoremodule) или наследники |

<a id="techactivationcommand"></a>
### TechActivationCommand

| | |
|---|---|
| id | `73` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `techType` | модуль: int16 id + поля (0 — null) | techtypemodule |  | [TechTypeModule](modules.md#techtypemodule) |
| 2 | `userId` | int32 BE (4 байта) | int | rotl 16 |  |

<a id="techdeactivationcommand"></a>
### TechDeactivationCommand

| | |
|---|---|
| id | `74` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `techType` | модуль: int16 id + поля (0 — null) | techtypemodule |  | [TechTypeModule](modules.md#techtypemodule) |
| 2 | `userId` | int32 BE (4 байта) | int | rotl 27 |  |

<a id="techstatuscommand"></a>
### TechStatusCommand

| | |
|---|---|
| id | `72` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `techStatusItems` | массив модулей: длина u8, у каждого int16 id + поля | vector.<techstatusitemmodule> |  | элементы — [TechStatusItemModule](modules.md#techstatusitemmodule) или наследники |

<a id="tieredarenaeventinfocommand"></a>
### TieredArenaEventInfoCommand

| | |
|---|---|
| id | `19553` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `tieredUpdateCommand` | модуль: int16 id + поля (0 — null) | tieredarenaeventtierupdatecommand |  | [TieredArenaEventTierUpdateCommand](commands.md#tieredarenaeventtierupdatecommand) |
| 2 | `timeToArenaClose` | float64 BE (8 байт) | number |  |  |
| 3 | `timeToNextArenaOpen` | float64 BE (8 байт) | number |  |  |
| 4 | `reputationUpdateCommand` | модуль: int16 id + поля (0 — null) | tieredarenaeventselfreputationupdatecommand |  | [TieredArenaEventSelfReputationUpdateCommand](commands.md#tieredarenaeventselfreputationupdatecommand) |
| 5 | `timeToEventEnd` | float64 BE (8 байт) | number |  |  |
| 6 | `reputationRanges` | массив модулей: длина u8, у каждого int16 id + поля | vector.<rankrewardrangemodule> |  | элементы — [RankRewardRangeModule](modules.md#rankrewardrangemodule) или наследники |

<a id="tieredarenaeventreputationupdatecommand"></a>
### TieredArenaEventReputationUpdateCommand

| | |
|---|---|
| id | `-18962` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `uid` | int32 BE (4 байта) | int | rotl 3 |  |
| 2 | `reputation` | int32 BE (4 байта) | int | rotl 13 |  |

<a id="tieredarenaeventscheduleinfocommand"></a>
### TieredArenaEventScheduleInfoCommand

| | |
|---|---|
| id | `2201` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `timeToNextArenaOpen` | float64 BE (8 байт) | number |  |  |
| 2 | `timeToArenaClose` | float64 BE (8 байт) | number |  |  |

<a id="tieredarenaeventselfreputationupdatecommand"></a>
### TieredArenaEventSelfReputationUpdateCommand

| | |
|---|---|
| id | `-17771` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [TieredArenaEventInfoCommand](commands.md#tieredarenaeventinfocommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `reputation` | int32 BE (4 байта) | int | rotl 30 |  |
| 2 | `participationReputation` | int32 BE (4 байта) | int | rotl 18 |  |

<a id="tieredarenaeventtierupdatecommand"></a>
### TieredArenaEventTierUpdateCommand

| | |
|---|---|
| id | `13164` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [TieredArenaEventInfoCommand](commands.md#tieredarenaeventinfocommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `playerTier` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `PLAYERTIER_UNKNOWN` | int | `0` |
| `PLAYERTIER_LOW` | int | `1` |
| `PLAYERTIER_HIGH` | int | `2` |
| `PLAYERTIER__MAX` | int | `3` |

<a id="titlefrenzyinfocommand"></a>
### TitleFrenzyInfoCommand

| | |
|---|---|
| id | `8269` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `rankRewards` | массив модулей: длина u8, у каждого int16 id + поля | vector.<rankrewardrangemodule> |  | элементы — [RankRewardRangeModule](modules.md#rankrewardrangemodule) или наследники |
| 2 | `titleKey` | строка: u16 длина + UTF-8 | string |  |  |
| 3 | `timeToEventEnd` | float64 BE (8 байт) | number |  |  |
| 4 | `schedule` | модуль: int16 id + поля (0 — null) | titlefrenzyscheduleupdatecommand |  | [TitleFrenzyScheduleUpdateCommand](commands.md#titlefrenzyscheduleupdatecommand) |
| 5 | `npcIds` | массив: длина u8, элементы int32 BE (4 байта) | vector.<int> | rotl 25 |  |

<a id="titlefrenzyownerupdatecommand"></a>
### TitleFrenzyOwnerUpdateCommand

| | |
|---|---|
| id | `12298` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `username` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `mapId` | int32 BE (4 байта) | int | rotl 24 |  |
| 3 | `titleId` | int32 BE (4 байта) | int | rotl 19 |  |

<a id="titlefrenzyrankinginfocommand"></a>
### TitleFrenzyRankingInfoCommand

| | |
|---|---|
| id | `-10069` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `myRank` | модуль: int16 id + поля (0 — null) | titlefrenzyrankinginfomodule |  | [TitleFrenzyRankingInfoModule](modules.md#titlefrenzyrankinginfomodule) |
| 2 | `isActive` | bool (1 байт: 0/1) | boolean |  |  |
| 3 | `prevRank` | модуль: int16 id + поля (0 — null) | titlefrenzyrankinginfomodule |  | [TitleFrenzyRankingInfoModule](modules.md#titlefrenzyrankinginfomodule) |
| 4 | `nextRank` | модуль: int16 id + поля (0 — null) | titlefrenzyrankinginfomodule |  | [TitleFrenzyRankingInfoModule](modules.md#titlefrenzyrankinginfomodule) |
| 5 | `rankingInfoList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<titlefrenzyrankinginfomodule> |  | элементы — [TitleFrenzyRankingInfoModule](modules.md#titlefrenzyrankinginfomodule) или наследники |

<a id="titlefrenzyscheduleupdatecommand"></a>
### TitleFrenzyScheduleUpdateCommand

| | |
|---|---|
| id | `-21962` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [TitleFrenzyInfoCommand](commands.md#titlefrenzyinfocommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `timeToNextWindow` | float64 BE (8 байт) | number |  |  |
| 2 | `timeToWindowEnd` | float64 BE (8 байт) | number |  |  |

<a id="tradereplycommand"></a>
### TradeReplyCommand

| | |
|---|---|
| id | `130` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | `World`, `WorldSnapshot` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `priceInfos` | массив модулей: длина u8, у каждого int16 id + поля | vector.<orepricemodule> |  | элементы — [OrePriceModule](modules.md#orepricemodule) или наследники |

<a id="trainingarenaperformanceentrycommand"></a>
### TrainingArenaPerformanceEntryCommand

| | |
|---|---|
| id | `9529` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [TrainingArenaPerformanceInfoCommand](commands.md#trainingarenaperformanceinfocommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `seasonName` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `rank` | int32 BE (4 байта) | int | rotl 3 |  |

<a id="trainingarenaperformanceinfocommand"></a>
### TrainingArenaPerformanceInfoCommand

| | |
|---|---|
| id | `14371` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [TrainingGroundRegistrationStatusCommand](commands.md#traininggroundregistrationstatuscommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `performance` | массив модулей: длина u8, у каждого int16 id + поля | vector.<trainingarenaperformanceentrycommand> |  | элементы — [TrainingArenaPerformanceEntryCommand](commands.md#trainingarenaperformanceentrycommand) или наследники |

<a id="trainingarenarankinfocommand"></a>
### TrainingArenaRankInfoCommand

| | |
|---|---|
| id | `-31548` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| встречается внутри | [TrainingGroundRegistrationStatusCommand](commands.md#traininggroundregistrationstatuscommand) |
| в записях сессий | клиент→сервер 0, сервер→клиент 1 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `battles` | int32 BE (4 байта) | int | rotl 21 |  |
| 2 | `points` | float32 BE (4 байта) | number |  |  |
| 3 | `rank` | int32 BE (4 байта) | int | rotl 12 |  |
| 4 | `victories` | int32 BE (4 байта) | int | rotl 20 |  |

<a id="trainingarenaseasoninfocommand"></a>
### TrainingArenaSeasonInfoCommand

| | |
|---|---|
| id | `11588` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [TrainingGroundRegistrationStatusCommand](commands.md#traininggroundregistrationstatuscommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `seasonName` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `reward` | массив модулей: длина u8, у каждого int16 id + поля | vector.<trainingarenaseasonrewardentrycommand> |  | элементы — [TrainingArenaSeasonRewardEntryCommand](commands.md#trainingarenaseasonrewardentrycommand) или наследники |
| 3 | `seasonDuration` | float64 BE (8 байт) | number |  |  |

<a id="trainingarenaseasonrewardentrycommand"></a>
### TrainingArenaSeasonRewardEntryCommand

| | |
|---|---|
| id | `24975` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [TrainingArenaSeasonInfoCommand](commands.md#trainingarenaseasoninfocommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `items` | массив модулей: длина u8, у каждого int16 id + поля | vector.<rewardcontentmodule> |  | элементы — [RewardContentModule](modules.md#rewardcontentmodule) или наследники |
| 2 | `range` | строка: u16 длина + UTF-8 | string |  |  |

<a id="traininggroundconfirmationstatuscommand"></a>
### TrainingGroundConfirmationStatusCommand

| | |
|---|---|
| id | `-1761` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| родитель | [TrainingGroundStatusDataModule](modules.md#traininggroundstatusdatamodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [TrainingGroundStatusDataModule](modules.md#traininggroundstatusdatamodule) |
| 2 | `playerCombatStatusInfo` | модуль: int16 id + поля (0 — null) | traininggroundplayercombatstatusinfocommand |  | [TrainingGroundPlayerCombatStatusInfoCommand](commands.md#traininggroundplayercombatstatusinfocommand) |
| 3 | `timer` | int32 BE (4 байта) | int | rotl 1 |  |

<a id="traininggroundfightinfocommand"></a>
### TrainingGroundFightInfoCommand

| | |
|---|---|
| id | `2313` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [TrainingGroundFightStatusCommand](commands.md#traininggroundfightstatuscommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `opponentVictoryPoint` | int32 BE (4 байта) | int | rotl 25 |  |
| 2 | `opponentShield` | int32 BE (4 байта) | int | rotl 12 |  |
| 3 | `playerShield` | int32 BE (4 байта) | int | rotl 16 |  |
| 4 | `opponentShieldMax` | int32 BE (4 байта) | int | rotl 11 |  |
| 5 | `playerHitpoints` | int32 BE (4 байта) | int | rotl 13 |  |
| 6 | `opponentHitpointsMax` | int32 BE (4 байта) | int | rotl 13 |  |
| 7 | `playerShieldMax` | int32 BE (4 байта) | int | rotl 4 |  |
| 8 | `playerVictoryPoint` | int32 BE (4 байта) | int | rotl 23 |  |
| 9 | `playerHitpointsMax` | int32 BE (4 байта) | int | rotl 10 |  |
| 10 | `opponentHitpoints` | int32 BE (4 байта) | int | rotl 31 |  |

<a id="traininggroundfightstatuscommand"></a>
### TrainingGroundFightStatusCommand

| | |
|---|---|
| id | `-17486` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| родитель | [TrainingGroundStatusDataModule](modules.md#traininggroundstatusdatamodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [TrainingGroundStatusDataModule](modules.md#traininggroundstatusdatamodule) |
| 2 | `opponentInstanceId` | int32 BE (4 байта) | int | rotl 21 |  |
| 3 | `opponentUid` | int32 BE (4 байта) | int | rotl 30 |  |
| 4 | `opponentName` | строка: u16 длина + UTF-8 | string |  |  |
| 5 | `roundInfo` | модуль: int16 id + поля (0 — null) | traininggroundroundinfocommand |  | [TrainingGroundRoundInfoCommand](commands.md#traininggroundroundinfocommand) |
| 6 | `seasonName` | строка: u16 длина + UTF-8 | string |  |  |
| 7 | `fightInfo` | модуль: int16 id + поля (0 — null) | traininggroundfightinfocommand |  | [TrainingGroundFightInfoCommand](commands.md#traininggroundfightinfocommand) |

<a id="traininggroundlookingforopponentstatuscommand"></a>
### TrainingGroundLookingForOpponentStatusCommand

| | |
|---|---|
| id | `1163` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| родитель | [TrainingGroundStatusDataModule](modules.md#traininggroundstatusdatamodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [TrainingGroundStatusDataModule](modules.md#traininggroundstatusdatamodule) |

<a id="traininggroundplayercombatstatusinfocommand"></a>
### TrainingGroundPlayerCombatStatusInfoCommand

| | |
|---|---|
| id | `-12741` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [TrainingGroundConfirmationStatusCommand](commands.md#traininggroundconfirmationstatuscommand), [TrainingGroundPreparingForFightStatusCommand](commands.md#traininggroundpreparingforfightstatuscommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `inCombat` | bool (1 байт: 0/1) | boolean |  |  |

<a id="traininggroundpreparingforfightstatuscommand"></a>
### TrainingGroundPreparingForFightStatusCommand

| | |
|---|---|
| id | `31429` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| родитель | [TrainingGroundStatusDataModule](modules.md#traininggroundstatusdatamodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [TrainingGroundStatusDataModule](modules.md#traininggroundstatusdatamodule) |
| 2 | `timer` | int32 BE (4 байта) | int | rotl 5 |  |
| 3 | `opponentCombatStatusInfo` | модуль: int16 id + поля (0 — null) | traininggroundplayercombatstatusinfocommand |  | [TrainingGroundPlayerCombatStatusInfoCommand](commands.md#traininggroundplayercombatstatusinfocommand) |

<a id="traininggroundregistrationstatuscommand"></a>
### TrainingGroundRegistrationStatusCommand

| | |
|---|---|
| id | `7320` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| родитель | [TrainingGroundStatusDataModule](modules.md#traininggroundstatusdatamodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [TrainingGroundStatusDataModule](modules.md#traininggroundstatusdatamodule) |
| 2 | `rank` | модуль: int16 id + поля (0 — null) | trainingarenarankinfocommand |  | [TrainingArenaRankInfoCommand](commands.md#trainingarenarankinfocommand) |
| 3 | `season` | модуль: int16 id + поля (0 — null) | trainingarenaseasoninfocommand |  | [TrainingArenaSeasonInfoCommand](commands.md#trainingarenaseasoninfocommand) |
| 4 | `performance` | модуль: int16 id + поля (0 — null) | trainingarenaperformanceinfocommand |  | [TrainingArenaPerformanceInfoCommand](commands.md#trainingarenaperformanceinfocommand) |

<a id="traininggroundregistrationunavailablelowgearscorecommand"></a>
### TrainingGroundRegistrationUnavailableLowGearScoreCommand

| | |
|---|---|
| id | `20197` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| родитель | [TrainingGroundStatusDataModule](modules.md#traininggroundstatusdatamodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [TrainingGroundStatusDataModule](modules.md#traininggroundstatusdatamodule) |
| 2 | `gearScore` | float32 BE (4 байта) | number |  |  |

<a id="traininggroundregistrationunavailablestatuscommand"></a>
### TrainingGroundRegistrationUnavailableStatusCommand

| | |
|---|---|
| id | `18412` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| родитель | [TrainingGroundStatusDataModule](modules.md#traininggroundstatusdatamodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [TrainingGroundStatusDataModule](modules.md#traininggroundstatusdatamodule) |
| 2 | `type` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `REGISTRATIONUNAVAILABLETYPE_PVP_OR_GATE_MAP` | int | `0` |
| `REGISTRATIONUNAVAILABLETYPE_MAINTENANCE` | int | `1` |
| `REGISTRATIONUNAVAILABLETYPE_PREPARE_FOR_JACKPOT` | int | `2` |
| `REGISTRATIONUNAVAILABLETYPE__MAX` | int | `3` |

<a id="traininggroundremainingtimetotimeoutcommand"></a>
### TrainingGroundRemainingTimeToTimeoutCommand

| | |
|---|---|
| id | `-14898` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `remainingMillisecondsToTimeout` | int32 BE (4 байта) | int | rotl 27 |  |

<a id="traininggroundroundinfocommand"></a>
### TrainingGroundRoundInfoCommand

| | |
|---|---|
| id | `-18998` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [TrainingGroundFightStatusCommand](commands.md#traininggroundfightstatuscommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `statusType` | int16 BE (2 байта) | short |  |  |
| 2 | `roundIndex` | int32 BE (4 байта) | int | rotl 12 |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `TRAININGGROUNDRONDSTATUSTYPE_STARTED` | int | `0` |
| `TRAININGGROUNDRONDSTATUSTYPE_FINISHED` | int | `1` |
| `TRAININGGROUNDRONDSTATUSTYPE__MAX` | int | `2` |

<a id="traininggroundstatuscommand"></a>
### TrainingGroundStatusCommand

| | |
|---|---|
| id | `2911` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 36 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `statusType` | int16 BE (2 байта) | short |  |  |
| 2 | `statusData` | модуль: int16 id + поля (0 — null) | traininggroundstatusdatamodule |  | [TrainingGroundStatusDataModule](modules.md#traininggroundstatusdatamodule) |

Константы:

| имя | тип | значение |
|---|---|---|
| `TRAININGGROUNDSTATUSTYPE_REGISTRATION` | int | `0` |
| `TRAININGGROUNDSTATUSTYPE_REGISTRATION_UNAVAILABLE` | int | `1` |
| `TRAININGGROUNDSTATUSTYPE_LOOKING_FOR_OPPONENT` | int | `2` |
| `TRAININGGROUNDSTATUSTYPE_CONFIRMATION` | int | `3` |
| `TRAININGGROUNDSTATUSTYPE_PREPARING_FOR_FIGHT` | int | `4` |
| `TRAININGGROUNDSTATUSTYPE_FIGHT` | int | `5` |
| `TRAININGGROUNDSTATUSTYPE_SUMMING_UP` | int | `6` |
| `TRAININGGROUNDSTATUSTYPE_REGISTRATION_UNAVAILABLE_LOW_GEAR_SCORE` | int | `7` |
| `TRAININGGROUNDSTATUSTYPE__MAX` | int | `8` |

<a id="traininggroundsummingupstatuscommand"></a>
### TrainingGroundSummingUpStatusCommand

| | |
|---|---|
| id | `-13820` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| родитель | [TrainingGroundStatusDataModule](modules.md#traininggroundstatusdatamodule) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [TrainingGroundStatusDataModule](modules.md#traininggroundstatusdatamodule) |
| 2 | `reward` | массив модулей: длина u8, у каждого int16 id + поля | vector.<rewardmodule> |  | элементы — [RewardModule](modules.md#rewardmodule) или наследники |
| 3 | `opponentWonRounds` | int32 BE (4 байта) | int | rotl 12 |  |
| 4 | `playerScore` | float32 BE (4 байта) | number |  |  |
| 5 | `opponentName` | строка: u16 длина + UTF-8 | string |  |  |
| 6 | `matchResultType` | int16 BE (2 байта) | short |  |  |
| 7 | `playerWonRounds` | int32 BE (4 байта) | int | rotl 24 |  |
| 8 | `opponentScore` | float32 BE (4 байта) | number |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `PLAYERMATCHRESULTTYPE_WINNER` | int | `0` |
| `PLAYERMATCHRESULTTYPE_LOSER` | int | `1` |
| `PLAYERMATCHRESULTTYPE_DRAW` | int | `2` |
| `PLAYERMATCHRESULTTYPE__MAX` | int | `3` |

<a id="trinitytrialsdroplevelcommand"></a>
### TrinityTrialsDropLevelCommand

| | |
|---|---|
| id | `21304` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | `Actions`, `TrinityModule`, `World`, `WorldSnapshot` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `buildSeconds` | int32 BE (4 байта) | int | rotl 15 |  |
| 2 | `building` | bool (1 байт: 0/1) | boolean |  |  |
| 3 | `totalBuildSeconds` | int32 BE (4 байта) | int | rotl 11 |  |
| 4 | `costLootId` | строка: u16 длина + UTF-8 | string |  |  |
| 5 | `lootAmount` | int32 BE (4 байта) | int | rotl 13 |  |
| 6 | `skipConsume` | int32 BE (4 байта) | int | rotl 6 |  |
| 7 | `costLootAmount` | int32 BE (4 байта) | int | rotl 5 |  |
| 8 | `currentLevelQualityRandomList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<tupletwomodule> |  | элементы — [TupleTwoModule](modules.md#tupletwomodule) или наследники |
| 9 | `currentLevel` | int32 BE (4 байта) | byte | rotl 15 |  |
| 10 | `nextLevel` | int32 BE (4 байта) | int | rotl 27 |  |
| 11 | `max` | bool (1 байт: 0/1) | boolean |  |  |
| 12 | `nextLevelQualityRandomList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<tupletwomodule> |  | элементы — [TupleTwoModule](modules.md#tupletwomodule) или наследники |

<a id="trinitytrialsdropleveloptionalcommand"></a>
### TrinityTrialsDropLevelOptionalCommand

| | |
|---|---|
| id | `16949` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | `World` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `success` | bool (1 байт: 0/1) | boolean |  |  |
| 2 | `stack` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |

<a id="trinitytrialsgatewindowcommand"></a>
### TrinityTrialsGateWindowCommand

| | |
|---|---|
| id | `-25136` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 1 |
| в коде бота | `World`, `WorldSnapshot` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `lootId` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `curLootAmount` | int32 BE (4 байта) | int | rotl 16 |  |
| 3 | `openAttributes` | массив модулей: длина u8, у каждого int16 id + поля | vector.<tupletwomodule> |  | элементы — [TupleTwoModule](modules.md#tupletwomodule) или наследники |
| 4 | `attributeType` | int32 BE (4 байта) | int | rotl 16 |  |
| 5 | `isFree` | bool (1 байт: 0/1) | boolean |  |  |
| 6 | `openDifficulty` | int32 BE (4 байта) | int | rotl 13 |  |

<a id="trinitytrialspasscommand"></a>
### TrinityTrialsPassCommand

| | |
|---|---|
| id | `-21602` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| родитель | [PassEventCommand](commands.md#passeventcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [PassEventCommand](commands.md#passeventcommand) |

<a id="trinitytrialsrewarddescriptioncommand"></a>
### TrinityTrialsRewardDescriptionCommand

| | |
|---|---|
| id | `2275` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `rewardDescriptionList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<tuplethreemodule> |  | элементы — [TupleThreeModule](modules.md#tuplethreemodule) или наследники |

<a id="uiarrowcommand"></a>
### UIArrowCommand

| | |
|---|---|
| id | `120` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `x` | int32 BE (4 байта) | int | rotl 16 |  |
| 2 | `y` | int32 BE (4 байта) | int | rotl 30 |  |
| 3 | `show` | bool (1 байт: 0/1) | boolean |  |  |

<a id="uibuttonactioncommand"></a>
### UIButtonActionCommand

| | |
|---|---|
| id | `126` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `buttonActions` | массив модулей: длина u8, у каждого int16 id + поля | vector.<uibuttonactionmodule> |  | элементы — [UIButtonActionModule](modules.md#uibuttonactionmodule) или наследники |

<a id="uicamlocktocoordinatescommand"></a>
### UICamLockToCoordinatesCommand

| | |
|---|---|
| id | `114` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `x` | int32 BE (4 байта) | int | rotl 20 |  |
| 2 | `y` | int32 BE (4 байта) | int | rotl 30 |  |
| 3 | `duration` | float32 BE (4 байта) | number |  |  |

<a id="uicamlocktoherocommand"></a>
### UICamLockToHeroCommand

| | |
|---|---|
| id | `112` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело пустое: на проводе только `id:int16`.

<a id="uicamlocktoshipcommand"></a>
### UICamLockToShipCommand

| | |
|---|---|
| id | `113` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `userId` | int32 BE (4 байта) | int | rotl 17 |  |
| 2 | `zoomFactor` | float32 BE (4 байта) | number |  |  |
| 3 | `duration` | float32 BE (4 байта) | number |  |  |

<a id="uifeaturebarcommand"></a>
### UIFeatureBarCommand

| | |
|---|---|
| id | `-25400` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [UILayoutCommand](commands.md#uilayoutcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `featureBarOrder` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `featureBarPosition` | строка: u16 длина + UTF-8 | string |  |  |
| 3 | `featureBarItems` | массив модулей: длина u8, у каждого int16 id + поля | vector.<itemcommand> |  | элементы — [ItemCommand](commands.md#itemcommand) или наследники |
| 4 | `featureBarType` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `FEATUREBARTYPE_NOT_ASSIGNED` | int | `0` |
| `FEATUREBARTYPE_GAME_FEATURE_BAR` | int | `1` |
| `FEATUREBARTYPE_GENERIC_FEATURE_BAR` | int | `2` |
| `FEATUREBARTYPE_GAME_NEW_FEATURE_BAR` | int | `3` |
| `FEATUREBARTYPE__MAX` | int | `4` |

<a id="uiitemaddhighlightcommand"></a>
### UIItemAddHighlightCommand

| | |
|---|---|
| id | `-2765` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 277 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `itemSource` | модуль: int16 id + поля (0 — null) | uiitemsourcemodule |  | [UiItemSourceModule](modules.md#uiitemsourcemodule) |
| 2 | `itemId` | строка: u16 длина + UTF-8 | string |  |  |
| 3 | `highlightType` | модуль: int16 id + поля (0 — null) | highlighttypemodule |  | [HighlightTypeModule](modules.md#highlighttypemodule) |
| 4 | `soundModule` | модуль: int16 id + поля (0 — null) | soundtriggermodule |  | [SoundTriggerModule](modules.md#soundtriggermodule) |

<a id="uiitemremovehighlightcommand"></a>
### UIItemRemoveHighlightCommand

| | |
|---|---|
| id | `-13652` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 277 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `itemId` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `highlightType` | модуль: int16 id + поля (0 — null) | highlighttypemodule |  | [HighlightTypeModule](modules.md#highlighttypemodule) |
| 3 | `itemSource` | модуль: int16 id + поля (0 — null) | uiitemsourcemodule |  | [UiItemSourceModule](modules.md#uiitemsourcemodule) |

<a id="uilayeradvertisementcommand"></a>
### UILayerAdvertisementCommand

| | |
|---|---|
| id | `127` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `alignment` | модуль: int16 id + поля (0 — null) | alignmentmodule |  | [AlignmentModule](modules.md#alignmentmodule) |
| 2 | `closeable` | bool (1 байт: 0/1) | boolean |  |  |
| 3 | `moveable` | bool (1 байт: 0/1) | boolean |  |  |
| 4 | `advertisementKey` | строка: u16 длина + UTF-8 | string |  |  |

<a id="uilayoutcommand"></a>
### UILayoutCommand

| | |
|---|---|
| id | `-21073` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 40 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `featureBars` | массив модулей: длина u8, у каждого int16 id + поля | vector.<uifeaturebarcommand> |  | элементы — [UIFeatureBarCommand](commands.md#uifeaturebarcommand) или наследники |

<a id="uiminimapmarkercommand"></a>
### UIMinimapMarkerCommand

| | |
|---|---|
| id | `116` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `id` | int32 BE (4 байта) | int | rotl 14 |  |
| 2 | `x` | int32 BE (4 байта) | int | rotl 16 |  |
| 3 | `y` | int32 BE (4 байта) | int | rotl 6 |  |
| 4 | `maxPing` | int32 BE (4 байта) | int | rotl 30 |  |
| 5 | `playSound` | bool (1 байт: 0/1) | boolean |  |  |

<a id="uiminimapnoisecommand"></a>
### UIMinimapNoiseCommand

| | |
|---|---|
| id | `115` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `duration` | int32 BE (4 байта) | int | rotl 8 |  |

<a id="uiwindowactioncommand"></a>
### UIWindowActionCommand

| | |
|---|---|
| id | `122` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `windowActions` | массив модулей: длина u8, у каждого int16 id + поля | vector.<uiwindowactionmodule> |  | элементы — [UIWindowActionModule](modules.md#uiwindowactionmodule) или наследники |

<a id="uiwindowblockmodecommand"></a>
### UIWindowBlockModeCommand

| | |
|---|---|
| id | `240` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `windowId` | модуль: int16 id + поля (0 — null) | windowidmodule |  | [WindowIDModule](modules.md#windowidmodule) |
| 2 | `blockWindow` | bool (1 байт: 0/1) | boolean |  |  |

<a id="uiwindowcreatecommand"></a>
### UIWindowCreateCommand

| | |
|---|---|
| id | `117` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `alignement` | модуль: int16 id + поля (0 — null) | alignmentmodule |  | [AlignmentModule](modules.md#alignmentmodule) |
| 2 | `windowId` | int32 BE (4 байта) | int | rotl 28 |  |
| 3 | `videoId` | int32 BE (4 байта) | int | rotl 19 |  |
| 4 | `showButtons` | bool (1 байт: 0/1) | boolean |  |  |
| 5 | `textKeys` | массив: длина u8, элементы строка: u16 длина + UTF-8 | vector.<string> |  |  |

<a id="uiwindowdestroycommand"></a>
### UIWindowDestroyCommand

| | |
|---|---|
| id | `118` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `windowId` | int32 BE (4 байта) | int | rotl 20 |  |

<a id="uiwindowsettingscommand"></a>
### UIWindowSettingsCommand

| | |
|---|---|
| id | `340` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `windowSettings` | массив модулей: длина u8, у каждого int16 id + поля | vector.<uiwindowsettingmodule> |  | элементы — [UIWindowSettingModule](modules.md#uiwindowsettingmodule) или наследники |

<a id="unstablemodulerecycleresultcommand"></a>
### UnstableModuleRecycleResultCommand

| | |
|---|---|
| id | `-31253` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `itemId` | int32 BE (4 байта) | int | rotl 16 |  |
| 2 | `shardCommand` | модуль: int16 id + поля (0 — null) | unstablemodulesshardcommand |  | [UnstableModulesShardCommand](commands.md#unstablemodulesshardcommand) |

<a id="unstablemodulerestabilizeresultcommand"></a>
### UnstableModuleRestabilizeResultCommand

| | |
|---|---|
| id | `-9193` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `success` | bool (1 байт: 0/1) | boolean |  |  |
| 2 | `oldModule` | модуль: int16 id + поля (0 — null) | unstablemodulemodule |  | [UnstableModuleModule](modules.md#unstablemodulemodule) |
| 3 | `newModule` | модуль: int16 id + поля (0 — null) | unstablemodulemodule |  | [UnstableModuleModule](modules.md#unstablemodulemodule) |
| 4 | `itemId` | float64 BE (8 байт) | number |  |  |

<a id="unstablemoduleslistcommand"></a>
### UnstableModulesListCommand

| | |
|---|---|
| id | `20940` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 918 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `isDiscountRunning` | bool (1 байт: 0/1) | boolean |  |  |
| 2 | `allModules` | массив модулей: длина int16, у каждого int16 id + поля | vector.<unstablemodulemodule> |  | элементы — [UnstableModuleModule](modules.md#unstablemodulemodule) или наследники |
| 3 | `resetUI` | bool (1 байт: 0/1) | boolean |  |  |
| 4 | `shardCommand` | модуль: int16 id + поля (0 — null) | unstablemodulesshardcommand |  | [UnstableModulesShardCommand](commands.md#unstablemodulesshardcommand) |

<a id="unstablemodulesshardcommand"></a>
### UnstableModulesShardCommand

| | |
|---|---|
| id | `-15534` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| встречается внутри | [UnstableModuleRecycleResultCommand](commands.md#unstablemodulerecycleresultcommand), [UnstableModulesListCommand](commands.md#unstablemoduleslistcommand) |
| в записях сессий | клиент→сервер 0, сервер→клиент 920 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `shardsLeft` | int32 BE (4 байта) | int | rotl 18 |  |
| 2 | `chipLeft` | int32 BE (4 байта) | int | rotl 26 |  |

<a id="updatecargospacecommand"></a>
### UpdateCargoSpaceCommand

| | |
|---|---|
| id | `6966` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `cargoSpaceMax` | int32 BE (4 байта) | int | rotl 10 |  |

<a id="updateeventsummaryscorecommand"></a>
### UpdateEventSummaryScoreCommand

| | |
|---|---|
| id | `-26587` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `scoreCommandList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<eventsummaryscorecommand> |  | элементы — [EventSummaryScoreCommand](commands.md#eventsummaryscorecommand) или наследники |
| 2 | `eventEnd` | bool (1 байт: 0/1) | boolean |  |  |
| 3 | `eventType` | строка: u16 длина + UTF-8 | string |  |  |

<a id="updatenamfiagcommand"></a>
### UpdateNamFIagCommand

| | |
|---|---|
| id | `25503` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `success` | bool (1 байт: 0/1) | boolean |  |  |
| 2 | `open` | bool (1 байт: 0/1) | boolean |  |  |

<a id="updatespacesearchkeycommand"></a>
### UpdateSpaceSearchKeyCommand

| | |
|---|---|
| id | `-23600` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 1361 |
| в коде бота | `MirrorCapture` |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `quantity` | float64 BE (8 байт) | number |  |  |

<a id="uplevelskilltreecommand"></a>
### UpLevelSkillTreeCommand

| | |
|---|---|
| id | `2413` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `researchPoints` | int32 BE (4 байта) | int | rotl 20 |  |
| 2 | `success` | bool (1 байт: 0/1) | boolean |  |  |
| 3 | `curLevel` | int32 BE (4 байта) | int | rotl 22 |  |
| 4 | `stack` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |
| 5 | `id` | строка: u16 длина + UTF-8 | string |  |  |

<a id="uridiumbankclaimcommand"></a>
### UridiumBankClaimCommand

| | |
|---|---|
| id | `2748` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `paymentLink` | строка: u16 длина + UTF-8 | string |  |  |

<a id="uridiumbankinfocommand"></a>
### UridiumBankInfoCommand

| | |
|---|---|
| id | `-16089` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 37 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `imgKey` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `textKey` | строка: u16 длина + UTF-8 | string |  |  |
| 3 | `secondsLeft` | int32 BE (4 байта) | int | rotl 19 |  |
| 4 | `maxValue` | int32 BE (4 байта) | int | rotl 9 |  |
| 5 | `currentValue` | int32 BE (4 байта) | int | rotl 30 |  |
| 6 | `price` | строка: u16 длина + UTF-8 | string |  |  |

<a id="usermessageauctioninfocommand"></a>
### UserMessageAuctionInfoCommand

| | |
|---|---|
| id | `-28388` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| родитель | [AbsUserMessageInfoCommand](commands.md#absusermessageinfocommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [AbsUserMessageInfoCommand](commands.md#absusermessageinfocommand) |
| 2 | `lootId` | строка: u16 длина + UTF-8 | string |  |  |
| 3 | `amount` | int32 BE (4 байта) | int | rotl 16 |  |
| 4 | `msgType` | int32 BE (4 байта) | int | rotl 27 |  |
| 5 | `auctionType` | строка: u16 длина + UTF-8 | string |  |  |
| 6 | `auctionId` | int32 BE (4 байта) | int | rotl 1 |  |

<a id="usermessageclaninfocommand"></a>
### UserMessageClanInfoCommand

| | |
|---|---|
| id | `-22978` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| родитель | [AbsUserMessageInfoCommand](commands.md#absusermessageinfocommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [AbsUserMessageInfoCommand](commands.md#absusermessageinfocommand) |
| 2 | `senderName` | строка: u16 длина + UTF-8 | string |  |  |
| 3 | `parentMessage` | модуль: int16 id + поля (0 — null) | usermessageparentinfocommand |  | [UserMessageParentInfoCommand](commands.md#usermessageparentinfocommand) |
| 4 | `clanTag` | строка: u16 длина + UTF-8 | string |  |  |

<a id="usermessagedeletecommand"></a>
### UserMessageDeleteCommand

| | |
|---|---|
| id | `-26254` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `inbox` | bool (1 байт: 0/1) | boolean |  |  |
| 2 | `textCommand` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |
| 3 | `count` | int32 BE (4 байта) | int | rotl 30 |  |
| 4 | `unreadCount` | int32 BE (4 байта) | int | rotl 28 |  |
| 5 | `success` | bool (1 байт: 0/1) | boolean |  |  |
| 6 | `titleCommand` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |
| 7 | `messageInfoCommands` | массив модулей: длина u8, у каждого int16 id + поля | vector.<absusermessageinfocommand> |  | элементы — [AbsUserMessageInfoCommand](commands.md#absusermessageinfocommand) или наследники |
| 8 | `deleteIds` | массив: длина u8, элементы float64 BE (8 байт) | vector.<number> |  |  |

<a id="usermessagegettargetcommand"></a>
### UserMessageGetTargetCommand

| | |
|---|---|
| id | `31296` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `commandList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<usermessagetargetinfocommand> |  | элементы — [UserMessageTargetInfoCommand](commands.md#usermessagetargetinfocommand) или наследники |

<a id="usermessageinboxlistcommand"></a>
### UserMessageInboxListCommand

| | |
|---|---|
| id | `28038` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `startIndex` | int32 BE (4 байта) | int | rotl 9 |  |
| 2 | `userMessageInfoCommandList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<absusermessageinfocommand> |  | элементы — [AbsUserMessageInfoCommand](commands.md#absusermessageinfocommand) или наследники |

<a id="usermessageinfocommand"></a>
### UserMessageInfoCommand

| | |
|---|---|
| id | `28909` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| родитель | [AbsUserMessageInfoCommand](commands.md#absusermessageinfocommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [AbsUserMessageInfoCommand](commands.md#absusermessageinfocommand) |
| 2 | `parentMessage` | модуль: int16 id + поля (0 — null) | usermessageparentinfocommand |  | [UserMessageParentInfoCommand](commands.md#usermessageparentinfocommand) |
| 3 | `bodyInc` | строка: u16 длина + UTF-8 | string |  |  |
| 4 | `recipients` | массив: длина u8, элементы строка: u16 длина + UTF-8 | vector.<string> |  |  |
| 5 | `recipientIds` | массив: длина u8, элементы int32 BE (4 байта) | vector.<int> | rotl 3 |  |
| 6 | `subjectInc` | строка: u16 длина + UTF-8 | string |  |  |
| 7 | `senderName` | строка: u16 длина + UTF-8 | string |  |  |
| 8 | `title` | строка: u16 длина + UTF-8 | string |  |  |
| 9 | `bodyParams` | строка: u16 длина + UTF-8 | string |  |  |
| 10 | `versionType` | int32 BE (4 байта) | int | rotl 9 |  |
| 11 | `subjectParams` | строка: u16 длина + UTF-8 | string |  |  |
| 12 | `senderAvatar` | строка: u16 длина + UTF-8 | string |  |  |

<a id="usermessageinfoinfocommand"></a>
### UserMessageInfoInfoCommand

| | |
|---|---|
| id | `22110` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| родитель | [AbsUserMessageInfoCommand](commands.md#absusermessageinfocommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [AbsUserMessageInfoCommand](commands.md#absusermessageinfocommand) |

<a id="usermessageinitcommand"></a>
### UserMessageInitCommand

| | |
|---|---|
| id | `-12003` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `inboxCount` | int32 BE (4 байта) | int | rotl 24 |  |
| 2 | `unreadCount` | int32 BE (4 байта) | int | rotl 15 |  |
| 3 | `noteLimit` | int32 BE (4 байта) | int | rotl 25 |  |
| 4 | `outboxCount` | int32 BE (4 байта) | int | rotl 1 |  |

<a id="usermessagelootcommand"></a>
### UserMessageLootCommand

| | |
|---|---|
| id | `-15357` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `ids` | массив: длина u8, элементы float64 BE (8 байт) | vector.<number> |  |  |

<a id="usermessagenewcommand"></a>
### UserMessageNewCommand

| | |
|---|---|
| id | `6630` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 32 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `unreadCount` | int32 BE (4 байта) | int | rotl 25 |  |
| 2 | `userMessageInfoCommand` | модуль: int16 id + поля (0 — null) | absusermessageinfocommand |  | [AbsUserMessageInfoCommand](commands.md#absusermessageinfocommand) |

<a id="usermessagenoteaddcommand"></a>
### UserMessageNoteAddCommand

| | |
|---|---|
| id | `15416` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `commandList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<usermessagenoteinfocommand> |  | элементы — [UserMessageNoteInfoCommand](commands.md#usermessagenoteinfocommand) или наследники |
| 2 | `titleCommand` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |
| 3 | `textCommand` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |
| 4 | `success` | bool (1 байт: 0/1) | boolean |  |  |

<a id="usermessagenotedeletecommand"></a>
### UserMessageNoteDeleteCommand

| | |
|---|---|
| id | `7594` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `noteId` | int32 BE (4 байта) | int | rotl 23 |  |
| 2 | `textCommand` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |
| 3 | `commandList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<usermessagenoteinfocommand> |  | элементы — [UserMessageNoteInfoCommand](commands.md#usermessagenoteinfocommand) или наследники |
| 4 | `titleCommand` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |
| 5 | `success` | bool (1 байт: 0/1) | boolean |  |  |

<a id="usermessagenoteinfocommand"></a>
### UserMessageNoteInfoCommand

| | |
|---|---|
| id | `-7672` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [UserMessageNoteAddCommand](commands.md#usermessagenoteaddcommand), [UserMessageNoteDeleteCommand](commands.md#usermessagenotedeletecommand), [UserMessageNoteListCommand](commands.md#usermessagenotelistcommand), [UserMessageNoteUpdateCommand](commands.md#usermessagenoteupdatecommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `subject` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `insertDate` | строка: u16 длина + UTF-8 | string |  |  |
| 3 | `noteId` | int32 BE (4 байта) | int | rotl 10 |  |
| 4 | `body` | строка: u16 длина + UTF-8 | string |  |  |

<a id="usermessagenotelistcommand"></a>
### UserMessageNoteListCommand

| | |
|---|---|
| id | `10123` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `noteInfoCommandList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<usermessagenoteinfocommand> |  | элементы — [UserMessageNoteInfoCommand](commands.md#usermessagenoteinfocommand) или наследники |

<a id="usermessagenoteupdatecommand"></a>
### UserMessageNoteUpdateCommand

| | |
|---|---|
| id | `12427` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `noteInfoCommandList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<usermessagenoteinfocommand> |  | элементы — [UserMessageNoteInfoCommand](commands.md#usermessagenoteinfocommand) или наследники |
| 2 | `textCommand` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |
| 3 | `success` | bool (1 байт: 0/1) | boolean |  |  |
| 4 | `titleCommand` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |

<a id="usermessageoutboxlistcommand"></a>
### UserMessageOutboxListCommand

| | |
|---|---|
| id | `-21676` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `userMessageInfoCommandList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<absusermessageinfocommand> |  | элементы — [AbsUserMessageInfoCommand](commands.md#absusermessageinfocommand) или наследники |
| 2 | `startIndex` | int32 BE (4 байта) | int | rotl 1 |  |

<a id="usermessageparentinfocommand"></a>
### UserMessageParentInfoCommand

| | |
|---|---|
| id | `-30420` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [UserMessageClanInfoCommand](commands.md#usermessageclaninfocommand), [UserMessageInfoCommand](commands.md#usermessageinfocommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `bodyParams` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `subjectParams` | строка: u16 длина + UTF-8 | string |  |  |
| 3 | `senderId` | int32 BE (4 байта) | int | rotl 12 |  |
| 4 | `senderName` | строка: u16 длина + UTF-8 | string |  |  |
| 5 | `bodyInc` | строка: u16 длина + UTF-8 | string |  |  |
| 6 | `versionType` | int32 BE (4 байта) | int | rotl 26 |  |
| 7 | `body` | строка: u16 длина + UTF-8 | string |  |  |
| 8 | `subject` | строка: u16 длина + UTF-8 | string |  |  |
| 9 | `subjectInc` | строка: u16 длина + UTF-8 | string |  |  |

<a id="usermessagesendcommand"></a>
### UserMessageSendCommand

| | |
|---|---|
| id | `-23077` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `titleCommand` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |
| 2 | `textCommand` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |
| 3 | `messageInfoCommand` | модуль: int16 id + поля (0 — null) | absusermessageinfocommand |  | [AbsUserMessageInfoCommand](commands.md#absusermessageinfocommand) |
| 4 | `success` | bool (1 байт: 0/1) | boolean |  |  |
| 5 | `captchaStatus` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `CAPTCHASTATUS_NONE` | int | `0` |
| `CAPTCHASTATUS_REQUIRED` | int | `1` |
| `CAPTCHASTATUS_INVALID_OR_EXPIRED` | int | `2` |
| `CAPTCHASTATUS_UNAVAILABLE` | int | `3` |
| `CAPTCHASTATUS__MAX` | int | `4` |

<a id="usermessagesysteminfocommand"></a>
### UserMessageSystemInfoCommand

| | |
|---|---|
| id | `-24331` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| родитель | [AbsUserMessageInfoCommand](commands.md#absusermessageinfocommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [AbsUserMessageInfoCommand](commands.md#absusermessageinfocommand) |
| 2 | `strs` | массив: длина u8, элементы строка: u16 длина + UTF-8 | vector.<string> |  |  |

<a id="usermessagetargetinfocommand"></a>
### UserMessageTargetInfoCommand

| | |
|---|---|
| id | `1807` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [UserMessageGetTargetCommand](commands.md#usermessagegettargetcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `id` | int32 BE (4 байта) | int | rotl 25 |  |
| 2 | `used` | bool (1 байт: 0/1) | boolean |  |  |
| 3 | `message` | строка: u16 длина + UTF-8 | string |  |  |

<a id="usermessageupdatestatuscommand"></a>
### UserMessageUpdateStatusCommand

| | |
|---|---|
| id | `-25382` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `textCommand` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |
| 2 | `status` | int32 BE (4 байта) | int | rotl 22 |  |
| 3 | `titleCommand` | модуль: int16 id + поля (0 — null) | basestackcommand |  | [BaseStackCommand](commands.md#basestackcommand) |
| 4 | `inbox` | bool (1 байт: 0/1) | boolean |  |  |
| 5 | `count` | int32 BE (4 байта) | int | rotl 4 |  |
| 6 | `unreadCount` | int32 BE (4 байта) | int | rotl 24 |  |
| 7 | `success` | bool (1 байт: 0/1) | boolean |  |  |
| 8 | `ids` | массив: длина u8, элементы float64 BE (8 байт) | vector.<number> |  |  |

<a id="usersettingscommand"></a>
### UserSettingsCommand

| | |
|---|---|
| id | `-18328` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 40 |
| в коде бота | `GameConnection`, `StartupSequence`, `World` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `audioSettingsModule` | модуль: int16 id + поля (0 — null) | audiosettingsmodule |  | [AudioSettingsModule](modules.md#audiosettingsmodule) |
| 2 | `gameplaySettingsModule` | модуль: int16 id + поля (0 — null) | gameplaysettingsmodule |  | [GameplaySettingsModule](modules.md#gameplaysettingsmodule) |
| 3 | `qualitySettingsModule` | модуль: int16 id + поля (0 — null) | qualitysettingsmodule |  | [QualitySettingsModule](modules.md#qualitysettingsmodule) |
| 4 | `windowSettingsModule` | модуль: int16 id + поля (0 — null) | windowsettingsmodule |  | [WindowSettingsModule](modules.md#windowsettingsmodule) |
| 5 | `displaySettingsModule` | модуль: int16 id + поля (0 — null) | displaysettingsmodule |  | [DisplaySettingsModule](modules.md#displaysettingsmodule) |
| 6 | `questSettingsModule` | модуль: int16 id + поля (0 — null) | questsettingsmodule |  | [QuestSettingsModule](modules.md#questsettingsmodule) |

<a id="versioncommand"></a>
### VersionCommand

| | |
|---|---|
| id | `667` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 33 |
| в коде бота | `GameConnection`, `GameRelay`, `MirrorCapture`, `ProtocolOutdatedException` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `version` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `equal` | bool (1 байт: 0/1) | boolean |  |  |

<a id="videowindowcreatecommand"></a>
### VideoWindowCreateCommand

| | |
|---|---|
| id | `2270` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `windowID` | int32 BE (4 байта) | int | rotl 20 |  |
| 2 | `windowAlign` | строка: u16 длина + UTF-8 | string |  |  |
| 3 | `showButtons` | bool (1 байт: 0/1) | boolean |  |  |
| 4 | `languageKeys` | массив: длина u8, элементы строка: u16 длина + UTF-8 | vector.<string> |  |  |
| 5 | `videoID` | int32 BE (4 байта) | int | rotl 31 |  |
| 6 | `videoType` | int16 BE (2 байта) | short |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `VIDEOTYPES_HELPMOVIE` | int | `0` |
| `VIDEOTYPES_COMMANDER` | int | `1` |
| `VIDEOTYPES__MAX` | int | `2` |

<a id="videowindownextpagecommand"></a>
### VideoWindowNextPageCommand

| | |
|---|---|
| id | `2271` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `windowID` | int32 BE (4 байта) | int | rotl 11 |  |

<a id="videowindowremovecommand"></a>
### VideoWindowRemoveCommand

| | |
|---|---|
| id | `2272` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `windowID` | int32 BE (4 байта) | int | rotl 26 |  |

<a id="vipmerchantexchangebuycommand"></a>
### VIPMerchantExchangeBuyCommand

| | |
|---|---|
| id | `-27131` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `paymentLink` | строка: u16 длина + UTF-8 | string |  |  |

<a id="vipmerchantexchangeinfocommand"></a>
### VIPMerchantExchangeInfoCommand

| | |
|---|---|
| id | `-5345` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 16 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `timeToEventEnd` | float64 BE (8 байт) | number |  |  |
| 2 | `exchangeList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<vipmerchantexchangemodule> |  | элементы — [VIPMerchantExchangeModule](modules.md#vipmerchantexchangemodule) или наследники |
| 3 | `packageList` | массив: длина u8, элементы строка: u16 длина + UTF-8 | vector.<string> |  |  |
| 4 | `packagesBought` | int16 BE (2 байта) | short | rotl 13 |  |

<a id="vipmerchantexchangeinsufficientresourcescommand"></a>
### VIPMerchantExchangeInsufficientResourcesCommand

| | |
|---|---|
| id | `23551` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело пустое: на проводе только `id:int16`.

<a id="vipmerchantexchangepackageupdatecommand"></a>
### VIPMerchantExchangePackageUpdateCommand

| | |
|---|---|
| id | `-4443` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `packagesBought` | int16 BE (2 байта) | short | rotl 13 |  |

<a id="visualmodifiercommand"></a>
### VisualModifierCommand

| | |
|---|---|
| id | `280` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| встречается внутри | [AssetCreateCommand](commands.md#assetcreatecommand), [POIVisualModifierCommand](commands.md#poivisualmodifiercommand), [ShipCreateCommand](commands.md#shipcreatecommand), [ShipInitializationCommand](commands.md#shipinitializationcommand) |
| в записях сессий | клиент→сервер 0, сервер→клиент 330 |
| в коде бота | `MirrorCapture`, `PetCare`, `World`, `WorldSnapshot` (разбирает) |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `userId` | int32 BE (4 байта) | int | rotl 12 |  |
| 2 | `modifier` | int16 BE (2 байта) | short |  |  |
| 3 | `attribute` | int32 BE (4 байта) | int | rotl 25 |  |
| 4 | `additionalAttribute` | строка: u16 длина + UTF-8 | string |  |  |
| 5 | `count` | int32 BE (4 байта) | int | rotl 14 |  |
| 6 | `activated` | bool (1 байт: 0/1) | boolean |  |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `VISUALMODIFIER_SPEED_BOOST` | int | `0` |
| `VISUALMODIFIER_RAPID_FIRE` | int | `1` |
| `VISUALMODIFIER_HOLOGRAM` | int | `2` |
| `VISUALMODIFIER_SCRAMBLE` | int | `3` |
| `VISUALMODIFIER_PHASE_OUT` | int | `4` |
| `VISUALMODIFIER_MIMESIS_HAS_SET` | int | `5` |
| `VISUALMODIFIER_TRAVEL_MODE` | int | `6` |
| `VISUALMODIFIER_HEALING_POD` | int | `7` |
| `VISUALMODIFIER_FORTIFY` | int | `8` |
| `VISUALMODIFIER_PROTECT_OWNER` | int | `9` |
| `VISUALMODIFIER_PROTECT_TARGET` | int | `10` |
| `VISUALMODIFIER_DRAW_FIRE_OWNER` | int | `11` |
| `VISUALMODIFIER_DRAW_FIRE_TARGET` | int | `12` |
| `VISUALMODIFIER_ULTIMATE_EMP_TARGET` | int | `13` |
| `VISUALMODIFIER_INACTIVE` | int | `14` |
| `VISUALMODIFIER_FORTRESS` | int | `15` |
| `VISUALMODIFIER_PRISMATIC_SHIELD` | int | `16` |
| `VISUALMODIFIER_PRISMATIC_REFLECTING` | int | `17` |
| `VISUALMODIFIER_WEAKEN_SHIELDS` | int | `18` |
| `VISUALMODIFIER_WEAKEN_SHIELDS_TARGET` | int | `19` |
| `VISUALMODIFIER_SINGULARITY` | int | `20` |
| `VISUALMODIFIER_SINGULARITY_TARGET` | int | `21` |
| `VISUALMODIFIER_SHIP_WARP` | int | `22` |
| `VISUALMODIFIER_NPC_INFILTRATOR` | int | `23` |
| `VISUALMODIFIER_LEONOV_EFFECT` | int | `24` |
| `VISUALMODIFIER_CHANGE_SHIP_DESIGN` | int | `25` |
| `VISUALMODIFIER_GHOST_EFFECT` | int | `26` |
| `VISUALMODIFIER_MIRRORED_CONTROLS` | int | `27` |
| `VISUALMODIFIER_STICKY_BOMB` | int | `28` |
| `VISUALMODIFIER_GREEN_GLOW` | int | `29` |
| `VISUALMODIFIER_RED_GLOW` | int | `30` |
| `VISUALMODIFIER_GENERIC_GLOW` | int | `31` |
| `VISUALMODIFIER_EMERGENCY_REPAIR` | int | `32` |
| `VISUALMODIFIER_INVINCIBILITY` | int | `33` |
| `VISUALMODIFIER_BATTLESTATION_DEFLECTOR` | int | `34` |
| `VISUALMODIFIER_BATTLESTATION_DOWNTIME_TIMER` | int | `35` |
| `VISUALMODIFIER_BATTLESTATION_INSTALLING` | int | `36` |
| `VISUALMODIFIER_BATTLESTATION_CONSTRUCTING` | int | `37` |
| `VISUALMODIFIER_OWNS_BATTLESTATION` | int | `38` |
| `VISUALMODIFIER_BUFFZONE` | int | `39` |
| `VISUALMODIFIER_BLOCKED_ZONE_EXPLOSION` | int | `40` |
| `VISUALMODIFIER_NPC_DECLOAK_ZONE` | int | `41` |
| `VISUALMODIFIER_LEGENDARY_NPC_NAME` | int | `42` |
| `VISUALMODIFIER_POLARITY_POSITIVE` | int | `43` |
| `VISUALMODIFIER_POLARITY_NEGATIVE` | int | `44` |
| `VISUALMODIFIER_POLARITY_POWERUP` | int | `45` |
| `VISUALMODIFIER_WARP_POWERUP` | int | `46` |
| `VISUALMODIFIER_STICKY_BOMB_EMPEROR` | int | `47` |
| `VISUALMODIFIER_EMPEROR_LORDAKIUM_SPAWN` | int | `48` |
| `VISUALMODIFIER_LORDAKIUM_HEAL` | int | `49` |
| `VISUALMODIFIER_EMPEROR_SIBELON_BUFF` | int | `50` |
| `VISUALMODIFIER_EMPEROR_SIBELON_DEBUFF` | int | `51` |
| `VISUALMODIFIER_CAMERA_DRONES` | int | `52` |
| `VISUALMODIFIER_ICY_ROCKET_TARGET_RED` | int | `53` |
| `VISUALMODIFIER_ICY_ROCKET_TARGET_BLUE` | int | `54` |
| `VISUALMODIFIER_SHIP_SPAWN` | int | `55` |
| `VISUALMODIFIER_SHIP_DESPAWN` | int | `56` |
| `VISUALMODIFIER_PLAGUE` | int | `57` |
| `VISUALMODIFIER_ARENA_CHAMPION_ICON` | int | `58` |
| `VISUALMODIFIER_ENERGY_LEECH_ARRAY` | int | `59` |
| `VISUALMODIFIER_BATTLE_REPBOT` | int | `60` |
| `VISUALMODIFIER_BATTLE_REPBOT2` | int | `61` |
| `VISUALMODIFIER_FLASHLIGHT` | int | `62` |
| `VISUALMODIFIER_DISRUPTION` | int | `63` |
| `VISUALMODIFIER_CAMERA_SHAKE` | int | `64` |
| `VISUALMODIFIER_OVERRIDE_SHIP_MODEL` | int | `65` |
| `VISUALMODIFIER_DOCKING` | int | `66` |
| `VISUALMODIFIER_LASERS_CHARGED` | int | `67` |
| `VISUALMODIFIER_FX_SHIELD` | int | `68` |
| `VISUALMODIFIER_MAYHEM_WINNER_SPECIAL_EFFECT` | int | `69` |
| `VISUALMODIFIER_MAYHEM_RAMPAGE_SPECIAL_EFFECT` | int | `70` |
| `VISUALMODIFIER_COUNTDOWN` | int | `71` |
| `VISUALMODIFIER_TIMER_COUNTDOWN` | int | `72` |
| `VISUALMODIFIER_EXPLOSIVE_CHARGING_BLOB` | int | `73` |
| `VISUALMODIFIER_PARTICLE_BEAM` | int | `74` |
| `VISUALMODIFIER_INVADER` | int | `75` |
| `VISUALMODIFIER_RED_MERCENARY` | int | `76` |
| `VISUALMODIFIER_BLUE_MERCENARY` | int | `77` |
| `VISUALMODIFIER_KILL_STREAK` | int | `78` |
| `VISUALMODIFIER_PVP_PROTECTION` | int | `79` |
| `VISUALMODIFIER_SHIELD_DISARRAY` | int | `80` |
| `VISUALMODIFIER_REDIRECT` | int | `81` |
| `VISUALMODIFIER_DISTRIBUTED_DENIAL_OF_LASER` | int | `82` |
| `VISUALMODIFIER_SHIELD_LINK` | int | `83` |
| `VISUALMODIFIER_BERSERK` | int | `84` |
| `VISUALMODIFIER_REVENGE` | int | `85` |
| `VISUALMODIFIER_HP_LINK` | int | `86` |
| `VISUALMODIFIER_INCINERATE` | int | `87` |
| `VISUALMODIFIER_VALENTINE_BUFF_GLOW` | int | `88` |
| `VISUALMODIFIER_SKULL` | int | `89` |
| `VISUALMODIFIER_COLLECTOR_BEAM` | int | `90` |
| `VISUALMODIFIER_HEALING_GLOW` | int | `91` |
| `VISUALMODIFIER_PULSING_HEALING_GLOW` | int | `92` |
| `VISUALMODIFIER_SPREAD` | int | `93` |
| `VISUALMODIFIER_CHARGESHOT` | int | `94` |
| `VISUALMODIFIER_SPEED_BURST` | int | `95` |
| `VISUALMODIFIER_ANTI_MINE_TRANSIMITTER` | int | `96` |
| `VISUALMODIFIER_SHIP_RED_GLOW` | int | `97` |
| `VISUALMODIFIER_SHIP_GREEN_GLOW` | int | `98` |
| `VISUALMODIFIER_ASSIMILATE` | int | `99` |
| `VISUALMODIFIER_EMERGENCY_RESERVES` | int | `100` |
| `VISUALMODIFIER_KILL_STREAK_PROMETHEUS` | int | `101` |
| `VISUALMODIFIER_FROST_FIELD` | int | `102` |
| `VISUALMODIFIER_SELF_REVERSAL` | int | `103` |
| `VISUALMODIFIER_ENEMY_REVERSAL` | int | `104` |
| `VISUALMODIFIER_PRISMATIC_ENDURANCE` | int | `105` |
| `VISUALMODIFIER_STOCKPILE` | int | `106` |
| `VISUALMODIFIER_HEAT_RELEASE` | int | `107` |
| `VISUALMODIFIER_JAMX_CREED_DAMAGE` | int | `108` |
| `VISUALMODIFIER_JAMX_CREED_REVERSAL_IMMUNITY` | int | `109` |
| `VISUALMODIFIER_NEUTRALIZING_TARGET` | int | `110` |
| `VISUALMODIFIER_VOLTAGE_LINK` | int | `111` |
| `VISUALMODIFIER_STUN` | int | `112` |
| `VISUALMODIFIER_VOLT_DISCHARGE` | int | `113` |
| `VISUALMODIFIER_VOLT_BACKUP` | int | `114` |
| `VISUALMODIFIER_EMBRACING_GLOW` | int | `115` |
| `VISUALMODIFIER_PULSING_RED_GLOW` | int | `116` |
| `VISUALMODIFIER_PAYLOAD_PROTECTION_ZONE` | int | `117` |
| `VISUALMODIFIER_FLUX_CRATE` | int | `118` |
| `VISUALMODIFIER_MIRE_CRATE` | int | `119` |
| `VISUALMODIFIER_MIRE_CRATE_TARGET` | int | `120` |
| `VISUALMODIFIER_WORLDBOSS_DAMAGING_ZONE_EFFECT` | int | `121` |
| `VISUALMODIFIER_WORLDBOSS_MISSILE_TELEGRAPH_EFFECT` | int | `122` |
| `VISUALMODIFIER_TITLE_BUFF` | int | `123` |
| `VISUALMODIFIER_NOXIOUS_NEBULA` | int | `124` |
| `VISUALMODIFIER_HEIGHTENED_VALOUR` | int | `125` |
| `VISUALMODIFIER_WORLDBOSS_CONTINUOUS_LASER_EFFECT` | int | `126` |
| `VISUALMODIFIER_SNIPED_LASER` | int | `127` |
| `VISUALMODIFIER_ROCKET_ATK_MINIONS` | int | `128` |
| `VISUALMODIFIER_M_ROCKET` | int | `129` |
| `VISUALMODIFIER_M_LASER` | int | `130` |
| `VISUALMODIFIER_RIPPER` | int | `131` |
| `VISUALMODIFIER_LAST_STAND` | int | `132` |
| `VISUALMODIFIER_BOSS_ESCAPE` | int | `133` |
| `VISUALMODIFIER_BOSS_LASER_PREPARATION` | int | `134` |
| `VISUALMODIFIER_BOSS_LASER_CHARGE` | int | `135` |
| `VISUALMODIFIER_BOSS_LASER_SHOT` | int | `136` |
| `VISUALMODIFIER_BOSS_EMP_SHOCK` | int | `137` |
| `VISUALMODIFIER_BOSS_ENERGY_BAY_ACTIVATE` | int | `138` |
| `VISUALMODIFIER_BOSS_ENERGY_BAY_EMP` | int | `139` |
| `VISUALMODIFIER_BOSS_ENERGY_BAY_SHIELD_LINK` | int | `140` |
| `VISUALMODIFIER_BOSS_LEVELED_SHIELD` | int | `141` |
| `VISUALMODIFIER_EXIT_AREA` | int | `142` |
| `VISUALMODIFIER_SPOT_LIGHT` | int | `143` |
| `VISUALMODIFIER_SHOW_NUMBER` | int | `144` |
| `VISUALMODIFIER_RAGE` | int | `145` |
| `VISUALMODIFIER_CANNON_SKILL_CORROSIVE` | int | `146` |
| `VISUALMODIFIER_CHSP_UP` | int | `147` |
| `VISUALMODIFIER_SPCP_UP` | int | `148` |
| `VISUALMODIFIER_CHSP_W_UP` | int | `149` |
| `VISUALMODIFIER_SPCP_W_UP` | int | `150` |
| `VISUALMODIFIER_DA_OUTER_ENEMY_01` | int | `151` |
| `VISUALMODIFIER_DA_OUTER_FRIENDLY_01` | int | `152` |
| `VISUALMODIFIER_DA_OUTER_ENEMY_02` | int | `153` |
| `VISUALMODIFIER_DA_OUTER_FRIENDLY_02` | int | `154` |
| `VISUALMODIFIER_DA_OUTER_ENEMY_03` | int | `155` |
| `VISUALMODIFIER_DA_OUTER_FRIENDLY_03` | int | `156` |
| `VISUALMODIFIER_GRAVITATIONAL_ANCHOR_ACTIVATE` | int | `157` |
| `VISUALMODIFIER_EMPEROR_KRISTALLON_BOSS_P3_ICE` | int | `158` |
| `VISUALMODIFIER_EMPEROR_KRISTALLON_BOSS_P3_RIFT` | int | `159` |
| `VISUALMODIFIER_RADIATION_GUIDE` | int | `160` |
| `VISUALMODIFIER_DA_AFTERSHOCK_ENEMY` | int | `161` |
| `VISUALMODIFIER_DA_AFTERSHOCK_FRIENDLY` | int | `162` |
| `VISUALMODIFIER__MAX` | int | `163` |

<a id="voyagersgatestarrewardcommand"></a>
### VoyagersGateStarRewardCommand

| | |
|---|---|
| id | `-469` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| встречается внутри | [VoyagersGateWindowCommand](commands.md#voyagersgatewindowcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `star3Loots` | массив модулей: длина u8, у каждого int16 id + поля | vector.<lootprobabilitymodule> |  | элементы — [LootProbabilityModule](modules.md#lootprobabilitymodule) или наследники |
| 2 | `instanceLevel` | int32 BE (4 байта) | int | rotl 9 |  |
| 3 | `star2Loots` | массив модулей: длина u8, у каждого int16 id + поля | vector.<lootprobabilitymodule> |  | элементы — [LootProbabilityModule](modules.md#lootprobabilitymodule) или наследники |
| 4 | `star1Loots` | массив модулей: длина u8, у каждого int16 id + поля | vector.<lootprobabilitymodule> |  | элементы — [LootProbabilityModule](modules.md#lootprobabilitymodule) или наследники |

<a id="voyagersgatewindowcommand"></a>
### VoyagersGateWindowCommand

| | |
|---|---|
| id | `-15494` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `Star3Seconds` | int32 BE (4 байта) | int | rotl 4 |  |
| 2 | `freeChallengedNum` | int32 BE (4 байта) | int | rotl 23 |  |
| 3 | `lootId` | строка: u16 длина + UTF-8 | string |  |  |
| 4 | `starRewardLoots` | массив модулей: длина u8, у каждого int16 id + поля | vector.<voyagersgatestarrewardcommand> |  | элементы — [VoyagersGateStarRewardCommand](commands.md#voyagersgatestarrewardcommand) или наследники |
| 5 | `Star1Seconds` | int32 BE (4 байта) | int | rotl 6 |  |
| 6 | `maxOpenLevel` | int32 BE (4 байта) | int | rotl 23 |  |
| 7 | `Star2Seconds` | int32 BE (4 байта) | int | rotl 14 |  |
| 8 | `maxFreeNum` | int32 BE (4 байта) | int | rotl 14 |  |
| 9 | `curLootAmount` | int32 BE (4 байта) | int | rotl 11 |  |

<a id="voyagerspasscommand"></a>
### VoyagersPassCommand

| | |
|---|---|
| id | `2266` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| родитель | [PassEventCommand](commands.md#passeventcommand) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [PassEventCommand](commands.md#passeventcommand) |

<a id="wargameinitlobbycommand"></a>
### WarGameInitLobbyCommand

| | |
|---|---|
| id | `3770` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `rewards` | массив модулей: длина u8, у каждого int16 id + поля | vector.<rewardcontentmodule> |  | элементы — [RewardContentModule](modules.md#rewardcontentmodule) или наследники |
| 2 | `lobbyStatus` | модуль: int16 id + поля (0 — null) | wargamelobbystatusmodule |  | [WarGameLobbyStatusModule](modules.md#wargamelobbystatusmodule) |

<a id="wargamescoreupdatecommand"></a>
### WarGameScoreUpdateCommand

| | |
|---|---|
| id | `28003` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `score` | int32 BE (4 байта) | int | rotl 7 |  |
| 2 | `teamBlueScore` | int32 BE (4 байта) | int | rotl 16 |  |
| 3 | `teamRedScore` | int32 BE (4 байта) | int | rotl 20 |  |

<a id="wargamestatusupdatecommand"></a>
### WarGameStatusUpdateCommand

| | |
|---|---|
| id | `32165` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `remainingLifes` | int32 BE (4 байта) | int | rotl 22 |  |
| 2 | `team` | int16 BE (2 байта) | short |  |  |
| 3 | `invasionTimeLeft` | int32 BE (4 байта) | int | rotl 29 |  |
| 4 | `remainingSeconds` | int32 BE (4 байта) | int | rotl 3 |  |
| 5 | `isInvading` | bool (1 байт: 0/1) | boolean |  |  |
| 6 | `waveCount` | int32 BE (4 байта) | int | rotl 23 |  |

Константы:

| имя | тип | значение |
|---|---|---|
| `TEAM_RED` | int | `0` |
| `TEAM_BLUE` | int | `1` |
| `TEAM__MAX` | int | `2` |

<a id="wargameteamcountupdatecommand"></a>
### WarGameTeamCountUpdateCommand

| | |
|---|---|
| id | `-3470` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `teamBlueMemersCount` | int32 BE (4 байта) | int | rotl 7 |  |
| 2 | `teamRedMemersCount` | int32 BE (4 байта) | int | rotl 29 |  |

<a id="windowitemcommand"></a>
### WindowItemCommand

| | |
|---|---|
| id | `12825` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| родитель | [ItemCommand](commands.md#itemcommand) |
| в записях сессий | клиент→сервер 0, сервер→клиент 32233 |
| в коде бота | `MirrorCapture` |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `super_call` | id родителя int16 + его поля |  |  | поля родителя [ItemCommand](commands.md#itemcommand) |
| 2 | `maximized` | bool (1 байт: 0/1) | boolean |  |  |
| 3 | `width` | int32 BE (4 байта) | int | rotl 9 |  |
| 4 | `posY` | int32 BE (4 байта) | int | rotl 26 |  |
| 5 | `height` | int32 BE (4 байта) | int | rotl 5 |  |
| 6 | `windowTitle` | строка: u16 длина + UTF-8 | string |  |  |
| 7 | `posX` | int32 BE (4 байта) | int | rotl 4 |  |
| 8 | `helpText` | модуль: int16 id + поля (0 — null) | messagekeylistwildcardcommand |  | [MessageKeyListWildcardCommand](commands.md#messagekeylistwildcardcommand) |

<a id="wordpuzzleletterachievedcommand"></a>
### WordPuzzleLetterAchievedCommand

| | |
|---|---|
| id | `6277` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `letterValues` | массив модулей: длина u8, у каждого int16 id + поля | vector.<wordpuzzlelettermodule> |  | элементы — [WordPuzzleLetterModule](modules.md#wordpuzzlelettermodule) или наследники |
| 2 | `complete` | bool (1 байт: 0/1) | boolean |  |  |

<a id="wordpuzzlewindowinitcommand"></a>
### WordPuzzleWindowInitCommand

| | |
|---|---|
| id | `6278` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `letterCount` | int32 BE (4 байта) | int | rotl 11 |  |

<a id="worldbossinfocommand"></a>
### WorldBossInfoCommand

| | |
|---|---|
| id | `20672` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `sloganKey` | строка: u16 длина + UTF-8 | string |  |  |
| 2 | `currAttempts` | int32 BE (4 байта) | int | rotl 6 |  |
| 3 | `currHealth` | float64 BE (8 байт) | number |  |  |
| 4 | `maxAttempts` | int32 BE (4 байта) | int | rotl 19 |  |
| 5 | `timeToEventEnd` | float64 BE (8 байт) | number |  |  |
| 6 | `descriptionKey` | строка: u16 длина + UTF-8 | string |  |  |
| 7 | `maxHealth` | float64 BE (8 байт) | number |  |  |
| 8 | `worldBossName` | строка: u16 длина + UTF-8 | string |  |  |
| 9 | `currTier` | int32 BE (4 байта) | int | rotl 30 |  |
| 10 | `bannerKey` | строка: u16 длина + UTF-8 | string |  |  |

<a id="worldbossinfoupdatecommand"></a>
### WorldBossInfoUpdateCommand

| | |
|---|---|
| id | `4480` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `maxHealth` | float64 BE (8 байт) | number |  |  |
| 2 | `currTier` | int32 BE (4 байта) | int | rotl 6 |  |
| 3 | `currHealth` | float64 BE (8 байт) | number |  |  |

<a id="worldbossrankinginfocommand"></a>
### WorldBossRankingInfoCommand

| | |
|---|---|
| id | `13941` (int16; сборка 53972741) |
| направление | сервер → клиент (наблюдалось) |
| в записях сессий | клиент→сервер 0, сервер→клиент 1 |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `myRank` | модуль: int16 id + поля (0 — null) | worldbossrankinginfomodule |  | [WorldBossRankingInfoModule](modules.md#worldbossrankinginfomodule) |
| 2 | `prevRank` | модуль: int16 id + поля (0 — null) | worldbossrankinginfomodule |  | [WorldBossRankingInfoModule](modules.md#worldbossrankinginfomodule) |
| 3 | `rankingInfoList` | массив модулей: длина u8, у каждого int16 id + поля | vector.<worldbossrankinginfomodule> |  | элементы — [WorldBossRankingInfoModule](modules.md#worldbossrankinginfomodule) или наследники |
| 4 | `nextRank` | модуль: int16 id + поля (0 — null) | worldbossrankinginfomodule |  | [WorldBossRankingInfoModule](modules.md#worldbossrankinginfomodule) |
| 5 | `titleStr` | строка: u16 длина + UTF-8 | string |  |  |
| 6 | `isActive` | bool (1 байт: 0/1) | boolean |  |  |

<a id="worldbossrankingrewardsinfocommand"></a>
### WorldBossRankingRewardsInfoCommand

| | |
|---|---|
| id | `-18294` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `dailyRankRewards` | массив модулей: длина u8, у каждого int16 id + поля | vector.<rankrewardrangemodule> |  | элементы — [RankRewardRangeModule](modules.md#rankrewardrangemodule) или наследники |
| 2 | `rankRewards` | массив модулей: длина u8, у каждого int16 id + поля | vector.<rankrewardrangemodule> |  | элементы — [RankRewardRangeModule](modules.md#rankrewardrangemodule) или наследники |

<a id="worldbossrewardsinfocommand"></a>
### WorldBossRewardsInfoCommand

| | |
|---|---|
| id | `19729` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `rewards` | массив модулей: длина u8, у каждого int16 id + поля | vector.<worldbossrewardmodule> |  | элементы — [WorldBossRewardModule](modules.md#worldbossrewardmodule) или наследники |
| 2 | `currentTier` | int32 BE (4 байта) | int | rotl 7 |  |
| 3 | `descriptionKey` | строка: u16 длина + UTF-8 | string |  |  |

<a id="worldbossrewardstierupdatecommand"></a>
### WorldBossRewardsTierUpdateCommand

| | |
|---|---|
| id | `32603` (int16; сборка 53972741) |
| направление | сервер → клиент (по имени) |
| в записях сессий | не встречался |
| в коде бота | не используется |

Тело на проводе (по порядку, после `id:int16`):

| # | поле | на проводе | тип в клиенте | вращение | примечание |
|---|---|---|---|---|---|
| 1 | `currentTier` | int32 BE (4 байта) | int | rotl 16 |  |

