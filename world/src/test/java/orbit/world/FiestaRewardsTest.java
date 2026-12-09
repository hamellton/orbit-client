package orbit.world;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import orbit.protocol.gen.EventLootShowCommand;
import orbit.protocol.gen.LootProbabilityModule;
import org.junit.jupiter.api.Test;

/** Fiesta's reward lists as the log shows them (invented amounts). */
class FiestaRewardsTest {

    @Test
    void theSureItemsThenTheChances() {
        EventLootShowCommand xp = new EventLootShowCommand();
        xp.lootId = "currency_experience";
        xp.lootAmount = 10_000;
        LootProbabilityModule core = new LootProbabilityModule();
        core.lootId = "some_unknown_item";
        core.minLootAmount = 1;
        core.maxLootAmount = 3;
        core.probabilityPercentage = 0.13500001;
        String line = World.fiestaRewards(List.of(xp), List.of(core));
        assertEquals("10,000 " + ItemNames.of("currency_experience") + "; chances: 1–3 " + ItemNames.of("some_unknown_item")
                + " 0.135 %", line);
        assertEquals("", World.fiestaRewards(List.of(), List.of()));
    }
}
