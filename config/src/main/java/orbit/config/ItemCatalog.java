package orbit.config;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Items a config picks by name (as the reference bot does): laser ammunition, rockets, rocket launcher
 * ammunition, drone formations, pet modes. Ids are the client's menu item ids (decompiled client
 * 2026-11-04, the same ids {@code MenuActionRequest} sends).
 */
public final class ItemCatalog {

    public record Item(String id, String label) {

        /** In the window's language (a combo box shows this); {@link #label} stays Russian for the log. */
        @Override
        public String toString() {
            return orbit.world.I18n.t(label);
        }
    }

    /** Boosters of the website shop by code ({@code internalDockBooster}); in game {@code booster_<code>}. */
    public static final List<Item> BOOSTERS = List.of(
            new Item("DMG-B01", "DMG-B01 — урон"), new Item("DMG-B02", "DMG-B02 — урон"),
            new Item("SHD-B01", "SHD-B01 — щит"), new Item("SHD-B02", "SHD-B02 — щит"),
            new Item("HP-B01", "HP-B01 — прочность"), new Item("HP-B02", "HP-B02 — прочность"),
            new Item("REP-B01", "REP-B01 — ремонт"), new Item("REP-B02", "REP-B02 — ремонт"),
            new Item("SREG-B01", "SREG-B01 — восстановление щита"), new Item("SREG-B02", "SREG-B02 — восстановление щита"),
            new Item("EP-B01", "EP-B01 — опыт"), new Item("EP-B02", "EP-B02 — опыт"),
            new Item("HON-B01", "HON-B01 — честь"), new Item("HON-B02", "HON-B02 — честь"),
            new Item("RES-B01", "RES-B01 — ресурсы"), new Item("RES-B02", "RES-B02 — ресурсы"),
            new Item("CD-B01", "CD-B01 — перезарядка способностей"), new Item("CD-B02", "CD-B02 — перезарядка способностей"),
            new Item("PRC-B00", "PRC-B00 — точность"), new Item("DMG-H01", "DMG-H01 — урон (H)"),
            new Item("DMG-PVP01", "DMG-PVP01 — урон по игрокам"));

    /** The game's loot id of a shop booster: {@code DMG-B01} → {@code booster_dmg-b01}. */
    public static String boosterLootId(String code) {
        return "booster_" + code.toLowerCase(java.util.Locale.ROOT);
    }

    public static final List<Item> LASERS = ammo("ammunition_laser_", "lcb-10", "mcb-25", "mcb-50", "ucb-100",
            "rsb-75", "sab-50", "cbo-100", "job-100", "rb-214", "pib-100", "idb-125", "sbl-100", "vb-142",
            "a-bl", "emaa-20", "rcb-140");

    public static final List<Item> ROCKETS = ammo("ammunition_rocket_", "r-310", "plt-2026", "plt-2021", "plt-3030",
            "plt-2030", "bdr-1211", "agt-500");

    public static final List<Item> LAUNCHER = ammo("ammunition_rocketlauncher_", "eco-10", "hstrm-01", "ubr-100",
            "sar-01", "sar-02", "cbr", "pir-100", "obr-100", "bdr1212");

    /** Special ammunition the shop sells that the bot uses (EMP-01 by the flag {@code USE_EMP}). */
    public static final List<Item> SPECIAL = List.of(new Item("ammunition_specialammo_emp-01", "EMP-01"),
            new Item("equipment_extra_cpu_cl04k-xl", "CL04K-XL (маскировка)"),
            new Item("equipment_extra_cpu_cl04k-m", "CL04K-M (маскировка)"),
            new Item("equipment_extra_cpu_cl04k-xs", "CL04K-XS (маскировка)"));

    /**
     * The cloaking CPU in the game's item bar: one item for any size, its counter the fitted CPU's charges (recorded
     * 2026-11-14 on gb2: {@code equipment_extra_cpu_cl04k} counter 15 = the site's "Charges: 15" of the fitted CL04K-XL).
     * The sized ids are the shop's and the site's.
     */
    public static final String CLOAK_BAR = "equipment_extra_cpu_cl04k";

    /** The cloaking CPUs: the item bar's first, then the sized ones (older ids, the biggest first). */
    public static final List<String> CLOAKS = List.of(CLOAK_BAR, "equipment_extra_cpu_cl04k-xl", "equipment_extra_cpu_cl04k-m",
            "equipment_extra_cpu_cl04k-xs");

    /** The id the item bar counts an item by: a sized cloaking CPU as {@link #CLOAK_BAR}, else the item itself. */
    public static String barItem(String id) {
        return id != null && id.startsWith(CLOAK_BAR + "-") ? CLOAK_BAR : id;
    }

    public static final List<Item> FORMATIONS;

    /** Pet modes ({@code PetGearTypeModule}) the configs use. */
    public static final List<Item> PET_GEARS = List.of(
            new Item("PASSIVE", "Пассивный"), new Item("GUARD", "Охрана"), new Item("AUTO_LOOT", "Автосбор"),
            new Item("AUTO_RESOURCE_COLLECTION", "Сбор ресурсов"), new Item("ENEMY_LOCATOR", "Поиск врагов (Enemy Locator)"),
            new Item("RESOURCE_LOCATOR", "Поиск ресурсов"), new Item("TRADE_POD", "Торговый модуль"),
            new Item("REPAIR_PET", "Ремонт питомца"), new Item("KAMIKAZE", "Камикадзе"), new Item("COMBO_SHIP_REPAIR", "Ремонт корабля"),
            new Item("COMBO_GUARD", "Комбо-охрана"), new Item("FRIENDLY_SACRIFICE", "Жертва ради союзника"),
            new Item("HP_LINK", "Связь HP"), new Item("MEGA_MINE", "Мега-мина"), new Item("COMBAT_BEACON", "Боевой маяк"),
            new Item("HP_BEACON", "Маяк HP"), new Item("HEAT_RELEASE", "Сброс тепла"));

    static {
        Map<String, String> f = new LinkedHashMap<>();
        f.put("f-01-tu", "Turtle");
        f.put("f-02-ar", "Arrow");
        f.put("f-03-la", "Lance");
        f.put("f-04-st", "Star");
        f.put("f-05-pi", "Pincer");
        f.put("f-06-da", "Double Arrow");
        f.put("f-07-di", "Diamond");
        f.put("f-08-ch", "Chevron");
        f.put("f-09-mo", "Moth");
        f.put("f-10-cr", "Crab");
        f.put("f-11-he", "Heart");
        f.put("f-12-ba", "Barrage");
        f.put("f-13-bt", "Bat");
        f.put("f-3d-dm", "Dome");
        f.put("f-3d-dr", "Drill");
        f.put("f-3d-rg", "Ring");
        f.put("f-3d-vt", "Veteran");
        f.put("f-3d-wl", "Wheel");
        f.put("f-3d-wv", "Wave");
        f.put("f-3d-x", "X");
        FORMATIONS = f.entrySet().stream()
                .map(e -> new Item("drone_formation_" + e.getKey(), e.getValue() + " (" + e.getKey().toUpperCase() + ")"))
                .toList();
    }

    private ItemCatalog() {
    }

    private static List<Item> ammo(String prefix, String... names) {
        return java.util.Arrays.stream(names).map(n -> new Item(prefix + n, n.toUpperCase())).toList();
    }

    /** A readable name of an item id: the catalog label or the raw id; {@code —} for none. */
    /**
     * A name for people (the hangar showed {@code ammunition_mine_acm-01}; the items in English, as the game names
     * them): the kind and the code as written on the item — «Mine ACM-01», «Rocket R-310».
     */
    public static String friendly(String id) {
        if (id == null) {
            return "—";
        }
        String known = label(id);
        String[][] kinds = {
            {"ammunition_laser_", ""}, {"ammunition_rocketlauncher_", "Rocket launcher "}, {"ammunition_rocket_", "Rocket "},
            {"ammunition_mine_", "Mine "}, {"ammunition_specialammo_", ""}, {"drone_formation_", "Formation "},
        };
        for (String[] k : kinds) {
            if (id.startsWith(k[0])) {
                String rest = id.substring(k[0].length());
                return k[1] + (known.equals(id) ? words(rest) : known);
            }
        }
        return known.equals(id) ? words(id) : known;
    }

    /** «acm-01» → «ACM-01»; «alien-cpu-common» → «Alien CPU (common)»; «emote_alien_angry» → «Emote alien angry». */
    static String words(String s) {
        String t = s.replace('_', '-');
        if (t.matches("[a-z]{1,6}(-?[a-z]?\\d+[a-z]?)?(-\\d+)?") && t.matches(".*\\d.*")) {
            return t.toUpperCase(java.util.Locale.ROOT); // a code: ACM-01, DCR-250, EMPM-01
        }
        String[] parts = t.split("-");
        String last = parts[parts.length - 1];
        boolean grade = parts.length > 1 && List.of("common", "rare", "legend", "easy", "normal", "hard").contains(last);
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < parts.length - (grade ? 1 : 0); i++) {
            String p = parts[i];
            if (p.isEmpty()) {
                continue;
            }
            if (out.length() > 0) {
                out.append(' ');
            }
            out.append(p.equals("cpu") || p.matches(".*\\d.*") ? p.toUpperCase(java.util.Locale.ROOT)
                    : out.length() == 0 ? Character.toUpperCase(p.charAt(0)) + p.substring(1) : p);
        }
        return grade ? out + " (" + last + ")" : out.toString();
    }

    public static String label(String id) {
        if (id == null) {
            return "—";
        }
        if (CLOAK_BAR.equals(id)) {
            return "CL04K (маскировка)";
        }
        for (List<Item> list : List.of(LASERS, ROCKETS, LAUNCHER, SPECIAL, FORMATIONS, PET_GEARS)) {
            for (Item i : list) {
                if (i.id().equals(id)) {
                    return i.label();
                }
            }
        }
        return id;
    }
}
