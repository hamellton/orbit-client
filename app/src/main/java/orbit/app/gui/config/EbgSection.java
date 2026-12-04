package orbit.app.gui.config;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.util.List;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import orbit.config.BotConfig;

/**
 * The Eternal Gate section (EBG, docs/EBG.md). Two levels (user's choice 2026-12-04): on top on or off, how many runs,
 * the map, the wave to stop on, the CPU craft and what then; under «Тонкая настройка» (closed at first) the CPU stock, the
 * lasers enriched before a run, the Uber Kristallons, the boosters and the abilities. Writes {@code modules.gate.eternal}
 * and the gate list, the keys as before.
 */
final class EbgSection implements Section {

    static final String KEY = GateSection.KEY;
    static final String[] MAPS = {orbit.app.I18n.t("Своей компании"), "1-BL", "2-BL", "3-BL"};
    static final String[] OUT = {orbit.app.I18n.t("Улететь на базу и выйти из игры"), orbit.app.I18n.t("Ждать на месте")};
    static final String[] BRAKE = {orbit.app.I18n.t("Самоубийство у NPC (быстро, следующий забег сразу)"), orbit.app.I18n.t("Выйти порталом домой")};
    static final List<String> BOOSTERS = List.of("DAMAGE", "DAMAGE_LASER", "HITCHANCE_LASER", "HITPOINTS",
            "ABILITY_COOLDOWN_TIME", "DAMAGE_ROCKETS", "SHIELD", "SPEED");
    static final String[] BOOSTERS_RU = {orbit.app.I18n.t("Урон"), orbit.app.I18n.t("Урон лазеров"), orbit.app.I18n.t("Точность лазеров"), orbit.app.I18n.t("Корпус (HP)"), orbit.app.I18n.t("Перезарядка"),
        orbit.app.I18n.t("Урон ракет"), orbit.app.I18n.t("Щит"), orbit.app.I18n.t("Скорость")};
    static final int[] BOOSTERS_DEFAULT = {0, 0, 0, 1, 1, 1, 2, 2};
    static final String HARD_NPCS = "uberkristallon, strokelight barrage, uberprotegit";

    private final JCheckBox on = new JCheckBox(orbit.app.I18n.t("Проходить Вечные врата (EBG)"));
    private final JSpinner runs = Form.number(0, 10_000, 1);
    private final JComboBox<String> map = new JComboBox<>(MAPS);
    private final JCheckBox craft = new JCheckBox(orbit.app.I18n.t("Крафтить CPU, когда кончились (пока хватает ресурсов)"));
    private final JSpinner craftKeep = Form.number(1, 50, 1);
    private final JComboBox<String> whenOut = new JComboBox<>(OUT);
    private final JSpinner lasersMin = Form.number(0, 100_000_000, 10_000);
    private final JSpinner lasersWait = Form.number(1, 240, 5);
    private final JCheckBox lasersGo = new JCheckBox(orbit.app.I18n.t("Если не обогатились за это время — идти всё равно"));
    private final JSpinner brakeWave = Form.number(0, 999, 1);
    private final JComboBox<String> brakeAction = new JComboBox<>(BRAKE);
    private final JCheckBox split = new JCheckBox(orbit.app.I18n.t("Разводить двух Uber Kristallon по разным углам (волна 47 каждого цикла)"));
    private final JCheckBox boostAuto = new JCheckBox(orbit.app.I18n.t("Выбирать бустеры между волнами самому"));
    private final JSpinner[] boostPrio = new JSpinner[BOOSTERS.size()];
    private final JCheckBox ish = new JCheckBox(orbit.app.I18n.t("ISH-01 (щит) на тяжёлых NPC"));
    private final JTextField ishNpcs = new JTextField(30);
    private final JCheckBox emp = new JCheckBox(orbit.app.I18n.t("EMP-01 на тяжёлых NPC"));
    private final JTextField empNpcs = new JTextField(30);
    private final JCheckBox ability = new JCheckBox(orbit.app.I18n.t("Способность корабля (Orcus и др.) на тяжёлых NPC"));
    private final JTextField abilityNpcs = new JTextField(30);
    private final JCheckBox leech = new JCheckBox(orbit.app.I18n.t("Энергетическая пиявка"));
    private final JSpinner leechWave = Form.number(1, 999, 1);
    private final JComponent view;

    private final javax.swing.JButton fineToggle = new javax.swing.JButton();
    private final JComponent fine;

    EbgSection() {
        craft.addActionListener(e -> craftKeep.setEnabled(craft.isSelected()));
        JComponent top = new Form()
                .section(orbit.app.I18n.t("Вечные врата Блэклайт"))
                .row("", on)
                .note(orbit.app.I18n.t("Работает с модулем «Галактические врата» (выбирается в шапке). На BL-карте бот использует CPU,")
                        + orbit.app.I18n.t(" прыгает в портал и бьёт волны. Жизнь одна: погиб — забег окончен, следующий снова с 1-й волны."))
                .row(orbit.app.I18n.t("Сколько забегов (0 — без конца)"), runs)
                .row(orbit.app.I18n.t("BL-карта для входа"), map)
                .row(orbit.app.I18n.t("Закончить забег на волне (0 — нет)"), Form.inline(brakeWave, brakeAction))
                .row("", craft)
                .row(orbit.app.I18n.t("CPU нет и скрафтить не из чего"), whenOut)
                .row("", fineToggle)
                .build(false);
        Form f = new Form()
                .section("CPU")
                .row(orbit.app.I18n.t("Держать CPU не меньше"), craftKeep)
                .section(orbit.app.I18n.t("Лазеры перед забегом"))
                .row(orbit.app.I18n.t("Не входить, пока на лазерах меньше, выстрелов (0 — не проверять)"), lasersMin)
                .row(orbit.app.I18n.t("Ждать обогащения не дольше, мин"), lasersWait)
                .row("", lasersGo)
                .note(orbit.app.I18n.t("Обогащает вкладка «Обогащение». Здесь только порог: бот ждёт, пока лазеры наберут нужное, и")
                        + orbit.app.I18n.t(" только потом летит в портал."))
                .section(orbit.app.I18n.t("Бой"))
                .row("", split)
                .note(orbit.app.I18n.t("Бот бьёт всех NPC, кроме Abide I и Steadfast III на волне босса: волна не кончится, пока живы её")
                        + orbit.app.I18n.t(" NPC. Как кружить (преследовать, не пускать в угол, тянуть к центру) — вкладка «Врата»."))
                .section(orbit.app.I18n.t("Бустеры (меньше число — важнее, 0–10)"))
                .row("", boostAuto);
        for (int i = 0; i < BOOSTERS.size(); i++) {
            boostPrio[i] = Form.number(0, 10, 1);
            f.row(BOOSTERS_RU[i], boostPrio[i]);
        }
        f.section(orbit.app.I18n.t("Способности (имена NPC через запятую)"))
                .row("", Form.inline(ish, ishNpcs))
                .row("", Form.inline(emp, empNpcs))
                .row("", Form.inline(ability, abilityNpcs))
                .row("", Form.inline(leech, new JLabel(orbit.app.I18n.t("с волны")), leechWave))
                .note(orbit.app.I18n.t("Порог HP для ISH — на вкладке «Атака». По умолчанию тяжёлые: ") + HARD_NPCS + ".");
        brakeWave.setToolTipText(orbit.app.I18n.t("Дальше волны идут всё сильнее: на этой волне забег заканчивается"));
        brakeAction.setToolTipText(orbit.app.I18n.t("Самоубийство — корабль перестаёт стрелять, подлетает к NPC и ждёт гибели (ремонт на базе")
                + orbit.app.I18n.t(" бесплатный). Выход — между волнами в портал домой"));
        fine = f.build(false);
        fineToggle.setBorderPainted(false);
        fineToggle.setContentAreaFilled(false);
        fineToggle.setForeground(new java.awt.Color(0x3A7BD5));
        fineToggle.setFont(fineToggle.getFont().deriveFont(java.awt.Font.BOLD));
        fineToggle.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        fineToggle.addActionListener(e -> showFine(!fine.isVisible()));
        javax.swing.JPanel all = new javax.swing.JPanel();
        all.setLayout(new javax.swing.BoxLayout(all, javax.swing.BoxLayout.Y_AXIS));
        top.setAlignmentX(0);
        fine.setAlignmentX(0);
        all.add(top);
        all.add(fine);
        showFine(false);
        javax.swing.JPanel north = new javax.swing.JPanel(new java.awt.BorderLayout());
        north.add(all, java.awt.BorderLayout.NORTH);
        view = Fit.of(north);
    }

    /** Opens or closes the fine settings. */
    void showFine(boolean open) {
        fine.setVisible(open);
        fineToggle.setText((open ? "▾ " : "▸ ") + orbit.app.I18n.t("Тонкая настройка — все параметры") + (open ? orbit.app.I18n.t(" (свернуть)") : ""));
        if (fine.getParent() != null) {
            fine.getParent().revalidate();
            fine.getParent().repaint();
        }
    }

    @Override
    public Group group() {
        return Group.MODULE;
    }

    @Override
    public java.util.Set<BotConfig.Module> modules() {
        return java.util.Set.of(BotConfig.Module.GALAXY_GATE);
    }

    @Override
    public String title() {
        return orbit.app.I18n.t("Вечные врата");
    }

    @Override
    public JComponent view() {
        return view;
    }

    private static boolean b(JsonNode n, String k, boolean d) {
        return n.path(k).isBoolean() ? n.path(k).asBoolean() : d;
    }

    private static String npcs(JsonNode n) {
        if (!n.path("npcs").isArray()) {
            return HARD_NPCS;
        }
        java.util.List<String> out = new java.util.ArrayList<>();
        n.path("npcs").forEach(x -> out.add(x.asText()));
        return String.join(", ", out);
    }

    @Override
    public void load(BotConfig c) {
        ObjectNode s = c.moduleSettings(KEY);
        boolean listed = false;
        for (JsonNode g : s.path("gates")) {
            listed |= "eternal".equals(g.isTextual() ? g.asText() : g.path("gate").asText());
        }
        on.setSelected(listed || s.path("gateId").asInt(0) == -4);
        JsonNode e = s.path("eternal");
        Form.set(runs, e.path("runs").asInt(0));
        String m = e.path("map").asText("own");
        map.setSelectedItem("own".equalsIgnoreCase(m) ? MAPS[0] : m);
        craft.setSelected(b(e, "craft", false));
        Form.set(craftKeep, e.path("craftKeep").asInt(1));
        whenOut.setSelectedIndex("wait".equalsIgnoreCase(e.path("whenOut").asText("logout")) ? 1 : 0);
        Form.set(lasersMin, e.path("lasersMin").asInt(0));
        Form.set(lasersWait, e.path("lasersWaitMinutes").asInt(20));
        lasersGo.setSelected(b(e, "lasersGoAnyway", true));
        Form.set(brakeWave, e.path("brakeOnWave").asInt(0));
        brakeAction.setSelectedIndex("EXIT".equalsIgnoreCase(e.path("brakeAction").asText("SUICIDE")) ? 1 : 0);
        split.setSelected(b(e, "splitUberKristallon", true));
        boostAuto.setSelected(b(e.path("boosters"), "auto", true));
        for (int i = 0; i < BOOSTERS.size(); i++) {
            Form.set(boostPrio[i], e.path("boosters").path("priority").path(BOOSTERS.get(i)).asInt(BOOSTERS_DEFAULT[i]));
        }
        ish.setSelected(b(e.path("ish"), "on", false));
        ishNpcs.setText(npcs(e.path("ish")));
        emp.setSelected(b(e.path("emp"), "on", false));
        empNpcs.setText(npcs(e.path("emp")));
        ability.setSelected(b(e.path("ability"), "on", false));
        abilityNpcs.setText(npcs(e.path("ability")));
        leech.setSelected(b(e.path("leech"), "on", false));
        Form.set(leechWave, e.path("leech").path("fromWave").asInt(123));
        craftKeep.setEnabled(craft.isSelected());
    }

    private static void npcs(ObjectNode n, boolean on, String text) {
        n.put("on", on);
        ArrayNode a = n.putArray("npcs");
        for (String x : text.split(",")) {
            if (!x.isBlank()) {
                a.add(x.strip().toLowerCase(java.util.Locale.ROOT));
            }
        }
    }

    @Override
    public BotConfig apply(BotConfig c) {
        ObjectNode s = c.moduleSettings(KEY);
        boolean listed = false;
        for (JsonNode g : s.path("gates")) {
            listed |= "eternal".equals(g.isTextual() ? g.asText() : g.path("gate").asText());
        }
        if (!on.isSelected() && !listed && !s.has("eternal")) {
            return c; // a config of other gates keeps no EBG section
        }
        if (on.isSelected()) {
            ArrayNode gates = s.putArray("gates");
            gates.add("eternal"); // EBG is played alone
        } else if (listed) {
            ArrayNode gates = s.putArray("gates");
            for (String k : List.of("alpha", "beta", "gamma")) {
                gates.add(k);
            }
        }
        ObjectNode e = s.putObject("eternal");
        e.put("runs", Form.intOf(runs));
        e.put("map", map.getSelectedIndex() == 0 ? "own" : String.valueOf(map.getSelectedItem()));
        e.put("craft", craft.isSelected());
        e.put("craftKeep", Form.intOf(craftKeep));
        e.put("whenOut", whenOut.getSelectedIndex() == 1 ? "wait" : "logout");
        e.put("lasersMin", Form.intOf(lasersMin));
        e.put("lasersWaitMinutes", Form.intOf(lasersWait));
        e.put("lasersGoAnyway", lasersGo.isSelected());
        e.put("brakeOnWave", Form.intOf(brakeWave));
        e.put("brakeAction", brakeAction.getSelectedIndex() == 1 ? "EXIT" : "SUICIDE");
        e.put("splitUberKristallon", split.isSelected());
        ObjectNode bo = e.putObject("boosters");
        bo.put("auto", boostAuto.isSelected());
        ObjectNode prio = bo.putObject("priority");
        for (int i = 0; i < BOOSTERS.size(); i++) {
            prio.put(BOOSTERS.get(i), Form.intOf(boostPrio[i]));
        }
        npcs(e.putObject("ish"), ish.isSelected(), ishNpcs.getText());
        npcs(e.putObject("emp"), emp.isSelected(), empNpcs.getText());
        npcs(e.putObject("ability"), ability.isSelected(), abilityNpcs.getText());
        ObjectNode l = e.putObject("leech");
        l.put("on", leech.isSelected());
        l.put("fromWave", Form.intOf(leechWave));
        return c.withModuleSettings(KEY, s);
    }
}
