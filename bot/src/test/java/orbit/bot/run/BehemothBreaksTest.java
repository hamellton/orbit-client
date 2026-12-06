package orbit.bot.run;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import orbit.bot.mod.BehemothModule;
import orbit.bot.mod.SpawnMemory;
import orbit.config.BotConfig;
import orbit.config.Json;
import org.junit.jupiter.api.Test;

/** The invokes' config while the behemoth is waited for (docs/BLACKLIGHT.md "Another config while waiting for the behemoth"). */
class BehemothBreaksTest {

    static BotConfig behemoth(String breakConfig) throws Exception {
        BotConfig c = BehemothModuleTest.config(30);
        var s = (com.fasterxml.jackson.databind.node.ObjectNode) Json.MAPPER.readTree(
                "{\"maps\":[308],\"changeMapSeconds\":30}");
        if (breakConfig != null) {
            s.put("breakConfig", breakConfig);
        }
        return c.withModuleSettings("behemoth", s);
    }

    /** A module of the other config: fights or not. */
    static final class Invokes implements BotModule {
        boolean fighting;

        @Override
        public String status() {
            return "invokes";
        }

        @Override
        public int workingMap() {
            return 308;
        }

        @Override
        public void tick() {
        }

        @Override
        public boolean busy() {
            return fighting;
        }
    }

    /** The bot as the loop sees it: a switch is taken at once, the module made anew. */
    static final class Fake {
        final AtomicReference<String> name = new AtomicReference<>("Behemoth");
        final AtomicReference<BotModule> module = new AtomicReference<>();
        final AtomicBoolean working = new AtomicBoolean(true);
        final List<String> switches = new ArrayList<>();
        final BotConfig home;
        final BehemothModule behemoth;
        final Invokes invokes = new Invokes();
        boolean refuse;

        Fake(BotConfig home, BehemothModule behemoth) {
            this.home = home;
            this.behemoth = behemoth;
            module.set(behemoth);
        }

        BehemothBreaks.Bot bot() {
            return BehemothBreaks.bot(name::get, () -> name.get().equals("Behemoth") ? home : BotConfig.empty(), n -> {
                switches.add(n);
                if (!refuse) {
                    name.set(n);
                    module.set(n.equals("Behemoth") ? behemoth : invokes);
                }
            }, module::get, working::get);
        }
    }

    static final long MIN = 60_000;

    @Test
    void offWithoutTheSetting() throws Exception {
        Sim sim = new Sim(behemoth(null), 308, 5_700, 2_600);
        SpawnMemory mem = SpawnMemory.inMemory();
        BehemothModule m = new BehemothModule(sim.ctx, mem);
        mem.killed(308, 4_700, 3_900, m.wallMs() - MIN);
        Fake f = new Fake(behemoth(null), m);
        BehemothBreaks b = new BehemothBreaks(f.bot(), m::wallMs);
        b.tick();
        assertTrue(f.switches.isEmpty());
    }

    @Test
    void unknownBehemothTimeKeepsTheBehemoth() throws Exception {
        BotConfig c = behemoth("Invokes");
        Sim sim = new Sim(c, 308, 5_700, 2_600);
        BehemothModule m = new BehemothModule(sim.ctx, SpawnMemory.inMemory());
        Fake f = new Fake(c, m);
        new BehemothBreaks(f.bot(), m::wallMs).tick();
        assertTrue(f.switches.isEmpty(), "no timer: waiting on the behemoth as before");
    }

    @Test
    void invokesTillFourMinutesBeforeWhenFreeElseTwo() throws Exception {
        BotConfig c = behemoth("Invokes");
        Sim sim = new Sim(c, 308, 5_700, 2_600);
        SpawnMemory mem = SpawnMemory.inMemory();
        BehemothModule m = new BehemothModule(sim.ctx, mem);
        long t0 = m.wallMs();
        mem.killed(308, 4_700, 3_900, t0 - MIN); // due in 14 min
        Fake f = new Fake(c, m);
        AtomicLong now = new AtomicLong(t0);
        BehemothBreaks b = new BehemothBreaks(f.bot(), now::get);
        b.tick();
        assertEquals(List.of("Invokes"), f.switches);
        b.tick();
        assertTrue(b.onBreak());
        now.set(t0 + 9 * MIN + 30_000); // 4:30 left
        b.tick();
        assertEquals(1, f.switches.size(), "more than 4 min: still on the invokes");
        f.invokes.fighting = true;
        now.set(t0 + 10 * MIN + 30_000); // 3:30 left, an invoke fought
        b.tick();
        assertEquals(1, f.switches.size(), "fighting, more than 2 min: the fight goes on");
        now.set(t0 + 12 * MIN + 1_000); // 1:59 left
        b.tick();
        assertEquals(List.of("Invokes", "Behemoth"), f.switches, "2 min: back whatever it does");
        b.tick();
        assertFalse(b.onBreak());
        now.set(t0 + 12 * MIN + 30_000);
        b.tick();
        assertEquals(2, f.switches.size(), "less than 6 min to the behemoth: no new break");
    }

    @Test
    void backAtFourMinutesWhenTheInvokesFightNothing() throws Exception {
        BotConfig c = behemoth("Invokes");
        Sim sim = new Sim(c, 308, 5_700, 2_600);
        SpawnMemory mem = SpawnMemory.inMemory();
        BehemothModule m = new BehemothModule(sim.ctx, mem);
        long t0 = m.wallMs();
        mem.killed(308, 4_700, 3_900, t0 - MIN);
        Fake f = new Fake(c, m);
        AtomicLong now = new AtomicLong(t0);
        BehemothBreaks b = new BehemothBreaks(f.bot(), now::get);
        b.tick();
        b.tick();
        now.set(t0 + 10 * MIN + 1_000); // 3:59 left
        b.tick();
        assertEquals(List.of("Invokes", "Behemoth"), f.switches);
    }

    @Test
    void tooCloseOrNotWorkingNoBreak() throws Exception {
        BotConfig c = behemoth("Invokes");
        Sim sim = new Sim(c, 308, 5_700, 2_600);
        SpawnMemory mem = SpawnMemory.inMemory();
        BehemothModule m = new BehemothModule(sim.ctx, mem);
        long t0 = m.wallMs();
        mem.killed(308, 4_700, 3_900, t0 - 10 * MIN); // due in 5 min
        Fake f = new Fake(c, m);
        new BehemothBreaks(f.bot(), () -> t0).tick();
        assertTrue(f.switches.isEmpty(), "5 min: shorter than a break");
        mem.killed(308, 4_700, 3_900, t0 - MIN);
        f.working.set(false);
        new BehemothBreaks(f.bot(), () -> t0).tick();
        assertTrue(f.switches.isEmpty(), "dead, repairing, fleeing: no switch");
    }

    @Test
    void anotherSwitchMeanwhileEndsTheBreakUntouched() throws Exception {
        BotConfig c = behemoth("Invokes");
        Sim sim = new Sim(c, 308, 5_700, 2_600);
        SpawnMemory mem = SpawnMemory.inMemory();
        BehemothModule m = new BehemothModule(sim.ctx, mem);
        long t0 = m.wallMs();
        mem.killed(308, 4_700, 3_900, t0 - MIN);
        Fake f = new Fake(c, m);
        AtomicLong now = new AtomicLong(t0);
        BehemothBreaks b = new BehemothBreaks(f.bot(), now::get);
        b.tick();
        b.tick();
        f.name.set("Galaxy Gates Trinity"); // Trinity's daily run took over
        b.tick();
        assertFalse(b.onBreak());
        now.set(t0 + 13 * MIN);
        b.tick();
        assertEquals(List.of("Invokes"), f.switches, "Trinity leads, not switched back");
    }

    @Test
    void aConfigThatDoesNotTakeIsLeftAlone() throws Exception {
        BotConfig c = behemoth("Missing");
        Sim sim = new Sim(c, 308, 5_700, 2_600);
        SpawnMemory mem = SpawnMemory.inMemory();
        BehemothModule m = new BehemothModule(sim.ctx, mem);
        long t0 = m.wallMs();
        mem.killed(308, 4_700, 3_900, t0 - MIN);
        Fake f = new Fake(c, m);
        f.refuse = true;
        AtomicLong now = new AtomicLong(t0);
        BehemothBreaks b = new BehemothBreaks(f.bot(), now::get);
        b.tick();
        now.set(t0 + 11_000);
        b.tick();
        assertFalse(b.onBreak());
        now.set(t0 + 60_000);
        b.tick();
        assertEquals(1, f.switches.size(), "no new try for 15 min");
        assertNull(BehemothBreaks.breakConfig(BotConfig.empty()));
    }
}
