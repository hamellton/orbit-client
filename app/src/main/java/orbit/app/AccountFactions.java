package orbit.app;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Each account's faction (1 MMO, 2 EIC, 3 VRU) as last seen in the game, kept in {@code local/factions.properties}: the
 * game tells it only after the login, and choosing «Starter» for an account needs it before (docs/LEVELING.md «Choosing
 * «Starter»»). Another file with {@code -Dorbit.factions.file=…}.
 */
public final class AccountFactions {

    static final Path FILE = Path.of(System.getProperty("orbit.factions.file", "local/factions.properties"));
    private static Properties cache;

    private AccountFactions() {
    }

    /** The account's faction, 0 unknown. */
    public static synchronized int of(String account) {
        if (account == null) {
            return 0;
        }
        try {
            int f = Integer.parseInt(load().getProperty(account, "0").strip());
            return f >= 1 && f <= 3 ? f : 0;
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /** The account's faction seen in the game (kept when it is new). */
    public static synchronized void remember(String account, int faction) {
        if (account == null || faction < 1 || faction > 3 || of(account) == faction) {
            return;
        }
        Properties p = load();
        p.setProperty(account, String.valueOf(faction));
        try {
            if (FILE.getParent() != null) {
                Files.createDirectories(FILE.getParent());
            }
            try (Writer w = Files.newBufferedWriter(FILE)) {
                p.store(w, "Each account's faction as seen in the game: 1 MMO, 2 EIC, 3 VRU");
            }
        } catch (IOException e) {
            org.slf4j.LoggerFactory.getLogger(AccountFactions.class).warn("Faction of «{}» not saved: {}", account,
                    e.getMessage());
        }
    }

    private static Properties load() {
        if (cache == null) {
            cache = new Properties();
            if (Files.isRegularFile(FILE)) {
                try (Reader r = Files.newBufferedReader(FILE)) {
                    cache.load(r);
                } catch (IOException e) {
                    // unknown: the choice offers every faction
                }
            }
        }
        return cache;
    }
}
