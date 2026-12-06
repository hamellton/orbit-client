package orbit.bot.run;

import java.util.function.BooleanSupplier;
import java.util.function.LongSupplier;
import java.util.function.Supplier;
import orbit.bot.mod.BehemothModule;
import orbit.config.BotConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Another config while the behemoth is waited for ({@code modules.behemoth.breakConfig}, docs/BLACKLIGHT.md "Another
 * config while waiting for the behemoth"): with the next behemoth known and at least {@link #ENTER_MS} off, nothing under way, the
 * account runs that config (the invokes on the same map); back on the behemoth's config {@link #STOP_NEW_MS} before it
 * is due when that module fights nothing, and {@link #BACK_MS} before it in any case. The switch is the header's live
 * one without saving it as the account's config: a new login starts on the behemoth's config again. Neither module is
 * changed; an empty setting does nothing. Another switch meanwhile (Trinity, by hand) ends the break: not touched then.
 */
public final class BehemothBreaks {

    private static final Logger log = LoggerFactory.getLogger(BehemothBreaks.class);

    /** A break only with the behemoth at least this far off (shorter ones are eaten by the switches). */
    static final long ENTER_MS = 6 * 60_000L;
    /** Back when the other config's module fights nothing, this long before the behemoth. */
    static final long STOP_NEW_MS = 4 * 60_000L;
    /** Back whatever it does, this long before the behemoth (the flight across the map and a minute spare). */
    static final long BACK_MS = 2 * 60_000L;
    /** After a switch the config did not take (missing, with errors), no new try for this long. */
    static final long FAILED_PAUSE_MS = 15 * 60_000L;

    /** What the breaks look at: the running config, its live switch, the running module, the clock. */
    public interface Bot {
        String configName();

        BotConfig config();

        void switchTo(String config);

        /** The module running now ({@code null} while none). */
        BotModule module();

        /** The runner works the module now (not dead, fleeing, repairing, stopping). */
        boolean working();
    }

    private final Bot bot;
    private final LongSupplier wall;
    /** The behemoth's config while on a break, else {@code null}. */
    private String home;
    private String away;
    /** The behemoth the break is for (wall ms). */
    private long due;
    /** A switch asked for and not yet seen taken: to → since. */
    private String asked;
    private long askedAt;
    private long pausedUntil;

    public BehemothBreaks(Bot bot, LongSupplier wall) {
        this.bot = bot;
        this.wall = wall;
    }

    /** For the bot loop: the watch's config and switch, the runner's module and state. */
    public static BehemothBreaks of(ConfigWatch watch, BotRunner runner) {
        return new BehemothBreaks(new Bot() {
            @Override
            public String configName() {
                return watch.name();
            }

            @Override
            public BotConfig config() {
                return watch.current();
            }

            @Override
            public void switchTo(String config) {
                watch.switchTo(config);
            }

            @Override
            public BotModule module() {
                return runner.module();
            }

            @Override
            public boolean working() {
                return runner.state() == BotRunner.State.WORKING;
            }
        }, System::currentTimeMillis);
    }

    /** The other config's name in the behemoth's settings, or {@code null}. */
    static String breakConfig(BotConfig c) {
        if (c == null || c.module() != BotConfig.Module.BEHEMOTH) {
            return null;
        }
        var s = c.modules().get(BotConfig.Module.BEHEMOTH.key());
        String n = s == null ? "" : s.path("breakConfig").asText("").trim();
        return n.isEmpty() ? null : n;
    }

    /** Called about once a second from the bot loop. */
    public void tick() {
        long now = wall.getAsLong();
        String name = bot.configName();
        if (asked != null) {
            if (asked.equals(name)) {
                asked = null;
            } else if (now - askedAt > 10_000) {
                log.warn("Config «{}» did not switch on — staying on «{}», next attempt in {} min", asked, name,
                        FAILED_PAUSE_MS / 60_000);
                asked = null;
                if (home != null && home.equals(name)) {
                    home = null;
                }
                pausedUntil = now + FAILED_PAUSE_MS;
                return;
            } else {
                return;
            }
        }
        if (home != null) {
            onBreak(name, now);
        } else {
            maybeLeave(name, now);
        }
    }

    private void maybeLeave(String name, long now) {
        if (now < pausedUntil || !bot.working()) {
            return;
        }
        String other = breakConfig(bot.config());
        if (other == null || other.equals(name) || !(bot.module() instanceof BehemothModule b)) {
            return;
        }
        long at = b.soonestDue();
        if (at <= 0 || at - now < ENTER_MS || !b.freeFor(ENTER_MS) || b.busy()) {
            return;
        }
        home = name;
        away = other;
        due = at;
        log.info("Behemoth in {} — while waiting, working by config «{}»", clock(at - now), other);
        ask(other, now);
    }

    private void onBreak(String name, long now) {
        if (name.equals(home)) {
            home = null;
            return;
        }
        if (!name.equals(away)) {
            // switched elsewhere meanwhile (Trinity, by hand): that switch leads, the break is over
            log.info("Config changed to «{}» — break on «{}» finished, not switching back", name, away);
            home = null;
            return;
        }
        long left = due - now;
        BotModule m = bot.module();
        boolean idle = m == null || !m.busy();
        if (left <= BACK_MS || left <= STOP_NEW_MS && idle) {
            log.info("Behemoth in {} — back to config «{}»", clock(Math.max(0, left)), home);
            ask(home, now);
        }
    }

    private void ask(String config, long now) {
        asked = config;
        askedAt = now;
        bot.switchTo(config);
    }

    /** The account is on a break now (tests, status). */
    boolean onBreak() {
        return home != null;
    }

    private static String clock(long ms) {
        long s = Math.max(0, ms) / 1_000;
        return s / 60 + ":" + String.format("%02d", s % 60);
    }

    /** A {@link Bot} from parts (tests). */
    static Bot bot(Supplier<String> name, Supplier<BotConfig> config, java.util.function.Consumer<String> switchTo,
                   Supplier<BotModule> module, BooleanSupplier working) {
        return new Bot() {
            @Override
            public String configName() {
                return name.get();
            }

            @Override
            public BotConfig config() {
                return config.get();
            }

            @Override
            public void switchTo(String config) {
                switchTo.accept(config);
            }

            @Override
            public BotModule module() {
                return module.get();
            }

            @Override
            public boolean working() {
                return working.getAsBoolean();
            }
        };
    }
}
