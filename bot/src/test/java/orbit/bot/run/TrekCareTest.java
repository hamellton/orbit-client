package orbit.bot.run;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.List;
import orbit.world.Quests;
import org.junit.jupiter.api.Test;

class TrekCareTest {

    static Quests.Quest mission(int id, int type, List<String> matches, double target, double current) {
        Quests.Condition c = new Quests.Condition(1, type, matches, target, current, true, false, true, List.of());
        return new Quests.Quest(id, List.of(Quests.DAILY), List.of(c), List.of(), 0).from(Quests.TREK);
    }

    @Test
    void theMissionsAreToldApartByTheirConditions() {
        // the day's list as the server sends it: rockets (kind 2), mines (kind 3), Permit, Permit+ (one done)
        List<Quests.Quest> day = List.of(
                mission(504006, Quests.SPEND_AMMUNITION, List.of("2", "0"), 1_500, 300),
                mission(504007, Quests.SPEND_AMMUNITION, List.of("3", "0"), 30, 7),
                mission(504011, Quests.SPEND_ITEM, List.of(TrekCare.PERMIT), 3, 1),
                mission(504010, Quests.SPEND_ITEM, List.of(TrekCare.PERMIT_PLUS), 1, 1));
        Quests.Condition mines = TrekCare.open(day, Quests.SPEND_AMMUNITION, x -> x.match(0) == TrekCare.KIND_MINES);
        assertEquals(7, mines.current(), 0.1, "the mines, not the rockets");
        Quests.Condition permit = TrekCare.open(day, Quests.SPEND_ITEM,
                x -> x.matches().contains(TrekCare.PERMIT) && !x.matches().contains(TrekCare.PERMIT_PLUS));
        assertEquals(3, permit.target(), 0.1);
        assertNull(TrekCare.open(day, Quests.SPEND_ITEM, x -> x.matches().contains(TrekCare.PERMIT_PLUS)),
                "Permit+ is done: nothing to send for it");
    }

    @Test
    void theKeysBuyTheLargestBatchTheWindowOffers() {
        assertEquals(10, TrekCare.batch(23, 2), "20 of 23 keys");
        assertEquals(5, TrekCare.batch(12, 2));
        assertEquals(1, TrekCare.batch(3, 2));
        assertEquals(0, TrekCare.batch(1, 2), "not enough for one");
        assertEquals(0, TrekCare.batch(50, -1), "the cost not told yet");
    }
}
