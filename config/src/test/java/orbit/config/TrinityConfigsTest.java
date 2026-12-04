package orbit.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class TrinityConfigsTest {

    @Test
    void onlyTheGateModuleWithTrinityAloneFits(@TempDir Path dir) throws IOException {
        ConfigStore store = new ConfigStore(dir, true);
        assertNull(TrinityConfigs.problem(store.load(AccountSettings.Trinity.DEFAULT_CONFIG)), "the program's own one");
        assertTrue(TrinityConfigs.problem(store.load("Galaxy Gates Zeta")).contains("more than"));
        assertEquals("module is not «Gates»", TrinityConfigs.problem(store.load("Cubikon")));
        Files.writeString(dir.resolve("off.json"),
                "{\"module\": \"GALAXY_GATE\", \"modules\": {\"gate\": {\"gates\": [{\"gate\": \"trinity\", \"on\": false}]}}}");
        assertEquals("no Trinity Trials in the gate list", TrinityConfigs.problem(store.load("off")));
        Files.writeString(dir.resolve("mine.json"),
                "{\"module\": \"GALAXY_GATE\", \"modules\": {\"gate\": {\"gates\": [\"trinity\", {\"gate\": \"alpha\", \"on\": false}]}}}");
        assertNull(TrinityConfigs.problem(store.load("mine")), "a switched-off gate beside it is no harm");
    }

    @Test
    void theAccountKeepsItsTrinityRun(@TempDir Path dir) throws IOException {
        Path f = dir.resolve("accounts.json");
        AccountSettings.Entry plain = new AccountSettings.Entry("Cubikon", null);
        new AccountSettings(null).with("a", plain).save(f);
        assertEquals(AccountSettings.Trinity.OFF, AccountSettings.load(f).account("a").trinityRun(), "off unless set");
        assertTrue(!Files.readString(f).contains("trinity"), "nothing stored while off");
        AccountSettings.Entry on = plain.withTrinity(new AccountSettings.Trinity(true, "My TT"));
        new AccountSettings(null).with("a", on).save(f);
        AccountSettings.Entry back = AccountSettings.load(f).account("a");
        assertEquals(new AccountSettings.Trinity(true, "My TT"), back.trinityRun());
        assertEquals("My TT", back.trinityRun().configName());
        assertEquals(back.trinityRun(), back.withConfig("X").withCalendar(false).trinityRun(), "other changes keep it");
        assertEquals(AccountSettings.Trinity.DEFAULT_CONFIG,
                new AccountSettings.Trinity(true, AccountSettings.Trinity.DEFAULT_CONFIG).configName());
        assertEquals(List.of("a"), List.copyOf(AccountSettings.load(f).accounts().keySet()));
    }
}
