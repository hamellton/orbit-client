package orbit.app.gui.config;

import com.fasterxml.jackson.databind.node.ObjectNode;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JSpinner;
import orbit.bot.run.DispatchCare;
import orbit.config.BotConfig;

/**
 * Dispatch (the dispatch's retrievers, as the reference bot and the reference plugin's DispatchNew): on or off, which retriever, how many of
 * it at once, slots left free, the instant finish. Works with any module. Writes {@code modules.dispatch}.
 */
final class DispatchSection implements Section {

    static final String KEY = DispatchCare.KEY;

    private final JCheckBox enabled = new JCheckBox(orbit.app.I18n.t("Send collectors myself"));
    private final JComboBox<String> retriever = new JComboBox<>(
            DispatchCare.KINDS.stream().map(DispatchCare.Kind::label).toArray(String[]::new));
    private final JSpinner count = Form.number(1, 5, 1);
    private final JSpinner freeSlots = Form.number(0, 5, 1);
    private final JCheckBox instant = new JCheckBox(orbit.app.I18n.t("Finish instantly with a Quick Coupon"));
    private final JComponent view;

    DispatchSection() {
        view = new Form()
                .section(orbit.app.I18n.t("Dispatch"))
                .row("", enabled)
                .note(orbit.app.I18n.t("Works with any module, without the game window: once a minute checks the slots, takes the finished ones, into a free one")
                        + orbit.app.I18n.t(" slot sends the selected one. Leaves it alone in gates and on the Mimesis escort. The price is checked")
                        + orbit.app.I18n.t(" in advance; a server refusal — 30 min pause."))
                .row(orbit.app.I18n.t("Collector"), retriever)
                .row(orbit.app.I18n.t("No more of these in progress than"), count)
                .row(orbit.app.I18n.t("Keep empty slots"), freeSlots)
                .row("", instant)
                .build(true);
    }

    @Override
    public Group group() {
        return Group.EXTRA;
    }

    @Override
    public Boolean on() {
        return enabled.isSelected();
    }

    @Override
    public String title() {
        return orbit.app.I18n.t("Dispatch");
    }

    @Override
    public JComponent view() {
        return view;
    }

    @Override
    public void load(BotConfig c) {
        ObjectNode s = c.moduleSettings(KEY);
        enabled.setSelected(s.path("enabled").asBoolean(false));
        DispatchCare.Kind k = DispatchCare.byName(s.path("retriever").asText("R-01"));
        retriever.setSelectedIndex(Math.max(0, DispatchCare.KINDS.indexOf(k != null ? k : DispatchCare.byName("R-01"))));
        Form.set(count, s.path("count").asInt(5));
        Form.set(freeSlots, s.path("freeSlots").asInt(0));
        instant.setSelected(s.path("instant").asBoolean(false));
    }

    @Override
    public BotConfig apply(BotConfig c) {
        if (!enabled.isSelected() && !c.modules().containsKey(KEY)) {
            return c; // never set: the config keeps no section
        }
        ObjectNode s = c.moduleSettings(KEY);
        s.put("enabled", enabled.isSelected());
        s.put("retriever", DispatchCare.KINDS.get(Math.max(0, retriever.getSelectedIndex())).name());
        s.put("count", Form.intOf(count));
        s.put("freeSlots", Form.intOf(freeSlots));
        s.put("instant", instant.isSelected());
        return c.withModuleSettings(KEY, s);
    }
}
