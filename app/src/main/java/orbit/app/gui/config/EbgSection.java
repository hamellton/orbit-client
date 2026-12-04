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
 * the map, the wave to stop on, the CPU craft and what then; under «Fine settings» (closed at first) the CPU stock, the
 * lasers enriched before a run, the Uber Kristallons, the boosters and the abilities. Writes {@code modules.gate.eternal}
 * and the gate list, the keys as before.
 */
final class EbgSection implements Section {

    static final String KEY = GateSection.KEY;
    /** Translated anew after a change of the window's language; the same object within one language. */
    static String[] MAPS() {
        return orbit.world.I18n.cached("orbit/app/gui/config/EbgSection.java#MAPS", () -> new String[] {orbit.app.I18n.t("Own company"), "1-BL", "2-BL", "3-BL"});
    }
    /** Translated anew after a change of the window's language; the same object within one language. */
    static String[] OUT() {
        return orbit.world.I18n.cached("orbit/app/gui/config/EbgSection.java#OUT", () -> new String[] {orbit.app.I18n.t("Fly to base and log out"), orbit.app.I18n.t("Wait in place")});
    }
    /** Translated anew after a change of the window's language; the same object within one language. */
    static String[] BRAKE() {
        return orbit.world.I18n.cached("orbit/app/gui/config/EbgSection.java#BRAKE", () -> new String[] {orbit.app.I18n.t("Suicide at NPC (fast, next run right away)"), orbit.app.I18n.t("Leave home through the portal")});
    }
    static final List<String> BOOSTERS = List.of("DAMAGE", "DAMAGE_LASER", "HITCHANCE_LASER", "HITPOINTS",
            "ABILITY_COOLDOWN_TIME", "DAMAGE_ROCKETS", "SHIELD", "SPEED");
    /** Translated anew after a change of the window's language; the same object within one language. */
    static String[] BOOSTERS_RU() {
        return orbit.world.I18n.cached("orbit/app/gui/config/EbgSection.java#BOOSTERS_RU", () -> new String[] {orbit.app.I18n.t("Damage"), orbit.app.I18n.t("Laser damage"), orbit.app.I18n.t("Laser accuracy"), orbit.app.I18n.t("Hull (HP)"), orbit.app.I18n.t("Cooldown"),
        orbit.app.I18n.t("Rocket damage"), orbit.app.I18n.t("Shield"), orbit.app.I18n.t("Speed")});
    }
    static final int[] BOOSTERS_DEFAULT = {0, 0, 0, 1, 1, 1, 2, 2};
    static final String HARD_NPCS = "uberkristallon, strokelight barrage, uberprotegit";

    private final JCheckBox on = new JCheckBox(orbit.app.I18n.t("Run the Eternal Gate (EBG)"));
    private final JSpinner runs = Form.number(0, 10_000, 1);
    private final JComboBox<String> map = new JComboBox<>(MAPS());
    private final JCheckBox craft = new JCheckBox(orbit.app.I18n.t("Craft CPUs when they run out (while resources last)"));
    private final JSpinner craftKeep = Form.number(1, 50, 1);
    private final JComboBox<String> whenOut = new JComboBox<>(OUT());
    private final JSpinner lasersMin = Form.number(0, 100_000_000, 10_000);
    private final JSpinner lasersWait = Form.number(1, 240, 5);
    private final JCheckBox lasersGo = new JCheckBox(orbit.app.I18n.t("If not enriched within this time, go anyway"));
    private final JSpinner brakeWave = Form.number(0, 999, 1);
    private final JComboBox<String> brakeAction = new JComboBox<>(BRAKE());
    private final JCheckBox split = new JCheckBox(orbit.app.I18n.t("Split the two Uber Kristallon into different corners (wave 47 of each cycle)"));
    private final JCheckBox boostAuto = new JCheckBox(orbit.app.I18n.t("Choose boosters between waves myself"));
    private final JSpinner[] boostPrio = new JSpinner[BOOSTERS.size()];
    private final JCheckBox ish = new JCheckBox(orbit.app.I18n.t("ISH-01 (shield) on heavy NPC"));
    private final JTextField ishNpcs = new JTextField(30);
    private final JCheckBox emp = new JCheckBox(orbit.app.I18n.t("EMP-01 on heavy NPC"));
    private final JTextField empNpcs = new JTextField(30);
    private final JCheckBox ability = new JCheckBox(orbit.app.I18n.t("Ship ability (Orcus etc.) on heavy NPC"));
    private final JTextField abilityNpcs = new JTextField(30);
    private final JCheckBox leech = new JCheckBox(orbit.app.I18n.t("Energy Leech"));
    private final JSpinner leechWave = Form.number(1, 999, 1);
    private final JComponent view;

    private final javax.swing.JButton fineToggle = new javax.swing.JButton();
    private final JComponent fine;

    EbgSection() {
        craft.addActionListener(e -> craftKeep.setEnabled(craft.isSelected()));
        JComponent top = new Form()
                .section(orbit.app.I18n.t("Eternal Blacklight Gate"))
                .row("", on)
                .note(orbit.app.I18n.t("Works with the «Galaxy Gates» module (chosen in the header). On a BL map the bot uses the CPU,")
                        + orbit.app.I18n.t(" jumps into the portal and fights the waves. One life: died — the run is over, the next starts again from wave 1."))
                .row(orbit.app.I18n.t("Number of runs (0 — endless)"), runs)
                .row(orbit.app.I18n.t("BL map to enter"), map)
                .row(orbit.app.I18n.t("End the run at wave (0 — no)"), Form.inline(brakeWave, brakeAction))
                .row("", craft)
                .row(orbit.app.I18n.t("No CPU and nothing to craft it from"), whenOut)
                .row("", fineToggle)
                .build(false);
        Form f = new Form()
                .section("CPU")
                .row(orbit.app.I18n.t("Keep CPUs at least"), craftKeep)
                .section(orbit.app.I18n.t("Lasers before the run"))
                .row(orbit.app.I18n.t("Do not enter while laser ammo is below, shots (0 — do not check)"), lasersMin)
                .row(orbit.app.I18n.t("Wait for enrichment at most, min"), lasersWait)
                .row("", lasersGo)
                .note(orbit.app.I18n.t("Enrichment is done by the «Enrichment» tab. Only the threshold is here: the bot waits until the lasers reach the target, and")
                        + orbit.app.I18n.t(" only then flies to the portal."))
                .section(orbit.app.I18n.t("Combat"))
                .row("", split)
                .note(orbit.app.I18n.t("The bot attacks all NPCs except Abide I and Steadfast III on the boss wave: the wave won't end while its")
                        + orbit.app.I18n.t(" NPC. How to circle (chase, keep out of the corner, pull to the center) — tab «Gates»."))
                .section(orbit.app.I18n.t("Boosters (lower number = more important, 0–10)"))
                .row("", boostAuto);
        for (int i = 0; i < BOOSTERS.size(); i++) {
            boostPrio[i] = Form.number(0, 10, 1);
            f.row(BOOSTERS_RU()[i], boostPrio[i]);
        }
        f.section(orbit.app.I18n.t("Abilities (NPC names, comma-separated)"))
                .row("", Form.inline(ish, ishNpcs))
                .row("", Form.inline(emp, empNpcs))
                .row("", Form.inline(ability, abilityNpcs))
                .row("", Form.inline(leech, new JLabel(orbit.app.I18n.t("from wave")), leechWave))
                .note(orbit.app.I18n.t("HP threshold for ISH — on the «Attack» tab. Heavy ones by default: ") + HARD_NPCS + ".");
        brakeWave.setToolTipText(orbit.app.I18n.t("Waves keep getting stronger: the run ends at this wave"));
        brakeAction.setToolTipText(orbit.app.I18n.t("Suicide — the ship stops firing, flies to the NPC and waits to die (repair at base")
                + orbit.app.I18n.t(" free). Exit — between waves through the portal home"));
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
        fineToggle.setText((open ? "▾ " : "▸ ") + orbit.app.I18n.t("Fine settings — all parameters") + (open ? orbit.app.I18n.t(" (collapse)") : ""));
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
        return orbit.app.I18n.t("Eternal Gate");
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
        map.setSelectedItem("own".equalsIgnoreCase(m) ? MAPS()[0] : m);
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
