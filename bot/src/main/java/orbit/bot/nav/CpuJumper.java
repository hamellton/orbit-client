package orbit.bot.nav;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.function.LongSupplier;
import java.util.function.Supplier;
import orbit.bot.act.Actions;
import orbit.world.WorldSnapshot;
import orbit.world.maps.MapCatalog;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * A jump to another map with the jump CPU, the client's way (recorded 2026-11-11 on ru1): {@code JCPU|GET}
 * for the price table, {@code JCPU|S|<map>} and the server's confirmation, a moment later {@code JCPU|J},
 * then a countdown (10 s) and the ship is on the map. The server pays with a voucher while there are any,
 * with uridium after — uridium only within a daily budget. Anything wrong: the caller flies by portals, and
 * that map is not jumped to for a while.
 */
public final class CpuJumper {

    private static final Logger log = LoggerFactory.getLogger(CpuJumper.class);
    private static final ObjectMapper JSON = new ObjectMapper();

    public enum Result { RUNNING, DONE, FAILED }

    private enum Step { PRICES, SELECT, CONFIRMED, JUMPING, COOLDOWN }

    static final long ANSWER_MS = 6_000;
    /** After the countdown the server moves the ship; this much longer is a jump that did not happen. */
    static final long LANDING_MS = 15_000;
    /** A map whose jump failed is reached by portals for this long. */
    static final long RETRY_MS = 10 * 60_000L;
    /** …and after the server called the countdown off (seen under fire, 2026-11-11): soon again. */
    static final long RETRY_CANCELLED_MS = 2 * 60_000L;
    /**
     * A jump not ticked this long is over: the callers tick only while the ship is not on the map, so a jump that landed
     * is never told so; left as it was, the next jump to that map (after a death, 2026-12-03) found the old
     * countdown long past and flew by portals for ten minutes.
     */
    static final long STALE_MS = 5_000;
    /**
     * How long the jump CPU cools down after a jump, counted from its countdown: a guess from live play (refused 6 min
     * after a jump, went 9.5 min after it); every jump logs how long after the last one it went, to learn the real time.
     */
    static final long COOLDOWN_MS = 10 * 60_000L;
    /** A cooldown ending this soon is waited out where the ship is (at a portal or in a station). */
    static final long COOLDOWN_WAIT_MS = 2 * 60_000L;
    /** After a refusal for the cooldown the jump is tried again this soon, also on the way by portals. */
    static final long RETRY_COOLDOWN_MS = 60_000L;

    private final Supplier<WorldSnapshot> world;
    private final Actions actions;
    private final MapCatalog catalog;
    private final LongSupplier clock;
    private final Random random;
    private final Path ledger;
    private final Map<Integer, Long> failedAt = new HashMap<>();
    private final Map<Integer, Long> retryAfter = new HashMap<>();
    /** Maps whose last jump was refused only for the cooldown: worth trying again on the way by portals. */
    private final java.util.Set<Integer> cooling = new java.util.HashSet<>();
    private int target;
    private Step step;
    private long since;
    private long jumpAt;
    private long waitUntil;
    /** The countdown of the jump before this one (0 = none seen), to log how long after it this one went. */
    private long previousJump;
    private long lastTick;
    private int price;
    private boolean paidWithUridium;
    private String failure;

    /** @param ledger where the uridium spent on jumps today is kept ({@code null}: in memory, tests) */
    public CpuJumper(Supplier<WorldSnapshot> world, Actions actions, MapCatalog catalog, LongSupplier clock, Random random,
                     Path ledger) {
        this.world = world;
        this.actions = actions;
        this.catalog = catalog;
        this.clock = clock;
        this.random = random;
        this.ledger = ledger;
    }

    /** A ship this close to a portal counts as at it, also before the server's next position report. */
    public static final double AT_PORTAL = 300;

    /**
     * Where the jump CPU works: at a portal, or in a station that is not an enemy's (2026-11-11;
     * the recorded jumps were made at portals, the one tried on a Cubikon spawn under fire was called off).
     */
    public static boolean placeForJump(WorldSnapshot w, MapCatalog catalog) {
        WorldSnapshot.Hero h = w.hero();
        if (h.beacon().nearJumpGate() || nearestPortal(w, catalog) != null
                && Math.hypot(nearestPortal(w, catalog).x() - h.x(), nearestPortal(w, catalog).y() - h.y()) <= AT_PORTAL) {
            return true;
        }
        int home = catalog.info(h.mapId()).homeFaction();
        return h.beacon().inStation() && (home == 0 || home == h.factionId());
    }

    /** The nearest portal of the map the ship may use (its faction's or anyone's), or {@code null}. */
    public static MapCatalog.Portal nearestPortal(WorldSnapshot w, MapCatalog catalog) {
        WorldSnapshot.Hero h = w.hero();
        return catalog.portals(h.mapId()).stream()
                .filter(p -> p.faction() == 0 || p.faction() == h.factionId())
                .min(java.util.Comparator.comparingDouble(p -> Math.hypot(p.x() - h.x(), p.y() - h.y()))).orElse(null);
    }

    /** A jump is under way (asked, confirmed or counting down). */
    public boolean running() {
        return step != null;
    }

    /** Why the last jump did not happen (for the log), or {@code null}. */
    public String failure() {
        return failure;
    }

    /** The last jump to this map was refused for the cooldown only: try again at a portal on the way. */
    public boolean coolingRetry(int map) {
        return cooling.contains(map) && worthTrying(map);
    }

    /** False for a while after a jump to this map failed: fly by portals meanwhile. */
    public boolean worthTrying(int map) {
        Long at = failedAt.get(map);
        return at == null || clock.getAsLong() - at > retryAfter.getOrDefault(map, RETRY_MS) * 1_000_000;
    }

    /**
     * One step towards {@code map}; call every tick until DONE or FAILED. The ship should keep still meanwhile.
     *
     * @param uridiumPerDay uridium allowed on jumps today when no voucher is left
     */
    public Result tick(int map, int uridiumPerDay) {
        WorldSnapshot w = world.get();
        WorldSnapshot.Hero h = w.hero();
        WorldSnapshot.JumpCpu cpu = w.jumpCpu();
        long now = clock.getAsLong();
        if (step != null && now - lastTick > STALE_MS * 1_000_000) {
            if (step == Step.JUMPING && paidWithUridium) {
                spend(price); // the ship left by that jump most likely: counted as paid
            }
            reset();
        }
        lastTick = now;
        if (h.mapId() == map) {
            cooling.remove(map);
            if (target == map && paidWithUridium) {
                spend(price);
            }
            reset();
            return Result.DONE;
        }
        if (map != target || step == null) {
            if (!cpu.equipped()) {
                return fail(map, "no jump CPU on the ship");
            }
            if (!h.attackers().isEmpty()) {
                // standing still for a countdown under fire: the server seems to call it off; fly instead
                return fail(map, "ship under fire", 30_000);
            }
            target = map;
            paidWithUridium = false;
            previousJump = cpu.countdownNanos();
            return askPrices(now);
        }
        switch (step) {
            case PRICES -> {
                if (cpu.pricesNanos() <= since) {
                    return now - since > ANSWER_MS * 1_000_000 ? fail(map, "the server gave no jump prices") : Result.RUNNING;
                }
                price = cpu.prices().getOrDefault(map, -1);
                if (price < 0) {
                    return fail(map, "on " + name(map) + " cannot be reached by a jump");
                }
                if (cpu.vouchers() <= 0) {
                    int left = uridiumPerDay - spentToday();
                    if (price > left) {
                        return fail(map, "no vouchers, and uridium left for jumps today is " + Math.max(0, left)
                                + " of " + uridiumPerDay + " (need " + price + ")");
                    }
                    if (h.uridium() < price) {
                        return fail(map, "no coupons, uridium " + (long) h.uridium() + " — need " + price);
                    }
                    paidWithUridium = true;
                }
                actions.jumpCpuSelect(map);
                step = Step.SELECT;
                since = now;
            }
            case SELECT -> {
                if (cpu.confirmedNanos() > since && cpu.confirmedMap() == map) {
                    step = Step.CONFIRMED;
                    jumpAt = now + (1_500 + (long) (random.nextDouble() * 2_000)) * 1_000_000; // the client: 2.6 s
                } else if (now - since > ANSWER_MS * 1_000_000) {
                    return fail(map, "the server did not confirm the jump to " + name(map));
                }
            }
            case CONFIRMED -> {
                if (now >= jumpAt) {
                    log.info("CPU jump to {} — {}", name(map),
                            paidWithUridium ? "within " + price + " uridium" : "for a coupon (left " + cpu.vouchers() + ")");
                    actions.jumpCpuJump();
                    step = Step.JUMPING;
                    since = now;
                }
            }
            case JUMPING -> {
                if (cpu.blockedNanos() > since) {
                    return cooldown(map, h, now);
                }
                boolean counting = cpu.countdownNanos() > since && cpu.countdownMap() == map;
                if (counting && cpu.countdownSeconds() <= 0) {
                    return fail(map, "the server cancelled the countdown (" + cpu.countdownSeconds() + ")", RETRY_CANCELLED_MS);
                }
                long limit = (counting ? cpu.countdownSeconds() * 1_000L : ANSWER_MS) + LANDING_MS;
                if (now - since > limit * 1_000_000) {
                    return fail(map, counting ? "countdown passed but the ship is not on " + name(map) : "the server did not start the jump");
                }
            }
            case COOLDOWN -> {
                if (!h.attackers().isEmpty()) {
                    return fail(map, "under fire while the jump CPU cools down", RETRY_COOLDOWN_MS);
                }
                if (now >= waitUntil) {
                    paidWithUridium = false;
                    return askPrices(now);
                }
            }
        }
        if (step == Step.JUMPING && cpu.countdownNanos() > since && cpu.countdownMap() == map && !started) {
            started = true;
            log.info("CPU jump: countdown started{}", previousJump > 0
                    ? ", " + (cpu.countdownNanos() - previousJump) / 1_000_000_000L + " s after the previous jump" : "");
        }
        return Result.RUNNING;
    }

    private boolean started;

    private Result askPrices(long now) {
        step = Step.PRICES;
        since = now;
        started = false;
        actions.jumpCpuPrices();
        return Result.RUNNING;
    }

    /**
     * The server refused the jump: the CPU still cools down from the last one. A cooldown about to end is waited out
     * where the ship stands; otherwise portals, and the jump again in a minute at a portal on the way.
     */
    private Result cooldown(int map, WorldSnapshot.Hero h, long now) {
        if (paidWithUridium) {
            paidWithUridium = false; // refused: nothing was taken
        }
        long ago = previousJump > 0 ? (now - previousJump) / 1_000_000L : -1;
        long left = ago >= 0 ? COOLDOWN_MS - ago : -1;
        String last = ago >= 0 ? "the last jump " + ago / 1_000 + " s ago" : "the last jump not seen";
        if (left > 0 && left <= COOLDOWN_WAIT_MS && h.attackers().isEmpty()) {
            log.info("CPU jump: the jump CPU is cooling down ({}) — waiting {} s here", last, left / 1_000 + 1);
            step = Step.COOLDOWN;
            waitUntil = now + (left + 1_000) * 1_000_000;
            return Result.RUNNING;
        }
        Result r = fail(map, "the jump CPU is cooling down (" + last + "), trying again in a minute", RETRY_COOLDOWN_MS);
        cooling.add(map);
        return r;
    }

    private Result fail(int map, String why) {
        return fail(map, why, RETRY_MS);
    }

    private Result fail(int map, String why, long retryMs) {
        cooling.remove(map);
        failure = why;
        failedAt.put(map, clock.getAsLong());
        retryAfter.put(map, retryMs);
        log.warn("CPU jump failed: {} — flying through portals", why);
        reset();
        return Result.FAILED;
    }

    private void reset() {
        target = 0;
        step = null;
    }

    private String name(int map) {
        return catalog.info(map).name();
    }

    // ---- uridium spent today, kept across restarts ----

    private int memorySpent;
    private LocalDate memoryDay = LocalDate.now();

    int spentToday() {
        LocalDate today = LocalDate.now();
        if (ledger == null) {
            return today.equals(memoryDay) ? memorySpent : 0;
        }
        try {
            if (!Files.exists(ledger)) {
                return 0;
            }
            JsonNode n = JSON.readTree(ledger.toFile());
            return today.toString().equals(n.path("day").asText()) ? n.path("uridium").asInt(0) : 0;
        } catch (IOException e) {
            log.warn("Cannot read {}: {}", ledger, e.getMessage());
            return 0;
        }
    }

    private void spend(int uridium) {
        int total = spentToday() + uridium;
        if (ledger == null) {
            memoryDay = LocalDate.now();
            memorySpent = total;
            return;
        }
        try {
            Files.createDirectories(ledger.toAbsolutePath().getParent());
            ObjectNode n = JSON.createObjectNode();
            n.put("day", LocalDate.now().toString());
            n.put("uridium", total);
            Files.writeString(ledger, n.toPrettyString());
        } catch (IOException e) {
            log.warn("Cannot write {}: {}", ledger, e.getMessage());
        }
        log.info("Uridium for jumps today: {}", total);
    }
}
