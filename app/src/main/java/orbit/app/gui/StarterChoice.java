package orbit.app.gui;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import orbit.app.AccountFactions;
import orbit.config.ConfigStore;

/**
 * «Starter» in place of the leveling folder's configs wherever an account's config is chosen (user's choice
 * 2026-12-05, docs/LEVELING.md «Выбор «Стартер»»): the user chooses the mode, never one of its configs — the program puts
 * the faction's start config (its quests), the strategist switches among the folder's configs as before.
 *
 * <p>The items are not config names ({@code @} is in none): {@link #AUTO} — the starter of the account's own faction
 * (offered when the faction is known, or the account plays a starter config already), {@code @starter:<1..3>} — the
 * starter of a faction chosen (a new account, its faction not seen yet).
 */
public final class StarterChoice {

    public static final String AUTO = "@starter";
    private static final String[] TAG = {null, "MMO", "EIC", "VRU"};
    private static final Pattern FACTION = Pattern.compile("^Leveling (MMO|EIC|VRU) (.+)$");

    private StarterChoice() {
    }

    /** The starter of faction {@code f} (1 MMO, 2 EIC, 3 VRU). */
    public static String of(int f) {
        return AUTO + ":" + f;
    }

    public static boolean is(Object item) {
        return item instanceof String s && (s.equals(AUTO) || s.startsWith(AUTO + ":"));
    }

    /** The faction an item names, 0 for {@link #AUTO}. */
    static int factionOfItem(String item) {
        try {
            return item.startsWith(AUTO + ":") ? Integer.parseInt(item.substring(AUTO.length() + 1)) : 0;
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /** The leveling folder's configs, read once: they are the program's own and never change while it runs. */
    private static volatile java.util.Set<String> levelingNames;

    /**
     * The config is one of the leveling folder's (the starter mode). Asked for every row and list item each second, so
     * the folder is read once: reading the store each time unpacked every bundled config and kept a core busy (the
     * laptop heated, seen live 2026-12-05).
     */
    public static boolean leveling(String cfg) {
        if (cfg == null) {
            return false;
        }
        java.util.Set<String> names = levelingNames;
        if (names == null) {
            try {
                names = java.util.Set.copyOf(ConfigStore.openDefault().folders()
                        .getOrDefault(ConfigStore.LEVELING_FOLDER, List.of()));
            } catch (java.io.IOException | RuntimeException e) {
                names = java.util.Set.of();
            }
            levelingNames = names;
        }
        return names.contains(cfg);
    }

    /** The faction a leveling config is for (by its name), 0 for one of every faction (Trinity, Palladium) or another. */
    public static int factionOfConfig(String cfg) {
        if (cfg == null) {
            return 0;
        }
        Matcher m = FACTION.matcher(cfg);
        return !m.matches() ? 0 : switch (m.group(1)) {
            case "MMO" -> 1;
            case "EIC" -> 2;
            default -> 3;
        };
    }

    /** The account's faction: by its starter config's name, else as last seen in the game; 0 unknown. */
    public static int faction(String account, String current) {
        int f = factionOfConfig(current);
        return f != 0 ? f : AccountFactions.of(account);
    }

    /** The start config of faction {@code f}: its quests ({@code LevelWatch.startConfig}); {@code null} unknown. */
    public static String startConfig(int f) {
        return f >= 1 && f <= 3 ? "Leveling " + TAG[f] + " Quests" : null;
    }

    /** The starter items for the account: one when its faction is known or it plays a starter already, else one each. */
    public static List<String> items(String account, String current) {
        if (leveling(current) || faction(account, current) != 0) {
            return List.of(AUTO);
        }
        return List.of(of(1), of(2), of(3));
    }

    /** {@link #AUTO} and one item per faction (lists not tied to one account: the schedule, the start sets). */
    public static List<String> every() {
        return List.of(AUTO, of(1), of(2), of(3));
    }

    /**
     * The item's words: «🎓 Starter», «🎓 Starter · EIC» for a faction's; with the account's starter config in use
     * ({@code current}), what it plays now — «🎓 Starter · EIC x-2».
     */
    public static String label(String item, String current) {
        String base = "🎓 " + orbit.app.I18n.t("Starter");
        int f = factionOfItem(item);
        if (f != 0) {
            return base + " · " + TAG[f];
        }
        if (leveling(current)) {
            return base + " · " + current.replaceFirst("^Leveling ", "");
        }
        return base;
    }

    /**
     * The config an item stands for, for the account playing {@code current}: a config name as it is; a starter item —
     * {@code current} when it is a starter config of that faction already (the strategist's choice is kept), else the
     * faction's start config; {@code null} when the faction is unknown.
     */
    public static String resolve(Object item, String account, String current) {
        if (!is(item)) {
            return item == null ? null : item.toString();
        }
        int f = factionOfItem((String) item);
        if (f == 0) {
            f = faction(account, current);
        }
        if (leveling(current) && (factionOfConfig(current) == 0 || factionOfConfig(current) == f || f == 0)) {
            return current;
        }
        return startConfig(f);
    }

    /** What a list shows chosen for {@code current}: the starter item for a starter config, else the config. */
    public static String shown(String current, List<String> items) {
        if (!leveling(current)) {
            return current;
        }
        if (items.contains(AUTO)) {
            return AUTO;
        }
        String own = of(factionOfConfig(current));
        return items.contains(own) ? own : current;
    }

    /** The item and the config are the same choice (a starter item and a starter config). */
    public static boolean same(Object item, String config) {
        return is(item) ? leveling(config) : item != null && item.equals(config);
    }

    /** The folders without the leveling one (its configs are chosen as «Starter»). */
    public static Map<String, List<String>> withoutLeveling(Map<String, List<String>> folders) {
        Map<String, List<String>> out = new LinkedHashMap<>(folders);
        out.remove(ConfigStore.LEVELING_FOLDER);
        return out;
    }

    /** The names without the leveling folder's. */
    public static List<String> withoutLeveling(List<String> names) {
        List<String> out = new ArrayList<>();
        for (String n : names) {
            if (!leveling(n)) {
                out.add(n);
            }
        }
        return out;
    }

    /** A list renderer piece: the starter items in words, everything else as it is. */
    public static String text(Object value, String current) {
        return is(value) ? label((String) value, current) : value == null ? "" : value.toString();
    }
}
