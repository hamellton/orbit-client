package orbit.app.gui.deck;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Predicate;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.ScrollPaneConstants;
import javax.swing.Timer;

/**
 * The tabs' header of the manager in every look (docs/UI.md «Tabs»), over a {@link JTabbedPane} whose own tab area is
 * hidden ({@link NoAreaUI}):
 * <ul>
 *   <li>a big window: the leading tabs («Accounts», «All», the groups) stay at the left, the accounts' tabs follow in one
 *       row that scrolls (the wheel, «to the start», «to the end»), the selected one kept in sight;</li>
 *   <li>a window narrower than {@link #SMALL_WIDTH}, or the iBot window always: one selector — the tab's dot and name,
 *       «i / n», a list of every tab on a click, the wheel flips through.</li>
 * </ul>
 * It reads the pane (titles, dots, tooltips, the ✕ by {@code JTabbedPane.tabClosable}, closing by
 * {@code JTabbedPane.tabCloseCallback}) and builds its chips again only when the tabs changed (checked twice a second
 * while it is shown); the dots are only repainted.
 */
public final class TabHeader extends JPanel {

    /** Narrower than this the header is the selector. */
    public static final int SMALL_WIDTH = 1000;
    static final int ROW_HEIGHT = 34;
    static final int PICKER_HEIGHT = 40;

    private final JTabbedPane pane;
    private final Predicate<Component> scrolled;
    private boolean forcePicker;
    private boolean pickerShown;

    private final JPanel row = new JPanel(new BorderLayout());
    private final JPanel fixed = new JPanel();
    private final JPanel strip = new JPanel();
    private final JScrollPane scroll;
    private final JPanel nav = new JPanel();
    private final JButton toStart = navButton("«", orbit.app.I18n.t("To the first account's tab"));
    private final JButton toEnd = navButton("»", orbit.app.I18n.t("To the last account's tab"));
    private final Picker picker = new Picker();
    private String signature = "";
    private Timer timer;

    /**
     * @param pane     the tabs this header shows (its own tab area hidden)
     * @param scrolled the tabs that go to the scrolled row (the accounts' tabs); the others stay at the left
     */
    public TabHeader(JTabbedPane pane, Predicate<Component> scrolled) {
        super(new BorderLayout());
        this.pane = pane;
        this.scrolled = scrolled;
        fixed.setLayout(new BoxLayout(fixed, BoxLayout.X_AXIS));
        strip.setLayout(new BoxLayout(strip, BoxLayout.X_AXIS));
        scroll = new JScrollPane(strip, ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER, ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setViewportBorder(null);
        scroll.addMouseWheelListener(e -> scrollBy(e.getWheelRotation() * 80));
        strip.addMouseWheelListener(e -> scrollBy(e.getWheelRotation() * 80));
        toStart.addActionListener(e -> scrollTo(0));
        toEnd.addActionListener(e -> scrollTo(Integer.MAX_VALUE));
        nav.setLayout(new BoxLayout(nav, BoxLayout.X_AXIS));
        nav.add(toStart);
        nav.add(toEnd);
        nav.setVisible(false); // only when the accounts' row does not fit
        row.add(fixed, BorderLayout.WEST);
        row.add(scroll, BorderLayout.CENTER);
        row.add(nav, BorderLayout.EAST);
        add(row, BorderLayout.CENTER);
        pane.addChangeListener(e -> {
            sync();
            keepSelectedInSight();
            picker.repaint();
        });
        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                choose();
                updateNav();
            }
        });
        colors();
        sync();
    }

    /** The iBot window: the selector whatever the width. */
    public void forcePicker(boolean on) {
        forcePicker = on;
        choose();
    }

    /** The selector is shown now (tests). */
    public boolean pickerShown() {
        return pickerShown;
    }

    /** The selector or the tabs, by the width (or the iBot window). */
    public void choose() {
        boolean pick = forcePicker || getWidth() > 0 && getWidth() < SMALL_WIDTH;
        if (pick == pickerShown && getComponentCount() == 1) {
            return;
        }
        pickerShown = pick;
        removeAll();
        add(pick ? picker : row, BorderLayout.CENTER);
        revalidate();
        repaint();
    }

    @Override
    public void addNotify() {
        super.addNotify();
        // the tabs' changes, twice a second while shown; nothing once it is gone (no leak)
        timer = new Timer(500, e -> {
            sync();
            repaintDots();
        });
        timer.start();
    }

    @Override
    public void removeNotify() {
        if (timer != null) {
            timer.stop();
            timer = null;
        }
        super.removeNotify();
    }

    @Override
    public void updateUI() {
        super.updateUI();
        if (fixed != null) {
            colors();
            signature = ""; // the chips again in the new theme's colors
            sync();
        }
    }

    private void colors() {
        DeckPalette p = DeckPalette.p();
        for (JComponent c : new JComponent[] {this, row, fixed, strip, nav, scroll.getViewport()}) {
            c.setBackground(p.surface());
            c.setOpaque(true);
        }
        setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, orbit.app.gui.Theme.CONTROL_BORDER));
        // a thin line between the fixed tabs and the accounts' row, and before the scroll buttons
        fixed.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createEmptyBorder(0, 0, 0, 4),
                BorderFactory.createMatteBorder(0, 0, 0, 1, orbit.app.gui.Theme.CONTROL_BORDER)));
        nav.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createEmptyBorder(0, 4, 0, 2),
                BorderFactory.createMatteBorder(0, 1, 0, 0, orbit.app.gui.Theme.CONTROL_BORDER)));
    }

    /** The chips again when the tabs changed (count, order, titles, the ✕, the selection). */
    public void sync() {
        StringBuilder sig = new StringBuilder().append(pane.getSelectedIndex()).append('|');
        for (int i = 0; i < pane.getTabCount(); i++) {
            sig.append(pane.getTitleAt(i)).append(closable(i) ? "x" : "").append(System.identityHashCode(pane.getComponentAt(i)))
                    .append('|');
        }
        String s = sig.toString();
        if (s.equals(signature)) {
            return;
        }
        signature = s;
        fixed.removeAll();
        strip.removeAll();
        for (int i = 0; i < pane.getTabCount(); i++) {
            Component c = pane.getComponentAt(i);
            (scrolled.test(c) ? strip : fixed).add(new Chip(c));
        }
        fixed.revalidate();
        strip.revalidate();
        fixed.repaint();
        strip.repaint();
        javax.swing.SwingUtilities.invokeLater(() -> {
            updateNav();
            keepSelectedInSight();
        });
        picker.repaint();
    }

    private void repaintDots() {
        fixed.repaint();
        strip.repaint();
        picker.repaint();
    }

    private boolean closable(int i) {
        Component c = pane.getComponentAt(i);
        return c instanceof JComponent j && Boolean.TRUE.equals(j.getClientProperty("JTabbedPane.tabClosable"));
    }

    @SuppressWarnings("unchecked")
    private void close(Component c) {
        int i = pane.indexOfComponent(c);
        if (i >= 0 && pane.getClientProperty("JTabbedPane.tabCloseCallback") instanceof BiConsumer<?, ?> cb) {
            ((BiConsumer<JTabbedPane, Integer>) cb).accept(pane, i);
        }
    }

    private void scrollBy(int dx) {
        Point at = scroll.getViewport().getViewPosition();
        scrollTo(at.x + dx);
    }

    private void scrollTo(int x) {
        int max = Math.max(0, strip.getPreferredSize().width - scroll.getViewport().getWidth());
        scroll.getViewport().setViewPosition(new Point(Math.max(0, Math.min(max, x)), 0));
        updateNav();
    }

    private void updateNav() {
        int max = Math.max(0, strip.getPreferredSize().width - scroll.getViewport().getWidth());
        int x = scroll.getViewport().getViewPosition().x;
        nav.setVisible(strip.getComponentCount() > 0 && max > 0);
        toStart.setEnabled(x > 0);
        toEnd.setEnabled(x < max);
    }

    private void keepSelectedInSight() {
        Component sel = pane.getSelectedComponent();
        for (Component k : strip.getComponents()) {
            if (k instanceof Chip ch && ch.target == sel) {
                strip.scrollRectToVisible(ch.getBounds());
                updateNav();
            }
        }
    }

    private static JButton navButton(String text, String tip) {
        JButton b = new JButton(text) {
            @Override
            public Dimension getPreferredSize() {
                return new Dimension(30, ROW_HEIGHT);
            }

            @Override
            public Dimension getMaximumSize() {
                return getPreferredSize();
            }
        };
        b.setToolTipText(tip);
        b.setFocusable(false);
        b.setFont(b.getFont().deriveFont(Font.BOLD, 14f));
        b.setMargin(new java.awt.Insets(0, 0, 0, 0));
        b.putClientProperty("JButton.buttonType", "borderless");
        return b;
    }

    /** One tab in the header: its dot, its name, its ✕; the selected one with an accent line under it. */
    final class Chip extends JComponent {
        final Component target;
        private boolean hover;
        private boolean hoverClose;

        Chip(Component target) {
            this.target = target;
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            MouseAdapter m = new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    if (closable() && inClose(e.getX())) {
                        close(target);
                    } else if (pane.indexOfComponent(target) >= 0) {
                        pane.setSelectedComponent(target);
                    }
                }

                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    hoverClose = false;
                    repaint();
                }

                @Override
                public void mouseMoved(MouseEvent e) {
                    boolean on = closable() && inClose(e.getX());
                    if (on != hoverClose) {
                        hoverClose = on;
                        repaint();
                    }
                }
            };
            addMouseListener(m);
            addMouseMotionListener(m);
            addMouseWheelListener(e -> {
                if (getParent() == strip) {
                    scrollBy(e.getWheelRotation() * 80);
                }
            });
            setToolTipText("");
        }

        private int index() {
            return pane.indexOfComponent(target);
        }

        private boolean closable() {
            return target instanceof JComponent j && Boolean.TRUE.equals(j.getClientProperty("JTabbedPane.tabClosable"));
        }

        private boolean inClose(int x) {
            return x >= getWidth() - 22;
        }

        @Override
        public String getToolTipText(MouseEvent e) {
            int i = index();
            if (i < 0) {
                return null;
            }
            if (closable() && inClose(e.getX())) {
                Object tip = target instanceof JComponent j ? j.getClientProperty("JTabbedPane.tabCloseToolTipText") : null;
                return tip != null ? tip.toString() : orbit.app.I18n.t("Close the tab");
            }
            return pane.getToolTipTextAt(i);
        }

        private String title() {
            int i = index();
            return i < 0 ? "" : pane.getTitleAt(i);
        }

        private Icon icon() {
            int i = index();
            return i < 0 ? null : pane.getIconAt(i);
        }

        @Override
        public Dimension getPreferredSize() {
            FontMetrics fm = getFontMetrics(getFont().deriveFont(Font.BOLD));
            Icon ic = icon();
            int w = 14 + (ic != null ? ic.getIconWidth() + 7 : 0) + fm.stringWidth(title()) + (closable() ? 24 : 14);
            return new Dimension(w, ROW_HEIGHT);
        }

        @Override
        public Dimension getMaximumSize() {
            return getPreferredSize();
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            DeckPalette p = DeckPalette.p();
            boolean selected = pane.getSelectedComponent() == target;
            int w = getWidth();
            int h = getHeight();
            if (selected || hover) {
                g.setColor(selected ? p.field() : p.hover());
                g.fill(new RoundRectangle2D.Double(2, 4, w - 4, h - 4, 6, 6));
            }
            if (selected) {
                g.setColor(p.accent());
                g.fillRect(4, h - 2, w - 8, 2);
            }
            int x = 12;
            Icon ic = icon();
            if (ic != null) {
                ic.paintIcon(this, g, x, (h - ic.getIconHeight()) / 2 + 1);
                x += ic.getIconWidth() + 7;
            }
            Font f = selected ? getFont().deriveFont(Font.BOLD) : getFont();
            g.setFont(f);
            FontMetrics fm = g.getFontMetrics();
            g.setColor(selected ? p.text() : p.dim());
            g.drawString(title(), x, (h + fm.getAscent() - fm.getDescent()) / 2 + 1);
            if (closable()) {
                int cx = w - 13;
                int cy = h / 2 + 1;
                if (hoverClose) {
                    g.setColor(p.hover());
                    g.fillOval(cx - 7, cy - 7, 14, 14);
                }
                g.setColor(hoverClose ? p.text() : p.dim());
                g.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.drawLine(cx - 3, cy - 3, cx + 3, cy + 3);
                g.drawLine(cx - 3, cy + 3, cx + 3, cy - 3);
            }
            g.dispose();
        }
    }

    /** The selector: the tab's dot and name, «i / n» in a badge, the arrow in its own section, the list on a click. */
    final class Picker extends JComponent {
        private static final int MARGIN = 8;
        private static final int CHEVRON = 34;
        private boolean hover;

        Picker() {
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setToolTipText(orbit.app.I18n.t("Choose a tab"));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    if (e.getX() >= MARGIN && e.getX() <= MARGIN + boxWidth()) {
                        JPopupMenu m = menu();
                        m.setPopupSize(Math.max(boxWidth(), m.getPreferredSize().width), m.getPreferredSize().height);
                        DeckStyle.show(m, Picker.this, MARGIN, getHeight() - 5);
                    }
                }

                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    repaint();
                }
            });
            addMouseWheelListener(e -> {
                int n = pane.getTabCount();
                if (n > 0) {
                    pane.setSelectedIndex(Math.floorMod(pane.getSelectedIndex() + (e.getWheelRotation() > 0 ? 1 : -1), n));
                    repaint();
                }
            });
        }

        private JPopupMenu menu() {
            JPopupMenu m = new JPopupMenu();
            List<JMenuItem> lead = new ArrayList<>();
            List<JMenuItem> accounts = new ArrayList<>();
            for (int i = 0; i < pane.getTabCount(); i++) {
                int at = i;
                JMenuItem it = new JMenuItem(pane.getTitleAt(i), pane.getIconAt(i));
                if (i == pane.getSelectedIndex()) {
                    it.setFont(it.getFont().deriveFont(Font.BOLD));
                }
                it.setToolTipText(pane.getToolTipTextAt(i));
                it.addActionListener(e -> {
                    pane.setSelectedIndex(at);
                    repaint();
                });
                (scrolled.test(pane.getComponentAt(i)) ? accounts : lead).add(it);
            }
            lead.forEach(m::add);
            if (!lead.isEmpty() && !accounts.isEmpty()) {
                m.addSeparator();
            }
            accounts.forEach(m::add);
            int sel = pane.getSelectedIndex();
            if (sel >= 0 && closable(sel)) {
                Component now = pane.getSelectedComponent();
                m.addSeparator();
                m.add(new JMenuItem(orbit.app.I18n.t("Close the tab") + " «" + pane.getTitleAt(sel) + "»")).addActionListener(e -> {
                    close(now);
                    repaint();
                });
            }
            return m;
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(200, PICKER_HEIGHT);
        }

        int boxWidth() {
            return Math.max(120, getWidth() - 2 * MARGIN);
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            DeckPalette p = DeckPalette.p();
            g.setColor(p.surface());
            g.fillRect(0, 0, getWidth(), getHeight());
            int x = MARGIN;
            int y = 6;
            int w = boxWidth();
            int h = getHeight() - 12;
            Shape box = new RoundRectangle2D.Double(x, y, w - 1, h - 1, 6, 6);
            g.setColor(hover ? p.hover() : p.field());
            g.fill(box);
            Shape clip = g.getClip();
            g.clip(box);
            g.setColor(p.accent());
            g.fillRect(x, y + h - 3, w, 2); // an accent line along the bottom, as under a selected tab
            g.setClip(clip);
            g.setColor(hover ? p.accent() : orbit.app.gui.Theme.CONTROL_BORDER);
            g.setStroke(new BasicStroke(1f));
            g.draw(box);
            int div = x + w - CHEVRON;
            g.setColor(orbit.app.gui.Theme.CONTROL_BORDER);
            g.drawLine(div, y + 6, div, y + h - 7);
            int cx = div + CHEVRON / 2;
            int cy = y + h / 2 - 1;
            g.setColor(hover ? p.accent() : p.dim());
            g.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.drawLine(cx - 4, cy - 2, cx, cy + 2);
            g.drawLine(cx, cy + 2, cx + 4, cy - 2);
            int i = pane.getSelectedIndex();
            String title = i < 0 ? "" : pane.getTitleAt(i);
            Icon icon = i < 0 ? null : pane.getIconAt(i);
            int tx = x + 12;
            if (icon != null) {
                icon.paintIcon(this, g, tx, y + (h - icon.getIconHeight()) / 2);
                tx += icon.getIconWidth() + 8;
            }
            Font bold = getFont().deriveFont(Font.BOLD, 13f);
            Font small = getFont().deriveFont(11f);
            String count = (i + 1) + " / " + pane.getTabCount();
            FontMetrics fb = g.getFontMetrics(bold);
            FontMetrics fs = g.getFontMetrics(small);
            int bw = fs.stringWidth(count) + 12;
            int bh = fs.getHeight() + 2;
            int bx = div - 8 - bw;
            int by = y + (h - bh) / 2;
            g.setColor(p.surface());
            g.fillRoundRect(bx, by, bw, bh, 4, 4);
            g.setColor(orbit.app.gui.Theme.CONTROL_BORDER);
            g.setStroke(new BasicStroke(1f));
            g.drawRoundRect(bx, by, bw - 1, bh - 1, 4, 4);
            g.setFont(small);
            g.setColor(p.dim());
            g.drawString(count, bx + 6, by + (bh + fs.getAscent() - fs.getDescent()) / 2);
            int room = bx - 10 - tx;
            String shown = title;
            if (fb.stringWidth(shown) > room) {
                while (shown.length() > 1 && fb.stringWidth(shown + "…") > room) {
                    shown = shown.substring(0, shown.length() - 1);
                }
                shown += "…";
            }
            g.setFont(bold);
            g.setColor(p.text());
            g.drawString(shown, tx, y + (h + fb.getAscent() - fb.getDescent()) / 2 - 1);
            g.dispose();
        }
    }

    /** A tabbed pane's look without its own tab area: the header above shows the tabs. */
    public static class NoAreaUI extends com.formdev.flatlaf.ui.FlatTabbedPaneUI {
        @Override
        protected int calculateTabAreaHeight(int placement, int runs, int maxTabHeight) {
            return 0;
        }

        @Override
        protected java.awt.Insets getContentBorderInsets(int placement) {
            return new java.awt.Insets(0, 0, 0, 0);
        }
    }
}
