package orbit.app.gui.config;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JSpinner;
import orbit.config.BotConfig;

/**
 * The LoW section: the group gate's settings (docs/LOW.md) — the leader's helper accounts (§11: the one running
 * the config leads and starts them himself), how the gate is passed (the leader alone, the helpers out; the anchor; all together), the start, the relays,
 * the Vagrants of the Falcon, the chase, the life saver on the Falcon, the mines. Writes {@code modules.low}.
 */
final class LowSection implements Section {

    static final String KEY = BotConfig.Module.LOW.key();
    /** Translated anew after a change of the window's language; the same object within one language. */
    static String[] MODES() {
        return orbit.world.I18n.cached("orbit/app/gui/config/LowSection.java#MODES", () -> new String[] {
        orbit.app.I18n.t("The leader passes alone: after the start the helpers leave the group and go"),
        orbit.app.I18n.t("The leader alone, helpers stay in the group (anchor: the leader comes back after death)"),
        orbit.app.I18n.t("All together in a group (reward is shared)")});
    }
    static final String[] MODE_KEYS = {"solo", "anchor", "together"};
    /** Translated anew after a change of the window's language; the same object within one language. */
    static String[] EXITS() {
        return orbit.world.I18n.cached("orbit/app/gui/config/LowSection.java#EXITS", () -> new String[] {
        orbit.app.I18n.t("Die in radiation, revive at base and log out until the next run"),
        orbit.app.I18n.t("Die to NPC without shooting (if no radiation is visible), and log out until the next run"),
        orbit.app.I18n.t("Stay in the Gates and fight NPC ourselves (own rewards)")});
    }
    static final String[] EXIT_KEYS = {"radiation", "npc", "stay"};
    /** Translated anew after a change of the window's language; the same object within one language. */
    static String[] RELAYS() {
        return orbit.world.I18n.cached("orbit/app/gui/config/LowSection.java#RELAYS", () -> new String[] {orbit.app.I18n.t("Do not wait"), orbit.app.I18n.t("At relay 1"), orbit.app.I18n.t("At relay 2"), orbit.app.I18n.t("At relay 3"), orbit.app.I18n.t("At relay 4")});
    }
    static final String[] MINES = {"ammunition_mine_ddm-01", "ammunition_mine_acm-01", "ammunition_mine_empm-01",
        "ammunition_mine_sabm-01", "ammunition_mine_slm-01", "ammunition_mine_smb-01"};
    /** Translated anew after a change of the window's language; the same object within one language. */
    static String[] MINES_RU() {
        return orbit.world.I18n.cached("orbit/app/gui/config/LowSection.java#MINES_RU", () -> new String[] {orbit.app.I18n.t("DDM-01 (damage)"), "ACM-01", orbit.app.I18n.t("EMPM-01 (EMP)"), orbit.app.I18n.t("SABM-01 (shield)"), orbit.app.I18n.t("SLM-01 (slowdown)"),
        "SMB-01"});
    }

    /** Translated anew after a change of the window's language; the same object within one language. */
    static String[] ENTRIES() {
        return orbit.world.I18n.cached("orbit/app/gui/config/LowSection.java#ENTRIES", () -> new String[] {orbit.app.I18n.t("Fly to x-3 and jump through the portal"),
        orbit.app.I18n.t("CPU jump straight into the gate: vouchers, then uridium")});
    }
    static final String[] ENTRY_KEYS = {"portal", "cpu"};

    /** The gate's NPCs, weakest first, as the ability and leech lists name them. */
    static final String[] NPCS = {"Vagrant", "Marauder", "Outcast", "Corsair", "Hooligan", "Ravager", "Convict",
        "Century Falcon"};

    /** Translated anew after a change of the window's language; the same object within one language. */
    static String[] PAYS() {
        return orbit.world.I18n.cached("orbit/app/gui/config/LowSection.java#PAYS", () -> new String[] {orbit.app.I18n.t("for credits (1 000 000 cr., 500 seprom, 5 log disks)"), orbit.app.I18n.t("for uridium (6 500)")});
    }
    static final String[] PAY_KEYS = {"credits", "uridium"};

    /** Translated anew after a change of the window's language; the same object within one language. */
    static String[] FALCON_TARGETS() {
        return orbit.world.I18n.cached("orbit/app/gui/config/LowSection.java#FALCON_TARGETS", () -> new String[] {
        orbit.app.I18n.t("Nearest target (escort down to N, the boss in between)"),
        orbit.app.I18n.t("Boss first (others by distance, Vagrants last)")});
    }
    static final String[] FALCON_TARGET_KEYS = {"nearest", "boss"};

    /** Translated anew after a change of the window's language; the same object within one language. */
    static String[] PRECISION_PAYS() {
        return orbit.world.I18n.cached("orbit/app/gui/config/LowSection.java#PRECISION_PAYS", () -> new String[] {orbit.app.I18n.t("for credits (20 000)"), orbit.app.I18n.t("for uridium (250)")});
    }

    /** Translated anew after a change of the window's language; the same object within one language. */
    static String[] BETWEEN() {
        return orbit.world.I18n.cached("orbit/app/gui/config/LowSection.java#BETWEEN", () -> new String[] {orbit.app.I18n.t("Wait at the base, in game"), orbit.app.I18n.t("Log out and log back in when the leader gathers the group")});
    }
    static final String[] BETWEEN_KEYS = {"base", "logout"};

    private final javax.swing.JPanel helpers = new javax.swing.JPanel(new orbit.app.gui.WrapLayout(
            java.awt.FlowLayout.LEFT, 10, 2));
    private final java.util.List<JCheckBox> helperBoxes = new java.util.ArrayList<>();
    private final JComboBox<String> between = new JComboBox<>(BETWEEN());
    private final JComboBox<String> mode = new JComboBox<>(MODES());
    private final JComboBox<String> entry = new JComboBox<>(ENTRIES());
    private final JSpinner jumpUridium = Form.number(0, 1_000_000, 500);
    private final JComboBox<String> exit = new JComboBox<>(EXITS());
    private final JSpinner restMinutes = Form.number(5, 600, 5);
    private final JSpinner minGroup = Form.number(1, 8, 1);
    private final JSpinner gatherMinutes = Form.number(1, 60, 1);
    private final JCheckBox waitForAll = new JCheckBox(orbit.app.I18n.t("Do not charge the relay until all group members have entered"));
    private final JComboBox<String> waitAtRelay = new JComboBox<>(RELAYS());
    private final JSpinner leaveVagrants = Form.number(0, 20, 1);
    private final JComboBox<String> falconTarget = new JComboBox<>(FALCON_TARGETS());
    private final JSpinner chaseMax = Form.number(0, 10_000, 100);
    private final JCheckBox followLeader = new JCheckBox(orbit.app.I18n.t("Members hit the same target as the leader"));
    private final JSpinner boxRadius = Form.number(0, 10_000, 100);
    private final JCheckBox emp = new JCheckBox(orbit.app.I18n.t("EMP-01 on Century Falcon at HP below, %"));
    private final JSpinner empBelow = Form.number(1, 99, 5);
    private final JCheckBox ish = new JCheckBox(orbit.app.I18n.t("ISH-01 on Century Falcon at HP below, %"));
    private final JSpinner ishBelow = Form.number(1, 99, 5);
    private final JCheckBox[] abilityOn = boxes();
    private final JCheckBox[] leechOn = boxes();
    private final JCheckBox craftLeech = new JCheckBox(orbit.app.I18n.t("Craft the leech"));
    private final JComboBox<String> leechPay = new JComboBox<>(PAYS());
    private final JSpinner leechBelow = Form.number(1, 1_000, 1);
    private final JSpinner leechAmount = Form.number(1, 100, 1);
    private final JCheckBox precision = new JCheckBox(orbit.app.I18n.t("Rocket targeter (Precision Targeter) in combat when ready"));
    private final JCheckBox craftPrecision = new JCheckBox(orbit.app.I18n.t("Craft the targeter"));
    private final JComboBox<String> precisionPay = new JComboBox<>(PRECISION_PAYS());
    private final JSpinner precisionBelow = Form.number(1, 1_000, 1);
    private final JSpinner precisionAmount = Form.number(1, 100, 1);
    private final JCheckBox mines = new JCheckBox(orbit.app.I18n.t("Lay mines when NPC near the ship are at least"));
    private final JSpinner minesNpcs = Form.number(1, 30, 1);
    private final JComboBox<String> mineItem = new JComboBox<>(MINES_RU());
    private final JComponent view;

    LowSection() {
        Form top = new Form()
                .section(orbit.app.I18n.t("Group"))
                .note(orbit.app.I18n.t("Works with the «LoW (group gate)» module (chosen in the header). The gate admits a group of three or more:")
                        + orbit.app.I18n.t(" the leader enters first, helpers — after him. This config is set only on the leader, start")
                        + orbit.app.I18n.t(" only him: he starts the helpers himself if they are not running. Stopping the leader — helpers")
                        + orbit.app.I18n.t(" stop too."))
                .row(orbit.app.I18n.t("Helpers (accounts)"), helpers)
                .row(orbit.app.I18n.t("How to pass"), mode)
                .row(orbit.app.I18n.t("Gate entry"), entry)
                .row(orbit.app.I18n.t("Helpers after start"), exit)
                .row(orbit.app.I18n.t("Jump when the group has at least"), minGroup);
        Form fine = new Form()
                .section(orbit.app.I18n.t("Group details"))
                .row(orbit.app.I18n.t("Uridium for CPU jumps per day (without vouchers)"), jumpUridium)
                .note(orbit.app.I18n.t("CPU jump — from a portal or your own station: back right after the run, no flight to x-3; group")
                        + orbit.app.I18n.t(" is collected anywhere. No CPU, LoW price, coupons and uridium within the limit, or the jump failed —")
                        + orbit.app.I18n.t(" 10 minutes we fly to the portal on x-3. The helper keeps its own config (repair, buying, pet)")
                        + orbit.app.I18n.t(" and its own proxy."))
                .row(orbit.app.I18n.t("Between runs the helpers"), between)
                .row(orbit.app.I18n.t("Out of game at most, min"), restMinutes)
                .row(orbit.app.I18n.t("Wait for members at the portal at most, min"), gatherMinutes)
                .section(orbit.app.I18n.t("In gates"))
                .row("", waitForAll)
                .row(orbit.app.I18n.t("Wait for members before charging the relay"), waitAtRelay)
                .row(orbit.app.I18n.t("Target while Century Falcon is alive"), falconTarget)
                .row(orbit.app.I18n.t("Leave Vagrants alive while the Century Falcon is alive"), leaveVagrants)
                .note(orbit.app.I18n.t("Relays are charged in order 4, 2, 3, 1 and only when there are no NPC. While the boss is alive and this many remain nearby")
                        + orbit.app.I18n.t(" Vagrant or fewer, we leave them alone — otherwise the boss calls a new pack."))
                .row(orbit.app.I18n.t("Do not chase a fleeing NPC further than (0 — always)"), chaseMax)
                .row("", followLeader)
                .row(orbit.app.I18n.t("Box collecting radius between waves"), boxRadius)
                .section(orbit.app.I18n.t("Life saver on the boss"))
                .row("", Form.inline(emp, empBelow))
                .row("", Form.inline(ish, ishBelow))
                .row(orbit.app.I18n.t("Ship ability (Orcus etc.) on"), Form.inline(abilityOn))
                .row(orbit.app.I18n.t("Energy Leech on"), Form.inline(leechOn))
                .row("", Form.inline(craftLeech, leechPay, new JLabel(orbit.app.I18n.t("when less than")), leechBelow, new JLabel(orbit.app.I18n.t("by")),
                        leechAmount))
                .row("", precision)
                .row("", Form.inline(craftPrecision, precisionPay, new JLabel(orbit.app.I18n.t("when less than")), precisionBelow,
                        new JLabel(orbit.app.I18n.t("by")), precisionAmount))
                .note(orbit.app.I18n.t("Tested like this: the ability — on Convict and Century Falcon, the leech — on Century Falcon, leech craft for")
                        + orbit.app.I18n.t(" credits when fewer than 5, one at a time; sight (normal rockets hit without misses for a while) —")
                        + orbit.app.I18n.t(" is pressed when ready, sight crafting is off. Pressed when ready and the target is under fire."))
                .section(orbit.app.I18n.t("Mines"))
                .row("", Form.inline(mines, minesNpcs, new JLabel(orbit.app.I18n.t("mine")), mineItem));
        entry.addActionListener(e -> jumpUridium.setEnabled(entry.getSelectedIndex() == 1));
        view = new TwoLevel(top, fine).view();
    }

    @Override
    public Group group() {
        return Group.MODULE;
    }

    @Override
    public java.util.Set<BotConfig.Module> modules() {
        return java.util.Set.of(BotConfig.Module.LOW);
    }

    @Override
    public String title() {
        return "LoW";
    }

    @Override
    public JComponent view() {
        return view;
    }

    private static JCheckBox[] boxes() {
        JCheckBox[] out = new JCheckBox[NPCS.length];
        for (int i = 0; i < NPCS.length; i++) {
            out[i] = new JCheckBox(NPCS[i]);
        }
        return out;
    }

    private static void tick(JCheckBox[] boxes, JsonNode list, java.util.Set<String> def) {
        java.util.Set<String> on = new java.util.HashSet<>(def);
        if (list.isArray()) {
            on.clear();
            list.forEach(x -> on.add(x.asText().toLowerCase(java.util.Locale.ROOT)));
        }
        for (JCheckBox box : boxes) {
            box.setSelected(on.contains(box.getText().toLowerCase(java.util.Locale.ROOT)));
        }
    }

    private static void put(ObjectNode s, String key, JCheckBox[] boxes) {
        ArrayNode a = s.putArray(key);
        for (JCheckBox box : boxes) {
            if (box.isSelected()) {
                a.add(box.getText());
            }
        }
    }

    private static boolean b(JsonNode n, String k, boolean d) {
        return n.path(k).isBoolean() ? n.path(k).asBoolean() : d;
    }

    private static int index(String[] keys, String v, int def) {
        for (int i = 0; i < keys.length; i++) {
            if (keys[i].equalsIgnoreCase(v)) {
                return i;
            }
        }
        return def;
    }

    @Override
    public void load(BotConfig c) {
        ObjectNode s = c.moduleSettings(KEY);
        java.util.Set<String> chosen = new java.util.LinkedHashSet<>();
        s.path("helpers").forEach(x -> chosen.add(x.asText()));
        java.util.List<String> all = AccountNames.all();
        for (String x : chosen) {
            if (all.stream().noneMatch(x::equalsIgnoreCase)) {
                all.add(x); // a helper not in the program (any more) stays listed, to be unticked
            }
        }
        helpers.removeAll();
        helperBoxes.clear();
        for (String a : all) {
            JCheckBox box = new JCheckBox(a, chosen.stream().anyMatch(a::equalsIgnoreCase));
            helperBoxes.add(box);
            helpers.add(box);
        }
        if (all.isEmpty()) {
            helpers.add(new JLabel(orbit.app.I18n.t("No accounts: add them in the accounts window")));
        }
        helpers.revalidate();
        between.setSelectedIndex(index(BETWEEN_KEYS, s.path("between").asText("base"), 0));
        mode.setSelectedIndex(index(MODE_KEYS, s.path("mode").asText("solo"), 0));
        entry.setSelectedIndex(index(ENTRY_KEYS, s.path("entry").asText("portal"), 0));
        Form.set(jumpUridium, s.path("jumpUridiumPerDay").asInt(0));
        jumpUridium.setEnabled(entry.getSelectedIndex() == 1);
        String ex = s.path("helpersExit").asText("radiation");
        exit.setSelectedIndex(index(EXIT_KEYS, "exit".equalsIgnoreCase(ex) ? "radiation" : ex, 0));
        Form.set(restMinutes, s.path("restMinutes").asInt(60));
        Form.set(minGroup, s.path("minGroup").asInt(3));
        Form.set(gatherMinutes, s.path("gatherMinutes").asInt(10));
        waitForAll.setSelected(b(s, "waitForAll", true));
        waitAtRelay.setSelectedIndex(Math.max(0, Math.min(4, s.path("waitAtRelay").asInt(0))));
        Form.set(leaveVagrants, s.path("leaveVagrants").asInt(3));
        falconTarget.setSelectedIndex(index(FALCON_TARGET_KEYS, s.path("falconTarget").asText("nearest"), 0));
        Form.set(chaseMax, s.path("chaseMax").asInt(1_500));
        followLeader.setSelected(b(s, "followLeaderTarget", true));
        Form.set(boxRadius, s.path("boxRadius").asInt(1_500));
        JsonNode l = s.path("lifeSaver");
        emp.setSelected(b(l, "emp", false));
        Form.set(empBelow, l.path("empBelow").asInt(45));
        ish.setSelected(b(l, "ish", false));
        Form.set(ishBelow, l.path("ishBelow").asInt(40));
        tick(abilityOn, s.path("abilityNpcs"), b(l, "ability", true) ? java.util.Set.of("convict", "century falcon")
                : java.util.Set.of("convict"));
        tick(leechOn, s.path("leechNpcs"), java.util.Set.of("century falcon"));
        precision.setSelected(b(s, "precisionTargeter", true));
        JsonNode cp = s.path("craftPrecision");
        craftPrecision.setSelected(b(cp, "on", false));
        precisionPay.setSelectedIndex(index(PAY_KEYS, cp.path("pay").asText("credits"), 0));
        Form.set(precisionBelow, cp.path("below").asInt(5));
        Form.set(precisionAmount, cp.path("amount").asInt(1));
        JsonNode cl = s.path("craftLeech");
        craftLeech.setSelected(b(cl, "on", true));
        leechPay.setSelectedIndex(index(PAY_KEYS, cl.path("pay").asText("credits"), 0));
        Form.set(leechBelow, cl.path("below").asInt(5));
        Form.set(leechAmount, cl.path("amount").asInt(1));
        JsonNode m = s.path("mines");
        mines.setSelected(b(m, "on", false));
        Form.set(minesNpcs, m.path("minNpcs").asInt(4));
        mineItem.setSelectedIndex(index(MINES, m.path("item").asText(MINES[0]), 0));
    }

    @Override
    public BotConfig apply(BotConfig c) {
        ObjectNode s = c.moduleSettings(KEY);
        ArrayNode a = s.putArray("helpers");
        for (JCheckBox box : helperBoxes) {
            if (box.isSelected()) {
                a.add(box.getText());
            }
        }
        s.put("between", BETWEEN_KEYS[between.getSelectedIndex()]);
        s.put("mode", MODE_KEYS[mode.getSelectedIndex()]);
        s.put("entry", ENTRY_KEYS[entry.getSelectedIndex()]);
        s.put("jumpUridiumPerDay", Form.intOf(jumpUridium));
        s.put("helpersExit", EXIT_KEYS[exit.getSelectedIndex()]);
        s.put("restMinutes", Form.intOf(restMinutes));
        s.put("minGroup", Form.intOf(minGroup));
        s.put("gatherMinutes", Form.intOf(gatherMinutes));
        s.put("waitForAll", waitForAll.isSelected());
        s.put("waitAtRelay", waitAtRelay.getSelectedIndex());
        s.put("leaveVagrants", Form.intOf(leaveVagrants));
        s.put("falconTarget", FALCON_TARGET_KEYS[falconTarget.getSelectedIndex()]);
        s.put("chaseMax", Form.intOf(chaseMax));
        s.put("followLeaderTarget", followLeader.isSelected());
        s.put("boxRadius", Form.intOf(boxRadius));
        ObjectNode l = s.putObject("lifeSaver");
        l.put("emp", emp.isSelected());
        l.put("empBelow", Form.intOf(empBelow));
        l.put("ish", ish.isSelected());
        l.put("ishBelow", Form.intOf(ishBelow));
        l.put("ability", abilityOn[NPCS.length - 1].isSelected());
        put(s, "abilityNpcs", abilityOn);
        put(s, "leechNpcs", leechOn);
        s.put("precisionTargeter", precision.isSelected());
        ObjectNode cp = s.putObject("craftPrecision");
        cp.put("on", craftPrecision.isSelected());
        cp.put("pay", PAY_KEYS[precisionPay.getSelectedIndex()]);
        cp.put("below", Form.intOf(precisionBelow));
        cp.put("amount", Form.intOf(precisionAmount));
        ObjectNode cl = s.putObject("craftLeech");
        cl.put("on", craftLeech.isSelected());
        cl.put("pay", PAY_KEYS[leechPay.getSelectedIndex()]);
        cl.put("below", Form.intOf(leechBelow));
        cl.put("amount", Form.intOf(leechAmount));
        ObjectNode m = s.putObject("mines");
        m.put("on", mines.isSelected());
        m.put("minNpcs", Form.intOf(minesNpcs));
        m.put("item", MINES[mineItem.getSelectedIndex()]);
        return c.withModuleSettings(KEY, s);
    }
}
