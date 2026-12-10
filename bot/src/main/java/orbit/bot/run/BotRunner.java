package orbit.bot.run;

import java.util.Comparator;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import orbit.bot.nav.Traveler;
import orbit.config.BotConfig;
import orbit.world.WorldSnapshot;
import orbit.world.maps.MapCatalog;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Runs the config's module: in order of precedence each tick —
 * <ol>
 *   <li>wait until in game;</li>
 *   <li>the kill screen and the pause after reviving ({@link Revive});</li>
 *   <li>stopping: to the nearest portal, log out ({@link #stop});</li>
 *   <li>orders given on the map ({@link #order}) and the pause ({@link #setPaused});</li>
 *   <li>running from players ({@link Flee});</li>
 *   <li>safety: healing, repair at a portal, escape ({@link Safety});</li>
 *   <li>travel to the module's map;</li>
 *   <li>the module.</li>
 * </ol>
 * Call {@link #tick} about ten times a second from one thread.
 */
public final class BotRunner {

    private static final Logger log = LoggerFactory.getLogger(BotRunner.class);

    public enum State { STARTING, DEAD, MANUAL, PAUSED, FLEEING, REPAIRING, TRAVELLING, WORKING, STOPPING, STOPPED, FAILED }

    /** An order given on the map: fly to a point, or jump through the portal to {@code map}. */
    public record Order(Kind kind, double x, double y, int map) {

        public enum Kind { MOVE, JUMP }

        public static Order move(double x, double y) {
            return new Order(Kind.MOVE, x, y, 0);
        }

        public static Order jump(int map) {
            return new Order(Kind.JUMP, 0, 0, map);
        }
    }

    /**
     * After an order is done the module waits this long before it takes the ship back — the account's setting
     * ({@code clickHoldMs} in {@code local/accounts.json}, 1 second by default; a common choice is 5 s).
     */
    static final long HOLD_MS = 1_000;
    private volatile long holdMs = HOLD_MS;

    /** The account's wait after a click on the map, ms. */
    public void setClickHold(long ms) {
        holdMs = Math.max(0, ms);
    }
    /** An order not done in this time is given up. */
    static final long ORDER_LIMIT_MS = 3 * 60_000L;

    private final java.util.concurrent.atomic.AtomicReference<Order> pending = new java.util.concurrent.atomic.AtomicReference<>();
    private volatile boolean paused;
    private boolean pauseShown;
    private Order current;
    /** The website hangar in use ({@code 0} not known), and the one the module asked to switch to. */
    private volatile int activeHangar;
    private volatile int hangarRequest;
    /** A ship asked for from outside the module (the leveling mode's move to a better ship): its hangar, 0 none. */
    private volatile int shipWanted;

    /**
     * Asks for the ship in {@code hangarId} (the leveling mode, docs/LEVELING.md "Ship change"): once the module is not
     * busy, the bot logs out, the app switches the ship on the site and logs in again — the palladium's own way.
     */
    public void requestShip(int hangarId) {
        shipWanted = hangarId;
    }

    /** A logout and login on the same ship (the leveling mode fits the gear out of the game in between). */
    private volatile boolean refitWanted;

    /** Asks for a logout and login on the same ship, once the module is not busy (the gear fitted out of the game). */
    public void requestRefit() {
        refitWanted = true;
    }
    private boolean logoutHere;
    /** The ship change's logout at the own base only (no portal): {@link BotModule#hangarAtBase}. */
    private boolean logoutAtBase;
    /** The start ship was looked at this session (once). */
    private boolean startChecked;
    /** Honor by the reward log and the pilot's total at the last tick ({@code NaN} before the first). */
    private double honorGained = Double.NaN;
    private double honorTotal = Double.NaN;
    /** Minutes out of the game the app keeps after this session, asked by a lost honor ({@code 0} none). */
    private volatile int honorBreak;
    /** The game's box check is up: everything stopped until it is gone. */
    private boolean inBoxCheck;
    private long orderAt;
    private long holdUntil;

    private final BotContext ctx;
    private final BooleanSupplier loggedOut;
    private final Consumer<String> statusSink;
    private final Safety safety;
    private final Revive revive;
    private final BuyWatch buy;
    private final CraftWatch craft;
    private final DispatchCare dispatch;
    private final orbit.bot.mod.QuestsAlongside alongside;
    private final TrekCare trek;
    private final CloakCare cloak;
    private final StationTrip station;
    private final Flee flee;
    /** The invisibility of any config (CloakSettings). */
    private final orbit.bot.mod.Cloaker cloaker;
    private final GroupWatch groupWatch;
    private final PetCare pet;
    private final Enricher enricher;
    /** Raw ore refined towards promerium for the drive enrichment (modules.enrich.refine; the leveling configs). */
    private final Refiner refiner;
    private final SkylabCare skylab;
    private final ServiceVisit service;
    private final CargoCare cargo;
    private final orbit.bot.nav.CpuJumper jumper;
    private final BoxCheckSolver boxCheck;
    private final Offenders offenders;
    private int offendersSeen;
    private boolean avoiding;
    private BotModule module;
    private boolean rushTold;

    /** The module at work, {@code null} before the first tick. */
    public BotModule module() {
        return module;
    }
    private BotConfig.Module moduleKind;
    private State state = State.STARTING;
    private String status = "Logging in";
    private String stopReason;
    private int travelTarget;
    /** Where the ship last stood still from, and since when (the idle nudge). */
    private int stillX = Integer.MIN_VALUE;
    private int stillY;
    private long stillSince;
    private long stillLimit; // nanos
    /** Standing this long without a move (random within, not a fixed beat) and the ship steps aside a little. */
    static final long STILL_MIN_MS = 150_000;
    static final long STILL_MAX_MS = 240_000;
    /** Moved less than this — still standing. */
    static final double STILL_RADIUS = 40;
    private long logoutAt;
    private long logoutPressedAt = Long.MIN_VALUE / 2;
    /** The game's logout countdown of the last press: 20 s, 5 s with premium. */
    private long logoutSeconds = 20;
    /** Logout presses in a row nobody cancelled by shooting; {@link #LOGOUT_TRIES} and the connection is closed. */
    private int logoutPresses;
    /** The hero's hull at the first of those presses (−1 none yet): an NPC that shoots but does no harm does not hold it. */
    private double logoutHpStart = -1;
    /**
     * Presses after which the logout is given up and the session ended by closing the connection: the server cancelled
     * every one with nobody shooting (live 2026-12-02, an account after Trinity's window at its portal: 6 h of presses).
     */
    static final int LOGOUT_TRIES = 8;
    private String lastStatus = "";

    /**
     * @param loggedOut true once the server ended the session after a logout ({@code 0|l})
     * @param statusSink receives the status line when it changes (window, log)
     */
    public BotRunner(BotContext ctx, BooleanSupplier loggedOut, Consumer<String> statusSink) {
        this.ctx = ctx;
        this.loggedOut = loggedOut;
        this.statusSink = statusSink;
        this.safety = new Safety(ctx);
        safety.gateRepair(() -> module != null && module.repairTick());
        safety.earlyRepair(() -> module == null || module.earlyRepair());
        safety.gateTargetHp(() -> module != null ? module.targetHp() : -1);
        this.revive = new Revive(ctx);
        this.buy = new BuyWatch(ctx);
        this.craft = new CraftWatch(ctx);
        this.dispatch = new DispatchCare(ctx);
        this.alongside = new orbit.bot.mod.QuestsAlongside(ctx);
        this.trek = new TrekCare(ctx, dispatch);
        this.cloak = new CloakCare(ctx);
        this.station = new StationTrip(ctx);
        this.flee = new Flee(ctx);
        this.cloaker = new orbit.bot.mod.Cloaker(ctx);
        this.groupWatch = new GroupWatch(ctx);
        this.pet = new PetCare(ctx);
        this.enricher = new Enricher(ctx);
        this.refiner = new Refiner(ctx);
        this.skylab = new SkylabCare(ctx, enricher::missing);
        this.service = new ServiceVisit(ctx);
        pet.setModuleLocator(() -> module == null ? 0 : module.petLocator());
        pet.setModuleGear(() -> module == null ? -1 : module.petGear());
        pet.setModuleFight(() -> module == null ? 0 : module.fightTarget());
        pet.setModuleOut(() -> palladiumSellShip() ? Boolean.FALSE : module == null ? null : module.petOut());
        this.cargo = new CargoCare(ctx, pet);
        this.boxCheck = new BoxCheckSolver(ctx);
        this.offenders = new Offenders(ctx);
        offenders.setInSightOnly(() -> ctx.config().get().flee().inSight());
        ctx.nav().setAvoidedPlayers(() -> {
            if (module != null && module.holdsGround()) {
                // to the behemoth or fighting it in the train mode: the train round it is no detour (live 2026-11-14:
                // the way to it went round the offenders' circles, the ship off to the far side)
                return module.avoidCircles();
            }
            List<double[]> own = module == null ? List.of() : module.avoidCircles();
            // «to the targets through the offenders' circles» (Safety): only the stations' circles are kept off
            boolean players = !ctx.config().get().flee().through();
            if (own.isEmpty()) {
                return offenders.circles(players);
            }
            List<double[]> all = new java.util.ArrayList<>(offenders.circles(players));
            all.addAll(own);
            return all;
        });
        this.jumper = new orbit.bot.nav.CpuJumper(ctx.world(), ctx.actions(), ctx.maps(), ctx.clock(), ctx.random(),
                ctx.dataDir() == null ? null : ctx.dataDir().resolve("jump-uridium.json"));
        loadModule();
    }

    /**
     * «To the targets through the offenders' circles»: the module works on inside a player's circle — fights an NPC, takes
     * a box or ore ({@link BotModule#busy}), or the ship flies to a point in one; not the way out of it, which ends outside.
     */
    private boolean headingInto() {
        if (module != null && (module.fightTarget() != 0 || module.busy())) {
            return true; // an NPC fought, a box or ore being taken
        }
        if (!ctx.nav().idle()) {
            var d = ctx.nav().destination();
            if (d != null && !avoiding) {
                workAt = new double[] {d.x(), d.y()};
                workAtNanos = ctx.now();
            }
            return d != null && offenders.inPlayers(d.x(), d.y());
        }
        // arrived and taking it (ore and boxes are taken standing): the point the work led to, a short while
        WorldSnapshot.Hero h = ctx.world().get().hero();
        return workAt != null && ctx.now() - workAtNanos < WORK_AT_NS
                && Math.hypot(workAt[0] - h.x(), workAt[1] - h.y()) < WORK_AT_REACH && offenders.inPlayers(workAt[0], workAt[1]);
    }

    /** {@link #headingInto}: where the module's work last led the ship (not a way out), and when. */
    private double[] workAt;
    private long workAtNanos;
    static final long WORK_AT_NS = 15_000_000_000L;
    static final double WORK_AT_REACH = 800;

    /** A quiet moment for a planned new login: working (not dead, fleeing, repairing, travelling), the module calm. */
    public boolean calm() {
        BotModule m = module;
        return state == State.WORKING && !paused && !offline && current == null && m != null && m.calm();
    }

    public State state() {
        return state;
    }

    public String status() {
        return status;
    }

    public int deaths() {
        return revive.deaths();
    }

    /**
     * This runner goes on with {@code previous}'s session after a ship change (logout, the site's hangar switch,
     * login): the deaths towards the limit and the players who attacked the ship are kept.
     */
    public void carryOver(BotRunner previous) {
        revive.takeFrom(previous.revive);
        offenders.takeFrom(previous.offenders);
        service.takeFrom(previous.service);
    }

    /** Circles round the players who attacked the ship, kept clear now (the window's map); any thread. */
    public java.util.List<Offenders.Circle> avoidedPlayers() {
        return offenders.shown();
    }

    /**
     * The config changed (switched or edited): a different main module replaces the running one; the
     * same module drops its plans so the new settings apply at once.
     */
    public void configChanged() {
        // the same module on the same map goes on with its fight: it reads the config each tick (live 2026-11-13: a
        // saved config dropped an Impulse II being fought)
        int map = ctx.config().get().general().workingMap();
        if (module != null && (ctx.config().get().module() != moduleKind || map != workingMap)) {
            module.pause();
        }
        workingMap = map;
        if (ctx.config().get().module() != moduleKind) {
            ctx.nav().stop();
            loadModule();
        }
    }

    private void loadModule() {
        moduleKind = ctx.config().get().module();
        // the module sees the quests' extras when quests go alongside it (cargo boxes for a cargo condition)
        module = Modules.create(moduleKind, new BotContext(ctx.world(), () -> alongside.adjust(ctx.config().get()),
                ctx.actions(), ctx.nav(), ctx.traveler(), ctx.maps(), ctx.random(), ctx.clock(), ctx.repair(), ctx.ship(),
                ctx.dataDir(), ctx.stats(), ctx.ships()));
        if (module != null && refresh != null) {
            module.useRefresh(refresh);
        }
        if (module == null) {
            log.error("Module {} not supported yet", moduleKind);
        } else {
            log.info("Module: {}", moduleKind);
        }
    }

    /** The config's working map when it was last read. */
    private int workingMap = Integer.MIN_VALUE;

    private java.util.function.BooleanSupplier linkLost = () -> false;
    private boolean offline;

    /**
     * True while the connection is lost and being restored: the world stands still then, so the bot does
     * nothing until the ship is back in game (map changes are not a lost link).
     */
    public void setLinkLost(java.util.function.BooleanSupplier lost) {
        linkLost = lost;
    }

    /** The account's equipment on the site, for a new cloaking CPU (none = not fitted by the bot). */
    public void setHangar(HangarAccess hangar) {
        cloak.setHangar(hangar);
    }

    /** The account's Skylab on the website, for ore into the hold ({@code null}: none). */
    public void setSkylab(SkylabAccess access) {
        skylab.setAccess(access);
        service.setSkylab(access);
    }

    /** A new login of the game connection (the game reads a new CPU at a login). */
    public void setRefresh(Runnable refresh) {
        this.refresh = refresh;
        cloak.setRefresh(refresh);
        if (ctx.traveler() != null) {
            ctx.traveler().setRefresh(refresh);
        }
        if (module != null) {
            module.useRefresh(refresh);
        }
    }

    private Runnable refresh;

    /** The account's shop for the buy list (none = the bot only says when to buy). */
    public void setShop(ShopAccess shop) {
        buy.setShop(shop);
    }

    /** An order from the map; any thread. The latest one replaces an earlier one not done yet. */
    public void order(Order o) {
        pending.set(o);
    }

    /**
     * The two-ship palladium's selling ship is the one in use: it only sells at 5-2's station and changes ships there,
     * so its pet stays in (the stage's collector gear is on the collecting ship's pet alone, docs/LEVELING.md PD1–PD3; live
     * 2026-12-08 the sell ship's pet was launched every visit and reported no «Resource collector»).
     */
    boolean palladiumSellShip() {
        int sell = ctx.ships().palladiumSell();
        return moduleKind == orbit.config.BotConfig.Module.PALLADIUM && sell > 0 && activeHangar == sell
                && sell != ctx.ships().palladiumCollect();
    }

    /** The website hangar in use, as the app read it; any thread. */
    public void setActiveHangar(int id) {
        activeHangar = id;
    }

    /** The config's death limit ({@code -1} or 0: none), for the map's stats. */
    public int maxDeaths() {
        return ctx.config().get().safety().maxDeaths();
    }

    /** The module running ({@code null} before the first tick). */
    public orbit.config.BotConfig.Module moduleKind() {
        return moduleKind;
    }

    /** The module must be free this long for a service visit (two logins and the Skylab's transport). */
    static final long SERVICE_FREE_MS = 10 * 60_000;

    /** The hangar the module asked for: the app switches to it after this session ({@code 0} none). */
    public int hangarRequest() {
        return hangarRequest;
    }

    /** Minutes of break after this session for honor lost ({@code 0} none). */
    public int honorBreak() {
        return honorBreak;
    }

    /**
     * Honor lost for a kill (a common honor check: lost in one go — logs out and stops; here a
     * kill with minus honor means a 15 min break): the game's reward log
     * ({@code 0|LM|ST|HON|<gained>|<total>}) with a minus, the pilot's total down with it — out of the game for
     * {@code honorBreakMinutes}. A client-memory reader sees the total and counts only 100·2ⁿ as a kill's; the reward
     * line is the server's own word for it, any minus counts.
     */
    private void watchHonor(WorldSnapshot w) {
        WorldSnapshot.Hero h = w.hero();
        if (h.id() == 0) {
            return;
        }
        double gained = w.rewards().honor();
        double total = h.honor();
        double lostGained = Double.isNaN(honorGained) ? 0 : honorGained - gained;
        double lostTotal = Double.isNaN(honorTotal) ? 0 : honorTotal - total;
        honorGained = gained;
        honorTotal = total;
        if (lostGained <= 0 || lostTotal <= 0 || honorBreak > 0) {
            return;
        }
        int minutes = ctx.config().get().safety().honorBreakMinutes();
        String lost = String.format("%,.0f", lostGained).replace(',', ' ');
        if (minutes <= 0) {
            log.warn("Minus {} honor — break for it is off, continuing", lost);
            return;
        }
        log.warn("Minus {} honor for a kill — leaving the game, break {} min", lost, minutes);
        honorBreak = minutes;
        stop("honor loss, break " + minutes + " min");
    }

    /** Paused: the module rests, the ship does only what it is ordered on the map; any thread. */
    public void setPaused(boolean on) {
        paused = on;
    }

    public boolean paused() {
        return paused;
    }

    private volatile boolean finished;

    /** The module's work is over ({@link BotModule#stopRequest}): the account is not logged in again. */
    public boolean finished() {
        return finished;
    }

    private volatile BotModule.Rest rest;

    /** The module's rest ({@link BotModule#restRequest}): out of the game till it is over, then the same plan again. */
    public BotModule.Rest restRequest() {
        return rest;
    }

    /** True when orders are taken now (in game, not logging out). */
    public boolean takesOrders() {
        return state != State.STOPPING && state != State.STOPPED && state != State.FAILED;
    }

    /** A stop waits this long at most for the fight to end. */
    static final long FREE_WAIT_NS = 5 * 60_000_000_000L;
    private String stopWhenFree;
    private long stopWhenFreeSince;
    /** When the stop was first asked for: the fights it waits for end within {@link #FREE_WAIT_NS} of it. */
    private long stopAskedAt;
    /** The target fought when the stop came: the stop waits for its end, not for the next one's. */
    private int stopWhenFreeTarget;

    /**
     * Finish once the ship is out of the fight: the target killed, nobody shooting the ship — at most
     * {@link #FREE_WAIT_NS} (live 2026-11-13 on 2-7: the time ran out with Boss Kristallon at 70 %, the ship stopped
     * fighting by it to log out and was destroyed).
     */
    public void stopWhenFree(String reason) {
        if (stopWhenFree != null || state == State.STOPPING || state == State.STOPPED) {
            return;
        }
        WorldSnapshot w = ctx.world().get();
        int target = module != null ? module.fightTarget() : 0;
        if (target == 0 && !inFight(w)) {
            stop(reason);
            return;
        }
        stopWhenFreeTarget = target;
        stopWhenFree = reason;
        stopWhenFreeSince = ctx.now();
        if (stopAskedAt == 0) {
            stopAskedAt = stopWhenFreeSince;
        }
        log.info("Stop: {} — finishing the fight first", reason);
    }

    /**
     * The fight of the stop's moment is over: its target killed or left (live 2026-11-13: the hero's attack flag
     * dropped for a moment with Boss Kristallon at 1 % and the ship left it), no NPC shooting the ship.
     */
    private boolean fightOver(WorldSnapshot w) {
        if (ctx.now() < fightBackUntil) {
            return false;
        }
        int now = module != null ? module.fightTarget() : 0;
        if (stopWhenFreeTarget != 0 && now == stopWhenFreeTarget && w.ships().containsKey(stopWhenFreeTarget)) {
            return false;
        }
        WorldSnapshot.Hero h = w.hero();
        if (stopWhenFreeTarget == 0 && h.attackTargetId() != 0) {
            return false;
        }
        for (int id : h.attackers()) {
            WorldSnapshot.Ship s = w.ships().get(id);
            if (s != null && s.npc() && s.attackTargetId() == h.id()) {
                return false;
            }
        }
        return true;
    }

    /** The ship shoots something or an NPC shoots it. */
    private static boolean inFight(WorldSnapshot w) {
        WorldSnapshot.Hero h = w.hero();
        if (h.attackTargetId() != 0) {
            return true;
        }
        for (int id : h.attackers()) {
            WorldSnapshot.Ship s = w.ships().get(id);
            if (s != null && s.npc()) {
                return true;
            }
        }
        return false;
    }

    /** Finish: leave the fight, fly to the nearest portal and log out. */
    public void stop(String reason) {
        if (state == State.STOPPING || state == State.STOPPED) {
            return;
        }
        stopReason = reason;
        if (stopAskedAt == 0) {
            stopAskedAt = ctx.now();
        }
        log.info("Stop: {}", reason);
        if (module != null) {
            module.pause();
        }
        ctx.nav().stop();
        state = State.STOPPING;
        logoutAt = 0;
    }

    /** The ammunition spent, from the item bar's counts (the Totals window's «Spent»). */
    private void countAmmo(WorldSnapshot w) {
        if (w.items().isEmpty()) {
            return;
        }
        java.util.Map<String, Double> counts = new java.util.HashMap<>();
        w.items().forEach((id, i) -> counts.put(id, i.counter()));
        ctx.stats().ammoSeen(counts);
    }

    public void tick() {
        if (state == State.STOPPED || state == State.FAILED) {
            return;
        }
        WorldSnapshot w = ctx.world().get();
        WorldSnapshot.Hero h = w.hero();
        if (h.id() == 0 && w.death() == null) {
            show("Logging in");
            return;
        }
        if (linkLost.getAsBoolean()) {
            if (!offline) {
                offline = true;
                log.warn("Game connection lost — doing nothing until reconnected");
                if (module != null) {
                    module.pause();
                }
                ctx.nav().stop();
                if (ctx.traveler() != null) {
                    ctx.traveler().connectionLost(); // the presses at a portal start again after it
                }
            }
            show("No connection, reconnecting");
            return;
        }
        if (offline) {
            offline = false;
            log.info("Connection restored — continuing");
        }
        countAmmo(w);
        // the game's box check: drop everything and pick the boxes it asks for, as a player does with the client
        // (live 2026-11-12: the bot kept flying at the circle's edge while the timer ran)
        if (w.boxCheck() != null) {
            if (!inBoxCheck) {
                inBoxCheck = true;
                log.warn("Box check: all actions dropped, collecting boxes");
                if (module != null) {
                    module.pause();
                }
                ctx.nav().stop();
                if (h.attackTargetId() != 0) {
                    ctx.actions().stopAttack(); // the module only forgets its target, the lasers would go on
                }
            }
            boxCheck.tick(w);
            show(w.boxCheck().text(w.nanos()));
            return;
        }
        if (inBoxCheck) {
            inBoxCheck = false;
            log.info("Check is gone — continuing");
        }
        offenders.observe(w);
        watchHonor(w);
        // this account's place for the followers run by the same program (FollowBoard: a cheap write once a second)
        WorldSnapshot.Ship aimed = w.ships().get(h.attackTargetId() != 0 ? h.attackTargetId() : h.selectedId());
        orbit.bot.mod.FollowBoard.write(h.id(), h.name(), h.mapId(), h.x(), h.y(), aimed == null ? null : aimed.name(),
                w.death() == null, ctx.now() / 1_000_000);
        if (w.death() != null && module != null && hangarRequest == 0 && state != State.STOPPING) {
            int want = module.hangarOnDeath(activeHangar, w);
            if (want != 0 && want != activeHangar) {
                // destroyed with the cargo aboard: the other ship instead of a revive (a common «sell on death» option)
                log.info("Ship destroyed — changing ship (hangar {}) instead of revive", want);
                hangarRequest = want;
                stopReason = "ship change";
                state = State.STOPPED;
                show("Ship change");
                return;
            }
        }
        boolean reviving = revive.tick();
        if (reviving && state == State.STOPPING && w.death() == null && h.alive()) {
            reviving = false; // back in game while logging out: no pause after the revive, out at once
        }
        if (reviving) {
            if (module != null) {
                module.pause();
            }
            if (revive.limitReached()) {
                fail(revive.limitReason());
                return;
            }
            if (state != State.STOPPING) {
                state = State.DEAD;
            }
            show(w.death() != null ? "Destroyed" : "Revive");
            return;
        }
        if (stopWhenFree != null && state != State.STOPPING && (fightOver(w) || ctx.now() - stopWhenFreeSince > FREE_WAIT_NS)) {
            String reason = stopWhenFree;
            stopWhenFree = null;
            stop(reason);
        }
        if (module != null) {
            module.observe();
            String done = state != State.STOPPING ? module.stopRequest() : null;
            if (done != null) {
                finished = true;
                stopWhenFree(done); // to a portal and out, as the stop button does once the fight is over
            }
            BotModule.Rest r = state != State.STOPPING && rest == null ? module.restRequest() : null;
            if (r != null) {
                rest = r;
                stopWhenFree(r.reason()); // out once the fight is over; the app logs in again when the rest is over
            }
        }
        // the shop's one-shot invisibility is bought only out of combat (CloakSettings.SHOP_CLOAK)
        buy.fighting(module != null && (module.busy() || module.fightTarget() != 0)
                || ctx.world().get().hero().attackTargetId() != 0);
        buy.tick();
        craft.tick();
        dispatch.tick(); // the dispatch's retrievers (modules.dispatch)
        alongside.tick(module != null && module.busy()); // the passes' rewards beside another module (modules.quests.alongside)
        trek.tick(module != null && module.busy()); // Galaxy Trek's daily missions beside any module (modules.quests.trekDailies)
        groupWatch.tick();
        pet.tick();
        if (state != State.STOPPING && service.phase() == ServiceVisit.Phase.IDLE) {
            refiner.tick(); // raw ore → promerium in the hold (modules.enrich.refine)
            enricher.tick(); // the lab kept up from the hold (modules.enrich)
            skylab.tick(); // ore from the Skylab into the hold (modules.skylab)
        }
        if (state == State.STOPPING) {
            if (pending.getAndSet(null) != null) {
                log.info("Logging out — not following the map order");
            }
            if (!stopping(w) && module != null) {
                // in a gate with no home portal in sight: the stage is played on till it shows (no logging out there);
                // the state stays STOPPING (live 2026-11-15: the fall-through into the usual loop dropped the stop, the
                // bot went back into the gate)
                if (!safety.tick(module.busy(), almostDead(w))) {
                    module.tick();
                }
            }
            return;
        }
        // a ship asked for while paused (the palladium stage held still for Trinity on the main ship): the pause returns
        // before the usual request below, so it is taken here and out where the ship stands — the sale ship must not leave
        // the 5-2 base (live 2026-12-02: four accounts asked every 2 min and never changed ships); any map but a
        // gate's — 5-2 and 5-3 are «pirate» maps, not the plain ones the request below waits for
        if (paused && shipWanted != 0 && hangarRequest == 0 && module != null && activeHangar != 0
                && !orbit.config.GateCatalog.instanced(h.mapId())) {
            int to = shipWanted;
            shipWanted = 0;
            if (to != activeHangar) {
                log.info("Switching to another ship: hangar {} → {} (paused: log out in place, switch on the site, log in)",
                        activeHangar, to);
                hangarRequest = to;
                logoutHere = true;
                logoutAtBase = false;
                stop("ship change");
                return;
            }
        }
        if (manual(h)) {
            return;
        }
        nudgeWhenStill(h);
        // a RUSH target in sight counts too: the trip to repair is dropped for it (never leave while the invoke lives)
        boolean rush = module != null && (module.rushing() || rushInSight(w));
        if (rush != rushTold) {
            rushTold = rush;
            log.info(rush ? "Breakthrough: no repair, fleeing or avoiding enemies while the target is alive"
                    : "Breakthrough over: repair, fleeing and avoiding enemies as in the config again");
        }
        if (!rush && flee.tick()) {
            if (module != null) {
                module.pause();
            }
            state = State.FLEEING;
            show("Fleeing from " + flee.threat());
            return;
        }
        // the repair before keeping off others: getting away from an NPC must not stop the trip to the portal (live
        // 2026-11-13: 75 % → 23 % in 8 s while stepping out of reach, the repair never began, killed)
        if (rush) {
            safety.healOnly(); // the heal abilities go on, the trip to repair waits for the target's death
        } else if (safety.tick(module != null && module.busy(), almostDead(w))) {
            if (module != null) {
                module.pause();
            }
            state = State.REPAIRING;
            show("Repair, HP " + Safety.pct(h.health().hpPercent()) + "%");
            return;
        }
        if (offenders.active() && !rush) {
            if (offenders.sightings() != offendersSeen) {
                offendersSeen = offenders.sightings();
                if (module != null && !ctx.config().get().flee().through()) {
                    module.pause(); // targets near him are left: the module chooses again away from him
                }
            }
            // a target nearly dead is finished first, while the hull allows (live 2026-11-13: Impulse II left at 7 %)
            // never while the hold is being sold, a ship change waits, or the two-ship palladium is on its selling ship
            // (it trades at 5-2's station and changes ships there: live 2026-12-06 the sell ship logged in by the
            // station with a full hold, moved off from a player seen there and left the station before selling)
            boolean trading = ctx.stats().selling || hangarRequest != 0
                    || moduleKind == orbit.config.BotConfig.Module.PALLADIUM && ctx.ships().palladiumSell() > 0
                    && activeHangar == ctx.ships().palladiumSell();
            String who = finishing(w) || trading || module != null && module.holdsGround() ? null
                    : offenders.escape(w, portalOnTheWay(h),
                            // through the circles: the ship heading to its work inside one is not pushed out (stations
                            // still are)
                            !(ctx.config().get().flee().through() && headingInto()),
                            ctx.config().get().flee().backOff());
            if (who != null) {
                if (!avoiding && module != null) {
                    module.pause();
                }
                avoiding = true;
                state = State.WORKING;
                show("Moving away from " + who);
                return;
            }
            avoiding = false;
        }
        if (module == null) {
            fail("module " + moduleKind + " is not supported");
            return;
        }
        // the service visit (modules.enrich.visit): at a calm moment onto the service ship — the Skylab's ore and the
        // enrichment there — and back; never in a gate (no logging out there) or under fire
        boolean calm = !module.busy() && module.freeFor(SERVICE_FREE_MS)
                && !orbit.config.GateCatalog.instanced(h.mapId()) && h.attackers().isEmpty();
        // the two-ship palladium changes ships itself: the visit rides on its «sold — back to collecting»
        boolean ownShipChanges = moduleKind == orbit.config.BotConfig.Module.PALLADIUM && ctx.ships().palladiumCollect() > 0;
        ServiceVisit.Step visit = service.tick(activeHangar, calm, !ownShipChanges);
        if (visit.switchTo() != 0 && activeHangar != 0 && visit.switchTo() != activeHangar && hangarRequest == 0) {
            log.info("Changing ship: hangar {} → {} (service: Skylab and enrichment)", activeHangar, visit.switchTo());
            hangarRequest = visit.switchTo();
            logoutHere = false;
            logoutAtBase = false;
            module.pause();
            stop("ship change (service)");
            return;
        }
        if (visit.busy()) {
            module.pause();
            ctx.nav().stop();
            state = State.WORKING;
            show(visit.status());
            return;
        }
        // the account's start ship (account settings «Run on»): once, as soon as the site's active ship is known;
        // the two-ship palladium's collect ship rules over it there (the chosen setting)
        int startShip = ctx.ships().startShip();
        if (!startChecked && startShip != 0 && activeHangar != 0 && hangarRequest == 0 && !ownShipChanges
                && service.phase() == ServiceVisit.Phase.IDLE) {
            startChecked = true;
            if (startShip != activeHangar) {
                log.info("Changing ship: hangar {} → {} (launch ship from the account settings)", activeHangar, startShip);
                hangarRequest = startShip;
                logoutHere = true; // just logged in: out where it stands
                logoutAtBase = false;
                module.pause();
                stop("ship change (start ship)");
                return;
            }
        }
        if (refitWanted && hangarRequest == 0 && !module.busy() && service.phase() == ServiceVisit.Phase.IDLE
                && activeHangar != 0 && plainMap(w)) {
            refitWanted = false;
            log.info("Relogging to set equipment (offline): logout, layout, login");
            hangarRequest = activeHangar; // the app's ship change on the same ship: the fitting between, no switch
            // out by the usual way (to a portal or the base, the fight first) — not where it stands: NPCs hitting the ship
            // broke the logout again and again (live 2026-11-25, 1-4)
            logoutHere = false;
            logoutAtBase = false;
            stop("relogging for equipment");
            return;
        }
        if (shipWanted != 0 && hangarRequest == 0 && !module.busy() && service.phase() == ServiceVisit.Phase.IDLE
                && activeHangar != 0 && plainMap(w)) {
            int to = shipWanted;
            shipWanted = 0;
            if (to != activeHangar) {
                log.info("Switching to another ship: hangar {} → {} (log out, switch on the site, log in)", activeHangar, to);
                hangarRequest = to;
                logoutHere = false; // the usual way out (portal or base), as above
                logoutAtBase = false;
                stop("ship change");
                return;
            }
        }
        int wantHangar = hangarRequest == 0 && !module.busy() && service.phase() == ServiceVisit.Phase.IDLE
                ? module.hangarWanted(activeHangar, w) : 0;
        if (wantHangar != 0 && wantHangar != activeHangar) {
            // only on the way back to collecting (after the sale), never with palladium in the hold
            if (!ownShipChanges || wantHangar == ctx.ships().palladiumCollect()) {
                wantHangar = service.divert(activeHangar, wantHangar);
            }
            log.info("Changing ship: hangar {} → {} (log out, switch on the site, log in)", activeHangar, wantHangar);
            hangarRequest = wantHangar;
            // at the base when the map has one (x-1 after Trinity, 5-2); on 5-3 (none) out where it stands, as before
            logoutAtBase = module.hangarAtBase() && !SafePlaces.bases(w).isEmpty();
            logoutHere = !module.hangarAtPortal() && !logoutAtBase;
            stop("ship change");
            return;
        }
        if (cargo.tick(module.busy(), module.cargoPlan(ctx.config().get()))) {
            module.pause();
            state = State.TRAVELLING;
            show("Hold full — selling ore");
            return;
        }
        orbit.config.BotConfig cfgNow = ctx.config().get();
        CloakPlan cloakPlan = module.cloakPlan();
        if (cloakPlan == null && CloakSettings.crafts(cfgNow)) {
            cloakPlan = new CloakPlan(true, 1); // the invisibility of any config: a new CPU crafted and fitted at the base
        }
        if (cloak.tick(module.busy(), module.freeFor(CloakCare.WINDOW_MS), cloakPlan, module.petLasersOff())) {
            module.pause();
            state = State.TRAVELLING;
            show(cloak.status());
            return;
        }
        if (station.tick(module.busy(), module.freeFor(StationTrip.WINDOW_MS))) {
            module.pause();
            state = State.TRAVELLING;
            show("To the base station");
            return;
        }
        // the invisibility of any config (CloakSettings): the cloak kept on all the time but in combat; a module with its
        // own use-cloak keeps it itself
        if (CloakSettings.on(cfgNow) && !module.cloaksItself()) {
            boolean fighting = module.busy() || module.fightTarget() != 0 || w.hero().attackTargetId() != 0;
            cloaker.tick(fighting);
        }
        int map = module.workingMap();
        if (map != 0 && h.mapId() != map) {
            travel(map);
            return;
        }
        travelTarget = 0;
        state = State.WORKING;
        module.tick();
        show(module.status());
    }

    /**
     * A ship standing on one spot for minutes gets a server kick (suspected idle kick; live: KIK about 5 min
     * after each login while it stood still on 2-8):
     * after {@link #STILL_MIN_MS}–{@link #STILL_MAX_MS} without moving, a short step aside (150–300); the module puts the
     * ship back on its spot if it wants it there.
     */
    private void nudgeWhenStill(WorldSnapshot.Hero h) {
        long now = ctx.now();
        if (stillX == Integer.MIN_VALUE || Math.hypot(h.x() - stillX, h.y() - stillY) > STILL_RADIUS) {
            stillX = h.x();
            stillY = h.y();
            stillSince = now;
            stillLimit = ctx.pause(STILL_MIN_MS, STILL_MAX_MS);
            return;
        }
        if (now - stillSince < stillLimit) { // nanos, as ctx.pause gives
            return;
        }
        double a = ctx.random().nextDouble() * 2 * Math.PI;
        double d = 150 + ctx.random().nextDouble() * 150;
        orbit.world.maps.MapCatalog.MapInfo m = ctx.maps().info(h.mapId());
        double x = h.x() + Math.cos(a) * d;
        double y = h.y() + Math.sin(a) * d;
        if (m != null && m.width() > 0) {
            x = Math.max(100, Math.min(m.width() - 100, x));
            y = Math.max(100, Math.min(m.height() - 100, y));
        }
        log.info("Standing still {} min — moving a bit so the server doesn't kick for idling",
                (now - stillSince) / 60_000_000_000L);
        ctx.nav().moveTo(x, y, true);
        ctx.nav().tick();
        stillSince = now; // counted again from here, wherever the step ends
        stillLimit = ctx.pause(STILL_MIN_MS, STILL_MAX_MS);
    }

    /**
     * Logging out on a Blacklight map: the first portal of the way to the company's x-8 (1-BL → 2-BL → 2-8 for the
     * second company) — not just the nearest, which may lead to the next BL map and back without end (live 2026-11-13
     *).
     */
    private SafePlaces.Place wayHome(WorldSnapshot.Hero h) {
        int x8 = switch (h.factionId()) {
            case 1 -> 20;
            case 2 -> 24;
            case 3 -> 28;
            default -> 0;
        };
        if (x8 == 0) {
            return null;
        }
        try {
            java.util.List<orbit.world.maps.MapCatalog.Portal> route = orbit.bot.nav.Router.route(ctx.maps(), h.mapId(),
                    h.x(), h.y(), x8, h.factionId(), h.level() > 0 ? h.level() : Integer.MAX_VALUE);
            if (route.isEmpty() || ctx.stats().closedPortals.contains(SafePlaces.key(h.mapId(), route.getFirst()))) {
                return null;
            }
            var p = route.getFirst();
            return new SafePlaces.Place(p.x(), p.y(), "portal to " + p.toName(), p, true);
        } catch (RuntimeException e) {
            return null;
        }
    }

    /** The first portal of the way to the module's map when it is another one, else {@code null}. */
    private double[] portalOnTheWay(WorldSnapshot.Hero h) {
        int map = module == null ? 0 : module.workingMap();
        if (map == 0 || map == h.mapId()) {
            return null;
        }
        try {
            java.util.List<orbit.world.maps.MapCatalog.Portal> route = orbit.bot.nav.Router.route(ctx.maps(), h.mapId(), h.x(), h.y(),
                    map, h.factionId(), h.level() > 0 ? h.level() : Integer.MAX_VALUE);
            return route.isEmpty() ? null : new double[] {route.getFirst().x(), route.getFirst().y()};
        } catch (RuntimeException e) {
            return null;
        }
    }

    /** The user's order and the pause; true while they hold the ship. */
    private boolean manual(WorldSnapshot.Hero h) {
        long now = ctx.now();
        Order o = pending.getAndSet(null);
        if (o != null) {
            if (module != null && !paused) {
                module.pause(); // paused: the module's plan is kept for the moment the pause ends
            }
            current = o;
            orderAt = now;
            holdUntil = 0;
            travelTarget = 0;
            if (o.kind() == Order.Kind.MOVE) {
                log.info("By click: flying to {}/{}", (int) o.x() / 100, (int) o.y() / 100);
                ctx.nav().moveTo(o.x(), o.y(), true);
            } else {
                log.info("By click: jumping to {}", ctx.maps().info(o.map()).name());
                ctx.traveler().travel(o.map(), Double.NaN, Double.NaN);
            }
        }
        if (current != null) {
            boolean done;
            if (current.kind() == Order.Kind.MOVE) {
                ctx.nav().tick();
                done = ctx.nav().idle();
            } else {
                ctx.traveler().tick();
                Traveler.State ts = ctx.traveler().state();
                if (ts == Traveler.State.FAILED && holdUntil == 0) {
                    // once: the hold after it ticks here ten times a second (live 2026-12-02, an account: hundreds of lines)
                    log.warn("By click: jump failed — {}", ctx.traveler().failure());
                }
                done = ts != Traveler.State.TRAVELLING;
            }
            if (!done && now - orderAt > ORDER_LIMIT_MS * 1_000_000) {
                log.warn("By click: not done in {} min — giving up", ORDER_LIMIT_MS / 60_000);
                ctx.nav().stop();
                done = true;
            }
            if (!done) {
                ctx.ship().want(ctx.config().get().general().travel());
                state = State.MANUAL;
                show(current.kind() == Order.Kind.MOVE
                        ? "By click: flying to " + (int) current.x() / 100 + "/" + (int) current.y() / 100
                        : "By click: jump to " + ctx.maps().info(current.map()).name());
                return true;
            }
            if (holdUntil == 0) {
                holdUntil = now + holdMs * 1_000_000;
            }
            if (paused || now < holdUntil) {
                state = paused ? State.PAUSED : State.MANUAL;
                show(paused ? "Pause" : "By click: arrived");
                return true;
            }
            current = null;
            holdUntil = 0;
        }
        if (paused) {
            if (!pauseShown) {
                pauseShown = true;
                log.info("Pause: the bot waits, the ship flies only by clicks on the map");
                // the module's plan is kept (the behaviour before the pause resumes right after it)
                ctx.nav().halt(); // stop where it is: it would fly on to the module's last click
            }
            state = State.PAUSED;
            show("Pause");
            return true;
        }
        if (pauseShown) {
            pauseShown = false;
            log.info("Pause lifted — continuing as before the pause");
            if (module != null) {
                module.resumed();
            }
        }
        return false;
    }

    /** Below this share of its hull and shield the target is finished before stepping away from others. */
    static final double FINISH_BELOW = 0.3;
    /** …while the ship has at least this share of its hull. */
    static final double FINISH_HULL = 0.4;

    /** The target shot has less than this left: the early repair waits for its end. */
    static final double ALMOST_DEAD = 0.1;

    /** An NPC the config flags {@code RUSH} is in sight. */
    private boolean rushInSight(WorldSnapshot w) {
        BotConfig c = ctx.config().get();
        if (!c.anyNpc(BotConfig.NpcFlag.RUSH)) {
            return false;
        }
        int map = w.hero().mapId();
        for (WorldSnapshot.Ship s : w.ships().values()) {
            if (s.npc()) {
                BotConfig.NpcRule r = orbit.bot.mod.Targets.rule(c, s, map);
                if (r != null && r.kill() && r.has(BotConfig.NpcFlag.RUSH)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean almostDead(WorldSnapshot w) {
        WorldSnapshot.Ship t = w.ships().get(w.hero().attackTargetId());
        if (t == null || !t.npc() || !t.health().known()) {
            return false;
        }
        double max = t.health().hpMax() + Math.max(0, t.health().shieldMax());
        return max > 0 && (t.health().hp() + Math.max(0, t.health().shield())) / max < ALMOST_DEAD;
    }

    private static boolean finishing(WorldSnapshot w) {
        WorldSnapshot.Hero h = w.hero();
        WorldSnapshot.Ship t = w.ships().get(h.attackTargetId());
        if (t == null || !t.npc() || !t.health().known() || h.health().hpPercent() < FINISH_HULL) {
            return false;
        }
        double max = t.health().hpMax() + Math.max(0, t.health().shieldMax());
        return max > 0 && (t.health().hp() + Math.max(0, t.health().shield())) / max < FINISH_BELOW;
    }

    private void travel(int map) {
        int budget = module.jumpUridiumPerDay();
        // a jump refused only for the CPU's cooldown is tried again on the way by portals, at a portal it passes
        boolean retry = travelTarget == map && jumper.coolingRetry(map);
        if (budget >= 0 && (travelTarget != map || retry) && jumper.worthTrying(map) && portalHops(map) >= CPU_FROM_HOPS
                && (!retry || jumper.running() || orbit.bot.nav.CpuJumper.placeForJump(ctx.world().get(), ctx.maps()))) {
            // the jump CPU first (a voucher, or uridium within the day's budget); portals when it does not work.
            // It works at a portal or in our station only: fly to the nearest portal first.
            WorldSnapshot w = ctx.world().get();
            if (!jumper.running() && !orbit.bot.nav.CpuJumper.placeForJump(w, ctx.maps())) {
                orbit.world.maps.MapCatalog.Portal p = orbit.bot.nav.CpuJumper.nearestPortal(w, ctx.maps());
                if (p != null) {
                    module.pause();
                    if (ctx.nav().idle() || ctx.nav().destination().x() != p.x() || ctx.nav().destination().y() != p.y()) {
                        ctx.nav().moveTo(p.x(), p.y(), true);
                    }
                    ctx.ship().want(ctx.config().get().general().travel());
                    ctx.nav().tick();
                    state = State.TRAVELLING;
                    show("To the portal for the CPU jump to " + ctx.maps().info(map).name());
                    return;
                }
            }
            orbit.bot.nav.CpuJumper.Result r = jumper.tick(map, budget);
            if (r == orbit.bot.nav.CpuJumper.Result.RUNNING) {
                module.pause();
                ctx.nav().stop();
                state = State.TRAVELLING;
                show("CPU jump to " + ctx.maps().info(map).name());
                return;
            }
            if (r == orbit.bot.nav.CpuJumper.Result.DONE) {
                if (retry) {
                    travelTarget = 0; // the portal way left behind: a later trip plans anew
                }
                return;
            }
        }
        Traveler t = ctx.traveler();
        if (travelTarget != map || t.state() != Traveler.State.TRAVELLING) {
            if (travelTarget == map && t.state() == Traveler.State.FAILED) {
                WorldSnapshot.Hero hero = ctx.world().get().hero();
                if (module instanceof orbit.bot.mod.QuestModule && (t.closed(map, hero.level())
                        || t.blocked(ctx.maps(), hero.mapId(), map, hero.factionId(), hero.level()))) {
                    // a quest's map closed to this level: the quests choose other work, the bot goes on (2026-11-25)
                    log.warn("Quests: {} closed for level {} — taking another job", ctx.maps().info(map).name(), hero.level());
                    travelTarget = 0;
                    return;
                }
                fail("no route to " + ctx.maps().info(map).name());
                return;
            }
            module.pause();
            travelTarget = map;
            log.info("Flying to the work map {}", ctx.maps().info(map).name());
            t.travel(map, Double.NaN, Double.NaN);
        }
        state = State.TRAVELLING;
        ctx.ship().want(ctx.config().get().general().travel());
        module.travelling();
        t.tick();
        show("Flying to " + ctx.maps().info(map).name());
    }

    /**
     * The jump CPU only for a way of this many portals or more: one portal is about as quick and costs nothing
     * (live 2026-11-11: from 1-8 a voucher was spent on 1-6, one portal away).
     */
    static final int CPU_FROM_HOPS = 2;

    /** Portals on the way to {@code map} (a big number when there is no way by portals). */
    int portalHops(int map) {
        WorldSnapshot.Hero h = ctx.world().get().hero();
        int hops = orbit.bot.nav.Router.route(ctx.maps(), h.mapId(), h.x(), h.y(), map, h.factionId(),
                h.level() > 0 ? h.level() : Integer.MAX_VALUE).size();
        return hops == 0 ? Integer.MAX_VALUE : hops;
    }

    /**
     * The nearest portal of any faction to log out by: only being near one counts, not where it leads (live
     * 2026-11-11 on 5-3: the own faction's portals were far left, other portals near). The server's portals first
     * (it sends all, the other factions' hidden on the minimap), else the map's known ones.
     */
    /** A gate's, Trinity's, an event's or an unknown portal is near the ship: no place to log out. */
    static final double SPECIAL_PORTAL_NEAR = 1_500;

    private boolean specialPortalNear(WorldSnapshot w) {
        WorldSnapshot.Hero h = w.hero();
        return w.portals().values().stream().anyMatch(x -> !orbit.world.maps.PortalTypes.plain(x.designId())
                && Math.hypot(x.x() - h.x(), x.y() - h.y()) < SPECIAL_PORTAL_NEAR);
    }

    private int[] logoutPortal(WorldSnapshot w) {
        WorldSnapshot.Hero h = w.hero();
        java.util.List<int[]> all = new java.util.ArrayList<>();
        // not the galaxy gates' portals: the server sends them on x-1 too (seven on 3-1, company 0, unknown to the map's
        // facts), they lead nowhere without a built gate — the ship went to one to log out (live 2026-11-17); a
        // company's portal the facts lack still counts (5-3's to 5-2, 2026-11-11)
        // only the plain portals between maps (type 1, required behaviour): not Trinity's (304), an event's or a gate's
        // of an unknown type either — the ship logged out by Trinity's portal
        w.portals().values().stream()
                .filter(x -> orbit.world.maps.PortalTypes.plain(x.designId()))
                .filter(x -> x.factionId() != 0 || ctx.maps().portalNear(h.mapId(), x.x(), x.y(), 400) != null)
                .forEach(x -> all.add(new int[] {x.x(), x.y()}));
        if (all.isEmpty()) {
            ctx.maps().portals(h.mapId()).forEach(x -> all.add(new int[] {x.x(), x.y()}));
        }
        // a base (own or shared) is as safe (on 5-2 the shared base, not a portal)
        List<int[]> bases = new java.util.ArrayList<>();
        SafePlaces.bases(w).forEach(b -> bases.add(new int[] {b.x(), b.y()}));
        if (logoutAtBase && !bases.isEmpty()) {
            all.clear(); // the ship change of the leveling palladium: docked at the HQ, not by a portal
        }
        all.addAll(bases);
        return all.stream().min(Comparator.comparingDouble(x -> Math.hypot(x[0] - h.x(), x[1] - h.y()))).orElse(null);
    }

    /** Shot at by an NPC this long while logging out at a portal: jump through it. */
    static final long FIRED_AT_JUMP_NS = 3_000_000_000L;
    private long firedAtSince;
    /** A player shot the ship this recently: no logout pressed (the server cancels it under fire). */
    private long playerFireAt = Long.MIN_VALUE / 2;
    static final long PLAYER_QUIET_NS = 10_000_000_000L;

    /** A player (not an NPC) shoots the ship now. */
    private static boolean underPlayerFire(WorldSnapshot w) {
        for (int id : w.hero().attackers()) {
            WorldSnapshot.Ship s = w.ships().get(id);
            if (s != null && s.kind() == WorldSnapshot.ShipKind.PLAYER) {
                return true;
            }
        }
        return false;
    }
    private long stopJumpAt = Long.MIN_VALUE / 2;

    /** Fighting back before a logout: this long at least before the fight may count as over. */
    static final long FIGHT_BACK_NS = 15_000_000_000L;
    private long fightBackUntil;

    /** The first NPC shooting the ship, 0 none. */
    private static int npcFiring(WorldSnapshot w) {
        for (int id : w.hero().attackers()) {
            WorldSnapshot.Ship s = w.ships().get(id);
            if (s != null && s.npc() && s.attackTargetId() == w.hero().id()) {
                return id;
            }
        }
        return 0;
    }

    /**
     * The hull at 80 % or more and not lower than at the first logout press: an NPC shooting the ship (an account on 1-1 after
     * Trinity, 2026-12-02: 25 presses, every one cancelled) does it no harm, so the connection may be closed.
     */
    private boolean unharmed(WorldSnapshot.Hero h) {
        orbit.world.Health hp = h.health();
        return hp.known() && hp.hpMax() > 0 && hp.hp() >= 0.8 * hp.hpMax() && logoutHpStart >= 0
                && hp.hp() >= logoutHpStart;
    }

    private static boolean underNpcFire(WorldSnapshot w) {
        for (int id : w.hero().attackers()) {
            WorldSnapshot.Ship s = w.ships().get(id);
            if (s != null && s.npc() && s.attackTargetId() == w.hero().id()) {
                return true;
            }
        }
        return false;
    }

    /** To the nearest portal (out of the crowd), wait a moment, press logout, keep still until the server ends it. */
    /** @return false when the bot plays on meanwhile (a galaxy gate with no home portal in sight). */
    private boolean stopping(WorldSnapshot w) {
        WorldSnapshot.Hero h = w.hero();
        long now = ctx.now();
        if (loggedOut.getAsBoolean()) {
            state = State.STOPPED;
            show("Logged out: " + stopReason);
            log.info("Logged out of the game");
            return true;
        }
        // straight to the portal and out: the hull is not repaired first, no escape jump on the way
        safety.healOnly();
        // on a Blacklight map no logging out at its portal (NPCs reach it): through it first, out on the other side
        if (!logoutHere && !orbit.config.GateCatalog.instanced(h.mapId()) && orbit.bot.nav.Router.blacklight(h.mapId())) {
            SafePlaces.Place out = wayHome(h);
            if (out == null) {
                out = SafePlaces.outOfBlacklight(w, ctx.maps(), ctx.stats().closedPortals);
            }
            if (out == null) {
                out = SafePlaces.nearest(w, ctx.maps(), ctx.stats().closedPortals, ctx.config().get().safety().oneWayJumps());
            }
            if (out != null && out.portal() != null && out.jumpable()) {
                if (out.distance(h) > out.reach()) {
                    if (ctx.nav().idle() || ctx.nav().destination().x() != out.x()) {
                        ctx.nav().moveTo(out.x(), out.y(), true);
                    }
                    ctx.nav().tick();
                    show("To the portal to " + out.portal().toName() + " — will log out there");
                } else if (w.jumpingTo() == 0 && now - stopJumpAt > 15_000_000_000L) {
                    log.info("Logging out from a BL map — first jumping to {}", out.portal().toName());
                    ctx.nav().stop();
                    ctx.actions().jump();
                    stopJumpAt = now;
                }
                logoutAt = 0;
                return true;
            }
        }
        // in a galaxy gate the game lets nobody log out (jump into the portal to x-1 and log out there, at the base):
        // through the gate's home portal (type 1), out on x-1; the gate is kept
        boolean inGate = orbit.config.GateCatalog.instanced(h.mapId());
        if (inGate) {
            WorldSnapshot.Portal home = w.portals().values().stream()
                    .filter(g -> g.designId() == orbit.config.GateCatalog.HOME_PORTAL)
                    .min(java.util.Comparator.comparingDouble(g -> Math.hypot(g.x() - h.x(), g.y() - h.y()))).orElse(null);
            if (home != null) {
                double d = Math.hypot(home.x() - h.x(), home.y() - h.y());
                if (d > 300 || !w.activatable().containsKey(home.id())) {
                    if (ctx.nav().idle() || ctx.nav().destination().x() != home.x()) {
                        ctx.nav().moveTo(home.x(), home.y(), true);
                    }
                    ctx.nav().tick();
                } else if (w.jumpingTo() == 0 && now - stopJumpAt > 10_000_000_000L) {
                    log.info("Logging out in the gates — first jumping home to x-1, will log out there");
                    ctx.nav().stop();
                    ctx.actions().jump();
                    stopJumpAt = now;
                }
                show("In the gates: to the home portal — will come out on x-1");
                logoutAt = 0;
                return true;
            }
            if (w.jumpingTo() != 0 || now - stopJumpAt < 15_000_000_000L) {
                show("In the gates: jumping home — will come out on x-1");
                logoutAt = 0;
                return true; // the jump home under way: the old map's portals are gone already
            }
            if (!noHomeTold) {
                noHomeTold = true;
                log.info("No home portal in sight in the gates (cannot log out here) — finishing the stage, will leave through it");
            }
            logoutAt = 0;
            return false;
        }
        // a common disconnect logic: the logout only once the escape is over — a player shooting the ship (a battle map:
        // the server cancels the logout under fire) — away from him, through a portal when at one,
        // and the logout only after PLAYER_QUIET_NS without a shot (it used to stand still at the portal pressing it)
        if (underPlayerFire(w)) {
            playerFireAt = now;
        }
        if (now - playerFireAt < PLAYER_QUIET_NS) {
            logoutAt = 0;
            logoutPressedAt = Long.MIN_VALUE / 2;
            logoutPresses = 0;
            logoutHpStart = -1;
            if (flee.tick()) {
                show("Logging out: fleeing from " + flee.threat());
                return true;
            }
            SafePlaces.Place place = SafePlaces.nearest(w, ctx.maps(), ctx.stats().closedPortals,
                    ctx.config().get().safety().oneWayJumps());
            if (place != null && place.portal() != null && place.jumpable() && place.distance(h) <= place.reach()) {
                if (w.jumpingTo() == 0 && now - stopJumpAt > 10_000_000_000L) {
                    log.warn("Logging out, but a player is shooting at me — jumping to {}, will leave there", place.portal().toName());
                    ctx.nav().stop();
                    ctx.actions().jump();
                    stopJumpAt = now;
                }
                show("Logging out: a player is shooting me — jumping");
                return true;
            }
            if (place != null && place.portal() != null) {
                if (ctx.nav().idle() || ctx.nav().destination().x() != place.x()) {
                    ctx.nav().moveTo(place.x(), place.y(), true);
                }
                ctx.nav().tick();
                show("Logging out: a player is shooting me — to the portal to " + place.portal().toName());
                return true;
            }
            show("Logging out: a player is shooting me — waiting until they stop");
            return true;
        }
        // out only at a plain portal or a base (required behaviour): in place (a ship change, a module's own choice
        // as the palladium's on 5-3) only while no gate's, Trinity's or event's portal is near — an account logged out by
        // Trinity's portal on 3-1 and its logout never went through; and while paused (the user steers the ship)
        // … and only on a map without a base (5-3): where there is a base, to it or a plain portal — an account logged in by
        // the gate portals on 3-1 for a ship change, its logout never went through, it closed the connection and came
        // back to the same spot again and again (live 2026-12-06)
        boolean inPlace = logoutHere && (paused || SafePlaces.bases(w).isEmpty() && !specialPortalNear(w))
                || minesStuck(w, now);
        int[] p = inPlace || inGate ? null : logoutPortal(w);
        if (p != null && Math.hypot(p[0] - h.x(), p[1] - h.y()) > Safety.AT_PORTAL) {
            outProgress(w, p, now);
            if (ctx.nav().idle() || ctx.nav().destination().x() != p[0]) {
                ctx.nav().moveTo(p[0], p[1], true);
            }
            ctx.nav().tick();
            logoutAt = 0;
            show("To a portal or base to log out");
            return true;
        }
        ctx.nav().stop();
        if (underNpcFire(w)) {
            if (firedAtSince == 0) {
                firedAtSince = now;
            }
            // standing still to log out by an NPC that shoots: through the portal, out on the other side
            SafePlaces.Place place = SafePlaces.nearest(w, ctx.maps(), ctx.stats().closedPortals,
                    ctx.config().get().safety().oneWayJumps());
            if (now - firedAtSince > FIRED_AT_JUMP_NS && place != null && place.portal() != null && place.jumpable()
                    && place.distance(h) <= place.reach() && w.jumpingTo() == 0 && now - stopJumpAt > 15_000_000_000L) {
                log.warn("Logging out, but I'm being hit at the portal — jumping to {}, will leave there", place.portal().toName());
                ctx.actions().jump();
                stopJumpAt = now;
                firedAtSince = 0;
                logoutAt = 0;
                return true;
            }
            // nowhere to jump: standing still to log out under fire is death (live 2026-11-13 on 3-BL: an Impulse
            // II pack, 82 % → 0 in 17 s) — back to the fight, out once nobody shoots, as long as the wait allows
            if (now - firedAtSince > FIRED_AT_JUMP_NS && module != null && hangarRequest == 0
                    && now - stopAskedAt < FREE_WAIT_NS) {
                log.warn("Logging out, but I'm being hit — fighting back first");
                String reason = stopReason;
                state = State.WORKING;
                firedAtSince = 0;
                logoutAt = 0;
                stopWhenFree = reason;
                stopWhenFreeSince = stopAskedAt;
                // the NPC that shoots is the fight to finish, and the module gets time to take it on: the next tick
                // found the ship not shooting yet and called the fight over — logout, fighting back, logout… for a
                // minute and a half, never shooting back (live 2026-11-17 on 3-1, Streuners)
                stopWhenFreeTarget = npcFiring(w);
                fightBackUntil = now + FIGHT_BACK_NS;
                return true;
            }
        } else {
            firedAtSince = 0;
        }
        if (logoutAt == 0) {
            logoutAt = now + ctx.react(1_000, 3_000);
        }
        // pressed again once its countdown is over and the ship is still in (the server cancels it under fire or when
        // the ship moves; a common wait is 25 s) — not 30 s every time
        if (now >= logoutAt && !h.moving() && now - logoutPressedAt > (logoutSeconds + 8) * 1_000_000_000L) {
            boolean npc = underNpcFire(w);
            if (logoutPresses >= LOGOUT_TRIES && (!npc || unharmed(h))) {
                state = State.STOPPED;
                show("Logged out: " + stopReason);
                log.warn("Logout does not go through ({} times in a row{}) — closing the connection", logoutPresses,
                        npc ? "; NPC is hitting, but the hull is intact" : "");
                return true;
            }
            if (logoutPresses == 0) {
                logoutHpStart = h.health().known() ? h.health().hp() : -1;
            }
            logoutPresses++;
            // the game's countdown: 20 s, 5 s with premium
            logoutSeconds = h.premium() ? 5 : 20;
            log.info("Logging out of the game ({} s)", logoutSeconds);
            ctx.actions().logout();
            logoutPressedAt = now;
        }
        long gone = (now - logoutPressedAt) / 1_000_000_000L;
        show(gone <= logoutSeconds + 10 ? "Logging out in " + Math.max(0, logoutSeconds - gone) + " s" : "Logging out");
        return true;
    }

    private boolean noHomeTold;

    /**
     * The way out blocked by mines: flying to the portal or base to log out, no nearer by {@link #OUT_PROGRESS} for
     * {@link #OUT_STUCK_NS} with mines about — the logout where the ship stands (live 2026-12-09 on 2-3: a field of mines
     * by the way, the ship stood before them for minutes, a mine took 38 % of the hull, the logout came 5 minutes after the
     * stop). Not while an enemy player is in sight or a gate's or an event's portal is near (the logout is refused there).
     */
    static final long OUT_STUCK_NS = 30_000_000_000L;
    static final double OUT_PROGRESS = 300;
    static final double OUT_MINES_NEAR = 2_000;
    private long outStopSeen = Long.MIN_VALUE;
    private double outBest = Double.MAX_VALUE;
    private long outProgressAt;
    private boolean outInPlace;

    /** The flight to the logout point: the nearest it came and when; a new stop starts it again. */
    private void outProgress(WorldSnapshot w, int[] p, long now) {
        if (outStopSeen != stopAskedAt) {
            outStopSeen = stopAskedAt;
            outBest = Double.MAX_VALUE;
            outProgressAt = now;
            outInPlace = false;
        }
        double d = Math.hypot(p[0] - w.hero().x(), p[1] - w.hero().y());
        if (d < outBest - OUT_PROGRESS) {
            outBest = d;
            outProgressAt = now;
        }
    }

    /** The logout goes where the ship stands: the way out blocked by mines (see {@link #OUT_STUCK_NS}). */
    private boolean minesStuck(WorldSnapshot w, long now) {
        if (outStopSeen != stopAskedAt) {
            return false; // this stop's flight not begun yet
        }
        if (outInPlace) {
            return true;
        }
        WorldSnapshot.Hero h = w.hero();
        if (now - outProgressAt < OUT_STUCK_NS || specialPortalNear(w)) {
            return false;
        }
        boolean mines = w.mines().values().stream().anyMatch(m -> Math.hypot(m.x() - h.x(), m.y() - h.y()) <= OUT_MINES_NEAR);
        boolean enemy = w.ships().values().stream().anyMatch(s -> s.kind() == WorldSnapshot.ShipKind.PLAYER
                && s.id() != h.id() && Flee.enemy(s, h) && s.distanceTo(h.x(), h.y()) <= 2_000);
        if (!mines || enemy) {
            return false;
        }
        outInPlace = true;
        log.warn("Logging out: the way to the portal is blocked by mines ({} s no nearer, {} mines within {}) — logging out here",
                (now - outProgressAt) / 1_000_000_000L, w.mines().values().stream()
                        .filter(m -> Math.hypot(m.x() - h.x(), m.y() - h.y()) <= OUT_MINES_NEAR).count(), (int) OUT_MINES_NEAR);
        ctx.nav().stop();
        return true;
    }

    /**
     * The leveling mode's refit and ship change wait for an ordinary map ({@code normal} in maps-config: x-1…x-8), out at its
     * portal or base the usual way — never in a gate or another instance (live 2026-11-26 on int1: an account jumped into the
     * starter gate and the refit's logout began there, cancelled again and again).
     */
    private boolean plainMap(WorldSnapshot w) {
        int map = w.hero().mapId();
        // the companies' x-8 are plain maps too, the maps-config just gives them no type (live 2026-11-26: an account farmed
        // 1-8 for hours, its re-login for the gear waited all that time)
        String name = ctx.maps().info(map).name();
        boolean x8 = name.matches("[123]-8");
        return ("normal".equals(ctx.maps().info(map).type()) || x8) && !orbit.config.GateCatalog.instanced(map);
    }

    private void fail(String why) {
        log.error("Bot stopped: {}", why);
        state = State.FAILED;
        stopReason = why;
        ctx.nav().stop();
        show("Stopped: " + why);
    }

    private void show(String s) {
        status = s;
        if (!s.equals(lastStatus)) {
            lastStatus = s;
            statusSink.accept(s);
        }
    }
}
