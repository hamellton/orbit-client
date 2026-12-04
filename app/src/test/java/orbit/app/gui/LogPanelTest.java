package orbit.app.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import orbit.app.log.LogCategory;
import orbit.app.log.LogEntry;
import orbit.app.log.LogStore;
import org.junit.jupiter.api.Test;

class LogPanelTest {

    private static final LogEntry.Level I = LogEntry.Level.INFO;

    private static LogStore sample() {
        LogStore s = new LogStore();
        long t = System.currentTimeMillis() - 60_000;
        s.add("4", I, "orbit.bot.mod.BoxPicker", "Picked up Palladium (per session: 1)", "", t);
        s.add("4", I, "orbit.bot.mod.BoxPicker", "Picked up Palladium (per session: 2)", "", t + 1);
        s.add("4", I, "orbit.bot.run.CargoCare", "Cargo hold full (free 0) — flying to sell at 5-2", "", t + 2);
        s.add("5", LogEntry.Level.WARN, "orbit.bot.run.BuyWatch", "Booster X: not enough uridium", "", t + 3);
        s.add(null, I, "orbit.app.OrbitMain", "Program started", "", t + 4);
        return s;
    }

    private static List<String> texts(LogPanel p) {
        return p.shown().stream().map(LogEntry::text).toList();
    }

    @Test
    void modesScopeAndSearch() {
        Theme.setup();
        LogStore s = sample();
        LogPanel all = new LogPanel(s, null, false);
        all.setMode(LogPanel.Mode.ALL);
        assertEquals(4, all.shown().size(), "the pickups are one row");
        assertEquals(2, all.shown().getFirst().count());
        all.setMode(LogPanel.Mode.JOURNAL);
        assertEquals(List.of("Cargo hold full (free 0) — flying to sell at 5-2", "⚠ Booster X: not enough uridium"), texts(all));
        all.setMode(LogPanel.Mode.PROBLEMS);
        assertEquals(List.of("Booster X: not enough uridium"), texts(all));
        all.setMode(LogPanel.Mode.ALL);
        all.setQuery("Palladium");
        assertEquals(List.of("Picked up Palladium (per session: 2)"), texts(all));
        all.setQuery("trade");
        assertEquals(2, all.shown().size(), "a subject's name finds its lines (the hold and the booster)");

        // the manager's tab: the account's own lines only; the bot window's: and those of no account
        LogPanel mine = new LogPanel(s, "4", true);
        mine.setMode(LogPanel.Mode.ALL);
        assertEquals(2, mine.shown().size());
        LogPanel withShared = new LogPanel(s, "4", false);
        withShared.setMode(LogPanel.Mode.ALL);
        assertEquals(3, withShared.shown().size());
        assertEquals(1, (int) mine.counts().get(LogCategory.LOOT));
        all.dispose();
        mine.dispose();
        withShared.dispose();
    }

    @Test
    void newLinesArriveAndRepeatsGrowTheirRow() {
        Theme.setup();
        LogStore s = sample();
        LogPanel p = new LogPanel(s, "4", true);
        p.setMode(LogPanel.Mode.ALL);
        long t = System.currentTimeMillis();
        s.add("4", I, "orbit.bot.mod.BoxPicker", "Picked up Palladium (per session: 3)", "", t);
        s.add("4", I, "orbit.bot.run.Safety", "HP 20% — going to repair", "", t + 1);
        p.drainNow();
        assertEquals(3, p.shown().size());
        assertEquals(3, p.shown().getFirst().count());
        assertEquals("HP 20% — going to repair", p.shown().getLast().text());
        p.dispose();
    }

    @Test
    void periodsInWords() {
        assertEquals(0L, LogPanel.parsePeriod("All time"));
        assertEquals(0L, LogPanel.parsePeriod(""));
        assertEquals(5 * 60_000L, LogPanel.parsePeriod("5 min"));
        assertEquals(130 * 60_000L, LogPanel.parsePeriod("2ч 10м"));
        assertEquals(130 * 60_000L, LogPanel.parsePeriod("2 часа 10 минут"));
        assertEquals(90 * 60_000L, LogPanel.parsePeriod("1.5ч"));
        assertEquals(90 * 60_000L, LogPanel.parsePeriod("90"));
        assertEquals(30 * 3_600_000L, LogPanel.parsePeriod("1д 6ч"));
        assertEquals(130 * 60_000L, LogPanel.parsePeriod("2h10m"));
        assertEquals(null, LogPanel.parsePeriod("вчера"));
        assertEquals(null, LogPanel.parsePeriod("0"));
        for (String p : LogPanel.PERIODS()) {
            assertEquals(true, LogPanel.parsePeriod(p) != null, p);
        }
        assertEquals("2 h 10 min", LogPanel.periodText(130 * 60_000L));
        assertEquals("1 d 6 h", LogPanel.periodText(30 * 3_600_000L));
    }

    @Test
    void aLogoutCountsDownFromTheGamesTime() {
        // the logout is a countdown: 20 s, 5 s with premium
        org.junit.jupiter.api.Assertions.assertEquals("⏱ Logging out … in 14 s",
                LogPanel.countdown("⏱ Logging out (20 s)", 6));
        org.junit.jupiter.api.Assertions.assertEquals("⏱ Logging out … in 0 s",
                LogPanel.countdown("⏱ Logging out (5 s)", 9));
    }
}
