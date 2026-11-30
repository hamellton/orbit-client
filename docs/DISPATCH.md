# Диспетчер (сборщики, окно `dispatch`)

Разбор 2026-11-19 и как сделано у нас (`orbit.bot.run.DispatchCare`, вкладка «Диспетчер», `modules.dispatch`).

## Игра
- Сборщики по данным клиента (`DispatchRetrieverDefinition`, сборка 2026-11-04): A-01…A-06 (1–6, патроны),
  B-01…B-06 (7–12), R-01…R-06 (13–18, ресурсы), H-03…H-05 (19–21, Hitac). Цена по уровню: 1 — 200 000 кредитов,
  2 — 2 000 уридия, 3 — 2 000 + Permit, 4 — 5 000 + Permit, 5 — 10 000 + Permit, 6 — 10 000 + Permit+ (H-03/04/05 —
  5/10/15 тыс. + Permit). Время: 3, 6, 6, 9, 12, 12 ч (H: 5, 7, 9 ч). Мгновенно — 1 Quick Coupon. Слотов до 5.
- Пакеты: `DispatchGetRetrieverListRequest{statusType}` (официальный клиент спрашивает только 1 — в работе; список
  доступных сервер не шлёт, они из определений клиента; с ответом приходит `DispatchSlotInfoCommand`; у gb2 — 2 слота,
  записи 2026-11-12/14) → `DispatchGetRetrieverListCommand`
  (`DispatchModule{id, slotId, duration}`), `DispatchSlotInfoCommand{availableSlotCount, currentMaxSlotCount}`;
  `DispatchCollectRetrieverRequest{slotId}`, `DispatchSendRetrieverRequest{dispatchId}`, `DispatchInstantCompleteRequest`;
  ответ `DispatchMessageCommand` (0 отправлен, 4 нет слота, 5 нет ресурсов, 8 ошибка отправки…).

## Другие боты
- the reference bot: в ядре только чтение окна из памяти и клики; автоматизация — the reference plugin `DispatchNew` (раз в 30 с: забрать
  готовых, мгновенно по флагу, отправить отмеченных до `amount`, проверка цены; слоты не покупает). В профилях друга —
  R-02 ×5 в 35 профилях, мгновенного нет, врата нет.
- the reference bot: пакетами, без окна, раз в ~5 с; `DISPATCH {enable, instant, freeSlots, dispatchName, alpha…kuiper}`;
  основной конфиг R-04, профили R-02/R-01/R-04; по логам R-02 — 2 007 отправок, цикл ~6 ч.

## У нас
- Пакетами, раз в минуту список «в работе» (не чаще, и без ответа тоже; первый живой запуск 2026-11-19 ждал список
  доступных и спрашивал каждые 2 с — исправлено), состояние слотов в журнал при изменении, одно действие не чаще 4 с: готовый (время 0) — забрать; свободный слот сверх
  `freeSlots` и таких в работе меньше `count` — отправить `retriever`, если хватает кредитов/уридия и Permit (если игра
  их считает). Отказ сервера — пауза 30 мин. Во вратах и на эскорте — ничего.
- По умолчанию выключен; сборщик R-01 (решение пользователя 2026-11-19), «Mimesis GB2» — R-04 как основной конфиг the reference bot.
- Не сделано: отправка врат (`DispatchSendGateRequest`: построенные врата проходятся за 30 мин за 1 ЭМГВ, награда как за
  ручное прохождение — `docs/PLUS-SHIPS.md`), покупка слотов.
