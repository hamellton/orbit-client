package orbit.app.gui.deck;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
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

class DeckViewTest {

    /** A manager with fixed accounts that writes down what the look asked of it. */
    static class FakeHost implements DeckView.Host {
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
        public void pause(String account, boolean on) {
            asked.add((on ? "pause " : "continue ") + account);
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
        public JComponent liveMap(String account) {
            return new javax.swing.JPanel();
        }

        @Override
        public JComponent minimap(String account) {
            return new javax.swing.JPanel();
        }

        final List<JComponent> dropped = new ArrayList<>();
        boolean closeTab = true;

        @Override
        public boolean closeAccountTab(String account) {
            asked.add("closeTab " + account);
            return closeTab;
        }

        final List<JComponent> accountViews = new ArrayList<>();

        @Override
        public JComponent accountView(String account) {
            JComponent v = new javax.swing.JPanel();
            accountViews.add(v);
            return v;
        }

        @Override
        public void dropView(JComponent view) {
            dropped.add(view);
        }

        @Override
        public java.util.Map<String, String> cardKinds() {
            return java.util.Map.of("PET", "P.E.T.");
        }

        final List<List<String>> overviews = new ArrayList<>();

        @Override
        public JComponent overview(List<String> accounts, java.util.function.Consumer<String> open) {
            overviews.add(List.copyOf(accounts));
            javax.swing.JPanel p = new javax.swing.JPanel();
            p.setName("overview");
            return p;
        }

        @Override
        public JComponent card(String account, String kind) {
            return new javax.swing.JPanel();
        }

        @Override
        public void retheme() {
            asked.add("retheme");
        }

        @Override
        public void fixWindow(boolean ibot) {
            asked.add("fix " + ibot);
        }

        @Override
        public AccountDetails details(String account) {
            return new AccountDetails(true, 800, 1000, 500, 1000, 120, 2000, 1,
                    List.of(List.of("Credits", "100", "50", "1 000")), List.of(List.of("MCB-50", "1 113 049")),
                    List.of(List.of("α", "0/34", "5")));
        }
    }

    static AccountRow row(String name, String group, boolean running, String problem) {
        return new AccountRow(name, name, "ge1", group, "Palladium", running ? "collecting" : "Stopped", running ? "5-3" : "",
                running ? 0.8 : -1, running ? 1_000 : -1, running ? 5_000_000 : -1, running ? 0 : -1,
                running ? "01:00:00" : "", running ? "In game" : "Stopped", Color.GREEN, running, problem, false, running, running);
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
    void theChosenLookIsKeptAndAnUnknownOneIsClassic(@TempDir Path dir) throws Exception {
        Path file = dir.resolve("ui-view.properties");
        assertEquals(ViewMode.DECK, ViewMode.read(file), "nothing chosen yet: Classic (Deck)");
        ViewMode.write(file, ViewMode.DECK);
        assertEquals(ViewMode.DECK, ViewMode.read(file));
        ViewMode.write(file, ViewMode.RADAR);
        assertEquals(ViewMode.RADAR, ViewMode.read(file));
        Files.writeString(file, "view=fancy\n");
        assertEquals(ViewMode.DECK, ViewMode.read(file), "a look this build does not know: Classic (Deck)");
        assertEquals(ViewMode.DECK, ViewMode.of(" NEW "), "kept before the looks had names");
        assertEquals(ViewMode.RADAR, ViewMode.of("classic"), "the old look's first code");
        assertEquals("Board", ViewMode.RADAR.label());
        assertEquals("Classic", ViewMode.DECK.label());
        assertEquals("iBot", ViewMode.IBOT.label());
        assertEquals(ViewMode.DECK, ViewMode.of("deck"));
    }

    @Test
    void theAccountsAreSectionsOfTheirGroupsWithProblemsFirstAndNoGroupLast() {
        DeckView v = new DeckView(host());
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
    void theAccountShowsItsLoginBesideANameThatDiffers() {
        FakeHost h = host();
        h.rows.replaceAll(r -> r.name().equals("pal-b") ? new AccountRow("pal-b", "PilotB", r.server(), r.group(), r.config(),
                r.doing(), r.map(), r.hp(), r.uridiumPerHour(), r.creditsPerHour(), r.deaths(), r.session(), r.state(),
                r.color(), r.running(), r.problem(), r.paused(), r.canPause(), r.started()) : r);
        DeckView v = new DeckView(h);
        try {
            AccountsPage p = v.accounts();
            javax.swing.JTable t = p.table();
            int b = lines(p).indexOf("pal-b");
            int a = lines(p).indexOf("pal-a");
            String nameB = ((javax.swing.JLabel) t.prepareRenderer(t.getCellRenderer(b, 0), b, 0)).getText();
            String nameA = ((javax.swing.JLabel) t.prepareRenderer(t.getCellRenderer(a, 0), a, 0)).getText();
            assertTrue(nameB.contains("PilotB · GE1"), nameB);
            assertTrue(!nameA.contains(" · "), "the login is the name: not repeated — " + nameA);
            p.searchForTest("pilotb");
            assertEquals(List.of("# Palladium", "pal-b"), lines(p), "found by the login");
        } finally {
            v.dispose();
        }
    }

    @Test
    void aSelectedHeadingPicksItsWholeGroupForTheButtons() {
        DeckView v = new DeckView(host());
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
    void theTilesKeepTheListsOrderAndShowProblemsFirstWhenChosen() {
        FakeHost h = host();
        DeckView v = new DeckView(h);
        try {
            TilesPage t = v.tiles();
            t.filters(false, false); // every account (by default only the running ones)
            assertEquals(List.of("pal-a", "pal-b", "gate-a", "loose"), t.shownNames(), "by default the list's own order");
            h.rows.replaceAll(r -> r.name().equals("pal-a") ? row("pal-a", "Palladium", false, "Stopped — a problem") : r);
            t.refresh();
            assertEquals(List.of("pal-a", "pal-b", "gate-a", "loose"), t.shownNames(), "a state changed: the tiles keep their places");
            t.order(TilesPage.Order.PROBLEMS_FIRST);
            assertEquals("pal-a", t.shownNames().getFirst(), "problems first when chosen");
            h.rows.replaceAll(r -> r.name().equals("pal-a") ? row("pal-a", "Palladium", true, null) : r);
            t.refresh();
            assertEquals(4, t.shownNames().size());
            t.problemsOnly(true);
            assertEquals(List.of("pal-b"), t.shownNames());
            t.problemsOnly(false);
            t.order(TilesPage.Order.NAME);
            assertEquals(List.of("gate-a", "loose", "pal-a", "pal-b"), t.shownNames());
            assertTrue(t.redrawing());
            assertFalse(t.shipCardShown("gate-a"), "M: no iBot card");
            t.size(TilesPage.Size.L);
            assertTrue(t.shipCardShown("gate-a"), "L: the iBot card under the map");
            t.size(TilesPage.Size.S);
            assertFalse(t.shipCardShown("gate-a"));
        } finally {
            v.dispose();
        }
        assertFalse(v.tiles().redrawing(), "left: the maps are not redrawn any more");
    }

    @Test
    void theIbotWindowKeepsTheAccountTheDoingAndTheButtonsAndPutsEveryColumnBack() {
        DeckView v = new DeckView(host());
        try {
            javax.swing.JTable t = v.accounts().table();
            assertEquals(10, t.getColumnCount());
            v.accounts().compact(true);
            assertEquals(3, t.getColumnCount(), "account, doing, buttons");
            assertEquals(AccountsPage.C_ACTIONS, t.getColumnModel().getColumn(2).getModelIndex());
            v.accounts().compact(false);
            assertEquals(10, t.getColumnCount());
            for (int i = 0; i < 10; i++) {
                assertEquals(i, t.getColumnModel().getColumn(i).getModelIndex(), "each in its own place again");
            }
            v.tiles().size(TilesPage.Size.L);
            v.tiles().compact(true);
            assertTrue(v.tiles().shipCardShown("gate-a"), "the iBot window keeps the size chosen (one column)");
            v.tiles().size(TilesPage.Size.S);
            assertFalse(v.tiles().shipCardShown("gate-a"), "S chosen there: S");
            v.tiles().compact(false);
        } finally {
            v.dispose();
        }
    }

    @Test
    void theIbotLookIsDeckInTheNarrowWindowAndDeckStaysAsItWas() {
        FakeHost h = host();
        DeckView deck = new DeckView(h);
        try {
            assertFalse(deck.ibot());
            assertEquals(10, deck.accounts().table().getColumnCount(), "Deck: the whole table");
            assertTrue(h.asked.contains("fix false"), "Deck: a free window");
        } finally {
            deck.dispose();
        }
        FakeHost h2 = host();
        DeckView ibot = new DeckView(h2, true);
        try {
            assertTrue(ibot.ibot());
            assertEquals(3, ibot.accounts().table().getColumnCount(), "iBot: account, doing, buttons");
            assertTrue(h2.asked.contains("fix true"), "iBot: the window fixed at its size");
            assertEquals(Boolean.TRUE, ibot.component().getClientProperty("deck.evenTabs"));
        } finally {
            ibot.dispose();
        }
        assertEquals(ViewMode.IBOT, ViewMode.of("ibot"));
        assertEquals("iBot", ViewMode.IBOT.label());
    }

    @Test
    void theAccountsTableShowsTheColumnsThatFitAtEveryWidthInTheirOrder() throws Exception {
        // on the Swing thread, as in the program (the resize events run there too)
        javax.swing.SwingUtilities.invokeAndWait(this::columnsAtEveryWidth);
    }

    private void columnsAtEveryWidth() {
        DeckView v = new DeckView(host());
        try {
            JComponent page = v.accounts().component();
            int last = Integer.MAX_VALUE;
            for (int width : new int[] {1500, 1100, 900, 700, 500, 360}) {
                page.setSize(width, 700);
                for (int pass = 0; pass < 3; pass++) {
                    lay(page);
                }
                v.accounts().fitColumns();
                javax.swing.JTable t = v.accounts().table();
                int n = t.getColumnCount();
                assertTrue(n <= last, width + ": no more columns than at a wider window");
                assertTrue(n >= 3, width + ": the account, what it does and the buttons always");
                for (int i = 1; i < n; i++) {
                    assertTrue(t.getColumnModel().getColumn(i - 1).getModelIndex() < t.getColumnModel().getColumn(i).getModelIndex(),
                            width + ": in their order");
                }
                last = n;
            }
            assertEquals(3, last, "a very narrow window: the three");
            page.setSize(1500, 700);
            lay(page);
            v.accounts().fitColumns();
            assertEquals(10, v.accounts().table().getColumnCount(), "wide again: every column back");
        } finally {
            v.dispose();
        }
    }

    @Test
    void evenTabsAreAllOfOneWidthNoneStretchedToTheRow() {
        DeckView v = new DeckView(host());
        try {
            v.open("pal-a");
            javax.swing.JTabbedPane tabs = (javax.swing.JTabbedPane) v.component();
            tabs.putClientProperty("deck.evenTabs", true);
            tabs.setSize(430, 800);
            tabs.doLayout();
            for (int i = 0; i < tabs.getTabCount(); i++) {
                assertEquals(DeckView.EVEN_TAB, tabs.getBoundsAt(i).width, tabs.getTitleAt(i));
            }
        } finally {
            v.dispose();
        }
    }

    @Test
    void aNarrowerWindowGivesFewerColumnsNotTilesCutOff() {
        DeckView v = new DeckView(host());
        try {
            JComponent page = v.tiles().component();
            for (int width : new int[] {1500, 700}) {
                page.setSize(width, 900);
                for (int pass = 0; pass < 3; pass++) {
                    lay(page);
                }
                for (java.awt.Component tile : v.tiles().tilesForTest()) {
                    java.awt.Point at = javax.swing.SwingUtilities.convertPoint(tile.getParent(), tile.getLocation(), page);
                    assertTrue(at.x + tile.getWidth() <= width, "width " + width + ": a tile ends at " + (at.x + tile.getWidth()));
                }
            }
        } finally {
            v.dispose();
        }
    }

    private static void lay(java.awt.Component c) {
        c.doLayout();
        if (c instanceof java.awt.Container k) {
            for (java.awt.Component x : k.getComponents()) {
                lay(x);
            }
        }
    }

    @Test
    void eachGroupHasItsTabAndAnAccountOpensInDeckItself() {
        FakeHost h = host();
        DeckView v = new DeckView(h);
        try {
            assertEquals(java.util.Set.of("Gates", "Palladium"), v.groupTabs());
            javax.swing.JTabbedPane tabs = (javax.swing.JTabbedPane) v.component();
            assertTrue(tabs.getTitleAt(2).startsWith("Gates"), tabs.getTitleAt(2));
            assertEquals("Palladium · 1", tabs.getTitleAt(3), "as Board's: the group's accounts started this run");
            assertEquals("Group «Palladium»: pal-a", tabs.getToolTipTextAt(3));

            v.open("pal-a");
            assertEquals(java.util.Set.of("pal-a"), v.accountTabs());
            assertEquals(5, tabs.getTabCount());
            assertFalse(h.asked.contains("open pal-a"), "Deck opens it itself, not Radar");
            v.open("pal-a");
            assertEquals(5, tabs.getTabCount(), "once");

            DeckView.AccountTab tab = v.accountTab("pal-a");
            tab.setSize(700, 800);
            tab.choose();
            assertTrue(tab.narrowShown(), "a narrow window: the big card of «All»");
            tab.setSize(1400, 800);
            tab.choose();
            assertTrue(tab.narrowShown(), "a wide one too: the account screen (map only keeps the account view)");

            h.rows.removeIf(r -> r.group().equals("Gates"));
            v.refresh();
            assertEquals(java.util.Set.of("Palladium"), v.groupTabs(), "a group gone: its tab too");
        } finally {
            v.dispose();
        }
        // (the big cards' totals tabs are let go too)
        assertTrue(h.dropped.containsAll(h.accountViews) && h.accountViews.size() == 1, "left: the account's view let go");
        assertTrue(v.accountTabs().isEmpty());
    }

    @Test
    void tabsComeAsBoardsDo() {
        FakeHost h = new FakeHost();
        h.rows.add(row("loose", "", false, null));
        h.rows.add(row("grp", "Gates", false, null));
        DeckView v = new DeckView(h);
        try {
            javax.swing.JTabbedPane tabs = (javax.swing.JTabbedPane) v.component();
            assertEquals(1, tabs.getTabCount(), "nothing started yet: «Accounts» only, no «All»");
            h.rows.set(0, row("loose", "", true, null));
            h.rows.set(1, row("grp", "Gates", true, null));
            v.refresh();
            List<String> titles = new ArrayList<>();
            for (int i = 0; i < tabs.getTabCount(); i++) {
                titles.add(tabs.getTitleAt(i));
            }
            assertEquals(List.of("Accounts", "All", "Gates · 1", "loose · ge1"), titles,
                    "started: «All», the group, and the ungrouped account's own tab at once (not selected)");
            assertEquals(0, tabs.getSelectedIndex());

            // the ungrouped account's ✕ stops it as Board's does; cancelled, the tab stays
            h.closeTab = false;
            v.closeForTest(tabs.getComponentAt(3));
            assertEquals(4, tabs.getTabCount(), "the stop cancelled: the tab stays");
            h.closeTab = true;
            v.closeForTest(tabs.getComponentAt(3));
            assertEquals(3, tabs.getTabCount());
            v.refresh();
            assertEquals(3, tabs.getTabCount(), "closed: not opened again by itself while it runs");
            h.rows.set(0, row("loose", "", false, null));
            v.refresh();
            h.rows.set(0, row("loose", "", true, null));
            v.refresh();
            assertEquals(4, tabs.getTabCount(), "started again: its tab is back");
        } finally {
            v.dispose();
        }
    }

    @Test
    void theNewLookStopsItsTimerWhenLeft() {
        DeckView v = new DeckView(host());
        assertNotNull(v.component());
        assertFalse(v.disposed());
        v.dispose();
        assertTrue(v.disposed(), "left: its timer is stopped, nothing of it stays at work");
    }

    @Test
    void aGroupTabShowsRadarsPageOfItsAccountsAndBackToTiles() throws Exception {
        FakeHost h = host();
        TilesPage page = new TilesPage(h, "Palladium");
        try {
            page.filters(false, false);
            page.refresh();
            page.radar(true);
            assertTrue(page.radarShown());
            assertEquals(List.of(List.of("pal-a", "pal-b")), h.overviews, "the group's accounts only");
            assertTrue(java.util.Arrays.stream(page.component().getComponents()).anyMatch(c -> "overview".equals(c.getName())));
            page.refresh();
            assertEquals(1, h.overviews.size(), "the same accounts: the page kept");
            h.rows.removeIf(r -> r.name().equals("pal-b"));
            page.refresh();
            assertEquals(List.of("pal-a"), h.overviews.getLast(), "an account gone: made anew");
            int dropped = h.dropped.size();
            page.radar(false);
            assertTrue(h.dropped.size() > dropped, "back to tiles: Radar's page let go");
            assertTrue(java.util.Arrays.stream(page.component().getComponents()).noneMatch(c -> "overview".equals(c.getName())));
        } finally {
            page.radar(false);
            page.dispose();
        }
    }

    @Test
    void aTileOfManyGivesTheWheelToThePageTheAccountScreenKeepsIt() {
        FakeHost h = host();
        ShipCard tile = new ShipCard(h, "pal-a", true);
        ShipCard screen = new ShipCard(h, "pal-a", false);
        try {
            List<javax.swing.JScrollPane> inTile = scrolls(tile);
            assertFalse(inTile.isEmpty());
            for (javax.swing.JScrollPane sp : inTile) {
                assertEquals(1, java.util.Arrays.stream(sp.getMouseWheelListeners())
                        .filter(l -> l.getClass().getName().contains("ShipCard")).count(), "only the shared wheel of ours");
            }
            assertTrue(scrolls(screen).stream().allMatch(sp -> java.util.Arrays.stream(sp.getMouseWheelListeners())
                    .noneMatch(l -> l.getClass().getName().contains("ShipCard$$Lambda") && sp.getClientProperty("deck.wheelToPage") != null)));
        } finally {
            tile.dispose();
            screen.dispose();
        }
    }

    static List<javax.swing.JScrollPane> scrolls(java.awt.Component c) {
        List<javax.swing.JScrollPane> out = new ArrayList<>();
        if (c instanceof javax.swing.JScrollPane sp) {
            out.add(sp);
        }
        if (c instanceof java.awt.Container k) {
            for (java.awt.Component x : k.getComponents()) {
                out.addAll(scrolls(x));
            }
        }
        return out;
    }

    @Test
    void theWheelScrollsTheBlockUnderARestingMouseAndThePageWhileThePageIsScrolling() throws Exception {
        javax.swing.SwingUtilities.invokeAndWait(() -> {
            javax.swing.JPanel tall = new javax.swing.JPanel();
            tall.setPreferredSize(new java.awt.Dimension(100, 2000));
            javax.swing.JScrollPane inner = new javax.swing.JScrollPane(tall);
            inner.getVerticalScrollBar().setUnitIncrement(10);
            inner.setPreferredSize(new java.awt.Dimension(150, 200));
            javax.swing.JPanel page = new javax.swing.JPanel(new java.awt.BorderLayout());
            page.add(inner, java.awt.BorderLayout.NORTH);
            javax.swing.JPanel filler = new javax.swing.JPanel();
            filler.setPreferredSize(new java.awt.Dimension(150, 3000));
            page.add(filler, java.awt.BorderLayout.CENTER);
            javax.swing.JScrollPane outer = new javax.swing.JScrollPane(page);
            outer.setSize(200, 400);
            layOut(outer);
            ShipCard.wheelToPage(page);
            javax.swing.JScrollBar in = inner.getVerticalScrollBar();
            javax.swing.JScrollBar out = outer.getVerticalScrollBar();

            inner.dispatchEvent(wheel(inner));
            assertTrue(in.getValue() > 0, "the mouse resting on the block: the block scrolls");
            assertEquals(0, out.getValue());

            int was = in.getValue();
            ShipCard.pageWheeled(); // the page is being scrolled
            inner.dispatchEvent(wheel(inner));
            assertEquals(was, in.getValue(), "a page scroll goes on over the block");
            assertTrue(out.getValue() > 0, "the page scrolled");
        });
    }

    private static java.awt.event.MouseWheelEvent wheel(java.awt.Component c) {
        return new java.awt.event.MouseWheelEvent(c, java.awt.event.MouseEvent.MOUSE_WHEEL, System.currentTimeMillis(), 0,
                10, 10, 0, false, java.awt.event.MouseWheelEvent.WHEEL_UNIT_SCROLL, 3, 1);
    }

    private static void layOut(java.awt.Component c) {
        c.doLayout();
        if (c instanceof java.awt.Container k) {
            for (java.awt.Component x : k.getComponents()) {
                layOut(x);
            }
        }
    }

    @Test
    void deckOffersStarterNotTheLevelingConfigs() {
        assertTrue(AccountsPage.configText("Leveling EIC x-2").endsWith("EIC x-2"));
        assertFalse(AccountsPage.configText("Leveling EIC x-2").startsWith("Leveling"));
        assertEquals("Palladium", AccountsPage.configText("Palladium"));
        AccountRow r = row("pal-a", "Palladium", true, null);
        javax.swing.JPopupMenu m = AccountsPage.configMenu(host(), r);
        List<String> words = new ArrayList<>();
        collect(m.getComponents(), words);
        assertTrue(words.stream().anyMatch(w -> w.contains("🎓")), words.toString());
        assertTrue(words.stream().noneMatch(w -> w.startsWith("Leveling")), "no leveling config by hand: " + words);
        javax.swing.JMenu defaults = (javax.swing.JMenu) m.getComponent(0);
        assertEquals(orbit.config.ConfigStore.DEFAULT_FOLDER, defaults.getText(), "«Default» first");
        assertTrue(((javax.swing.JMenuItem) defaults.getMenuComponent(defaults.getMenuComponentCount() - 1)).getText()
                .contains("🎓"), "«Starter» last in it");
    }

    private static void collect(java.awt.Component[] parts, List<String> into) {
        for (java.awt.Component c : parts) {
            if (c instanceof javax.swing.JMenu menu) {
                into.add(menu.getText());
                collect(menu.getMenuComponents(), into);
            } else if (c instanceof javax.swing.JMenuItem it) {
                into.add(it.getText());
            }
        }
    }

    @Test
    void onlyRunningLeavesTheStartedAccountsOnTheTilesAndOnBoard() {
        FakeHost h = host();
        TilesPage page = new TilesPage(h, "Palladium");
        try {
            page.filters(false, false);
            page.refresh();
            assertEquals(2, page.tilesForTest().length);
            page.runningOnly(true);
            assertEquals(1, page.tilesForTest().length, "pal-b is stopped");
            page.radar(true);
            assertEquals(List.of("pal-a"), h.overviews.getLast(), "Board's page: the started ones only");
            page.runningOnly(false);
            assertEquals(List.of("pal-a", "pal-b"), h.overviews.getLast());
        } finally {
            page.radar(false);
            page.dispose();
        }
    }

    @Test
    void onlyRunningIsOnByDefaultAndTheChoiceIsKeptPerTab() throws Exception {
        java.util.Properties p = new java.util.Properties();
        if (Files.isRegularFile(ViewMode.FILE)) {
            try (var r = Files.newBufferedReader(ViewMode.FILE)) {
                p.load(r);
            }
        }
        p.remove("deckRunning.Palladium"); // never chosen on this tab
        Files.createDirectories(ViewMode.FILE.getParent());
        try (var w = Files.newBufferedWriter(ViewMode.FILE)) {
            p.store(w, null);
        }
        FakeHost h = host();
        TilesPage page = new TilesPage(h, "Palladium");
        try {
            page.refresh();
            assertEquals(1, page.tilesForTest().length, "by default only the running pal-a");
            page.filters(false, false);
            TilesPage again = new TilesPage(h, "Palladium");
            again.refresh();
            assertEquals(2, again.tilesForTest().length, "taken off: kept for the next start");
            again.dispose();
        } finally {
            page.filters(true, false);
            page.dispose();
        }
    }

    @Test
    void thePickerIsOnlyOnAnAccountsMapTabInASmallWindow() {
        orbit.app.gui.ViewSettings vs = orbit.app.gui.ViewSettings.shared();
        boolean was = vs.mapOnlyNow();
        DeckView v = new DeckView(host());
        try {
            vs.mapOnly();
            v.view().setSize(800, 500);
            v.applyWindow();
            assertFalse(v.pickerShown(), "the accounts' tab: its tabs, not the picker");
            v.open("pal-a");
            v.updatePicker();
            assertTrue(v.pickerShown(), "an account's map in a small window: the picker");
            assertEquals(Boolean.TRUE, ((JComponent) v.component()).getClientProperty("deck.noTabArea"), "no tab rows");
            assertNotNull(v.mapToFit(), "the account's map: the window is fitted to it");
            v.view().setSize(1400, 900);
            v.updatePicker();
            assertFalse(v.pickerShown(), "a big window: the tabs");
            v.view().setSize(800, 500);
            ((javax.swing.JTabbedPane) v.component()).setSelectedIndex(1);
            assertFalse(v.pickerShown(), "«All»: the tabs");
            ((javax.swing.JTabbedPane) v.component()).setSelectedIndex(((javax.swing.JTabbedPane) v.component()).getTabCount() - 1);
            vs.showAll();
            v.applyWindow();
            assertFalse(v.pickerShown(), "show all: the tabs");
            assertNull(v.mapToFit());
        } finally {
            if (was) {
                vs.mapOnly();
            } else {
                vs.showAll();
            }
            v.dispose();
        }
    }

    @Test
    void aGroupTabsCrossClosesItAndItComesBackWhenOneOfItsAccountsStarts() {
        FakeHost h = host();
        DeckView v = new DeckView(h);
        try {
            assertTrue(v.groupTabs().contains("Gates"));
            v.closeGroup("Gates"); // gate-a runs: stopped (the fake host agrees), the tab goes once it has stopped
            h.rows.replaceAll(r -> r.group().equals("Gates") ? row(r.name(), "Gates", false, null) : r);
            v.refresh();
            assertFalse(v.groupTabs().contains("Gates"), "closed");
            v.refresh();
            assertFalse(v.groupTabs().contains("Gates"), "stays closed while its accounts are stopped");
            h.rows.replaceAll(r -> r.group().equals("Gates") ? row(r.name(), "Gates", true, null) : r);
            v.refresh();
            assertTrue(v.groupTabs().contains("Gates"), "one of them started: back");
        } finally {
            v.dispose();
        }
    }

    @Test
    void theIBotWindowChoosesItsTabsFromThePickerOnEveryTab() {
        DeckView v = new DeckView(host(), true);
        try {
            v.view().setSize(430, 860);
            v.updatePicker();
            assertTrue(v.pickerShown(), "the accounts' tab: the picker");
            assertEquals(Boolean.TRUE, ((JComponent) v.component()).getClientProperty("deck.noTabArea"), "no tab rows");
            ((javax.swing.JTabbedPane) v.component()).setSelectedIndex(1);
            assertTrue(v.pickerShown(), "«All»: the picker");
        } finally {
            v.dispose();
        }
    }

    @Test
    void theIBotWindowKeepsTheShipAsATabOtherLooksOnTop() {
        ViewMode was = ViewMode.current();
        FakeHost h = new FakeHost() {
            @Override
            public java.util.Map<String, String> cardKinds() {
                java.util.Map<String, String> m = new java.util.LinkedHashMap<>();
                m.put("STATUS", "State");
                m.put("SHIP", "Ship");
                m.put("PET", "P.E.T.");
                return m;
            }
        };
        try {
            ViewMode.choose(ViewMode.IBOT);
            assertTrue(titles(new ShipCard(h, "pal-a")).contains("Ship"), "iBot: the ship is a tab");
            ViewMode.choose(ViewMode.DECK);
            assertFalse(titles(new ShipCard(h, "pal-a")).contains("Ship"), "Classic: the ship on top, not a tab");
        } finally {
            ViewMode.choose(was);
        }
    }

    private static List<String> titles(ShipCard card) {
        javax.swing.JTabbedPane tabs = null;
        for (java.awt.Component c : card.getComponents()) {
            if (c instanceof javax.swing.JTabbedPane t) {
                tabs = t;
            }
        }
        List<String> out = new ArrayList<>();
        for (int i = 0; tabs != null && i < tabs.getTabCount(); i++) {
            out.add(tabs.getTitleAt(i));
        }
        card.dispose();
        return out;
    }

    @Test
    void mapOnlyInTheIBotWindowShowsTheMapAloneToFitTheWindowTo() {
        orbit.app.gui.ViewSettings vs = orbit.app.gui.ViewSettings.shared();
        boolean was = vs.mapOnlyNow();
        DeckView v = new DeckView(host(), true);
        try {
            v.open("pal-a");
            DeckView.AccountTab tab = v.accountTab("pal-a");
            vs.showAll();
            v.applyWindow();
            assertTrue(tab.narrowShown(), "show all: the card");
            assertNull(v.mapToFit());
            vs.mapOnly();
            v.applyWindow();
            assertFalse(tab.narrowShown(), "map only: the map alone");
            assertNotNull(v.mapToFit(), "the iBot window is shrunk to the map's shape");
        } finally {
            if (was) {
                vs.mapOnly();
            } else {
                vs.showAll();
            }
            v.dispose();
        }
    }

    @Test
    void aStoppedAccountStartedThisRunStaysOnTheTilesAsOnBoardsAll() {
        FakeHost h = host();
        // pal-b stopped after it played this run: as Board's «All» keeps its tab, its tile stays
        h.rows.replaceAll(r -> r.name().equals("pal-b") ? new AccountRow("pal-b", "pal-b", "ge1", "Palladium", "Palladium", "Stopped", "",
                -1, -1, -1, -1, "00:10:00", "Stopped", Color.GRAY, false, null, false, false, true) : r);
        TilesPage page = new TilesPage(h, "Palladium");
        try {
            page.filters(true, false);
            page.refresh();
            assertEquals(2, page.tilesForTest().length, "pal-a running, pal-b stopped but started this run");
            h.rows.replaceAll(r -> r.name().equals("pal-b") ? row("pal-b", "Palladium", false, null) : r); // never started
            page.refresh();
            assertEquals(1, page.tilesForTest().length, "an account not started this run is not shown");
        } finally {
            page.dispose();
        }
    }

    @Test
    void aGroupsTabAppearsWhenOneOfItsAccountsIsStartedAsOnBoard() {
        FakeHost h = host();
        h.rows.add(row("idle-a", "Idle", false, null)); // a group nobody started this run
        DeckView v = new DeckView(h);
        try {
            assertFalse(v.groupTabs().contains("Idle"), "no tab before one of its accounts is started");
            h.rows.replaceAll(r -> r.name().equals("idle-a") ? row("idle-a", "Idle", true, null) : r);
            v.refresh();
            assertTrue(v.groupTabs().contains("Idle"), "started: its tab");
        } finally {
            v.dispose();
        }
    }
}
