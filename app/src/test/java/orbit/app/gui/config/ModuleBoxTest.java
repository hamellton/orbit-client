package orbit.app.gui.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.EnumSet;
import java.util.List;
import orbit.config.BotConfig.Module;
import org.junit.jupiter.api.Test;

class ModuleBoxTest {

    @Test
    void everyModuleButTheUnsupportedHasOneCategory() {
        List<Module> shown = ModuleBox.categorized();
        EnumSet<Module> expected = EnumSet.allOf(Module.class);
        expected.remove(Module.UNSUPPORTED);
        assertEquals(expected.size(), shown.size(), "each once: " + shown);
        assertEquals(expected, EnumSet.copyOf(shown));
    }

    @Test
    void theSearchFindsByNameOrKeyInAnyCase() {
        assertEquals(List.of(Module.PALLADIUM), ModuleBox.shownFor(ConfigWindow.moduleName(Module.PALLADIUM).toUpperCase()));
        assertEquals(List.of(Module.BEHEMOTH), ModuleBox.shownFor("behem"));
        assertTrue(ModuleBox.shownFor("zzz-nothing").isEmpty());
    }

    @Test
    void itStaysAComboBoxOfTheModulesByOrdinal() {
        ModuleBox box = new ModuleBox(GeneralSection.MODULE_NAMES());
        assertEquals(Module.values().length, box.getItemCount());
        box.setSelectedIndex(Module.QUESTS.ordinal());
        assertEquals(ConfigWindow.moduleName(Module.QUESTS), box.getSelectedItem());
    }
}
