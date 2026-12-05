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

    @Test
    void theGripShrinksTheMapForTheLogAndNeverMovesTheCard() {
        javax.swing.JPanel screen = new javax.swing.JPanel();
        javax.swing.JPanel map = new javax.swing.JPanel();
        javax.swing.JPanel card = new javax.swing.JPanel();
        javax.swing.JPanel log = new javax.swing.JPanel();
        javax.swing.JPanel grip = new javax.swing.JPanel();
        for (javax.swing.JPanel c : new javax.swing.JPanel[] {map, card, log, grip}) {
            screen.add(c);
        }
        TilesPage.ScreenLayout layout = new TilesPage.ScreenLayout(map, card, log, grip);
        screen.setLayout(layout);
        screen.setSize(1240, 500);
        double was = TilesPage.ScreenLayout.mapShare;
        try {
            TilesPage.ScreenLayout.mapShare = -1;
            screen.doLayout();
            Rectangle cardAuto = card.getBounds();
            int mapAuto = map.getHeight();
            TilesPage.ScreenLayout.mapShare = 0.5;
            screen.doLayout();
            assertEquals(cardAuto, card.getBounds(), "the card's column stays");
            assertTrue(map.getHeight() < mapAuto && map.getHeight() <= 250, "the map smaller");
            assertEquals(700 / 436.0, map.getWidth() / (double) map.getHeight(), 0.02, "in its shape");
            assertTrue(log.isVisible() && log.getHeight() >= 200, "the log higher");
            assertTrue(grip.isVisible() && grip.getY() == map.getHeight(), "the grip under the map");
        } finally {
            TilesPage.ScreenLayout.mapShare = was;
        }
    }
}
