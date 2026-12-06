package orbit.app.gui.config;

import com.fasterxml.jackson.databind.node.ObjectNode;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.ButtonGroup;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JRadioButton;
import orbit.config.BotConfig;

/**
 * The Season and quests section (how to make quests work was not clear): one selector
 * for how this config deals with quests — off, alongside the module ({@code modules.quests.alongside}: the passes'
 * rewards, crafting for "collect built recipes", cargo boxes), or as the main module (Quests: the selector switches the
 * header's module) — and the passes' switches ({@code season}, {@code seasonReroll}, {@code battlepass}, {@code trek},
 * {@code diminishing}, {@code craft}; on by default). Shown with every module.
 */
final class SeasonSection implements Section {

    private static final String KEY = BotConfig.Module.QUESTS.key();

    private final GeneralSection general;
    private final JRadioButton off = new JRadioButton(orbit.app.I18n.t("Off"));
    private final JRadioButton along = new JRadioButton(orbit.app.I18n.t("Alongside — the module works as usual"));
    private final JRadioButton main = new JRadioButton(orbit.app.I18n.t("Main module: the bot takes and completes quests itself"));
    /** The passes' free buttons: setting key → checkbox (on by default). */
    private final Map<String, JCheckBox> passes = new LinkedHashMap<>();
    private final JComponent view;
    /** Alongside as last chosen, kept while the module is Quests (that module does it all itself). */
    private boolean alongWanted;
    /** The module before the main-module choice switched it to Quests, to switch back to. */
    private BotConfig.Module before = BotConfig.Module.KILL_COLLECT;
    private boolean syncing;

    SeasonSection(GeneralSection general) {
        this.general = general;
        ButtonGroup g = new ButtonGroup();
        g.add(off);
        g.add(along);
        g.add(main);
        Form f = new Form().section(orbit.app.I18n.t("Quests in this config"));
        f.row("", off);
        f.row("", along);
        f.note(orbit.app.I18n.t("The module in the header stays the main one, the bot does not fly to the quest giver or other maps for quests. Along the way:")
                + orbit.app.I18n.t(" collects pass rewards (checkboxes below), crafts for «collect crafted», and «Kill and collect»,")
                + orbit.app.I18n.t(" «Kill NPC» and Mimesis farming between escorts pick up cargo boxes (and event ones: Candy, Turkey,")
                + orbit.app.I18n.t(" Prosperous), while a cargo mission is active. The module's kills and boxes count by themselves. Season missions")
                + orbit.app.I18n.t(" are not rerolled, decaying quests are not accepted."));
        f.row("", main);
        f.note(orbit.app.I18n.t("The module in the header switches to «Quests»: the bot flies to the quest giver, takes quests and does them by")
                + orbit.app.I18n.t(" condition — which to take and what to do, in the «Quests» section of the «Module» group."));
        f.section(orbit.app.I18n.t("Passes and events"));
        passes.put("season", new JCheckBox(orbit.app.I18n.t("Season Pass: claim level rewards (gold ones if the pass is bought)")));
        passes.put("seasonReroll", new JCheckBox(orbit.app.I18n.t("Season Pass: reroll missions the bot cannot do for free")));
        passes.put("battlepass", new JCheckBox(orbit.app.I18n.t("Battle Pass: collect rewards (if the pass is bought)")));
        passes.put("trek", new JCheckBox(orbit.app.I18n.t("Galaxy Trek: collect sector rewards")));
        passes.put("trekDailies", new JCheckBox(orbit.app.I18n.t("Galaxy Trek: do the daily missions (mines, Permits, cargo boxes) beside any module")));
        passes.put("trekSearch", new JCheckBox(orbit.app.I18n.t("Galaxy Trek: spend the FTL keys on searches (with the daily missions on)")));
        passes.put("diminishing", new JCheckBox(orbit.app.I18n.t("Accept time-limited quests the bot can do")));
        passes.put("craft", new JCheckBox(orbit.app.I18n.t("Craft for «collect crafted»: Precision Targeter (credits), RSB-75 BL,")
                + " Seprom BL"));
        passes.values().forEach(b -> f.row("", b));
        f.note(orbit.app.I18n.t("Work in «Alongside» and «Main module» modes; in the «Mimesis» module rewards are always collected.")
                + orbit.app.I18n.t(" Rerolls and decaying quests — only in «Main module». Never on its own: buying levels and rerolling")
                + orbit.app.I18n.t(" for uridium, Battle Pass key exchange. Missions «complete N")
                + orbit.app.I18n.t(" season missions» and «complete N tasks» are not rerolled — they grow by themselves. Crafting: the first recipe")
                + orbit.app.I18n.t(" from the list that resources suffice for (uridium is spent too: RSB-75 BL — 4 000 per batch,")
                + " Seprom BL — 10 000).");
        view = f.build(true);
        main.addActionListener(e -> {
            if (!syncing && general.selectedModule() != BotConfig.Module.QUESTS) {
                before = general.selectedModule();
                general.selectModule(BotConfig.Module.QUESTS);
            }
        });
        java.awt.event.ActionListener leaveQuests = e -> {
            alongWanted = along.isSelected();
            if (!syncing && general.selectedModule() == BotConfig.Module.QUESTS) {
                general.selectModule(before == BotConfig.Module.QUESTS ? BotConfig.Module.KILL_COLLECT : before);
            }
        };
        off.addActionListener(leaveQuests);
        along.addActionListener(leaveQuests);
        general.moduleBox().addActionListener(e -> sync());
    }

    /** The selector as the header's module says: Quests — the main module; else as last chosen. */
    private void sync() {
        syncing = true;
        try {
            if (general.selectedModule() == BotConfig.Module.QUESTS) {
                main.setSelected(true);
            } else {
                before = general.selectedModule();
                (alongWanted ? along : off).setSelected(true);
            }
        } finally {
            syncing = false;
        }
    }

    @Override
    public Group group() {
        return Group.EXTRA;
    }

    @Override
    public Boolean on() {
        return !off.isSelected();
    }

    @Override
    public String title() {
        return orbit.app.I18n.t("Season and quests");
    }

    @Override
    public JComponent view() {
        return view;
    }

    @Override
    public void load(BotConfig c) {
        ObjectNode m = c.moduleSettings(KEY);
        alongWanted = m.path("alongside").asBoolean(false);
        passes.forEach((k, b) -> b.setSelected(m.path(k).asBoolean(!"trekDailies".equals(k)))); // the missions off by default
        if (c.module() != BotConfig.Module.QUESTS) {
            before = c.module();
        }
        sync();
    }

    @Override
    public BotConfig apply(BotConfig c) {
        ObjectNode m = c.moduleSettings(KEY);
        boolean untouched = !c.modules().containsKey(KEY);
        boolean alongside = along.isSelected() || main.isSelected() && alongWanted;
        if (alongside) {
            m.put("alongside", true);
        } else {
            m.remove("alongside");
        }
        passes.forEach((k, b) -> {
            boolean byDefault = !"trekDailies".equals(k); // the passes are on by default, the Galaxy Trek missions off
            if (b.isSelected() == byDefault) {
                m.remove(k);
            } else {
                m.put(k, b.isSelected());
            }
        });
        if (untouched && m.isEmpty()) {
            return c; // nothing set for a config that never had the section
        }
        return c.withModuleSettings(KEY, m);
    }
}
