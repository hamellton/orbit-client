package orbit.bot.run;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;
import orbit.bot.mod.GateFast;
import orbit.bot.mod.GateModule;
import orbit.config.BotConfig;
import orbit.world.Health;
import orbit.world.WorldSnapshot;
import orbit.config.Json;
import org.junit.jupiter.api.Test;

/** The fast way through the gates (the reference bot GalaxyModule as an addition, docs/GALAXY-GATES.md §15). */
class GateFastTest {

    static final int ALPHA = 51;
    static final String FAST = "{\"gates\":[\"alpha\"],\"fast\":{\"enabled\":true}}";
    static final String USUAL = "{\"gates\":[\"alpha\"]}";

    static WorldSnapshot.Ship npc(int id, double hp) {
        return new WorldSnapshot.Ship(id, WorldSnapshot.ShipKind.NPC, "-=[ Streuner ]=- α1", "", 0, 0, "", 0, false, 0, 0,
                false, 0, 0, new Health(hp * 1_000, 1_000, 0, 0, 0, 0), 0, 0, false);
    }

    static BotConfig.NpcRule rule(String... flags) {
        return new BotConfig.NpcRule(450, 0, true, Set.of(flags), Set.of(), null, false, null, null, null, null);
    }

    @Test
    void offByDefaultAndCarnagesProfileValuesWhenOn() throws Exception {
        assertFalse(GateFast.of(Json.MAPPER.readTree(USUAL)).enabled());
        GateFast f = GateFast.of(Json.MAPPER.readTree(FAST));
        assertTrue(f.enabled());
        assertArrayEquals(new double[] {6_930, 3_668}, f.start(21_000, 13_100), 0.5);
        assertEquals(0.2, f.hardLock(), 1e-9);
        assertEquals(1_500, f.cornerAbort(), 1e-9);
        assertEquals(150, f.fightBoxRadius(), 1e-9);
        assertEquals(3_000, f.awayBoxRadius(), 1e-9);
    }

    @Test
    void cornersAreTopLeftAndBottomRightOnly() throws Exception {
        GateFast f = GateFast.of(Json.MAPPER.readTree(FAST));
        assertTrue(f.inCorner(800, 800, 21_000, 13_100));
        assertTrue(f.inCorner(20_200, 12_300, 21_000, 13_100));
        assertFalse(f.inCorner(20_200, 800, 21_000, 13_100), "top-right is no corner of the option");
        assertFalse(f.inCorner(10_000, 6_000, 21_000, 13_100));
    }

    @Test
    void theCircleTightensBelowAQuarterAndNeverDropsDeepInside() throws Exception {
        GateFast f = GateFast.of(Json.MAPPER.readTree(FAST));
        assertEquals(600 * 0.95, f.commitRadius(600, 0.2, false), 1e-9);
        assertEquals(600, f.commitRadius(600, 0.3, false), 1e-9);
        assertEquals(600, f.commitRadius(600, 0.2, true), 1e-9, "no rush");
        assertEquals(590, f.floor(300, 600), 1e-9, "from afar no deeper than the tolerance");
        assertEquals(700, f.floor(700, 600), 1e-9);
        double[] p = GateFast.toRail(0, 6_000, new double[] {10_000, 6_000}, 3_000, 3);
        assertArrayEquals(new double[] {5_250, 6_000}, p, 1e-6, "three quarters of the way to the ring");
    }

    @Test
    void theHardLockHoldsALowTargetAndPriorityKillAnyHurtOne() throws Exception {
        GateFast f = GateFast.of(Json.MAPPER.readTree(FAST));
        assertTrue(GateModule.hardLocked(f, rule(), npc(1, 0.2), false));
        assertFalse(GateModule.hardLocked(f, rule(), npc(1, 0.5), false));
        assertTrue(GateModule.hardLocked(f, rule("PRIORITY_KILL"), npc(1, 0.9), false));
        assertFalse(GateModule.hardLocked(f, rule("PRIORITY_KILL"), npc(1, 0.9), true), "not while repairing");
        assertFalse(GateModule.hardLocked(f, rule("NO_RUSH"), npc(1, 0.1), false));
    }

    @Test
    void theWaveIsWaitedForAtTheStartPositionOnlyWithTheTick() throws Exception {
        Sim fast = new Sim(GateModuleTest.config(FAST), ALPHA, 10_000, 6_000);
        GateModule m = new GateModule(fast.ctx);
        GateModuleTest.run(fast, m, 30_000);
        var h = fast.world.snapshot(fast.now).hero();
        assertTrue(Math.hypot(h.x() - 6_930, h.y() - 3_668) < 300, "at 33 % / 28 %: " + h.x() + "/" + h.y());

        Sim usual = new Sim(GateModuleTest.config(USUAL), ALPHA, 10_000, 6_000);
        GateModule u = new GateModule(usual.ctx);
        GateModuleTest.run(usual, u, 30_000);
        var hu = usual.world.snapshot(usual.now).hero();
        assertTrue(Math.hypot(hu.x() - 9_500, hu.y() - 5_500) < 300, "as before, by the centre: " + hu.x() + "/" + hu.y());
    }

    @Test
    void anNpcInTheCornerIsLeftWhileAnotherIsOutside() throws Exception {
        Sim fast = new Sim(GateModuleTest.config(FAST), ALPHA, 1_500, 1_500);
        fast.lasers("ammunition_laser_mcb-25");
        fast.npc(900, "-=[ Streuner ]=- α1", 900, 900);
        fast.npc(901, "-=[ Streuner ]=- α2", 6_000, 4_000);
        GateModule m = new GateModule(fast.ctx);
        GateModuleTest.run(fast, m, 1_000);
        assertEquals(901, m.fightTarget(), "the one outside the corner");

        Sim usual = new Sim(GateModuleTest.config(USUAL), ALPHA, 1_500, 1_500);
        usual.lasers("ammunition_laser_mcb-25");
        usual.npc(900, "-=[ Streuner ]=- α1", 900, 900);
        usual.npc(901, "-=[ Streuner ]=- α2", 6_000, 4_000);
        GateModule u = new GateModule(usual.ctx);
        GateModuleTest.run(usual, u, 1_000);
        assertEquals(900, u.fightTarget(), "as before: the nearest");
    }
}
