<!-- Сгенерировано tools/protocol_doc.py из reference/protocol/packets-2026-11-18.json (сборка клиента 53972741, 2026-11-18); не править руками. -->

# Константы пакетов (значения перечислений)

2444 констант в 190 типах.


## [AchievementEarnedCommand](commands.md#achievementearnedcommand)

| имя | тип | значение |
|---|---|---|
| `BARGAINSTATE_USER_NOT_ELIGIBLE_YET` | int | `0` |
| `BARGAINSTATE_PENDING` | int | `1` |
| `BARGAINSTATE_USED` | int | `2` |
| `BARGAINSTATE_NO_OFFER` | int | `3` |
| `BARGAINSTATE__MAX` | int | `4` |

## [ActivationRequest](requests.md#activationrequest)

| имя | тип | значение |
|---|---|---|
| `ACTIVATIONTYPE_ROBOT` | int | `0` |
| `ACTIVATIONTYPE_ROBOT_CANCEL` | int | `1` |
| `ACTIVATIONTYPE_EMP` | int | `2` |
| `ACTIVATIONTYPE_SMARTBOMB` | int | `3` |
| `ACTIVATIONTYPE_INSTASHIELD` | int | `4` |
| `ACTIVATIONTYPE_CPU_CLOAK` | int | `5` |
| `ACTIVATIONTYPE_INSTANTREPAIR` | int | `6` |
| `ACTIVATIONTYPE_WIZARD` | int | `7` |
| `ACTIVATIONTYPE_PRANK` | int | `8` |
| `ACTIVATIONTYPE_CPU_JUMP` | int | `9` |
| `ACTIVATIONTYPE_ADVANCED_JUMP_CPU` | int | `10` |
| `ACTIVATIONTYPE_HELLSTORM` | int | `11` |
| `ACTIVATIONTYPE_FIREWORK_IGNITE` | int | `12` |
| `ACTIVATIONTYPE__MAX` | int | `13` |

## [ActivationStatedRequest](requests.md#activationstatedrequest)

| имя | тип | значение |
|---|---|---|
| `ACTIVATIONTYPE_AUTOROCKET` | int | `0` |
| `ACTIVATIONTYPE_ROCKET_LAUNCHER_CPU` | int | `1` |
| `ACTIVATIONTYPE_CPU_AIM` | int | `2` |
| `ACTIVATIONTYPE__MAX` | int | `3` |

## [AlignmentModule](modules.md#alignmentmodule)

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

## [AmmunitionBuyCommand](commands.md#ammunitionbuycommand)

| имя | тип | значение |
|---|---|---|
| `TRANSACTIONSTATUS_SUCCESSFULL` | int | `0` |
| `TRANSACTIONSTATUS_NOT_ENOUGH_CREDITS` | int | `1` |
| `TRANSACTIONSTATUS_NOT_ENOUGH_URIDIUM` | int | `2` |
| `TRANSACTIONSTATUS_NOT_ENOUGH_SPACE` | int | `3` |
| `TRANSACTIONSTATUS__MAX` | int | `4` |

## [AmmunitionEmptyCommand](commands.md#ammunitionemptycommand)

| имя | тип | значение |
|---|---|---|
| `AMMUNITIONTYPE_LASER` | int | `0` |
| `AMMUNITIONTYPE_ROCKET` | int | `1` |
| `AMMUNITIONTYPE_MINES` | int | `2` |
| `AMMUNITIONTYPE__MAX` | int | `3` |

## [AmmunitionFallbackCommand](commands.md#ammunitionfallbackcommand)

| имя | тип | значение |
|---|---|---|
| `AMMUNITIONTYPE_LASER` | int | `0` |
| `AMMUNITIONTYPE_ROCKET` | int | `1` |
| `AMMUNITIONTYPE_MINES` | int | `2` |
| `AMMUNITIONTYPE__MAX` | int | `3` |

## [AmmunitionPrizeItem](other.md#ammunitionprizeitem)

| имя | тип | значение |
|---|---|---|
| `CURRENCYTYPE_URIDIUM` | int | `0` |
| `CURRENCYTYPE_CREDIT` | int | `1` |
| `CURRENCYTYPE__MAX` | int | `2` |

## [AmmunitionTypeModule](modules.md#ammunitiontypemodule)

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

## [ApotheosisProgressCommand](commands.md#apotheosisprogresscommand)

| имя | тип | значение |
|---|---|---|
| `PHASE_WAITING` | int | `0` |
| `PHASE_COLLECTING` | int | `1` |
| `PHASE_BOSS` | int | `2` |
| `PHASE__MAX` | int | `3` |

## [ArenaStatusCommand](commands.md#arenastatuscommand)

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

## [ArgStackCommand](commands.md#argstackcommand)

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

## [AssemblyRecipeUnavailableStatusModule](modules.md#assemblyrecipeunavailablestatusmodule)

| имя | тип | значение |
|---|---|---|
| `RECIPEUNAVAILABLETYPE_ALREADY_OWNS_ITEM_MAX_AMOUNT` | int | `0` |
| `RECIPEUNAVAILABLETYPE_ALREADY_USED_RECIPE` | int | `1` |
| `RECIPEUNAVAILABLETYPE_ALREADY_USED_RECIPE_LIMIT` | int | `2` |
| `RECIPEUNAVAILABLETYPE__MAX` | int | `3` |

## [AssemblySetFilterRequest](requests.md#assemblysetfilterrequest)

| имя | тип | значение |
|---|---|---|
| `FILTERTYPE_ASSEMBLY` | int | `0` |
| `FILTERTYPE_UPGRADE` | int | `1` |
| `FILTERTYPE_DISASSEMBLY` | int | `2` |
| `FILTERTYPE__MAX` | int | `3` |

## [AssemblyWindowSettingsModule](modules.md#assemblywindowsettingsmodule)

| имя | тип | значение |
|---|---|---|
| `FILTERTYPE_ASSEMBLY` | int | `0` |
| `FILTERTYPE_UPGRADE` | int | `1` |
| `FILTERTYPE_DISASSEMBLY` | int | `2` |
| `FILTERTYPE__MAX` | int | `3` |

## [AssetTypeModule](modules.md#assettypemodule)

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

## [AttackRangeExceededCommand](commands.md#attackrangeexceededcommand)

| имя | тип | значение |
|---|---|---|
| `ATTACKTYPE_LASER` | int | `0` |
| `ATTACKTYPE_ROCKET` | int | `1` |
| `ATTACKTYPE_HELLSTORM` | int | `2` |
| `ATTACKTYPE_MISC` | int | `3` |
| `ATTACKTYPE_CANNON` | int | `4` |
| `ATTACKTYPE__MAX` | int | `5` |

## [AttackTypeModule](modules.md#attacktypemodule)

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

## [AttributeSpaceUpdateCommand](commands.md#attributespaceupdatecommand)

| имя | тип | значение |
|---|---|---|
| `SPACETYPE_CARGO` | int | `0` |
| `SPACETYPE_BATTERIES` | int | `1` |
| `SPACETYPE_ROCKETS` | int | `2` |
| `SPACETYPE__MAX` | int | `3` |

## [AutopilotStatus](other.md#autopilotstatus)

| имя | тип | значение |
|---|---|---|
| `AUTO_STATUS_START` | int | `0` |
| `AUTO_STATUS_STOP` | int | `1` |
| `AUTO_STATUS__MAX` | int | `2` |

## [BaseStackCommand](commands.md#basestackcommand)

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

## [BattlePassKeyExchangeInfoCommand](commands.md#battlepasskeyexchangeinfocommand)

| имя | тип | значение |
|---|---|---|
| `EXCHANGETYPE_BattlePass` | int | `0` |
| `EXCHANGETYPE_ANewHope` | int | `1` |
| `EXCHANGETYPE_ReturnOfHero` | int | `2` |
| `EXCHANGETYPE__MAX` | int | `3` |

## [BattleStationErrorCommand](commands.md#battlestationerrorcommand)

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

## [BoostedAttributeTypeModule](modules.md#boostedattributetypemodule)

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

## [ButtonIDModule](modules.md#buttonidmodule)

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

## [CaptchaBoxModule](modules.md#captchaboxmodule)

| имя | тип | значение |
|---|---|---|
| `EBOXTYPE_BLACK` | int | `0` |
| `EBOXTYPE_RED` | int | `1` |
| `EBOXTYPE__MAX` | int | `2` |

## [CaptchaTriggerCommand](commands.md#captchatriggercommand)

| имя | тип | значение |
|---|---|---|
| `ECAPTCHATYPE_SOME_BLACK` | int | `0` |
| `ECAPTCHATYPE_ALL_BLACK` | int | `1` |
| `ECAPTCHATYPE_SOME_RED` | int | `2` |
| `ECAPTCHATYPE_ALL_RED` | int | `3` |
| `ECAPTCHATYPE__MAX` | int | `4` |

## [ClanRelationModule](modules.md#clanrelationmodule)

| имя | тип | значение |
|---|---|---|
| `TYPE_NONE` | int | `0` |
| `TYPE_ALLIED` | int | `1` |
| `TYPE_NON_AGGRESSION_PACT` | int | `2` |
| `TYPE_AT_WAR` | int | `3` |
| `TYPE__MAX` | int | `4` |

## [CombatMusicCommand](commands.md#combatmusiccommand)

| имя | тип | значение |
|---|---|---|
| `COMBATEVENT_COMBAT_START` | int | `0` |
| `COMBATEVENT_COMBAT_END` | int | `1` |
| `COMBATEVENT__MAX` | int | `2` |

## [CombatStateCommand](commands.md#combatstatecommand)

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

## [ContactListEntryTypeModule](modules.md#contactlistentrytypemodule)

| имя | тип | значение |
|---|---|---|
| `CONTACTLISTENTRYTYPE_FRIEND` | int | `0` |
| `CONTACTLISTENTRYTYPE_CLAN_MEMBER` | int | `1` |
| `CONTACTLISTENTRYTYPE_INCOMING_REQUEST` | int | `2` |
| `CONTACTLISTENTRYTYPE_OUTGOUING_REQUEST_PENDING` | int | `3` |
| `CONTACTLISTENTRYTYPE_OUTGOUING_REQUEST_DECLINED` | int | `4` |
| `CONTACTLISTENTRYTYPE_BLOCKED_CONTACT` | int | `5` |
| `CONTACTLISTENTRYTYPE__MAX` | int | `6` |

## [ContactRequest](requests.md#contactrequest)

| имя | тип | значение |
|---|---|---|
| `CONTACTREQUESTTYPE_FRIEND_REQUEST_CREATE` | int | `0` |
| `CONTACTREQUESTTYPE_PENDING_REQUEST_ACCEPT` | int | `1` |
| `CONTACTREQUESTTYPE_PENDING_REQUEST_DECLINE` | int | `2` |
| `CONTACTREQUESTTYPE_RENDING_REQUEST_REMOVE` | int | `3` |
| `CONTACTREQUESTTYPE_FRIEND_REMOVE` | int | `4` |
| `CONTACTREQUESTTYPE_BLACKLIST_ADD_CONTACT` | int | `5` |
| `CONTACTREQUESTTYPE_BLACKLIST_REMOVE_CONTACT` | int | `6` |
| `CONTACTREQUESTTYPE__MAX` | int | `7` |

## [CooldownTypeModule](modules.md#cooldowntypemodule)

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

## [CountdownStatusTypeModule](modules.md#countdownstatustypemodule)

| имя | тип | значение |
|---|---|---|
| `STATUSTYPE_HALLOWEEN_2012` | int | `0` |
| `STATUSTYPE__MAX` | int | `1` |

## [CreateMinimapMark](other.md#createminimapmark)

| имя | тип | значение |
|---|---|---|
| `MINIMAPMARKTYPE_PING` | int | `0` |
| `MINIMAPMARKTYPE__MAX` | int | `1` |

## [DestructionTypeModule](modules.md#destructiontypemodule)

| имя | тип | значение |
|---|---|---|
| `DESTRUCTIONCAUSE_PLAYER` | int | `0` |
| `DESTRUCTIONCAUSE_NPC` | int | `1` |
| `DESTRUCTIONCAUSE_RADITATION` | int | `2` |
| `DESTRUCTIONCAUSE_MINE` | int | `3` |
| `DESTRUCTIONCAUSE_MISC` | int | `4` |
| `DESTRUCTIONCAUSE_BATTLESTATION` | int | `5` |
| `DESTRUCTIONCAUSE__MAX` | int | `6` |

## [DispatchActiveEventCommand](commands.md#dispatchactiveeventcommand)

| имя | тип | значение |
|---|---|---|
| `EVENTTYPE_NONE` | int | `0` |
| `EVENTTYPE_DISPATCH_DAY` | int | `1` |
| `EVENTTYPE_GALAXY_GATE_DAY` | int | `2` |
| `EVENTTYPE__MAX` | int | `3` |

## [DispatchGateModule](modules.md#dispatchgatemodule)

| имя | тип | значение |
|---|---|---|
| `STATUSTYPE_AVAILABLE` | int | `0` |
| `STATUSTYPE_IN_PROGRESS` | int | `1` |
| `STATUSTYPE_READY_TO_COLLECT` | int | `2` |
| `STATUSTYPE__MAX` | int | `3` |

## [DispatchGetRetrieverListCommand](commands.md#dispatchgetretrieverlistcommand)

| имя | тип | значение |
|---|---|---|
| `STATUSTYPE_AVAILABLE` | int | `0` |
| `STATUSTYPE_IN_PROGRESS` | int | `1` |
| `STATUSTYPE__MAX` | int | `2` |

## [DispatchLootMessageCommand](commands.md#dispatchlootmessagecommand)

| имя | тип | значение |
|---|---|---|
| `MESSAGETYPE_NO_RESOURCE` | int | `0` |
| `MESSAGETYPE_COLLECTED` | int | `1` |
| `MESSAGETYPE__MAX` | int | `2` |

## [DispatchMessageCommand](commands.md#dispatchmessagecommand)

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

## [DropRequest](requests.md#droprequest)

| имя | тип | значение |
|---|---|---|
| `DROPTYPE_FIREWORK` | int | `0` |
| `DROPTYPE_FIREWORK_1` | int | `1` |
| `DROPTYPE_FIREWORK_2` | int | `2` |
| `DROPTYPE_FIREWORK_3` | int | `3` |
| `DROPTYPE_MINE` | int | `4` |
| `DROPTYPE_MINE_EMP` | int | `5` |
| `DROPTYPE_MINE_SAB` | int | `6` |
| `DROPTYPE_MINE_DD` | int | `7` |
| `DROPTYPE_SMARTBOMB` | int | `8` |
| `DROPTYPE__MAX` | int | `9` |

## [EggTriggerRequest](requests.md#eggtriggerrequest)

| имя | тип | значение |
|---|---|---|
| `EGGTRIGGERTYPE_MINIMAP_PING` | int | `0` |
| `EGGTRIGGERTYPE_GOING_ROUND_THE_MAP` | int | `1` |
| `EGGTRIGGERTYPE_GALAXY_GATE_FIREWORK` | int | `2` |
| `EGGTRIGGERTYPE_RAINBOW_LASER` | int | `3` |
| `EGGTRIGGERTYPE__MAX` | int | `4` |

## [EmperorSibelonBuffRingCommand](commands.md#emperorsibelonbuffringcommand)

| имя | тип | значение |
|---|---|---|
| `BUFFTYPE_DAMAGE` | int | `0` |
| `BUFFTYPE_SHIELD` | int | `1` |
| `BUFFTYPE_HEALTH` | int | `2` |
| `BUFFTYPE__MAX` | int | `3` |

## [EpicFightMessageTypeModule](modules.md#epicfightmessagetypemodule)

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

## [EpicNumberedFightMessageTypeModule](modules.md#epicnumberedfightmessagetypemodule)

| имя | тип | значение |
|---|---|---|
| `EPICNUMBEREDFIGHTMESSAGETYPE_ROUND_NUMBER` | int | `0` |
| `EPICNUMBEREDFIGHTMESSAGETYPE_ROUND_COUNTDOWN` | int | `1` |
| `EPICNUMBEREDFIGHTMESSAGETYPE_ROUND_ENDS_IN_SECONDS` | int | `2` |
| `EPICNUMBEREDFIGHTMESSAGETYPE_ROUND_ENDS_IN_MINUTES` | int | `3` |
| `EPICNUMBEREDFIGHTMESSAGETYPE__MAX` | int | `4` |

## [EternalBlacklightBoosterCommand](commands.md#eternalblacklightboostercommand)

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

## [EternalGateBoosterCommand](commands.md#eternalgateboostercommand)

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

## [EventActivationMapExchangeAttributeModule](modules.md#eventactivationmapexchangeattributemodule)

| имя | тип | значение |
|---|---|---|
| `REPLACEMENTTYPE_FOOTBALL_4_4` | int | `0` |
| `REPLACEMENTTYPE_FOOTBALL_TDM` | int | `1` |
| `REPLACEMENTTYPE_FOOTBALL_INVASION` | int | `2` |
| `REPLACEMENTTYPE__MAX` | int | `3` |

## [EventActivationStateCommand](commands.md#eventactivationstatecommand)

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

## [EventANewHopeActionCommand](commands.md#eventanewhopeactioncommand)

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

## [EventANewHopeActionRequest](requests.md#eventanewhopeactionrequest)

| имя | тип | значение |
|---|---|---|
| `ANEWHOPEACTIONTYPE_View` | int | `0` |
| `ANEWHOPEACTIONTYPE_Invited` | int | `1` |
| `ANEWHOPEACTIONTYPE_exchange` | int | `2` |
| `ANEWHOPEACTIONTYPE__MAX` | int | `3` |

## [EventReturnOfHeroActionCommand](commands.md#eventreturnofheroactioncommand)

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

## [EventReturnOfHeroActionRequest](requests.md#eventreturnofheroactionrequest)

| имя | тип | значение |
|---|---|---|
| `RETURNOFHEROACTIONTYPE_View` | int | `0` |
| `RETURNOFHEROACTIONTYPE_Invited` | int | `1` |
| `RETURNOFHEROACTIONTYPE_exchange` | int | `2` |
| `RETURNOFHEROACTIONTYPE__MAX` | int | `3` |

## [EventRewardConfirmationCommand](commands.md#eventrewardconfirmationcommand)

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

## [ExchangeShopRequest](requests.md#exchangeshoprequest)

| имя | тип | значение |
|---|---|---|
| `ACTION_shops` | int | `0` |
| `ACTION_buy` | int | `1` |
| `ACTION_buyVIP` | int | `2` |
| `ACTION__MAX` | int | `3` |

## [ExpeditionShowUiCommand](commands.md#expeditionshowuicommand)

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

## [FactionModule](modules.md#factionmodule)

| имя | тип | значение |
|---|---|---|
| `FACTION_NONE` | int | `0` |
| `FACTION_MMO` | int | `1` |
| `FACTION_EIC` | int | `2` |
| `FACTION_VRU` | int | `3` |
| `FACTION__MAX` | int | `4` |

## [GalaxyGateBuilderBuyLifeCommand](commands.md#galaxygatebuilderbuylifecommand)

| имя | тип | значение |
|---|---|---|
| `ERRORCODE_NONE` | int | `0` |
| `ERRORCODE_NOT_ENOUGH_MONEY` | int | `1` |
| `ERRORCODE_UNCLASSIFIED_ERROR` | int | `2` |
| `ERRORCODE__MAX` | int | `3` |

## [GalaxyGateBuilderGateModule](modules.md#galaxygatebuildergatemodule)

| имя | тип | значение |
|---|---|---|
| `GATESTATE_IN_PROGRESS` | int | `0` |
| `GATESTATE_FINISHED` | int | `1` |
| `GATESTATE__MAX` | int | `2` |

## [GalaxyGateBuilderGetGatePartsCommand](commands.md#galaxygatebuildergetgatepartscommand)

| имя | тип | значение |
|---|---|---|
| `ERRORCODE_NONE` | int | `0` |
| `ERRORCODE_UNCLASSIFIED_ERROR` | int | `1` |
| `ERRORCODE__MAX` | int | `2` |

## [GalaxyGateBuilderItemModule](modules.md#galaxygatebuilderitemmodule)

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

## [GalaxyGateBuilderMultiEnergyCommand](commands.md#galaxygatebuildermultienergycommand)

| имя | тип | значение |
|---|---|---|
| `ERRORCODE_NONE` | int | `0` |
| `ERRORCODE_NOT_ENOUGH_MONEY` | int | `1` |
| `ERRORCODE_UNCLASSIFIED_ERROR` | int | `2` |
| `ERRORCODE__MAX` | int | `3` |

## [GalaxyGateBuilderPartItemModule](modules.md#galaxygatebuilderpartitemmodule)

| имя | тип | значение |
|---|---|---|
| `GATESTATE_IN_PROGRESS` | int | `0` |
| `GATESTATE_FINISHED` | int | `1` |
| `GATESTATE__MAX` | int | `2` |

## [GalaxyGateBuilderProbabilityModule](modules.md#galaxygatebuilderprobabilitymodule)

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

## [GalaxyGateBuilderSetupGateCommand](commands.md#galaxygatebuildersetupgatecommand)

| имя | тип | значение |
|---|---|---|
| `ERRORCODE_NONE` | int | `0` |
| `ERRORCODE_UNCLASSIFIED_ERROR` | int | `1` |
| `ERRORCODE__MAX` | int | `2` |

## [GroupErrorCommand](commands.md#grouperrorcommand)

| имя | тип | значение |
|---|---|---|
| `ERRORTYPE_PING_FAILED` | int | `0` |
| `ERRORTYPE_NO_GROUP` | int | `1` |
| `ERRORTYPE_FOLLOW_FAILED` | int | `2` |
| `ERRORTYPE_NO_INVITATION` | int | `3` |
| `ERRORTYPE__MAX` | int | `4` |

## [HallOfFameDataListRequest](requests.md#halloffamedatalistrequest)

| имя | тип | значение |
|---|---|---|
| `HALLOFFAMETYPE_GalacticStrife_repRanking` | int | `0` |
| `HALLOFFAMETYPE_GalacticStrife_repPerKillRanking` | int | `1` |
| `HALLOFFAMETYPE_FrozenLabyrinth` | int | `2` |
| `HALLOFFAMETYPE_EternalGate` | int | `3` |
| `HALLOFFAMETYPE_MimesisMutiny` | int | `4` |
| `HALLOFFAMETYPE_PayloadEscort` | int | `5` |
| `HALLOFFAMETYPE_PublicWorldBoss` | int | `6` |
| `HALLOFFAMETYPE__MAX` | int | `7` |

## [HallOfFamePagesRequest](requests.md#halloffamepagesrequest)

| имя | тип | значение |
|---|---|---|
| `HALLOFFAMEPAGETYPE_Nome` | int | `0` |
| `HALLOFFAMEPAGETYPE_TopUser` | int | `1` |
| `HALLOFFAMEPAGETYPE_Experience` | int | `2` |
| `HALLOFFAMEPAGETYPE_Honor` | int | `3` |
| `HALLOFFAMEPAGETYPE__MAX` | int | `4` |

## [HallOfFameTopRequest](requests.md#halloffametoprequest)

| имя | тип | значение |
|---|---|---|
| `TOPREQTYPE_home` | int | `0` |
| `TOPREQTYPE_homeTotal` | int | `1` |
| `TOPREQTYPE_homeWeek` | int | `2` |
| `TOPREQTYPE_homeClimbers` | int | `3` |
| `TOPREQTYPE_homeExp` | int | `4` |
| `TOPREQTYPE_homeExpTotal` | int | `5` |
| `TOPREQTYPE_homeExpWeek` | int | `6` |
| `TOPREQTYPE_homeExpClimbers` | int | `7` |
| `TOPREQTYPE_homeHonor` | int | `8` |
| `TOPREQTYPE_homeHonorTotal` | int | `9` |
| `TOPREQTYPE_homeHonorWeek` | int | `10` |
| `TOPREQTYPE_homeHonorClimbers` | int | `11` |
| `TOPREQTYPE_homeClan` | int | `12` |
| `TOPREQTYPE_homeClanTotal` | int | `13` |
| `TOPREQTYPE_homeClanWeek` | int | `14` |
| `TOPREQTYPE_homeClanClimbers` | int | `15` |
| `TOPREQTYPE_homeMonth` | int | `16` |
| `TOPREQTYPE_dailyRank` | int | `17` |
| `TOPREQTYPE_bestPilots` | int | `18` |
| `TOPREQTYPE_bestClans` | int | `19` |
| `TOPREQTYPE__MAX` | int | `20` |

## [HangarShipEquipmentInventoryItem](other.md#hangarshipequipmentinventoryitem)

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

## [HealCommand](commands.md#healcommand)

| имя | тип | значение |
|---|---|---|
| `HEALTYPE_HITPOINTS` | int | `0` |
| `HEALTYPE_SHIELD` | int | `1` |
| `HEALTYPE__MAX` | int | `2` |

## [HighlightTypeModule](modules.md#highlighttypemodule)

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

## [HintWindowAddComand](other.md#hintwindowaddcomand)

| имя | тип | значение |
|---|---|---|
| `HINTWINDOWVISIBILITY_OPEN` | int | `0` |
| `HINTWINDOWVISIBILITY_NOTIFICATION_BAR` | int | `1` |
| `HINTWINDOWVISIBILITY_HINTLIST` | int | `2` |
| `HINTWINDOWVISIBILITY__MAX` | int | `3` |

## [HintWindowModule](modules.md#hintwindowmodule)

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

## [HuntEventNotificationCommand](commands.md#hunteventnotificationcommand)

| имя | тип | значение |
|---|---|---|
| `NOTIFICATIONTYPE_START` | int | `0` |
| `NOTIFICATIONTYPE_END` | int | `1` |
| `NOTIFICATIONTYPE__MAX` | int | `2` |

## [HuntEventRankingPointsUpdateCommand](commands.md#hunteventrankingpointsupdatecommand)

| имя | тип | значение |
|---|---|---|
| `UPDATEMODE_PLAYER` | int | `0` |
| `UPDATEMODE_CLAN` | int | `1` |
| `UPDATEMODE__MAX` | int | `2` |

## [HuntRewardCommand](commands.md#huntrewardcommand)

| имя | тип | значение |
|---|---|---|
| `REWARDTYPE_PLAYER` | int | `0` |
| `REWARDTYPE_CLAN` | int | `1` |
| `REWARDTYPE__MAX` | int | `2` |

## [HuntRewardRequest](requests.md#huntrewardrequest)

| имя | тип | значение |
|---|---|---|
| `REWARDTYPE_PLAYER` | int | `0` |
| `REWARDTYPE_CLAN` | int | `1` |
| `REWARDTYPE__MAX` | int | `2` |

## [InventoryItemAttributeModule](modules.md#inventoryitemattributemodule)

| имя | тип | значение |
|---|---|---|
| `INVENTORYITEMATTRIBUTEKEY_HP` | int | `0` |
| `INVENTORYITEMATTRIBUTEKEY_LEVEL` | int | `1` |
| `INVENTORYITEMATTRIBUTEKEY_AUTO_BUY_ITEM` | int | `2` |
| `INVENTORYITEMATTRIBUTEKEY__MAX` | int | `3` |

## [InvitationErrorCommand](commands.md#invitationerrorcommand)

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

## [InvitationModeModule](modules.md#invitationmodemodule)

| имя | тип | значение |
|---|---|---|
| `INVITATIONMODE_BOSS_ONLY` | int | `0` |
| `INVITATIONMODE_FREE_FOR_ALL` | int | `1` |
| `INVITATIONMODE__MAX` | int | `2` |

## [InvitationRemovalCommand](commands.md#invitationremovalcommand)

| имя | тип | значение |
|---|---|---|
| `REASON_NONE` | int | `0` |
| `REASON_TIMEOUT` | int | `1` |
| `REASON_REVOKE` | int | `2` |
| `REASON_REJECT` | int | `3` |
| `REASON_ACKNOWLEDGE` | int | `4` |
| `REASON__MAX` | int | `5` |

## [JumpGateTypeModule](modules.md#jumpgatetypemodule)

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

## [KillScreenOptionTypeModule](modules.md#killscreenoptiontypemodule)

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

## [LabItemModule](modules.md#labitemmodule)

| имя | тип | значение |
|---|---|---|
| `LABITEM_LASER` | int | `0` |
| `LABITEM_ROCKETS` | int | `1` |
| `LABITEM_DRIVING` | int | `2` |
| `LABITEM_SHIELD` | int | `3` |
| `LABITEM__MAX` | int | `4` |

## [LMBoxCollectionCancelledCommand](commands.md#lmboxcollectioncancelledcommand)

| имя | тип | значение |
|---|---|---|
| `REASON_BOX_TOO_BIG` | int | `0` |
| `REASON_BOX_ALREADY_COLLECTED` | int | `1` |
| `REASON__MAX` | int | `2` |

## [LMDiscountInfoCommand](commands.md#lmdiscountinfocommand)

| имя | тип | значение |
|---|---|---|
| `DISCOUNTTYPE_LOOT` | int | `0` |
| `DISCOUNTTYPE_REWARD` | int | `1` |
| `DISCOUNTTYPE__MAX` | int | `2` |

## [LoginErrorCommand](commands.md#loginerrorcommand)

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

## [LoginResponse](other.md#loginresponse)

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

## [LogMessageCommand](commands.md#logmessagecommand)

| имя | тип | значение |
|---|---|---|
| `STYLE_LARGE` | int | `0` |
| `STYLE_SMALL` | int | `1` |
| `STYLE__MAX` | int | `2` |
| `VISIBILITY_LOG` | int | `0` |
| `VISIBILITY_SCREEN` | int | `1` |
| `VISIBILITY_LOG_AND_SCREEN` | int | `2` |
| `VISIBILITY__MAX` | int | `3` |

## [LogMessengerPriorityModule](modules.md#logmessengerprioritymodule)

| имя | тип | значение |
|---|---|---|
| `PRIORITYMODE_STANDARD` | int | `0` |
| `PRIORITYMODE_HIGH_PRIORITY` | int | `1` |
| `PRIORITYMODE__MAX` | int | `2` |

## [LogoutCommand](commands.md#logoutcommand)

| имя | тип | значение |
|---|---|---|
| `COMMANDTYPE_LOGOUT_DONE` | int | `0` |
| `COMMANDTYPE_LOGOUT_CANCELLED` | int | `1` |
| `COMMANDTYPE__MAX` | int | `2` |

## [MapAddPOICommand](commands.md#mapaddpoicommand)

| имя | тип | значение |
|---|---|---|
| `SHAPETYPE_CIRCLE` | int | `0` |
| `SHAPETYPE_POLYGON` | int | `1` |
| `SHAPETYPE_RECTANGLE` | int | `2` |
| `SHAPETYPE__MAX` | int | `3` |

## [MapAssetActionAvailableCommand](commands.md#mapassetactionavailablecommand)

| имя | тип | значение |
|---|---|---|
| `AVAILABILITYSTATE_ON` | int | `0` |
| `AVAILABILITYSTATE_OFF` | int | `1` |
| `AVAILABILITYSTATE__MAX` | int | `2` |

## [MapEventOreCommand](commands.md#mapeventorecommand)

| имя | тип | значение |
|---|---|---|
| `EVENTTYPE_COLLECTION_IN_PROGRESS` | int | `0` |
| `EVENTTYPE_COLLECTION_FINISHED` | int | `1` |
| `EVENTTYPE_COLLECTION_FAILED_CARGO_FULL` | int | `2` |
| `EVENTTYPE_COLLECTION_FAILED_ALREADY_COLLECTED` | int | `3` |
| `EVENTTYPE__MAX` | int | `4` |

## [MapEventTitleUpdateCommand](commands.md#mapeventtitleupdatecommand)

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

## [MemberLeaveCommand](commands.md#memberleavecommand)

| имя | тип | значение |
|---|---|---|
| `LEAVEREASON_NONE` | int | `0` |
| `LEAVEREASON_LEAVE` | int | `1` |
| `LEAVEREASON_KICK` | int | `2` |
| `LEAVEREASON__MAX` | int | `3` |

## [MenuActionRequest](requests.md#menuactionrequest)

| имя | тип | значение |
|---|---|---|
| `SOURCETYPE_ITEM_BAR` | int | `0` |
| `SOURCETYPE_SLOT_BAR` | int | `1` |
| `SOURCETYPE__MAX` | int | `2` |
| `ACTIONTYPE_SELECT` | int | `0` |
| `ACTIONTYPE_ACTIVATE` | int | `1` |
| `ACTIONTYPE__MAX` | int | `2` |

## [MenuItemInitializationCommand](commands.md#menuiteminitializationcommand)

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

## [MenuItemStatusCommand](commands.md#menuitemstatuscommand)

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

## [MessageCommand](commands.md#messagecommand)

| имя | тип | значение |
|---|---|---|
| `DISPLAYTARGET_LOG` | int | `0` |
| `DISPLAYTARGET_SCREEN` | int | `1` |
| `DISPLAYTARGET_BOTH` | int | `2` |
| `DISPLAYTARGET__MAX` | int | `3` |
| `DISPLAYSTYLE_BIG` | int | `0` |
| `DISPLAYSTYLE_NORMAL` | int | `1` |
| `DISPLAYSTYLE__MAX` | int | `2` |

## [MessageKeyListWildcardModule](modules.md#messagekeylistwildcardmodule)

| имя | тип | значение |
|---|---|---|
| `TEXTSTYLE_STANDARD` | int | `0` |
| `TEXTSTYLE_RED` | int | `1` |
| `TEXTSTYLE__MAX` | int | `2` |

## [MessageMapEventCommand](commands.md#messagemapeventcommand)

| имя | тип | значение |
|---|---|---|
| `MESSAGETYPE_STANDARD` | int | `0` |
| `MESSAGETYPE__MAX` | int | `1` |

## [MinimapStrategyModule](modules.md#minimapstrategymodule)

| имя | тип | значение |
|---|---|---|
| `MINIMAPSTRATEGY_DEFAULT` | int | `0` |
| `MINIMAPSTRATEGY_RED_AND_BLUE` | int | `1` |
| `MINIMAPSTRATEGY_COMPANY_COLORS` | int | `2` |
| `MINIMAPSTRATEGY_PLAYER_NPC_AND_INVADERS` | int | `3` |
| `MINIMAPSTRATEGY__MAX` | int | `4` |

## [NpcEventInfoCommand](commands.md#npceventinfocommand)

| имя | тип | значение |
|---|---|---|
| `WINDOWTYPE_STANDARD` | int | `0` |
| `WINDOWTYPE_STANDARD_NO_BOSS` | int | `1` |
| `WINDOWTYPE_NO_WINDOW` | int | `2` |
| `WINDOWTYPE__MAX` | int | `3` |

## [OreTradeInfoCommand](commands.md#oretradeinfocommand)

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

## [OreTypeModule](modules.md#oretypemodule)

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

## [PageRefreshCommand](commands.md#pagerefreshcommand)

| имя | тип | значение |
|---|---|---|
| `PAGETYPE_TECH_FACTORY` | int | `0` |
| `PAGETYPE__MAX` | int | `1` |

## [PartnerTypeModule](modules.md#partnertypemodule)

| имя | тип | значение |
|---|---|---|
| `PARTNERTYPE_ANTEC` | int | `0` |
| `PARTNERTYPE_DARKORBIT` | int | `1` |
| `PARTNERTYPE_RAZER` | int | `2` |
| `PARTNERTYPE_ROCCAT` | int | `3` |
| `PARTNERTYPE_FROST` | int | `4` |
| `PARTNERTYPE__MAX` | int | `5` |

## [PassItemModule](modules.md#passitemmodule)

| имя | тип | значение |
|---|---|---|
| `PASSITEMSTATUSTYPE_LOCK` | int | `0` |
| `PASSITEMSTATUSTYPE_CLAIMED` | int | `1` |
| `PASSITEMSTATUSTYPE_CLAIMABLE` | int | `2` |
| `PASSITEMSTATUSTYPE_BELOW_LEVEL` | int | `3` |
| `PASSITEMSTATUSTYPE__MAX` | int | `4` |

## [PetBuffCommand](commands.md#petbuffcommand)

| имя | тип | значение |
|---|---|---|
| `ACTION_ADD` | int | `0` |
| `ACTION_REMOVE` | int | `1` |
| `ACTION__MAX` | int | `2` |

## [PetGearTypeModule](modules.md#petgeartypemodule)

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

## [PetHeatUpdateCommand](commands.md#petheatupdatecommand)

| имя | тип | значение |
|---|---|---|
| `HEATSTATE_GAINING_HEAT` | int | `0` |
| `HEATSTATE_IN_COOLING_DELAY` | int | `1` |
| `HEATSTATE_LOSING_HEAT` | int | `2` |
| `HEATSTATE__MAX` | int | `3` |

## [PetIsDestroyedCommand](commands.md#petisdestroyedcommand)

| имя | тип | значение |
|---|---|---|
| `DESTROYEDTYPE_NONE` | int | `0` |
| `DESTROYEDTYPE_USED_KAMIKAZE` | int | `1` |
| `DESTROYEDTYPE__MAX` | int | `2` |

## [PetRequest](requests.md#petrequest)

| имя | тип | значение |
|---|---|---|
| `PETREQUESTTYPE_LAUNCH` | int | `0` |
| `PETREQUESTTYPE_DEACTIVATE` | int | `1` |
| `PETREQUESTTYPE_TOGGLE_ACTIVATION` | int | `2` |
| `PETREQUESTTYPE_HOTKEY_GUARD_MODE` | int | `3` |
| `PETREQUESTTYPE_REPAIR_DESTROYED_PET` | int | `4` |
| `PETREQUESTTYPE_HOTKEY_REPAIR_SHIP` | int | `5` |
| `PETREQUESTTYPE_HOTKEY_BUY_FUEL` | int | `6` |
| `PETREQUESTTYPE__MAX` | int | `7` |

## [PlaySoundCommand](commands.md#playsoundcommand)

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

## [PlayVisualEffectCommand](commands.md#playvisualeffectcommand)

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

## [PlutusStatusCommand](commands.md#plutusstatuscommand)

| имя | тип | значение |
|---|---|---|
| `MODE_DONE` | int | `0` |
| `MODE_FAIL` | int | `1` |
| `MODE_RUNNING` | int | `2` |
| `MODE_INSIDE` | int | `3` |
| `MODE_LASTDAY_FINISHED` | int | `4` |
| `MODE__MAX` | int | `5` |

## [POIDesignModule](modules.md#poidesignmodule)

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

## [POITypeModule](modules.md#poitypemodule)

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

## [PopupErrorMessageCommand](commands.md#popuperrormessagecommand)

| имя | тип | значение |
|---|---|---|
| `ERROR_CODE_ASSEMBLY_GENERAL_ERROR` | int | `0` |
| `ERROR_CODE__MAX` | int | `1` |

## [PriceModule](modules.md#pricemodule)

| имя | тип | значение |
|---|---|---|
| `CURRENCYTYPE_CREDITS` | int | `0` |
| `CURRENCYTYPE_URIDIUM` | int | `1` |
| `CURRENCYTYPE__MAX` | int | `2` |

## [QuantumFluidCoreRequest](requests.md#quantumfluidcorerequest)

| имя | тип | значение |
|---|---|---|
| `REQTYPE_none` | int | `0` |
| `REQTYPE_forge` | int | `1` |
| `REQTYPE_recycle` | int | `2` |
| `REQTYPE__MAX` | int | `3` |

## [QuestAcceptabilityStatusModule](modules.md#questacceptabilitystatusmodule)

| имя | тип | значение |
|---|---|---|
| `ACCEPTABILITYTYPE_NOT_ACCEPTABLE` | int | `0` |
| `ACCEPTABILITYTYPE_NOT_STARTED` | int | `1` |
| `ACCEPTABILITYTYPE_RUNNING` | int | `2` |
| `ACCEPTABILITYTYPE_COMPLETED` | int | `3` |
| `ACCEPTABILITYTYPE_DISABLED` | int | `4` |
| `ACCEPTABILITYTYPE__MAX` | int | `5` |

## [QuestConditionModule](modules.md#questconditionmodule)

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

## [QuestIconModule](modules.md#questiconmodule)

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

## [QuestRequirementModule](modules.md#questrequirementmodule)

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

## [QuestTypeModule](modules.md#questtypemodule)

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

## [RankingsEventsInfoRequest](requests.md#rankingseventsinforequest)

| имя | тип | значение |
|---|---|---|
| `RANKTYPE_WORLD_BOSS_DAILY_TODAY` | int | `0` |
| `RANKTYPE_WORLD_BOSS_DAILY_YESTERDAY` | int | `1` |
| `RANKTYPE_WORLD_BOSS_EVENT` | int | `2` |
| `RANKTYPE_TITLE_FRENZY` | int | `3` |
| `RANKTYPE__MAX` | int | `4` |

## [RankRewardCommand](commands.md#rankrewardcommand)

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

## [RankRewardRequest](requests.md#rankrewardrequest)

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
| `RANKTYPE__MAX` | int | `13` |

## [ReadyRequest](requests.md#readyrequest)

| имя | тип | значение |
|---|---|---|
| `READYMESSAGE_MAP_LOADED_2D` | int | `0` |
| `READYMESSAGE_MAP_LOADED_3D` | int | `1` |
| `READYMESSAGE_UI_READY` | int | `2` |
| `READYMESSAGE__MAX` | int | `3` |

## [RecallBattlePassActionRequest](requests.md#recallbattlepassactionrequest)

| имя | тип | значение |
|---|---|---|
| `ACTION_VIEW` | int | `0` |
| `ACTION__MAX` | int | `1` |

## [RecallBattlePassActionResultCommand](commands.md#recallbattlepassactionresultcommand)

| имя | тип | значение |
|---|---|---|
| `RESULT_INACTIVE` | int | `0` |
| `RESULT_STALE_ACTIVITY` | int | `1` |
| `RESULT_INVALID_REQUEST` | int | `2` |
| `RESULT_SERVER_ERROR` | int | `3` |
| `RESULT__MAX` | int | `4` |

## [RecallBattlePassLevelPurchaseCommand](commands.md#recallbattlepasslevelpurchasecommand)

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

## [RecallBattlePassMissionInfoCommand](commands.md#recallbattlepassmissioninfocommand)

| имя | тип | значение |
|---|---|---|
| `MISSIONINFOTYPE_REPLACE` | int | `0` |
| `MISSIONINFOTYPE__MAX` | int | `1` |

## [RecallBattlePassMissionModule](modules.md#recallbattlepassmissionmodule)

| имя | тип | значение |
|---|---|---|
| `PERIOD_DAILY` | int | `0` |
| `PERIOD_WEEKLY` | int | `1` |
| `PERIOD_SEASON` | int | `2` |
| `PERIOD__MAX` | int | `3` |

## [RecallBattlePassMissionRefreshResultCommand](commands.md#recallbattlepassmissionrefreshresultcommand)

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

## [RecallBattlePassMissionStatusModule](modules.md#recallbattlepassmissionstatusmodule)

| имя | тип | значение |
|---|---|---|
| `MISSIONSTATUSTYPE_NORMAL_RUNNING` | int | `0` |
| `MISSIONSTATUSTYPE_VIP_RUNNING` | int | `1` |
| `MISSIONSTATUSTYPE_VIP_LOCKED_INCOMPLETE` | int | `2` |
| `MISSIONSTATUSTYPE_NORMAL_COMPLETED` | int | `3` |
| `MISSIONSTATUSTYPE_VIP_COMPLETED` | int | `4` |
| `MISSIONSTATUSTYPE_VIP_LOCKED_COMPLETE` | int | `5` |
| `MISSIONSTATUSTYPE__MAX` | int | `6` |

## [RecallBattlePassRewardClaimAllResultCommand](commands.md#recallbattlepassrewardclaimallresultcommand)

| имя | тип | значение |
|---|---|---|
| `RESULT_SUCCESS` | int | `0` |
| `RESULT_INACTIVE` | int | `1` |
| `RESULT_STALE_ACTIVITY` | int | `2` |
| `RESULT_INVALID_REQUEST` | int | `3` |
| `RESULT_SERVER_ERROR` | int | `4` |
| `RESULT__MAX` | int | `5` |

## [RecallBattlePassRewardClaimResultCommand](commands.md#recallbattlepassrewardclaimresultcommand)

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

## [RecallBattlePassRewardTrackModule](modules.md#recallbattlepassrewardtrackmodule)

| имя | тип | значение |
|---|---|---|
| `TYPE_FREE` | int | `0` |
| `TYPE_RETURN` | int | `1` |
| `TYPE_VIP` | int | `2` |
| `TYPE__MAX` | int | `3` |

## [RecallBattlePassViewCommand](commands.md#recallbattlepassviewcommand)

| имя | тип | значение |
|---|---|---|
| `HEROSTATE_NONE` | int | `0` |
| `HEROSTATE_FALSE` | int | `1` |
| `HEROSTATE_TRUE` | int | `2` |
| `HEROSTATE_INVITER` | int | `3` |
| `HEROSTATE_INVITEE` | int | `4` |
| `HEROSTATE__MAX` | int | `5` |

## [ReplacementTypeModule](modules.md#replacementtypemodule)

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

## [RewardContentCommand](commands.md#rewardcontentcommand)

| имя | тип | значение |
|---|---|---|
| `REWARDTYPE_PVP_SUMMER_EVENT_MILESTONE` | int | `0` |
| `REWARDTYPE_TIERED_ARENA_EVENT_PARTICIPATION` | int | `1` |
| `REWARDTYPE__MAX` | int | `2` |

## [RewardContentRequest](requests.md#rewardcontentrequest)

| имя | тип | значение |
|---|---|---|
| `REWARDTYPE_PVP_SUMMER_EVENT_MILESTONE` | int | `0` |
| `REWARDTYPE_TIERED_ARENA_EVENT_PARTICIPATION` | int | `1` |
| `REWARDTYPE__MAX` | int | `2` |

## [SeasonPassMissionInfoCommand](commands.md#seasonpassmissioninfocommand)

| имя | тип | значение |
|---|---|---|
| `MISSIONINFOTYPE_REPLACE` | int | `0` |
| `MISSIONINFOTYPE_APPEND` | int | `1` |
| `MISSIONINFOTYPE__MAX` | int | `2` |

## [SeasonPassMissionStatusModule](modules.md#seasonpassmissionstatusmodule)

| имя | тип | значение |
|---|---|---|
| `MISSIONSTATUSTYPE_NORMAL_RUNNING` | int | `0` |
| `MISSIONSTATUSTYPE_GOLD_RUNNING` | int | `1` |
| `MISSIONSTATUSTYPE_GOLD_LOCKED_INCOMPLETE` | int | `2` |
| `MISSIONSTATUSTYPE_NORMAL_COMPLETED` | int | `3` |
| `MISSIONSTATUSTYPE_GOLD_COMPLETED` | int | `4` |
| `MISSIONSTATUSTYPE_GOLD_LOCKED_COMPLETE` | int | `5` |
| `MISSIONSTATUSTYPE__MAX` | int | `6` |

## [SeasonPassRefreshRequest](requests.md#seasonpassrefreshrequest)

| имя | тип | значение |
|---|---|---|
| `COSTTYPE_FREE_CHANCE` | int | `0` |
| `COSTTYPE_URIDIUM` | int | `1` |
| `COSTTYPE__MAX` | int | `2` |

## [SectorControlErrorCommand](commands.md#sectorcontrolerrorcommand)

| имя | тип | значение |
|---|---|---|
| `ERRORTYPE_LEVEL_TOO_LOW` | int | `0` |
| `ERRORTYPE_NO_TICKETS_LEFT` | int | `1` |
| `ERRORTYPE_QUEUE_FULL` | int | `2` |
| `ERRORTYPE__MAX` | int | `3` |

## [SectorControlMatchOverviewModule](modules.md#sectorcontrolmatchoverviewmodule)

| имя | тип | значение |
|---|---|---|
| `MATCHSTATE_MATCH_MAKING` | int | `0` |
| `MATCHSTATE_RUNNING` | int | `1` |
| `MATCHSTATE__MAX` | int | `2` |

## [SectorControlSectorStateCommand](commands.md#sectorcontrolsectorstatecommand)

| имя | тип | значение |
|---|---|---|
| `ACTIONTYPE_NONE` | int | `0` |
| `ACTIONTYPE_CAPTURING` | int | `1` |
| `ACTIONTYPE_NEUTRALIZING` | int | `2` |
| `ACTIONTYPE__MAX` | int | `3` |

## [ShipIconModule](modules.md#shipiconmodule)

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

## [ShopItemCommand](commands.md#shopitemcommand)

| имя | тип | значение |
|---|---|---|
| `LIMITTYPE_none` | int | `0` |
| `LIMITTYPE_daily` | int | `1` |
| `LIMITTYPE_weekly` | int | `2` |
| `LIMITTYPE_monthly` | int | `3` |
| `LIMITTYPE_eventLimited` | int | `4` |
| `LIMITTYPE__MAX` | int | `5` |

## [ShopLabelPrompt](other.md#shoplabelprompt)

| имя | тип | значение |
|---|---|---|
| `PROMPTTYPE_PROMPT_NONE` | int | `0` |
| `PROMPTTYPE_PROMPT_DISCOUNTS` | int | `1` |
| `PROMPTTYPE_PROMPT_ACTIVITY` | int | `2` |
| `PROMPTTYPE_PROMPT_DISCOUNTS_AND_ACTIVITY` | int | `3` |
| `PROMPTTYPE__MAX` | int | `4` |

## [SpacePlagueBossSummoningProgressCommand](commands.md#spaceplaguebosssummoningprogresscommand)

| имя | тип | значение |
|---|---|---|
| `SPACEPLAGUEBOSSSUMMONINGWAVEGROUPTYPE_WAVE_1` | int | `0` |
| `SPACEPLAGUEBOSSSUMMONINGWAVEGROUPTYPE_WAVE_2` | int | `1` |
| `SPACEPLAGUEBOSSSUMMONINGWAVEGROUPTYPE_WAVE_3` | int | `2` |
| `SPACEPLAGUEBOSSSUMMONINGWAVEGROUPTYPE__MAX` | int | `3` |

## [SpaceSearchRequest](requests.md#spacesearchrequest)

| имя | тип | значение |
|---|---|---|
| `ACTION_ssAtlas` | int | `0` |
| `ACTION_ssSearch` | int | `1` |
| `ACTION_ssSectorRewardsList` | int | `2` |
| `ACTION_ssSectorRewardsGet` | int | `3` |
| `ACTION_ssMissionList` | int | `4` |
| `ACTION__MAX` | int | `5` |

## [StarmapStationInfo](other.md#starmapstationinfo)

| имя | тип | значение |
|---|---|---|
| `STATIONSTATUS_ASTEROID` | int | `0` |
| `STATIONSTATUS_OWN_STATION` | int | `1` |
| `STATIONSTATUS_NEUTRAL_STATION` | int | `2` |
| `STATIONSTATUS_HOSTILE_STATION` | int | `3` |
| `STATIONSTATUS__MAX` | int | `4` |

## [StationModuleModule](modules.md#stationmodulemodule)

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

## [StatusModule](modules.md#statusmodule)

| имя | тип | значение |
|---|---|---|
| `TECHSTATUS_CRAFTING` | int | `0` |
| `TECHSTATUS_READY` | int | `1` |
| `TECHSTATUS_ACTIVE` | int | `2` |
| `TECHSTATUS_COOLING_DOWN` | int | `3` |
| `TECHSTATUS_INACTIVE` | int | `4` |
| `TECHSTATUS__MAX` | int | `5` |

## [TeamDeathMatchErrorCommand](commands.md#teamdeathmatcherrorcommand)

| имя | тип | значение |
|---|---|---|
| `ERRORTYPE_LEVEL_TOO_LOW` | int | `0` |
| `ERRORTYPE_QUEUE_FULL` | int | `1` |
| `ERRORTYPE_NO_MATCH_FOR_FACTION` | int | `2` |
| `ERRORTYPE_MATCH_ENDED` | int | `3` |
| `ERRORTYPE__MAX` | int | `4` |

## [TeamDeathMatchOverviewModule](modules.md#teamdeathmatchoverviewmodule)

| имя | тип | значение |
|---|---|---|
| `MATCHSTATE_MATCH_MAKING` | int | `0` |
| `MATCHSTATE_RUNNING` | int | `1` |
| `MATCHSTATE__MAX` | int | `2` |

## [TeamDeathMatchResultScreenCommand](commands.md#teamdeathmatchresultscreencommand)

| имя | тип | значение |
|---|---|---|
| `RESULTSTATE_WIN` | int | `0` |
| `RESULTSTATE_LOSE` | int | `1` |
| `RESULTSTATE_NO_LIFES_LEFT` | int | `2` |
| `RESULTSTATE_DRAW` | int | `3` |
| `RESULTSTATE__MAX` | int | `4` |

## [TechTypeModule](modules.md#techtypemodule)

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

## [TieredArenaEventTierUpdateCommand](commands.md#tieredarenaeventtierupdatecommand)

| имя | тип | значение |
|---|---|---|
| `PLAYERTIER_UNKNOWN` | int | `0` |
| `PLAYERTIER_LOW` | int | `1` |
| `PLAYERTIER_HIGH` | int | `2` |
| `PLAYERTIER__MAX` | int | `3` |

## [TimerStateModule](modules.md#timerstatemodule)

| имя | тип | значение |
|---|---|---|
| `TIMERSTATE_READY` | int | `0` |
| `TIMERSTATE_ACTIVE` | int | `1` |
| `TIMERSTATE_COOLING_DOWN` | int | `2` |
| `TIMERSTATE__MAX` | int | `3` |

## [TrainingGroundRegistrationUnavailableStatusCommand](commands.md#traininggroundregistrationunavailablestatuscommand)

| имя | тип | значение |
|---|---|---|
| `REGISTRATIONUNAVAILABLETYPE_PVP_OR_GATE_MAP` | int | `0` |
| `REGISTRATIONUNAVAILABLETYPE_MAINTENANCE` | int | `1` |
| `REGISTRATIONUNAVAILABLETYPE_PREPARE_FOR_JACKPOT` | int | `2` |
| `REGISTRATIONUNAVAILABLETYPE__MAX` | int | `3` |

## [TrainingGroundRoundInfoCommand](commands.md#traininggroundroundinfocommand)

| имя | тип | значение |
|---|---|---|
| `TRAININGGROUNDRONDSTATUSTYPE_STARTED` | int | `0` |
| `TRAININGGROUNDRONDSTATUSTYPE_FINISHED` | int | `1` |
| `TRAININGGROUNDRONDSTATUSTYPE__MAX` | int | `2` |

## [TrainingGroundStatusCommand](commands.md#traininggroundstatuscommand)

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

## [TrainingGroundSummingUpStatusCommand](commands.md#traininggroundsummingupstatuscommand)

| имя | тип | значение |
|---|---|---|
| `PLAYERMATCHRESULTTYPE_WINNER` | int | `0` |
| `PLAYERMATCHRESULTTYPE_LOSER` | int | `1` |
| `PLAYERMATCHRESULTTYPE_DRAW` | int | `2` |
| `PLAYERMATCHRESULTTYPE__MAX` | int | `3` |

## [TrinityTrialsUIRequest](requests.md#trinitytrialsuirequest)

| имя | тип | значение |
|---|---|---|
| `OPTIONALTYPE_INIT` | int | `0` |
| `OPTIONALTYPE_PASS` | int | `1` |
| `OPTIONALTYPE_DROP_LEVEL` | int | `2` |
| `OPTIONALTYPE__MAX` | int | `3` |

## [UIButtonActionModule](modules.md#uibuttonactionmodule)

| имя | тип | значение |
|---|---|---|
| `BUTTONACTION_SHOW_BUTTON` | int | `0` |
| `BUTTONACTION_HIDE_BUTTON` | int | `1` |
| `BUTTONACTION_SHOW_BUTTON_FLASH` | int | `2` |
| `BUTTONACTION_HIDE_BUTTON_FLASH` | int | `3` |
| `BUTTONACTION_ENABLE_MENU_BUTTON` | int | `4` |
| `BUTTONACTION_DISABLE_MENU_BUTTON` | int | `5` |
| `BUTTONACTION__MAX` | int | `6` |

## [UIFeatureBarCommand](commands.md#uifeaturebarcommand)

| имя | тип | значение |
|---|---|---|
| `FEATUREBARTYPE_NOT_ASSIGNED` | int | `0` |
| `FEATUREBARTYPE_GAME_FEATURE_BAR` | int | `1` |
| `FEATUREBARTYPE_GENERIC_FEATURE_BAR` | int | `2` |
| `FEATUREBARTYPE_GAME_NEW_FEATURE_BAR` | int | `3` |
| `FEATUREBARTYPE__MAX` | int | `4` |

## [UiItemSourceModule](modules.md#uiitemsourcemodule)

| имя | тип | значение |
|---|---|---|
| `ITEMSOURCE_MENU_ITEM_BARS` | int | `0` |
| `ITEMSOURCE_FEATURE_BARS` | int | `1` |
| `ITEMSOURCE_WINDOW` | int | `2` |
| `ITEMSOURCE__MAX` | int | `3` |

## [UIWindowActionModule](modules.md#uiwindowactionmodule)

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

## [UserKeyBindingsModule](modules.md#userkeybindingsmodule)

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

## [UserMessageSendCommand](commands.md#usermessagesendcommand)

| имя | тип | значение |
|---|---|---|
| `CAPTCHASTATUS_NONE` | int | `0` |
| `CAPTCHASTATUS_REQUIRED` | int | `1` |
| `CAPTCHASTATUS_INVALID_OR_EXPIRED` | int | `2` |
| `CAPTCHASTATUS_UNAVAILABLE` | int | `3` |
| `CAPTCHASTATUS__MAX` | int | `4` |

## [VideoWindowCreateCommand](commands.md#videowindowcreatecommand)

| имя | тип | значение |
|---|---|---|
| `VIDEOTYPES_HELPMOVIE` | int | `0` |
| `VIDEOTYPES_COMMANDER` | int | `1` |
| `VIDEOTYPES__MAX` | int | `2` |

## [VisualModifierCommand](commands.md#visualmodifiercommand)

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

## [WarGameLobbyStatusModule](modules.md#wargamelobbystatusmodule)

| имя | тип | значение |
|---|---|---|
| `STATUS_GEAR_SCORE_TOO_LOW` | int | `0` |
| `STATUS_READY` | int | `1` |
| `STATUS_IN_QUEUE` | int | `2` |
| `STATUS__MAX` | int | `3` |

## [WarGameStatusUpdateCommand](commands.md#wargamestatusupdatecommand)

| имя | тип | значение |
|---|---|---|
| `TEAM_RED` | int | `0` |
| `TEAM_BLUE` | int | `1` |
| `TEAM__MAX` | int | `2` |

## [WindowIDModule](modules.md#windowidmodule)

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

## [XenoResonatorConfigResult](other.md#xenoresonatorconfigresult)

| имя | тип | значение |
|---|---|---|
| `STATUS_NONE` | int | `0` |
| `STATUS_SUCCESS` | int | `1` |
| `STATUS_SERVER_ERROR` | int | `2` |
| `STATUS__MAX` | int | `3` |

## [XenoResonatorEffect](other.md#xenoresonatoreffect)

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

## [XenoResonatorEffectRequest](requests.md#xenoresonatoreffectrequest)

| имя | тип | значение |
|---|---|---|
| `OPERATION_NONE` | int | `0` |
| `OPERATION_ACTIVATE` | int | `1` |
| `OPERATION_SELECT` | int | `2` |
| `OPERATION_CALIBRATE` | int | `3` |
| `OPERATION__MAX` | int | `4` |

## [XenoResonatorEffectResult](other.md#xenoresonatoreffectresult)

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

## [XenoResonatorInventoryResult](other.md#xenoresonatorinventoryresult)

| имя | тип | значение |
|---|---|---|
| `STATUS_NONE` | int | `0` |
| `STATUS_SUCCESS` | int | `1` |
| `STATUS_BUSY` | int | `2` |
| `STATUS_SERVER_ERROR` | int | `3` |
| `STATUS__MAX` | int | `4` |

## [XenoResonatorSlotModule](modules.md#xenoresonatorslotmodule)

| имя | тип | значение |
|---|---|---|
| `TYPE_NONE` | int | `0` |
| `TYPE_DRIVE_ATK` | int | `1` |
| `TYPE_DRIVE_DEF` | int | `2` |
| `TYPE__MAX` | int | `3` |

## [XenoResonatorUpgradeResult](other.md#xenoresonatorupgraderesult)

| имя | тип | значение |
|---|---|---|
| `STATUS_NONE` | int | `0` |
| `STATUS_SUCCESS` | int | `1` |
| `STATUS_FAILED` | int | `2` |
| `STATUS_INVALID_REQUEST` | int | `3` |
| `STATUS_BUSY` | int | `4` |
| `STATUS_SERVER_ERROR` | int | `5` |
| `STATUS__MAX` | int | `6` |
