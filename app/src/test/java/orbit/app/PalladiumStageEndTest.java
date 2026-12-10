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
        assertEquals(PalladiumStage.GREEN_KEYS, orbit.config.BoxCatalog.bootyKey("GREEN").code());
        assertFalse(PalladiumStage.over(2500, null, 75_000, 90_000), "keys unknown: not yet, whatever the energy");
        assertFalse(PalladiumStage.over(2500, 2499, 75_000, 90_000));
        assertTrue(PalladiumStage.over(2500, 2500, 75_000, 0));
        // no keys target: the energy target as before
        assertFalse(PalladiumStage.over(0, 5000, 75_000, 74_999));
        assertTrue(PalladiumStage.over(0, null, 75_000, 75_000));
        assertFalse(PalladiumStage.over(0, null, 0, 1_000_000), "no target at all: never");
    }

    @Test
    void theAccountItselfSaysWhetherTheStageIsWanted() {
        assertEquals(75, KIT.keysPerLaser());
        assertEquals(35, KIT.prometheusTarget());
        assertEquals(3625, KIT.keysTarget(), "35 lasers × 75 keys and 1 000 kept");
        assertEquals(null, PalladiumKit.wanted(KIT, null, 0), "keys not told yet: nothing decided");
        assertTrue(PalladiumKit.wanted(KIT, 0, 0), "a new account");
        assertTrue(PalladiumKit.wanted(KIT, 3624, 0));
        assertFalse(PalladiumKit.wanted(KIT, 3625, 0), "the target held: passed, on any computer");
        // ten lasers made of 750 keys: the sum stays, the account does not go back to the palladium
        assertFalse(PalladiumKit.wanted(KIT, 2875, 10));
        // keys spent on other than lasers: wanted again
        assertTrue(PalladiumKit.wanted(KIT, 2000, 10));
        // two lasers from elsewhere (a mission): 150 keys fewer to collect
        assertFalse(PalladiumKit.wanted(KIT, 3475, 2));
        // all 35 owned: only the reserve is kept
        assertFalse(PalladiumKit.wanted(KIT, 1000, 35));
        assertTrue(PalladiumKit.wanted(KIT, 999, 35), "the reserve spent: wanted again");
        assertFalse(PalladiumKit.wanted(KIT, 1000, 40), "more lasers than the set count as the set");
    }

    @Test
    void aStageStateFollowsTheAccountAndNotTheFile() throws Exception {
        String account = "test-settle@xx0";
        java.nio.file.Path file = PalladiumStage.file(account);
        try {
            PalladiumStage.settle(account, false, false, 2, 4, "ship_vengeance", "test", c -> { });
            assertEquals(PalladiumStage.Phase.DONE, PalladiumStage.phase(account), "not wanted: passed, never sent to 5-2");
            PalladiumStage.settle(account, null, false, 2, 4, "ship_vengeance", "test", c -> { });
            assertEquals(PalladiumStage.Phase.DONE, PalladiumStage.phase(account), "unknown: as it was");
            PalladiumStage.settle(account, true, false, 2, 4, "ship_vengeance", "test", c -> { });
            assertEquals(PalladiumStage.Phase.NONE, PalladiumStage.phase(account), "wanted again: the round starts it when ready");
        } finally {
            java.nio.file.Files.deleteIfExists(file);
        }
    }
}
