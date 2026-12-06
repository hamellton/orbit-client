package orbit.bot.mod;

import com.fasterxml.jackson.databind.JsonNode;
import orbit.bot.run.BotContext;
import orbit.world.WorldSnapshot;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Rockets and mines in a fight with a player (the reference bot's Follow module: ice rocket, DCR-250, PLD-8 by the target's hull,
 * SLM-01 / DDM-01 mines — what a follower in a Behemoth train uses beside the leader; user's wish 2026-12-06). Settings of
 * the Behemoth module, all off by default:
 * <ul>
 *   <li>{@code supportIce} + {@code supportIcePercent} — R-IC3 (cold wave) when the target's hull is at or below it;</li>
 *   <li>{@code supportDcr} + {@code supportDcrPercent} — DCR-250 (slows it), the same way;</li>
 *   <li>{@code supportPld} + {@code supportPldPercent} — PLD-8 (its lasers off for a while), the same way;</li>
 *   <li>{@code supportMine} + {@code supportMineItem} + {@code supportMineEnemies} — the mine when at least that many
 *   enemy players are within 500 of the ship.</li>
 * </ul>
 * One item a press, a person's pause between presses; an item is pressed only when the game shows it ready (in stock,
 * not running or cooling down), so the game's own cooldowns decide how often.
 */
final class PlayerSupport {

    private static final Logger log = LoggerFactory.getLogger(PlayerSupport.class);

    static final String ICE = "ammunition_specialammo_r-ic3";
    static final String DCR = "ammunition_specialammo_dcr-250";
    static final String PLD = "ammunition_specialammo_pld-8";
    static final String SLM = "ammunition_mine_slm-01";
    /** Enemy players this close count for a mine. */
    static final double MINE_RADIUS = 500;
    /** Between two presses of any support item. */
    static final long GAP_NS = 2_500_000_000L;

    private final BotContext ctx;
    private long nextAt;

    PlayerSupport(BotContext ctx) {
        this.ctx = ctx;
    }

    /** A press when one is due; {@code target} is the player being fought (selected, in range), {@code enemies} near us. */
    void tick(JsonNode s, WorldSnapshot w, WorldSnapshot.Ship target, int enemiesNear) {
        long now = ctx.now();
        if (s == null || now < nextAt) {
            return;
        }
        double hull = target == null || !target.health().known() ? -1 : target.health().hpPercent();
        String item = null;
        String why = null;
        if (target != null && hull >= 0) {
            if (on(s, "supportIce") && hull * 100 <= num(s, "supportIcePercent", 100) && ready(w, ICE)) {
                item = ICE;
            } else if (on(s, "supportDcr") && hull * 100 <= num(s, "supportDcrPercent", 88) && ready(w, DCR)) {
                item = DCR;
            } else if (on(s, "supportPld") && hull * 100 <= num(s, "supportPldPercent", 90) && ready(w, PLD)) {
                item = PLD;
            }
            if (item != null) {
                why = "at " + target.name() + ", hull " + Math.round(hull * 100) + "%";
            }
        }
        if (item == null && on(s, "supportMine") && enemiesNear >= Math.max(1, (int) num(s, "supportMineEnemies", 1))) {
            String mine = s.path("supportMineItem").asText(SLM);
            if (ready(w, mine)) {
                item = mine;
                why = "enemies within " + (int) MINE_RADIUS + ": " + enemiesNear;
            }
        }
        if (item == null) {
            return;
        }
        nextAt = now + GAP_NS + ctx.react(200, 900);
        log.info("Support: {} — {}", orbit.config.ItemCatalog.label(item), why);
        ctx.actions().useItem(item);
    }

    /** In stock and neither running nor cooling down, as the item bar shows it. */
    static boolean ready(WorldSnapshot w, String id) {
        WorldSnapshot.Item it = w.items().get(id);
        return it != null && it.counter() > 0
                && it.timerState() != orbit.protocol.gen.TimerStateModule.TIMERSTATE_ACTIVE
                && it.timerState() != orbit.protocol.gen.TimerStateModule.TIMERSTATE_COOLING_DOWN;
    }

    private static boolean on(JsonNode s, String key) {
        return s.path(key).asBoolean(false);
    }

    private static double num(JsonNode s, String key, double def) {
        JsonNode n = s.path(key);
        return n.isNumber() ? n.asDouble() : def;
    }
}
