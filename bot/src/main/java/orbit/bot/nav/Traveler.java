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
     * In the jump range with the portal not offered this long: step out of its range and in again (never a press without
     * the offer).
     * The server offers a portal when the ship enters its range; a ship already inside after a relogin got no offer and
     * stood on the portal for over an hour, the travel waiting in silence (live 2026-12-10, 2-8 → 2-7 after a sale).
     */
    static final long OFFER_WAIT_MS = 15_000;
    /** Out of the portal's range by this much when stepping out (the server offers it up to ~500). */
    static final double STEP_OUT = 700;
    /**
     * Times out and in with no offer before a new login (about 1.5 min, as a common approach refreshes the game after
     * 90 s of a portal that does not jump): live 2026-12-10, after a jump on the same server the server kept the ship
     * at the arrival point while the bot flew on, sent no position and offered no portal; a login places the ship anew.
     */
    static final int RELOG_STEP_OUTS = 3;
    /** Nothing done after asking for the login meanwhile (it comes in 2–6 s). */
    static final long RELOG_PAUSE_MS = 20_000;
    /** A new login of the game connection ({@code null}: none, only stepping out). */
    private Runnable refresh;

    /** The way to log in again when a portal is never offered (the same one the runner uses). */
    public void setRefresh(Runnable refresh) {
        this.refresh = refresh;
    }

    /** Stepping out given up after this (blocked on the way): back to the portal all the same. */
    static final long STEP_MAX_MS = 30_000;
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
    /** In the jump range with no offer since (nanos, {@code 0} not so). */
    private long unofferedSince;
    /** Stepping out of the portal's range to enter it again: the point, NaN when not. */
    private double stepX = Double.NaN;
    private double stepY = Double.NaN;
    /** Times out of the portal's range and in again at this portal with no offer. */
    private int stepOuts;
    private long stepSince;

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
        resetOffer();
        nav.stop();
        // a moment to decide, like a player choosing the next destination
        resumeAtNanos = Math.max(resumeAtNanos, clock.getAsLong() + ms(DECIDE_MIN_MS, DECIDE_MAX_MS));
    }

    public State state() {
        return state;
    }

    /** Times the ship went out of the current portal's range and in again without the server offering it. */
    public int unofferedStepOuts() {
        return stepOuts;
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
            resetOffer();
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
        if (!Double.isNaN(stepX)) {
            if (dist < JUMP_RANGE + STEP_OUT * 0.8 && !offered && now - stepSince < STEP_MAX_MS * 1_000_000) {
                if (nav.idle() || nav.destination().x() != stepX || nav.destination().y() != stepY) {
                    nav.moveTo(stepX, stepY, true);
                }
                nav.tick();
                return; // still inside: out first
            }
            stepX = Double.NaN; // out (or offered meanwhile): back onto the portal, the server offers it on the way in
            stepY = Double.NaN;
            unofferedSince = 0;
        }
        if (!offered && dist <= JUMP_RANGE && pressedAtNanos == 0) {
            if (unofferedSince == 0) {
                unofferedSince = now;
            } else if (now - unofferedSince > OFFER_WAIT_MS * 1_000_000 && stepOuts >= RELOG_STEP_OUTS
                    && refresh != null) {
                log.warn("Portal to {} not offered after {} times out and in — the server does not have the ship where"
                        + " the bot does: logging in again", portal.toName(), stepOuts);
                resetOffer();
                resumeAtNanos = now + RELOG_PAUSE_MS * 1_000_000;
                nav.stop();
                refresh.run();
                return;
            } else if (now - unofferedSince > OFFER_WAIT_MS * 1_000_000) {
                unofferedSince = 0;
                stepOuts++;
                double[] out = stepOut(h.x(), h.y(), portal.x(), portal.y(), catalog.info(h.mapId()));
                stepX = out[0];
                stepY = out[1];
                stepSince = now;
                // never a press without the offer: with the server holding the ship elsewhere it jumped through the
                // portal there (live 2026-12-10: 2-3's portal to 2-4 pressed blind, the ship taken back to 2-2)
                if (stepOuts == 1) {
                    log.info("Portal to {} not offered for {} s — out of its range and back in", portal.toName(),
                            OFFER_WAIT_MS / 1_000);
                } else {
                    log.warn("Portal to {} still not offered after {} times out and in — the server does not seem to"
                            + " have the ship where the bot does", portal.toName(), stepOuts - 1);
                }
                nav.moveTo(stepX, stepY, true);
                nav.tick();
                return;
            }
        } else if (offered) {
            unofferedSince = 0;
        }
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

    private void resetOffer() {
        unofferedSince = 0;
        stepX = Double.NaN;
        stepY = Double.NaN;
        stepOuts = 0;
    }

    /**
     * A point out of the portal's range: straight away from it through the ship (the map's middle when the ship is on it),
     * kept inside the map.
     */
    static double[] stepOut(double x, double y, double px, double py, MapCatalog.MapInfo map) {
        double[] away = outAlong(x - px, y - py, px, py, map);
        if (Math.hypot(away[0] - px, away[1] - py) >= JUMP_RANGE + STEP_OUT * 0.8) {
            return away;
        }
        // the way through the ship ends at the map's edge (a portal in a corner): towards the map's middle instead
        double mx = map != null && map.width() > 0 ? map.width() / 2.0 : px - 1;
        double my = map != null && map.height() > 0 ? map.height() / 2.0 : py;
        return outAlong(mx - px, my - py, px, py, map);
    }

    private static double[] outAlong(double dx, double dy, double px, double py, MapCatalog.MapInfo map) {
        double len = Math.hypot(dx, dy);
        if (len < 1) {
            dx = -1;
            dy = 0;
            len = 1;
        }
        double r = JUMP_RANGE + STEP_OUT;
        double ox = px + dx / len * r;
        double oy = py + dy / len * r;
        if (map != null && map.width() > 0) {
            ox = Math.max(100, Math.min(map.width() - 100, ox));
            oy = Math.max(100, Math.min(map.height() - 100, oy));
        }
        return new double[] {ox, oy};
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
