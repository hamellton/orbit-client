package orbit.bot.nav;

import java.util.List;
import java.util.Random;
import java.util.function.Consumer;
import java.util.function.LongSupplier;
import java.util.function.Supplier;
import orbit.protocol.Packet;
import orbit.protocol.gen.MoveRequest;
import orbit.world.WorldSnapshot;
import orbit.world.maps.MapCatalog;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Flies the hero to a point the way a player does (recordings of 2026-11-09, 2513 move requests):
 * <ul>
 *   <li>far (more than {@value #FAR} units) — one click on the minimap: the target lands on the
 *       minimap's pixel grid, {@code 10 × minimap zoom × map scale} units (all 178 recorded far moves,
 *       client {@code MiniMap.handleMouseDown});</li>
 *   <li>near — one click in space at the point, a few units off like a mouse;</li>
 *   <li>a precise destination (a box, a portal) gets a second, near click once the ship is close;</li>
 *   <li>no-access, radiation and damage zones are flown around ({@link PathFinder}); the next corner
 *       is clicked shortly before the current one, like a player steering.</li>
 * </ul>
 * Each request carries the position the client would show, i.e. the world model's prediction
 * (within ~8 units of the real client), so the server never sees a jump. Requests are at least
 * {@value #MIN_INTERVAL_MS} ms apart: holding the mouse button sends one every ~200 ms.
 *
 * <p>Not thread-safe: call {@link #moveTo} and {@link #tick} from one thread (the bot loop).
 */
public final class Navigator {

    private static final Logger log = LoggerFactory.getLogger(Navigator.class);

    /** Farther than this the player clicks the minimap. */
    static final double FAR = 2_000;
    /** Never two requests closer than this (the client repeats every ~200 ms while the button is held). */
    static final long MIN_INTERVAL_MS = 180;
    /** A space click lands this far off the aimed point at most. */
    static final int CLICK_SPREAD = 12;
    /** Pause before clicking again when the ship stopped short or was moved by the server. */
    static final long RETRY_MIN_MS = 350;
    static final long RETRY_MAX_MS = 900;
    /** Next corner of a way around is clicked this far before the current one. */
    static final double TURN_AHEAD = 150;
    /** The next corner is clicked this many seconds of flight before the one flown to. */
    static final double TURN_AHEAD_S = 0.5;
    /** A turn back is told only for a click at least this far: the fight's small steps round a target are no news. */
    static final double FLIP_MIN = 800;

    // ---- a stop on the way, told in the log (2026-11-18: the ship stops for a second in an offender's
    // circle while going round obstacles — what made it stop is to be seen, not guessed) ----
    /** Standing this long with somewhere to go is a stop worth a line. */
    static final long STALL_MS = 700;
    /** A new click this far round from the last one within {@link #FLIP_MS} is a turn back worth a line. */
    static final double FLIP_ANGLE = Math.toRadians(120);
    static final long FLIP_MS = 3_000;
    private long stillSince;
    private boolean stallTold;
    /** Why the last click was sent (a new destination, a turn at a corner, a zone or player on course…). */
    private String clickWhy = "";
    private double lastDirX;
    private double lastDirY;
    private long lastDirNanos;
    private long flipToldNanos;

    private final Supplier<WorldSnapshot> world;
    private final Consumer<Packet> sender;
    private final MapCatalog catalog;
    private java.util.function.BooleanSupplier avoidMines = () -> false;
    private java.util.function.IntSupplier baseRadius = () -> 0;
    private final java.util.Set<Integer> basesTold = new java.util.HashSet<>();

    private java.util.function.IntFunction<orbit.config.BotConfig.ZoneGrid> avoided = map -> null;

    private java.util.function.IntFunction<orbit.config.BotConfig.ZoneGrid> preferred = map -> null;

    /** The config's preferred zone of a map: a server's danger zone under it is flown into. */
    public void setPreferredZones(java.util.function.IntFunction<orbit.config.BotConfig.ZoneGrid> zones) {
        preferred = zones;
    }

    /** The config's avoided zone of a map (the reference bot's «avoided zones»), flown round; {@code null} = none. */
    public void setAvoidedZones(java.util.function.IntFunction<orbit.config.BotConfig.ZoneGrid> zones) {
        avoided = zones;
    }

    /** Keep this far from enemy stations (the config's fly-round-enemy-bases option; 0 = not). */
    public void setAvoidBases(java.util.function.IntSupplier radius) {
        baseRadius = radius;
    }

    /**
     * An enemy station (newly in sight) on the way to the current click: re-plan round it. Stations show up
     * only near the ship, so a long flight learns of them on the way. Not when the destination is by it.
     */
    private boolean baseOnCourse(WorldSnapshot w, WorldSnapshot.Hero h, double x, double y, Destination d) {
        int r = baseRadius.getAsInt();
        if (r <= 0) {
            return false;
        }
        for (WorldSnapshot.Asset a : w.assets().values()) {
            if (PathFinder.enemyBase(a, h) && Math.hypot(a.x() - d.x(), a.y() - d.y()) > r
                    && Math.hypot(a.x() - h.x(), a.y() - h.y()) > r
                    && distanceToSegment(a.x(), a.y(), h.x(), h.y(), x, y) < r) {
                if (basesTold.add(a.id())) {
                    log.info("Enemy base on the way at {}/{} — flying around", a.x() / 100, a.y() / 100);
                }
                return true;
            }
        }
        return false;
    }

    private final java.util.Set<String> minesTold = new java.util.HashSet<>();

    /** A mine (newly) on the way to the current click: re-plan round it. */
    private boolean mineOnCourse(WorldSnapshot w, WorldSnapshot.Hero h, double x, double y) {
        if (!avoidMines.getAsBoolean() || w.mines().isEmpty()) {
            return false;
        }
        for (WorldSnapshot.Mine m : w.mines().values()) {
            double r = PathFinder.MINE_RADIUS + PathFinder.MARGIN;
            double d = Math.hypot(m.x() - h.x(), m.y() - h.y());
            double pass = distanceToSegment(m.x(), m.y(), h.x(), h.y(), x, y);
            // outside the ring: the way crosses it; inside: the way leads closer to the mine than the ship is now
            if (d > r ? pass < r : d > PathFinder.MINE_CLOSE + 40 && pass < d - 60) {
                if (minesTold.add(m.hash())) {
                    log.info("Mine on the way at {}/{} — flying around", m.x() / 100, m.y() / 100);
                }
                return true;
            }
        }
        return false;
    }

    public static double distanceToSegment(double px, double py, double ax, double ay, double bx, double by) {
        double dx = bx - ax;
        double dy = by - ay;
        double len2 = dx * dx + dy * dy;
        double t = len2 == 0 ? 0 : Math.max(0, Math.min(1, ((px - ax) * dx + (py - ay) * dy) / len2));
        return Math.hypot(px - (ax + t * dx), py - (ay + t * dy));
    }

    private Supplier<List<double[]>> players = List::of;

    /** The server's zones the current route was planned with. */
    private java.util.Set<String> plannedZones = java.util.Set.of();
    /**
     * The map's walls before the server has sent them (live 2026-12-04 on gb2, 3-BL: a route made right after a revive,
     * before the walls came, went straight through the long wall): {@code zonesReady} — the server's
     * {@code POIReadyCommand} came; {@code knownZones} — the walls remembered from earlier visits ({@code null}: never
     * on the map). Remembered — flown by at once; unknown — no click until the server's come, {@link #ZONES_WAIT_MS} at most.
     */
    private java.util.function.BooleanSupplier zonesReady = () -> true;
    private java.util.function.IntFunction<List<WorldSnapshot.Zone>> knownZones = m -> null;
    private long zonesWaitSince;
    private int zonesWaitMap;
    /** Waiting for the server's walls of a map never seen this long at most, then flown without them. */
    static final long ZONES_WAIT_MS = 5_000;

    private static java.util.Set<String> zoneKey(WorldSnapshot w) {
        java.util.Set<String> k = new java.util.HashSet<>();
        for (WorldSnapshot.Zone z : w.zones().values()) {
            if (z.active()) {
                k.add(z.id());
            }
        }
        return k;
    }

    /** A destination in an obstacle this near at most is checked for «as near as it gets». */
    static final double BLOCKED_GOAL_NEAR = 1_500;

    /**
     * The destination lies in an obstacle (a mine's ring, a wall, the config's avoided zone; an enemy base not — a portal
     * by one is flown into) and the ship stands at the nearest free point to it: as near as it gets, so arrived. Else the
     * ship stood at the edge and clicked on without end (live 2026-12-04 on gb2, 3-BL: a roam point 300 from a mine,
     * 2.5 min at 198/11 with «the ship is not flying to the click»).
     */
    private boolean blockedGoalReached(WorldSnapshot w, WorldSnapshot.Hero h, Destination d) {
        PathFinder p = PathFinder.of(w, catalog, false, avoidMines.getAsBoolean(), 0, avoided.apply(h.mapId()),
                preferred.apply(h.mapId()), players.get());
        if (p.free(d.x(), d.y())) {
            return false;
        }
        double[] f = p.nearestFree(d.x(), d.y());
        return f != null && Math.hypot(f[0] - h.x(), f[1] - h.y()) <= arriveRadius(h, d) + BLOCKED_GOAL_SLACK;
    }

    /** How far from the nearest free point the ship may stand and still count as there (a mouse's spread and more). */
    static final double BLOCKED_GOAL_SLACK = 150;

    /** The point lies in an obstacle the navigator keeps out of (a mine's ring, a wall, an enemy base, an avoided zone). */
    public boolean blocked(double x, double y) {
        WorldSnapshot w = world.get();
        int map = w.hero().mapId();
        return !PathFinder.of(w, catalog, false, avoidMines.getAsBoolean(), baseRadius.getAsInt(), avoided.apply(map),
                preferred.apply(map), players.get()).free(x, y);
    }

    /**
     * The server sent zones (walls) after the route was planned and one of them lies across the flight to the click:
     * plan again (live 2026-11-12: right after the login the route was made before the walls came, and the ship flew
     * through one on the map).
     */
    private boolean newZoneOnCourse(WorldSnapshot w, WorldSnapshot.Hero h) {
        java.util.Set<String> now = zoneKey(w);
        if (now.equals(plannedZones)) {
            return false;
        }
        PathFinder p = PathFinder.of(w, catalog, false, avoidMines.getAsBoolean(), baseRadius.getAsInt(),
                avoided.apply(h.mapId()), preferred.apply(h.mapId()), players.get());
        if (p.clear(h.x(), h.y(), clickX, clickY)) {
            plannedZones = now; // the new zones are not in the way
            return false;
        }
        log.info("Server sent a zone on the way — rerouting");
        return true;
    }

    /** Where the map's walls come from before the server has sent them all (see {@link #zonesReady}). */
    public void setMapZones(java.util.function.BooleanSupplier ready,
                            java.util.function.IntFunction<List<WorldSnapshot.Zone>> known) {
        zonesReady = ready;
        knownZones = known;
    }

    /**
     * The snapshot to plan the route by: as it is once the server has sent the map's walls; before that with the walls
     * remembered from earlier visits added; {@code null} — never on this map and the server's walls not here yet: no click
     * now (at most {@link #ZONES_WAIT_MS}, then without them).
     */
    private WorldSnapshot planningWorld(WorldSnapshot w, WorldSnapshot.Hero h, long now) {
        if (zonesReady.getAsBoolean()) {
            zonesWaitSince = 0;
            return w;
        }
        List<WorldSnapshot.Zone> known = knownZones.apply(h.mapId());
        if (known != null) {
            java.util.Map<String, WorldSnapshot.Zone> all = new java.util.LinkedHashMap<>(w.zones());
            for (WorldSnapshot.Zone z : known) {
                all.putIfAbsent(z.id(), z);
            }
            return w.withZones(all);
        }
        if (zonesWaitSince == 0 || zonesWaitMap != h.mapId()) {
            zonesWaitSince = now;
            zonesWaitMap = h.mapId();
            log.debug("Waiting for the map walls from the server — new map, no own walls");
        }
        if (now - zonesWaitSince < ZONES_WAIT_MS * 1_000_000) {
            return null;
        }
        if (now - zonesWaitSince < ZONES_WAIT_MS * 1_000_000 + 150_000_000L) {
            log.warn("Server did not send map walls in {} s — flying without them", ZONES_WAIT_MS / 1000);
        }
        return w;
    }

    /**
     * Circles {x, y, r} round the players to keep away from (those who attacked the ship this session): flown round,
     * and {@link #inDanger} for the modules' choice of targets.
     */
    public void setAvoidedPlayers(Supplier<List<double[]>> circles) {
        players = circles;
    }

    /** The point lies within a circle of {@link #setAvoidedPlayers}. */
    public boolean inDanger(double x, double y) {
        for (double[] p : players.get()) {
            if (Math.hypot(p[0] - x, p[1] - y) <= p[2]) {
                return true;
            }
        }
        return false;
    }

    /** Such a circle (the ship outside it) lies on the way to the current click: re-plan round it. */
    private boolean playerOnCourse(WorldSnapshot.Hero h, double x, double y, Destination d) {
        for (double[] p : players.get()) {
            if (Math.hypot(p[0] - h.x(), p[1] - h.y()) > p[2] && Math.hypot(p[0] - d.x(), p[1] - d.y()) > p[2]
                    && distanceToSegment(p[0], p[1], h.x(), h.y(), x, y) < p[2]) {
                return true;
            }
        }
        return false;
    }

    /** Fly round the mines on the map (the config's avoid-mines option). */
    public void setAvoidMines(java.util.function.BooleanSupplier on) {
        avoidMines = on;
    }
    private final Random random;
    private final LongSupplier clock;

    private Destination destination;
    private int clickX;
    /** The ship's speed at the last click: a config switch in flight changes it, and the server may stop the ship. */
    private int clickSpeed;
    private int clickY;
    private long lastSendNanos = Long.MIN_VALUE / 2;
    private long noWayLoggedNanos = Long.MIN_VALUE / 2;
    private long retryAtNanos;
    private int clicks;
    /** The last click was a corner of a way around a zone, not the destination. */
    private boolean viaWaypoint;

    /** Where to go; {@code precise} destinations are approached with a final near click. */
    public record Destination(double x, double y, boolean precise) {
    }

    public Navigator(Supplier<WorldSnapshot> world, Consumer<Packet> sender, MapCatalog catalog, Random random,
                     LongSupplier clock) {
        this.world = world;
        this.sender = sender;
        this.catalog = catalog;
        this.random = random;
        this.clock = clock;
    }

    /** Starts flying to a point of the current map; the first click goes out on the next {@link #tick}. */
    public void moveTo(double x, double y, boolean precise) {
        Destination old = destination;
        destination = new Destination(x, y, precise);
        retryAtNanos = clock.getAsLong();
        clicks = 0;
        if (old == null || old.x() != x || old.y() != y) {
            // a new destination: the ship still flying to the last click is not «on course» for it — click now
            // (a stop at a portal must not wait until the old flight ends)
            clickX = Integer.MIN_VALUE;
            clickY = Integer.MIN_VALUE;
        }
    }

    /** Forgets the destination; the ship keeps flying to its last click, like a player letting go. */
    public void stop() {
        destination = null;
    }

    /**
     * Stops the ship where it is: a click on its own position, as a player stops (the server has no stop
     * request); forgets the destination. Nothing is sent when the ship stands still.
     */
    public void halt() {
        destination = null;
        WorldSnapshot.Hero h = world.get().hero();
        if (h.id() == 0 || !h.alive() || !h.moving()) {
            return;
        }
        MoveRequest m = new MoveRequest();
        m.positionX = h.x();
        m.positionY = h.y();
        m.targetX = h.x();
        m.targetY = h.y();
        clickX = h.x();
        clickY = h.y();
        noteClick(world.get(), h, h.x(), h.y(), "stop", clock.getAsLong());
        sender.accept(m);
        lastSendNanos = clock.getAsLong();
    }

    public Destination destination() {
        return destination;
    }

    /** Clicks sent for the current destination. */
    public int clicks() {
        return clicks;
    }

    /** No destination left: reached or stopped. */
    /**
     * Which points the ship can get to now: within 200 of the nearest free point (the reference bot's collector:
     * {@code drive.getClosestDistance(box) < 200}). One path finder for many points.
     */
    public java.util.function.BiPredicate<Integer, Integer> reachability() {
        WorldSnapshot w = world.get();
        int map = w.hero().mapId();
        PathFinder p = PathFinder.of(w, catalog, false, avoidMines.getAsBoolean(), baseRadius.getAsInt(),
                avoided.apply(map), preferred.apply(map), players.get());
        return (x, y) -> {
            double[] f = p.nearestFree(x, y);
            return f != null && Math.hypot(f[0] - x, f[1] - y) < 200;
        };
    }

    public boolean idle() {
        return destination == null;
    }

    /** Distance from the hero to the destination, or 0 when idle. */
    public double remaining() {
        Destination d = destination;
        if (d == null) {
            return 0;
        }
        WorldSnapshot.Hero h = world.get().hero();
        return Math.hypot(d.x() - h.x(), d.y() - h.y());
    }

    /** Call about ten times a second. */
    public void tick() {
        Destination d = destination;
        noteWall(world.get(), clock.getAsLong());
        if (d == null) {
            return;
        }
        WorldSnapshot w = world.get();
        WorldSnapshot.Hero h = w.hero();
        if (h.id() == 0 || !h.alive()) {
            return;
        }
        long now = clock.getAsLong();
        double dist = Math.hypot(d.x() - h.x(), d.y() - h.y());
        if (dist <= arriveRadius(h, d) && !h.moving()) {
            log.debug("Arrived at {}/{}", (int) d.x() / 100, (int) d.y() / 100);
            destination = null;
            stillSince = 0;
            return;
        }
        if (!h.moving() && clicks > 0 && dist <= BLOCKED_GOAL_NEAR && blockedGoalReached(w, h, d)) {
            log.info("Point {}/{} in an obstacle (mine, wall, forbidden zone) — standing at the nearest free spot {}/{}, "
                    + "assuming arrived", (int) d.x() / 100, (int) d.y() / 100, (int) h.x() / 100, (int) h.y() / 100);
            destination = null;
            stillSince = 0;
            return;
        }
        noteStall(w, h, d, dist, now);
        boolean flyingToClick = h.moving() && h.targetX() == clickX && h.targetY() == clickY;
        boolean refine = flyingToClick && d.precise() && clicks > 0 && dist <= FAR && !viaWaypoint
                && Math.hypot(clickX - d.x(), clickY - d.y()) > CLICK_SPREAD * 2;
        // around a zone: click the next corner shortly before reaching this one, like a player steering
        // half a second of flight ahead, at least TURN_AHEAD: at 450–700 the ship reached the corner and stood ~0.8 s
        // before the next one was clicked (live 2026-11-18 on the test machine, the navigator's own stop lines)
        double ahead = Math.max(TURN_AHEAD, h.speed() * TURN_AHEAD_S);
        boolean turn = flyingToClick && viaWaypoint && Math.hypot(clickX - h.x(), clickY - h.y()) < ahead;
        boolean mineAhead = flyingToClick && (mineOnCourse(w, h, clickX, clickY) || baseOnCourse(w, h, clickX, clickY, d)
                || playerOnCourse(h, clickX, clickY, d) || newZoneOnCourse(w, h));
        // the speed changed since the click (a config switch in flight): click again — live 2026-11-16 on gb2 the
        // ship stood after the switch to config 2 while the bot reckoned it on its way, «arrived» 4 000 short of spawn
        boolean newSpeed = flyingToClick && clickSpeed != 0 && h.speed() != clickSpeed;
        if (flyingToClick && !refine && !turn && !mineAhead && !newSpeed) {
            return; // on course
        }
        String why = !flyingToClick ? (clicks == 0 ? "new target" : "the ship is not flying to the click")
                : turn ? "detour corner" : refine ? "refinement" : newSpeed ? "speed changed"
                : mineOnCourse(w, h, clickX, clickY) ? "mine on course" : baseOnCourse(w, h, clickX, clickY, d)
                ? "base on the course" : playerOnCourse(h, clickX, clickY, d) ? "a player's circle on the course" : "new server zone";
        if (now - lastSendNanos < MIN_INTERVAL_MS * 1_000_000 || (now < retryAtNanos && !turn && !mineAhead && !newSpeed)) {
            return;
        }
        WorldSnapshot pw = planningWorld(w, h, now);
        if (pw == null) {
            return; // a new map: the server's walls first
        }
        PathFinder paths = PathFinder.of(pw, catalog, false, avoidMines.getAsBoolean(), baseRadius.getAsInt(),
                avoided.apply(h.mapId()), preferred.apply(h.mapId()), players.get());
        plannedZones = zoneKey(pw);
        List<double[]> route = paths.path(h.x(), h.y(), d.x(), d.y());
        if (route.isEmpty()) {
            // the soft bars may close every way (live 2026-11-13 on the test machine, 2-BL: a train's circles, 17 stations' and
            // the config's avoided zone — the ship stood in a corner without end): without them, then also through the
            // server's danger zones; walls and closed zones stay
            PathFinder relaxed = PathFinder.of(pw, catalog, false, false, 0, null, preferred.apply(h.mapId()), List.of());
            route = relaxed.path(h.x(), h.y(), d.x(), d.y());
            if (route.isEmpty()) {
                relaxed = PathFinder.of(pw, catalog, true, false, 0, null, null, List.of());
                route = relaxed.path(h.x(), h.y(), d.x(), d.y());
            }
            if (!route.isEmpty()) {
                if (now - noWayLoggedNanos > 10_000_000_000L) {
                    noWayLoggedNanos = now;
                    log.warn("No path to {}/{} around players, bases and the forbidden zone — going straight ({})", (int) d.x() / 100,
                            (int) d.y() / 100, paths.explain(h.x(), h.y(), d.x(), d.y()));
                }
                paths = relaxed;
            }
        }
        if (route.isEmpty()) {
            if (now - noWayLoggedNanos > 10_000_000_000L) {
                noWayLoggedNanos = now;
                log.warn("No path to {}/{} — {}", (int) d.x() / 100, (int) d.y() / 100, paths.explain(h.x(), h.y(), d.x(), d.y()));
            } else {
                log.debug("No path to {}/{}", (int) d.x() / 100, (int) d.y() / 100);
            }
            destination = null;
            return;
        }
        double[] next = route.getFirst();
        if (turn && route.size() > 1 && Math.hypot(next[0] - clickX, next[1] - clickY) < ahead) {
            // the way planned from here starts at the corner the ship is about to reach: on to the one after it,
            // else the same corner was clicked again and the ship stood at it (the test of 2026-11-18: 0.9 s) —
            // only when the straight line there is clear: from short of the corner it may cut through the wall
            // (live 2026-11-18: it cut corners and passed through the wall at them); then the corner is flown to first
            if (!paths.clear(h.x(), h.y(), route.get(1)[0], route.get(1)[1])) {
                return;
            }
            route = route.subList(1, route.size());
            next = route.getFirst();
        }
        noteFlip(h, next, why, d, now);
        clickWhy = why + (route.size() > 1 ? ", detour: " + (route.size() - 1) + " corners" : "");
        viaWaypoint = route.size() > 1;
        click(pw, paths, next[0], next[1], Math.hypot(next[0] - h.x(), next[1] - h.y()), viaWaypoint);
        lastSendNanos = now;
        // if the ship does not start (or stops short), click again after a human pause
        retryAtNanos = now + (RETRY_MIN_MS + (long) (random.nextDouble() * (RETRY_MAX_MS - RETRY_MIN_MS))) * 1_000_000;
    }

    /**
     * One click towards (x, y): on the minimap grid when far and the straight flight there is clear,
     * otherwise at the point (exactly for a corner of a way around, with a mouse's spread otherwise).
     */
    private void click(WorldSnapshot w, PathFinder paths, double x, double y, double dist, boolean waypoint) {
        WorldSnapshot.Hero h = w.hero();
        MapCatalog.MapInfo map = catalog.info(h.mapId());
        double tx = x;
        double ty = y;
        boolean onGrid = false;
        if (dist > FAR) {
            double grid = minimapGrid(h, map);
            double best = Double.MAX_VALUE;
            for (int i = -1; i <= 1; i++) {
                for (int j = -1; j <= 1; j++) {
                    double gx = (Math.round(x / grid) + i) * grid;
                    double gy = (Math.round(y / grid) + j) * grid;
                    double off = Math.hypot(gx - x, gy - y);
                    if (off < best && paths.free(gx, gy) && paths.clear(h.x(), h.y(), gx, gy)) {
                        best = off;
                        tx = gx;
                        ty = gy;
                        onGrid = true;
                    }
                }
            }
        }
        if (!onGrid && !waypoint) {
            double angle = random.nextDouble() * Math.PI * 2;
            double r = random.nextDouble() * CLICK_SPREAD;
            double sx = x + Math.cos(angle) * r;
            double sy = y + Math.sin(angle) * r;
            if (paths.free(sx, sy) && paths.clear(h.x(), h.y(), sx, sy)) {
                tx = sx;
                ty = sy;
            }
        }
        clickX = (int) Math.round(Math.max(0, Math.min(map.width(), tx)));
        clickY = (int) Math.round(Math.max(0, Math.min(map.height(), ty)));
        MoveRequest m = new MoveRequest();
        m.positionX = h.x();
        m.positionY = h.y();
        m.targetX = clickX;
        m.targetY = clickY;
        noteClick(w, h, clickX, clickY, clickWhy, clock.getAsLong());
        sender.accept(m);
        clickSpeed = h.speed();
        clicks++;
    }

    // ---- diagnostics: the ship in a wall (2026-12-04, gb2 on 3-BL: twice through the long wall with the walls known) ----

    /** The last clicks: when, from, to, why, the speed, whether the straight line crossed a wall. */
    private final java.util.ArrayDeque<String> clickLog = new java.util.ArrayDeque<>();
    private boolean wallTold;
    static final int CLICK_LOG = 8;

    private void noteClick(WorldSnapshot w, WorldSnapshot.Hero h, int tx, int ty, String why, long now) {
        java.util.List<WorldSnapshot.Zone> walls = walls(w, h.mapId());
        boolean crosses = false;
        for (int i = 1; i < 20 && !crosses; i++) {
            double x = h.x() + (tx - h.x()) * i / 20.0;
            double y = h.y() + (ty - h.y()) * i / 20.0;
            crosses = inWall(walls, x, y);
        }
        clickLog.addLast(now / 1_000_000 + " ms: " + h.x() / 100 + "/" + h.y() / 100 + " → " + tx / 100 + "/" + ty / 100
                + " (" + why + ", speed " + h.speed() + (h.moving() ? ", was flying to " + h.targetX() / 100 + "/"
                + h.targetY() / 100 : ", was standing") + (crosses ? ", STRAIGHT LINE THROUGH A WALL" : "") + ")");
        while (clickLog.size() > CLICK_LOG) {
            clickLog.removeFirst();
        }
    }

    /** The map's walls: the server's, else the remembered ones. */
    private List<WorldSnapshot.Zone> walls(WorldSnapshot w, int map) {
        List<WorldSnapshot.Zone> out = new java.util.ArrayList<>();
        for (WorldSnapshot.Zone z : w.zones().values()) {
            out.add(z);
        }
        if (out.isEmpty()) {
            List<WorldSnapshot.Zone> known = knownZones.apply(map);
            if (known != null) {
                out.addAll(known);
            }
        }
        return out;
    }

    private static boolean inWall(List<WorldSnapshot.Zone> walls, double x, double y) {
        for (WorldSnapshot.Zone z : walls) {
            if (z.active() && (z.type() == orbit.protocol.gen.POITypeModule.POITYPE_NO_ACCESS
                    || z.type() == orbit.protocol.gen.POITypeModule.POITYPE_FACTION_NO_ACCESS)
                    && orbit.world.maps.ZoneGeometry.contains(z, x, y)) {
                return true;
            }
        }
        return false;
    }

    /** The ship has come into a wall (by our reckoning): one line with the last clicks, so the culprit is seen. */
    private void noteWall(WorldSnapshot w, long now) {
        WorldSnapshot.Hero h = w.hero();
        if (h.id() == 0 || !h.alive()) {
            return;
        }
        boolean in = inWall(walls(w, h.mapId()), h.x(), h.y());
        if (in && !wallTold) {
            Destination d = destination;
            log.warn("Ship in a wall (by estimate) at {}/{}{}, target {}, server walls {}{}; clicks: {}", h.x() / 100,
                    h.y() / 100, h.moving() ? ", flying to " + h.targetX() / 100 + "/" + h.targetY() / 100 : ", standing",
                    d == null ? "no" : (int) d.x() / 100 + "/" + (int) d.y() / 100, w.zones().size(),
                    zonesReady.getAsBoolean() ? "" : " (not all yet)", String.join(" | ", clickLog));
        }
        wallTold = in;
    }

    /** Minimap pixel in map units: {@code 10 × zoom × map scale}. */
    static double minimapGrid(WorldSnapshot.Hero h, MapCatalog.MapInfo map) {
        return 10.0 * Math.max(1, h.minimapScale()) * map.scale();
    }

    /** The ship stands though it has somewhere to go: one line a stop, with where it stands and the last click's why. */
    private void noteStall(WorldSnapshot w, WorldSnapshot.Hero h, Destination d, double dist, long now) {
        if (h.moving()) {
            stillSince = 0;
            stallTold = false;
            return;
        }
        if (stillSince == 0) {
            stillSince = now;
            return;
        }
        long ms = (now - stillSince) / 1_000_000;
        if (stallTold || ms < STALL_MS) {
            return;
        }
        stallTold = true;
        String in = circleAt(h.x(), h.y());
        log.info("Navigator: standing {} ms at {}/{}{}, target {}/{} at {} — last click: {}", ms, (int) h.x() / 100,
                (int) h.y() / 100, in == null ? "" : " (in circle " + in + ")", (int) d.x() / 100, (int) d.y() / 100,
                (int) dist, clickWhy.isEmpty() ? "none" : clickWhy);
    }

    /** A click that turns the ship back within a few seconds of the last: told with both reasons. */
    private void noteFlip(WorldSnapshot.Hero h, double[] next, String why, Destination d, long now) {
        double dx = next[0] - h.x();
        double dy = next[1] - h.y();
        double len = Math.hypot(dx, dy);
        if (len < FLIP_MIN) {
            lastDirNanos = 0; // a small step: no direction to compare the next click with
            return;
        }
        dx /= len;
        dy /= len;
        if (lastDirNanos != 0 && now - lastDirNanos < FLIP_MS * 1_000_000
                && Math.acos(Math.max(-1, Math.min(1, dx * lastDirX + dy * lastDirY))) > FLIP_ANGLE
                && now - flipToldNanos > FLIP_MS * 1_000_000) {
            flipToldNanos = now;
            String in = circleAt(h.x(), h.y());
            log.info("Navigator: turning at {}/{}{} to {}/{} (target {}/{}) — {}, previous click: {}", (int) h.x() / 100,
                    (int) h.y() / 100, in == null ? "" : " (in circle " + in + ")", (int) next[0] / 100, (int) next[1] / 100,
                    (int) d.x() / 100, (int) d.y() / 100, why, clickWhy);
        }
        lastDirX = dx;
        lastDirY = dy;
        lastDirNanos = now;
    }

    /** The player circle the point lies in, as its radius and centre x/y, or {@code null}. */
    private String circleAt(double x, double y) {
        for (double[] p : players.get()) {
            if (Math.hypot(p[0] - x, p[1] - y) <= p[2]) {
                return "r " + (int) p[2] + " at " + (int) p[0] / 100 + "/" + (int) p[1] / 100;
            }
        }
        return null;
    }

    /** A precise destination must be reached closely; otherwise one minimap pixel is enough. */
    private double arriveRadius(WorldSnapshot.Hero h, Destination d) {
        return d.precise() ? CLICK_SPREAD * 2 + 10 : Math.max(60, minimapGrid(h, catalog.info(h.mapId())));
    }
}
