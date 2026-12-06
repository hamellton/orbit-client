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
 * Behemoth (BEHEMOTH): Mindfire Behemoth on the BL maps. Two levels (by design): on top the few things
 * everyone sets — maps, the style among other players («Careful» / «Bold», which sets the fine settings), the config
 * while waiting, boxes, the locator, the cloak; under «Fine settings» (closed at first) every setting, in plain words
 * and groups. The keys in the config file are as before. How the behemoth itself is fought — its row in the NPC list.
 */
final class BehemothSection implements Section {

    private static final String KEY = BotConfig.Module.BEHEMOTH.key();
    private static final int[] MAPS = {306, 307, 308};

    private final JCheckBox[] maps = {new JCheckBox("1-BL"), new JCheckBox("2-BL"), new JCheckBox("3-BL")};
    // the style: one choice that sets the fine settings below (STYLE_KEYS); changed by hand there — «custom»
    private final javax.swing.ButtonGroup styles = new javax.swing.ButtonGroup();
    private final javax.swing.JRadioButton careful = new javax.swing.JRadioButton(orbit.app.I18n.t("Careful"));
    private final javax.swing.JRadioButton bold = new javax.swing.JRadioButton(orbit.app.I18n.t("Bold"));
    private final javax.swing.JLabel styleNote = hint("");
    private boolean styleSetting;
    private final JSpinner changeMap = Form.number(5, 900, 5);
    private final JSpinner respawn = Form.number(0, 120, 1);
    private final JCheckBox defence = new JCheckBox(orbit.app.I18n.t("While no Behemoth — fight back NPC that hit us"));
    private final JCheckBox killOthers = new JCheckBox(orbit.app.I18n.t("Also attack other NPCs at the waiting point"));
    private final JCheckBox collect = new JCheckBox(orbit.app.I18n.t("Pick up Behemoth boxes"));
    private final JCheckBox fightBoxes = new JCheckBox(orbit.app.I18n.t("In combat, take boxes near the Behemoth (up to 600) without ceasing fire"));
    private final JCheckBox fightBoxesCrowd = new JCheckBox(orbit.app.I18n.t("…even if other players are nearby"));
    private final JCheckBox boxRuns = new JCheckBox(orbit.app.I18n.t("Time before the Behemoth: fetch boxes on another map and come back"));
    private final JCheckBox spawnBoxes = new JCheckBox(orbit.app.I18n.t("While waiting — take boxes at the spawn point"));
    private final JComboBox<String> collectConfig = new JComboBox<>(new String[] {"1", "2"});
    private final ItemBox collectFormation = new ItemBox(ItemCatalog.FORMATIONS, true);
    private final JCheckBox emp = new JCheckBox(orbit.app.I18n.t("EMP (EMP-01) when HP below, %"));
    private final JSpinner empBelow = Form.percent();
    private final JCheckBox empOnlyPlayers = new JCheckBox(orbit.app.I18n.t("only when players shoot"));
    private final JCheckBox empThenIsh = new JCheckBox(orbit.app.I18n.t("A player fires — EMP and wall at once"));
    private final JCheckBox abilityAtStart = new JCheckBox(orbit.app.I18n.t("Prismatic shield — right when it reaches the Behemoth"));
    private final JCheckBox pushThrough = new JCheckBox(orbit.app.I18n.t("Shot at on the way to the Behemoth — don't leave, EMP and fly on"));
    private final JCheckBox ish = new JCheckBox(orbit.app.I18n.t("Wall (ISH-01) when HP below, %"));
    private final JSpinner ishBelow = Form.percent();
    private final JCheckBox prismatic = new JCheckBox(orbit.app.I18n.t("Prismatic shield when HP below, %"));
    private final JSpinner prismaticBelow = Form.percent();
    private final JCheckBox jamx = new JCheckBox(orbit.app.I18n.t("JAM-X (Spearhead) at the Behemoth closer than"));
    private final JSpinner jamxDistance = Form.number(100, 2_000, 50);
    private final JCheckBox petOnly = new JCheckBox(orbit.app.I18n.t("Launch the pet only at the Behemoth"));
    private final JCheckBox beacon = new JCheckBox(orbit.app.I18n.t("Pet combat beacon in a fight when HP Link is not needed"));
    private final JSpinner linkBelow = Form.percent();
    private final JCheckBox onTime = new JCheckBox(orbit.app.I18n.t("Arrive exactly at its spawn (while too early — wait on own map)"));
    private final JSpinner reward = Form.number(0, 100_000, 500);
    private final JCheckBox useLocator = new JCheckBox(orbit.app.I18n.t("Search for the Behemoth with the pet's locator"));
    private final JCheckBox followTrain = new JCheckBox(orbit.app.I18n.t("Other players went through a portal as a crowd: follow them"));
    private final JCheckBox powers = new JCheckBox(orbit.app.I18n.t("Skill, EMP and ISH wall — only at the Behemoth; the skill when players are shot at from"));
    private final JSpinner threatPlayers = Form.number(1, 20, 1);
    private final JCheckBox prismaticAtStart = new JCheckBox(orbit.app.I18n.t("Prismatic shield — right when it starts hitting the Behemoth"));
    private final JSpinner empAfterIsh = Form.number(0, 10, 1);
    private final JSpinner closeMin = Form.number(300, 3_000, 100);
    private final JSpinner closeKeep = Form.number(300, 4_000, 100);
    private final JSpinner respawnSec = Form.number(0, 3_600, 5);
    private final JCheckBox waitFirst = new JCheckBox(orbit.app.I18n.t("Time not learned yet: wait on the first map (up to 17 min)"));
    /** {@code breakConfig}: another config while the behemoth is waited for (BehemothBreaks); empty = none. */
    private final JComboBox<String> breakConfig = new JComboBox<>();
    private final java.util.function.Supplier<java.util.List<String>> configNames;
    private final JCheckBox waitUnknown = new JCheckBox(orbit.app.I18n.t("Map time unknown: wait on it (up to 17 min)"));
    private final JCheckBox relearnTimers = new JCheckBox(orbit.app.I18n.t("Behemoth missing for long: relearn the time after, min"));
    private final JSpinner relearnMinutes = Form.number(5, 240, 5);
    private final JCheckBox locatorList = new JCheckBox(orbit.app.I18n.t("Behemoth not in the locator: go to another map at once"));
    private final JCheckBox useCloak = new JCheckBox(orbit.app.I18n.t("Hide with cloak while waiting"));
    private final ItemBox cloakFormation = new ItemBox(ItemCatalog.FORMATIONS, true);
    private final JCheckBox cloakRefill = new JCheckBox(orbit.app.I18n.t("Cloak ran out — put on a new one at your x-8"));
    private final JCheckBox cloakCraft = new JCheckBox(orbit.app.I18n.t("No spare — craft, pcs."));
    private final JSpinner cloakCraftAmount = Form.number(1, 10, 1);
    private final JCheckBox petLasersOff = new JCheckBox(orbit.app.I18n.t("Remove pet lasers (otherwise honor may be lost)"));
    private final JSpinner beaconSeconds = Form.number(0, 120, 1);
    private final JSpinner closeSeconds = Form.number(0, 300, 5);
    private final JCheckBox trainTimer = new JCheckBox(orbit.app.I18n.t("Other players stand at the spawn point, no Behemoth — consider it killed"));
    private final JCheckBox waitForTrain = new JCheckBox(orbit.app.I18n.t("Do not leave while other players are flying to the spawn point (up to 3 min)"));
    private final JCheckBox avoidEnemies = new JCheckBox(orbit.app.I18n.t("Avoid other players in advance (2 000); when near — don't leave the spot (up to 3 min)"));
    private final JCheckBox waitInZone = new JCheckBox(orbit.app.I18n.t("Wait in own zone («Zones» tab), away from other players"));
    private final JCheckBox avoidTrainPaths = new JCheckBox(orbit.app.I18n.t("Avoid «portal → Behemoth» paths"));
    private final JCheckBox dodgeEnemies = new JCheckBox(orbit.app.I18n.t("Back away from other players, but no farther from the spot than"));
    private final javax.swing.JSpinner dodgeMax = Form.number(300, 6000, 100);
    private final javax.swing.JSpinner dodgeMargin = Form.number(0, 2000, 50);
    private final JCheckBox learnSafeSpot = new JCheckBox(orbit.app.I18n.t("Remember where other players show up and wait where there are fewer"));
    private final JCheckBox awayFromPortals = new JCheckBox(orbit.app.I18n.t("Wait away from the «portal → Behemoth» paths"));
    private final JCheckBox freeSide = new JCheckBox(orbit.app.I18n.t("Other players at the point — stand on the free side of the circle"));
    private final JSpinner freeSideRadius = Form.number(800, 5_000, 100);
    private final JCheckBox avoidSpawn = new JCheckBox(orbit.app.I18n.t("Do not approach the spawn point closer than"));
    private final JSpinner avoidSpawnRadius = Form.number(300, 4_000, 100);
    private final JCheckBox trainMode = new JCheckBox(orbit.app.I18n.t("Attack the Behemoth even with other players nearby; nearby means closer than"));
    private final JSpinner trainRadius = Form.number(300, 5_000, 100);
    private final JSpinner trainLimit = Form.number(0, 50, 1);
    private final JCheckBox trainAtLocator = new JCheckBox(orbit.app.I18n.t("Count them already at the locator point, before the Behemoth is seen"));
    private final JCheckBox leaveSkipped = new JCheckBox(orbit.app.I18n.t("Leave a skipped map at once and don't return until the next Behemoth"));
    private final JCheckBox avoidOrbit = new JCheckBox(orbit.app.I18n.t("Stand on the other side of the Behemoth from them"));
    private final JSpinner deathsPerSpawn = Form.number(0, 20, 1);
    private final JCheckBox respond = new JCheckBox(orbit.app.I18n.t("Fight back those shooting at us closer than"));
    private final JSpinner respondRadius = Form.number(200, 3_000, 50);
    private final JCheckBox defendGroup = new JCheckBox(orbit.app.I18n.t("Defend your group: attack those who attack it"));
    private final JCheckBox hunt = new JCheckBox(orbit.app.I18n.t("Attack players of other companies closer than"));
    private final JSpinner huntRadius = Form.number(300, 5_000, 100);
    private final javax.swing.JTextField blacklist = new javax.swing.JTextField(24);
    /** {@code trainStyle} "v2" (on) or "v1"/none (off): the bold style's way among other players. */
    private final JCheckBox straight = new JCheckBox(orbit.app.I18n.t("Also back away from those who shot at us, and go straight to the Behemoth once the locator finds it"));
    private final JComboBox<String> focus = new JComboBox<>(new String[] {orbit.app.I18n.t("Behemoth first"), orbit.app.I18n.t("Players first")});
    private final ItemBox pvpAmmo = new ItemBox(ItemCatalog.LASERS, true);
    /** {@code role}: SOLO, LEADER, FOLLOWER (configs before it: {@code followLeader}). */
    private final JComboBox<String> role = new JComboBox<>(new String[] {orbit.app.I18n.t("Solo"),
            orbit.app.I18n.t("Leader: others follow me"), orbit.app.I18n.t("Follower: I follow the leader")});
    static final String[] ROLES = {"SOLO", "LEADER", "FOLLOWER"};
    private final javax.swing.JTextField followPlayers = new javax.swing.JTextField(24);
    private final JCheckBox followProgram = new JCheckBox(orbit.app.I18n.t("Find the leader among this program's accounts (no group needed)"));
    private final JCheckBox followContacts = new JCheckBox(orbit.app.I18n.t("Find the leader's map in the friend list and the clan (no group needed)"));
    private final JCheckBox supportIce = new JCheckBox(orbit.app.I18n.t("Cold wave rocket (R-IC3) when the player's hull below, %"));
    private final JSpinner supportIcePercent = Form.percent();
    private final JCheckBox supportDcr = new JCheckBox(orbit.app.I18n.t("Deceleration rocket (DCR-250) when the player's hull below, %"));
    private final JSpinner supportDcrPercent = Form.percent();
    private final JCheckBox supportPld = new JCheckBox(orbit.app.I18n.t("PLD-8 when the player's hull below, %"));
    private final JSpinner supportPldPercent = Form.percent();
    private final JCheckBox supportMine = new JCheckBox(orbit.app.I18n.t("Mine when enemy players within 500, at least"));
    private final JSpinner supportMineEnemies = Form.number(1, 20, 1);
    private final JComboBox<String> supportMineItem = new JComboBox<>(new String[] {"SLM-01", "DDM-01"});
    static final String[] MINES = {"ammunition_mine_slm-01", "ammunition_mine_ddm-01"};
    private final JCheckBox supportMegaMine = new JCheckBox(orbit.app.I18n.t("Pet «Mega mine» (G-MM1) at the same number of enemies"));
    private final JCheckBox supportSacrifice = new JCheckBox(orbit.app.I18n.t("Pet «Sacrificial flame» (G-FS1) when the shield below, %"));
    private final JSpinner supportSacrificePercent = Form.percent();
    private final JSpinner fightOnAfterLeader = Form.number(0, 300, 5);
    private final javax.swing.JTextField leader = new javax.swing.JTextField(18);
    private final JSpinner followDistance = Form.number(100, 2_000, 50);
    private final JComponent fine;
    private final javax.swing.JButton fineToggle = new javax.swing.JButton();
    private final JComponent view;

    /**
     * What a style sets (one plain choice instead of «v1/v2»): the four settings by which the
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
        breakConfig.setPrototypeDisplayValue(orbit.app.I18n.t("Invoke 3-BL break config (own)"));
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
        role.addActionListener(e -> sync());
        supportIce.addActionListener(e -> sync());
        supportDcr.addActionListener(e -> sync());
        supportPld.addActionListener(e -> sync());
        supportMine.addActionListener(e -> sync());
        supportMegaMine.addActionListener(e -> sync());
        supportSacrifice.addActionListener(e -> sync());
        straight.addActionListener(e -> sync());
        relearnTimers.addActionListener(e -> relearnMinutes.setEnabled(relearnTimers.isSelected()));
        tips();
        JComponent top = new Form()
                .row(orbit.app.I18n.t("Maps"), Form.inline(maps[0], maps[1], maps[2]))
                .row(orbit.app.I18n.t("Other players nearby"), styleChoice(careful,
                        orbit.app.I18n.t("Wait in own zone, away from them; take boxes after the fight. Fewer deaths.")))
                .row("", styleChoice(bold,
                        orbit.app.I18n.t("Fly to the Behemoth straight through the crowd, take boxes even in combat. More uridium, dies more often.")))
                .row("", styleNote)
                .row(orbit.app.I18n.t("While waiting for the Behemoth"), Form.inline(new javax.swing.JLabel(orbit.app.I18n.t("work by config")), breakConfig))
                .row("", hint(orbit.app.I18n.t("Empty — just wait. The bot returns by itself 4 min before the Behemoth.")))
                .row("", collect)
                .row("", useLocator)
                .row("", useCloak)
                .row("", fineToggle)
                .build(false);
        fine = new Form()
                .section(orbit.app.I18n.t("When and where to fly"))
                .row(orbit.app.I18n.t("No Behemoth — to another map after, s"), changeMap)
                .row(orbit.app.I18n.t("Respawns after, min (0 — find out itself)"), respawn)
                .row(orbit.app.I18n.t("…or exactly, s (0 — by minutes)"), respawnSec)
                .row("", onTime)
                .row("", waitFirst)
                .row("", waitUnknown)
                .row("", Form.inline(relearnTimers, relearnMinutes))
                .row("", followTrain)
                .row("", locatorList)
                .row(orbit.app.I18n.t("Kill counts if uridium arrived from"), reward)
                .note(orbit.app.I18n.t("The bot learns when the Behemoth spawns and dies on each map and flies to where it")
                        + orbit.app.I18n.t(" will be earlier. The locator needs the module on the pet; with it the pet is out all the time."))
                .section(orbit.app.I18n.t("Where to wait"))
                .row("", waitInZone)
                .row("", Form.inline(dodgeEnemies, dodgeMax))
                .row(orbit.app.I18n.t("…and stand beyond the edge of their circle by"), dodgeMargin)
                .row("", learnSafeSpot)
                .row("", awayFromPortals)
                .row("", avoidTrainPaths)
                .row("", Form.inline(freeSide, freeSideRadius))
                .row("", Form.inline(avoidSpawn, avoidSpawnRadius))
                .row("", trainTimer)
                .row("", waitForTrain)
                .row("", avoidEnemies)
                .note(orbit.app.I18n.t("Waiting points on maps — «Zones» tab, «Waiting point» mode: a click places one, the right button")
                        + orbit.app.I18n.t(" removes."))
                .section(orbit.app.I18n.t("Combat"))
                .row("", straight)
                .row("", Form.inline(trainMode, trainRadius))
                .row(orbit.app.I18n.t("More of them — to another map (0 — no)"), trainLimit)
                .row("", trainAtLocator)
                .row("", leaveSkipped)
                .row("", avoidOrbit)
                .row("", pushThrough)
                .row(orbit.app.I18n.t("Died at the Behemoth, times — to another map (0 — off)"), deathsPerSpawn)
                .row("", defence)
                .row("", killOthers)
                .note(orbit.app.I18n.t("How to attack the Behemoth itself (radius, ammo, formation, HP Link) — its row in the «Kill» tab."))
                .section(orbit.app.I18n.t("Defense: skill, EMP, ISH wall, shield"))
                .row("", Form.inline(powers, threatPlayers))
                .row("", Form.inline(emp, empBelow, empOnlyPlayers))
                .row("", empThenIsh)
                .row(orbit.app.I18n.t("EMP no sooner than, s after the wall"), empAfterIsh)
                .row("", Form.inline(ish, ishBelow))
                .row("", Form.inline(prismatic, prismaticBelow))
                .row("", abilityAtStart)
                .row("", prismaticAtStart)
                .row("", Form.inline(jamx, jamxDistance))
                .section(orbit.app.I18n.t("Boxes"))
                .row("", fightBoxes)
                .row("", fightBoxesCrowd)
                .row("", spawnBoxes)
                .row("", boxRuns)
                .row(orbit.app.I18n.t("Configuration for boxes"), collectConfig)
                .row(orbit.app.I18n.t("Formation for boxes"), collectFormation)
                .section(orbit.app.I18n.t("PET"))
                .row("", petOnly)
                .row(orbit.app.I18n.t("HP Link while ship HP is below, % (0 — always)"), linkBelow)
                .row("", beacon)
                .row(orbit.app.I18n.t("Combat beacon, s before spawn (0 = off)"), beaconSeconds)
                .row(orbit.app.I18n.t("Move closer, s before spawn (0 — off)"), closeSeconds)
                .row(orbit.app.I18n.t("…but no closer to the spawn point than"), closeMin)
                .row(orbit.app.I18n.t("…and no closer to other players than"), closeKeep)
                .row("", petLasersOff)
                .section(orbit.app.I18n.t("Cloak"))
                .row(orbit.app.I18n.t("Formation while cloaked"), cloakFormation)
                .row("", cloakRefill)
                .row("", Form.inline(cloakCraft, cloakCraftAmount))
                .note(orbit.app.I18n.t("Buy cloaks — the «Buying» tab, item CL04K-XL."))
                .section(orbit.app.I18n.t("Other players"))
                .row("", Form.inline(respond, respondRadius))
                .row("", defendGroup)
                .row("", Form.inline(hunt, huntRadius))
                .row(orbit.app.I18n.t("Always attack (names, comma-separated)"), blacklist)
                .row(orbit.app.I18n.t("Whom to attack first"), focus)
                .row(orbit.app.I18n.t("Ammo against players"), pvpAmmo)
                .note(orbit.app.I18n.t("All off: the bot leaves players alone. Own clan, allies and group are not enemies."))
                .section(orbit.app.I18n.t("Support in a fight with players"))
                .row("", Form.inline(supportIce, supportIcePercent))
                .row("", Form.inline(supportDcr, supportDcrPercent))
                .row("", Form.inline(supportPld, supportPldPercent))
                .row("", Form.inline(supportMine, supportMineEnemies, supportMineItem))
                .row("", supportMegaMine)
                .row("", Form.inline(supportSacrifice, supportSacrificePercent))
                .note(orbit.app.I18n.t("Used on the player being fought — our own, the leader's target or one shooting the group — when the game shows the item ready."))
                .section(orbit.app.I18n.t("Group"))
                .row(orbit.app.I18n.t("Role"), role)
                .row(orbit.app.I18n.t("Leader"), leader)
                .row(orbit.app.I18n.t("Also follow (names, in order)"), followPlayers)
                .row("", followProgram)
                .row("", followContacts)
                .row(orbit.app.I18n.t("Stay from the leader no farther than"), followDistance)
                .row(orbit.app.I18n.t("Leader destroyed — fight on here, s"), fightOnAfterLeader)
                .note(orbit.app.I18n.t("Leader: works on its own; invite the followers in the «Group» tab (invite players from the list). Follower: accept the leader's invitation there; on the leader's map, beside him, hits his target; the Behemoth — itself; nobody to follow — works on its own."))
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
        fineToggle.setText((open ? "▾ " : "▸ ") + orbit.app.I18n.t("Fine settings — all parameters") + (open ? orbit.app.I18n.t(" (collapse)") : ""));
        fineToggle.revalidate();
        if (fine.getParent() != null) {
            fine.getParent().revalidate();
            fine.getParent().repaint();
        }
    }

    /** The style the fine settings match now, {@code null} — set by hand («custom»). */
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
            styleNote.setText(orbit.app.I18n.t("Custom set now: changed in fine settings. Choosing a style will replace it."));
        } else {
            (s == BOLD ? bold : careful).setSelected(true);
            styleNote.setText(orbit.app.I18n.t("The style sets the fine settings; change them and it shows «custom» here."));
        }
    }

    /** A style chosen: its settings into the fine ones (after a question when they were set by hand). */
    private void chooseStyle(Style s) {
        if (style() == s) {
            return;
        }
        if (style() == null && fine.isShowing() && javax.swing.JOptionPane.showConfirmDialog(view,
                orbit.app.I18n.t("Replace your fine settings changes with the style's set?"), orbit.app.I18n.t("Style"),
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
        breakConfig.setToolTipText(orbit.app.I18n.t("<html>While the Behemoth is far off (6 min or more to it, no fight) — work on this config,")
                + orbit.app.I18n.t("<br>e.g. Invokes on the same map. 4 min before the Behemoth — back if no fight is on, 2 min before — back")
                + orbit.app.I18n.t(" in any case.<br>The Behemoth's time is not known yet — just wait for it. Empty — don't switch.</html>"));
        trainAtLocator.setToolTipText(orbit.app.I18n.t("The locator showed the Behemoth, but its spot already has more players than the threshold above,")
                + orbit.app.I18n.t(" — skip the map without flying up"));
        leaveSkipped.setToolTipText(orbit.app.I18n.t("Map skipped because of a crowd or deaths — the bot leaves at once and does not head for the point")
                + orbit.app.I18n.t(" of the locator on it; back in the choice 3 min before the next Behemoth"));
        empThenIsh.setToolTipText(orbit.app.I18n.t("A player started shooting at us — EMP right away (breaks their lock) and the ISH wall the same second;")
                + orbit.app.I18n.t(" without HP thresholds. Needs the checkbox «Skill, EMP and wall — only at the Behemoth»"));
        abilityAtStart.setToolTipText(orbit.app.I18n.t("Prismatic shield (Citadel+, Spectrum) turns on as soon as the bot reaches the Behemoth,")
                + orbit.app.I18n.t(" and again, once it recharges"));
        pushThrough.setToolTipText(orbit.app.I18n.t("On Behemoth maps the bot does not run from players on the way, EMP breaks their lock,")
                + orbit.app.I18n.t(" and it flies on to the spawn point"));
        empOnlyPlayers.setToolTipText(orbit.app.I18n.t("EMP only breaks players' lock: if only NPCs are shooting, it is wasted"));
        closeSeconds.setToolTipText(orbit.app.I18n.t("This many seconds before spawn — fly as close to the spawn point as")
                + orbit.app.I18n.t(" the players there allow, and wait"));
        dodgeEnemies.setToolTipText(orbit.app.I18n.t("Other players closer to the waiting point than the «Avoid» radius («Flee» tab): the bot")
                + orbit.app.I18n.t(" stays nearby, outside their radius; once they leave — comes back"));
        dodgeMargin.setToolTipText(orbit.app.I18n.t("When backing away from a player, stay this far beyond the edge of his circle"));
        learnSafeSpot.setToolTipText(orbit.app.I18n.t("The bot marks where other players are seen on the Behemoth maps and where it died, and waits where")
                + orbit.app.I18n.t(" where there were the fewest of them (1 500–3 000 from the spawn point). While there are few marks — as without the checkbox"));
        prismaticAtStart.setToolTipText(orbit.app.I18n.t("Prismatic shield — in the very first second of the Behemoth fight, without waiting for players to shoot"));
        empAfterIsh.setToolTipText(orbit.app.I18n.t("The wall lasts ~3 s: EMP no earlier than this many seconds after it"));
        closeMin.setToolTipText(orbit.app.I18n.t("Before spawn, don't approach the spawn point closer than this"));
        closeKeep.setToolTipText(orbit.app.I18n.t("Before spawn, keep no closer than this to other players"));
        respawnSec.setToolTipText(orbit.app.I18n.t("The Behemoth spawns again this many seconds after its previous spawn (~915);")
                + orbit.app.I18n.t(" 0 — by the minutes above or as the bot learned itself"));
        powers.setToolTipText(orbit.app.I18n.t("Do not spend the skill, EMP and ISH wall on anyone but the Behemoth. On it in turn: the skill when")
                + orbit.app.I18n.t(" this many players are shooting (or HP below the shield threshold); then the wall below its threshold; then EMP below its"));
        followTrain.setToolTipText(orbit.app.I18n.t("3 or more players went into one portal within 30 s — the Behemoth is probably there; the bot follows,")
                + orbit.app.I18n.t(" after waiting 20 s"));
        relearnTimers.setToolTipText(orbit.app.I18n.t("No Behemoth for this many minutes — the time is forgotten and the bot waits on each map,")
                + orbit.app.I18n.t(" until the Behemoth appears, until it learns all three"));
        waitUnknown.setToolTipText(orbit.app.I18n.t("No Behemoth seen on the map: the bot does not sweep it in 2 min but waits for it to spawn")
                + orbit.app.I18n.t(" (up to 17 min). Before that it leaves only for a Behemoth with a known time on another map"));
        waitFirst.setToolTipText(orbit.app.I18n.t("Until the bot has seen any Behemoth, it waits on the first map until spawn time plus 2 min")
                + orbit.app.I18n.t(" of stock; then in a circle, by time"));
        locatorList.setToolTipText(orbit.app.I18n.t("The locator shows only NPCs present on the map: no Behemoth, fly on;")
                + orbit.app.I18n.t(" present — wait for it (up to 3 min)"));
        waitInZone.setToolTipText(orbit.app.I18n.t("Wait in the green zone of the «Zones» tab, at the map edge, far from the spawn point; to the Behemoth:")
                + orbit.app.I18n.t(" by the locator or by time. No zone — at the waiting point"));
        avoidTrainPaths.setToolTipText(orbit.app.I18n.t("Players fly the shortest way from the portal to the spawn point; the bot flies around these lanes")
                + orbit.app.I18n.t(" (width 2 000)"));
        trainTimer.setToolTipText(orbit.app.I18n.t("3 or more players stand at the spawn point for 20 s, no Behemoth in sight — so it was killed:")
                + orbit.app.I18n.t(" the bot remembers the time, the next one — after the spawn time"));
        waitForTrain.setToolTipText(orbit.app.I18n.t("The wait is over and 3 or more players are flying to the spawn point — the Behemoth seems near:")
                + orbit.app.I18n.t(" wait longer, up to 3 min"));
        awayFromPortals.setToolTipText(orbit.app.I18n.t("A point on the circle around the spawn point, farthest from the «portal → spawn point» lines"));
        freeSide.setToolTipText(orbit.app.I18n.t("Other players at the waiting point — stand on the circle around the spawn point where the distance to them")
                + orbit.app.I18n.t(" farthest"));
        avoidSpawn.setToolTipText(orbit.app.I18n.t("On the way to the waiting spot, don't pass closer than this to the spawn point"));
        onTime.setToolTipText(orbit.app.I18n.t("Leave so as to arrive by the spawn; the bot learns the flight time itself"));
        reward.setToolTipText(orbit.app.I18n.t("This much uridium came in near the Behemoth — kill counted; 0 — don't count"));
        cloakRefill.setToolTipText(orbit.app.I18n.t("Cloak charges are out — when the Behemoth is more than 4 min away, the bot flies to its x-8,")
                + orbit.app.I18n.t(" puts in a spare processor and comes back"));
        petLasersOff.setToolTipText(orbit.app.I18n.t("The pet has lasers — in free time the bot flies to its x-8 and removes them.")
                + orbit.app.I18n.t(" Only when the pet is on"));
        cloakFormation.setToolTipText(orbit.app.I18n.t("Formation while cloaked; not chosen — as on the «General» tab"));
        beaconSeconds.setToolTipText(orbit.app.I18n.t("This many seconds before the spawn — go to the spawn point, the pet sets a combat beacon"));
        trainRadius.setToolTipText(orbit.app.I18n.t("Other players closer than this to the Behemoth count as a crowd at it"));
        trainLimit.setToolTipText(orbit.app.I18n.t("Watches the first 1.5 s after seeing the Behemoth: more players — another map at once. Started fighting —")
                + orbit.app.I18n.t(" no longer leaves. Up to 10 players the reward usually comes, at 13–15 — death without a reward"));
        deathsPerSpawn.setToolTipText(orbit.app.I18n.t("Died at the Behemoth this many times — skip this map until the next Behemoth"));
        blacklist.setToolTipText(orbit.app.I18n.t("Player names, comma-separated — always attack them when visible"));
        straight.setToolTipText(orbit.app.I18n.t("On in the «Bold» style. Off: back away only from players of another company, and straight")
                + orbit.app.I18n.t(" fly only when already flying to the Behemoth"));
        fightBoxesCrowd.setToolTipText(orbit.app.I18n.t("Behemoth boxes are personal — nobody will take them; but near a crowd you may get shot down.")
                + orbit.app.I18n.t(" Works when «direct» is on in «Combat»"));
        focus.setToolTipText(orbit.app.I18n.t("Behemoth first — players only while it is absent; players first — even when the Behemoth is near"));
        pvpAmmo.setToolTipText(orbit.app.I18n.t("Ammo against players; if none chosen — whatever is set in the game"));
        leader.setToolTipText(orbit.app.I18n.t("Name or number of the leader in the group; empty — the group leader"));
        followPlayers.setToolTipText(orbit.app.I18n.t("Player names or numbers, comma-separated, in order: the first one found in the group or on our map is followed"));
        followDistance.setToolTipText(orbit.app.I18n.t("Stay no farther than this from the leader"));
        linkBelow.setToolTipText(orbit.app.I18n.t("HP Link (checkbox in the Behemoth row) — while ship HP is below this; 0 % — always"));
        changeMap.setToolTipText(orbit.app.I18n.t("How long to wait on the map after arrival (or after the spawn time), then another map"));
        respawn.setToolTipText(orbit.app.I18n.t("Minutes until the Behemoth respawns; 0 — the bot learns it itself (15 min until then)"));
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
        boolean follows = role.getSelectedIndex() == 2;
        leader.setEnabled(follows);
        followPlayers.setEnabled(follows);
        followProgram.setEnabled(follows);
        followContacts.setEnabled(follows);
        supportIcePercent.setEnabled(supportIce.isSelected());
        supportDcrPercent.setEnabled(supportDcr.isSelected());
        supportPldPercent.setEnabled(supportPld.isSelected());
        supportMineEnemies.setEnabled(supportMine.isSelected());
        supportMineItem.setEnabled(supportMine.isSelected());
        supportMineEnemies.setEnabled(supportMine.isSelected() || supportMegaMine.isSelected());
        supportSacrificePercent.setEnabled(supportSacrifice.isSelected());
        fightOnAfterLeader.setEnabled(follows);
        cloakFormation.setEnabled(useCloak.isSelected());
        cloakRefill.setEnabled(useCloak.isSelected());
        cloakCraft.setEnabled(useCloak.isSelected() && cloakRefill.isSelected());
        cloakCraftAmount.setEnabled(useCloak.isSelected() && cloakRefill.isSelected() && cloakCraft.isSelected());
        threatPlayers.setEnabled(powers.isSelected());
        empAfterIsh.setEnabled(powers.isSelected());
        freeSideRadius.setEnabled(freeSide.isSelected() || awayFromPortals.isSelected());
        avoidSpawnRadius.setEnabled(avoidSpawn.isSelected());
        followDistance.setEnabled(follows);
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
        return orbit.app.I18n.t("Behemoth");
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
        String r = m.path("role").asText("");
        role.setSelectedIndex(r.isBlank() ? (m.path("followLeader").asBoolean(false) ? 2 : 0)
                : Math.max(0, java.util.Arrays.asList(ROLES).indexOf(r.toUpperCase(java.util.Locale.ROOT))));
        java.util.List<String> fp = new java.util.ArrayList<>();
        m.path("followPlayers").forEach(n -> fp.add(n.asText()));
        followPlayers.setText(String.join(", ", fp));
        followProgram.setSelected(m.path("followProgram").asBoolean(true));
        followContacts.setSelected(m.path("followContacts").asBoolean(true));
        supportIce.setSelected(m.path("supportIce").asBoolean(false));
        Form.set(supportIcePercent, m.path("supportIcePercent").asInt(100));
        supportDcr.setSelected(m.path("supportDcr").asBoolean(false));
        Form.set(supportDcrPercent, m.path("supportDcrPercent").asInt(88));
        supportPld.setSelected(m.path("supportPld").asBoolean(false));
        Form.set(supportPldPercent, m.path("supportPldPercent").asInt(90));
        supportMine.setSelected(m.path("supportMine").asBoolean(false));
        Form.set(supportMineEnemies, m.path("supportMineEnemies").asInt(1));
        supportMineItem.setSelectedIndex(Math.max(0, java.util.Arrays.asList(MINES).indexOf(
                m.path("supportMineItem").asText(MINES[0]))));
        supportMegaMine.setSelected(m.path("supportMegaMine").asBoolean(false));
        supportSacrifice.setSelected(m.path("supportSacrifice").asBoolean(false));
        Form.set(supportSacrificePercent, m.path("supportSacrificePercent").asInt(50));
        Form.set(fightOnAfterLeader, m.path("fightOnAfterLeaderSeconds").asInt(20));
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
            throw new IllegalArgumentException(orbit.app.I18n.t("Behemoth: choose at least one map"));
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
        m.put("role", ROLES[Math.max(0, role.getSelectedIndex())]);
        m.put("followLeader", role.getSelectedIndex() == 2); // older builds read this
        com.fasterxml.jackson.databind.node.ArrayNode fpl = m.putArray("followPlayers");
        for (String n : followPlayers.getText().split(",")) {
            if (!n.isBlank()) {
                fpl.add(n.strip());
            }
        }
        m.put("followProgram", followProgram.isSelected());
        m.put("followContacts", followContacts.isSelected());
        m.put("supportIce", supportIce.isSelected());
        m.put("supportIcePercent", Form.intOf(supportIcePercent));
        m.put("supportDcr", supportDcr.isSelected());
        m.put("supportDcrPercent", Form.intOf(supportDcrPercent));
        m.put("supportPld", supportPld.isSelected());
        m.put("supportPldPercent", Form.intOf(supportPldPercent));
        m.put("supportMine", supportMine.isSelected());
        m.put("supportMineEnemies", Form.intOf(supportMineEnemies));
        m.put("supportMineItem", MINES[Math.max(0, supportMineItem.getSelectedIndex())]);
        m.put("supportMegaMine", supportMegaMine.isSelected());
        m.put("supportSacrifice", supportSacrifice.isSelected());
        m.put("supportSacrificePercent", Form.intOf(supportSacrificePercent));
        m.put("fightOnAfterLeaderSeconds", Form.intOf(fightOnAfterLeader));
        m.put("leader", leader.getText().strip());
        m.put("followDistance", Form.intOf(followDistance));
        return c.withModuleSettings(KEY, m);
    }
}
