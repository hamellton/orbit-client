package orbit.app.gui.deck;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Rectangle;
import org.junit.jupiter.api.Test;

class ScreenLayoutTest {

    @Test
    void everySizeGivesTheMapItsShapeAndTheCardTheRestWithoutOverlap() {
        for (int w = 300; w <= 3840; w += 37) {
            for (int h = 300; h <= 2160; h += 41) {
                int[] p = TilesPage.ScreenLayout.place(w, h);
                Rectangle map = new Rectangle(p[0], p[1], p[2], p[3]);
                Rectangle card = new Rectangle(p[4], p[5], p[6], p[7]);
                String at = w + "×" + h + " map " + map + " card " + card;
                assertTrue(new Rectangle(0, 0, w, h).contains(map) || map.isEmpty(), at);
                assertTrue(new Rectangle(0, 0, w, h).contains(card), at);
                assertTrue(!map.intersects(card), at);
                if (map.width > 0) {
                    assertEquals(700 / 436.0, map.width / (double) map.height, 0.02, at);
                }
                if (p[8] == 1) {
                    assertTrue(card.width >= TilesPage.ScreenLayout.CARD_MIN && card.height == h, at);
                } else {
                    assertEquals(w, card.width, at);
                    assertTrue(card.height >= Math.min(h, TilesPage.ScreenLayout.CARD_MIN_HEIGHT), at);
                }
            }
        }
    }

    @Test
    void aWideWindowPutsTheCardBesideATallOneUnder() {
        assertEquals(1, TilesPage.ScreenLayout.place(1800, 1000)[8], "a laptop's full screen: beside");
        assertEquals(1, TilesPage.ScreenLayout.place(1200, 700)[8]);
        assertEquals(0, TilesPage.ScreenLayout.place(430, 800)[8], "the iBot window: under");
        assertEquals(0, TilesPage.ScreenLayout.place(800, 1300)[8], "tall: under");
    }
}
