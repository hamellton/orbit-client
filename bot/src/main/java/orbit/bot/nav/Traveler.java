package orbit.bot.nav;

import java.util.List;
import java.util.Random;
import java.util.function.Consumer;
import java.util.function.LongSupplier;
import java.util.function.Supplier;
import orbit.protocol.Packet;
import orbit.protocol.gen.JumpRequest;
import orbit.world.WorldSnapshot;
import orbit.world.maps.MapCatalog;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Travels to a map (and a point on it) through portals, the way players do (recordings of
 * 2026-11-09, 10 jumps):
 * <ul>
 *   <li>fly to the portal; the server offers the jump ({@code MapAssetActionAvailableCommand}) about
 *       300–500 units away;</li>
 *   <li>press jump 0.2–1 s later, usually still on the approach ({@code JumpRequest} has no fields:
 *       the server takes the portal the ship is at);</li>
 *   <li>the server answers {@code JumpInitiatedCommand} (0.1 s) and moves the ship ~3.3 s later;</li>
 *   <li>on the new map the ship sits on the portal back; after a short look around it flies on.</li>
 * </ul>
 * Call {@link #tick} about ten times a second from the bot loop, together with nothing else
 * steering the {@link Navigator}.
 */
public final class Traveler {

    private static final Logger log = LoggerFactory.getLogger(Traveler.class);

    /** The jump is pressed only this close to the portal (the server offers it up to ~500). */
    static final double JUMP_RANGE = 450;
    static final long PRESS_MIN_MS = 200;
    static final long PRESS_MAX_MS = 1_000;
    /** No {@code JumpInitiatedCommand} this long after pressing: press again. */
    static final long JUMP_ANSWER_MS = 3_000;
    /** A started jump takes ~3.3 s; give up waiting after this. */
    static final long JUMP_TIMEOUT_MS = 12_000;
    /** Pause on a new map before flying on. */
    static final long ARRIVAL_MIN_MS = 800;
    static final long ARRIVAL_MAX_MS = 2_500;
    /** Pause before a new travel starts (a fresh arrival pause, if longer, still applies). */
    static final long DECIDE_MIN_MS = 300;
    static final long DECIDE_MAX_MS = 1_200;
    /** A catalog portal and the server's portal object are the same within this distance. */
    static final double PORTAL_MATCH = 60;
    /**
     * Presses at one portal with no jump: the map behind it is closed to the pilot's level (live 2026-11-25 on int1: a
     * level-1 Liberator pressed for 1-3 35 times in three minutes, the server saying nothing).
     */
    static final int REFUSED_PRESSES = 12; // a jump that went through took 4 presses (live 2026-11-25), 6 was too near
    /**
     * Maps a portal would not let in, by map → the highest pilot level refused — this account's own, for its session
     * (it was one list for the whole program: live 2026-12-09 one starter's false verdict in a storm of lost connections
     * took the way to 5-3 from every starter of its level or lower, and they stopped one by one).
     */
    private final java.util.Map<Integer, Integer> refused = new java.util.concurrent.ConcurrentHashMap<>();

    /** The map would not let a pilot of {@code level} in (seen at a portal by this account in this session). */
    public boolean closed(int map, int level) {
        Integer r = refused.get(map);
        return r != null && level <= r;
    }

    /**
     * The game connection was lost: the presses counted at a portal start again — a press the server never answered
     * because the connection broke says nothing of the map (live 2026-12-09: 4 presses between each of three drops made
     * «12 presses, the map seems closed» on a map the pilot crossed every day).
     */
    public void connectionLost() {
        presses = 0;
        pressedAtNanos = 0;
        pressAtNanos = 0;
    }

    /**
     * The map cannot be reached by this level: closed itself, or every way to it goes through a map a portal would not let
     * this level in (live 2026-11-27 on int7: an account of level 7 sent to 2-6 for Protegit, the only way is through 4-x, 4-2's
     * portal did not let it in, the bot stopped with «no route on 2-6»).
     */
    public boolean blocked(MapCatalog catalog, int fromMap, int toMap, int faction, int level) {
        if (level <= 0 || fromMap == toMap) {
            return false;
        }
        if (closed(toMap, level)) {
            return true;
        }
        return Router.route(catalog, fromMap, 0, 0, toMap, faction, level, m -> closed(m, level)).isEmpty()
                && !Router.route(catalog, fromMap, 0, 0, toMap, faction, level).isEmpty();
    }

    public enum State { IDLE, TRAVELLING, ARRIVED, FAILED }

    private final Supplier<WorldSnapshot> world;
    private final Consumer<Packet> sender;
    private final Navigator nav;
    private final MapCatalog catalog;
    private final Random random;
    private final LongSupplier clock;
    /**
     * The closed-map verdict is the leveling mode's alone (a config of the folder «Leveling»): elsewhere the traveler presses
     * as at the stable point, a slow jump is never taken for a closed map.
     */
    private java.util.function.BooleanSupplier closedMaps = () -> false;

    private State state = State.IDLE;
    private String failure = "";
    private int targetMap;
    private double targetX = Double.NaN;
    private double targetY = Double.NaN;
    private int lastMap;
    private long resumeAtNanos;
    private long pressAtNanos;
    private long pressedAtNanos;
    private boolean finalLeg;
    private int jumps;
    /** Presses at the current portal since the ship came to this map. */
    private int presses;

    public Traveler(Supplier<WorldSnapshot> world, Consumer<Packet> sender, Navigator nav, MapCatalog catalog,
                    Random random, LongSupplier clock) {
        this.world = world;
        this.sender = sender;
        this.nav = nav;
        this.catalog = catalog;
        this.random = random;
        this.clock = clock;
    }

    /** Turns the closed-map verdict on while {@code on} says so (the bot plays a leveling config). */
    public void setClosedMaps(java.util.function.BooleanSupplier on) {
        this.closedMaps = on;
    }

    /** Goes to {@code mapId}; with a point ({@code x}, {@code y} not NaN) flies there after arriving. */
    public void travel(int mapId, double x, double y) {
        targetMap = mapId;
        targetX = x;
        targetY = y;
        state = State.TRAVELLING;
        failure = "";
        finalLeg = false;
        pressAtNanos = 0;
        pressedAtNanos = 0;
        jumps = 0;
        presses = 0;
        nav.stop();
        // a moment to decide, like a player choosing the next destination
        resumeAtNanos = Math.max(resumeAtNanos, clock.getAsLong() + ms(DECIDE_MIN_MS, DECIDE_MAX_MS));
    }

    public State state() {
        return state;
    }

    public String failure() {
        return failure;
    }

    public int jumps() {
        return jumps;
    }

    public void tick() {
        if (state != State.TRAVELLING) {
            return;
        }
        WorldSnapshot w = world.get();
        WorldSnapshot.Hero h = w.hero();
        if (h.id() == 0 || !h.alive()) {
            return;
        }
        long now = clock.getAsLong();
        if (h.mapId() != lastMap) {
            // arrived somewhere (or started): look around before flying on, forget the old map's plans
            if (lastMap != 0) {
                log.info("Map {}", catalog.info(h.mapId()).name());
                resumeAtNanos = now + ms(ARRIVAL_MIN_MS, ARRIVAL_MAX_MS);
            }
            lastMap = h.mapId();
            nav.stop();
            presses = 0;
            pressAtNanos = 0;
            pressedAtNanos = 0;
            finalLeg = false;
        }
        if (now < resumeAtNanos) {
            return;
        }
        if (h.mapId() == targetMap) {
            arrive(h);
            return;
        }
        if (w.jumpingTo() != 0) {
            // the server is moving us: wait, but not forever
            if (pressedAtNanos != 0 && now - pressedAtNanos > JUMP_TIMEOUT_MS * 1_000_000) {
                log.warn("Jump did not happen, retrying");
                pressedAtNanos = 0;
                pressAtNanos = 0;
            }
            return;
        }
        // level 0 = not known yet (dead login): every map, as before
        // the leveling configs: not through a map a portal would not let this level in (another way, if there is one)
        int lvl = h.level();
        java.util.function.IntPredicate skip = lvl > 0 && closedMaps.getAsBoolean() ? m -> closed(m, lvl) : m -> false;
        List<MapCatalog.Portal> route = Router.route(catalog, h.mapId(), h.x(), h.y(), targetMap, h.factionId(),
                h.level() > 0 ? h.level() : Integer.MAX_VALUE, skip);
        if (route.isEmpty()) {
            // a Blacklight map the pilot's level does not open: say so, a bare "no path" was a riddle (2026-11-20:
            // a ship on the config «Blacklight Invoke 2-BL» simply would not go in)
            String closed = h.level() > 0 && !Router.open(targetMap, h.factionId(), h.level())
                    ? " — it is closed to the pilot: level " + h.level() + ", the enemy Blacklight opens from "
                    + Router.BLACKLIGHT_LEVEL + "th, own — " + catalog.info(305 + h.factionId()).name()
                    : "";
            fail("no route from map " + catalog.info(h.mapId()).name() + " on " + catalog.info(targetMap).name() + closed);
            return;
        }
        MapCatalog.Portal portal = route.getFirst();
        if (h.level() > 0 && (closed(targetMap, h.level()) || closed(portal.toId(), h.level()))
                && closedMaps.getAsBoolean()) {
            int shut = closed(targetMap, h.level()) ? targetMap : portal.toId();
            fail("map " + catalog.info(shut).name() + " won't let in a pilot of level " + h.level() + " (portal would not let in)");
            return;
        }
        double dist = Math.hypot(portal.x() - h.x(), portal.y() - h.y());
        WorldSnapshot.Portal object = serverPortal(w, portal);
        boolean offered = object != null && w.activatable().containsKey(object.id());
        if (offered && dist <= JUMP_RANGE) {
            if (pressedAtNanos != 0 && now - pressedAtNanos < JUMP_ANSWER_MS * 1_000_000) {
                return; // pressed, waiting for the server
            }
            if (pressAtNanos == 0) {
                pressAtNanos = now + ms(PRESS_MIN_MS, PRESS_MAX_MS);
            }
            if (now >= pressAtNanos && presses >= REFUSED_PRESSES && h.level() > 0 && closedMaps.getAsBoolean()) {
                refused.merge(portal.toId(), h.level(), Math::max);
                fail("portal to " + portal.toName() + " does not let through after " + presses + " presses — the map seems closed for "
                        + "level " + h.level());
                return;
            }
            if (now >= pressAtNanos) {
                presses++;
                sender.accept(new JumpRequest());
                jumps++;
                pressedAtNanos = now;
                pressAtNanos = 0;
                log.info("Jump to {}", portal.toName());
            }
        }
        // keep flying onto the portal meanwhile, like a player who clicked it
        if (nav.idle() || nav.destination().x() != portal.x() || nav.destination().y() != portal.y()) {
            if (dist > PORTAL_MATCH) {
                nav.moveTo(portal.x(), portal.y(), true);
            }
        }
        nav.tick();
    }

    private void arrive(WorldSnapshot.Hero h) {
        if (Double.isNaN(targetX)) {
            state = State.ARRIVED;
            return;
        }
        if (!finalLeg) {
            nav.moveTo(targetX, targetY, false);
            finalLeg = true;
        }
        nav.tick();
        if (nav.idle()) {
            state = State.ARRIVED;
        }
    }

    /** The server's object for a catalog portal (same place). */
    private static WorldSnapshot.Portal serverPortal(WorldSnapshot w, MapCatalog.Portal p) {
        for (WorldSnapshot.Portal o : w.portals().values()) {
            if (Math.hypot(o.x() - p.x(), o.y() - p.y()) <= PORTAL_MATCH) {
                return o;
            }
        }
        return null;
    }

    private void fail(String why) {
        log.warn("Travel impossible: {}", why);
        failure = why;
        state = State.FAILED;
        nav.stop();
    }

    private long ms(long min, long max) {
        return (min + (long) (random.nextDouble() * (max - min))) * 1_000_000;
    }
}
