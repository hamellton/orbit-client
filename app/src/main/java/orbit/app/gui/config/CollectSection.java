package orbit.app.gui.config;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.table.AbstractTableModel;
import orbit.config.BotConfig;

/** The Collect section (COLLECTOR): which boxes to pick up. */
final class CollectSection implements Section {

    /** The invisibility of any config ({@code modules.cloak}, the bot's CloakSettings): on, and where a new cloak comes from. */
    static final String[] CLOAK_SOURCES = {"none", "buy", "craft"};
    /** Translated anew after a change of the window's language; the same object within one language. */
    static String[] CLOAK_SOURCE_NAMES() {
        return orbit.world.I18n.cached("orbit/app/gui/config/CollectSection.java#CLOAK_SOURCE_NAMES", () -> new String[] {
                orbit.app.I18n.t("Do not get one, only turn it on"),
                orbit.app.I18n.t("Buy CL04K-XS in the shop (at its current price)"),
                orbit.app.I18n.t("Craft a CL04K-CPU and fit it at the nearest base (x-1 or x-8)")});
    }
    private final javax.swing.JCheckBox cloakOn = new javax.swing.JCheckBox(orbit.app.I18n.t("Invisibility (CL04K) all the time except in combat"));
    private final javax.swing.JComboBox<String> cloakSource = new javax.swing.JComboBox<>(CLOAK_SOURCE_NAMES());
    private final JSpinner radius = Form.number(0, 10_000, 50);
    private final JCheckBox stayAway = new JCheckBox(orbit.app.I18n.t("Do not collect near enemies"));
    private final JCheckBox ignoreContested = new JCheckBox(orbit.app.I18n.t("Skip boxes taken by others"));
    private final Boxes boxes = new Boxes();
    private final JTable table = new JTable(boxes);
    private final JComponent view;
    static final String[] CARGO = {BotConfig.Collect.CARGO_NONE, BotConfig.Collect.CARGO_STOP, BotConfig.Collect.CARGO_BASE,
            BotConfig.Collect.CARGO_PET};
    /** Translated anew after a change of the window's language; the same object within one language. */
    static String[] CARGO_NAMES() {
        return orbit.world.I18n.cached("orbit/app/gui/config/CollectSection.java#CARGO_NAMES", () -> new String[] {orbit.app.I18n.t("Do nothing"), orbit.app.I18n.t("Stop collecting cargo"), orbit.app.I18n.t("Sell at base"),
            orbit.app.I18n.t("Sell via PET (trade module)")});
    }
    /** The ores the trade window buys, in the game's numbers, with their names. */
    static final int[] ORES = {0, 1, 2, 4, 5, 6, 7, 28};
    /** Translated anew after a change of the window's language; the same object within one language. */
    static String[] ORE_NAMES() {
        return orbit.world.I18n.cached("orbit/app/gui/config/CollectSection.java#ORE_NAMES", () -> new String[] {orbit.app.I18n.t("Prometium"), orbit.app.I18n.t("Endurium"), orbit.app.I18n.t("Terbium"), orbit.app.I18n.t("Prometid"), orbit.app.I18n.t("Duranium"), orbit.app.I18n.t("Promerium"), orbit.app.I18n.t("Seprom"),
            orbit.app.I18n.t("Osmium")});
    }
    private final javax.swing.JComboBox<String> cargo = new javax.swing.JComboBox<>(CARGO_NAMES());
    private final JSpinner cargoFullAt = Form.number(0, 100_000, 50);
    private final JCheckBox[] sell = new JCheckBox[ORES.length];
    /** Booty keys whose chest is collected while the account has such a key, with a reserve and a limit. */
    private final Keys keys = new Keys();
    private final JTable keyTable = new JTable(keys);

    CollectSection() {
        table.setAutoCreateRowSorter(true);
        table.setFillsViewportHeight(true);
        JButton add = new JButton(orbit.app.I18n.t("Add"));
        add.addActionListener(e -> {
            // the known boxes not in the list yet, or any other type typed in
            javax.swing.JComboBox<String> pick = new javax.swing.JComboBox<>();
            pick.setEditable(true);
            for (orbit.config.BoxCatalog.Box b : orbit.config.BoxCatalog.all()) {
                if (b.collectable() && !boxes.has(b.type())) {
                    pick.addItem(label(b));
                }
            }
            int ok = JOptionPane.showConfirmDialog(table, new Object[] {orbit.app.I18n.t("Box from the list or your own type (e.g. BONUS_BOX):"), pick},
                    orbit.app.I18n.t("Add box"), JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            Object chosen = pick.getEditor().getItem();
            if (ok == JOptionPane.OK_OPTION && chosen != null && !String.valueOf(chosen).isBlank()) {
                String type = String.valueOf(chosen).strip();
                int dash = type.indexOf(" — ");
                boxes.add(dash > 0 ? type.substring(0, dash) : type);
            }
        });
        JButton remove = new JButton(orbit.app.I18n.t("Delete"));
        remove.addActionListener(e -> {
            int r = table.getSelectedRow();
            if (r >= 0) {
                boxes.remove(table.convertRowIndexToModel(r));
            }
        });
        JScrollPane scroll = new JScrollPane(table);
        scroll.setPreferredSize(new java.awt.Dimension(600, 300));
        scroll.setMinimumSize(new java.awt.Dimension(240, 140));
        for (int i = 0; i < ORES.length; i++) {
            sell[i] = new JCheckBox(ORE_NAMES()[i]);
        }
        keyTable.setFillsViewportHeight(true);
        JScrollPane keyScroll = new JScrollPane(keyTable);
        keyScroll.setPreferredSize(new java.awt.Dimension(600, 180));
        keyScroll.setMinimumSize(new java.awt.Dimension(240, 100));
        cargo.addActionListener(e -> syncCargo());
        cargo.setToolTipText(orbit.app.I18n.t("Cargo is taken by ore and resources (except xenomit); bonus and booty boxes are not"));
        cloakOn.setToolTipText(orbit.app.I18n.t("In any module: the cloak is turned on while the ship does not fight; its own attack takes it off"));
        cloakSource.setToolTipText(orbit.app.I18n.t("Where a new cloak comes from when the charges are spent"));
        cloakOn.addActionListener(e -> cloakSource.setEnabled(cloakOn.isSelected()));
        view = new Form()
                .section(orbit.app.I18n.t("Collecting"))
                .row(orbit.app.I18n.t("Collect within radius"), radius)
                .row("", stayAway)
                .row("", ignoreContested)
                .section(orbit.app.I18n.t("Invisibility"))
                .row("", cloakOn)
                .row(orbit.app.I18n.t("When it runs out"), cloakSource)
                .note(orbit.app.I18n.t("The purchase keeps the uridium reserve of the «Buying» tab. The kill and behemoth modules' own invisibility comes first."))
                .section(orbit.app.I18n.t("Full hold"))
                .row(orbit.app.I18n.t("When the cargo is full"), cargo)
                .row(orbit.app.I18n.t("Full when free space ≤"), cargoFullAt)
                .row(orbit.app.I18n.t("Sell"), Form.inline(sell))
                .note(orbit.app.I18n.t("Nothing to sell — the bot just stops taking cargo. Promerium, seprom and osmium are usually kept for upgrades. ")
                        + orbit.app.I18n.t("Prices via the pet are 30% higher."))
                .section(orbit.app.I18n.t("Chests by keys"))
                .note(orbit.app.I18n.t("A checked key turns on collecting its chest while keys last, and turns it off when they run out ")
                        + orbit.app.I18n.t("(a common booty key manager). Green keys — the yellow chest PIRATE_BOOTY_GOLD. ")
                        + orbit.app.I18n.t("Reserve — how many keys to keep; «spend» — no more than this many per session (0 — no limit)."))
                .wide(keyScroll, false)
                .section(orbit.app.I18n.t("Boxes"))
                .note(orbit.app.I18n.t("Wait — how long to stay on a box before collecting."))
                .wide(Form.inline(add, remove), false)
                .wide(scroll, true)
                .build(true);
    }

    @Override
    public String title() {
        return orbit.app.I18n.t("Collecting");
    }

    @Override
    public JComponent view() {
        return view;
    }

    @Override
    public void load(BotConfig c) {
        com.fasterxml.jackson.databind.JsonNode cl = c.modules().get("cloak");
        cloakOn.setSelected(cl != null && cl.path("on").asBoolean(false));
        String src = cl == null ? "none" : cl.path("source").asText("none");
        int k = java.util.Arrays.asList(CLOAK_SOURCES).indexOf(src);
        cloakSource.setSelectedIndex(Math.max(0, k));
        cloakSource.setEnabled(cloakOn.isSelected());
        Form.set(radius, c.collect().radius());
        stayAway.setSelected(c.collect().stayAwayFromEnemies());
        ignoreContested.setSelected(c.collect().ignoreContested());
        boxes.load(c.collect().boxes());
        int ci = java.util.Arrays.asList(CARGO).indexOf(c.collect().cargo());
        cargo.setSelectedIndex(Math.max(0, ci));
        Form.set(cargoFullAt, c.collect().cargoFullAt());
        for (int i = 0; i < ORES.length; i++) {
            sell[i].setSelected(c.collect().sellOres().contains(ORES[i]));
        }
        keys.load(c.collect());
        syncCargo();
    }

    private void syncCargo() {
        boolean selling = cargo.getSelectedIndex() >= 2;
        for (JCheckBox b : sell) {
            b.setEnabled(selling);
        }
        cargoFullAt.setEnabled(cargo.getSelectedIndex() >= 1);
    }

    @Override
    public BotConfig apply(BotConfig c) {
        if (table.isEditing()) {
            table.getCellEditor().stopCellEditing();
        }
        List<Integer> ores = new ArrayList<>();
        for (int i = 0; i < ORES.length; i++) {
            if (sell[i].isSelected()) {
                ores.add(ORES[i]);
            }
        }
        if (keyTable.isEditing()) {
            keyTable.getCellEditor().stopCellEditing();
        }
        BotConfig out = c.withCollect(new BotConfig.Collect(boxes.get(), Form.intOf(radius), stayAway.isSelected(),
                ignoreContested.isSelected(), CARGO[cargo.getSelectedIndex()], Form.intOf(cargoFullAt), ores,
                keys.watched(), keys.limits()));
        if (cloakOn.isSelected() || c.modules().containsKey("cloak")) {
            com.fasterxml.jackson.databind.node.ObjectNode cl = c.moduleSettings("cloak");
            cl.put("on", cloakOn.isSelected());
            cl.put("source", CLOAK_SOURCES[Math.max(0, cloakSource.getSelectedIndex())]);
            out = out.withModuleSettings("cloak", cl);
        }
        return out;
    }

    /** The type, its Russian name with colour and its collect time (e.g. PIRATE_BOOTY, 5500 ms) for the picker. */
    static String label(orbit.config.BoxCatalog.Box b) {
        return b.type() + " — " + orbit.app.I18n.t(b.name()) + (b.waitMs() > 0 ? ", " + b.waitMs() + orbit.app.I18n.t(" ms") : "");
    }

    /** One row a booty key: its name, its chest, watched, reserve, the session's limit. */
    static final class Keys extends AbstractTableModel {

        /** Translated anew after a change of the window's language; the same object within one language. */
        private static String[] COLUMNS() {
            return orbit.world.I18n.cached("orbit/app/gui/config/CollectSection.java#COLUMNS", () -> new String[] {orbit.app.I18n.t("Keys"), orbit.app.I18n.t("Chest"), orbit.app.I18n.t("Take"), orbit.app.I18n.t("Keep in reserve"), orbit.app.I18n.t("Spend per session")});
        }
        private final List<orbit.config.BoxCatalog.BootyKey> list = orbit.config.BoxCatalog.bootyKeys();
        private final boolean[] on = new boolean[list.size()];
        private final int[] keep = new int[list.size()];
        private final int[] spend = new int[list.size()];

        void load(BotConfig.Collect k) {
            for (int i = 0; i < list.size(); i++) {
                String name = list.get(i).name();
                BotConfig.KeyLimit l = k.keyLimits().getOrDefault(name, BotConfig.KeyLimit.NONE);
                on[i] = k.bootyKeys().contains(name);
                keep[i] = l.keep();
                spend[i] = l.spend();
            }
            fireTableDataChanged();
        }

        List<String> watched() {
            List<String> out = new ArrayList<>();
            for (int i = 0; i < list.size(); i++) {
                if (on[i]) {
                    out.add(list.get(i).name());
                }
            }
            return out;
        }

        Map<String, BotConfig.KeyLimit> limits() {
            Map<String, BotConfig.KeyLimit> out = new LinkedHashMap<>();
            for (int i = 0; i < list.size(); i++) {
                if (keep[i] > 0 || spend[i] > 0) {
                    out.put(list.get(i).name(), new BotConfig.KeyLimit(keep[i], spend[i]));
                }
            }
            return out;
        }

        @Override
        public int getRowCount() {
            return list.size();
        }

        @Override
        public int getColumnCount() {
            return COLUMNS().length;
        }

        @Override
        public String getColumnName(int c) {
            return COLUMNS()[c];
        }

        @Override
        public Class<?> getColumnClass(int c) {
            return c <= 1 ? String.class : c == 2 ? Boolean.class : Integer.class;
        }

        @Override
        public boolean isCellEditable(int r, int c) {
            return c >= 2;
        }

        @Override
        public Object getValueAt(int r, int c) {
            orbit.config.BoxCatalog.BootyKey k = list.get(r);
            return switch (c) {
                case 0 -> k.title();
                case 1 -> {
                    orbit.config.BoxCatalog.Box b = orbit.config.BoxCatalog.of(k.box());
                    yield b == null ? k.box() : orbit.app.I18n.t(b.name());
                }
                case 2 -> on[r];
                case 3 -> keep[r];
                default -> spend[r];
            };
        }

        @Override
        public void setValueAt(Object v, int r, int c) {
            switch (c) {
                case 2 -> on[r] = Boolean.TRUE.equals(v);
                case 3 -> keep[r] = Math.max(0, v instanceof Integer i ? i : 0);
                case 4 -> spend[r] = Math.max(0, v instanceof Integer i ? i : 0);
                default -> {
                    return;
                }
            }
            fireTableCellUpdated(r, c);
        }
    }

    /** Rows {type, collect, wait, priority}; shown with the box's name after its type. */
    private static final class Boxes extends AbstractTableModel {

        /** Translated anew after a change of the window's language; the same object within one language. */
        private static String[] COLUMNS() {
            return orbit.world.I18n.cached("orbit/app/gui/config/CollectSection.java#COLUMNS#2", () -> new String[] {orbit.app.I18n.t("Box"), orbit.app.I18n.t("Name"), orbit.app.I18n.t("Collect"), orbit.app.I18n.t("Wait, ms"), orbit.app.I18n.t("Priority")});
        }
        private final List<Object[]> rows = new ArrayList<>();

        void load(Map<String, BotConfig.BoxRule> m) {
            rows.clear();
            m.forEach((k, v) -> rows.add(new Object[] {k, v.collect(), v.waitMs(), v.priority()}));
            fireTableDataChanged();
        }

        Map<String, BotConfig.BoxRule> get() {
            Map<String, BotConfig.BoxRule> out = new LinkedHashMap<>();
            for (Object[] r : rows) {
                String name = String.valueOf(r[0]).strip();
                if (!name.isEmpty()) {
                    out.put(name, new BotConfig.BoxRule((Boolean) r[1], Math.max(0, (Integer) r[2]), (Integer) r[3]));
                }
            }
            return out;
        }

        /** A new box: collected, with the wait profiles usually set for it (palladium 750 ms, booty 5 500 ms). */
        void add(String type) {
            if (has(type)) {
                return;
            }
            rows.add(new Object[] {type, orbit.config.BoxCatalog.collectable(type), orbit.config.BoxCatalog.waitMs(type), 0});
            fireTableRowsInserted(rows.size() - 1, rows.size() - 1);
        }

        boolean has(String type) {
            return rows.stream().anyMatch(r -> type.equals(r[0]));
        }

        void remove(int r) {
            rows.remove(r);
            fireTableRowsDeleted(r, r);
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
        public String getColumnName(int c) {
            return COLUMNS()[c];
        }

        @Override
        public Class<?> getColumnClass(int c) {
            return c <= 1 ? String.class : c == 2 ? Boolean.class : Integer.class;
        }

        @Override
        public boolean isCellEditable(int r, int c) {
            return c != 1;
        }

        @Override
        public Object getValueAt(int r, int c) {
            if (c == 1) {
                String type = String.valueOf(rows.get(r)[0]);
                orbit.config.BoxCatalog.Box b = orbit.config.BoxCatalog.of(type);
                return b == null ? orbit.app.I18n.t(orbit.config.LootNames.of(type)) : b.collectable() ? orbit.app.I18n.t(b.name())
                        : orbit.app.I18n.t(b.name()) + orbit.app.I18n.t(" — not collected");
            }
            return rows.get(r)[c == 0 ? 0 : c - 1];
        }

        @Override
        public void setValueAt(Object v, int r, int c) {
            if (c == 1) {
                return;
            }
            rows.get(r)[c == 0 ? 0 : c - 1] = v;
            fireTableCellUpdated(r, c);
        }
    }
}
