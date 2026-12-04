package orbit.app.gui.config;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JSpinner;
import orbit.config.BotConfig;

/**
 * Mimesis (docs/MIMESIS.md): the escort as the reference bot's the reference plugin plays it, the reference bot's automation round it — what
 * between the runs, when to fly to the entry, after the freighter, EMAA-20 and its craft, the abilities, the pet's HP
 * Link. Writes {@code modules.mimesis}.
 */
final class MimesisSection implements Section {

    static final String KEY = "mimesis";
    /** Translated anew after a change of the window's language; the same object within one language. */
    static String[] BETWEEN() {
        return orbit.world.I18n.cached("orbit/app/gui/config/MimesisSection.java#BETWEEN", () -> new String[] {orbit.app.I18n.t("Farm keys on the working map"), orbit.app.I18n.t("Wait on x-1 at the entry"),
        orbit.app.I18n.t("Log out until the next freighter")});
    }
    static final String[] BETWEEN_KEYS = {"farm", "wait", "logout"};

    private final JComboBox<String> between = new JComboBox<>(BETWEEN());
    private final JSpinner startTravel = Form.number(0, 900, 30);
    private final JSpinner minKeys = Form.number(1, 100, 1);
    private final JSpinner stayHp = Form.number(0, 100, 5);
    private final JCheckBox ignoreNpc = new JCheckBox(orbit.app.I18n.t("Do not attack NPCs after the freighter"));
    private final JCheckBox ignoreBoxes = new JCheckBox(orbit.app.I18n.t("Do not collect boxes after the freighter"));
    private final JCheckBox emaa = new JCheckBox(orbit.app.I18n.t("EMAA-20 on Mimesis (×7 damage), while available"));
    /** Translated anew after a change of the window's language; the same object within one language. */
    static String[] EMAA_MODES() {
        return orbit.world.I18n.cached("orbit/app/gui/config/MimesisSection.java#EMAA_MODES", () -> new String[] {orbit.app.I18n.t("only at heavy ones"), orbit.app.I18n.t("over all Mimesis runs")});
    }
    private final JComboBox<String> emaaMode = new JComboBox<>(EMAA_MODES());
    private final JSpinner emaaMin = Form.number(0, 1_000_000, 500);
    private final JCheckBox craft = new JCheckBox(orbit.app.I18n.t("Craft EMAA-20 from Byte Remnant (10 000 for 1 500 Byte and 15 000 uridium)"));
    private final JSpinner craftBelow = Form.number(1, 1_000_000, 1_000);
    private final JCheckBox emp = new JCheckBox(orbit.app.I18n.t("EMP-01 when HP below, %"));
    private final JSpinner empBelow = Form.number(0, 100, 5);
    private final JCheckBox ish = new JCheckBox(orbit.app.I18n.t("ISH-01 when HP below, %"));
    private final JSpinner ishBelow = Form.number(0, 100, 5);
    private final JCheckBox leech = new JCheckBox(orbit.app.I18n.t("Energy Leech when HP below, %"));
    private final JSpinner leechBelow = Form.number(0, 100, 5);
    private final JCheckBox solace = new JCheckBox(orbit.app.I18n.t("Solace heal when HP below, %"));
    private final JSpinner solaceBelow = Form.number(0, 100, 5);
    private final JCheckBox ability = new JCheckBox(orbit.app.I18n.t("Combat ability (Solaris+ etc.) when NPCs nearby at least"));
    private final JSpinner abilityNpc = Form.number(1, 30, 1);
    private final JCheckBox hpLink = new JCheckBox(orbit.app.I18n.t("PET in HP Link when ship HP below, %"));
    private final JSpinner hpLinkHero = Form.number(0, 100, 5);
    private final JSpinner hpLinkPet = Form.number(0, 100, 5);
    private final JComponent view;

    MimesisSection() {
        Form top = new Form()
                .section(orbit.app.I18n.t("Mimesis — EM Freighter escort"))
                .note(orbit.app.I18n.t("Works with the «Mimesis» module (chosen in the header). The bot circles the freighter at 350–900, hits NPC")
                        + orbit.app.I18n.t(" no farther than 2 000 from it (first those hitting the freighter), boxes — no farther than 2 500; the freighter delivered")
                        + orbit.app.I18n.t(" and nothing around — exit through the portal. Every hour the entrance is open for 5 minutes, an Escort Key is needed.")
                        + orbit.app.I18n.t(" Set revive to «on the spot»: from the base you won't be let back onto the escort map."))
                .row(orbit.app.I18n.t("Between trips"), between)
                .row(orbit.app.I18n.t("Go when there are at least this many keys"), minKeys)
                .row("", Form.inline(emaa, new JLabel(orbit.app.I18n.t("at least")), emaaMin))
                .row("", Form.inline(craft, new JLabel(orbit.app.I18n.t("keep at least")), craftBelow));
        Form fine = new Form()
                .section(orbit.app.I18n.t("Run"))
                .row(orbit.app.I18n.t("Fly to the entry on x-1, s before"), startTravel)
                .section(orbit.app.I18n.t("After the freighter"))
                .row(orbit.app.I18n.t("Leave at once if HP below, %"), stayHp)
                .row("", ignoreNpc)
                .row("", ignoreBoxes)
                .section(orbit.app.I18n.t("Ammo"))
                .row(orbit.app.I18n.t("EMAA-20 — at whom"), emaaMode)
                .note(orbit.app.I18n.t("Heavy: Terror, Reflector, Cloning, Medic, Inspirit, Hardy, Obscured, Mirror, Marker, Piercing,")
                        + orbit.app.I18n.t(" Hounding, Sniper; the others get the config's ammo (tab «Attack»). No EMAA-20 or fewer than the threshold —")
                        + orbit.app.I18n.t(" hits with the config's ammo."))
                .section(orbit.app.I18n.t("Abilities during the run"))
                .row("", Form.inline(emp, empBelow))
                .row("", Form.inline(ish, ishBelow))
                .row("", Form.inline(leech, leechBelow))
                .row("", Form.inline(solace, solaceBelow))
                .row("", Form.inline(ability, abilityNpc))
                .row("", Form.inline(hpLink, hpLinkHero, new JLabel(orbit.app.I18n.t("Pet HP not below, %")), hpLinkPet))
                .note(orbit.app.I18n.t("EMP-01 and ISH-01 spending limits — in the «Attack» tab. The ability — only when the game shows")
                        + orbit.app.I18n.t(" it when ready."));
        view = new TwoLevel(top, fine).view();
    }

    @Override
    public Group group() {
        return Group.MODULE;
    }

    @Override
    public java.util.Set<BotConfig.Module> modules() {
        return java.util.Set.of(BotConfig.Module.MIMESIS);
    }

    @Override
    public String title() {
        return orbit.app.I18n.t("Mimesis");
    }

    @Override
    public JComponent view() {
        return view;
    }

    private static boolean b(JsonNode n, String k, boolean d) {
        return n.path(k).isBoolean() ? n.path(k).asBoolean() : d;
    }

    @Override
    public void load(BotConfig c) {
        ObjectNode s = c.moduleSettings(KEY);
        String bt = s.path("between").asText("farm");
        between.setSelectedIndex("wait".equals(bt) ? 1 : "logout".equals(bt) ? 2 : 0);
        Form.set(startTravel, s.path("startTravelSeconds").asInt(180));
        Form.set(minKeys, s.path("minKeys").asInt(1));
        JsonNode a = s.path("after");
        Form.set(stayHp, a.path("stayHp").asInt(80));
        ignoreNpc.setSelected(b(a, "ignoreNpc", false));
        ignoreBoxes.setSelected(b(a, "ignoreBoxes", false));
        emaa.setSelected(b(s.path("emaa"), "on", true));
        Form.set(emaaMin, s.path("emaa").path("min").asInt(1_000));
        emaaMode.setSelectedIndex("all".equalsIgnoreCase(s.path("emaa").path("mode").asText("heavy")) ? 1 : 0);
        craft.setSelected(b(s.path("craftEmaa"), "on", false));
        Form.set(craftBelow, s.path("craftEmaa").path("below").asInt(10_000));
        emp.setSelected(b(s.path("emp"), "on", true));
        Form.set(empBelow, s.path("emp").path("below").asInt(50));
        ish.setSelected(b(s.path("ish"), "on", true));
        Form.set(ishBelow, s.path("ish").path("below").asInt(45));
        leech.setSelected(b(s.path("leech"), "on", true));
        Form.set(leechBelow, s.path("leech").path("below").asInt(30));
        solace.setSelected(b(s.path("solace"), "on", true));
        Form.set(solaceBelow, s.path("solace").path("below").asInt(60));
        ability.setSelected(b(s.path("ability"), "on", true));
        Form.set(abilityNpc, s.path("ability").path("minNpc").asInt(5));
        hpLink.setSelected(b(s.path("hpLink"), "on", true));
        Form.set(hpLinkHero, s.path("hpLink").path("heroBelow").asInt(70));
        Form.set(hpLinkPet, s.path("hpLink").path("petMin").asInt(70));
    }

    @Override
    public BotConfig apply(BotConfig c) {
        if (c.module() != BotConfig.Module.MIMESIS && !c.modules().containsKey(KEY)) {
            return c; // a config of another module keeps no Mimesis section
        }
        ObjectNode s = c.moduleSettings(KEY);
        s.put("between", BETWEEN_KEYS[Math.max(0, between.getSelectedIndex())]);
        s.put("startTravelSeconds", Form.intOf(startTravel));
        s.put("minKeys", Form.intOf(minKeys));
        ObjectNode a = s.putObject("after");
        a.put("stayHp", Form.intOf(stayHp));
        a.put("ignoreNpc", ignoreNpc.isSelected());
        a.put("ignoreBoxes", ignoreBoxes.isSelected());
        ObjectNode e = s.putObject("emaa");
        e.put("on", emaa.isSelected());
        e.put("min", Form.intOf(emaaMin));
        e.put("mode", emaaMode.getSelectedIndex() == 1 ? "all" : "heavy");
        ObjectNode cr = s.putObject("craftEmaa");
        cr.put("on", craft.isSelected());
        cr.put("below", Form.intOf(craftBelow));
        below(s, "emp", emp, empBelow);
        below(s, "ish", ish, ishBelow);
        below(s, "leech", leech, leechBelow);
        below(s, "solace", solace, solaceBelow);
        ObjectNode ab = s.putObject("ability");
        ab.put("on", ability.isSelected());
        ab.put("minNpc", Form.intOf(abilityNpc));
        ObjectNode l = s.putObject("hpLink");
        l.put("on", hpLink.isSelected());
        l.put("heroBelow", Form.intOf(hpLinkHero));
        l.put("petMin", Form.intOf(hpLinkPet));
        return c.withModuleSettings(KEY, s);
    }

    private static void below(ObjectNode s, String key, JCheckBox on, JSpinner v) {
        ObjectNode n = s.putObject(key);
        n.put("on", on.isSelected());
        n.put("below", Form.intOf(v));
    }
}
