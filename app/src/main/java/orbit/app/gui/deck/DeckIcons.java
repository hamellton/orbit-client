package orbit.app.gui.deck;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import javax.swing.Icon;
import javax.swing.JButton;

/**
 * Deck's button pictures, drawn as shapes (sharp at any screen scale), as the old iBot's buttons had pictures instead of
 * words: the word goes to the tooltip.
 */
public final class DeckIcons {

    private DeckIcons() {
    }

    enum Kind {
        PLAY, PAUSE, STOP, PLAY_ALL, STOP_ALL, ADD, WARN, MORE, MENU, GROUPS, AZ, FILTER, LIST, GEAR
    }

    /** A picture of {@code kind}, {@code size} px, in the button's text colour (greyed when the button is off). */
    record Picture(Kind kind, int size, Color color) implements Icon {
        @Override
        public void paintIcon(Component c, Graphics g0, int x, int y) {
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color fg = color != null ? color : c.getForeground();
            if (!c.isEnabled()) {
                fg = new Color(fg.getRed(), fg.getGreen(), fg.getBlue(), 90);
            }
            g.setColor(fg);
            g.translate(x, y);
            int s = size;
            switch (kind) {
                case PLAY -> g.fill(triangle(s * 0.22, s * 0.12, s * 0.82, s));
                case PAUSE -> {
                    g.fillRoundRect((int) (s * 0.2), (int) (s * 0.14), (int) (s * 0.22), (int) (s * 0.72), 2, 2);
                    g.fillRoundRect((int) (s * 0.58), (int) (s * 0.14), (int) (s * 0.22), (int) (s * 0.72), 2, 2);
                }
                case STOP -> g.fillRoundRect((int) (s * 0.18), (int) (s * 0.18), (int) (s * 0.64), (int) (s * 0.64), 3, 3);
                case PLAY_ALL -> {
                    g.fill(triangle(s * 0.02, s * 0.14, s * 0.5, s));
                    g.fill(triangle(s * 0.46, s * 0.14, s * 0.94, s));
                }
                case STOP_ALL -> {
                    g.fillRoundRect(0, (int) (s * 0.24), (int) (s * 0.44), (int) (s * 0.52), 2, 2);
                    g.fillRoundRect((int) (s * 0.54), (int) (s * 0.24), (int) (s * 0.44), (int) (s * 0.52), 2, 2);
                }
                case ADD -> {
                    g.setStroke(new BasicStroke(Math.max(2f, s / 7f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g.drawLine(s / 2, (int) (s * 0.15), s / 2, (int) (s * 0.85));
                    g.drawLine((int) (s * 0.15), s / 2, (int) (s * 0.85), s / 2);
                }
                case WARN -> {
                    Path2D p = new Path2D.Double();
                    p.moveTo(s * 0.5, s * 0.06);
                    p.lineTo(s * 0.96, s * 0.9);
                    p.lineTo(s * 0.04, s * 0.9);
                    p.closePath();
                    g.fill(p);
                    g.setColor(c.getBackground() != null ? c.getBackground() : Color.BLACK);
                    g.fillRect((int) (s * 0.45), (int) (s * 0.34), Math.max(2, (int) (s * 0.1)), (int) (s * 0.3));
                    g.fillRect((int) (s * 0.45), (int) (s * 0.7), Math.max(2, (int) (s * 0.1)), Math.max(2, (int) (s * 0.1)));
                }
                case MORE -> {
                    int d = Math.max(3, s / 5);
                    for (int i = 0; i < 3; i++) {
                        g.fillOval((int) (s * 0.1 + i * s * 0.33), s / 2 - d / 2, d, d);
                    }
                }
                case GROUPS -> {
                    // three stacked cards: the accounts by their groups
                    int w = (int) (s * 0.62);
                    int h = Math.max(3, (int) (s * 0.2));
                    for (int i = 0; i < 3; i++) {
                        g.fillRoundRect((int) (s * 0.06 + i * s * 0.16), (int) (s * 0.12 + i * s * 0.28), w, h, 3, 3);
                    }
                }
                case AZ -> {
                    g.setFont(c.getFont().deriveFont(java.awt.Font.BOLD, s * 0.62f));
                    java.awt.FontMetrics fm = g.getFontMetrics();
                    g.drawString("A", 0, (int) (s * 0.62));
                    g.drawString("Z", s - fm.stringWidth("Z"), s);
                }
                case FILTER -> {
                    Path2D p = new Path2D.Double();
                    p.moveTo(s * 0.06, s * 0.14);
                    p.lineTo(s * 0.94, s * 0.14);
                    p.lineTo(s * 0.58, s * 0.52);
                    p.lineTo(s * 0.58, s * 0.9);
                    p.lineTo(s * 0.42, s * 0.8);
                    p.lineTo(s * 0.42, s * 0.52);
                    p.closePath();
                    g.fill(p);
                }
                case LIST -> {
                    // a list in its own order: a dot and a line, three times
                    int h = Math.max(2, s / 8);
                    int d = Math.max(3, s / 5);
                    for (int i = 0; i < 3; i++) {
                        int ly = (int) (s * 0.18 + i * s * 0.3);
                        g.fillOval((int) (s * 0.06), ly - d / 2 + h / 2, d, d);
                        g.fillRoundRect((int) (s * 0.34), ly, (int) (s * 0.6), h, 2, 2);
                    }
                }
                case GEAR -> {
                    // eight teeth round a ring with a hole: the settings
                    double cx = s / 2.0;
                    double r = s * 0.31;
                    java.awt.geom.Area a = new java.awt.geom.Area(new java.awt.geom.Ellipse2D.Double(cx - r, cx - r, 2 * r, 2 * r));
                    double tw = s * 0.18;
                    for (int i = 0; i < 8; i++) {
                        java.awt.geom.AffineTransform t = java.awt.geom.AffineTransform.getRotateInstance(Math.PI / 4 * i, cx, cx);
                        a.add(new java.awt.geom.Area(t.createTransformedShape(
                                new java.awt.geom.RoundRectangle2D.Double(cx - tw / 2, s * 0.02, tw, s * 0.3, 2, 2))));
                    }
                    double h = r * 0.48;
                    a.subtract(new java.awt.geom.Area(new java.awt.geom.Ellipse2D.Double(cx - h, cx - h, 2 * h, 2 * h)));
                    g.fill(a);
                }
                case MENU -> {
                    int h = Math.max(2, s / 8);
                    for (int i = 0; i < 3; i++) {
                        g.fillRoundRect((int) (s * 0.12), (int) (s * 0.2 + i * s * 0.28), (int) (s * 0.76), h, 2, 2);
                    }
                }
                default -> {
                }
            }
            g.dispose();
        }

        private static Path2D triangle(double x0, double y0, double x1, double s) {
            Path2D p = new Path2D.Double();
            p.moveTo(x0, y0);
            p.lineTo(x1, s / 2.0);
            p.lineTo(x0, s - y0);
            p.closePath();
            return p;
        }

        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size;
        }
    }

    static Icon icon(Kind kind, int size) {
        return new Picture(kind, size, null);
    }

    static Icon icon(Kind kind, int size, Color color) {
        return new Picture(kind, size, color);
    }

    /** The gear that opens the settings (language, look, theme, updates), the same in every look's bar. */
    public static JButton gear(String tip, Runnable action) {
        return button(Kind.GEAR, tip, action);
    }

    /** A square picture button with its word as the tooltip. */
    static JButton button(Kind kind, String tip, Runnable action) {
        JButton b = new JButton(icon(kind, 14));
        b.setToolTipText(tip);
        b.setFocusable(false);
        b.putClientProperty("JComponent.minimumHeight", 28);
        b.putClientProperty("JComponent.minimumWidth", 32);
        b.setMargin(new java.awt.Insets(4, 8, 4, 8));
        b.addActionListener(e -> action.run());
        return b;
    }

}
