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
    private final JComboBox<String> accept = new JComboBox<>(new String[] {orbit.app.I18n.t("Do not accept"),
            orbit.app.I18n.t("Only from the list"), orbit.app.I18n.t("From everyone")});
    private final JCheckBox reject = new JCheckBox(orbit.app.I18n.t("Decline the rest (otherwise stay silent)"));
    private final JCheckBox invite = new JCheckBox(orbit.app.I18n.t("Invite players from the list"));
    private final JTextArea players = new JTextArea(5, 40);
    private final JCheckBox leave = new JCheckBox(orbit.app.I18n.t("Log out if nobody from the list is in the group"));
    private final JCheckBox kick = new JCheckBox(orbit.app.I18n.t("Kick those not on the list (if leader)"));
    private final JTextField leader = new JTextField(20);
    private final JComboBox<String> mode = new JComboBox<>(new String[] {orbit.app.I18n.t("Do not change"), orbit.app.I18n.t("Leader only"), orbit.app.I18n.t("All members")});
    private final JComponent view;

    GroupSection() {
        view = new Form()
                .section(orbit.app.I18n.t("Invitations"))
                .row(orbit.app.I18n.t("Accept"), accept)
                .row("", reject)
                .note(orbit.app.I18n.t("«Don't accept» + «Decline» = invitations blocked."))
                .section(orbit.app.I18n.t("Player list"))
                .row(orbit.app.I18n.t("Players"), PlayerPicker.withButton(players))
                .note(orbit.app.I18n.t("Nick or [TAG], one per line or comma-separated. Shared by the tab."))
                .row("", invite)
                .section(orbit.app.I18n.t("Own group"))
                .row("", leave)
                .row("", kick)
                .row(orbit.app.I18n.t("Pass leadership"), leader)
                .note(orbit.app.I18n.t("Nick; empty — don't pass."))
                .row(orbit.app.I18n.t("Who can invite"), mode)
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
        return orbit.app.I18n.t("Group");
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
