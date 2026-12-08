package orbit.app.gui.config;

import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JSpinner;
import orbit.config.BotConfig;

/** The Safety section: repair thresholds, healing, deaths; simple on top, the rest under «Fine settings». */
final class SafetySection implements Section {

    private static final String[] REVIVE = {"BASE", "PORTAL", "SPOT"};
    /** Translated anew after a change of the window's language; the same object within one language. */
    private static String[] REVIVE_NAMES() {
        return orbit.world.I18n.cached("orbit/app/gui/config/SafetySection.java#REVIVE_NAMES", () -> new String[] {orbit.app.I18n.t("At base"), orbit.app.I18n.t("At the portal"), orbit.app.I18n.t("In place")});
    }

    private final JSpinner repairMin = Form.percent();
    private final JSpinner repairMax = Form.percent();
    private final JSpinner repairNoNpc = Form.percent();
    private final JSpinner repairShield = Form.percent();
    private final GeneralSection.ModeRow repairMode = new GeneralSection.ModeRow();
    private final Threshold healHp = new Threshold(orbit.app.I18n.t("Heal when HP below"));
    private final Threshold healShield = new Threshold(orbit.app.I18n.t("Shield (Aegis, Hammerclaw) when shield below"));
    private final Threshold healPod = new Threshold(orbit.app.I18n.t("Repair capsule (Aegis, Hammerclaw) when HP below"));
    private final Threshold escape = new Threshold(orbit.app.I18n.t("Under fire at a portal, jump when HP below"));
    private final JCheckBox oneWay = new JCheckBox(orbit.app.I18n.t("Also jump into one-way portals (5-2 → 5-3, 5-3 → 4-4)"));
    private final JSpinner maxDeaths = Form.number(0, 100_000, 1);
    private final JSpinner maxDeathsPerPlayer = Form.number(0, 1_000, 1);
    private final JSpinner honorBreak = Form.number(0, 600, 5);
    private final JComboBox<String> revive = new JComboBox<>(REVIVE_NAMES());
    private final JSpinner paidRevives = Form.number(0, 50, 1);
    private final JSpinner paidMinutes = Form.number(1, 120, 1);
    private final JSpinner waitBefore = Form.number(0, 3600, 5);
    private final JSpinner waitAfter = Form.number(0, 3600, 5);
    private static final BotConfig.FleeMode[] FLEE_MODES = BotConfig.FleeMode.values();
    private final JComboBox<String> fleeMode = new JComboBox<>(new String[] {orbit.app.I18n.t("Do not flee"), orbit.app.I18n.t("From attackers only"),
            orbit.app.I18n.t("From all enemies nearby"), orbit.app.I18n.t("From the list only")});
    private final javax.swing.JTextArea fleePlayers = new javax.swing.JTextArea(3, 40);
    private final javax.swing.JTextArea fleeNever = new javax.swing.JTextArea(3, 40);
    private final JSpinner fleeSight = Form.number(300, 10_000, 100);
    private final JSpinner fleeRemember = Form.number(5, 3_600, 5);
    private final JCheckBox fleeJump = new JCheckBox(orbit.app.I18n.t("Jump if chased or attacked at the portal"));
    private final JSpinner fleeWait = Form.number(0, 3_600, 10);
    private final JCheckBox avoid = new JCheckBox(orbit.app.I18n.t("Keep away from those who shot or killed (this session), farther than"));
    private final JSpinner avoidRadius = Form.number(500, 10_000, 100);
    private final JCheckBox offendersBackOff = new JCheckBox(orbit.app.I18n.t("Offenders: back out straight away from him and go straight back to work"));
    private final JCheckBox offendersThrough = new JCheckBox(orbit.app.I18n.t("Offenders: fly to the targets through their circles"));
    private final JCheckBox offendersInSight = new JCheckBox(orbit.app.I18n.t("Offenders: only those in sight, where they are now"));
    /** The flee settings as loaded: switches never set stay out of the file. */
    private BotConfig.Flee loadedFlee;
    private final JCheckBox stations = new JCheckBox(orbit.app.I18n.t("Stay away from other clans' stations by"));
    private final JSpinner stationRadius = Form.number(500, 5_000, 100);
    private final TwoLevel levels;
    private final JComponent view;

    SafetySection() {
        maxDeathsPerPlayer.setToolTipText(orbit.app.I18n.t("How many times one player may destroy the ship per launch, then the bot ")
                + orbit.app.I18n.t("stops; 0 — no limit"));
        honorBreak.setToolTipText(orbit.app.I18n.t("The game reported minus honor for a kill — the bot leaves the game for this many minutes, then")
                + orbit.app.I18n.t(" logs in again; 0 — don't log out"));
        stations.addActionListener(e -> stationRadius.setEnabled(stations.isSelected()));
        offendersBackOff.setToolTipText(orbit.app.gui.Theme.wrapped(orbit.app.I18n.t("Needs «Keep away from those who shot or killed» (Safety). In an offender's circle: straight away from him (along the map's edge when that way runs into it), and out of it straight back to work — as at the behemoth's wait point. Off — the nearest point beyond all circles, as before."), 420));
        offendersThrough.setToolTipText(orbit.app.gui.Theme.wrapped(orbit.app.I18n.t("Targets in an offender's circle are taken and flown to straight through it; while a target is fought the ship stays in it. Repair and fleeing stay as set; other companies' stations are still kept off. Off — as before."), 420));
        offendersInSight.setToolTipText(orbit.app.gui.Theme.wrapped(orbit.app.I18n.t("As at the behemoth's wait point: only the offenders the ship sees now count, by where they are now; one who flew out of sight leaves no circle behind. Off — his circle stays 20 s where he was seen last, as before."), 420));
        Form top = new Form()
                .row(orbit.app.I18n.t("Repair when HP below, %"), repairMin)
                .row(orbit.app.I18n.t("Repair to HP, %"), repairMax)
                .row(orbit.app.I18n.t("Revive"), revive)
                .row(orbit.app.I18n.t("Stop after deaths (0 — no limit)"), maxDeaths)
                .row(orbit.app.I18n.t("Flee from"), fleeMode);
        Form fine = new Form()
                .section(orbit.app.I18n.t("Repair"))
                .row(orbit.app.I18n.t("No targets: go repair when HP below, %"), repairNoNpc)
                .row(orbit.app.I18n.t("Wait for shield up to, %"), repairShield)
                .row(orbit.app.I18n.t("Config when repairing"), repairMode.view())
                .row("", escape.view())
                .row("", oneWay)
                .note(orbit.app.I18n.t("Unticked, the bot does not jump there (even when fleeing): it repairs at the portal and returns only the long way round through all maps."))
                .section(orbit.app.I18n.t("Heal on the move"))
                .row("", healHp.view())
                .row("", healShield.view())
                .row("", healPod.view())
                .note(orbit.app.I18n.t("Uses what the ship has; out of combat, the repair bot too."))
                .section(orbit.app.I18n.t("Fleeing from players"))
                .row(orbit.app.I18n.t("List"), PlayerPicker.withButton(fleePlayers))
                .row(orbit.app.I18n.t("Do not flee from"), PlayerPicker.withButton(fleeNever))
                .note(orbit.app.I18n.t("Nick or [TAG], one per line or comma-separated. Group and allies are not enemies."))
                .row(orbit.app.I18n.t("«Nearby»: closer than"), fleeSight)
                .row(orbit.app.I18n.t("Remember player, s"), fleeRemember)
                .row("", fleeJump)
                .row(orbit.app.I18n.t("Wait after jump, s"), fleeWait)
                .note(orbit.app.I18n.t("Flies to whichever portal it reaches first, then comes back."))
                .row("", Form.inline(avoid, avoidRadius))
                .note(orbit.app.I18n.t("Does not flee to a portal: keeps working, but on the other side of the map. Works even with «Do not flee».")
                        + orbit.app.I18n.t(" Off — hits its own target and only circles away from the others."))
                .row("", offendersBackOff)
                .row("", offendersThrough)
                .row("", offendersInSight)
                .note(orbit.app.I18n.t("These three work in every module with the keeping away above; unticked — as before."))
                .row("", Form.inline(stations, stationRadius))
                .note(orbit.app.I18n.t("Other companies' stations fire (Blacklight): does not take targets and boxes under them, flies around."))
                .section(orbit.app.I18n.t("Death"))
                .row(orbit.app.I18n.t("…of them from one player (0 — no limit)"), maxDeathsPerPlayer)
                .row(orbit.app.I18n.t("Minus honor — break, min (0 — no)"), honorBreak)
                .note(orbit.app.I18n.t("Revive at any cost; if funds run short, at the base."))
                .row(orbit.app.I18n.t("Paid in a row, times"), paidRevives)
                .row(orbit.app.I18n.t("«In a row»: killed within, min"), paidMinutes)
                .note(orbit.app.I18n.t("Then once at base, the count restarts. 0 — no limit."))
                .row(orbit.app.I18n.t("Wait before revive, s"), waitBefore)
                .row(orbit.app.I18n.t("Wait after revive, s"), waitAfter);
        levels = new TwoLevel(top, fine);
        view = levels.view();
    }

    @Override
    public String title() {
        return orbit.app.I18n.t("Safety");
    }

    @Override
    public JComponent view() {
        return view;
    }

    @Override
    public void load(BotConfig c) {
        BotConfig.Safety s = c.safety();
        Form.setFraction(repairMin, s.repairHpMin());
        Form.setFraction(repairMax, s.repairHpMax());
        Form.setFraction(repairNoNpc, s.repairHpNoNpc());
        Form.setFraction(repairShield, s.repairToShield());
        repairMode.set(s.repairMode());
        escape.set(s.escapeHp());
        oneWay.setSelected(s.oneWayJumps());
        healHp.set(s.heal().hpBelow());
        healShield.set(s.heal().shieldBelow());
        healPod.set(s.heal().hpPodBelow());
        Form.set(maxDeaths, Math.max(0, s.maxDeaths()));
        Form.set(maxDeathsPerPlayer, s.maxDeathsPerPlayer());
        Form.set(honorBreak, s.honorBreakMinutes());
        int r = java.util.Arrays.asList(REVIVE).indexOf(s.revive());
        revive.setSelectedIndex(r < 0 ? 1 : r);
        Form.set(paidRevives, Math.max(0, s.paidRevives()));
        Form.set(paidMinutes, Math.max(1, s.paidReviveMinutes()));
        Form.set(waitBefore, s.waitBeforeReviveSec());
        Form.set(waitAfter, s.waitAfterReviveSec());
        BotConfig.Flee f = c.flee();
        fleeMode.setSelectedIndex(f.mode().ordinal());
        fleePlayers.setText(String.join("\n", f.players()));
        fleeNever.setText(String.join("\n", f.never()));
        Form.set(fleeSight, f.sight());
        Form.set(fleeRemember, f.rememberSec());
        fleeJump.setSelected(f.jump());
        Form.set(fleeWait, f.waitSec());
        avoid.setSelected(f.avoid());
        loadedFlee = f;
        offendersBackOff.setSelected(f.backOff());
        offendersThrough.setSelected(f.through());
        offendersInSight.setSelected(f.inSight());
        Form.set(avoidRadius, f.avoidRadius());
        stations.setSelected(f.stationRadius() > 0);
        Form.set(stationRadius, f.stationRadius() > 0 ? f.stationRadius() : BotConfig.Flee.STATION_RADIUS);
        stationRadius.setEnabled(stations.isSelected());
    }

    @Override
    public BotConfig apply(BotConfig c) {
        if (Form.intOf(repairMin) > Form.intOf(repairMax)) {
            throw new IllegalArgumentException(orbit.app.I18n.t("Safety: «Go repair» is higher than «Repair to»"));
        }
        BotConfig.Flee f = new BotConfig.Flee(FLEE_MODES[fleeMode.getSelectedIndex()], names(fleePlayers.getText()),
                names(fleeNever.getText()), Form.intOf(fleeSight), Form.intOf(fleeRemember), fleeJump.isSelected(),
                Form.intOf(fleeWait), avoid.isSelected(), Form.intOf(avoidRadius),
                stations.isSelected() ? Form.intOf(stationRadius) : 0,
                tick(offendersBackOff, loadedFlee == null ? null : loadedFlee.offendersBackOff()),
                tick(offendersThrough, loadedFlee == null ? null : loadedFlee.offendersThrough()),
                tick(offendersInSight, loadedFlee == null ? null : loadedFlee.offendersInSight()));
        if (!f.equals(c.flee())) {
            c = c.withFlee(f);
        }
        return c.withSafety(new BotConfig.Safety(Form.fraction(repairMin), Form.fraction(repairMax),
                Form.fraction(repairNoNpc), Form.fraction(repairShield), repairMode.get(),
                new BotConfig.Heal(healHp.get(), healShield.get(), healPod.get()), Form.intOf(maxDeaths),
                REVIVE[revive.getSelectedIndex()], Form.intOf(waitBefore), Form.intOf(waitAfter),
                Form.intOf(paidRevives), Form.intOf(paidMinutes), escape.get(), oneWay.isSelected(),
                Form.intOf(maxDeathsPerPlayer), Form.intOf(honorBreak)));
    }

    /** A switch as saved: ticked — true; unticked — false if the file had it, else left out. */
    private static Boolean tick(JCheckBox b, Boolean loaded) {
        return b.isSelected() ? Boolean.TRUE : loaded != null ? Boolean.FALSE : null;
    }

    static java.util.Set<String> names(String text) {
        java.util.Set<String> out = new java.util.TreeSet<>();
        for (String part : text.split("[,\n]+")) {
            if (!part.isBlank()) {
                out.add(part.strip());
            }
        }
        return out;
    }

    /** A checkbox and a percentage; off = -1. */
    private static final class Threshold {

        private final JCheckBox on;
        private final JSpinner value = Form.percent();

        Threshold(String label) {
            on = new JCheckBox(label);
            on.addActionListener(e -> value.setEnabled(on.isSelected()));
        }

        JComponent view() {
            return Form.inline(on, value, new JLabel("%"));
        }

        void set(double v) {
            on.setSelected(v >= 0);
            Form.setFraction(value, v >= 0 ? v : 0.5);
            value.setEnabled(v >= 0);
        }

        double get() {
            return on.isSelected() ? Form.fraction(value) : -1;
        }
    }
}
