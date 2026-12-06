package orbit.bot.run;

import static org.junit.jupiter.api.Assertions.assertEquals;

import orbit.config.BotConfig;
import org.junit.jupiter.api.Test;

/** The account's start ship («Run on»): switched to at the session's start, the two-ship palladium aside. */
class StartShipTest {

    private static BotConfig collect() {
        return BotConfig.empty().withModule(BotConfig.Module.COLLECT)
                .withGeneral(new BotConfig.General(93, null, null, null, false, false, 300, false, false));
    }

    @Test
    void anotherShipActiveOnTheSiteIsSwitchedToTheStartShip() {
        Sim sim = new Sim(collect(), 93, 10_000, 6_000);
        sim.ctx.ships().setStartShip(700002);
        BotRunner r = new BotRunner(sim.ctx, () -> false, s -> { });
        r.setActiveHangar(700001);
        sim.run(r::tick, 3_000);
        assertEquals(700002, r.hangarRequest());
    }

    @Test
    void onTheStartShipAlreadyNothingChanges() {
        Sim sim = new Sim(collect(), 93, 10_000, 6_000);
        sim.ctx.ships().setStartShip(700002);
        BotRunner r = new BotRunner(sim.ctx, () -> false, s -> { });
        r.setActiveHangar(700002);
        sim.run(r::tick, 3_000);
        assertEquals(0, r.hangarRequest());
    }

    @Test
    void noStartShipChosenTheActiveOneStays() {
        Sim sim = new Sim(collect(), 93, 10_000, 6_000);
        BotRunner r = new BotRunner(sim.ctx, () -> false, s -> { });
        r.setActiveHangar(700001);
        sim.run(r::tick, 3_000);
        assertEquals(0, r.hangarRequest());
    }

    @Test
    void inTheTwoShipPalladiumTheCollectShipRules() throws Exception {
        Sim sim = new Sim(PalladiumModuleTest.twoShips(), 93, 10_000, 6_000);
        sim.ctx.ships().setPalladium(500101, 500102);
        sim.ctx.ships().setStartShip(700002);
        BotRunner r = new BotRunner(sim.ctx, () -> false, s -> { });
        r.setActiveHangar(500101);
        sim.run(r::tick, 3_000);
        assertEquals(0, r.hangarRequest(), "on the collect ship, an empty hold: it stays");
    }

    @Test
    void aShipAskedForWhilePausedIsTakenAtOnce() {
        // the palladium stage holds the ship still (paused) and asks for the main ship for Trinity (live 2026-12-02)
        Sim sim = new Sim(collect(), 93, 10_000, 6_000);
        BotRunner r = new BotRunner(sim.ctx, () -> false, s -> { });
        r.setActiveHangar(700001);
        sim.run(r::tick, 2_000);
        r.setPaused(true);
        sim.run(r::tick, 2_000);
        r.requestShip(700002);
        sim.run(r::tick, 1_000);
        assertEquals(700002, r.hangarRequest());
        assertEquals(BotRunner.State.STOPPING, r.state());
    }

    @Test
    void aLogoutCancelledByAHarmlessNpcIsGivenUp() {
        // an account on 1-1 after Trinity (2026-12-02): an NPC kept shooting, the hull never fell, every logout cancelled
        Sim sim = new Sim(collect(), 93, 10_000, 6_000);
        BotRunner r = new BotRunner(sim.ctx, () -> false, s -> { });
        r.setActiveHangar(700001);
        sim.run(r::tick, 2_000);
        sim.npc(77, "-=[ Streuner ]=-", 10_300, 6_000);
        r.setPaused(true);
        r.requestShip(700002);
        for (long t = 0; t < 500_000 && r.state() != BotRunner.State.STOPPED; t += 100) {
            if (t % 1_000 == 0) {
                FleeTest.shoots(sim, 77);
            }
            r.tick();
            sim.now += 100 * Sim.MS;
        }
        assertEquals(BotRunner.State.STOPPED, r.state());
        assertEquals(700002, r.hangarRequest());
    }
}
