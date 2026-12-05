package orbit.app.gui.v2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Color;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComponent;
import javax.swing.JPopupMenu;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class NewViewTest {

    /** A manager with fixed accounts that writes down what the look asked of it. */
    static final class FakeHost implements NewView.Host {
        final List<AccountRow> rows = new ArrayList<>();
        final List<String> asked = new ArrayList<>();

        @Override
        public List<AccountRow> rows() {
            return rows;
        }

        @Override
        public void show(ViewMode mode) {
            asked.add("show " + mode);
        }

        @Override
        public void start(List<String> accounts) {
            asked.add("start " + accounts);
        }

        @Override
        public void stop(List<String> accounts) {
            asked.add("stop " + accounts);
        }

        @Override
        public void startAll() {
            asked.add("startAll");
        }

        @Override
        public void stopAll() {
            asked.add("stopAll");
        }

        @Override
        public void add() {
        }

        @Override
        public void edit(String account) {
        }

        @Override
        public void remove(String account) {
        }

        @Override
        public void checkProxy(String account) {
        }

        @Override
        public void assignGroup(String account) {
        }

        @Override
        public void openAccount(String account) {
            asked.add("open " + account);
        }

        @Override
        public void switchConfig(String account, String config) {
            asked.add("config " + account + " " + config);
        }

        @Override
        public void configs() {
        }

        @Override
        public void lowGroup(String account) {
        }

        @Override
        public JPopupMenu sets() {
            return new JPopupMenu();
        }

        @Override
        public JComponent languagePicker() {
            return new javax.swing.JLabel("EN");
        }

        @Override
        public JComponent minimap(String account) {
            return new javax.swing.JPanel();
        }
    }

    static AccountRow row(String name, String group, boolean running, String problem) {
        return new AccountRow(name, "ge1", group, "Palladium", running ? "collecting" : "Stopped", running ? "5-3" : "",
                running ? 0.8 : -1, running ? 1_000 : -1, running ? 5_000_000 : -1, running ? 0 : -1,
                running ? "01:00:00" : "", running ? "In game" : "Stopped", Color.GREEN, running, problem);
    }

    static FakeHost host() {
        FakeHost h = new FakeHost();
        h.rows.add(row("pal-a", "Palladium", true, null));
        h.rows.add(row("pal-b", "Palladium", false, "Stopped — the site did not change the ship"));
        h.rows.add(row("gate-a", "Gates", true, null));
        h.rows.add(row("loose", "", false, null));
        return h;
    }

    static List<String> lines(AccountsPage p) {
        List<String> out = new ArrayList<>();
        for (AccountsPage.Line l : p.model().lines) {
            out.add(l.heading() ? "# " + l.section() : l.row().name());
        }
        return out;
    }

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
    void theAccountsAreSectionsOfTheirGroupsWithProblemsFirstAndNoGroupLast() {
        NewView v = new NewView(host());
        try {
            assertEquals(List.of("# Gates", "gate-a", "# Palladium", "pal-b", "pal-a", "# No group", "loose"),
                    lines(v.accounts()));
            v.accounts().fold("Palladium");
            assertEquals(List.of("# Gates", "gate-a", "# Palladium", "# No group", "loose"), lines(v.accounts()),
                    "a folded section keeps its heading only");
            v.accounts().showOnly(AccountsPage.Show.PROBLEMS);
            assertEquals(List.of("# Palladium"), lines(v.accounts()), "problems only (its section folded)");
            v.accounts().groupBy(AccountsPage.By.NONE);
            assertEquals(List.of("pal-b"), lines(v.accounts()), "no sections: the accounts alone");
        } finally {
            v.dispose();
        }
    }

    @Test
    void aSelectedHeadingPicksItsWholeGroupForTheButtons() {
        NewView v = new NewView(host());
        try {
            AccountsPage p = v.accounts();
            int heading = lines(p).indexOf("# Palladium");
            p.table().setRowSelectionInterval(heading, heading);
            assertEquals(List.of("pal-b", "pal-a"), p.selected());
            p.table().clearSelection();
            p.table().addRowSelectionInterval(1, 1);
            p.table().addRowSelectionInterval(lines(p).indexOf("loose"), lines(p).indexOf("loose"));
            assertEquals(List.of("gate-a", "loose"), p.selected());
            v.refresh();
            assertEquals(List.of("gate-a", "loose"), p.selected(), "the selection is kept over the refreshes");
        } finally {
            v.dispose();
        }
    }

    @Test
    void theTilesShowProblemsFirstAndStopRedrawingWhenLeft() {
        NewView v = new NewView(host());
        try {
            TilesPage t = v.tiles();
            assertEquals("pal-b", t.shownNames().getFirst(), "the account with a problem first");
            assertEquals(4, t.shownNames().size());
            t.problemsOnly(true);
            assertEquals(List.of("pal-b"), t.shownNames());
            t.problemsOnly(false);
            t.order(TilesPage.Order.NAME);
            assertEquals(List.of("gate-a", "loose", "pal-a", "pal-b"), t.shownNames());
            assertTrue(t.redrawing());
        } finally {
            v.dispose();
        }
        assertFalse(v.tiles().redrawing(), "left: the maps are not redrawn any more");
    }

    @Test
    void theNewLookStopsItsTimerWhenLeft() {
        NewView v = new NewView(host());
        assertNotNull(v.component());
        assertFalse(v.disposed());
        v.dispose();
        assertTrue(v.disposed(), "left: its timer is stopped, nothing of it stays at work");
    }
}
