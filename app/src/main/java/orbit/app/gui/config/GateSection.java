package orbit.app.gui.config;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.table.AbstractTableModel;
import orbit.config.BotConfig;
import orbit.config.GateCatalog;

/**
 * Gates. Two levels (user's choice 2026-12-04): on top the gates in their order with on/off and the lives needed, the way
 * («Обычно» / «Быстро» = {@code fast.enabled}), the building (none / free energy / uridium down to a stock), placing and
 * lives; under «Тонкая настройка» (closed at first) every other setting in plain words. Keys the form does not know are
 * kept as they were; the file's keys are as before.
 */
final class GateSection implements Section {

    static final String KEY = BotConfig.Module.GALAXY_GATE.key();
    /** The gates the module knows, the first test's first (docs/GALAXY-GATES.md). */
    static final List<String> ALL = List.of("alpha", "beta", "gamma", "zeta", "kappa", "trinity", "delta", "epsilon",
            "lambda", "kronos", "hades", "kuiper");
    static final String[] SPINS = {"1", "5", "10", "100", orbit.app.I18n.t("По прогрессу сборки")};
    static final String[] MULTI = {orbit.app.I18n.t("Не использовать"), orbit.app.I18n.t("с x2"), orbit.app.I18n.t("с x3"), orbit.app.I18n.t("с x4"), orbit.app.I18n.t("с x5"), orbit.app.I18n.t("с x6")};
    static final String[] TRINITY = {"Hellfire", "Genome"};
    static final String[] DIFFICULTY = {orbit.app.I18n.t("наивысшая открытая"), "1 (I)", "2 (II)", "3 (III)", "4 (IV)", "5 (V)"};

    /** One row of the gate list. */
    static final class Row {
        boolean on;
        final String key;
        int minLives;

        Row(boolean on, String key, int minLives) {
            this.on = on;
            this.key = key;
            this.minLives = minLives;
        }
    }

    private final List<Row> rows = new ArrayList<>();
    private final GatesModel model = new GatesModel();
    private final JTable table = new JTable(model);

    private final JCheckBox place = new JCheckBox(orbit.app.I18n.t("Ставить врата, когда все части собраны"));
    private final JCheckBox build = new JCheckBox(orbit.app.I18n.t("Строить врата: спинить, пока частей не хватает"));
    private final JCheckBox energyOnly = new JCheckBox(orbit.app.I18n.t("Только за бесплатную энергию"));
    private final JSpinner maxSpinCost = Form.number(0, 10_000, 5);
    private final JSpinner minUridium = Form.number(0, 1_000_000_000, 100_000);
    private final JComboBox<String> spinMode = new JComboBox<>(SPINS);
    private final JSpinner spins100 = Form.percent();
    private final JSpinner spins10 = Form.percent();
    private final JSpinner spins5 = Form.percent();
    private final JSpinner spinDelay = Form.number(100, 5_000, 50);
    private final JComboBox<String> multiplier = new JComboBox<>(MULTI);

    private final JCheckBox buyLives = new JCheckBox(orbit.app.I18n.t("Докупать жизни за уридий, держать не меньше"));
    private final JSpinner keepLives = Form.number(1, 20, 1);
    private final JSpinner lifeMinUridium = Form.number(0, 1_000_000_000, 100_000);
    private final JSpinner maxLivesToBuy = Form.number(0, 100, 1);

    private final JCheckBox follow = new JCheckBox(orbit.app.I18n.t("Преследовать: бить отмеченных NPC с радиуса"));
    private final JSpinner followRadius = Form.number(100, 2_000, 25);
    private final JCheckBox noCorner = new JCheckBox(orbit.app.I18n.t("Не пускать отмеченных NPC в угол: край карты ближе, чем"));
    private final JSpinner cornerMargin = Form.number(100, 6_000, 100);
    private final JCheckBox dragToCentre = new JCheckBox(orbit.app.I18n.t("Тянуть к центру врат: кружить в сторону центра, NPC идут следом"));
    private final JSpinner boxRadius = Form.number(0, 10_000, 100);
    private final JSpinner hpLinkBelow = Form.number(0, 100, 5);
    private final JCheckBox kamikaze = new JCheckBox(orbit.app.I18n.t("Камикадзе питомца: собрать отмеченных NPC в кучу, встать и взорвать"));
    private final JSpinner kamikazeMin = Form.number(1, 20, 1);
    private final JSpinner kamikazeHp = Form.percent();
    private final JSpinner kamikazeShield = Form.percent();
    private final JSpinner kamikazeHpAbort = Form.percent();
    private final JSpinner kamikazeShieldAbort = Form.percent();
    private final JComboBox<String> kamikazeMode = new JComboBox<>(new String[] {orbit.app.I18n.t("Бегства (как во вкладке «Общее»)"), orbit.app.I18n.t("Боя")});
    private final JComboBox<String> kamikazeLevel = new JComboBox<>(new String[] {orbit.app.I18n.t("1 (120 с)"), orbit.app.I18n.t("2 (60 с)"), orbit.app.I18n.t("3 (30 с)")});
    private final JCheckBox fightModeInGate = new JCheckBox(orbit.app.I18n.t("К NPC во вратах лететь в конфигурации боя (без режима бегства)"));
    /** ABG's NPCs, whose formation may be chosen. */
    static final List<String> FORMATION_NPCS = List.of("streuner", "lordakia", "mordon", "saimon", "devolarium",
            "kristallin", "sibelon", "sibelonit", "kristallon", "protegit");
    private final List<ItemBox> npcFormation = new ArrayList<>();
    private final JCheckBox endGate = new JCheckBox(orbit.app.I18n.t("Последний этап врат — своя конфигурация и формация"));
    private final JComboBox<String> endGateConfig = new JComboBox<>(new String[] {orbit.app.I18n.t("Конфигурация 1"), orbit.app.I18n.t("Конфигурация 2")});
    private final ItemBox endGateFormation = new ItemBox(orbit.config.ItemCatalog.FORMATIONS, true);
    private final JSpinner endGateWaves = Form.number(1, 20, 1);
    private final JSpinner anyRadius = Form.number(100, 2_000, 10);
    private final JCheckBox anyKillAll = new JCheckBox(orbit.app.I18n.t("Бить всех NPC"));
    private final JCheckBox anyJump = new JCheckBox(orbit.app.I18n.t("Прыгать в портал следующей карты или выхода"));
    private final JCheckBox anyCenter = new JCheckBox(orbit.app.I18n.t("Ждать волну в центре карты"));
    private final JCheckBox chromin = new JCheckBox(orbit.app.I18n.t("Фармить хромин в ζ"));
    private final JSpinner chrominHold = Form.percent();
    private final JSpinner chrominWait = Form.number(0, 300, 5);
    private final JComboBox<String> trinityAttribute = new JComboBox<>(TRINITY);
    /** The fast way ({@code modules.gate.fast}; docs/GALAXY-GATES.md §15), chosen on top as «Быстро». */
    private final JCheckBox fast = new JCheckBox(orbit.app.I18n.t("Быстрое прохождение"));
    private final JSpinner fastStartX = Form.percent();
    private final JSpinner fastStartY = Form.percent();
    private final JSpinner fastHardLock = Form.percent();
    private final JSpinner fastCommit = Form.percent();
    private final JSpinner fastCooldown = Form.number(0, 10, 1);
    private final JSpinner fastCorner = Form.number(0, 5_000, 100);
    private final JCheckBox fastFloor = new JCheckBox(orbit.app.I18n.t("Не залетать внутрь радиуса глубже, чем на"));
    private final JSpinner fastFloorTolerance = Form.number(0, 300, 5);
    private final JSpinner fastFightBox = Form.number(0, 2_000, 50);
    private final JSpinner fastAwayBox = Form.number(0, 10_000, 100);
    private final JSpinner fastRailPull = Form.number(0, 10, 1);
    private final JCheckBox[] railOn = {new JCheckBox(orbit.app.I18n.t("Кольцо 1 (для NPC с галочкой «кольцо 1»)")),
            new JCheckBox(orbit.app.I18n.t("Кольцо 2 (для NPC с галочкой «кольцо 2»)"))};
    private final JCheckBox[] railApproach = {new JCheckBox(orbit.app.I18n.t("Кольцо 1: кружить в сторону его центра")),
            new JCheckBox(orbit.app.I18n.t("Кольцо 2: кружить в сторону его центра"))};
    private final JSpinner[] railX = {Form.percent(), Form.percent()};
    private final JSpinner[] railY = {Form.percent(), Form.percent()};
    private final JSpinner[] railRadius = {Form.number(100, 10_000, 100), Form.number(100, 10_000, 100)};
    private final JComboBox<String> trinityDifficulty = new JComboBox<>(DIFFICULTY);
    private final JCheckBox trinityUpgrade = new JCheckBox(orbit.app.I18n.t("Улучшать модуль ОС призмами"));
    private final JCheckBox trinitySkip = new JCheckBox(orbit.app.I18n.t("Ускорять улучшение модуля за ксиралит"));
    private final ItemBox trinityLaser = new ItemBox(orbit.config.ItemCatalog.LASERS, true);
    private final JComboBox<String> trinityLaserFrom = new JComboBox<>(new String[] {"I", "II", "III", "IV", "V"});

    // the simple top (user's choice 2026-12-04): the way and the building as choices over the same fields
    private final javax.swing.ButtonGroup ways = new javax.swing.ButtonGroup();
    private final javax.swing.JRadioButton normal = new javax.swing.JRadioButton(orbit.app.I18n.t("Обычно"));
    private final javax.swing.JRadioButton quick = new javax.swing.JRadioButton(orbit.app.I18n.t("Быстро"));
    private final javax.swing.ButtonGroup builds = new javax.swing.ButtonGroup();
    private final javax.swing.JRadioButton noBuild = new javax.swing.JRadioButton(orbit.app.I18n.t("Не строить"));
    private final javax.swing.JRadioButton energyBuild = new javax.swing.JRadioButton(orbit.app.I18n.t("За бесплатную энергию"));
    private final javax.swing.JRadioButton uridiumBuild = new javax.swing.JRadioButton(orbit.app.I18n.t("И за уридий"));
    private final JButton fineToggle = new JButton();
    private final JComponent fine;
    private final JComponent view;

    GateSection() {
        table.setRowHeight(22);
        table.getColumnModel().getColumn(0).setMaxWidth(60);
        table.getColumnModel().getColumn(2).setMaxWidth(130);
        table.setFillsViewportHeight(true);
        JScrollPane list = new JScrollPane(table);
        list.setPreferredSize(new java.awt.Dimension(420, 22 * 13 + 26));
        JButton up = new JButton(orbit.app.I18n.t("↑ Выше"));
        JButton down = new JButton(orbit.app.I18n.t("↓ Ниже"));
        up.addActionListener(e -> move(-1));
        down.addActionListener(e -> move(1));
        JPanel buttons = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 6, 0));
        buttons.add(up);
        buttons.add(down);

        build.addActionListener(e -> sync());
        energyOnly.addActionListener(e -> sync());
        spinMode.addActionListener(e -> sync());
        buyLives.addActionListener(e -> sync());
        ways.add(normal);
        ways.add(quick);
        normal.addActionListener(e -> {
            fast.setSelected(false);
            sync();
        });
        quick.addActionListener(e -> {
            fast.setSelected(true);
            sync();
        });
        builds.add(noBuild);
        builds.add(energyBuild);
        builds.add(uridiumBuild);
        noBuild.addActionListener(e -> {
            build.setSelected(false);
            sync();
        });
        energyBuild.addActionListener(e -> {
            build.setSelected(true);
            energyOnly.setSelected(true);
            sync();
        });
        uridiumBuild.addActionListener(e -> {
            build.setSelected(true);
            energyOnly.setSelected(false);
            sync();
        });

        place.setToolTipText(orbit.app.I18n.t("Все части собраны — врата ставятся, на x-1 появляется портал в них"));
        maxSpinCost.setToolTipText(orbit.app.I18n.t("Спин за уридий — только если он стоит не больше (уридия за спин)"));
        minUridium.setToolTipText(orbit.app.I18n.t("Не спинить за уридий, если его останется меньше"));
        spinMode.setToolTipText(orbit.app.I18n.t("Сколько спинов за раз; «по прогрессу сборки» — по 100, 10, 5 или 1, смотря сколько собрано"));
        spins100.setToolTipText(orbit.app.I18n.t("Пока собрано меньше этой доли частей — спинить по 100 (для ABG — по меньшей из трёх)"));
        spins10.setToolTipText(orbit.app.I18n.t("Пока собрано меньше этой доли — по 10"));
        spins5.setToolTipText(orbit.app.I18n.t("Пока собрано меньше этой доли — по 5; выше — по одному"));
        spinDelay.setToolTipText(orbit.app.I18n.t("Пауза между спинами"));
        multiplier.setToolTipText(orbit.app.I18n.t("Включать множитель, когда у врат он такой или больше"));
        buyLives.setToolTipText(orbit.app.I18n.t("У поставленных врат жизней меньше нужного — докупать по одной"));
        keepLives.setToolTipText(orbit.app.I18n.t("Держать не меньше стольких жизней (осталось меньше — купить ещё одну)"));
        lifeMinUridium.setToolTipText(orbit.app.I18n.t("Не покупать жизнь, если после покупки уридия останется меньше"));
        maxLivesToBuy.setToolTipText(orbit.app.I18n.t("Не больше стольких покупок на одни врата; 0 — без лимита"));
        boxRadius.setToolTipText(orbit.app.I18n.t("Между волнами собирать ящики в этом радиусе от корабля"));
        trinityAttribute.setToolTipText(orbit.app.I18n.t("Hellfire или Genome"));
        trinityDifficulty.setToolTipText(orbit.app.I18n.t("Номер карты I–V; выше открытой — берётся открытая; «наивысшая открытая» — сколько")
                + orbit.app.I18n.t(" открыл модуль ОС"));
        trinityLaser.setToolTipText(orbit.app.I18n.t("Лазерные патроны для всех NPC арены Trinity поверх таблицы NPC; не выбраны — как в")
                + orbit.app.I18n.t(" остальном конфиге"));
        trinityLaserFrom.setToolTipText(orbit.app.I18n.t("С какой сложности арены стрелять выбранными патронами; ниже — патроны конфига"));
        trinityUpgrade.setToolTipText(orbit.app.I18n.t("До входа в Trinity улучшать модуль ОС за квантовые призмы — от него качество пушек"));
        trinitySkip.setToolTipText(orbit.app.I18n.t("Пока модуль улучшается — ускорять за ксиралит; уридием бот не платит никогда"));

        for (int i = 0; i < FORMATION_NPCS.size(); i++) {
            npcFormation.add(new ItemBox(orbit.config.ItemCatalog.FORMATIONS, true));
        }
        endGate.addActionListener(e -> sync());
        chromin.addActionListener(e -> sync());
        fast.addActionListener(e -> sync());
        fastFloor.addActionListener(e -> sync());
        railOn[0].addActionListener(e -> sync());
        railOn[1].addActionListener(e -> sync());
        fastStartX.setToolTipText(orbit.app.I18n.t("Где ждать волну: доля ширины карты (0 — левый край)"));
        fastStartY.setToolTipText(orbit.app.I18n.t("Доля высоты карты (0 — верх)"));
        fastHardLock.setToolTipText(orbit.app.I18n.t("Цель с HP не больше этого не меняется до её гибели; 0 — выкл."));
        fastCommit.setToolTipText(orbit.app.I18n.t("Ниже 25 % HP цели кружить на столько ближе (не больше 50 %)"));
        fastCooldown.setToolTipText(orbit.app.I18n.t("Не менять цель чаще (0 — как обычно)"));
        fastCorner.setToolTipText(orbit.app.I18n.t("NPC так близко к левому верхнему или правому нижнему углу бросается ради другого вне угла;")
                + orbit.app.I18n.t(" 0 — выкл."));
        fastFloor.setToolTipText(orbit.app.I18n.t("Издалека точка круга — не глубже допуска внутри радиуса"));
        fastFightBox.setToolTipText(orbit.app.I18n.t("В бою брать ящики только так близко к кораблю"));
        fastAwayBox.setToolTipText(orbit.app.I18n.t("Ни одного NPC так близко — сначала ящики в этом радиусе; 0 — выкл."));
        fastRailPull.setToolTipText(orbit.app.I18n.t("Насколько сильно точка круга тянется к кольцу"));
        model.addTableModelListener(e -> sync());
        anyRadius.setToolTipText(orbit.app.I18n.t("Один радиус для всех NPC этих врат (своих правил NPC это не меняет)"));
        anyKillAll.setToolTipText(orbit.app.I18n.t("Иначе бьются только NPC, которые есть в таблице NPC"));
        anyJump.setToolTipText(orbit.app.I18n.t("Выключено — порталы во вратах не берутся, домой отправит сервер (через 5 мин после")
                + orbit.app.I18n.t(" прохождения)"));
        anyCenter.setToolTipText(orbit.app.I18n.t("Выключено — следующая волна ждётся там, где корабль"));
        chromin.setToolTipText(orbit.app.I18n.t("Пока идёт событие Chromin Rush и предел хромина не набран: Devourer сбивается до порога и")
                + orbit.app.I18n.t(" остаётся живым, хроминовые ящики собираются, потом корабль даёт Devourer'у себя уничтожить и проходит")
                + orbit.app.I18n.t(" этап снова. Последнюю жизнь не тратит; дважды без хромина — фарм выключается до следующих врат."));
        chrominHold.setToolTipText(orbit.app.I18n.t("Devourer не добивать ниже этого HP"));
        chrominWait.setToolTipText(orbit.app.I18n.t("Столько ждать ящики у живого Devourer, прежде чем погибнуть"));
        fightModeInGate.setToolTipText(orbit.app.I18n.t("Иначе к началу каждого этапа бот подлетает в конфигурации бегства и переключает")
                + orbit.app.I18n.t(" конфигурации туда-обратно"));
        endGate.setToolTipText(orbit.app.I18n.t("На последних волнах — эта конфигурация и формация (формации нет на панели — остаётся текущая)"));
        endGateWaves.setToolTipText(orbit.app.I18n.t("Сколько последних волн считать концом врат (ABG — последний этап из 4)"));
        follow.setToolTipText(orbit.app.I18n.t("NPC с галочкой «бить с радиуса преследования» во вкладке NPC — бить с этого радиуса, ближе")
                + orbit.app.I18n.t(" своего, сразу за ним"));
        noCorner.setToolTipText(orbit.app.I18n.t("NPC с галочкой «не пускать в угол» во вкладке NPC у края карты — встать с его стороны к центру")
                + orbit.app.I18n.t(" врат, чтобы он пошёл за кораблём из угла"));
        kamikaze.setToolTipText(orbit.app.I18n.t("NPC с галочкой «камикадзе» во вкладке NPC собираются вокруг корабля, он встаёт, питомец")
                + orbit.app.I18n.t(" взрывается"));
        Form top = new Form()
                .section(orbit.app.I18n.t("Врата по порядку"))
                .note(orbit.app.I18n.t("Бот идёт в первые включённые врата, у которых есть жизни; не поставлены — ставит или строит их.")
                        + orbit.app.I18n.t(" Порядок — кнопками ↑ ↓."))
                .wide(list, false)
                .wide(buttons, false)
                .row(orbit.app.I18n.t("Как проходить"), choice(ways, normal,
                        orbit.app.I18n.t("Ждать волну у центра врат и бить NPC по очереди.")))
                .row("", choice(ways, quick,
                        orbit.app.I18n.t("Ждать волну у своей точки, добивать почти убитых, не гоняться за NPC в углах. Обычно быстрее.")))
                .row(orbit.app.I18n.t("Постройка"), choice(builds, noBuild, orbit.app.I18n.t("Спинить не будет; врата — только из уже собранных частей.")))
                .row("", choice(builds, energyBuild, orbit.app.I18n.t("Спинить только за бесплатную энергию, уридий не тратить.")))
                .row("", Form.inline(choice(builds, uridiumBuild,
                        orbit.app.I18n.t("Спинить и за уридий, но оставлять не меньше:")), minUridium))
                .row("", place)
                .row("", Form.inline(buyLives, keepLives))
                .row("", fineToggle);
        Form f = new Form()
                .section(orbit.app.I18n.t("Спины подробно"))
                .row(orbit.app.I18n.t("Цена спина за уридий не больше"), maxSpinCost)
                .row(orbit.app.I18n.t("Спинов за раз"), spinMode)
                .row(orbit.app.I18n.t("По 100, пока собрано меньше, %"), spins100)
                .row(orbit.app.I18n.t("По 10, пока собрано меньше, %"), spins10)
                .row(orbit.app.I18n.t("По 5, пока собрано меньше, %"), spins5)
                .row(orbit.app.I18n.t("Пауза между спинами, мс"), spinDelay)
                .row(orbit.app.I18n.t("Множитель"), multiplier)
                .section(orbit.app.I18n.t("Жизни подробно"))
                .row(orbit.app.I18n.t("Уридий после покупки жизни не ниже"), lifeMinUridium)
                .row(orbit.app.I18n.t("Покупок на одни врата (0 — без лимита)"), maxLivesToBuy)
                .section(orbit.app.I18n.t("Во вратах"))
                .row(orbit.app.I18n.t("Ящики между волнами в радиусе"), boxRadius)
                .row(orbit.app.I18n.t("Питомец в HP Link, пока HP корабля ниже, % (0 — нет)"), hpLinkBelow)
                .row("", fightModeInGate)
                .row("", endGate)
                .row(orbit.app.I18n.t("Конец врат: конфигурация"), endGateConfig)
                .row(orbit.app.I18n.t("Конец врат: формация"), endGateFormation)
                .row(orbit.app.I18n.t("Конец врат: последние волны"), endGateWaves)
                .note(orbit.app.I18n.t("NPC врат, которых нет в таблице NPC, бот бьёт с проверенным радиусом; свои правила (радиус, патроны)")
                        + orbit.app.I18n.t(" — во вкладке NPC."))
                .section(orbit.app.I18n.t("Как кружить"))
                .row("", Form.inline(follow, followRadius))
                .row("", Form.inline(noCorner, cornerMargin))
                .row("", dragToCentre)
                .note(orbit.app.I18n.t("Каких NPC преследовать и не пускать в угол — галочки в их строках во вкладке NPC. Всё выключено —")
                        + orbit.app.I18n.t(" как раньше."))
                .section(orbit.app.I18n.t("Камикадзе питомца"))
                .row("", kamikaze)
                .row(orbit.app.I18n.t("NPC с галочкой «камикадзе» не меньше"), kamikazeMin)
                .row(orbit.app.I18n.t("Уровень (перезарядка)"), kamikazeLevel)
                .row(orbit.app.I18n.t("Конфигурация на сборе и взрыве"), kamikazeMode)
                .row(orbit.app.I18n.t("Встать и взорвать при HP не меньше, %"), kamikazeHp)
                .row(orbit.app.I18n.t("…и щите не меньше, %"), kamikazeShield)
                .row(orbit.app.I18n.t("Бросить при HP не больше, %"), kamikazeHpAbort)
                .row(orbit.app.I18n.t("…или щите не больше, %"), kamikazeShieldAbort)
                .note(orbit.app.I18n.t("Корабль кружит на 1 500, питомец пассивный, NPC собираются в кучу; все ближе 300 друг к другу и")
                        + orbit.app.I18n.t(" HP/щит не ниже порога — корабль встаёт, питомец взрывается."))
                .section(orbit.app.I18n.t("Быстрое прохождение подробно"))
                .row(orbit.app.I18n.t("Ждать волну: X, % ширины карты"), fastStartX)
                .row(orbit.app.I18n.t("Ждать волну: Y, % высоты карты"), fastStartY)
                .row(orbit.app.I18n.t("Добивать цель с HP не больше, % (0 — нет)"), fastHardLock)
                .row(orbit.app.I18n.t("Ниже 25 % HP цели кружить ближе на, %"), fastCommit)
                .row(orbit.app.I18n.t("Не менять цель чаще, с"), fastCooldown)
                .row(orbit.app.I18n.t("Бросать NPC у угла карты ближе, чем (0 — нет)"), fastCorner)
                .row("", Form.inline(fastFloor, fastFloorTolerance))
                .row(orbit.app.I18n.t("Ящики в бою в радиусе"), fastFightBox)
                .row(orbit.app.I18n.t("NPC дальше — сначала ящики в радиусе (0 — нет)"), fastAwayBox)
                .row(orbit.app.I18n.t("Притяжение к кольцу"), fastRailPull)
                .row("", railOn[0])
                .row("", railApproach[0])
                .row(orbit.app.I18n.t("Кольцо 1: центр X, %"), railX[0])
                .row(orbit.app.I18n.t("Кольцо 1: центр Y, %"), railY[0])
                .row(orbit.app.I18n.t("Кольцо 1: радиус"), railRadius[0])
                .row("", railOn[1])
                .row("", railApproach[1])
                .row(orbit.app.I18n.t("Кольцо 2: центр X, %"), railX[1])
                .row(orbit.app.I18n.t("Кольцо 2: центр Y, %"), railY[1])
                .row(orbit.app.I18n.t("Кольцо 2: радиус"), railRadius[1])
                .note(orbit.app.I18n.t("Только при «Как проходить: Быстро». Галочки «не добивать» и «добивать сразу» — в строках NPC.")
                        + orbit.app.I18n.t(" Сравнить скорость: «Итоги» → «Врата» → «Проход, ср.»."))
                .section("κ, λ, Kronos")
                .row(orbit.app.I18n.t("Радиус всех NPC"), anyRadius)
                .row("", anyKillAll)
                .row("", anyJump)
                .row("", anyCenter)
                .section(orbit.app.I18n.t("ζ: фарм хромина"))
                .row("", chromin)
                .row(orbit.app.I18n.t("Devourer держать при HP, %"), chrominHold)
                .row(orbit.app.I18n.t("Ждать ящики, с"), chrominWait)
                .note(orbit.app.I18n.t("Только во время события Chromin Rush и когда ζ включены в списке врат. Нужны жизни: включите")
                        + orbit.app.I18n.t(" «Докупать жизни»."))
                .section("Trinity Trials")
                .row(orbit.app.I18n.t("Атрибут"), trinityAttribute)
                .row(orbit.app.I18n.t("Сложность"), trinityDifficulty)
                .row(orbit.app.I18n.t("Патроны на арене"), trinityLaser)
                .row(orbit.app.I18n.t("…со сложности"), trinityLaserFrom)
                .row("", trinityUpgrade)
                .row("", trinitySkip)
                .section(orbit.app.I18n.t("Формации по NPC во вратах"))
                .note(orbit.app.I18n.t("Не выбрана — формация боя из конфига. На последнем этапе — формация конца врат."));
        for (int i = 0; i < FORMATION_NPCS.size(); i++) {
            String n = FORMATION_NPCS.get(i);
            f.row(Character.toUpperCase(n.charAt(0)) + n.substring(1), npcFormation.get(i));
        }
        fine = f.build(false);
        fineToggle.setBorderPainted(false);
        fineToggle.setContentAreaFilled(false);
        fineToggle.setForeground(new java.awt.Color(0x3A7BD5));
        fineToggle.setFont(fineToggle.getFont().deriveFont(java.awt.Font.BOLD));
        fineToggle.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        fineToggle.addActionListener(e -> showFine(!fine.isVisible()));
        JPanel all = new JPanel();
        all.setLayout(new javax.swing.BoxLayout(all, javax.swing.BoxLayout.Y_AXIS));
        JComponent topView = top.build(false);
        topView.setAlignmentX(0);
        fine.setAlignmentX(0);
        all.add(topView);
        all.add(fine);
        showFine(false);
        JPanel north = new JPanel(new java.awt.BorderLayout());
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

    /** A choice's button with its one-line meaning under it. */
    private static JComponent choice(javax.swing.ButtonGroup g, javax.swing.JRadioButton r, String meaning) {
        r.setFont(r.getFont().deriveFont(java.awt.Font.BOLD));
        g.add(r);
        JPanel p = new JPanel();
        p.setLayout(new javax.swing.BoxLayout(p, javax.swing.BoxLayout.Y_AXIS));
        javax.swing.JLabel h = new javax.swing.JLabel(meaning);
        h.setForeground(java.awt.Color.GRAY);
        h.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 24, 2, 0));
        r.setAlignmentX(0);
        h.setAlignmentX(0);
        p.add(r);
        p.add(h);
        return p;
    }

    private void move(int by) {
        int i = table.getSelectedRow();
        int j = i + by;
        if (i < 0 || j < 0 || j >= rows.size()) {
            return;
        }
        Row r = rows.remove(i);
        rows.add(j, r);
        model.fireTableDataChanged();
        table.setRowSelectionInterval(j, j);
    }

    private void sync() {
        boolean b = build.isSelected();
        energyOnly.setEnabled(b);
        maxSpinCost.setEnabled(b && !energyOnly.isSelected());
        minUridium.setEnabled(b && !energyOnly.isSelected());
        spinMode.setEnabled(b);
        boolean progress = spinMode.getSelectedIndex() == SPINS.length - 1;
        spins100.setEnabled(b && progress);
        spins10.setEnabled(b && progress);
        spins5.setEnabled(b && progress);
        spinDelay.setEnabled(b);
        multiplier.setEnabled(b);
        boolean l = buyLives.isSelected();
        keepLives.setEnabled(l);
        lifeMinUridium.setEnabled(l);
        maxLivesToBuy.setEnabled(l);
        boolean e = endGate.isSelected();
        endGateConfig.setEnabled(e);
        endGateFormation.setEnabled(e);
        endGateWaves.setEnabled(e);
        boolean zeta = rows.stream().anyMatch(r -> r.on && "zeta".equals(r.key));
        chromin.setEnabled(zeta);
        chrominHold.setEnabled(zeta && chromin.isSelected());
        chrominWait.setEnabled(zeta && chromin.isSelected());
        boolean fs = fast.isSelected();
        for (JComponent c : new JComponent[] {fastStartX, fastStartY, fastHardLock, fastCommit, fastCooldown, fastCorner,
                fastFloor, fastFightBox, fastAwayBox, fastRailPull, railOn[0], railOn[1]}) {
            c.setEnabled(fs);
        }
        fastFloorTolerance.setEnabled(fs && fastFloor.isSelected());
        for (int i = 0; i < 2; i++) {
            boolean r = fs && railOn[i].isSelected();
            railApproach[i].setEnabled(r);
            railX[i].setEnabled(r);
            railY[i].setEnabled(r);
            railRadius[i].setEnabled(r);
        }
        (fast.isSelected() ? quick : normal).setSelected(true);
        (!b ? noBuild : energyOnly.isSelected() ? energyBuild : uridiumBuild).setSelected(true);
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
        return orbit.app.I18n.t("Врата");
    }

    @Override
    public JComponent view() {
        return view;
    }

    @Override
    public void load(BotConfig c) {
        ObjectNode m = c.moduleSettings(KEY);
        rows.clear();
        List<String> seen = new ArrayList<>();
        JsonNode list = m.path("gates");
        if (list.isArray()) {
            for (JsonNode e : list) {
                String key = e.isTextual() ? e.asText() : e.path("gate").asText("");
                GateCatalog.Gate g = GateCatalog.byKey(key);
                if (g != null && !seen.contains(g.key())) {
                    seen.add(g.key());
                    rows.add(new Row(e.isTextual() || e.path("on").asBoolean(true), g.key(),
                            e.isTextual() ? 1 : Math.max(1, e.path("minLives").asInt(1))));
                }
            }
        } else {
            // the reference bot's one gate (its map id, as the import keeps it), else α, β, γ — as the module reads it
            int id = m.path("gateId").asInt(0);
            GateCatalog.Gate one = id == 0 ? null
                    : GateCatalog.byMap(id) != null ? GateCatalog.byMap(id) : GateCatalog.byBuilderId(id);
            for (String k : one != null ? List.of(one.key()) : List.of("alpha", "beta", "gamma")) {
                seen.add(k);
                rows.add(new Row(true, k, 1));
            }
        }
        for (String k : ALL) {
            if (!seen.contains(k)) {
                rows.add(new Row(false, k, 1));
            }
        }
        model.fireTableDataChanged();
        place.setSelected(m.path("place").asBoolean(true));
        build.setSelected(m.path("build").asBoolean(false));
        energyOnly.setSelected(m.path("extraEnergyOnly").asBoolean(m.path("energyOnly").asBoolean(true)));
        Form.set(maxSpinCost, m.path("maxSpinCost").asInt(100));
        Form.set(minUridium, m.path("minUridium").asInt(m.path("keepUridium").asInt(1_000_000)));
        boolean progress = m.path("spins100").asDouble(0) > 0 || m.path("spins10").asDouble(0) > 0
                || m.path("spins5").asDouble(0) > 0;
        int amount = m.path("spinAmount").asInt(1);
        spinMode.setSelectedIndex(progress ? SPINS.length - 1 : amount >= 100 ? 3 : amount >= 10 ? 2 : amount >= 5 ? 1 : 0);
        Form.setFraction(spins100, m.path("spins100").asDouble(0));
        Form.setFraction(spins10, m.path("spins10").asDouble(0));
        Form.setFraction(spins5, m.path("spins5").asDouble(0));
        Form.set(spinDelay, m.path("spinDelay").asInt(500));
        int at = m.path("useMultiAt").asInt(m.path("spinMultiplier").asInt(0));
        multiplier.setSelectedIndex(at >= 2 && at <= 6 ? at - 1 : 0);
        buyLives.setSelected(m.path("buyLives").asBoolean(false));
        Form.set(keepLives, m.path("keepLives").asInt(3));
        Form.set(lifeMinUridium, m.path("lifeMinUridium").asInt(0));
        Form.set(maxLivesToBuy, m.path("maxLivesToBuy").asInt(0));
        follow.setSelected(m.path("follow").path("on").asBoolean(false));
        Form.set(followRadius, m.path("follow").path("radius").asInt(450));
        noCorner.setSelected(m.path("noCorner").path("on").asBoolean(false));
        Form.set(cornerMargin, m.path("noCorner").path("margin").asInt(1_500));
        dragToCentre.setSelected(m.path("dragToCentre").asBoolean(false));
        Form.set(boxRadius, m.path("boxRadius").asInt(1_500));
        Form.set(hpLinkBelow, m.path("hpLinkBelow").asInt(0));
        kamikaze.setSelected(m.path("kamikaze").path("enabled").asBoolean(false));
        Form.set(kamikazeMin, m.path("kamikaze").path("minNpcs").asInt(5));
        Form.setFraction(kamikazeHp, m.path("kamikaze").path("hpMin").asDouble(0.95));
        Form.setFraction(kamikazeShield, m.path("kamikaze").path("shieldMin").asDouble(0.95));
        Form.setFraction(kamikazeHpAbort, m.path("kamikaze").path("hpAbort").asDouble(0.6));
        Form.setFraction(kamikazeShieldAbort, m.path("kamikaze").path("shieldAbort").asDouble(0.4));
        kamikazeMode.setSelectedIndex("fight".equals(m.path("kamikaze").path("mode").asText("run")) ? 1 : 0);
        kamikazeLevel.setSelectedIndex(Math.max(0, Math.min(2, m.path("kamikaze").path("level").asInt(3) - 1)));
        JsonNode ag = m.path("anyGate");
        Form.set(anyRadius, ag.path("npcRadius").asInt(560));
        anyKillAll.setSelected(ag.path("killAllNpcs").asBoolean(true));
        anyJump.setSelected(ag.path("jumpToNextMap").asBoolean(false));
        anyCenter.setSelected(ag.path("moveToCenter").asBoolean(false));
        chromin.setSelected(m.path("zetaChrominFarmer").asBoolean(false));
        Form.setFraction(chrominHold, m.path("chromin").path("holdHp").asDouble(0.1));
        Form.set(chrominWait, m.path("chromin").path("waitSec").asInt(10));
        trinityAttribute.setSelectedIndex(m.path("trinityAttribute").asInt(1) == 2 ? 1 : 0);
        trinityDifficulty.setSelectedIndex(Math.max(0, Math.min(5, m.path("trinityDifficulty").asInt(1))));
        String tl = m.path("trinityHardLaser").asText("");
        trinityLaser.set(tl.isBlank() ? null : tl);
        trinityLaserFrom.setSelectedIndex(Math.max(0, Math.min(4, m.path("trinityHardFrom").asInt(2) - 1)));
        trinityUpgrade.setSelected(m.path("trinityUpgrade").asBoolean(true));
        trinitySkip.setSelected(m.path("trinitySkip").asBoolean(true));
        fightModeInGate.setSelected(m.path("fightModeInGate").asBoolean(true));
        JsonNode fn = m.path("fast");
        fast.setSelected(fn.path("enabled").asBoolean(false));
        Form.setFraction(fastStartX, fn.path("startX").asDouble(0.33));
        Form.setFraction(fastStartY, fn.path("startY").asDouble(0.28));
        Form.setFraction(fastHardLock, fn.path("hardLock").asDouble(0.2));
        Form.setFraction(fastCommit, fn.path("commitReduction").asDouble(0.05));
        Form.set(fastCooldown, (int) Math.round(fn.path("switchCooldownSec").asDouble(0)));
        Form.set(fastCorner, fn.path("cornerAbort").asInt(1_500));
        fastFloor.setSelected(fn.path("factualFloor").asBoolean(true));
        Form.set(fastFloorTolerance, fn.path("floorTolerance").asInt(10));
        Form.set(fastFightBox, fn.path("fightBoxRadius").asInt(150));
        Form.set(fastAwayBox, fn.path("awayBoxRadius").asInt(3_000));
        Form.set(fastRailPull, (int) Math.round(fn.path("railPull").asDouble(3)));
        for (int i = 0; i < 2; i++) {
            JsonNode r = fn.path("rail" + (i + 1));
            railOn[i].setSelected(r.path("on").asBoolean(i == 0));
            railApproach[i].setSelected(r.path("approach").asBoolean(true));
            Form.setFraction(railX[i], r.path("x").asDouble(0.5));
            Form.setFraction(railY[i], r.path("y").asDouble(0.5));
            Form.set(railRadius[i], r.path("radius").asInt(3_000));
        }
        endGate.setSelected(m.path("useEndGateConfig").asBoolean(false));
        endGateConfig.setSelectedIndex(m.path("endGateConfig").asInt(2) == 1 ? 0 : 1);
        String ef = m.path("endGateFormation").asText("drone_formation_f-3d-vt");
        endGateFormation.set(ef.isBlank() ? null : ef);
        Form.set(endGateWaves, m.path("endGateWaves").asInt(4));
        for (int i = 0; i < FORMATION_NPCS.size(); i++) {
            String v = m.path("npcFormations").path(FORMATION_NPCS.get(i)).asText("");
            npcFormation.get(i).set(v.isBlank() ? null : v);
        }
        sync();
        loaded = form(m.deepCopy());
    }

    /** The form's settings right after {@link #load}: nothing changed since — the config stays as it was. */
    private ObjectNode loaded;

    @Override
    public BotConfig apply(BotConfig c) {
        if (table.isEditing()) {
            table.getCellEditor().stopCellEditing();
        }
        ObjectNode m = c.moduleSettings(KEY);
        if (c.module() != BotConfig.Module.GALAXY_GATE && m.isEmpty()) {
            return c; // a config of another module: no gate section added
        }
        ObjectNode out = form(m);
        if (out.equals(loaded)) {
            return c; // untouched: the imported the reference bot settings stay as they are
        }
        return c.withModuleSettings(KEY, out);
    }

    /** {@code m} with the form's settings written over it (keys the form does not know kept). */
    private ObjectNode form(ObjectNode m) {
        ArrayNode gates = m.putArray("gates");
        for (Row r : rows) {
            if (r.on || r.minLives > 1) {
                ObjectNode e = gates.addObject();
                e.put("gate", r.key);
                e.put("on", r.on);
                e.put("minLives", r.minLives);
            }
        }
        m.remove("gateId"); // the reference bot's single gate gives way to the list
        m.remove("energyOnly");
        m.remove("keepUridium");
        m.remove("spinMultiplier");
        m.put("place", place.isSelected());
        m.put("build", build.isSelected());
        m.put("extraEnergyOnly", energyOnly.isSelected());
        m.put("maxSpinCost", Form.intOf(maxSpinCost));
        m.put("minUridium", Form.intOf(minUridium));
        boolean progress = spinMode.getSelectedIndex() == SPINS.length - 1;
        m.put("spinAmount", progress ? 1 : Integer.parseInt(SPINS[spinMode.getSelectedIndex()]));
        m.put("spins100", progress ? Form.fraction(spins100) : 0);
        m.put("spins10", progress ? Form.fraction(spins10) : 0);
        m.put("spins5", progress ? Form.fraction(spins5) : 0);
        m.put("spinDelay", Form.intOf(spinDelay));
        m.put("useMultiAt", multiplier.getSelectedIndex() == 0 ? 0 : multiplier.getSelectedIndex() + 1);
        m.put("buyLives", buyLives.isSelected());
        m.put("keepLives", Form.intOf(keepLives));
        m.put("lifeMinUridium", Form.intOf(lifeMinUridium));
        m.put("maxLivesToBuy", Form.intOf(maxLivesToBuy));
        // the NPC lists in the file (follow.npcs, noCorner.npcs) are kept as they are
        ObjectNode fo = m.get("follow") instanceof ObjectNode o ? o : m.putObject("follow");
        fo.put("on", follow.isSelected());
        fo.put("radius", Form.intOf(followRadius));
        ObjectNode nc = m.get("noCorner") instanceof ObjectNode o ? o : m.putObject("noCorner");
        nc.put("on", noCorner.isSelected());
        nc.put("margin", Form.intOf(cornerMargin));
        m.put("dragToCentre", dragToCentre.isSelected());
        m.put("boxRadius", Form.intOf(boxRadius));
        m.put("hpLinkBelow", Form.intOf(hpLinkBelow));
        ObjectNode kz = m.putObject("kamikaze");
        kz.put("enabled", kamikaze.isSelected());
        kz.put("minNpcs", Form.intOf(kamikazeMin));
        kz.put("level", kamikazeLevel.getSelectedIndex() + 1);
        kz.put("mode", kamikazeMode.getSelectedIndex() == 1 ? "fight" : "run");
        kz.put("hpMin", Form.fraction(kamikazeHp));
        kz.put("shieldMin", Form.fraction(kamikazeShield));
        kz.put("hpAbort", Form.fraction(kamikazeHpAbort));
        kz.put("shieldAbort", Form.fraction(kamikazeShieldAbort));
        ObjectNode ag = m.putObject("anyGate");
        ag.put("npcRadius", Form.intOf(anyRadius));
        ag.put("killAllNpcs", anyKillAll.isSelected());
        ag.put("jumpToNextMap", anyJump.isSelected());
        ag.put("moveToCenter", anyCenter.isSelected());
        m.put("zetaChrominFarmer", chromin.isSelected());
        ObjectNode ch = m.putObject("chromin");
        ch.put("holdHp", Form.fraction(chrominHold));
        ch.put("waitSec", Form.intOf(chrominWait));
        m.put("trinityAttribute", trinityAttribute.getSelectedIndex() + 1);
        m.put("trinityDifficulty", trinityDifficulty.getSelectedIndex());
        m.put("trinityHardLaser", trinityLaser.get() != null ? trinityLaser.get() : "");
        m.put("trinityHardFrom", trinityLaserFrom.getSelectedIndex() + 1);
        m.put("trinityUpgrade", trinityUpgrade.isSelected());
        m.put("trinitySkip", trinitySkip.isSelected());
        m.put("fightModeInGate", fightModeInGate.isSelected());
        ObjectNode fn = m.putObject("fast");
        fn.put("enabled", fast.isSelected());
        fn.put("startX", Form.fraction(fastStartX));
        fn.put("startY", Form.fraction(fastStartY));
        fn.put("hardLock", Form.fraction(fastHardLock));
        fn.put("commitReduction", Form.fraction(fastCommit));
        fn.put("switchCooldownSec", Form.intOf(fastCooldown));
        fn.put("cornerAbort", Form.intOf(fastCorner));
        fn.put("factualFloor", fastFloor.isSelected());
        fn.put("floorTolerance", Form.intOf(fastFloorTolerance));
        fn.put("fightBoxRadius", Form.intOf(fastFightBox));
        fn.put("awayBoxRadius", Form.intOf(fastAwayBox));
        fn.put("railPull", Form.intOf(fastRailPull));
        for (int i = 0; i < 2; i++) {
            ObjectNode r = fn.putObject("rail" + (i + 1));
            r.put("on", railOn[i].isSelected());
            r.put("approach", railApproach[i].isSelected());
            r.put("x", Form.fraction(railX[i]));
            r.put("y", Form.fraction(railY[i]));
            r.put("radius", Form.intOf(railRadius[i]));
        }
        m.put("useEndGateConfig", endGate.isSelected());
        m.put("endGateConfig", endGateConfig.getSelectedIndex() + 1);
        m.put("endGateFormation", endGateFormation.get() != null ? endGateFormation.get() : "");
        m.put("endGateWaves", Form.intOf(endGateWaves));
        ObjectNode nf = m.putObject("npcFormations");
        for (int i = 0; i < FORMATION_NPCS.size(); i++) {
            String v = npcFormation.get(i).get();
            if (v != null) {
                nf.put(FORMATION_NPCS.get(i), v);
            }
        }
        return m;
    }

    /** The gate list: on, the gate, the lives it needs to be entered. */
    private final class GatesModel extends AbstractTableModel {

        @Override
        public int getRowCount() {
            return rows.size();
        }

        @Override
        public int getColumnCount() {
            return 3;
        }

        @Override
        public String getColumnName(int col) {
            return switch (col) {
                case 0 -> orbit.app.I18n.t("Вкл");
                case 1 -> orbit.app.I18n.t("Врата");
                default -> orbit.app.I18n.t("Входить от жизней");
            };
        }

        @Override
        public Class<?> getColumnClass(int col) {
            return switch (col) {
                case 0 -> Boolean.class;
                case 1 -> String.class;
                default -> Integer.class;
            };
        }

        @Override
        public boolean isCellEditable(int row, int col) {
            return col != 1;
        }

        @Override
        public Object getValueAt(int row, int col) {
            Row r = rows.get(row);
            return switch (col) {
                case 0 -> r.on;
                case 1 -> GateCatalog.byKey(r.key).name();
                default -> r.minLives;
            };
        }

        @Override
        public void setValueAt(Object v, int row, int col) {
            Row r = rows.get(row);
            if (col == 0) {
                r.on = Boolean.TRUE.equals(v);
            } else if (col == 2 && v instanceof Integer n) {
                r.minLives = Math.max(1, Math.min(20, n));
            }
            fireTableCellUpdated(row, col);
        }
    }
}
