package orbit.bot.run;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import orbit.config.BotConfig;
import orbit.config.ItemCatalog;
import orbit.world.WorldSnapshot;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Buys what the config's buy list asks for when it runs low — only those items, never below the money
 * to keep, at most the shop's limit per purchase, and one item at a time, not more than once every
 * {@link #RETRY_MS} per item (the counter may take a moment to come back from the game). The website
 * requests run on their own thread, so the fight never waits for the shop.
 */
public final class BuyWatch {

    private static final Logger log = LoggerFactory.getLogger(BuyWatch.class);

    static final long CHECK_MS = 10_000;
    static final long RETRY_MS = 10 * 60_000;

    private final BotContext ctx;
    private volatile ShopAccess shop;
    private final Set<String> told = new HashSet<>();
    private final Map<String, Long> triedAt = new HashMap<>();
    /**
     * Bought, waiting for the game's count to rise: item → {count before, when}. No rise within {@link #EFFECT_MS} —
     * the item is not bought again this run (a reference log: 19 cloak purchases of 21 took the uridium and gave nothing).
     */
    private final Map<String, double[]> bought = new java.util.concurrent.ConcurrentHashMap<>();
    private final Set<String> noEffect = new HashSet<>();
    static final long EFFECT_MS = 120_000;
    /** The module fights or the ship shoots (set by the runner each tick): no one-shot invisibility then. */
    private volatile boolean fighting;
    /** The least time between two purchases of the one-shot invisibility. */
    static final long ONE_SHOT_GAP_MS = 2 * 60_000;
    /** One-shot purchases in a row after which the ship was never seen invisible: then none more this run. */
    static final int ONE_SHOT_MISSES = 3;
    private boolean cloakSeen = true;
    private int oneShotMisses;
    /**
     * Boosters bought this run: code → when (bot clock). One the game then does not list with a time left is not bought
     * again for {@link #BOOSTER_HOLD_MS} (2026-12-01 on int7: DMG-B02 bought every 10 min, 12 times in a day — the game
     * kept not listing it as the player's own timed booster).
     */
    private final Map<String, Long> boosterBought = new java.util.concurrent.ConcurrentHashMap<>();
    /** A shop booster lasts 10 h: after a purchase the game does not show, no new one for as long. */
    static final long BOOSTER_HOLD_MS = 10 * 3_600_000L;
    private final AtomicBoolean busy = new AtomicBoolean();
    private final ExecutorService worker = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "shop");
        t.setDaemon(true);
        return t;
    });
    private long nextCheck;
    /** No purchase before the game has listed the items: right after a login nothing is known yet. */
    static final long SETTLE_MS = 30_000;

    /** The account's log context, carried into the shop thread. */
    private final java.util.Map<String, String> logContext = org.slf4j.MDC.getCopyOfContextMap();

    BuyWatch(BotContext ctx) {
        this.ctx = ctx;
        this.nextCheck = ctx.now() + SETTLE_MS * 1_000_000;
        this.noEffectFile = ctx.dataDir() == null ? null : ctx.dataDir().resolve("buy-no-effect.json");
        loadNoEffect();
    }

    /**
     * «Bought, nothing came» outlives a restart for {@link #NO_EFFECT_KEEP_MS} (live 2026-11-13: the cloak went
     * to the inventory, the restart bought another 15 750 uridium's worth).
     */
    static final long NO_EFFECT_KEEP_MS = 24 * 3_600_000L;
    private final java.nio.file.Path noEffectFile;

    /**
     * The boosters' purchase times outlive a restart: the hold of {@link #BOOSTER_HOLD_MS} after a purchase the game
     * does not show was lost at every restart, and each restart bought the booster again.
     */
    private boolean holdsLoaded;

    private java.nio.file.Path holdsFile() {
        return ctx.dataDir() == null ? null : ctx.dataDir().resolve("buy-boosters.json");
    }

    private void loadBoosterHolds(int heroId, long now) {
        java.nio.file.Path f = holdsFile();
        if (f == null || heroId == 0 || !java.nio.file.Files.exists(f)) {
            return;
        }
        try {
            long wall = System.currentTimeMillis();
            orbit.config.Json.MAPPER.readTree(f.toFile()).properties().forEach(e -> {
                String key = e.getKey();
                long ago = wall - e.getValue().asLong();
                if (key.startsWith(heroId + ":") && ago >= 0 && ago < BOOSTER_HOLD_MS) {
                    boosterBought.put(key.substring(key.indexOf(':') + 1), now - ago * 1_000_000);
                }
            });
        } catch (java.io.IOException | RuntimeException e) {
            log.warn("Did not read {}: {}", f.getFileName(), e.toString());
        }
    }

    private void saveBoosterHold(int heroId, String code) {
        java.nio.file.Path f = holdsFile();
        if (f == null || heroId == 0) {
            return;
        }
        synchronized (BuyWatch.class) { // accounts of one server share the file
            try {
                com.fasterxml.jackson.databind.node.ObjectNode n = java.nio.file.Files.exists(f)
                        ? (com.fasterxml.jackson.databind.node.ObjectNode) orbit.config.Json.MAPPER.readTree(f.toFile())
                        : orbit.config.Json.MAPPER.createObjectNode();
                long wall = System.currentTimeMillis();
                n.properties().removeIf(e -> wall - e.getValue().asLong() >= BOOSTER_HOLD_MS);
                n.put(heroId + ":" + code, wall);
                java.nio.file.Path tmp = f.resolveSibling(f.getFileName() + ".new");
                orbit.config.Json.MAPPER.writeValue(tmp.toFile(), n);
                java.nio.file.Files.move(tmp, f, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            } catch (java.io.IOException | RuntimeException e) {
                log.warn("Did not write {}: {}", f.getFileName(), e.toString());
            }
        }
    }

    private void loadNoEffect() {
        if (noEffectFile == null || !java.nio.file.Files.exists(noEffectFile)) {
            return;
        }
        try {
            com.fasterxml.jackson.databind.JsonNode n = orbit.config.Json.MAPPER.readTree(noEffectFile.toFile());
            long wall = System.currentTimeMillis();
            n.properties().forEach(e -> {
                if (wall - e.getValue().asLong() < NO_EFFECT_KEEP_MS && !fired(e.getKey()) && !oneShot(e.getKey())) {
                    noEffect.add(e.getKey());
                    log.info("{}: bought before but did not appear in the game — not buying until {}", ItemCatalog.label(e.getKey()),
                            java.time.Instant.ofEpochMilli(e.getValue().asLong() + NO_EFFECT_KEEP_MS)
                                    .atZone(java.time.ZoneId.systemDefault()).toLocalDateTime().withNano(0));
                }
            });
        } catch (java.io.IOException | RuntimeException e) {
            log.warn("Did not read {}: {}", noEffectFile.getFileName(), e.toString());
        }
    }

    private void saveNoEffect(String id) {
        if (noEffectFile == null) {
            return;
        }
        try {
            com.fasterxml.jackson.databind.node.ObjectNode n = java.nio.file.Files.exists(noEffectFile)
                    ? (com.fasterxml.jackson.databind.node.ObjectNode) orbit.config.Json.MAPPER.readTree(noEffectFile.toFile())
                    : orbit.config.Json.MAPPER.createObjectNode();
            n.put(id, System.currentTimeMillis());
            java.nio.file.Path tmp = noEffectFile.resolveSibling(noEffectFile.getFileName() + ".new");
            orbit.config.Json.MAPPER.writeValue(tmp.toFile(), n);
            java.nio.file.Files.move(tmp, noEffectFile, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        } catch (java.io.IOException | RuntimeException e) {
            log.warn("Did not write {}: {}", noEffectFile.getFileName(), e.toString());
        }
    }

    /**
     * Rockets (laser rockets, launcher rockets) are fired as soon as they come: the count may never rise between two looks,
     * so a purchase of them is never taken for «nothing came» (live 2026-11-26 on int1: 100 ECO-10 bought, the launcher fired
     * them 4 s later, the count stayed 0 and ECO-10 was not bought for a day by any account of the server; PLT-2026 the
     * same on int7).
     */
    static boolean fired(String item) {
        // the cannon's slugs too: bought while firing, the count only fell (live 2026-11-28 23:43) and the slugs were banned
        // for a day — bought in a fight as well (the chosen setting), held back by modules.buyLimit instead
        return item.startsWith("ammunition_rocket_") || item.startsWith("ammunition_rocketlauncher_")
                || item.startsWith("ammunition_slug_");
    }

    /**
     * Laser ammunition bought in an amount the lasers can shoot within {@link #EFFECT_MS} (a salvo a second, one round a
     * laser): the count may fall all the while, so it is never taken for «nothing came» (live 2026-11-27 on int7: 22 LCB-10
     * bought with the last 220 credits during a fight, the count never rose, and LCB-10 was not bought for a day by any of
     * the server's five accounts — their lasers stood silent). Lasers unknown: judged as before.
     */
    static boolean firedWithin(String item, long amount, int lasers) {
        return item.startsWith("ammunition_laser_") && lasers > 0 && amount <= lasers * (EFFECT_MS / 1000);
    }

    /** The wall time of the last purchase of each item (for {@code modules.buyLimit}'s pause). */
    private final Map<String, Long> boughtAt = new java.util.concurrent.ConcurrentHashMap<>();

    /**
     * {@code modules.buyLimit} (the leveling configs, the chosen setting): {item: {keepCredits, everyMin}} — the item
     * is bought only while the credits are at least {@code keepCredits} and not again within {@code everyMin} minutes (100
     * ECO-10 cost 150 000 credits: on 2026-11-26 an account bought them 5 times in 50 minutes). {@code null}: may be bought.
     */
    private String limited(WorldSnapshot w, String item) {
        com.fasterxml.jackson.databind.JsonNode n = ctx.config().get().modules().get("buyLimit");
        if (n == null || !n.path(item).isObject()) {
            return null;
        }
        com.fasterxml.jackson.databind.JsonNode l = n.path(item);
        long keep = l.path("keepCredits").asLong(0);
        double credits = credits(w);
        if (keep > 0 && credits < 0) {
            return "credit balance unknown";
        }
        if (keep > 0 && credits < keep) {
            return "credits " + orbit.world.Num.group(credits) + " — buying when there are at least " + orbit.world.Num.group(keep);
        }
        long every = l.path("everyMin").asLong(0) * 60_000L;
        Long last = boughtAt.get(item);
        if (every > 0 && last != null && System.currentTimeMillis() - last < every) {
            return "bought " + (System.currentTimeMillis() - last) / 60_000 + " min ago — no more than once per "
                    + every / 60_000 + " min";
        }
        return null;
    }

    void setShop(ShopAccess s) {
        shop = s;
    }

    /** The config's purchases as last seen: a change of them is acted on at once. */
    private BotConfig.Buy lastBuy;

    /**
     * {@code modules.buyScale} (the leveling configs, the chosen setting): {item: {below, amount}} per laser on the
     * ship — the laser ammunition bought by the ship's growth (3 000 at a time ran out within minutes with 15 lasers); the
     * config's own numbers while the lasers are not known.
     */
    /**
     * {@code modules.buyNeeds} (the leveling configs, the chosen setting): {item: CPU item} — the item is bought only
     * while that CPU is in the game and switched on (the launcher's ECO-10 only with the launcher CPU RLLB-X on); or
     * {@code cannon:<name>} — only while that particle cannon is fitted ({@code Stats.cannon}).
     */
    /** {@code buyNeeds} value {@code cannon:<name>}: the item only with that particle cannon fitted (Nidhogg's COS-D01). */
    static final String CANNON_NEED = "cannon:";

    private boolean neededOn(WorldSnapshot w, String item) {
        com.fasterxml.jackson.databind.JsonNode n = ctx.config().get().modules().get("buyNeeds");
        if (n == null || !n.path(item).isTextual()) {
            return true;
        }
        String need = n.path(item).asText();
        if (need.startsWith(CANNON_NEED)) {
            // a particle cannon's slugs only while that cannon is fitted (docs/CANNONS.md; told by the leveling watch)
            String fitted = ctx.stats() == null ? null : ctx.stats().cannon;
            return fitted != null && fitted.contains(need.substring(CANNON_NEED.length()));
        }
        WorldSnapshot.Item cpu = w.items().get(need);
        return cpu != null && cpu.selected();
    }

    private BotConfig.BuyRule scaled(BotConfig.BuyRule r) {
        com.fasterxml.jackson.databind.JsonNode s = ctx.config().get().modules().get("buyScale");
        int lasers = ctx.stats().lasers;
        if (s == null || lasers <= 0 || !s.path(r.item()).isObject()) {
            return r;
        }
        com.fasterxml.jackson.databind.JsonNode k = s.path(r.item());
        return new BotConfig.BuyRule(r.item(), k.path("below").asInt(0) * lasers, k.path("amount").asInt(0) * lasers);
    }

    void fighting(boolean fighting) {
        this.fighting = fighting;
    }

    /**
     * The shop's CL04K-XS is one invisibility that starts at the purchase: nothing goes to the hangar or the item bar, so
     * a purchase the shop accepted is done (the item bar's count never rises for it). Bought only while the ship is
     * visible and out of combat, at most once in {@link #ONE_SHOT_GAP_MS}.
     */
    static boolean oneShot(String item) {
        return CloakSettings.SHOP_CLOAK.equals(item);
    }

    void tick() {
        long now = ctx.now();
        BotConfig.Buy seen = ctx.config().get().buy();
        if (lastBuy != null && !seen.equals(lastBuy)) {
            // the purchases were changed (2026-11-19: the uridium reserve lowered on int7, the boosters
            // still waited 10 min for their next try): the waits are over, checked now
            log.info("Purchases in the config changed — checking now");
            triedAt.clear();
            couponsNext = now;
            nextCheck = Math.min(nextCheck, now);
        }
        lastBuy = seen;
        if (now < nextCheck) {
            return;
        }
        nextCheck = now + CHECK_MS * 1_000_000;
        BotConfig.Buy b = seen;
        // the invisibility's own purchase (CloakSettings): a CL04K-XS when the charges are spent, also with the
        // purchases off — the reserve of uridium still kept
        boolean cloakBuy = CloakSettings.buys(ctx.config().get());
        int coupons = couponsADay(ctx.config().get());
        if (!b.enabled() && !cloakBuy && coupons == 0) {
            return;
        }
        java.util.List<BotConfig.BuyRule> rules = new java.util.ArrayList<>(b.enabled() ? b.items() : java.util.List.of());
        if (cloakBuy && rules.stream().noneMatch(r -> ItemCatalog.CLOAKS.contains(r.item()))) {
            rules.add(new BotConfig.BuyRule(CloakSettings.SHOP_CLOAK, 1, 1));
        }
        WorldSnapshot w = ctx.world().get();
        if (w.hero().id() == 0 || w.items().isEmpty()) {
            return; // not in game or the item bar not received yet
        }
        bought.forEach((id, p) -> {
            WorldSnapshot.Item now2 = w.items().get(ItemCatalog.barItem(id));
            if (now2 != null && now2.counter() > p[0]) {
                bought.remove(id);
            } else if (now - (long) p[1] > EFFECT_MS * 1_000_000 && firedWithin(id, (long) p[2], ctx.stats().lasers)) {
                bought.remove(id); // shot away while waiting: no sign either way
            } else if (now - (long) p[1] > EFFECT_MS * 1_000_000) {
                bought.remove(id);
                noEffect.add(id);
                saveNoEffect(id);
                log.warn("{}: bought but nothing added in the game — not buying again this run (check the hangar)",
                        ItemCatalog.label(id));
            }
        });
        for (BotConfig.BuyRule raw : rules) {
            BotConfig.BuyRule r = scaled(raw);
            boolean oneShot = oneShot(r.item());
            if (oneShot) {
                if (w.hero().cloaked()) {
                    cloakSeen = true;
                    oneShotMisses = 0;
                }
                if (w.hero().cloaked() || fighting || oneShotMisses >= ONE_SHOT_MISSES) {
                    continue;
                }
            }
            if (!oneShot && noEffect.contains(r.item())) {
                continue;
            }
            if (!neededOn(w, r.item())) {
                continue;
            }
            String limit = limited(w, r.item());
            if (limit != null) {
                if (told.add("l:" + r.item())) {
                    log.info("{}: {}", ItemCatalog.label(r.item()), limit); // once till it may be bought again
                }
                continue;
            }
            told.remove("l:" + r.item());
            WorldSnapshot.Item item = w.items().get(ItemCatalog.barItem(r.item()));
            boolean noCloak = item == null && ItemCatalog.CLOAKS.contains(r.item()) && !w.items().isEmpty();
            if (noCloak) {
                // a pilot with no cloaking CPU may get no slot for it at all: the item bar is there, the CPU is not — none
                // (bought once: no slot after it either and noEffect stops the buying)
                item = new WorldSnapshot.Item(r.item(), "cpus", 0, 0, false, false, false, false, false, false, 0, 0, 0, 0, 0);
            }
            if (item == null) {
                // unknown is not zero: never buy what the game has not counted
                if (told.add("?" + r.item())) {
                    log.warn("{}: the game sent no amount — not buying", ItemCatalog.label(r.item()));
                }
                continue;
            }
            double left = item.counter();
            if (left >= r.below()) {
                told.remove(r.item());
                continue;
            }
            if (shop == null) {
                if (told.add(r.item())) {
                    log.warn("Time to restock {}: left {}, by config buy {} (shop unavailable)",
                            ItemCatalog.label(r.item()), (long) left, r.amount());
                }
                continue;
            }
            Long last = triedAt.get(r.item());
            if (last != null && now - last < (oneShot ? ONE_SHOT_GAP_MS : RETRY_MS) * 1_000_000) {
                continue;
            }
            if (oneShot && last != null && !cloakSeen && ++oneShotMisses >= ONE_SHOT_MISSES) {
                // the purchases go through but the ship is never seen invisible: no uridium burnt on them all run
                log.warn("{}: {} purchases in a row and the ship never turned invisible — not buying again this run",
                        ItemCatalog.label(r.item()), ONE_SHOT_MISSES);
                continue;
            }
            if (busy.compareAndSet(false, true)) {
                if (oneShot) {
                    cloakSeen = false;
                }
                triedAt.put(r.item(), now);
                double credits = credits(w);
                double uridium = uridium(w);
                ShopAccess s = shop;
                worker.execute(() -> {
                    if (logContext != null) {
                        org.slf4j.MDC.setContextMap(logContext);
                    }
                    try {
                        buy(s, r, (long) left, credits, uridium, b);
                    } finally {
                        busy.set(false);
                    }
                });
            }
            return; // one purchase at a time
        }
        if (b.enabled() || cloakBuy) {
            boosters(b, w, now);
        }
        if (coupons > 0) {
            coupons(coupons, b, w, now);
        }
    }

    // ---- Fiesta's Galaxy Coupons (docs/FIESTA.md §7) ----

    /** The entry price of the Fiesta gate, sold on the shop's «Specials» tab for uridium, a few a day. */
    public static final String GALAXY_COUPON = "resource_collectable_galaxy-coupon";
    /** Nothing more to buy today: the shop is looked at again after this long (or just after the server's midnight). */
    static final long COUPONS_DONE_MS = 2 * 3_600_000L;
    /** The event was seen this session (its portal, window or points): the coupons open nothing else. */
    private boolean fiestaSeen;
    private volatile long couponsNext = Long.MIN_VALUE / 2;
    /** The setting as last seen: a change of it is acted on at once. */
    private int couponsWanted;
    /** The coupon's last known price: while the uridium does not pay one, the shop's page is not read. */
    private volatile double couponPrice = -1;
    /** Bought by this run on {@link #couponDay}: counted too, should the shop's own count not move. */
    private volatile int couponsToday;
    private volatile java.time.LocalDate couponDay;

    /** {@code modules.gate.fiestaBuy} of a gate config with Fiesta on its list: the coupons to buy a day, {@code 0} none. */
    static int couponsADay(BotConfig c) {
        com.fasterxml.jackson.databind.JsonNode s = c.module() == BotConfig.Module.GALAXY_GATE
                ? c.modules().get(BotConfig.Module.GALAXY_GATE.key()) : null;
        int n = s == null ? 0 : s.path("fiestaBuy").asInt(0);
        if (n <= 0) {
            return 0;
        }
        for (com.fasterxml.jackson.databind.JsonNode e : s.path("gates")) {
            if (orbit.config.GateCatalog.FIESTA.equals(e.isTextual() ? e.asText() : e.path("gate").asText(""))
                    && (e.isTextual() || e.path("on").asBoolean(true))) {
                return n;
            }
        }
        return 0;
    }

    /**
     * How many to buy now: {@code aDay} less those bought today (the shop's count, or this run's if higher), within what
     * the shop still sells today and per purchase.
     */
    static int couponsDue(int aDay, ShopAccess.Daily d, int boughtByUs) {
        int used = Math.max(d.dailyMax() - d.dailyLeft(), boughtByUs);
        int due = Math.min(Math.min(aDay, d.dailyMax()) - used, d.dailyLeft());
        return Math.max(0, d.offer().maxAmount() > 0 ? Math.min(due, d.offer().maxAmount()) : due);
    }

    private void coupons(int aDay, BotConfig.Buy b, WorldSnapshot w, long now) {
        if (aDay != couponsWanted) {
            couponsWanted = aDay;
            couponsNext = now;
        }
        WorldSnapshot.Fiesta f = w.gates().fiesta();
        fiestaSeen |= f.nanos() != 0 || f.pointsNanos() != 0
                || orbit.config.GateCatalog.FIESTA.equals(gateOf(w.hero().mapId()))
                || w.portals().values().stream().anyMatch(p -> p.designId() == orbit.config.GateCatalog.FIESTA_PORTAL);
        if (!fiestaSeen || shop == null || now < couponsNext) {
            return;
        }
        double uridium = uridium(w);
        if (uridium < 0 || couponPrice > 0 && uridium - couponPrice < b.keepUridium()) {
            return;
        }
        if (busy.compareAndSet(false, true)) {
            couponsNext = now + RETRY_MS * 1_000_000;
            ShopAccess s = shop;
            worker.execute(() -> {
                if (logContext != null) {
                    org.slf4j.MDC.setContextMap(logContext);
                }
                try {
                    if (buyCoupons(s, aDay, uridium, b)) {
                        long wait = Math.min(COUPONS_DONE_MS,
                                orbit.bot.mod.GateModule.msToServerMidnight(System.currentTimeMillis()) + 60_000);
                        couponsNext = now + wait * 1_000_000;
                    }
                } finally {
                    busy.set(false);
                }
            });
        }
    }

    private static String gateOf(int mapId) {
        orbit.config.GateCatalog.Gate g = orbit.config.GateCatalog.byMap(mapId);
        return g == null ? null : g.key();
    }

    /** Reads the offer and buys what is due; {@code true} when nothing more is to be bought for a while. */
    private boolean buyCoupons(ShopAccess s, int aDay, double uridium, BotConfig.Buy b) {
        try {
            java.time.LocalDate day = java.time.LocalDate.now(java.time.ZoneId.of("Europe/Berlin"));
            if (!day.equals(couponDay)) {
                couponDay = day;
                couponsToday = 0;
            }
            ShopAccess.Daily d = s.galaxyCoupon();
            if (d == null || d.offer().price() <= 0 || !d.offer().uridium() || d.dailyMax() <= 0) {
                // no daily limit named: nothing would tell after a restart how many were bought today
                log.warn("Galaxy Coupons: the shop does not sell them for uridium with a daily limit — not buying");
                return true;
            }
            double price = d.offer().price();
            couponPrice = price;
            int due = couponsDue(aDay, d, couponsToday);
            if (due == 0) {
                log.info("Galaxy Coupons: enough bought today (the shop has {} of {} left)", d.dailyLeft(), d.dailyMax());
                return true;
            }
            int amount = (int) Math.min(due, Math.floor((uridium - b.keepUridium()) / price));
            if (amount <= 0) {
                log.warn("Galaxy Coupons: not enough uridium (have {}, stock {}, price {})", orbit.world.Num.group(uridium),
                        orbit.world.Num.group(b.keepUridium()), orbit.world.Num.group(price));
                return false;
            }
            log.info("Buying Galaxy Coupons ×{} for {} uridium (today left in the shop {} of {})", amount,
                    orbit.world.Num.group(price * amount), d.dailyLeft(), d.dailyMax());
            String answer = decoded(s.buy(d.offer().item(), amount));
            if (refused(answer)) {
                java.util.regex.Matcher m = MESSAGE.matcher(answer);
                log.warn("Galaxy Coupons: the shop refused ({}) — not bought, will try later",
                        m.find() ? unescape(m.group(1)) : answer);
                return false;
            }
            couponsToday += amount;
            ctx.stats().couponsBought += amount;
            told(answer, -1, uridium);
            return amount == due;
        } catch (java.io.IOException | RuntimeException e) {
            log.warn("Galaxy Coupons: purchase failed — {}", e.getMessage());
            return false;
        }
    }

    /**
     * The config's boosters: one whose time left is under {@code boosterMinutes} (or that has run out) is
     * bought again, for uridium, never below the uridium to keep. Nothing before the game has listed the
     * boosters: unknown is not "none left".
     */
    private void boosters(BotConfig.Buy b, WorldSnapshot w, long now) {
        if (b.boosters().isEmpty()) {
            return;
        }
        if (!w.boosters().known()) {
            if (told.add("?boosters")) {
                log.info("Boosters: the game has not sent which are active yet — waiting");
            }
            return;
        }
        if (!holdsLoaded) {
            holdsLoaded = true;
            loadBoosterHolds(w.hero().id(), now);
        }
        for (String code : b.boosters()) {
            WorldSnapshot.Booster have = w.boosters().active().get(ItemCatalog.boosterLootId(code));
            // a booster the game lists without a time (a shared one: DMG-B02 is sold as «Shared Damage Booster»)
            // is on while it is listed — bought again only once the game drops it (live: one such booster bought
            // at every restart piled up some 90 hours)
            if (have != null && have.secondsLeft() < 0 && have.amount() > 0) {
                if (told.add("on:" + code)) {
                    log.info("Booster {} is on as «{}» (the game shows no time) — not buying while it is listed", code,
                            have.kind());
                }
                continue;
            }
            told.remove("on:" + code);
            long left = have == null ? 0 : Math.max(0, have.secondsLeftAt(now));
            if (left > 0) {
                boosterBought.remove(code);
            }
            if (left > 0 && left >= b.boosterMinutes() * 60L) {
                told.remove("b:" + code);
                continue;
            }
            Long boughtAt = boosterBought.get(code);
            if (left == 0 && boughtAt != null) {
                long since = (now - boughtAt) / 1_000_000;
                if (since < EFFECT_MS) {
                    continue; // the game's update after the purchase may still come
                }
                if (since < BOOSTER_HOLD_MS) {
                    if (told.add("held:" + code)) {
                        log.warn("Booster {} bought, but the game still doesn't show it as ours ({}) — not buying a new one {} h",
                                code, have == null ? "not in the booster list" : "present as «" + have.kind() + "», "
                                        + (have.secondsLeft() < 0 ? "no time" : "left " + have.secondsLeft() + " s")
                                        + ", amount " + have.amount(), BOOSTER_HOLD_MS / 3_600_000);
                    }
                    continue;
                }
                boosterBought.remove(code);
                told.remove("held:" + code);
            }
            if (shop == null) {
                if (told.add("b:" + code)) {
                    log.warn("Time to buy booster {} (shop unavailable)", code);
                }
                continue;
            }
            Long last = triedAt.get("b:" + code);
            if (last != null && now - last < RETRY_MS * 1_000_000) {
                continue;
            }
            if (busy.compareAndSet(false, true)) {
                triedAt.put("b:" + code, now);
                double uridium = uridium(w);
                ShopAccess s = shop;
                int heroId = w.hero().id();
                worker.execute(() -> {
                    if (logContext != null) {
                        org.slf4j.MDC.setContextMap(logContext);
                    }
                    try {
                        buyBooster(s, code, left, uridium, b, heroId);
                    } finally {
                        busy.set(false);
                    }
                });
            }
            return; // one purchase at a time
        }
    }

    private void buyBooster(ShopAccess s, String code, long left, double uridium, BotConfig.Buy b, int heroId) {
        try {
            ShopAccess.Offer o = s.boosterOffers().get(code);
            if (o == null || o.price() <= 0) {
                log.warn("Booster {}: the shop has no such item — not buying", code);
                return;
            }
            if (!o.uridium()) {
                log.warn("Booster {}: not sold for uridium — not buying", code);
                return;
            }
            if (uridium < 0) {
                log.warn("Booster {}: uridium balance unknown — not buying", code);
                return;
            }
            if (uridium - o.price() < b.keepUridium()) {
                log.warn("Booster {}: not enough uridium (have {}, stock {}, price {})", code, orbit.world.Num.group(uridium),
                        orbit.world.Num.group(b.keepUridium()), orbit.world.Num.group(o.price()));
                return;
            }
            log.info("Buying booster {} for {} uridium (booster had {}, uridium {})", code, orbit.world.Num.group(o.price()),
                    clock(left), orbit.world.Num.group(uridium));
            String answer = s.buy(o.item(), 1);
            boosterBought.put(code, ctx.now());
            saveBoosterHold(heroId, code);
            told(answer, -1, uridium);
        } catch (java.io.IOException | RuntimeException e) {
            log.warn("Booster {}: purchase failed — {}", code, e.getMessage());
        }
    }

    /*
     * The balance the shop reported after the last purchase. The game does not always send the new balance
     * for a website purchase, so until its own figure changes the shop's counts.
     */
    private volatile double shopCredits = -1;
    private volatile double shopUridium = -1;
    private volatile double gameCreditsThen = -1;
    private volatile double gameUridiumThen = -1;

    /** The balance, -1 while the hero is not known yet (no login figures): a zero then means nothing. */
    private double credits(WorldSnapshot w) {
        if (w.hero().id() == 0) {
            return -1;
        }
        double game = w.hero().credits();
        return shopCredits >= 0 && game == gameCreditsThen ? shopCredits : game;
    }

    private double uridium(WorldSnapshot w) {
        if (w.hero().id() == 0) {
            return -1;
        }
        double game = w.hero().uridium();
        return shopUridium >= 0 && game == gameUridiumThen ? shopUridium : game;
    }

    private static final java.util.regex.Pattern BALANCE_URIDIUM =
            java.util.regex.Pattern.compile("\"uridium\"\\s*:\\s*(\\d+)");
    private static final java.util.regex.Pattern BALANCE_CREDITS =
            java.util.regex.Pattern.compile("\"credits\"\\s*:\\s*(\\d+)");
    private static final java.util.regex.Pattern MESSAGE =
            java.util.regex.Pattern.compile("\"message\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\"");

    /** The shop's answer in words, what the purchase cost and what is left (its {@code userBalance}). */
    private void told(String answer, double creditsBefore, double uridiumBefore) {
        java.util.regex.Matcher m = MESSAGE.matcher(answer);
        log.info("Shop: {}", m.find() ? unescape(m.group(1)) : answer);
        WorldSnapshot w = ctx.world().get();
        java.util.regex.Matcher u = BALANCE_URIDIUM.matcher(answer);
        if (u.find()) {
            double left = Double.parseDouble(u.group(1));
            if (uridiumBefore > left) {
                log.info("Spent: {} uridium (left {})", orbit.world.Num.group(uridiumBefore - left),
                        orbit.world.Num.group(left));
            }
            shopUridium = left;
            gameUridiumThen = w.hero().uridium();
        }
        java.util.regex.Matcher c = BALANCE_CREDITS.matcher(answer);
        if (c.find()) {
            double left = Double.parseDouble(c.group(1));
            if (creditsBefore > left) {
                log.info("Spent: {} credits (left {})", orbit.world.Num.group(creditsBefore - left),
                        orbit.world.Num.group(left));
            }
            shopCredits = left;
            gameCreditsThen = w.hero().credits();
        }
    }

    /**
     * The shop's answer as JSON: an error comes base64-encoded (live 2026-11-28 on int1: {@code {"isError":1, "error":
     * {"message":"Error"}}} for 21 000 LCB-10 mid-fight), a success as plain JSON.
     */
    static String decoded(String answer) {
        String t = answer == null ? "" : answer.trim();
        if (t.length() >= 8 && t.length() % 4 == 0 && t.matches("[A-Za-z0-9+/]+={0,2}")) {
            try {
                String s = new String(java.util.Base64.getDecoder().decode(t), java.nio.charset.StandardCharsets.UTF_8);
                if (s.trim().startsWith("{")) {
                    return s;
                }
            } catch (IllegalArgumentException e) {
                // not base64 after all
            }
        }
        return t;
    }

    private static final java.util.regex.Pattern REFUSED = java.util.regex.Pattern.compile(
            "\"isError\"\\s*:\\s*(1|true)|\"result\"\\s*:\\s*\"(error|fail\\w*)\"");

    /**
     * The shop said no: nothing was bought, so it is no «bought, nothing came» either (that answer once kept LCB-10 from
     * every account of int1 for a day).
     */
    static boolean refused(String answer) {
        return REFUSED.matcher(answer).find();
    }

    /** JSON string escapes back to text (a backslash-u escape of a Cyrillic letter → the letter). */
    static String unescape(String s) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            if (ch == '\\' && i + 1 < s.length()) {
                char n = s.charAt(++i);
                if (n == 'u' && i + 4 < s.length()) {
                    sb.append((char) Integer.parseInt(s.substring(i + 1, i + 5), 16));
                    i += 4;
                } else {
                    sb.append(n == 'n' ? ' ' : n);
                }
            } else {
                sb.append(ch);
            }
        }
        return sb.toString();
    }

    static String clock(long seconds) {
        return seconds <= 0 ? "0:00:00" : String.format("%d:%02d:%02d", seconds / 3600, seconds / 60 % 60, seconds % 60);
    }

    private void buy(ShopAccess s, BotConfig.BuyRule r, long left, double credits, double uridium, BotConfig.Buy b) {
        String name = ItemCatalog.label(r.item());
        try {
            ShopAccess.Offer o = s.offers().get(r.item());
            if (o == null || o.price() < 0) {
                log.warn("{}: the shop has no such item — not buying", name);
                return;
            }
            int amount = r.amount();
            if (o.maxAmount() > 0) {
                amount = Math.min(amount, o.maxAmount());
            }
            double balance = o.uridium() ? uridium : credits;
            double keep = o.uridium() ? b.keepUridium() : b.keepCredits();
            String currency = o.uridium() ? "uridium" : "credits";
            if (balance < 0) {
                log.warn("{}: balance {} unknown — not buying", name, currency);
                return;
            }
            if (balance == 0) {
                // a known zero is not «unknown» (live 2026-11-30, an account spent its last credits on LCB-10)
                log.warn("{}: {} none (0) — not buying", name, currency);
                return;
            }
            double spendable = balance - keep;
            if (o.price() > 0 && Math.ceil(o.price() * amount) > spendable) {
                amount = (int) Math.floor(spendable / o.price());
            }
            if (amount <= 0) {
                log.warn("{}: missing {} (have {}, stock {}, price {} each)", name, currency, (long) balance,
                        (long) keep, o.price());
                return;
            }
            long cost = (long) Math.ceil(o.price() * amount);
            log.info("Buying {} ×{} for {} {} (left {})", name, amount, cost, currency, left);
            String answer = decoded(s.buy(r.item(), amount));
            boughtAt.put(r.item(), System.currentTimeMillis());
            if (refused(answer)) {
                java.util.regex.Matcher m = MESSAGE.matcher(answer);
                log.warn("{}: the shop refused ({}) — not bought, will try later", name,
                        m.find() ? unescape(m.group(1)) : answer);
                return;
            }
            if (oneShot(r.item())) {
                log.info("{}: invisibility on", name);
            } else if (!fired(r.item())) {
                bought.put(r.item(), new double[] {left, ctx.now(), amount});
            }
            told(answer, credits, uridium);
        } catch (java.io.IOException | RuntimeException e) {
            log.warn("{}: purchase failed — {}", name, e.getMessage());
        }
    }
}
