package orbit.app.gui;

import java.awt.Component;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.swing.JTabbedPane;

/**
 * The accounts' tabs by groups (docs/PLAN.md «Manager: groups»), the same in the account manager and in the bot's window:
 * after the window's own leading tabs — «All» (every account), a tab per group with accounts («Starters · 5»: their maps,
 * a click opens the account), then the accounts with a tab of their own: pinned, without a group, or opened from a card.
 * A tab is titled «account · server», its tooltip tells the pilot, group, config, goal or what it does, and the state.
 */
final class GroupedTabs {

    final JTabbedPane pane;
    /** The window's own tabs before the accounts' (the manager: «Accounts»). */
    final int lead;
    final ManagerGroups groups;
    /** The × also on accounts without a group (the manager: it stops them, as before). */
    final boolean closableUngrouped;
    final List<MainWindow.Tab> tabs = new ArrayList<>();
    final Map<String, AccountView> views = new LinkedHashMap<>();
    final Set<String> open = new LinkedHashSet<>();
    /** Group tabs closed by their × (the manager's): back when one of the group's accounts starts. */
    final Set<String> closedGroups = new LinkedHashSet<>();
    /** The group tabs' views, by group (to tell a group tab's ×). */
    private final Map<Component, String> groupTabs = new java.util.HashMap<>();
    /** The group tabs' start and stop ({@code (group, true)} start): the manager's; {@code null} — no buttons. */
    java.util.function.BiConsumer<String, Boolean> groupActions;

    GroupedTabs(JTabbedPane pane, int lead, ManagerGroups groups, boolean closableUngrouped) {
        this.pane = pane;
        this.lead = lead;
        this.groups = groups;
        this.closableUngrouped = closableUngrouped;
        unlisten = ManagerGroups.onChange(() -> javax.swing.SwingUtilities.invokeLater(() -> {
            if (retired) {
                return;
            }
            groups.reload();
            reopen();
            rebuild();
        }));
    }

    /** The window was built again (another language): these tabs are gone and listen to nothing more. */
    private boolean retired;
    private Runnable unlisten = () -> { };

    /** Every tab after the leading ones removed and its view disposed (timers, log listeners); nothing rebuilt after. */
    void retire() {
        retired = true;
        unlisten.run();
        for (int i = pane.getTabCount() - 1; i >= lead; i--) {
            Component c = pane.getComponentAt(i);
            pane.removeTabAt(i);
            if (!(c instanceof AccountView)) {
                MainWindow.disposeOverview(c);
            }
        }
        views.values().forEach(AccountView::dispose);
        views.clear();
        tabs.clear();
    }

    /** The account's name: the manager's, else the feed's (the bot's window), else its title. */
    static String nameOf(MainWindow.Tab t) {
        if (t.managed() != null) {
            return t.managed().name();
        }
        return t.feed().account() != null ? t.feed().account() : t.feed().title();
    }

    /** «name · int1»: the account and its server (the pilot's nick is in the tooltip and the header). */
    static String title(MainWindow.Tab t) {
        String server = t.feed().server();
        String name = t.feed().account();
        if (name == null) {
            return t.feed().title();
        }
        return server == null || server.isEmpty() ? name : name + " · " + server;
    }

    /** What the account is: pilot, group, config, goal or what it does now, state. */
    static String tooltip(MainWindow.Tab t, ManagerGroups groups) {
        String name = nameOf(t);
        String pilot = t.feed().snapshot().hero().name();
        StringBuilder sb = new StringBuilder("<html><b>").append(escape(name)).append("</b>");
        if (pilot != null && !pilot.isBlank()) {
            sb.append(" — ").append(escape(pilot));
        }
        if (!t.feed().server().isEmpty()) {
            sb.append(" · ").append(escape(t.feed().server()));
        }
        String g = groups.group(name);
        sb.append(orbit.app.I18n.t("<br>Group: ")).append(g == null ? "—" : escape(g));
        String config = t.config() != null ? t.config().get() : null;
        sb.append(orbit.app.I18n.t("<br>Config: ")).append(config == null ? "—" : escape(config));
        String goal = orbit.app.LevelGoals.of(name);
        if (goal == null && t.feed().runner() != null) {
            goal = orbit.world.I18n.phrase(t.feed().runner().status());
        }
        if (goal != null && !goal.isBlank()) {
            sb.append(orbit.app.I18n.t("<br>Now: ")).append(escape(goal));
        }
        sb.append(orbit.app.I18n.t("<br>State: ")).append(escape(AccountStatus.of(t.feed()).label));
        return sb.append("</html>").toString();
    }

    private static String escape(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    /** An account's tab made (once): with a tab of its own when pinned or without a group. */
    void add(MainWindow.Tab tab) {
        String name = nameOf(tab);
        if (views.containsKey(name)) {
            if (open.add(name)) {
                rebuild(); // started again: its hidden tab comes back
            }
            return;
        }
        tabs.add(tab);
        AccountView view = new AccountView(tab);
        views.put(name, view);
        open.add(name); // every started account has its own tab, a grouped one too (beside its group's tab)
        rebuild();
    }

    /** Started since the program started and not removed: Board's «All» shows it (Classic's tiles too). */
    boolean started(String name) {
        return views.containsKey(name);
    }

    /** The account gone: its view and tab. */
    void remove(String name) {
        AccountView v = views.remove(name);
        open.remove(name);
        tabs.removeIf(t -> nameOf(t).equals(name));
        if (v != null) {
            int i = pane.indexOfComponent(v);
            if (i >= 0) {
                pane.removeTabAt(i);
            }
            v.dispose();
        }
        rebuild();
    }

    /** The account's own tab opened and selected. */
    void openAccount(String name) {
        if (!views.containsKey(name)) {
            return;
        }
        if (open.add(name)) {
            rebuild();
        }
        pane.setSelectedComponent(views.get(name));
    }

    /** The account of a tab ({@code null}: an overview or the window's own). */
    String nameAt(int index) {
        if (index < 0 || index >= pane.getTabCount()) {
            return null;
        }
        Component c = pane.getComponentAt(index);
        for (var e : views.entrySet()) {
            if (e.getValue() == c) {
                return e.getKey();
            }
        }
        return null;
    }

    /** The group of a group tab ({@code null}: another tab). */
    String groupAt(int index) {
        return index < 0 || index >= pane.getTabCount() ? null : groupTabs.get(pane.getComponentAt(index));
    }

    /** A group's tab closed (its × after the stop question, or at once with nobody in game). */
    void closeGroup(String g) {
        if (closedGroups.add(g)) {
            rebuild();
        }
    }

    /** A group's tab back (one of its accounts started). */
    void showGroup(String g) {
        if (g != null && closedGroups.remove(g)) {
            rebuild();
        }
    }

    /** A grouped account's tab hidden (the account goes on); false when the account has no group. */
    boolean hide(String name) {
        if (name == null || groups.group(name) == null) {
            return false;
        }
        open.remove(name);
        groups.setPinned(name, false);
        rebuild();
        return true;
    }

    /** After the groups changed: the own tabs follow (pinned or without a group open, a newly grouped one closes). */
    void reopen() {
        // every started account keeps its own tab whatever its group; a tab hidden by its ✕ stays hidden
    }

    /** The tabs after the leading ones built again; the selected one stays selected. */
    void rebuild() {
        Component was = pane.getSelectedComponent();
        String wasTitle = pane.getSelectedIndex() >= 0 ? pane.getTitleAt(pane.getSelectedIndex()) : null;
        for (int i = pane.getTabCount() - 1; i >= lead; i--) {
            Component c = pane.getComponentAt(i);
            pane.removeTabAt(i);
            if (!(c instanceof AccountView)) {
                MainWindow.disposeOverview(c);
            }
        }
        groupTabs.clear();
        if (tabs.isEmpty()) {
            return;
        }
        List<MainWindow.Tab> all = List.copyOf(tabs);
        pane.addTab(orbit.app.I18n.t("All"), AccountStatus.dot(() -> together(all)),
                MainWindow.overview(all, i -> openAccount(nameOf(all.get(i)))));
        for (String g : groups.groups()) {
            List<MainWindow.Tab> in = tabs.stream().filter(t -> g.equals(groups.group(nameOf(t)))).toList();
            if (!in.isEmpty() && !closedGroups.contains(g)) {
                javax.swing.JComponent view = MainWindow.overview(in, i -> openAccount(nameOf(in.get(i))), groupButtons(g));
                if (groupActions != null) {
                    view.putClientProperty("JTabbedPane.tabClosable", true);
                    view.putClientProperty("JTabbedPane.tabCloseToolTipText",
                            orbit.app.I18n.t("Close the group tab (accounts in game — log out at a portal or base, or close at once)"));
                }
                groupTabs.put(view, g);
                pane.addTab(g + " · " + in.size(), AccountStatus.dot(() -> together(in)), view);
                pane.setToolTipTextAt(pane.getTabCount() - 1, orbit.app.I18n.t("Group «") + g + "»: " + String.join(", ",
                        in.stream().map(GroupedTabs::nameOf).toList()));
            }
        }
        for (MainWindow.Tab t : tabs) {
            String n = nameOf(t);
            if (open.contains(n)) {
                AccountView v = views.get(n);
                boolean grouped = groups.group(n) != null;
                v.putClientProperty("JTabbedPane.tabClosable", grouped || closableUngrouped);
                v.putClientProperty("JTabbedPane.tabCloseToolTipText", grouped
                        ? orbit.app.I18n.t("Hide tab (the account keeps running, it is on the group tab)") : orbit.app.I18n.t("Close (the account will stop)"));
                pane.addTab(title(t), AccountStatus.dot(() -> statusOf(t)), v);
                pane.setToolTipTextAt(pane.getTabCount() - 1, tooltip(t, groups));
            }
        }
        int back = was == null ? -1 : pane.indexOfComponent(was);
        if (back < 0 && wasTitle != null) {
            back = pane.indexOfTab(wasTitle);
        }
        if (back >= 0) {
            pane.setSelectedIndex(back);
        }
    }

    /** «Start group» / «Stop group» for a group's tab (none without {@link #groupActions}). */
    private javax.swing.JComponent groupButtons(String g) {
        if (groupActions == null) {
            return null;
        }
        javax.swing.JPanel p = new javax.swing.JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 6, 0));
        p.setOpaque(false);
        javax.swing.JButton start = new javax.swing.JButton(orbit.app.I18n.t("Start group"));
        start.setToolTipText(orbit.app.I18n.t("Stopped accounts of group «") + g + orbit.app.I18n.t("», logins 15–45 s apart"));
        start.addActionListener(e -> groupActions.accept(g, true));
        javax.swing.JButton stop = new javax.swing.JButton(orbit.app.I18n.t("Stop group"));
        stop.setToolTipText(orbit.app.I18n.t("Running accounts of group «") + g + orbit.app.I18n.t("»: log out at a portal or base, or close right away"));
        stop.addActionListener(e -> groupActions.accept(g, false));
        p.add(start);
        p.add(stop);
        return p;
    }

    /** One account's state: a stopped one of the manager is not in game (red when it stopped by a problem). */
    static AccountStatus statusOf(MainWindow.Tab t) {
        if (t.managed() != null && t.managed().phase() == ManagedAccount.Phase.STOPPED) {
            return t.managed().problem() != null ? AccountStatus.PROBLEM : AccountStatus.OFFLINE;
        }
        return AccountStatus.of(t.feed());
    }

    /**
     * A group's light (docs/UI.md «Status colours»): red when one of its accounts needs a look, else yellow when one has
     * lost the link, else green when at least one runs, else grey.
     */
    static AccountStatus together(List<MainWindow.Tab> in) {
        boolean playing = false;
        boolean link = false;
        for (MainWindow.Tab t : in) {
            AccountStatus s = statusOf(t);
            if (s.alarm()) {
                return AccountStatus.PROBLEM;
            }
            link |= s == AccountStatus.LINK_LOST;
            playing |= s != AccountStatus.OFFLINE;
        }
        return link ? AccountStatus.LINK_LOST : playing ? AccountStatus.ONLINE : AccountStatus.OFFLINE;
    }

    /** Each second: the titles and tooltips of the own tabs follow the game. */
    void refresh() {
        for (MainWindow.Tab t : tabs) {
            AccountView v = views.get(nameOf(t));
            int i = v == null ? -1 : pane.indexOfComponent(v);
            if (i < 0) {
                continue;
            }
            String title = title(t);
            if (!title.equals(pane.getTitleAt(i))) {
                pane.setTitleAt(i, title);
            }
            pane.setToolTipTextAt(i, tooltip(t, groups));
        }
    }
}
