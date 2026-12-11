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

        /** Sets, changes or removes the vault's master password. */
        default void masterPassword() {
        }

        /** The gear's settings window: language, look, theme, updates. */
        default void settings() {
        }

        /** The account keeps a tab of its own though it has a group (Board's pin). */
        default boolean pinned(String account) {
            return false;
        }

        /** The pin taken off (a grouped account's tab closed by its ✕, as Board does). */
        default void unpin(String account) {
        }

        /**
         * An ungrouped account's tab closed by its ✕, as Board does: the account stops (after the usual question when it
         * is in the game) and leaves this run's tabs; {@code false} = cancelled, the tab stays.
         */
        default boolean closeAccountTab(String account) {
            return true;
        }

        /** The account tab's tooltip (Board's: pilot, server, group, config, what it does), {@code null} = none. */
        default String tabTooltip(String account) {
            return null;
        }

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
     * tab filled a whole row).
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

        /** «Map only»: no tab rows, the picker above chooses the tab. */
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

        /** Hidden tabs are never under the mouse (their laid-out places lie over the page's top: see TabHeader.NoAreaUI). */
        @Override
        public int tabForCoordinate(javax.swing.JTabbedPane pane, int x, int y) {
            return hidden() ? -1 : super.tabForCoordinate(pane, x, y);
        }
    }

    /** The look's content: the tabs' header (docs/UI.md «Tabs») over the tabs, whose own tab area is hidden. */
    private final javax.swing.JPanel root = new javax.swing.JPanel(new java.awt.BorderLayout());
    private final TabHeader picker = new TabHeader(tabs, c -> c instanceof AccountTab, DeckStyle::apply);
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

    /** The iBot look's window: narrow and of a fixed size, as the old iBot's. */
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
        // the tabs in rows when they do not fit (as the old iBot), not one row scrolled by arrows
        tabs.setTabLayoutPolicy(javax.swing.JTabbedPane.WRAP_TAB_LAYOUT);
        tabs.putClientProperty("JTabbedPane.tabCloseCallback",
                (java.util.function.BiConsumer<javax.swing.JTabbedPane, Integer>) (t, i) -> close(t.getComponentAt(i)));
        accounts = new AccountsPage(local, ibot ? ViewMode.IBOT : ViewMode.DECK);
        tabs.addTab(orbit.app.I18n.t("Accounts"), accounts.component());
        tiles = new TilesPage(local, null);
        // «All» as Board's: there once an account has been started this run (refreshGroups)
        refresh();
        DeckStyle.apply(tabs);
        root.add(picker, java.awt.BorderLayout.NORTH);
        root.add(tabs, java.awt.BorderLayout.CENTER);
        tabs.putClientProperty("deck.noTabArea", true); // the header shows the tabs
        picker.forcePicker(ibot); // the iBot window: always the selector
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
     * The window's way applied: in «Map only» and the iBot window the tabs all of one middle width;
     * in the iBot window the pages compact and the window fixed at its size.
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

    /** Narrower than this, the window is small: the header is the selector. */
    static final int SMALL_WIDTH = TabHeader.SMALL_WIDTH;

    /** The header follows the width by itself; called when the window changed (and by tests). */
    void updatePicker() {
        picker.setSize(root.getWidth(), picker.getHeight());
        picker.choose();
    }

    /** The selector shown now (tests). */
    boolean pickerShown() {
        return picker.pickerShown();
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
        openStarted(rows);
        groups.values().forEach(TilesPage::refresh);
        opened.values().forEach(AccountTab::refresh);
        refreshTitles(rows);
        picker.sync(); // the header at once, not at its next check
    }

    /** A tab per group in use, after «All», in the groups' order; a group gone loses its tab. */
    private void refreshGroups(List<AccountRow> rows) {
        // a group's tab appears as Board's does: once one of its accounts is started this run,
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
        boolean anyStarted = rows.stream().anyMatch(r -> r.running() || r.started());
        int allAt = tabs.indexOfComponent(tiles.component());
        if (anyStarted && allAt < 0) {
            tabs.insertTab(orbit.app.I18n.t("All"), null, tiles.component(), null, 1);
        } else if (!anyStarted && allAt >= 0) {
            tabs.remove(tiles.component());
        }
        int at = anyStarted ? 2 : 1;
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

    /**
     * As Board's tabs: every account started this run gets its own tab at once, not selected — a grouped one too, beside
     * its group's tab; one whose tab was closed gets it again when it is started again.
     */
    private void openStarted(List<AccountRow> rows) {
        for (AccountRow r : rows) {
            if (r.running() && !wasRunning.contains(r.name())) {
                shut.remove(r.name()); // started (again): its tab comes back
            }
            if (r.running()) {
                wasRunning.add(r.name());
            } else {
                wasRunning.remove(r.name());
            }
            if ((r.running() || r.started()) && !opened.containsKey(r.name()) && !shut.contains(r.name())) {
                add(r.name());
            }
        }
    }

    /** The accounts running at the last refresh (a new start brings a closed tab back). */
    private final java.util.Set<String> wasRunning = new java.util.HashSet<>();

    /** Accounts whose own tab was closed by its ✕ this run (not opened again by itself till they start again). */
    private final java.util.Set<String> shut = new java.util.HashSet<>();

    /** The tabs' titles and dots as Board's: «group · N started», «name · server»; a group's worst state, an account's own. */
    private void refreshTitles(List<AccountRow> rows) {
        for (int i = 0; i < tabs.getTabCount(); i++) {
            java.awt.Component c = tabs.getComponentAt(i);
            for (java.util.Map.Entry<String, TilesPage> e : groups.entrySet()) {
                if (e.getValue().component() == c) {
                    List<AccountRow> in = rows.stream().filter(r -> r.group().equals(e.getKey())).toList();
                    List<String> started = in.stream().filter(r -> r.running() || r.started()).map(AccountRow::name).toList();
                    tabs.setIconAt(i, new AccountsPage.Dot(groupColor(in)));
                    set(i, e.getKey() + " · " + started.size(),
                            orbit.app.I18n.t("Group «") + e.getKey() + "»: " + String.join(", ", started));
                }
            }
            for (java.util.Map.Entry<String, AccountTab> e : opened.entrySet()) {
                if (e.getValue() == c) {
                    int at = i;
                    rows.stream().filter(r -> r.name().equals(e.getKey())).findFirst().ifPresent(r -> {
                        tabs.setIconAt(at, new AccountsPage.Dot(r.color()));
                        set(at, r.server().isEmpty() ? r.name() : r.name() + " · " + r.server(), host.tabTooltip(r.name()));
                    });
                }
            }
        }
    }

    /** A title and tooltip, written only when they changed (no relayout every second). */
    private void set(int i, String title, String tip) {
        if (!title.equals(tabs.getTitleAt(i))) {
            tabs.setTitleAt(i, title);
        }
        if (!java.util.Objects.equals(tip, tabs.getToolTipTextAt(i))) {
            tabs.setToolTipTextAt(i, tip);
        }
    }

    /** A group's light as the rows' (docs/UI.md «Status colours»): red, else yellow, else green, else grey. */
    private static java.awt.Color groupColor(List<AccountRow> in) {
        java.awt.Color bad = new java.awt.Color(0xff6b5b);
        java.awt.Color link = new java.awt.Color(0xf59e0b);
        if (in.stream().anyMatch(r -> r.problem() != null || bad.equals(r.color()))) {
            return bad;
        }
        if (in.stream().anyMatch(r -> link.equals(r.color()))) {
            return link;
        }
        if (in.stream().anyMatch(AccountRow::running)) {
            return new java.awt.Color(0x34d399);
        }
        return new java.awt.Color(0x7c8799);
    }

    /** The account's own tab in Deck (made once, kept till its ✕), selected. */
    void open(String account) {
        shut.remove(account);
        tabs.setSelectedComponent(add(account));
    }

    /** The account's tab, made when missing, not selected. */
    private AccountTab add(String account) {
        AccountTab tab = opened.get(account);
        if (tab == null) {
            tab = new AccountTab(account);
            tab.putClientProperty("JTabbedPane.tabClosable", true);
            opened.put(account, tab);
            tabs.addTab(account, tab);
            refreshTitles(host.rows());
        }
        return tab;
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
     * A group tab's ✕, as Board's: its started accounts stopped after the usual question,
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

    /** A tab's ✕ (tests). */
    void closeForTest(java.awt.Component c) {
        close(c);
    }

    private void close(java.awt.Component c) {
        String g = groupOf(c);
        if (g != null) {
            closeGroup(g);
            return;
        }
        for (java.util.Map.Entry<String, AccountTab> e : List.copyOf(opened.entrySet())) {
            if (e.getValue() == c) {
                String name = e.getKey();
                // as Board's ✕: a grouped account's tab is only hidden (it goes on, seen on its group's tab, the pin
                // off); an ungrouped one stops after the usual question, cancelled — the tab stays
                boolean grouped = host.rows().stream().anyMatch(r -> r.name().equals(name) && !r.group().isEmpty());
                if (grouped) {
                    host.unpin(name);
                } else if (!host.closeAccountTab(name)) {
                    return;
                }
                shut.add(name);
                opened.remove(name);
                tabs.remove(c);
                e.getValue().dispose();
            }
        }
    }

    /**
     * An account's tab: the program's full account view (map, cards, log) when the window is wide, the big card of
     * «All» (map, configuration, bars, tabs) when it is narrow; switched as the width changes.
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
            // other, as the window's shape allows — nothing of it scrolls but the card's tabs);
            // map only: the account view, its map alone, as before
            // «Map only» in the iBot window too: the map alone, the window shrunk to its shape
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
}
