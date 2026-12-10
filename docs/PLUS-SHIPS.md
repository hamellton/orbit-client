# Plus ships: diametrion and accelerators

Analysis of 2026-11-30: where the materials for Plus ships come from, how many the bots get (by their logs), what the
official FAQs and the wiki say, what the client shows. Nothing is built into the bot yet — knowledge only.

## Recipes (official FAQs, `docs/CRAFT.md`)

Crafting in the Assembly, once per account, 12 h; the old ship goes into the recipe and is no longer used.

| Ship | Uridium | Accelerators (IAC) | Diametrion |
|---|---|---|---|
| Liberator Plus | 1 000 000 | — | 2 000 |
| Citadel Plus | 1 000 000 | — | 2 500 |
| Goliath Plus | 1 000 000 | 500 | 2 500 |
| Hammerclaw, Pusat, Retiarus, Solaris, Spearhead, Spectrum, Tartarus Plus | 1 000 000 | 500 | 3 000 |
| Hecate Plus, Solace Plus | 1 000 000 | 500 | 3 250 |

## Where diametrion comes from

### Galaxy gate rewards
- The gates FAQ: α, β, γ, δ, ε, ζ, κ, λ, Kronos (and Kuiper — the pirate maps FAQ rewrote its reward without diametrion,
  the gates FAQ has it) list "chance: 70–80 diametrion" among rewards, on the Gates Double Reward Day (Sunday) — 140–160.
  The percentage is not named officially; players write 1–5 %.
- A forum administrator (2021-11-26): only gates that can be passed through the dispatch give diametrion. Hades and
  group gates do not.
- Our logs (up to 2026-11-30): of 28 gates passed, a reward with diametrion 3 times — γ 144 (one account, 29.11), ζ 141
  and 154 (another account); α 0 of 7, β 0 of 6, γ 1 of 4, ζ 2 of 11. The sample is small. In the logs of a reference
  packet bot — 116 rewards in 6 799 "Gate completed" lines (about 1.7 %), usually 76–154 at a time.
- Expectation at a 1–5 % chance: about 1–4 diametrion per gate run, that is hundreds of runs for one Plus.

### Gates through the dispatch (Gate Dispatch)
- The client (`DispatchGateDefinition`, build 2026-11-04): α, β, γ, δ, ε, κ, λ, ζ and Streuner — 1 800 s (30 min), Kronos —
  3 600 s; the price of a send — 1 `resource_collectable_ggeu` (Galaxy Gate Expedition Module, GGEM).
- A GGEM is crafted from 500 Solidus and 6 000 uridium (`recipe_blueprint-ggeu`); at events — from 2 000 Agatus shards
  or 120/240 Atlas shards (×2/×4), `docs/CRAFT.md`.
- The FAQ "Retriever & Gate Dispatch": the reward is the same as for a manual run (with the chance of diametrion, the gate
  bonus and the Double Reward Day), without special event rewards; boosters do not work; it does not count in missions;
  the gate must be fully built and stand on wave 1; one gate at a time, one cannot enter it while it is being sent; event
  gates and group gates are not allowed.
- Gate parts are still collected by generator spins: the dispatch saves only the time and the ammunition for the fight.
- Packets: `DispatchSendGateRequest`, `DispatchGetGateListCommand` (`DispatchGateModule`). Not done here
  (`docs/DISPATCH.md`, "Not done").

### Dispatch retrievers
- The FAQ: diametrion is in the reward list of R-01…R-05 (the A- and B-series have none). R-01 — 200 000 credits, 3 h; R-02 — 2 000 uridium;
  R-03 — a pass + 2 000; R-04 — a pass + 5 000; R-05 — a pass + 10 000, 12 h; R-03…R-05 have "better chances and larger
  amounts". There are no official amounts. A finished retriever is collected at once for 1 Prime Coupon.
- Forum (a player, 2022): for a batch of 5 R-04 — 35 diametrion, for 5 R-05 — 56; H-03…H-05 have no diametrion.
- Our logs: R-01 — 537 returns, diametrion in 113 (2–5 each), on average about 0.7 per return, about 6 a day per slot.
- One account with 4 R-01 slots, 27.11–10.12 (each drop matched to the retriever collected just before it): 606 diametrion
  in 155 drops of 2–5, about 43 a day, whatever the account was farming; it was that account's main steady source.

### BL maps (boss boxes): none (corrected 2026-12-11)
Behemoth and Invoke boxes give no diametrion. A Behemoth box gives Rinusk ~105, Blacklight trace ~130, Mindfire
cerebrum ~35, Eternal fragments ~260, experience, honor, credits and uridium; an Invoke box gives Blacklight trace,
Eternal fragments and Rinusk (one account, 27.11–10.12: 189 Behemoth boxes and 2 481 Invoke boxes, the loot right after
each pickup). The earlier table here (~0.9 per Behemoth box, ~0.07 per Invoke box) was wrong: an R-01 retriever's return
looks the same in the loot log (Solidus, alloys, 10 000 experience, 2–5 diametrion), and the bot collects retrievers
while farming on BL; those drops were the retrievers'.

### Other
- +20 at the start of the game day (three accounts, 28.11 and 29.11 around 23:05–23:10 by the time of the bot machine) —
  the log names no source, it looks like a daily reward.
- The Empyrean blueprint (event only, once per event): 750 / 1 500 / 2 250 luminium → 5 / 10 / 15.
- Vortex of Greed / Vanguard Market — only darkorbitwiki, no amounts.
- Diametrion packs are sold only in promotions (`package_deal-shipupgrade`, the packs for Prometheus Day, Cyber Monday,
  `docs/items/packages.md`); they are not in the regular shop or the auction by the recon of 26.11.
- Pirate map 5-4: the pirate maps FAQ has no diametrion (although the announcement of Plus ships named it); in silver
  chests it was, by players' words, and was removed. Players' proposals for diametrion in quests were not accepted.

## Diametrion per hour: what farms it best (analysis of 2026-12-10)

Measured in the game logs of three reference bot installations (about 2 000 hours of play) and in the logs of our own
accounts; compared with the official FAQs of 2026.

| Way | Rate | Notes |
|---|---|---|
| Galaxy gates α/β/γ (ABG) | 6.8–8.2 an hour, 4.8–6.2 per run (three installations, 47–661 h each) | the reward drop 70–160 about once in 20 runs, the rest 2–10 from NPCs; γ gives twice as much as α (§18 of `docs/GALAXY-GATES.md`); about 170–190 a day round the clock |
| The same gates on Sunday | the reward drop ×2 (140–160) | the gates double reward day |
| Gate dispatch | a run's reward every 30 min per gate, no flying | each send costs a GGEM (500 Solidus + 6 000 uridium): bounded by Solidus; not built |
| Retrievers | R-01 ~0.7 per return, ~6–11 a day per slot (4 slots: ~43 a day) | R-03…R-05 more by the FAQ |
| Blacklight boxes (Behemoth, Invoke) | none | the 2.5–6 an hour seen in reference installations without gates is from retrievers and daily rewards |
| Daily | +20 at the start of the game day | |

One account on Behemoth/Invoke with a day of ABG, 27.11–10.12: 929 in 14 days — retrievers 606, four gate reward drops
of 70–78 on the ABG day 296 (31 runs), the daily 20; its store reached 2 330 (about 1 400 of it from before the logs). Note: a `LootLog` line and a `StockBook` line both name the
same drop, so a log count must take one of them only.

Fixed amounts named by the official FAQs of 2026:
- Fiesta Gate (the New Year gate on x-1): activity level 28 — 100, level 33 — 120 (220 per event when both are reached);
  [FAQ](https://board-en.darkorbit.com/threads/faq-fiesta-gate.130034).
- Trinity Trials pass, free track level 28 (320 points) — 40;
  [FAQ](https://board-en.darkorbit.com/threads/faq-trinity-trials.130064).
- Voyagers' Ascent pass, level 28 — 40 (the event also spends diametrion on its Singularity Drive);
  [FAQ](https://board-en.darkorbit.com/threads/faq-voyagers-ascent.130327/).
- Vortex of Greed, Vanguard Mart: 1 for 80 Stellar Coins, up to 100 (8 000 coins; the gate gives at most 6 000 a week);
  [FAQ](https://board-en.darkorbit.com/threads/faq-vortex-of-greed.129870).
- Event quests: Mimesis Mutiny quest 500482 — 30, Frozen Labyrinth quest 500583 — 15, winter birthday chain — 1–2.
- Nothing in the 2026 season pass, the Eternal Blacklight Gate, the Skylab or the login calendar.

The gate drop chance is not published. Forum threads of 2026-09…11 report runs of 10 gates without a drop; our 706-run
sample gives 4.7 % (`docs/GALAXY-GATES.md` §18) and stays the estimate.

Conclusion: one Plus (2 000–3 250) takes about 2–3 weeks of ABG round the clock, 1.5–2.5 months on retrievers alone (4 slots). Fastest
without money: ABG with weight on γ, Sunday runs, retrievers always busy, the Fiesta Gate to activity level 33. The
largest gain still open in the bot is the gate dispatch (when Solidus allows).

## Accelerators (Indoctrine Accelerator)
- darkorbitwiki: the daily login reward, events, the battle pass; the wiki also lists the Eternal Blacklight Gate.
- The pirate maps FAQ: Stinger on 5-4 — 15–30 accelerators with a 20 % chance for the 8 best by damage.
- Accelerators never appeared in the logs of our bots (`docs/PLAN.md`, "Storage: accelerators and diametrion").

## Conclusions
- Plus ships are made "easily" in two ways: many built gates sent through the dispatch for 30 min (better on Sunday),
  or promotion packs. Without investment — only slowly: retrievers (in every slot), gates.
- An account with two ζ rewards had accumulated 1 589 diametrion by 29.11, mostly from them.

## Possible work (not started, awaiting a decision)
- Sending gates through the dispatch (`DispatchSendGateRequest`) for accounts with built gates (those on ABG).
- Measuring R-04/R-05 on one account for several days.

## Sources
- [FAQ: Ship Plus Update: Upgrade your ships](https://board-en.darkorbit.com/threads/faq-ship-plus-update-upgrade-your-ships.127618/)
- [Ship Plus Update](https://board-en.darkorbit.com/threads/ship-plus-update.127621/)
- [FAQ: Retiarus Plus](https://board-en.darkorbit.com/threads/faq-ship-plus-update-retiarus-plus.130082/),
  [FAQ: Spectrum Plus](https://board-en.darkorbit.com/threads/faq-ship-plus-update-spectrum-plus.128980/)
- [Galaxy Gates — new rewards FAQ](https://board-en.darkorbit.com/threads/galaxy-gates-new-rewards-faq.127345/)
- [FAQ: Retriever & Gate Dispatch](https://board-en.darkorbit.com/threads/127317/)
- [Darksilver Pirates Expansion — FAQ](https://board-en.darkorbit.com/threads/127449/)
- [[GI] Dispatch](https://board-en.darkorbit.com/threads/gi-dispatch.127770/),
  [[GI] Diametrion, when is it coming back?](https://board-en.darkorbit.com/threads/gi-diametrion-when-is-it-coming-back.127761/)
- [RESOURCES — DarkOrbitWiki](https://darkorbitwiki.com/resources/)
- Client: `reference/decompiled/2026-11-04/main/.../dispatch/retriever/model/DispatchGateDefinition.as`
