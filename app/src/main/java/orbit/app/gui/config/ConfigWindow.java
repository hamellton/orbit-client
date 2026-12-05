package orbit.app.gui.config;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import orbit.config.BotConfig;
import orbit.config.ConfigCheck;
import orbit.config.ConfigStore;
import orbit.config.DarkBotImport;
import orbit.world.maps.MapCatalog;

/**
 * The config window (like the reference bot's settings): the list of configs on the left; the chosen config on the right — its
 * module and working map in a header above everything, under it a list of its parts in three groups (a huge list of
 * tabs was hard to follow): the chosen module's own part only (the other modules'
 * are hidden), the fight and flight every module uses, the extras that run beside any module with an on/off dot; the
 * pre-start check at the bottom; a second page for accounts and their timetables.
 */
public final class ConfigWindow {

    /** The module's name as the config window shows it («Quests», «Palladium»…). */
    public static String moduleName(orbit.config.BotConfig.Module m) {
        return m == null ? "—" : GeneralSection.MODULE_NAMES()[Math.min(m.ordinal(), GeneralSection.MODULE_NAMES().length - 1)];
    }


    private final ConfigStore store;
    private final MapCatalog maps;
    private final JFrame frame = new JFrame(orbit.app.I18n.t("iBot — configs"));
    /** The folders and their configs (configs sorted into folders). */
    private final javax.swing.tree.DefaultMutableTreeNode root = new javax.swing.tree.DefaultMutableTreeNode();
    private final javax.swing.tree.DefaultTreeModel model = new javax.swing.tree.DefaultTreeModel(root);
    private final javax.swing.JTree list = new javax.swing.JTree(model);
    /** The names shown, to select one by name. */
    private final java.util.Set<String> names = new java.util.HashSet<>();
    private JButton saveButton;

    /** A tree node: a folder ({@code name == null}) or a config in it. */
    private record Node(String folder, String name) {
        @Override
        public String toString() {
            if (name != null) {
                return name;
            }
            String category = ConfigStore.categoryOf(folder);
            if (category != null) {
                return orbit.app.I18n.t(category); // a sub-folder of «Default»
            }
            return folder.isEmpty() ? orbit.app.I18n.t("No folder") : ConfigStore.isProgramFolder(folder) ? "🔒 " + folder : folder;
        }
    }
    private final List<Section> sections = new ArrayList<>();
    private final GeneralSection general;
    /** The parts' list: group headers and the parts shown for the header's module. */
    private final javax.swing.DefaultListModel<Object> navModel = new javax.swing.DefaultListModel<>();
    private final javax.swing.JList<Object> nav = new javax.swing.JList<>(navModel);
    private final java.awt.CardLayout cards = new java.awt.CardLayout();
    private final JPanel content = new JPanel(cards);
    private final JLabel about = new JLabel(" ");
    private JPanel header;
    /** A module with no part of its own: what to set instead. */
    private final JLabel noOwn = new JLabel();
    private static final String NO_OWN = "none:own";
    private final JLabel title = new JLabel(" ");
    /** The check result; cut in a narrow window, whole in its tooltip. */
    private final JLabel check = new JLabel(" ") {
        @Override
        public String getToolTipText() {
            return getText().isBlank() ? null : getText();
        }
    };
    private final AccountsPanel accounts;
    private String current;
    private BotConfig loaded;
    /** The loaded config as the form gives it back: changes are measured against this. */
    private BotConfig baseline;

    private ConfigWindow(ConfigStore store, Path accountsFile, MapCatalog maps) {
        this.store = store;
        this.maps = maps;
        general = new GeneralSection(maps);
        sections.add(general);
        sections.add(new KillSection(maps));
        sections.add(new CollectSection());
        sections.add(new PetSection());
        sections.add(new SafetySection());
        sections.add(new ZonesSection(maps));
        sections.add(new CubikonSection());
        sections.add(new BehemothSection(this::configNames));
        sections.add(new PalladiumSection());
        sections.add(new QuestsSection());
        sections.add(new GateSection());
        sections.add(new EbgSection());
        sections.add(new LowSection());
        sections.add(new MimesisSection());
        sections.add(new SeasonSection(general)); // the extras: the season first (turning quests on was hard to find)
        sections.add(new DispatchSection());
        sections.add(new EnrichSection());
        sections.add(new BuySection());
        sections.add(new GroupSection());
        for (Section sec : sections) {
            content.add(sec.view(), sec.title());
        }
        noOwn.setVerticalAlignment(javax.swing.SwingConstants.TOP);
        noOwn.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        content.add(noOwn, NO_OWN);
        setupNav();
        accounts = new AccountsPanel(accountsFile, this::configNames);

        list.setRootVisible(false);
        list.setShowsRootHandles(true);
        list.getSelectionModel().setSelectionMode(javax.swing.tree.TreeSelectionModel.SINGLE_TREE_SELECTION);
        list.addTreeSelectionListener(e -> {
            Node n = selectedNode();
            if (n != null && n.name() != null && !n.name().equals(current)) {
                open(n.name());
            }
        });
        JPanel buttons = new JPanel(new java.awt.GridLayout(0, 1, 0, 4));
        buttons.add(button(orbit.app.I18n.t("New"), this::create));
        buttons.add(button(orbit.app.I18n.t("Copy"), this::copy));
        buttons.add(button(orbit.app.I18n.t("To folder…"), this::moveToFolder));
        buttons.add(button(orbit.app.I18n.t("New folder"), this::createFolder));
        buttons.add(button(orbit.app.I18n.t("Rename"), this::rename));
        buttons.add(button(orbit.app.I18n.t("Delete"), this::delete));
        // the import of a profile (importDarkBot) stays, its button not shown (user's choice 2026-12-04); the configs CLI imports too
        JPanel left = new JPanel(new BorderLayout(0, 8));
        left.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 0));
        left.add(new JLabel(orbit.app.I18n.t("Configs")), BorderLayout.NORTH);
        left.add(new JScrollPane(list), BorderLayout.CENTER);
        left.add(buttons, BorderLayout.SOUTH);

        title.setFont(title.getFont().deriveFont(java.awt.Font.BOLD, title.getFont().getSize() + 3f));
        JPanel bottom = new JPanel(new BorderLayout(8, 0));
        bottom.setBorder(BorderFactory.createEmptyBorder(6, 8, 8, 8));
        check.setMinimumSize(new Dimension(0, 0)); // a narrow window cuts it with «…»; the tooltip has it all
        javax.swing.ToolTipManager.sharedInstance().registerComponent(check);
        bottom.add(check, BorderLayout.CENTER);
        saveButton = button(orbit.app.I18n.t("Save"), this::save);
        // the main action in the accent colour
        saveButton.setBackground(new java.awt.Color(0x0e4a66));
        saveButton.setForeground(orbit.app.gui.Theme.TEXT);
        bottom.add(Form.bar(button(orbit.app.I18n.t("Check"), this::runCheck), button(orbit.app.I18n.t("Cancel"), this::revert),
                saveButton), BorderLayout.EAST);
        JPanel right = new JPanel(new BorderLayout(0, 6));
        right.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        right.add(header(), BorderLayout.NORTH);
        right.add(body(), BorderLayout.CENTER);
        right.add(bottom, BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, left, right);
        // the config list takes about a fifth of the width (140–240 px) until the divider is dragged
        left.setMinimumSize(new Dimension(110, 0));
        right.setMinimumSize(new Dimension(280, 0));
        split.setOneTouchExpandable(true);
        split.setContinuousLayout(true);
        split.setDividerLocation(220);
        boolean[] auto = {true};
        boolean[] adjusting = {false};
        Runnable fitList = () -> {
            if (auto[0] && split.getWidth() > 0) {
                adjusting[0] = true;
                split.setDividerLocation(Math.max(140, Math.min(240, split.getWidth() / 5)));
                adjusting[0] = false;
            }
        };
        split.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                fitList.run();
            }
        });
        split.addPropertyChangeListener(JSplitPane.DIVIDER_LOCATION_PROPERTY, e -> {
            if (!adjusting[0] && split.getWidth() > 0 && split.isShowing()) {
                auto[0] = false; // dragged by hand: keep it
            }
        });
        JTabbedPane pages = new JTabbedPane();
        pages.setTabLayoutPolicy(JTabbedPane.SCROLL_TAB_LAYOUT);
        pages.setBackground(orbit.app.gui.Theme.SURFACE);
        pages.setOpaque(true);
        pages.addTab(orbit.app.I18n.t("Configs"), split);
        pages.addTab(orbit.app.I18n.t("Accounts"), accounts.view());
        pages.addChangeListener(e -> accounts.refreshConfigs());

        frame.setContentPane(pages);
        frame.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        frame.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                if (confirmLeave() && confirmAccounts()) {
                    frame.dispose();
                }
            }
        });
        frame.setPreferredSize(new Dimension(1100, 760));
        frame.pack();
        frame.setLocationByPlatform(true);
        reloadList(null);
    }

    /** Opens the window on the Swing thread. */
    public static void open(ConfigStore store, Path accountsFile, Runnable onClose) {
        open(store, accountsFile, onClose, null, null);
    }

    /**
     * The window opened on one config (e.g. the one an account runs now), titled for that account.
     *
     * @param select config to show first ({@code null} = the first)
     * @param forWhom e.g. {@code int1 · FREEMASON}, shown in the title
     */
    public static void open(ConfigStore store, Path accountsFile, Runnable onClose, String select, String forWhom) {
        SwingUtilities.invokeLater(() -> {
            orbit.app.gui.Theme.setup();
            make(store, accountsFile, onClose, select, forWhom, -1, -1);
        });
    }

    /** Builds and shows the window (Swing thread); {@code page}, {@code part} the tabs to show, -1 = as usual. */
    private static void make(ConfigStore store, Path accountsFile, Runnable onClose, String select, String forWhom,
                             int page, int part) {
        {
            ConfigWindow w = new ConfigWindow(store, accountsFile, MapCatalog.bundled());
            if (forWhom != null) {
                w.frame.setTitle(orbit.app.I18n.t("iBot — account config ") + forWhom);
            }
            if (select != null && w.names.contains(select)) {
                w.current = null;
                w.reloadList(select);
            }
            if (onClose != null) {
                w.frame.addWindowListener(new java.awt.event.WindowAdapter() {
                    @Override
                    public void windowClosed(java.awt.event.WindowEvent e) {
                        onClose.run();
                    }
                });
            }
            if (page >= 0 && w.frame.getContentPane() instanceof JTabbedPane pages && page < pages.getTabCount()) {
                pages.setSelectedIndex(page);
            }
            if (part >= 0) {
                w.showPart(part);
            }
            // a change of the window's language: built again on the same config and tabs, after a «save?» if edited
            orbit.app.gui.LanguageSwitch.track(w.frame, () -> make(store, accountsFile, onClose, w.current, forWhom,
                    w.frame.getContentPane() instanceof JTabbedPane p ? p.getSelectedIndex() : -1, w.part()),
                    () -> w.confirmLeave() && w.confirmAccounts());
            w.frame.setVisible(true);
        }
    }

    /** The window's content drawn into an image without showing it (to check the look). */
    public static java.awt.image.BufferedImage snapshot(ConfigStore store, Path accountsFile, String select,
                                                        int width, int height) {
        return snapshot(store, accountsFile, select, 0, 0, width, height);
    }

    /**
     * The same on a chosen page and tab, to check every tab at every window size.
     *
     * @param page 0 = Configs, 1 = Accounts
     * @param tab  the section tab on Configs (0 = General)
     */
    public static java.awt.image.BufferedImage snapshot(ConfigStore store, Path accountsFile, String select, int page,
                                                        int tab, int width, int height) {
        orbit.app.gui.Theme.setup();
        ConfigWindow w = new ConfigWindow(store, accountsFile, MapCatalog.bundled());
        if (select != null && w.names.contains(select)) {
            w.current = null;
            w.reloadList(select);
        }
        java.awt.Container c = w.frame.getContentPane();
        if (c instanceof JTabbedPane pages) {
            pages.setSelectedIndex(Math.min(page, pages.getTabCount() - 1));
        }
        w.showPart(tab);
        w.frame.setSize(width, height); // a relayout inside sizes the content to the (never shown) frame
        c.setSize(width, height);
        for (int pass = 0; pass < 2; pass++) {
            layoutAll(c);
        }
        java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(width, height,
                java.awt.image.BufferedImage.TYPE_INT_RGB);
        java.awt.Graphics2D g = img.createGraphics();
        try {
            c.paint(g);
        } finally {
            g.dispose();
        }
        w.frame.dispose();
        return img;
    }

    private static void layoutAll(java.awt.Component c) {
        c.doLayout();
        if (c instanceof java.awt.Container k) {
            for (java.awt.Component child : k.getComponents()) {
                layoutAll(child);
            }
        }
    }

    /** The header: the config's name, its module and working map, what the module does. */
    private JPanel header() {
        header = new JPanel(new BorderLayout(0, 4));
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 4, 8));
        header.add(title, BorderLayout.NORTH);
        JPanel row = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 0));
        JLabel m = new JLabel(orbit.app.I18n.t("Module:"));
        m.setFont(m.getFont().deriveFont(java.awt.Font.BOLD));
        row.add(m);
        row.add(general.moduleBox());
        JLabel k = new JLabel(orbit.app.I18n.t("Working map:"));
        k.setFont(k.getFont().deriveFont(java.awt.Font.BOLD));
        row.add(k);
        row.add(general.mapBox());
        header.add(row, BorderLayout.CENTER);
        about.setForeground(orbit.app.gui.Theme.DIM);
        about.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 0));
        header.add(about, BorderLayout.SOUTH);
        return header;
    }

    /** The parts' list on the left, the chosen part on the right. */
    private JComponent body() {
        JScrollPane navScroll = new JScrollPane(nav);
        navScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        navScroll.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, orbit.app.gui.Theme.BORDER));
        navScroll.setMinimumSize(new Dimension(150, 0));
        navScroll.setPreferredSize(new Dimension(210, 0));
        JPanel b = new JPanel(new BorderLayout());
        b.add(navScroll, BorderLayout.WEST);
        b.add(content, BorderLayout.CENTER);
        return b;
    }

    private void setupNav() {
        nav.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        nav.setFixedCellHeight(-1);
        nav.setCellRenderer(new javax.swing.DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(javax.swing.JList<?> l, Object v, int i,
                                                                   boolean sel, boolean focus) {
                if (v instanceof Section.Group g) {
                    JLabel h = (JLabel) super.getListCellRendererComponent(l, g.label.toUpperCase(java.util.Locale.ROOT),
                            i, false, false);
                    h.setFont(h.getFont().deriveFont(java.awt.Font.BOLD, h.getFont().getSize() - 1f));
                    h.setForeground(orbit.app.gui.Theme.DIM);
                    h.setBorder(BorderFactory.createEmptyBorder(i == 0 ? 6 : 14, 10, 4, 6));
                    if (g == Section.Group.EXTRA) {
                        h.setText(orbit.app.I18n.t("<html>ALONGSIDE <font color='#5d6878'>· with any module</font></html>"));
                    }
                    return h;
                }
                String text;
                if (v instanceof Section sec) {
                    Boolean on = sec.on();
                    text = on == null ? sec.title() : (on ? "<html><font color='#6ec878'>●</font>&nbsp; " : "<html>"
                            + "<font color='#7a8794'>○</font>&nbsp; ") + escape(sec.title());
                } else {
                    text = orbit.app.I18n.t("No own settings");
                }
                JLabel c = (JLabel) super.getListCellRendererComponent(l, text, i, sel, focus);
                c.setBorder(BorderFactory.createEmptyBorder(4, 20, 4, 6));
                return c;
            }
        });
        nav.addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }
            Object v = nav.getSelectedValue();
            if (v instanceof Section.Group) {
                // a header is no part: the next row instead
                int i = nav.getSelectedIndex();
                nav.setSelectedIndex(Math.min(i + 1, navModel.size() - 1));
                return;
            }
            if (v instanceof Section sec) {
                cards.show(content, sec.title());
            } else if (v != null) {
                cards.show(content, NO_OWN);
            }
        });
        general.moduleBox().addActionListener(e -> rebuildNav());
        // the extras' dots follow their switches as they are clicked
        new javax.swing.Timer(500, e -> {
            if (nav.isShowing()) {
                nav.repaint();
            }
        }).start();
    }

    /** The list for the header's module: its own part only, then the fight and flight, then the extras. */
    private void rebuildNav() {
        if (navModel.isEmpty() && sections.isEmpty()) {
            return;
        }
        BotConfig.Module m = general.selectedModule();
        about.setText(GeneralSection.about(m));
        Object keep = nav.getSelectedValue();
        String keepTitle = keep instanceof Section sec ? sec.title() : null;
        navModel.clear();
        for (Section.Group g : Section.Group.values()) {
            navModel.addElement(g);
            int before = navModel.size();
            for (Section sec : sections) {
                if (sec.group() == g && (g != Section.Group.MODULE || sec.modules().contains(m))) {
                    navModel.addElement(sec);
                }
            }
            if (g == Section.Group.MODULE && navModel.size() == before) {
                navModel.addElement(NO_OWN);
                noOwn.setText(orbit.app.I18n.t("<html><b>Module «") + GeneralSection.MODULE_NAMES()[m.ordinal()] + orbit.app.I18n.t("» has no settings of its own.")
                        + orbit.app.I18n.t("</b><br><br>Which NPC to hit — section «Attack», which boxes to collect — «Collecting», ship,")
                        + orbit.app.I18n.t(" formations and sessions — «General».</html>"));
            }
        }
        for (int i = 0; i < navModel.size(); i++) {
            if (navModel.get(i) instanceof Section sec && sec.title().equals(keepTitle)) {
                nav.setSelectedIndex(i);
                return;
            }
        }
        showPart(0);
    }

    /** The {@code n}-th part of the list (headers not counted). */
    /** The shown section as {@link #showPart} counts them (groups' headings left out), -1 when none. */
    private int part() {
        int sel = nav.getSelectedIndex();
        int n = 0;
        for (int i = 0; i < navModel.size() && i <= sel; i++) {
            if (!(navModel.get(i) instanceof Section.Group)) {
                if (i == sel) {
                    return n;
                }
                n++;
            }
        }
        return -1;
    }

    private void showPart(int n) {
        int seen = 0;
        int last = -1;
        for (int i = 0; i < navModel.size(); i++) {
            if (navModel.get(i) instanceof Section.Group) {
                continue;
            }
            last = i;
            if (seen++ == n) {
                nav.setSelectedIndex(i);
                return;
            }
        }
        if (last >= 0) {
            nav.setSelectedIndex(last);
        }
    }

    private static JButton button(String text, Runnable action) {
        JButton b = new JButton(text);
        b.addActionListener(e -> action.run());
        return b;
    }

    private List<String> configNames() {
        try {
            return store.list();
        } catch (IOException e) {
            return List.of();
        }
    }

    private void reloadList(String select) {
        names.clear();
        root.removeAllChildren();
        String first = null;
        try {
            javax.swing.tree.DefaultMutableTreeNode defaults = null;
            for (var e : store.folders().entrySet()) {
                javax.swing.tree.DefaultMutableTreeNode f = new javax.swing.tree.DefaultMutableTreeNode(new Node(e.getKey(), null));
                if (ConfigStore.categoryOf(e.getKey()) != null) {
                    // one «Default» with its categories as sub-folders (user's choice 2026-12-05)
                    if (defaults == null) {
                        defaults = new javax.swing.tree.DefaultMutableTreeNode(new Node(ConfigStore.DEFAULT_FOLDER, null));
                        root.add(defaults);
                    }
                    defaults.add(f);
                } else {
                    root.add(f);
                }
                for (String n : e.getValue()) {
                    f.add(new javax.swing.tree.DefaultMutableTreeNode(new Node(e.getKey(), n)));
                    names.add(n);
                    if (first == null && !ConfigStore.isProgramFolder(e.getKey())) {
                        first = n;
                    }
                }
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(frame, orbit.app.I18n.phrase(ex.getMessage()), orbit.app.I18n.t("Configs"), JOptionPane.ERROR_MESSAGE);
        }
        model.reload();
        for (int i = 0; i < list.getRowCount(); i++) {
            list.expandRow(i);
        }
        if (first == null && !names.isEmpty()) {
            first = names.iterator().next();
        }
        String target = select != null && names.contains(select) ? select : first;
        if (target == null) {
            current = null;
            loaded = null;
            title.setText(orbit.app.I18n.t("No configs — create or import one"));
            nav.setEnabled(false);
            return;
        }
        current = null;
        selectConfig(target);
        if (current == null) {
            open(target); // already selected: no selection event
        }
    }

    private void open(String name) {
        if (!confirmLeave()) {
            selectConfig(current);
            return;
        }
        try {
            loaded = store.load(name);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(frame, orbit.app.I18n.phrase(e.getMessage()), orbit.app.I18n.t("Config"), JOptionPane.ERROR_MESSAGE);
            selectConfig(current);
            return;
        }
        current = name;
        nav.setEnabled(true);
        boolean readOnly = store.isDefault(name);
        setFormEnabled(true); // first: a section's load sets its own dependent fields off again
        sections.forEach(s -> s.load(loaded));
        rebuildNav();
        baseline = collect(loaded);
        String folder = store.folderOf(name);
        title.setText(readOnly ? "🔒 " + folder + " / " + name + orbit.app.I18n.t(" — program config, view only («Copy» to change)")
                : (folder.isEmpty() ? "" : folder + " / ") + name);
        if (readOnly) {
            setFormEnabled(false);
        }
        runCheck();
    }

    /** The default configs are shown, never edited: the form's fields off, the save button off. */
    private void setFormEnabled(boolean on) {
        for (Section sec : sections) {
            enableAll(sec.view(), on);
        }
        enableAll(general.moduleBox(), on);
        enableAll(general.mapBox(), on);
        if (saveButton != null) {
            saveButton.setEnabled(on);
        }
    }

    private static void enableAll(java.awt.Component c, boolean on) {
        if (!(c instanceof JScrollPane) && !(c instanceof javax.swing.JViewport) && !(c instanceof JPanel)
                && !(c instanceof JTabbedPane)) {
            c.setEnabled(on);
        }
        if (c instanceof java.awt.Container k) {
            for (java.awt.Component child : k.getComponents()) {
                enableAll(child, on);
            }
        }
    }

    private Node selectedNode() {
        Object o = list.getLastSelectedPathComponent();
        return o instanceof javax.swing.tree.DefaultMutableTreeNode t && t.getUserObject() instanceof Node n ? n : null;
    }

    /** The selected folder: the config's own, or the folder node's ({@code null} none selected). */
    private String selectedFolder() {
        Node n = selectedNode();
        return n == null ? null : n.folder();
    }

    private void selectConfig(String name) {
        if (name == null) {
            return;
        }
        java.util.Enumeration<javax.swing.tree.TreeNode> e = root.depthFirstEnumeration();
        while (e.hasMoreElements()) {
            if (e.nextElement() instanceof javax.swing.tree.DefaultMutableTreeNode t && t.getUserObject() instanceof Node n
                    && name.equals(n.name())) {
                javax.swing.tree.TreePath path = new javax.swing.tree.TreePath(t.getPath());
                list.setSelectionPath(path);
                list.scrollPathToVisible(path);
                return;
            }
        }
    }

    /** All tabs applied to {@code base}. */
    private BotConfig collect(BotConfig base) {
        BotConfig c = base;
        for (Section s : sections) {
            c = s.apply(c);
        }
        return c;
    }

    private boolean dirty() {
        if (current == null) {
            return false;
        }
        try {
            return !collect(loaded).equals(baseline);
        } catch (IllegalArgumentException e) {
            return true;
        }
    }

    /** True when it is fine to leave the current config (saved, discarded or unchanged). */
    private boolean confirmLeave() {
        if (!dirty()) {
            return true;
        }
        int a = JOptionPane.showConfirmDialog(frame, orbit.app.I18n.t("Save «") + current + "»?", orbit.app.I18n.t("Config"),
                JOptionPane.YES_NO_CANCEL_OPTION);
        if (a == JOptionPane.YES_OPTION) {
            return save();
        }
        return a == JOptionPane.NO_OPTION;
    }

    private boolean confirmAccounts() {
        if (!accounts.dirty()) {
            return true;
        }
        int a = JOptionPane.showConfirmDialog(frame, orbit.app.I18n.t("Save accounts?"), orbit.app.I18n.t("Accounts"),
                JOptionPane.YES_NO_CANCEL_OPTION);
        if (a == JOptionPane.YES_OPTION) {
            return accounts.save();
        }
        return a == JOptionPane.NO_OPTION;
    }

    private boolean save() {
        if (current == null) {
            return false;
        }
        try {
            BotConfig c = collect(loaded);
            store.save(current, c);
            loaded = c;
            sections.forEach(s -> s.load(loaded));
            baseline = collect(loaded);
            runCheck();
            return true;
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(frame, orbit.app.I18n.phrase(e.getMessage()), orbit.app.I18n.t("Not saved"), JOptionPane.WARNING_MESSAGE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(frame, orbit.app.I18n.phrase(e.getMessage()), orbit.app.I18n.t("Not saved"), JOptionPane.ERROR_MESSAGE);
        }
        return false;
    }

    private void revert() {
        if (current != null) {
            sections.forEach(s -> s.load(loaded));
            rebuildNav();
            runCheck();
        }
    }

    private void runCheck() {
        if (current == null) {
            check.setText(" ");
            return;
        }
        List<ConfigCheck.Problem> problems;
        try {
            problems = ConfigCheck.check(collect(loaded), maps);
        } catch (IllegalArgumentException e) {
            check.setForeground(orbit.app.gui.Theme.light() ? new Color(0xc0392b) : new Color(230, 110, 100));
            check.setText(orbit.app.I18n.phrase(e.getMessage()));
            return;
        }
        if (problems.isEmpty()) {
            check.setForeground(orbit.app.gui.Theme.light() ? new Color(0x23944a) : new Color(110, 200, 120));
            check.setText(orbit.app.I18n.t("Check: no remarks"));
            return;
        }
        StringBuilder b = new StringBuilder("<html>");
        for (ConfigCheck.Problem p : problems) {
            boolean light = orbit.app.gui.Theme.light(); // readable on the light ground too
            String color = p.level() == ConfigCheck.Level.ERROR ? (light ? "#c0392b" : "#e66e64") : (light ? "#9a6200" : "#e6c264");
            b.append("<span style='color:").append(color).append("'>").append(escape(orbit.app.I18n.phrase(p.toString()))).append("</span><br>");
        }
        check.setForeground(orbit.app.gui.Theme.DIM);
        check.setText(b.append("</html>").toString());
    }

    private static String escape(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private String askName(String question, String initial) {
        while (true) {
            String n = (String) JOptionPane.showInputDialog(frame, question, orbit.app.I18n.t("Config"), JOptionPane.PLAIN_MESSAGE, null,
                    null, initial);
            if (n == null) {
                return null;
            }
            n = n.strip();
            try {
                ConfigStore.checkName(n);
                if (store.exists(n)) {
                    JOptionPane.showMessageDialog(frame, orbit.app.I18n.t("Config «") + n + orbit.app.I18n.t("» already exists"));
                    continue;
                }
                return n;
            } catch (IllegalArgumentException e) {
                JOptionPane.showMessageDialog(frame, orbit.app.I18n.phrase(e.getMessage()));
            }
        }
    }

    /** The folder a new config or a copy goes to: the selected one unless it is the defaults' («» = no folder). */
    private String targetFolder() {
        String f = selectedFolder();
        return f == null || ConfigStore.isProgramFolder(f) ? "" : f;
    }

    /** The own folders to pick from (no folder first, the defaults' never). */
    private List<String> userFolders() {
        List<String> out = new ArrayList<>();
        out.add("");
        try {
            for (String f : store.folders().keySet()) {
                if (!f.isEmpty() && !ConfigStore.isProgramFolder(f)) {
                    out.add(f);
                }
            }
        } catch (IOException ignored) {
            // just the top level
        }
        return out;
    }

    /** A folder chosen from the own ones, or a new one typed in; {@code null} cancelled. */
    private String askFolder(String question, String initial) {
        List<String> folders = userFolders();
        String none = orbit.app.I18n.t("— no folder");
        List<String> shown = new ArrayList<>();
        folders.forEach(f -> shown.add(f.isEmpty() ? none : f));
        javax.swing.JComboBox<String> box = new javax.swing.JComboBox<>(shown.toArray(new String[0]));
        box.setEditable(true);
        box.setSelectedItem(initial == null || initial.isEmpty() ? none : initial);
        int ok = JOptionPane.showConfirmDialog(frame, new Object[] {question, box}, orbit.app.I18n.t("Folder"), JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);
        if (ok != JOptionPane.OK_OPTION || box.getSelectedItem() == null) {
            return null;
        }
        String f = box.getSelectedItem().toString().strip();
        return f.equals(none) ? "" : f;
    }

    private void create() {
        if (!confirmLeave()) {
            return;
        }
        String folder = targetFolder();
        String n = askName(orbit.app.I18n.t("New config name") + (folder.isEmpty() ? "" : orbit.app.I18n.t(" in «") + folder + "»") + ":", "");
        if (n == null) {
            return;
        }
        try {
            store.save(folder, n, BotConfig.empty());
            current = null;
            reloadList(n);
        } catch (IOException | IllegalArgumentException e) {
            JOptionPane.showMessageDialog(frame, orbit.app.I18n.phrase(e.getMessage()));
        }
    }

    private void copy() {
        if (current == null || !confirmLeave()) {
            return;
        }
        String n = askName(orbit.app.I18n.t("Name of the copy «") + current + "»:", current + orbit.app.I18n.t(" copy"));
        if (n == null) {
            return;
        }
        String from = store.folderOf(current);
        String folder = askFolder(orbit.app.I18n.t("Which folder to put «") + n + "»:", ConfigStore.isProgramFolder(from) ? ""
                : from);
        if (folder == null) {
            return;
        }
        try {
            store.copy(current, n, folder);
            current = null;
            reloadList(n);
        } catch (IOException | IllegalArgumentException e) {
            JOptionPane.showMessageDialog(frame, orbit.app.I18n.phrase(e.getMessage()));
        }
    }

    private void moveToFolder() {
        if (current == null || !confirmLeave()) {
            return;
        }
        if (store.isDefault(current)) {
            JOptionPane.showMessageDialog(frame, "«" + current + orbit.app.I18n.t("» is a program config: it cannot be moved, make a copy"));
            return;
        }
        String folder = askFolder(orbit.app.I18n.t("Move «") + current + orbit.app.I18n.t("» to folder:"), store.folderOf(current));
        if (folder == null) {
            return;
        }
        try {
            String n = current;
            store.move(n, folder);
            current = null;
            reloadList(n);
        } catch (IOException | IllegalArgumentException e) {
            JOptionPane.showMessageDialog(frame, orbit.app.I18n.phrase(e.getMessage()));
        }
    }

    private void createFolder() {
        String f = (String) JOptionPane.showInputDialog(frame, orbit.app.I18n.t("New folder name:"), orbit.app.I18n.t("Folder"), JOptionPane.PLAIN_MESSAGE,
                null, null, "");
        if (f == null || f.isBlank()) {
            return;
        }
        try {
            store.createFolder(f.strip());
            String keep = current;
            current = null;
            reloadList(keep);
        } catch (IOException | IllegalArgumentException e) {
            JOptionPane.showMessageDialog(frame, orbit.app.I18n.phrase(e.getMessage()));
        }
    }

    private void rename() {
        Node sel = selectedNode();
        if (sel != null && sel.name() == null) {
            renameFolder(sel.folder());
            return;
        }
        if (current == null || !confirmLeave()) {
            return;
        }
        if (store.isDefault(current)) {
            JOptionPane.showMessageDialog(frame, "«" + current + orbit.app.I18n.t("» is a program config: it cannot be renamed, make a copy"));
            return;
        }
        String n = askName(orbit.app.I18n.t("New name «") + current + "»:", current);
        if (n == null) {
            return;
        }
        try {
            store.rename(current, n);
            current = null;
            reloadList(n);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(frame, orbit.app.I18n.phrase(e.getMessage()));
        }
    }

    private void renameFolder(String folder) {
        if (folder.isEmpty() || ConfigStore.isProgramFolder(folder)) {
            return;
        }
        String to = (String) JOptionPane.showInputDialog(frame, orbit.app.I18n.t("New folder name «") + folder + "»:", orbit.app.I18n.t("Folder"),
                JOptionPane.PLAIN_MESSAGE, null, null, folder);
        if (to == null || to.isBlank() || to.strip().equals(folder)) {
            return;
        }
        try {
            store.renameFolder(folder, to.strip());
            String keep = current;
            current = null;
            reloadList(keep);
        } catch (IOException | IllegalArgumentException e) {
            JOptionPane.showMessageDialog(frame, orbit.app.I18n.phrase(e.getMessage()));
        }
    }

    private void delete() {
        Node sel = selectedNode();
        if (sel != null && sel.name() == null) {
            if (sel.folder().isEmpty() || ConfigStore.isProgramFolder(sel.folder())) {
                return;
            }
            try {
                store.deleteFolder(sel.folder());
                String keep = current;
                current = null;
                reloadList(keep);
            } catch (IOException | IllegalArgumentException e) {
                JOptionPane.showMessageDialog(frame, orbit.app.I18n.phrase(e.getMessage()));
            }
            return;
        }
        if (current == null) {
            return;
        }
        if (store.isDefault(current)) {
            JOptionPane.showMessageDialog(frame, "«" + current + orbit.app.I18n.t("» is a program config: it cannot be deleted"));
            return;
        }
        if (JOptionPane.showConfirmDialog(frame, orbit.app.I18n.t("Delete config «") + current + "»?", orbit.app.I18n.t("Config"),
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            store.delete(current);
            current = null;
            reloadList(null);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(frame, orbit.app.I18n.phrase(e.getMessage()));
        }
    }

    /** Imports a the reference bot folder (all its profiles) or one profile file. */
    private void importDarkBot() {
        if (!confirmLeave()) {
            return;
        }
        JFileChooser ch = new JFileChooser();
        ch.setFileSelectionMode(JFileChooser.FILES_AND_DIRECTORIES);
        ch.setDialogTitle(orbit.app.I18n.t("Profiles folder or profile file (.json)"));
        if (ch.showOpenDialog(frame) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        Path source = ch.getSelectedFile().toPath();
        StringBuilder report = new StringBuilder();
        String last = null;
        try {
            List<Path> files = java.nio.file.Files.isDirectory(source) ? DarkBotImport.profiles(source) : List.of(source);
            if (files.isEmpty()) {
                JOptionPane.showMessageDialog(frame, orbit.app.I18n.t("No profiles: choose a profiles folder or configs"));
                return;
            }
            Boolean overwrite = null;
            for (Path f : files) {
                String name = DarkBotImport.nameOf(f);
                if (store.exists(name)) {
                    if (overwrite == null) {
                        overwrite = JOptionPane.showConfirmDialog(frame, orbit.app.I18n.t("Configs already exist (e.g. «") + name
                                + orbit.app.I18n.t("»). Replace?"), orbit.app.I18n.t("Import"), JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
                    }
                    if (!overwrite) {
                        report.append(name).append(orbit.app.I18n.t(": already exists, skipped\n"));
                        continue;
                    }
                }
                DarkBotImport.Result r = DarkBotImport.read(f);
                store.save(name, r.config());
                last = name;
                report.append(name).append(":\n");
                r.report().forEach(l -> report.append("   ").append(l).append('\n'));
            }
        } catch (IOException | RuntimeException e) {
            report.append(orbit.app.I18n.t("Error: ")).append(orbit.app.I18n.phrase(e.getMessage()));
        }
        current = null;
        reloadList(last);
        javax.swing.JTextArea text = new javax.swing.JTextArea(report.toString(), 20, 80);
        text.setEditable(false);
        JOptionPane.showMessageDialog(frame, new JScrollPane(text), orbit.app.I18n.t("Import profiles"), JOptionPane.INFORMATION_MESSAGE);
    }
}
