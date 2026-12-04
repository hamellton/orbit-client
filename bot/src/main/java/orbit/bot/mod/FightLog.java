package orbit.bot.mod;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.LinkedHashMap;
import java.util.Map;
import orbit.world.WorldSnapshot;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * A temporary record of each fight to tune the movement by: how long, which way of moving,
 * the target's and the ship's hull at the start and the end, the distance kept, the share of the time in range,
 * who shot the ship and for how long, how often the circle turned. One line in the log and one in
 * {@code local/fight-log.csv} when the fight ends (killed, given up, the ship went to repair, another target).
 */
public final class FightLog {

    private static final Logger log = LoggerFactory.getLogger(FightLog.class);
    /** Off (tests): no lines, no file; the app turns it on. */
    private static volatile boolean enabled;

    public static void enable() {
        enabled = true;
    }
    static final Path FILE = Path.of("local", "fight-log.csv");

    private String target;
    private int map;
    private long start;
    private long lastSample;
    private double heroHp0 = -1;
    private double heroHp1 = -1;
    private double targetHp0 = -1;
    private double targetHp1 = -1;
    private String mode = "";
    private int turns;
    private double distSum;
    private double distMin = Double.MAX_VALUE;
    private int samples;
    private int inRange;
    private final Map<String, Long> hitBy = new LinkedHashMap<>();
    /** The damage counters ({@link WorldSnapshot.Damage}) at the fight's first sample and now: how much damage is dealt
     * and to whom. */
    private int targetId;
    private long dealt0 = -1;
    private long dealt1;
    private long received0;
    private long received1;
    private double targetMax;
    private Map<Integer, Long> taken0 = Map.of();
    private Map<Integer, Long> taken1 = Map.of();
    private final Map<Integer, String> names = new java.util.HashMap<>();

    boolean active() {
        return target != null;
    }

    /** Seconds since this fight's target was picked, {@code -1} when there is none. */
    double seconds(long now) {
        return target == null ? -1 : (now - start) / 1e9;
    }

    void begin(WorldSnapshot.Ship t, WorldSnapshot.Hero h, long now) {
        target = t.name();
        map = h.mapId();
        start = now;
        lastSample = now;
        heroHp0 = h.health().hpPercent();
        heroHp1 = heroHp0;
        targetHp0 = percent(t);
        targetHp1 = targetHp0;
        mode = "";
        turns = 0;
        distSum = 0;
        distMin = Double.MAX_VALUE;
        samples = 0;
        inRange = 0;
        hitBy.clear();
        targetId = t.id();
        dealt0 = -1;
        targetMax = t.health().known() ? t.health().hpMax() + t.health().shieldMax() : 0;
        names.clear();
    }

    private static double percent(WorldSnapshot.Ship t) {
        if (!t.health().known()) {
            return -1;
        }
        double max = t.health().hpMax() + t.health().shieldMax();
        return max <= 0 ? -1 : (t.health().hp() + t.health().shield()) / max;
    }

    void sample(WorldSnapshot w, WorldSnapshot.Ship t, double radius, String how, long now) {
        if (target == null) {
            return;
        }
        WorldSnapshot.Hero h = w.hero();
        long dt = now - lastSample;
        lastSample = now;
        heroHp1 = h.health().hpPercent();
        double tp = percent(t);
        if (tp >= 0) {
            targetHp1 = tp;
            if (targetHp0 < 0) {
                targetHp0 = tp;
            }
        }
        mode = how;
        double d = t.distanceTo(h.x(), h.y());
        distSum += d;
        distMin = Math.min(distMin, d);
        samples++;
        if (d <= radius + 50) {
            inRange++;
        }
        for (int id : h.attackers()) {
            WorldSnapshot.Ship s = w.ships().get(id);
            String who = s == null ? "#" + id : s.id() == t.id() ? "target" : s.name();
            hitBy.merge(who, dt / 1_000_000, Long::sum);
        }
        WorldSnapshot.Damage dmg = w.damage();
        if (dealt0 < 0) {
            dealt0 = dmg.dealtTo(targetId);
            received0 = dmg.receivedBy(targetId);
            taken0 = dmg.taken();
        }
        dealt1 = dmg.dealtTo(targetId);
        received1 = dmg.receivedBy(targetId);
        taken1 = dmg.taken();
        if (targetMax <= 0 && t.health().known()) {
            targetMax = t.health().hpMax() + t.health().shieldMax();
        }
        for (WorldSnapshot.Ship s : w.ships().values()) {
            if (taken1.containsKey(s.id())) {
                names.put(s.id(), s.id() == targetId ? "target" : s.name());
            }
        }
    }

    /** Our damage (its share of the target's HP + shield and of all damage on it) and the damage on us by player. */
    String damageLine() {
        if (dealt0 < 0) {
            return "";
        }
        long ours = dealt1 - dealt0;
        long all = received1 - received0;
        StringBuilder b = new StringBuilder("our damage ").append(String.format(java.util.Locale.ROOT, "%,d", ours).replace(',', ' '));
        java.util.List<String> parts = new java.util.ArrayList<>();
        if (targetMax > 0) {
            parts.add(Math.round(100.0 * ours / targetMax) + "% of the target's HP+shield");
        }
        if (all > ours) {
            parts.add(Math.round(100.0 * ours / all) + "% of all damage to it ("
                    + String.format(java.util.Locale.ROOT, "%,d", all).replace(',', ' ') + ")");
        }
        if (!parts.isEmpty()) {
            b.append(" (").append(String.join(", ", parts)).append(')');
        }
        Map<String, Long> on = new LinkedHashMap<>();
        taken1.forEach((id, v) -> {
            long d = v - taken0.getOrDefault(id, 0L);
            if (d > 0) {
                on.merge(names.getOrDefault(id, "#" + id), d, Long::sum);
            }
        });
        if (!on.isEmpty()) {
            StringBuilder t = new StringBuilder();
            on.entrySet().stream().sorted(Map.Entry.<String, Long>comparingByValue().reversed()).limit(8)
                    .forEach(e -> t.append(t.isEmpty() ? "" : ", ").append(e.getKey()).append(' ')
                            .append(String.format(java.util.Locale.ROOT, "%,d", e.getValue()).replace(',', ' ')));
            b.append("; damage to us: ").append(t);
        }
        return b.toString();
    }

    void turned() {
        turns++;
    }

    void end(String outcome, long now) {
        if (target == null) {
            return;
        }
        String who = target;
        target = null;
        if (!enabled || samples == 0) {
            return;
        }
        double secs = (now - start) / 1e9;
        double lost = heroHp0 - heroHp1;
        StringBuilder hits = new StringBuilder();
        hitBy.forEach((name, ms) -> hits.append(hits.isEmpty() ? "" : ", ").append(name).append(' ')
                .append(Math.round(ms / 1000.0)).append(" s"));
        String damage = damageLine();
        log.info("Fighting {}: {} s, {}, {}; target {}→{}, we {}→{} ({}%/s); avg. distance {} min. {}, within radius {}%;"
                        + " hit us: {}; side changes {}{}",
                who, Math.round(secs), mode, outcome, pct(targetHp0), pct(targetHp1), pct(heroHp0), pct(heroHp1),
                secs > 0 ? String.format("%.1f", 100 * lost / secs) : "0", Math.round(distSum / samples),
                Math.round(distMin), Math.round(100.0 * inRange / samples), hits.isEmpty() ? "nobody" : hits, turns,
                damage.isEmpty() ? "" : "; " + damage);
        try {
            boolean header = !Files.exists(FILE);
            Files.createDirectories(FILE.toAbsolutePath().getParent());
            String line = String.join(";", java.time.LocalDateTime.now().withNano(0).toString(), String.valueOf(map),
                    who, mode, outcome, String.valueOf(Math.round(secs)), pct(heroHp0), pct(heroHp1), pct(targetHp0),
                    pct(targetHp1), String.valueOf(Math.round(distSum / samples)), String.valueOf(Math.round(distMin)),
                    String.valueOf(Math.round(100.0 * inRange / samples)), String.valueOf(turns), hits.toString(),
                    String.valueOf(dealt0 < 0 ? 0 : dealt1 - dealt0), String.valueOf(dealt0 < 0 ? 0 : received1 - received0))
                    + "\n";
            Files.writeString(FILE, (header ? "time;map;npc;mode;outcome;sec;ourHp0;ourHp1;npcHp0;npcHp1;distAvg;distMin;"
                    + "inRangePct;turns;hitBy;dealt;receivedAll\n" : "") + line, StandardCharsets.UTF_8, StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND);
        } catch (IOException e) {
            // a temporary help only
        }
    }

    private static String pct(double v) {
        return v < 0 ? "?" : Math.round(v * 100) + "%";
    }
}
