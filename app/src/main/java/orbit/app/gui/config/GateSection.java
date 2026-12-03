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
 * Gates: the gate module's settings as a user-friendly form, as in the reference bot's galaxy gate module — the gates in
 * their order with on/off and the lives needed, the builder (the reference bot the reference plugin
 * {@code GateBuilder} and the reference bot {@code GALAXY_GATES}), lives in stock, boxes, Trinity. Keys the form does not know are
 * kept as they were.
 */
final class GateSection implements Section {

    static final String KEY = BotConfig.Module.GALAXY_GATE.key();
    /** The gates the module knows, the first test's first (docs/GALAXY-GATES.md). */
    static final List<String> ALL = List.of("alpha", "beta", "gamma", "zeta", "kappa", "trinity", "delta", "epsilon",
            "lambda", "kronos", "hades", "kuiper");
    static final String[] SPINS = {"1", "5", "10", "100", "По прогрессу (как the reference bot)"};
    static final String[] MULTI = {"Не использовать", "с x2", "с x3", "с x4", "с x5", "с x6"};
    static final String[] TRINITY = {"Hellfire", "Genome"};
    static final String[] DIFFICULTY = {"наивысшая открытая", "1 (I)", "2 (II)", "3 (III)", "4 (IV)", "5 (V)"};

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

    private final JCheckBox place = new JCheckBox("Ставить врата, когда все части собраны («подготовить прыжок»)");
    private final JCheckBox build = new JCheckBox("Строить врата: спинить, пока частей не хватает");
    private final JCheckBox energyOnly = new JCheckBox("Только за бесплатную энергию");
    private final JSpinner maxSpinCost = Form.number(0, 10_000, 5);
    private final JSpinner minUridium = Form.number(0, 1_000_000_000, 100_000);
    private final JComboBox<String> spinMode = new JComboBox<>(SPINS);
    private final JSpinner spins100 = Form.percent();
    private final JSpinner spins10 = Form.percent();
    private final JSpinner spins5 = Form.percent();
    private final JSpinner spinDelay = Form.number(100, 5_000, 50);
    private final JComboBox<String> multiplier = new JComboBox<>(MULTI);

    private final JCheckBox buyLives = new JCheckBox("Докупать жизни за уридий");
    private final JSpinner keepLives = Form.number(1, 20, 1);
    private final JSpinner lifeMinUridium = Form.number(0, 1_000_000_000, 100_000);
    private final JSpinner maxLivesToBuy = Form.number(0, 100, 1);

    private final JCheckBox follow = new JCheckBox("Преследование: бить NPC с флагом FOLLOW с радиуса ниже (как Aggressive Follow"
            + " в the reference bot)");
    private final JSpinner followRadius = Form.number(100, 2_000, 25);
    private final JCheckBox noCorner = new JCheckBox("Не пускать в угол: NPC с флагом NO_CORNER у края карты — держаться с его"
            + " стороны к центру врат");
    private final JSpinner cornerMargin = Form.number(100, 6_000, 100);
    private final JCheckBox dragToCentre = new JCheckBox("Тянуть к центру врат: кружить в сторону центра, NPC идут следом");
    private final JSpinner boxRadius = Form.number(0, 10_000, 100);
    private final JSpinner hpLinkBelow = Form.number(0, 100, 5);
    private final JCheckBox kamikaze = new JCheckBox("Камикадзе питомца как в the reference bot: собрать NPC с флагом KAMIKAZE в кучу,"
            + " встать и взорвать");
    private final JSpinner kamikazeMin = Form.number(1, 20, 1);
    private final JSpinner kamikazeHp = Form.percent();
    private final JSpinner kamikazeShield = Form.percent();
    private final JSpinner kamikazeHpAbort = Form.percent();
    private final JSpinner kamikazeShieldAbort = Form.percent();
    private final JComboBox<String> kamikazeMode = new JComboBox<>(new String[] {"Бегства (как в «Общем»)", "Боя"});
    private final JComboBox<String> kamikazeLevel = new JComboBox<>(new String[] {"1 (120 с)", "2 (60 с)", "3 (30 с)"});
    private final JCheckBox fightModeInGate = new JCheckBox("К NPC во вратах лететь в конфигурации боя (без режима бегства)");
    /** ABG's NPCs, whose formation may be chosen (the reference bot «Galaxy - Gate»). */
    static final List<String> FORMATION_NPCS = List.of("streuner", "lordakia", "mordon", "saimon", "devolarium",
            "kristallin", "sibelon", "sibelonit", "kristallon", "protegit");
    private final List<ItemBox> npcFormation = new ArrayList<>();
    private final JCheckBox endGate = new JCheckBox("Последний этап врат — своя конфигурация и формация");
    private final JComboBox<String> endGateConfig = new JComboBox<>(new String[] {"Конфигурация 1", "Конфигурация 2"});
    private final ItemBox endGateFormation = new ItemBox(orbit.config.ItemCatalog.FORMATIONS, true);
    private final JSpinner endGateWaves = Form.number(1, 20, 1);
    private final JSpinner anyRadius = Form.number(100, 2_000, 10);
    private final JCheckBox anyKillAll = new JCheckBox("Бить всех NPC (killAllNpcs)");
    private final JCheckBox anyJump = new JCheckBox("Прыгать в портал следующей карты / выхода (jumpToNextMap)");
    private final JCheckBox anyCenter = new JCheckBox("Ждать волну в центре карты (moveToCenter)");
    private final JCheckBox chromin = new JCheckBox("Фарм хромина в ζ (как the reference bot «Zeta chromin farmer»)");
    private final JSpinner chrominHold = Form.percent();
    private final JSpinner chrominWait = Form.number(0, 300, 5);
    private final JComboBox<String> trinityAttribute = new JComboBox<>(TRINITY);
    /** The fast way (the reference bot GalaxyModule, {@code modules.gate.fast}; docs/GALAXY-GATES.md §15). */
    private final JCheckBox fast = new JCheckBox("Быстрое прохождение как the reference bot (дополнение к обычному, кроме EBG и Trinity)");
    private final JSpinner fastStartX = Form.percent();
    private final JSpinner fastStartY = Form.percent();
    private final JSpinner fastHardLock = Form.percent();
    private final JSpinner fastCommit = Form.percent();
    private final JSpinner fastCooldown = Form.number(0, 10, 1);
    private final JSpinner fastCorner = Form.number(0, 5_000, 100);
    private final JCheckBox fastFloor = new JCheckBox("Не залетать внутрь радиуса глубже допуска");
    private final JSpinner fastFloorTolerance = Form.number(0, 300, 5);
    private final JSpinner fastFightBox = Form.number(0, 2_000, 50);
    private final JSpinner fastAwayBox = Form.number(0, 10_000, 100);
    private final JSpinner fastRailPull = Form.number(0, 10, 1);
    private final JCheckBox[] railOn = {new JCheckBox("Кольцо 1 (NPC с флагом CUSTOM_RAIL)"),
            new JCheckBox("Кольцо 2 (NPC с флагом CUSTOM_RAIL_2)")};
    private final JCheckBox[] railApproach = {new JCheckBox("Кольцо 1: кружить в сторону его центра"),
            new JCheckBox("Кольцо 2: кружить в сторону его центра")};
    private final JSpinner[] railX = {Form.percent(), Form.percent()};
    private final JSpinner[] railY = {Form.percent(), Form.percent()};
    private final JSpinner[] railRadius = {Form.number(100, 10_000, 100), Form.number(100, 10_000, 100)};
    private final JComboBox<String> trinityDifficulty = new JComboBox<>(DIFFICULTY);
    private final JCheckBox trinityUpgrade = new JCheckBox("Улучшать модуль ОС призмами");
    private final JCheckBox trinitySkip = new JCheckBox("Ускорять улучшение модуля за ксиралит");
    private final ItemBox trinityLaser = new ItemBox(orbit.config.ItemCatalog.LASERS, true);
    private final JComboBox<String> trinityLaserFrom = new JComboBox<>(new String[] {"I", "II", "III", "IV", "V"});

    private final JComponent view;

    GateSection() {
        table.setRowHeight(22);
        table.getColumnModel().getColumn(0).setMaxWidth(60);
        table.getColumnModel().getColumn(2).setMaxWidth(130);
        table.setFillsViewportHeight(true);
        JScrollPane list = new JScrollPane(table);
        list.setPreferredSize(new java.awt.Dimension(420, 22 * 13 + 26));
        JButton up = new JButton("↑ Выше");
        JButton down = new JButton("↓ Ниже");
        up.addActionListener(e -> move(-1));
        down.addActionListener(e -> move(1));
        JPanel buttons = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 6, 0));
        buttons.add(up);
        buttons.add(down);

        build.addActionListener(e -> sync());
        energyOnly.addActionListener(e -> sync());
        spinMode.addActionListener(e -> sync());
        buyLives.addActionListener(e -> sync());

        place.setToolTipText("Как «Prepare jump» в окне врат: все части есть — врата ставятся, на x-1 появляется портал");
        build.setToolTipText("Как GG Builder the reference bot и spin the reference bot: спины за энергию (и уридий, если разрешено) для первых"
                + " по списку врат, у которых не хватает частей");
        energyOnly.setToolTipText("DarkBot «useExtraEnergyOnly»: спинить только за бесплатную энергию, уридий не тратить");
        maxSpinCost.setToolTipText("DarkBot «maxSpinCost»: спин за уридий, только если он стоит не больше (уридия за спин)");
        minUridium.setToolTipText("DarkBot «minUriBalance», the reference bot «keepMinUriSpin»: не спинить за уридий ниже этого");
        spinMode.setToolTipText("AstraBot «spinAmount» — всегда столько; «по прогрессу» — как the reference bot spins100/10/5");
        spins100.setToolTipText("Пока собрано меньше этой доли частей — спинить по 100 (для ABG — по меньшей из трёх)");
        spins10.setToolTipText("Пока собрано меньше этой доли — по 10");
        spins5.setToolTipText("Пока собрано меньше этой доли — по 5; выше — по одному");
        spinDelay.setToolTipText("AstraBot «spinDelay»: пауза между спинами");
        multiplier.setToolTipText("DarkBot «useMultiAt», the reference bot «spinMultiplier»: включать множитель, когда у врат он такой"
                + " или больше");
        buyLives.setToolTipText("AstraBot «buyLife»: у поставленных врат жизней меньше нужного — докупать по одной");
        keepLives.setToolTipText("Держать не меньше стольких жизней (осталось меньше — купить ещё одну, и так дальше)");
        lifeMinUridium.setToolTipText("Не покупать жизнь, если после покупки уридия останется меньше");
        maxLivesToBuy.setToolTipText("AstraBot «maxLifeToBuy»: не больше стольких покупок на одни врата; 0 — без лимита");
        boxRadius.setToolTipText("AstraBot «collectBoxRadius»: между волнами собирать ящики в этом радиусе от корабля");
        trinityAttribute.setToolTipText("AstraBot TRINITY «attributeType»: Hellfire (атрибут 1) или Genome (атрибут 2)");
        trinityDifficulty.setToolTipText("AstraBot TRINITY «difficulty»: номер карты I–V; выше открытой — берётся открытая; «наивысшая открытая» — сколько открыл модуль ОС");
        trinityLaser.setToolTipText("Лазерные патроны для всех NPC арены Trinity поверх таблицы NPC, RSB и SAB; не выбраны — как в остальном конфиге");
        trinityLaserFrom.setToolTipText("С какой сложности арены стрелять выбранными патронами; ниже — патроны конфига");
        trinityUpgrade.setToolTipText("До входа в Trinity улучшать модуль ОС (Orbital Sweeper) за квантовые призмы — от него качество пушек");
        trinitySkip.setToolTipText("Пока модуль улучшается — ускорять за ксиралит; уридием бот не платит никогда");

        for (int i = 0; i < FORMATION_NPCS.size(); i++) {
            npcFormation.add(new ItemBox(orbit.config.ItemCatalog.FORMATIONS, true));
        }
        endGate.addActionListener(e -> sync());
        chromin.addActionListener(e -> sync());
        fast.addActionListener(e -> sync());
        fastFloor.addActionListener(e -> sync());
        railOn[0].addActionListener(e -> sync());
        railOn[1].addActionListener(e -> sync());
        fast.setToolTipText("Модуль GalaxyModule из the reference bot (профиль ABG): стартовая точка, добивание, отказ от целей в углу,"
                + " ящики только рядом. Выключено — врата проходятся как раньше");
        fastStartX.setToolTipText("CARNAGE START_POSITION_X: где ждать волну, доля ширины карты (0 — левый край)");
        fastStartY.setToolTipText("CARNAGE START_POSITION_Y: доля высоты карты (0 — верх)");
        fastHardLock.setToolTipText("CARNAGE HARD_LOCK_PERCENT: цель с HP не больше этого не меняется до её гибели; 0 — выкл.");
        fastCommit.setToolTipText("CARNAGE COMMIT_RADIUS_REDUCTION: ниже 25 % HP цели кружить на столько ближе (не больше 50 %)");
        fastCooldown.setToolTipText("CARNAGE TARGET_SWITCH_COOLDOWN: не менять цель чаще (0 — как обычно)");
        fastCorner.setToolTipText("CARNAGE CORNER_ABORT_DISTANCE: NPC так близко к левому верхнему или правому нижнему углу"
                + " бросается ради другого вне угла (ломает добивание); 0 — выкл.");
        fastFloor.setToolTipText("CARNAGE USE_FACTUAL_DISTANCE_FLOOR: издалека точка круга не глубже допуска внутри радиуса");
        fastFightBox.setToolTipText("CARNAGE KILLING_COLLECT_RADIUS: в бою брать ящики только так близко к кораблю");
        fastAwayBox.setToolTipText("CARNAGE NPC_AWAY_COLLECT_RADIUS: ни одного NPC так близко — сначала ящики в этом радиусе; 0 — выкл.");
        fastRailPull.setToolTipText("CARNAGE RAIL_PULL: сила притяжения точки круга к кольцу");
        model.addTableModelListener(e -> sync());
        anyRadius.setToolTipText("SharedPlugin AnyGate «npcRadius»: один радиус для всех NPC этих врат (своих правил NPC"
                + " это не меняет)");
        anyKillAll.setToolTipText("Иначе бьются только NPC, которые есть в таблице NPC");
        anyJump.setToolTipText("Выключено — порталы во вратах не берутся, домой отправит сервер (через 5 мин после"
                + " прохождения)");
        anyCenter.setToolTipText("Выключено — следующая волна ждётся там, где корабль");
        chromin.setToolTipText("Пока идёт событие Chromin Rush и предел хромина не набран: Devourer сбивается до порога и"
                + " остаётся живым, его этап добивается, хроминовые ящики собираются, потом корабль даёт Devourer'у себя"
                + " уничтожить и проходит этап снова. Последнюю жизнь не тратит; дважды без хромина — фарм выключается"
                + " до следующих врат.");
        chrominHold.setToolTipText("Devourer не добивать ниже этого HP");
        chrominWait.setToolTipText("Столько ждать ящики у живого Devourer, прежде чем погибнуть");
        fightModeInGate.setToolTipText("Иначе к началу каждого этапа бот подлетает в режиме бегства (конфиг «полёт в"
                + " режиме бегства») и переключает конфигурации туда-обратно");
        endGate.setToolTipText("CARNAGE END_GATE_MODE, the reference bot useEndGateConfig: на последних волнах — эта конфигурация"
                + " и формация (формации нет на панели — остаётся текущая)");
        endGateWaves.setToolTipText("Сколько последних волн считать концом врат (ABG — последний этап из 4)");
        Form f = new Form();
        f.section("Врата по порядку")
                .note("Бот идёт в первые включённые врата, у которых есть жизни; не поставлены — ставит или строит их."
                        + " Порядок — кнопками ↑ ↓.")
                .wide(list, false)
                .wide(buttons, false)
                .row("", place)
                .section("Постройка (спины)")
                .row("", build)
                .row("", energyOnly)
                .row("Цена спина за уридий не больше", maxSpinCost)
                .row("Уридий не ниже", minUridium)
                .row("Спинов за раз", spinMode)
                .row("По 100, пока собрано меньше, %", spins100)
                .row("По 10, пока собрано меньше, %", spins10)
                .row("По 5, пока собрано меньше, %", spins5)
                .row("Пауза между спинами, мс", spinDelay)
                .row("Множитель", multiplier)
                .section("Жизни")
                .row("", buyLives)
                .row("Держать жизней не меньше", keepLives)
                .row("Уридий после покупки не ниже", lifeMinUridium)
                .row("Покупок на одни врата (0 — без лимита)", maxLivesToBuy)
                .section("Во вратах")
                .row("Ящики между волнами в радиусе", boxRadius)
                .row("Питомец в HP Link, пока HP корабля ниже, % (0 — нет)", hpLinkBelow)
                .row("", kamikaze)
                .row("Камикадзе: NPC с флагом не меньше", kamikazeMin)
                .row("Камикадзе: уровень (перезарядка)", kamikazeLevel)
                .row("Камикадзе: конфигурация на сборе и взрыве", kamikazeMode)
                .row("Камикадзе: встать и взорвать при HP не меньше, %", kamikazeHp)
                .row("Камикадзе: …и щите не меньше, %", kamikazeShield)
                .row("Камикадзе: бросить при HP не больше, %", kamikazeHpAbort)
                .row("Камикадзе: …или щите не больше, %", kamikazeShieldAbort)
                .note("SharedPlugin: NPC с флагом KAMIKAZE (в ABG — Kristallin, Saimon, Sibelonit) стреляют по нам у точки"
                        + " сбора — питомец пассивный, корабль кружит на 1 500, они сбиваются; все ближе 300 друг к другу и"
                        + " HP/щит от 95 % — корабль стоит, питомец «Камикадзе».")
                .row("", fightModeInGate)
                .row("", endGate)
                .row("Конец врат: конфигурация", endGateConfig)
                .row("Конец врат: формация", endGateFormation)
                .row("Конец врат: последние волны", endGateWaves)
                .section("Движения во вратах (как the reference bot)")
                .row("", follow)
                .row("Радиус преследования", followRadius)
                .row("", noCorner)
                .row("Край карты ближе, чем", cornerMargin)
                .row("", dragToCentre)
                .note("Какие NPC преследовать и не пускать в угол — флаги FOLLOW и NO_CORNER во вкладке NPC (или списки в"
                        + " файле конфига, как в Default «EBG Fast»). Всё выключено — как раньше.")
                .note("NPC врат, которых нет в таблице NPC, бот бьёт с радиусом из профилей the reference bot/the reference bot;"
                        + " свои правила (радиус, патроны) — во вкладке NPC.")
                .section("κ, λ, Kronos (как AnyGate the reference bot)")
                .row("Радиус всех NPC", anyRadius)
                .row("", anyKillAll)
                .row("", anyJump)
                .row("", anyCenter)
                .section("ζ: фарм хромина")
                .row("", chromin)
                .row("Devourer держать при HP, %", chrominHold)
                .row("Ждать ящики, с", chrominWait)
                .note("Работает только во время события Chromin Rush и только когда ζ включены в списке врат."
                        + " Нужны жизни: включите «Докупать жизни за уридий».")
                .section("Быстрые врата (как the reference bot)")
                .row("", fast)
                .row("Ждать волну: X, % ширины карты", fastStartX)
                .row("Ждать волну: Y, % высоты карты", fastStartY)
                .row("Добивать цель с HP не больше, % (0 — нет)", fastHardLock)
                .row("Ниже 25 % HP цели кружить ближе на, %", fastCommit)
                .row("Не менять цель чаще, с", fastCooldown)
                .row("Бросать NPC у угла карты ближе, чем (0 — нет)", fastCorner)
                .row("", fastFloor)
                .row("Допуск внутрь радиуса", fastFloorTolerance)
                .row("Ящики в бою в радиусе", fastFightBox)
                .row("NPC дальше — сначала ящики в радиусе (0 — нет)", fastAwayBox)
                .row("Притяжение к кольцу", fastRailPull)
                .row("", railOn[0])
                .row("", railApproach[0])
                .row("Кольцо 1: центр X, %", railX[0])
                .row("Кольцо 1: центр Y, %", railY[0])
                .row("Кольцо 1: радиус", railRadius[0])
                .row("", railOn[1])
                .row("", railApproach[1])
                .row("Кольцо 2: центр X, %", railX[1])
                .row("Кольцо 2: центр Y, %", railY[1])
                .row("Кольцо 2: радиус", railRadius[1])
                .note("Флаги NO_RUSH (не добивать) и PRIORITY_KILL (добивать сразу) — во вкладке NPC. Ремонт и"
                        + " конфигурации — во вкладках «Безопасность» и «Общее». Сравнить скорость: «Итоги» → «Врата» →"
                        + " «Проход, ср.».")
                .section("Trinity Trials")
                .row("Атрибут", trinityAttribute)
                .row("Сложность", trinityDifficulty)
                .row("Патроны на арене", trinityLaser)
                .row("…со сложности", trinityLaserFrom)
                .row("", trinityUpgrade)
                .row("", trinitySkip)
                .section("Формации по NPC во вратах (как the reference bot)")
                .note("Не выбрана — формация боя из конфига. На последнем этапе — формация конца врат.");
        for (int i = 0; i < FORMATION_NPCS.size(); i++) {
            String n = FORMATION_NPCS.get(i);
            f.row(Character.toUpperCase(n.charAt(0)) + n.substring(1), npcFormation.get(i));
        }
        view = f.build(true);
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
        return "Врата";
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
                case 0 -> "Вкл";
                case 1 -> "Врата";
                default -> "Входить от жизней";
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
