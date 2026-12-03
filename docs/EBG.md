# Вечные врата Блэклайт (EBG, Eternal Blacklight Gate)

Перенос один в один, как в the reference bot (the reference plugin `EternalBlacklightGate`) с дополнениями пользователя (2026-11-16): число
забегов, крафт CPU, выход из игры, когда всё кончилось, обогащённые лазеры перед забегом, способности на тяжёлых NPC.
Источники: the reference plugin 0.12.10 (байткод), the reference bot `StarManager`/`EternalBlacklightProxy`, the reference plugin, клиент
(`EternalBlacklight*`), профили the reference bot `EBG.json`, `EBG_OnSterodis.json`, the reference bot (`ebg.json`, логи 07.11 и
10.11).

## Игра
- Карты 460–465 «Eternal Blacklight» (экземпляры, 21 000 × 13 100). Вход: на 1/2/3-BL используется Eternal CPU
  (`ammunition_ggportal_eternal-blacklight-cpu`), появляется портал 54, прыжок. CPU крафтится в сборке
  (`recipe_blueprint-eternal-cpu`). Число CPU сервер шлёт сам (`EternalBlacklightCpuInfoCommand`).
- Жизнь одна: смерть — забег окончен, следующий с 1-й волны. Портал домой — тип 1.
- Волны циклами по 51: этапы по 10 (1–10 … 41–50), 51 — босс Strokelight Barrage (+ Barrage Seeker Rocket, Abide I,
  Steadfast III). После этапа — портал на ту же карту и отсчёт 15 с. Суффикс `EBG<n>` в имени NPC — волна цикла.
  Uber Kristallon — волны 23 и 47 (the reference bot гиб на 98 и 149 ≡ 47).
- Пакеты: `EternalBlacklightInfoCommand` (при входе: волна, бустеры, CPU), `…WaveInfoCommand{currentWave, furthestWave}`,
  `…CpuInfoCommand{cpuCount}`, `…SkillPointInfoCommand`, `…BoosterInfoCommand{option1..3, currentBooster}`
  (тип 0 перезарядка, 1 урон, 2 урон лазеров, 3 урон ракет, 4 точность, 5 корпус, 6 щит, 7 скорость; значение — %);
  выбор — `EternalBlacklightChooseOptionRequest{1..3}`, окно `eternal_blacklight`.
- Доход (the reference bot до 149-й волны, ~57 мин): ≈ 346 млн кредитов, 75 000 уридия.

## Как сделано у нас
- `GateCatalog`: врата `eternal` (`builderId` −4 — как `gateId` the reference bot, импорт профиля the reference bot их находит), карты
  460–465, портал 54, цикл 51, радиусы NPC из npcMap the reference plugin (прочим 560), Barrage Seeker Rocket — приоритет −90,
  Abide I и Steadfast III — не бить (`EBG_PASSIVE`). Разбор имён понимает `EBG<n>`.
- `World`: `WorldSnapshot.Gates.eternal` — CPU, волна, очки и варианты бустеров.
- `EternalGate` (+ `GateModule`):
  - вне врат: забеги кончились → на базу и выход (`BotModule.stopRequest`) или ждать; лазеры меньше `lasersMin` →
    стоять, пока «Обогащение» не обогатит (не дольше `lasersWaitMinutes`, затем идти, если `lasersGoAnyway`); на BL
    без портала и с CPU — CPU раз в 3 с; портал — в него; CPU нет — крафт (`CraftWatch`, правило из `craft`) или
    «нет CPU» → выход/ждать; иначе лететь на BL (`map`);
  - во вратах: бой как ABG (the reference plugin), центр и допуск по волне Uber Kristallon (двое ближе 300 — (6000, 4000), иначе
    (14000, 8000), допуск 1 500; обычно (10000, 6000) и 4 000) — для круга (`Attacker.gateStyle(centre, tolerance)`),
    дальних целей и точки ожидания; между волнами — бустеры по приоритету (меньше — важнее, при равенстве больший %);
    только порталы этапов, домой — только по тормозу «выход»;
  - тормоз `brakeOnWave` (0 — нет): «самоубийство» — огонь стоп, питомец пассивный, к NPC, ближе 1 000 — стоять до
    гибели (без ремонта); «выход» — между волнами в портал домой. Забег считается при выходе из врат.
  - способности (`ish`, `emp`, `ability` — имена NPC; `leech` с волны) — флаги USE_ISH/USE_EMP/USE_ABILITY/USE_LEECH
    правилам NPC; порог ISH — `loot.options.ishBelow`.
- Конфиг: вкладка «Вечные врата» (`EbgSection`), `modules.gate.eternal`; Default «EBG» по профилю the reference bot; карта —
  плашка «Вечные врата · волна · CPU»; журнал — «∞ забег начат/окончен, CPU, тормоз, бустер».

## Крафт CPU
- Рецепт CPU: 500 Eternal fragment + 500 Rinusk + 150 000 кредитов. Цены всех рецептов (648) взяты из клиента
  (`ItemDataProvider`) в `config/.../recipes.json`, читает `RecipeCosts`.
- Сборка молча игнорирует запуск без ресурсов, а количество ресурсов игра при входе не шлёт (только при
  изменении). Поэтому `CraftWatch`: известна нехватка — не запускать (`lacking`); запуск не начался —
  предупреждение с ценой рецепта и следующая попытка через 30 мин; EBG ждёт крафт не дольше 3 мин, затем
  «CPU нет» → как в `whenOut`.

## Первый живой тест (2026-11-16)
- Аккаунт VRU не может попасть на 1-BL → `map: "own"` = BL своей компании (`factionId`-BL).
- Порог лазеров пропускался, пока лаборатория неизвестна → бот ждёт `labInfo`.
- Строку сервера «Eternal Blacklight Gate - Wave 1» бот принял за слова человека («признак беды») и остановил
  аккаунт посреди врат: корабль погиб, забег и CPU потеряны. Теперь она в `GATE_NOTICE` (узко, чтобы
  «Wave 12 please stop» от человека по-прежнему останавливал).
- «Выход из игры», когда CPU нет, снова входил по расписанию → флаг `BotRunner.finished`, аккаунт остаётся
  остановленным.
- Бустеры: в Default «EBG» раздел покупок скопирован из ABG — бот купил 5 бустеров по 10 000 уридия
  (EP-B01/B02, HON-B01/B02, DMG-H01), когда их время кончилось. Так и в профиле the reference bot; решение пользователя —
  оставить или убрать.
- Дальше: ресурсов на CPU у аккаунта нет — тест забега ждёт CPU.

## Не сделано / проверить живым тестом
- Щит ISH на NPC (the reference plugin пропускает такие, пока есть другие) — нужен разбор `VisualModifierCommand`.
- Как именно использовать CPU (клавиша/панель), сколько живёт портал, когда сервер шлёт волну без окна, куда ведёт
  портал домой, когда даются очки бустеров, есть ли ящики и «волна с минами».
- Первый тест: GB2, «EBG GB2» (1 забег, тормоз 12 «выход», лазеры ≥ 50 000).

## Default «EBG Fast» (2026-12-03, по просьбе пользователя)
Сравнение на одном сервере, на одинаковых кораблях Orcus Psyche, ~15 ч (2–3.12): the reference bot (профиль EBG256) проходил
~160 волн/ч, ~420 млн кредитов и ~68 000 уридия в час, наш «EBG 256» (копия «EBG») — ~75 волн/ч, ~157 млн и ~33 000.
Гибнут оба на одних волнах (Uber Kristallon, 98/149/200/228), the reference bot иногда проходит 149. «EBG Fast» — «EBG» с тем, чем
профиль the reference bot отличается и что у нас есть:
- RSB-75, когда готов (`loot.rsb`), и его сборка `recipe_blueprint-rsb75-blacklight`, когда меньше 5 000, по 5 (у the reference bot
  — так же, 75 000 RSB за ~3 ч); основной патрон по-прежнему MCB-50, UCB-100 на тяжёлых;
- ремонт 15 → 90 % вместо 40 → 65 % (the reference bot `minHpPercent` 15 / `maxHpPercent` 90): меньше времени в защитном конфиге;
- ISH и EMP на всех тяжёлых NPC врат (Uber Kristallon/Kristallin/Lordakium/Sibelonit/Annihilator, Protegit, Uber Protegit,
  Ice Meteoroid, Icy, Kucurbium, Attend IX, Impulse II, Strokelight Barrage), ISH ниже 75 % HP;
- способность корабля — на Strokelight Barrage; Energy Leech — с 199-й волны;
- P.E.T. — «Боевой маяк» (нет у питомца — остаётся режим, включённый в игре), топливо докупается, HP Link ниже 70 %;
- бустеры между волнами: урон и урон лазеров → корпус → перезарядка → скорость/точность → щит/ракеты.
Не перенесено (у нас такого нет): «fast mode» до 251-й волны, «Aggressive Follow» the reference bot (у нас флаг значит другое —
добивание ниже 25 %), «не пускать в угол», «тянуть корабль к центру», порог EMP по HP (у нас EMP раз за бой с NPC).
Сборка сепрома за уридий (the reference bot `craftSeprom`) не включена — 10 000 уридия за партию.
