package orbit.app.gui.config;

import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JSpinner;
import orbit.config.BotConfig;

/**
 * Quests — the QUESTS module's own part (plan 5b.9), shown only with that module: which quest types the bot takes at
 * the home base's quest giver, what kinds of conditions it does, the pet's locator, quests by number and how often it
 * looks at the giver again ({@code modules.quests}: {@code types}, {@code do}, {@code locator}, {@code first},
 * {@code skip}, {@code cancel}, {@code revisitMinutes}). The passes, quests alongside and the crafting for quests are
 * {@link SeasonSection}'s (the two were mixed in one tab before).
 */
final class QuestsSection implements Section {

    private static final String KEY = BotConfig.Module.QUESTS.key();
    /** Types by setting key; the first four are on by default (user's choice, 2026-11-12). */
    static final Map<String, String> TYPES = new LinkedHashMap<>();
    /** Condition kinds by setting key, all on by default. */
    static final Map<String, String> KINDS = new LinkedHashMap<>();

    static {
        TYPES.put("DAILY", orbit.app.I18n.t("Daily"));
        TYPES.put("WEEKLY", orbit.app.I18n.t("Weekly"));
        TYPES.put("EVENT", orbit.app.I18n.t("Event"));
        TYPES.put("MISSION", orbit.app.I18n.t("Missions (chains)"));
        TYPES.put("CHALLENGE", orbit.app.I18n.t("Trials"));
        KINDS.put("KILL", orbit.app.I18n.t("Kill NPC"));
        KINDS.put("DAMAGE", orbit.app.I18n.t("Damage to NPC"));
        KINDS.put("SALVAGE", orbit.app.I18n.t("Pick up cargo from killed NPC (and Season Pass cargo boxes)"));
        KINDS.put("BOX", orbit.app.I18n.t("Collect bonus boxes"));
        KINDS.put("ORE", orbit.app.I18n.t("Collect ore"));
        KINDS.put("SELL", orbit.app.I18n.t("Sell ore"));
        KINDS.put("MAP", orbit.app.I18n.t("Visit the map, reach the point"));
    }

    static final List<String> DEFAULT_TYPES = List.of("DAILY", "WEEKLY", "EVENT", "MISSION");
    /** This part's keys in {@code modules.quests}. */
    static final List<String> OWN = List.of("types", "do", "revisitMinutes", "locator", "first", "skip", "cancel");

    private final Map<String, JCheckBox> types = new LinkedHashMap<>();
    private final Map<String, JCheckBox> kinds = new LinkedHashMap<>();
    private final JSpinner revisit = Form.number(30, 1_440, 10);
    private final JCheckBox locator = new JCheckBox(orbit.app.I18n.t("Search for quest NPCs with the pet's locator"));
    private final Marks marks = new Marks();
    private final javax.swing.JTable table = new javax.swing.JTable(marks);
    private final JComponent view;

    QuestsSection() {
        Form f = new Form().section(orbit.app.I18n.t("Which quests to take"));
        TYPES.forEach((k, label) -> {
            JCheckBox b = new JCheckBox(label);
            types.put(k, b);
            f.row("", b);
        });
        f.note(orbit.app.I18n.t("Quests are taken from the quest giver of your base (x-8, else x-1). Missions — while there are free slots,")
                + orbit.app.I18n.t(" daily and weekly ones take no slots."));
        f.section(orbit.app.I18n.t("What to do with quests"));
        KINDS.forEach((k, label) -> {
            JCheckBox b = new JCheckBox(label);
            kinds.put(k, b);
            f.row("", b);
        });
        f.note(orbit.app.I18n.t("Only quests whose conditions the bot can all do are taken. Never does: kill players or damage to")
                + orbit.app.I18n.t(" it, pass the gates. NPC — on the nearest map where they were seen; ammo, safety and boxes — from")
                + orbit.app.I18n.t(" of this config."));
        f.row("", locator);
        f.note(orbit.app.I18n.t("While the bot fights quest NPC, the PET is in «Enemy locator» mode on that NPC, and the bot flies where")
                + orbit.app.I18n.t(" it shows. Then the pet returns to the mode from the «Pet» section. The pet must be there")
                + orbit.app.I18n.t(" is on; selling through the trade module and kamikaze matter more than the locator."));
        f.note(orbit.app.I18n.t("The bot does Season Pass, Battle Pass and Galaxy Trek missions like normal quests — no need to take them.")
                + orbit.app.I18n.t(" Pass rewards and crafting for quests — section «Season and quests»."));
        f.section(orbit.app.I18n.t("Quests by number"));
        f.note(orbit.app.I18n.t("All quests the bot has seen at the quest giver or taken (local/quests-seen.json). «First»: take and do")
                + orbit.app.I18n.t(" before all others; «Don't do» — don't take, and leave a taken one alone (progress is kept); «Cancel» — cancel")
                + orbit.app.I18n.t(" taken (progress is lost) and don't take. The server sends no names — a quest is recognized by its conditions."));
        table.setAutoCreateRowSorter(true);
        table.setFillsViewportHeight(true);
        table.getColumnModel().getColumn(5).setCellEditor(new javax.swing.DefaultCellEditor(
                new javax.swing.JComboBox<>(Marks.MARKS())));
        int[] widths = {70, 200, 90, 360, 240, 100};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        javax.swing.JScrollPane scroll = new javax.swing.JScrollPane(table);
        scroll.setPreferredSize(new java.awt.Dimension(900, 260));
        f.wide(scroll, true);
        f.section(orbit.app.I18n.t("Quest giver"));
        f.row(orbit.app.I18n.t("Check again every, min"), revisit);
        f.note(orbit.app.I18n.t("And after each handed-in quest — for the next one in the chain; if there is nothing to do — once an hour."));
        view = f.build(true);
    }

    @Override
    public Group group() {
        return Group.MODULE;
    }

    @Override
    public java.util.Set<BotConfig.Module> modules() {
        return java.util.Set.of(BotConfig.Module.QUESTS);
    }

    @Override
    public String title() {
        return orbit.app.I18n.t("Quests");
    }

    @Override
    public JComponent view() {
        return view;
    }

    @Override
    public void load(BotConfig c) {
        ObjectNode m = c.moduleSettings(KEY);
        List<String> on = strings(m.path("types"), DEFAULT_TYPES);
        types.forEach((k, b) -> b.setSelected(on.contains(k)));
        List<String> doing = strings(m.path("do"), List.copyOf(KINDS.keySet()));
        kinds.forEach((k, b) -> b.setSelected(doing.contains(k)));
        Form.set(revisit, m.path("revisitMinutes").asInt(360));
        locator.setSelected(m.path("locator").asBoolean(false));
        marks.load(orbit.world.QuestCatalog.shared().all(), ints(m.path("first")), ints(m.path("skip")), ints(m.path("cancel")));
    }

    private static List<Integer> ints(com.fasterxml.jackson.databind.JsonNode n) {
        List<Integer> out = new java.util.ArrayList<>();
        n.forEach(x -> {
            if (x.canConvertToInt()) {
                out.add(x.asInt());
            }
        });
        return out;
    }

    @Override
    public BotConfig apply(BotConfig c) {
        ObjectNode m = c.moduleSettings(KEY);
        // a config of another module that never set this part keeps none of its keys (the season's may be there)
        boolean untouched = c.module() != BotConfig.Module.QUESTS && OWN.stream().noneMatch(m::has);
        ArrayNode t = m.putArray("types");
        types.forEach((k, b) -> {
            if (b.isSelected()) {
                t.add(k);
            }
        });
        ArrayNode d = m.putArray("do");
        kinds.forEach((k, b) -> {
            if (b.isSelected()) {
                d.add(k);
            }
        });
        m.put("revisitMinutes", Form.intOf(revisit));
        m.put("locator", locator.isSelected());
        for (String key : new String[] {"first", "skip", "cancel"}) {
            ArrayNode a = m.putArray(key);
            marks.marked(key).forEach(a::add);
            if (a.isEmpty()) {
                m.remove(key);
            }
        }
        if (untouched && strings(t, List.of()).equals(DEFAULT_TYPES) && d.size() == KINDS.size()
                && Form.intOf(revisit) == 360 && !locator.isSelected() && !m.has("first") && !m.has("skip")
                && !m.has("cancel")) {
            return c; // nothing set for a config of another module: do not add the section
        }
        return c.withModuleSettings(KEY, m);
    }

    private static List<String> strings(com.fasterxml.jackson.databind.JsonNode n, List<String> def) {
        if (!n.isArray()) {
            return def;
        }
        List<String> out = new java.util.ArrayList<>();
        n.forEach(x -> out.add(x.asText()));
        return out;
    }

    /** The seen quests with their mark: {id, type, conditions, rewards, mark}. */
    static final class Marks extends javax.swing.table.AbstractTableModel {

        static final String NONE = "—";
        /** Translated anew after a change of the window's language; the same object within one language. */
        static String[] MARKS() {
            return orbit.world.I18n.cached("orbit/app/gui/config/QuestsSection.java#MARKS", () -> new String[] {NONE, orbit.app.I18n.t("First"), orbit.app.I18n.t("Do not do"), orbit.app.I18n.t("Cancel")});
        }
        static final String[] KEYS = {null, "first", "skip", "cancel"};
        /** Translated anew after a change of the window's language; the same object within one language. */
        private static String[] COLUMNS() {
            return orbit.world.I18n.cached("orbit/app/gui/config/QuestsSection.java#COLUMNS", () -> new String[] {"№", orbit.app.I18n.t("Name"), orbit.app.I18n.t("Type"), orbit.app.I18n.t("Conditions"), orbit.app.I18n.t("Reward"), orbit.app.I18n.t("Mark")});
        }
        private final List<Object[]> rows = new java.util.ArrayList<>();

        void load(Map<Integer, orbit.world.QuestCatalog.Entry> seen, List<Integer> first, List<Integer> skip,
                  List<Integer> cancel) {
            rows.clear();
            java.util.TreeSet<Integer> ids = new java.util.TreeSet<>(seen.keySet());
            ids.addAll(first);
            ids.addAll(skip);
            ids.addAll(cancel);
            for (int id : ids) {
                orbit.world.QuestCatalog.Entry e = seen.get(id);
                String mark = first.contains(id) ? MARKS()[1] : skip.contains(id) ? MARKS()[2] : cancel.contains(id) ? MARKS()[3] : NONE;
                String title = orbit.world.QuestTitles.shown(id);
                rows.add(new Object[] {id, title == null ? "" : title,
                    e == null ? "?" : e.type() + (e.minLevel() > 0 ? orbit.app.I18n.t(", lvl ") + e.minLevel() : ""),
                    e == null ? orbit.app.I18n.t("(the bot hasn't seen it yet)") : e.conditions(), e == null ? "" : e.rewards(), mark});
            }
            fireTableDataChanged();
        }

        /** The numbers marked with a setting key, in the table's order. */
        List<Integer> marked(String key) {
            List<Integer> out = new java.util.ArrayList<>();
            for (Object[] r : rows) {
                int i = java.util.Arrays.asList(MARKS()).indexOf(String.valueOf(r[5]));
                if (i > 0 && key.equals(KEYS[i])) {
                    out.add((Integer) r[0]);
                }
            }
            return out;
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
            return c == 0 ? Integer.class : String.class;
        }

        @Override
        public boolean isCellEditable(int r, int c) {
            return c == 5;
        }

        @Override
        public Object getValueAt(int r, int c) {
            return rows.get(r)[c];
        }

        @Override
        public void setValueAt(Object v, int r, int c) {
            rows.get(r)[c] = v;
            fireTableCellUpdated(r, c);
        }
    }
}
