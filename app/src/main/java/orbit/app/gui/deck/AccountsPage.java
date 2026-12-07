package orbit.app.gui.deck;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import orbit.app.gui.Theme;

/**
 * Deck's «Accounts» page (docs/DECK.md, stage 2): actions on the selected rows instead of a button per case,
 * groups as folding sections of the table with their totals and buttons, a live «doing» line, the config chosen in the
 * row, problems first in sight, a row menu, the totals at the bottom. Only the look: every action goes to the manager.
 */
final class AccountsPage {

    static final int C_NAME = 0, C_DOING = 1, C_MAP = 2, C_HP = 3, C_CONFIG = 4, C_URI = 5, C_CREDITS = 6, C_DEATHS = 7,
            C_SESSION = 8, C_ACTIONS = 9;

    /** Which accounts the list shows. */
    enum Show {
        ALL, RUNNING, PROBLEMS, STOPPED;

        boolean takes(AccountRow r) {
            return switch (this) {
                case ALL -> true;
                case RUNNING -> r.running();
                case PROBLEMS -> r.problem() != null;
                case STOPPED -> !r.running();
            };
        }

        String label() {
            return switch (this) {
                case ALL -> orbit.app.I18n.t("All");
                case RUNNING -> orbit.app.I18n.t("Running");
                case PROBLEMS -> orbit.app.I18n.t("Problems");
                case STOPPED -> orbit.app.I18n.t("Stopped ones"); // the filter: «stopped ones», not an account's «stopped»
            };
        }
    }

    /** How the list is cut into sections. */
    enum By {
        GROUPS, SERVERS, NONE;

        String label() {
            return switch (this) {
                case GROUPS -> orbit.app.I18n.t("by groups");
                case SERVERS -> orbit.app.I18n.t("by servers");
                case NONE -> orbit.app.I18n.t("in one list");
            };
        }
    }

    /** A line of the table: a section's heading or an account. */
    record Line(String section, AccountRow row, List<AccountRow> members) {
        boolean heading() {
            return row == null;
        }
    }

    private final DeckView.Host host;
    private final JPanel root = new JPanel(new BorderLayout());
    private final Model model = new Model();
    private final JTable table = new JTable(model);
    private final JTextField search = new JTextField(18);
    private final Map<Show, JToggleButton> shows = new LinkedHashMap<>();
    private final JButton problems = new JButton();
    private final JLabel picked = new JLabel();
    private final JLabel totals = new JLabel(" ");
    private final JLabel hint = new JLabel();
    private final Set<String> folded = new LinkedHashSet<>();
    private Show show = Show.ALL;
    private By by = By.GROUPS;
    private List<AccountRow> rows = List.of();

    /** The look this page is shown in (Deck or iBot): its switch shows it. */
    private final ViewMode look;

    AccountsPage(DeckView.Host host, ViewMode look) {
        this.host = host;
        this.look = look;
        root.setBackground(DeckPalette.p().bg());
        JPanel top = new JPanel(new BorderLayout());
        top.add(actions(), BorderLayout.NORTH);
        top.add(filters(), BorderLayout.SOUTH);
        root.add(top, BorderLayout.NORTH);
        root.add(list(), BorderLayout.CENTER);
        root.add(statusBar(), BorderLayout.SOUTH);
    }

    JComponent component() {
        return root;
    }

    // ---- the bars ----

    private JComponent actions() {
        JPanel bar = new JPanel(new orbit.app.gui.WrapLayout(FlowLayout.LEFT, 8, 6));
        bar.setBackground(DeckPalette.p().surface());
        bar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, DeckPalette.p().border()));
        // the logo first, the language and the look beside it — as in Radar
        javax.swing.JLabel brand = orbit.app.gui.AppIcon.brand();
        if (brand != null) {
            bar.add(brand);
        }
        bar.add(host.languagePicker());
        bar.add(DeckView.switcher(look, host::show));
        boolean light = DeckPalette.p().light();
        JButton theme = new JButton(light ? "☾" : "☀");
        theme.setFocusable(false);
        theme.setToolTipText(light ? orbit.app.I18n.t("Dark theme") : orbit.app.I18n.t("Light theme (as the old iBot)"));
        theme.addActionListener(e -> javax.swing.SwingUtilities.invokeLater(host::retheme)); // the program's theme
        bar.add(theme);
        bar.add(gap());
        // pictures instead of words, as the old iBot's buttons (the word is the tooltip)
        bar.add(DeckIcons.button(DeckIcons.Kind.PLAY, orbit.app.I18n.t("Start the selected accounts (or continue the paused ones)")
                + " — " + orbit.app.I18n.t("one row, several (Ctrl/Shift) or a whole group by its heading"), () -> {
                    List<String> s = selected();
                    List<String> paused = rows.stream().filter(r -> s.contains(r.name()) && r.paused()).map(AccountRow::name).toList();
                    paused.forEach(n -> host.pause(n, false));
                    List<String> stopped = rows.stream().filter(r -> s.contains(r.name()) && !r.running()).map(AccountRow::name).toList();
                    if (!stopped.isEmpty()) {
                        host.start(stopped);
                    }
                }));
        bar.add(DeckIcons.button(DeckIcons.Kind.PAUSE, orbit.app.I18n.t("Pause the selected accounts: the bot waits in game, the ship moves only on map clicks"), () -> {
            List<String> s = selected();
            rows.stream().filter(r -> s.contains(r.name()) && r.canPause() && !r.paused()).forEach(r -> host.pause(r.name(), true));
        }));
        bar.add(DeckIcons.button(DeckIcons.Kind.STOP, orbit.app.I18n.t("Stop the selected accounts: log out at a portal or base, or close now"), () -> {
            List<String> s = selected().stream().filter(this::running).toList();
            if (!s.isEmpty()) {
                host.stop(s);
            }
        }));
        picked.setForeground(DeckPalette.p().dim());
        bar.add(picked);
        bar.add(gap());
        // the ticked ones, as in Radar: an account that runs on another machine stays unticked there
        bar.add(DeckIcons.button(DeckIcons.Kind.PLAY_ALL, orbit.app.I18n.t("Start ticked") + ": "
                + orbit.app.I18n.t("Ticked accounts, logins 15–45 s apart"), host::startAll));
        bar.add(DeckIcons.button(DeckIcons.Kind.STOP_ALL, orbit.app.I18n.t("Stop all") + ": "
                + orbit.app.I18n.t("Log out at a portal or base, or close now"), host::stopAll));
        bar.add(DeckIcons.button(DeckIcons.Kind.ADD, orbit.app.I18n.t("Add…") + " " + orbit.app.I18n.t("New account"), host::add));
        bar.add(gap());
        problems.setToolTipText(orbit.app.I18n.t("Accounts that need a look: stopped by themselves, alerts"));
        problems.setFocusable(false);
        problems.addActionListener(e -> DeckStyle.show(problemsMenu(), problems, 0, problems.getHeight()));
        bar.add(problems);
        JButton more = DeckIcons.button(DeckIcons.Kind.MENU, orbit.app.I18n.t("More: configs, LoW group, sets"), () -> { });
        more.addActionListener(e -> DeckStyle.show(moreMenu(), more, 0, more.getHeight()));
        bar.add(more);
        return bar;
    }

    private JComponent filters() {
        JPanel bar = new JPanel(new orbit.app.gui.WrapLayout(FlowLayout.LEFT, 8, 4));
        bar.setBackground(DeckPalette.p().surface());
        bar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, DeckPalette.p().border()));
        search.putClientProperty("JTextField.placeholderText", orbit.app.I18n.t("search: name, login, server, config, goal"));
        search.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                rebuild();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                rebuild();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                rebuild();
            }
        });
        bar.add(search);
        ButtonGroup g = new ButtonGroup();
        for (Show s : Show.values()) {
            JToggleButton b = DeckStyle.toggle(s.label());
            b.putClientProperty("JButton.buttonType", "segmented");
            b.setSelected(s == show);
            b.addActionListener(e -> {
                show = s;
                rebuild();
            });
            g.add(b);
            shows.put(s, b);
            bar.add(b);
        }
        bar.add(gap());
        JLabel l = new JLabel(orbit.app.I18n.t("Group"));
        l.setForeground(DeckPalette.p().dim());
        bar.add(l);
        ButtonGroup gb = new ButtonGroup();
        for (By b : By.values()) {
            JToggleButton t = DeckStyle.toggle(b.label());
            t.setSelected(b == by);
            t.addActionListener(e -> {
                by = b;
                rebuild();
            });
            gb.add(t);
            bar.add(t);
        }
        return bar;
    }

    private JComponent statusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(DeckPalette.p().surface());
        bar.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, DeckPalette.p().border()),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)));
        totals.setForeground(DeckPalette.p().dim());
        // the totals first and whole; the hint after them only when there is room (they overlapped in a narrow window)
        bar.add(totals, BorderLayout.CENTER);
        hint.setText(orbit.app.I18n.t("Double click — the account's tab · right button — menu · a heading — fold"));
        hint.setForeground(DeckPalette.p().dim());
        bar.add(hint, BorderLayout.EAST);
        // the hint only when it fits beside the whole totals (they ran into each other in a narrow window)
        bar.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                fitHint(bar);
            }
        });
        return bar;
    }

    /** Shows the bottom line's hint only when it fits beside the totals (never in the iBot look). */
    private void fitHint(JComponent bar) {
        int room = bar.getWidth() - 20;
        boolean fits = totals.getPreferredSize().width + hint.getPreferredSize().width + 24 <= room;
        hint.setVisible(!compactLook && fits);
    }

    // ---- the table ----

    private JComponent list() {
        table.setRowHeight(30);
        table.setShowVerticalLines(true);
        table.setShowHorizontalLines(true);
        table.setFillsViewportHeight(true);
        table.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);
        int[] widths = {230, 300, 90, 90, 170, 90, 110, 60, 80, 120};
        columns = new javax.swing.table.TableColumn[widths.length];
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
            table.getColumnModel().getColumn(i).setMinWidth(LEAST[i]); // readable in a narrow window
            columns[i] = table.getColumnModel().getColumn(i);
        }
        Renderer r = new Renderer();
        for (int i = 0; i < model.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(i == C_HP ? new HpRenderer() : i == C_ACTIONS
                    ? new ActionsRenderer() : i == C_CONFIG ? new ConfigRenderer() : r);
        }
        table.getSelectionModel().addListSelectionListener(e -> updatePicked());
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mousePressed(java.awt.event.MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint());
                if (row < 0) {
                    return;
                }
                if (javax.swing.SwingUtilities.isRightMouseButton(e) || e.isPopupTrigger()) {
                    Line l = model.lines.get(row);
                    if (!table.isRowSelected(row)) {
                        table.setRowSelectionInterval(row, row);
                    }
                    if (!l.heading()) {
                        DeckStyle.show(rowMenu(l.row()), table, e.getX(), e.getY());
                    }
                }
            }

            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint());
                int viewCol = table.columnAtPoint(e.getPoint());
                if (row < 0 || viewCol < 0 || !javax.swing.SwingUtilities.isLeftMouseButton(e)) {
                    return;
                }
                int col = table.convertColumnIndexToModel(viewCol); // columns may be hidden (the iBot window)
                Line l = model.lines.get(row);
                java.awt.Rectangle cell = table.getCellRect(row, viewCol, false);
                boolean leftHalf = e.getX() - cell.x < cell.width / 2;
                if (l.heading()) {
                    if (col == C_ACTIONS) {
                        List<String> names = l.members().stream().map(AccountRow::name).toList();
                        if (leftHalf) {
                            host.start(names);
                        } else {
                            host.stop(names.stream().filter(n -> running(n)).toList());
                        }
                    } else if (col == C_NAME && e.getClickCount() == 1) {
                        if (!folded.remove(l.section())) {
                            folded.add(l.section());
                        }
                        rebuild();
                    }
                    return;
                }
                if (col == C_ACTIONS) {
                    int third = Math.min(2, Math.max(0, (e.getX() - cell.x) * 3 / Math.max(1, cell.width)));
                    AccountRow r = l.row();
                    if (third == 0) {
                        if (r.running()) {
                            host.stop(List.of(r.name()));
                        } else {
                            host.start(List.of(r.name()));
                        }
                    } else if (third == 1) {
                        if (r.canPause()) {
                            host.pause(r.name(), !r.paused());
                        }
                    } else {
                        DeckStyle.show(rowMenu(r), table, e.getX(), e.getY());
                    }
                } else if (col == C_CONFIG) {
                    DeckStyle.show(configMenu(l.row()), table, cell.x, cell.y + cell.height);
                } else if (e.getClickCount() == 2) {
                    host.openAccount(l.row().name());
                }
            }
        });
        // a heading selected picks its whole section: the start and stop buttons then work on the group
        table.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }
            updatePicked();
        });
        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                fitColumns(); // the window narrowed or widened: the columns that fit
            }
        });
        scroll.setColumnHeaderView(table.getTableHeader());
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(DeckPalette.p().field());
        return scroll;
    }

    /** Every column of the table by its model index (hidden ones too), to put them back in their places. */
    private javax.swing.table.TableColumn[] columns;
    /** The least width of each column, by model index: below the sum, the less needed ones are hidden. */
    static final int[] LEAST = {120, 140, 50, 50, 120, 60, 70, 45, 60, 110};
    /** The order columns are hidden in as the window narrows: the session first, the config last. */
    static final int[] HIDE_ORDER = {C_SESSION, C_DEATHS, C_CREDITS, C_HP, C_MAP, C_URI, C_CONFIG};
    /** The iBot look: only the account, what it does and its buttons. */
    private boolean compactLook;
    /** Columns hidden now (kept for the tests' sake as the list of hidden ones). */
    private final java.util.List<javax.swing.table.TableColumn> putAway = new java.util.ArrayList<>();

    /** The iBot look's narrow table; off — the columns as the window's width allows. */
    void compact(boolean on) {
        compactLook = on;
        if (hint.getParent() instanceof JComponent bar) {
            fitHint(bar); // the iBot look: the totals alone
        } else {
            hint.setVisible(!on);
        }
        fitColumns();
    }

    /**
     * The columns that fit (the table readable at any width): the account, what it does and the
     * buttons always; the others hidden one by one as the window narrows and back as it widens, each in its place.
     */
    void fitColumns() {
        if (columns == null) {
            return;
        }
        java.util.Set<Integer> hide = new java.util.HashSet<>();
        if (compactLook) {
            for (int i = 0; i < columns.length; i++) {
                if (i != C_NAME && i != C_DOING && i != C_ACTIONS) {
                    hide.add(i);
                }
            }
        } else {
            int width = table.getParent() != null ? table.getParent().getWidth() : 0;
            int sum = java.util.Arrays.stream(LEAST).sum();
            for (int c : HIDE_ORDER) {
                if (width <= 0 || sum <= width) {
                    break;
                }
                hide.add(c);
                sum -= LEAST[c];
            }
        }
        javax.swing.table.TableColumnModel cm = table.getColumnModel();
        java.util.Set<Integer> shown = new java.util.HashSet<>();
        for (int i = 0; i < cm.getColumnCount(); i++) {
            shown.add(cm.getColumn(i).getModelIndex());
        }
        for (int m = 0; m < columns.length; m++) {
            if (hide.contains(m) && shown.contains(m)) {
                cm.removeColumn(columns[m]);
            } else if (!hide.contains(m) && !shown.contains(m)) {
                cm.addColumn(columns[m]);
                int at = 0; // back to its own place among the shown ones
                while (at < cm.getColumnCount() - 1 && cm.getColumn(at).getModelIndex() < m) {
                    at++;
                }
                cm.moveColumn(cm.getColumnCount() - 1, at);
            }
        }
        putAway.clear();
        for (int m : hide) {
            putAway.add(columns[m]);
        }
    }

    /** The manager's accounts read again; the list rebuilt with the selection kept. */
    void refresh() {
        rows = host.rows();
        rebuild();
    }

    private void rebuild() {
        List<String> keep = selected();
        Set<String> keepHeadings = new LinkedHashSet<>();
        for (int i : table.getSelectedRows()) {
            if (i < model.lines.size() && model.lines.get(i).heading()) {
                keepHeadings.add(model.lines.get(i).section());
            }
        }
        String q = search.getText().strip().toLowerCase(Locale.ROOT);
        Map<String, List<AccountRow>> sections = new LinkedHashMap<>();
        for (AccountRow r : sections(rows)) {
            if (!show.takes(r) || !q.isEmpty() && !matches(r, q)) {
                continue;
            }
            sections.computeIfAbsent(section(r), k -> new ArrayList<>()).add(r);
        }
        List<Line> lines = new ArrayList<>();
        for (Map.Entry<String, List<AccountRow>> e : sections.entrySet()) {
            if (by != By.NONE) {
                lines.add(new Line(e.getKey(), null, e.getValue()));
            }
            if (by == By.NONE || !folded.contains(e.getKey())) {
                for (AccountRow r : e.getValue()) {
                    lines.add(new Line(e.getKey(), r, List.of()));
                }
            }
        }
        boolean same = lines.size() == model.lines.size();
        model.lines = lines;
        if (same) {
            model.fireTableRowsUpdated(0, Math.max(0, lines.size() - 1));
        } else {
            model.fireTableDataChanged();
        }
        table.clearSelection();
        for (int i = 0; i < lines.size(); i++) {
            Line l = lines.get(i);
            if (l.heading() ? keepHeadings.contains(l.section()) : keep.contains(l.row().name())
                    && !keepHeadings.contains(l.section())) {
                table.addRowSelectionInterval(i, i);
            }
        }
        for (Show s : Show.values()) {
            long n = rows.stream().filter(s::takes).count();
            shows.get(s).setText(s.label() + "  " + n);
        }
        long bad = rows.stream().filter(r -> r.problem() != null).count();
        problems.setText(bad > 0 ? String.valueOf(bad) : "");
        problems.setIcon(DeckIcons.icon(DeckIcons.Kind.WARN, 14, bad > 0 ? DeckPalette.p().bad() : DeckPalette.p().dim()));
        problems.setForeground(bad > 0 ? DeckPalette.p().bad() : DeckPalette.p().text());
        updateTotals();
        if (hint.getParent() instanceof JComponent bar) {
            fitHint(bar); // the totals' length changed
        }
        updatePicked();
    }

    /** The order of the sections: groups (or servers) by name, accounts without one last; problems first inside each. */
    private List<AccountRow> sections(List<AccountRow> all) {
        List<AccountRow> sorted = new ArrayList<>(all);
        sorted.sort(java.util.Comparator.comparing((AccountRow r) -> section(r).equals(noSection()) ? 1 : 0)
                .thenComparing(r -> section(r), String.CASE_INSENSITIVE_ORDER)
                .thenComparing(r -> r.problem() == null ? 1 : 0));
        return sorted;
    }

    private String section(AccountRow r) {
        return switch (by) {
            case GROUPS -> r.group().isEmpty() ? noSection() : r.group();
            case SERVERS -> r.server().toUpperCase(Locale.ROOT);
            case NONE -> "";
        };
    }

    private static String noSection() {
        return orbit.app.I18n.t("No group");
    }

    private static boolean matches(AccountRow r, String q) {
        return (r.name() + " " + r.login() + " " + r.server() + " " + r.config() + " " + configText(r.config()) + " " + r.doing() + " " + r.group()).toLowerCase(Locale.ROOT)
                .contains(q);
    }

    /** The selected accounts: account rows, and every account of a selected heading's section. */
    List<String> selected() {
        Set<String> out = new LinkedHashSet<>();
        for (int i : table.getSelectedRows()) {
            if (i >= model.lines.size()) {
                continue;
            }
            Line l = model.lines.get(i);
            if (l.heading()) {
                l.members().forEach(m -> out.add(m.name()));
            } else {
                out.add(l.row().name());
            }
        }
        return new ArrayList<>(out);
    }

    private boolean running(String name) {
        return rows.stream().anyMatch(r -> r.name().equals(name) && r.running());
    }

    private void updatePicked() {
        int n = selected().size();
        picked.setText(n == 0 ? orbit.app.I18n.t("nothing selected") : orbit.app.I18n.t("selected: ") + n);
    }

    private void updateTotals() {
        long on = rows.stream().filter(AccountRow::running).count();
        double uri = rows.stream().filter(r -> r.uridiumPerHour() > 0).mapToDouble(AccountRow::uridiumPerHour).sum();
        double credits = rows.stream().filter(r -> r.creditsPerHour() > 0).mapToDouble(AccountRow::creditsPerHour).sum();
        int deaths = rows.stream().filter(r -> r.deaths() > 0).mapToInt(AccountRow::deaths).sum();
        long bad = rows.stream().filter(r -> r.problem() != null).count();
        totals.setText("<html><nobr>" + orbit.app.I18n.t("Running") + " <b>" + on + "</b> " + orbit.app.I18n.t("of") + " " + rows.size()
                + "  ·  Σ " + orbit.app.I18n.t("uridium/h") + " <b>" + num(uri) + "</b>  ·  Σ " + orbit.app.I18n.t("credits/h")
                + " <b>" + num(credits) + "</b>  ·  " + orbit.app.I18n.t("deaths this session") + " <b>" + deaths + "</b>"
                + (bad > 0 ? "  ·  <font color='" + DeckPalette.hex(DeckPalette.p().bad()) + "'>" + orbit.app.I18n.t("Problems") + " " + bad + "</font>" : "") + "</html>");
    }

    static String num(double v) {
        return v < 0 ? "—" : String.format("%,.0f", v).replace(' ', ' ');
    }

    // ---- menus ----

    private JPopupMenu rowMenu(AccountRow r) {
        return rowMenu(host, r);
    }

    /** The account's menu (the row's right button, ⋯ in the row or on a tile). */
    static JPopupMenu rowMenu(DeckView.Host host, AccountRow r) {
        JPopupMenu m = new JPopupMenu();
        m.add(item(orbit.app.I18n.t("Open the account's tab"), () -> host.openAccount(r.name())));
        if (r.canPause()) {
            m.add(item(r.paused() ? orbit.app.I18n.t("Continue") : orbit.app.I18n.t("Pause"), () -> host.pause(r.name(), !r.paused())));
        }
        m.add(item(r.running() ? orbit.app.I18n.t("Stop") : orbit.app.I18n.t("Start"),
                () -> {
                    if (r.running()) {
                        host.stop(List.of(r.name()));
                    } else {
                        host.start(List.of(r.name()));
                    }
                }));
        if (r.started() && !r.running()) {
            m.add(item(orbit.app.I18n.t("Remove from «All»"), () -> host.forget(r.name())));
        }
        m.addSeparator();
        JMenu config = new JMenu(orbit.app.I18n.t("Config"));
        fillConfigs(host, config, r);
        m.add(config);
        m.add(item(orbit.app.I18n.t("Check proxy"), () -> host.checkProxy(r.name())));
        m.add(item(orbit.app.I18n.t("Group…"), () -> host.assignGroup(r.name())));
        m.add(item(orbit.app.I18n.t("LoW group…"), () -> host.lowGroup(r.name())));
        m.addSeparator();
        m.add(item(orbit.app.I18n.t("Edit…"), () -> host.edit(r.name())));
        JMenuItem del = item(orbit.app.I18n.t("Delete"), () -> host.remove(r.name()));
        del.setForeground(DeckPalette.p().bad());
        m.add(del);
        return m;
    }

    private JPopupMenu configMenu(AccountRow r) {
        return configMenu(host, r);
    }

    /** The configs to switch the account to (a click on its config). */
    static JPopupMenu configMenu(DeckView.Host host, AccountRow r) {
        JPopupMenu m = new JPopupMenu();
        JMenu holder = new JMenu();
        fillConfigs(host, holder, r);
        for (Component c : holder.getMenuComponents()) {
            m.add(c);
        }
        return m;
    }

    /** The account's config in words: «🎓 Starter · EIC x-2» for a starter config (docs/LEVELING.md), «—» none. */
    static String configText(String cfg) {
        return cfg == null ? "—" : orbit.app.gui.StarterChoice.leveling(cfg) ? orbit.app.gui.StarterChoice.label(orbit.app.gui.StarterChoice.AUTO, cfg) : cfg;
    }

    /**
     * «Starter» first (in place of the leveling folder: one item, or one per faction while the account's faction is not
     * known — docs/LEVELING.md «Choosing «Starter»»), then the configs by folders (Default with its sub-folders), the
     * account's own ticked.
     */
    private static void fillConfigs(DeckView.Host host, JMenu into, AccountRow r) {
        // «Starter» last in the «Default» submenu (not the main choice), in place of the
        // leveling folder
        JMenu defaults = new JMenu(orbit.config.ConfigStore.DEFAULT_FOLDER);
        into.add(defaults);
        List<JMenuItem> starters = new java.util.ArrayList<>();
        for (String item : orbit.app.gui.StarterChoice.items(r.name(), r.config())) {
            JMenuItem it = new javax.swing.JCheckBoxMenuItem(orbit.app.gui.StarterChoice.label(item, r.config()),
                    orbit.app.gui.StarterChoice.same(item, r.config()));
            it.addActionListener(a -> {
                String to = orbit.app.gui.StarterChoice.resolve(item, r.name(), r.config());
                if (to != null && !to.equals(r.config())) {
                    host.switchConfig(r.name(), to);
                }
            });
            starters.add(it);
        }
        for (Map.Entry<String, List<String>> e : orbit.app.gui.StarterChoice.withoutLeveling(orbit.app.gui.ConfigBox.folders()).entrySet()) {
            String category = orbit.config.ConfigStore.categoryOf(e.getKey());
            boolean inDefault = category != null || e.getKey().equals(orbit.config.ConfigStore.DEFAULT_FOLDER);
            JMenu folder = category != null ? new JMenu(orbit.app.I18n.t(category)) : null;
            for (String n : e.getValue()) {
                JMenuItem it = new javax.swing.JCheckBoxMenuItem(n, n.equals(r.config()));
                it.addActionListener(a -> {
                    if (!n.equals(r.config())) {
                        host.switchConfig(r.name(), n);
                    }
                });
                if (folder != null) {
                    folder.add(it);
                } else if (inDefault) {
                    defaults.add(it); // «Default» itself, no category
                } else {
                    if (folder == null) {
                        folder = new JMenu(e.getKey().isEmpty() ? orbit.app.I18n.t("No folder") : e.getKey());
                    }
                    folder.add(it);
                }
            }
            if (folder != null) {
                (category != null ? defaults : into).add(folder);
            }
        }
        if (defaults.getMenuComponentCount() > 0) {
            defaults.addSeparator();
        }
        starters.forEach(defaults::add);
    }

    private JPopupMenu problemsMenu() {
        JPopupMenu m = new JPopupMenu();
        List<AccountRow> bad = rows.stream().filter(r -> r.problem() != null).toList();
        if (bad.isEmpty()) {
            JMenuItem none = new JMenuItem(orbit.app.I18n.t("No problems"));
            none.setEnabled(false);
            m.add(none);
        }
        for (AccountRow r : bad) {
            m.add(item(r.name() + " — " + r.problem(), () -> {
                show = Show.PROBLEMS;
                shows.get(show).setSelected(true);
                rebuild();
            }));
        }
        return m;
    }

    private JPopupMenu moreMenu() {
        JPopupMenu m = new JPopupMenu();
        m.add(item(orbit.app.I18n.t("Configs…"), host::configs));
        m.add(item(orbit.app.I18n.t("LoW group…"), () -> host.lowGroup(selected().isEmpty() ? null : selected().getFirst())));
        JMenu sets = new JMenu(orbit.app.I18n.t("Sets"));
        for (Component c : host.sets().getComponents()) {
            sets.add(c);
        }
        m.add(sets);
        m.addSeparator();
        m.add(item(orbit.app.I18n.t("Master password…"), host::masterPassword));
        return m;
    }

    private static JMenuItem item(String text, Runnable action) {
        JMenuItem it = new JMenuItem(text);
        it.addActionListener(e -> action.run());
        return it;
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
        p.setPreferredSize(new Dimension(6, 1));
        return p;
    }

    // ---- model and renderers ----

    final class Model extends AbstractTableModel {
        List<Line> lines = new ArrayList<>();

        @Override
        public int getRowCount() {
            return lines.size();
        }

        @Override
        public int getColumnCount() {
            return 10;
        }

        @Override
        public String getColumnName(int c) {
            return switch (c) {
                case C_NAME -> orbit.app.I18n.t("Account");
                case C_DOING -> orbit.app.I18n.t("Doing");
                case C_MAP -> orbit.app.I18n.t("Map");
                case C_HP -> "HP";
                case C_CONFIG -> orbit.app.I18n.t("Config");
                case C_URI -> orbit.app.I18n.t("Uridium/h");
                case C_CREDITS -> orbit.app.I18n.t("Credits/h");
                case C_DEATHS -> orbit.app.I18n.t("Deaths");
                case C_SESSION -> orbit.app.I18n.t("Session");
                default -> "";
            };
        }

        @Override
        public Object getValueAt(int row, int c) {
            Line l = lines.get(row);
            if (l.heading()) {
                return switch (c) {
                    case C_NAME -> l.section();
                    case C_URI -> num(l.members().stream().filter(r -> r.uridiumPerHour() > 0).mapToDouble(AccountRow::uridiumPerHour).sum());
                    case C_CREDITS -> num(l.members().stream().filter(r -> r.creditsPerHour() > 0).mapToDouble(AccountRow::creditsPerHour).sum());
                    case C_DEATHS -> String.valueOf(l.members().stream().filter(r -> r.deaths() > 0).mapToInt(AccountRow::deaths).sum());
                    default -> "";
                };
            }
            AccountRow r = l.row();
            return switch (c) {
                case C_NAME -> r.name();
                case C_DOING -> r.problem() != null ? r.problem() : r.doing();
                case C_MAP -> r.map().isEmpty() ? "—" : r.map();
                case C_HP -> r.hp();
                case C_CONFIG -> configText(r.config());
                case C_URI -> num(r.uridiumPerHour());
                case C_CREDITS -> num(r.creditsPerHour());
                case C_DEATHS -> r.deaths() < 0 ? "—" : String.valueOf(r.deaths());
                case C_SESSION -> r.session().isEmpty() ? "—" : r.session();
                default -> "";
            };
        }
    }


    /** Text cells: headings bold on the surface colour, problems red, the name with its state dot and server. */
    final class Renderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean focus, int row, int col) {
            super.getTableCellRendererComponent(t, v, sel, false, row, col);
            col = t.convertColumnIndexToModel(col); // columns may be hidden (the iBot window)
            Line l = model.lines.get(row);
            setIcon(null);
            setToolTipText(null);
            setHorizontalAlignment(col == C_URI || col == C_CREDITS || col == C_DEATHS || col == C_SESSION
                    ? SwingConstants.RIGHT : SwingConstants.LEFT);
            setFont(t.getFont());
            setForeground(DeckPalette.p().text());
            setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
            if (l.heading()) {
                if (!sel) {
                    setBackground(DeckPalette.p().headingRow());
                }
                long on = l.members().stream().filter(AccountRow::running).count();
                boolean bad = l.members().stream().anyMatch(r -> r.problem() != null);
                // one line at any width: the name cut with «…», the count beside it (an HTML heading wrapped onto a cut
                // second line in a narrow column, seen live 2026-12-05)
                boolean narrow = true;
                if (col == C_NAME && narrow) {
                    // one line, cut with «…» (HTML wrapped it onto a cut second line in the narrow column)
                    setFont(t.getFont().deriveFont(java.awt.Font.BOLD));
                    setText((folded.contains(l.section()) ? "▸ " : "▾ ") + l.section());
                    setToolTipText(l.section());
                } else if (col == C_NAME) {
                    setText("<html><b>" + (folded.contains(l.section()) ? "▸ " : "▾ ") + esc(l.section()) + "</b>&nbsp;&nbsp;"
                            + "<font color='" + DeckPalette.hex(bad ? DeckPalette.p().bad() : DeckPalette.p().dim()) + "'>" + on
                            + " / " + l.members().size() + "</font></html>");
                } else if (col == C_DOING && narrow) {
                    setForeground(bad ? DeckPalette.p().bad() : DeckPalette.p().dim());
                    setText(on + " / " + l.members().size() + (folded.contains(l.section()) ? "  ·  " + orbit.app.I18n.t("folded") : ""));
                } else if (col == C_DOING) {
                    setForeground(DeckPalette.p().dim());
                    setText(folded.contains(l.section()) ? orbit.app.I18n.t("folded") : "");
                } else if (col == C_URI || col == C_CREDITS || col == C_DEATHS) {
                    setForeground(DeckPalette.p().dim());
                }
                return this;
            }
            AccountRow r = l.row();
            if (!sel) {
                setBackground(r.problem() != null ? DeckPalette.p().problemRow() : DeckPalette.p().field());
            }
            if (col == C_NAME) {
                setIcon(new Dot(r.color()));
                setIconTextGap(7);
                String login = loginShown(r);
                setText("<html><nobr>" + esc(r.name()) + "&nbsp;&nbsp;<font color='" + DeckPalette.hex(DeckPalette.p().dim()) + "' size='-1'>"
                        + (login.isEmpty() ? "" : esc(login) + " · ") + esc(r.server().toUpperCase(Locale.ROOT)) + "</font></html>");
                setToolTipText(login.isEmpty() ? null : r.name() + " — " + login + " · " + r.server().toUpperCase(Locale.ROOT));
            } else if (col == C_DOING) {
                if (r.problem() != null) {
                    setForeground(DeckPalette.p().bad());
                } else if (!r.running()) {
                    setForeground(DeckPalette.p().dim());
                } else if (r.paused()) {
                    setForeground(DeckPalette.p().warn());
                    setText(orbit.app.I18n.t("Paused") + " · " + v);
                }
                setToolTipText(String.valueOf(v));
            } else if (col == C_CONFIG) {
                setText(String.valueOf(v) + "  ⌄");
                setToolTipText(orbit.app.I18n.t("Click — choose another config (the account switches at once)"));
            } else if ("—".equals(v)) {
                setForeground(DeckPalette.p().dim());
            }
            return this;
        }
    }

    /** The config as a closed drop-down list (a click on it opens the configs). */
    final class ConfigRenderer extends DeckStyle.ConfigCell implements javax.swing.table.TableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean focus, int row, int col) {
            Line l = model.lines.get(row);
            text = l.heading() ? "" : String.valueOf(v);
            back = sel ? t.getSelectionBackground() : l.heading() ? DeckPalette.p().headingRow()
                    : l.row().problem() != null ? DeckPalette.p().problemRow() : DeckPalette.p().field();
            setFont(t.getFont().deriveFont(12f));
            setToolTipText(l.heading() ? null : orbit.app.I18n.t("Click — choose another config (the account switches at once)"));
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (text.isEmpty()) {
                g.setColor(back);
                g.fillRect(0, 0, getWidth(), getHeight());
                return;
            }
            super.paintComponent(g);
        }
    }

    /** The hull as a thin bar (green, amber under half, red under a quarter); nothing when not in game. */
    final class HpRenderer extends JComponent implements javax.swing.table.TableCellRenderer {
        private double hp;
        private Color back;

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean focus, int row, int col) {
            Line l = model.lines.get(row);
            hp = l.heading() || !(v instanceof Double d) ? Double.NaN : d;
            back = sel ? t.getSelectionBackground() : l.heading() ? DeckPalette.p().headingRow()
                    : l.row().problem() != null ? DeckPalette.p().problemRow() : DeckPalette.p().field();
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            g.setColor(back);
            g.fillRect(0, 0, getWidth(), getHeight());
            if (Double.isNaN(hp)) {
                return;
            }
            int w = getWidth() - 16;
            int y = getHeight() / 2 - 4;
            g.setColor(DeckPalette.p().track());
            g.fillRect(8, y, w, 8);
            if (hp >= 0) {
                g.setColor(hp < 0.25 ? DeckPalette.p().bad() : hp < 0.5 ? DeckPalette.p().warn() : DeckPalette.p().hp());
                g.fillRect(8, y, (int) Math.round(w * Math.min(1, hp)), 8);
            }
        }
    }

    /** The row's buttons drawn in the cell: start or stop, pause or continue, ⋯ (a heading: ▶ and ■ for the group). */
    final class ActionsRenderer extends JComponent implements javax.swing.table.TableCellRenderer {
        private DeckIcons.Kind[] kinds;
        private Color[] colors;
        private boolean[] enabled;
        private Color back;

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean focus, int row, int col) {
            Line l = model.lines.get(row);
            if (l.heading()) {
                kinds = new DeckIcons.Kind[] {DeckIcons.Kind.PLAY, DeckIcons.Kind.STOP};
                colors = new Color[] {DeckPalette.p().go(), DeckPalette.p().bad()};
                enabled = new boolean[] {true, true};
            } else {
                AccountRow r = l.row();
                kinds = new DeckIcons.Kind[] {r.running() ? DeckIcons.Kind.STOP : DeckIcons.Kind.PLAY,
                    r.paused() ? DeckIcons.Kind.PLAY : DeckIcons.Kind.PAUSE, DeckIcons.Kind.MORE};
                colors = new Color[] {r.running() ? DeckPalette.p().bad() : DeckPalette.p().go(), r.paused() ? DeckPalette.p().go() : DeckPalette.p().warn(),
                    DeckPalette.p().text()};
                enabled = new boolean[] {true, r.canPause(), true};
            }
            back = sel ? t.getSelectionBackground() : l.heading() ? DeckPalette.p().headingRow()
                    : l.row().problem() != null ? DeckPalette.p().problemRow() : DeckPalette.p().field();
            return this;
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(back);
            g.fillRect(0, 0, getWidth(), getHeight());
            int n = kinds.length;
            int slot = getWidth() / 3; // the click areas are thirds of the cell
            int bw = Math.min(30, slot - 6);
            int bh = 22;
            int y = (getHeight() - bh) / 2;
            for (int i = 0; i < n; i++) {
                int x = (n == 2 ? i * slot + slot / 2 : i * slot) + (slot - bw) / 2;
                g.setColor(DeckPalette.p().button());
                g.fillRoundRect(x, y, bw, bh, 6, 6);
                g.setColor(DeckPalette.p().border());
                g.drawRoundRect(x, y, bw, bh, 6, 6);
                Color c = enabled[i] ? colors[i] : DeckPalette.p().disabled();
                DeckIcons.icon(kinds[i], 12, c).paintIcon(this, g, x + (bw - 12) / 2, y + (bh - 12) / 2);
            }
            g.dispose();
        }
    }

    /** The state's dot before the name. */
    record Dot(Color color) implements javax.swing.Icon {
        @Override
        public void paintIcon(Component c, Graphics g0, int x, int y) {
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(color);
            g.fillOval(x, y + 1, 8, 8);
            g.dispose();
        }

        @Override
        public int getIconWidth() {
            return 8;
        }

        @Override
        public int getIconHeight() {
            return 10;
        }
    }

    /** The login beside the name, {@code ""} when it says nothing new (none, or the name is the login). */
    static String loginShown(AccountRow r) {
        String l = r.login() == null ? "" : r.login().strip();
        return l.equalsIgnoreCase(r.name()) ? "" : l;
    }

    private static String esc(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    // tests
    void searchForTest(String q) {
        search.setText(q);
    }

    Model model() {
        return model;
    }

    JTable table() {
        return table;
    }

    void showOnly(Show s) {
        show = s;
        rebuild();
    }

    void groupBy(By b) {
        by = b;
        rebuild();
    }

    void fold(String section) {
        folded.add(section);
        rebuild();
    }
}
