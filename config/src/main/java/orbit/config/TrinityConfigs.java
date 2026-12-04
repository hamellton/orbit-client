package orbit.config;

import com.fasterxml.jackson.databind.JsonNode;

/**
 * Which configs may run the daily Trinity Trials (docs/GALAXY-GATES.md §14): the gate module with Trinity Trials alone on
 * its list of gates — any other gate would send the ship to a portal instead.
 */
public final class TrinityConfigs {

    private TrinityConfigs() {
    }

    /** {@code null}: the config fits; else why not (Russian, for the window and the log). */
    public static String problem(BotConfig c) {
        if (c == null) {
            return "config not read";
        }
        if (c.module() != BotConfig.Module.GALAXY_GATE) {
            return "module is not «Gates»";
        }
        JsonNode gates = c.modules().get(BotConfig.Module.GALAXY_GATE.key()) == null ? null
                : c.modules().get(BotConfig.Module.GALAXY_GATE.key()).path("gates");
        int trinity = 0;
        if (gates != null && gates.isArray()) {
            for (JsonNode e : gates) {
                String key = e.isTextual() ? e.asText() : e.path("gate").asText("");
                boolean on = e.isTextual() || e.path("on").asBoolean(true);
                if (!on) {
                    continue;
                }
                if (!"trinity".equals(key)) {
                    return "the gate list has more than Trinity Trials";
                }
                trinity++;
            }
        }
        return trinity == 0 ? "no Trinity Trials in the gate list" : null;
    }

    public static boolean fits(BotConfig c) {
        return problem(c) == null;
    }
}
