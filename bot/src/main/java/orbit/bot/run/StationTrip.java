package orbit.bot.run;

import java.util.Comparator;
import orbit.world.WorldSnapshot;
import orbit.world.maps.MapCatalog;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * A short stay by the own base's headquarters when the leveling watch asks for one ({@link Stats#stationWanted}, the
 * game's in-client hangar fits a particle cannon only there — docs/CANNONS.md §8): in a free window the ship flies to the
 * nearest of its company's x-1 and x-8 (to the HQ) and of 5-2 (to its station), and waits there while the wish lasts;
 * then the module takes it back.
 * A trip that does not get there in {@link #TRIP_MS} is given up for {@link #RETRY_MS}.
 */
final class StationTrip {

    private static final Logger log = LoggerFactory.getLogger(StationTrip.class);

    static final long WINDOW_MS = 4 * 60_000L;
    static final long TRIP_MS = 10 * 60_000L;
    static final long RETRY_MS = 15 * 60_000L;
    /** At the HQ this long at most (the watch fits within seconds of seeing the ship there). */
    static final long STAY_MS = 3 * 60_000L;

    private final BotContext ctx;
    private int baseMap;
    private boolean on;
    private boolean there;
    private long tripAt;
    private long arrivedAt;
    private long failedAt = Long.MIN_VALUE / 2;

    StationTrip(BotContext ctx) {
        this.ctx = ctx;
    }

    /** True while the trip has the ship (the module paused). */
    boolean tick(boolean busy, boolean free) {
        WorldSnapshot w = ctx.world().get();
        long now = ctx.now();
        Stats stats = ctx.stats();
        boolean wanted = stats != null && stats.stationWanted > System.currentTimeMillis();
        if (!on) {
            if (!wanted || busy || !free || w == null || w.hero() == null || w.hero().id() == 0 || w.death() != null
                    || w.jumpingTo() != 0 || ms(now - failedAt) < RETRY_MS) {
                return false;
            }
            baseMap = nearestBase(w.hero());
            if (baseMap == 0) {
                return fail("no route to the home base");
            }
            log.info("Base station: flying to HQ at {} ({})", ctx.maps().info(baseMap).name(), stats.stationWhy);
            on = true;
            there = false;
            tripAt = now;
            ctx.traveler().travel(baseMap, Double.NaN, Double.NaN);
        }
        if (!wanted) {
            log.info("Base station: done — back to work");
            on = false;
            return false;
        }
        if (w == null || w.hero() == null || w.death() != null) {
            on = false;
            return false;
        }
        WorldSnapshot.Hero h = w.hero();
        if (!there && ms(now - tripAt) > TRIP_MS) {
            return fail("within " + TRIP_MS / 60_000 + " min did not arrive");
        }
        if (h.mapId() != baseMap) {
            there = false;
            orbit.bot.nav.Traveler.State s = ctx.traveler().state();
            if (s == orbit.bot.nav.Traveler.State.FAILED) {
                return fail("no route to " + ctx.maps().info(baseMap).name());
            }
            if (s != orbit.bot.nav.Traveler.State.TRAVELLING) {
                ctx.traveler().travel(baseMap, Double.NaN, Double.NaN);
            }
            ctx.ship().want(ctx.config().get().general().travel());
            ctx.traveler().tick();
            return true;
        }
        // on 5-2 the neutral station (OreTrade) stands for the HQ: the game moves a cannon by it too (the user's word,
        // 2026-12-03); next door to the palladium of 5-3
        boolean upper = MIDDLE.equals(ctx.maps().info(h.mapId()).name());
        WorldSnapshot.Asset hq = w.assets().values().stream()
                .filter(a -> (upper ? MIDDLE_STATION.equalsIgnoreCase(a.name())
                        : a.type() == CloakCare.HQ || "HQ".equalsIgnoreCase(a.name()))
                        && (a.factionId() == 0 || a.factionId() == h.factionId()))
                .min(Comparator.comparingDouble(a -> Math.hypot(a.x() - h.x(), a.y() - h.y()))).orElse(null);
        if (hq == null) {
            return ms(now - tripAt) > TRIP_MS ? fail("base HQ not visible") : true;
        }
        if (Math.hypot(hq.x() - h.x(), hq.y() - h.y()) > SafePlaces.AT_BASE) {
            if (ctx.nav().idle() || ctx.nav().destination().x() != hq.x()) {
                ctx.nav().moveTo(hq.x(), hq.y(), true);
            }
            ctx.ship().want(ctx.config().get().general().travel());
            ctx.nav().tick();
            return true;
        }
        if (!there) {
            there = true;
            arrivedAt = now;
            ctx.nav().stop();
            log.info("Base station: at HQ — waiting");
        }
        if (ms(now - arrivedAt) > STAY_MS) {
            return fail("at HQ " + STAY_MS / 60_000 + " min, and the job isn't done");
        }
        return true;
    }

    private boolean fail(String why) {
        log.warn("Base station: {} — will retry in {} min", why, RETRY_MS / 60_000);
        failedAt = ctx.now();
        on = false;
        return false;
    }

    /** The map in the middle with a station where cannons are moved too, and that station's name. */
    static final String MIDDLE = "5-2";
    static final String MIDDLE_STATION = "OreTrade";

    /** The nearest of the company's x-1 and x-8 and of 5-2 (by portals on the way), 0 none reachable. */
    private int nearestBase(WorldSnapshot.Hero h) {
        int best = 0;
        int hops = Integer.MAX_VALUE;
        for (String n : new String[] {h.factionId() + "-1", h.factionId() + "-8", MIDDLE}) {
            MapCatalog.MapInfo m = ctx.maps().byName(n);
            if (m == null) {
                continue;
            }
            if (m.id() == h.mapId()) {
                return m.id();
            }
            var route = orbit.bot.nav.Router.route(ctx.maps(), h.mapId(), h.x(), h.y(), m.id(), h.factionId(),
                    h.level() > 0 ? h.level() : Integer.MAX_VALUE);
            if (!route.isEmpty() && route.size() < hops) {
                hops = route.size();
                best = m.id();
            }
        }
        return best;
    }

    private static long ms(long nanos) {
        return nanos / 1_000_000;
    }
}
