package orbit.app.gui.config;

import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import orbit.config.BotConfig;
import orbit.config.ItemCatalog;
import orbit.world.maps.MapCatalog;

/**
 * General: ship configuration and formation per situation, enemies, roaming, sessions. The module and the working map
 * are this section's fields too, but the window shows them in its header above everything ({@link #moduleBox},
 * {@link #mapBox}): the module decides which other parts matter.
 */
final class GeneralSection implements Section {

    /** Translated anew after a change of the window's language; the same object within one language. */
    static String[] MODULE_NAMES() {
        return orbit.world.I18n.cached("orbit/app/gui/config/GeneralSection.java#MODULE_NAMES", () -> new String[] {orbit.app.I18n.t("Kill and collect"), orbit.app.I18n.t("NPC kill"), orbit.app.I18n.t("Box collecting"), orbit.app.I18n.t("Cubikons"), orbit.app.I18n.t("Gates (GG)"),
            orbit.app.I18n.t("Palladium"), orbit.app.I18n.t("Quests"), orbit.app.I18n.t("Behemoth"), orbit.app.I18n.t("LoW (group gate)"),
            orbit.app.I18n.t("Mimesis (freighter escort)"), orbit.app.I18n.t("Not supported")});
    }

    private final JComboBox<String> module = new ModuleBox(MODULE_NAMES()); // by category, with a search
    private final MapBox map;
    private final ModeRow offensive = new ModeRow();
    private final ModeRow roam = new ModeRow();
    private final ModeRow run = new ModeRow();
    private final JCheckBox runFromEnemies = new JCheckBox(orbit.app.I18n.t("Flee from enemies that attack or approach"));
    private final JCheckBox runInSight = new JCheckBox(orbit.app.I18n.t("Flee as soon as an enemy is seen"));
    private final JSpinner remember = Form.number(0, 3600, 30);
    private final JCheckBox sequential = new JCheckBox(orbit.app.I18n.t("In order, not randomly"));
    private final JCheckBox onlyPreferred = new JCheckBox(orbit.app.I18n.t("Attack only in the preferred zone"));
    private final JCheckBox runTravel = new JCheckBox(orbit.app.I18n.t("Travel — in the flee config"));
    private final JCheckBox runChase = new JCheckBox(orbit.app.I18n.t("Chase the target in the flee config"));
    private final JCheckBox avoidMines = new JCheckBox(orbit.app.I18n.t("Avoid mines"));
    private final JCheckBox humanPauses = new JCheckBox(orbit.app.I18n.t("Human-like pauses before actions"));
    private final JCheckBox avoidBases = new JCheckBox(orbit.app.I18n.t("Fly around enemy bases at"));
    private final JSpinner baseRadius = Form.number(100, 3000, 50);
    private final JTextArea description = new JTextArea(5, 50);
    private final JSpinner work = Form.number(0, 24 * 60, 10);
    private final JSpinner rest = Form.number(0, 24 * 60, 5);
    private final JSpinner jitter = Form.number(0, 120, 1);
    private final JComponent view;

    GeneralSection(MapCatalog maps) {
        map = new MapBox(maps);
        description.setLineWrap(true);
        avoidBases.addActionListener(e -> baseRadius.setEnabled(avoidBases.isSelected()));
        description.setWrapStyleWord(true);
        view = new Form()
                .section(orbit.app.I18n.t("Ship config and formation"))
                .row(orbit.app.I18n.t("Attack"), offensive.view())
                .row(orbit.app.I18n.t("Flight and collecting"), roam.view())
                .row(orbit.app.I18n.t("Flee"), run.view())
                .row("", runTravel)
                .row("", runChase)
                .row("", avoidMines)
                .note(orbit.app.I18n.t("Avoids all mines, doesn't take boxes near mines."))
                .row("", Form.inline(avoidBases, baseRadius))
                .note(orbit.app.I18n.t("Other clans' stations, other factions' HQs and turrets."))
                .note(orbit.app.I18n.t("Chases if the target is 300+ beyond the radius."))
                .section(orbit.app.I18n.t("Behaviour"))
                .row("", humanPauses)
                .note(orbit.app.I18n.t("A «human-like» delay before picking a target, firing, rockets, jumping, logging out, launching the pet,")
                        + orbit.app.I18n.t(" repair. Off — at once (reaches the target faster). Repeat protection always stays."))
                .section(orbit.app.I18n.t("Map tour"))
                .row("", sequential)
                .row("", onlyPreferred)
                .section(orbit.app.I18n.t("Sessions"))
                .row(orbit.app.I18n.t("Work, min"), work)
                .row(orbit.app.I18n.t("Break, min"), rest)
                .row(orbit.app.I18n.t("Spread ±, min"), jitter)
                .note(orbit.app.I18n.t("0 — no limit. Sessions don't go beyond the schedule windows."))
                .section(orbit.app.I18n.t("Description"))
                .wide(new JScrollPane(description), false)
                .build(true);
    }

    /** What each module does, one line under the header's selector. */
    static String about(BotConfig.Module m) {
        return switch (m) {
            case KILL_COLLECT -> orbit.app.I18n.t("Attacks NPCs from the «Attack» section and collects boxes from «Collecting» on the working map.");
            case KILL -> orbit.app.I18n.t("Attacks NPCs from the «Attack» section on the working map, does not collect boxes.");
            case COLLECT -> orbit.app.I18n.t("Collects boxes from the «Collecting» section on the working map, does not attack NPC.");
            case CUBIKON -> orbit.app.I18n.t("Cubikons by spawn timers. Settings — the «Cubes» section.");
            case GALAXY_GATE -> orbit.app.I18n.t("Galaxy Gates and the Eternal Gate (EBG). Settings: «Gates» and «Eternal Gate».");
            case PALLADIUM -> orbit.app.I18n.t("Palladium on 5-3 and selling it. Settings — the «Palladium» section.");
            case QUESTS -> orbit.app.I18n.t("Takes quests from the quest giver and completes them. Settings: the «Quests» section.");
            case BEHEMOTH -> orbit.app.I18n.t("Mindfire Behemoth on the BL maps. Settings: the «Behemoth» section.");
            case LOW -> orbit.app.I18n.t("The LoW group gate with your own accounts. Settings: the «LoW» section.");
            case MIMESIS -> orbit.app.I18n.t("EM Freighter escort, farming keys on the working map between runs. Settings — the «Mimesis» section.");
            case UNSUPPORTED -> orbit.app.I18n.t("A module from an imported profile that the program does not have — choose another.");
        };
    }

    /** The module selector (the window's header). */
    JComboBox<String> moduleBox() {
        return module;
    }

    /** The working map (the window's header). */
    JComponent mapBox() {
        return map;
    }

    BotConfig.Module selectedModule() {
        return BotConfig.Module.values()[Math.max(0, module.getSelectedIndex())];
    }

    void selectModule(BotConfig.Module m) {
        module.setSelectedIndex(m.ordinal());
    }

    @Override
    public String title() {
        return orbit.app.I18n.t("General");
    }

    @Override
    public JComponent view() {
        return view;
    }

    @Override
    public void load(BotConfig c) {
        module.setSelectedIndex(c.module().ordinal());
        map.setMap(c.general().workingMap());
        offensive.set(c.general().offensive());
        roam.set(c.general().roam());
        run.set(c.general().run());
        runFromEnemies.setSelected(c.general().runFromEnemies());
        runInSight.setSelected(c.general().runFromEnemiesInSight());
        Form.set(remember, c.general().rememberEnemiesSec());
        sequential.setSelected(c.general().roamSequential());
        onlyPreferred.setSelected(c.general().onlyKillPreferred());
        runTravel.setSelected(c.general().runModeTravel());
        runChase.setSelected(c.general().runModeChase());
        avoidMines.setSelected(c.general().avoidMines());
        avoidBases.setSelected(c.general().baseRadius() > 0);
        Form.set(baseRadius, c.general().baseRadius() > 0 ? c.general().baseRadius() : BotConfig.General.DEFAULT_BASE_RADIUS);
        baseRadius.setEnabled(avoidBases.isSelected());
        Form.set(work, c.session().workMinutes());
        Form.set(rest, c.session().breakMinutes());
        Form.set(jitter, c.session().jitterMinutes());
        humanPauses.setSelected(c.moduleSettings("human").path("pauses").asBoolean(false));
        // a program config's description in the window's language; saved back in Russian while it is not edited
        description.setText(orbit.app.I18n.t(c.description()));
        description.setCaretPosition(0);
    }

    @Override
    public BotConfig apply(BotConfig c) {
        BotConfig.General g = new BotConfig.General(map.mapId(), offensive.get(), roam.get(), run.get(),
                c.general().runFromEnemies(), c.general().runFromEnemiesInSight(), c.general().rememberEnemiesSec(),
                sequential.isSelected(),
                onlyPreferred.isSelected(), runTravel.isSelected(), runChase.isSelected(), avoidMines.isSelected(),
                avoidBases.isSelected() ? Form.intOf(baseRadius) : 0);
        BotConfig.Session session = new BotConfig.Session(Form.intOf(work), Form.intOf(rest), Form.intOf(jitter));
        BotConfig out = c.withModule(BotConfig.Module.values()[module.getSelectedIndex()]).withGeneral(g)
                .withDescription(description.getText().strip().equals(orbit.app.I18n.t(c.description()).strip())
                        ? c.description() : description.getText().strip());
        out = session.equals(c.session()) ? out : out.withSession(session);
        com.fasterxml.jackson.databind.node.ObjectNode human = c.moduleSettings("human");
        if (!humanPauses.isSelected() && !human.has("pauses")) {
            return out; // off and never set: the config stays as it was
        }
        human.put("pauses", humanPauses.isSelected());
        return out.withModuleSettings("human", human);
    }

    /** Configuration 1/2 and a formation. */
    static final class ModeRow {

        private final JComboBox<String> config = new JComboBox<>(new String[] {orbit.app.I18n.t("Config 1"), orbit.app.I18n.t("Config 2")});
        private final ItemBox formation = new ItemBox(ItemCatalog.FORMATIONS, true);

        JComponent view() {
            return Form.inline(config, formation);
        }

        void set(BotConfig.ShipMode m) {
            config.setSelectedIndex(m.config() == 2 ? 1 : 0);
            formation.set(m.formation());
        }

        BotConfig.ShipMode get() {
            return new BotConfig.ShipMode(config.getSelectedIndex() + 1, formation.get());
        }
    }
}
