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
 * config fits); the best Nidhogg the account has goes into the cannon slots of configs 1 and 2 by
 * {@code HangarShipMoveItemsRequest} (inventory → ship, slot set {@code cannons}), as a click in that window. Only Nidhogg:
 * other cannons and the refractors are left as they are. Leveling configs only (it runs in the leveling watch's round).
 * <p>Only the main ship holds it (the user's rule 2026-12-03; st4's UC-Nidhogg came after Trinity, on the Nostromo, and was
 * fitted there): flying another ship (the palladium stage's Nostromo), a Nidhogg on it goes back to the inventory and the
 * main ship's configs are fitted through the window as for a ship chosen in it ({@code hangarId} of that ship).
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
    /** Accounts whose main ship the game would not fit from another ship: fitted once it is flown (no trips for it). */
    private static final java.util.Set<String> MAIN_REFUSED = java.util.concurrent.ConcurrentHashMap.newKeySet();

    private CannonCare() {
    }

    /** The quality rank of a plain Nidhogg ({@code 0} best), {@code -1} not one. */
    static int rank(String lootId) {
        if (lootId == null || !lootId.startsWith(PREFIX) || !lootId.endsWith("-nidhogg")) {
            return -1;
        }
        return TIERS.indexOf(lootId.substring(PREFIX.length(), lootId.length() - "-nidhogg".length()));
    }

    /** What to do: the best Nidhogg (null none) and the configs (1, 2) that do not fit it yet. */
    record Plan(HangarShipEquipmentInventoryItem best, List<Integer> missing, boolean otherInSlot) {
    }

    /**
     * The best Nidhogg of the account that is free or already on this ship, and the configs without it. A config that holds
     * another Nidhogg (a worse one) is not touched: one cannon of a type per ship — swapping is left for later.
     */
    static Plan plan(HangarShipsCommand ships, HangarShipEquipmentCommand eq) {
        HangarShipEquipmentInventoryItem best = null;
        long hangar = (long) eq.hangarId;
        for (var pack : ships.items) {
            for (var i : pack.items) {
                int r = rank(i.lootId);
                long on = (long) i.hangarId;
                if (r < 0 || (on > 0 && on != hangar)) {
                    continue; // not a Nidhogg, or fitted on another ship
                }
                // of two of a quality the one already on this ship (ste2 got a second C-Nidhogg 2026-11-29: the free one
                // was taken for missing and fitted again each round)
                if (best == null || r < rank(best.lootId)
                        || r == rank(best.lootId) && on == hangar && (long) best.hangarId != hangar) {
                    best = i;
                }
            }
        }
        List<Integer> missing = new ArrayList<>();
        boolean other = false;
        if (best != null) {
            for (int c = 1; c <= 2 && c <= eq.shipConfigs.size(); c++) {
                List<Integer> cannons = eq.shipConfigs.get(c - 1).cannon;
                if (cannons.contains((int) best.itemid)) {
                    continue;
                }
                boolean worse = ships.items.stream().flatMap(p -> p.items.stream())
                        .anyMatch(i -> rank(i.lootId) >= 0 && cannons.contains((int) i.itemid));
                if (worse) {
                    other = true;
                } else {
                    missing.add(c);
                }
            }
        }
        return new Plan(best, missing, other);
    }

    /**
     * One look (the leveling watch's round): asks the game's hangar, fits the Nidhogg where it is missing and tells
     * {@code Stats.cannon}. Waits for each answer at most {@link #ANSWER_MS}; nothing is changed without both answers.
     */
    static void round(String account, GameConnection conn, WorldFeed feed) throws InterruptedException {
        round(account, conn, feed, null);
    }

    /**
     * As above for the main ship {@code mainShip} (its loot id, null unknown: the active ship). Flying another one, a Nidhogg
     * fitted on it is taken off and the main ship is fitted from the window ({@link #roundForMain}).
     */
    static void round(String account, GameConnection conn, WorldFeed feed, String mainShip) throws InterruptedException {
        GameHangar h = feed.hangar();
        long asked = feed.nowNanos();
        conn.send(new HangarListRequest());
        GameHangar.Seen<HangarShipsCommand> ships = await(h::ships, asked);
        if (ships == null) {
            LOG.info("пушки: ангар игры не ответил");
            return;
        }
        HangarShipBriefCommand active = ships.packet().ships.stream().filter(s -> s.isActive).findFirst().orElse(null);
        if (active == null) {
            return;
        }
        if (mainShip == null || sameShip(active.lootId, mainShip)) {
            MAIN_REFUSED.remove(account); // flying the main ship: fitted here as usual
        } else {
            HangarShipBriefCommand main = ships.packet().ships.stream().filter(s -> sameShip(s.lootId, mainShip))
                    .findFirst().orElse(null);
            roundForMain(account, conn, feed, h, ships, active, main, mainShip);
            return;
        }
        HangarShipEquipmentRequest er = new HangarShipEquipmentRequest();
        er.shipId = active.shipId;
        asked = feed.nowNanos();
        conn.send(er);
        GameHangar.Seen<HangarShipEquipmentCommand> eq = await(h::equipment, asked);
        if (eq == null) {
            LOG.info("пушки: снаряжение корабля в игре не пришло");
            return;
        }
        Plan p = plan(ships.packet(), eq.packet());
        String fitted = p.best() != null && p.missing().isEmpty() && !p.otherInSlot() ? p.best().lootId : null;
        tell(account, feed, fitted, p);
        if (p.best() == null || p.missing().isEmpty()) {
            return;
        }
        if (System.currentTimeMillis() - REFUSED_AT.getOrDefault(account, 0L) < RETRY_MS) {
            return;
        }
        // the game fits a cannon only by the base station (ste2 refused far off, in a fight and calm, 2026-11-28; st1 fitted
        // it by the HQ): the bot is called there (StationTrip) and the move sent once it is there
        var stats = feed.stats();
        if (!toStation(account, feed, "поставить " + orbit.config.ItemCatalog.label(p.best().lootId))) {
            return;
        }
        try {
            fit(account, conn, feed, h, ships, eq, active, p);
        } finally {
            if (stats != null) {
                stats.stationWanted = 0;
            }
        }
    }

    /**
     * The game moves a cannon only by the base station (ste2 refused far off, in a fight and calm, 2026-11-28; st1 fitted it
     * by the HQ): the bot is called there (StationTrip). True once there; the caller clears {@code stationWanted}.
     */
    private static boolean toStation(String account, WorldFeed feed, String why) throws InterruptedException {
        var stats = feed.stats();
        if (LevelWatch.atHomeStation(feed)) {
            return true;
        }
        if (stats == null) {
            return false;
        }
        stats.stationWhy = why;
        stats.stationWanted = System.currentTimeMillis() + STATION_WAIT_MS + 60_000;
        LOG.info("пушки: ставится и снимается только у станции базы — зову корабль туда");
        long by = System.currentTimeMillis() + STATION_WAIT_MS;
        while (!LevelWatch.atHomeStation(feed) && System.currentTimeMillis() < by && !LevelWatch.busy(account, feed)) {
            Thread.sleep(2_000);
        }
        if (!LevelWatch.atHomeStation(feed)) {
            stats.stationWanted = 0;
            LOG.info("пушки: корабль к станции базы не долетел за {} мин — в следующий раз", STATION_WAIT_MS / 60_000);
            return false;
        }
        Thread.sleep(3_000); // a moment by the HQ first, as a player opening the window
        return true;
    }

    /** One ship's loot id against another's, with or without the {@code ship_} prefix. */
    static boolean sameShip(String a, String b) {
        if (a == null || b == null) {
            return false;
        }
        return a.replaceFirst("^ship_", "").equals(b.replaceFirst("^ship_", ""));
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

    /**
     * Flying another ship than the main one: a Nidhogg on this ship goes back to the inventory, then the main ship's configs
     * get the best Nidhogg as the window does for a ship chosen in it. Nothing is fitted on this ship.
     */
    private static void roundForMain(String account, GameConnection conn, WorldFeed feed, GameHangar h,
                                     GameHangar.Seen<HangarShipsCommand> ships, HangarShipBriefCommand active,
                                     HangarShipBriefCommand main, String mainShip) throws InterruptedException {
        GameHangar.Seen<HangarShipEquipmentCommand> here = equipment(conn, feed, h, active);
        if (here == null) {
            LOG.info("пушки: снаряжение корабля в игре не пришло");
            return;
        }
        var off = fittedNidhoggs(ships.packet(), here.packet());
        GameHangar.Seen<HangarShipEquipmentCommand> mainEq = main == null ? null : equipment(conn, feed, h, main);
        Plan pm = mainEq == null ? null : plan(ships.packet(), mainEq.packet());
        if (feed.stats() != null) {
            feed.stats().cannon = null; // none on the ship flown: no slugs, no shots
        }
        String now = off.isEmpty() ? "" : "Nidhogg стоит на " + shipName(active.lootId) + " — снимаю, она только для основного; ";
        now += pm == null ? "основной корабль " + shipName(mainShip) + " в ангаре игры не найден"
                : pm.best() == null ? (off.isEmpty() ? "нет Nidhogg" : "")
                : orbit.config.ItemCatalog.label(pm.best().lootId) + " на основном " + shipName(mainShip)
                        + (pm.missing().isEmpty() && !pm.otherInSlot() ? ": стоит в обеих конфигурациях"
                        : pm.otherInSlot() ? ": в слоте другая Nidhogg, не меняю" : ": не стоит в конфигурациях " + pm.missing());
        if (!now.equals(TOLD.put(account, now))) {
            LOG.info("пушки: {} (летаю на {})", now, shipName(active.lootId));
        }
        boolean fitMain = pm != null && pm.best() != null && !pm.missing().isEmpty() && !MAIN_REFUSED.contains(account);
        if (off.isEmpty() && !fitMain) {
            return;
        }
        if (System.currentTimeMillis() - REFUSED_AT.getOrDefault(account, 0L) < RETRY_MS) {
            return;
        }
        var stats = feed.stats();
        if (!toStation(account, feed, off.isEmpty() ? "поставить Nidhogg на основной корабль" : "снять Nidhogg с "
                + shipName(active.lootId))) {
            return;
        }
        try {
            long calmBy = System.currentTimeMillis() + CALM_WAIT_MS;
            while (!calm(feed) && System.currentTimeMillis() < calmBy) {
                Thread.sleep(1_000);
            }
            for (var e : off.entrySet()) {
                for (long id : e.getValue()) {
                    if (!move(account, conn, feed, h, (int) here.packet().hangarId, id, e.getKey(), false,
                            "снимаю Nidhogg с " + shipName(active.lootId))) {
                        return;
                    }
                }
            }
            if (main == null) {
                return;
            }
            if (!off.isEmpty()) {
                // what is free now: the list and the main ship's configs again
                long asked = feed.nowNanos();
                conn.send(new HangarListRequest());
                ships = await(h::ships, asked);
                mainEq = ships == null ? null : equipment(conn, feed, h, main);
                pm = mainEq == null ? null : plan(ships.packet(), mainEq.packet());
            }
            if (pm == null || pm.best() == null || pm.missing().isEmpty() || MAIN_REFUSED.contains(account)) {
                return;
            }
            for (int config : pm.missing()) {
                if (!move(account, conn, feed, h, (int) mainEq.packet().hangarId, (long) pm.best().itemid, config, true,
                        "ставлю " + orbit.config.ItemCatalog.label(pm.best().lootId) + " на основной " + shipName(mainShip))) {
                    // the game fits only the ship flown: no more trips for it, fitted when the main ship flies
                    MAIN_REFUSED.add(account);
                    REFUSED_AT.remove(account);
                    LOG.info("пушки: на основной корабль с другого игра не ставит — поставлю, когда полечу на {}",
                            shipName(mainShip));
                    return;
                }
            }
            TOLD.remove(account); // told again next round from the game's word
        } finally {
            if (stats != null) {
                stats.stationWanted = 0;
            }
        }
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
        LOG.info("пушки: {} (конфигурация {}) — ответ игры {}", what, config,
                moved == null ? "не пришёл" : result == 1 ? "готово" : "отказ (" + result + why(moved.packet()) + ")");
        if (result != 1) {
            REFUSED_AT.put(account, System.currentTimeMillis()
                    - (LevelWatch.atHomeStation(feed) ? RETRY_MS - REFUSED_AT_STATION_MS : 0));
            return false;
        }
        return true;
    }

    static String shipName(String loot) {
        return loot == null ? "?" : orbit.config.ItemCatalog.label(loot.startsWith("ship_") ? loot : "ship_" + loot);
    }

    private static void fit(String account, GameConnection conn, WorldFeed feed, GameHangar h,
                            GameHangar.Seen<HangarShipsCommand> ships, GameHangar.Seen<HangarShipEquipmentCommand> eq,
                            HangarShipBriefCommand active, Plan p) throws InterruptedException {
        long asked;
        long calmBy = System.currentTimeMillis() + CALM_WAIT_MS;
        while (!calm(feed) && System.currentTimeMillis() < calmBy) {
            Thread.sleep(1_000);
        }
        for (int config : p.missing()) {
            HangarShipMoveItemsRequest m = new HangarShipMoveItemsRequest();
            m.hangarId = (int) eq.packet().hangarId;
            m.items = new ArrayList<>(List.of(p.best().itemid));
            m.source = "inventory";
            m.destination = "ship";
            m.index = 0;
            m.configId = config;
            m.slotSet = SLOT_SET;
            m.droneId = 0;
            asked = feed.nowNanos();
            conn.send(m);
            var moved = await(h::moved, asked);
            int result = moved == null ? -1 : moved.packet().result;
            LOG.info("пушки: ставлю {} в конфигурацию {} — ответ игры {}", orbit.config.ItemCatalog.label(p.best().lootId),
                    config, moved == null ? "не пришёл" : result == 1 ? "готово" : "отказ (" + result + why(moved.packet()) + ")");
            if (result != 1) {
                // refused by the station too: not the place — no trip there every round, tried again in hours
                REFUSED_AT.put(account, System.currentTimeMillis()
                        - (LevelWatch.atHomeStation(feed) ? RETRY_MS - REFUSED_AT_STATION_MS : 0));
                var b = p.best();
                LOG.info("пушки: отказ на {}: {}, у станции базы {}", where(feed), calm(feed) ? "не в бою" : "в бою",
                        LevelWatch.atHomeStation(feed) ? "да" : "нет");
                LOG.info("пушки: отказ — послал hangarId {}, item {}, config {}; предмет: lootType «{}», hangarId {}, штук {}, корабли «{}»;"
                        + " корабль {} (активный {}), конфигураций {}, пушки в них {}", m.hangarId, (long) b.itemid, config,
                        b.lootType, (long) b.hangarId, (long) b.itemCount, b.ships, (long) eq.packet().shipId, (long) active.shipId,
                        eq.packet().shipConfigs.size(), eq.packet().shipConfigs.stream().map(x -> x.cannon).toList());
                return;
            }
        }
        if (!p.otherInSlot()) {
            // every missing config answered «done»: fitted now, the slugs are bought and fired without waiting a round
            tell(account, feed, p.best().lootId, new Plan(p.best(), List.of(), false));
        }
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
        StringBuilder b = new StringBuilder(", ").append(e.stringBasekey.isEmpty() ? "ключ " + e.enumBaseKey : e.stringBasekey);
        for (var arg : e.argsList) {
            b.append(' ').append(arg.value.isEmpty() ? String.valueOf(arg.key) : arg.value);
        }
        return b.toString();
    }

    private static void tell(String account, WorldFeed feed, String fitted, Plan p) {
        if (feed.stats() != null) {
            feed.stats().cannon = fitted;
        }
        String now = p.best() == null ? "нет Nidhogg"
                : orbit.config.ItemCatalog.label(p.best().lootId) + (fitted != null ? " стоит в обеих конфигурациях"
                : p.otherInSlot() ? " — в слоте другая Nidhogg, не меняю" : " — не стоит в конфигурациях " + p.missing());
        if (!now.equals(TOLD.put(account, now))) {
            LOG.info("пушки: {} (выстрелов пушки за сессию программы: {}, попаданий {})", now,
                    feed.hangar().cannonShots(), feed.hangar().cannonHits());
        }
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
