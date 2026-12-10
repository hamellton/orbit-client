package orbit.app;

import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import orbit.auth.AuthClient;
import orbit.bot.level.AccountState;
import orbit.bot.level.Advisor;
import orbit.bot.level.LevelPlan;
import orbit.bot.level.SiteHangars;
import orbit.config.ConfigStore;
import orbit.game.GameConnection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The leveling mode's advisor in the running app (docs/LEVELING.md): while the account plays a config of the folder
 * {@link ConfigStore#LEVELING_FOLDER}, it reads the account from the website and the game now and then and writes the
 * state, the goal and what it would buy to the leveling log ({@code orbit.level} → {@code logs/leveling-<account>.log},
 * never the window). It buys, fits and switches nothing.
 */
final class LevelWatch {

    /** The leveling log: its own file per account, kept out of the window and the journal (logback-app.xml). */
    static final Logger LOG = LoggerFactory.getLogger("orbit.level");

    static final long FIRST_MS = 90_000;
    static final long EVERY_MS = 30 * 60_000L;
    /** Between the rounds: how often Sunday's Zeta is looked at for its spent energy (status and snapshot only). */
    static final long ZETA_LOOK_MS = 60_000L;
    /** The least time between a round and an early one for Zeta (a ship switch takes a while; the site not asked often). */
    static final long ZETA_GAP_MS = 5 * 60_000L;
    /** After a round, a config changed not by the watch is looked at no sooner than this. */
    static final long CHANGE_GAP_MS = 60_000L;
    /** Between two calls of the site's inventory: it refuses one right after another (live 2026-11-14). */
    static final long GAP_MS = 4_000;

    private LevelWatch() {
    }

    /** On Sunday's Zeta config, out of the gate, the extra energy spent: the round should come now. */
    static boolean zetaSpent(WorldFeed feed, String cfg, String status) {
        if (!ZetaSunday.isZetaConfig(cfg)) {
            return false;
        }
        var snap = feed.snapshot();
        if (snap == null || snap.hero() == null || orbit.config.GateCatalog.instanced(snap.hero().mapId())) {
            return false;
        }
        return ZetaSunday.energyOut(status, snap.gates().samples());
    }

    /**
     * The promerium trip's moment (the round should come now, not in up to half an hour): on the palladium stage's config
     * with the engines below {@link PromeriumTrip#LOW}, or on the trip's config out of a gate with them filled. Reads only
     * the snapshot and the trip's small file.
     */
    static boolean tripDue(WorldFeed feed, String cfg, String account) {
        if (cfg == null || PalladiumStage.phase(account) != PalladiumStage.Phase.RUN) {
            return false;
        }
        var snap = feed.snapshot();
        if (snap == null || snap.hero() == null || orbit.config.GateCatalog.instanced(snap.hero().mapId())) {
            return false;
        }
        long drive = PromeriumTrip.drive(snap);
        if (PromeriumTrip.isTripConfig(cfg)) {
            return drive >= PromeriumTrip.FULL;
        }
        orbit.bot.level.PalladiumKit.Kit kit = orbit.bot.level.PalladiumKit.bundled();
        long capped = PromeriumTrip.cappedAt(account);
        return kit != null && kit.config().equals(cfg) && drive >= 0 && drive < PromeriumTrip.LOW
                && (capped == 0 || System.currentTimeMillis() - capped >= PromeriumTrip.AFTER_CAPPED_MS);
    }

    /**
     * The config played now was set neither by the last round nor asked by the watch since: chosen by hand («Starter»
     * picked while the palladium stage holds, live play: the quests config played for half an hour till the round) or
     * set back by the day's Trinity. The Trinity run itself is left alone: it sets its config back when done.
     */
    static boolean changedElsewhere(String now, String settled, String asked, boolean trinityRuns) {
        return now != null && !trinityRuns && !now.equals(settled) && !now.equals(asked);
    }

    /** Starts the advisor's thread for this game connection; it ends with the game thread. */
    static void start(AuthClient auth, GameConnection conn, WorldFeed feed, String account, Supplier<String> config,
                      BooleanSupplier alive, Supplier<String> status, java.util.function.IntConsumer requestShip0,
                      Runnable refresh, Runnable requestRefit0, java.util.function.Consumer<String> switchConfig0) {
        // the config the watch itself asked last: any other change (by hand, the day's Trinity going back) is looked at
        // by a round within a minute instead of half an hour (docs/LEVELING.md «The "Starter" choice»)
        java.util.concurrent.atomic.AtomicReference<String> asked = new java.util.concurrent.atomic.AtomicReference<>();
        java.util.function.Consumer<String> switchConfig = c -> {
            asked.set(c);
            switchConfig0.accept(c);
        };
        // no re-login for gear and no ship switch inside a gate or on the day's Trinity run: it would end the run (an
        // account left the arena so, live 2026-11-28); the gear waits and the next round asks again
        Runnable requestRefit = () -> {
            if (busy(account, feed)) {
                LOG.info("layout: relogin after gates/Trinity");
            } else {
                requestRefit0.run();
            }
        };
        java.util.function.IntConsumer requestShip = h -> {
            if (busy(account, feed)) {
                LOG.info("ship switch: after gates/Trinity");
            } else {
                requestShip0.accept(h);
            }
        };
        java.util.Map<String, String> ctx = org.slf4j.MDC.getCopyOfContextMap();
        AuctionWatch.start(auth, conn, feed, account, config, alive); // the bids, only on leveling configs too
        Thread.ofVirtual().name("leveling").start(() -> {
            if (ctx != null) {
                org.slf4j.MDC.setContextMap(ctx);
            }
            java.util.Random random = new java.util.Random();
            boolean shapeLogged = false;
            boolean first = true;
            Meter meter = new Meter();
            try {
                // the first wait: the faction looked at every 10 s meanwhile — a starter config of another faction is
                // put right at once (docs/LEVELING.md «The "Starter" choice»)
                long until = System.currentTimeMillis() + FIRST_MS + random.nextInt(60_000);
                boolean factionSeen = false;
                while (alive.getAsBoolean()) {
                    long left = until - System.currentTimeMillis();
                    if (left <= 0) {
                        break;
                    }
                    if (!factionSeen) {
                        factionSeen = factionCheck(feed, account, config.get(), switchConfig);
                    }
                    Thread.sleep(Math.min(10_000, left));
                }
                LevelPlan plan = LevelPlan.bundled();
                while (alive.getAsBoolean()) {
                    String cfg = config.get();
                    if (cfg != null && ConfigStore.LEVELING_FOLDER.equals(ConfigStore.openDefault().folderOf(cfg))) {
                        meter.sample(feed, cfg);
                        shapeLogged |= round(auth, conn, feed, account, cfg, plan, !shapeLogged, status, meter, switchConfig,
                                requestShip, refresh, requestRefit, first);
                        first = false;
                    }
                    // gear waiting for the base station: the next look sooner, to fit it by a re-login if still waiting
                    long roundAt = System.currentTimeMillis();
                    String settled = config.get();
                    long next = roundAt + (PENDING_SINCE.containsKey(account)
                            ? PENDING_LOOK_MS + random.nextInt(30_000) : EVERY_MS + random.nextInt(120_000));
                    // Sunday's Zeta: the energy spent out of the gate — the round at once, not at the base for up to half
                    // an hour (live 2026-12-06); the look reads only the module's status and the snapshot, no site
                    while (alive.getAsBoolean() && System.currentTimeMillis() < next
                            && !(System.currentTimeMillis() - roundAt >= ZETA_GAP_MS && (zetaSpent(feed, config.get(), status.get())
                            || tripDue(feed, config.get(), account)))
                            && !(System.currentTimeMillis() - roundAt >= CHANGE_GAP_MS
                            && changedElsewhere(config.get(), settled, asked.get(), TrinityDaily.holds(account)))) {
                        Thread.sleep(Math.min(ZETA_LOOK_MS, Math.max(1, next - System.currentTimeMillis())));
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } catch (RuntimeException e) {
                LOG.error("advisor stopped: {}", e.toString(), e);
            }
        });
    }

    /**
     * Earning per hour by the kind of config played (quests or farm), from the session's rewards (earned only, spending
     * left out): each sample adds the earning since the last one to the kind the account played then.
     */
    static final class Meter {

        private long at;
        private double credits = Double.NaN;
        private double uridium;
        private String kind;
        private final double[] hours = new double[2];
        private final double[] earnedCredits = new double[2];
        private final double[] earnedUridium = new double[2];
        /** Less than this measured — no rate yet. */
        static final double MIN_HOURS = 0.5;

        void sample(WorldFeed feed, String cfg) {
            var r = feed.sessionRewards();
            long now = System.currentTimeMillis();
            String k = cfg.endsWith(" Quests") ? "q" : cfg.matches(".* x-\\d$") ? "f" : null;
            if (r != null && !Double.isNaN(credits) && kind != null && kind.equals(k) && r.credits() >= credits) {
                int i = "q".equals(kind) ? 0 : 1;
                hours[i] += (now - at) / 3_600_000.0;
                earnedCredits[i] += r.credits() - credits;
                earnedUridium[i] += Math.max(0, r.uridium() - uridium);
            }
            at = now;
            credits = r == null ? Double.NaN : r.credits();
            uridium = r == null ? 0 : r.uridium();
            kind = k;
        }

        orbit.bot.level.Strategy.Rates rates() {
            return new orbit.bot.level.Strategy.Rates(rate(earnedCredits, 0), rate(earnedCredits, 1), rate(earnedUridium, 0),
                    rate(earnedUridium, 1));
        }

        private double rate(double[] earned, int i) {
            return hours[i] < MIN_HOURS ? Double.NaN : earned[i] / hours[i];
        }

        String describe() {
            return String.format(java.util.Locale.ROOT, "quests %.1f h — %s cr/h, %s uri/h; farm %.1f h — %s cr/h, %s uri/h",
                    hours[0], fmt(rate(earnedCredits, 0)), fmt(rate(earnedUridium, 0)), hours[1], fmt(rate(earnedCredits, 1)),
                    fmt(rate(earnedUridium, 1)));
        }

        private static String fmt(double v) {
            return Double.isNaN(v) ? "?" : String.valueOf(Math.round(v));
        }
    }

    /**
     * Out of the game (between a logout and the next login): every other hangar's lasers, generators and extras taken off,
     * then the active ship fitted by the plan — so a ship never enters the game empty (live 2026-11-25: the Bastion logged
     * in bare and flew to fight; in the game the site refuses gear changes away from the base station). The moves done.
     */
    static int fitOffline(orbit.auth.Hangars site, String account) throws InterruptedException {
        LevelPlan plan = LevelPlan.bundled();
        try {
            var listJson = site.listJson();
            SiteHangars.ListInfo list = SiteHangars.list(listJson);
            int moved = 0;
            orbit.bot.level.PalladiumKit.Kit kit = orbit.bot.level.PalladiumKit.bundled();
            if (kit != null && PalladiumStage.holds(account)) {
                return stageOffline(site, listJson, list, kit, plan, enginesDue(account));
            }
            int kept = kit == null ? 0 : list.hangarOf(kit.ship());
            for (int other : list.hangars().keySet()) {
                // the Nostromo keeps its own kit (palladium stage): never stripped for the main ship; on the stage the
                // main ship keeps its gear too (the Nostromo flies with its own)
                if (other == list.activeHangar() || other == kept || PalladiumStage.holds(account)) {
                    continue;
                }
                Thread.sleep(GAP_MS);
                SiteHangars.HangarInfo h = SiteHangars.hangar(site.hangarJson(other), other);
                if (h.fittedIds().values().stream().anyMatch(m -> m.values().stream().anyMatch(l -> !l.isEmpty()))) {
                    LOG.info("offline: removing equipment from hangar {} («{}»)", other, list.hangars().get(other));
                    moveOut(site, other, h);
                    moved++;
                }
            }
            Thread.sleep(GAP_MS);
            var activeJson = site.hangarJson(list.activeHangar());
            SiteHangars.HangarInfo active = SiteHangars.hangar(activeJson, list.activeHangar());
            // the Nostromo's moves out of the game (in it the site changes no hangar away from the base station): first,
            // so what it gives back is in the inventory for the main ship's fitting right below
            if (kept != 0 && kept != list.activeHangar()) {
                moved += nostromoMoves(site, listJson, list, active, kept, kit, enginesDue(account),
                        "out of game: ");
                Thread.sleep(GAP_MS);
                activeJson = site.hangarJson(list.activeHangar());
                active = SiteHangars.hangar(activeJson, list.activeHangar());
            }
            var moves = new java.util.ArrayList<>(orbit.bot.level.FitPlanner.plan(active, list.activeHangar(),
                    SiteHangars.withExtender(list.slots(), active), plan));
            var activeDrones = SiteHangars.droneView(activeJson, list.activeHangar());
            moves.addAll(orbit.bot.level.FitPlanner.drones(active, activeDrones, list.activeHangar(), plan));
            moves.addAll(havoc(active, activeDrones, list.activeHangar(), list));
            LOG.info("offline: layout on «{}» (hangar {}): {} transfers", list.activeShip(), list.activeHangar(), moves.size());
            int done = fitMain(site, list, plan, moves, () -> true);
            if (!moves.isEmpty() && done == 0) {
                FUTILE_AT.put(account, System.currentTimeMillis());
            } else {
                FUTILE_AT.remove(account);
            }
            return moved + done;
        } catch (java.io.IOException | RuntimeException e) {
            LOG.warn("offline: layout failed ({})", e.getMessage());
            return 0;
        }
    }

    /**
     * Out of the game while the palladium stage holds the account (every switch between the collect and the sell ship):
     * no fitting by the plan — it stripped the Nostromo and dressed the Vengeance at each sale, ~66 moves and ~5 min each
     * way (live 2026-12-02: a sale took 11 min instead of one). The Vengeance stands empty (anything on it taken
     * off), the Nostromo keeps or gets back its own kit; the main ship, when it is the one flown next (Trinity, Zeta), is
     * fitted by the plan, the other ships' gear (not the Nostromo's) taken off for it first.
     */
    static int stageOffline(orbit.auth.Hangars site, com.fasterxml.jackson.databind.JsonNode listJson, SiteHangars.ListInfo list,
                            orbit.bot.level.PalladiumKit.Kit kit, LevelPlan plan, boolean engines)
            throws InterruptedException, java.io.IOException {
        int moved = 0;
        int nh = list.hangarOf(kit.ship());
        int vh = kit.park().stream().mapToInt(list::hangarOf).filter(x -> x != 0).findFirst().orElse(0);
        if (vh != 0) {
            Thread.sleep(GAP_MS);
            SiteHangars.HangarInfo park = SiteHangars.hangar(site.hangarJson(vh), vh);
            if (park.fittedIds().values().stream().anyMatch(m -> m.values().stream().anyMatch(l -> !l.isEmpty()))) {
                LOG.info("offline (palladium): removing everything from the sale ship {} (hangar {}) — it stands empty",
                        list.hangars().get(vh), vh);
                moveOut(site, vh, park);
                moved++;
            }
        }
        String best = plan.bestShip(list.ownedShips());
        int mh = best == null ? 0 : list.hangarOf(best);
        if (nh != 0 && mh != 0 && mh != nh && mh != vh) {
            Thread.sleep(GAP_MS);
            SiteHangars.HangarInfo main = SiteHangars.hangar(site.hangarJson(mh), mh);
            moved += nostromoMoves(site, listJson, list, main, nh, kit, engines, "offline (palladium): ");
        }
        if (mh != 0 && mh == list.activeHangar() && mh != nh && mh != vh) {
            // the main ship flown off the stage (the daily Trinity, Sunday's Zeta) is fitted by the plan before it logs in:
            // a ship won at the auction became the main one bare and would have entered the gate empty (an Aegis Elite,
            // live 2026-12-03 — in the game it is fitted only after the gate). The Nostromo keeps its kit; what the other ships
            // hold (the old main Goliath's lasers, engines, extras) comes off first for the main ship to take, as off the
            // stage (fitOffline)
            for (int other : list.hangars().keySet()) {
                if (other == mh || other == nh || other == vh) {
                    continue;
                }
                Thread.sleep(GAP_MS);
                SiteHangars.HangarInfo h = SiteHangars.hangar(site.hangarJson(other), other);
                if (h.fittedIds().values().stream().anyMatch(m -> m.values().stream().anyMatch(l -> !l.isEmpty()))) {
                    LOG.info("offline (palladium): removing equipment from hangar {} («{}») for the main ship", other,
                            list.hangars().get(other));
                    moveOut(site, other, h);
                    moved++;
                }
            }
            Thread.sleep(GAP_MS);
            var activeJson = site.hangarJson(mh);
            SiteHangars.HangarInfo active = SiteHangars.hangar(activeJson, mh);
            var moves = new java.util.ArrayList<>(orbit.bot.level.FitPlanner.plan(active, mh,
                    SiteHangars.withExtender(list.slots(), active), plan));
            var mainDrones = SiteHangars.droneView(activeJson, mh);
            moves.addAll(orbit.bot.level.FitPlanner.drones(active, mainDrones, mh, plan));
            moves.addAll(havoc(active, mainDrones, mh, list));
            LOG.info("offline (palladium): main ship «{}» (hangar {}) before entry — layout by plan: {} transfers",
                    list.activeShip(), mh, moves.size());
            moved += fitMain(site, list, plan, moves, () -> true);
            return moved;
        }
        LOG.info("offline (palladium): no layout in the plan — relayouts {}", moved);
        return moved;
    }

    /** Every laser, generator and extra of a hangar taken off to the inventory, config by config (before a ship change). */
    private static void moveOut(orbit.auth.Hangars site, int hangarId, SiteHangars.HangarInfo hangar) throws InterruptedException {
        for (var c : hangar.fittedIds().entrySet()) {
            for (String set : java.util.List.of("lasers", "generators", "extras")) {
                java.util.List<String> ids = c.getValue().getOrDefault(set, java.util.List.of());
                if (ids.isEmpty()) {
                    continue;
                }
                Thread.sleep(GAP_MS);
                try {
                    site.move(hangarId, ids, c.getKey(), false, "ship", set);
                    LOG.info("ship switch: removed from config {} «{}»: {} pcs. ({})", c.getKey(), set, ids.size(), ids);
                } catch (java.io.IOException | RuntimeException e) {
                    LOG.warn("ship switch: from config {} «{}» cannot be removed ({})", c.getKey(), set, e.getMessage());
                }
            }
        }
    }

    /** The main ship's hangar per account, as the last round saw it (the plan's best ship). */
    private static final java.util.Map<String, Integer> MAIN_HANGAR = new java.util.concurrent.ConcurrentHashMap<>();

    /** The account's main ship's hangar ({@code 0} not known yet: no round since the start). */
    static int mainHangar(String account) {
        Integer known = MAIN_HANGAR.get(account);
        if (known != null) {
            return known;
        }
        // no round yet since the start: the ships the site listed at the last login (account settings), the plan's best
        try {
            var ships = orbit.config.AccountSettings.load(orbit.config.AccountSettings.DEFAULT_FILE).account(account).hangars();
            if (ships == null) {
                return 0;
            }
            return bestHangar(ships, LevelPlan.bundled(), orbit.bot.level.PalladiumKit.bundled());
        } catch (java.io.IOException | RuntimeException e) {
            return 0;
        }
    }

    /** The plan's best ship among the account's, never a palladium stage ship ({@code 0} none). */
    static int bestHangar(java.util.List<orbit.config.AccountSettings.Ship> ships, LevelPlan plan,
                          orbit.bot.level.PalladiumKit.Kit kit) {
        java.util.Set<String> owned = new java.util.HashSet<>();
        ships.forEach(s -> owned.add(s.ship()));
        if (kit != null) {
            owned.remove(kit.ship());
            kit.park().forEach(owned::remove);
        }
        String best = plan.bestShip(owned);
        return best == null ? 0 : ships.stream().filter(s -> best.equals(s.ship()))
                .mapToInt(orbit.config.AccountSettings.Ship::id).findFirst().orElse(0);
    }

    /** Within this of an own HQ station the site lets the gear change in the game. */
    static final double STATION_RANGE = 1_500;

    /** The ship by its company's HQ station on this map (the base). */
    /** The Auto Particle Cannon CPU (docs/CANNONS.md §4): bought only with a Nidhogg fitted. */
    static final String AUTO_CANNON_CPU = "equipment_extra_cpu_rg-sl";

    static boolean atHomeStation(WorldFeed feed) {
        var w = feed.snapshot();
        if (w == null || w.hero() == null) {
            return false;
        }
        return w.assets().values().stream().anyMatch(a -> a.name() != null && a.name().contains("HQ")
                && a.factionId() == w.hero().factionId()
                && Math.hypot(a.x() - w.hero().x(), a.y() - w.hero().y()) <= STATION_RANGE);
    }

    /**
     * Havoc onto the main ship's drones (FitPlanner.designs) — none in the Nostromo's hangar (by design: the
     * designs belong to the main ship; the Nostromo's fitting planned them too).
     */
    static java.util.List<orbit.bot.level.FitPlanner.Move> havoc(SiteHangars.HangarInfo h, SiteHangars.DroneView v,
                                                                 int hangarId, SiteHangars.ListInfo list) {
        String ship = list.hangars().get(hangarId);
        if (ship == null || ship.equals(orbit.bot.level.PalladiumKit.bundled().ship())) {
            return java.util.List.of();
        }
        return orbit.bot.level.FitPlanner.designs(h, v, hangarId);
    }

    /**
     * The drones a design was put on in this run (drone ids): the Nostromo's fitting right after the main
     * ship's read the drones before and planned the same Havoc again, the site refusing four moves each round (live
     * 2026-12-06). A design stays on its drone, so once is enough.
     */
    private static final java.util.Set<String> DESIGNED = java.util.concurrent.ConcurrentHashMap.newKeySet();

    /** The fitting's moves done on the site, one by one with a person's pause; the number that went through. */
    private static int apply(orbit.auth.Hangars site, int hangarId, java.util.List<orbit.bot.level.FitPlanner.Move> moves)
            throws InterruptedException {
        return apply(site, hangarId, moves, () -> true);
    }

    /**
     * As above, stopped once {@code still} is false (in the game: the ship left the base station — live 2026-11-25: the last
     * four moves were refused after it flew off, the rest is fitted at the next re-login).
     */
    private static int apply(orbit.auth.Hangars site, int hangarId, java.util.List<orbit.bot.level.FitPlanner.Move> moves,
                             BooleanSupplier still) throws InterruptedException {
        int done = 0;
        for (var m : moves) {
            boolean design = m.droneId() != null && orbit.bot.level.FitPlanner.DESIGN_SLOTSET.equals(m.slotset());
            if (design && DESIGNED.contains(m.droneId())) {
                continue; // a design already put on this drone: a view read before it (the Nostromo's) still shows none
            }
            Thread.sleep(GAP_MS);
            if (!still.getAsBoolean()) {
                LOG.info("layout: ship left the base station — the rest {} transfers later", moves.size() - done);
                break;
            }
            try {
                if (design) {
                    site.moveDroneDesign(hangarId, m.itemId(), m.config(), m.droneId());
                    DESIGNED.add(m.droneId());
                } else if (m.droneId() != null) {
                    site.moveDrone(hangarId, java.util.List.of(m.itemId()), m.config(), m.toShip(), m.droneId());
                } else {
                    site.move(hangarId, java.util.List.of(m.itemId()), m.config(), m.toShip(), "ship", m.slotset());
                }
                LOG.info("layout: {}", m.describe());
                done++;
            } catch (java.io.IOException | RuntimeException e) {
                LOG.warn("layout: failed — {} ({})", m.describe(), e.getMessage());
            }
        }
        return done;
    }

    /**
     * The main ship's moves; with an extender changed among them the hangar is read again and what is left fitted at once:
     * the old extender taken off drops the places, and the site puts the extras over them in the inventory (live 2026-11-26:
     * SLE-03 off for the SLE-04 — AROL-X, RLLB-X, G3X-CRGO-X went to the inventory till the next round).
     */
    private static int fitMain(orbit.auth.Hangars site, SiteHangars.ListInfo list, LevelPlan plan,
                               java.util.List<orbit.bot.level.FitPlanner.Move> moves, BooleanSupplier still)
            throws InterruptedException {
        int done = apply(site, list.activeHangar(), moves, still);
        boolean extender = moves.stream().anyMatch(m -> m.droneId() == null && "extras".equals(m.slotset())
                && "sle".equals(orbit.bot.level.FitPlanner.kind(m.loot())));
        if (!extender || !still.getAsBoolean()) {
            return done;
        }
        try {
            Thread.sleep(GAP_MS);
            var json = site.hangarJson(list.activeHangar());
            SiteHangars.HangarInfo view = SiteHangars.hangar(json, list.activeHangar());
            var again = new java.util.ArrayList<>(orbit.bot.level.FitPlanner.plan(view, list.activeHangar(),
                    SiteHangars.withExtender(list.slots(), view), plan));
            var againDrones = SiteHangars.droneView(json, list.activeHangar());
            again.addAll(orbit.bot.level.FitPlanner.drones(view, againDrones, list.activeHangar(), plan));
            again.addAll(havoc(view, againDrones, list.activeHangar(), list));
            if (!again.isEmpty()) {
                LOG.info("layout: extension changed — more {} transfers (what the site dropped into the inventory)", again.size());
                done += apply(site, list.activeHangar(), again, still);
            }
        } catch (java.io.IOException | RuntimeException e) {
            LOG.warn("layout: hangar not read after the extension change ({})", e.getMessage());
        }
        return done;
    }

    /** Gear moves waiting for the base station since when, per account. */
    private static final java.util.Map<String, Long> PENDING_SINCE = new java.util.concurrent.ConcurrentHashMap<>();
    static final long REFIT_AFTER_MS = 10 * 60_000L;
    /**
     * An out-of-game fitting that placed nothing, per account: no new re-login for it before {@link #FUTILE_PAUSE_MS} (live
     * 2026-11-29: two accounts re-logged every 4 min for 15 hours, the site refusing every move each time).
     */
    private static final java.util.Map<String, Long> FUTILE_AT = new java.util.concurrent.ConcurrentHashMap<>();
    static final long FUTILE_PAUSE_MS = 3 * 3600_000L;
    static final long PENDING_LOOK_MS = 10 * 60_000L;

    /** The last state the advisor read, per account: the auction's bids use it (with the game's money of the moment). */
    private static final java.util.Map<String, AccountState> LAST_STATE = new java.util.concurrent.ConcurrentHashMap<>();

    /** In a gate (Galaxy Gates, LoW, EBG, Trinity's arena) or on the daily Trinity run: no re-login now. */
    static boolean busy(String account, WorldFeed feed) {
        if (TrinityDaily.holds(account)) {
            return true;
        }
        var w = feed.snapshot();
        return w != null && w.hero() != null && orbit.config.GateCatalog.byMap(w.hero().mapId()) != null;
    }

    static AccountState lastState(String account) {
        return LAST_STATE.get(account);
    }

    /** No second switch sooner than this after the last one: a choice gets time to work and be measured. */
    static final long SWITCH_GAP_MS = 30 * 60_000L;
    /** The last switch per account. */
    private static final java.util.Map<String, Long> SWITCHED_AT = new java.util.concurrent.ConcurrentHashMap<>();

    /**
     * The strategist's choice applied (an approved behaviour): the header's live switch, only from a config of
     * the leveling folder to another one there that exists, not sooner than {@link #SWITCH_GAP_MS} after the last switch.
     */
    private static void switchTo(String account, orbit.bot.level.Strategy.Decision d, String cfg,
                                 java.util.function.Consumer<String> switchConfig) {
        String to = d.config();
        if (to == null || to.equals(cfg)) {
            return;
        }
        if (TrinityDaily.holds(account)) {
            return; // the daily Trinity run has the account; it switches back itself
        }
        ConfigStore store = ConfigStore.openDefault();
        if (!ConfigStore.LEVELING_FOLDER.equals(store.folderOf(cfg)) || !store.exists(to)
                || !ConfigStore.LEVELING_FOLDER.equals(store.folderOf(to))) {
            LOG.warn("strategist: «{}» → «{}» not switching (not both configs from folder {})", cfg, to, ConfigStore.LEVELING_FOLDER);
            return;
        }
        long now = System.currentTimeMillis();
        long last = SWITCHED_AT.getOrDefault(account, 0L);
        if (now - last < SWITCH_GAP_MS) {
            LOG.info("strategist: «{}» → «{}» — later, since the last shift {} min", cfg, to, (now - last) / 60_000);
            return;
        }
        SWITCHED_AT.put(account, now);
        LOG.info("strategist: switching «{}» → «{}» ({})", cfg, to, d.reason());
        switchConfig.accept(to);
    }

    static final String ECO = "ammunition_rocketlauncher_eco-10";
    /**
     * ECO-10 bought when fewer than this are left, this many at a time (1 500 credits each; 10 / 20 since 2026-12-03 by the
     * chosen setting — 100 at 150 000 were too dear for a starter).
     */
    static final long ECO_BELOW = 10;
    static final int ECO_AMOUNT = 20;

    /**
     * Rockets for a launcher on the ship (the chosen setting): with a launcher fitted and fewer than {@link #ECO_BELOW}
     * ECO-10 left, {@link #ECO_AMOUNT} are bought in the shop from the credits above the plan's reserve (ammunition, like the
     * lasers' — not held back for the equipment). The launcher CPU fires them; the config selects ECO-10.
     */
    /** The game session the CPUs were last switched on in, per account (each login is a new one). */
    private static final java.util.Map<String, Object> CPUS_ON = new java.util.concurrent.ConcurrentHashMap<>();

    /**
     * The rocket CPUs (AROL-X auto rockets, RLLB-X the launcher's auto load) are switched on as the client's «CPUs» item
     * section does it: the item of category {@code cpus} activated ({@code MenuActionRequest}) when it is not selected — the
     * chosen behaviour (bought but never on; the item text: «activated on the map in the CPUs section»). The CPUs the
     * game lists are told once per game session.
     */
    static final String X = "drone_formation_f-3d-x";
    static final String MOTH = "drone_formation_f-09-mo";

    /** The ship's formation and the leveling formations owned, told every round (to see the formation X take). */
    private static void formations(GameConnection conn, WorldFeed feed, String account) {
        var w = feed.snapshot();
        if (w == null || w.hero() == null) {
            return;
        }
        java.util.List<String> owned = new java.util.ArrayList<>();
        for (String f : java.util.List.of(X, MOTH)) {
            var item = w.items().get(f);
            if (item != null && item.available()) {
                owned.add(f + (item.selected() ? " (selected)" : ""));
            }
        }
        LOG.info("formations: on ship #{}; have: {}", w.hero().formation(), owned.isEmpty() ? "no" : owned);
    }

    private static String state(orbit.world.WorldSnapshot w, String id) {
        var i = w.items().get(id);
        return i == null ? "not in the game" : (i.selected() ? "on" : "off") + (i.available() ? "" : " (unavailable)");
    }

    private static void cpus(GameConnection conn, WorldFeed feed, String account) {
        var w = feed.snapshot();
        Object session = conn.session();
        if (w == null || w.hero() == null || session == null) {
            return;
        }
        var cpus = w.items().values().stream().filter(i -> "cpus".equals(i.category())).toList();
        if (session != CPUS_ON.get(account)) {
            CPUS_ON.put(account, session);
            LOG.info("CPUs in game: {}", cpus.stream()
                    .map(i -> i.id() + (i.selected() ? " (on)" : " (off)") + (i.available() ? "" : " (unavailable)")).toList());
        }
        // every round: the rocket CPUs, the launcher's load and its rockets — to see where the launcher stops
        var launcher = w.items().values().stream().filter(i -> i.id().startsWith("equipment_weapon_rocketlauncher_"))
                .findFirst().orElse(null);
        var eco = w.items().get(ECO);
        LOG.info("launcher: AROL-X {}, RLLB-X {}; {}; ECO-10 {}", state(w, "equipment_extra_cpu_arol-x"),
                state(w, "equipment_extra_cpu_rllb-x"),
                launcher == null ? "no launcher in game" : launcher.id() + " charge " + (long) launcher.counter() + "/"
                        + (long) launcher.maxCounter() + (launcher.available() ? "" : " (unavailable)"),
                eco == null ? "no" : (long) eco.counter() + " pcs." + (eco.selected() ? ", selected" : ", not selected"));
        for (var i : cpus) {
            if ((i.id().contains("arol") || i.id().contains("rllb")) && !i.selected() && i.available()) {
                orbit.protocol.gen.MenuActionRequest m = new orbit.protocol.gen.MenuActionRequest();
                m.actionType = (short) orbit.protocol.gen.MenuActionRequest.ACTIONTYPE_ACTIVATE;
                m.sourceType = (short) (w.slotItems().contains(i.id()) ? orbit.protocol.gen.MenuActionRequest.SOURCETYPE_SLOT_BAR
                        : orbit.protocol.gen.MenuActionRequest.SOURCETYPE_ITEM_BAR);
                m.menuItemId = i.id();
                conn.send(m);
                LOG.info("CPUs: enabling {}", i.id());
            }
        }
    }


    /** The last ECO-10 purchase of each account (wall ms), for the config's {@code modules.buyLimit} pause. */
    private static final java.util.Map<String, Long> ECO_BOUGHT = new java.util.concurrent.ConcurrentHashMap<>();

    /**
     * The config's {@code modules.buyLimit} for ECO-10 (as {@code BuyWatch} keeps it): {@code null} may buy, else why not
     * (live 2026-11-27: the leveling bought 100 ECO-10 for 150 000 credits every half hour on each account besides the
     * buy list's own purchases).
     */
    private static String ecoLimit(String account, String cfg, long credits) {
        try {
            var n = ConfigStore.openDefault().load(cfg).modules().get("buyLimit");
            if (n == null || !n.path(ECO).isObject()) {
                return null;
            }
            long keep = n.path(ECO).path("keepCredits").asLong(0);
            if (keep > 0 && credits < keep) {
                return "credits " + credits + ", buying from " + keep;
            }
            long every = n.path(ECO).path("everyMin").asLong(0) * 60_000L;
            Long last = ECO_BOUGHT.get(account);
            if (every > 0 && last != null && System.currentTimeMillis() - last < every) {
                return "bought " + (System.currentTimeMillis() - last) / 60_000 + " min ago, not more often than once in " + every / 60_000
                        + " min";
            }
            return null;
        } catch (java.io.IOException | RuntimeException e) {
            return null;
        }
    }

    private static void launcherRockets(AuthClient auth, String origin, AccountState state, LevelPlan plan, WorldFeed feed,
                                        String account, String cfg) throws InterruptedException {
        boolean launcher = state.fitted().values().stream().anyMatch(c -> c.getOrDefault("heavy_guns", java.util.List.of())
                .stream().anyMatch(i -> i.contains("rocketlauncher")));
        var w = feed.snapshot();
        if (!launcher || w == null || w.hero() == null) {
            return;
        }
        var item = w.items().get(ECO);
        long have = item == null ? 0 : (long) item.counter();
        if (have >= ECO_BELOW) {
            return;
        }
        String limit = ecoLimit(account, cfg, (long) w.hero().credits());
        if (limit != null) {
            LOG.info("rockets: ECO-10 {} pcs. — {}", have, limit);
            return;
        }
        try {
            Thread.sleep(GAP_MS);
            var offers = new orbit.auth.Shop(auth.http(), origin).byLoot("Ammo");
            var offer = offers.get(ECO);
            if (offer == null) {
                LOG.warn("rockets: no ECO-10 in the shop");
                return;
            }
            long cost = (long) offer.price() * ECO_AMOUNT;
            long free = (long) w.hero().credits() - plan.reserveCredits();
            if (free < cost) {
                LOG.info("rockets: ECO-10 {} pcs., for {} need {} credits, free {}", have, ECO_AMOUNT, cost, Math.max(0, free));
                return;
            }
            Thread.sleep(GAP_MS);
            String answer = new orbit.auth.Shop(auth.http(), origin).purchase(offer, ECO_AMOUNT, "Ammo");
            ECO_BOUGHT.put(account, System.currentTimeMillis());
            LOG.info("rockets: ECO-10 was {}, {} {} for {} credits — site: {}", have,
                    orbit.auth.Shop.refused(answer) ? "not bought" : "bought", ECO_AMOUNT, cost, answer);
        } catch (java.io.IOException | RuntimeException e) {
            LOG.warn("rockets: failed ({})", e.getMessage());
        }
    }

    /** Robots per collector the site allows. */
    static final int ROBOTS_MAX = 12;
    static final long ROBOT_PRICE = 250;

    /**
     * The Skylab by the plan (docs/SKYLAB-LEVELING.md, the chosen settings): the next upgrade of the stages A–D from
     * the credits left after the reserve and the current equipment purchase, urgent only for promerium and seprom with more
     * than 800 000 uridium left; then robots for the collectors (250 credits, up to 12 each). Everything to the leveling log.
     */
    private static void skylab(AuthClient auth, String origin, AccountState state, LevelPlan plan, Advisor.Advice advice,
                               WorldFeed feed) throws InterruptedException {
        try {
            Thread.sleep(GAP_MS);
            var info = new orbit.auth.Skylab(auth.http(), origin).read();
            Thread.sleep(GAP_MS);
            var site = new orbit.auth.SkylabUpgrades(auth.http(), origin);
            var page = site.read();
            java.util.Map<String, Long> storage = new java.util.HashMap<>();
            info.ores().forEach(o -> storage.put(o.name(), o.amount()));
            java.util.Map<String, orbit.bot.level.SkylabPlanner.Price> prices = new java.util.HashMap<>();
            page.prices().forEach((m, p) -> prices.put(m, new orbit.bot.level.SkylabPlanner.Price(p.credits(), p.prometium(),
                    p.endurium(), p.terbium(), p.minutes(), p.instantUridium())));
            var sky = new orbit.bot.level.SkylabPlanner.State(page.levels(), prices, page.running(), storage);
            long equipment = advice.goal() != null && advice.goal().buy() != null && !advice.goal().buy().uridium()
                    && advice.missing() > 0 ? advice.goal().buy().price() : 0;
            // the game's credits now: a purchase earlier in this round is already off
            var now = feed.snapshot();
            long credits = now != null && now.hero() != null ? (long) now.hero().credits() : state.credits();
            long uridium = now != null && now.hero() != null ? (long) now.hero().uridium() : state.uridium();
            long free = credits - plan.reserveCredits() - equipment;
            java.util.List<orbit.bot.level.SkylabPlanner.Stage> stages;
            try (var in = LevelPlan.class.getResourceAsStream(LevelPlan.RESOURCE)) {
                stages = orbit.bot.level.SkylabPlanner.stages(orbit.config.Json.MAPPER.readTree(in));
            }
            var d = orbit.bot.level.SkylabPlanner.next(sky, stages, free, uridium);
            LOG.info("Skylab: levels {}; running {}; storage {}; free credits {} (after reserve {} and equipment {}) — {}",
                    page.levels(), page.running(), storage, free, plan.reserveCredits(), equipment, d.reason());
            if (d.module() != null) {
                Thread.sleep(GAP_MS);
                var after = site.upgrade(d.module(), d.instant(), page.token());
                boolean started = after.running().contains(d.module())
                        || after.levels().getOrDefault(d.module(), 0) > page.levels().getOrDefault(d.module(), 0);
                LOG.info("Skylab: upgrade «{}» {} — {}", d.module(), d.instant() ? "urgent" : "usually",
                        started ? "started" : "not visible on the page (running: " + after.running() + ", levels " + after.levels() + ")");
                if (started) {
                    free -= prices.get(d.module()).credits();
                }
            }
            // robots for the collectors: 250 credits each, from what is left after the reserve and the equipment
            for (String c : orbit.auth.SkylabUpgrades.COLLECTORS) {
                int have = page.robots().getOrDefault(c, 0);
                while (have < ROBOTS_MAX && free >= ROBOT_PRICE) {
                    Thread.sleep(GAP_MS / 2);
                    String answer = site.buyRobot(c);
                    boolean ok = answer.contains("\"OK\"");
                    LOG.info("Skylab: robot on «{}» in {} credits — {}", c, ROBOT_PRICE, ok ? "bought" : "not bought: " + answer);
                    if (!ok) {
                        break;
                    }
                    have++;
                    free -= ROBOT_PRICE;
                }
            }
        } catch (java.io.IOException | RuntimeException e) {
            LOG.warn("Skylab: failed ({})", e.getMessage());
        }
    }

    private static final java.util.regex.Pattern FACTION_CONFIG = java.util.regex.Pattern.compile("^Leveling (MMO|EIC|VRU) (.+)$");
    private static final String[] FACTION_TAG = {null, "MMO", "EIC", "VRU"};

    /**
     * The same leveling config for the account's own faction when {@code cfg} is another faction's («Leveling MMO x-2»
     * on an EIC account → «Leveling EIC x-2»); {@code null} when it is its own, of every faction, or the faction unknown.
     */
    static String ownFactionConfig(String cfg, int faction) {
        if (cfg == null || faction < 1 || faction > 3) {
            return null;
        }
        java.util.regex.Matcher m = FACTION_CONFIG.matcher(cfg);
        if (!m.matches() || m.group(1).equals(FACTION_TAG[faction])) {
            return null;
        }
        return "Leveling " + FACTION_TAG[faction] + " " + m.group(2);
    }

    /**
     * The account's faction once the game tells it: kept for choosing «Starter» before a login ({@link AccountFactions}),
     * and a starter config of another faction switched to its own faction's (the protection added with «Starter»;
     * before, only a line in the log). {@code true} once the faction is known.
     */
    static boolean factionCheck(WorldFeed feed, String account, String cfg, java.util.function.Consumer<String> switchConfig) {
        var snap = feed.snapshot();
        int faction = snap != null && snap.hero() != null ? snap.hero().factionId() : 0;
        if (faction == 0) {
            return false;
        }
        AccountFactions.remember(account, faction);
        String own = ownFactionConfig(cfg, faction);
        if (own != null && ConfigStore.openDefault().exists(own)
                && ConfigStore.LEVELING_FOLDER.equals(ConfigStore.openDefault().folderOf(own))) {
            LOG.info("faction {}: «{}» is another faction's — switching to «{}»", faction, cfg, own);
            switchConfig.accept(own);
        }
        return true;
    }

    /** The leveling folder's start config for a faction (1 MMO, 2 EIC, 3 VRU): its quests; {@code null} unknown. */
    static String startConfig(int faction) {
        return switch (faction) {
            case 1 -> "Leveling MMO Quests";
            case 2 -> "Leveling EIC Quests";
            case 3 -> "Leveling VRU Quests";
            default -> null;
        };
    }

    /**
     * A purchase of the plan (an approved behaviour): the shop tab read, the item found by loot id, its price
     * set against the plan's (a different one — no purchase: the plan is out of date), then bought — at most the shop's
     * limit at once — and the shop's answer logged. The item lands in the inventory; the fitting puts it on.
     */
    /**
     * @param freeCredits credits above the plan's reserve: a drone dearer than the plan is still bought within them — each
     *                    next drone costs more (live 2026-11-26: the second Flax 200 000 against 100 000 in the plan)
     */
    static final String PET = "pet_pet10";

    static final String PROMETHEUS = "equipment_weapon_laser_pr-l";

    /** Prometheus lasers of the active ship, on the ship and in its drones, the more of its two configs. */
    static int prometheus(AccountState state) {
        int most = 0;
        for (int c : new int[] {1, 2}) {
            int n = state.fittedOf(c, "lasers", java.util.Set.of(PROMETHEUS))
                    + state.fittedOf(c, orbit.bot.level.SiteHangars.DRONES, java.util.Set.of(PROMETHEUS));
            most = Math.max(most, n);
        }
        return most;
    }

    /** A P.E.T. is bought only when the game said the account has none (a second one is 50 000 uridium lost). */
    private static boolean petUnknown(Advisor.Purchase p, orbit.world.WorldSnapshot snap) {
        return PET.equals(p.item()) && (snap == null || snap.pet() == null || snap.pet().owned());
    }

    /** The Nostromo kit's bids per account, for the auction's planner (renewed every round). */
    /**
     * The Nostromo's engines are due (their goal done), as last seen in the game: out of the game the account's state is
     * not read, and without it the engine moves waited forever — the game's pass sent a re-login for them, the pass out of
     * the game left them out (live: 13 engine moves, a re-login every two hours, the palladium stage never began).
     */
    private static final java.util.Map<String, Boolean> ENGINES = new java.util.concurrent.ConcurrentHashMap<>();

    /** The engines' flag kept in {@code local/leveling-engines-<account>.txt}: a restart begins out of the game too. */
    static java.nio.file.Path enginesFile(String account) {
        return java.nio.file.Path.of("local", "leveling-engines-" + account.replaceAll("[^\\w.@-]", "_") + ".txt");
    }

    static boolean enginesDue(String account) {
        return ENGINES.computeIfAbsent(account, a -> {
            try {
                var f = enginesFile(a);
                return java.nio.file.Files.exists(f) && "true".equals(java.nio.file.Files.readString(f).strip());
            } catch (java.io.IOException | RuntimeException e) {
                return false;
            }
        });
    }

    static void rememberEngines(String account, boolean engines) {
        if (Boolean.valueOf(engines).equals(ENGINES.put(account, engines))) {
            return; // written once per change, not every round
        }
        try {
            var f = enginesFile(account);
            java.nio.file.Files.createDirectories(f.getParent());
            java.nio.file.Files.writeString(f, Boolean.toString(engines));
        } catch (java.io.IOException e) {
            LOG.debug("engines flag not saved: {}", e.toString());
        }
    }
    private static final java.util.Map<String, java.util.List<LevelPlan.Goal>> KIT_GOALS =
            new java.util.concurrent.ConcurrentHashMap<>();

    static java.util.List<LevelPlan.Goal> kitGoals(String account) {
        return KIT_GOALS.getOrDefault(account, java.util.List.of());
    }

    /**
     * The palladium stage's Nostromo (docs/LEVELING.md «Plan v2», PD1–PD3): its own kit — the second extra of each kind
     * won on the auction, fitted into its hangar with shields in its drones' places, the engines bought and fitted after
     * the P.E.T. It stays out of the main ship's way: never the active ship here, never stripped for it.
     */
    /** @return the Nostromo gave the main ship's extras back now (the main ship's fitting reads its hangar again) */
    private static boolean nostromo(AuthClient auth, String origin, orbit.auth.Hangars site,
                                 com.fasterxml.jackson.databind.JsonNode listJson, SiteHangars.ListInfo list,
                                 SiteHangars.HangarInfo anyView, String account, AccountState state, LevelPlan plan,
                                 WorldFeed feed, java.util.function.Consumer<String> switchConfig, Runnable requestRefit)
            throws InterruptedException {
        orbit.bot.level.PalladiumKit.Kit kit = orbit.bot.level.PalladiumKit.bundled();
        if (kit == null) {
            return false;
        }
        PalladiumStage.resume(account, feed, h -> { }, switchConfig);
        if (PalladiumStage.phase(account) == PalladiumStage.Phase.RUN) {
            PalladiumStage.count(account, feed);
        }
        int nh = list.hangarOf(kit.ship());
        java.util.List<String> missing = orbit.bot.level.PalladiumKit.missingExtras(kit, anyView, nh != 0);
        KIT_GOALS.put(account, orbit.bot.level.PalladiumKit.auctionGoals(missing));
        if (nh == 0 || nh == list.activeHangar()) {
            return false; // not bought yet (PD1), or flown now (the stage itself)
        }
        try {
            Thread.sleep(GAP_MS);
            var json = site.hangarJson(nh);
            SiteHangars.HangarInfo view = SiteHangars.hangar(json, nh);
            SiteHangars.DroneView drones = SiteHangars.droneView(json, nh);
            var slots = SiteHangars.withExtender(SiteHangars.slotsOf(listJson, kit.ship()), view);
            LevelPlan.Goal after = plan.goals().stream().filter(g -> kit.enginesAfter().equals(g.id())).findFirst().orElse(null);
            boolean engines = after != null && orbit.bot.level.Advisor.done(state, after);
            rememberEngines(account, engines);
            var moves = orbit.bot.level.PalladiumKit.moves(kit, view, drones, nh, slots, engines, mainKinds(anyView));
            // in the game the site changes a hangar only by the base station (the site's «a station with a hangar…» text,
            // live 2026-11-26): there at once, else — waited as the main ship's moves — a re-login and the moves out of the game
            // the collector: on the P.E.T. already, or fitted now by the base station; elsewhere the site refuses it in the
            // game — it waits as the other moves do (a re-login, fitted out of the game)
            boolean gearOn = collectorGear(site, json, nh, kit, false)
                    || atHomeStation(feed) && collectorGear(site, json, nh, kit, true);
            boolean gearWaits = !gearOn && hasCollector(json, nh, kit);
            int done = 0;
            boolean gaveBack = false;
            if (!moves.isEmpty() && atHomeStation(feed)) {
                done = apply(site, nh, moves, () -> atHomeStation(feed));
                gaveBack = done > 0 && moves.stream().anyMatch(m -> !m.toShip() && m.droneId() == null);
                PENDING_SINCE.remove(account + ":n");
                // the ship left the base station half-way (a farming ship only passes it): the rest out of the game at
                // once — a cleared wait here started over on every pass and the layout never came (live: 13 moves, 0 done)
                if (done < moves.size() && !atHomeStation(feed)) {
                    LOG.info("Nostromo: {} of {} transfers left with the station — relogging, layout outside the game",
                            moves.size() - done, moves.size());
                    requestRefit.run();
                }
            } else if (!moves.isEmpty() || gearWaits) {
                long since = PENDING_SINCE.computeIfAbsent(account + ":n", k -> System.currentTimeMillis());
                // the main ship's own extras held by the Nostromo: back at once, not after the wait
                boolean giveBack = moves.stream().anyMatch(m -> !m.toShip() && m.droneId() == null);
                // the collector too: it holds the palladium stage back, and a farming ship is never by the base station
                if (giveBack || gearWaits || System.currentTimeMillis() - since >= REFIT_AFTER_MS) {
                    PENDING_SINCE.remove(account + ":n");
                    LOG.info("Nostromo: {} transfers{} waiting for the station — relogging, layout outside the game", moves.size(),
                            gearWaits ? " and the collecting mechanism" : "");
                    requestRefit.run();
                }
            } else {
                PENDING_SINCE.remove(account + ":n");
            }
            int lacking = engines ? orbit.bot.level.PalladiumKit.enginesMissing(kit, view, nh, slots) : 0;
            LOG.info("Nostromo: hangar {}, slots {}; still needed from the auction {}; reshuffles {} (done {}); not enough engines {}{}",
                    nh, slots, missing.isEmpty() ? "nothing" : missing, moves.size(), done, lacking,
                    engines ? "" : " (engines — after P.E.T.)");
            // PD4–PD6: everything ready — the stage begins (the travel to 5-2 and the two switches there)
            int vh = kit.park().stream().mapToInt(list::hangarOf).filter(x -> x != 0).findFirst().orElse(0);
            String parkShip = vh == 0 ? "" : list.hangars().get(vh);
            // both ships favourites on the site: the game's ship warp offers only those
            favourite(site, listJson, list, nh, kit.ship());
            if (vh != 0) {
                favourite(site, listJson, list, vh, parkShip);
            }
            java.util.List<String> notYet = new java.util.ArrayList<>();
            if (!missing.isEmpty()) {
                notYet.add("set from the auction");
            }
            if (!moves.isEmpty()) {
                notYet.add("Nostromo layout");
            }
            if (!engines || lacking > 0) {
                notYet.add("Nostromo engines");
            }
            if (!gearOn) {
                notYet.add("collecting gear in the P.E.T. Nostromo");
            }
            if (vh == 0) {
                notYet.add("Vengeance");
            }
            if (state.uridium() < kit.uridiumReserve()) {
                notYet.add("uridium for fuel " + state.uridium() + " of " + kit.uridiumReserve());
            }
            if (PalladiumStage.phase(account) == PalladiumStage.Phase.NONE) {
                if (notYet.isEmpty() && TrinityDaily.holds(account)) {
                    LOG.info("palladium: all ready, will start after the Trinity run");
                } else if (notYet.isEmpty()) {
                    PalladiumStage.start(account, nh, vh, parkShip, feed, h -> { }, switchConfig);
                } else {
                    LOG.info("palladium: stage not ready yet — missing: {}", String.join("; ", notYet));
                }
            }
            if (lacking > 0 && kit.enginePrice() > 0) {
                long free = Math.max(0, state.uridium() - plan.reserveUridium());
                int can = (int) Math.min(lacking, free / kit.enginePrice());
                if (can > 0) {
                    buy(auth, origin, new orbit.bot.level.Advisor.Purchase(kit.engines().getFirst(), can, kit.enginePrice(), true),
                            state.credits() - plan.reserveCredits());
                }
            }
            return gaveBack;
        } catch (java.io.IOException | RuntimeException e) {
            LOG.warn("Nostromo: hangar not read ({})", e.getMessage());
            return false;
        }
    }

    /**
     * The resource collector on the Nostromo's P.E.T. (PD5): a gear of the kit's level (the 3rd), spare or already there,
     * fitted into the P.E.T.'s gears of its hangar in both configs ({@code move} with target {@code pet}, slotset
     * {@code gears}, as the inventory page does). The P.E.T.'s mode and fuel are the palladium config's.
     */
    /** The kinds of extras the main ship holds now ({@link orbit.bot.level.FitPlanner#kind}): the Nostromo minds them. */
    static java.util.Set<String> mainKinds(SiteHangars.HangarInfo main) {
        java.util.Set<String> kinds = new java.util.HashSet<>();
        main.fittedIds().values().forEach(sets -> sets.getOrDefault("extras", java.util.List.of()).forEach(id ->
                main.items().stream().filter(o -> o.id().equals(id)).findFirst()
                        .ifPresent(o -> kinds.add(orbit.bot.level.FitPlanner.kind(o.loot())))));
        return kinds;
    }

    /**
     * The Nostromo's moves done now (out of the game): what goes back to the main ship first, then its own kit; the
     * engines only when {@code engines} (in the round, after the P.E.T.). The moves that went through.
     */
    static int nostromoMoves(orbit.auth.Hangars site, com.fasterxml.jackson.databind.JsonNode listJson,
                             SiteHangars.ListInfo list, SiteHangars.HangarInfo main, int nh,
                             orbit.bot.level.PalladiumKit.Kit kit, boolean engines, String prefix) throws InterruptedException {
        try {
            Thread.sleep(GAP_MS);
            var json = site.hangarJson(nh);
            SiteHangars.HangarInfo view = SiteHangars.hangar(json, nh);
            var slots = SiteHangars.withExtender(SiteHangars.slotsOf(listJson, kit.ship()), view);
            var moves = orbit.bot.level.PalladiumKit.moves(kit, view, SiteHangars.droneView(json, nh), nh, slots, engines,
                    mainKinds(main));
            LOG.info("{}Nostromo (hangar {}): {} transfers", prefix, nh, moves.size());
            int done = moves.isEmpty() ? 0 : apply(site, nh, moves);
            // the resource collector on its P.E.T. too: in the game the site fits nothing away from the base station
            // (live 2026-12-01 farming on 2-6: the site's «a station with a hangar on…» text)
            if (hasCollector(json, nh, kit) && !collectorGear(site, json, nh, kit, false)) {
                Thread.sleep(GAP_MS);
                collectorGear(site, site.hangarJson(nh), nh, kit, true);
                done++;
            }
            return done;
        } catch (java.io.IOException | RuntimeException e) {
            LOG.warn("{}Nostromo: layout failed ({})", prefix, e.getMessage());
            return 0;
        }
    }

    /** Marks the ship a favourite on the site if it is not one yet (for the game's ship warp). */
    private static void favourite(orbit.auth.Hangars site, com.fasterxml.jackson.databind.JsonNode listJson,
                                  SiteHangars.ListInfo list, int hangarId, String ship) throws InterruptedException {
        if (SiteHangars.favourite(listJson, ship)) {
            return;
        }
        Thread.sleep(GAP_MS);
        try {
            site.setFavourite(list.activeHangar(), hangarId, true);
            LOG.info("favorites: {} (hangar {}) marked as favorite — for CPU", ship, hangarId);
        } catch (java.io.IOException | RuntimeException e) {
            LOG.warn("favorites: {} not checked in ({})", ship, e.getMessage());
        }
    }

    /** A collector of the stage's level the Nostromo's P.E.T. may take: spare, or in its hangar already. */
    private static boolean hasCollector(com.fasterxml.jackson.databind.JsonNode json, int nh, orbit.bot.level.PalladiumKit.Kit kit) {
        return kit.collector() != null && !kit.collector().isEmpty() && SiteHangars.gears(json, kit.collector()).stream()
                .anyMatch(g -> g.level() >= kit.collectorLevel() && (g.hangar() == 0 || g.hangar() == nh));
    }

    /** @return the collector is on the Nostromo's P.E.T. in both configs (after the moves of this call) */
    private static boolean collectorGear(orbit.auth.Hangars site, com.fasterxml.jackson.databind.JsonNode json, int nh,
                                         orbit.bot.level.PalladiumKit.Kit kit, boolean move) throws InterruptedException {
        if (kit.collector() == null || kit.collector().isEmpty()) {
            return true;
        }
        var all = SiteHangars.gears(json, kit.collector());
        if (!all.isEmpty() && move) {
            LOG.info("collector: {}", all.stream().map(g -> g.id() + " level " + g.level()
                    + (g.hangar() == 0 ? " (in reserve)" : " (hangar " + g.hangar() + ")")).toList());
        }
        // the best level there is (the 2nd at first, the 3rd once bought after the Moth — the chosen setting)
        var gear = all.stream().filter(g -> g.level() >= kit.collectorLevel() && (g.hangar() == 0 || g.hangar() == nh))
                .max(java.util.Comparator.comparingInt(SiteHangars.Gear::level)).orElse(null);
        if (gear == null) {
            return false;
        }
        var onPet = orbit.auth.Hangars.petItems(json, nh, "gears");
        boolean both = true;
        for (int config : new int[] {1, 2}) {
            java.util.List<String> there = onPet.getOrDefault(config, java.util.List.of());
            if (there.contains(gear.id())) {
                continue;
            }
            both = false;
            if (!move) {
                continue; // only asked whether it is there
            }
            // a lower collector on the P.E.T. makes room first: the 3rd in place of the 2nd
            for (SiteHangars.Gear low : all) {
                if (low.level() < gear.level() && there.contains(low.id())) {
                    Thread.sleep(GAP_MS);
                    try {
                        site.move(nh, java.util.List.of(low.id()), config, false, "pet", "gears");
                        LOG.info("collector: removed {} level {} from P.E.T. Nostromo, config {} — setting level {}", low.id(),
                                low.level(), config, gear.level());
                    } catch (java.io.IOException | RuntimeException e) {
                        LOG.warn("collector: {} from P.E.T. Nostromo, config {} not removed ({})", low.id(), config, e.getMessage());
                    }
                }
            }
            Thread.sleep(GAP_MS);
            try {
                site.move(nh, java.util.List.of(gear.id()), config, true, "pet", "gears");
                LOG.info("collector: equipped {} into P.E.T. Nostromo, config {}", gear.id(), config);
            } catch (java.io.IOException | RuntimeException e) {
                LOG.warn("collector: in P.E.T. Nostromo, config {} — failed ({})", config, e.getMessage());
            }
        }
        return both;
    }

    /** Drone places of an account (the game's limit). */
    static final int DRONE_PLACES = 8;

    /**
     * Iris in place of Flax (docs/LEVELING.md «Plan v2», the chosen setting): with all {@link #DRONE_PLACES} taken
     * and a Flax among them, the weakest Flax (lowest level) is sold, so the Iris won on the auction has a place — one at a
     * time: seven drones then, the next one only once an Iris came.
     */
    static void sellFlaxForIris(orbit.auth.Hangars site, int hangarId, SiteHangars.DroneView drones) throws InterruptedException {
        long flax = drones.drones().stream().filter(d -> "drone_flax".equals(d.loot())).count();
        long iris = drones.drones().stream().filter(d -> "drone_iris".equals(d.loot())).count();
        LOG.info("drones: total {}, Flax {}, Iris {}", drones.drones().size(), flax, iris);
        if (drones.drones().size() < DRONE_PLACES || flax == 0) {
            return;
        }
        SiteHangars.Drone weakest = drones.drones().stream().filter(d -> "drone_flax".equals(d.loot()))
                .min(java.util.Comparator.comparingInt(SiteHangars.Drone::level).thenComparing(SiteHangars.Drone::id))
                .orElseThrow();
        Thread.sleep(GAP_MS);
        try {
            site.sellDrone(hangarId, weakest.id());
            LOG.info("drones: sold Flax {} (level {}) — room for Iris from auction", weakest.id(), weakest.level());
        } catch (java.io.IOException | RuntimeException e) {
            LOG.warn("drones: Flax {} not sold ({})", weakest.id(), e.getMessage());
        }
    }

    /** The level of a P.E.T. gear the leveling buys when the plan's item names none («…@2» names it). */
    static final int GEAR_LEVEL = 3;

    /** @return true when the site took the purchase */
    private static boolean buy(AuthClient auth, String origin, Advisor.Purchase p, long freeCredits) throws InterruptedException {
        // a P.E.T. gear's level in the plan's item («equipment_petgear_g-ar1@2»): the shop item is the one before «@»
        int at = p.item().indexOf('@');
        int wantLevel = at > 0 ? Integer.parseInt(p.item().substring(at + 1)) : GEAR_LEVEL;
        if (at > 0) {
            p = new Advisor.Purchase(p.item().substring(0, at), p.amount(), p.price(), p.uridium());
        }
        String tab = orbit.auth.Shop.tabOf(p.item());
        if (tab == null) {
            LOG.warn("shop: unknown tab for {}", p.item());
            return false;
        }
        try {
            Thread.sleep(GAP_MS);
            var offers = new orbit.auth.Shop(auth.http(), origin).byLoot(tab);
            var item = offers.get(p.item());
            if (item == null) {
                LOG.warn("shop: {} on tab {} none (items {})", p.item(), tab, offers.size());
                return false;
            }
            String cur = item.uridium() ? "uridium" : "credits";
            // a P.E.T. gear has levels; the plan names the one to buy (the resource collector: the 2nd at once, the 3rd
            // after the Moth — the chosen setting): the shop sells it once the P.E.T. allows ({@code maxLevel})
            int level = 0;
            if (!item.levelPrices().isEmpty()) {
                level = wantLevel;
                if (item.maxLevel() < level) {
                    LOG.info("shop: {} — on sale only up to level {} (need {}: P.E.T. still too low) — waiting", p.item(),
                            item.maxLevel(), level);
                    return false;
                }
                Double levelPrice = item.levelPrices().get(level);
                if (levelPrice == null || levelPrice <= 0 || levelPrice > p.price()) {
                    LOG.warn("shop: {} level {} — price {}, in plan {} — not buying", p.item(), level, levelPrice, p.price());
                    return false;
                }
                Thread.sleep(GAP_MS);
                String answer = new orbit.auth.Shop(auth.http(), origin).purchase(item, 1, tab, level);
                if (orbit.auth.Shop.refused(answer)) {
                    LOG.warn("shop: {} level {} not bought — site: {}", p.item(), level, answer);
                    return false;
                }
                LOG.info("shop: bought {} level {} for {} {} — site: {}", p.item(), level, levelPrice.longValue(), cur, answer);
                return true;
            }
            // dearer than the plan (or another currency): the plan is out of date; cheaper is bought (live 2026-11-26: the
            // G3N-7900 was 1 900 uridium against the plan's 2 000 and none were bought all night)
            // a drone's price grows with each one owned (Flax 100 000, 190 000, … 800 000 for the fourth, live 2026-11-26):
            // dearer than the plan, one is bought while the free credits cover it — the next round sees the next price
            // … up to the goal's ceiling (Flax: 800 000, the chosen setting — the fifth was 1 520 000)
            long ceiling = LevelPlan.bundled().maxPrice(p.item());
            boolean dearerDrone = p.item().startsWith("drone_") && !item.uridium() && !p.uridium()
                    && (long) item.price() > p.price() && (long) item.price() <= freeCredits
                    && (ceiling <= 0 || (long) item.price() <= ceiling);
            if (p.item().startsWith("drone_") && ceiling > 0 && (long) item.price() > ceiling) {
                LOG.info("shop: {} — {} credits, above the cap {} — not buying", p.item(), (long) item.price(), ceiling);
                return false;
            }
            if (dearerDrone) {
                LOG.info("shop: {} got pricier — {} credits (planned {}), free {} — buying one", p.item(),
                        (long) item.price(), p.price(), freeCredits);
            }
            if (!dearerDrone && ((long) item.price() > p.price() || item.uridium() != p.uridium())) {
                LOG.warn("shop: price {} — {} {}, in plan {} {} — plan outdated, not buying", p.item(), (long) item.price(), cur,
                        p.price(), p.uridium() ? "uridium" : "credits");
                return false;
            }
            int amount = dearerDrone ? 1 : item.maxAmount() > 0 ? Math.min(p.amount(), item.maxAmount()) : p.amount();
            Thread.sleep(GAP_MS);
            String answer = new orbit.auth.Shop(auth.http(), origin).purchase(item, amount, tab);
            if (orbit.auth.Shop.refused(answer)) {
                LOG.warn("shop: {} × {} not bought — site: {}", amount, p.item(), answer);
            } else {
                LOG.info("shop: bought {} × {} for {} {} — site: {}", amount, p.item(), (long) item.price() * amount, cur,
                        answer);
                return true;
            }
        } catch (java.io.IOException | RuntimeException e) {
            LOG.warn("shop not read ({})", e.getMessage());
        }
        return false;
    }

    /**
     * The auction's bids the plan would place (docs/LEVELING.md «Auction»): the hourly page and the daily list read, the
     * plan logged — nothing is bid.
     */
    private static void auction(AuthClient auth, String origin, AccountState state, LevelPlan plan, String account)
            throws InterruptedException {
        try {
            Thread.sleep(GAP_MS);
            var page = auth.http().get(origin + "/indexInternal.es?action=internalAuction",
                    origin + "/indexInternal.es?action=internalStart");
            orbit.bot.level.AuctionBoard board = orbit.bot.level.AuctionBoard.parse(page.body());
            Thread.sleep(GAP_MS);
            java.util.Map<String, String> form = new java.util.LinkedHashMap<>();
            form.put("command", "getAuctionList");
            form.put("category", "day");
            form.put("list", "current");
            var day = auth.http().postForm(origin + "/ajax/auction.php", form, origin + "/indexInternal.es?action=internalAuction");
            String code = orbit.config.Json.MAPPER.readTree(day.body() == null ? "{}" : day.body()).path("code").asText("");
            board = board.with(orbit.bot.level.AuctionBoard.parse(code));
            LOG.info("auction: lots {} (hour {}, day {}), till end of hour {} s, day {} s", board.lots().size(),
                    board.of("hour").size(), board.of("day").size(), board.secondsLeft("hour"), board.secondsLeft("day"));
            LOG.info("planned bids now (the auction thread bids in the last minutes of the hour): {}",
                    orbit.bot.level.BidPlanner.plan(state, plan.withGoals(kitGoals(account)), board).describe());
        } catch (java.io.IOException | RuntimeException e) {
            LOG.warn("auction not read ({})", e.getMessage());
        }
    }

    /**
     * The palladium stage's promerium trip ({@link PromeriumTrip}): out of the Nostromo to the main ship and the trip's
     * config while the engines are low, back to the Nostromo and the stage's config once they are filled (or the trip's
     * time is up); otherwise the stage's config is held. The way out to the trip is the paused one (out where the ship
     * stands: 5-2 and 5-3 are not the plain maps an unpaused change waits for), the way back the usual one from x-7, as
     * Sunday's Zeta comes back.
     *
     * @return true when a ship change was asked (the round ends)
     */
    private static boolean promeriumTrip(String account, String cfg, String own, int faction,
                                         orbit.world.WorldSnapshot snap, SiteHangars.ListInfo list, int mh, int nh, String best, WorldFeed feed,
                                         java.util.function.Consumer<String> switchConfig,
                                         java.util.function.IntConsumer requestShip) {
        String trip = PromeriumTrip.config(faction);
        if (trip == null || !ConfigStore.openDefault().exists(trip)) {
            if (!own.equals(cfg)) {
                switchConfig.accept(own);
            }
            return false;
        }
        boolean onTrip = trip.equals(cfg);
        long now = System.currentTimeMillis();
        long started = PromeriumTrip.startedAt(account);
        if (onTrip && started == 0) {
            started = now; // the trip's config with no record (lost state): its time counts from now
            PromeriumTrip.markStarted(account, now);
        }
        long drive = PromeriumTrip.drive(snap);
        boolean inGate = snap != null && snap.hero() != null && orbit.config.GateCatalog.instanced(snap.hero().mapId());
        long capped = PromeriumTrip.cappedAt(account);
        var want = PromeriumTrip.decide(onTrip, drive, inGate, now - started, capped == 0 ? Long.MAX_VALUE : now - capped);
        var runner = feed.runner();
        switch (want) {
            case TRIP -> {
                if (mh == 0) {
                    LOG.info("promerium: engines {} — no main ship for a trip, staying on palladium", drive);
                    if (!onTrip && !own.equals(cfg)) {
                        switchConfig.accept(own);
                    }
                    return false;
                }
                if (!onTrip) {
                    LOG.info("promerium: engines {} < {} — trip on «{}» (hangar {}), config «{}»: Kristallin and Kristallon,"
                            + " NPC cargo, back at {}", drive, PromeriumTrip.LOW, best, mh, trip, PromeriumTrip.FULL);
                    PromeriumTrip.markStarted(account, now);
                }
                if (mh != list.activeHangar()) {
                    if (busy(account, feed)) {
                        LOG.info("promerium: trip after gates/Trinity");
                        return false; // never paused without the ship change asked
                    }
                    // held still first: the palladium module must not take the ship anywhere before the change
                    if (runner != null && !runner.paused()) {
                        runner.setPaused(true);
                    }
                    if (!onTrip) {
                        switchConfig.accept(trip);
                    }
                    requestShip.accept(mh);
                    return true;
                }
                if (!onTrip) {
                    switchConfig.accept(trip);
                } else {
                    LOG.info("promerium: trip on «{}» — engines {} of {}, {} min", list.activeShip(), drive,
                            PromeriumTrip.FULL, (now - started) / 60_000);
                }
                return false;
            }
            case BACK -> {
                boolean timeUp = drive < PromeriumTrip.FULL;
                PromeriumTrip.markEnded(account, now, timeUp);
                LOG.info("promerium: trip over after {} min ({}) — back to the Nostromo, palladium", (now - started) / 60_000,
                        timeUp ? "time is up, engines " + drive + "; next trip not sooner than in "
                                + PromeriumTrip.AFTER_CAPPED_MS / 3_600_000 + " h" : "engines " + drive);
                switchConfig.accept(own);
                if (nh != 0 && nh != list.activeHangar()) {
                    requestShip.accept(nh);
                    return true;
                }
                return false;
            }
            default -> {
                if (!own.equals(cfg)) {
                    switchConfig.accept(own);
                }
                return false;
            }
        }
    }

    /** How a round looks at the account: its own ship, the main ship (from a palladium stage ship), or not at all. */
    enum View { OWN, MAIN, SKIP }

    /**
     * The palladium stage's ships (the Nostromo collecting, the Vengeance selling) are not the plan's ship: from one of
     * them the advice looks at the best ship owned (on the Vengeance's empty slots it bought seven scalpels for 2 100 000
     * credits at each sale, live 2026-12-02). When the stage ship is itself the best ship owned — the Nostromo before a
     * Goliath — it is the account's own ship, unless the stage holds (then there is no main ship to look at).
     */
    static View view(String activeShip, int activeHangar, int mainHangar, orbit.bot.level.PalladiumKit.Kit kit,
                     boolean stageHolds) {
        boolean stageShip = kit != null && activeShip != null
                && (activeShip.equals(kit.ship()) || kit.park().contains(activeShip));
        if (!stageShip) {
            return View.OWN;
        }
        if (mainHangar != 0 && mainHangar != activeHangar) {
            return View.MAIN;
        }
        return stageHolds ? View.SKIP : View.OWN;
    }

    /** One look: the site's list and active hangar, the game's level and money, the advice. True when the shape was logged. */
    private static boolean round(AuthClient auth, GameConnection conn, WorldFeed feed, String account, String cfg,
                                 LevelPlan plan, boolean logShape, Supplier<String> status, Meter meter,
                                 java.util.function.Consumer<String> switchConfig, java.util.function.IntConsumer requestShip,
                                 Runnable refresh, Runnable requestRefit, boolean first) throws InterruptedException {
        if (HandPlay.active(account)) {
            LOG.info("advisor: manual play in the client — skipping (no purchases or relogins)");
            return false;
        }
        var session = conn.session();
        if (session == null || session.host() == null) {
            LOG.info("advisor: no game session — skipping");
            return false;
        }
        orbit.auth.Hangars site = new orbit.auth.Hangars(auth.http(), session.host());
        SiteHangars.ListInfo list;
        SiteHangars.HangarInfo hangar = null;
        SiteHangars.DroneView drones = null;
        com.fasterxml.jackson.databind.JsonNode listJson;
        try {
            listJson = site.listJson();
            list = SiteHangars.list(listJson);
            if (list.activeHangar() != 0) {
                Thread.sleep(GAP_MS);
                var hangarJson = site.hangarJson(list.activeHangar());
                hangar = SiteHangars.hangar(hangarJson, list.activeHangar());
                drones = SiteHangars.droneView(hangarJson, list.activeHangar());
                LOG.info("drones on the site: {}", SiteHangars.drones(hangarJson, list.activeHangar()));
            }
        } catch (java.io.IOException | RuntimeException e) {
            LOG.warn("advisor: site not read ({}) — will retry next time", e.getMessage());
            return false;
        }
        int level = 0;
        long credits = -1;
        long uridium = -1;
        int faction = 0;
        var snap = feed.snapshot();
        if (snap != null && snap.hero() != null) {
            faction = snap.hero().factionId();
            level = snap.hero().level();
            credits = (long) snap.hero().credits();
            uridium = (long) snap.hero().uridium();
        }
        AccountState state = SiteHangars.withDrones(SiteHangars.state(list, hangar, level, credits, uridium), hangar, drones);
        // the palladium stage's ships: the advice looks at the main ship ({@link #view})
        orbit.bot.level.PalladiumKit.Kit stageKit = orbit.bot.level.PalladiumKit.bundled();
        boolean stageHolds = PalladiumStage.holds(account);
        if (stageKit != null) {
            String best0 = plan.bestShip(list.ownedShips());
            int bh0 = best0 == null ? 0 : list.hangarOf(best0);
            if (bh0 != 0 && bh0 != list.hangarOf(stageKit.ship())) {
                MAIN_HANGAR.put(account, bh0); // the daily Trinity on the palladium stage flies it
            }
        }
        String best1 = plan.bestShip(list.ownedShips());
        View view = view(list.activeShip(), list.activeHangar(), best1 == null ? 0 : list.hangarOf(best1), stageKit,
                stageHolds);
        // the layout is held only while the stage has the account: before it the Nostromo is the plan's main ship till a
        // Goliath, after it the bot goes back to the best ship (a stage ship alone held everything — docs/LEVELING-REVIEW.md C1)
        boolean stageLayout = stageHolds && view != View.OWN;
        if (view == View.SKIP) {
            LOG.info("advisor: on the ship of stage «Palladium» ({}), main ship not found — skipping", list.activeShip());
            return false;
        }
        if (view == View.MAIN) {
            String best = best1;
            int bh = list.hangarOf(best);
            try {
                Thread.sleep(GAP_MS);
                var mainJson = site.hangarJson(bh);
                SiteHangars.HangarInfo mainView = SiteHangars.hangar(mainJson, bh);
                SiteHangars.DroneView mainDrones = SiteHangars.droneView(mainJson, bh);
                AccountState m = SiteHangars.withDrones(SiteHangars.state(list, mainView, level, credits, uridium), mainView,
                        mainDrones);
                state = new AccountState(m.level(), m.credits(), m.uridium(), bh, best, m.ownedShips(),
                        SiteHangars.withExtender(SiteHangars.slotsOf(listJson, best), mainView), m.fitted(), m.spare(), m.drones());
                LOG.info("advisor: on the ship of stage «Palladium» ({}) — looking at main «{}» (hangar {})", list.activeShip(),
                        best, bh);
            } catch (java.io.IOException | RuntimeException e) {
                LOG.warn("advisor: main ship not read ({}) — skipping", e.getMessage());
                return false;
            }
        }
        if (snap != null && snap.pet() != null && snap.pet().owned() && !state.spare().containsKey(PET)) {
            // the site lists no P.E.T. among the items: the game's word counts it as owned (never bought twice)
            java.util.Map<String, Integer> spare = new java.util.HashMap<>(state.spare());
            spare.put(PET, 1);
            state = new AccountState(state.level(), state.credits(), state.uridium(), state.activeHangar(),
                    state.activeShip(), state.ownedShips(), state.slots(), state.fitted(), spare, state.drones());
        }
        LAST_STATE.put(account, state);
        if (feed.stats() != null) {
            // the laser count for the laser ammunition bought by the ship's growth (BuyWatch, modules.buyScale)
            feed.stats().lasers = state.fitted().values().stream()
                    .mapToInt(c -> c.getOrDefault("lasers", java.util.List.of()).size()).max().orElse(0);
            // Trinity's easy way holds till there are enough Prometheus lasers on the ship and in its drones (docs/CANNONS.md §6)
            feed.stats().prometheus = prometheus(state);
        }
        Advisor.Advice advice = Advisor.advise(state, plan);
        if (Advisor.trinityReady(state, plan)) {
            TrinityDaily.markReady(account); // the daily Trinity from now on (docs/LEVELING.md «Trinity»)
        }
        if (!busy(account, feed)) {
            try {
                // the Nidhogg in both configs of the main ship only (docs/CANNONS.md §8)
                String mainLoot = plan.bestShip(list.ownedShips());
                CannonCare.round(account, conn, feed, mainLoot == null ? 0 : list.hangarOf(mainLoot));
            } catch (RuntimeException e) {
                LOG.warn("guns: {}", e.toString());
            }
        }
        LOG.info("snapshot [{}, config «{}», plan v{}]: {}; premium {}", account, cfg, plan.version(), state.describe(),
                snap == null || snap.hero() == null ? "?" : snap.hero().premium() ? "yes" : "no");
        LOG.info("advice: done {}; {}", advice.done(), advice.text());
        LevelGoals.set(account, advice.text());
        if (advice.purchase() != null) {
            LOG.info("buying by plan: {} × {} = {} {} ({})", advice.purchase().amount(), advice.purchase().item(),
                    advice.purchase().total(), advice.purchase().uridium() ? "uridium" : "credits", advice.goal().id());
            if (petUnknown(advice.purchase(), snap)) {
                LOG.info("P.E.T. purchase: the game has not said yet whether it exists — not buying");
            } else {
                buy(auth, session.host(), advice.purchase(), state.credits() - plan.reserveCredits());
            }
        }
        if (advice.other() != null) {
            LOG.info("buying in another currency: {} × {} = {} {}", advice.other().amount(), advice.other().item(),
                    advice.other().total(), advice.other().uridium() ? "uridium" : "credits");
            if (petUnknown(advice.other(), snap)) {
                LOG.info("P.E.T. purchase: the game has not said yet whether it exists — not buying");
            } else if (AUTO_CANNON_CPU.equals(advice.other().item()) && (feed.stats() == null || feed.stats().cannon == null)) {
                // the site lists no cannons: the game's hangar (CannonCare) says if a Nidhogg stands — without one the CPU fires nothing
                LOG.info("gun CPU: Nidhogg not on the ship — not buying");
            } else {
                buy(auth, session.host(), advice.other(), state.credits() - plan.reserveCredits());
            }
        }
        // the Nostromo first: what it gives back to the main ship is fitted on it right below, in this round
        if (hangar != null
                && nostromo(auth, session.host(), site, listJson, list, hangar, account, state, plan, feed, switchConfig, requestRefit)) {
            try {
                Thread.sleep(GAP_MS);
                var fresh = site.hangarJson(list.activeHangar());
                hangar = SiteHangars.hangar(fresh, list.activeHangar());
                drones = SiteHangars.droneView(fresh, list.activeHangar());
            } catch (java.io.IOException | RuntimeException e) {
                LOG.warn("layout: hangar after Nostromo not read ({})", e.getMessage());
            }
        }
        if (hangar != null && stageLayout) {
            LOG.info("layout: ship of stage «Palladium» ({}) — not laying out by plan", list.activeShip());
        } else if (hangar != null) {
            // a better ship owned (won on the auction, bought): its gear moved over and the bot sent there (an approved
            // behaviour); the fitting is done there after the login
            String best = plan.bestShip(list.ownedShips());
            int bestHangar = best == null ? 0 : list.hangarOf(best);
            int nowRank = plan.ships().indexOf(list.activeShip());
            boolean better = best != null && bestHangar != 0 && bestHangar != list.activeHangar()
                    && (nowRank < 0 || plan.ships().indexOf(best) < nowRank);
            if (better && PalladiumStage.holds(account)) {
                LOG.info("ship switch: stage «Palladium» — staying on «{}»", list.activeShip());
            } else if (better) {
                // the gear is moved over out of the game, between the logout and the login (OrbitMain → fitOffline): in the
                // game the site refuses gear changes away from the base station (live 2026-11-25)
                LOG.info("ship switch: best ship «{}» in hangar {}, now «{}» at {} — switching ships, equipment — outside the game",
                        best, bestHangar, list.activeShip(), list.activeHangar());
                requestShip.accept(bestHangar);
                return false;
            }
            // the extras with the slot extender's places (the site lists the ship's own alone)
            var moves = new java.util.ArrayList<>(orbit.bot.level.FitPlanner.plan(hangar, list.activeHangar(),
                    SiteHangars.withExtender(list.slots(), hangar), plan));
            if (drones != null) {
                moves.addAll(orbit.bot.level.FitPlanner.drones(hangar, drones, list.activeHangar(), plan));
                moves.addAll(havoc(hangar, drones, list.activeHangar(), list));
            }
            if (moves.isEmpty()) {
                PENDING_SINCE.remove(account);
                LOG.info("layout: everything in place");
            } else if (!atHomeStation(feed)) {
                // in the game the site changes gear only by the base station (live 2026-11-25): half done is worse; waiting
                // longer than REFIT_AFTER_MS — a re-login, the gear fitted out of the game (the chosen setting)
                // the first look of a session: gear already waiting (bought, won, left from before) — the re-login at once
                long since = PENDING_SINCE.computeIfAbsent(account,
                        k -> System.currentTimeMillis() - (first ? REFIT_AFTER_MS : 0));
                long waited = System.currentTimeMillis() - since;
                long futile = FUTILE_AT.getOrDefault(account, 0L);
                if (System.currentTimeMillis() - futile < FUTILE_PAUSE_MS) {
                    LOG.info("layout: {} transfers, but the last relog placed nothing — next one not sooner than in {} min",
                            moves.size(), (futile + FUTILE_PAUSE_MS - System.currentTimeMillis()) / 60_000 + 1);
                } else if (waited >= REFIT_AFTER_MS) {
                    PENDING_SINCE.remove(account);
                    LOG.info("layout: {} transfers waiting {} min, base is far — relogging, layout outside the game", moves.size(),
                            waited / 60_000);
                    requestRefit.run();
                } else {
                    LOG.info("layout: {} transfers waiting for the ship to be at the base station (relog in {} min)", moves.size(),
                            (REFIT_AFTER_MS - waited) / 60_000 + 1);
                }
            } else if (fitMain(site, list, plan, moves, () -> atHomeStation(feed)) > 0) {
                PENDING_SINCE.remove(account);
                LOG.info("layout: relogging so the game sees the equipment");
                refresh.run();
            }
        }
        if (drones != null && list.activeHangar() != 0) {
            sellFlaxForIris(site, list.activeHangar(), drones);
        }
        String moduleStatus = status.get();
        boolean idle = moduleStatus != null && moduleStatus.contains("nothing to do");
        String mapName = snap == null || snap.hero() == null ? null
                : orbit.world.maps.MapCatalog.bundled().info(snap.hero().mapId()).name();
        var rates = meter.rates();
        var decision = orbit.bot.level.Strategy.decide(state, plan, advice, faction, mapName, idle, rates);
        LOG.info("strategist: {} «{}» — {}; module: «{}»; map {}; earnings per hour: {}",
                decision.mode(), decision.config(), decision.reason(), moduleStatus, mapName, meter.describe());
        String farmLacking = orbit.bot.level.Advisor.farmStageMissing(state, plan);
        if (farmLacking != null) {
            LOG.info("farm stage (x-6/x-7 without quests): not yet — {}", farmLacking);
        }
        if (PalladiumStage.holds(account)) {
            orbit.bot.level.PalladiumKit.Kit pk = orbit.bot.level.PalladiumKit.bundled();
            String own = pk.config();
            LOG.info("strategist: stage «Palladium» ({}) — closing the connection", PalladiumStage.phase(account));
            if (TrinityDaily.holds(account)) {
                LOG.info("palladium: daily Trinity running on the main ship — back to Nostromo after it");
            } else if (PalladiumStage.phase(account) == PalladiumStage.Phase.RUN) {
                // Zeta on Sundays on the main ship (ZetaSunday): the energy of the week's palladium spent, then back
                long nowMs = System.currentTimeMillis();
                String zeta = ZetaSunday.config(faction);
                boolean onZeta = zeta != null && zeta.equals(cfg);
                boolean inGate = snap != null && snap.hero() != null && orbit.config.GateCatalog.instanced(snap.hero().mapId());
                boolean energyOut = onZeta && ZetaSunday.energyOut(moduleStatus,
                        snap == null ? -1 : snap.gates().samples());
                boolean sunday = ZetaSunday.sunday(nowMs);
                var want = zeta == null || !ConfigStore.openDefault().exists(zeta) ? ZetaSunday.Want.NONE
                        : ZetaSunday.decide(sunday, ZetaSunday.doneToday(account, nowMs), onZeta, inGate, energyOut);
                String best = plan.bestShip(list.ownedShips());
                int mh = best == null ? 0 : list.hangarOf(best);
                int nh = list.hangarOf(pk.ship());
                switch (want) {
                    case ZETA -> {
                        if (!onZeta) {
                            LOG.info("Zeta: Sunday — to the main ship «{}» with all equipment, config «{}»", best, zeta);
                            switchConfig.accept(zeta);
                        }
                        if (mh != 0 && mh != list.activeHangar()) {
                            LOG.info("Zeta: switching to «{}» (hangar {})", best, mh);
                            requestShip.accept(mh);
                            return false;
                        }
                        LOG.info("Zeta: on «{}»{}", list.activeShip(), inGate ? ", in gates" : "");
                    }
                    case BACK -> {
                        if (sunday && energyOut) {
                            ZetaSunday.markDone(account, nowMs);
                        }
                        LOG.info("Zeta: {} — back to Nostromo, palladium", energyOut ? "extra energy ran out" : "Sunday is over");
                        switchConfig.accept(own);
                        if (nh != 0 && nh != list.activeHangar()) {
                            requestShip.accept(nh);
                            return false;
                        }
                    }
                    case NONE -> {
                        if (promeriumTrip(account, cfg, own, faction, snap, list, mh, nh, best, feed, switchConfig,
                                requestShip)) {
                            return false;
                        }
                    }
                }
            }
        } else {
            switchTo(account, decision, cfg, switchConfig);
        }
        factionCheck(feed, account, cfg, switchConfig); // another faction's starter config: its own one
        auction(auth, session.host(), state, plan, account);
        launcherRockets(auth, session.host(), state, plan, feed, account, cfg);
        cpus(conn, feed, account);
        formations(conn, feed, account);
        skylab(auth, session.host(), state, plan, advice, feed);
        if (logShape && hangar != null) {
            LOG.info("getHangar fields by config (no values): {}", hangar.shape());
            return true;
        }
        return false;
    }
}
