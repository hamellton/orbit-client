package orbit.config;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The boxes and resources the game shows on the map, by the type the config names them with (the reference bot's names): the
 * Russian name, the group, the wait the reference bot users set for them, and whether they can be picked up at all (the user's
 * list, 2026-11-12). {@code mine_3} and {@code firework} show in the resource list but are not collectable.
 */
public final class BoxCatalog {

    private BoxCatalog() {
    }

    /** One known type. {@code waitMs} 0 — no wait needed. */
    public record Box(String type, String name, String group, int waitMs, boolean collectable) {
    }

    public static final String PLAIN = "Regular";
    public static final String BL = "BL maps";
    public static final String WAIT = "With waiting";
    public static final String BOOTY = "Chests (keys)";
    public static final String EVENTS = "Events";
    public static final String NOT_BOXES = "Don't collect";
    public static final String UNKNOWN = "Unknown rewards";

    private static final Map<String, Box> BOXES = new LinkedHashMap<>();

    private static void add(String type, String name, String group, int waitMs) {
        BOXES.put(type, new Box(type, name, group, waitMs, !NOT_BOXES.equals(group)));
    }

    static {
        add("ore_0", "Prometium", PLAIN, 0);
        add("ore_1", "Endurium", PLAIN, 0);
        add("ore_2", "Terbium", PLAIN, 0);
        add("scrapium", "scrap metal (Scrapium)", PLAIN, 0);
        add("SCRAPIUM", "scrap metal (Scrapium)", PLAIN, 0);
        add("BOLTRUM", "Plasmide (boltrum)", PLAIN, 0);
        add("MUCOSUM", "Mucosum", PLAIN, 0);
        add("PRISMATIUM", "Prismatium", PLAIN, 0);
        add("FROM_SHIP", "ship cargo", PLAIN, 0);
        add("BIFENON_2", "biphenon from Cubikons", PLAIN, 0);
        add("BIFENON", "biphenon", PLAIN, 0);
        add("AURUS_BOX", "Aurus box", PLAIN, 0);
        add("BONUS_BOX", "bonus box", PLAIN, 0);
        add("ALIEN_EGG", "bonus box (egg)", PLAIN, 0);
        add("GIFT_BOXES", "bonus box (gift)", PLAIN, 0);
        add("UBERANNIHILATOR_BOX", "Uber Annihilator box", PLAIN, 0);
        add("UBERBARRACUDA_BOX", "Uber Barracuda box", PLAIN, 0);
        add("UBERBATTLERAY_BOX", "Uber Battleray box", PLAIN, 0);
        add("UBERINTERCEPTOR_BOX", "Uber Interceptor box", PLAIN, 0);
        add("UBERSABOTEUR_BOX", "Uber Saboteur box", PLAIN, 0);
        add("HYBRID_ALLOY_BOX", "Gygerthrall box (Hybrid Alloy)", PLAIN, 0);
        add("INDOCTRINE_OIL_BOX", "X-7 gate box (Indoctrine oil)", PLAIN, 0);
        add("SOLAR_CLASH", "box from Invokes and Behemoth", BL, 0);
        add("UNSTABLE_BLACKLIGHT_CACHE", "unstable Blacklight cache", BL, 0);
        add("ore_8", "Palladium", WAIT, 750);
        // chests a key opens: the waits are the ones the reference bot profiles collect them with (5 500 the pirate ones,
        // 5 000 the rest)
        add("PIRATE_BOOTY", "pirate chest (green)", BOOTY, 5_500);
        add("PIRATE_BOOTY_GOLD", "pirate chest (yellow, gold)", BOOTY, 5_500);
        add("PIRATE_BOOTY_RED", "pirate chest (red)", BOOTY, 5_500);
        add("PIRATE_BOOTY_BLUE", "pirate chest (blue)", BOOTY, 5_500);
        add("PIRATE_BOOTY_SILVER", "pirate chest (silver)", BOOTY, 5_500);
        add("MASQUE_BOOTY_BOX", "«Apocalypse» chest", BOOTY, 5_500);
        add("BLACK_BOOTY_BOX", "obsidian chest", BOOTY, 5_000);
        add("PROMETHEUS_BOOTY_BOX", "Prometheus chest", BOOTY, 5_000);
        add("PROSPEROUS_BOOTY_BOX", "prosperity chest", BOOTY, 5_000);
        add("ASTRAL_BOOTY_BOX", "astral chest", BOOTY, 5_000);
        add("ASTRAL_PRIME_BOOTY_BOX", "astral prime chest", BOOTY, 5_000);
        add("EMPYRIAN_BOOTY_BOX", "empyrean chest", BOOTY, 5_000);
        add("LUCENT_ALIEN_EGG_BOOTY_BOX", "«Lucent» chest (egg)", BOOTY, 5_000);
        add("PERSEUS_BLESSING_BOOTY_BOX", "Perseus blessing chest", BOOTY, 5_000);
        add("BLACKLIGHT-CRYPT", "Blacklight crypt", BOOTY, 5_000);
        add("GREEN_ECHO_BOX", "echo chest (green)", BOOTY, 5_000);
        add("BLUE_ECHO_BOX", "echo chest (blue)", BOOTY, 5_000);
        add("RED_ECHO_BOX", "echo chest (red)", BOOTY, 5_000);
        add("PURPLE_ECHO_BOX", "echo chest (purple)", BOOTY, 5_000);
        add("LAUREL_BOX", "laurel chest", BOOTY, 5_000);
        add("STREUNER_BOOTY_BOX", "streamer chest", BOOTY, 5_000);
        add("CHROMIN_BOX_1", "chromin gate box (1)", EVENTS, 0);
        add("CHROMIN_BOX_2", "chromin gate box (2)", EVENTS, 0);
        add("CHROMIN_BOX_3", "chromin gate box (3)", EVENTS, 0);
        add("DEMON_BOX", "VoT gate box", EVENTS, 0);
        add("TREASURE", "treasure (Mimesis event)", EVENTS, 0);
        add("COSMIC_CACHE", "space cache", EVENTS, 0);
        add("BIRTHDAY", "birthday gift", EVENTS, 0);
        add("mine_3", "mine", NOT_BOXES, 0);
        add("firework", "firework", NOT_BOXES, 0);
        add("UBA_EXPO_BOX", "UBA Expo box", UNKNOWN, 0);
        add("HELIX_BOX", "Helix box", UNKNOWN, 0);
    }

    /** A known type, or {@code null}. */
    public static Box of(String type) {
        return type == null ? null : BOXES.get(type);
    }

    /** All known types, in the list's order (by group). */
    public static List<Box> all() {
        return List.copyOf(BOXES.values());
    }

    /** False for what the game shows in the resource list but cannot be picked up (mines, fireworks). */
    public static boolean collectable(String type) {
        Box b = of(type);
        return b == null || b.collectable();
    }

    /**
     * The client draws several server types with one picture, its id listing them all
     * ({@code box_SOLAR_CLASH,box_MINDFIRE_BEHEMOTH_BOX_2,…} in the client's collectables XML), and the reference bot names a box by
     * the first of them ({@code Box.update}: the asset id up to the first comma, {@code box_} cut off). The server's
     * type → the reference bot's name, for every such group of the client of 2026-11-18.
     */
    private static final Map<String, String> DARKBOT_NAMES = new LinkedHashMap<>();

    private static void group(String first, String... others) {
        for (String o : others) {
            DARKBOT_NAMES.put(o, first);
        }
    }

    static {
        group("FROM_SHIP", "FROM_SPACEBALL", "FUELCAN");
        group("BONUS_BOX", "RAZER_BOX", "ONE_PLAYER", "BONUS_BOX_HOME");
        group("FLOWER", "MAY_FIRST", "FLOWER_EXCLUSIVE");
        group("SOLAR_CLASH", "THE_STINGER", "UBERANNIHILATOR_BOX", "UBERBARRACUDA_BOX", "UBERBATTLERAY_BOX",
                "UBERINTERCEPTOR_BOX", "UBERSABOTEUR_BOX", "MINDFIRE_BEHEMOTH_BOX_1", "MINDFIRE_BEHEMOTH_BOX_2",
                "MINDFIRE_BEHEMOTH_BOX_3", "INVOKE_XVI_BOX_1", "INVOKE_XVI_BOX_2", "INVOKE_XVI_BOX_3");
        group("PET_ONLY_BOX", "WILDPET_BOX");
        group("HITAC", "HITAC_MINION", "HITAC_EASY", "HITAC_MINION_EASY", "HITAC_UNDERBOSS");
        group("BIRTHDAY", "DREADFYRE_HARBINGER_BOX");
        group("TREASURE", "MIMESIS_AI_MINI_BOSS_BOX", "MIMESIS_AI_BOSS_BOX", "MIMESIS_AI_REFLECTOR_BOX",
                "MIMESIS_AI_TERROR_BOX", "MIMESIS_AI_ASSAILANT_BOX", "MIMESIS_AI_RAIDER_BOX", "MIMESIS_AI_HARDY_BOX",
                "MIMESIS_AI_MEDIC_BOX");
        group("STYXUS_BOX", "CHAROPOS_BOX");
        group("GOP_EASY_BOX", "GOP_NORMAL_BOX");
        group("VIRAL_BOX_A", "VIRAL_BOX_AA", "VIRAL_BOX_AAA");
    }

    /**
     * the reference bot's name of a type the server sends, when it differs ({@link #DARKBOT_NAMES}): the reference bot profiles collect the
     * invoke's and the behemoth's boxes as {@code SOLAR_CLASH}, the server sends {@code INVOKE_XVI_BOX_2} and
     * {@code MINDFIRE_BEHEMOTH_BOX_2} (seen live 2026-11-14). {@code null} when none.
     */
    public static String darkBotName(String serverType) {
        if (serverType == null) {
            return null;
        }
        String name = DARKBOT_NAMES.get(serverType);
        if (name == null && (serverType.startsWith("INVOKE_XVI_BOX") || serverType.startsWith("MINDFIRE_BEHEMOTH_BOX"))) {
            return "SOLAR_CLASH";
        }
        return name;
    }

    /**
     * A booty key as the reference bot names it ({@code Stats.BootyKey}), the server's code of its count ({@code 0|A|BK|12},
     * {@code ServerCommands.BOOTY_KEYS_*}) and the chest it opens — the reference plugin's {@code BootyKeyResourceMapper}, whose
     * green key opens the yellow {@code PIRATE_BOOTY_GOLD}.
     */
    public record BootyKey(String name, String code, String box, String title) {
    }

    private static final List<BootyKey> KEYS = List.of(
            new BootyKey("GREEN", "BK", "PIRATE_BOOTY_GOLD", "green keys"),
            new BootyKey("BLUE", "BKB", "PIRATE_BOOTY_BLUE", "blue keys"),
            new BootyKey("RED", "BKR", "PIRATE_BOOTY_RED", "red keys"),
            new BootyKey("SILVER", "BKS", "PIRATE_BOOTY_SILVER", "silver keys"),
            new BootyKey("APOCALYPSE", "BKM", "MASQUE_BOOTY_BOX", "«Apocalypse» keys"),
            new BootyKey("PROMETHEUS", "BKPR", "PROMETHEUS_BOOTY_BOX", "Prometheus keys"),
            new BootyKey("OBSIDIAN_MICROCHIP", "BKBB", "BLACK_BOOTY_BOX", "obsidian microchips"),
            new BootyKey("PROSPEROUS_FRAGMENT", "BKP", "PROSPEROUS_BOOTY_BOX", "prosperity fragments"),
            new BootyKey("ASTRAL", "BKA", "ASTRAL_BOOTY_BOX", "astral keys"),
            new BootyKey("ASTRAL_SUPREME", "BKAP", "ASTRAL_PRIME_BOOTY_BOX", "astral prime keys"),
            new BootyKey("EMPYRIAN", "BKE", "EMPYRIAN_BOOTY_BOX", "empyrean keys"),
            new BootyKey("PERSEUS", "BKPG", "PERSEUS_BLESSING_BOOTY_BOX", "Perseus keys"),
            new BootyKey("LUCENT", "BKL", "LUCENT_ALIEN_EGG_BOOTY_BOX", "«Lucent» keys"),
            new BootyKey("BLACK_LIGHT_CODE", "BKBLC", "UNSTABLE_BLACKLIGHT_CACHE", "Blacklight ciphers"),
            new BootyKey("BLACK_LIGHT_DECODER", "BKBLD", "BLACKLIGHT-CRYPT", "Blacklight decoders"));

    /** the reference plugin's keys, in its order. */
    public static List<BootyKey> bootyKeys() {
        return KEYS;
    }

    /** A key by the reference bot's name ({@code GREEN}), or {@code null}. */
    public static BootyKey bootyKey(String name) {
        return KEYS.stream().filter(k -> k.name().equals(name)).findFirst().orElse(null);
    }

    /** The key that opens a chest of this type (the reference bot's name), or {@code null}. */
    public static BootyKey keyFor(String boxType) {
        return KEYS.stream().filter(k -> k.box().equals(boxType)).findFirst().orElse(null);
    }

    /** The wait the reference bot users set for the type, 0 when none is needed or the type is unknown. */
    public static int waitMs(String type) {
        Box b = of(type);
        return b == null ? 0 : b.waitMs();
    }
}
