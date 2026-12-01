# События игры: что когда идёт (для ботов)

Источники: форум игры board-en.darkorbit.com (анонсы, FAQ), DarkOrbitWiki (darkorbitwiki.com — главная, «Events»,
«Galaxy Gates Events»), логи ботов. Анонсы игра выкладывает за день-два до начала; календарь месяца целиком — не всегда.
Здесь — сводка, по которой решаем, что ботам делать; даты прошлого года — ориентир, не расписание.

## Декабрь 2026 (собрано 2026-12-01)

На 1.12 официального календаря декабря нет (на форуме анонсов на декабрь нет, вики расписала только 4–6.12).

### Хвосты ноября
| Событие | До | Что |
|---|---|---|
| Prometheus Day | 2.12 23:59 | праздник ISS Prometheus; WIZ-X в магазине 26.11–2.12 |
| Thanksgiving Calendar | 5.12 23:59 | награды за вход; мини-события (Spaceball, TDM, Ice Meteoroids, Capture the Beacon, Infiltration) 23.11–5.12 |
| Season Pass XV | 24.01.2027 | сезон (`QuestModule`) |

Закончились 30.11: Trinity Trials (docs/GALAXY-GATES.md §14 — портала нет с 1.12), Vortex of Greed, Voyagers Ascent,
Agatus Breach, коды DOSPOOKY и DOBOOST.

### Первые выходные (вики, по дням не расписано — разложено по недельным правилам ниже)
| День | Что |
|---|---|
| Пт 4.12 | Dispatch Day, Gold Boxes |
| Сб 5.12 | Kronos Day (части ×2), скидка материализатора врат −15 % |
| Вс 6.12 | двойная награда врат (GG Double Reward) |
| выходные | GG Special Rewards Weekend v3, Enhanced LF-4 Day, бонус первому прошедшему |

### Каждую неделю (весь месяц, «Galaxy Gates Events» вики)
| День | Даты декабря | Что |
|---|---|---|
| Пн и Пт | 4, 7, 11, 14, 18, 21, 25, 28 | Dispatch Day (Gate и Retriever Dispatch) |
| Сб | 5, 12, 19, 26 | Kronos Day: части Kronos ×2 (не хватает одной — дают одну) |
| Вс | 6, 13, 20, 27 | двойная награда врат: опыт, честь, ксеномит, лог-диски, ваучеры ремонта ×2; с шансом LF-4, Diametrion, дизайны дронов ×2. Уридий и патроны — нет (GALAXY-GATES §17) |

### Чего ждать по декабрю 2025 (форум: «DarkOrbit's 19th Birthday» от 6.12.2025, «Winter Event FAQ» от 16.12.2025)
| Когда (2025) | Что |
|---|---|
| с 6.12 | день рождения игры (19 лет; в 2026 — 20, сам день ~11.12) |
| 8–12.12 | зимние квесты, айсберги, Birthday Boxes, Ice Meteoroids весь день |
| ~15.12–2.01 | Ice Meteoroids 19:00–22:00 почти каждый день, Birthday Boxes |
| с 16.12 | Winter Event — Frozen Labyrinth: врата по часам (Пн–Пт 07–09, 10–14, 17–19, 21–23; Сб–Вс 08–10, 11–13, 15–19, 21–23), с x-1 без ключа Labyrinth Key; босс Synk (один за раз), мини-босс Skoll (три раз в 5 мин), Iceterion не убить; ключи Battle Pass (до 250); рейтинг Astral Ascension 17–23.12 и 25–31.12 |
| 26–27.12 | Crazy Santa 12–14 и 16–18 |
| 31.12–4.01 | Snowman Mutation |
| 3–9.12.2025 | Armory Unlock — лотерея пушек частиц (Nidhogg/Helios), docs/CANNONS.md «Где взять Nidhogg» |

### Chromin Rush (хроминовая лихорадка) — каждый месяц в начале
Форум, ветка «Chromin Rush Event» (124173): 2026 — 3–9.02, 2–8.03, ~1–7.04, 2–8.09, 1–7.10, 2–8.11 (с 10:00 до 23:59 последнего
дня, время сервера); декабрь 2025 — 3–9.12. Анонс — накануне. На 1.12.2026 декабрьского анонса нет; по ряду ждать ~2–8.12.
Хромин роняют NPC врат Delta, Epsilon, Kappa, Zeta, Kuiper, Kronos (docs/CRAFT.md, GALAXY-GATES §12).

### Что из этого ботам
- ABG: скидка −15 % на материализатор в субботу 5.12 — цена спина 85 по шпаргалке §17 (с премиумом 80, с распродажей 55–60).
  Воскресная двойная награда для спинов не важна (уридий и патроны не удваиваются).
- Kronos по субботам — части ×2: строить Kronos выгоднее в субботу.
- Dispatch Day Пн/Пт: `DispatchCare` (docs/DISPATCH.md); «Gate Dispatch» не сделан.
- Зимний лабиринт и Ice Meteoroids бот не умеет; у the reference bot — модуль `FROZEN_LAB` (рабочая карта, погоня за Synk, обход
  Iceterion; конфиги в `vps-copy`, docs/REFERENCE-BOTS.md). Если фармить — начать до середины декабря.
- Trinity в декабре не объявлена: боты проверяют каждую полночь сами (GALAXY-GATES §14).

Источники: darkorbitwiki.com (главная, /events/, /galaxy-gates/galaxy-gates-events/); форум: «Happy Thanksgiving 2026»
(130546), «Additional Daily Login Calendar» (130025), «Vortex of Greed Event» (130531), «DarkOrbit's 19th Birthday»
(129997), «Winter Event FAQ» (130008, 129512).
