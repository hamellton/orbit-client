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
import java.util.function.Consumer;
import java.util.function.Predicate;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JTabbedPane;
import javax.swing.JViewport;
import javax.swing.Timer;

/**
 * The tabs' header of the manager in every look (docs/DECK.md «The tabs' header»), over a {@link JTabbedPane} whose own
 * tab area is hidden ({@link NoAreaUI}):
 * <ul>
 *   <li>a big window: two rows of real tabs of the look's own style side by side — the leading tabs («Accounts», «All»,
 *       the groups) never scrolled, the accounts' tabs in one scrolled row (the wheel, «« »»);</li>
 *   <li>a window narrower than {@link #SMALL_WIDTH}, or the iBot window always: one selector.</li>
 * </ul>
 * The rows mirror the pane: built again only when its tabs changed (count, order, titles, the ✕), the dots and the
 * tooltips copied when they changed; a click selects the pane's tab, a ✕ goes to the pane's
 * {@code JTabbedPane.tabCloseCallback}.
 */
public final class TabHeader extends JPanel {

    /** Narrower than this the header is the selector. */
    public static final int SMALL_WIDTH = 1000;
    static final int PICKER_HEIGHT = 40;

    private final JTabbedPane pane;
    private final Predicate<Component> scrolled;
    private final Consumer<JTabbedPane> style;
    private boolean forcePicker;
    private boolean pickerShown;

    private final JPanel row = new JPanel(new BorderLayout());
    /** The leading tabs: real tabs, never scrolled. */
    private final JTabbedPane fixed = new JTabbedPane() {
        @Override
        public Dimension getPreferredSize() {
            // as wide as all its tabs: they never scroll
            Dimension d = super.getPreferredSize();
            int w = 0;
            for (int i = 0; i < getTabCount(); i++) {
                java.awt.Rectangle r = getBoundsAt(i);
                if (r != null) {
                    w += r.width;
                }
            }
            java.awt.Insets in = getInsets();
            return w > 0 ? new Dimension(w + in.left + in.right + 4, d.height) : d;
        }
    };
    /** The accounts' tabs: real tabs in one scrolled row. */
    private final JTabbedPane accounts = new JTabbedPane();
    private final List<Component> fixedTargets = new ArrayList<>();
    private final List<Component> accountTargets = new ArrayList<>();
    private final JPanel nav = new JPanel();
    private final JButton toStart = navButton("«", orbit.app.I18n.t("To the first account's tab"));
    private final JButton toEnd = navButton("»", orbit.app.I18n.t("To the last account's tab"));
    private final Picker picker = new Picker();
    private String signature = "";
    private boolean syncing;
    private Timer timer;

    /**
     * @param pane     the tabs this header shows (its own tab area hidden)
     * @param scrolled the tabs that go to the scrolled row (the accounts' tabs); the others stay at the left
     * @param style    the look's own tab style, put on the header's two rows
     */
    public TabHeader(JTabbedPane pane, Predicate<Component> scrolled, Consumer<JTabbedPane> style) {
        super(new BorderLayout());
        this.pane = pane;
        this.scrolled = scrolled;
        this.style = style;
        for (JTabbedPane t : new JTabbedPane[] {fixed, accounts}) {
            t.putClientProperty("JTabbedPane.tabType", "card");
            t.putClientProperty("JTabbedPane.showContentSeparator", false);
            t.putClientProperty("JTabbedPane.hasFullBorder", false);
            t.setTabLayoutPolicy(JTabbedPane.SCROLL_TAB_LAYOUT);
            t.putClientProperty("JTabbedPane.tabCloseCallback", (BiConsumer<JTabbedPane, Integer>) (tp, i) -> {
                List<Component> targets = tp == fixed ? fixedTargets : accountTargets;
                if (i >= 0 && i < targets.size()) {
                    close(targets.get(i));
                }
            });
            t.addChangeListener(e -> {
                if (syncing) {
                    return;
                }
                List<Component> targets = t == fixed ? fixedTargets : accountTargets;
                int i = t.getSelectedIndex();
                if (i >= 0 && i < targets.size() && pane.indexOfComponent(targets.get(i)) >= 0) {
                    pane.setSelectedComponent(targets.get(i));
                }
            });
            style.accept(t);
        }
        accounts.putClientProperty("JTabbedPane.scrollButtonsPolicy", "asNeeded");
        accounts.addMouseWheelListener(e -> scrollBy(e.getWheelRotation()));
        toStart.addActionListener(e -> scrollTo(true));
        toEnd.addActionListener(e -> scrollTo(false));
        nav.setLayout(new BoxLayout(nav, BoxLayout.X_AXIS));
        nav.setOpaque(false);
        nav.add(toStart);
        nav.add(toEnd);
        nav.setVisible(false); // only when the accounts' row does not fit
        row.setOpaque(false);
        row.add(fixed, BorderLayout.WEST);
        row.add(accounts, BorderLayout.CENTER);
        row.add(nav, BorderLayout.EAST);
        add(row, BorderLayout.CENTER);
        setOpaque(false);
        pane.addChangeListener(e -> {
            sync();
            picker.repaint();
        });
        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                choose();
                javax.swing.SwingUtilities.invokeLater(TabHeader.this::updateNav);
            }
        });
        lines();
        sync();
    }

    /** With the program's plain card tabs (Board). */
    public TabHeader(JTabbedPane pane, Predicate<Component> scrolled) {
        this(pane, scrolled, t -> { });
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

    /** The selector or the tab rows, by the width (or the iBot window). */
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
        // the dots and tips by the second while shown; nothing once it is gone (no leak)
        timer = new Timer(500, e -> sync());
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
            javax.swing.SwingUtilities.invokeLater(() -> {
                style.accept(fixed); // the new theme's style on the header's rows
                style.accept(accounts);
                lines();
                signature = "";
                sync();
            });
        }
    }

    /** A thin line between the fixed tabs and the accounts' row. */
    private void lines() {
        fixed.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, orbit.app.gui.Theme.CONTROL_BORDER));
    }

    /** The rows again when the pane's tabs changed (count, order, titles, the ✕); the dots and tips each time. */
    public void sync() {
        StringBuilder sig = new StringBuilder();
        for (int i = 0; i < pane.getTabCount(); i++) {
            sig.append(pane.getTitleAt(i)).append(closable(i) ? "x" : "")
                    .append(System.identityHashCode(pane.getComponentAt(i))).append('|');
        }
        String s = sig.toString();
        boolean was = syncing;
        syncing = true;
        try {
            if (!s.equals(signature)) {
                signature = s;
                fixed.removeAll();
                accounts.removeAll();
                fixedTargets.clear();
                accountTargets.clear();
                for (int i = 0; i < pane.getTabCount(); i++) {
                    Component c = pane.getComponentAt(i);
                    boolean acc = scrolled.test(c);
                    (acc ? accountTargets : fixedTargets).add(c);
                    JPanel stub = new JPanel();
                    stub.setPreferredSize(new Dimension(0, 0));
                    if (closable(i)) {
                        stub.putClientProperty("JTabbedPane.tabClosable", true);
                        Object tip = ((JComponent) c).getClientProperty("JTabbedPane.tabCloseToolTipText");
                        if (tip != null) {
                            stub.putClientProperty("JTabbedPane.tabCloseToolTipText", tip);
                        }
                    }
                    (acc ? accounts : fixed).addTab(pane.getTitleAt(i), pane.getIconAt(i), stub, pane.getToolTipTextAt(i));
                }
                accounts.setVisible(!accountTargets.isEmpty());
                revalidate();
                repaint();
                javax.swing.SwingUtilities.invokeLater(() -> {
                    fixed.revalidate(); // its width by its tabs, known once they are laid out
                    row.revalidate();
                    updateNav();
                });
            } else {
                // the same tabs: only the dots and the tooltips, which change by the second
                for (int i = 0; i < pane.getTabCount(); i++) {
                    Component c = pane.getComponentAt(i);
                    boolean acc = scrolled.test(c);
                    JTabbedPane t = acc ? accounts : fixed;
                    int j = (acc ? accountTargets : fixedTargets).indexOf(c);
                    if (j >= 0 && j < t.getTabCount()) {
                        if (t.getIconAt(j) != pane.getIconAt(i)) {
                            t.setIconAt(j, pane.getIconAt(i));
                        }
                        if (!java.util.Objects.equals(t.getToolTipTextAt(j), pane.getToolTipTextAt(i))) {
                            t.setToolTipTextAt(j, pane.getToolTipTextAt(i));
                        }
                    }
                }
            }
            Component sel = pane.getSelectedComponent();
            int f = fixedTargets.indexOf(sel);
            int a = accountTargets.indexOf(sel);
            if (fixed.getSelectedIndex() != f) {
                fixed.setSelectedIndex(f);
            }
            if (accounts.getSelectedIndex() != a) {
                accounts.setSelectedIndex(a);
            }
        } finally {
            syncing = was;
        }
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

    /** The scrolled row's viewport inside the tab area, {@code null} when there is none. */
    private JViewport viewport() {
        for (Component c : accounts.getComponents()) {
            if (c instanceof JViewport v && v.getView() != null) {
                return v;
            }
        }
        return null;
    }

    private void scrollBy(int steps) {
        JViewport v = viewport();
        if (v == null) {
            return;
        }
        int max = Math.max(0, v.getView().getWidth() - v.getWidth());
        Point at = v.getViewPosition();
        v.setViewPosition(new Point(Math.max(0, Math.min(max, at.x + steps * 80)), at.y));
        updateNav();
    }

    private void scrollTo(boolean start) {
        JViewport v = viewport();
        if (v == null) {
            return;
        }
        int max = Math.max(0, v.getView().getWidth() - v.getWidth());
        v.setViewPosition(new Point(start ? 0 : max, v.getViewPosition().y));
        updateNav();
    }

    private void updateNav() {
        JViewport v = viewport();
        boolean scrolls = accounts.isVisible() && v != null && v.getView().getWidth() > v.getWidth() + 1;
        if (nav.isVisible() != scrolls) {
            nav.setVisible(scrolls);
            row.revalidate();
        }
        if (scrolls) {
            int x = v.getViewPosition().x;
            toStart.setEnabled(x > 0);
            toEnd.setEnabled(x < v.getView().getWidth() - v.getWidth());
        }
    }

    private static JButton navButton(String text, String tip) {
        JButton b = new JButton(text);
        b.setToolTipText(tip);
        b.setFocusable(false);
        b.setFont(b.getFont().deriveFont(Font.BOLD, 14f));
        b.setMargin(new java.awt.Insets(0, 8, 0, 8));
        b.putClientProperty("JButton.buttonType", "borderless");
        return b;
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
            List<JMenuItem> accs = new ArrayList<>();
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
                (scrolled.test(pane.getComponentAt(i)) ? accs : lead).add(it);
            }
            lead.forEach(m::add);
            if (!lead.isEmpty() && !accs.isEmpty()) {
                m.addSeparator();
            }
            accs.forEach(m::add);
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

        /**
         * No tab under the mouse, ever: the hidden tabs still have their places laid out over the top of the page, and
         * a hover or a click on the page's empty spots there (the bar under the header) acted as on a tab.
         */
        @Override
        public int tabForCoordinate(JTabbedPane pane, int x, int y) {
            return -1;
        }
    }
}
