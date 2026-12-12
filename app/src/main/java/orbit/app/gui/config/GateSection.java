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
 * Gates. Two levels (by design): on top the gates in their order with on/off and the lives needed, the way
 * («Normal» / «Fast» = {@code fast.enabled}), the building (none / free energy / uridium down to a stock), placing and
 * lives; under «Fine settings» (closed at first) every other setting in plain words. Keys the form does not know are
 * kept as they were; the file's keys are as before.
 */
final class GateSection implements Section {

    static final String KEY = BotConfig.Module.GALAXY_GATE.key();
    /** The gates the module knows, the first test's first (docs/GALAXY-GATES.md). */
    static final List<String> ALL = List.of("alpha", "beta", "gamma", "zeta", "kappa", "trinity", "fiesta", "delta", "epsilon",
            "lambda", "kronos", "hades", "kuiper");
    /** Translated anew after a change of the window's language; the same object within one language. */
    static String[] SPINS() {
        return orbit.world.I18n.cached("orbit/app/gui/config/GateSection.java#SPINS", () -> new String[] {"1", "5", "10", "100", orbit.app.I18n.t("By assembly progress")});
    }
    /** Translated anew after a change of the window's language; the same object within one language. */
    static String[] MULTI() {
        return orbit.world.I18n.cached("orbit/app/gui/config/GateSection.java#MULTI", () -> new String[] {orbit.app.I18n.t("Do not use"), orbit.app.I18n.t("from x2"), orbit.app.I18n.t("from x3"), orbit.app.I18n.t("from x4"), orbit.app.I18n.t("from x5"), orbit.app.I18n.t("from x6")});
    }
    static final String[] TRINITY = {"Hellfire", "Genome"};
    /** Translated anew after a change of the window's language; the same object within one language. */
    static String[] DIFFICULTY() {
        return orbit.world.I18n.cached("orbit/app/gui/config/GateSection.java#DIFFICULTY", () -> new String[] {orbit.app.I18n.t("highest unlocked"), "1 (I)", "2 (II)", "3 (III)", "4 (IV)", "5 (V)"});
    }

    /** Fiesta's level choice: 0 the highest the coupons pay, then I–V. Translated anew after a change of language. */
    static String[] FIESTA_LEVEL() {
        return orbit.world.I18n.cached("orbit/app/gui/config/GateSection.java#FIESTA_LEVEL", () -> new String[] {orbit.app.I18n.t("highest affordable"), "1 (I)", "2 (II)", "3 (III)", "4 (IV)", "5 (V)"});
    }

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

    private final JCheckBox place = new JCheckBox(orbit.app.I18n.t("Place the gate when all parts are collected"));
    private final JCheckBox build = new JCheckBox(orbit.app.I18n.t("Build the gate: spin while parts are missing"));
    private final JCheckBox energyOnly = new JCheckBox(orbit.app.I18n.t("Only for free energy"));
    private final JCheckBox buildInGate = new JCheckBox(orbit.app.I18n.t("Build the next gate while passing one"));
    private final JSpinner maxSpinCost = Form.number(0, 10_000, 5);
    private final JSpinner minUridium = Form.number(0, 1_000_000_000, 100_000);
    private final JComboBox<String> spinMode = new JComboBox<>(SPINS());
    private final JSpinner spins100 = Form.percent();
    private final JSpinner spins10 = Form.percent();
    private final JSpinner spins5 = Form.percent();
    private final JSpinner spinDelay = Form.number(100, 5_000, 50);
    private final JComboBox<String> multiplier = new JComboBox<>(MULTI());

    private final JCheckBox buyLives = new JCheckBox(orbit.app.I18n.t("Buy lives for uridium, keep at least"));
    private final JSpinner keepLives = Form.number(1, 20, 1);
    private final JSpinner lifeMinUridium = Form.number(0, 1_000_000_000, 100_000);
    private final JSpinner maxLivesToBuy = Form.number(0, 100, 1);

    private final JCheckBox follow = new JCheckBox(orbit.app.I18n.t("Chase: hit checked NPC from radius"));
    private final JSpinner followRadius = Form.number(100, 2_000, 25);
    private final JCheckBox noCorner = new JCheckBox(orbit.app.I18n.t("Do not let the marked NPCs into a corner: map edge closer than"));
    private final JSpinner cornerMargin = Form.number(100, 6_000, 100);
    private final JCheckBox dragToCentre = new JCheckBox(orbit.app.I18n.t("Pull to the gate center: circle towards the center, NPC follow"));
    private final JSpinner boxRadius = Form.number(0, 10_000, 100);
    private final JSpinner hpLinkBelow = Form.number(0, 100, 5);
    private final JCheckBox kamikaze = new JCheckBox(orbit.app.I18n.t("Pet kamikaze: gather the marked NPCs into a pile, stop and blow up"));
    private final JSpinner kamikazeMin = Form.number(1, 20, 1);
    private final JSpinner kamikazeHp = Form.percent();
    private final JSpinner kamikazeShield = Form.percent();
    private final JSpinner kamikazeHpAbort = Form.percent();
    private final JSpinner kamikazeShieldAbort = Form.percent();
    private final JComboBox<String> kamikazeMode = new JComboBox<>(new String[] {orbit.app.I18n.t("Fleeing (as in the «General» tab)"), orbit.app.I18n.t("Fight")});
    private final JComboBox<String> kamikazeLevel = new JComboBox<>(new String[] {orbit.app.I18n.t("1 (120 s)"), orbit.app.I18n.t("2 (60 s)"), orbit.app.I18n.t("3 (30 s)")});
    private final JCheckBox fightModeInGate = new JCheckBox(orbit.app.I18n.t("Fly to NPCs in the gates in the combat configuration (no escape mode)"));
    /** ABG's NPCs, whose formation may be chosen. */
    static final List<String> FORMATION_NPCS = List.of("streuner", "lordakia", "mordon", "saimon", "devolarium",
            "kristallin", "sibelon", "sibelonit", "kristallon", "protegit");
    private final List<ItemBox> npcFormation = new ArrayList<>();
    private final JCheckBox endGate = new JCheckBox(orbit.app.I18n.t("Last stage of the Gates — own configuration and formation"));
    private final JComboBox<String> endGateConfig = new JComboBox<>(new String[] {orbit.app.I18n.t("Configuration 1"), orbit.app.I18n.t("Configuration 2")});
    private final ItemBox endGateFormation = new ItemBox(orbit.config.ItemCatalog.FORMATIONS, true);
    private final JSpinner endGateWaves = Form.number(1, 20, 1);
    private final JSpinner anyRadius = Form.number(100, 2_000, 10);
    private final JCheckBox anyKillAll = new JCheckBox(orbit.app.I18n.t("Attack all NPCs"));
    private final JCheckBox anyJump = new JCheckBox(orbit.app.I18n.t("Jump into the portal to the next map or the exit"));
    private final JCheckBox anyCenter = new JCheckBox(orbit.app.I18n.t("Await the wave at the map center"));
    private final JCheckBox chromin = new JCheckBox(orbit.app.I18n.t("Farm chromin in ζ"));
    private final JSpinner chrominHold = Form.percent();
    private final JSpinner chrominWait = Form.number(0, 300, 5);
    private final JComboBox<String> trinityAttribute = new JComboBox<>(TRINITY);
    /** The fast way ({@code modules.gate.fast}; docs/GALAXY-GATES.md §15), chosen on top as «Fast». */
    private final JCheckBox fast = new JCheckBox(orbit.app.I18n.t("Fast run"));
    private final JSpinner fastStartX = Form.percent();
    private final JSpinner fastStartY = Form.percent();
    private final JSpinner fastHardLock = Form.percent();
    private final JSpinner fastCommit = Form.percent();
    private final JSpinner fastCooldown = Form.number(0, 10, 1);
    private final JSpinner fastCorner = Form.number(0, 5_000, 100);
    private final JCheckBox fastFloor = new JCheckBox(orbit.app.I18n.t("Do not go inside the radius deeper than"));
    private final JSpinner fastFloorTolerance = Form.number(0, 300, 5);
    private final JSpinner fastFightBox = Form.number(0, 2_000, 50);
    private final JSpinner fastAwayBox = Form.number(0, 10_000, 100);
    private final JSpinner fastRailPull = Form.number(0, 10, 1);
    private final JCheckBox[] railOn = {new JCheckBox(orbit.app.I18n.t("Ring 1 (for NPCs with the «ring 1» checkbox)")),
            new JCheckBox(orbit.app.I18n.t("Ring 2 (for NPCs with the «ring 2» checkbox)"))};
    private final JCheckBox[] railApproach = {new JCheckBox(orbit.app.I18n.t("Ring 1: circle toward its center")),
            new JCheckBox(orbit.app.I18n.t("Ring 2: circle toward its center"))};
    private final JSpinner[] railX = {Form.percent(), Form.percent()};
    private final JSpinner[] railY = {Form.percent(), Form.percent()};
    private final JSpinner[] railRadius = {Form.number(100, 10_000, 100), Form.number(100, 10_000, 100)};
    private final JComboBox<String> trinityDifficulty = new JComboBox<>(DIFFICULTY());
    private final JCheckBox trinityUpgrade = new JCheckBox(orbit.app.I18n.t("Upgrade the OS module with prisms"));
    private final JCheckBox trinitySkip = new JCheckBox(orbit.app.I18n.t("Speed up the module upgrade for xiralite"));
    private final ItemBox trinityLaser = new ItemBox(orbit.config.ItemCatalog.LASERS, true);
    private final JComboBox<String> trinityLaserFrom = new JComboBox<>(new String[] {"I", "II", "III", "IV", "V"});
    /** Fiesta (docs/FIESTA.md): the level, the coupons kept, the next level after a cleared one, the activity rewards. */
    private final JComboBox<String> fiestaLevel = new JComboBox<>(FIESTA_LEVEL());
    private final JSpinner fiestaReserve = Form.number(0, 100_000, 10);
    private final JSpinner fiestaBuy = Form.number(0, 100, 1);
    private final JCheckBox fiestaNext = new JCheckBox(orbit.app.I18n.t("After a cleared level — the next one"));
    private final JCheckBox fiestaClaim = new JCheckBox(orbit.app.I18n.t("Claim the activity rewards"));

    // the simple top: the way and the building as choices over the same fields
    private final javax.swing.ButtonGroup ways = new javax.swing.ButtonGroup();
    private final javax.swing.JRadioButton normal = new javax.swing.JRadioButton(orbit.app.I18n.t("Normal"));
    private final javax.swing.JRadioButton quick = new javax.swing.JRadioButton(orbit.app.I18n.t("Fast"));
    private final javax.swing.ButtonGroup builds = new javax.swing.ButtonGroup();
    private final javax.swing.JRadioButton noBuild = new javax.swing.JRadioButton(orbit.app.I18n.t("Do not build"));
    private final javax.swing.JRadioButton energyBuild = new javax.swing.JRadioButton(orbit.app.I18n.t("For free energy"));
    private final javax.swing.JRadioButton uridiumBuild = new javax.swing.JRadioButton(orbit.app.I18n.t("Also for uridium"));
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
        JButton up = new JButton(orbit.app.I18n.t("↑ Up"));
        JButton down = new JButton(orbit.app.I18n.t("↓ Down"));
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

        buildInGate.setToolTipText(orbit.app.I18n.t("In the gate: spins for the next gate when nothing else is ready to enter, so it is placed on the way out instead of spinning at the base"));
        place.setToolTipText(orbit.app.I18n.t("All parts collected: the gate is placed, its portal appears on x-1"));
        maxSpinCost.setToolTipText(orbit.app.I18n.t("Spin for uridium — only if it costs no more than (uridium per spin)"));
        minUridium.setToolTipText(orbit.app.I18n.t("Do not spin for uridium if less than this would remain"));
        spinMode.setToolTipText(orbit.app.I18n.t("How many spins at once; «by build progress» — 100, 10, 5 or 1 depending on how much is collected"));
        spins100.setToolTipText(orbit.app.I18n.t("While less than this share of parts is collected — spin by 100 (for ABG — by the smallest of the three)"));
        spins10.setToolTipText(orbit.app.I18n.t("While less than this share is collected — by 10"));
        spins5.setToolTipText(orbit.app.I18n.t("While less than this share is collected — by 5; above — one at a time"));
        spinDelay.setToolTipText(orbit.app.I18n.t("Pause between spins"));
        multiplier.setToolTipText(orbit.app.I18n.t("Turn on the multiplier when the gate's is this or higher"));
        buyLives.setToolTipText(orbit.app.I18n.t("The placed gate has fewer lives than needed — buy one at a time"));
        keepLives.setToolTipText(orbit.app.I18n.t("Keep at least this many lives (fewer left: buy one more)"));
        lifeMinUridium.setToolTipText(orbit.app.I18n.t("Do not buy a life if less uridium than this would remain after the purchase"));
        maxLivesToBuy.setToolTipText(orbit.app.I18n.t("No more than this many purchases per gate; 0 — no limit"));
        boxRadius.setToolTipText(orbit.app.I18n.t("Between waves collect boxes within this radius of the ship"));
        trinityAttribute.setToolTipText(orbit.app.I18n.t("Hellfire or Genome"));
        trinityDifficulty.setToolTipText(orbit.app.I18n.t("Map number I–V; above the unlocked one — the unlocked one is taken; «highest unlocked» — how many")
                + orbit.app.I18n.t(" opened the OS module"));
        trinityLaser.setToolTipText(orbit.app.I18n.t("Laser ammo for all Trinity arena NPCs over the NPC table; not chosen — as in")
                + orbit.app.I18n.t(" rest of the config"));
        trinityLaserFrom.setToolTipText(orbit.app.I18n.t("From which arena difficulty to fire the chosen ammo; below it — the config's ammo"));
        trinityUpgrade.setToolTipText(orbit.app.I18n.t("Before entering Trinity, upgrade the OS module with quantum prisms: it sets laser quality"));
        trinitySkip.setToolTipText(orbit.app.I18n.t("While a module upgrades — speed up for xiralite; the bot never pays uridium"));
        fiestaLevel.setToolTipText(orbit.app.I18n.t("Level I–V; above the unlocked or affordable one — a lower one is taken; «highest affordable» — the highest the coupons pay"));
        fiestaReserve.setToolTipText(orbit.app.I18n.t("Galaxy Coupons never spent on an entry"));
        fiestaBuy.setToolTipText(orbit.app.I18n.t("Galaxy Coupons bought in the shop for uridium each day while the event runs, at the shop's price and within its daily limit (5); 0 — none. Never below «Do not spend uridium below» of the «Buying» tab; works without «Enable buying»"));
        fiestaNext.setToolTipText(orbit.app.I18n.t("After clearing a level enter the next one, if unlocked and the coupons pay"));
        fiestaClaim.setToolTipText(orbit.app.I18n.t("While the event runs: ask for the activity points every minute and claim every reward reached"));

        for (int i = 0; i < FORMATION_NPCS.size(); i++) {
            npcFormation.add(new ItemBox(orbit.config.ItemCatalog.FORMATIONS, true));
        }
        endGate.addActionListener(e -> sync());
        chromin.addActionListener(e -> sync());
        fast.addActionListener(e -> sync());
        fastFloor.addActionListener(e -> sync());
        railOn[0].addActionListener(e -> sync());
        railOn[1].addActionListener(e -> sync());
        fastStartX.setToolTipText(orbit.app.I18n.t("Where to await the wave: share of map width (0 = left edge)"));
        fastStartY.setToolTipText(orbit.app.I18n.t("Share of map height (0 = top)"));
        fastHardLock.setToolTipText(orbit.app.I18n.t("A target with HP no more than this is not switched until it dies; 0 — off."));
        fastCommit.setToolTipText(orbit.app.I18n.t("Below 25 % target HP, circle this much closer (no more than 50 %)"));
        fastCooldown.setToolTipText(orbit.app.I18n.t("Do not switch target more often (0 — as usual)"));
        fastCorner.setToolTipText(orbit.app.I18n.t("An NPC this close to the top-left or bottom-right corner is dropped for another one outside the corner;")
                + orbit.app.I18n.t(" 0 — off."));
        fastFloor.setToolTipText(orbit.app.I18n.t("From afar the circle point is no deeper than the tolerance inside the radius"));
        fastFightBox.setToolTipText(orbit.app.I18n.t("In combat, take boxes only this close to the ship"));
        fastAwayBox.setToolTipText(orbit.app.I18n.t("No NPC this close — boxes in this radius first; 0 — off."));
        fastRailPull.setToolTipText(orbit.app.I18n.t("How strongly the circle point is pulled toward the ring"));
        model.addTableModelListener(e -> sync());
        anyRadius.setToolTipText(orbit.app.I18n.t("One radius for all NPC of these Gates (doesn't change the NPC's own rules)"));
        anyKillAll.setToolTipText(orbit.app.I18n.t("Otherwise only NPCs in the NPC table are attacked"));
        anyJump.setToolTipText(orbit.app.I18n.t("Off: gate portals are not taken, the server sends you home (5 min after")
                + orbit.app.I18n.t(" run)"));
        anyCenter.setToolTipText(orbit.app.I18n.t("Off: the next wave is awaited where the ship is"));
        chromin.setToolTipText(orbit.app.I18n.t("While the Chromin Rush event runs and the chromin limit isn't reached: Devourer is brought down to the threshold and")
                + orbit.app.I18n.t(" stays alive, chromin boxes are collected, then the ship lets the Devourer destroy it and passes")
                + orbit.app.I18n.t(" stage again. Doesn't spend the last life; twice without chromin — farming is off until the next gates."));
        chrominHold.setToolTipText(orbit.app.I18n.t("Don't finish Devourer below this HP"));
        chrominWait.setToolTipText(orbit.app.I18n.t("Wait this long for boxes at a living Devourer before dying"));
        fightModeInGate.setToolTipText(orbit.app.I18n.t("Otherwise before each stage the bot flies in in the escape configuration and switches")
                + orbit.app.I18n.t(" configurations back and forth"));
        endGate.setToolTipText(orbit.app.I18n.t("On the last waves — this configuration and formation (formation not on the bar — the current one stays)"));
        endGateWaves.setToolTipText(orbit.app.I18n.t("How many last waves count as the gate's end (ABG — last stage of 4)"));
        follow.setToolTipText(orbit.app.I18n.t("NPCs ticked «attack from chase radius» in the NPC tab: attack from this radius, closer")
                + orbit.app.I18n.t(" its own, right after it"));
        noCorner.setToolTipText(orbit.app.I18n.t("NPCs ticked «keep out of corner» in the NPC tab near the map edge: stand on their side towards the center")
                + orbit.app.I18n.t(" gates, so it follows the ship out of the corner"));
        kamikaze.setToolTipText(orbit.app.I18n.t("NPCs ticked «kamikaze» in the NPC tab gather around the ship, it stops, the pet")
                + orbit.app.I18n.t(" explodes"));
        Form top = new Form()
                .section(orbit.app.I18n.t("Gates in order"))
                .note(orbit.app.I18n.t("The bot enters the first enabled gate with lives left; if not placed, it places or builds it.")
                        + orbit.app.I18n.t(" Order — with the ↑ ↓ buttons."))
                .wide(list, false)
                .wide(buttons, false)
                .row(orbit.app.I18n.t("How to pass"), choice(ways, normal,
                        orbit.app.I18n.t("Await the wave at the gate center and attack NPCs one by one.")))
                .row("", choice(ways, quick,
                        orbit.app.I18n.t("Await the wave at own point, finish off nearly dead ones, don't chase NPCs in corners. Usually faster.")))
                .row(orbit.app.I18n.t("Building"), choice(builds, noBuild, orbit.app.I18n.t("Will not spin; gate only from already collected parts.")))
                .row("", choice(builds, energyBuild, orbit.app.I18n.t("Spin only for free energy, do not spend uridium.")))
                .row("", Form.inline(choice(builds, uridiumBuild,
                        orbit.app.I18n.t("Spin for uridium too, but keep at least:")), minUridium))
                .row("", buildInGate)
                .row("", place)
                .row("", Form.inline(buyLives, keepLives))
                .row("", fineToggle);
        Form f = new Form()
                .section(orbit.app.I18n.t("Spins in detail"))
                .row(orbit.app.I18n.t("Spin price for uridium no more than"), maxSpinCost)
                .row(orbit.app.I18n.t("Spins at once"), spinMode)
                .row(orbit.app.I18n.t("By 100 while collected less than, %"), spins100)
                .row(orbit.app.I18n.t("By 10 while collected less than, %"), spins10)
                .row(orbit.app.I18n.t("By 5 while collected less than, %"), spins5)
                .row(orbit.app.I18n.t("Pause between spins, ms"), spinDelay)
                .row(orbit.app.I18n.t("Multiplier"), multiplier)
                .section(orbit.app.I18n.t("Lives details"))
                .row(orbit.app.I18n.t("Uridium after buying a life not below"), lifeMinUridium)
                .row(orbit.app.I18n.t("Purchases per Gate (0 — no limit)"), maxLivesToBuy)
                .section(orbit.app.I18n.t("In gates"))
                .row(orbit.app.I18n.t("Boxes between waves within radius"), boxRadius)
                .row(orbit.app.I18n.t("PET in HP Link while ship HP below, % (0 — off)"), hpLinkBelow)
                .row("", fightModeInGate)
                .row("", endGate)
                .row(orbit.app.I18n.t("End of gates: configuration"), endGateConfig)
                .row(orbit.app.I18n.t("End of gates: formation"), endGateFormation)
                .row(orbit.app.I18n.t("End of gates: last waves"), endGateWaves)
                .note(orbit.app.I18n.t("Gate NPCs missing from the NPC table are attacked at a proven radius; your own rules (radius, ammo)")
                        + orbit.app.I18n.t(" — on the NPC tab."))
                .section(orbit.app.I18n.t("How to circle"))
                .row("", Form.inline(follow, followRadius))
                .row("", Form.inline(noCorner, cornerMargin))
                .row("", dragToCentre)
                .note(orbit.app.I18n.t("Which NPCs to chase and keep out of the corner — checkboxes in their rows in the NPC tab. All off —")
                        + orbit.app.I18n.t(" as before."))
                .section(orbit.app.I18n.t("Pet kamikaze"))
                .row("", kamikaze)
                .row(orbit.app.I18n.t("NPCs ticked «kamikaze», at least"), kamikazeMin)
                .row(orbit.app.I18n.t("Level (cooldown)"), kamikazeLevel)
                .row(orbit.app.I18n.t("Configuration when gathering and blowing up"), kamikazeMode)
                .row(orbit.app.I18n.t("Stop and detonate at HP at least, %"), kamikazeHp)
                .row(orbit.app.I18n.t("…and shield at least, %"), kamikazeShield)
                .row(orbit.app.I18n.t("Give up at HP at most, %"), kamikazeHpAbort)
                .row(orbit.app.I18n.t("…or shield at most, %"), kamikazeShieldAbort)
                .note(orbit.app.I18n.t("The ship circles at 1 500, the pet is passive, NPCs gather into a pile; all closer than 300 to each other and")
                        + orbit.app.I18n.t(" HP/shield not below the threshold — the ship stops, the pet explodes."))
                .section(orbit.app.I18n.t("Fast run details"))
                .row(orbit.app.I18n.t("Await wave: X, % of map width"), fastStartX)
                .row(orbit.app.I18n.t("Await wave: Y, % of map height"), fastStartY)
                .row(orbit.app.I18n.t("Finish off a target with HP at most, % (0 = off)"), fastHardLock)
                .row(orbit.app.I18n.t("Below 25 % target HP, circle closer by, %"), fastCommit)
                .row(orbit.app.I18n.t("Do not switch target more often than, s"), fastCooldown)
                .row(orbit.app.I18n.t("Drop NPCs closer to a map corner than (0 = off)"), fastCorner)
                .row("", Form.inline(fastFloor, fastFloorTolerance))
                .row(orbit.app.I18n.t("Boxes in combat within radius"), fastFightBox)
                .row(orbit.app.I18n.t("NPC farther away: boxes within radius first (0 = off)"), fastAwayBox)
                .row(orbit.app.I18n.t("Pull to the ring"), fastRailPull)
                .row("", railOn[0])
                .row("", railApproach[0])
                .row(orbit.app.I18n.t("Ring 1: center X, %"), railX[0])
                .row(orbit.app.I18n.t("Ring 1: center Y, %"), railY[0])
                .row(orbit.app.I18n.t("Ring 1: radius"), railRadius[0])
                .row("", railOn[1])
                .row("", railApproach[1])
                .row(orbit.app.I18n.t("Ring 2: center X, %"), railX[1])
                .row(orbit.app.I18n.t("Ring 2: center Y, %"), railY[1])
                .row(orbit.app.I18n.t("Ring 2: radius"), railRadius[1])
                .note(orbit.app.I18n.t("Only with «How to run: Fast». The «don't finish off» and «finish off at once» boxes are in the NPC rows.")
                        + orbit.app.I18n.t(" Compare speed: «Totals» → «Gates» → «Run, avg.»."))
                .section("κ, λ, Kronos")
                .row(orbit.app.I18n.t("Radius for all NPC"), anyRadius)
                .row("", anyKillAll)
                .row("", anyJump)
                .row("", anyCenter)
                .section(orbit.app.I18n.t("ζ: chromin farming"))
                .row("", chromin)
                .row(orbit.app.I18n.t("Keep Devourer at HP, %"), chrominHold)
                .row(orbit.app.I18n.t("Wait for boxes, s"), chrominWait)
                .note(orbit.app.I18n.t("Only during the Chromin Rush event and when ζ are enabled in the gate list. Lives are needed: enable")
                        + orbit.app.I18n.t(" «Buy lives»."))
                .section("Trinity Trials")
                .row(orbit.app.I18n.t("Attribute"), trinityAttribute)
                .row(orbit.app.I18n.t("Difficulty"), trinityDifficulty)
                .row(orbit.app.I18n.t("Arena ammo"), trinityLaser)
                .row(orbit.app.I18n.t("…from difficulty"), trinityLaserFrom)
                .row("", trinityUpgrade)
                .row("", trinitySkip)
                .section("Fiesta")
                .row(orbit.app.I18n.t("Level"), fiestaLevel)
                .row(orbit.app.I18n.t("Keep coupons"), fiestaReserve)
                .row(orbit.app.I18n.t("Buy coupons a day"), fiestaBuy)
                .row("", fiestaNext)
                .row("", fiestaClaim)
                .note(orbit.app.I18n.t("The birthday event gate: entered for Galaxy Coupons at the portal on x-1; no portal — no event, checked again in 5 min."))
                .section(orbit.app.I18n.t("Formations per NPC in gates"))
                .note(orbit.app.I18n.t("Not chosen — the combat formation from the config. On the last stage — the end-of-gates formation."));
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
        fineToggle.setText((open ? "▾ " : "▸ ") + orbit.app.I18n.t("Fine settings — all parameters") + (open ? orbit.app.I18n.t(" (collapse)") : ""));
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
        buildInGate.setEnabled(b);
        maxSpinCost.setEnabled(b && !energyOnly.isSelected());
        minUridium.setEnabled(b && !energyOnly.isSelected());
        spinMode.setEnabled(b);
        boolean progress = spinMode.getSelectedIndex() == SPINS().length - 1;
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
        return orbit.app.I18n.t("Gates");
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
            // an imported profile's one gate (its map id, as the import keeps it), else α, β, γ — as the module reads it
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
        buildInGate.setSelected(m.path("buildInGate").asBoolean(false));
        energyOnly.setSelected(m.path("extraEnergyOnly").asBoolean(m.path("energyOnly").asBoolean(true)));
        Form.set(maxSpinCost, m.path("maxSpinCost").asInt(100));
        Form.set(minUridium, m.path("minUridium").asInt(m.path("keepUridium").asInt(1_000_000)));
        boolean progress = m.path("spins100").asDouble(0) > 0 || m.path("spins10").asDouble(0) > 0
                || m.path("spins5").asDouble(0) > 0;
        int amount = m.path("spinAmount").asInt(1);
        spinMode.setSelectedIndex(progress ? SPINS().length - 1 : amount >= 100 ? 3 : amount >= 10 ? 2 : amount >= 5 ? 1 : 0);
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
        JsonNode ag = m.path("anyGate"); // neutral-ok: the saved config key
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
        fiestaLevel.setSelectedIndex(Math.max(0, Math.min(5, m.path("fiestaLevel").asInt(0))));
        Form.set(fiestaReserve, m.path("fiestaReserve").asInt(0));
        Form.set(fiestaBuy, Math.max(0, Math.min(100, m.path("fiestaBuy").asInt(0))));
        fiestaNext.setSelected(m.path("fiestaNext").asBoolean(false));
        fiestaClaim.setSelected(m.path("fiestaClaim").asBoolean(true));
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
            return c; // untouched: the imported profile settings stay as they are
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
        m.remove("gateId"); // an imported single gate gives way to the list
        m.remove("energyOnly");
        m.remove("keepUridium");
        m.remove("spinMultiplier");
        m.put("place", place.isSelected());
        m.put("build", build.isSelected());
        m.put("buildInGate", buildInGate.isSelected());
        m.put("extraEnergyOnly", energyOnly.isSelected());
        m.put("maxSpinCost", Form.intOf(maxSpinCost));
        m.put("minUridium", Form.intOf(minUridium));
        boolean progress = spinMode.getSelectedIndex() == SPINS().length - 1;
        m.put("spinAmount", progress ? 1 : Integer.parseInt(SPINS()[spinMode.getSelectedIndex()]));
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
        ObjectNode ag = m.putObject("anyGate"); // neutral-ok: the saved config key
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
        m.put("fiestaLevel", fiestaLevel.getSelectedIndex());
        m.put("fiestaReserve", Form.intOf(fiestaReserve));
        m.put("fiestaBuy", Form.intOf(fiestaBuy));
        m.put("fiestaNext", fiestaNext.isSelected());
        m.put("fiestaClaim", fiestaClaim.isSelected());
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
                case 0 -> orbit.app.I18n.t("On");
                case 1 -> orbit.app.I18n.t("Gates");
                default -> orbit.app.I18n.t("Enter with lives from");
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
