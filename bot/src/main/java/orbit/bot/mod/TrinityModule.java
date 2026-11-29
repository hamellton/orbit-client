package orbit.bot.mod;

import orbit.world.WorldSnapshot;

/**
 * Trinity's OS module (Orbital Sweeper, docs/CANNONS.md §6): what to pay next. The module is upgraded on every account and
 * an upgrade under way is skipped with Xyralith (user's choice, 2026-11-30); the cost is the one the server names in
 * {@code TrinityTrialsDropLevelCommand}, paid only in Quantum-prisms for an upgrade and only in Xyralith for a skip — never
 * uridium, whatever the server asks.
 */
public final class TrinityModule {

    public static final String PRISM = "resource_collectable_quantum-prism";
    public static final String XYRALITH = "resource_collectable_xyralith";

    /** What to do with the module now. */
    public enum Step { UPGRADE, SKIP, NONE }

    private TrinityModule() {
    }

    /**
     * @param upgrade the config lets the module be upgraded ({@code trinityUpgrade}, on by default)
     * @param skip    the config lets an upgrade be skipped with Xyralith ({@code trinitySkip}, on by default)
     */
    public static Step next(WorldSnapshot.TrinityLevel l, boolean upgrade, boolean skip) {
        if (l == null || l.costLootAmount() <= 0 || l.lootAmount() < l.costLootAmount()) {
            return Step.NONE;
        }
        if (!l.building() && !l.max() && upgrade && PRISM.equals(l.costLootId())) {
            return Step.UPGRADE;
        }
        if (l.building() && l.buildSeconds() > 0 && skip && XYRALITH.equals(l.costLootId())) {
            return Step.SKIP;
        }
        return Step.NONE;
    }
}
