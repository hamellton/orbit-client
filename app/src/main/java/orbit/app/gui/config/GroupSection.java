package orbit.app.gui.config;

import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import orbit.config.BotConfig;

/** The Group section (the reference bot's invitations): accepting, rejecting, inviting, leaving, kicking, the lead. */
final class GroupSection implements Section {

    private static final BotConfig.Accept[] ACCEPT = BotConfig.Accept.values();
    private final JComboBox<String> accept = new JComboBox<>(new String[] {orbit.app.I18n.t("Не принимать"),
            orbit.app.I18n.t("Только из списка"), orbit.app.I18n.t("От всех")});
    private final JCheckBox reject = new JCheckBox(orbit.app.I18n.t("Отклонять остальные (иначе молчать)"));
    private final JCheckBox invite = new JCheckBox(orbit.app.I18n.t("Приглашать игроков из списка"));
    private final JTextArea players = new JTextArea(5, 40);
    private final JCheckBox leave = new JCheckBox(orbit.app.I18n.t("Выходить, если в группе никого из списка"));
    private final JCheckBox kick = new JCheckBox(orbit.app.I18n.t("Исключать не из списка (если лидер)"));
    private final JTextField leader = new JTextField(20);
    private final JComboBox<String> mode = new JComboBox<>(new String[] {orbit.app.I18n.t("Не менять"), orbit.app.I18n.t("Только лидер"), orbit.app.I18n.t("Все участники")});
    private final JComponent view;

    GroupSection() {
        view = new Form()
                .section(orbit.app.I18n.t("Приглашения"))
                .row(orbit.app.I18n.t("Принимать"), accept)
                .row("", reject)
                .note(orbit.app.I18n.t("«Не принимать» + «Отклонять» = блок приглашений."))
                .section(orbit.app.I18n.t("Список игроков"))
                .row(orbit.app.I18n.t("Игроки"), PlayerPicker.withButton(players))
                .note(orbit.app.I18n.t("Ник или [TAG], по строке или через запятую. Общий для вкладки."))
                .row("", invite)
                .section(orbit.app.I18n.t("Своя группа"))
                .row("", leave)
                .row("", kick)
                .row(orbit.app.I18n.t("Передать лидерство"), leader)
                .note(orbit.app.I18n.t("Ник; пусто — не передавать."))
                .row(orbit.app.I18n.t("Кто может приглашать"), mode)
                .build(true);
    }

    @Override
    public Group group() {
        return Group.EXTRA;
    }

    @Override
    public Boolean on() {
        return accept.getSelectedIndex() != 0 || invite.isSelected() || leave.isSelected() || kick.isSelected();
    }

    @Override
    public String title() {
        return orbit.app.I18n.t("Группа");
    }

    @Override
    public JComponent view() {
        return view;
    }

    @Override
    public void load(BotConfig c) {
        BotConfig.GroupRules g = c.group();
        accept.setSelectedIndex(g.accept().ordinal());
        reject.setSelected(g.rejectOthers());
        invite.setSelected(g.invite());
        players.setText(String.join("\n", g.players()));
        leave.setSelected(g.leaveWithoutListed());
        kick.setSelected(g.kickUnlisted());
        leader.setText(g.leader());
        mode.setSelectedIndex(g.openInvites() == null ? 0 : g.openInvites() ? 2 : 1);
    }

    @Override
    public BotConfig apply(BotConfig c) {
        Boolean open = mode.getSelectedIndex() == 0 ? null : mode.getSelectedIndex() == 2;
        BotConfig.GroupRules g = new BotConfig.GroupRules(ACCEPT[accept.getSelectedIndex()], reject.isSelected(),
                invite.isSelected(), SafetySection.names(players.getText()), leave.isSelected(), kick.isSelected(),
                leader.getText(), open);
        return g.equals(c.group()) ? c : c.withGroup(g);
    }
}
