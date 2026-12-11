package orbit.app.gui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.Icon;
import orbit.app.WorldFeed;
import orbit.world.WorldSnapshot;

/**
 * What an account is doing in one word and one colour: tab dots, header chips, overview cells (docs/UI.md «Status
 * colours»). The colour says whether all is well, not what happens in the game: green — the bot works (a fight, a death
 * and its repair, a ship change, a login are part of the game); yellow — the connection; grey — out by plan; red — it
 * needs a look (stopped by a problem, or out of the game {@link WorldFeed#STUCK_NANOS} with no reason told).
 */
enum AccountStatus {
    /** In combat: ordinary work, as «In game». */
    FIGHT(orbit.app.I18n.t("In combat"), Colors.GOOD),
    ONLINE(orbit.app.I18n.t("In game"), Colors.GOOD),
    /** Destroyed: the game goes on (the bot repairs and flies back), not an alarm. */
    DEAD(orbit.app.I18n.t("Destroyed"), Colors.GOOD),
    /** Out for a moment on the way: a login, a ship change, a map change, the login queue. */
    STARTING(orbit.app.I18n.t("Logging in"), Colors.GOOD),
    LINK_LOST(orbit.app.I18n.t("No connection"), Colors.WAIT),
    OFFLINE(orbit.app.I18n.t("Not in game"), Colors.IDLE),
    /** Stopped by a problem, or an error that keeps it out. */
    PROBLEM(orbit.app.I18n.t("Problem"), Colors.BAD),
    /** Running, out of the game too long with no reason told. */
    STUCK(orbit.app.I18n.t("Stuck"), Colors.BAD);

    /** The four colours. */
    static final class Colors {
        static final Color GOOD = new Color(0x34d399);
        static final Color WAIT = new Color(0xf59e0b);
        static final Color IDLE = new Color(0x7c8799);
        static final Color BAD = new Color(0xff6b5b);

        private Colors() {
        }
    }

    final String label;
    final Color color;

    AccountStatus(String label, Color color) {
        this.label = label;
        this.color = color;
    }

    /** A running account's status (a stopped one: {@link #OFFLINE}, or {@link #PROBLEM} with its reason). */
    static AccountStatus of(WorldFeed feed) {
        WorldSnapshot.Hero h = feed.snapshot().hero();
        if (feed.linkLost()) {
            return LINK_LOST;
        }
        WorldFeed.Away away = feed.away();
        boolean inGame = h.id() != 0 && !feed.loggedOut();
        long out = feed.outNanos(inGame, feed.now());
        if (!inGame) {
            if (away == null) {
                return out > WorldFeed.STUCK_NANOS ? STUCK : STARTING;
            }
            return switch (away) {
                case STARTING -> STARTING;
                case PLANNED -> OFFLINE;
                case RETRY -> LINK_LOST;
                case PROBLEM -> PROBLEM;
            };
        }
        if (!h.alive()) {
            return DEAD;
        }
        return h.attackTargetId() != 0 || !h.attackers().isEmpty() ? FIGHT : ONLINE;
    }

    /** Needs a look: red. */
    boolean alarm() {
        return color == Colors.BAD;
    }

    /** A dot in the status colour, for tab titles. */
    static Icon dot(java.util.function.Supplier<AccountStatus> status) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(status.get().color);
                g2.fillOval(x + 1, y + 1, 8, 8);
                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return 10;
            }

            @Override
            public int getIconHeight() {
                return 10;
            }
        };
    }
}
