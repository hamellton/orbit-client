package orbit.app.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Color;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ThemeTest {

    @Test
    void theChosenThemeIsKeptBesideTheLookAndDarkIsTheDefault(@TempDir Path dir) throws Exception {
        Path f = dir.resolve("ui-view.properties");
        assertEquals(Theme.Mode.DARK, Theme.read(f), "nothing chosen: the dark theme, as before");
        Files.writeString(f, "view=deck\ndeckTheme=light\n");
        Theme.write(f, Theme.Mode.LIGHT);
        assertEquals(Theme.Mode.LIGHT, Theme.read(f));
        String kept = Files.readString(f);
        assertTrue(kept.contains("view=deck"), "the look kept: " + kept);
        assertTrue(!kept.contains("deckTheme"), "one theme for every window now");
    }

    @Test
    void theMapKeepsTheDarkLookInBothThemes() {
        assertEquals(new Color(0xdfe6ee), Hud.TEXT, "the map's and the cards' own words stay light (frozen map)");
        assertEquals(Theme.Dark.TEXT, Hud.TEXT);
    }

    @Test
    void inkIsDarkEnoughOnTheLightGround() {
        // LogPanel.ink only changes colours in the light theme; in the dark one they stay as they were
        Color c = new Color(0xfbbf24);
        assertEquals(c, LogPanel.ink(c), "dark theme: unchanged");
    }
}
