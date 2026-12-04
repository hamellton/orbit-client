package orbit.app.gui.config;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import javax.swing.table.AbstractTableModel;
import orbit.config.BotConfig;
import orbit.world.maps.MapCatalog;

/** The NPC list of a config as an editable table (like the reference bot's NPC list). */
final class NpcTable extends AbstractTableModel {

    /** Translated anew after a change of the window's language; the same object within one language. */
    static String[] COLUMNS() {
        return orbit.world.I18n.cached("orbit/app/gui/config/NpcTable.java#COLUMNS", () -> new String[] {"NPC", orbit.app.I18n.t("Attack"), orbit.app.I18n.t("Priority"), orbit.app.I18n.t("Radius"), "SAB", orbit.app.I18n.t("Ammo"), orbit.app.I18n.t("Rockets"), orbit.app.I18n.t("Rocket launcher"), orbit.app.I18n.t("Maps"),
            orbit.app.I18n.t("Flags"), orbit.app.I18n.t("Movement"), orbit.app.I18n.t("Formation")});
    }
    /** The Movement cell for an NPC with no choice of its own: the config's in-fight movement. */
    /** Translated anew after a change of the window's language; the same object within one language. */
    static String CONFIG_MOVE() {
        return orbit.world.I18n.cached("orbit/app/gui/config/NpcTable.java#CONFIG_MOVE", () -> orbit.app.I18n.t("as in config"));
    }
    /** Translated anew after a change of the window's language; the same object within one language. */
    static String NO_ROCKETS() {
        return orbit.world.I18n.cached("orbit/app/gui/config/NpcTable.java#NO_ROCKETS", () -> orbit.app.I18n.t("no rockets"));
    }
    /** Translated anew after a change of the window's language; the same object within one language. */
    static String DEFAULT_AMMO() {
        return orbit.world.I18n.cached("orbit/app/gui/config/NpcTable.java#DEFAULT_AMMO", () -> orbit.app.I18n.t("shared"));
    }

    private static final class Row {
        String name;
        boolean kill;
        int priority;
        /** The radius shown: the one fought at (learned from the base). */
        int radius;
        /** The file's radius (0 = the recommended one) and what was shown for it: unchanged, the file keeps its own. */
        int ownRadius;
        int shownAtLoad;
        Set<Integer> maps;
        Set<String> flags;
        String ammo;
        boolean sab;
        String rocket;
        String launcher;
        String move;
        String formation;
    }

    private final MapCatalog catalog;
    private final List<Row> rows = new ArrayList<>();

    NpcTable(MapCatalog catalog) {
        this.catalog = catalog;
    }

    void load(Map<String, BotConfig.NpcRule> npcs) {
        rows.clear();
        npcs.forEach((name, r) -> {
            Row row = new Row();
            row.name = name;
            row.kill = r.kill();
            row.priority = r.priority();
            row.ownRadius = (int) Math.round(r.radius());
            // the number fought at, always; the learning goes on from the base
            row.radius = (int) Math.round(orbit.bot.mod.Targets.shownRadius(name, r.radius()));
            row.shownAtLoad = row.radius;
            row.maps = new LinkedHashSet<>(r.maps());
            row.flags = new LinkedHashSet<>(r.flags());
            row.ammo = r.ammo();
            row.sab = r.sab();
            row.rocket = r.rocket();
            row.launcher = r.launcher();
            row.move = r.move();
            row.formation = r.formation();
            rows.add(row);
        });
        fireTableDataChanged();
    }

    Map<String, BotConfig.NpcRule> get() {
        Map<String, BotConfig.NpcRule> out = new LinkedHashMap<>();
        for (Row r : rows) {
            String name = r.name == null ? "" : r.name.strip();
            if (name.isEmpty()) {
                continue;
            }
            if (out.containsKey(name)) {
                throw new IllegalArgumentException("NPC «" + name + orbit.app.I18n.t("» is listed twice"));
            }
            // a number left as shown keeps the file's own (0 stays «recommended», the learning goes on from there)
            int radius = r.radius == r.shownAtLoad && name.equals(r.name) ? r.ownRadius : r.radius;
            out.put(name, new BotConfig.NpcRule(radius, r.priority, r.kill, r.flags, r.maps, r.ammo, r.sab, r.rocket,
                    r.launcher, r.move, r.formation));
        }
        return out;
    }

    /** A new row (or the existing one with that name); returns its index. */
    int add(String name, int mapId) {
        for (int i = 0; i < rows.size(); i++) {
            if (rows.get(i).name.equals(name)) {
                return i;
            }
        }
        Row r = new Row();
        r.name = name;
        r.kill = true;
        r.ownRadius = 0; // the recommended one (the reference bot's list)
        r.radius = (int) Math.round(orbit.bot.mod.Targets.shownRadius(name, 0));
        r.shownAtLoad = r.radius;
        r.maps = mapId == 0 ? new LinkedHashSet<>() : new LinkedHashSet<>(Set.of(mapId));
        r.flags = new LinkedHashSet<>();
        rows.add(r);
        fireTableRowsInserted(rows.size() - 1, rows.size() - 1);
        return rows.size() - 1;
    }

    void remove(int[] modelRows) {
        Arrays.stream(modelRows).boxed().sorted((a, b) -> b - a).forEach(i -> rows.remove((int) i));
        fireTableDataChanged();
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
        return switch (c) {
            case 1, 4 -> Boolean.class;
            case 2, 3 -> Integer.class;
            default -> String.class;
        };
    }

    @Override
    public boolean isCellEditable(int r, int c) {
        return true;
    }

    @Override
    public Object getValueAt(int r, int c) {
        Row row = rows.get(r);
        return switch (c) {
            case 0 -> row.name;
            case 1 -> row.kill;
            case 2 -> row.priority;
            case 3 -> row.radius;
            case 4 -> row.sab;
            case 5 -> row.ammo == null ? DEFAULT_AMMO() : orbit.config.ItemCatalog.label(row.ammo);
            case 6 -> row.rocket == null ? DEFAULT_AMMO()
                    : BotConfig.Loot.NO_ROCKETS.equals(row.rocket) ? NO_ROCKETS() : orbit.config.ItemCatalog.label(row.rocket);
            case 7 -> row.launcher == null ? DEFAULT_AMMO()
                    : BotConfig.Loot.NO_ROCKETS.equals(row.launcher) ? NO_ROCKETS() : orbit.config.ItemCatalog.label(row.launcher);
            case 8 -> mapsText(row.maps);
            case 10 -> {
                BotConfig.FightMove m = BotConfig.FightMove.parse(row.move);
                yield m == null ? CONFIG_MOVE() : orbit.app.I18n.t(m.label);
            }
            case 11 -> row.formation == null ? CONFIG_MOVE() : orbit.config.ItemCatalog.label(row.formation);
            default -> String.join(", ", row.flags);
        };
    }

    @Override
    public void setValueAt(Object v, int r, int c) {
        Row row = rows.get(r);
        switch (c) {
            case 0 -> row.name = String.valueOf(v);
            case 1 -> row.kill = (Boolean) v;
            case 2 -> row.priority = (Integer) v;
            case 3 -> row.radius = Math.max(0, (Integer) v);
            case 4 -> row.sab = (Boolean) v;
            case 5 -> row.ammo = ammoId(String.valueOf(v), row.ammo);
            case 6 -> row.rocket = rocketId(String.valueOf(v), row.rocket);
            case 7 -> row.launcher = launcherId(String.valueOf(v), row.launcher);
            case 8 -> row.maps = parseMaps(String.valueOf(v));
            case 10 -> row.move = java.util.Arrays.stream(BotConfig.FightMove.values())
                    .filter(m -> orbit.app.I18n.t(m.label).equals(String.valueOf(v))).map(Enum::name).findFirst().orElse(null);
            case 11 -> row.formation = orbit.config.ItemCatalog.FORMATIONS.stream()
                    .filter(f -> f.label().equals(String.valueOf(v))).map(orbit.config.ItemCatalog.Item::id)
                    .findFirst().orElse(null);
            default -> row.flags = Arrays.stream(String.valueOf(v).split("[,; ]+")).map(String::strip)
                    .filter(s -> !s.isEmpty()).map(String::toUpperCase).collect(Collectors.toCollection(LinkedHashSet::new));
        }
        fireTableCellUpdated(r, c);
    }

    /** The Formation choices: the config's, then each formation. */
    static String[] formationChoices() {
        List<String> out = new ArrayList<>();
        out.add(CONFIG_MOVE());
        orbit.config.ItemCatalog.FORMATIONS.forEach(f -> out.add(f.label()));
        return out.toArray(String[]::new);
    }

    /** The Movement choices: the config's, then each way. */
    static String[] moveChoices() {
        List<String> out = new ArrayList<>();
        out.add(CONFIG_MOVE());
        for (BotConfig.FightMove m : BotConfig.FightMove.values()) {
            out.add(orbit.app.I18n.t(m.label));
        }
        return out.toArray(String[]::new);
    }

    /** The ammunition cell editor's choice back to an item id ({@code null} = the config's default). */
    static String ammoId(String label, String current) {
        if (DEFAULT_AMMO().equals(label)) {
            return null;
        }
        for (orbit.config.ItemCatalog.Item i : orbit.config.ItemCatalog.LASERS) {
            if (i.label().equals(label)) {
                return i.id();
            }
        }
        return current;
    }

    static String rocketId(String label, String current) {
        if (DEFAULT_AMMO().equals(label)) {
            return null;
        }
        if (NO_ROCKETS().equals(label)) {
            return BotConfig.Loot.NO_ROCKETS;
        }
        for (orbit.config.ItemCatalog.Item i : orbit.config.ItemCatalog.ROCKETS) {
            if (i.label().equals(label)) {
                return i.id();
            }
        }
        return current;
    }

    static String launcherId(String label, String current) {
        if (DEFAULT_AMMO().equals(label)) {
            return null;
        }
        if (NO_ROCKETS().equals(label)) {
            return BotConfig.Loot.NO_ROCKETS;
        }
        for (orbit.config.ItemCatalog.Item i : orbit.config.ItemCatalog.LAUNCHER) {
            if (i.label().equals(label)) {
                return i.id();
            }
        }
        return current;
    }

    static String[] launcherChoices() {
        java.util.List<String> c = new java.util.ArrayList<>();
        c.add(DEFAULT_AMMO());
        c.add(NO_ROCKETS());
        orbit.config.ItemCatalog.LAUNCHER.forEach(i -> c.add(i.label()));
        return c.toArray(String[]::new);
    }

    static String[] rocketChoices() {
        java.util.List<String> c = new java.util.ArrayList<>();
        c.add(DEFAULT_AMMO());
        c.add(NO_ROCKETS());
        orbit.config.ItemCatalog.ROCKETS.forEach(i -> c.add(i.label()));
        return c.toArray(String[]::new);
    }

    /** Choices of the ammunition column. */
    static String[] ammoChoices() {
        java.util.List<String> c = new java.util.ArrayList<>();
        c.add(DEFAULT_AMMO());
        orbit.config.ItemCatalog.LASERS.forEach(i -> c.add(i.label()));
        return c.toArray(String[]::new);
    }

    String mapsText(Set<Integer> maps) {
        if (maps.isEmpty()) {
            return orbit.app.I18n.t("all");
        }
        return maps.stream().map(id -> catalog.info(id).known() ? catalog.info(id).name() : String.valueOf(id))
                .collect(Collectors.joining(", "));
    }

    /** "3-6, 2-6" or ids; the Russian word for all, or empty = everywhere. Unknown names are refused. */
    Set<Integer> parseMaps(String text) {
        Set<Integer> out = new LinkedHashSet<>();
        String t = text.strip();
        if (t.isEmpty() || t.equalsIgnoreCase("все") || t.equalsIgnoreCase("all") || t.equalsIgnoreCase("усі") || t.equalsIgnoreCase(orbit.app.I18n.t("all"))) {
            return out;
        }
        for (String part : t.split("[,;]+")) {
            String p = part.strip();
            if (p.isEmpty()) {
                continue;
            }
            MapCatalog.MapInfo m = catalog.byName(p);
            if (m != null) {
                out.add(m.id());
            } else if (p.matches("-?\\d+")) {
                out.add(Integer.parseInt(p));
            } else {
                javax.swing.JOptionPane.showMessageDialog(null, orbit.app.I18n.t("Map «") + p + orbit.app.I18n.t("» is unknown"), orbit.app.I18n.t("NPC list"),
                        javax.swing.JOptionPane.WARNING_MESSAGE);
            }
        }
        return out;
    }
}
