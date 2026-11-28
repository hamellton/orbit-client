# Врата галактики (GG): как устроены, как их проходят the reference bot и the reference bot, как делаем мы

Задача пользователя (2026-11-14): модуль врат по примеру the reference bot и the reference bot на test machine; сначала проверяем ABG (α, β, γ),
Зету, Каппу и Trinity Trials, потом остальное; тест — только локально на gb2.

Источники: клиент (`reference/decompiled/2026-11-04`, `GalaxyGateBuilderModel.as`, окно `trinityTrials`), протокол
(`reference/protocol/packets-2026-11-04.json`), запись gb2 `recordings/session-20261114-183923-2.dorec` (окно постройки:
спины, части, «подготовить прыжок»), the reference bot (`StarManager`, `GalaxyBuilderProxy`), плагины the reference bot на test machine (the reference plugin
`SimpleGalaxyGate` — читаемый; CarnagePluginPlus `GalaxyModule`, `TrinityModule`; the reference plugin), профили the reference bot
(`ABG.json`, `TT.json`), the reference bot (`GALAXY_GATES`, `TRINITY`, логи заходов G1/GE3/killship). Кода не копируем, только факты.

## 1. Как устроены врата в игре

### Постройка (окно `ggBuilder`, всё по игровому сокету)

| врата | номер (`gateId`) | частей | волн | карта | портал на x-1 (`designId`) |
|---|---|---|---|---|---|
| α Alpha | 1 | 34 | 40 | 51 GG α | 2 |
| β Beta | 2 | 48 | 40 | 52 GG β | 3 |
| γ Gamma | 3 | 82 | 40 | 53 GG γ | 4 |
| δ Delta | 4 | 128 | 29 | 55 | 5 |
| ε Epsilon | 5 | 99 | 30 | 70 | 53 |
| ζ Zeta | 6 | 111 | 40 (§12) | 71 → 72 → 73 (ζ1, ζ2, ζ3) | 54 (не в центре карты) |
| κ Kappa | 7 | 120 | 29 | 74 | 70 |
| λ Lambda | 8 | 45 | 21 | 75 | 71 |
| Kronos | 12 | 21 | 50 | 76 | 72 |
| Hades | 13 | 45 | 12 | 203 | 74 |
| Kuiper (ς) | 19 | 100 | 54 | 300–304 | 82 |
| Trinity Trials | — (своё окно) | — | ~20 | Hellfire I–V 499–503, Genome I–V 504–508 (Fiesta 494–498) | 304 |

Номера, части и волны — из клиента; карты — `maps.json`; типы порталов — `StarManager` the reference bot (тип портала the reference bot =
наш `JumpgateCreateCommand.designId`: на 3-1 в записях видны 54, 55, 300, 304, 307 — ζ, события и Trinity). Портал врат
появляется на домашних x-1 (1-1, 2-1, 3-1), когда врата поставлены. Портал «эскорта» тоже 54, но ровно в центре
(10 500 / 6 500) — вход в ζ — тот 54, что не в центре.

Пакеты (клиент сначала открывает окно: `UIWindowUpdateRequest{itemId="ggBuilder", maximized=true}`):
- `GalaxyGateBuilderInfoRequest` → `GalaxyGateBuilderInfoCommand`: `money` (уридий), `samples` (свободная энергия для
  спинов), `energy_cost`, `spinAmounts` (1/5/10/100), `spinamount_selected`, `gates[]` — у каждых врат `id`, `mode`
  ("alpha"…), `state` (0 идут, 1 пройдены), `currPart`, `currWave`, `livesLeft` и `lifePrice` (−1 — не поставлены),
  `multiplier`. Мы шлём запрос в `StartupSequence`, ответ приходит (gb2 14.11: уридий 297 546, энергии 9 546, α 5 частей).
- `GalaxyGateBuilderGetGatePartsRequest{gateId}` → `…GetGatePartsCommand{gatePartIds}` — какие части собраны (gb2: α 5/34,
  β 45/48, γ 6/82, δ 0).
- Спин: `GalaxyGateBuilderSaveSpinAmountRequest{spinAmount}` (выбор 1/5/10/100), затем
  `GalaxyGateBuilderMultiEnergyRequest{gateId, spinAmount, useMultiplier}` → `…MultiEnergyCommand{errorCode (0, 1 — нет
  денег), money, samples, multiplier, items[], gatePartIds}`. gb2: каждый спин списал 1 энергию (`samples` 9546 → 9545…),
  уридий не тронут; выпадают батареи, ракеты, мины, руда, части, множитель (`items[].type`). Клиент спинит раз в 0,3–0,8 с.
- Поставить врата («подготовить прыжок»): `GalaxyGateBuilderSetupGateRequest{gateId}` →
  `…SetupGateCommand{id, livesLeft, lifePrice, errorCode}` (gb2 14.11: Kuiper, 5 жизней, жизнь 5 000). После этого на x-1
  появляется портал.
- Купить жизнь: `GalaxyGateBuilderBuyLifeRequest{gateId}` → `…BuyLifeCommand{livesLeft, lifePrice, money, errorCode}`.

### Во вратах

Сервер шлёт: `GalaxyGateBuilderGateWaveUpdateCommand{gateId, currWave}`, `…GateLifeLostCommand{gateId, livesLeft}`,
`…GateCompleteCommand{gateId, currPart}`. В игре видно (the reference bot ingameLogs): отсчёт `-=- 15 -=-` … `-=- 0 -=-`,
`5 lives left`, `Wave 1` … и `Gate completed.` с наградой. Как это выглядит в пакетах (текстовые строки?) — **не записано**.

- ABG: 40 волн = 10 этапов по 4 волны; после каждого этапа появляется портал, который ведёт на **ту же карту**
  (`jump iniate 53 53`), там снова отсчёт 15 с. Одна волна ~11 с; γ целиком ~16 мин.
- ζ: три карты, портал 54 внутри ведёт ζ1 → ζ2 → ζ3.
- Смерть во вратах: −1 жизнь, возрождение только на базе (the reference bot: варианты [1]); вход снова через портал на x-1, волны
  продолжаются (`Wave 33` после смерти). Прогресс хранит сервер — после перезахода врата продолжаются с той же волны.
- Конец: `Gate completed.` + награда (γ: 60 000 UCB-100, 600 ксеномита, 10 лог-файлов, 12 Schism, 3 000 люминия,
  60 000 уридия). the reference bot сразу перезаходит в игру («kapı bitti yeniden giriş yapılıyor») — попадает на x-1 и идёт
  в следующие врата; the reference bot уходит порталом типа 1 (выход домой).
- Trinity: вход без портала: окно `trinitytrials_difficultyselect` (`TrinityTrialsGateWindowCommand{attributeType,
  openAttributes[] (param0 — карта, param1 "1" — бесплатно), openDifficulty, lootId, curLootAmount, isFree}`), вход —
  `TrinityTrialsGateEnterRequest{attributeType, difficulty}`. the reference bot: «kapı bilgisi alınıyor» (раз в 5 с) → «Giriyor attr 1
  difficulty 4» → через 1 с прыжок на 502 Hellfire IV. attr 1 = Hellfire, 2 = Genome; сложность N = номер карты I–V.
  20 волн за 5–6 мин, жизней нет, в конце `Gate completed.`, назад на x-1, сразу снова.

## 2. Как это делает the reference bot (`GALAXY_GATES`, `TRINITY`)

- Модуль «Galaxy Gates»; врата `gateInfo.<имя> {gateId, jump, priority, livesLeft, exit}` (G1 Gate: α 3, β 2, γ 1, все
  jump). В логах порядок смешанный — входит в те, что поставлены, приоритет при равенстве. `minLivesToJump` 1–2.
- Постройка: `spin` да, `spinAmount` 1, `spinMultiplier` 2, `spinDelay` 150–500 мс, `maxSpinCost` 55–100,
  `keepMinUriSpin` 1 000 000, `buyLife` нет (`maxLifeToBuy` 2). Спинит **и во время врат** (в игре «You received −140
  uridium» ~раз в секунду).
- Бой: NPC из `KILL.npcList` с именами вида `-=[ Streuner ]=- α1` (символ врат + номер волны): радиус 450–610,
  патроны (MCB-50, LCB-10), формации, опции «Aggressive Follow», «Use RSB» и т. п.; `dragShipToCenter`,
  `dontLetNpcToCorner` + `cornerAmmo`, `lockDiff`, `afRadius`; в конце врат — `endGateConfig` 2 + `endGateFormation`
  Veteran; `collectResources`, `collectBoxRadius` 400–2 500; камикадзе питомца (`minNpcsToUseKamikaze` 8);
  `suicideIfGateBugged`.
- Цикл: вход с 2-1 через ~15 с после входа в игру → волны → «Gate completed» → перезаход → следующие врата; смерть →
  база → снова во врата.
- Trinity: `TRINITY {jumpingMap X-1|X-8, attributeType Hellfire|Genome, difficulty Easy|Expert|Nightmare,
  useSecondConfig/secondConfig}`; переключение конфигов по расписанию.

## 3. Как это делает the reference bot (плагины)

the reference plugin `SimpleGalaxyGate` (логика читается), по тикам:
1. Во вратах (карта не `x-y` и не `xBL`): есть NPC из списка → бой; нет — ящики; нет ящиков, но есть портал (кроме типов
   1 и 302) — прыжок в него (ζ1→2→3, Kuiper); иначе ждать в центре (10 000 / 6 000). Застрял (`stuckInGateTimerMinutes` 1)
   — перезаход, в центр.
2. Вышел из врат (был «внутри») — врата засчитаны, можно сменить профиль.
3. Не во вратах: на x-1 ищет видимый портал врат (ABG — γ, β, α по порядку) и летит в него.
4. Постройка (`GateBuilder`): энергия есть, или (`useExtraEnergyOnly` нет) цена спина ≤ `maxSpinCost` и уридий ≥
  `minUriBalance`; спины 5/10/100 по прогрессу; множитель при ≥ `useMultiAt`; все части собраны и врат нет на карте →
  поставить; поставил, а портала нет — перезаход.
5. NPC: подстрока имени → радиус; флаги KAMIKAZE, STICK_TO_TARGET, FINISH_OFF (у ζ — ящики, когда Devourer ниже 25 %).
the reference bot `ABG.json`: α приоритет 3, β 2, γ −1; ремонт 0,3–0,8; конфиг 1 + Moth, конец врат — конфиг 2 + Veteran;
`MAX_DEATHS` 10, возрождение на базе, ожидание 90 с; TT — `difficulty MAX`, `npcRadius` 580, держать цель до смерти.

## 4. NPC по вратам (радиусы из профилей, бить всех)

- ABG (номера волн): Streuner 1–4 (450), Lordakia 5–8 (500), Mordon 9–12 (550), Saimon 13–16 (580), Devolarium 17–20 (560),
  Kristallin 21–24 (605), Sibelon 25–28 (570), Sibelonit 29–32 (605), Kristallon 33–36 (610), Protegit 37–40 (630).
  Камикадзе питомца — на Kristallin, Saimon, Sibelonit.
  Патроны в ABG (Default «Galaxy Gates ABG», с 2026-11-21, выбор пользователя): MCB-25 у Streuner, Lordakia, Mordon, Saimon
  во всех трёх вратах и у Devolarium в α и β. Остальные, Devolarium в γ тоже, бьются общим патроном конфига
  (`loot.ammo`); раньше у всех был MCB-50.
- ζ: Infernal 550, Scorcher 590, Melter 590, Devourer 590 (приоритет), Streuner/StreuneR/Boss/Uber 550–590, Lordakia,
  Saimon, Sibelonit, Kristallin (Boss/Uber) 550–590.
- κ: Streuner, Vagrant, Infernal, Marauder, Scorcher, Boss Mordon, Outcast, Devolarium, Icy, Boss Sibelonit, Corsair,
  Hooligan, Kristallin, Melter, Interceptor, Barracuda, Annihilator, Boss Lordakium, Boss Sibelon, Protegit, Kucurbium,
  UberSaimon, Convict, Boss Kristallin, demaNeR, BossKucurbium, Century Falcon — радиус 560 (никто не настраивал).
- Trinity (`⦓1…⦓24`): обычные пришельцы + Magma/Spore/Veil Stalker (580, RSB), Pyrospire/Vinespire (620), Chronospire,
  P.E.T. Stalker — 560–620.

## 5. Как делаем мы

Модуль `GALAXY_GATE` (`orbit.bot.mod.GateModule`) + справочник врат (`GateCatalog`: номер, карты, тип портала, части,
волны, NPC с радиусами по умолчанию). `World` уже читает пакеты постройки и врат (`WorldSnapshot.Gates`) и убирает
исчезнувшие порталы (`JumpGateRemoveCommand`).

Настройки (`modules.gate`):
- `gates` — список по порядку: `{gate: "alpha"|"beta"|"gamma"|"zeta"|"kappa"|"trinity"…, on, minLives}`;
- постройка (the reference bot the reference plugin `GateBuilder` + the reference bot): `build`; `extraEnergyOnly` (да) — только бесплатная энергия;
  иначе за уридий, если цена спина (`energy_cost`) ≤ `maxSpinCost` (100) и уридия ≥ `minUridium` (1 000 000; the reference bot
  `minUriBalance`, the reference bot `keepMinUriSpin`); сколько за раз — `spinAmount` 1/5/10/100 (the reference bot) или по прогрессу
  `spins100`/`spins10`/`spins5` — доля собранных частей (для ABG — меньшая из трёх), ниже которой по 100/10/5 спинов с
  паузой 500/250/200 мс (the reference bot); `spinDelay` (500 мс); множитель — `useMultiAt` N: включать, когда у врат xN и больше
  (в окне множитель = серверный + 1; the reference bot `spinMultiplier`); `place` — ставить собранные;
- жизни (решение пользователя 2026-11-14: осталось 2 — докупать за уридий по одной): `buyLives`, `keepLives` (3) —
  пока у поставленных врат жизней меньше, покупать по одной, если после покупки уридия ≥ `lifeMinUridium` (0);
  `maxLivesToBuy` на врата (0 — без лимита); и вне врат, и внутри (после потерянной жизни);
- бой: NPC из таблицы конфига, а кого там нет — из справочника (радиус, бить); `boxRadius`; `toCenter` (ждать в центре);
  `endGateConfig`/`endGateFormation` на последних волнах;
- Trinity: `trinityAttribute` (Hellfire/Genome), `trinityDifficulty` 1–5.

Цикл модуля:
1. **Подготовка**: окно постройки (как клиент), информация о вратах; выбрать первые по списку, у которых есть жизни
   (поставлены) и жизней ≥ `minLives`. Не поставлены, а части собраны — поставить (засчитывается только ответ на эту
   просьбу в течение 10 с, иначе просим снова: ответ на прошлую постановку тех же врат остаётся в мире, и с ним 21.11 gb2 и
   ru5 часами стояли на базе с собранными β и α). Частей не хватает и `build` — спины
   (с паузой 0,3–0,8 с, пока есть энергия или уридий выше `keepUridium`); нечего делать — следующие врата или ждать.
2. **Перелёт**: на свою x-1; там портал с `designId` врат (ζ — не в центре); подлететь и прыгнуть.
3. **Во вратах**: бить NPC (обычный `Attacker`, цели — как в Kill), между волнами — ящики в `boxRadius`, иначе к центру.
   Портал внутри (этап ABG, ζ1→2→3) — когда NPC и ящиков нет, прыгнуть.
4. **Конец** (`GateCompleteCommand` этих врат): собрать ящики, перезайти (как the reference bot) — на x-1, следующие врата.
5. **Смерть**: возрождение по конфигу (на базе), жизни есть — снова во врата; жизней нет — врата кончились.
6. **Trinity**: на x-1 запросить окно (`TrinityTrialsUIRequest`), по ответу — `TrinityTrialsGateEnterRequest(атрибут,
   сложность)`; внутри — как во вратах; в конце — назад на x-1 и снова.

## 6. Что не известно — смотрим первым тестом (снифер, официальный клиент, gb2)

1. Вход в поставленные врата: `designId` портала на x-1 (ждём α 2, β 3, γ 4, ζ 54, κ 70, Trinity 304).
2. Пакеты внутри: отсчёт, волны, «lives left», портал этапа, «Gate completed» — в каком виде (пакеты или текст).
3. Выход: портал типа 1 или перезаход; что шлёт клиент.
4. Trinity: значения `attributeType` и `openAttributes`, ответ на вход.

## 7. Тест на gb2 (локально)

Сначала одна запись снифером с официальным клиентом: поставить α (у gb2 5/34 частей — сначала спины; β 45/48 почти
собраны), войти, пройти 1–2 этапа, выйти. По записи сверить пп. 6.1–6.3 и доделать модуль. Потом бот: α → β → γ, затем
ζ и κ (нужны части), затем Trinity (нужен пропуск/ключ — `curLootAmount`).

## 8. ABG как у друга на test machine (2026-11-15)

Живой the reference bot «killship» (`configs/Galaxy - Gate.json`, сохранён во время прохода γ) и the reference bot `ABG.json` (модуль
CarnagePluginPlus) камикадзе питомца **не используют**: the reference bot `useKamikaze: false`, у NPC нет «Use Kamikaze»;
CarnagePluginPlus кода камикадзе не имеет, питомец GUARD.

Наш `ABG` сделан по the reference bot один в один (кроме правил пользователя: жизни держать ≥ 3 за уридий, спины только за
бесплатную энергию; боевая — конфигурация 1, и в конце врат тоже):
- бой — конфиг. 1 Moth (the reference bot `attackFormation 9`), полёт — конфиг. 1 Wheel (18), бегство и ремонт — конфиг. 2
  Veteran (16) (номера формаций the reference bot = номера игры: Ring 14, Drill 15, Veteran 16, Wheel 18 — по порядку игры);
- NPC α/β/γ — его список: радиусы 450–560, MCB-50 (запасные MCB-25, LCB-10), Wheel на Streuner/Lordakia/Saimon, Drill на
  α-Kristallin, RSB только на Kristallin/Sibelonit/Kristallon/Protegit (флаг `USE_RSB`), HP Link на β/γ Kristallon,
  Rabbit не бить; плюс наш «держать цель до смерти»;
- питомец GUARD, HP Link при HP корабля < 75 % (`hpLinkBelow`); ремонт 35 → 84 %; возрождение на базе 5/5 с; смертей
  50, от одного игрока 10; ракеты PLT-2021 и пусковая ECO-10; SAB нет; бустеры DMG-B01/B02, EP-B01/B02, HON-B01/B02,
  DMG-H01; ящики во вратах 2 500; входить от 2 жизней; спины по 1, пауза 150 мс, множитель с x2, цена ≤ 75; конец врат —
  конфиг. 1 Veteran.
Не перенесено: «Aggressive Follow» (у нас он догоняет в конфигурации бегства), `dontLetNpcToCorner`/`cornerAmmo`,
`dragShipToCenter`, `suicideIfGateBugged`, Nova, precision targeter, энергетическая пиявка.

## 9. Камикадзе как в the reference bot (the reference plugin `KamikazeHandler`)

По байткоду the reference plugin (`GateKamikaze`, настройка `kamikaze {enabled, minNpcs, level, mode, hpMin, shieldMin, hpAbort,
shieldAbort}` модуля врат; флаг `KAMIKAZE` на Saimon, Kristallin, Sibelonit):
1. В счёт — NPC с флагом, которые стреляли по нам за последнюю секунду и стоят ближе 3 000 к точке K = (10 000, 6 000) −
   (1 500, 1 000) (или волна только началась — «primed»). Меньше `minNpcs` (5) — обычный бой. Догадки «волна с флагом» нет.
2. Корабль в режиме камикадзе (`mode`: run — беговая конфигурация), по NPC не стреляет, питомец «Пассивный», корабль кружит
   вокруг K на 1 500 шагом the reference bot.
3. Готовность: нет перезарядки, режим есть в игре, питомец выпущен; HP питомца < 19 % — иначе (без группы) корабль выбирает
   своего питомца и пускает в него ракеты раз в секунду; HP корабля ≥ `hpMin` (0,25), щит ≥ `shieldMin` (0,95).
   Только тогда ближний NPC берётся в лок.
4. Все попарно ближе 300 (в начале волны — 5 с подряд) — корабль стоит, питомец «Камикадзе». HP ≤ `hpAbort` (0,10) или щит
   ≤ `shieldAbort` (0,40) — бросить с перезарядкой; питомец взорвался — перезарядка 30/60/120 с; 10 с без взрыва — снова.
Режим питомца по умолчанию «Камикадзе» (как в the reference bot) не перенят — по словам пользователя, это баг the reference bot.

## 10. Поведение корабля во вратах как в the reference plugin (`CustomLootModule`, `GateHandler`)

- Цель (`GateModule.pick`): лучшая по приоритету, расстоянию, HP; текущая остаётся, пока по ней стреляем и она не дальше
  лучшей на 100 (`targetSwitchOffset`); далёкая почти мёртвая (> 4 000 от центра, ≤ 25 %) бросается, если ближе к центру
  в той же четверти есть здоровая (`skipFarTarget`).
- Движение (`Attacker.gateStyle`): всегда круг the reference bot (без отхода, стояния, уводов), с оценкой сторон по радиусам других
  NPC (`MAX_CIRCLE_ITERATIONS` = «умное кружение»); `approachToCenter`: корабль и цель дальше 4 000 от центра (до < 3 200)
  — направление круга закреплено. Режим: дальше 2 000 от цели — roam, иначе боевой.
- Ремонт во вратах (`GateModule.repairTick` через `Safety.gateRepair`): круг вокруг цели на 2 000 в режиме ремонта, огонь
  продолжается; камикадзе — первым. Без NPC — стоим.
- Между волнами: ящики, портал этапа, иначе точка (9 500, 5 500), стоп в 250, беговая конфигурация. Минуту стоим без
  волны — перевход; ещё минуту — к (10 000, 0) (`handleStuckInGate`).
- Центр врат — (10 000, 6 000) из `GateHandler`, не середина карты (GG β 21 000 × 13 160).

## 11. Доведено вживую на gb2, ABG (2026-11-15)

- **Цель в захвате держится:** захват во вратах медленнее, бот менял цель каждые пару секунд — только что захваченная
  остаётся (небольшая отсрочка), и цель в досягаемости лазеров не меняется на чуть более близкую.
- **NPC у края и за краем карты** (Sibelonit в углу): круг ищется мелкими шагами the reference bot, корабль встаёт в ближайшую
  к цели точку карты и стреляет оттуда; у края дистанция держится со стороны открытой части, к центру карты.
  Обход радиации, который мы добавили сами, убран: у the reference bot его нет.
- **Радиусы — из конфига, без подбора** (подбор радиуса убран везде 2026-11-20, `docs/PLAN.md`).
- **Патроны:** «нет патронов X» решается только когда панель уже показывает лазеры (сразу после входа её ещё нет).
- **Постройка — на базе:** спины и прыжок к вратам — от базы, как the reference plugin идёт сначала к рафинерии; рафинерия —
  один раз после врат. Отказ спина — сразу заново спросить окно постройки, а не пропускать врата на 5 мин.
- **Спины:** для врат, ближе всех к сборке, а не для первых в списке.
- **Остановка во вратах:** этап доигрывается, пока не покажется домашний портал, выход — на x-1. Настройка
  `holdBeforePortal` — ждать перед порталом этапа (безопасный момент для перезапуска).
- **Последний этап** — по этапу, который шлёт сервер, и номерам волн NPC.
- Камикадзе: питомец показывал старые 5 % HP (Kristallin) и взрывался зря — HP питомца забывается при его уничтожении
  и ремонте.
- Камикадзе (2026-11-21, α): после прыжка в следующую часть врат бот считал питомца убранным, хотя тот оставался
  снаружи. Выпуск не давал ответа, камикадзе ждал питомца без конца, а бот только летал и собирал. Теперь «выпущен»
  снимается только при новом подключении и при возрождении (`docs/BLACKLIGHT.md`, «Питомец „работает“…»).

## 12. ζ и κ как в the reference bot; фарм хромина как в the reference bot (2026-11-20)

Источники: the reference plugin 2026-10-16 с виндоус-ноута (`ZetaGate`, `AnyGate`, `SimpleGalaxyGate`), профили the reference bot
`GG_ZETA` (GE1, GE3, GE5, RU4) и `GG_KAPPA` (GE5, RU4), живой прогон Зеты the reference bot на RU4 (лог 2026-10-19), строки
the reference bot.exe (`ZetaChrominFarmerModule`). На ВПС ζ и κ никто не проходит.

**ζ по живому прогону the reference bot.** ζ1 — этапы по три волны (1–3, 4–6, 7–9). ζ2 — волны 10–18. ζ3 — 19–24, 25–26
(Devourer ζ25, Infernal ζ26), затем 27–40: Devourer ζ27 стоит всё время, вокруг идут волны охраны. Перед каждым этапом
идёт отсчёт 15 с и «Кол-во оставшихся жизней: {N}», каждая волна — «Map Zeta - Волна N». Сразу после волны 40 пришло
«Пройден телепорт «Зета»» и награда: UCB-100 25 000, лог-диски, ключи, дизайн Havoc. Поэтому у ζ в каталоге 40 волн,
хотя в профилях the reference bot есть имена до ζ46.

**ζ (the reference plugin ZetaGate).** Как ABG: ждать в центре, прыгать в портал следующей карты, круг с поворотом к центру,
пропуск дальних почти мёртвых целей. Радиусы — таблица ZetaGate. Имена, которые отличаются только регистром, бот теперь
различает: `StreuneR` 590 / `Streuner` 550, `UberStreuneR` 590 / `UberStreuner` 560. Своё правило ZetaGate: цель —
Devourer ниже 25 % HP без флага IGNORE_BOXES — собирать ящики карты по списку конфига, не прекращая атаку. Это и есть
хромин-часть the reference bot: в его профилях `CHROMIN_BOX_3` включён с приоритетом −100.

**κ, λ, Kronos (the reference plugin AnyGate)** — своего обработчика у них нет. Настройки `modules.gate.anyGate`:
`npcRadius` (560, один радиус всем NPC), `killAllNpcs` (вкл; выкл — бьются только NPC из таблицы), `jumpToNextMap`
(the reference plugin по умолчанию выкл, в профилях the reference bot — вкл; выкл — порталы не берутся, домой отправит сервер),
`moveToCenter` (выкл — волну ждём там, где корабль). Поворота к центру и пропуска дальних целей нет. Выход как в
`findNextPortal`: портал один — в него, поэтому из κ бот уходит через портал выхода любого типа. Защита от «застревания»
во вратах (1 мин без волны — перезаход) общая.

**Фарм хромина (the reference bot «Zeta chromin farmer»).** Код the reference bot закрыт. Поведение восстановлено по его строке статуса
(«Chromin Farmer | Lives | Status: Killing / Collect box / Suiciding | Chromins | Bought lives»), по правилу Devourer
из ZetaGate и по событию Chromin Rush (NPC врат роняют «Chromin Boxes», предел события — `ChrominUpdateCommand`
`currentAmt`/`maxAmt`, в прошлых событиях 160 000). Настройки: `modules.gate.zetaChrominFarmer` (выкл) и
`modules.gate.chromin.holdHp` (0,1), `waitSec` (10); в окне «Врата» опция доступна, когда в списке включена ζ.
Работает только в ζ и только пока событие идёт и предел не набран (`World`: «Хромин: X из Y»). Как устроено:
- Devourer сбивается до `holdHp` и дальше не добивается; остальные NPC этапа убиваются, хроминовые ящики собираются.
- Стрелять не в кого и ящиков нет `waitSec` секунд — корабль летит к Devourer и ждёт гибели: огонь выключен, питомец
  пассивный, ремонта нет. Жизнь теряется, бот возвращается, и этап играется снова. Жизни докупаются по настройкам
  «Жизни».
- Последнюю жизнь фармер не тратит. Если две гибели подряд не дали хромина или за 3 мин корабль не уничтожен — фарм до
  конца этих врат выключается, Devourer добивается, врата проходятся до конца.
- В статусе: «хромин-фарм — бой / подбираю ящик / Devourer держу, жду ящики / жду гибели», волна, жизни, хромин, число
  гибелей, куплено жизней.

Проверить вживую на gb2 во время Chromin Rush: действительно ли после гибели этап с Devourer начинается заново; кто
роняет хромин (Devourer ниже 25 % или NPC при гибели); приходит ли `ChrominUpdateCommand` вне события.

**Дефолтные конфиги** «Galaxy Gates Zeta» и «Galaxy Gates Kappa». Основа — наш «Galaxy Gates ABG» (спины только за
бесплатную энергию, жизни держать ≥ 3, вход от 2 жизней). Из the reference bot `GG_ZETA`/`GG_KAPPA`: бой и полёт —
конфигурация 1 и Moth, бегство и ремонт — конфигурация 2 и Wheel. Лечение способностью: ζ — при HP ниже 75 %, банка —
ниже 50 %; κ — ниже 60 %. Патроны: у ζ MCB-50, запасные UCB-100 (с 2026-11-22); у κ UCB-100, запасные MCB-50 (выбор
пользователя). Хроминовые ящики 1–3 собираются
(приоритет −100). В ζ — таблица NPC ζ1–ζ46 из `GG_ZETA` с радиусами ZetaGate; формации и патроны по NPC из ABG
убраны. В κ — `anyGate` как в `GG_KAPPA` (560, бить всех, прыгать, без центра). Фарм хромина в конфиге выключен, его
включают в окне «Врата».

**Сверка ζ с the reference plugin (2026-11-22).** По байткоду the reference plugin 08-08 с ВПС (`ZetaGate`, `GateHandler`,
`SimpleGalaxyGate`, `CustomLootModule`, `CustomCollectorModule`) и `CollectorModule` the reference bot; версии 2026-10-16 здесь нет.
- Совпадает: радиусы всех 21 имени ZetaGate (с регистром `StreuneR`/`Streuner`, `UberStreuneR`/`UberStreuner`) и таблица
  ζ1–ζ46 конфига; флагов камикадзе в ζ нет ни там, ни у нас; правило Devourer (< 25 %, без IGNORE_BOXES) — ящики по
  приоритету, потом ближайший, по всей карте (`boxRadius` 10 000 = без радиуса, как `findBox` the reference bot); центр
  (10 000, 6 000), ожидание в (9 500, 5 500) до 250; поворот к центру, пропуск дальних, `targetSwitchOffset` 100; порталы
  ζ1 → ζ2 → ζ3, выход — единственный портал; застревание 1 мин → перевход → (10 000, 0) до 50 → время ×2; вход — тот же
  портал на x-1 (the reference bot по карте назначения 71, мы по типу 54 не в центре).
- Исправлено: в ζ портал берётся сразу, как the reference plugin `canJump`, — на карте нет ни одного NPC (не только тех, кого
  бьём) и ящиков нет; прежние 3 с тишины (`QUIET_MS`) остались у остальных врат.
- Исправлено (во всех вратах, как `CustomLootModule.shouldKill`): NPC за щитом неуязвимости не бьётся, пока на карте есть
  NPC без щита; когда щит у всех — бьётся как раньше. Щит — эффект 16 клиента (`NPC_ISH` у the reference bot): сервер шлёт его
  пакетом `VisualModifierCommand` 33 INVINCIBILITY (`activated`), и он же в `ShipCreateCommand.modifier`, если NPC уже под
  щитом; старой текстовой командой `0|n|fx|start|INVINCIBILITY|<id>` (и `RESPAWN_PROTECTION`) до `fx|end` — так же. Плюс
  вспышка ISH-01 `0|n|ISH|<id>` (~3 с, `ISH` у the reference bot). Мир хранит его в `Ship.invincible`, в лог — «Щит неуязвимости у
  …: включён / снят». Сначала был разобран только текстовый вариант, и на int1 Devourer под щитом всё равно били: сервер
  шлёт бинарный. По цели за щитом «не теряет HP» не считается (у the reference bot
  `AttackAPI` такую цель не считает зависшей). Найдено 2026-11-22 на int1: Devourer ζ25 под щитом били больше двух часов
  без урона, хотя рядом был Infernal ζ26.
- Исправлено (во всех вратах, как the reference plugin `canRefresh`: false, пока `isMapGG`): плановый перевход раз в ~40 мин
  не делается на карте врат и пока нет связи. Раньше он шёл посреди ζ («момент спокойный» между целями) и даже во время
  переподключения (int1 2026-11-22, 19:57).
- Исправлено: врата поставлены, а портала на x-1 нет — перевход через 30 с, каждый следующий для тех же врат вдвое позже
  (до 5 мин), перед ним снова спрашивается окно постройки. Найдено 2026-11-22 на int1: после смерти на последнем этапе ζ
  окно постройки 11 минут показывало «жизней 3» без портала, а бот перевходил каждые 30 с (22 раза), пока врата не
  пропали.
- Не баг бота (int1, 2026-11-22): «сервер молчит 30 с» каждые 6–8 минут в ζ на `gameserver-22-01` (int1), в 32 случаях
  за день, причём следующий вход часто тоже 30 с без ответа. В те же минуты int7 (сервер 277), gb2 и ru5 с того же ноутбука
  и на тот же IP 170.33.12.50 связи не теряли, а у int7 с тем же кодом и конфигом обрывов в ζ нет. Значит, подвисает игровой
  сервер int1. Пока бот переподключается, корабль остаётся во вратах: 5 из 8 смертей int1 за вечер — во время обрыва.
- Оставлено как есть (выбор пользователя): между волнами — беговая конфигурация. У the reference plugin `useRunConfig` по умолчанию
  выкл (конфигурация не меняется); что стояло в профилях `GG_ZETA`, не проверено — их копий здесь нет.
- Не меняем, на поведение не влияет: the reference plugin смотрит правило Devourer по текущей цели до выбора новой и в этот тик
  пропускает атаку целиком (без кружения); мы — после выбора цели, с `attacker.tick(false)` (огонь без движения вокруг
  цели). Итог тот же.
- Другое, известное: NPC, которых нет ни в таблице конфига, ни в ZetaGate, the reference bot не бьёт (`defaultNpcParam` нет), мы —
  с радиусом 560; NPC из ZetaGate the reference bot бьёт, даже если в профиле «не бить», у нас главнее конфиг. На дефолт не влияет
  (ζ1–ζ46 в таблице, все бьются). Своё, чего нет у the reference bot: HOLD_TARGET на NPC ζ (только «нет урона — не бросать»),
  последние волны (`useEndGateConfig`: конфигурация 1, формация пустая — ничего не меняет), докупка жизней, фарм хромина
  (выкл), перевход, если портала домой нет 20 с после конца.
- Копии дефолта «Galaxy Gates Zeta» лежат в папках конфигов GB2, INT1, INT7, RU5 («Galaxy Gates Zeta <папка>»).


## 13. Trinity Trials: конфиг по умолчанию и первый тест на ru1 (2026-11-28)

Default «Galaxy Gates Trinity» (по просьбе пользователя): только `trinity` в списке врат, без спинов, постановки и покупки
жизней (у Trinity их нет); сложность `trinityDifficulty` 1 (не выше открытой); копия для теста — папка RU1, «Galaxy Gates
Trinity RU1», аккаунт «1» (ru1), запуск на этом Mac.

Как входит клиент (запись `recordings/hand-1-20261128-170001`, руками на ru1): у базы 2-1 (18 747/2 174), далеко от порталов,
клиент шлёт `JumpRequest` — сервер сразу отвечает `TrinityTrialsGateWindowCommand{openAttributes [{"2","1"}], isFree false,
curLootAmount 0, openDifficulty 1}`; клиент — `TrinityTrialsGateEnterRequest{2, 1}`, прыжок на 504 Genome I (10 500/6 700).
Свой запрос окна (`TrinityTrialsUIRequest` 0) сервер не отвечает: бот так 30 с ждал на 2-1. Поэтому модуль:
- просит окно прыжком, только если ближе 1 500 нет ни одного портала (иначе прыжок взял бы портал);
- арена — `trinityAttribute`, если окно её предлагает, иначе первая предложенная (арены по дням: Hellfire пн/ср/пт, Genome
  вт/чт/сб, обе в воскресенье — FAQ форума);
- бесплатно — `openAttributes` {арена, "1"} (общий `isFree` был false при бесплатном входе) или `isFree`; иначе нужны ключи
  (`curLootAmount`), нет — врата пропускаются на 5 мин;
- карта — `trinityMap` 1 (x-1, по умолчанию) или 8 (the reference bot `jumpingMap` X-8; врата есть на обеих), только Trinity в списке.
- раз в день: бесплатный вход — один на арену в сутки, сброс в 00:00 по серверу (FAQ); если ни у одной открытой арены
  бесплатного входа нет и ключей нет — Trinity ждёт до 00:00 Europe/Berlin (+1 мин) и до того окно не просит; в воскресенье
  (открыты обе) сначала арена с ещё бесплатным входом;
- проход руками на ru1 (запись `session-20261128-170210-4`, 7 мин): после него клиент снова на 2-1 у базы (новая сессия).
