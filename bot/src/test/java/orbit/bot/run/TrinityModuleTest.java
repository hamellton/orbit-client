package orbit.bot.run;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import orbit.bot.mod.GateModule;
import orbit.bot.mod.TrinityModule;
import orbit.config.Json;
import orbit.protocol.gen.TrinityTrialsDropLevelCommand;
import orbit.protocol.gen.TrinityTrialsDropLevelOptionalRequest;
import orbit.protocol.gen.TrinityTrialsGateEnterRequest;
import orbit.protocol.gen.TrinityTrialsGateWindowCommand;
import orbit.protocol.gen.TrinityTrialsUIRequest;
import orbit.protocol.gen.TupleTwoModule;
import orbit.world.WorldSnapshot;
import org.junit.jupiter.api.Test;

/** Trinity's OS module upgraded on every account, the difficulty and the laser by the config (docs/CANNONS.md §6). */
class TrinityModuleTest {

    static final String PRISM = TrinityModule.PRISM;
    static final String XYRALITH = TrinityModule.XYRALITH;

    static WorldSnapshot.TrinityLevel level(boolean building, String cost, int price, int have) {
        return new WorldSnapshot.TrinityLevel(1, 2, false, cost, price, have, building, building ? 9_000 : 0, 9_000, 0, 1);
    }

    @Test
    void prismsUpgradeXyralithSkipsAndUridiumIsNeverPaid() {
        assertEquals(TrinityModule.Step.UPGRADE, TrinityModule.next(level(false, PRISM, 10, 84), true, true));
        assertEquals(TrinityModule.Step.NONE, TrinityModule.next(level(false, PRISM, 100, 84), true, true), "not enough");
        assertEquals(TrinityModule.Step.SKIP, TrinityModule.next(level(true, XYRALITH, 5, 9), true, true));
        assertEquals(TrinityModule.Step.NONE, TrinityModule.next(level(true, "currency_uridium", 5, 900_000), true, true),
                "a skip for uridium: never");
        assertEquals(TrinityModule.Step.NONE, TrinityModule.next(level(false, PRISM, 10, 84), false, true), "upgrade off");
        assertEquals(TrinityModule.Step.NONE, TrinityModule.next(level(true, XYRALITH, 5, 9), true, false), "skip off");
        var last = new WorldSnapshot.TrinityLevel(40, 40, true, PRISM, 10, 500, false, 0, 0, 0, 1);
        assertEquals(TrinityModule.Step.NONE, TrinityModule.next(last, true, true), "the last level");
        assertEquals(TrinityModule.Step.NONE, TrinityModule.next(null, true, true));
    }

    static final String MAIN = "{\"trinityDifficulty\":0,\"trinityHardLaser\":\"ammunition_laser_mcb-50\",\"trinityHardFrom\":2}";
    static final String STARTER = "{\"trinityDifficulty\":0,\"trinityHardLaser\":\"ammunition_laser_mcb-50\",\"trinityHardFrom\":2,"
            + "\"trinityEasyUntil\":{\"prometheus\":20,\"laser\":\"ammunition_laser_lcb-10\"}}";

    @Test
    void mainsTakeTheHighestAndMcb50FromTheSecond() throws Exception {
        var s = Json.MAPPER.readTree(MAIN);
        assertEquals(3, GateModule.trinityDifficulty(GateModule.trinityWanted(s, -1), 3));
        assertNull(GateModule.trinityLaser(s, 1, -1), "difficulty 1: the config's own ammunition");
        assertEquals("ammunition_laser_mcb-50", GateModule.trinityLaser(s, 2, -1));
        assertEquals("ammunition_laser_mcb-50", GateModule.trinityLaser(s, 5, -1));
    }

    @Test
    void startersStayOnTheFirstWithLcb10TillTwentyPrometheus() throws Exception {
        var s = Json.MAPPER.readTree(STARTER);
        assertTrue(GateModule.trinityEasy(s, -1), "not known yet: the easy way");
        assertEquals(1, GateModule.trinityDifficulty(GateModule.trinityWanted(s, 19), 3));
        assertEquals("ammunition_laser_lcb-10", GateModule.trinityLaser(s, 1, 19));
        assertFalse(GateModule.trinityEasy(s, 20));
        assertEquals(3, GateModule.trinityDifficulty(GateModule.trinityWanted(s, 20), 3), "twenty: as the mains");
        assertEquals("ammunition_laser_mcb-50", GateModule.trinityLaser(s, 3, 20));
        assertNull(GateModule.trinityLaser(s, 1, 25));
    }

    static void window(Sim sim, int open) {
        TrinityTrialsGateWindowCommand c = new TrinityTrialsGateWindowCommand();
        c.lootId = "resource_collectable_trinity-token";
        TupleTwoModule hellfire = new TupleTwoModule();
        hellfire.param0 = "1";
        hellfire.param1 = "1";
        c.openAttributes = new ArrayList<>(List.of(hellfire));
        c.openDifficulty = open;
        sim.world.apply(c, sim.now);
    }

    static void module(Sim sim, boolean building, String cost, int price, int have) {
        TrinityTrialsDropLevelCommand c = new TrinityTrialsDropLevelCommand();
        c.currentLevel = 1;
        c.nextLevel = 2;
        c.costLootId = cost;
        c.costLootAmount = price;
        c.lootAmount = have;
        c.building = building;
        c.buildSeconds = building ? 9_000 : 0;
        c.totalBuildSeconds = 9_000;
        c.currentLevelQualityRandomList = new ArrayList<>();
        c.nextLevelQualityRandomList = new ArrayList<>();
        sim.world.apply(c, sim.now);
    }

    static List<TrinityTrialsDropLevelOptionalRequest> paid(Sim sim) {
        return sim.sent.stream().filter(p -> p instanceof TrinityTrialsDropLevelOptionalRequest)
                .map(p -> (TrinityTrialsDropLevelOptionalRequest) p).toList();
    }

    @Test
    void beforeTheEntryTheModuleIsUpgradedThenSkippedThenTheArenaEntered() throws Exception {
        Sim sim = new Sim(GateModuleTest.config("{\"gates\":[\"trinity\"]," + MAIN.substring(1)), GateModuleTest.home(),
                10_000, 6_000);
        GateModuleTest.info(sim, 0);
        GateModuleTest.trinityPortal(sim, 10_300, 6_000);
        GateModule m = new GateModule(sim.ctx);
        GateModuleTest.run(sim, m, 3_000);
        window(sim, 1);
        GateModuleTest.run(sim, m, 1_000);
        assertTrue(sim.sent.stream().anyMatch(p -> p instanceof TrinityTrialsUIRequest u && u.optionalType == 2),
                "the module's tab asked for");
        module(sim, false, PRISM, 10, 84);
        GateModuleTest.run(sim, m, 1_000);
        assertEquals(1, paid(sim).size());
        assertEquals(PRISM, paid(sim).get(0).costLootId);
        assertEquals(10, paid(sim).get(0).costLootAmount);
        GateModuleTest.run(sim, m, 4_000);
        module(sim, true, XYRALITH, 5, 9);
        GateModuleTest.run(sim, m, 1_000);
        assertEquals(2, paid(sim).size());
        assertEquals(XYRALITH, paid(sim).get(1).costLootId);
        GateModuleTest.run(sim, m, 4_000);
        module(sim, true, XYRALITH, 5, 4);
        GateModuleTest.run(sim, m, 1_000);
        assertEquals(2, paid(sim).size(), "not enough Xyralith: nothing more");
        var enter = sim.sent.stream().filter(p -> p instanceof TrinityTrialsGateEnterRequest)
                .map(p -> (TrinityTrialsGateEnterRequest) p).findFirst().orElseThrow();
        assertEquals(1, enter.difficulty);
    }

    @Test
    void noAnswerFromTheModulesTabTwiceAndTheArenaIsEnteredAnyway() throws Exception {
        Sim sim = new Sim(GateModuleTest.config("{\"gates\":[\"trinity\"]}"), GateModuleTest.home(), 10_000, 6_000);
        GateModuleTest.info(sim, 0);
        GateModuleTest.trinityPortal(sim, 10_300, 6_000);
        GateModule m = new GateModule(sim.ctx);
        GateModuleTest.run(sim, m, 3_000);
        window(sim, 1);
        GateModuleTest.run(sim, m, 16_000);
        assertTrue(sim.sent.stream().anyMatch(p -> p instanceof TrinityTrialsGateEnterRequest));
        assertTrue(paid(sim).isEmpty());
    }

    @Test
    void aStarterWithoutTwentyPrometheusEntersTheFirstThoughMoreIsOpen() throws Exception {
        Sim sim = new Sim(GateModuleTest.config("{\"gates\":[\"trinity\"],\"trinityUpgrade\":false,\"trinitySkip\":false,"
                + STARTER.substring(1)), GateModuleTest.home(), 10_000, 6_000);
        sim.ctx.stats().prometheus = 12;
        GateModuleTest.info(sim, 0);
        GateModuleTest.trinityPortal(sim, 10_300, 6_000);
        GateModule m = new GateModule(sim.ctx);
        GateModuleTest.run(sim, m, 3_000);
        window(sim, 3);
        GateModuleTest.run(sim, m, 1_000);
        var enter = sim.sent.stream().filter(p -> p instanceof TrinityTrialsGateEnterRequest)
                .map(p -> (TrinityTrialsGateEnterRequest) p).findFirst().orElseThrow();
        assertEquals(1, enter.difficulty);
    }

    @Test
    void theWindowKeepsTheModulesState() {
        orbit.world.World w = new orbit.world.World();
        TrinityTrialsDropLevelCommand c = new TrinityTrialsDropLevelCommand();
        c.currentLevel = 5;
        c.nextLevel = 6;
        c.costLootId = PRISM;
        c.costLootAmount = 14;
        c.lootAmount = 30;
        c.currentLevelQualityRandomList = new ArrayList<>();
        c.nextLevelQualityRandomList = new ArrayList<>();
        w.apply(c, 1);
        TrinityTrialsGateWindowCommand win = new TrinityTrialsGateWindowCommand();
        win.lootId = "";
        win.openAttributes = new ArrayList<>();
        win.openDifficulty = 1;
        w.apply(win, 2);
        var l = w.snapshot(3).gates().trinity().level();
        assertEquals(5, l.current());
        assertEquals(14, l.costLootAmount());
    }
}
