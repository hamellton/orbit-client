package orbit.app.gui;

import java.awt.Component;
import java.util.List;
import javax.swing.JOptionPane;

/**
 * How to stop accounts that are in game: fly to a portal and log out (the game's way), or close at once
 * (an emergency). Accounts not in game yet are stopped at once without asking.
 */
final class StopDialog {

    enum Choice {
        PORTAL, NOW, CANCEL
    }

    private StopDialog() {
    }

    /**
     * @param inGame the names of the accounts in game now
     * @param action what follows, e.g. "and close the tab"; empty for a plain stop
     */
    static Choice ask(Component parent, String title, List<String> inGame, String action) {
        String who = inGame.size() == 1 ? "«" + inGame.getFirst() + orbit.app.I18n.t("» in game")
                : orbit.app.I18n.t("In game: ") + String.join(", ", inGame);
        String text = "<html>" + who + orbit.app.I18n.t(". How to stop") + (action.isEmpty() ? "" : " " + action) + "?<br>"
                + orbit.app.I18n.t("<b>Close now</b> — no logout, the ship may stay in space for a while.</html>");
        Object[] options = {orbit.app.I18n.t("Log out at a portal or base"), orbit.app.I18n.t("Close now"), orbit.app.I18n.t("Cancel")};
        int r = JOptionPane.showOptionDialog(parent, text, title, JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE, null, options, options[0]);
        return r == 0 ? Choice.PORTAL : r == 1 ? Choice.NOW : Choice.CANCEL;
    }

    /**
     * Stops the accounts as asked: those not in game at once, those in game as chosen in the dialog.
     *
     * @return false when cancelled
     */
    static boolean stop(Component parent, String title, List<ManagedAccount> accounts, String action) {
        List<ManagedAccount> running = accounts.stream().filter(a -> a.phase() != ManagedAccount.Phase.STOPPED).toList();
        List<String> inGame = running.stream().filter(ManagedAccount::inGame).map(ManagedAccount::name).toList();
        Choice choice = inGame.isEmpty() ? Choice.NOW : ask(parent, title, inGame, action);
        if (choice == Choice.CANCEL) {
            return false;
        }
        for (ManagedAccount a : running) {
            if (choice == Choice.PORTAL && a.inGame() && a.phase() == ManagedAccount.Phase.RUNNING) {
                a.stop();
            } else if (choice == Choice.NOW || a.phase() == ManagedAccount.Phase.RUNNING) {
                a.stopNow(); // not in game: nothing to fly or log out with
            }
            // a portal exit already under way is left to finish unless closing at once was chosen
        }
        return true;
    }
}
