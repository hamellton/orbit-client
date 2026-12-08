package orbit.app.gui;

import java.awt.Rectangle;
import java.awt.Window;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BooleanSupplier;
import javax.swing.JFrame;

/**
 * The window's language changed without a restart (docs/I18N.md): the windows that show
 * texts made when they were built are closed and opened again at the same place, the accounts go on as they were.
 * A window registers here when it opens: how to open it again and, if it has unsaved edits, whether it may close.
 */
public final class LanguageSwitch {

    private record Tracked(Runnable reopen, BooleanSupplier mayClose) {
    }

    private static final Map<Window, Tracked> OPEN = new LinkedHashMap<>();

    private LanguageSwitch() {
    }

    /** A window to build again on a change of language; forgotten when it closes. Swing thread only. */
    public static void track(Window f, Runnable reopen) {
        track(f, reopen, () -> true);
    }

    /** The same with a question before it closes (unsaved edits: save, discard or cancel the change). */
    public static void track(Window f, Runnable reopen, BooleanSupplier mayClose) {
        OPEN.put(f, new Tracked(reopen, mayClose));
        f.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                OPEN.remove(f);
            }
        });
    }

    /** Every tracked window agrees to close (a cancelled «save?» stops the change). */
    static boolean mayCloseAll() {
        for (Tracked t : List.copyOf(OPEN.values())) {
            if (!t.mayClose().getAsBoolean()) {
                return false;
            }
        }
        return true;
    }

    /**
     * Closes every tracked window and gives back how to open each again where it was (to run after the language has
     * changed).
     */
    static List<Runnable> closeAll() {
        List<Runnable> again = new ArrayList<>();
        for (Map.Entry<Window, Tracked> e : List.copyOf(OPEN.entrySet())) {
            Window w = e.getKey();
            Rectangle at = w.getBounds();
            int state = w instanceof JFrame jf ? jf.getExtendedState() : JFrame.NORMAL;
            w.dispose();
            OPEN.remove(w);
            Runnable reopen = e.getValue().reopen();
            again.add(() -> {
                java.util.Set<Window> before = java.util.Set.of(Window.getWindows());
                reopen.run();
                for (Window n : Window.getWindows()) {
                    if (!before.contains(n) && n.isDisplayable() && n instanceof JFrame jf) {
                        jf.setBounds(at);
                        jf.setExtendedState(state);
                    } else if (!before.contains(n) && n.isDisplayable()) {
                        n.setLocation(at.getLocation()); // a dialog keeps its own size, built for the new texts
                    }
                }
            });
        }
        return again;
    }
}
