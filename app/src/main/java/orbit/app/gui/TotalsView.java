package orbit.app.gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.Timer;
import orbit.app.WorldFeed;

/**
 * The account's totals as the «Totals» window shows them — income and activity, picked up, loot, usage, NPC, gates, each
 * for the session, per hour and today — in a panel of its own, for the «Totals» tab of Deck's big card (docs/DECK.md).
 * Filled anew once a second while it lives; {@link #dispose} stops that.
 */
final class TotalsView extends JPanel {

    private final Timer timer;

    TotalsView(WorldFeed feed) {
        super(new BorderLayout());
        InfoWindows.Totals t = InfoWindows.totalsParts(feed);
        t.tabs().setTabLayoutPolicy(javax.swing.JTabbedPane.WRAP_TAB_LAYOUT); // in rows, as the card's own tabs
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        top.setOpaque(false);
        top.setBorder(BorderFactory.createEmptyBorder(2, 2, 2, 2));
        t.note().setForeground(Theme.DIM);
        top.add(t.note());
        add(top, BorderLayout.NORTH);
        add(t.tabs(), BorderLayout.CENTER);
        t.refresh().run();
        timer = new Timer(1_000, e -> t.refresh().run());
        timer.start();
    }

    void dispose() {
        timer.stop();
    }
}
