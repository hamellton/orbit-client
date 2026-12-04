package orbit.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class LootNamesTest {

    @Test
    void namesWhatThePickerTakes() {
        assertEquals("Palladium", LootNames.of("ore_8"));
        assertEquals("Prometium", LootNames.of("ore_0"));
        assertEquals("bonus box", LootNames.of("BONUS_BOX"));
        assertEquals("ship cargo", LootNames.of("FROM_SHIP"));
        assertEquals("some new box", LootNames.of("SOME_NEW_BOX"));
    }

    @Test
    void namesTheEscortsBoxesByTheirNpc() {
        assertEquals("Mimesis box: Medic", LootNames.of("MIMESIS_AI_MEDIC_BOX"));
        assertEquals("Mimesis box: Mini Boss", LootNames.of("MIMESIS_AI_MINI_BOSS_BOX"));
        // counted under the raw name before: the day's totals carry it over
        assertEquals("Mimesis box: Mini Boss", LootNames.renamed("mimesis ai mini boss box"));
        assertEquals("ship cargo", LootNames.renamed("ship cargo"));
    }
}
