package orbit.app.gui.config;

import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JSpinner;
import orbit.config.BotConfig;

/** The Safety section: repair thresholds, healing, deaths; simple on top, the rest under «Тонкая настройка». */
final class SafetySection implements Section {

    private static final String[] REVIVE = {"BASE", "PORTAL", "SPOT"};
    private static final String[] REVIVE_NAMES = {orbit.app.I18n.t("На базе"), orbit.app.I18n.t("У портала"), orbit.app.I18n.t("На месте")};

    private final JSpinner repairMin = Form.percent();
    private final JSpinner repairMax = Form.percent();
    private final JSpinner repairNoNpc = Form.percent();
    private final JSpinner repairShield = Form.percent();
    private final GeneralSection.ModeRow repairMode = new GeneralSection.ModeRow();
    private final Threshold healHp = new Threshold(orbit.app.I18n.t("Лечение при HP ниже"));
    private final Threshold healShield = new Threshold(orbit.app.I18n.t("Щит (Aegis, Hammerclaw) при щите ниже"));
    private final Threshold healPod = new Threshold(orbit.app.I18n.t("Ремкапсула (Aegis, Hammerclaw) при HP ниже"));
    private final Threshold escape = new Threshold(orbit.app.I18n.t("Под огнём у портала прыгать при HP ниже"));
    private final JCheckBox oneWay = new JCheckBox(orbit.app.I18n.t("Прыгать и в порталы без пути назад (5-2 → 5-3, 5-3 → 4-4)"));
    private final JSpinner maxDeaths = Form.number(0, 100_000, 1);
    private final JSpinner maxDeathsPerPlayer = Form.number(0, 1_000, 1);
    private final JSpinner honorBreak = Form.number(0, 600, 5);
    private final JComboBox<String> revive = new JComboBox<>(REVIVE_NAMES);
    private final JSpinner paidRevives = Form.number(0, 50, 1);
    private final JSpinner paidMinutes = Form.number(1, 120, 1);
    private final JSpinner waitBefore = Form.number(0, 3600, 5);
    private final JSpinner waitAfter = Form.number(0, 3600, 5);
    private static final BotConfig.FleeMode[] FLEE_MODES = BotConfig.FleeMode.values();
    private final JComboBox<String> fleeMode = new JComboBox<>(new String[] {orbit.app.I18n.t("Не убегать"), orbit.app.I18n.t("Только от атакующих"),
            orbit.app.I18n.t("От всех врагов рядом"), orbit.app.I18n.t("Только от списка")});
    private final javax.swing.JTextArea fleePlayers = new javax.swing.JTextArea(3, 40);
    private final javax.swing.JTextArea fleeNever = new javax.swing.JTextArea(3, 40);
    private final JSpinner fleeSight = Form.number(300, 10_000, 100);
    private final JSpinner fleeRemember = Form.number(5, 3_600, 5);
    private final JCheckBox fleeJump = new JCheckBox(orbit.app.I18n.t("Прыгать, если догоняют или бьют у портала"));
    private final JSpinner fleeWait = Form.number(0, 3_600, 10);
    private final JCheckBox avoid = new JCheckBox(orbit.app.I18n.t("Обходить тех, кто стрелял или убил (за сессию), дальше чем"));
    private final JSpinner avoidRadius = Form.number(500, 10_000, 100);
    private final JCheckBox stations = new JCheckBox(orbit.app.I18n.t("Держаться дальше от чужих станций кланов, на"));
    private final JSpinner stationRadius = Form.number(500, 5_000, 100);
    private final TwoLevel levels;
    private final JComponent view;

    SafetySection() {
        maxDeathsPerPlayer.setToolTipText(orbit.app.I18n.t("Сколько раз один игрок может уничтожить корабль за запуск, потом бот ")
                + orbit.app.I18n.t("останавливается; 0 — без лимита"));
        honorBreak.setToolTipText(orbit.app.I18n.t("Игра написала минус честь за убийство — бот выходит из игры на столько минут, потом")
                + orbit.app.I18n.t(" заходит снова; 0 — не выходить"));
        stations.addActionListener(e -> stationRadius.setEnabled(stations.isSelected()));
        Form top = new Form()
                .row(orbit.app.I18n.t("На ремонт при HP ниже, %"), repairMin)
                .row(orbit.app.I18n.t("Ремонт до HP, %"), repairMax)
                .row(orbit.app.I18n.t("Возрождение"), revive)
                .row(orbit.app.I18n.t("Стоп после смертей (0 — без лимита)"), maxDeaths)
                .row(orbit.app.I18n.t("От кого убегать"), fleeMode);
        Form fine = new Form()
                .section(orbit.app.I18n.t("Ремонт"))
                .row(orbit.app.I18n.t("Без целей — на ремонт при HP ниже, %"), repairNoNpc)
                .row(orbit.app.I18n.t("Ждать щит до, %"), repairShield)
                .row(orbit.app.I18n.t("Конфиг при ремонте"), repairMode.view())
                .row("", escape.view())
                .row("", oneWay)
                .note(orbit.app.I18n.t("Без галочки бот там не прыгает (и при бегстве): лечится у портала, обратно — только кругом через все карты."))
                .section(orbit.app.I18n.t("Лечение на ходу"))
                .row("", healHp.view())
                .row("", healShield.view())
                .row("", healPod.view())
                .note(orbit.app.I18n.t("Жмёт то, что есть на корабле; вне боя — и ремробот."))
                .section(orbit.app.I18n.t("Бегство от игроков"))
                .row(orbit.app.I18n.t("Список"), PlayerPicker.withButton(fleePlayers))
                .row(orbit.app.I18n.t("Не убегать от"), PlayerPicker.withButton(fleeNever))
                .note(orbit.app.I18n.t("Ник или [TAG], по строке или через запятую. Группа и союзники — не враги."))
                .row(orbit.app.I18n.t("«Рядом» — ближе чем"), fleeSight)
                .row(orbit.app.I18n.t("Помнить игрока, с"), fleeRemember)
                .row("", fleeJump)
                .row(orbit.app.I18n.t("После прыжка ждать, с"), fleeWait)
                .note(orbit.app.I18n.t("Летит к порталу, куда успеет первым, потом возвращается."))
                .row("", Form.inline(avoid, avoidRadius))
                .note(orbit.app.I18n.t("Не убегает на портал: работает дальше, но на другом краю карты. Работает и при «Не убегать».")
                        + orbit.app.I18n.t(" Выключено — бьёт свою цель, а от остальных только кружит в стороне."))
                .row("", Form.inline(stations, stationRadius))
                .note(orbit.app.I18n.t("Станции чужих компаний стреляют (Blacklight): цели и ящики под ними не берёт, облетает."))
                .section(orbit.app.I18n.t("Гибель"))
                .row(orbit.app.I18n.t("…из них от одного игрока (0 — без лимита)"), maxDeathsPerPlayer)
                .row(orbit.app.I18n.t("Минус честь — перерыв, мин (0 — нет)"), honorBreak)
                .note(orbit.app.I18n.t("Возрождение — любой ценой; не хватит средств — на базе."))
                .row(orbit.app.I18n.t("Платно подряд, раз"), paidRevives)
                .row(orbit.app.I18n.t("«Подряд» — убит за, мин"), paidMinutes)
                .note(orbit.app.I18n.t("Потом раз на базе, счёт заново. 0 — без лимита."))
                .row(orbit.app.I18n.t("Ждать до возрождения, с"), waitBefore)
                .row(orbit.app.I18n.t("Ждать после возрождения, с"), waitAfter);
        levels = new TwoLevel(top, fine);
        view = levels.view();
    }

    @Override
    public String title() {
        return orbit.app.I18n.t("Безопасность");
    }

    @Override
    public JComponent view() {
        return view;
    }

    @Override
    public void load(BotConfig c) {
        BotConfig.Safety s = c.safety();
        Form.setFraction(repairMin, s.repairHpMin());
        Form.setFraction(repairMax, s.repairHpMax());
        Form.setFraction(repairNoNpc, s.repairHpNoNpc());
        Form.setFraction(repairShield, s.repairToShield());
        repairMode.set(s.repairMode());
        escape.set(s.escapeHp());
        oneWay.setSelected(s.oneWayJumps());
        healHp.set(s.heal().hpBelow());
        healShield.set(s.heal().shieldBelow());
        healPod.set(s.heal().hpPodBelow());
        Form.set(maxDeaths, Math.max(0, s.maxDeaths()));
        Form.set(maxDeathsPerPlayer, s.maxDeathsPerPlayer());
        Form.set(honorBreak, s.honorBreakMinutes());
        int r = java.util.Arrays.asList(REVIVE).indexOf(s.revive());
        revive.setSelectedIndex(r < 0 ? 1 : r);
        Form.set(paidRevives, Math.max(0, s.paidRevives()));
        Form.set(paidMinutes, Math.max(1, s.paidReviveMinutes()));
        Form.set(waitBefore, s.waitBeforeReviveSec());
        Form.set(waitAfter, s.waitAfterReviveSec());
        BotConfig.Flee f = c.flee();
        fleeMode.setSelectedIndex(f.mode().ordinal());
        fleePlayers.setText(String.join("\n", f.players()));
        fleeNever.setText(String.join("\n", f.never()));
        Form.set(fleeSight, f.sight());
        Form.set(fleeRemember, f.rememberSec());
        fleeJump.setSelected(f.jump());
        Form.set(fleeWait, f.waitSec());
        avoid.setSelected(f.avoid());
        Form.set(avoidRadius, f.avoidRadius());
        stations.setSelected(f.stationRadius() > 0);
        Form.set(stationRadius, f.stationRadius() > 0 ? f.stationRadius() : BotConfig.Flee.STATION_RADIUS);
        stationRadius.setEnabled(stations.isSelected());
    }

    @Override
    public BotConfig apply(BotConfig c) {
        if (Form.intOf(repairMin) > Form.intOf(repairMax)) {
            throw new IllegalArgumentException(orbit.app.I18n.t("Безопасность: «На ремонт» выше, чем «Ремонт до»"));
        }
        BotConfig.Flee f = new BotConfig.Flee(FLEE_MODES[fleeMode.getSelectedIndex()], names(fleePlayers.getText()),
                names(fleeNever.getText()), Form.intOf(fleeSight), Form.intOf(fleeRemember), fleeJump.isSelected(),
                Form.intOf(fleeWait), avoid.isSelected(), Form.intOf(avoidRadius),
                stations.isSelected() ? Form.intOf(stationRadius) : 0);
        if (!f.equals(c.flee())) {
            c = c.withFlee(f);
        }
        return c.withSafety(new BotConfig.Safety(Form.fraction(repairMin), Form.fraction(repairMax),
                Form.fraction(repairNoNpc), Form.fraction(repairShield), repairMode.get(),
                new BotConfig.Heal(healHp.get(), healShield.get(), healPod.get()), Form.intOf(maxDeaths),
                REVIVE[revive.getSelectedIndex()], Form.intOf(waitBefore), Form.intOf(waitAfter),
                Form.intOf(paidRevives), Form.intOf(paidMinutes), escape.get(), oneWay.isSelected(),
                Form.intOf(maxDeathsPerPlayer), Form.intOf(honorBreak)));
    }

    static java.util.Set<String> names(String text) {
        java.util.Set<String> out = new java.util.TreeSet<>();
        for (String part : text.split("[,\n]+")) {
            if (!part.isBlank()) {
                out.add(part.strip());
            }
        }
        return out;
    }

    /** A checkbox and a percentage; off = -1. */
    private static final class Threshold {

        private final JCheckBox on;
        private final JSpinner value = Form.percent();

        Threshold(String label) {
            on = new JCheckBox(label);
            on.addActionListener(e -> value.setEnabled(on.isSelected()));
        }

        JComponent view() {
            return Form.inline(on, value, new JLabel("%"));
        }

        void set(double v) {
            on.setSelected(v >= 0);
            Form.setFraction(value, v >= 0 ? v : 0.5);
            value.setEnabled(v >= 0);
        }

        double get() {
            return on.isSelected() ? Form.fraction(value) : -1;
        }
    }
}
