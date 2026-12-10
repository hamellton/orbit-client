package orbit.app;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** A config changed not by the leveling watch gets a round soon. */
class LevelWatchChangeTest {

    @Test
    void aConfigPickedByHandIsLookedAt() {
        assertTrue(LevelWatch.changedElsewhere("Leveling MMO Quests", "Leveling Palladium", "Leveling Palladium", false));
    }

    @Test
    void theWatchsOwnSwitchIsNot() {
        // the round asked it; the played config caught up only after the round
        assertFalse(LevelWatch.changedElsewhere("Leveling MMO x-7", "Leveling MMO Quests", "Leveling MMO x-7", false));
        assertFalse(LevelWatch.changedElsewhere("Leveling MMO x-7", "Leveling MMO x-7", null, false));
        assertFalse(LevelWatch.changedElsewhere(null, "Leveling MMO x-7", null, false));
    }

    @Test
    void theTrinityRunIsLeftAlone() {
        assertFalse(LevelWatch.changedElsewhere("Leveling Trinity", "Leveling Palladium", "Leveling Palladium", true));
        // back from it: looked at
        assertTrue(LevelWatch.changedElsewhere("Leveling MMO Quests", "Leveling Trinity", "Leveling Palladium", false));
    }
}
