package orbit.app.gui.config;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * A section in two levels (user's choice 2026-12-04): on top the few settings everyone sets, under «▸ Тонкая настройка»
 * (closed when the window opens) every other one. Only the look: the fields and the config's keys stay as they are.
 */
final class TwoLevel {

    private final JComponent fine;
    private final JButton toggle = new JButton();
    private final JComponent view;

    /** @param top the simple part (the toggle is added as its last row); @param fine every other setting */
    TwoLevel(Form top, Form fine) {
        toggle.setBorderPainted(false);
        toggle.setContentAreaFilled(false);
        toggle.setForeground(new Color(0x3A7BD5));
        toggle.setFont(toggle.getFont().deriveFont(Font.BOLD));
        toggle.setHorizontalAlignment(SwingConstants.LEFT);
        JComponent topView = top.row("", toggle).build(false);
        this.fine = fine.build(false);
        toggle.addActionListener(e -> show(!this.fine.isVisible()));
        JPanel all = new JPanel();
        all.setLayout(new BoxLayout(all, BoxLayout.Y_AXIS));
        topView.setAlignmentX(0);
        this.fine.setAlignmentX(0);
        all.add(topView);
        all.add(this.fine);
        show(false);
        // on top, at its own height: a window taller than the section must not stretch the simple part
        JPanel north = new JPanel(new BorderLayout());
        north.add(all, BorderLayout.NORTH);
        view = Fit.of(north);
    }

    /** Opens or closes the fine settings. */
    void show(boolean open) {
        fine.setVisible(open);
        toggle.setText((open ? "▾ " : "▸ ") + orbit.app.I18n.t("Тонкая настройка — все параметры") + (open ? orbit.app.I18n.t(" (свернуть)") : ""));
        if (fine.getParent() != null) {
            fine.getParent().revalidate();
            fine.getParent().repaint();
        }
    }

    JComponent view() {
        return view;
    }
}
