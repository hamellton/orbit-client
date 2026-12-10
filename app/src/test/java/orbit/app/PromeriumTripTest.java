package orbit.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** The palladium stage's promerium trip (docs/LEVELING.md «Promerium trips»). */
class PromeriumTripTest {

    private static final long LONG_AGO = Long.MAX_VALUE;
    private static final long HOUR = 3_600_000L;

    @Test
    void lowEnginesStartATripOnlyAfterACappedTripsPause() {
        assertEquals(PromeriumTrip.Want.TRIP, PromeriumTrip.decide(false, 1_999, false, 0, LONG_AGO));
        assertEquals(PromeriumTrip.Want.TRIP, PromeriumTrip.decide(false, 0, false, 0, LONG_AGO), "empty engines");
        assertEquals(PromeriumTrip.Want.NONE, PromeriumTrip.decide(false, 2_000, false, 0, LONG_AGO));
        assertEquals(PromeriumTrip.Want.NONE, PromeriumTrip.decide(false, -1, false, 0, LONG_AGO), "the lab not read yet");
        assertEquals(PromeriumTrip.Want.NONE, PromeriumTrip.decide(false, 500, false, 0, 2 * HOUR),
                "a trip ended by its time 2 h ago: no new one yet");
        assertEquals(PromeriumTrip.Want.TRIP, PromeriumTrip.decide(false, 500, false, 0, 3 * HOUR));
    }

    @Test
    void aTripEndsWhenTheEnginesAreFilledOrItsTimeIsUpButNeverInAGate() {
        assertEquals(PromeriumTrip.Want.TRIP, PromeriumTrip.decide(true, 9_999, false, HOUR, LONG_AGO));
        assertEquals(PromeriumTrip.Want.BACK, PromeriumTrip.decide(true, 10_000, false, HOUR, LONG_AGO));
        assertEquals(PromeriumTrip.Want.BACK, PromeriumTrip.decide(true, 3_000, false, 3 * HOUR, LONG_AGO), "time is up");
        assertEquals(PromeriumTrip.Want.TRIP, PromeriumTrip.decide(true, -1, false, HOUR, LONG_AGO), "unknown: stays");
        assertEquals(PromeriumTrip.Want.TRIP, PromeriumTrip.decide(true, 20_000, true, 5 * HOUR, LONG_AGO),
                "in a gate: never left from there");
    }

    @Test
    void theTripsConfigIsTheFactionsOwn() {
        assertEquals("Leveling MMO Promerium", PromeriumTrip.config(1));
        assertEquals("Leveling EIC Promerium", PromeriumTrip.config(2));
        assertEquals("Leveling VRU Promerium", PromeriumTrip.config(3));
        assertNull(PromeriumTrip.config(0));
        assertTrue(PromeriumTrip.isTripConfig("Leveling EIC Promerium"));
        assertFalse(PromeriumTrip.isTripConfig("Leveling EIC x-7"));
        assertFalse(PromeriumTrip.isTripConfig(null));
    }

    @Test
    void theEnginesAreReadFromTheLab() {
        assertEquals(-1, PromeriumTrip.drive(null));
    }
}
