package orbit.app.gui.config;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.plaf.basic.ComboPopup;
import orbit.config.BotConfig.Module;

/**
 * The config's module chooser (the config window's header): a click opens a panel with a search field and the modules
 * by category in two columns (user's wish 2026-12-05, as other bots choose a module) instead of one long list. It stays
 * a combo box of the module names by {@link Module#ordinal()}, so the window reads and listens to it as before.
 */
final class ModuleBox extends JComboBox<String> {

    /** A category's name (an English key, shown translated) and its modules, in the panel's order. */
    record Category(String name, List<Module> modules) {
    }

    /** The left column's categories, then the right one's. */
    static final List<Category> LEFT = List.of(
            new Category("Basic", List.of(Module.KILL_COLLECT, Module.KILL, Module.COLLECT, Module.PALLADIUM)),
            new Category("Missions", List.of(Module.QUESTS)));
    static final List<Category> RIGHT = List.of(
            new Category("Gates", List.of(Module.GALAXY_GATE, Module.LOW)),
            new Category("Events and bosses", List.of(Module.CUBIKON, Module.BEHEMOTH, Module.MIMESIS)));

    ModuleBox(String[] names) {
        super(names);
    }

    @Override
    public void updateUI() {
        setUI(new Ui()); // the look and feel's combo box with our panel for its popup (a theme switch keeps it)
    }

    /** The modules whose name holds {@code query} (any case; empty — all). */
    static List<Module> matching(List<Module> modules, String query) {
        String q = query == null ? "" : query.strip().toLowerCase(Locale.ROOT);
        List<Module> out = new ArrayList<>();
        for (Module m : modules) {
            if (q.isEmpty() || ConfigWindow.moduleName(m).toLowerCase(Locale.ROOT).contains(q)
                    || m.key().toLowerCase(Locale.ROOT).contains(q)) {
                out.add(m);
            }
        }
        return out;
    }

    private final class Ui extends com.formdev.flatlaf.ui.FlatComboBoxUI {
        @Override
        protected ComboPopup createPopup() {
            return new Panel();
        }
    }

    /** The panel: search on top, the categories below; a click or Enter chooses, Esc closes. */
    private final class Panel implements ComboPopup {
        private final JPopupMenu popup = new JPopupMenu();
        private final JTextField search = new JTextField();
        private final JPanel columns = new JPanel(new GridLayout(1, 2, 18, 0));
        private final JList<String> list = new JList<>(); // the combo box's own list (keys, accessibility): unused here
        private long hiddenAt;
        private List<Module> shown = List.of();

        Panel() {
            popup.setLayout(new BorderLayout(0, 8));
            popup.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(color("Component.borderColor", Color.GRAY)),
                    BorderFactory.createEmptyBorder(8, 8, 10, 8)));
            search.putClientProperty("JTextField.placeholderText", orbit.app.I18n.t("Search…"));
            search.putClientProperty("JTextField.showClearButton", true);
            search.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
                @Override
                public void insertUpdate(javax.swing.event.DocumentEvent e) {
                    fill();
                }

                @Override
                public void removeUpdate(javax.swing.event.DocumentEvent e) {
                    fill();
                }

                @Override
                public void changedUpdate(javax.swing.event.DocumentEvent e) {
                    fill();
                }
            });
            search.addKeyListener(new java.awt.event.KeyAdapter() {
                @Override
                public void keyPressed(KeyEvent e) {
                    if (e.getKeyCode() == KeyEvent.VK_ENTER && !shown.isEmpty()) {
                        choose(shown.getFirst());
                    } else if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                        hide();
                    }
                }
            });
            columns.setOpaque(false);
            popup.add(search, BorderLayout.NORTH);
            popup.add(columns, BorderLayout.CENTER);
            popup.addPopupMenuListener(new javax.swing.event.PopupMenuListener() {
                @Override
                public void popupMenuWillBecomeVisible(javax.swing.event.PopupMenuEvent e) {
                }

                @Override
                public void popupMenuWillBecomeInvisible(javax.swing.event.PopupMenuEvent e) {
                    hiddenAt = System.currentTimeMillis();
                }

                @Override
                public void popupMenuCanceled(javax.swing.event.PopupMenuEvent e) {
                }
            });
        }

        /** The columns for the search's words: the categories with a match, their modules. */
        private void fill() {
            columns.removeAll();
            List<Module> all = new ArrayList<>();
            // a column with nothing found takes no room: a search's matches stand on the left
            for (List<Category> side : List.of(LEFT, RIGHT)) {
                int before = all.size();
                JPanel col = column(side, all);
                if (all.size() > before) {
                    columns.add(col);
                }
            }
            columns.setLayout(new GridLayout(1, Math.max(1, columns.getComponentCount()), 18, 0));
            // an imported profile's unknown module: shown only while it is the chosen one
            Module now = selected();
            if (now == Module.UNSUPPORTED && !matching(List.of(now), search.getText()).isEmpty()) {
                all.add(now);
            }
            shown = all;
            if (all.isEmpty()) {
                columns.removeAll();
                JLabel none = new JLabel(orbit.app.I18n.t("Nothing found"));
                none.setForeground(color("Label.disabledForeground", Color.GRAY));
                columns.add(none);
            }
            columns.revalidate();
            columns.repaint();
            popup.pack();
        }

        private JPanel column(List<Category> categories, List<Module> all) {
            JPanel col = new JPanel();
            col.setOpaque(false);
            col.setLayout(new BoxLayout(col, BoxLayout.Y_AXIS));
            for (Category c : categories) {
                List<Module> found = matching(c.modules(), search.getText());
                if (found.isEmpty()) {
                    continue;
                }
                JLabel head = new JLabel(orbit.app.I18n.t(c.name()));
                head.setFont(head.getFont().deriveFont(Font.BOLD));
                head.setForeground(color("Component.accentColor", new Color(0x5a9fd6)));
                head.setBorder(BorderFactory.createEmptyBorder(col.getComponentCount() == 0 ? 0 : 8, 4, 3, 4));
                col.add(head);
                for (Module m : found) {
                    col.add(item(m));
                    all.add(m);
                }
            }
            col.add(javax.swing.Box.createVerticalGlue());
            return col;
        }

        /** A module's line: highlighted under the mouse, marked when chosen. */
        private JLabel item(Module m) {
            JLabel l = new JLabel(ConfigWindow.moduleName(m));
            boolean chosen = m == selected();
            Color sel = color("List.selectionBackground", new Color(0x1e3a54));
            l.setOpaque(chosen);
            l.setBackground(sel);
            if (chosen) {
                l.setFont(l.getFont().deriveFont(Font.BOLD));
            }
            l.setBorder(BorderFactory.createEmptyBorder(3, 6, 3, 10));
            l.setMaximumSize(new Dimension(Integer.MAX_VALUE, l.getPreferredSize().height));
            l.setAlignmentX(0);
            l.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            l.setToolTipText(GeneralSection.about(m));
            l.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    l.setOpaque(true);
                    l.setBackground(chosen ? sel : color("List.hoverBackground", sel.brighter()));
                    l.repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    l.setOpaque(chosen);
                    l.setBackground(sel);
                    l.repaint();
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    choose(m);
                }
            });
            return l;
        }

        private void choose(Module m) {
            hide();
            if (m != selected()) {
                setSelectedIndex(m.ordinal());
            }
        }

        private Module selected() {
            int i = Math.max(0, getSelectedIndex());
            return Module.values()[Math.min(i, Module.values().length - 1)];
        }

        @Override
        public void show() {
            search.setText("");
            fill();
            popup.setPreferredSize(null);
            Dimension d = popup.getPreferredSize();
            popup.setPreferredSize(new Dimension(Math.max(d.width, Math.max(ModuleBox.this.getWidth(), 380)), d.height));
            popup.show(ModuleBox.this, 0, ModuleBox.this.getHeight() + 2);
            SwingUtilities.invokeLater(search::requestFocusInWindow);
        }

        @Override
        public void hide() {
            popup.setVisible(false);
        }

        @Override
        public boolean isVisible() {
            return popup.isVisible();
        }

        @Override
        public JList<Object> getList() {
            @SuppressWarnings("unchecked")
            JList<Object> l = (JList<Object>) (JList<?>) list;
            return l;
        }

        @Override
        public java.awt.event.MouseListener getMouseListener() {
            return new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    if (!isEnabled() || !SwingUtilities.isLeftMouseButton(e)) {
                        return;
                    }
                    // a press on the box while open closes it (the panel has just closed itself on this very press)
                    if (isVisible() || System.currentTimeMillis() - hiddenAt < 250) {
                        hide();
                    } else {
                        show();
                    }
                }
            };
        }

        @Override
        public java.awt.event.MouseMotionListener getMouseMotionListener() {
            return null;
        }

        @Override
        public java.awt.event.KeyListener getKeyListener() {
            return null;
        }

        @Override
        public void uninstallingUI() {
            hide();
        }
    }

    private static Color color(String key, Color otherwise) {
        Color c = UIManager.getColor(key);
        return c != null ? c : otherwise;
    }

    /** For tests: the categories' modules in the panel's order, the search applied. */
    static List<Module> shownFor(String query) {
        List<Module> out = new ArrayList<>();
        for (List<Category> side : List.of(LEFT, RIGHT)) {
            for (Category c : side) {
                out.addAll(matching(c.modules(), query));
            }
        }
        return out;
    }

    /** For tests: every module but «Not supported» has a category, once. */
    static List<Module> categorized() {
        return shownFor("");
    }
}
