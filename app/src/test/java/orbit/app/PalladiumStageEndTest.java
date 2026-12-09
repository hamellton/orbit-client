package orbit.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import orbit.bot.level.PalladiumKit;
import org.junit.jupiter.api.Test;

/** The palladium stage's ships in the advisor's round and the stage's end (docs/LEVELING-REVIEW.md C1, docs/LEVELING.md PD7). */
class PalladiumStageEndTest {

    private static final PalladiumKit.Kit KIT = PalladiumKit.bundled();

    @Test
    void theNostromoWithoutAGoliathIsTheAccountsOwnShipBeforeTheStage() {
        // the Nostromo is the best ship owned and flown: the round advises, buys and lays it out by the plan
        assertEquals(LevelWatch.View.OWN, LevelWatch.view("ship_nostromo", 2, 2, KIT, false));
        // while the stage holds there is no main ship to look at
        assertEquals(LevelWatch.View.SKIP, LevelWatch.view("ship_nostromo", 2, 2, KIT, true));
    }

    @Test
    void fromAStageShipTheRoundLooksAtTheMainShipBeforeDuringAndAfterTheStage() {
        // a Goliath owned (hangar 3): the advice looks at it; outside the stage the layout then asks for it
        assertEquals(LevelWatch.View.MAIN, LevelWatch.view("ship_nostromo", 2, 3, KIT, false));
        assertEquals(LevelWatch.View.MAIN, LevelWatch.view("ship_nostromo", 2, 3, KIT, true));
        assertEquals(LevelWatch.View.MAIN, LevelWatch.view("ship_vengeance", 4, 3, KIT, true));
    }

    @Test
    void anyOtherShipIsTheAccountsOwn() {
        assertEquals(LevelWatch.View.OWN, LevelWatch.view("ship_goliath", 3, 3, KIT, true));
        assertEquals(LevelWatch.View.OWN, LevelWatch.view("ship_liberator", 1, 3, KIT, false));
        assertEquals(LevelWatch.View.OWN, LevelWatch.view(null, 0, 0, KIT, false));
    }

    @Test
    void theStageEndsAtTheGreenKeysTarget() {
        assertEquals(2500, KIT.keysTarget(), "the plan's target: 50 Sunday Zeta × 50 keys");
        assertEquals(PalladiumStage.GREEN_KEYS, orbit.config.BoxCatalog.bootyKey("GREEN").code());
        assertFalse(PalladiumStage.over(2500, null, 75_000, 90_000), "keys unknown: not yet, whatever the energy");
        assertFalse(PalladiumStage.over(2500, 2499, 75_000, 90_000));
        assertTrue(PalladiumStage.over(2500, 2500, 75_000, 0));
        // no keys target: the energy target as before
        assertFalse(PalladiumStage.over(0, 5000, 75_000, 74_999));
        assertTrue(PalladiumStage.over(0, null, 75_000, 75_000));
        assertFalse(PalladiumStage.over(0, null, 0, 1_000_000), "no target at all: never");
    }
}
