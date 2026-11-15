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
        assertTrue(r.status().startsWith("Ухожу от Hunter"), r.status());
        sim.run(r::tick, 30_000);
        var h = sim.world.snapshot(sim.now).hero();
        assertTrue(Math.hypot(h.x() - 21_500, h.y() - 7_000) > 2_500, "out of his circle: " + h.x() + "/" + h.y());
        assertEquals(java.util.Set.of("far"), new java.util.HashSet<>(harvested(sim, 0)), "the ore by him is left, the far one is taken");
    }

    @Test
    void withoutTheTickNothingChanges() {
        Sim sim = new Sim(config(false), 93, 20_000, 7_000);
        player(sim, 77, "Hunter", 21_500, 7_000);
        ore(sim, "near", 20_600, 7_000);
        BotRunner r = new BotRunner(sim.ctx, () -> false, s -> { });
        shoots(sim, 77);
        sim.run(r::tick, 8_000);
        assertFalse(r.status().startsWith("Ухожу"), r.status());
        assertTrue(harvested(sim, 0).contains("near"), "works by him as before");
    }

    @Test
    void theKillerIsRememberedAfterTheRevive() {
        Sim sim = new Sim(config(true), 93, 20_000, 7_000);
        player(sim, 78, "-TЄЯЯØЯ-", 23_000, 7_000);
        BotRunner r = new BotRunner(sim.ctx, () -> false, s -> { });
        r.tick();
        orbit.protocol.gen.KillScreenPostCommand k = new orbit.protocol.gen.KillScreenPostCommand();
        k.killerName = "-TЄЯЯØЯ-";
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
        player(sim, 99, "-TЄЯЯØЯ-", 21_000, 7_000);
        Offenders o = new Offenders(sim.ctx);
        o.observe(sim.world.snapshot(sim.now)); // a fresh memory does not know him…
        assertEquals(0, o.circles().size());
        sim.run(r::tick, 500); // …the runner's does
        assertTrue(r.status().startsWith("Ухожу от -TЄЯЯØЯ-") || sim.ctx.nav().inDanger(21_000, 7_000), r.status());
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
        assertTrue(second.status().startsWith("Ухожу от Hunter"), second.status());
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
        assertTrue(r.status().startsWith("Ухожу от станция [CBS]"), r.status());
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
        // live 2026-11-13 on the test machine, 4-2: the portal to 4-4 by a station of another clan, the ship went in and out of
        // its circle until the user jumped by hand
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
        // live 2026-11-13 on 3-BL: «Detea Ay» of an EIC clan, shown friendly to the VRU ship, was kept off
        Sim sim = new Sim(config(false), 93, 20_000, 7_000);
        station(sim, 900, 1, 21_000, 7_000, orbit.protocol.gen.ClanRelationModule.TYPE_ALLIED);
        ore(sim, "under", 20_600, 7_000);
        BotRunner r = new BotRunner(sim.ctx, () -> false, s -> { });
        sim.run(r::tick, 8_000);
        assertTrue(harvested(sim, 0).contains("under"), "an allied clan's station is no danger");
    }

    @Test
    void anNpcShootingTheShipThatIsNotFoughtIsLeft() {
        // live 2026-11-13: roaming for Impulse II, Abide I (not on the list) shot the ship to death
        Sim sim = new Sim(config(false), 93, 20_000, 7_000);
        sim.npc(55, "\\\\ Abide I //", 20_600, 7_000);
        ore(sim, "far", 14_000, 7_000);
        BotRunner r = new BotRunner(sim.ctx, () -> false, s -> { });
        orbit.protocol.gen.AttackLaserRunCommand run = new orbit.protocol.gen.AttackLaserRunCommand();
        run.attackerId = 55;
        run.targetId = 1;
        sim.world.apply(run, sim.now);
        sim.run(r::tick, 300);
        assertTrue(r.status().startsWith("Ухожу от \\\\ Abide I //"), r.status());
        sim.run(r::tick, 20_000);
        var h = sim.world.snapshot(sim.now).hero();
        assertTrue(Math.hypot(h.x() - 20_600, h.y() - 7_000) > 560, "out of its reach: " + h.x() + "/" + h.y());
    }

    @Test
    void steppingAwayFromAShooterDoesNotRunIntoAnotherNpc() {
        // live 2026-11-13 on 2-BL: away from Abide I into Steadfast III and back
        Sim sim = new Sim(config(false), 93, 20_000, 7_000);
        sim.npc(55, "-=[ Shooter ]=-", 20_600, 7_000);
        sim.npc(56, "-=[ Waiting ]=-", 18_900, 7_000); // straight behind the ship
        BotRunner r = new BotRunner(sim.ctx, () -> false, s -> { });
        orbit.protocol.gen.AttackLaserRunCommand run = new orbit.protocol.gen.AttackLaserRunCommand();
        run.attackerId = 55;
        run.targetId = 1;
        sim.world.apply(run, sim.now);
        double closest = Double.MAX_VALUE;
        for (int t = 0; t < 80; t++) {
            sim.run(r::tick, 100);
            var h = sim.world.snapshot(sim.now).hero();
            closest = Math.min(closest, Math.hypot(h.x() - 18_900, h.y() - 7_000));
        }
        var h = sim.world.snapshot(sim.now).hero();
        assertTrue(Math.hypot(h.x() - 20_600, h.y() - 7_000) > 800, "out of the shooter's reach: " + h.x() + "/" + h.y());
        assertTrue(closest > 800, "kept off the other one: " + (int) closest);
    }

    @Test
    void theWayOutStaysOutOfTheConfigsAvoidedPart() {
        // live 2026-11-16 on GE1, 5-3: away from Interceptors into the avoided part, out of the palladium field
        var map = orbit.world.maps.MapCatalog.bundled().info(93);
        int res = 100;
        int edge = (int) Math.ceil(20_400.0 / map.width() * res); // from x ≈ 20 400 east: avoided
        java.util.List<String> rows = new java.util.ArrayList<>();
        for (int r = 0; r < res; r++) {
            rows.add(".".repeat(edge) + "#".repeat(res - edge));
        }
        BotConfig.Zones zones = new BotConfig.Zones(null, new BotConfig.ZoneGrid(res, rows));
        BotConfig c = config(false).withZones(java.util.Map.of(93, zones));
        Sim sim = new Sim(c, 93, 20_000, 7_000);
        sim.npc(55, "-=[ Shooter ]=-", 19_500, 7_000); // west: straight away from it is east, into the avoided part
        BotRunner r = new BotRunner(sim.ctx, () -> false, x -> { });
        shoots(sim, 55);
        sim.run(r::tick, 20_000);
        var h = sim.world.snapshot(sim.now).hero();
        assertTrue(h.x() < 20_600, "not into the avoided part: " + h.x() + "/" + h.y());
        assertTrue(Math.hypot(h.x() - 19_500, h.y() - 7_000) > 560, "still out of its reach: " + h.x() + "/" + h.y());
    }
}
