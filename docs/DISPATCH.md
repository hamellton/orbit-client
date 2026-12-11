# Dispatch (retrievers, the `dispatch` window)

Analysis of 2026-11-19 and how it is built here (`orbit.bot.run.DispatchCare`, the "Dispatch" tab, `modules.dispatch`).

## The game
- Retrievers by the client's data (`DispatchRetrieverDefinition`, build 2026-11-04): A-01…A-06 (1–6, ammunition),
  B-01…B-06 (7–12), R-01…R-06 (13–18, resources), H-03…H-05 (19–21, Hitac). Price by level: 1 — 200 000 credits,
  2 — 2 000 uridium, 3 — 2 000 + Permit, 4 — 5 000 + Permit, 5 — 10 000 + Permit, 6 — 10 000 + Permit+ (H-03/04/05 —
  5/10/15 thousand + Permit). Duration: 3, 6, 6, 9, 12, 12 h (H: 5, 7, 9 h). Instant completion — 1 Quick Coupon. Up to 5 slots.
- Packets: `DispatchGetRetrieverListRequest{statusType}` (the official client asks only for 1 — in progress; the server does
  not send the list of available ones, they come from the client's definitions; the reply comes with
  `DispatchSlotInfoCommand`; one account had 2 slots, recordings 2026-11-12/14) → `DispatchGetRetrieverListCommand`
  (`DispatchModule{id, slotId, duration}`), `DispatchSlotInfoCommand{availableSlotCount, currentMaxSlotCount}`;
  `DispatchCollectRetrieverRequest{slotId}`, `DispatchSendRetrieverRequest{dispatchId}`, `DispatchInstantCompleteRequest`;
  the reply is `DispatchMessageCommand` (0 sent, 2 slot added, 4 no slot, 5 no resources, 8 send error, 11 no more slots…).
- Slots: 2 free, up to 5. The client's prices (`DispatchDefaultList.getSlotCost`, build 2026-11-04): the 3rd 50 000 uridium,
  the 4th and the 5th 100 000 each (250 000 for all three). The server may send other prices in `DispatchSlotCostCommand`;
  no recording or live session has shown one. The client's «add slot» asks for a confirmation with the next slot's price
  and sends `DispatchBuySlotRequest` (no fields); the server answers with message 2 and a new `DispatchSlotInfoCommand`.

## Other approaches
- A memory-reading bot: the core only reads the window from memory and clicks; automation is a plugin (every 30 s:
  collect the finished ones, instant by flag, send the marked ones up to `amount`, price check; it does not buy slots).
  In the profiles studied — R-02 ×5 in 35 profiles, no instant completion, no gates.
- A packet bot: by packets, without the window, every ~5 s; a config block `{enable, instant, freeSlots, dispatchName, alpha…kuiper}`;
  the main config is R-04, profiles R-02/R-01/R-04; by its logs R-02 — 2 007 sends, a cycle of ~6 h.

## Here
- By packets, the "in progress" list once a minute (no more often, also when there is no answer; the first live run on
  2026-11-19 waited for the list of available ones and asked every 2 s — fixed), the slot state goes to the journal on
  change, one action no more often than every 4 s: a finished one (time 0) — collect; a free slot above `freeSlots`
  while fewer than `count` of that kind are in progress — send `retriever`, if credits/uridium and a Permit (if the
  game counts them) suffice. A server refusal to send — a 30 min pause; a refused collect («could not collect»,
  «not ready») only makes that collect wait a minute, the sending goes on. A refusal already there when a session's
  dispatch care begins (the account's state outlives the session) is old and holds nothing. A slot is collected once its
  time is at 0, never before. Live 2026-12-11: a collect refused 19 s after the list showed 0:00 went through 4 s later,
  but the 30 min pause it set left five collected slots idle, and two logins (ship changes) read the same old refusal
  again, each time for another 30 min. In gates and on an escort — nothing.
- Off by default; retriever R-01 (the chosen default), the Mimesis default config — R-04, as the main config of a reference packet bot.
- Buying slots (2026-12-11): `buySlotsAbove` (uridium; 0 = never, the default) and `buySlotsUpTo` (5). The next slot is
  bought while the account has fewer slots than `buySlotsUpTo` and holds `buySlotsAbove` less what its slots above the free
  two already cost (never less than the slot's price): with 400 000 the 3rd is bought at 400 000, the 4th at 350 000, the
  5th at 250 000, so all three come one after another and 150 000 is left. The count is the server's slot count, nothing is
  kept on disk; after a purchase the next waits for the server's new slot count; a refusal (5 no resources, 11 no more
  slots) stops the dispatch actions for 30 min. Journal: «Dispatch: buying slot N for P uridium (…)», «Dispatch: slot
  bought», while short «Dispatch: slot N (P uridium) is bought at X uridium; not yet» (until 1.0.9 «… bought from X
  uridium», which read as a purchase). On in the leveling configs only (docs/LEVELING.md
  "Dispatch"); no window field (the leveling configs are read-only).
- Not done: sending gates (`DispatchSendGateRequest`: a built gate is passed in 30 min for 1 GGEM, the reward as for a
  manual run — `docs/PLUS-SHIPS.md`).
