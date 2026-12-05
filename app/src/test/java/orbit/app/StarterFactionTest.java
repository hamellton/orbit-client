package orbit.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

class StarterFactionTest {

    @Test
    void anotherFactionsStarterConfigBecomesTheSameOfItsOwn() {
        assertEquals("Leveling EIC x-2", LevelWatch.ownFactionConfig("Leveling MMO x-2", 2));
        assertEquals("Leveling VRU Quests", LevelWatch.ownFactionConfig("Leveling EIC Quests", 3));
        assertNull(LevelWatch.ownFactionConfig("Leveling EIC x-2", 2), "its own");
        assertNull(LevelWatch.ownFactionConfig("Leveling Trinity", 1), "of every faction");
        assertNull(LevelWatch.ownFactionConfig("Leveling MMO x-2", 0), "faction unknown");
        assertNull(LevelWatch.ownFactionConfig("Palladium", 1));
        // every config it would switch to is in the program
        for (String tag : new String[] {"MMO", "EIC", "VRU"}) {
            for (String kind : new String[] {"Quests", "x-1", "x-2", "x-3", "x-6", "x-7", "Zeta"}) {
                for (int f = 1; f <= 3; f++) {
                    String to = LevelWatch.ownFactionConfig("Leveling " + tag + " " + kind, f);
                    if (to != null) {
                        org.junit.jupiter.api.Assertions.assertTrue(orbit.config.ConfigStore.openDefault().exists(to), to);
                    }
                }
            }
        }
    }

    @Test
    void aFactionSeenIsKept() {
        String acc = "test-faction-" + System.nanoTime();
        assertEquals(0, AccountFactions.of(acc));
        AccountFactions.remember(acc, 2);
        assertEquals(2, AccountFactions.of(acc));
        AccountFactions.remember(acc, 9);
        assertEquals(2, AccountFactions.of(acc), "no such faction: kept");
    }
}
