package orbit.bot.run;

import java.util.function.LongSupplier;
import java.util.function.Supplier;
import orbit.bot.act.Actions;
import orbit.config.BotConfig;
import orbit.world.WorldSnapshot;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Keeps the ship configuration (1/2) and the drone formation of the current situation (attack, roam,
 * run, repair), the way a player switches them: a short pause after the situation changes, never
 * more often than the game allows.
 */
public final class ShipSetup {

    private static final Logger log = LoggerFactory.getLogger(ShipSetup.class);

    /** The game refuses configuration switches more often than this (client: 5 s cooldown). */
    static final long CONFIG_GAP_MS = 6_000;
    static final long FORMATION_GAP_MS = 3_000;
    /**
     * The server ignores a formation change for a while after a configuration switch (live 2026-11-11: asked
     * 2.5 s after it, no answer, the ship kept its formation; the client's configuration cooldown is 5 s).
     */
    static final long FORMATION_AFTER_CONFIG_MS = 5_500;
    /**
     * The configuration switch waits this long for the server's answer to a formation just asked for (it comes in
     * about 0.1 s), then goes on without it.
     */
    static final long FORMATION_FIRST_MS = 2_000;
    /** No word from the server after a formation request this long: ask once more. */
    static final long FORMATION_ANSWER_MS = 8_000;
    /**
     * Unanswered requests are repeated ever more rarely (8, 16, 32 s, then a minute): with the configuration
     * switching often the server kept the formations locked for minutes (live 2026-11-11, 57 warnings).
     */
    static final long FORMATION_ANSWER_MAX_MS = 60_000;
    private int unanswered;
    private boolean readyTold;

    private final Supplier<WorldSnapshot> world;
    private final Actions actions;
    private final LongSupplier clock;
    private final java.util.Random random;
    private BotConfig.ShipMode wanted;
    private long actAt;
    private long configAt = Long.MIN_VALUE / 2;
    private long formationAt = Long.MIN_VALUE / 2;
    private String missingTold;
    private long unavailableSince;
    private String unavailableTold;
    /** The formation asked for and not yet confirmed (null: none pending). */
    private String asked;
    /** Formation item → the id the server reported right after it was asked for (learned per session). */
    private final java.util.Map<String, Integer> ids = new java.util.HashMap<>();
    private long missingSince;
    static final long MISSING_WARN_MS = 20_000;

    /** No «ready» from the server this long after a formation timer started: try anyway, not to get stuck. */
    static final long FORMATION_READY_WAIT_MS = 180_000;

    /**
     * The formations' cooldown ends when the server says «ready» (timer state 0), not when its «2000 ms» run
     * out: live 2026-11-11 «ready» came 5, 18 and 30 s after a change, and every request before it was ignored.
     */
    static boolean cooledDown(WorldSnapshot.Item item, long now) {
        if (item.timerState() == orbit.protocol.gen.TimerStateModule.TIMERSTATE_READY) {
            return true;
        }
        return now - item.timerNanos() > FORMATION_READY_WAIT_MS * 1_000_000;
    }

    /**
     * The number the server gives a formation in {@code DroneFormationChangeCommand}: {@code f-11-he} is 11
     * (recordings), the numbered ones follow their names; Ring and Drill are 14 and 15, next in the game's
     * list after Bat (13) and the two numbers other ships show most in the recordings. {@code null} for the
     * others: the bot learns them from the server's answers.
     */
    static Integer formationId(String item) {
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("drone_formation_f-(\\d\\d)-").matcher(item);
        if (m.find()) {
            return Integer.parseInt(m.group(1));
        }
        return switch (item) {
            // the game's order after Bat 13 (the formation list of open-source bots, id = ordinal; Ring and Drill seen
            // in the recordings)
            case "drone_formation_f-3d-rg" -> 14;
            case "drone_formation_f-3d-dr" -> 15;
            case "drone_formation_f-3d-vt" -> 16;
            case "drone_formation_f-3d-dm" -> 17;
            case "drone_formation_f-3d-wl" -> 18;
            case "drone_formation_f-3d-x" -> 19;
            case "drone_formation_f-3d-wv" -> 20;
            default -> null;
        };
    }

    public ShipSetup(Supplier<WorldSnapshot> world, Actions actions, LongSupplier clock, java.util.Random random) {
        this.world = world;
        this.actions = actions;
        this.clock = clock;
        this.random = random;
    }

    /** The mode last asked for ({@code null} before any). */
    public BotConfig.ShipMode wanted() {
        return wanted;
    }

    /** A mode held on one map whatever is wanted ({@link #hold}); {@code null} none. */
    private volatile BotConfig.ShipMode held;
    private volatile int heldMap;

    /**
     * Holds {@code mode} while the ship is on {@code mapId}: every {@link #want} there takes it instead (the end of a
     * galaxy gate: its formation kept through the waits, the repair and the kamikaze till the server sends the ship
     * out). Another map — the hold has no effect; {@code null} ends it.
     */
    public void hold(BotConfig.ShipMode mode, int mapId) {
        this.held = mode;
        this.heldMap = mapId;
    }

    /** The mode wanted now; call every tick. */
    public void want(BotConfig.ShipMode mode) {
        BotConfig.ShipMode h0 = held;
        if (h0 != null && world.get().hero().mapId() == heldMap) {
            mode = h0;
        }
        long now = clock.getAsLong();
        if (!mode.equals(wanted)) {
            wanted = mode;
            actAt = now + (300 + (long) (random.nextDouble() * 700)) * 1_000_000;
        }
        if (now < actAt) {
            return;
        }
        WorldSnapshot w = world.get();
        WorldSnapshot.Hero h = w.hero();
        // the formation first, then the configuration: a formation asked for right after a configuration switch is
        // ignored by the server for seconds, while a switch asked for by the client leaves the formation as it is
        // (recordings: every client «S|CFG|n» answered without a DroneFormationChangeCommand)
        if (formation(mode, w, h, now)) {
            return;
        }
        if (h.config() != 0 && h.config() != mode.config() && now - configAt > CONFIG_GAP_MS * 1_000_000) {
            log.info("Configuration {}", mode.config());
            actions.switchConfig(mode.config());
            configAt = now;
        }
    }

    /**
     * Asks for the mode's formation when it is due; {@code true} while the configuration switch should wait for it:
     * just asked, or asked less than {@link #FORMATION_FIRST_MS} ago with no answer yet. A formation that cannot be
     * asked for now (cooling down, unavailable, not on the bar) never holds the configuration back.
     */
    private boolean formation(BotConfig.ShipMode mode, WorldSnapshot w, WorldSnapshot.Hero h, long now) {
        String f = mode.formation();
        if (f != null) {
            WorldSnapshot.Item item = w.items().get(f);
            // the bar fills in over the first seconds after a login: only a formation missing for a while counts
            if (item != null || w.items().isEmpty()) {
                missingSince = 0;
            } else if (missingSince == 0) {
                missingSince = now;
            } else if (now - missingSince > MISSING_WARN_MS * 1_000_000 && !f.equals(missingTold)) {
                missingTold = f;
                log.warn("Formations {} not on the game bar — keeping the current one", orbit.config.ItemCatalog.label(f));
            }
            // the server answers a formation change with DroneFormationChangeCommand at once; the item bar's
            // «selected» may come much later, so the answer counts — asking again every few seconds did not help
            if (asked != null && h.formationNanos() > formationAt) {
                Integer table = formationId(asked);
                // only a formation the table does not know is learned from the answer; a known one answered with
                // another number was not this request's answer (live 2026-11-22: Moth asked, the link reset,
                // the login's Ring came back, Moth was taken for 14 and the ship flew Ring on Devolarium for hours)
                if (table == null || table == h.formation()) {
                    if (table == null) {
                        ids.put(asked, h.formation());
                    }
                    log.debug("Formation {}: the server confirmed (#{})", asked, h.formation());
                    asked = null;
                    unanswered = 0;
                    readyTold = false;
                }
            }
            if (asked != null && !asked.equals(f)) {
                asked = null; // another formation is wanted now: a later request for the old one is new, not a repeat
                unanswered = 0;
                readyTold = false;
            }
            Integer known = ids.containsKey(f) ? ids.get(f) : formationId(f);
            // asking for the formation the ship already has gets no answer: check the server's number first
            boolean on = item != null && item.selected() || known != null && known == h.formation();
            // on the bar but not usable (not bought, or blocked): nothing was said, the ship just kept its formation
            // (live 2026-11-17: Heart in every mode of a palladium config, the ship stayed on Moth all day, no line)
            if (item != null && !on && !item.available()) {
                if (unavailableSince == 0) {
                    unavailableSince = now;
                } else if (now - unavailableSince > MISSING_WARN_MS * 1_000_000 && !f.equals(unavailableTold)) {
                    unavailableTold = f;
                    log.warn("Formation {} is on the bar but unavailable (not bought or locked){} — keeping the current one",
                            orbit.config.ItemCatalog.label(f), item.buyable() ? ", it can be bought" : "");
                }
            } else {
                unavailableSince = 0;
            }
            long answerMs = Math.min(FORMATION_ANSWER_MAX_MS, FORMATION_ANSWER_MS << Math.min(unanswered, 3));
            boolean waiting = asked != null && now - formationAt < answerMs * 1_000_000;
            if (item != null && !on && !waiting && item.available() && cooledDown(item, now)
                    && now - formationAt > FORMATION_GAP_MS * 1_000_000
                    && now - configAt > FORMATION_AFTER_CONFIG_MS * 1_000_000) {
                if (item.timerState() != orbit.protocol.gen.TimerStateModule.TIMERSTATE_READY && !readyTold) {
                    readyTold = true;
                    log.warn("Formation {}: no «done» from the server within {} s — trying anyway",
                            orbit.config.ItemCatalog.label(f), FORMATION_READY_WAIT_MS / 1_000);
                }
                if (f.equals(asked)) {
                    unanswered++;
                    if (unanswered == 1) {
                        log.warn("Formation {}: the server did not answer (on ship #{}, waiting for #{}) — retrying less and less often",
                                orbit.config.ItemCatalog.label(f), h.formation(), known);
                    } else {
                        log.debug("Formation {}: retry {}", orbit.config.ItemCatalog.label(f), unanswered);
                    }
                } else {
                    log.info("Formation {}", orbit.config.ItemCatalog.label(f));
                }
                actions.useItem(f);
                formationAt = now;
                asked = f;
                return true;
            }
            return asked != null && f.equals(asked) && unanswered == 0
                    && now - formationAt < FORMATION_FIRST_MS * 1_000_000;
        }
        return false;
    }
}
