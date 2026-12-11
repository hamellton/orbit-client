package orbit.app.gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import orbit.app.gui.deck.ViewMode;
import orbit.app.update.Updater;

/**
 * The program's settings behind the gear (docs/UI.md, docs/UPDATE.md), the same in every look: the windows' language,
 * the manager's look, the theme, and the bot's own updates (the setting «Update the bot by itself», this version, the
 * newest one published, «Install now»). A change of language or theme builds the windows again and this window opens
 * again over them; a change of look keeps it open.
 */
final class SettingsDialog {

    /** What the window changes, done by the manager that shows it now. */
    interface Actions {
        void language(orbit.world.I18n.Lang lang);

        void look(ViewMode mode);

        void theme(boolean light);
    }

    private SettingsDialog() {
    }

    /** Opens the window over {@code owner}; registered to open again after a change of language or theme. */
    static JDialog show(JFrame owner, Actions actions) {
        JDialog d = build(owner, actions);
        LanguageSwitch.track(d, () -> show(owner, actions));
        d.setVisible(true);
        return d;
    }

    /** The window, laid out and not shown yet. */
    static JDialog build(JFrame owner, Actions actions) {
        JDialog d = new JDialog(owner, orbit.app.I18n.t("Settings"), false);
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = 0;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(0, 0, 10, 12);

        JComboBox<orbit.world.I18n.Lang> lang = new JComboBox<>(orbit.world.I18n.Lang.values());
        lang.setSelectedItem(orbit.app.I18n.current());
        lang.addActionListener(e -> {
            if (lang.getSelectedItem() instanceof orbit.world.I18n.Lang l && l != orbit.app.I18n.current()) {
                SwingUtilities.invokeLater(() -> actions.language(l)); // after the list has closed
            }
        });
        row(form, c, "Language · Мова · Язык", lang);

        JComboBox<ViewMode> look = new JComboBox<>(ViewMode.values());
        look.setSelectedItem(ViewMode.current());
        look.setToolTipText(orbit.app.I18n.t("The manager's look: switches at once, the accounts keep playing"));
        look.addActionListener(e -> {
            if (look.getSelectedItem() instanceof ViewMode m && m != ViewMode.current()) {
                ViewMode.choose(m);
                SwingUtilities.invokeLater(() -> actions.look(m));
            }
        });
        row(form, c, orbit.app.I18n.t("Look"), look);

        String dark = orbit.app.I18n.t("Dark");
        String light = orbit.app.I18n.t("Light");
        JComboBox<String> theme = new JComboBox<>(new String[] {dark, light});
        theme.setSelectedItem(Theme.light() ? light : dark);
        theme.addActionListener(e -> {
            boolean wantLight = light.equals(theme.getSelectedItem());
            if (wantLight != Theme.light()) {
                SwingUtilities.invokeLater(() -> actions.theme(wantLight));
            }
        });
        row(form, c, orbit.app.I18n.t("Theme"), theme);

        c.gridx = 0;
        c.gridwidth = 2;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(4, 0, 10, 0);
        form.add(new JSeparator(), c);
        c.gridy++;
        c.fill = GridBagConstraints.NONE;
        c.insets = new Insets(0, 0, 6, 0);
        JLabel head = new JLabel(orbit.app.I18n.t("Updates"));
        head.setFont(head.getFont().deriveFont(java.awt.Font.BOLD));
        form.add(head, c);
        c.gridy++;

        Updater.Status s0 = Updater.status();
        JCheckBox auto = new JCheckBox(orbit.app.I18n.t("Update the bot by itself"), Updater.auto());
        auto.setEnabled(s0.enabled());
        auto.addActionListener(e -> Updater.setAuto(auto.isSelected()));
        form.add(auto, c);
        c.gridy++;
        JLabel hint = new JLabel(Theme.wrapped(orbit.app.I18n.t("After a game patch and when a new version is out; never amid a gate, LoW or an escort: the update waits for the run's end"), 360));
        hint.setForeground(Theme.DIM);
        c.insets = new Insets(0, 0, 10, 0);
        form.add(hint, c);
        c.gridy++;

        JLabel version = new JLabel();
        JLabel published = new JLabel();
        JLabel checked = new JLabel();
        checked.setForeground(Theme.DIM);
        JButton check = new JButton(orbit.app.I18n.t("Check now"));
        check.setToolTipText(orbit.app.I18n.t("Asks the update server now instead of waiting for the next check (every 5 minutes)"));
        check.addActionListener(e -> {
            Updater.checkNow();
            check.setEnabled(false);
        });
        JButton install = new JButton(orbit.app.I18n.t("Install now"));
        install.setToolTipText(orbit.app.I18n.t("The update is installed as soon as the accounts are out of their runs"));
        install.addActionListener(e -> {
            Updater.installNow();
            install.setEnabled(false);
            install.setText(orbit.app.I18n.t("Installing…"));
        });
        c.insets = new Insets(0, 0, 4, 0);
        form.add(version, c);
        c.gridy++;
        form.add(published, c);
        c.gridy++;
        form.add(checked, c);
        c.gridy++;
        c.insets = new Insets(6, 0, 0, 0);
        JPanel updateButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        updateButtons.setOpaque(false);
        updateButtons.add(check);
        updateButtons.add(javax.swing.Box.createHorizontalStrut(8));
        updateButtons.add(install);
        form.add(updateButtons, c);
        Runnable refresh = () -> {
            Updater.Status s = Updater.status();
            version.setText(orbit.app.I18n.t("This version") + ": " + (!s.shown().isEmpty()
                    ? s.shown() : orbit.app.I18n.t("built by hand")));
            published.setText(!s.enabled() ? orbit.app.I18n.t("This build cannot update itself")
                    : s.patch() && s.available() == 0 ? orbit.app.I18n.t("The game was updated: the new version is not published yet")
                    : orbit.app.I18n.t("Available") + ": " + (s.available() > 0
                            ? orbit.app.I18n.t("version") + " " + s.availableShown() : orbit.app.I18n.t("nothing seen yet")));
            long at = Updater.checkedAt();
            String failed = Updater.checkFailed();
            checked.setText(!s.enabled() ? " "
                    : Updater.checking() ? orbit.app.I18n.t("Checking…")
                    : at == 0 ? orbit.app.I18n.t("Not checked yet")
                    : (failed != null ? orbit.app.I18n.t("Last check failed") : orbit.app.I18n.t("Last check")) + ": "
                            + java.time.LocalTime.ofInstant(java.time.Instant.ofEpochMilli(at), java.time.ZoneId.systemDefault())
                                    .withNano(0));
            check.setEnabled(s.enabled() && !Updater.checking());
            if (install.isEnabled() || !install.getText().equals(orbit.app.I18n.t("Installing…"))) {
                install.setEnabled(s.enabled() && s.newer());
            }
        };
        refresh.run();
        // the version lines follow the checks while the window is open, nothing once it is closed
        Timer timer = new Timer(2_000, e -> refresh.run());
        timer.start();
        d.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                timer.stop();
            }
        });

        JButton close = new JButton(orbit.app.I18n.t("Close"));
        close.addActionListener(e -> d.dispose());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        buttons.add(close);

        JPanel content = new JPanel(new BorderLayout(0, 14));
        content.setBorder(BorderFactory.createEmptyBorder(16, 20, 14, 20));
        content.add(form, BorderLayout.CENTER);
        content.add(buttons, BorderLayout.SOUTH);
        d.setContentPane(content);
        d.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        d.getRootPane().setDefaultButton(close);
        d.pack();
        d.setResizable(false);
        d.setLocationRelativeTo(owner);
        return d;
    }

    private static void row(JPanel form, GridBagConstraints c, String label, JComponent field) {
        c.gridx = 0;
        c.gridwidth = 1;
        form.add(new JLabel(label), c);
        c.gridx = 1;
        form.add(field, c);
        c.gridy++;
    }

    /** The gear that opens the window, for every look's bar. */
    static JButton gear(Runnable open) {
        return orbit.app.gui.deck.DeckIcons.gear(orbit.app.I18n.t("Settings: language, look, theme, updates"), open);
    }
}
