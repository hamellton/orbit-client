package orbit.bot.run;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import orbit.config.BotConfig;
import orbit.protocol.gen.HarvestRequest;
import org.junit.jupiter.api.Test;

class OffendersTest {

    // live 2026-11-12 on int1 (5-3): one player killed the palladium ship five times in nine minutes
    private static BotConfig config(boolean avoid) {
        return BotConfig.empty().withModule(BotConfig.Module.PALLADIUM)
                .withGeneral(new BotConfig.General(93, null, null, null, false, false, 300, false, false))
                .withCollect(new BotConfig.Collect(java.util.Map.of("ore_8", new BotConfig.BoxRule(true, 800, 0)), 400, false, true))
                .withFlee(new BotConfig.Flee(BotConfig.FleeMode.OFF, null, null, 2_000, 60, true, 90, avoid, 2_500));
    }

    private static void player(Sim sim, int id, String name, int x, int y) {
        orbit.protocol.gen.ShipCreateCommand c = new orbit.protocol.gen.ShipCreateCommand();
        c.userId = id;
        c.userName = name;
        c.factionId = 1;
        c.x = x;
        c.y = y;
        sim.world.apply(c, sim.now);
    }

    private static void ore(Sim sim, String hash, int x, int y) {
        orbit.protocol.gen.AddOreCommand ore = new orbit.protocol.gen.AddOreCommand();
        ore.hash = hash;
        ore.oreType = new orbit.protocol.gen.OreTypeModule();
        ore.oreType.typeValue = 8;
        ore.x = x;
        ore.y = y;
        sim.world.apply(ore, sim.now);
    }

    private static void shoots(Sim sim, int attacker) {
        orbit.protocol.gen.AttackLaserRunCommand run = new orbit.protocol.gen.AttackLaserRunCommand();
        run.attackerId = attacker;
        run.targetId = 1;
        sim.world.apply(run, sim.now);
    }

    private static java.util.List<String> harvested(Sim sim, int from) {
        return sim.sent.subList(from, sim.sent.size()).stream().filter(p -> p instanceof HarvestRequest)
                .map(p -> ((HarvestRequest) p).itemHash).toList();
    }

    @Test
    void aPlayerWhoShotIsAvoidedAndTheWorkGoesOnAtTheOtherSide() {
        Sim sim = new Sim(config(true), 93, 20_000, 7_000);
        player(sim, 77, "Hunter", 21_500, 7_000);
        ore(sim, "near", 22_000, 7_000);
        ore(sim, "far", 14_000, 7_000);
        BotRunner r = new BotRunner(sim.ctx, () -> false, s -> { });
        shoots(sim, 77);
        sim.run(r::tick, 1_000);
        assertTrue(r.status().startsWith("Moving away from Hunter"), r.status());
        sim.run(r::tick, 30_000);
        var h = sim.world.snapshot(sim.now).hero();
        assertTrue(Math.hypot(h.x() - 21_500, h.y() - 7_000) > 2_500, "out of his circle: " + h.x() + "/" + h.y());
        assertEquals(java.util.Set.of("far"), new java.util.HashSet<>(harvested(sim, 0)), "the ore by him is left, the far one is taken");
    }

    @Test
    void theStraightWayBacksOutAwayFromThePlayerAndSlidesAlongTheEdge() {
        // the module's «straight away from him» (off by default): the ship near the west edge, he comes from the east
        Sim sim = new Sim(config(true), 93, 1_200, 7_000);
        player(sim, 77, "Hunter", 2_000, 7_000);
        shoots(sim, 77);
        Offenders o = new Offenders(sim.ctx);
        o.observe(sim.world.snapshot(sim.now));
        assertEquals("Hunter", o.escape(sim.world.snapshot(sim.now), null, true, true));
        var d = sim.ctx.nav().destination();
        assertTrue(d.x() >= orbit.bot.mod.BehemothModule.EDGE_KEEP, "not into the edge: " + d.x() + "/" + d.y());
        assertTrue(Math.hypot(d.x() - 2_000, d.y() - 7_000) >= 2_500, "out of his circle: " + d.x() + "/" + d.y());
    }

    @Test
    void throughTheCirclesAPlayersCircleIsNoReasonToMove() {
        // the module's «to the targets through the offenders' circles» while a target is fought: players' circles off
        Sim sim = new Sim(config(true), 93, 20_000, 7_000);
        player(sim, 77, "Hunter", 21_000, 7_000);
        shoots(sim, 77);
        Offenders o = new Offenders(sim.ctx);
        o.observe(sim.world.snapshot(sim.now));
        assertEquals(1, o.circles().size(), "his circle is there");
        assertEquals(0, o.circles(false).size(), "but not among the stations' circles");
        assertEquals(null, o.escape(sim.world.snapshot(sim.now), null, false, false), "no moving away");
        assertEquals("Hunter", o.escape(sim.world.snapshot(sim.now), null, true, false), "the usual way: away from him");
    }

    private static BotConfig.Flee through(boolean on) {
        return new BotConfig.Flee(BotConfig.FleeMode.OFF, null, null, 2_000, 60, true, 90, true, 2_500, null, null,
                on ? Boolean.TRUE : null, null);
    }

    private static BotConfig invokeNearAnOffender(boolean through) {
        return BotConfig.empty().withModule(BotConfig.Module.KILL_COLLECT)
                .withLoot(new BotConfig.Loot("ammunition_laser_lcb-10", null, 0, 0, null, true, 0, null, false, false, null))
                .withNpcs(java.util.Map.of("-=[ Invoke ]=-", new BotConfig.NpcRule(500, -95, true, java.util.Set.of(),
                        java.util.Set.of(), null)))
                .withFlee(through(through));
    }

    @Test
    void throughTheOffendersCirclesThePalladiumTakesTheOreByHimAndIsNotPushedOut() {
        // the Safety switch works in every module: the palladium's ore in his circle is taken, the ship stays for it
        // (the ship starts out of his circle: in it with nothing to do there it is still moved out, as before)
        for (boolean on : new boolean[] {false, true}) {
            Sim sim = new Sim(config(true).withFlee(through(on)), 93, 17_500, 7_000);
            player(sim, 77, "Hunter", 21_500, 7_000);
            ore(sim, "near", 20_600, 7_000);
            BotRunner r = new BotRunner(sim.ctx, () -> false, s -> { });
            shoots(sim, 77);
            sim.run(r::tick, 20_000);
            assertEquals(on, harvested(sim, 0).contains("near"), on ? "the ore by him is taken" : "left by him, as before");
        }
    }

    private static boolean selected(Sim sim, int id) {
        return sim.sent.stream().anyMatch(p -> p instanceof orbit.protocol.gen.ShipSelectRequest s && s.targetId == id);
    }

    @Test
    void throughTheOffendersCirclesTheInvokeInHisCircleIsTaken() {
        // «to the targets through the offenders' circles» (Safety, off by default): the invoke by him is still flown to
        for (boolean through : new boolean[] {false, true}) {
            // the ship nearer to the invoke than he is (else he «gets there first»), out of his circle; the invoke in it
            Sim sim = new Sim(invokeNearAnOffender(through), 1, 8_600, 6_000);
            sim.lasers("ammunition_laser_lcb-10");
            player(sim, 77, "Hunter", 12_000, 6_000);
            sim.npc(7, "-=[ Invoke ]=-", 10_000, 6_000);
            BotRunner r = new BotRunner(sim.ctx, () -> false, s -> { });
            shoots(sim, 77);
            sim.run(r::tick, 20_000);
            assertEquals(through, selected(sim, 7), through ? "taken through his circle" : "left in his circle, as before");
        }
    }

    @Test
    void inSightOnlyAPlayerGoneLeavesNoCircleWhereHeWas() {
        // the module's «only the offenders in sight» (off by default): as at the behemoth's wait point
        for (boolean inSight : new boolean[] {false, true}) {
            Sim sim = new Sim(config(true), 93, 20_000, 7_000);
            player(sim, 77, "Hunter", 21_000, 7_000);
            shoots(sim, 77);
            Offenders o = new Offenders(sim.ctx);
            o.setInSightOnly(() -> inSight);
            o.observe(sim.world.snapshot(sim.now));
            assertEquals(1, o.circles().size(), "in sight: his circle");
            orbit.protocol.gen.ShipRemoveCommand gone = new orbit.protocol.gen.ShipRemoveCommand();
            gone.userId = 77;
            sim.world.apply(gone, sim.now);
            sim.now += 1_000 * Sim.MS;
            o.observe(sim.world.snapshot(sim.now));
            assertEquals(inSight ? 0 : 1, o.circles().size(),
                    inSight ? "out of sight: no circle any more" : "the usual way: his circle stays 20 s where he was");
            assertEquals(inSight ? null : "Hunter", o.inside(sim.world.snapshot(sim.now).hero()));
        }
    }

    @Test
    void withoutTheTickNothingChanges() {
        Sim sim = new Sim(config(false), 93, 20_000, 7_000);
        player(sim, 77, "Hunter", 21_500, 7_000);
        ore(sim, "near", 20_600, 7_000);
        BotRunner r = new BotRunner(sim.ctx, () -> false, s -> { });
        shoots(sim, 77);
        sim.run(r::tick, 8_000);
        assertFalse(r.status().startsWith("Moving away"), r.status());
        assertTrue(harvested(sim, 0).contains("near"), "works by him as before");
    }

    @Test
    void theKillerIsRememberedAfterTheRevive() {
        Sim sim = new Sim(config(true), 93, 20_000, 7_000);
        player(sim, 78, "-ҜΞŁŁΞЯ-", 23_000, 7_000);
        BotRunner r = new BotRunner(sim.ctx, () -> false, s -> { });
        r.tick();
        orbit.protocol.gen.KillScreenPostCommand k = new orbit.protocol.gen.KillScreenPostCommand();
        k.killerName = "-ҜΞŁŁΞЯ-";
        sim.world.apply(k, sim.now);
        r.tick();
        // back in game, he shows up again with another id after a relog: known by name
        orbit.protocol.gen.ShipInitializationCommand si = new orbit.protocol.gen.ShipInitializationCommand();
        si.userId = 1;
        si.mapId = 93;
        si.factionId = 3;
        si.x = 20_000;
        si.y = 7_000;
        si.speed = 400;
        si.hitPoints = 100_000;
        si.hitMax = 100_000;
        sim.world.apply(si, sim.now);
        player(sim, 99, "-ҜΞŁŁΞЯ-", 21_000, 7_000);
        Offenders o = new Offenders(sim.ctx);
        o.observe(sim.world.snapshot(sim.now)); // a fresh memory does not know him…
        assertEquals(0, o.circles().size());
        sim.run(r::tick, 500); // …the runner's does
        assertTrue(r.status().startsWith("Moving away from -ҜΞŁŁΞЯ-") || sim.ctx.nav().inDanger(21_000, 7_000), r.status());
    }

    @Test
    void aShipChangeKeepsWhoAttackedAndTheDeaths() {
        Sim sim = new Sim(config(true), 93, 20_000, 7_000);
        player(sim, 77, "Hunter", 26_000, 7_000);
        BotRunner first = new BotRunner(sim.ctx, () -> false, s -> { });
        shoots(sim, 77);
        first.tick();
        // the next login on the other ship: a new runner going on with the session
        Sim next = new Sim(config(true), 93, 20_000, 7_000);
        BotRunner second = new BotRunner(next.ctx, () -> false, s -> { });
        second.carryOver(first);
        player(next, 77, "Hunter", 21_000, 7_000);
        second.tick();
        assertTrue(second.status().startsWith("Moving away from Hunter"), second.status());
        assertEquals(first.deaths(), second.deaths());
    }

    private static void station(Sim sim, int id, int faction, int x, int y) {
        station(sim, id, faction, x, y, 0);
    }

    private static void station(Sim sim, int id, int faction, int x, int y, int relation) {
        orbit.protocol.gen.AssetCreateCommand a = new orbit.protocol.gen.AssetCreateCommand();
        a.clanRelation = new orbit.protocol.gen.ClanRelationModule();
        a.clanRelation.type = (short) relation;
        a.assetId = id;
        a.type = new orbit.protocol.gen.AssetTypeModule();
        a.type.typeValue = (short) Offenders.BATTLESTATION;
        a.factionId = faction;
        a.clanId = 500;
        a.clanTag = "CBS";
        a.posX = x;
        a.posY = y;
        sim.world.apply(a, sim.now);
    }

    @Test
    void anotherCompanysBattleStationIsKeptClearOfOwnIsNot() {
        // Blacklight: the clans' stations fire at the ship (2026-11-12); avoiding players is off here
        Sim sim = new Sim(config(false), 93, 20_000, 7_000);
        station(sim, 900, 1, 21_000, 7_000);
        ore(sim, "under", 21_200, 7_000);
        ore(sim, "far", 14_000, 7_000);
        BotRunner r = new BotRunner(sim.ctx, () -> false, s -> { });
        sim.run(r::tick, 1_000);
        assertTrue(r.status().startsWith("Moving away from station [CBS]"), r.status());
        sim.run(r::tick, 30_000);
        var h = sim.world.snapshot(sim.now).hero();
        assertTrue(Math.hypot(h.x() - 21_000, h.y() - 7_000) > BotConfig.Flee.STATION_RADIUS, h.x() + "/" + h.y());
        assertEquals(java.util.Set.of("far"), new java.util.HashSet<>(harvested(sim, 0)));

        Sim own = new Sim(config(false), 93, 20_000, 7_000);
        station(own, 901, 3, 21_000, 7_000); // the ship's company
        ore(own, "under", 20_600, 7_000);
        BotRunner r2 = new BotRunner(own.ctx, () -> false, s -> { });
        own.run(r2::tick, 8_000);
        assertTrue(harvested(own, 0).contains("under"), "the own company's station is no danger");
    }

    @Test
    void onTheWayToAnotherMapAStationByThePortalIsPassed() {
        // live 2026-11-13, 4-2: the portal to 4-4 by a station of another clan, the ship went in and out of
        // its circle until a jump by hand
        var cat = orbit.world.maps.MapCatalog.bundled();
        var portal = orbit.bot.nav.Router.route(cat, 92, 10_000, 6_000, 93, 3, Integer.MAX_VALUE).getFirst();
        double away = BotConfig.Flee.STATION_RADIUS + 1_500;
        int sx = portal.x() > 10_500 ? portal.x() - (int) away : portal.x() + (int) away;
        Sim sim = new Sim(config(false), 92, sx, portal.y());
        station(sim, 900, 1, portal.x(), portal.y());
        BotRunner r = new BotRunner(sim.ctx, () -> false, s -> { });
        sim.run(r::tick, 40_000);
        var h = sim.world.snapshot(sim.now).hero();
        assertTrue(Math.hypot(h.x() - portal.x(), h.y() - portal.y()) < 600,
                "at the portal, through the station's circle: " + h.x() + "/" + h.y() + " " + r.status());
    }

    @Test
    void aBoxInsideANoAccessZoneIsNotFlownTo() {
        // live 2026-11-13 on 3-BL: a box in the wall, the ship stood at the wall 100 s
        Sim sim = new Sim(config(false), 93, 20_000, 7_000);
        orbit.protocol.gen.MapAddPOICommand poi = new orbit.protocol.gen.MapAddPOICommand();
        poi.poiId = "wall";
        poi.poiType = new orbit.protocol.gen.POITypeModule();
        poi.poiType.typeValue = (short) orbit.protocol.gen.POITypeModule.POITYPE_NO_ACCESS;
        poi.shape = (short) orbit.protocol.gen.MapAddPOICommand.SHAPETYPE_CIRCLE;
        poi.shapeCoordinates = java.util.List.of(20_000, 7_300, 200);
        poi.active = true;
        sim.world.apply(poi, sim.now);
        ore(sim, "in-wall", 20_000, 7_300);
        ore(sim, "open", 20_000, 6_800);
        BotRunner r = new BotRunner(sim.ctx, () -> false, s -> { });
        sim.run(r::tick, 8_000);
        assertEquals(java.util.List.of("open"), harvested(sim, 0).stream().distinct().toList());
    }

    @Test
    void anAlliedClansStationOfAnotherCompanyIsNoDanger() {
        // live 2026-11-13 on 3-BL: a player of an EIC clan, shown friendly to the VRU ship, was kept off
        Sim sim = new Sim(config(false), 93, 20_000, 7_000);
        station(sim, 900, 1, 21_000, 7_000, orbit.protocol.gen.ClanRelationModule.TYPE_ALLIED);
        ore(sim, "under", 20_600, 7_000);
        BotRunner r = new BotRunner(sim.ctx, () -> false, s -> { });
        sim.run(r::tick, 8_000);
        assertTrue(harvested(sim, 0).contains("under"), "an allied clan's station is no danger");
    }

    @Test
    void theWayOutStaysOutOfTheConfigsAvoidedPart() {
        // live 2026-11-16 on GE1, 5-3: away from a shooter into the avoided part, out of the palladium field
        var map = orbit.world.maps.MapCatalog.bundled().info(93);
        int res = 100;
        int edge = (int) Math.ceil(20_400.0 / map.width() * res); // from x ≈ 20 400 east: avoided
        java.util.List<String> rows = new java.util.ArrayList<>();
        for (int r = 0; r < res; r++) {
            rows.add(".".repeat(edge) + "#".repeat(res - edge));
        }
        BotConfig.Zones zones = new BotConfig.Zones(null, new BotConfig.ZoneGrid(res, rows));
        BotConfig c = config(true).withZones(java.util.Map.of(93, zones));
        Sim sim = new Sim(c, 93, 20_000, 7_000);
        player(sim, 77, "Hunter", 18_500, 7_000); // west: straight away from him is east, into the avoided part
        BotRunner r = new BotRunner(sim.ctx, () -> false, x -> { });
        shoots(sim, 77);
        sim.run(r::tick, 30_000);
        var h = sim.world.snapshot(sim.now).hero();
        assertTrue(h.x() < 20_600, "not into the avoided part: " + h.x() + "/" + h.y());
        assertTrue(Math.hypot(h.x() - 18_500, h.y() - 7_000) > 2_500, "out of his circle: " + h.x() + "/" + h.y());
    }
}
