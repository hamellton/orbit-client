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
    private static orbit.config.BotConfig quickConfig(java.util.function.Supplier<String> name) {
        String n = name.get();
        if (n == null) {
            return null;
        }
        try {
            return orbit.config.ConfigStore.openDefault().load(n);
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
            javax.swing.JOptionPane.showMessageDialog(this, "Конфиг не сохранён: " + ex.getMessage(), n,
                    javax.swing.JOptionPane.WARNING_MESSAGE);
        }
    }

    private static final int REFRESH_MS = 100;
    /** From this width the cards stand in a column beside the map. */
    static final int WIDE = 980;
    /** The side column grows up to this. */
    static final int MAX_SIDE = 480;
    /**
     * The side column beside the map is at least this wide (the user's wish 2026-11-27: at 270 the cards were too narrow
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
        setBackground(MainWindow.SURFACE);
        Supplier<String> config = tab.config() != null ? tab.config() : () -> null;
        map = new MinimapPanel(tab.feed(), false, config);
        side = new SidePanel(tab.feed(), config);
        sideScroll = new JScrollPane(side, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        sideScroll.setBorder(BorderFactory.createEmptyBorder());
        sideScroll.getViewport().setBackground(MainWindow.SURFACE);
        sideScroll.getVerticalScrollBar().setUnitIncrement(24);

        JPanel body = new JPanel(new Responsive());
        body.setBackground(MainWindow.SURFACE);
        body.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        body.add(map);
        body.add(sideScroll);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, body, log(tab.feed(), tab.managed() != null, onDispose));
        split.setResizeWeight(0.7);
        Splits.setup(split, "account-log", "журнал", true);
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
        ViewSettings.shared().onChange(() -> SwingUtilities.invokeLater(apply));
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

    private JComponent header() {
        JPanel bar = new JPanel(new WrapLayout(FlowLayout.LEFT, 14, 6));
        bar.setBackground(MainWindow.HEADER);
        bar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, MainWindow.LINE));

        JLabel title = new JLabel();
        title.setFont(title.getFont().deriveFont(Font.BOLD, 15f));
        title.setForeground(Hud.TEXT);
        JLabel status = new JLabel();
        status.setFont(status.getFont().deriveFont(Font.BOLD, 12f));
        JLabel clock = new JLabel();
        clock.setForeground(Hud.DIM);
        // groups wrap as a whole: a label never ends a row while its control starts the next
        JPanel who = group();
        who.add(title);
        who.add(chip(status));
        who.add(clock);
        JLabel proxy = new JLabel();
        proxy.setForeground(Hud.DIM);
        proxy.setToolTipText("Под каким IP работает аккаунт: через прокси или напрямую; IP и страна — по проверке перед входом");
        bar.add(who);
        // the proxy line apart: long («напрямую, без прокси · IP … (UA)»), it wraps alone on a narrow window
        JPanel proxyGroup = group();
        proxyGroup.add(proxy);
        bar.add(proxyGroup);

        if (tab.switchConfig() != null) {
            JLabel cfgLabel = new JLabel("Конфиг");
            cfgLabel.setForeground(Hud.DIM);
            ConfigBox configs = new ConfigBox();
            configs.setPrototypeDisplayValue("📁 Blacklight  ›  Blacklight Invoke 1-BL");
            configs.setToolTipText("Применяется сразу");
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
                String chosen = (String) configs.getSelectedItem();
                if (!filling[0] && chosen != null && !chosen.equals(tab.config().get())) {
                    tab.switchConfig().accept(chosen);
                }
            });
            timer(1_000, e -> {
                String now = tab.config().get();
                if (now != null && !configs.isPopupVisible() && !now.equals(configs.getSelectedItem())) {
                    filling[0] = true;
                    fill(configs);
                    filling[0] = false;
                }
            });
            JPanel cfg = group();
            cfg.add(cfgLabel);
            cfg.add(configs);
            bar.add(cfg);
            JButton edit = new JButton("Изменить…");
            edit.setToolTipText("Открыть конфиг");
            edit.addActionListener(e -> orbit.app.gui.config.ConfigWindow.open(orbit.config.ConfigStore.openDefault(),
                    orbit.config.AccountSettings.DEFAULT_FILE, null, tab.config().get(), tab.feed().title()));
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

        JButton windows = new JButton("Окна ▾");
        windows.setToolTipText("Ангар, итоги, обогащение, Скайлаб, пакеты — каждое в отдельном окне");
        javax.swing.JPopupMenu windowsMenu = new javax.swing.JPopupMenu();
        windowsMenu.add(item("Ангар", "Патроны, ракеты, ресурсы, корабли и формации аккаунта",
                () -> HangarWindow.open(tab.feed())));
        windowsMenu.add(item("Итоги", "Что подобрано по видам, добыча, доход и дела — за сессию, в час и за сегодня",
                () -> InfoWindows.totals(tab.feed())));
        windowsMenu.add(item("Обогащение", "Обогащение лазеров, ракет, двигателей и щитов и руда в трюме",
                () -> InfoWindows.lab(tab.feed())));
        windowsMenu.add(item("Скайлаб", "Склад и модули Скайлаба с сайта", () -> InfoWindows.skylab(tab.feed())));
        windowsMenu.add(item("Пакеты", "Пакеты игры этого аккаунта вживую — от сервера и от бота, с фильтром и сохранением",
                () -> PacketWindow.open(tab.feed())));
        windowsMenu.addSeparator();
        windowsMenu.add(item("Обновить данные окон", "Обогащение (из игры) и Скайлаб (с сайта) — сейчас, не дожидаясь их 5 и"
                + " 20 минут", () -> {
                    Runnable r = tab.feed().refreshInfo();
                    if (r != null) {
                        r.run();
                    }
                }));
        windows.addActionListener(e -> windowsMenu.show(windows, 0, windows.getHeight()));
        menus.add(windows);

        String handAccount = tab.feed().account();
        // «Смотреть», «Играть руками», «Сайт» open the client; where it is not found the menu offers to install it or to point
        // to it (docs/PLAN.md «Клиент для всех»); none where it cannot run (Linux on ARM)
        if (handAccount != null && (orbit.app.HandPlay.clientAvailable() || orbit.app.ClientSetup.supported())) {
            JButton client = new JButton("Клиент ▾");
            client.setToolTipText("Официальный клиент: смотреть, как играет бот, или играть руками той же сессией");
            javax.swing.JPopupMenu clientMenu = new javax.swing.JPopupMenu();
            javax.swing.JMenuItem watch = new javax.swing.JMenuItem();
            javax.swing.JMenuItem hand = new javax.swing.JMenuItem();
            javax.swing.JMenuItem site = new javax.swing.JMenuItem();
            Runnable showClient = () -> {
                boolean watching = orbit.app.HandPlay.watching(handAccount);
                boolean playing = orbit.app.HandPlay.active(handAccount);
                client.setText(watching ? "Клиент: смотришь ▾" : playing ? "Клиент: руками ▾" : "Клиент ▾");
                watch.setText(watching ? "Закрыть клиент" : "Смотреть");
                watch.setToolTipText("Клиент показывает, как играет бот; нажимать там ничего нельзя — нажатия никуда не идут");
                watch.setEnabled(!playing);
                hand.setText(playing ? "Вернуть боту" : "Играть руками");
                hand.setToolTipText("Отдать игру клиенту той же сессией (без выхода), бот на паузе; закроешь клиент — бот"
                        + " войдёт снова");
                hand.setEnabled(!watching);
                boolean siteOn = orbit.app.HandPlay.siteOpen(handAccount);
                site.setText(siteOn ? "Закрыть сайт" : "Сайт аккаунта");
                site.setToolTipText("Сайт аккаунта (ангар, Скайлаб, магазин…) в окне клиента той же сессией и через прокси"
                        + " аккаунта; бот работает дальше; «Выйти» на сайте не сработает");
            };
            java.util.function.BiConsumer<String, String> told = (what, msg) ->
                    javax.swing.SwingUtilities.invokeLater(() -> {
                        showClient.run();
                        client.setEnabled(true);
                        if (!msg.startsWith("клиент закрыт")) {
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
                Thread.ofVirtual().start(() -> orbit.app.HandPlay.watch(handAccount, msg -> told.accept("Смотреть", msg)));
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
                    told.accept("Играть руками", msg);
                }));
            });
            site.addActionListener(e -> {
                if (orbit.app.HandPlay.siteOpen(handAccount)) {
                    orbit.app.HandPlay.closeSite(handAccount);
                    return;
                }
                client.setEnabled(false);
                Thread.ofVirtual().start(() -> orbit.app.HandPlay.site(handAccount, msg -> told.accept("Сайт", msg)));
            });
            javax.swing.JMenuItem install = new javax.swing.JMenuItem("Установить клиент…");
            install.setToolTipText("Скачать DarkOrbit Client " + orbit.app.ClientSetup.VERSION + " (kaiserdj, GitHub) для этой"
                    + " системы, проверить контрольную сумму выпуска и поставить для этого пользователя");
            install.addActionListener(e -> {
                int ok = javax.swing.JOptionPane.showConfirmDialog(client, "Скачать DarkOrbit Client "
                        + orbit.app.ClientSetup.VERSION + " (~125 МБ) с GitHub (проект kaiserdj/Darkorbit-client, не Bigpoint)"
                        + " и поставить его для этого пользователя?\nНужен для «Смотреть», «Играть руками» и «Сайт аккаунта».",
                        "Установить клиент", javax.swing.JOptionPane.OK_CANCEL_OPTION);
                if (ok != javax.swing.JOptionPane.OK_OPTION) {
                    return;
                }
                client.setEnabled(false);
                Thread.ofVirtual().start(() -> {
                    String[] last = {""};
                    java.nio.file.Path done = orbit.app.ClientSetup.install(msg -> {
                        last[0] = msg;
                        javax.swing.SwingUtilities.invokeLater(() -> client.setText("Клиент: " + msg));
                    });
                    told.accept("Установить клиент", done != null ? "Клиент установлен: " + done : last[0]);
                });
            });
            javax.swing.JMenuItem choose = new javax.swing.JMenuItem("Указать клиент…");
            choose.setToolTipText("Клиент уже стоит в другом месте: выбрать его программу (DarkOrbit Client.app, .exe или"
                    + " .AppImage)");
            choose.addActionListener(e -> {
                javax.swing.JFileChooser fc = new javax.swing.JFileChooser();
                fc.setFileSelectionMode(javax.swing.JFileChooser.FILES_AND_DIRECTORIES);
                fc.setDialogTitle("Программа клиента DarkOrbit Client");
                if (fc.showOpenDialog(client) != javax.swing.JFileChooser.APPROVE_OPTION) {
                    return;
                }
                try {
                    java.nio.file.Path program = orbit.app.ClientSetup.choose(fc.getSelectedFile().toPath());
                    told.accept("Указать клиент", program != null ? "Клиент: " + program
                            : "Там нет программы клиента — выберите DarkOrbit Client.app, .exe или .AppImage");
                } catch (java.io.IOException ex) {
                    told.accept("Указать клиент", "Не записал выбор: " + ex.getMessage());
                }
            });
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

        JButton more = new JButton("Ещё ▾");
        javax.swing.JPopupMenu moreMenu = new javax.swing.JPopupMenu();
        moreMenu.add(item("Блоки…", "Где показывать блоки", () -> BlockMenu.all().show(more, 0, more.getHeight())));
        moreMenu.add(item("Конфиги…", "Все конфиги", () -> orbit.app.gui.config.ConfigWindow.open(
                orbit.config.ConfigStore.openDefault(), orbit.config.AccountSettings.DEFAULT_FILE, null)));
        String groupAccount = tab.feed().account();
        if (groupAccount != null) {
            moreMenu.add(item("Группа…", "Группа аккаунта (английское имя, например Starters) и отдельная вкладка — вкладки"
                    + " окна строятся по группам", () -> chooseGroup(more, groupAccount)));
        }
        if (groupAccount != null) {
            moreMenu.add(item("Имя в игре…", "Сменить имя пилота в игре (на сайте, в досье пилота; бесплатно, логин для входа"
                    + " не меняется)", () -> renamePilot(more)));
        }
        moreMenu.addSeparator();
        moreMenu.add(item("Сбросить статистику…", "Обнулить «за сессию»: добычу, кубы, NPC, смерти и время — с этого"
                + " момента. Бот работает дальше; сводка за час и итог за сегодня не меняются", () -> {
                    if (javax.swing.JOptionPane.showConfirmDialog(more, "Обнулить статистику сессии аккаунта «"
                            + tab.feed().account() + "»?", "Сбросить статистику", javax.swing.JOptionPane.OK_CANCEL_OPTION)
                            == javax.swing.JOptionPane.OK_OPTION) {
                        tab.feed().resetStatistics();
                        try (var mdc = org.slf4j.MDC.putCloseable("account", tab.feed().account())) {
                            org.slf4j.LoggerFactory.getLogger(AccountView.class).info("Статистика сессии сброшена");
                        }
                    }
                }));
        more.addActionListener(e -> moreMenu.show(more, 0, more.getHeight()));
        menus.add(more);

        // quick switches of the running config (simple ways to turn things on and off):
        // they write the config file, the running bot reads it within a second
        javax.swing.JCheckBox enrichOn = new javax.swing.JCheckBox("Обогащение");
        enrichOn.setToolTipText("Обогащать из трюма по настройкам конфига (вкладка «Обогащение»)");
        javax.swing.JCheckBox skylabOn = new javax.swing.JCheckBox("Скайлаб");
        skylabOn.setToolTipText("Привозить руду со Скайлаба, когда обогащению её не хватает (как выбрано в конфиге:"
                + " в трюм текущего корабля или с пересадкой)");
        java.util.function.Supplier<String> cfgName = tab.config() != null ? tab.config() : () -> null;
        boolean[] quickFilling = {false};
        Runnable showQuick = () -> {
            orbit.config.BotConfig cfg = quickConfig(cfgName);
            quickFilling[0] = true;
            enrichOn.setEnabled(cfg != null);
            skylabOn.setEnabled(cfg != null);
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

        JButton pause = new JButton("Пауза");
        Runnable showPause = () -> {
            orbit.bot.run.BotRunner r = tab.feed().runner();
            boolean on = r != null && r.paused();
            pause.setEnabled(r != null && r.takesOrders());
            pause.setText(on ? "Продолжить" : "Пауза");
            pause.setToolTipText(r == null || !r.takesOrders() ? "Бот не в игре"
                    : on ? "Бот снова работает по конфигу" : "Бот ждёт, корабль летает только по кликам на карте");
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
                    StopDialog.stop(this, "Остановить «" + a.name() + "»", List.of(a), "");
                }
            });
            Runnable show = () -> {
                ManagedAccount.Phase p = a.phase();
                toggle.setText(switch (p) {
                    case STOPPED -> "Запустить";
                    case RUNNING -> "Остановить";
                    case STOPPING -> "Закрыть сразу";
                });
                toggle.setToolTipText(switch (p) {
                    case STOPPED -> "Войти и работать по конфигу";
                    case RUNNING -> a.inGame() ? "Выйти у портала или базы, или закрыть сразу"
                            : "Не в игре — остановится сразу";
                    case STOPPING -> "Не ждать выхода у портала или базы";
                });
            };
            show.run();
            timer(500, e -> show.run());
            actions.add(toggle);
        } else if (tab.stop() != null) {
            JButton stop = new JButton("Остановить");
            stop.setToolTipText("Выйти у портала или базы");
            stop.addActionListener(e -> {
                stop.setEnabled(false);
                stop.setText("Остановка…");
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
                    : "сессия " + Hud.clock(java.time.Duration.ofNanos(tab.feed().sessionNanos())));
            String via = tab.feed().proxyInfo();
            proxy.setText(via);
            // no proxy: the computer's own IP — in a warning colour, it is the same for every such account
            proxy.setForeground(tab.feed().proxied() ? Hud.DIM : new java.awt.Color(0xfbbf24));
            proxy.setVisible(!via.isEmpty());
        };
        refresh.run();
        timer(500, e -> refresh.run());
        return bar;
    }

    /** The configs by folders, the account's own selected. */
    private void fill(ConfigBox box) {
        box.fill(List.of(), ConfigBox.folders(), tab.config().get());
    }

    private static JComponent chip(JLabel label) {
        label.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(MainWindow.LINE, 1, true),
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
        javax.swing.JCheckBox pin = new javax.swing.JCheckBox("Отдельная вкладка (кроме вкладки группы)",
                groups.pinned.contains(account));
        JPanel p = new JPanel(new java.awt.GridLayout(0, 1, 4, 4));
        p.add(new JLabel("Группа «" + account + "» (новое имя — новая группа, пусто — без группы):"));
        p.add(box);
        p.add(pin);
        if (javax.swing.JOptionPane.showConfirmDialog(parent, p, "Группа", javax.swing.JOptionPane.OK_CANCEL_OPTION,
                javax.swing.JOptionPane.PLAIN_MESSAGE) != javax.swing.JOptionPane.OK_OPTION) {
            return;
        }
        Object g = box.getEditor().getItem();
        groups.setGroup(account, g == null ? null : g.toString());
        groups.setPinned(account, pin.isSelected());
    }

    /** A menu item with its tooltip and action. */
    /**
     * «Имя в игре…»: asks the new name, then changes it on the website as the pilot sheet does ({@link orbit.auth.PilotName})
     * off the window's thread, and shows the site's answer.
     */
    private void renamePilot(Component parent) {
        String account = tab.feed().account();
        if (tab.feed().renamer() == null) {
            javax.swing.JOptionPane.showMessageDialog(parent, "«" + account + "» не в игре — имя меняется, пока аккаунт"
                    + " запущен и вошёл на сайт.", "Имя в игре", javax.swing.JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String now = tab.feed().snapshot().hero().name();
        javax.swing.JTextField field = new javax.swing.JTextField(now == null ? "" : now, 20);
        String name;
        while (true) {
            Object[] content = {"Новое имя пилота в игре для «" + account + "» (до " + orbit.auth.PilotName.MAX_LENGTH
                    + " знаков).", "Логин для входа не меняется; сайт разрешает смену не чаще раза в ~48 ч.", field};
            if (javax.swing.JOptionPane.showConfirmDialog(parent, content, "Имя в игре",
                    javax.swing.JOptionPane.OK_CANCEL_OPTION) != javax.swing.JOptionPane.OK_OPTION) {
                return;
            }
            name = field.getText();
            String why = orbit.auth.PilotName.invalid(name);
            if (why == null && name.equals(now)) {
                why = "это и есть нынешнее имя";
            }
            if (why == null) {
                break;
            }
            javax.swing.JOptionPane.showMessageDialog(parent, "Имя не подходит: " + why + ".", "Имя в игре",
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
                log.info("Имя в игре: меняю «{}» на «{}» на сайте", now, wanted);
                orbit.auth.PilotName.Result r = renamer.change(wanted);
                if (r.ok()) {
                    log.info("Имя в игре сменено на «{}»{}", wanted, r.message().isEmpty() ? "" : ": " + r.message());
                    text = "Имя сменено на «" + wanted + "»." + (r.message().isEmpty() ? "" : "\n" + r.message());
                    type = javax.swing.JOptionPane.INFORMATION_MESSAGE;
                } else {
                    log.warn("Имя в игре не сменилось: {}", r.message().isEmpty() ? "сайт отказал без объяснения" : r.message());
                    text = "Сайт не сменил имя" + (r.message().isEmpty() ? "." : ": " + r.message());
                    type = javax.swing.JOptionPane.WARNING_MESSAGE;
                }
            } catch (java.io.IOException | RuntimeException e) {
                try (var mdc = org.slf4j.MDC.putCloseable("account", account)) {
                    log.warn("Имя в игре: не вышло — {}", e.getMessage());
                }
                text = "Не вышло: " + e.getMessage();
                type = javax.swing.JOptionPane.WARNING_MESSAGE;
            }
            String shown = text;
            int kind = type;
            javax.swing.SwingUtilities.invokeLater(() -> javax.swing.JOptionPane.showMessageDialog(parent, shown,
                    "Имя в игре — " + account, kind));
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
