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
        PROBLEMS_FIRST, GROUPS, NAME;

        String label() {
            return switch (this) {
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
    private Order order = Order.PROBLEMS_FIRST;
    private boolean problemsOnly;
    /** The iBot window: size S in one column, whatever size was chosen. */
    private boolean compact;
    private List<AccountRow> rows = List.of();

    TilesPage(DeckView.Host host, String group) {
        this(host, group, null);
    }

    /** One account's card alone, size L, no bar and no totals (the account's tab when the window is narrow). */
    static TilesPage single(DeckView.Host host, String account) {
        return new TilesPage(host, null, account);
    }

    private TilesPage(DeckView.Host host, String group, String only) {
        this.host = host;
        this.group = group;
        this.only = only;
        if (only != null) {
            size = Size.L;
        }
        root.setBackground(DeckPalette.p().bg());
        if (only == null) {
            root.add(bar(), BorderLayout.NORTH);
        }
        // the scrolled page takes the window's width (only the height scrolls): a narrower window gives fewer columns
        // instead of tiles cut off at the right edge (seen live 2026-12-05 shrinking the window)
        JPanel body = new WidthTracking(new BorderLayout(0, 10));
        body.setBackground(DeckPalette.p().bg());
        body.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        // no totals bar over the tiles (user's wish 2026-12-05: the «Accounts» page's bottom line has them)
        body.add(grid, BorderLayout.CENTER);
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
            root.add(scroll, BorderLayout.CENTER);
        }
        // the maps redrawn ten times a second while the page is on screen, as Radar's overview does
        JComponent drawn = only != null ? single : grid;
        repaint = new Timer(100, e -> {
            if (onScreen(drawn)) {
                drawn.repaint();
            }
        });
        repaint.start();
    }

    JComponent component() {
        return root;
    }

    /** Stops its redrawing: the look is left. */
    /** The narrow iBot window: one column, in the size chosen; off — as many columns as fit. */
    void compact(boolean on) {
        if (on != compact) {
            compact = on;
            rebuild();
        }
    }

    void dispose() {
        repaint.stop();
        tiles.values().forEach(t -> t.ship.dispose());
        tiles.clear();
        grid.removeAll();
    }

    private JComponent bar() {
        JPanel bar = new JPanel(new orbit.app.gui.WrapLayout(FlowLayout.LEFT, 8, 6));
        bar.setBackground(DeckPalette.p().surface());
        bar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, DeckPalette.p().border()));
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
            // pictures with the words as the tooltip, as the old iBot (user's wish 2026-12-05)
            JToggleButton b = DeckStyle.toggle("");
            b.setIcon(DeckIcons.icon(switch (o) {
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
        JToggleButton only = DeckStyle.toggle("");
        only.setIcon(DeckIcons.icon(DeckIcons.Kind.FILTER, 14));
        only.setToolTipText(orbit.app.I18n.t("Problems only"));
        only.addActionListener(e -> {
            problemsOnly = only.isSelected();
            rebuild();
        });
        bar.add(only);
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
    }

    private void rebuild() {
        List<AccountRow> shown = new ArrayList<>();
        for (AccountRow r : rows) {
            if (!problemsOnly || r.problem() != null) {
                shown.add(r);
            }
        }
        shown.sort(switch (order) {
            case PROBLEMS_FIRST -> java.util.Comparator.comparing((AccountRow r) -> r.problem() == null ? 1 : 0)
                    .thenComparing(r -> r.running() ? 0 : 1);
            case GROUPS -> java.util.Comparator.comparing((AccountRow r) -> r.group().isEmpty() ? 1 : 0)
                    .thenComparing(AccountRow::group, String.CASE_INSENSITIVE_ORDER);
            case NAME -> java.util.Comparator.comparing(AccountRow::name, String.CASE_INSENSITIVE_ORDER);
        });
        tiles.keySet().retainAll(rows.stream().map(AccountRow::name).toList());
        List<Component> want = new ArrayList<>();
        for (AccountRow r : shown) {
            Tile t = tiles.computeIfAbsent(r.name(), n -> {
                Tile made = new Tile(n);
                DeckStyle.apply(made);
                return made;
            });
            t.show(r, size); // the size chosen, in the iBot window too (user's wish 2026-12-05)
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
                // the card alone: the map on top at its own shape, the card under it takes the rest
                add(new Shaped(mapArea), BorderLayout.NORTH);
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
            line.add(buttons, BorderLayout.EAST);
            line.setAlignmentX(0);
            head.add(line);
            head.add(javax.swing.Box.createVerticalStrut(5));
            config.addActionListener(e -> {
                if (row != null) {
                    DeckStyle.show(AccountsPage.configMenu(host, row), config, 0, config.getHeight());
                }
            });
            JPanel configLine = new JPanel(new BorderLayout());
            configLine.setOpaque(false);
            configLine.add(config, BorderLayout.CENTER);
            configLine.setAlignmentX(0);
            configLine.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
            head.add(configLine);
            card.add(head, BorderLayout.NORTH);
            doing.setBorder(BorderFactory.createEmptyBorder(0, 8, 6, 8));
            doing.setFont(doing.getFont().deriveFont(12f));
            JPanel middle = new JPanel(new BorderLayout());
            middle.setOpaque(false);
            middle.add(doing, BorderLayout.NORTH);
            ship = new ShipCard(host, name);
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
            add(card, only != null ? BorderLayout.CENTER : BorderLayout.SOUTH);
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
            Color edge = r.problem() != null ? DeckPalette.p().bad() : r.color().equals(new Color(0xf59e0b)) ? DeckPalette.p().warn() : DeckPalette.p().cardEdge();
            setBorder(BorderFactory.createLineBorder(edge, r.problem() != null ? 2 : 1));
            title.setText("<html><b>" + esc(r.name()) + "</b>&nbsp;&nbsp;<font color='" + DeckPalette.hex(DeckPalette.p().dim()) + "'>"
                    + esc(r.server().toUpperCase(Locale.ROOT)) + "</font></html>");
            title.setForeground(DeckPalette.p().text());
            config.setText(r.config() == null ? "—" : r.config());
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
                mapArea.setVisible(s != Size.S); // S: the card alone, for many accounts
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

    /** A part as high as the game's minimap pictures are for its width (700 × 436). */
    static final class Shaped extends JPanel {
        Shaped(JComponent inner) {
            super(new BorderLayout());
            setOpaque(false);
            add(inner, BorderLayout.CENTER);
        }

        @Override
        public Dimension getPreferredSize() {
            int w = getParent() != null && getParent().getWidth() > 0 ? getParent().getWidth() : 420;
            return new Dimension(w, (int) Math.round(w * 436 / 700.0));
        }
    }

    /** In place of the map while the account is not in game: the theme's card colour, a faint grid, what it does. */
    static final class NoMap extends JComponent {
        private String text = "";
        private boolean bad;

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

    void problemsOnly(boolean on) {
        problemsOnly = on;
        rebuild();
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
