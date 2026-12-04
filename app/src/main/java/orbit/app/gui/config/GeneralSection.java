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

    static final String[] MODULE_NAMES = {orbit.app.I18n.t("Убийство и сбор"), orbit.app.I18n.t("Убийство NPC"), orbit.app.I18n.t("Сбор ящиков"), orbit.app.I18n.t("Кубиконы"), orbit.app.I18n.t("Врата (GG)"),
            orbit.app.I18n.t("Палладий"), orbit.app.I18n.t("Квесты"), orbit.app.I18n.t("Бегемот"), orbit.app.I18n.t("LoW (групповые врата)"),
            orbit.app.I18n.t("Мимесис (эскорт фрейтера)"), orbit.app.I18n.t("Не поддерживается")};

    private final JComboBox<String> module = new JComboBox<>(MODULE_NAMES);
    private final MapBox map;
    private final ModeRow offensive = new ModeRow();
    private final ModeRow roam = new ModeRow();
    private final ModeRow run = new ModeRow();
    private final JCheckBox runFromEnemies = new JCheckBox(orbit.app.I18n.t("Убегать от врагов, которые атакуют или приближаются"));
    private final JCheckBox runInSight = new JCheckBox(orbit.app.I18n.t("Убегать, как только враг виден"));
    private final JSpinner remember = Form.number(0, 3600, 30);
    private final JCheckBox sequential = new JCheckBox(orbit.app.I18n.t("По порядку, а не случайно"));
    private final JCheckBox onlyPreferred = new JCheckBox(orbit.app.I18n.t("Бить только в предпочтительной зоне"));
    private final JCheckBox runTravel = new JCheckBox(orbit.app.I18n.t("Перелёты — в конфиге бегства"));
    private final JCheckBox runChase = new JCheckBox(orbit.app.I18n.t("Догонять цель в конфиге бегства"));
    private final JCheckBox avoidMines = new JCheckBox(orbit.app.I18n.t("Обходить мины"));
    private final JCheckBox humanPauses = new JCheckBox(orbit.app.I18n.t("Человеческие паузы перед действиями"));
    private final JCheckBox avoidBases = new JCheckBox(orbit.app.I18n.t("Облетать вражеские базы на"));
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
                .section(orbit.app.I18n.t("Конфиг корабля и формация"))
                .row(orbit.app.I18n.t("Атака"), offensive.view())
                .row(orbit.app.I18n.t("Полёт и сбор"), roam.view())
                .row(orbit.app.I18n.t("Бегство"), run.view())
                .row("", runTravel)
                .row("", runChase)
                .row("", avoidMines)
                .note(orbit.app.I18n.t("Обходит все мины, ящики у мин не берёт."))
                .row("", Form.inline(avoidBases, baseRadius))
                .note(orbit.app.I18n.t("Чужие клановые станции, штабы и турели чужих фракций."))
                .note(orbit.app.I18n.t("Догоняет, если цель дальше радиуса на 300+."))
                .section(orbit.app.I18n.t("Поведение"))
                .row("", humanPauses)
                .note(orbit.app.I18n.t("Задержка «как у человека» перед выбором цели, выстрелом, ракетами, прыжком, выходом, выпуском питомца,")
                        + orbit.app.I18n.t(" ремонтом. Выключено — сразу (быстрее успевает к цели). Защита от повторов остаётся всегда."))
                .section(orbit.app.I18n.t("Облёт карты"))
                .row("", sequential)
                .row("", onlyPreferred)
                .section(orbit.app.I18n.t("Сессии"))
                .row(orbit.app.I18n.t("Работать, мин"), work)
                .row(orbit.app.I18n.t("Перерыв, мин"), rest)
                .row(orbit.app.I18n.t("Разброс ±, мин"), jitter)
                .note(orbit.app.I18n.t("0 — без ограничения. Сессии не выходят за окна расписания."))
                .section(orbit.app.I18n.t("Описание"))
                .wide(new JScrollPane(description), false)
                .build(true);
    }

    /** What each module does, one line under the header's selector. */
    static String about(BotConfig.Module m) {
        return switch (m) {
            case KILL_COLLECT -> orbit.app.I18n.t("Бьёт NPC из раздела «Атака» и собирает ящики из «Сбор» на рабочей карте.");
            case KILL -> orbit.app.I18n.t("Бьёт NPC из раздела «Атака» на рабочей карте, ящики не собирает.");
            case COLLECT -> orbit.app.I18n.t("Собирает ящики из раздела «Сбор» на рабочей карте, NPC не бьёт.");
            case CUBIKON -> orbit.app.I18n.t("Кубиконы по таймерам спавна. Настройки — раздел «Кубы».");
            case GALAXY_GATE -> orbit.app.I18n.t("Галактические врата и Вечные врата (EBG). Настройки — «Врата» и «Вечные врата».");
            case PALLADIUM -> orbit.app.I18n.t("Палладий на 5-3 и его продажа. Настройки — раздел «Палладий».");
            case QUESTS -> orbit.app.I18n.t("Берёт квесты у квестодателя и выполняет их. Настройки — раздел «Квесты».");
            case BEHEMOTH -> orbit.app.I18n.t("Mindfire Behemoth на BL-картах. Настройки — раздел «Бегемот».");
            case LOW -> orbit.app.I18n.t("Групповые врата LoW своими аккаунтами. Настройки — раздел «LoW».");
            case MIMESIS -> orbit.app.I18n.t("Эскорт EM Freighter, между рейсами фарм ключей на рабочей карте. Настройки — раздел «Мимесис».");
            case UNSUPPORTED -> orbit.app.I18n.t("Модуль из импортированного профиля, которого в программе нет — выберите другой.");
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
        return orbit.app.I18n.t("Общее");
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

        private final JComboBox<String> config = new JComboBox<>(new String[] {orbit.app.I18n.t("Конфиг 1"), orbit.app.I18n.t("Конфиг 2")});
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
