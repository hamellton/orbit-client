package orbit.bot.run;

import java.util.Comparator;
import java.util.List;
import orbit.config.BotConfig;
import orbit.world.WorldSnapshot;
import orbit.world.maps.MapCatalog;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Keeps the ship alive between deaths (the SAFETY part of a config):
 * <ul>
 *   <li>heals on the go: the repair robot when HP is below {@code heal.hpBelow} and nobody shoots;</li>
 *   <li>below {@code repairHpMin} (attacked or fighting) or {@code repairHpNoNpc} (quiet) leaves the fight in
 *       the repair configuration, flies to the nearest portal and repairs there up to {@code repairHpMax}
 *       (and {@code repairToShield});</li>
 *   <li>at the portal, still shot at and nearly dead: jumps through; the runner brings the ship back
 *       after the repair.</li>
 * </ul>
 */
public final class Safety {

    private static final Logger log = LoggerFactory.getLogger(Safety.class);

    static final String REPAIR_BOT = "equipment_extra_repbot_rep";
    static final double AT_PORTAL = 300;
    /** The robot starts repairing some seconds after the click: no second click before this. */
    static final long REPAIR_BOT_GAP_MS = 20_000;
    /** HP that went up this recently means the robot is at work: leave it alone. */
    static final long REPAIR_RISING_MS = 5_000;

    private final BotContext ctx;
    private boolean repairing;
    private int repairMap;
    private long healedAt = Long.MIN_VALUE / 2;
    private double healHp = -1;
    private long hpRoseAt = Long.MIN_VALUE / 2;
    private long jumpAt;
    private boolean oneWayTold;
    /** The last escape jump: from which map, through which portal (checked {@link #JUMP_CHECK_MS} later). */
    private int jumpedFrom;
    private MapCatalog.Portal jumpedVia;
    private int deathsAtJump;
    static final long JUMP_CHECK_MS = 8_000;
    /**
     * Failed jumps by portal: closed only at the second (live 2026-11-13 on the test machine: revived by the 2-BL portal to
     * 2-8, the first jump right after the revive did not go — 2-8, the way home, was marked closed for the run).
     */
    private final java.util.Map<String, Integer> failedJumps = new java.util.HashMap<>();
    static final int FAILS_TO_CLOSE = 2;
    /** The map the last escape jump left: no escape jump back into it this soon. */
    private int escapedFrom;
    static final long BACK_INTO_NS = 120_000_000_000L;
    /** After a jump from a Blacklight map: back through the portal this soon (the arrival, the jump's cooldown). */
    static final long BL_BACK_NS = 3_000_000_000L;
    /** This close to a portal the jump goes (the game lets one jump within a few hundred units). */
    static final double JUMP_REACH = 250;
    private long jumpedAt = Long.MIN_VALUE / 2;
    private double lastHp = -1;
    private long hurtAt = Long.MIN_VALUE / 2;
    /** Losing HP counts as being attacked this long (damage whose shooter the world does not know: rockets, mines). */
    static final long HURT_MS = 5_000;

    public Safety(BotContext ctx) {
        this.ctx = ctx;
    }

    public boolean repairing() {
        return repairing;
    }

    /**
     * @param fighting the module has a target
     * @return true while safety steers the ship (the module must not act)
     */
    /**
     * Healing on the go only (abilities, repair robot), no trip to repair and no escape jump: for the way out,
     * which must not wait for the hull (live 2026-11-11: stopped right after a revive, the ship repaired first).
     */
    public void healOnly() {
        WorldSnapshot w = ctx.world().get();
        WorldSnapshot.Hero h = w.hero();
        double hp = h.health().hpPercent();
        if (hp < 0) {
            return;
        }
        long now = ctx.now();
        double hull = h.health().hp();
        if (lastHp >= 0 && hull < lastHp - 1) {
            hurtAt = now;
        }
        lastHp = hull;
        repairing = false;
        boolean attacked = !h.attackers().isEmpty() || now - hurtAt < HURT_MS * 1_000_000;
        heal(w, ctx.config().get().safety(), now, hp, attacked);
    }

    private java.util.function.BooleanSupplier gateRepair;
    private java.util.function.DoubleSupplier gateTargetHp;

    /** The gate's target's HP share ({@code -1} no target), for the reference plugin's repair start. */
    public void gateTargetHp(java.util.function.DoubleSupplier hp) {
        this.gateTargetHp = hp;
    }

    private java.util.function.BooleanSupplier earlyRepair = () -> true;

    /** The module's word on leaving early for a fast loss of hull ({@link BotModule#earlyRepair}). */
    public void earlyRepair(java.util.function.BooleanSupplier early) {
        this.earlyRepair = early;
    }

    /** The module's own repair in a galaxy gate ({@link BotModule#repairTick}). */
    public void gateRepair(java.util.function.BooleanSupplier r) {
        this.gateRepair = r;
    }

    public boolean tick(boolean fighting) {
        return tick(fighting, false);
    }

    /**
     * @param almostDead the target is nearly dead: no early leaving for the fast loss, the usual threshold stays (live
     *                   2026-11-13 on 3-BL: Attend IX left at 1 % for an early repair at 53 %)
     */
    public boolean tick(boolean fighting, boolean almostDead) {
        WorldSnapshot w = ctx.world().get();
        WorldSnapshot.Hero h = w.hero();
        BotConfig.Safety s = ctx.config().get().safety();
        long now = ctx.now();
        double hp = h.health().hpPercent();
        if (hp < 0) {
            return false;
        }
        double hull = h.health().hp();
        if (lastHp >= 0 && hull < lastHp - 1) {
            hurtAt = now;
        }
        lastHp = hull;
        boolean attacked = !h.attackers().isEmpty() || now - hurtAt < HURT_MS * 1_000_000;
        checkJump(w, h, now);
        heal(w, s, now, hp, attacked);
        noteHp(hp, now);
        noteTarget(w, h, now);
        if (!repairing) {
            repairBestHp = -1; // each repair counts its own growth
        }
        boolean gate = orbit.config.GateCatalog.instanced(h.mapId());
        if (!repairing && gate) {
            // the reference plugin's needsRepairing: below the range's min, or below «no NPC» with no target or one above 90 %
            double t = gateTargetHp == null ? -1 : gateTargetHp.getAsDouble();
            if (hp >= s.repairHpMin() && (hp >= s.repairHpNoNpc() || t >= 0 && t <= 0.9)) {
                return false;
            }
            if (repaired(h, s, hp)) {
                return false;
            }
            repairing = true;
            oneWayTold = false;
            ctx.stats().repairs.incrementAndGet();
            repairMap = h.mapId();
            log.info("HP {}% — во вратах: чинюсь, кружа вокруг цели на 2000 (как the reference plugin)", pct(hp));
        }
        if (!repairing) {
            double limit = attacked || fighting ? s.repairHpMin() : s.repairHpNoNpc();
            // losing hull fast: leave the more early, so as to reach the portal (live 2026-11-13: 25 % → 5 % on the
            // 7 s way to it, killed)
            // a repair at 0 % is «fight to the end» (the behemoth's train configs): nothing early either (live 2026-11-14
            // on the test machine: alive at the behemoth's death, off to the portal at 26 % — killed, its box left)
            double early = attacked && !almostDead && limit > 0 && earlyRepair.getAsBoolean()
                    ? Math.min(EARLY_MAX, hpLossPerSecond(now) * EARLY_SECONDS) : 0;
            if (early > 0.02 && hp >= limit && hp < limit + early) {
                log.info("Теряю {}% HP в секунду — ухожу на ремонт раньше", pct(hpLossPerSecond(now)));
            }
            limit += early;
            // «repaired» already (a target not above the start, as the palladium profile: below 15 %, up to 0 %):
            // no trip — it would end at once, every tick (live 2026-11-12 on int1: 447 «repairs», the ship
            // stopped each 100 ms)
            if (hp < limit && !repaired(h, s, hp) && finishFirst(w, h, now, hp)) {
                return false;
            }
            if (hp < limit && !repaired(h, s, hp)) {
                repairing = true;
                oneWayTold = false;
                ctx.stats().repairs.incrementAndGet();
                repairMap = h.mapId();
                ctx.nav().stop();
                if (orbit.config.GateCatalog.instanced(h.mapId())) {
                    log.info("HP {}% — во вратах: отхожу от NPC и чинюсь там же (порталы не трогаю)", pct(hp));
                } else {
                    SafePlaces.Place to = SafePlaces.nearest(w, ctx.maps(), ctx.stats().closedPortals, s.oneWayJumps(),
                            repairMap);
                    log.info("HP {}% — ухожу на ремонт{}", pct(hp), to == null ? "" : ": " + to.name());
                }
            } else {
                return false;
            }
        }
        if (repaired(h, s, hp)) {
            repairing = false;
            blOrigin = 0;
            blReturned = false;
            log.info("Отремонтирован: {}", health(h));
            return false;
        }
        if (stalled(h, s, hp, attacked, now)) {
            repairing = false;
            blOrigin = 0;
            blReturned = false;
            log.warn("Ремонт не идёт: {} — {} с не растут, по кораблю не стреляют; цель HP {}%{} — продолжаю без ремонта",
                    health(h), STALL_MS / 1000, pct(s.repairHpMax()),
                    s.repairToShield() > 0 ? ", щит " + pct(s.repairToShield()) + "%" : "");
            return false;
        }
        ctx.ship().want(s.repairMode());
        if (blDance(w, h, now)) {
            return true;
        }
        if (orbit.config.GateCatalog.instanced(h.mapId())) {
            // in a galaxy gate no portal is a shelter: the one learned there leads home, out of the gate, and the NPCs
            // follow to it (live 2026-11-15 on gb2, GG α: off to it at 59 %, shot there by the Protegits, jumped at
            // 21 % and killed) — away from the NPCs inside the gate, the repair there (the reference bot repairs in the gate too)
            if (gateRepair != null && gateRepair.getAsBoolean()) {
                return true; // the reference plugin: round the target at 2 000, the module's
            }
            awayInGate(w, h);
            return true;
        }
        // a base (own or shared) or a portal that lets the ship through (on 5-2: the shared base)
        SafePlaces.Place place = SafePlaces.nearest(w, ctx.maps(), ctx.stats().closedPortals, s.oneWayJumps(), repairMap);
        if (place == null) {
            return true; // nothing known (gate, instance): stay and heal
        }
        if (place.distance(h) > place.reach()) {
            if (ctx.nav().idle() || ctx.nav().destination().x() != place.x() || ctx.nav().destination().y() != place.y()) {
                ctx.nav().moveTo(place.x(), place.y(), true);
            }
            ctx.nav().tick();
            return true;
        }
        MapCatalog.Portal portal = place.portal();
        // on a Blacklight map as the reference bot's SafetyFinder (repair at the portal; shot there — jump through and back):
        // the repair at the portal; shot there — through it and straight back
        // ({@link #blDance}), then the repair at that portal, no more jumps till repaired (live 2026-11-19 on the test machine,
        // dr strange: jumps from BL map to BL map with no cover found for 3 hours, the repair never done)
        boolean bl = orbit.bot.nav.Router.blacklight(h.mapId());
        boolean backInto = portal != null && portal.toId() == escapedFrom && now - jumpedAt < BACK_INTO_NS;
        if (portal != null && attacked && (hp < s.escapeHp() || bl) && !(bl && blReturned) && w.jumpingTo() == 0
                && now - jumpedAt > 10_000_000_000L) {
            if (!place.jumpable() || backInto) {
                // 5-2 → 5-3 has no way back but the whole loop round the pirate maps (live 2026-11-12): stay in the
                // portal's shelter and heal here
                if (!oneWayTold) {
                    log.warn("На портале под огнём, HP {}%, но {} — не прыгаю, лечусь здесь", pct(hp),
                            backInto ? "на " + portal.toName() + " только что убежал от огня"
                                    : oneWay(ctx.maps(), portal, h) ? "с " + portal.toName() + " обратно не вернуться"
                                    : "портал на " + portal.toName() + " не пускает");
                    oneWayTold = true;
                }
            } else if (jumpAt == 0) {
                jumpAt = now + ctx.react(200, 700);
            } else if (now >= jumpAt) {
                log.warn("На портале под огнём, HP {}% — прыгаю на {}{}", pct(hp), portal.toName(),
                        bl ? " и сразу обратно (как the reference bot)" : "");
                ctx.actions().jump();
                jumpedAt = now;
                jumpAt = 0;
                jumpedFrom = h.mapId();
                jumpedVia = portal;
                deathsAtJump = ctx.stats().deaths.get();
                escapedFrom = h.mapId();
                blOrigin = bl ? h.mapId() : 0;
                blReturned = false;
            }
        }
        return true;
    }

    /**
     * A repair whose hull and shield stop growing ends after this long out of fire (live 2026-11-19 on the test machine: daredevil
     * an hour at the 4-2 portal at 59 % of a 60 % target, dr strange 40 min at the 2-BL portal waiting for the shield,
     * killed there five times — both in the repair configuration 2).
     */
    static final long STALL_MS = 60_000;
    private long repairGrewAt;
    private double repairBestHp = -1;
    private double repairBestShield = -1;

    /**
     * True when the repair stands still: not attacked, standing, the hull and the shield not above their best of the
     * repair for {@link #STALL_MS}, and the hull high enough that the repair would not start again at once.
     */
    private boolean stalled(WorldSnapshot.Hero h, BotConfig.Safety s, double hp, boolean attacked, long now) {
        double shield = h.health().shieldPercent();
        if (repairBestHp < 0 || attacked || h.moving() || ctx.stats().deaths.get() != repairDeaths
                || orbit.config.GateCatalog.instanced(h.mapId())) {
            repairGrewAt = now;
            repairBestHp = hp;
            repairBestShield = shield;
            repairDeaths = ctx.stats().deaths.get();
            return false;
        }
        if (hp > repairBestHp + 0.002 || shield > repairBestShield + 0.002) {
            repairGrewAt = now;
            repairBestHp = Math.max(repairBestHp, hp);
            repairBestShield = Math.max(repairBestShield, shield);
            return false;
        }
        return now - repairGrewAt > STALL_MS * 1_000_000 && hp >= Math.max(s.repairHpMin(), s.repairHpNoNpc());
    }

    private int repairDeaths;

    /** HP and shield in per cent and absolute, and the configuration — the numbers to see what a repair waits for. */
    private static String health(WorldSnapshot.Hero h) {
        orbit.world.Health x = h.health();
        StringBuilder b = new StringBuilder("HP ").append(pct(x.hpPercent())).append("% (").append(orbit.world.Num.group(x.hp()))
                .append(" из ").append(orbit.world.Num.group(x.hpMax())).append(")");
        if (x.shieldMax() > 0) {
            b.append(", щит ").append(pct(x.shieldPercent())).append("% (").append(orbit.world.Num.group(x.shield())).append(" из ")
                    .append(orbit.world.Num.group(x.shieldMax())).append(")");
        } else {
            b.append(", щита нет");
        }
        return b.append(", конфигурация ").append(h.config()).toString();
    }

    /** The BL map a repair jump left (the reference bot's prevMap), 0 none; {@link #blReturned} — back on it already. */
    private int blOrigin;
    private boolean blReturned;

    /**
     * the reference bot's JUMPED → RETURNING → RETURNED from a Blacklight map: on the other side straight back through the portal
     * to it (whatever is there), then on it the repair at that portal — {@code true} while this steers the ship. A death
     * ends it (the revive puts the ship elsewhere).
     */
    private boolean blDance(WorldSnapshot w, WorldSnapshot.Hero h, long now) {
        if (blOrigin == 0) {
            return false;
        }
        if (ctx.stats().deaths.get() != deathsAtJump) {
            blOrigin = 0;
            blReturned = false;
            return false;
        }
        if (h.mapId() == blOrigin || w.jumpingTo() != 0) {
            if (h.mapId() == blOrigin && now - jumpedAt > BL_BACK_NS && !blReturned && jumpedFrom != blOrigin) {
                blReturned = true;
            }
            return w.jumpingTo() != 0;
        }
        MapCatalog.Portal back = null;
        for (MapCatalog.Portal p : ctx.maps().portals(h.mapId())) {
            if (p.toId() == blOrigin && (back == null
                    || Math.hypot(p.x() - h.x(), p.y() - h.y()) < Math.hypot(back.x() - h.x(), back.y() - h.y()))) {
                back = p;
            }
        }
        if (back == null) {
            blOrigin = 0; // no way straight back: the usual repair here
            return false;
        }
        if (Math.hypot(back.x() - h.x(), back.y() - h.y()) > JUMP_REACH) {
            if (ctx.nav().idle() || ctx.nav().destination().x() != back.x() || ctx.nav().destination().y() != back.y()) {
                ctx.nav().moveTo(back.x(), back.y(), true);
            }
            ctx.nav().tick();
            return true;
        }
        if (now - jumpedAt > BL_BACK_NS) {
            log.info("Прыгаю обратно на {} — ремонт у портала там (как the reference bot)", back.toName());
            ctx.actions().jump();
            jumpedAt = now;
            jumpedFrom = h.mapId();
            jumpedVia = back;
            escapedFrom = h.mapId();
        }
        return true;
    }

    /** NPCs this close count for the way off them in a gate. */
    static final double GATE_NPC_SIGHT = 2_500;
    /** How far from the NPCs the ship goes in a gate, and how far from the map's edges it keeps. */
    static final double GATE_AWAY = 3_000;
    static final double GATE_EDGE = 800;

    /**
     * In a gate: off the NPCs about — the point {@link #GATE_AWAY} from their middle, on the far side, kept off the
     * map's edges; when that side is an edge, along it (not into a corner).
     */
    private void awayInGate(WorldSnapshot w, WorldSnapshot.Hero h) {
        List<double[]> around = new java.util.ArrayList<>();
        for (WorldSnapshot.Ship sh : w.ships().values()) {
            if (sh.npc() && sh.distanceTo(h.x(), h.y()) <= GATE_NPC_SIGHT) {
                around.add(new double[] {sh.x(), sh.y()});
            }
        }
        if (around.isEmpty()) {
            ctx.nav().stop(); // none about: the repair where the ship is
            return;
        }
        // out through the widest gap between them (live 2026-11-15 on gb2: inside a ring of Kristallins after the
        // kamikaze the «away from their middle» point jumped about and the ship tossed inside the ring)
        double[] to = gapAway(around, h.x(), h.y(), ctx.maps().info(h.mapId()));
        if (gateAwayTo == null || Math.hypot(gateAwayTo[0] - h.x(), gateAwayTo[1] - h.y()) < 300
                || Math.hypot(gateAwayTo[0] - to[0], gateAwayTo[1] - to[1]) > 1_500) {
            gateAwayTo = to; // kept while it holds, so the way does not flip each tick
        }
        if (ctx.nav().idle() || Math.hypot(ctx.nav().destination().x() - gateAwayTo[0],
                ctx.nav().destination().y() - gateAwayTo[1]) > 200) {
            ctx.nav().moveTo(gateAwayTo[0], gateAwayTo[1], false);
        }
        ctx.nav().tick();
    }

    private double[] gateAwayTo;

    /**
     * {@link #GATE_AWAY} from the ship through the middle of the widest angular gap between the NPCs about it (the
     * map's edges count as walls: a direction whose point would fall off the map is not taken).
     */
    static double[] gapAway(List<double[]> npcs, double x, double y, MapCatalog.MapInfo m) {
        List<Double> angles = new java.util.ArrayList<>();
        for (double[] p : npcs) {
            angles.add(Math.atan2(p[1] - y, p[0] - x));
        }
        java.util.Collections.sort(angles);
        double best = -1;
        double dir = 0;
        for (int i = 0; i < angles.size(); i++) {
            double a = angles.get(i);
            double b = i + 1 < angles.size() ? angles.get(i + 1) : angles.get(0) + 2 * Math.PI;
            double gap = b - a;
            double mid = a + gap / 2;
            double tx = x + Math.cos(mid) * GATE_AWAY;
            double ty = y + Math.sin(mid) * GATE_AWAY;
            boolean inside = tx >= GATE_EDGE && tx <= m.width() - GATE_EDGE && ty >= GATE_EDGE && ty <= m.height() - GATE_EDGE;
            double score = gap * (inside ? 1 : 0.3);
            if (score > best) {
                best = score;
                dir = mid;
            }
        }
        return new double[] {clamp(x + Math.cos(dir) * GATE_AWAY, GATE_EDGE, m.width() - GATE_EDGE),
                clamp(y + Math.sin(dir) * GATE_AWAY, GATE_EDGE, m.height() - GATE_EDGE)};
    }

    /** The point off the NPCs' middle ({@code cx}, {@code cy}) through the ship, inside the map. */
    static double[] gateAway(double cx, double cy, double x, double y, MapCatalog.MapInfo m) {
        double dx = x - cx;
        double dy = y - cy;
        double len = Math.hypot(dx, dy);
        if (len < 1) {
            dx = m.width() / 2.0 - x;
            dy = m.height() / 2.0 - y;
            len = Math.max(1, Math.hypot(dx, dy));
        }
        double tx = clamp(x + dx / len * GATE_AWAY, GATE_EDGE, m.width() - GATE_EDGE);
        double ty = clamp(y + dy / len * GATE_AWAY, GATE_EDGE, m.height() - GATE_EDGE);
        if (Math.hypot(tx - x, ty - y) < GATE_AWAY / 3) {
            // pressed to an edge: along it, the way that is farther from the NPCs
            double px = -dy / len;
            double py = dx / len;
            double ax = clamp(x + px * GATE_AWAY, GATE_EDGE, m.width() - GATE_EDGE);
            double ay = clamp(y + py * GATE_AWAY, GATE_EDGE, m.height() - GATE_EDGE);
            double bx = clamp(x - px * GATE_AWAY, GATE_EDGE, m.width() - GATE_EDGE);
            double by = clamp(y - py * GATE_AWAY, GATE_EDGE, m.height() - GATE_EDGE);
            return Math.hypot(ax - cx, ay - cy) >= Math.hypot(bx - cx, by - cy) ? new double[] {ax, ay} : new double[] {bx, by};
        }
        return new double[] {tx, ty};
    }

    private static double clamp(double v, double lo, double hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    /**
     * A jump asked {@link #JUMP_CHECK_MS} ago and the ship still here, not jumping: the portal does not let it
     * through (closed for the company, an event map) — never again this run.
     */
    private void checkJump(WorldSnapshot w, WorldSnapshot.Hero h, long now) {
        if (jumpedVia != null && (w.death() != null || !h.alive() || ctx.stats().deaths.get() != deathsAtJump)) {
            // killed before the jump went: the portal is not to blame (live 2026-11-13: 2-8 marked closed after a
            // death at it, the next repair went to the far 1-BL portal and died there)
            jumpedVia = null;
            return;
        }
        if (jumpedVia == null || now - jumpedAt < JUMP_CHECK_MS * 1_000_000) {
            return;
        }
        if (h.mapId() == jumpedFrom && w.jumpingTo() == 0) {
            String key = SafePlaces.key(jumpedFrom, jumpedVia);
            int n = failedJumps.merge(key, 1, Integer::sum);
            if (n >= FAILS_TO_CLOSE) {
                ctx.stats().closedPortals.add(key);
                log.warn("Портал на {} не пускает ({} раза) — больше туда не прыгаю", jumpedVia.toName(), n);
            } else {
                log.info("Прыжок на {} не вышел — попробую ещё раз", jumpedVia.toName());
            }
        } else if (h.mapId() != jumpedFrom) {
            failedJumps.remove(SafePlaces.key(jumpedFrom, jumpedVia));
        }
        jumpedVia = null;
    }

    /** HP at {@code repairHpMax} and the shield at {@code repairToShield} (or no shield): nothing to repair. */
    private static boolean repaired(WorldSnapshot.Hero h, BotConfig.Safety s, double hp) {
        double shield = h.health().shieldPercent();
        return hp >= s.repairHpMax() && (shield < 0 || shield >= s.repairToShield() || h.health().shieldMax() <= 0);
    }

    /** The map to come back to after a repair elsewhere (0 if not repairing). */
    public int repairMap() {
        return repairing ? repairMap : 0;
    }

    /**
     * Healing abilities of ships, in order of preference (facts from the open-source the reference bot the reference plugin
     * SimpleHealing and the reference bot API ids): HP — Solace Plus, Solace, Aegis/Hammerclaw, Orcus; shield and the
     * repair pod — Aegis/Hammerclaw. They work in combat, unlike the repair robot.
     */
    static final java.util.List<String> HP_ABILITIES = java.util.List.of(
            "ability_solace-plus_nano-cluster-repairer-plus", "ability_solace", "ability_aegis_hp-repair",
            "ability_orcus_assimilate");
    static final java.util.List<String> SHIELD_ABILITIES = java.util.List.of("ability_aegis_shield-repair");
    static final java.util.List<String> POD_ABILITIES = java.util.List.of("ability_aegis_repair-pod");
    static final long ABILITY_GAP_MS = 3_000;

    /** When each ability was last pressed: each has its own pause, so one never blocks the others. */
    private final java.util.Map<String, Long> abilityAt = new java.util.HashMap<>();
    private long anyAbilityAt = Long.MIN_VALUE / 2;

    /** Ship abilities by the config's thresholds ({@code -1} = off), in or out of combat. */
    private void abilities(WorldSnapshot w, BotConfig.Heal heal, long now, double hp) {
        if (now - anyAbilityAt < 400_000_000L) {
            return; // one press at a time, like a player
        }
        double shield = w.hero().health().shieldPercent();
        if (heal.hpBelow() >= 0 && hp < heal.hpBelow() && use(w, HP_ABILITIES, now, "лечение", hp)) {
            return;
        }
        if (heal.shieldBelow() >= 0 && shield >= 0 && shield < heal.shieldBelow()
                && use(w, SHIELD_ABILITIES, now, "щит", shield)) {
            return;
        }
        if (heal.hpPodBelow() >= 0 && hp < heal.hpPodBelow()) {
            use(w, POD_ABILITIES, now, "капсула", hp);
        }
    }

    private boolean use(WorldSnapshot w, java.util.List<String> ids, long now, String what, double level) {
        for (String id : ids) {
            WorldSnapshot.Item a = w.items().get(id);
            long last = abilityAt.getOrDefault(id, Long.MIN_VALUE / 2);
            if (a != null && a.available() && !a.blocked() && a.remainingMs(now) == 0
                    && now - last > ABILITY_GAP_MS * 1_000_000) {
                log.info("Способность: {} ({}, {}%)", id, what, pct(level));
                ctx.actions().useItem(id);
                abilityAt.put(id, now);
                anyAbilityAt = now;
                return true;
            }
        }
        return false;
    }

    private void heal(WorldSnapshot w, BotConfig.Safety s, long now, double hp, boolean attacked) {
        if (hp <= 0 || !w.hero().alive() || w.death() != null) {
            // a live ship at 0 % is one whose hull the game has not told yet (live 2026-11-15 on gb2: right after a revive,
            // the Solace's heal pressed three times «at 0 %»)
            return;
        }
        abilities(w, s.heal(), now, hp);
        double below = repairing ? s.repairHpMax() : s.heal().hpBelow();
        if (healHp >= 0 && hp > healHp + 1e-4) {
            hpRoseAt = now;
        }
        healHp = hp;
        if (below < 0 || hp >= below || attacked || now - healedAt < REPAIR_BOT_GAP_MS * 1_000_000
                || now - hpRoseAt < REPAIR_RISING_MS * 1_000_000) {
            return;
        }
        WorldSnapshot.Item bot = w.items().get(REPAIR_BOT);
        if (bot != null && bot.available() && bot.remainingMs(now) == 0) {
            log.info("Ремонт роботом ({})", health(w.hero()));
            ctx.actions().useItem(REPAIR_BOT);
            healedAt = now;
        }
    }

    /** The target's HP shares of the last seconds: {nanos, id, share}; another target starts it again. */
    private final java.util.ArrayDeque<double[]> targetSeen = new java.util.ArrayDeque<>();
    private int finishTold = -1;
    static final double FINISH_WINDOW_NS = 20e9;
    static final double FINISH_MIN_SECONDS = 5;

    private void noteTarget(WorldSnapshot w, WorldSnapshot.Hero h, long now) {
        double share = targetShare(w, h);
        int id = h.attackTargetId();
        if (share < 0 || !targetSeen.isEmpty() && (int) targetSeen.peekLast()[1] != id) {
            targetSeen.clear();
        }
        if (share < 0) {
            return;
        }
        targetSeen.addLast(new double[] {now, id, share});
        while (now - targetSeen.peekFirst()[0] > FINISH_WINDOW_NS) {
            targetSeen.removeFirst();
        }
    }

    /** The attacked NPC's HP and shield share, {@code -1} with none or unknown. */
    private static double targetShare(WorldSnapshot w, WorldSnapshot.Hero h) {
        WorldSnapshot.Ship t = w.ships().get(h.attackTargetId());
        if (t == null || !t.npc() || !t.health().known()) {
            return -1;
        }
        double max = t.health().hpMax() + Math.max(0, t.health().shieldMax());
        return max <= 0 ? -1 : (t.health().hp() + Math.max(0, t.health().shield())) / max;
    }

    /**
     * {@code modules.finishFirst} (the leveling configs alone, user's choice 2026-11-29): below the repair threshold the
     * target is finished first while, at the pace of the last seconds, it dies {@code margin} times sooner than the hull
     * reaches {@code floorHp}; below {@code floorHp} the repair as always (live 2026-11-29 on ste2: Boss Lordakium left at
     * 6 % for a repair at 29 %, healed back to 92 % by the return).
     */
    private boolean finishFirst(WorldSnapshot w, WorldSnapshot.Hero h, long now, double hp) {
        com.fasterxml.jackson.databind.JsonNode n = ctx.config().get().modules().get("finishFirst");
        if (n == null || !n.isObject() || targetSeen.size() < 2) {
            return false;
        }
        double floor = n.path("floorHp").asDouble(0.15);
        double margin = n.path("margin").asDouble(2);
        if (hp < floor) {
            return false;
        }
        double[] first = targetSeen.peekFirst();
        double[] last = targetSeen.peekLast();
        double secs = (last[0] - first[0]) / 1e9;
        double killRate = secs < FINISH_MIN_SECONDS ? 0 : (first[2] - last[2]) / secs;
        if (killRate <= 0) {
            return false;
        }
        double toKill = last[2] / killRate;
        double loss = hpLossPerSecond(now);
        double toFloor = loss <= 0 ? Double.MAX_VALUE : (hp - floor) / loss;
        if (toKill * margin > toFloor) {
            return false;
        }
        if (finishTold != h.attackTargetId()) {
            finishTold = h.attackTargetId();
            log.info("HP {}% — сначала добиваю цель ({}%, ~{} с), ремонт после; до {}% ещё ~{} с", pct(hp), pct(last[2]),
                    Math.round(toKill), pct(floor), toFloor == Double.MAX_VALUE ? "∞" : String.valueOf(Math.round(toFloor)));
        }
        return true;
    }

    /** The seconds of flight a fast loss of hull is allowed for, and the most the repair moves up for it. */
    static final double EARLY_SECONDS = 6;
    static final double EARLY_MAX = 0.3;
    /** Hull shares of the last seconds: {nanos, share}. */
    private final java.util.ArrayDeque<double[]> hpSeen = new java.util.ArrayDeque<>();

    private void noteHp(double hp, long now) {
        hpSeen.addLast(new double[] {now, hp});
        while (!hpSeen.isEmpty() && now - hpSeen.peekFirst()[0] > 4e9) {
            hpSeen.removeFirst();
        }
    }

    /** The share of hull lost a second over the last 4 seconds (0 when none or rising). */
    private double hpLossPerSecond(long now) {
        if (hpSeen.size() < 2) {
            return 0;
        }
        double[] first = hpSeen.peekFirst();
        double[] last = hpSeen.peekLast();
        double secs = (last[0] - first[0]) / 1e9;
        return secs < 1 ? 0 : Math.max(0, (first[1] - last[1]) / secs);
    }

    /** No portal on the far map leads back here (the pirate maps: 5-2 → 5-3, 5-3 → 4-4). */
    static boolean oneWay(MapCatalog maps, MapCatalog.Portal portal, WorldSnapshot.Hero h) {
        return portal.toId() > 0 && maps.portals(portal.toId()).stream()
                .noneMatch(p -> p.toId() == h.mapId() && (p.faction() == 0 || p.faction() == h.factionId()));
    }

    static int pct(double v) {
        return (int) Math.round(v * 100);
    }
}
