# LoW («Lord of War», групповые врата): как устроены, как проходят, как делают боты, как сделаем мы

Разбор 2026-11-18 по задаче внедрить LoW в наш бот. Источники: the reference bot на test machine (`vps-copy/`: ядро, the reference plugin
`LowGate`, the reference plugin `LoWModule` — байткод через `javap`, профили the reference bot/one `LoW.json`, лог the reference bot 2026-10-24),
the reference bot (профили `MAP - Low.json`, `LoW Noob Acc.json`, логи killship/G1/dr srange 2026-08, GE1 2026-10), клиент
(`reference/decompiled/2026-11-04`), наш протокол (`reference/protocol/packets-2026-11-18.json`), сеть (официальные
форумы EN/DE/TR/ES, darkorbitwiki, исходники DOPE 2020 и Darkside 2026 на GitHub). Кода не копируем, только факты.

## 0. Коротко

- LoW — не «кольцевые» врата: ничего не строится, частей, ключей и жизней нет. Портал типа 34 стоит всегда на x-3 каждой
  компании (1-3, 2-3 — слева вверху, 3-3 — справа вверху), карта 200 «LoW» 21 000 × 13 100, своя копия (инстанс) на группу.
- Вход только группой **от 3 человек**: лидер прыгает первым и открывает инстанс, остальные должны войти за **5 минут**,
  иначе инстанс отменяется и всех выбрасывает на x-1. Врата «включаются» (`The LoW Gate has been brought online!`), когда
  вошли все участники группы.
- Внутри: стены (красные камни; NPC пролетают, игроки нет), старт в левом нижнем углу, штаб в центре (регенерация HP вне
  боя: 2 500/с, после реле 5 000 → 10 000 → 20 000/с), **4 реле**. Реле заряжается лазерами, только когда на карте нет NPC;
  заряженное реле вызывает следующую волну и следующее реле. После 4-го — босс **Century Falcon** (12 M HP / 9 M щита,
  ~70 k урона) со свитой Vagrant. Убит босс — `You’ve completed the LoW Gate. Great job!`, всех выбрасывает на x-1.
- Выхода нет: только смерть или босс. Смерть — возрождение снаружи, вернуться можно, пока врата идут и ты в группе; вся
  группа мертва — 5 минут на возврат. Камикадзе питомца запрещён правилами с 2015. Варп корабля внутрь убран в 2015.
- Финальной награды нет — только за NPC, ×3 к обычным; «котёл» ≈ 35 400 ури, 7 M опыта, 26 400 чести на все врата, он
  делится на участников (3 → ≈ 11 800 каждому). Босс — 15 000 ури, 3 M кредитов, 15 000 чести (в логе the reference bot они
  приходят одной строкой). Проход сильной группой 12–16 мин по логам, у the reference bot на test machine ~10 мин.
- Главная «хитрость» ботов: помощники выходят из группы сразу после запуска инстанса — основной проходит один и получает
  весь котёл (the reference bot `leaveGroupAndStay`, в логе the reference bot «6313163 left the group» сразу после «Instance found»;
  killship получал за босса все 15 000 ури). По правилам игры соло «не разрешено», хотя технически работает.

## 1. Про «dope bot» и настройки со скриншота

В сети **ни одна** страница не содержит строки «Wait for all group members on entry», «Wait at relay», «Leave 3 Vagrants
alive», «Shoot same target as group leader», «2nd hangar», «Ship warp slot», «Complete gate solo (optimizations)» — такой
интерфейс не индексируется (Discord-клиент или панель за логином). Под именем DOPE есть два разных бота: DOPE 2019–2020
(пакетный, C#, `powerofdark.space`, закрыт в 2020, исходники утекли — LoW там **нет**, врата α…κ, VoT, Kronos, Kuiper, QZ)
и DOPE Legacy / «DOPE v2» 2026 (облачный, `app.dope-legacy.com`, €0,20/день; на сайте ни LoW, ни групп, ни ангаров).
Ни один источник не называет DOPE «второй версией» the reference bot или the reference bot. Значит, настройки со скриншота читаем по
механике врат, а не по чужой документации (расшифровка в п. 5). **Просьба:** навести мышь на каждый значок ⓘ у этих
настроек и прислать подсказки — они дадут точные формулировки.

## 2. Механика врат (подтверждённые факты)

### Вход, группа, инстанс

| что | факт | источник |
|---|---|---|
| карта | id 200 «LoW», 21 000 × 13 100 | `maps.json`, the reference bot `StarManager` `.addGG(200, "LoW").accessOnlyBy(34, "1-3", "2-3", "3-3")` |
| портал | `JumpgateCreateCommand.designId` 34 на x-3, постоянно; постройки, частей, энергии, ключей, ранга нет | the reference bot, FAQ 2013/2015 |
| группа | минимум 3 (максимум 8), лидер прыгает первым, остальные — за 5 минут; меньше трёх на карте → отсчёт ~5 мин и выброс на x-1 | redesign 04.02.2015 (board-en 99464), TR FAQ |
| очередь | после `JumpRequest` в портал 34 сервер отвечает `PlayerQueueRegistrationCommand{gateId, positionInQueue}` (повтор — `PlayerQueueAlreadyRegisteredCommand{gateId}`); в логе the reference bot «Instance found - Beaming players to the instance ...», затем перенос на карту 200 (как смена карты: `ReloginCommand` + переподключение) | протокол, лог the reference bot 2026-10-24 |
| старт | «The LoW Gate has been brought online!» — когда вошли все участники; до этого реле заряжать нельзя | лог the reference bot, правила 2015 |
| вышел из группы до старта | выброс на x-1 | правила 2015 |
| вышел/выгнан после старта | может доиграть, но после смерти не вернётся | правила 2015 |
| отключился | врата продолжаются, вернуться можно, пока в группе | правила 2015 |
| смерть | возрождение снаружи (жизней нет, не как в ABG); вход снова через портал, пока врата активны; вся группа мертва — 5 минут на возврат, иначе врата потеряны | правила 2015 |
| выход | нет: смерть или босс. После босса всех переносит на x-1 | ES FAQ, Wikipedia, логи |
| стадии | у каждого игрока есть «стадия рейд-врат» (`RaidGateGameStageModule{isInGate, gameStage}`, в составе `GroupMemberInitializationCommand` и обновлений участника); клиент красит значок участника: та же стадия / другая / не во вратах (`RaidGateConstants`) — удобный признак «все уже внутри и на той же стадии» | клиент |
| запреты | камикадзе питомца запрещён; варп кораблей внутрь убран (2015); соло «не разрешено» (2016, 2020), но ограничений кроме «3 в группе» нет; перезарядки врат нет | board-en 2015/2016, board-de 2020 |

### Карта, реле, штаб

- Старт — левый нижний угол; красные камни — стены для игроков (NPC пролетают); за стенами радиация.
- Центр — штаб пиратов / станция лечения: HP восстанавливается только вне боя, 2 500/с до реле, 5 000 после 1-го,
  10 000 после 3-го, 20 000 после 4-го. После всех реле — «функции ангара: ремонт и торговля рудой» (TR/ES FAQ).
- Реле — 4 станции. В клиенте это `AssetCreateCommand` с `type` 31 (`ASSETTYPE_RELAY_STATION`, класс `Relay`, картинка
  `relay`), в the reference bot — `Relay extends MapNpc` без имени. **Id фиксированные: 100000101–100000104**; the reference plugin бьёт их
  в порядке **104 → 102 → 103 → 101** (комментарий автора «в порядке появления»), номер реле = id − 100000100. Выбирается
  как корабль: клиент шлёт `ShipSelectRequest` с id актива (`TryToSelectMapAssetCommand`), попадания приходят
  `AttackHitAssetCommand`. Заряжать можно только когда NPC на карте нет (иначе предупреждение); реле 1 волну не вызывает,
  реле 2–4 вызывают NPC вокруг себя. Заряд — несколько секунд лазерами (2014: 5–6 с), радиус у ботов 400.
- Сообщения в игре: «Relay station activated» (3–4 за проход), «The LoW Gate has been brought online!», «You’ve completed
  the LoW Gate. Great job!». В каком пакете они идут — **не записано**, смотрим первой записью.

### NPC (текущие значения ×3 после 2015; darkorbitwiki ≈ 2023 = board-de 2020)

| NPC | штук | HP | щит | опыт | честь | кредиты | ури | наш номер (`npcs.json`) |
|---|---|---|---|---|---|---|---|---|
| Vagrant | 14 (+свита босса) | 80 000 | 80 000 | 9 000 | 12 | 45 000 | 24 | 42 / 67 |
| Marauder | 17–20 | 200 000 | 120 000 | 18 000 | 24 | 90 000 | 48 | 43 / 68 |
| Outcast | 17–18 | 300 000 | 160 000 | 27 000 | 36 | 150 000 | 72 | 44 / 69 |
| Corsair | 10 | 400 000 | 240 000 | 39 000 | 48 | 240 000 | 96 | 45 / 70 |
| Hooligan | 17 | 750 000 | 600 000 | 48 000 | 96 | 375 000 | 192 | 46 / 71 |
| Ravager | 17 | 900 000 | 600 000 | 54 000 | 192 | 480 000 | 384 | 47 / 72 |
| Convict | 16–17 | 1 200 000 | 600 000 | 480 000 | 300 | 660 000 | 450 | 48 / 73 |
| Century Falcon | 1 | 12 000 000 | 9 000 000 | 3 000 000 | 15 000 | 3 000 000 | 15 000 | 49 / 120 |

Имена в игре `-=[ Vagrant ]=-` … `-=[ Century Falcon ]=-`. Порядок волн — от слабых к сильным (Vagrant → Marauder →
Outcast → Corsair → Hooligan → Ravager → Convict, местами смешанные), волны появляются у синих кругов и при заряде реле;
после 2015 каждая волна один раз (≈126 NPC + босс). NPC стреляют лазерами и ракетами, на ~10 % HP убегают в случайную
точку (не возрождаются), сами гонятся за игроком (с 2014). Vagrant быстрее игрока. В логах смертей the reference bot слабый
аккаунт гибнет от Century Falcon и Vagrant, сильный — изредка от Ravager/Convict/Corsair/Outcast.

### Century Falcon и свита

- Появляется после 4-го реле (по DE FAQ — слева вверху, по TR — в центре); гонится за игроком всегда; меняет цель после
  залпа; ракеты PLT, «Rocket Turbo и REP-5» (2014); **регенерирует HP и щит, пока его не бьют** — стрелять без пауз,
  на ~10 % HP уходит в угол и отхиливается, если затянуть.
- Свита — Vagrant: 20–30 при появлении, ещё столько же около 1/4 HP босса; по убеждению игроков (2018, 2022, PL/FR
  форумы) новая стая приходит, когда перебита вся предыдущая → **оставляют минимум 3 Vagrant живыми** и бьют босса.
  Штаб не подтверждал; the reference plugin в коде оставляет ≤ 4, dope bot — 3 (настройка).
- Награда за босса приходит целиком, достижение «Falconer» — тем, кто стрелял в момент смерти.

### Награды и экономика

- Конца-награды нет (все FAQ, штаб 2020: «ури/время, а не ури/игрок»); котёл ≈ 35 400 ури / 7 M опыта / 26 400 чести /
  35,4 M кредитов, делится на участников: 2 → 17 700, 3 → 11 800, 4 → 8 850 … 8 → 4 425 ури каждому.
- Ящики падают только с босса. Ролики 2024: «130k uri/h at 15-minute LoW gate», «100k uri/hour LoW gates».
- Миссии: ур. 21 «Contact Request» (200 Vagrant на LoW), «And Carry On» (50 Outcast + 10 Hooligan + 3 Century Falcon);
  цепочка «Nightmares Unbound» (№ 45, 46, 48, 50 — 40 M урона по Falcon, 74).

## 3. Как проходят люди

- Трое: двое стреляют, один танкует (SAB + кольцо/Spectrum) или по очереди лечатся в штабе; на боссе хоть один всегда
  стреляет, чтобы он не регенерировал; танк отводит босса, остальные выбивают Vagrant, оставляя 3; «SAB, пока у босса
  щит, потом x4». Слабым — Citadel, Aegis-лекари; быстрый урон — Cyborg/Venom; Diamond против залпов босса.
- Vagrant гонятся и убегают — бить с «агрессивным преследованием», но не дальше 1 000–1 500 от группы (the reference bot
  `maxDistanceToChase`).
- Мин в гайдах нет; EMP/ISH/способность Orcus — только как «спасение жизни» у ботов на боссе.
- Смена корабля внутри: варп внутрь убран (2015), на x-1 после врат варп/смена ангара доступны. Откуда у dope bot «2nd
  hangar»/«Ship warp slot» — см. п. 5.

## 4. Как делают боты

### 4.1 the reference bot the reference plugin `LowGate` (модуль SimpleGalaxyGate, `gateId` 200; профиль the reference bot `LoW.json`)

- Карта 200, вход с x-3; реле = NPC без имени с id из `RELAY_IDS` = [100000104, 100000102, 100000103, 100000101]
  (порядок атаки), статус «Attacking Relay %d», радиус реле 400; **реле бьются только когда NPC нет**
  (`shouldKillNpc`: реле при живых NPC → NO).
- NPC по умолчанию 540 + AGGRESSIVE_FOLLOW; Vagrant 540 / приоритет 100; Century Falcon 580 / 50 / NO_CIRCLE. Флаги
  врат: без прыжков, без центра, без «далёких целей», «safe refresh» выкл., камикадзе «никогда».
- Состояние босса NONE → ARRIVED (появился Falcon) → DESTROYED → `forceRefresh` (перезаход). Статусы «Boss has arrived!»,
  «Boss destroyed!». Vagrant не оставляет, группу не ждёт, мин и ангаров нет.
- Профиль the reference bot: NPC на карте 200 — Convict 590 (приоритет −95, первым, STICK_TO_TARGET, RSB), Outcast/Ravager/Corsair/
  Hooligan/Marauder 540 (AGGRESSIVE_FOLLOW, STICK_TO_TARGET), Century Falcon 580 (приоритет 50, RSB, HP Link, способность,
  предметы), Vagrant 540 (приоритет 100 — последним), «! SHIP TYPE 9999 NOT DEFINED !» 540 — неизвестный тип корабля на
  карте 200 (вероятно, реле как корабль-сущность; проверить записью). GROUP: принимать приглашения, белый список/приглашать
  тег «LOW», открытые приглашения. Ремонт 25–65 %, бесконечные смерти, возрождение на базе, ждать 90 с. the reference plugin
  `RefreshGateComplete{low: true}` — перезаход после «completed».

### 4.2 the reference plugin `com.punikekk.modules.LoWModule` (отдельный модуль, у друга настроен в том же профиле)

Настройки: `REPAIR {min 0.5, max 0.9}`, `ATTACK_CONFIG/REPAIR_CONFIG/ROAM_CONFIG`, `WAIT_FOR_ALL_MEMBERS` (у друга да),
`FALCON_LIFE_SAVER {USE_EMP_AT, USE_ISH_AT, USE_ORCUS_ABILITY_AT}` (доли HP, у друга 0 = выкл.). Логика по тику:
1. Не на карте 200 → TRAVELING: питомец выкл., конфигурация roam, `MapModule` на карту 200 (сам через портал 34).
2. На карте остались только `MapNpc` (реле) и `WAIT_FOR_ALL_MEMBERS`, а не у всех участников группы `mapId == 200` →
   WAITING_FOR_MEMBERS: конфигурация ремонта, реле **не трогает** (стоит).
3. Ремонт с гистерезисом (HP < min → чинится до max) → REPAIRING: ничего не делает (стоит).
4. Только реле → ATTACKING_RELAY: цель — NPC, ближайший к точке **(12 000, 6 000)**, круг 450, стрелять.
5. Иначе ATTACKING: цель = min по (расстояние + 100, если не текущая, − 400, если Century Falcon); **при живом Falcon и
   ≤ 4 Vagrant на карте Vagrant не выбираются** (оставляет свиту); конфигурация: цель дальше 2 000 → roam, иначе боевая;
   круг по радиусу NPC; на Falcon — «спасение жизни»: HP < порога → способность Orcus (`ability_orcus_assimilate`, раз в
   1 с), ISH (`equipment_extra_cpu_ish-01`), EMP (`ammunition_specialammo_emp-01`), спецпредметы раз в 3 с.
Группа: ждёт по `GroupMember.mapId`, целей лидера не копирует, реле «по номеру» не ждёт.

### 4.3 the reference bot (модуль `LoW`, раздел `LOW`; у друга три аккаунта: killship, G1, dr srange)

`LOW {followEscapingNpc true, lockDiff 50, maxDistanceToChase 1000 (по умолчанию 1500), waitAllMembers false, followMode
false, leaveGroupAndStay false, reloginAfterLowGate false, infectShip false, useIsh (killship да, 40 %), useEmp false (45 %),
useOrcusAssimilate true}`. Сайт: «LoW with chase distance, follow mode and leave-group for more uridium». NPC карты LoW:
все 540, UCB-100, Moth, «Ignore Attacked», «Aggressive Follow», RSB (Hooligan — RCB), «Ignore Boxes»; Vagrant приоритет
100, остальные 2, Century Falcon −1000 (первым) + HP Link, Energy Leech, EMP, ISH, Pet Locator, способность; Convict —
способность. Питомец HP Link от 70 %. Рабочая карта 7 (2-3), конфигурации 1, формация Wheel везде.
Группа (`INIVITATION`): лидер ×ĐEΔĐPØØL× (у остальных `accept` + `setLeader`), остальные друг друга приглашают
(`invite true`, `acceptAny` у killship), `openInvite`. Есть профиль «LoW Noob Acc» — слабый аккаунт, которого
проводят ради наград (в логе GE1 он гибнет от Falcon/Vagrant по 2–5 раз в час).
Лог killship 2026-08-17 (73 прохода за несколько дней): 2-3 → `jump iniate 7 200` → через 3 мин «brought online» → через
12–15 мин «completed» + 3 420 000 опыта, 20 315 чести, 3 000 000 кредитов, 15 000 ури → выброс на 2-1 → перезаход →
прыжковый CPU прямо на карту 200 («CPU jump completed», см. 4.3.1) (весь цикл ≈ 15–17 мин). Заходы без «online» длятся ровно
5,5 мин и кончаются выбросом — участники не собрались за 5 минут.

### 4.3.1 Разбор игровых логов G1 (the reference bot, август и 2.11.2026)

Логи `the reference bot - G1/logs/ingameLogs_*` (награды и тексты игры), `deaths_*`, профиль `configs/MAP - Low.json`.

- **Вход прыжковым CPU прямо на карту 200** (`GENERAL.useJumpCpu true`, в логе killship `jump iniate 7 200`): после
  «completed» его выбрасывает на x-1, через ~30 с «CPU jump completed. Map switched.», ещё через ~25 с идут награды за
  NPC LoW (45 000 / 90 000 кредитов) — он уже на карте 200, к порталу на x-3 не летает. «brought online» — через 2 мин
  (медиана, август) или 40 с (ноябрь) после прыжка; NPC бьются и до этого текста.
- **Проход.** Август: «online» → «completed» медиана 12–14 мин, цикл 15–18 мин, 50–80 проходов в сутки; на проход
  ~16–17 Convict, ~17 Hooligan, ~17 Outcast, 15–20 Ravager, 20–28 Marauder, 5–10 Corsair и мало Vagrant. Котёл не делится:
  босс даёт 3 000 000 кредитов и 15 000 ури целиком, NPC — табличные суммы, ~35к ури за проход. 2.11: проход 6 мин,
  цикл 7 мин, 178 проходов за 36 ч, но все суммы ≈ 1/3 (босс 1 056 077 кредитов и 5 146 ури, NPC 128 165 / 66 ури) — шли
  втроём своей группой, награды делились, зато каждый из трёх получал свою долю (~73к ури/ч чистыми на аккаунт).
- **Конец прохода = смерть Century Falcon**: «You’ve completed the LoW Gate» и награда за босса приходят в одну секунду.
- **NPC.** Все 540, UCB-100, RSB (Hooligan — RCB), формация Moth, «Ignore Attacked», «Aggressive Follow», «Ignore Boxes»,
  Outcast/Ravager/Convict/Hooligan — «Don't let to corner». Приоритет: Century Falcon −1000 (первым, как только виден),
  все остальные 2, **Vagrant 100 — последними** (ровно 3 Vagrant он не оставляет, свиту просто бьёт в самом конце);
  реле — в списке NPC как «Relay 101…104|LoW», приоритет 0, радиус 500, MCB-25.
- **Босс.** UCB-100 + RSB, способность корабля, HP Link питомца от 70 %, Energy Leech, Pet Locator; EMP и ISH в строке
  NPC отмечены, но в разделе `LOW` выключены (`useIsh/useEmp false`), Orcus assimilate включён. Бустеры DMG/HP/CD.
- **Расход.** Крафт за уридий: RSB-75 по 150 000 за 28 000 ури и Seprom по 50 000 за 70 000 (`CRAFT`, когда меньше 5 000),
  пиявка за кредиты (`craftLeechCredits`: −1 000 000 кредитов → «1 Energy leech» каждые ~2 прохода). За 26 ч / 78 проходов
  274 000 ури (~3,5к на проход, ~10к/ч) при приходе 2,7 M.
- **Гибели** редки: 1 за 26 ч (24.08), 2 за 14 ч (21.08); убивают Century Falcon, изредка Convict/Ravager/Outcast/Vagrant.
- Группа (`INIVITATION`): приглашает TђєKιllєя и DR STRANGE, принимает любого, `waitAllMembers false`.

### 4.4 Как это крутится у друга на the reference bot (лог `DB/logs/2026-10-24`)

«Invite from ×ĐEΔĐPØØL×» → (помощник «6313163 left the group», его приглашают снова — «No player exists with this name»)
→ «Instance found - Beaming players to the instance ...» → через ~1 мин первые награды → «Relay station activated»
14:33, 14:35 → «completed» 14:36 (≈ 4,5 мин от инстанса!) → перезаход → снова «Invite from» → «This player is already
in a group» … Проход каждые ~10 мин; помощник выходит из группы сразу после запуска инстанса.

### 4.5 Другие

Darkside 2026 (C#, исходники): полный набор пакетов группы (`InvitationCreationRequest`, `GroupMemberUpdateCommand`,
`TargetModule`, `RaidGateGameStageModule`), смена ангара через сайт `changeHangar&hangarId=`, модуль LoW не реализован.
DOPE 2020: группа «Assist» (помогать участнику с его NPC, приоритет 50), ангары «Default / 5-3 collector / 5-2 seller».
the reference plugin «Sentinel»: идти за лидером, копировать формацию, прыгать за ним, помогать бить. Vertex заявляет LoW.

## 5. Настройки dope bot со скриншота — что это по механике и как сделать у нас

| настройка | механика | у кого есть | как у нас |
|---|---|---|---|
| Wait for all group members on entry | врата включаются, когда вошли все; до этого реле не заряжать | the reference plugin `WAIT_FOR_ALL_MEMBERS`, the reference bot `waitAllMembers` | ждать у реле 1, пока у всех участников `mapId == 200` / `isInGate`, затем «brought online» |
| Wait at relay (Relay 1…4) | перед зарядом реле N остановиться: собрать группу, подлечиться в штабе (регенерация растёт с каждым реле), дать слабым догнать | нет у the reference bot/Astra | настройка «ждать у реле N»: стоять у реле (круг 450), пока участники не рядом (≤ 1 500) и HP ≥ порога |
| Leave 3 Vagrants alive | при живом Falcon не добивать последних N Vagrant — иначе новая стая | the reference plugin (жёстко ≤ 4) | число N в конфиге (3), условие — Falcon на карте |
| Always chase | NPC убегают на 10 % и гонятся сами; преследовать всегда, а не только в радиусе | the reference bot `followEscapingNpc` + `maxDistanceToChase`, the reference bot AGGRESSIVE_FOLLOW | наш `AGGRESSIVE_FOLLOW` + предел удаления от группы/штаба |
| Shoot same target as group leader | сосредоточенный огонь: ведомые бьют цель лидера (в пакетах группы есть `TargetModule{name, health, shipType}` цели каждого участника, **без id**) | the reference plugin «помогать бить», DOPE «Assist» | ведомый ищет среди видимых NPC того же имени с теми же HP/щитом (± 1 %), что у цели лидера; иначе своя цель |
| Use mines (тип) | мины против стаи Vagrant вокруг босса / у реле (the reference bot FOLLOW `useDDM01`, `typeOfMine`) | the reference bot (в follow) | `useItem` мины (`mine_…`) из слот-бара, когда рядом ≥ K NPC и мина не на перезарядке; в гайдах игроков мин нет — польза под вопросом |
| 2nd hangar | корабль/оснастка для LoW в другом ангаре (как the reference plugin `switchShip: ship_for_gate / ship_for_build`): переключиться перед вратами и обратно после | the reference plugin, the reference plugin, DOPE, Darkside (смена ангара на сайте) | у нас смены ангара пока нет (`HangarShipActivateShipRequest{shipId}` в протоколе есть) — **догадка**, нужны подсказки ⓘ |
| Ship warp slot (0…) | варп корабля на карте (окно `ship_warp`: `ShipWarpWindowCommand{ships[] {shipId, hangarId, hangarName, mapId, uridiumPrice, voucherPrice}}` → `ShipWarpRequest{shipId}`, 200 ури или 1 ваучер, отсчёт 10 с, срывается движением/атакой); «slot» — скорее номер корабля в этом списке | — | варп на x-1/x-3 к кораблю для врат, не внутри (внутрь запрещено) — **догадка** |
| Complete gate solo (optimizations) | помощники после «online» выходят из группы (или улетают), основной доигрывает один и получает весь котёл; «оптимизации» — вероятно, не ждать участников, не делить цели, не тратить время у реле | the reference bot `leaveGroupAndStay`, у друга в логах | роль аккаунта: «основной» / «помощник: войти, дождаться online, выйти из группы и ждать на x-1 следующего захода» |

## 6. Что уже есть у нас и чего не хватает

Есть: карта 200 в `maps.json`; номера NPC; `AssetCreateCommand`/`AssetRemoveCommand` → `WorldSnapshot.Asset(id, type,
x, y…)` (тип 31 = реле); группа — `GroupInitializationCommand`/`GroupMemberUpdateCommand`/`LeaderChangeCommand` →
`WorldSnapshot.Group(id, leaderId, members[Member{id, name, mapId, x, y, health, targetName, targetHealth…}])`;
правила группы `BotConfig.GroupRules` и `GroupWatch` (принять/пригласить/выйти/выгнать/передать лидерство как у the reference bot);
выбор цели `ShipSelectRequest` (`Actions.select`), огонь `AttackLaserRequest`, предметы `Actions.useItem`; `GateModule`
с боем во вратах по the reference plugin, `Attacker.gateStyle`, спасение жизни/ремонт `Safety`; перезаход; модель порталов.

Не хватает (по порядку работы):
1. **Запись** одного захода снифером с официальным клиентом (нужны 3 аккаунта или друг): пакеты очереди
   (`PlayerQueueRegistrationCommand`), перенос в инстанс, реле (актив 31 + корабль-сущность? id 100000101–104?), заряд
   реле (есть ли прогресс в пакетах), системные тексты «brought online»/«Relay station activated»/«completed», выброс на
   x-1 после босса, что приходит при смерти и возврате. Без записи модуль пишется вслепую.
2. `World`: реле как цель (актив типа 31 → `Relay(id, x, y)` в снимке; выбор через `ShipSelectRequest` с id актива,
   попадания `AttackHitAssetCommand`); `RaidGateGameStageModule` участника (`isInGate`, `gameStage`) в `Member`;
   `PlayerQueue…` в состояние героя («в очереди в инстанс»).
3. `GateCatalog`: врата `low` (карта 200, портал 34 на x-3, без постройки, NPC с радиусами из профилей: все 540, Falcon 580
   NO_CIRCLE, Convict 590).
4. Модуль `LoWModule` (отдельный, как `EternalGate`), конфиг `modules.low`:
   - роль аккаунта: `leader` / `member` / `helper` (помощник выходит после online);
   - сбор: лидер ждёт у портала на x-3 всех из списка группы (онлайн, на x-3, в группе), прыгает первым; ведомые прыгают,
     увидев у лидера `mapId == 200` (или `isInGate`), не позже чем через 5 минут; никто не собрался за `gatherTimeout` —
     отложить попытку;
   - внутри: `waitForAll` (реле 1 не заряжать, пока не все внутри / не «online»), `waitAtRelay` N, NPC из таблицы, реле в
     порядке the reference plugin (104, 102, 103, 101) только когда NPC нет, радиус 400; `leaveVagrants` 3 при живом Falcon;
     `chase` (преследование, предел от группы); `followLeaderTarget`; Falcon: NO_CIRCLE, `lifeSaver` (EMP/ISH/Orcus по HP),
     HP Link питомца; ремонт — круг у цели/отход в штаб (центр, регенерация); мины по желанию;
   - после «completed» (или выброса): с x-1 на x-3 (своим ходом или прыжковым CPU, как the reference bot), снова сбор; смерть —
     возрождение, назад в портал, пока врата активны и мы в группе; «вся группа мертва» — вернуться за 5 минут;
   - статистика: проходов, ури за проход, время прохода (как `HourlyReport`).
5. Аккаунты для LoW: в `AccountSettings` группа аккаунтов («группа LoW»: кто лидер, кто помощники); менеджер запускает
   их вместе; помощникам достаточно минимальной оснастки — они только входят (пример друга «LoW Noob Acc»); основной
   должен тянуть босса один (12 M HP + свита, ~15 мин у UFE). Прокси у каждого свои (как сейчас).

## 7. Вопросы пользователю

1. Подсказки ⓘ у настроек dope bot (особенно «2nd hangar», «Ship warp slot», «Complete gate solo») — скриншоты.
2. Сколько аккаунтов пойдёт в LoW и какие: один сильный + два слабых «для входа» (схема друга) или три равных?
3. Схема наград: честно делить на троих или помощники выходят из группы после «online» (по правилам игры соло «не
   разрешено»; у друга так работает месяцами)?
4. Можно ли записать проход снифером с другом/тремя своими аккаунтами на gb2 или только на GE1?

## 8. Как сделано у нас (2026-11-18, первая версия, без живой проверки)

Решение пользователя: точно как у the reference bot, но оставлять 3 Vagrant; три аккаунта приглашают друг друга, лидер всегда
один; лидер проходит сам, а группа после захода выходит; врата пройдены — вся группа снова идёт в LoW.

**Модуль `LoW (групповые врата)`** (`BotConfig.Module.LOW`, `orbit.bot.mod.LowModule`, вкладка «LoW» в окне конфига,
настройки `modules.low`). Один и тот же конфиг ставится всем аккаунтам группы; роль решает имя: `leader` — лидер, остальные
из `members` — помощники (режимы `solo`/`anchor`) или участники (`together`).

- **Сбор.** Лидер летит на x-3 своей компании, встаёт у портала типа 34 (не на нём), приглашает участников (`GroupWatch`
  с правилами модуля: принимать только своих, приглашать, лидерство — лидеру), ждёт, пока в группе не меньше `minGroup` (3)
  и все из списка на x-3 в радиусе 2 500 от портала, не дольше `gatherMinutes` (10); затем прыгает первым. Помощники по
  доске (`LowBoard`, общая в программе, по имени лидера) приходят на x-3, принимают приглашения, стоят у портала и прыгают,
  когда у лидера в пакетах группы карта 200 / `isInGate` (или доска говорит «вошёл»), не позже 4 минут после него.
- **Во вратах** (`pick`): NPC по приоритету и расстоянию (цель держится, пока по ней стреляем и она в досягаемости);
  реле (`World.RELAY_NAME`, актив типа 31 как корабль-цель, радиус 400) — только когда NPC нет, в порядке the reference plugin
  104 → 102 → 103 → 101 (неизвестные id — ближайшее к точке the reference plugin 12 000/6 000); при `waitForAll` реле не трогаются, пока
  не пришёл текст «brought online» или все участники группы не на карте 200; `waitAtRelay` N — перед зарядом реле N
  ждать участников в 1 500 от него (не дольше 90 с). При живом Century Falcon — правило the reference plugin: ближайшая цель (текущая
  на 100 ближе, Falcon на 400 ближе), **Vagrant не трогаются, когда их осталось `leaveVagrants` (3) или меньше**. Falcon
  без кружения, 580, HP Link питомца, спасение жизни `lifeSaver` (EMP/ISH по порогам HP, способность корабля).
  `chaseMax` (1 500) — убежавшая цель дальше этого бросается ради ближней. `followLeaderTarget` — участник бьёт цель
  лидера (по имени и HP из `TargetModule`, id сервер не шлёт). Мины `mines` — по желанию, когда рядом ≥ `minNpcs` NPC.
  Между волнами ящики в `boxRadius`, иначе стоим. Ремонт — круг у цели на 2 000 (как во вратах).
- **Запуск врат и помощники.** Текст «The LoW Gate has been brought online!» (или все в группе внутри) — лидер пишет на
  доску STARTED. Помощник через 10 с: в `solo` выходит из группы, затем (`helpersExit = exit`) перестаёт стрелять и стоит у
  NPC, пока его не уничтожат (из врат выхода нет, выйти из игры там нельзя), возрождается на базе и просит «отдых»
  (`BotModule.restRequest`: выход из игры до фазы GATHER у лидера, не дольше `restMinutes`); `anchor` — то же без выхода
  из группы (вышедший из игры остаётся в группе — лидер после гибели сможет вернуться); `helpersExit = stay` — остаётся
  и бьёт своих NPC. `together` — все воюют в группе и после гибели возвращаются, пока врата активны.
- **Конец.** «You’ve completed the LoW Gate. Great job!» (или перенос живым на x-1) — проход засчитан (лог «LoW: врата
  пройдены за N мин, +U уридия»), доска DONE → помощники просыпаются по GATHER, лидер снова собирает группу. Гибель лидера:
  пока врата активны (40 мин) и группа есть — назад в портал, иначе новый сбор.
- **Мир:** `WorldSnapshot.Low` (очередь `PlayerQueueRegistrationCommand`, тексты online/relay/completed),
  `Member.inGate/gateStage` (`RaidGateGameStageModule`), реле как NPC-цель без HP. `GateCatalog`: врата `low` (карта 200,
  портал 34, радиусы NPC, `LOW_RELAY_ORDER`).

**Не проверено вживую** (нужна запись снифером одного захода, п. 6): идут ли тексты врат как `0|A|STD|…`; реле — актив 31
с id 100000101–104 и бьётся ли оно `ShipSelectRequest`/`AttackLaserRequest` по id актива (или приходит ещё и как корабль);
очередь инстанса и перенос; остаётся ли вышедший из игры в группе; распадается ли группа из одного; делится ли котёл.
Прочие настройки dope bot («2nd hangar», «Ship warp slot») не делались — ждём подсказки ⓘ.

## 9. Сверка с источниками 2024–2026 (2026-11-18): что знаем и что нет

Опора только на 2024–2026. Источники:
- живой файл строк клиента `https://www.darkorbit.com/spacemap/templates/en/flashres.xml` (Last-Modified 18.11.2026) —
  точные тексты игры;
- darkorbitwiki `https://darkorbitwiki.com/galaxy-gates/low/` (правка 21.09.2024);
- ролики и ответы автора в комментариях Kentachi: `P5T1IVc2ja0` (27.03.2025, 100k ури/ч), `81GULfMt5g4` (05.06.2025,
  32k ури за 32 мин со слабой оснасткой), `ZgXP7DQ4FKo` (17.07.2025, меньше 10 мин), `mMOhajvRBBo` (23.10.2025),
  `38BrZ6ytoaM` (05.08.2026, 15 мин ≈ 130k ури/ч); EncryptSLTV `3BaolGsHNRI` (20.02.2024);
- форумы: board-de «Offensichtliches BOT-Using» (01.2026), «100 quest» (09.2025), board-en «LoW gate bug with IgniDrive
  weapon» (07.2026), board-tr «low kapısı» (02.2024), board-fr гайд JohnLocke (01.2026, только выдержки);
- история `LowGate.java` в the reference plugin (03–07.2026, PR #95, #124, #125, #128, #146, #148, #190);
- логи друга: the reference bot 08.2026 и 10.2026, the reference bot 24.10.2026.
Официальные синки и патчи 2024–2026 (board-de, board-en, Unity, Steam GE5) про LoW не пишут ничего: врата не менялись.

### Что знаем (подтверждено 2024–2026)

**Вход и запуск**
- Нужна группа от трёх. Лидер прыгает первым и открывает инстанс, остальным 5 минут, иначе отмена и выброс на x-1
  (вики 2024). Отсчёт в TR 2024 — с 294 секунд.
- Врата включаются, когда трое внутри одновременно: таймер вверху останавливается (Kentachi 2025–2026). Остальным
  оставаться не нужно: «They also don't need to stay in the gate».
- Перезарядки и лимита заходов нет: проходы идут подряд (Kentachi, логи друга, «клан ботов 24/7» на DE2 в 01.2026).
- Тексты клиента (дословно): «You must be part of a group to jump to this map.», «Your group is the wrong size (Min.:
  %MINSIZE%, Max.: %MAXSIZE%).», «No instance found - Creating instance for group leader ...», «Instance found - Beaming
  players to the instance ...», «Group leader must create an instance before you can jump to the map.», «Maximum number
  of instances reached - Please try again soon.», «You're missing %MISSINGMEMBERCOUNT% members for this Gate group. You
  have %WAITINGTIME% seconds until the mission is cancelled!», «You did not reach this Gate's required group size in
  time!», «Not enough players on the map - All players will be returned and the instance canceled.», «The LoW Gate has
  been brought online!».

**Внутри**
- 4 реле. Реле заряжается лазерами только когда на карте нет NPC; после заряда появляется следующее и волна; после 4-го —
  Century Falcon (вики 2024). Тексты: «You need to boot up the LoW Gate before the relay stations can be brought online!»,
  «The relay stations can't be brought online while pirates are on the map!», «Relay station activated», «Relay station
  deactivated» (заряд может сбиться), «Incoming pirates».
- Порядок реле — id 100000104, 102, 103, 101 («in specific spawn order», the reference plugin 2026).
- Волны стоят у синих кругов на карте и появляются, когда к ним подлетаешь, и при заряде реле. Волна справа от станции в
  центре включается, если подойти к станции справа; слева подлетать безопасно (Kentachi 2025).
- Зона ремонта в центре (штаб пиратов) включается после первого реле и усиливается с каждым следующим: «Pirate HQ
  activated», «Reactivating it triggered the HQ repair zone. Fly into the zone and repair your ships.»
- NPC (вики 2024): Vagrant 14 шт. 80k/80k, Marauder 17 шт. 200k/120k, Outcast 18 шт. 300k/160k, Corsair 10 шт.
  400k/240k, Hooligan 17 шт. 750k/600k, Ravager 17 шт. 900k/600k, Convict 16 шт. 1,2M/600k, Century Falcon 12M/9M,
  15 000 ури. Новых NPC с 2024 года нет.

**Босс и Vagrant**
- «Century Falcon sighted», «Century Falcon called reinforcements».
- Kentachi 2025: «Vagrants always spawn in waves of 3. Century Falcon will spawn all waves of Vagrants if less than one
  wave is alive. This means you need to keep at least 3 Vagrants alive. But it is best to keep exactly 3 alive». То же
  в гайде 01.2026: не убивать всех сразу, иначе придёт новая волна.
- Урон: Falcon около 20k, Vagrant около 6k каждый за залп; соло нужно держать 40–50k урона (Kentachi 2025–2026).
- Falcon отхиливается, когда с ним не воюют (Kentachi 2025). На ~10 % может уйти в угол и отхилиться, если тянуть
  (гайд 01.2026, только выдержка).
- Совет по кораблям (Kentachi): способность Venom или Cyborg, чтобы выйти из боя и подлечиться; формация Crab, танковать
  щитом; Moth, Drill при хороших модулях пробития; лазеры Odysseus лучше Asmodeus; около 30k патронов x4 и 30k Seprom
  за проход; пиявка и патроны сильнее x4 не окупаются; Orcus не советует.

**Награда и схема с альтами**
- Финальной награды нет, платят за убитых NPC (вики 2024). Награда идёт тем, кто стреляет: Kentachi отправляет двух
  альтов гибнуть в радиации, «so they don't steal any alien rewards». Уровень альтов не важен («level 5 or something»).
- После включения врат можно выгнать всех из группы, лидер доигрывает один (Kentachi 2025–2026).
- **В радиации гибнуть можно** — так делает Kentachi с альтами (подтверждено пользователем 2026-11-18).
- Время и доход: 10–13 мин от «online» до «completed» (логи друга 10.2026), 15 мин ≈ 130k ури/ч, 17 мин на GE2, меньше
  10 мин — только для показа, патронов не напасёшься.
- Конец: «You've completed the LoW Gate. Great job!», «Mission completed». Провал: «Mission failed - Get some better gear
  and try again!».

**Гибель и группа**
- Погиб, а группа ещё внутри — можно вернуться, пока ты в группе; погибли все — 5 минут на возврат, потом врата потеряны
  (вики 2024). Клиент добавляет условие: «Your ship was destroyed - If three or more group members are still on the map,
  you can jump back to it.»
- Вышел из группы до включения врат — домой: «You have been sent back to your home map because you left your group before
  the Gate was brought online!»
- Варп и камикадзе: «Warp not allowed on this map.», «Kamikaze Detonator may not be used in this map.» — общие строки,
  карты сервер решает сам; the reference bot 2026 в LoW камикадзе не использует.
- Значок стадии рейд-врат в окне группы — это стадия **Hades** («You and this player are at the same Hades Gate stage»),
  к LoW не относится.
- Банов за LoW в 2024–2026 не найдено. На DE2 жалуются на клан ботов в LoW 24/7 (01.2026), ответ админа — в поддержку.
  Зритель Kentachi (2026): за несколько аккаунтов с одного IP могут забанить.
- Баг 07.2026: оружие IgniDrive в LoW вызывает неподвижного NPC Santa Bot и разрывы связи.

### Что исправлено в модуле по сверке

- Стадия рейд-врат участника убрана из логики: «внутри» — только по карте 200.
- Возврат после гибели: только пока в группе кто-то ещё на карте 200 и не было «Mission failed», не дольше 3 минут.
- Читаются тексты: появление босса, подкрепления, провал, отмена инстанса (`WorldSnapshot.Low`).
- Босс запоминается: пропал из вида — корабль летит туда, где видел его, а не стоит и не добивает Vagrant
  (the reference plugin 13.04.2026 убрал своё правило про Vagrant из-за застревания, PR #128).
- **Помощники гибнут в радиации** (`helpersExit = radiation`, по умолчанию): ближайшая точка внутри зоны радиации от
  сервера, 400 вглубь; до края навигатором, последние 2 000 — прямым кликом (навигатор в радиацию не заходит). Зон
  радиации не видно — гибель у NPC без стрельбы (`npc`); `stay` — остаться и бить.

### Что не знаем (проверить записью снифером одного захода)

1. Есть ли для LoW отдельная очередь (`PlayerQueueRegistrationCommand`) или только тексты «Instance found».
2. Вызывает ли волну реле 1 (в 2024–2026 ни слова; старые TR-источники: «кроме первого»).
3. Можно ли выйти из игры внутри врат и что будет при входе.
4. Остаётся ли вышедший из игры в группе — от этого зависит режим «якорь». По строке клиента «three or more group
   members are still on the map» он, скорее всего, бесполезен: вернуться после гибели можно только при трёх на карте.
5. Где в LoW зоны радиации: приходят ли они как зоны сервера (`MapAddPOICommand`, тип 8) или радиация только за краем
   карты — от этого зависит, найдёт ли помощник радиацию; иначе он гибнет у NPC.
6. Как реле приходит в пакетах: актив типа 31 с id 100000101–104 и бьётся ли выбором по id актива.
7. Приходят ли тексты врат как `0|A|STD|…` или другим пакетом (`MessageLocalizedCommand` и т. п.).
8. Сколько точно ждать на сервере (`%WAITINGTIME%`, по TR 2024 — 294 с) и максимум группы (`%MAXSIZE%`, по старым
   источникам 8).
9. Скорость ремонта в штабе по реле (цифр нет нигде).
10. Делится ли награда, если помощник остаётся в группе, но не стреляет (по Kentachi и вики — платят стрелявшим).
11. Настройки dope bot «2nd hangar», «Ship warp slot», «Complete gate solo (optimizations)» — нигде в сети нет, ждём
    подсказки ⓘ со скриншота.

## 10. План живой проверки (решение пользователя 2026-11-18: проверить позже, LoW целиком и каждую функцию)

Схема: основная учётка — лидер, две новые учётки («альты», уровень не важен) — помощники. Все три на одном сервере и в
одной компании, у каждой свой прокси, один конфиг с модулем «LoW» (лидер — ник основной, участники — ники альтов,
режим «лидер проходит один», помощники «погибнуть в радиации»).

**Подготовка**
- [ ] Создать две учётки на сайте (вручную), та же компания, что у основной.
- [ ] Довести альтов до x-3 (проверить, пускает ли игра низкий уровень на x-3; если нет — какой уровень нужен).
- [ ] Добавить альтов в менеджер, прокси у каждого свой, `verify()` проходит.
- [ ] Основная учётка тянет босса одна: Venom/Cyborg или похожий, Crab, x4 ~30k, Seprom ~30k, ремонт-бот (Kentachi).

**Шаг 0. Запись снифером одного захода** (официальный клиент или бот в режиме наблюдения) — ответы на «Что не знаем» (п. 9):
- [ ] очередь в инстанс: приходит ли `PlayerQueueRegistrationCommand`, что приходит при «Instance found»;
- [ ] тексты врат: `0|A|STD|…` или другой пакет; все строки из п. 9 («brought online», «Relay station activated»,
      «Century Falcon sighted», «called reinforcements», «completed», «Mission failed», отмена инстанса);
- [ ] реле: актив типа 31, id 100000101–104, порядок появления, бьётся ли выбором по id актива и `AttackLaserRequest`,
      есть ли прогресс заряда в пакетах, «Relay station deactivated» — когда;
- [ ] вызывает ли волну реле 1; где волны у синих кругов;
- [ ] зоны радиации в LoW: приходят ли `MapAddPOICommand` типа 8, где граница;
- [ ] перенос на x-1 после босса (`ReloginCommand`?), что видно при гибели и возврате;
- [ ] `%WAITINGTIME%` и максимум группы (тексты при входе).

**Шаг 1. Сбор и вход**
- [ ] Лидер летит на x-3, встаёт у портала типа 34, не на нём.
- [ ] Приглашения: лидер приглашает альтов, альты принимают только своих; лидерство остаётся у основной.
- [ ] Лидер не прыгает, пока в группе меньше трёх или кто-то не у портала; через `gatherMinutes` прыгает, если трое есть.
- [ ] Лидер прыгает первым; альты прыгают, увидев его на карте 200; все трое внутри за 5 минут.
- [ ] Очередь: бот не жмёт прыжок повторно, пока стоит в очереди.
- [ ] Отмена инстанса (один альт не успел): лидер видит отмену и снова собирает группу.

**Шаг 2. Запуск и помощники**
- [ ] «brought online» читается; до него реле 1 не трогается (`waitForAll`).
- [ ] Через 10 с альты выходят из группы (режим «лидер один»), летят в радиацию (до края навигатором, потом прямой клик),
      гибнут; если радиации не видно — гибнут у NPC, не стреляя.
- [ ] Альты возрождаются на базе и выходят из игры («отдых»), лидер продолжает один — врата не отменяются.
- [ ] Альты не получают награду за NPC (журнал альтов).

**Шаг 3. Проход лидера**
- [ ] Волны: цели по приоритету и расстоянию, цель держится; убегающие догоняются не дальше `chaseMax`.
- [ ] Реле: только без NPC, по порядку 4, 2, 3, 1, радиус 400; статус «заряжаю реле N», счёт «реле N/4».
- [ ] `waitAtRelay` (если включено): ждёт участников у реле N, не дольше 90 с.
- [ ] Ремонт: круг у цели на 2 000; зона ремонта в центре после реле.
- [ ] Ящики между волнами в `boxRadius`.
- [ ] Босс: Century Falcon без кружения, HP Link питомца, способность, EMP/ISH по порогам (если включены).
- [ ] **3 Vagrant:** четвёртый и далее добиваются, последние три не трогаются; новая стая не приходит (счётчик
      «подкреплений» в статусе не растёт после этого).
- [ ] Босс ушёл из вида — корабль летит туда, где его видел, а не стоит и не добивает Vagrant.
- [ ] Мины (если включены): ставятся, когда рядом ≥ `minNpcs` NPC.
- [ ] Время прохода и уридий за проход в журнале («LoW: врата пройдены за N мин, +U уридия»), сравнить с 10–15 мин.

**Шаг 4. Конец и следующий круг**
- [ ] «completed» читается, лидера переносит на x-1, доска DONE → GATHER.
- [ ] Лидер летит на x-3 (своим ходом или CPU), альты сами входят в игру и летят к порталу.
- [ ] Несколько кругов подряд без вмешательства; кнопка «стоп» останавливает всех по-хорошему.

**Шаг 5. Ошибки и крайние случаи**
- [ ] Гибель лидера внутри: возврат только если кто-то ещё на карте; иначе через 3 мин новый сбор.
- [ ] «Mission failed» — врата провалены, новый сбор.
- [ ] Альт не вошёл в игру (прокси, капча) — лидер ждёт, пишет в журнал, не прыгает с двумя.
- [ ] Обрыв связи у лидера во вратах.
- [ ] Режимы «якорь» и «все вместе» — проверить отдельно; «якорь», скорее всего, бесполезен (клиент: возврат при трёх на карте).
- [ ] `helpersExit = stay` и `npc`.

**Риски:** несколько своих учёток в одной группе с одного места — мультиаккаунт и «соло», по правилам игры наказуемо
(TR 2020); банов за LoW в 2024–2026 не найдено. Прокси у каждой учётки обязательно.

## 11. Упрощение: помощники как «ключи» лидера (решение пользователя 2026-11-18; сделано 2026-11-18, без живой проверки)

Сейчас всем трём аккаунтам ставится один конфиг, ники вписываются руками, каждый аккаунт запускается сам. Это
заменяется так: пользователь запускает только лидера, а помощников лидер поднимает сам.

**Как это видит пользователь**
- В конфиге LoW лидера — «Аккаунты для входа»: галочки по списку своих аккаунтов (только тот же сервер, что у
  лидера). Хранятся аккаунты (`name@server`), а не ники: ник бот узнаёт сам после входа.
- То же самое удобно ставится в окне «Группа LoW» менеджера аккаунтов: лидер и его помощники; окно пишет в конфиг лидера.
- Помощником может быть любой свой аккаунт: заведённый специально или другой основной.

**Правила**
- **Запущенный аккаунт не берётся.** Если помощник уже работает (запущен руками или по расписанию), лидер его не
  берёт и пишет «<аккаунт> уже в работе». Нерабочий аккаунт лидер берёт сам. Пока помощник занят у лидера, отдельно он
  не запускается (кнопка неактивна, статус «занят: LoW для <лидер>»), и его расписание не срабатывает.
- **Остановка лидера = остановка помощников**, так же, как если бы их остановили руками (по-хорошему, с возрождением
  по конфигу).
- **У помощника свой конфиг.** От лидера берётся только роль во вратах (прилететь на x-3, войти за лидером, уйти после
  запуска). Ремонт, покупка, питомец, возрождение, безопасность — из конфига помощника.
- **Прокси помощника** — только его собственный (как сейчас: без доступного прокси входа нет, напрямую никогда). Не
  вошёл (прокси, капча) — лидер узнаёт об этом, пишет в журнал и не прыгает с неполной группой.
- **Вход по сохранённому dosid** (уже есть в `AccountLogin`): пароль — только когда dosid не подошёл. На живой
  проверке посчитать, сколько раз за день понадобился пароль.
- **Два лидера** можно: у каждого своя доска (`LowBoard` по имени лидера) и свои помощники. Один аккаунт помогает
  только одному лидеру; лидер другого лидера взять не может (он запущен). Общих помощников с очередью пока нет.

**Между заходами** (выбор на каждого помощника)
- **По умолчанию — ждать на базе** (в игре): меньше всего входов, надёжнее для первой живой проверки.
- **Лучше потом — выйти из игры и войти, когда лидер позовёт** (уже есть как `BotModule.Rest`): помощник не висит
  в игре без дела. Включать после того, как LoW пройдёт без ошибок, и после подсчёта входов паролем.
- **Свой конфиг** между заходами (качаться и бросать фарм по зову лидера) — возможное продолжение, не в первой версии.

**Как сделано (2026-11-18)**
- Конфиг лидера: `modules.low.helpers` — аккаунты; `between` = `base` (по умолчанию) | `logout`. Старые `leader`/`members`
  (каждый аккаунт со своим конфигом) работают по-прежнему, если `helpers` пуст; во вкладке «LoW» их больше нет.
- Программа дописывает в настройки LoW, кто запустил конфиг (`account`); помощнику — `role = helper` и `crew` (аккаунт
  лидера) поверх его собственного конфига, модуль становится LoW (`LowModule.override`, применяется в `ConfigWatch`).
  У помощника нет расписания и «работа/перерыв»: он работает, пока работает лидер.
- `LowBoard` по аккаунту лидера: лидер пишет свой ник и настройки LoW, помощник — свой ник; лидер приглашает по этим никам,
  помощник принимает приглашение лидера. `LowBoard.Crew` — это `AccountRunner`: `take` запускает свободный аккаунт
  (в фоне, не в такте лидера), `holds` — работает ли он сейчас на лидера. Занятый — «уже в работе», лидер спрашивает
  снова раз в 5 минут. Остановленный руками не берётся до нового запуска лидера.
- Менеджер: строка помощника «LoW для «лидер»: …», кнопка «Запустить» на нём отвечает «Занят», вкладка помощника
  открывается сама. Кнопка «Группа LoW…» пишет помощников в конфиг лидера (конфиг из «Default» — только копия; модуль
  ставится LoW).
- Лидер ждёт у портала всех взятых помощников (`gatherMinutes`), прыгает при группе от `minGroup`.
- Тесты: `LowModuleTest` (лидер берёт свободных и говорит про занятых, помощник играет настройками лидера и принимает его,
  ожидание на базе, `override`).
- Не сделано: помощники только из окна аккаунтов (не в `orbit bot` с несколькими `--account`); смена конфига лидера на
  другой модуль на ходу помощников не останавливает (остановятся вместе с лидером).

**Живая проверка дополнительно**
- [ ] Лидер запущен один — помощники входят сами, вкладки появляются, в строках «LoW для …».
- [ ] Помощник уже запущен руками — в журнале лидера «уже в работе», его не трогают.
- [ ] Остановка лидера — помощники выходят у портала, как при ручной остановке.
- [ ] Помощник ждёт на базе между заходами и сам летит на x-3, когда лидер собирает группу.
- [ ] Помощник со своим прокси входит только через него; без прокси — не входит, лидер ждёт.

## 12. Вход прыжковым CPU (2026-12-01, без живой проверки)

С согласия пользователя, по образцу the reference bot друга (4.3.1): настройка `modules.low.entry`, в окне конфига «Вход во врата».
- `portal` (по умолчанию, как было): лидер собирает группу у портала на x-3 и прыгает в портал, помощники — за ним.
- `cpu`: на x-3 никто не летит (`workingMap` 0). Лидер собирает группу там, где стоит: готово, когда все из списка в группе,
  на карте они могут быть любой. Затем он прыгает CPU (`CpuJumper`, как перелёты: `JCPU|GET` → `JCPU|S|200` → `JCPU|J`)
  прямо на карту 200. Помощники в группе ждут у ближайшего портала или на своей станции (CPU работает только там) и
  прыгают CPU, когда лидер вошёл. Возврат после гибели — тоже прыжком CPU.
- Платит сервер купоном, без купонов — уридием в пределах `jumpUridiumPerDay` (по умолчанию 0 — только купоны; общий
  дневной счёт с перелётами, `jump-uridium.json`).
- Нет CPU на корабле — сразу портал. Нет LoW в таблице цен, нет купонов и уридия в лимите, сервер не подтвердил или
  отменил прыжок — 10 мин (под огнём — 30 с) летаем к порталу на x-3, потом снова CPU.
- **Не проверено вживую:** даёт ли сервер прыжок на 200 в таблице цен (в записи ru1 2026-11-11 её нет — там цены
  только на обычные карты), переносит ли прыжок в инстанс группы, есть ли очередь, как при входе порталом.

## 13. Способность корабля и пиявка по списку NPC (2026-12-01, без живой проверки)

С согласия пользователя, точно как флаги the reference bot друга в таблице NPC (4.3.1): в окне конфига «Способность корабля
(Orcus и др.) на» и «Энергетическая пиявка на» — галочки по NPC врат (Vagrant … Century Falcon), настройки
`modules.low.abilityNpcs` и `leechNpcs` (имена NPC). По умолчанию как у него: способность — Convict и Century Falcon, пиявка
(`tech_energy-leech`) — Century Falcon. Модуль ставит этим NPC флаги `USE_ABILITY` / `USE_LEECH`; `Attacker` жмёт их, когда
предмет готов и цель под огнём в радиусе. Старый конфиг без списков: способность — Convict и Falcon (Falcon — если
`lifeSaver.ability` не выключен), пиявка — Falcon; `lifeSaver.ability` пишется как «Falcon в списке способности».
В общий список боевых способностей `Attacker.FIGHT_ABILITIES` добавлена Ассимиляция Orcus (`ability_orcus_assimilate`,
корабль друга): её там не было, флаг «способность» на Orcus ничего не жал. Затрагивает любой модуль с флагом способности,
но только на Orcus.

**Крафт пиявки** (с согласия пользователя, как `CRAFT.craftLeechCredits` у друга): `modules.low.craftLeech {on, pay, below,
amount}`, в окне — «Крафтить пиявку … когда меньше … по …». По умолчанию как у него: включён, за кредиты
(`recipe_blueprint-tech-energyleech`: 1 000 000 кредитов, 500 сепрома, 5 лог-дисков), когда пиявок меньше 5, по одной;
`pay: uridium` — рецепт за 6 500 уридия. Правило добавляет `CraftWatch`, пока у аккаунта модуль LoW (как EMAA-20 Мимесиса);
нет ресурсов — в журнале «не хватает …», крафт ждёт.

## 14. Цель при живом Century Falcon (2026-12-01, без живой проверки)

Выбор пользователя, по умолчанию прежний: `modules.low.falconTarget`, в окне «Цель при живом Century Falcon».
- `nearest` (по умолчанию) — правило the reference plugin: ближайшая цель (текущая на 100 ближе, Falcon на 400 ближе), свита
  отстреливается, пока её больше `leaveVagrants` (3), босс — между ними.
- `boss` — приоритеты the reference bot друга (4.3.1): Century Falcon первым всегда, когда виден; остальные по расстоянию
  (текущая на 100 ближе); Vagrant последними. Порог `leaveVagrants` действует и здесь. Босс быстрее падает и не успевает
  отхилиться, зато по кораблю дольше бьёт стая.

## 15. Ракетный прицел (Precision Targeter) (2026-12-01, без живой проверки)

С согласия пользователя, как у the reference bot друга. `tech_precision-targeter` — по тексту игры «повышает меткость обычных ракет
до 100 % на определённое время» (обычные ракеты: PLT-2021, PLT-2026 и т. п.; у друга PLT-2021 с ECO-10). У друга
`usePrecisionTargeter` включён: в логе 24.08 прицел жмётся ровно раз в ~20 мин, когда готов, вне зависимости от цели
(первый раз ещё на 2-1), 18 раз — пока не кончился запас; крафт прицела (`craftPrecision`) у него выключен.
У нас: `modules.low.precisionTargeter` (по умолчанию да) — жмётся, когда готов, пока бьём NPC (не реле);
`craftPrecision {on, pay, below, amount}` — по умолчанию выключен; за кредиты 20 000 (`recipe_blueprint-tech-precisiontargeter`)
или за 250 уридия, когда меньше 5, по одному. Правила крафта LoW (пиявка и прицел) — `LowModule.craftRules`, их добавляет
`CraftWatch`.
