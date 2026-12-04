package orbit.app.log;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class LogStoreTest {

    private static final LogEntry.Level I = LogEntry.Level.INFO;
    private static final LogEntry.Level W = LogEntry.Level.WARN;

    @Test
    void repeatsWithOtherNumbersFoldIntoOneRow() {
        LogStore s = new LogStore();
        long t = 1_000_000;
        LogEntry first = s.add("4", I, "orbit.bot.mod.BoxPicker", "Picked up palladium (per session: 1)", "", t);
        // a repair between the pickups does not break the fold (live: pickups and repairs take turns)
        s.add("4", I, "orbit.bot.run.Safety", "HP 20% — going to repair", "", t + 500);
        for (int i = 2; i <= 40; i++) {
            assertSame(first, s.add("4", I, "orbit.bot.mod.BoxPicker", "Picked up palladium (per session: " + i + ")", "", t + i * 1_000));
        }
        assertEquals(2, s.rows().size());
        assertEquals(40, first.count());
        assertEquals("Picked up palladium (per session: 40)", first.text());
        assertEquals("Picked up palladium (per session: 1)", first.firstText());
        assertEquals(t + 40_000, first.last());
    }

    @Test
    void accountsAndLongPausesKeepTheirOwnRows() {
        LogStore s = new LogStore();
        LogEntry a = s.add("4", I, "BoxPicker", "Picked up palladium (per session: 1)", "", 0);
        assertNotSame(a, s.add("5", I, "BoxPicker", "Picked up palladium (per session: 1)", "", 1));
        assertNotSame(a, s.add("4", I, "BoxPicker", "Picked up palladium (per session: 2)", "", LogStore.MERGE_MS + 1_000));
        // a row spans an hour at most
        LogStore h = new LogStore();
        LogEntry r = h.add("4", I, "BoxPicker", "Picked up palladium (per session: 1)", "", 0);
        long t = 0;
        while (t <= LogStore.SPAN_MS) {
            t += 60_000;
            h.add("4", I, "BoxPicker", "Picked up palladium (per session: 1)", "", t);
        }
        assertEquals(2, h.rows().size());
        assertTrue(r.last() - r.first() <= LogStore.SPAN_MS);
    }

    @Test
    void journalLinesFoldOnlyWhenWordedTheSame() {
        LogStore s = new LogStore();
        LogEntry a = s.add("1", I, "orbit.app.WorldFeed", "Jump to map 5-2", "", 0);
        assertNotSame(a, s.add("1", I, "orbit.app.WorldFeed", "Jump to map 5-3", "", 1_000));
        LogEntry pet = s.add("1", W, "orbit.bot.run.PetCare", "Pet has no mode «Resource collector» — keeping", "", 2_000);
        assertSame(pet, s.add("1", W, "orbit.bot.run.PetCare", "Pet has no mode «Resource collector» — keeping", "", 3_000));
        // summaries and stack traces never fold
        LogEntry sum = s.add("1", I, "orbit.app.HourlyReport", "Summary 14:00–15:00 · not in game", "", 4_000);
        assertNotSame(sum, s.add("1", I, "orbit.app.HourlyReport", "Summary 14:00–15:00 · not in game", "", 5_000));
        LogEntry err = s.add("1", LogEntry.Level.ERROR, "orbit.app.OrbitMain", "Error in the bot loop", "trace", 6_000);
        assertNotSame(err, s.add("1", LogEntry.Level.ERROR, "orbit.app.OrbitMain", "Error in the bot loop", "trace", 7_000));
    }

    @Test
    void listenersHearNewAndRepeatedRows() {
        LogStore s = new LogStore();
        List<LogEntry> heard = new ArrayList<>();
        Runnable stop = s.listen(heard::add);
        LogEntry a = s.add("1", I, "BoxPicker", "Picked up palladium (per session: 1)", "", 0);
        s.add("1", I, "BoxPicker", "Picked up palladium (per session: 2)", "", 10);
        stop.run();
        s.add("1", I, "BoxPicker", "Picked up palladium (per session: 3)", "", 20);
        assertEquals(List.of(a, a), heard);
        assertEquals(List.of("1"), s.accounts());
    }

    @Test
    void theRulesSortWhatMatters() {
        assertFalse(LogRules.of("orbit.bot.mod.BoxPicker", false, "Picked up palladium (per session: 5)").important());
        assertEquals(LogCategory.LOOT, LogRules.of("orbit.bot.mod.BoxPicker", false, "Picked up palladium").category());
        assertTrue(LogRules.of("orbit.world.QuestBook", false, "Quest 300014 «Hunt» completed").important());
        assertTrue(LogRules.of("orbit.app.OrbitMain", false, "Login calendar: reward for 2026-11-26 claimed").important());
        assertEquals(LogCategory.REWARDS,
                LogRules.of("orbit.app.OrbitMain", false, "Login calendar: reward for 2026-11-26 claimed").category());
        assertTrue(LogRules.of("orbit.app.DeluxeCalendar", false, "Monthly Deluxe calendar: day reward 5 claimed (days claimed: 5)")
                .important());
        assertEquals(LogCategory.QUESTS, LogRules.of("orbit.world.QuestBook", false, "Quest 1 taken: x").category());
        // one journal line a death: the bot's own, not its echoes
        LogRules.Kind death = LogRules.of("orbit.bot.run.Revive", true, "Ship destroyed (-=[ Barracuda ]=-) — deaths 1");
        assertEquals(LogCategory.SAFETY, death.category());
        assertTrue(death.important());
        assertFalse(LogRules.of("orbit.app.WorldFeed", true, "Ship destroyed").important());
        assertFalse(LogRules.of("orbit.app.WorldFeed", true, "Ship destroyed (x). Options: [btn]").important());
        assertFalse(LogRules.of("orbit.app.OrbitMain", false, "State: DEAD — Ship destroyed: x").important());
        assertTrue(LogRules.of("orbit.bot.run.CargoCare", false, "Cargo hold full (free 0) — flying to sell").important());
        assertEquals(LogCategory.MOVE, LogRules.of("orbit.app.WorldFeed", false, "Jump to map 5-3").category());
        assertEquals(LogCategory.SUMMARY, LogRules.of("orbit.app.OrbitMain", false, "Session result: Uridium: 5").category());
        assertEquals(LogCategory.CONNECTION, LogRules.of("orbit.app.OrbitMain", false, "State: ONLINE — In game").category());
        // everyday warnings stay out of the journal, the others are in
        assertFalse(LogRules.of("orbit.bot.mod.Attacker", true, "Streuner is not losing HP 30 s (LCB-10 ×1) — dropping the target").important());
        assertFalse(LogRules.of("orbit.bot.nav.Navigator", true, "No path to 12/40 — mines").important());
        assertTrue(LogRules.of("orbit.bot.run.BuyWatch", true, "Booster X: not enough uridium").important());
        assertFalse(LogRules.of("orbit.bot.run.Safety", false, "HP 20% — going to repair").important());
    }

    @Test
    void eachLootLineIsARowOfItsOwn() {
        LogStore s = new LogStore();
        LogEntry a = s.add("1", I, "orbit.app.LootLog", "Loot: +4 569 experience  ·  +32 honor  ·  +14 103 credits  ·  +12 uridium", "", 0);
        assertTrue(a.important(), "loot is in the journal");
        assertEquals(LogCategory.REWARDS, a.category(), "under «Loot», not «Collecting»");
        s.add("1", I, "orbit.bot.mod.Attacker", "Target destroyed (total 2)", "", 1);
        LogEntry b = s.add("1", I, "orbit.app.LootLog", "Loot: +26 730 experience  ·  +99 honor  ·  +5 EMP-01", "", 2);
        assertTrue(a != b, "not folded");
        assertEquals("Loot: +26 730 experience  ·  +99 honor  ·  +5 EMP-01", b.text());
        assertEquals(1, a.count());
        assertTrue(s.add("1", I, "orbit.app.LootLog", "Loot: +7 Blacklight-trace", "", 3)
                != s.add("1", I, "orbit.app.LootLog", "Loot: +7 Blacklight-trace", "", 4), "the same loot twice: two rows");
    }

    @Test
    void aFoldedRowKeepsEachLineWithItsTime() {
        LogStore s = new LogStore();
        LogEntry row = s.add("3", I, "orbit.bot.mod.BoxPicker", "Picked up palladium (per session: 7)", "", 1_000);
        s.add("3", I, "orbit.bot.mod.BoxPicker", "Picked up palladium (per session: 9)", "", 60_000);
        assertEquals(2, row.count());
        assertEquals(java.util.List.of(new LogEntry.Occurrence(1_000, "Picked up palladium (per session: 7)"),
                new LogEntry.Occurrence(60_000, "Picked up palladium (per session: 9)")), row.occurrences());
    }
}
