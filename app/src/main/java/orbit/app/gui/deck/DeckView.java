package orbit.app.gui.deck;

import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/**
 * The account manager's Deck look (docs/DECK.md): built beside Radar, never instead of it. It only reads
 * what the manager already knows and asks the manager to act; the manager itself (its timers, alerts, the accounts'
 * runners) keeps working under both looks. Its tabs: «Accounts» ({@link AccountsPage}), «All» ({@link TilesPage}).
 */
public final class DeckView {

    /**
     * What Deck reads from the manager and asks it to do. Every action is Radar's own (the same
     * dialogs, the same spreading of logins): Deck adds no second way of doing anything.
     */
    public interface Host {
        /** Every account of the vault with what the manager knows of it now, in the manager's order. */
        List<AccountRow> rows();

        /** Shows the other look at once (the choice is already kept). */
        void show(ViewMode mode);

        /** Starts these (one: at once, with a word on a refusal; several: logins spread out). */
        void start(List<String> accounts);

        /** Stops these (asks how, as Radar does). */
        void stop(List<String> accounts);

        void startAll();

        void stopAll();

        void add();

        void edit(String account);

        void remove(String account);

        void checkProxy(String account);

        void assignGroup(String account);

        /** The account's own tab (for now in Radar). */
        void openAccount(String account);

        /** Runs another config from now on and keeps it as the account's config. */
        void switchConfig(String account, String config);

        void configs();

        void lowGroup(String account);

        /** The saved start sets, as a menu. */
        javax.swing.JPopupMenu sets();

        /** The window's language choice (Radar's: changes the language without a restart). */
        JComponent languagePicker();

        /** A new minimap of the account, the program's own (as in Radar's overview); redrawn by whoever shows it. */
        JComponent minimap(String account);

        /** More of the account for the big card (its bars, totals, ammunition, gates); {@code null} none. */
        AccountDetails details(String account);
    }

    private final Host host;
    private final javax.swing.JTabbedPane tabs = new javax.swing.JTabbedPane();
    private final AccountsPage accounts;
    private final TilesPage tiles;
    private final Timer timer;
    private boolean disposed;

    public DeckView(Host host) {
        this.host = host;
        tabs.putClientProperty("JTabbedPane.tabType", "card");
        accounts = new AccountsPage(host);
        tabs.addTab(orbit.app.I18n.t("Accounts"), accounts.component());
        tiles = new TilesPage(host);
        tabs.addTab(orbit.app.I18n.t("All"), tiles.component());
        refresh();
        timer = new Timer(1_000, e -> refresh());
        timer.start();
    }

    /** The look's content, to put in the manager's frame. */
    public JComponent component() {
        return tabs;
    }

    /** Stops its timer: the look is left (another look shown, or the window built again). */
    public void dispose() {
        disposed = true;
        timer.stop();
        tiles.dispose();
    }

    boolean disposed() {
        return disposed;
    }

    AccountsPage accounts() {
        return accounts;
    }

    TilesPage tiles() {
        return tiles;
    }

    void refresh() {
        if (!disposed) {
            accounts.refresh();
            tiles.refresh();
        }
    }

    /** The look's switch, the same in both looks: choosing the other one shows it at once and keeps the choice. */
    public static JComboBox<ViewMode> switcher(ViewMode now, java.util.function.Consumer<ViewMode> show) {
        JComboBox<ViewMode> box = new JComboBox<>(ViewMode.values());
        box.setSelectedItem(now);
        box.setToolTipText(orbit.app.I18n.t("The manager's look: switches at once, the accounts keep playing"));
        box.addActionListener(e -> {
            if (box.getSelectedItem() instanceof ViewMode m && m != now) {
                ViewMode.choose(m);
                SwingUtilities.invokeLater(() -> {
                    show.accept(m); // after the list has closed
                    box.setSelectedItem(now); // this look's own switch, right again when the look comes back
                });
            }
        });
        return box;
    }
}
