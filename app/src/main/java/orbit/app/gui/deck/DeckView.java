package orbit.app.gui.deck;

import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/**
 * The account manager's Deck look (docs/DECK.md): built beside Radar, never instead of it. It only reads
 * what the manager already knows and asks the manager to act; the manager itself (its timers, alerts, the accounts'
 * runners) keeps working under both looks. Its tabs: «Accounts» ({@link AccountsPage}), «All» and a tab per group ({@link TilesPage}), the accounts' own.
 */
public final class DeckView {

    /**
     * What Deck reads from the manager and asks it to do. Every action is Radar's own (the same
     * dialogs, the same spreading of logins): Deck adds no second way of doing anything.
     */
    public interface Host {
        /** Every account of the vault with what the manager knows of it now, in the manager's order. */
        List<AccountRow> rows();

        /** Shows the other look at once (the choice is already kept). */
        void show(ViewMode mode);

        /** Starts these (one: at once, with a word on a refusal; several: logins spread out). */
        void start(List<String> accounts);

        /** Stops these (asks how, as Radar does). */
        void stop(List<String> accounts);

        /** The bot waits or goes on (the account view's «Pause» / «Continue»); nothing when it is not in game. */
        void pause(String account, boolean on);

        void startAll();

        void stopAll();

        void add();

        void edit(String account);

        void remove(String account);

        void checkProxy(String account);

        void assignGroup(String account);

        /** The account's own tab (Deck opens it in its own tab; the manager's answer is Radar's tab). */
        void openAccount(String account);

        /** Runs another config from now on and keeps it as the account's config. */
        void switchConfig(String account, String config);

        void configs();

        void lowGroup(String account);

        /** The saved start sets, as a menu. */
        javax.swing.JPopupMenu sets();

        /** The window's language choice (Radar's: changes the language without a restart). */
        JComponent languagePicker();

        /** A new minimap of the account, the program's own (as in Radar's overview); redrawn by whoever shows it. */
        JComponent minimap(String account);

        /**
         * The account's live map — as on its own tab in Radar: a click flies there, a portal is jumped, the right button
         * gives the orders and the window's ways (map only, show all, the iBot window).
         */
        JComponent liveMap(String account);

        /** More of the account for the big card (its bars, totals, ammunition, gates); {@code null} none. */
        AccountDetails details(String account);

        /** A new view of the account — the program's own account tab (map, cards, log), the same code as Radar's. */
        JComponent accountView(String account);

        /** Lets a view from {@link #accountView} or {@link #card} go: its timers and log listeners stop. */
        void dropView(JComponent view);

        /** The account view's side panel cards a big card can show as tabs: block name → its name on screen. */
        java.util.Map<String, String> cardKinds();

        /**
         * One side panel card of the account ({@code kind} from {@link #cardKinds}), its log for {@code LOG}, or the
         * «Totals» window's tables for {@code TOTALS}.
         */
        JComponent card(String account, String kind);

        /** Deck built anew (its theme changed). */
        void retheme();

        /** The window fixed at the iBot window's size (not resizable), or back to what it was. */
        void fixWindow(boolean ibot);

        /**
         * The account view's header tools as one menu (windows, client, more, the enrichment and Skylab switches) for
         * the account screen; {@code view} is the one {@link #accountView} gave. None by default.
         */
        default javax.swing.JPopupMenu tools(JComponent view) {
            return null;
        }

        /**
         * Radar's «All» page for {@code accounts} — their maps in a grid with «Show:» ticks and every account's log
         * under them, made by Radar's own code — for the «Radar» way of Deck's «All» and group tabs; a click on a map
         * gives its account to {@code open}. Let go of by {@link #dropView}. None by default.
         */
        default JComponent overview(List<String> accounts, java.util.function.Consumer<String> open) {
            return null;
        }

        /**
         * A group tab's ✕ (as Board's): its started accounts stopped after the usual question (exit at a portal or base,
         * close at once, or cancel); {@code false} — cancelled, the tab stays. None to stop: {@code true} at once.
         */
        default boolean stopGroup(String group, List<String> started) {
            return true;
        }

        /** A stopped account off the «All» and group tiles (as closing its tab in Board); started again — back. */
        default void forget(String account) {
        }

        /** Opens the account's config for editing ({@code view} as in {@link #tools}). */
        default void editConfig(JComponent view) {
        }
    }

    private final Host host;
    /** The manager as the pages see it: the same, but an account opens in Deck's own tab. */
    private final Host local;
    private final javax.swing.JTabbedPane tabs = new javax.swing.JTabbedPane() {
        @Override
        public void updateUI() {
            setUI(new DeckTabsUI()); // also after a new look and feel (the theme switched)
        }
    };

    /** Width of every tab when they are of one width (the iBot window, map only). */
    static final int EVEN_TAB = 140;

    /**
     * Deck's tabs: rows that never trade places (the chosen tab's row was moved next to the content, the order jumbled)
     * and, when asked ({@code deck.evenTabs}), every tab of one width with the rows not stretched to the edge (a lone
     * tab filled a whole row) — user's wish 2026-12-05.
     */
    static final class DeckTabsUI extends com.formdev.flatlaf.ui.FlatTabbedPaneUI {
        private boolean even() {
            return Boolean.TRUE.equals(tabPane.getClientProperty("deck.evenTabs"));
        }

        @Override
        protected boolean shouldRotateTabRuns(int placement) {
            return false;
        }

        @Override
        protected boolean shouldPadTabRun(int placement, int run) {
            return !even() && super.shouldPadTabRun(placement, run);
        }

        @Override
        protected int calculateTabWidth(int placement, int index, java.awt.FontMetrics metrics) {
            return even() ? EVEN_TAB : super.calculateTabWidth(placement, index, metrics);
        }

        /** «Map only»: no tab rows, the picker above chooses the tab (user's wish 2026-12-05). */
        private boolean hidden() {
            return Boolean.TRUE.equals(tabPane.getClientProperty("deck.noTabArea"));
        }

        @Override
        protected int calculateTabAreaHeight(int placement, int runs, int maxTabHeight) {
            return hidden() ? 0 : super.calculateTabAreaHeight(placement, runs, maxTabHeight);
        }

        @Override
        protected java.awt.Insets getContentBorderInsets(int placement) {
            return hidden() ? new java.awt.Insets(0, 0, 0, 0) : super.getContentBorderInsets(placement);
        }
    }

    /**
     * The tabs as one drop-down in «Map only» (user's wish 2026-12-05): a box with the chosen tab's dot, its name, «N/M»
     * and a chevron; a click lists every tab (an account's one can be closed from there). The rows of tabs took a third
     * of a small window, the map the rest.
     */
    final class TabPicker extends JComponent {
        static final int HEIGHT = 34;
        private boolean hover;

        TabPicker() {
            setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
            setToolTipText(orbit.app.I18n.t("Choose a tab"));
            addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mousePressed(java.awt.event.MouseEvent e) {
                    if (e.getX() <= 6 + boxWidth()) { // the box only, not the bar beside it
                        DeckStyle.show(menu(), TabPicker.this, 6, getHeight() - 2);
                    }
                }

                @Override
                public void mouseEntered(java.awt.event.MouseEvent e) {
                    hover = true;
                    repaint();
                }

                @Override
                public void mouseExited(java.awt.event.MouseEvent e) {
                    hover = false;
                    repaint();
                }
            });
            addMouseWheelListener(e -> {
                int n = tabs.getTabCount();
                if (n > 0) {
                    tabs.setSelectedIndex(Math.floorMod(tabs.getSelectedIndex() + (e.getWheelRotation() > 0 ? 1 : -1), n));
                    repaint();
                }
            });
        }

        private javax.swing.JPopupMenu menu() {
            javax.swing.JPopupMenu m = new javax.swing.JPopupMenu();
            for (int i = 0; i < tabs.getTabCount(); i++) {
                int at = i;
                javax.swing.JMenuItem it = new javax.swing.JMenuItem(tabs.getTitleAt(i), tabs.getIconAt(i));
                if (i == tabs.getSelectedIndex()) {
                    it.setFont(it.getFont().deriveFont(java.awt.Font.BOLD));
                }
                it.addActionListener(e -> {
                    tabs.setSelectedIndex(at);
                    repaint();
                });
                m.add(it);
            }
            java.awt.Component now = tabs.getSelectedComponent();
            if (now instanceof AccountTab || groupOf(now) != null) {
                m.addSeparator();
                m.add(new javax.swing.JMenuItem(orbit.app.I18n.t("Close the tab") + " «" + tabs.getTitleAt(tabs.getSelectedIndex())
                        + "»")).addActionListener(e -> {
                            close(now);
                            repaint();
                        });
            }
            return m;
        }

        @Override
        public java.awt.Dimension getPreferredSize() {
            return new java.awt.Dimension(200, HEIGHT);
        }

        /**
         * The box as wide as the longest tab's name needs (a chosen tab never changes its width), at least 240 px, never
         * wider than the window — not the window's whole width (user's wish 2026-12-05).
         */
        int boxWidth() {
            java.awt.FontMetrics fb = getFontMetrics(getFont().deriveFont(java.awt.Font.BOLD, 13f));
            int longest = 0;
            for (int i = 0; i < tabs.getTabCount(); i++) {
                longest = Math.max(longest, fb.stringWidth(tabs.getTitleAt(i)));
            }
            int want = longest + 12 + 18 + 70 + 34; // dot, name, «N/M», chevron
            return Math.max(240, Math.min(want, Math.max(240, getWidth() - 12)));
        }

        @Override
        protected void paintComponent(java.awt.Graphics g0) {
            java.awt.Graphics2D g = (java.awt.Graphics2D) g0.create();
            g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(java.awt.RenderingHints.KEY_TEXT_ANTIALIASING, java.awt.RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            DeckPalette p = DeckPalette.p();
            g.setColor(p.surface());
            g.fillRect(0, 0, getWidth(), getHeight());
            int x = 6;
            int y = 4;
            int w = Math.min(boxWidth(), getWidth() - 12);
            int h = getHeight() - 8;
            g.setColor(hover ? p.hover() : p.field());
            g.fillRoundRect(x, y, w - 1, h - 1, 10, 10);
            g.setColor(hover ? p.accent() : orbit.app.gui.Theme.CONTROL_BORDER);
            g.drawRoundRect(x, y, w - 1, h - 1, 10, 10);
            int i = tabs.getSelectedIndex();
            String title = i < 0 ? "" : tabs.getTitleAt(i);
            javax.swing.Icon icon = i < 0 ? null : tabs.getIconAt(i);
            int tx = x + 12;
            if (icon != null) {
                icon.paintIcon(this, g, tx, y + (h - icon.getIconHeight()) / 2);
                tx += icon.getIconWidth() + 8;
            }
            java.awt.Font bold = getFont().deriveFont(java.awt.Font.BOLD, 13f);
            java.awt.Font plain = getFont().deriveFont(12f);
            String count = (i + 1) + "/" + tabs.getTabCount();
            java.awt.FontMetrics fb = g.getFontMetrics(bold);
            java.awt.FontMetrics fp = g.getFontMetrics(plain);
            int room = x + w - 34 - fp.stringWidth(count) - 10 - tx;
            String shown = title;
            if (fb.stringWidth(shown) > room) {
                while (shown.length() > 1 && fb.stringWidth(shown + "…") > room) {
                    shown = shown.substring(0, shown.length() - 1);
                }
                shown += "…";
            }
            int base = y + (h + fb.getAscent() - fb.getDescent()) / 2;
            g.setFont(bold);
            g.setColor(p.text());
            g.drawString(shown, tx, base);
            g.setFont(plain);
            g.setColor(p.dim());
            g.drawString(count, x + w - 30 - fp.stringWidth(count), base);
            int cx = x + w - 16;
            int cy = y + h / 2 - 1;
            g.setColor(hover ? p.accent() : p.dim());
            g.setStroke(new java.awt.BasicStroke(1.8f, java.awt.BasicStroke.CAP_ROUND, java.awt.BasicStroke.JOIN_ROUND));
            g.drawLine(cx - 4, cy - 2, cx, cy + 2);
            g.drawLine(cx, cy + 2, cx + 4, cy - 2);
            g.dispose();
        }
    }
    /** The look's content: the tab picker (in «Map only») over the tabs. */
    private final javax.swing.JPanel root = new javax.swing.JPanel(new java.awt.BorderLayout());
    private final TabPicker picker = new TabPicker();
    private final AccountsPage accounts;
    private final TilesPage tiles;
    /** A tab per group (after «All»), its tiles only. */
    private final java.util.Map<String, TilesPage> groups = new java.util.LinkedHashMap<>();
    /** The accounts' own tabs, opened by a double click or the menu, closed by their ✕. */
    private final java.util.Map<String, AccountTab> opened = new java.util.LinkedHashMap<>();
    private final Timer timer;
    private boolean disposed;
    private final Runnable unlistenView;
    /** The iBot look: Deck in the old iBot's narrow window of a fixed size. */
    private final boolean ibot;

    /** The iBot look's window (user's choice 2026-12-05): narrow and of a fixed size, as the old iBot's. */
    public static final int IBOT_WIDTH = 430;
    public static final int IBOT_HEIGHT = 860;

    public DeckView(Host host) {
        this(host, false);
    }

    /** @param ibot the iBot look: the narrow fixed window, the pages compact, the account as its card */
    public DeckView(Host host, boolean ibot) {
        this.host = host;
        this.ibot = ibot;
        this.local = (Host) java.lang.reflect.Proxy.newProxyInstance(Host.class.getClassLoader(), new Class<?>[] {Host.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("openAccount")) {
                        open((String) args[0]);
                        return null;
                    }
                    try {
                        return method.invoke(host, args);
                    } catch (java.lang.reflect.InvocationTargetException e) {
                        throw e.getCause();
                    }
                });
        tabs.putClientProperty("JTabbedPane.tabType", "card");
        // the tabs in rows when they do not fit (as the old iBot), not one row scrolled by arrows (user's wish 2026-12-05)
        tabs.setTabLayoutPolicy(javax.swing.JTabbedPane.WRAP_TAB_LAYOUT);
        tabs.putClientProperty("JTabbedPane.tabCloseCallback",
                (java.util.function.BiConsumer<javax.swing.JTabbedPane, Integer>) (t, i) -> close(t.getComponentAt(i)));
        accounts = new AccountsPage(local, ibot ? ViewMode.IBOT : ViewMode.DECK);
        tabs.addTab(orbit.app.I18n.t("Accounts"), accounts.component());
        tiles = new TilesPage(local, null);
        tabs.addTab(orbit.app.I18n.t("All"), tiles.component());
        refresh();
        DeckStyle.apply(tabs);
        root.add(picker, java.awt.BorderLayout.NORTH);
        root.add(tabs, java.awt.BorderLayout.CENTER);
        picker.setVisible(false);
        tabs.addChangeListener(e -> {
            updatePicker(); // an account's tab or another one
            picker.repaint();
        });
        root.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                updatePicker(); // the window made small or big
            }
        });
        timer = new Timer(1_000, e -> {
            refresh();
            picker.repaint(); // the dots and counts in the box
        });
        timer.start();
        // map only (the account view's own way) changes the tabs and the account's tab
        unlistenView = orbit.app.gui.ViewSettings.shared().onChange(() -> javax.swing.SwingUtilities.invokeLater(this::applyWindow));
        applyWindow(); // at once: the pages compact before they are first shown
    }

    /** Map only now (every part around the map hidden in the account view). */
    static boolean mapOnly() {
        return orbit.app.gui.ViewSettings.shared().mapOnlyNow();
    }

    /**
     * The window's way applied: in «Map only» and the iBot window the tabs all of one middle width (user's wish
     * 2026-12-05); in the iBot window the pages compact and the window fixed at its size.
     */
    void applyWindow() {
        if (disposed) {
            return;
        }
        boolean even = ibot || mapOnly();
        tabs.putClientProperty("deck.evenTabs", even);
        updatePicker();
        accounts.compact(ibot);
        tiles.compact(ibot);
        groups.values().forEach(g -> g.compact(ibot));
        opened.values().forEach(AccountTab::choose);
        host.fixWindow(ibot);
        tabs.revalidate();
        tabs.repaint();
    }

    /** Narrower than this, the window is small: an account's map tab gets the picker instead of the tab rows. */
    static final int SMALL_WIDTH = 1000;

    /**
     * One picker instead of the rows of tabs only in «Map only», on an account's own tab, in a small window (user's wish
     * 2026-12-05): there the rows took a third of the map's room; everywhere else the tabs as always. By the width
     * alone — the height is the map's fitting's, and following it the picker would come and go.
     */
    void updatePicker() {
        // the iBot window: always the picker — its narrow window had two or three rows of tabs and did not fit on a
        // laptop's screen (seen live 2026-12-05 on Windows)
        boolean pick = ibot || mapOnly() && tabs.getSelectedComponent() instanceof AccountTab
                && root.getWidth() > 0 && root.getWidth() < SMALL_WIDTH;
        if (pick != picker.isVisible() || pick != Boolean.TRUE.equals(tabs.getClientProperty("deck.noTabArea"))) {
            tabs.putClientProperty("deck.noTabArea", pick);
            picker.setVisible(pick);
            tabs.revalidate();
            root.revalidate();
            root.repaint();
        }
    }

    /** The picker shown now (tests). */
    boolean pickerShown() {
        return picker.isVisible();
    }

    /** The look's tabs. */
    public JComponent component() {
        return tabs;
    }

    /** The look's content, to put in the manager's frame: the tabs, with the picker over them in «Map only». */
    public JComponent view() {
        return root;
    }

    /**
     * The account view whose map fills the chosen tab in «Map only» — the window is fitted to its shape, as Board does
     * (it stopped when Classic came, seen live 2026-12-05), the iBot window too — or {@code null}: another tab, the card.
     */
    public JComponent mapToFit() {
        if (!mapOnly() || !(tabs.getSelectedComponent() instanceof AccountTab t) || t.narrowShown()) {
            return null;
        }
        return t.wide;
    }

    /** {@code r} run when another tab is chosen (the manager fits the window again). */
    public void onTabChange(Runnable r) {
        tabs.addChangeListener(e -> r.run());
    }

    /** Stops its timers and lets its views go: the look is left (another look shown, or the window built again). */
    public void dispose() {
        disposed = true;
        timer.stop();
        unlistenView.run();
        host.fixWindow(false); // Radar (or Deck built anew, which fixes it again) has a free window
        tiles.dispose();
        groups.values().forEach(TilesPage::dispose);
        groups.clear();
        opened.values().forEach(AccountTab::dispose);
        opened.clear();
    }

    /** Deck in the iBot look. */
    public boolean ibot() {
        return ibot;
    }

    boolean disposed() {
        return disposed;
    }

    AccountsPage accounts() {
        return accounts;
    }

    TilesPage tiles() {
        return tiles;
    }

    java.util.Set<String> groupTabs() {
        return groups.keySet();
    }

    java.util.Set<String> accountTabs() {
        return opened.keySet();
    }

    void refresh() {
        if (disposed) {
            return;
        }
        List<AccountRow> rows = host.rows();
        accounts.refresh();
        tiles.refresh();
        refreshGroups(rows);
        groups.values().forEach(TilesPage::refresh);
        opened.values().forEach(AccountTab::refresh);
        refreshTitles(rows);
    }

    /** A tab per group in use, after «All», in the groups' order; a group gone loses its tab. */
    private void refreshGroups(List<AccountRow> rows) {
        // a group's tab appears as Board's does (user's wish 2026-12-06): once one of its accounts is started this run,
        // and stays (stopped ones included) till closed
        java.util.TreeSet<String> now = new java.util.TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        rows.stream().filter(r -> r.running() || r.started()).map(AccountRow::group).filter(g -> !g.isEmpty())
                .forEach(now::add);
        // closed groups: gone once all their accounts stopped, back when one of them starts
        for (String g : List.copyOf(closingGroups)) {
            if (rows.stream().noneMatch(r -> r.group().equals(g) && r.running())) {
                closingGroups.remove(g);
                closedGroups.add(g);
            }
        }
        closedGroups.removeIf(g -> rows.stream().anyMatch(r -> r.group().equals(g) && r.running()));
        now.removeAll(closedGroups);
        for (String g : List.copyOf(groups.keySet())) {
            if (!now.contains(g)) {
                TilesPage p = groups.remove(g);
                tabs.remove(p.component());
                p.dispose();
            }
        }
        int at = 2;
        for (String g : now) {
            TilesPage p = groups.get(g);
            if (p == null) {
                p = new TilesPage(local, g);
                p.compact(ibot);
                DeckStyle.apply(p.component());
                groups.put(g, p);
                p.component().putClientProperty("JTabbedPane.tabClosable", true);
                p.component().putClientProperty("JTabbedPane.tabCloseToolTipText",
                        orbit.app.I18n.t("Close the group tab (accounts in game — log out at a portal or base, or close at once)"));
                tabs.insertTab(g, null, p.component(), orbit.app.I18n.t("The group's accounts"), at);
            }
            at++;
        }
    }

    /** The tabs' dots: a group's worst state, an account's own. */
    private void refreshTitles(List<AccountRow> rows) {
        for (int i = 0; i < tabs.getTabCount(); i++) {
            java.awt.Component c = tabs.getComponentAt(i);
            for (java.util.Map.Entry<String, TilesPage> e : groups.entrySet()) {
                if (e.getValue().component() == c) {
                    List<AccountRow> in = rows.stream().filter(r -> r.group().equals(e.getKey())).toList();
                    tabs.setIconAt(i, new AccountsPage.Dot(groupColor(in)));
                    tabs.setTitleAt(i, e.getKey() + "  " + in.stream().filter(AccountRow::running).count() + "/" + in.size());
                }
            }
            for (java.util.Map.Entry<String, AccountTab> e : opened.entrySet()) {
                if (e.getValue() == c) {
                    rows.stream().filter(r -> r.name().equals(e.getKey())).findFirst()
                            .ifPresent(r -> tabs.setIconAt(tabs.indexOfComponent(c), new AccountsPage.Dot(r.color())));
                }
            }
        }
    }

    private static java.awt.Color groupColor(List<AccountRow> in) {
        if (in.stream().anyMatch(r -> r.problem() != null)) {
            return new java.awt.Color(0xe0605a);
        }
        if (in.stream().anyMatch(AccountRow::running)) {
            return new java.awt.Color(0x34d399);
        }
        return new java.awt.Color(0x7c8799);
    }

    /** The account's own tab in Deck (made once, kept till its ✕), selected. */
    void open(String account) {
        AccountTab tab = opened.get(account);
        if (tab == null) {
            tab = new AccountTab(account);
            tab.putClientProperty("JTabbedPane.tabClosable", true);
            opened.put(account, tab);
            tabs.addTab(account, tab);
            refreshTitles(host.rows());
        }
        tabs.setSelectedComponent(tab);
    }

    /** Group tabs closed by their ✕: back when one of the group's accounts starts again. */
    private final java.util.Set<String> closedGroups = new java.util.HashSet<>();
    /** Group tabs closed while their accounts were still leaving the game: they go once all have stopped. */
    private final java.util.Set<String> closingGroups = new java.util.HashSet<>();

    /** The group of a group tab's page, or {@code null}. */
    private String groupOf(java.awt.Component c) {
        for (java.util.Map.Entry<String, TilesPage> e : groups.entrySet()) {
            if (e.getValue().component() == c) {
                return e.getKey();
            }
        }
        return null;
    }

    /**
     * A group tab's ✕, as Board's (user's choice 2026-12-05): its started accounts stopped after the usual question,
     * then the tab goes — at once with none in game, else once all have left; it is back when one of them starts.
     */
    void closeGroup(String g) {
        List<String> started = host.rows().stream().filter(r -> r.group().equals(g) && r.running()).map(AccountRow::name).toList();
        if (!started.isEmpty() && !host.stopGroup(g, started)) {
            return; // cancelled
        }
        if (started.isEmpty()) {
            closedGroups.add(g);
        } else {
            closingGroups.add(g);
        }
        refresh();
    }

    private void close(java.awt.Component c) {
        String g = groupOf(c);
        if (g != null) {
            closeGroup(g);
            return;
        }
        for (java.util.Map.Entry<String, AccountTab> e : List.copyOf(opened.entrySet())) {
            if (e.getValue() == c) {
                opened.remove(e.getKey());
                tabs.remove(c);
                e.getValue().dispose();
            }
        }
    }

    /**
     * An account's tab: the program's full account view (map, cards, log) when the window is wide, the big card of
     * «All» (map, configuration, bars, tabs) when it is narrow (user's wish 2026-12-05); switched as the width changes.
     */
    final class AccountTab extends javax.swing.JPanel {
        private final java.awt.CardLayout cards = new java.awt.CardLayout();
        private final JComponent wide;
        private final TilesPage narrow;
        private boolean narrowShown;

        AccountTab(String account) {
            setLayout(cards);
            wide = DeckStyle.keep(host.accountView(account)); // the program's own account view keeps its look
            narrow = TilesPage.single(local, account, wide);
            add(wide, "wide");
            add(narrow.component(), "narrow");
            addComponentListener(new java.awt.event.ComponentAdapter() {
                @Override
                public void componentResized(java.awt.event.ComponentEvent e) {
                    choose();
                }
            });
            narrow.refresh();
            DeckStyle.apply(this);
        }

        void choose() {
            // the iBot window and show all: the account screen (the map and the card side by side or one over the
            // other, as the window's shape allows — nothing of it scrolls but the card's tabs; user's wish 2026-12-05);
            // map only: the account view, its map alone, as before
            // «Map only» in the iBot window too (user's wish 2026-12-05): the map alone, the window shrunk to its shape
            boolean n = !mapOnly();
            if (n != narrowShown) {
                narrowShown = n;
                cards.show(this, n ? "narrow" : "wide");
                if (n) {
                    narrow.refresh();
                }
            }
        }

        boolean narrowShown() {
            return narrowShown;
        }

        void refresh() {
            if (narrowShown) {
                narrow.refresh();
            }
        }

        void dispose() {
            host.dropView(wide);
            narrow.dispose();
        }
    }

    AccountTab accountTab(String account) {
        return opened.get(account);
    }

    /** The look's switch, the same in both looks: choosing the other one shows it at once and keeps the choice. */
    public static JComboBox<ViewMode> switcher(ViewMode now, java.util.function.Consumer<ViewMode> show) {
        JComboBox<ViewMode> box = new JComboBox<>(ViewMode.values());
        box.setSelectedItem(now);
        box.setToolTipText(orbit.app.I18n.t("The manager's look: switches at once, the accounts keep playing"));
        box.addActionListener(e -> {
            if (box.getSelectedItem() instanceof ViewMode m && m != now) {
                ViewMode.choose(m);
                SwingUtilities.invokeLater(() -> {
                    show.accept(m); // after the list has closed
                    box.setSelectedItem(now); // this look's own switch, right again when the look comes back
                });
            }
        });
        return box;
    }
}
