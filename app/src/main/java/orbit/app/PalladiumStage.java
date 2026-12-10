package orbit.app;

import com.fasterxml.jackson.databind.node.ObjectNode;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import orbit.bot.level.PalladiumKit;
import orbit.bot.run.BotRunner;
import orbit.world.WorldSnapshot;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The palladium stage of the leveling plan (docs/LEVELING.md «Plan v2», PD6–PD7, the chosen settings), per account:
 * once everything is ready (the Nostromo kitted out, a Vengeance owned, the resource collector on the Nostromo's P.E.T.,
 * the uridium kept for its fuel) the main ship flies to 5-2's station, there the game's ship warp (free by a station;
 * the two ships favourites on the site) brings the Vengeance (it stays parked at the trader) and then the Nostromo, the pair is written to
 * the account's settings (collect — the Nostromo, sell — the Vengeance) and the read-only «Leveling Palladium» config runs
 * till the stage's green keys are held. Whether the stage is wanted at all is read from the account each round ({@link
 * #settle}); {@code local/palladium-stage-<account>.json} only keeps the phase between two rounds and the count for the log.
 */
public final class PalladiumStage {

    private static final Logger LOG = LoggerFactory.getLogger("orbit.level");

    /** NONE — not begun; TRAVEL — to 5-2's station; SWITCH_SELL/SWITCH_COLLECT — the two ship switches; RUN; DONE. */
    public enum Phase { NONE, TRAVEL, SWITCH_SELL, SWITCH_COLLECT, RUN, DONE }

    /** The stage's state: the ships' hangars, the extra energy counted, the session's last total seen. */
    record State(Phase phase, int collect, int sell, String sellShip, double energy, double seen) {
    }

    private static final Map<String, State> STATES = new ConcurrentHashMap<>();
    private static final Map<String, Thread> WATCHERS = new ConcurrentHashMap<>();
    /** A travel order's renewal (the runner drops an order after 3 min). */
    static final long ORDER_EVERY_MS = 150_000;
    static final long TICK_MS = 3_000;

    private PalladiumStage() {
    }

    static Path file(String account) {
        return Path.of("local", "palladium-stage-" + account.replaceAll("[^\\w.-]", "_") + ".json");
    }

    static synchronized State state(String account) {
        return STATES.computeIfAbsent(account, a -> {
            try {
                Path f = file(a);
                if (Files.exists(f)) {
                    var n = orbit.config.Json.MAPPER.readTree(f.toFile());
                    return new State(Phase.valueOf(n.path("phase").asText("NONE")), n.path("collect").asInt(),
                            n.path("sell").asInt(), n.path("sellShip").asText(""), n.path("energy").asDouble(),
                            n.path("seen").asDouble());
                }
            } catch (IOException | RuntimeException e) {
                LOG.warn("palladium: stage state not read ({}) — from the start", e.getMessage());
            }
            return new State(Phase.NONE, 0, 0, "", 0, 0);
        });
    }

    private static synchronized void save(String account, State s) {
        STATES.put(account, s);
        try {
            ObjectNode n = orbit.config.Json.MAPPER.createObjectNode();
            n.put("phase", s.phase().name());
            n.put("collect", s.collect());
            n.put("sell", s.sell());
            n.put("sellShip", s.sellShip());
            n.put("energy", s.energy());
            n.put("seen", s.seen());
            Files.createDirectories(file(account).toAbsolutePath().getParent());
            orbit.config.Json.MAPPER.writerWithDefaultPrettyPrinter().writeValue(file(account).toFile(), n);
        } catch (IOException e) {
            LOG.warn("palladium: stage state not saved ({})", e.getMessage());
        }
    }

    public static Phase phase(String account) {
        return state(account).phase();
    }

    /** The stage has the account now: no ship change to the «best» ship, no config chosen by the strategist. */
    public static boolean holds(String account) {
        Phase p = phase(account);
        return p != Phase.NONE && p != Phase.DONE;
    }

    /**
     * Begins the stage: the pair written to the account's settings, the travel to 5-2's station started.
     */
    static void start(String account, int collect, int sell, String sellShip, WorldFeed feed, IntConsumer requestShip,
                      Consumer<String> switchConfig) {
        if (holds(account) || phase(account) == Phase.DONE) {
            return;
        }
        LOG.info("palladium: all ready — stage begins: main ship to station 5-2, then SSD Vengeance (hangar {}),"
                + " then SSD Nostromo (hangar {})", sell, collect);
        writePair(account, collect, sell);
        save(account, new State(Phase.TRAVEL, collect, sell, sellShip, 0, 0));
        resume(account, feed, requestShip, switchConfig);
    }

    /**
     * The stage set by the account itself, each round before anything else (docs/LEVELING.md «Palladium: wanted or not»):
     * not wanted — a stage not begun is marked passed (an account moved here or a lost file is never sent to 5-2 again);
     * wanted again after it was passed (keys spent on other than Prometheus) — back to not begun, the round starts it when
     * all is ready; wanted, not begun, and the account already flies the Nostromo while a better ship and the Vengeance
     * stand in its hangars — the stage was running on a file this computer does not have: it runs on. A stage under way
     * is ended by {@link #count}. {@code wanted} null (not known yet) changes nothing.
     *
     * @param onStageShip the account flies the Nostromo with a better main ship and the Vengeance owned
     */
    static void settle(String account, Boolean wanted, boolean onStageShip, int collect, int sell, String sellShip,
                       String why, Consumer<String> switchConfig) {
        if (wanted == null) {
            return;
        }
        State s = state(account);
        if (s.phase() == Phase.DONE && wanted) {
            LOG.info("palladium: {} — stage wanted again", why);
            save(account, new State(Phase.NONE, s.collect(), s.sell(), s.sellShip(), 0, 0));
        } else if (s.phase() == Phase.NONE && !wanted) {
            LOG.info("palladium: {} — stage passed already, not starting it", why);
            save(account, new State(Phase.DONE, s.collect(), s.sell(), s.sellShip(), 0, 0));
        } else if (s.phase() == Phase.NONE && onStageShip) {
            PalladiumKit.Kit kit = PalladiumKit.bundled();
            LOG.info("palladium: {}, on Nostromo — stage running, config «{}»", why, kit.config());
            writePair(account, collect, sell);
            save(account, new State(Phase.RUN, collect, sell, sellShip, 0, 0));
            switchConfig.accept(kit.config());
        }
    }

    /** The collect and sell hangars in the account's settings: the palladium module and every login read them there. */
    static void writePair(String account, int collect, int sell) {
        try {
            var file = orbit.config.AccountSettings.DEFAULT_FILE;
            var all = orbit.config.AccountSettings.load(file);
            var entry = all.account(account);
            all.with(account, entry.withPalladium(new orbit.config.AccountSettings.PalladiumShips(collect, sell))).save(file);
        } catch (IOException | RuntimeException e) {
            LOG.warn("palladium: cannot save the hangar pair to account settings ({})", e.getMessage());
        }
    }

    /** The watcher of the travel and the switches (again after a restart of the program, from the saved phase). */
    static void resume(String account, WorldFeed feed, IntConsumer requestShip, Consumer<String> switchConfig) {
        Phase p = phase(account);
        if (p != Phase.TRAVEL && p != Phase.SWITCH_SELL && p != Phase.SWITCH_COLLECT) {
            return;
        }
        Thread running = WATCHERS.get(account);
        if (running != null && running.isAlive()) {
            return;
        }
        Map<String, String> ctx = org.slf4j.MDC.getCopyOfContextMap();
        Thread t = Thread.ofPlatform().daemon().name("palladium-" + account).start(() -> {
            if (ctx != null) {
                org.slf4j.MDC.setContextMap(ctx);
            }
            watch(account, feed, requestShip, switchConfig);
        });
        WATCHERS.put(account, t);
    }

    private static void watch(String account, WorldFeed feed, IntConsumer requestShip, Consumer<String> switchConfig) {
        PalladiumKit.Kit kit = PalladiumKit.bundled();
        long orderAt = 0;
        long phaseAt = System.currentTimeMillis();
        Phase was = null;
        try {
            while (true) {
                State s = state(account);
                if (s.phase() != was) {
                    was = s.phase();
                    phaseAt = System.currentTimeMillis();
                    orderAt = 0;
                }
                if (s.phase() != Phase.TRAVEL && s.phase() != Phase.SWITCH_SELL && s.phase() != Phase.SWITCH_COLLECT) {
                    return;
                }
                Thread.sleep(TICK_MS);
                BotRunner runner = feed.runner();
                WorldSnapshot w = feed.snapshot();
                if (runner == null || w == null || w.hero() == null || w.hero().id() == 0) {
                    continue; // logging in, or between the logout and the login of a switch
                }
                WorldSnapshot.Hero h = w.hero();
                long now = System.currentTimeMillis();
                switch (s.phase()) {
                    case TRAVEL -> {
                        // paused on the way: the module would take the ship back between two orders (the orders, the
                        // flight from enemies and the repair go on — BotRunner runs them before the pause)
                        if (!runner.paused()) {
                            runner.setPaused(true);
                        }
                        if (h.mapId() != kit.sellMap()) {
                            if (now - orderAt > ORDER_EVERY_MS) {
                                orderAt = now;
                                LOG.info("palladium: flying to 5-2 (now map {})", h.mapId());
                                runner.order(BotRunner.Order.jump(kit.sellMap()));
                            }
                        } else if (h.beacon() != null && h.beacon().inStation()) {
                            LOG.info("palladium: at station 5-2 — pause, SSD (warp) Vengeance (hangar {})", s.sell());
                            runner.setPaused(true);
                            if (warp(account, feed, s.sell(), s.sellShip())) {
                                save(account, new State(Phase.SWITCH_SELL, s.collect(), s.sell(), s.sellShip(), s.energy(), s.seen()));
                            }
                        } else {
                            var base = orbit.bot.run.SafePlaces.bases(w).stream()
                                    .min(java.util.Comparator.comparingDouble(b -> b.distance(h))).orElse(null);
                            if (base != null && now - orderAt > 30_000) {
                                orderAt = now;
                                LOG.info("palladium: on 5-2 — to station {}/{}", base.x() / 100, base.y() / 100);
                                runner.order(BotRunner.Order.move(base.x(), base.y()));
                            }
                        }
                    }
                    case SWITCH_SELL -> {
                        // the warp done: the Vengeance is the ship now, in 5-2's station; the Nostromo warped the same way
                        if (h.shipType().equals(s.sellShip())) {
                            if (h.mapId() != kit.sellMap()) {
                                LOG.warn("palladium: Vengeance not on 5-2 (map {}) — the palladium module will take it to the trader itself",
                                        h.mapId());
                            }
                            runner.setPaused(true);
                            if (warp(account, feed, s.collect(), kit.ship())) {
                                save(account, new State(Phase.SWITCH_COLLECT, s.collect(), s.sell(), s.sellShip(), s.energy(), s.seen()));
                            }
                        } else if (now - phaseAt > 5 * 60_000L) {
                            LOG.warn("palladium: Vengeance did not become the ship in 5 min — back to the station and SSD");
                            save(account, new State(Phase.TRAVEL, s.collect(), s.sell(), s.sellShip(), s.energy(), s.seen()));
                        }
                    }
                    case SWITCH_COLLECT -> {
                        if (h.shipType().equals(kit.ship())) {
                            LOG.info("palladium: on Nostromo — config «{}», palladium collection", kit.config());
                            switchConfig.accept(kit.config());
                            runner.setPaused(false);
                            save(account, new State(Phase.RUN, s.collect(), s.sell(), s.sellShip(), s.energy(), s.seen()));
                        } else if (now - phaseAt > 5 * 60_000L) {
                            LOG.warn("palladium: Nostromo did not become the ship in 5 min — SSD again");
                            save(account, new State(Phase.SWITCH_SELL, s.collect(), s.sell(), s.sellShip(), s.energy(), s.seen()));
                        }
                    }
                    default -> {
                        return;
                    }
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (RuntimeException e) {
            LOG.warn("palladium: ship change watch failed ({}) — will continue from the next round", e.toString());
        }
    }

    /** The warp's answers waited for this long. */
    static final long WARP_WAIT_MS = 15_000;

    /**
     * The game's ship warp (docs/LEVELING.md PD6, the client's {@code WarpWindowMediator}): the window asked for as the
     * features menu does ({@code UIButtonTriggerRequest{itemId "ship_warp"}}), the server's {@code ShipWarpWindowCommand}
     * lists the favourite ships with their price (none by a space station), then {@code ShipWarpRequest{shipId}} — answered
     * by {@code ShipWarpCompletedCommand} or {@code ShipWarpNotAllowedCommand}. True when the server said done.
     */
    static boolean warp(String account, WorldFeed feed, int hangarId, String shipType) throws InterruptedException {
        orbit.game.GameConnection conn = HandPlay.connection(account);
        if (conn == null) {
            return false;
        }
        long from = feed.journal().since(0).stream().mapToLong(PacketJournal.Entry::seq).max().orElse(0);
        orbit.protocol.gen.UIButtonTriggerRequest open = new orbit.protocol.gen.UIButtonTriggerRequest();
        open.itemId = "ship_warp";
        conn.send(open);
        orbit.protocol.gen.ShipWarpWindowCommand window = await(feed, from, orbit.protocol.gen.ShipWarpWindowCommand.class);
        if (window == null) {
            LOG.warn("palladium: SSD window did not arrive — will retry");
            return false;
        }
        orbit.protocol.gen.ShipWarpModule ship = window.ships.stream()
                .filter(m -> m.hangarId == hangarId || shipType.equals(m.typeId)).findFirst().orElse(null);
        if (ship == null) {
            LOG.warn("palladium: SSD window has no {} (hangar {}) — not in favorites? In the window: {}", shipType, hangarId,
                    window.ships.stream().map(m -> m.typeId + " hangar " + m.hangarId).toList());
            return false;
        }
        if (!window.isNearSpacestation && ship.uridiumPrice > 0) {
            LOG.warn("palladium: SSD {} not free ({} uridium) — station not near, approaching", shipType, ship.uridiumPrice);
            return false;
        }
        Thread.sleep(800 + (long) (Math.random() * 1200));
        long sent = feed.journal().since(0).stream().mapToLong(PacketJournal.Entry::seq).max().orElse(0);
        orbit.protocol.gen.ShipWarpRequest go = new orbit.protocol.gen.ShipWarpRequest();
        go.shipId = ship.shipId;
        conn.send(go);
        LOG.info("palladium: SSD {} (hangar {}, standing on map {}, price {} uridium)", shipType, ship.hangarId, ship.mapId,
                ship.uridiumPrice);
        long until = System.currentTimeMillis() + WARP_WAIT_MS;
        while (System.currentTimeMillis() < until) {
            for (PacketJournal.Entry e : feed.journal().since(sent)) {
                if (e.packet() instanceof orbit.protocol.gen.ShipWarpCompletedCommand c) {
                    LOG.info("palladium: SSD ready — ship {}", c.currentShipLootId);
                    return true;
                }
                if (e.packet() instanceof orbit.protocol.gen.ShipWarpNotAllowedCommand
                        || e.packet() instanceof orbit.protocol.gen.ShipWarpCanceledCommand) {
                    LOG.warn("palladium: SSD {} — server refused ({})", shipType, e.name());
                    return false;
                }
            }
            Thread.sleep(300);
        }
        LOG.warn("palladium: SSD {} — no answer for {} s", shipType, WARP_WAIT_MS / 1000);
        return false;
    }

    private static <T> T await(WorldFeed feed, long after, Class<T> kind) throws InterruptedException {
        long until = System.currentTimeMillis() + WARP_WAIT_MS;
        while (System.currentTimeMillis() < until) {
            for (PacketJournal.Entry e : feed.journal().since(after)) {
                if (kind.isInstance(e.packet())) {
                    return kind.cast(e.packet());
                }
            }
            Thread.sleep(300);
        }
        return null;
    }

    /** The green booty keys' code in the server's counters ({@code 0|A|BK|n}). */
    static final String GREEN_KEYS = "BK";

    /**
     * The stage's count, each round in RUN: the extra energy the session got since the last look added up (15 palladium
     * = 1 at 5-2's trader) — for the log; the stage ends when the account holds the kit's green keys (the server's own
     * count, 50 for a Sunday Zeta; the bot opens no chests that take them) — {@code wanted} false, the account's own rule
     * ({@link PalladiumKit#wanted}) — or, with no keys target, at the energy target. Never inside a gate: the Sunday Zeta
     * is finished first.
     */
    static void count(String account, WorldFeed feed, Boolean wanted) {
        State s = state(account);
        if (s.phase() != Phase.RUN) {
            return;
        }
        WorldSnapshot w = feed.snapshot();
        double total = w == null || w.rewards() == null ? 0 : w.rewards().items().getOrDefault("extra_energy", 0.0);
        double gained = total >= s.seen() ? total - s.seen() : total; // a new world (restart) counts from 0
        double energy = s.energy() + gained;
        PalladiumKit.Kit kit = PalladiumKit.bundled();
        Integer keys = w == null || w.inventory() == null ? null : w.inventory().bootyKeys().get(GREEN_KEYS);
        boolean inGate = w != null && w.hero() != null && orbit.config.GateCatalog.instanced(w.hero().mapId());
        boolean done = !inGate && (kit.keysTarget() > 0 ? Boolean.FALSE.equals(wanted)
                : over(0, keys, kit.energyTarget(), energy));
        save(account, new State(done ? Phase.DONE : Phase.RUN, s.collect(), s.sell(), s.sellShip(), energy, total));
        LOG.info("palladium: green keys {} of {}; extra energy per stage {} of {} (≈ {} palladium){}",
                keys == null ? "?" : keys, kit.keysTarget(), Math.round(energy), kit.energyTarget(), Math.round(energy * 15),
                done ? " — stage over" : "");
    }

    /** The stage's end: the keys target when there is one (unknown keys — not yet), else the energy target. */
    static boolean over(long keysTarget, Integer keys, long energyTarget, double energy) {
        if (keysTarget > 0) {
            return keys != null && keys >= keysTarget;
        }
        return energyTarget > 0 && energy >= energyTarget;
    }
}
