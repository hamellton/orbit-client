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
    /**
     * The card's contents read at most twice a second: the screen redraws ten times a second, and reading every side
     * panel block each time was work thrown away (docs/PLAN.md «Program load»).
     */
    static final long READ_NANOS = 500_000_000L;
    private Hud.Card card;
    private long readAt;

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
        if ((Theme.light() || Boolean.TRUE.equals(getClientProperty("deck.light"))) && getWidth() > 0 && getHeight() > 0) {
            // the light theme: the card drawn as always, then its lightness turned over (dark ground light, light
            // words dark), the hues kept — the side panel's own code and colours stay untouched for the map
            paintLight(g0, this, new java.awt.Rectangle(0, 0, getWidth(), getHeight()), this::draw);
            return;
        }
        draw((Graphics2D) g0);
    }

    /**
     * {@code painter} drawn into a picture of {@code area} at the screen's scale (sharp on a Retina screen), its
     * lightness turned over, then put on {@code g}.
     */
    static void paintLight(Graphics g, java.awt.Component c, java.awt.Rectangle area,
                           java.util.function.Consumer<Graphics2D> painter) {
        double scale = g instanceof Graphics2D g2 ? Math.max(1, g2.getTransform().getScaleX()) : 1;
        int w = (int) Math.ceil(area.width * scale);
        int h = (int) Math.ceil(area.height * scale);
        if (w <= 0 || h <= 0) {
            return;
        }
        java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(w, h, java.awt.image.BufferedImage.TYPE_INT_RGB);
        Graphics2D ig = img.createGraphics();
        ig.scale(scale, scale);
        ig.translate(-area.x, -area.y);
        ig.setClip(area);
        ig.setFont(c.getFont());
        painter.accept(ig);
        ig.dispose();
        lighten(img);
        g.drawImage(img, area.x, area.y, area.width, area.height, null);
    }

    /** Each pixel's lightness turned over, its hue and saturation kept (a dark card becomes a light one). */
    static void lighten(java.awt.image.BufferedImage img) {
        int[] px = img.getRGB(0, 0, img.getWidth(), img.getHeight(), null, 0, img.getWidth());
        float[] hsb = new float[3];
        for (int i = 0; i < px.length; i++) {
            int r = px[i] >> 16 & 0xff;
            int gr = px[i] >> 8 & 0xff;
            int b = px[i] & 0xff;
            int max = Math.max(r, Math.max(gr, b));
            int min = Math.min(r, Math.min(gr, b));
            float l = (max + min) / 510f;
            float s = max == min ? 0 : l < 0.5f ? (max - min) / (float) (max + min) : (max - min) / (510f - max - min);
            java.awt.Color.RGBtoHSB(r, gr, b, hsb);
            float nl = 1 - l;
            nl = 0.03f + nl * 0.99f; // near white ground, never pure white or black
            // back from HSL
            float q = nl < 0.5f ? nl * (1 + s) : nl + s - nl * s;
            float p = 2 * nl - q;
            float h = hsb[0];
            px[i] = 0xff000000 | Math.round(hue(p, q, h + 1f / 3) * 255) << 16 | Math.round(hue(p, q, h) * 255) << 8
                    | Math.round(hue(p, q, h - 1f / 3) * 255);
        }
        img.setRGB(0, 0, img.getWidth(), img.getHeight(), px, 0, img.getWidth());
    }

    private static float hue(float p, float q, float t) {
        if (t < 0) {
            t += 1;
        }
        if (t > 1) {
            t -= 1;
        }
        if (t < 1f / 6) {
            return p + (q - p) * 6 * t;
        }
        if (t < 0.5f) {
            return q;
        }
        if (t < 2f / 3) {
            return p + (q - p) * (2f / 3 - t) * 6;
        }
        return p;
    }

    private void draw(Graphics2D g0) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(Hud.CARD);
        g.fillRect(0, 0, getWidth(), getHeight());
        long now = System.nanoTime();
        if (readAt == 0 || now - readAt >= READ_NANOS) {
            card = hud.blocks(feed.snapshot(), feed, config.get()).get(block);
            readAt = now;
        }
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
