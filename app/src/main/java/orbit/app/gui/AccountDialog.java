package orbit.app.gui;

import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.Arrays;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.WindowConstants;
import orbit.auth.proxy.ProxyRoute;
import orbit.config.AccountSettings;
import orbit.secrets.Account;
import orbit.secrets.ProxySpec;
import orbit.secrets.Vault;
import orbit.secrets.VaultException;

/**
 * Adds or edits an account: the vault name, website login, password, server, proxy (with a check
 * through it) and the config it runs. Secrets go only into the vault. The saved password is shown in a locked field,
 * «change» unlocks it; the dosid field holds the chosen server's website session (pasted from a browser after a captcha,
 * empty = forget it and log in by the password).
 */
final class AccountDialog {

    static final String[] SERVERS = {"int1", "int5", "int7", "int11", "int14", "ru1", "ru5", "de2", "de4", "gb1",
        "fr1", "es1", "pl3", "tr3", "us2", "mx1"};
    private static final String NO_CONFIG = "—";

    private final Vault vault;
    private final String editing;
    private final JDialog dialog;
    private final JTextField name = new JTextField(20);
    private final JTextField login = new JTextField(20);
    private final JTextField password = new JTextField(20);
    private final JCheckBox changePassword = new JCheckBox(orbit.app.I18n.t("change"));
    private final JTextField dosid = new JTextField(28);
    /** The server whose session the dosid field shows now. */
    private String dosidServer;
    private final JComboBox<String> server = new JComboBox<>(SERVERS);
    private final JPasswordField proxy = new JPasswordField(28);
    private final JCheckBox showProxy = new JCheckBox(orbit.app.I18n.t("show"));
    private final JLabel proxyResult = new JLabel(" ");
    private final ConfigBox config = new ConfigBox();
    private final javax.swing.JSpinner clickHold = new javax.swing.JSpinner(
            new javax.swing.SpinnerNumberModel(1.0, 0.0, 30.0, 0.5));
    private final JCheckBox calendar = new JCheckBox(orbit.app.I18n.t("claim the login calendar reward"), true);
    private final JCheckBox trinity = new JCheckBox(orbit.app.I18n.t("play Trinity Trials every day (free entries)"));
    private final ConfigBox trinityConfig = new ConfigBox();
    private final JLabel error = new JLabel(" ");
    private final JComboBox<ShipItem> collectShip = new JComboBox<>();
    private final JComboBox<ShipItem> sellShip = new JComboBox<>();
    private final JComboBox<ShipItem> serviceShip = new JComboBox<>();
    private int serviceInitial;
    private final JComboBox<ShipItem> startShip = new JComboBox<>();
    private int startInitial;
    private final JLabel shipsResult = new JLabel(" ");
    private final char echo;
    private boolean saved;
    /** The account's config when the dialog opened (a «Starter» kept as the starter config it plays). */
    private String savedConfig;

    private AccountDialog(java.awt.Component parent, Vault vault, String editing, boolean running) {
        this.vault = vault;
        this.editing = editing;
        dialog = new JDialog(javax.swing.SwingUtilities.getWindowAncestor(parent),
                editing == null ? orbit.app.I18n.t("New account") : orbit.app.I18n.t("Account «") + editing + "»", java.awt.Dialog.ModalityType.APPLICATION_MODAL);
        echo = proxy.getEchoChar();
        server.setEditable(true);
        error.setForeground(new java.awt.Color(0xff6b5b));
        showProxy.addActionListener(e -> proxy.setEchoChar(showProxy.isSelected() ? (char) 0 : echo));
        config.fillForAccount(java.util.List.of(NO_CONFIG), ConfigBox.folders(), NO_CONFIG, editing);
        trinityConfig.fill(java.util.List.of(), trinityFolders(), orbit.config.AccountSettings.Trinity.DEFAULT_CONFIG);
        trinity.addActionListener(e -> trinityConfig.setEnabled(trinity.isSelected()));
        trinityConfig.setEnabled(false);

        if (editing != null) {
            Account a = vault.get(editing);
            name.setText(editing);
            name.setEditable(false);
            login.setText(a.username());
            server.setSelectedItem(a.home());
            proxy.setText(a.proxy() == null ? "" : a.proxy());
            password.setText(a.password() == null ? "" : a.password());
            password.putClientProperty("JTextField.placeholderText", orbit.app.I18n.t("not set"));
            password.setEnabled(false);
            changePassword.addActionListener(e -> password.setEnabled(changePassword.isSelected()));
            dosidServer = a.home();
            dosid.setText(nullToEmpty(a.dosidFor(dosidServer)));
            server.addActionListener(e -> showDosidOf(String.valueOf(server.getSelectedItem())));
            try {
                AccountSettings.Entry entry = AccountSettings.load(AccountSettings.DEFAULT_FILE).account(editing);
                String c = entry.config();
                savedConfig = c;
                config.fillForAccount(java.util.List.of(NO_CONFIG), ConfigBox.folders(), c == null ? NO_CONFIG : c, editing);
                serviceInitial = entry.serviceShip();
                startInitial = entry.startShip();
                fillShips(entry.ships(), entry.palladium());
                clickHold.setValue(entry.clickHold() / 1000.0);
                calendar.setSelected(entry.claimsCalendar());
                AccountSettings.Trinity t = entry.trinityRun();
                trinity.setSelected(t.on());
                trinityConfig.setEnabled(t.on());
                trinityConfig.setSelectedItem(t.configName());
            } catch (java.io.IOException ignored) {
                // stays «—»
                fillShips(java.util.List.of(), null);
            }
        } else {
            fillShips(java.util.List.of(), null);
            server.setSelectedItem("int1");
            name.putClientProperty("JTextField.placeholderText", orbit.app.I18n.t("e.g. main"));
        }
        proxy.putClientProperty("JTextField.placeholderText", orbit.app.I18n.t("empty — direct"));
        dosid.putClientProperty("JTextField.placeholderText", orbit.app.I18n.t("not saved — login by the password"));

        JButton check = new JButton(orbit.app.I18n.t("Check"));
        check.addActionListener(e -> checkProxy(check));

        JPanel form = new JPanel(new GridBagLayout());
        int row = 0;
        row = row(form, row, orbit.app.I18n.t("Name"), name, orbit.app.I18n.t("The name in the bot: tab, log"));
        row = row(form, row, orbit.app.I18n.t("Login"), login, null);
        if (editing != null) {
            JPanel passwordRow = new JPanel(new BorderLayout(6, 0));
            passwordRow.add(password, BorderLayout.CENTER);
            passwordRow.add(changePassword, BorderLayout.EAST);
            row = row(form, row, orbit.app.I18n.t("Password"), passwordRow, null);
        } else {
            row = row(form, row, orbit.app.I18n.t("Password"), password, null);
        }
        row = row(form, row, orbit.app.I18n.t("Server"), server, orbit.app.I18n.t("E.g. int1 (GE1) or ru1"));
        if (editing != null) {
            row = row(form, row, "dosid", dosid, orbit.app.I18n.t(
                    "The site's session of this server (the dosid cookie from a browser logged in to it): pasted after a captcha, the bot logs in with it at its next login without the password"));
        }
        JPanel proxyRow = new JPanel(new BorderLayout(6, 0));
        proxyRow.add(proxy, BorderLayout.CENTER);
        proxyRow.add(showProxy, BorderLayout.EAST);
        row = row(form, row, orbit.app.I18n.t("Proxy"), proxyRow, orbit.app.I18n.t("socks5://login:password@host:port or host:port:login:password"));
        JPanel checkRow = new JPanel(new BorderLayout(8, 0));
        checkRow.add(check, BorderLayout.WEST);
        checkRow.add(proxyResult, BorderLayout.CENTER);
        row = row(form, row, "", checkRow, null);
        row = row(form, row, orbit.app.I18n.t("Config"), config, orbit.app.I18n.t("What the bot does in the game"));
        row = row(form, row, orbit.app.I18n.t("After a map click wait, s"), clickHold,
                orbit.app.I18n.t("The ship reached where you clicked — it waits this long, then the bot goes on (1 s by default)"));
        row = row(form, row, orbit.app.I18n.t("Calendar"), calendar,
                orbit.app.I18n.t("Once a game day the bot books the login on the site: a missed day is a lost reward"));
        row = row(form, row, "Trinity Trials", trinity,
                orbit.app.I18n.t("After 00:00 server time the bot switches to the Trinity config itself, plays the day's free entries (keys are not")
                        + orbit.app.I18n.t(" spent) and returns to the previous config. It waits for gates (Galaxy Gates, LoW, EBG) to end, stops anything else"));
        row = row(form, row, orbit.app.I18n.t("Config for Trinity"), trinityConfig,
                orbit.app.I18n.t("Only configs of the «Gates» module with Trinity Trials alone in the list; by default — «")
                        + orbit.config.AccountSettings.Trinity.DEFAULT_CONFIG + orbit.app.I18n.t("» of the program"));
        JLabel start = new JLabel(orbit.app.I18n.t("Starting"));
        start.setFont(start.getFont().deriveFont(java.awt.Font.BOLD));
        row = row(form, row, "", start, null);
        row = row(form, row, orbit.app.I18n.t("Run on"), startShip, orbit.app.I18n.t("The bot makes this ship active on the site at start")
                + orbit.app.I18n.t(" (log out, switch, log in). With two palladium ships the collecting ship comes first. «Not chosen» — the current one"));
        JLabel palladium = new JLabel(orbit.app.I18n.t("Palladium, two ships"));
        palladium.setFont(palladium.getFont().deriveFont(java.awt.Font.BOLD));
        row = row(form, row, "", palladium, null);
        row = row(form, row, orbit.app.I18n.t("Collecting ship"), collectShip, orbit.app.I18n.t("Collects palladium on 5-3"));
        row = row(form, row, orbit.app.I18n.t("Selling ship"), sellShip, orbit.app.I18n.t("Stands at the 5-2 trader and sells palladium"));
        JLabel service = new JLabel(orbit.app.I18n.t("Skylab and enrichment"));
        service.setFont(service.getFont().deriveFont(java.awt.Font.BOLD));
        row = row(form, row, "", service, null);
        row = row(form, row, orbit.app.I18n.t("Ship"), serviceShip, orbit.app.I18n.t("With a big hold (Citadel): at a quiet moment the bot switches")
                + orbit.app.I18n.t(" to it, brings ore from the Skylab, enriches and switches back (config tab «Enrichment»)"));
        JButton refresh = new JButton(orbit.app.I18n.t("Update from the site"));
        refresh.setEnabled(editing != null && !running); // a running account refreshes the list at each login
        refresh.addActionListener(e -> refreshShips(refresh));
        JPanel shipsRow = new JPanel(new BorderLayout(8, 0));
        shipsRow.add(refresh, BorderLayout.WEST);
        shipsRow.add(shipsResult, BorderLayout.CENTER);
        row = row(form, row, "", shipsRow, running ? orbit.app.I18n.t("The account is running: the list updates at each bot login")
                : orbit.app.I18n.t("Site login (no game), as the bot does: the saved login, else the password; through the account's proxy"));
        if (running) {
            JLabel note = new JLabel(orbit.app.I18n.t("Login, password and proxy — from the next start; dosid — from the next login"));
            note.setForeground(Theme.DIM);
            row = row(form, row, "", note, null);
        }
        row(form, row, "", error, null);

        JButton cancel = new JButton(orbit.app.I18n.t("Cancel"));
        cancel.addActionListener(e -> dialog.dispose());
        JButton ok = new JButton(editing == null ? orbit.app.I18n.t("Add") : orbit.app.I18n.t("Save"));
        ok.addActionListener(e -> save());
        JPanel buttons = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));
        buttons.add(cancel);
        buttons.add(ok);
        JPanel content = new JPanel(new BorderLayout(0, 8));
        content.setBorder(BorderFactory.createEmptyBorder(12, 14, 10, 14));
        content.add(form, BorderLayout.CENTER);
        content.add(buttons, BorderLayout.SOUTH);
        dialog.setContentPane(content);
        dialog.getRootPane().setDefaultButton(ok);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        dialog.pack();
        dialog.setLocationRelativeTo(parent);
    }

    /**
     * Shows the dialog and waits.
     *
     * @param editing the account to edit, {@code null} = a new one
     * @return the saved account's name, or {@code null} when cancelled
     */
    static String show(java.awt.Component parent, Vault vault, String editing, boolean running) {
        AccountDialog d = new AccountDialog(parent, vault, editing, running);
        d.dialog.setVisible(true);
        return d.saved ? d.name.getText().strip() : null;
    }

    private static int row(JPanel form, int row, String label, JComponent field, String tip) {
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 4);
        c.gridy = row;
        c.gridx = 0;
        c.anchor = GridBagConstraints.WEST;
        JLabel l = new JLabel(label);
        form.add(l, c);
        c.gridx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        form.add(field, c);
        if (tip != null) {
            l.setToolTipText(tip);
            field.setToolTipText(tip);
        }
        return row + 1;
    }

    private static String nullToEmpty(String s) {
        return s == null ? "" : s;
    }

    /** The server was changed: the field shows that server's session (a typed one for the previous server is dropped). */
    private void showDosidOf(String srv) {
        String s = srv == null ? "" : srv.strip().toLowerCase(java.util.Locale.ROOT);
        if (editing == null || s.equals(dosidServer) || !s.matches("[a-z]{2,3}\\d{1,3}")) {
            return;
        }
        Account a = vault.get(editing);
        dosidServer = s;
        dosid.setText(a == null ? "" : nullToEmpty(a.dosidFor(s)));
    }

    private String proxyText() {
        char[] p = proxy.getPassword();
        try {
            return new String(p).strip();
        } finally {
            Arrays.fill(p, '\0');
        }
    }

    /** Through the proxy to the game's site (TLS) and the public IP; no login. */
    private void checkProxy(JButton button) {
        ProxySpec spec;
        try {
            spec = ProxySpec.parse(proxyText());
        } catch (IllegalArgumentException e) {
            showResult(false, orbit.app.I18n.t("Error: ") + orbit.app.I18n.phrase(e.getMessage()));
            return;
        }
        if (spec.direct()) {
            showResult(true, orbit.app.I18n.t("No proxy — direct"));
            return;
        }
        button.setEnabled(false);
        proxyResult.setForeground(Theme.DIM);
        proxyResult.setText(orbit.app.I18n.t("Checking…"));
        new SwingWorker<String, Void>() {
            private boolean good;

            @Override
            protected String doInBackground() {
                try (ProxyRoute route = ProxyRoute.of(spec)) {
                    String text = route.check().describe();
                    good = true;
                    return text;
                } catch (java.io.IOException | RuntimeException e) {
                    return orbit.app.I18n.phrase(e.getMessage());
                }
            }

            @Override
            protected void done() {
                button.setEnabled(true);
                try {
                    showResult(good, get());
                } catch (Exception e) {
                    showResult(false, String.valueOf(orbit.app.I18n.phrase(e.getMessage())));
                }
            }
        }.execute();
    }

    private void showResult(boolean good, String text) {
        proxyResult.setForeground(good ? new java.awt.Color(0x34d399) : new java.awt.Color(0xff6b5b));
        proxyResult.setText(Theme.wrapped(text, 340));
        dialog.pack();
    }

    private void showError(String text) {
        error.setText(text.isBlank() ? " " : Theme.wrapped(text, 380));
        dialog.pack();
    }

    private void save() {
        String n = name.getText().strip();
        String user = login.getText().strip();
        String srv = String.valueOf(server.getSelectedItem()).strip().toLowerCase(java.util.Locale.ROOT);
        String proxyValue = proxyText();
        char[] pw = password.getText().toCharArray();
        try {
            if (!n.matches("[\\p{L}\\p{N}_.-]{1,64}")) {
                showError(orbit.app.I18n.t("Name: letters, digits, _ . - (up to 64)"));
                return;
            }
            if (editing == null && vault.get(n) != null) {
                showError(orbit.app.I18n.t("Account «") + n + orbit.app.I18n.t("» already exists"));
                return;
            }
            if (user.isEmpty()) {
                showError(orbit.app.I18n.t("Enter the login"));
                return;
            }
            if (!srv.matches("[a-z]{2,3}\\d{1,3}")) {
                showError(orbit.app.I18n.t("Server: e.g. int1 or ru1"));
                return;
            }
            if (trinity.isSelected()) {
                String why = trinityProblem(String.valueOf(trinityConfig.getSelectedItem()));
                if (why != null) {
                    showError(orbit.app.I18n.t("Config for Trinity: ") + why);
                    return;
                }
            }
            if (editing == null && pw.length == 0) {
                showError(orbit.app.I18n.t("Enter the password"));
                return;
            }
            ProxySpec spec;
            try {
                spec = ProxySpec.parse(proxyValue);
            } catch (IllegalArgumentException e) {
                showError(orbit.app.I18n.t("Proxy: ") + orbit.app.I18n.phrase(e.getMessage()));
                return;
            }
            String proxyStored = spec.direct() ? null : proxyValue;
            Account old = editing == null ? null : vault.get(editing);
            String pass = old == null || password.isEnabled() ? (pw.length > 0 ? new String(pw) : null) : old.password();
            if (old != null && password.isEnabled() && pass == null) {
                pass = old.password(); // «change» ticked and left empty: kept
            }
            Account a;
            if (old == null || !old.username().equals(user)) {
                a = new Account(user, pass, srv, null, proxyStored); // another login: its sessions are not ours
            } else {
                a = new Account(user, pass, old.server(), old.dosid(), proxyStored, old.dosids());
                if (!a.home().equals(srv)) {
                    a = a.withServer(srv);
                }
                String d = dosid.getText().strip();
                String shown = dosidServer == null ? srv : dosidServer;
                if (!d.equals(nullToEmpty(old.dosidFor(shown)))) {
                    a = a.withDosidFor(shown, d.isEmpty() ? null : d);
                }
            }
            AccountSettings.PalladiumShips pair = chosenShips();
            vault.put(n, a);
            vault.save();
            saveConfig(n, pair);
            saved = true;
            dialog.dispose();
        } catch (VaultException | IllegalArgumentException e) {
            showError(orbit.app.I18n.phrase(e.getMessage()));
        } finally {
            Arrays.fill(pw, '\0');
        }
    }

    private void saveConfig(String n, AccountSettings.PalladiumShips pair) {
        Object c = config.getSelectedItem();
        String cfg = c == null || NO_CONFIG.equals(c) ? null : StarterChoice.resolve(c, n, savedConfig);
        try {
            var file = AccountSettings.DEFAULT_FILE;
            var all = AccountSettings.load(file);
            var entry = all.account(n);
            var next = entry.withConfig(cfg).withPalladium(pair).withServiceShip(idOf(serviceShip))
                    .withStartShip(idOf(startShip)).withCalendar(calendar.isSelected())
                    .withTrinity(new AccountSettings.Trinity(trinity.isSelected(),
                            trinity.isSelected() || entry.trinityRun().config() != null
                                    ? String.valueOf(trinityConfig.getSelectedItem()) : null))
                    .withClickHold((int) Math.round(((Number) clickHold.getValue()).doubleValue() * 1000));
            if (!next.equals(entry) || !all.accounts().containsKey(n)) {
                all.with(n, next).save(file);
            }
        } catch (java.io.IOException e) {
            showError(orbit.app.I18n.t("Config not saved: ") + orbit.app.I18n.phrase(e.getMessage()));
        }
    }

    /** The folders with only the configs that may run Trinity Trials (module «Gates», Trinity alone on the list). */
    private static java.util.Map<String, java.util.List<String>> trinityFolders() {
        java.util.Map<String, java.util.List<String>> out = new java.util.LinkedHashMap<>();
        for (var e : ConfigBox.folders().entrySet()) {
            java.util.List<String> fit = e.getValue().stream().filter(n -> trinityProblem(n) == null).toList();
            if (!fit.isEmpty()) {
                out.put(e.getKey(), fit);
            }
        }
        return out;
    }

    /** {@code null}: the config may run Trinity Trials; else why not. */
    private static String trinityProblem(String name) {
        try {
            var store = orbit.config.ConfigStore.openDefault();
            if (name == null || !store.exists(name)) {
                return "«" + name + orbit.app.I18n.t("» does not exist");
            }
            String why = orbit.config.TrinityConfigs.problem(store.load(name));
            return why == null ? null : "«" + name + "» — " + why;
        } catch (java.io.IOException | RuntimeException e) {
            return "«" + name + orbit.app.I18n.t("» cannot be read");
        }
    }

    /** A ship in the lists: hangar number, ship and design; the site's id stays behind it. */
    private record ShipItem(int id, String label) {
        @Override
        public String toString() {
            return label;
        }
    }

    /** Translated anew after a change of the window's language; the same object within one language. */
    private static ShipItem NO_SHIP() {
        return orbit.world.I18n.cached("orbit/app/gui/AccountDialog.java#NO_SHIP", () -> new ShipItem(0, orbit.app.I18n.t("— not chosen")));
    }

    /** The lists from the known ships; a chosen id the list does not have yet is kept as a hangar with that id. */
    private void fillShips(java.util.List<AccountSettings.Ship> ships, AccountSettings.PalladiumShips chosen) {
        int collect = chosen != null ? chosen.collect() : idOf(collectShip);
        int sell = chosen != null ? chosen.sell() : idOf(sellShip);
        int service = idOf(serviceShip) != 0 ? idOf(serviceShip) : serviceInitial;
        int startOn = idOf(startShip) != 0 ? idOf(startShip) : startInitial;
        java.util.List<ShipItem> items = new java.util.ArrayList<>();
        items.add(NO_SHIP());
        for (int i = 0; i < ships.size(); i++) {
            items.add(new ShipItem(ships.get(i).id(), orbit.app.I18n.t("Hangar ") + (i + 1) + ": " + ships.get(i).label()));
        }
        for (int want : new int[] {collect, sell, service, startOn}) {
            if (want > 0 && items.stream().noneMatch(s -> s.id() == want)) {
                items.add(new ShipItem(want, orbit.app.I18n.t("hangar ") + want + orbit.app.I18n.t(" (not in the site's list)")));
            }
        }
        for (JComboBox<ShipItem> box : java.util.List.of(collectShip, sellShip, serviceShip, startShip)) {
            box.removeAllItems();
            items.forEach(box::addItem);
        }
        select(collectShip, collect);
        select(sellShip, sell);
        select(serviceShip, service);
        select(startShip, startOn);
        if (ships.isEmpty()) {
            shipsResult.setForeground(Theme.DIM);
            shipsResult.setText(editing == null ? orbit.app.I18n.t("Save the account, then open it again") : orbit.app.I18n.t("Press «Update from the site»"));
        }
    }

    private static int idOf(JComboBox<ShipItem> box) {
        ShipItem s = (ShipItem) box.getSelectedItem();
        return s == null ? 0 : s.id();
    }

    private static void select(JComboBox<ShipItem> box, int id) {
        for (int i = 0; i < box.getItemCount(); i++) {
            if (box.getItemAt(i).id() == id) {
                box.setSelectedIndex(i);
                return;
            }
        }
        box.setSelectedIndex(0);
    }

    /** The chosen pair, {@code null} for none; both or neither, and two different ships. */
    private AccountSettings.PalladiumShips chosenShips() {
        int c = idOf(collectShip);
        int s = idOf(sellShip);
        if (c == 0 && s == 0) {
            return null;
        }
        if (c == 0 || s == 0) {
            throw new IllegalArgumentException(orbit.app.I18n.t("Palladium: choose both ships — collecting and selling (or neither)"));
        }
        if (c == s) {
            throw new IllegalArgumentException(orbit.app.I18n.t("Palladium: the collecting and the selling ship must differ"));
        }
        return new AccountSettings.PalladiumShips(c, s);
    }

    /** The ships from the site by the saved login (no password, through the account's proxy). */
    private void refreshShips(JButton button) {
        button.setEnabled(false);
        shipsResult.setForeground(Theme.DIM);
        shipsResult.setText(orbit.app.I18n.t("Loading…"));
        new SwingWorker<java.util.List<AccountSettings.Ship>, Void>() {
            private String failure;

            @Override
            protected java.util.List<AccountSettings.Ship> doInBackground() {
                try {
                    return orbit.app.OrbitMain.siteShips(vault, editing);
                } catch (java.io.IOException | RuntimeException e) {
                    failure = orbit.app.I18n.phrase(e.getMessage());
                    return null;
                }
            }

            @Override
            protected void done() {
                button.setEnabled(true);
                java.util.List<AccountSettings.Ship> ships = null;
                try {
                    ships = get();
                } catch (Exception e) {
                    failure = String.valueOf(orbit.app.I18n.phrase(e.getMessage()));
                }
                if (ships == null) {
                    shipsResult.setForeground(new java.awt.Color(0xff6b5b));
                    shipsResult.setText(Theme.wrapped(orbit.app.I18n.t("Cannot load: ") + failure, 300));
                } else {
                    fillShips(ships, null);
                    shipsResult.setForeground(new java.awt.Color(0x34d399));
                    shipsResult.setText(orbit.app.I18n.t("Ships: ") + ships.size());
                }
                dialog.pack();
            }
        }.execute();
    }
}
