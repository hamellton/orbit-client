package orbit.app.gui;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

class LeanModeTest {

    @Test
    void theLightModeIsKeptForTheNextStartAndOffByDefault() throws Exception {
        Path file = Files.createTempFile("ui", ".properties");
        Files.delete(file);
        ViewSettings v = ViewSettings.load(file);
        assertFalse(v.lean(), "off by default");
        v.setLean(true);
        assertTrue(ViewSettings.load(file).lean(), "kept");
        v.setLean(false);
        assertFalse(ViewSettings.load(file).lean());
        Files.deleteIfExists(file);
    }

    @Test
    void theOverviewsSmallMapsAreDrawnLessOftenThanAnAccountsOwn() {
        assertTrue(ViewSettings.OVERVIEW_MS >= 200, "at most 5 times a second");
    }
}
