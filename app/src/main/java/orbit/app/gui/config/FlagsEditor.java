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
            case IGNORE_OWNERSHIP -> orbit.app.I18n.t("бить, даже если его начал другой игрок");
            case IGNORE_ATTACKED -> orbit.app.I18n.t("бить, даже если его бьют другие");
            case AGGRESSIVE_FOLLOW -> orbit.app.I18n.t("почти убитого (< 25 %) бить ближе — радиус × 0,75");
            case NO_CIRCLE -> orbit.app.I18n.t("не кружить вокруг");
            case KAMIKAZE -> orbit.app.I18n.t("камикадзе питомца рядом с ним");
            case PASSIVE -> orbit.app.I18n.t("бить, только если он стреляет в нас");
            case IGNORE_BOXES -> orbit.app.I18n.t("в бою с ним — только ящики рядом с ним");
            case ATTACK_SECOND -> orbit.app.I18n.t("второй целью в группе — пока не работает");
            case PET_LOCATOR -> orbit.app.I18n.t("искать пеленгатором питомца, когда его не видно");
            case USE_EMP -> orbit.app.I18n.t("EMP-01 раз за бой, когда он в радиусе (чужие теряют прицел)");
            case USE_ISH -> orbit.app.I18n.t("ISH-01, когда HP корабля ниже порога (вкладка «Убивать»)");
            case HP_LINK -> orbit.app.I18n.t("питомец в режиме HP Link, пока бьём его");
            case USE_LEECH -> orbit.app.I18n.t("техника «Энергетическая пиявка», когда готова");
            case USE_ABILITY -> orbit.app.I18n.t("способность корабля (Venom, Sentinel, Solace, Spectrum…), когда готова");
            case USE_RSB -> orbit.app.I18n.t("RSB по нему (если хоть у одного NPC стоит — RSB только по отмеченным)");
            case HOLD_TARGET -> orbit.app.I18n.t("держать цель до смерти, не бросать, даже если она долго не теряет HP (врата)");
            case RUSH -> orbit.app.I18n.t("напролом: без ремонта, бегства и обхода врагов, ИМП и стенка, пока он жив");
            case CUSTOM_RAIL -> orbit.app.I18n.t("быстрые врата: кружить с притяжением к кольцу 1 (вкладка «Врата»)");
            case CUSTOM_RAIL_2 -> orbit.app.I18n.t("быстрые врата: кружить с притяжением к кольцу 2 (вкладка «Врата»)");
            case NO_RUSH -> orbit.app.I18n.t("быстрые врата: не добивать — не держать цель и не сужать круг, когда он почти убит");
            case PRIORITY_KILL -> orbit.app.I18n.t("быстрые врата: держать цель до смерти, как только он потерял хоть сколько HP (не на ремонте)");
            case FOLLOW -> orbit.app.I18n.t("врата: преследовать — бить с радиуса преследования (вкладка «Врата»), ближе своего, сразу за ним");
            case NO_CORNER -> orbit.app.I18n.t("врата: не пускать в угол — у края карты держаться с его стороны к центру врат");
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
        button.setText(value.isEmpty() ? orbit.app.I18n.t("выбрать…") : value);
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
