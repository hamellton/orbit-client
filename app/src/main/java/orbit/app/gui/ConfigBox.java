package orbit.app.gui;

import java.awt.Component;
import java.awt.Font;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JComboBox;
import javax.swing.JList;

/**
 * A config to choose, by folders (a flat list hid which folder a config was in): each folder a heading that cannot
 * be chosen, its configs under it indented; the chosen one
 * shown with its folder. The items are the config names themselves (unique over the folders), so callers keep
 * {@code (String) getSelectedItem()}.
 */
public final class ConfigBox extends JComboBox<String> {

    /** A heading's item: this prefix and the folder (no config name can hold it: names are letters, digits, {@code _-. }). */
    static final String HEAD = "\u0001";

    private final Map<String, String> folderOf = new HashMap<>();
    /** Items above the folders (e.g. the no-config item), shown as they are. */
    private final java.util.Set<String> plain = new java.util.HashSet<>();
    /** Items put first in the «Default» folder while filling (the «Starter» ones). */
    private List<String> inDefault = List.of();
    /** The account's config when its list offers «Starter» (its starter config, shown beside the word). */
    private String starterNow;

    public ConfigBox() {
        setMaximumRowCount(24);
        setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean sel,
                                                          boolean focus) {
                String v = value == null ? "" : value.toString();
                boolean head = v.startsWith(HEAD);
                String text;
                String category = head ? orbit.config.ConfigStore.categoryOf(v.substring(HEAD.length())) : null;
                if (StarterChoice.is(v)) {
                    text = StarterChoice.label(v, starterNow); // «Starter» for the leveling folder's configs
                } else if (category != null) {
                    text = "▸ " + orbit.app.I18n.t(category); // a sub-folder of «Default»
                } else if (head) {
                    text = folderLabel(v.substring(HEAD.length()));
                } else if (index < 0) {
                    String f = folderOf.get(v);
                    text = f == null || plain.contains(v) ? v : folderLabel(f) + "  ›  " + v;
                } else {
                    text = v;
                }
                super.getListCellRendererComponent(list, text, index, sel && !head, focus && !head);
                boolean sub = category != null
                        || !head && orbit.config.ConfigStore.categoryOf(folderOf.get(v)) != null;
                if (head) {
                    setFont(getFont().deriveFont(Font.BOLD));
                    setForeground(Theme.DIM);
                    setBorder(BorderFactory.createEmptyBorder(category != null ? 3 : 6, sub ? 16 : 4, 2, 4));
                } else if (index >= 0 && !plain.contains(v)) {
                    setBorder(BorderFactory.createEmptyBorder(1, sub ? 32 : 20, 1, 4));
                }
                return this;
            }
        });
    }

    /** The folder as the config window names it; a sub-folder of «Default» as «🔒 Default (program)  ›  Category». */
    static String folderLabel(String folder) {
        String category = orbit.config.ConfigStore.categoryOf(folder);
        String program = category == null ? folder : orbit.config.ConfigStore.DEFAULT_FOLDER;
        return folder.isEmpty() ? orbit.app.I18n.t("No folder") : orbit.config.ConfigStore.isProgramFolder(folder)
                ? "🔒 " + program + orbit.app.I18n.t(" (program)") + (category == null ? "" : "  ›  " + orbit.app.I18n.t(category))
                : "📁 " + folder;
    }

    /**
     * The list anew: {@code first} items as they are, then each folder of {@code folders} (heading, its configs); the
     * selection {@code current}, added at the end when it is in no folder.
     */
    public void fill(List<String> first, Map<String, List<String>> folders, String current) {
        removeAllItems();
        folderOf.clear();
        plain.clear();
        for (String f : first) {
            plain.add(f);
            addItem(f);
        }
        boolean defaultsHead = false;
        boolean starters = false;
        for (Map.Entry<String, List<String>> e : folders.entrySet()) {
            if (e.getValue().isEmpty()) {
                continue;
            }
            boolean plainDefault = e.getKey().equals(orbit.config.ConfigStore.DEFAULT_FOLDER);
            boolean ofDefault = orbit.config.ConfigStore.categoryOf(e.getKey()) != null || plainDefault;
            if (defaultsHead && !ofDefault && !starters) {
                starters = true;
                addDefaultsLast(); // the «Default» folder ends here
            }
            if (ofDefault && !defaultsHead) {
                defaultsHead = true; // one «Default» heading, its categories under it
                addItem(HEAD + orbit.config.ConfigStore.DEFAULT_FOLDER);
                if (plainDefault) {
                    for (String n : e.getValue()) {
                        folderOf.put(n, e.getKey());
                        addItem(n);
                    }
                    continue;
                }
            }
            addItem(HEAD + e.getKey());
            for (String n : e.getValue()) {
                folderOf.put(n, e.getKey());
                addItem(n);
            }
        }
        if (!starters) {
            addDefaultsLast(); // «Default» last of all, or none: still offered, at the end
        }
        if (current != null && !plain.contains(current) && !folderOf.containsKey(current)
                && !inDefault.contains(current)) {
            plain.add(current);
            addItem(current);
        }
        setSelectedItem(current);
    }

    /**
     * The list for choosing an account's config (docs/LEVELING.md «Выбор «Стартер»»): {@code first}, then «Starter» (one
     * item when the account's faction is known, else one per faction) in place of the leveling folder, then the other
     * folders; a starter config of the account chosen shows as «Starter · …». The chosen item is turned into a config
     * by {@link StarterChoice#resolve}.
     */
    public void fillForAccount(List<String> first, Map<String, List<String>> folders, String current, String account) {
        List<String> starters = StarterChoice.items(account, current);
        starterNow = current;
        inDefault = starters; // shown in the «Default» folder, last: not the users' main choice (user's wish 2026-12-05)
        try {
            fill(first, StarterChoice.withoutLeveling(folders), StarterChoice.leveling(current)
                    ? StarterChoice.shown(current, starters) : current);
        } finally {
            inDefault = List.of();
        }
    }

    /** The «Starter» items at the end of the «Default» folder (indented as its configs). */
    private void addDefaultsLast() {
        for (String n : inDefault) {
            folderOf.put(n, orbit.config.ConfigStore.DEFAULT_FOLDER);
            addItem(n);
        }
    }

    /** The store's folders, read now (none on an error). */
    public static Map<String, List<String>> folders() {
        try {
            return orbit.config.ConfigStore.openDefault().folders();
        } catch (java.io.IOException e) {
            return Map.of();
        }
    }

    /** A heading is never chosen: the config next to it the way the selection moves (the keys, a click). */
    @Override
    public void setSelectedItem(Object item) {
        if (item instanceof String s && s.startsWith(HEAD)) {
            int at = -1;
            for (int i = 0; i < getItemCount(); i++) {
                if (s.equals(getItemAt(i))) {
                    at = i;
                    break;
                }
            }
            int step = at >= 0 && getSelectedIndex() > at ? -1 : 1;
            for (int i = at + step; i >= 0 && i < getItemCount(); i += step) {
                String v = getItemAt(i);
                if (!v.startsWith(HEAD)) {
                    super.setSelectedItem(v);
                    return;
                }
            }
            return;
        }
        super.setSelectedItem(item);
    }
}
