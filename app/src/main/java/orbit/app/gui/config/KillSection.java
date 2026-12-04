package orbit.app.gui.config;

import java.awt.BorderLayout;
import java.util.Map;
import java.util.TreeMap;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.RowFilter;
import javax.swing.table.TableRowSorter;
import orbit.config.BotConfig;
import orbit.config.ItemCatalog;
import orbit.world.maps.MapCatalog;

/** The Attack section (KILL): ammunition and the NPC list. */
final class KillSection implements Section {

    private final ItemBox ammo = new ItemBox(ItemCatalog.LASERS, true);
    private final JCheckBox useSab = new JCheckBox(orbit.app.I18n.t("SAB при своём щите ниже"));
    private final ItemBox sab = new ItemBox(ItemCatalog.LASERS, false);
    private final JSpinner sabBelow = Form.percent();
    private final JSpinner sabNpcShield = Form.number(0, 10_000_000, 1000);
    private final JCheckBox useRsb = new JCheckBox(orbit.app.I18n.t("RSB, когда готов"));
    private final ItemBox rsb = new ItemBox(ItemCatalog.LASERS, false);
    private final JCheckBox groupNpcs = new JCheckBox(orbit.app.I18n.t("Бить соседних NPC подряд"));
    static final java.util.List<ItemCatalog.Item> ROCKET_CHOICES;

    static {
        java.util.List<ItemCatalog.Item> r = new java.util.ArrayList<>();
        r.add(new ItemCatalog.Item(BotConfig.Loot.NO_ROCKETS, orbit.app.I18n.t("Без ракет")));
        r.addAll(ItemCatalog.ROCKETS);
        ROCKET_CHOICES = java.util.List.copyOf(r);
        java.util.List<ItemCatalog.Item> l = new java.util.ArrayList<>();
        l.add(new ItemCatalog.Item(BotConfig.Loot.NO_ROCKETS, orbit.app.I18n.t("Без ракет")));
        l.addAll(ItemCatalog.LAUNCHER);
        LAUNCHER_CHOICES = java.util.List.copyOf(l);
    }

    static final java.util.List<ItemCatalog.Item> LAUNCHER_CHOICES;
    private final ItemBox launcher = new ItemBox(LAUNCHER_CHOICES, true);
    private final JCheckBox fireLauncher = new JCheckBox(orbit.app.I18n.t("Залп сам (без CPU ракетомёта)"));

    private final ItemBox rocket = new ItemBox(ROCKET_CHOICES, true);
    private final ItemBox fallback1 = new ItemBox(ItemCatalog.LASERS, true);
    private final ItemBox fallback2 = new ItemBox(ItemCatalog.LASERS, true);
    private final JCheckBox runCircle = new JCheckBox(orbit.app.I18n.t("Догонять добиваемую цель в конфигурации бега"));
    private final JCheckBox skipCrowded = new JCheckBox(orbit.app.I18n.t("Не брать цель в толпе NPC"));
    private final javax.swing.JComboBox<String> move = new javax.swing.JComboBox<>(
            java.util.Arrays.stream(BotConfig.FightMove.values()).map(m -> orbit.app.I18n.t(m.label)).toArray(String[]::new));
    private final JCheckBox fireRockets = new JCheckBox(orbit.app.I18n.t("Пускать ракеты сам (без ракетного CPU)"));
    private final JSpinner ignoreFarther = Form.number(0, 50_000, 500);
    private final JSpinner smartCircle = Form.number(0, 20, 1);
    private final JCheckBox avoidTrains = new JCheckBox(orbit.app.I18n.t("Не брать цель, у которой собрались другие игроки"));
    private final JCheckBox dropForHigher = new JCheckBox(orbit.app.I18n.t("Бросать всё ради цели выше по приоритету"));
    private final JSpinner trainPlayers = Form.number(2, 20, 1);
    private final JSpinner rushEmpWithin = Form.number(0, 10_000, 100);
    private final JCheckBox useCloak = new JCheckBox(orbit.app.I18n.t("Невидимость (CL04K), пока нет боя"));
    private final JSpinner trainRadius = Form.number(300, 5_000, 100);
    private final JSpinner ishBelow = Form.number(5, 95, 5);
    // how much EMP-01 and ISH-01 may be spent (0 = no limit)
    private final JSpinner empPerFight = Form.number(0, 10, 1);
    private final JSpinner empPerHour = Form.number(0, 1_000, 1);
    private final JSpinner empPerDay = Form.number(0, 10_000, 5);
    private final JSpinner empKeep = Form.number(0, 100_000, 5);
    private final JSpinner ishGap = Form.number(1, 600, 1);
    private final JSpinner ishPerHour = Form.number(0, 1_000, 1);
    private final JSpinner ishPerDay = Form.number(0, 10_000, 5);
    private final JSpinner ishKeep = Form.number(0, 100_000, 5);
    private final NpcTable npcs;
    private final JTable table;
    private final javax.swing.JButton fineToggle = new javax.swing.JButton();
    private final JComponent fine;
    private final JComponent view;
    private BotConfig.Loot loaded = BotConfig.Loot.DEFAULT;

    KillSection(MapCatalog maps) {
        npcs = new NpcTable(maps);
        table = new JTable(npcs);
        table.setAutoCreateRowSorter(true);
        table.setFillsViewportHeight(true);
        // narrow columns for ticks and numbers; the names and the flags take the rest
        int[] widths = {200, 44, 78, 62, 44, 80, 80, 80, 90, 190, 110, 120};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        // on a wide screen the short columns stop growing: the spare width goes to names, maps and flags
        int[] max = {0, 56, 110, 100, 56, 150, 150, 150};
        for (int i = 1; i < max.length; i++) {
            table.getColumnModel().getColumn(i).setMaxWidth(max[i]);
        }
        table.getColumnModel().getColumn(6).setCellEditor(new javax.swing.DefaultCellEditor(
                new javax.swing.JComboBox<>(NpcTable.rocketChoices())));
        table.getColumnModel().getColumn(7).setCellEditor(new javax.swing.DefaultCellEditor(
                new javax.swing.JComboBox<>(NpcTable.launcherChoices())));
        table.getColumnModel().getColumn(9).setCellEditor(new FlagsEditor()); // ticks from a list, not typing
        table.getColumnModel().getColumn(10).setCellEditor(new javax.swing.DefaultCellEditor(
                new javax.swing.JComboBox<>(NpcTable.moveChoices())));
        table.getColumnModel().getColumn(11).setCellEditor(new javax.swing.DefaultCellEditor(
                new javax.swing.JComboBox<>(NpcTable.formationChoices())));
        table.getColumnModel().getColumn(5).setCellEditor(new javax.swing.DefaultCellEditor(
                new javax.swing.JComboBox<>(NpcTable.ammoChoices())));
        table.getTableHeader().setToolTipText(orbit.app.I18n.t("Приоритет: меньше — раньше. Радиус — с которого бот бьёт сейчас: его ")
                + orbit.app.I18n.t("подбирает сам бот (дальше, если цель бьёт корабль); своё число — начало подбора. Карты: «3-6, 2-6» или «все»."));

        JTextField search = new JTextField(16);
        search.putClientProperty("JTextField.placeholderText", orbit.app.I18n.t("поиск NPC"));
        TableRowSorter<NpcTable> sorter = new TableRowSorter<>(npcs);
        table.setRowSorter(sorter);
        search.getDocument().addDocumentListener(DocumentChange.of(() -> {
            String t = search.getText().strip();
            sorter.setRowFilter(t.isEmpty() ? null : RowFilter.regexFilter("(?iu)" + java.util.regex.Pattern.quote(t), 0));
        }));
        JButton add = new JButton(orbit.app.I18n.t("Добавить"));
        add.addActionListener(e -> {
            // every NPC of the game by name (the bot knows «Protegit» also as «-=[ Protegit ]=-»), or one typed in
            java.util.List<String> names = orbit.world.maps.NpcCatalog.bundled().all().stream()
                    .map(orbit.world.maps.NpcCatalog.Npc::name).distinct().toList();
            java.util.Map<String, BotConfig.NpcRule> current;
            try {
                current = npcs.get();
            } catch (IllegalArgumentException ex) {
                current = java.util.Map.of(); // a half-edited list (a name twice) only loses its maps here
            }
            NpcPicker.Pick pick = NpcPicker.pick(table, orbit.app.I18n.t("Добавить NPC"), names, null, true, NpcPicker.byMap(current));
            String name = pick == null ? null : pick.item();
            if (name != null && !name.isBlank()) {
                // chosen through a map's filter: the rule is for that map
                int row = table.convertRowIndexToView(npcs.add(name.strip(), pick.map()));
                table.setRowSelectionInterval(row, row);
                table.scrollRectToVisible(table.getCellRect(row, 0, true));
            }
        });
        JButton remove = new JButton(orbit.app.I18n.t("Удалить"));
        remove.addActionListener(e -> {
            int[] sel = table.getSelectedRows();
            for (int i = 0; i < sel.length; i++) {
                sel[i] = table.convertRowIndexToModel(sel[i]);
            }
            npcs.remove(sel);
        });
        // the list takes all the height the settings leave; it scrolls by itself, the tab does not
        javax.swing.JLabel title = new javax.swing.JLabel(orbit.app.I18n.t("Список NPC"));
        title.setFont(title.getFont().deriveFont(java.awt.Font.BOLD));
        javax.swing.JLabel help = new javax.swing.JLabel("ⓘ");
        help.setForeground(java.awt.Color.GRAY);
        help.setToolTipText(orbit.app.I18n.t("<html>Приоритет: меньше — раньше (−100 первым). Карты: «все» — везде.<br>")
                + orbit.app.I18n.t("Радиус 0 — проверенный для этого NPC (Streuner 450, Boss Kristallon 615…), нет в списке — 560.<br>")
                + orbit.app.I18n.t("Патроны «общие» — как выбрано выше.<br>Флаги — клик по ячейке, галочки из списка.</html>"));
        JPanel bar = new JPanel(new BorderLayout(8, 0));
        bar.add(Form.bar(title, help), BorderLayout.WEST);
        bar.add(Form.bar(search, add, remove), BorderLayout.EAST);
        JPanel list = new JPanel(new BorderLayout(0, 6));
        list.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 12, 10, 12));
        list.add(bar, BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setColumnHeaderView(table.getTableHeader()); // also without a screen (snapshots)
        scroll.setPreferredSize(new java.awt.Dimension(600, 160));
        scroll.setMinimumSize(new java.awt.Dimension(200, 200)); // about six rows at least
        list.add(scroll, BorderLayout.CENTER);

        useSab.addActionListener(e -> sync());
        useRsb.addActionListener(e -> sync());
        fireRockets.setToolTipText(orbit.app.I18n.t("С ракетным CPU бот только держит тип; тип для NPC — в списке"));
        fireLauncher.setToolTipText(orbit.app.I18n.t("С CPU ракетомёта (RLLB-X) он стреляет сам; бот держит тип ракет"));
        move.setToolTipText(orbit.app.I18n.t("<html>Авто — по скорости NPC: быстрый — кружить, медленный — держать дистанцию,<br>")
                + orbit.app.I18n.t("стоячий (инвок, бегемот) — стоять в безопасной точке. Кубы — кружить.<br>")
                + orbit.app.I18n.t("Во всех режимах — подальше от других NPC (сильнее от тех, кто бьёт нас), врагов, станций,<br>")
                + orbit.app.I18n.t("мин и запретных зон. Своё движение у NPC — в таблице, колонка «Движение».</html>"));
        dropForHigher.setToolTipText(orbit.app.I18n.t("<html>Пеленгатор нашёл цель выше по приоритету (меньше число в столбце «Приоритет»)")
                + orbit.app.I18n.t("<br>или она показалась рядом — бой бросается сразу, даже если текущая цель почти убита или стреляет")
                + orbit.app.I18n.t("<br>в корабль, и бот летит к ней. Выключено — бросает, только если текущая не стреляет и не добита.</html>"));
        avoidTrains.setToolTipText(orbit.app.I18n.t("<html>Не брать цель, у которой собрались другие игроки:<br>")
                + orbit.app.I18n.t("столько игроков не из нашей группы в этом радиусе от цели</html>"));
        ishBelow.setToolTipText(orbit.app.I18n.t("ISH-01 у NPC с флагом USE_ISH, когда HP корабля ниже этого"));
        smartCircle.setToolTipText(orbit.app.I18n.t("<html>Сколько точек вперёд и назад по кругу сравнивать, чтобы сменить сторону ")
                + orbit.app.I18n.t("кружения<br>(обычно 3–5; 0 — не менять сторону)</html>"));
        skipCrowded.setToolTipText(orbit.app.I18n.t("<html>Пропускать цель, рядом с которой ещё два и больше NPC, что нападают сами<br>")
                + orbit.app.I18n.t("или уже бьют нас. Выключено — брать (в толпе бот уходит от других по кругу).</html>"));
        groupNpcs.setToolTipText(orbit.app.I18n.t("Сначала добивать NPC рядом, а не лететь к дальним"));
        runCircle.setToolTipText(orbit.app.I18n.t("Цель меньше 25% HP и дальше двух радиусов — догнать в конфигурации бега; бой — в конфигурации атаки"));
        // the settings in two top-aligned columns: ammunition | rockets and targets; one under the other when narrow
        JComponent ammoColumn = new Form()
                .section(orbit.app.I18n.t("Патроны"))
                .row(orbit.app.I18n.t("Запасные"), Form.inline(fallback1, fallback2))
                .row("", Form.inline(useSab, sabBelow, new javax.swing.JLabel("%")))
                .row(orbit.app.I18n.t("Патроны SAB"), sab)
                .row(orbit.app.I18n.t("Щит NPC от"), sabNpcShield)
                .row("", useRsb)
                .row(orbit.app.I18n.t("Патроны RSB"), rsb)
                .build(false);
        JComponent otherColumn = new Form()
                .section(orbit.app.I18n.t("Ракеты"))
                .row("", fireRockets)
                .row("", fireLauncher)
                .section(orbit.app.I18n.t("Цели"))
                .row("", runCircle)
                .row("", skipCrowded)
                .row("", groupNpcs)
                .row(orbit.app.I18n.t("Не видеть дальше"), ignoreFarther)
                .row(orbit.app.I18n.t("Смотреть вперёд при кружении"), smartCircle)
                .row("", dropForHigher)
                .row("", useCloak)
                .row("", avoidTrains)
                .row(orbit.app.I18n.t("«Собрались» — игроков от"), Form.inline(trainPlayers, new javax.swing.JLabel(orbit.app.I18n.t("в радиусе")), trainRadius))
                .row(orbit.app.I18n.t("ISH-01 при HP ниже"), Form.inline(ishBelow, new javax.swing.JLabel("%")))
                .row(orbit.app.I18n.t("«Напролом»: EMP-01, когда до цели ближе"), rushEmpWithin)
                .section(orbit.app.I18n.t("Расход EMP-01 и ISH-01 (0 — без лимита)"))
                .row(orbit.app.I18n.t("EMP-01 за бой"), Form.inline(empPerFight, new javax.swing.JLabel(orbit.app.I18n.t("в час")), empPerHour,
                        new javax.swing.JLabel(orbit.app.I18n.t("в сутки")), empPerDay))
                .row(orbit.app.I18n.t("EMP-01 запас"), Form.inline(empKeep, new javax.swing.JLabel(orbit.app.I18n.t("шт. не трогать"))))
                .row(orbit.app.I18n.t("ISH-01 пауза"), Form.inline(ishGap, new javax.swing.JLabel(orbit.app.I18n.t("с, в час")), ishPerHour,
                        new javax.swing.JLabel(orbit.app.I18n.t("в сутки")), ishPerDay))
                .row(orbit.app.I18n.t("ISH-01 запас"), Form.inline(ishKeep, new javax.swing.JLabel(orbit.app.I18n.t("шт. не трогать"))))
                .build(false);
        JPanel settings = new JPanel(new Columns());
        settings.add(ammoColumn);
        settings.add(otherColumn);
        // two levels (user's choice 2026-12-04): what everyone sets on top, the rest under «Тонкая настройка»
        JComponent simple = new Form()
                .row(orbit.app.I18n.t("Патроны"), ammo)
                .row(orbit.app.I18n.t("Ракеты"), rocket)
                .row(orbit.app.I18n.t("Ракетомёт"), launcher)
                .row(orbit.app.I18n.t("В бою"), move)
                .row("", fineToggle)
                .build(false);
        fine = settings;
        fineToggle.setBorderPainted(false);
        fineToggle.setContentAreaFilled(false);
        fineToggle.setForeground(new java.awt.Color(0x3A7BD5));
        fineToggle.setFont(fineToggle.getFont().deriveFont(java.awt.Font.BOLD));
        fineToggle.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        fineToggle.addActionListener(e -> showFine(!fine.isVisible()));
        JPanel head = new JPanel(new BorderLayout());
        head.add(simple, BorderLayout.NORTH);
        head.add(settings, BorderLayout.CENTER);
        showFine(false);
        JPanel page = new JPanel(new BorderLayout());
        page.add(head, BorderLayout.NORTH);
        page.add(list, BorderLayout.CENTER);
        view = Fit.of(page); // a small window scrolls the tab; the list never shrinks below a few rows
    }

    /** Opens or closes the fine settings (the NPC list stays under them either way). */
    void showFine(boolean open) {
        fine.setVisible(open);
        fineToggle.setText((open ? "▾ " : "▸ ") + orbit.app.I18n.t("Тонкая настройка — все параметры") + (open ? orbit.app.I18n.t(" (свернуть)") : ""));
        if (fine.getParent() != null) {
            fine.getParent().revalidate();
            fine.getParent().repaint();
        }
    }

    /** Two components side by side, top-aligned, when they fit the width; otherwise one under the other. */
    static final class Columns implements java.awt.LayoutManager {
        @Override
        public void layoutContainer(java.awt.Container parent) {
            java.awt.Component a = parent.getComponent(0);
            java.awt.Component b = parent.getComponent(1);
            java.awt.Dimension pa = a.getPreferredSize();
            java.awt.Dimension pb = b.getPreferredSize();
            if (pa.width + pb.width <= parent.getWidth()) {
                a.setBounds(0, 0, pa.width, pa.height);
                b.setBounds(pa.width, 0, parent.getWidth() - pa.width, pb.height);
            } else {
                a.setBounds(0, 0, parent.getWidth(), pa.height);
                b.setBounds(0, pa.height, parent.getWidth(), pb.height);
            }
        }

        @Override
        public java.awt.Dimension preferredLayoutSize(java.awt.Container parent) {
            java.awt.Dimension pa = parent.getComponent(0).getPreferredSize();
            java.awt.Dimension pb = parent.getComponent(1).getPreferredSize();
            int width = parent.getWidth();
            boolean side = width == 0 || pa.width + pb.width <= width;
            return side ? new java.awt.Dimension(pa.width + pb.width, Math.max(pa.height, pb.height))
                    : new java.awt.Dimension(Math.max(pa.width, pb.width), pa.height + pb.height);
        }

        @Override
        public java.awt.Dimension minimumLayoutSize(java.awt.Container parent) {
            // as narrow as the wider column; as high as the columns stand now (side by side on a wide tab — counting
            // them one under the other there kept the tab «too small», so the list never got the spare height)
            java.awt.Dimension ma = parent.getComponent(0).getMinimumSize();
            java.awt.Dimension mb = parent.getComponent(1).getMinimumSize();
            return new java.awt.Dimension(Math.max(ma.width, mb.width), preferredLayoutSize(parent).height);
        }

        @Override
        public void addLayoutComponent(String name, java.awt.Component comp) {
        }

        @Override
        public void removeLayoutComponent(java.awt.Component comp) {
        }
    }

    private java.util.List<String> fallbacks() {
        java.util.List<String> out = new java.util.ArrayList<>();
        for (ItemBox b : new ItemBox[] {fallback1, fallback2}) {
            if (b.get() != null && !out.contains(b.get())) {
                out.add(b.get());
            }
        }
        return out;
    }

    private void sync() {
        sab.setEnabled(useSab.isSelected());
        sabBelow.setEnabled(useSab.isSelected());
        sabNpcShield.setEnabled(useSab.isSelected());
        rsb.setEnabled(useRsb.isSelected());
    }

    @Override
    public String title() {
        return orbit.app.I18n.t("Атака");
    }

    @Override
    public JComponent view() {
        return view;
    }

    @Override
    public void load(BotConfig c) {
        BotConfig.Loot l = c.loot();
        loaded = l;
        ammo.set(l.ammo());
        useSab.setSelected(l.sab() != null);
        sab.set(l.sab() != null ? l.sab() : "ammunition_laser_sab-50");
        Form.setFraction(sabBelow, l.sab() != null ? l.sabBelow() : 0.5);
        Form.set(sabNpcShield, l.sabNpcShieldMin());
        useRsb.setSelected(l.rsb() != null);
        rsb.set(l.rsb() != null ? l.rsb() : "ammunition_laser_rsb-75");
        groupNpcs.setSelected(l.groupNpcs());
        rocket.set(l.rocket());
        fallback1.set(l.fallback().size() > 0 ? l.fallback().get(0) : null);
        fallback2.set(l.fallback().size() > 1 ? l.fallback().get(1) : null);
        move.setSelectedIndex(l.fightMove().ordinal());
        runCircle.setSelected(l.runCircle());
        skipCrowded.setSelected(l.skipsCrowded());
        fireRockets.setSelected(l.fireRockets());
        launcher.set(l.launcher());
        fireLauncher.setSelected(l.fireLauncher());
        Form.set(ignoreFarther, l.ignoreFartherThan());
        Form.set(smartCircle, l.circleIterations());
        BotConfig.FightOptions fo = l.fight();
        avoidTrains.setSelected(fo.avoidTrains());
        dropForHigher.setSelected(c.moduleSettings("kill").path("dropForHigher").asBoolean(false));
        Form.set(rushEmpWithin, c.moduleSettings("kill").path("rushEmpWithin").asInt(BotConfig.DEFAULT_RUSH_EMP_WITHIN));
        useCloak.setSelected(c.moduleSettings("kill").path("useCloak").asBoolean(false));
        Form.set(trainPlayers, fo.trainPlayers());
        Form.set(trainRadius, fo.trainRadius());
        Form.set(ishBelow, (int) Math.round(fo.ishBelow() * 100));
        BotConfig.Spend emp = fo.empSpend();
        Form.set(empPerFight, emp.perFight());
        Form.set(empPerHour, emp.perHour());
        Form.set(empPerDay, emp.perDay());
        Form.set(empKeep, emp.keep());
        BotConfig.Spend ish = fo.ishSpend();
        Form.set(ishGap, ish.gapSeconds());
        Form.set(ishPerHour, ish.perHour());
        Form.set(ishPerDay, ish.perDay());
        Form.set(ishKeep, ish.keep());
        npcs.load(c.npcs());
        sync();
    }

    /** The chosen way of moving; unchanged — as the file had it (an older file has none). */
    private String moveName() {
        BotConfig.FightMove chosen = BotConfig.FightMove.values()[move.getSelectedIndex()];
        return loaded != null && chosen == loaded.fightMove() ? loaded.move() : chosen.name();
    }

    /** The fight options as set; {@code null} (left out of the file) while they are the usual ones and the file had none. */
    private BotConfig.FightOptions fightOptions() {
        BotConfig.Spend emp = new BotConfig.Spend(Form.intOf(empPerFight), BotConfig.Spend.EMP.gapSeconds(),
                Form.intOf(empPerHour), Form.intOf(empPerDay), Form.intOf(empKeep));
        BotConfig.Spend ish = new BotConfig.Spend(BotConfig.Spend.ISH.perFight(), Form.intOf(ishGap),
                Form.intOf(ishPerHour), Form.intOf(ishPerDay), Form.intOf(ishKeep));
        BotConfig.FightOptions o = new BotConfig.FightOptions(Form.intOf(ishBelow) / 100.0, avoidTrains.isSelected(),
                Form.intOf(trainPlayers), Form.intOf(trainRadius), emp.equals(BotConfig.Spend.EMP) ? null : emp,
                ish.equals(BotConfig.Spend.ISH) ? null : ish);
        return o.equals(BotConfig.FightOptions.DEFAULT) && (loaded == null || loaded.options() == null) ? null : o;
    }

    @Override
    public BotConfig apply(BotConfig c) {
        if (table.isEditing()) {
            table.getCellEditor().stopCellEditing();
        }
        BotConfig.Loot l = new BotConfig.Loot(ammo.get(), useSab.isSelected() ? sab.get() : null,
                useSab.isSelected() ? Form.fraction(sabBelow) : loaded.sabBelow(), Form.intOf(sabNpcShield),
                useRsb.isSelected() ? rsb.get() : null, groupNpcs.isSelected(), Form.intOf(ignoreFarther), rocket.get(),
                fireRockets.isSelected(), move.getSelectedIndex() == BotConfig.FightMove.CIRCLE.ordinal(), fallbacks(),
                launcher.get(), fireLauncher.isSelected(), moveName(),
                runCircle.isSelected() ? Boolean.TRUE : loaded != null && loaded.runCircle() ? Boolean.FALSE : null,
                skipCrowded.isSelected() ? Boolean.TRUE : loaded != null && loaded.skipCrowded() != null ? Boolean.FALSE : null,
                // unchanged from the usual one and not in the file: kept out of it
                loaded != null && loaded.smartCircle() == null && Form.intOf(smartCircle) == BotConfig.Loot.SMART_CIRCLE
                        ? null : Integer.valueOf(Form.intOf(smartCircle)),
                fightOptions());
        Map<String, BotConfig.NpcRule> list = new TreeMap<>(npcs.get());
        com.fasterxml.jackson.databind.node.ObjectNode k = c.moduleSettings("kill");
        BotConfig out = c.withLoot(l).withNpcs(list);
        boolean rushSet = Form.intOf(rushEmpWithin) != BotConfig.DEFAULT_RUSH_EMP_WITHIN || k.has("rushEmpWithin");
        boolean cloakSet = useCloak.isSelected() || k.has("useCloak");
        if (!dropForHigher.isSelected() && !k.has("dropForHigher") && !rushSet && !cloakSet) {
            return out; // off and never set: the config stays as it was
        }
        if (dropForHigher.isSelected() || k.has("dropForHigher")) {
            k.put("dropForHigher", dropForHigher.isSelected());
        }
        if (rushSet) {
            k.put("rushEmpWithin", Form.intOf(rushEmpWithin));
        }
        if (cloakSet) {
            k.put("useCloak", useCloak.isSelected());
        }
        return out.withModuleSettings("kill", k);
    }
}
