package orbit.bot.nav;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import orbit.world.maps.MapCatalog;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The way onto the pirate maps (5-1 … 5-3): each company through its own 4-5 portal, never 4-4 → 5-3. */
class PirateRouteTest {

    private static MapCatalog withLearned(Path dir) throws Exception {
        // the laptop's learned file since 2026-11-27: a «portal» on 4-4 at 273/19 to 5-3
        Path file = dir.resolve("portals-learned.json");
        Files.writeString(file, """
                {"maps": [{"id": 16, "name": "4-4", "portals": [{"x": 27300, "y": 1900, "to": "5-3", "toId": 93}]}]}
                """);
        MapCatalog c = MapCatalog.bundled();
        c.useLearned(file);
        return c;
    }

    @Test
    void from44ToTheMapNotThroughTheLearnedPortal(@TempDir Path dir) throws Exception {
        MapCatalog c = withLearned(dir);
        List<MapCatalog.Portal> route = Router.route(c, 16, 28_000, 1_300, 93, 1);
        assertFalse(route.isEmpty());
        assertFalse(route.getFirst().toId() == 93, "no jump 4-4 → 5-3");
        assertEquals(91, route.stream().filter(p -> p.toId() == 91).findFirst().orElseThrow().toId());
    }

    @Test
    void eachCompanyTakesItsOwn45PortalTo51() throws Exception {
        MapCatalog c = MapCatalog.bundled();
        // standing by the EIC portal (250/63): an MMO ship still goes to its own one at 122/133
        assertEquals(12_200, Router.route(c, 29, 25_000, 6_500, 91, 1).getFirst().x());
        assertEquals(25_000, Router.route(c, 29, 12_200, 13_000, 91, 2).getFirst().x());
        assertEquals(6_300, Router.route(c, 29, 12_200, 13_000, 91, 2).getFirst().y());
        assertEquals(20_700, Router.route(c, 29, 25_000, 6_500, 91, 3).getFirst().y());
    }

    @Test
    void from53To52GoesOutThrough44(@TempDir Path dir) throws Exception {
        // the laptop's learned file had a «portal» 5-3 → 5-2 at 382/66 too: refused, 5-2 then taken as closed
        Path file = dir.resolve("portals-learned.json");
        Files.writeString(file, """
                {"maps": [{"id": 93, "name": "5-3", "portals": [{"x": 38200, "y": 6600, "to": "5-2", "toId": 92}]}]}
                """);
        MapCatalog c = MapCatalog.bundled();
        c.useLearned(file);
        assertEquals(16, Router.route(c, 93, 38_000, 6_600, 92, 2).getFirst().toId(), "out by 4-4");
    }
}
