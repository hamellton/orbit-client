package orbit.bot.run;

import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import orbit.config.ItemCatalog;
import orbit.world.WorldSnapshot;
import orbit.world.maps.MapCatalog;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * A new cloaking CPU when the fitted one has no charges left (cloak CPUs crafted and fitted when used up, in a free
 * window: a flight to the own base on x-8 or x-1 (the nearer), a new CPU fitted and on with the work, as a common behemoth cycle does; its
 * log: «cloak craft to base» 2-BL → 2-8 and back in ~1.5 min). In a free
 * window ({@link BotModule#freeFor}) the ship flies to its company's x-8 or x-1 (the nearer), into the base, and there:
 * <ol>
 *   <li>asks the site for the account's CL04K-XL CPUs ({@link HangarAccess#cpus});</li>
 *   <li>no spare with charges and {@link CloakPlan#craft} — crafts one in the assembly
 *       ({@code recipe_blueprint-cloakcpu-blacklight}, as {@link CraftWatch}) and asks again;</li>
 *   <li>fits the spare with the most charges into each config that had a cloak (both when none had), the empty one
 *       taken out first — the inventory page's own move ({@link HangarAccess#move});</li>
 *   <li>waits for the game's item bar to count the charges; no count in {@link #GAME_MS} — logs in again
 *       ({@code refresh}), as the game reads the equipment at a login.</li>
 * </ol>
 * Then the module takes the ship back. A failed trip is not tried again for {@link #RETRY_MS}.
 *
 * <p>The same trip takes the pet's lasers off when the module asks for it ({@link BotModule#petLasersOff}; at the
 * behemoth the pet's lasers can bring minus honor, so they come off): once a session the
 * site's hangar view is read ({@link HangarAccess#petLasers}, from anywhere); lasers in a config — in a free window to
 * the base, out of each config in one move ({@link HangarAccess#petLasersOff}), checked on the site, then a new login so
 * the game reads the pet's equipment again.
 */
final class CloakCare {

    private static final Logger log = LoggerFactory.getLogger(CloakCare.class);

    static final String CLOAK = "equipment_extra_cpu_cl04k-xl";
    static final String RECIPE = "recipe_blueprint-cloakcpu-blacklight";
    /** The free window the trip needs: there, the base, back (a reference cycle: ~1.5 min from 2-BL). */
    static final long WINDOW_MS = 4 * 60_000L;
    /** Nothing before the game has sent its item bar for a while after a login. */
    static final long SETTLE_MS = 30_000;
    static final long RETRY_MS = 15 * 60_000L;
    /** A trip longer than this is given up (the module's work comes first). */
    static final long TRIP_MS = 10 * 60_000L;
    /** By the HQ this long without the station flag: on anyway (the site says if it minds). */
    static final long STATION_MS = 60_000;
    /** In the station this long before the site's calls. */
    static final long STATION_SETTLE_MS = 8_000;
    /** {@code AssetTypeModule}: a base's headquarters. */
    static final int HQ = 46;
    /** A started build still not seen building after this: it did not start. */
    static final long BUILD_START_MS = 20_000;
    static final long BUILD_MS = 5 * 60_000L;
    /** The game counts the new CPU's charges within this, else a new login. */
    static final long GAME_MS = 20_000;
    static final long AFTER_REFRESH_MS = 120_000;
    /**
     * Between two site calls (live 2026-11-14 on int1: the move right after the hangar view — «En son eylemden çok kısa bir
     * süre sonra bir eylem…», an action too soon after the last one); a refusal of that kind is tried once more after it.
     * Tests set it to 0.
     */
    static volatile long SITE_GAP_MIN_MS = 3_000;
    static volatile long SITE_GAP_MAX_MS = 6_000;
    /** A refused move is tried again after these waits. */
    static final long[] RETRY_WAITS_MS = {20_000, 40_000};
    /** After a new login this long, the game is taken as back with the new equipment. */
    static final long RELOGIN_MS = 15_000;

    private enum Step { TO_BASE, TO_STATION, PET, ASK, CRAFT, FIT, GAME }

    private final BotContext ctx;
    private volatile HangarAccess hangar;
    private volatile Runnable refresh;
    private final ExecutorService worker = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "hangar");
        t.setDaemon(true);
        return t;
    });
    private final java.util.Map<String, String> logContext = org.slf4j.MDC.getCopyOfContextMap();

    private Step step;
    private long tripAt;
    private long since;
    private long failedAt = Long.MIN_VALUE / 2;
    private final long startedAt;
    private int baseMap;
    private long stationSince;
    private boolean crafted;
    private boolean buildAsked;
    private boolean collectAsked;
    private boolean refreshed;
    private int charges;
    /** The site's answer, set by the worker: the CPUs, or the failure. */
    private volatile List<HangarAccess.Cpu> answer;
    private volatile String error;
    private volatile boolean working;
    private String told = "";
    /** The plan the trip started with (the config may change under way). */
    private CloakPlan currentPlan;
    /** What this trip is for: a new cloaking CPU, the pet's lasers off. */
    private boolean cloakTrip;
    private boolean petTrip;
    /** The site changed the pet's equipment: the game reads it at a login. */
    private boolean needRelogin;
    /** The pet's lasers per config by the site, {@code null} until read; the worker sets it. */
    private volatile java.util.Map<Integer, List<String>> petLasers;
    private volatile String petError;
    private long petAskedAt = Long.MIN_VALUE / 2;
    private boolean petAsked;
    private volatile int petRemoved;

    CloakCare(BotContext ctx) {
        this.ctx = ctx;
        this.startedAt = ctx.now();
    }

    void setHangar(HangarAccess hangar) {
        this.hangar = hangar;
    }

    void setRefresh(Runnable refresh) {
        this.refresh = refresh;
    }

    /** Busy with a trip (the runner shows it). */
    boolean active() {
        return step != null;
    }

    /** What the trip is doing, for the runner's status line. */
    String status() {
        if (petTrip && !cloakTrip) {
            return "Removing pet lasers at the base";
        }
        return petTrip ? "Cloak ran out — equipping the CPU, removing the pet's lasers"
                : "Cloak ran out — fitting a new CPU";
    }

    /** No charges left in any cloaking CPU, by the item bar; false while the item bar is not there. */
    static boolean empty(WorldSnapshot w) {
        if (w.items().isEmpty()) {
            return false;
        }
        for (String id : ItemCatalog.CLOAKS) {
            WorldSnapshot.Item i = w.items().get(id);
            if (i != null && i.counter() > 0) {
                return false;
            }
        }
        return true;
    }

    /**
     * One step; true while it flies the ship or waits in the base.
     *
     * @param free the module has a free window of {@link #WINDOW_MS}
     */
    boolean tick(boolean busy, boolean free, CloakPlan plan) {
        return tick(busy, free, plan, false);
    }

    /**
     * One step; true while it flies the ship or waits in the base.
     *
     * @param free   the module has a free window of {@link #WINDOW_MS}
     * @param petOff the module wants the pet without lasers (only with the pet in use)
     */
    boolean tick(boolean busy, boolean free, CloakPlan plan, boolean petOff) {
        WorldSnapshot w = ctx.world().get();
        long now = ctx.now();
        petOff = petOff && ctx.config().get().pet().enabled();
        if (step == null) {
            if (petOff) {
                checkPet(now);
            }
            boolean cloakNeed = plan != null && empty(w);
            java.util.Map<Integer, List<String>> pl = petLasers;
            boolean petNeed = petOff && pl != null && !pl.isEmpty();
            if (!cloakNeed && !petNeed || hangar == null || busy || !free || w.hero().id() == 0 || w.death() != null
                    || w.jumpingTo() != 0 // mid-jump the map is about to change (live 2026-11-14: decided on 2-8 as it left)
                    || ms(now - startedAt) < SETTLE_MS || ms(now - failedAt) < RETRY_MS) {
                if (plan != null && hangar == null && empty(w)) {
                    tell("Cloak ran out and the account's site is unavailable — cannot install a new CPU");
                }
                return false;
            }
            cloakTrip = cloakNeed;
            petTrip = petNeed;
            baseMap = homeBase(w.hero());
            if (baseMap == 0) {
                return fail("no route to own x-8 or x-1");
            }
            if (petNeed) {
                log.info("Pet has lasers ({}) — flying to {} remove them{}", count(pl), ctx.maps().info(baseMap).name(),
                        cloakNeed ? " and fit a new cloaking processor" : "");
            } else {
                log.info("Cloak ran out — flying to {} for a new processor (there's a window before the Behemoth)",
                        ctx.maps().info(baseMap).name());
            }
            step = Step.TO_BASE;
            tripAt = now;
            since = now;
            crafted = false;
            refreshed = false;
            needRelogin = false;
            currentPlan = plan;
            ctx.traveler().travel(baseMap, Double.NaN, Double.NaN);
        }
        if (ms(now - tripAt) > TRIP_MS) {
            return fail("within " + TRIP_MS / 60_000 + " min it did not work");
        }
        return switch (step) {
            case TO_BASE -> toBase(w, now);
            case TO_STATION -> toStation(w, now);
            case PET -> pet(w, now);
            case ASK -> ask(now);
            case CRAFT -> craft(w, now);
            case FIT -> fit(now);
            case GAME -> game(w, now);
        };
    }

    private boolean toBase(WorldSnapshot w, long now) {
        if (w.hero().mapId() != baseMap) {
            orbit.bot.nav.Traveler.State s = ctx.traveler().state();
            if (s == orbit.bot.nav.Traveler.State.FAILED) {
                return fail("no route to " + ctx.maps().info(baseMap).name());
            }
            if (s != orbit.bot.nav.Traveler.State.TRAVELLING) {
                ctx.traveler().travel(baseMap, Double.NaN, Double.NaN); // after a revive or a pause
            }
            ctx.ship().want(ctx.config().get().general().travel());
            ctx.traveler().tick();
            return true;
        }
        go(Step.TO_STATION, now);
        return true;
    }

    private boolean toStation(WorldSnapshot w, long now) {
        WorldSnapshot.Hero h = w.hero();
        if (h.mapId() != baseMap) {
            // left the base map after all (a jump under way, a death): fly back first
            ctx.traveler().travel(baseMap, Double.NaN, Double.NaN);
            go(Step.TO_BASE, now);
            return true;
        }
        // the HQ itself: any base building counted (live 2026-11-14 on 2-8: «at the base» by the portal, 9 000 off the HQ,
        // and the site refused the fitting)
        WorldSnapshot.Asset hq = w.assets().values().stream()
                .filter(a -> (a.type() == HQ || "HQ".equalsIgnoreCase(a.name())) && (a.factionId() == 0 || a.factionId() == h.factionId()))
                .min(Comparator.comparingDouble(a -> Math.hypot(a.x() - h.x(), a.y() - h.y()))).orElse(null);
        if (hq == null) {
            return ms(now - since) > 10_000 ? fail("on " + ctx.maps().info(h.mapId()).name() + " base HQ not seen") : true;
        }
        if (Math.hypot(hq.x() - h.x(), hq.y() - h.y()) > SafePlaces.AT_BASE) {
            if (ctx.nav().idle() || ctx.nav().destination().x() != hq.x()) {
                ctx.nav().moveTo(hq.x(), hq.y(), true);
            }
            ctx.ship().want(ctx.config().get().general().travel());
            ctx.nav().tick();
            since = now;
            stationSince = 0;
            return true;
        }
        ctx.nav().stop();
        if (h.beacon().inStation()) {
            if (stationSince == 0) {
                stationSince = now;
            }
            if (ms(now - stationSince) < STATION_SETTLE_MS) {
                return true; // a moment in the station first, as a player opening the site
            }
        } else if (ms(now - since) < STATION_MS) {
            return true;
        } else {
            log.info("At HQ {} s, and the game doesn't say «at station» — trying anyway", STATION_MS / 1000);
        }
        if (petTrip) {
            log.info("At base — removing pet lasers on the site");
            petOffSite(now);
            return true;
        }
        log.info("At base — checking spare cloak processors on the site");
        askSite(now);
        return true;
    }

    /** The pet's lasers read once a session (and again after a failed read, later), on the worker. */
    private void checkPet(long now) {
        HangarAccess site = hangar;
        if (site == null || petLasers != null || ms(now - startedAt) < SETTLE_MS) {
            return;
        }
        if (petAsked && ms(now - petAskedAt) < RETRY_MS) {
            return;
        }
        if (petAsked && petError != null) {
            log.warn("Cannot read pet lasers on the site: {} — will check in {} min", petError, RETRY_MS / 60_000);
            petError = null;
        }
        petAsked = true;
        petAskedAt = now;
        worker.execute(() -> {
            if (logContext != null) {
                org.slf4j.MDC.setContextMap(logContext);
            }
            try {
                java.util.Map<Integer, List<String>> pl = site.petLasers();
                if (pl.isEmpty()) {
                    log.info("Pet has no lasers — nothing to remove");
                } else {
                    log.info("Pet has lasers: {} — will remove at base in a free window", configsText(pl));
                }
                petLasers = pl;
            } catch (Exception e) {
                petError = e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
            }
        });
    }

    private void petOffSite(long now) {
        HangarAccess site = hangar;
        error = null;
        petRemoved = 0;
        go(Step.PET, now);
        run(() -> {
            gap();
            java.util.Map<Integer, List<String>> pl = new java.util.TreeMap<>(site.petLasers());
            for (var e : pl.entrySet()) {
                retried(() -> site.petLasersOff(e.getKey(), e.getValue()));
                petRemoved += e.getValue().size();
            }
            if (!pl.isEmpty()) {
                gap();
                java.util.Map<Integer, List<String>> after = site.petLasers();
                if (!after.isEmpty()) {
                    throw new java.io.IOException("after removal the pet still has lasers: " + configsText(after));
                }
            }
            petLasers = java.util.Map.of();
        });
    }

    private boolean pet(WorldSnapshot w, long now) {
        if (working) {
            return true;
        }
        if (error != null) {
            return fail("pet lasers: " + error);
        }
        if (petRemoved > 0) {
            log.info("Pet lasers removed on the site ({} pcs.)", petRemoved);
            needRelogin = true;
        } else {
            log.info("Pet has no lasers anymore");
        }
        petTrip = false;
        if (cloakTrip && empty(w)) {
            log.info("Checking spare cloak CPUs on the site");
            askSite(now);
        } else {
            cloakTrip = false;
            go(Step.GAME, now);
        }
        return true;
    }

    private void askSite(long now) {
        answer = null;
        error = null;
        HangarAccess site = hangar;
        go(Step.ASK, now);
        run(() -> {
            gap();
            answer = site.cpus(CLOAK);
        });
    }

    private boolean ask(long now) {
        if (working) {
            return true;
        }
        if (error != null) {
            return fail("site: " + error);
        }
        List<HangarAccess.Cpu> cpus = answer;
        if (cpus == null) {
            return fail("the site did not answer");
        }
        HangarAccess.Cpu spare = best(cpus);
        if (spare != null) {
            log.info("Spare cloak processor: {} charges — placing", spare.charges());
            fitAll(cpus, spare, now);
            return true;
        }
        CloakPlan plan = currentPlan;
        if (crafted || plan == null || !plan.craft()) {
            return fail(crafted ? "after crafting there is no spare CPU on the site" : "no spare CPU, crafting is off");
        }
        log.info("No spare processor — crafting {} pcs.", plan.amount());
        buildAsked = false;
        collectAsked = false;
        go(Step.CRAFT, now);
        return true;
    }

    private boolean craft(WorldSnapshot w, long now) {
        WorldSnapshot.Recipe r = w.inventory().recipes().get(RECIPE);
        if (r == null) {
            return ms(now - since) > 10_000 ? fail("the cloak CPU recipe is not in the game build") : true;
        }
        switch (r.state()) {
            case AVAILABLE -> {
                if (!buildAsked) {
                    buildAsked = true;
                    int n = currentPlan == null ? 1 : currentPlan.amount();
                    ctx.actions().assemblyWindow();
                    ctx.actions().assemblyBuild(RECIPE, n);
                    ctx.actions().assemblyWindow();
                    since = now;
                } else if (collectAsked) {
                    // collected: the new CPU is in the inventory a moment later
                    crafted = true;
                    if (ms(now - since) > 3_000) {
                        log.info("Crafted — checking the site again");
                        askSite(now);
                    }
                } else if (ms(now - since) > BUILD_START_MS) {
                    return fail("assembly did not start (not enough resources?)");
                }
            }
            case BUILDING -> {
                buildAsked = true;
                if (ms(now - since) > BUILD_MS) {
                    return fail("assembly takes longer than " + BUILD_MS / 60_000 + " min");
                }
            }
            case READY -> {
                if (!collectAsked || ms(now - since) > 30_000) {
                    collectAsked = true;
                    since = now;
                    ctx.actions().assemblyWindow();
                    ctx.actions().assemblyCollect(RECIPE);
                    ctx.actions().assemblyWindow();
                }
            }
            case UNAVAILABLE -> {
                return fail(r.unavailable() == 0 ? "cloak CPUs already at maximum" : "CPU recipe exhausted");
            }
            default -> {
                return ms(now - since) > 10_000 ? fail("the CPU recipe is in an unclear state") : true;
            }
        }
        return true;
    }

    /** A spare with the most charges, none when no spare has any. */
    static HangarAccess.Cpu best(List<HangarAccess.Cpu> cpus) {
        return cpus.stream().filter(c -> c.spare() && c.charges() != 0)
                .max(Comparator.comparingInt(HangarAccess.Cpu::charges)).orElse(null);
    }

    /**
     * The configs to fit: both, always — the bot switches between them, and a trip cut short may have left one without
     * its cloak (live 2026-11-14: the site refused the second move).
     */
    static Set<Integer> configs(List<HangarAccess.Cpu> cpus) {
        return new java.util.TreeSet<>(Set.of(1, 2));
    }

    private void fitAll(List<HangarAccess.Cpu> cpus, HangarAccess.Cpu spare, long now) {
        HangarAccess site = hangar;
        Set<Integer> configs = configs(cpus);
        charges = spare.charges();
        error = null;
        answer = null;
        go(Step.FIT, now);
        run(() -> {
            for (int config : configs) {
                for (HangarAccess.Cpu old : cpus) {
                    if (old.configs().contains(config) && old.charges() <= 0) {
                        move(site, old.id(), config, false); // the empty one out: its slot for the new
                    }
                }
                move(site, spare.id(), config, true);
            }
            gap();
            List<HangarAccess.Cpu> after = site.cpus(CLOAK);
            HangarAccess.Cpu now2 = after.stream().filter(c -> c.id().equals(spare.id())).findFirst().orElse(null);
            if (now2 == null || !now2.configs().containsAll(configs)) {
                throw new java.io.IOException("after equipping, the CPU is not in configs " + configs);
            }
            answer = after;
        });
    }

    /** One move after the site's gap; refused as too soon — once more after another gap. */
    private void move(HangarAccess site, String id, int config, boolean toShip) throws Exception {
        retried(() -> site.move(id, config, toShip));
    }

    /** A site call after the site's gap; refused — again after {@link #RETRY_WAITS_MS}. */
    private void retried(Job call) throws Exception {
        gap();
        for (int attempt = 0; ; attempt++) {
            try {
                call.run();
                return;
            } catch (java.io.IOException e) {
                if (attempt >= RETRY_WAITS_MS.length) {
                    throw e;
                }
                log.info("Site: «{}» — will retry in {} s", e.getMessage(), RETRY_WAITS_MS[attempt] / 1000);
                if (SITE_GAP_MAX_MS > 0) {
                    Thread.sleep(RETRY_WAITS_MS[attempt]);
                }
            }
        }
    }

    private void gap() throws InterruptedException {
        long min = SITE_GAP_MIN_MS;
        long max = SITE_GAP_MAX_MS;
        if (max > 0) {
            Thread.sleep(min + (long) (ctx.random().nextDouble() * (max - min)));
        }
    }

    private boolean fit(long now) {
        if (working) {
            return true;
        }
        if (error != null) {
            return fail("install: " + error);
        }
        log.info("Cloak CPU set on the site ({} charges) — waiting for the game to see it", charges);
        go(Step.GAME, now);
        return true;
    }

    private boolean game(WorldSnapshot w, long now) {
        boolean cloakOk = !cloakTrip || !empty(w);
        if (!refreshed) {
            if (cloakOk && !needRelogin) {
                log.info(cloakTrip ? "Cloak available again — back to work" : "Back to work");
                return done();
            }
            if (needRelogin || ms(now - since) > GAME_MS) {
                Runnable r = refresh;
                if (r == null) {
                    return needRelogin && cloakOk ? done() : fail("the game does not see the new CPU and relogging is not possible");
                }
                refreshed = true;
                since = now;
                log.info(needRelogin ? "Relogging so the game rereads the pet's equipment"
                        : "The game does not see the new processor — relogging so it rereads the equipment");
                Thread.ofVirtual().name("refresh").start(r);
            }
            return true;
        }
        if (cloakOk && w.hero().id() != 0 && ms(now - since) > RELOGIN_MS) {
            log.info(cloakTrip ? "Cloak available again — back to work" : "Relogged — back to work");
            return done();
        }
        if (ms(now - since) > AFTER_REFRESH_MS) {
            return cloakTrip ? fail("and after relogin the game does not see the new CPU") : done();
        }
        return true;
    }

    private void run(Job job) {
        working = true;
        worker.execute(() -> {
            if (logContext != null) {
                org.slf4j.MDC.setContextMap(logContext);
            }
            try {
                job.run();
            } catch (Exception e) {
                error = e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
            } finally {
                working = false;
            }
        });
    }

    private interface Job {
        void run() throws Exception;
    }

    private void go(Step s, long now) {
        step = s;
        since = now;
    }

    private boolean done() {
        step = null;
        told = "";
        cloakTrip = false;
        petTrip = false;
        needRelogin = false;
        return false;
    }

    private boolean fail(String why) {
        String what = petTrip && cloakTrip ? "Cloak CPU not fitted, pet lasers not removed"
                : petTrip ? "Pet lasers not removed" : "New cloak CPU not equipped";
        log.warn("{}: {} — will retry in {} min", what, why, RETRY_MS / 60_000);
        failedAt = ctx.now();
        step = null;
        cloakTrip = false;
        petTrip = false;
        if (needRelogin && refresh != null && !refreshed) {
            Thread.ofVirtual().name("refresh").start(refresh); // the pet's lasers are off: the game reads it at a login
        }
        needRelogin = false;
        ctx.nav().stop();
        return false;
    }

    private static int count(java.util.Map<Integer, List<String>> pl) {
        return pl.values().stream().mapToInt(List::size).sum();
    }

    /** The charges per config, e.g. "config 1: 7 pcs, config 2: 7 pcs". */
    private static String configsText(java.util.Map<Integer, List<String>> pl) {
        return String.join(", ", pl.entrySet().stream().map(e -> "config " + e.getKey() + ": " + e.getValue().size() + " pcs.")
                .toList());
    }

    /** The company's x-8 (the cloak's base, as 2-8 for 2-BL), when a way there is known. */
    /**
     * The own base to fly to: of the company's x-8 and x-1 the one fewer jumps away (2026-12-09, chosen: «the nearer of x-8
     * and x-1»; from the Blacklight maps that is x-8 as before), the ship's own map when it is one of them; {@code 0} — no
     * way to either.
     */
    private int homeBase(WorldSnapshot.Hero h) {
        int best = 0;
        int bestJumps = Integer.MAX_VALUE;
        for (String n : List.of("-8", "-1")) {
            MapCatalog.MapInfo m = ctx.maps().byName(h.factionId() + n);
            if (m == null) {
                continue;
            }
            if (m.id() == h.mapId()) {
                return m.id();
            }
            int jumps = orbit.bot.nav.Router.route(ctx.maps(), h.mapId(), h.x(), h.y(), m.id(), h.factionId(),
                    h.level() > 0 ? h.level() : Integer.MAX_VALUE).size();
            if (jumps > 0 && jumps < bestJumps) {
                best = m.id();
                bestJumps = jumps;
            }
        }
        return best;
    }

    private void tell(String s) {
        if (!s.equals(told)) {
            told = s;
            log.info(s);
        }
    }

    private static long ms(long nanos) {
        return nanos / 1_000_000;
    }
}
