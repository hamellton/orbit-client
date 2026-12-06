package orbit.world.maps;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PortalTypesTest {

    @Test
    void onlyThePlainPortalBetweenMapsIsOneToLogOutBy() {
        assertTrue(PortalTypes.plain(1), "type 1: between maps");
        for (int special : new int[] {0, 2, 3, 4, 54, 71, 300, 304, 306, 307}) {
            assertFalse(PortalTypes.plain(special), "type " + special + ": a gate's, Trinity's, an event's or unknown");
        }
        assertEquals("Trinity Trials", PortalTypes.gate(304));
    }
}
