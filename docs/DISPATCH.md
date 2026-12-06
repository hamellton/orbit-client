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
  the reply is `DispatchMessageCommand` (0 sent, 4 no slot, 5 no resources, 8 send error…).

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
  game counts them) suffice. A server refusal — a 30 min pause. In gates and on an escort — nothing.
- Off by default; retriever R-01 (the chosen default), the Mimesis default config — R-04, as the main config of a reference packet bot.
- Not done: sending gates (`DispatchSendGateRequest`: a built gate is passed in 30 min for 1 GGEM, the reward as for a
  manual run — `docs/PLUS-SHIPS.md`), buying slots.
