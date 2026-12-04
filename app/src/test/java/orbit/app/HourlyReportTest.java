package orbit.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;

class HourlyReportTest {

    private static final ZoneId Z = ZoneOffset.UTC;

    private static long at(int h, int m) {
        return LocalDateTime.of(2026, 11, 12, h, m).atZone(Z).toInstant().toEpochMilli();
    }

    private static HourlyReport.Totals totals(double uri, int kills, int pall, int repairs, int deaths) {
        return new HourlyReport.Totals(uri, 0, 0, 0, kills, 0, repairs, deaths, Map.of("Palladium", pall), Map.of());
    }

    @Test
    void oneLineAnHourOnTheClock() {
        AtomicReference<HourlyReport.Totals> now = new AtomicReference<>(totals(100, 0, 0, 0, 0));
        HourlyReport r = new HourlyReport(now::get, at(13, 20), Z);
        long t = at(13, 20);
        String line = null;
        while (line == null && t < at(15, 0)) {
            t += 1_000;
            if (t == at(13, 50)) {
                now.set(totals(1_300, 45, 540, 22, 1));
            }
            line = r.tick(t, true);
        }
        assertEquals(at(14, 0), t);
        assertEquals("Summary 13:20–14:00 · in game all 40 min · uridium +1 200 · NPC 45 · picked up: Palladium 540"
                + " · repairs 22 · deaths 1 ⚠", line);
        // an hour mostly out of the game
        for (t += 1_000; t <= at(15, 0); t += 1_000) {
            line = r.tick(t, t < at(14, 10));
            if (t < at(15, 0)) {
                assertNull(line);
            }
        }
        assertEquals("Summary 14:00–15:00 · in game 10 of 60 min · repairs 0 · deaths 0", line);
    }

    @Test
    void aShortFirstHourJoinsTheNext() {
        HourlyReport r = new HourlyReport(() -> HourlyReport.Totals.NONE, at(13, 55), Z);
        assertNull(r.tick(at(14, 0), false));
        assertEquals("Summary 13:55–15:00 · not in game", r.tick(at(15, 0), false));
    }

    @Test
    void aCounterStartedAnewCountsWhole() {
        AtomicReference<HourlyReport.Totals> now = new AtomicReference<>(totals(5_000, 0, 0, 0, 0));
        HourlyReport r = new HourlyReport(now::get, at(13, 0), Z);
        now.set(totals(300, 0, 0, 0, 0)); // a new session: the rewards start from 0
        String line = null;
        for (long t = at(13, 0) + 1_000; t <= at(14, 0); t += 1_000) {
            line = r.tick(t, true);
        }
        assertEquals("Summary 13:00–14:00 · in game the whole hour · uridium +300 · repairs 0 · deaths 0", line);
    }

    @Test
    void resourcesInTheHoldApartFromTheBoxes() {
        HourlyReport r = new HourlyReport(() -> HourlyReport.Totals.NONE, at(13, 0), Z);
        HourlyReport.Totals b = new HourlyReport.Totals(0, 0, 0, 0, 3, 0, 0, 0, Map.of("Scrapium", 9),
                Map.of("resource_collectable_scrapium", 7.0, "log_disk", 2.0));
        String line = r.text(at(13, 0), at(14, 0), HourlyReport.Totals.NONE, b, 3_600_000);
        assertEquals("Summary 13:00–14:00 · in game the whole hour · NPC 3 · picked up: Scrapium 9 · Log disks +2"
                + " · in cargo: Scrapium +7 · repairs 0 · deaths 0", line);
    }

    @Test
    void theAmmunitionFiredIsToldMostFirst() {
        var a = new HourlyReport.Totals(0, 0, 0, 0, 0, 0, 0, 0, Map.of(), Map.of(), 0, 0,
                Map.of("ammunition_laser_ucb-100", 1_000.0, "ammunition_laser_sab-50", 50.0), Map.of());
        var b = new HourlyReport.Totals(0, 0, 0, 0, 0, 0, 0, 0, Map.of(), Map.of(), 0, 0,
                Map.of("ammunition_laser_ucb-100", 31_000.0, "ammunition_laser_sab-50", 50.0,
                        "ammunition_laser_mcb-25", 2_500.0), Map.of());
        assertEquals("UCB-100 30 000, MCB-25 2 500", HourlyReport.burnt(a.ammo(), b.ammo()));
        assertNull(HourlyReport.burnt(a.ammo(), a.ammo()));
        HourlyReport r = new HourlyReport(() -> a, at(13, 0), Z);
        assertEquals("Summary 13:00–14:00 · in game the whole hour · burned: UCB-100 30 000, MCB-25 2 500 · repairs 0 · deaths 0",
                r.text(at(13, 0), at(14, 0), a, b, 3_600_000));
    }
}
