package orbit.bot.mod;

import com.fasterxml.jackson.databind.JsonNode;

/**
 * The fast way through the galaxy gates, the reference bot's GalaxyModule (CarnagePluginPlus, profile {@code ABG.json}), as an
 * addition to the gate module's own way ({@code modules.gate.fast}, off by default; docs/GALAXY-GATES.md §15). The
 * plugin's code is obfuscated: the behaviour is rebuilt from its options' own descriptions and the profile's values,
 * which are the defaults here.
 *
 * @param enabled         the tick in the config: off — the gate module exactly as before
 * @param startX          where the ship waits for the wave, a share of the map's width (START_POSITION_X 0.33)
 * @param startY          …and of its height (START_POSITION_Y 0.28)
 * @param hardLock        the target kept till it dies once its HP is this low (HARD_LOCK_PERCENT 0.2; 0 = off)
 * @param commitReduction the circle this much tighter round a target below 25 % (COMMIT_RADIUS_REDUCTION 0.05, at most
 *                        half)
 * @param switchCooldownMs no new target sooner than this after the last switch (TARGET_SWITCH_COOLDOWN 0 s)
 * @param cornerAbort     an NPC this near the map's top-left or bottom-right corner is left for one outside, the hard
 *                        lock broken (CORNER_ABORT_DISTANCE 1 500; 0 = off)
 * @param factualFloor    the circle's point never deeper inside the radius than {@code floorTolerance}
 *                        (USE_FACTUAL_DISTANCE_FLOOR, FACTUAL_DISTANCE_TOLERANCE 10)
 * @param floorTolerance  see {@code factualFloor}
 * @param fightBoxRadius  in a fight a box this near the ship is picked up (KILLING_COLLECT_RADIUS 150)
 * @param awayBoxRadius   no NPC to fight this near the ship — its boxes are picked up first (NPC_AWAY_COLLECT_RADIUS
 *                        3 000; 0 = off)
 * @param railPull        how hard a rail draws the circle's point to itself (RAIL_PULL 3.0)
 * @param rail1           the rail of NPCs flagged {@code CUSTOM_RAIL}
 * @param rail2           the rail of NPCs flagged {@code CUSTOM_RAIL_2}
 */
public record GateFast(boolean enabled, double startX, double startY, double hardLock, double commitReduction,
                       long switchCooldownMs, double cornerAbort, boolean factualFloor, double floorTolerance,
                       double fightBoxRadius, double awayBoxRadius, double railPull, Rail rail1, Rail rail2) {

    /** HP below which a hard-locked target is chased with the tighter circle (the option's text: «at HP < 25 %»). */
    public static final double COMMIT_HP = 0.25;
    /** The commit's reduction is clamped to this (the option's text: «clamped to 50 % max»). */
    public static final double COMMIT_MAX = 0.5;

    /**
     * A rail: the ship's circle drawn to a fixed ring of the map (its centre a share of the map's size) instead of
     * following the NPC only; {@code approach} — the circle's way turned toward the rail's centre.
     */
    public record Rail(boolean on, boolean approach, double x, double y, double radius) {

        static Rail of(JsonNode n, boolean on) {
            return new Rail(n.path("on").asBoolean(on), n.path("approach").asBoolean(true), n.path("x").asDouble(0.5),
                    n.path("y").asDouble(0.5), n.path("radius").asDouble(3_000));
        }

        /** The rail's centre on a map of this size. */
        public double[] centre(double width, double height) {
            return new double[] {width * x, height * y};
        }
    }

    /** The settings of {@code modules.gate} → its {@code fast} part (the reference bot's profile values where unset). */
    public static GateFast of(JsonNode gate) {
        JsonNode f = gate.path("fast");
        return new GateFast(f.path("enabled").asBoolean(false), f.path("startX").asDouble(0.33),
                f.path("startY").asDouble(0.28), f.path("hardLock").asDouble(0.2), f.path("commitReduction").asDouble(0.05),
                Math.round(f.path("switchCooldownSec").asDouble(0) * 1000), f.path("cornerAbort").asDouble(1_500),
                f.path("factualFloor").asBoolean(true), f.path("floorTolerance").asDouble(10),
                f.path("fightBoxRadius").asDouble(150), f.path("awayBoxRadius").asDouble(3_000),
                f.path("railPull").asDouble(3.0), Rail.of(f.path("rail1"), true), Rail.of(f.path("rail2"), false));
    }

    /** Where the ship waits for the next wave on a map of this size. */
    public double[] start(double width, double height) {
        return new double[] {width * clamp01(startX), height * clamp01(startY)};
    }

    /** The point lies within {@link #cornerAbort} of the map's top-left (0, 0) or bottom-right corner. */
    public boolean inCorner(double x, double y, double width, double height) {
        return cornerAbort > 0 && (Math.hypot(x, y) <= cornerAbort || Math.hypot(width - x, height - y) <= cornerAbort);
    }

    /** The circle's radius round a target at {@code hp}: tighter below {@link #COMMIT_HP} unless the NPC is «no rush». */
    public double commitRadius(double radius, double hp, boolean noRush) {
        if (noRush || hardLock <= 0 || hp < 0 || hp >= COMMIT_HP) {
            return radius;
        }
        return radius * (1 - Math.max(0, Math.min(COMMIT_MAX, commitReduction)));
    }

    /** The circle's distance from the target, no deeper inside {@code radius} than the floor allows. */
    public double floor(double rr, double radius) {
        return factualFloor ? Math.max(rr, radius - Math.max(0, floorTolerance)) : rr;
    }

    /**
     * The circle's point drawn toward the rail's ring: the nearest point of the ring, by {@code pull / (pull + 1)} of
     * the way (pull 3 — three quarters; the plugin's own formula is not known, only «higher = stronger pull»).
     */
    public static double[] toRail(double px, double py, double[] centre, double ringRadius, double pull) {
        double dx = px - centre[0];
        double dy = py - centre[1];
        double d = Math.hypot(dx, dy);
        if (d < 1 || pull <= 0) {
            return new double[] {px, py};
        }
        double qx = centre[0] + dx / d * ringRadius;
        double qy = centre[1] + dy / d * ringRadius;
        double k = pull / (pull + 1);
        return new double[] {px + (qx - px) * k, py + (qy - py) * k};
    }

    private static double clamp01(double v) {
        return Math.max(0, Math.min(1, v));
    }
}
