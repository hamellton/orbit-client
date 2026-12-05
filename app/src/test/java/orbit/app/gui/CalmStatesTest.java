package orbit.app.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import orbit.app.WorldFeed;
import org.junit.jupiter.api.Test;

class CalmStatesTest {

    @Test
    void inCombatIsOrdinaryWorkNotAnAlarm() {
        assertEquals(AccountStatus.ONLINE.color, AccountStatus.FIGHT.color);
    }

    @Test
    void aPlannedEndIsCleanALostOneIsNot() {
        WorldFeed feed = new WorldFeed("bot", "calm");
        feed.newSession();
        assertFalse(feed.endedCleanly(), "the session ended without a logout or the bot's own end: a problem");
        feed.endedByItself();
        assertTrue(feed.endedCleanly(), "the bot ended it itself");
        feed.newSession();
        assertFalse(feed.endedCleanly(), "a new session forgets it");
        feed.stopped();
        assertTrue(feed.endedCleanly(), "stopped: logged out");
    }
}
