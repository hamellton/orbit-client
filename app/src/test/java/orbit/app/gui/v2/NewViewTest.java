package orbit.app.gui.v2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class NewViewTest {

    @Test
    void theChosenLookIsKeptAndAnUnknownOneIsTheClassic(@TempDir Path dir) throws Exception {
        Path file = dir.resolve("ui-view.properties");
        assertEquals(ViewMode.CLASSIC, ViewMode.read(file), "nothing chosen yet: the classic look");
        ViewMode.write(file, ViewMode.NEW);
        assertEquals(ViewMode.NEW, ViewMode.read(file));
        ViewMode.write(file, ViewMode.CLASSIC);
        assertEquals(ViewMode.CLASSIC, ViewMode.read(file));
        Files.writeString(file, "view=fancy\n");
        assertEquals(ViewMode.CLASSIC, ViewMode.read(file), "a look this build does not know: the classic one");
        assertEquals(ViewMode.NEW, ViewMode.of(" NEW "));
    }

    @Test
    void theNewLookOnlyReadsTheManagerAndStopsItsTimerWhenLeft() {
        List<String> accounts = List.of("alpha", "beta", "gamma");
        NewView v = new NewView(new NewView.Host() {
            @Override
            public List<String> accounts() {
                return accounts;
            }

            @Override
            public boolean running(String account) {
                return !account.equals("gamma");
            }

            @Override
            public void show(ViewMode mode) {
            }
        });
        assertNotNull(v.component());
        String text = summary(v.component());
        assertTrue(text.contains("3") && text.contains("2"), text);
        v.dispose();
        assertTrue(v.disposed(), "left: its timer is stopped, nothing of it stays at work");
    }

    private static String summary(java.awt.Component c) {
        StringBuilder all = new StringBuilder();
        if (c instanceof javax.swing.JLabel l) {
            all.append(l.getText()).append('\n');
        }
        if (c instanceof java.awt.Container k) {
            for (java.awt.Component child : k.getComponents()) {
                all.append(summary(child));
            }
        }
        return all.toString();
    }
}
