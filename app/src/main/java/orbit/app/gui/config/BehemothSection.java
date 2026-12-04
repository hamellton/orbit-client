package orbit.app.gui.config;

import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JSpinner;
import orbit.config.BotConfig;
import orbit.config.ItemCatalog;

/**
 * Behemoth (BEHEMOTH): Mindfire Behemoth on the BL maps. Two levels (user's choice 2026-12-04): on top the few things
 * everyone sets — maps, the style among other players («Осторожно» / «Смело», which sets the fine settings), the config
 * while waiting, boxes, the locator, the cloak; under «Тонкая настройка» (closed at first) every setting, in plain words
 * and groups. The keys in the config file are as before. How the behemoth itself is fought — its row in the NPC list.
 */
final class BehemothSection implements Section {

    private static final String KEY = BotConfig.Module.BEHEMOTH.key();
    private static final int[] MAPS = {306, 307, 308};

    private final JCheckBox[] maps = {new JCheckBox("1-BL"), new JCheckBox("2-BL"), new JCheckBox("3-BL")};
    // the style: one choice that sets the fine settings below (STYLE_KEYS); changed by hand there — «свой»
    private final javax.swing.ButtonGroup styles = new javax.swing.ButtonGroup();
    private final javax.swing.JRadioButton careful = new javax.swing.JRadioButton("Осторожно");
    private final javax.swing.JRadioButton bold = new javax.swing.JRadioButton("Смело");
    private final javax.swing.JLabel styleNote = hint("");
    private boolean styleSetting;
    private final JSpinner changeMap = Form.number(5, 900, 5);
    private final JSpinner respawn = Form.number(0, 120, 1);
    private final JCheckBox defence = new JCheckBox("Пока бегемота нет — отвечать NPC, которые бьют нас");
    private final JCheckBox killOthers = new JCheckBox("Бить и других NPC у точки ожидания");
    private final JCheckBox collect = new JCheckBox("Подбирать коробки бегемота");
    private final JCheckBox fightBoxes = new JCheckBox("В бою брать коробки рядом с бегемотом (до 600), не переставая стрелять");
    private final JCheckBox fightBoxesCrowd = new JCheckBox("…даже если рядом другие игроки");
    private final JCheckBox boxRuns = new JCheckBox("Есть время до бегемота — слетать за коробками на другую карту и вернуться");
    private final JCheckBox spawnBoxes = new JCheckBox("Пока ждём — брать коробки у места появления");
    private final JComboBox<String> collectConfig = new JComboBox<>(new String[] {"1", "2"});
    private final ItemBox collectFormation = new ItemBox(ItemCatalog.FORMATIONS, true);
    private final JCheckBox emp = new JCheckBox("ЭМИ (EMP-01) при HP ниже, %");
    private final JSpinner empBelow = Form.percent();
    private final JCheckBox empOnlyPlayers = new JCheckBox("только когда стреляют игроки");
    private final JCheckBox empThenIsh = new JCheckBox("Стреляет игрок — сразу ЭМИ и стенку");
    private final JCheckBox abilityAtStart = new JCheckBox("Призматический щит — сразу, как подлетел к бегемоту");
    private final JCheckBox pushThrough = new JCheckBox("По пути к бегемоту стреляют — не уходить, ЭМИ и лететь дальше");
    private final JCheckBox ish = new JCheckBox("Стенка (ISH-01) при HP ниже, %");
    private final JSpinner ishBelow = Form.percent();
    private final JCheckBox prismatic = new JCheckBox("Призматический щит при HP ниже, %");
    private final JSpinner prismaticBelow = Form.percent();
    private final JCheckBox jamx = new JCheckBox("JAM-X (Spearhead) по бегемоту ближе, чем");
    private final JSpinner jamxDistance = Form.number(100, 2_000, 50);
    private final JCheckBox petOnly = new JCheckBox("Выпускать питомца только у бегемота");
    private final JCheckBox beacon = new JCheckBox("Боевой маяк питомца в бою, когда HP Link не нужен");
    private final JSpinner linkBelow = Form.percent();
    private final JCheckBox onTime = new JCheckBox("Прилетать точно к его появлению (пока рано — ждать на своей карте)");
    private final JSpinner reward = Form.number(0, 100_000, 500);
    private final JCheckBox useLocator = new JCheckBox("Искать бегемота пеленгатором питомца");
    private final JCheckBox followTrain = new JCheckBox("Другие игроки толпой ушли в портал — лететь за ними");
    private final JCheckBox powers = new JCheckBox("Навык, ЭМИ и стенку — только у бегемота; навык, когда стреляют игроков от");
    private final JSpinner threatPlayers = Form.number(1, 20, 1);
    private final JCheckBox prismaticAtStart = new JCheckBox("Призматический щит — сразу, как начал бить бегемота");
    private final JSpinner empAfterIsh = Form.number(0, 10, 1);
    private final JSpinner closeMin = Form.number(300, 3_000, 100);
    private final JSpinner closeKeep = Form.number(300, 4_000, 100);
    private final JSpinner respawnSec = Form.number(0, 3_600, 5);
    private final JCheckBox waitFirst = new JCheckBox("Время ещё не выучено — ждать на первой карте (до 17 мин)");
    /** {@code breakConfig}: another config while the behemoth is waited for (BehemothBreaks); empty = none. */
    private final JComboBox<String> breakConfig = new JComboBox<>();
    private final java.util.function.Supplier<java.util.List<String>> configNames;
    private final JCheckBox waitUnknown = new JCheckBox("Время карты неизвестно — ждать на ней (до 17 мин)");
    private final JCheckBox relearnTimers = new JCheckBox("Бегемота долго нет — выучить время заново через, мин");
    private final JSpinner relearnMinutes = Form.number(5, 240, 5);
    private final JCheckBox locatorList = new JCheckBox("Бегемота нет в пеленгаторе — сразу на другую карту");
    private final JCheckBox useCloak = new JCheckBox("Прятаться маскировкой, пока ждём");
    private final ItemBox cloakFormation = new ItemBox(ItemCatalog.FORMATIONS, true);
    private final JCheckBox cloakRefill = new JCheckBox("Маскировка кончилась — поставить новую на своей x-8");
    private final JCheckBox cloakCraft = new JCheckBox("Нет запасной — скрафтить, шт.");
    private final JSpinner cloakCraftAmount = Form.number(1, 10, 1);
    private final JCheckBox petLasersOff = new JCheckBox("Снять лазеры питомца (иначе может уйти честь)");
    private final JSpinner beaconSeconds = Form.number(0, 120, 1);
    private final JSpinner closeSeconds = Form.number(0, 300, 5);
    private final JCheckBox trainTimer = new JCheckBox("У места появления стоят другие игроки, бегемота нет — считать его убитым");
    private final JCheckBox waitForTrain = new JCheckBox("Не улетать, пока к месту появления летят другие игроки (до 3 мин)");
    private final JCheckBox avoidEnemies = new JCheckBox("Облетать других игроков заранее (2 000); рядом — не вылетать с точки (до 3 мин)");
    private final JCheckBox waitInZone = new JCheckBox("Ждать в своей зоне (вкладка «Зоны»), подальше от других игроков");
    private final JCheckBox avoidTrainPaths = new JCheckBox("Облетать пути «портал → бегемот»");
    private final JCheckBox dodgeEnemies = new JCheckBox("Отходить от других игроков, но не дальше от точки, чем");
    private final javax.swing.JSpinner dodgeMax = Form.number(300, 6000, 100);
    private final javax.swing.JSpinner dodgeMargin = Form.number(0, 2000, 50);
    private final JCheckBox learnSafeSpot = new JCheckBox("Запоминать, где бывают другие игроки, и ждать там, где их меньше");
    private final JCheckBox awayFromPortals = new JCheckBox("Ждать в стороне от путей «портал → бегемот»");
    private final JCheckBox freeSide = new JCheckBox("У точки другие игроки — встать со свободной стороны на круге");
    private final JSpinner freeSideRadius = Form.number(800, 5_000, 100);
    private final JCheckBox avoidSpawn = new JCheckBox("Не подлетать к месту появления ближе, чем");
    private final JSpinner avoidSpawnRadius = Form.number(300, 4_000, 100);
    private final JCheckBox trainMode = new JCheckBox("Бить бегемота, даже если рядом другие игроки; рядом — это ближе, чем");
    private final JSpinner trainRadius = Form.number(300, 5_000, 100);
    private final JSpinner trainLimit = Form.number(0, 50, 1);
    private final JCheckBox trainAtLocator = new JCheckBox("Считать их уже у точки пеленгатора, до того как бегемот виден");
    private final JCheckBox leaveSkipped = new JCheckBox("Пропущенную карту покидать сразу и не возвращаться до следующего бегемота");
    private final JCheckBox avoidOrbit = new JCheckBox("Стоять по другую сторону бегемота от них");
    private final JSpinner deathsPerSpawn = Form.number(0, 20, 1);
    private final JCheckBox respond = new JCheckBox("Отвечать тем, кто стреляет по нам, ближе чем");
    private final JSpinner respondRadius = Form.number(200, 3_000, 50);
    private final JCheckBox defendGroup = new JCheckBox("Защищать свою группу: бить тех, кто бьёт её");
    private final JCheckBox hunt = new JCheckBox("Нападать на игроков других компаний ближе, чем");
    private final JSpinner huntRadius = Form.number(300, 5_000, 100);
    private final javax.swing.JTextField blacklist = new javax.swing.JTextField(24);
    /** {@code trainStyle} "v2" (on) or "v1"/none (off): the bold style's way among other players. */
    private final JCheckBox straight = new JCheckBox("Отходить и от тех, кто стрелял в нас, а к бегемоту — напрямик, как только его нашёл пеленгатор");
    private final JComboBox<String> focus = new JComboBox<>(new String[] {"Сначала бегемот", "Сначала игроки"});
    private final ItemBox pvpAmmo = new ItemBox(ItemCatalog.LASERS, true);
    private final JCheckBox follow = new JCheckBox("Идти за лидером группы");
    private final javax.swing.JTextField leader = new javax.swing.JTextField(18);
    private final JSpinner followDistance = Form.number(100, 2_000, 50);
    private final JComponent fine;
    private final javax.swing.JButton fineToggle = new javax.swing.JButton();
    private final JComponent view;

    /**
     * What a style sets (user's choice 2026-12-04: one plain choice instead of «v1/v2»): the four settings by which the
     * default configs «Behemoth Avoid Trains v1» (careful) and «v2» (bold) differ, and the boxes among other players.
     */
    private record Style(boolean straight, boolean inZone, int dodgeMax, int dodgeMargin, boolean crowd) {
    }

    static final Style CAREFUL = new Style(false, true, 1_200, 0, false);
    static final Style BOLD = new Style(true, false, 2_500, 150, true);

    BehemothSection() {
        this(java.util.List::of);
    }

    private static javax.swing.JLabel hint(String text) {
        javax.swing.JLabel l = new javax.swing.JLabel(text);
        l.setForeground(java.awt.Color.GRAY);
        return l;
    }

    /** A style's button with its one-line meaning under it. */
    private JComponent styleChoice(javax.swing.JRadioButton r, String meaning) {
        r.setFont(r.getFont().deriveFont(java.awt.Font.BOLD));
        styles.add(r);
        javax.swing.JPanel p = new javax.swing.JPanel();
        p.setLayout(new javax.swing.BoxLayout(p, javax.swing.BoxLayout.Y_AXIS));
        javax.swing.JLabel h = hint(meaning);
        h.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 24, 2, 0));
        r.setAlignmentX(0);
        h.setAlignmentX(0);
        p.add(r);
        p.add(h);
        return p;
    }

    /** @param configNames the configs to choose the one run while the behemoth is waited for */
    BehemothSection(java.util.function.Supplier<java.util.List<String>> configNames) {
        this.configNames = configNames;
        breakConfig.setEditable(true);
        breakConfig.setPrototypeDisplayValue("Invoke 3-BL GB2 перерыв (свой)");
        breakConfig.addPopupMenuListener(new javax.swing.event.PopupMenuListener() {
            @Override
            public void popupMenuWillBecomeVisible(javax.swing.event.PopupMenuEvent e) {
                Object was = breakConfig.getEditor().getItem();
                breakConfig.removeAllItems();
                breakConfig.addItem("");
                BehemothSection.this.configNames.get().forEach(breakConfig::addItem);
                breakConfig.setSelectedItem(was);
            }

            @Override
            public void popupMenuWillBecomeInvisible(javax.swing.event.PopupMenuEvent e) {
            }

            @Override
            public void popupMenuCanceled(javax.swing.event.PopupMenuEvent e) {
            }
        });
        careful.addActionListener(e -> chooseStyle(CAREFUL));
        bold.addActionListener(e -> chooseStyle(BOLD));
        straight.addActionListener(e -> styleShown());
        waitInZone.addActionListener(e -> styleShown());
        fightBoxesCrowd.addActionListener(e -> styleShown());
        dodgeMax.addChangeListener(e -> styleShown());
        dodgeMargin.addChangeListener(e -> styleShown());
        collect.addActionListener(e -> sync());
        emp.addActionListener(e -> sync());
        ish.addActionListener(e -> sync());
        prismatic.addActionListener(e -> sync());
        jamx.addActionListener(e -> sync());
        trainMode.addActionListener(e -> sync());
        useCloak.addActionListener(e -> sync());
        cloakRefill.addActionListener(e -> sync());
        cloakCraft.addActionListener(e -> sync());
        freeSide.addActionListener(e -> sync());
        powers.addActionListener(e -> sync());
        avoidSpawn.addActionListener(e -> sync());
        respond.addActionListener(e -> sync());
        hunt.addActionListener(e -> sync());
        follow.addActionListener(e -> sync());
        straight.addActionListener(e -> sync());
        relearnTimers.addActionListener(e -> relearnMinutes.setEnabled(relearnTimers.isSelected()));
        tips();
        JComponent top = new Form()
                .row("Карты", Form.inline(maps[0], maps[1], maps[2]))
                .row("Рядом другие игроки", styleChoice(careful,
                        "Ждать в своей зоне, в стороне от них; коробки забирать после боя. Меньше смертей."))
                .row("", styleChoice(bold,
                        "Лететь к бегемоту напрямик сквозь толпу, коробки брать и в бою. Больше уридия, чаще гибнет."))
                .row("", styleNote)
                .row("Пока ждём бегемота", Form.inline(new javax.swing.JLabel("работать по конфигу"), breakConfig))
                .row("", hint("Пусто — просто ждать. За 4 мин до бегемота бот вернётся сам."))
                .row("", collect)
                .row("", useLocator)
                .row("", useCloak)
                .row("", fineToggle)
                .build(false);
        fine = new Form()
                .section("Когда и куда лететь")
                .row("Нет бегемота — на другую карту через, с", changeMap)
                .row("Появляется снова через, мин (0 — узнать самому)", respawn)
                .row("…или точно, с (0 — по минутам)", respawnSec)
                .row("", onTime)
                .row("", waitFirst)
                .row("", waitUnknown)
                .row("", Form.inline(relearnTimers, relearnMinutes))
                .row("", followTrain)
                .row("", locatorList)
                .row("Убийство засчитано, если пришло уридия от", reward)
                .note("Бот сам запоминает, когда бегемот появляется и гибнет на каждой карте, и летит туда, где он"
                        + " будет раньше. Пеленгатору нужен модуль у питомца; с ним питомец выпущен всё время.")
                .section("Где ждать")
                .row("", waitInZone)
                .row("", Form.inline(dodgeEnemies, dodgeMax))
                .row("…и вставать дальше края их круга на", dodgeMargin)
                .row("", learnSafeSpot)
                .row("", awayFromPortals)
                .row("", avoidTrainPaths)
                .row("", Form.inline(freeSide, freeSideRadius))
                .row("", Form.inline(avoidSpawn, avoidSpawnRadius))
                .row("", trainTimer)
                .row("", waitForTrain)
                .row("", avoidEnemies)
                .note("Точки ожидания на картах — вкладка «Зоны», режим «Точка ожидания»: клик ставит, правая кнопка"
                        + " убирает.")
                .section("Бой")
                .row("", straight)
                .row("", Form.inline(trainMode, trainRadius))
                .row("Их больше — на другую карту (0 — нет)", trainLimit)
                .row("", trainAtLocator)
                .row("", leaveSkipped)
                .row("", avoidOrbit)
                .row("", pushThrough)
                .row("Погиб у бегемота раз — на другую карту (0 — нет)", deathsPerSpawn)
                .row("", defence)
                .row("", killOthers)
                .note("Как бить самого бегемота (радиус, патроны, формация, HP Link) — его строка во вкладке «Убивать».")
                .section("Защита: навык, ЭМИ, стенка, щит")
                .row("", Form.inline(powers, threatPlayers))
                .row("", Form.inline(emp, empBelow, empOnlyPlayers))
                .row("", empThenIsh)
                .row("ЭМИ не раньше, с после стенки", empAfterIsh)
                .row("", Form.inline(ish, ishBelow))
                .row("", Form.inline(prismatic, prismaticBelow))
                .row("", abilityAtStart)
                .row("", prismaticAtStart)
                .row("", Form.inline(jamx, jamxDistance))
                .section("Коробки")
                .row("", fightBoxes)
                .row("", fightBoxesCrowd)
                .row("", spawnBoxes)
                .row("", boxRuns)
                .row("Конфигурация для коробок", collectConfig)
                .row("Формация для коробок", collectFormation)
                .section("Питомец")
                .row("", petOnly)
                .row("HP Link, пока HP корабля ниже, % (0 — всегда)", linkBelow)
                .row("", beacon)
                .row("Боевой маяк за, с до появления (0 — нет)", beaconSeconds)
                .row("Подлететь поближе за, с до появления (0 — нет)", closeSeconds)
                .row("…но к месту появления не ближе", closeMin)
                .row("…и к другим игрокам не ближе", closeKeep)
                .row("", petLasersOff)
                .section("Маскировка")
                .row("Формация в маскировке", cloakFormation)
                .row("", cloakRefill)
                .row("", Form.inline(cloakCraft, cloakCraftAmount))
                .note("Купить маскировку — вкладка «Покупки», предмет CL04K-XL.")
                .section("Другие игроки")
                .row("", Form.inline(respond, respondRadius))
                .row("", defendGroup)
                .row("", Form.inline(hunt, huntRadius))
                .row("Бить всегда (имена через запятую)", blacklist)
                .row("Кого бить первым", focus)
                .row("Патроны по игрокам", pvpAmmo)
                .note("Всё выключено — бот игроков не трогает. Свой клан, союзники и группа — не враги.")
                .section("Группа")
                .row("", follow)
                .row("Лидер", leader)
                .row("Держаться от лидера не дальше", followDistance)
                .build(false);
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
        // on top, at its own height: a window taller than the section must not stretch the simple part
        javax.swing.JPanel north = new javax.swing.JPanel(new java.awt.BorderLayout());
        north.add(all, java.awt.BorderLayout.NORTH);
        view = Fit.of(north);
    }

    /** Opens or closes the fine settings. */
    void showFine(boolean open) {
        fine.setVisible(open);
        fineToggle.setText((open ? "▾ " : "▸ ") + "Тонкая настройка — все параметры" + (open ? " (свернуть)" : ""));
        fineToggle.revalidate();
        if (fine.getParent() != null) {
            fine.getParent().revalidate();
            fine.getParent().repaint();
        }
    }

    /** The style the fine settings match now, {@code null} — the user's own («свой»). */
    Style style() {
        Style now = new Style(straight.isSelected(), waitInZone.isSelected(), Form.intOf(dodgeMax),
                Form.intOf(dodgeMargin), fightBoxesCrowd.isSelected());
        if (now.equals(BOLD)) {
            return BOLD;
        }
        // the careful way ignores the boxes among others (they are taken after the fight anyway)
        return new Style(now.straight(), now.inZone(), now.dodgeMax(), now.dodgeMargin(), false).equals(CAREFUL) ? CAREFUL : null;
    }

    /** Shows which style the fine settings match. */
    private void styleShown() {
        if (styleSetting) {
            return;
        }
        Style s = style();
        if (s == null) {
            styles.clearSelection();
            styleNote.setText("Сейчас свой набор: изменён в тонкой настройке. Выбор стиля заменит его.");
        } else {
            (s == BOLD ? bold : careful).setSelected(true);
            styleNote.setText("Стиль выставляет тонкую настройку; измените её — здесь будет «свой».");
        }
    }

    /** A style chosen: its settings into the fine ones (after a question when they were the user's own). */
    private void chooseStyle(Style s) {
        if (style() == s) {
            return;
        }
        if (style() == null && fine.isShowing() && javax.swing.JOptionPane.showConfirmDialog(view,
                "Заменить ваши изменения в тонкой настройке набором стиля?", "Стиль",
                javax.swing.JOptionPane.YES_NO_OPTION) != javax.swing.JOptionPane.YES_OPTION) {
            styleShown();
            return;
        }
        styleSetting = true;
        try {
            straight.setSelected(s.straight());
            waitInZone.setSelected(s.inZone());
            Form.set(dodgeMax, s.dodgeMax());
            Form.set(dodgeMargin, s.dodgeMargin());
            fightBoxesCrowd.setSelected(s.crowd());
        } finally {
            styleSetting = false;
        }
        sync();
        styleShown();
    }

    /** The plain explanations on hovering. */
    private void tips() {
        breakConfig.setToolTipText("<html>Пока бегемот не скоро (до него 6 мин и больше, боя нет) — работать по этому конфигу,"
                + "<br>например инвоки на той же карте. За 4 мин до бегемота — назад, если бой не идёт, за 2 мин — назад"
                + " в любом случае.<br>Время бегемота ещё неизвестно — просто ждать его. Пусто — не переключаться.</html>");
        trainAtLocator.setToolTipText("Пеленгатор показал бегемота, а у его точки уже больше игроков, чем в пороге выше,"
                + " — пропустить карту, не подлетая");
        leaveSkipped.setToolTipText("Карта пропущена из-за толпы или смертей — бот сразу улетает и не тянется к точке"
                + " пеленгатора на ней; снова в выборе за 3 мин до следующего бегемота");
        empThenIsh.setToolTipText("По нам начал стрелять игрок — сразу ЭМИ (сбивает их захват) и в ту же секунду стенка;"
                + " без порогов HP. Нужна галочка «Навык, ЭМИ и стенку — только у бегемота»");
        abilityAtStart.setToolTipText("Призматический щит (Citadel+, Spectrum) включается, как только бот подлетел к бегемоту,"
                + " и снова, как откатится");
        pushThrough.setToolTipText("На картах бегемота бот не уходит от игроков по пути, ЭМИ сбивает их захват,"
                + " и он летит к месту появления дальше");
        empOnlyPlayers.setToolTipText("ЭМИ снимает только захват игроков: если стреляют одни NPC, он пропадёт зря");
        closeSeconds.setToolTipText("Столько секунд до появления — подлететь к месту появления как можно ближе, насколько"
                + " позволяют игроки там, и ждать");
        dodgeEnemies.setToolTipText("Другие игроки ближе к точке ожидания, чем радиус «Обходить» (вкладка «Бегство»), — бот"
                + " встаёт рядом, вне их радиуса; ушли — возвращается");
        dodgeMargin.setToolTipText("Отходя от игрока, вставать дальше края его круга на столько");
        learnSafeSpot.setToolTipText("Бот отмечает, где на картах бегемота видны другие игроки и где он погибал, и ждёт там,"
                + " где их было меньше всего (1 500–3 000 от места появления). Пока отметок мало — как без галочки");
        prismaticAtStart.setToolTipText("Призматический щит — в первую же секунду боя с бегемотом, не дожидаясь стрельбы игроков");
        empAfterIsh.setToolTipText("Стенка держит ~3 с: ЭМИ не раньше стольких секунд после неё");
        closeMin.setToolTipText("Перед появлением не подлетать к месту появления ближе этого");
        closeKeep.setToolTipText("Перед появлением держаться от других игроков не ближе этого");
        respawnSec.setToolTipText("Бегемот появляется снова через столько секунд после прошлого появления (~915);"
                + " 0 — по минутам выше или как бот узнал сам");
        powers.setToolTipText("Не тратить навык, ЭМИ и стенку ни на кого, кроме бегемота. У него по очереди: навык, когда"
                + " стреляет столько игроков (или HP ниже порога щита); потом стенка ниже своего порога; потом ЭМИ ниже своего");
        followTrain.setToolTipText("3 и больше игроков за 30 с ушли в один портал — бегемот, похоже, там; бот летит следом,"
                + " выждав 20 с");
        relearnTimers.setToolTipText("Столько минут не было ни одного бегемота — время забывается, и бот ждёт на каждой карте,"
                + " пока бегемот не появится, пока не выучит все три");
        waitUnknown.setToolTipText("Бегемота на карте не видели — бот не облетает её за 2 мин, а ждёт, пока он появится"
                + " (до 17 мин). Раньше улетает только к бегемоту с известным временем на другой карте");
        waitFirst.setToolTipText("Пока бот не видел ни одного бегемота, он ждёт на первой карте до времени появления и 2 мин"
                + " запаса; дальше — по кругу, по времени");
        locatorList.setToolTipText("В пеленгаторе видны только NPC, которые есть на карте: бегемота нет — лететь дальше;"
                + " есть — ждать его (до 3 мин)");
        waitInZone.setToolTipText("Ждать в зелёной зоне вкладки «Зоны» — у края карты, далеко от места появления; к бегемоту —"
                + " по пеленгатору или по времени. Зоны нет — у точки ожидания");
        avoidTrainPaths.setToolTipText("Игроки летят кратчайшим путём от портала к месту появления; бот облетает эти полосы"
                + " (ширина 2 000)");
        trainTimer.setToolTipText("3 и больше игроков 20 с стоят у места появления, бегемота не видно — значит, его убили:"
                + " бот запоминает время, следующий — через время появления");
        waitForTrain.setToolTipText("Ожидание вышло, а к месту появления летят 3 и больше игроков — бегемот, похоже, скоро:"
                + " ждать дальше, до 3 мин");
        awayFromPortals.setToolTipText("Точка на круге вокруг места появления, дальше всего от линий «портал → место появления»");
        freeSide.setToolTipText("У точки ожидания другие игроки — встать на круге вокруг места появления там, где до них"
                + " дальше всего");
        avoidSpawn.setToolTipText("По пути к точке ожидания не пролетать ближе этого к месту появления");
        onTime.setToolTipText("Вылетать так, чтобы прилететь к появлению; время перелёта бот узнаёт сам");
        reward.setToolTipText("Пришло столько уридия рядом с бегемотом — убийство засчитано; 0 — не считать");
        cloakRefill.setToolTipText("Заряды маскировки кончились — когда до бегемота больше 4 мин, бот летит на свою x-8,"
                + " ставит запасной процессор и возвращается");
        petLasersOff.setToolTipText("Стоят лазеры у питомца — в свободное время бот летит на свою x-8 и снимает их."
                + " Только когда питомец включён");
        cloakFormation.setToolTipText("Формация на время маскировки; не выбрана — как во вкладке «Общее»");
        beaconSeconds.setToolTipText("За столько секунд до появления — к месту появления, питомец ставит боевой маяк");
        trainRadius.setToolTipText("Другие игроки ближе этого к бегемоту считаются толпой у него");
        trainLimit.setToolTipText("Смотрит первые 1,5 с, как увидел бегемота: игроков больше — сразу другая карта. Начал бой —"
                + " уже не уходит. До 10 игроков награда обычно приходит, при 13–15 — гибель без награды");
        deathsPerSpawn.setToolTipText("Погиб у бегемота столько раз — эту карту пропустить до следующего бегемота");
        blacklist.setToolTipText("Имена игроков через запятую — их бить всегда, когда видны");
        straight.setToolTipText("Включено в стиле «Смело». Выключено — отходить только от игроков другой компании, а напрямик"
                + " лететь только когда уже летит к бегемоту");
        fightBoxesCrowd.setToolTipText("Коробки бегемота личные — их никто не заберёт; но у толпы вас могут сбить."
                + " Действует, когда включено «напрямик» в «Бое»");
        focus.setToolTipText("Сначала бегемот — игроков только пока его нет; сначала игроки — даже когда бегемот рядом");
        pvpAmmo.setToolTipText("Патроны по игрокам; не выбраны — те, что стоят в игре");
        leader.setToolTipText("Имя или номер лидера в группе; пусто — лидер группы");
        followDistance.setToolTipText("Держаться не дальше этого от лидера");
        linkBelow.setToolTipText("HP Link (галочка в строке бегемота) — пока HP корабля ниже этого; 0 % — всегда");
        changeMap.setToolTipText("Сколько ждать на карте после прилёта (или после времени появления), потом — другая карта");
        respawn.setToolTipText("Через сколько минут бегемот появляется снова; 0 — бот узнаёт сам (до этого 15 мин)");
    }

    private void sync() {
        collectConfig.setEnabled(collect.isSelected());
        collectFormation.setEnabled(collect.isSelected());
        empBelow.setEnabled(emp.isSelected());
        empOnlyPlayers.setEnabled(emp.isSelected());
        ishBelow.setEnabled(ish.isSelected());
        prismaticBelow.setEnabled(prismatic.isSelected());
        jamxDistance.setEnabled(jamx.isSelected());
        boolean t = trainMode.isSelected();
        trainRadius.setEnabled(t);
        trainLimit.setEnabled(t);
        trainAtLocator.setEnabled(t);
        pushThrough.setEnabled(t);
        leaveSkipped.setEnabled(t);
        avoidOrbit.setEnabled(t);
        deathsPerSpawn.setEnabled(t);
        respondRadius.setEnabled(respond.isSelected());
        huntRadius.setEnabled(hunt.isSelected());
        leader.setEnabled(follow.isSelected());
        cloakFormation.setEnabled(useCloak.isSelected());
        cloakRefill.setEnabled(useCloak.isSelected());
        cloakCraft.setEnabled(useCloak.isSelected() && cloakRefill.isSelected());
        cloakCraftAmount.setEnabled(useCloak.isSelected() && cloakRefill.isSelected() && cloakCraft.isSelected());
        threatPlayers.setEnabled(powers.isSelected());
        empAfterIsh.setEnabled(powers.isSelected());
        freeSideRadius.setEnabled(freeSide.isSelected() || awayFromPortals.isSelected());
        avoidSpawnRadius.setEnabled(avoidSpawn.isSelected());
        followDistance.setEnabled(follow.isSelected());
        fightBoxesCrowd.setEnabled(straight.isSelected());
    }

    @Override
    public Group group() {
        return Group.MODULE;
    }

    @Override
    public java.util.Set<BotConfig.Module> modules() {
        return java.util.Set.of(BotConfig.Module.BEHEMOTH);
    }

    @Override
    public String title() {
        return "Бегемот";
    }

    @Override
    public JComponent view() {
        return view;
    }

    @Override
    public void load(BotConfig c) {
        ObjectNode m = c.moduleSettings(KEY);
        java.util.Set<Integer> chosen = new java.util.HashSet<>();
        m.path("maps").forEach(n -> chosen.add(n.asInt()));
        for (int i = 0; i < MAPS.length; i++) {
            maps[i].setSelected(chosen.isEmpty() || chosen.contains(MAPS[i]));
        }
        Form.set(changeMap, m.path("changeMapSeconds").asInt(30));
        Form.set(respawn, m.path("respawnMinutes").asInt(0));
        defence.setSelected(m.path("defenceMode").asBoolean(true));
        killOthers.setSelected(m.path("killOthers").asBoolean(false));
        collect.setSelected(m.path("collectBox").asBoolean(true));
        spawnBoxes.setSelected(m.path("collectSpawnBoxes").asBoolean(true));
        fightBoxes.setSelected(m.path("fightBoxes").asBoolean(true));
        fightBoxesCrowd.setSelected(m.path("fightBoxesCrowd").asBoolean(true));
        boxRuns.setSelected(m.path("boxRuns").asBoolean(true));
        collectConfig.setSelectedIndex(m.path("collectBoxConfig").asInt(2) == 1 ? 0 : 1);
        String f = m.path("collectBoxFormation").asText("Veteran");
        collectFormation.set(f.isBlank() ? null : f.startsWith("drone_formation_") ? f : formationId(f));
        emp.setSelected(m.path("useEmp").asBoolean(true));
        Form.setFraction(empBelow, m.path("empPercent").asDouble(35) / 100);
        empOnlyPlayers.setSelected(m.path("empOnlyPlayers").asBoolean(true));
        empThenIsh.setSelected(m.path("empThenIsh").asBoolean(false));
        abilityAtStart.setSelected(m.path("abilityAtStart").asBoolean(false));
        pushThrough.setSelected(m.path("pushThrough").asBoolean(false));
        ish.setSelected(m.path("useIsh").asBoolean(true));
        Form.setFraction(ishBelow, m.path("ishPercent").asDouble(60) / 100);
        prismatic.setSelected(m.path("usePrismatic").asBoolean(false));
        Form.setFraction(prismaticBelow, m.path("prismaticPercent").asDouble(50) / 100);
        jamx.setSelected(m.path("useSpearheadJamx").asBoolean(false));
        Form.set(jamxDistance, m.path("jamxDistance").asInt(750));
        petOnly.setSelected(m.path("petOnlyOnBehemoth").asBoolean(false));
        beacon.setSelected(m.path("usePetCombatBeacon").asBoolean(false));
        Form.setFraction(linkBelow, m.path("hpLinkPercent").asDouble(0) / 100);
        onTime.setSelected(m.path("arriveOnTime").asBoolean(false));
        useLocator.setSelected(m.path("useLocator").asBoolean(false));
        locatorList.setSelected(m.path("locatorList").asBoolean(false));
        waitFirst.setSelected(m.path("waitFirst").asBoolean(false));
        waitUnknown.setSelected(m.path("waitUnknown").asBoolean(false));
        breakConfig.setSelectedItem(m.path("breakConfig").asText(""));
        relearnTimers.setSelected(m.path("relearnTimers").asBoolean(false));
        Form.set(relearnMinutes, m.path("relearnMinutes").asInt(20));
        relearnMinutes.setEnabled(relearnTimers.isSelected());
        powers.setSelected(m.path("powersForBehemoth").asBoolean(false));
        prismaticAtStart.setSelected(m.path("prismaticAtStart").asBoolean(false));
        Form.set(empAfterIsh, m.path("empAfterIshSeconds").asInt(3));
        Form.set(closeMin, m.path("closeMin").asInt(1_200));
        Form.set(closeKeep, m.path("closeKeep").asInt(1_500));
        Form.set(respawnSec, m.path("respawnSeconds").asInt(0));
        Form.set(threatPlayers, m.path("threatPlayers").asInt(3));
        followTrain.setSelected(m.path("followTrain").asBoolean(false));
        Form.set(reward, m.path("rewardUridium").asInt(5_000));
        useCloak.setSelected(m.path("useCloak").asBoolean(false));
        cloakRefill.setSelected(m.path("cloakRefill").asBoolean(false));
        cloakCraft.setSelected(m.path("cloakCraft").asBoolean(true));
        Form.set(cloakCraftAmount, m.path("cloakCraftAmount").asInt(1));
        petLasersOff.setSelected(m.path("petLasersOff").asBoolean(true));
        String cf = m.path("cloakFormation").asText("");
        cloakFormation.set(cf.isBlank() ? null : cf.startsWith("drone_formation_") ? cf : formationId(cf));
        Form.set(beaconSeconds, m.path("beaconBeforeSeconds").asInt(0));
        Form.set(closeSeconds, m.path("closeBeforeSeconds").asInt(0));
        awayFromPortals.setSelected(m.path("awayFromPortals").asBoolean(false));
        learnSafeSpot.setSelected(m.path("learnSafeSpot").asBoolean(false));
        waitInZone.setSelected(m.path("waitInZone").asBoolean(false));
        dodgeEnemies.setSelected(m.path("dodgeEnemies").asBoolean(true));
        Form.set(dodgeMax, m.path("dodgeMax").asInt(1200));
        Form.set(dodgeMargin, m.path("dodgeMargin").asInt(0));
        avoidTrainPaths.setSelected(m.path("avoidTrainPaths").asBoolean(false));
        trainTimer.setSelected(m.path("trainTimer").asBoolean(false));
        waitForTrain.setSelected(m.path("waitForTrain").asBoolean(false));
        avoidEnemies.setSelected(m.path("avoidEnemies").asBoolean(false));
        freeSide.setSelected(m.path("freeSide").asBoolean(false));
        Form.set(freeSideRadius, m.path("freeSideRadius").asInt(2_000));
        avoidSpawn.setSelected(m.path("avoidSpawn").asBoolean(false));
        Form.set(avoidSpawnRadius, m.path("avoidSpawnRadius").asInt(1_500));
        trainMode.setSelected(m.path("trainMode").asBoolean(false));
        Form.set(trainRadius, m.path("trainRadius").asInt(1_500));
        Form.set(trainLimit, m.path("trainEnemyLimit").asInt(orbit.config.BehemothProven.TRAIN_LIMIT));
        trainAtLocator.setSelected(m.path("trainAtLocator").asBoolean(true));
        leaveSkipped.setSelected(m.path("leaveSkipped").asBoolean(true));
        avoidOrbit.setSelected(m.path("avoidEnemyOrbit").asBoolean(true));
        Form.set(deathsPerSpawn, m.path("deathsPerSpawn").asInt(0));
        respond.setSelected(m.path("respondPlayers").asBoolean(false));
        Form.set(respondRadius, m.path("respondRadius").asInt(500));
        defendGroup.setSelected(m.path("defendGroup").asBoolean(false));
        hunt.setSelected(m.path("huntEnemies").asBoolean(false));
        Form.set(huntRadius, m.path("huntRadius").asInt(1_500));
        java.util.List<String> names = new java.util.ArrayList<>();
        m.path("blacklist").forEach(n -> names.add(n.asText()));
        blacklist.setText(String.join(", ", names));
        straight.setSelected("v2".equals(m.path("trainStyle").asText("")));
        focus.setSelectedIndex("ENEMY".equals(m.path("enemyFocus").asText("BEHEMOTH")) ? 1 : 0);
        String pa = m.path("pvpAmmo").asText("");
        pvpAmmo.set(pa.isBlank() ? null : pa);
        follow.setSelected(m.path("followLeader").asBoolean(false));
        leader.setText(m.path("leader").asText(""));
        Form.set(followDistance, m.path("followDistance").asInt(400));
        sync();
        styleShown();
    }

    private static String formationId(String name) {
        for (ItemCatalog.Item i : ItemCatalog.FORMATIONS) {
            if (i.label().toLowerCase().startsWith(name.toLowerCase() + " (")) {
                return i.id();
            }
        }
        return null;
    }

    @Override
    public BotConfig apply(BotConfig c) {
        ObjectNode m = c.moduleSettings(KEY);
        boolean untouched = c.module() != BotConfig.Module.BEHEMOTH && m.isEmpty();
        if (untouched) {
            return c; // a config of another module: do not add the section
        }
        ArrayNode list = m.putArray("maps");
        for (int i = 0; i < MAPS.length; i++) {
            if (maps[i].isSelected()) {
                list.add(MAPS[i]);
            }
        }
        if (list.isEmpty()) {
            throw new IllegalArgumentException("Бегемот: выберите хотя бы одну карту");
        }
        m.put("changeMapSeconds", Form.intOf(changeMap));
        m.put("respawnMinutes", Form.intOf(respawn));
        m.put("defenceMode", defence.isSelected());
        m.put("killOthers", killOthers.isSelected());
        m.put("collectBox", collect.isSelected());
        m.put("collectSpawnBoxes", spawnBoxes.isSelected());
        m.put("fightBoxes", fightBoxes.isSelected());
        m.put("fightBoxesCrowd", fightBoxesCrowd.isSelected());
        m.put("boxRuns", boxRuns.isSelected());
        m.put("collectBoxConfig", collectConfig.getSelectedIndex() + 1);
        // none chosen: "" (the formation stays as it is), not the default Veteran
        m.put("collectBoxFormation", collectFormation.get() != null ? collectFormation.get() : "");
        m.put("useEmp", emp.isSelected());
        m.put("empPercent", Math.round(Form.fraction(empBelow) * 100));
        m.put("empOnlyPlayers", empOnlyPlayers.isSelected());
        m.put("empThenIsh", empThenIsh.isSelected());
        m.put("abilityAtStart", abilityAtStart.isSelected());
        m.put("pushThrough", pushThrough.isSelected());
        m.put("useIsh", ish.isSelected());
        m.put("ishPercent", Math.round(Form.fraction(ishBelow) * 100));
        m.put("usePrismatic", prismatic.isSelected());
        m.put("prismaticPercent", Math.round(Form.fraction(prismaticBelow) * 100));
        m.put("useSpearheadJamx", jamx.isSelected());
        m.put("jamxDistance", Form.intOf(jamxDistance));
        m.put("petOnlyOnBehemoth", petOnly.isSelected());
        m.put("usePetCombatBeacon", beacon.isSelected());
        m.put("hpLinkPercent", Math.round(Form.fraction(linkBelow) * 100));
        m.put("arriveOnTime", onTime.isSelected());
        m.put("useLocator", useLocator.isSelected());
        m.put("locatorList", locatorList.isSelected());
        m.put("waitFirst", waitFirst.isSelected());
        m.put("waitUnknown", waitUnknown.isSelected());
        Object other = breakConfig.isEditable() ? breakConfig.getEditor().getItem() : breakConfig.getSelectedItem();
        m.put("breakConfig", other == null ? "" : other.toString().trim());
        m.put("relearnTimers", relearnTimers.isSelected());
        m.put("relearnMinutes", Form.intOf(relearnMinutes));
        m.put("powersForBehemoth", powers.isSelected());
        m.put("prismaticAtStart", prismaticAtStart.isSelected());
        m.put("empAfterIshSeconds", Form.intOf(empAfterIsh));
        m.put("closeMin", Form.intOf(closeMin));
        m.put("closeKeep", Form.intOf(closeKeep));
        m.put("respawnSeconds", Form.intOf(respawnSec));
        m.put("threatPlayers", Form.intOf(threatPlayers));
        m.put("followTrain", followTrain.isSelected());
        m.put("rewardUridium", Form.intOf(reward));
        m.put("useCloak", useCloak.isSelected());
        m.put("cloakRefill", cloakRefill.isSelected());
        m.put("cloakCraft", cloakCraft.isSelected());
        m.put("cloakCraftAmount", Form.intOf(cloakCraftAmount));
        m.put("petLasersOff", petLasersOff.isSelected());
        m.put("cloakFormation", cloakFormation.get() != null ? cloakFormation.get() : "");
        m.put("beaconBeforeSeconds", Form.intOf(beaconSeconds));
        m.put("closeBeforeSeconds", Form.intOf(closeSeconds));
        m.put("awayFromPortals", awayFromPortals.isSelected());
        m.put("learnSafeSpot", learnSafeSpot.isSelected());
        m.put("waitInZone", waitInZone.isSelected());
        m.put("dodgeEnemies", dodgeEnemies.isSelected());
        if (Form.intOf(dodgeMax) != 1200 || m.has("dodgeMax")) {
            m.put("dodgeMax", Form.intOf(dodgeMax)); // set: kept; the default not written into configs that never had it
        }
        if (Form.intOf(dodgeMargin) != 0 || m.has("dodgeMargin")) {
            m.put("dodgeMargin", Form.intOf(dodgeMargin));
        }
        m.put("avoidTrainPaths", avoidTrainPaths.isSelected());
        m.put("trainTimer", trainTimer.isSelected());
        m.put("waitForTrain", waitForTrain.isSelected());
        m.put("avoidEnemies", avoidEnemies.isSelected());
        m.put("freeSide", freeSide.isSelected());
        m.put("freeSideRadius", Form.intOf(freeSideRadius));
        m.put("avoidSpawn", avoidSpawn.isSelected());
        m.put("avoidSpawnRadius", Form.intOf(avoidSpawnRadius));
        m.put("trainMode", trainMode.isSelected());
        m.put("trainRadius", Form.intOf(trainRadius));
        m.put("trainEnemyLimit", Form.intOf(trainLimit));
        m.put("trainAtLocator", trainAtLocator.isSelected());
        m.put("leaveSkipped", leaveSkipped.isSelected());
        m.put("avoidEnemyOrbit", avoidOrbit.isSelected());
        m.put("deathsPerSpawn", Form.intOf(deathsPerSpawn));
        m.put("respondPlayers", respond.isSelected());
        m.put("respondRadius", Form.intOf(respondRadius));
        m.put("defendGroup", defendGroup.isSelected());
        m.put("huntEnemies", hunt.isSelected());
        m.put("huntRadius", Form.intOf(huntRadius));
        ArrayNode bl = m.putArray("blacklist");
        for (String n : blacklist.getText().split(",")) {
            if (!n.isBlank()) {
                bl.add(n.strip());
            }
        }
        if (straight.isSelected()) {
            m.put("trainStyle", "v2");
        } else if (m.has("trainStyle")) {
            m.put("trainStyle", "v1"); // none = v1: configs that never chose are not written to
        }
        m.put("enemyFocus", focus.getSelectedIndex() == 1 ? "ENEMY" : "BEHEMOTH");
        m.put("pvpAmmo", pvpAmmo.get() != null ? pvpAmmo.get() : "");
        m.put("followLeader", follow.isSelected());
        m.put("leader", leader.getText().strip());
        m.put("followDistance", Form.intOf(followDistance));
        return c.withModuleSettings(KEY, m);
    }
}
