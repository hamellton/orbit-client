package orbit.bot.run;

import static org.junit.jupiter.api.Assertions.assertEquals;

import orbit.bot.mod.GateModule;
import orbit.config.BotConfig;
import orbit.protocol.gen.ShipRemoveCommand;
import org.junit.jupiter.api.Test;

/** The end of a gate: its mode held from the last stage's start till the ship is out of the gate. */
class EndGateHoldTest {

    static final String VETERAN = "drone_formation_f-3d-vt";
    static final String RING = "drone_formation_f-3d-rg";
    static final String MOTH = "drone_formation_f-09-mo";

    static BotConfig config() throws Exception {
        BotConfig c = GateModuleTest.config("{\"gates\":[\"alpha\"],\"useEndGateConfig\":true,\"endGateConfig\":1,"
                + "\"endGateFormation\":\"" + VETERAN + "\",\"endGateWaves\":4}");
        BotConfig.General g = c.general();
        return c.withGeneral(new BotConfig.General(g.workingMap(), new BotConfig.ShipMode(1, MOTH),
                new BotConfig.ShipMode(1, MOTH), new BotConfig.ShipMode(2, RING), false, false, 300, false, false, false,
                false));
    }

    @Test
    void theEndsFormationStaysThroughTheWaitBetweenWaves() throws Exception {
        Sim sim = new Sim(config(), GateFastTest.ALPHA, 10_000, 6_000);
        sim.lasers("ammunition_laser_mcb-25");
        sim.npc(900, "-=[ Protegit ]=- α37", 10_400, 6_000);
        GateModule m = new GateModule(sim.ctx);
        GateModuleTest.run(sim, m, 2_000);
        assertEquals(new BotConfig.ShipMode(1, VETERAN), sim.ctx.ship().wanted(), "the last stage: the end's mode");
        ShipRemoveCommand gone = new ShipRemoveCommand();
        gone.userId = 900;
        sim.world.apply(gone, sim.now);
        GateModuleTest.run(sim, m, 5_000);
        assertEquals(new BotConfig.ShipMode(1, VETERAN), sim.ctx.ship().wanted(),
                "waiting for the next wave: still the end's mode, not the run's Ring; " + m.status());
    }

    @Test
    void withoutTheLastStageTheWaitIsInTheRunModeAsBefore() throws Exception {
        Sim sim = new Sim(config(), GateFastTest.ALPHA, 10_000, 6_000);
        GateModule m = new GateModule(sim.ctx);
        GateModuleTest.run(sim, m, 3_000);
        assertEquals(new BotConfig.ShipMode(2, RING), sim.ctx.ship().wanted());
    }
}
