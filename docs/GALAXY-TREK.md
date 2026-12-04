# Galaxy Trek — ежедневные миссии (разбор для реализации)

Galaxy Trek (в клиенте — Space Search, `title_space_search`) — событие с ежедневными миссиями. За каждую миссию дают
FTL-ключи (`resource_ftl-key`, по 1–7 за миссию). Ключи тратятся на поиск по секторам, за пройденные секторы есть награды.
Разбор составлен 2026-12-04 по модулю «Galaxy Trek Dailies» бота the reference bot: его настройки, логи за 2–4.12 (два игровых
дня), структура его классов (без кода, имена и константы), а также клиент игры (декомпиляция 2026-11-18).

## 1. Протокол (клиент)

`SpaceSearchRequest(action, id, count)`, действия из `SpaceSearchRequest.as`:

| action | имя в клиенте | что делает | у нас |
|---|---|---|---|
| 0 | `ssAtlas` | состояние события: ключи, цена поиска, планета и % (`SpaceSearchInfoCommand`) | не шлём |
| 1 | `ssSearch` | поиск за FTL-ключи | никогда (решение пользователя 2026-11-12) |
| 2 | `ssSectorRewardsList` | список наград секторов (`SpaceSearchSectorRewardsCommand`) | не шлём |
| 3 | `ssSectorRewardsGet` | забрать награду сектора (`count` = range) | `PassCare`, галочка `trek` |
| 4 | `ssMissionList` | список миссий дня (`SpaceSearchMissionListCommand`) | **не шлём** |

- `SpaceSearchMissionListCommand.missions` — `EventQuestDefinitionModule` (`module` = обычный квест, `completed`,
  `claimed`). `QuestBook` уже превращает их в квесты с `source = trek`, но список сервер присылает только в ответ на
  action 4. Поэтому бот миссий Galaxy Trek не видит: в `local/quests-seen.json` нет ни одного квеста 5040xx.
- `UpdateSpaceSearchKeyCommand` (ключей стало столько-то): клиент в ответ шлёт action 0.
- Миссии — обычные квесты с номерами 504001–504015. Прогресс приходит как у всех квестов
  (`QuestConditionUpdateCommand`), сдача — `QuestCompletedCommand`, награда сама, плюс строка «Daily Mission Completed».
- Сброс дня. Сервер отменяет вчерашние миссии (`Quest cancelled` 504007…504015) и сразу сдаёт LOGIN (504001) около
  04:32–04:34 UTC: так было и 3.12, и 4.12. the reference bot считает новый день с 00:00 по часам машины и за полночь получает
  тот же вчерашний список.

## 2. Виды миссий

Условие миссии — обычное условие квеста, вид определяется по `type` и `matches`. Записано у the reference bot за 3–4.12
(в списке дня было 10 миссий):

| вид | квест | условие (type → matches) | цель | как делает the reference bot |
|---|---|---|---|---|
| LOGIN | 504001 | 1 (таймер), цель 1 | войти | засчитывается само при сбросе дня |
| ENDURANCE | 504002 | 1 (таймер), цель 3 600 000 мс | 1 ч в игре | само, пока бот в игре |
| NPC_DAMAGE | 504004 | 29 (урон NPC) → [0, 0] | 30 000 000 | само при любом фарме |
| ROCKETS | 504006 | 20 (потратить боеприпасы) → [2, 0] | 1 500 | ракеты в бою |
| MINES | 504007 | 20 → [3, 0] | 30 | кладёт мину (`MINE_TYPE` ACM_01) раз в 30 с, где летит |
| CARGO_BOXES | 504008 | 51 (груз) | 50 | включает сбор груза NPC (`FROM_SHIP`) |
| PERMIT_PLUS | 504010 | 89 (собрать изготовленное) → `resource_collectable_permit-plus` | 1 | Dispatch: ретривер R-06 в свободный слот |
| GGEU | 504012 | 89 → `resource_collectable_ggeu` | 3 | Dispatch: «врата» LAMBDA (`GGEU_GATE`), раз в 5–60 мин |
| DSE_DAMAGE | 504013 | 29 + подусловие 77 (на картах 474–481 = Deep Space Echoes) | 35 000 000 | урон в DSE |
| ABG_GATES | 504015 | 80 (пройти врата) → [3, ALPHA, BETA, GAMMA, 51, 52, 53] | 1 | проходит одни врата α/β/γ (`ABG_GATE` ANY) |

Есть в коде the reference bot, но в эти дни не выпадали (условия выведены из названий констант, не проверены):

| вид | условие | как делает the reference bot |
|---|---|---|
| LASER_AMMO | 20 → [1, …] | лазерные патроны в бою |
| TRAVEL_DISTANCE | расстояние (у нас TRAVEL 13) | само при полётах |
| PERMITS | 89 → permit | ретривер R-03 (`PERMIT_RETRIEVER`) |
| ASSEMBLY | 89 (собрать рецепт) | крафт `ASSEMBLY_RECIPE` (изохронат) |
| VOG_DAMAGE | 29 + карты VoG | урон во вратах VoG |
| DZK_GATES | 80 → δ/ζ/κ | одни врата из δ/ζ/κ (`DZK_GATE` ANY, выключено) |

Категории в the reference bot: PASSIVE (само по ходу: LOGIN, ENDURANCE, NPC_DAMAGE, TRAVEL, патроны), RESOURCE (Dispatch и
Assembly), MAP_SPECIFIC (DSE, VoG), GATE (ABG, DZK). Константы модуля: свои паузы для запросов, мин, крафта и
Dispatch, тайм-аут «застряло», спины врат ×100 до 30 % / ×10 до 50 % / ×5 до 90 % частей (как обычные спины ABG).

## 3. Настройки the reference bot (как стояли)

- Миссии вкл./выкл. и приоритет (1 — первым): PERMITS 1, ASSEMBLY 1, GGEU 1, PERMIT_PLUS 1, MINES 1, DSE_DAMAGE 2,
  VOG_DAMAGE 2, ABG_GATES 3, DZK_GATES 3 (выкл.), ENDURANCE / LASER_AMMO / NPC_DAMAGE / TRAVEL / CARGO / ROCKETS 5,
  LOGIN 6.
- `MINE_TYPE` ACM_01, `ASSEMBLY_RECIPE` изохронат, `GGEU_GATE` LAMBDA, `ABG_GATE` ANY, `DZK_GATE` ANY,
  `PERMIT_RETRIEVER` R03, `PERMIT_PLUS_RETRIEVER` R06.
- Если делать нечего (`NO_ATTEMPTS`): пауза 3 600 с, проверка снова через 3 600 с, можно сменить профиль или модуль.
- `BACKGROUND_DAILIES` выкл. (делать миссии фоном при других модулях), `SPIN_GATES` вкл.,
  `SPIN_FREE_ENERGY_ONLY` выкл., `SPIN_URIDIUM_RESERVE` 100 000, `BUILD_GGEU_ASSEMBLY` вкл., `CORNER_RULE` вкл.,
  `DARKBOT_COMBAT` выкл.
- В расписании (auto rotation) Galaxy Trek — отдельный слот с приоритетом 5, между Trinity и Voyager's Ascent; основной
  модуль — EBG. Пока слот открыт, бот делает миссии (3.12: 20:20–23:00), потом уходит дальше по расписанию.

## 4. Как это шло у the reference bot (3–4.12)

- 20:20 — список миссий, 10 штук. Мины: 7 штук легли на картах 24, 23, 21, 16, 8, 6. Потом на карте 473 он 10 минут
  клал мину каждые 30 с, а счётчик стоял на 7/30 (там мины не засчитываются). Мины сгорали зря, и после полуночи
  то же самое повторилось.
- 20:30–20:43 — врата ABG пройдены (MOTH, «far travel»), миссия сдана.
- 20:43 — GGEU. Он сам поставил LAMBDA, затем Dispatch «отправил врата»: за ночь 2 из 3. После этого ~30 попыток
  каждые 5–60 мин (`ERROR_SEND_GATE` 15 раз, `ERROR_NO_GATE` 15 раз): врат для Dispatch не было, а он слал снова.
- 03:07 — PERMIT_PLUS: R-06, когда освободился слот.
- DSE_DAMAGE и CARGO_BOXES (0/50) за два дня не сдвинулись.
- Итог за день: LOGIN, ENDURANCE, ABG, позже GGEU 2/3. Ключей за миссию +1…+7 (ABG с GGEU — +7). Ключи the reference bot
  копит: настройки поиска у него нет, action 1 в логах не встречается.

Слабые места, которые нам не повторять: класть мины без проверки, растёт ли счётчик; слать Dispatch без врат; считать
день по полуночи машины вместо сброса сервера.

## 5. Что у нас уже есть

- `QuestBook` разбирает `SpaceSearchMissionListCommand` в квесты `source = trek`. `QuestModule` и `QuestsAlongside`
  делают такие квесты как обычные, если понимают условие (убить, урон NPC, карта, ящики, руда, крафт).
- `PassCare` забирает награды секторов (action 3, галочка `trek`). Поиск за ключи — никогда.
- `DispatchCare` — ретриверы Dispatch, `QuestCrafts` — крафт для условий «собрать изготовленное».
- `GateModule` — ABG/δ/ζ/κ со спинами и жизнями.
- Нет: запроса списка (action 4), условий 20 (потратить мины, ракеты, патроны), 51 (груз), 80 (пройти врата) как
  задачи квестов, Dispatch-врат для GGEU, DSE и VoG.

## 6. План реализации (предложение, этапы)

1. **Видеть миссии.** Слать `SpaceSearchRequest(4)` после входа, после каждой сданной миссии Galaxy Trek, после сброса
   дня (сервер отменил вчерашние) и не чаще раза в минуту. Карточка «Квесты» и журнал: «Galaxy Trek: миссия … взята /
   выполнена (+3 FTL)». Ключи — из `UpdateSpaceSearchKeyCommand`. Отдельная галочка, выключена по умолчанию
   ([Изоляция](LEVELING.md)).
2. **Фоном при любом модуле** (в `QuestsAlongside`, как пропуска). LOGIN и ENDURANCE засчитываются сами, NPC_DAMAGE —
   при фарме. ROCKETS и LASER_AMMO — разрешить в бою нужные боеприпасы, пока миссия не сделана. MINES — класть мину
   (тип из конфига) раз в 30 с только на обычной карте и проверять счётчик: если две мины подряд не засчитались, на этой
   карте больше не класть. CARGO_BOXES — временно включить сбор груза NPC (`FROM_SHIP`) у текущего модуля.
3. **Ресурсы.** PERMITS и PERMIT_PLUS — ретривер из конфига (R-03 / R-06) в свободный слот через `DispatchCare`.
   ASSEMBLY — `QuestCrafts`. GGEU — Dispatch-врата: сначала записать их вживую (как клиент ставит врата в Dispatch и
   какие ответы приходят). Слать, только если врата есть; при `ERROR_NO_GATE` — не повторять до завтра.
4. **Врата.** ABG_GATES — один заход α/β/γ модулем врат (выбор `ABG_GATE`, спины по политике конфига), после сдачи
   вернуться к основному модулю. DZK — так же, выключено по умолчанию.
5. **Особые карты.** DSE_DAMAGE и VOG_DAMAGE — только когда появятся модули DSE и VoG. До тех пор такие миссии
   пропускаются.
6. **Расписание.** Сделать окно в расписании аккаунта («Galaxy Trek с … до …»), как слот the reference bot, или, проще, делать
   этапы 4–5 при первом свободном окне основного модуля. Если делать нечего — пауза 1 ч (`NO_ATTEMPTS`).

Настройки в конфиге (`modules.quests.trek`): `on`; миссии вкл. и приоритет; `mineType`; `permitRetriever`;
`permitPlusRetriever`; `abgGate`; `dzkGate`; `ggeuGate`; `assemblyRecipe`; `spinGates`; `spinFreeEnergyOnly`;
`spinUridiumReserve`; `noAttemptsPauseSec`.

## 7. Решения пользователя (2026-12-04)

- Уридий на спины и жизни ради миссий врат — как the reference bot: тратить, держать запас 100 000 (`spinUridiumReserve`),
  не только бесплатная энергия.
- Включить все миссии. DSE_DAMAGE и VOG_DAMAGE бот сможет делать только когда появятся модули DSE и VoG; до тех пор
  они пропускаются (видны в карточке с причиной).
- Поиск за FTL-ключи — пока «никогда» (решение 2026-11-12), ждёт ответа пользователя.
