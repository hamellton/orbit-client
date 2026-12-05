package orbit.app.gui;

import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.function.Supplier;
import javax.swing.JComponent;
import javax.swing.SwingUtilities;
import orbit.app.WorldFeed;

/**
 * One card of the account view's side panel (state, ship, target, P.E.T., quests, Skylab …) on its own, drawn by the
 * same {@link Hud} code — for a tab of Deck's big card (docs/DECK.md). It only reads the account's feed; whoever shows
 * it repaints it.
 */
final class HudCardView extends JComponent {

    private final WorldFeed feed;
    private final Supplier<String> config;
    private final ViewSettings.Block block;
    private final Hud hud;
    private int height = 80;

    HudCardView(WorldFeed feed, Supplier<String> config, ViewSettings.Block block) {
        this.feed = feed;
        this.config = config;
        this.block = block;
        this.hud = new Hud(getFont() != null ? getFont() : new javax.swing.JLabel().getFont());
        setOpaque(true);
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(200, height);
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(Hud.CARD);
        g.fillRect(0, 0, getWidth(), getHeight());
        Hud.Card card = hud.blocks(feed.snapshot(), feed, config.get()).get(block);
        int h;
        if (card == null) {
            g.setColor(Hud.DIM);
            g.drawString(orbit.app.I18n.t("nothing yet"), 10, 22);
            h = 34;
        } else {
            int w = Math.max(160, getWidth());
            card.paint(g, 0, 0, w);
            h = card.height(w);
        }
        g.dispose();
        if (h != height) {
            height = h; // the card grew or shrank: the tab's scrolling follows
            SwingUtilities.invokeLater(this::revalidate);
        }
    }

    /** The blocks a tab can show, in the side panel's order, with their names in the window's language. */
    static java.util.Map<String, String> kinds() {
        java.util.Map<String, String> out = new java.util.LinkedHashMap<>();
        for (ViewSettings.Block b : ViewSettings.Block.values()) {
            out.put(b.name(), b.label);
        }
        return out;
    }
}
