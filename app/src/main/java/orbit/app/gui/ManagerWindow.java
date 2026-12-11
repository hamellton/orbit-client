package orbit.app.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Toolkit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import javax.swing.WindowConstants;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import orbit.app.WorldFeed;
import orbit.auth.proxy.ProxyRoute;
import orbit.config.AccountSettings;
import orbit.secrets.Account;
import orbit.secrets.ProxySpec;
import orbit.secrets.Vault;
import orbit.secrets.VaultException;
import orbit.world.WorldSnapshot;

/**
 * The account manager (a common account list): every account of the vault with its server, proxy,
 * config, timetable, state and session results; add, edit, remove, proxy check; start and stop each or
 * all without restarting the program. A started account gets its tab (map, cards, log), the All tab shows them
 * side by side. Closing the window logs every running account out at a portal first.
 */
public final class ManagerWindow {

    private static final Color BAD = AccountStatus.Colors.BAD;

    /** A state's colour as words in the table: as it is on the dark ground, darker on the light one. */
    static Color words(Color c) {
        return LogPanel.ink(c);
    }
    /** Columns of the account table. */
    static final int C_PICK = 0, C_NAME = 1, C_GROUP = 2, C_LOGIN = 3, C_SERVER = 4, C_PROXY = 5, C_CONFIG = 6, C_MODULE = 7,
            C_GOAL = 8, C_SCHEDULE = 9, C_STATE = 10, C_SESSION = 11, C_RESULTS = 12;

    private final Vault vault;
    private final Function<String, ManagedAccount> factory;
    /** The accounts' runners: the bots themselves, kept when the window is built again for another language. */
    private final Map<String, ManagedAccount> managed;
    /** Built again for another language ({@link #relanguage}): this one's timers and listeners do nothing more. */
    private boolean retired;
    private Timer refreshTimer;
    private Timer titleTimer;
    private Runnable onClosed = () -> { };
    private java.awt.event.WindowListener closer;
    private Runnable viewUnlisten = () -> { };
    /** Deck over this manager while it is chosen (docs/DECK.md); {@code null} under Radar. */
    private orbit.app.gui.deck.DeckView deck;
    /** Made in {@link #show}: none in tests and snapshots (no screen there). */
    private JFrame frame;
    final JTabbedPane pane = new JTabbedPane() {
        @Override
        public void updateUI() {
            setUI(new orbit.app.gui.deck.TabHeader.NoAreaUI()); // the header above shows the tabs (also after a theme)
        }
    };
    /** The tabs' header (docs/UI.md «Tabs»): the leading tabs fixed, the accounts' in a scrolled row; small — a selector. */
    final orbit.app.gui.deck.TabHeader header = new orbit.app.gui.deck.TabHeader(pane, c -> c instanceof AccountView);
    /** Board's content: the header over the tabs. */
    private final JPanel board = new JPanel(new BorderLayout());
    final Model model = new Model();
    private final JTable table = new JTable(model);
    private final javax.swing.table.TableRowSorter<Model> sorter = new javax.swing.table.TableRowSorter<>(model);
    private final JLabel hint = new JLabel(" ");
    /** Groups, pinned accounts and start sets (docs/PLAN.md «Manager: groups»). */
    final ManagerGroups groups = ManagerGroups.openDefault();
    /** The accounts' tabs by groups (after «Accounts»), the same as in the bot's window. */
    final GroupedTabs grouped;
    private final javax.swing.JTextField search = new javax.swing.JTextField(16);
    private final javax.swing.JComboBox<String> groupFilter = new javax.swing.JComboBox<>();
    private final javax.swing.JComboBox<String> stateFilter = new javax.swing.JComboBox<>(
            new String[] {orbit.app.I18n.t("All"), orbit.app.I18n.t("Running"), orbit.app.I18n.t("Stopped ones"), orbit.app.I18n.t("With problems")});
    private final javax.swing.JComboBox<String> serverFilter = new javax.swing.JComboBox<>();
    private final javax.swing.JComboBox<String> moduleFilter = new javax.swing.JComboBox<>();
    /** Translated anew after a change of the window's language; the same object within one language. */
    static String ANY() {
        return orbit.world.I18n.cached("orbit/app/gui/ManagerWindow.java#ANY", () -> orbit.app.I18n.t("All"));
    }
    /** Translated anew after a change of the window's language; the same object within one language. */
    static String NO_GROUP() {
        return orbit.world.I18n.cached("orbit/app/gui/ManagerWindow.java#NO_GROUP", () -> orbit.app.I18n.t("No group"));
    }
    /** The config → module names, read again every half minute (the list refreshes each second). */
    private final Map<String, String> moduleOf = new java.util.HashMap<>();
    private long modulesAt;
    /**
     * Accounts left out of the start-ticked button (unticked), kept in {@code local/manager.properties}; new accounts
     * are ticked. Another file with {@code -Dorbit.manager.file=…}.
     */
    java.nio.file.Path picksFile = java.nio.file.Path.of(System.getProperty("orbit.manager.file", "local/manager.properties"));

    ManagerWindow(Vault vault, Function<String, ManagedAccount> factory) {
        this(vault, factory, new LinkedHashMap<>());
    }

    private ManagerWindow(Vault vault, Function<String, ManagedAccount> factory, Map<String, ManagedAccount> managed) {
        this.managed = managed;
        this.vault = vault;
        this.factory = factory;
        orbit.app.gui.config.AccountNames.source(() -> new ArrayList<>(vault.accounts().keySet()));
        model.onPick = this::savePicks;
        pane.putClientProperty("JTabbedPane.tabType", "card");
        board.add(header, BorderLayout.NORTH);
        board.add(pane, BorderLayout.CENTER);
        pane.addTab(orbit.app.I18n.t("Accounts"), accountsPage());
        grouped = new GroupedTabs(pane, 1, groups, true);
        grouped.groupActions = (g, start) -> {
            if (start) {
                startGroupNamed(g);
            } else {
                stopGroupNamed(g);
            }
        };
        pane.putClientProperty("JTabbedPane.tabCloseCallback",
                (java.util.function.BiConsumer<JTabbedPane, Integer>) (p, index) -> closeTab(index));
    }

    /** The window's content drawn into an image without showing it (to check the look). */
    public static java.awt.image.BufferedImage snapshot(Vault vault, Function<String, ManagedAccount> factory,
                                                        List<String> start, int select, int width, int height) {
        Theme.setup();
        ManagerWindow w = new ManagerWindow(vault, factory);
        w.refresh();
        start.forEach(n -> w.startOne(n, 0, false));
        w.pane.setSelectedIndex(Math.min(select, w.pane.getTabCount() - 1));
        return w.paint(width, height);
    }

    java.awt.image.BufferedImage paint(int width, int height) {
        board.setSize(width, height);
        for (int pass = 0; pass < 2; pass++) {
            layout(board);
            header.choose(); // the header's way by the width
            header.sync();
        }
        java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(width, height,
                java.awt.image.BufferedImage.TYPE_INT_RGB);
        java.awt.Graphics2D g = img.createGraphics();
        try {
            board.paint(g);
        } finally {
            g.dispose();
        }
        return img;
    }

    private static void layout(Component c) {
        c.doLayout();
        if (c instanceof java.awt.Container k) {
            for (Component child : k.getComponents()) {
                layout(child);
            }
        }
    }

    /**
     * Opens the window on the Swing thread.
     *
     * @param factory makes the account runner of a vault name (once per name)
     * @param onClosed runs when the window is gone and every account has stopped
     */
    public static void open(Vault vault, Function<String, ManagedAccount> factory, Runnable onClosed) {
        open(vault, factory, onClosed, List.of());
    }

    /** @param startNow accounts to start as soon as the window is up, a few seconds apart (unknown names are told) */
    public static void open(Vault vault, Function<String, ManagedAccount> factory, Runnable onClosed,
                            List<String> startNow) {
        SwingUtilities.invokeLater(() -> {
            Theme.setup();
            ManagerWindow w = new ManagerWindow(vault, factory);
            w.show(onClosed);
            w.startNow(startNow);
        });
    }

    /**
     * The accounts given at the start, logins spread out as the buttons do (15–45 s apart, by design: 5 s
     * apart is no person); the ones without a saved site session (a password login) last — a few password logins in a row
     * from one address bring the site's captcha.
     */
    private void startNow(List<String> names) {
        java.util.Random random = new java.util.Random();
        List<String> order = new ArrayList<>(names);
        order.sort(java.util.Comparator.comparing(n -> vault.accounts().containsKey(n) && vault.get(n).dosid() == null));
        long delay = 0;
        for (String n : order) {
            if (!model.names.contains(n)) {
                org.slf4j.LoggerFactory.getLogger(ManagerWindow.class).warn("Launch at startup: account «{}» none", n);
                continue;
            }
            String why = startOne(n, delay, false);
            org.slf4j.LoggerFactory.getLogger(ManagerWindow.class).info("Launch at startup: «{}» in {} s — {}", n,
                    delay / 1000, why == null ? "running" : why);
            if (why == null) {
                delay += 15_000 + random.nextInt(30_000);
            }
        }
    }

    private void show(Runnable onClosed) {
        this.onClosed = onClosed;
        frame = new JFrame(AppIcon.NAME);
        // the window's usual size first, then the look: the iBot look makes it narrow and fixed (it was made big again
        // after it, the iBot table in a wide window, seen live 2026-12-05)
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        frame.setMinimumSize(new Dimension(640, 360));
        frame.setSize(Math.min(1440, (int) (screen.width * 0.85)), Math.min(920, (int) (screen.height * 0.85)));
        frame.setLocationRelativeTo(null);
        showView();
        frame.setLocationRelativeTo(null); // centred at the size the look gave it
        frame.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        attach();
        JFrame f = frame;
        MinimapBackgrounds.onLoaded(() -> SwingUtilities.invokeLater(f::repaint));
        refresh();
        frame.setVisible(true);
        fitAtQuietMoments();
        if (model.names.isEmpty()) {
            SwingUtilities.invokeLater(this::add);
        }
    }

    /**
     * The chosen look in the frame (docs/DECK.md): Radar's tabs as they always were, or
     * Deck. Only what the frame shows changes: this manager — its refreshes, alerts, tabs and the accounts'
     * runners — goes on under both, so a switch stops nothing.
     */
    private void showView() {
        if (frame == null) {
            return;
        }
        orbit.app.gui.deck.ViewMode look = orbit.app.gui.deck.ViewMode.current();
        if (look != orbit.app.gui.deck.ViewMode.RADAR) {
            boolean ibot = look == orbit.app.gui.deck.ViewMode.IBOT; // Deck in the old iBot's window
            if (deck != null && deck.ibot() != ibot) {
                deck.dispose();
                deck = null;
            }
            if (deck == null) {
                deck = new orbit.app.gui.deck.DeckView(deckHost(), ibot);
                deck.onTabChange(() -> {
                    if (fitLater != null) {
                        fitLater.restart(); // another tab: the window fitted to its map in «Map only»
                    }
                });
            }
            frame.setContentPane(deck.view());
        } else {
            if (deck != null) {
                deck.dispose();
                deck = null;
            }
            frame.setContentPane(board);
        }
        frame.revalidate();
        frame.repaint();
    }

    /**
     * What Deck reads from this manager and asks of it: every action is this window's own method (the same
     * dialogs, checks and spreading of logins), run on the account as if its row were selected here.
     */
    private orbit.app.gui.deck.DeckView.Host deckHost() {
        return new orbit.app.gui.deck.DeckView.Host() {
            @Override
            public List<orbit.app.gui.deck.AccountRow> rows() {
                List<orbit.app.gui.deck.AccountRow> out = new ArrayList<>();
                for (String n : model.names) {
                    out.add(deckRow(n));
                }
                return out;
            }

            @Override
            public void show(orbit.app.gui.deck.ViewMode mode) {
                showView();
            }

            @Override
            public void start(List<String> accounts) {
                if (accounts.size() == 1) {
                    startOne(accounts.getFirst(), 0, true);
                } else {
                    startEach(accounts);
                }
            }

            @Override
            public void stop(List<String> accounts) {
                if (accounts.size() == 1) {
                    select(accounts.getFirst());
                    ManagerWindow.this.stop();
                    return;
                }
                List<ManagedAccount> running = accounts.stream().map(ManagerWindow.this::account)
                        .filter(a -> a.phase() != ManagedAccount.Phase.STOPPED).toList();
                if (!running.isEmpty()) {
                    StopDialog.stop(frame, orbit.app.I18n.t("Stop") + " (" + running.size() + ")", running, "");
                }
                refresh();
            }

            @Override
            public void pause(String account, boolean on) {
                orbit.bot.run.BotRunner r = account(account).feed().runner();
                if (r != null && r.takesOrders()) {
                    r.setPaused(on); // the account view's «Pause»: the module waits, the ship moves on map clicks only
                }
            }

            @Override
            public void startAll() {
                ManagerWindow.this.startAll();
            }

            @Override
            public void stopAll() {
                ManagerWindow.this.stopAll();
            }

            @Override
            public void add() {
                ManagerWindow.this.add();
            }

            @Override
            public void edit(String account) {
                select(account);
                ManagerWindow.this.edit();
            }

            @Override
            public void remove(String account) {
                select(account);
                ManagerWindow.this.remove();
            }

            @Override
            public void checkProxy(String account) {
                select(account);
                ManagerWindow.this.checkProxy();
            }

            @Override
            public void assignGroup(String account) {
                select(account);
                ManagerWindow.this.assignGroup();
            }

            @Override
            public void openAccount(String account) {
                if (grouped.views.containsKey(account)) {
                    // the account's tab is Radar's for now (docs/DECK.md, stage 5 brings its own)
                    orbit.app.gui.deck.ViewMode.choose(orbit.app.gui.deck.ViewMode.RADAR);
                    showView();
                    ManagerWindow.this.openAccount(account);
                } else {
                    edit(account);
                }
            }

            @Override
            public void switchConfig(String account, String config) {
                account(account).switchConfig(config);
                refresh();
            }

            @Override
            public void configs() {
                orbit.app.gui.config.ConfigWindow.open(orbit.config.ConfigStore.openDefault(), AccountSettings.DEFAULT_FILE, null);
            }

            @Override
            public void masterPassword() {
                MasterPasswordDialog.show(frame, vault);
            }

            @Override
            public void settings() {
                ManagerWindow.this.settings();
            }

            @Override
            public boolean pinned(String account) {
                return grouped.groups.pinned.contains(account);
            }

            @Override
            public void unpin(String account) {
                grouped.groups.setPinned(account, false);
            }

            @Override
            public boolean closeAccountTab(String account) {
                ManagedAccount a = account(account);
                if (a.phase() == ManagedAccount.Phase.RUNNING
                        && !StopDialog.stop(frame, orbit.app.I18n.t("Close the tab"), List.of(a), orbit.app.I18n.t("and close the tab"))) {
                    return false; // in game and cancelled
                }
                dropAccount(account);
                refresh();
                return true;
            }

            @Override
            public String tabTooltip(String account) {
                ManagedAccount a = account(account);
                return a == null ? null : GroupedTabs.tooltip(MainWindow.Tab.of(a), grouped.groups);
            }

            @Override
            public void lowGroup(String account) {
                LowGroupDialog.show(frame, new ArrayList<>(vault.accounts().keySet()), account);
            }

            @Override
            public javax.swing.JPopupMenu sets() {
                return presetsMenu();
            }

            @Override
            public JComponent languagePicker() {
                return ManagerWindow.this.languagePicker();
            }

            @Override
            public JComponent liveMap(String account) {
                return new MinimapPanel(account(account).feed(), false, () -> account(account).config());
            }

            @Override
            public JComponent minimap(String account) {
                return new MinimapPanel(account(account).feed(), true, () -> account(account).config());
            }

            @Override
            public orbit.app.gui.deck.AccountDetails details(String account) {
                return deckDetails(account);
            }

            @Override
            public JComponent accountView(String account) {
                return new AccountView(MainWindow.Tab.of(account(account)));
            }

            @Override
            public void forget(String account) {
                ManagedAccount a = account(account);
                if (a != null && a.phase() == ManagedAccount.Phase.STOPPED) {
                    dropAccount(account); // off «All» as Board's ✕ takes it off (started again — back)
                    refresh();
                }
            }

            @Override
            public boolean stopGroup(String group, List<String> started) {
                List<ManagedAccount> running = started.stream().map(ManagerWindow.this::account)
                        .filter(a -> a != null && a.phase() != ManagedAccount.Phase.STOPPED).toList();
                return running.isEmpty() || StopDialog.stop(frame, orbit.app.I18n.t("Close the group «") + group + "»",
                        running, orbit.app.I18n.t("and close the group's tab"));
            }

            @Override
            public JComponent overview(List<String> accounts, java.util.function.Consumer<String> open) {
                List<MainWindow.Tab> tabs = new ArrayList<>();
                List<String> names = new ArrayList<>();
                for (String n : accounts) {
                    ManagedAccount a = account(n);
                    if (a != null) {
                        tabs.add(MainWindow.Tab.of(a));
                        names.add(n);
                    }
                }
                return MainWindow.overview(tabs, i -> open.accept(names.get(i)));
            }

            @Override
            public javax.swing.JPopupMenu tools(JComponent view) {
                return view instanceof AccountView v ? v.tools() : null;
            }

            @Override
            public void editConfig(JComponent view) {
                if (view instanceof AccountView v) {
                    v.editConfig();
                }
            }

            @Override
            public void dropView(JComponent view) {
                if (view instanceof AccountView v) {
                    v.dispose();
                } else if (view instanceof LogPanel p) {
                    p.dispose();
                } else if (view instanceof TotalsView t) {
                    t.dispose();
                } else {
                    MainWindow.disposeOverview(view); // Radar's «All» page shown in Deck: its timers and log
                }
            }

            @Override
            public void retheme() {
                toggleTheme(); // every window's theme, Deck's too
            }

            @Override
            public void fixWindow(boolean ibot) {
                ManagerWindow.this.fixWindow(ibot);
            }

            @Override
            public java.util.Map<String, String> cardKinds() {
                return HudCardView.kinds();
            }

            @Override
            public JComponent card(String account, String kind) {
                ManagedAccount a = account(account);
                if (kind.equals("LOG")) {
                    return new LogPanel(orbit.app.log.LogStore.shared(), a.feed().account(), true);
                }
                if (kind.equals("TOTALS")) {
                    return new TotalsView(a.feed()); // the «Totals» window's tables
                }
                return new HudCardView(a.feed(), a::config, ViewSettings.Block.valueOf(kind));
            }
        };
    }

    private static orbit.world.maps.MapCatalog maps;

    /** More of one account for Deck's big card: its ship, totals, ammunition and gates, read from its own snapshot. */
    private orbit.app.gui.deck.AccountDetails deckDetails(String n) {
        ManagedAccount a = account(n);
        WorldFeed feed = a.feed();
        WorldSnapshot w = feed.snapshot();
        WorldSnapshot.Hero h = w.hero();
        boolean inGame = a.phase() != ManagedAccount.Phase.STOPPED && h.id() != 0 && !feed.loggedOut();
        orbit.world.Health health = h.health();
        boolean known = inGame && health.known();
        double hours = feed.sessionHours();
        boolean perHour = feed.sessionStartNanos() != 0 && hours >= 1.0 / 60;
        WorldSnapshot.Rewards r = feed.sessionRewards();
        List<List<String>> totals = new ArrayList<>();
        double[][] kinds = {{r.credits(), h.credits()}, {r.uridium(), h.uridium()}, {r.experience(), h.experience()},
            {r.honor(), h.honor()}};
        String[] names = {orbit.app.I18n.t("Credits"), orbit.app.I18n.t("Uridium"), orbit.app.I18n.t("Experience"),
            orbit.app.I18n.t("Honor")};
        for (int i = 0; i < kinds.length; i++) {
            totals.add(List.of(names[i], deckNum(kinds[i][0]), perHour ? deckNum(kinds[i][0] / hours) : "—",
                    inGame ? deckNum(kinds[i][1]) : "—"));
        }
        List<List<String>> ammo = new ArrayList<>();
        for (String category : List.of("lasers", "rockets")) {
            w.items().values().stream()
                    .filter(it -> category.equals(it.category()) && it.counter() > 0)
                    .sorted(java.util.Comparator.comparing(it -> orbit.config.ItemCatalog.label(it.id())))
                    .forEach(it -> ammo.add(List.of(orbit.config.ItemCatalog.label(it.id()), deckNum(it.counter()))));
        }
        List<List<String>> gates = new ArrayList<>();
        for (orbit.config.GateCatalog.Gate g : orbit.config.GateCatalog.ALL) {
            WorldSnapshot.Gate st = g.builderId() == 0 ? null : w.gates().gate(g.builderId());
            if (st != null && (st.parts() > 0 || st.lives() > 0)) {
                gates.add(List.of(g.name(), Math.max(0, st.parts()) + " / " + g.parts(), st.lives() > 0 ? String.valueOf(st.lives()) : "—"));
            }
        }
        return new orbit.app.gui.deck.AccountDetails(inGame, known ? health.hp() : -1, known ? health.hpMax() : 0,
                known ? health.shield() : -1, known ? health.shieldMax() : 0, inGame && h.cargoMax() > 0 ? h.cargoMax() - h.cargoFree() : -1,
                h.cargoMax(), inGame ? h.config() : 0, totals, ammo, gates);
    }

    private static String deckNum(double v) {
        return String.format("%,.0f", v).replace(' ', ' ');
    }

    /** One account as Deck shows it: the same texts and numbers as this window's row and the account's tab. */
    private orbit.app.gui.deck.AccountRow deckRow(String n) {
        ManagedAccount a = account(n);
        WorldFeed feed = a.feed();
        boolean stopped = a.phase() == ManagedAccount.Phase.STOPPED;
        WorldSnapshot.Hero h = stopped ? null : feed.snapshot().hero();
        boolean inGame = h != null && h.id() != 0 && !feed.loggedOut();
        String map = "";
        double hp = -1;
        if (inGame) {
            if (maps == null) {
                maps = orbit.world.maps.MapCatalog.bundled();
            }
            map = maps.info(h.mapId()).name();
            orbit.world.Health health = h.health();
            if (health.known() && health.hpMax() > 0) {
                hp = health.hp() / health.hpMax();
            }
        }
        boolean session = feed.sessionStartNanos() != 0;
        double hours = feed.sessionHours();
        WorldSnapshot.Rewards r = feed.sessionRewards();
        boolean perHour = session && hours >= 1.0 / 60;
        orbit.bot.run.Stats stats = feed.sessionStats();
        String goal = orbit.app.LevelGoals.of(n);
        if (goal == null && a.phase() == ManagedAccount.Phase.RUNNING && feed.runner() != null) {
            goal = orbit.world.I18n.phrase(feed.runner().status());
        }
        String state = stateText(a);
        String problem = null;
        if (stopped && a.problem() != null) {
            problem = state;
        } else if (feed.alertAt() != 0) {
            problem = feed.alertText();
        } else if (stateColor(a).equals(BAD)) {
            problem = state;
        }
        String group = groups.group(n);
        return new orbit.app.gui.deck.AccountRow(n, vault.get(n).username(), vault.get(n).home(), group == null ? "" : group, a.config(),
                goal == null || goal.isBlank() ? state : goal, map, hp,
                perHour ? r.uridium() / hours : -1, perHour ? r.credits() / hours : -1,
                session && stats != null ? stats.deaths.get() : -1,
                session ? Hud.clock(java.time.Duration.ofNanos(feed.sessionNanos())) : "", state, stateColor(a), !stopped,
                problem, feed.runner() != null && feed.runner().paused(),
                !stopped && feed.runner() != null && feed.runner().takesOrders(), !stopped || grouped.started(n));
    }

    /** This instance takes the frame: its close button and its one-second refreshes. */
    private void attach() {
        frame.getRootPane().putClientProperty(LIVE, this); // the settings window acts on the manager shown now
        closer = new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                close(onClosed);
            }
        };
        frame.addWindowListener(closer);
        refreshTimer = new Timer(1_000, e -> refresh());
        refreshTimer.start();
        titleTimer = new Timer(1_000, e -> refreshTitle());
        titleTimer.start();
    }

    /**
     * The window's language changed: the window is built again in the new language on the
     * same frame, with the same account tabs, filters and selection; the other windows close and open again where they
     * were. The accounts (their runners) go on untouched — only the windows over them are new. A «save?» cancelled in
     * the config window keeps the old language.
     */
    private void relanguage(orbit.world.I18n.Lang l, javax.swing.JComboBox<orbit.world.I18n.Lang> picker) {
        if (!LanguageSwitch.mayCloseAll()) {
            if (picker != null) {
                picker.setSelectedItem(orbit.app.I18n.current());
            }
            return;
        }
        List<Runnable> again = LanguageSwitch.closeAll();
        orbit.world.I18n.switchTo(l);
        rebuilt();
        again.forEach(Runnable::run);
        org.slf4j.LoggerFactory.getLogger(ManagerWindow.class).info("Window language: {}", l.code);
    }

    /**
     * The other theme for every window (docs/DECK.md «Themes»), at once: as for a new language,
     * the windows close and open again where they were, this window is built again over the same accounts — they keep
     * playing. A «save?» cancelled in the config window keeps the theme.
     */
    void toggleTheme() {
        if (frame == null || !LanguageSwitch.mayCloseAll()) {
            return;
        }
        List<Runnable> again = LanguageSwitch.closeAll();
        Theme.switchTo(Theme.light() ? Theme.Mode.DARK : Theme.Mode.LIGHT);
        rebuilt();
        again.forEach(Runnable::run);
        org.slf4j.LoggerFactory.getLogger(ManagerWindow.class).info("Window theme: {}", Theme.mode());
    }

    private java.awt.Rectangle beforeIbot;

    /**
     * Deck's iBot window (docs/DECK.md «iBot window»): the frame narrow and of a fixed size, as the old iBot's; off — free
     * again, where and as big as it was.
     */
    void fixWindow(boolean ibot) {
        if (frame == null) {
            return;
        }
        if (ibot) {
            if (frame.isResizable()) {
                beforeIbot = frame.getBounds();
            }
            frame.setExtendedState(JFrame.NORMAL);
            frame.setMinimumSize(new Dimension(orbit.app.gui.deck.DeckView.IBOT_WIDTH, 300));
            frame.setResizable(false);
            frame.setSize(orbit.app.gui.deck.DeckView.IBOT_WIDTH, ibotHeight());
            // a maximized window comes back to its old size a moment later on macOS, over the iBot size: set it again
            // once that is done
            Timer again = new Timer(350, e -> {
                if (frame != null && !frame.isResizable()) {
                    if (deck != null && deck.mapToFit() != null && fitLater != null) {
                        fitLater.restart(); // «Map only» on an account's tab: the map's shape, not the full height
                    } else {
                        frame.setSize(orbit.app.gui.deck.DeckView.IBOT_WIDTH, ibotHeight());
                    }
                }
            });
            again.setRepeats(false);
            again.start();
        } else if (!frame.isResizable()) {
            frame.setResizable(true);
            frame.setMinimumSize(new Dimension(640, 360));
            if (beforeIbot != null) {
                frame.setBounds(beforeIbot);
            }
        }
    }

    /**
     * The iBot window's height: its own 860 px, but never taller than the screen's room (the taskbar and a scaled Windows
     * screen left less, and the window's bottom was off the screen — seen live 2026-12-05).
     */
    private int ibotHeight() {
        java.awt.GraphicsConfiguration gc = frame.getGraphicsConfiguration();
        java.awt.Rectangle room = gc != null ? gc.getBounds() : new java.awt.Rectangle(Toolkit.getDefaultToolkit().getScreenSize());
        if (gc != null) {
            java.awt.Insets in = Toolkit.getDefaultToolkit().getScreenInsets(gc); // the taskbar or the Dock
            room = new java.awt.Rectangle(room.x, room.y + in.top, room.width, room.height - in.top - in.bottom);
        }
        int h = Math.min(orbit.app.gui.deck.DeckView.IBOT_HEIGHT, room.height - 8);
        if (frame.getY() + h > room.y + room.height) {
            frame.setLocation(frame.getX(), Math.max(room.y, room.y + room.height - h)); // its bottom on the screen
        }
        return Math.max(400, h);
    }

    private static final String LIVE = "orbit.manager";

    /** The gear's window: language, look, theme and updates, for whichever manager the frame shows when it acts. */
    void settings() {
        if (frame == null) {
            return;
        }
        JFrame f = frame;
        SettingsDialog.show(f, new SettingsDialog.Actions() {
            @Override
            public void language(orbit.world.I18n.Lang lang) {
                ManagerWindow m = live(f);
                if (m != null && lang != orbit.app.I18n.current()) {
                    m.relanguage(lang, null);
                }
            }

            @Override
            public void look(orbit.app.gui.deck.ViewMode mode) {
                ManagerWindow m = live(f);
                if (m != null) {
                    m.showView();
                }
            }

            @Override
            public void theme(boolean light) {
                ManagerWindow m = live(f);
                if (m != null && light != Theme.light()) {
                    m.toggleTheme();
                }
            }
        });
    }

    private static ManagerWindow live(JFrame f) {
        return f.getRootPane().getClientProperty(LIVE) instanceof ManagerWindow m && !m.retired ? m : null;
    }

    /** This window built again in the current language (tests: without a frame). */
    ManagerWindow rebuilt() {
        ManagerWindow next = new ManagerWindow(vault, factory, managed);
        next.takeOver(this);
        return next;
    }

    /** Takes the old window's frame, tabs and state; the old one is retired (its views disposed, its timers stopped). */
    private void takeOver(ManagerWindow old) {
        old.retired = true;
        old.viewUnlisten.run();
        if (old.deck != null) {
            old.deck.dispose(); // Deck is built again over this manager (showView below)
            old.deck = null;
        }
        if (old.frame != null) {
            old.refreshTimer.stop();
            old.titleTimer.stop();
            old.frame.removeWindowListener(old.closer);
        }
        String selectedTab = old.pane.getSelectedIndex() <= 0 ? null : old.grouped.nameAt(old.pane.getSelectedIndex());
        String selectedGroup = old.grouped.groupAt(old.pane.getSelectedIndex());
        String selectedRow = old.selected();
        java.util.Set<String> wasOpen = new java.util.LinkedHashSet<>(old.grouped.open);
        for (String n : old.grouped.views.keySet()) {
            ensureTab(account(n));
        }
        grouped.open.clear();
        grouped.open.addAll(wasOpen);
        grouped.closedGroups.addAll(old.grouped.closedGroups);
        closingGroups.addAll(old.closingGroups);
        alertsShown.putAll(old.alertsShown);
        old.grouped.retire();
        grouped.rebuild();
        search.setText(old.search.getText());
        frame = old.frame;
        onClosed = old.onClosed;
        if (frame != null) {
            showView();
            attach();
        }
        refresh();
        groupFilter.setSelectedIndex(Math.min(old.groupFilter.getSelectedIndex(), groupFilter.getItemCount() - 1));
        stateFilter.setSelectedIndex(old.stateFilter.getSelectedIndex());
        serverFilter.setSelectedIndex(Math.min(old.serverFilter.getSelectedIndex(), serverFilter.getItemCount() - 1));
        moduleFilter.setSelectedIndex(Math.min(old.moduleFilter.getSelectedIndex(), moduleFilter.getItemCount() - 1));
        if (selectedRow != null) {
            select(selectedRow);
        }
        if (selectedTab != null && grouped.views.containsKey(selectedTab) && grouped.open.contains(selectedTab)) {
            pane.setSelectedComponent(grouped.views.get(selectedTab));
        } else if (selectedGroup != null) {
            for (int i = 0; i < pane.getTabCount(); i++) {
                if (selectedGroup.equals(grouped.groupAt(i))) {
                    pane.setSelectedIndex(i);
                }
            }
        } else if (old.pane.getSelectedIndex() > 0 && old.pane.getSelectedIndex() < pane.getTabCount()) {
            pane.setSelectedIndex(old.pane.getSelectedIndex()); // «All» and the like: the same place
        }
        if (frame != null) {
            frame.revalidate();
            frame.repaint();
            fitAtQuietMoments();
        }
    }

    // ---- the accounts page ----

    private JComponent accountsPage() {
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(table.getRowHeight() + 8);
        table.setRowSorter(sorter);
        sorter.setSortable(C_PICK, false);
        sorter.setRowFilter(new javax.swing.RowFilter<Model, Integer>() {
            @Override
            public boolean include(Entry<? extends Model, ? extends Integer> e) {
                return shows(e.getIdentifier());
            }
        });
        table.getTableHeader().setReorderingAllowed(false);
        table.setDefaultRenderer(Object.class, new Renderer());
        loadPicks();
        int[] widths = {28, 110, 110, 110, 55, 180, 130, 90, 230, 140, 200, 65, 200};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        table.getColumnModel().getColumn(0).setMaxWidth(36);
        table.getTableHeader().setToolTipText(orbit.app.I18n.t("«Start ticked» starts the ticked ones; a click on ✓ — tick all or none"));
        table.getTableHeader().addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (table.columnAtPoint(e.getPoint()) == 0) {
                    model.pickAll(!model.allPicked());
                }
            }
        });
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2 && selected() != null) {
                    if (grouped.views.containsKey(selected())) {
                        openAccount(selected());
                    } else {
                        edit();
                    }
                }
            }
        });
        table.getSelectionModel().addListSelectionListener(e -> updateHint());

        JPanel bar = new JPanel(new WrapLayout(FlowLayout.LEFT, 8, 6));
        bar.setBackground(Theme.SURFACE);
        bar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER));
        // the head and «iBot» in one line, as high as the buttons (the square logo was too big, user 2026-12-04)
        JLabel brand = AppIcon.brand();
        if (brand != null) {
            bar.add(brand);
        }
        bar.add(SettingsDialog.gear(this::settings)); // language, look, theme and updates (docs/UI.md)
        bar.add(gap());
        bar.add(button(orbit.app.I18n.t("Add…"), this::add, orbit.app.I18n.t("New account")));
        bar.add(button(orbit.app.I18n.t("Edit…"), this::edit, orbit.app.I18n.t("The selected account's settings")));
        bar.add(button(orbit.app.I18n.t("Delete"), this::remove, orbit.app.I18n.t("Delete the account with its login and password")));
        bar.add(gap());
        bar.add(button(orbit.app.I18n.t("Check proxy"), this::checkProxy, orbit.app.I18n.t("Site connection and external IP, no login")));
        bar.add(gap());
        JButton start = button(orbit.app.I18n.t("Start"), this::start, orbit.app.I18n.t("Log in and work by the config"));
        start.setBackground(Theme.light() ? Theme.ACCENT : new Color(0x0e4a66));
        if (Theme.light()) {
            start.setForeground(Color.WHITE); // dark words on the accent could not be read
        }
        bar.add(start);
        bar.add(button(orbit.app.I18n.t("Stop"), this::stop, orbit.app.I18n.t("Log out at a portal or base, or close now")));
        bar.add(button(orbit.app.I18n.t("Start ticked"), this::startAll, orbit.app.I18n.t("Ticked accounts, logins 15–45 s apart")));
        bar.add(button(orbit.app.I18n.t("Stop all"), this::stopAll, orbit.app.I18n.t("Log out at a portal or base, or close now")));
        bar.add(gap());
        bar.add(button(orbit.app.I18n.t("Group…"), this::assignGroup, orbit.app.I18n.t("The selected account's group and its own tab")));
        bar.add(button(orbit.app.I18n.t("Start group"), this::startGroup, orbit.app.I18n.t("The accounts of the group chosen in the «Group» filter")));
        bar.add(button(orbit.app.I18n.t("Stop group"), this::stopGroup, orbit.app.I18n.t("The accounts of the group chosen in the «Group» filter")));
        JButton sets = new JButton(orbit.app.I18n.t("Sets ▾"));
        sets.setToolTipText(orbit.app.I18n.t("Saved sets of accounts with a config — start with one click"));
        sets.addActionListener(e -> presetsMenu().show(sets, 0, sets.getHeight()));
        bar.add(sets);
        bar.add(gap());
        bar.add(button(orbit.app.I18n.t("Configs…"), () -> orbit.app.gui.config.ConfigWindow.open(
                orbit.config.ConfigStore.openDefault(), AccountSettings.DEFAULT_FILE, null),
                orbit.app.I18n.t("Configs and schedule")));
        bar.add(button(orbit.app.I18n.t("LoW group…"), () -> LowGroupDialog.show(frame, new ArrayList<>(vault.accounts().keySet()),
                selected()), orbit.app.I18n.t("The LoW leader and the helper accounts it starts itself")));
        bar.add(button(orbit.app.I18n.t("Master password…"), () -> MasterPasswordDialog.show(frame, vault),
                orbit.app.I18n.t("Set, change or remove the vault's master password")));
        bar.add(gap());
        bar.add(leanSwitch());

        hint.setForeground(Theme.DIM);
        hint.setBorder(BorderFactory.createEmptyBorder(6, 10, 8, 10));
        JScrollPane scroll = new JScrollPane(table);
        scroll.setColumnHeaderView(table.getTableHeader()); // also without a screen (snapshots)
        scroll.setBorder(BorderFactory.createEmptyBorder());
        JPanel filters = new JPanel(new WrapLayout(FlowLayout.LEFT, 8, 4));
        filters.setBackground(Theme.SURFACE);
        filters.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER));
        search.putClientProperty("JTextField.placeholderText", orbit.app.I18n.t("search: name, login, server, config, goal"));
        search.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                sorter.sort();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                sorter.sort();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                sorter.sort();
            }
        });
        filters.add(search);
        filters.add(filterGroup(orbit.app.I18n.t("Group"), groupFilter));
        filters.add(filterGroup(orbit.app.I18n.t("Show"), stateFilter));
        filters.add(filterGroup(orbit.app.I18n.t("Server"), serverFilter));
        filters.add(filterGroup(orbit.app.I18n.t("Module"), moduleFilter));
        for (var c : List.of(groupFilter, stateFilter, serverFilter, moduleFilter)) {
            c.addActionListener(e -> sorter.sort());
        }
        JPanel top = new JPanel(new BorderLayout());
        top.add(bar, BorderLayout.NORTH);
        top.add(filters, BorderLayout.SOUTH);
        JPanel page = new JPanel(new BorderLayout());
        page.add(top, BorderLayout.NORTH);
        page.add(scroll, BorderLayout.CENTER);
        page.add(hint, BorderLayout.SOUTH);
        return page;
    }

    /** The window's language: remembered on this machine, changed without a restart. */
    private javax.swing.JComboBox<orbit.world.I18n.Lang> languagePicker() {
        javax.swing.JComboBox<orbit.world.I18n.Lang> lang = new javax.swing.JComboBox<>(orbit.world.I18n.Lang.values());
        lang.setSelectedItem(orbit.app.I18n.current());
        lang.setToolTipText("Language · Мова · Язык");
        lang.addActionListener(e -> {
            if (lang.getSelectedItem() instanceof orbit.world.I18n.Lang l && l != orbit.app.I18n.current() && frame != null) {
                SwingUtilities.invokeLater(() -> relanguage(l, lang)); // after the list has closed
            }
        });
        return lang;
    }

    private static JButton button(String text, Runnable action, String tip) {
        JButton b = new JButton(text);
        b.setToolTipText(tip);
        b.addActionListener(e -> action.run());
        return b;
    }

    private static JComponent gap() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setPreferredSize(new Dimension(8, 1));
        return p;
    }

    private ManagedAccount account(String name) {
        return managed.computeIfAbsent(name, factory);
    }

    private String selected() {
        int v = table.getSelectedRow();
        if (v < 0) {
            return null;
        }
        int r = table.convertRowIndexToModel(v);
        return r < 0 || r >= model.names.size() ? null : model.names.get(r);
    }

    private String needSelected() {
        String n = selected();
        if (n == null) {
            JOptionPane.showMessageDialog(frame, orbit.app.I18n.t("Choose an account"), orbit.app.I18n.t("Accounts"), JOptionPane.INFORMATION_MESSAGE);
        }
        return n;
    }

    private void add() {
        String n = AccountDialog.show(frame, vault, null, false);
        if (n != null) {
            refresh();
            select(n);
            warnIfShared(n);
        }
    }

    private void edit() {
        String n = needSelected();
        if (n != null && AccountDialog.show(frame, vault, n, account(n).phase() != ManagedAccount.Phase.STOPPED) != null) {
            refresh();
            warnIfShared(n);
        }
    }

    private void remove() {
        String n = needSelected();
        if (n == null) {
            return;
        }
        if (account(n).phase() != ManagedAccount.Phase.STOPPED) {
            JOptionPane.showMessageDialog(frame, orbit.app.I18n.t("Stop it first: «") + n + "»", orbit.app.I18n.t("Accounts"), JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (JOptionPane.showConfirmDialog(frame, orbit.app.I18n.t("<html>Delete «") + n + orbit.app.I18n.t("»?<br>The login, password, proxy and schedule will be deleted.</html>"), orbit.app.I18n.t("Delete"), JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.WARNING_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            vault.remove(n);
            vault.save();
            var file = AccountSettings.DEFAULT_FILE;
            AccountSettings.load(file).with(n, null).save(file);
            orbit.app.IpHistory.shared().remove(n);
        } catch (VaultException | java.io.IOException e) {
            JOptionPane.showMessageDialog(frame, orbit.app.I18n.t("Failed: ") + orbit.app.I18n.phrase(e.getMessage()), orbit.app.I18n.t("Accounts"), JOptionPane.ERROR_MESSAGE);
        }
        dropAccount(n);
        groups.forget(n);
        managed.remove(n);
        refresh();
    }

    private void checkProxy() {
        String n = needSelected();
        if (n == null) {
            return;
        }
        Account a = vault.get(n);
        ProxySpec spec;
        try {
            spec = a.proxySpec();
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(frame, orbit.app.I18n.t("Wrong proxy: ") + orbit.app.I18n.phrase(e.getMessage()), n, JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (spec.direct()) {
            JOptionPane.showMessageDialog(frame, orbit.app.I18n.t("No proxy — direct"), n,
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        hint.setText(orbit.app.I18n.t("Checking the proxy…"));
        new SwingWorker<String, Void>() {
            private boolean good;

            @Override
            protected String doInBackground() {
                try (ProxyRoute route = ProxyRoute.of(spec)) {
                    ProxyRoute.Check c = route.check();
                    String text = c.describe();
                    String before = orbit.app.IpHistory.shared().record(n, c.ip(), c.country());
                    if (before != null) {
                        text += orbit.app.I18n.t(". The country changed: last time it was ") + before + ".";
                    }
                    good = true;
                    return text;
                } catch (java.io.IOException | RuntimeException e) {
                    return spec.describe() + ": " + orbit.app.I18n.phrase(e.getMessage());
                }
            }

            @Override
            protected void done() {
                updateHint();
                String text;
                try {
                    text = get();
                } catch (Exception e) {
                    text = String.valueOf(orbit.app.I18n.phrase(e.getMessage()));
                }
                JOptionPane.showMessageDialog(frame, Theme.wrapped(text, 420), orbit.app.I18n.t("Proxy «") + n + "»",
                        good ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE);
            }
        }.execute();
    }

    private void start() {
        String n = needSelected();
        if (n != null) {
            startOne(n, 0, true);
        }
    }

    /** @return {@code null} when it started, otherwise why not */
    String startOne(String n, long delayMs, boolean tell) {
        ManagedAccount a = account(n);
        if (a.heldBy() != null) {
            String why = orbit.app.I18n.t("Busy: LoW helper for «") + a.heldBy() + orbit.app.I18n.t("». It will stop together with the leader.");
            if (tell) {
                JOptionPane.showMessageDialog(frame, Theme.wrapped(why, 420), "«" + n + orbit.app.I18n.t("» is already running"),
                        JOptionPane.INFORMATION_MESSAGE);
            }
            return why;
        }
        if (a.phase() != ManagedAccount.Phase.STOPPED) {
            return orbit.app.I18n.t("Already running");
        }
        String why = a.start(delayMs);
        if (why != null) {
            if (tell) {
                JOptionPane.showMessageDialog(frame, Theme.wrapped(orbit.app.I18n.phrase(why), 420), "«" + n + orbit.app.I18n.t("» is not running"),
                        JOptionPane.WARNING_MESSAGE);
            }
            return why;
        }
        ensureTab(a);
        closingGroups.remove(groups.group(n));
        grouped.showGroup(groups.group(n));
        refresh();
        return null;
    }

    private void stop() {
        String n = needSelected();
        if (n == null) {
            return;
        }
        ManagedAccount a = account(n);
        if (a.phase() == ManagedAccount.Phase.STOPPING) {
            if (JOptionPane.showConfirmDialog(frame, "«" + n + orbit.app.I18n.t("» is logging out at a portal or base. Close now?"),
                    orbit.app.I18n.t("Stop"), JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.OK_OPTION) {
                a.stopNow();
            }
        } else {
            StopDialog.stop(frame, orbit.app.I18n.t("Stop «") + n + "»", List.of(a), "");
        }
        refresh();
    }

    void startAll() {
        List<String> picked = model.names.stream().filter(model::picked).toList();
        if (picked.isEmpty()) {
            JOptionPane.showMessageDialog(frame, orbit.app.I18n.t("No account is ticked — tick them in the first column."),
                    orbit.app.I18n.t("Start ticked"), JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        startEach(picked);
    }

    /** Starts the stopped ones of {@code names}, logins spread out; says which could not start. */
    void startEach(List<String> names) {
        java.util.Random random = new java.util.Random();
        long delay = 0;
        List<String> failed = new ArrayList<>();
        int started = 0;
        for (String n : names) {
            ManagedAccount a = account(n);
            if (a.phase() != ManagedAccount.Phase.STOPPED) {
                continue;
            }
            String why = startOne(n, delay, false);
            if (why == null) {
                started++;
                delay += 15_000 + random.nextInt(30_000); // logins spread out: the site sees no burst
            } else {
                failed.add(n + ": " + orbit.app.I18n.phrase(why));
            }
        }
        if (!failed.isEmpty()) {
            JOptionPane.showMessageDialog(frame, orbit.app.I18n.t("Running: ") + started + orbit.app.I18n.t(". Not started:\n") + String.join("\n", failed),
                    orbit.app.I18n.t("Start ticked"), JOptionPane.WARNING_MESSAGE);
        }
    }

    private void loadPicks() {
        java.util.Properties p = new java.util.Properties();
        try (var in = java.nio.file.Files.newBufferedReader(picksFile, java.nio.charset.StandardCharsets.UTF_8)) {
            p.load(in);
        } catch (java.nio.file.NoSuchFileException e) {
            return;
        } catch (java.io.IOException e) {
            org.slf4j.LoggerFactory.getLogger(ManagerWindow.class).warn("Cannot read {}: {}", picksFile, e.getMessage());
            return;
        }
        model.unpicked.clear();
        for (String n : p.getProperty("unticked", "").split("\\n")) {
            if (!n.isBlank()) {
                model.unpicked.add(n);
            }
        }
    }

    private void savePicks() {
        java.util.Properties p = new java.util.Properties();
        p.setProperty("unticked", String.join("\n", model.unpicked));
        try {
            if (picksFile.getParent() != null) {
                java.nio.file.Files.createDirectories(picksFile.getParent());
            }
            try (var out = java.nio.file.Files.newBufferedWriter(picksFile, java.nio.charset.StandardCharsets.UTF_8)) {
                p.store(out, "Orbit: accounts without a tick (not started by «Start ticked»)");
            }
        } catch (java.io.IOException e) {
            org.slf4j.LoggerFactory.getLogger(ManagerWindow.class).warn("Cannot save {}: {}", picksFile, e.getMessage());
        }
    }

    private void stopAll() {
        StopDialog.stop(frame, orbit.app.I18n.t("Stop all"), List.copyOf(managed.values()), "");
        refresh();
    }

    private void select(String n) {
        int r = model.names.indexOf(n);
        int v = r < 0 ? -1 : table.convertRowIndexToView(r);
        if (v >= 0) {
            table.setRowSelectionInterval(v, v);
        }
    }

    // ---- account tabs ----

    /** The started account's view, made on its first start and kept (with its log) while the program runs. */
    private void ensureTab(ManagedAccount a) {
        grouped.add(MainWindow.Tab.of(a));
    }

    /** The account's own tab, opened (from its card or a double click) and selected. */
    void openAccount(String name) {
        grouped.openAccount(name);
    }

    /**
     * The tab's ×: a grouped account's tab is only hidden (the account goes on, seen on its group's tab); an account without a
     * group is stopped as before (after a question when in game) and its tab goes.
     */
    void closeTab(int index) {
        String g = grouped.groupAt(index);
        if (g != null) {
            closeGroupTab(g);
            return;
        }
        String name = grouped.nameAt(index);
        if (name == null || grouped.hide(name)) {
            return; // the overview tabs stay; a grouped one is hidden
        }
        ManagedAccount a = account(name);
        if (a.phase() == ManagedAccount.Phase.RUNNING
                && !StopDialog.stop(frame, orbit.app.I18n.t("Close the tab"), List.of(a), orbit.app.I18n.t("and close the tab"))) {
            return; // in game and cancelled; not in game: stopped at once without a question
        }
        dropAccount(name);
        refresh();
    }

    /**
     * A group tab's ×: its accounts in game are stopped as «Stop group» asks (exit at a portal, close at once or
     * cancel), then the tab goes; with none in game it goes at once. It comes back when one of the group's accounts starts.
     */
    private void closeGroupTab(String g) {
        List<ManagedAccount> running = inGroup(g).stream().map(this::account)
                .filter(a -> a.phase() != ManagedAccount.Phase.STOPPED).toList();
        if (!running.isEmpty() && !StopDialog.stop(frame, orbit.app.I18n.t("Close the group «") + g + "»", running, orbit.app.I18n.t("and close the group's tab"))) {
            return;
        }
        closingGroups.add(g); // the tab goes once every account of it has stopped: the exits stay in sight till then
        refresh();
    }

    /** Group tabs to close as soon as all their accounts have stopped (the × with «exit at a portal»). */
    private final java.util.Set<String> closingGroups = new java.util.LinkedHashSet<>();

    /** Each refresh: a closing group whose accounts all stopped loses its tab. */
    private void closeStoppedGroups() {
        for (String g : List.copyOf(closingGroups)) {
            List<ManagedAccount> in = inGroup(g).stream().map(this::account).toList();
            if (in.stream().allMatch(a -> a.phase() == ManagedAccount.Phase.STOPPED)) {
                closingGroups.remove(g);
                grouped.closeGroup(g);
            }
        }
    }

    /** A removed or closed account: its view and tab gone. */
    private void dropAccount(String name) {
        grouped.remove(name);
    }

    void rebuildTabs() {
        grouped.rebuild();
    }

    private static AccountStatus status(ManagedAccount a) {
        return a.phase() == ManagedAccount.Phase.STOPPED ? (a.problem() != null ? AccountStatus.PROBLEM : AccountStatus.OFFLINE)
                : AccountStatus.of(a.feed());
    }

    // ---- refresh ----

    void refresh() {
        header.sync(); // the tabs' header follows the tabs at once
        String keep = selected();
        List<String> names = new ArrayList<>(vault.accounts().keySet());
        AccountSettings settings;
        try {
            settings = AccountSettings.load(AccountSettings.DEFAULT_FILE);
        } catch (java.io.IOException e) {
            settings = new AccountSettings(null);
        }
        links = links(names);
        List<Object[]> rows = new ArrayList<>();
        for (String n : names) {
            rows.add(row(n, settings));
        }
        for (String n : names) {
            alertIfNew(account(n));
            if (account(n).heldBy() != null) {
                ensureTab(account(n)); // a LoW helper started by its leader gets its tab too
            }
        }
        boolean sameNames = names.equals(model.names);
        model.names = names;
        model.rows = rows;
        if (sameNames) {
            // no accounts (a new, empty vault): nothing to update — «rows 0…0» of an empty table threw in the row sorter
            // every second and the manager never showed (2026-12-06, a vault started over)
            if (!rows.isEmpty()) {
                model.fireTableRowsUpdated(0, rows.size() - 1);
            }
        } else {
            model.fireTableDataChanged();
            if (keep != null) {
                select(keep);
            }
        }
        closeStoppedGroups();
        grouped.refresh();
        refreshFilters();
        pane.repaint();
        updateHint();
    }

    private void refreshTitle() {
        long playing = managed.values().stream().filter(a -> a.phase() != ManagedAccount.Phase.STOPPED).count();
        int all = model.names.size();
        frame.setTitle(playing == 0 ? orbit.app.I18n.t("iBot — accounts: ") + all : orbit.app.I18n.t("iBot — running ") + playing + orbit.app.I18n.t(" of ") + all);
    }

    private void updateHint() {
        hint.setText(model.names.isEmpty() ? orbit.app.I18n.t("No accounts — «Add…»")
                : orbit.app.I18n.t("Double-click — the account's tab or settings"));
    }

    /** What links each account to others by its address, as of the last {@link #refresh}. */
    private Map<String, orbit.app.ProxySharing.Links> links = Map.of();

    private Map<String, orbit.app.ProxySharing.Links> links(List<String> names) {
        Map<String, ProxySpec> proxies = new LinkedHashMap<>();
        for (String n : names) {
            try {
                proxies.put(n, vault.get(n).proxySpec());
            } catch (IllegalArgumentException e) {
                proxies.put(n, null);
            }
        }
        Map<String, String> ips = new java.util.HashMap<>();
        orbit.app.IpHistory.shared().all().forEach((k, v) -> ips.put(k, v.ip()));
        return orbit.app.ProxySharing.of(proxies, ips);
    }

    /** After an account was saved: its proxy is another account's too — the game links such accounts. */
    private void warnIfShared(String n) {
        var l = links(new ArrayList<>(vault.accounts().keySet())).get(n);
        if (l == null || !l.any()) {
            return;
        }
        boolean direct;
        try {
            direct = vault.get(n).proxySpec().direct();
        } catch (IllegalArgumentException e) {
            return;
        }
        String text = !l.sameProxy().isEmpty()
                ? (direct ? "«" + n + orbit.app.I18n.t("» without a proxy, as is ") + names(l.sameProxy()) + orbit.app.I18n.t(": they share one IP — this computer's.")
                        : orbit.app.I18n.t("This proxy is already set for ") + names(l.sameProxy()) + orbit.app.I18n.t(": the accounts will share one IP."))
                : orbit.app.I18n.t("Through this proxy last time the IP was the same as ") + names(l.sameIp()) + ".";
        JOptionPane.showMessageDialog(frame, Theme.wrapped(text + orbit.app.I18n.t(" The game may link such accounts."), 420),
                "«" + n + orbit.app.I18n.t("»: shared address"), JOptionPane.WARNING_MESSAGE);
    }

    private static String names(List<String> names) {
        return String.join(", ", names.stream().map(x -> "«" + x + "»").toList());
    }

    /** Alerts already shown, by account: each one once. */
    private final Map<String, Long> alertsShown = new java.util.HashMap<>();

    /** A sign of trouble stopped the account: a dialog that does not block the window, and a beep. */
    private void alertIfNew(ManagedAccount a) {
        long at = a.feed().alertAt();
        if (at == 0 || alertsShown.getOrDefault(a.name(), 0L) == at) {
            return;
        }
        alertsShown.put(a.name(), at);
        if (java.awt.GraphicsEnvironment.isHeadless() || !frame.isDisplayable()) {
            return;
        }
        Toolkit.getDefaultToolkit().beep();
        boolean stopped = a.feed().alertStopped();
        String text = stopped ? "«" + a.name() + orbit.app.I18n.t("» stopped: ") + a.feed().alertText()
                + orbit.app.I18n.t(". No more login attempts. Check the account before starting it again.")
                : "«" + a.name() + "»: " + a.feed().alertText() + orbit.app.I18n.t(". The bot goes on.");
        JOptionPane pane = new JOptionPane(Theme.wrapped(text, 420), JOptionPane.WARNING_MESSAGE);
        javax.swing.JDialog d = pane.createDialog(frame, (stopped ? orbit.app.I18n.t("Sign of trouble") : orbit.app.I18n.t("Attention")) + " — «" + a.name() + "»");
        d.setModal(false);
        d.setVisible(true);
    }

    private Object[] row(String n, AccountSettings settings) {
        Account acc = vault.get(n);
        ManagedAccount a = account(n);
        AccountSettings.Entry entry = settings.account(n);
        String proxy;
        try {
            ProxySpec spec = acc.proxySpec();
            proxy = orbit.app.ProxySharing.describe(spec, orbit.app.IpHistory.shared().get(n), links.get(n));
        } catch (IllegalArgumentException e) {
            proxy = orbit.app.I18n.t("error: ") + orbit.app.I18n.phrase(e.getMessage());
        }
        String config = a.config();
        String schedule = "—";
        if (entry.schedule().enabled() && !entry.schedule().entries().isEmpty()) {
            var d = entry.decide(java.time.LocalDateTime.now(), n.hashCode());
            String until = d.until() == null ? "" : orbit.app.I18n.t(" until ") + d.until().toLocalTime().withNano(0);
            schedule = d.online() ? d.config() + until : orbit.app.I18n.t("Break") + until;
        }
        WorldFeed feed = a.feed();
        String session = "";
        String results = "";
        if (feed.sessionStartNanos() != 0) { // after a stop: the session's length and results stay
            session = Hud.clock(java.time.Duration.ofNanos(feed.sessionNanos()));
            WorldSnapshot.Rewards r = feed.sessionRewards();
            double hours = feed.sessionHours();
            results = money(r.credits(), hours) + orbit.app.I18n.t(" cr · ") + money(r.uridium(), hours) + orbit.app.I18n.t(" lvl");
        }
        String group = groups.group(n);
        String goal = orbit.app.LevelGoals.of(n);
        if (goal == null && a.phase() == ManagedAccount.Phase.RUNNING && feed.runner() != null) {
            goal = orbit.world.I18n.phrase(feed.runner().status());
        }
        return new Object[] {model.picked(n), n, group == null ? "" : group, acc.username(), acc.home(), proxy,
            config == null ? "—" : StarterChoice.leveling(config) ? StarterChoice.label(StarterChoice.AUTO, config) : config,
            module(config), goal == null ? "" : goal, schedule,
            new State(stateText(a), stateColor(a)), session, results};
    }

    /** The config's module as the config window names it; read again every half minute. */
    private String module(String config) {
        if (config == null) {
            return "—";
        }
        if (System.currentTimeMillis() - modulesAt > 30_000) {
            moduleOf.clear();
            modulesAt = System.currentTimeMillis();
        }
        return moduleOf.computeIfAbsent(config, c -> {
            try {
                return orbit.app.gui.config.ConfigWindow.moduleName(orbit.config.ConfigStore.openDefault().load(c).module());
            } catch (java.io.IOException | RuntimeException e) {
                return "—";
            }
        });
    }

    // ---- filters ----

    private static JComponent filterGroup(String label, javax.swing.JComboBox<String> box) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        p.setOpaque(false);
        JLabel l = new JLabel(label);
        l.setForeground(Theme.DIM);
        p.add(l);
        p.add(box);
        return p;
    }

    /** The filters' choices from the list (the chosen one kept). */
    private void refreshFilters() {
        java.util.TreeSet<String> gs = new java.util.TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        java.util.TreeSet<String> servers = new java.util.TreeSet<>();
        java.util.TreeSet<String> modules = new java.util.TreeSet<>();
        for (Object[] r : model.rows) {
            if (!String.valueOf(r[C_GROUP]).isEmpty()) {
                gs.add(String.valueOf(r[C_GROUP]));
            }
            servers.add(String.valueOf(r[C_SERVER]));
            modules.add(String.valueOf(r[C_MODULE]));
        }
        List<String> g = new ArrayList<>(List.of(ANY()));
        g.addAll(gs);
        g.add(NO_GROUP());
        fill(groupFilter, g);
        List<String> sv = new ArrayList<>(List.of(ANY()));
        sv.addAll(servers);
        fill(serverFilter, sv);
        List<String> md = new ArrayList<>(List.of(ANY()));
        md.addAll(modules);
        fill(moduleFilter, md);
    }

    private void fill(javax.swing.JComboBox<String> box, List<String> items) {
        List<String> now = new ArrayList<>();
        for (int i = 0; i < box.getItemCount(); i++) {
            now.add(box.getItemAt(i));
        }
        if (now.equals(items)) {
            return;
        }
        Object keep = box.getSelectedItem();
        var listeners = box.getActionListeners();
        for (var l : listeners) {
            box.removeActionListener(l);
        }
        box.removeAllItems();
        items.forEach(box::addItem);
        box.setSelectedItem(keep != null && items.contains(keep) ? keep : ANY());
        for (var l : listeners) {
            box.addActionListener(l);
        }
    }

    /** The row passes the search and the filters. */
    boolean shows(int row) {
        if (row >= model.rows.size()) {
            return true;
        }
        Object[] r = model.rows.get(row);
        String q = search.getText().strip().toLowerCase(java.util.Locale.ROOT);
        if (!q.isEmpty()) {
            boolean hit = false;
            for (int c : new int[] {C_NAME, C_GROUP, C_LOGIN, C_SERVER, C_CONFIG, C_MODULE, C_GOAL, C_STATE}) {
                if (String.valueOf(r[c]).toLowerCase(java.util.Locale.ROOT).contains(q)) {
                    hit = true;
                    break;
                }
            }
            if (!hit) {
                return false;
            }
        }
        String g = (String) groupFilter.getSelectedItem();
        if (g != null && !ANY().equals(g) && !(NO_GROUP().equals(g) ? String.valueOf(r[C_GROUP]).isEmpty() : g.equals(r[C_GROUP]))) {
            return false;
        }
        String sv = (String) serverFilter.getSelectedItem();
        if (sv != null && !ANY().equals(sv) && !sv.equals(String.valueOf(r[C_SERVER]))) {
            return false;
        }
        String md = (String) moduleFilter.getSelectedItem();
        if (md != null && !ANY().equals(md) && !md.equals(String.valueOf(r[C_MODULE]))) {
            return false;
        }
        String st = (String) stateFilter.getSelectedItem();
        ManagedAccount a = row < model.names.size() ? account(model.names.get(row)) : null;
        if (st == null || ANY().equals(st) || a == null) {
            return true;
        }
        // the items are shown translated, so compare with the same translations
        if (st.equals(orbit.app.I18n.t("Running"))) {
            return a.phase() != ManagedAccount.Phase.STOPPED;
        }
        if (st.equals(orbit.app.I18n.t("Stopped ones"))) {
            return a.phase() == ManagedAccount.Phase.STOPPED;
        }
        if (st.equals(orbit.app.I18n.t("With problems"))) {
            return a.problem() != null || a.feed().alertAt() != 0 || stateColor(a).equals(BAD);
        }
        return true;
    }

    // ---- groups and start sets ----

    /** The selected account's group (an existing one or a new name; empty — none) and its own tab. */
    private void assignGroup() {
        String n = needSelected();
        if (n == null) {
            return;
        }
        javax.swing.JComboBox<String> box = new javax.swing.JComboBox<>();
        box.setEditable(true);
        box.addItem("");
        groups.groups().forEach(box::addItem);
        box.setSelectedItem(groups.group(n) == null ? "" : groups.group(n));
        javax.swing.JCheckBox pin = new javax.swing.JCheckBox(orbit.app.I18n.t("Separate tab (besides the group tab)"), groups.pinned.contains(n));
        JPanel p = new JPanel(new java.awt.GridLayout(0, 1, 4, 4));
        p.add(new JLabel(orbit.app.I18n.t("Group «") + n + orbit.app.I18n.t("» (a new name — a new group, empty — no group):")));
        p.add(box);
        p.add(pin);
        if (JOptionPane.showConfirmDialog(frame, p, orbit.app.I18n.t("Group"), JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE)
                != JOptionPane.OK_OPTION) {
            return;
        }
        Object g = box.getEditor().getItem();
        groups.setGroup(n, g == null ? null : g.toString());
        groups.setPinned(n, pin.isSelected());
        refresh(); // the tabs follow by the groups' change (GroupedTabs hears it)
    }

    /** The group chosen in the «Group» filter, or {@code null} (with a word why). */
    private List<String> chosenGroup(String what) {
        String g = (String) groupFilter.getSelectedItem();
        if (g == null || ANY().equals(g)) {
            JOptionPane.showMessageDialog(frame, orbit.app.I18n.t("Choose a group in the «Group» filter."), what, JOptionPane.INFORMATION_MESSAGE);
            return null;
        }
        return model.names.stream().filter(n -> NO_GROUP().equals(g) ? groups.group(n) == null : g.equals(groups.group(n)))
                .toList();
    }

    /** The accounts of a group by its name. */
    private List<String> inGroup(String g) {
        return model.names.stream().filter(n -> g.equals(groups.group(n))).toList();
    }

    /** The group tab's «Start group»: its stopped accounts, logins spread out. */
    void startGroupNamed(String g) {
        startEach(inGroup(g));
    }

    /** The group tab's «Stop group»: its running accounts, as «Stop» asks. */
    void stopGroupNamed(String g) {
        List<ManagedAccount> running = inGroup(g).stream().map(this::account)
                .filter(a -> a.phase() != ManagedAccount.Phase.STOPPED).toList();
        if (!running.isEmpty()) {
            StopDialog.stop(frame, orbit.app.I18n.t("Stop the group «") + g + "»", running, "");
        }
        refresh();
    }

    private void startGroup() {
        List<String> in = chosenGroup(orbit.app.I18n.t("Start group"));
        if (in != null) {
            startEach(in);
        }
    }

    private void stopGroup() {
        List<String> in = chosenGroup(orbit.app.I18n.t("Stop group"));
        if (in == null) {
            return;
        }
        List<ManagedAccount> running = in.stream().map(this::account)
                .filter(a -> a.phase() != ManagedAccount.Phase.STOPPED).toList();
        if (!running.isEmpty()) {
            StopDialog.stop(frame, orbit.app.I18n.t("Stop the group «") + groupFilter.getSelectedItem() + "»", running, "");
        }
        refresh();
    }

    /** The start sets: each starts its accounts (on its config, if it has one); save the ticked ones as a set; remove. */
    private javax.swing.JPopupMenu presetsMenu() {
        javax.swing.JPopupMenu menu = new javax.swing.JPopupMenu();
        for (ManagerGroups.Preset p : groups.presets) {
            javax.swing.JMenuItem item = new javax.swing.JMenuItem(orbit.app.I18n.t("Start «") + p.name() + "» — " + p.accounts().size()
                    + orbit.app.I18n.t(" acc.") + (p.config() == null ? "" : orbit.app.I18n.t(", config «") + StarterChoice.text(p.config(), null) + "»"));
            item.setToolTipText(String.join(", ", p.accounts()));
            item.addActionListener(e -> startPreset(p));
            menu.add(item);
        }
        if (!groups.presets.isEmpty()) {
            menu.addSeparator();
        }
        javax.swing.JMenuItem save = new javax.swing.JMenuItem(orbit.app.I18n.t("Save the ticked as a set…"));
        save.addActionListener(e -> savePreset());
        menu.add(save);
        if (!groups.presets.isEmpty()) {
            javax.swing.JMenuItem del = new javax.swing.JMenuItem(orbit.app.I18n.t("Delete set…"));
            del.addActionListener(e -> {
                Object[] names = groups.presets.stream().map(ManagerGroups.Preset::name).toArray();
                Object pick = JOptionPane.showInputDialog(frame, orbit.app.I18n.t("Which set to delete?"), orbit.app.I18n.t("Sets"), JOptionPane.PLAIN_MESSAGE,
                        null, names, names[0]);
                if (pick != null) {
                    groups.removePreset(pick.toString());
                }
            });
            menu.add(del);
        }
        return menu;
    }

    /**
     * The light mode's switch (docs/PLAN.md «Program load»): the overviews without maps, for many accounts at a small load;
     * an account's own tab keeps its map.
     */
    static javax.swing.JCheckBox leanSwitch() {
        javax.swing.JCheckBox box = new javax.swing.JCheckBox(orbit.app.I18n.t("Light mode"), ViewSettings.shared().lean());
        box.setToolTipText(orbit.app.I18n.t("For many accounts: «All» and the groups draw no maps (the window hardly loads the computer); an account's map is on its own tab"));
        box.setOpaque(false);
        box.setFocusable(false);
        box.addActionListener(e -> ViewSettings.shared().setLean(box.isSelected()));
        // follows a change made elsewhere (the overview's «Show the maps»); heard only while the box is on a window, so a
        // window built again (another language or look) leaves no listener behind
        Runnable follow = () -> SwingUtilities.invokeLater(() -> box.setSelected(ViewSettings.shared().lean()));
        Runnable[] unlisten = {null};
        box.addHierarchyListener(e -> {
            if ((e.getChangeFlags() & java.awt.event.HierarchyEvent.DISPLAYABILITY_CHANGED) == 0) {
                return;
            }
            if (box.isDisplayable() && unlisten[0] == null) {
                unlisten[0] = ViewSettings.shared().onChange(follow);
                follow.run();
            } else if (!box.isDisplayable() && unlisten[0] != null) {
                unlisten[0].run();
                unlisten[0] = null;
            }
        });
        return box;
    }

    private void savePreset() {
        List<String> picked = model.names.stream().filter(model::picked).toList();
        if (picked.isEmpty()) {
            JOptionPane.showMessageDialog(frame, orbit.app.I18n.t("Tick the accounts."), orbit.app.I18n.t("Set"), JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        javax.swing.JTextField name = new javax.swing.JTextField(20);
        javax.swing.JComboBox<String> config = new javax.swing.JComboBox<>();
        config.addItem(orbit.app.I18n.t("(each its own config)"));
        // «Starter» in place of the leveling folder's configs: each account gets its own faction's (docs/LEVELING.md)
        StarterChoice.every().forEach(config::addItem);
        try {
            StarterChoice.withoutLeveling(orbit.config.ConfigStore.openDefault().list()).forEach(config::addItem);
        } catch (java.io.IOException | RuntimeException e) {
            // no configs listed: own ones
        }
        config.setRenderer(new javax.swing.DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(javax.swing.JList<?> l, Object value, int index,
                                                                   boolean sel, boolean focus) {
                return super.getListCellRendererComponent(l, StarterChoice.text(value, null), index, sel, focus);
            }
        });
        JPanel p = new JPanel(new java.awt.GridLayout(0, 1, 4, 4));
        p.add(new JLabel(orbit.app.I18n.t("A set of ") + picked.size() + orbit.app.I18n.t(" ticked: name")));
        p.add(name);
        p.add(new JLabel(orbit.app.I18n.t("Config when the set starts")));
        p.add(config);
        if (JOptionPane.showConfirmDialog(frame, p, orbit.app.I18n.t("Save set"), JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE)
                != JOptionPane.OK_OPTION || name.getText().isBlank()) {
            return;
        }
        String cfg = config.getSelectedIndex() <= 0 ? null : (String) config.getSelectedItem();
        groups.putPreset(new ManagerGroups.Preset(name.getText().strip(), picked, cfg));
    }

    /** A start set: its config given to each account (saved as the account's), then the stopped ones started. */
    private void startPreset(ManagerGroups.Preset p) {
        if (p.config() != null) {
            try {
                var file = AccountSettings.DEFAULT_FILE;
                var all = AccountSettings.load(file);
                List<String> unknown = new ArrayList<>();
                for (String n : p.accounts()) {
                    if (model.names.contains(n)) {
                        // «Starter»: each account's own faction's start config (the one it plays kept)
                        String cfg = StarterChoice.resolve(p.config(), n, all.account(n).config());
                        if (cfg == null) {
                            unknown.add(n);
                            continue;
                        }
                        all = all.with(n, all.account(n).withConfig(cfg));
                        if (account(n).phase() != ManagedAccount.Phase.STOPPED) {
                            account(n).switchConfig(cfg);
                        }
                    }
                }
                all.save(file);
                if (!unknown.isEmpty()) {
                    JOptionPane.showMessageDialog(frame, orbit.app.I18n.t("The faction is not known yet, the config is kept: ")
                            + String.join(", ", unknown), orbit.app.I18n.t("Set"), JOptionPane.INFORMATION_MESSAGE);
                }
            } catch (java.io.IOException | RuntimeException e) {
                JOptionPane.showMessageDialog(frame, orbit.app.I18n.t("The set's config is not set: ") + orbit.app.I18n.phrase(e.getMessage()), orbit.app.I18n.t("Set"), JOptionPane.WARNING_MESSAGE);
            }
        }
        startEach(p.accounts().stream().filter(model.names::contains).toList());
        refresh();
    }

    private static String money(double v, double hours) {
        String total = String.format("%,.0f", v).replace(' ', ' ');
        return hours >= 1.0 / 60 && v != 0 ? total + " (" + String.format("%,.0f", v / hours).replace(' ', ' ') + orbit.app.I18n.t("/h)") : total;
    }

    private static String stateText(ManagedAccount a) {
        String held = a.heldBy();
        String text = stateOnly(a);
        return held == null ? text : orbit.app.I18n.t("LoW for «") + held + "»: " + text;
    }

    private static String stateOnly(ManagedAccount a) {
        return switch (a.phase()) {
            case STOPPED -> a.problem() != null ? orbit.app.I18n.t("Stopped — ") + orbit.app.I18n.phrase(a.problem()) : orbit.app.I18n.t("Stopped");
            case STOPPING -> orbit.world.I18n.phrase(a.feed().state());
            case RUNNING -> {
                AccountStatus s = AccountStatus.of(a.feed());
                // out of the game: what it waits for in its own words (the login queue, a break, a ship change …)
                yield switch (s) {
                    case OFFLINE, STARTING, LINK_LOST, PROBLEM -> orbit.world.I18n.phrase(a.feed().state());
                    case STUCK -> s.label + " — " + orbit.world.I18n.phrase(a.feed().state());
                    default -> s.label;
                };
            }
        };
    }

    private static Color stateColor(ManagedAccount a) {
        return switch (a.phase()) {
            case STOPPED -> a.problem() != null ? BAD : AccountStatus.OFFLINE.color;
            case STOPPING -> AccountStatus.OFFLINE.color; // leaving the game is ordinary: grey, as before (2026-12-05)
            case RUNNING -> AccountStatus.of(a.feed()).color; // docs/UI.md «Status colours»
        };
    }

    // ---- closing ----

    private void close(Runnable onClosed) {
        List<ManagedAccount> running = managed.values().stream()
                .filter(a -> a.phase() != ManagedAccount.Phase.STOPPED).toList();
        if (running.isEmpty()) {
            frame.dispose();
            onClosed.run();
            return;
        }
        if (!StopDialog.stop(frame, orbit.app.I18n.t("Close the bot"), running, orbit.app.I18n.t("and close the bot"))) {
            return;
        }
        JDialog wait = new JDialog(frame, orbit.app.I18n.t("Closing"), false);
        JLabel text = new JLabel(orbit.app.I18n.t("Stopping…"));
        text.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        wait.setContentPane(text);
        wait.pack();
        wait.setLocationRelativeTo(frame);
        wait.setVisible(true);
        long giveUp = System.currentTimeMillis() + 150_000; // a logout waits two minutes at most
        new Timer(500, e -> {
            long left = running.stream().filter(a -> a.phase() != ManagedAccount.Phase.STOPPED).count();
            text.setText(orbit.app.I18n.t("Stopping… left ") + left);
            wait.pack();
            if (left == 0 || System.currentTimeMillis() > giveUp) {
                ((Timer) e.getSource()).stop();
                wait.dispose();
                frame.dispose();
                onClosed.run();
            }
        }).start();
    }

    // ---- table ----

    /** The state cell: text in the status colour. */
    record State(String text, Color color) {
        @Override
        public String toString() {
            return text;
        }
    }

    static final class Model extends AbstractTableModel {
        /** Translated anew after a change of the window's language; the same object within one language. */
        private static String[] COLUMNS() {
            return orbit.world.I18n.cached("orbit/app/gui/ManagerWindow.java#COLUMNS", () -> new String[] {"✓", orbit.app.I18n.t("Account"), orbit.app.I18n.t("Group"), orbit.app.I18n.t("Login"), orbit.app.I18n.t("Server"), orbit.app.I18n.t("Proxy"), orbit.app.I18n.t("Config"), orbit.app.I18n.t("Module"),
            orbit.app.I18n.t("Goal / now"), orbit.app.I18n.t("Schedule"), orbit.app.I18n.t("State"), orbit.app.I18n.t("Session"), orbit.app.I18n.t("Totals")});
        }
        List<String> names = List.of();
        List<Object[]> rows = List.of();
        /** Names without a tick; everything else is ticked (so new accounts are). */
        final java.util.Set<String> unpicked = new java.util.TreeSet<>();
        Runnable onPick = () -> { };

        boolean picked(String name) {
            return !unpicked.contains(name);
        }

        boolean allPicked() {
            return names.stream().allMatch(this::picked);
        }

        void pick(String name, boolean on) {
            if (on ? unpicked.remove(name) : unpicked.add(name)) {
                int r = names.indexOf(name);
                if (r >= 0 && r < rows.size()) {
                    rows.get(r)[0] = on;
                    fireTableCellUpdated(r, 0);
                }
                onPick.run();
            }
        }

        void pickAll(boolean on) {
            names.forEach(n -> pick(n, on));
        }

        @Override
        public Class<?> getColumnClass(int column) {
            return column == 0 ? Boolean.class : Object.class;
        }

        @Override
        public boolean isCellEditable(int row, int column) {
            return column == 0;
        }

        @Override
        public void setValueAt(Object value, int row, int column) {
            if (column == 0 && row < names.size()) {
                pick(names.get(row), Boolean.TRUE.equals(value));
            }
        }

        @Override
        public int getRowCount() {
            return rows.size();
        }

        @Override
        public int getColumnCount() {
            return COLUMNS().length;
        }

        @Override
        public String getColumnName(int column) {
            return COLUMNS()[column];
        }

        @Override
        public Object getValueAt(int row, int column) {
            return row < rows.size() ? rows.get(row)[column] : "";
        }
    }

    private static final class Renderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected, boolean focus,
                                                       int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, selected, focus, row, column);
            if (value instanceof State s && !selected) {
                c.setForeground(words(s.color())); // readable on the light theme too
            } else if (!selected) {
                c.setForeground(table.getForeground());
            }
            setToolTipText(value == null || value.toString().isEmpty() ? null : value.toString());
            return c;
        }
    }

    /**
     * Only the map in the manager: the window takes the map's shape at quiet moments — the mode turned on, an account's
     * tab opened, the start — and never while its edge is dragged (the map's top was cut in a small window, and
     * the window visibly changing while resizing was not wanted). Same fit as the bot's window.
     */
    /** Fits the window to the shown account's map in «Map only», a moment after a change. */
    private Timer fitLater;

    private void fitAtQuietMoments() {
        Timer later = new Timer(150, e -> {
            // «Map only»: the window takes the map's shape — Board's account tab, or Classic's (as before Classic came);
            // never the iBot window, which keeps its size
            if (retired) {
                return;
            }
            if (deck == null) {
                MainWindow.fitOnce(frame, pane);
            } else if (deck.mapToFit() != null) {
                MainWindow.fitOnce(frame, deck.mapToFit()); // Classic, or the iBot window shrunk to the map
            } else if (deck.ibot() && !frame.isResizable()
                    && frame.getHeight() != ibotHeight()) {
                frame.setSize(orbit.app.gui.deck.DeckView.IBOT_WIDTH, ibotHeight()); // its card again: its own height
            }
        });
        fitLater = later;
        later.setRepeats(false);
        pane.addChangeListener(e -> later.restart());
        boolean[] mapOnly = {ViewSettings.shared().mapOnlyNow()};
        viewUnlisten = ViewSettings.shared().onChange(() -> SwingUtilities.invokeLater(() -> {
            if (retired) {
                return;
            }
            boolean now = ViewSettings.shared().mapOnlyNow();
            if (now && !mapOnly[0]) {
                later.restart(); // turned on: once, after the parts around the map are gone
            }
            mapOnly[0] = now;
        }));
        later.restart();
    }
}
