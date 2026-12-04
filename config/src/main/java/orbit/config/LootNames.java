package orbit.config;

import java.util.Locale;
import java.util.Map;

/**
 * Russian names of what the bot picks up, for the log, the status and the session's results: the config's box
 * types ({@code BONUS_BOX}…) and ore as {@code ore_<n>} (the reference bot's names: 5-3's palladium is {@code ore_8}).
 */
public final class LootNames {

    private LootNames() {
    }

    private static final Map<String, String> BOXES = Map.ofEntries(
            Map.entry("BONUS_BOX", "bonus box"),
            Map.entry("BONUS_BOX_RED", "red bonus box"),
            Map.entry("FROM_SHIP", "ship cargo"),
            Map.entry("FROM_SHIP_BLOCKED", "another player's ship cargo"),
            Map.entry("PIRATE_BOOTY", "pirate box (green)"),
            Map.entry("PIRATE_BOOTY_BLUE", "pirate box (blue)"),
            Map.entry("PIRATE_BOOTY_RED", "pirate box (red)"),
            Map.entry("PIRATE_BOOTY_GOLD", "pirate box (yellow, gold)"),
            Map.entry("BLACK_BOOTY_BOX", "black booty box"),
            Map.entry("ASTRAL_BOOTY_BOX", "astral booty box"),
            Map.entry("ASTRAL_PRIME_BOOTY_BOX", "astral prime booty box"),
            Map.entry("EMPYRIAN_BOOTY_BOX", "empyrean booty box"),
            Map.entry("MASQUE_BOOTY_BOX", "masquerade booty box"),
            Map.entry("PERSEUS_BLESSING_BOOTY_BOX", "Perseus blessing booty box"),
            Map.entry("AURUS_BOX", "Aurus box"),
            Map.entry("BATTLEPASS", "battle pass box"),
            Map.entry("BIFENON", "biphenon"),
            Map.entry("BIFENON_2", "biphenon"),
            Map.entry("CANDY_CARGO", "candy cargo"),
            Map.entry("COSMIC_CACHE", "space cache"),
            Map.entry("MINI_PUMPKIN", "mini pumpkin"),
            Map.entry("POISON_PUSAT_BOX_BLACK", "Pusat black box"),
            Map.entry("LUMINIUM", "luminium"),
            Map.entry("LUMINIUM_2", "luminium"),
            Map.entry("MUCOSUM", "Mucosum"),
            Map.entry("BOLTRUM", "boltrum"),
            Map.entry("SCRAPIUM", "Scrapium"));

    private static final String MIMESIS = "MIMESIS_AI_";

    /** {@code MINI_BOSS} → «Mini Boss». */
    private static String title(String words) {
        StringBuilder sb = new StringBuilder();
        for (String w : words.toLowerCase(Locale.ROOT).split("_")) {
            if (!w.isEmpty()) {
                sb.append(sb.isEmpty() ? "" : " ").append(Character.toUpperCase(w.charAt(0))).append(w.substring(1));
            }
        }
        return sb.toString();
    }

    /**
     * The name a picked box was counted under before its type had a name of its own ({@code "mimesis ai medic box"}
     * from {@code MIMESIS_AI_MEDIC_BOX}) → the name it has now; other names as they are.
     */
    public static String renamed(String counted) {
        if (counted != null && counted.startsWith("mimesis ai ") && counted.endsWith(" box")) {
            return of(counted.toUpperCase(Locale.ROOT).replace(' ', '_'));
        }
        String now = counted == null ? null : RUSSIAN.get(counted);
        return now != null ? now : counted;
    }

    /**
     * The names counted before the code's texts became English (2026-12-04): the totals saved then
     * ({@code local/today-*.json}) add up with the new ones.
     */
    private static final Map<String, String> RUSSIAN = Map.ofEntries(
            Map.entry("бонус-бокс", "bonus box"),
            Map.entry("красный бонус-бокс", "red bonus box"),
            Map.entry("груз с корабля", "ship cargo"),
            Map.entry("чужой груз с корабля", "another player's ship cargo"),
            Map.entry("пиратский ящик (зелёный)", "pirate box (green)"),
            Map.entry("пиратский ящик (синий)", "pirate box (blue)"),
            Map.entry("пиратский ящик (красный)", "pirate box (red)"),
            Map.entry("пиратский ящик (жёлтый, золотой)", "pirate box (yellow, gold)"),
            Map.entry("чёрный бути-ящик", "black booty box"),
            Map.entry("астральный бути-ящик", "astral booty box"),
            Map.entry("астральный прайм бути-ящик", "astral prime booty box"),
            Map.entry("эмпирейский бути-ящик", "empyrean booty box"),
            Map.entry("бути-ящик маскарада", "masquerade booty box"),
            Map.entry("бути-ящик благословения Персея", "Perseus blessing booty box"),
            Map.entry("ящик Аурус", "Aurus box"),
            Map.entry("ящик боевого пропуска", "battle pass box"),
            Map.entry("бифенон", "biphenon"),
            Map.entry("конфетный груз", "candy cargo"),
            Map.entry("космический тайник", "space cache"),
            Map.entry("мини-тыква", "mini pumpkin"),
            Map.entry("чёрный ящик Pusat", "Pusat black box"),
            Map.entry("люминиум", "luminium"),
            Map.entry("мукозум", "Mucosum"),
            Map.entry("болтрум", "boltrum"),
            Map.entry("скрапиум", "Scrapium"),
            Map.entry("прометий", "Prometium"),
            Map.entry("эндуриум", "Endurium"),
            Map.entry("тербий", "Terbium"),
            Map.entry("ксеномит", "Xenomit"),
            Map.entry("прометид", "Prometid"),
            Map.entry("дюраниум", "Duranium"),
            Map.entry("промериум", "Promerium"),
            Map.entry("сепром", "Seprom"),
            Map.entry("палладий", "Palladium"),
            Map.entry("осмий", "Osmium"),
            Map.entry("руда №", "ore #"),
            Map.entry("ящик", "box"),
            Map.entry("ящик Mimesis: ", "Mimesis box: "));

    /** The ore's name by the game's number. */
    public static String ore(int type) {
        return switch (type) {
            case 0 -> "Prometium";
            case 1 -> "Endurium";
            case 2 -> "Terbium";
            case 3 -> "Xenomit";
            case 4 -> "Prometid";
            case 5 -> "Duranium";
            case 6 -> "Promerium";
            case 7 -> "Seprom";
            case 8 -> "Palladium";
            case 28 -> "Osmium";
            default -> "ore #" + type;
        };
    }

    /** The Russian name of a box or resource type ({@code SCRAPIUM} → scrapium), or {@code null} when none is known. */
    public static String known(String key) {
        return key == null ? null : BOXES.get(key.toUpperCase(Locale.ROOT));
    }

    /** The Russian name (palladium for {@code ore_8}, bonus box for {@code BONUS_BOX}); unknown types as they are. */
    public static String of(String key) {
        if (key == null || key.isBlank()) {
            return "box";
        }
        if (key.startsWith("ore_")) {
            try {
                return ore(Integer.parseInt(key.substring(4)));
            } catch (NumberFormatException e) {
                return key;
            }
        }
        String known = BOXES.get(key);
        if (known == null && key.startsWith(MIMESIS) && key.endsWith("_BOX") && key.length() > MIMESIS.length() + 4) {
            // the escort's boxes by the NPC that left them: MIMESIS_AI_MINI_BOSS_BOX → «Mimesis box: Mini Boss»
            known = "Mimesis box: " + title(key.substring(MIMESIS.length(), key.length() - 4));
        }
        if (known == null && BoxCatalog.of(key) != null) {
            known = BoxCatalog.of(key).name();
        }
        return known != null ? known : key.toLowerCase(Locale.ROOT).replace('_', ' ');
    }
}
