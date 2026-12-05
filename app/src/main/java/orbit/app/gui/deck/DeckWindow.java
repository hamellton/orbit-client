package orbit.app.gui.deck;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Deck's third way of showing an account beside «Show all» and «Map only» (user's wish 2026-12-05, docs/DECK.md «Окно
 * iBot»): the window as the old iBot's — narrow, of a fixed size ({@link #WIDTH} × {@link #HEIGHT}), the account as
 * its card (map, configuration, bars, tabs), the other pages compact. Kept on this machine in
 * {@code local/ui-view.properties} ({@code deckWindow=ibot}); only Deck uses it.
 */
public final class DeckWindow {

    public static final int WIDTH = 430;
    public static final int HEIGHT = 860;

    private static Boolean ibot;
    private static final List<Runnable> LISTENERS = new CopyOnWriteArrayList<>();

    private DeckWindow() {
    }

    /** The window is the old iBot's now. */
    public static synchronized boolean ibot() {
        if (ibot == null) {
            ibot = "ibot".equalsIgnoreCase(ViewMode.readKey(ViewMode.FILE, "deckWindow", "full"));
        }
        return ibot;
    }

    /** Turns the iBot window on or off (Map only and Show all turn it off) and tells the windows. */
    public static void ibot(boolean on) {
        synchronized (DeckWindow.class) {
            if (ibot != null && ibot == on) {
                return;
            }
            ibot = on;
            ViewMode.writeKey(ViewMode.FILE, "deckWindow", on ? "ibot" : "full");
        }
        LISTENERS.forEach(Runnable::run);
    }

    /** Told when the iBot window is turned on or off; gives back how to stop being told. */
    public static Runnable onChange(Runnable r) {
        LISTENERS.add(r);
        return () -> LISTENERS.remove(r);
    }
}
