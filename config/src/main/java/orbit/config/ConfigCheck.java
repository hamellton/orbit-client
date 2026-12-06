package orbit.config;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import orbit.world.maps.MapCatalog;

/**
 * Checks a config before the bot starts with it: errors stop the start (with a clear message),
 * warnings are shown and logged.
 */
public final class ConfigCheck {

    public enum Level { ERROR, WARNING }

    public record Problem(Level level, String message) {

        @Override
        public String toString() {
            return (level == Level.ERROR ? "error: " : "warning: ") + message;
        }
    }

    /** Cubikons live on the x-6 maps. */
    static final Set<Integer> CUBIKON_MAPS = Set.of(18, 22, 26);

    private ConfigCheck() {
    }

    public static List<Problem> check(BotConfig c, MapCatalog maps) {
        List<Problem> out = new ArrayList<>();
        MapCatalog.MapInfo map = maps.info(c.general().workingMap());
        boolean gate = c.module() == BotConfig.Module.GALAXY_GATE || c.module() == BotConfig.Module.LOW;
        if (!map.known() && !gate) {
            out.add(error("working map " + c.general().workingMap() + " unknown"));
        }
        switch (c.module()) {
            case UNSUPPORTED -> out.add(error("module "
                    + c.extra().getOrDefault(ProfileImport.PREFIX + "module", Json.MAPPER.getNodeFactory().textNode("?")).asText() + " is not supported"));
            case KILL, KILL_COLLECT -> {
                long targets = c.npcs().values().stream().filter(n -> n.kill() && n.appliesOn(map.id())).count();
                if (targets == 0) {
                    out.add(error("on " + map.name() + " no NPC selected"));
                }
            }
            case CUBIKON -> {
                com.fasterxml.jackson.databind.JsonNode cs = c.modules().get(BotConfig.Module.CUBIKON.key());
                boolean mapsChosen = cs != null && cs.path("maps").isArray() && !cs.path("maps").isEmpty();
                if (!mapsChosen && !CUBIKON_MAPS.contains(map.id())) {
                    out.add(warning("Cubikons spawn on 1-6, 2-6, 3-6, but the map is " + map.name()));
                }
                BotConfig.NpcRule cube = c.npcs().get("-=[ Cubikon ]=-");
                if (cube != null && !cube.kill()) {
                    out.add(error("Cubikon is marked «do not attack» in the NPC list"));
                }
            }
            case BEHEMOTH -> {
                BotConfig.NpcRule b = c.npcs().get("\\\\ Mindfire Behemoth //");
                if (b != null && !b.kill()) {
                    out.add(error("Mindfire Behemoth is marked «do not attack» in the NPC list"));
                }
                behemothTrain(c, out);
            }
            case GALAXY_GATE -> {
                if (!c.modules().containsKey(BotConfig.Module.GALAXY_GATE.key())) {
                    out.add(error("no gate set"));
                }
            }
            case MIMESIS -> {
                // on the base the escort map is lost: the server lets nobody back in (docs/MIMESIS.md)
                if (!"SPOT".equalsIgnoreCase(c.safety().revive())) {
                    out.add(warning("Mimesis: revive is not «on the spot» — after death at the base you won't be let back onto the escort map"
                            + " («Safety» tab)"));
                }
            }
            case LOW -> {
                com.fasterxml.jackson.databind.JsonNode ls = c.modules().get(BotConfig.Module.LOW.key());
                String leader = ls == null ? "" : ls.path("leader").asText("").strip();
                int helpers = ls == null || !ls.path("helpers").isArray() ? 0 : ls.path("helpers").size();
                if (helpers > 0) {
                    // the leader's crew (docs/LOW.md §11): the one running the config leads, the helpers are accounts
                    if (helpers + 1 < 3) {
                        out.add(warning("LoW: the gate admits a group of 3 or more, but with helpers it is " + (helpers + 1)));
                    }
                } else {
                    if (leader.isEmpty()) {
                        out.add(error("LoW: no helpers chosen («LoW» tab)"));
                    }
                    int members = ls == null || !ls.path("members").isArray() ? 0 : ls.path("members").size();
                    if (!leader.isEmpty() && members + 1 < 3) {
                        out.add(warning("LoW: the gate admits a group of 3 or more, but the list has " + (members + 1)));
                    }
                }
            }
            default -> {
            }
        }
        if (c.module() != BotConfig.Module.COLLECT && c.loot().ammo() == null) {
            out.add(warning("ammo not set — the one selected in the game will be used"));
        }
        BotConfig.Safety s = c.safety();
        if (s.repairHpMin() > s.repairHpMax()) {
            out.add(error("repair threshold " + pct(s.repairHpMin()) + " is above «repaired» "
                    + pct(s.repairHpMax())));
        }
        if (s.repairHpMin() <= 0.05) {
            out.add(warning("repair at HP below " + pct(s.repairHpMin()) + " — the ship will keep dying"));
        }
        if (s.maxDeaths() <= 0) {
            out.add(warning("deaths are not limited — the bot will not stop"));
        }
        if (c.pet().enabled() && c.pet().gear() == null) {
            out.add(warning("pet is on, but no mode chosen — it will be «Guard»"));
        }
        return out;
    }

    public static boolean hasErrors(List<Problem> problems) {
        return problems.stream().anyMatch(p -> p.level() == Level.ERROR);
    }

    private static Problem error(String m) {
        return new Problem(Level.ERROR, m);
    }

    private static Problem warning(String m) {
        return new Problem(Level.WARNING, m);
    }

    /** The train settings differing from the tested ones ({@link BehemothProven}) — said, not forbidden. */
    private static void behemothTrain(BotConfig c, List<Problem> out) {
        com.fasterxml.jackson.databind.JsonNode m = c.modules().get(BotConfig.Module.BEHEMOTH.key());
        if (m == null || !m.path("trainMode").asBoolean(false)) {
            return;
        }
        String fix = " (tested values — in the «Behemoth» tab, fine tuning, «Combat»)";
        int limit = m.path("trainEnemyLimit").asInt(BehemothProven.TRAIN_LIMIT);
        if (limit == 0) {
            out.add(warning("behemoth among trains: does not leave the crowd — with 13–15 enemies it dies with no reward" + fix));
        } else if (limit != BehemothProven.TRAIN_LIMIT) {
            out.add(warning("behemoth among trains: leaves with enemies above " + limit + ", tested "
                    + BehemothProven.TRAIN_LIMIT + fix));
        }
        if (m.path("waitInZone").asBoolean(false)) {
            java.util.List<Integer> maps = new java.util.ArrayList<>();
            m.path("maps").forEach(x -> maps.add(x.asInt()));
            if (maps.isEmpty()) {
                maps.addAll(java.util.List.of(306, 307, 308));
            }
            for (int id : maps) {
                BotConfig.Zones z = c.zones().get(id);
                if (z == null || z.preferred() == null || z.preferred().isEmpty()) {
                    out.add(warning("behemoth: map " + id + " has no preferred zone — it will wait at the"
                            + " default point («Zones» tab)"));
                }
            }
        }
        if (!m.path("trainAtLocator").asBoolean(true)) {
            out.add(warning("behemoth among trains: the crowd at the locator point is not counted" + fix));
        }
        if (!m.path("leaveSkipped").asBoolean(true)) {
            out.add(warning("behemoth among trains: a skipped map is not left at once" + fix));
        }
        if (m.path("useEmp").asBoolean(true) && !m.path("empOnlyPlayers").asBoolean(true)) {
            out.add(warning("behemoth: EMP also when only NPCs are shooting — it will be wasted" + fix));
        }
    }

    private static String pct(double v) {
        return Math.round(v * 100) + "%";
    }
}
