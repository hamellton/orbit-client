package orbit.app.gui.config;

import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JSpinner;
import orbit.config.BotConfig;
import orbit.config.ItemCatalog;

/** The Pet section (PET). */
final class PetSection implements Section {

    /**
     * The enemy locator's targets: every NPC of the game by name with its number («Cubikon (13)»), from the
     * client's own table; Cubikon first, the bot's usual target.
     */
    static String[] locatorTargets() {
        java.util.List<String> out = new java.util.ArrayList<>();
        java.util.List<orbit.world.maps.NpcCatalog.Npc> all = orbit.world.maps.NpcCatalog.bundled().all();
        all.stream().filter(n -> n.id() == BotConfig.Pet.CUBIKON_LOCATOR).forEach(n -> out.add(n.label()));
        all.stream().filter(n -> n.id() != BotConfig.Pet.CUBIKON_LOCATOR).forEach(n -> out.add(n.label()));
        return out.toArray(String[]::new);
    }

    private final JCheckBox enabled = new JCheckBox(orbit.app.I18n.t("Выпускать питомца"));
    private final ItemBox gear = new ItemBox(ItemCatalog.PET_GEARS, true);
    /** The locator's target: a button with the chosen NPC; a click opens the list with a search field. */
    private final javax.swing.JButton locator = new javax.swing.JButton();
    private final JCheckBox repair = new JCheckBox(orbit.app.I18n.t("Чинить уничтоженного"));
    private final JCheckBox buyFuel = new JCheckBox(orbit.app.I18n.t("Покупать топливо, когда кончилось"));
    private final JCheckBox combo = new JCheckBox(orbit.app.I18n.t("Комбо-ремонт при HP ниже"));
    private final JSpinner comboBelow = Form.percent();
    private final javax.swing.JCheckBox hpLink = new javax.swing.JCheckBox(orbit.app.I18n.t("HP Link в бою, когда HP корабля ниже"));
    private final JSpinner hpLinkBelow = Form.percent();
    private final JCheckBox kamikaze = new JCheckBox(orbit.app.I18n.t("Камикадзе, когда рядом враги"));
    private final JSpinner kamikazeNpcs = Form.number(0, 100, 1);
    private final JCheckBox kamikazeFlagged = new JCheckBox(orbit.app.I18n.t("NPC с флагом KAMIKAZE (список NPC)"));
    private final JSpinner kamikazeRadius = Form.number(100, 3_000, 50);
    private final JSpinner kamikazeEvery = Form.number(0, 120, 1);
    private final JComponent view;
    /** The config's NPC list, for the maps in the locator's list. */
    private java.util.Map<String, BotConfig.NpcRule> npcs = java.util.Map.of();

    PetSection() {
        locator.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        locator.setToolTipText(orbit.app.I18n.t("Кого ищет пеленгатор — откроется список с поиском"));
        locator.addActionListener(e -> {
            NpcPicker.Pick pick = NpcPicker.pick(locator, orbit.app.I18n.t("Цель пеленгатора"), java.util.List.of(locatorTargets()),
                    locator.getText().replaceFirst(" ▾$", ""), false, NpcPicker.byMap(npcs));
            String chosen = pick == null ? null : pick.item();
            if (chosen != null) {
                locator.setText(chosen + " ▾");
            }
        });
        enabled.addActionListener(e -> sync());
        gear.addActionListener(e -> sync());
        combo.addActionListener(e -> sync());
        kamikaze.addActionListener(e -> sync());
        kamikazeNpcs.setToolTipText(orbit.app.I18n.t("0 — не считать NPC; удобно во вратах"));
        buyFuel.setToolTipText(orbit.app.I18n.t("Клавиша игры «купить топливо»; цену игра берёт сама"));
        combo.setToolTipText(orbit.app.I18n.t("Сервер чинит, только если по кораблю ~11 с не стреляли; потом бот вернёт режим"));
        view = new Form()
                .section(orbit.app.I18n.t("Питомец"))
                .row("", enabled)
                .row(orbit.app.I18n.t("Режим"), gear)
                .row(orbit.app.I18n.t("Цель локатора"), locator)
                .row("", repair)
                .row("", buyFuel)
                .row("", Form.inline(combo, comboBelow, new javax.swing.JLabel("%")))
                .row("", Form.inline(hpLink, hpLinkBelow, new javax.swing.JLabel("%")))
                .note(orbit.app.I18n.t("HP Link: идущий не прерывается, на перезарядке не просится; сначала чинится питомец,")
                        + orbit.app.I18n.t(" если у него меньше 97,5 % HP. Галочка HP Link в строке NPC просит его и без порога."))
                .note(orbit.app.I18n.t("Комбо-ремонт — когда по кораблю ~11 с не стреляли."))
                .section(orbit.app.I18n.t("Камикадзе"))
                .row("", kamikaze)
                .row(orbit.app.I18n.t("NPC рядом, не меньше"), kamikazeNpcs)
                .row("", kamikazeFlagged)
                .row(orbit.app.I18n.t("Радиус вокруг питомца"), kamikazeRadius)
                .row(orbit.app.I18n.t("Не чаще раза в, мин"), kamikazeEvery)
                .note(orbit.app.I18n.t("Хватит одного условия. 0 мин — по кулдауну игры. Потом — основной режим; питомца бот чинит."))
                .build(true);
    }

    private void sync() {
        boolean on = enabled.isSelected();
        gear.setEnabled(on);
        locator.setEnabled(on && "ENEMY_LOCATOR".equals(gear.get()));
        repair.setEnabled(on);
        buyFuel.setEnabled(on);
        combo.setEnabled(on);
        comboBelow.setEnabled(on && combo.isSelected());
        kamikaze.setEnabled(on);
        boolean k = on && kamikaze.isSelected();
        kamikazeNpcs.setEnabled(k);
        kamikazeFlagged.setEnabled(k);
        kamikazeRadius.setEnabled(k);
        kamikazeEvery.setEnabled(k);
    }

    @Override
    public String title() {
        return orbit.app.I18n.t("Питомец");
    }

    @Override
    public JComponent view() {
        return view;
    }

    @Override
    public void load(BotConfig c) {
        npcs = c.npcs();
        BotConfig.Pet p = c.pet();
        enabled.setSelected(p.enabled());
        gear.set(p.gear());
        String name = orbit.world.maps.NpcCatalog.bundled().name(p.locatorTarget());
        String shown = (name != null ? name : "NPC") + " (" + p.locatorTarget() + ")";
        locator.setText(shown + " ▾");
        repair.setSelected(!p.noRepair());
        buyFuel.setSelected(p.buyFuel());
        hpLink.setSelected(p.hpLinkShare() > 0);
        Form.setFraction(hpLinkBelow, p.hpLinkShare() > 0 ? p.hpLinkShare() : BotConfig.Pet.DEFAULT_HP_LINK_BELOW);
        combo.setSelected(p.comboRepairBelow() > 0);
        Form.setFraction(comboBelow, p.comboRepairBelow() > 0 ? p.comboRepairBelow() : 0.5);
        BotConfig.Kamikaze k = p.kamikaze();
        kamikaze.setSelected(k.enabled());
        Form.set(kamikazeNpcs, k.minNpcs());
        kamikazeFlagged.setSelected(k.flagged());
        Form.set(kamikazeRadius, k.radius());
        Form.set(kamikazeEvery, k.everyMinutes());
        sync();
    }

    @Override
    public BotConfig apply(BotConfig c) {
        String text = locator.getText().replaceFirst(" ▾$", "");
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("\\((\\d+)\\)$").matcher(text);
        if (!m.find()) {
            throw new IllegalArgumentException(orbit.app.I18n.t("Питомец: выберите цель пеленгатора из списка"));
        }
        BotConfig.Kamikaze k = new BotConfig.Kamikaze(kamikaze.isSelected(), Form.intOf(kamikazeNpcs),
                kamikazeFlagged.isSelected(), Form.intOf(kamikazeRadius), Form.intOf(kamikazeEvery));
        if (k.enabled() && k.minNpcs() == 0 && !k.flagged()) {
            throw new IllegalArgumentException(orbit.app.I18n.t("Питомец: для камикадзе задайте число NPC или флаг KAMIKAZE"));
        }
        return c.withPet(new BotConfig.Pet(enabled.isSelected(), gear.get(), Integer.parseInt(m.group(1)),
                !repair.isSelected(), combo.isSelected() ? Form.fraction(comboBelow) : 0, k, buyFuel.isSelected(),
                linkShare(c)));
    }

    /** The HP Link share set; an older config's unset one stays unset while it is the default. */
    private Double linkShare(BotConfig c) {
        double v = hpLink.isSelected() ? Form.fraction(hpLinkBelow) : 0.0;
        return c.pet().hpLinkBelow() == null && Math.abs(v - BotConfig.Pet.DEFAULT_HP_LINK_BELOW) < 1e-6 ? null : v;
    }
}
