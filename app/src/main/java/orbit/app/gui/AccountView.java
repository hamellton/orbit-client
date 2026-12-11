package orbit.app.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.LayoutManager;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.event.PopupMenuEvent;
import javax.swing.event.PopupMenuListener;
import javax.swing.text.DefaultCaret;
import orbit.app.WorldFeed;

/**
 * One account: a header (name, status, session time, the config it runs with a switch, buttons), the
 * map with its cards — beside it in a wide window, under it in a narrow one — and the log below.
 */
final class AccountView extends JPanel {

    /** The account's config as saved, {@code null} when none. */
    /** The account's config for the quick switches, and whether it is the program's own (read-only, never written). */
    private record Quick(orbit.config.BotConfig config, boolean program, boolean leveling) {
    }

    private static Quick quickConfig(java.util.function.Supplier<String> name) {
        String n = name.get();
        if (n == null) {
            return null;
        }
        try {
            var store = orbit.config.ConfigStore.openDefault();
            boolean program = store.isDefault(n);
            return new Quick(store.load(n), program,
                    program && orbit.config.ConfigStore.LEVELING_FOLDER.equals(store.folderOf(n)));
        } catch (java.io.IOException | RuntimeException e) {
            return null;
        }
    }

    /**
     * Turns the enrichment ({@code enrich}) or the Skylab delivery ({@code skylab}) of the account's config on or off;
     * the Skylab back on restores the way chosen in the config tab (into this hold, or with the change of ship).
     */
    private void quickSwitch(java.util.function.Supplier<String> name, Boolean enrich, Boolean skylab) {
        String n = name.get();
        if (n == null) {
            return;
        }
        try {
            var store = orbit.config.ConfigStore.openDefault();
            orbit.config.BotConfig c = store.load(n);
            var e = c.moduleSettings("enrich");
            var s = c.moduleSettings("skylab");
            if (enrich != null) {
                e.put("enabled", enrich);
            }
            if (skylab != null) {
                String way = e.path("source").asText(e.path("visit").asBoolean(false) ? "service" : "skylab");
                e.put("source", way);
                e.put("visit", skylab && way.equals("service"));
                s.put("enabled", skylab && way.equals("skylab"));
                s.put("forEnrich", true);
                if (skylab) {
                    e.put("enabled", true); // the delivery is for the enrichment
                }
            }
            store.save(n, c.withModuleSettings("enrich", e).withModuleSettings("skylab", s));
        } catch (java.io.IOException | RuntimeException ex) {
            javax.swing.JOptionPane.showMessageDialog(this, orbit.app.I18n.t("Config not saved: ") + orbit.app.I18n.phrase(ex.getMessage()), n,
                    javax.swing.JOptionPane.WARNING_MESSAGE);
        }
    }

    private static final int REFRESH_MS = 100;
    /** From this width the cards stand in a column beside the map. */
    static final int WIDE = 980;
    /** The side column grows up to this. */
    static final int MAX_SIDE = 480;
    /**
     * The side column beside the map is at least this wide (at 270 the cards were too narrow
     * on a big window — the map took all but the minimum).
     */
    static final int MIN_SIDE = 340;
    /**
     * With the live cards apart ({@link ViewSettings.CardLayout#SPLIT}) the side takes up to two columns — only the
     * room the map leaves (the map is as big as the height allows and keeps that size).
     */
    static final int MAX_SPLIT_SIDE = 2 * 360 + SidePanel.GAP;

    private final MainWindow.Tab tab;
    private final MinimapPanel map;
    private final SidePanel side;
    private final JScrollPane sideScroll;
    private final List<Timer> timers = new java.util.ArrayList<>();
    private final List<Runnable> onDispose = new java.util.ArrayList<>();

    AccountView(MainWindow.Tab tab) {
        super(new BorderLayout());
        this.tab = tab;
        setBackground(Theme.BACKGROUND);
        Supplier<String> config = tab.config() != null ? tab.config() : () -> null;
        map = new MinimapPanel(tab.feed(), false, config);
        side = new SidePanel(tab.feed(), config);
        sideScroll = new JScrollPane(side, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        sideScroll.setBorder(BorderFactory.createEmptyBorder());
        sideScroll.getViewport().setBackground(Theme.BACKGROUND);
        sideScroll.getVerticalScrollBar().setUnitIncrement(24);

        JPanel body = new JPanel(new Responsive());
        body.setBackground(Theme.BACKGROUND);
        body.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        body.add(map);
        body.add(sideScroll);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, body, log(tab.feed(), tab.managed() != null, onDispose));
        split.setResizeWeight(0.7);
        Splits.setup(split, "account-log", orbit.app.I18n.t("log"), true);
        split.setBorder(BorderFactory.createEmptyBorder());
        split.setContinuousLayout(true);

        JComponent header = header();
        JComponent logView = split.getBottomComponent() instanceof JComponent l ? l : null;
        add(header, BorderLayout.NORTH);
        add(split, BorderLayout.CENTER);
        Runnable apply = () -> {
            ViewSettings v = ViewSettings.shared();
            header.setVisible(v.shown(ViewSettings.Section.HEADER));
            boolean log = v.shown(ViewSettings.Section.LOG);
            boolean bare = !v.shown(ViewSettings.Section.HEADER) && !log && !v.anySide();
            body.setBorder(bare ? BorderFactory.createEmptyBorder() : BorderFactory.createEmptyBorder(8, 10, 8, 10));
            // the log below the map in its split, or the map alone
            if (log && split.getParent() != this) {
                remove(body);
                split.setTopComponent(body);
                add(split, BorderLayout.CENTER);
            } else if (!log && body.getParent() != this) {
                remove(split);
                split.setTopComponent(null);
                add(body, BorderLayout.CENTER);
            }
            if (logView != null) {
                logView.setVisible(log);
            }
            revalidate();
            repaint();
        };
        apply.run();
        onDispose.add(ViewSettings.shared().onChange(() -> SwingUtilities.invokeLater(apply)));
        onDispose.add(side::dispose);
        timer(REFRESH_MS, e -> {
            if (MainWindow.onScreen(this)) {
                map.repaint(); // a hidden tab or a minimized window is not drawn
                side.repaint();
            }
        });
    }

    private void timer(int ms, java.awt.event.ActionListener action) {
        Timer t = new Timer(ms, action);
        timers.add(t);
        t.start();
    }

    /** The tab was closed: no more refreshes, no more log lines. */
    void dispose() {
        timers.forEach(Timer::stop);
        onDispose.forEach(Runnable::run);
    }

    /** Lays out the map and the cards: side by side when wide, the cards under the map otherwise. */
    private final class Responsive implements LayoutManager {
        @Override
        public void layoutContainer(Container parent) {
            java.awt.Insets in = parent.getInsets();
            int x = in.left;
            int y = in.top;
            int w = parent.getWidth() - in.left - in.right;
            int h = parent.getHeight() - in.top - in.bottom;
            int gap = SidePanel.GAP;
            if (!ViewSettings.shared().anySide()) {
                // every block is on the map or hidden: the map takes the whole width
                sideScroll.setBounds(0, 0, 0, 0);
                map.setBounds(x, y, w, h);
                return;
            }
            // the cards beside the map or under it: whichever leaves the bigger map (a low, wide window
            // keeps them beside), with the cards always readable
            int minSide = Math.min(side.contentHeight(w) + 2, Math.max(120, h / 3));
            double besideMap = Math.min(w - MIN_SIDE - gap, h * MainWindow.Grid.ASPECT);
            double underMap = Math.min(w, (h - minSide - gap) * MainWindow.Grid.ASPECT);
            boolean beside = w >= WIDE || (w - MIN_SIDE - gap >= 300 && besideMap >= underMap * 0.9);
            if (beside) {
                // the map as big as the height allows, the cards take the rest (within limits), no dead strip
                int mapW = (int) Math.min(w - MIN_SIDE - gap, h * MainWindow.Grid.ASPECT);
                int sideW = Math.min(ViewSettings.shared().cardLayout() == ViewSettings.CardLayout.SPLIT
                        ? MAX_SPLIT_SIDE : MAX_SIDE, w - mapW - gap);
                int left = x + (w - mapW - gap - sideW) / 2;
                map.setBounds(left, y, mapW, h);
                sideScroll.setBounds(left + mapW + gap, y, sideW, h);
            } else {
                // the map as wide as the window (its height follows), the cards right under it
                int mapH = (int) Math.max(150, Math.min(w / MainWindow.Grid.ASPECT, h - minSide - gap));
                map.setBounds(x, y, w, mapH);
                sideScroll.setBounds(x, y + mapH + gap, w, Math.max(0, h - mapH - gap));
            }
        }

        @Override
        public Dimension preferredLayoutSize(Container parent) {
            return new Dimension(1180, 600);
        }

        @Override
        public Dimension minimumLayoutSize(Container parent) {
            return new Dimension(200, 130);
        }

        @Override
        public void addLayoutComponent(String name, Component comp) {
        }

        @Override
        public void removeLayoutComponent(Component comp) {
        }
    }

    // the header's menus and switches, for Deck's account screen (tools()): it shows them in one menu of its own
    private javax.swing.JPopupMenu windowsMenu;
    private javax.swing.JPopupMenu moreMenu;
    private java.util.function.Supplier<List<javax.swing.JMenuItem>> clientItems;
    private javax.swing.JCheckBox enrichSwitch;
    private javax.swing.JCheckBox skylabSwitch;
    /** The running config's name for the menu's heading of the two switches ({@code null} none). */
    private java.util.function.Supplier<String> switchConfig = () -> null;
    private Runnable editConfig;

    /**
     * The header's tools as one menu, for Deck's account screen (docs/DECK.md «Account screen»): the windows, the
     * client, the rest, the enrichment and Skylab switches. Each item does what the header's own does (the header itself
     * is not shown there); made anew each time, so it shows the switches as they are.
     */
    public javax.swing.JPopupMenu tools() {
        javax.swing.JPopupMenu m = new javax.swing.JPopupMenu();
        if (editConfig != null) {
            m.add(item(orbit.app.I18n.t("Edit config…"), orbit.app.I18n.t("Open config"), editConfig));
        }
        m.add(mirrorMenu(orbit.app.I18n.t("Windows"), windowsMenu == null ? List.of() : List.of(windowsMenu.getComponents())));
        if (clientItems != null) {
            m.add(mirrorMenu(orbit.app.I18n.t("Client"), new java.util.ArrayList<>(clientItems.get())));
        }
        List<Component> more = new java.util.ArrayList<>();
        if (moreMenu != null) {
            for (Component c : moreMenu.getComponents()) {
                // «Blocks…» places the side panel's cards, which this screen does not show
                if (!(c instanceof javax.swing.JMenuItem it && orbit.app.I18n.t("Blocks…").equals(it.getText()))) {
                    more.add(c);
                }
            }
        }
        m.add(mirrorMenu(orbit.app.I18n.t("More"), more));
        m.addSeparator();
        if (enrichSwitch != null || skylabSwitch != null) {
            // what the two switches change: the config, so every account on it (docs/UI.md «Classic: enrichment and Skylab»)
            String cfg = switchConfig.get();
            javax.swing.JMenuItem head = new javax.swing.JMenuItem(cfg == null ? orbit.app.I18n.t("No config")
                    : orbit.app.I18n.t("Config «") + cfg + "»");
            head.setEnabled(false);
            head.setToolTipText(orbit.app.I18n.t("The switches below change this config: every account on it"));
            m.add(head);
        }
        String[] texts = {orbit.app.I18n.t("Enrich from the hold"), orbit.app.I18n.t("Bring ore from Skylab")};
        javax.swing.JCheckBox[] boxes = {enrichSwitch, skylabSwitch};
        for (int i = 0; i < boxes.length; i++) {
            javax.swing.JCheckBox box = boxes[i];
            if (box != null) {
                javax.swing.JCheckBoxMenuItem it = new javax.swing.JCheckBoxMenuItem(texts[i], box.isSelected());
                it.setToolTipText(box.getToolTipText());
                it.setEnabled(box.isEnabled());
                it.addActionListener(e -> box.doClick(0));
                m.add(it);
            }
        }
        return m;
    }

    /** A submenu of items doing what {@code items} do (separators kept). */
    private static javax.swing.JMenu mirrorMenu(String name, List<Component> items) {
        javax.swing.JMenu menu = new javax.swing.JMenu(name);
        for (Component c : items) {
            if (c instanceof javax.swing.JPopupMenu.Separator) {
                menu.addSeparator();
            } else if (c instanceof javax.swing.JMenuItem src) {
                javax.swing.JMenuItem it = new javax.swing.JMenuItem(src.getText());
                it.setToolTipText(src.getToolTipText());
                it.setEnabled(src.isEnabled());
                it.addActionListener(e -> src.doClick(0));
                menu.add(it);
            }
        }
        menu.setEnabled(menu.getItemCount() > 0);
        return menu;
    }

    /** Opens the account's config in the configs window (the header's «Edit…»); nothing without a config. */
    public void editConfig() {
        if (editConfig != null) {
            editConfig.run();
        }
    }

    private JComponent header() {
        JPanel bar = new JPanel(new WrapLayout(FlowLayout.LEFT, 14, 6));
        bar.setBackground(Theme.SURFACE);
        bar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER));

        JLabel title = new JLabel();
        title.setFont(title.getFont().deriveFont(Font.BOLD, 15f));
        title.setForeground(Theme.TEXT);
        JLabel status = new JLabel();
        status.setFont(status.getFont().deriveFont(Font.BOLD, 12f));
        JLabel clock = new JLabel();
        clock.setForeground(Theme.DIM);
        // groups wrap as a whole: a label never ends a row while its control starts the next
        JPanel who = group();
        who.add(title);
        who.add(chip(status));
        who.add(clock);
        JLabel proxy = new JLabel();
        proxy.setForeground(Theme.DIM);
        proxy.setToolTipText(orbit.app.I18n.t("Which IP the account uses: via proxy or direct; IP and country — from the check before login"));
        bar.add(who);
        // the proxy line apart: long («direct, no proxy · IP … (UA)»), it wraps alone on a narrow window
        JPanel proxyGroup = group();
        proxyGroup.add(proxy);
        bar.add(proxyGroup);

        if (tab.switchConfig() != null) {
            JLabel cfgLabel = new JLabel(orbit.app.I18n.t("Config"));
            cfgLabel.setForeground(Theme.DIM);
            ConfigBox configs = new ConfigBox();
            configs.setPrototypeDisplayValue("📁 Blacklight  ›  Blacklight Invoke 1-BL");
            configs.setToolTipText(orbit.app.I18n.t("Applies at once"));
            fill(configs);
            final boolean[] filling = {false};
            configs.addPopupMenuListener(new PopupMenuListener() {
                @Override
                public void popupMenuWillBecomeVisible(PopupMenuEvent e) {
                    filling[0] = true;
                    fill(configs);
                    filling[0] = false;
                }

                @Override
                public void popupMenuWillBecomeInvisible(PopupMenuEvent e) {
                }

                @Override
                public void popupMenuCanceled(PopupMenuEvent e) {
                }
            });
            configs.addActionListener(e -> {
                String now = tab.config().get();
                // «Starter»: the faction's start config, or the starter config it plays kept (docs/LEVELING.md)
                String chosen = StarterChoice.resolve(configs.getSelectedItem(), tab.feed().account(), now);
                if (!filling[0] && chosen != null && !chosen.equals(now)) {
                    tab.switchConfig().accept(chosen);
                }
            });
            timer(1_000, e -> {
                String now = tab.config().get();
                if (now != null && !configs.isPopupVisible() && !StarterChoice.same(configs.getSelectedItem(), now)) {
                    filling[0] = true;
                    fill(configs);
                    filling[0] = false;
                }
            });
            JPanel cfg = group();
            cfg.add(cfgLabel);
            cfg.add(configs);
            bar.add(cfg);
            JButton edit = new JButton(orbit.app.I18n.t("Edit…"));
            edit.setToolTipText(orbit.app.I18n.t("Open config"));
            editConfig = () -> orbit.app.gui.config.ConfigWindow.open(orbit.config.ConfigStore.openDefault(),
                    orbit.config.AccountSettings.DEFAULT_FILE, null, tab.config().get(), tab.feed().title());
            edit.addActionListener(e -> editConfig.run());
            // apart from the config box: on a narrow window it goes to the next row instead of being cut off
            JPanel editGroup = group();
            editGroup.add(edit);
            bar.add(editGroup);
        }
        // the run controls first, always in sight; the windows, the client and the rest in short menus; each group wraps
        // as a whole, so a narrow window moves a group to the next row instead of cutting it off
        JPanel actions = group();
        bar.add(actions);
        JPanel menus = group();
        bar.add(menus);
        JPanel quick = group();
        bar.add(quick);

        JButton windows = new JButton(orbit.app.I18n.t("Windows ▾"));
        windows.setToolTipText(orbit.app.I18n.t("Hangar, totals, enrichment, Skylab, packets, each in its own window"));
        javax.swing.JPopupMenu windowsMenu = new javax.swing.JPopupMenu();
        windowsMenu.add(item(orbit.app.I18n.t("Hangar"), orbit.app.I18n.t("Account's ammo, rockets, resources, ships and formations"),
                () -> HangarWindow.open(tab.feed())));
        windowsMenu.add(item(orbit.app.I18n.t("Totals"), orbit.app.I18n.t("Picked up by kind, loot, income and activity — per session, per hour and today"),
                () -> InfoWindows.totals(tab.feed())));
        windowsMenu.add(item(orbit.app.I18n.t("Enrichment"), orbit.app.I18n.t("Enrichment of lasers, rockets, engines and shields, and ore in the hold"),
                () -> InfoWindows.lab(tab.feed())));
        windowsMenu.add(item(orbit.app.I18n.t("Skylab"), orbit.app.I18n.t("Skylab storage and modules from the website"), () -> InfoWindows.skylab(tab.feed())));
        windowsMenu.add(item(orbit.app.I18n.t("Packets"), orbit.app.I18n.t("Live game packets of this account — from the server and the bot, with filter and saving"),
                () -> PacketWindow.open(tab.feed())));
        windowsMenu.addSeparator();
        windowsMenu.add(item(orbit.app.I18n.t("Refresh window data"), orbit.app.I18n.t("Enrichment (from the game) and Skylab (from the site) — now, without waiting for their 5 and")
                + orbit.app.I18n.t(" 20 minutes"), () -> {
                    Runnable r = tab.feed().refreshInfo();
                    if (r != null) {
                        r.run();
                    }
                }));
        windows.addActionListener(e -> windowsMenu.show(windows, 0, windows.getHeight()));
        this.windowsMenu = windowsMenu;
        menus.add(windows);

        String handAccount = tab.feed().account();
        // «Watch», «Play by hand», «Account website» open the client; where it is not found the menu offers to install it or to point
        // to it (docs/PLAN.md «Client for everyone»); none where it cannot run (Linux on ARM)
        if (handAccount != null && (orbit.app.HandPlay.clientAvailable() || orbit.app.ClientSetup.supported())) {
            JButton client = new JButton(orbit.app.I18n.t("Client ▾"));
            client.setToolTipText(orbit.app.I18n.t("Official client: watch the bot play, or play by hand in the same session"));
            javax.swing.JPopupMenu clientMenu = new javax.swing.JPopupMenu();
            javax.swing.JMenuItem watch = new javax.swing.JMenuItem();
            javax.swing.JMenuItem hand = new javax.swing.JMenuItem();
            javax.swing.JMenuItem site = new javax.swing.JMenuItem();
            Runnable showClient = () -> {
                boolean watching = orbit.app.HandPlay.watching(handAccount);
                boolean playing = orbit.app.HandPlay.active(handAccount);
                client.setText(watching ? orbit.app.I18n.t("Client: watching ▾") : playing ? orbit.app.I18n.t("Client: by hand ▾") : orbit.app.I18n.t("Client ▾"));
                watch.setText(watching ? orbit.app.I18n.t("Close the client") : orbit.app.I18n.t("Watch"));
                watch.setToolTipText(orbit.app.I18n.t("The client shows how the bot plays; clicking there does nothing — clicks go nowhere"));
                watch.setEnabled(!playing);
                hand.setText(playing ? orbit.app.I18n.t("Give back to bot") : orbit.app.I18n.t("Play by hand"));
                hand.setToolTipText(orbit.app.I18n.t("Hand the game to the client in the same session (no logout), bot paused; close the client — the bot")
                        + orbit.app.I18n.t(" will log in again"));
                hand.setEnabled(!watching);
                boolean siteOn = orbit.app.HandPlay.siteOpen(handAccount);
                site.setText(siteOn ? orbit.app.I18n.t("Close the site") : orbit.app.I18n.t("Account website"));
                site.setToolTipText(orbit.app.I18n.t("Account website (hangar, Skylab, shop…) in the client window with the same session and through the proxy")
                        + orbit.app.I18n.t(" account; the bot keeps working; «Log out» on the site won't work"));
            };
            java.util.function.BiConsumer<String, String> told = (what, msg) ->
                    javax.swing.SwingUtilities.invokeLater(() -> {
                        showClient.run();
                        client.setEnabled(true);
                        if (!msg.startsWith(orbit.app.I18n.t("the client is closed"))) {
                            javax.swing.JOptionPane.showMessageDialog(client, msg, what,
                                    javax.swing.JOptionPane.INFORMATION_MESSAGE);
                        }
                    });
            watch.addActionListener(e -> {
                if (orbit.app.HandPlay.watching(handAccount)) {
                    orbit.app.HandPlay.stopWatch(handAccount);
                    return;
                }
                client.setEnabled(false);
                Thread.ofVirtual().start(() -> orbit.app.HandPlay.watch(handAccount, msg -> told.accept(orbit.app.I18n.t("Watch"), msg)));
            });
            hand.addActionListener(e -> {
                if (orbit.app.HandPlay.active(handAccount)) {
                    orbit.app.HandPlay.stop(handAccount);
                    return;
                }
                client.setEnabled(false);
                Thread.ofVirtual().start(() -> orbit.app.HandPlay.start(handAccount, msg -> {
                    if (orbit.app.HandPlay.active(handAccount)) {
                        javax.swing.SwingUtilities.invokeLater(() -> PacketWindow.open(tab.feed()));
                    }
                    told.accept(orbit.app.I18n.t("Play by hand"), msg);
                }));
            });
            site.addActionListener(e -> {
                if (orbit.app.HandPlay.siteOpen(handAccount)) {
                    orbit.app.HandPlay.closeSite(handAccount);
                    return;
                }
                client.setEnabled(false);
                Thread.ofVirtual().start(() -> orbit.app.HandPlay.site(handAccount, msg -> told.accept(orbit.app.I18n.t("Website"), msg)));
            });
            javax.swing.JMenuItem install = new javax.swing.JMenuItem(orbit.app.I18n.t("Install client…"));
            install.setToolTipText(orbit.app.I18n.t("Download DarkOrbit Client ") + orbit.app.ClientSetup.VERSION + orbit.app.I18n.t(" (GitHub) for this")
                    + orbit.app.I18n.t(" system, check the release checksum and install it for this user"));
            install.addActionListener(e -> {
                int ok = javax.swing.JOptionPane.showConfirmDialog(client, orbit.app.I18n.t("Download DarkOrbit Client ")
                        + orbit.app.ClientSetup.VERSION + orbit.app.I18n.t(" (~125 MB) from GitHub (a community build, not Bigpoint)")
                        + orbit.app.I18n.t(" and install it for this user?\nNeeded for «Watch», «Play by hand» and «Account site»."),
                        orbit.app.I18n.t("Install client"), javax.swing.JOptionPane.OK_CANCEL_OPTION);
                if (ok != javax.swing.JOptionPane.OK_OPTION) {
                    return;
                }
                client.setEnabled(false);
                Thread.ofVirtual().start(() -> {
                    String[] last = {""};
                    java.nio.file.Path done = orbit.app.ClientSetup.install(msg -> {
                        last[0] = msg;
                        javax.swing.SwingUtilities.invokeLater(() -> client.setText(orbit.app.I18n.t("Client: ") + msg));
                    });
                    told.accept(orbit.app.I18n.t("Install client"), done != null ? orbit.app.I18n.t("Client installed: ") + done : last[0]);
                });
            });
            javax.swing.JMenuItem choose = new javax.swing.JMenuItem(orbit.app.I18n.t("Locate client…"));
            choose.setToolTipText(orbit.app.I18n.t("The client is already installed elsewhere: choose its program (DarkOrbit Client.app, .exe or")
                    + " .AppImage)");
            choose.addActionListener(e -> {
                javax.swing.JFileChooser fc = new javax.swing.JFileChooser();
                fc.setFileSelectionMode(javax.swing.JFileChooser.FILES_AND_DIRECTORIES);
                fc.setDialogTitle(orbit.app.I18n.t("DarkOrbit Client program"));
                if (fc.showOpenDialog(client) != javax.swing.JFileChooser.APPROVE_OPTION) {
                    return;
                }
                try {
                    java.nio.file.Path program = orbit.app.ClientSetup.choose(fc.getSelectedFile().toPath());
                    told.accept(orbit.app.I18n.t("Locate client"), program != null ? orbit.app.I18n.t("Client: ") + program
                            : orbit.app.I18n.t("No client program there — choose DarkOrbit Client.app, .exe or .AppImage"));
                } catch (java.io.IOException ex) {
                    told.accept(orbit.app.I18n.t("Locate client"), orbit.app.I18n.t("Could not save the choice: ") + orbit.app.I18n.phrase(ex.getMessage()));
                }
            });
            clientItems = () -> {
                showClient.run();
                return orbit.app.HandPlay.clientAvailable() ? List.of(watch, hand, site, choose) : List.of(install, choose);
            };
            client.addActionListener(e -> {
                showClient.run();
                clientMenu.removeAll();
                if (orbit.app.HandPlay.clientAvailable()) {
                    clientMenu.add(watch);
                    clientMenu.add(hand);
                    clientMenu.addSeparator();
                    clientMenu.add(site);
                    clientMenu.addSeparator();
                } else {
                    clientMenu.add(install);
                }
                clientMenu.add(choose);
                clientMenu.show(client, 0, client.getHeight());
            });
            showClient.run();
            timer(1_000, e -> showClient.run());
            menus.add(client);
        }

        JButton more = new JButton(orbit.app.I18n.t("More ▾"));
        javax.swing.JPopupMenu moreMenu = new javax.swing.JPopupMenu();
        moreMenu.add(item(orbit.app.I18n.t("Blocks…"), orbit.app.I18n.t("Where to show blocks"), () -> BlockMenu.all().show(more, 0, more.getHeight())));
        moreMenu.add(item(orbit.app.I18n.t("Configs…"), orbit.app.I18n.t("All configs"), () -> orbit.app.gui.config.ConfigWindow.open(
                orbit.config.ConfigStore.openDefault(), orbit.config.AccountSettings.DEFAULT_FILE, null)));
        String groupAccount = tab.feed().account();
        if (groupAccount != null) {
            moreMenu.add(item(orbit.app.I18n.t("Group…"), orbit.app.I18n.t("Account group (English name, e.g. Starters) and a separate tab: tabs")
                    + orbit.app.I18n.t(" windows are built by groups"), () -> chooseGroup(more, groupAccount)));
        }
        if (groupAccount != null) {
            moreMenu.add(item(orbit.app.I18n.t("In-game name…"), orbit.app.I18n.t("Change the pilot name in the game (on the website, in the pilot profile; free, the login name")
                    + orbit.app.I18n.t(" doesn't change)"), () -> renamePilot(more)));
        }
        moreMenu.addSeparator();
        moreMenu.add(item(orbit.app.I18n.t("Reset statistics…"), orbit.app.I18n.t("Reset «per session»: loot, cubes, NPC, deaths and time — from this")
                + orbit.app.I18n.t(" moment. The bot keeps working; the hourly summary and today's total don't change"), () -> {
                    if (javax.swing.JOptionPane.showConfirmDialog(more, orbit.app.I18n.t("Reset session stats of account «")
                            + tab.feed().account() + "»?", orbit.app.I18n.t("Reset statistics"), javax.swing.JOptionPane.OK_CANCEL_OPTION)
                            == javax.swing.JOptionPane.OK_OPTION) {
                        tab.feed().resetStatistics();
                        try (var mdc = org.slf4j.MDC.putCloseable("account", tab.feed().account())) {
                            org.slf4j.LoggerFactory.getLogger(AccountView.class).info("Session statistics reset");
                        }
                    }
                }));
        more.addActionListener(e -> moreMenu.show(more, 0, more.getHeight()));
        this.moreMenu = moreMenu;
        menus.add(more);

        // quick switches of the running config (simple ways to turn things on and off):
        // they write the config file, the running bot reads it within a second
        javax.swing.JCheckBox enrichOn = new javax.swing.JCheckBox(orbit.app.I18n.t("Enrichment"));
        enrichOn.setToolTipText(orbit.app.I18n.t("Enrich from the hold per config settings («Enrichment» tab)"));
        javax.swing.JCheckBox skylabOn = new javax.swing.JCheckBox(orbit.app.I18n.t("Skylab"));
        skylabOn.setToolTipText(orbit.app.I18n.t("Bring ore from Skylab when enrichment runs short of it (as chosen in the config:")
                + orbit.app.I18n.t(" into the current ship's cargo or with a ship change)"));
        java.util.function.Supplier<String> cfgName = tab.config() != null ? tab.config() : () -> null;
        boolean[] quickFilling = {false};
        String enrichTip = enrichOn.getToolTipText();
        String skylabTip = skylabOn.getToolTipText();
        Runnable showQuick = () -> {
            Quick q = quickConfig(cfgName);
            orbit.config.BotConfig cfg = q == null ? null : q.config();
            quickFilling[0] = true;
            // a program config (the leveling ones, «Default»): its own settings, the leveling mode's choice; not written
            boolean writable = q != null && !q.program();
            enrichOn.setEnabled(writable);
            skylabOn.setEnabled(writable);
            String locked = q == null || !q.program() ? null
                    : q.leveling() ? orbit.app.I18n.t("Chosen by the leveling mode itself; not changed here")
                    : orbit.app.I18n.t("The program's own config is not changed here: copy it to change this");
            enrichOn.setToolTipText(locked != null ? locked : enrichTip);
            skylabOn.setToolTipText(locked != null ? locked : skylabTip);
            if (cfg != null) {
                var e = cfg.moduleSettings("enrich");
                enrichOn.setSelected(e.path("enabled").asBoolean(false));
                skylabOn.setSelected(e.path("visit").asBoolean(false) || cfg.moduleSettings("skylab").path("enabled").asBoolean(false));
            }
            quickFilling[0] = false;
        };
        enrichOn.addActionListener(e -> {
            if (!quickFilling[0]) {
                quickSwitch(cfgName, enrichOn.isSelected(), null);
                showQuick.run();
            }
        });
        skylabOn.addActionListener(e -> {
            if (!quickFilling[0]) {
                quickSwitch(cfgName, null, skylabOn.isSelected());
                showQuick.run();
            }
        });
        showQuick.run();
        timer(2_000, e -> showQuick.run());
        quick.add(enrichOn);
        quick.add(skylabOn);
        enrichSwitch = enrichOn;
        switchConfig = cfgName;
        skylabSwitch = skylabOn;

        JButton pause = new JButton(orbit.app.I18n.t("Pause"));
        Runnable showPause = () -> {
            orbit.bot.run.BotRunner r = tab.feed().runner();
            boolean on = r != null && r.paused();
            pause.setEnabled(r != null && r.takesOrders());
            pause.setText(on ? orbit.app.I18n.t("Continue") : orbit.app.I18n.t("Pause"));
            pause.setToolTipText(r == null || !r.takesOrders() ? orbit.app.I18n.t("Bot not in game")
                    : on ? orbit.app.I18n.t("The bot is back on its config") : orbit.app.I18n.t("The bot is waiting; the ship moves only on map clicks"));
        };
        pause.addActionListener(e -> {
            orbit.bot.run.BotRunner r = tab.feed().runner();
            if (r != null) {
                r.setPaused(!r.paused());
            }
            showPause.run();
        });
        showPause.run();
        timer(500, e -> showPause.run());
        actions.add(pause);
        if (tab.managed() != null) {
            ManagedAccount a = tab.managed();
            JButton toggle = new JButton();
            toggle.addActionListener(e -> {
                if (a.phase() == ManagedAccount.Phase.STOPPED) {
                    String why = a.start(0);
                    if (why != null) {
                        javax.swing.JOptionPane.showMessageDialog(this, Theme.wrapped(why, 420), a.name(),
                                javax.swing.JOptionPane.WARNING_MESSAGE);
                    }
                } else if (a.phase() == ManagedAccount.Phase.STOPPING) {
                    a.stopNow(); // the portal exit takes too long: close at once
                } else {
                    StopDialog.stop(this, orbit.app.I18n.t("Stop «") + a.name() + "»", List.of(a), "");
                }
            });
            Runnable show = () -> {
                ManagedAccount.Phase p = a.phase();
                toggle.setText(switch (p) {
                    case STOPPED -> orbit.app.I18n.t("Start");
                    case RUNNING -> orbit.app.I18n.t("Stop");
                    case STOPPING -> orbit.app.I18n.t("Close now");
                });
                toggle.setToolTipText(switch (p) {
                    case STOPPED -> orbit.app.I18n.t("Log in and work by the config");
                    case RUNNING -> a.inGame() ? orbit.app.I18n.t("Log out at a portal or base, or close now")
                            : orbit.app.I18n.t("Not in game — will stop at once");
                    case STOPPING -> orbit.app.I18n.t("Do not wait for logout at a portal or base");
                });
            };
            show.run();
            timer(500, e -> show.run());
            actions.add(toggle);
        } else if (tab.stop() != null) {
            JButton stop = new JButton(orbit.app.I18n.t("Stop"));
            stop.setToolTipText(orbit.app.I18n.t("Log out at a portal or base"));
            stop.addActionListener(e -> {
                stop.setEnabled(false);
                stop.setText(orbit.app.I18n.t("Stopping…"));
                Thread.ofPlatform().name("stop-" + tab.feed().account()).start(tab.stop());
            });
            actions.add(stop);
        }
        Runnable refresh = () -> {
            title.setText(tab.feed().title());
            AccountStatus st = AccountStatus.of(tab.feed());
            status.setText(st.label);
            status.setForeground(st.color);
            clock.setText(tab.feed().sessionStartNanos() == 0 ? ""
                    : orbit.app.I18n.t("session ") + Hud.clock(java.time.Duration.ofNanos(tab.feed().sessionNanos())));
            String via = tab.feed().proxyInfo();
            proxy.setText(via);
            // no proxy: the computer's own IP — in a warning colour, it is the same for every such account
            proxy.setForeground(tab.feed().proxied() ? Theme.DIM : LogPanel.ink(new java.awt.Color(0xfbbf24)));
            proxy.setVisible(!via.isEmpty());
        };
        refresh.run();
        timer(500, e -> refresh.run());
        return bar;
    }

    /** The configs by folders, the account's own selected. */
    private void fill(ConfigBox box) {
        box.fillForAccount(List.of(), ConfigBox.folders(), tab.config().get(), tab.feed().account());
    }

    private static JComponent chip(JLabel label) {
        label.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.BORDER, 1, true),
                BorderFactory.createEmptyBorder(2, 8, 2, 8)));
        return label;
    }

    /** The account's group (an existing one or a new name; empty — none) and its own tab; the window's tabs follow. */
    static void chooseGroup(Component parent, String account) {
        ManagerGroups groups = ManagerGroups.openDefault();
        javax.swing.JComboBox<String> box = new javax.swing.JComboBox<>();
        box.setEditable(true);
        box.addItem("");
        groups.groups().forEach(box::addItem);
        box.setSelectedItem(groups.group(account) == null ? "" : groups.group(account));
        javax.swing.JCheckBox pin = new javax.swing.JCheckBox(orbit.app.I18n.t("Separate tab (besides the group tab)"),
                groups.pinned.contains(account));
        JPanel p = new JPanel(new java.awt.GridLayout(0, 1, 4, 4));
        p.add(new JLabel(orbit.app.I18n.t("Group «") + account + orbit.app.I18n.t("» (a new name — a new group, empty — no group):")));
        p.add(box);
        p.add(pin);
        if (javax.swing.JOptionPane.showConfirmDialog(parent, p, orbit.app.I18n.t("Group"), javax.swing.JOptionPane.OK_CANCEL_OPTION,
                javax.swing.JOptionPane.PLAIN_MESSAGE) != javax.swing.JOptionPane.OK_OPTION) {
            return;
        }
        Object g = box.getEditor().getItem();
        groups.setGroup(account, g == null ? null : g.toString());
        groups.setPinned(account, pin.isSelected());
    }

    /** A menu item with its tooltip and action. */
    /**
     * «In-game name…»: asks the new name, then changes it on the website as the pilot sheet does ({@link orbit.auth.PilotName})
     * off the window's thread, and shows the site's answer.
     */
    private void renamePilot(Component parent) {
        String account = tab.feed().account();
        if (tab.feed().renamer() == null) {
            javax.swing.JOptionPane.showMessageDialog(parent, "«" + account + orbit.app.I18n.t("» is not in the game: the name can be changed while the account")
                    + orbit.app.I18n.t(" is running and logged in to the site."), orbit.app.I18n.t("In-game name"), javax.swing.JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String now = tab.feed().snapshot().hero().name();
        javax.swing.JTextField field = new javax.swing.JTextField(now == null ? "" : now, 20);
        String name;
        while (true) {
            Object[] content = {orbit.app.I18n.t("New in-game pilot name for «") + account + orbit.app.I18n.t("» (until ") + orbit.auth.PilotName.MAX_LENGTH
                    + orbit.app.I18n.t(" characters)."), orbit.app.I18n.t("The login name does not change; the site allows a change no more than once in ~48 h."), field};
            if (javax.swing.JOptionPane.showConfirmDialog(parent, content, orbit.app.I18n.t("In-game name"),
                    javax.swing.JOptionPane.OK_CANCEL_OPTION) != javax.swing.JOptionPane.OK_OPTION) {
                return;
            }
            name = field.getText();
            String why = orbit.auth.PilotName.invalid(name);
            if (why == null && name.equals(now)) {
                why = orbit.app.I18n.t("this is the current name");
            }
            if (why == null) {
                break;
            }
            javax.swing.JOptionPane.showMessageDialog(parent, orbit.app.I18n.t("Invalid name: ") + why + ".", orbit.app.I18n.t("In-game name"),
                    javax.swing.JOptionPane.WARNING_MESSAGE);
        }
        String wanted = name;
        orbit.auth.PilotName renamer = tab.feed().renamer();
        if (renamer == null) {
            return;
        }
        Thread.ofVirtual().name("rename-" + account).start(() -> {
            org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(AccountView.class);
            String text;
            int type;
            try (var mdc = org.slf4j.MDC.putCloseable("account", account)) {
                log.info("In-game name: changing «{}» to «{}» on the site", now, wanted);
                orbit.auth.PilotName.Result r = renamer.change(wanted);
                if (r.ok()) {
                    log.info("In-game name changed to «{}»{}", wanted, r.message().isEmpty() ? "" : ": " + r.message());
                    text = orbit.app.I18n.t("Name changed to «") + wanted + "»." + (r.message().isEmpty() ? "" : "\n" + r.message());
                    type = javax.swing.JOptionPane.INFORMATION_MESSAGE;
                } else {
                    log.warn("In-game name not changed: {}", r.message().isEmpty() ? "site refused without explanation" : r.message());
                    text = orbit.app.I18n.t("The website did not change the name") + (r.message().isEmpty() ? "." : ": " + r.message());
                    type = javax.swing.JOptionPane.WARNING_MESSAGE;
                }
            } catch (java.io.IOException | RuntimeException e) {
                try (var mdc = org.slf4j.MDC.putCloseable("account", account)) {
                    log.warn("In-game name: failed — {}", e.getMessage());
                }
                text = orbit.app.I18n.t("Failed: ") + orbit.app.I18n.phrase(e.getMessage());
                type = javax.swing.JOptionPane.WARNING_MESSAGE;
            }
            String shown = text;
            int kind = type;
            javax.swing.SwingUtilities.invokeLater(() -> javax.swing.JOptionPane.showMessageDialog(parent, shown,
                    orbit.app.I18n.t("In-game name — ") + account, kind));
        });
    }

    private static javax.swing.JMenuItem item(String text, String tip, Runnable action) {
        javax.swing.JMenuItem i = new javax.swing.JMenuItem(text);
        i.setToolTipText(tip);
        i.addActionListener(e -> action.run());
        return i;
    }

    private static JPanel group() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        p.setOpaque(false);
        return p;
    }

    /** @param strict only the account's own lines (the manager: each account its own log, nothing else) */
    private static JComponent log(WorldFeed feed, boolean strict, List<Runnable> onDispose) {
        LogPanel panel = new LogPanel(orbit.app.log.LogStore.shared(), feed.account(), strict);
        onDispose.add(panel::dispose);
        return panel;
    }
}
