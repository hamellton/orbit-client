<!-- Сгенерировано tools/protocol_doc.py из reference/protocol/packets-2026-11-18.json (сборка клиента 53972741, 2026-11-18); не править руками. -->

# Все пакеты протокола игры

Сборка клиента 53972741 (`versionHash` 56efb18becec3a2f2fb0412dfc20c2fb, сжатие `do-lz4-block-v3`). Всего типов: 1387 — Request 325, Command 780, Module 240, прочих 42. Бот использует в коде: 313. Встречались в записях сессий: 287 (Total: 213805 packets in 33 recordings, not decoded: 0).

Подробно: [запросы](requests.md), [команды](commands.md), [модули](modules.md), [прочие](other.md), [константы](constants.md), машинно-читаемо — [schema.json](schema.json). Устройство протокола — [README](README.md).

| id | тип | вид | направление | родитель | полей | в боте | в записях (→ / ←) |
|---|---|---|---|---|---|---|---|
| `275` | [AbilityEffectActivationCommand](commands.md#abilityeffectactivationcommand) | Command | сервер → клиент (наблюдалось) |  | 4 | — | 0 / 23 |
| `282` | [AbilityEffectDeActivationCommand](commands.md#abilityeffectdeactivationcommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `279` | [AbilityStartCommand](commands.md#abilitystartcommand) | Command | сервер → клиент (наблюдалось) |  | 3 | упоминается | 0 / 18 |
| `277` | [AbilityStatusFullCommand](commands.md#abilitystatusfullcommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `276` | [AbilityStatusSingleCommand](commands.md#abilitystatussinglecommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `278` | [AbilityStopCommand](commands.md#abilitystopcommand) | Command | сервер → клиент (наблюдалось) |  | 3 | упоминается | 0 / 12 |
| `-22216` | [AbsUserMessageInfoCommand](commands.md#absusermessageinfocommand) | Command | сервер → клиент (по имени) |  | 12 | — | — |
| `9958` | [AccountStatusChangeCommand](commands.md#accountstatuschangecommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `107` | [AchievementEarnedCommand](commands.md#achievementearnedcommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `108` | [AchievementEndCommand](commands.md#achievementendcommand) | Command | сервер → клиент (по имени) |  | 0 | — | — |
| `10059` | [AchievementInfoCommand](commands.md#achievementinfocommand) | Command | сервер → клиент (по имени) |  | 4 | — | — |
| `-11722` | [AchievementListCommand](commands.md#achievementlistcommand) | Command | сервер → клиент (по имени) |  | 6 | — | — |
| `-13440` | [AchievementListRequest](requests.md#achievementlistrequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `-22207` | [AchievementTitleCommand](commands.md#achievementtitlecommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `-22332` | [AchievementValueCommand](commands.md#achievementvaluecommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `33` | [ActivationRequest](requests.md#activationrequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `32` | [ActivationStatedRequest](requests.md#activationstatedrequest) | Request | клиент → сервер (по имени) |  | 2 | — | — |
| `-7890` | [ActivationZoneStatusCommand](commands.md#activationzonestatuscommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `-21867` | [ActivePerkModule](modules.md#activeperkmodule) | Module | вложенный модуль (внутри других пакетов) |  | 2 | — | — |
| `23065` | [ActivePerkUpdateCommand](commands.md#activeperkupdatecommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `-18816` | [ActivityModule](modules.md#activitymodule) | Module | вложенный модуль (внутри других пакетов) | PlayerAttributeModule | 2 | — | — |
| `4440` | [AddBeaconCommand](commands.md#addbeaconcommand) | Command | сервер → клиент (по имени) | AddMapEntityCommand | 2 | — | — |
| `-24584` | [AddBoxCommand](commands.md#addboxcommand) | Command | сервер → клиент (наблюдалось) | AddMapEntityCommand | 2 | разбирает | 0 / 1811 |
| `22025` | [AddFireworkBoxCommand](commands.md#addfireworkboxcommand) | Command | сервер → клиент (по имени) | AddMapEntityCommand | 4 | — | — |
| `31838` | [AddMapEntityCommand](commands.md#addmapentitycommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `-28406` | [AddMineCommand](commands.md#addminecommand) | Command | сервер → клиент (наблюдалось) | AddMapEntityCommand | 4 | разбирает | 0 / 20 |
| `147` | [AddOreCommand](commands.md#addorecommand) | Command | сервер → клиент (наблюдалось) | AddMapEntityCommand | 2 | разбирает | 0 / 616 |
| `67` | [AdvertisementViableCommand](commands.md#advertisementviablecommand) | Command | сервер → клиент (по имени) |  | 0 | — | — |
| `-31974` | [AgatusEventBossInfoCommand](commands.md#agatuseventbossinfocommand) | Command | сервер → клиент (наблюдалось) |  | 2 | — | 0 / 4 |
| `23108` | [AgatusEventInfoCommand](commands.md#agatuseventinfocommand) | Command | сервер → клиент (наблюдалось) |  | 5 | — | 0 / 4 |
| `19620` | [AgatusEventTimeInfoCommand](commands.md#agatuseventtimeinfocommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `152` | [AlignmentModule](modules.md#alignmentmodule) | Module | вложенный модуль (внутри других пакетов) |  | 1 | — | — |
| `-21429` | [AllowUnityOnlyCommand](commands.md#allowunityonlycommand) | Command | сервер → клиент (по имени) |  | 0 | — | — |
| `42` | [AmmunitionBuyCommand](commands.md#ammunitionbuycommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `41` | [AmmunitionBuyRequest](requests.md#ammunitionbuyrequest) | Request | клиент → сервер (по имени) |  | 2 | упоминается | — |
| `12` | [AmmunitionEmptyCommand](commands.md#ammunitionemptycommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `13` | [AmmunitionFallbackCommand](commands.md#ammunitionfallbackcommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `40` | [AmmunitionPrizeInfoCommand](commands.md#ammunitionprizeinfocommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `39` | [AmmunitionPrizeItem](other.md#ammunitionprizeitem) | other | не определено (нет в записях, имя не говорит) |  | 4 | — | — |
| `38` | [AmmunitionTypeModule](modules.md#ammunitiontypemodule) | Module | вложенный модуль (внутри других пакетов) |  | 1 | — | — |
| `5006` | [ApotheosisProgressCommand](commands.md#apotheosisprogresscommand) | Command | сервер → клиент (наблюдалось) |  | 13 | — | 0 / 144 |
| `2550` | [ApotheosisProgressRequest](requests.md#apotheosisprogressrequest) | Request | клиент → сервер (наблюдалось) |  | 0 | — | 1 / 0 |
| `32228` | [ApotheosisRankingEntryModule](modules.md#apotheosisrankingentrymodule) | Module | вложенный модуль (внутри других пакетов) |  | 4 | — | — |
| `-25541` | [ApotheosisRewardModule](modules.md#apotheosisrewardmodule) | Module | вложенный модуль (внутри других пакетов) |  | 3 | — | — |
| `-16822` | [ApplyAcceptCommand](commands.md#applyacceptcommand) | Command | сервер → клиент (по имени) |  | 4 | — | — |
| `-28641` | [ApplyAcceptRequest](requests.md#applyacceptrequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `-22750` | [ApplyClanCommand](commands.md#applyclancommand) | Command | сервер → клиент (по имени) |  | 5 | — | — |
| `24174` | [ApplyClanRequest](requests.md#applyclanrequest) | Request | клиент → сервер (по имени) |  | 2 | — | — |
| `-16645` | [ApplyDeclineCommand](commands.md#applydeclinecommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `1449` | [ApplyDeclineRequest](requests.md#applydeclinerequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `1944` | [ArenaMatchEndRequest](requests.md#arenamatchendrequest) | Request | клиент → сервер (по имени) |  | 0 | — | — |
| `16810` | [ArenaMatchResultModule](modules.md#arenamatchresultmodule) | Module | вложенный модуль (внутри других пакетов) |  | 5 | — | — |
| `793` | [ArenaStatusCommand](commands.md#arenastatuscommand) | Command | сервер → клиент (по имени) |  | 10 | — | — |
| `-21740` | [ArenaSurvivorsUpdateCommand](commands.md#arenasurvivorsupdatecommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `10462` | [ArgStackCommand](commands.md#argstackcommand) | Command | сервер → клиент (по имени) |  | 4 | — | — |
| `-8550` | [ArmoryUnlockClaimCommand](commands.md#armoryunlockclaimcommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `-17303` | [ArmoryUnlockClaimInfoCommand](commands.md#armoryunlockclaiminfocommand) | Command | сервер → клиент (по имени) |  | 9 | — | — |
| `24137` | [ArmoryUnlockClaimInfoGroupCommand](commands.md#armoryunlockclaiminfogroupcommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `9494` | [ArmoryUnlockClaimRequest](requests.md#armoryunlockclaimrequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `-6046` | [ArmoryUnlockDrawCommand](commands.md#armoryunlockdrawcommand) | Command | сервер → клиент (наблюдалось) |  | 3 | — | 0 / 13 |
| `11354` | [ArmoryUnlockDrawRequest](requests.md#armoryunlockdrawrequest) | Request | клиент → сервер (наблюдалось) |  | 2 | — | 15 / 0 |
| `-22641` | [ArmoryUnlockInfoCommand](commands.md#armoryunlockinfocommand) | Command | сервер → клиент (наблюдалось) |  | 7 | — | 0 / 28 |
| `15754` | [ArmoryUnlockInfoRequest](requests.md#armoryunlockinforequest) | Request | клиент → сервер (наблюдалось) |  | 0 | — | 11 / 0 |
| `16491` | [ArmoryUnlockLootShowCommand](commands.md#armoryunlocklootshowcommand) | Command | сервер → клиент (по имени) | EventLootShowCommand | 3 | — | — |
| `-29831` | [ArmoryUnlockLootShowListCommand](commands.md#armoryunlocklootshowlistcommand) | Command | сервер → клиент (по имени) |  | 7 | — | — |
| `13351` | [ArmoryUnlockSelectGroupRequest](requests.md#armoryunlockselectgrouprequest) | Request | клиент → сервер (наблюдалось) |  | 1 | — | 2 / 0 |
| `19880` | [AssemblyBuildRequest](requests.md#assemblybuildrequest) | Request | клиент → сервер (наблюдалось) |  | 3 | создаёт | 7 / 0 |
| `1195` | [AssemblyCollectAllRequest](requests.md#assemblycollectallrequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `10975` | [AssemblyCollectRequest](requests.md#assemblycollectrequest) | Request | клиент → сервер (наблюдалось) |  | 2 | создаёт | 7 / 0 |
| `-20436` | [AssemblyRecipeAvailableStatusModule](modules.md#assemblyrecipeavailablestatusmodule) | Module | вложенный модуль (внутри других пакетов) | AssemblyRecipeStatusModule | 3 | разбирает | — |
| `-1863` | [AssemblyRecipeBuildStatusModule](modules.md#assemblyrecipebuildstatusmodule) | Module | вложенный модуль (внутри других пакетов) | AssemblyRecipeStatusModule | 4 | разбирает | — |
| `21945` | [AssemblyRecipeContentModule](modules.md#assemblyrecipecontentmodule) | Module | сервер → клиент (наблюдалось) |  | 1 | разбирает | 0 / 139 |
| `-13656` | [AssemblyRecipeKeyModule](modules.md#assemblyrecipekeymodule) | Module | вложенный модуль (внутри других пакетов) |  | 2 | — | — |
| `-5435` | [AssemblyRecipeModule](modules.md#assemblyrecipemodule) | Module | вложенный модуль (внутри других пакетов) |  | 4 | упоминается | — |
| `-27328` | [AssemblyRecipeReadyToCollectStatusModule](modules.md#assemblyrecipereadytocollectstatusmodule) | Module | вложенный модуль (внутри других пакетов) | AssemblyRecipeStatusModule | 3 | разбирает | — |
| `31687` | [AssemblyRecipeRegularTypeModule](modules.md#assemblyreciperegulartypemodule) | Module | вложенный модуль (внутри других пакетов) | AssemblyRecipeTypeModule | 1 | — | — |
| `-1554` | [AssemblyRecipeRemoveCommand](commands.md#assemblyreciperemovecommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `-30207` | [AssemblyRecipeSelectRequest](requests.md#assemblyrecipeselectrequest) | Request | клиент → сервер (наблюдалось) |  | 1 | — | 23 / 0 |
| `11073` | [AssemblyRecipeStatusModule](modules.md#assemblyrecipestatusmodule) | Module | вложенный модуль (внутри других пакетов) |  | 0 | упоминается | — |
| `-31202` | [AssemblyRecipeStatusUpdateCommand](commands.md#assemblyrecipestatusupdatecommand) | Command | сервер → клиент (по имени) |  | 3 | разбирает | — |
| `-26702` | [AssemblyRecipeTemporaryTypeModule](modules.md#assemblyrecipetemporarytypemodule) | Module | вложенный модуль (внутри других пакетов) | AssemblyRecipeTypeModule | 2 | — | — |
| `-2605` | [AssemblyRecipeTypeModule](modules.md#assemblyrecipetypemodule) | Module | вложенный модуль (внутри других пакетов) |  | 0 | — | — |
| `9638` | [AssemblyRecipeUnavailableStatusModule](modules.md#assemblyrecipeunavailablestatusmodule) | Module | вложенный модуль (внутри других пакетов) | AssemblyRecipeStatusModule | 2 | разбирает | — |
| `1862` | [AssemblySetFilterRequest](requests.md#assemblysetfilterrequest) | Request | клиент → сервер (наблюдалось) |  | 2 | — | 12 / 0 |
| `30488` | [AssemblySkipRequest](requests.md#assemblyskiprequest) | Request | клиент → сервер (по имени) |  | 2 | — | — |
| `-376` | [AssemblyWindowSettingsModule](modules.md#assemblywindowsettingsmodule) | Module | сервер → клиент (наблюдалось) |  | 2 | — | 0 / 96 |
| `23711` | [AssetCreateCommand](commands.md#assetcreatecommand) | Command | сервер → клиент (наблюдалось) |  | 16 | разбирает | 0 / 543 |
| `51` | [AssetDeselection](other.md#assetdeselection) | other | не определено (нет в записях, имя не говорит) |  | 0 | — | — |
| `80` | [AssetInfoCommand](commands.md#assetinfocommand) | Command | сервер → клиент (наблюдалось) |  | 9 | — | 0 / 4 |
| `-1871` | [AssetInformationModule](modules.md#assetinformationmodule) | Module | вложенный модуль (внутри других пакетов) |  | 0 | — | — |
| `3245` | [AssetRemoveCommand](commands.md#assetremovecommand) | Command | сервер → клиент (наблюдалось) |  | 2 | разбирает | 0 / 102 |
| `146` | [AssetTypeModule](modules.md#assettypemodule) | Module | вложенный модуль (внутри других пакетов) |  | 1 | упоминается | — |
| `6002` | [AsteroidProgressCommand](commands.md#asteroidprogresscommand) | Command | сервер → клиент (по имени) |  | 7 | — | — |
| `22713` | [AttackAbortLaserCommand](commands.md#attackabortlasercommand) | Command | сервер → клиент (наблюдалось) |  | 1 | разбирает | 0 / 5714 |
| `25` | [AttackAbortLaserRequest](requests.md#attackabortlaserrequest) | Request | клиент → сервер (наблюдалось) |  | 0 | создаёт | 28 / 0 |
| `5` | [AttackHitAssetCommand](commands.md#attackhitassetcommand) | Command | сервер → клиент (по имени) |  | 3 | упоминается | — |
| `28` | [AttackHitCommand](commands.md#attackhitcommand) | Command | сервер → клиент (наблюдалось) |  | 10 | разбирает | 0 / 2397 |
| `8806` | [AttackHitNoLockCommand](commands.md#attackhitnolockcommand) | Command | сервер → клиент (по имени) |  | 12 | разбирает | — |
| `4` | [AttackLaserRequest](requests.md#attacklaserrequest) | Request | клиент → сервер (наблюдалось) |  | 3 | создаёт | 185 / 0 |
| `3` | [AttackLaserRunCommand](commands.md#attacklaserruncommand) | Command | сервер → клиент (наблюдалось) |  | 6 | разбирает | 0 / 8404 |
| `163` | [AttackMissedCommand](commands.md#attackmissedcommand) | Command | сервер → клиент (наблюдалось) |  | 3 | упоминается | 0 / 59 |
| `-11970` | [AttackRangeExceededCommand](commands.md#attackrangeexceededcommand) | Command | сервер → клиент (наблюдалось) |  | 3 | — | 0 / 31 |
| `6` | [AttackRocketCommand](commands.md#attackrocketcommand) | Command | сервер → клиент (по имени) |  | 6 | упоминается | — |
| `89` | [AttackRocketRequest](requests.md#attackrocketrequest) | Request | клиент → сервер (по имени) |  | 3 | создаёт | — |
| `27` | [AttackTypeModule](modules.md#attacktypemodule) | Module | вложенный модуль (внутри других пакетов) |  | 1 | — | — |
| `101` | [AttributeBoosterUpdateCommand](commands.md#attributeboosterupdatecommand) | Command | сервер → клиент (наблюдалось) |  | 3 | разбирает | 0 / 72 |
| `98` | [AttributeConfigCountUpdateCommand](commands.md#attributeconfigcountupdatecommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `9` | [AttributeCreditsUpdateCommand](commands.md#attributecreditsupdatecommand) | Command | сервер → клиент (по имени) |  | 3 | разбирает | — |
| `8` | [AttributeHitpointUpdateCommand](commands.md#attributehitpointupdatecommand) | Command | сервер → клиент (по имени) |  | 2 | разбирает | — |
| `95` | [AttributeLevelUpUpdateCommand](commands.md#attributelevelupupdatecommand) | Command | сервер → клиент (по имени) |  | 2 | разбирает | — |
| `106` | [AttributeOreCountUpdateCommand](commands.md#attributeorecountupdatecommand) | Command | сервер → клиент (наблюдалось) |  | 1 | разбирает | 0 / 306 |
| `248` | [AttributeShieldUpdateCommand](commands.md#attributeshieldupdatecommand) | Command | сервер → клиент (наблюдалось) |  | 2 | разбирает | 0 / 745 |
| `96` | [AttributeShipSpeedUpdateCommand](commands.md#attributeshipspeedupdatecommand) | Command | сервер → клиент (наблюдалось) |  | 2 | разбирает | 0 / 121 |
| `102` | [AttributeSkillRepairUpdateCommand](commands.md#attributeskillrepairupdatecommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `103` | [AttributeSkillShieldUpdateCommand](commands.md#attributeskillshieldupdatecommand) | Command | сервер → клиент (наблюдалось) |  | 3 | упоминается | 0 / 745 |
| `97` | [AttributeSpaceUpdateCommand](commands.md#attributespaceupdatecommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `16795` | [AuctionBidCommand](commands.md#auctionbidcommand) | Command | сервер → клиент (по имени) |  | 4 | — | — |
| `19231` | [AuctionBidRequest](requests.md#auctionbidrequest) | Request | клиент → сервер (по имени) |  | 3 | — | — |
| `26660` | [AuctionDataCommand](commands.md#auctiondatacommand) | Command | сервер → клиент (по имени) |  | 10 | — | — |
| `12356` | [AuctionHistoryCommand](commands.md#auctionhistorycommand) | Command | сервер → клиент (по имени) |  | 7 | — | — |
| `-27668` | [AuctionListCommand](commands.md#auctionlistcommand) | Command | сервер → клиент (по имени) |  | 6 | — | — |
| `19839` | [AuctionListRequest](requests.md#auctionlistrequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `10002` | [AuctionQuickBuyCommand](commands.md#auctionquickbuycommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `-6134` | [AuctionQuickBuyRequest](requests.md#auctionquickbuyrequest) | Request | клиент → сервер (по имени) |  | 2 | — | — |
| `28227` | [AuctionTestCommand](commands.md#auctiontestcommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `-4582` | [AuctionTestRequest](requests.md#auctiontestrequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `271` | [AudioSettingsModule](modules.md#audiosettingsmodule) | Module | вложенный модуль (внутри других пакетов) |  | 5 | упоминается | — |
| `267` | [AudioSettingsRequest](requests.md#audiosettingsrequest) | Request | клиент → сервер (наблюдалось) |  | 4 | создаёт | 43 / 0 |
| `-22267` | [AutopilotInfoCommand](commands.md#autopilotinfocommand) | Command | сервер → клиент (по имени) |  | 4 | — | — |
| `8379` | [AutopilotInfoRequest](requests.md#autopilotinforequest) | Request | клиент → сервер (по имени) |  | 0 | — | — |
| `-4472` | [AutopilotInfoSaveCommand](commands.md#autopilotinfosavecommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `7444` | [AutopilotInfoSaveRequest](requests.md#autopilotinfosaverequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `-31323` | [AutopilotStatus](other.md#autopilotstatus) | other | не определено (нет в записях, имя не говорит) |  | 1 | — | — |
| `6001` | [AvailableModulesCommand](commands.md#availablemodulescommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `30899` | [BalanceInfoCommand](commands.md#balanceinfocommand) | Command | сервер → клиент (по имени) |  | 7 | — | — |
| `-31083` | [BalanceInfoListCommand](commands.md#balanceinfolistcommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `4978` | [BalanceInfoListRequest](requests.md#balanceinfolistrequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `-16884` | [BaseStackCommand](commands.md#basestackcommand) | Command | сервер → клиент (по имени) |  | 4 | — | — |
| `29708` | [BattlePassCollectRequest](requests.md#battlepasscollectrequest) | Request | клиент → сервер (по имени) |  | 0 | создаёт | — |
| `19941` | [BattlePassInfoCommand](commands.md#battlepassinfocommand) | Command | сервер → клиент (наблюдалось) |  | 3 | разбирает | 0 / 8 |
| `8758` | [BattlePassKeyExchangeInfoCommand](commands.md#battlepasskeyexchangeinfocommand) | Command | сервер → клиент (наблюдалось) |  | 3 | — | 0 / 8 |
| `11465` | [BattlePassKeyExchangeLootModule](modules.md#battlepasskeyexchangelootmodule) | Module | вложенный модуль (внутри других пакетов) |  | 2 | — | — |
| `-5022` | [BattlePassKeyExchangeRequest](requests.md#battlepasskeyexchangerequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `-29959` | [BattlePassKeyExchangeRewardModule](modules.md#battlepasskeyexchangerewardmodule) | Module | вложенный модуль (внутри других пакетов) |  | 7 | — | — |
| `21624` | [BattlePassKeyExchangeUpdateCommand](commands.md#battlepasskeyexchangeupdatecommand) | Command | сервер → клиент (наблюдалось) |  | 5 | — | 0 / 584 |
| `-17497` | [BattlePassQuestModule](modules.md#battlepassquestmodule) | Module | вложенный модуль (внутри других пакетов) |  | 2 | упоминается | — |
| `-32722` | [BattlePassSetFilterRequest](requests.md#battlepasssetfilterrequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `-24259` | [BattlePassUpdateStatusCommand](commands.md#battlepassupdatestatuscommand) | Command | сервер → клиент (по имени) |  | 2 | разбирает | — |
| `15508` | [BattlePassWindowSettingsModule](modules.md#battlepasswindowsettingsmodule) | Module | сервер → клиент (наблюдалось) |  | 1 | — | 0 / 8 |
| `6003` | [BattleStationBuildingStateCommand](commands.md#battlestationbuildingstatecommand) | Command | сервер → клиент (по имени) |  | 7 | — | — |
| `6016` | [BattleStationBuildingUiInitializationCommand](commands.md#battlestationbuildinguiinitializationcommand) | Command | сервер → клиент (по имени) |  | 8 | — | — |
| `6012` | [BattleStationErrorCommand](commands.md#battlestationerrorcommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `-14608` | [BattleStationHistoryInfoCommand](commands.md#battlestationhistoryinfocommand) | Command | сервер → клиент (по имени) |  | 9 | — | — |
| `-30550` | [BattleStationHistoryListCommand](commands.md#battlestationhistorylistcommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `-15410` | [BattleStationHistoryListRequest](requests.md#battlestationhistorylistrequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `6004` | [BattleStationManagementUiInitializationCommand](commands.md#battlestationmanagementuiinitializationcommand) | Command | сервер → клиент (по имени) |  | 11 | — | — |
| `6030` | [BattleStationNoClanUiInitializationCommand](commands.md#battlestationnoclanuiinitializationcommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `-16549` | [BattleStationOverviewInfoCommand](commands.md#battlestationoverviewinfocommand) | Command | сервер → клиент (по имени) |  | 15 | — | — |
| `6005` | [BattleStationStatusCommand](commands.md#battlestationstatuscommand) | Command | сервер → клиент (наблюдалось) |  | 16 | — | 0 / 2 |
| `21095` | [BeaconCommand](commands.md#beaconcommand) | Command | сервер → клиент (наблюдалось) |  | 12 | создаёт разбирает | 0 / 2561 |
| `21981` | [Birthday2025ClaimRequest](requests.md#birthday2025claimrequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `-5344` | [Birthday2025GateEnterRequest](requests.md#birthday2025gateenterrequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `19363` | [Birthday2025GateRewardCommand](commands.md#birthday2025gaterewardcommand) | Command | сервер → клиент (по имени) |  | 5 | — | — |
| `24366` | [Birthday2025GateWindowCommand](commands.md#birthday2025gatewindowcommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `-24857` | [Birthday2025PointRewardCommand](commands.md#birthday2025pointrewardcommand) | Command | сервер → клиент (по имени) |  | 6 | — | — |
| `19629` | [Birthday2025PointRewardRequest](requests.md#birthday2025pointrewardrequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `-4209` | [BlackListAddCommand](commands.md#blacklistaddcommand) | Command | сервер → клиент (по имени) |  | 6 | — | — |
| `-11789` | [BlackListAddRequest](requests.md#blacklistaddrequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `-19984` | [BlackListDeleteCommand](commands.md#blacklistdeletecommand) | Command | сервер → клиент (по имени) |  | 6 | — | — |
| `-19408` | [BlackListDeleteRequest](requests.md#blacklistdeleterequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `-9203` | [BlackListGetCommand](commands.md#blacklistgetcommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `29812` | [BlackListGetRequest](requests.md#blacklistgetrequest) | Request | клиент → сервер (по имени) |  | 0 | — | — |
| `1311` | [BoostedAttributeTypeModule](modules.md#boostedattributetypemodule) | Module | вложенный модуль (внутри других пакетов) |  | 1 | — | — |
| `15988` | [BoosterBattleStationDetailModule](modules.md#boosterbattlestationdetailmodule) | Module | вложенный модуль (внутри других пакетов) | BoosterDetailModule | 2 | разбирает | — |
| `-28690` | [BoosterDetailModule](modules.md#boosterdetailmodule) | Module | вложенный модуль (внутри других пакетов) |  | 1 | упоминается | — |
| `26000` | [BoosterEquipmentDetailModule](modules.md#boosterequipmentdetailmodule) | Module | вложенный модуль (внутри других пакетов) | BoosterDetailModule | 2 | разбирает | — |
| `187` | [BoosterFoundOnMapCommand](commands.md#boosterfoundonmapcommand) | Command | сервер → клиент (наблюдалось) |  | 2 | — | 0 / 1 |
| `-11579` | [BoosterPlayerDetailModule](modules.md#boosterplayerdetailmodule) | Module | вложенный модуль (внутри других пакетов) | BoosterDetailModule | 2 | разбирает | — |
| `-21017` | [BoosterSharedDetailModule](modules.md#boostershareddetailmodule) | Module | вложенный модуль (внутри других пакетов) | BoosterDetailModule | 2 | разбирает | — |
| `100` | [BoosterUpdateModule](modules.md#boosterupdatemodule) | Module | вложенный модуль (внутри других пакетов) |  | 2 | упоминается | — |
| `6006` | [BuildStationRequest](requests.md#buildstationrequest) | Request | клиент → сервер (по имени) |  | 2 | — | — |
| `124` | [ButtonIDModule](modules.md#buttonidmodule) | Module | вложенный модуль (внутри других пакетов) |  | 1 | — | — |
| `2280` | [CameraLockToCoordinatesCommand](commands.md#cameralocktocoordinatescommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `2281` | [CameraLockToHeroCommand](commands.md#cameralocktoherocommand) | Command | сервер → клиент (по имени) |  | 0 | — | — |
| `2282` | [CameraLockToShipCommand](commands.md#cameralocktoshipcommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `18730` | [CannonAttackCommand](commands.md#cannonattackcommand) | Command | сервер → клиент (наблюдалось) |  | 4 | разбирает | 0 / 107 |
| `-27749` | [CannonUnstableModuleModule](modules.md#cannonunstablemodulemodule) | Module | вложенный модуль (внутри других пакетов) | UnstableModuleModule | 3 | — | — |
| `-1518` | [CaptainActionRequest](requests.md#captainactionrequest) | Request | клиент → сервер (по имени) |  | 4 | — | — |
| `-6772` | [CaptainCommand](commands.md#captaincommand) | Command | сервер → клиент (по имени) |  | 9 | — | — |
| `32517` | [CaptainDismissBackCommand](commands.md#captaindismissbackcommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `-11894` | [CaptainGetResourcesBackCommand](commands.md#captaingetresourcesbackcommand) | Command | сервер → клиент (наблюдалось) |  | 2 | — | 0 / 32 |
| `-20988` | [CaptainPerkCommand](commands.md#captainperkcommand) | Command | сервер → клиент (по имени) |  | 7 | — | — |
| `-13624` | [CaptainPerkUpgradLevelCommand](commands.md#captainperkupgradlevelcommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `1688` | [CaptainPerkUpgradLevelCostCommand](commands.md#captainperkupgradlevelcostcommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `14033` | [CaptainRosterListCommand](commands.md#captainrosterlistcommand) | Command | сервер → клиент (наблюдалось) |  | 1 | — | 0 / 32 |
| `-24658` | [CaptainUpdateActiveBackCommand](commands.md#captainupdateactivebackcommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `30396` | [CaptainUpgradPerkBackCommand](commands.md#captainupgradperkbackcommand) | Command | сервер → клиент (по имени) |  | 5 | — | — |
| `11432` | [CaptchaBoxModule](modules.md#captchaboxmodule) | Module | вложенный модуль (внутри других пакетов) |  | 2 | — | — |
| `-24836` | [CaptchaCollectRequest](requests.md#captchacollectrequest) | Request | клиент → сервер (по имени) |  | 1 | создаёт разбирает | — |
| `-23903` | [CaptchaExplodeCommand](commands.md#captchaexplodecommand) | Command | сервер → клиент (по имени) |  | 0 | разбирает | — |
| `-29570` | [CaptchaResolvedCommand](commands.md#captcharesolvedcommand) | Command | сервер → клиент (по имени) |  | 0 | разбирает | — |
| `-6782` | [CaptchaTriggerCommand](commands.md#captchatriggercommand) | Command | сервер → клиент (по имени) |  | 8 | разбирает | — |
| `22847` | [CCAbstractRangeModule](modules.md#ccabstractrangemodule) | Module | вложенный модуль (внутри других пакетов) |  | 0 | — | — |
| `-27632` | [CCAttributeModule](modules.md#ccattributemodule) | Module | вложенный модуль (внутри других пакетов) |  | 5 | — | — |
| `10199` | [CCBooleanRangeModule](modules.md#ccbooleanrangemodule) | Module | вложенный модуль (внутри других пакетов) | CCAbstractRangeModule | 1 | — | — |
| `-17251` | [CCBooleanValueModule](modules.md#ccbooleanvaluemodule) | Module | вложенный модуль (внутри других пакетов) | CCValueModule | 2 | — | — |
| `6109` | [CCCooldownValueModule](modules.md#cccooldownvaluemodule) | Module | вложенный модуль (внутри других пакетов) | CCValueModule | 2 | — | — |
| `-5767` | [CCDateRangeModule](modules.md#ccdaterangemodule) | Module | вложенный модуль (внутри других пакетов) | CCAbstractRangeModule | 3 | — | — |
| `-29601` | [CCDateValueModule](modules.md#ccdatevaluemodule) | Module | вложенный модуль (внутри других пакетов) | CCValueModule | 2 | — | — |
| `13544` | [CCInitCommand](commands.md#ccinitcommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `-19424` | [CCInitRequest](requests.md#ccinitrequest) | Request | клиент → сервер (по имени) |  | 0 | — | — |
| `-4756` | [CCIntValueModule](modules.md#ccintvaluemodule) | Module | вложенный модуль (внутри других пакетов) | CCValueModule | 2 | — | — |
| `25403` | [CCItemValueModule](modules.md#ccitemvaluemodule) | Module | вложенный модуль (внутри других пакетов) | CCValueModule | 2 | — | — |
| `19331` | [CCListRangeModule](modules.md#cclistrangemodule) | Module | вложенный модуль (внутри других пакетов) | CCAbstractRangeModule | 2 | — | — |
| `10978` | [CCNumericRangeModule](modules.md#ccnumericrangemodule) | Module | вложенный модуль (внутри других пакетов) | CCAbstractRangeModule | 3 | — | — |
| `7689` | [CCommandModule](modules.md#ccommandmodule) | Module | вложенный модуль (внутри других пакетов) |  | 4 | — | — |
| `13199` | [CCommandRequest](requests.md#ccommandrequest) | Request | клиент → сервер (по имени) |  | 2 | — | — |
| `25346` | [CCQuestValueModule](modules.md#ccquestvaluemodule) | Module | вложенный модуль (внутри других пакетов) | CCValueModule | 2 | — | — |
| `-23805` | [CCRequestAttributeModule](modules.md#ccrequestattributemodule) | Module | вложенный модуль (внутри других пакетов) |  | 3 | — | — |
| `25479` | [CCStringValueModule](modules.md#ccstringvaluemodule) | Module | вложенный модуль (внутри других пакетов) | CCValueModule | 2 | — | — |
| `-25947` | [CCValueModule](modules.md#ccvaluemodule) | Module | вложенный модуль (внутри других пакетов) |  | 1 | — | — |
| `15093` | [ChangeClanDescriptionCommand](commands.md#changeclandescriptioncommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `-6079` | [ChangeClanDescriptionRequest](requests.md#changeclandescriptionrequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `-300` | [ChangeClanFirmaCommand](commands.md#changeclanfirmacommand) | Command | сервер → клиент (по имени) |  | 4 | — | — |
| `-897` | [ChangeClanFirmaRequest](requests.md#changeclanfirmarequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `14542` | [ChangeClanLeaderCommand](commands.md#changeclanleadercommand) | Command | сервер → клиент (по имени) |  | 4 | — | — |
| `32172` | [ChangeClanLeaderRequest](requests.md#changeclanleaderrequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `-21869` | [ChangeClanTaxCommand](commands.md#changeclantaxcommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `24649` | [ChangeClanTaxRequest](requests.md#changeclantaxrequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `-32744` | [ChangeLeaderRequest](requests.md#changeleaderrequest) | Request | клиент → сервер (по имени) |  | 1 | создаёт | — |
| `260` | [ChannelCloseRequest](requests.md#channelcloserequest) | Request | клиент → сервер (наблюдалось) |  | 1 | создаёт | 16 / 0 |
| `-3062` | [ChatAuthenticateUserRequest](requests.md#chatauthenticateuserrequest) | Request | клиент → сервер (наблюдалось) |  | 2 | — | 61 / 0 |
| `3651` | [ChatParamCommand](commands.md#chatparamcommand) | Command | сервер → клиент (наблюдалось) |  | 1 | — | 0 / 32 |
| `14750` | [ChrominUpdateCommand](commands.md#chrominupdatecommand) | Command | сервер → клиент (наблюдалось) |  | 2 | разбирает | 0 / 2 |
| `-14623` | [ClaimUnityClientRewardRequest](requests.md#claimunityclientrewardrequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `-13898` | [ClanAddNewsCommand](commands.md#clanaddnewscommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `-22246` | [ClanAddNewsRequest](requests.md#clanaddnewsrequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `-13628` | [ClanAllInfoCommand](commands.md#clanallinfocommand) | Command | сервер → клиент (по имени) |  | 11 | — | — |
| `19858` | [ClanApplyInfoCommand](commands.md#clanapplyinfocommand) | Command | сервер → клиент (по имени) |  | 7 | — | — |
| `8675` | [ClanApplyInfoListCommand](commands.md#clanapplyinfolistcommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `-7400` | [ClanApplyInfoListRequest](requests.md#clanapplyinfolistrequest) | Request | клиент → сервер (по имени) |  | 0 | — | — |
| `10885` | [ClanBattleStationInfoCommand](commands.md#clanbattlestationinfocommand) | Command | сервер → клиент (по имени) |  | 6 | — | — |
| `20131` | [ClanBattleStationInfoRequest](requests.md#clanbattlestationinforequest) | Request | клиент → сервер (по имени) |  | 0 | — | — |
| `29357` | [ClanDeleteAllMessageCommand](commands.md#clandeleteallmessagecommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `-6309` | [ClanDeleteAllMessageRequest](requests.md#clandeleteallmessagerequest) | Request | клиент → сервер (по имени) |  | 0 | — | — |
| `7792` | [ClanDeleteDiploCommand](commands.md#clandeletediplocommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `17716` | [ClanDeleteDiploRequest](requests.md#clandeletediplorequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `17748` | [ClanDeleteMessageCommand](commands.md#clandeletemessagecommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `24252` | [ClanDeleteMessageRequest](requests.md#clandeletemessagerequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `-9181` | [ClanDeleteOpenDiploCommand](commands.md#clandeleteopendiplocommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `17565` | [ClanDeleteOpenDiploRequest](requests.md#clandeleteopendiplorequest) | Request | клиент → сервер (по имени) |  | 2 | — | — |
| `-8386` | [ClanDeleteRankCommand](commands.md#clandeleterankcommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `-14736` | [ClanDeleteRankRequest](requests.md#clandeleterankrequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `-9274` | [ClanDiploInfoCommand](commands.md#clandiploinfocommand) | Command | сервер → клиент (по имени) |  | 7 | — | — |
| `-29689` | [ClanDiploReqInfoCommand](commands.md#clandiploreqinfocommand) | Command | сервер → клиент (по имени) |  | 7 | — | — |
| `23776` | [ClanEditDiploOfferCommand](commands.md#claneditdiplooffercommand) | Command | сервер → клиент (по имени) |  | 5 | — | — |
| `-11421` | [ClanEditDiploOfferRequest](requests.md#claneditdiploofferrequest) | Request | клиент → сервер (по имени) |  | 2 | — | — |
| `-3162` | [ClanFilterSearchInfoCommand](commands.md#clanfiltersearchinfocommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `20204` | [ClanFilterSearchRequest](requests.md#clanfiltersearchrequest) | Request | клиент → сервер (по имени) |  | 9 | — | — |
| `28095` | [ClanInfoCommand](commands.md#claninfocommand) | Command | сервер → клиент (по имени) |  | 17 | — | — |
| `708` | [ClanListCommand](commands.md#clanlistcommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `-16980` | [ClanListRequest](requests.md#clanlistrequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `15790` | [ClanMemberInfoCommand](commands.md#clanmemberinfocommand) | Command | сервер → клиент (по имени) |  | 9 | — | — |
| `-23066` | [ClanMemberListCommand](commands.md#clanmemberlistcommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `29268` | [ClanMemberListRequest](requests.md#clanmemberlistrequest) | Request | клиент → сервер (по имени) |  | 0 | — | — |
| `3336` | [ClanMemberModule](modules.md#clanmembermodule) | Module | вложенный модуль (внутри других пакетов) |  | 2 | — | — |
| `13298` | [ClanMessageInfoCommand](commands.md#clanmessageinfocommand) | Command | сервер → клиент (по имени) |  | 11 | — | — |
| `-3769` | [ClanMessageListCommand](commands.md#clanmessagelistcommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `-6652` | [ClanMessageListRequest](requests.md#clanmessagelistrequest) | Request | клиент → сервер (по имени) |  | 0 | — | — |
| `20351` | [ClanModule](modules.md#clanmodule) | Module | вложенный модуль (внутри других пакетов) | PlayerAttributeModule | 3 | — | — |
| `4985` | [ClanNameTagInfoCommand](commands.md#clannametaginfocommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `6916` | [ClanNewDiplomacyCommand](commands.md#clannewdiplomacycommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `25342` | [ClanNewDiplomacyRequest](requests.md#clannewdiplomacyrequest) | Request | клиент → сервер (по имени) |  | 6 | — | — |
| `10709` | [ClanNewRankCommand](commands.md#clannewrankcommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `8149` | [ClanNewRankRequest](requests.md#clannewrankrequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `2294` | [ClanNewsInfoCommand](commands.md#clannewsinfocommand) | Command | сервер → клиент (по имени) |  | 8 | — | — |
| `-20396` | [ClanNewsListCommand](commands.md#clannewslistcommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `-6717` | [ClanNewsListRequest](requests.md#clannewslistrequest) | Request | клиент → сервер (по имени) |  | 0 | — | — |
| `-15944` | [ClanRankInfoCommand](commands.md#clanrankinfocommand) | Command | сервер → клиент (по имени) |  | 4 | — | — |
| `31839` | [ClanRankListCommand](commands.md#clanranklistcommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `29205` | [ClanRankListRequest](requests.md#clanranklistrequest) | Request | клиент → сервер (по имени) |  | 0 | — | — |
| `29031` | [ClanRelationChangedCommand](commands.md#clanrelationchangedcommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `7010` | [ClanRelationModule](modules.md#clanrelationmodule) | Module | вложенный модуль (внутри других пакетов) |  | 1 | упоминается | — |
| `-28960` | [ClanReportAdminCommand](commands.md#clanreportadmincommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `-8342` | [ClanReportAdminRequest](requests.md#clanreportadminrequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `-23833` | [ClanSearchNameTagCommand](commands.md#clansearchnametagcommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `28763` | [ClanSearchNameTagRequest](requests.md#clansearchnametagrequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `-8229` | [ClanSendAllMessageCommand](commands.md#clansendallmessagecommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `10619` | [ClanSendAllMessageRequest](requests.md#clansendallmessagerequest) | Request | клиент → сервер (по имени) |  | 2 | — | — |
| `-6015` | [ClanSendMessageCommand](commands.md#clansendmessagecommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `18620` | [ClanSendMessageRequest](requests.md#clansendmessagerequest) | Request | клиент → сервер (по имени) |  | 3 | — | — |
| `4444` | [ClanTagChangedCommand](commands.md#clantagchangedcommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `-22213` | [ClanTaxInfoCommand](commands.md#clantaxinfocommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `5795` | [ClanTaxLogCommand](commands.md#clantaxlogcommand) | Command | сервер → клиент (по имени) |  | 7 | — | — |
| `32747` | [ClanTestCommand](commands.md#clantestcommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `-9629` | [ClearClanCommand](commands.md#clearclancommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `17315` | [ClearMarkersCommand](commands.md#clearmarkerscommand) | Command | сервер → клиент (по имени) |  | 0 | — | — |
| `245` | [ClientLoggedInCommand](commands.md#clientloggedincommand) | Command | сервер → клиент (по имени) |  | 0 | — | — |
| `-2460` | [CloakDeviceActivityModule](modules.md#cloakdeviceactivitymodule) | Module | вложенный модуль (внутри других пакетов) | PlayerAttributeModule | 2 | разбирает | — |
| `26` | [CollectBoxRequest](requests.md#collectboxrequest) | Request | клиент → сервер (наблюдалось) |  | 5 | создаёт | 96 / 0 |
| `250` | [CollectionBeamStartCommand](commands.md#collectionbeamstartcommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `251` | [CollectionBeamStopCommand](commands.md#collectionbeamstopcommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `-29513` | [CombatMusicCommand](commands.md#combatmusiccommand) | Command | сервер → клиент (наблюдалось) |  | 1 | — | 0 / 7 |
| `11` | [CombatStateCommand](commands.md#combatstatecommand) | Command | сервер → клиент (наблюдалось) |  | 1 | — | 0 / 56 |
| `13293` | [CommandCenterDontShowInfoCommand](commands.md#commandcenterdontshowinfocommand) | Command | сервер → клиент (наблюдалось) |  | 1 | — | 0 / 46 |
| `262` | [CommandCenterGetDontShowRequest](requests.md#commandcentergetdontshowrequest) | Request | клиент → сервер (наблюдалось) |  | 0 | упоминается | 46 / 0 |
| `26457` | [CommandCenterInfoCommand](commands.md#commandcenterinfocommand) | Command | сервер → клиент (наблюдалось) |  | 1 | — | 0 / 14 |
| `26492` | [CommandCenterNewsClickedRequest](requests.md#commandcenternewsclickedrequest) | Request | клиент → сервер (наблюдалось) |  | 2 | — | 38 / 0 |
| `-11056` | [CommandCenterNewsInfoRequest](requests.md#commandcenternewsinforequest) | Request | клиент → сервер (наблюдалось) |  | 1 | — | 14 / 0 |
| `811` | [CommandCenterNewsModule](modules.md#commandcenternewsmodule) | Module | вложенный модуль (внутри других пакетов) |  | 3 | — | — |
| `28680` | [CommandCenterUpdateDontShowRequest](requests.md#commandcenterupdatedontshowrequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `-20537` | [CompanyDateInfoCommand](commands.md#companydateinfocommand) | Command | сервер → клиент (по имени) |  | 6 | — | — |
| `6007` | [CompanyHierarchyInitializationCommand](commands.md#companyhierarchyinitializationcommand) | Command | сервер → клиент (по имени) |  | 5 | — | — |
| `6008` | [CompanyHierarchyRankingModule](modules.md#companyhierarchyrankingmodule) | Module | вложенный модуль (внутри других пакетов) |  | 6 | — | — |
| `6009` | [CompanyHierarchyRequest](requests.md#companyhierarchyrequest) | Request | клиент → сервер (по имени) |  | 0 | — | — |
| `35` | [ConfigChangeRequest](requests.md#configchangerequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `-16708` | [ContactBaseInfoCommand](commands.md#contactbaseinfocommand) | Command | сервер → клиент (по имени) |  | 4 | — | — |
| `6215` | [ContactFriendAcceptTipsCommand](commands.md#contactfriendaccepttipscommand) | Command | сервер → клиент (по имени) |  | 0 | — | — |
| `12114` | [ContactFriendInfoCommand](commands.md#contactfriendinfocommand) | Command | сервер → клиент (по имени) | ContactBaseInfoCommand | 1 | — | — |
| `14600` | [ContactInvitationInfoCommand](commands.md#contactinvitationinfocommand) | Command | сервер → клиент (по имени) | ContactBaseInfoCommand | 1 | — | — |
| `20596` | [ContactListBlockInvitationsModule](modules.md#contactlistblockinvitationsmodule) | Module | вложенный модуль (внутри других пакетов) |  | 1 | — | — |
| `31118` | [ContactListBlockInvitationsTipsCommand](commands.md#contactlistblockinvitationstipscommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `-24525` | [ContactListCommand](commands.md#contactlistcommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `2416` | [ContactListEntryAttributeBaseModule](modules.md#contactlistentryattributebasemodule) | Module | вложенный модуль (внутри других пакетов) |  | 0 | упоминается | — |
| `-16010` | [ContactListEntryAttributeClanModule](modules.md#contactlistentryattributeclanmodule) | Module | вложенный модуль (внутри других пакетов) | ContactListEntryAttributeBaseModule | 2 | — | — |
| `-20015` | [ContactListEntryAttributeClanRelationModule](modules.md#contactlistentryattributeclanrelationmodule) | Module | вложенный модуль (внутри других пакетов) | ContactListEntryAttributeBaseModule | 2 | — | — |
| `-7645` | [ContactListEntryAttributeClanTagModule](modules.md#contactlistentryattributeclantagmodule) | Module | вложенный модуль (внутри других пакетов) | ContactListEntryAttributeBaseModule | 2 | разбирает | — |
| `30100` | [ContactListEntryAttributeCommand](commands.md#contactlistentryattributecommand) | Command | сервер → клиент (наблюдалось) |  | 2 | — | 0 / 19 |
| `-11419` | [ContactListEntryAttributeLevelModule](modules.md#contactlistentryattributelevelmodule) | Module | вложенный модуль (внутри других пакетов) | ContactListEntryAttributeBaseModule | 2 | — | — |
| `25883` | [ContactListEntryAttributeMapModule](modules.md#contactlistentryattributemapmodule) | Module | вложенный модуль (внутри других пакетов) | ContactListEntryAttributeBaseModule | 2 | — | — |
| `13831` | [ContactListEntryAttributeNameModule](modules.md#contactlistentryattributenamemodule) | Module | вложенный модуль (внутри других пакетов) | ContactListEntryAttributeBaseModule | 2 | разбирает | — |
| `15522` | [ContactListEntryAttributeOnlineModule](modules.md#contactlistentryattributeonlinemodule) | Module | вложенный модуль (внутри других пакетов) | ContactListEntryAttributeBaseModule | 2 | разбирает | — |
| `-1463` | [ContactListEntryModule](modules.md#contactlistentrymodule) | Module | вложенный модуль (внутри других пакетов) |  | 2 | упоминается | — |
| `-2813` | [ContactListEntryTypeCommand](commands.md#contactlistentrytypecommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `19630` | [ContactListEntryTypeModule](modules.md#contactlistentrytypemodule) | Module | вложенный модуль (внутри других пакетов) |  | 1 | упоминается | — |
| `-1083` | [ContactListInitializationCommand](commands.md#contactlistinitializationcommand) | Command | сервер → клиент (наблюдалось) |  | 3 | разбирает | 0 / 32 |
| `16728` | [ContactListRemoveContactsCommand](commands.md#contactlistremovecontactscommand) | Command | сервер → клиент (по имени) |  | 1 | разбирает | — |
| `8122` | [ContactListRequest](requests.md#contactlistrequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `25766` | [ContactListSettingsModule](modules.md#contactlistsettingsmodule) | Module | клиент → сервер (наблюдалось) |  | 4 | — | 2 / 0 |
| `-1718` | [ContactListUpdateContactsCommand](commands.md#contactlistupdatecontactscommand) | Command | сервер → клиент (по имени) |  | 1 | разбирает | — |
| `-17191` | [ContactRequest](requests.md#contactrequest) | Request | клиент → сервер (по имени) |  | 3 | — | — |
| `-9976` | [ContactUiUnblockCommand](commands.md#contactuiunblockcommand) | Command | сервер → клиент (по имени) |  | 0 | — | — |
| `30048` | [ConvertResearchPointsCommand](commands.md#convertresearchpointscommand) | Command | сервер → клиент (по имени) |  | 4 | — | — |
| `-6736` | [ConvertResearchPointsRequest](requests.md#convertresearchpointsrequest) | Request | клиент → сервер (по имени) |  | 0 | — | — |
| `91` | [CooldownReachedCommand](commands.md#cooldownreachedcommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `93` | [CooldownStartedCommand](commands.md#cooldownstartedcommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `92` | [CooldownTypeModule](modules.md#cooldowntypemodule) | Module | вложенный модуль (внутри других пакетов) |  | 1 | упоминается | — |
| `4715` | [CountdownStatusCloseWindowCommand](commands.md#countdownstatusclosewindowcommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `4713` | [CountdownStatusCommand](commands.md#countdownstatuscommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `4714` | [CountdownStatusTypeModule](modules.md#countdownstatustypemodule) | Module | вложенный модуль (внутри других пакетов) |  | 1 | — | — |
| `58` | [CPUInfoAimCommand](commands.md#cpuinfoaimcommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `60` | [CPUInfoAutoRocketCommand](commands.md#cpuinfoautorocketcommand) | Command | сервер → клиент (по имени) |  | 1 | разбирает | — |
| `86` | [CPUInfoAutoRocketLauncherCommand](commands.md#cpuinfoautorocketlaunchercommand) | Command | сервер → клиент (по имени) |  | 1 | разбирает | — |
| `59` | [CPUInfoCloakCommand](commands.md#cpuinfocloakcommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `57` | [CPUInfoHomeJumpCommand](commands.md#cpuinfohomejumpcommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `62` | [CPUInfoTradeDroneCommand](commands.md#cpuinfotradedronecommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `-14768` | [CPUInitializationCommand](commands.md#cpuinitializationcommand) | Command | сервер → клиент (наблюдалось) |  | 2 | разбирает | 0 / 54 |
| `2922` | [CreateMinimapMark](other.md#createminimapmark) | other | не определено (нет в записях, имя не говорит) |  | 9 | — | — |
| `220` | [CTBBeaconCapturedCommand](commands.md#ctbbeaconcapturedcommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `222` | [CTBBeaconPositionCommand](commands.md#ctbbeaconpositioncommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `221` | [CTBBeaconReleasedCommand](commands.md#ctbbeaconreleasedcommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `219` | [CTBMatchStateCommand](commands.md#ctbmatchstatecommand) | Command | сервер → клиент (наблюдалось) |  | 1 | — | 0 / 40 |
| `218` | [CTBScoreUpdateCommand](commands.md#ctbscoreupdatecommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `198` | [CTBSetHomeZonesCommand](commands.md#ctbsethomezonescommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `22519` | [Curcubitor2019Command](commands.md#curcubitor2019command) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `-14560` | [Curcubitor2019TimeUpdateCommand](commands.md#curcubitor2019timeupdatecommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `16700` | [DailyLoginClaimTodayCommand](commands.md#dailyloginclaimtodaycommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `-16092` | [DailyLoginClaimTodayRequest](requests.md#dailyloginclaimtodayrequest) | Request | клиент → сервер (по имени) |  | 0 | — | — |
| `-8451` | [DailyLoginRewardDayCommand](commands.md#dailyloginrewarddaycommand) | Command | сервер → клиент (по имени) |  | 5 | — | — |
| `-15926` | [DailyLoginRewardDayRequest](requests.md#dailyloginrewarddayrequest) | Request | клиент → сервер (по имени) |  | 0 | — | — |
| `151` | [DebuggingServerShipPositionCommand](commands.md#debuggingservershippositioncommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `6010` | [DeflectorShieldStatusChangeRequest](requests.md#deflectorshieldstatuschangerequest) | Request | клиент → сервер (по имени) |  | 2 | — | — |
| `-30775` | [DelClanCommand](commands.md#delclancommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `-5763` | [DelClanRequest](requests.md#delclanrequest) | Request | клиент → сервер (по имени) |  | 0 | — | — |
| `-26631` | [DeleteClanApplyCommand](commands.md#deleteclanapplycommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `-26876` | [DeleteClanApplyRequest](requests.md#deleteclanapplyrequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `17210` | [DeleteClanCommand](commands.md#deleteclancommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `-13089` | [DeleteClanMemberCommand](commands.md#deleteclanmembercommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `-21623` | [DeleteClanMemberRequest](requests.md#deleteclanmemberrequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `12085` | [DeleteClanRequest](requests.md#deleteclanrequest) | Request | клиент → сервер (по имени) |  | 0 | — | — |
| `30790` | [DeleteMyRankCommand](commands.md#deletemyrankcommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `-13617` | [DeleteMyRankRequest](requests.md#deletemyrankrequest) | Request | клиент → сервер (по имени) |  | 0 | — | — |
| `22428` | [DesignSetUpdateCommand](commands.md#designsetupdatecommand) | Command | сервер → клиент (наблюдалось) |  | 3 | — | 0 / 15 |
| `259` | [DestructionTypeModule](modules.md#destructiontypemodule) | Module | вложенный модуль (внутри других пакетов) |  | 1 | упоминается | — |
| `8388` | [DiminishingQuestAcceptQuestRequest](requests.md#diminishingquestacceptquestrequest) | Request | клиент → сервер (по имени) |  | 2 | создаёт | — |
| `31610` | [DiminishingQuestAcceptQuestResponse](other.md#diminishingquestacceptquestresponse) | other | не определено (нет в записях, имя не говорит) |  | 2 | разбирает | — |
| `11948` | [DiminishingQuestInitializationCommand](commands.md#diminishingquestinitializationcommand) | Command | сервер → клиент (по имени) |  | 3 | разбирает | — |
| `7453` | [DiminishingQuestRemoveQuestCommand](commands.md#diminishingquestremovequestcommand) | Command | сервер → клиент (по имени) |  | 1 | разбирает | — |
| `-32150` | [DisassemblyRequest](requests.md#disassemblyrequest) | Request | клиент → сервер (по имени) |  | 2 | — | — |
| `-17325` | [DispatchActiveEventCommand](commands.md#dispatchactiveeventcommand) | Command | сервер → клиент (наблюдалось) |  | 1 | — | 0 / 51 |
| `-4840` | [DispatchBuySlotRequest](requests.md#dispatchbuyslotrequest) | Request | клиент → сервер (по имени) |  | 0 | — | — |
| `-29012` | [DispatchCollectGateRewardRequest](requests.md#dispatchcollectgaterewardrequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `6392` | [DispatchCollectRetrieverRequest](requests.md#dispatchcollectretrieverrequest) | Request | клиент → сервер (наблюдалось) |  | 1 | создаёт | 4 / 0 |
| `-10514` | [DispatchGateModule](modules.md#dispatchgatemodule) | Module | вложенный модуль (внутри других пакетов) |  | 3 | — | — |
| `-30414` | [DispatchGetGateListCommand](commands.md#dispatchgetgatelistcommand) | Command | сервер → клиент (наблюдалось) |  | 1 | — | 0 / 2 |
| `22401` | [DispatchGetGateListRequest](requests.md#dispatchgetgatelistrequest) | Request | клиент → сервер (наблюдалось) |  | 0 | — | 4 / 0 |
| `6100` | [DispatchGetRetrieverListCommand](commands.md#dispatchgetretrieverlistcommand) | Command | сервер → клиент (наблюдалось) |  | 2 | разбирает | 0 / 49 |
| `-11227` | [DispatchGetRetrieverListRequest](requests.md#dispatchgetretrieverlistrequest) | Request | клиент → сервер (наблюдалось) |  | 1 | создаёт | 5 / 0 |
| `27604` | [DispatchGetRewardPackageCommand](commands.md#dispatchgetrewardpackagecommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `-12260` | [DispatchGetRewardPackageRequest](requests.md#dispatchgetrewardpackagerequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `17199` | [DispatchInstantCompleteRequest](requests.md#dispatchinstantcompleterequest) | Request | клиент → сервер (по имени) |  | 1 | создаёт | — |
| `30965` | [DispatchLootMessageCommand](commands.md#dispatchlootmessagecommand) | Command | сервер → клиент (наблюдалось) |  | 2 | — | 0 / 4 |
| `-18054` | [DispatchMessageCommand](commands.md#dispatchmessagecommand) | Command | сервер → клиент (наблюдалось) |  | 1 | разбирает | 0 / 10 |
| `-26843` | [DispatchModule](modules.md#dispatchmodule) | Module | вложенный модуль (внутри других пакетов) |  | 3 | упоминается | — |
| `-1213` | [DispatchRewardModule](modules.md#dispatchrewardmodule) | Module | вложенный модуль (внутри других пакетов) | RewardContentModule | 4 | — | — |
| `-25483` | [DispatchSendGateRequest](requests.md#dispatchsendgaterequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `649` | [DispatchSendRetrieverRequest](requests.md#dispatchsendretrieverrequest) | Request | клиент → сервер (наблюдалось) |  | 1 | создаёт | 10 / 0 |
| `-13582` | [DispatchSlotCostCommand](commands.md#dispatchslotcostcommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `-13342` | [DispatchSlotInfoCommand](commands.md#dispatchslotinfocommand) | Command | сервер → клиент (наблюдалось) |  | 2 | разбирает | 0 / 44 |
| `-4818` | [DispatchSlotModule](modules.md#dispatchslotmodule) | Module | вложенный модуль (внутри других пакетов) |  | 2 | — | — |
| `22147` | [DisplayOfferCommand](commands.md#displayoffercommand) | Command | сервер → клиент (наблюдалось) |  | 9 | — | 0 / 5 |
| `270` | [DisplaySettingsModule](modules.md#displaysettingsmodule) | Module | вложенный модуль (внутри других пакетов) |  | 32 | — | — |
| `266` | [DisplaySettingsRequest](requests.md#displaysettingsrequest) | Request | клиент → сервер (наблюдалось) |  | 31 | — | 7 / 0 |
| `-18229` | [DominationFactionInfluenceUpdateCommand](commands.md#dominationfactioninfluenceupdatecommand) | Command | сервер → клиент (по имени) | FactionInfluenceUpdateCommand | 4 | — | — |
| `258` | [DroneFormationAvailableFormationsCommand](commands.md#droneformationavailableformationscommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `257` | [DroneFormationChangeCommand](commands.md#droneformationchangecommand) | Command | сервер → клиент (наблюдалось) |  | 2 | разбирает | 0 / 114 |
| `26346` | [DroneRemovedCommand](commands.md#droneremovedcommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `34` | [DropRequest](requests.md#droprequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `-4392` | [EchoRequest](requests.md#echorequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `-12691` | [EditClanInfoCommand](commands.md#editclaninfocommand) | Command | сервер → клиент (по имени) |  | 4 | — | — |
| `-7468` | [EditClanInfoRequest](requests.md#editclaninforequest) | Request | клиент → сервер (по имени) |  | 7 | — | — |
| `1022` | [EditClanMemberCommand](commands.md#editclanmembercommand) | Command | сервер → клиент (по имени) |  | 4 | — | — |
| `-22260` | [EditClanMemberRequest](requests.md#editclanmemberrequest) | Request | клиент → сервер (по имени) |  | 2 | — | — |
| `-28108` | [EditClanRanksCommand](commands.md#editclanrankscommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `-11055` | [EditClanRanksRequest](requests.md#editclanranksrequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `30283` | [EggTriggerRequest](requests.md#eggtriggerrequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `6011` | [EmergencyRepairRequest](requests.md#emergencyrepairrequest) | Request | клиент → сервер (по имени) |  | 2 | — | — |
| `-2968` | [EmoteActivationCommand](commands.md#emoteactivationcommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `-31753` | [EmperorSibelonBuffRingCommand](commands.md#emperorsibelonbuffringcommand) | Command | сервер → клиент (по имени) |  | 5 | — | — |
| `5625` | [EndEventSummaryScoreCommand](commands.md#endeventsummaryscorecommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `-25898` | [EnergyUpdateCommand](commands.md#energyupdatecommand) | Command | сервер → клиент (наблюдалось) |  | 3 | — | 0 / 34 |
| `-7078` | [EpicFightMessageCommand](commands.md#epicfightmessagecommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `-18688` | [EpicFightMessageModule](modules.md#epicfightmessagemodule) | Module | вложенный модуль (внутри других пакетов) |  | 0 | — | — |
| `22115` | [EpicFightMessageTypeModule](modules.md#epicfightmessagetypemodule) | Module | вложенный модуль (внутри других пакетов) | EpicFightMessageModule | 2 | — | — |
| `-11296` | [EpicNumberedFightMessageTypeModule](modules.md#epicnumberedfightmessagetypemodule) | Module | вложенный модуль (внутри других пакетов) | EpicFightMessageModule | 3 | — | — |
| `-1631` | [EquipAttributeModule](modules.md#equipattributemodule) | Module | вложенный модуль (внутри других пакетов) |  | 5 | — | — |
| `6013` | [EquipModuleRequest](requests.md#equipmodulerequest) | Request | клиент → сервер (по имени) |  | 4 | — | — |
| `6014` | [EquippedModulesModule](modules.md#equippedmodulesmodule) | Module | вложенный модуль (внутри других пакетов) |  | 1 | — | — |
| `26057` | [EquipReadyCommand](commands.md#equipreadycommand) | Command | сервер → клиент (наблюдалось) |  | 1 | — | 0 / 53 |
| `-3295` | [EternalBlacklightBoosterCommand](commands.md#eternalblacklightboostercommand) | Command | сервер → клиент (по имени) |  | 2 | упоминается | — |
| `20090` | [EternalBlacklightBoosterInfoCommand](commands.md#eternalblacklightboosterinfocommand) | Command | сервер → клиент (по имени) |  | 5 | разбирает | — |
| `-8678` | [EternalBlacklightChooseOptionRequest](requests.md#eternalblacklightchooseoptionrequest) | Request | клиент → сервер (по имени) |  | 1 | создаёт | — |
| `11289` | [EternalBlacklightCpuInfoCommand](commands.md#eternalblacklightcpuinfocommand) | Command | сервер → клиент (наблюдалось) |  | 1 | разбирает | 0 / 1 |
| `28445` | [EternalBlacklightInfoCommand](commands.md#eternalblacklightinfocommand) | Command | сервер → клиент (наблюдалось) |  | 3 | разбирает | 0 / 32 |
| `10915` | [EternalBlacklightRankInfoCommand](commands.md#eternalblacklightrankinfocommand) | Command | сервер → клиент (наблюдалось) |  | 2 | — | 0 / 13 |
| `25356` | [EternalBlacklightRankingEventInfoCommand](commands.md#eternalblacklightrankingeventinfocommand) | Command | сервер → клиент (наблюдалось) |  | 3 | — | 0 / 8 |
| `3575` | [EternalBlacklightRankModule](modules.md#eternalblacklightrankmodule) | Module | вложенный модуль (внутри других пакетов) |  | 4 | — | — |
| `6852` | [EternalBlacklightSkillPointInfoCommand](commands.md#eternalblacklightskillpointinfocommand) | Command | сервер → клиент (по имени) |  | 1 | разбирает | — |
| `18162` | [EternalBlacklightWaveInfoCommand](commands.md#eternalblacklightwaveinfocommand) | Command | сервер → клиент (по имени) |  | 2 | разбирает | — |
| `11912` | [EternalGateBoosterCommand](commands.md#eternalgateboostercommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `11901` | [EternalGateBoosterInfoCommand](commands.md#eternalgateboosterinfocommand) | Command | сервер → клиент (по имени) |  | 5 | — | — |
| `13951` | [EternalGateChooseOptionRequest](requests.md#eternalgatechooseoptionrequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `-31929` | [EternalGateInfoCommand](commands.md#eternalgateinfocommand) | Command | сервер → клиент (по имени) |  | 5 | — | — |
| `-20211` | [EternalGateKeyInfoCommand](commands.md#eternalgatekeyinfocommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `-10558` | [EternalGateRankInfoCommand](commands.md#eternalgaterankinfocommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `26469` | [EternalGateRankModule](modules.md#eternalgaterankmodule) | Module | вложенный модуль (внутри других пакетов) |  | 4 | — | — |
| `22682` | [EternalGateSelectionCommand](commands.md#eternalgateselectioncommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `-27697` | [EternalGateSkillPointInfoCommand](commands.md#eternalgateskillpointinfocommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `-20851` | [EternalGateWaveInfoCommand](commands.md#eternalgatewaveinfocommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `-10196` | [EventActivationAttributeModule](modules.md#eventactivationattributemodule) | Module | вложенный модуль (внутри других пакетов) |  | 0 | — | — |
| `16513` | [EventActivationFactionAttributeModule](modules.md#eventactivationfactionattributemodule) | Module | вложенный модуль (внутри других пакетов) | EventActivationAttributeModule | 2 | — | — |
| `-12535` | [EventActivationIntegerAttributeModule](modules.md#eventactivationintegerattributemodule) | Module | вложенный модуль (внутри других пакетов) | EventActivationAttributeModule | 2 | — | — |
| `-26602` | [EventActivationMapExchangeAttributeModule](modules.md#eventactivationmapexchangeattributemodule) | Module | вложенный модуль (внутри других пакетов) | EventActivationAttributeModule | 3 | — | — |
| `2211` | [EventActivationStateCommand](commands.md#eventactivationstatecommand) | Command | сервер → клиент (наблюдалось) |  | 3 | — | 0 / 42 |
| `29679` | [EventANewHopeActionCommand](commands.md#eventanewhopeactioncommand) | Command | сервер → клиент (по имени) |  | 9 | — | — |
| `-16177` | [EventANewHopeActionRequest](requests.md#eventanewhopeactionrequest) | Request | клиент → сервер (по имени) |  | 3 | — | — |
| `-12120` | [EventANewHopeContributorCommand](commands.md#eventanewhopecontributorcommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `25579` | [EventANewHopeContributorListCommand](commands.md#eventanewhopecontributorlistcommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `-12841` | [EventANewHopeQuestCommand](commands.md#eventanewhopequestcommand) | Command | сервер → клиент (по имени) |  | 4 | — | — |
| `-13957` | [EventANewHopeStatusCommand](commands.md#eventanewhopestatuscommand) | Command | сервер → клиент (по имени) |  | 0 | — | — |
| `-31399` | [EventCommand](commands.md#eventcommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `-29011` | [EventLootShowCommand](commands.md#eventlootshowcommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `2038` | [EventModule](modules.md#eventmodule) | Module | вложенный модуль (внутри других пакетов) |  | 4 | — | — |
| `-19060` | [EventPaymentActorCommand](commands.md#eventpaymentactorcommand) | Command | сервер → клиент (наблюдалось) |  | 6 | — | 0 / 32 |
| `29826` | [EventProgressCollectRequest](requests.md#eventprogresscollectrequest) | Request | клиент → сервер (по имени) |  | 0 | — | — |
| `28934` | [EventProgressInfoCommand](commands.md#eventprogressinfocommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `32321` | [EventProgressResetRequest](requests.md#eventprogressresetrequest) | Request | клиент → сервер (по имени) |  | 0 | — | — |
| `32320` | [EventProgressUpdateCommand](commands.md#eventprogressupdatecommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `-2160` | [EventQuestCompletedCommand](commands.md#eventquestcompletedcommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `-18207` | [EventQuestDefinitionModule](modules.md#eventquestdefinitionmodule) | Module | вложенный модуль (внутри других пакетов) |  | 3 | упоминается | — |
| `24668` | [EventQuestListCommand](commands.md#eventquestlistcommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `10801` | [EventReturnOfHeroActionCommand](commands.md#eventreturnofheroactioncommand) | Command | сервер → клиент (наблюдалось) |  | 10 | — | 0 / 26 |
| `-10003` | [EventReturnOfHeroActionRequest](requests.md#eventreturnofheroactionrequest) | Request | клиент → сервер (по имени) |  | 3 | — | — |
| `32248` | [EventReturnOfHeroContributorCommand](commands.md#eventreturnofherocontributorcommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `-8673` | [EventReturnOfHeroContributorListCommand](commands.md#eventreturnofherocontributorlistcommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `-22667` | [EventReturnOfHeroQuestCommand](commands.md#eventreturnofheroquestcommand) | Command | сервер → клиент (по имени) |  | 4 | — | — |
| `-13054` | [EventReturnOfHeroStatusCommand](commands.md#eventreturnofherostatuscommand) | Command | сервер → клиент (по имени) |  | 0 | — | — |
| `-23086` | [EventRewardConfirmationCommand](commands.md#eventrewardconfirmationcommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `-5893` | [EventSummaryScoreCommand](commands.md#eventsummaryscorecommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `-10710` | [EventUnityClientRewardQuestCommand](commands.md#eventunityclientrewardquestcommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `31783` | [EventUpdateCommand](commands.md#eventupdatecommand) | Command | сервер → клиент (наблюдалось) |  | 3 | — | 0 / 32 |
| `-16541` | [EvoucherHistoryInfoCommand](commands.md#evoucherhistoryinfocommand) | Command | сервер → клиент (по имени) |  | 5 | — | — |
| `-4082` | [EvoucherHistoryListCommand](commands.md#evoucherhistorylistcommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `-1308` | [EvoucherHistoryListRequest](requests.md#evoucherhistorylistrequest) | Request | клиент → сервер (по имени) |  | 0 | — | — |
| `17924` | [ExchangeShopCommand](commands.md#exchangeshopcommand) | Command | сервер → клиент (по имени) |  | 7 | — | — |
| `-30297` | [ExchangeShopRequest](requests.md#exchangeshoprequest) | Request | клиент → сервер (по имени) |  | 4 | — | — |
| `-3220` | [ExchangesShopItem](other.md#exchangesshopitem) | other | не определено (нет в записях, имя не говорит) |  | 7 | — | — |
| `19039` | [ExpeditionActivateShipRequest](requests.md#expeditionactivateshiprequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `-7989` | [ExpeditionBackRequest](requests.md#expeditionbackrequest) | Request | клиент → сервер (по имени) |  | 0 | — | — |
| `-4078` | [ExpeditionBuyTicketCommand](commands.md#expeditionbuyticketcommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `-31936` | [ExpeditionBuyTicketRequest](requests.md#expeditionbuyticketrequest) | Request | клиент → сервер (по имени) |  | 0 | — | — |
| `9612` | [ExpeditionClearanceTimeCommand](commands.md#expeditionclearancetimecommand) | Command | сервер → клиент (по имени) |  | 5 | — | — |
| `1486` | [ExpeditionInfoCommand](commands.md#expeditioninfocommand) | Command | сервер → клиент (по имени) |  | 15 | — | — |
| `8124` | [ExpeditionInfoRequest](requests.md#expeditioninforequest) | Request | клиент → сервер (по имени) |  | 0 | — | — |
| `24052` | [ExpeditionJumpLevelInfoCommand](commands.md#expeditionjumplevelinfocommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `5565` | [ExpeditionJumpTargetLevelCommand](commands.md#expeditionjumptargetlevelcommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `-21727` | [ExpeditionJumpTargetLevelRequest](requests.md#expeditionjumptargetlevelrequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `-30193` | [ExpeditionRankUserInfoCommand](commands.md#expeditionrankuserinfocommand) | Command | сервер → клиент (по имени) |  | 5 | — | — |
| `-17178` | [ExpeditionResetRequest](requests.md#expeditionresetrequest) | Request | клиент → сервер (по имени) |  | 0 | — | — |
| `-7477` | [ExpeditionRewardCommand](commands.md#expeditionrewardcommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `-9684` | [ExpeditionSelectedShipListCommand](commands.md#expeditionselectedshiplistcommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `13893` | [ExpeditionSelectShipCommand](commands.md#expeditionselectshipcommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `-28094` | [ExpeditionSelectShipRequest](requests.md#expeditionselectshiprequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `-24404` | [ExpeditionShipCommand](commands.md#expeditionshipcommand) | Command | сервер → клиент (по имени) |  | 14 | — | — |
| `13721` | [ExpeditionShipListCommand](commands.md#expeditionshiplistcommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `-17331` | [ExpeditionShipListRequest](requests.md#expeditionshiplistrequest) | Request | клиент → сервер (по имени) |  | 0 | — | — |
| `-5642` | [ExpeditionShowUiCommand](commands.md#expeditionshowuicommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `28780` | [ExpeditionStartInstanceCommand](commands.md#expeditionstartinstancecommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `56` | [ExtraInfoCommand](commands.md#extrainfocommand) | Command | сервер → клиент (по имени) |  | 13 | — | — |
| `25325` | [FactionInfluenceUpdateCommand](commands.md#factioninfluenceupdatecommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `9999` | [FactionModule](modules.md#factionmodule) | Module | вложенный модуль (внутри других пакетов) | PlayerAttributeModule | 2 | — | — |
| `9667` | [FactionScoreModule](modules.md#factionscoremodule) | Module | вложенный модуль (внутри других пакетов) |  | 2 | — | — |
| `29143` | [FightActivityModule](modules.md#fightactivitymodule) | Module | вложенный модуль (внутри других пакетов) | PlayerAttributeModule | 2 | — | — |
| `-10184` | [FollowRequest](requests.md#followrequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `17704` | [FoundClanCommand](commands.md#foundclancommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `-1800` | [FoundClanRequest](requests.md#foundclanrequest) | Request | клиент → сервер (по имени) |  | 3 | — | — |
| `28256` | [FrozenLabyrinthInfoCommand](commands.md#frozenlabyrinthinfocommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `-6943` | [FrozenLabyrinthKeyInfoCommand](commands.md#frozenlabyrinthkeyinfocommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `-8577` | [FrozenLabyrinthRankInfoCommand](commands.md#frozenlabyrinthrankinfocommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `32075` | [FrozenLabyrinthRankModule](modules.md#frozenlabyrinthrankmodule) | Module | вложенный модуль (внутри других пакетов) |  | 4 | — | — |
| `-17725` | [FrozenLabyrinthSynkInfoCommand](commands.md#frozenlabyrinthsynkinfocommand) | Command | сервер → клиент (по имени) |  | 4 | — | — |
| `-15933` | [FrozenLabyrinthTimeInfoCommand](commands.md#frozenlabyrinthtimeinfocommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `27827` | [FrozenLabyrinthTopRankerInfoCommand](commands.md#frozenlabyrinthtoprankerinfocommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `2487` | [GalaxyGateBuilderBatteryItemModule](modules.md#galaxygatebuilderbatteryitemmodule) | Module | вложенный модуль (внутри других пакетов) | GalaxyGateBuilderLootItemModule | 2 | — | — |
| `4129` | [GalaxyGateBuilderBonusGGRewardModule](modules.md#galaxygatebuilderbonusggrewardmodule) | Module | вложенный модуль (внутри других пакетов) |  | 4 | — | — |
| `17816` | [GalaxyGateBuilderBuyLifeCommand](commands.md#galaxygatebuilderbuylifecommand) | Command | сервер → клиент (по имени) |  | 8 | разбирает | — |
| `12899` | [GalaxyGateBuilderBuyLifeRequest](requests.md#galaxygatebuilderbuyliferequest) | Request | клиент → сервер (по имени) |  | 1 | создаёт | — |
| `7562` | [GalaxyGateBuilderGateCompleteCommand](commands.md#galaxygatebuildergatecompletecommand) | Command | сервер → клиент (по имени) |  | 2 | разбирает | — |
| `-10508` | [GalaxyGateBuilderGateLifeLostCommand](commands.md#galaxygatebuildergatelifelostcommand) | Command | сервер → клиент (по имени) |  | 2 | разбирает | — |
| `14099` | [GalaxyGateBuilderGateModule](modules.md#galaxygatebuildergatemodule) | Module | вложенный модуль (внутри других пакетов) |  | 12 | упоминается | — |
| `30382` | [GalaxyGateBuilderGateWaveUpdateCommand](commands.md#galaxygatebuildergatewaveupdatecommand) | Command | сервер → клиент (по имени) |  | 2 | разбирает | — |
| `16605` | [GalaxyGateBuilderGetGatePartsCommand](commands.md#galaxygatebuildergetgatepartscommand) | Command | сервер → клиент (наблюдалось) |  | 3 | разбирает | 0 / 28 |
| `-23671` | [GalaxyGateBuilderGetGatePartsRequest](requests.md#galaxygatebuildergetgatepartsrequest) | Request | клиент → сервер (наблюдалось) |  | 1 | создаёт | 28 / 0 |
| `24186` | [GalaxyGateBuilderInfoCommand](commands.md#galaxygatebuilderinfocommand) | Command | сервер → клиент (наблюдалось) |  | 9 | разбирает | 0 / 14 |
| `11463` | [GalaxyGateBuilderInfoRequest](requests.md#galaxygatebuilderinforequest) | Request | клиент → сервер (наблюдалось) |  | 0 | создаёт | 14 / 0 |
| `8293` | [GalaxyGateBuilderItemModule](modules.md#galaxygatebuilderitemmodule) | Module | вложенный модуль (внутри других пакетов) |  | 2 | — | — |
| `-27212` | [GalaxyGateBuilderLootItemModule](modules.md#galaxygatebuilderlootitemmodule) | Module | вложенный модуль (внутри других пакетов) | GalaxyGateBuilderItemModule | 6 | — | — |
| `-26669` | [GalaxyGateBuilderMultiEnergyCommand](commands.md#galaxygatebuildermultienergycommand) | Command | сервер → клиент (наблюдалось) |  | 8 | разбирает | 0 / 22 |
| `23672` | [GalaxyGateBuilderMultiEnergyRequest](requests.md#galaxygatebuildermultienergyrequest) | Request | клиент → сервер (наблюдалось) |  | 3 | создаёт | 22 / 0 |
| `-18319` | [GalaxyGateBuilderMultiGateProgressModule](modules.md#galaxygatebuildermultigateprogressmodule) | Module | вложенный модуль (внутри других пакетов) |  | 3 | — | — |
| `-26064` | [GalaxyGateBuilderMultiplierItemModule](modules.md#galaxygatebuildermultiplieritemmodule) | Module | вложенный модуль (внутри других пакетов) | GalaxyGateBuilderItemModule | 2 | — | — |
| `12543` | [GalaxyGateBuilderPartItemModule](modules.md#galaxygatebuilderpartitemmodule) | Module | вложенный модуль (внутри других пакетов) | GalaxyGateBuilderItemModule | 9 | — | — |
| `-25192` | [GalaxyGateBuilderProbabilityModule](modules.md#galaxygatebuilderprobabilitymodule) | Module | вложенный модуль (внутри других пакетов) |  | 2 | — | — |
| `32616` | [GalaxyGateBuilderSaveSpinAmountRequest](requests.md#galaxygatebuildersavespinamountrequest) | Request | клиент → сервер (наблюдалось) |  | 1 | создаёт | 4 / 0 |
| `-6898` | [GalaxyGateBuilderSetupGateCommand](commands.md#galaxygatebuildersetupgatecommand) | Command | сервер → клиент (наблюдалось) |  | 4 | разбирает | 0 / 2 |
| `10463` | [GalaxyGateBuilderSetupGateRequest](requests.md#galaxygatebuildersetupgaterequest) | Request | клиент → сервер (наблюдалось) |  | 1 | создаёт | 2 / 0 |
| `273` | [GameplaySettingsModule](modules.md#gameplaysettingsmodule) | Module | вложенный модуль (внутри других пакетов) |  | 10 | — | — |
| `265` | [GameplaySettingsRequest](requests.md#gameplaysettingsrequest) | Request | клиент → сервер (наблюдалось) |  | 9 | — | 6 / 0 |
| `10155` | [GetNamFIagRequest](requests.md#getnamfiagrequest) | Request | клиент → сервер (по имени) |  | 0 | — | — |
| `10773` | [GetNamFlagCommand](commands.md#getnamflagcommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `23912` | [GroupCloseCommand](commands.md#groupclosecommand) | Command | сервер → клиент (наблюдалось) |  | 0 | разбирает | 0 / 1 |
| `-7909` | [GroupErrorCommand](commands.md#grouperrorcommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `28888` | [GroupInitializationCommand](commands.md#groupinitializationcommand) | Command | сервер → клиент (наблюдалось) |  | 5 | разбирает | 0 / 1 |
| `-10049` | [GroupInvitationBlockToggleRequest](requests.md#groupinvitationblocktogglerequest) | Request | клиент → сервер (по имени) |  | 0 | — | — |
| `3333` | [GroupInvitationRequest](requests.md#groupinvitationrequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `-12192` | [GroupMemberInitializationCommand](commands.md#groupmemberinitializationcommand) | Command | сервер → клиент (по имени) |  | 15 | упоминается | — |
| `32130` | [GroupMemberSelectRequest](requests.md#groupmemberselectrequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `-9296` | [GroupMemberUpdateCommand](commands.md#groupmemberupdatecommand) | Command | сервер → клиент (наблюдалось) |  | 2 | разбирает | 0 / 51 |
| `28125` | [HallOfFameDataCommand](commands.md#halloffamedatacommand) | Command | сервер → клиент (по имени) |  | 6 | — | — |
| `-20502` | [HallOfFameDataListCommand](commands.md#halloffamedatalistcommand) | Command | сервер → клиент (по имени) |  | 4 | — | — |
| `31496` | [HallOfFameDataListRequest](requests.md#halloffamedatalistrequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `32546` | [HallOfFamePages](other.md#halloffamepages) | other | не определено (нет в записях, имя не говорит) |  | 7 | — | — |
| `-22504` | [HallOfFamePagesRequest](requests.md#halloffamepagesrequest) | Request | клиент → сервер (по имени) |  | 2 | — | — |
| `-7361` | [HallOfFameRankingPoints](other.md#halloffamerankingpoints) | other | не определено (нет в записях, имя не говорит) |  | 19 | — | — |
| `14817` | [HallOfFameTopDataListCommand](commands.md#halloffametopdatalistcommand) | Command | сервер → клиент (по имени) |  | 5 | — | — |
| `-14189` | [HallOfFameTopRequest](requests.md#halloffametoprequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `-2800` | [HangarDroneEquipmentMsg](other.md#hangardroneequipmentmsg) | other | не определено (нет в записях, имя не говорит) |  | 4 | — | — |
| `21431` | [HangarListRequest](requests.md#hangarlistrequest) | Request | клиент → сервер (наблюдалось) |  | 0 | создаёт | 50 / 0 |
| `-19310` | [HangarPetEquipmentMsg](other.md#hangarpetequipmentmsg) | other | не определено (нет в записях, имя не говорит) |  | 8 | — | — |
| `-25723` | [HangarShipActivateShipCommand](commands.md#hangarshipactivateshipcommand) | Command | сервер → клиент (по имени) |  | 4 | — | — |
| `9166` | [HangarShipActivateShipRequest](requests.md#hangarshipactivateshiprequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `-25256` | [HangarShipAutoBuyCpuAmmoCommand](commands.md#hangarshipautobuycpuammocommand) | Command | сервер → клиент (по имени) |  | 4 | — | — |
| `28127` | [HangarShipAutoBuyCpuAmmoRequest](requests.md#hangarshipautobuycpuammorequest) | Request | клиент → сервер (по имени) |  | 2 | — | — |
| `28648` | [HangarShipBriefCommand](commands.md#hangarshipbriefcommand) | Command | сервер → клиент (по имени) |  | 4 | упоминается | — |
| `10795` | [HangarShipChangeShipModelCommand](commands.md#hangarshipchangeshipmodelcommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `16175` | [HangarShipChangeShipModelRequest](requests.md#hangarshipchangeshipmodelrequest) | Request | клиент → сервер (по имени) |  | 2 | — | — |
| `-26032` | [HangarShipClearConfigCommand](commands.md#hangarshipclearconfigcommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `-17445` | [HangarShipClearConfigRequest](requests.md#hangarshipclearconfigrequest) | Request | клиент → сервер (по имени) |  | 3 | — | — |
| `-21504` | [HangarShipDetailCommand](commands.md#hangarshipdetailcommand) | Command | сервер → клиент (по имени) |  | 20 | — | — |
| `29463` | [HangarShipDetailRequest](requests.md#hangarshipdetailrequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `7751` | [HangarShipDroneView](other.md#hangarshipdroneview) | other | не определено (нет в записях, имя не говорит) |  | 8 | — | — |
| `20640` | [HangarShipEquipmentCommand](commands.md#hangarshipequipmentcommand) | Command | сервер → клиент (наблюдалось) |  | 9 | разбирает | 0 / 59 |
| `-13158` | [HangarShipEquipmentInventoryItem](other.md#hangarshipequipmentinventoryitem) | other | не определено (нет в записях, имя не говорит) |  | 24 | упоминается | — |
| `-22767` | [HangarShipEquipmentMsg](other.md#hangarshipequipmentmsg) | other | не определено (нет в записях, имя не говорит) |  | 13 | — | — |
| `13275` | [HangarShipEquipmentRequest](requests.md#hangarshipequipmentrequest) | Request | клиент → сервер (наблюдалось) |  | 1 | создаёт | 50 / 0 |
| `14267` | [HangarShipFavouriteCommand](commands.md#hangarshipfavouritecommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `-7486` | [HangarShipFavouriteRequest](requests.md#hangarshipfavouriterequest) | Request | клиент → сервер (по имени) |  | 2 | — | — |
| `-31897` | [HangarShipImportConfigCommand](commands.md#hangarshipimportconfigcommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `-7655` | [HangarShipImportConfigRequest](requests.md#hangarshipimportconfigrequest) | Request | клиент → сервер (по имени) |  | 2 | — | — |
| `29222` | [HangarShipLoadConfigCommand](commands.md#hangarshiploadconfigcommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `11355` | [HangarShipLoadConfigRequest](requests.md#hangarshiploadconfigrequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `2700` | [HangarShipMoveItemsCommand](commands.md#hangarshipmoveitemscommand) | Command | сервер → клиент (наблюдалось) |  | 2 | разбирает | 0 / 15 |
| `-7039` | [HangarShipMoveItemsRequest](requests.md#hangarshipmoveitemsrequest) | Request | клиент → сервер (наблюдалось) |  | 8 | создаёт | 15 / 0 |
| `-31531` | [HangarShipPetView](other.md#hangarshippetview) | other | не определено (нет в записях, имя не говорит) |  | 25 | — | — |
| `17453` | [HangarShipRenamePetCommand](commands.md#hangarshiprenamepetcommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `-10221` | [HangarShipRenamePetRequest](requests.md#hangarshiprenamepetrequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `-23954` | [HangarShipRepairDroneCommand](commands.md#hangarshiprepairdronecommand) | Command | сервер → клиент (по имени) |  | 8 | — | — |
| `-22125` | [HangarShipRepairDroneRequest](requests.md#hangarshiprepairdronerequest) | Request | клиент → сервер (по имени) |  | 2 | — | — |
| `-28291` | [HangarShipRepairModuleCommand](commands.md#hangarshiprepairmodulecommand) | Command | сервер → клиент (по имени) |  | 5 | — | — |
| `-29982` | [HangarShipRepairModuleRequest](requests.md#hangarshiprepairmodulerequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `-11364` | [HangarShipSaveConfigCommand](commands.md#hangarshipsaveconfigcommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `-28531` | [HangarShipSaveConfigRequest](requests.md#hangarshipsaveconfigrequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `-29480` | [HangarShipsCommand](commands.md#hangarshipscommand) | Command | сервер → клиент (наблюдалось) |  | 5 | разбирает | 0 / 50 |
| `-3562` | [HangarShipSellDroneCommand](commands.md#hangarshipselldronecommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `-19292` | [HangarShipSellDroneRequest](requests.md#hangarshipselldronerequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `-30625` | [HangarShipSellItemCommand](commands.md#hangarshipsellitemcommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `-20653` | [HangarShipSellItemRequest](requests.md#hangarshipsellitemrequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `-6461` | [HangarShipUnlockSlotCommand](commands.md#hangarshipunlockslotcommand) | Command | сервер → клиент (по имени) |  | 7 | — | — |
| `4761` | [HangarShipUnlockSlotRequest](requests.md#hangarshipunlockslotrequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `94` | [HarvestRequest](requests.md#harvestrequest) | Request | клиент → сервер (по имени) |  | 1 | создаёт | — |
| `7779` | [HealBeamCommand](commands.md#healbeamcommand) | Command | сервер → клиент (по имени) |  | 4 | — | — |
| `31` | [HealCommand](commands.md#healcommand) | Command | сервер → клиент (по имени) |  | 5 | — | — |
| `25484` | [HealthModule](modules.md#healthmodule) | Module | вложенный модуль (внутри других пакетов) | PlayerAttributeModule | 7 | разбирает | — |
| `287` | [HellstormAttackCommand](commands.md#hellstormattackcommand) | Command | сервер → клиент (наблюдалось) |  | 5 | упоминается | 0 / 113 |
| `29` | [HeroMoveCommand](commands.md#heromovecommand) | Command | сервер → клиент (наблюдалось) |  | 2 | упоминается | 0 / 7 |
| `29705` | [HighlightTypeModule](modules.md#highlighttypemodule) | Module | вложенный модуль (внутри других пакетов) |  | 1 | — | — |
| `-213` | [HintModule](modules.md#hintmodule) | Module | вложенный модуль (внутри других пакетов) |  | 2 | — | — |
| `-24694` | [HintWindowAddComand](other.md#hintwindowaddcomand) | other | сервер → клиент (наблюдалось) |  | 6 | — | 0 / 2 |
| `25283` | [HintWindowClosedRequest](requests.md#hintwindowclosedrequest) | Request | клиент → сервер (наблюдалось) |  | 2 | — | 2 / 0 |
| `-5753` | [HintWindowListInitCommand](commands.md#hintwindowlistinitcommand) | Command | сервер → клиент (наблюдалось) |  | 1 | — | 0 / 40 |
| `-6191` | [HintWindowModule](modules.md#hintwindowmodule) | Module | вложенный модуль (внутри других пакетов) |  | 1 | — | — |
| `1300` | [HitpointInfoCommand](commands.md#hitpointinfocommand) | Command | сервер → клиент (наблюдалось) |  | 4 | разбирает | 0 / 668 |
| `197` | [HuntEventNotificationCommand](commands.md#hunteventnotificationcommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `194` | [HuntEventRankingPointsUpdateCommand](commands.md#hunteventrankingpointsupdatecommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `28809` | [HuntInfoCommand](commands.md#huntinfocommand) | Command | сервер → клиент (по имени) |  | 6 | — | — |
| `-28629` | [HuntRewardCommand](commands.md#huntrewardcommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `2138` | [HuntRewardRequest](requests.md#huntrewardrequest) | Request | клиент → сервер (по имени) |  | 2 | — | — |
| `4712` | [InfiltrationStatusCommand](commands.md#infiltrationstatuscommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `28828` | [InstantRepairAssetInformationModule](modules.md#instantrepairassetinformationmodule) | Module | вложенный модуль (внутри других пакетов) | AssetInformationModule | 2 | — | — |
| `-5266` | [InstantRepairRequest](requests.md#instantrepairrequest) | Request | клиент → сервер (наблюдалось) |  | 1 | создаёт | 1 / 0 |
| `-14887` | [InternalPilotBioRequest](requests.md#internalpilotbiorequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `25265` | [InternalPilotBioUpdateRequest](requests.md#internalpilotbioupdaterequest) | Request | клиент → сервер (по имени) |  | 15 | — | — |
| `20696` | [InternalPilotBioUpdateResultsCommand](commands.md#internalpilotbioupdateresultscommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `7116` | [InternalPilotBioUpdateStatusRequest](requests.md#internalpilotbioupdatestatusrequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `17494` | [InternalPilotBioUpdateUserNameRequest](requests.md#internalpilotbioupdateusernamerequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `13311` | [InternalPilotBioUserProfileCommand](commands.md#internalpilotbiouserprofilecommand) | Command | сервер → клиент (по имени) |  | 32 | — | — |
| `223` | [InvasionEventInitCommand](commands.md#invasioneventinitcommand) | Command | сервер → клиент (по имени) |  | 4 | — | — |
| `-24430` | [InventoryItemAttributeModule](modules.md#inventoryitemattributemodule) | Module | вложенный модуль (внутри других пакетов) |  | 2 | — | — |
| `-28286` | [InventoryItemModifyCommand](commands.md#inventoryitemmodifycommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `-7216` | [InventoryItemModule](modules.md#inventoryitemmodule) | Module | вложенный модуль (внутри других пакетов) |  | 9 | — | — |
| `-18667` | [InventoryItemPack](other.md#inventoryitempack) | other | сервер → клиент (наблюдалось) |  | 1 | упоминается | 0 / 274 |
| `-21857` | [InventoryItemRemovedCommand](commands.md#inventoryitemremovedcommand) | Command | сервер → клиент (наблюдалось) |  | 1 | — | 0 / 1 |
| `-7480` | [InventoryItemSellPack](other.md#inventoryitemsellpack) | other | не определено (нет в записях, имя не говорит) |  | 2 | — | — |
| `6708` | [InventoryItemUpdatedCommand](commands.md#inventoryitemupdatedcommand) | Command | сервер → клиент (наблюдалось) |  | 1 | разбирает | 0 / 1869 |
| `7851` | [InvitationAcceptRequest](requests.md#invitationacceptrequest) | Request | клиент → сервер (по имени) |  | 1 | создаёт | — |
| `-32688` | [InvitationBlockModule](modules.md#invitationblockmodule) | Module | сервер → клиент (наблюдалось) | PlayerAttributeModule | 2 | — | 0 / 32 |
| `-8948` | [InvitationCancelRequest](requests.md#invitationcancelrequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `-29840` | [InvitationCreationRequest](requests.md#invitationcreationrequest) | Request | клиент → сервер (наблюдалось) |  | 1 | создаёт | 3 / 0 |
| `27714` | [InvitationErrorCommand](commands.md#invitationerrorcommand) | Command | сервер → клиент (наблюдалось) |  | 3 | — | 0 / 1 |
| `26587` | [InvitationInitializationCommand](commands.md#invitationinitializationcommand) | Command | сервер → клиент (наблюдалось) |  | 6 | разбирает | 0 / 2 |
| `-8917` | [InvitationModeModule](modules.md#invitationmodemodule) | Module | сервер → клиент (наблюдалось) |  | 1 | создаёт | 0 / 1 |
| `-19458` | [InvitationModeRequest](requests.md#invitationmoderequest) | Request | клиент → сервер (наблюдалось) |  | 1 | создаёт | 1 / 0 |
| `-5934` | [InvitationRejectRequest](requests.md#invitationrejectrequest) | Request | клиент → сервер (по имени) |  | 1 | создаёт | — |
| `22681` | [InvitationRemovalCommand](commands.md#invitationremovalcommand) | Command | сервер → клиент (наблюдалось) |  | 3 | разбирает | 0 / 2 |
| `21392` | [ItemCommand](commands.md#itemcommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `21579` | [JackpotArenaMatchResultCommand](commands.md#jackpotarenamatchresultcommand) | Command | сервер → клиент (по имени) |  | 4 | — | — |
| `-14922` | [JackpotArenaMatchResultModule](modules.md#jackpotarenamatchresultmodule) | Module | вложенный модуль (внутри других пакетов) | ArenaMatchResultModule | 4 | — | — |
| `16138` | [JoinClanCommand](commands.md#joinclancommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `64` | [JumpCPUPowerupStatusCommand](commands.md#jumpcpupowerupstatuscommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `66` | [JumpCPUPriceMappingModule](modules.md#jumpcpupricemappingmodule) | Module | вложенный модуль (внутри других пакетов) |  | 2 | — | — |
| `63` | [JumpCPUSelectCommand](commands.md#jumpcpuselectcommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `37` | [JumpCPUSelectRequest](requests.md#jumpcpuselectrequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `65` | [JumpCPUUpdateCommand](commands.md#jumpcpuupdatecommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `36` | [JumpCPUUpdateRequest](requests.md#jumpcpuupdaterequest) | Request | клиент → сервер (по имени) |  | 0 | — | — |
| `18` | [JumpDeniedCommand](commands.md#jumpdeniedcommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `3389` | [JumpgateCreateCommand](commands.md#jumpgatecreatecommand) | Command | сервер → клиент (наблюдалось) |  | 8 | разбирает | 0 / 155 |
| `-1293` | [JumpGateRemoveCommand](commands.md#jumpgateremovecommand) | Command | сервер → клиент (по имени) |  | 1 | разбирает | — |
| `141` | [JumpGateTypeModule](modules.md#jumpgatetypemodule) | Module | вложенный модуль (внутри других пакетов) |  | 1 | — | — |
| `19` | [JumpInitiatedCommand](commands.md#jumpinitiatedcommand) | Command | сервер → клиент (наблюдалось) |  | 2 | разбирает | 0 / 19 |
| `10` | [JumpRequest](requests.md#jumprequest) | Request | клиент → сервер (наблюдалось) |  | 0 | создаёт | 24 / 0 |
| `20` | [JumpToServerCommand](commands.md#jumptoservercommand) | Command | сервер → клиент (наблюдалось) |  | 0 | упоминается | 0 / 23 |
| `2` | [KeepAlive](other.md#keepalive) | other | клиент → сервер (наблюдалось) |  | 1 | создаёт | 466 / 0 |
| `10244` | [KickMemberRequest](requests.md#kickmemberrequest) | Request | клиент → сервер (по имени) |  | 1 | создаёт | — |
| `253` | [KillScreenOptionModule](modules.md#killscreenoptionmodule) | Module | вложенный модуль (внутри других пакетов) |  | 8 | упоминается | — |
| `254` | [KillScreenOptionTypeModule](modules.md#killscreenoptiontypemodule) | Module | вложенный модуль (внутри других пакетов) |  | 1 | создаёт разбирает | — |
| `252` | [KillScreenPostCommand](commands.md#killscreenpostcommand) | Command | сервер → клиент (наблюдалось) |  | 5 | разбирает | 0 / 3 |
| `255` | [KillScreenRepairRequest](requests.md#killscreenrepairrequest) | Request | клиент → сервер (наблюдалось) |  | 2 | создаёт | 3 / 0 |
| `6777` | [KillScreenUpdateCommand](commands.md#killscreenupdatecommand) | Command | сервер → клиент (по имени) |  | 1 | разбирает | — |
| `-16392` | [KillUiCloseMessageCommand](commands.md#killuiclosemessagecommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `-13445` | [KillUiFullMessageCommand](commands.md#killuifullmessagecommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `-4053` | [KillUiInfoMessageCommand](commands.md#killuiinfomessagecommand) | Command | сервер → клиент (по имени) |  | 6 | — | — |
| `134` | [LabItemModule](modules.md#labitemmodule) | Module | вложенный модуль (внутри других пакетов) |  | 1 | создаёт | — |
| `132` | [LabRefinementRequest](requests.md#labrefinementrequest) | Request | клиент → сервер (наблюдалось) |  | 1 | создаёт | 3 / 0 |
| `135` | [LabUpdateItemCommand](commands.md#labupdateitemcommand) | Command | сервер → клиент (наблюдалось) |  | 1 | разбирает | 0 / 197 |
| `133` | [LabUpdateItemRequest](requests.md#labupdateitemrequest) | Request | клиент → сервер (наблюдалось) |  | 2 | создаёт | 10 / 0 |
| `137` | [LabUpdateRequest](requests.md#labupdaterequest) | Request | клиент → сервер (наблюдалось) |  | 0 | создаёт | 155 / 0 |
| `25566` | [LeaderChangeCommand](commands.md#leaderchangecommand) | Command | сервер → клиент (по имени) |  | 1 | разбирает | — |
| `-26548` | [LeaveClanCommand](commands.md#leaveclancommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `29743` | [LeaveClanRequest](requests.md#leaveclanrequest) | Request | клиент → сервер (по имени) |  | 0 | — | — |
| `-24761` | [LeaveGroupRequest](requests.md#leavegrouprequest) | Request | клиент → сервер (наблюдалось) |  | 0 | создаёт | 1 / 0 |
| `1` | [LegacyModule](modules.md#legacymodule) | Module | оба направления (наблюдалось) |  | 1 | создаёт разбирает | 348 / 36805 |
| `3300` | [LevelModule](modules.md#levelmodule) | Module | вложенный модуль (внутри других пакетов) | PlayerAttributeModule | 2 | разбирает | — |
| `7513` | [LevelUpCommand](commands.md#levelupcommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `216` | [LMBoxCollectionCancelledCommand](commands.md#lmboxcollectioncancelledcommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `210` | [LMCollectAmmunitionCommand](commands.md#lmcollectammunitioncommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `211` | [LMCollectBankingMultiplierCommand](commands.md#lmcollectbankingmultipliercommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `206` | [LMCollectCreditsCommand](commands.md#lmcollectcreditscommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `208` | [LMCollectExperiencePointsCommand](commands.md#lmcollectexperiencepointscommand) | Command | сервер → клиент (по имени) |  | 4 | — | — |
| `209` | [LMCollectHonorPointsCommand](commands.md#lmcollecthonorpointscommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `205` | [LMCollectLogFilesCommand](commands.md#lmcollectlogfilescommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `203` | [LMCollectResourcesCommand](commands.md#lmcollectresourcescommand) | Command | сервер → клиент (наблюдалось) |  | 2 | — | 0 / 7 |
| `207` | [LMCollectUridiumCommand](commands.md#lmcollecturidiumcommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `204` | [LMColletJackpotCommand](commands.md#lmcolletjackpotcommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `201` | [LMDiscountInfoCommand](commands.md#lmdiscountinfocommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `212` | [LMGGEnergyCollectedCommand](commands.md#lmggenergycollectedcommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `217` | [LMInvisibilityDetectorInfoCommand](commands.md#lminvisibilitydetectorinfocommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `213` | [LMItemCollectedCommand](commands.md#lmitemcollectedcommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `199` | [LMJackpotLeftShipsCommand](commands.md#lmjackpotleftshipscommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `214` | [LMLootCollectedCommand](commands.md#lmlootcollectedcommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `215` | [LMMineExplodedCommand](commands.md#lmmineexplodedcommand) | Command | сервер → клиент (по имени) |  | 2 | разбирает | — |
| `-128` | [LocationModule](modules.md#locationmodule) | Module | вложенный модуль (внутри других пакетов) | PlayerAttributeModule | 4 | разбирает | — |
| `30402` | [LockAttributeItemListCommand](commands.md#lockattributeitemlistcommand) | Command | сервер → клиент (наблюдалось) |  | 2 | — | 0 / 33 |
| `30467` | [LockAttributeItemModule](modules.md#lockattributeitemmodule) | Module | вложенный модуль (внутри других пакетов) |  | 9 | — | — |
| `-6494` | [LockAttributeItemRerollCommand](commands.md#lockattributeitemrerollcommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `31658` | [LockAttributeItemRerollRequest](requests.md#lockattributeitemrerollrequest) | Request | клиент → сервер (по имени) |  | 2 | — | — |
| `-2152` | [LogbookDataCommand](commands.md#logbookdatacommand) | Command | сервер → клиент (по имени) |  | 7 | — | — |
| `-12179` | [LogbookDataListCommand](commands.md#logbookdatalistcommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `-12573` | [LogbookDataListRequest](requests.md#logbookdatalistrequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `-7317` | [LogBoxInformationRequest](requests.md#logboxinformationrequest) | Request | клиент → сервер (по имени) |  | 9 | — | — |
| `61` | [LoginErrorCommand](commands.md#loginerrorcommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `-7271` | [LoginInitClanCommand](commands.md#logininitclancommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `-32454` | [LoginInitClanRequest](requests.md#logininitclanrequest) | Request | клиент → сервер (по имени) |  | 0 | — | — |
| `-1828` | [LoginInitMyApplyCommand](commands.md#logininitmyapplycommand) | Command | сервер → клиент (по имени) |  | 4 | — | — |
| `7` | [LoginRequest](requests.md#loginrequest) | Request | клиент → сервер (наблюдалось) |  | 6 | создаёт разбирает | 33 / 0 |
| `1808` | [LoginResponse](other.md#loginresponse) | other | сервер → клиент (наблюдалось) |  | 1 | разбирает | 0 / 33 |
| `29544` | [LogMessageCommand](commands.md#logmessagecommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `202` | [LogMessengerPriorityModule](modules.md#logmessengerprioritymodule) | Module | вложенный модуль (внутри других пакетов) |  | 1 | — | — |
| `15` | [LogoutCancelRequest](requests.md#logoutcancelrequest) | Request | клиент → сервер (по имени) |  | 0 | — | — |
| `16` | [LogoutCommand](commands.md#logoutcommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `2016` | [LootModule](modules.md#lootmodule) | Module | вложенный модуль (внутри других пакетов) |  | 3 | упоминается | — |
| `-13889` | [LootProbabilityModule](modules.md#lootprobabilitymodule) | Module | вложенный модуль (внутри других пакетов) |  | 4 | — | — |
| `-25437` | [LotteryEventFlushCommand](commands.md#lotteryeventflushcommand) | Command | сервер → клиент (наблюдалось) |  | 2 | — | 0 / 32 |
| `1254` | [LotteryLogCommand](commands.md#lotterylogcommand) | Command | сервер → клиент (по имени) |  | 5 | — | — |
| `5036` | [LotteryLogRewardCommand](commands.md#lotterylogrewardcommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `2066` | [LotteryRequest](requests.md#lotteryrequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `-26715` | [LotteryRequestCommand](commands.md#lotteryrequestcommand) | Command | сервер → клиент (по имени) |  | 4 | — | — |
| `-30317` | [MapAddControlPOIZoneCommand](commands.md#mapaddcontrolpoizonecommand) | Command | сервер → клиент (по имени) | MapAddPOICommand | 6 | — | — |
| `-18337` | [MapAddPOICommand](commands.md#mapaddpoicommand) | Command | сервер → клиент (наблюдалось) |  | 8 | разбирает | 0 / 213 |
| `6530` | [MapAssetActionAvailableCommand](commands.md#mapassetactionavailablecommand) | Command | сервер → клиент (наблюдалось) |  | 5 | разбирает | 0 / 256 |
| `3454` | [MapAssetActivationRequest](requests.md#mapassetactivationrequest) | Request | клиент → сервер (наблюдалось) |  | 1 | создаёт | 4 / 0 |
| `3260` | [MapAssetAddBillboardCommand](commands.md#mapassetaddbillboardcommand) | Command | сервер → клиент (по имени) |  | 6 | — | — |
| `21448` | [MapAssetIconAddHighlightCommand](commands.md#mapasseticonaddhighlightcommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `8189` | [MapAssetIconRemoveHighlightCommand](commands.md#mapasseticonremovehighlightcommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `138` | [MapChangedCommand](commands.md#mapchangedcommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `177` | [MapEventAttackedObjectOwnedCommand](commands.md#mapeventattackedobjectownedcommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `178` | [MapEventAttackedObjectReleasedCommand](commands.md#mapeventattackedobjectreleasedcommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `179` | [MapEventCloakStateCommand](commands.md#mapeventcloakstatecommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `180` | [MapEventDroneInfoCommand](commands.md#mapeventdroneinfocommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `186` | [MapEventEMPActivationCommand](commands.md#mapeventempactivationcommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `181` | [MapEventEnemyWarningCommand](commands.md#mapeventenemywarningcommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `185` | [MapEventInstashieldActivationCommand](commands.md#mapeventinstashieldactivationcommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `188` | [MapEventMapTitleUpdateCommand](commands.md#mapeventmaptitleupdatecommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `143` | [MapEventOreCommand](commands.md#mapeventorecommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `189` | [MapEventSetShipAttackableCommand](commands.md#mapeventsetshipattackablecommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `184` | [MapEventSmartbombExplosionCommand](commands.md#mapeventsmartbombexplosioncommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `183` | [MapEventTitleUpdateCommand](commands.md#mapeventtitleupdatecommand) | Command | сервер → клиент (по имени) |  | 4 | — | — |
| `6676` | [MapRemovePOICommand](commands.md#mapremovepoicommand) | Command | сервер → клиент (по имени) |  | 1 | разбирает | — |
| `-23528` | [MarkPositionCommand](commands.md#markpositioncommand) | Command | сервер → клиент (по имени) |  | 4 | — | — |
| `-11259` | [MarkRangeCommand](commands.md#markrangecommand) | Command | сервер → клиент (по имени) |  | 4 | — | — |
| `281` | [MarkTargetCommand](commands.md#marktargetcommand) | Command | сервер → клиент (по имени) |  | 4 | — | — |
| `-17162` | [MemberDestructionCommand](commands.md#memberdestructioncommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `25019` | [MemberJumpCommand](commands.md#memberjumpcommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `1403` | [MemberLeaveCommand](commands.md#memberleavecommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `-31428` | [MemberLoggedOutModule](modules.md#memberloggedoutmodule) | Module | вложенный модуль (внутри других пакетов) | PlayerAttributeModule | 2 | разбирает | — |
| `-28340` | [MenuActionRequest](requests.md#menuactionrequest) | Request | клиент → сервер (наблюдалось) |  | 3 | создаёт | 172 / 0 |
| `-25902` | [MenuCategoryInitializationCommand](commands.md#menucategoryinitializationcommand) | Command | сервер → клиент (по имени) |  | 2 | упоминается | — |
| `21020` | [MenuInitializationCommand](commands.md#menuinitializationcommand) | Command | сервер → клиент (наблюдалось) |  | 3 | разбирает | 0 / 45 |
| `-21444` | [MenuItemCooldownGroupTimerCommand](commands.md#menuitemcooldowngrouptimercommand) | Command | сервер → клиент (наблюдалось) |  | 4 | разбирает | 0 / 244 |
| `-18947` | [MenuItemInitializationCommand](commands.md#menuiteminitializationcommand) | Command | сервер → клиент (по имени) |  | 7 | упоминается | — |
| `18645` | [MenuItemStatusCommand](commands.md#menuitemstatuscommand) | Command | сервер → клиент (наблюдалось) |  | 13 | разбирает | 0 / 17221 |
| `31096` | [MenuItemTimerCommand](commands.md#menuitemtimercommand) | Command | сервер → клиент (наблюдалось) |  | 5 | разбирает | 0 / 9669 |
| `405` | [MenuItemToolTipReplacementCommand](commands.md#menuitemtooltipreplacementcommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `-18076` | [MessageCommand](commands.md#messagecommand) | Command | сервер → клиент (наблюдалось) |  | 3 | — | 0 / 51 |
| `176` | [MessageGameEventCommand](commands.md#messagegameeventcommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `-8618` | [MessageKeyListWildcardCommand](commands.md#messagekeylistwildcardcommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `11245` | [MessageKeyListWildcardModule](modules.md#messagekeylistwildcardmodule) | Module | вложенный модуль (внутри других пакетов) |  | 4 | — | — |
| `46` | [MessageLocalizedCommand](commands.md#messagelocalizedcommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `47` | [MessageLocalizedWildcardCommand](commands.md#messagelocalizedwildcardcommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `174` | [MessageMapEventCommand](commands.md#messagemapeventcommand) | Command | сервер → клиент (по имени) |  | 4 | — | — |
| `6163` | [MessageModule](modules.md#messagemodule) | Module | вложенный модуль (внутри других пакетов) |  | 0 | — | — |
| `249` | [MessageQueueModule](modules.md#messagequeuemodule) | Module | вложенный модуль (внутри других пакетов) |  | 1 | — | — |
| `48` | [MessageWildcardReplacementModule](modules.md#messagewildcardreplacementmodule) | Module | вложенный модуль (внутри других пакетов) |  | 3 | — | — |
| `13798` | [MileageMarketBuyCommand](commands.md#mileagemarketbuycommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `-3647` | [MileageMarketEventBuyRequest](requests.md#mileagemarketeventbuyrequest) | Request | клиент → сервер (по имени) |  | 0 | — | — |
| `-18732` | [MileageMarketExchangeRequest](requests.md#mileagemarketexchangerequest) | Request | клиент → сервер (по имени) |  | 2 | — | — |
| `-10361` | [MileageMarketInfoCommand](commands.md#mileagemarketinfocommand) | Command | сервер → клиент (по имени) |  | 4 | — | — |
| `26003` | [MileageMarketInfoUpdateCommand](commands.md#mileagemarketinfoupdatecommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `-9019` | [MileageMarketInsufficientResourcesCommand](commands.md#mileagemarketinsufficientresourcescommand) | Command | сервер → клиент (по имени) |  | 0 | — | — |
| `32651` | [MileageMarketPackageBuyRequest](requests.md#mileagemarketpackagebuyrequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `-3078` | [MileageMarketPackageModule](modules.md#mileagemarketpackagemodule) | Module | вложенный модуль (внутри других пакетов) |  | 8 | — | — |
| `-370` | [MileageMarketPackageUpdateCommand](commands.md#mileagemarketpackageupdatecommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `3997` | [MiniClientItemRewardModule](modules.md#miniclientitemrewardmodule) | Module | вложенный модуль (внутри других пакетов) |  | 3 | упоминается | — |
| `-8651` | [MiniClientRewardClaimRequest](requests.md#miniclientrewardclaimrequest) | Request | клиент → сервер (наблюдалось) |  | 0 | создаёт | 1 / 0 |
| `18739` | [MiniClientRewardDayInfoCommand](commands.md#miniclientrewarddayinfocommand) | Command | сервер → клиент (наблюдалось) |  | 2 | разбирает | 0 / 1 |
| `312` | [MiniClientRewardInfoCommand](commands.md#miniclientrewardinfocommand) | Command | сервер → клиент (наблюдалось) |  | 4 | разбирает | 0 / 16 |
| `-26660` | [MinimapStrategyModule](modules.md#minimapstrategymodule) | Module | вложенный модуль (внутри других пакетов) |  | 1 | — | — |
| `7002` | [ModuleStatusUpdateCommand](commands.md#modulestatusupdatecommand) | Command | сервер → клиент (по имени) |  | 8 | — | — |
| `10541` | [MonthlyDeluxeClaimRequest](requests.md#monthlydeluxeclaimrequest) | Request | клиент → сервер (по имени) |  | 0 | создаёт | — |
| `-20598` | [MonthlyDeluxeDayInfoCommand](commands.md#monthlydeluxedayinfocommand) | Command | сервер → клиент (по имени) |  | 3 | разбирает | — |
| `-13258` | [MonthlyDeluxeInfoCommand](commands.md#monthlydeluxeinfocommand) | Command | сервер → клиент (наблюдалось) |  | 3 | разбирает | 0 / 32 |
| `18434` | [MonthlyDeluxeRewardModule](modules.md#monthlydeluxerewardmodule) | Module | вложенный модуль (внутри других пакетов) |  | 2 | — | — |
| `-22530` | [MonthlyDeluxeTimeInfoCommand](commands.md#monthlydeluxetimeinfocommand) | Command | сервер → клиент (по имени) |  | 1 | разбирает | — |
| `90` | [MoveCommand](commands.md#movecommand) | Command | сервер → клиент (наблюдалось) |  | 4 | создаёт разбирает | 0 / 51477 |
| `82` | [MoveRequest](requests.md#moverequest) | Request | клиент → сервер (наблюдалось) |  | 4 | создаёт разбирает | 6252 / 0 |
| `-22524` | [NameChangeCommand](commands.md#namechangecommand) | Command | сервер → клиент (по имени) |  | 2 | разбирает | — |
| `911` | [NewQuestsAvailableCommand](commands.md#newquestsavailablecommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `31227` | [NormalTipsCommand](commands.md#normaltipscommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `6131` | [NotifyNewDiploCommand](commands.md#notifynewdiplocommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `14868` | [NotifyNewDiploReqCommand](commands.md#notifynewdiploreqcommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `-21817` | [NpcEventBossInfoCommand](commands.md#npceventbossinfocommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `-6853` | [NpcEventInfoCommand](commands.md#npceventinfocommand) | Command | сервер → клиент (по имени) |  | 5 | — | — |
| `22330` | [NpcEventTimeInfoCommand](commands.md#npceventtimeinfocommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `11902` | [NpcUndockCommand](commands.md#npcundockcommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `17987` | [OfferRequest](requests.md#offerrequest) | Request | клиент → сервер (по имени) |  | 2 | — | — |
| `105` | [OreCountModule](modules.md#orecountmodule) | Module | вложенный модуль (внутри других пакетов) |  | 2 | создаёт | — |
| `129` | [OrePriceModule](modules.md#orepricemodule) | Module | вложенный модуль (внутри других пакетов) |  | 2 | упоминается | — |
| `-24142` | [OreTradeInfoCommand](commands.md#oretradeinfocommand) | Command | сервер → клиент (наблюдалось) |  | 11 | разбирает | 0 / 2 |
| `-28083` | [OreTypeModule](modules.md#oretypemodule) | Module | вложенный модуль (внутри других пакетов) |  | 1 | создаёт | — |
| `6015` | [OutOfBattleStationRangeCommand](commands.md#outofbattlestationrangecommand) | Command | сервер → клиент (наблюдалось) |  | 1 | — | 0 / 25 |
| `4437` | [PageRefreshCommand](commands.md#pagerefreshcommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `3261` | [PartnerTypeModule](modules.md#partnertypemodule) | Module | вложенный модуль (внутри других пакетов) |  | 1 | — | — |
| `-26565` | [PassEventCommand](commands.md#passeventcommand) | Command | сервер → клиент (по имени) |  | 8 | — | — |
| `31788` | [PassItemModule](modules.md#passitemmodule) | Module | вложенный модуль (внутри других пакетов) |  | 4 | — | — |
| `-1393` | [PayloadEscortInfoCommand](commands.md#payloadescortinfocommand) | Command | сервер → клиент (наблюдалось) |  | 5 | разбирает | 0 / 8 |
| `-17666` | [PayloadEscortKeyInfoCommand](commands.md#payloadescortkeyinfocommand) | Command | сервер → клиент (по имени) |  | 1 | разбирает | — |
| `21693` | [PayloadEscortScoreCommand](commands.md#payloadescortscorecommand) | Command | сервер → клиент (по имени) |  | 2 | разбирает | — |
| `5336` | [PayloadEscortTimeInfoCommand](commands.md#payloadescorttimeinfocommand) | Command | сервер → клиент (наблюдалось) |  | 3 | разбирает | 0 / 2 |
| `17463` | [PayoutClanCommand](commands.md#payoutclancommand) | Command | сервер → клиент (по имени) |  | 4 | — | — |
| `-26440` | [PayoutClanRequest](requests.md#payoutclanrequest) | Request | клиент → сервер (по имени) |  | 3 | — | — |
| `149` | [PerformanceTrackingGetCommand](commands.md#performancetrackinggetcommand) | Command | сервер → клиент (по имени) |  | 0 | — | — |
| `150` | [PerformanceTrackingSendInfoRequest](requests.md#performancetrackingsendinforequest) | Request | клиент → сервер (по имени) |  | 4 | — | — |
| `232` | [PetActivationCommand](commands.md#petactivationcommand) | Command | сервер → клиент (наблюдалось) |  | 16 | разбирает | 0 / 99 |
| `246` | [PetBlockUICommand](commands.md#petblockuicommand) | Command | сервер → клиент (наблюдалось) |  | 2 | — | 0 / 2 |
| `239` | [PetBuffCommand](commands.md#petbuffcommand) | Command | сервер → клиент (наблюдалось) |  | 3 | разбирает | 0 / 6 |
| `156` | [PetDeactivationCommand](commands.md#petdeactivationcommand) | Command | сервер → клиент (наблюдалось) |  | 1 | разбирает | 0 / 9 |
| `228` | [PetEvasionCommand](commands.md#petevasioncommand) | Command | сервер → клиент (наблюдалось) |  | 2 | — | 0 / 21 |
| `159` | [PetExperiencePointsUpdateCommand](commands.md#petexperiencepointsupdatecommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `23271` | [PetFuelCargoFullMessage](other.md#petfuelcargofullmessage) | other | не определено (нет в записях, имя не говорит) |  | 0 | — | — |
| `162` | [PetFuelUpdateCommand](commands.md#petfuelupdatecommand) | Command | сервер → клиент (наблюдалось) |  | 2 | разбирает | 0 / 11 |
| `19650` | [PetGearActivationChangeCommand](commands.md#petgearactivationchangecommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `154` | [PetGearActivationRequest](requests.md#petgearactivationrequest) | Request | клиент → сервер (наблюдалось) |  | 2 | создаёт разбирает | 13 / 0 |
| `234` | [PetGearAddCommand](commands.md#petgearaddcommand) | Command | сервер → клиент (наблюдалось) |  | 4 | разбирает | 0 / 133 |
| `237` | [PetGearLocatorUpdate](other.md#petgearlocatorupdate) | other | сервер → клиент (наблюдалось) |  | 2 | разбирает | 0 / 57 |
| `233` | [PetGearRemoveCommand](commands.md#petgearremovecommand) | Command | сервер → клиент (по имени) |  | 3 | разбирает | — |
| `235` | [PetGearResetCommand](commands.md#petgearresetcommand) | Command | сервер → клиент (наблюдалось) |  | 0 | разбирает | 0 / 22 |
| `236` | [PetGearSelectCommand](commands.md#petgearselectcommand) | Command | сервер → клиент (наблюдалось) |  | 2 | разбирает | 0 / 59 |
| `164` | [PetGearTypeModule](modules.md#petgeartypemodule) | Module | вложенный модуль (внутри других пакетов) |  | 1 | создаёт | — |
| `241` | [PetHarvestEffectCommand](commands.md#petharvesteffectcommand) | Command | сервер → клиент (по имени) |  | 0 | — | — |
| `15226` | [PetHeatUpdateCommand](commands.md#petheatupdatecommand) | Command | сервер → клиент (наблюдалось) |  | 4 | разбирает | 0 / 10 |
| `155` | [PetHeroActivationCommand](commands.md#petheroactivationcommand) | Command | сервер → клиент (наблюдалось) |  | 13 | разбирает | 0 / 7 |
| `158` | [PetHitpointsUpdateCommand](commands.md#pethitpointsupdatecommand) | Command | сервер → клиент (наблюдалось) |  | 3 | разбирает | 0 / 25 |
| `242` | [PetIdleModeCommand](commands.md#petidlemodecommand) | Command | сервер → клиент (наблюдалось) |  | 2 | — | 0 / 2 |
| `229` | [PetInitializationCommand](commands.md#petinitializationcommand) | Command | сервер → клиент (наблюдалось) |  | 3 | разбирает | 0 / 42 |
| `227` | [PetIsDestroyedCommand](commands.md#petisdestroyedcommand) | Command | сервер → клиент (по имени) |  | 1 | разбирает | — |
| `243` | [PetLaserAttackStopCommand](commands.md#petlaserattackstopcommand) | Command | сервер → клиент (наблюдалось) |  | 1 | упоминается | 0 / 692 |
| `160` | [PetLevelUpdateCommand](commands.md#petlevelupdatecommand) | Command | сервер → клиент (по имени) |  | 4 | разбирает | — |
| `166` | [PetLocatorGearInitializationCommand](commands.md#petlocatorgearinitializationcommand) | Command | сервер → клиент (наблюдалось) |  | 2 | разбирает | 0 / 124 |
| `226` | [PetOutOfFuelCommand](commands.md#petoutoffuelcommand) | Command | сервер → клиент (по имени) |  | 0 | разбирает | — |
| `231` | [PetPurchasedCommand](commands.md#petpurchasedcommand) | Command | сервер → клиент (по имени) |  | 0 | — | — |
| `230` | [PetRepairCompleteCommand](commands.md#petrepaircompletecommand) | Command | сервер → клиент (по имени) |  | 0 | разбирает | — |
| `153` | [PetRequest](requests.md#petrequest) | Request | клиент → сервер (наблюдалось) |  | 1 | создаёт | 13 / 0 |
| `161` | [PetShieldUpdateCommand](commands.md#petshieldupdatecommand) | Command | сервер → клиент (наблюдалось) |  | 2 | разбирает | 0 / 73 |
| `157` | [PetStatusCommand](commands.md#petstatuscommand) | Command | сервер → клиент (наблюдалось) |  | 13 | разбирает | 0 / 176 |
| `247` | [PetTradeWindowShowCommand](commands.md#pettradewindowshowcommand) | Command | сервер → клиент (наблюдалось) |  | 0 | разбирает | 0 / 1 |
| `244` | [PetUIRepairButtonCommand](commands.md#petuirepairbuttoncommand) | Command | сервер → клиент (по имени) |  | 2 | разбирает | — |
| `21369` | [PingCommand](commands.md#pingcommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `8511` | [PingMemberRequest](requests.md#pingmemberrequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `12948` | [PingPositionRequest](requests.md#pingpositionrequest) | Request | клиент → сервер (по имени) |  | 2 | — | — |
| `-22913` | [PlanetCommand](commands.md#planetcommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `-32446` | [PlayerAttributeModule](modules.md#playerattributemodule) | Module | вложенный модуль (внутри других пакетов) |  | 0 | упоминается | — |
| `15426` | [PlayerInfluenceUpdateCommand](commands.md#playerinfluenceupdatecommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `6672` | [PlayerQueueAlreadyRegisteredCommand](commands.md#playerqueuealreadyregisteredcommand) | Command | сервер → клиент (по имени) |  | 1 | разбирает | — |
| `6671` | [PlayerQueueRegistrationCommand](commands.md#playerqueueregistrationcommand) | Command | сервер → клиент (по имени) |  | 2 | разбирает | — |
| `27190` | [PlayerUpdateCommand](commands.md#playerupdatecommand) | Command | сервер → клиент (наблюдалось) |  | 1 | — | 0 / 44 |
| `26779` | [PlaySoundCommand](commands.md#playsoundcommand) | Command | сервер → клиент (наблюдалось) |  | 1 | упоминается | 0 / 297 |
| `22204` | [PlayVisualEffectCommand](commands.md#playvisualeffectcommand) | Command | сервер → клиент (наблюдалось) |  | 3 | — | 0 / 59 |
| `-27128` | [PlutusInfoCommand](commands.md#plutusinfocommand) | Command | сервер → клиент (по имени) |  | 5 | — | — |
| `-16260` | [PlutusPointsUpdateCommand](commands.md#plutuspointsupdatecommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `-12487` | [PlutusScoreEntryModule](modules.md#plutusscoreentrymodule) | Module | вложенный модуль (внутри других пакетов) |  | 2 | — | — |
| `-5463` | [PlutusStatusCommand](commands.md#plutusstatuscommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `6675` | [POIDesignModule](modules.md#poidesignmodule) | Module | вложенный модуль (внутри других пакетов) |  | 1 | — | — |
| `6677` | [POIReadyCommand](commands.md#poireadycommand) | Command | сервер → клиент (наблюдалось) |  | 0 | разбирает | 0 / 40 |
| `6674` | [POITypeModule](modules.md#poitypemodule) | Module | вложенный модуль (внутри других пакетов) |  | 1 | упоминается | — |
| `3530` | [POIVisualModifierCommand](commands.md#poivisualmodifiercommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `-24279` | [PopupErrorMessageCommand](commands.md#popuperrormessagecommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `-7704` | [PreBlackFridaySalesInfoCommand](commands.md#preblackfridaysalesinfocommand) | Command | сервер → клиент (наблюдалось) |  | 1 | — | 0 / 6 |
| `13131` | [PriceModule](modules.md#pricemodule) | Module | вложенный модуль (внутри других пакетов) |  | 2 | упоминается | — |
| `-24921` | [ProActionBarOpenStateChangeRequest](requests.md#proactionbaropenstatechangerequest) | Request | клиент → сервер (наблюдалось) |  | 1 | — | 10 / 0 |
| `-3898` | [PublicWorldBossInfoCommand](commands.md#publicworldbossinfocommand) | Command | сервер → клиент (по имени) |  | 7 | — | — |
| `-3447` | [PublicWorldBossRaidCommand](commands.md#publicworldbossraidcommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `20829` | [PublicWorldBossRaidIntensity](other.md#publicworldbossraidintensity) | other | не определено (нет в записях, имя не говорит) |  | 6 | — | — |
| `626` | [PublicWorldBossRankCommand](commands.md#publicworldbossrankcommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `9268` | [PublicWorldBossRankReward](other.md#publicworldbossrankreward) | other | не определено (нет в записях, имя не говорит) |  | 4 | — | — |
| `15670` | [PublicWorldBossRequest](requests.md#publicworldbossrequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `14664` | [PublicWorldBossTier](other.md#publicworldbosstier) | other | не определено (нет в записях, имя не говорит) |  | 5 | — | — |
| `12202` | [PVPSummerEventFeverInfoCommand](commands.md#pvpsummereventfeverinfocommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `6699` | [PVPSummerEventInfoCommand](commands.md#pvpsummereventinfocommand) | Command | сервер → клиент (по имени) |  | 6 | — | — |
| `22751` | [PVPSummerEventReputationUpdateCommand](commands.md#pvpsummereventreputationupdatecommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `20388` | [PVPSummerEventSelfReputationUpdateCommand](commands.md#pvpsummereventselfreputationupdatecommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `-5711` | [PVPSummerEventShuffleInfoCommand](commands.md#pvpsummereventshuffleinfocommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `269` | [QualitySettingsModule](modules.md#qualitysettingsmodule) | Module | вложенный модуль (внутри других пакетов) |  | 11 | — | — |
| `264` | [QualitySettingsRequest](requests.md#qualitysettingsrequest) | Request | клиент → сервер (наблюдалось) |  | 10 | — | 6 / 0 |
| `-23575` | [QuantumFluidCoreData](other.md#quantumfluidcoredata) | other | не определено (нет в записях, имя не говорит) |  | 11 | — | — |
| `32227` | [QuantumFluidCoreDataListCommand](commands.md#quantumfluidcoredatalistcommand) | Command | сервер → клиент (наблюдалось) |  | 1 | — | 0 / 916 |
| `-6844` | [QuantumFluidCoreRequest](requests.md#quantumfluidcorerequest) | Request | клиент → сервер (по имени) |  | 2 | — | — |
| `10101` | [QuestAcceptabilityStatusModule](modules.md#questacceptabilitystatusmodule) | Module | вложенный модуль (внутри других пакетов) |  | 1 | создаёт | — |
| `2035` | [QuestAcceptRequest](requests.md#questacceptrequest) | Request | клиент → сервер (наблюдалось) |  | 1 | создаёт | 4 / 0 |
| `2006` | [QuestCancelledCommand](commands.md#questcancelledcommand) | Command | сервер → клиент (наблюдалось) |  | 1 | разбирает | 0 / 6 |
| `2024` | [QuestCancelRequest](requests.md#questcancelrequest) | Request | клиент → сервер (наблюдалось) |  | 1 | создаёт | 1 / 0 |
| `2000` | [QuestCaseModule](modules.md#questcasemodule) | Module | вложенный модуль (внутри других пакетов) |  | 6 | упоминается | — |
| `4321` | [QuestChallengeRatingModule](modules.md#questchallengeratingmodule) | Module | вложенный модуль (внутри других пакетов) |  | 5 | — | — |
| `2004` | [QuestCompletedCommand](commands.md#questcompletedcommand) | Command | сервер → клиент (наблюдалось) |  | 2 | разбирает | 0 / 5 |
| `2002` | [QuestConditionModule](modules.md#questconditionmodule) | Module | вложенный модуль (внутри других пакетов) |  | 8 | упоминается | — |
| `2037` | [QuestConditionStateModule](modules.md#questconditionstatemodule) | Module | вложенный модуль (внутри других пакетов) |  | 3 | — | — |
| `2014` | [QuestConditionUpdateCommand](commands.md#questconditionupdatecommand) | Command | сервер → клиент (наблюдалось) |  | 2 | разбирает | 0 / 4344 |
| `2099` | [QuestDefinitionModule](modules.md#questdefinitionmodule) | Module | вложенный модуль (внутри других пакетов) |  | 8 | упоминается | — |
| `2001` | [QuestElementModule](modules.md#questelementmodule) | Module | вложенный модуль (внутри других пакетов) |  | 2 | упоминается | — |
| `2005` | [QuestFailedCommand](commands.md#questfailedcommand) | Command | сервер → клиент (по имени) |  | 1 | разбирает | — |
| `3350` | [QuestGiverApproachedRequest](requests.md#questgiverapproachedrequest) | Request | клиент → сервер (наблюдалось) |  | 1 | создаёт | 2 / 0 |
| `2085` | [QuestGiverModule](modules.md#questgivermodule) | Module | вложенный модуль (внутри других пакетов) |  | 3 | упоминается | — |
| `2345` | [QuestGiversAvailableCommand](commands.md#questgiversavailablecommand) | Command | сервер → клиент (наблюдалось) |  | 1 | разбирает | 0 / 53 |
| `-49` | [QuestGiverWindowClosedRequest](requests.md#questgiverwindowclosedrequest) | Request | клиент → сервер (наблюдалось) |  | 1 | создаёт | 2 / 0 |
| `2100` | [QuestIconModule](modules.md#questiconmodule) | Module | вложенный модуль (внутри других пакетов) |  | 1 | — | — |
| `2090` | [QuestInfoCommand](commands.md#questinfocommand) | Command | сервер → клиент (наблюдалось) |  | 3 | разбирает | 0 / 12 |
| `2073` | [QuestInfoRequest](requests.md#questinforequest) | Request | клиент → сервер (наблюдалось) |  | 1 | создаёт | 12 / 0 |
| `2017` | [QuestInitializationCommand](commands.md#questinitializationcommand) | Command | сервер → клиент (наблюдалось) |  | 1 | разбирает | 0 / 106 |
| `2075` | [QuestListCommand](commands.md#questlistcommand) | Command | сервер → клиент (наблюдалось) |  | 4 | разбирает | 0 / 38 |
| `12121` | [QuestListRemoveCommand](commands.md#questlistremovecommand) | Command | сервер → клиент (по имени) |  | 1 | разбирает | — |
| `2074` | [QuestListRequest](requests.md#questlistrequest) | Request | клиент → сервер (по имени) |  | 0 | — | — |
| `12122` | [QuestListUpdateCommand](commands.md#questlistupdatecommand) | Command | сервер → клиент (по имени) |  | 1 | разбирает | — |
| `-10465` | [QuestLocalizationModule](modules.md#questlocalizationmodule) | Module | вложенный модуль (внутри других пакетов) |  | 2 | — | — |
| `2022` | [QuestPrivilegeCommand](commands.md#questprivilegecommand) | Command | сервер → клиент (наблюдалось) |  | 1 | разбирает | 0 / 41 |
| `2023` | [QuestPrivilegeRequest](requests.md#questprivilegerequest) | Request | клиент → сервер (наблюдалось) |  | 1 | — | 13 / 0 |
| `3366` | [QuestRequirementModule](modules.md#questrequirementmodule) | Module | вложенный модуль (внутри других пакетов) |  | 5 | — | — |
| `17298` | [QuestSettingsModule](modules.md#questsettingsmodule) | Module | вложенный модуль (внутри других пакетов) |  | 6 | — | — |
| `-26698` | [QuestSettingsRequest](requests.md#questsettingsrequest) | Request | клиент → сервер (наблюдалось) |  | 6 | создаёт | 2 / 0 |
| `2078` | [QuestSlimInfoModule](modules.md#questsliminfomodule) | Module | вложенный модуль (внутри других пакетов) |  | 11 | упоминается | — |
| `4141` | [QuestTypeModule](modules.md#questtypemodule) | Module | вложенный модуль (внутри других пакетов) |  | 1 | упоминается | — |
| `24615` | [RaidGateGameStageModule](modules.md#raidgategamestagemodule) | Module | вложенный модуль (внутри других пакетов) | PlayerAttributeModule | 3 | разбирает | — |
| `6453` | [RankInfoCommand](commands.md#rankinfocommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `-30281` | [RankingsEventsInfoModule](modules.md#rankingseventsinfomodule) | Module | вложенный модуль (внутри других пакетов) |  | 2 | — | — |
| `7189` | [RankingsEventsInfoRequest](requests.md#rankingseventsinforequest) | Request | клиент → сервер (наблюдалось) |  | 1 | — | 1 / 0 |
| `-17398` | [RankModule](modules.md#rankmodule) | Module | вложенный модуль (внутри других пакетов) |  | 4 | — | — |
| `2124` | [RankRewardCommand](commands.md#rankrewardcommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `-10985` | [RankRewardRangeModule](modules.md#rankrewardrangemodule) | Module | вложенный модуль (внутри других пакетов) |  | 2 | — | — |
| `16173` | [RankRewardRequest](requests.md#rankrewardrequest) | Request | клиент → сервер (по имени) |  | 2 | — | — |
| `14` | [ReadyRequest](requests.md#readyrequest) | Request | клиент → сервер (наблюдалось) |  | 2 | создаёт разбирает | 80 / 0 |
| `-16125` | [RecallBattlePassActionRequest](requests.md#recallbattlepassactionrequest) | Request | клиент → сервер (наблюдалось) |  | 3 | — | 2 / 0 |
| `28118` | [RecallBattlePassActionResultCommand](commands.md#recallbattlepassactionresultcommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `1960` | [RecallBattlePassLevelModule](modules.md#recallbattlepasslevelmodule) | Module | вложенный модуль (внутри других пакетов) |  | 11 | — | — |
| `-15289` | [RecallBattlePassLevelPurchaseCommand](commands.md#recallbattlepasslevelpurchasecommand) | Command | сервер → клиент (по имени) |  | 11 | — | — |
| `-22562` | [RecallBattlePassLevelPurchaseRequest](requests.md#recallbattlepasslevelpurchaserequest) | Request | клиент → сервер (по имени) |  | 6 | — | — |
| `-22951` | [RecallBattlePassMissionInfoCommand](commands.md#recallbattlepassmissioninfocommand) | Command | сервер → клиент (наблюдалось) |  | 5 | — | 0 / 733 |
| `681` | [RecallBattlePassMissionModule](modules.md#recallbattlepassmissionmodule) | Module | вложенный модуль (внутри других пакетов) |  | 7 | — | — |
| `-22283` | [RecallBattlePassMissionRefreshInfo](other.md#recallbattlepassmissionrefreshinfo) | other | не определено (нет в записях, имя не говорит) |  | 8 | — | — |
| `27911` | [RecallBattlePassMissionRefreshRequest](requests.md#recallbattlepassmissionrefreshrequest) | Request | клиент → сервер (по имени) |  | 7 | — | — |
| `9693` | [RecallBattlePassMissionRefreshResultCommand](commands.md#recallbattlepassmissionrefreshresultcommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `-16594` | [RecallBattlePassMissionRequest](requests.md#recallbattlepassmissionrequest) | Request | клиент → сервер (наблюдалось) |  | 2 | — | 2 / 0 |
| `12990` | [RecallBattlePassMissionStatusModule](modules.md#recallbattlepassmissionstatusmodule) | Module | вложенный модуль (внутри других пакетов) |  | 1 | — | — |
| `-18904` | [RecallBattlePassPointsInfoCommand](commands.md#recallbattlepasspointsinfocommand) | Command | сервер → клиент (наблюдалось) |  | 2 | — | 0 / 6 |
| `-26329` | [RecallBattlePassRewardClaimAllRequest](requests.md#recallbattlepassrewardclaimallrequest) | Request | клиент → сервер (по имени) |  | 2 | — | — |
| `7759` | [RecallBattlePassRewardClaimAllResultCommand](commands.md#recallbattlepassrewardclaimallresultcommand) | Command | сервер → клиент (по имени) |  | 4 | — | — |
| `25584` | [RecallBattlePassRewardClaimRequest](requests.md#recallbattlepassrewardclaimrequest) | Request | клиент → сервер (по имени) |  | 4 | — | — |
| `31841` | [RecallBattlePassRewardClaimResultCommand](commands.md#recallbattlepassrewardclaimresultcommand) | Command | сервер → клиент (по имени) |  | 5 | — | — |
| `9953` | [RecallBattlePassRewardTrackModule](modules.md#recallbattlepassrewardtrackmodule) | Module | вложенный модуль (внутри других пакетов) |  | 1 | — | — |
| `24593` | [RecallBattlePassViewCommand](commands.md#recallbattlepassviewcommand) | Command | сервер → клиент (наблюдалось) |  | 14 | — | 0 / 2 |
| `-20767` | [RefreshQuestInfo](other.md#refreshquestinfo) | other | не определено (нет в записях, имя не говорит) |  | 6 | — | — |
| `4315` | [RefreshSelectedUICategoryCommand](commands.md#refreshselecteduicategorycommand) | Command | сервер → клиент (наблюдалось) |  | 0 | упоминается | 0 / 338 |
| `-14270` | [ReloginCommand](commands.md#relogincommand) | Command | сервер → клиент (наблюдалось) |  | 2 | разбирает | 0 / 18 |
| `-32187` | [RemoveCollectableCommand](commands.md#removecollectablecommand) | Command | сервер → клиент (наблюдалось) |  | 2 | разбирает | 0 / 2341 |
| `32406` | [RemoveMineCommand](commands.md#removeminecommand) | Command | сервер → клиент (наблюдалось) |  | 1 | разбирает | 0 / 20 |
| `-7412` | [RemoveMinimapMark](other.md#removeminimapmark) | other | не определено (нет в записях, имя не говорит) |  | 1 | — | — |
| `25540` | [ReplacementModule](modules.md#replacementmodule) | Module | вложенный модуль (внутри других пакетов) |  | 2 | — | — |
| `22418` | [ReplacementTypeModule](modules.md#replacementtypemodule) | Module | вложенный модуль (внутри других пакетов) |  | 1 | — | — |
| `9152` | [ReqDroneBoostInfo](other.md#reqdroneboostinfo) | other | не определено (нет в записях, имя не говорит) |  | 0 | — | — |
| `-12439` | [RerollWindowSettingsModule](modules.md#rerollwindowsettingsmodule) | Module | сервер → клиент (наблюдалось) |  | 1 | — | 0 / 32 |
| `25593` | [RerollWindowSettingsRequest](requests.md#rerollwindowsettingsrequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `343` | [ResetSettingsRequest](requests.md#resetsettingsrequest) | Request | клиент → сервер (по имени) |  | 0 | — | — |
| `927` | [ResetSkillTreeCommand](commands.md#resetskilltreecommand) | Command | сервер → клиент (по имени) |  | 7 | — | — |
| `27345` | [ResetSkillTreeRequest](requests.md#resetskilltreerequest) | Request | клиент → сервер (по имени) |  | 0 | — | — |
| `-20025` | [ReturneeLoginBundleBuyCommand](commands.md#returneeloginbundlebuycommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `27771` | [ReturneeLoginBundleBuyRequest](requests.md#returneeloginbundlebuyrequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `-24045` | [ReturneeLoginBundleInfoCommand](commands.md#returneeloginbundleinfocommand) | Command | сервер → клиент (наблюдалось) |  | 1 | — | 0 / 32 |
| `25640` | [ReturneeLoginHideUIItemRequest](requests.md#returneeloginhideuiitemrequest) | Request | клиент → сервер (наблюдалось) |  | 0 | — | 22 / 0 |
| `-271` | [ReturneeLoginInitialRewardClaimableInfoCommand](commands.md#returneelogininitialrewardclaimableinfocommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `22185` | [ReturneeLoginInitialRewardInfoCommand](commands.md#returneelogininitialrewardinfocommand) | Command | сервер → клиент (наблюдалось) |  | 2 | — | 0 / 32 |
| `763` | [ReturneeLoginItemRewardModule](modules.md#returneeloginitemrewardmodule) | Module | вложенный модуль (внутри других пакетов) |  | 2 | — | — |
| `-17754` | [ReturneeLoginRewardClaimRequest](requests.md#returneeloginrewardclaimrequest) | Request | клиент → сервер (наблюдалось) |  | 1 | — | 2 / 0 |
| `-31341` | [ReturneeLoginRewardDayInfoCommand](commands.md#returneeloginrewarddayinfocommand) | Command | сервер → клиент (наблюдалось) |  | 2 | — | 0 / 2 |
| `27998` | [ReturneeLoginRewardInfoCommand](commands.md#returneeloginrewardinfocommand) | Command | сервер → клиент (наблюдалось) |  | 4 | — | 0 / 32 |
| `-18609` | [RewardAchievementModule](modules.md#rewardachievementmodule) | Module | вложенный модуль (внутри других пакетов) | RewardContentModule | 3 | — | — |
| `10344` | [RewardContentCommand](commands.md#rewardcontentcommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `-13731` | [RewardContentModule](modules.md#rewardcontentmodule) | Module | вложенный модуль (внутри других пакетов) |  | 0 | — | — |
| `18277` | [RewardContentRequest](requests.md#rewardcontentrequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `1725` | [RewardModule](modules.md#rewardmodule) | Module | вложенный модуль (внутри других пакетов) | RewardContentModule | 3 | — | — |
| `-11636` | [RewardTitleModule](modules.md#rewardtitlemodule) | Module | вложенный модуль (внутри других пакетов) | RewardContentModule | 2 | — | — |
| `27375` | [RogueLiteCashOutCommand](commands.md#roguelitecashoutcommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `-31015` | [RogueLiteChangeEquipmentRequest](requests.md#roguelitechangeequipmentrequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `16177` | [RogueLiteCpuInfoCommand](commands.md#roguelitecpuinfocommand) | Command | сервер → клиент (наблюдалось) |  | 2 | — | 0 / 1 |
| `-31544` | [RogueLiteDisableEquipCommand](commands.md#roguelitedisableequipcommand) | Command | сервер → клиент (по имени) |  | 0 | — | — |
| `4201` | [RogueLiteDroneModule](modules.md#roguelitedronemodule) | Module | вложенный модуль (внутри других пакетов) |  | 3 | — | — |
| `-10536` | [RogueLiteGateRewardModule](modules.md#roguelitegaterewardmodule) | Module | вложенный модуль (внутри других пакетов) |  | 3 | — | — |
| `-6140` | [RogueLiteInfoCommand](commands.md#rogueliteinfocommand) | Command | сервер → клиент (наблюдалось) |  | 7 | — | 0 / 32 |
| `30881` | [RogueLiteInventoryCommand](commands.md#rogueliteinventorycommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `-26402` | [RogueLiteModifierModule](modules.md#roguelitemodifiermodule) | Module | вложенный модуль (внутри других пакетов) |  | 1 | — | — |
| `-12382` | [RogueLiteRankEventInfoCommand](commands.md#rogueliterankeventinfocommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `18870` | [RogueLiteRankInfoCommand](commands.md#rogueliterankinfocommand) | Command | сервер → клиент (по имени) | RankInfoCommand | 1 | — | — |
| `-21467` | [RogueLiteScoreInfoCommand](commands.md#roguelitescoreinfocommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `21246` | [RogueLiteSelectRewardCommand](commands.md#rogueliteselectrewardcommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `-11898` | [RogueLiteSelectRewardRequest](requests.md#rogueliteselectrewardrequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `1689` | [RogueLiteSelectShipCommand](commands.md#rogueliteselectshipcommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `1203` | [RogueLiteSelectShipRequest](requests.md#rogueliteselectshiprequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `26040` | [RogueLiteShipModule](modules.md#rogueliteshipmodule) | Module | вложенный модуль (внутри других пакетов) |  | 10 | — | — |
| `5603` | [RzoneCancelRequest](requests.md#rzonecancelrequest) | Request | клиент → сервер (по имени) |  | 0 | — | — |
| `-17001` | [RzoneCancelSignUpRequest](requests.md#rzonecancelsignuprequest) | Request | клиент → сервер (по имени) |  | 0 | — | — |
| `28531` | [RzoneClosingMapStatusModule](modules.md#rzoneclosingmapstatusmodule) | Module | вложенный модуль (внутри других пакетов) | RzoneStatusModule | 2 | — | — |
| `3024` | [RzoneConfirmationStatusModule](modules.md#rzoneconfirmationstatusmodule) | Module | вложенный модуль (внутри других пакетов) | RzoneStatusModule | 2 | — | — |
| `31232` | [RzoneConfirmRequest](requests.md#rzoneconfirmrequest) | Request | клиент → сервер (по имени) |  | 0 | — | — |
| `417` | [RzoneLeaveMapRequest](requests.md#rzoneleavemaprequest) | Request | клиент → сервер (по имени) |  | 0 | — | — |
| `27107` | [RzoneLeavingStatusModule](modules.md#rzoneleavingstatusmodule) | Module | вложенный модуль (внутри других пакетов) | RzoneStatusModule | 2 | — | — |
| `-26306` | [RzoneOnRZoneStatusModule](modules.md#rzoneonrzonestatusmodule) | Module | вложенный модуль (внутри других пакетов) | RzoneStatusModule | 2 | — | — |
| `-19777` | [RzoneQueueingStatusModule](modules.md#rzonequeueingstatusmodule) | Module | вложенный модуль (внутри других пакетов) | RzoneStatusModule | 1 | — | — |
| `10817` | [RzoneRegistrationStatusModule](modules.md#rzoneregistrationstatusmodule) | Module | вложенный модуль (внутри других пакетов) | RzoneStatusModule | 1 | — | — |
| `-18730` | [RzoneSignUpRequest](requests.md#rzonesignuprequest) | Request | клиент → сервер (по имени) |  | 0 | — | — |
| `-15681` | [RzoneStatusCommand](commands.md#rzonestatuscommand) | Command | сервер → клиент (наблюдалось) |  | 1 | — | 0 / 230 |
| `-21226` | [RzoneStatusModule](modules.md#rzonestatusmodule) | Module | вложенный модуль (внутри других пакетов) |  | 0 | — | — |
| `16640` | [RzoneUnavailibleStatusModule](modules.md#rzoneunavailiblestatusmodule) | Module | вложенный модуль (внутри других пакетов) | RzoneStatusModule | 1 | — | — |
| `24872` | [SeasonPassCaptainLimitCommand](commands.md#seasonpasscaptainlimitcommand) | Command | сервер → клиент (по имени) |  | 0 | — | — |
| `-14647` | [SeasonPassLevelPurchaseCommand](commands.md#seasonpasslevelpurchasecommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `4226` | [SeasonPassLevelPurchaseRequest](requests.md#seasonpasslevelpurchaserequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `-16435` | [SeasonPassMissionInfoCommand](commands.md#seasonpassmissioninfocommand) | Command | сервер → клиент (наблюдалось) |  | 3 | разбирает | 0 / 32 |
| `-4954` | [SeasonPassMissionModule](modules.md#seasonpassmissionmodule) | Module | вложенный модуль (внутри других пакетов) |  | 2 | упоминается | — |
| `28646` | [SeasonPassMissionStatusModule](modules.md#seasonpassmissionstatusmodule) | Module | вложенный модуль (внутри других пакетов) |  | 1 | упоминается | — |
| `24729` | [SeasonPassRefreshCountCommand](commands.md#seasonpassrefreshcountcommand) | Command | сервер → клиент (по имени) |  | 5 | — | — |
| `14637` | [SeasonPassRefreshRequest](requests.md#seasonpassrefreshrequest) | Request | клиент → сервер (по имени) |  | 2 | создаёт | — |
| `-15883` | [SeasonPassRewardClaimAllRequest](requests.md#seasonpassrewardclaimallrequest) | Request | клиент → сервер (по имени) |  | 1 | создаёт | — |
| `23618` | [SeasonPassRewardClaimCommand](commands.md#seasonpassrewardclaimcommand) | Command | сервер → клиент (по имени) |  | 4 | разбирает | — |
| `-7540` | [SeasonPassRewardClaimRequest](requests.md#seasonpassrewardclaimrequest) | Request | клиент → сервер (по имени) |  | 3 | — | — |
| `-10680` | [SeasonPassRewardInfoCommand](commands.md#seasonpassrewardinfocommand) | Command | сервер → клиент (наблюдалось) |  | 3 | разбирает | 0 / 32 |
| `-30811` | [SeasonPassRewardModule](modules.md#seasonpassrewardmodule) | Module | вложенный модуль (внутри других пакетов) |  | 6 | упоминается | — |
| `20177` | [SeasonPassRewardUnclaimedInfoCommand](commands.md#seasonpassrewardunclaimedinfocommand) | Command | сервер → клиент (по имени) |  | 7 | — | — |
| `30132` | [SeasonPassStatusCommand](commands.md#seasonpassstatuscommand) | Command | сервер → клиент (наблюдалось) |  | 8 | разбирает | 0 / 32 |
| `5955` | [SeasonPointsInfoCommand](commands.md#seasonpointsinfocommand) | Command | сервер → клиент (наблюдалось) |  | 1 | разбирает | 0 / 35 |
| `6668` | [SectorControlBonusCommand](commands.md#sectorcontrolbonuscommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `6678` | [SectorControlCaptureParticipationCommand](commands.md#sectorcontrolcaptureparticipationcommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `7124` | [SectorControlDraftConfirmationCommand](commands.md#sectorcontroldraftconfirmationcommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `7125` | [SectorControlDraftConfirmationRequest](requests.md#sectorcontroldraftconfirmationrequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `7123` | [SectorControlErrorCommand](commands.md#sectorcontrolerrorcommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `527` | [SectorControlMatchDetailCommand](commands.md#sectorcontrolmatchdetailcommand) | Command | сервер → клиент (по имени) |  | 4 | — | — |
| `524` | [SectorControlMatchDetailRequest](requests.md#sectorcontrolmatchdetailrequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `6521` | [SectorControlMatchExitRequest](requests.md#sectorcontrolmatchexitrequest) | Request | клиент → сервер (по имени) |  | 0 | — | — |
| `525` | [SectorControlMatchJoinRequest](requests.md#sectorcontrolmatchjoinrequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `5255` | [SectorControlMatchLeaveQueueRequest](requests.md#sectorcontrolmatchleavequeuerequest) | Request | клиент → сервер (по имени) |  | 0 | — | — |
| `521` | [SectorControlMatchOverviewCommand](commands.md#sectorcontrolmatchoverviewcommand) | Command | сервер → клиент (по имени) |  | 5 | — | — |
| `523` | [SectorControlMatchOverviewModule](modules.md#sectorcontrolmatchoverviewmodule) | Module | вложенный модуль (внутри других пакетов) |  | 7 | — | — |
| `520` | [SectorControlMatchOverviewRequest](requests.md#sectorcontrolmatchoverviewrequest) | Request | клиент → сервер (по имени) |  | 0 | — | — |
| `6667` | [SectorControlMatchStateInfoCommand](commands.md#sectorcontrolmatchstateinfocommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `7770` | [SectorControlPlayerCountModule](modules.md#sectorcontrolplayercountmodule) | Module | вложенный модуль (внутри других пакетов) |  | 3 | — | — |
| `31105` | [SectorControlSectorStateCommand](commands.md#sectorcontrolsectorstatecommand) | Command | сервер → клиент (по имени) |  | 6 | — | — |
| `6669` | [SectorControlTicketCountCommand](commands.md#sectorcontrolticketcountcommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `21` | [ServerChangeCommand](commands.md#serverchangecommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `-20827` | [SetBonusInfo](other.md#setbonusinfo) | other | не определено (нет в записях, имя не говорит) |  | 2 | — | — |
| `87` | [SettingRemoveRequest](requests.md#settingremoverequest) | Request | клиент → сервер (по имени) |  | 2 | — | — |
| `85` | [SettingSetCommand](commands.md#settingsetcommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `84` | [SettingSetRequest](requests.md#settingsetrequest) | Request | клиент → сервер (по имени) |  | 3 | — | — |
| `88` | [SettingsOldFlashCommand](commands.md#settingsoldflashcommand) | Command | сервер → клиент (по имени) |  | 25 | — | — |
| `24313` | [ShipBoostEventAttributeModule](modules.md#shipboosteventattributemodule) | Module | вложенный модуль (внутри других пакетов) |  | 2 | — | — |
| `22994` | [ShipBoostEventBoostInfoCommand](commands.md#shipboosteventboostinfocommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `18347` | [ShipBoostEventInfoCommand](commands.md#shipboosteventinfocommand) | Command | сервер → клиент (наблюдалось) |  | 2 | — | 0 / 8 |
| `-24874` | [ShipBoostEventModule](modules.md#shipboosteventmodule) | Module | вложенный модуль (внутри других пакетов) |  | 6 | — | — |
| `-16613` | [ShipBoostEventUpdateInfoCommand](commands.md#shipboosteventupdateinfocommand) | Command | сервер → клиент (по имени) |  | 4 | — | — |
| `83` | [ShipCreateCommand](commands.md#shipcreatecommand) | Command | сервер → клиент (наблюдалось) |  | 22 | разбирает | 0 / 2158 |
| `17` | [ShipDeselectionCommand](commands.md#shipdeselectioncommand) | Command | сервер → клиент (наблюдалось) |  | 0 | разбирает | 0 / 245 |
| `31826` | [ShipDesignAddedCommand](commands.md#shipdesignaddedcommand) | Command | сервер → клиент (наблюдалось) |  | 1 | — | 0 / 1 |
| `2315` | [ShipDesignPack](other.md#shipdesignpack) | other | не определено (нет в записях, имя не говорит) |  | 1 | — | — |
| `30` | [ShipDestroyedCommand](commands.md#shipdestroyedcommand) | Command | сервер → клиент (наблюдалось) |  | 2 | разбирает | 0 / 1134 |
| `288` | [ShipExtensionsCommand](commands.md#shipextensionscommand) | Command | сервер → клиент (наблюдалось) |  | 2 | — | 0 / 134 |
| `12008` | [ShipIconModule](modules.md#shipiconmodule) | Module | вложенный модуль (внутри других пакетов) | PlayerAttributeModule | 2 | — | — |
| `49` | [ShipInitializationCommand](commands.md#shipinitializationcommand) | Command | сервер → клиент (наблюдалось) |  | 34 | разбирает | 0 / 42 |
| `52` | [ShipRemoveCommand](commands.md#shipremovecommand) | Command | сервер → клиент (наблюдалось) |  | 1 | разбирает | 0 / 2235 |
| `50` | [ShipSelectionCommand](commands.md#shipselectioncommand) | Command | сервер → клиент (наблюдалось) |  | 9 | разбирает | 0 / 936 |
| `165` | [ShipSelectRequest](requests.md#shipselectrequest) | Request | клиент → сервер (наблюдалось) |  | 8 | создаёт | 257 / 0 |
| `182` | [ShipSpawnChildSwarmCommand](commands.md#shipspawnchildswarmcommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `-28162` | [ShipUpgradeModuleUpdateCommand](commands.md#shipupgrademoduleupdatecommand) | Command | сервер → клиент (наблюдалось) |  | 3 | — | 0 / 807 |
| `1010` | [ShipWarpCanceledCommand](commands.md#shipwarpcanceledcommand) | Command | сервер → клиент (по имени) |  | 0 | разбирает | — |
| `1001` | [ShipWarpCompletedCommand](commands.md#shipwarpcompletedcommand) | Command | сервер → клиент (наблюдалось) |  | 1 | разбирает | 0 / 2 |
| `293` | [ShipWarpModule](modules.md#shipwarpmodule) | Module | вложенный модуль (внутри других пакетов) |  | 8 | упоминается | — |
| `1002` | [ShipWarpNotAllowedCommand](commands.md#shipwarpnotallowedcommand) | Command | сервер → клиент (по имени) |  | 0 | разбирает | — |
| `290` | [ShipWarpRequest](requests.md#shipwarprequest) | Request | клиент → сервер (наблюдалось) |  | 1 | создаёт | 2 / 0 |
| `1011` | [ShipWarpWindowCloseCommand](commands.md#shipwarpwindowclosecommand) | Command | сервер → клиент (по имени) |  | 0 | — | — |
| `291` | [ShipWarpWindowCommand](commands.md#shipwarpwindowcommand) | Command | сервер → клиент (наблюдалось) |  | 4 | упоминается | 0 / 3 |
| `-29185` | [ShopItemBuyCommand](commands.md#shopitembuycommand) | Command | сервер → клиент (по имени) |  | 21 | — | — |
| `3356` | [ShopItemBuyRequest](requests.md#shopitembuyrequest) | Request | клиент → сервер (по имени) |  | 7 | — | — |
| `22938` | [ShopItemCommand](commands.md#shopitemcommand) | Command | сервер → клиент (по имени) |  | 26 | — | — |
| `15386` | [ShopItemLevelDataCommand](commands.md#shopitemleveldatacommand) | Command | сервер → клиент (по имени) |  | 6 | — | — |
| `3915` | [ShopItemListCommand](commands.md#shopitemlistcommand) | Command | сервер → клиент (наблюдалось) |  | 4 | — | 0 / 32 |
| `9429` | [ShopItemListRequest](requests.md#shopitemlistrequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `-5076` | [ShopLabelPrompt](other.md#shoplabelprompt) | other | не определено (нет в записях, имя не говорит) |  | 2 | — | — |
| `-7755` | [ShowClanInfoCommand](commands.md#showclaninfocommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `-20601` | [ShowClanInfoRequest](requests.md#showclaninforequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `-15679` | [SingleDroneEquipmentMsg](other.md#singledroneequipmentmsg) | other | не определено (нет в записях, имя не говорит) |  | 15 | — | — |
| `7085` | [SkillTreeInfoCommand](commands.md#skilltreeinfocommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `30871` | [SkillTreeListCommand](commands.md#skilltreelistcommand) | Command | сервер → клиент (по имени) |  | 6 | — | — |
| `28764` | [SkillTreeListRequest](requests.md#skilltreelistrequest) | Request | клиент → сервер (по имени) |  | 0 | — | — |
| `-31020` | [SkylabActionRequest](requests.md#skylabactionrequest) | Request | клиент → сервер (по имени) |  | 11 | — | — |
| `1889` | [SkylabActiveRobotsLeftTimeCommand](commands.md#skylabactiverobotslefttimecommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `28926` | [SkylabCollectorInfoCommand](commands.md#skylabcollectorinfocommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `31128` | [SkylabMainViewCommand](commands.md#skylabmainviewcommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `-32467` | [SkylabMainViewModuleCommand](commands.md#skylabmainviewmodulecommand) | Command | сервер → клиент (по имени) |  | 7 | — | — |
| `-6027` | [SkylabModuleProductivityCommand](commands.md#skylabmoduleproductivitycommand) | Command | сервер → клиент (по имени) |  | 8 | — | — |
| `12887` | [SkylabModuleUpgradeCommand](commands.md#skylabmoduleupgradecommand) | Command | сервер → клиент (по имени) |  | 7 | — | — |
| `-5900` | [SkylabPurchaseRobotRequest](requests.md#skylabpurchaserobotrequest) | Request | клиент → сервер (по имени) |  | 2 | — | — |
| `2858` | [SkylabRobotPriceCommand](commands.md#skylabrobotpricecommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `24876` | [SkylabStorageInfoCommand](commands.md#skylabstorageinfocommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `25850` | [SkylabStorageOreCommand](commands.md#skylabstorageorecommand) | Command | сервер → клиент (по имени) |  | 4 | — | — |
| `12836` | [SkylabUnifiedReceiptCommand](commands.md#skylabunifiedreceiptcommand) | Command | сервер → клиент (по имени) |  | 7 | — | — |
| `-21175` | [SkylabViewModuleBackCommand](commands.md#skylabviewmodulebackcommand) | Command | сервер → клиент (по имени) |  | 6 | — | — |
| `-22195` | [SkylabViewModuleRequest](requests.md#skylabviewmodulerequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `-1386` | [SkylabXenoInfoCommand](commands.md#skylabxenoinfocommand) | Command | сервер → клиент (по имени) |  | 4 | — | — |
| `-18673` | [SlotBarConfigSetRequest](requests.md#slotbarconfigsetrequest) | Request | клиент → сервер (наблюдалось) |  | 5 | создаёт | 1 / 0 |
| `15188` | [SlotBarInitializationCommand](commands.md#slotbarinitializationcommand) | Command | сервер → клиент (по имени) |  | 5 | упоминается | — |
| `-12099` | [SlotInfoCommand](commands.md#slotinfocommand) | Command | сервер → клиент (по имени) |  | 2 | упоминается | — |
| `-1121` | [SoundTriggerModule](modules.md#soundtriggermodule) | Module | вложенный модуль (внутри других пакетов) |  | 2 | — | — |
| `190` | [SpaceBallInitializeScoreCommand](commands.md#spaceballinitializescorecommand) | Command | сервер → клиент (по имени) |  | 5 | — | — |
| `191` | [SpaceBallUpdateScoreCommand](commands.md#spaceballupdatescorecommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `192` | [SpaceBallUpdateSpeedCommand](commands.md#spaceballupdatespeedcommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `5504` | [SpacePlagueBossSummoningProgressCommand](commands.md#spaceplaguebosssummoningprogresscommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `14333` | [SpacePlagueCounterDataModule](modules.md#spaceplaguecounterdatamodule) | Module | вложенный модуль (внутри других пакетов) |  | 3 | — | — |
| `-6959` | [SpacePlagueInfectionStatusCommand](commands.md#spaceplagueinfectionstatuscommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `20900` | [SpacePlagueRatingStatusCommand](commands.md#spaceplagueratingstatuscommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `-4760` | [SpacePlagueStatusCommand](commands.md#spaceplaguestatuscommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `8799` | [SpaceSearchEventsCommand](commands.md#spacesearcheventscommand) | Command | сервер → клиент (наблюдалось) |  | 3 | — | 0 / 1 |
| `-12212` | [SpaceSearchInfoCommand](commands.md#spacesearchinfocommand) | Command | сервер → клиент (наблюдалось) |  | 5 | — | 0 / 355 |
| `-2653` | [SpaceSearchMissionListCommand](commands.md#spacesearchmissionlistcommand) | Command | сервер → клиент (наблюдалось) |  | 1 | разбирает | 0 / 20 |
| `-25467` | [SpaceSearchRequest](requests.md#spacesearchrequest) | Request | клиент → сервер (наблюдалось) |  | 3 | создаёт | 1413 / 0 |
| `29426` | [SpaceSearchSectorRewards](other.md#spacesearchsectorrewards) | other | не определено (нет в записях, имя не говорит) |  | 4 | — | — |
| `-8852` | [SpaceSearchSectorRewardsCommand](commands.md#spacesearchsectorrewardscommand) | Command | сервер → клиент (наблюдалось) |  | 1 | разбирает | 0 / 39 |
| `8256` | [SpaceStationCommand](commands.md#spacestationcommand) | Command | сервер → клиент (наблюдалось) |  | 5 | — | 0 / 11 |
| `396` | [SpecialEventPaymentActorCommand](commands.md#specialeventpaymentactorcommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `17350` | [SpotLightPositionCommand](commands.md#spotlightpositioncommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `1150` | [StarmapStationCommand](commands.md#starmapstationcommand) | Command | сервер → клиент (наблюдалось) |  | 2 | — | 0 / 44 |
| `1151` | [StarmapStationInfo](other.md#starmapstationinfo) | other | не определено (нет в записях, имя не говорит) |  | 8 | — | — |
| `25904` | [StartCapsuleCollectCommand](commands.md#startcapsulecollectcommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `6017` | [StationModuleModule](modules.md#stationmodulemodule) | Module | вложенный модуль (внутри других пакетов) |  | 15 | — | — |
| `70` | [StatusModule](modules.md#statusmodule) | Module | вложенный модуль (внутри других пакетов) |  | 0 | — | — |
| `25998` | [StayinAlive](other.md#stayinalive) | other | сервер → клиент (наблюдалось) |  | 0 | упоминается | 0 / 466 |
| `-14584` | [StopCapsuleCollectCommand](commands.md#stopcapsulecollectcommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `28061` | [StrikeAndExitInfoCommand](commands.md#strikeandexitinfocommand) | Command | сервер → клиент (по имени) |  | 6 | — | — |
| `29541` | [StrikeAndExitInfoRequest](requests.md#strikeandexitinforequest) | Request | клиент → сервер (по имени) |  | 0 | — | — |
| `14238` | [StrikeAndExitMapInfoCommand](commands.md#strikeandexitmapinfocommand) | Command | сервер → клиент (по имени) |  | 13 | — | — |
| `-29514` | [StrikeAndExitRemoveScoreCommand](commands.md#strikeandexitremovescorecommand) | Command | сервер → клиент (по имени) |  | 0 | — | — |
| `-26419` | [StrikeAndExitScoreCommand](commands.md#strikeandexitscorecommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `-19570` | [SummonNPCRequest](requests.md#summonnpcrequest) | Request | клиент → сервер (по имени) |  | 2 | — | — |
| `28836` | [SynthesisCostLootCommand](commands.md#synthesiscostlootcommand) | Command | сервер → клиент (по имени) |  | 4 | — | — |
| `-24849` | [SynthesisGroupCommand](commands.md#synthesisgroupcommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `12881` | [SynthesisInventoryCommand](commands.md#synthesisinventorycommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `8372` | [SynthesisInventoryRequest](requests.md#synthesisinventoryrequest) | Request | клиент → сервер (по имени) |  | 0 | — | — |
| `23885` | [SynthesisItemRequest](requests.md#synthesisitemrequest) | Request | клиент → сервер (по имени) |  | 2 | — | — |
| `-4042` | [SynthesisListCommand](commands.md#synthesislistcommand) | Command | сервер → клиент (наблюдалось) |  | 1 | — | 0 / 32 |
| `23620` | [SynthesisModuleCommand](commands.md#synthesismodulecommand) | Command | сервер → клиент (по имени) |  | 5 | — | — |
| `29263` | [SynthesisModuleListCommand](commands.md#synthesismodulelistcommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `12465` | [TargetModule](modules.md#targetmodule) | Module | вложенный модуль (внутри других пакетов) | PlayerAttributeModule | 4 | разбирает | — |
| `-6150` | [TdmResultCommand](commands.md#tdmresultcommand) | Command | сервер → клиент (по имени) |  | 6 | — | — |
| `1527` | [TeamDeathMatchDetailCommand](commands.md#teamdeathmatchdetailcommand) | Command | сервер → клиент (по имени) |  | 11 | — | — |
| `1524` | [TeamDeathMatchDetailRequest](requests.md#teamdeathmatchdetailrequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `19521` | [TeamDeathMatchDraftConfirmationCommand](commands.md#teamdeathmatchdraftconfirmationcommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `7199` | [TeamDeathMatchDraftConfirmationRequest](requests.md#teamdeathmatchdraftconfirmationrequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `9131` | [TeamDeathMatchErrorCommand](commands.md#teamdeathmatcherrorcommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `-12685` | [TeamDeathMatchExitRequest](requests.md#teamdeathmatchexitrequest) | Request | клиент → сервер (по имени) |  | 0 | — | — |
| `1525` | [TeamDeathMatchJoinRequest](requests.md#teamdeathmatchjoinrequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `13255` | [TeamDeathMatchLeaveQueueRequest](requests.md#teamdeathmatchleavequeuerequest) | Request | клиент → сервер (по имени) |  | 0 | — | — |
| `1521` | [TeamDeathMatchOverviewCommand](commands.md#teamdeathmatchoverviewcommand) | Command | сервер → клиент (по имени) |  | 4 | — | — |
| `2521` | [TeamDeathMatchOverviewInitCommand](commands.md#teamdeathmatchoverviewinitcommand) | Command | сервер → клиент (по имени) |  | 4 | — | — |
| `1520` | [TeamDeathMatchOverviewInitRequest](requests.md#teamdeathmatchoverviewinitrequest) | Request | клиент → сервер (по имени) |  | 0 | — | — |
| `1523` | [TeamDeathMatchOverviewModule](modules.md#teamdeathmatchoverviewmodule) | Module | вложенный модуль (внутри других пакетов) |  | 8 | — | — |
| `-1217` | [TeamDeathMatchResultScreenCommand](commands.md#teamdeathmatchresultscreencommand) | Command | сервер → клиент (по имени) |  | 9 | — | — |
| `1724` | [TeamDeathMatchResultScreenPlayerModule](modules.md#teamdeathmatchresultscreenplayermodule) | Module | вложенный модуль (внутри других пакетов) |  | 8 | — | — |
| `1667` | [TeamDeathMatchStatusUpdateCommand](commands.md#teamdeathmatchstatusupdatecommand) | Command | сервер → клиент (по имени) |  | 6 | — | — |
| `73` | [TechActivationCommand](commands.md#techactivationcommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `69` | [TechActivationRequest](requests.md#techactivationrequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `74` | [TechDeactivationCommand](commands.md#techdeactivationcommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `72` | [TechStatusCommand](commands.md#techstatuscommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `71` | [TechStatusItemModule](modules.md#techstatusitemmodule) | Module | вложенный модуль (внутри других пакетов) |  | 3 | — | — |
| `68` | [TechTypeModule](modules.md#techtypemodule) | Module | вложенный модуль (внутри других пакетов) |  | 1 | — | — |
| `19553` | [TieredArenaEventInfoCommand](commands.md#tieredarenaeventinfocommand) | Command | сервер → клиент (по имени) |  | 6 | — | — |
| `-18962` | [TieredArenaEventReputationUpdateCommand](commands.md#tieredarenaeventreputationupdatecommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `2201` | [TieredArenaEventScheduleInfoCommand](commands.md#tieredarenaeventscheduleinfocommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `-17771` | [TieredArenaEventSelfReputationUpdateCommand](commands.md#tieredarenaeventselfreputationupdatecommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `13164` | [TieredArenaEventTierUpdateCommand](commands.md#tieredarenaeventtierupdatecommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `1426` | [TimerStateModule](modules.md#timerstatemodule) | Module | вложенный модуль (внутри других пакетов) |  | 1 | упоминается | — |
| `8269` | [TitleFrenzyInfoCommand](commands.md#titlefrenzyinfocommand) | Command | сервер → клиент (по имени) |  | 5 | — | — |
| `12298` | [TitleFrenzyOwnerUpdateCommand](commands.md#titlefrenzyownerupdatecommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `-10069` | [TitleFrenzyRankingInfoCommand](commands.md#titlefrenzyrankinginfocommand) | Command | сервер → клиент (по имени) |  | 5 | — | — |
| `-1136` | [TitleFrenzyRankingInfoModule](modules.md#titlefrenzyrankinginfomodule) | Module | вложенный модуль (внутри других пакетов) |  | 3 | — | — |
| `-21962` | [TitleFrenzyScheduleUpdateCommand](commands.md#titlefrenzyscheduleupdatecommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `-14909` | [TrackIntVariableModule](modules.md#trackintvariablemodule) | Module | вложенный модуль (внутри других пакетов) | TrackVariableModule | 2 | — | — |
| `-14524` | [TrackStringVariableModule](modules.md#trackstringvariablemodule) | Module | вложенный модуль (внутри других пакетов) | TrackVariableModule | 2 | — | — |
| `758` | [TrackVariableModule](modules.md#trackvariablemodule) | Module | вложенный модуль (внутри других пакетов) |  | 1 | — | — |
| `-3357` | [TrackVariableRequest](requests.md#trackvariablerequest) | Request | клиент → сервер (наблюдалось) |  | 1 | — | 73 / 0 |
| `130` | [TradeReplyCommand](commands.md#tradereplycommand) | Command | сервер → клиент (по имени) |  | 1 | разбирает | — |
| `81` | [TradeRequest](requests.md#traderequest) | Request | клиент → сервер (наблюдалось) |  | 0 | создаёт | 1 / 0 |
| `131` | [TradeSellOreRequest](requests.md#tradesellorerequest) | Request | клиент → сервер (наблюдалось) |  | 1 | создаёт | 12 / 0 |
| `9529` | [TrainingArenaPerformanceEntryCommand](commands.md#trainingarenaperformanceentrycommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `14371` | [TrainingArenaPerformanceInfoCommand](commands.md#trainingarenaperformanceinfocommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `-31548` | [TrainingArenaRankInfoCommand](commands.md#trainingarenarankinfocommand) | Command | сервер → клиент (наблюдалось) |  | 4 | — | 0 / 1 |
| `11588` | [TrainingArenaSeasonInfoCommand](commands.md#trainingarenaseasoninfocommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `24975` | [TrainingArenaSeasonRewardEntryCommand](commands.md#trainingarenaseasonrewardentrycommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `29342` | [TrainingGroundCancelRequest](requests.md#traininggroundcancelrequest) | Request | клиент → сервер (по имени) |  | 0 | — | — |
| `-1761` | [TrainingGroundConfirmationStatusCommand](commands.md#traininggroundconfirmationstatuscommand) | Command | сервер → клиент (по имени) | TrainingGroundStatusDataModule | 3 | — | — |
| `5658` | [TrainingGroundConfirmRequest](requests.md#traininggroundconfirmrequest) | Request | клиент → сервер (по имени) |  | 0 | — | — |
| `2313` | [TrainingGroundFightInfoCommand](commands.md#traininggroundfightinfocommand) | Command | сервер → клиент (по имени) |  | 10 | — | — |
| `-17486` | [TrainingGroundFightStatusCommand](commands.md#traininggroundfightstatuscommand) | Command | сервер → клиент (по имени) | TrainingGroundStatusDataModule | 7 | — | — |
| `1163` | [TrainingGroundLookingForOpponentStatusCommand](commands.md#traininggroundlookingforopponentstatuscommand) | Command | сервер → клиент (по имени) | TrainingGroundStatusDataModule | 1 | — | — |
| `-12741` | [TrainingGroundPlayerCombatStatusInfoCommand](commands.md#traininggroundplayercombatstatusinfocommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `31429` | [TrainingGroundPreparingForFightStatusCommand](commands.md#traininggroundpreparingforfightstatuscommand) | Command | сервер → клиент (по имени) | TrainingGroundStatusDataModule | 3 | — | — |
| `7320` | [TrainingGroundRegistrationStatusCommand](commands.md#traininggroundregistrationstatuscommand) | Command | сервер → клиент (по имени) | TrainingGroundStatusDataModule | 4 | — | — |
| `20197` | [TrainingGroundRegistrationUnavailableLowGearScoreCommand](commands.md#traininggroundregistrationunavailablelowgearscorecommand) | Command | сервер → клиент (по имени) | TrainingGroundStatusDataModule | 2 | — | — |
| `18412` | [TrainingGroundRegistrationUnavailableStatusCommand](commands.md#traininggroundregistrationunavailablestatuscommand) | Command | сервер → клиент (по имени) | TrainingGroundStatusDataModule | 2 | — | — |
| `-14898` | [TrainingGroundRemainingTimeToTimeoutCommand](commands.md#traininggroundremainingtimetotimeoutcommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `-18998` | [TrainingGroundRoundInfoCommand](commands.md#traininggroundroundinfocommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `-23362` | [TrainingGroundSignUpRequest](requests.md#traininggroundsignuprequest) | Request | клиент → сервер (по имени) |  | 0 | — | — |
| `2911` | [TrainingGroundStatusCommand](commands.md#traininggroundstatuscommand) | Command | сервер → клиент (наблюдалось) |  | 2 | — | 0 / 36 |
| `30307` | [TrainingGroundStatusDataModule](modules.md#traininggroundstatusdatamodule) | Module | вложенный модуль (внутри других пакетов) |  | 0 | — | — |
| `-13820` | [TrainingGroundSummingUpStatusCommand](commands.md#traininggroundsummingupstatuscommand) | Command | сервер → клиент (по имени) | TrainingGroundStatusDataModule | 8 | — | — |
| `5533` | [TrinityTrialsClaimPassRewardRequest](requests.md#trinitytrialsclaimpassrewardrequest) | Request | клиент → сервер (по имени) |  | 2 | — | — |
| `21304` | [TrinityTrialsDropLevelCommand](commands.md#trinitytrialsdroplevelcommand) | Command | сервер → клиент (по имени) |  | 12 | разбирает | — |
| `16949` | [TrinityTrialsDropLevelOptionalCommand](commands.md#trinitytrialsdropleveloptionalcommand) | Command | сервер → клиент (по имени) |  | 2 | разбирает | — |
| `5352` | [TrinityTrialsDropLevelOptionalRequest](requests.md#trinitytrialsdropleveloptionalrequest) | Request | клиент → сервер (по имени) |  | 2 | создаёт | — |
| `-8312` | [TrinityTrialsGateEnterRequest](requests.md#trinitytrialsgateenterrequest) | Request | клиент → сервер (наблюдалось) |  | 2 | создаёт | 1 / 0 |
| `-25136` | [TrinityTrialsGateWindowCommand](commands.md#trinitytrialsgatewindowcommand) | Command | сервер → клиент (наблюдалось) |  | 6 | разбирает | 0 / 1 |
| `-21602` | [TrinityTrialsPassCommand](commands.md#trinitytrialspasscommand) | Command | сервер → клиент (по имени) | PassEventCommand | 1 | — | — |
| `2275` | [TrinityTrialsRewardDescriptionCommand](commands.md#trinitytrialsrewarddescriptioncommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `8360` | [TrinityTrialsUIRequest](requests.md#trinitytrialsuirequest) | Request | клиент → сервер (по имени) |  | 1 | создаёт | — |
| `-10482` | [TupleThreeModule](modules.md#tuplethreemodule) | Module | вложенный модуль (внутри других пакетов) |  | 3 | — | — |
| `-24804` | [TupleTwoModule](modules.md#tupletwomodule) | Module | вложенный модуль (внутри других пакетов) |  | 2 | — | — |
| `120` | [UIArrowCommand](commands.md#uiarrowcommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `126` | [UIButtonActionCommand](commands.md#uibuttonactioncommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `125` | [UIButtonActionModule](modules.md#uibuttonactionmodule) | Module | вложенный модуль (внутри других пакетов) |  | 4 | — | — |
| `2749` | [UIButtonTriggerRequest](requests.md#uibuttontriggerrequest) | Request | клиент → сервер (наблюдалось) |  | 1 | создаёт | 134 / 0 |
| `114` | [UICamLockToCoordinatesCommand](commands.md#uicamlocktocoordinatescommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `112` | [UICamLockToHeroCommand](commands.md#uicamlocktoherocommand) | Command | сервер → клиент (по имени) |  | 0 | — | — |
| `113` | [UICamLockToShipCommand](commands.md#uicamlocktoshipcommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `-25400` | [UIFeatureBarCommand](commands.md#uifeaturebarcommand) | Command | сервер → клиент (по имени) |  | 4 | — | — |
| `-2765` | [UIItemAddHighlightCommand](commands.md#uiitemaddhighlightcommand) | Command | сервер → клиент (наблюдалось) |  | 4 | — | 0 / 277 |
| `-13652` | [UIItemRemoveHighlightCommand](commands.md#uiitemremovehighlightcommand) | Command | сервер → клиент (наблюдалось) |  | 3 | — | 0 / 277 |
| `-3317` | [UiItemSourceModule](modules.md#uiitemsourcemodule) | Module | вложенный модуль (внутри других пакетов) |  | 1 | — | — |
| `127` | [UILayerAdvertisementCommand](commands.md#uilayeradvertisementcommand) | Command | сервер → клиент (по имени) |  | 4 | — | — |
| `-21073` | [UILayoutCommand](commands.md#uilayoutcommand) | Command | сервер → клиент (наблюдалось) |  | 1 | — | 0 / 40 |
| `116` | [UIMinimapMarkerCommand](commands.md#uiminimapmarkercommand) | Command | сервер → клиент (по имени) |  | 5 | — | — |
| `115` | [UIMinimapNoiseCommand](commands.md#uiminimapnoisecommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `122` | [UIWindowActionCommand](commands.md#uiwindowactioncommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `123` | [UIWindowActionModule](modules.md#uiwindowactionmodule) | Module | вложенный модуль (внутри других пакетов) |  | 4 | — | — |
| `240` | [UIWindowBlockModeCommand](commands.md#uiwindowblockmodecommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `117` | [UIWindowCreateCommand](commands.md#uiwindowcreatecommand) | Command | сервер → клиент (по имени) |  | 5 | — | — |
| `118` | [UIWindowDestroyCommand](commands.md#uiwindowdestroycommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `119` | [UIWindowNextPageRequest](requests.md#uiwindownextpagerequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `342` | [UIWindowSettingModule](modules.md#uiwindowsettingmodule) | Module | вложенный модуль (внутри других пакетов) |  | 4 | — | — |
| `340` | [UIWindowSettingsCommand](commands.md#uiwindowsettingscommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `341` | [UIWindowSettingsRequest](requests.md#uiwindowsettingsrequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `-28689` | [UIWindowUpdateRequest](requests.md#uiwindowupdaterequest) | Request | клиент → сервер (наблюдалось) |  | 6 | создаёт | 230 / 0 |
| `6018` | [UnequipModuleRequest](requests.md#unequipmodulerequest) | Request | клиент → сервер (по имени) |  | 2 | — | — |
| `-5551` | [UnstableAttributeModule](modules.md#unstableattributemodule) | Module | вложенный модуль (внутри других пакетов) |  | 2 | — | — |
| `-21036` | [UnstableModuleModule](modules.md#unstablemodulemodule) | Module | вложенный модуль (внутри других пакетов) |  | 9 | — | — |
| `-27549` | [UnstableModuleRecycleRequest](requests.md#unstablemodulerecyclerequest) | Request | клиент → сервер (по имени) |  | 2 | — | — |
| `-31253` | [UnstableModuleRecycleResultCommand](commands.md#unstablemodulerecycleresultcommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `12847` | [UnstableModuleRerollRequest](requests.md#unstablemodulererollrequest) | Request | клиент → сервер (по имени) |  | 3 | — | — |
| `23166` | [UnstableModuleRestabiliseRequest](requests.md#unstablemodulerestabiliserequest) | Request | клиент → сервер (по имени) |  | 2 | — | — |
| `-9193` | [UnstableModuleRestabilizeResultCommand](commands.md#unstablemodulerestabilizeresultcommand) | Command | сервер → клиент (по имени) |  | 4 | — | — |
| `20940` | [UnstableModulesListCommand](commands.md#unstablemoduleslistcommand) | Command | сервер → клиент (наблюдалось) |  | 4 | — | 0 / 918 |
| `-15534` | [UnstableModulesShardCommand](commands.md#unstablemodulesshardcommand) | Command | сервер → клиент (наблюдалось) |  | 2 | — | 0 / 920 |
| `6966` | [UpdateCargoSpaceCommand](commands.md#updatecargospacecommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `-26587` | [UpdateEventSummaryScoreCommand](commands.md#updateeventsummaryscorecommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `136` | [UpdateItemModule](modules.md#updateitemmodule) | Module | вложенный модуль (внутри других пакетов) |  | 2 | упоминается | — |
| `25503` | [UpdateNamFIagCommand](commands.md#updatenamfiagcommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `23938` | [UpdateNamFIagRequest](requests.md#updatenamfiagrequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `-23600` | [UpdateSpaceSearchKeyCommand](commands.md#updatespacesearchkeycommand) | Command | сервер → клиент (наблюдалось) |  | 1 | упоминается | 0 / 1361 |
| `2413` | [UpLevelSkillTreeCommand](commands.md#uplevelskilltreecommand) | Command | сервер → клиент (по имени) |  | 5 | — | — |
| `32223` | [UpLevelSkillTreeRequest](requests.md#uplevelskilltreerequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `2748` | [UridiumBankClaimCommand](commands.md#uridiumbankclaimcommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `-3089` | [UridiumBankClaimRequest](requests.md#uridiumbankclaimrequest) | Request | клиент → сервер (по имени) |  | 0 | — | — |
| `-16089` | [UridiumBankInfoCommand](commands.md#uridiumbankinfocommand) | Command | сервер → клиент (наблюдалось) |  | 6 | — | 0 / 37 |
| `29646` | [UserInventoryModule](modules.md#userinventorymodule) | Module | сервер → клиент (наблюдалось) |  | 4 | — | 0 / 32 |
| `800` | [UserKeyBindingsModule](modules.md#userkeybindingsmodule) | Module | вложенный модуль (внутри других пакетов) |  | 4 | — | — |
| `801` | [UserKeyBindingsUpdate](other.md#userkeybindingsupdate) | other | оба направления (наблюдалось) |  | 2 | разбирает | 55 / 40 |
| `-28388` | [UserMessageAuctionInfoCommand](commands.md#usermessageauctioninfocommand) | Command | сервер → клиент (по имени) | AbsUserMessageInfoCommand | 6 | — | — |
| `-22978` | [UserMessageClanInfoCommand](commands.md#usermessageclaninfocommand) | Command | сервер → клиент (по имени) | AbsUserMessageInfoCommand | 4 | — | — |
| `-26254` | [UserMessageDeleteCommand](commands.md#usermessagedeletecommand) | Command | сервер → клиент (по имени) |  | 8 | — | — |
| `-10256` | [UserMessageDeleteRequest](requests.md#usermessagedeleterequest) | Request | клиент → сервер (по имени) |  | 2 | — | — |
| `31296` | [UserMessageGetTargetCommand](commands.md#usermessagegettargetcommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `24577` | [UserMessageGetTargetRequest](requests.md#usermessagegettargetrequest) | Request | клиент → сервер (по имени) |  | 0 | — | — |
| `28038` | [UserMessageInboxListCommand](commands.md#usermessageinboxlistcommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `498` | [UserMessageInboxListRequest](requests.md#usermessageinboxlistrequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `28909` | [UserMessageInfoCommand](commands.md#usermessageinfocommand) | Command | сервер → клиент (по имени) | AbsUserMessageInfoCommand | 12 | — | — |
| `22110` | [UserMessageInfoInfoCommand](commands.md#usermessageinfoinfocommand) | Command | сервер → клиент (по имени) | AbsUserMessageInfoCommand | 1 | — | — |
| `-12003` | [UserMessageInitCommand](commands.md#usermessageinitcommand) | Command | сервер → клиент (по имени) |  | 4 | — | — |
| `32272` | [UserMessageInitRequest](requests.md#usermessageinitrequest) | Request | клиент → сервер (по имени) |  | 0 | — | — |
| `-15357` | [UserMessageLootCommand](commands.md#usermessagelootcommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `-28300` | [UserMessageLootRequest](requests.md#usermessagelootrequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `6630` | [UserMessageNewCommand](commands.md#usermessagenewcommand) | Command | сервер → клиент (наблюдалось) |  | 2 | — | 0 / 32 |
| `15416` | [UserMessageNoteAddCommand](commands.md#usermessagenoteaddcommand) | Command | сервер → клиент (по имени) |  | 4 | — | — |
| `-24728` | [UserMessageNoteAddRequest](requests.md#usermessagenoteaddrequest) | Request | клиент → сервер (по имени) |  | 2 | — | — |
| `7594` | [UserMessageNoteDeleteCommand](commands.md#usermessagenotedeletecommand) | Command | сервер → клиент (по имени) |  | 5 | — | — |
| `19419` | [UserMessageNoteDeleteRequest](requests.md#usermessagenotedeleterequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `-7672` | [UserMessageNoteInfoCommand](commands.md#usermessagenoteinfocommand) | Command | сервер → клиент (по имени) |  | 4 | — | — |
| `10123` | [UserMessageNoteListCommand](commands.md#usermessagenotelistcommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `-23193` | [UserMessageNoteListRequest](requests.md#usermessagenotelistrequest) | Request | клиент → сервер (по имени) |  | 0 | — | — |
| `12427` | [UserMessageNoteUpdateCommand](commands.md#usermessagenoteupdatecommand) | Command | сервер → клиент (по имени) |  | 4 | — | — |
| `-24586` | [UserMessageNoteUpdateRequest](requests.md#usermessagenoteupdaterequest) | Request | клиент → сервер (по имени) |  | 3 | — | — |
| `-21676` | [UserMessageOutboxListCommand](commands.md#usermessageoutboxlistcommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `6737` | [UserMessageOutboxListRequest](requests.md#usermessageoutboxlistrequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `-30420` | [UserMessageParentInfoCommand](commands.md#usermessageparentinfocommand) | Command | сервер → клиент (по имени) |  | 9 | — | — |
| `-23077` | [UserMessageSendCommand](commands.md#usermessagesendcommand) | Command | сервер → клиент (по имени) |  | 5 | — | — |
| `-25160` | [UserMessageSendRequest](requests.md#usermessagesendrequest) | Request | клиент → сервер (по имени) |  | 7 | — | — |
| `-24331` | [UserMessageSystemInfoCommand](commands.md#usermessagesysteminfocommand) | Command | сервер → клиент (по имени) | AbsUserMessageInfoCommand | 2 | — | — |
| `1807` | [UserMessageTargetInfoCommand](commands.md#usermessagetargetinfocommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `-25382` | [UserMessageUpdateStatusCommand](commands.md#usermessageupdatestatuscommand) | Command | сервер → клиент (по имени) |  | 8 | — | — |
| `29106` | [UserMessageUpdateStatusRequest](requests.md#usermessageupdatestatusrequest) | Request | клиент → сервер (по имени) |  | 3 | — | — |
| `-18328` | [UserSettingsCommand](commands.md#usersettingscommand) | Command | сервер → клиент (наблюдалось) |  | 6 | разбирает | 0 / 40 |
| `667` | [VersionCommand](commands.md#versioncommand) | Command | сервер → клиент (наблюдалось) |  | 2 | разбирает | 0 / 33 |
| `666` | [VersionRequest](requests.md#versionrequest) | Request | клиент → сервер (наблюдалось) |  | 1 | создаёт разбирает | 33 / 0 |
| `2270` | [VideoWindowCreateCommand](commands.md#videowindowcreatecommand) | Command | сервер → клиент (по имени) |  | 6 | — | — |
| `2271` | [VideoWindowNextPageCommand](commands.md#videowindownextpagecommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `2272` | [VideoWindowRemoveCommand](commands.md#videowindowremovecommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `-27131` | [VIPMerchantExchangeBuyCommand](commands.md#vipmerchantexchangebuycommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `-25739` | [VIPMerchantExchangeBuyRequest](requests.md#vipmerchantexchangebuyrequest) | Request | клиент → сервер (по имени) |  | 0 | — | — |
| `-5345` | [VIPMerchantExchangeInfoCommand](commands.md#vipmerchantexchangeinfocommand) | Command | сервер → клиент (наблюдалось) |  | 4 | — | 0 / 16 |
| `23551` | [VIPMerchantExchangeInsufficientResourcesCommand](commands.md#vipmerchantexchangeinsufficientresourcescommand) | Command | сервер → клиент (по имени) |  | 0 | — | — |
| `-30805` | [VIPMerchantExchangeItemModule](modules.md#vipmerchantexchangeitemmodule) | Module | вложенный модуль (внутри других пакетов) |  | 3 | — | — |
| `-17272` | [VIPMerchantExchangeModule](modules.md#vipmerchantexchangemodule) | Module | вложенный модуль (внутри других пакетов) |  | 6 | — | — |
| `-4443` | [VIPMerchantExchangePackageUpdateCommand](commands.md#vipmerchantexchangepackageupdatecommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `15551` | [VIPMerchantExchangeRequest](requests.md#vipmerchantexchangerequest) | Request | клиент → сервер (по имени) |  | 1 | — | — |
| `280` | [VisualModifierCommand](commands.md#visualmodifiercommand) | Command | сервер → клиент (наблюдалось) |  | 6 | разбирает | 0 / 330 |
| `23344` | [VoyagersClaimPassRewardRequest](requests.md#voyagersclaimpassrewardrequest) | Request | клиент → сервер (по имени) |  | 2 | — | — |
| `10171` | [VoyagersGateEnterRequest](requests.md#voyagersgateenterrequest) | Request | клиент → сервер (по имени) |  | 2 | — | — |
| `-469` | [VoyagersGateStarRewardCommand](commands.md#voyagersgatestarrewardcommand) | Command | сервер → клиент (по имени) |  | 4 | — | — |
| `-15494` | [VoyagersGateWindowCommand](commands.md#voyagersgatewindowcommand) | Command | сервер → клиент (по имени) |  | 9 | — | — |
| `2266` | [VoyagersPassCommand](commands.md#voyagerspasscommand) | Command | сервер → клиент (по имени) | PassEventCommand | 1 | — | — |
| `17654` | [VoyagersUIRequest](requests.md#voyagersuirequest) | Request | клиент → сервер (по имени) |  | 0 | — | — |
| `-9413` | [WarGameExitRequest](requests.md#wargameexitrequest) | Request | клиент → сервер (по имени) |  | 0 | — | — |
| `3770` | [WarGameInitLobbyCommand](commands.md#wargameinitlobbycommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `-27881` | [WarGameInitLobbyRequest](requests.md#wargameinitlobbyrequest) | Request | клиент → сервер (по имени) |  | 0 | — | — |
| `-10711` | [WarGameJoinRequest](requests.md#wargamejoinrequest) | Request | клиент → сервер (по имени) |  | 0 | — | — |
| `-24166` | [WarGameLeaveQueueRequest](requests.md#wargameleavequeuerequest) | Request | клиент → сервер (по имени) |  | 0 | — | — |
| `8723` | [WarGameLobbyStatusModule](modules.md#wargamelobbystatusmodule) | Module | вложенный модуль (внутри других пакетов) |  | 3 | — | — |
| `28003` | [WarGameScoreUpdateCommand](commands.md#wargamescoreupdatecommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `32165` | [WarGameStatusUpdateCommand](commands.md#wargamestatusupdatecommand) | Command | сервер → клиент (по имени) |  | 6 | — | — |
| `-3470` | [WarGameTeamCountUpdateCommand](commands.md#wargameteamcountupdatecommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `-11366` | [WildcardMessageModule](modules.md#wildcardmessagemodule) | Module | вложенный модуль (внутри других пакетов) | MessageModule | 2 | — | — |
| `121` | [WindowIDModule](modules.md#windowidmodule) | Module | вложенный модуль (внутри других пакетов) |  | 1 | — | — |
| `12825` | [WindowItemCommand](commands.md#windowitemcommand) | Command | сервер → клиент (наблюдалось) | ItemCommand | 8 | упоминается | 0 / 32233 |
| `272` | [WindowSettingsModule](modules.md#windowsettingsmodule) | Module | вложенный модуль (внутри других пакетов) |  | 3 | упоминается | — |
| `268` | [WindowSettingsRequest](requests.md#windowsettingsrequest) | Request | клиент → сервер (наблюдалось) |  | 15 | разбирает | 29 / 0 |
| `6277` | [WordPuzzleLetterAchievedCommand](commands.md#wordpuzzleletterachievedcommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `6279` | [WordPuzzleLetterModule](modules.md#wordpuzzlelettermodule) | Module | вложенный модуль (внутри других пакетов) |  | 2 | — | — |
| `6278` | [WordPuzzleWindowInitCommand](commands.md#wordpuzzlewindowinitcommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `-31840` | [WorldBossCompletionModule](modules.md#worldbosscompletionmodule) | Module | вложенный модуль (внутри других пакетов) |  | 5 | — | — |
| `20672` | [WorldBossInfoCommand](commands.md#worldbossinfocommand) | Command | сервер → клиент (по имени) |  | 10 | — | — |
| `4480` | [WorldBossInfoUpdateCommand](commands.md#worldbossinfoupdatecommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `13941` | [WorldBossRankingInfoCommand](commands.md#worldbossrankinginfocommand) | Command | сервер → клиент (наблюдалось) |  | 6 | — | 0 / 1 |
| `-24471` | [WorldBossRankingInfoModule](modules.md#worldbossrankinginfomodule) | Module | вложенный модуль (внутри других пакетов) |  | 4 | — | — |
| `-18294` | [WorldBossRankingRewardsInfoCommand](commands.md#worldbossrankingrewardsinfocommand) | Command | сервер → клиент (по имени) |  | 2 | — | — |
| `10824` | [WorldBossRewardModule](modules.md#worldbossrewardmodule) | Module | вложенный модуль (внутри других пакетов) |  | 1 | — | — |
| `19729` | [WorldBossRewardsInfoCommand](commands.md#worldbossrewardsinfocommand) | Command | сервер → клиент (по имени) |  | 3 | — | — |
| `32603` | [WorldBossRewardsTierUpdateCommand](commands.md#worldbossrewardstierupdatecommand) | Command | сервер → клиент (по имени) |  | 1 | — | — |
| `13260` | [XenoResonatorConfigRequest](requests.md#xenoresonatorconfigrequest) | Request | клиент → сервер (наблюдалось) |  | 0 | — | 2 / 0 |
| `-17883` | [XenoResonatorConfigResult](other.md#xenoresonatorconfigresult) | other | сервер → клиент (наблюдалось) |  | 2 | — | 0 / 5 |
| `-26645` | [XenoResonatorEffect](other.md#xenoresonatoreffect) | other | не определено (нет в записях, имя не говорит) |  | 0 | — | — |
| `-6582` | [XenoResonatorEffectConfigModule](modules.md#xenoresonatoreffectconfigmodule) | Module | вложенный модуль (внутри других пакетов) |  | 5 | — | — |
| `-22398` | [XenoResonatorEffectRequest](requests.md#xenoresonatoreffectrequest) | Request | клиент → сервер (по имени) |  | 3 | — | — |
| `-19409` | [XenoResonatorEffectResult](other.md#xenoresonatoreffectresult) | other | не определено (нет в записях, имя не говорит) |  | 5 | — | — |
| `20921` | [XenoResonatorGemConfigModule](modules.md#xenoresonatorgemconfigmodule) | Module | вложенный модуль (внутри других пакетов) |  | 3 | — | — |
| `17772` | [XenoResonatorInventoryRequest](requests.md#xenoresonatorinventoryrequest) | Request | клиент → сервер (наблюдалось) |  | 0 | — | 3 / 0 |
| `-7727` | [XenoResonatorInventoryResult](other.md#xenoresonatorinventoryresult) | other | сервер → клиент (наблюдалось) |  | 4 | — | 0 / 3 |
| `-28802` | [XenoResonatorLevelConfigModule](modules.md#xenoresonatorlevelconfigmodule) | Module | вложенный модуль (внутри других пакетов) |  | 5 | — | — |
| `11626` | [XenoResonatorSlotModule](modules.md#xenoresonatorslotmodule) | Module | вложенный модуль (внутри других пакетов) |  | 4 | — | — |
| `5102` | [XenoResonatorUpgradeRequest](requests.md#xenoresonatorupgraderequest) | Request | клиент → сервер (по имени) |  | 2 | — | — |
| `-29809` | [XenoResonatorUpgradeResult](other.md#xenoresonatorupgraderesult) | other | не определено (нет в записях, имя не говорит) |  | 5 | — | — |
