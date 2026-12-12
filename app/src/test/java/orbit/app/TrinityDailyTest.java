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

    @Test
    void theSavedConfigIsSetBackOnceTheFileCanBeWritten(@TempDir Path dir) throws Exception {
        Path f = dir.resolve("accounts.json");
        var trinity = new orbit.config.AccountSettings(null).with("invented",
                new orbit.config.AccountSettings.Entry("Galaxy Gates Trinity", null));
        var w = new TrinityDaily.Watch("invented", null, null, null, null);
        w.toSetBack = new TrinityDaily.State("2026-11-29", true, "Cubikon", "Cubikon", "Cubikon", "Galaxy Gates Trinity", false);
        java.nio.file.Files.writeString(f, "{ not json"); // cannot be changed now
        w.setBack(f);
        assertTrue(w.toSetBack != null, "kept for the next try");
        trinity.save(f);
        w.setBack(f);
        assertEquals("Cubikon", orbit.config.AccountSettings.load(f).account("invented").config());
        assertTrue(w.toSetBack == null);
    }

    @Test
    void aConfigChosenByHandSinceIsKept(@TempDir Path dir) throws Exception {
        Path f = dir.resolve("accounts.json");
        new orbit.config.AccountSettings(null).with("invented", new orbit.config.AccountSettings.Entry("Palladium", null)).save(f);
        var w = new TrinityDaily.Watch("invented", null, null, null, null);
        w.toSetBack = new TrinityDaily.State("2026-11-29", true, "Cubikon", null, "Cubikon", "Galaxy Gates Trinity", false);
        w.setBack(f);
        assertEquals("Palladium", orbit.config.AccountSettings.load(f).account("invented").config());
    }
}
