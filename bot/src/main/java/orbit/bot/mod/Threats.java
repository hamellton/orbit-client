package orbit.bot.mod;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import orbit.bot.run.BotContext;
import orbit.config.BotConfig;
import orbit.world.WorldSnapshot;
import orbit.world.maps.MapCatalog;

/**
 * How safe a point is to be in during a fight (docs/FIGHT-MOVEMENT.md, Д2): 0 is clear, lower is worse,
 * {@link #BLOCKED} is never. the reference bot steers its circle off other NPCs' radii; this adds who is dangerous:
 * <ul>
 *   <li>other NPCs by how deep the point is inside their radius — most for those shooting the ship now, then for
 *       the kinds seen attacking first (learned here), little for the rest: they shoot only when touched
 *       (the user, 2026-11-12);</li>
 *   <li>enemy players within their reach;</li>
 *   <li>never: off the map's edge, the avoided zone, the danger circles (offenders, clan stations), mines,
 *       no-access zones;</li>
 *   <li>outside the preferred zone while the ship is in it.</li>
 * </ul>
 */
public final class Threats {

    static final double BLOCKED = -1e9;
    /** The ship keeps this far from the map's edge. */
    static final double MARGIN = 500;
    private final double margin;
    /** An enemy player's reach. */
    static final double PLAYER_REACH = 700;
    static final double MINE_KEEP = 300;
    /** Weights of a point's depth inside an NPC's radius. */
    static final double SHOOTING_US = 3;
    static final double AGGRESSIVE = 2;
    static final double QUIET = 0.4;
    /** An NPC shooting the ship is kept off this much beyond its radius. */
    static final double SHOOTER_EXTRA = 250;

    /** NPC kinds seen shooting the ship first (it was not shooting them): they attack on sight. */
    private static final Set<String> AGGRESSIVE_KINDS = ConcurrentHashMap.newKeySet();
    /**
     * Kept across runs (live 2026-11-13 on 3-BL: after each restart Attend IX and Steadfast III counted as quiet until
     * they shot again, and the circle flew by them).
     */
    private static final java.nio.file.Path FILE = java.nio.file.Path.of("local", "npc-aggressive.json");
    private static volatile boolean onDisk;

    /** The app keeps the kinds learned; tests do not. */
    public static synchronized void keepOnDisk() {
        onDisk = true;
        try {
            if (java.nio.file.Files.exists(FILE)) {
                new com.fasterxml.jackson.databind.ObjectMapper().readTree(FILE.toFile())
                        .forEach(n -> AGGRESSIVE_KINDS.add(n.asText()));
            }
        } catch (java.io.IOException e) {
            // learned again
        }
    }

    private static void save() {
        if (!onDisk) {
            return;
        }
        try {
            java.nio.file.Files.createDirectories(FILE.toAbsolutePath().getParent());
            new com.fasterxml.jackson.databind.ObjectMapper().writerWithDefaultPrettyPrinter()
                    .writeValue(FILE.toFile(), new java.util.TreeSet<>(AGGRESSIVE_KINDS));
        } catch (java.io.IOException e) {
            // kept for this run
        }
    }

    private final BotContext ctx;
    private final WorldSnapshot w;
    private final BotConfig c;
    private final int targetId;
    private final MapCatalog.MapInfo map;
    private final BotConfig.ZoneGrid preferred;
    private final BotConfig.ZoneGrid avoided;
    private final boolean inPreferred;
    private final Set<Integer> group = new java.util.HashSet<>();

    Threats(BotContext ctx, WorldSnapshot w, BotConfig c, int targetId) {
        this.ctx = ctx;
        this.w = w;
        this.c = c;
        this.targetId = targetId;
        WorldSnapshot.Hero h = w.hero();
        this.map = ctx.maps().info(h.mapId());
        // a galaxy gate: the reference bot's canMove — only off the map is no place (its NPCs end in the corners: live 2026-11-15 on
        // gb2, GG β, Sibelonits in a corner, the ship held 800 off behind the 500 margin and never shot)
        this.margin = orbit.config.GateCatalog.byMap(h.mapId()) != null ? 1 : MARGIN;
        BotConfig.Zones z = c.zones().get(h.mapId());
        this.preferred = z == null || z.preferred() == null || z.preferred().isEmpty() ? null : z.preferred();
        this.avoided = z == null || z.avoided() == null || z.avoided().isEmpty() ? null : z.avoided();
        this.inPreferred = preferred != null && preferred.contains(h.x(), h.y(), map.width(), map.height());
        w.group().members().forEach(m -> group.add(m.id()));
        learn(w);
    }

    /** The NPCs shooting the ship though it does not shoot them: their kind attacks on sight. */
    static void learn(WorldSnapshot w) {
        WorldSnapshot.Hero h = w.hero();
        for (WorldSnapshot.Ship s : w.ships().values()) {
            if (s.npc() && s.attackTargetId() == h.id() && h.attackTargetId() != s.id() && s.name() != null
                    && AGGRESSIVE_KINDS.add(s.name())) {
                save();
            }
        }
    }

    public static boolean aggressive(String name) {
        return name != null && AGGRESSIVE_KINDS.contains(name);
    }

    /** For tests. */
    static void forget() {
        AGGRESSIVE_KINDS.clear();
    }

    /**
     * An NPC that attacks on sight (or shoots the ship) this near the target that circling it would take the ship into
     * its reach: within its own radius plus {@code radius} of the target; {@code null} when none. Only a slow one: the
     * target's own kind (its pack) and those about as fast as the ship follow wherever it goes (live 2026-11-13: «led
     * Impulse II away from Impulse II»).
     */
    WorldSnapshot.Ship dangerNear(WorldSnapshot.Ship target, double radius) {
        WorldSnapshot.Hero h = w.hero();
        WorldSnapshot.Ship found = null;
        double best = Double.MAX_VALUE;
        for (WorldSnapshot.Ship o : w.ships().values()) {
            if (!o.npc() || o.id() == targetId || !(aggressive(o.name()) || o.attackTargetId() == h.id())
                    || o.name() != null && o.name().equals(target.name())
                    || Attacker.kindSpeed(o.name()) >= 0.8 * Math.max(1, h.speed())) {
                continue;
            }
            double d = Math.hypot(o.x() - target.x(), o.y() - target.y());
            if (d < Targets.radius(c, o, h.mapId()) + radius && d < best) {
                best = d;
                found = o;
            }
        }
        return found;
    }

    /** True when the ship may not be at the point at all. */
    boolean blocked(double x, double y) {
        return score(x, y) <= BLOCKED;
    }

    /** the reference bot's mark of a point the ship cannot be at. */
    static final double CANNOT = 1000;

    /**
     * the reference bot's score of a point on the circle (SharedLootModule.score): {@code -}{@link #CANNOT} where the ship may
     * not be (here also the danger circles, mines, the avoided zone), minus how deep it lies inside each other NPC's
     * radius — the radius the NPC list fights it at, every NPC alike (the user, 2026-11-13: «как в даркботе»).
     */
    double darkScore(double x, double y) {
        double s = blocked(x, y) ? -CANNOT : 0;
        WorldSnapshot.Hero h = w.hero();
        for (WorldSnapshot.Ship o : w.ships().values()) {
            if (o.npc() && o.id() != targetId) {
                s -= Math.max(0, Targets.radius(c, o, h.mapId()) - Math.hypot(o.x() - x, o.y() - y));
            }
        }
        return s;
    }

    double score(double x, double y) {
        if (x < margin || y < margin || x > map.width() - margin || y > map.height() - margin
                || avoided != null && avoided.contains(x, y, map.width(), map.height()) || ctx.nav().inDanger(x, y)
                || orbit.world.maps.ZoneGeometry.blocked(w, x, y)) {
            return BLOCKED;
        }
        for (WorldSnapshot.Mine m : w.mines().values()) {
            if (Math.hypot(m.x() - x, m.y() - y) < MINE_KEEP) {
                return BLOCKED;
            }
        }
        WorldSnapshot.Hero h = w.hero();
        double s = 0;
        for (WorldSnapshot.Ship o : w.ships().values()) {
            if (o.id() == targetId || o.id() == h.id()) {
                continue;
            }
            double d = Math.hypot(o.x() - x, o.y() - y);
            if (o.npc()) {
                // one shooting the ship reaches a little beyond the radius the list keeps from it
                double r = Targets.radius(c, o, h.mapId()) + (o.attackTargetId() == h.id() ? SHOOTER_EXTRA : 0);
                if (d < r) {
                    double weight = o.attackTargetId() == h.id() ? SHOOTING_US : aggressive(o.name()) ? AGGRESSIVE : QUIET;
                    s -= (r - d) * weight;
                }
            } else if (o.kind() == WorldSnapshot.ShipKind.PLAYER && o.factionId() != h.factionId()
                    && o.factionId() != 0 && !group.contains(o.id()) && d < PLAYER_REACH) {
                s -= (PLAYER_REACH - d) * (o.attackTargetId() == h.id() ? SHOOTING_US : 1);
            }
        }
        if (inPreferred && !preferred.contains(x, y, map.width(), map.height())) {
            s -= 800;
        }
        return s;
    }

    /**
     * The nearest allowed point to {@code (x, y)} going round {@code (cx, cy)}: a spiral outwards, the angle turning
     * the way {@code dir} (the reference bot's search for a valid location); {@code null} when none.
     */
    double[] valid(double cx, double cy, double x, double y, int dir) {
        if (!blocked(x, y)) {
            return new double[] {x, y};
        }
        double angle = Math.atan2(y - cy, x - cx);
        double dist = Math.hypot(x - cx, y - cy);
        // the reference bot's searchValidLocation: +0.3 rad and +2 a step up to 10 000 (a gate: the corner of the field by a
        // target outside it — live 2026-11-15 on gb2, GG β: a Sibelonit at 210/135, our +25 steps ended 800 off)
        boolean dark = margin < MARGIN;
        if (dark) {
            // off the map: its nearest point on the edge first (the 0.3 rad steps skip past the corner, ending 620 off
            // a target 400 beyond it — the laser's very edge)
            double ex = Math.max(margin, Math.min(map.width() - margin, x));
            double ey = Math.max(margin, Math.min(map.height() - margin, y));
            if ((ex != x || ey != y) && !blocked(ex, ey)) {
                return new double[] {ex, ey};
            }
        }
        double grow = dark ? 2 : 25;
        int steps = dark ? 5_000 : 400;
        for (int i = 0; i < steps; i++) {
            angle += dir * 0.3;
            dist += grow;
            double px = cx + Math.cos(angle) * dist;
            double py = cy + Math.sin(angle) * dist;
            if (!blocked(px, py)) {
                return new double[] {px, py};
            }
        }
        return null;
    }
}
