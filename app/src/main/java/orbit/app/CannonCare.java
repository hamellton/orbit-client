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
        if (!LevelWatch.atHomeStation(feed)) {
            if (stats == null) {
                return;
            }
            stats.stationWhy = "поставить " + orbit.config.ItemCatalog.label(p.best().lootId);
            stats.stationWanted = System.currentTimeMillis() + STATION_WAIT_MS + 60_000;
            LOG.info("пушки: ставится только у станции базы — зову корабль туда");
            long by = System.currentTimeMillis() + STATION_WAIT_MS;
            while (!LevelWatch.atHomeStation(feed) && System.currentTimeMillis() < by && !LevelWatch.busy(account, feed)) {
                Thread.sleep(2_000);
            }
            if (!LevelWatch.atHomeStation(feed)) {
                stats.stationWanted = 0;
                LOG.info("пушки: корабль к станции базы не долетел за {} мин — в следующий раз", STATION_WAIT_MS / 60_000);
                return;
            }
            Thread.sleep(3_000); // a moment by the HQ first, as a player opening the window
        }
        try {
            fit(account, conn, feed, h, ships, eq, active, p);
        } finally {
            if (stats != null) {
                stats.stationWanted = 0;
            }
        }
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
