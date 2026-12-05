package orbit.app.gui.deck;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Which look the account manager shows (user's choice 2026-12-05, docs/DECK.md): Radar — the look it always had, the
 * map first and the cards beside it — or Deck, built beside it: the accounts as a table, tiles and cards. Only the look: the accounts, their runners and the manager's own work (alerts, schedules) are
 * the same under both; the choice switches at once, without a restart, and is kept on this machine in
 * {@code local/ui-view.properties} (another file with {@code -Dorbit.view.file=…}).
 */
public enum ViewMode {
    RADAR("radar"),
    DECK("deck"),
    /** Deck in the old iBot's narrow window of a fixed size (user's choice 2026-12-05, docs/DECK.md «iBot»). */
    IBOT("ibot");

    public final String code;

    ViewMode(String code) {
        this.code = code;
    }

    /**
     * The name shown in the switch, the same in every language (user's choice 2026-12-05: Radar is shown as «Board»,
     * Deck as «Classic»; the codes in the file and the code's names stay radar / deck).
     */
    public String label() {
        return switch (this) {
            case RADAR -> "Board";
            case DECK -> "Classic";
            case IBOT -> "iBot";
        };
    }

    /** The look of a machine where none was chosen yet: Classic (Deck), user's choice 2026-12-05. */
    static final ViewMode DEFAULT = DECK;

    @Override
    public String toString() {
        return label();
    }

    static final Path FILE = Path.of(System.getProperty("orbit.view.file", "local/ui-view.properties"));
    private static ViewMode current;

    /** The look chosen last on this machine ({@link #DEFAULT} when nothing was chosen or the file cannot be read). */
    public static synchronized ViewMode current() {
        if (current == null) {
            current = read(FILE);
        }
        return current;
    }

    /** Takes {@code m} and keeps it for the next start (a file that cannot be written: kept for this run only). */
    public static synchronized void choose(ViewMode m) {
        current = m;
        write(FILE, m);
    }

    static String readKey(Path file, String key, String otherwise) {
        Properties p = load(file);
        return p.getProperty(key, otherwise).strip();
    }

    private static Properties load(Path file) {
        Properties p = new Properties();
        if (Files.isRegularFile(file)) {
            try (Reader r = Files.newBufferedReader(file)) {
                p.load(r);
            } catch (IOException e) {
                return new Properties();
            }
        }
        return p;
    }

    static void writeKey(Path file, String key, String value) {
        Properties p = load(file);
        p.setProperty(key, value);
        store(file, p);
    }

    static ViewMode read(Path file) {
        if (!Files.isRegularFile(file)) {
            return DEFAULT;
        }
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(file)) {
            p.load(r);
        } catch (IOException e) {
            return DEFAULT;
        }
        return of(p.getProperty("view", ""));
    }

    static void write(Path file, ViewMode m) {
        Properties p = load(file); // the theme kept beside it
        p.setProperty("view", m.code);
        store(file, p);
    }

    private static void store(Path file, Properties p) {
        try {
            if (file.getParent() != null) {
                Files.createDirectories(file.getParent());
            }
            try (Writer w = Files.newBufferedWriter(file)) {
                p.store(w, "The account manager's look: radar (shown as Board), deck (Classic) or ibot (docs/DECK.md)");
            }
        } catch (IOException e) {
            org.slf4j.LoggerFactory.getLogger(ViewMode.class).warn("View choice not saved: {}", e.getMessage());
        }
    }

    static ViewMode of(String code) {
        String c = code.strip();
        if (c.equalsIgnoreCase("new")) {
            return DECK; // kept before the looks had names
        }
        if (c.equalsIgnoreCase("classic")) {
            return RADAR; // the old look's first code (now «Classic» names Deck — the codes stay)
        }
        for (ViewMode m : values()) {
            if (m.code.equalsIgnoreCase(c)) {
                return m;
            }
        }
        return DEFAULT; // nothing chosen yet, or a look this build does not know
    }
}
