package orbit.app.gui.config;

import com.fasterxml.jackson.databind.node.ObjectNode;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JSpinner;
import orbit.config.BotConfig;

/**
 * Palladium (PALLADIUM): how the full hold of palladium is sold — with one ship (fly to 5-2's trader and back) or
 * with two (the collect ship logs out, the sell ship parked at 5-2 sells, then the collect ship again), as the
 * user's the reference bot does it (the reference plugin "Palladium Hangar" settings: {@code collectHangar}, {@code sellHangar},
 * {@code goPortalChange}, {@code sellOnDie}, {@code aditionalWaitingTime}).
 */
final class PalladiumSection implements Section {

    private static final String KEY = BotConfig.Module.PALLADIUM.key();

    private final JComboBox<String> way = new JComboBox<>(new String[] {orbit.app.I18n.t("Two ships (hangar switch)"), orbit.app.I18n.t("One ship")});
    private final JCheckBox portal = new JCheckBox(orbit.app.I18n.t("Fly to a portal before switching"));
    private final JCheckBox sellOnDie = new JCheckBox(orbit.app.I18n.t("Died with palladium — straight to the selling ship"));
    private final JSpinner extraWait = Form.number(0, 300, 1);
    private final JComponent view;

    PalladiumSection() {
        way.addActionListener(e -> enableTwoShips());
        view = new Form()
                .section(orbit.app.I18n.t("Collecting"))
                .note(orbit.app.I18n.t("Map, box «ore_8» (palladium) and zones — in the «General», «Collect», «Zones» tabs."))
                .section(orbit.app.I18n.t("Selling"))
                .row(orbit.app.I18n.t("How to sell"), way)
                .note(orbit.app.I18n.t("Two ships: cargo full, log out, the selling ship becomes active on the site (it is parked")
                        + orbit.app.I18n.t(" on 5-2 at the trader), sells palladium, then the collecting ship again. One ship: fly to")
                        + orbit.app.I18n.t(" 5-2, sell, come back."))
                .note(orbit.app.I18n.t("Which ship collects and which sells — in the account settings («Accounts» → «Edit»):")
                        + orbit.app.I18n.t(" each account has its own hangars. None selected — sells one ship."))
                .row("", portal)
                .row("", sellOnDie)
                .row(orbit.app.I18n.t("Pause after switch, s"), extraWait)
                .build(true);
    }

    private void enableTwoShips() {
        boolean two = way.getSelectedIndex() == 0;
        portal.setEnabled(two);
        sellOnDie.setEnabled(two);
        extraWait.setEnabled(two);
    }

    @Override
    public Group group() {
        return Group.MODULE;
    }

    @Override
    public java.util.Set<BotConfig.Module> modules() {
        return java.util.Set.of(BotConfig.Module.PALLADIUM);
    }

    @Override
    public String title() {
        return orbit.app.I18n.t("Palladium");
    }

    @Override
    public JComponent view() {
        return view;
    }

    @Override
    public void load(BotConfig c) {
        ObjectNode m = c.moduleSettings(KEY);
        boolean two = m.path("twoShips").asBoolean(true);
        way.setSelectedIndex(two ? 0 : 1);
        portal.setSelected(m.path("goPortalChange").asBoolean(false));
        sellOnDie.setSelected(m.path("sellOnDie").asBoolean(true));
        Form.set(extraWait, m.path("aditionalWaitingTime").asInt(5));
        enableTwoShips();
    }

    @Override
    public BotConfig apply(BotConfig c) {
        ObjectNode m = c.moduleSettings(KEY);
        boolean untouched = c.module() != BotConfig.Module.PALLADIUM && m.isEmpty();
        boolean two = way.getSelectedIndex() == 0;
        if (m.has("twoShips") || !two) {
            m.put("twoShips", two); // the reference bot has no such key: two ships whenever there are two hangars
        }
        // collectHangar/sellHangar (the reference bot's) stay as imported: used until the account has its own pair
        m.put("goPortalChange", portal.isSelected());
        m.put("sellOnDie", sellOnDie.isSelected());
        m.put("aditionalWaitingTime", Form.intOf(extraWait));
        if (untouched && two && !portal.isSelected() && sellOnDie.isSelected() && Form.intOf(extraWait) == 5) {
            return c; // nothing set for a config of another module: do not add the section
        }
        return c.withModuleSettings(KEY, m);
    }
}
