package orbit.app.gui.config;

import java.awt.Component;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import javax.swing.AbstractCellEditor;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.event.PopupMenuEvent;
import javax.swing.event.PopupMenuListener;
import javax.swing.table.TableCellEditor;
import orbit.config.BotConfig;

/**
 * The Flags cell: a click opens the flags as ticks with what each does; the popup stays open while ticking,
 * the cell takes the ticks when it closes. Flags the bot does not know (imported) are kept as they were.
 */
final class FlagsEditor extends AbstractCellEditor implements TableCellEditor {

    /** What a flag does, in plain words; the ones the bot does not act on yet say so. */
    static String describe(BotConfig.NpcFlag f) {
        return switch (f) {
            case IGNORE_OWNERSHIP -> orbit.app.I18n.t("attack even if another player started it");
            case IGNORE_ATTACKED -> orbit.app.I18n.t("attack even if others are attacking it");
            case AGGRESSIVE_FOLLOW -> orbit.app.I18n.t("attack an almost dead one (< 25 %) closer — radius × 0.75");
            case NO_CIRCLE -> orbit.app.I18n.t("don't circle around");
            case KAMIKAZE -> orbit.app.I18n.t("pet kamikaze near it");
            case PASSIVE -> orbit.app.I18n.t("attack only if it shoots at us");
            case IGNORE_BOXES -> orbit.app.I18n.t("while fighting it — only boxes near it");
            case ATTACK_SECOND -> orbit.app.I18n.t("as second target in a group — not working yet");
            case PET_LOCATOR -> orbit.app.I18n.t("search with the pet's locator when it is not visible");
            case USE_EMP -> orbit.app.I18n.t("EMP-01 once per fight when it's in range (others lose their lock)");
            case USE_ISH -> orbit.app.I18n.t("ISH-01 when ship HP is below the threshold (tab «Kill»)");
            case HP_LINK -> orbit.app.I18n.t("pet in HP Link mode while we attack it");
            case USE_LEECH -> orbit.app.I18n.t("the «Energy Leech» tech when ready");
            case USE_ABILITY -> orbit.app.I18n.t("ship ability (Venom, Sentinel, Solace, Spectrum…) when ready");
            case USE_RSB -> orbit.app.I18n.t("RSB on it (if set for any NPC, RSB only on the ticked ones)");
            case HOLD_TARGET -> orbit.app.I18n.t("hold the target until it dies, don't drop it even if it loses no HP for a long time (gates)");
            case RUSH -> orbit.app.I18n.t("head-on: no repair, fleeing or avoiding enemies, EMP and wall while it is alive");
            case CUSTOM_RAIL -> orbit.app.I18n.t("fast gates: circle pulled toward ring 1 (the «Gates» tab)");
            case CUSTOM_RAIL_2 -> orbit.app.I18n.t("fast gates: circle pulled toward ring 2 (the «Gates» tab)");
            case NO_RUSH -> orbit.app.I18n.t("fast gates: don't finish off — don't hold the target or tighten the circle when it is almost dead");
            case PRIORITY_KILL -> orbit.app.I18n.t("fast gates: hold the target until it dies once it has lost any HP (not while repairing)");
            case FOLLOW -> orbit.app.I18n.t("gates: chase — attack from the chase radius (the «Gates» tab), closer than our own, right behind it");
            case NO_CORNER -> orbit.app.I18n.t("gates: don't let it reach a corner — at the map edge stay on its side toward the gate center");
        };
    }

    private final JButton button = new JButton();
    private final JPopupMenu popup = new JPopupMenu();
    private final List<JCheckBox> boxes = new ArrayList<>();
    private Set<String> others = Set.of();
    private String value = "";

    FlagsEditor() {
        button.setHorizontalAlignment(JButton.LEFT);
        button.setBorderPainted(false);
        JPanel list = new JPanel();
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        list.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        for (BotConfig.NpcFlag f : BotConfig.NpcFlag.values()) {
            JCheckBox b = new JCheckBox("<html><b>" + f.name() + "</b> — " + describe(f) + "</html>");
            b.setActionCommand(f.name());
            boxes.add(b);
            list.add(b);
        }
        popup.add(list); // a panel, not menu items: ticking does not close the popup
        popup.addPopupMenuListener(new PopupMenuListener() {
            @Override
            public void popupMenuWillBecomeVisible(PopupMenuEvent e) {
            }

            @Override
            public void popupMenuWillBecomeInvisible(PopupMenuEvent e) {
                SwingUtilities.invokeLater(FlagsEditor.this::stopCellEditing);
            }

            @Override
            public void popupMenuCanceled(PopupMenuEvent e) {
            }
        });
        button.addActionListener(e -> popup.show(button, 0, button.getHeight()));
    }

    @Override
    public Component getTableCellEditorComponent(JTable table, Object v, boolean selected, int row, int column) {
        value = v == null ? "" : String.valueOf(v);
        Set<String> now = parse(value);
        Set<String> known = Arrays.stream(BotConfig.NpcFlag.values()).map(Enum::name).collect(Collectors.toSet());
        others = now.stream().filter(s -> !known.contains(s)).collect(Collectors.toCollection(LinkedHashSet::new));
        for (JCheckBox b : boxes) {
            b.setSelected(now.contains(b.getActionCommand()));
        }
        button.setText(value.isEmpty() ? orbit.app.I18n.t("choose…") : value);
        SwingUtilities.invokeLater(() -> {
            if (button.isShowing()) {
                popup.show(button, 0, button.getHeight());
            }
        });
        return button;
    }

    @Override
    public Object getCellEditorValue() {
        Set<String> out = new LinkedHashSet<>();
        for (JCheckBox b : boxes) {
            if (b.isSelected()) {
                out.add(b.getActionCommand());
            }
        }
        out.addAll(others);
        return String.join(", ", out);
    }

    @Override
    public boolean stopCellEditing() {
        popup.setVisible(false);
        return super.stopCellEditing();
    }

    static Set<String> parse(String text) {
        return Arrays.stream(text.split("[,; ]+")).map(String::strip).filter(s -> !s.isEmpty()).map(String::toUpperCase)
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }
}
