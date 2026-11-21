package orbit.bot.run;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import orbit.config.BotConfig;
import orbit.protocol.gen.AddBoxCommand;
import orbit.protocol.gen.CollectBoxRequest;
import orbit.protocol.gen.LegacyModule;
import org.junit.jupiter.api.Test;

/** the reference plugin's {@code BootyKeyCollectorManager}: a watched key turns its chest's collecting on and off. */
class BootyKeysTest {

    private static BotConfig config(boolean rowCollects, List<String> keys) {
        return BotConfig.empty().withModule(BotConfig.Module.PALLADIUM)
                .withGeneral(new BotConfig.General(93, null, null, null, false, false, 300, false, false))
                .withCollect(new BotConfig.Collect(Map.of("PIRATE_BOOTY_GOLD", new BotConfig.BoxRule(rowCollects, 5_500, 0)),
                        400, false, true, BotConfig.Collect.CARGO_NONE, 0, null, keys));
    }

    private static boolean collected(BotConfig c, int greenKeys) {
        Sim sim = new Sim(c, 93, 20_000, 20_000);
        LegacyModule k = new LegacyModule();
        k.message = "0|A|BK|" + greenKeys;
        sim.world.apply(k, sim.now);
        AddBoxCommand box = new AddBoxCommand();
        box.hash = "gold1";
        box.boxType = "PIRATE_BOOTY_GOLD";
        box.x = 20_200;
        box.y = 20_000;
        sim.world.apply(box, sim.now);
        BotRunner r = new BotRunner(sim.ctx, () -> false, s -> { });
        sim.run(r::tick, 4_000);
        return sim.sent.stream().anyMatch(p -> p instanceof CollectBoxRequest q && "gold1".equals(q.itemHash));
    }

    @Test
    void greenKeysOpenTheYellowChestThoughItsRowIsOff() {
        assertTrue(collected(config(false, List.of("GREEN")), 3));
    }

    @Test
    void noGreenKeysLeftTheYellowChestIsLeftThoughItsRowIsOn() {
        assertFalse(collected(config(true, List.of("GREEN")), 0));
    }

    @Test
    void anUnwatchedKeyLeavesItToTheRow() {
        // the reference bot itself never looks at keys: the row alone decides
        assertTrue(collected(config(true, List.of()), 0));
        assertFalse(collected(config(false, List.of()), 3));
    }

    @Test
    void keysAreCountedSpentWhenTheirNumberDrops() {
        Stats s = new Stats();
        s.keysSpent(Map.of("BK", 10));
        s.keysSpent(Map.of("BK", 9));
        s.keysSpent(Map.of("BK", 20));
        org.junit.jupiter.api.Assertions.assertEquals(Map.of("BK", 1), s.keysSpent(Map.of("BK", 20)),
                "one opened chest; keys bought later spend nothing");
    }

    @Test
    void ammunitionIsCountedSpentWhenItsNumberDrops() {
        Stats s = new Stats();
        s.ammoSeen(Map.of("ammunition_laser_ucb-100", 1_000.0, "ammunition_laser_rsb-75", 500.0, "drone_x", 3.0));
        s.ammoSeen(Map.of("ammunition_laser_ucb-100", 965.0, "ammunition_laser_rsb-75", 465.0));
        s.ammoSeen(Map.of("ammunition_laser_ucb-100", 1_965.0)); // a box: nothing spent
        s.ammoSeen(Map.of("ammunition_laser_ucb-100", 1_930.0));
        s.ammoSeen(Map.of("ammunition_laser_ucb-100", 0.0)); // the bar sent anew empty: no 1 930 spent at once
        org.junit.jupiter.api.Assertions.assertEquals(
                Map.of("ammunition_laser_ucb-100", 70.0, "ammunition_laser_rsb-75", 35.0), s.ammoSpent());
        Stats base = s.copy();
        s.ammoSeen(Map.of("ammunition_laser_rsb-75", 430.0));
        org.junit.jupiter.api.Assertions.assertEquals(Map.of("ammunition_laser_rsb-75", 35.0), s.since(base).ammoSpent(),
                "after a reset of the window's statistics");
    }

    @Test
    void killsAreCountedByKindWithTheirAverageFight() {
        Stats s = new Stats();
        s.killed("-=[ Cubikon ]=-", 30);
        s.killed("-=[ Cubikon ]=-", 20);
        s.killed("-=[ Protegit ]=-", 4);
        s.killed("Mindfire Behemoth", -1); // no length known
        org.junit.jupiter.api.Assertions.assertEquals(4, s.kills.get());
        org.junit.jupiter.api.Assertions.assertEquals(
                Map.of("-=[ Cubikon ]=-", 2, "-=[ Protegit ]=-", 1, "Mindfire Behemoth", 1), s.killedBy());
        org.junit.jupiter.api.Assertions.assertEquals(25.0, s.fightSeconds().get("-=[ Cubikon ]=-"));
        org.junit.jupiter.api.Assertions.assertNull(s.fightSeconds().get("Mindfire Behemoth"));
        Stats base = s.copy();
        s.killed("-=[ Cubikon ]=-", 40);
        Stats d = s.since(base);
        org.junit.jupiter.api.Assertions.assertEquals(Map.of("-=[ Cubikon ]=-", 1), d.killedBy());
        org.junit.jupiter.api.Assertions.assertEquals(40.0, d.fightSeconds().get("-=[ Cubikon ]=-"));
    }

    @Test
    void gatesAreCountedByNameAndSinceAReset() {
        Stats s = new Stats();
        s.gate("α", "done", 1);
        s.gate("α", "seconds", 600);
        s.gate("α", "deaths", 0); // nothing
        Stats base = s.copy();
        s.gate("α", "done", 1);
        s.gate("β", "lives", 2);
        org.junit.jupiter.api.Assertions.assertEquals(Map.of("α|done", 2, "α|seconds", 600, "β|lives", 2), s.gates());
        org.junit.jupiter.api.Assertions.assertEquals(Map.of("α|done", 1, "β|lives", 2), s.since(base).gates());
    }
}
