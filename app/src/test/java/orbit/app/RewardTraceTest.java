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
        orbit.protocol.gen.LegacyModule keyed = new orbit.protocol.gen.LegacyModule();
        keyed.message = "0|A|STM|msg_galaxy_gate_reward|%X%|1";
        assertTrue(PacketJournal.rewardish(keyed), "the game's text by a key");
        assertTrue(PacketJournal.rewardish(new orbit.protocol.gen.EventRewardConfirmationCommand()), "an event's reward window");
        orbit.protocol.gen.LegacyModule ore = new orbit.protocol.gen.LegacyModule();
        ore.message = "0|A|STM|auto_ore_update";
        assertFalse(PacketJournal.rewardish(ore), "a keyed text of every few seconds starts nothing");
        assertFalse(PacketJournal.rewardish(new orbit.protocol.gen.MoveCommand()), "movement: no record");
        orbit.protocol.gen.LegacyModule loot = new orbit.protocol.gen.LegacyModule();
        loot.message = "0|LM|ST|URI|10|1000";
        assertFalse(PacketJournal.rewardish(loot), "an NPC's loot line alone starts nothing (it is written inside a record)");
    }
}
