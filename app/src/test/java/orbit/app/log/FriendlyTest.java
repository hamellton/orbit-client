package orbit.app.log;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.List;
import org.junit.jupiter.api.Test;

class FriendlyTest {

    private static final LogEntry.Level I = LogEntry.Level.INFO;
    private static final LogEntry.Level W = LogEntry.Level.WARN;

    private final LogStore store = new LogStore(new Friendly((a, id) -> id == 801119 ? "Citadel Elite" : id == 801130
            ? "Solace" : null));
    private long t = 1_000_000;

    private void line(LogEntry.Level lv, String logger, String m) {
        store.add("3", lv, logger, m, "", t);
        t += 1_000;
    }

    private List<String> journal() {
        return store.rows().stream().filter(LogEntry::journal).map(LogEntry::text).toList();
    }

    @Test
    void aSessionInPlainWords() {
        line(I, "orbit.app.AccountRunner", "Account «3» started");
        line(I, "orbit.app.OrbitMain", "Config «Cubikon GB2»: module CUBIKON, map 3-6");
        line(I, "orbit.bot.run.BotRunner", "Module: CUBIKON");
        line(I, "orbit.bot.mod.CubikonModule", "Cubikon at 75/40 destroyed — flying to the next spawn");
        line(I, "orbit.app.LootLog", "Loot: +614 400 experience  ·  +5 112 honor  ·  +1 638 400 credits  ·  +1 024 uridium");
        line(I, "orbit.app.LootLog", "Loot: +16 uridium");
        line(W, "orbit.bot.run.Offenders", "Remembered offender Pro100_4el=): shot at a ship");
        line(W, "orbit.bot.run.Revive", "Ship destroyed (Pro100_4el=)) — deaths 3");
        line(I, "orbit.bot.run.Revive", "Repair: at portal — 200 uridium");
        line(I, "orbit.bot.run.Revive", "Back in game");
        line(W, "orbit.bot.run.Revive", "Ship destroyed (-=[ Kristallin ]=-) — deaths 4");
        line(W, "orbit.bot.run.BotRunner", "Game connection lost — doing nothing until reconnected");
        line(W, "orbit.game.GameConnection", "Connection lost: gameserver-502-01-public.prod.darkorbit.com. Retry in 15 s");
        t += 120_000;
        line(I, "orbit.bot.run.BotRunner", "Connection restored — continuing");
        line(I, "orbit.app.OrbitMain", "Scheduled relog (every ~40 min), quiet moment — waited for it 18 s");
        line(W, "orbit.bot.run.BotRunner", "Game connection lost — doing nothing until reconnected");
        line(I, "orbit.bot.run.BotRunner", "Connection restored — continuing");
        line(I, "orbit.app.OrbitMain", "Config «Cubikon GB2»: module CUBIKON, map 3-6");
        line(I, "orbit.bot.run.ServiceVisit", "Service: not enough ore for enrichment — switching to the"
                + " Skylab ship (hangar 801119), then back to 801130");
        line(I, "orbit.bot.run.BotRunner", "Changing ship: hangar 801130 → 801119 (service: Skylab and enrichment)");
        line(I, "orbit.bot.run.ServiceVisit", "Service: run 1 — from Skylab to cargo {promerium=7997} (fast)");
        line(I, "orbit.bot.run.ServiceVisit", "Service: result — per visit: trips 2, promerium 14 056; lasers"
                + " 49 440 → 190 000");
        line(I, "orbit.bot.run.ServiceVisit", "Service: back on my own ship (hangar 801130)");
        line(I, "orbit.world.QuestBook", "Quest 700013 completed");
        line(I, "orbit.app.HourlyReport", "Summary 11:34–12:00 · in game all 26 min · uridium +6 523 · credits +10 034 504"
                + " · experience +3 212 578 · honor +26 082 · NPC 27 · Cubikons 13 · repairs 0 · deaths 0");
        line(I, "orbit.bot.run.BotRunner", "Stop: by the button");
        line(I, "orbit.app.OrbitMain", "Bot finished: Logged out: by the button");
        line(I, "orbit.app.OrbitMain", "Session result: Uridium: 10 084  (12 071/h); Credits: 15 536 829  (18 597 919/h);"
                + " Experience: 4 970 451  (5 949 737/h); Honor: 40 380  (48 336/h); Cubikons: fights 26, finished 24  (29/h);"
                + " NPCs killed 37  (12/h); Repairs 0   deaths 4");
        line(I, "orbit.app.AccountRunner", "Account «3» stopped");
        assertEquals(List.of(
                "▶ Started: Cubikon GB2 — Cubikons on 3-6",
                "Cubikon killed: +1 024 uridium, +1,6 M credits, +614 K experience, +5 112 honor",
                "Loot: +16 uridium",
                "✖ Killed by player Pro100_4el=) (death 3) — repair at portal for 200 uridium",
                "✖ Killed NPC Kristallin (death 4)",
                "⚠ No connection — reconnecting",
                "✔ Connection restored (no connection 2 min)",
                "Skylab: switching to Citadel Elite for ore",
                "Skylab: brought 14 056 Promerium for 2 runs, lasers 49 440 → 190 000",
                "Skylab: returned to Solace",
                "✔ Quest completed",
                "Hour 11:34–12:00: 6 523 uridium · 10 M credits · 13 Cubikons · deaths 0",
                "■ Stopped (by the button). Over 2 min: 10 084 uridium, 15,5 M credits, 24 Cubikons, deaths 4"), journal());
    }

    @Test
    void windowsCommasInTheHourAndSessionNumbersAreThousands() {
        // live 2026-11-17 on the test machine: the hour line showed 948 uridium and 5 credits — the report wrote 5,495,923
        assertEquals("Hour 08:31–09:00: 6 922 uridium · 5,5 M credits · NPC 3 · deaths 7 · spent 1,709 uridium",
                Friendly.hour("Summary 08:31–09:00 · in game all 28 min · uridium +6,922 · credits +5,495,923 · experience"
                        + " +1,127,000 · honor +2,457 · spent 1,709 uridium · NPC 3 · repairs 0 · deaths 7"));
    }

    @Test
    void windowsCommasInLootAreThousands() {
        // live 2026-11-17 on the test machine: two behemoth boxes read +11 uridium, +139 honour; the log had 11,430 and 138,504
        assertEquals("+11 430 uridium, +40,1 M credits, +22,7 M experience, +139 K honor, +230 Rinusk,"
                        + " +255 Blacklight-trace, +66 Mindfire-cerebrum, +504 Eternal-fragment",
                Friendly.loot("+230 Rinusk  ·  +255 Blacklight-trace  ·  +66 Mindfire-cerebrum  ·  +504 Eternal-fragment"
                        + "  ·  +22,708,398 experience  ·  +138,504 honor  ·  +40,080,776 credits  ·  +11,430 uridium"));
    }

    @Test
    void eachLootIsItsOwnRowAndOtherLinesFold() {
        line(I, "orbit.app.LootLog", "Loot: +16 uridium");
        line(I, "orbit.app.LootLog", "Loot: +16 uridium");
        line(I, "orbit.bot.nav.Traveler", "Jump to map GG Alpha");
        line(I, "orbit.bot.nav.Traveler", "Jump to map GG Alpha");
        assertEquals(List.of("Loot: +16 uridium", "Loot: +16 uridium", "→ GG Alpha"), journal());
        assertEquals(2, store.rows().stream().filter(e -> e.journal() && e.text().startsWith("→")).findFirst()
                .orElseThrow().count());
    }

    @Test
    void numbersAndRoutine() {
        assertEquals("1 024", Friendly.number(1_024));
        assertEquals("614 K", Friendly.number(614_400));
        assertEquals("1,6 M", Friendly.number(1_638_400));
        assertEquals("10 M", Friendly.number(10_034_504));
        Friendly f = new Friendly(null);
        assertNull(f.of("3", true, "ShipSetup", "Formation Ring (F-3D-RG): the server did not answer (on ship #15, waiting for #14)"
                + " — retrying less and less often", 0).add());
        assertNull(f.of("3", false, "World", "Server corrected the ship position: was 124/34, now 137/84", 0).add());
    }
    @Test
    void boxesAndSpendingAddUpGateNamesArePlain() {
        line(I, "orbit.bot.mod.Attacker", "Target: -=[ Sibelonit ]=- α29 at 3501");
        line(I, "orbit.bot.mod.Attacker", "Target destroyed (total 4)");
        line(I, "orbit.app.LootLog", "Loot: +400 experience  ·  +2 honor  ·  +800 credits  ·  +1 uridium");
        line(I, "orbit.app.LootLog", "Loot: +240 MCB-25  ·  +4 ACM-01");
        line(I, "orbit.app.LootLog", "Loot: +12 Ore xenomit  ·  +200 MCB-25");
        line(I, "orbit.app.LootLog", "Loot: −100 uridium");
        line(I, "orbit.app.LootLog", "Loot: −100 uridium");
        assertEquals(List.of("Sibelonit killed: +1 uridium, +800 credits, +400 experience, +2 honor",
                "Box: +240 MCB-25, +4 ACM-01", "Box: +12 Ore xenomit, +200 MCB-25", "Spent: 200 uridium"), journal());
        assertEquals("Boss Kristallin", Friendly.bare("..::{ Boss Kristallin }::.."));
    }
    @Test
    void aBoxPickedRightAfterAKillIsABoxNotTheKillsReward() {
        // an Invoke's box picked a moment after an Impulse died: items alone, no experience — a box
        line(I, "orbit.bot.mod.FightLog", "Fighting \\\\ Impulse II //: 6 s, circling, killed; target 100%→0%");
        line(I, "orbit.app.LootLog", "Loot: +70 Rinusk  ·  +38 Blacklight-trace  ·  +17 Eternal-fragment");
        line(I, "orbit.app.LootLog", "Loot: +400 experience  ·  +2 honor  ·  +800 credits  ·  +1 uridium");
        assertEquals(List.of("Box: +70 Rinusk, +38 Blacklight-trace, +17 Eternal-fragment",
                "Impulse II killed: +1 uridium, +800 credits, +400 experience, +2 honor"), journal());
    }

    @Test
    void aGateInAFewRowsWithItsCountdownAndTheLogoutCounting() {
        line(I, "orbit.bot.mod.GateModule", "Gates α Alpha: spins by 1, parts 28 of 34");
        line(I, "orbit.bot.mod.GateModule", "Gates α Alpha: spins by 1, parts 29 of 34");
        line(I, "orbit.bot.mod.GateModule", "Gates α Alpha: all parts present (34) — placing");
        line(I, "orbit.bot.mod.GateModule", "Gates α Alpha: placing");
        line(I, "orbit.bot.mod.GateModule", "In the gates α Alpha (GG Alpha), lives 5");
        for (int n = 15; n >= 0; n--) {
            line(I, "orbit.world.World", "Server: «-=- " + n + " -=-»");
        }
        line(I, "orbit.world.World", "Server: «Wave 4»");
        line(I, "orbit.world.World", "Server: «Wave 8»");
        line(I, "orbit.world.World", "Server: «-=- 15 -=-»");
        line(I, "orbit.world.World", "Server: «4 lives left»");
        line(I, "orbit.bot.mod.GateModule", "Gates α Alpha cleared in 16 min");
        line(I, "orbit.bot.mod.GateModule", "From the gates α Alpha exited — cleared");
        line(I, "orbit.bot.run.BotRunner", "Logging out");
        LogEntry out = store.rows().getLast();
        assertEquals(true, out.liveSince() > 0, "counting");
        t += 18_000;
        line(I, "orbit.app.WorldFeed", "Server ended the session (logout)");
        assertEquals(List.of("Gates α: parts 29 of 34", "Gates α: built and fitted", "Entered the Gates α (lives 5)",
                "⏱ Gates α: wave started", "Gates α: wave 8 of 40", "⏱ Gates α: wave in 15 s",
                "Gates α: lives left 4", "✔ Gates α cleared in 16 min", "Logged out in 19 s"), journal());
        assertEquals(0, out.liveSince(), "done counting");
    }
}
