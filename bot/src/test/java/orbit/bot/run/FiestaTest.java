package orbit.bot.run;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import orbit.bot.mod.GateModule;
import orbit.config.GateCatalog;
import orbit.protocol.gen.Birthday2025ClaimRequest;
import orbit.protocol.gen.Birthday2025GateEnterRequest;
import orbit.protocol.gen.Birthday2025GateRewardCommand;
import orbit.protocol.gen.Birthday2025GateWindowCommand;
import orbit.protocol.gen.Birthday2025PointRewardCommand;
import orbit.protocol.gen.Birthday2025PointRewardRequest;
import orbit.protocol.gen.JumpRequest;
import orbit.protocol.gen.MapAssetActivationRequest;
import orbit.world.WorldSnapshot;
import org.junit.jupiter.api.Test;

/** The Fiesta event gate (docs/FIESTA.md): its catalog entry, the level the coupons pay, the window and the rewards. */
class FiestaTest {

    static WorldSnapshot.Fiesta fiesta(int coupons, int mask, Map<Integer, Integer> costs) {
        return new WorldSnapshot.Fiesta(coupons, mask, costs, "resource_collectable_galaxy-coupon", 1, 0, 0, Set.of(), 0);
    }

    @Test
    void fiestaHasItsOwnMapsApartFromTrinity() {
        assertEquals("fiesta", GateCatalog.byMap(494).key());
        assertEquals("fiesta", GateCatalog.byMap(498).key());
        assertEquals("trinity", GateCatalog.byMap(499).key(), "Hellfire I");
        assertEquals("trinity", GateCatalog.byMap(508).key(), "Genome V");
        assertEquals(303, GateCatalog.byKey("fiesta").portal());
        assertTrue(GateCatalog.instanced(495));
        assertEquals(1, GateModule.fiestaLevelOf(494));
        assertEquals(5, GateModule.fiestaLevelOf(498));
        assertEquals(0, GateModule.fiestaLevelOf(499));
        var rule = GateCatalog.defaultRule(GateCatalog.byKey("fiesta"), "-=[ Streuner ]=- ⦓1");
        assertEquals(580, rule.radius());
        assertTrue(rule.kill());
        assertEquals(620, GateCatalog.defaultRule(GateCatalog.byKey("fiesta"), "..::{ Pyrospire }::.. ⦓6").radius());
        assertEquals(580, GateCatalog.defaultRule(GateCatalog.byKey("fiesta"), "-=[ Somebody New ]=- ⦓9").radius(),
                "an NPC no table names: the reference radius");
        assertEquals(15, GateCatalog.gateWave("-={ demaNeR }=- ⦓15"));
    }

    @Test
    void theLevelIsTheHighestTheCouponsPayNeverAboveTheOpenOne() {
        Map<Integer, Integer> costs = Map.of(1, 10, 2, 20, 3, 40, 4, 80, 5, 160);
        WorldSnapshot.Fiesta f = fiesta(50, 1 | 2 | 4 | 8, costs);
        assertEquals(4, f.highestOpen());
        assertEquals(3, GateModule.fiestaPick(f, 0, 0, false, 0), "0: the highest paid — IV costs 80 of 50");
        assertEquals(2, GateModule.fiestaPick(f, 2, 0, false, 0));
        assertEquals(2, GateModule.fiestaPick(f, 0, 15, false, 0), "15 kept: 35 to spend");
        assertEquals(0, GateModule.fiestaPick(f, 0, 45, false, 0), "nothing paid");
        assertEquals(1, GateModule.fiestaPick(fiesta(50, 0, costs), 0, 0, false, 0), "nothing said open: the first");
        assertEquals(3, GateModule.fiestaPick(f, 1, 0, true, 1), "«next»: the highest open (IV) the coupons pay — 80 > 50, so III");
        assertEquals(1, GateModule.fiestaPick(f, 1, 0, false, 1), "without «next»: the set one");
        WorldSnapshot.Fiesta third = fiesta(5, 4, Map.of(1, 1, 2, 5, 3, 10, 4, 15, 5, 23));
        assertEquals(2, GateModule.fiestaPick(third, 1, 0, true, 0),
                "after a restart with III open and 5 coupons: III costs 10, so II — not I again (live 2026-12-09)");
        assertEquals(1, GateModule.fiestaPick(third, 1, 0, false, 0), "without «next»: the set one");
        assertEquals(1, GateModule.fiestaPick(fiesta(5, 1, Map.of()), 0, 0, false, 0), "no price said: paid while any");
        assertEquals(0, GateModule.fiestaPick(fiesta(0, 1, Map.of()), 0, 0, false, 0));
    }

    @Test
    void levelsOnTheWireAreBits() {
        assertEquals(1, WorldSnapshot.Fiesta.wire(1));
        assertEquals(16, WorldSnapshot.Fiesta.wire(5));
        assertEquals(0, WorldSnapshot.Fiesta.wire(6));
        assertEquals(3, WorldSnapshot.Fiesta.level(4, false));
        assertEquals(5, WorldSnapshot.Fiesta.level(16, false));
        assertEquals(0, WorldSnapshot.Fiesta.level(3, false));
        assertEquals(3, WorldSnapshot.Fiesta.level(3, true));
    }

    static void window(Sim sim, int coupons, int mask, int... bitCosts) {
        Birthday2025GateWindowCommand c = new Birthday2025GateWindowCommand();
        c.curLootAmount = coupons;
        c.curLevel = mask;
        List<Birthday2025GateRewardCommand> list = new ArrayList<>();
        for (int i = 0; i < bitCosts.length; i += 2) {
            Birthday2025GateRewardCommand r = new Birthday2025GateRewardCommand();
            r.level = bitCosts[i];
            r.costAmount = bitCosts[i + 1];
            r.costLootId = "resource_collectable_galaxy-coupon";
            list.add(r);
        }
        c.commandList = list;
        sim.world.apply(c, sim.now);
    }

    @Test
    void theWindowIsReadWithBitLevels() throws Exception {
        Sim sim = new Sim(GateModuleTest.config("{\"gates\":[\"fiesta\"]}"), GateModuleTest.home(), 10_000, 6_000);
        window(sim, 120, 1 | 2 | 4, 1, 10, 2, 25, 4, 60, 8, 100, 16, 200);
        WorldSnapshot.Fiesta f = sim.world.snapshot(sim.now).gates().fiesta();
        assertEquals(120, f.coupons());
        assertEquals(3, f.highestOpen());
        assertEquals(60, f.cost(3));
        assertEquals(200, f.cost(5));
    }

    @Test
    void theWindowComesAtItsPortalAndThePaidLevelIsEntered() throws Exception {
        Sim sim = new Sim(GateModuleTest.config("{\"gates\":[\"fiesta\"],\"fiestaLevel\":0}"), GateModuleTest.home(),
                10_000, 6_000);
        GateModuleTest.info(sim, 0);
        GateModuleTest.portal(sim, 790, 303, 10_300, 6_000);
        GateModule m = new GateModule(sim.ctx);
        GateModuleTest.run(sim, m, 3_000);
        assertTrue(sim.sent.stream().anyMatch(p -> p instanceof JumpRequest), "a jump at the portal");
        assertTrue(sim.sent.stream().anyMatch(p -> p instanceof MapAssetActivationRequest), "and its activation");
        assertFalse(sim.sent.stream().anyMatch(p -> p instanceof Birthday2025GateEnterRequest), "no window yet");
        window(sim, 70, 1 | 2 | 4, 1, 10, 2, 25, 4, 80);
        GateModuleTest.run(sim, m, 3_000);
        var enter = sim.sent.stream().filter(p -> p instanceof Birthday2025GateEnterRequest)
                .map(p -> (Birthday2025GateEnterRequest) p).toList();
        assertEquals(1, enter.size(), "one entry for one window");
        assertEquals(2, enter.get(0).level, "level II (bit 2): III costs 80 of 70");
    }

    @Test
    void noPortalMeansNoEventAndNothingIsAskedOfTheServer() throws Exception {
        Sim sim = new Sim(GateModuleTest.config("{\"gates\":[\"fiesta\"]}"), GateModuleTest.home(), 10_000, 6_000);
        GateModuleTest.info(sim, 0);
        GateModuleTest.portal(sim, 791, 1, 1_000, 1_000);
        GateModule m = new GateModule(sim.ctx);
        GateModuleTest.run(sim, m, 15_000);
        assertTrue(m.status().contains("Gates") || m.status().contains("Fiesta"), m.status());
        assertFalse(sim.sent.stream().anyMatch(p -> p instanceof Birthday2025PointRewardRequest),
                "no event seen: no points asked");
        assertFalse(sim.sent.stream().anyMatch(p -> p instanceof Birthday2025GateEnterRequest));
    }

    @Test
    void theRewardsReachedAreClaimed() throws Exception {
        Sim sim = new Sim(GateModuleTest.config("{\"gates\":[\"fiesta\"]}"), GateModuleTest.home(), 10_000, 6_000);
        GateModuleTest.info(sim, 0);
        GateModuleTest.portal(sim, 790, 303, 10_300, 6_000);
        GateModule m = new GateModule(sim.ctx);
        GateModuleTest.run(sim, m, 1_000);
        assertTrue(sim.sent.stream().anyMatch(p -> p instanceof Birthday2025PointRewardRequest), "the event seen: points asked");
        Birthday2025PointRewardCommand pts = new Birthday2025PointRewardCommand();
        pts.curPoints = 500;
        pts.curRewardLevel = 2;
        pts.claimedIndexes = new ArrayList<>(List.of(1));
        sim.world.apply(pts, sim.now);
        GateModuleTest.run(sim, m, 1_000);
        var claim = sim.sent.stream().filter(p -> p instanceof Birthday2025ClaimRequest)
                .map(p -> (Birthday2025ClaimRequest) p).toList();
        assertEquals(1, claim.size());
        assertEquals(0, claim.get(0).rewardLevel, "0: all reached");
    }
}
