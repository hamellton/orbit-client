package orbit.app.gui.config;

import java.awt.BorderLayout;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import javax.swing.DefaultCellEditor;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import orbit.config.AccountSettings;
import orbit.config.Schedule;

/**
 * Accounts and timetable: the config of each account and its timetable (like the reference bot's time table):
 * windows "days, from, to, config"; a window with the break config is a break; outside the windows the bot is offline.
 */
final class AccountsPanel {

    /** Translated anew after a change of the window's language; the same object within one language. */
    static String BREAK() {
        return orbit.world.I18n.cached("orbit/app/gui/config/AccountsPanel.java#BREAK", () -> orbit.app.I18n.t("break"));
    }

    private final Path file;
    private final Supplier<List<String>> configs;
    private AccountSettings settings;
    private final DefaultListModel<String> names = new DefaultListModel<>();
    private final JList<String> list = new JList<>(names);
    private final JComboBox<String> config = new JComboBox<>();
    private final JCheckBox scheduleOn = new JCheckBox(orbit.app.I18n.t("Run on schedule"));
    private final JSpinner jitter = Form.number(0, 60, 1);
    private final DefaultTableModel entries = new DefaultTableModel(new Object[] {orbit.app.I18n.t("Days"), orbit.app.I18n.t("From"), orbit.app.I18n.t("To"), orbit.app.I18n.t("Config")}, 0);
    private final JTable table = new JTable(entries);
    private final JLabel now = new JLabel(" ");
    private final JComponent view;
    private String current;

    AccountsPanel(Path file, Supplier<List<String>> configs) {
        this.file = file;
        this.configs = configs;
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                select(list.getSelectedValue());
            }
        });
        table.setRowHeight(table.getRowHeight() + 4);
        // «Starter» in words in place of the leveling folder's configs (docs/LEVELING.md «Выбор «Стартер»»)
        config.setRenderer(new javax.swing.DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(javax.swing.JList<?> l, Object value, int index,
                                                                   boolean sel, boolean focus) {
                return super.getListCellRendererComponent(l, orbit.app.gui.StarterChoice.text(value, accountConfig()), index,
                        sel, focus);
            }
        });
        table.getColumnModel().getColumn(3).setCellRenderer(new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            protected void setValue(Object value) {
                super.setValue(orbit.app.gui.StarterChoice.text(value, null));
            }
        });

        JButton add = new JButton(orbit.app.I18n.t("Add"));
        add.addActionListener(e -> {
            String n = JOptionPane.showInputDialog(list, orbit.app.I18n.t("Account name (as in vault list):"));
            if (n != null && !n.isBlank() && !names.contains(n.strip())) {
                keep();
                settings = settings.with(n.strip(), new AccountSettings.Entry(null, null));
                names.addElement(n.strip());
                list.setSelectedValue(n.strip(), true);
            }
        });
        JButton remove = new JButton(orbit.app.I18n.t("Remove"));
        remove.addActionListener(e -> {
            String n = list.getSelectedValue();
            if (n != null && JOptionPane.showConfirmDialog(list, orbit.app.I18n.t("Remove settings «") + n + "»?\n"
                    + orbit.app.I18n.t("Login and password will stay."), orbit.app.I18n.t("Accounts"), JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                settings = settings.with(n, null);
                current = null;
                names.removeElement(n);
            }
        });
        JPanel left = new JPanel(new BorderLayout(0, 6));
        left.add(new JScrollPane(list), BorderLayout.CENTER);
        left.add(Form.bar(add, remove), BorderLayout.SOUTH);

        JButton addRow = new JButton(orbit.app.I18n.t("Add window"));
        addRow.addActionListener(e -> entries.addRow(new Object[] {orbit.app.I18n.t("all"), "08:00", "12:00", firstConfig()}));
        JButton removeRow = new JButton(orbit.app.I18n.t("Delete window"));
        removeRow.addActionListener(e -> {
            int r = table.getSelectedRow();
            if (r >= 0) {
                entries.removeRow(r);
            }
        });
        JButton save = new JButton(orbit.app.I18n.t("Save accounts"));
        save.addActionListener(e -> save());
        JScrollPane scroll = new JScrollPane(table);
        scroll.setPreferredSize(new java.awt.Dimension(520, 220));
        scroll.setMinimumSize(new java.awt.Dimension(240, 120));
        JComponent right = new Form()
                .section(orbit.app.I18n.t("Account config"))
                .row(orbit.app.I18n.t("Config"), config)
                .section(orbit.app.I18n.t("Schedule"))
                .row("", scheduleOn)
                .row(orbit.app.I18n.t("Spread ±, min"), jitter)
                .note(orbit.app.I18n.t("The first matching window applies; «break» and outside windows = out of game."))
                .note(orbit.app.I18n.t("Days: «all», «Mon-Fri», «Sat, Sun». Across midnight works: 22:00–02:00."))
                .wide(Form.inline(addRow, removeRow), false)
                .wide(scroll, true)
                .row("", now)
                .wide(Form.inline(save), false)
                .build(true);
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, left, right);
        split.setDividerLocation(200);
        view = split;
        reload();
    }

    JComponent view() {
        return view;
    }

    void reload() {
        try {
            settings = AccountSettings.load(file);
        } catch (IOException e) {
            settings = new AccountSettings(null);
            JOptionPane.showMessageDialog(null, orbit.app.I18n.t("Cannot read ") + file + ": " + orbit.app.I18n.phrase(e.getMessage()));
        }
        names.clear();
        settings.accounts().keySet().forEach(names::addElement);
        current = null;
        refreshConfigs();
        if (!names.isEmpty()) {
            list.setSelectedIndex(0);
        }
    }

    /** The config list changed (created, renamed, deleted). */
    void refreshConfigs() {
        Object sel = config.getSelectedItem();
        config.removeAllItems();
        config.addItem("—");
        orbit.app.gui.StarterChoice.every().forEach(config::addItem);
        choosable().forEach(config::addItem);
        config.setSelectedItem(sel == null ? "—" : sel);
        JComboBox<String> cell = new JComboBox<>();
        cell.setRenderer(config.getRenderer());
        cell.addItem(BREAK());
        orbit.app.gui.StarterChoice.every().stream().skip(1).forEach(cell::addItem); // a window names its faction
        choosable().forEach(cell::addItem);
        table.getColumnModel().getColumn(3).setCellEditor(new DefaultCellEditor(cell));
    }

    /** The configs an account may be given by hand: the leveling folder's are «Starter». */
    private List<String> choosable() {
        return orbit.app.gui.StarterChoice.withoutLeveling(configs.get());
    }

    /** The chosen account's saved config ({@code null} none). */
    private String accountConfig() {
        return current == null || settings == null ? null : settings.account(current).config();
    }

    private String firstConfig() {
        List<String> c = choosable();
        return c.isEmpty() ? BREAK() : c.getFirst();
    }

    private void select(String name) {
        if (name == null || name.equals(current)) {
            return;
        }
        if (!keep()) {
            list.setSelectedValue(current, true);
            return;
        }
        current = name;
        AccountSettings.Entry e = settings.account(name);
        config.setSelectedItem(e.config() == null ? "—"
                : orbit.app.gui.StarterChoice.shown(e.config(), orbit.app.gui.StarterChoice.every()));
        scheduleOn.setSelected(e.schedule().enabled());
        Form.set(jitter, e.schedule().jitterMinutes());
        entries.setRowCount(0);
        for (Schedule.Entry s : e.schedule().entries()) {
            entries.addRow(new Object[] {Days.text(s.days()), s.from(), s.to(), s.isBreak() ? BREAK()
                    : orbit.app.gui.StarterChoice.shown(s.config(), orbit.app.gui.StarterChoice.every().subList(1, 4))});
        }
        showNow();
    }

    /** Puts the form of the current account into {@link #settings}; false (with a message) on bad input. */
    private boolean keep() {
        if (current == null) {
            return true;
        }
        if (table.isEditing()) {
            table.getCellEditor().stopCellEditing();
        }
        try {
            List<Schedule.Entry> list = new ArrayList<>();
            for (int r = 0; r < entries.getRowCount(); r++) {
                String cfg = String.valueOf(entries.getValueAt(r, 3));
                if (orbit.app.gui.StarterChoice.is(cfg)) {
                    cfg = orbit.app.gui.StarterChoice.resolve(cfg, current, null); // the faction's start config
                }
                list.add(new Schedule.Entry(Days.parse(String.valueOf(entries.getValueAt(r, 0))),
                        time(entries.getValueAt(r, 1)), time(entries.getValueAt(r, 2)), BREAK().equals(cfg) ? null : cfg));
            }
            Object c = config.getSelectedItem();
            String chosen = "—".equals(c) || c == null ? null : orbit.app.gui.StarterChoice.resolve(c, current, accountConfig());
            if (chosen == null && orbit.app.gui.StarterChoice.is(c)) {
                throw new IllegalArgumentException(orbit.app.I18n.t("the account's faction is not known yet: choose «Starter» of its faction"));
            }
            settings = settings.with(current, settings.account(current).withConfig(chosen)
                    .withSchedule(new Schedule(scheduleOn.isSelected(), list, Form.intOf(jitter))));
            return true;
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(view, orbit.app.I18n.t("Schedule «") + current + "»: " + orbit.app.I18n.phrase(e.getMessage()), orbit.app.I18n.t("Accounts"),
                    JOptionPane.WARNING_MESSAGE);
            return false;
        }
    }

    /** «8:00» → «08:00»; refuses what is not a time. */
    private static String time(Object v) {
        String t = String.valueOf(v).strip();
        if (t.matches("\\d:\\d\\d")) {
            t = "0" + t;
        }
        try {
            java.time.LocalTime.parse(t);
        } catch (java.time.DateTimeException e) {
            throw new IllegalArgumentException(orbit.app.I18n.t("time «") + v + orbit.app.I18n.t("» — must be HH:MM"));
        }
        return t;
    }

    private void showNow() {
        if (current == null) {
            now.setText(" ");
            return;
        }
        Schedule.Decision d = settings.account(current).decide(LocalDateTime.now(), current.hashCode());
        String until = d.until() == null ? "" : orbit.app.I18n.t(" until ") + d.until().toLocalDate() + " " + d.until().toLocalTime().withNano(0);
        now.setText(d.online() ? orbit.app.I18n.t("Now: ") + d.config() + until : orbit.app.I18n.t("Now: not in game") + until);
    }

    boolean save() {
        if (!keep()) {
            return false;
        }
        try {
            settings.save(file);
            showNow();
            return true;
        } catch (IOException e) {
            JOptionPane.showMessageDialog(view, orbit.app.I18n.t("Cannot save ") + file + ": " + orbit.app.I18n.phrase(e.getMessage()));
            return false;
        }
    }

    /** Unsaved account edits. */
    boolean dirty() {
        if (!keep()) {
            return true;
        }
        try {
            return !settings.equals(AccountSettings.load(file));
        } catch (IOException e) {
            return true;
        }
    }
}
