package orbit.app.gui;

import java.awt.Component;
import java.awt.Cursor;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.prefs.Preferences;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.SwingUtilities;
import javax.swing.plaf.basic.BasicSplitPaneUI;

/**
 * A split that is easy to use (folding arrows that are handy and friendly): the divider says
 * what it does, a double click folds the second part away and brings it back, the small arrows stay for one click, and
 * the place is remembered between runs.
 */
final class Splits {

    private static final Preferences PREFS = Preferences.userNodeForPackage(Splits.class).node("splits");

    private Splits() {
    }

    /** The keys already set up in this run (a part folded at start is folded only at the program's start). */
    private static final java.util.Set<String> SEEN = java.util.concurrent.ConcurrentHashMap.newKeySet();

    /**
     * @param key  where its place is kept
     * @param what the second part, for the hint (e.g. the log, the form)
     */
    static void setup(JSplitPane split, String key, String what) {
        setup(split, key, what, false);
    }

    /**
     * As above; {@code foldedAtStart}: the second part starts folded each time the program starts (the logs, the user's
     * wish 2026-11-27), opened by the arrows or a double click and kept so for the rest of the run.
     */
    static void setup(JSplitPane split, String key, String what, boolean foldedAtStart) {
        if (foldedAtStart && SEEN.add(key)) {
            PREFS.putBoolean(key + ".folded", true);
        }
        // the folding arrows were tiny (user, 2026-12-04): a bar over the second part instead — it stays when folded,
        // with the newest line and the problems, a click anywhere on it folds or opens
        Bar bar = new Bar(what, split.getBottomComponent() instanceof LogPanel log ? log : null);
        JPanel wrap = new JPanel(new java.awt.BorderLayout());
        wrap.add(bar, java.awt.BorderLayout.NORTH);
        wrap.add(split.getBottomComponent(), java.awt.BorderLayout.CENTER);
        // folded = the divider at its maximum, the bar alone left showing
        wrap.setMinimumSize(new java.awt.Dimension(0, bar.getPreferredSize().height));
        split.setBottomComponent(wrap);
        split.setOneTouchExpandable(false);
        int[] before = {-1};
        Runnable toggle = () -> {
            int max = split.getMaximumDividerLocation();
            int now = split.getDividerLocation();
            if (now >= max - 4) {
                split.setDividerLocation(before[0] > 0 && before[0] < max - 4 ? before[0]
                        : split.getLastDividerLocation() > 0 && split.getLastDividerLocation() < max - 4
                        ? split.getLastDividerLocation() : max * 2 / 3);
            } else {
                before[0] = now;
                split.setDividerLocation(max); // the second part folded away, its bar stays
            }
        };
        bar.onToggle(toggle);
        Runnable shown = () -> bar.folded(split.getDividerLocation() >= split.getMaximumDividerLocation() - 4);
        split.addPropertyChangeListener(JSplitPane.DIVIDER_LOCATION_PROPERTY, e -> shown.run());
        split.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                shown.run();
            }
        });
        if (!(split.getUI() instanceof BasicSplitPaneUI ui)) {
            return;
        }
        Component divider = ui.getDivider();
        if (divider instanceof JComponent d) {
            d.setToolTipText(orbit.app.I18n.t("Drag to resize · double-click — collapse or restore ") + what);
        }
        divider.setCursor(Cursor.getPredefinedCursor(split.getOrientation() == JSplitPane.VERTICAL_SPLIT
                ? Cursor.N_RESIZE_CURSOR : Cursor.E_RESIZE_CURSOR));
        divider.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && SwingUtilities.isLeftMouseButton(e)) {
                    toggle.run();
                }
            }
        });
        // the place of the last run, once the split has its size; a folded part stays folded (live 2026-11-27: the log
        // folded on «All», an account opened and closed, the overview made anew — the log was back: the saved place was
        // the old maximum, a pixel past the new one, and the first layout wrote its own place over it)
        int saved = PREFS.getInt(key, -1);
        boolean folded = PREFS.getBoolean(key + ".folded", false);
        boolean[] ready = {saved <= 0 && !folded};
        if (!ready[0]) {
            // once shown with a size: a split made anew in a window already open (an overview rebuilt after an account's tab
            // was closed) is showing before its first layout gives it a height, and no hierarchy event follows that layout —
            // so the size's arrival counts too (live 2026-11-28: the group's log came back open)
            boolean[] applied = {false};
            Runnable apply = () -> {
                if (applied[0] || !split.isShowing() || split.getHeight() <= 0) {
                    return;
                }
                applied[0] = true;
                SwingUtilities.invokeLater(() -> {
                    int max = split.getMaximumDividerLocation();
                    if (folded) {
                        // opened again (arrow or double click) to the size it had when open last
                        int open = saved > 0 && saved < max - 4 ? saved : max * 2 / 3;
                        before[0] = open;
                        split.setDividerLocation(max);
                        split.setLastDividerLocation(open);
                    } else if (saved <= max) {
                        split.setDividerLocation(saved);
                    }
                    ready[0] = true;
                });
            };
            split.addHierarchyListener(e -> apply.run());
            split.addComponentListener(new java.awt.event.ComponentAdapter() {
                @Override
                public void componentResized(java.awt.event.ComponentEvent e) {
                    apply.run();
                }

                @Override
                public void componentShown(java.awt.event.ComponentEvent e) {
                    apply.run();
                }
            });
        }
        split.addPropertyChangeListener(JSplitPane.DIVIDER_LOCATION_PROPERTY, e -> {
            if (ready[0] && split.isShowing()) {
                int now = split.getDividerLocation();
                boolean isFolded = now >= split.getMaximumDividerLocation() - 4;
                if (!isFolded) {
                    PREFS.putInt(key, now); // the open size, to open to again
                }
                PREFS.putBoolean(key + ".folded", isFolded);
            }
        });
    }

    /**
     * The bar over the folding part: «▾ Journal … Collapse» when open; folded — «▴ Journal», the newest line, the problems
     * shown, «Expand». Its timer runs only while it is on screen (no leak with a tab closed).
     */
    static final class Bar extends JPanel {

        // in the window's theme (the light one: a silver bar with dark words)
        private static java.awt.Color bg() {
            return Theme.light() ? new java.awt.Color(0xdde3ea) : new java.awt.Color(0x18202c);
        }

        private static java.awt.Color bgHover() {
            return Theme.light() ? new java.awt.Color(0xd0d8e2) : new java.awt.Color(0x1f2a3a);
        }

        private static java.awt.Color warn() {
            return LogPanel.ink(new java.awt.Color(0xfbbf24));
        }

        private final String what;
        private final LogPanel log;
        private final javax.swing.JLabel title = new javax.swing.JLabel();
        private final javax.swing.JLabel line = new javax.swing.JLabel();
        private final javax.swing.JLabel problems = new javax.swing.JLabel();
        private final javax.swing.JButton action = new javax.swing.JButton();
        private final javax.swing.Timer refresh;
        private Runnable toggle = () -> { };
        private boolean folded;

        Bar(String what, LogPanel log) {
            super(new java.awt.BorderLayout(10, 0));
            this.what = what;
            this.log = log;
            setBackground(bg());
            setBorder(javax.swing.BorderFactory.createCompoundBorder(
                    javax.swing.BorderFactory.createMatteBorder(1, 0, 1, 0, Theme.light() ? Theme.BORDER : new java.awt.Color(0x2a3546)),
                    javax.swing.BorderFactory.createEmptyBorder(5, 12, 5, 8)));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            title.setFont(title.getFont().deriveFont(java.awt.Font.BOLD, title.getFont().getSize2D() + 1f));
            line.setForeground(java.awt.Color.GRAY);
            problems.setForeground(warn());
            action.setFocusable(false);
            action.addActionListener(e -> toggle.run());
            JPanel left = new JPanel(new java.awt.BorderLayout(12, 0));
            left.setOpaque(false);
            left.add(title, java.awt.BorderLayout.WEST);
            left.add(line, java.awt.BorderLayout.CENTER);
            JPanel right = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 10, 0));
            right.setOpaque(false);
            right.add(problems);
            right.add(action);
            add(left, java.awt.BorderLayout.CENTER);
            add(right, java.awt.BorderLayout.EAST);
            MouseAdapter mouse = new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (SwingUtilities.isLeftMouseButton(e)) {
                        toggle.run();
                    }
                }

                @Override
                public void mouseEntered(MouseEvent e) {
                    setBackground(bgHover());
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    setBackground(bg());
                }
            };
            addMouseListener(mouse);
            refresh = new javax.swing.Timer(1_000, e -> update());
            addHierarchyListener(e -> {
                if ((e.getChangeFlags() & java.awt.event.HierarchyEvent.SHOWING_CHANGED) != 0) {
                    if (isShowing()) {
                        refresh.start();
                    } else {
                        refresh.stop();
                    }
                }
            });
            folded(false);
        }

        void onToggle(Runnable r) {
            toggle = r;
        }

        void folded(boolean f) {
            folded = f;
            title.setText((f ? "▴ " : "▾ ") + Character.toUpperCase(what.charAt(0)) + what.substring(1));
            action.setText(f ? orbit.app.I18n.t("Expand") : orbit.app.I18n.t("Collapse"));
            setToolTipText(f ? orbit.app.I18n.t("Click to expand ") + what : orbit.app.I18n.t("Click to collapse ") + what);
            update();
        }

        /** Folded: the newest line and the problems; open: only the problems. */
        private void update() {
            if (log == null) {
                return;
            }
            line.setText(folded ? log.newestLine() : "");
            int n = log.problemsShown();
            problems.setText(n > 0 ? "⚠ " + n : "");
        }

        boolean isFolded() {
            return folded;
        }
    }
}
