package orbit.bot.run;

import java.util.Random;
import java.util.function.LongSupplier;
import java.util.function.Supplier;
import orbit.bot.act.Actions;
import orbit.bot.nav.Navigator;
import orbit.bot.nav.Traveler;
import orbit.config.BotConfig;
import orbit.world.WorldSnapshot;
import orbit.world.maps.MapCatalog;

/**
 * What modules work with: the world, the config, the actions and the movement. One per running bot;
 * {@link #config} is replaced when the config is switched.
 *
 * @param clock   nanoseconds ({@link System#nanoTime} in the bot, a fake clock in tests)
 * @param repair  takes a kill screen option ({@code KillScreenOptionTypeModule}) with the faction id
 * @param dataDir where modules keep what they learn ({@code local}); {@code null} = in memory only (tests)
 * @param stats   session counters for the window and the summary
 */
public record BotContext(Supplier<WorldSnapshot> world, Supplier<BotConfig> config, Actions actions, Navigator nav,
                         Traveler traveler, MapCatalog maps, Random random, LongSupplier clock, Repair repair,
                         ShipSetup ship, java.nio.file.Path dataDir, Stats stats, AccountShips ships) {

    public BotContext(Supplier<WorldSnapshot> world, Supplier<BotConfig> config, Actions actions, Navigator nav,
                      Traveler traveler, MapCatalog maps, Random random, LongSupplier clock, Repair repair,
                      ShipSetup ship, java.nio.file.Path dataDir, Stats stats) {
        this(world, config, actions, nav, traveler, maps, random, clock, repair, ship, dataDir, stats, new AccountShips());
    }

    @FunctionalInterface
    public interface Repair {
        void take(int optionType, int factionId);
    }

    public long now() {
        return clock.getAsLong();
    }

    /** A random pause in nanoseconds, like a player's reaction. */
    public long pause(long minMs, long maxMs) {
        return (minMs + (long) (random.nextDouble() * (maxMs - minMs))) * 1_000_000;
    }

    /**
     * A human's reaction before an action (select, press, jump, launch, log out, click a box): {@link #pause} with the
     * config's «человеческие паузы» on, nothing with it off (the default; the user, 2026-11-17: the reference bot took the invokes
     * first). Retry gaps and the movement's rhythm stay {@link #pause}: they keep the server from being flooded.
     */
    public long react(long minMs, long maxMs) {
        return humanPauses() ? pause(minMs, maxMs) : 0;
    }

    /** The config's «человеческие паузы» ({@code modules.human.pauses}), off unless set. */
    public boolean humanPauses() {
        orbit.config.BotConfig c = config().get();
        return c != null && c.moduleSettings("human").path("pauses").asBoolean(false);
    }
}
