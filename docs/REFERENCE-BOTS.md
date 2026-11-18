# Чужие боты для справки: что где лежит

Копия папки «DarkOrbit BOTS» с test machine друга (2026-11-13, только чтение): `vps-copy/DarkOrbit BOTS/` — дальше ROOT.
В git не идёт (`.gitignore`: `vps-copy/`, `vps.txt`). Можно изучать: логику, настройки, факты об игре.

**Пароли и ключи.** Файлы с учётными данными — не открывать без нужды и никогда не переписывать их содержимое в
код, документы или чат: `the reference bot|DB|one/credentials.json`, `BeheFarmBySpearhed/lib/credentials.json`,
`the reference bot/login.properties`, `the reference bot/carnage-data/carnage_license.*`, `DB|one/proxies.json`, в каждой папке the reference bot
`users.dat`, `socks5.txt`, `license-debug.txt`, `DarkOrbit BOTS/the reference bot-/credentials.json.bak` и `accounts/`; поля
с паролями встречаются в `the reference bot/configs/a reference profile.json`, `one/configs/invokes.json`.

## Где что

| Папка | Что это | Куда смотреть |
|---|---|---|
| `DB/` | the reference bot **с полными исходниками** | `DB/src/main/java/com/github/manolo8/darkbot/…`, `DB/src/main/java/eu/darkbot/api/…` — как the reference bot делает что угодно (кружение, безопасность, порталы, ремонт). Первое место для сверки «как в the reference bot» |
| `the reference bot/` | форк the reference bot, 22 плагина, 37 профилей | `configs/*.json` — профили (BL, бегемот, инвоки, врата); `config.json` → `CUSTOM_CONFIGS` — настройки плагинов; `carnage-data/blcycle_*` — логи и состояние плагина the reference bot (таймеры бегемота) |
| `one/` | the reference bot, 19 плагинов | `configs/` (в т.ч. `invokes.json`) |
| `BeheFarmBySpearhed/` | исходники плагина the reference bot для фарма бегемота (v1.2.0) | `src/main/java/com/darkichabynick/behemoth/BeheFarmBySpearhed.java`, `BeheFarmConfig.java` |
| `the reference bot - G1/`, `the reference bot - GE3/`, `killship/`, `dr srange/` | the reference bot (exe + свой JRE) | `config.json` (текущий профиль), `configs/*.json` (~23 профиля), `logs/` (сессии, `deaths_*`, `ingameLogs_*`) |
| `AstraTool/` | помощник для PvP | `config.json` |
| `DarkOrbit BOTS/` (вложенная) | копии тех же папок + `the reference bot-/` | `the reference bot-/` — отдельный пакетный бот (вход через Unity, SOCKS5, `rotation_plans/`, `rule_library.json`, `dse_threat.json`); `the reference bot/configs/quests.json` — только здесь |
| `logs/` | логи the reference bot | падение `crash-20260806-153451.log` |

Плагины в the reference bot (в `DB` те же без the reference bot и CarnagePluginPlus): the reference bot, BeheFarmBySpearhed, CarnagePluginPlus,
DarkBotPanel, DarkPlane, DefaultPlugin, DksPlugin, the reference plugin, the reference plugin, the reference plugin, Launch, LeanPlugin,
MaolPlugin, MapCyclePlugin, a reference profile, OrbitHelper, Osiris, PenguinPlugin, the reference plugin, the reference plugin, TYXPlugin,
VoTPlugin. Код большинства закрыт или обфусцирован — видны только их настройки.

## По темам: где подсмотреть

| Тема | Файлы |
|---|---|
| Кружение, выбор стороны, «нельзя» | `DB/src/.../modules/LootModule.java`, `eu/darkbot/.../SharedLootModule.java` (сделано у нас как в the reference bot, `docs/FIGHT-MOVEMENT.md`) |
| Бегемот (Mindfire Behemoth) | профили `the reference bot/configs/{BEHE SPEARHEAD,BEHE-CLOAK,a reference profile,Behe_Clear,Behemoth,Berti-optimoth-behe+clearing}.json`; `the reference bot - GE3/configs/behe.json` (раздел BEHEMOTH); the reference bot: `the reference bot/carnage-data/blcycle_debug.txt` (таймеры спавна ~15 мин по каждой BL-карте, перелёты, ~5 600 уридия за бегемота), `blcycle_state.properties`; исходники the reference plugin (точки ожидания и спавна, EMP → ISH, A-BL, HP Link) |
| Инвоки (Invoke XVI) | `the reference bot/configs/{invokes,Invokes-optimoth-Berti}.json`, `one/configs/invokes.json`, `the reference bot*/configs/MAP - Invoke XVI.json` |
| BL-мобы (Impulse, Attend, Abide, Steadfast, Strokelight, Seeker Rocket) | таблицы `NPC_INFOS` в BL-профилях the reference bot; `npcList` в профилях the reference bot (там же номера NPC: Impulse 175, Attend 176, Invoke 177, Strokelight 266, Abide 268, Seeker Rocket 159) |
| Квесты | `DarkOrbit BOTS/the reference bot/configs/quests.json` (DailyOps), профили the reference bot `QUESTS`, `MAP - Quest` |
| Врата (ABG, EBG, LoW, GoP, Hades, VoT, Astral, QZ, Labyrinth) | одноимённые профили the reference bot и the reference bot; раздел ETERNAL_BLACKLIGHT в the reference bot; LoW целиком разобран в `docs/LOW.md` (the reference plugin `LowGate`, the reference plugin `LoWModule`, the reference bot `LOW`, логи заходов) |
| Мимесис (эскорт EM Freighter) | `docs/MIMESIS.md`: the reference bot `StarManager`/`EscortProxy`, the reference plugin `MimesisMutinyGate`, the reference plugin `MimesisGateModule`, the reference plugin `PressKeyMimesis`, профили `*/configs/MIMESIS.json`, the reference bot `configs/mimesis.json` (раздел MIMESIS_MUTINY) и логи 11–12.11 |
| Кубикон | `the reference bot*/configs/cubi 2-6.json`, раздел CUBIKON |
| Настройки the reference bot целиком | любой `the reference bot*/configs/*.json` (разделы GENERAL, KILL, COLLECTOR, PET, BEHEMOTH, STROKELIGHT, ETERNAL_BLACKLIGHT, CUBIKON, QUEST_MODULE, GALAXY_GATES, ZONES…); дополняет `reference/astra-config.json` |

## Что уже видно из профилей (2026-11-13)

- Бегемот: вплотную (радиус 150–300), без кружения (`NO_CIRCLE`, `LEECH_OPTIMAL`), A-BL, EMP-01 → ISH-01, питомец
  HP Link; формация в атаке — Drill.
- Invoke XVI: радиус 500–580, приоритет высокий, A-BL, пеленгатор питомца, EMP/ISH/HP Link.
- Impulse II / Attend IX: радиус 550–600, обычные патроны; Attend часто не бьют (`kill=false`, `PASSIVE`).
- Abide I / Steadfast III: почти везде не бьют (`kill=false`, `PASSIVE`, радиус 150–350).
- Формации: атака Drill, бег и роум Star/Wheel, сбор ящиков — конфигурация 2 + Veteran.

Не разобрано: закрытый код плагинов и the reference bot (не декомпилировали), предпочтительные зоны в профилях (base64-сетки),
`the reference bot-/rule_library.json`, `dse_threat.json`, файлы `deaths_*` the reference bot.

## Бегемот при чужих «поездах» и сами поезда (the reference bot, 2026-11-13)

**Фарм бегемота, когда рядом группы-поезда и бьют нас** — плагин the reference bot в профиле `the reference bot/configs/a reference profile.json`
(`CUSTOM_CONFIGS` → `eu.darkbot.blcycle.behaviours.BLCycleBehavior`; включён в `PLUGIN_INFOS`):
- `enemyEscape.behemothPolicy = IGNORE_ATTACKED_USE_COUNT` при `attackedSeconds = 0`, `enemyCount = 0` — у бегемота не
  убегать ни от атак, ни от числа врагов;
- `behemoth.avoidEnemyOrbit = true` — не вставать в кольцо, по которому вокруг бегемота кружат чужие группы;
- прилёт к самому спавну: `approxLeadSeconds 0`, `preHoldSeconds 1`, `recoveryLeadSeconds 30`; таймеры спавна по
  каждой BL-карте (`carnage-data/blcycle_state.properties`), обход 1→2→3BL, `travelSeconds 130`, `giveUpAfterSeconds 60`;
- маскировка: `autoCraftCloak` и `useCloak` при формации Heart (`has-formation(heart, hero())`), питомец на HP Link
  (`PetLinkBehaviour`);
- в логе `carnage-data/blcycle_debug.txt` побегов нет вовсе; 67 бегемотов по ~5 600 уридия.

Защита «от поездов» есть, но в профилях бегемота **выключена** (настроена, не включена): the reference plugin `AntiTrain`
(`maxEnemies 3`, `ignoreDistance 1500`, `run true` — 3+ врага ближе 1500 → бежать) и Shared `CrowdAvoidance` (5 в радиусе
300, NPC и враги, `avoidDrawFire`). То есть у бегемота нарочно не убегают.

**Поезда (группа идёт за лидером):**
- `the reference bot/configs/CitaFollow by Patron.json`, `Behemoth_CITA.json` — модуль `com.punikekk.modules.follow.FollowModule`
  (the reference plugin): идти за лидером, лидер отмечен тегом игрока `maintrainleader` (`PLAYER_TAGS`); поезд Цитаделей на бегемота;
- `eu.darkbot.drmalito.minicore.MiniTrain` — настроен в `Behemoth_CITA`, `Berti-optimoth-behe+clearing` (защита RSB/
  инста/ПЭМ, ожидание на BL), не включён;
- the reference plugin `GroupManager` / `GroupFollower` / `HadesLeader` — в `Berti-optimoth-behe+clearing`, `Invokes-optimoth-Berti`;
- Penguin `modules.follow` — `HADES`, `VoT`, `Prots`, `InmortalUnion`, `astralGate` (`follow_id`, `follow_flags`,
  `follow_master_map`);
- the reference bot: раздел BEHEMOTH `followLeader` + `leaderId`; в KILL — `avoidTrain`.

Код этих плагинов закрыт — видны только их настройки и логи.
