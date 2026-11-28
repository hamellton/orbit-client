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
            return "конфиг не прочитан";
        }
        if (c.module() != BotConfig.Module.GALAXY_GATE) {
            return "модуль не «Врата»";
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
                    return "в списке врат есть не только Trinity Trials";
                }
                trinity++;
            }
        }
        return trinity == 0 ? "в списке врат нет Trinity Trials" : null;
    }

    public static boolean fits(BotConfig c) {
        return problem(c) == null;
    }
}
