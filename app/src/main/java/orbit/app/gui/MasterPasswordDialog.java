package orbit.app.gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.Arrays;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import orbit.secrets.Vault;
import orbit.secrets.VaultException;

/**
 * The vault's master password from the manager (every look): set, change or remove it. Without a password the vault
 * opens without asking — anybody who can open the program's folder can then read the accounts' logins, passwords and
 * proxies; a password can be given back here at any time. Changing or removing an existing one needs it typed.
 */
final class MasterPasswordDialog {

    private MasterPasswordDialog() {
    }

    static void show(JFrame owner, Vault vault) {
        build(owner, vault).setVisible(true);
    }

    /** The window, laid out and not shown yet. */
    static JDialog build(JFrame owner, Vault vault) {
        boolean has = vault.hasPassword();
        JDialog d = new JDialog(owner, orbit.app.I18n.t("Master password"), true);
        JLabel state = new JLabel(Theme.wrapped(has
                ? orbit.app.I18n.t("The vault is protected by a master password: it is asked when the program starts.")
                : orbit.app.I18n.t("The vault has no master password: it opens without asking, and anybody who can open the program's folder can read the accounts' logins, passwords and proxies."), 420));
        JPasswordField current = field();
        JPasswordField next = field();
        JPasswordField repeat = field();
        JLabel error = new JLabel(" ");
        error.setForeground(new java.awt.Color(0xff6b5b));

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.WEST;
        c.weightx = 1;
        c.insets = new Insets(0, 0, 12, 0);
        form.add(state, c);
        if (has) {
            add(form, c, orbit.app.I18n.t("Current master password"), current);
        }
        add(form, c, orbit.app.I18n.t("New master password"), next);
        add(form, c, orbit.app.I18n.t("Repeat the master password"), repeat);
        c.gridy++;
        c.insets = new Insets(0, 0, 0, 0);
        form.add(error, c);

        JButton remove = new JButton(orbit.app.I18n.t("Remove the password"));
        remove.setToolTipText(orbit.app.I18n.t("The vault will open without asking; a password can be set here again at any time"));
        JButton cancel = new JButton(orbit.app.I18n.t("Cancel"));
        JButton set = new JButton(has ? orbit.app.I18n.t("Change") : orbit.app.I18n.t("Set the password"));
        set.putClientProperty("JButton.buttonType", "default");
        cancel.addActionListener(e -> d.dispose());
        remove.addActionListener(e -> {
            if (apply(d, vault, current, null, error)) {
                JOptionPane.showMessageDialog(owner, orbit.app.I18n.t("The master password is removed: the vault opens without asking."),
                        orbit.app.I18n.t("Master password"), JOptionPane.INFORMATION_MESSAGE);
            }
        });
        set.addActionListener(e -> {
            char[] a = next.getPassword();
            char[] b = repeat.getPassword();
            try {
                if (a.length == 0) {
                    error.setText(orbit.app.I18n.t("Enter the new master password"));
                    return;
                }
                if (!Arrays.equals(a, b)) {
                    error.setText(orbit.app.I18n.t("The passwords do not match"));
                    return;
                }
                if (apply(d, vault, current, a, error)) {
                    JOptionPane.showMessageDialog(owner, orbit.app.I18n.t("The master password is set: it is asked when the program starts. A forgotten master password cannot be recovered."),
                            orbit.app.I18n.t("Master password"), JOptionPane.INFORMATION_MESSAGE);
                }
            } finally {
                Arrays.fill(a, '\0');
                Arrays.fill(b, '\0');
            }
        });

        JPanel buttons = new JPanel(new BorderLayout());
        if (has) {
            buttons.add(remove, BorderLayout.WEST);
        }
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.add(cancel);
        right.add(set);
        buttons.add(right, BorderLayout.EAST);

        JPanel content = new JPanel(new BorderLayout(0, 16));
        content.setBorder(BorderFactory.createEmptyBorder(18, 20, 14, 20));
        content.add(form, BorderLayout.CENTER);
        content.add(buttons, BorderLayout.SOUTH);
        d.setContentPane(content);
        d.getRootPane().setDefaultButton(set);
        d.pack();
        d.setMinimumSize(new Dimension(480, d.getHeight()));
        d.setLocationRelativeTo(owner);
        return d;
    }

    /** Checks the current password (when there is one) and saves the new one ({@code null} = none); closes on success. */
    private static boolean apply(JDialog d, Vault vault, JPasswordField current, char[] password, JLabel error) {
        char[] now = current.getPassword();
        try {
            if (vault.hasPassword() && !vault.isPassword(now)) {
                error.setText(orbit.app.I18n.t("The current master password is wrong"));
                current.selectAll();
                current.requestFocusInWindow();
                d.pack();
                return false;
            }
            vault.setPassword(password);
            d.dispose();
            return true;
        } catch (VaultException e) {
            error.setText(Theme.wrapped(orbit.app.I18n.phrase(e.getMessage()), 360));
            d.pack();
            return false;
        } finally {
            Arrays.fill(now, '\0');
        }
    }

    private static JPasswordField field() {
        JPasswordField f = new JPasswordField(24);
        f.putClientProperty("JPasswordField.showRevealButton", true);
        f.setPreferredSize(new Dimension(360, 30));
        return f;
    }

    private static void add(JPanel form, GridBagConstraints c, String label, JComponent field) {
        c.gridy++;
        c.insets = new Insets(0, 0, 4, 0);
        form.add(new JLabel(label), c);
        c.gridy++;
        c.insets = new Insets(0, 0, 10, 0);
        form.add(field, c);
    }
}
