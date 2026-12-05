package orbit.app.gui.deck;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.SwingConstants;
import orbit.app.gui.Theme;

/**
 * The part of Deck's big tile that is the old iBot's card (docs/DECK.md, stage 4): the ship's configuration 1 | 2, three
 * thick bars with their numbers — hull, shield, cargo — and tabs under them: the session's totals (as iBot's «User»:
 * this session, per hour, the account's total), the ammunition left, the gates being built. Our colours: the side
 * cards' and the account view's bars.
 */
final class ShipCard extends JPanel {

    /** The tabs' height: their rows and a dozen lines of a card (most cards whole), more scroll (user's wish 2026-12-05). */
    static final int TABS_HEIGHT = 380;

    private final JLabel[] configs = {new JLabel("1", SwingConstants.CENTER), new JLabel("2", SwingConstants.CENTER)};
    private final Bar hp = new Bar(DeckPalette.p().hp());
    private final Bar shield = new Bar(DeckPalette.p().shield());
    private final Bar cargo = new Bar(DeckPalette.p().cargo());
    private final JTabbedPane tabs = new JTabbedPane();
    private final Table totals = new Table(4);
    private final Table ammo = new Table(2);
    private final Table gates = new Table(3);

    /** The side panel's cards shown first, in this order (after «Totals»); the ship's is above the tabs, not one. */
    static final List<String> FIRST = List.of("STATUS", "BOOSTERS", "GATES", "QUESTS", "PET", "SKYLAB", "LAB");
    /** The ship's card above the tabs ({@code null} without the program's host). */
    private JComponent shipView;
    /** The tab each account's card had open last, while the program runs. */
    private static final java.util.Map<String, Integer> LAST_TAB = new java.util.concurrent.ConcurrentHashMap<>();

    private final DeckView.Host host;
    private final String account;
    /** The tabs' views made so far (a tab's view is made when it is first opened), to let go of them. */
    private final java.util.Map<Integer, JComponent> made = new java.util.HashMap<>();
    /** What each lazy tab shows: a side panel card's block name, or {@code LOG}. */
    private final java.util.Map<Integer, String> lazy = new java.util.HashMap<>();

    /** A tile of many on a scrolled page: the wheel over any of its parts scrolls the page, never stops on them. */
    private final boolean wheelToPage;

    ShipCard(DeckView.Host host, String account) {
        this(host, account, false);
    }

    ShipCard(DeckView.Host host, String account, boolean wheelToPage) {
        super(new BorderLayout());
        this.host = host;
        this.account = account;
        this.wheelToPage = wheelToPage;
        setOpaque(false);
        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setBorder(BorderFactory.createEmptyBorder(2, 8, 6, 8));
        JPanel line = new JPanel(new BorderLayout());
        line.setOpaque(false);
        JLabel conf = new JLabel(orbit.app.I18n.t("Configuration"));
        conf.setForeground(DeckPalette.p().dim());
        line.add(conf, BorderLayout.WEST);
        JPanel seg = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        seg.setOpaque(false);
        for (JLabel c : configs) {
            c.setOpaque(true);
            c.setPreferredSize(new Dimension(26, 18));
            c.setBorder(BorderFactory.createLineBorder(DeckPalette.p().border()));
            seg.add(c);
        }
        line.add(seg, BorderLayout.EAST);
        line.setAlignmentX(0);
        line.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));
        top.add(line);
        for (Bar b : List.of(hp, shield, cargo)) {
            b.setAlignmentX(0);
            top.add(javax.swing.Box.createVerticalStrut(3));
            top.add(b);
        }
        // the iBot window: no room for the ship's card on top — the tabs under it had a few lines left; there it is a
        // tab again (user's wish 2026-12-05), nothing over the tabs (the map shows hull and shield)
        boolean shipOnTop = host != null && ViewMode.current() != ViewMode.IBOT;
        if (host != null && !shipOnTop) {
            // nothing on top
        } else if (host != null) {
            // the ship's card itself on top, whole (hull, shield, the pilot's money, cargo, configuration, formation,
            // keys) in place of our three bars and the configuration line, and no «Ship» tab: they said the same twice
            // (user's choice 2026-12-05)
            shipView = host.card(account, "SHIP");
            DeckStyle.keep(shipView); // the side panel's own card: drawn by its code, turned light in the light theme
            shipView.putClientProperty("deck.light", DeckPalette.p().light());
            JPanel ship = new JPanel(new BorderLayout());
            ship.setOpaque(false);
            ship.setBorder(BorderFactory.createEmptyBorder(2, 0, 4, 0));
            ship.add(shipView, BorderLayout.CENTER);
            add(ship, BorderLayout.NORTH);
        } else {
            add(top, BorderLayout.NORTH);
        }
        tabs.putClientProperty("JTabbedPane.tabHeight", 24);
        tabs.setTabLayoutPolicy(JTabbedPane.WRAP_TAB_LAYOUT); // many tabs: rows, as the old iBot
        tabs.setFont(tabs.getFont().deriveFont(12f));
        // the totals as the «Totals» window has them (income, picked up, loot, usage, NPC, gates — session, per hour,
        // today), made by the same code (user's wish 2026-12-05); without the program's host the short table
        if (host != null) {
            lazy.put(tabs.getTabCount(), "TOTALS");
            tabs.addTab(orbit.app.I18n.t("Totals"), new JPanel());
        } else {
            tabs.addTab(orbit.app.I18n.t("Totals"), scrolled(totals));
        }
        // every card of the account view's side panel as a tab (as the old iBot's many tabs), then the log; each made
        // when first opened, by the program's own code; the ones looked at most first (order chosen with the user,
        // 2026-12-05), the ammunition and the rest after them
        if (host != null) {
            java.util.Map<String, String> kinds = new java.util.LinkedHashMap<>();
            java.util.Map<String, String> all = host.cardKinds();
            List<String> first = new java.util.ArrayList<>(FIRST);
            if (!shipOnTop) {
                first.add(1, "SHIP"); // after the state, as before it went on top
            }
            for (String k : first) {
                if (all.containsKey(k)) {
                    kinds.put(k, all.get(k));
                }
            }
            for (java.util.Map.Entry<String, String> k : all.entrySet()) {
                if (shipOnTop && k.getKey().equals("SHIP")) {
                    continue; // on top already
                }
                kinds.putIfAbsent(k.getKey(), k.getValue());
            }
            int ammoAt = -1;
            for (java.util.Map.Entry<String, String> k : kinds.entrySet()) {
                if (ammoAt < 0 && !first.contains(k.getKey())) {
                    ammoAt = tabs.getTabCount();
                    tabs.addTab(orbit.app.I18n.t("Ammo"), scrolled(ammo));
                }
                lazy.put(tabs.getTabCount(), k.getKey());
                tabs.addTab(k.getValue(), new JPanel());
            }
            if (ammoAt < 0) {
                tabs.addTab(orbit.app.I18n.t("Ammo"), scrolled(ammo));
            }
            lazy.put(tabs.getTabCount(), "LOG");
            tabs.addTab(orbit.app.I18n.t("Log"), new JPanel());
            // the tab opened last for this account, again (the card is made anew on a theme or look change)
            Integer last = LAST_TAB.get(account);
            if (last != null && last >= 0 && last < tabs.getTabCount()) {
                tabs.setSelectedIndex(last);
            }
            make(tabs.getSelectedIndex());
            tabs.addChangeListener(e -> {
                LAST_TAB.put(account, tabs.getSelectedIndex());
                make(tabs.getSelectedIndex());
            });
        } else {
            tabs.addTab(orbit.app.I18n.t("Ammo"), scrolled(ammo));
        }
        // compact: the tabs as high as a few rows, a longer list scrolls (no empty band under a short one)
        tabs.setPreferredSize(new Dimension(200, TABS_HEIGHT));
        add(tabs, BorderLayout.CENTER);
        if (wheelToPage) {
            wheelToPage(tabs);
        }
    }

    /** The tab's view, made the first time it is opened. */
    private void make(int i) {
        String kind = lazy.get(i);
        if (kind == null || made.containsKey(i)) {
            return;
        }
        JComponent view = host.card(account, kind);
        if (kind.equals("LOG") || kind.equals("TOTALS")) {
            DeckStyle.apply(view); // the log's or the totals' tables and fields in the theme
        } else {
            DeckStyle.keep(view); // the side panel's own card: drawn by its code, turned light in the light theme
            view.putClientProperty("deck.light", DeckPalette.p().light());
        }
        made.put(i, view);
        tabs.setComponentAt(i, kind.equals("LOG") || kind.equals("TOTALS") ? view : scrolled(view));
        if (wheelToPage) {
            wheelToPage(tabs.getComponentAt(i));
        }
    }

    /** Lets go of the views made for the tabs (their timers and log listeners). */
    void dispose() {
        made.values().forEach(host::dropView);
        made.clear();
        if (shipView != null) {
            host.dropView(shipView);
        }
    }

    /** How long a scroll keeps to where it began after the wheel's last move (as browsers and macOS latch a scroll). */
    static final long LATCH_NANOS = 500_000_000L;
    /** When the page around the tiles was last scrolled by the wheel. */
    private static volatile long pageWheelAt;

    /** The page around the tiles was scrolled by the wheel now (its scroll keeps going over the tiles' parts). */
    static void pageWheeled() {
        pageWheelAt = System.nanoTime();
    }

    /**
     * Every scrolled part under {@code root} shares the wheel with the page around it (user's wish 2026-12-05): a
     * scroll begun on the page keeps scrolling the page when the mouse comes over a tile's log, totals or tab (it stopped
     * there, seen live); with the mouse resting on such a part, the wheel scrolls it; at its end the scroll does not jump
     * to the page in the same move — a new one, after a short rest, does.
     */
    static void wheelToPage(java.awt.Component root) {
        if (root instanceof javax.swing.JScrollPane sp && !Boolean.TRUE.equals(sp.getClientProperty("deck.wheelToPage"))) {
            sp.putClientProperty("deck.wheelToPage", true);
            // the part's own wheel handling (the look and feel's smooth scrolling, the log's «follow») kept, called only
            // when the wheel is the part's: scrolling it by hand in steps jerked at the end (seen live 2026-12-05)
            List<java.awt.event.MouseWheelListener> own = new java.util.ArrayList<>();
            for (java.awt.event.MouseWheelListener l : sp.getMouseWheelListeners()) {
                sp.removeMouseWheelListener(l);
                if (!l.getClass().getName().contains("ShipCard")) {
                    own.add(l); // not the older hand-over at the edge
                }
            }
            long[] ownAt = {0};
            sp.addMouseWheelListener(e -> {
                long now = System.nanoTime();
                javax.swing.JScrollBar bar = sp.getVerticalScrollBar();
                int dir = e.getPreciseWheelRotation() < 0 ? -1 : 1;
                boolean canMove = bar.isVisible() && (dir < 0 ? bar.getValue() > bar.getMinimum()
                        : bar.getValue() + bar.getVisibleAmount() < bar.getMaximum());
                boolean pageScrolling = now - pageWheelAt < LATCH_NANOS;
                boolean ownScrolling = now - ownAt[0] < LATCH_NANOS;
                if (!pageScrolling && (canMove || ownScrolling)) {
                    // the part's scroll: its own handling; at its end within the same move it simply stops there
                    ownAt[0] = now;
                    for (java.awt.event.MouseWheelListener l : own) {
                        l.mouseWheelMoved(e);
                    }
                    e.consume();
                    return;
                }
                java.awt.Container outer = javax.swing.SwingUtilities.getAncestorOfClass(javax.swing.JScrollPane.class,
                        sp.getParent());
                if (outer != null) {
                    outer.dispatchEvent(javax.swing.SwingUtilities.convertMouseEvent(sp, e, outer));
                }
            });
        }
        if (root instanceof java.awt.Container k) {
            for (java.awt.Component c : k.getComponents()) {
                wheelToPage(c);
            }
        }
    }

    static javax.swing.JScrollPane scrolled(JComponent c) {
        javax.swing.JScrollPane sp = new javax.swing.JScrollPane(c);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getVerticalScrollBar().setUnitIncrement(18);
        sp.setHorizontalScrollBarPolicy(javax.swing.JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        passWheelAtEdge(sp);
        return sp;
    }

    /**
     * The wheel over a small scrolled part (a card's tab) goes on to the page around it once the part has nothing more
     * to scroll that way (or nothing at all): the page no longer stops under the mouse (seen live 2026-12-05 on «All»).
     */
    static void passWheelAtEdge(javax.swing.JScrollPane inner) {
        inner.addMouseWheelListener(e -> {
            javax.swing.JScrollBar bar = inner.getVerticalScrollBar();
            boolean canUp = bar.getValue() > bar.getMinimum();
            boolean canDown = bar.getValue() + bar.getVisibleAmount() < bar.getMaximum();
            boolean stuck = !bar.isShowing() || e.getWheelRotation() < 0 && !canUp || e.getWheelRotation() > 0 && !canDown;
            if (!stuck) {
                return;
            }
            java.awt.Container outer = javax.swing.SwingUtilities.getAncestorOfClass(javax.swing.JScrollPane.class,
                    inner.getParent());
            if (outer != null) {
                outer.dispatchEvent(javax.swing.SwingUtilities.convertMouseEvent(inner, e, outer));
            }
        });
    }

    void show(AccountDetails d) {
        for (int i = 0; i < 2; i++) {
            boolean on = d.shipConfig() == i + 1;
            configs[i].setBackground(on ? DeckPalette.p().selection() : DeckPalette.p().button());
            configs[i].setForeground(on ? DeckPalette.p().text() : DeckPalette.p().dim());
        }
        hp.set(d.inGame() ? d.hp() : -1, d.hpMax(), AccountsPage.num(d.hp()) + " / " + AccountsPage.num(d.hpMax()));
        shield.set(d.inGame() ? d.shield() : -1, d.shieldMax(), AccountsPage.num(d.shield()) + " / " + AccountsPage.num(d.shieldMax()));
        cargo.set(d.inGame() ? d.cargo() : -1, d.cargoMax(), orbit.app.I18n.t("cargo ") + AccountsPage.num(d.cargo()) + " / "
                + AccountsPage.num(d.cargoMax()));
        totals.rows(List.of("", orbit.app.I18n.t("Session"), orbit.app.I18n.t("Per hour"), orbit.app.I18n.t("Total")), d.totals());
        ammo.rows(List.of(orbit.app.I18n.t("Ammunition"), orbit.app.I18n.t("Left")), d.ammo());
        gates.rows(List.of(orbit.app.I18n.t("Gate"), orbit.app.I18n.t("Parts"), orbit.app.I18n.t("Lives")), d.gates());
        if (shipView != null) {
            shipView.repaint(); // the ship's card drawn anew with the account's news
        }
        JComponent open = made.get(tabs.getSelectedIndex());
        if (open != null) {
            open.repaint(); // the card drawn anew with the account's news
        }
    }

    /** A thick bar with its numbers centred on it (the account view's look). */
    static final class Bar extends JComponent {
        private final Color color;
        private double value = -1;
        private double max;
        private String text = "";

        Bar(Color color) {
            this.color = color;
            setPreferredSize(new Dimension(200, 16));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 16));
        }

        void set(double value, double max, String text) {
            this.value = value;
            this.max = max;
            this.text = value < 0 ? "—" : text;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.setColor(DeckPalette.p().track());
            g.fillRect(0, 0, getWidth(), getHeight());
            if (value >= 0 && max > 0) {
                g.setColor(color);
                g.fillRect(0, 0, (int) Math.round(getWidth() * Math.min(1, value / max)), getHeight());
            }
            g.setFont(getFont().deriveFont(Font.PLAIN, 11f));
            boolean overFill = value >= 0 && max > 0 && value / max >= 0.5; // the words sit on the bar's middle
            g.setColor(DeckPalette.on(overFill ? color : DeckPalette.p().track()));
            int tw = g.getFontMetrics().stringWidth(text);
            g.drawString(text, (getWidth() - tw) / 2, getHeight() / 2 + g.getFontMetrics().getAscent() / 2 - 1);
            g.dispose();
        }
    }

    /** A small table of labels: a heading row in the cards' heading colour, numbers right-aligned. */
    static final class Table extends JPanel {
        private final int cols;
        private String shownAs = "";

        Table(int cols) {
            super(new GridBagLayout());
            this.cols = cols;
            setBackground(DeckPalette.p().card());
            setBorder(BorderFactory.createEmptyBorder(4, 8, 6, 8));
        }

        void rows(List<String> head, List<List<String>> rows) {
            String key = head + "|" + rows;
            if (key.equals(shownAs)) {
                return; // the same numbers: nothing rebuilt
            }
            shownAs = key;
            removeAll();
            GridBagConstraints c = new GridBagConstraints();
            c.insets = new Insets(1, 4, 1, 4);
            c.fill = GridBagConstraints.HORIZONTAL;
            c.gridy = 0;
            for (int i = 0; i < cols; i++) {
                c.gridx = i;
                c.weightx = i == 0 ? 1 : 0;
                add(cell(head.get(i), i, true), c);
            }
            for (List<String> r : rows) {
                c.gridy++;
                for (int i = 0; i < cols; i++) {
                    c.gridx = i;
                    c.weightx = i == 0 ? 1 : 0;
                    add(cell(i < r.size() ? r.get(i) : "", i, false), c);
                }
            }
            if (rows.isEmpty()) {
                c.gridy++;
                c.gridx = 0;
                c.gridwidth = cols;
                add(cell(orbit.app.I18n.t("nothing yet"), 0, true), c);
                c.gridwidth = 1;
            }
            c.gridy++;
            c.weighty = 1;
            add(javax.swing.Box.createVerticalGlue(), c);
            revalidate();
            repaint();
        }

        private static JLabel cell(String text, int col, boolean head) {
            JLabel l = new JLabel(text, col == 0 ? SwingConstants.LEFT : SwingConstants.RIGHT);
            l.setFont(l.getFont().deriveFont(12f));
            l.setForeground(head ? DeckPalette.p().heading() : col == 0 ? DeckPalette.p().dim() : DeckPalette.p().text());
            return l;
        }
    }
}
