package orbit.app;

import java.util.ArrayList;
import java.util.List;
import orbit.game.GameConnection;
import orbit.protocol.gen.HangarListRequest;
import orbit.protocol.gen.HangarShipBriefCommand;
import orbit.protocol.gen.HangarShipEquipmentCommand;
import orbit.protocol.gen.HangarShipEquipmentInventoryItem;
import orbit.protocol.gen.HangarShipEquipmentRequest;
import orbit.protocol.gen.HangarShipMoveItemsRequest;
import orbit.protocol.gen.HangarShipsCommand;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The starter's Nidhogg (docs/CANNONS.md §7, the user's choice 2026-11-28): the game's hangar is read as the client's «Warp
 * Controls» window reads it ({@code HangarListRequest} → ships and inventory, {@code HangarShipEquipmentRequest} → what each
 * config fits) and cannons are moved by {@code HangarShipMoveItemsRequest} (slot set {@code cannons}), as clicks in that
 * window. Only Nidhogg: other cannons and the refractors are left as they are. Leveling configs only (it runs in the
 * leveling watch's round).
 * <p>The best Nidhogg the account has always stands on the main ship, in configs 1 and 2 (the user's rule 2026-12-03 — a
 * Goliath while it is the main ship, the Aegis once that is): one on another ship (the palladium stage's Nostromo, the old
 * main Goliath) comes off to the inventory, a worse one on the main ship gives way, and the best goes in. A ship not flown
 * is reached as the window reaches a ship chosen in it ({@code hangarId} of that ship).
 */
final class CannonCare {

    private static final Logger LOG = LoggerFactory.getLogger("orbit.app.CannonCare");

    static final String SLOT_SET = "cannons";
    static final String PREFIX = "equipment_weapon_cannon_";
    /** The qualities of Nidhogg, best first (design variants of the Ultimate one are not for starters). */
    static final List<String> TIERS = List.of("ul", "leg", "ma", "ep", "r", "uc", "c");
    static final long ANSWER_MS = 10_000;
    /** A refused move is tried again no sooner than this. */
    static final long RETRY_MS = 10 * 60_000L;
    /** Out of a fight this long at most before a move (st1 fitted it by the quest giver, ste2 was refused fighting). */
    static final long CALM_WAIT_MS = 90_000;
    /** The longest wait for the ship to reach the base station (the bot's trip gives up after 10 min). */
    static final long STATION_WAIT_MS = 12 * 60_000L;
    /** Refused by the station too: tried again after this, not every round. */
    static final long REFUSED_AT_STATION_MS = 3 * 60 * 60_000L;

    private static final java.util.Map<String, Long> REFUSED_AT = new java.util.concurrent.ConcurrentHashMap<>();
    private static final java.util.Map<String, String> TOLD = new java.util.concurrent.ConcurrentHashMap<>();
    /**
     * Accounts where the game refused a move on a ship not flown: such moves wait till that ship is flown (no trips to the
     * station for them till the program restarts).
     */
    private static final java.util.Set<String> OTHER_REFUSED = java.util.concurrent.ConcurrentHashMap.newKeySet();

    private CannonCare() {
    }

    /** The quality rank of a plain Nidhogg ({@code 0} best), {@code -1} not one. */
    static int rank(String lootId) {
        if (lootId == null || !lootId.startsWith(PREFIX) || !lootId.endsWith("-nidhogg")) {
            return -1;
        }
        return TIERS.indexOf(lootId.substring(PREFIX.length(), lootId.length() - "-nidhogg".length()));
    }

    /**
     * The best Nidhogg of the account wherever it is; of two alike the one on the main ship, then a free one (ste2 got a
     * second C-Nidhogg 2026-11-29: the free one was taken and fitted again each round). Null none.
     */
    static HangarShipEquipmentInventoryItem best(HangarShipsCommand ships, long mainHangar) {
        return best(ships, mainHangar, null);
    }

    /** As above among the items free or on the ships {@code reachable} (null: anywhere). */
    static HangarShipEquipmentInventoryItem best(HangarShipsCommand ships, long mainHangar, java.util.Set<Long> reachable) {
        HangarShipEquipmentInventoryItem best = null;
        for (var pack : ships.items) {
            for (var i : pack.items) {
                int r = rank(i.lootId);
                if (r < 0 || reachable != null && (long) i.hangarId != 0 && !reachable.contains((long) i.hangarId)) {
                    continue;
                }
                if (best == null || r < rank(best.lootId) || r == rank(best.lootId) && place(i, mainHangar) < place(best, mainHangar)) {
                    best = i;
                }
            }
        }
        return best;
    }

    /** 0 on the main ship, 1 free, 2 on another ship. */
    private static int place(HangarShipEquipmentInventoryItem i, long mainHangar) {
        long on = (long) i.hangarId;
        return on == mainHangar ? 0 : on == 0 ? 1 : 2;
    }

    /** One move of a cannon: inventory → ship ({@code on}) or ship → inventory, on a hangar's config. */
    record Step(long hangar, long item, String loot, int config, boolean on) {
    }

    /**
     * The moves that leave the best Nidhogg in configs 1 and 2 of the main ship and no Nidhogg elsewhere: first every
     * Nidhogg off the other ships known ({@code others}: the ship flown, the one holding the best) — the best is free then —,
     * then a worse one off the main ship, then the best in. Nothing when there is no Nidhogg.
     */
    static List<Step> steps(HangarShipsCommand ships, HangarShipEquipmentCommand main, List<HangarShipEquipmentCommand> others) {
        List<Step> out = new ArrayList<>();
        // only a Nidhogg that can be moved: free, on the main ship or on a ship known here (one on a ship the game does not
        // reach would leave the main ship bare after its worse one came off)
        java.util.Set<Long> reachable = new java.util.HashSet<>();
        reachable.add((long) main.hangarId);
        others.forEach(o -> reachable.add((long) o.hangarId));
        var best = best(ships, (long) main.hangarId, reachable);
        if (best == null) {
            return out;
        }
        for (var o : others) {
            if ((long) o.hangarId == (long) main.hangarId) {
                continue;
            }
            fittedNidhoggs(ships, o).forEach((config, ids) -> ids.forEach(id ->
                    out.add(new Step((long) o.hangarId, id, lootOf(ships, id), config, false))));
        }
        fittedNidhoggs(ships, main).forEach((config, ids) -> ids.stream().filter(id -> id != (long) best.itemid).forEach(id ->
                out.add(new Step((long) main.hangarId, id, lootOf(ships, id), config, false))));
        for (int c = 1; c <= 2 && c <= main.shipConfigs.size(); c++) {
            if (!main.shipConfigs.get(c - 1).cannon.contains((int) best.itemid)) {
                out.add(new Step((long) main.hangarId, (long) best.itemid, best.lootId, c, true));
            }
        }
        return out;
    }

    private static String lootOf(HangarShipsCommand ships, long id) {
        return ships.items.stream().flatMap(p -> p.items.stream()).filter(i -> (long) i.itemid == id).map(i -> i.lootId)
                .findFirst().orElse("?");
    }

    /** The Nidhoggs fitted on this ship: config (1, 2) → their item ids. */
    static java.util.Map<Integer, List<Long>> fittedNidhoggs(HangarShipsCommand ships, HangarShipEquipmentCommand eq) {
        java.util.Map<Integer, List<Long>> out = new java.util.TreeMap<>();
        for (int c = 1; c <= 2 && c <= eq.shipConfigs.size(); c++) {
            List<Integer> cannons = eq.shipConfigs.get(c - 1).cannon;
            List<Long> ids = ships.items.stream().flatMap(pk -> pk.items.stream())
                    .filter(i -> rank(i.lootId) >= 0 && cannons.contains((int) i.itemid)).map(i -> (long) i.itemid)
                    .distinct().toList();
            if (!ids.isEmpty()) {
                out.put(c, ids);
            }
        }
        return out;
    }

    static void round(String account, GameConnection conn, WorldFeed feed) throws InterruptedException {
        round(account, conn, feed, 0);
    }

    /** The game's ship id of each account's main ship, learned by its hangar (the game's loot ids differ from the site's). */
    private static final java.util.Map<String, Double> MAIN_SHIP_ID = new java.util.concurrent.ConcurrentHashMap<>();

    /**
     * One look (the leveling watch's round): asks the game's hangar, puts the best Nidhogg on the main ship — the site's
     * hangar {@code mainHangarId} ({@code 0} unknown: the ship flown) — and tells {@code Stats.cannon}. Waits for each answer
     * at most {@link #ANSWER_MS}; nothing is changed without the answers. The main ship is found by its hangar in the
     * game's equipment answer: its loot id in the game's list is not the site's (live 2026-12-03: «ship_g-bastion» of the
     * site not among the game's ships on all ten starters).
     */
    static void round(String account, GameConnection conn, WorldFeed feed, int mainHangarId) throws InterruptedException {
        GameHangar h = feed.hangar();
        long asked = feed.nowNanos();
        conn.send(new HangarListRequest());
        GameHangar.Seen<HangarShipsCommand> ships = await(h::ships, asked);
        if (ships == null) {
            LOG.info("guns: game hangar did not respond");
            return;
        }
        HangarShipBriefCommand active = ships.packet().ships.stream().filter(s -> s.isActive).findFirst().orElse(null);
        if (active == null) {
            return;
        }
        GameHangar.Seen<HangarShipEquipmentCommand> activeEq = equipment(conn, feed, h, active);
        if (activeEq == null) {
            LOG.info("guns: ship equipment did not arrive from the game");
            return;
        }
        HangarShipBriefCommand main = active;
        GameHangar.Seen<HangarShipEquipmentCommand> mainEq = activeEq;
        if (mainHangarId != 0 && (long) activeEq.packet().hangarId != mainHangarId) {
            main = null;
            mainEq = null;
            Double known = MAIN_SHIP_ID.get(account);
            List<HangarShipBriefCommand> order = new ArrayList<>();
            ships.packet().ships.stream().filter(s -> known != null && s.shipId == known).forEach(order::add);
            ships.packet().ships.stream().filter(s -> s != active && !order.contains(s)).forEach(order::add);
            for (var s : order) {
                var e = equipment(conn, feed, h, s);
                if (e != null && (long) e.packet().hangarId == mainHangarId) {
                    main = s;
                    mainEq = e;
                    MAIN_SHIP_ID.put(account, s.shipId);
                    break;
                }
            }
            if (main == null) {
                // the game lists only the ship flown and the warp's favourites (live 2026-12-03: the ten starters on the
                // Nostromo saw only «ship_nostromo»): the main ship is fitted when it is flown; a Nidhogg on this ship
                // comes off now
                if (feed.stats() != null) {
                    feed.stats().cannon = null;
                }
                var off = fittedNidhoggs(ships.packet(), activeEq.packet());
                long flown = (long) activeEq.packet().hangarId;
                List<Step> offSteps = new ArrayList<>();
                off.forEach((config, ids) -> ids.forEach(id ->
                        offSteps.add(new Step(flown, id, lootOf(ships.packet(), id), config, false))));
                String ship = shipName(active.lootId);
                say(account, feed, (offSteps.isEmpty() ? "on " + ship + " has no Nidhogg" : "Nidhogg is on " + ship
                        + " — removing it, it is for the main ship only") + "; the main ship is not visible in the game now (only the SSD ships) —"
                        + " I will put Nidhogg on it when I fly it");
                if (!offSteps.isEmpty()) {
                    run(account, conn, feed, h, offSteps, flown, active, "remove Nidhogg from " + ship,
                            st -> "removing " + orbit.config.ItemCatalog.label(st.loot()) + " from " + ship);
                }
                return;
            }
        }
        boolean flyingMain = main == active;
        final HangarShipBriefCommand mainShip = main;
        long mainHangar = (long) mainEq.packet().hangarId;
        List<HangarShipEquipmentCommand> others = new ArrayList<>();
        long activeHangar = (long) activeEq.packet().hangarId;
        if (!flyingMain) {
            others.add(activeEq.packet());
        }
        var best = best(ships.packet(), mainHangar);
        long bestOn = best == null ? 0 : (long) best.hangarId;
        if (bestOn != 0 && bestOn != mainHangar && bestOn != activeHangar) {
            // the best one on a third ship (the old main Goliath): its configs, to take it off there
            for (var s : ships.packet().ships) {
                if (s == mainShip || s == active) {
                    continue;
                }
                var e = equipment(conn, feed, h, s);
                if (e != null && (long) e.packet().hangarId == bestOn) {
                    others.add(e.packet());
                    break;
                }
            }
        }
        List<Step> steps = steps(ships.packet(), mainEq.packet(), others);
        boolean inPlace = best != null && steps.stream().noneMatch(s -> s.hangar() == mainHangar);
        if (feed.stats() != null) {
            // the slugs are bought and fired only for a Nidhogg on the ship flown
            feed.stats().cannon = flyingMain && inPlace ? best.lootId : null;
        }
        say(account, feed, best == null ? "no Nidhogg"
                : steps.isEmpty() ? orbit.config.ItemCatalog.label(best.lootId) + " is on the main " + shipName(main.lootId)
                        + " in both configurations" + (flyingMain ? "" : " (flying the " + shipName(active.lootId) + ")")
                : "best " + orbit.config.ItemCatalog.label(best.lootId) + " — on the main " + shipName(main.lootId) + ": "
                        + describe(steps, ships.packet()));
        if (steps.isEmpty()) {
            return;
        }
        final long flown = activeHangar;
        if (OTHER_REFUSED.contains(account)) {
            // the game moves nothing on a ship not flown: only what is on the ship flown, the rest when that ship flies
            List<Step> mine = steps.stream().filter(s -> s.hangar() == flown).toList();
            // flying the main ship: its worse one gives way only when the best can go in (free or on it) — never left bare;
            // flying another: only the Nidhogg off it
            boolean freeBest = best != null && (bestOn == 0 || bestOn == flown);
            steps = flyingMain ? (freeBest ? mine : List.of()) : mine.stream().filter(s -> !s.on()).toList();
            if (steps.isEmpty()) {
                return;
            }
        }
        String mainName = shipName(main.lootId);
        String flownName = shipName(active.lootId);
        boolean done = run(account, conn, feed, h, steps, flown, active,
                "move " + orbit.config.ItemCatalog.label(best.lootId) + " to the main ship",
                st -> (st.on() ? "fitting " : "removing ") + orbit.config.ItemCatalog.label(st.loot())
                        + (st.hangar() == mainHangar ? (st.on() ? " on the main " : " from the main ") + mainName
                        : st.hangar() == flown ? " from " + flownName : " from hangar " + st.hangar()));
        if (done && flyingMain && steps.stream().anyMatch(Step::on) && feed.stats() != null) {
            feed.stats().cannon = best.lootId; // fitted now: the slugs are bought and fired without waiting a round
        }
    }

    /**
     * The moves done by the base station, out of a fight: true when all went through. A refusal on a ship not flown stops
     * such moves till that ship flies ({@link #OTHER_REFUSED}).
     */
    private static boolean run(String account, GameConnection conn, WorldFeed feed, GameHangar h, List<Step> steps,
                               long flown, HangarShipBriefCommand flownShip, String why,
                               java.util.function.Function<Step, String> label) throws InterruptedException {
        if (System.currentTimeMillis() - REFUSED_AT.getOrDefault(account, 0L) < RETRY_MS) {
            return false;
        }
        var stats = feed.stats();
        if (!toStation(account, feed, why)) {
            return false;
        }
        try {
            long calmBy = System.currentTimeMillis() + CALM_WAIT_MS;
            while (!calm(feed) && System.currentTimeMillis() < calmBy) {
                Thread.sleep(1_000);
            }
            for (Step s : steps) {
                // as the window does before each click: the list and the flown ship's equipment asked afresh — the game
                // refused the move sent minutes after the first look (live 2026-12-03 on st4 at 1-8, «refused (0)»; the
                // client's same move right after its asks went through)
                long asked = feed.nowNanos();
                conn.send(new HangarListRequest());
                await(h::ships, asked);
                equipment(conn, feed, h, flownShip);
                if (!move(account, conn, feed, h, (int) s.hangar(), s.item(), s.config(), s.on(), label.apply(s))) {
                    if (s.hangar() != flown) {
                        // the game reaches only the ship flown: no more trips for the others
                        OTHER_REFUSED.add(account);
                        REFUSED_AT.remove(account);
                        LOG.info("guns: the game does not move a gun on a ship I am not flying — will do it when I fly it");
                    }
                    return false;
                }
            }
            TOLD.remove(account); // told again next round from the game's word
            return true;
        } finally {
            if (stats != null) {
                stats.stationWanted = 0;
            }
        }
    }

    private static String describe(List<Step> steps, HangarShipsCommand ships) {
        long off = steps.stream().filter(s -> !s.on()).count();
        List<Integer> in = steps.stream().filter(Step::on).map(Step::config).toList();
        return (off > 0 ? "remove " + off + " (from other ships and the worst from the main one)" : "")
                + (off > 0 && !in.isEmpty() ? ", " : "") + (in.isEmpty() ? "" : "put in configurations " + in);
    }

    private static void say(String account, WorldFeed feed, String now) {
        if (!now.equals(TOLD.put(account, now))) {
            LOG.info("guns: {} (cannon shots this program session: {}, hits {})", now,
                    feed.hangar().cannonShots(), feed.hangar().cannonHits());
        }
    }

    /**
     * The game moves a cannon only by the base station (ste2 refused far off, in a fight and calm, 2026-11-28; st1 fitted it
     * by the HQ): the bot is called there (StationTrip). True once there; the caller clears {@code stationWanted}.
     */
    private static boolean toStation(String account, WorldFeed feed, String why) throws InterruptedException {
        var stats = feed.stats();
        if (atStation(feed)) {
            return true;
        }
        if (stats == null) {
            return false;
        }
        stats.stationWhy = why;
        stats.stationWanted = System.currentTimeMillis() + STATION_WAIT_MS + 60_000;
        LOG.info("guns: equipped and removed only at the base station — calling the ship there");
        long by = System.currentTimeMillis() + STATION_WAIT_MS;
        while (!atStation(feed) && System.currentTimeMillis() < by && !LevelWatch.busy(account, feed)) {
            Thread.sleep(2_000);
        }
        if (!atStation(feed)) {
            stats.stationWanted = 0;
            LOG.info("guns: ship did not reach the base station in {} min — next time", STATION_WAIT_MS / 60_000);
            return false;
        }
        Thread.sleep(3_000); // a moment by the HQ first, as a player opening the window
        return true;
    }

    /**
     * By a station where the game moves a cannon: the own base's HQ on x-1 / x-8, or the station of 5-2 (the user's word,
     * 2026-12-03 — next door to the palladium of 5-3, the trip there is short).
     */
    static boolean atStation(WorldFeed feed) {
        if (LevelWatch.atHomeStation(feed)) {
            return true;
        }
        var w = feed.snapshot();
        if (w == null || w.hero() == null) {
            return false;
        }
        var info = orbit.world.maps.MapCatalog.bundled().info(w.hero().mapId());
        return info != null && "5-2".equals(info.name()) && w.assets().values().stream()
                .anyMatch(a -> "OreTrade".equalsIgnoreCase(a.name())
                        && Math.hypot(a.x() - w.hero().x(), a.y() - w.hero().y()) <= LevelWatch.STATION_RANGE);
    }

    /** The equipment of a ship (fitted per config), asked from the game; null no answer. */
    private static GameHangar.Seen<HangarShipEquipmentCommand> equipment(GameConnection conn, WorldFeed feed, GameHangar h,
                                                                         HangarShipBriefCommand ship) throws InterruptedException {
        HangarShipEquipmentRequest er = new HangarShipEquipmentRequest();
        er.shipId = ship.shipId;
        long asked = feed.nowNanos();
        conn.send(er);
        return await(h::equipment, asked);
    }

    /** One move of a cannon: inventory → ship ({@code on}) or ship → inventory, as a click in the window. True done. */
    private static boolean move(String account, GameConnection conn, WorldFeed feed, GameHangar h, int hangarId, long item,
                                int config, boolean on, String what) throws InterruptedException {
        HangarShipMoveItemsRequest m = new HangarShipMoveItemsRequest();
        m.hangarId = hangarId;
        m.items = new ArrayList<>(List.of((double) item));
        m.source = on ? "inventory" : "ship";
        m.destination = on ? "ship" : "inventory";
        m.index = 0;
        m.configId = config;
        m.slotSet = SLOT_SET;
        m.droneId = 0;
        long asked = feed.nowNanos();
        conn.send(m);
        var moved = await(h::moved, asked);
        int result = moved == null ? -1 : moved.packet().result;
        LOG.info("guns: {} (configuration {}) — game answer {}", what, config,
                moved == null ? "did not arrive" : result == 1 ? "done" : "refused (" + result + why(moved.packet()) + ")");
        if (result != 1) {
            LOG.info("guns: refused on {}: {}, at the base station {}", where(feed), calm(feed) ? "not in combat" : "in combat",
                    atStation(feed) ? "yes" : "no");
            // refused by the station too: not the place — no trip there every round, tried again in hours
            REFUSED_AT.put(account, System.currentTimeMillis()
                    - (atStation(feed) ? RETRY_MS - REFUSED_AT_STATION_MS : 0));
            return false;
        }
        return true;
    }

    static String shipName(String loot) {
        return loot == null ? "?" : orbit.config.ItemCatalog.label(loot.startsWith("ship_") ? loot : "ship_" + loot);
    }

    /** Not shooting and not shot at. */
    static boolean calm(WorldFeed feed) {
        var w = feed.snapshot();
        return w != null && w.hero() != null && w.hero().attackTargetId() == 0 && w.hero().attackers().isEmpty();
    }

    static String where(WorldFeed feed) {
        var w = feed.snapshot();
        var info = w == null || w.hero() == null ? null : orbit.world.maps.MapCatalog.bundled().info(w.hero().mapId());
        return info == null ? "?" : info.name();
    }

    /** The game's reason for a refused move (its text key and arguments), for the log. */
    static String why(orbit.protocol.gen.HangarShipMoveItemsCommand c) {
        var e = c.errorMessage;
        if (e == null || (e.stringBasekey.isEmpty() && e.argsList.isEmpty())) {
            return "";
        }
        StringBuilder b = new StringBuilder(", ").append(e.stringBasekey.isEmpty() ? "key " + e.enumBaseKey : e.stringBasekey);
        for (var arg : e.argsList) {
            b.append(' ').append(arg.value.isEmpty() ? String.valueOf(arg.key) : arg.value);
        }
        return b.toString();
    }

    private static <T> GameHangar.Seen<T> await(java.util.function.Supplier<GameHangar.Seen<T>> seen, long after)
            throws InterruptedException {
        long end = System.currentTimeMillis() + ANSWER_MS;
        while (System.currentTimeMillis() < end) {
            GameHangar.Seen<T> s = seen.get();
            if (s != null && s.nanos() >= after) {
                return s;
            }
            Thread.sleep(200);
        }
        return null;
    }
}
