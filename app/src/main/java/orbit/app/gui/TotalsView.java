package orbit.app.gui;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JTabbedPane;
import javax.swing.Timer;
import orbit.app.WorldFeed;

/**
 * The account's totals as the «Totals» window shows them — income and activity, picked up, loot, usage, NPC, gates, each
 * for the session, per hour and today — in a panel of its own, for the «Totals» tab of Deck's big card (docs/DECK.md).
 * The categories are tabs, or in the narrow iBot window one drop-down selector (user's wish 2026-12-05). Filled anew
 * once a second while it lives; {@link #dispose} stops that.
 */
final class TotalsView extends JPanel {

    private final Timer timer;

    TotalsView(WorldFeed feed) {
        this(feed, true); // the selector in every card (user's wish 2026-12-05); the «Totals» window keeps its tabs
    }

    TotalsView(WorldFeed feed, boolean selector) {
        super(new BorderLayout());
        InfoWindows.Totals t = InfoWindows.totalsParts(feed);
        JPanel top = new JPanel(new BorderLayout(0, 4));
        top.setOpaque(false);
        top.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        t.note().setForeground(Theme.DIM);
        top.add(t.note(), BorderLayout.SOUTH);
        if (selector) {
            // the tabs' pages under one selector: six tabs in rows took half of the narrow card
            JTabbedPane tabs = t.tabs();
            CardLayout cards = new CardLayout();
            JPanel pages = new JPanel(cards);
            List<String> names = new ArrayList<>();
            while (tabs.getTabCount() > 0) {
                String name = tabs.getTitleAt(0);
                Component page = tabs.getComponentAt(0);
                tabs.removeTabAt(0);
                names.add(name);
                pages.add(page, name);
            }
            Selector pick = new Selector(names, name -> cards.show(pages, name));
            top.add(pick, BorderLayout.NORTH);
            add(pages, BorderLayout.CENTER);
        } else {
            t.tabs().setTabLayoutPolicy(JTabbedPane.WRAP_TAB_LAYOUT); // in rows, as the card's own tabs
            add(t.tabs(), BorderLayout.CENTER);
        }
        add(top, BorderLayout.NORTH);
        t.refresh().run();
        timer = new Timer(1_000, e -> t.refresh().run());
        timer.start();
    }

    void dispose() {
        timer.stop();
    }

    /**
     * A drop-down of the categories drawn in the theme: a rounded box with «Totals ·» dimmed, the chosen category bold,
     * its number of all and a chevron; a click opens the list with the chosen one marked.
     */
    static final class Selector extends JButton {
        private final List<String> names;
        private final java.util.function.Consumer<String> onPick;
        private int chosen;

        Selector(List<String> names, java.util.function.Consumer<String> onPick) {
            this.names = names;
            this.onPick = onPick;
            setFocusable(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
            setToolTipText(orbit.app.I18n.t("Choose what to show"));
            addActionListener(e -> menu());
            addMouseWheelListener(e -> pick(Math.floorMod(chosen + (e.getWheelRotation() > 0 ? 1 : -1), names.size())));
        }

        String chosen() {
            return names.isEmpty() ? "" : names.get(chosen);
        }

        void pick(int i) {
            if (i < 0 || i >= names.size()) {
                return;
            }
            chosen = i;
            onPick.accept(names.get(i));
            repaint();
        }

        private void menu() {
            JPopupMenu m = new JPopupMenu();
            m.putClientProperty("FlatLaf.style", "background: " + Theme.hex(Theme.MENU) + "; borderColor: "
                    + Theme.hex(Theme.CONTROL_BORDER));
            for (int i = 0; i < names.size(); i++) {
                int at = i;
                JMenuItem it = new JMenuItem(names.get(i));
                it.setPreferredSize(new Dimension(getWidth() - 2, 30));
                if (i == chosen) {
                    it.setFont(it.getFont().deriveFont(Font.BOLD));
                    it.setIcon(new Check(Theme.ACCENT));
                } else {
                    it.setIcon(new Check(null));
                }
                it.putClientProperty("FlatLaf.style", "background: " + Theme.hex(Theme.MENU) + "; foreground: "
                        + Theme.hex(Theme.TEXT) + "; selectionBackground: " + Theme.hex(Theme.SELECTION)
                        + "; selectionForeground: " + Theme.hex(Theme.TEXT));
                it.addActionListener(e -> pick(at));
                m.add(it);
            }
            m.show(this, 0, getHeight() + 2);
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(200, 34);
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            boolean hover = getModel().isRollover();
            g.setColor(hover ? (Theme.light() ? new Color(0xeef3f9) : new Color(0x1f2937)) : Theme.FIELD);
            g.fillRoundRect(0, 0, w - 1, h - 1, 10, 10);
            g.setColor(hover ? Theme.ACCENT : Theme.CONTROL_BORDER);
            g.drawRoundRect(0, 0, w - 1, h - 1, 10, 10);
            // the accent stripe on the left: the selector's mark
            g.setColor(Theme.ACCENT);
            g.fillRoundRect(6, 8, 3, h - 16, 3, 3);
            Font plain = getFont();
            Font bold = plain.deriveFont(Font.BOLD);
            FontMetrics fp = g.getFontMetrics(plain);
            FontMetrics fb = g.getFontMetrics(bold);
            int base = (h + fp.getAscent() - fp.getDescent()) / 2;
            String lead = orbit.app.I18n.t("Totals") + "  ·  ";
            String count = names.isEmpty() ? "" : (chosen + 1) + "/" + names.size();
            int x = 16;
            g.setFont(plain);
            g.setColor(Theme.DIM);
            g.drawString(lead, x, base);
            x += fp.stringWidth(lead);
            int room = w - x - 30 - fp.stringWidth(count) - 10;
            String shown = chosen();
            if (fb.stringWidth(shown) > room) {
                while (shown.length() > 1 && fb.stringWidth(shown + "…") > room) {
                    shown = shown.substring(0, shown.length() - 1);
                }
                shown += "…";
            }
            g.setFont(bold);
            g.setColor(Theme.TEXT);
            g.drawString(shown, x, base);
            g.setFont(plain);
            g.setColor(Theme.DIM);
            g.drawString(count, w - 30 - fp.stringWidth(count), base);
            int cx = w - 15;
            int cy = h / 2 - 1;
            g.setColor(hover ? Theme.ACCENT : Theme.DIM);
            g.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.drawLine(cx - 4, cy - 2, cx, cy + 2);
            g.drawLine(cx, cy + 2, cx + 4, cy - 2);
            g.dispose();
        }
    }

    /** A tick for the chosen item of the list (empty room for the others, so the words stand in one line). */
    private record Check(Color color) implements javax.swing.Icon {
        @Override
        public void paintIcon(Component c, Graphics g0, int x, int y) {
            if (color == null) {
                return;
            }
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(color);
            g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.drawLine(x + 2, y + 7, x + 5, y + 10);
            g.drawLine(x + 5, y + 10, x + 11, y + 3);
            g.dispose();
        }

        @Override
        public int getIconWidth() {
            return 14;
        }

        @Override
        public int getIconHeight() {
            return 14;
        }
    }
}
