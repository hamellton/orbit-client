package orbit.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.ZonedDateTime;
import org.junit.jupiter.api.Test;

/** Zeta on Sundays for the palladium starters, by the server's day. */
class ZetaSundayTest {

    static long at(String iso) {
        return ZonedDateTime.parse(iso).toInstant().toEpochMilli();
    }

    @Test
    void theServersSundayCounts() {
        assertTrue(ZetaSunday.sunday(at("2026-12-06T00:30:00+01:00[Europe/Berlin]")));
        assertFalse(ZetaSunday.sunday(at("2026-12-05T22:30:00+00:00[UTC]")), "22:30 UTC Saturday is 23:30 in Berlin: not yet Sunday");
        assertTrue(ZetaSunday.sunday(at("2026-12-05T22:30:00+00:00[UTC]") + 3_600_000L));
    }

    @Test
    void zetaTillTheEnergyIsOutAndTheShipIsOutOfTheGate() {
        assertEquals(ZetaSunday.Want.ZETA, ZetaSunday.decide(true, false, false, false, false), "Sunday: to Zeta");
        assertEquals(ZetaSunday.Want.ZETA, ZetaSunday.decide(true, false, true, true, true), "energy out but in the gate: stay");
        assertEquals(ZetaSunday.Want.BACK, ZetaSunday.decide(true, false, true, false, true), "energy out, out of the gate: back");
        assertEquals(ZetaSunday.Want.NONE, ZetaSunday.decide(true, true, false, false, false), "done this Sunday: palladium");
        assertEquals(ZetaSunday.Want.ZETA, ZetaSunday.decide(false, false, true, true, false), "Monday in the gate: finish it");
        assertEquals(ZetaSunday.Want.BACK, ZetaSunday.decide(false, false, true, false, false), "Monday out of the gate: back");
        assertEquals(ZetaSunday.Want.NONE, ZetaSunday.decide(false, false, false, false, false));
    }

    @Test
    void theZetaConfigsAreNamedByFaction() {
        assertEquals("Leveling EIC Zeta", ZetaSunday.config(2));
        assertTrue(ZetaSunday.isZetaConfig("Leveling VRU Zeta"));
        assertFalse(ZetaSunday.isZetaConfig("Galaxy Gates Zeta INT7"));
    }

    @Test
    void theEnergyIsOutWhenTheModuleHasNothingToRunWithNoEnergyLeft() {
        assertEquals(true, ZetaSunday.energyOut("Gates ζ Zeta: nothing to spin with (energy 0, uridium 5, energy only)", 0));
        assertEquals(true, ZetaSunday.energyOut("Gates: nothing to run (not placed, not enough parts, no spins)", 0),
                "the line after «nothing to spin with», energy 0");
        assertEquals(false, ZetaSunday.energyOut("Gates: nothing to run (not placed, not enough parts, no spins)", 40),
                "a refused spin with energy left: keep building");
        assertEquals(false, ZetaSunday.energyOut("Gates: nothing to run (not placed, not enough parts, no spins)", -1),
                "energy not known yet");
        assertEquals(false, ZetaSunday.energyOut("Gates ζ Zeta: spins by 1, parts 50 of 111", 0));
        assertEquals(false, ZetaSunday.energyOut(null, 0));
    }
}
