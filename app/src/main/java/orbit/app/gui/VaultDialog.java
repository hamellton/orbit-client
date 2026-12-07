package orbit.app.gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import orbit.secrets.MasterPassword;
import orbit.secrets.Vault;
import orbit.secrets.VaultException;

/**
 * The master password in a window: opens the vault, or creates a new one (the password typed twice).
 * A vault without a master password, or {@code ORBIT_MASTER_PASSWORD}, opens it without asking (the password is set
 * or removed in {@link MasterPasswordDialog}). A forgotten password cannot be recovered:
 * The new-vault button keeps the old file aside and starts empty.
 */
public final class VaultDialog {

    private final Path file;
    private final JDialog dialog = new JDialog((java.awt.Frame) null, orbit.app.I18n.t("iBot — vault"), true);
    private final JLabel title = new JLabel();
    private final JLabel intro = new JLabel();
    private final JLabel where = new JLabel();
    private final JPasswordField password = new JPasswordField(24);
    private final JPasswordField repeat = new JPasswordField(24);
    private final JLabel passwordLabel = new JLabel(orbit.app.I18n.t("Master password"));
    private final JLabel repeatLabel = new JLabel(orbit.app.I18n.t("Repeat the master password"));
    private final JLabel noPasswordHint = new JLabel();
    private final JLabel error = new JLabel(" ");
    private final JButton ok = new JButton();
    private final JButton fresh = new JButton(orbit.app.I18n.t("Forgot password…"));
    private Vault vault;

    /**
     * The window (it was not clear it asks for the vault password — on macOS it came up black, only the field
     * and the exit button drawn): a title, what the password is for, the label over the field, a
     * reveal button, the main button on the right; colours set, a repaint once it is up.
     */
    private VaultDialog(Path file) {
        this.file = file;
        java.awt.Color bg = Theme.BACKGROUND;
        title.setFont(title.getFont().deriveFont(java.awt.Font.BOLD, 17f));
        title.setForeground(Theme.TEXT);
        intro.setForeground(Theme.TEXT);
        where.setForeground(Theme.DIM);
        where.setFont(where.getFont().deriveFont(11f));
        passwordLabel.setForeground(Theme.TEXT);
        repeatLabel.setForeground(Theme.TEXT);
        error.setForeground(new java.awt.Color(0xff6b5b));
        for (JPasswordField f : new JPasswordField[] {password, repeat}) {
            f.putClientProperty("JPasswordField.showRevealButton", true); // FlatLaf: the eye to see what was typed
            f.putClientProperty("JTextField.placeholderText", orbit.app.I18n.t("password"));
            f.setPreferredSize(new Dimension(360, 32));
        }

        JPanel form = new JPanel(new java.awt.GridBagLayout());
        form.setBackground(bg);
        java.awt.GridBagConstraints c = new java.awt.GridBagConstraints();
        c.gridx = 0;
        c.fill = java.awt.GridBagConstraints.HORIZONTAL;
        c.anchor = java.awt.GridBagConstraints.WEST;
        c.weightx = 1;
        c.gridy = 0;
        c.insets = new java.awt.Insets(0, 0, 6, 0);
        // the iBot head beside the title, as on the manager's bar
        javax.swing.Icon logo = AppIcon.head(36);
        if (logo != null) {
            title.setIcon(logo);
            title.setIconTextGap(12);
        }
        form.add(title, c);
        c.gridy = 1;
        c.insets = new java.awt.Insets(0, 0, 2, 0);
        form.add(intro, c);
        c.gridy = 2;
        c.insets = new java.awt.Insets(0, 0, 14, 0);
        form.add(where, c);
        c.gridy = 3;
        c.insets = new java.awt.Insets(0, 0, 4, 0);
        form.add(passwordLabel, c);
        c.gridy = 4;
        c.insets = new java.awt.Insets(0, 0, 10, 0);
        form.add(password, c);
        c.gridy = 5;
        c.insets = new java.awt.Insets(0, 0, 4, 0);
        form.add(repeatLabel, c);
        c.gridy = 6;
        c.insets = new java.awt.Insets(0, 0, 10, 0);
        form.add(repeat, c);
        c.gridy = 7;
        c.insets = new java.awt.Insets(0, 0, 8, 0);
        noPasswordHint.setForeground(Theme.DIM);
        noPasswordHint.setText(Theme.wrapped(orbit.app.I18n.t("Leave both fields empty for a vault without a master password: it opens without asking (a password can be set later in «Master password…»)."), 400));
        form.add(noPasswordHint, c);
        c.gridy = 8;
        c.insets = new java.awt.Insets(0, 0, 0, 0);
        form.add(error, c);

        JButton cancel = new JButton(orbit.app.I18n.t("Logout"));
        cancel.addActionListener(e -> dialog.dispose());
        ok.addActionListener(e -> submit());
        ok.putClientProperty("JButton.buttonType", "default");
        ok.setPreferredSize(new Dimension(120, 32));
        cancel.setPreferredSize(new Dimension(90, 32));
        fresh.setToolTipText(orbit.app.I18n.t("Create a new vault; the old one is not deleted — it is kept beside it"));
        fresh.putClientProperty("JButton.buttonType", "borderless");
        fresh.setForeground(Theme.DIM);
        fresh.addActionListener(e -> startOver());
        JPanel buttons = new JPanel(new BorderLayout());
        buttons.setBackground(bg);
        buttons.add(fresh, BorderLayout.WEST);
        JPanel right = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 8, 0));
        right.setBackground(bg);
        right.add(cancel);
        right.add(ok);
        buttons.add(right, BorderLayout.EAST);

        JPanel content = new JPanel(new BorderLayout(0, 16));
        content.setBackground(bg);
        content.setOpaque(true);
        content.setBorder(BorderFactory.createEmptyBorder(20, 22, 16, 22));
        content.add(form, BorderLayout.CENTER);
        content.add(buttons, BorderLayout.SOUTH);
        dialog.setContentPane(content);
        dialog.getRootPane().setDefaultButton(ok);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        dialog.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowOpened(java.awt.event.WindowEvent e) {
                // macOS drew the first frame black but for the focused field: everything once more when it is up
                content.revalidate();
                content.repaint();
                password.requestFocusInWindow();
            }
        });
        mode();
    }

    /**
     * Asks on the Swing thread and waits.
     *
     * @return the opened vault, or {@code null} when the window was closed
     */
    public static Vault open(Path file) throws Exception {
        Vault open = Vault.openWithoutPassword(file);
        if (open != null) {
            return open;
        }
        String env = System.getenv(MasterPassword.ENV);
        if (env != null && !env.isEmpty()) {
            try {
                return Vault.open(file, env.toCharArray());
            } catch (VaultException e) {
                // a stale variable: ask in the window
            }
        }
        AtomicReference<Vault> out = new AtomicReference<>();
        SwingUtilities.invokeAndWait(() -> {
            Theme.setup();
            VaultDialog d = new VaultDialog(file);
            d.dialog.pack();
            d.dialog.setMinimumSize(new Dimension(520, d.dialog.getHeight()));
            d.dialog.setLocationRelativeTo(null);
            d.dialog.setVisible(true); // modal: returns when closed
            out.set(d.vault);
        });
        return out.get();
    }

    private boolean creating() {
        return !Files.exists(file);
    }

    /**
     * The program's own folder when it was started from another one, else {@code null}: the vault is looked for beside the
     * folder the program runs in, and a start from its {@code bin} folder (the launcher clicked there) found none and made
     * a new, empty vault there (2026-12-06 on a test machine — the accounts seemed gone). Only for a vault that is not
     * there: the folder above (or the one above it, an {@code app\bin} layout) holding {@code local/<vault>}, or a working
     * folder named {@code bin} beside a {@code lib}.
     */
    static Path misplaced(Path file, Path workDir) {
        if (file.isAbsolute() || Files.exists(workDir.resolve(file))) {
            return null;
        }
        Path wd = workDir.toAbsolutePath().normalize();
        Path up = wd.getParent();
        for (int level = 0; level < 2 && up != null; level++, up = up.getParent()) {
            if (Files.exists(up.resolve(file))) {
                return up;
            }
        }
        Path name = wd.getFileName();
        if (name != null && name.toString().equalsIgnoreCase("bin") && wd.getParent() != null
                && Files.isDirectory(wd.getParent().resolve("lib"))) {
            return wd.getParent();
        }
        return null;
    }

    private void mode() {
        boolean create = creating();
        Path home = create ? misplaced(file, Path.of("")) : null;
        if (home != null) {
            title.setText(orbit.app.I18n.t("Started from the wrong folder"));
            intro.setText(Theme.wrapped(orbit.app.I18n.t("The program was started from ") + Path.of("").toAbsolutePath()
                    + orbit.app.I18n.t(". Its accounts are kept in ") + home
                    + orbit.app.I18n.t(": close it and start it from that folder (its start file there), not from bin. No new vault is made here."), 480));
            where.setText(orbit.app.I18n.t("File: ") + home.resolve(file));
            password.setEnabled(false);
            repeat.setVisible(false);
            repeatLabel.setVisible(false);
            noPasswordHint.setVisible(false);
            fresh.setVisible(false);
            ok.setEnabled(false);
            dialog.pack();
            return;
        }
        title.setText(create ? orbit.app.I18n.t("New iBot vault") : orbit.app.I18n.t("iBot vault"));
        intro.setText(create
                ? orbit.app.I18n.t("<html>Choose a master password: the accounts' logins, passwords and proxies will be encrypted with it.<br>")
                        + orbit.app.I18n.t("A forgotten master password cannot be recovered.</html>")
                : orbit.app.I18n.t("<html>Enter the master password to open the accounts' logins, passwords and proxies.</html>"));
        where.setText(orbit.app.I18n.t("File: ") + file.toAbsolutePath());
        repeat.setVisible(create);
        repeatLabel.setVisible(create);
        noPasswordHint.setVisible(create);
        fresh.setVisible(!create);
        ok.setText(create ? orbit.app.I18n.t("Create") : orbit.app.I18n.t("Open"));
        error.setText(" ");
        password.setText("");
        repeat.setText("");
        dialog.pack();
        password.requestFocusInWindow();
    }

    private void submit() {
        char[] p = password.getPassword();
        char[] r = repeat.getPassword();
        try {
            if (p.length == 0 && r.length == 0 && creating()) {
                createWithoutPassword();
                return;
            }
            if (p.length == 0) {
                error.setText(orbit.app.I18n.t("Enter the master password"));
                return;
            }
            if (creating() && !Arrays.equals(p, r)) {
                error.setText(orbit.app.I18n.t("The passwords do not match"));
                return;
            }
            boolean create = creating();
            Vault v = Vault.open(file, p);
            if (create) {
                v.save(); // the file exists from now on, with this password
            }
            vault = v;
            dialog.dispose();
        } catch (VaultException e) {
            error.setText(Theme.wrapped(orbit.app.I18n.phrase(e.getMessage()), 360));
            dialog.pack();
            password.selectAll();
            password.requestFocusInWindow();
        } finally {
            Arrays.fill(p, '\0');
            Arrays.fill(r, '\0');
        }
    }

    /** Both fields left empty on a new vault: after a warning, a vault that opens without asking. */
    private void createWithoutPassword() throws VaultException {
        String back = orbit.app.I18n.t("Cancel");
        String make = orbit.app.I18n.t("Create without a password");
        int answer = JOptionPane.showOptionDialog(dialog, Theme.wrapped(orbit.app.I18n.t("The vault will open without asking, and anybody who can open the program's folder can read the accounts' logins, passwords and proxies. A password can be set later in «Master password…»."), 420),
                orbit.app.I18n.t("New vault"), JOptionPane.DEFAULT_OPTION, JOptionPane.WARNING_MESSAGE, null,
                new Object[] {back, make}, make);
        if (answer != 1) {
            return;
        }
        Vault v = Vault.createWithoutPassword(file);
        v.save();
        vault = v;
        dialog.dispose();
    }

    /** The password is forgotten: move the old file aside (never delete it) and create a new vault. */
    private void startOver() {
        Path aside = file.resolveSibling(file.getFileName().toString().replaceFirst("\\.bin$", "")
                + ".old-" + java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"))
                + ".bin");
        // a forgotten password is the only reason; a mistyped one is not (2026-12-06: a vault started over by mistake, the
        // accounts kept only in the old file, which opens with the old password alone) — «Cancel» is the default
        String keep = orbit.app.I18n.t("Cancel");
        String make = orbit.app.I18n.t("Create an empty vault");
        int answer = JOptionPane.showOptionDialog(dialog, Theme.wrapped(orbit.app.I18n.t("A new vault is EMPTY: every account (logins, passwords, proxies) stays in the old file ")
                        + aside.getFileName() + orbit.app.I18n.t(" and comes back only with the OLD master password. Without it the accounts must be added again by hand. If the password was only mistyped, press Cancel and type it again."), 440),
                orbit.app.I18n.t("New vault"), JOptionPane.DEFAULT_OPTION, JOptionPane.WARNING_MESSAGE, null,
                new Object[] {keep, make}, keep);
        if (answer != 1) {
            return;
        }
        try {
            Files.move(file, aside);
        } catch (java.io.IOException e) {
            error.setText(Theme.wrapped(orbit.app.I18n.t("Cannot rename ") + file + ": " + orbit.app.I18n.phrase(e.getMessage()), 360));
            dialog.pack();
            return;
        }
        mode();
    }
}
