package orbit.bot.mod;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import orbit.bot.run.BotContext;
import orbit.bot.run.BotModule;
import orbit.config.BotConfig;
import orbit.config.GateCatalog;
import orbit.world.WorldSnapshot;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Galaxy gates (docs/GALAXY-GATES.md; modelled on common gate routines, first ABG, Zeta, Kappa, Trinity). Out of a
 * gate, on the company's x-1: the builder's state (as the client's window,
 * {@code ggBuilder}), the first gate of the list with lives enough — placed when its parts are all there, spun for when
 * {@code build} — and its portal ({@link GateCatalog.Gate#portal}) jumped into. In a gate: the NPCs (the config's rules,
 * else the catalog's), the boxes between waves, else the map's centre; a portal of the gate (the next stage of ABG, ζ1 → ζ2
 * → ζ3) once nothing is left to fight; the gate completed — out by its home portal, else a new login (a common approach).
 * Trinity Trials is entered by its window's request, no portal. Fiesta (docs/FIESTA.md) by its window at portal 303 on x-1,
 * for Galaxy Coupons, at the level the coupons pay.
 *
 * <p>Settings ({@code modules.gate}): {@code gates} — the order, each {@code "alpha"} or {@code {gate, on, minLives}};
 * {@code build}, {@code spinAmount}, {@code multiplier}, {@code energyOnly}, {@code keepUridium}, {@code place};
 * {@code boxRadius}; {@code trinityAttribute} (1 Hellfire, 2 Genome), {@code trinityDifficulty} (1–5, 0 = the highest open);
 * {@code fiestaLevel} (1–5, 0 = the highest the coupons pay), {@code fiestaReserve} (coupons kept), {@code fiestaNext}
 * (after a cleared level the next one), {@code fiestaClaim} (the activity rewards claimed), {@code fiestaBuy} (coupons bought a day, {@code BuyWatch}).
 */
public final class GateModule implements BotModule {

    private static final Logger log = LoggerFactory.getLogger(GateModule.class);

    /** The builder's state is asked again after this out of a gate. */
    static final long INFO_MS = 120_000;
    /** The builder window closes this long after its last call. */
    static final long WINDOW_MS = 4_000;
    /**
     * A placed gate whose portal is not seen on x-1 this long: a new login (a common builder does so); each next
     * login for the same gate waits twice as long, up to {@link #PORTAL_WAIT_MAX_MS} (live 2026-11-22 on int1: after
     * a death in ζ's last stage the builder said «3 lives» for 11 minutes with no portal, 22 logins 30 s apart).
     */
    static final long PORTAL_WAIT_MS = 30_000;
    static final long PORTAL_WAIT_MAX_MS = 300_000;
    /** Nothing to fight or pick up this long before a gate's portal is taken. */
    static final long QUIET_MS = 3_000;
    /** A completed gate with no portal home this long: a new login. */
    static final long OUT_WAIT_MS = 20_000;
    static final long TRINITY_ENTER_MS = 15_000;
    /** Fiesta (a reference module's timings): the window counts this long, it is answered this long after it came. */
    static final long FIESTA_WINDOW_MS = 30_000;
    static final long FIESTA_ENTER_DELAY_MS = 1_500;
    /** Fiesta: the activity points asked this often while the event is seen; a claim at most this often. */
    static final long FIESTA_POINTS_MS = 60_000;
    static final long FIESTA_CLAIM_MS = 10_000;
    /** The jump is pressed this close to a portal (the server offers it up to ~500). */
    static final double JUMP_RANGE = 450;
    /** The escort's portal of the same type as ζ's stands at the centre of the base maps. */
    static final double CENTER_PORTAL = 1_500;
    /** A gate that could not be placed or entered is left this long. */
    static final long SKIP_MS = 5 * 60_000L;

    private final BotContext ctx;
    /** The module's own view of the context: the config with the catalog's rules for gate NPCs it does not list. */
    private final BotContext gctx;
    private final Attacker attacker;
    private final BoxPicker boxes;
    private final GateKamikaze kamikaze;
    /** The Eternal Blacklight gate's part (docs/EBG.md). */
    private final EternalGate eternal;
    /** The Zeta chromin farmer (docs/GALAXY-GATES.md §12). */
    private final ZetaChromin chromin;
    /** Out of EBG: the map the module wants (0 = where the ship is). */
    private int ebgWanted;
    private volatile Runnable refresh;
    private String status = "";
    private String told = "";

    private long infoAskedAt = Long.MIN_VALUE / 2;
    /** The builder's state wanted at once (after a refused spin). */
    private boolean infoNow;
    private long windowUntil;
    private boolean windowOpen;
    private long spinAt;
    private long spinAskedAt = Long.MIN_VALUE / 2;
    private long placeAskedAt = Long.MIN_VALUE / 2;
    private final Map<String, Long> skipUntil = new HashMap<>();
    private long pressAt;
    private long pressedAt = Long.MIN_VALUE / 2;
    private int placedPortalFor;
    private long placedAt;
    /** New logins made for {@link #placedPortalFor}'s missing portal. */
    private int portalLogins;
    private long trinityEnterAt = Long.MIN_VALUE / 2;

    /** The gate the ship is in (its key), when it came in, and since when nothing is left to do there. */
    private String inGate;
    private long enteredAt;
    private long quietSince;
    private long completedSeen;
    private int lastWave = -1;

    private BotConfig cachedBase;
    private java.util.Set<String> cachedNames = java.util.Set.of();
    private int cachedMap;
    private BotConfig cached;

    @Override
    public String stopRequest() {
        return eternal.stopRequest();
    }

    /** The gates of the list are EBG (it is played alone: its own way in, its runs). */
    boolean eternalMode() {
        return entries(settings()).stream().anyMatch(en -> "eternal".equals(en.gate().key()));
    }

    private JsonNode ebg() {
        return eternal.settings(settings());
    }

    public GateModule(BotContext ctx) {
        this.ctx = ctx;
        this.gctx = new BotContext(ctx.world(), this::config, ctx.actions(), ctx.nav(), ctx.traveler(), ctx.maps(),
                ctx.random(), ctx.clock(), ctx.repair(), ctx.ship(), ctx.dataDir(), ctx.stats(), ctx.ships());
        this.attacker = new Attacker(gctx);
        this.boxes = new BoxPicker(gctx);
        this.kamikaze = new GateKamikaze(gctx);
        this.eternal = new EternalGate(gctx);
        this.chromin = new ZetaChromin(gctx);
    }

    @Override
    public void useRefresh(Runnable refresh) {
        this.refresh = refresh;
    }

    @Override
    public String status() {
        return status;
    }

    /** In a gate — its map (no travel); else the company's x-1, where the gates' portals stand. */
    @Override
    public int workingMap() {
        WorldSnapshot.Hero h = ctx.world().get().hero();
        if (GateCatalog.byMap(h.mapId()) != null) {
            return h.mapId();
        }
        if (eternalMode()) {
            return ebgWanted != 0 ? ebgWanted : h.mapId(); // EBG: the BL map, or stay (lasers, crafting, over)
        }
        int x = trinityOnly(settings()) ? trinityMap(settings()) : 1;
        orbit.world.maps.MapCatalog.MapInfo home = h.factionId() > 0 ? ctx.maps().byName(h.factionId() + "-" + x) : null;
        return home != null ? home.id() : 0;
    }

    /**
     * Only event gates on the list (Trinity, Fiesta): no builder, so no visit to the base — straight to the event's
     * portal on x-1 (Trinity alone: where {@link #trinityMap} says).
     */
    boolean eventOnly(JsonNode s) {
        List<Entry> list = entries(s);
        return !list.isEmpty() && list.stream().allMatch(e -> e.gate().builderId() == 0
                && ("trinity".equals(e.gate().key()) || GateCatalog.FIESTA.equals(e.gate().key())));
    }

    /** The list has Fiesta on it. */
    boolean fiestaListed(JsonNode s) {
        return entries(s).stream().anyMatch(e -> GateCatalog.FIESTA.equals(e.gate().key()));
    }

    /** Only Trinity Trials on the list: no portal to fly to, its window is asked where {@link #trinityMap} says. */
    boolean trinityOnly(JsonNode s) {
        List<Entry> list = entries(s);
        return !list.isEmpty() && list.stream().allMatch(e -> e.gate().builderId() == 0 && "trinity".equals(e.gate().key()));
    }

    /**
     * The company map Trinity's window is asked on, {@code trinityMap} 1 or 8 X-8;|(a reference {@code jumpingMap} X-1|X-8;|X-8; the
     * gate is on both); 1 when not set: the client by hand had the window at the base of 2-1 (ru1, 2026-11-28).
     */
    static int trinityMap(JsonNode s) {
        return s.path("trinityMap").asInt(1) == 8 ? 8 : 1;
    }

    @Override
    public boolean busy() {
        return attacker.targetId() != 0;
    }

    /** No planned new login on a gate's map (as the reference behaviour: no refresh while on a gate's map). */
    @Override
    public boolean calm() {
        return !busy() && GateCatalog.byMap(ctx.world().get().hero().mapId()) == null;
    }

    @Override
    public double targetHp() {
        WorldSnapshot.Ship t = ctx.world().get().ships().get(attacker.targetId());
        return t != null && t.health().known() ? t.health().hpPercent() : -1;
    }

    @Override
    public int fightTarget() {
        return attacker.targetId();
    }

    @Override
    public void pause() {
        if (repairedHere) {
            repairedHere = false; // the gate's repair goes on round the target: the fight kept
            return;
        }
        attacker.clear();
        boxes.clear();
    }

    private boolean repairedHere;

    /**
     * The repair in a gate (the reference repair handling): the kamikaze first, then round the nearest target at 2 000
     * in the repair mode, shooting on; nothing about — the ship stays.
     */
    @Override
    public boolean repairTick() {
        WorldSnapshot w = ctx.world().get();
        GateCatalog.Gate g = GateCatalog.byMap(w.hero().mapId());
        if (g == null || inGate == null) {
            return false;
        }
        if (eternal.suiciding()) {
            status = "Eternal gate: waiting to die (brake)";
            return true; // no repair: the ship is to be destroyed
        }
        if (chromin.suiciding()) {
            status = "Gates " + g.name() + ": chromin farm — waiting to die";
            return true; // no repair: the ship is to be destroyed
        }
        repairedHere = true;
        BotConfig c = config();
        gateStyle(g, w);
        if (kamikaze.tick(settings(), c, w, attacker)) {
            status = "Gates " + g.name() + ": repair, kamikaze";
            return true;
        }
        WorldSnapshot.Ship t = pick(c, w, true);
        if (t != null) {
            attacker.target(t);
            attacker.repairCircle(ctx.config().get().safety().repairMode());
            attacker.tick(true);
            status = "Gates " + g.name() + ": repair — circling around " + t.name() + " at 2000";
        } else {
            ctx.nav().stop();
            status = "Gates " + g.name() + ": repair on the spot";
        }
        return true;
    }

    /** The gate's centre: the reference gate centre (10 000, 6 000), not the map's middle (GG β is 21 000 × 13 160). */
    private static double[] centre(WorldSnapshot w) {
        return new double[] {10_000, 6_000};
    }

    /**
     * The gate's own moves (reference gate settings, 2026-12-03): {@code follow {on, radius, npcs}} — the named NPCs get
     * {@link BotConfig.NpcFlag#FOLLOW}, {@code noCorner {on, margin, npcs}} — {@link BotConfig.NpcFlag#NO_CORNER}; names as
     * the gate's bare names ({@code uberkristallon}, {@code attend ix}); an optional {@code gates} list (keys as
     * {@code gamma}) keeps a list to those gates only (a reference ABG profile follows in γ alone). Off or missing — nothing.
     */
    static java.util.Set<String> moveFlags(JsonNode s, String bare) {
        return moveFlags(s, bare, null);
    }

    static java.util.Set<String> moveFlags(JsonNode s, String bare, String gateKey) {
        java.util.Set<String> out = new java.util.HashSet<>();
        if (bare == null) {
            return out;
        }
        if (listed(s.path("follow"), bare, gateKey)) {
            out.add(BotConfig.NpcFlag.FOLLOW.name());
        }
        if (listed(s.path("noCorner"), bare, gateKey)) {
            out.add(BotConfig.NpcFlag.NO_CORNER.name());
        }
        return out;
    }

    private static boolean listed(JsonNode n, String bare, String gateKey) {
        if (!n.path("on").asBoolean(false)) {
            return false;
        }
        if (n.path("gates").isArray() && !n.path("gates").isEmpty()) {
            boolean in = false;
            for (JsonNode g : n.path("gates")) {
                in |= g.asText("").equalsIgnoreCase(gateKey == null ? "" : gateKey);
            }
            if (!in) {
                return false;
            }
        }
        for (JsonNode x : n.path("npcs")) {
            if (bare.equals(x.asText("").toLowerCase(java.util.Locale.ROOT))) {
                return true;
            }
        }
        return false;
    }

    /** The settings of the gate's own moves for the attacker: the follow radius, the corner's margin, the pull to the centre. */
    private void gateMoves(JsonNode s) {
        JsonNode f = s.path("follow");
        JsonNode nc = s.path("noCorner");
        attacker.gateMoves(f.path("on").asBoolean(false) ? f.path("radius").asDouble(450) : 0,
                nc.path("on").asBoolean(false) ? nc.path("margin").asDouble(1_500) : 0,
                s.path("dragToCentre").asBoolean(false));
    }

    /**
     * The gate's way of fighting (the reference gate handling): round the centre with the approach to centre; the generic gates (κ, λ,
     * Kronos) has it off — no tolerance reached, no far target skipped.
     */
    private void gateStyle(GateCatalog.Gate g, WorldSnapshot w) {
        attacker.gateStyle(centre(w), GateCatalog.genericGate(g) ? Double.POSITIVE_INFINITY : Attacker.CENTER_ON);
        gateMoves(settings());
        attacker.fastStyle(fast(g));
        attacker.forceLaser("trinity".equals(g.key()) ? trinityLaserNow(w) : null);
    }

    /** The difficulty entered on this Trinity run ({@code 0}: not seen — after a restart in the arena, worked out again). */
    private int trinityDiff;
    private String trinityLaserTold;

    /** The laser ammunition Trinity's arena takes now by the run's difficulty and the config ({@link #trinityLaser}). */
    private String trinityLaserNow(WorldSnapshot w) {
        JsonNode s = settings();
        int have = prometheus();
        int diff = trinityDiff > 0 ? trinityDiff
                : trinityDifficulty(trinityWanted(s, have), w.gates().trinity().openDifficulty());
        String l = trinityLaser(s, diff, have);
        if (!java.util.Objects.equals(l, trinityLaserTold)) {
            trinityLaserTold = l;
            if (l != null) {
                log.info("Trinity: difficulty {} — firing only {}", diff, orbit.config.ItemCatalog.label(l));
            }
        }
        return l;
    }

    /** Prometheus lasers of the ship as the leveling watch saw them ({@code -1} unknown). */
    private int prometheus() {
        return ctx.stats() == null ? -1 : ctx.stats().prometheus;
    }

    /**
     * Trinity's easy way ({@code trinityEasyUntil {prometheus, laser}}, the starters' config): fewer Prometheus lasers than
     * that (or not known yet) — difficulty 1 and only its laser ammunition.
     */
    public static boolean trinityEasy(JsonNode s, int prometheus) {
        JsonNode u = s.path("trinityEasyUntil");
        return u.isObject() && prometheus < u.path("prometheus").asInt(0);
    }

    /** The difficulty the config wants: 1 on the easy way, else {@code trinityDifficulty} (0 = the highest open). */
    public static int trinityWanted(JsonNode s, int prometheus) {
        return trinityEasy(s, prometheus) ? 1 : s.path("trinityDifficulty").asInt(1);
    }

    /**
     * The laser ammunition every NPC of the arena gets, whatever the NPC table says: the easy way's, else
     * {@code trinityHardLaser} from difficulty {@code trinityHardFrom} (2) up; {@code null} — the config's as for any fight.
     */
    public static String trinityLaser(JsonNode s, int difficulty, int prometheus) {
        if (trinityEasy(s, prometheus)) {
            String l = s.path("trinityEasyUntil").path("laser").asText("");
            return l.isEmpty() ? null : l;
        }
        String hard = s.path("trinityHardLaser").asText("");
        return !hard.isEmpty() && difficulty >= s.path("trinityHardFrom").asInt(2) ? hard : null;
    }

    /**
     * The fast way (a common fast gate routine, docs/GALAXY-GATES.md §15) for this gate: ticked in the config; not EBG and
     * not Trinity, they keep their own ways. {@code null} — the gate module as before.
     */
    GateFast fast(GateCatalog.Gate g) {
        if (g == null || "eternal".equals(g.key()) || "trinity".equals(g.key()) || GateCatalog.FIESTA.equals(g.key())) {
            return null;
        }
        GateFast f = GateFast.of(settings());
        return f.enabled() ? f : null;
    }

    /**
     * The fast way's hard lock: a target at or below {@code hardLock} HP, or flagged PRIORITY_KILL and hurt at all (not
     * while repairing), is kept till it dies; NO_RUSH never.
     */
    public static boolean hardLocked(GateFast f, BotConfig.NpcRule r, WorldSnapshot.Ship s, boolean repairing) {
        if (r != null && r.has(BotConfig.NpcFlag.NO_RUSH) || !s.health().known()) {
            return false;
        }
        double hp = s.health().hpPercent();
        if (r != null && r.has(BotConfig.NpcFlag.PRIORITY_KILL) && !repairing && hp < 1) {
            return true;
        }
        return f.hardLock() > 0 && hp <= f.hardLock();
    }

    /** The fast way's switch cooldown: the last target switch (its id, when). */
    private int pickedId;
    private long switchedAt;

    /** The generic gates' settings (the config section below): {@code npcRadius} 560, {@code killAllNpcs}, {@code jumpToNextMap},
     *  {@code moveToCenter} — the reference defaults 560, on, off, off. */
    private JsonNode genericGateSettings() {
        return settings().path("anyGate"); // neutral-ok: the saved config key
    }

    /** In ζ: the target a Devourer below 25 %, not flagged IGNORE_BOXES — the boxes picked up meanwhile. */
    static boolean devourerBoxes(BotConfig c, WorldSnapshot.Ship t, int mapId) {
        return ZetaChromin.DEVOURER.equals(GateCatalog.gateNpc(t.name())) && t.health().known()
                && t.health().hpPercent() < 0.25
                && !Targets.rule(c, t, mapId).flags().contains(BotConfig.NpcFlag.IGNORE_BOXES.name());
    }

    /**
     * The reference kill rule: an NPC behind its invincibility shield (NPC_ISH / ISH) is not shot
     * while any NPC on the map is without one; when all wear it, it is shot as before.
     */
    static boolean shieldedWhileOthers(WorldSnapshot w, WorldSnapshot.Ship s) {
        return s.invincible() && w.ships().values().stream().anyMatch(n -> n.npc() && !n.invincible());
    }

    /** The collect radius from a reference profile: boxes this close are taken in a fight. */
    static final double FIGHT_BOX_RADIUS = 400;

    /** A box within {@code near} of the ship lies inside the target's radius (the reference behaviour leaves it for later). */
    private static boolean boxNearTarget(WorldSnapshot w, WorldSnapshot.Ship t, double radius, double near) {
        WorldSnapshot.Hero h = w.hero();
        return w.collectables().values().stream().filter(b -> Math.hypot(b.x() - h.x(), b.y() - h.y()) <= near)
                .anyMatch(b -> Math.hypot(b.x() - t.x(), b.y() - t.y()) < radius);
    }

    /** The target switch offset: the one being shot is kept unless another is this much nearer. */
    static final double SWITCH_OFFSET = 100;
    /** The lasers reach this far: a target within it is not swapped for a nearer one. */
    static final double LASER_REACH = 650;
    /** Our pick-to-lock time (the select waits 0.3–0.9 s, the server's answer after it). */
    static final long LOCK_MS = 2_000;

    /**
     * The closest NPC rule: the best by priority, distance, HP; the current one kept while it is the best, or
     * shot at and not {@link #SWITCH_OFFSET} farther than the best — unless it is a far one to skip.
     */
    private WorldSnapshot.Ship pick(BotConfig c, WorldSnapshot w, boolean repairing) {
        WorldSnapshot.Ship t = pickTarget(c, w, repairing);
        if (t != null && t.id() != pickedId) {
            pickedId = t.id();
            switchedAt = ctx.now();
        }
        return t;
    }

    private WorldSnapshot.Ship pickTarget(BotConfig c, WorldSnapshot w, boolean repairing) {
        WorldSnapshot.Hero h = w.hero();
        GateCatalog.Gate here = GateCatalog.byMap(h.mapId());
        JsonNode gs = settings();
        boolean farm = chromin.farming(gs, here, w);
        List<WorldSnapshot.Ship> all = w.ships().values().stream()
                .filter(s -> Targets.attackable(c, s, h.mapId()) && !Targets.taken(c, w, s) && !attacker.gaveUp(s.id()))
                .filter(s -> !farm || !chromin.held(gs, s)) // the chromin farmer keeps the Devourer alive
                .filter(s -> !shieldedWhileOthers(w, s))
                .toList();
        GateFast fast = fast(here);
        if (fast != null && !all.isEmpty()) {
            // A corner abort: NPCs by the top-left or bottom-right corner left while others are outside it
            orbit.world.maps.MapCatalog.MapInfo m = ctx.maps().info(h.mapId());
            List<WorldSnapshot.Ship> open = all.stream()
                    .filter(s -> !fast.inCorner(s.x(), s.y(), m.width(), m.height())).toList();
            if (!open.isEmpty()) {
                all = open;
            }
            WorldSnapshot.Ship cur = w.ships().get(attacker.targetId());
            if (cur != null && all.contains(cur)) {
                // A hard lock (and «priority kill»): the target kept till it dies
                if (hardLocked(fast, Targets.rule(c, cur, h.mapId()), cur, repairing)) {
                    return cur;
                }
                // a target switch cooldown
                if (fast.switchCooldownMs() > 0 && ms(ctx.now() - switchedAt) < fast.switchCooldownMs()) {
                    return cur;
                }
            }
        }
        WorldSnapshot.Ship best = all.stream().min(java.util.Comparator
                        .<WorldSnapshot.Ship>comparingInt(s -> Targets.rule(c, s, h.mapId()).priority())
                        .thenComparingDouble(s -> s.distanceTo(h.x(), h.y()))
                        .thenComparingDouble(s -> s.health().known() ? s.health().hpPercent() : 1))
                .orElse(null);
        WorldSnapshot.Ship cur = w.ships().get(attacker.targetId());
        if (cur == null || !all.contains(cur) || best == null || cur.id() == best.id()) {
            return cur != null && all.contains(cur) ? cur : best;
        }
        boolean ebgGate = here != null && "eternal".equals(here.key());
        // generic gates (κ): far targets are not skipped
        if (ebgGate ? skipFar(cur, all, h, eternal.centre(), eternal.tolerance())
                : !GateCatalog.genericGate(here) && skipFar(cur, all, h, centre(w))) {
            return best;
        }
        // The common attack check: it locks and fires in the same tick; ours takes a second or more from the pick to the
        // first shot, so the lock counts (live 2026-11-15, GG β: two Sibelonits 20 apart swapped every 3 s, no
        // shot fired)
        boolean onIt = h.attackTargetId() == cur.id() || h.selectedId() == cur.id() || attacker.shooting()
                || attacker.targetAgeMs() < LOCK_MS;
        // and one within the laser's reach is kept: Kristallons round the ship at 250–700 made the nearest change by
        // over 100 every second (live 2026-11-15, GG β: seven switches in 6 s, each hit for 10–20 %)
        double curD = cur.distanceTo(h.x(), h.y());
        if (onIt && (curD < best.distanceTo(h.x(), h.y()) + SWITCH_OFFSET || curD <= LASER_REACH)) {
            return cur;
        }
        return best;
    }

    /**
     * The far target skip: the target over 4 000 from the centre, farther than the ship, at most 25 % HP, while
     * a healthier one (over 30 %) stands 800 nearer the centre in the same quarter.
     */
    public static boolean skipFar(WorldSnapshot.Ship cur, List<WorldSnapshot.Ship> all, WorldSnapshot.Hero h, double[] c) {
        return skipFar(cur, all, h, c, 4_000);
    }

    /** With the gate's tolerance (EBG's Uber Kristallon wave: 1 500). */
    public static boolean skipFar(WorldSnapshot.Ship cur, List<WorldSnapshot.Ship> all, WorldSnapshot.Hero h, double[] c,
                                  double tolerance) {
        double curC = Math.hypot(cur.x() - c[0], cur.y() - c[1]);
        if (curC <= tolerance || curC <= Math.hypot(h.x() - c[0], h.y() - c[1])
                || !cur.health().known() || cur.health().hpPercent() > 0.25) {
            return false;
        }
        for (WorldSnapshot.Ship n : all) {
            if (n.id() != cur.id() && n.health().known() && n.health().hpPercent() > 0.3
                    && Math.hypot(n.x() - c[0], n.y() - c[1]) < curC - 800
                    && Math.signum(n.x() - c[0]) == Math.signum(cur.x() - c[0])
                    && Math.signum(n.y() - c[1]) == Math.signum(cur.y() - c[1])) {
                return true;
            }
        }
        return false;
    }

    /**
     * The pet in HP Link (the reference «useHpLink» with «hpLinkMinPercent» 75 and the NPC option «HP Link» on β/γ
     * Kristallon): while an NPC flagged so is fought, or the hull is below {@code hpLinkBelow} % in a gate.
     */
    @Override
    public int petGear() {
        int link = orbit.protocol.gen.PetGearTypeModule.PETGEARTYPE_HP_LINK;
        if (eternal.suiciding() || chromin.suiciding()) {
            return orbit.protocol.gen.PetGearTypeModule.PETGEARTYPE_PASSIVE; // the reference behaviour: the pet passive
        }
        if (kamikaze.gear() >= 0) {
            return kamikaze.gear(); // gathering: passive; the blast: kamikaze
        }
        if (attacker.fighting(BotConfig.NpcFlag.HP_LINK)) {
            return link;
        }
        WorldSnapshot.Hero h = ctx.world().get().hero();
        double below = num(settings(), "hpLinkBelow", 0) / 100.0;
        double hp = h.health().hpPercent();
        return below > 0 && hp >= 0 && hp < below && GateCatalog.byMap(h.mapId()) != null ? link : -1;
    }

    /**
     * The config as the module fights by: on a gate's map the gate NPCs in sight the config does not list get the
     * catalog's rule (the radius of the reference profiles, to be killed). The config's own rules come first.
     */
    public BotConfig config() {
        BotConfig base = ctx.config().get();
        WorldSnapshot w = ctx.world().get();
        int map = w.hero().mapId();
        GateCatalog.Gate gate = GateCatalog.byMap(map);
        if (gate == null) {
            return base;
        }
        java.util.Set<String> names = new java.util.TreeSet<>();
        for (WorldSnapshot.Ship s : w.ships().values()) {
            if (s.npc() && s.name() != null && base.npc(s.name()) == null && GateCatalog.gateNpc(s.name()) != null) {
                names.add(s.name());
            }
        }
        boolean end = endGate(gate, w);
        // EBG's leech from a wave on: the rules again once that wave is reached
        int band = "eternal".equals(gate.key()) ? eternal.wave(w) / 10 : 0;
        synchronized (this) {
            if (base == cachedBase && map == cachedMap && names.equals(cachedNames) && end == cachedEnd
                    && band == cachedBand) {
                return cached;
            }
            JsonNode s = base.modules().getOrDefault(BotConfig.Module.GALAXY_GATE.key(),
                    com.fasterxml.jackson.databind.node.MissingNode.getInstance());
            BotConfig.ShipMode endMode = end ? endMode(s, base) : null;
            Map<String, BotConfig.NpcRule> npcs = new java.util.LinkedHashMap<>(base.npcs());
            boolean any = GateCatalog.genericGate(gate);
            JsonNode ag = s.path("anyGate"); // neutral-ok: the saved config key
            for (String n : names) {
                if (any && !ag.path("killAllNpcs").asBoolean(true)) {
                    break; // the generic gates' killAllNpcs off: only the config's own rules (the default decision)
                }
                BotConfig.NpcRule r = GateCatalog.defaultRule(gate, n);
                if (any) {
                    // the generic gates' target radius: one radius for all its NPCs
                    r = new BotConfig.NpcRule(ag.path("npcRadius").asInt(560), r.priority(), r.kill(), r.flags(), r.maps(),
                            r.ammo(), r.sab(), r.rocket(), r.launcher(), r.move(), r.formation());
                }
                if ("eternal".equals(gate.key())) {
                    java.util.Set<String> f = new java.util.HashSet<>(r.flags());
                    f.addAll(eternal.abilityFlags(eternal.settings(s), GateCatalog.gateNpc(n), eternal.wave(w)));
                    r = new BotConfig.NpcRule(r.radius(), r.priority(), r.kill(), f, r.maps(), r.ammo(), r.sab(),
                            r.rocket(), r.launcher(), r.move(), r.formation());
                }
                java.util.Set<String> mf = moveFlags(s, GateCatalog.gateNpc(n), gate.key());
                if (!mf.isEmpty()) {
                    java.util.Set<String> f = new java.util.HashSet<>(r.flags());
                    f.addAll(mf);
                    r = new BotConfig.NpcRule(r.radius(), r.priority(), r.kill(), f, r.maps(), r.ammo(), r.sab(),
                            r.rocket(), r.launcher(), r.move(), r.formation());
                }
                // the NPC's formation (a reference gate profile: Wheel on Streuner, Lordakia, Saimon, Drill on
                // Kristallin) — not on the last stage, the end mode's formation is the one then
                String f = s.path("npcFormations").path(GateCatalog.gateNpc(n)).asText("");
                if (!f.isBlank() && endMode == null) {
                    r = new BotConfig.NpcRule(r.radius(), r.priority(), r.kill(), r.flags(), r.maps(), r.ammo(), r.sab(),
                            r.rocket(), r.launcher(), r.move(), f);
                }
                // the NPC's ammunition (reference ABG profiles: key 3 on Kristallin, Kristallon, Protegit; or RSB on them) —
                // only while the item bar has enough of it, else the config's
                String a = s.path("npcAmmo").path(GateCatalog.gateNpc(n)).asText("");
                WorldSnapshot.Item stock = a.isBlank() ? null : w.items().get(a);
                if (stock != null && stock.counter() >= s.path("npcAmmoMin").asInt(1_000)) {
                    r = new BotConfig.NpcRule(r.radius(), r.priority(), r.kill(), r.flags(), r.maps(), a, r.sab(),
                            r.rocket(), r.launcher(), r.move(), r.formation());
                }
                npcs.put(n, r);
            }
            BotConfig c = base.withNpcs(npcs);
            BotConfig.General g = c.general();
            // in a gate the NPCs are flown to in the fight's mode, not the run's (live 2026-11-15: config 2 and
            // Ring at each stage's start, 16 switches a gate, by the config's «travel in the run mode»)
            BotConfig.ShipMode fight = endMode != null ? endMode : g.offensive();
            boolean inFightMode = s.path("fightModeInGate").asBoolean(true);
            c = c.withGeneral(new BotConfig.General(g.workingMap(), fight, inFightMode ? fight : g.roam(), g.run(),
                    g.runFromEnemies(), g.runFromEnemiesInSight(), g.rememberEnemiesSec(), g.roamSequential(),
                    g.onlyKillPreferred(), !inFightMode && g.runModeTravel(), !inFightMode && g.runModeChase(),
                    g.avoidMines(), g.baseRadius()));
            if (end && !cachedEnd) {
                log.info("Gates {}: last stage — {}", gate.name(), ItemCatalogLabel.of(fight));
            }
            cached = c;
            cachedBase = base;
            cachedMap = map;
            cachedNames = names;
            cachedEnd = end;
            cachedBand = band;
            return cached;
        }
    }

    private boolean cachedEnd;
    private int cachedBand;

    /**
     * The last stage of a gate (its last {@code endGateWaves}, 4: ABG's last four of 40) — a common END_GATE_MODE,
     * a reference {@code useEndGateConfig}: the configuration and formation for it, when set.
     */
    private boolean endGate(GateCatalog.Gate gate, WorldSnapshot w) {
        JsonNode s = settings();
        if (!s.path("useEndGateConfig").asBoolean(false) || gate.builderId() == 0 || gate.waves() <= 0) {
            return false;
        }
        boolean here = gate.key().equals(inGate);
        if (endHeld && here) {
            return true; // once begun, the end lasts till the gate is left
        }
        WorldSnapshot.Gate st = w.gates().gate(gate.builderId());
        int last = Math.max(1, s.path("endGateWaves").asInt(4));
        int from = gate.waves() - last + 1;
        // the server tells the wave once a stage, the last one done (live 2026-11-15: wave 36 while α37–α40
        // were fought): that one done means the last stage; the NPCs' own numbers tell it at once
        boolean end = st != null && st.wave() >= from - 1
                || w.ships().values().stream().anyMatch(sh -> sh.npc() && GateCatalog.gateWave(sh.name()) >= from);
        if (end && here) {
            endHeld = true;
        }
        return end;
    }

    /**
     * The end of the gate begun in this entry: its mode held (ShipSetup.hold) through the waits between the waves, the
     * repair and the kamikaze till the server sends the ship out — before, the waits' run mode put the formation back
     * at once.
     */
    private boolean endHeld;
    private BotConfig.ShipMode heldMode;

    /** The end of a gate's mode: {@code endGateConfig} (2) and {@code endGateFormation} (Veteran; the ship lacks it — the formation stays). */
    private static BotConfig.ShipMode endMode(JsonNode s, BotConfig base) {
        int config = s.path("endGateConfig").asInt(2);
        String f = s.path("endGateFormation").asText("drone_formation_f-3d-vt");
        return new BotConfig.ShipMode(config, f.isBlank() ? base.general().offensive().formation() : f);
    }

    /** A mode said for the log. */
    private static final class ItemCatalogLabel {
        static String of(BotConfig.ShipMode m) {
            return "configuration " + m.config() + (m.formation() != null ? ", " + orbit.config.ItemCatalog.label(m.formation()) : "");
        }
    }

    private JsonNode settings() {
        JsonNode s = ctx.config().get().modules().get(BotConfig.Module.GALAXY_GATE.key());
        return s != null ? s : com.fasterxml.jackson.databind.node.MissingNode.getInstance();
    }

    /** One gate of the list: which, whether on, the lives it needs to be entered. */
    record Entry(GateCatalog.Gate gate, int minLives) {
    }

    /**
     * The list's gates in order: {@code gates} (names or {@code {gate, on, minLives}}); none — the common {@code gateId}
     * (a map id, as the import keeps it); else α, β, γ.
     */
    List<Entry> entries(JsonNode s) {
        List<Entry> out = new ArrayList<>();
        JsonNode list = s.path("gates");
        if (list.isArray()) {
            for (JsonNode e : list) {
                String key = e.isTextual() ? e.asText() : e.path("gate").asText("");
                GateCatalog.Gate g = GateCatalog.byKey(key);
                if (g != null && (e.isTextual() || e.path("on").asBoolean(true))) {
                    out.add(new Entry(g, e.isTextual() ? 1 : Math.max(1, e.path("minLives").asInt(1))));
                }
            }
            return out;
        }
        int id = s.path("gateId").asInt(0);
        GateCatalog.Gate g = id != 0 ? (GateCatalog.byMap(id) != null ? GateCatalog.byMap(id) : GateCatalog.byBuilderId(id)) : null;
        if (g != null) {
            return List.of(new Entry(g, 1));
        }
        return List.of(new Entry(GateCatalog.byKey("alpha"), 1), new Entry(GateCatalog.byKey("beta"), 1),
                new Entry(GateCatalog.byKey("gamma"), 1));
    }

    @Override
    public void tick() {
        WorldSnapshot w = ctx.world().get();
        WorldSnapshot.Hero h = w.hero();
        if (w.jumpingTo() != 0) {
            status = "Jump";
            return;
        }
        GateCatalog.Gate here = GateCatalog.byMap(h.mapId());
        if (here != null) {
            closeWindow(!buildInGate(settings(), here, w)); // building: closed only after a while without spins
            inGate(here, w);
            return;
        }
        if (inGate != null) {
            gateLeft(w);
        }
        if (fiestaListed(settings())) {
            fiestaRewards(settings(), w, ctx.now());
            if (ctx.stats().couponsBought != fiestaBought) {
                fiestaBought = ctx.stats().couponsBought;
                skipUntil.remove(GateCatalog.FIESTA);
            }
        }
        if (eternalMode()) {
            ebgOutside(w);
            return;
        }
        outside(settings(), w);
        closeWindow(false);
    }

    // ---- out of a gate ----

    /** The reference behaviour: out of a gate the ship goes to the refinery first (over 500 off it, in the run mode); the builder
     *  and the way to the next gate start there (2026-11-15: spins were made amid 3-1's NPCs, shot at). */
    static final double AT_REFINERY = 500;

    /** The move-to-refinery flag: set at the start and on leaving a gate, cleared at the refinery. */
    private boolean toRefinery = true;

    private boolean toBase(WorldSnapshot w) {
        WorldSnapshot.Hero h = w.hero();
        if (!toRefinery || h.mapId() != workingMap() || eventOnly(settings())) {
            return false; // event gates alone (Trinity, Fiesta): no builder to use at the base, straight to the portal
        }
        WorldSnapshot.Asset base = ownBase(w);
        if (base == null) {
            return false; // not seen yet (just logged in): asked again next tick
        }
        if (Math.hypot(base.x() - h.x(), base.y() - h.y()) <= AT_REFINERY) {
            toRefinery = false; // there: the builder and the way to the gate from here
            return false;
        }
        ctx.ship().want(config().general().run());
        if (ctx.nav().idle() || ctx.nav().destination().x() != base.x() || ctx.nav().destination().y() != base.y()) {
            ctx.nav().moveTo(base.x(), base.y(), true);
        }
        ctx.nav().tick();
        show("Gates: flying to the base — building and going to the gates from there");
        return true;
    }

    /** The company's station on this map (OreTrade first, else HQ), {@code null} not seen yet. */
    private static WorldSnapshot.Asset ownBase(WorldSnapshot w) {
        WorldSnapshot.Hero h = w.hero();
        return w.assets().values().stream()
                .filter(a -> "OreTrade".equalsIgnoreCase(a.name()) || "HQ".equalsIgnoreCase(a.name()))
                .filter(a -> a.factionId() == 0 || a.factionId() == h.factionId())
                .min(java.util.Comparator.<WorldSnapshot.Asset>comparingInt(a -> "OreTrade".equalsIgnoreCase(a.name()) ? 0 : 1)
                        .thenComparingDouble(a -> Math.hypot(a.x() - h.x(), a.y() - h.y())))
                .orElse(null);
    }

    private void outside(JsonNode s, WorldSnapshot w) {
        long now = ctx.now();
        WorldSnapshot.Gates gates = w.gates();
        if (infoNow && ms(now - infoAskedAt) > 10_000) {
            infoNow = false;
            window();
            ctx.actions().gateInfo();
            infoAskedAt = now;
        }
        if (gates.infoNanos() == 0 || ms(now - infoAskedAt) > INFO_MS && ms(now - gates.infoNanos()) > INFO_MS) {
            if (ms(now - infoAskedAt) > 10_000) {
                window();
                ctx.actions().gateInfo();
                infoAskedAt = now;
            }
            if (gates.infoNanos() == 0) {
                show("Gates: waiting for the build window reply");
                return;
            }
        }
        if (toBase(w)) {
            return;
        }
        for (Entry e : entries(s)) {
            GateCatalog.Gate g = e.gate();
            if (skipped(g, now)) {
                continue;
            }
            if (g.builderId() == 0) {
                if (GateCatalog.FIESTA.equals(g.key()) ? fiesta(s, w, now) : trinity(s, w, now)) {
                    return;
                }
                continue;
            }
            WorldSnapshot.Gate st = gates.gate(g.builderId());
            if (st == null) {
                continue;
            }
            if (st.lives() > 0) {
                if (buyLives(s, g, gates, now)) {
                    show("Gates " + g.name() + ": buying a life");
                    return;
                }
                if (st.lives() < e.minLives()) {
                    tell("Gates " + g.name() + ": lives " + st.lives() + ", need at least " + e.minLives() + " — skipping");
                    continue;
                }
                enter(g, w, now);
                return;
            }
            if (st.parts() >= g.parts() && g.parts() > 0) {
                if (on(s, "place", true)) {
                    place(g, gates, now);
                    return;
                }
                continue;
            }
        }
        // nothing placed or built: spins for the gate of the list nearest its parts (the list's order first on a tie) —
        // not the first one from naught while another lacks one part (live 2026-11-15: α done, α spun from 0/34
        // with β at 47/48)
        if (on(s, "build", false)) {
            Entry best = toSpin(s, gates, now);
            if (best != null && spin(s, best.gate(), gates.gate(best.gate().builderId()), gates, now)) {
                return;
            }
        }
        show("Gates: nothing to run (not placed, not enough parts" + (on(settings(), "build", false) ? ", no spins"
                : ", building is off") + ")");
        idleAtBase(w);
    }

    /** The gate of the list to spin for: not placed, not full, nearest its parts (the list's order first on a tie). */
    private Entry toSpin(JsonNode s, WorldSnapshot.Gates gates, long now) {
        Entry best = null;
        double bestShare = -1;
        for (Entry e : entries(s)) {
            GateCatalog.Gate g = e.gate();
            WorldSnapshot.Gate st = g.builderId() == 0 ? null : gates.gate(g.builderId());
            if (st == null || skipped(g, now) || st.lives() > 0 || g.parts() <= 0 || st.parts() >= g.parts()) {
                continue;
            }
            double share = Math.max(0, st.parts()) / (double) g.parts();
            if (share > bestShare) {
                bestShare = share;
                best = e;
            }
        }
        return best;
    }

    /**
     * {@code buildInGate} (docs/GALAXY-GATES.md §19; off by default): in a gate the builder spins
     * for the next one as common gate spinners do, so that on the way out it is only placed — not spun for at
     * the base. Only what {@link #outside} would spin for there: no other gate of the list is placed and no gate of it —
     * the one the ship is in too — has all its parts (then the next run is ready, as outside no spins either).
     * {@code true} — building now: the build window closes only after a while without spins.
     */
    private boolean buildInGate(JsonNode s, GateCatalog.Gate here, WorldSnapshot w) {
        if (!on(s, "buildInGate", false) || !on(s, "build", false) || eternalMode() || eventOnly(s)) {
            return false;
        }
        long now = ctx.now();
        WorldSnapshot.Gates gates = w.gates();
        for (Entry e : entries(s)) {
            GateCatalog.Gate g = e.gate();
            WorldSnapshot.Gate st = g.builderId() == 0 ? null : gates.gate(g.builderId());
            if (st == null || skipped(g, now)) {
                continue;
            }
            // the gate the ship is in is placed (its lives are this run), but its parts count: once placed they start
            // from naught, and a full set is the next run of it (live 2026-12-05: in α with a second α built,
            // the spins went on, and with ABG's one builder the parts that fell to the full α were lost)
            boolean placed = st.lives() > 0 && !g.key().equals(here.key());
            if (placed || g.parts() > 0 && st.parts() >= g.parts()) {
                return false; // the next run is ready already
            }
        }
        boolean stale = gates.infoNanos() == 0 || ms(now - gates.infoNanos()) > INFO_MS || infoNow;
        if (stale && ms(now - infoAskedAt) > 10_000) {
            infoNow = false;
            window();
            ctx.actions().gateInfo();
            infoAskedAt = now;
        }
        if (gates.infoNanos() == 0) {
            return true; // the build window's first answer
        }
        Entry best = toSpin(s, gates, now);
        if (best != null && !best.gate().key().equals(here.key())) {
            String status = this.status;
            spin(s, best.gate(), gates.gate(best.gate().builderId()), gates, now);
            this.status = status; // the fight's line stays the gate's
        }
        return true;
    }

    /** Out of EBG: the runs, the lasers, the CPU, to the BL map and into the portal the CPU opens (the reference behaviour). */
    private void ebgOutside(WorldSnapshot w) {
        closeWindow(true);
        ebgWanted = eternal.outside(ebg(), w, this::show);
        WorldSnapshot.Portal p = eternal.portal();
        if (p != null) {
            jumpInto(w, p, ctx.now());
            return;
        }
        if (ebgWanted == 0 || ebgWanted == w.hero().mapId()) {
            ctx.nav().tick();
        }
    }

    private boolean skipped(GateCatalog.Gate g, long now) {
        Long until = skipUntil.get(g.key());
        return until != null && now < until;
    }

    private void skip(GateCatalog.Gate g, String why) {
        log.warn("Gates {}: {} — skipping for {} min", g.name(), why, SKIP_MS / 60_000);
        skipUntil.put(g.key(), ctx.now() + SKIP_MS * 1_000_000);
    }

    private void window() {
        if (!windowOpen) {
            ctx.actions().gateWindow(true);
            windowOpen = true;
        }
        windowUntil = ctx.now() + WINDOW_MS * 1_000_000;
    }

    private void closeWindow(boolean now) {
        if (windowOpen && (now || ctx.now() > windowUntil)) {
            ctx.actions().gateWindow(false);
            windowOpen = false;
        }
    }

    private void place(GateCatalog.Gate g, WorldSnapshot.Gates gates, long now) {
        // only the answer to this ask, for 10 s: the answer to the gate's earlier placement stays in the world (also
        // over a restart of the account) and kept the next one from being asked for at all (live 2026-11-21 and
        // ru5: β, then α built again and the ship idle on the base for hours); with no lives by then it is asked again
        if (gates.setupNanos() > placeAskedAt && gates.setupGate() == g.builderId() && ms(now - placeAskedAt) <= 10_000) {
            if (gates.setupError() != 0) {
                skip(g, "cannot be placed (error " + gates.setupError() + ")");
            } else if (placedCounted != placeAskedAt) {
                placedCounted = placeAskedAt;
                ctx.stats().gate(g.name(), "placed", 1);
            }
            return; // the answer is in the gate's lives
        }
        if (ms(now - placeAskedAt) > 10_000) {
            log.info("Gates {}: all parts present ({}) — placing", g.name(), g.parts());
            window();
            ctx.actions().gatePlace(g.builderId());
            placeAskedAt = now;
        }
        show("Gates " + g.name() + ": placing");
    }

    /**
     * May the builder spin now — the common {@code canBuildGG}: free energy, or (not {@code extraEnergyOnly})
     * a spin's uridium price ({@code energy_cost}) within {@code maxSpinCost} and the uridium at least {@code minUridium}
     * (a common {@code minUriBalance}, or {@code keepMinUriSpin}).
     */
    public static boolean canSpin(JsonNode s, WorldSnapshot.Gates gates, int amount) {
        if (gates.samples() >= amount) {
            return true;
        }
        if (on(s, "extraEnergyOnly", on(s, "energyOnly", true))) {
            return false;
        }
        if (gates.energyCost() > num(s, "maxSpinCost", 100)) {
            return false;
        }
        double min = num(s, "minUridium", num(s, "keepUridium", 1_000_000));
        return gates.money() - (double) gates.energyCost() * amount >= min;
    }

    /**
     * Spins at a time: by the gate's progress (parts / all — for ABG the least of α, β, γ): below {@code spins100}
     * 100 spins, below {@code spins10} 10, below {@code spins5} 5; none of them set — a fixed {@code spinAmount}
     * (1, 5, 10, 100). The wait after a spin is the option's (common values: 500 / 250 / 200 ms), else {@code spinDelay}
     * (500 ms).
     */
    public static int[] spinOption(JsonNode s, double progress) {
        double s100 = num(s, "spins100", 0);
        double s10 = num(s, "spins10", 0);
        double s5 = num(s, "spins5", 0);
        int delay = (int) num(s, "spinDelay", 500);
        if (s100 > 0 && progress < s100) {
            return new int[] {100, Math.max(delay, 500)};
        }
        if (s10 > 0 && progress < s10) {
            return new int[] {10, Math.max(delay, 250)};
        }
        if (s5 > 0 && progress < s5) {
            return new int[] {5, Math.max(delay, 200)};
        }
        int amount = (int) num(s, "spinAmount", 1);
        amount = amount >= 100 ? 100 : amount >= 10 ? 10 : amount >= 5 ? 5 : 1;
        return new int[] {amount, delay};
    }

    /**
     * The multiplier on: the common {@code useMultiAt} (the gate's multiplier as the window shows it — the server's 1–5
     * plus one — at least this; 0 never), a {@code spinMultiplier} the same.
     */
    public static boolean useMultiplier(JsonNode s, int serverMultiplier) {
        int at = (int) num(s, "useMultiAt", num(s, "spinMultiplier", 0));
        int shown = serverMultiplier >= 1 && serverMultiplier <= 5 ? serverMultiplier + 1 : serverMultiplier;
        return at > 0 && shown >= at;
    }

    /** One spin (or a batch) of the builder for {@code g} when it may. */
    private boolean spin(JsonNode s, GateCatalog.Gate g, WorldSnapshot.Gate st, WorldSnapshot.Gates gates, long now) {
        countSpin(gates);
        int[] option = spinOption(s, progress(g, gates));
        int amount = option[0];
        if (!canSpin(s, gates, amount)) {
            boolean energyOnly = on(s, "extraEnergyOnly", on(s, "energyOnly", true));
            tell("Gates " + g.name() + ": nothing to spin with (energy " + (long) gates.samples() + ", uridium " + (long) gates.money()
                    + (energyOnly ? ", energy only" : ", spin price " + gates.energyCost() + ", keep "
                    + (long) num(s, "minUridium", num(s, "keepUridium", 1_000_000))) + ")");
            return false;
        }
        if (gates.spinNanos() > spinAskedAt && gates.spinError() != 0) {
            spinAskedAt = now;
            if (gates.spinError() == 1) {
                skip(g, "not enough money for the spin");
            } else {
                // another refusal: mostly the window's state behind the server's (live 2026-11-15: α refused at
                // 34 of 34 — built already); the builder's state at once, not a 5 min pause
                log.info("Gates {}: spin failed (error {}) — refreshing the build window", g.name(), gates.spinError());
                infoNow = true;
                infoAskedAt = Long.MIN_VALUE / 2;
                skipUntil.put(g.key(), now + 15_000L * 1_000_000);
            }
            return false;
        }
        boolean answered = gates.spinNanos() > spinAskedAt || ms(now - spinAskedAt) > 5_000;
        if (answered && now >= spinAt) {
            window();
            if (gates.spinSelected() != amount) {
                ctx.actions().gateSpinAmount(amount);
            }
            ctx.actions().gateSpin(g.builderId(), amount, useMultiplier(s, st.multiplier()));
            spinAskedAt = now;
            spinFor = abg(g) ? ABG_SPINS : g.name();
            spinSamples = gates.samples();
            spinMoney = gates.money();
            spinMaxUridium = (long) gates.energyCost() * amount;
            spinAt = now + ctx.pause(option[1], option[1] + 300);
            spins += amount;
        }
        if (abg(g)) {
            // one builder for the three: a spin's part goes to any of them, the server's answer says which
            StringBuilder parts = new StringBuilder();
            for (String key : new String[] {"alpha", "beta", "gamma"}) {
                GateCatalog.Gate x = GateCatalog.byKey(key);
                WorldSnapshot.Gate xs = gates.gate(x.builderId());
                parts.append(parts.isEmpty() ? "" : ", ").append(x.symbol()).append(' ')
                        .append(xs == null ? 0 : Math.max(0, xs.parts())).append('/').append(x.parts());
            }
            show("ABG gates: spins by " + amount + " (shared generator), parts " + parts);
        } else {
            show("Gates " + g.name() + ": spins by " + amount + ", parts " + Math.max(0, st.parts()) + " of " + g.parts());
        }
        return true;
    }

    /**
     * The Totals' line of the spins for α, β and γ together: they have one builder (a spin gives a part to any of the
     * three), so its energy and uridium are no one gate's.
     */
    public static final String ABG_SPINS = "ABG (α β γ)";

    private static boolean abg(GateCatalog.Gate g) {
        return g.builderId() >= 1 && g.builderId() <= 3;
    }

    private long spins;
    /** The spin asked last: its gate and the builder's energy and uridium then, the most uridium it can cost. */
    private String spinFor;
    private double spinSamples;
    private double spinMoney;
    private long spinMaxUridium;

    /**
     * The builder's answer to the last spin: the extra energy and the uridium it took, for the Totals (the uridium no more
     * than the spin's price — the rest of a drop went elsewhere meanwhile).
     */
    private void countSpin(WorldSnapshot.Gates gates) {
        if (spinFor == null || gates.spinNanos() <= spinAskedAt) {
            return;
        }
        if (gates.spinError() == 0) {
            ctx.stats().gate(spinFor, "energy", (int) Math.max(0, Math.round(spinSamples - gates.samples())));
            ctx.stats().gate(spinFor, "uridium",
                    (int) Math.min(spinMaxUridium, Math.max(0, Math.round(spinMoney - gates.money()))));
        }
        spinFor = null;
    }

    /** Parts / all of the gate; for ABG the least of the three (a common builder builds them together). */
    private static double progress(GateCatalog.Gate g, WorldSnapshot.Gates gates) {
        java.util.function.ToDoubleFunction<GateCatalog.Gate> of = x -> {
            WorldSnapshot.Gate st = gates.gate(x.builderId());
            return st == null || x.parts() == 0 ? 0 : Math.max(0, st.parts()) / (double) x.parts();
        };
        if (abg(g)) {
            return java.util.stream.Stream.of("alpha", "beta", "gamma").map(GateCatalog::byKey).mapToDouble(of).min().orElse(0);
        }
        return of.applyAsDouble(g);
    }

    /**
     * Lives kept in stock (at 2 lives left one more is bought for uridium if there is enough, and so on, so a reserve
     * of lives is always there; a reference {@code buyLife}/{@code maxLifeToBuy}): a placed
     * gate with fewer than {@code keepLives} (3) gets one more while the uridium after it stays at
     * {@code lifeMinUridium} (0) or above; {@code maxLivesToBuy} a gate (0 — no limit). True when one was asked for.
     */
    private boolean buyLives(JsonNode s, GateCatalog.Gate g, WorldSnapshot.Gates gates, long now) {
        if (g == null || g.builderId() == 0 || !on(s, "buyLives", false)) {
            return false;
        }
        WorldSnapshot.Gate st = gates.gate(g.builderId());
        int keep = (int) num(s, "keepLives", 3);
        if (st == null || st.lives() <= 0 || st.lives() >= keep || st.lifePrice() <= 0) {
            return false;
        }
        int max = (int) num(s, "maxLivesToBuy", 0);
        if (max > 0 && livesBought.getOrDefault(g.key(), 0) >= max) {
            tell("Gates " + g.name() + ": lives " + st.lives() + ", already bought " + max + " — not buying more");
            return false;
        }
        if (gates.money() - st.lifePrice() < num(s, "lifeMinUridium", 0)) {
            tell("Gates " + g.name() + ": lives " + st.lives() + ", a life costs " + st.lifePrice() + " uridium, but have "
                    + (long) gates.money() + " — not buying");
            return false;
        }
        if (ms(now - lifeAskedAt) < 5_000) {
            return true;
        }
        log.info("Gates {}: lives {} (keeping {}) — buying a life for {} uridium", g.name(), st.lives(), keep, st.lifePrice());
        window();
        ctx.actions().gateBuyLife(g.builderId());
        lifeAskedAt = now;
        livesBought.merge(g.key(), 1, Integer::sum);
        ctx.stats().gate(g.name(), "lives", 1);
        ctx.stats().gate(g.name(), "uridium", st.lifePrice());
        return true;
    }

    private long lifeAskedAt = Long.MIN_VALUE / 2;
    private final Map<String, Integer> livesBought = new HashMap<>();
    /** The placing answered (counted once per request) and the account's deaths when the gate was entered. */
    private long placedCounted = Long.MIN_VALUE;
    private int deathsAtEnter;

    /** To the gate's portal on x-1 and into it. */
    private void enter(GateCatalog.Gate g, WorldSnapshot w, long now) {
        WorldSnapshot.Hero h = w.hero();
        WorldSnapshot.Portal p = entryPortal(g, w);
        if (p == null) {
            if (placedPortalFor != g.builderId()) {
                placedPortalFor = g.builderId();
                placedAt = now;
                portalLogins = 0;
            }
            if (ms(now - placedAt) > Math.min(PORTAL_WAIT_MAX_MS, PORTAL_WAIT_MS << Math.min(portalLogins, 4))) {
                placedAt = now;
                portalLogins++;
                infoNow = true; // the builder's word again: the gate may be over
                Runnable r = refresh;
                if (r != null) {
                    log.warn("Gates {} placed, but the portal (type {}) to {} none — relogging", g.name(), g.portal(),
                            ctx.maps().info(h.mapId()).name());
                    Thread.ofVirtual().name("refresh").start(r);
                } else {
                    skip(g, "portal not visible");
                }
            }
            show("Gates " + g.name() + ": waiting for the portal to " + ctx.maps().info(h.mapId()).name());
            idleAtBase(w);
            return;
        }
        placedPortalFor = 0;
        if (jumpInto(w, p, now)) {
            show("Flying into gates " + g.name());
        }
    }

    /** The gate's entry on this map: its type; for ζ not the escort's of the same type at the centre. */
    WorldSnapshot.Portal entryPortal(GateCatalog.Gate g, WorldSnapshot w) {
        orbit.world.maps.MapCatalog.MapInfo m = ctx.maps().info(w.hero().mapId());
        double cx = m.width() / 2.0;
        double cy = m.height() / 2.0;
        return w.portals().values().stream().filter(p -> p.designId() == g.portal())
                .filter(p -> !g.noCenter() || Math.hypot(p.x() - cx, p.y() - cy) > CENTER_PORTAL)
                .min(java.util.Comparator.comparingDouble(p -> Math.hypot(p.x() - w.hero().x(), p.y() - w.hero().y())))
                .orElse(null);
    }

    /** Flies onto a portal and presses jump once the server offers it; true while doing so. */
    private boolean jumpInto(WorldSnapshot w, WorldSnapshot.Portal p, long now) {
        WorldSnapshot.Hero h = w.hero();
        double dist = Math.hypot(p.x() - h.x(), p.y() - h.y());
        if (w.activatable().containsKey(p.id()) && dist <= JUMP_RANGE && ms(now - pressedAt) > 3_000) {
            if (pressAt == 0) {
                pressAt = now + ctx.react(200, 1_000);
            }
            if (now >= pressAt) {
                ctx.actions().jump();
                pressedAt = now;
                pressAt = 0;
                log.info("Jump into portal (type {}) to {}/{}", p.designId(), p.x() / 100, p.y() / 100);
            }
        }
        if (dist > 100 && (ctx.nav().idle() || ctx.nav().destination().x() != p.x() || ctx.nav().destination().y() != p.y())) {
            ctx.ship().want(ctx.config().get().general().travel());
            ctx.nav().moveTo(p.x(), p.y(), true);
        }
        ctx.nav().tick();
        return true;
    }

    private void idleAtBase(WorldSnapshot w) {
        ctx.nav().tick();
    }

    // ---- Trinity Trials ----

    /** Its window asked, then entered while there is a key or the entry is free; true while busy with it. */
    private boolean trinity(JsonNode s, WorldSnapshot w, long now) {
        WorldSnapshot.Trinity t = w.gates().trinity();
        boolean fresh = t.nanos() != 0 && ms(now - t.nanos()) < 60_000;
        if (!fresh) {
            GateCatalog.Gate g = GateCatalog.byKey("trinity");
            WorldSnapshot.Portal portal = w.portals().isEmpty() ? null : entryPortal(g, w);
            if (portal == null) {
                trinityFirstAsk = 0;
                if (w.portals().isEmpty()) {
                    show("Trinity: waiting for the map portals");
                    return true;
                }
                if (trinityNoPortalSince == 0) {
                    trinityNoPortalSince = now;
                }
                if (ms(now - trinityNoPortalSince) > 10_000) {
                    trinityNoPortalSince = 0;
                    skip(g, "no Trinity portal on the map (" + g.portal() + ") — no event on the server");
                    return false;
                }
                show("Trinity: looking for the portal");
                return true;
            }
            trinityNoPortalSince = 0;
            // the window is the server's answer to a jump at Trinity's own portal (ru1 2026-11-28, the client by hand:
            // portal 304 at 10 700/3 000 of 2-1 offered, jump, the window 80 ms later); elsewhere a jump gets no answer
            if (!w.activatable().containsKey(portal.id())) {
                trinityFirstAsk = 0;
                ctx.ship().want(config().general().run());
                jumpInto(w, portal, now);
                show("Trinity: flying to the portal");
                return true;
            }
            if (trinityFirstAsk == 0) {
                trinityFirstAsk = now;
            }
            if (ms(now - trinityFirstAsk) > 30_000) {
                trinityFirstAsk = 0;
                skip(g, "the Trinity window did not respond");
                return false;
            }
            jumpInto(w, portal, now); // presses again 3 s after the last press while no window comes
            show("Trinity: waiting for the window");
            return true;
        }
        trinityFirstAsk = 0;
        if (moduleCare(s, t, now)) {
            return true;
        }
        int attr = trinityArena(t, (int) num(s, "trinityAttribute", 1));
        if (attr == 0) {
            tell("Trinity: no open arenas — skipping");
            return false;
        }
        boolean free = t.free() || trinityFree(t, attr);
        // keys (Trinity Tokens, bought for money) only with trinityKeys on: off by default (the chosen setting)
        boolean keys = t.keys() > 0 && s.path("trinityKeys").asBoolean(false);
        if (!keys && !free) {
            // one free entry a day per arena, reset at 00:00 server time (the forum's FAQ): nothing to ask for before it
            long wait = msToServerMidnight(System.currentTimeMillis()) + 60_000;
            log.info("Trinity: today's free entry used (not spending keys) — waiting for the reset at 00:00 server time (in {})",
                    clockOf(wait / 1000));
            skipUntil.put(GateCatalog.byKey("trinity").key(), ctx.now() + wait * 1_000_000);
            return false;
        }
        int diff = trinityDifficulty(trinityWanted(s, prometheus()), t.openDifficulty());
        trinityDiff = diff;
        if (ms(now - trinityEnterAt) > TRINITY_ENTER_MS) {
            log.info("Trinity: entering — arena {}, difficulty {} (keys {}{})", attr == 1 ? "Hellfire" : "Genome", diff,
                    t.keys(), free ? ", free" : "");
            ctx.actions().trinityEnter(attr, diff);
            trinityEnterAt = now;
        }
        show("Trinity: entering");
        return true;
    }

    /**
     * The arena to enter: the wanted one when the window offers it, else the first offered (the arenas take turns by the
     * day: Hellfire Mon/Wed/Fri, Genome Tue/Thu/Sat, both on Sunday); {@code 0} none offered.
     */
    public static int trinityArena(WorldSnapshot.Trinity t, int wanted) {
        int first = 0;
        int firstFree = 0;
        boolean wantedOffered = false;
        for (String[] o : t.offered()) {
            int a = parse(o[0]);
            if (a <= 0) {
                continue;
            }
            if (a == wanted && "1".equals(o[1])) {
                return a; // wanted and free
            }
            wantedOffered |= a == wanted;
            if (firstFree == 0 && "1".equals(o[1])) {
                firstFree = a; // Sunday: both open, the other one's free entry still there
            }
            if (first == 0) {
                first = a;
            }
        }
        return firstFree != 0 ? firstFree : wantedOffered ? wanted : first;
    }

    /** Milliseconds from {@code wallMs} to the next 00:00 server time (Europe/Berlin, as the site's server day). */
    public static long msToServerMidnight(long wallMs) {
        java.time.ZoneId zone = java.time.ZoneId.of("Europe/Berlin");
        java.time.ZonedDateTime now = java.time.Instant.ofEpochMilli(wallMs).atZone(zone);
        java.time.ZonedDateTime next = now.toLocalDate().plusDays(1).atStartOfDay(zone);
        return java.time.Duration.between(now, next).toMillis();
    }

    private static String clockOf(long seconds) {
        return String.format("%d:%02d", seconds / 3600, seconds / 60 % 60);
    }

    /** The arena's own free entry: {@code openAttributes} {arena, "1"} (ru1 2026-11-28: {"2","1"} with isFree false). */
    /**
     * The difficulty to enter: {@code wanted} 0 = the highest the window says is open (the OS module's level opens them one
     * by one: I at 1, II at 6, III at 11, IV at 21, V at 31 — the forum's FAQ and the wiki), else {@code wanted} 1–5 but
     * never above the open one.
     */
    public static int trinityDifficulty(int wanted, int open) {
        int top = open > 0 ? Math.min(5, open) : 1;
        return wanted <= 0 ? top : Math.min(Math.min(5, wanted), top);
    }

    public static boolean trinityFree(WorldSnapshot.Trinity t, int arena) {
        return t.offered().stream().anyMatch(o -> parse(o[0]) == arena && "1".equals(o[1]));
    }

    private static int parse(String s) {
        try {
            return Integer.parseInt(s.trim());
        } catch (RuntimeException e) {
            return 0;
        }
    }

    /** A window of Trinity looked at for the OS module (its {@code nanos}); a new window — the module looked at again. */
    private long moduleWindow = -1;
    private boolean moduleDone;
    private long moduleAskAt;
    private long moduleActAt = Long.MIN_VALUE / 2;
    private int moduleAsks;
    private int moduleSteps;
    static final int MODULE_STEPS = 10;

    /**
     * The OS module before the entry (docs/CANNONS.md §6, the chosen setting: upgraded on every account, the upgrade
     * skipped with Xyralith): once per window of Trinity it asks for the module's tab ({@code TrinityTrialsUIRequest} 2), pays
     * what {@link TrinityModule#next} says, looks again, at most {@link #MODULE_STEPS} times; no answer twice — enters
     * without it. {@code trinityUpgrade} / {@code trinitySkip} false turn either off.
     *
     * @return busy with the module this tick
     */
    private boolean moduleCare(JsonNode s, WorldSnapshot.Trinity t, long now) {
        boolean up = s.path("trinityUpgrade").asBoolean(true);
        boolean skip = s.path("trinitySkip").asBoolean(true);
        if (!up && !skip) {
            return false;
        }
        if (t.nanos() != moduleWindow) {
            moduleWindow = t.nanos();
            moduleDone = false;
            moduleAskAt = 0;
            moduleAsks = 0;
            moduleSteps = 0;
        }
        if (moduleDone) {
            return false;
        }
        if (ms(now - moduleActAt) < 3_000) {
            show("Trinity: OS module — waiting for a reply");
            return true; // the server's answer to the last step first
        }
        WorldSnapshot.TrinityLevel l = t.level();
        boolean fresh = moduleAskAt != 0 && l != null && l.nanos() > moduleAskAt;
        if (!fresh) {
            if (moduleAskAt != 0 && ms(now - moduleAskAt) < 6_000) {
                show("Trinity: OS module — waiting");
                return true;
            }
            if (moduleAsks >= 2) {
                log.warn("Trinity: OS module — the tab did not answer, entering without the upgrade");
                moduleDone = true;
                return false;
            }
            ctx.actions().trinityWindow(2);
            moduleAskAt = now;
            moduleAsks++;
            show("Trinity: checking the OS module");
            return true;
        }
        TrinityModule.Step step = TrinityModule.next(l, up, skip);
        if (step == TrinityModule.Step.NONE || moduleSteps >= MODULE_STEPS) {
            log.info("Trinity: OS module — level {}{}", l.current(), l.max() ? ", last"
                    : l.building() ? ", still upgrading " + l.buildSeconds() / 60 + " min" : "");
            moduleDone = true;
            return false;
        }
        log.info("Trinity: OS module — {} level {} → {}: paying {} {} (have {})",
                step == TrinityModule.Step.UPGRADE ? "upgrading" : "speeding up upgrade", l.current(), l.next(),
                l.costLootAmount(), orbit.world.ItemNames.of(l.costLootId()), l.lootAmount());
        ctx.actions().trinityLevelUp(l.costLootId(), l.costLootAmount());
        moduleActAt = now;
        moduleSteps++;
        moduleAskAt = 0; // the module's tab again after the answer
        moduleAsks = 0;
        return true;
    }

    private long trinityFirstAsk;
    private long trinityNoPortalSince;

    // ---- Fiesta (docs/FIESTA.md) ----

    /** The window used for an entry ({@code nanos}): a window answers one entry request. */
    private long fiestaWindowUsed;
    private long fiestaEnterAt = Long.MIN_VALUE / 2;
    private long fiestaFirstAsk;
    private long fiestaNoPortalSince;
    private long fiestaActivatedAt = Long.MIN_VALUE / 2;
    private long fiestaPointsAt = Long.MIN_VALUE / 2;
    private long fiestaClaimAt = Long.MIN_VALUE / 2;
    /** The event seen this session (its portal or its window): only then the activity points are asked. */
    private boolean fiestaSeen;
    /** The last level cleared (for {@code fiestaNext}), the highest wave seen in this run and the run's map. */
    private int fiestaCleared;
    /** {@code Stats.couponsBought} as last seen: more of them — a skip for want of coupons is over. */
    private int fiestaBought;
    private int fiestaWave;
    private int fiestaMap;

    /** Fiesta's level 1–5 by its map (494 Fiesta I … 498 Fiesta V), {@code 0} for another map. */
    public static int fiestaLevelOf(int mapId) {
        return mapId >= 494 && mapId <= 498 ? mapId - 493 : 0;
    }

    /**
     * The level to enter (a reference module's choice with the second reference bot's «next level»): wanted
     * {@code fiestaLevel} 1–5, 0 = 5; with {@code next} — at least the highest the game has opened (and the one after a level
     * cleared in this session); never above the
     * highest open; then down while the price is above the coupons less the reserve (a level the window names no price for
     * — paid while any coupon is above the reserve). {@code 0} — none is paid.
     */
    public static int fiestaPick(WorldSnapshot.Fiesta f, int wanted, int reserve, boolean next, int cleared) {
        int want = wanted <= 0 ? 5 : Math.min(5, wanted);
        if (next) {
            // the next level after a cleared one: the game opens it, so the highest open one is it — also after a restart,
            // when the bot's own memory of the cleared level is gone (live 2026-12-09: level II cleared, III open, the
            // restart went into I again)
            want = Math.min(5, Math.max(want, Math.max(cleared + 1, f.highestOpen())));
        }
        int spend = f.coupons() - Math.max(0, reserve);
        for (int l = Math.min(want, f.highestOpen()); l >= 1; l--) {
            int cost = f.cost(l);
            if (cost >= 0 ? cost <= spend : spend > 0) {
                return l;
            }
        }
        return 0;
    }

    /** Its window at portal 303 on x-1, then the level the coupons pay; true while busy with it. */
    private boolean fiesta(JsonNode s, WorldSnapshot w, long now) {
        GateCatalog.Gate g = GateCatalog.byKey(GateCatalog.FIESTA);
        WorldSnapshot.Fiesta f = w.gates().fiesta();
        if (ms(now - fiestaEnterAt) < TRINITY_ENTER_MS) {
            show("Fiesta: entering — waiting for the map");
            return true;
        }
        boolean fresh = f.nanos() != 0 && f.nanos() != fiestaWindowUsed && ms(now - f.nanos()) < FIESTA_WINDOW_MS;
        if (fresh) {
            fiestaSeen = true;
            fiestaFirstAsk = 0;
            if (ms(now - f.nanos()) < FIESTA_ENTER_DELAY_MS) {
                show("Fiesta: window — choosing the level");
                return true;
            }
            int level = fiestaPick(f, (int) num(s, "fiestaLevel", 0), (int) num(s, "fiestaReserve", 0),
                    s.path("fiestaNext").asBoolean(false), fiestaCleared);
            fiestaWindowUsed = f.nanos();
            if (level == 0) {
                int want = Math.min(Math.max(1, (int) num(s, "fiestaLevel", 0)), f.highestOpen());
                skip(g, "not enough Galaxy Coupons — have " + f.coupons() + ", level " + want + " costs "
                        + (f.cost(want) >= 0 ? f.cost(want) : "?") + ", keeping " + (int) num(s, "fiestaReserve", 0));
                return false;
            }
            log.info("Fiesta: entering level {} — costs {}, coupons {} (open up to {})", level,
                    f.cost(level) >= 0 ? f.cost(level) : "?", f.coupons(), f.highestOpen());
            ctx.actions().fiestaEnter(level);
            fiestaEnterAt = now;
            show("Fiesta: entering level " + level);
            return true;
        }
        WorldSnapshot.Portal portal = w.portals().isEmpty() ? null : entryPortal(g, w);
        if (portal == null) {
            fiestaFirstAsk = 0;
            if (w.portals().isEmpty()) {
                show("Fiesta: waiting for the map portals");
                return true;
            }
            if (fiestaNoPortalSince == 0) {
                fiestaNoPortalSince = now;
            }
            if (ms(now - fiestaNoPortalSince) > 10_000) {
                fiestaNoPortalSince = 0;
                skip(g, "no Fiesta portal on the map (" + g.portal() + ") — no event on the server");
                return false;
            }
            show("Fiesta: looking for the portal");
            return true;
        }
        fiestaSeen = true;
        fiestaNoPortalSince = 0;
        if (!w.activatable().containsKey(portal.id())) {
            fiestaFirstAsk = 0;
            ctx.ship().want(config().general().run());
            jumpInto(w, portal, now);
            show("Fiesta: flying to the portal");
            return true;
        }
        if (fiestaFirstAsk == 0) {
            fiestaFirstAsk = now;
        }
        if (ms(now - fiestaFirstAsk) > FIESTA_WINDOW_MS) {
            fiestaFirstAsk = 0;
            skip(g, "the Fiesta window did not respond");
            return false;
        }
        // the window: the jump at its portal (as Trinity's) and the portal's activation (as a reference module asks it)
        jumpInto(w, portal, now);
        double d = Math.hypot(portal.x() - w.hero().x(), portal.y() - w.hero().y());
        if (d <= JUMP_RANGE && ms(now - fiestaActivatedAt) > 3_000) {
            ctx.actions().activateAsset(portal.id());
            fiestaActivatedAt = now;
        }
        show("Fiesta: waiting for the window");
        return true;
    }

    /**
     * The activity rewards (a reference module's automation, {@code fiestaClaim}, on by default): while the event is seen
     * the points are asked every minute out of a gate, every reward level reached is claimed at once ({@code 0} = all).
     */
    private void fiestaRewards(JsonNode s, WorldSnapshot w, long now) {
        if (!s.path("fiestaClaim").asBoolean(true)) {
            return;
        }
        WorldSnapshot.Fiesta f = w.gates().fiesta();
        if (!fiestaSeen && f.nanos() == 0 && f.pointsNanos() == 0) {
            return; // no event seen: nothing asked of the server
        }
        if (ms(now - fiestaPointsAt) > FIESTA_POINTS_MS) {
            ctx.actions().fiestaPoints();
            fiestaPointsAt = now;
        }
        if (f.pointsNanos() != 0 && f.claimable() && ms(now - fiestaClaimAt) > FIESTA_CLAIM_MS) {
            log.info("Fiesta: claiming the activity rewards — points {}, reward level {}, claimed {}", f.points(),
                    f.rewardLevel(), f.claimed());
            ctx.actions().fiestaClaim(0);
            fiestaClaimAt = now;
            fiestaPointsAt = now - (FIESTA_POINTS_MS - 3_000) * 1_000_000L; // the points again soon: the claim's result
        }
    }

    /** In Fiesta: the wave as the NPCs' names tell it («⦓N»), the highest seen in this run. */
    private void fiestaWaveSeen(WorldSnapshot w, GateCatalog.Gate g) {
        int map = w.hero().mapId();
        if (map != fiestaMap) {
            fiestaMap = map;
            fiestaWave = 0;
        }
        for (WorldSnapshot.Ship sh : w.ships().values()) {
            if (sh.npc()) {
                int wv = GateCatalog.gateWave(sh.name());
                if (wv > fiestaWave) {
                    fiestaWave = wv;
                    if (wv == g.waves()) {
                        log.info("Fiesta: last wave {} (level {})", wv, fiestaLevelOf(map));
                    }
                }
            }
        }
    }

    /** Out of Fiesta: cleared when the last wave was fought (the server sends the ship home itself). */
    private void fiestaLeft(GateCatalog.Gate g) {
        int level = fiestaLevelOf(fiestaMap);
        long secs = ms(ctx.now() - enteredAt) / 1000;
        int deaths = ctx.stats().deaths.get() - deathsAtEnter;
        ctx.stats().gate(g.name(), "deaths", deaths);
        if (fiestaWave >= g.waves() && deaths == 0) {
            fiestaCleared = level;
            ctx.stats().gate(g.name(), "done", 1);
            ctx.stats().gate(g.name(), "seconds", (int) secs);
            log.info("From Fiesta level {} exited — cleared in {} min", level, secs / 60);
        } else {
            log.info("From Fiesta level {} exited at wave {} of {}", level, fiestaWave, g.waves());
        }
    }

    // ---- in a gate ----

    private void inGate(GateCatalog.Gate g, WorldSnapshot w) {
        long now = ctx.now();
        WorldSnapshot.Hero h = w.hero();
        boolean ebgGate = "eternal".equals(g.key());
        if (ebgGate) {
            eternal.entered(w);
        }
        if (!g.key().equals(inGate)) {
            inGate = g.key();
            enteredAt = now;
            deathsAtEnter = ctx.stats().deaths.get();
            quietSince = 0;
            completedSeen = 0;
            WorldSnapshot.Gate st = w.gates().gate(g.builderId());
            log.info("In the gates {} ({}){}", g.name(), ctx.maps().info(h.mapId()).name(),
                    st != null && st.lives() > 0 ? ", lives " + st.lives() : "");
        }
        WorldSnapshot.Gate st = g.builderId() != 0 ? w.gates().gate(g.builderId()) : null;
        if (st != null && st.wave() != lastWave) {
            lastWave = st.wave();
        }
        boolean fiestaGate = GateCatalog.FIESTA.equals(g.key());
        if (fiestaGate) {
            fiestaWaveSeen(w, g);
        }
        boolean completed = st != null && st.completedNanos() > enteredAt;
        if (completed && completedSeen == 0) {
            completedSeen = now;
            log.info("Gates {} cleared in {} min", g.name(), ms(now - enteredAt) / 60_000);
            ctx.stats().gate(g.name(), "done", 1);
            ctx.stats().gate(g.name(), "seconds", (int) (ms(now - enteredAt) / 1000));
        }
        buyLives(settings(), g, w.gates(), now); // a life lost in the gate: the stock again (the request goes on aside)
        BotConfig c = config();
        if (endHeld) {
            BotConfig.ShipMode end = endMode(settings(), ctx.config().get());
            if (!end.equals(heldMode)) {
                heldMode = end;
                log.info("Gates {}: holding {} until leaving the gates", g.name(), ItemCatalogLabel.of(end));
            }
            ctx.ship().hold(end, h.mapId());
        }
        // the reference gate behaviour: the kamikaze first — gathering the flagged ones, the blast; the fight waits meanwhile
        if (kamikaze.tick(settings(), c, w, attacker)) {
            quietSince = 0;
            status = "Gates " + g.name() + ": kamikaze — " + (kamikaze.stage() == GateKamikaze.Stage.ACTIVE
                    ? "explosion" : "gathering NPCs") + (ebgGate ? ebgWave(w) : waveText(st, g));
            return;
        }
        // the fight: the closest NPC rule each tick, the gate's way of circling (EBG: the Uber Kristallon's centre)
        if (ebgGate) {
            eternal.fightCentre(ebg(), w);
            attacker.gateStyle(eternal.centre(), eternal.tolerance());
            gateMoves(settings());
            attacker.fastStyle(null);
            attacker.forceLaser(null);
        } else {
            gateStyle(g, w);
        }
        WorldSnapshot.Ship t = pick(c, w, false);
        GateFast fast = fast(g);
        if (ebgGate && eternal.suicide(ebg(), w, t, attacker)) {
            status = "Eternal gate: wave " + eternal.wave(w) + " — brake «suicide», waiting to die";
            return;
        }
        JsonNode gs = settings();
        if (chromin.farming(gs, g, w)) {
            WorldSnapshot.Ship cur = w.ships().get(attacker.targetId());
            if (cur != null && chromin.held(gs, cur)) {
                chromin.ceaseFire(h, attacker); // down to the hold: the Devourer kept alive
            }
            boolean steered = chromin.tick(gs, w, t, attacker, boxes, num(gs, "boxRadius", 1_500));
            if (steered) {
                quietSince = 0;
                status = chrominStatus(g, w, st);
                return;
            }
        }
        if (t == null && attacker.targetId() != 0 && attacker.tick(true)) {
            quietSince = 0; // the target out of sight a moment: after it
            status = "Gates " + g.name() + ": fight" + (ebgGate ? ebgWave(w) : waveText(st, g));
            return;
        }
        if (t != null) {
            quietSince = 0;
            stuckStep = 0;
            attacker.target(t);
            // ζ: the Devourer below 25 % — the map's boxes (the config's list) picked up, the
            // attack going on
            if (devourerBoxes(c, t, h.mapId()) && boxes.tickNearInFight(h.x(), h.y(), num(gs, "boxRadius", 1_500))) {
                attacker.tick(false);
                status = "Gates " + g.name() + ": fight with Devourer, collecting " + boxes.currentName() + waveText(st, g);
                return;
            }
            // collecting while attacking: a box within the collect radius (400) of the ship, not inside
            // the target's radius — picked up, the attack going on
            // the fast way: no NPC to fight within awayBoxRadius — the boxes about first, the attack going on
            if (fast != null && fast.awayBoxRadius() > 0 && nearestNpc(c, w) > fast.awayBoxRadius()
                    && boxes.tickNearInFight(h.x(), h.y(), fast.awayBoxRadius())) {
                attacker.tick(false);
                status = "Gates " + g.name() + ": NPC far away, collecting " + boxes.currentName() + waveText(st, g);
                return;
            }
            double tr = Targets.radius(c, t, h.mapId());
            double near = fast != null ? fast.fightBoxRadius() : FIGHT_BOX_RADIUS; // the fast way: 150 in a fight
            if (boxes.busy() || !boxNearTarget(w, t, tr, near)) {
                if (boxes.tickNearInFight(h.x(), h.y(), near)) {
                    attacker.tick(false);
                    status = "Gates " + g.name() + ": fight, collecting " + boxes.currentName() + (ebgGate ? ebgWave(w) : waveText(st, g));
                    return;
                }
            }
            attacker.tick(true);
            status = chromin.farming(gs, g, w) ? chrominStatus(g, w, st)
                    : "Gates " + g.name() + ": fight" + (ebgGate ? ebgWave(w) : waveText(st, g));
            return;
        }
        // between the waves: the boxes about
        double radius = num(settings(), "boxRadius", 1_500);
        if (boxes.tick(h.x(), h.y(), radius)) {
            quietSince = 0;
            status = "Gates " + g.name() + ": collecting " + boxes.currentName();
            return;
        }
        if (quietSince == 0) {
            quietSince = now;
        }
        kamikaze.waiting(); // between waves: the next one's start is primed (the reference behaviour)
        boolean quiet = ms(now - quietSince) > QUIET_MS;
        // ζ as a simple galaxy gate: the portal taken at once when no NPC at all is on the map (not only
        // none to attack) and no box is left — no quiet wait
        boolean ready = "zeta".equals(g.key()) ? w.ships().values().stream().noneMatch(WorldSnapshot.Ship::npc) : quiet;
        if (ebgGate) {
            // EBG between the waves: the boosters (the best booster selected); the brake's exit — home portal
            eternal.boosters(ebg(), w);
            WorldSnapshot.Portal out = quiet ? eternal.exit(ebg(), w) : null;
            if (out != null) {
                jumpInto(w, out, now);
                status = "Eternal gate: brake «exit» — home";
                return;
            }
        }
        // a portal of the gate: the next stage (ABG), the next map (ζ); home only once the gate is done (or Trinity)
        WorldSnapshot.Portal next = w.portals().values().stream().filter(p -> p.designId() != GateCatalog.HOME_PORTAL)
                .min(java.util.Comparator.comparingDouble(p -> Math.hypot(p.x() - h.x(), p.y() - h.y()))).orElse(null);
        WorldSnapshot.Portal home = w.portals().values().stream().filter(p -> p.designId() == GateCatalog.HOME_PORTAL)
                .min(java.util.Comparator.comparingDouble(p -> Math.hypot(p.x() - h.x(), p.y() - h.y()))).orElse(null);
        boolean done = completed || g.builderId() == 0 && home != null && ms(now - enteredAt) > 60_000
                && (!fiestaGate || fiestaWave >= g.waves());
        if (fiestaGate) {
            next = null; // as the reference plugin: no next map in Fiesta; home only after the last wave, else the server's own
        }
        boolean any = GateCatalog.genericGate(g);
        boolean noPortals = any && !genericGateSettings().path("jumpToNextMap").asBoolean(false);
        if (noPortals) {
            next = null; // the generic gates' jumpToNextMap off: no portal taken, the server sends the ship home
            home = null;
        } else if (done && home == null && w.portals().size() == 1) {
            // the next portal rule: one portal — that one (κ's way out, its type unknown)
            home = w.portals().values().iterator().next();
        }
        if (ready && next != null && !done && on(settings(), "holdBeforePortal", false)) {
            // a safe moment for a new build: the stage over, nothing about, the next not begun (between the
            // waves, before the jump into the portal, is the ideal place for a restart)
            tellOnce("Gates " + g.name() + ": stage done — waiting before the portal (hold before the portal)");
            ctx.nav().stop();
            status = "Gates " + g.name() + ": waiting before the portal";
            return;
        }
        if (ready && next != null && !done) {
            tellOnce("Gates " + g.name() + ": portal (type " + next.designId() + ") — moving on");
            jumpInto(w, next, now);
            status = "Gates " + g.name() + ": to the next portal";
            return;
        }
        if (ready && done) {
            if (home != null) {
                tellOnce("Gates " + g.name() + ": done — home by the portal");
                jumpInto(w, home, now);
                status = "Gates " + g.name() + ": home";
                return;
            }
            if (!noPortals && ms(now - Math.max(completedSeen, quietSince)) > OUT_WAIT_MS) {
                Runnable r = refresh;
                if (r != null) {
                    log.info("Gates {} cleared, no portal home — relogging", g.name());
                    completedSeen = now + 120_000L * 1_000_000; // not again while the login goes
                    Thread.ofVirtual().name("refresh").start(r);
                }
            }
            status = "Gates " + g.name() + ": completed";
            return;
        }
        // nothing yet: the next wave comes — the move to centre: to (centre − 500, centre − 500), within 250
        // it stops, in the run configuration (useRunConfig)
        double[] cc = ebgGate ? eternal.centre() : centre(w);
        double wx = cc[0] - WAIT_OFFSET;
        double wy = cc[1] - WAIT_OFFSET;
        if (fast != null) {
            // a start position: the wave waited for at its share of the map (ABG 33 % / 28 % → 6 930, 3 668)
            orbit.world.maps.MapCatalog.MapInfo m = ctx.maps().info(h.mapId());
            double[] sp = fast.start(m.width(), m.height());
            wx = sp[0];
            wy = sp[1];
        }
        ctx.ship().want(c.general().run());
        if (stuck(w, cc, now)) {
            status = "Gates " + g.name() + ": waiting long for the wave" + (ebgGate ? ebgWave(w) : waveText(st, g));
            return;
        }
        if (any && !genericGateSettings().path("moveToCenter").asBoolean(false)) {
            // the generic gates' moveToCenter off: the next wave waited for where the ship is
            if (!ctx.nav().idle()) {
                ctx.nav().stop();
            }
            ctx.nav().tick();
            status = "Gates " + g.name() + ": waiting for the wave" + waveText(st, g);
            return;
        }
        if (Math.hypot(wx - h.x(), wy - h.y()) > WAIT_NEAR) {
            if (ctx.nav().idle() || ctx.nav().destination().x() != wx || ctx.nav().destination().y() != wy) {
                ctx.nav().moveTo(wx, wy, false);
            }
        } else if (!ctx.nav().idle()) {
            ctx.nav().stop();
        }
        ctx.nav().tick();
        status = "Gates " + g.name() + ": waiting for the wave" + (ebgGate ? ebgWave(w) : waveText(st, g));
    }

    /** The distance from the ship to the nearest NPC it could fight, infinity when none. */
    private static double nearestNpc(BotConfig c, WorldSnapshot w) {
        WorldSnapshot.Hero h = w.hero();
        return w.ships().values().stream().filter(s -> Targets.attackable(c, s, h.mapId()))
                .mapToDouble(s -> s.distanceTo(h.x(), h.y())).min().orElse(Double.POSITIVE_INFINITY);
    }

    static final double WAIT_OFFSET = 500;
    static final double WAIT_NEAR = 250;
    /** The stuck-in-gate timer in minutes (1): waiting still so long — refresh; again — to (centre x, 0). */
    static final long STUCK_MS = 60_000;
    private long stillSince;
    private int stuckStep;

    /** The stuck-in-gate handling; true while it steers the ship. */
    private boolean stuck(WorldSnapshot w, double[] cc, long now) {
        WorldSnapshot.Hero h = w.hero();
        if (stuckStep == 2) {
            if (Math.hypot(cc[0] - h.x(), h.y()) > 50) {
                if (ctx.nav().idle()) {
                    ctx.nav().moveTo(cc[0], 0, false);
                }
                ctx.nav().tick();
                return true;
            }
            stuckStep = 0;
            stillSince = now + STUCK_MS * 1_000_000L; // there: again after twice the time (the reference re-arms 2 N)
            return false;
        }
        if (!ctx.nav().idle()) {
            stillSince = 0;
            return false;
        }
        long from = Math.max(stillSince == 0 ? now : stillSince, quietSince);
        stillSince = from;
        if (now - from < STUCK_MS * 1_000_000L) {
            return false;
        }
        stillSince = now;
        if (stuckStep == 0) {
            stuckStep = 1;
            Runnable r = refresh;
            log.info("In the gates {} s no wave — relogging", STUCK_MS / 1000);
            if (r != null) {
                Thread.ofVirtual().name("refresh").start(r);
            }
            return false;
        }
        stuckStep = 2;
        log.info("Still no wave in the gates — flying to the top edge");
        return true;
    }

    /**
     * The farmer's status as a common «Chromin Farmer | Lives | Status | Chromins | Bought lives».
     */
    private String chrominStatus(GateCatalog.Gate g, WorldSnapshot w, WorldSnapshot.Gate st) {
        WorldSnapshot.Chromin ch = w.gates().chromin();
        return "Gates " + g.name() + ": chromin farm — " + chromin.state() + wave(st) + ", chromin " + (long) ch.current()
                + " of " + (long) ch.max() + ", deaths " + chromin.deaths() + ", lives bought "
                + livesBought.getOrDefault(g.key(), 0);
    }

    private static String ebgWave(WorldSnapshot w) {
        int wv = w.gates().eternal().wave();
        return wv > 0 ? ", wave " + wv : "";
    }

    /** The wave said in a status line: the builder's, Fiesta's from the NPCs' names with the level. */
    private String waveText(WorldSnapshot.Gate st, GateCatalog.Gate g) {
        if (g != null && GateCatalog.FIESTA.equals(g.key())) {
            int level = fiestaLevelOf(ctx.world().get().hero().mapId());
            return (fiestaWave > 0 ? ", wave " + fiestaWave + " of " + g.waves() : "") + (level > 0 ? ", level " + level : "");
        }
        return wave(st);
    }

    private static String wave(WorldSnapshot.Gate st) {
        return st != null && st.wave() > 0 ? ", wave " + st.wave() + (st.lives() > 0 ? ", lives " + st.lives() : "") : "";
    }

    /** Back out of a gate: done, or a life lost (the revive is the runner's). */
    private void gateLeft(WorldSnapshot w) {
        GateCatalog.Gate g = GateCatalog.byKey(inGate);
        WorldSnapshot.Gate st = g != null && g.builderId() != 0 ? w.gates().gate(g.builderId()) : null;
        chromin.left(st != null && st.completedNanos() > enteredAt);
        if (g != null && GateCatalog.FIESTA.equals(g.key())) {
            fiestaLeft(g);
        } else if (g != null) {
            ctx.stats().gate(g.name(), "deaths", ctx.stats().deaths.get() - deathsAtEnter);
            if (st != null && st.completedNanos() > enteredAt) {
                log.info("From the gates {} exited — cleared", g.name());
            } else if (st != null && st.lives() > 0) {
                log.info("From the gates {} exited, lives {} — will be back", g.name(), st.lives());
            } else {
                log.info("From the gates {} exited", g.name());
            }
        }
        inGate = null;
        lastWave = -1;
        endHeld = false;
        heldMode = null;
        ctx.ship().hold(null, 0); // out of the gate: the modes as the config says
        toRefinery = true;
        attacker.gateStyle(null);
        attacker.fastStyle(null);
        attacker.forceLaser(null);
        trinityDiff = 0;
        trinityLaserTold = null;
        fiestaWave = 0;
        fiestaMap = 0;
        stillSince = 0;
        stuckStep = 0;
        infoAskedAt = Long.MIN_VALUE / 2; // the builder's state again: lives, parts after it
        attacker.clear();
        boxes.clear();
    }

    // ---- helpers ----

    private void show(String s) {
        status = s;
        tell(s);
    }

    private void tell(String s) {
        if (!s.equals(told)) {
            told = s;
            log.info(s);
        }
    }

    private String onceTold = "";

    private void tellOnce(String s) {
        if (!s.equals(onceTold)) {
            onceTold = s;
            log.info(s);
        }
    }

    private static boolean on(JsonNode s, String key, boolean def) {
        JsonNode n = s.path(key);
        return n.isBoolean() ? n.asBoolean() : def;
    }

    private static double num(JsonNode s, String key, double def) {
        JsonNode n = s.path(key);
        return n.isNumber() ? n.asDouble() : def;
    }

    private static long ms(long nanos) {
        return nanos / 1_000_000;
    }
}
