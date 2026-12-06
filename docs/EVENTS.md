# Game events: what runs when (for bots)

Sources: the game forum board-en.darkorbit.com (announcements, FAQs), DarkOrbitWiki (darkorbitwiki.com — the main page,
"Events", "Galaxy Gates Events"), bot logs. The game posts announcements a day or two before the start; the whole
month's calendar is not always available. This is a summary on which we decide what the bots do; last year's dates are
a guide, not a schedule.

## December 2026 (collected 2026-12-01)

As of 1.12 there is no official December calendar (no December announcements on the forum, the wiki laid out only 4–6.12).

### Tails of November
| Event | Until | What |
|---|---|---|
| Prometheus Day | 2.12 23:59 | the ISS Prometheus holiday; WIZ-X in the shop 26.11–2.12 |
| Thanksgiving Calendar | 5.12 23:59 | login rewards; mini events (Spaceball, TDM, Ice Meteoroids, Capture the Beacon, Infiltration) 23.11–5.12 |
| Season Pass XV | 24.01.2027 | the season (`QuestModule`) |

Ended 30.11: Trinity Trials (docs/GALAXY-GATES.md §14 — no portal since 1.12), Vortex of Greed, Voyagers Ascent,
Agatus Breach, the codes DOSPOOKY and DOBOOST.

### First weekend (wiki, not laid out by day — spread by the weekly rules below)
| Day | What |
|---|---|
| Fri 4.12 | Dispatch Day, Gold Boxes |
| Sat 5.12 | Kronos Day (parts ×2), gate materializer discount −15 % |
| Sun 6.12 | double gate reward (GG Double Reward) |
| weekend | GG Special Rewards Weekend v3, Enhanced LF-4 Day, a bonus for the first to pass |

### Every week (the whole month, the wiki's "Galaxy Gates Events")
| Day | December dates | What |
|---|---|---|
| Mon and Fri | 4, 7, 11, 14, 18, 21, 25, 28 | Dispatch Day (Gate and Retriever Dispatch) |
| Sat | 5, 12, 19, 26 | Kronos Day: Kronos parts ×2 (if one is missing, one is given) |
| Sun | 6, 13, 20, 27 | double gate reward: experience, honor, xenomit, log disks, repair vouchers ×2; with a chance of LF-4, Diametrion, drone designs ×2. Uridium and ammunition — no (GALAXY-GATES §17) |

### What to expect for December by December 2025 (forum: "DarkOrbit's 19th Birthday" of 6.12.2025, "Winter Event FAQ" of 16.12.2025)
| When (2025) | What |
|---|---|
| from 6.12 | the game's birthday (19 years; in 2026 — 20, the day itself ~11.12) |
| 8–12.12 | winter quests, icebergs, Birthday Boxes, Ice Meteoroids all day |
| ~15.12–2.01 | Ice Meteoroids 19:00–22:00 almost every day, Birthday Boxes |
| from 16.12 | Winter Event — Frozen Labyrinth: gates by the clock (Mon–Fri 07–09, 10–14, 17–19, 21–23; Sat–Sun 08–10, 11–13, 15–19, 21–23), from x-1 without a Labyrinth Key; the boss Synk (one at a time), the mini boss Skoll (three every 5 min), Iceterion cannot be killed; Battle Pass keys (up to 250); the Astral Ascension ranking 17–23.12 and 25–31.12 |
| 26–27.12 | Crazy Santa 12–14 and 16–18 |
| 31.12–4.01 | Snowman Mutation |
| 3–9.12.2025 | Armory Unlock — a lottery of particle cannons (Nidhogg/Helios), docs/CANNONS.md "Where to get Nidhogg" |

### Chromin Rush — every month at the beginning
Forum, the thread "Chromin Rush Event" (124173): 2026 — 3–9.02, 2–8.03, ~1–7.04, 2–8.09, 1–7.10, 2–8.11 (from 10:00 to 23:59 of the last
day, server time); December 2025 — 3–9.12. The announcement comes the day before. As of 1.12.2026 there is no December
announcement; by the pattern expect ~2–8.12.
Chromin is dropped by the NPCs of the gates Delta, Epsilon, Kappa, Zeta, Kuiper, Kronos (docs/CRAFT.md, GALAXY-GATES §12).

### What this means for the bots
- ABG: the −15 % materializer discount on Saturday 5.12 — a spin price of 85 by the cheat sheet in §17 (80 with premium, 55–60 with a sale).
  The Sunday double reward does not matter for spins (uridium and ammunition are not doubled).
- Kronos on Saturdays — parts ×2: building Kronos is better on Saturday.
- Dispatch Day Mon/Fri: `DispatchCare` (docs/DISPATCH.md); "Gate Dispatch" is not done.
- The winter labyrinth and Ice Meteoroids the bot cannot do; a reference packet bot has a `FROZEN_LAB` module (a working
  map, chasing Synk, avoiding Iceterion). If farming — start before the middle of December.
- Trinity is not announced for December: the bots check it themselves every midnight (GALAXY-GATES §14).

Sources: darkorbitwiki.com (the main page, /events/, /galaxy-gates/galaxy-gates-events/); forum: "Happy Thanksgiving 2026"
(130546), "Additional Daily Login Calendar" (130025), "Vortex of Greed Event" (130531), "DarkOrbit's 19th Birthday"
(129997), "Winter Event FAQ" (130008, 129512).
