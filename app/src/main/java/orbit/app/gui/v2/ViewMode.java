package orbit.app.gui.v2;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Which look the account manager shows (user's choice 2026-12-05, docs/UI-V2.md): the classic one as it always was, or
 * the new one beside it. Only the look: the accounts, their runners and the manager's own work (alerts, schedules) are
 * the same under both; the choice switches at once, without a restart, and is kept on this machine in
 * {@code local/ui-view.properties} (another file with {@code -Dorbit.view.file=…}).
 */
public enum ViewMode {
    CLASSIC("classic"),
    NEW("new");

    public final String code;

    ViewMode(String code) {
        this.code = code;
    }

    /** The name shown in the switch, in the window's language. */
    public String label() {
        return this == CLASSIC ? orbit.app.I18n.t("Classic view") : orbit.app.I18n.t("New view");
    }

    @Override
    public String toString() {
        return label();
    }

    static final Path FILE = Path.of(System.getProperty("orbit.view.file", "local/ui-view.properties"));
    private static ViewMode current;

    /** The look chosen last on this machine (classic when nothing was chosen or the file cannot be read). */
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

    static ViewMode read(Path file) {
        if (!Files.isRegularFile(file)) {
            return CLASSIC;
        }
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(file)) {
            p.load(r);
        } catch (IOException e) {
            return CLASSIC;
        }
        return of(p.getProperty("view", ""));
    }

    static void write(Path file, ViewMode m) {
        Properties p = new Properties();
        p.setProperty("view", m.code);
        try {
            if (file.getParent() != null) {
                Files.createDirectories(file.getParent());
            }
            try (Writer w = Files.newBufferedWriter(file)) {
                p.store(w, "The account manager's look: classic or new (docs/UI-V2.md)");
            }
        } catch (IOException e) {
            org.slf4j.LoggerFactory.getLogger(ViewMode.class).warn("View choice not saved: {}", e.getMessage());
        }
    }

    static ViewMode of(String code) {
        for (ViewMode m : values()) {
            if (m.code.equalsIgnoreCase(code.strip())) {
                return m;
            }
        }
        return CLASSIC;
    }
}
