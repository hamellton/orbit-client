package orbit.bot.mod;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import orbit.bot.run.BotContext;
import orbit.config.BotConfig;
import orbit.protocol.gen.PetGearTypeModule;
import orbit.world.WorldSnapshot;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The pet's kamikaze in a gate as the reference bot's the reference plugin does it ({@code KamikazeHandler}, read from its classes on the
 * test machine, 2026-11-15; the user: «камикадзе делаем как у даркбота 1 в 1, и поведение корабля тоже»):
 * <ol>
 *   <li>the NPCs flagged {@code KAMIKAZE} (ABG: Kristallin, Saimon, Sibelonit) that aim at the ship now or did within
 *       1 s, and are near the kamikaze point {@code K} (the map's centre (10 000, 6 000) less (1 500, 1 000): within
 *       3 000) or the wave has just begun (primed); fewer than {@code minNpcs} (5) — nothing, the fight as usual;</li>
 *   <li>gathering: the pet passive, no shooting at them, the ship circling the nearest of them (or {@code K}) at 1 500
 *       — they chase it and bunch up;</li>
 *   <li>the blast: no cooldown, the hull and shield at 95 % or more, every two of them within 300 of each other (and
 *       so for 5 s at a wave's start) — the ship stops, the pet's gear «Kamikaze»;</li>
 *   <li>active: the hull at 60 % or less or the shield at 40 % or less — given up with the cooldown; the pet blown up —
 *       the cooldown (30 / 60 / 120 s by the gear's level) and the fight as usual; no blast in 10 s — gathering again.</li>
 * </ol>
 * The nearest of them is kept locked (selected, not shot at) while gathering and for the blast — the reference plugin locks
 * the closest valid one before it turns the gear on; the pet flies at the locked one (the user, 2026-11-15: «берёт
 * одного в лок и включает камика»).
 * the reference plugin also shoots a rocket at its own pet to bring its HP under 20 % when solo; that is not done here (not
 * known to be allowed by the server): the pet goes in at its HP and is shot down by the bunch, as the reference plugin does.
 */
final class GateKamikaze {

    private static final Logger log = LoggerFactory.getLogger(GateKamikaze.class);

    enum Stage { INACTIVE, PRIMED, GATHERING, ACTIVE }

    /** The kamikaze point off the map's centre (the reference plugin: centre (10 000, 6 000) + (−1 500, −1 000)). */
    static final int K_X = 10_000 - 1_500;
    static final int K_Y = 6_000 - 1_000;
    static final double NEAR_K = 3_000;
    static final double ORBIT = 1_500;
    static final double TIGHT = 300;
    static final long AIMED_MS = 1_000;
    static final long PRIMED_DELAY_MS = 5_000;
    static final long ACTIVE_TIMEOUT_MS = 10_000;
    /** The kamikaze gear's button on the item bar (its timer is the game's cooldown). */
    static final String KAMIKAZE_ITEM = "equipment_petgear_g-kk1";

    private final BotContext ctx;
    private Stage stage = Stage.INACTIVE;
    private final Map<Integer, Long> aimedAt = new HashMap<>();
    private long cooldownUntil;
    private long activeSince;
    private long tightSince;
    private boolean petSeenAlive;
    private double orbitAngle = Double.NaN;
    private int gear = -1;
    private int lockedId;
    private long toldAt = Long.MIN_VALUE / 2;
    /** The wave started with nothing about (between waves): kept till the blast, as the reference plugin's PRIMED. */
    private boolean primed;
    /** the reference plugin's defaults: hpRange 0.10–0.25, shieldRange 0.40–0.95 (start at the max, abort at the min). */
    static final double HP_MIN = 0.25;
    static final double SHIELD_MIN = 0.95;
    static final double HP_ABORT = 0.10;
    static final double SHIELD_ABORT = 0.40;
    /** The pet blows only below this share of its HP (the reference plugin's PET_LOW_HP). */
    static final double PET_LOW = 0.19;
    private long rocketAt = Long.MIN_VALUE / 2;
    private long rocketToldAt = Long.MIN_VALUE / 2;
    private long lockAskedAt = Long.MIN_VALUE / 2;

    GateKamikaze(BotContext ctx) {
        this.ctx = ctx;
    }

    /** The pet's gear the kamikaze wants now ({@code -1} none). */
    int gear() {
        return gear;
    }

    Stage stage() {
        return stage;
    }

    /** Between waves (nothing to fight or pick up): the next wave's start counts as primed (the reference plugin). */
    void waiting() {
        if (stage == Stage.INACTIVE) {
            stage = Stage.PRIMED;
        }
    }

    /**
     * One step; true while the kamikaze steers the ship (gathering or waiting for the blast) — the module does not
     * fight then.
     */
    boolean tick(JsonNode s, BotConfig c, WorldSnapshot w, Attacker attacker) {
        gear = -1;
        JsonNode k = s.path("kamikaze");
        WorldSnapshot.Pet pet = w.pet();
        // the gear: listed among the pet's modes, or its button on the item bar — the game drops the mode from the list
        // while it cools down (live 2026-11-15 on gb2: «нет режима №10» 14 s after a blast)
        boolean hasGear = pet.gears().isEmpty() || pet.gears().contains(PetGearTypeModule.PETGEARTYPE_KAMIKAZE)
                || w.items().containsKey(KAMIKAZE_ITEM);
        if (!k.path("enabled").asBoolean(false) || !c.pet().enabled() || !pet.owned() || !hasGear) {
            stage = Stage.INACTIVE;
            return false;
        }
        long now = ctx.now();
        WorldSnapshot.Hero h = w.hero();
        if (stage == Stage.ACTIVE) {
            return active(k, w, h, pet, now);
        }
        // the reference plugin's KamikazeHandler.tick: the flagged NPCs aiming at the ship (at K or at a primed wave's start) —
        // fewer than minNpcs: the usual fight; a part of a wave is no reason to wait for the rest (the reference bot neither)
        List<WorldSnapshot.Ship> flagged = flagged(c, w, h);
        List<WorldSnapshot.Ship> valid = valid(c, w, h, now);
        int min = Math.max(1, k.path("minNpcs").asInt(5));
        if (valid.size() < min) {
            if (stage == Stage.GATHERING) {
                log.info("Камикадзе: NPC для взрыва меньше {} — обычный бой", min);
            }
            stage = stage == Stage.PRIMED ? Stage.PRIMED : Stage.INACTIVE;
            primed = stage == Stage.PRIMED;
            tightSince = 0;
            return false;
        }
        if (stage != Stage.GATHERING) {
            log.info("Камикадзе: {} NPC для взрыва — собираю их в кучу (питомец пассивный, по ним не стреляю)", valid.size());
            orbitAngle = Double.NaN;
        }
        if (stage == Stage.PRIMED) {
            primed = true; // the reference plugin keeps the wave's start till the blast
        }
        stage = Stage.GATHERING;
        // enterKamikazeState: the kamikaze's ship mode, no shots at the NPCs
        ctx.ship().want(mode(k, c));
        if (attacker.targetId() != 0) {
            attacker.clear();
        }
        if (h.attackTargetId() != 0) {
            ctx.actions().stopAttack();
        }
        WorldSnapshot.Item button = w.items().get(KAMIKAZE_ITEM);
        boolean gameReady = (pet.gears().isEmpty() || pet.gears().contains(PetGearTypeModule.PETGEARTYPE_KAMIKAZE))
                && (button == null || button.remainingMs(now) == 0);
        // the pet out and alive: a dead or docked one «blew up» 0.1 s after the gear (live 2026-11-15 on gb2)
        boolean petOut = pet.alive() && pet.active();
        boolean petLow = petLow(pet);
        boolean petReady = false;
        if (now >= cooldownUntil && gameReady && petOut) {
            // petReadyForKamikaze: the pet blows only below 19 % HP; alone the ship brings it down with rockets
            petReady = petLow || w.group().exists();
            if (!petReady) {
                rocketPet(w, h, pet, now);
            }
        }
        boolean ready = petReady && share(h.health().hpPercent()) >= k.path("hpMin").asDouble(HP_MIN)
                && share(h.health().shieldPercent()) >= k.path("shieldMin").asDouble(SHIELD_MIN);
        boolean tight = spread(valid) <= k.path("tight").asDouble(TIGHT);
        if (tight) {
            if (tightSince == 0) {
                tightSince = now;
            }
        } else {
            tightSince = 0;
        }
        boolean waited = !primed || tightSince != 0 && ms(now - tightSince) >= PRIMED_DELAY_MS;
        WorldSnapshot.Ship near = nearest(valid, h);
        gear = PetGearTypeModule.PETGEARTYPE_PASSIVE;
        if (ready) {
            lock(h, near, now); // tryActivate locks the closest only when all is ready
            if (tight) {
                if (waited) {
                    primed = false;
                    stage = Stage.ACTIVE;
                    activeSince = now;
                    petSeenAlive = pet.alive() && pet.active();
                    log.info("Камикадзе: {} NPC в куче (разброс {}), HP {}% — стою, питомец «Камикадзе»", valid.size(),
                            (int) spread(valid), Math.round(share(h.health().hpPercent()) * 100));
                    ctx.nav().stop();
                    gear = PetGearTypeModule.PETGEARTYPE_KAMIKAZE;
                }
                return true; // tight: no new circling step, as the reference plugin returns before moveAroundPoint
            }
        }
        if (ms(now - toldAt) >= 10_000) {
            // why no blast yet, every 10 s (live 2026-11-15 on gb2: circling Kristallins with nothing said)
            toldAt = now;
            log.info("Камикадзе: жду — с флагом {}, стреляют {}, в счёт {}, разброс {} (нужно ≤ {}), ближний в {}, HP {}%, щит {}%,"
                            + " питомец HP {}% (нужно < {}%), перезарядка {}", flagged.size(), aiming(w, h, now), valid.size(),
                    (int) spread(valid), (int) k.path("tight").asDouble(TIGHT),
                    near == null ? -1 : (int) Math.hypot(near.x() - h.x(), near.y() - h.y()),
                    Math.round(share(h.health().hpPercent()) * 100), Math.round(share(h.health().shieldPercent()) * 100),
                    Math.round(pet.health().hpPercent() * 100), Math.round(PET_LOW * 100),
                    now < cooldownUntil ? "своя" : !gameReady ? "игры" : "нет");
            if (!petOut) {
                log.info("Камикадзе: питомец не выпущен — жду его");
            }
        }
        gather(w, h, k.path("orbit").asDouble(ORBIT));
        return true;
    }

    /** The pet's HP under {@link #PET_LOW} of its maximum (the reference plugin's isPetHpLow; no maximum known: not low). */
    static boolean petLow(WorldSnapshot.Pet pet) {
        double p = pet.health().hpPercent();
        return p >= 0 && p < PET_LOW;
    }

    /** Selects the own pet and fires the selected rocket at it, once a second (the reference plugin's launchRocket). */
    private void rocketPet(WorldSnapshot w, WorldSnapshot.Hero h, WorldSnapshot.Pet pet, long now) {
        WorldSnapshot.Ship own = w.ships().get(pet.id());
        if (own == null) {
            return;
        }
        lock(h, own, now);
        if (h.selectedId() == own.id() && ms(now - rocketAt) >= 1_000) {
            rocketAt = now;
            ctx.actions().attackRocket(own);
            if (ms(now - rocketToldAt) >= 10_000) {
                rocketToldAt = now;
                log.info("Камикадзе: питомец HP {}% — бью его ракетами до < {}% (условие взрыва)",
                        Math.round(pet.health().hpPercent() * 100), Math.round(PET_LOW * 100));
            }
        }
    }

    private boolean active(JsonNode k, WorldSnapshot w, WorldSnapshot.Hero h, WorldSnapshot.Pet pet, long now) {
        double hp = share(h.health().hpPercent());
        double sh = share(h.health().shieldPercent());
        boolean dead = !pet.alive() || petSeenAlive && !pet.active();
        if (pet.alive() && pet.active()) {
            petSeenAlive = true;
        }
        if (dead || hp <= k.path("hpAbort").asDouble(HP_ABORT) || sh <= k.path("shieldAbort").asDouble(SHIELD_ABORT)) {
            long cd = cooldownMs(k);
            cooldownUntil = now + cd * 1_000_000;
            stage = Stage.INACTIVE;
            log.info(dead ? "Камикадзе: питомец взорвался — следующий через {} с, обычный бой"
                    : "Камикадзе: HP/щит упали — бросаю, следующий через {} с", cd / 1000);
            return false;
        }
        if (ms(now - activeSince) > ACTIVE_TIMEOUT_MS) {
            stage = Stage.INACTIVE;
            log.info("Камикадзе: за {} с взрыва нет — снова собираю", ACTIVE_TIMEOUT_MS / 1000);
            return false;
        }
        ctx.nav().stop();
        ctx.ship().want(mode(k, ctx.config().get()));
        gear = PetGearTypeModule.PETGEARTYPE_KAMIKAZE;
        return true;
    }

    /**
     * The ship's mode while gathering and for the blast: the config's run mode (the user, 2026-11-15: «собирать НПС для
     * камикадзе нужно на беговой конфигурации на Ring»), or the fight's with {@code mode: "fight"}.
     */
    static BotConfig.ShipMode mode(JsonNode k, BotConfig c) {
        return "fight".equals(k.path("mode").asText("run")) ? c.general().offensive() : c.general().run();
    }

    /** Selects {@code s} (a click, no shot), once a second at most while another is selected. */
    private void lock(WorldSnapshot.Hero h, WorldSnapshot.Ship s, long now) {
        if (s == null) {
            return;
        }
        lockedId = s.id();
        if (h.selectedId() != s.id() && ms(now - lockAskedAt) >= 1_000) {
            ctx.actions().select(s);
            lockAskedAt = now;
        }
    }

    /** The cooldown by the gear's level (the reference plugin LEVEL_1/2/3 = 120/60/30 s), the setting {@code level}. */
    static long cooldownMs(JsonNode k) {
        return switch (k.path("level").asInt(3)) {
            case 1 -> 120_000;
            case 2 -> 60_000;
            default -> 30_000;
        };
    }

    /** Every flagged NPC on the map. */
    private static List<WorldSnapshot.Ship> flagged(BotConfig c, WorldSnapshot w, WorldSnapshot.Hero h) {
        List<WorldSnapshot.Ship> out = new ArrayList<>();
        for (WorldSnapshot.Ship s : w.ships().values()) {
            BotConfig.NpcRule r = s.npc() ? Targets.rule(c, s, h.mapId()) : null;
            if (r != null && r.has(BotConfig.NpcFlag.KAMIKAZE)) {
                out.add(s);
            }
        }
        return out;
    }

    /** The flagged NPCs aiming at the ship (now or within 1 s), near K or at a primed wave's start. */
    private List<WorldSnapshot.Ship> valid(BotConfig c, WorldSnapshot w, WorldSnapshot.Hero h, long now) {
        List<WorldSnapshot.Ship> out = new ArrayList<>();
        boolean primed = this.primed || stage == Stage.PRIMED;
        for (WorldSnapshot.Ship s : w.ships().values()) {
            if (!s.npc()) {
                continue;
            }
            BotConfig.NpcRule r = Targets.rule(c, s, h.mapId());
            if (r == null || !r.has(BotConfig.NpcFlag.KAMIKAZE)) {
                continue;
            }
            if (aiming(s, h)) {
                aimedAt.put(s.id(), now);
            }
            Long at = aimedAt.get(s.id());
            boolean aims = at != null && ms(now - at) <= AIMED_MS;
            boolean nearK = Math.hypot(s.x() - K_X, s.y() - K_Y) <= NEAR_K;
            if (aims && (primed || nearK)) {
                out.add(s);
            }
        }
        aimedAt.keySet().removeIf(id -> !w.ships().containsKey(id));
        heading.keySet().removeIf(id -> !w.ships().containsKey(id));
        return out;
    }

    /** The way each NPC faces: to its laser's target, else the way it flies; kept while it stands. */
    private final Map<Integer, Double> heading = new HashMap<>();

    /**
     * the reference bot's {@code Ship.isAiming}: the NPC faces the ship within {@link #AIM_ANGLE} — it comes at it or shoots it,
     * not only shoots (the user, 2026-11-15: Sibelonits were fought by lasers, the reference bot gathers them from the start).
     */
    private boolean aiming(WorldSnapshot.Ship s, WorldSnapshot.Hero h) {
        if (s.attackTargetId() == h.id()) {
            heading.put(s.id(), Math.atan2(h.y() - s.y(), h.x() - s.x()));
        } else if (s.moving() && Math.hypot(s.targetX() - s.x(), s.targetY() - s.y()) > 1) {
            heading.put(s.id(), Math.atan2(s.targetY() - s.y(), s.targetX() - s.x()));
        }
        Double a = heading.get(s.id());
        if (a == null) {
            return false;
        }
        double to = Math.atan2(h.y() - s.y(), h.x() - s.x());
        double phi = Math.abs(to - a) % (2 * Math.PI);
        return (phi > Math.PI ? 2 * Math.PI - phi : phi) < AIM_ANGLE;
    }

    /** the reference bot's isAiming: within this of the way to the ship (rad). */
    static final double AIM_ANGLE = 0.2;

    /** How many NPCs aimed at the ship within the last second. */
    private int aiming(WorldSnapshot w, WorldSnapshot.Hero h, long now) {
        return (int) aimedAt.values().stream().filter(at -> ms(now - at) <= AIMED_MS).count();
    }

    /** The largest distance between two of them. */
    static double spread(List<WorldSnapshot.Ship> ships) {
        double max = 0;
        for (int i = 0; i < ships.size(); i++) {
            for (int j = i + 1; j < ships.size(); j++) {
                max = Math.max(max, Math.hypot(ships.get(i).x() - ships.get(j).x(), ships.get(i).y() - ships.get(j).y()));
            }
        }
        return max;
    }

    private static WorldSnapshot.Ship nearest(List<WorldSnapshot.Ship> ships, WorldSnapshot.Hero h) {
        return ships.stream().min(java.util.Comparator.comparingDouble(s -> Math.hypot(s.x() - h.x(), s.y() - h.y())))
                .orElse(null);
    }

    /**
     * Round K at {@link #ORBIT} (the reference plugin's moveAroundPoint(centerX, centerY, 1500)), the reference bot's circling: the distance
     * pulled toward the radius by at most 750 a step, the angle stepped by (0.625·speed + 125) / radius.
     */
    private void gather(WorldSnapshot w, WorldSnapshot.Hero h, double orbitRadius) {
        double cx = K_X;
        double cy = K_Y;
        double d = Math.hypot(h.x() - cx, h.y() - cy);
        double a = Math.atan2(h.y() - cy, h.x() - cx);
        if (Double.isNaN(orbitAngle)) {
            orbitAngle = 1; // one way round, as the reference bot keeps its direction
        }
        double dist = orbitRadius + Math.max(-750, Math.min(750, orbitRadius - d));
        double speed = Math.max(200, h.speed());
        double step = (0.625 * speed + 125) / Math.max(1, dist);
        double na = a + orbitAngle * step;
        orbit.world.maps.MapCatalog.MapInfo m = ctx.maps().info(h.mapId());
        double x = Math.max(300, Math.min(m.width() - 300, cx + Math.cos(na) * dist));
        double y = Math.max(300, Math.min(m.height() - 300, cy + Math.sin(na) * dist));
        ctx.nav().moveTo(x, y, false);
        ctx.nav().tick();
    }

    private static double share(double v) {
        return v < 0 ? 1 : v; // no shield (the ship has none): not the reason to wait
    }

    private static long ms(long nanos) {
        return nanos / 1_000_000;
    }
}
