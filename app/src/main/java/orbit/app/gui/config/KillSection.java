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
    private final JCheckBox useSab = new JCheckBox(orbit.app.I18n.t("SAB when own shield is below"));
    private final ItemBox sab = new ItemBox(ItemCatalog.LASERS, false);
    private final JSpinner sabBelow = Form.percent();
    private final JSpinner sabNpcShield = Form.number(0, 10_000_000, 1000);
    private final JCheckBox useRsb = new JCheckBox(orbit.app.I18n.t("RSB when ready"));
    private final ItemBox rsb = new ItemBox(ItemCatalog.LASERS, false);
    private final JCheckBox groupNpcs = new JCheckBox(orbit.app.I18n.t("Attack neighbouring NPCs in a row"));
    static final java.util.List<ItemCatalog.Item> ROCKET_CHOICES;

    static {
        java.util.List<ItemCatalog.Item> r = new java.util.ArrayList<>();
        r.add(new ItemCatalog.Item(BotConfig.Loot.NO_ROCKETS, orbit.app.I18n.t("No rockets")));
        r.addAll(ItemCatalog.ROCKETS);
        ROCKET_CHOICES = java.util.List.copyOf(r);
        java.util.List<ItemCatalog.Item> l = new java.util.ArrayList<>();
        l.add(new ItemCatalog.Item(BotConfig.Loot.NO_ROCKETS, orbit.app.I18n.t("No rockets")));
        l.addAll(ItemCatalog.LAUNCHER);
        LAUNCHER_CHOICES = java.util.List.copyOf(l);
    }

    static final java.util.List<ItemCatalog.Item> LAUNCHER_CHOICES;
    private final ItemBox launcher = new ItemBox(LAUNCHER_CHOICES, true);
    private final JCheckBox fireLauncher = new JCheckBox(orbit.app.I18n.t("Salvo by hand (no rocket launcher CPU)"));

    private final ItemBox rocket = new ItemBox(ROCKET_CHOICES, true);
    private final ItemBox fallback1 = new ItemBox(ItemCatalog.LASERS, true);
    private final ItemBox fallback2 = new ItemBox(ItemCatalog.LASERS, true);
    private final JCheckBox runCircle = new JCheckBox(orbit.app.I18n.t("Chase a target being finished off in the run configuration"));
    private final JCheckBox skipCrowded = new JCheckBox(orbit.app.I18n.t("Do not target inside a crowd of NPCs"));
    private final javax.swing.JComboBox<String> move = new javax.swing.JComboBox<>(
            java.util.Arrays.stream(BotConfig.FightMove.values()).map(m -> orbit.app.I18n.t(m.label)).toArray(String[]::new));
    private final JCheckBox fireRockets = new JCheckBox(orbit.app.I18n.t("Fire rockets myself (without the rocket CPU)"));
    private final JSpinner ignoreFarther = Form.number(0, 50_000, 500);
    private final JSpinner smartCircle = Form.number(0, 20, 1);
    private final JCheckBox avoidTrains = new JCheckBox(orbit.app.I18n.t("Do not take a target where other players have gathered"));
    private final JCheckBox dropForHigher = new JCheckBox(orbit.app.I18n.t("Drop everything for a higher-priority target"));
    private final JCheckBox offendersBackOff = new JCheckBox(orbit.app.I18n.t("Offenders: back out straight away from him and go straight back to work"));
    private final JCheckBox offendersThrough = new JCheckBox(orbit.app.I18n.t("Offenders: fly to the targets through their circles"));
    private final JCheckBox offendersInSight = new JCheckBox(orbit.app.I18n.t("Offenders: only those in sight, where they are now"));
    private final JSpinner trainPlayers = Form.number(2, 20, 1);
    private final JSpinner rushEmpWithin = Form.number(0, 10_000, 100);
    private final JCheckBox useCloak = new JCheckBox(orbit.app.I18n.t("Invisibility (CL04K) while not in combat"));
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
        table.getTableHeader().setToolTipText(orbit.app.I18n.t("Priority: lower — earlier. Radius — the one the bot hits from now: its ")
                + orbit.app.I18n.t("the bot tunes it itself (farther if the target hits the ship); your own number is the starting point. Maps: «3-6, 2-6» or «all»."));

        JTextField search = new JTextField(16);
        search.putClientProperty("JTextField.placeholderText", orbit.app.I18n.t("NPC search"));
        TableRowSorter<NpcTable> sorter = new TableRowSorter<>(npcs);
        table.setRowSorter(sorter);
        search.getDocument().addDocumentListener(DocumentChange.of(() -> {
            String t = search.getText().strip();
            sorter.setRowFilter(t.isEmpty() ? null : RowFilter.regexFilter("(?iu)" + java.util.regex.Pattern.quote(t), 0));
        }));
        JButton add = new JButton(orbit.app.I18n.t("Add"));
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
            NpcPicker.Pick pick = NpcPicker.pick(table, orbit.app.I18n.t("Add NPC"), names, null, true, NpcPicker.byMap(current));
            String name = pick == null ? null : pick.item();
            if (name != null && !name.isBlank()) {
                // chosen through a map's filter: the rule is for that map
                int row = table.convertRowIndexToView(npcs.add(name.strip(), pick.map()));
                table.setRowSelectionInterval(row, row);
                table.scrollRectToVisible(table.getCellRect(row, 0, true));
            }
        });
        JButton remove = new JButton(orbit.app.I18n.t("Delete"));
        remove.addActionListener(e -> {
            int[] sel = table.getSelectedRows();
            for (int i = 0; i < sel.length; i++) {
                sel[i] = table.convertRowIndexToModel(sel[i]);
            }
            npcs.remove(sel);
        });
        // the list takes all the height the settings leave; it scrolls by itself, the tab does not
        javax.swing.JLabel title = new javax.swing.JLabel(orbit.app.I18n.t("NPC list"));
        title.setFont(title.getFont().deriveFont(java.awt.Font.BOLD));
        javax.swing.JLabel help = new javax.swing.JLabel("ⓘ");
        help.setForeground(java.awt.Color.GRAY);
        help.setToolTipText(orbit.app.I18n.t("<html>Priority: smaller — earlier (−100 first). Maps: «all» — everywhere.<br>")
                + orbit.app.I18n.t("Radius 0 — the tested one for this NPC (Streuner 450, Boss Kristallon 615…), not in the list — 560.<br>")
                + orbit.app.I18n.t("«General» ammo — as chosen above.<br>Flags — click a cell, checkboxes from the list.</html>"));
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
        fireRockets.setToolTipText(orbit.app.I18n.t("With the rocket CPU the bot only keeps the type; the type per NPC is in the list"));
        fireLauncher.setToolTipText(orbit.app.I18n.t("With the rocket launcher CPU (RLLB-X) it fires by itself; the bot keeps the rocket type"));
        move.setToolTipText(orbit.app.I18n.t("<html>Auto — by NPC speed: fast — circle, slow — keep distance,<br>")
                + orbit.app.I18n.t("stationary (Invoke, Behemoth) — stand at a safe point. Cubes — circle.<br>")
                + orbit.app.I18n.t("In all modes: away from other NPCs (more from those hitting us), enemies, stations,<br>")
                + orbit.app.I18n.t("mines and forbidden zones. An NPC's own movement is in the table, the «Movement» column.</html>"));
        offendersBackOff.setToolTipText(orbit.app.gui.Theme.wrapped(orbit.app.I18n.t("Needs «Keep away from those who shot or killed» (Safety). In an offender's circle: straight away from him (along the map's edge when that way runs into it), and out of it straight back to work — as at the behemoth's wait point. Off — the nearest point beyond all circles, as before."), 420));
        offendersInSight.setToolTipText(orbit.app.gui.Theme.wrapped(orbit.app.I18n.t("As at the behemoth's wait point: only the offenders the ship sees now count, by where they are now; one who flew out of sight leaves no circle behind. Off — his circle stays 20 s where he was seen last, as before."), 420));
        offendersThrough.setToolTipText(orbit.app.gui.Theme.wrapped(orbit.app.I18n.t("Targets in an offender's circle are taken and flown to straight through it; while a target is fought the ship stays in it. Repair and fleeing stay as set; other companies' stations are still kept off. Off — as before."), 420));
        dropForHigher.setToolTipText(orbit.app.I18n.t("<html>The locator found a higher-priority target (smaller number in the «Priority» column)")
                + orbit.app.I18n.t("<br>or it showed up nearby — the fight is dropped at once, even if the current target is nearly dead or shooting")
                + orbit.app.I18n.t("<br>into the ship, and the bot flies to it. Off — drops it only if the current one isn't shooting and isn't nearly dead.</html>"));
        avoidTrains.setToolTipText(orbit.app.I18n.t("<html>Don't take a target where other players have gathered:<br>")
                + orbit.app.I18n.t("this many players outside our group within this radius of the target</html>"));
        ishBelow.setToolTipText(orbit.app.I18n.t("ISH-01 at NPC with the USE_ISH flag when ship HP is below this"));
        smartCircle.setToolTipText(orbit.app.I18n.t("<html>How many points forward and back along the circle to compare to switch side ")
                + orbit.app.I18n.t("circling<br>(usually 3–5; 0 — never switch sides)</html>"));
        skipCrowded.setToolTipText(orbit.app.I18n.t("<html>Skip a target with two or more other NPC nearby that attack on their own<br>")
                + orbit.app.I18n.t("or are already attacking us. Off — take it (in a crowd the bot circles away from others).</html>"));
        groupNpcs.setToolTipText(orbit.app.I18n.t("Finish nearby NPC first instead of flying to distant ones"));
        runCircle.setToolTipText(orbit.app.I18n.t("Target under 25% HP and farther than two radii — chase in the run configuration; fight in the attack configuration"));
        // the settings in two top-aligned columns: ammunition | rockets and targets; one under the other when narrow
        JComponent ammoColumn = new Form()
                .section(orbit.app.I18n.t("Ammo"))
                .row(orbit.app.I18n.t("Spare"), Form.inline(fallback1, fallback2))
                .row("", Form.inline(useSab, sabBelow, new javax.swing.JLabel("%")))
                .row(orbit.app.I18n.t("SAB ammo"), sab)
                .row(orbit.app.I18n.t("NPC shield from"), sabNpcShield)
                .row("", useRsb)
                .row(orbit.app.I18n.t("RSB ammo"), rsb)
                .build(false);
        JComponent otherColumn = new Form()
                .section(orbit.app.I18n.t("Rockets"))
                .row("", fireRockets)
                .row("", fireLauncher)
                .section(orbit.app.I18n.t("Targets"))
                .row("", runCircle)
                .row("", skipCrowded)
                .row("", groupNpcs)
                .row(orbit.app.I18n.t("Do not see further than"), ignoreFarther)
                .row(orbit.app.I18n.t("Look ahead while circling"), smartCircle)
                .row("", dropForHigher)
                .row("", offendersBackOff)
                .row("", offendersThrough)
                .row("", offendersInSight)
                .row("", useCloak)
                .row("", avoidTrains)
                .row(orbit.app.I18n.t("«Gathered»: players from"), Form.inline(trainPlayers, new javax.swing.JLabel(orbit.app.I18n.t("within radius")), trainRadius))
                .row(orbit.app.I18n.t("ISH-01 at HP below"), Form.inline(ishBelow, new javax.swing.JLabel("%")))
                .row(orbit.app.I18n.t("«Push through»: EMP-01 when the target is closer than"), rushEmpWithin)
                .section(orbit.app.I18n.t("EMP-01 and ISH-01 usage (0 — no limit)"))
                .row(orbit.app.I18n.t("EMP-01 per fight"), Form.inline(empPerFight, new javax.swing.JLabel(orbit.app.I18n.t("per hour")), empPerHour,
                        new javax.swing.JLabel(orbit.app.I18n.t("per day")), empPerDay))
                .row(orbit.app.I18n.t("EMP-01 stock"), Form.inline(empKeep, new javax.swing.JLabel(orbit.app.I18n.t("pcs untouched"))))
                .row(orbit.app.I18n.t("ISH-01 pause"), Form.inline(ishGap, new javax.swing.JLabel(orbit.app.I18n.t("s, per hour")), ishPerHour,
                        new javax.swing.JLabel(orbit.app.I18n.t("per day")), ishPerDay))
                .row(orbit.app.I18n.t("ISH-01 stock"), Form.inline(ishKeep, new javax.swing.JLabel(orbit.app.I18n.t("pcs untouched"))))
                .build(false);
        JPanel settings = new JPanel(new Columns());
        settings.add(ammoColumn);
        settings.add(otherColumn);
        // two levels: what everyone sets on top, the rest under «Fine settings»
        JComponent simple = new Form()
                .row(orbit.app.I18n.t("Ammo"), ammo)
                .row(orbit.app.I18n.t("Rockets"), rocket)
                .row(orbit.app.I18n.t("Rocket launcher"), launcher)
                .row(orbit.app.I18n.t("In combat"), move)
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
        fineToggle.setText((open ? "▾ " : "▸ ") + orbit.app.I18n.t("Fine settings — all parameters") + (open ? orbit.app.I18n.t(" (collapse)") : ""));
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
        return orbit.app.I18n.t("Attack");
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
        offendersBackOff.setSelected(c.moduleSettings("kill").path("offendersBackOff").asBoolean(false));
        offendersThrough.setSelected(c.moduleSettings("kill").path("offendersThrough").asBoolean(false));
        offendersInSight.setSelected(c.moduleSettings("kill").path("offendersInSight").asBoolean(false));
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
        boolean backOffSet = offendersBackOff.isSelected() || k.has("offendersBackOff");
        boolean throughSet = offendersThrough.isSelected() || k.has("offendersThrough");
        boolean inSightSet = offendersInSight.isSelected() || k.has("offendersInSight");
        if (!dropForHigher.isSelected() && !k.has("dropForHigher") && !rushSet && !cloakSet && !backOffSet && !throughSet
                && !inSightSet) {
            return out; // off and never set: the config stays as it was
        }
        if (backOffSet) {
            k.put("offendersBackOff", offendersBackOff.isSelected());
        }
        if (throughSet) {
            k.put("offendersThrough", offendersThrough.isSelected());
        }
        if (inSightSet) {
            k.put("offendersInSight", offendersInSight.isSelected());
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
