package orbit.app.gui.deck;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JToggleButton;
import orbit.app.gui.Theme;

/** Deck's own small parts in the program's colours (docs/DECK.md). */
final class DeckStyle {

    private DeckStyle() {
    }

    static final Color BUTTON = new Color(0x1d2633);

    /**
     * A choice of a row of choices: the chosen one plainly marked (the selection colour), never by the keyboard focus —
     * the focus ring made another choice look chosen after a tab change (seen live 2026-12-05).
     */
    static JToggleButton toggle(String text) {
        JToggleButton b = new JToggleButton(text);
        b.setFocusable(false);
        b.addItemListener(e -> mark(b));
        mark(b);
        return b;
    }

    private static void mark(JToggleButton b) {
        b.setBackground(b.isSelected() ? Theme.SELECTION : BUTTON);
        b.setForeground(b.isSelected() ? Theme.TEXT : Theme.DIM);
        b.setFont(b.getFont().deriveFont(b.isSelected() ? Font.BOLD : Font.PLAIN));
    }

    /** A config's name in a box with a clear chevron, as a closed drop-down list looks (a click opens the configs). */
    static final class ConfigButton extends JButton {
        ConfigButton() {
            setFocusable(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
            setToolTipText(orbit.app.I18n.t("Click — choose another config (the account switches at once)"));
        }

        @Override
        public Dimension getPreferredSize() {
            FontMetrics fm = getFontMetrics(getFont());
            return new Dimension(Math.min(260, fm.stringWidth(getText()) + 40), 26);
        }

        @Override
        protected void paintComponent(Graphics g) {
            paintBox((Graphics2D) g, 0, 0, getWidth(), getHeight(), getText(), getFont(), getModel().isRollover());
        }
    }

    /** The drop-down box: the field colour, the border, the name cut with «…» when long, the chevron on the right. */
    static void paintBox(Graphics2D g0, int x, int y, int w, int h, String text, Font font, boolean hover) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(hover ? new Color(0x243042) : Theme.FIELD);
        g.fillRoundRect(x, y, w - 1, h - 1, 6, 6);
        g.setColor(Theme.BORDER);
        g.drawRoundRect(x, y, w - 1, h - 1, 6, 6);
        g.setFont(font);
        FontMetrics fm = g.getFontMetrics();
        int room = w - 34;
        String shown = text;
        if (fm.stringWidth(shown) > room) {
            while (shown.length() > 1 && fm.stringWidth(shown + "…") > room) {
                shown = shown.substring(0, shown.length() - 1);
            }
            shown += "…";
        }
        g.setColor(Theme.TEXT);
        g.drawString(shown, x + 9, y + (h + fm.getAscent() - fm.getDescent()) / 2);
        // the chevron: two strokes, clearly a drop-down
        int cx = x + w - 15;
        int cy = y + h / 2 - 1;
        g.setColor(Theme.DIM);
        g.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine(cx - 4, cy - 2, cx, cy + 2);
        g.drawLine(cx, cy + 2, cx + 4, cy - 2);
        g.dispose();
    }

    /** A cell renderer piece that paints the drop-down box (the accounts table's config column). */
    static class ConfigCell extends JComponent {
        String text = "";
        Color back = Theme.FIELD;

        @Override
        protected void paintComponent(Graphics g) {
            g.setColor(back);
            g.fillRect(0, 0, getWidth(), getHeight());
            int h = Math.min(24, getHeight() - 6);
            paintBox((Graphics2D) g, 6, (getHeight() - h) / 2, getWidth() - 12, h, text, getFont(), false);
        }
    }

    /** A start or stop button big enough to hit: ▶ or ■ with the word. */
    static JButton bigButton() {
        JButton b = new JButton();
        b.setFocusable(false);
        b.setFont(b.getFont().deriveFont(Font.BOLD, 13f));
        b.putClientProperty("JComponent.minimumHeight", 28); // as wide as its words, never cut to «Оста…»
        b.setMargin(new java.awt.Insets(2, 10, 2, 10));
        return b;
    }
}
