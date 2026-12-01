package orbit.app;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import orbit.app.TrinityDaily.Watch.ShipStep;
import orbit.bot.level.LevelPlan;
import orbit.bot.level.PalladiumKit;
import orbit.config.AccountSettings;
import org.junit.jupiter.api.Test;

/**
 * The daily Trinity of a starter on the palladium stage (live 2026-12-02: ste1–ste3 and ste5 set off to x-1 on the Nostromo
 * and the empty Vengeance, ste1 as far as 4-4): never a flight on a stage ship — held still, the switch to the main ship.
 */
class TrinityStageTest {

    static final PalladiumKit.Kit KIT = PalladiumKit.bundled();

    @Test
    void aStageShipIsHeldStillUntilTheMainShipIsThere() {
        assertEquals(ShipStep.ASK, TrinityDaily.Watch.shipStep("ship_vengeance", false, 77, Long.MAX_VALUE, KIT),
                "on the Vengeance at 5-2: held, the switch asked");
        assertEquals(ShipStep.ASK, TrinityDaily.Watch.shipStep("ship_nostromo", false, 77, Long.MAX_VALUE, KIT));
        assertEquals(ShipStep.HOLD, TrinityDaily.Watch.shipStep("ship_nostromo", false, 77, 30_000, KIT),
                "asked half a minute ago: held, not asked again");
        assertEquals(ShipStep.HOLD, TrinityDaily.Watch.shipStep("ship_vengeance", false, 0, Long.MAX_VALUE, KIT),
                "the main ship not known: held all the same — never flown");
        assertEquals(ShipStep.GO, TrinityDaily.Watch.shipStep("ship_g-bastion", false, 77, 0, KIT), "on the main ship: go");
        assertEquals(ShipStep.IN_GATE, TrinityDaily.Watch.shipStep("ship_nostromo", true, 77, Long.MAX_VALUE, KIT),
                "in the arena already: no switch there");
    }

    @Test
    void theMainShipIsKnownFromTheAccountsShipsAtOnceAfterARestart() {
        List<AccountSettings.Ship> ships = List.of(new AccountSettings.Ship(1, "ship_liberator", null),
                new AccountSettings.Ship(2, "ship_nostromo", null), new AccountSettings.Ship(3, "ship_vengeance", null),
                new AccountSettings.Ship(4, "ship_g-bastion", null));
        assertEquals(4, LevelWatch.bestHangar(ships, LevelPlan.bundled(), KIT), "the G-Bastion, never the stage's ships");
        assertEquals(0, LevelWatch.bestHangar(List.of(new AccountSettings.Ship(2, "ship_nostromo", null)), LevelPlan.bundled(),
                KIT), "only stage ships: none");
    }
}
