package orbit.bot.nav;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import orbit.protocol.Packet;
import orbit.protocol.gen.JumpInitiatedCommand;
import orbit.protocol.gen.JumpRequest;
import orbit.protocol.gen.JumpgateCreateCommand;
import orbit.protocol.gen.MapAssetActionAvailableCommand;
import orbit.protocol.gen.MoveRequest;
import orbit.protocol.gen.ShipInitializationCommand;
import orbit.protocol.gen.UserSettingsCommand;
import orbit.protocol.gen.WindowSettingsModule;
import orbit.world.World;
import orbit.world.WorldSnapshot;
import orbit.world.maps.MapCatalog;
import org.junit.jupiter.api.Test;

class TravelerTest {

    private static final long MS = 1_000_000L;
    private final MapCatalog catalog = MapCatalog.bundled();

    @Test
    void routesFollowThePortalGraph() {
        List<MapCatalog.Portal> r = Router.route(catalog, 9, 18800, 12500, 12, 3);
        assertEquals(List.of("3-2", "3-4"), r.stream().map(MapCatalog.Portal::toName).toList());
        assertTrue(Router.route(catalog, 9, 0, 0, 9, 3).isEmpty(), "already there");
        List<MapCatalog.Portal> toEnemyHome = Router.route(catalog, 9, 18800, 12500, 1, 3);
        assertEquals("1-1", toEnemyHome.getLast().toName());
        assertTrue(toEnemyHome.size() >= 4);
        // 5-2's right-hand portals lead to 5-1 (live 2026-11-12; the server shows no 5-4 portals there)
        List<MapCatalog.Portal> pirates = Router.route(catalog, 92, 17000, 6000, 91, 3);
        assertEquals(1, pirates.size());
        assertEquals("5-1", pirates.getFirst().toName());
        assertTrue(Router.route(catalog, 92, 10000, 6000, 94, 3).isEmpty(), "5-4 is not reached from 5-2");
    }

    /** A small game server: portals, jump offers, jumps. */
    private final class Server {
        final World world = new World();
        final List<long[]> jumpRequests = new ArrayList<>(); // {time, distance, offeredSince}
        final Map<Integer, MapCatalog.Portal> portalById = new HashMap<>();
        final Map<Integer, Boolean> offered = new HashMap<>();
        long now;
        /** The portals let nobody through (a map closed to the pilot's level), the presses are still counted. */
        boolean refuse;
        /** The server sends no jump offers at all. */
        boolean silent;
        int level;
        long jumpAt;
        int jumpTo;
        int fromMap;

        void enterMap(int mapId, double x, double y) {
            ShipInitializationCommand si = new ShipInitializationCommand();
            si.userId = 1;
            si.mapId = mapId;
            si.factionId = 3;
            si.level = level;
            si.x = (int) x;
            si.y = (int) y;
            si.speed = 400;
            si.hitPoints = 1;
            si.hitMax = 1;
            world.apply(si, now);
            UserSettingsCommand us = new UserSettingsCommand();
            us.windowSettingsModule = new WindowSettingsModule();
            us.windowSettingsModule.minmapScale = 9;
            world.apply(us, now);
            portalById.clear();
            offered.clear();
            int id = mapId * 100;
            for (MapCatalog.Portal p : catalog.portals(mapId)) {
                JumpgateCreateCommand g = new JumpgateCreateCommand();
                g.gateId = ++id;
                g.x = p.x();
                g.y = p.y();
                g.designId = 1;
                g.isVisibleOnMinimap = true;
                world.apply(g, now);
                portalById.put(g.gateId, p);
            }
        }

        void receive(Packet p) {
            if (p instanceof MoveRequest m) {
                world.applyOutgoing(m, now);
            } else if (p instanceof JumpRequest) {
                WorldSnapshot.Hero h = world.snapshot(now).hero();
                for (Map.Entry<Integer, MapCatalog.Portal> e : portalById.entrySet()) {
                    double d = Math.hypot(e.getValue().x() - h.x(), e.getValue().y() - h.y());
                    if (d <= 500) {
                        Long since = world.snapshot(now).activatable().get(e.getKey());
                        jumpRequests.add(new long[] {now, (long) d, since == null ? -1 : now - since});
                        if (refuse) {
                            return;
                        }
                        JumpInitiatedCommand ji = new JumpInitiatedCommand();
                        ji.mapId = e.getValue().toId();
                        world.apply(ji, now);
                        jumpAt = now + 3_300 * MS;
                        jumpTo = e.getValue().toId();
                        fromMap = h.mapId();
                        return;
                    }
                }
            }
        }

        void step() {
            WorldSnapshot.Hero h = world.snapshot(now).hero();
            if (jumpTo != 0 && now >= jumpAt) {
                double[] at = Router.arrival(catalog, jumpTo, fromMap);
                int to = jumpTo;
                jumpTo = 0;
                enterMap(to, at[0], at[1]);
                return;
            }
            for (Map.Entry<Integer, MapCatalog.Portal> e : portalById.entrySet()) {
                boolean near = Math.hypot(e.getValue().x() - h.x(), e.getValue().y() - h.y()) <= 480;
                if (near != offered.getOrDefault(e.getKey(), false) && !silent) {
                    MapAssetActionAvailableCommand m = new MapAssetActionAvailableCommand();
                    m.mapAssetId = e.getKey();
                    m.activatable = near;
                    world.apply(m, now);
                    offered.put(e.getKey(), near);
                }
            }
        }
    }

    @Test
    void travelsThroughTwoPortalsLikeAPlayer() {
        Server server = new Server();
        server.enterMap(9, 18800, 12500);
        Navigator nav = new Navigator(() -> server.world.snapshot(server.now), server::receive, catalog, new Random(3),
                () -> server.now);
        Traveler t = new Traveler(() -> server.world.snapshot(server.now), server::receive, nav, catalog, new Random(5),
                () -> server.now);
        t.travel(12, 10000, 6000);
        for (long ms = 0; ms < 300_000 && t.state() == Traveler.State.TRAVELLING; ms += 100) {
            server.step();
            t.tick();
            server.now += 100 * MS;
        }
        assertEquals(Traveler.State.ARRIVED, t.state(), t.failure());
        WorldSnapshot.Hero h = server.world.snapshot(server.now).hero();
        assertEquals(12, h.mapId());
        assertTrue(Math.hypot(h.x() - 10000, h.y() - 6000) < 120, "at the point: " + h.x() + "," + h.y());
        assertEquals(2, server.jumpRequests.size(), "one press per portal");
        for (long[] j : server.jumpRequests) {
            assertTrue(j[1] <= Traveler.JUMP_RANGE + 1, "pressed close to the portal: " + j[1]);
            assertTrue(j[2] >= Traveler.PRESS_MIN_MS * MS, "after the server offered the jump, like a reaction");
        }
    }

    /**
     * A relogin with the ship already on the portal: the server offers a portal on the way into its range only, so no
     * offer comes (live 2026-12-10: over an hour on 2-8's portal to 2-7). Out of the range and in again, it is offered.
     */
    @Test
    void aPortalNotOfferedAfterAReloginIsEnteredAgain() {
        Server server = new Server();
        server.enterMap(24, 18500, 11500); // on 2-8's portal to 2-7
        server.portalById.keySet().forEach(id -> server.offered.put(id, true)); // the server counts it offered already
        Navigator nav = new Navigator(() -> server.world.snapshot(server.now), server::receive, catalog, new Random(3),
                () -> server.now);
        Traveler t = new Traveler(() -> server.world.snapshot(server.now), server::receive, nav, catalog, new Random(5),
                () -> server.now);
        t.travel(23, Double.NaN, Double.NaN);
        for (long ms = 0; ms < 120_000 && t.state() == Traveler.State.TRAVELLING; ms += 100) {
            server.step();
            t.tick();
            server.now += 100 * MS;
        }
        assertEquals(Traveler.State.ARRIVED, t.state(), t.failure());
        assertEquals(23, server.world.snapshot(server.now).hero().mapId());
        assertEquals(1, server.jumpRequests.size(), "pressed once, after the offer");
        assertTrue(server.jumpRequests.getFirst()[2] >= 0, "pressed on the offer");
    }

    /**
     * A server that never offers the portal: out and in again and again, never a press without the offer (a blind press
     * jumps through whatever portal the server has the ship at).
     */
    @Test
    void aPortalNeverOfferedIsNeverPressedBlind() {
        Server server = new Server();
        server.silent = true;
        server.enterMap(24, 18500, 11500);
        Navigator nav = new Navigator(() -> server.world.snapshot(server.now), server::receive, catalog, new Random(3),
                () -> server.now);
        Traveler t = new Traveler(() -> server.world.snapshot(server.now), server::receive, nav, catalog, new Random(5),
                () -> server.now);
        t.travel(23, Double.NaN, Double.NaN);
        for (long ms = 0; ms < 180_000 && t.state() == Traveler.State.TRAVELLING; ms += 100) {
            server.step();
            t.tick();
            server.now += 100 * MS;
        }
        assertEquals(Traveler.State.TRAVELLING, t.state());
        assertEquals(24, server.world.snapshot(server.now).hero().mapId());
        assertTrue(server.jumpRequests.isEmpty(), "no press without the offer");
        assertTrue(t.unofferedStepOuts() >= 3, "out and in again: " + t.unofferedStepOuts());
    }

    @Test
    void aPortalNeverOfferedBringsANewLogin() {
        Server server = new Server();
        server.silent = true;
        server.enterMap(24, 18500, 11500);
        Navigator nav = new Navigator(() -> server.world.snapshot(server.now), server::receive, catalog, new Random(3),
                () -> server.now);
        Traveler t = new Traveler(() -> server.world.snapshot(server.now), server::receive, nav, catalog, new Random(5),
                () -> server.now);
        java.util.concurrent.atomic.AtomicInteger logins = new java.util.concurrent.atomic.AtomicInteger();
        t.setRefresh(logins::incrementAndGet);
        t.travel(23, Double.NaN, Double.NaN);
        long asked = -1;
        for (long ms = 0; ms < 300_000 && logins.get() == 0; ms += 100) {
            server.step();
            t.tick();
            server.now += 100 * MS;
            asked = ms;
        }
        assertEquals(1, logins.get(), "a new login asked");
        assertTrue(asked > 45_000 && asked < 180_000, "after the times out and in: " + asked);
        assertTrue(server.jumpRequests.isEmpty(), "no press without the offer");
        assertEquals(Traveler.State.TRAVELLING, t.state(), "the travel goes on after the login");
    }

    @Test
    void aStepOutOfACornerPortalLeavesItsRange() {
        MapCatalog.MapInfo m28 = catalog.info(24);
        double[] out = Traveler.stepOut(20800, 12900, 20900, 13000, m28); // the way through the ship ends at the edge
        assertTrue(Math.hypot(out[0] - 20900, out[1] - 13000) >= Traveler.JUMP_RANGE + Traveler.STEP_OUT * 0.8,
                out[0] + "," + out[1]);
    }

    @Test
    void pressesBrokenByLostConnectionsSayNothingOfTheMap() {
        // live 2026-12-09: the server dropped the connection every few presses; 4 + 4 + 4 presses made a false «closed»
        Server server = new Server();
        server.refuse = true;
        server.level = 16;
        server.enterMap(9, 18800, 12500);
        Navigator nav = new Navigator(() -> server.world.snapshot(server.now), server::receive, catalog, new Random(3),
                () -> server.now);
        Traveler t = new Traveler(() -> server.world.snapshot(server.now), server::receive, nav, catalog, new Random(5),
                () -> server.now);
        t.setClosedMaps(() -> true);
        t.travel(12, Double.NaN, Double.NaN);
        int seen = 0;
        for (long ms = 0; ms < 600_000 && t.state() == Traveler.State.TRAVELLING && server.jumpRequests.size() < 30; ms += 100) {
            server.step();
            t.tick();
            server.now += 100 * MS;
            if (server.jumpRequests.size() >= seen + 4) {
                seen = server.jumpRequests.size();
                t.connectionLost(); // the connection broke after every 4 presses
            }
        }
        assertEquals(Traveler.State.TRAVELLING, t.state(), "no verdict while the connection keeps breaking: " + t.failure());
        assertTrue(server.jumpRequests.size() >= Traveler.REFUSED_PRESSES, "it kept trying past 12 presses in all");
        int shut = Router.route(catalog, 9, 18800, 12500, 12, 3).getFirst().toId();
        assertTrue(!t.closed(shut, 16), "nothing remembered as closed");
    }

    @Test
    void aPortalThatLetsNobodyThroughIsGivenUpAndRemembered() {
        Server server = new Server();
        server.refuse = true;
        server.level = 1;
        server.enterMap(9, 18800, 12500);
        Navigator nav = new Navigator(() -> server.world.snapshot(server.now), server::receive, catalog, new Random(3),
                () -> server.now);
        Traveler t = new Traveler(() -> server.world.snapshot(server.now), server::receive, nav, catalog, new Random(5),
                () -> server.now);
        t.setClosedMaps(() -> true);
        t.travel(12, Double.NaN, Double.NaN);
        for (long ms = 0; ms < 600_000 && t.state() == Traveler.State.TRAVELLING; ms += 100) {
            server.step();
            t.tick();
            server.now += 100 * MS;
        }
        assertEquals(Traveler.State.FAILED, t.state());
        assertEquals(Traveler.REFUSED_PRESSES, server.jumpRequests.size(), "gave up after the refused presses: " + t.failure());
        int shut = catalog.portals(9).stream().filter(p -> Router.route(catalog, 9, 18800, 12500, 12, 3).getFirst().toId() == p.toId())
                .findFirst().orElseThrow().toId();
        assertTrue(t.closed(shut, 1), "remembered as closed to level 1");
        assertTrue(!t.closed(shut, 2), "a higher level tries again");
        Traveler other = new Traveler(() -> server.world.snapshot(server.now), server::receive, nav, catalog, new Random(6),
                () -> server.now);
        assertTrue(!other.closed(shut, 1), "another account's traveler keeps its own verdicts (live 2026-12-09)");
        t.travel(12, Double.NaN, Double.NaN);
        for (int i = 0; i < 40 && t.state() == Traveler.State.TRAVELLING; i++) {
            server.step();
            t.tick();
            server.now += 100 * MS;
        }
        assertEquals(Traveler.State.FAILED, t.state(), "known closed: no more presses");
        assertEquals(Traveler.REFUSED_PRESSES, server.jumpRequests.size());
    }

    @Test
    void outsideTheLevelingModeItKeepsPressingAsBefore() {
        Server server = new Server();
        server.refuse = true;
        server.level = 1;
        server.enterMap(9, 18800, 12500);
        Navigator nav = new Navigator(() -> server.world.snapshot(server.now), server::receive, catalog, new Random(3),
                () -> server.now);
        Traveler t = new Traveler(() -> server.world.snapshot(server.now), server::receive, nav, catalog, new Random(5),
                () -> server.now);
        t.travel(12, Double.NaN, Double.NaN);
        for (long ms = 0; ms < 300_000; ms += 100) {
            server.step();
            t.tick();
            server.now += 100 * MS;
        }
        assertEquals(Traveler.State.TRAVELLING, t.state(), "not a leveling config: no closed-map verdict, it keeps trying");
        assertTrue(server.jumpRequests.size() > Traveler.REFUSED_PRESSES);
    }

    @Test
    void unreachableMapFails() {
        Server server = new Server();
        server.enterMap(9, 18800, 12500);
        Navigator nav = new Navigator(() -> server.world.snapshot(server.now), server::receive, catalog, new Random(3),
                () -> server.now);
        Traveler t = new Traveler(() -> server.world.snapshot(server.now), server::receive, nav, catalog, new Random(5),
                () -> server.now);
        t.travel(51, Double.NaN, Double.NaN); // a galaxy gate: not in the portal graph
        for (int i = 0; i < 30 && t.state() == Traveler.State.TRAVELLING; i++) {
            t.tick();
            server.now += 100 * MS;
        }
        assertEquals(Traveler.State.FAILED, t.state());
    }

    @org.junit.jupiter.api.Test
    void theOwnBlacklightMapOpensAtSeventeenTheOthersAtTwentyFour() {
        // official «Blacklight FAQ» 2018: level 17 for the own company's BL map, 24 for the enemies'
        orbit.world.maps.MapCatalog maps = orbit.world.maps.MapCatalog.bundled();
        // EIC (2) on 2-8: 2-BL is its own
        org.junit.jupiter.api.Assertions.assertFalse(Router.route(maps, 24, 5_000, 5_000, 307, 2, 17).isEmpty());
        org.junit.jupiter.api.Assertions.assertTrue(Router.route(maps, 24, 5_000, 5_000, 307, 2, 16).isEmpty());
        org.junit.jupiter.api.Assertions.assertTrue(Router.route(maps, 24, 5_000, 5_000, 306, 2, 20).isEmpty(), "1-BL is MMO's");
        org.junit.jupiter.api.Assertions.assertFalse(Router.route(maps, 24, 5_000, 5_000, 306, 2, 24).isEmpty());
    }
}
