package orbit.app.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.concurrent.atomic.AtomicLong;
import orbit.app.WorldFeed;
import orbit.protocol.gen.ShipInitializationCommand;
import org.junit.jupiter.api.Test;

/** The status colours (docs/UI.md «Status colours»): green works, yellow connection, grey by plan, red needs a look. */
class AccountStatusTest {
    private static final long SECOND = 1_000_000_000L;

    private static WorldFeed inGame(AtomicLong clock) {
        WorldFeed feed = new WorldFeed("bot, test", "test");
        feed.setClock(clock::get);
        ShipInitializationCommand ship = new ShipInitializationCommand();
        ship.userId = 1;
        ship.userName = "pilot";
        ship.mapId = 1;
        ship.hitPoints = 100;
        ship.hitMax = 100;
        feed.onPacket(ship, clock.get());
        return feed;
    }

    @Test
    void aDestroyedShipIsPartOfTheGame() {
        AtomicLong clock = new AtomicLong(100 * SECOND);
        WorldFeed feed = inGame(clock);
        assertEquals(AccountStatus.ONLINE, AccountStatus.of(feed));
        assertEquals(AccountStatus.Colors.GOOD, AccountStatus.DEAD.color, "destroyed: green, the bot repairs");
        assertEquals(AccountStatus.Colors.GOOD, AccountStatus.FIGHT.color);
    }

    @Test
    void outOfTheGameOnTheWayIsGreenTillItIsStuck() {
        AtomicLong clock = new AtomicLong(100 * SECOND);
        WorldFeed feed = inGame(clock);
        feed.stopped(); // out, as at a ship change's logout …
        feed.setAway(null); // … with no reason told: on the way in again
        assertEquals(AccountStatus.STARTING, AccountStatus.of(feed));
        clock.addAndGet(4 * 60 * SECOND);
        assertEquals(AccountStatus.STARTING, AccountStatus.of(feed), "a ship change of 4 min: still on the way");
        clock.addAndGet(2 * 60 * SECOND);
        assertEquals(AccountStatus.STUCK, AccountStatus.of(feed), "over 5 min with no reason: stuck");
        assertEquals(AccountStatus.Colors.BAD, AccountStatus.STUCK.color);
    }

    @Test
    void theReasonToldGivesTheColour() {
        AtomicLong clock = new AtomicLong(100 * SECOND);
        WorldFeed feed = inGame(clock);
        feed.stopped();
        assertEquals(AccountStatus.OFFLINE, AccountStatus.of(feed), "stopped: grey");
        feed.setAway(WorldFeed.Away.STARTING);
        clock.addAndGet(10 * 60 * SECOND);
        assertEquals(AccountStatus.STARTING, AccountStatus.of(feed), "the login queue never turns red");
        feed.setAway(WorldFeed.Away.PLANNED);
        assertEquals(AccountStatus.OFFLINE, AccountStatus.of(feed), "a break: grey");
        feed.setAway(WorldFeed.Away.RETRY);
        assertEquals(AccountStatus.LINK_LOST, AccountStatus.of(feed), "a login tried again: yellow");
        feed.setAway(WorldFeed.Away.PROBLEM);
        assertEquals(AccountStatus.PROBLEM, AccountStatus.of(feed), "an error in its config: red");
        feed.setAway(null);
        feed.setLinkLost(true);
        assertEquals(AccountStatus.LINK_LOST, AccountStatus.of(feed), "no connection: yellow");
    }
}
