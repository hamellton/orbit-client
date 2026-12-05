package orbit.app.gui.v2;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import orbit.app.gui.Theme;

/**
 * The account manager's new look (docs/UI-V2.md): built beside the classic window, never instead of it. It only reads
 * what the manager already knows and asks the manager to act; the manager itself (its timers, alerts, the accounts'
 * runners) keeps working under both looks. Stage 1: the frame and the way back to the classic look.
 */
public final class NewView {

    /** What the new look reads from the manager and asks it to do. */
    public interface Host {
        /** Every account of the vault, in the manager's order. */
        List<String> accounts();

        /** The account is logged in or on its way (not stopped). */
        boolean running(String account);

        /** Shows the other look at once (the choice is already kept). */
        void show(ViewMode mode);
    }

    private final Host host;
    private final JPanel root = new JPanel(new BorderLayout());
    private final JLabel summary = new JLabel(" ", SwingConstants.CENTER);
    private final Timer timer;
    private boolean disposed;

    public NewView(Host host) {
        this.host = host;
        root.setBackground(Theme.BACKGROUND);
        root.add(bar(), BorderLayout.NORTH);
        JPanel middle = new JPanel(new BorderLayout());
        middle.setOpaque(false);
        JLabel title = new JLabel(orbit.app.I18n.t("New view — in the works"), SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, title.getFont().getSize2D() + 4));
        title.setForeground(Theme.TEXT);
        summary.setForeground(Theme.DIM);
        JPanel texts = new JPanel(new java.awt.GridLayout(0, 1, 0, 6));
        texts.setOpaque(false);
        texts.add(title);
        texts.add(summary);
        middle.add(texts, BorderLayout.CENTER);
        root.add(middle, BorderLayout.CENTER);
        refresh();
        timer = new Timer(1_000, e -> refresh());
        timer.start();
    }

    /** The look's content, to put in the manager's frame. */
    public JComponent component() {
        return root;
    }

    /** Stops its timer: the look is left (another look shown, or the window built again). */
    public void dispose() {
        disposed = true;
        timer.stop();
    }

    boolean disposed() {
        return disposed;
    }

    private JComponent bar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        bar.setBackground(Theme.SURFACE);
        bar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER));
        bar.add(switcher(ViewMode.NEW, host::show));
        return bar;
    }

    /** The look's switch, the same in both looks: choosing the other one shows it at once and keeps the choice. */
    public static JComboBox<ViewMode> switcher(ViewMode now, java.util.function.Consumer<ViewMode> show) {
        JComboBox<ViewMode> box = new JComboBox<>(ViewMode.values());
        box.setSelectedItem(now);
        box.setToolTipText(orbit.app.I18n.t("The manager's look: switches at once, the accounts keep playing"));
        box.addActionListener(e -> {
            if (box.getSelectedItem() instanceof ViewMode m && m != now) {
                ViewMode.choose(m);
                SwingUtilities.invokeLater(() -> {
                    show.accept(m); // after the list has closed
                    box.setSelectedItem(now); // this look's own switch, right again when the look comes back
                });
            }
        });
        return box;
    }

    private void refresh() {
        if (disposed) {
            return;
        }
        List<String> all = host.accounts();
        long playing = all.stream().filter(host::running).count();
        summary.setText(orbit.app.I18n.t("Accounts: ") + all.size() + orbit.app.I18n.t(", running: ") + playing
                + orbit.app.I18n.t(" — they keep playing whichever look is shown"));
    }
}
