package orbit.auth;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import orbit.secrets.SecretMask;

/**
 * The website shop of the logged-in account (the in-game client buys nothing itself; the game's
 * AmmunitionBuyRequest is never sent by it). Facts from an open-source auto-buy reference:
 * <ul>
 *   <li>the ammunition page {@code indexInternal.es?action=internalDock&tpl=internalDockAmmo} carries
 *       {@code Shop.Parameters = {…, "itemData": {"<item id>": {category, code, price, currency, maxAmount…}}}};
 *       currency {@code virtual} = credits, {@code real} = uridium;</li>
 *   <li>a purchase is {@code POST ajax/shop.php} with {@code action=purchase, category, itemId, amount,
 *       level="", selectedName=""} and the page as referer.</li>
 * </ul>
 */
public final class Shop {

    /** One shop offer. {@code price} is per unit (an amount of 1). */
    /**
     * @param maxLevel    the highest level the account may buy now ({@code maxLevel}; a P.E.T. gear's grows with the P.E.T.'s
     *                    level), {@code 0} for an offer without levels
     * @param levelPrices the price per level ({@code levelItemShopData.<n>.price}), empty without levels
     * @param dailyMax    how many the account may buy a day ({@code dailyLimitMax}), {@code 0} for an offer without a limit
     * @param dailyLeft   how many of them are left today ({@code dailyLimitRemaining})
     */
    public record Item(String id, String category, String code, double price, String currency, int maxAmount, int maxLevel,
                       Map<Integer, Double> levelPrices, int dailyMax, int dailyLeft) {

        public Item(String id, String category, String code, double price, String currency, int maxAmount, int maxLevel,
                    Map<Integer, Double> levelPrices) {
            this(id, category, code, price, currency, maxAmount, maxLevel, levelPrices, 0, 0);
        }

        public Item(String id, String category, String code, double price, String currency, int maxAmount) {
            this(id, category, code, price, currency, maxAmount, 0, Map.of());
        }

        static Item of(String id, JsonNode o) {
            Map<Integer, Double> prices = new java.util.TreeMap<>();
            if (o.path("isLevelSetable").asBoolean(false)) {
                o.path("levelItemShopData").properties().forEach(l -> {
                    try {
                        prices.put(Integer.parseInt(l.getKey()), l.getValue().path("price").asDouble(-1));
                    } catch (NumberFormatException e) {
                        // not a level
                    }
                });
            }
            return new Item(id, o.path("category").asText(""), o.path("code").asText(id), o.path("price").asDouble(-1),
                    o.path("currency").asText(""), o.path("maxAmount").asInt(0), prices.isEmpty() ? 0 : o.path("maxLevel").asInt(0),
                    Map.copyOf(prices), o.path("dailyLimitMax").asInt(0), o.path("dailyLimitRemaining").asInt(0));
        }

        public boolean uridium() {
            return "real".equals(currency) || "uridium".equals(currency);
        }
    }

    /** The page's Shop.Parameters is a JavaScript object literal: keys may be unquoted, quotes single. */
    private static final ObjectMapper JSON = com.fasterxml.jackson.databind.json.JsonMapper.builder()
            .enable(com.fasterxml.jackson.core.json.JsonReadFeature.ALLOW_UNQUOTED_FIELD_NAMES)
            .enable(com.fasterxml.jackson.core.json.JsonReadFeature.ALLOW_SINGLE_QUOTES)
            .enable(com.fasterxml.jackson.core.json.JsonReadFeature.ALLOW_TRAILING_COMMA)
            .enable(com.fasterxml.jackson.core.json.JsonReadFeature.ALLOW_NON_NUMERIC_NUMBERS)
            .enable(com.fasterxml.jackson.core.json.JsonReadFeature.ALLOW_UNESCAPED_CONTROL_CHARS)
            .build();
    static final String AMMO_PAGE = "/indexInternal.es?action=internalDock&tpl=internalDockAmmo";
    static final String START_PAGE = "/indexInternal.es?action=internalStart";

    private final HttpSession http;
    private final String origin;

    /** @param origin the account's site, e.g. {@code https://int1.darkorbit.com} ({@link GameSession#host}) */
    public Shop(HttpSession http, String origin) {
        this.http = http;
        this.origin = origin;
    }

    static final String BOOSTER_PAGE = "/indexInternal.es?action=internalDock&tpl=internalDockBooster";

    /** Booster offers by shop id (numbers; their {@code code} is {@code DMG-B01} and alike). */
    public Map<String, Item> boosters() throws IOException {
        return page(BOOSTER_PAGE);
    }

    /** Ammunition offers by item id. */
    public Map<String, Item> ammunition() throws IOException {
        return page(AMMO_PAGE);
    }

    private Map<String, Item> page(String path) throws IOException {
        HttpSession.Response r = http.get(origin + path, origin + START_PAGE);
        if (r.status() != 200) {
            throw new IOException("the shop replied " + r.status());
        }
        try {
            return parse(r.body());
        } catch (IOException e) {
            keep(r.body());
            throw new IOException(e.getMessage() + " (page saved in " + LAST_PAGE + ")", e);
        }
    }

    /** When each tab's page was last kept after a refused purchase (not more often than once an hour per tab). */
    private static final Map<String, Long> KEPT_AT = new java.util.concurrent.ConcurrentHashMap<>();

    /**
     * After a purchase the server answered with an error status, the tab's page as it is now, for a look at the offer
     * (live 2026-12-06: the Moth formation answered 500 with an empty body on nine starters, though two had bought it
     * the same way on 2026-12-01): {@code local/debug/shop-<tab>-<time>.html}, owner-only; once an hour per tab.
     */
    private String keepTab(String tab) {
        long now = System.currentTimeMillis();
        Long last = KEPT_AT.get(tab);
        if (last != null && now - last < 3_600_000L) {
            return null;
        }
        KEPT_AT.put(tab, now);
        try {
            HttpSession.Response p = http.get(origin + tabPage(tab), origin + START_PAGE);
            java.nio.file.Path f = java.nio.file.Path.of("local", "debug", "shop-" + tab + "-"
                    + java.time.LocalTime.now().withNano(0).toString().replace(":", "") + ".html");
            java.nio.file.Files.createDirectories(f.getParent());
            java.nio.file.Files.writeString(f, p.body() == null ? "" : p.body());
            try {
                java.nio.file.Files.setPosixFilePermissions(f,
                        java.nio.file.attribute.PosixFilePermissions.fromString("rw-------"));
            } catch (UnsupportedOperationException ignored) {
                // not a POSIX file system
            }
            return f.toString();
        } catch (IOException | RuntimeException e) {
            return null;
        }
    }

    /** Where a shop page that could not be read is kept for a look (local, owner-only). */
    static final java.nio.file.Path LAST_PAGE = java.nio.file.Path.of("local", "shop-last-page.html");

    private static void keep(String body) {
        try {
            java.nio.file.Files.createDirectories(LAST_PAGE.getParent());
            java.nio.file.Files.writeString(LAST_PAGE, body == null ? "" : body);
            try {
                java.nio.file.Files.setPosixFilePermissions(LAST_PAGE,
                        java.nio.file.attribute.PosixFilePermissions.fromString("rw-------"));
            } catch (UnsupportedOperationException ignored) {
                // not a POSIX file system
            }
        } catch (IOException ignored) {
            // only a diagnostic
        }
    }

    /** The page of a shop tab ({@code Ships}, {@code Laser}, {@code Generator}, {@code Drones}…). */
    public static String tabPage(String tab) {
        return "/indexInternal.es?action=internalDock&tpl=internalDock" + tab;
    }

    /**
     * The shop tab where an item is sold, by its loot id ({@code ship_…} Ships, {@code equipment_weapon_…} Laser,
     * {@code equipment_generator_…} Generator, {@code drone_…} Drones, {@code equipment_petgear_…} and the P.E.T. {@code pet_…} PetGear); {@code null} for
     * other items.
     */
    public static String tabOf(String loot) {
        if (loot.startsWith("ship_")) {
            return "Ships";
        }
        if (loot.startsWith("equipment_weapon_")) {
            return "Laser";
        }
        if (loot.startsWith("equipment_generator_")) {
            return "Generator";
        }
        if (loot.startsWith("drone_")) {
            return "Drones";
        }
        if (loot.startsWith("equipment_petgear_") || loot.startsWith("pet_")) {
            return "PetGear"; // the P.E.T. itself is sold among its gears (2026-11-28: no tab for pet_pet10, five accounts stood at it)
        }
        return null;
    }

    /**
     * A tab's offers by the item's loot id: the shop's own key is not always it (drones are {@code "1"} Flax, {@code "2"}
     * Iris; the loot id is {@code imageVars.loot_id}, 2026-11-25 int1). Packages are left out.
     */
    public Map<String, Item> byLoot(String tab) throws IOException {
        HttpSession.Response r = http.get(origin + tabPage(tab), origin + START_PAGE);
        if (r.status() != 200) {
            throw new IOException("the shop replied " + r.status());
        }
        return parseByLoot(r.body());
    }

    static Map<String, Item> parseByLoot(String html) throws IOException {
        Map<String, Item> out = new LinkedHashMap<>();
        itemData(html).properties().forEach(e -> {
            JsonNode o = e.getValue();
            if (o.path("isPaymentItem").asBoolean(false) || e.getKey().startsWith("package_")) {
                return;
            }
            String loot = o.path("imageVars").path("loot_id").asText(e.getKey());
            // the offer keyed by the item itself wins over another one showing the same item (an event's or a sale's
            // copy on the tab): the formations' purchases answered 500 from 2026-12-02 on, the first offer of the loot
            // taken; the drones keep their own numbered keys («1» Flax, «2» Iris)
            if (e.getKey().equals(loot)) {
                out.put(loot, Item.of(e.getKey(), o));
            } else {
                out.putIfAbsent(loot, Item.of(e.getKey(), o));
            }
        });
        return out;
    }

    /**
     * The request a purchase sends, as the shop page's own script builds it ({@code resources/js/shop.js}
     * {@code processPurchase}); for the leveling log before anything is bought.
     */
    public static Map<String, String> purchaseForm(Item item, int amount) {
        return purchaseForm(item, amount, 0);
    }

    /** The name a bought P.E.T. gets (the shop asks for one; it can be changed in the game). */
    static final String PET_NAME = "Pet";

    /** As above with the level chosen in the page's level selector ({@code 0}: none — an offer without levels). */
    public static Map<String, String> purchaseForm(Item item, int amount, int level) {
        Map<String, String> form = new LinkedHashMap<>();
        form.put("action", "purchase");
        form.put("category", item.category());
        form.put("itemId", item.id());
        form.put("amount", String.valueOf(amount));
        form.put("level", level > 0 ? String.valueOf(level) : "");
        // the page's name field (itemName, 1–16 characters): the site refuses a P.E.T. without a name (2026-11-28 int1:
        // the site's «the P.E.T. name must have 1 to 16 characters!»)
        form.put("selectedName", "pet".equals(item.category()) ? PET_NAME : "");
        return form;
    }

    /**
     * True when a purchase answer refuses: the page's script reads {@code result} — {@code "error"} with a {@code message},
     * {@code "success"} otherwise ({@code shop.js onPurchaseSuccess}).
     */
    public static boolean refused(String answer) {
        try {
            JsonNode n = JSON.readTree(answer);
            return !"success".equals(n.path("result").asText(""));
        } catch (IOException e) {
            // a shortened answer (the log keeps 400 characters) is no JSON: its own words then (live 2026-11-25: a
            // purchase that went through was logged as refused)
            return !answer.replace(" ", "").contains("\"result\":\"success\"");
        }
    }

    /**
     * Buys {@code amount} units of an offer of a shop tab ({@link #tabPage}), the tab's page as referer as the page itself
     * sends it; returns the shop's answer (short, secrets masked). {@link #refused} tells a refusal.
     */
    public String purchase(Item item, int amount, String tab) throws IOException {
        return purchase(item, amount, tab, 0);
    }

    /** As above at a level of the offer ({@code 0}: none). */
    public String purchase(Item item, int amount, String tab, int level) throws IOException {
        Map<String, String> form = purchaseForm(item, amount, level);
        HttpSession.Response r = http.postAjax(origin + "/ajax/shop.php", form, origin + tabPage(tab));
        String body = r.body() == null ? "" : r.body().strip();
        if (r.status() != 200) {
            String kept = keepTab(tab);
            throw new IOException("purchase: answer " + r.status() + bodyTail(body) + "; sent " + form
                    + (kept == null ? "" : "; tab page saved in " + kept));
        }
        return SecretMask.mask(body.length() > 400 ? body.substring(0, 400) + "…" : body);
    }

    /** Buys {@code amount} units; returns the shop's answer (short, secrets masked). */
    public String purchase(Item item, int amount) throws IOException {
        Map<String, String> form = new LinkedHashMap<>();
        form.put("action", "purchase");
        form.put("category", item.category());
        form.put("itemId", item.id());
        form.put("amount", String.valueOf(amount));
        form.put("level", "");
        form.put("selectedName", "");
        HttpSession.Response r = http.postAjax(origin + "/ajax/shop.php", form, origin + AMMO_PAGE);
        String body = r.body() == null ? "" : r.body().strip();
        if (r.status() != 200) {
            throw new IOException("purchase: answer " + r.status() + bodyTail(body));
        }
        String shortBody = body.length() > 300 ? body.substring(0, 300) + "…" : body;
        return SecretMask.mask(shortBody);
    }

    /**
     * A refused purchase's own words for the log, short and masked (live 2026-12-06: the Moth formation answered 500 on
     * every starter for hours and the log showed the code alone).
     */
    static String bodyTail(String body) {
        if (body == null || body.isBlank()) {
            return "";
        }
        String b = body.replaceAll("<[^>]*>", " ").replaceAll("\\s+", " ").strip();
        return b.isEmpty() ? "" : ": " + SecretMask.mask(b.length() > 200 ? b.substring(0, 200) + "…" : b);
    }

    /** True if the shop's answer reports an error ({@code "isError":1}, or an error text). */
    public static boolean isError(String answer) {
        try {
            JsonNode n = JSON.readTree(answer);
            return n.path("isError").asInt(0) != 0 || n.path("error").asBoolean(false);
        } catch (IOException e) {
            return answer.toLowerCase().contains("error");
        }
    }

    /** The offers in a shop page's {@code Shop.Parameters} JSON. */
    static Map<String, Item> parse(String html) throws IOException {
        JsonNode items = itemData(html);
        Map<String, Item> out = new LinkedHashMap<>();
        items.properties().forEach(e -> {
            JsonNode o = e.getValue();
            if (o.path("isPaymentItem").asBoolean(false)) {
                return; // bought with real money
            }
            out.put(e.getKey(), Item.of(e.getKey(), o));
        });
        return out;
    }

    /** The {@code itemData} of a shop page's {@code Shop.Parameters}. */
    private static JsonNode itemData(String html) throws IOException {
        int at = html.indexOf("Shop.Parameters");
        int start = at < 0 ? -1 : html.indexOf('{', at);
        if (start < 0) {
            throw new IOException("the shop page has no Shop.Parameters");
        }
        int depth = 0;
        int end = -1;
        boolean inString = false;
        char quote = '"';
        for (int i = start; i < html.length(); i++) {
            char ch = html.charAt(i);
            if (inString) {
                if (ch == '\\') {
                    i++;
                } else if (ch == quote) {
                    inString = false;
                }
            } else if (ch == '"' || ch == '\'') {
                inString = true;
                quote = ch;
            } else if (ch == '{') {
                depth++;
            } else if (ch == '}' && --depth == 0) {
                end = i;
                break;
            }
        }
        if (end < 0) {
            throw new IOException("Shop.Parameters not parsed");
        }
        return JSON.readTree(html.substring(start, end + 1)).path("itemData");
    }
}
