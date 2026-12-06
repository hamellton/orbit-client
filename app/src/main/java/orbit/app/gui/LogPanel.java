package orbit.app.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.prefs.Preferences;
import javax.swing.AbstractListModel;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JCheckBoxMenuItem;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.KeyStroke;
import javax.swing.ListCellRenderer;
import javax.swing.ListSelectionModel;
import javax.swing.Timer;
import javax.swing.UIManager;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import orbit.app.log.LogCategory;
import orbit.app.log.LogEntry;
import orbit.app.log.LogStore;

/**
 * The log of the window: Journal (what matters: starts, stops, deaths, quests, sales, hourly summaries, problems),
 * All (every line, repeats folded into one row with ×N) or Problems (warnings, errors); the subjects in a list
 * with their counts (a click — on/off, a double click — only this one); the account (in the All tab), the period, a
 * search; rows coloured by subject and weight; the row picked — its full text, repeats and times below.
 */
public final class LogPanel extends JPanel {

    enum Mode { JOURNAL, ALL, PROBLEMS }

    static final int ROW_H = 22;
    /** How many rows the view keeps at most. */
    static final int MAX_ROWS = 100_000;
    // the rows' colours in the window's theme (docs/DECK.md «Themes»): soft tints on white in the light one
    private static Color rowAlt() {
        return Theme.light() ? new Color(0xf2f5f9) : new Color(0x111720);
    }

    private static Color warnFg() {
        return Theme.light() ? new Color(0x9a6200) : new Color(0xfbbf24);
    }

    private static Color errorFg() {
        return Theme.light() ? new Color(0xc0392b) : new Color(0xf87171);
    }

    private static Color warnBg() {
        return Theme.light() ? new Color(0xfff5d9) : new Color(0x2a2414);
    }

    private static Color errorBg() {
        return Theme.light() ? new Color(0xfde6e3) : new Color(0x2e1719);
    }

    private static Color summaryBg() {
        return Theme.light() ? new Color(0xefeafb) : new Color(0x1d1830);
    }

    private static Color routine() {
        return Theme.light() ? new Color(0x3d4a5a) : new Color(0xa3adbb);
    }

    /** A colour made for the dark ground, as ink on the light one: its hue kept, dark enough to read on white. */
    static Color ink(Color c) {
        if (!Theme.light()) {
            return c;
        }
        float[] hsb = Color.RGBtoHSB(c.getRed(), c.getGreen(), c.getBlue(), null);
        Color dark = Color.getHSBColor(hsb[0], Math.min(1f, hsb[1] * 1.1f), Math.min(hsb[2], 0.55f));
        return new Color(dark.getRed(), dark.getGreen(), dark.getBlue(), c.getAlpha());
    }
    private static final Color[] ACCOUNT_COLORS = {new Color(0x38bdf8), new Color(0xf472b6), new Color(0xa3e635),
            new Color(0xfbbf24), new Color(0xc084fc), new Color(0x2dd4bf), new Color(0xfb923c), new Color(0x60a5fa)};
    /** The ready periods; any other can be typed in (hours, minutes in Russian units; a bare number = minutes). */
    /** Translated anew after a change of the window's language; the same object within one language. */
    static String[] PERIODS() {
        return orbit.world.I18n.cached("orbit/app/gui/LogPanel.java#PERIODS", () -> new String[] {orbit.app.I18n.t("All time"), orbit.app.I18n.t("5 min"), orbit.app.I18n.t("10 min"), orbit.app.I18n.t("15 min"), orbit.app.I18n.t("20 min"), orbit.app.I18n.t("30 min"), orbit.app.I18n.t("1 h"), orbit.app.I18n.t("2 h"),
            orbit.app.I18n.t("3 h"), orbit.app.I18n.t("6 h"), orbit.app.I18n.t("12 h"), orbit.app.I18n.t("24 h")});
    }
    private static final java.util.regex.Pattern PERIOD_PART =
            java.util.regex.Pattern.compile("(\\d+(?:[.,]\\d+)?)\\s*(сут|дн|доб|д|год|час|ч|хв|мин|м|сек|с|d|h|m|s)?[а-яіїєґa-z]*");
    private static final Preferences PREFS = Preferences.userRoot().node("orbit/log");

    private final LogStore store;
    /** The tab's account, or {@code null} for every account (the All tab). */
    private final String fixedAccount;
    /** Only the account's own lines, not those of no account. */
    private final boolean strict;

    private Mode mode;
    private final Set<LogCategory> hidden = EnumSet.noneOf(LogCategory.class);
    private String account;
    private long periodMs;
    private String query = "";

    private final Rows model = new Rows();
    private final JList<LogEntry> list = new JList<>(model);
    private final JScrollPane scroll;
    private final Map<LogCategory, Integer> counts = new EnumMap<>(LogCategory.class);
    private final JComboBox<String> accounts = new JComboBox<>();
    private final JLabel status = new JLabel();
    private final JTextArea detail = new JTextArea();
    private final JScrollPane detailScroll;
    private final JPanel detailBox;
    private final JToggleButton follow = new JToggleButton(orbit.app.I18n.t("↓ Follow"), true);
    /**
     * Over the list's bottom while it is scrolled up and new lines came: a "new: 12" button with an arrow — a click
     * goes to them and follows again.
     */
    private final JButton fresh = new JButton();
    private int unseen;
    private final JLabel problemCount = new JLabel();
    private JButton prevProblem;
    private JButton nextProblem;
    private final ConcurrentLinkedQueue<LogEntry> incoming = new ConcurrentLinkedQueue<>();
    private final List<String> knownAccounts = new ArrayList<>();
    private final Runnable unsubscribe;
    private final Timer drain;
    private final Timer ageing;
    private final Timer seconds;
    private JButton sections;
    private final Map<Mode, JToggleButton> modeButtons = new EnumMap<>(Mode.class);
    private long seenSeq;
    private boolean adjusting;

    /**
     * @param fixedAccount the tab's account, {@code null} for all accounts with an account choice
     * @param strict       only the account's own lines (the manager's tabs)
     */
    public LogPanel(LogStore store, String fixedAccount, boolean strict) {
        super(new BorderLayout());
        this.store = store;
        this.fixedAccount = fixedAccount;
        this.strict = strict;
        this.mode = Mode.valueOf(PREFS.get("mode", Mode.JOURNAL.name()));
        setBackground(Theme.BACKGROUND);

        list.setBackground(Theme.BACKGROUND);
        list.setFixedCellHeight(ROW_H);
        list.setCellRenderer(new RowRenderer());
        list.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        list.addListSelectionListener(e -> showDetail());
        list.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_C, menuKey()),
                "orbit.copy");
        list.getActionMap().put("orbit.copy", action(this::copySelected));
        list.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                // a row picked to read: new lines must not scroll it away
                if (list.locationToIndex(e.getPoint()) < model.getSize() - 1) {
                    follow.setSelected(false);
                }
                popup(e);
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                popup(e);
            }
        });
        scroll = new JScrollPane(list);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Theme.BACKGROUND);
        scroll.getVerticalScrollBar().setUnitIncrement(ROW_H);
        // scrolled up by hand: stop following; back at the bottom: follow again
        scroll.getVerticalScrollBar().addAdjustmentListener(e -> {
            if (!adjusting && e.getValueIsAdjusting()) {
                follow.setSelected(atBottom());
            }
        });
        scroll.addMouseWheelListener(e -> javax.swing.SwingUtilities.invokeLater(() -> follow.setSelected(atBottom())));

        detail.setEditable(false);
        detail.setLineWrap(true);
        detail.setWrapStyleWord(true);
        detail.setBackground(Theme.SURFACE);
        detail.setForeground(Theme.TEXT);
        detail.setFont(font(12f));
        detail.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        detailScroll = new JScrollPane(detail);
        detailScroll.setBorder(BorderFactory.createEmptyBorder());
        // the row's details with a plain way out: ✕, or Esc
        JButton close = new JButton(orbit.app.I18n.t("✕  Close"));
        close.putClientProperty("JButton.buttonType", "roundRect");
        close.setFont(font(11.5f));
        close.setFocusable(false);
        close.setToolTipText(orbit.app.I18n.t("Close details (Esc)"));
        close.addActionListener(e -> list.clearSelection());
        JPanel closeBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        closeBox.setBackground(Theme.SURFACE);
        closeBox.add(close);
        JPanel closeColumn = new JPanel(new BorderLayout());
        closeColumn.setBackground(Theme.SURFACE);
        closeColumn.add(closeBox, BorderLayout.NORTH);
        detailBox = new JPanel(new BorderLayout());
        detailBox.setBackground(Theme.SURFACE);
        detailBox.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER));
        detailBox.add(detailScroll, BorderLayout.CENTER);
        detailBox.add(closeColumn, BorderLayout.EAST);
        detailBox.setPreferredSize(new Dimension(100, 74));
        detailBox.setVisible(false);
        getInputMap(WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "orbit.closeDetail");
        getActionMap().put("orbit.closeDetail", action(list::clearSelection));

        JPanel south = new JPanel(new BorderLayout());
        south.setOpaque(false);
        south.add(detailBox, BorderLayout.CENTER);
        status.setForeground(Theme.DIM);
        status.setFont(font(11f));
        status.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER),
                BorderFactory.createEmptyBorder(3, 12, 3, 12)));
        south.add(status, BorderLayout.SOUTH);

        add(toolbar(), BorderLayout.NORTH);
        fresh.setVisible(false);
        fresh.setFocusable(false);
        fresh.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        fresh.putClientProperty("JButton.buttonType", "roundRect");
        fresh.setBackground(Theme.light() ? Theme.ACCENT : new java.awt.Color(0x24496b));
        fresh.setForeground(Theme.light() ? java.awt.Color.WHITE : Theme.TEXT);
        fresh.setToolTipText(orbit.app.I18n.t("To the last lines — and keep following"));
        fresh.addActionListener(e -> {
            follow.setSelected(true);
            toEnd();
        });
        JPanel over = new JPanel(null) {
            @Override
            public boolean isOptimizedDrawingEnabled() {
                return false; // the button lies over the list
            }

            @Override
            public void doLayout() {
                scroll.setBounds(0, 0, getWidth(), getHeight());
                java.awt.Dimension d = fresh.getPreferredSize();
                fresh.setBounds(getWidth() - d.width - 28, getHeight() - d.height - 10, d.width, d.height);
            }
        };
        over.add(fresh);
        over.add(scroll);
        add(over, BorderLayout.CENTER);
        getInputMap(WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, menuKey()),
                "orbit.toEnd");
        getActionMap().put("orbit.toEnd", action(() -> {
            follow.setSelected(true);
            toEnd();
        }));
        add(south, BorderLayout.SOUTH);
        setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER));
        setPreferredSize(new Dimension(1000, 260));
        setMinimumSize(new Dimension(100, 0));

        unsubscribe = store.listen(incoming::add);
        rebuild();
        // a row counting seconds (a logout under way): the list drawn again each second
        seconds = new Timer(1_000, e -> {
            if (shown().stream().anyMatch(r -> r.liveSince() > 0)) {
                list.repaint();
            }
        });
        seconds.start();
        drain = new Timer(250, e -> drain());
        drain.start();
        // «the last hour» moves on: rows that left it go
        ageing = new Timer(10_000, e -> {
            if (periodMs > 0) {
                rebuild();
            }
        });
        ageing.start();
    }

    /** No more lines: the tab was closed. */
    public void dispose() {
        unsubscribe.run();
        drain.stop();
        ageing.stop();
        seconds.stop();
    }

    // ---- toolbar ----

    private JComponent toolbar() {
        JPanel bar = new JPanel(new WrapLayout(FlowLayout.LEFT, 6, 4));
        bar.setBackground(Theme.SURFACE);
        bar.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
                BorderFactory.createEmptyBorder(0, 6, 0, 6)));

        ButtonGroup modes = new ButtonGroup();
        for (Mode m : Mode.values()) {
            JToggleButton b = new JToggleButton(switch (m) {
                case JOURNAL -> orbit.app.I18n.t("Log");
                case ALL -> orbit.app.I18n.t("All");
                case PROBLEMS -> orbit.app.I18n.t("Problems");
            }, m == mode);
            // the chosen one filled, the others plain: no doubt which is on
            b.putClientProperty("FlatLaf.style", "arc: 6; selectedBackground: " + (Theme.light() ? Theme.hex(Theme.ACCENT)
                    : "#0e5a7c") + "; background: " + Theme.hex(Theme.FIELD) + "; font: bold");
            // the words white on the chosen one, dim on the others (a set foreground hid FlatLaf's selected one)
            b.addItemListener(e -> b.setForeground(b.isSelected() ? java.awt.Color.WHITE : Theme.DIM));
            b.setForeground(m == mode ? java.awt.Color.WHITE : Theme.DIM);
            b.setToolTipText(switch (m) {
                case JOURNAL -> orbit.app.I18n.t("Key events: start and stop, deaths, quests, sales, map changes, hourly summary, problems");
                case ALL -> orbit.app.I18n.t("All lines; identical lines in a row folded into one (×N)");
                case PROBLEMS -> orbit.app.I18n.t("Warnings and errors only");
            });
            b.setFocusable(false);
            b.addActionListener(e -> {
                mode = m;
                PREFS.put("mode", m.name());
                rebuild();
            });
            modes.add(b);
            modeButtons.put(m, b);
            bar.add(b);
        }
        bar.add(separator());

        if (fixedAccount == null) {
            accounts.addItem(orbit.app.I18n.t("All accounts"));
            accounts.setToolTipText(orbit.app.I18n.t("Whose lines to show"));
            accounts.addActionListener(e -> {
                int i = accounts.getSelectedIndex();
                String a = i <= 0 || i > knownAccounts.size() ? null : knownAccounts.get(i - 1);
                if (!java.util.Objects.equals(a, account)) {
                    account = a;
                    rebuild();
                }
            });
            refreshAccounts();
            bar.add(accounts);
        }
        JComboBox<String> period = new JComboBox<>(PERIODS());
        period.setEditable(true);
        period.setPrototypeDisplayValue(orbit.app.I18n.t("All time  "));
        period.setToolTipText(orbit.app.I18n.t("Time span to show: pick or type your own — «2h 10m», «45m», «1.5h», «90» (minutes)"));
        period.addActionListener(e -> {
            Long ms = parsePeriod(String.valueOf(period.getSelectedItem()));
            period.putClientProperty("JComponent.outline", ms == null ? "error" : null);
            if (ms != null && ms != periodMs) {
                periodMs = ms;
                rebuild();
            }
        });
        bar.add(period);

        JTextField search = new JTextField(16);
        search.putClientProperty("JTextField.placeholderText", orbit.app.I18n.t("Search (⌘F)"));
        search.putClientProperty("JTextField.showClearButton", true);
        search.setToolTipText(orbit.app.I18n.t("Words from the line, section name or account"));
        Timer typing = new Timer(200, e -> {
            query = search.getText().strip().toLowerCase(Locale.ROOT);
            rebuild();
        });
        typing.setRepeats(false);
        search.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                typing.restart();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                typing.restart();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                typing.restart();
            }
        });
        getInputMap(WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(
                KeyStroke.getKeyStroke(KeyEvent.VK_F, menuKey()), "orbit.find");
        getActionMap().put("orbit.find", action(search::requestFocusInWindow));
        bar.add(search);

        JButton prev = small(orbit.app.I18n.t("↑ Prev."), orbit.app.I18n.t("Previous problem (⌥↑)"));
        prev.addActionListener(e -> jumpToProblem(-1));
        JButton next = small(orbit.app.I18n.t("Next ↓"), orbit.app.I18n.t("Next problem (⌥↓)"));
        next.addActionListener(e -> jumpToProblem(1));
        problemCount.setForeground(Theme.DIM);
        problemCount.setFont(font(11f));
        problemCount.setToolTipText(orbit.app.I18n.t("Warnings and errors in shown lines"));
        getInputMap(WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(KeyStroke.getKeyStroke(KeyEvent.VK_UP,
                java.awt.event.InputEvent.ALT_DOWN_MASK), "orbit.prevProblem");
        getActionMap().put("orbit.prevProblem", action(() -> jumpToProblem(-1)));
        getInputMap(WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(KeyStroke.getKeyStroke(KeyEvent.VK_DOWN,
                java.awt.event.InputEvent.ALT_DOWN_MASK), "orbit.nextProblem");
        getActionMap().put("orbit.nextProblem", action(() -> jumpToProblem(1)));
        prevProblem = prev;
        nextProblem = next;
        bar.add(prev);
        bar.add(problemCount);
        bar.add(next);

        follow.setFocusable(false);
        follow.setToolTipText(orbit.app.I18n.t("Show new lines at once (turns off if you scroll up; ⌘↓ — to the latest)"));
        follow.addActionListener(e -> {
            if (follow.isSelected()) {
                toEnd();
            }
        });
        follow.addItemListener(e -> {
            if (follow.isSelected()) {
                unseen = 0;
                fresh.setVisible(false);
            }
        });
        bar.add(follow);

        JButton more = small("⋯", orbit.app.I18n.t("More"));
        more.addActionListener(e -> moreMenu().show(more, 0, more.getHeight()));
        bar.add(more);

        // the subjects behind one button ("subjects: all" with an arrow), a list of ticks under it
        sections = new JButton();
        sections.putClientProperty("FlatLaf.style", "arc: 6");
        sections.setFocusable(false);
        sections.setToolTipText(orbit.app.I18n.t("Which sections to show"));
        sections.addActionListener(e -> sectionsMenu().show(sections, 0, sections.getHeight()));
        bar.add(sections, 1 + Mode.values().length); // after the modes and their separator
        bar.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
                BorderFactory.createEmptyBorder(0, 6, 0, 6)));
        return bar;
    }

    /**
     * The subjects' list: show all / hide all, then a tick, a small muted colour mark, the name, the count
     * and "only" per subject. Ticking keeps the list open.
     */
    private JPopupMenu sectionsMenu() {
        JPopupMenu menu = new JPopupMenu();
        JPanel list = new JPanel();
        list.setLayout(new javax.swing.BoxLayout(list, javax.swing.BoxLayout.Y_AXIS));
        list.setBackground(Theme.SURFACE);
        list.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        Map<LogCategory, javax.swing.JCheckBox> boxes = new EnumMap<>(LogCategory.class);
        JPanel head = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        head.setOpaque(false);
        JButton all = link(orbit.app.I18n.t("Show all"));
        JButton none = link(orbit.app.I18n.t("Hide all"));
        all.addActionListener(e -> {
            hidden.clear();
            boxes.forEach((c, b) -> b.setSelected(true));
            syncChips();
            rebuild();
        });
        none.addActionListener(e -> {
            hidden.addAll(EnumSet.allOf(LogCategory.class));
            boxes.forEach((c, b) -> b.setSelected(false));
            syncChips();
            rebuild();
        });
        head.add(all);
        JLabel dot = new JLabel("  ·  ");
        dot.setForeground(Theme.DIM);
        head.add(dot);
        head.add(none);
        head.setAlignmentX(LEFT_ALIGNMENT);
        list.add(head);
        list.add(javax.swing.Box.createVerticalStrut(4));
        for (LogCategory c : LogCategory.values()) {
            JPanel row = new JPanel(new BorderLayout(10, 0));
            row.setOpaque(false);
            row.setAlignmentX(LEFT_ALIGNMENT);
            javax.swing.JCheckBox box = new javax.swing.JCheckBox(c.label(), !hidden.contains(c));
            box.setIcon(null);
            box.setOpaque(false);
            box.setFocusable(false);
            box.setFont(font(12.5f));
            box.addActionListener(e -> {
                if (box.isSelected()) {
                    hidden.remove(c);
                } else {
                    hidden.add(c);
                }
                syncChips();
                rebuild();
            });
            boxes.put(c, box);
            JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
            left.setOpaque(false);
            left.add(new JLabel(new Mark(c.color())));
            left.add(box);
            row.add(left, BorderLayout.WEST);
            JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            right.setOpaque(false);
            int n = counts.getOrDefault(c, 0);
            JLabel count = new JLabel(n > 0 ? String.valueOf(n) : "—");
            count.setForeground(Theme.DIM);
            count.setFont(font(11.5f));
            right.add(count);
            JButton only = link(orbit.app.I18n.t("only"));
            only.setToolTipText(orbit.app.I18n.t("Show only «") + c.label() + "»");
            only.addActionListener(e -> {
                only(c);
                boxes.forEach((k, b) -> b.setSelected(k == c));
            });
            right.add(only);
            row.add(right, BorderLayout.EAST);
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));
            list.add(row);
        }
        list.setPreferredSize(new Dimension(300, list.getPreferredSize().height));
        menu.add(list);
        return menu;
    }

    private static JButton link(String text) {
        JButton b = new JButton(text);
        b.putClientProperty("JButton.buttonType", "borderless");
        b.setForeground(Theme.ACCENT);
        b.setFont(font(11.5f));
        b.setFocusable(false);
        b.setMargin(new java.awt.Insets(1, 2, 1, 2));
        b.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        return b;
    }

    /** A small square of the subject's colour, muted. */
    private record Mark(Color color) implements javax.swing.Icon {
        @Override
        public void paintIcon(Component c, Graphics g0, int x, int y) {
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 200));
            g.fillRoundRect(x, y + 1, 9, 9, 3, 3);
            g.dispose();
        }

        @Override
        public int getIconWidth() {
            return 9;
        }

        @Override
        public int getIconHeight() {
            return 11;
        }
    }

    private void only(LogCategory c) {
        hidden.clear();
        for (LogCategory o : LogCategory.values()) {
            if (o != c) {
                hidden.add(o);
            }
        }
        syncChips();
        rebuild();
    }

    private void syncChips() {
        if (sections == null) {
            return;
        }
        int n = hidden.size();
        int total = LogCategory.values().length;
        sections.setText(n == 0 ? orbit.app.I18n.t("Sections: all ▾") : orbit.app.I18n.t("Sections: ") + (total - n) + orbit.app.I18n.t(" of ") + total + " ▾");
        sections.setForeground(n == 0 ? Theme.TEXT : warnFg());
    }

    private JPopupMenu moreMenu() {
        JPopupMenu m = new JPopupMenu();
        JMenuItem copy = new JMenuItem(orbit.app.I18n.t("Copy what is shown"));
        copy.addActionListener(e -> copy(model.rows));
        m.add(copy);
        JMenuItem folder = new JMenuItem(orbit.app.I18n.t("Open logs folder"));
        folder.addActionListener(e -> open(java.nio.file.Path.of("logs")));
        m.add(folder);
        String a = fixedAccount != null ? fixedAccount : account;
        if (a != null) {
            JMenuItem journal = new JMenuItem(orbit.app.I18n.t("Open log «") + a + orbit.app.I18n.t("» (file)"));
            journal.addActionListener(e -> open(java.nio.file.Path.of("logs", "journal-" + a + ".log")));
            m.add(journal);
            JMenuItem full = new JMenuItem(orbit.app.I18n.t("Open full log «") + a + orbit.app.I18n.t("» (file)"));
            full.addActionListener(e -> open(java.nio.file.Path.of("logs", "orbit-" + a + ".log")));
            m.add(full);
        }
        m.addSeparator();
        JCheckBoxMenuItem showLogger = new JCheckBoxMenuItem(orbit.app.I18n.t("Show who wrote it (class)"), PREFS.getBoolean("logger", false));
        showLogger.addActionListener(e -> {
            PREFS.putBoolean("logger", showLogger.isSelected());
            list.repaint();
        });
        m.add(showLogger);
        return m;
    }

    private void popup(MouseEvent e) {
        if (!e.isPopupTrigger()) {
            return;
        }
        int i = list.locationToIndex(e.getPoint());
        if (i < 0) {
            return;
        }
        if (!list.isSelectedIndex(i)) {
            list.setSelectedIndex(i);
        }
        LogEntry row = model.rows.get(i);
        JPopupMenu m = new JPopupMenu();
        JMenuItem copy = new JMenuItem(orbit.app.I18n.t("Copy"));
        copy.addActionListener(ev -> copySelected());
        m.add(copy);
        m.addSeparator();
        JMenuItem only = new JMenuItem(orbit.app.I18n.t("Only «") + row.category().label() + "»");
        only.addActionListener(ev -> only(row.category()));
        m.add(only);
        JMenuItem hide = new JMenuItem(orbit.app.I18n.t("Hide «") + row.category().label() + "»");
        hide.addActionListener(ev -> {
            hidden.add(row.category());
            syncChips();
            rebuild();
        });
        m.add(hide);
        if (fixedAccount == null && row.account() != null) {
            JMenuItem mine = new JMenuItem(orbit.app.I18n.t("Only account «") + row.account() + "»");
            mine.addActionListener(ev -> accounts.setSelectedIndex(knownAccounts.indexOf(row.account()) + 1));
            m.add(mine);
        }
        m.show(list, e.getX(), e.getY());
    }

    // ---- rows ----

    private boolean inScope(LogEntry e) {
        if (fixedAccount != null) {
            return fixedAccount.equals(e.account()) || !strict && e.account() == null;
        }
        return account == null || account.equals(e.account());
    }

    /** Everything but the subjects (the list shows their counts under the other filters). */
    private boolean passesButCategory(LogEntry e, long now) {
        if (!inScope(e)) {
            return false;
        }
        // Journal is the plain-words rows, All and Problems the full log's
        if (mode == Mode.JOURNAL ? !e.journal() : e.journal() || mode == Mode.PROBLEMS && !e.problem()) {
            return false;
        }
        if (periodMs > 0 && now - e.last() > periodMs) {
            return false;
        }
        if (!query.isEmpty()) {
            String hay = (e.text() + " " + orbit.world.I18n.phrase(e.text()) + " " + e.firstText() + " " + e.category().label() + " "
                    + (e.account() == null ? "" : e.account())).toLowerCase(Locale.ROOT);
            for (String w : query.split("\\s+")) {
                if (!hay.contains(w)) {
                    return false;
                }
            }
        }
        return true;
    }

    private void rebuild() {
        long now = System.currentTimeMillis();
        List<LogEntry> rows = new ArrayList<>();
        counts.clear();
        long maxSeq = seenSeq;
        for (LogEntry e : store.rows()) {
            maxSeq = Math.max(maxSeq, e.seq());
            if (!passesButCategory(e, now)) {
                continue;
            }
            counts.merge(e.category(), 1, Integer::sum);
            if (!hidden.contains(e.category())) {
                rows.add(e);
            }
        }
        seenSeq = maxSeq;
        LogEntry keep = list.getSelectedValue();
        model.set(rows);
        if (keep != null) {
            int i = model.indexOf(keep);
            if (i >= 0) {
                list.setSelectedIndex(i);
            }
        }
        syncChips();
        updateStatus();
        if (follow.isSelected()) {
            toEnd();
        }
    }

    private void drain() {
        if (incoming.isEmpty()) {
            return;
        }
        long now = System.currentTimeMillis();
        boolean added = false;
        int newRows = 0;
        boolean countsChanged = false;
        java.util.Set<LogEntry> batch = Collections.newSetFromMap(new java.util.IdentityHashMap<>());
        for (LogEntry e; (e = incoming.poll()) != null; ) {
            batch.add(e);
        }
        List<LogEntry> ordered = new ArrayList<>(batch);
        ordered.sort(java.util.Comparator.comparingLong(LogEntry::seq));
        for (LogEntry e : ordered) {
            boolean isNew = e.seq() > seenSeq;
            if (isNew) {
                seenSeq = e.seq();
            }
            if (!passesButCategory(e, now)) {
                continue;
            }
            if (isNew) {
                counts.merge(e.category(), 1, Integer::sum);
                countsChanged = true;
                if (!hidden.contains(e.category())) {
                    model.add(e);
                    added = true;
                    newRows++;
                }
            } else {
                int i = model.indexOf(e);
                if (i >= 0) {
                    model.changed(i);
                } else if (!hidden.contains(e.category())) {
                    // folded into a row older than the view's cut (the period) — show it again at its place
                    model.insert(e);
                    added = true;
                }
            }
        }
        if (model.rows.size() > MAX_ROWS) {
            model.trim(model.rows.size() - MAX_ROWS);
        }
        if (countsChanged) {
            syncChips();
        }
        updateStatus();
        if (fixedAccount == null && store.accounts().size() != knownAccounts.size()) {
            refreshAccounts();
        }
        if (added && follow.isSelected()) {
            toEnd();
        } else if (added) {
            unseen += newRows;
            if (unseen > 0) {
                fresh.setText(orbit.app.I18n.t("↓ New: ") + unseen);
                fresh.setVisible(true);
                fresh.getParent().doLayout();
            }
        }
        LogEntry picked = list.getSelectedValue();
        if (picked != null && batch.contains(picked)) {
            showDetail();
        }
    }

    private void refreshAccounts() {
        List<String> now = store.accounts();
        if (now.equals(knownAccounts)) {
            return;
        }
        String keep = account;
        knownAccounts.clear();
        knownAccounts.addAll(now);
        ActionListenerMute mute = new ActionListenerMute(accounts);
        accounts.removeAllItems();
        accounts.addItem(orbit.app.I18n.t("All accounts"));
        knownAccounts.forEach(accounts::addItem);
        accounts.setSelectedIndex(keep == null ? 0 : knownAccounts.indexOf(keep) + 1);
        mute.restore();
    }

    /** Takes a combo's listeners off while its items are replaced. */
    private static final class ActionListenerMute {
        private final JComboBox<?> box;
        private final java.awt.event.ActionListener[] listeners;

        ActionListenerMute(JComboBox<?> box) {
            this.box = box;
            this.listeners = box.getActionListeners();
            for (java.awt.event.ActionListener l : listeners) {
                box.removeActionListener(l);
            }
        }

        void restore() {
            for (java.awt.event.ActionListener l : listeners) {
                box.addActionListener(l);
            }
        }
    }

    private void updateStatus() {
        int warn = 0;
        int err = 0;
        long lines = 0;
        for (LogEntry e : model.rows) {
            lines += e.count();
            if (e.level() == LogEntry.Level.WARN) {
                warn++;
            } else if (e.level() == LogEntry.Level.ERROR) {
                err++;
            }
        }
        StringBuilder s = new StringBuilder();
        s.append(String.format("%,d", model.rows.size()).replace(',', ' ')).append(orbit.app.I18n.t(" lines"));
        if (lines > model.rows.size()) {
            s.append(" (").append(String.format("%,d", lines).replace(',', ' ')).append(orbit.app.I18n.t(" with repeats)"));
        }
        problemCount.setText(warn + err == 0 ? orbit.app.I18n.t("no problems") : orbit.app.I18n.t("problems: ") + (warn + err));
        if (prevProblem != null) {
            prevProblem.setEnabled(warn + err > 0);
            nextProblem.setEnabled(warn + err > 0);
        }
        if (warn > 0) {
            s.append(orbit.app.I18n.t("   ·   warnings ")).append(warn);
        }
        if (err > 0) {
            s.append(orbit.app.I18n.t("   ·   errors ")).append(err);
        }
        if (periodMs > 0) {
            s.append(orbit.app.I18n.t("   ·   over the last ")).append(periodText(periodMs)).append(orbit.app.I18n.t(" (from "))
                    .append(time(System.currentTimeMillis() - periodMs, false)).append(")");
        }
        if (!hidden.isEmpty()) {
            s.append(orbit.app.I18n.t("   ·   hidden sections: ")).append(hidden.size());
        }
        s.append(orbit.app.I18n.t("   ·   click a line for details below (✕ or Esc to close), ⌘C to copy"));
        status.setText(s.toString());
    }

    private void showDetail() {
        List<LogEntry> picked = list.getSelectedValuesList();
        if (picked.size() != 1) {
            detailBox.setVisible(false);
            revalidate();
            return;
        }
        LogEntry e = picked.getFirst();
        StringBuilder s = new StringBuilder(orbit.world.I18n.phrase(e.text()));
        s.append("\n");
        List<String> facts = new ArrayList<>();
        facts.add(e.category().label());
        if (e.account() != null) {
            facts.add(orbit.app.I18n.t("account «") + e.account() + "»");
        }
        if (e.count() > 1) {
            facts.add(orbit.app.I18n.t("repeats ") + e.count() + orbit.app.I18n.t(", from ") + time(e.first(), true) + orbit.app.I18n.t(" by ") + time(e.last(), true));
            if (!e.firstText().equals(e.text())) {
                facts.add(orbit.app.I18n.t("first: ") + orbit.world.I18n.phrase(e.firstText()));
            }
        } else {
            facts.add(time(e.first(), true));
        }
        facts.add(e.logger());
        s.append(String.join("  ·  ", facts));
        if (!e.details().isEmpty()) {
            s.append("\n\n").append(orbit.world.I18n.phrase(e.details()));
        }
        // a folded row: each line with its time (the loot of each kill, when it came)
        List<LogEntry.Occurrence> each = e.count() > 1 ? e.occurrences() : List.of();
        if (!each.isEmpty()) {
            s.append("\n");
            if (each.size() < e.count()) {
                s.append(orbit.app.I18n.t("\n… more ")).append(e.count() - each.size()).append(orbit.app.I18n.t(" earlier"));
            }
            for (LogEntry.Occurrence o : each) {
                s.append("\n").append(time(o.time(), true)).append("  ").append(orbit.world.I18n.phrase(o.text()));
            }
        }
        detail.setText(s.toString());
        detail.setCaretPosition(0);
        detailBox.setPreferredSize(new Dimension(100, !each.isEmpty() ? 200 : e.details().isEmpty() ? 58 : 140));
        if (!detailBox.isVisible()) {
            detailBox.setVisible(true);
        }
        revalidate();
    }

    /** The newest row as the folded log's bar shows it: its time and text; {@code ""} when there is none. */
    public String newestLine() {
        if (model.rows.isEmpty()) {
            return "";
        }
        LogEntry e = model.rows.get(model.rows.size() - 1);
        return new java.text.SimpleDateFormat("HH:mm").format(new java.util.Date(e.last())) + "  " + orbit.world.I18n.phrase(e.text());
    }

    /** How many rows shown now are problems (warnings, errors). */
    public int problemsShown() {
        int n = 0;
        for (LogEntry e : model.rows) {
            if (e.problem()) {
                n++;
            }
        }
        return n;
    }

    private void jumpToProblem(int dir) {
        int from = list.getSelectedIndex();
        int n = model.rows.size();
        if (n == 0) {
            return;
        }
        int start = from < 0 ? (dir > 0 ? -1 : n) : from;
        for (int i = start + dir; i >= 0 && i < n; i += dir) {
            if (model.rows.get(i).problem()) {
                follow.setSelected(false);
                list.setSelectedIndex(i);
                list.ensureIndexIsVisible(i);
                return;
            }
        }
        Toolkit.getDefaultToolkit().beep();
    }

    private boolean atBottom() {
        var m = scroll.getVerticalScrollBar().getModel();
        return m.getValue() + m.getExtent() >= m.getMaximum() - ROW_H;
    }

    private void toEnd() {
        int n = model.getSize();
        if (n > 0) {
            adjusting = true;
            list.ensureIndexIsVisible(n - 1);
            adjusting = false;
        }
    }

    private void copySelected() {
        List<LogEntry> picked = list.getSelectedValuesList();
        copy(picked.isEmpty() ? model.rows : picked);
    }

    private static void copy(List<LogEntry> rows) {
        StringBuilder s = new StringBuilder();
        for (LogEntry e : rows) {
            s.append(time(e.first(), true));
            if (e.count() > 1) {
                s.append("–").append(time(e.last(), true)).append(" ×").append(e.count());
            }
            s.append(' ').append(e.level() == LogEntry.Level.INFO ? "" : e.level() + " ");
            if (e.account() != null) {
                s.append('[').append(e.account()).append("] ");
            }
            s.append(e.text()).append('\n');
            if (!e.details().isEmpty()) {
                s.append(e.details()).append('\n');
            }
        }
        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(s.toString()), null);
    }

    private static void open(java.nio.file.Path p) {
        try {
            java.awt.Desktop.getDesktop().open(p.toAbsolutePath().toFile());
        } catch (Exception e) {
            Toolkit.getDefaultToolkit().beep();
        }
    }

    // ---- painting ----

    static String time(long millis, boolean seconds) {
        LocalDateTime t = LocalDateTime.ofInstant(Instant.ofEpochMilli(millis), ZoneId.systemDefault());
        String hm = seconds ? String.format("%02d:%02d:%02d", t.getHour(), t.getMinute(), t.getSecond())
                : String.format("%02d:%02d", t.getHour(), t.getMinute());
        LocalDate today = LocalDate.now();
        if (t.toLocalDate().equals(today)) {
            return hm;
        }
        return String.format("%02d.%02d ", t.getDayOfMonth(), t.getMonthValue()) + hm;
    }

    private Color accountColor(String a) {
        int i = knownAccounts.indexOf(a);
        if (i < 0) {
            i = Math.abs(a.hashCode());
        }
        return ink(ACCOUNT_COLORS[i % ACCOUNT_COLORS.length]);
    }

    private static Font font(float size) {
        Font base = UIManager.getFont("defaultFont");
        if (base == null) {
            base = new Font(Font.SANS_SERIF, Font.PLAIN, 12);
        }
        return base.deriveFont(size);
    }

    /** One row, drawn by hand: time, account, subject, ×N, the text, the span of the repeats. */
    private final class RowRenderer extends JComponent implements ListCellRenderer<LogEntry> {

        private final Font text = font(12.5f);
        private final Font bold = text.deriveFont(Font.BOLD);
        private final Font small = font(11f);
        private final Font mono = new Font(Font.MONOSPACED, Font.PLAIN, 11);
        private LogEntry row;
        private boolean selected;
        private int index;

        @Override
        public Component getListCellRendererComponent(JList<? extends LogEntry> l, LogEntry value, int i,
                                                      boolean isSelected, boolean focus) {
            row = value;
            selected = isSelected;
            index = i;
            return this;
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0;
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            LogEntry e = row;
            Color bg = selected ? Theme.SELECTION
                    : e.level() == LogEntry.Level.ERROR ? errorBg()
                    : e.level() == LogEntry.Level.WARN ? warnBg()
                    : e.category() == LogCategory.SUMMARY ? summaryBg()
                    : index % 2 == 1 ? rowAlt() : Theme.light() ? Theme.FIELD : Theme.BACKGROUND;
            g.setColor(bg);
            g.fillRect(0, 0, w, h);
            // the subject's colour as a strip on the left
            g.setColor(e.problem() ? (e.level() == LogEntry.Level.ERROR ? errorFg() : warnFg()) : ink(e.category().color()));
            g.fillRect(0, 2, 3, h - 4);
            int base = h / 2 + 4;
            int x = 10;

            g.setFont(mono);
            g.setColor(Theme.DIM);
            String t = time(e.first(), true);
            g.drawString(t, x, base);
            x += Math.max(62, g.getFontMetrics().stringWidth(t) + 8);

            if (fixedAccount == null && e.account() != null) {
                x = pill(g, e.account(), x, accountColor(e.account()), h, false) + 6;
            }
            g.setFont(small);
            g.setColor(ink(e.category().color()));
            String cat = e.category().label();
            g.drawString(cat, x, base);
            x += Math.max(96, g.getFontMetrics().stringWidth(cat) + 12);

            if (e.count() > 1) {
                x = pill(g, "×" + e.count(), x, ink(new Color(0x94a3b8)), h, true) + 6;
            }
            if (e.problem()) {
                g.setFont(bold);
                g.setColor(e.level() == LogEntry.Level.ERROR ? errorFg() : warnFg());
                String mark = e.level() == LogEntry.Level.ERROR ? "✖" : "▲";
                g.drawString(mark, x, base);
                x += g.getFontMetrics().stringWidth(mark) + 6;
            }

            String right = "";
            if (e.count() > 1) {
                right = orbit.app.I18n.t("until ") + time(e.last(), false);
            }
            if (PREFS.getBoolean("logger", false)) {
                right = (right.isEmpty() ? "" : right + "  ·  ") + e.logger();
            }
            int rightW = 0;
            if (!right.isEmpty()) {
                g.setFont(small);
                rightW = g.getFontMetrics().stringWidth(right) + 12;
                g.setColor(Theme.DIM);
                g.drawString(right, w - rightW, base);
            }

            Font f = e.important() && mode != Mode.JOURNAL || e.category() == LogCategory.SUMMARY ? bold : text;
            g.setFont(f);
            g.setColor(e.level() == LogEntry.Level.ERROR ? errorFg()
                    : e.level() == LogEntry.Level.WARN ? (Theme.light() ? warnFg() : new Color(0xfde68a))
                    : e.important() || e.category() == LogCategory.SUMMARY ? Theme.TEXT : routine());
            String words = orbit.world.I18n.phrase(e.liveSince() > 0
                    ? countdown(e.text(), (System.currentTimeMillis() - e.liveSince()) / 1000) : e.text());
            g.drawString(clip(g.getFontMetrics(), words, w - x - rightW - 6), x, base);
        }

        private int pill(Graphics2D g, String s, int x, Color c, int h, boolean dim) {
            g.setFont(small);
            FontMetrics fm = g.getFontMetrics();
            int pw = fm.stringWidth(s) + 12;
            int ph = 16;
            int y = (h - ph) / 2;
            g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), dim ? 40 : 50));
            g.fillRoundRect(x, y, pw, ph, ph, ph);
            g.setColor(c);
            g.drawString(s, x + 6, y + ph - 4);
            return x + pw;
        }
    }

    static String clip(FontMetrics fm, String s, int width) {
        if (width <= 0) {
            return "";
        }
        if (fm.stringWidth(s) <= width) {
            return s;
        }
        int dots = fm.stringWidth("…");
        int lo = 0;
        int hi = s.length();
        while (lo < hi) {
            int mid = (lo + hi + 1) / 2;
            if (fm.stringWidth(s.substring(0, mid)) + dots <= width) {
                lo = mid;
            } else {
                hi = mid - 1;
            }
        }
        return s.substring(0, lo) + "…";
    }

    /** The rows shown, oldest first; found by their {@link LogEntry#seq()}. */
    private static final class Rows extends AbstractListModel<LogEntry> {

        final List<LogEntry> rows = new ArrayList<>();

        @Override
        public int getSize() {
            return rows.size();
        }

        @Override
        public LogEntry getElementAt(int i) {
            return rows.get(i);
        }

        void set(List<LogEntry> all) {
            int before = rows.size();
            rows.clear();
            if (before > 0) {
                fireIntervalRemoved(this, 0, before - 1);
            }
            rows.addAll(all);
            if (!rows.isEmpty()) {
                fireIntervalAdded(this, 0, rows.size() - 1);
            }
        }

        void add(LogEntry e) {
            if (!rows.isEmpty() && rows.getLast().seq() > e.seq()) {
                insert(e);
                return;
            }
            rows.add(e);
            fireIntervalAdded(this, rows.size() - 1, rows.size() - 1);
        }

        void insert(LogEntry e) {
            int i = Collections.binarySearch(rows, e, java.util.Comparator.comparingLong(LogEntry::seq));
            if (i >= 0) {
                return;
            }
            int at = -i - 1;
            rows.add(at, e);
            fireIntervalAdded(this, at, at);
        }

        int indexOf(LogEntry e) {
            int i = Collections.binarySearch(rows, e, java.util.Comparator.comparingLong(LogEntry::seq));
            return i >= 0 ? i : -1;
        }

        void changed(int i) {
            fireContentsChanged(this, i, i);
        }

        void trim(int n) {
            rows.subList(0, n).clear();
            fireIntervalRemoved(this, 0, n - 1);
        }
    }

    private static JComponent separator() {
        JComponent s = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(Theme.BORDER);
                g.fillRect(getWidth() / 2, 3, 1, getHeight() - 6);
            }
        };
        s.setPreferredSize(new Dimension(9, 22));
        return s;
    }

    private static JButton small(String text, String tip) {
        JButton b = new JButton(text);
        b.putClientProperty("JButton.buttonType", "toolBarButton");
        b.setToolTipText(tip);
        b.setFocusable(false);
        return b;
    }

    /**
     * A period in words: minutes, hours and days with Russian units (also "2h 10m"-like forms, "1.5" hours), a bare
     * number = minutes; the all-time words or empty = 0 (no limit); {@code null} when not understood.
     */
    static Long parsePeriod(String text) {
        String t = text == null ? "" : text.strip().toLowerCase(Locale.ROOT);
        if (t.isEmpty() || t.startsWith("за всё") || t.startsWith("за все") || t.startsWith("за весь") || t.equals("всё")
                || t.equals("all") || t.startsWith("all time") || t.equals(orbit.app.I18n.t("All time").toLowerCase(Locale.ROOT))) {
            return 0L;
        }
        java.util.regex.Matcher m = PERIOD_PART.matcher(t);
        double total = 0;
        int end = 0;
        boolean any = false;
        while (m.find()) {
            if (!t.substring(end, m.start()).isBlank()) {
                return null;
            }
            double v = Double.parseDouble(m.group(1).replace(',', '.'));
            String unit = m.group(2) == null ? "m" : m.group(2); // a bare number: minutes
            double mul = switch (unit) {
                case "сут", "дн", "доб", "д", "d" -> 86_400_000;
                case "год", "час", "ч", "h" -> 3_600_000; // the first word is the Ukrainian for hours (the periods translated)
                case "сек", "с", "s" -> 1_000;
                default -> 60_000;
            };
            total += v * mul;
            end = m.end();
            any = true;
        }
        if (!any || !t.substring(end).isBlank() || total <= 0) {
            return null;
        }
        return (long) total;
    }

    /** Hours and minutes in Russian words for the status line. */
    static String periodText(long ms) {
        long min = Math.round(ms / 60_000.0);
        long d = min / 1440;
        long h = min % 1440 / 60;
        long m = min % 60;
        List<String> parts = new ArrayList<>();
        if (d > 0) {
            parts.add(d + orbit.app.I18n.t(" d"));
        }
        if (h > 0) {
            parts.add(h + orbit.app.I18n.t(" h"));
        }
        if (m > 0 || parts.isEmpty()) {
            parts.add(m + orbit.app.I18n.t(" min"));
        }
        return String.join(" ", parts);
    }

    /** ⌘ on a Mac, Ctrl elsewhere (and with no screen, as in tests). */
    private static int menuKey() {
        try {
            return Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx();
        } catch (java.awt.HeadlessException e) {
            return InputEvent.META_DOWN_MASK;
        }
    }

    private static javax.swing.Action action(Runnable r) {
        return new javax.swing.AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                r.run();
            }
        };
    }

    /** For tests: the rows shown. */
    List<LogEntry> shown() {
        return List.copyOf(model.rows);
    }

    /** For tests: the counts by subject under the other filters. */
    Map<LogCategory, Integer> counts() {
        return new LinkedHashMap<>(counts);
    }

    void setMode(Mode m) {
        mode = m;
        modeButtons.get(m).setSelected(true);
        rebuild();
    }

    void setQuery(String q) {
        query = q.toLowerCase(Locale.ROOT);
        rebuild();
    }

    void drainNow() {
        drain();
    }

    /**
     * A row counting a logout down: the logout row with its 20 s wait, some seconds in, becomes the same row
     * with the seconds left.
     */
    static String countdown(String text, long gone) {
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("^(.*) \\((\\d+) s\\)$").matcher(text);
        if (!m.matches()) {
            return text + " … " + Math.max(0, gone) + orbit.app.I18n.t(" s");
        }
        return m.group(1) + orbit.app.I18n.t(" … in ") + Math.max(0, Long.parseLong(m.group(2)) - gone) + orbit.app.I18n.t(" s");
    }
}
