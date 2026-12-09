package orbit.app.gui.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import orbit.config.BotConfig;
import orbit.config.Json;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** The collect tab's invisibility block ({@code modules.cloak}): read and written as the config has it. */
class CollectSectionTest {

    @BeforeAll
    static void headless() {
        System.setProperty("java.awt.headless", "true");
    }

    @Test
    void theInvisibilityIsReadAndWritten() throws Exception {
        CollectSection s = new CollectSection();
        BotConfig c = BotConfig.empty().withModuleSettings("cloak",
                (com.fasterxml.jackson.databind.node.ObjectNode) Json.MAPPER.readTree("{\"on\":true,\"source\":\"craft\"}"));
        s.load(c);
        BotConfig out = s.apply(c);
        assertEquals(true, out.modules().get("cloak").path("on").asBoolean());
        assertEquals("craft", out.modules().get("cloak").path("source").asText());
        BotConfig plain = BotConfig.empty();
        s.load(plain);
        assertFalse(s.apply(plain).modules().containsKey("cloak"), "never set and off: nothing written");
    }
}
