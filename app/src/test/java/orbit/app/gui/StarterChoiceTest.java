package orbit.app.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class StarterChoiceTest {

    @Test
    void aStarterConfigIsChosenAsStarterAndKeptAsItIs() {
        String now = "Leveling EIC x-2";
        assertTrue(StarterChoice.leveling(now));
        assertEquals(List.of(StarterChoice.AUTO), StarterChoice.items("anyone", now), "one item: it plays a starter");
        assertEquals(StarterChoice.AUTO, StarterChoice.shown(now, List.of(StarterChoice.AUTO)));
        assertEquals(now, StarterChoice.resolve(StarterChoice.AUTO, "anyone", now), "the strategist's choice kept");
        assertTrue(StarterChoice.same(StarterChoice.AUTO, now));
        assertTrue(StarterChoice.label(StarterChoice.AUTO, now).endsWith("EIC x-2"));
    }

    @Test
    void aNewAccountChoosesItsFactionAndGetsItsQuests() {
        String acc = "never-seen-" + System.nanoTime();
        assertEquals(List.of(StarterChoice.of(1), StarterChoice.of(2), StarterChoice.of(3)), StarterChoice.items(acc, "Palladium"));
        assertEquals("Leveling VRU Quests", StarterChoice.resolve(StarterChoice.of(3), acc, "Palladium"));
        assertEquals("Leveling MMO Quests", StarterChoice.resolve(StarterChoice.of(1), acc, null));
        assertNull(StarterChoice.resolve(StarterChoice.AUTO, acc, "Palladium"), "no faction known: nothing to put");
    }

    @Test
    void anotherFactionsStarterOnAStarterAccountGivesThatFactionsQuests() {
        assertEquals("Leveling MMO Quests", StarterChoice.resolve(StarterChoice.of(1), "x", "Leveling EIC x-2"));
        assertEquals("Leveling Trinity", StarterChoice.resolve(StarterChoice.of(2), "x", "Leveling Trinity"),
                "a config of every faction kept");
    }

    @Test
    void theListsOfferNoLevelingConfigByHand() {
        Map<String, List<String>> folders = ConfigBox.folders();
        assertFalse(StarterChoice.withoutLeveling(folders).containsKey(orbit.config.ConfigStore.LEVELING_FOLDER));
        List<String> names = StarterChoice.withoutLeveling(List.of("Palladium", "Leveling MMO x-1", "Leveling Trinity"));
        assertEquals(List.of("Palladium"), names);
        assertEquals("Palladium", StarterChoice.resolve("Palladium", "x", "Leveling MMO x-1"), "a config name as it is");
    }

    @Test
    void starterStandsLastInTheDefaultFolder() {
        ConfigBox box = new ConfigBox();
        Map<String, List<String>> folders = new java.util.LinkedHashMap<>();
        folders.put("Default · Gates", List.of("Galaxy Gates ABG"));
        folders.put(orbit.config.ConfigStore.LEVELING_FOLDER, List.of("Leveling EIC x-2"));
        folders.put("mine", List.of("My farm"));
        box.fillForAccount(List.of("—"), folders, "Leveling EIC x-2", "x");
        List<String> items = new java.util.ArrayList<>();
        for (int i = 0; i < box.getItemCount(); i++) {
            items.add(box.getItemAt(i));
        }
        assertEquals(List.of("—", ConfigBox.HEAD + orbit.config.ConfigStore.DEFAULT_FOLDER,
                ConfigBox.HEAD + "Default · Gates", "Galaxy Gates ABG", StarterChoice.AUTO, ConfigBox.HEAD + "mine", "My farm"),
                items, "«Starter» last in «Default»");
        assertEquals(StarterChoice.AUTO, box.getSelectedItem(), "the starter account shows as «Starter»");
    }
}
