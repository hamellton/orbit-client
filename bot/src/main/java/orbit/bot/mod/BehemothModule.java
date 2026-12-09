package orbit.bot.mod;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import orbit.bot.run.BotContext;
import orbit.bot.run.BotModule;
import orbit.config.BotConfig;
import orbit.world.Health;
import orbit.world.WorldSnapshot;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Mindfire Behemoth, solo, as a reference «Mindfire Behemoth» module does it (its settings from the {@code BEHEMOTH}
 * section of a real reference profile {@code behe.json}):
 * <ul>
 *   <li>the BL maps in turn ({@code maps}, the reference firstMap/secondMap/thirdMap); on each a safe point near the
 *       behemoth's spawn to wait on (from a reference spawn table, then the spawns the bot has seen);</li>
 *   <li>its times: each one seen and each death in sight is remembered ({@link SpawnMemory}, per account); the map
 *       whose behemoth comes soonest is chosen, the flight there counted; one never seen costs a minute more;</li>
 *   <li>no behemoth {@code changeMapSeconds} after the arrival (or after it was due): the next map;</li>
 *   <li>the behemoth (any owner — others' damage counts too) is fought by its row in the NPC list (A-BL, Drill, radius,
 *       RSB, HP Link); EMP-01 below {@code empPercent} of the hull, ISH-01 below {@code ishPercent};</li>
 *   <li>after the kill its box ({@code collectBox}) in the box mode ({@code collectBoxConfig}, {@code collectBoxFormation});</li>
 *   <li>while waiting: other NPCs only when they shoot at us ({@code defenceMode}) or all ({@code killOthers}).</li>
 * </ul>
 * Settings: config section {@code modules.behemoth}.
 */
public final class BehemothModule implements BotModule {

    private static final Logger log = LoggerFactory.getLogger(BehemothModule.class);

    public static final java.nio.file.Path DEFAULT_FILE = java.nio.file.Path.of("local", "behemoth-spawns.json");
    /** The BL maps: 1-BL, 2-BL, 3-BL. */
    public static final List<Integer> BL_MAPS = List.of(306, 307, 308);
    /**
     * Where to wait and where it spawns (the reference spawn table, «confirmed in-game», minimap units × 100); the spawns the
     * bot sees replace these.
     */
    static final Map<Integer, int[]> WAIT = Map.of(306, new int[] {19_100, 7_900}, 307, new int[] {5_200, 5_700},
            308, new int[] {5_700, 2_600});
    static final Map<Integer, int[]> SPAWN = Map.of(306, new int[] {19_400, 5_800}, 307, new int[] {6_900, 5_000},
            308, new int[] {4_700, 3_900});
    /** The behemoth's spawn on a BL map as the program knows it (the reference table), {@code null} off them — for the zones tab. */
    public static int[] defaultSpawn(int map) {
        int[] p = SPAWN.get(map);
        return p == null ? null : p.clone();
    }

    /** The program's own wait point of a BL map (no {@code waitPoints} entry), {@code null} off them. */
    public static int[] defaultWait(int map) {
        int[] p = WAIT.get(map);
        return p == null ? null : p.clone();
    }

    /** From one spawn to the next (reference values: 900 s, ~15 min) until the bot has seen its own. */
    static final long DEFAULT_RESPAWN_MS = 15 * 60_000L;
    /** A flight to another BL map, roughly (a reference travel time: 130 s for the longest). */
    static final long TRAVEL_MS = 90_000;
    /** A map whose behemoth time is not known: a sure one by the clock wins unless this much later. */
    static final long UNKNOWN_PENALTY_MS = 60_000;
    /** A behemoth that vanishes this close was killed (farther, it may just have left the view). */
    static final double SEEN_DYING = 2_500;
    /** Its box drops a moment after the kill; looked for this long (reference: 5 s to appear, 20 s at most). */
    static final long BOX_APPEAR_MS = 5_000;
    static final long BOX_MAX_MS = 20_000;
    /** Close enough to the wait point (reference wait point radius 200). */
    static final double ARRIVE = 250;
    /** NPCs fought while waiting: within this of the wait point. */
    static final double LEASH = 1_500;

    private final BotContext ctx;
    private final SpawnMemory memory;
    private final Attacker attacker;
    private final BoxPicker boxes;
    private final long wallBase = System.currentTimeMillis();
    private final long nanoBase;
    /** Behemoths in sight: id → last position. */
    private final Map<Integer, int[]> seen = new HashMap<>();
    private int seenMap;
    /** Maps where the wait ran out with no behemoth (wall ms). */
    private final Map<Integer, Long> emptyAt = new HashMap<>();
    private int chosen;
    private long arrivedAt;
    private long waitUntil;
    /**
     * The map whose wait is counting and since when: a fight by the wait point takes the ship off it and back, and the
     * wait goes on — it does not start again (live 2026-11-13, 2-BL: Impulse II by the point, the 30 s
     * started afresh after each fight).
     */
    private int waitMap;
    private int reachedMap;
    private long reachedAt;
    /** The locator's «nothing» counts when it comes this long after the ship got to the wait point. */
    static final long LOCATOR_AT_POINT_MS = 3_000;
    /** The second «nothing» at least this long after the first. */
    static final long LOCATOR_AGAIN_MS = 4_000;
    private long noneFirst;
    private long waitStarted;
    private boolean onBehemoth;
    private int[] deadAt;
    /** The map {@link #deadAt} is on. */
    private int deadMap;
    private long deadAtNanos;
    private long checkAt;
    private String status = "Behemoth";
    /** Fights with players: defence, the group's, enemies, the black list (all off unless the config says). */
    private final PlayerFight players;
    /** Maps skipped until then (wall ms): too many deaths there, or too many enemies by the behemoth. */
    private final Map<Integer, Long> skipUntil = new HashMap<>();
    /** Deaths by the behemoth of a map since its last death in sight. */
    private final Map<Integer, Integer> deathsAt = new HashMap<>();
    private int lastDeaths = -1;
    private int fightMap;
    private long fightMapAt;
    private boolean trainTold;
    private String leaderTold;
    /** Learned flights between maps, "from>to" → ms (from leaving to the wait point). */
    private final Map<String, Long> travel = new HashMap<>();
    private int departFrom;
    private long departAt;
    private int departDeaths;
    /** A fight since the departure: the flight's time is not learned (live 2026-11-13: 2 min 23 s, not ~1). */
    private boolean foughtOnTheWay;
    private boolean noCloakTold;
    /**
     * A flight longer is not learned: a repair or a death was on the way (live 2026-11-13: "1-BL → 2-BL: 3 min
     * 58 s" with a death in between, against 1 min 25 s).
     */
    static final long TRAVEL_LEARN_MAX_MS = 140_000; // reference: 70 or 130 s; longer had a detour from players
    private boolean holdTold;
    /** The pet's combat beacon before the spawn ({@code beaconBeforeSeconds}). */
    private boolean beaconOn;
    private long cloakAskedAt = Long.MIN_VALUE / 2;
    /** Uses in a row that brought no cloak (the charge spent); and since when cloak use rests after them. */
    private int cloakMisses;
    private long cloakRestUntil = Long.MIN_VALUE / 2;
    private double cloakCounterAtUse = -1;
    /** A use no sooner than this after the last (each use is a charge). */
    static final long CLOAK_GAP_NS = 60_000_000_000L;
    /** The server's invisibility line comes within this after a use that worked. */
    static final long CLOAK_ANSWER_NS = 5_000_000_000L;
    /** This many uses in a row without a cloak — cloak use rests for {@link #CLOAK_REST_NS}. */
    static final int CLOAK_MISSES = 2;
    static final long CLOAK_REST_NS = 5 * 60_000_000_000L;
    /** The uridium reward of a kill ({@code rewardUridium}): the last balance, the last behemoth seen here. */
    private double lastUri = -1;
    private long behemothSeenAt;
    private int behemothSeenMap;
    private int[] behemothSeenAtPos;
    private long killedAt;
    private boolean killCounted;
    /** The behemoth's number for the pet's enemy locator (the game's NPC number: Mindfire Behemoth 178). */
    public static final int BEHEMOTH_NPC = 178;
    /** A locator answer this fresh counts; one sooner than this after coming to the map is still about the last map. */
    static final long LOCATOR_FRESH_MS = 6_000;
    static final long LOCATOR_SETTLE_MS = 5_000;
    private long mapEnteredNanos;
    private String locatorTold = "";
    private long noneHandled;
    /**
     * Leave this long before the flight says (a turn, a slow start, a detour): live 2026-11-16 a 2-BL → 3-BL
     * flight took 1:12 or 1:54 by where it started, 5 s were too few and a train had the behemoth before the ship came.
     */
    static final long LEAD_MS = 20_000;

    /**
     * How early to be on the behemoth's map: the near point's time ({@code closeBeforeSeconds}) and the flight across the
     * map from the portal to it (live 2026-11-14, 1-BL: on the map 21 s before it came, 4 600 off it when it
     * came — it lived 16 s).
     */
    private long lead() {
        long close = (long) number(settings(), "closeBeforeSeconds", 0) * 1_000;
        return close > 0 ? close + (long) number(settings(), "crossMapSeconds", 35) * 1_000 : LEAD_MS;
    }
    /** The locator's last point is kept this long through its «nothing» (reference: 10 s). */
    static final long LOCATOR_GRACE_MS = 10_000;
    private int[] lastPoint;
    private long lastPointNs;
    /** Flying to the behemoth the locator shows: no circles kept off on the way (the trains stand round it). */
    private volatile boolean toBehemoth;
    private long approachToldAt = Long.MIN_VALUE / 2;

    public BehemothModule(BotContext ctx, SpawnMemory memory) {
        this.ctx = ctx;
        this.memory = memory;
        this.attacker = new Attacker(ctx);
        this.boxes = new BoxPicker(ctx);
        this.nanoBase = ctx.now();
        this.players = new PlayerFight(ctx);
        this.heat = ctx.dataDir() == null ? EnemyHeat.inMemory()
                : EnemyHeat.open(ctx.dataDir().resolve("behemoth-heat.json"));
    }

    private final EnemyHeat heat;
    private long heatAt = Long.MIN_VALUE / 2;
    private int[] lastPos;
    /** Enemies seen are put on the heat map this often. */
    static final long HEAT_EVERY_NS = 2_000_000_000L;
    /** The ship's death weighs as much as so many sightings. */
    static final double DEATH_HEAT = 40;
    /** The safe spot keeps this far from every portal of the map. */
    static final double SAFE_PORTAL_KEEP = 2_000;
    /** Below this much learned on a map the heat is not trusted yet. */
    static final double HEAT_ENOUGH = 300;

    /** The enemies in sight to the heat map; the ship's place kept for its death. */
    private void learnHeat(WorldSnapshot w, WorldSnapshot.Hero h) {
        JsonNode s = settings();
        if (!on(s, "learnSafeSpot", false) || !maps(s).contains(h.mapId()) || h.id() == 0 || w.death() != null) {
            return;
        }
        lastPos = new int[] {h.mapId(), h.x(), h.y()};
        long now = ctx.now();
        if (now - heatAt < HEAT_EVERY_NS) {
            return;
        }
        heatAt = now;
        java.util.Set<Integer> group = PlayerFight.group(w);
        List<String> black = names(s, "blacklist");
        for (WorldSnapshot.Ship e : w.ships().values()) {
            if (PlayerFight.enemy(e, h, group, black)) {
                heat.add(h.mapId(), e.x(), e.y(), 1);
            }
        }
        heat.saveSometimes(now);
    }

    private final Map<Integer, int[]> safeSpots = new HashMap<>();
    private final Map<Integer, Long> safeSpotAt = new HashMap<>();

    /**
     * {@code learnSafeSpot}: the place to wait where the enemies have been seen least (and the ship killed least), 1 500 …
     * 3 000 off the spawn with a clear line to it, the nearer of two equal ones; {@code null} while too little is known.
     * Looked at again once a minute.
     */
    int[] safeSpot(int map) {
        if (heat.total(map) < HEAT_ENOUGH) {
            return null;
        }
        Long at = safeSpotAt.get(map);
        if (at != null && ctx.now() - at < 60_000_000_000L && safeSpots.containsKey(map)) {
            return safeSpots.get(map);
        }
        WorldSnapshot w = ctx.world().get();
        if (w.zones().isEmpty()) {
            return null; // the walls not known yet
        }
        orbit.bot.nav.PathFinder pf = orbit.bot.nav.PathFinder.of(w, ctx.maps(), false);
        orbit.world.maps.MapCatalog.MapInfo info = ctx.maps().info(map);
        int width = info.width() > 0 ? info.width() : 21_000;
        int height = info.height() > 0 ? info.height() : 13_100;
        int[] sp = spawnPoint(map);
        BotConfig.Zones zones = ctx.config().get().zones().get(map);
        BotConfig.ZoneGrid avoided = zones == null ? null : zones.avoided();
        double total = heat.total(map);
        int[] best = null;
        double bestCost = Double.MAX_VALUE;
        double bestHeat = 0;
        for (int r = 1_500; r <= 3_000; r += 250) {
            for (int i = 0; i < 36; i++) {
                double a = 2 * Math.PI * i / 36;
                int[] p = {(int) (sp[0] + r * Math.cos(a)), (int) (sp[1] + r * Math.sin(a))};
                if (p[0] < 600 || p[1] < 600 || p[0] > width - 600 || p[1] > height - 600
                        || avoided != null && avoided.contains(p[0], p[1], width, height)
                        || !pf.free(p[0], p[1]) || !pf.clear(p[0], p[1], sp[0], sp[1])) {
                    continue;
                }
                if (fromPortals(map, p) < SAFE_PORTAL_KEEP || fromPaths(map, sp, p) < PATH_KEEP) {
                    continue; // portals and the trains' ways are where offenders and trains pass
                }
                double near = heat.around(map, p[0], p[1], 3_000);
                // a share of the map's heat, and a little for the way to the spawn
                double cost = near / total * 100 + (r - 1_500) / 1_000.0;
                if (cost < bestCost) {
                    bestCost = cost;
                    best = p;
                    bestHeat = near;
                }
            }
        }
        safeSpotAt.put(map, ctx.now());
        if (best != null) {
            int[] was = safeSpots.put(map, best);
            if (was == null || Math.hypot(was[0] - best[0], was[1] - best[1]) > 400) {
                log.info("{}: waiting where the fewest enemies were seen — {}/{} ({} from the spawn point, nearby {} of {} marks)",
                        info.name(), best[0] / 100, best[1] / 100, (int) Math.hypot(best[0] - sp[0], best[1] - sp[1]),
                        (int) bestHeat, (int) total);
            }
        }
        return best;
    }

    private JsonNode settings() {
        return ctx.config().get().modules().get(BotConfig.Module.BEHEMOTH.key());
    }

    @Override
    public String status() {
        return status;
    }

    /** Wall-clock milliseconds on the bot's clock (a fake clock in tests). */
    public long wallMs() {
        return wallBase + (ctx.now() - nanoBase) / 1_000_000;
    }

    @Override
    public int workingMap() {
        WorldSnapshot.Hero h = ctx.world().get().hero();
        if (h.id() == 0 || h.mapId() == 0) {
            return 0; // not in game yet: where the ship is decides the choice
        }
        if (chosen == 0) {
            chosen = choose(h.mapId(), 0);
        }
        if (holding(h.mapId()) && !leftSkipped(h.mapId())) {
            return h.mapId();
        }
        if (chosen != h.mapId() && departFrom != h.mapId()) {
            departFrom = h.mapId(); // the flight starts: its time is learned on arrival
            departAt = wallMs();
            departDeaths = ctx.stats().deaths.get();
            foughtOnTheWay = false;
            holdTold = false;
        }
        return chosen;
    }

    /**
     * {@code arriveOnTime} (a reference log: «due in 129s, travel 130s, lead 0s»): the next map's behemoth is due
     * later than the flight there takes — stay on this map (by its wait point) until it is time to go, rather than
     * wait by the spawn in sight of everybody.
     */
    private boolean holding(int here) {
        if (boxRunTo == here) {
            boxRunTo = 0; // the box run's map reached: its boxes, then the choice as on any wait
        }
        if (chosen == 0 || chosen == here || boxRunTo == chosen || !on(settings(), "arriveOnTime", false)
                || !maps(settings()).contains(here)) {
            return false;
        }
        long wall = wallMs();
        long due = dueAt(chosen, wall);
        return due > 0 && due - wall > travelMs(here, chosen) + lead();
    }

    /**
     * The flight between two maps: learned, else {@link #TRAVEL_MS} a jump on the way (live 2026-11-13: from
     * the base 2-8 the ship went to 1-BL through 2-BL — the same 90 s to each made the first in the list win).
     */
    long travelMs(int from, int to) {
        if (from == to) {
            return 0;
        }
        Long learned = travel.get(from + ">" + to);
        if (learned != null) {
            return learned;
        }
        WorldSnapshot.Hero h = ctx.world().get().hero();
        int jumps = 1;
        try {
            jumps = Math.max(1, orbit.bot.nav.Router.route(ctx.maps(), from, h.x(), h.y(), to, h.factionId(),
                    h.level() > 0 ? h.level() : Integer.MAX_VALUE).size());
        } catch (RuntimeException e) {
            // no route known: one jump
        }
        return TRAVEL_MS * jumps;
    }

    @Override
    public boolean busy() {
        return attacker.targetId() != 0 && onBehemoth || players.targetId() != 0;
    }

    /**
     * {@code trainMode} by the behemoth: the offenders' circles do not take the ship away (live 2026-11-13:
     * "DoWarBoy near, leaving" in the behemoth's fight, the train config says to stay).
     */
    /** A planned new login waits till the next behemoth is at least this far off. */
    static final long CALM_SPARE_MS = 150_000;

    /**
     * Calm for a planned new login (one every 40 minutes, only in a calm moment with the behemoth more than 2–3 minutes
     * off): no fight, no behemoth on the way or in the list, no box being taken, and
     * every known behemoth more than {@link #CALM_SPARE_MS} off.
     */
    @Override
    public boolean calm() {
        return freeFor(CALM_SPARE_MS);
    }

    @Override
    public boolean freeFor(long ms) {
        if (attacker.targetId() != 0 || onBehemoth || toBehemoth || behemothListed || boxes.busy()
                || players.targetId() != 0) {
            return false;
        }
        long wall = wallMs();
        for (int m : maps(settings())) {
            long due = dueAt(m, wall);
            if (due > 0 && due - wall < ms) {
                return false;
            }
        }
        return true;
    }

    /**
     * {@code cloakRefill} (an automatic cloak craft): the cloak CPU empty — in a free
     * window to the own x-8 for a new one, crafted ({@code cloakCraft}, {@code cloakCraftAmount}) when there is no
     * spare. Only with {@code useCloak}.
     */
    @Override
    public orbit.bot.run.CloakPlan cloakPlan() {
        JsonNode s = settings();
        if (!on(s, "useCloak", false) || !on(s, "cloakRefill", false)) {
            return null;
        }
        return new orbit.bot.run.CloakPlan(on(s, "cloakCraft", true), (int) number(s, "cloakCraftAmount", 1));
    }

    /**
     * {@code petLasersOff} (on the behemoth the pet's lasers come off if it has any: they could cost honor): on by
     * default.
     */
    @Override
    public boolean petLasersOff() {
        return on(settings(), "petLasersOff", true);
    }

    @Override
    public void resumed() {
        // the box being taken is chosen again (its fly-to was given by the click's route), the navigator asked anew
        boxes.clear();
        ctx.nav().stop();
    }

    @Override
    public boolean holdsGround() {
        // and on the way to it and to its beacon (live 2026-11-14, 2-BL: the navigator led to the behemoth,
        // the escape from the train round it took the ship away — 3 400 → 5 400 in 5 s)
        return (onBehemoth || toBehemoth || beaconOn || closing) && on(settings(), "trainMode", false)
                || pushThrough(settings(), ctx.world().get());
    }

    @Override
    public int fightTarget() {
        return players.targetId() != 0 ? players.targetId() : attacker.targetId();
    }

    /**
     * In the behemoth's fight: HP Link (its row's flag) while the hull is below {@code hpLinkPercent} (as a reference
     * PET hpLinkMinPercent; 0 = always), otherwise the combat beacon ({@code usePetCombatBeacon}).
     */
    /** A pet mode asked for a moment in a player fight (mega mine, sacrificial flame), -1 none; till when. */
    private volatile int heldGear = -1;
    private volatile long heldUntil;
    private long megaMineAt = Long.MIN_VALUE / 2;
    private long sacrificeAt = Long.MIN_VALUE / 2;
    /** How long a support pet mode is held once asked, and the least time between two of the same. */
    static final long PET_SUPPORT_HOLD_NS = 5_000_000_000L;
    static final long PET_SUPPORT_GAP_NS = 30_000_000_000L;

    /**
     * Following: the pet's mega mine (G-MM1, {@code supportMegaMine}) with at least {@code supportMineEnemies} enemy
     * players within 500, its sacrificial flame (G-FS1, {@code supportSacrifice}) with the ship's shield below
     * {@code supportSacrificePercent} — in a fight with a player; the mode held a few seconds, then the usual one again.
     */
    private int supportPetGear(JsonNode s) {
        long now = ctx.now();
        if (heldGear >= 0 && now < heldUntil) {
            return heldGear;
        }
        heldGear = -1;
        if (players.targetId() == 0) {
            return -1;
        }
        WorldSnapshot w = ctx.world().get();
        WorldSnapshot.Hero h = w.hero();
        double shield = h.health().shieldPercent();
        if (on(s, "supportSacrifice", false) && shield >= 0 && shield * 100 < number(s, "supportSacrificePercent", 50)
                && now - sacrificeAt > PET_SUPPORT_GAP_NS) {
            sacrificeAt = now;
            log.info("Support: pet «Sacrificial flame» — shield {}%", Math.round(shield * 100));
            return hold(orbit.protocol.gen.PetGearTypeModule.PETGEARTYPE_FRIENDLY_SACRIFICE, now);
        }
        int near = PlayerFight.enemiesNear(w, h);
        if (on(s, "supportMegaMine", false) && near >= Math.max(1, (int) number(s, "supportMineEnemies", 1))
                && now - megaMineAt > PET_SUPPORT_GAP_NS) {
            megaMineAt = now;
            log.info("Support: pet «Mega mine» — enemies within 500: {}", near);
            return hold(orbit.protocol.gen.PetGearTypeModule.PETGEARTYPE_MEGA_MINE, now);
        }
        return -1;
    }

    private int hold(int gear, long now) {
        heldGear = gear;
        heldUntil = now + PET_SUPPORT_HOLD_NS;
        return gear;
    }

    @Override
    public int petGear() {
        int support = supportPetGear(settings());
        if (support >= 0) {
            return support;
        }
        if (beaconOn && !onBehemoth) {
            return orbit.protocol.gen.PetGearTypeModule.PETGEARTYPE_COMBAT_BEACON;
        }
        if (!onBehemoth) {
            return attacker.fighting(BotConfig.NpcFlag.HP_LINK) ? orbit.protocol.gen.PetGearTypeModule.PETGEARTYPE_HP_LINK : -1;
        }
        JsonNode s = settings();
        double hp = ctx.world().get().hero().health().hpPercent();
        double linkBelow = percent(s, "hpLinkPercent", 0);
        boolean link = attacker.fighting(BotConfig.NpcFlag.HP_LINK) && (linkBelow <= 0 || hp >= 0 && hp < linkBelow);
        if (link) {
            return orbit.protocol.gen.PetGearTypeModule.PETGEARTYPE_HP_LINK;
        }
        return on(s, "usePetCombatBeacon", false) ? orbit.protocol.gen.PetGearTypeModule.PETGEARTYPE_COMBAT_BEACON : -1;
    }

    /**
     * {@code useLocator} (a behemoth on the map is among the locator's choices): the pet's
     * enemy locator on the behemoth while there is none in sight — a point: it is on this map, fly to it; "nothing": it
     * is not, on to the next map at once instead of waiting.
     */
    @Override
    public int petLocator() {
        return on(settings(), "useLocator", false) && !onBehemoth ? BEHEMOTH_NPC : 0;
    }

    /** {@code petOnlyOnBehemoth}: out while a behemoth is in sight, in otherwise. */
    @Override
    public Boolean petOut() {
        if (beaconOn || on(settings(), "useLocator", false)) {
            return true;
        }
        if (!on(settings(), "petOnlyOnBehemoth", false)) {
            return null;
        }
        return onBehemoth || findBehemoth(ctx.config().get(), ctx.world().get()) != null;
    }

    @Override
    public void pause() {
        attacker.clear();
        players.clear();
        boxes.clear();
        arrivedAt = 0;
        // the spawn circle stays: escapes and the way off the map keep off the spawn too (it is per map)
    }

    @Override
    public void observe() {
        WorldSnapshot w = ctx.world().get();
        watch(w);
        countDeaths();
        if (pushThrough(settings(), w) && attacker.targetId() == 0 && w.death() == null && w.hero().id() != 0) {
            attacker.empUnderFire(w); // off the fight: on the way to the map or the spawn, the way goes on
        }
    }

    /**
     * {@code pushThrough} in {@code trainMode}: on the module's maps a train shooting the ship does not turn it away —
     * EMP-01 and on to the spawn (a reference behaviour never runs either).
     */
    private boolean pushThrough(JsonNode s, WorldSnapshot w) {
        return on(s, "trainMode", false) && on(s, "pushThrough", false) && maps(s).contains(w.hero().mapId());
    }

    @Override
    public void tick() {
        BotConfig c = ctx.config().get();
        JsonNode s = settings();
        WorldSnapshot w = ctx.world().get();
        WorldSnapshot.Hero h = w.hero();
        watch(w);
        countDeaths();
        skipsEnded(h);
        relearnCheck(s, wallMs());
        WorldSnapshot.Ship b = findBehemoth(c, w);
        boolean saved = on(s, "powersForBehemoth", false);
        if (saved && b == null) {
            // ability, ISH and EMP only on the behemoth — never spent on an Impulse before it comes
            attacker.setAbilityPlan(Attacker.AbilityPlan.OFF);
        } else {
            attacker.setAbilityPlan(new Attacker.AbilityPlan(on(s, "useEmp", true), percent(s, "empPercent", 35),
                    on(s, "useIsh", true), percent(s, "ishPercent", 60),
                    on(s, "usePrismatic", false) ? percent(s, "prismaticPercent", 50) : -1,
                    on(s, "useSpearheadJamx", false) ? number(s, "jamxDistance", 750) : -1,
                    saved ? (int) number(s, "threatPlayers", 3) : 0, false, on(s, "prismaticAtStart", false),
                    (long) number(s, "empAfterIshSeconds", 3) * 1_000, on(s, "empOnlyPlayers", true),
                    on(s, "abilityAtStart", false), on(s, "empThenIsh", false)));
        }
        players.support(s); // rockets and mines in a fight with a player, by the support settings (off by default)
        if (fightPlayers(c, s, w, b)) {
            return;
        }
        if (b != null && skipped(h.mapId())) {
            b = null; // given up here until it comes again: on to another map
            if (chosen == h.mapId()) {
                chosen = choose(h.mapId(), h.mapId());
            }
        }
        if (b != null) {
            spawnCircle = null; // to the behemoth itself
            if (!onBehemoth) {
                log.info("Behemoth on the map — heading to it ({} from us, HP {})", (int) b.distanceTo(h.x(), h.y()), hp(b));
                onBehemoth = true;
                fightSeenAt = ctx.now();
            }
            deadAt = null;
            arrivedAt = 0;
            beaconOn = false;
            fightMap = h.mapId();
            fightMapAt = ctx.now();
            if (attacker.targetId() != b.id()) {
                attacker.target(b);
            }
            // v2: an earlier behemoth's boxes by it are picked up in the fight even with others there — the boxes are
            // personal, the ship flies straight through trains anyway (the chosen behaviour since 2026-12-04; live that day,
            // 3-BL 11:55: a box at 46/39, «strangers 10 — standing on the other side», picked up only after the fight); v1 as
            // the restore point: the strangers' side first; {@code fightBoxesCrowd} off — the strangers' side first in v2
            // too (on unless turned off; a switch to test whether it costs deaths)
            if (newStyle(s) && on(s, "fightBoxesCrowd", true) && fightBoxes(s, w, h, b)) {
                return;
            }
            if (train(c, s, w, b)) {
                return;
            }
            if (fightBoxes(s, w, h, b)) {
                return;
            }
            attacker.tick(true);
            status = "Fight: Behemoth, HP " + hp(b);
            return;
        }
        if (onBehemoth) {
            onBehemoth = false;
            attacker.clear();
        }
        if (deadAt != null && (deadMap != h.mapId() || skipped(h.mapId()))) {
            // died on a map left since, or on one skipped for its crowd: no box there, no new choice for this map (live
            // 2026-11-14: 1-BL's death, seen while leaving it, sent the ship from 2-BL on its arrival there)
            deadAt = null;
        }
        if (deadAt != null) {
            if (afterKill(s)) {
                return;
            }
            deadAt = null;
            chosen = choose(h.mapId(), h.mapId());
            arrivedAt = 0;
            if (chosen != h.mapId()) {
                status = "Next: " + ctx.maps().info(chosen).name();
                return; // the runner flies there
            }
        }
        if (followLeader(s, w)) {
            return;
        }
        if (followTrain(h)) {
            return; // the runner flies there
        }
        if (h.mapId() != chosen && holding(h.mapId()) && !leftSkipped(h.mapId())) {
            // a map given up for its crowd is left at once: the next one is waited on, not this one's train
            // the locator looks here too: one coming on this map while holding for another is gone for (live
            // 2026-11-14, 3-BL: listed while holding for 1-BL, not gone for)
            if (locate(s, w)) {
                return;
            }
            if (spawnBoxes(s, w, h)) {
                return;
            }
            if (fightWhileWaiting(c, s, w)) {
                return;
            }
            hold(s, h);
            return;
        }
        if (h.mapId() != chosen) {
            status = "Flying to " + ctx.maps().info(chosen).name();
            return; // the runner flies there first
        }
        startWait(s, h);
        if (locate(s, w)) {
            return;
        }
        if (spawnBoxes(s, w, h)) {
            return;
        }
        if (fightWhileWaiting(c, s, w)) {
            return;
        }
        waitHere(s, h);
    }

    /** {@code collectSpawnBoxes}: boxes this close to the spawn are the behemoth's. */
    static final double SPAWN_BOX_RADIUS = 1_000;
    /** …and are flown to only while its next one is at least this far off. */
    static final long SPAWN_BOX_SPARE_MS = 60_000;
    /** Enemies by the boxes: the boxes are looked at again this much later. */
    static final long BOX_RETRY_NS = 20_000_000_000L;
    private long boxEnemiesUntil = Long.MIN_VALUE / 2;

    /** Enemies this much beyond the boxes' circle keep the ship from them. */
    static final double SPAWN_BOX_ENEMY_MARGIN = 1_000;

    /**
     * {@code collectSpawnBoxes} (on unless turned off; yellow dots where the behemoth was are boxes, and they were not
     * collected, on the other maps too): the behemoth not on the map (not in sight, not in the locator's
     * list) and its next one more than {@link #SPAWN_BOX_SPARE_MS} off — the boxes by its spawn are picked up, whatever
     * their type and whoever is near, then the ship goes back to its wait. True while busy with them.
     */
    private boolean spawnBoxes(JsonNode s, WorldSnapshot w, WorldSnapshot.Hero h) {
        if (!on(s, "collectSpawnBoxes", true) || behemothListed || findBehemoth(ctx.config().get(), w) != null
                || !maps(s).contains(h.mapId())) {
            return false;
        }
        if (!boxes.busy() && ctx.now() < boxEnemiesUntil) {
            return false; // enemies were there a moment ago: looked at again a little later, from the wait point
        }
        long wall = wallMs();
        long due = dueAt(h.mapId(), wall);
        if (due > 0 && due - wall < SPAWN_BOX_SPARE_MS && !boxes.busy()) {
            return false;
        }
        int[] sp = spawnPoint(h.mapId());
        // not by enemies (only when no offenders are near the box; live 2026-11-14, 2-BL
        // 16:09: the ship went for a box by the spawn, the train standing there killed it in 20 s)
        java.util.Set<Integer> group = PlayerFight.group(w);
        List<String> black = names(s, "blacklist");
        boolean enemies = w.ships().values().stream().anyMatch(e -> PlayerFight.enemy(e, h, group, black)
                && Math.hypot(e.x() - sp[0], e.y() - sp[1]) <= SPAWN_BOX_RADIUS + SPAWN_BOX_ENEMY_MARGIN);
        if (enemies || ctx.nav().inDanger(sp[0], sp[1])) {
            // not looked at again for a while: from the wait point they are out of sight, the ship went and came back
            // every few seconds (live 2026-11-14, 2-BL)
            boxEnemiesUntil = ctx.now() + BOX_RETRY_NS;
            if (boxes.busy()) {
                boxes.clear();
                ctx.nav().stop();
                log.info("Enemies at the Behemoth boxes — dropping, back to the waiting point (will look again in {} s)",
                        BOX_RETRY_NS / 1_000_000_000L);
            }
            return false;
        }
        if (boxes.tickAnyType(sp[0], sp[1], SPAWN_BOX_RADIUS)) {
            status = "Collecting Behemoth box: " + boxes.currentName();
            return true;
        }
        return false;
    }

    /**
     * {@code leaveSkipped} (on unless turned off): a map given up for its crowd is left at once, not held for and not
     * flown back to by the locator's point.
     */
    private boolean leftSkipped(int map) {
        return skipped(map) && on(settings(), "leaveSkipped", true);
    }

    /**
     * A skip over: the map is in the choice again, so the choice is made again — the one made while it was skipped may
     * wait for a later behemoth (live 2026-11-14: 2-BL skipped till 13:39, its behemoth due 13:42, the ship
     * held on 1-BL for the 3-BL one at 13:45).
     */
    private void skipsEnded(WorldSnapshot.Hero h) {
        long wall = wallMs();
        boolean ended = skipUntil.values().removeIf(until -> until <= wall);
        if (ended && h.mapId() != 0) {
            int before = chosen;
            chosen = choose(h.mapId(), 0);
            if (chosen != before) {
                log.info("Map pass expired — choosing again: {} instead of {}", ctx.maps().info(chosen).name(),
                        before == 0 ? "—" : ctx.maps().info(before).name());
            }
        }
    }

    /** The map is given up until its behemoth comes again. */
    private boolean skipped(int map) {
        Long until = skipUntil.get(map);
        return until != null && until > wallMs();
    }

    /**
     * A skip ends this much before the map's next behemoth: it is in the choice again in time to be flown to (live
     * 2026-11-14: 3-BL skipped at its 03:35 behemoth was still skipped when the ship came for its 03:50 one,
     * and the ship turned back through the train's 2-BL).
     */
    static final long SKIP_EARLY_MS = 180_000;

    /** {@code trainEnemyLimit} is checked this long after the behemoth is seen. */
    static final long FIRST_LOOK_NS = 1_500_000_000L;
    private long fightSeenAt = Long.MIN_VALUE / 2;

    private void skip(int map, String why) {
        long until = wallMs() + Math.max(60_000, respawn(map) - SKIP_EARLY_MS);
        skipUntil.put(map, until);
        deathsAt.remove(map);
        log.info("{}: {} — skipping map until next Behemoth ({})", ctx.maps().info(map).name(), why,
                clock(until - wallMs()));
    }

    /**
     * Deaths by the behemoth (the fight was there a moment before): {@code trainMode} with {@code deathsPerSpawn} — so
     * many there and the map is skipped until its next behemoth (a common death count limit).
     */
    private void countDeaths() {
        int d = ctx.stats().deaths.get();
        if (lastDeaths >= 0 && d > lastDeaths && lastPos != null) {
            heat.add(lastPos[0], lastPos[1], lastPos[2], DEATH_HEAT); // killed here: a place to keep off
            heat.save(ctx.now());
        }
        if (lastDeaths >= 0 && d > lastDeaths && fightMap != 0 && ctx.now() - fightMapAt < 90_000_000_000L) {
            JsonNode s = settings();
            diedBefore(fightMap);
            int n = deathsAt.merge(fightMap, d - lastDeaths, Integer::sum);
            int limit = (int) number(s, "deathsPerSpawn", 0);
            if (on(s, "trainMode", false) && limit > 0) {
                if (n >= limit) {
                    skip(fightMap, "died at the behemoth " + n + " times");
                    if (chosen == fightMap) {
                        chosen = choose(fightMap, fightMap);
                    }
                } else {
                    log.info("Died at the Behemoth at {}: {} of {}", ctx.maps().info(fightMap).name(), n, limit);
                }
            }
            fightMap = 0;
        }
        lastDeaths = d;
    }

    /**
     * The ship died fighting the behemoth before it died (the time counts from the ship's death): its
     * death is dated by ours, give or take the seconds it lived on — the ship left the map and saw no
     * end (live 2026-11-16, 1-BL 21:06: died at it, its box picked up later, the timer unknown, 7 minutes
     * held for it). Seen alive again later, the sighting makes the timer unknown till its real death.
     */
    private void diedBefore(int map) {
        int[] sp = spawnPoint(map);
        SpawnMemory.Spawn k = memory.spawns(map).stream()
                .min(java.util.Comparator.comparingDouble(x -> Math.hypot(x.x() - sp[0], x.y() - sp[1]))).orElse(null);
        if (k != null && k.lastKill() >= k.lastSeen()) {
            return; // its death is known already (it died first)
        }
        long wall = wallMs();
        memory.killed(map, sp[0], sp[1], wall);
        log.info("Died before the Behemoth at {} — counting its death as mine: next in about {}",
                ctx.maps().info(map).name(), clock(respawn(map)));
    }

    /**
     * A train of others by the behemoth ({@code trainMode}; a reference behaviour: their attacks do not make us run,
     * {@code behemothPolicy = IGNORE_ATTACKED_USE_COUNT}): more enemies than {@code trainEnemyLimit} within
     * {@code trainRadius} of it — another map; with {@code avoidEnemyOrbit} the ship stands on the far side of the
     * behemoth from them, at its radius, and shoots from there instead of circling through their ring. True when it
     * took over the tick.
     */
    private boolean train(BotConfig c, JsonNode s, WorldSnapshot w, WorldSnapshot.Ship b) {
        if (!on(s, "trainMode", false)) {
            return false;
        }
        WorldSnapshot.Hero h = w.hero();
        double radius = number(s, "trainRadius", 1_500);
        java.util.Set<Integer> group = PlayerFight.group(w);
        List<String> black = names(s, "blacklist");
        List<WorldSnapshot.Ship> enemies = w.ships().values().stream()
                .filter(x -> PlayerFight.enemy(x, h, group, black))
                .filter(x -> Math.hypot(x.x() - b.x(), x.y() - b.y()) <= radius)
                .toList();
        int limit = (int) number(s, "trainEnemyLimit", orbit.config.BehemothProven.TRAIN_LIMIT);
        // the first look decides: a fight begun among few goes on when the train comes (live 2026-11-14,
        // 2-BL 01:45: 8 by it, then 14 — survived, +720 764 credits; skipped then, it would have been nothing)
        boolean firstLook = ctx.now() - fightSeenAt < FIRST_LOOK_NS;
        if (limit > 0 && firstLook && enemies.size() > limit) {
            attacker.clear();
            skip(h.mapId(), "enemies at the behemoth " + enemies.size() + " (more than " + limit + ")");
            chosen = choose(h.mapId(), h.mapId());
            onBehemoth = false;
            return true;
        }
        if (enemies.isEmpty()) {
            trainTold = false;
            return false;
        }
        if (!trainTold) {
            trainTold = true;
            log.info("Strangers at the Behemoth: {} — keep hitting{}", enemies.size(),
                    on(s, "avoidEnemyOrbit", true) ? ", I stand on the other side from them" : "");
        }
        if (!on(s, "avoidEnemyOrbit", true)) {
            return false;
        }
        double ex = enemies.stream().mapToInt(WorldSnapshot.Ship::x).average().orElse(b.x());
        double ey = enemies.stream().mapToInt(WorldSnapshot.Ship::y).average().orElse(b.y());
        double dx = b.x() - ex;
        double dy = b.y() - ey;
        double len = Math.hypot(dx, dy);
        if (len < 1) {
            dx = h.x() - b.x();
            dy = h.y() - b.y();
            len = Math.max(1, Math.hypot(dx, dy));
        }
        double r = Targets.radius(c, b, h.mapId());
        double px = b.x() + dx / len * r;
        double py = b.y() + dy / len * r;
        if (Math.hypot(px - h.x(), py - h.y()) > 150) {
            if (ctx.nav().idle() || Math.hypot(ctx.nav().destination().x() - px, ctx.nav().destination().y() - py) > 120) {
                ctx.nav().moveTo(px, py, true);
            }
            ctx.nav().tick();
        }
        attacker.tick(false);
        status = "Fight: Behemoth, HP " + hp(b) + "; strangers " + enemies.size() + " — standing on the other side";
        return true;
    }

    /**
     * Players to fight (all off by default): those shooting at us within {@code respondRadius} ({@code respondPlayers},
     * a common defence mode's respond to attacks), those shooting at our group within {@code huntRadius}
     * ({@code defendGroup}, the defence mode's help attack), the black list in sight ({@code blacklist}, a reference black list),
     * any enemy within {@code huntRadius} ({@code huntEnemies}, the reference chase enemy / chase distance, a common
     * follower's ATTACK_PLAYER). By the behemoth: only with {@code enemyFocus = ENEMY} (a common FOCUS_ENEMY_FIRST),
     * otherwise its fight comes first (a reference behaviour: their attacks are ignored).
     */
    private boolean fightPlayers(BotConfig c, JsonNode s, WorldSnapshot w, WorldSnapshot.Ship b) {
        boolean respond = on(s, "respondPlayers", false);
        boolean defend = on(s, "defendGroup", false);
        boolean hunt = on(s, "huntEnemies", false);
        List<String> black = names(s, "blacklist");
        if (!respond && !defend && !hunt && black.isEmpty()) {
            players.clear();
            return false;
        }
        boolean enemyFirst = "ENEMY".equals(text(s, "enemyFocus", "BEHEMOTH"));
        if (b != null && !enemyFirst && !skipped(w.hero().mapId())) {
            players.clear();
            return false; // the behemoth first
        }
        String ammo = text(s, "pvpAmmo", "");
        ammo = ammo.isBlank() ? null : ammo;
        if (players.targetId() != 0) {
            if (players.tick(ammo)) {
                attacker.clear();
                status = "Fight with player " + players.targetName();
                return true;
            }
        }
        WorldSnapshot.Hero h = w.hero();
        java.util.Set<Integer> group = PlayerFight.group(w);
        double respondR = number(s, "respondRadius", 500);
        double huntR = number(s, "huntRadius", 1_500);
        WorldSnapshot.Ship pick = null;
        String why = null;
        List<WorldSnapshot.Ship> enemies = w.ships().values().stream()
                .filter(x -> PlayerFight.enemy(x, h, group, black))
                .sorted(Comparator.comparingDouble(x -> x.distanceTo(h.x(), h.y())))
                .toList();
        for (WorldSnapshot.Ship e : enemies) {
            double d = e.distanceTo(h.x(), h.y());
            if (respond && d <= respondR && (e.attackTargetId() == h.id() || h.attackers().contains(e.id()))) {
                pick = e;
                why = "shoots at us — answering";
                break;
            }
        }
        for (int i = 0; pick == null && i < enemies.size(); i++) {
            WorldSnapshot.Ship e = enemies.get(i);
            double d = e.distanceTo(h.x(), h.y());
            if (defend && d <= huntR && e.attackTargetId() != 0 && group.contains(e.attackTargetId())) {
                pick = e;
                why = "hits our group — defending";
            } else if (!black.isEmpty() && e.name() != null && black.contains(e.name()) && d <= huntR) {
                pick = e;
                why = "blacklisted";
            } else if (hunt && d <= huntR) {
                pick = e;
                why = "enemy nearby — attacking";
            }
        }
        if (pick == null) {
            return false;
        }
        attacker.clear();
        players.target(pick, why);
        players.tick(ammo);
        status = "Fight with player " + pick.name();
        return true;
    }

    /**
     * {@code followLeader} (a reference followLeader / leaderId, a common follower's GROUP_MASTER): the leader is a
     * member of our group by {@code leader} (name or id; empty — the group's leader). On another map — there; on ours
     * and no behemoth — close to him ({@code followDistance}), on what he fights if it is an enemy player in sight. No
     * leader in the group — on our own. True when it took over the tick.
     */
    /**
     * The role in a Behemoth train ({@code role}): {@code SOLO} works alone, {@code LEADER} works
     * alone too while the group's invitations (the «Group» tab) bring the followers, {@code FOLLOWER} follows. Configs
     * before the role keep {@code followLeader}.
     */
    public static boolean follower(JsonNode s) {
        String role = text(s, "role", "").strip();
        return role.isEmpty() ? on(s, "followLeader", false) : "FOLLOWER".equalsIgnoreCase(role);
    }

    /**
     * Who to follow: {@code leader} (name or id; empty — the group's leader), then the players of {@code followPlayers}
     * in their order (tagged players, a common approach): a group member wherever he is, else a ship of that name on our map.
     */
    static WorldSnapshot.Member pickLeader(JsonNode s, WorldSnapshot w) {
        return pickLeader(s, w, System.currentTimeMillis());
    }

    /**
     * Who to follow, each wanted player in order ({@code leader} first, then {@code followPlayers}): a group member
     * wherever he is; else (with {@code followProgram}, on) an account of this program on the {@link FollowBoard};
     * else (with {@code followContacts}, on) an online friend or clanmate whose map the contact list tells; else a ship
     * of that name on our map. With {@code leader} empty and none found — the group's leader.
     */
    static WorldSnapshot.Member pickLeader(JsonNode s, WorldSnapshot w, long nowMs) {
        WorldSnapshot.Hero h = w.hero();
        String who = text(s, "leader", "").strip();
        List<String> wanted = new ArrayList<>();
        if (!who.isEmpty()) {
            wanted.add(who);
        }
        wanted.addAll(names(s, "followPlayers"));
        for (String name : wanted) {
            for (WorldSnapshot.Member m : w.group().members()) {
                if (m.id() != h.id() && !m.loggedOut()
                        && (name.equalsIgnoreCase(m.name()) || name.equals(String.valueOf(m.id())))) {
                    return m;
                }
            }
        }
        if (who.isEmpty()) {
            for (WorldSnapshot.Member m : w.group().members()) {
                if (m.id() != h.id() && !m.loggedOut() && m.id() == w.group().leaderId()) {
                    return m;
                }
            }
        }
        for (String name : wanted) {
            if (on(s, "followProgram", true)) {
                FollowBoard.Spot b = FollowBoard.find(name, nowMs);
                if (b != null && b.id() != h.id()) {
                    Health dead = b.alive() ? null : new Health(0, 1, 0, 0, 0, 0);
                    return new WorldSnapshot.Member(b.id(), b.name(), 0, h.factionId(), b.mapId(), b.x(), b.y(),
                            dead != null ? dead : Health.UNKNOWN, false, false, b.targetName(), null, false, 0);
                }
            }
            if (on(s, "followContacts", true)) {
                for (WorldSnapshot.Contact c : w.contacts()) {
                    if (c.online() && c.mapId() > 0 && (c.friend() || c.clanMember()) && c.id() != h.id()
                            && (name.equalsIgnoreCase(c.name()) || name.equals(String.valueOf(c.id())))) {
                        WorldSnapshot.Ship seen = w.ships().get(c.id());
                        return new WorldSnapshot.Member(c.id(), c.name(), 0, h.factionId(), c.mapId(),
                                seen != null ? seen.x() : 0, seen != null ? seen.y() : 0, Health.UNKNOWN, false, false,
                                null, null, false, 0);
                    }
                }
            }
            for (WorldSnapshot.Ship x : w.ships().values()) {
                if (!x.npc() && x.id() != h.id() && (name.equalsIgnoreCase(x.name()) || name.equals(String.valueOf(x.id())))) {
                    WorldSnapshot.Ship aim = w.ships().get(x.attackTargetId());
                    return new WorldSnapshot.Member(x.id(), x.name(), 0, x.factionId(), h.mapId(), x.x(), x.y(), x.health(),
                            false, x.cloaked(), aim == null ? null : aim.name(), aim == null ? null : aim.health(), false, 0);
                }
            }
        }
        return null;
    }

    /** When the followed leader was last seen dead (the follower fights on a while). */
    private long leaderDeadAt = Long.MIN_VALUE / 2;
    private int leaderDeadId;

    private boolean followLeader(JsonNode s, WorldSnapshot w) {
        if (!follower(s)) {
            return false;
        }
        WorldSnapshot.Hero h = w.hero();
        String who = text(s, "leader", "").strip();
        WorldSnapshot.Member leader = pickLeader(s, w, ctx.now() / 1_000_000);
        if (leader != null && (w.destroyed().containsKey(leader.id())
                || leader.health() != null && leader.health().known() && leader.health().hp() <= 0)) {
            if (leaderDeadId != leader.id() || ctx.now() - leaderDeadAt > 120_000_000_000L) {
                log.info("Leader {} is destroyed — fighting on here for {} s", leader.name(),
                        (int) number(s, "fightOnAfterLeaderSeconds", 20));
            }
            leaderDeadId = leader.id();
            leaderDeadAt = ctx.now();
        }
        // the leader died: the fight here goes on a while (not off to where he revives at once), then after him again
        if (leader != null && leader.id() == leaderDeadId
                && ctx.now() - leaderDeadAt < (long) (number(s, "fightOnAfterLeaderSeconds", 20) * 1_000_000_000L)) {
            status = "Leader destroyed — fighting on here";
            chosen = h.mapId(); // here, not off on the own round meanwhile
            return false;
        }
        if (leader == null) {
            String told = who.isEmpty() && names(s, "followPlayers").isEmpty() ? "the group has no leader"
                    : "nobody to follow in the group or on the map";
            if (!told.equals(leaderTold)) {
                leaderTold = told;
                log.info("Following the leader: {} — working myself", told);
            }
            return false;
        }
        if (!leader.name().equals(leaderTold)) {
            leaderTold = leader.name();
            log.info("Following leader {}", leader.name());
        }
        if (leader.mapId() != 0 && leader.mapId() != h.mapId()) {
            chosen = leader.mapId();
            status = "Following the leader to " + ctx.maps().info(leader.mapId()).name();
            return true; // the runner flies there
        }
        chosen = h.mapId();
        WorldSnapshot.Ship ship = w.ships().get(leader.id());
        if (ship == null && leader.x() == 0 && leader.y() == 0) {
            status = "Leader " + leader.name() + " is on this map, not in sight — working myself";
            return false; // a friend list's map tells no place: on our own until he shows up
        }
        double lx = ship != null ? ship.x() : leader.x();
        double ly = ship != null ? ship.y() : leader.y();
        String target = leader.targetName();
        if (target != null && !target.isBlank()) {
            java.util.Set<Integer> group = PlayerFight.group(w);
            WorldSnapshot.Ship t = w.ships().values().stream()
                    .filter(x -> target.equals(x.name()) && PlayerFight.enemy(x, h, group, names(s, "blacklist")))
                    .findFirst().orElse(null);
            if (t != null) {
                attacker.clear();
                players.target(t, "the leader is attacking it");
                String ammo = text(s, "pvpAmmo", "");
                players.tick(ammo.isBlank() ? null : ammo);
                status = "Attacking player with the leader " + t.name();
                return true;
            }
        }
        double keep = number(s, "followDistance", 400);
        double dist = Math.hypot(lx - h.x(), ly - h.y());
        ctx.ship().want(ctx.config().get().general().roam());
        if (dist > keep) {
            if (ctx.nav().idle() || Math.hypot(ctx.nav().destination().x() - lx, ctx.nav().destination().y() - ly) > keep / 2) {
                ctx.nav().moveTo(lx, ly, dist < 2_500);
            }
            ctx.nav().tick();
        }
        status = "Following leader " + leader.name();
        return true;
    }

    /** A list of names in the settings. */
    private static List<String> names(JsonNode s, String key) {
        List<String> out = new ArrayList<>();
        if (s != null && s.path(key).isArray()) {
            for (JsonNode n : s.path(key)) {
                if (!n.asText("").isBlank()) {
                    out.add(n.asText().strip());
                }
            }
        }
        return out;
    }

    /**
     * The wait on the map counts from coming to it, not from reaching the wait point (live 2026-11-13, 2-BL:
     * NPCs by the point and players to keep off — the point never reached, the wait never begun, the ship stayed).
     */
    private void startWait(JsonNode s, WorldSnapshot.Hero h) {
        if (waitMap == h.mapId()) {
            return;
        }
        long now = ctx.now();
        long wall = wallMs();
        long change = (long) number(s, "changeMapSeconds", 30) * 1_000;
        waitMap = h.mapId();
        reachedMap = 0;
        trainWaitTold = false;
        enemyWaitTold = false;
        waitStarted = now;
        long due = dueAt(h.mapId(), wall);
        int[] p = waitPoint(h.mapId());
        // the way to the wait point counts too: the wait proper starts there
        long toPoint = (long) (Math.hypot(p[0] - h.x(), p[1] - h.y()) / Math.max(100, h.speed()) * 1_000);
        long waitMs = due > wall ? Math.max(due - wall, toPoint) + change : toPoint + change;
        waitUntil = now + waitMs * 1_000_000L;
        log.info("Waiting for the Behemoth on {}{}", ctx.maps().info(h.mapId()).name(),
                due > wall ? " — by time in " + clock(due - wall) : "");
    }

    /** Holding on this map until it is time to fly on: by its wait point, cloaked if set. */
    private void hold(JsonNode s, WorldSnapshot.Hero h) {
        long wall = wallMs();
        long leaveIn = dueAt(chosen, wall) - travelMs(h.mapId(), chosen) - lead() - wall;
        if (!holdTold) {
            holdTold = true;
            log.info("Behemoth on {} in {}, flight {} — waiting here, departure in {}", ctx.maps().info(chosen).name(),
                    clock(dueAt(chosen, wall) - wall), clock(travelMs(h.mapId(), chosen)), clock(leaveIn));
        }
        if (boxRun(s, h, leaveIn)) {
            return;
        }
        int[] p = standPoint(s, ctx.world().get());
        avoidSpawn(s, h.mapId(), p);
        p = dodge(s, ctx.world().get(), p);
        p = around(s, ctx.world().get(), p);
        double dist = Math.hypot(p[0] - h.x(), p[1] - h.y());
        BotConfig.General g = ctx.config().get().general();
        if (dist > ARRIVE) {
            ctx.ship().want(g.travel());
            if (ctx.nav().idle() || Math.hypot(ctx.nav().destination().x() - p[0], ctx.nav().destination().y() - p[1]) > 50) {
                ctx.nav().moveTo(p[0], p[1], dist < 2_500);
            }
            ctx.nav().tick();
            cloak(s, h); // on the way to the point too: NPCs by the portal lose sight of us
        } else {
            ctx.ship().want(g.roam());
            cloak(s, h);
        }
        status = "Waiting to depart to " + ctx.maps().info(chosen).name() + ": " + clock(leaveIn);
    }

    /**
     * {@code useCloak} (a common use-cloak setting): cloaked while waiting — a CL04K CPU, the biggest
     * there is; {@code cloakFormation} (reference: Heart) is set first. Attacking takes the cloak off by itself.
     */
    private void cloak(JsonNode s, WorldSnapshot.Hero h) {
        cloak(s, h, true);
    }

    /**
     * Between maps too (the cloak is wanted there as well): the runner flies the ship, the cloak is
     * used by the same rules; the formation stays the travel one.
     */
    @Override
    public void travelling() {
        cloak(settings(), ctx.world().get().hero(), false);
    }

    @Override
    public boolean cloaksItself() {
        return on(settings(), "useCloak", false);
    }

    private void cloak(JsonNode s, WorldSnapshot.Hero h, boolean setFormation) {
        if (!on(s, "useCloak", false)) {
            return;
        }
        String formation = setFormation ? formation(text(s, "cloakFormation", "")) : null;
        if (formation != null) {
            ctx.ship().want(new BotConfig.ShipMode(ctx.config().get().general().roam().config(), formation));
        }
        long now = ctx.now();
        if (h.cloaked()) {
            cloakMisses = 0;
            cloakCounterAtUse = -1;
            return;
        }
        if (cloakCounterAtUse >= 0 && now - cloakAskedAt > CLOAK_ANSWER_NS) {
            // the last use brought no cloak (live 2026-11-14 on int1: a charge every 15 s, no cloak, after a death)
            cloakCounterAtUse = -1;
            if (++cloakMisses >= CLOAK_MISSES) {
                cloakMisses = 0;
                cloakRestUntil = now + CLOAK_REST_NS;
                log.warn("Cloak {} times in a row didn't turn on (charges spent) — not turning on {} min", CLOAK_MISSES,
                        CLOAK_REST_NS / 60_000_000_000L);
            }
        }
        WorldSnapshot w0 = ctx.world().get();
        // our own attack takes the cloak off at once and the charge is gone; an NPC that has locked on is no reason to
        // wait — the cloak makes it lose us (live 2026-11-14 on int1: Attend IX locked on, no cloak, it killed the ship)
        boolean fighting = attacker.targetId() != 0 || players.targetId() != 0;
        if (fighting || now < cloakRestUntil || now - cloakAskedAt < CLOAK_GAP_NS) {
            return;
        }
        WorldSnapshot w = w0;
        for (String id : orbit.config.ItemCatalog.CLOAKS) {
            WorldSnapshot.Item i = w.items().get(id);
            if (i != null && i.available() && !i.blocked() && i.counter() > 0 && i.remainingMs(now) == 0) {
                log.info("Cloak: {} (left {})", orbit.config.ItemCatalog.label(id), (long) i.counter() - 1);
                ctx.actions().useItem(id);
                cloakAskedAt = now;
                cloakCounterAtUse = i.counter();
                return;
            }
        }
        cloakAskedAt = now; // none left: the buy list (the Purchases tab, CL04K-XL) may bring one
        if (!noCloakTold) {
            noCloakTold = true;
            log.info("No cloak (CL04K) — waiting without it; it can be bought in the «Buying» tab");
        }
    }

    /**
     * {@code beaconBeforeSeconds} (a common setting «spawn beacon X s before the main NPC»): that long before the
     * behemoth is due, the ship goes close to its spawn and the pet puts out its combat beacon there. True while that
     * lasts (the ship there or on its way).
     */
    private boolean beacon(JsonNode s, WorldSnapshot.Hero h, long wall) {
        long before = (long) number(s, "beaconBeforeSeconds", 0) * 1_000;
        long close = (long) number(s, "closeBeforeSeconds", 0) * 1_000;
        long due = dueAt(h.mapId(), wall);
        long lead = Math.max(before, close);
        boolean window = lead > 0 && due > 0 && wall >= due - lead
                && wall <= due + (long) number(s, "changeMapSeconds", 30) * 1_000;
        if (!window) {
            beaconOn = false;
            closing = false;
            return false;
        }
        spawnCircle = null; // to the spawn itself
        boolean beaconNow = before > 0 && wall >= due - before;
        if (beaconNow && !beaconOn) {
            log.info("Behemoth in {} — placing pet combat beacon", clock(Math.max(0, due - wall)));
        }
        beaconOn = beaconNow;
        // {@code closeBeforeSeconds} (not right by it but as near as the attacking ships let, and wait there; from
        // afar it came when the behemoth was already dead): that long before it
        // is due, as near its spawn as the enemies there let, and wait there
        int[] target;
        double arrive;
        if (close > 0) {
            if (!closing) {
                closing = true;
                closeAt = 0;
            }
            if (closeAt == 0 || ctx.now() - closeAt > CLOSE_LOOK_NS) {
                closeAt = ctx.now();
                int[] was = closeTarget;
                closeTarget = closePoint(h.mapId());
                if (was == null || Math.hypot(was[0] - closeTarget[0], was[1] - closeTarget[1]) > 300) {
                    int[] sp = spawnPoint(h.mapId());
                    log.info("Behemoth in {} — standing as close as possible: {}/{} ({} from the spawn point)",
                            clock(Math.max(0, due - wall)), closeTarget[0] / 100, closeTarget[1] / 100,
                            (int) Math.hypot(closeTarget[0] - sp[0], closeTarget[1] - sp[1]));
                }
            }
            target = closeTarget;
            arrive = 200;
        } else {
            target = spawnPoint(h.mapId());
            arrive = 400;
        }
        double dist = Math.hypot(target[0] - h.x(), target[1] - h.y());
        if (dist > arrive) {
            ctx.ship().want(ctx.config().get().general().travel());
            if (ctx.nav().idle() || Math.hypot(ctx.nav().destination().x() - target[0], ctx.nav().destination().y() - target[1]) > 100) {
                ctx.nav().moveTo(target[0], target[1], true);
            }
            ctx.nav().tick();
            status = close > 0 ? "Approaching the spawn point" : "Flying to place a beacon at the spawn point";
            return true;
        }
        ctx.nav().stop();
        ctx.ship().want(ctx.config().get().general().roam());
        status = "At the spawn point, Behemoth in " + clock(Math.max(0, due - wall));
        arrivedAt = 0; // the wait counts afresh after the window
        return true;
    }

    /** The near point keeps at least this far from every enemy in sight. */
    static final double CLOSE_KEEP = 1_500;
    /** The near point is no nearer the spawn than this: the trains wait right at it, out of sight from afar (live
     *  2026-11-14, 2-BL: 600 off it, the train there killed the ship 5 s before the behemoth came). */
    static final int CLOSE_MIN = 1_200;
    static final long CLOSE_LOOK_NS = 1_000_000_000L;
    private boolean closing;
    private long closeAt;
    private int[] closeTarget;
    private int closeMap;

    /**
     * As near the spawn as the enemies let: rings of 600 … 2 400 round it, the nearest point at least {@link #CLOSE_KEEP}
     * from every enemy in sight (none in sight: 600 off it); none such — the point farthest from them within 2 400.
     */
    int[] closePoint(int map) {
        WorldSnapshot w = ctx.world().get();
        WorldSnapshot.Hero h = w.hero();
        JsonNode s = settings();
        java.util.Set<Integer> group = PlayerFight.group(w);
        List<String> black = names(s, "blacklist");
        List<WorldSnapshot.Ship> enemies = w.ships().values().stream()
                .filter(x -> PlayerFight.enemy(x, h, group, black)).toList();
        int[] sp = spawnPoint(map);
        orbit.world.maps.MapCatalog.MapInfo info = ctx.maps().info(map);
        int width = info.width() > 0 ? info.width() : 21_000;
        int height = info.height() > 0 ? info.height() : 13_100;
        int[] farthest = null;
        double farthestScore = -1;
        orbit.bot.nav.PathFinder pf = orbit.bot.nav.PathFinder.of(w, ctx.maps(), false);
        double keep = number(s, "closeKeep", CLOSE_KEEP);
        int from = (int) number(s, "closeMin", CLOSE_MIN);
        // the one taken stays while it is still good (live 2026-11-14, 2-BL: it jumped from side to side of the
        // spawn every second as the train moved — the ship to and fro past the train)
        if (closeTarget != null && closeMap == map) {
            double d = Math.hypot(closeTarget[0] - sp[0], closeTarget[1] - sp[1]);
            if (d >= from - 50 && pf.free(closeTarget[0], closeTarget[1])
                    && pf.clear(closeTarget[0], closeTarget[1], sp[0], sp[1])
                    && (enemies.isEmpty() || freeness(closeTarget, enemies) >= keep)) {
                return closeTarget;
            }
        }
        closeMap = map;
        int[] best = null;
        double bestCost = Double.MAX_VALUE;
        for (int r = from; r <= Math.max(from, 2_600); r += 150) {
            for (int i = 0; i < 24; i++) {
                double a = 2 * Math.PI * i / 24;
                int[] p = {(int) (sp[0] + r * Math.cos(a)), (int) (sp[1] + r * Math.sin(a))};
                if (p[0] < 300 || p[1] < 300 || p[0] > width - 300 || p[1] > height - 300
                        || !pf.free(p[0], p[1]) || !pf.clear(p[0], p[1], sp[0], sp[1])) {
                    continue; // a wall between it and the spawn: near by the line, far by the way
                }
                double score = enemies.isEmpty() ? Double.MAX_VALUE : freeness(p, enemies);
                if (score > farthestScore) {
                    farthestScore = score;
                    farthest = p;
                }
                if (score < keep) {
                    continue;
                }
                // near the spawn first, then near the ship: no crossing to the far side for a step nearer
                double cost = r + 0.5 * Math.hypot(p[0] - h.x(), p[1] - h.y());
                if (cost < bestCost) {
                    bestCost = cost;
                    best = p;
                }
            }
        }
        return best != null ? best : farthest != null ? farthest : sp.clone();
    }

    /** Where the behemoth appears on the map: seen, else the reference point, else the wait point. */
    int[] spawnPoint(int map) {
        List<SpawnMemory.Spawn> known = memory.spawns(map);
        if (!known.isEmpty()) {
            return new int[] {known.get(0).x(), known.get(0).y()};
        }
        int[] sp = SPAWN.get(map);
        return sp != null ? sp.clone() : waitPoint(map);
    }

    /**
     * The kill's uridium ({@code rewardUridium}, a reference log: «behemoth_uri_reward», > 5 000): the balance rises
     * that much within a minute of a behemoth in sight — the kill is ours for sure; one that left the view without the
     * server's word is recorded dead then (its timer starts), and its box is looked for.
     */
    private void credit(WorldSnapshot.Hero h, long now) {
        double uri = h.uridium();
        double min = number(settings(), "rewardUridium", 5_000);
        if (lastUri >= 0 && min > 0 && uri - lastUri >= min && behemothSeenMap == h.mapId() && now - behemothSeenAt < 60_000) {
            log.info("Behemoth counted: +{} uridium", String.format("%,.0f", uri - lastUri).replace(',', ' '));
            if (killedAt < behemothSeenAt) {
                // it left the view without the server's word: dead now
                int[] p = behemothSeenAtPos;
                memory.killed(h.mapId(), p[0], p[1], now);
                deathsAt.remove(h.mapId());
                deadAt = p;
                deadMap = h.mapId();
                deadAtNanos = ctx.now();
                killedAt = now;
                killCounted = false;
                seen.clear();
            }
            if (!killCounted) {
                ctx.stats().killed("Mindfire Behemoth", -1);
                killCounted = true;
            }
        }
        lastUri = uri;
    }

    /** The locator's word on this map (see {@link #petLocator}); true when it took over the tick. */
    private boolean locate(JsonNode s, WorldSnapshot w) {
        toBehemoth = false;
        if (!on(s, "useLocator", false)) {
            return false;
        }
        WorldSnapshot.Pet pet = w.pet();
        WorldSnapshot.Hero h = w.hero();
        long now = ctx.now();
        long settled = mapEnteredNanos + LOCATOR_SETTLE_MS * 1_000_000;
        // the list and the last point are read with the pet in too (live 2026-11-14, 2-BL: the behemoth listed,
        // the pet in after a fight — the ship stayed by an Impulse II while the behemoth lived its 19 s)
        if (listSaysGone(s, pet, h, now)) {
            return true;
        }
        if (leftSkipped(h.mapId())) {
            // given up for its crowd: the list still dates it, but its point is not flown to (live 2026-11-14,
            // 2-BL: 15 by it, skipped, then the locator's point took the ship back into them)
            return false;
        }
        if (behemothListed && (lastPoint == null || lastPoint[0] != h.mapId() || lastPointNs < mapEnteredNanos)) {
            int[] sp = spawnPoint(h.mapId());
            lastPoint = new int[] {h.mapId(), sp[0], sp[1]}; // listed, no point yet: where it comes
            lastPointNs = now;
        }
        if (pet.locatorWithin(now, LOCATOR_FRESH_MS) && pet.locatorNanos() > settled) {
            lastPoint = new int[] {h.mapId(), pet.locatorX(), pet.locatorY()};
            lastPointNs = pet.locatorNanos();
        }
        // the locator flickers: a point, "nothing", the point again (live 2026-11-13, 2-BL; a reference log the
        // same, «approx_death_pending graceMs=10000») — its last point is kept LOCATOR_GRACE_MS through a "nothing"
        // and as long as the locator's list still has it (live 2026-11-14, 2-BL: 4 600 away, 10 s were not
        // enough, the ship turned back while it was alive)
        boolean pointHeld = lastPoint != null && lastPoint[0] == h.mapId()
                && (now - lastPointNs <= LOCATOR_GRACE_MS * 1_000_000 || behemothListed);
        toBehemoth = pointHeld;
        if (!pointHeld && !pet.active()) {
            return false;
        }
        if (pointHeld) {
            int x = lastPoint[1];
            int y = lastPoint[2];
            double dist = Math.hypot(x - h.x(), y - h.y());
            int limit = (int) number(s, "trainEnemyLimit", orbit.config.BehemothProven.TRAIN_LIMIT);
            if (on(s, "trainMode", false) && on(s, "trainAtLocator", true) && limit > 0
                    && now - fightSeenAt > 60_000_000_000L) {
                // (not within a fight begun: out of sight a moment, it goes on — the first look decided)
                // the crowd at its point counts as by the behemoth itself: the locator's word comes with a lag, the train
                // stays by the spawn after the kill (live 2026-11-14, 1-BL: at the point, the behemoth gone,
                // killed there by the train in 3 s)
                double radius = number(s, "trainRadius", 1_500);
                java.util.Set<Integer> group = PlayerFight.group(w);
                List<String> black = names(s, "blacklist");
                long crowd = w.ships().values().stream().filter(e -> PlayerFight.enemy(e, h, group, black)
                        && Math.hypot(e.x() - x, e.y() - y) <= radius).count();
                if (crowd > limit) {
                    skip(h.mapId(), "at the enemy locator point " + crowd + " (more than " + limit + ")");
                    chosen = choose(h.mapId(), h.mapId());
                    toBehemoth = false;
                    return false;
                }
            }
            if (dist < 900) {
                // close: it comes into sight — stay by it, not back to the wait point (live 2026-11-13, 2-BL:
                // the locator showed it at its spawn, the wait took the ship back, it was never seen)
                String near = "near:" + h.mapId() + ":" + x / 500 + ":" + y / 500;
                if (!near.equals(locatorTold)) {
                    locatorTold = near;
                    long npcs = w.ships().values().stream().filter(v -> v.kind() == WorldSnapshot.ShipKind.NPC
                            && v.distanceTo(h.x(), h.y()) < 2_500).count();
                    log.info("Locator: I am at its point {}/{} (ship {}/{}), Behemoth not seen; NPC nearby {} — waiting here",
                            x / 100, y / 100, h.x() / 100, h.y() / 100, npcs);
                }
                ctx.nav().stop();
                ctx.ship().want(ctx.config().get().general().roam());
                status = "At the locator point — waiting for the Behemoth to show up";
                return true;
            }
            String told = "point:" + h.mapId();
            if (!told.equals(locatorTold)) {
                locatorTold = told;
                log.info("Locator: Behemoth at {} at {}/{}, in {} from us — flying", ctx.maps().info(h.mapId()).name(),
                        x / 100, y / 100, (int) dist);
            }
            spawnCircle = null; // to the behemoth the locator shows
            if (now - approachToldAt > 5_000_000_000L) {
                approachToldAt = now;
                // live 2026-11-14, 2-BL: listed 35 s, 2 000 away, never reached — where is the ship
                log.info("To the Behemoth: ship {}/{}, target {}/{} ({}), navigator {}", h.x() / 100, h.y() / 100, x / 100, y / 100,
                        (int) dist, ctx.nav().idle() ? "idle" : "leads to " + (int) (ctx.nav().destination().x() / 100) + "/"
                                + (int) (ctx.nav().destination().y() / 100));
            }
            ctx.ship().want(ctx.config().get().general().travel());
            if (ctx.nav().idle() || Math.hypot(ctx.nav().destination().x() - x, ctx.nav().destination().y() - y) > 300) {
                ctx.nav().moveTo(x, y, false);
            }
            ctx.nav().tick();
            arrivedAt = 0;
            status = "Flying to the Behemoth by the locator: " + x / 100 + "/" + y / 100;
            return true;
        }
        // "nothing" counts only at the wait point, said again after coming there (live 2026-11-13: "nothing"
        // 6 s after each jump, the ship left every map before its point — a word from before the locator looked round)
        // and said twice there: the pet's mode may be set afresh after a jump (live 2026-11-13, 3-BL), its first word
        // may come before it looked round
        boolean saidAtPoint = reachedMap == h.mapId()
                && pet.locatorNoneNanos() > reachedAt + LOCATOR_AT_POINT_MS * 1_000_000;
        if (saidAtPoint && pet.locatorNoneNanos() != noneFirst && (noneFirst == 0 || noneFirst < reachedAt)) {
            noneFirst = pet.locatorNoneNanos();
        }
        boolean twice = saidAtPoint && noneFirst > reachedAt
                && pet.locatorNoneNanos() - noneFirst >= LOCATOR_AGAIN_MS * 1_000_000;
        // "nothing" at the point, said twice: told, the wait runs its time all the same (the map is marked empty when
        // it ends): a wait set to more than 0 in the config is waited out
        if (pet.locatorNoneWithin(now, LOCATOR_FRESH_MS) && pet.locatorNoneNanos() > settled && twice
                && pet.locatorNoneNanos() != noneHandled) {
            noneHandled = pet.locatorNoneNanos();
            String none = "none:" + h.mapId() + ":" + waitStarted;
            if (!none.equals(locatorTold)) {
                log.info("Locator: Behemoth at {} none — waiting until the wait ends", ctx.maps().info(h.mapId()).name());
            }
            locatorTold = none;
        }
        return false;
    }

    /** The locator's target list is read this long after coming to the map (it comes about 3 s after). */
    static final long LIST_SETTLE_MS = 6_000;
    private String listTold = "";
    private long listedNanos;
    private int wasListedMap;
    private long wasListedNs;
    private long wasListedSeenNs;
    private int listedComeMap;
    private long listedComeWall;
    /** A behemoth found gone from the list later was dead at most this long after it was last seen listed. */
    static final long LIST_DEATH_SLACK_MS = 10_000;
    private int listedMap;
    private long listedAtNs = Long.MIN_VALUE / 2;
    private boolean behemothListed;

    /**
     * {@code locatorList} (if the behemoth can be chosen in the locator it is on the map, if it cannot it is not): the
     * enemy locator lists only the NPCs on the map
     * ({@code PetLocatorGearInitializationCommand}). The behemoth not listed — on to the next map at once; listed — the
     * wait goes on until it is seen. True when the ship leaves.
     */
    private boolean listSaysGone(JsonNode s, WorldSnapshot.Pet pet, WorldSnapshot.Hero h, long now) {
        behemothListed = false;
        if (pet.locatorTargetsNanos() <= mapEnteredNanos) {
            return false;
        }
        boolean there = pet.locatorTargets().contains(BEHEMOTH_NPC);
        behemothListed = there;
        if (!there && wasListedMap == h.mapId() && pet.locatorTargetsNanos() > wasListedNs) {
            // gone from the list on the same map: dead (a reference behaviour times the respawn from the locator losing it)
            int[] sp = spawnPoint(h.mapId());
            // away or dead meanwhile (live 2026-11-14: gone 00:19:18, noticed 00:21:30 on coming back) — dead within a
            // few seconds of the last time it was listed, not when noticed
            long lastAlive = wallBase + (wasListedSeenNs - nanoBase) / 1_000_000;
            long killed = Math.min(wallMs(), lastAlive + LIST_DEATH_SLACK_MS);
            // the respawn counts from the death (a reference behaviour: death + 900 000 ms, its death the locator losing it
            // for 10 s; reference kill rewards 15:03–15:18 apart) — not dated back to its coming,
            // which put the timers minutes early after a long-lived one (a live night of 2026-11-14/15)
            memory.killed(h.mapId(), sp[0], sp[1], killed);
            log.info("Locator: Behemoth vanished from the list at {} — killed{}, next in {}",
                    ctx.maps().info(h.mapId()).name(), killed < wallMs() - 1_000 ? " (" + clock(wallMs() - killed) + " ago)" : "",
                    clock(killed + respawn(h.mapId()) - wallMs()));
            wasListedMap = 0;
        }
        if (there) {
            wasListedMap = h.mapId();
            wasListedNs = pet.locatorTargetsNanos();
            wasListedSeenNs = now;
        }
        if (there && pet.locatorTargetsNanos() != listedNanos) {
            // its coming into the list is its coming to the map (live 2026-11-13, 3-BL: 178 listed 8 s after
            // the ship left) — a sighting at its spawn: the timers start from it
            listedNanos = pet.locatorTargetsNanos();
            if (listedMap != h.mapId() || now - listedAtNs > 5 * 60_000_000_000L) {
                int[] sp = spawnPoint(h.mapId());
                memory.seen(h.mapId(), sp[0], sp[1], wallMs());
                listedComeMap = h.mapId();
                listedComeWall = wallMs();
                emptyAt.remove(h.mapId());
                behemothSeenAt = wallMs();
                behemothSeenMap = h.mapId();
                log.info("Locator: Behemoth appeared in the list at {} — it is on the map (spawn time recorded)",
                        ctx.maps().info(h.mapId()).name());
            }
            listedMap = h.mapId();
            listedAtNs = now;
        }
        if (!on(s, "locatorList", false) || now - mapEnteredNanos < LIST_SETTLE_MS * 1_000_000) {
            return false;
        }
        String key = (there ? "listed:" : "unlisted:") + h.mapId() + ":" + mapEnteredNanos;
        if (!key.equals(listTold)) {
            listTold = key;
            log.info("Locator: Behemoth {} in the target list on {} {}", there ? "yes" : "not", ctx.maps().info(h.mapId()).name(),
                    there ? "— it is on the map, waiting for it" : "— not on the map");
        }
        if (there) {
            return false;
        }
        int next = choose(h.mapId(), h.mapId());
        if (next == h.mapId()) {
            return false;
        }
        emptyAt.put(h.mapId(), wallMs());
        chosen = next;
        arrivedAt = 0;
        waitMap = 0;
        status = "Behemoth not in the locator list — flying to " + ctx.maps().info(next).name();
        return true;
    }

    /** The box after the kill (true while busy with it). */
    private boolean afterKill(JsonNode s) {
        if (!on(s, "collectBox", true)) {
            return false;
        }
        long since = (ctx.now() - deadAtNanos) / 1_000_000;
        if (since > BOX_MAX_MS) {
            return false;
        }
        int cfg = (int) number(s, "collectBoxConfig", 2);
        String formation = formation(text(s, "collectBoxFormation", "Veteran"));
        ctx.ship().want(new BotConfig.ShipMode(cfg, formation));
        if (boxes.tick(deadAt[0], deadAt[1])) {
            status = "Collecting " + boxes.currentName() + " from the Behemoth";
            return true;
        }
        if (since < BOX_APPEAR_MS) {
            ctx.nav().stop();
            status = "Waiting for the box from the Behemoth";
            return true;
        }
        return false;
    }

    /** {@code dodgeEnemies}: the wait point's neighbourhood searched this far for a point out of the enemies' reach. */
    public static final double DODGE_MAX = 1_200;

    private boolean backing;

    /**
     * On the way to the wait point (no flying round: move the opposite way, and once out of the circle run to the
     * point, and so on all the time): inside an offender's circle (any company, the config's avoid radius,
     * plus {@code dodgeMargin}) — straight away from its centre till out of it with the margin; out — straight on to the
     * point. Not once the locator has found the behemoth (then straight through).
     */
    public int[] around(JsonNode s, WorldSnapshot w, int[] p) {
        WorldSnapshot.Hero h = w.hero();
        if (!newStyle(s) || behemothListed || toBehemoth || onBehemoth || closing || !maps(s).contains(h.mapId())) {
            backing = false;
            return p;
        }
        double r = Math.max(300, ctx.config().get().flee().avoidRadius()) + Math.max(0, number(s, "dodgeMargin", 0));
        java.util.Set<Integer> offenders = ctx.stats().offenders.get();
        WorldSnapshot.Ship nearest = null;
        double nd = Double.MAX_VALUE;
        for (WorldSnapshot.Ship e : w.ships().values()) {
            if (offenders.contains(e.id()) && e.id() != h.id()) {
                double d = Math.hypot(h.x() - e.x(), h.y() - e.y());
                if (d < nd) {
                    nd = d;
                    nearest = e;
                }
            }
        }
        if (nearest == null || nd >= r) {
            if (backing) {
                log.info("Left the offender's circle — to the waiting point {}/{}", p[0] / 100, p[1] / 100);
            }
            backing = false;
            return p;
        }
        if (!backing) {
            log.info("In the offender's circle {} ({} from it) — backing away from it, then to the point again", nearest.name(), (int) nd);
        }
        backing = true;
        orbit.world.maps.MapCatalog.MapInfo info = ctx.maps().info(h.mapId());
        int width = info.width() > 0 ? info.width() : 21_000;
        int height = info.height() > 0 ? info.height() : 13_100;
        java.util.List<double[]> near = new java.util.ArrayList<>();
        for (WorldSnapshot.Ship e : w.ships().values()) {
            if (offenders.contains(e.id()) && e.id() != h.id()) {
                near.add(new double[] {e.x(), e.y()});
            }
        }
        int[] out = backAway(h.x(), h.y(), nearest.x(), nearest.y(), r + 200, near, r, width, height, backSide);
        backSide = out[2];
        return new int[] {out[0], out[1]};
    }

    /** Which side the last backing away turned to (+1 / −1, 0 straight): kept while equal, so it does not swing. */
    private int backSide;

    /** {@link #backAway}: a point kept this far from the map's edge while another way out of the circle is there. */
    public static final int EDGE_KEEP = 500;
    /** {@link #backAway}: the turn from straight away from the offender, in steps of this many degrees, up to ±150°. */
    static final int TURN_STEP_DEG = 15;

    /**
     * Where to back out of an offender's circle: straight away from him ({@code go} from his centre); when that point
     * lies nearer than {@link #EDGE_KEEP} to the map's edge (the radiation beyond it) or in another offender's circle,
     * the way is turned to either side, a step at a time, and the first point that is clear of every offender's circle
     * and {@link #EDGE_KEEP} inside the map is taken — the ship slides along the edge instead of running into it (live
     * on a BL map: an offender coming from the side of a wait point in a corner, the straight way led into the edge, the
     * point there was clamped next to the ship, and it stood in his fire). No such point: the edge itself is allowed —
     * every way is clamped into the map and the one leaving the most room to the nearest offender wins.
     *
     * @param side the side turned to last time (+1 / −1, 0 none): tried first at an equal turn
     * @return {x, y, side}
     */
    public static int[] backAway(double x, double y, double ox, double oy, double go, java.util.List<double[]> offenders,
                          double radius, int width, int height, int side) {
        double base = Math.atan2(y - oy, x - ox);
        if (x == ox && y == oy) {
            base = 0;
        }
        int first = side < 0 ? -1 : 1;
        int[] best = null;
        double bestRoom = -1;
        for (int deg = 0; deg <= 150; deg += TURN_STEP_DEG) {
            for (int sign : deg == 0 ? new int[] {0} : new int[] {first, -first}) {
                double a = base + Math.toRadians(deg * sign);
                double px = ox + Math.cos(a) * go;
                double py = oy + Math.sin(a) * go;
                boolean inside = px >= EDGE_KEEP && px <= width - EDGE_KEEP && py >= EDGE_KEEP && py <= height - EDGE_KEEP;
                if (inside && clearOf(new int[] {(int) px, (int) py}, offenders) >= radius) {
                    return new int[] {(int) px, (int) py, sign};
                }
                int cx = (int) Math.max(0, Math.min(width, px));
                int cy = (int) Math.max(0, Math.min(height, py));
                double room = clearOf(new int[] {cx, cy}, offenders);
                if (room > bestRoom + 1) {
                    bestRoom = room;
                    best = new int[] {cx, cy, sign};
                }
            }
        }
        return best;
    }

    /**
     * {@code trainStyle} (both behaviours of the farm among trains kept, switched in the config):
     * {@code "v1"} or none (every other behemoth config stays as it was) — as the restore point {@code best-2026-11-20} (the wait's dodge only from another company's
     * players, where they stand, rings of 300 within 1 200, no backing out of circles on the way, the way to the behemoth
     * through them only once flying to it); {@code "v2"} — the current one (offenders of any company, their flight
     * reckoned ahead, {@code dodgeMax}/{@code dodgeMargin}, {@link #around}, straight through once the locator has found it).
     */
    public static boolean newStyle(JsonNode s) {
        return "v2".equals(s.path("trainStyle").asText(""));
    }

    /** An enemy flying on is reckoned this much ahead (1.5 s of a ship's flight) when the ship steps aside. */
    public static final double LEAD = 750;

    /** The distance from the point to the nearest of {@code at}. */
    private static double clearOf(int[] p, List<double[]> at) {
        double min = Double.MAX_VALUE;
        for (double[] e : at) {
            min = Math.min(min, Math.hypot(e[0] - p[0], e[1] - p[1]));
        }
        return min;
    }

    /** {@code dodgeMax}: how far from the wait point the ship may step aside (up to the corner). */
    static double dodgeMax(JsonNode s) {
        return Math.max(300, number(s, "dodgeMax", DODGE_MAX));
    }
    private int[] dodgePoint;
    private boolean dodging;

    /**
     * {@code dodgeEnemies} (on unless turned off; at the point with the offenders' zone reaching the ship: move not far
     * from the zone, not nearer the offenders, not within their radius; once they leave, back nearer the point; the
     * behemoth in sight, the radius no longer counts): while waiting, enemy players within the config's avoid radius ({@code flee
     * avoidRadius}) of the wait point move the ship to the nearest point within {@link #DODGE_MAX} of it out of every
     * enemy's radius (or, none being, the one farthest from them); back to the point when they are gone. The behemoth
     * seen, this is not called: the way to it is as before.
     */
    public int[] dodge(JsonNode s, WorldSnapshot w, int[] p) {
        if (!on(s, "dodgeEnemies", true)) {
            dodging = false;
            return p;
        }
        WorldSnapshot.Hero h = w.hero();
        double radius = Math.max(300, ctx.config().get().flee().avoidRadius());
        boolean fresh = newStyle(s);
        double max = fresh ? dodgeMax(s) : DODGE_MAX;
        java.util.Set<Integer> group = PlayerFight.group(w);
        List<String> black = names(s, "blacklist");
        // another company's players and whoever attacked the ship this session, of any company
        java.util.Set<Integer> offenders = fresh ? ctx.stats().offenders.get() : java.util.Set.of();
        List<WorldSnapshot.Ship> enemies = w.ships().values().stream()
                .filter(e -> PlayerFight.enemy(e, h, group, black) || offenders.contains(e.id()) && e.id() != h.id()
                        && !group.contains(e.id()))
                .filter(e -> Math.hypot(e.x() - p[0], e.y() - p[1]) <= radius + max)
                .toList();
        // each enemy where he is and where he will be in LEAD_S if he flies on (live 2026-11-20: a train came
        // straight at the ship — at the edge of its circle it was caught in 2 s)
        List<double[]> at = new java.util.ArrayList<>();
        for (WorldSnapshot.Ship e : enemies) {
            at.add(new double[] {e.x(), e.y()});
            if (fresh && e.moving()) {
                double dx = e.targetX() - e.x();
                double dy = e.targetY() - e.y();
                double d = Math.hypot(dx, dy);
                double go = Math.min(d, LEAD);
                if (d > 1) {
                    at.add(new double[] {e.x() + dx / d * go, e.y() + dy / d * go});
                }
            }
        }
        if (at.stream().noneMatch(e -> Math.hypot(e[0] - p[0], e[1] - p[1]) <= radius)) {
            if (dodging) {
                log.info("Enemies moved away — back to the waiting point {}/{}", p[0] / 100, p[1] / 100);
            }
            dodging = false;
            dodgePoint = null;
            return p;
        }
        // out of every circle by a little (dodgeMargin, 100–200 near the behemoth), the nearest to the point
        double out = radius + (fresh ? Math.max(0, number(s, "dodgeMargin", 0)) : 0);
        if (dodgePoint != null && clearOf(dodgePoint, at) > out
                && Math.hypot(dodgePoint[0] - p[0], dodgePoint[1] - p[1]) <= max) {
            return dodgePoint; // the point taken still out of reach: kept
        }
        orbit.world.maps.MapCatalog.MapInfo info = ctx.maps().info(h.mapId());
        int width = info.width() > 0 ? info.width() : 21_000;
        int height = info.height() > 0 ? info.height() : 13_100;
        int[] best = null;
        double bestKey = Double.MAX_VALUE;
        int[] farthest = null;
        double farthestFree = clearOf(new int[] {h.x(), h.y()}, at);
        int step = fresh ? 150 : 300;
        int dirs = fresh ? 24 : 16;
        for (int ring = step; ring <= max; ring += step) {
            for (int a = 0; a < dirs; a++) {
                double ang = a * 2 * Math.PI / dirs;
                int x = (int) (p[0] + ring * Math.cos(ang));
                int y = (int) (p[1] + ring * Math.sin(ang));
                if (x < 300 || y < 300 || x > width - 300 || y > height - 300
                        || orbit.world.maps.ZoneGeometry.blocked(w, x, y)) {
                    continue;
                }
                int[] c = {x, y};
                double free = clearOf(c, at);
                if (free > out && ring < bestKey) {
                    bestKey = ring;
                    best = c;
                }
                if (free > farthestFree) {
                    farthestFree = free;
                    farthest = c;
                }
            }
        }
        int[] to = best != null ? best : farthest;
        if (to == null) {
            return dodgePoint != null ? dodgePoint : new int[] {h.x(), h.y()}; // nowhere better: stay
        }
        if (!dodging) {
            log.info("Enemies in {} from the waiting point — moving off to {}/{} ({} from the point, {} from the nearest enemy)",
                    (int) freeness(p, enemies), to[0] / 100, to[1] / 100, (int) Math.hypot(to[0] - p[0], to[1] - p[1]),
                    (int) freeness(to, enemies));
        }
        dodging = true;
        dodgePoint = to;
        return to;
    }

    /** {@code fightBoxes}: boxes this close to the behemoth are picked up in its fight. */
    static final double FIGHT_BOX_RADIUS = 600;

    /**
     * {@code fightBoxes} (on unless turned off; in the behemoth's fight, and only then, the boxes already there are
     * picked up): the behemoth's boxes (an earlier one's, by the spawn) within
     * {@link #FIGHT_BOX_RADIUS} of it are picked up while the lasers keep on it — a common collector in a fight the same
     * (a box near the target, the target shot at meanwhile). The ship's config and formation stay the fight's.
     */
    private boolean fightBoxes(JsonNode s, WorldSnapshot w, WorldSnapshot.Hero h, WorldSnapshot.Ship b) {
        if (!on(s, "fightBoxes", true)) {
            return false;
        }
        if (boxes.tickInFight(b.x(), b.y(), FIGHT_BOX_RADIUS)) {
            attacker.tick(false); // shooting on, the box picker steers
            status = "Fight: Behemoth, HP " + hp(b) + " — collecting " + boxes.currentName();
            return true;
        }
        return false;
    }

    /** {@code boxRuns}: behemoth boxes seen by a map's spawn this recently are worth a run there. */
    static final long BOX_SEEN_MS = 20 * 60_000L;
    /** A box run is made only with this much to spare before the ship must leave for its behemoth. */
    static final long BOX_RUN_SPARE_MS = 90_000;
    /** What a box run's pickup takes, roughly. */
    static final long BOX_RUN_PICK_MS = 45_000;
    /** When the behemoth's boxes were last seen by each map's spawn (wall ms); none seen there now — removed. */
    private final Map<Integer, Long> boxesSeen = new HashMap<>();
    /** The map a box run goes to (no waiting for its behemoth before the way there), 0 for none. */
    private int boxRunTo;

    private void watchBoxes(WorldSnapshot w, WorldSnapshot.Hero h, long wall) {
        if (h.mapId() == 0 || !BL_MAPS.contains(h.mapId())) {
            return;
        }
        int[] sp = spawnPoint(h.mapId());
        boolean any = w.collectables().values().stream()
                .anyMatch(b -> b.kind() == WorldSnapshot.CollectableKind.BOX && b.boxType() != null
                        && b.boxType().startsWith(BoxPicker.BEHEMOTH_BOX)
                        && Math.hypot(b.x() - sp[0], b.y() - sp[1]) <= SPAWN_BOX_RADIUS);
        if (any) {
            boxesSeen.put(h.mapId(), wall);
        } else if (Math.hypot(h.x() - sp[0], h.y() - sp[1]) <= SPAWN_SIGHT) {
            boxesSeen.remove(h.mapId()); // by the spawn and none in sight: taken
        }
    }

    /** The spawn's surroundings are in sight from this close. */
    static final double SPAWN_SIGHT = 1_500;

    /**
     * {@code boxRuns} (on unless turned off; a free window is used to fly round and collect boxes): while
     * waiting to leave for the next behemoth, a map whose spawn had the behemoth's boxes in the last
     * {@link #BOX_SEEN_MS} is flown to when the way there, the pickup and the way on to the chosen map leave
     * {@link #BOX_RUN_SPARE_MS} before the ship must be off; there the boxes are taken as on any wait, then the choice
     * goes on. True when a run starts.
     */
    private boolean boxRun(JsonNode s, WorldSnapshot.Hero h, long leaveIn) {
        if (!on(s, "boxRuns", true) || !on(s, "collectSpawnBoxes", true)) {
            return false;
        }
        long wall = wallMs();
        int best = 0;
        long bestCost = Long.MAX_VALUE;
        for (Map.Entry<Integer, Long> e : boxesSeen.entrySet()) {
            int m = e.getKey();
            if (m == h.mapId() || wall - e.getValue() > BOX_SEEN_MS || !maps(s).contains(m)) {
                continue;
            }
            long cost = travelMs(h.mapId(), m) + BOX_RUN_PICK_MS + travelMs(m, chosen) - travelMs(h.mapId(), chosen);
            if (cost + BOX_RUN_SPARE_MS <= leaveIn && cost < bestCost) {
                bestCost = cost;
                best = m;
            }
        }
        if (best == 0) {
            return false;
        }
        log.info("Window before departure {} — flying for Behemoth boxes to {} (saw {} ago), then to {}", clock(leaveIn),
                ctx.maps().info(best).name(), clock(wall - boxesSeen.get(best)), ctx.maps().info(chosen).name());
        boxesSeen.remove(best); // one run a sighting: seen again there, it is remembered again
        firstDone = true; // the box map is no place to wait for a «first» behemoth: the timers are known
        boxRunTo = best;
        chosen = best;
        arrivedAt = 0;
        waitMap = 0;
        status = "Flying for Behemoth boxes to " + ctx.maps().info(best).name();
        return true;
    }

    /** Other NPCs while no behemoth: those shooting at us ({@code defenceMode}) or all ({@code killOthers}). */
    private boolean fightWhileWaiting(BotConfig c, JsonNode s, WorldSnapshot w) {
        if (dodging) {
            attacker.clear(); // stepping away from players first: the NPC fight would hold the ship in their reach
            return false;
        }
        if (waitOver(w.hero().mapId())) {
            // the wait is over: no more fights here, on to the next map (live 2026-11-13, 3-BL: Attend IX one
            // after another kept the ship over two minutes on a 30 s wait)
            attacker.clear();
            return false;
        }
        boolean all = on(s, "killOthers", false);
        boolean defence = on(s, "defenceMode", true);
        if (!all && !defence) {
            attacker.clear();
            return false;
        }
        WorldSnapshot.Hero h = w.hero();
        if (!all) {
            return defendInPlace(w, h);
        }
        int[] p = side != null && sideMap == h.mapId() ? side : waitPoint(h.mapId());
        if (attacker.targetId() != 0) {
            WorldSnapshot.Ship t = w.ships().get(attacker.targetId());
            boolean leashed = t == null || Math.hypot(t.x() - p[0], t.y() - p[1]) <= LEASH;
            if (leashed && attacker.tick(true)) {
                status = "Fight at the waiting point";
                return true;
            }
            attacker.clear();
        }
        WorldSnapshot.Ship t = w.ships().values().stream()
                .filter(WorldSnapshot.Ship::npc)
                .filter(x -> !isBehemoth(x))
                .filter(x -> Math.hypot(x.x() - p[0], x.y() - p[1]) <= LEASH)
                .filter(x -> !attacker.gaveUp(x.id()))
                .filter(x -> Targets.attackable(c, x, h.mapId()))
                .min(Comparator.comparingDouble(x -> x.distanceTo(h.x(), h.y())))
                .orElse(null);
        if (t == null) {
            return false;
        }
        attacker.target(t);
        attacker.tick(true);
        foughtOnTheWay = true;
        status = "Fight at the waiting point";
        return true;
    }

    /** NPCs shoot from about this far; one farther is not shot back at. */
    static final double DEFEND_REACH = 900;
    /**
     * Shot back at only this close to the wait point (no fire at NPCs on the way to the point: only at the point while
     * waiting, passively, if they shoot first); the step aside from a train is ~300.
     */
    static final double DEFEND_AT_POINT = 700;

    /**
     * {@code defenceMode}: an NPC shooting at the ship is shot back at where the ship is — it does not chase it nor
     * keep its distance, the wait (or the way to the wait point) goes on (live 2026-11-13, 2-BL: Attend IX
     * kept off at its radius took the ship off the point, the fight was left, back to the point, shot again — three
     * times). Always false: the wait goes on in the same tick.
     */
    private boolean defendInPlace(WorldSnapshot w, WorldSnapshot.Hero h) {
        int[] p = side != null && sideMap == h.mapId() ? side : waitPoint(h.mapId());
        if (p != null && Math.hypot(h.x() - p[0], h.y() - p[1]) > DEFEND_AT_POINT) {
            attacker.clear(); // on the way to the point: no fight
            return false;
        }
        if (h.cloaked()) {
            // NPCs do not see a cloaked ship; "shooting at us" is the attack from before the cloak, not cleared yet — a
            // shot back would only take the cloak off and its charge with it (live 2026-11-14 on int1: a charge a minute)
            attacker.clear();
            return false;
        }
        if (attacker.targetId() != 0) {
            WorldSnapshot.Ship t = w.ships().get(attacker.targetId());
            if (t != null && t.distanceTo(h.x(), h.y()) <= DEFEND_REACH && attacker.tick(false)) {
                foughtOnTheWay = true;
                return false;
            }
            attacker.clear();
        }
        WorldSnapshot.Ship t = w.ships().values().stream()
                .filter(WorldSnapshot.Ship::npc)
                .filter(x -> !isBehemoth(x))
                .filter(x -> !x.cloaked() && !attacker.gaveUp(x.id()))
                .filter(x -> x.attackTargetId() == h.id() || h.attackers().contains(x.id()))
                .filter(x -> x.distanceTo(h.x(), h.y()) <= DEFEND_REACH)
                .min(Comparator.comparingDouble(x -> x.distanceTo(h.x(), h.y())))
                .orElse(null);
        if (t != null) {
            log.info("{} is shooting at us — firing back without moving", t.name());
            attacker.target(t);
            attacker.tick(false);
            foughtOnTheWay = true;
        }
        return false;
    }

    /** {@code waitFirst}: at most this much more than a respawn on the first map. */
    static final long FIRST_SPARE_MS = 120_000;
    private boolean firstDone;
    private boolean firstTold;

    /**
     * {@code waitFirst} (stay on the very first map until its behemoth comes, then go round the maps): until a behemoth has been seen (or a train taken as its kill), the first map is
     * not left — at most a respawn and {@link #FIRST_SPARE_MS}; after that the round as usual, by the timers.
     */
    private boolean waitingFirst(int map) {
        if (relearnMaps.contains(map)) {
            return relearning(map);
        }
        if (!on(settings(), "waitFirst", false) || firstDone) {
            return false;
        }
        if (behemothSeenAt > 0 || !trainCounted.isEmpty() || dueAt(map, wallMs()) > 0) {
            firstDone = true;
            log.info("Behemoth was here — continuing the round by the timers");
            return false;
        }
        long waited = (ctx.now() - waitStarted) / 1_000_000;
        if (waited > respawn(map) + FIRST_SPARE_MS) {
            firstDone = true;
            log.info("On {} for {} no Behemoth — on around the loop", ctx.maps().info(map).name(), clock(waited));
            return false;
        }
        if (!firstTold) {
            firstTold = true;
            log.info("Waiting for the first Behemoth on {}, without flying off (till {})", ctx.maps().info(map).name(),
                    clock(respawn(map) + FIRST_SPARE_MS));
        }
        return true;
    }

    private int unknownTold;
    private int unknownLeaveTold;

    /**
     * {@code waitUnknown} (with no timer the ship should wait in place until the behemoth appears; live
     * 2026-11-17 at night: 2-BL's time unknown, two minutes there and on, again and again, a train
     * waiting by its spawn): on a map whose behemoth's time is not known the ship stays till it comes — at most a respawn
     * and {@link #FIRST_SPARE_MS} — leaving earlier only for a known one on another map when its flight must start.
     */
    private boolean holdUnknown(int map) {
        JsonNode s = settings();
        if (!on(s, "waitUnknown", false)) {
            return false;
        }
        long wall = wallMs();
        if (dueAt(map, wall) > 0 || skipped(map)) {
            return false;
        }
        long waited = (ctx.now() - waitStarted) / 1_000_000;
        if (waited > respawn(map) + FIRST_SPARE_MS) {
            return false;
        }
        for (int m : maps(s)) {
            if (m == map || skipped(m)) {
                continue;
            }
            long due = dueAt(m, wall);
            if (due > wall - 30_000 && due - travelMs(map, m) - lead() <= wall) {
                if (unknownLeaveTold != m * 1000 + map) {
                    unknownLeaveTold = m * 1000 + map;
                    log.info("{}: time unknown, but on {} Behemoth by timer in {} — flying to it",
                            ctx.maps().info(map).name(), ctx.maps().info(m).name(), clock(Math.max(0, due - wall)));
                }
                return false;
            }
        }
        if (unknownTold != map) {
            unknownTold = map;
            log.info("{}: Behemoth time unknown — waiting here until it appears (until {}); earlier I fly only to a known one"
                    + " on another map", ctx.maps().info(map).name(), clock(respawn(map) + FIRST_SPARE_MS));
        }
        return true;
    }

    /**
     * {@code relearnTimers} (timers learned, then something changed and no behemoth is found for a while: wait on each
     * map until it comes, on all three maps; live the night of 2026-11-14/15: from 01:00 to 07:44 the ship
     * came early by its timers, waited ~2 min, "no behemoth", on, forever): no behemoth
     * seen for {@code relearnMinutes} (20) while working by the timers — the timers of the BL maps forgotten, and on each
     * map without one the ship waits, not leaving, until its behemoth comes (at most a respawn and
     * {@link #FIRST_SPARE_MS}); all three learned — the round by the timers again.
     */
    private final java.util.Set<Integer> relearnMaps = new java.util.TreeSet<>();
    private final java.util.Set<Integer> relearnTold = new java.util.HashSet<>();
    private long relearnAt;
    /** When the module began (wall ms), the start of the silence before the first behemoth. */
    private long startedWall;

    private void relearnCheck(JsonNode s, long wall) {
        if (startedWall == 0) {
            startedWall = wall;
        }
        if (!on(s, "relearnTimers", false) || !relearnMaps.isEmpty()) {
            return;
        }
        long last = Math.max(Math.max(behemothSeenAt, startedWall), relearnAt);
        long limit = (long) number(s, "relearnMinutes", 20) * 60_000;
        boolean byTimers = maps(s).stream().anyMatch(m -> dueAt(m, wall) > 0);
        if (limit <= 0 || wall - last < limit || !byTimers) {
            return;
        }
        log.warn("No Behemoth in sight {} — timings seem off: forgetting them and learning again (on each map waiting up to"
                + " spawn)", clock(wall - last));
        for (int m : maps(s)) {
            memory.forget(m);
            relearnMaps.add(m);
        }
        relearnTold.clear();
        relearnAt = wall;
        waitStarted = ctx.now();
    }

    /** On a map being learned again: wait till its behemoth comes; true while waiting. */
    private boolean relearning(int map) {
        if (dueAt(map, wallMs()) > 0 || behemothSeenMap == map && behemothSeenAt >= relearnAt) {
            relearnMaps.remove(map);
            log.info("{}: Behemoth timing learned anew{}", ctx.maps().info(map).name(),
                    relearnMaps.isEmpty() ? " — all maps, then by timers" : ", left " + relearnMaps.size());
            return false;
        }
        long waited = (ctx.now() - waitStarted) / 1_000_000;
        if (waited > respawn(map) + FIRST_SPARE_MS) {
            relearnMaps.remove(map);
            log.info("On {} for {} no Behemoth — moving on", ctx.maps().info(map).name(), clock(waited));
            return false;
        }
        if (relearnTold.add(map)) {
            log.info("Relearning timing: waiting for the Behemoth at {}, without flying off (till {})", ctx.maps().info(map).name(),
                    clock(respawn(map) + FIRST_SPARE_MS));
        }
        return true;
    }

    /** A way to the wait point longer than the straight line (server zones, players) gets this much more. */
    static final long WAY_GRACE_NS = 60_000_000_000L;

    /**
     * The wait on the map is over: the point reached — the wait there done; not reached yet — the reckoned way and
     * {@link #WAY_GRACE_NS} more (live 2026-11-13, 2-BL: a detour round the server's zones ate the wait).
     */
    private boolean waitOver(int map) {
        holdNote = null;
        if (waitMap != map || ctx.now() < waitUntil + (reachedMap == map ? 0 : WAY_GRACE_NS)) {
            return false;
        }
        long left = respawn(map) + FIRST_SPARE_MS - (ctx.now() - waitStarted) / 1_000_000;
        if (waitingFirst(map)) {
            holdNote = "first since start, standing until it spawns (until " + clock(Math.max(0, left)) + ")";
            return false;
        }
        if (holdUnknown(map)) {
            holdNote = "time unknown, standing until it spawns (until " + clock(Math.max(0, left)) + ")";
            return false;
        }
        WorldSnapshot w = ctx.world().get();
        long maxLeft = Math.max(0, (waitUntil + TRAIN_WAIT_MAX_NS - ctx.now()) / 1_000_000);
        if (trainComing(w, w.hero())) {
            holdNote = "a train is at the spawn point — it is waiting for it (until " + clock(maxLeft) + ")";
            return false;
        }
        if (behemothListed && ctx.now() - waitUntil < TRAIN_WAIT_MAX_NS) {
            holdNote = "the locator sees it on the map (until " + clock(maxLeft) + ")";
            return false; // it is on the map by the locator's list: wait for it
        }
        if (enemyNear(w, w.hero()) && ctx.now() - waitUntil < TRAIN_WAIT_MAX_NS) {
            if (!enemyWaitTold) {
                enemyWaitTold = true;
                log.info("Enemies nearby — not leaving the point until they go (up to 3 min)");
            }
            holdNote = "enemies nearby — not launching (until " + clock(maxLeft) + ")";
            return false;
        }
        return true;
    }

    /** Why the ship still waits once the map's own wait is over, for the status; {@code null} — it is not over. */
    private String holdNote;

    /** Flies to the map's wait point and waits; the wait over and no behemoth: the next map. */
    private void waitHere(JsonNode s, WorldSnapshot.Hero h) {
        if (beacon(s, h, wallMs())) {
            return;
        }
        int[] p = standPoint(s, ctx.world().get());
        avoidSpawn(s, h.mapId(), p);
        p = dodge(s, ctx.world().get(), p);
        p = around(s, ctx.world().get(), p);
        double dist = Math.hypot(p[0] - h.x(), p[1] - h.y());
        BotConfig.General g = ctx.config().get().general();
        long now = ctx.now();
        if (waitMap == h.mapId() && dist <= ARRIVE && reachedMap != h.mapId()) {
            // the first time at the point on this map: the whole wait there, however long the way took (live
            // 2026-11-13, 2-BL: a detour round the server's zones ate the wait, the ship left in 0.5 s);
            // once a map, so fights by the point do not start it again
            reachedMap = h.mapId();
            reachedAt = now;
            waitUntil = Math.max(waitUntil, now + (long) number(s, "changeMapSeconds", 30) * 1_000_000_000L);
        }
        if (waitOver(h.mapId())) {
            // the wait is over, the point reached or not
            long wall = wallMs();
            long due = dueAt(h.mapId(), wall);
            long came = wallBase + (waitStarted - nanoBase) / 1_000_000;
            boolean seenHere = behemothSeenMap == h.mapId() && behemothSeenAt >= came;
            if (due > 0 && due <= wall && !seenHere && came > due) {
                // came after it was due: it may have come and gone before the ship (live 2026-11-16, 3-BL:
                // 40 s late, a train had killed it) — taken as killed by others when due, the next a respawn on
                int[] sp = spawnPoint(h.mapId());
                memory.killed(h.mapId(), sp[0], sp[1], due);
                log.info("{}: arrived at {} past the Behemoth time — not seen, assuming others killed it: next in {}",
                        ctx.maps().info(h.mapId()).name(), clock(came - due), clock(due + respawn(h.mapId()) - wall));
            } else if (due > 0 && due <= wall && !seenHere) {
                // here when it was due and it did not come: the timer is wrong — unknown now, not rolled on (a reference log
                // «post_zero_unknown»; the live night of 2026-11-14/15: rolled on and on, early each time)
                memory.forgetTimes(h.mapId());
                log.info("{}: by the timer the Behemoth should have been {} ago, it's not here — timer wrong, forgetting it",
                        ctx.maps().info(h.mapId()).name(), clock(wall - due));
                if (holdUnknown(h.mapId())) {
                    // its time unknown now: waited on here like any map not known (the case of a timer gone wrong
                    // after the ship left) — a wrong timer was most often early, it may come yet
                    return;
                }
            }
            emptyAt.put(h.mapId(), wall);
            int next = choose(h.mapId(), h.mapId());
            log.info("Behemoth on {} none {} s — {}", ctx.maps().info(h.mapId()).name(), (now - waitStarted) / 1_000_000_000L,
                    next == h.mapId() ? "still waiting" : "flying to " + ctx.maps().info(next).name());
            chosen = next;
            arrivedAt = 0;
            waitMap = 0;
            return;
        }
        if (dist > ARRIVE) {
            arrivedAt = 0;
            ctx.ship().want(g.travel());
            if (ctx.nav().idle() || Math.hypot(ctx.nav().destination().x() - p[0], ctx.nav().destination().y() - p[1]) > 50) {
                ctx.nav().moveTo(p[0], p[1], dist < 2_500);
            }
            ctx.nav().tick();
            cloak(s, h); // on the way to the point too: NPCs by the portal lose sight of us
            status = "Flying to wait for the Behemoth: " + p[0] / 100 + "/" + p[1] / 100;
            return;
        }
        ctx.ship().want(g.roam());
        long wall = wallMs();
        long change = (long) number(s, "changeMapSeconds", 30) * 1_000;
        if (arrivedAt == 0 && departFrom != 0 && departFrom != h.mapId() && departAt > 0) {
            long took = wall - departAt;
            if (took > 10_000 && took < TRAVEL_LEARN_MAX_MS && ctx.stats().deaths.get() == departDeaths && !foughtOnTheWay) {
                String key = departFrom + ">" + h.mapId();
                Long before = travel.get(key);
                // a long flight is not averaged away: arriving late loses the behemoth to a train, early only waits
                travel.put(key, before == null ? took : Math.max(took, (before + took) / 2));
                log.info("Travel {} → {}: {}", ctx.maps().info(departFrom).name(), ctx.maps().info(h.mapId()).name(),
                        clock(took));
            }
            departFrom = 0;
            departAt = 0;
        }
        cloak(s, h);
        if (arrivedAt == 0) {
            arrivedAt = now;
            ctx.nav().stop();
        }
        if (now >= checkAt) {
            checkAt = now + 5_000_000_000L;
            int better = choose(h.mapId(), 0);
            if (better != h.mapId() && dueAt(h.mapId(), wall) <= 0 && !behemothListed && !waitingFirst(h.mapId())
                    && !holdUnknown(h.mapId())) {
                // here nothing is due by the clock, there one is: leave now, the flight counted
                log.info("On {} Behemoth is due earlier — moving there", ctx.maps().info(better).name());
                emptyAt.put(h.mapId(), wall);
                chosen = better;
                arrivedAt = 0;
                waitMap = 0;
                return;
            }
        }
        status = holdNote != null ? "Waiting for the Behemoth: " + holdNote : "Waiting for the Behemoth, " + clock(Math.max(0, waitUntil - now) / 1_000_000);
    }

    /**
     * The map to go to: where the behemoth can be caught soonest, the flight there counted. {@code leaving} is not
     * chosen while another map is (the wait there just ran out).
     */
    int choose(int here, int leaving) {
        List<Integer> maps = maps(settings());
        long wall = wallMs();
        int best = 0;
        long bestAt = Long.MAX_VALUE;
        for (int m : maps) {
            if (m == leaving && maps.size() > 1 || skipped(m) && maps.stream().anyMatch(x -> !skipped(x))) {
                continue;
            }
            long arrive = wall + travelMs(here, m);
            long due = dueAt(m, wall);
            long empty = emptyAt.getOrDefault(m, 0L);
            long at;
            if (due > 0) {
                at = Math.max(due, arrive);
            } else if (empty > 0 && wall - empty < respawn(m)) {
                // looked a while ago and none came: within one respawn of that, on average halfway; never later than a map
                // nobody has looked at yet (live 2026-11-13: a tie sent the ship back to 1-BL, 3-BL unseen)
                at = Math.max(empty + respawn(m) / 2, arrive) + UNKNOWN_PENALTY_MS + 1_000;
            } else {
                at = arrive + UNKNOWN_PENALTY_MS;
            }
            if (at < bestAt) {
                bestAt = at;
                best = m;
            }
        }
        if (best == 0) {
            best = maps.isEmpty() ? here : maps.get(0);
        }
        return best;
    }

    /**
     * When the soonest behemoth of the config's maps is due (wall ms), or 0 when any of them is not known — read only, for
     * the breaks on another config while waiting ({@code orbit.bot.run.BehemothBreaks}).
     */
    public long soonestDue() {
        long wall = wallMs();
        long soonest = Long.MAX_VALUE;
        for (int m : maps(settings())) {
            long due = dueAt(m, wall);
            if (due <= 0) {
                return 0;
            }
            soonest = Math.min(soonest, due);
        }
        return soonest == Long.MAX_VALUE ? 0 : soonest;
    }

    /** Unseen respawns a timer is rolled over at most (reference: 3), then it is unknown. */
    static final int MAX_UNWATCHED = 3;

    /** When the map's behemoth is due by its last death in sight, or 0 when not known (or long past). */
    public long dueAt(int map, long wall) {
        long respawn = respawn(map);
        long best = 0;
        boolean roll = on(settings(), "arriveOnTime", false);
        long grace = (long) number(settings(), "changeMapSeconds", 30) * 1_000 + 60_000;
        for (SpawnMemory.Spawn k : memory.spawns(map)) {
            long at = k.expectedAt(respawn);
            if (roll && at > 0 && at + grace < wall && k.lastSeen() < at) {
                // nobody watched it come (a reference «unwatched rollover»): taken by others then, the next one a respawn on
                long cycles = (wall - grace - at) / respawn + 1;
                if (cycles > MAX_UNWATCHED) {
                    continue; // reference «stale_dropped … limit=3»: so many unseen, the timer says nothing any more
                }
                at += respawn * cycles;
            }
            if (at > 0 && at + respawn > wall && (best == 0 || at < best)) {
                best = at;
            }
        }
        return best;
    }

    private long respawn(int map) {
        long seconds = (long) number(settings(), "respawnSeconds", 0);
        if (seconds > 0) {
            return seconds * 1_000;
        }
        long minutes = (long) number(settings(), "respawnMinutes", 0);
        // 15:00 from the death (a reference constant): the shortest "death → next" learned came out minutes short when a
        // death was dated back to the coming (9:36 on 2-BL, a live night of 2026-11-14/15)
        return minutes > 0 ? minutes * 60_000 : DEFAULT_RESPAWN_MS;
    }

    /** Enemies gone within this of a portal went through it. */
    static final double EXIT_NEAR = 1_500;
    /** So many through one portal within {@link #EXIT_WINDOW_NS}: a train left that way. */
    static final long EXIT_WINDOW_NS = 30_000_000_000L;
    /** The ship goes after a train this long after it left, not on its heels. */
    static final long FOLLOW_DELAY_NS = 20_000_000_000L;
    /** A train is followed only to a map whose behemoth is unknown or due within this. */
    static final long FOLLOW_KNOWN_MS = 120_000;
    /** A train's leaving is acted on within this. */
    static final long FOLLOW_MAX_NS = 180_000_000_000L;
    private final Map<Integer, int[]> enemiesSeen = new HashMap<>();
    private final Map<Integer, List<Long>> exits = new HashMap<>();
    private int trainLeftTo;
    private long trainLeftAt;

    /**
     * {@code followTrain} (the ship did not follow a train that went there because the behemoth was about to appear):
     * enemies vanishing by a portal, {@link #TRAIN_MIN} within {@link #EXIT_WINDOW_NS} — a
     * train left for that map; it knows the timers, so the behemoth is due there.
     */
    private void watchTrainLeave(WorldSnapshot w, WorldSnapshot.Hero h) {
        JsonNode s = settings();
        if (!on(s, "followTrain", false) || !maps(s).contains(h.mapId()) || h.id() == 0) {
            return;
        }
        long now = ctx.now();
        if (w.death() != null || now - mapEnteredNanos < 5_000_000_000L) {
            enemiesSeen.clear(); // dead or just come: the map is listed afresh, nobody left
            return;
        }
        java.util.Set<Integer> group = PlayerFight.group(w);
        List<String> black = names(s, "blacklist");
        java.util.Set<Integer> present = new java.util.HashSet<>();
        for (WorldSnapshot.Ship e : w.ships().values()) {
            if (PlayerFight.enemy(e, h, group, black)) {
                present.add(e.id());
                enemiesSeen.put(e.id(), new int[] {e.x(), e.y()});
            }
        }
        for (java.util.Iterator<Map.Entry<Integer, int[]>> it = enemiesSeen.entrySet().iterator(); it.hasNext(); ) {
            Map.Entry<Integer, int[]> e = it.next();
            if (present.contains(e.getKey())) {
                continue;
            }
            it.remove();
            if (w.destroyed().containsKey(e.getKey())) {
                continue;
            }
            int[] at = e.getValue();
            for (orbit.world.maps.MapCatalog.Portal q : ctx.maps().portals(h.mapId())) {
                if (Math.hypot(at[0] - q.x(), at[1] - q.y()) <= EXIT_NEAR && maps(s).contains(q.toId())) {
                    List<Long> list = exits.computeIfAbsent(q.toId(), k -> new java.util.ArrayList<>());
                    list.removeIf(t -> now - t > EXIT_WINDOW_NS);
                    list.add(now);
                    if (list.size() >= TRAIN_MIN && (trainLeftTo != q.toId() || now - trainLeftAt > FOLLOW_MAX_NS)) {
                        trainLeftTo = q.toId();
                        trainLeftAt = now;
                        log.info("Train ({} enemies) left {} on {} — Behemoth seems to be there: following via {} s",
                                list.size(), ctx.maps().info(h.mapId()).name(), ctx.maps().info(q.toId()).name(),
                                FOLLOW_DELAY_NS / 1_000_000_000L);
                    }
                    break;
                }
            }
        }
    }

    /** True when the ship sets off after a train ({@code followTrain}). */
    private boolean followTrain(WorldSnapshot.Hero h) {
        if (trainLeftTo == 0 || onBehemoth) {
            return false;
        }
        long since = ctx.now() - trainLeftAt;
        if (since > FOLLOW_MAX_NS || h.mapId() == trainLeftTo) {
            trainLeftTo = 0;
            return false;
        }
        if (since < FOLLOW_DELAY_NS) {
            return false;
        }
        long wall = wallMs();
        long there = dueAt(trainLeftTo, wall);
        long here = dueAt(h.mapId(), wall);
        if (there > 0 && there - wall > FOLLOW_KNOWN_MS || behemothListed || here > 0 && here - wall < FOLLOW_KNOWN_MS) {
            // its timer is known and far, or ours comes first (live 2026-11-14: off after a train to 3-BL, its
            // behemoth dead 2 min before, while 1-BL's came by the clock)
            log.info("Train left for {}, but there Behemoth {} — not following it", ctx.maps().info(trainLeftTo).name(),
                    there > 0 ? "in " + clock(there - wall) : "unknown when");
            trainLeftTo = 0;
            return false;
        }
        chosen = trainLeftTo;
        trainLeftTo = 0;
        arrivedAt = 0;
        waitMap = 0;
        firstDone = true;
        status = "Flying after the train to " + ctx.maps().info(chosen).name();
        return true;
    }

    /** So many enemies make a train. */
    static final int TRAIN_MIN = 3;
    /** A train this near the spawn camps it. */
    static final double TRAIN_AT_SPAWN = 1_500;
    /** A train this near the spawn is coming to it. */
    static final double TRAIN_COMING = 4_000;
    /** Camping the spawn this long, the behemoth unseen: they killed it. */
    static final long TRAIN_CAMP_NS = 20_000_000_000L;
    /** The wait goes on at most this much longer for a coming train. */
    static final long TRAIN_WAIT_MAX_NS = 180_000_000_000L;
    private long trainSince;
    private final Map<Integer, Long> trainCounted = new HashMap<>();
    private boolean trainWaitTold;
    private boolean enemyWaitTold;

    /** The enemy players on the map within {@code radius} of the spawn. */
    private int enemiesBySpawn(WorldSnapshot w, WorldSnapshot.Hero h, double radius) {
        JsonNode s = settings();
        int[] sp = spawnPoint(h.mapId());
        java.util.Set<Integer> group = PlayerFight.group(w);
        List<String> black = names(s, "blacklist");
        return (int) w.ships().values().stream()
                .filter(x -> PlayerFight.enemy(x, h, group, black))
                .filter(x -> Math.hypot(x.x() - sp[0], x.y() - sp[1]) <= radius)
                .count();
    }

    /**
     * {@code trainTimer} (a train flew to 3-BL to kill the behemoth while the ship left; the bot never
     * sees a kill, so it has no timers): a train of {@link #TRAIN_MIN} enemies by the spawn for {@link #TRAIN_CAMP_NS},
     * the behemoth not in sight — they killed it: its death is recorded then and the next is due a respawn later.
     */
    private void watchTrain(WorldSnapshot w, WorldSnapshot.Hero h, long wall) {
        JsonNode s = settings();
        if (!on(s, "trainTimer", false) || !maps(s).contains(h.mapId()) || h.id() == 0 || onBehemoth) {
            trainSince = 0;
            return;
        }
        long now = ctx.now();
        int n = enemiesBySpawn(w, h, TRAIN_AT_SPAWN);
        if (n < TRAIN_MIN || findBehemoth(ctx.config().get(), w) != null) {
            trainSince = 0;
            return;
        }
        WorldSnapshot.Pet pet = w.pet();
        if (pet.locatorTargetsNanos() > mapEnteredNanos && wasListedMap != h.mapId()) {
            // the locator's list is here and has not had it: the train waits for it, it has not killed it (live
            // 2026-11-13, 2-BL: 13 by the spawn 20 s, 178 never listed — a false kill and a wrong timer)
            trainSince = 0;
            return;
        }
        if (trainSince == 0) {
            trainSince = now;
            return;
        }
        Long counted = trainCounted.get(h.mapId());
        if (now - trainSince >= TRAIN_CAMP_NS && (counted == null || wall - counted > respawn(h.mapId()) / 2)
                && dueAt(h.mapId(), wall) - wall < respawn(h.mapId()) / 2) {
            int[] sp = spawnPoint(h.mapId());
            memory.killed(h.mapId(), sp[0], sp[1], wall);
            trainCounted.put(h.mapId(), wall);
            log.info("{}: train ({} enemies) at the spawn point {} s, Behemoth not seen — counting it as killed, next in {}",
                    ctx.maps().info(h.mapId()).name(), n, (now - trainSince) / 1_000_000_000L, clock(respawn(h.mapId())));
        }
    }

    /**
     * {@code waitForTrain} (do not leave while a train is coming to us): the wait over, a train on the
     * map near the spawn and not counted as having killed it — the behemoth is likely due here: wait on, at most
     * {@link #TRAIN_WAIT_MAX_NS} more.
     */
    private boolean trainComing(WorldSnapshot w, WorldSnapshot.Hero h) {
        JsonNode s = settings();
        if (!on(s, "waitForTrain", false) || ctx.now() - waitUntil > TRAIN_WAIT_MAX_NS) {
            return false;
        }
        Long counted = trainCounted.get(h.mapId());
        if (counted != null && wallMs() - counted < respawn(h.mapId()) / 2) {
            return false; // they have killed it already
        }
        long due = dueAt(h.mapId(), wallMs());
        if (due > 0 && due - wallMs() > 120_000) {
            return false; // by the timer the next is far: the train is still there after the kill (live 2026-11-14)
        }
        int n = enemiesBySpawn(w, h, TRAIN_COMING);
        long now = ctx.now();
        if (n >= TRAIN_MIN) {
            if (!trainWaitTold) {
                trainWaitTold = true;
                log.info("{}: train ({} enemies) at the spawn point — Behemoth seems to be coming soon: waiting on",
                        ctx.maps().info(h.mapId()).name(), n);
            }
            trainSeenMap = h.mapId();
            trainSeenNs = now;
            return true;
        }
        // seen from the wait point at the edge of the view the train flickers in and out of sight: held on a while
        // after its last look (live 2026-11-17, 2-BL 08:05: "waiting on", then gone 4 s later — the
        // timer unknown, the train there was all there was to go by)
        return trainSeenMap == h.mapId() && now - trainSeenNs < TRAIN_STICKY_NS;
    }

    /** A train seen by the spawn keeps the ship waiting this long after it was last in sight. */
    static final long TRAIN_STICKY_NS = 45_000_000_000L;
    private int trainSeenMap;
    private long trainSeenNs;

    /** Seconds between looks for a freer side ({@code freeSide}). */
    static final long SIDE_LOOK_NS = 3_000_000_000L;
    /** A point this much farther from the nearest enemy is worth moving to. */
    static final double SIDE_BETTER = 800;
    /** Nearer than this an enemy makes any freer point worth it. */
    static final double SIDE_CLOSE = 1_500;
    /** Enemies farther than this from where the ship stands do not move it (live 2026-11-13: moved for 12 000). */
    static final double SIDE_SAFE = 3_000;
    static final int SIDE_DIRECTIONS = 16;

    private int[] side;
    private int[] sideBase;
    private int sideMap;
    private long sideAt = Long.MIN_VALUE / 2;
    /** The spawn circle flown round now (map, x, y, r), set by the bot thread, read by any. */
    private volatile double[] spawnCircle;

    /**
     * Where to stand while waiting. {@code freeSide} (wait at a point near the behemoth on the side where nobody is):
     * on a ring of {@code freeSideRadius} round the spawn, the point farthest from the enemy players in
     * sight; none in sight — the wait point (or the side taken before). Otherwise the wait point.
     */
    int[] standPoint(JsonNode s, WorldSnapshot w) {
        int map = w.hero().mapId();
        int[] zone = on(s, "waitInZone", false) ? zonePoint(map) : null;
        int[] safe = zone == null && on(s, "learnSafeSpot", false) ? safeSpot(map) : null;
        int[] base = zone != null ? zone : safe != null ? safe
                : on(s, "awayFromPortals", false) ? awayFromPortals(s, map) : waitPoint(map);
        if (!on(s, "freeSide", false)) {
            return base;
        }
        if (sideBase != null && sideMap == map && Math.hypot(sideBase[0] - base[0], sideBase[1] - base[1]) > 400) {
            // the base moved (the walls came, the safe spot was learned): a side taken from the old one is dropped (live
            // 2026-11-14, 2-BL: 69/70 taken before the walls came, behind one, kept over the safe 68/20)
            side = null;
            sideAt = Long.MIN_VALUE / 2;
        }
        sideBase = base;
        int[] current = side != null && sideMap == map ? side : base;
        long now = ctx.now();
        if (now - sideAt < SIDE_LOOK_NS && sideMap == map) {
            return current;
        }
        sideAt = now;
        sideMap = map;
        WorldSnapshot.Hero h = w.hero();
        java.util.Set<Integer> group = PlayerFight.group(w);
        List<String> black = names(s, "blacklist");
        List<WorldSnapshot.Ship> enemies = w.ships().values().stream()
                .filter(x -> PlayerFight.enemy(x, h, group, black)).toList();
        if (enemies.isEmpty()) {
            side = current;
            return current;
        }
        int[] sp = spawnPoint(map);
        double r = number(s, "freeSideRadius", 2_000);
        orbit.world.maps.MapCatalog.MapInfo info = ctx.maps().info(map);
        int width = info.width() > 0 ? info.width() : 21_000;
        int height = info.height() > 0 ? info.height() : 13_100;
        int[] best = current;
        double bestScore = freeness(current, enemies);
        double currentScore = bestScore;
        List<int[]> candidates = new java.util.ArrayList<>();
        candidates.add(base);
        if (zone != null) {
            // waiting in the preferred zone: a freer place is looked for in the zone, not by the spawn (live 2026-11-13:
            // from the zone by the edge the ship went to the ring round the spawn)
            candidates.addAll(zoneCells(map));
        } else {
            for (int i = 0; i < SIDE_DIRECTIONS; i++) {
                double a = 2 * Math.PI * i / SIDE_DIRECTIONS;
                candidates.add(new int[] {(int) (sp[0] + r * Math.cos(a)), (int) (sp[1] + r * Math.sin(a))});
            }
        }
        BotConfig.Zones zones = ctx.config().get().zones().get(map);
        BotConfig.ZoneGrid avoided = zones == null ? null : zones.avoided();
        boolean paths = on(s, "awayFromPortals", false);
        orbit.bot.nav.PathFinder sidePf = orbit.bot.nav.PathFinder.of(w, ctx.maps(), false);
        for (int[] p : candidates) {
            if (p[0] < 500 || p[1] < 500 || p[0] > width - 500 || p[1] > height - 500
                    || p != base && avoided != null && avoided.contains(p[0], p[1], width, height)
                    || p != base && paths && fromPaths(map, sp, p) < PATH_KEEP
                    || p != base && ctx.nav().inDanger(p[0], p[1])
                    || p != base && (!sidePf.free(p[0], p[1]) || !sidePf.clear(p[0], p[1], sp[0], sp[1]))) {
                continue;
            }
            double score = freeness(p, enemies);
            if (score > bestScore) {
                bestScore = score;
                best = p;
            }
        }
        if (best != current && currentScore < SIDE_SAFE
                && (bestScore > currentScore + SIDE_BETTER || currentScore < SIDE_CLOSE && bestScore > currentScore + 300)) {
            log.info("Strangers at the waiting point ({} from the nearest) — taking the free side {}/{} ({} from them)",
                    (int) currentScore, best[0] / 100, best[1] / 100, (int) bestScore);
            side = best;
            return best;
        }
        side = current;
        return current;
    }

    /** Trains come from a portal to the spawn and go on to another: a free side keeps this far from those ways. */
    static final double PATH_KEEP = 1_000;
    private final Map<String, int[]> pathPoints = new HashMap<>();
    private int[] lastPathLogged;

    /**
     * {@code awayFromPortals} (a point near the behemoth but not on the portal's side, so a train does not touch the
     * ship; as observed: trains go 1-BL → 2-BL → 3-BL, each map from one portal to the spawn and on to the
     * next): the point on the ring of {@code freeSideRadius} round the spawn farthest from the ways portal → spawn of
     * every portal on the map (the base's too: the revived come that way). The reference 1-BL point lay on such a way.
     */
    int[] awayFromPortals(JsonNode s, int map) {
        int[] sp = spawnPoint(map);
        int r = (int) number(s, "freeSideRadius", 2_000);
        String key = map + ":" + sp[0] + ":" + sp[1] + ":" + r;
        int[] cached = pathPoints.get(key);
        if (cached != null) {
            return cached;
        }
        orbit.world.maps.MapCatalog.MapInfo info = ctx.maps().info(map);
        int width = info.width() > 0 ? info.width() : 21_000;
        int height = info.height() > 0 ? info.height() : 13_100;
        BotConfig.Zones zones = ctx.config().get().zones().get(map);
        BotConfig.ZoneGrid avoided = zones == null ? null : zones.avoided();
        // the walls of the map count: no wall between the point and the spawn (live 2026-11-14, 2-BL:
        // 69/70 was behind the L-shaped wall from the spawn 69/50 — near by the line, far by the way)
        WorldSnapshot w = ctx.world().get();
        orbit.bot.nav.PathFinder pf = orbit.bot.nav.PathFinder.of(w, ctx.maps(), false);
        int[] best = null;
        double bestAway = -1;
        for (int ring : new int[] {r, r - 400, r + 400, r - 800, r + 800}) {
            for (int i = 0; i < 72; i++) {
                double a = 2 * Math.PI * i / 72;
                int[] p = {(int) (sp[0] + ring * Math.cos(a)), (int) (sp[1] + ring * Math.sin(a))};
                if (p[0] < 600 || p[1] < 600 || p[0] > width - 600 || p[1] > height - 600
                        || avoided != null && avoided.contains(p[0], p[1], width, height)
                        || !pf.free(p[0], p[1]) || !pf.clear(p[0], p[1], sp[0], sp[1])) {
                    continue;
                }
                // on the ring most points are as far from the ways as the spawn is: the farther from the portals wins
                double away = fromPaths(map, sp, p) + 0.1 * fromPortals(map, p);
                if (away > bestAway) {
                    bestAway = away;
                    best = p;
                }
            }
            if (best != null) {
                break;
            }
        }
        if (best == null) {
            best = waitPoint(map);
        } else if (!java.util.Arrays.equals(best, lastPathLogged)) {
            lastPathLogged = best;
            log.info("{}: waiting away from portal paths to the spawn point — {}/{} ({} from the nearest path, spawn point"
                    + " seen directly)", info.name(), best[0] / 100, best[1] / 100, (int) fromPaths(map, sp, best));
        }
        if (w.zones().isEmpty() && ctx.now() - mapEnteredNanos < 10_000_000_000L) {
            return best; // the map's zones not here yet: looked at again later
        }
        pathPoints.put(key, best);
        return best;
    }

    private double fromPortals(int map, int[] p) {
        double min = Double.MAX_VALUE;
        for (orbit.world.maps.MapCatalog.Portal q : ctx.maps().portals(map)) {
            min = Math.min(min, Math.hypot(p[0] - q.x(), p[1] - q.y()));
        }
        return min;
    }

    private final Map<Integer, int[]> zonePoints = new HashMap<>();

    /** The centres of the preferred zone's cells on the map (thinned to about 400). */
    private List<int[]> zoneCells(int map) {
        BotConfig.Zones zones = ctx.config().get().zones().get(map);
        BotConfig.ZoneGrid pref = zones == null ? null : zones.preferred();
        List<int[]> out = new java.util.ArrayList<>();
        if (pref == null) {
            return out;
        }
        orbit.world.maps.MapCatalog.MapInfo info = ctx.maps().info(map);
        int width = info.width() > 0 ? info.width() : 21_000;
        int height = info.height() > 0 ? info.height() : 13_100;
        int res = pref.resolution();
        for (int cy = 0; cy < pref.rows().size(); cy++) {
            String row = pref.rows().get(cy);
            for (int cx = 0; cx < row.length(); cx++) {
                if (row.charAt(cx) == '#') {
                    out.add(new int[] {(int) ((cx + 0.5) * width / res), (int) ((cy + 0.5) * height / res)});
                }
            }
        }
        if (out.size() > 400) {
            int k = out.size() / 400 + 1;
            List<int[]> thin = new java.util.ArrayList<>();
            for (int i = 0; i < out.size(); i += k) {
                thin.add(out.get(i));
            }
            return thin;
        }
        return out;
    }

    /**
     * {@code waitInZone} (a reference «Moving to behe zone»: a behemoth profile waits in the config's preferred zone,
     * far from the spawn by the map's edge — 1-BL the west strip, 2-BL the bottom edge, 3-BL the north-east corner — and
     * goes when the behemoth is there): the cell of the preferred zone farthest from the ways portal → spawn the trains
     * fly; {@code null} when the map has no preferred zone.
     */
    int[] zonePoint(int map) {
        int[] cached = zonePoints.get(map);
        if (cached != null) {
            return cached;
        }
        BotConfig.Zones zones = ctx.config().get().zones().get(map);
        BotConfig.ZoneGrid pref = zones == null ? null : zones.preferred();
        if (pref == null || pref.isEmpty()) {
            return null;
        }
        orbit.world.maps.MapCatalog.MapInfo info = ctx.maps().info(map);
        int width = info.width() > 0 ? info.width() : 21_000;
        int height = info.height() > 0 ? info.height() : 13_100;
        int[] sp = spawnPoint(map);
        int res = pref.resolution();
        int[] best = null;
        double bestAway = -1;
        for (int cy = 0; cy < pref.rows().size(); cy++) {
            String row = pref.rows().get(cy);
            for (int cx = 0; cx < row.length(); cx++) {
                if (row.charAt(cx) != '#') {
                    continue;
                }
                int[] p = {(int) ((cx + 0.5) * width / res), (int) ((cy + 0.5) * height / res)};
                if (p[0] < 300 || p[1] < 300 || p[0] > width - 300 || p[1] > height - 300) {
                    continue;
                }
                double away = fromPaths(map, sp, p) + 0.1 * fromPortals(map, p);
                if (away > bestAway) {
                    bestAway = away;
                    best = p;
                }
            }
        }
        if (best != null) {
            log.info("{}: waiting in the config's preferred zone — {}/{} ({} from the nearest path of other players)",
                    info.name(), best[0] / 100, best[1] / 100, (int) fromPaths(map, sp, best));
            zonePoints.put(map, best);
        }
        return best;
    }

    /** The distance from the point to the nearest way portal → spawn on the map. */
    private double fromPaths(int map, int[] sp, int[] p) {
        double min = Double.MAX_VALUE;
        for (orbit.world.maps.MapCatalog.Portal q : ctx.maps().portals(map)) {
            min = Math.min(min, orbit.bot.nav.Navigator.distanceToSegment(p[0], p[1], q.x(), q.y(), sp[0], sp[1]));
        }
        return min;
    }

    /** The distance from the point to the nearest of the enemies. */
    private static double freeness(int[] p, List<WorldSnapshot.Ship> enemies) {
        double min = Double.MAX_VALUE;
        for (WorldSnapshot.Ship e : enemies) {
            min = Math.min(min, Math.hypot(e.x() - p[0], e.y() - p[1]));
        }
        return min;
    }

    /**
     * {@code avoidSpawn} (live 2026-11-13, 3-BL: the way from the portal to the wait point ran past the spawn,
     * where a train stood — killed twice; and the way from the wait point on to the next map's portal — killed again):
     * while waiting and on the way off the map after, a circle of {@code avoidSpawnRadius} round the spawn is flown
     * round; never so big that the place to stand falls in it.
     */
    private void avoidSpawn(JsonNode s, int map, int[] stand) {
        if (!on(s, "avoidSpawn", false)) {
            spawnCircle = null;
            return;
        }
        int[] sp = spawnPoint(map);
        double r = Math.min(number(s, "avoidSpawnRadius", 1_500), Math.hypot(stand[0] - sp[0], stand[1] - sp[1]) - 300);
        spawnCircle = r >= 300 ? new double[] {map, sp[0], sp[1], r} : null;
    }

    /** {@code avoidEnemies}: every enemy in sight is flown round this far, before he shoots. */
    static final double ENEMY_KEEP = 2_000;
    /** {@code avoidEnemies}: an enemy this near keeps the ship at its wait point instead of setting off. */
    static final double ENEMY_NEAR = 5_000;

    @Override
    public List<double[]> avoidCircles() {
        WorldSnapshot w = ctx.world().get();
        WorldSnapshot.Hero h = w.hero();
        List<double[]> out = new java.util.ArrayList<>();
        double[] c = spawnCircle;
        if (c != null && h.mapId() == (int) c[0]) {
            out.add(new double[] {c[1], c[2], c[3]});
        }
        JsonNode s = settings();
        if (toBehemoth || onBehemoth || closing || behemothListed && newStyle(s)) {
            // to the behemoth or fighting it, or the locator has found it: through them, the train mode does not run
            // (live 2026-11-14; straight through once the locator has found the behemoth)
            return List.of();
        }

        if (on(s, "avoidTrainPaths", false) && !onBehemoth && !beaconOn && maps(s).contains(h.mapId())) {
            out.addAll(pathCircles(h.mapId()));
        }
        if (on(s, "avoidEnemies", false) && !onBehemoth && maps(s).contains(h.mapId())) {
            // live 2026-11-13, 2-BL: off to the portal straight at a train coming from it — killed in 2 s,
            // the offenders' circles come only after the first shots
            java.util.Set<Integer> group = PlayerFight.group(w);
            List<String> black = names(s, "blacklist");
            for (WorldSnapshot.Ship e : w.ships().values()) {
                if (PlayerFight.enemy(e, h, group, black)) {
                    out.add(new double[] {e.x(), e.y(), ENEMY_KEEP});
                }
            }
        }
        return out;
    }

    /** {@code avoidTrainPaths}: circles of this radius strung along the ways portal → spawn. */
    static final double PATH_WIDTH = 1_000;
    /** The ways are left open this near a portal (the ship jumps there) and the spawn (the fight is there). */
    static final double PATH_ENDS_OPEN = 1_800;
    private final Map<String, List<double[]>> pathCircles = new HashMap<>();

    /**
     * {@code avoidTrainPaths} (trains fly the shortest way from the portal to the behemoth, so the ship flies another
     * way): the ways portal → spawn the trains fly are kept off, but their ends — the portal to jump through
     * and the spawn.
     */
    private List<double[]> pathCircles(int map) {
        int[] sp = spawnPoint(map);
        String key = map + ":" + sp[0] + ":" + sp[1];
        List<double[]> cached = pathCircles.get(key);
        if (cached != null) {
            return cached;
        }
        List<double[]> out = new java.util.ArrayList<>();
        for (orbit.world.maps.MapCatalog.Portal q : ctx.maps().portals(map)) {
            double len = Math.hypot(sp[0] - q.x(), sp[1] - q.y());
            for (double d = PATH_ENDS_OPEN; d <= len - PATH_ENDS_OPEN; d += PATH_WIDTH) {
                double t = d / len;
                out.add(new double[] {q.x() + t * (sp[0] - q.x()), q.y() + t * (sp[1] - q.y()), PATH_WIDTH});
            }
        }
        pathCircles.put(key, out);
        return out;
    }

    /** An enemy within {@link #ENEMY_NEAR} of the ship ({@code avoidEnemies}). */
    private boolean enemyNear(WorldSnapshot w, WorldSnapshot.Hero h) {
        JsonNode s = settings();
        if (!on(s, "avoidEnemies", false)) {
            return false;
        }
        java.util.Set<Integer> group = PlayerFight.group(w);
        List<String> black = names(s, "blacklist");
        return w.ships().values().stream().anyMatch(e -> PlayerFight.enemy(e, h, group, black)
                && e.distanceTo(h.x(), h.y()) < ENEMY_NEAR);
    }

    /** Where to wait on the map: the config's, else the reference table's; a map not in the table — the spawn seen there. */
    int[] waitPoint(int map) {
        JsonNode p = settings() == null ? null : settings().path("waitPoints").path(String.valueOf(map));
        if (p != null && p.isArray() && p.size() == 2) {
            return new int[] {p.get(0).asInt(), p.get(1).asInt()};
        }
        int[] w = WAIT.get(map);
        if (w != null) {
            return w.clone();
        }
        List<SpawnMemory.Spawn> known = memory.spawns(map);
        if (!known.isEmpty()) {
            return new int[] {known.get(0).x(), known.get(0).y()};
        }
        WorldSnapshot.Hero h = ctx.world().get().hero();
        return new int[] {h.x(), h.y()};
    }

    /** Remembers behemoths appearing and dying in sight. */
    private void watch(WorldSnapshot w) {
        WorldSnapshot.Hero h = w.hero();
        long now = wallMs();
        if (h.mapId() != seenMap) {
            seen.clear();
            seenMap = h.mapId();
            waitMap = 0; // another map: a wait here later starts afresh
            mapEnteredNanos = ctx.now();
            trainSince = 0;
            enemiesSeen.clear();
            exits.clear();
        }
        watchTrain(w, h, now);
        watchTrainLeave(w, h);
        watchBoxes(w, h, now);
        learnHeat(w, h);
        for (WorldSnapshot.Ship s : w.ships().values()) {
            if (s.npc() && isBehemoth(s)) {
                if (!seen.containsKey(s.id())) {
                    memory.seen(h.mapId(), s.x(), s.y(), now);
                    emptyAt.remove(h.mapId());
                }
                seen.put(s.id(), new int[] {s.x(), s.y()});
                behemothSeenAt = now;
                behemothSeenMap = h.mapId();
                behemothSeenAtPos = new int[] {s.x(), s.y()};
            }
        }
        credit(h, now);
        seen.entrySet().removeIf(e -> {
            if (w.ships().containsKey(e.getKey())) {
                return false;
            }
            int[] p = e.getValue();
            // out of sight is no death while the pet's locator still lists it (live 2026-11-14, 2-BL 13:42: gone
            // from view 1 300 away, taken for dead, the ship waited for a box and left — it lived 15 s more under a
            // train; the same on 1-BL and 3-BL): then the list's losing it times the death, the locator's point leads on
            boolean dead = w.destroyed().containsKey(e.getKey())
                    || !listedNow(w, h) && Math.hypot(p[0] - h.x(), p[1] - h.y()) <= SEEN_DYING;
            if (dead) {
                boolean ours = attacker.targetId() == e.getKey() && attacker.shooting();
                log.info("Behemoth at {}/{} destroyed{}", p[0] / 100, p[1] / 100, ours ? "" : " (not by us)");
                if (ours) {
                    ctx.stats().killed(attacker.targetName(), attacker.fightSeconds());
                }
                killedAt = now;
                killCounted = ours;
                attacker.clear();
                memory.killed(h.mapId(), p[0], p[1], now);
                deathsAt.remove(h.mapId());
                deadAt = p;
                deadMap = h.mapId();
                deadAtNanos = ctx.now();
                if (!skipped(h.mapId())) {
                    ctx.nav().stop(); // for its box; a skipped map is being left
                }
            }
            return true;
        });
    }

    /** The pet's locator lists the behemoth on this map now (a list come since the map was entered). */
    private boolean listedNow(WorldSnapshot w, WorldSnapshot.Hero h) {
        WorldSnapshot.Pet pet = w.pet();
        return pet != null && pet.locatorTargetsNanos() > mapEnteredNanos
                && pet.locatorTargets().contains(BEHEMOTH_NPC);
    }

    static boolean isBehemoth(WorldSnapshot.Ship s) {
        return s.name() != null && s.name().toLowerCase(java.util.Locale.ROOT).contains("behemoth");
    }

    /** The nearest live behemoth the list allows (any owner: the damage counts for everyone who hit it). */
    static WorldSnapshot.Ship findBehemoth(BotConfig c, WorldSnapshot w) {
        WorldSnapshot.Hero h = w.hero();
        return w.ships().values().stream()
                .filter(WorldSnapshot.Ship::npc)
                .filter(BehemothModule::isBehemoth)
                .filter(x -> {
                    BotConfig.NpcRule r = Targets.rule(c, x, h.mapId());
                    return r == null || r.kill();
                })
                .min(Comparator.comparingDouble(x -> x.distanceTo(h.x(), h.y())))
                .orElse(null);
    }

    /** The maps to go round ({@code maps}), the BL maps when none are set. */
    static List<Integer> maps(JsonNode s) {
        List<Integer> out = new ArrayList<>();
        if (s != null && s.path("maps").isArray()) {
            for (JsonNode m : s.path("maps")) {
                if (m.asInt() > 0 && !out.contains(m.asInt())) {
                    out.add(m.asInt());
                }
            }
        }
        return out.isEmpty() ? BL_MAPS : out;
    }

    /** A formation by its name as profiles give it («Veteran») or its item id. */
    static String formation(String name) {
        if (name == null || name.isBlank()) {
            return null;
        }
        if (name.startsWith("drone_formation_")) {
            return name;
        }
        for (orbit.config.ItemCatalog.Item i : orbit.config.ItemCatalog.FORMATIONS) {
            if (i.label().toLowerCase(java.util.Locale.ROOT).startsWith(name.strip().toLowerCase(java.util.Locale.ROOT) + " (")) {
                return i.id();
            }
        }
        return null;
    }

    private static String hp(WorldSnapshot.Ship s) {
        double p = s.health().hpPercent();
        return p < 0 ? "?" : Math.round(p * 100) + " %";
    }

    private static String clock(long ms) {
        long sec = Math.max(0, ms / 1_000);
        return sec >= 60 ? sec / 60 + " min " + sec % 60 + " s" : sec + " s";
    }

    private static boolean on(JsonNode s, String key, boolean def) {
        return s == null || !s.has(key) ? def : s.get(key).asBoolean(def);
    }

    private static double number(JsonNode s, String key, double def) {
        return s == null || !s.has(key) ? def : s.get(key).asDouble(def);
    }

    /** A percent setting (35) as a fraction; 0 or less = off (-1). */
    private static double percent(JsonNode s, String key, double def) {
        double v = number(s, key, def);
        return v <= 0 ? -1 : v / 100;
    }

    private static String text(JsonNode s, String key, String def) {
        return s == null || !s.has(key) ? def : s.get(key).asText(def);
    }
}
