package orbit.bot.run;

import com.fasterxml.jackson.databind.JsonNode;
import orbit.config.BotConfig;

/**
 * The invisibility of any config ({@code modules.cloak}, docs/PLAN.md «Invisibility in any config»): {@code on} — a CL04K
 * cloak kept on all the time but in combat, whatever the module (a common collector's «auto cloak»); {@code source} — where a
 * new one comes from when the charges are spent: {@code none} (only turned on), {@code buy} (one CL04K-XS from the shop,
 * the purchases' uridium reserve kept) or {@code craft} (a CL04K-CPU crafted and fitted at the own base nearest of x-1 and
 * x-8, as the behemoth's trip).
 */
public final class CloakSettings {

    public static final String KEY = "cloak";
    public static final String NONE = "none";
    public static final String BUY = "buy";
    public static final String CRAFT = "craft";
    /** The cloak the shop sells cheapest: what {@code buy} buys, at the shop's price of the moment (premium, discounts). */
    public static final String SHOP_CLOAK = "equipment_extra_cpu_cl04k-xs";

    private CloakSettings() {
    }

    private static JsonNode node(BotConfig c) {
        JsonNode n = c == null ? null : c.modules().get(KEY);
        return n != null ? n : com.fasterxml.jackson.databind.node.MissingNode.getInstance();
    }

    /** The cloak kept on but in combat. */
    public static boolean on(BotConfig c) {
        return node(c).path("on").asBoolean(false);
    }

    /** Where a new cloak comes from: {@link #NONE}, {@link #BUY} or {@link #CRAFT}. */
    public static String source(BotConfig c) {
        String s = node(c).path("source").asText(NONE);
        return BUY.equals(s) || CRAFT.equals(s) ? s : NONE;
    }

    /** The shop's cloak bought when the charges are spent. */
    public static boolean buys(BotConfig c) {
        return on(c) && BUY.equals(source(c));
    }

    /** A cloaking CPU crafted and fitted at the base when the charges are spent. */
    public static boolean crafts(BotConfig c) {
        return on(c) && CRAFT.equals(source(c));
    }
}
