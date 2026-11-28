package orbit.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.List;
import orbit.world.WorldSnapshot;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class TrinityDailyTest {

    @Test
    void theRunIsKeptForARestartAndWhatToGoBackTo(@TempDir Path dir) {
        Path f = dir.resolve("trinity-a.properties");
        assertEquals(TrinityDaily.State.NONE, TrinityDaily.load(f), "nothing yet");
        var run = new TrinityDaily.State("2026-11-29", true, "Cubikon RU1", null, "Cubikon RU1", "Galaxy Gates Trinity",
                false);
        TrinityDaily.store(f, run);
        assertEquals(run, TrinityDaily.load(f));
        var done = run.done("2026-11-29");
        TrinityDaily.store(f, done);
        assertEquals(new TrinityDaily.State("2026-11-29", false, null, null, null, null, false), TrinityDaily.load(f));
        var ready = done.withReady();
        TrinityDaily.store(f, ready);
        assertTrue(TrinityDaily.load(f).ready(), "a ready starter is kept");
        assertTrue(ready.done("2026-11-30").ready(), "the next day keeps it");
    }

    @Test
    void theDayIsOverWhenNoArenaIsFree() {
        var saturday = new WorldSnapshot.Trinity(0, List.<String[]>of(new String[] {"2", "1"}), 1, "", 0, false, 1);
        assertTrue(TrinityDaily.Watch.anyFree(saturday));
        var used = new WorldSnapshot.Trinity(0, List.<String[]>of(new String[] {"2", "0"}), 1, "", 0, false, 1);
        assertFalse(TrinityDaily.Watch.anyFree(used));
        var sundayOneLeft = new WorldSnapshot.Trinity(0,
                List.<String[]>of(new String[] {"1", "0"}, new String[] {"2", "1"}), 1, "", 0, false, 1);
        assertTrue(TrinityDaily.Watch.anyFree(sundayOneLeft), "Sunday: the other arena still free");
        assertFalse(TrinityDaily.Watch.anyFree(new WorldSnapshot.Trinity(0, List.of(), 0, "", 3, false, 1)),
                "keys alone do not count: they are not spent");
    }
}
