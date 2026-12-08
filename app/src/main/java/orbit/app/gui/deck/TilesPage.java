package orbit.app.gui.deck;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JToggleButton;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import orbit.app.gui.Theme;

/**
 * Deck's «All» page (docs/DECK.md, stage 3): the totals of every account on top, then a tile per account —
 * its map drawn by the program's own minimap (the same code and look as Radar's overview, the map is frozen) and
 * under it, in the side cards' colours, its name, server and config, what it does and its numbers per hour, problems
 * first. Only the look: the actions go to the manager.
 */
final class TilesPage {

    /** The tiles' size. */
    enum Size {
        S(230), M(340), L(460);

        final int width;

        Size(int width) {
            this.width = width;
        }
    }

    /** The tiles' order. */
    enum Order {
        /** The accounts' own order, as Board shows them: a tile stays where it is. */
        LIST, PROBLEMS_FIRST, GROUPS, NAME;

        String label() {
            return switch (this) {
                case LIST -> orbit.app.I18n.t("as in the list");
                case PROBLEMS_FIRST -> orbit.app.I18n.t("problems first");
                case GROUPS -> orbit.app.I18n.t("by groups");
                case NAME -> orbit.app.I18n.t("by name");
            };
        }
    }


    private final DeckView.Host host;
    /** A group's tab: only its accounts and the group's buttons; {@code null} — «All». */
    private final String group;
    /** One account's big card alone (its tab in a narrow window); {@code null} — the tiles of many. */
    private final String only;
    private final JPanel root = new JPanel(new BorderLayout());
    private final Tiles grid = new Tiles();
    /** One account's card alone, filling the page (its tab in a narrow window or the iBot look). */
    private final JPanel single = new JPanel(new BorderLayout());
    private final Map<String, Tile> tiles = new HashMap<>();
    private final Timer repaint;
    private Size size = Size.M;
    /** The list's own order by default: the tiles did not keep their places while the accounts' states changed. */
    private Order order = Order.LIST;
    private boolean problemsOnly;
    /** Only the accounts at work (started), on the tiles and on the Board way. */
    private boolean runningOnly;
    /** Shown when the filter leaves no account. */
    private final JLabel emptyNote = new JLabel();
    /** The iBot window: size S in one column, whatever size was chosen. */
    private boolean compact;
    private List<AccountRow> rows = List.of();

    TilesPage(DeckView.Host host, String group) {
        this(host, group, null);
    }

    /**
     * One account's screen: its live map and its big card, side by side or one over the other as the window's shape
     * allows (the account's tab); {@code view} is the program's account view of it, whose header tools it offers.
     */
    static TilesPage single(DeckView.Host host, String account, JComponent view) {
        TilesPage t = new TilesPage(host, null, account, view);
        return t;
    }

    static TilesPage single(DeckView.Host host, String account) {
        return new TilesPage(host, null, account, null);
    }

    /** The program's account view behind one account's screen (its header's tools), or {@code null}. */
    private final JComponent view;

    private TilesPage(DeckView.Host host, String group, String only) {
        this(host, group, only, null);
    }

    private TilesPage(DeckView.Host host, String group, String only, JComponent view) {
        this.host = host;
        this.view = view;
        this.group = group;
        this.only = only;
        if (only != null) {
            size = Size.L;
        }
        root.setBackground(DeckPalette.p().bg());
        if (only == null) {
            radar = "radar".equals(ViewMode.readKey(ViewMode.FILE, radarKey(), "tiles"));
            // «Only running» on unless taken off on this tab
            runningOnly = !"false".equals(ViewMode.readKey(ViewMode.FILE, runningKey(), "true"));
            root.add(bar(), BorderLayout.NORTH);
        }
        // the scrolled page takes the window's width (only the height scrolls): a narrower window gives fewer columns
        // instead of tiles cut off at the right edge (seen live 2026-12-05 shrinking the window)
        JPanel body = new WidthTracking(new BorderLayout(0, 10));
        body.setBackground(DeckPalette.p().bg());
        body.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        // no totals bar over the tiles (the «Accounts» page's bottom line has them)
        body.add(grid, BorderLayout.CENTER);
        // the filter left nothing to show: say so, a blank page looked broken
        emptyNote.setForeground(DeckPalette.p().dim());
        emptyNote.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        emptyNote.setBorder(BorderFactory.createEmptyBorder(30, 10, 30, 10));
        emptyNote.setVisible(false);
        body.add(emptyNote, BorderLayout.NORTH);
        if (only != null) {
            // one account's card fills the page, nothing of it scrolls but its tabs at the bottom (the whole page
            // scrolled in the iBot window, seen live 2026-12-05)
            single.setBackground(DeckPalette.p().bg());
            single.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
            root.add(single, BorderLayout.CENTER);
        } else {
            JScrollPane scroll = new JScrollPane(body);
            scroll.setBorder(BorderFactory.createEmptyBorder());
            scroll.getVerticalScrollBar().setUnitIncrement(24);
            scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
            tilesPart = scroll;
            scroll.addMouseWheelListener(e -> ShipCard.pageWheeled()); // a page scroll keeps going over the tiles' parts
            root.add(scroll, BorderLayout.CENTER);
        }
        // the account's own map ten times a second; the tiles' small maps four; size S — Deck's light mode, the tiles
        // without maps — nothing to draw again (docs/PLAN.md «Program load»)
        // only the maps are drawn again so often — not the whole page with its cards, tabs and tables: that did not keep
        // up on a slow machine without a graphics card (a test machine, the map moved in jerks, seen live 2026-12-06); the rest
        // follows the account's news once a second (refresh)
        JComponent drawn = only != null ? single : grid;
        repaint = new Timer(only != null ? 100 : orbit.app.gui.ViewSettings.OVERVIEW_MS, e -> {
            if (!onScreen(drawn) || only == null && size == Size.S) {
                return;
            }
            for (Tile t : tiles.values()) {
                if (t.mapArea.isShowing()) {
                    t.mapArea.repaint();
                }
            }
        });
        repaint.start();
    }

    JComponent component() {
        return root;
    }

    // ---- the «Radar» way: Radar's «All» page for these accounts (docs/DECK.md) ----

    /** The tiles shown (false) or Radar's page of maps (true); kept per tab in the look's file. */
    private boolean radar;
    /** Radar's page while shown, and the accounts it was made for (made anew when they change). */
    private JComponent radarPage;
    private List<String> radarFor = List.of();
    /** The scrolled tiles. */
    private JComponent tilesPart;
    /** The bar's parts for the tiles only (size, order, problems only): hidden in the Radar way. */
    private final List<Component> tilesOnly = new ArrayList<>();

    /** The bar's filter button (lit while a filter is on). */
    private JToggleButton filterButton;

    /** The filter's menu: only the started, only those with problems (both may be on), or all. */
    private javax.swing.JPopupMenu filterMenu(JToggleButton filter) {
        javax.swing.JPopupMenu m = new javax.swing.JPopupMenu();
        // as Board's «All»: every account started since the program started, a stopped one stays
        // (its card says so) till it is removed from its menu
        javax.swing.JCheckBoxMenuItem working = new javax.swing.JCheckBoxMenuItem(orbit.app.I18n.t("Only started"), runningOnly);
        working.setToolTipText(orbit.app.I18n.t("The accounts started since the program started, as Board's «All»: a stopped one stays until removed from its menu"));
        working.addActionListener(e -> filters(working.isSelected(), problemsOnly));
        javax.swing.JCheckBoxMenuItem problems = new javax.swing.JCheckBoxMenuItem(orbit.app.I18n.t("Problems only"), problemsOnly);
        problems.addActionListener(e -> filters(runningOnly, problems.isSelected()));
        javax.swing.JMenuItem all = new javax.swing.JMenuItem(orbit.app.I18n.t("Show all"));
        all.setEnabled(runningOnly || problemsOnly);
        all.addActionListener(e -> filters(false, false));
        m.add(working);
        m.add(problems);
        m.addSeparator();
        m.add(all);
        return m;
    }

    /** The filters set: the tiles and Board's page made for the accounts they leave. */
    void filters(boolean running, boolean problems) {
        if (only == null && running != runningOnly) {
            ViewMode.writeKey(ViewMode.FILE, runningKey(), String.valueOf(running)); // kept for the next start
        }
        runningOnly = running;
        problemsOnly = problems;
        if (filterButton != null) {
            filterButton.setSelected(running || problems);
        }
        rebuild();
        if (radar) {
            showWay();
        }
    }

    private String runningKey() {
        return "deckRunning." + (group == null ? "*" : group);
    }

    private String radarKey() {
        return "deckWay." + (group == null ? "*" : group);
    }

    boolean radarShown() {
        return radar;
    }

    /** The tiles or Radar's page, kept for the next start. */
    void radar(boolean on) {
        if (only != null) {
            return;
        }
        radar = on;
        ViewMode.writeKey(ViewMode.FILE, radarKey(), on ? "radar" : "tiles");
        showWay();
    }

    private void showWay() {
        tilesOnly.forEach(c -> c.setVisible(!radar));
        if (radar) {
            List<String> names = rows.stream().filter(r -> (!runningOnly || r.running() || r.started())
                    && (!problemsOnly || r.problem() != null)).map(AccountRow::name).toList();
            if (radarPage == null || !names.equals(radarFor)) {
                dropRadar();
                radarFor = names;
                radarPage = host.overview(names, host::openAccount);
                if (radarPage != null) {
                    DeckStyle.keep(radarPage); // Radar's page in Radar's look
                }
            }
            if (radarPage != null && radarPage.getParent() != root) {
                root.remove(tilesPart);
                root.add(radarPage, BorderLayout.CENTER);
            }
        } else {
            if (radarPage != null) {
                root.remove(radarPage);
                dropRadar();
            }
            if (tilesPart.getParent() != root) {
                root.add(tilesPart, BorderLayout.CENTER);
            }
        }
        root.revalidate();
        root.repaint();
    }

    private void dropRadar() {
        if (radarPage != null) {
            if (radarPage.getParent() == root) {
                root.remove(radarPage);
            }
            host.dropView(radarPage);
            radarPage = null;
        }
    }

    /** The narrow iBot window: one column, in the size chosen; off — as many columns as fit. */
    void compact(boolean on) {
        if (on != compact) {
            compact = on;
            rebuild();
        }
    }

    void dispose() {
        repaint.stop();
        dropRadar();
        tiles.values().forEach(t -> {
            t.ship.dispose();
            if (t.log != null) {
                host.dropView(t.log);
            }
        });
        tiles.clear();
        grid.removeAll();
    }

    private JComponent bar() {
        JPanel bar = new JPanel(new orbit.app.gui.WrapLayout(FlowLayout.LEFT, 8, 6));
        bar.setBackground(DeckPalette.p().surface());
        bar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, DeckPalette.p().border()));
        // the way: the tiles or Radar's page of maps
        ButtonGroup ways = new ButtonGroup();
        JToggleButton tilesWay = DeckStyle.toggle(orbit.app.I18n.t("Tiles"));
        tilesWay.setToolTipText(orbit.app.I18n.t("The accounts as tiles"));
        JToggleButton radarWay = DeckStyle.toggle(ViewMode.RADAR.label()) /* the look's name, as in the switcher */;
        radarWay.setToolTipText(orbit.app.I18n.t("As Board shows them: the maps in a grid, every account's log under them"));
        ways.add(tilesWay);
        ways.add(radarWay);
        (radar ? radarWay : tilesWay).setSelected(true);
        tilesWay.addActionListener(e -> radar(false));
        radarWay.addActionListener(e -> radar(true));
        bar.add(tilesWay);
        bar.add(radarWay);
        bar.add(gap());
        int from = bar.getComponentCount();
        bar.add(dim(orbit.app.I18n.t("Size")));
        ButtonGroup sizes = new ButtonGroup();
        for (Size s : Size.values()) {
            JToggleButton b = DeckStyle.toggle(s.name());
            b.setSelected(s == size);
            b.addActionListener(e -> {
                size = s;
                rebuild();
            });
            sizes.add(b);
            bar.add(b);
        }
        bar.add(gap());
        bar.add(dim(orbit.app.I18n.t("Order")));
        ButtonGroup orders = new ButtonGroup();
        for (Order o : Order.values()) {
            // pictures with the words as the tooltip, as the old iBot
            JToggleButton b = DeckStyle.toggle("");
            b.setIcon(DeckIcons.icon(switch (o) {
                case LIST -> DeckIcons.Kind.LIST;
                case PROBLEMS_FIRST -> DeckIcons.Kind.WARN;
                case GROUPS -> DeckIcons.Kind.GROUPS;
                case NAME -> DeckIcons.Kind.AZ;
            }, 14));
            b.setToolTipText(orbit.app.I18n.t("Order") + ": " + o.label());
            b.setSelected(o == order);
            b.addActionListener(e -> {
                order = o;
                rebuild();
            });
            orders.add(b);
            bar.add(b);
        }
        bar.add(gap());
        for (int i = from; i < bar.getComponentCount(); i++) {
            tilesOnly.add(bar.getComponent(i));
        }
        // the filter, for both ways: a menu of what to show, lit while any is on
        JToggleButton filter = DeckStyle.toggle("");
        filter.setIcon(DeckIcons.icon(DeckIcons.Kind.FILTER, 14));
        filter.setToolTipText(orbit.app.I18n.t("Filter: which accounts to show"));
        filter.addActionListener(e -> {
            filter.setSelected(runningOnly || problemsOnly); // the menu sets it, not the click
            DeckStyle.show(filterMenu(filter), filter, 0, filter.getHeight());
        });
        filterButton = filter;
        filter.setSelected(runningOnly || problemsOnly); // lit: «Only running» is on by default
        bar.add(filter);
        bar.add(gap());
        if (group == null) {
            bar.add(DeckIcons.button(DeckIcons.Kind.PLAY_ALL, orbit.app.I18n.t("Start ticked") + ": "
                    + orbit.app.I18n.t("Ticked accounts, logins 15–45 s apart"), host::startAll));
            bar.add(DeckIcons.button(DeckIcons.Kind.STOP_ALL, orbit.app.I18n.t("Stop all") + ": "
                    + orbit.app.I18n.t("Log out at a portal or base, or close now"), host::stopAll));
        } else {
            bar.add(DeckIcons.button(DeckIcons.Kind.PLAY_ALL, orbit.app.I18n.t("Start group"),
                    () -> host.start(rows.stream().map(AccountRow::name).toList())));
            bar.add(DeckIcons.button(DeckIcons.Kind.STOP_ALL, orbit.app.I18n.t("Stop group"),
                    () -> host.stop(rows.stream().filter(AccountRow::running).map(AccountRow::name).toList())));
        }
        return bar;
    }

    /** The manager's accounts read again: numbers in the tiles, the tiles' order and the totals. */
    void refresh() {
        rows = only != null ? host.rows().stream().filter(r -> r.name().equals(only)).toList()
                : group == null ? host.rows() : host.rows().stream().filter(r -> r.group().equals(group)).toList();
        rebuild();
        if (only == null && (radar || radarPage != null)) {
            showWay(); // Radar's page made anew when the accounts changed
        }
    }

    private void rebuild() {
        List<AccountRow> shown = new ArrayList<>();
        for (AccountRow r : rows) {
            if ((!problemsOnly || r.problem() != null) && (!runningOnly || r.running() || r.started())) {
                shown.add(r);
            }
        }
        shown.sort(switch (order) {
            case LIST -> (x, y) -> 0; // the manager's order kept (the sort is stable)
            case PROBLEMS_FIRST -> java.util.Comparator.comparing((AccountRow r) -> r.problem() == null ? 1 : 0)
                    .thenComparing(r -> r.running() ? 0 : 1);
            case GROUPS -> java.util.Comparator.comparing((AccountRow r) -> r.group().isEmpty() ? 1 : 0)
                    .thenComparing(AccountRow::group, String.CASE_INSENSITIVE_ORDER);
            case NAME -> java.util.Comparator.comparing(AccountRow::name, String.CASE_INSENSITIVE_ORDER);
        });
        boolean hidden = only == null && shown.isEmpty() && !rows.isEmpty();
        if (hidden) {
            emptyNote.setText(runningOnly && !problemsOnly
                    ? orbit.app.I18n.t("No account is running — the filter shows only the running ones (the funnel icon)")
                    : orbit.app.I18n.t("No account fits the filter (the funnel icon)"));
        }
        emptyNote.setVisible(hidden);
        tiles.keySet().retainAll(rows.stream().map(AccountRow::name).toList());
        List<Component> want = new ArrayList<>();
        for (AccountRow r : shown) {
            Tile t = tiles.computeIfAbsent(r.name(), n -> {
                Tile made = new Tile(n);
                DeckStyle.apply(made);
                return made;
            });
            t.show(r, size); // the size chosen, in the iBot window too
            want.add(t);
        }
        boolean same = want.size() == grid.getComponentCount();
        for (int i = 0; same && i < want.size(); i++) {
            same = grid.getComponent(i) == want.get(i);
        }
        if (only != null) {
            if (single.getComponentCount() == 0 && !want.isEmpty()) {
                single.add(want.getFirst(), BorderLayout.CENTER);
            }
        } else if (!same) {
            grid.removeAll();
            want.forEach(grid::add);
        }
        // one account, or the narrow iBot window: one column the whole width
        grid.tileWidth = only != null || compact ? Integer.MAX_VALUE / 4 : size.width;
        grid.revalidate();
        grid.repaint();
    }

    /** One account: its map on top (the program's own minimap), its card under it. */
    final class Tile extends JPanel {
        final String name;
        private final JComponent map;
        private final JLabel title = new JLabel();
        private final DeckStyle.ConfigButton config = new DeckStyle.ConfigButton();
        private final JLabel doing = new JLabel();
        private final JLabel[] nums = {new JLabel(), new JLabel(), new JLabel()};
        // as the old iBot: play, pause, stop as pictures (play also continues a paused one), then ⋯
        private final JButton play = DeckIcons.button(DeckIcons.Kind.PLAY, orbit.app.I18n.t("Start (or continue the paused one)"),
                () -> act(0));
        private final JButton hold = DeckIcons.button(DeckIcons.Kind.PAUSE,
                orbit.app.I18n.t("Pause: the bot waits in game, the ship moves only on map clicks"), () -> act(1));
        private final JButton halt = DeckIcons.button(DeckIcons.Kind.STOP,
                orbit.app.I18n.t("Stop: log out at a portal or base, or close now"), () -> act(2));
        private final JButton more = DeckIcons.button(DeckIcons.Kind.MORE, orbit.app.I18n.t("The account's menu"), () -> { });
        /** Size L: the old iBot's card under the name (configuration, three bars, tabs). */
        private final ShipCard ship;
        /** The account's screen: its log under the map when the window leaves room there; else {@code null}. */
        private JComponent log;
        private final java.awt.CardLayout mapCards = new java.awt.CardLayout();
        private final JPanel mapArea = new JPanel(mapCards);
        private final NoMap empty = new NoMap();
        private boolean mapShown = true;
        private JComponent numbersRow;
        private AccountRow row;
        private Size shownAt;

        Tile(String name) {
            super(new BorderLayout());
            this.name = name;
            setBackground(DeckPalette.p().card());
            // the account's own card (its tab): the live map, clicks give orders, the right button its menu; a tile of
            // many: the overview's map, a double click opens the account (the map keeps its look, frozen)
            map = DeckStyle.keep(only != null ? host.liveMap(name) : host.minimap(name));
            if (only == null) {
                map.addMouseListener(new java.awt.event.MouseAdapter() {
                    @Override
                    public void mouseClicked(java.awt.event.MouseEvent e) {
                        if (e.getClickCount() == 2) {
                            host.openAccount(name);
                        }
                    }
                });
                map.setToolTipText(orbit.app.I18n.t("Double click — the account's tab"));
            }
            // the map while the account is in game; before that a card of the theme's colours (the map itself is not
            // touched, it is frozen: its dark empty grid showed through the light theme, seen live 2026-12-05)
            mapArea.add(map, "map");
            mapArea.add(empty, "empty");
            empty.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseClicked(java.awt.event.MouseEvent e) {
                    if (e.getClickCount() == 2) {
                        host.openAccount(name);
                    }
                }
            });
            if (only != null) {
                // the account's screen: the map and the card placed by the window's shape (ScreenLayout)
                add(mapArea, BorderLayout.NORTH);
            } else {
                add(mapArea, BorderLayout.CENTER);
            }
            JPanel card = new JPanel(new BorderLayout());
            card.setOpaque(false);
            // under the map, first: the name and the start or stop button (big enough to hit), then the config
            JPanel head = new JPanel();
            head.setOpaque(false);
            head.setLayout(new javax.swing.BoxLayout(head, javax.swing.BoxLayout.Y_AXIS));
            head.setBorder(BorderFactory.createEmptyBorder(6, 8, 4, 8));
            JPanel line = new JPanel(new BorderLayout(8, 0));
            line.setOpaque(false);
            line.add(title, BorderLayout.CENTER);
            JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
            buttons.setOpaque(false);
            play.setIcon(DeckIcons.icon(DeckIcons.Kind.PLAY, 14, DeckPalette.p().go()));
            hold.setIcon(DeckIcons.icon(DeckIcons.Kind.PAUSE, 14, DeckPalette.p().warn()));
            halt.setIcon(DeckIcons.icon(DeckIcons.Kind.STOP, 14, DeckPalette.p().bad()));
            for (JButton b : List.of(play, hold, halt, more)) {
                buttons.add(b);
            }
            if (only != null && view != null) {
                // the account view's header tools (windows, client, more, enrichment and Skylab) in one menu
                JButton tools = DeckIcons.button(DeckIcons.Kind.MENU, orbit.app.I18n.t("Windows, client, more, enrichment and Skylab"),
                        () -> { });
                tools.addActionListener(e -> {
                    javax.swing.JPopupMenu m = host.tools(view);
                    if (m != null) {
                        DeckStyle.show(m, tools, 0, tools.getHeight());
                    }
                });
                buttons.add(tools);
            }
            line.add(buttons, BorderLayout.EAST);
            line.setAlignmentX(0);
            head.add(line);
            head.add(javax.swing.Box.createVerticalStrut(5));
            config.addActionListener(e -> {
                if (row != null) {
                    DeckStyle.show(AccountsPage.configMenu(host, row), config, 0, config.getHeight());
                }
            });
            JPanel configLine = new JPanel(new BorderLayout(6, 0));
            configLine.setOpaque(false);
            configLine.add(config, BorderLayout.CENTER);
            if (only != null && view != null) {
                JButton edit = new JButton(orbit.app.I18n.t("Edit…"));
                edit.setToolTipText(orbit.app.I18n.t("Open config"));
                edit.setFocusable(false);
                edit.putClientProperty("JComponent.minimumHeight", 26);
                edit.setMargin(new java.awt.Insets(1, 8, 1, 8));
                edit.addActionListener(e -> host.editConfig(view));
                configLine.add(edit, BorderLayout.EAST);
            }
            configLine.setAlignmentX(0);
            configLine.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
            head.add(configLine);
            card.add(head, BorderLayout.NORTH);
            doing.setBorder(BorderFactory.createEmptyBorder(0, 8, 6, 8));
            doing.setFont(doing.getFont().deriveFont(12f));
            JPanel middle = new JPanel(new BorderLayout());
            middle.setOpaque(false);
            middle.add(doing, BorderLayout.NORTH);
            // the wheel shared with the page around: a tile of many's page, or the account screen's column when it scrolls
            ship = new ShipCard(host, name, true);
            ship.setVisible(false);
            middle.add(ship, BorderLayout.CENTER);
            card.add(middle, BorderLayout.CENTER);
            JPanel foot = new JPanel(new BorderLayout());
            foot.setOpaque(false);
            JPanel numbers = new JPanel(new java.awt.GridLayout(1, 3));
            numbers.setOpaque(false);
            for (JLabel n : nums) {
                n.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(1, 0, 0, 1, DeckPalette.p().rule()),
                        BorderFactory.createEmptyBorder(4, 8, 4, 8)));
                n.setFont(n.getFont().deriveFont(12f));
                numbers.add(n);
            }
            foot.add(numbers, BorderLayout.CENTER);
            numbersRow = numbers;
            more.addActionListener(e -> {
                if (row != null) {
                    DeckStyle.show(AccountsPage.rowMenu(host, row), more, 0, more.getHeight());
                }
            });
            card.add(foot, BorderLayout.SOUTH);
            JComponent column = card;
            if (only != null) {
                // a low window: the column scrolls as a whole, the tab's contents keep a readable height (in a
                // wide, low window nothing of the tabs was left, the log had no room)
                Column view = new Column(card);
                JScrollPane scroll = new JScrollPane(view);
                scroll.setBorder(BorderFactory.createEmptyBorder());
                scroll.setOpaque(false);
                scroll.getViewport().setOpaque(false);
                scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
                scroll.getVerticalScrollBar().setUnitIncrement(24);
                scroll.addMouseWheelListener(e -> ShipCard.pageWheeled()); // its scroll goes on over the tabs' parts
                column = scroll;
            }
            add(column, only != null ? BorderLayout.CENTER : BorderLayout.SOUTH);
            if (only != null) {
                JPanel logBox = null;
                if (view != null) {
                    log = host.card(name, "LOG");
                    DeckStyle.apply(log);
                    logBox = new JPanel(new BorderLayout());
                    logBox.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, DeckPalette.p().border()));
                    logBox.add(log, BorderLayout.CENTER);
                    add(logBox);
                }
                MapGrip grip = null;
                if (logBox != null) {
                    grip = new MapGrip(this);
                    add(grip);
                }
                setLayout(new ScreenLayout(mapArea, column, logBox, grip));
            }
            // the account's menu on the right button anywhere on the tile (not only on ⋯): before it is in game there
            // is no map with its own menu (seen live 2026-12-05); the live map keeps its orders' menu
            java.awt.event.MouseAdapter menu = new java.awt.event.MouseAdapter() {
                @Override
                public void mousePressed(java.awt.event.MouseEvent e) {
                    popup(e);
                }

                @Override
                public void mouseReleased(java.awt.event.MouseEvent e) {
                    popup(e);
                }

                private void popup(java.awt.event.MouseEvent e) {
                    if (e.isPopupTrigger() && row != null) {
                        DeckStyle.show(AccountsPage.rowMenu(host, row), e.getComponent(), e.getX(), e.getY());
                    }
                }
            };
            addMouseListener(menu);
            empty.addMouseListener(menu);
            if (only == null) {
                map.addMouseListener(menu);
            }
        }

        void show(AccountRow r, Size s) {
            row = r;
            // a state's colour only round the map of the account's own tab (by design): a tile of many keeps
            // its plain edge, ordinary states must not look like alarms
            Color edge = r.problem() != null ? DeckPalette.p().bad() : r.color().equals(new Color(0xf59e0b)) ? DeckPalette.p().warn() : null;
            // a tile of many: its edge on the tile's own outermost pixels, taking no room — the map's own frame and the
            // numbers' lines fall on it, one line each (a 1 px border inset them by a pixel: two lines side by side round
            // the map and at the numbers' right, seen live 2026-12-08); the account's screen keeps its inset edge
            setBorder(only == null ? new FlushEdge(DeckPalette.p().cardEdge())
                    : BorderFactory.createLineBorder(DeckPalette.p().cardEdge(), 1));
            empty.edged(only == null);
            if (only != null) {
                mapArea.setBorder(edge == null ? null : BorderFactory.createLineBorder(edge, 2));
            }
            title.setText("<html><b>" + esc(r.name()) + "</b>&nbsp;&nbsp;<font color='" + DeckPalette.hex(DeckPalette.p().dim()) + "'>"
                    + (AccountsPage.loginShown(r).isEmpty() ? "" : esc(AccountsPage.loginShown(r)) + " · ")
                    + esc(r.server().toUpperCase(Locale.ROOT)) + "</font></html>");
            title.setForeground(DeckPalette.p().text());
            config.setText(AccountsPage.configText(r.config()));
            String line = r.problem() != null ? r.problem() : r.paused() ? orbit.app.I18n.t("Paused") + " · " + r.doing() : r.doing();
            doing.setText(line);
            doing.setToolTipText(line);
            doing.setForeground(r.problem() != null ? DeckPalette.p().bad() : r.paused() ? DeckPalette.p().warn() : r.running() ? DeckPalette.p().text() : DeckPalette.p().dim());
            nums[0].setText(number(orbit.app.I18n.t("Uridium/h"), r.uridiumPerHour()));
            nums[1].setText(number(orbit.app.I18n.t("Credits/h"), r.creditsPerHour()));
            nums[2].setText(number(orbit.app.I18n.t("Deaths"), r.deaths()));
            boolean inGame = !r.map().isEmpty();
            if (inGame != mapShown) {
                mapShown = inGame;
                mapCards.show(mapArea, inGame ? "map" : "empty");
            }
            empty.say(r.running() ? r.state() : orbit.app.I18n.t("Not in game"), r.problem() != null);
            play.setEnabled(!r.running() || r.paused());
            hold.setEnabled(r.canPause() && !r.paused());
            halt.setEnabled(r.running());
            if (s != shownAt) {
                shownAt = s;
                mapArea.setVisible(s != Size.S); // S: the card alone, for many accounts — Deck's light mode
                numbersRow.getParent().setVisible(s == Size.M); // L: the numbers are in the card's tabs
                ship.setVisible(s == Size.L);
            }
            if (s == Size.L) {
                AccountDetails d = host.details(name);
                ship.show(d == null ? AccountDetails.NONE : d);
            }
        }

        /** 0 — start or continue, 1 — pause, 2 — stop. */
        private void act(int what) {
            if (row == null) {
                return;
            }
            switch (what) {
                case 0 -> {
                    if (row.paused()) {
                        host.pause(name, false);
                    } else if (!row.running()) {
                        host.start(List.of(name));
                    }
                }
                case 1 -> host.pause(name, true);
                default -> host.stop(List.of(name));
            }
        }

        private String number(String label, double v) {
            return "<html><font color='" + DeckPalette.hex(DeckPalette.p().heading()) + "' size='-2'>" + label + "</font><br><b>" + AccountsPage.num(v) + "</b></html>";
        }

        /** The map's height for this width (the game's minimap pictures are 700×436), plus the card. */
        int heightFor(int width) {
            int card = getComponent(1).getPreferredSize().height;
            return (mapArea.isVisible() ? (int) Math.round(width * 436 / 700.0) : 0) + card + 4;
        }
    }

    /**
     * The bar between an account's map and its log: dragged up — the map smaller in its shape,
     * the log higher; a double click — back to the layout's own; kept for the next start.
     */
    static final class MapGrip extends JComponent {
        MapGrip(JComponent screen) {
            setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.N_RESIZE_CURSOR));
            setToolTipText(orbit.app.I18n.t("Drag — the map smaller, the log higher; double click — as before"));
            java.awt.event.MouseAdapter m = new java.awt.event.MouseAdapter() {
                @Override
                public void mouseDragged(java.awt.event.MouseEvent e) {
                    java.awt.Insets in = screen.getInsets();
                    int h = screen.getHeight() - in.top - in.bottom;
                    if (h > 0) {
                        int y = javax.swing.SwingUtilities.convertPoint(MapGrip.this, e.getPoint(), screen).y - in.top;
                        ScreenLayout.mapShare = Math.max(0.25, Math.min(1, y / (double) h));
                        screen.revalidate();
                        screen.repaint();
                    }
                }

                @Override
                public void mouseReleased(java.awt.event.MouseEvent e) {
                    ScreenLayout.share(ScreenLayout.mapShare); // kept
                }

                @Override
                public void mouseClicked(java.awt.event.MouseEvent e) {
                    if (e.getClickCount() == 2) {
                        ScreenLayout.share(-1);
                        screen.revalidate();
                        screen.repaint();
                    }
                }
            };
            addMouseListener(m);
            addMouseMotionListener(m);
        }

        @Override
        protected void paintComponent(java.awt.Graphics g0) {
            java.awt.Graphics2D g = (java.awt.Graphics2D) g0.create();
            g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            int cx = getWidth() / 2;
            int cy = getHeight() / 2;
            g.setColor(DeckPalette.p().dim());
            for (int i = -2; i <= 2; i++) {
                g.fillOval(cx + i * 7 - 2, cy - 2, 4, 4); // the grip's dots, as the split panes' dividers
            }
            g.dispose();
        }
    }

    /**
     * The account screen's column: as high as the window gives while that is enough for the card (the tabs and a
     * readable part of their contents); lower, its own natural height, scrolled.
     */
    static final class Column extends JPanel implements javax.swing.Scrollable {
        Column(JComponent card) {
            super(new BorderLayout());
            setOpaque(false);
            add(card, BorderLayout.CENTER);
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(java.awt.Rectangle visible, int orientation, int direction) {
            return 24;
        }

        @Override
        public int getScrollableBlockIncrement(java.awt.Rectangle visible, int orientation, int direction) {
            return Math.max(24, visible.height - 40);
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            // fills the window's height while that is enough; else its natural height, scrolled
            return getParent() instanceof javax.swing.JViewport v && v.getHeight() >= getPreferredSize().height;
        }
    }

    /**
     * One account's screen (docs/DECK.md «Account screen»): the map at the game's minimap shape
     * (700 × 436) and the card beside it or under it, whichever gives the map more room at this window's size; the card
     * takes all the rest, so only its tabs scroll. While the account is not in game its map's place is the same.
     */
    static final class ScreenLayout implements java.awt.LayoutManager {
        static final double ASPECT = 700 / 436.0;
        static final int GAP = 8;
        /** The card beside the map: never narrower than this, and as wide as about a third of the window up to MAX. */
        static final int CARD_MIN = 360;
        static final int CARD_MAX = 560;
        /** The card under the map: never lower than this (the bars and a few rows of a tab). */
        static final int CARD_MIN_HEIGHT = 330;

        /** The room under the map beside the card worth giving the log (smaller, it is not shown). */
        static final int LOG_MIN = 100;

        private final java.awt.Component map;
        private final java.awt.Component card;
        private final java.awt.Component log;
        private boolean side;

        ScreenLayout(java.awt.Component map, java.awt.Component card) {
            this(map, card, null);
        }

        /** {@code log}: shown under the map when the card is beside it and there is room ({@link #LOG_MIN}). */
        ScreenLayout(java.awt.Component map, java.awt.Component card, java.awt.Component log) {
            this(map, card, log, null);
        }

        /** {@code grip}: the bar between the map and the log, dragged to give the log room (the card's column stays). */
        ScreenLayout(java.awt.Component map, java.awt.Component card, java.awt.Component log, java.awt.Component grip) {
            this.map = map;
            this.card = card;
            this.log = log;
            this.grip = grip;
        }

        private final java.awt.Component grip;
        /** The grip's height. */
        static final int GRIP = 8;
        /** The map's height as a share of the screen's, chosen by the grip; negative — as the layout sees fit. */
        static volatile double mapShare = readShare();

        private static double readShare() {
            try {
                return Double.parseDouble(ViewMode.readKey(ViewMode.FILE, "deckMapShare", "-1"));
            } catch (NumberFormatException e) {
                return -1;
            }
        }

        /** The map's share chosen (kept for the next start); negative — back to the layout's own. */
        static void share(double v) {
            mapShare = v < 0 ? -1 : Math.max(0.25, Math.min(1, v));
            ViewMode.writeKey(ViewMode.FILE, "deckMapShare", String.valueOf(mapShare));
        }

        /** Whether the last layout put the card beside the map. */
        boolean side() {
            return side;
        }

        /** {map x, y, w, h, card x, y, w, h, side 1/0} for an area {@code w} × {@code h}. */
        static int[] place(int w, int h) {
            // beside: the card a third of the width (within its bounds), the map the rest at its shape
            int cw = Math.max(CARD_MIN, Math.min(CARD_MAX, (int) (w * 0.32)));
            int roomW = Math.max(0, w - cw - GAP);
            int sideH = Math.min(h, (int) Math.round(roomW / ASPECT));
            int sideW = Math.min(roomW, (int) Math.round(sideH * ASPECT));
            long sideArea = roomW >= 320 ? (long) sideW * sideH : -1;
            // under: the map the whole width, leaving the card its least height
            int underH = Math.max(0, Math.min((int) Math.round(w / ASPECT), h - CARD_MIN_HEIGHT - GAP));
            if (underH < 80) {
                underH = 0; // too low a window for a map worth seeing: the card alone
            }
            int underW = Math.min(w, (int) Math.round(underH * ASPECT));
            long underArea = (long) underW * underH;
            if (sideArea >= underArea && sideArea > 0) {
                // the map's left room as wide as the map; the card takes the rest (up to CARD_MAX more than its third,
                // the map centred in what is left when the map is held by the height)
                int cardW = Math.min(Math.max(cw, w - sideW - GAP), CARD_MAX + 160);
                int left = w - cardW - GAP;
                int mx = Math.max(0, (left - sideW) / 2);
                return new int[] {mx, 0, sideW, sideH, left + GAP, 0, cardW, h, 1};
            }
            return new int[] {(w - underW) / 2, 0, underW, underH, 0, underH > 0 ? underH + GAP : 0, w,
                Math.max(0, h - (underH > 0 ? underH + GAP : 0)), 0};
        }

        @Override
        public void layoutContainer(java.awt.Container parent) {
            java.awt.Insets in = parent.getInsets();
            int w = parent.getWidth() - in.left - in.right;
            int h = parent.getHeight() - in.top - in.bottom;
            int[] p = place(w, h);
            card.setBounds(in.left + p[4], in.top + p[5], p[6], p[7]); // the card's column as the layout sees fit, always
            side = p[8] == 1;
            if (side && log != null && grip != null) {
                // the left part: the map, the grip, the log; the grip's share shrinks the map in
                // its shape, centred, and gives the log the rest — the card's column is not touched
                int leftW = Math.max(0, p[4] - GAP);
                int mapH = p[3];
                if (mapShare > 0) {
                    mapH = Math.min(p[3], (int) Math.round(h * mapShare));
                } else if (h - p[3] - GAP < LOG_MIN) {
                    mapH = Math.max(0, h - GRIP); // no room for the log: the grip at the bottom, to be dragged up
                }
                int mapW = Math.min(leftW, (int) Math.round(mapH * ASPECT));
                mapH = (int) Math.round(mapW / ASPECT);
                map.setBounds(in.left + (leftW - mapW) / 2, in.top, mapW, mapH);
                grip.setVisible(true);
                grip.setBounds(in.left, in.top + mapH, leftW, GRIP);
                int room = h - mapH - GRIP;
                log.setVisible(room >= 24);
                if (room >= 24) {
                    log.setBounds(in.left, in.top + mapH + GRIP, leftW, room);
                }
                return;
            }
            map.setBounds(in.left + p[0], in.top + p[1], p[2], p[3]);
            if (grip != null) {
                grip.setVisible(false);
            }
            if (log != null) {
                // beside the card, the room left under the map: the log (a wide, low map left a dark band there)
                int room = h - p[3] - GAP;
                boolean shown = side && room >= LOG_MIN;
                log.setVisible(shown);
                if (shown) {
                    log.setBounds(in.left, in.top + p[3] + GAP, p[4] - GAP, room);
                }
            }
        }

        @Override
        public Dimension preferredLayoutSize(java.awt.Container parent) {
            return new Dimension(420, 700);
        }

        @Override
        public Dimension minimumLayoutSize(java.awt.Container parent) {
            return new Dimension(200, 200);
        }

        @Override
        public void addLayoutComponent(String name, java.awt.Component comp) {
        }

        @Override
        public void removeLayoutComponent(java.awt.Component comp) {
        }
    }

    /** In place of the map while the account is not in game: the theme's card colour, a faint grid, what it does. */
    /**
     * A 1 px edge on a component's outermost pixels that takes no room ({@code insets} 0): what lies inside at the edge
     * draws its own line on the same pixels, so a framed child (the map) and the edge make one line, not two.
     */
    static final class FlushEdge extends javax.swing.border.AbstractBorder {
        private final Color color;

        FlushEdge(Color color) {
            this.color = color;
        }

        @Override
        public void paintBorder(java.awt.Component c, java.awt.Graphics g, int x, int y, int w, int h) {
            g.setColor(color);
            g.drawRect(x, y, w - 1, h - 1);
        }

        @Override
        public java.awt.Insets getBorderInsets(java.awt.Component c, java.awt.Insets in) {
            in.set(0, 0, 0, 0);
            return in;
        }

        @Override
        public boolean isBorderOpaque() {
            return false;
        }
    }

    static final class NoMap extends JComponent {
        private String text = "";
        private boolean bad;
        /** A tile of many: the map's place draws the tile's edge itself (the tile's edge lies under it, takes no room). */
        private boolean edged;

        void edged(boolean on) {
            if (on != edged) {
                edged = on;
                repaint();
            }
        }

        void say(String t, boolean problem) {
            if (!t.equals(text) || problem != bad) {
                text = t;
                bad = problem;
                repaint();
            }
        }

        @Override
        protected void paintComponent(java.awt.Graphics g0) {
            java.awt.Graphics2D g = (java.awt.Graphics2D) g0.create();
            g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(java.awt.RenderingHints.KEY_TEXT_ANTIALIASING, java.awt.RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            DeckPalette p = DeckPalette.p();
            g.setColor(p.headingRow());
            g.fillRect(0, 0, getWidth(), getHeight());
            // a faint grid of square cells, centred, no line on or next to the edges (they made double borders, seen live
            // 2026-12-05), as the program's own empty map grid
            java.awt.Color a = p.headingRow();
            java.awt.Color b = p.border();
            g.setColor(new java.awt.Color((a.getRed() * 2 + b.getRed()) / 3, (a.getGreen() * 2 + b.getGreen()) / 3,
                    (a.getBlue() * 2 + b.getBlue()) / 3));
            int cell = Math.max(24, Math.min(getWidth(), getHeight()) / 6);
            int x0 = getWidth() / 2 % cell;
            int y0 = getHeight() / 2 % cell;
            for (int x = x0; x < getWidth(); x += cell) {
                if (x > 8 && x < getWidth() - 8) {
                    g.drawLine(x, 0, x, getHeight());
                }
            }
            for (int y = y0; y < getHeight(); y += cell) {
                if (y > 8 && y < getHeight() - 8) {
                    g.drawLine(0, y, getWidth(), y);
                }
            }
            g.setFont(getFont().deriveFont(Font.PLAIN, 13f));
            java.awt.FontMetrics fm = g.getFontMetrics();
            String t = text;
            while (t.length() > 1 && fm.stringWidth(t) > getWidth() - 24) {
                t = t.substring(0, t.length() - 2) + "…";
            }
            int w = fm.stringWidth(t) + 24;
            int x = (getWidth() - w) / 2;
            int y = getHeight() / 2 - 14;
            g.setColor(p.card());
            g.fillRoundRect(x, y, w, 28, 14, 14);
            g.setColor(p.border());
            g.drawRoundRect(x, y, w, 28, 14, 14);
            g.setColor(bad ? p.bad() : p.dim());
            g.drawString(t, x + 12, y + 14 + fm.getAscent() / 2 - 2);
            if (edged) {
                g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_OFF);
                g.setColor(p.cardEdge());
                g.drawLine(0, 0, getWidth() - 1, 0);
                g.drawLine(0, 0, 0, getHeight() - 1);
                g.drawLine(getWidth() - 1, 0, getWidth() - 1, getHeight() - 1);
            }
            g.dispose();
        }
    }

    /** The tiles in rows: as many columns of about the chosen width as fit, each tile as high as its map and card. */
    static final class Tiles extends JPanel implements Scrollable {
        int tileWidth = Size.M.width;

        Tiles() {
            setOpaque(false);
            setLayout(new LayoutManager() {
                @Override
                public void layoutContainer(Container parent) {
                    int gap = 10;
                    int w = parent.getWidth();
                    int cols = Math.max(1, (w + gap) / (tileWidth + gap));
                    int cw = (w - (cols - 1) * gap) / cols;
                    int y = 0;
                    int rowH = 0;
                    Component[] cs = parent.getComponents();
                    for (int i = 0; i < cs.length; i++) {
                        int c = i % cols;
                        if (c == 0 && i > 0) {
                            y += rowH + gap;
                            rowH = 0;
                        }
                        int h = cs[i] instanceof Tile t ? t.heightFor(cw) : cs[i].getPreferredSize().height;
                        cs[i].setBounds(c * (cw + gap), y, cw, h);
                        rowH = Math.max(rowH, h);
                    }
                }

                @Override
                public Dimension preferredLayoutSize(Container parent) {
                    int gap = 10;
                    int w = Math.max(parent.getWidth(), 300);
                    int cols = Math.max(1, (w + gap) / (tileWidth + gap));
                    int cw = (w - (cols - 1) * gap) / cols;
                    int y = 0;
                    int rowH = 0;
                    Component[] cs = parent.getComponents();
                    for (int i = 0; i < cs.length; i++) {
                        if (i % cols == 0 && i > 0) {
                            y += rowH + gap;
                            rowH = 0;
                        }
                        int h = cs[i] instanceof Tile t ? t.heightFor(cw) : cs[i].getPreferredSize().height;
                        rowH = Math.max(rowH, h);
                    }
                    return new Dimension(w, y + rowH);
                }

                @Override
                public Dimension minimumLayoutSize(Container parent) {
                    return new Dimension(200, 100);
                }

                @Override
                public void addLayoutComponent(String name, Component comp) {
                }

                @Override
                public void removeLayoutComponent(Component comp) {
                }
            });
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(java.awt.Rectangle r, int o, int d) {
            return 24;
        }

        @Override
        public int getScrollableBlockIncrement(java.awt.Rectangle r, int o, int d) {
            return r.height - 24;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }

    /** A panel that, scrolled, always has the viewport's width; only its height scrolls. */
    static final class WidthTracking extends JPanel implements Scrollable {
        WidthTracking(LayoutManager layout) {
            super(layout);
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(java.awt.Rectangle r, int o, int d) {
            return 24;
        }

        @Override
        public int getScrollableBlockIncrement(java.awt.Rectangle r, int o, int d) {
            return Math.max(24, r.height - 24);
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }

    /** Shown, and its window not minimized (Radar's overview's rule: no drawing for a minimized window). */
    static boolean onScreen(Component c) {
        if (!c.isShowing()) {
            return false;
        }
        java.awt.Window w = javax.swing.SwingUtilities.getWindowAncestor(c);
        return !(w instanceof java.awt.Frame f) || (f.getExtendedState() & java.awt.Frame.ICONIFIED) == 0;
    }

    private static JLabel dim(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(DeckPalette.p().dim());
        return l;
    }

    private static JButton button(String text, Runnable action) {
        JButton b = new JButton(text);
        b.addActionListener(e -> action.run());
        return b;
    }

    private static JComponent gap() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setPreferredSize(new Dimension(6, 1));
        return p;
    }

    private static String esc(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    // tests
    List<String> shownNames() {
        List<String> out = new ArrayList<>();
        for (Component c : grid.getComponents()) {
            out.add(((Tile) c).name);
        }
        return out;
    }

    void order(Order o) {
        order = o;
        rebuild();
    }

    void runningOnly(boolean on) {
        filters(on, problemsOnly);
    }

    void problemsOnly(boolean on) {
        filters(runningOnly, on);
    }

    void size(Size s) {
        size = s;
        rebuild();
    }

    boolean shipCardShown(String name) {
        Tile t = tiles.get(name);
        return t != null && t.ship.isVisible();
    }

    java.awt.Component[] tilesForTest() {
        return grid.getComponents();
    }

    boolean redrawing() {
        return repaint.isRunning();
    }
}
