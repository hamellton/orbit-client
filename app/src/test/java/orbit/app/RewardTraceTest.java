package orbit.app;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class RewardTraceTest {

    @Test
    void aGatesEndAndRewardsStartTheRecordOrdinaryTrafficDoesNot() {
        assertTrue(PacketJournal.rewardish(new orbit.protocol.gen.GalaxyGateBuilderGateCompleteCommand()));
        assertTrue(PacketJournal.rewardish(new orbit.protocol.gen.RewardContentCommand()));
        assertTrue(PacketJournal.rewardish(new orbit.protocol.gen.TrinityTrialsGateWindowCommand()));
        orbit.protocol.gen.LegacyModule done = new orbit.protocol.gen.LegacyModule();
        done.message = "0|A|STD|Gate completed.";
        assertTrue(PacketJournal.rewardish(done), "the game's text of a gate done");
        assertFalse(PacketJournal.rewardish(new orbit.protocol.gen.MoveCommand()), "movement: no record");
        orbit.protocol.gen.LegacyModule loot = new orbit.protocol.gen.LegacyModule();
        loot.message = "0|LM|ST|URI|10|1000";
        assertFalse(PacketJournal.rewardish(loot), "an NPC's loot line alone starts nothing (it is written inside a record)");
    }
}
